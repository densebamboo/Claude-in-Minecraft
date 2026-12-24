package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The quickest way from one spot to another, over what he has seen, in ticks by the game's own speeds: on foot, and with his hands where that's quicker (through a block, over a gap or up on blocks of his). What he hasn't seen is open to him till he sees it isn't: a way that gets to the edge of it
 * ends there (`unseen`), and he looks again from there. Each such end shows him cells he hadn't seen, so it comes to an end: there, or shut in by what he has seen (`end` null).
 */
final class Way {
    /** Ticks for a block at a sprint (LivingEntity.travel: 0.13 * 0.98 / (1 - 0.546)). */
    static final double RUN = 3.564;
    /** For each block he breaks or sets, on top of the ticks it takes: a way that's there already comes first, and the place stays as it was. */
    static final double NEAT = 4;
    enum Kind { SHUT, AIR, STAND, SWIM, CLIMB, UNSEEN }

    /** What a cell is to him. floor: how high his feet are in it. low: room for him only crouched. lying: water with a block over it, room for him only as he swims. why, at: what shuts it, and where that is: in it, over it or under it. */
    static final class Cell {
        Kind kind = Kind.AIR; double floor, slow = 1; boolean stair, door, wet, low, lying; BlockState why; BlockPos at;
        /** His hands' doing: something had to go to stand there, a block of his had to go under it. */
        boolean dug, set;
        boolean open() { return kind != Kind.SHUT && kind != Kind.UNSEEN; }
        boolean same(Cell o) { return kind == o.kind && door == o.door && low == o.low && Math.abs(floor - o.floor) < 0.01; }
    }
    static final class Step {
        final int x, y, z; final Cell c; Step from; double cost, /** Of `cost`, what is price and not time: whom it leads him near. */ risk, left, air, /** On top of `left` where he hasn't seen: rock that may be there, and what he has lost looking. */ more; /** Blocks he has set to here: of those that stay anywhere, and of those that fall. */ int put, fell; boolean done;
        Step(int x, int y, int z, Cell c) { this.x = x; this.y = y; this.z = z; this.c = c; }
        BlockPos cell() { return new BlockPos(x, y, z); }
        Vec3 at() { return new Vec3(x + 0.5, c.floor, z + 0.5); }
        BlockPos under() { return new BlockPos(x, y - 1, z); }
    }
    /** What his hands may do on the way, and with how many blocks; falls: how many more that are only good straight up. full: what he backs off from. lost: ticks this walk has taken so far without getting him nearer. */
    record Hands(boolean foot, boolean theirs, int blocks, int falls, double lost, List<Shy> full) { }
    /** One he keeps off from. price: in ticks, what it costs him to come as near as `off`, and out from there the less the farther (half at twice that). Without end (he backs off from it): no step nearer than `off`, unless it leads away. */
    record Shy(AABB box, double off, double price) { }
    /** What it costs him to go straight from a to b past them. shortcut: walls between don't count; that's a detour of a few blocks round one that couldn't get at him. */
    private static double past(List<Shy> all, Vec3 a, Vec3 b) {
        double sum = 0; for (Shy f : all) { Vec3 c = f.box.getCenter(), ab = b.subtract(a); double from = a.distanceTo(c), to = b.distanceTo(c); if (f.price == Double.POSITIVE_INFINITY) { if (to < f.off && to < from) return f.price; continue; }
            to = a.add(ab.scale(Math.clamp(c.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1))).distanceTo(c); sum += f.price * (f.off / Math.max(f.off, to) - f.off / Math.max(f.off, from)); } return sum;
    }
    /** A step up where that one stands: on the level he pushes past a mob, here it holds him where he jumps. */
    static boolean pressed(ClaudeEntity g, List<Shy> full, Step a, Step b) { if (full.isEmpty() || b.c.floor <= a.c.floor + 0.6) return false; var size = g.getDimensions(net.minecraft.world.entity.Pose.STANDING); AABB x = size.makeBoundingBox(a.at()), y = size.makeBoundingBox(b.at()); return full.stream().anyMatch(f -> f.price == Double.POSITIVE_INFINITY && (x.intersects(f.box) || y.intersects(f.box))); }
    /** The ticks to dig one block wide through what he sees between him and it, down to it (it's under ground he sees) or up (he's under a roof himself). */
    private double rock; private boolean down;
    /** The goal itself: then only behind what he hasn't seen may be rock. */
    private boolean seen;
    private Hands hands = new Hands(true, false, 0, 0, 0, List.of()); private double stone; private Predicate<Vec3> ok;

    private final ClaudeEntity g; private final ServerLevel l; private final Body body; private final BlockPos goal, me; private final double within, safe; private final LongSet bad; private final List<Vec3> eyes = new ArrayList<>();
    private final Long2ObjectOpenHashMap<Cell> cells = new Long2ObjectOpenHashMap<>(); private final Long2ObjectOpenHashMap<Step> steps = new Long2ObjectOpenHashMap<>();
    /** How hard he presses toward it: twice as hard each time the search has doubled. (With a whole hill he knew it went to 343,000 steps for the next three blocks: 700 of 831 s he stood.) */
    private int keen = 1;
    private final PriorityQueue<Step> open = new PriorityQueue<>((a, b) -> { int c = Double.compare(a.cost + keen * a.left + a.more, b.cost + keen * b.left + b.more); return c != 0 ? c : Double.compare(a.left, b.left); });
    private final BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
    private boolean over; private Step near; private long took;
    /** What the search has cost, for the log. */
    String cost() { return steps.size() + " steps and " + cells.size() + " cells looked at, " + took / 1000000 + " ms"; }
    /** Where the way ends once `run` says it's over; null: there is none. */
    Step end;

    /** bad: steps his body has found it can't take from where it stood (Walk). */
    Way(ClaudeEntity g, Step from, BlockPos goal, double within, Predicate<Vec3> ok, LongSet bad, Hands hands) {
        this.hands = hands; this.ok = ok; this.g = g; l = g.serverLevel(); flat = Keys.fit(g); swim = flat ? RUN : 2.8 * RUN;
        BlockState most = l.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator n ? n.generatorSettings().value().defaultBlock() : Blocks.STONE.defaultBlockState(); // (what this world is made of)
        stone = Dig.ticks(g, most, most.getDestroySpeed(l, goal), g.getInventory().getItem(Dig.tool(g, most, null))) + NEAT;
        body = Body.of(g); this.goal = goal; this.within = within; this.bad = bad; me = g.blockPosition(); safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        Vec3 eye = g.getEyePosition(); eyes.add(eye); for (int k = 0; k < 4; k++) { Vec3 e = eye.add(k == 0 ? 0.79 : k == 1 ? -0.79 : 0, -0.35, k == 2 ? 0.79 : k == 3 ? -0.79 : 0); if (Perception.clear(l, eye, e) && !l.getBlockState(BlockPos.containing(e)).canOcclude()) eyes.add(e); } // (leaning over an edge, sneaking)
        Step s = new Step(from.x, from.y, from.z, from.c.dug || from.c.set ? from.c : cell(from.x, from.y, from.z)); s.put = from.put; s.fell = from.fell; if (s.c.kind == Kind.UNSEEN || s.c.kind == Kind.SHUT) { s.c.kind = Kind.STAND; s.c.floor = from.c.floor; }
        Kind there = cell(goal.getX(), goal.getY(), goal.getZ()).kind; seen = there != Kind.UNSEEN;
        boolean cave = seen && there != Kind.SHUT; int y = goal.getY(), top = cave ? me.getY() : l.getMaxBuildHeight(), n = 0; double last = there == Kind.SHUT ? Math.max(price(goal.getX(), y, goal.getZ()), price(goal.getX(), y + 1, goal.getZ())) /* (too low for him: it is what is over it) */ : 0; Kind o;
        if (cave) while (y < top && cell(goal.getX(), y + 1, goal.getZ()).open()) y++;
        if (cave || !hands.foot) while (++y < top && ((o = cell(goal.getX(), y, goal.getZ()).kind) == Kind.SHUT || o == Kind.UNSEEN && (!cave || last > 0))) { n++; if (o == Kind.SHUT) { rock += n * (last = price(goal.getX(), y, goal.getZ())); n = 0; } } // (up from it to the first he knows is open; what he hasn't seen in between is like what he sees over it)
        if (seen && n > 0) rock += n * last;
        if (!(down = rock > 0) && !hands.foot && !cave) {
            top = me.getY() + 1; do o = cell(me.getX(), ++top, me.getZ()).kind; while (top < goal.getY() && o != Kind.UNSEEN && o != Kind.SHUT); if (o == Kind.SHUT) rock = Math.max(0, goal.getY() - top) * stone;
        }
        first = s.cell(); if (from.from == null) moving = g.getDeltaMovement(); s.air = g.getAirSupply(); s.left = left(s.x, s.y, s.z, null, stone); near = s; steps.put(BlockPos.asLong(s.x, s.y, s.z), s); open.add(s);
    }

    /** The cell his feet are in or, over an edge, the one that holds him up. */
    static Step here(ClaudeEntity g) {
        Way w = new Way(g); BlockPos b = g.blockPosition(); Step best = null; double off = 9;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy >= -1; dy--) {
            double far = Math.hypot(b.getX() + dx + 0.5 - g.getX(), b.getZ() + dz + 0.5 - g.getZ()); if (Math.abs(b.getX() + dx + 0.5 - g.getX()) > 0.8 || Math.abs(b.getZ() + dz + 0.5 - g.getZ()) > 0.8 || far >= off) continue;
            Cell c = w.cell(b.getX() + dx, b.getY() + dy, b.getZ() + dz); boolean own = dx == 0 && dz == 0 && dy == 0;
            if (own && (c.kind == Kind.SWIM || c.kind == Kind.CLIMB) || c.kind == Kind.STAND && Math.abs(c.floor - g.getY()) < 0.6) { best = new Step(b.getX() + dx, b.getY() + dy, b.getZ() + dz, c); off = far; }
        }
        if (best != null) return best;
        Cell c = new Cell(); c.kind = Kind.STAND; c.floor = g.getY(); return new Step(b.getX(), b.getY(), b.getZ(), c); // (pressed into something odd: from where he is)
    }
    Way(ClaudeEntity g) { this.g = g; l = g.serverLevel(); body = Body.of(g); goal = me = g.blockPosition(); flat = Keys.fit(g); swim = flat ? RUN : 2.8 * RUN; within = safe = 0; bad = null; eyes.add(g.getEyePosition()); }
    /** A cell as it is now. */
    static Cell now(ClaudeEntity g, Step s) { return new Way(g).cell(s.x, s.y, s.z); }

    /** That long at it. True: over. */
    boolean run(long ns) {
        long t = System.nanoTime(); try {
        for (int n = 1; !over; n++) {
            if (steps.size() > 4000 * keen) {
                keen *= 2; List<Step> all = new ArrayList<>(open); open.clear(); open.addAll(all);
                if (keen > 4 && (end = all.stream().filter(s -> !s.done && s.c.kind == Kind.UNSEEN).min(Comparator.comparingDouble(s -> s.cost + s.left + s.more)).orElse(null)) != null) { if (sealed()) end = null; else { over = true; break; } } // (long enough: the best he's found so far, and he looks again from there)
            }
            Step s = open.poll(); if (s == null) { over = true; break; }
            if (s.done) continue; s.done = true;
            if (s.c.kind != Kind.UNSEEN && s.c.kind != Kind.AIR && goal.distToLowCornerSqr(s.x, s.y, s.z) < goal.distToLowCornerSqr(near.x, near.y, near.z)) near = s;
            if (s.c.kind == Kind.UNSEEN || s.c.kind != Kind.AIR && there(s)) { if (s.c.kind != Kind.UNSEEN || !sealed()) end = s; over = true; break; }
            next(s);
            if (n % 8 == 0 && System.nanoTime() - t > ns) return false;
        }
        return true; } finally { took += System.nanoTime() - t; }
    }
    private boolean there(Step s) { return Math.sqrt(goal.distToLowCornerSqr(s.x, s.y, s.z)) <= within && (ok == null || ok.test(s.at())); }
    boolean unseen() { return end != null && end.c.kind == Kind.UNSEEN; }
    /** The steps of it, the first where it set out; without the one he hasn't seen. */
    List<Step> steps() { List<Step> out = new ArrayList<>(); for (Step s = unseen() ? end.from : end; s != null; s = s.from) out.add(s); Collections.reverse(out); return out; }

    /** What stands between him and it, when there's no way: as near as he'd get, and what's there. */
    private boolean breath; private BlockPos tight;
    /** In water he lies flat only at a sprint: too hungry for one he stays upright, needs two high, and does a block in ten ticks. */
    private final boolean flat; private final double swim;
    String none() {
        int dx = Integer.signum(goal.getX() - near.x), dz = Integer.signum(goal.getZ() - near.z); String what = null;
        Cell c = cell(goal.getX(), goal.getY(), goal.getZ());
        if (within < 1 && c.kind == Kind.SHUT) what = name(c.why) + (c.at.equals(goal) ? " fills that spot" : " is in the way at " + Job.xyz(c.at));
        else if (within < 1 && c.kind == Kind.AIR) what = "there's nothing to stand on at " + Job.xyz(goal);
        for (int[] d : new int[][] {{dx, 0}, {0, dz}, {dx, dz}}) for (int y = 0; y < 2 && what == null; y++) { Cell w = cell(near.x + d[0], near.y + y, near.z + d[1]); if (w.kind != Kind.SHUT || w.why == null) continue; BlockPos p = w.at; String stays = hands.theirs ? null : Owners.stays(g, p); what = name(w.why) + " is in the way at " + Job.xyz(p) + (stays == null ? "" : ", " + stays); }
        for (int[] d : new int[][] {{dx, 0}, {0, dz}}) if (what == null && (d[0] != 0 || d[1] != 0) && cell(near.x + d[0], near.y, near.z + d[1]).kind == Kind.AIR) what = "the ground ends there, toward " + (near.x + d[0]) + " " + near.y + " " + (near.z + d[1]);
        return (what == null ? "it's cut off from there" : what) + ". The nearest you'd get is " + near.x + " " + near.y + " " + near.z + ", " + Math.round(Math.sqrt(goal.distToLowCornerSqr(near.x, near.y, near.z))) + " blocks from it" + (breath ? ". There's more under water, farther than one breath takes you there and back" : "") + (tight != null ? ". At " + Job.xyz(tight) + " the water is one block high: you'd fit through swimming flat, and for that you're too hungry" : "");
    }
    static String name(BlockState s) { return s.getBlock().getName().getString().toLowerCase(java.util.Locale.ROOT); }

    /** How many ticks from there, as far as he can tell: a run and a climb or a fall, and the rock he has seen lies between (`rock`), dug the straightest way. A little less than that rock, by a fifth or five seconds of it:
     *  that much he looks about for a better way than digging from where he stands, and no more. Where he can't see (`c`): all rock when he has dug up to it; in the open (`add`) also what he has lost looking already. */
    private double left(int x, int y, int z, Cell c, double stone) {
        double a = Math.abs(goal.getX() - x), b = Math.abs(goal.getZ() - z), up = goal.getY() - y, high = Math.abs(up), slant = Math.min(a + b, high);
        double dug = Math.max(0, slant * (3 * stone + RUN) + (a + b - slant) * (2 * stone + RUN) + (high - slant) * (up > 0 ? stone + 10 : 3 * stone + RUN) - (ok != null && c != null && c.dug ? 1 : within) * (2 * stone + RUN)); if (c != null && c.dug) return dug; // (in rock he sees a thing from right beside it)
        double flat = (Math.max(a, b) + 0.4142 * Math.min(a, b)) * RUN, way = Math.max(0, (c != null && up < 0 ? flat + high * RUN : Math.max(flat, high * (up <= 0 ? 1 : c == null ? RUN : 8.5))) - within * RUN), deep = seen && c == null ? 0 : Math.max(0, Math.min(dug - way, rock * (down ? 3 : 1)));
        return way + deep - Math.min(0.2 * deep, 100);
    }
    /** The ticks it'll take him in all, as far as he can tell (NEAT is a price, not time). */
    double time() {
        double t = end.cost - end.risk + left(end.x, end.y, end.z, unseen() ? end.c : null, stone - NEAT);
        for (Step s = end; s.from != null; s = s.from) t -= neat(g, s); return t;
    }
    /** The same for the rest of a way, from that step on. */
    static double time(ClaudeEntity g, List<Step> way, int i) { double t = 0; for (Step s : way.subList(i + 1, way.size())) if (s.from != null) t += s.cost - s.risk - s.from.cost + s.from.risk - neat(g, s); return t; }
    private static double neat(ClaudeEntity g, Step s) { return NEAT * ((s.c.set ? 1 : 0) + (!s.c.dug ? 0 : s.c.kind == Kind.UNSEEN ? 2 : inWay(g, s.from, s).size())); }

    // ------------------------------------------------------------------ from one cell to the next

    private static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1}, DZ = {0, 0, 1, -1, 1, -1, 1, -1};

    /** Seen from the goal: nothing leads to it, whatever else he'd go and look at. Then only how near he gets on foot is left to find. */
    private boolean sealed() { if (sealed == null) { sealed = shut(); if (sealed) hands = new Hands(true, hands.theirs, 0, 0, 0, hands.full); } return sealed; }
    private Boolean sealed;
    private boolean shut() {
        int r = (int) within; if (r > (ok == null ? 4 : 8)) return false; /* (that wide it's never walled in: off from a mob he looked at 185,000 cells for it, 0.3 to 0.9 s on the spot) */ LongOpenHashSet in = new LongOpenHashSet(); ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        for (BlockPos p : BlockPos.betweenClosed(goal.offset(-r, -r, -r), goal.offset(r, r, r))) if (Math.sqrt(goal.distSqr(p)) <= within) {
            Cell c = cell(p.getX(), p.getY(), p.getZ()); boolean stand = c.open() && c.kind != Kind.AIR;
            if (c.kind == Kind.UNSEEN ? !under(p) && (ok == null || !hands.foot && goal.distSqr(p) <= 1 /* (he digs his way in beside it: Dig.bares) */ || Direction.stream().anyMatch(d -> cell(p.getX() + d.getStepX(), p.getY() + d.getStepY(), p.getZ() + d.getStepZ()).open())) : (stand || could(p)) && (ok == null || ok.test(new Vec3(p.getX() + 0.5, stand ? c.floor : p.getY(), p.getZ() + 0.5)))) { in.add(p.asLong()); todo.add(p.immutable()); }
        }
        try {
            while ((into = todo.poll()) != null) {
                Kind at = cell(into.getX(), into.getY(), into.getZ()).kind; if (in.size() > 200 || at == Kind.SWIM || at == Kind.CLIMB || into.equals(first)) return false; // (into water and onto a ladder he can fall from any height: open, then)
                for (BlockPos p : BlockPos.betweenClosed(into.offset(-5, -1, -5), into.offset(5, 3, 5))) { int dx = Math.abs(p.getX() - into.getX()), dz = Math.abs(p.getZ() - into.getZ()); if (dx > 1 && dz != 0 || dz > 1 && dx != 0 || in.contains(p.asLong())) continue; // (as far as a leap reaches)
                    Cell c = cell(p.getX(), p.getY(), p.getZ()); boolean stand = c.open() && c.kind != Kind.AIR;
                    if (c.kind == Kind.UNSEEN ? under(p) || roofed(p.getX(), p.getY(), p.getZ()) : !stand && !could(p)) continue;
                    leads = (c.kind == Kind.UNSEEN || at == Kind.UNSEEN) && dx <= 1 && dz <= 1 && Math.abs(p.getY() - into.getY()) <= 1; // (what he can't see lets him through, for all he knows, and there may be ground in it to come from)
                    if (!leads) next(new Step(p.getX(), p.getY(), p.getZ(), stand ? c : made(p.getY(), 0, true, false)));
                    if (leads) { in.add(p.asLong()); todo.add(p.immutable()); } }
            }
            return true;
        } finally { into = null; }
    }
    /** Below the spot, unseen: with his hands he'd get at anything from below, but he doesn't dig up through a floor to see whose it is. */
    private boolean under(BlockPos p) { return !hands.foot && p.getY() < goal.getY(); }
    /** No room over that cell: rock, or the floor somebody would stand on. */
    private boolean roofed(int x, int y, int z) { Kind o = cell(x, y + 1, z).kind; return o == Kind.SHUT || o == Kind.STAND; }
    private boolean could(BlockPos p) { return could(p.getX(), p.getY(), p.getZ()); }
    /** While `sealed` looks: the cell it asks about, and whether a step leads into it. */
    private BlockPos into, first; private boolean leads;
    /** How he moves now, when this way begins where he stands. */
    private Vec3 moving = Vec3.ZERO;

    /** Not back through there: this way goes on from the end of one that came by it. (In his own tunnel he looked through all the caves behind him again for each block, 270 ms.) */
    void behind(Step b) { Step d = new Step(b.x, b.y, b.z, b.c); d.cost = -1; d.done = true; steps.put(BlockPos.asLong(b.x, b.y, b.z), d); }

    /** The clouds he keeps out of, and one that shut him off from somewhere. */
    private List<net.minecraft.world.entity.AreaEffectCloud> clouds; net.minecraft.world.entity.AreaEffectCloud cloud;

    static long key(Step a, Step b) { return a.cell().asLong() * 31 + b.cell().asLong(); }
    private void add(Step from, int x, int y, int z, Cell c, double ticks) {
        if (into != null) { leads |= x == into.getX() && y == into.getY() && z == into.getZ(); return; }
        boolean beside = x != from.x || z != from.z;
        if (c.kind == Kind.UNSEEN && (from.c.dug || beside && !from.c.wet && roofed(x, y, z))) { // (what he can't see past rock is rock, for all he knows; and so is what's roofed. Beside a step up of soul sand he went from one such cell to the next, 60 s on end)
            if (hands.foot || x != from.x && z != from.z) return; c = new Cell(); c.kind = Kind.UNSEEN; c.dug = true; ticks = 2 * stone + RUN;
        }
        if (clouds == null) clouds = Cloud.bad(g); var in = clouds.isEmpty() ? null : Cloud.shuts(clouds, from.at(), new Vec3(x + 0.5, c.floor, z + 0.5)); if (in != null) { cloud = in; return; }
        double cost = from.cost + ticks * c.slow + (c.door ? 6 : 0); long k = BlockPos.asLong(x, y, z); Step s = steps.get(k); if (s != null && s.cost <= cost) return;
        double air = c.kind == Kind.SWIM && cell(x, y + 1, z).kind != Kind.AIR ? from.air - ticks : 300; if ((air < 20 || c.kind == Kind.UNSEEN && from.air < 180 /* (there and back on one breath: Reflex turns him round then) */) && body.reflex.breathes() /* (else there's none to turn round to: held where he was, he drowned three blocks from ground he could have dug his way out from, death 5 of 12-23) */) { breath = true; return; }
        s = new Step(x, y, z, c); s.from = from; boolean falls = c.set && x == from.x && z == from.z && from.fell < hands.falls; s.put = from.put + (c.set && !falls ? 1 : 0); s.fell = from.fell + (falls ? 1 : 0); if (!bad.isEmpty() && bad.contains(key(from, s)) || pressed(g, hands.full, from, s)) return;
        double risk = past(hands.full, from.at(), s.at()); Step had = steps.get(k); if (risk == Double.POSITIVE_INFINITY || had != null && had.cost <= cost + risk) return;
        s.risk = from.risk + risk; s.cost = cost + risk; s.air = air; s.left = left(x, y, z, null, stone); if (c.kind == Kind.UNSEEN) { double on = past(hands.full, s.at(), goal.getCenter()); s.more = left(x, y, z, c, stone) - s.left + (c.dug ? 0 : hands.lost) + (on < 1e9 ? on : 0); /* (round that corner stand two he has heard) */ } steps.put(k, s); open.add(s);
    }

    // ------------------------------------------------------------------ with his hands

    private final Long2DoubleOpenHashMap prices = new Long2DoubleOpenHashMap();
    /** Ticks to have that block out of his way: 0 when nothing's there; no end to it when it won't break, is somebody's, has something in it (a chest, a spawner), or holds lava back. */
    private double price(int x, int y, int z) {
        long k = BlockPos.asLong(x, y, z); if (prices.containsKey(k)) return prices.get(k); BlockPos p = new BlockPos(x, y, z); double v = Double.POSITIVE_INFINITY;
        if (cell(x, y, z).kind == Kind.UNSEEN) v = stone; // (rock, for all he knows)
        else { BlockState s = l.getBlockState(p); float hard = s.getDestroySpeed(l, p); boolean lava = harms(s); for (Direction d : Direction.values()) lava |= d != Direction.DOWN && FarSight.there(l, x + d.getStepX() >> 4, z + d.getStepZ() >> 4) && l.getFluidState(p.relative(d)).is(FluidTags.LAVA) && cell(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()).kind != Kind.UNSEEN;
            if (!lava && shape(s, p).high == 0) v = 0; else if (!lava && hard >= 0 && !s.hasBlockEntity() && (hands.theirs || Owners.stays(g, p) == null)) v = Dig.ticks(g, s, hard, g.getInventory().getItem(Dig.tool(g, s, null))) + NEAT; }
        prices.put(k, v); return v;
    }
    /** How high the block under that cell is, what he'd stand on; 0: nothing, or nothing to stand on; -1: he can't see. */
    private double floor(int x, int y, int z) { if (cell(x, y - 1, z).kind == Kind.UNSEEN) return -1; BlockState s = l.getBlockState(q.set(x, y - 1, z)); double h = shape(s, q).high; return harms(s) || h > 1.01 || h < 0.4 ? 0 : h; }
    private static Cell made(int y, double floor, boolean dug, boolean set) { Cell c = new Cell(); c.kind = Kind.STAND; c.floor = floor > 0 ? y - 1 + floor : y; c.dug = dug; c.set = set; return c; }
    /** His hands could make him room to stand there. */
    private boolean could(int x, int y, int z) { return !hands.foot && price(x, y, z) + price(x, y + 1, z) < 1e6 && (hands.blocks + hands.falls > 0 || floor(x, y, z) != 0); }

    /** Through blocks one up, level or one down; over a gap on a block of his (not from one lower than a whole one: leaning out he stands in that block's room himself); straight up on one. (Straight down only onto what he sees: else he falls into he doesn't know what.) */
    private void work(Step s) {
        int x = s.x, y = feet(s), z = s.z; if (hands.foot) return;
        if (s.c.kind == Kind.SWIM && cell(x, y + 1, z).kind == Kind.AIR) for (int i = 0; i < 4; i++) { // (his head out of the water: up into the bank, a fifth as fast as on the ground)
            int tx = x + DX[i], tz = z + DZ[i]; double dig = 5 * (price(tx, y + 1, tz) + price(tx, y + 2, tz) + price(x, y + 2, z)), under = floor(tx, y + 1, tz); if (dig > 0 && dig < 1e6 && under > 0 && cell(tx, y + 1, tz).kind != Kind.UNSEEN) add(s, tx, y + 1, tz, made(y + 1, under, true, false), dig + RUN + 3);
        }
        if (s.c.kind != Kind.STAND) return; boolean flat = s.c.floor - y < 0.01, has = s.put < hands.blocks && flat;
        for (int i = 0; i < 4; i++) for (int up = -1; up <= 1; up++) {
            int tx = x + DX[i], tz = z + DZ[i], ty = y + up; double dig = price(tx, ty, tz) + price(tx, ty + 1, tz) + (up > 0 ? price(x, y + 2, z) + (s.c.low ? price(x, y + 1, z) : 0) : up < 0 ? price(tx, y + 1, tz) : 0); if (dig > 1e6 || cell(tx, ty, tz).kind == Kind.UNSEEN) continue;
            double under = floor(tx, ty, tz); boolean set = up == 0 && has && s.c.floor == y && under == 0 && l.getBlockState(q.set(tx, ty - 1, tz)).canBeReplaced() && l.getFluidState(q.set(tx, ty, tz)).isEmpty();
            if (cell(tx, ty, tz).lying) { Cell w = new Cell(); w.kind = Kind.SWIM; w.floor = ty; w.dug = true; if (up == 0) add(s, tx, ty, tz, w, dig + 2.5 * RUN); } // (upright he only gets into it with the block over it gone)
            else if (set || dig > 0 && under != 0) add(s, tx, ty, tz, made(ty, under, dig > 0, set), dig + (set ? 7 + NEAT : up > 0 ? RUN + 3 : RUN));
        }
        double over = price(x, y + 2, z) + (s.c.low ? price(x, y + 1, z) : 0), below = price(x, y - 1, z), deep = floor(x, y - 1, z); if ((has || flat && s.fell < hands.falls) && over < 1e6 && l.getBlockState(q.set(x, y, z)).canBeReplaced()) add(s, x, y + 1, z, made(y + 1, 0, over > 0, true), over + 9 + NEAT);
        // shortcut: not straight down through such a low block (it'd be the cell he's in already), but down beside it; worth a cell of its own if he ever has to in a shaft
        if (!s.c.wet && y == s.y && below > 0 && below < 1e6 && deep > 0) add(s, x, y - 1, z, made(y - 1, deep, true, false), below + 5);
    }
    /** The level his feet are at: on soul sand, mud, a path or a field, a little lower than a block, the one over it. (He had no hands on those: in a hollow of soul sand there was no way for him.) */
    private static int feet(Step s) { return s.c.floor > s.y + 0.6 ? s.y + 1 : s.y; }
    /** What still fills the room he needs to go from a to b, the top first: solid, and not a door. */
    static List<BlockPos> inWay(ClaudeEntity g, Step a, Step b) {
        List<BlockPos> out = new ArrayList<>(); if (!b.c.dug && !b.c.set) return out; Way w = new Way(g); boolean same = a.x == b.x && a.z == b.z; int at = feet(a);
        if (b.y > at) for (int y = b.y + 1; y > (a.c.low ? at : at + 1); y--) w.solid(out, a.x, y, a.z);
        if (!same) for (int y = Math.max(at, b.y) + 1; y >= b.y; y--) w.solid(out, b.x, y, b.z); else if (b.y < at) w.solid(out, b.x, b.y, b.z);
        return out;
    }
    private void solid(List<BlockPos> out, int x, int y, int z) { BlockPos p = new BlockPos(x, y, z); if (shape(l.getBlockState(p), p).high > 0) out.add(p); }
    /** His block is still to go under it. */
    static boolean bare(ClaudeEntity g, Step b) { return b.c.set && g.level().getBlockState(b.under()).getCollisionShape(g.level(), b.under()).isEmpty(); }

    /** He has dug it out, and there's nothing in it to stand on. (Death 38: the rock under his next step was a ledge one block thick, 28 blocks of air under it.) */
    static boolean hollow(ClaudeEntity g, Step a, Step b) { if (!b.c.dug || b.c.set || !inWay(g, a, b).isEmpty()) return false; Cell c = now(g, b); return c.kind == Kind.AIR || !c.open(); }

    private void next(Step s) {
        work(s);
        int x = s.x, y = s.y, z = s.z; Cell c = s.c; double h = c.floor; boolean swims = c.kind == Kind.SWIM, climbs = c.kind == Kind.CLIMB, up1 = cell(x, y + 1, z).open(); // (up1: room over him to jump)
        Cell o = cell(x, y + 1, z); double head = swims || o.kind != Kind.SHUT || o.at.getY() != y + 2 ? 9 : y + 2 + shape(o.why, o.at).low - h - 1.8; // (how far up he gets before his head is at the roof: half a step takes that room here, not there)
        double pace = c.wet ? 2.5 * RUN : swims ? swim : RUN; if (cell(x, y + 1, z).kind == Kind.UNSEEN) add(s, x, y + 1, z, cell(x, y + 1, z), 1); // (is there room over it? he goes there and looks)
        if (swims || climbs) {
            Cell u = cell(x, y + 1, z), d = cell(x, y - 1, z);
            int pull = pull(x, y, z); if (u.kind == Kind.SWIM && (flat || !u.lying) || u.kind == Kind.CLIMB) add(s, x, y + 1, z, u, u.kind == Kind.SWIM ? pull < 0 ? 12 : swim : 8.5); // (0.2 up a tick on a ladder, less the fall: 0.1176)
            if (pull <= 0 && (d.kind == Kind.SWIM || d.kind == Kind.CLIMB || climbs && d.kind == Kind.STAND)) add(s, x, y - 1, z, d, d.kind == Kind.SWIM ? swim : 6.7);
        }
        for (int i = 0; i < 8; i++) {
            int dx = DX[i], dz = DZ[i], tx = x + dx, tz = z + dz; boolean diagonal = i > 3; double len = diagonal ? 1.4142 : 1;
            if (diagonal && (c.low || !roomy(tx, y, z) || !roomy(x, y, tz))) continue; // (no corner in the way)
            Cell t = cell(tx, y, tz), over = cell(tx, y + 1, tz);
            if (over.kind == Kind.STAND || over.kind == Kind.CLIMB) {
                double rise = over.floor - h; boolean walk = rise <= 0.6 || t.stair;
                if (rise <= 1.25 && (walk && !c.low && Math.min(rise, 0.5) <= head || up1 && !over.low) && (!diagonal || cell(tx, y + 1, z).open() && cell(x, y + 1, tz).open())) add(s, tx, y + 1, tz, over, pace * len + (walk ? 0 : 3));
            }
            else if (over.kind == Kind.UNSEEN && t.kind == Kind.SHUT && up1) add(s, tx, y + 1, tz, over, pace * len + 3); // (the top of a ladder, a bank)
            switch (t.kind) {
                case UNSEEN -> add(s, tx, y, tz, t, pace * len);
                case STAND, SWIM, CLIMB -> { double rise = t.floor - h; if (t.lying && !(swims && (flat || c.lying))) { if (swims) tight = new BlockPos(tx, y, tz); continue; } if (rise <= (c.low ? 0.01 : Math.min(0.6, head)) || rise <= 1.25 && up1 && !t.low) add(s, tx, y, tz, t, (t.wet || t.kind == Kind.SWIM && !swims ? 2.5 * RUN : pace) * len + (rise > 0.6 ? 3 : 0)); }
                case AIR -> {
                    if (!c.low) down(s, tx, tz, swims ? h + 1 : h /* (he floats at the top of it: 19.72, not 19, and half a heart was all he had) */, pace * len); // shortcut: crouched he holds on to an edge, so no way leads from under a low roof straight off one; worth it if such a place ever turns up
                    if (!diagonal && c.kind == Kind.STAND && !c.wet && up1) leap(s, dx, dz, h);
                }
                default -> { }
            }
        }
    }
    /** Room for him upright. */
    private boolean roomy(int x, int y, int z) { Cell c = cell(x, y, z); return c.open() && !c.low; }
    /** Which way bubbles take him there: 1 up (over soul sand, too fast to swim down against), -1 down (over magma), 0 none. */
    private int pull(int x, int y, int z) { BlockState s = l.getBlockState(q.set(x, y, z)); return !s.is(Blocks.BUBBLE_COLUMN) ? 0 : s.getValue(BlockStateProperties.DRAG) ? -1 : 1; }
    /** Off an edge, down to what's under it: water at any depth, ground no deeper than does him no harm. */
    private void down(Step s, int x, int z, double h, double ticks) {
        boolean by = Math.abs(x - me.getX()) <= 1 && Math.abs(z - me.getZ()) <= 1;
        for (int y = s.y - 1; y >= l.getMinBuildHeight(); y--) {
            Cell d = cell(x, y, z); if (d.kind == Kind.AIR) continue;
            if (d.kind == Kind.UNSEEN && !hands.foot && h - y > safe) { d = new Cell(); d.kind = Kind.UNSEEN; d.dug = true; } // (that deep only water would do: no better to him than rock. His own bridge hid the next such spot from him with each block, 60 s out over the abyss)
            if (d.kind == Kind.UNSEEN ? !by || s.y - y < 3 : d.kind != Kind.SHUT && (d.kind != Kind.STAND || d.wet || h - d.floor <= safe)) add(s, x, y, z, d, ticks + 3 * Math.sqrt(h - y));
            return;
        }
    }
    /** The blocks he has behind him to run up on, two at most. */
    private int behind(Step s, int dx, int dz) { int n = 0; for (; n < 2; n++) { Cell c = cell(s.x - dx * (n + 1), s.y, s.z - dz * (n + 1)); if (c.kind != Kind.STAND || c.wet || Math.abs(c.floor - s.c.floor) > 0.1) break; } return n; }
    static int behind(ClaudeEntity g, Step s, int dx, int dz) { return new Way(g).behind(s, dx, dz); }
    /** How many blocks of air a sprint-jump clears, by the blocks he has to run up on: 0, 1, 2 or more. */
    private static final int[] CLEARS = {2, 3, 4};
    private void leap(Step s, int dx, int dz, double h) {
        int run = 0, back = behind(s, dx, dz); for (Step a = s; run < 2 && a.from != null && a.from.x == a.x - dx && a.from.z == a.z - dz && a.from.y == a.y && a.from.c.kind == Kind.STAND && !a.from.c.wet; a = a.from) run++;
        if (s.from == null && moving.x * dx + moving.z * dz > 0.13) back = run = 2; // (at a run already)
        if (s.c.slow > 1 || !Keys.fit(g)) return;
        for (int gap = 1; gap <= CLEARS[back]; gap++) {
            int ax = s.x + dx * gap, az = s.z + dz * gap; for (int y = s.y; y <= s.y + 1; y++) if (cell(ax, y, az).kind == Kind.UNSEEN) { add(s, ax, y, az, cell(ax, y, az), gap * RUN); return; }
            if (cell(ax, s.y, az).kind != Kind.AIR || !cell(ax, s.y + 1, az).open()) return;
            for (int y = s.y + 1; y >= s.y - 1; y--) {
                Cell t = cell(ax + dx, y, az + dz); if (t.kind == Kind.AIR || y > s.y && t.kind == Kind.SHUT) continue;
                double rise = t.floor - h; if (t.kind == Kind.UNSEEN) add(s, ax + dx, y, az + dz, t, (gap + 1) * RUN); else if (!t.low && !t.lying && (t.kind == Kind.STAND || t.kind == Kind.SWIM || t.kind == Kind.CLIMB) && (rise <= 0.1 || rise <= 1.25 && gap < CLEARS[back])) add(s, ax + dx, y, az + dz, t, Math.max(12, (gap + 1) * RUN) + (gap <= CLEARS[run] ? 3 : 19)); // (19: he has to go back for his run-up)
                break;
            }
        }
    }

    // ------------------------------------------------------------------ what's in a cell

    private record Shape(double low, double high, boolean stair) { }
    private static final Shape NOTHING = new Shape(9, 0, false);
    /** Over the 0.6 in the middle of the cell, where his body is. shortcut: one shape for a state wherever it stands; a mod's block that takes its shape from its own data reads as its plain one. */
    private static final Map<BlockState, Shape> SHAPES = new IdentityHashMap<>();
    private Shape shape(BlockState s, BlockPos p) {
        if (s.isAir() || opens(s)) return NOTHING;
        return SHAPES.computeIfAbsent(s, k -> { double low = 9, high = 0; boolean stair = false;
            for (AABB b : s.getCollisionShape(l, p).toAabbs()) { stair |= b.maxY <= 0.6; if (b.maxX > 0.2 && b.minX < 0.8 && b.maxZ > 0.2 && b.minZ < 0.8) { low = Math.min(low, b.minY); high = Math.max(high, b.maxY); } }
            return new Shape(low, high, stair && high > 0.6); });
    }
    /** A shut door or gate his hand opens. */
    static boolean opens(BlockState s) { return (s.getBlock() instanceof DoorBlock d && d.type().canOpenByHand() || s.getBlock() instanceof FenceGateBlock) && !s.getValue(BlockStateProperties.OPEN); }
    private boolean harms(BlockState s) {
        if (s.isAir()) return false;
        if (s.getFluidState().is(FluidTags.LAVA) || s.is(BlockTags.FIRE) || s.is(Blocks.CACTUS) || s.is(Blocks.POWDER_SNOW) || s.is(Blocks.WITHER_ROSE) || CampfireBlock.isLitCampfire(s)) return true;
        PathType t = s.getBlockPathType(l, q, null); return t == PathType.LAVA || t == PathType.DAMAGE_FIRE || t == PathType.DAMAGE_OTHER; // (a mod's block says so itself)
    }

    Cell cell(int x, int y, int z) { long k = BlockPos.asLong(x, y, z); Cell c = cells.get(k); if (c == null) cells.put(k, c = read(x, y, z)); return c; }
    private Cell read(int x, int y, int z) {
        Cell c = new Cell(); c.floor = y; if (y >= l.getMaxBuildHeight()) return c;
        if (y < l.getMinBuildHeight()) { c.kind = Kind.SHUT; return c; }
        if (!FarSight.there(l, x >> 4, z >> 4) || !seen(x, y, z)) { c.kind = Kind.UNSEEN; return c; }
        BlockState s = l.getBlockState(q.set(x, y, z)); if (harms(s)) return shut(c, s); Shape in = shape(s, q); c.stair = in.stair; if (in.high > 0.99) return shut(c, s);
        c.door = opens(s); boolean water = s.getFluidState().is(FluidTags.WATER), floor = in.high > 0; if (floor) c.floor = y + in.high;
        BlockState u = l.getBlockState(q.set(x, y - 1, z));
        if (!floor) { Shape on = shape(u, q); if (u.getBlock() instanceof FenceGateBlock && opens(u)) on = new Shape(0, 1.5, false); if (on.high > 0.99) { floor = true; c.floor = y + on.high - 1; } }
        if (floor && harms(u)) return shut(c, u);
        BlockState head = l.getBlockState(q.set(x, y + 1, z)); boolean deep = head.getFluidState().is(FluidTags.WATER);
        if (water && (!floor || deep)) { c.kind = Kind.SWIM; c.lying = shape(head, q).high > 0; return c; }
        for (int k = 1; y + k < c.floor + 1.8; k++) { BlockState b = l.getBlockState(q.set(x, y + k, z)); double roof = y + k + shape(b, q).low; if (k == 1 && harms(b) || roof < c.floor + (floor && !water && !s.is(BlockTags.CLIMBABLE) ? g.getDimensions(Pose.CROUCHING).height() : 1.8)) return shut(c, b); c.low |= roof < c.floor + 1.8; }
        c.kind = s.is(BlockTags.CLIMBABLE) ? Kind.CLIMB : floor ? Kind.STAND : Kind.AIR; c.wet = water;
        if (floor) { float f = u.getBlock().getSpeedFactor(); c.slow = u.is(Blocks.MAGMA_BLOCK) ? 4 : f < 1 ? 1 / f : 1; }
        if (c.low) c.slow *= 1.3 / g.getAttributeValue(Attributes.SNEAKING_SPEED);
        if (s.is(Blocks.COBWEB)) c.slow = 10; else if (s.is(Blocks.SWEET_BERRY_BUSH)) c.slow = 4;
        return c;
    }
    private Cell shut(Cell c, BlockState why) { c.kind = Kind.SHUT; c.why = why; c.at = q.immutable(); return c; }

    static boolean seen(ClaudeEntity g, BlockPos p) { return new Way(g).seen(p.getX(), p.getY(), p.getZ()); }
    /** He has seen that cell, or sees it from where he stands (or leaning out from there), or he's in it. */
    boolean seen(int x, int y, int z) {
        if (body.seen.has(x, y, z)) return true;
        int dx = Math.abs(x - me.getX()), dy = y - me.getY(), dz = Math.abs(z - me.getZ()); boolean by = dx == 0 && dz == 0 && dy >= 0 && dy <= 1;
        for (int i = 0; i < eyes.size() && !by && (i == 0 || dy <= 0 && dx + dz <= 12); i++) {
            Vec3 e = eyes.get(i), at = new Vec3(x + 0.5, y + 0.5, z + 0.5), d = at.subtract(e); by = Perception.clear(l, e, at); // (its middle, or just inside one of the faces it turns to him: all there is to see of a solid one)
            for (int f = 0; f < 3 && !by; f++) { double far = f == 0 ? d.x : f == 1 ? d.y : d.z; if (Math.abs(far) > 0.51) { double s = -0.49 * Math.signum(far); by = Perception.clear(l, e, at.add(f == 0 ? s : 0, f == 1 ? s : 0, f == 2 ? s : 0)); } }
        }
        if (by) body.seen.add(x, y, z); return by;
    }
}
