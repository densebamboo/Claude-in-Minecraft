package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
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
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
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
        Kind kind = Kind.AIR; double floor, slow = 1; boolean stair, door, wet, low, lying, /** A ship's block is in it: nothing of the land, he doesn't dig there. */ deck; BlockState why; BlockPos at;
        /** His hands' doing: something had to go to stand there, a block of his had to go under it. */
        boolean dug, set, /** Sand or gravel with nothing to hold it: whatever moves beside it, down it goes. */ loose, /** He comes down there into his own bucket of water. */ poured, /** His block out over an edge, and what's under it he can't see yet. */ blind, /** A portal with nothing under it: it takes him at a touch, he needs no ground there. (12-24 03:40, the End's: "there's nothing to stand on".) */ out;
        boolean open() { return kind != Kind.SHUT && kind != Kind.UNSEEN; }
        boolean same(Cell o) { return kind == o.kind && door == o.door && low == o.low && Math.abs(floor - o.floor) < 0.01; }
    }
    static final class Step {
        final int x, y, z; final Cell c; Step from; double cost, /** Of `cost`, what is price and not time: whom it leads him near. */ risk, left, air, /** On top of `left` where he hasn't seen: rock that may be there, and what he has lost looking. */ more, /** Health his falls have taken to here. */ hurt, /** In a `Back`: his ticks to there. */ mine; /** What he has dropped to here at more than a step at a time and not come up again: nothing leads back up there. */ int sunk; /** Blocks he has set to here: of those that stay anywhere, and of those that fall. */ int put, fell; /** How many cells on the water still follows him into what he digs. */ int flow; boolean done, /** Past something dear, a wall say that somebody built. */ in;
        Step(int x, int y, int z, Cell c) { this.x = x; this.y = y; this.z = z; this.c = c; }
        BlockPos cell() { return new BlockPos(x, y, z); }
        Vec3 at() { return new Vec3(x + 0.5, c.floor, z + 0.5); }
        BlockPos under() { return new BlockPos(x, y - 1, z); }
    }
    /** What his hands may do on the way, and with how many blocks; falls: how many more that are only good straight up. full: what he backs off from. lost: ticks this walk has taken so far without getting him nearer; vain: how many times the straight line that was; idle: ticks since he was last nearer to it than ever. */
    record Hands(boolean foot, int blocks, int falls, double lost, double vain, double idle, List<Shy> full) { }
    /** One he keeps off from. price: in ticks, what it costs him to come as near as `off`, and out from there the less the farther (half at twice that). Without end (he backs off from it): no step nearer than `off`, unless it leads away; off below 0: none that goes into the box, or further in. */
    record Shy(AABB box, double off, double price) { }
    /** What it costs him to go straight from a to b past them. shortcut: walls between don't count; that's a detour of a few blocks round one that couldn't get at him. */
    private static double past(List<Shy> all, Vec3 a, Vec3 b) {
        double sum = 0; for (Shy f : all) { Vec3 c = f.box.getCenter(), ab = b.subtract(a); double from = a.distanceTo(c), to = b.distanceTo(c); if (f.price == Double.POSITIVE_INFINITY) { if (f.off < 0 ? f.box.clip(a, b).isPresent() || f.box.contains(b) && to < from : to < f.off && to < from) return f.price; continue; }
            to = a.add(ab.scale(Math.clamp(c.subtract(a).dot(ab) / Math.max(1e-6, ab.lengthSqr()), 0, 1))).distanceTo(c); sum += f.price * (f.off / Math.max(f.off, to) - f.off / Math.max(f.off, from)); } return sum;
    }
    /** A step up where that one stands: on the level he pushes past a mob, here it holds him where he jumps. */
    static boolean pressed(ClaudeEntity g, List<Shy> full, Step a, Step b) { if (full.isEmpty() || b.c.floor <= a.c.floor + 0.6) return false; var size = g.getDimensions(net.minecraft.world.entity.Pose.STANDING); AABB x = size.makeBoundingBox(a.at()), y = size.makeBoundingBox(b.at()); return full.stream().anyMatch(f -> f.price == Double.POSITIVE_INFINITY && (x.intersects(f.box) || y.intersects(f.box))); }
    /** The ticks to dig one block wide through what he sees between him and it, down to it (it's under ground he sees) or up (he's under a roof himself). */
    private double rock; private boolean down, lid;
    /** How much of the straight line to it he sees is open air over what would kill him, by how far from it: that's to be bridged, or gone round, wherever he goes on from. (Run 7, 12-24 17:56:55: the fortress in sight 120 off over lava, 350 blocks on him. Each corner of the cliff he couldn't see looked like a run over there, each stone in it like rock all the way: 105 s he hollowed it out) */
    private int[] gulf = {0};
    /** The goal itself: then only behind what he hasn't seen may be rock. */
    private boolean seen;
    private Hands hands = new Hands(true, 0, 0, 0, 0, 0, List.of()); private double stone; private Predicate<Vec3> ok;

    private final ClaudeEntity g; final ServerLevel l; /** How far his eyes get now. */ private final double far; final Body body; private final BlockPos goal, me; private final double within, safe; private final LongSet bad; private final List<Vec3> eyes = new ArrayList<>();
    private final Long2ObjectOpenHashMap<Cell> cells = new Long2ObjectOpenHashMap<>(); private final Long2ObjectOpenHashMap<Step> steps = new Long2ObjectOpenHashMap<>();
    /** How hard he presses toward it: twice as hard each time the search has doubled. (With a whole hill he knew it went to 343,000 steps for the next three blocks: 700 of 831 s he stood.) */
    private int keen = 1;
    private final PriorityQueue<Step> open = new PriorityQueue<>((a, b) -> { int c = Double.compare(a.cost + keen * a.left + a.more, b.cost + keen * b.left + b.more); return c != 0 ? c : Double.compare(a.left, b.left); });
    private final BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
    private boolean over, /** On foot, over what he has seen, and no spot round it does: that's over before it begins. (Main, 12-25 03:10:59: all the land he knew looked through for the next block of his tunnel, 3.5 s, and for the one after it again) */ blind; private Step near; private long took, longest;
    /** What the search has cost, for the log. */
    String cost() { return steps.size() + " steps and " + cells.size() + " cells looked at, " + took / 1000000 + " ms, at most " + longest / 1000000 + " in a tick"; }
    /** Where the way ends once `run` says it's over; null: there is none. */
    Step end;
    /** Where he goes is a portal like that itself (Cell.out): only then into one. */
    private boolean leaves;

    /** bad: steps his body has found it can't take from where it stood (Walk). */
    Way(ClaudeEntity g, Step from, BlockPos goal, double within, Predicate<Vec3> ok, LongSet bad, Hands hands) {
        this.hands = hands; this.ok = ok; this.g = g; l = g.serverLevel(); far = sight(g); flat = Keys.fit(g); swim = (flat ? 1.43 : 2.8) * RUN;
        BlockState most = l.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator n ? n.generatorSettings().value().defaultBlock() : Blocks.STONE.defaultBlockState(); // (what this world is made of)
        stone = Dig.ticks(g, most, most.getDestroySpeed(l, goal), Dig.best(g, most)) + NEAT;
        body = Body.of(g); this.goal = goal; this.within = within; this.bad = bad; me = g.blockPosition(); safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        Vec3 eye = g.getEyePosition(); eyes.add(eye); for (int k = 0; k < 4; k++) { Vec3 e = eye.add(k == 0 ? 0.79 : k == 1 ? -0.79 : 0, -0.35, k == 2 ? 0.79 : k == 3 ? -0.79 : 0); if (Perception.clear(l, eye, e) && !state(BlockPos.containing(e)).canOcclude()) eyes.add(e); } // (leaning over an edge, sneaking)
        Cell now = cell(from.x, from.y, from.z); Step s = new Step(from.x, from.y, from.z, (from.c.dug || from.c.set) && !(from.cell().equals(me) && now.kind == Kind.SWIM && !now.lying) ? from.c : now); /* (he's in it, and the water has come in: he took it for dry, air a second off, and dug on till he drowned; stage 3215) */ s.put = from.put; s.fell = from.fell; s.sunk = from.sunk; sore = s.hurt = from.hurt; if (s.c.kind == Kind.UNSEEN || s.c.kind == Kind.SHUT) { s.c.kind = Kind.STAND; s.c.floor = from.c.floor; }
        if (hands.foot && hands.lost == Double.POSITIVE_INFINITY && ok != null && within <= 6 && !there(s) && BlockPos.betweenClosedStream(goal.offset(-6, -6, -6), goal.offset(6, 6, 6)).noneMatch(p -> { Cell c = cell(p.getX(), p.getY(), p.getZ()); return c.kind != Kind.UNSEEN && c.kind != Kind.AIR && c.kind != Kind.SHUT && there(new Step(p.getX(), p.getY(), p.getZ(), c)); })) blind = over = true;
        leaves = cell(goal.getX(), goal.getY(), goal.getZ()).out; Kind there = cell(goal.getX(), goal.getY(), goal.getZ()).kind; seen = there != Kind.UNSEEN;
        if (within < 1 && there == Kind.SHUT && built() != null) { sealed = true; this.hands = new Hands(true, 0, 0, 0, 0, 0, hands.full); } // (round it there's no way here, so any price was paid: he dug his own post to stand in it. `dig` is his to say)
        boolean cave = seen && there != Kind.SHUT; int y = goal.getY(), top = cave ? me.getY() : l.getMaxBuildHeight(), n = 0; double last = there == Kind.SHUT ? Math.max(price(goal.getX(), y, goal.getZ()), price(goal.getX(), y + 1, goal.getZ())) /* (too low for him: it is what is over it) */ : 0; Kind o;
        if (cave) while (y < top && cell(goal.getX(), y + 1, goal.getZ()).open()) y++;
        if (cave || !hands.foot) while (++y < top && ((o = cell(goal.getX(), y, goal.getZ()).kind) == Kind.SHUT || o == Kind.UNSEEN && (!cave || last > 0))) { n++; if (o == Kind.SHUT) { rock += n * (last = price(goal.getX(), y, goal.getZ())); n = 0; } } // (up from it to the first he knows is open; what he hasn't seen in between is like what he sees over it)
        if (seen && n > 0) rock += n * last;
        if (lid = !(down = rock > 0)) rock = over(me);
        Vec3 far = s.cell().getCenter().subtract(goal.getCenter()); int[] air = new int[(int) Math.max(Math.abs(far.x), Math.abs(far.z)) + 1];
        for (int i = 1; i < air.length; i++) { BlockPos p = BlockPos.containing(goal.getCenter().add(far.scale(i / (air.length - 1.0)))); air[i] = air[i - 1] + (cell(p.getX(), p.getY(), p.getZ()).kind == Kind.AIR && deadly(p.atY(Math.min(p.getY(), goal.getY()) - 1)) ? 1 : 0); } // (over ground as high as the goal he climbs down and walks: off a tower he set a bridge of eight)
        if (air[air.length - 1] <= hands.blocks) gulf = air;
        first = s.cell(); if (from.from == null) moving = g.getDeltaMovement(); if (g.isUnderWater()) s.flow = from.flow; /* (dug this moment, the water a tick off: dry, it said, and he dug on out of breath) */ s.air = under(s) || s.flow > 0 ? g.getAirSupply() : 300; s.left = left(s.x, s.y, s.z, null, stone); near = s; steps.put(BlockPos.asLong(s.x, s.y, s.z), s); open.add(s);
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
        Cell under = w.cell(b.getX(), b.getY() - 1, b.getZ()); if (under.kind == Kind.STAND && g.getY() - under.floor < 1.3) return new Step(b.getX(), b.getY() - 1, b.getZ(), under); // (in a jump: where he comes down again. In a stair of one block's width there was "no way" to the spot under his feet, and the tunnel was over)
        Cell c = new Cell(); c.kind = Kind.STAND; c.floor = g.getY(); return new Step(b.getX(), b.getY(), b.getZ(), c); // (pressed into something odd: from where he is)
    }
    /** shortcut: under water the whole 96 at once, where his eyes take half a minute to get used to it. With those, the edge of what he sees is always farther than half a breath, and he turned back 10 blocks along a way of 56 (stage 3211): first `add` has to let him swim up to that half and look again. */
    private static double sight(ClaudeEntity g) { return g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? 96 : com.claudemod.entity.life.FarSight.reach(g); }
    Way(ClaudeEntity g) { this.g = g; l = g.serverLevel(); far = sight(g); body = Body.of(g); goal = me = g.blockPosition(); flat = Keys.fit(g); swim = (flat ? 1.43 : 2.8) * RUN; within = safe = 0; bad = null; eyes.add(g.getEyePosition()); }
    /** He sees by now that there's nothing there for him to go on by: rock, air, or no room over it. */
    static boolean nothing(ClaudeEntity g, Step s) { Way w = new Way(g); Kind k = w.cell(s.x, s.y, s.z).kind; return k == Kind.SHUT || k == Kind.AIR || k == Kind.UNSEEN && w.roofed(s.from, s.x, s.y, s.z); }
    /** Right over water, or over a block that's not quite full (farmland, a path, a slab): there he floats or stands with his feet in the cell under it, nobody gets nearer. (His body names the one over the water when his breath runs out, and he went by it and back down. And for a crop he looked for a way up to it through all he hadn't seen yet, under a beach too) */
    static boolean over(ClaudeEntity g, BlockPos p) { Way w = new Way(g); Cell c = w.cell(p.getX(), p.getY() - 1, p.getZ()); return c.kind == Kind.SWIM || c.wet ? w.state(p).isAir() && seen(g, p) /* (a pocket of air one high: no room to stand in it, but his head is in it) */ : c.kind == Kind.STAND && c.floor >= p.getY() - 0.5 && w.cell(p.getX(), p.getY(), p.getZ()).kind == Kind.AIR; }
    /** A spot to stand on or to come up at, with no water in it. */
    boolean dry(BlockPos p) { Cell c = cell(p.getX(), p.getY(), p.getZ()); return c.kind != Kind.SHUT && c.kind != Kind.UNSEEN && c.kind != Kind.SWIM && !c.wet; }
    /** A cell as it is now. */
    static Cell now(ClaudeEntity g, Step s) { return new Way(g).cell(s.x, s.y, s.z); }

    /** That long at it. True: over. */
    boolean run(long ns) {
        long t = System.nanoTime(); try {
        for (int n = 1; !over; n++) {
            if (steps.size() > 4000 * keen) {
                if (keen > 2 && sealed == null && open.stream().anyMatch(s -> !s.done && s.c.kind == Kind.UNSEEN) && !shut(t + ns)) return false; keen *= 2; List<Step> all = new ArrayList<>(open); open.clear(); open.addAll(all);
                if (keen > 4 && (end = least()) != null) { if (sealed) end = null; else if (back == null || !seen) { over = true; break; } else { best = end; end = null; } } // (long enough: the best he's found so far, and he looks again from there, if there's no way he knows)
            }
            if (best != null && along == null) { if (!back.meets(this, t + ns)) return false; if (!along()) { end = best; over = true; break; } }
            if (hope > 0 && steps.size() > asked) { // (as good as it looked last time is good enough. In a tunnel of his own he looked 16,000 steps far at each block, a second on the spot, and then went on as before, 12-24 19:42)
                Step u = least(); if (u != null && sealed == null && !shut(t + ns)) return false; asked += 1000;
                if (u != null && !sealed) { end = u; if (enough = over = time() <= hope) break; end = null; }
            }
            Step s = open.poll(); if (s == null) { if (along != null) broke(); end = best; over = true; break; }
            if (s.done) continue; if (s.c.kind == Kind.UNSEEN && sealed == null && !shut(t + ns)) { open.add(s); return false; } s.done = true;
            if (s.c.kind != Kind.UNSEEN && s.c.kind != Kind.AIR && goal.distToLowCornerSqr(s.x, s.y, s.z) < goal.distToLowCornerSqr(near.x, near.y, near.z)) near = s;
            if (s.c.kind == Kind.UNSEEN || s.c.kind != Kind.AIR && there(s)) { if (s.c.kind != Kind.UNSEEN || !sealed) end = s; over = true; break; }
            next(s);
            if (n % 8 == 0 && System.nanoTime() - t > ns) return false;
        }
        return true; } finally { t = System.nanoTime() - t; took += t; longest = Math.max(longest, t); }
    }
    /** So many ticks from here on are good enough; 0: only the best will do. */
    double hope; private boolean enough; private int asked = 1000;
    boolean enough() { return enough; }
    private Step least() { return open.stream().filter(s -> !s.done && s.c.kind == Kind.UNSEEN).min(Comparator.comparingDouble(s -> s.cost + s.left + s.more)).orElse(null); }
    /** Where he'd go to look on; and the cells round a way that he knows, when that one looks less than 2.5 times as long: then he looks for his steps only there. (Of what he can't see he only knows the least it takes: under 40 s it was 2.7 times that in the dragon run, 258 ways; a known one takes what it says, 1.0 to 1.1 on his Nether land.) */
    private Step best; private LongOpenHashSet along; Back back;
    private boolean along() {
        Step b = back.met; if (b == null) back.lost(this); if (b == null || b.mine + b.cost > 2.5 * (best.cost + best.left + best.more)) return false; along = new LongOpenHashSet(); int n = 0;
        for (Step half : new Step[] {steps.get(b.cell().asLong()), b}) for (Step s = half; s != null; s = s.from, n++) for (BlockPos p : BlockPos.betweenClosed(s.x - 2, s.y - 2, s.z - 2, s.x + 2, s.y + 2, s.z + 2)) along.add(p.asLong());
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] he knows a way to {}: {} cells, {} s; the nearest he can't see looks like {} s; {} cells looked at from there, {} ms (Way.along)", com.claudemod.mind.Job.xyz(goal), n, Math.round((b.mine + b.cost) / 20), Math.round((best.cost + best.left + best.more) / 20), back.to.size(), back.took / 1000000);
        Step a = steps.get(first.asLong()); steps.clear(); open.clear(); keen = 1; a.done = false; steps.put(first.asLong(), a); open.add(a); return true;
    }
    /** That way isn't one after all: where on it his steps end, for the log. */
    private void broke() {
        Step on = null; for (Step b = back.met; b != null; b = b.from) if (steps.containsKey(b.cell().asLong())) on = b;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] the way he knows to {} breaks off: {} (Way.broke)", com.claudemod.mind.Job.xyz(goal), on == null ? "before " + back.met.cell() : java.util.stream.Stream.iterate(on, java.util.Objects::nonNull, b -> b.from).limit(5).map(b -> b.x + " " + b.y + " " + b.z + " " + b.c.kind + (b.c.low ? " low" : "") + " " + state(b.cell()).getBlock().getDescriptionId() + " fell " + b.fell).toList());
    }
    /** From the goal back over what he knows, roughly as he'd walk, swim and fall it: how long from each cell. Kept for all the looks of one walk. (Ore in a cave whose way in he had seen, 155 cells; 168 s he went from one corner he couldn't see to the next, each "13 s in all".) */
    static final class Back {
        final BlockPos goal; final int since; private final Long2ObjectOpenHashMap<Step> to = new Long2ObjectOpenHashMap<>(); private final PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparingDouble(s -> s.cost)); private Step met; private long took;
        Back(BlockPos goal, int since) { this.goal = goal; this.since = since; }
        /** What so deep a drop costs him: the health it takes, or 25 ticks a block down it by blocks of his. (12-24 03:22: he had come up out of a shaft 16 deep, on it he knew no way back, and went west into a cave instead, 1 health.) */
        private static double deep(Way w, int fell) { double hurt = w.harm(Math.max(0, fell - w.safe)); return w.hands.blocks > 0 ? Math.min(hurt, 25 * Math.max(0, fell)) : hurt; }
        /** He knows no way from there: as near as what he knows of it comes to him, for the log. */
        private void lost(Way w) {
            Step on = to.values().stream().filter(s -> s.done && firm(s.c)).min(Comparator.comparingDouble(s -> s.cell().distSqr(w.me))).orElse(null);
            com.claudemod.ClaudeMod.LOGGER.info("[Claude body] he knows no way from {} to him at {}: {} cells looked at from there, {} open; the nearest to him {} (Way.along)", com.claudemod.mind.Job.xyz(goal), com.claudemod.mind.Job.xyz(w.me), to.size(), open.size(), on == null ? "none" : java.util.stream.Stream.iterate(on, java.util.Objects::nonNull, s -> s.from).limit(12).map(s -> s.x + " " + s.y + " " + s.z + " " + s.c.kind).toList());
        }
        private static boolean firm(Cell c) { return c.open() && c.kind != Kind.AIR; }
        /** Till it comes to a cell he gets to: `met`, null if to none. True: over. */
        private boolean meets(Way w, long till) {
            long t = System.nanoTime(); met = null; for (Step s : w.steps.values()) meets(s, to.get(s.cell().asLong()));
            if (to.isEmpty()) { int r = (int) Math.ceil(w.within); for (BlockPos p : BlockPos.betweenClosed(goal.offset(-r, -r, -r), goal.offset(r, r, r))) { Step s = new Step(p.getX(), p.getY(), p.getZ(), w.cell(p.getX(), p.getY(), p.getZ())); boolean hung = s.c.kind == Kind.AIR && w.ok == null && w.hands.blocks > 0; if ((hung || firm(s.c)) && w.there(s)) { s.cost = hung ? 7 + NEAT : 0; to.put(p.asLong(), s); open.add(s); } } } // (hung: on a block of his. 12-24 03:43: beside his own pillar in the shaft there was no ground within two of where he wanted to, so he knew no way there, and died looking for one)
            for (int n = 1; met == null && to.size() < 400_000; n++) {
                Step b = open.poll(); if (b == null) break; if (b.done) continue; b.done = true; meets(w.steps.get(b.cell().asLong()), b);
                boolean air = b.c.kind == Kind.AIR; double pace = RUN * b.c.slow;
                for (int i = 0; i < 4; i++) for (int up = air ? 0 : -1; up <= (air ? 0 : 1); up++) { Cell c = w.cell(b.x + DX[i], b.y + up, b.z + DZ[i]); if (firm(c)) add(b, b.x + DX[i], b.y + up, b.z + DZ[i], c, (b.c.wet || b.c.kind == Kind.SWIM && c.kind != Kind.SWIM ? 2.5 : 1) * pace + (up < 0 ? 3 : 0)); }
                Cell c = w.cell(b.x, b.y + 1, b.z); if (c.kind == Kind.AIR) { if (w.hands.blocks > 0 || b.fell + 1 < w.safe + w.spare()) add(b, b.x, b.y + 1, b.z, c, 1 + deep(w, b.fell + 1) - deep(w, b.fell) + (b.c.kind == Kind.STAND && !b.c.out && !b.c.deck ? w.misses(b.x, b.y, b.z, b.c.floor + 1, 0) : 0)); } else if (!air && (c.kind == Kind.SWIM || c.kind == Kind.CLIMB)) add(b, b.x, b.y + 1, b.z, c, RUN);
                if ((c = w.cell(b.x, b.y - 1, b.z)).kind == b.c.kind && (c.kind == Kind.SWIM || c.kind == Kind.CLIMB)) add(b, b.x, b.y - 1, b.z, c, c.kind == Kind.SWIM ? RUN : 8.5);
                if (n % 16 == 0 && System.nanoTime() > till) { took += System.nanoTime() - t; return false; }
            }
            took += System.nanoTime() - t; return true;
        }
        private void meets(Step s, Step b) { if (s != null && b != null && s.done && b.done && s.cost >= 0 && firm(s.c) && (met == null || s.cost + b.cost < met.mine + met.cost)) { met = b; b.mine = s.cost; } }
        private void add(Step b, int x, int y, int z, Cell c, double ticks) {
            long k = BlockPos.asLong(x, y, z); Step had = to.get(k); if (had != null && had.cost <= b.cost + ticks) return;
            Step s = new Step(x, y, z, c); s.from = b; s.cost = b.cost + ticks; s.fell = c.kind != Kind.AIR ? 0 : b.c.kind == Kind.SWIM ? -999 : b.fell + 1; to.put(k, s); open.add(s);
        }
    }
    private boolean there(Step s) { return Math.sqrt(goal.distToLowCornerSqr(s.x, s.y, s.z)) <= within && (ok == null ? !(s.c.kind == Kind.SWIM && (s.c.lying || state(new BlockPos(s.x, s.y + 1, s.z)).getFluidState().is(FluidTags.WATER)) && dry(goal)) /* (onto a deck, and he ended in the water under it: near enough, through the floor) */ : ok.test(s.at())); }
    /** Every cell he can get to, when there's no way and nothing unseen borders on them: it's none to anything else either that he can't reach from one of these. null: he can't tell. */
    List<BlockPos> all() { return end != null || blind || steps.values().stream().anyMatch(s -> s.c.kind == Kind.UNSEEN) ? null : steps.values().stream().map(Step::cell).toList(); }
    /** The fall that keeps him from a way nearer than this one leads; "": none. */
    String nearest(String how) { return " The nearest you'd get" + how + " is " + Job.xyz(near.cell()) + ", " + Math.round(Math.sqrt(goal.distToLowCornerSqr(near.x, near.y, near.z))) + " blocks from it"; }
    String falls() { return least < left(end.x, end.y, end.z, end.c, stone) ? drop() : ""; }
    boolean unseen() { return end != null && end.c.kind == Kind.UNSEEN; }
    /** The steps of it, the first where it set out; without the one he hasn't seen. */
    List<Step> steps() { List<Step> out = new ArrayList<>(); for (Step s = unseen() ? end.from : end; s != null; s = s.from) out.add(s); Collections.reverse(out); return out; }

    /** How far straight under the goal he could be, when that's in the open air. 0: it isn't, or there's nothing for him under it. */
    int under() { int n = 0; while (goal.getY() - n > g.level().getMinBuildHeight() && cell(goal.getX(), goal.getY() - n, goal.getZ()).kind == Kind.AIR) n++; return cell(goal.getX(), goal.getY() - n, goal.getZ()).kind == Kind.SHUT ? 0 : n; }

    /** What stands between him and it, when there's no way: as near as he'd get, and what's there. */
    private boolean breath; private BlockPos tight;
    /** In water he lies flat only at a sprint: too hungry for one he stays upright, needs two high, and does a block in ten ticks. */
    private final boolean flat; private final double swim;
    String none(boolean foot) { return none(foot, null); }
    /** why: what keeps his hand from it, seen from a spot. Near enough and still not done, it isn't the way that fails, and he hears that. (36 clicks by a point in three days: "no way there on foot: it's cut off from there", beside his own field, and it was the grass on top of it that took the click. Stage 3993) */
    String none(boolean foot, java.util.function.Function<Vec3, String> why) {
        if (blind) return "of the spots you've seen round " + Job.xyz(goal) + ", none will do for it";
        if (near.cell().equals(goal)) return "you'd get right to " + Job.xyz(goal) + ", but from no spot you'd get to does it work" + drop(); // (`place` right where he stands, no room beside it: "no way there: bedrock is in the way", the one over his head, "the nearest you'd get is ..., 0 blocks from it")
        double off = Math.sqrt(goal.distToLowCornerSqr(near.x, near.y, near.z)); if (ok != null && why != null && off <= within) { String w = why.apply(near.at()); return "you get as near as " + Job.xyz(near.cell()) + (off < 0.1 ? "" : ", " + Math.round(off) + " blocks from it") + ", but from no spot you've seen does it work" + (w.isEmpty() ? "" : ": from there " + w); }
        int dx = Integer.signum(goal.getX() - near.x), dz = Integer.signum(goal.getZ() - near.z); String what = null;
        Cell c = cell(goal.getX(), goal.getY(), goal.getZ());
        if (within < 1 && c.kind == Kind.SHUT) { BlockPos own = built(), at = own == null ? c.at : own; what = name(own == null ? c.why : state(own)) + (at.equals(goal) ? " fills that spot" : " is in the way at " + Job.xyz(at)) + (own == null ? "" : ", part of what " + Owners.work(g, own)); }
        else if (within < 1 && c.kind == Kind.AIR) what = "there's nothing to stand on at " + Job.xyz(goal);
        for (int[] d : new int[][] {{dx, 0}, {0, dz}, {dx, dz}}) for (int y = 0; y < 2 && what == null; y++) { Cell w = cell(near.x + d[0], near.y + y, near.z + d[1]); if (w.kind != Kind.SHUT || w.why == null) continue; BlockPos p = w.at; String stays = Body.stays(g, p); what = name(w.why) + " is in the way at " + Job.xyz(p) + (stays != null ? ", " + stays : holds(p) ? ", and it holds lava back" : ""); }
        for (int[] d : new int[][] {{dx, 0}, {0, dz}}) if (what == null && (d[0] != 0 || d[1] != 0) && cell(near.x + d[0], near.y, near.z + d[1]).kind == Kind.AIR) what = "the ground ends there, toward " + (near.x + d[0]) + " " + near.y + " " + (near.z + d[1]);
        return "no way there " + (foot ? "on foot " : "") + "over what you've seen: " + (what == null ? "it's cut off from there" : what) + "." + nearest("") + (breath ? ". There's more under water, farther than one breath takes you there and back" : "") + (tight != null ? ". At " + Job.xyz(tight) + " the water is one block high: you'd fit through swimming flat, and for that you're too hungry" : "") + drop();
    }
    /** The block there as a stack of its item, with what a mod's keeps of its own that shows on it: its wood, its colour. (What an anvil wrote on it shows only in its window.) */
    static net.minecraft.world.item.ItemStack item(ClaudeEntity g, BlockPos p) {
        BlockState s = g.level().getBlockState(p); var plain = new net.minecraft.world.item.ItemStack(com.claudemod.director.Knowledge.looks(s.getBlock())); if (!s.hasBlockEntity()) return plain;
        try { var i = s.getCloneItemStack(new net.minecraft.world.phys.BlockHitResult(p.getCenter(), Direction.UP, p, false), g.level(), p, g); return i.is(plain.getItem()) && !i.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) ? i : plain; } catch (RuntimeException | LinkageError e) { return plain; } // (a mod's own rule that trips over it)
    }
    /** What stands there, by the name that item bears. */
    static String name(ClaudeEntity g, BlockPos p) { var i = item(g, p); String n = i.getHoverName().getString(); return n.equals(i.getItem().getDefaultInstance().getHoverName().getString()) ? name(g.level().getBlockState(p)) : n.strip().toLowerCase(java.util.Locale.ROOT); }
    static String name(BlockState s) { return com.claudemod.director.Knowledge.looks(s.getBlock()).getName().getString().replaceAll("%(\\d+\\$)?s", "").strip().toLowerCase(java.util.Locale.ROOT); } // (a mod's that leaves room for its wood: "%s%scopper chest")

    /** How many ticks from there, as far as he can tell: a run and a climb or a fall, and the rock he has seen lies between (`rock`), dug the straightest way. A little less than that rock, by a fifth or five seconds of it:
     *  that much he looks about for a better way than digging from where he stands, and no more. Where he can't see (`c`): all rock when he has dug up to it, and this world's own, whatever he digs there (behind tuff the whole rest was tuff to him, and he dug the blob out from end to end before he went into the deepslate round it: run 6, 12-24 13:13, seven minutes and no nearer); in the open (`add`) also what he has lost looking already. */
    private double left(int x, int y, int z, Cell c, double stone) { return left(x, y, z, c, stone, rock); }
    /** What it takes at least to get from there as high as the goal: through rock, unless he sees that it's open up to there; then a climb. (On his way over the snow he went down eight caves in a night: what's behind their next corner looked no farther than the open land beside them, and it was 50 up again, by stairs of his own.) */
    private double over(BlockPos p) {
        int up = goal.getY() - p.getY(); if (up < 3) return 0;
        for (int y = p.getY() + 2; y < goal.getY(); y++) { Cell o = cell(p.getX(), y, p.getZ()); if (o.kind == Kind.UNSEEN || o.kind == Kind.SHUT && (o.why == null || !o.why.is(BlockTags.LEAVES))) return up * stone; }
        return up * RUN;
    }
    /** The same from a spot he can't see yet; and what he drops on the way there he has to come up again by his own hands: 25 ticks a block of his, on foot by stairs he'd have to be let dig. Twice that, as he sees no bottom: it goes as deep again. (Main, 12-26: over open land he went down a hole 50 deep, ledge by ledge, each a little nearer than the way round its rim.) */
    private double over(Step s) { int up = goal.getY() - s.y; return up < 3 ? 0 : Math.max(over(s.from.cell()), 2 * Math.min(up, s.sunk) * (hands.foot ? 3 * stone + RUN : 25)); }
    private double left(int x, int y, int z, Cell c, double stone, double rock) {
        double a = Math.abs(goal.getX() - x), b = Math.abs(goal.getZ() - z), up = goal.getY() - y, high = Math.abs(up), slant = Math.min(a + b, high);
        double dug = Math.max(0, slant * (3 * stone + RUN) + (a + b - slant) * (2 * stone + RUN) + (high - slant) * (up > 0 ? stone + 10 : 3 * stone + RUN) - (ok != null && c != null && c.dug ? 1 : within) * (2 * stone + RUN)); double open = gulf[(int) Math.min(gulf.length - 1, Math.max(a, b))], span = 7 + NEAT + fall(); if (c != null && c.dug) return dug + open * Math.max(0, span - 2 * stone - RUN); // (in rock he sees a thing from right beside it)
        double flat = (Math.max(a, b) + 0.4142 * Math.min(a, b)) * RUN, way = Math.max(0, (c != null && up < 0 ? flat + high * RUN : Math.max(flat, high * (up <= 0 ? 1 : c == null ? RUN : 8.5))) - within * RUN), deep = seen && c == null ? 0 : Math.max(0, Math.min(dug - way, rock * (down ? 3 : 1)));
        return way + deep - Math.min(0.2 * deep, 100) + open * Math.max(0, span / 2.5 - RUN); // (2.5: so much farther he goes for one he knows, `best`)
    }
    /** The ticks it'll take him in all, as far as he can tell (NEAT is a price, not time). */
    double time() {
        double t = end.cost - end.risk + left(end.x, end.y, end.z, unseen() ? end.c : null, stone - NEAT, lid && unseen() && !end.c.dug && end.from != null ? over(end) : rock);
        for (Step s = end; s.from != null; s = s.from) t -= neat(g, s); return t;
    }
    /** The same for the rest of a way, from that step on. */
    static double time(ClaudeEntity g, List<Step> way, int i) { double t = 0; for (Step s : way.subList(i + 1, way.size())) if (s.from != null) t += s.cost - s.risk - s.from.cost + s.from.risk - neat(g, s); return t; }
    /** Of that way, what his hands take. */
    static double hands(ClaudeEntity g, List<Step> way) { return way.stream().filter(s -> s.from != null && (s.c.dug || s.c.set)).mapToDouble(s -> Math.max(0, s.cost - s.risk - s.from.cost + s.from.risk - neat(g, s) - RUN)).sum(); }
    /** And of the rest that he can't see yet, once it goes into the rock. */
    double dark() { return unseen() && end.c.dug ? Math.max(0, left(end.x, end.y, end.z, end.c, stone - NEAT) - RUN * Math.sqrt(goal.distToLowCornerSqr(end.x, end.y, end.z))) : 0; }
    private static double neat(ClaudeEntity g, Step s) { List<BlockPos> dug = s.c.dug && s.c.kind != Kind.UNSEEN ? inWay(g, s.from, s) : List.of(); return NEAT * ((s.c.set ? 1 : 0) + (s.c.dug && s.c.kind == Kind.UNSEEN ? 2 : dug.size())) + dug.stream().mapToDouble(p -> hole(g, p)).sum(); }

    // ------------------------------------------------------------------ from one cell to the next

    static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1}, DZ = {0, 0, 1, -1, 1, -1, 1, -1};

    /** Seen from the goal: nothing leads to it, whatever else he'd go and look at. Then only how near he gets on foot is left to find. */
    private Boolean sealed; private LongOpenHashSet in; private final ArrayDeque<BlockPos> todo = new ArrayDeque<>();
    /** Finds that out, a slice a tick as well (in one go it was up to 95 ms, with the goal deep under him); false: not yet. */
    private boolean shut(long till) { Boolean is = shuts(till); if (is == null) return false; if (sealed = is) hands = new Hands(true, 0, 0, 0, 0, 0, hands.full); return true; }
    private Boolean shuts(long till) {
        int r = (int) within; if (r > (ok == null ? 4 : 8)) return false; /* (that wide it's never walled in: off from a mob he looked at 185,000 cells for it, 0.3 to 0.9 s on the spot) */
        if (in == null) { in = new LongOpenHashSet(); for (BlockPos p : BlockPos.betweenClosed(goal.offset(-r, -r, -r), goal.offset(r, r, r))) if (Math.sqrt(goal.distSqr(p)) <= within) {
            Cell c = cell(p.getX(), p.getY(), p.getZ()); boolean stand = c.open() && c.kind != Kind.AIR;
            if (c.kind == Kind.UNSEEN ? !under(p) && (ok == null || !hands.foot && goal.distSqr(p) <= 1 /* (he digs his way in beside it: Dig.bares) */ || Direction.stream().anyMatch(d -> cell(p.getX() + d.getStepX(), p.getY() + d.getStepY(), p.getZ() + d.getStepZ()).open())) : (stand || could(p)) && (ok == null || ok.test(new Vec3(p.getX() + 0.5, stand ? c.floor : p.getY(), p.getZ() + 0.5)))) { in.add(p.asLong()); todo.add(p.immutable()); }
        } }
        try {
            for (boolean one = false; (into = todo.peek()) != null; one = true) {
                if (one && System.nanoTime() > till) return null; todo.poll();
                Kind at = cell(into.getX(), into.getY(), into.getZ()).kind; if (in.size() > 200 || at == Kind.SWIM || at == Kind.CLIMB || into.equals(first)) return false; // (into water and onto a ladder he can fall from any height: open, then)
                List<BlockPos> round = new ArrayList<>(); for (BlockPos p : BlockPos.betweenClosed(into.offset(-5, -1, -5), into.offset(5, 3, 5))) round.add(p.immutable());
                for (int up = 1; up <= safe + spare() && cell(into.getX(), into.getY() + up, into.getZ()).kind == Kind.AIR; up++) for (int i = 0; i < 8 && up > 3; i++) round.add(into.offset(DX[i], up, DZ[i])); // (and what he'd drop from)
                for (BlockPos p : round) { int dx = Math.abs(p.getX() - into.getX()), dz = Math.abs(p.getZ() - into.getZ()); if (dx > 1 && dz != 0 || dz > 1 && dx != 0 || in.contains(p.asLong())) continue; // (as far as a leap reaches)
                    Cell c = cell(p.getX(), p.getY(), p.getZ()); boolean stand = c.open() && c.kind != Kind.AIR;
                    if (c.kind == Kind.UNSEEN ? under(p) || roofed(null, p.getX(), p.getY(), p.getZ()) : !stand && !could(p)) continue;
                    leads = (c.kind == Kind.UNSEEN || at == Kind.UNSEEN) && dx <= 1 && dz <= 1 && Math.abs(p.getY() - into.getY()) <= 1; // (what he can't see lets him through, for all he knows, and there may be ground in it to come from)
                    if (!leads) next(new Step(p.getX(), p.getY(), p.getZ(), stand ? c : made(p.getY(), 0, true, false)));
                    if (leads) { in.add(p.asLong()); todo.add(p.immutable()); } }
            }
            return true;
        } finally { into = null; }
    }
    /** Below the spot, unseen: with his hands he'd get at anything from below, but he doesn't dig up through a floor to see whose it is. */
    private boolean under(BlockPos p) { return !hands.foot && p.getY() < goal.getY(); }
    /** No room over that cell: rock, or the floor somebody would stand on. (From a block of his down a wall, up to the floor he hangs it from: three down the edge of a gap he took the wall for open, 8 s, against 56 s straight over, laid his block there and pillared back up.) */
    private boolean roofed(Step from, int x, int y, int z) { while (from != null && from.c.set && y + 1 < me.getY() && cell(x, y + 1, z).kind == Kind.UNSEEN) y++; Kind o = cell(x, y + 1, z).kind; return o == Kind.SHUT || o == Kind.STAND; }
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
    private void add(Step from, int x, int y, int z, Cell c, double ticks) { add(from, x, y, z, c, ticks, 0); }
    private void add(Step from, int x, int y, int z, Cell c, double ticks, double hurts) {
        if (c.out && !leaves) return;
        if (along != null && (c.kind == Kind.UNSEEN || !along.contains(BlockPos.asLong(x, y, z)))) return;
        if (c.door) { BlockPos p = new BlockPos(x, y, z); BlockState s = state(p); if (closed(s) && !opens(s) && key(p, from.at().add(0, g.getEyeHeight(Pose.STANDING), 0)) == null) return; } // (from the side its button is on)
        if (into != null) { leads |= x == into.getX() && y == into.getY() && z == into.getZ(); return; }
        if ((c.dug || c.set) && state(q.set(from.x, from.y + 1, from.z)).getBlock() instanceof net.minecraft.world.level.block.Portal) return; // (from in there his crosshair meets nothing but the portal: he stood in his own, held, till he was in the Nether with nothing on, 12-24 08:11:55)
        boolean beside = x != from.x || z != from.z;
        if (c.kind == Kind.UNSEEN && (from.c.dug || beside && !from.c.wet && roofed(from, x, y, z))) { // (what he can't see past rock is rock, for all he knows; and so is what's roofed. Beside a step up of soul sand he went from one such cell to the next, 60 s on end)
            if (hands.foot || x != from.x && z != from.z) return; c = new Cell(); c.kind = Kind.UNSEEN; c.dug = true; ticks = 2 * rock(from) + RUN;
        }
        if (clouds == null) clouds = Cloud.bad(g); var in = clouds.isEmpty() ? null : Cloud.shuts(clouds, from.at(), new Vec3(x + 0.5, c.floor, z + 0.5)); if (in != null) { cloud = in; return; }
        double cost = from.cost + ticks * c.slow + (c.door ? 6 : 0); long k = BlockPos.asLong(x, y, z); Step s = steps.get(k); if (s != null && s.cost <= cost) return;
        double air = c.kind == Kind.SWIM && cell(x, y + 1, z).kind != Kind.AIR || flow(from, y, c) > 0 ? from.air - ticks : 300; if ((air < 20 || c.kind == Kind.UNSEEN && from.air < 180 /* (there and back on one breath: Reflex turns him round then) */) && body.reflex.breathes() /* (else there's none to turn round to: held where he was, he drowned three blocks from ground he could have dug his way out from, death 5 of 12-23) */) { breath = true; return; }
        if (c.kind == Kind.UNSEEN && from.hurt > sore && from.hurt - sore >= spare() / 2) { Step f = from; while (f.from.hurt == from.hurt) f = f.from; steep(f.from, f.from.c.floor - f.c.floor, f.x, f.y, f.z, f.c, from.hurt - sore); return; } // (half of what he has, only to look what's behind it: that's his to say. From the wall of a pool 15 down, 12 health, for a block he then didn't see from there either)
        s = new Step(x, y, z, c); s.from = from; boolean falls = c.set && x == from.x && z == from.z && from.fell < hands.falls; s.put = from.put + (c.set && !falls ? 1 : 0); s.fell = from.fell + (falls ? 1 : 0); s.flow = flow(from, y, c); if (!bad.isEmpty() && bad.contains(key(from, s)) || pressed(g, hands.full, from, s)) return;
        c.blind = beside && c.set && (cell(x, y - 1, z).kind == Kind.UNSEEN || cell(x, y - 2, z).kind == Kind.UNSEEN || cell(x, y - 3, z).kind == Kind.UNSEEN);
        s.hurt = from.hurt + hurts; double risk = past(hands.full, from.at(), s.at()) + (beside && (c.set && deadly(new BlockPos(x, y - 1, z)) /* (into the lava itself too: ten blocks he laid through it, and what's under those he can't see) */ || c.loose && deadly(new BlockPos(x, y - 2, z))) ? fall() : 0) + (air < 300 ? ticks / 20 : 0) /* (under water he's as fast at any depth, but at the top he has air and sees: across open sea he went nine down and up again, down to 2 s of breath) */ + harm(s.hurt) - harm(from.hurt) + (minds ? FIELD * treads(from, s) + undone(from, s) + (c.set ? litter(x, y, z) : 0) : 0) + (c.set && from.c.set && from.from != null && beside && (x - from.x != from.x - from.from.x || z - from.z != from.z - from.from.z) ? NEAT : 0) /* (a bend in his bridge: over an open lake it's as long with one as with ten) */ + (c.kind != Kind.STAND || c.set || c.out || c.deck || from.c.kind == Kind.STAND && Math.abs(x - from.x) < 2 && Math.abs(z - from.z) < 2 && Math.abs(c.floor - from.c.floor) <= 0.6 /* (on foot from beside it) */ ? 0 : misses(x, y, z, from.c.floor, from.hurt)); Step had = steps.get(k); if (risk == Double.POSITIVE_INFINITY || had != null && had.cost <= cost + risk) return;
        s.in = from.in || c.dug && Math.max(price(x, y, z), price(x, y + 1, z)) >= KEPT; s.risk = from.risk + risk; s.cost = cost + risk; s.air = air; s.sunk = from.y - y == 1 ? from.sunk : Math.max(0, from.sunk + from.y - y); s.left = left(x, y, z, null, stone); if (c.kind == Kind.UNSEEN) { double on = past(hands.full, s.at(), goal.getCenter()); s.more = left(x, y, z, c, stone, lid && !c.dug ? over(s) : rock) - s.left + (from.air < 300 ? s.left * (swim / RUN - 1) : 0) /* (from under water: that's water too, for all he knows) */ + (c.dug ? from.in ? 0 : hands.idle /* (round a walled room in the rock he dug from one corner to the next, each as near as the last, three minutes on end: the longer he's no nearer, the less that wall keeps him out) */ : hands.lost + hands.vain * s.left /* (that much farther than it looks it has been so far: he looks round it, not on and on away from it) */) + (on < 1e9 ? on : 0); /* (round that corner stand two he has heard) */ } steps.put(k, s); open.add(s);
    }

    // ------------------------------------------------------------------ with his hands

    private final Long2DoubleOpenHashMap prices = new Long2DoubleOpenHashMap();
    /** Ticks for a block he can't see, coming from there: as for the one he digs out there. (An obsidian tower was common stone to him from the next block on, 42 s each; behind the grass at his bare hands too.) */
    private double rock(Step from) { double t = from.c.dug ? Math.max(price(from.x, from.y, from.z), price(from.x, from.y + 1, from.z)) : 0; return t > 0 && t < 1e6 ? t : stone; }
    /** What stands there; nothing, where the land has gone since he looked (a search goes on over many ticks, and the server waits for each block it has to fetch land for). */
    BlockState state(BlockPos p) { var c = l.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4); return c == null ? Blocks.VOID_AIR.defaultBlockState() : c.getBlockState(p); }
    /** Ticks to have that block out of his way: 0 when nothing's there; no end to it when it won't break, is somebody's, has something in it (a chest, a spawner), or holds lava back. */
    private double price(int x, int y, int z) {
        long k = BlockPos.asLong(x, y, z); if (prices.containsKey(k)) return prices.get(k); BlockPos p = new BlockPos(x, y, z); double v = Double.POSITIVE_INFINITY;
        if (cell(x, y, z).kind == Kind.UNSEEN) v = stone; // (rock, for all he knows)
        else if (!cell(x, y, z).deck) { BlockState s = state(p); float hard = s.getDestroySpeed(l, p); int tool; boolean lava = harms(s) || holds(p);
            if (!lava && shape(s, p).high == 0) v = 0; else if (!lava && hard >= 0 && !s.hasBlockEntity() && (tool = Dig.tool(g, s)) >= 0 && Body.stays(g, p) == null) v = Dig.ticks(g, s, hard, g.getInventory().getItem(tool)) + NEAT + hole(g, p); }
        prices.put(k, v); return v;
    }
    /** What of a building stands where he's to stand; null: nothing. */
    private BlockPos built() { return java.util.stream.Stream.of(goal, goal.above()).filter(p -> price(p.getX(), p.getY(), p.getZ()) > 0 && kept(g, p)).findFirst().orElse(null); }
    /** Built, by him or by whomever, and not only to get on; nor does the job he's on set it again. */
    static boolean kept(ClaudeEntity g, BlockPos p) { var sets = Body.order(g).sets; return Owners.work(g, p) != null && (sets == null || !sets.test(p)); }
    static String names(ClaudeEntity g, List<BlockPos> at) { return at.stream().limit(4).map(p -> Job.id(g.level().getBlockState(p).getBlock().asItem()) + " at " + Job.xyz(p)).collect(java.util.stream.Collectors.joining(", ")) + (at.size() > 4 ? " and " + (at.size() - 4) + " more" : ""); }
    /** What the hole costs him there, in ticks: to come back and close it; or only to set it again, when the job he's on does that by itself. (Main, 12-29 18:24: three slabs to go in a shed he had shut, and two blocks of its wall were dearer than seven of earth and his own floor, where nobody closed the hole. Stage 3175) */
    private static final double KEPT = 200, AGAIN = 10;
    private static double hole(ClaudeEntity g, BlockPos p) { return kept(g, p) ? KEPT : Owners.work(g, p) != null ? AGAIN : 0; }
    /** What a block of his costs where people live, in ticks: he comes back for it, or it stands in somebody's way. By the time of setting it alone four of them were cheaper than the stairs twenty steps off, at every errand in their hall. (01-02: hundreds of them stood about.) */
    private static final double LITTER = 40;
    private final it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap lived = new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap();
    private double litter(int x, int y, int z) { long k = net.minecraft.core.SectionPos.asLong(x >> 4, y >> 4, z >> 4); if (!lived.containsKey(k)) lived.put(k, Owners.lived(g, new BlockPos(x, y, z))); return lived.get(k) ? LITTER : 0; }
    /** What a spot of a field costs him that he treads down, in ticks: to hoe and plant it again, and what had grown there. */
    static final double FIELD = 100;
    /** How surely his landing there treads a field to dirt, and what grows on it off: the game's own odds, how far he fell less half a block. */
    static double treads(BlockState on, double fell) { return on.getBlock() instanceof net.minecraft.world.level.block.FarmBlock ? net.minecraft.util.Mth.clamp(fell - 0.5, 0, 1) : 0; }
    /** The same for a step of a way: a drop, or a leap over a gap, 1.25 high. (Main, 12-28 06:30: three times on his own field.) */
    double treads(Step a, Step b) { return b.c.kind != Kind.STAND || b.c.dug || b.c.set ? 0 : treads(state(b.cell()), a.c.floor - b.c.floor + (Math.hypot(b.x - a.x, b.z - a.z) > 1.5 ? 1.25 : 0)); }
    /** A leap off the end of his own bridge, over what would kill him: as dear as the blocks he leaves out there. (Two short of the far bank he leapt: stage 3602.) */
    private double undone(Step a, Step b) {
        int dx = b.x - a.x, dz = b.z - a.z, n = Math.max(Math.abs(dx), Math.abs(dz)) - 1; if (n < 1 || hands.foot || !a.c.set && !body.set.containsKey(a.under())) return 0;
        return deadly(new BlockPos(a.x + Integer.signum(dx), a.y - 1, a.z + Integer.signum(dz))) ? n * (7 + NEAT + fall()) : 0;
    }
    /** He minds what grows where he comes down, and that his bridge goes all the way: not in a fight, nor on the run. */
    boolean minds;
    /** Not for his hands after all: when he worked his way out he hadn't seen it, and took it for rock. (Bedrock: he dug at it till he was told something else.) */
    static boolean stays(ClaudeEntity g, BlockPos p) { return new Way(g).price(p.getX(), p.getY(), p.getZ()) == Double.POSITIVE_INFINITY; }
    /** Lava he sees comes out where that block was. */
    private boolean holds(BlockPos p) { for (Direction d : Direction.values()) { BlockPos n = p.relative(d); if (d != Direction.DOWN && state(n).getFluidState().is(FluidTags.LAVA) && cell(n.getX(), n.getY(), n.getZ()).kind != Kind.UNSEEN) return true; } return false; }
    /** Ticks to have what comes down out of his way as well, once the block under that cell is gone: sand, gravel, as many as he knows of. */
    private double falls(int x, int y, int z) { double t = 0; for (; cell(x, y, z).kind != Kind.UNSEEN && state(q.set(x, y, z)).getBlock() instanceof net.minecraft.world.level.block.Fallable; y++) t += price(x, y, z); return t; }
    /** What's over his head there comes down on him once it's open, and there's nowhere to step aside: a shaft of his own. */
    private boolean buries(Step s) { return falls(s.x, s.y + 3, s.z) > 0 && (s.from == null || s.from.x == s.x && s.from.z == s.z) && beside(s) == null; }
    /** Beside him there, where he can stand. */
    Vec3 beside(Step s) { for (Direction d : Direction.Plane.HORIZONTAL) { Cell c = cell(s.x + d.getStepX(), s.y, s.z + d.getStepZ()); if (c.kind == Kind.STAND && !c.low) return new Vec3(s.x + d.getStepX() + 0.5, c.floor, s.z + d.getStepZ() + 0.5); } return null; }
    /** How high the block under that cell is, what he'd stand on; 0: nothing, or nothing to stand on; -1: he can't see. */
    private double floor(int x, int y, int z) { if (cell(x, y - 1, z).kind == Kind.UNSEEN) return -1; BlockState s = state(q.set(x, y - 1, z)); double h = shape(s, q).high; return harms(s) || h > 1.01 || h < 0.4 ? 0 : h; }
    private static Cell made(int y, double floor, boolean dug, boolean set) { Cell c = new Cell(); c.kind = Kind.STAND; c.floor = floor > 0 ? y - 1 + floor : y; c.dug = dug; c.set = set; return c; }
    /** His hands could make him room to stand there. */
    private boolean could(int x, int y, int z) { return !hands.foot && price(x, y, z) + price(x, y + 1, z) < 1e6 && (hands.blocks + hands.falls > 0 || floor(x, y, z) != 0); }

    /** Through blocks one up, level or one down; over a gap on a block of his (not from one lower than a whole one: leaning out he stands in that block's room himself); straight up on one. (Straight down only onto what he sees: else he falls into he doesn't know what.) */
    private void work(Step s) {
        int x = s.x, y = feet(s), z = s.z; if (hands.foot) return;
        if (s.c.kind == Kind.SWIM && cell(x, y + 1, z).kind == Kind.AIR) for (int i = 0; i < 4; i++) { // (his head out of the water: up into the bank, a fifth as fast as on the ground)
            int tx = x + DX[i], tz = z + DZ[i]; double dig = 5 * (price(tx, y + 1, tz) + price(tx, y + 2, tz) + price(x, y + 2, z)), under = floor(tx, y + 1, tz); if (dig > 0 && dig < 1e6 && under > 0 && cell(tx, y + 1, tz).kind != Kind.UNSEEN) add(s, tx, y + 1, tz, made(y + 1, under, true, false), dig + RUN + 3);
        }
        if (s.c.kind == Kind.SWIM && !s.c.lying) for (int i = 0; i < 4; i++) { // (or in there through the wall beside him, slower still: death 5, five times "no way there" in 20 s, his breath running out and one stone before him)
            int tx = x + DX[i], tz = z + DZ[i]; double dig = price(tx, y, tz) + price(tx, y + 1, tz), under = floor(tx, y, tz); if (dig > 0 && dig < 1e6 && under != 0 && cell(tx, y, tz).kind != Kind.UNSEEN) add(s, tx, y, tz, made(y, under, true, false), dig * wading(s) + 2.5 * RUN);
        }
        boolean climbs = s.c.kind == Kind.CLIMB, hung = climbs && floor(x, y, z) <= 0; if (s.c.kind != Kind.STAND && !climbs) return; boolean flat = s.c.floor - y < 0.01, has = !climbs && s.put < hands.blocks && flat;
        double slow = hung ? 5 : 1; // (off the ground: Player.getDigSpeed. In a pit with a vine on its wall there was no way out for him, his pickaxe in his hand)
        for (int i = 0; i < 4; i++) for (int up = -1; up <= (hung ? 0 : 1); up++) {
            int tx = x + DX[i], tz = z + DZ[i], ty = y + up; double dig = price(tx, ty, tz) + price(tx, ty + 1, tz) + (up > 0 ? price(x, y + 2, z) + (s.c.low ? price(x, y + 1, z) : 0) : up < 0 ? price(tx, y + 1, tz) : 0); if (dig > 1e6 || cell(tx, ty, tz).kind == Kind.UNSEEN) continue; dig *= slow; if (price(tx, Math.max(y, ty) + 1, tz) > 0) dig += falls(tx, Math.max(y, ty) + 2, tz); if (up > 0 && price(x, y + 2, z) > 0) { if (buries(s)) continue; dig += falls(x, y + 3, z); }
            double under = floor(tx, ty, tz); if (up > 0 && ty - 1 + (under > 0 ? under : 1) - s.c.floor > 1.25) continue; /* (off a slab no leap of his gets him up a whole block and a half) */ boolean set = up == 0 && has && s.c.floor == y && under == 0 && state(q.set(tx, ty - 1, tz)).canBeReplaced() && state(q.set(tx, ty, tz)).getFluidState().isEmpty();
            if (cell(tx, ty, tz).lying) { Cell w = new Cell(); w.kind = Kind.SWIM; w.floor = ty; w.dug = true; if (up == 0) add(s, tx, ty, tz, w, dig + 2.5 * RUN); } // (upright he only gets into it with the block over it gone)
            else if (set || dig > 0 && under != 0) add(s, tx, ty, tz, made(ty, under, dig > 0, set), dig + (set ? 7 + NEAT : up > 0 ? RUN + 3 : RUN));
        }
        if (has && s.c.floor == y) for (int i = 0; i < 4; i++) for (int n = 3; n > 1; n--) if (ledge(x + DX[i], y - n, z + DZ[i], n)) { add(s, x + DX[i], y - n, z + DZ[i], made(y - n, 0, false, true), 2 * RUN + 7 + NEAT + 3 * Math.sqrt(n)); break; }
        double over = price(x, y + 2, z) + (s.c.low ? price(x, y + 1, z) : 0), below = price(x, y - 1, z), deep = floor(x, y - 1, z); if (over > 0) over = buries(s) ? Double.POSITIVE_INFINITY : over + falls(x, y + 3, z); if ((has || !climbs && flat && s.fell < hands.falls) && y + 1 - s.c.floor <= 1.25 /* (his feet have to be past that block. Main, 12-31: along a floor of pipes, 0.69 high, "held" at it about twenty times) */ && over < 1e6 && state(q.set(x, y, z)).canBeReplaced() && bobs(state(q).getFluidState().getAmount())) add(s, x, y + 1, z, made(y + 1, 0, over > 0, true), over + 9 + NEAT);
        // shortcut: not straight down through such a low block (it'd be the cell he's in already), but down beside it; worth a cell of its own if he ever has to in a shaft
        if (!s.c.wet && y == s.y && below > 0 && below < 1e6 && deep > 0) add(s, x, y - 1, z, made(y - 1, deep, true, false), below + 5);
    }
    /** How many times as long a step takes him against the current: 0.02 a tick is his, 0.014 the water's (Player.travel, Entity.updateInWaterStateAndDoWaterCurrentPushing). (100 ticks for 2.5 blocks up to the source, and the bank was beside him) */
    private static final double AGAINST = 3.5;
    private int water(int x, int y, int z) { return state(q.set(x, y, z)).getFluidState().getAmount(); }
    /** He gets high enough in there to set a block under himself: off the ground, or in still water, where he bobs 1.14 up. In a stream it's neither, 0.67 to 0.9. (LivingEntity.aiStep. Run 7, 12-24 15:19:35: six times, 24 s) */
    private static boolean bobs(int water) { return water <= 3 || water == 8; }
    /** How many times as long a block takes him in the water there: his eyes under it, and nothing under his feet (Player.getDigSpeed). */
    private double wading(Step s) { return (!under(s) && s.flow == 0 ? 1 : 1 / Math.max(0.01, g.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED))) * (floor(s.x, s.y, s.z) > 0 ? 1 : 5); }
    /** The water comes along into what he digs from in there: level on it falls off his head in the second cell, down it comes with him all the way. */
    private int flow(Step from, int y, Cell c) { int f = !c.dug ? 0 : under(from) ? 3 : from.flow; return f == 0 ? 0 : y < from.y ? 2 : f - 1; }
    /** Water there, and over his head. */
    private boolean under(Step s) { return s.c.kind == Kind.SWIM && cell(s.x, s.y + 1, s.z).kind != Kind.AIR; }
    /** The level his feet are at: on soul sand, mud, a path or a field, a little lower than a block, the one over it. (He had no hands on those: in a hollow of soul sand there was no way for him.) */
    private static int feet(Step s) { return s.c.floor > s.y + 0.6 ? s.y + 1 : s.y; }
    /** What still fills the room he needs to go from a to b, the top first: solid, and not a door. */
    static List<BlockPos> inWay(ClaudeEntity g, Step a, Step b) {
        List<BlockPos> out = new ArrayList<>(); if (!b.c.dug && !b.c.set) return out; Way w = new Way(g); boolean same = a.x == b.x && a.z == b.z; int at = feet(a);
        if (b.y > at) for (int y = b.y + 1; y > (a.c.low ? at : at + 1); y--) w.solid(out, a.x, y, a.z);
        if (!same) for (int y = Math.max(at, b.y) + 1; y >= b.y; y--) w.solid(out, b.x, y, b.z); else if (b.y < at) w.solid(out, b.x, b.y, b.z);
        return out;
    }
    private void solid(List<BlockPos> out, int x, int y, int z) { BlockPos p = new BlockPos(x, y, z); if (shape(state(p), p).high > 0) out.add(p); }
    /** His block is still to go under it. */
    static boolean bare(ClaudeEntity g, Step b) { return b.c.set && g.level().getBlockState(b.under()).getCollisionShape(g.level(), b.under()).isEmpty(); }

    /** He has dug it out, and there's nothing in it to stand on. (Death 38: the rock under his next step was a ledge one block thick, 28 blocks of air under it.) */
    static boolean hollow(ClaudeEntity g, Step a, Step b) { if (!b.c.dug || b.c.set || !inWay(g, a, b).isEmpty()) return false; Cell c = now(g, b); return c.kind == Kind.AIR || !c.open(); }

    private void next(Step s) {
        work(s);
        int x = s.x, y = s.y, z = s.z; Cell c = s.c; double h = c.floor; boolean swims = c.kind == Kind.SWIM, climbs = c.kind == Kind.CLIMB, up1 = cell(x, y + 1, z).open(); // (up1: room over him to jump)
        double head = swims ? 9 : roof(x, y, z) - h - 1.8; // (how far up he gets before his head is at the roof: half a step takes that room here, not there)
        double pace = c.wet ? 2.5 * RUN : swims ? swim : RUN; if (cell(x, y + 1, z).kind == Kind.UNSEEN) add(s, x, y + 1, z, cell(x, y + 1, z), 1); // (is there room over it? he goes there and looks)
        if (swims || climbs) {
            Cell u = cell(x, y + 1, z), d = cell(x, y - 1, z);
            int pull = pull(x, y, z); if (u.kind == Kind.SWIM && (flat || !u.lying) || u.kind == Kind.CLIMB) add(s, x, y + 1, z, u, u.kind == Kind.SWIM ? pull < 0 ? 12 : swim : 8.5); // (0.2 up a tick on a ladder, less the fall: 0.1176)
            if (pull <= 0 && (d.kind == Kind.SWIM || d.kind == Kind.CLIMB || climbs && d.kind == Kind.STAND || d.kind == Kind.UNSEEN /* (down a shaft of water he saw two deep: "no way there") */)) add(s, x, y - 1, z, d, d.kind == Kind.SWIM ? swim : 6.7);
        }
        for (int i = 0; i < 8; i++) {
            int dx = DX[i], dz = DZ[i], tx = x + dx, tz = z + dz; boolean diagonal = i > 3; double len = diagonal ? 1.4142 : 1; if ((c.wet || swims) && water(tx, y, tz) > water(x, y, z) && water(x, y, z) > 0) len *= AGAINST;
            if (diagonal && (c.low || !roomy(tx, y, z) || !roomy(x, y, tz))) continue; // (no corner in the way)
            Cell t = cell(tx, y, tz), over = cell(tx, y + 1, tz); double brushed = diagonal ? Math.max(h, Math.max(cell(tx, y, z).floor, cell(x, y, tz).floor)) : h; if (!swims && roof(tx, y, tz) < brushed + g.getDimensions(Pose.CROUCHING).height()) continue; // (at a corner he brushes what stands in it)
            if (over.kind == Kind.STAND || over.kind == Kind.CLIMB) {
                double rise = over.floor - h; boolean walk = rise <= 0.6 || t.stair;
                if (rise <= 1.25 && (walk && !c.low && Math.min(rise, 0.5) <= head || up1 && !over.low) && (!diagonal || cell(tx, y + 1, z).open() && cell(x, y + 1, tz).open())) add(s, tx, y + 1, tz, over, pace * len + (walk ? 0 : 3));
            }
            else if ((over.kind == Kind.UNSEEN || over.kind == Kind.SWIM && !over.lying && !swims) && t.kind == Kind.SHUT && up1) add(s, tx, y + 1, tz, over, pace * len + 3); // (the top of a ladder, a bank)
            if (swims && flat && t.kind == Kind.SWIM && pull(x, y, z) == 0) for (int up = -1; up < 2; up += 2) { Cell v = cell(tx, y + up, tz); if (v.kind == Kind.SWIM && cell(x, y + up, z).kind == Kind.SWIM && (!diagonal || roomy(tx, y + up, z) && roomy(x, y + up, tz))) add(s, tx, y + up, tz, v, swim * len); } // (up or down as he goes along costs him nothing: like on stairs, a stop at each, it was 12 s for 24 blocks, and he had breath for 7)
            switch (t.kind) {
                case UNSEEN -> { if (feet(s) == y || !roofed(s, tx, y, tz)) add(s, tx, y, tz, t, pace * len); } // (beside the soul sand he stands on, under a floor or in a wall: he never sees that from there, and stood a second at each block of a wart field)
                case STAND, SWIM, CLIMB -> { double rise = t.floor - h; if (t.lying && !(swims && (c.lying || flat && (water(x, y + 1, z) > 2 || cell(x, y - 1, z).kind == Kind.SWIM) /* (he only lies flat once his eyes are under, crouched 1.27 up) */))) { if (swims) tight = new BlockPos(tx, y, tz); continue; } if (rise <= (c.low ? 0.01 : Math.min(0.6, head)) || rise <= 1.25 && up1 && !t.low) add(s, tx, y, tz, t, (t.wet || t.kind == Kind.SWIM && !swims ? 2.5 * RUN : pace) * len + (rise > 0.6 ? 3 : 0)); }
                case AIR -> {
                    if (!c.low && !(diagonal && (web(tx, y - 1, z) || web(x, y - 1, tz))) /* (he brushes both corners on his way down) */) down(s, tx, tz, swims ? h + 1 /* (he floats at the top of it: 19.72, not 19, and half a heart was all he had) */ : brushed /* (a slab there lifts him: he fell from half a block higher than told) */, pace * len); // shortcut: crouched he holds on to an edge, so no way leads from under a low roof straight off one; worth it if such a place ever turns up
                    if (!diagonal && c.kind == Kind.STAND && !c.wet && up1) leap(s, dx, dz, h);
                }
                default -> { }
            }
        }
    }
    /** The roof two over that cell: from half a step higher up his head is at it, unless he crouches, or won't fit at all. (run 7, 12-24 16:26:25) */
    double roof(int x, int y, int z) { Cell o = cell(x, y + 1, z); return o.kind != Kind.SHUT || o.at.getY() != y + 2 ? y + 9 : y + 2 + shape(o.why, o.at).low; }
    private boolean web(int x, int y, int z) { Cell c = cell(x, y, z); return c.why != null && c.why.is(Blocks.COBWEB); }
    /** Room for him upright. */
    private boolean roomy(int x, int y, int z) { Cell c = cell(x, y, z); return c.open() && !c.low; }
    /** Which way bubbles take him there: 1 up (over soul sand, too fast to swim down against), -1 down (over magma), 0 none. */
    private int pull(int x, int y, int z) { BlockState s = state(q.set(x, y, z)); return !s.is(Blocks.BUBBLE_COLUMN) ? 0 : s.getValue(BlockStateProperties.DRAG) ? -1 : 1; }
    /** What falls may take from him on one way: less than he has, or than would bring him to where he said he backs off. Short of that it has its price, and he hears it (Walk.plan). */
    static double spare(ClaudeEntity g) { Reflex r = Body.of(g).reflex; return Math.max(0, r.has() - Math.max(0, r.below)); }
    private double spare() { return spare < 0 ? spare = spare(g) : spare; }
    private double sore; // (hurt before this way began)
    double spare = -1; private double least = 1e9; private String steep = ""; private long foot;
    /** Not one to where he gets anyway. (He stood at the foot of it, and heard of the drop from the hill beside him with every "no way there": 164 times in three days) */
    private String drop() { Step s = steps.get(foot); return s != null && s.c.open() && s.c.kind != Kind.AIR ? "" : steep; }
    /** A fall he leaves out, for him to hear of: of all such the one that'd bring him nearest. */
    private void steep(Step s, double deep, int x, int y, int z, Cell d, double all) { double to = left(x, y, z, d, stone); if (to < least && into == null) { least = to; foot = BlockPos.asLong(x, y, z); steep = ". Your way leaves out the drop from " + Job.xyz(s.cell()) + " to " + x + " " + y + " " + z + ", " + Math.round(deep) + " deep: it would take " + Math.round(all) + " of your " + Math.round(body.reflex.has()) + " health"; } } // ("From ... it's 13 down to ..., and that fall takes 10 of your 20 health. You go on.": ten times in dragon run 7 he read that he'd take it, and stopped twice)
    /** Off an edge, down to what's under it: water at any depth, ground as deep as he can spare the health for. */
    private void down(Step s, int x, int z, double h, double ticks) {
        boolean by = Math.abs(x - me.getX()) <= 1 && Math.abs(z - me.getZ()) <= 1;
        for (int y = s.y - 1; y >= l.getMinBuildHeight(); y--) {
            Cell d = cell(x, y, z); if (d.kind == Kind.AIR) continue;
            if (d.kind == Kind.UNSEEN && !hands.foot && h - y > safe) { d = new Cell(); d.kind = Kind.UNSEEN; d.dug = true; } // (that deep only water would do: no better to him than rock. His own bridge hid the next such spot from him with each block, 60 s out over the abyss)
            double hurts = d.kind == Kind.STAND && !d.wet ? Math.max(0, Math.ceil(h - d.floor - safe - 0.001)) : 0, all = s.hurt + hurts; // (LivingEntity.calculateFallDamage)
            if (hurts > 1 && (all >= spare() || harm(all) - harm(s.hurt) > POUR) && pours(x, y, z, h - d.floor)) { d = made(y, 0, false, false); d.poured = true; hurts = 0; ticks += POUR; }
            if (hurts > 0 && all >= spare()) steep(s, h - d.floor, x, y, z, d, all);
            else if (d.kind == Kind.UNSEEN ? !by || s.y - y < 3 : d.kind != Kind.SHUT) add(s, x, y, z, d, ticks + 3 * Math.sqrt(h - y), hurts);
            return;
        }
    }
    /** Down a wall: his own block against it, so far below the edge he leans over, and he drops onto it. (From one tower to the next he bridged at height 102, 354 s: no way down.) */
    private boolean ledge(int x, int y, int z, int n) {
        for (int i = 0; i <= n; i++) if (cell(x, y + i, z).kind != Kind.AIR) return false;
        if (cell(x, y - 1, z).kind != Kind.AIR || price(x, y + n + 1, z) > 0) return false;
        for (int i = 0; i < 4; i++) if (cell(x + DX[i], y - 1, z + DZ[i]).kind == Kind.SHUT && state(q.set(x + DX[i], y - 1, z + DZ[i])).isCollisionShapeFullBlock(l, q)) return true;
        return false;
    }
    /** What it costs him to pour his water under a fall and take it up again: 10 ticks, and that a blow on the way down may spoil it. */
    private static final double POUR = 40;
    /** Nobody's whole block down there, air over it, and a bucket of water on him: `Reflex.fall` pours it. shortcut: 80 down at most, past 100 he comes too fast to reach the ground with it in time. */
    private boolean pours(int x, int y, int z, double deep) { BlockPos on = new BlockPos(x, y - 1, z); return !hands.foot && deep < 80 && bucket(g) && !l.dimensionType().ultraWarm() && state(on.above()).isAir() && state(on).isCollisionShapeFullBlock(l, on) && state(on).getMenuProvider(l, on) == null && Body.stays(g, on) == null; }
    static boolean bucket(ClaudeEntity g) { return g.getInventory().contains(t -> t.is(net.minecraft.world.item.Items.WATER_BUCKET)); }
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

    /** wide: how much of the cell it fills, the narrower way across. */
    private record Shape(double low, double high, boolean stair, double wide) { }
    private static final Shape NOTHING = new Shape(9, 0, false, 0), WHOLE = new Shape(0, 1, false, 1);
    /** Over the 0.6 in the middle of the cell, where his body is. shortcut: one shape for a state wherever it stands; a mod's block that takes its shape from its own data reads as its plain one. */
    private static final Map<BlockState, Shape> SHAPES = new IdentityHashMap<>();
    private Shape shape(BlockState s, BlockPos p) {
        if (s.isAir() || opens(s) || closed(s) && key(p, null) != null) return NOTHING; if (closed(s)) return WHOLE; // (an iron one: it stands at the edge, not in the middle, and he ran against it, 12-24 04:10)
        return SHAPES.computeIfAbsent(s, k -> { double low = 9, high = 0; boolean stair = false;
            for (AABB b : s.getCollisionShape(l, p).toAabbs()) { stair |= b.maxY <= 0.6; if (b.maxX > 0.2 && b.minX < 0.8 && b.maxZ > 0.2 && b.minZ < 0.8) { low = Math.min(low, b.minY); high = Math.max(high, b.maxY); } }
            var all = s.getCollisionShape(l, p); return new Shape(low, high, stair && high > 0.6, all.isEmpty() ? 0 : Math.min(all.bounds().getXsize(), all.bounds().getZsize())); });
    }
    static boolean closed(BlockState s) { return (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock) && !s.getValue(BlockStateProperties.OPEN); }
    /** A shut door or gate his hand opens. */
    static boolean opens(BlockState s) { return closed(s) && !(s.getBlock() instanceof DoorBlock d && !d.type().canOpenByHand()); }
    /** What he's seen to press for a door his hand doesn't open: a button or a lever on it or on a block beside it (the game's own rule), in reach of that eye; no eye: from anywhere. null: nothing. shortcut: with one on the far side only that he knows of, he doesn't dig through the door either but beside it. */
    BlockPos key(BlockPos door, Vec3 eye) {
        BlockState d = state(door); if (!(d.getBlock() instanceof DoorBlock)) return null; BlockPos low = d.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? door.immutable() : door.below();
        for (BlockPos p : BlockPos.betweenClosed(low.offset(-2, -2, -2), low.offset(2, 3, 2))) {
            BlockState s = state(p); if (!s.hasProperty(BlockStateProperties.ATTACH_FACE) || !s.hasProperty(BlockStateProperties.HORIZONTAL_FACING) || !s.hasProperty(BlockStateProperties.POWERED) || s.getValue(BlockStateProperties.POWERED) || !seen(p.getX(), p.getY(), p.getZ())) continue;
            BlockPos on = p.relative(switch (s.getValue(BlockStateProperties.ATTACH_FACE)) { case FLOOR -> Direction.DOWN; case CEILING -> Direction.UP; case WALL -> s.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite(); });
            if ((Math.min(p.distManhattan(low), p.distManhattan(low.above())) == 1 || Math.min(on.distManhattan(low), on.distManhattan(low.above())) == 1 && state(on).isRedstoneConductor(l, on)) && (eye == null || Use.sight(g, eye, p) != null)) return p.immutable();
        }
        return null;
    }
    boolean harms(BlockState s) {
        if (s.isAir()) return false;
        if (s.getFluidState().is(FluidTags.LAVA) || s.is(BlockTags.FIRE) || s.is(Blocks.CACTUS) || s.is(Blocks.POWDER_SNOW) || s.is(Blocks.WITHER_ROSE) || CampfireBlock.isLitCampfire(s)) return true;
        PathType t = s.getBlockPathType(l, q, null); return t == PathType.LAVA || t == PathType.DAMAGE_FIRE || t == PathType.DAMAGE_OTHER; // (a mod's block says so itself)
    }

    Cell cell(int x, int y, int z) { long k = BlockPos.asLong(x, y, z); Cell c = cells.get(k); if (c == null) { cells.put(k, c = read(x, y, z)); g.deck().over(c, x, y, z); } return c; }
    private Cell read(int x, int y, int z) {
        Cell c = new Cell(); c.floor = y; if (y >= l.getMaxBuildHeight()) return c;
        if (y < l.getMinBuildHeight()) { q.set(x, y, z); return shut(c, Blocks.VOID_AIR.defaultBlockState()); } // (without its block and place `go "99 -60 -8"` broke in him, three times in the End, 12-24 04:37)
        if (!FarSight.there(l, x >> 4, z >> 4) || !seen(x, y, z)) { c.kind = Kind.UNSEEN; return c; }
        BlockState s = state(q.set(x, y, z)); if (harms(s)) return shut(c, s); Shape in = shape(s, q); c.stair = in.stair; if (in.high > 0.99) return shut(c, s);
        c.door = closed(s) && in == NOTHING; boolean water = s.getFluidState().is(FluidTags.WATER), floor = in.high > 0; if (floor) c.floor = y + in.high;
        BlockState u = state(q.set(x, y - 1, z));
        if (!floor) { Shape on = shape(u, q); if (u.getBlock() instanceof FenceGateBlock && opens(u)) on = new Shape(0, 1.5, false, 1); if (on.high > 0.99) { floor = true; c.floor = y + on.high - 1; } }
        if (floor && harms(u)) return shut(c, u);
        BlockState head = state(q.set(x, y + 1, z)); boolean deep = head.getFluidState().is(FluidTags.WATER);
        if (water && (!floor || deep)) { c.kind = Kind.SWIM; c.lying = shape(head, q).high > 0; return c; }
        for (int k = 1; y + k < c.floor + 1.8; k++) { BlockState b = state(q.set(x, y + k, z)); double roof = y + k + shape(b, q).low; if (k == 1 && harms(b) || roof < c.floor + (floor && !water && !s.is(BlockTags.CLIMBABLE) ? g.getDimensions(Pose.CROUCHING).height() : 1.8)) return shut(c, b); c.low |= roof < c.floor + 1.8; }
        c.kind = s.is(BlockTags.CLIMBABLE) ? Kind.CLIMB : floor || (c.out = s.getBlock() instanceof net.minecraft.world.level.block.Portal) ? Kind.STAND : Kind.AIR; c.wet = water; if (c.kind == Kind.AIR && s.is(Blocks.COBWEB)) return shut(c, s); // (he'd hang in it, 12 s to a block)
        c.loose = c.kind == Kind.STAND && u.getBlock() instanceof Fallable && FallingBlock.isFree(state(q.set(x, y - 2, z)));
        if (floor) { float f = u.getBlock().getSpeedFactor(); c.slow = u.is(Blocks.MAGMA_BLOCK) || body.drags.containsKey((in.high > 0 ? s : u).getBlock()) ? 4 : f < 1 ? 1 / f : 1; }
        if (c.low) c.slow *= 1.3 / g.getAttributeValue(Attributes.SNEAKING_SPEED);
        if (s.is(Blocks.COBWEB) || head.is(Blocks.COBWEB)) c.slow = 10; else if (s.is(Blocks.SWEET_BERRY_BUSH)) c.slow = 4;
        return c;
    }
    /** What losing that much to falls costs him, in ticks: as for a hit (Reflex.shy), and four times that when it doesn't come back: under 18 food, and nothing to eat on him; the less it leaves him, the dearer. */
    private double harm(double hurt) { if (dear < 0) dear = (g.getFoodData().getFoodLevel() < 18 && com.claudemod.director.ClaudeLife.foodToEat(g, true) == null ? 320 : 80) / body.reflex.has(); return hurt <= 0 ? 0 : hurt >= spare() ? Double.POSITIVE_INFINITY : dear * hurt * hurt * spare() / (spare() - hurt); }
    /** What it costs him to come down beside that spot instead of on it, from so high up: the health that takes, by how much of the cell is no ground. A whole block: nothing. Dear, but no wall. (Twice his way led onto the top of a bamboo, a fifth of a block wide: 12-26 in a leap, 12-27 off a vine, 15 deep.) shortcut: how deep it goes is looked up in that cell alone, not in those round it. */
    private double misses(int x, int y, int z, double from, double hurt) {
        int on = shape(state(q.set(x, y, z)), q).high > 0 ? y : y - 1; double wide = shape(state(q.set(x, on, z)), q).wide; if (wide > 0.8) return 0;
        int d = on - 1; for (; d >= l.getMinBuildHeight() && cell(x, d, z).kind != Kind.UNSEEN; d--) { BlockState s = state(q.set(x, d, z)); if (s.getFluidState().is(FluidTags.WATER)) return 0; if (s.getFluidState().is(FluidTags.LAVA)) { d = l.getMinBuildHeight() - 99; break; } if (shape(s, q).wide > 0.8) break; }
        return (1 - wide) * Math.min(80 * body.reflex.has() /* (Reflex.shy: a hit for all he has) */, harm(hurt + Math.max(0, Math.ceil(from - d - 1 - safe - 0.001))) - harm(hurt));
    }
    private double dear = -1;
    /** What a step over that costs him, in ticks: a hit for all he has (Reflex.shy), and of 250 blocks he laid over lava 4 were where he died (dragon run, deaths 37, 45, 62, 63). */
    double fall() { return 80 * body.reflex.has() * 4 / 250; }
    /** That price was reckoned to the end: any other way costs more. */
    boolean sure() { return keen == 1 && !enough; }
    private final Long2BooleanOpenHashMap deadly = new Long2BooleanOpenHashMap();
    /** Down from there it's lava, or too deep for his health, or nothing at all, for all he has seen. */
    boolean deadly(BlockPos p) { long k = p.asLong(); if (!deadly.containsKey(k)) deadly.put(k, kills(p)); return deadly.get(k); }
    private boolean kills(BlockPos p) {
        for (BlockPos q = p; q.getY() >= l.getMinBuildHeight(); q = q.below()) { if (!seen(q.getX(), q.getY(), q.getZ())) return false; BlockState s = state(q); if (s.getFluidState().is(FluidTags.LAVA)) return true; if (!s.getFluidState().isEmpty()) return false; if (!s.getCollisionShape(l, q).isEmpty()) return p.getY() - q.getY() - 3 >= g.getHealth(); }
        return true;
    }
    private Cell shut(Cell c, BlockState why) { c.kind = Kind.SHUT; c.why = why; c.at = q.immutable(); return c; }

    static boolean seen(ClaudeEntity g, BlockPos p) { return new Way(g).seen(p.getX(), p.getY(), p.getZ()) && !com.claudemod.entity.life.FarSight.hides(g, p); }
    /** He has seen that cell, or sees it from where he stands (or leaning out from there), or he's in it. */
    boolean seen(int x, int y, int z) {
        if (body.seen.has(x, y, z)) return true; boolean by = sees(x, y, z); if (by) { body.took(x, y, z); if (state(new BlockPos(x, y, z)).is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) body.ore.add(new BlockPos(x, y, z)); } return by;
    }
    boolean sees(int x, int y, int z) {
        int dx = Math.abs(x - me.getX()), dy = y - me.getY(), dz = Math.abs(z - me.getZ()); boolean by = dx == 0 && dz == 0 && dy >= 0 && dy <= 1;
        for (int i = 0; i < eyes.size() && !by && (i == 0 || dy <= 0 && dx + dz <= 12); i++) {
            Vec3 e = eyes.get(i), at = new Vec3(x + 0.5, y + 0.5, z + 0.5), d = at.subtract(e); if (d.lengthSqr() > far * far) continue; by = Perception.clear(l, e, at); // (its middle, or just inside one of the faces it turns to him: all there is to see of a solid one)
            for (int f = 0; f < 3 && !by; f++) { double off = f == 0 ? d.x : f == 1 ? d.y : d.z; if (Math.abs(off) > 0.51) { double s = -0.49 * Math.signum(off); by = Perception.clear(l, e, at.add(f == 0 ? s : 0, f == 1 ? s : 0, f == 2 ? s : 0)); } }
        }
        return by;
    }
}
