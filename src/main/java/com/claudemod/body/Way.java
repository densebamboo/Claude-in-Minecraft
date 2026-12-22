package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The quickest way on foot from one spot to another, over what he has seen, in ticks by the game's own speeds. What he hasn't seen is open to him till he sees it isn't: a way that gets to the edge of it
 * ends there (`unseen`), and he looks again from there. Each such end shows him cells he hadn't seen, so it comes to an end: there, or shut in by what he has seen (`end` null).
 */
final class Way {
    /** Ticks for a block at a sprint (LivingEntity.travel: 0.13 * 0.98 / (1 - 0.546)). */
    static final double RUN = 3.564;
    enum Kind { SHUT, AIR, STAND, SWIM, CLIMB, UNSEEN }

    /** What a cell is to him. floor: how high his feet are in it. why: what fills it, when it's shut. */
    static final class Cell {
        Kind kind = Kind.AIR; double floor, slow = 1; boolean stair, door, wet; BlockState why;
        boolean open() { return kind != Kind.SHUT && kind != Kind.UNSEEN; }
        boolean same(Cell o) { return kind == o.kind && door == o.door && Math.abs(floor - o.floor) < 0.01; }
    }
    static final class Step {
        final int x, y, z; final Cell c; Step from; double cost, left, air; boolean done;
        Step(int x, int y, int z, Cell c) { this.x = x; this.y = y; this.z = z; this.c = c; }
        BlockPos cell() { return new BlockPos(x, y, z); }
        Vec3 at() { return new Vec3(x + 0.5, c.floor, z + 0.5); }
    }

    private final ClaudeEntity g; private final ServerLevel l; private final Body body; private final BlockPos goal, me; private final double within, safe; private final LongSet bad; private final List<Vec3> eyes = new ArrayList<>();
    private final Long2ObjectOpenHashMap<Cell> cells = new Long2ObjectOpenHashMap<>(); private final Long2ObjectOpenHashMap<Step> steps = new Long2ObjectOpenHashMap<>();
    private final PriorityQueue<Step> open = new PriorityQueue<>((a, b) -> { int c = Double.compare(a.cost + a.left, b.cost + b.left); return c != 0 ? c : Double.compare(a.left, b.left); });
    private final BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
    private boolean over; private Step near;
    /** Where the way ends once `run` says it's over; null: there is none. */
    Step end;

    /** bad: steps his body has found it can't take from where it stood (Walk). */
    Way(ClaudeEntity g, Step from, BlockPos goal, double within, LongSet bad) {
        this.g = g; l = g.serverLevel(); body = Body.of(g); this.goal = goal; this.within = within; this.bad = bad; me = g.blockPosition(); safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
        Vec3 eye = g.getEyePosition(); eyes.add(eye); for (int k = 0; k < 4; k++) { Vec3 e = eye.add(k == 0 ? 0.79 : k == 1 ? -0.79 : 0, -0.35, k == 2 ? 0.79 : k == 3 ? -0.79 : 0); if (Perception.clear(l, eye, e) && !l.getBlockState(BlockPos.containing(e)).canOcclude()) eyes.add(e); } // (leaning over an edge, sneaking)
        Step s = new Step(from.x, from.y, from.z, cell(from.x, from.y, from.z)); if (s.c.kind == Kind.UNSEEN || s.c.kind == Kind.SHUT) { s.c.kind = Kind.STAND; s.c.floor = from.c.floor; }
        first = s.cell(); if (from.from == null) moving = g.getDeltaMovement(); s.air = g.getAirSupply(); s.left = left(s.x, s.y, s.z, RUN); near = s; steps.put(BlockPos.asLong(s.x, s.y, s.z), s); open.add(s);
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
    private Way(ClaudeEntity g) { this.g = g; l = g.serverLevel(); body = Body.of(g); goal = me = g.blockPosition(); within = safe = 0; bad = null; eyes.add(g.getEyePosition()); }
    /** A cell as it is now. */
    static Cell now(ClaudeEntity g, Step s) { return new Way(g).cell(s.x, s.y, s.z); }

    /** That long at it. True: over. */
    boolean run(long ns) {
        long t = System.nanoTime();
        for (int n = 1; !over; n++) {
            Step s = open.poll(); if (s == null) { over = true; break; }
            if (s.done) continue; s.done = true;
            if (s.c.kind != Kind.UNSEEN && s.c.kind != Kind.AIR && goal.distToLowCornerSqr(s.x, s.y, s.z) < goal.distToLowCornerSqr(near.x, near.y, near.z)) near = s;
            if (s.c.kind == Kind.UNSEEN || s.c.kind != Kind.AIR && there(s, goal, within)) { if (s.c.kind != Kind.UNSEEN || !sealed()) end = s; over = true; break; }
            next(s);
            if (n % 8 == 0 && System.nanoTime() - t > ns) return false;
        }
        return true;
    }
    static boolean there(Step s, BlockPos goal, double within) { return Math.sqrt(goal.distToLowCornerSqr(s.x, s.y, s.z)) <= within; }
    boolean unseen() { return end != null && end.c.kind == Kind.UNSEEN; }
    /** The steps of it, the first where it set out; without the one he hasn't seen. */
    List<Step> steps() { List<Step> out = new ArrayList<>(); for (Step s = unseen() ? end.from : end; s != null; s = s.from) out.add(s); Collections.reverse(out); return out; }

    /** What stands between him and it, when there's no way: as near as he'd get, and what's there. */
    String none() {
        int dx = Integer.signum(goal.getX() - near.x), dz = Integer.signum(goal.getZ() - near.z); String what = null;
        Cell c = cell(goal.getX(), goal.getY(), goal.getZ());
        if (within < 1 && c.kind == Kind.SHUT) what = name(c.why) + " fills that spot";
        else if (within < 1 && c.kind == Kind.AIR) what = "there's nothing to stand on at " + Job.xyz(goal);
        for (int[] d : new int[][] {{dx, 0}, {0, dz}, {dx, dz}}) for (int y = 0; y < 2 && what == null; y++) { Cell w = cell(near.x + d[0], near.y + y, near.z + d[1]); if (w.kind == Kind.SHUT && w.why != null) what = name(w.why) + " is in the way at " + (near.x + d[0]) + " " + (near.y + y) + " " + (near.z + d[1]); }
        for (int[] d : new int[][] {{dx, 0}, {0, dz}}) if (what == null && (d[0] != 0 || d[1] != 0) && cell(near.x + d[0], near.y, near.z + d[1]).kind == Kind.AIR) what = "the ground ends there, toward " + (near.x + d[0]) + " " + near.y + " " + (near.z + d[1]);
        return (what == null ? "it's cut off from there" : what) + ". The nearest you'd get on foot is " + near.x + " " + near.y + " " + near.z + ", " + Math.round(Math.sqrt(goal.distToLowCornerSqr(near.x, near.y, near.z))) + " blocks from it";
    }
    private static String name(BlockState s) { return s.getBlock().getName().getString().toLowerCase(java.util.Locale.ROOT); }

    /** No less than this many ticks from there; rise: for a block up, at best a stair at a run. (Where he hasn't seen, a ladder's: else a free stair round every corner looked better than the climb before him.) */
    private double left(int x, int y, int z, double rise) {
        double a = Math.abs(goal.getX() - x), b = Math.abs(goal.getZ() - z), up = goal.getY() - y, d = (Math.max(a, b) + 0.4142 * Math.min(a, b)) * RUN;
        return Math.max(0, (up > 0 ? Math.max(d, up * rise) : Math.max(d, -up)) - within * RUN);
    }

    // ------------------------------------------------------------------ from one cell to the next

    private static final int[] DX = {1, -1, 0, 0, 1, 1, -1, -1}, DZ = {0, 0, 1, -1, 1, -1, 1, -1};

    /** Seen from the goal: nothing leads to it, and he has seen all round it, so looking on elsewhere is no use. */
    private boolean sealed() {
        int r = (int) within; if (r > 4) return false; LongOpenHashSet in = new LongOpenHashSet(); ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        for (BlockPos p : BlockPos.betweenClosed(goal.offset(-r, -r, -r), goal.offset(r, r, r))) if (Math.sqrt(goal.distSqr(p)) <= within) {
            Cell c = cell(p.getX(), p.getY(), p.getZ()); if (c.kind == Kind.UNSEEN) return false; if (c.open() && c.kind != Kind.AIR) { in.add(p.asLong()); todo.add(p.immutable()); } }
        try {
            while ((into = todo.poll()) != null) {
                if (in.size() > 100 || cell(into.getX(), into.getY(), into.getZ()).kind != Kind.STAND || into.equals(first)) return false; // (into water and onto a ladder he can fall from any height: open, then)
                for (BlockPos p : BlockPos.betweenClosed(into.offset(-5, -1, -5), into.offset(5, 3, 5))) { int dx = Math.abs(p.getX() - into.getX()), dz = Math.abs(p.getZ() - into.getZ()); if (dx > 1 && dz != 0 || dz > 1 && dx != 0 || in.contains(p.asLong())) continue; // (as far as a leap reaches)
                    Cell c = cell(p.getX(), p.getY(), p.getZ()); if (c.kind == Kind.UNSEEN) return false; if (!c.open() || c.kind == Kind.AIR) continue;
                    leads = false; next(new Step(p.getX(), p.getY(), p.getZ(), c)); if (leads) { in.add(p.asLong()); todo.add(p.immutable()); } }
            }
            return true;
        } finally { into = null; }
    }
    /** While `sealed` looks: the cell it asks about, and whether a step leads into it. */
    private BlockPos into, first; private boolean leads;
    /** How he moves now, when this way begins where he stands. */
    private Vec3 moving = Vec3.ZERO;

    static long key(Step a, Step b) { return a.cell().asLong() * 31 + b.cell().asLong(); }
    private void add(Step from, int x, int y, int z, Cell c, double ticks) {
        if (into != null) { leads |= x == into.getX() && y == into.getY() && z == into.getZ(); return; }
        double cost = from.cost + ticks * c.slow + (c.door ? 6 : 0); long k = BlockPos.asLong(x, y, z); Step s = steps.get(k); if (s != null && s.cost <= cost) return;
        double air = c.kind == Kind.SWIM && cell(x, y + 1, z).kind != Kind.AIR ? from.air - ticks : 300; if (air < 20) return;
        s = new Step(x, y, z, c); s.from = from; if (!bad.isEmpty() && bad.contains(key(from, s))) return;
        s.cost = cost; s.air = air; s.left = left(x, y, z, c.kind == Kind.UNSEEN ? 8.5 : RUN); steps.put(k, s); open.add(s);
    }

    private void next(Step s) {
        int x = s.x, y = s.y, z = s.z; Cell c = s.c; double h = c.floor; boolean swims = c.kind == Kind.SWIM, climbs = c.kind == Kind.CLIMB, up1 = cell(x, y + 1, z).open(); // (up1: room over him to jump)
        double pace = c.wet ? 2.5 * RUN : RUN; if (cell(x, y + 1, z).kind == Kind.UNSEEN) add(s, x, y + 1, z, cell(x, y + 1, z), 1); // (is there room over it? he goes there and looks)
        if (swims || climbs) {
            Cell u = cell(x, y + 1, z), d = cell(x, y - 1, z);
            if (u.kind == Kind.SWIM || u.kind == Kind.CLIMB) add(s, x, y + 1, z, u, u.kind == Kind.SWIM ? RUN : 8.5); // (0.2 up a tick on a ladder, less the fall: 0.1176)
            if (d.kind == Kind.SWIM || d.kind == Kind.CLIMB || climbs && d.kind == Kind.STAND) add(s, x, y - 1, z, d, d.kind == Kind.SWIM ? RUN : 6.7);
        }
        for (int i = 0; i < 8; i++) {
            int dx = DX[i], dz = DZ[i], tx = x + dx, tz = z + dz; boolean diagonal = i > 3; double len = diagonal ? 1.4142 : 1;
            if (diagonal && !(cell(tx, y, z).open() && cell(x, y, tz).open())) continue; // (no corner in the way)
            Cell t = cell(tx, y, tz), over = cell(tx, y + 1, tz);
            if (over.kind == Kind.STAND || over.kind == Kind.CLIMB) {
                double rise = over.floor - h; boolean walk = rise <= 0.6 || t.stair;
                if (rise <= 1.25 && (walk || up1) && (!diagonal || cell(tx, y + 1, z).open() && cell(x, y + 1, tz).open())) add(s, tx, y + 1, tz, over, pace * len + (walk ? 0 : 3));
            }
            else if (over.kind == Kind.UNSEEN && t.kind == Kind.SHUT && up1) add(s, tx, y + 1, tz, over, pace * len + 3); // (the top of a ladder, a bank)
            switch (t.kind) {
                case UNSEEN -> add(s, tx, y, tz, t, pace * len);
                case STAND, SWIM, CLIMB -> { double rise = t.floor - h; if (rise <= 0.6 || rise <= 1.25 && up1) add(s, tx, y, tz, t, (t.wet || t.kind == Kind.SWIM && !swims ? 2.5 : 1) * pace * len + (rise > 0.6 ? 3 : 0)); }
                case AIR -> {
                    down(s, tx, tz, h, pace * len);
                    if (!diagonal && c.kind == Kind.STAND && !c.wet && up1) leap(s, dx, dz, h);
                }
                default -> { }
            }
        }
    }
    /** Off an edge, down to what's under it: water at any depth, ground no deeper than does him no harm. */
    private void down(Step s, int x, int z, double h, double ticks) {
        boolean by = Math.abs(x - me.getX()) <= 1 && Math.abs(z - me.getZ()) <= 1;
        for (int y = s.y - 1; y >= l.getMinBuildHeight(); y--) {
            Cell d = cell(x, y, z); if (d.kind == Kind.AIR) continue;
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
        if (s.c.slow > 1 || !Keys.canSprint(g)) return;
        for (int gap = 1; gap <= CLEARS[back]; gap++) {
            int ax = s.x + dx * gap, az = s.z + dz * gap; for (int y = s.y; y <= s.y + 1; y++) if (cell(ax, y, az).kind == Kind.UNSEEN) { add(s, ax, y, az, cell(ax, y, az), gap * RUN); return; }
            if (cell(ax, s.y, az).kind != Kind.AIR || !cell(ax, s.y + 1, az).open()) return;
            for (int y = s.y + 1; y >= s.y - 1; y--) {
                Cell t = cell(ax + dx, y, az + dz); if (t.kind == Kind.AIR || y > s.y && t.kind == Kind.SHUT) continue;
                double rise = t.floor - h; if (t.kind == Kind.UNSEEN) add(s, ax + dx, y, az + dz, t, (gap + 1) * RUN); else if ((t.kind == Kind.STAND || t.kind == Kind.SWIM || t.kind == Kind.CLIMB) && (rise <= 0.1 || rise <= 1.25 && gap < CLEARS[back])) add(s, ax + dx, y, az + dz, t, Math.max(12, (gap + 1) * RUN) + (gap <= CLEARS[run] ? 3 : 19)); // (19: he has to go back for his run-up)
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
        if (!l.hasChunkAt(q.set(x, y, z)) || !seen(x, y, z)) { c.kind = Kind.UNSEEN; return c; }
        BlockState s = l.getBlockState(q.set(x, y, z)); if (harms(s)) return shut(c, s); Shape in = shape(s, q); c.stair = in.stair; if (in.high > 0.99) return shut(c, s);
        c.door = opens(s); boolean water = s.getFluidState().is(FluidTags.WATER), floor = in.high > 0; if (floor) c.floor = y + in.high;
        BlockState u = l.getBlockState(q.set(x, y - 1, z));
        if (!floor) { Shape on = shape(u, q); if (u.getBlock() instanceof FenceGateBlock && opens(u)) on = new Shape(0, 1.5, false); if (on.high > 0.99) { floor = true; c.floor = y + on.high - 1; } }
        if (floor && harms(u)) return shut(c, u);
        BlockState head = l.getBlockState(q.set(x, y + 1, z)); boolean deep = head.getFluidState().is(FluidTags.WATER);
        if (water && (!floor || deep)) { c.kind = Kind.SWIM; return c; }
        for (int k = 1; y + k < c.floor + 1.8; k++) { BlockState b = l.getBlockState(q.set(x, y + k, z)); if (k == 1 && harms(b) || y + k + shape(b, q).low < c.floor + 1.8) return shut(c, b); }
        c.kind = s.is(BlockTags.CLIMBABLE) ? Kind.CLIMB : floor ? Kind.STAND : Kind.AIR; c.wet = water;
        if (floor) { float f = u.getBlock().getSpeedFactor(); c.slow = u.is(Blocks.MAGMA_BLOCK) ? 4 : f < 1 ? 1 / f : 1; }
        if (s.is(Blocks.COBWEB)) c.slow = 10; else if (s.is(Blocks.SWEET_BERRY_BUSH)) c.slow = 4;
        return c;
    }
    private static Cell shut(Cell c, BlockState why) { c.kind = Kind.SHUT; c.why = why; return c; }

    /** He has seen that cell, or sees it from where he stands (or leaning out from there), or it's right by him. */
    private boolean seen(int x, int y, int z) {
        long k = BlockPos.asLong(x, y, z); if (body.seen.contains(k)) return true;
        int dx = Math.abs(x - me.getX()), dy = y - me.getY(), dz = Math.abs(z - me.getZ()); boolean by = dx <= 1 && dz <= 1 && dy >= -2 && dy <= 2;
        for (int i = 0; i < eyes.size() && !by && (i == 0 || dy <= 0 && dx + dz <= 12); i++) {
            Vec3 e = eyes.get(i), at = new Vec3(x + 0.5, y + 0.5, z + 0.5), d = at.subtract(e); by = Perception.clear(l, e, at); // (its middle, or one of the faces it turns to him: all there is to see of a solid one)
            for (int f = 0; f < 3 && !by; f++) { double far = f == 0 ? d.x : f == 1 ? d.y : d.z; if (Math.abs(far) > 0.51) { double s = -0.51 * Math.signum(far); by = Perception.clear(l, e, at.add(f == 0 ? s : 0, f == 1 ? s : 0, f == 2 ? s : 0)); } }
        }
        if (by) body.seen.add(k); return by;
    }
}
