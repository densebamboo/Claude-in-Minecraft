package com.claudemod.entity.nav;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The way a player gets somewhere: walking, jumping, dropping, swimming, climbing, a door opened, a block put down, and,
 * when the job allows it, a block dug, are all moves with a cost, and the cheapest string of them is the route (A* over
 * where his feet stand). Two modes: NO_DIG (every ordinary walk: nothing dug, blocks placed if he has them) and MAY_DIG
 * (the digging jobs, his own mine, a hole he is in, a walk the plan keeps sending him on). Walls in both: bedrock, their
 * blocks, stations, lava, blocks holding water back, gravel over nothing, his mine's shell and his house (etiquette:
 * never a hole through his own build; the door and the rows are the cheap way). Water is dear, his own tunnels cheap, a
 * cell where a move failed lately dearer. The result is his ordinary GoTo / Break / Place / Pillar / UseDoor tasks.
 */
public final class ActionPath {
    private ActionPath() {}

    public enum Mode { NO_DIG, MAY_DIG, MAY_REOPEN, MAY_CUT_SHELL, MAY_CUT_NOOK, MAY_BEND } /* MAY_BEND: the blockage solver's Tier 0, a walk with no way at all else: as MAY_DIG, and his own soft rules (his builds, the tree rule) bend at a dear price; the hard ones (lava, water held back, their blocks, structures) never do; his cover, and a wall with a mob after him behind it, only on a walk of his mind's (Costs.his). What bent is in lastBent */ // MAY_CUT_NOOK: as MAY_DIG, and his nook's shell may be cut, dearly (a walk with no way at all else); the caller patches each cut behind him (ClaudeLife.nookCutsBack) // MAY_CUT_SHELL: as MAY_REOPEN, and his mine's virgin shell may be cut, dearly (the goal needs what's behind it: the cast's lava); the caller owes each cut back // MAY_REOPEN: as MAY_DIG, and his own patches in his mine's shell may come out (a drop behind one: OwnEvents.reopenRoute puts them back); other digs dearer

    /** A cell of his mine's shell holding his own patch block (cobblestone / cobbled deepslate: what he patches with; the virgin shell is stone or deepslate). */
    public static boolean ownPatch(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!com.claudemod.director.ClaudeLife.bpMode(g) || g.blueprint == null || g.blueprint.isEmpty() || !g.blueprint.isShell(p)) return false;
        BlockState s = level.getBlockState(p);
        return s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE) || s.is(net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE);
    }
    /** For MAY_CUT_SHELL: a cell of his mine's shell that may be cut and put back: solid, never ore, a station, his walkway, a landing or a notch. */
    public static boolean cuttableShell(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!com.claudemod.director.ClaudeLife.bpMode(g) || g.blueprint == null || g.blueprint.isEmpty() || !g.blueprint.isShell(p) || g.blueprint.isWalk(p) || g.landingCells.contains(p) || g.notches.contains(p)) return false;
        BlockState s = level.getBlockState(p);
        return !s.getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty() && !com.claudemod.entity.life.MineBlueprint.ore(s) && !s.hasBlockEntity() && !s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)
            && !fluidBeside(level, p); // (a cut beside water or lava lets it into his mine: stage 572, the way over his plugs cut the shell by the pool and flooded the branch)
    }
    private static boolean fluidBeside(ServerLevel level, BlockPos p) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (d != net.minecraft.core.Direction.DOWN && (!level.getFluidState(p.relative(d)).isEmpty())) return true;
        return false;
    }
    /** For MAY_REOPEN: 1 his own patch, 2 the shell cell right under or over one (the way into the hole behind a head-high patch), 0 neither (never ore, his walkway or a station). */
    public static int reopenable(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (ownPatch(g, level, p)) return 1;
        if (!com.claudemod.director.ClaudeLife.bpMode(g) || g.blueprint == null || g.blueprint.isEmpty() || !g.blueprint.isShell(p) || g.blueprint.isWalk(p)) return 0;
        BlockState s = level.getBlockState(p);
        if (com.claudemod.entity.life.MineBlueprint.ore(s) || s.hasBlockEntity() || s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) || s.getCollisionShape(level, p).isEmpty()) return 0;
        return ownPatch(g, level, p.above()) || ownPatch(g, level, p.below()) || openShell(g, level, p.above()) || openShell(g, level, p.below()) ? 2 : 0;
    }
    /** A hole in his mine's shell: a shell cell with nothing in it (an ore hole left open while the vein or a drop is still behind it). */
    static boolean openShell(ClaudeEntity g, ServerLevel level, BlockPos q) {
        return g.blueprint != null && g.blueprint.isShell(q) && level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getFluidState(q).isEmpty();
    }

    public sealed interface Act {
        record Walk(BlockPos feet) implements Act {}
        record Dig(BlockPos pos) implements Act {}
        record Put(BlockPos pos) implements Act {}
        record Door(BlockPos pos) implements Act {}
        record Leap(BlockPos from, BlockPos land, int kind, int down, float hp, double cost) implements Act {} // a drop (4+ down) or a jump over a gap (Leaps works it out, Task.Leap does it)
    }

    private record Node(BlockPos feet, double g, double f, Node from, List<Act> acts, int puts, float hurt, int wet, int fire) {} // fire: puts by lava (wood won't do for those) // hurt: the HP the drops on the way here took; wet: cells in a row with his head under water (his air)

    public record Plan(List<Act> acts, int digs, int puts, int walks, java.util.Set<BlockPos> stays) { public Plan(List<Act> acts, int digs, int puts, int walks) { this(acts, digs, puts, walks, java.util.Set.of()); } } // stays: blocks he puts down that stay put (under Mining Fatigue their take-back is a ~2 min dig; stage 1811)

    /** The cells the last MAY_BEND plan dug through a soft rule of his, with the rule (shortcut: one static, the server thread plans one at a time). */
    public static Map<BlockPos, String> lastBent = Map.of();
    /** The cell a failed search got nearest the goal (null: the last search found its way, or nobody cleared it): the walk part way he can make (FortressScout.travel). */
    public static BlockPos lastNear;
    /** The way to lastNear the failed search found (null: none): handed to the walker with the walk part way there, never searched again (handWay). */
    public static Plan lastNearPlan;
    private static final java.util.Map<java.util.UUID, Object[]> HANDED = new java.util.HashMap<>();
    /**
     * A way one of his choices found, handed to the walk it queues: the walk takes it as it is, never a search of its own for the same spot.
     * Rehearsal s1-17cebccb 05:56:24: FortressScout.travel's 8000-node walk search got to 18, 59, 61 and chose "walk part way" there; the walk's
     * own 3000-node search ran out short of it, Route's fallback legs went nowhere, 14 min at 26, 59, 44; stage from the helper.
     */
    public static void handWay(ClaudeEntity g, BlockPos from, BlockPos to, Plan p) { if (p == null || p.acts().isEmpty()) return; HANDED.put(g.getUUID(), new Object[] {from.asLong(), to.asLong(), p, g.tickCount}); }
    /** The way handed for a walk from {@code from} to {@code to} in the last 20 s, taken (null: none). */
    public static Plan handedWay(ClaudeEntity g, BlockPos from, BlockPos to) { Object[] v = HANDED.get(g.getUUID()); if (v == null || (long) v[0] != from.asLong() || (long) v[1] != to.asLong()) return null; HANDED.remove(g.getUUID()); int age = g.tickCount - (int) v[3]; return age >= 0 && age <= 20 * 20 ? (Plan) v[2] : null; }
    /** The cells the last failed search reached (1: he can't take a step; Stuck's picture of a seal), -1 none yet. */
    public static int lastReached = -1;
    /** What shut him in when the last MAY_BEND search got no further than a few cells: the blocks round them it wouldn't dig, by reason ("": it got about, or found its way). His mind is told (WorkGoal.walkTo). */
    public static String lastShut = "";
    /** The first mob after him near p that a hole there lets at him: from an open cell by p (his own aside, that opens nothing new) it's no more than 7 open cells to it, what a mob walks in the 2 s the hole is open. Null: none. (Its way round, not its line: a zombie a hair behind the wall's corner had none to the cell, was at the hole a step later, 6 -> 0; stage 2027.) Rock on every other side opens onto nobody, however near they stand (rehearsal 06:20:08 and 06:23:45 12-22: zombies 1-2 off through a wall, every block round him "opens onto a Zombie", solid rock to the west too, 1 cell reached; stage 2027). */
    public static net.minecraft.world.entity.Mob opensOnto(ClaudeEntity g, BlockPos p) {
        var level = g.level(); var near = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(p).inflate(2), m -> m.isAlive() && m.getTarget() == g); if (near.isEmpty()) return null;
        BlockPos feet = g.blockPosition();
        for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if (q.equals(feet) || q.equals(feet.above()) || !level.getBlockState(q).getCollisionShape(level, q).isEmpty()) continue;
            var seen = new java.util.HashSet<BlockPos>(java.util.List.of(p, feet, feet.above(), q)); java.util.List<BlockPos> edge = java.util.List.of(q);
            for (int step = 0; step <= 7 && !edge.isEmpty(); step++) { var next = new java.util.ArrayList<BlockPos>();
                for (BlockPos c : edge) { for (var m : near) if (c.equals(m.blockPosition()) || c.equals(BlockPos.containing(m.getEyePosition()))) return m;
                    for (Direction e : Direction.values()) { BlockPos n = c.relative(e); if (seen.add(n) && level.getBlockState(n).getCollisionShape(level, n).isEmpty()) next.add(n); } }
                edge = next; } }
        return null;
    }
    /** Cells where the water came into a cut of his made way and he plugged it (WorkGoal.doBreak), and when: their plugs aren't planned through again for 5 min. */
    public static final java.util.Map<BlockPos, Long> FLOODED_CUT = new java.util.HashMap<>();
    /** Set round a drowning's plans (Watchdog.dugWayToAir): his time to air only. The land's face is tidying for once he's breathing: not priced, and put back like any way cut once he's through, with no wait for its soil mid-escape (its 1.5 s a dig made every way to the air a swim, stage 1011); swimDear, seconds on each cell swum, has the planner show the dug way where it only preferred the water. */
    public static boolean forAir; public static double swimDear;
    /** Each dig priced this many times over (Watchdog.dugWayToAir's second look at its pick: the way with fewest digs, priced in seconds against the first; stage 2762). */
    public static double digDear = 1;
    static double digPerS() { return com.claudemod.entity.life.Weights.w("path.dig_per_s", 5.6) * digDear; }
    /** A block of the game's falling kind (FallingBlock, a brushable sand or gravel) with a cell under it it falls into (vanilla's own FallingBlock.isFree: air, fire, a fluid, a replaceable): any update by it drops it, and whoever stands on it (rehearsal s1-944e0434 05:10:43: gravel over lava at 27, 32, -252, his crossing's first put beside it, dead; stage 2830). */
    public static boolean unstable(net.minecraft.world.level.BlockGetter lv, BlockPos p) { var b = lv.getBlockState(p).getBlock(); return (b instanceof net.minecraft.world.level.block.FallingBlock || b instanceof net.minecraft.world.level.block.BrushableBlock) && net.minecraft.world.level.block.FallingBlock.isFree(lv.getBlockState(p.below())); }
    /** Lava down the column under p before anything solid: where he goes if p drops out from under him. */
    public static boolean lavaUnder(net.minecraft.world.level.BlockGetter lv, BlockPos p) { for (int d = 1; d <= 40; d++) { BlockPos q = p.below(d); var s = lv.getBlockState(q); if (s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return true; if (!s.getCollisionShape(lv, q).isEmpty() || s.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) return false; } return false; }
    /** The last "no way" spent its node budget with ways still open (no proof there's none, as a goal behind bedrock spends any budget: stage 96); false when every cell reachable was tried. For the words only. */
    public static boolean lastRanOut;
    /** Tests: each node's search slowed by this many ns, a busy machine (stage 2498): the search's node budget holds, it takes more ticks. */
    public static long testSlowNs;
    private static java.util.Set<BlockPos> CLOSED = java.util.Set.of(); // (planClosed: cells taken as solid rock for one plan)
    /** MAY_DIG with {@code closed} taken as solid rock, never dug (is there a way round a gap with the gap shut). */
    public static Plan planClosed(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, int budget, java.util.Set<BlockPos> closed) {
        CLOSED = closed; try { return plan(g, level, from, to, within, true, budget, Mode.MAY_DIG, null, 0); } finally { CLOSED = java.util.Set.of(); }
    }
    /** The old entry: digging allowed, no memory of failed cells. */
    public static Plan plan(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget) {
        return plan(g, level, from, to, within, canPlace, budget, Mode.MAY_DIG, null, 0);
    }

    /** The cheapest route from his feet to within {@code within} of {@code to}, or null if none within the search budget. */
    public static Plan plan(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget, Mode mode, Map<BlockPos, Integer> failedAt, int now) {
        return plan(g, level, from, to, within, canPlace, budget, mode, failedAt, now, List.of());
    }

    /** As above, keeping clear of {@code avoid} (hostile mobs): no move ends within 3 of one, and the cells within 7 cost more the closer they are. */
    public static Plan plan(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget, Mode mode, Map<BlockPos, Integer> failedAt, int now, List<net.minecraft.world.phys.Vec3> avoid) {
        return plan(g, level, from, to, within, canPlace, budget, mode, failedAt, now, avoid, 1.0);
    }

    /** As above, the heuristic weighted by w (> 1: a greedy A* for ways that are mostly digging, where a dug block costs several times the walk-based heuristic; the way found is near the cheapest, in far fewer nodes). */
    public static Plan plan(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget, Mode mode, Map<BlockPos, Integer> failedAt, int now, List<net.minecraft.world.phys.Vec3> avoid, double w) {
        return new Search(g, level, from, to, within, canPlace, budget, mode, failedAt, now, avoid, w).run(Long.MAX_VALUE);
    }

    /** A plan as {@link #plan} makes it, spread over ticks: at most {@code path.slice_ms} of search a tick for him (combat and flee reflexes tick between), {@link #PENDING} till it's done; the same call next tick goes on with it, a finished one is answered from memory for 2 s, any other call starts afresh. Its node budget is the whole limit, never the clock: a busy server takes more ticks over the same search (it was a 500 ms cap: a 25-block dig through rock stopped at ~2200 of its 8000 nodes, World 21's lava priced unworkable, r6f-1 13:50:37; stage 2522). shortcut: the world as the search read it can be a second or two old by its end; a walk re-plans on any refusal, upgrade if stale plans show up. */
    public static Plan planSliced(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget, Mode mode, Map<BlockPos, Integer> failedAt, int now, List<net.minecraft.world.phys.Vec3> avoid, double w) {
        String key = from.asLong() + "|" + to.asLong() + "|" + within + "|" + canPlace + "|" + budget + "|" + mode + "|" + w + "|" + avoid;
        int tick = g.tickCount;
        var done = FINISHED.computeIfAbsent(g, k -> new java.util.ArrayDeque<>()); for (Object[] f : done) if (f[0].equals(key) && tick - (int) f[2] <= 40) return (Plan) f[1]; // (several: out in the open walkTo asks without placing, with placing, then greedy; one slot made them evict each other and the greedy one never finished, stage 94 with 982's fix)
        Search s = RUNNING.get(g); if (s == null || !s.key.equals(key) || tick - s.lastTick > 20) { s = new Search(g, level, from, to, within, canPlace, budget, mode, failedAt, now, avoid, w); s.key = key; RUNNING.put(g, s); }
        s.lastTick = tick;
        long[] u = TICK_USED.computeIfAbsent(g, k -> new long[] {-1, 0}); if (u[0] != tick) { u[0] = tick; u[1] = 0; }
        long slice = (long) (com.claudemod.entity.life.Weights.w("path.slice_ms", 15) * 1_000_000L) - u[1];
        if (slice <= 0) return PENDING;
        long t0 = System.nanoTime(); Plan p = s.run(slice); u[1] += System.nanoTime() - t0;
        if (p != PENDING) { RUNNING.remove(g); done.addFirst(new Object[] {key, p, tick}); while (done.size() > 4) done.removeLast(); if (s.slices > 1) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] plan {} -> {} spread over {} ticks ({} slices, {} ms of search, {} nodes): {} (ActionPath.planSliced)", from.toShortString(), to.toShortString(), tick - s.firstTick + 1, s.slices, s.spent / 1_000_000, s.expanded, p == null ? "no way" : p.acts().size() + " acts"); }
        return p;
    }
    /** planSliced: still searching, ask again next tick. */
    public static final Plan PENDING = new Plan(List.of(), 0, 0, 0);
    private static final Map<ClaudeEntity, Search> RUNNING = new java.util.WeakHashMap<>();
    /** His plans searched before a ruling on a cell (Gate.referee) are stale: the next ask searches fresh (live 17:17:32 11-08, the same way through a kept cell 24 times in 3 s; audit 1, stage 1205). */
    public static void forget(ClaudeEntity g) { FINISHED.remove(g); RUNNING.remove(g); }
    private static final Map<ClaudeEntity, java.util.ArrayDeque<Object[]>> FINISHED = new java.util.WeakHashMap<>(); // the last 4 finished: {key, plan, tick}
    private static final Map<ClaudeEntity, long[]> TICK_USED = new java.util.WeakHashMap<>(); // {tick, ns of search in it}

    /** One search's state, kept between slices. */
    private static final class Search {
        final ClaudeEntity g; final ServerLevel level; final BlockPos from, to; final double within, w; final int budget; final Mode mode; int roundFrom; boolean overTheirs, hardFall, noHurt, fallWins, asked; final double look = com.claudemod.entity.life.Weights.w("route.theirs_look_ticks", 20); Search round; double cost; // (overTheirs: a way to the goal he has breaks what is somebody's; round: the search on foot for another, asked: it has answered; cost: of the way found)
        final Costs c; final PriorityQueue<Node> open = new PriorityQueue<>((a, b) -> Double.compare(a.f, b.f));
        /** Each cell's arrivals none of the others beats on every count (cost, and the blocks put when they're scarce, by lava, under water, HP from drops): an arrival any of them beats is never searched. By cost alone, the cheap arrival that had used his blocks pruned the dearer one that hadn't, and the way on needed one; held against the cheapest only, each cell was searched ~20 times over (8000 nodes on 409 cells, a 28-block dig through rock out of his reach; stage 2522). */
        final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<ArrayList<Node>> best = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        boolean beats(Node a, double g0, int p0, int f0, int w0, float h0) { return a.g() <= g0 && (!scarce || a.puts() <= p0) && a.fire() <= f0 && a.wet() <= w0 && a.hurt() <= h0; }
        boolean beaten(BlockPos feet, double g0, int p0, int f0, int w0, float h0) { var l = best.get(feet.asLong()); if (l != null) for (Node a : l) if (beats(a, g0, p0, f0, w0, h0)) return true; return false; }
        void keep(Node n) { long k = n.feet.asLong(); var l = best.get(k); if (l == null) { l = new ArrayList<>(2); best.put(k, l); } l.removeIf(a -> beats(n, a.g(), a.puts(), a.fire(), a.wet(), a.hurt())); l.add(n); }
        boolean kept(Node n) { var l = best.get(n.feet.asLong()); if (l != null) for (Node a : l) if (a == n) return true; return false; }
        Iterable<Node> allKept() { List<Node> o = new ArrayList<>(); for (var l : best.values()) o.addAll(l); return o; }
        final java.util.Set<BlockPos> heldWalks; // (Gate.heldWalks: legs the queue would turn away)
        final boolean scarce; int expanded; long spent; int slices, lastTick, firstTick; String key = "";
        final int swimCap; // the most cells in a row under water a way may swim
        Search(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double within, boolean canPlace, int budget, Mode mode, Map<BlockPos, Integer> failedAt, int now, List<net.minecraft.world.phys.Vec3> avoid, double w) {
            this.g = g; this.level = level; this.from = from; this.to = to; this.within = within; this.w = w; this.budget = budget; this.mode = mode; firstTick = g.tickCount;
            c = new Costs(g, level, canPlace, mode, failedAt, now); c.avoid = avoid; heldWalks = com.claudemod.entity.life.Gate.heldWalks(g);
            open.add(new Node(from.immutable(), 0, w * h(from, to), null, List.of(), 0, 0f, 0, 0));
            keep(open.peek());
            int air = g.getAirSupply(); swimCap = air < 120 && c.water(from.above()) && !c.water(to.above()) && c.passable(to.above()) ? Math.max(1, Math.max(0, air) / 10 + Math.max(0, (int) g.getHealth() - 2)) : Math.max(1, air / 20); // half the air left, there and back; short of air under water with the air his goal, no way back is needed: all of it, and the drowning his health takes (2 HP and 2 cells a second) less a heart (at air 0 half was nothing: every swim over a cell refused, the one to the air 4 off too, death 551 live 21:55 11-19, stage 1785)
            scarce = c.maxPuts < 2 * (Math.abs(from.getX() - to.getX()) + Math.abs(from.getY() - to.getY()) + Math.abs(from.getZ() - to.getZ())) + 16; // blocks that can run short on this way: then fewer puts is a way of its own (with plenty, 538 expanded each cell ~3 times for it, out of nodes under a fortress)
        }
        boolean quiet; // (asked beside another search: its "no" is that one's to say)
        Plan arrivedAt(Node n) { cost = n.g(); coverNote(c, from, to); /* (never the cell under a goal he can stand on: that's its floor, dug out to "arrive" a block short, and the last step up had nothing to stand on: stage 937, live 03:44 11-07 in a 4-deep hole for minutes) */ leapNote(c, from, to, n); Plan pl = unwind(n); { java.util.Set<BlockPos> st = new java.util.HashSet<>(); for (Act a : pl.acts()) if (a instanceof Act.Put pu && com.claudemod.entity.life.Decide.fatigueAt(g, level, pu.pos()) < 1) st.add(pu.pos().immutable()); if (!st.isEmpty()) pl = new Plan(pl.acts(), pl.digs(), pl.puts(), pl.walks(), st); } if (mode == Mode.MAY_DIG && c.bp) prune(level.getGameTime()); if (mode == Mode.MAY_DIG && c.bp) for (Act a : pl.acts()) if (a instanceof Act.Dig dg && cuttableShell(g, level, dg.pos())) { SHELL_CUT.put(dg.pos().immutable(), level.getGameTime()); SHELL_CUT_BY.put(dg.pos().immutable(), g); } if (mode == Mode.MAY_BEND) { Map<BlockPos, String> b = new java.util.LinkedHashMap<>(); for (Act a : pl.acts()) if (a instanceof Act.Dig dg && c.bent.containsKey(dg.pos())) b.put(dg.pos(), c.bent.get(dg.pos())); lastBent = b; }
            { Map<String, Integer> byHand = new java.util.TreeMap<>(); BlockPos first = null; for (Act a : pl.acts()) if (a instanceof Act.Dig dg && c.hand.contains(dg.pos())) { if (first == null) first = dg.pos(); byHand.merge(level.getBlockState(dg.pos()).getBlock().getName().getString() + " ~" + String.format("%.1f", c.digSeconds(dg.pos())) + " s", 1, Integer::sum); g.work.punchByHand(dg.pos()); }
              if (first != null) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: dug by hand on the way, no tool for them on him (quick by hand, nothing drops): {}, the first at {} (ActionPath.plan)", from.toShortString(), to.toShortString(), byHand, first.toShortString()); }
            return pl; }
        /** The cheapest way to the goal found so far; null: none yet. */
        Node reached() { Node got = null; for (Node k : allKept()) if (arrived(k) && !airShort(k) && (got == null || k.g() < got.g())) got = k; return got; }
        boolean fellLow(Node n) { for (Node k = n; k != null; k = k.from) for (Act a : k.acts) if (a instanceof Act.Leap l && l.hp() > 0 && c.lowDear.contains(l.land())) return true; return false; }
        boolean breaksTheirs(Node n) { for (Node k = n; k != null; k = k.from) for (Act a : k.acts) if (a instanceof Act.Dig d && c.structure(d.pos())) return true; return false; }
        final java.util.Set<BlockPos> wetPriced = new java.util.HashSet<>();
        /** The dig of the goal from there under water, and the swim in and back out: longer than his air, not done on one breath. */
        boolean airShort(Node n) { double wx = c.wetDig(n.feet); if (wx <= 1 || c.passable(to)) return false; return c.digSeconds(to) * wx + 2 * n.wet * com.claudemod.entity.life.Weights.w("path.swim_cell_s", 0.5) > g.getAirSupply() / 20.0; }
        boolean arrived(Node n) { if (Math.sqrt(n.feet.distSqr(to)) > within || inCut(n)) return false; if (!n.feet.equals(to.below())) return true; int dn = c.dugMark; c.dugMark = -1; try { return !(c.floor(to) && !c.passable(to.below())); } finally { c.dugMark = dn; } } // (the goal's floor as the world has it: dug by the way, it is still the floor he was to stand on, stage 937)
        /** Feet or head in a cell of his mine's shell this way cut: it goes back at the way's end, the put-back moves him off the goal and the walk cuts it again (live 04:22 12-13 World 20, his branch floor 15+ min; stage 2323). The goal's own cells and his face's wall (left open) aside: the way goes on past the cut. */
        boolean inCut(Node n) {
            if (!c.bp || mode != Mode.MAY_DIG && mode != Mode.MAY_BEND || within <= 1.0 && c.passable(to)) return false; // (a goal within 1 he can stand in: the way's own GoTo to it carries him on out of the cut, stage 935)
            for (BlockPos q : new BlockPos[] {n.feet, n.feet.above()}) { if (q.equals(to) || q.equals(to.above()) || !g.blueprint.isShell(q) || com.claudemod.director.ClaudeLife.aheadOfFace(g, q)) continue;
                for (Node a0 = n; a0 != null; a0 = a0.from) for (Act x : a0.acts) if (x instanceof Act.Dig d0 && d0.pos().equals(q)) return true; }
            return false;
        }
        /** Searches on for up to {@code sliceNs}: the plan, null (no way in its node budget), or PENDING (the slice ran out, the budget not). */
        Plan run(long sliceNs) {
            long t0 = System.nanoTime(); slices++;
            while (!open.isEmpty() && expanded++ < budget) {
                if ((overTheirs || hardFall) && expanded >= 64 && sliceNs != Long.MAX_VALUE && !asked) { // the way he has breaks somebody's: the ways on foot alone (doors, drops, jumps) are looked through before the rest, ~0.06 ms a step against ~0.5 (rr-audit 01:42 12-22: 3001 steps up on digs and puts round the roof, the roof cut as "the only way", the door unread; stage 2918)
                    if (round == null) { round = overTheirs ? new Search(g, level, from, to, within, false, budget, Mode.NO_DIG, c.failedAt, c.now, c.avoid, 1.5) : new Search(g, level, from, to, within, c.canPlace, budget, mode, c.failedAt, c.now, c.avoid, Math.max(lineWeight(level, from, to), com.claudemod.entity.life.Weights.w("route.no_fall_weight", 9))); round.quiet = true; round.noHurt = !overTheirs; roundFrom = slices; } // (hardFall: the way he has takes HP where being low is dear: another with no such fall, straight for the goal; the wide search put its 3001 steps in the rock round the hole and never had the stairs, stage 2011)
                    boolean out = false; long left = sliceNs - (System.nanoTime() - t0); Plan pr = left <= 0 ? PENDING : round.run(left); if (pr == PENDING) { if (slices < Math.max(0.7 * look, roundFrom + 6)) /* (a way found late in the search: six ticks for the look all the same) */ { expanded--; spent += System.nanoTime() - t0; return PENDING; } pr = null; out = true; }
                    Node got = reached(); double cg = 0, cr = 0; if (round.noHurt && got != null && c.chased > 0) { c.dugMark = -1; for (Node k = got; k != null; k = k.from) cg += c.chaseCost(k.acts.stream()); if (pr != null) cr = c.chaseCost(pr.acts().stream()); } boolean takes = pr != null && got != null && round.cost + cr < got.g() + cg; fallWins = pr != null && !takes && c.chased > 0; if (cg + cr > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] with what is after him: +{} for the digs of the way that falls, +{} for the other (ActionPath.plan)", Math.round(cg), Math.round(cr));
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: the way he has after {} steps {} (cost {}); {}: {} ({} steps, {} ms){} (ActionPath.plan)", from.toShortString(), to.toShortString(), expanded, round.noHurt ? "is a fall that hurts" : "breaks somebody's", got == null ? "-" : String.format("%.1f", got.g()), round.noHurt ? "with no such fall" : "on foot alone", pr == null ? out ? "none in the time he had" : "no way" : "a way, cost " + String.format("%.1f", round.cost), round.expanded, round.spent / 1_000_000, takes ? ": that one" : "");
                    asked = true; if (takes) { spent += System.nanoTime() - t0; return pr; } }
                if (asked && overTheirs && !round.noHurt && slices > look || fallWins) break; // (a way in hand, none on foot: the rest is looked at for about a second in all, he stands meanwhile; the way he has then, told as not the only one)
                if ((expanded & 15) == 0 && System.nanoTime() - t0 > sliceNs) { expanded--; spent += System.nanoTime() - t0; return PENDING; } // (this tick's slice is spent: on next tick)
                if (testSlowNs > 0) { long sl = System.nanoTime() + testSlowNs; while (System.nanoTime() < sl) Thread.onSpinWait(); }
                Node n = open.poll();
                if (!kept(n)) { expanded--; continue; } // (a stale entry: a way here that beats it was found since)
                { c.dugMark = ++c.dugNext; boolean any = false; for (Node a0 = n; a0 != null; a0 = a0.from) for (Act x : a0.acts) if (x instanceof Act.Dig d0) { c.markDug(d0.pos()); any = true; } if (!any) c.dugMark = -1; } // (stamped in the plan's section arrays: a set of boxed Longs looked up on every block read was ~10% of a node)
                double dd = Math.sqrt(n.feet.distSqr(to));
                if (arrived(n)) { double wx = c.wetDig(n.feet); double ts0 = wx > 1 && !c.passable(to) ? c.digSeconds(to) : 0;
                    if (airShort(n)) { c.digAirRefused++; continue; } // (a dig under water there and the swim in and back out: longer than his air, it can't be done on one breath; live 06:01 11-12 copper floating 25x slow on ~15 s of air, down and up every 22 s; stage 1597)
                    if (ts0 > 0 && wetPriced.add(n.feet.immutable())) { double extra = ts0 * (wx - 1) * digPerS(); Node n2 = new Node(n.feet, n.g + extra, n.f + extra, n.from, n.acts, n.puts, n.hurt, n.wet, n.fire); var l2 = best.get(n.feet.asLong()); l2.set(l2.indexOf(n), n2); open.add(n2); expanded--; continue; } // (the dig of the target from here, under water: a dry spot beside it may beat it)
                    return arrivedAt(n); }
                c.hurtNow = n.hurt;
                for (Move m : c.moves(n.feet)) {
                    if (c.bodyFrom != null && c.bodyFrom.contains(n.feet.asLong()) && m.acts.stream().noneMatch(ax -> ax instanceof Act.Put || ax instanceof Act.Dig)) { /* (a move that puts or digs first is not the step his body judged: a block put into the fire under the lip's next cell makes it a flat step, stage 2799) */ String no = com.claudemod.entity.body.Controls.refusedStepWhy(c.g, n.feet, m.feet, 20 * 30); if (no != null) { c.refuse("step " + n.feet.toShortString() + " -> " + m.feet.toShortString(), "his body refused it at the lip: " + no); continue; } } // (the refusal fed back: the re-plan handed back the step his body had just refused, 20 s, rehearsal s1-17cebccb 5:49:50; stage 2770)
                    if (noHurt && m.acts.stream().anyMatch(ax -> ax instanceof Act.Leap l0 && l0.hp() > 0)) continue;
                    int np = n.puts, nf = n.fire; float nh = n.hurt; for (Act a : m.acts) { if (a instanceof Act.Put pu) { np++; if (c.byLava(pu.pos())) nf++; } else if (a instanceof Act.Leap lp) nh += lp.hp(); }
                    if (np > c.maxPuts || nf > c.fireProof) continue; // (by lava only blocks that don't burn: a log bridge over a lava lake caught fire under him, death 77 11-10, stage 1389) // (no more blocks put down than he has: the third put of a bridge with two dirt left him at the lip of a mineshaft)
                    int ww = c.wetWork(n.feet, m.acts); if (ww > 0 && n.wet + ww > swimCap) { c.airRefused++; c.swimCap = swimCap; continue; } // (his digs and puts with his head under water spend his air as the swim does)
                    int nw = c.water(m.feet.above()) || c.water(m.feet) && !c.passable(m.feet.above()) ? n.wet + 1 + ww : 0; // (under water with no air: water over his head, or a 1-high flooded passage with rock over it; the rock read as air started the run again at every cell: 27 in a row on a 15-cell breath, death 43 live 23:13 11-21, stage 1792)
                    if (nw > swimCap) { c.airRefused++; c.swimCap = swimCap; continue; } // a swim under water no longer than half the air he has left (~10 ticks a cell): there and back, a player turns back from an unknown flooded passage while he still can (live 12:02 11-04: 10 cells in, drowned); half of what's left, not half a full tank less what's spent: at air 119 that refused every move, the one up to the air too (D2D review 84, stage 1557)
                    double ng = n.g + m.cost + (!heldWalks.isEmpty() && !m.feet.equals(to) && heldWalks.contains(m.feet) ? com.claudemod.entity.life.Weights.w("path.held_walk", 60) : 0) /* (a leg the queue would turn away: another way up to ~10 s longer is taken; with none, the queue's no is said at once (queueWay)) */ + (swimDear > 0 && c.water(m.feet) ? swimDear : 0);
                    if (beaten(m.feet, ng, np, nf, nw, nh)) continue;
                    Node nn = new Node(m.feet, ng, ng + w * h(m.feet, to), n, m.acts, np, nh, nw, nf);
                    keep(nn); open.add(nn); if (!overTheirs && !quiet && arrived(nn)) { if (breaksTheirs(nn)) overTheirs = true; else if (nn.hurt > 0 && fellLow(nn)) hardFall = true; }
                }
            }
            if (!open.isEmpty()) { Node got = reached(); // the budget ran out with a way to the goal already found, only not yet the cheapest: that way, never "no way" (live 02:13 11-11 mid-fight: "nearest 242, 79, 506, 0.0 off", no way, 6 times in 5 s; stage 1483)
              if (got != null) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: the search budget ran out ({} nodes) with the goal reached: that way, cost {} (ActionPath.plan)", from.toShortString(), to.toShortString(), expanded, String.format("%.1f", got.g())); for (Node k = got; k != null; k = k.from) for (Act a : k.acts) if (a instanceof Act.Dig d && c.structure(d.pos())) UNSURE.put(d.pos().immutable(), level.getGameTime()); return arrivedAt(got); } }
            spent += quiet ? System.nanoTime() - t0 : 0; if (quiet) return null;
            coverNote(c, from, to); leapNote(c, from, to, null);
            { Node near = null; for (Node k : allKept()) if (near == null || h(k.feet, to) < h(near.feet, to)) near = k; lastNear = near == null ? null : near.feet.immutable(); lastNearPlan = near == null || near.from == null ? null : unwind(near); lastReached = best.size(); lastRanOut = !open.isEmpty(); lastShut = mode == Mode.MAY_BEND ? shutBy(c, best.keySet()) : "";
              com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: no way: {} ({} of {} nodes, {} cells reached, {} blocks to put; nearest {}, {} off) (ActionPath.plan)", from.toShortString(), to.toShortString(), open.isEmpty() ? "every cell reachable tried" : "the search budget ran out", expanded, budget, best.size(), c.maxPuts, near == null ? "-" : near.feet.toShortString(), near == null ? "-" : String.format("%.1f", Math.sqrt(near.feet.distSqr(to)))); }
            if (!open.isEmpty()) { StringBuilder ln = new StringBuilder(); int n0 = Math.max(Math.abs(to.getX() - from.getX()), Math.max(Math.abs(to.getY() - from.getY()), Math.abs(to.getZ() - from.getZ()))); // the budget ran out: the straight line's solid cells and what each is to him (review 306, 22:52 11-06: 6 along his own tunnel "no way"; the cause never said)
              for (int k = 1; k <= Math.min(n0, 24) && ln.length() < 600; k++) { BlockPos q0 = new BlockPos(from.getX() + Math.round((float) (to.getX() - from.getX()) * k / n0), from.getY() + Math.round((float) (to.getY() - from.getY()) * k / n0), from.getZ() + Math.round((float) (to.getZ() - from.getZ()) * k / n0));
                for (BlockPos q : new BlockPos[] {q0, q0.above()}) { var qs = level.getBlockState(q); if (qs.getCollisionShape(level, q).isEmpty()) continue;
                  ln.append(" ").append(q.toShortString()).append("=").append(qs.getBlock().getName().getString()).append(qs.getDestroySpeed(level, q) < 0 ? " (unbreakable)" : c.hisBuild(q) ? " (his build" + (c.bp && c.g.blueprint.isShell(q) ? ": his mine's shell" : "") + ")" : c.structure(q) ? " (a structure's)" : digWhy(c, q)).append(";"); } }
              com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: the straight line's solid cells:{} (ActionPath.plan)", from.toShortString(), to.toShortString(), ln.length() == 0 ? " none" : ln.toString()); }
            if (!c.passable(to)) { StringBuilder gl = new StringBuilder(); int r0 = (int) Math.ceil(within); // a goal on a solid block (a furnace, a chest): each cell within reach of it as the search saw it (D2D 23:34 11-07, review 275: the walk to his furnace at -36,58,-205 within 2.5, "nearest 2.8 off", nothing said what the nearer cells were)
              for (BlockPos q0 : BlockPos.betweenClosed(to.offset(-r0, -r0, -r0), to.offset(r0, r0, r0))) { BlockPos q = q0.immutable(); if (q.equals(to) || Math.sqrt(q.distSqr(to)) > within) continue;
                  String what = !c.passable(q) ? c.bs(q).getBlock().getName().getString() : !c.fs(q).isEmpty() ? (c.fs(q).is(net.minecraft.tags.FluidTags.LAVA) ? "lava" : c.fs(q).isSource() ? "water" : "flowing water") : !c.passable(q.above()) ? "no head room (" + c.bs(q.above()).getBlock().getName().getString() + ")" : c.passable(q.below()) && c.fs(q.below()).isEmpty() ? "no floor" : best.containsKey(q.asLong()) ? "reached?!" : "standable, not reached";
                  if (!what.equals(c.bs(q).getBlock().getName().getString()) || q.distManhattan(to) == 1) gl.append("; ").append(q.toShortString()).append(" ").append(what); }
              com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: the goal is {}; the cells within {} of it{} (ActionPath.plan)", from.toShortString(), to.toShortString(), c.bs(to).getBlock().getName().getString(), within, gl.length() == 0 ? ": all solid" : gl); }
            return null; // (a partial route to the closest spot is not what a player does: he'd rather pick another way)
        }
    }

    /** lastShut's words: "his own plug (2 blocks, the first at 1, 2, 3); a hazard, ...". */
    private static String shutBy(Costs c, java.util.Set<Long> cells) {
        if (cells.size() > 8) return ""; // (he got about: what stopped him is further on, the log's to say)
        c.dugMark = -1; Map<String, java.util.Set<BlockPos>> by = new java.util.LinkedHashMap<>();
        for (long k : cells) { BlockPos f = BlockPos.of(k); for (int i = 0; i < 10; i++) { BlockPos q = i == 8 ? f.above(2) : i == 9 ? f.below() : f.relative(Direction.from2DDataValue(i / 2)).above(i % 2);
            if (c.bs(q).getCollisionShape(c.level, q).isEmpty()) continue; String w = digWhy(c, q); if (w.startsWith(" (kept: ")) by.computeIfAbsent(w.substring(8, w.length() - 1), x -> new java.util.LinkedHashSet<>()).add(q); } }
        return String.join("; ", by.entrySet().stream().sorted((x, y) -> y.getValue().size() - x.getValue().size()).limit(3).map(e -> e.getKey() + " (" + e.getValue().size() + (e.getValue().size() == 1 ? " block, at " : " blocks, the first at ") + e.getValue().iterator().next().toShortString() + ")").toList());
    }

    private static void coverNote(Costs c, BlockPos from, BlockPos to) {
        if (c.digAirRefused > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: {} spot(s) to dig it from under water turned down: the dig there and the swim back out are longer than his air ({}) (ActionPath.plan)", from.toShortString(), to.toShortString(), c.digAirRefused, c.g.getAirSupply());
        if (c.airRefused > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: {} swims, digs and puts under water refused as longer than his air allows ({} cells in a row) (ActionPath.plan)", from.toShortString(), to.toShortString(), c.airRefused, c.swimCap);
        if (c.coverLeft > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: his cover's cells left alone ({} looks at them refused): never dug through (ActionPath.plan)", from.toShortString(), to.toShortString(), c.coverLeft);
    }

    private static final Map<java.util.UUID, Integer> refusedSaid = new HashMap<>();
    /** Each drop and jump the way takes, with its cost; the structure blocks it digs; and the drops and jumps turned down, with why (no way at all: always; else once per 10 s). Never a silent path. */
    private static void leapNote(Costs c, BlockPos from, BlockPos to, Node n) {
        int sd = 0; StringBuilder sdAt = new StringBuilder();
        for (Node k = n; k != null; k = k.from) for (Act a : k.acts) {
            if (a instanceof Act.Leap l) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: {} off {} onto {} ({}{} HP; he's at {}, keeps {}{}){}, cost {} (ActionPath.plan)", from.toShortString(), to.toShortString(), Leaps.kindName(l.kind()), l.from().toShortString(), l.land().toShortString(), l.kind() == Leaps.DROP ? l.down() + " down, " : "", Leaps.fmt(l.hp()), Leaps.fmt(c.hp), (int) c.margin, c.fightKeep > 0 ? String.format(", ~%.0f HP more for the fight at the end, short of it priced at his heal-first", c.fightKeep) : "", c.ledgeSaid.getOrDefault(l.land(), "") + c.lowSaid.getOrDefault(l.land(), ""), String.format("%.1f", l.cost()));
            else if (a instanceof Act.Dig dg && c.structure(dg.pos())) { sd++; sdAt.append(' ').append(c.level.getBlockState(dg.pos()).getBlock().getName().getString()).append(" at ").append(dg.pos().toShortString()); }
        }
        if (sd > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: through {} structure block(s) ({}): no cheaper way round in the search; each goes back once he's past, where he has room for it (ActionPath.plan)", from.toShortString(), to.toShortString(), sd, sdAt.toString().trim());
        if (c.refused.isEmpty()) return;
        Integer last = refusedSaid.get(c.g.getUUID());
        if (n != null && last != null && c.g.tickCount - last < 200 && last <= c.g.tickCount) return;
        refusedSaid.put(c.g.getUUID(), c.g.tickCount);
        StringBuilder sb = new StringBuilder(); int i = 0; for (var e : c.refused.entrySet()) { if (i++ >= 4) break; sb.append(i > 1 ? "; " : "").append(e.getKey()).append(": ").append(e.getValue()); }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} -> {}: {} drop(s)/jump(s) turned down{}: {} (ActionPath.plan)", from.toShortString(), to.toShortString(), c.refused.size(), n == null ? ", and no way at all" : ", a way without them taken", sb);
        if (n == null) { var e = c.refused.entrySet().iterator().next(); Leaps.refusedNote(c.g, e.getKey() + ": " + e.getValue()); }
    }

    /** A structure's own block, kept intact (the user, 17:08: "generally you wanna keep the nether fortress intact"): nether bricks and their fence / stairs / slabs / walls, polished blackstone and its bricks, gilded blackstone, anywhere; inside a fortress, bastion, village, temple, outpost, igloo, mansion or ruin piece on record, that structure's own blocks (Structures.signOf; a bastion's plain blackstone too). */
    /** Cells a plan priced as a player's own block (Costs.theirs), with when: a way that digs one puts it back behind him (tasks). */
    static final java.util.Map<BlockPos, Long> THEIRS = new java.util.concurrent.ConcurrentHashMap<>();
    /** Cells of somebody's a way breaks: the search ran out of steps before it had looked for every other way (UNSURE); no room on him for the piece, so it can't go back (NO_ROOM). */
    static final java.util.Map<BlockPos, Long> UNSURE = new java.util.concurrent.ConcurrentHashMap<>(), NO_ROOM = new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean lately(java.util.Map<BlockPos, Long> m, ServerLevel level, BlockPos p) { Long t = m.get(p); return t != null && level.getGameTime() - t < 20 * 60 && level.getGameTime() >= t; }
    static final java.util.Map<BlockPos, Long> REPLUG = new java.util.concurrent.ConcurrentHashMap<>(), WET_DUG = new java.util.concurrent.ConcurrentHashMap<>(); // his plugs with water behind them priced as a dig: put back once he's past (tasks); those a way of his digs, the water known
    /** His plug with water behind it, dug by a way planned with that water (put back once he's past): no breach for doBreak's water reflex to plug. */
    public static boolean wetPlugPlanned(ServerLevel level, BlockPos p) { Long t = WET_DUG.get(p); return t != null && level.getGameTime() - t < 20 * 60 && level.getGameTime() >= t; }
    /** A block only people make: planks, wool, beds, doors, trapdoors, fences and gates, stairs, slabs and walls, glass, bricks, concrete, polished, smooth, chiseled and cut stone, cobblestone, glazed terracotta, a crafting table, furnace, chest, barrel or bookshelf. */
    public static boolean madeBlock(BlockState s) {
        if (s.is(net.minecraft.tags.BlockTags.PLANKS) || s.is(net.minecraft.tags.BlockTags.WOOL) || s.is(net.minecraft.tags.BlockTags.BEDS) || s.is(net.minecraft.tags.BlockTags.DOORS) || s.is(net.minecraft.tags.BlockTags.TRAPDOORS) || s.is(net.minecraft.tags.BlockTags.FENCES) || s.is(net.minecraft.tags.BlockTags.FENCE_GATES) || s.is(net.minecraft.tags.BlockTags.STAIRS) || s.is(net.minecraft.tags.BlockTags.SLABS) || s.is(net.minecraft.tags.BlockTags.WALLS)) return true;
        String b = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return b.contains("glass") || b.contains("brick") || b.contains("concrete") && !b.contains("powder") || b.startsWith("polished_") || b.startsWith("smooth_") && !b.equals("smooth_basalt") || b.startsWith("chiseled_") || b.startsWith("cut_") || b.equals("cobblestone") || b.contains("glazed_terracotta") || b.equals("crafting_table") || b.equals("furnace") || b.equals("chest") || b.equals("barrel") || b.equals("bookshelf");
    }
    public static boolean structureBlock(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir() || !s.getFluidState().isEmpty() && s.getCollisionShape(level, p).isEmpty()) return false;
        String b = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        if (b.contains("nether_brick") || b.contains("polished_blackstone") || b.equals("gilded_blackstone")) return true;
        if (s.is(net.minecraft.tags.BlockTags.LOGS) && naturalTree(level, p)) return false; // a tree growing in a village's bounds is a tree, not the village (World 17 02:21, reviews 89/128: oaks left half chopped)
        for (var pc : com.claudemod.director.Structures.piecesNear(level, p, 0)) {
            if (!pc.box().isInside(p)) continue;
            String k = com.claudemod.director.Structures.key(pc.id());
            if (k == null || !STRUCT_KEYS.contains(k)) continue;
            if (com.claudemod.director.Structures.signOf(pc.id(), s) || k.equals("bastion_remnant") && s.is(net.minecraft.world.level.block.Blocks.BLACKSTONE)) return true;
        }
        return false;
    }
    /** A log with natural leaves (not persistent: grown, never placed) within 2 of it or of its trunk's top: a tree's, not a building's (an oak's lower trunk is 3+ below its leaves: live 06:59 World 17, left half chopped by a village). */
    public static boolean naturalTree(ServerLevel level, BlockPos p) { if (!com.claudemod.entity.life.FarSight.there(level, p.offset(-2, 0, -2), p.offset(2, 0, 2))) return false;
        BlockPos top = p; for (int k = 0; k < 32 && level.getBlockState(top.above()).is(net.minecraft.tags.BlockTags.LOGS); k++) top = top.above();
        for (BlockPos c : new BlockPos[] {p, top}) for (BlockPos q : BlockPos.betweenClosed(c.offset(-2, -1, -2), c.offset(2, 2, 2))) { BlockState l = level.getBlockState(q); if (l.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock && !l.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT)) return true; }
        return false;
    }
    /**
     * Whether to keep a structure's block intact against the job that wants it broken (doBreak): its worth to the structure, priced,
     * against going round or another spot. A village's hay, crops and beds are its stores, his to use (the user: villages used when
     * useful, beds taken, golem iron; keep the village standing): cheap. Walls, roofs, a fortress's bricks: dear. Was a refusal of
     * every block in a piece's box that looked like the structure (World 17 02:40: village_food refused its own hay x3, the user had to say "break them").
     */
    public static boolean keepStructure(com.claudemod.entity.ClaudeEntity g, ServerLevel level, BlockPos p, BlockState s, boolean say) {
        if (com.claudemod.entity.life.TempLedger.has(g, p)) return false; // his own block (a cover, a step) set down in its bounds: his to take back, not the structure's (live 03:25 11-06, review 561: his cobble at a village refused as "a structure's own block" every errand)
        double dear = s.is(net.minecraft.world.level.block.Blocks.HAY_BLOCK) ? com.claudemod.entity.life.Weights.w("structure.dear_s.hay", 3)
            : s.is(net.minecraft.tags.BlockTags.CROPS) ? com.claudemod.entity.life.Weights.w("structure.dear_s.crop", 3)
            : s.is(net.minecraft.tags.BlockTags.BEDS) ? com.claudemod.entity.life.Weights.w("structure.dear_s.bed", 5)
            : com.claudemod.entity.life.Weights.w("structure.dear_s.build", 600); // (a wall, a roof, a fortress brick: a player goes round)
        var pick = com.claudemod.entity.life.Decide.choose(g, "structure.break", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath() + " at " + p.toShortString(), say,
            java.util.List.of(com.claudemod.entity.life.Decide.Option.of("break it", dear, "its worth to the structure"), com.claudemod.entity.life.Decide.Option.of("keep it intact", com.claudemod.entity.life.Weights.w("structure.keep_s", 60), "the way round, or another spot for the job")));
        return pick == null || pick.name().equals("keep it intact");
    }
    static final java.util.Set<String> STRUCT_KEYS = java.util.Set.of("fortress", "bastion_remnant", "village", "desert_pyramid", "jungle_pyramid", "pillager_outpost", "igloo", "mansion", "ocean_ruin", "trail_ruins", "end_city", "stronghold");
    /** Structure cells a planned way digs (no way round): the dig guard lets these through for 5 minutes; tasks() puts each back. */
    private static final Map<BlockPos, Long> STRUCT_OK = new HashMap<>();
    /** His mine's shell cells a MAY_DIG plan cuts (game time): tasks puts each back once he's past. */
    private static final Map<BlockPos, Long> SHELL_CUT = new HashMap<>();
    private static final Map<BlockPos, com.claudemod.entity.ClaudeEntity> SHELL_CUT_BY = new HashMap<>(); // (who planned the cut: his access-notch choice in tasks())
    /** A structure cell a job of his opens on purpose (the highway's doorway into the fortress it meets): the dig guard lets it through for 5 minutes, nothing puts it back. */
    public static void allowStructureDig(ServerLevel level, BlockPos p) { prune(level.getGameTime()); STRUCT_OK.put(p.immutable(), level.getGameTime()); }
    /** Drops what the readers already ignore (a shell cut past 60 s, a structure dig past 5 min) and the bodies that planned those cuts: the maps grew all session, dead bodies kept alive (audit 14). */
    static void prune(long now) { SHELL_CUT.values().removeIf(t -> now - t > 20 * 60); SHELL_CUT_BY.keySet().retainAll(SHELL_CUT.keySet()); SHELL_CUT_BY.values().removeIf(by -> by.isRemoved()); STRUCT_OK.values().removeIf(t -> now - t >= 20 * 300 || now < t); UNSURE.values().removeIf(t -> now - t >= 20 * 60 || now < t); NO_ROOM.values().removeIf(t -> now - t >= 20 * 60 || now < t); }
    public static boolean structureDigOk(ServerLevel level, BlockPos p) { if (FortressEnds.doorBrick(p)) return true; Long t = STRUCT_OK.get(p); return t != null && level.getGameTime() - t < 20 * 300 && level.getGameTime() >= t; } // (a brick of his highway's doorway into the fortress: his own way in, cut once)

    /** The straight-line log's word on a cell he'd dig: its price as the plan reads it, or the rule that keeps it (the label "a dig" on every refused cell hid the cause: review 40, 00:53 11-07, 27 of stone "a dig" each and no way found). */
    private static String digWhy(Costs c, BlockPos q) {
        double sec = c.digSeconds(q);
        if (sec >= 0) return " (a dig, " + String.format("%.1f", sec) + " s)";
        ServerLevel level = c.level; var s = level.getBlockState(q);
        if (c.closed.contains(q)) return " (kept: closed to this plan)";
        if (c.g.coverCell(q) && !c.his()) return " (kept: his cover)";
        if (c.mode == Mode.NO_DIG) return " (kept: no digging on this walk)";
        if (s.is(net.minecraft.tags.BlockTags.LOGS)) return " (kept: the tree rule)";
        String hz = com.claudemod.director.ClaudeLife.hazard(c.g, level, q, 1); if (hz != null) return " (kept: a hazard, " + hz + ")";
        if (c.lavaBy(q)) return " (kept: lava by it)";
        for (Direction d : Direction.values()) if (!level.getFluidState(q.relative(d)).isEmpty()) return " (kept: holds " + (level.getFluidState(q.relative(d)).is(net.minecraft.tags.FluidTags.LAVA) ? "lava" : "water") + " back at " + q.relative(d).toShortString() + ")";
        if (s.getBlock() instanceof net.minecraft.world.level.block.FallingBlock) return " (kept: it falls on him)";
        { var foe = opensOnto(c.g, q); if (foe != null && (!c.his() || c.kills(foe))) return " (kept: opens onto a " + foe.getType().getDescription().getString() + " after him" + (c.his() ? ", " + String.format("%.1f", c.foeHit(foe)) + " a hit against his " + (int) Math.ceil(c.g.getHealth()) + " health" : "") + ")"; }
        if (c.g != null && com.claudemod.entity.life.Gate.keptFromDig(c.g, q)) return " (kept: the referee's, refused before)";
        if (s.getDestroySpeed(level, q) < 0) return " (kept: unbreakable)";
        if (c.g != null && !c.g.mayWork(q)) return " (kept: the game won't let him dig here: spawn protection or the world border)";
        if (s.hasBlockEntity()) return " (kept: a block with contents)";
        if (s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) && !com.claudemod.director.ClaudeLife.isTempStation(c.g, q) && !com.claudemod.director.ClaudeLife.stationPickup(q)) return " (kept: a crafting station, not one of his temp tables)"; // (live 23:01 11-11, review 230509-8: a table read \"no tool for it\" with an axe and a pick on him)
        if (c.owner != null && com.claudemod.director.ClaudeLife.protectedBlock(c.g, c.owner, q)) return " (kept: a protected block)";
        if (c.hisBuild(q)) return " (kept: his build)";
        if (com.claudemod.entity.life.TempLedger.isPlug(c.g, q)) return " (kept: his own plug)";
        return " (kept: no tool for it)";
    }
    /**
     * The greedy search's weight for this way: what the straight line costs a block (a dug cell, a bridge block over a gap, more
     * over lava, a tower step a block up) over the heuristic's count, never under 2.5. A fixed 2.5 found stage 535's bridge, but
     * a lava gap costs ~28 a block and a tower 14 a step up: the search spread over the shelf round him and ran out of budget
     * (D2D reviews 105317-38, 13 over lava, "no way" then a bore at 0.4 b/s; 104811-26, a ledge 8 up, four searches then a tower).
     */
    public static double lineWeight(ServerLevel level, BlockPos from, BlockPos to) {
        double hh = h(from, to); if (hh < 1) return 2.5;
        boolean nether = level.dimensionType().ultraWarm(); double putWorld = nether ? com.claudemod.entity.life.Weights.w("path.nether_put_world", 18) : 0, digWorld = nether ? com.claudemod.entity.life.Weights.w("path.nether_dig_world", 7) : 0; // (the Nether's own price on a block put down or dug out there, as Mover has it: without it the weight for a bridge and tower there was 11.8 against the 28 the moves charge, and the greedy search ran out its budget on a 6-across 5-up climb in open air; stage 2132)
        double cost = Math.max(0, to.getY() - from.getY()) * (com.claudemod.entity.life.Weights.w("path.put_tower", 14) + putWorld);
        int n = Math.max(Math.abs(to.getX() - from.getX()), Math.abs(to.getZ() - from.getZ())); double tower = cost; BlockPos last = from;
        for (int i = 1; i <= n; i++) {
            BlockPos c = new BlockPos(from.getX() + Math.round((to.getX() - from.getX()) * (float) i / n), from.getY() + Math.round((to.getY() - from.getY()) * (float) i / n), from.getZ() + Math.round((to.getZ() - from.getZ()) * (float) i / n));
            if (!level.hasChunkAt(c)) break; last = c; // (only the land that is loaded: a far line read through getBlockState loads and generates chunks on the server thread; Route.expand's line to a spot ~200 off froze the test server, 02:19 11-11)
            for (BlockPos q : new BlockPos[] {c, c.above()}) { var qs = level.getBlockState(q); if (!qs.getCollisionShape(level, q).isEmpty()) cost += (com.claudemod.entity.life.Weights.w("path.dig_overhead_s", 0.05) + Math.max(0, qs.getDestroySpeed(level, q)) * 0.25) * digPerS() + digWorld; } // (a dig as the moves price it: the swing plus its seconds, hardness x 1.5 / an iron pick's 6; half the swing alone made a tunnel 3 a dig against 10 really, and the greedy search spread over the cave round him, stage 982) // (as the dig moves price it: its break, ~0.25 s a unit of hardness with a fair pick, and 0.05 s on to the next)
            if (level.getBlockState(c.below()).getCollisionShape(level, c.below()).isEmpty()) { cost += com.claudemod.entity.life.Weights.w("path.put_bridge", 12) + putWorld;
                for (int k = 1; k <= 12; k++) { var st = level.getBlockState(c.below(k)); if (st.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) { cost += 16; break; } if (!st.getCollisionShape(level, c.below(k)).isEmpty()) break; } }
            else cost += 1;
        }
        double hl = Math.max(1, h(from, last)); // (the loaded part of the line stands for all of it)
        return Math.max(2.5, Math.min(com.claudemod.entity.life.Weights.w("path.greedy_w_max", 30), tower / hh + (cost - tower) / hl));
    }
    private static double h(BlockPos a, BlockPos b) {
        double dx = Math.abs(a.getX() - b.getX()), dy = Math.abs(a.getY() - b.getY()), dz = Math.abs(a.getZ() - b.getZ());
        return Math.max(dx, dz) + Math.min(dx, dz) * 0.2 + dy * 1.2; // (0.6 was admissible but blew the search budget before the dig way: stage 61 failed, NO_PATH; backlog)
    }

    private static Plan unwind(Node n) {
        List<Act> acts = new ArrayList<>();
        for (Node k = n; k != null; k = k.from) { List<Act> rev = new ArrayList<>(k.acts); java.util.Collections.reverse(rev); acts.addAll(rev); }
        java.util.Collections.reverse(acts);
        int d = 0, p = 0, w = 0;
        for (Act a : acts) { if (a instanceof Act.Dig) d++; else if (a instanceof Act.Put) p++; else if (a instanceof Act.Walk) w++; }
        return new Plan(acts, d, p, w);
    }

    /** The plan as his tasks: walks run together into a GoTo every six cells and up to each dig, placement or door (the vanilla path handles open ground, a waypoint keeps it on the planned way). */
    private static final Map<BlockPos, long[]> PUT_BACK = new HashMap<>(); // cell -> {times, first game tick}
    /** The same build block dug for a way and put back a 3rd time within 60 s is a loop (Loops via D2D review 174307-60, live 17:37-17:42 11-11, 5 min on -137,18,-445): the blocks round it and him, y-3..+2, so it can be rebuilt as a stage. */
    private static void putBackRepeat(ServerLevel level, BlockPos from, List<Object[]> restore) {
        if (level == null) return; long now = level.getGameTime();
        for (Object[] o : restore) { BlockPos pos = ((BlockPos) o[0]).immutable(); long[] c = PUT_BACK.get(pos);
            if (c == null || now - c[1] > 1200) { PUT_BACK.put(pos, new long[] {1, now}); continue; }
            if (++c[0] != 3) continue;
            StringBuilder mp = new StringBuilder(); for (int dy = -3; dy <= 2; dy++) { mp.append(" y").append(pos.getY() + dy).append(':'); for (int dz = -2; dz <= 2; dz++) { for (int dx = -2; dx <= 2; dx++) { BlockPos q = pos.offset(dx, dy, dz); var st = level.getBlockState(q);
                mp.append(q.equals(pos) ? 'P' : from != null && (q.equals(from) || q.equals(from.above())) ? '@' : !level.getFluidState(q).isEmpty() ? '~' : st.getCollisionShape(level, q).isEmpty() ? '.' : '#'); } if (dz < 2) mp.append('|'); } }
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} dug for a way and put back 3 times in {} s (way from {}): round it (x {}..{}, z {}..{}, P the cell, @ him):{} (ActionPath.putBackRepeat)", pos.toShortString(), (now - c[1]) / 20, from == null ? "?" : from.toShortString(), pos.getX() - 2, pos.getX() + 2, pos.getZ() - 2, pos.getZ() + 2, mp); }
        if (PUT_BACK.size() > 256) PUT_BACK.entrySet().removeIf(e -> now - e.getValue()[1] > 1200);
    }

    public static List<Task> tasks(Plan plan, BlockPos from, Item scaffold, BlockPos dest, double within) { return tasks(plan, from, scaffold, dest, within, null); }
    /** A cell of the land's ground (soil or rock) with the open sky over it, the land's face: dug for a way, it goes back with the ground's own block once he's past (null: not the face's soil). Out of a pit by a step cut into the grass bank it stayed open at the surface (stage 2681's first build; stage 2684). */
    public static BlockState faceFill(ServerLevel level, BlockPos p) { if (level == null || !level.canSeeSky(p.above())) return null; BlockState s = level.getBlockState(p); return s.is(net.minecraft.tags.BlockTags.DIRT) ? net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState() : s.is(net.minecraft.tags.BlockTags.SAND) || s.is(net.minecraft.world.level.block.Blocks.GRAVEL) ? s.getBlock().defaultBlockState() : s.is(net.minecraft.world.level.block.Blocks.STONE) ? net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState() : s.is(net.minecraft.world.level.block.Blocks.DEEPSLATE) ? net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE.defaultBlockState() : s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) ? s.getBlock().defaultBlockState() : null; } // (the rock's face too, its own drop back: a bare-rock top is the land's face as much as the grass is)

    /**
     * With {@code level}: the user's rule for blocks put down out in the world (sky over the cell, not his mine): dirt or grass
     * may stay (a step up a steep hill), anything else goes on the take-down list so it is broken back up once he is past.
     */
    /** Lava cells beside a planned walk, as the plan saw them (D2D 23:10 11-07): what a burn on the way is checked against. Static: fields added live start null. */
    private static java.util.Map<BlockPos, String> plannedBeside;
    public static String plannedBeside(BlockPos q) { return plannedBeside == null ? null : plannedBeside.get(q); }
    /** The walks of a plan with lava beside them (8 round, at his feet or floor level): each lava cell's state, the walk's floor and its top, on record and in one line. */
    static void noteLavaBeside(List<Act> acts, ServerLevel level) {
        if (plannedBeside == null) plannedBeside = new java.util.LinkedHashMap<>(256, 0.75f, false) { @Override protected boolean removeEldestEntry(java.util.Map.Entry<BlockPos, String> e) { return size() > 512; } };
        StringBuilder sb = new StringBuilder(); long now = level.getGameTime();
        for (Act a : acts) { if (!(a instanceof Act.Walk w)) continue; BlockPos f = w.feet(), fl = f.below(); var st = level.getBlockState(fl); var sh = st.getCollisionShape(level, fl);
            String floor = st.getBlock().getName().getString() + " top " + (sh.isEmpty() ? "none" : String.format("%.3f", fl.getY() + sh.max(Direction.Axis.Y))); StringBuilder lb = new StringBuilder();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 0; dy++) { if (dx == 0 && dz == 0) continue; BlockPos q = f.offset(dx, dy, dz); var lf = level.getFluidState(q); if (!lf.is(net.minecraft.tags.FluidTags.LAVA)) continue;
                String s0 = (lf.isSource() ? "source" : "flow " + lf.getAmount()) + " surface " + String.format("%.3f", q.getY() + lf.getHeight(level, q)); lb.append(' ').append(q.toShortString()).append(' ').append(s0);
                plannedBeside.put(q.immutable(), s0 + " beside the walk to " + f.toShortString() + " on " + floor + " (tick " + now + ")"); }
            if (lb.length() > 0) sb.append("; ").append(f.toShortString()).append(" on ").append(floor).append(", lava:").append(lb); }
        if (sb.length() > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] walks beside lava, as planned{} (ActionPath.tasks)", sb);
    }
    public static List<Task> tasks(Plan plan, BlockPos from, Item scaffold, BlockPos dest, double within, ServerLevel level) {
        if (level != null) noteLavaBeside(plan.acts(), level);
        boolean dirt = scaffold == net.minecraft.world.item.Items.DIRT || scaffold == net.minecraft.world.item.Items.GRASS_BLOCK || scaffold == net.minecraft.world.item.Items.COARSE_DIRT || scaffold == net.minecraft.world.item.Items.ROOTED_DIRT;
        List<Task> out = new ArrayList<>(); List<BlockPos> takeBack = new ArrayList<>(); boolean tookBack = false; List<Object[]> restore = new ArrayList<>(); // restore: structure blocks dug (pos, state), put back once he's past
        BlockPos lastWalk = null, cur = from; int run = 0;
        java.util.Map<Integer, int[]> crossings = level == null ? java.util.Map.of() : crossings(plan.acts(), from, level); // act index of a crossing's first put -> {last act index}
        List<Act> acts0 = plan.acts();
        for (int ai = 0; ai < acts0.size(); ai++) { Act a = acts0.get(ai);
            int[] cx = crossings.get(ai);
            if (cx != null && dest != null) { // a straight run over lava: a piece of highway, to its spec (the user: "the same blueprint as the highway"; BridgeBlueprint), kept and on record
                if (lastWalk != null) { out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; run = 0; }
                BlockPos endWalk = ((Act.Walk) acts0.get(cx[0])).feet();
                if (crossingTasks(out, acts0, ai, cx[0], cur, scaffold, level, cx[1])) { cur = endWalk; ai = cx[0]; continue; }
            }
            if (a instanceof Act.Walk w) {
                BlockPos prevCell = cur;
                lastWalk = w.feet(); cur = w.feet();
                if (!restore.isEmpty()) { final BlockPos at0 = cur; if (restore.stream().allMatch(o -> { BlockPos q = (BlockPos) o[0]; int hz = Math.abs(q.getX() - at0.getX()) + Math.abs(q.getZ() - at0.getZ()), up = q.getY() - at0.getY(); return !q.equals(at0) && !q.equals(at0.above()) && (hz >= 2 || hz <= 1 && up >= 2 && up <= 3); })) { /* (or dropped past it: the cut 2-3 over his feet, in reach; from the way's end 4 down it was 4.7 off, a walk back up out of the water he can't climb, live 22:42-23:37 11-10 at -136,15,-405, D2D hourly 1, stage 1444) */ // past the structure blocks he had to dig: each goes back as it was
                    out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; run = 0;
                    for (Object[] o : restore) { BlockState st0 = (BlockState) o[1]; out.add(new Task.Place((BlockPos) o[0], st0.getBlock().asItem(), null, st0)); }
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} block(s) dug for the way ({}): put back from {} once past (ActionPath.tasks)", restore.size(), restore.stream().map(o -> ((BlockPos) o[0]).toShortString()).toList(), at0.toShortString());
                    putBackRepeat(level, from, restore); restore.clear(); continue; } }
                final BlockPos at = cur; List<BlockPos> off = new ArrayList<>();
                if (!takeBack.isEmpty() && takeBack.stream().noneMatch(q -> at.equals(q) || at.equals(q.above())) && takeBack.stream().anyMatch(q -> at.distSqr(q) <= 3 * 3)) { net.minecraft.world.phys.Vec3 eye = net.minecraft.world.phys.Vec3.atBottomCenterOf(at).add(0, 1.62, 0); for (BlockPos q : takeBack) if (eye.distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(q)) <= com.claudemod.entity.goals.WorkGoal.BREAK_REACH) off.add(q); } // (his hands' own reach: at 4.0 the lower block of every 2-block tower, 4.17-4.24 off, stayed behind, live 02:10 12-12, stage 2113) // (in reach from the ledge only: the rest of a tall tower stays the take-down chore's; going back down for it undid the climb)
                if (!off.isEmpty()) { // stepped off the tower that got him up, still right by it (on the ledge): back out now, top first, while it's in view below him
                    out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; run = 0; // (if that ends with him still on the tower's edge, the Break refuses to cut it from under him: it stays on the take-down list)
                    off.sort((q1, q2) -> q2.getY() - q1.getY()); // top first, so the rest stay in reach
                    for (BlockPos q : off) out.add(new Task.Break(q)); // (left on the take-down list till it's really gone: a Break refused under his feet stays the chore's)
                    takeBack.removeAll(off); tookBack = true;
                    continue;
                }
                if (prevCell != null && w.feet().getY() != prevCell.getY()) { // a step up or down: both its cells are his waypoints, so the vanilla path only ever fills in level ground between them (live 04:28: a 6-cell waypoint walked by vanilla nav took a node 2 up by the fortress, over and over, 8 min)
                    if (run >= 1) out.add(new Task.GoTo(prevCell, 0.9));
                    out.add(new Task.GoTo(w.feet(), 0.9)); lastWalk = null; run = 0;
                    continue;
                }
                if (++run >= 6) { out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; run = 0; }
                continue;
            }
            if (lastWalk != null) { out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; run = 0; }
            if (a instanceof Act.Leap l) { out.add(new Task.Leap(l.from(), l.land(), l.kind(), l.down(), l.hp())); cur = l.land(); continue; }
            if (a instanceof Act.Dig d) { out.add(new Task.Break(d.pos())); boolean shellCut = level != null && SHELL_CUT.containsKey(d.pos()) && level.getGameTime() - SHELL_CUT.get(d.pos()) <= 20 * 60; // (his own mine's shell before a structure box round it: live 00:51 11-12 his patches at -130,16,-476 read as a structure's, put back "once past" with no notch choice; stage 1542)
                boolean pocket = false; if (shellCut) for (int aj = ai + 1; aj < acts0.size() && !pocket; aj++) if (acts0.get(aj) instanceof Act.Dig d2 && !SHELL_CUT.containsKey(d2.pos()) && !structureBlock(level, d2.pos())) pocket = true; // (fresh rock dug past the cut: a pocket of his own digging, its only way out back through the cut)
                Long th = THEIRS.get(d.pos()); boolean theirs = th != null && level != null && level.getGameTime() - th < 20 * 60; // (priced as a player's own block by this plan's costs)
                Long rp = REPLUG.remove(d.pos()); if (rp != null && level != null && level.getGameTime() - rp < 20 * 60) { restore.add(new Object[] {d.pos().immutable(), level.getBlockState(d.pos())}); WET_DUG.put(d.pos().immutable(), level.getGameTime()); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] his plug at {} dug for the way: put back once he's past, the water behind it held again (ActionPath.tasks)", d.pos().toShortString()); }
                else if (level != null && (structureBlock(level, d.pos()) || theirs) && !shellCut) { boolean open = lately(NO_ROOM, level, d.pos()); if (!open) restore.add(new Object[] {d.pos().immutable(), level.getBlockState(d.pos())}); prune(level.getGameTime()); STRUCT_OK.put(d.pos().immutable(), level.getGameTime()); if (theirs) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} is theirs{}: dug, {} (ActionPath.tasks)", level.getBlockState(d.pos()).getBlock().getName().getString(), d.pos().toShortString(), lately(UNSURE, level, d.pos()) ? ", and no other way found in the time he had" : " and the only way", open ? "left open: no room on him for the piece" : "put back behind him"); if (!forAir && !open) out.add(new Task.Wait(12, false)); /* (its drop in hand before he goes on: a fresh one can't be picked up for half a second, he walked past it and their wall stayed half open, stage 2883) */ }
                else if (shellCut) { var st = level.getBlockState(d.pos()); boolean deep = st.is(net.minecraft.world.level.block.Blocks.DEEPSLATE) || st.is(net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE) || st.is(net.minecraft.world.level.block.Blocks.TUFF) || d.pos().getY() < 0; // (his wall put back with his patch block: what the cut drops)
                    var by = SHELL_CUT_BY.get(d.pos()); if (by != null && com.claudemod.director.ClaudeLife.aheadOfFace(by, d.pos())) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] his face's wall at {} cut for the way: left open, his tunnel goes through there next (ActionPath.tasks)", d.pos().toShortString()); /* (put back, its stand spot was the face cell, the walk there cut it again: 30 re-plans at his face, stage 1447) */ else if (by == null || !com.claudemod.director.ClaudeLife.holdNotch(by, level, d.pos(), dest, pocket)) // (a way out of his mine to work out there: the cut may stay as his way back, sealed when that work's done)
                    restore.add(new Object[] {d.pos().immutable(), (deep ? net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE : net.minecraft.world.level.block.Blocks.COBBLESTONE).defaultBlockState()}); }
                else if (level != null) { BlockState ff = faceFill(level, d.pos()); if (ff != null) { restore.add(new Object[] {d.pos().immutable(), ff}); if (!forAir) out.add(new Task.Wait(12, false)); } } } /* (a drowning's way: put back like any way cut once he's through, no wait for the soil mid-escape) */ // (the land's face dug for the way: its own ground back once he's past; the soil it gave him in hand first, its pickup delay out before he walks through it: it lay in the cell as he passed and the fill had none, stage 2684)
            else if (a instanceof Act.Door d) out.add(new Task.UseDoor(d.pos(), true));
            else if (a instanceof Act.Put p) {
                boolean outside = level == null || level.canSeeSky(p.pos().above());
                if (p.pos().equals(cur)) out.add(new Task.Pillar(1)); // the block goes under his own feet: that's a tower step (jump and place)
                else {
                    out.add(new Task.Place(p.pos(), scaffold));
                    if (level != null && lavaUnder(level, p.pos())) { // over lava, 2 wide (the Nether bridge rule, as bridgeToward does it): a knock sideways lands on the bridge, not in the lava; the coarse Nether plan prices it so (stage 535's legs were 1 wide)
                        Direction d = Direction.getNearest(p.pos().getX() - cur.getX(), 0, p.pos().getZ() - cur.getZ());
                        for (Direction sd : new Direction[] {d.getClockWise(), d.getCounterClockWise()}) { BlockPos side = p.pos().relative(sd);
                            if (!level.getBlockState(side).getCollisionShape(level, side).isEmpty()) break; // (a side already there)
                            if (!level.getBlockState(side).canBeReplaced() || !level.getBlockState(side.above()).getCollisionShape(level, side.above()).isEmpty()) continue;
                            out.add(new Task.Place(side.immutable(), scaffold)); break; }
                    }
                }
                if (outside && !dirt) { com.claudemod.director.ClaudeLife.bridgeBlocks().add(p.pos().immutable()); if ((p.pos().equals(cur) || p.pos().getY() >= cur.getY()) && !plan.stays().contains(p.pos())) takeBack.add(p.pos().immutable()); } // (a tower step to climb by comes back the moment he's off it; a bridge waits till he's across: the daylight chore's) // out in the world only dirt may stay (a step up a hill): anything else is broken back up once he is past; in his mine a put is a patch
            }
        }
        final BlockPos endAt = cur; // where the way leaves him (lastWalk is flushed by a step up or down: a cut he stepped down into put back on his head, live 12:58-13:35 11-13, stage 1752)
        if (lastWalk != null) { out.add(new Task.GoTo(lastWalk, 0.9)); lastWalk = null; }
        if (endAt != null && dest != null && restore.stream().anyMatch(o -> o[0].equals(endAt) || o[0].equals(endAt.above()))) out.add(new Task.GoTo(dest, within)); // the way ends in a cell he cut (within reach of the goal): on to the goal first, else the block went back into the cell he stood in and the walk planned the cut again (stage 935, a loop)
        if (dest != null) { final BlockPos at9 = dest; List<BlockPos> stay = new ArrayList<>(); restore.removeIf(o -> { BlockPos q = (BlockPos) o[0]; boolean in = q.equals(at9) || q.equals(at9.above()); if (in) stay.add(q); return in; }); // a cut he ends the way standing in can't go back on him: the put-back sent him out to make room and the walk back cut it again (live 16:43-17:17 11-15, 392 rounds at -126,17,-713; stage 1347)
            if (!stay.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} cut for the way left open: he ends the way standing in it (ActionPath.tasks)", stay.stream().map(BlockPos::toShortString).toList()); }
        if (!restore.isEmpty()) { for (Object[] o : restore) { BlockState st0 = (BlockState) o[1]; out.add(new Task.Place((BlockPos) o[0], st0.getBlock().asItem(), null, st0)); } putBackRepeat(level, from, restore); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} block(s) dug for the way ({}): put back at the way's end (ActionPath.tasks)", restore.size(), restore.stream().map(o -> ((BlockPos) o[0]).toShortString()).toList()); }
        // (no pickup after: the block drops back down where he climbed from, and going back down for one cobble undid the climb, a loop; what's left on the list, a block still under him at the end, is the daylight chore's, as before)
        out.add(new Task.GoTo(dest, within));
        return out;
    }

    /** The crossings in a plan: runs of 3+ flat puts over lava in one straight line (a Put under the next Walk, each a step on the same way). Act index of the first Put -> {index of the run's last Walk, rows}. */
    static java.util.Map<Integer, int[]> crossings(List<Act> acts, BlockPos from, ServerLevel level) {
        java.util.Map<Integer, int[]> out = new HashMap<>(); BlockPos cur = from;
        for (int i = 0; i < acts.size(); i++) {
            Act a = acts.get(i);
            if (a instanceof Act.Walk w) { cur = w.feet(); continue; }
            if (!(a instanceof Act.Put p0) || i + 1 >= acts.size() || !(acts.get(i + 1) instanceof Act.Walk w0) || !p0.pos().equals(w0.feet().below()) || !lavaUnder(level, p0.pos()) || w0.feet().getY() != cur.getY()) continue;
            Direction d = Direction.getNearest(w0.feet().getX() - cur.getX(), 0, w0.feet().getZ() - cur.getZ()); if (cur.relative(d).equals(w0.feet()) == false) continue;
            int j = i, rows = 0; BlockPos at = cur;
            while (j + 1 < acts.size() && acts.get(j) instanceof Act.Put pj && acts.get(j + 1) instanceof Act.Walk wj && pj.pos().equals(wj.feet().below()) && wj.feet().equals(at.relative(d))) { rows++; at = wj.feet(); j += 2; }
            if (rows >= 3) { out.put(i, new int[] {j - 1, rows}); i = j - 1; cur = at; }
        }
        return out;
    }
    /** The highway's width here: the frame of his nearest Nether portal (its outer width; 4 a default frame, 5 their 5x5s), else 4. */
    static int highwayWidth(ServerLevel level, BlockPos near) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (var pm : level.getPoiManager().findAll(h -> h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.NETHER_PORTAL), q -> true, near, 128, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).toList()) { double d = pm.distSqr(near); if (d < bd) { bd = d; best = pm; } }
        int w = best == null ? -1 : com.claudemod.entity.life.BridgeBlueprint.frameWidth(level, best);
        return w >= 3 && w <= 7 ? w : 4;
    }
    /** Blocks he can put down to move on (a step, a tower, a bridge): plain stone or dirt (WorkGoal.scaffoldBlock's picks) and the wood past what he keeps back. The one count the planner and Decide.walkRefused use (audit 9). */
    public static int moveBlocks(com.claudemod.entity.ClaudeEntity g) { return g.inventory.count(ActionPath::moveBlock) + spareWood(g); } // (scaffoldBlock's tiers, the same list: stage 1283)
    /** Rock or dirt he puts down and leaves or takes back without a thought: the blocks a player builds with for a while, ahead of any wood (WorkGoal.putPrice). */
    public static boolean moveBlock(net.minecraft.world.item.ItemStack s) { return s.is(net.minecraft.world.item.Items.DIRT) || s.is(net.minecraft.world.item.Items.GRASS_BLOCK) || s.is(net.minecraft.world.item.Items.COBBLESTONE)
                    || s.is(net.minecraft.world.item.Items.COBBLED_DEEPSLATE) || s.is(net.minecraft.world.item.Items.ANDESITE) || s.is(net.minecraft.world.item.Items.DIORITE) || s.is(net.minecraft.world.item.Items.GRANITE)
                    || s.is(net.minecraft.world.item.Items.TUFF) || s.is(net.minecraft.world.item.Items.DEEPSLATE) || s.is(net.minecraft.world.item.Items.STONE) || s.is(net.minecraft.world.item.Items.CALCITE)
                    || s.is(net.minecraft.world.item.Items.NETHERRACK) || s.is(net.minecraft.world.item.Items.BLACKSTONE)
                    || s.is(net.minecraft.world.item.Items.SOUL_SAND) || s.is(net.minecraft.world.item.Items.SOUL_SOIL) || s.is(net.minecraft.world.item.Items.BASALT) || s.is(net.minecraft.world.item.Items.SMOOTH_BASALT) || s.is(net.minecraft.world.item.Items.NETHER_WART_BLOCK) || s.is(net.minecraft.world.item.Items.WARPED_WART_BLOCK) || s.is(net.minecraft.world.item.Items.END_STONE) || plainBlock(s); }
    /**
     * Any other full, solid block he carries (snow blocks, hay bales, a mod's bricks): what a boxed-in player towers on too, priced by
     * what it's worth to him (plainPrice; rock and dirt go first, WorkGoal.scaffoldBlock). rr-audit 02:39-02:40 12-20: boxed in 50 s with
     * 10 snow blocks and 10 hay bales on him, "0 blocks to put". Never one that falls, holds something (a block entity: chests, furnaces,
     * beds), works when clicked (a table, a note block: Hands.clickCode), is ore or a store of it, wood (logs never, planks by their own
     * price), TNT, ice, obsidian (his frame's) or a bookshelf.
     */
    public static boolean plainBlock(net.minecraft.world.item.ItemStack s) {
        if (!(s.getItem() instanceof net.minecraft.world.item.BlockItem bi)) return false;
        var b = bi.getBlock(); var st = b.defaultBlockState(); var e = net.minecraft.world.level.EmptyBlockGetter.INSTANCE;
        if (b instanceof net.minecraft.world.level.block.FallingBlock || b instanceof net.minecraft.world.level.block.EntityBlock || b instanceof net.minecraft.world.level.block.TntBlock || b instanceof net.minecraft.world.level.block.IceBlock
                || st.is(net.minecraft.tags.BlockTags.ICE) || b.defaultDestroyTime() >= 25 || b.defaultDestroyTime() < 0 || st.is(net.minecraft.tags.BlockTags.ENCHANTMENT_POWER_PROVIDER) || com.claudemod.director.Hands.clickCode(b.getClass())) return false; // (read off the block, any mod's alike: ice by its tag (it melts or slides), obsidian-hard (25+ to dig back: obsidian, crying obsidian) or unbreakable, what powers an enchanting table (a bookshelf) - the same set vanilla's names gave, the user 12-20: "universal standardization, not through a specific mod")
        if (s.is(net.neoforged.neoforge.common.Tags.Items.ORES) || s.is(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS) || s.is(net.minecraft.tags.ItemTags.LOGS) || s.is(net.minecraft.tags.ItemTags.PLANKS)) return false;
        return st.isCollisionShapeFullBlock(e, BlockPos.ZERO) && st.isSolidRender(e, BlockPos.ZERO);
    }
    /** A plain block put down, in seconds of what it's worth to him: food packed in a block (hay's 9 wheat, a melon, dried kelp) and wool (a bed's) dear, the rest a little over rock (WorkGoal.putPrice). */
    private static final java.util.Map<net.minecraft.world.level.block.Block, Boolean> FOOD_BLOCK = new java.util.HashMap<>();
    /** A block whose plain drop is food (its own loot table, Knowledge.dropOf): what it is worth back as, read off the game. */
    static boolean foodBlock(net.minecraft.world.item.ItemStack s) {
        var srv = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); if (srv == null || !(s.getItem() instanceof net.minecraft.world.item.BlockItem bi)) return false;
        return FOOD_BLOCK.computeIfAbsent(bi.getBlock(), b -> { var d = com.claudemod.director.Knowledge.dropOf(srv.overworld(), b); return d != null && new net.minecraft.world.item.ItemStack(d).has(net.minecraft.core.component.DataComponents.FOOD); });
    }
    public static double plainPrice(net.minecraft.world.item.ItemStack s) {
        if (foodBlock(s)) return com.claudemod.entity.life.Weights.w("scaffold.food_block_s", 45); // (a block that is food or breaks into it: a melon, any mod's; hay and kelp blocks are storage blocks, never plain)
        if (s.is(net.minecraft.tags.ItemTags.WOOL)) return com.claudemod.entity.life.Weights.w("scaffold.wool_s", 40);
        return com.claudemod.entity.life.Weights.w("scaffold.plain_s", 4);
    }
    /** Lava within a block of this cell (beside, under, over): lava sets wood there alight, so it burns away under him (death 77 11-10). */
    public static boolean byLava(net.minecraft.world.level.BlockGetter lv, BlockPos p) { for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) if (lv.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) return true; return false; }
    /** Planks and logs past what he keeps back for tools and a table: what WorkGoal.scaffoldBlock towers on when nothing else is left. */
    /** Wood as a block to put down: never in the Nether while he has a pick for its netherrack (fire there burns it from under him: lava, ghast fireballs, fire on netherrack; live 14:07 12-11 death 5, his 37-high log pillar burned away under him; stage 1748); with no pick it stays the last resort (death 109, stage 1004). */
    public static boolean woodScaffold(com.claudemod.entity.ClaudeEntity g) { return !g.level().dimensionType().ultraWarm() || g.inventory.count(s -> s.getItem() instanceof net.minecraft.world.item.PickaxeItem) == 0; }
    /** Wood he may put down where he is: any (woodScaffold), else, in the Nether with a pick, only the kinds no fire takes: crimson and warped stems, hyphae and planks. Live 02:23 12-12 World 19: out of floor blocks on a 4-cell strip 22 over lava with 8 crimson stems on him, "0 blocks to put", no way off it (stage 2111). */
    public static boolean woodOk(com.claudemod.entity.ClaudeEntity g, net.minecraft.world.item.ItemStack s) { return woodScaffold(g) || s.is(net.minecraft.tags.ItemTags.NON_FLAMMABLE_WOOD); }
    public static int spareWood(com.claudemod.entity.ClaudeEntity g) { // (the keeps are of all his wood: what he may put down past them)
        return Math.min(g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.PLANKS) && woodOk(g, s)), Math.max(0, g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)) - (int) com.claudemod.entity.life.Weights.w("scaffold.keep_planks", 8)))
             + Math.min(g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.LOGS) && woodOk(g, s)), Math.max(0, g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.LOGS)) - (int) com.claudemod.entity.life.Weights.w("scaffold.keep_logs", 4)));
    }
    /** The rows of a crossing as his tasks: each row's floor (the highway's width, his way on it), its two rails at floor + 1 outside it, then onto the row; on a segment he built before, lined up with it. False when he's short of blocks for it (the 2-wide line is laid instead). */
    static boolean crossingTasks(List<Task> out, List<Act> acts, int i0, int i1, BlockPos from, Item scaffold, ServerLevel level, int rows) {
        com.claudemod.entity.ClaudeEntity g = null; for (var p : level.players()) if (p instanceof com.claudemod.entity.ClaudeEntity c0 && c0.level() == level) g = c0; // (one bot per server; by distance to the crossing's start, any crossing past 3 blocks out got the plain 2-wide run)
        if (g == null) return false;
        BlockPos first = ((Act.Put) acts.get(i0)).pos(), last = ((Act.Put) acts.get(i1 - 1)).pos();
        Direction d = Direction.getNearest(last.getX() - first.getX(), 0, last.getZ() - first.getZ()); Direction right = d.getClockWise();
        int width = highwayWidth(level, from), lo = -(width / 2), hi = width - 1 - width / 2;
        String dim = com.claudemod.entity.life.PortalMap.dim(level);
        var seg = com.claudemod.entity.life.PortalMap.segmentFor(g, dim, first, d.getAxis());
        int shift = 0; // (onto the line of the segment he built before: the same floor, never a parallel one)
        if (seg != null && seg.width == width) { int across = d.getAxis() == Direction.Axis.X ? first.getZ() : first.getX(); int sgn = (right.getAxis() == Direction.Axis.X ? right.getStepX() : right.getStepZ()); shift = (seg.line() - across) * sgn; if (shift < lo || shift > hi) shift = 0; }
        int blocks = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.is(scaffold)) blocks += it.getCount(); }
        int need = rows * (width + 2) + 2;
        int keep = (int) com.claudemod.entity.life.Weights.w("crossing.block_reserve", 32); // (his last stone kept for the way on: death 77, live 13:57-14:01 11-10, 86 blocks gone in 2 min on 20-block crossings, then a bridge of oak logs over lava that burned under him; stage 1462)
        if (blocks < need + keep) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] a lava crossing of {} rows at {}: the highway's {} wide with rails needs {} blocks and {} kept for the way on, {} {} on him: 2 wide this time (ActionPath.crossingTasks)", rows, first.toShortString(), width, need, keep, blocks, com.claudemod.entity.life.Crafting.name(scaffold)); return false; }
        if (unstable(level, from.below())) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] a lava crossing of {} rows at {}: his stand at {} is on a floor that falls when its neighbour updates: no wide piece put down beside it (ActionPath.crossingTasks)", rows, first.toShortString(), from.toShortString()); return false; } // (the piece's first row went in beside his gravel over lava and dropped him in, rehearsal s1-944e0434 05:10:43, stage 2830)
        if (!pieceOnClock(g, level, last, rows, width, need)) return false;
        int[] order = new int[width]; { int k = 0; order[k++] = 0; for (int o = 1; k < width; o++) { if (o <= hi && k < width) order[k++] = o; if (-o >= lo && k < width) order[k++] = -o; } } // (from his way outward: each block against the one before)
        String by = "ActionPath.crossing";
        for (int i = i0; i <= i1; i += 2) {
            BlockPos c = ((Act.Put) acts.get(i)).pos().relative(right, shift);
            for (int o : order) { BlockPos q = c.relative(right, o); com.claudemod.entity.life.TempLedger.planBuild(g, q, by); out.add(new Task.Place(q.immutable(), scaffold)); }
            for (int o : new int[] {lo - 1, hi + 1}) { BlockPos q = c.relative(right, o).above();
                if (i == i0 && level.getBlockState(q.below()).canBeReplaced()) { com.claudemod.entity.life.TempLedger.planBuild(g, q.below(), by); out.add(new Task.Place(q.below().immutable(), scaffold)); } // (the first row's rail has nothing to go against: a block beside the floor under it, then the rail on that; each rail after goes against the one before)
                com.claudemod.entity.life.TempLedger.planBuild(g, q, by); out.add(new Task.Place(q.immutable(), scaffold)); }
            out.add(new Task.GoTo(((Act.Walk) acts.get(i + 1)).feet(), 0.6));
        }
        BlockPos a = first.relative(right, shift), b = last.relative(right, shift);
        com.claudemod.entity.life.PortalMap.addSegment(g, dim, a, b, d.getAxis(), width);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] a lava crossing of {} rows {} from {}: a piece of highway, {} wide with rails{} ({} blocks), kept (ActionPath.crossingTasks)", rows, d.getName(), first.toShortString(), width, seg != null ? ", on the line of the segment " + seg.describe() : "", need);
        return true;
    }

    /**
     * On his pile's clock the crossing's width is priced against it: the highway piece's blocks and the 2-wide line's, each in
     * seconds of the clock, plus the pile's worth by the chance he's there after its clock ends (his arrival anywhere from the
     * straight sprint to crossing.arrive_spread times it, past the crossing; TripPlan.price's model). The piece itself is laid
     * on a pass with no clock running. Day to Day 12-16, rehearsal s1-2370: a 13-row piece, 80 blocks, ~29 s of a 112 s clock,
     * there with 25 s left and three pieces gone at 19:09:44; stage 2560. True: the piece; no clock running: the piece, as before.
     */
    static boolean pieceOnClock(com.claudemod.entity.ClaudeEntity g, ServerLevel level, BlockPos last, int rows, int width, int need) {
        var pile = com.claudemod.entity.life.DeathLog.ticking(g, level); if (pile == null) return true;
        int left = Integer.MAX_VALUE; for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pile.at).inflate(8), i -> i.isAlive() && !g.isGift(i))) left = Math.min(left, com.claudemod.entity.life.Clocks.left(it));
        if (left == Integer.MAX_VALUE) return true; // (nothing of it lying there: no clock to price against)
        double putS = com.claudemod.entity.life.Weights.w("crossing.put_s", 0.4), worth = pile.runWorthS(g), lo = Math.sqrt(last.distSqr(pile.at)) / com.claudemod.entity.life.Decide.sprint(), hi = lo * com.claudemod.entity.life.Weights.w("crossing.arrive_spread", 2), lim = left / 20.0 - com.claudemod.entity.life.Weights.w("trip.pickup_s", 4); // (put_s: 80 blocks in ~29 s live, s1-2370 19:08:48-19:09:17)
        java.util.function.DoubleUnaryOperator late = s -> hi + s <= lim ? 0 : lo + s >= lim ? 1 : (hi + s - lim) / Math.max(1e-6, hi - lo);
        double lineS = rows * com.claudemod.entity.life.Weights.w("crossing.line_row_s", 1.0) /* (a 2-wide row is two puts and a step: 7 rows in 7.15 s, rehearsal s1-c976322f 00:43:26.8-33.9; was 2 x 0.4 a row, 13 rows priced 10 s) */, pieceS = need * putS, pLine = late.applyAsDouble(lineS), pPiece = late.applyAsDouble(pieceS);
        var pick = com.claudemod.entity.life.Decide.choose(g, "crossing.width", String.format("%d rows of lava, his pile at %s with %d s on its clock, worth ~%d s, ~%.0f-%.0f s on from the crossing", rows, pile.at.toShortString(), left / 20, (int) worth, lo, hi), true, java.util.List.of(
            com.claudemod.entity.life.Decide.Option.of("the 2-wide line", lineS + pLine * worth, String.format("%d blocks ~%.0f s, a %.0f%% chance its clock ends first", 2 * rows, lineS, 100 * pLine)),
            com.claudemod.entity.life.Decide.Option.of("a piece of highway, " + width + " wide with rails", pieceS + pPiece * worth, String.format("%d blocks ~%.0f s, a %.0f%% chance its clock ends first; laid on a pass with no clock running instead", need, pieceS, 100 * pPiece))));
        return pick != null && pick.name().startsWith("a piece");
    }

    /** Columns of the straight line from a to b (loaded land only) whose floor is lava or over lava within 6, nothing solid between: 3 or more is a crossing the walk's plain search can't plan in its budget (WorkGoal.walkTo asks the greedy one first). */
    public static int lavaColumns(ServerLevel level, BlockPos from, BlockPos to) {
        int n = Math.max(Math.abs(to.getX() - from.getX()), Math.abs(to.getZ() - from.getZ())), cnt = 0;
        for (int i = 1; i <= n; i++) { BlockPos c = new BlockPos(from.getX() + Math.round((to.getX() - from.getX()) * (float) i / n), from.getY() + Math.round((to.getY() - from.getY()) * (float) i / n), from.getZ() + Math.round((to.getZ() - from.getZ()) * (float) i / n));
            if (!level.hasChunkAt(c)) break; if (level.getBlockState(c.below()).getCollisionShape(level, c.below()).isEmpty() && lavaUnder(level, c.below())) cnt++; } // (an open floor: ground over lava is ground)
        return cnt;
    }
    /** Lava in the cell or within 6 under it, nothing solid between: a bridge block there is over lava. */
    static boolean lavaUnder(ServerLevel level, BlockPos p) {
        for (int k = 0; k <= 6; k++) { BlockPos q = p.below(k); if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) return true; if (k > 0 && !level.getBlockState(q).getCollisionShape(level, q).isEmpty()) return false; }
        return false;
    }

    private record Move(BlockPos feet, double cost, List<Act> acts) {}

    /** What each move costs here, with what he has and what he is allowed. */
    /** The bend a dig with no tool for the block makes (MAY_BEND only): the walker digs those by hand. */
    public static final String BY_HAND = "stone by hand (no tool for it, nothing drops)";
    /** A block with no tool for it on him that a player still punches through as an ordinary, slower dig: by hand (hardness x 5 over his best speed) no worse than magma's 2.5 s; netherrack is 2 s, stone 7.5 s stays the bend's. */
    public static boolean quickByHand(float hard, float speed) { return hard * 5 / speed <= 2.5f; }
    private static final BlockState AIR = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    private static final java.util.Map<java.util.UUID, Object[]> WALK_OFF = new java.util.HashMap<>();
    /**
     * The planner's answer for a walk off {@code feet} into the open column {@code ahead}: null when it would take it (no drop, a step
     * down of 3 or less that lands fine, a swim, a drop it prices), else "N down ...: why". The walker's lip guard asks it (Controls):
     * a drop the planner turns down for any reason (lava by the landing, mobs at it, a landing he can't see, his margin) the walker
     * never takes. Rehearsal s1-c12f 09:01:39: "Route gave no legs, the walker's alone", off his bridge into a drop the planner had
     * turned down; stage 2740. Asked again for the same lip within half a second: the last answer.
     */
    public static String walkOffWhy(ClaudeEntity g, ServerLevel level, BlockPos feet, BlockPos ahead) {
        long key = feet.asLong() * 31 + ahead.asLong(); Object[] m = WALK_OFF.get(g.getUUID());
        if (m != null && (long) m[0] == key && g.tickCount - (int) m[1] >= 0 && g.tickCount - (int) m[1] < 10) return (String) m[2];
        Costs c = new Costs(g, level, false, Mode.NO_DIG, java.util.Map.of(), g.tickCount);
        String why = null;
        if (!c.water(ahead) && !c.water(ahead.below()) && !c.climbable(ahead) && !c.climbable(ahead.below()) && !c.floor(ahead)) why = c.offWhy(feet, ahead);
        WALK_OFF.put(g.getUUID(), new Object[] {key, g.tickCount, why}); return why;
    }
    private static final class Costs {
        // the world as this plan reads it, each cell once (it doesn't change while he plans): block lookups were most of a plan's time (JFR on stage 637: chunk and palette reads under passable/door/water/solid), the 500 ms cap hit at 512-1024 nodes live (reviews 536, 689)
        private static final class Sec { final BlockState[] s = new BlockState[4096]; final int[] dug = new int[4096], f = new int[4096]; }
        private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Sec> secs = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(); private long lastSec = Long.MIN_VALUE; private Sec lastArr; // (a 16-cube a section, the last one at hand: a hash lookup a block read was most of a node's time, 2522's profile 12-16, as NetherRoute's knownSecs)
        private Sec sec(int x, int y, int z) { long sk = net.minecraft.core.SectionPos.asLong(x >> 4, y >> 4, z >> 4); if (sk == lastSec) return lastArr; Sec a = secs.get(sk); if (a == null) { a = new Sec(); secs.put(sk, a); } lastSec = sk; lastArr = a; return a; }
        /** The cells this way's earlier moves dug, stamped dugMark: air to every later move (live 17:46 11-13, it dug his pillar block to pass and then jumped off it; stage 1718); -1 none. */
        int dugMark = -1, dugNext;
        void markDug(BlockPos p) { int x = p.getX(), y = p.getY(), z = p.getZ(); sec(x, y, z).dug[(y & 15) << 8 | (z & 15) << 4 | (x & 15)] = dugMark; }
        BlockState bs(BlockPos p) {
            int x = p.getX(), y = p.getY(), z = p.getZ(); Sec a = sec(x, y, z); int i = (y & 15) << 8 | (z & 15) << 4 | (x & 15);
            if (a.dug[i] == dugMark) return AIR;
            BlockState s = a.s[i]; if (s == null) { s = level.getBlockState(p); a.s[i] = s; } return s;
        }
        // what a cell is to him, worked out once a cell (its shape, tags and fluid were read again on every move: ~30% of a node in tag lookups and shapes, 2522's profile)
        static final int F_DONE = 1, F_EMPTY = 2, F_LOW = 4, F_TALL = 8, F_SUNK = 16, F_CLIMB = 32, F_LAVA = 64, F_WATER = 128, F_DOOR = 256, F_OPEN = 512, F_HURT_IN = 1024, F_HURT_ON = 2048;
        int fl(BlockPos p) {
            int x = p.getX(), y = p.getY(), z = p.getZ(); Sec a = sec(x, y, z); int i = (y & 15) << 8 | (z & 15) << 4 | (x & 15);
            if (a.dug[i] == dugMark) return F_DONE | F_EMPTY | (water(p.above()) ? F_WATER : 0); // (dug by this way: air, or water where water stands over it: a hole dug down from a pond's floor fills as he digs, counted run 1 21:10-21:17 12-16, stage 2547. shortcut: water beside it not read, only over it)
            int f = a.f[i]; if (f != 0) return f;
            BlockState s = a.s[i]; if (s == null) { s = level.getBlockState(p); a.s[i] = s; }
            var sh = s.getCollisionShape(level, p); var fq = s.getFluidState(); f = F_DONE;
            if (sh.isEmpty()) f |= F_EMPTY; else { double top = sh.max(Direction.Axis.Y); if (top <= 0.1875) f |= F_LOW; if (top > 1.0) f |= F_TALL; if (top < 0.75) f |= F_SUNK; }
            if (s.is(BlockTags.CLIMBABLE)) f |= F_CLIMB;
            if (fq.is(net.minecraft.tags.FluidTags.LAVA)) f |= F_LAVA; if (fq.is(net.minecraft.tags.FluidTags.WATER)) f |= F_WATER;
            if (s.getBlock() instanceof DoorBlock && (!s.is(net.minecraft.world.level.block.Blocks.IRON_DOOR) || s.getValue(DoorBlock.OPEN)) || s.getBlock() instanceof FenceGateBlock) if (g == null || g.mayWork(p) || (s.getBlock() instanceof DoorBlock ? s.getValue(DoorBlock.OPEN) : s.getValue(FenceGateBlock.OPEN))) f |= F_DOOR; // (a shut door the game won't let him click, spawn protection: a wall, as a shut iron door) // (an iron door only while it's open: its button pressed; stage 559, the walk through it was planned as a wall)
            if (s.getBlock() instanceof DoorBlock ? s.getValue(DoorBlock.OPEN) : s.getBlock() instanceof FenceGateBlock && s.getValue(FenceGateBlock.OPEN)) f |= F_OPEN;
            if (s.getBlock() instanceof net.minecraft.world.level.block.PowderSnowBlock || com.claudemod.entity.life.ContactHarm.in(g, level, p, s) > 0) f |= F_HURT_IN; // (what hurts on contact, read off the block's class, the game's word and his record: ContactHarm; was vanilla's own blocks by name, a mod's sourceberry bush walked through six times, rr-audit 12-20 18:13)
            if (com.claudemod.entity.life.ContactHarm.on(g, level, p, s) > 0) f |= F_HURT_ON;
            a.f[i] = f; return f;
        }
        boolean lava(BlockPos p) { return (fl(p) & F_LAVA) != 0; }
        /** Lava within a block of this cell, as the plan reads the world (ActionPath.byLava, from the plan's memory). */
        boolean byLava(BlockPos p) { for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) if (lava(p.offset(dx, dy, dz))) return true; return false; }
        /** Each weight once a plan: Weights.w is a lock, a map write and the fight log's read a call, ~5% of a node (2522's profile). */
        private final Map<String, Double> wMemo = new HashMap<>();
        double w(String name, double def) { Double v = wMemo.get(name); if (v == null) { v = com.claudemod.entity.life.Weights.w(name, def); wMemo.put(name, v); } return v; }
        net.minecraft.world.level.material.FluidState fs(BlockPos p) { return bs(p).getFluidState(); }
        final int maxPuts; // the blocks he has to put down
        final int fireProof; // of those, the ones that don't burn (not wood): what goes down by lava
        final ClaudeEntity g; final ServerLevel level; final boolean canPlace; final Mode mode; final Map<BlockPos, Integer> failedAt; final int now;
        final net.minecraft.server.level.ServerPlayer owner;
        final boolean bp, house;
        final int[] yardBox; final int yardY; // his house's footprint and floor level: digs in his yard's ground are dear (the user 12-15: what he digs there he must fill back)
        final java.util.Set<BlockPos> doorStations; // his own empty stations in the way to his house's door: picked up as he goes (Day to Day 12-15)
        final java.util.Set<BlockPos> reserved = new java.util.HashSet<>(); // cells another job of his fills (a replant's stump, a patch): never a block of the walk's put down in one (05:26 a step went on the stump the sapling was for)
        List<net.minecraft.world.phys.Vec3> avoid = List.of();
        // the shooters and swordsmen he knows of, priced into every cell (D2D 11-09, the rods priority: walks through the fortress took 48 blaze
        // fireballs and 22 wither skeleton hits 11-07..09, enter_portal, recover_drops and go_to legs walking the open deck past them): a cell a
        // known blaze sees costs path.blaze_seen a blaze, a cell near a known wither skeleton path.wither_near a block closer than 7. A price,
        // never a refusal: a fortress corridor past one is still a way, the dearer one.
        List<net.minecraft.world.phys.Vec3> blazeEyes, withers; final Map<BlockPos, Double> threatMemo = new HashMap<>();
        double threatCost(BlockPos t) {
            if (blazeEyes == null) { blazeEyes = new ArrayList<>(); withers = new ArrayList<>();
                if (g != null && level.dimension() == net.minecraft.world.level.Level.NETHER) {
                    for (var b : com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.Blaze.class, g.getBoundingBox().inflate(64), e -> e.isAlive())) blazeEyes.add(b.getEyePosition());
                    for (var w0 : com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.WitherSkeleton.class, g.getBoundingBox().inflate(48), e -> e.isAlive())) withers.add(w0.position()); } }
            if (blazeEyes.isEmpty() && withers.isEmpty()) return 0;
            Double m = threatMemo.get(t); if (m != null) return m;
            double add = 0; net.minecraft.world.phys.Vec3 eye = new net.minecraft.world.phys.Vec3(t.getX() + 0.5, t.getY() + 1.62, t.getZ() + 0.5);
            int seen = 0; for (var e : blazeEyes) if (e.distanceToSqr(eye) <= 24 * 24 && level.clip(new net.minecraft.world.level.ClipContext(e, eye, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) seen++;
            add += Math.min(3, seen) * w("path.blaze_seen", 2.0);
            for (var w0 : withers) { double d = Math.sqrt(Math.pow(t.getX() + 0.5 - w0.x, 2) + Math.pow(t.getZ() + 0.5 - w0.z, 2)) + Math.abs(t.getY() - w0.y) * 0.5; if (d < 7) add += (7 - d) * w("path.wither_near", 1.5); }
            threatMemo.put(t.immutable(), add); return add;
        }
        int digAirRefused; // arrivals turned down: the dig there under water and the swim back longer than his air
        int airRefused, swimCap; // moves turned down as a longer swim under water than his air allows; that limit
        float hurtNow; // the HP the drops on the way to the node being expanded took (no regen counted)
        final boolean clutch; // a water bucket on him outside the Nether: a fall of 6+ onto a solid top is his MLG's (ClaudeLife.mlg), the drop priced by its miss, not its damage
        final float hp, margin; final double hpPrice, fallPrice, chased; // his health now; the HP he keeps after any drop (Leaps.margin); what an HP is worth to him now (Leaps.hpPrice: dear when he can't regen it)
        final double fightKeep; final double[] healS; // the HP of hits priced for the fight his walk goes to (WorkGoal.fightAheadHp) and his heal-first seconds for 0, 1, 2... HP (Food.regenS)
        /** A drop's share of the fight at the end: the HP it leaves him short of his margin plus that fight's, at his heal-first seconds (what he'd wait or eat to fight it whole); never a refusal. A hard margin of 6 + the fight's HP stranded him 30 up on C's ledge with no way down kept, stage 2826. */
        double keepCost(float fhp) {
            if (fightKeep <= 0 || fhp <= 0) return 0; double need = margin + fightKeep, before = Math.max(0, need - (hp - hurtNow)), after = Math.max(0, need - (hp - hurtNow - fhp));
            return heal(after) - heal(before);
        }
        /** What being that much lower costs where he comes down (Decide.lowS), as cells walked; said with the leap. */
        double lowCost(BlockPos land, float fhp) {
            if (fhp <= 0 || g == null) return 0; double was = hp - hurtNow;
            double s = low.computeIfAbsent(land.asLong() * 0x9E3779B97F4A7C15L + Math.round(fhp * 2) * 64 + Math.round(was * 2), k -> com.claudemod.entity.life.Decide.lowS(g, level, land, was, fhp)), cost = s * com.claudemod.entity.life.Decide.sprint();
            if (s >= 1) lowSaid.put(land.immutable(), String.format(", ~%.0f s of it for being at %s there", s, Leaps.fmt((float) was - fhp))); if (s >= w("route.low_look_s", 10)) lowDear.add(land.immutable()); return cost;
        }
        private final java.util.Map<Long, Double> low = new java.util.HashMap<>(); final java.util.Map<BlockPos, String> lowSaid = new java.util.HashMap<>(); final java.util.Set<BlockPos> lowDear = new java.util.HashSet<>(); // (lowDear: landings where it is worth a look for another way)
        private double heal(double n) { if (n <= 0) return 0; int i = (int) Math.floor(n); if (i >= healS.length - 1) return healS[healS.length - 1]; return healS[i] + (n - i) * (healS[i + 1] - healS[i]); }
        final java.util.Map<String, String> refused = new java.util.LinkedHashMap<>(); // drops / jumps turned down, and why
        final Map<BlockPos, String> bent = new HashMap<>(); // MAY_BEND: cells a soft rule of his kept, with the rule
        final java.util.Set<BlockPos> hand = new java.util.HashSet<>(); // no tool for them on him, quick by hand: dug by hand (doBreak re-tools otherwise)
        private java.util.Set<BlockPos> myWater; // the water he's in (joined cells from his feet and head, 256 at most): empty when he's dry
        boolean inMyWater(BlockPos q) {
            if (myWater == null) { myWater = new java.util.HashSet<>(); java.util.ArrayDeque<BlockPos> open = new java.util.ArrayDeque<>();
                if (g.isInWater()) for (BlockPos s0 : new BlockPos[] {g.blockPosition(), g.blockPosition().above()}) if (fs(s0).is(net.minecraft.tags.FluidTags.WATER) && myWater.add(s0.immutable())) open.add(s0.immutable());
                while (!open.isEmpty() && myWater.size() < 256) { BlockPos c0 = open.poll(); for (Direction d : Direction.values()) { BlockPos n0 = c0.relative(d); if (fs(n0).is(net.minecraft.tags.FluidTags.WATER) && myWater.add(n0.immutable())) open.add(n0.immutable()); } } }
            return myWater.contains(q);
        }
        void refuse(String what, String why) { if (refused.size() < 40) refused.putIfAbsent(what, why); }
        final java.util.Map<BlockPos, Leaps.Fall> falls = new java.util.HashMap<>();
        final java.util.Map<BlockPos, String> crowdMemo = new java.util.HashMap<>();
        /** The crowd he knows of at a drop's landing (Leaps.crowdAt, as the lip's look judges it): null none. */
        String crowd(BlockPos land) { String s = crowdMemo.computeIfAbsent(land.immutable(), k -> { String w = g == null ? null : Leaps.crowdAt(g, k); return w == null ? "" : w; }); return s.isEmpty() ? null : s; }
        Leaps.Fall fallAt(BlockPos col) { return falls.computeIfAbsent(col.immutable(), k -> Leaps.fall(g, level, k, k.getY(), 0)); }
        final java.util.Map<Long, Leaps.Fall> offFalls = new java.util.HashMap<>();
        it.unimi.dsi.fastutil.longs.LongOpenHashSet bodyFrom; // the cells his body refused a step from in the last 30 s (Controls.refusedFrom): those steps left out of the plan
        /** The fall walking off {@code feet} into the open column {@code ahead}: by the way he goes off it (Leaps.fall's drift). */
        Leaps.Fall fallOff(BlockPos feet, BlockPos ahead) { Direction d = Leaps.off(feet, ahead); if (d == null) return fallAt(ahead); return offFalls.computeIfAbsent(ahead.asLong() * 4 + d.get2DDataValue(), k -> Leaps.fall(g, level, ahead.immutable(), ahead.getY(), 0, d)); }
        /** The one answer for a walk off {@code feet} into the open column {@code ahead}: the step down, the drop, and the walker's lip guard (walkOffWhy) all ask it. Null: taken (a step down of 3 or less that lands fine, a drop it prices); else "N down ...: why". */
        String offWhy(BlockPos feet, BlockPos ahead) { Leaps.Fall f = fallOff(feet, ahead); if (f.down() <= 3 && f.ok()) return null; String why = dropWhy(feet, ahead, f); return why == null ? null : Leaps.cost(f) + ": " + why; }
        final java.util.Map<BlockPos, String> ledgeSaid = new java.util.HashMap<>();
        /** A landing with a fall beside it: the chance he goes on over its open sides (a hit, a mob, his clutch's water running off with him), at what that further fall takes. Live 12:16:26-31 12-16, World 21's copy: "drop off 554, 0, -214 onto 555, -15, -214 (15 down, 0 HP; he's at 20, keeps 10), cost 20.6", a floor's corner open west and south with 19 more beside it: his water ran off it with him, 20 -> 4; stage 2518. Every number on Weights. */
        double ledgeRisk(BlockPos land, boolean wet) {
            int open = 0, deep = 0; float worst = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = land.relative(d);
                if (!passable(n) || floor(n) || water(n)) continue; // (a wall, floor or water that side: nowhere to go over)
                Leaps.Fall f = fallAt(n);
                if (f.ok() && f.down() <= 3) continue; // (a step down)
                float h = !f.ok() ? hp : wet || !clutch || f.down() < 6 ? f.hp() : 0; // (lava, fire or no bottom under it: all he has; off a dry landing his bucket is still full for it)
                if (h <= 0) continue;
                open++; if (h > worst) { worst = h; deep = f.down(); }
            }
            if (open == 0) return 0;
            double cost = Math.min(1, open * w("path.ledge_risk", 0.05) * (wet ? w("path.ledge_wet", 2) : 1)) * hpCost(Math.min(worst, hp));
            ledgeSaid.put(land.immutable(), ", its landing open on " + open + " side(s) with " + deep + " more down beside it (" + Leaps.fmt(worst) + " HP): +" + String.format("%.1f", cost));
            return cost;
        }
        final java.util.Map<BlockPos, Boolean> structMemo = new java.util.HashMap<>();
        boolean structure(BlockPos p) { return structMemo.computeIfAbsent(p.immutable(), k -> structureBlock(level, k) && !com.claudemod.entity.life.TempLedger.built(g, k) || theirs(k)); }
        /** A player's own block: one they're recorded placing, or a made block (planks, glass, bricks, a door ...) that is no build or temporary block of his. Priced as a structure's block and put back behind him if a way must go through it (Day to Day 12-12, bench 29: a pickup walk dug a plank of their floor to drop into the cellar, 4 runs of 4). */
        boolean theirs(BlockPos p) {
            BlockState s = bs(p); if (s.isAir() || s.getCollisionShape(level, p).isEmpty() || com.claudemod.entity.life.TempLedger.has(g, p) || hisBuild(p) || doorStations.contains(p)) return false; // (his own station in the way to his door is his to take up, never theirs to put back)
            boolean t = com.claudemod.entity.life.Owners.at(level, p) != null || madeBlock(s) && !stray(p); /* (cobble nobody is on record for in a cell his nook keeps open is his own clutter: his pillar in the pocket went back in behind him, stage 297) */ if (t) THEIRS.put(p.immutable(), level.getGameTime()); return t;
        } // (bricks he put down himself aside)
        /** Room on him for the block he takes out, so it can go back; without it the dig leaves their wall open, priced so (rr-audit 01:42 12-22, a full pack: the slab of their roof never went back; stage 2920). */
        boolean pieceFits(BlockPos p, BlockState s) { if (g == null || g.inventory.hasRoomFor(new net.minecraft.world.item.ItemStack(s.getBlock()))) { NO_ROOM.remove(p); return true; } NO_ROOM.put(p.immutable(), level.getGameTime()); return false; }
        final java.util.Map<Long, Boolean> sight = new java.util.HashMap<>();
        /**
         * The walk off the lip {@code feet} into the open column {@code ahead}, its fall {@code f} (more than an ordinary step down):
         * why he turns it down, or null (taken, priced). The planner's one answer for drops: its move loop and the walker's lip guard
         * (Controls, through walkOffWhy) both ask it.
         */
        String dropWhy(BlockPos feet, BlockPos ahead, Leaps.Fall f) {
            String why = f.why();
            if (why == null && bs(f.land()).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) why = "powder snow where he'd land (no damage, but it freezes him and holds him)";
            if (why == null && !water(f.land()) && hurts(f.land())) why = "the landing hurts (" + bs(f.land()).getBlock().getName().getString() + " on " + bs(f.land().below()).getBlock().getName().getString() + ")";
            if (why == null && !sight.computeIfAbsent(feet.asLong() * 31 + f.land().asLong() * 7 + ahead.asLong() * 3, kk -> Leaps.seesOver(level, feet, ahead, f.land()))) why = "he can't see the landing from the lip";
            if (why == null) why = crowd(f.land());
            boolean clutched = clutch && f.down() >= 6 && !water(f.land()) && bs(f.land().below()).isFaceSturdy(level, f.land().below(), Direction.UP);
            float left = hp - hurtNow - (clutched ? 0f : f.hp());
            if (why == null && left < margin) why = (hurtNow > 0 ? Leaps.fmt(hp - hurtNow) + " HP by then" : "he's at " + Leaps.fmt(hp)) + ": " + (int) Math.max(0, left) + " after, under the " + (int) margin + " he keeps";
            return why;
        }
        /** From the lip, looking over it: the landing in plain view (Perception.clear). */
        boolean seesLanding(BlockPos lip, Direction d, BlockPos land) {
            long k = lip.asLong() * 31 + land.asLong() * 7 + d.ordinal();
            return sight.computeIfAbsent(k, kk -> Leaps.seesOver(level, lip, lip.relative(d), land));
        }
        /** What losing hp costs as a move: 3 a heart-half, and steeply past 4 (a player keeps his health for what comes next). */
        /** What a long drop's HP costs: what's after him up here stays up here, so it doesn't make the healing down there dearer (what he knows of at the landing does: lowCost). */
        double fallCost(float hp) { return hpCost(hp) * fallPrice / hpPrice; }
        /** What the digs of a way cost him past their time with something after him: the HP it takes off him meanwhile (danger.hits_per_s_on_him, two at him at most), at what an HP costs him halfway down. Weighed between two ways found, never in the search: there it spread to no way at all (stage 2015). */
        double chaseCost(java.util.stream.Stream<Act> acts) { return chased == 0 ? 0 : chased * acts.mapToDouble(a -> a instanceof Act.Dig d ? Math.max(0, digSeconds(d.pos())) : 0).sum(); }
        double hpCost(float hp) { return hp <= 0 ? 0 : (1 + hp * 3 + (hp > 4 ? (hp - 4) * (hp - 4) * 1.5 : 0)) * hpPrice; }
        /** -1: too close to a threat to stand there; else what being near them adds. */
        /** A landing in this cell tramples farmland (the game: a fall onto it past half a block turns it to dirt, its crop popped); in water there's no fall. */
        /** The height his feet stand at in that cell: a low block's own top (farmland), else the top of what's under it. */
        double stand(BlockPos c) { var s = bs(c).getCollisionShape(level, c); if (!s.isEmpty()) return c.getY() + s.max(net.minecraft.core.Direction.Axis.Y); BlockPos u = c.below(); var su = bs(u).getCollisionShape(level, u); return su.isEmpty() ? c.getY() : c.getY() - 1 + su.max(net.minecraft.core.Direction.Axis.Y); }
        boolean trample(BlockPos t) { return (bs(t.below()).getBlock() instanceof net.minecraft.world.level.block.FarmBlock || bs(t).getBlock() instanceof net.minecraft.world.level.block.FarmBlock) && !water(t); } // (farmland is 15/16 high: a landing on it may be counted in its own cell)
        double avoidCost(BlockPos t) {
            double add = 0; net.minecraft.world.phys.Vec3 c = net.minecraft.world.phys.Vec3.atBottomCenterOf(t);
            for (var a : avoid) { double d = Math.sqrt(Math.pow(c.x - a.x, 2) + Math.pow(c.z - a.z, 2)) + Math.abs(c.y - a.y) * 0.5, d0 = Math.sqrt(Math.pow(g.getX() - a.x, 2) + Math.pow(g.getZ() - a.z, 2)) + Math.abs(g.getY() - a.y) * 0.5; if (d < 3 && d < d0 + 0.5) return -1; if (d < 7) add += (7 - d) * 2.5; } // (a step away from one he's already close to is never banned, only priced: two skeletons 2 over his hole banned every cell round him, live 10:46 11-05, stage 672)
            return add;
        }
        /** The world changed by a dig or a put, out in the Nether (the user 15:2x 11-10: "placing and breaking blocks is generally a last resort"; 1868 put down that day, 1321 left standing): walk-steps on top of its time. His own temporary blocks dug are the take-back, no change. */
        boolean nether; double digWorld, putWorld;
        double digWorld(BlockPos q) { return nether && !com.claudemod.entity.life.TempLedger.has(g, q) ? digWorld : 0; }
        Costs(ClaudeEntity g, ServerLevel level, boolean canPlace, Mode mode, Map<BlockPos, Integer> failedAt, int now) {
            this.nether = level.dimensionType().ultraWarm(); this.digWorld = w("path.nether_dig_world", 7); this.putWorld = w("path.nether_put_world", 18); // (a dig matches NetherRoute's ~1.6 s a netherrack cell: the two planners priced it 1.5 and 9 walk-steps)
            this.g = g; this.level = level; this.canPlace = canPlace; this.mode = mode; this.failedAt = failedAt; this.now = now;
            this.bodyFrom = g == null ? null : com.claudemod.entity.body.Controls.refusedFrom(g, 20 * 30);
            this.hp = Leaps.health(g); this.margin = Leaps.margin(g); this.hpPrice = Leaps.hpPrice(g); int aft = Leaps.after(g); this.fallPrice = aft == 0 ? hpPrice : Leaps.hpPrice(g, aft); this.chased = aft == 0 ? 0 : Math.min(2, aft) * com.claudemod.entity.life.Weights.w("danger.hits_per_s_on_him", 0.5) * com.claudemod.entity.life.Decide.throughArmor(g, com.claudemod.entity.life.Decide.hitHp()) * hpCost(Math.max(1, hp / 2)) / Math.max(1, hp / 2); this.fightKeep = g.work.fightAheadHp(); this.healS = new double[fightKeep > 0 ? (int) Math.ceil(fightKeep) + 2 : 1]; for (int k = 1; k < healS.length; k++) healS[k] = com.claudemod.entity.life.Food.regenS(g, k); this.clutch = !level.dimensionType().ultraWarm() && g.inventory.count(s0 -> s0.is(net.minecraft.world.item.Items.WATER_BUCKET)) > 0;
            this.maxPuts = !canPlace ? 0 : moveBlocks(g); this.fireProof = !canPlace ? 0 : maxPuts - spareWood(g); // (what scaffoldBlock picks from, its wood fallback too: 2 netherrack and 67 logs planned "2 blocks to put", no way up off his bridge, death 109 11-07, stage 1004: netherrack and blackstone too, or a Nether way with only those on him planned no block put down)
            this.owner = g.getTarget() instanceof net.minecraft.server.level.ServerPlayer p ? p : null;
            this.bp = com.claudemod.director.ClaudeLife.bpMode(g) && g.blueprint != null && !g.blueprint.isEmpty();
            this.house = com.claudemod.director.ClaudeLife.houseMode(g) && g.house != null;
            { java.util.Set<BlockPos> ds = new java.util.HashSet<>(); // his own empty station in the way to his door (World 21: his table at 389,69,-258 sealed his only door under the eave, and every way in and out went through his wall or his roof; Day to Day 12-15): a pickup on his way, as a player takes his table up from his doorway, never a way round through his house
              if (g.house != null && level.dimension() == net.minecraft.world.level.Level.OVERWORLD) for (BlockPos q : com.claudemod.director.BaseYard.doorWalkCells(g)) { if (!level.isLoaded(q)) continue; BlockState s0 = level.getBlockState(q);
                boolean kind = s0.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) || s0.getBlock() instanceof net.minecraft.world.level.block.AbstractFurnaceBlock || s0.getBlock() instanceof net.minecraft.world.level.block.ChestBlock;
                boolean his = g.myStations.contains(q) || g.tempStations.contains(q) || g.storageChests.contains(q) || com.claudemod.entity.life.TempLedger.has(g, q) || com.claudemod.director.ClaudeLife.isJunkChest(g, q);
                boolean empty = !(level.getBlockEntity(q) instanceof net.minecraft.world.Container box) || box.isEmpty();
                if (kind && his && empty && !(owner != null && com.claudemod.director.ClaudeLife.protectedBlock(g, owner, q))) ds.add(q.immutable()); }
              this.doorStations = ds; }
            { int[] yb = null; int yy = 0; if (this.house && level.dimension() == net.minecraft.world.level.Level.OVERWORLD && level.isLoaded(g.house.centre())) { yb = g.house.box(); yy = g.house.design != null ? g.house.corner.getY() : g.house.origin.getY(); } this.yardBox = yb; this.yardY = yy; }
            for (Task t0 : g.tasks) { if (t0 instanceof Task.Place pl && pl.item().builtInRegistryHolder().is(net.minecraft.tags.ItemTags.SAPLINGS)) reserved.add(pl.pos()); else if (t0 instanceof Task.Replant rp) reserved.add(rp.pos()); } // (a replant's cell; a tree's base while it's being chopped is the chop's own, and a queued block's cell may be the very block the walk puts down: the chop's towers went short when those were refused)
            reserved.addAll(com.claudemod.director.ClaudeLife.replantDue());
        }

        boolean door(BlockPos p) { return (fl(p) & F_DOOR) != 0; } // (an iron door only while it's open: its button pressed; stage 559, the walk through it was planned as a wall)
        boolean doorOpen(BlockPos p) { return (fl(p) & F_OPEN) != 0; }
        boolean climbable(BlockPos p) { return (fl(p) & F_CLIMB) != 0; }
        final java.util.Set<BlockPos> closed = CLOSED;
        boolean passable(BlockPos p) { // he can be in it: air, water, anything with no collision (grass, torches), a ladder or vine, an open door
            if (closed.contains(p)) return false;
            int f = fl(p);
            return (f & F_LAVA) == 0 && ((f & (F_EMPTY | F_LOW | F_CLIMB)) != 0 || (f & (F_DOOR | F_OPEN)) == (F_DOOR | F_OPEN));
        }
        /** His head's cell (or the room over it for a jump): open, and no low floor in it: a lily pad over the water he wades blocks his body (live 22:18 11-08: 90 s spinning at a pad under leaves, review 143, stage 1212). */
        boolean head(BlockPos p) { return passable(p) && !low(p); }
        /** A floor in its own cell (a lily pad, carpet, a thin snow layer): on one his feet are in that cell, y+0.09, not a cell over it (live 06:24 11-05, a pond of pads planned a cell too high: lips never reached, "2 up", a pillar in the water put and taken back for 2.5 min; stage 714). */
        boolean low(BlockPos p) { return (fl(p) & F_LOW) != 0 && !closed.contains(p); }
        /** Something to stand on with his feet in that cell: the block under it, or a low floor in it. */
        boolean floor(BlockPos feet) { return solid(feet.below()) || low(feet); }
        /** His floor here is a block well short of its cell's top (a bed 0.56, a bottom slab 0.5): he stands that much lower than the cell, and a jump (1.25) from there reaches neither the next cell up nor over a block set under him. */
        boolean sunk(BlockPos feet) { BlockPos u = feet.below(); if (closed.contains(u) || low(feet)) return false; int f = fl(u); return (f & F_EMPTY) == 0 && (f & F_SUNK) != 0; }
        boolean tall(BlockPos p) { return (fl(p) & F_TALL) != 0 && !closed.contains(p); }
        boolean water(BlockPos p) { return (fl(p) & F_WATER) != 0; }
        /** A bubble column over magma: it drags down. */
        boolean drag(BlockPos p) { BlockState s = bs(p); return s.is(net.minecraft.world.level.block.Blocks.BUBBLE_COLUMN) && s.getValue(net.minecraft.world.level.block.BubbleColumnBlock.DRAG_DOWN); }
        /** How much slower a dig is from feet here (vanilla Player.getDigSpeed, no Aqua Affinity): eyes in water 5x, and 5x more floating off the ground (D2D urgent, live 04:08-04:35 11-12: the way to the ore was down a flooded shaft, every dig 25x, 482 "low on air" in 25 min; stage 1548). */
        double wetDig(BlockPos feet) { if (!water(feet.above()) && !(water(feet) && !passable(feet.above()))) return water(feet) && !floor(feet) ? w("path.float_dig_x", 5) : 1; /* (afloat at the top, his head out: off the ground all the same, 5x slow; a notch dug from the water of a 1-wide hole read dry, 7 s to get out, stage 2768) */ return w("path.wet_dig_x", 5) * (floor(feet) && water(feet.above()) ? 1 : w("path.float_dig_x", 5)); } // (a flooded passage 1 high, rock over the water, is under water too, as the swim count reads it: he swims it, eyes under and off the ground; its digs read dry made the way into the fissure at 547, 0, -197 fit a breath on paper, rehearsal s1-bdbf 17:50:28, 3 min of dives after; stage 2749)
        /** His air a move's work takes from feet here with his head under water, in the swim's cells of it (path.swim_cell_s each): each dig at its wet speed, each put a moment; 0 with his head out. A way down from a pond's floor dug ~4 s a block on a 15 s breath, its swim alone counted: drowned three times, counted run 1 21:10-21:17 12-16; stage 2547. */
        int wetWork(BlockPos feet, List<Act> acts) {
            double wx = wetDig(feet); if (wx <= 1) return 0; double s0 = 0;
            for (Act a : acts) { if (a instanceof Act.Dig d) { double d0 = digSeconds(d.pos()); if (d0 > 0) s0 += d0 * wx; } else if (a instanceof Act.Put) s0 += w("path.put_s", 0.25); }
            return (int) Math.ceil(s0 / w("path.swim_cell_s", 0.5));
        }
        /** Water he knows: a cell he saw, or one under the surface of water he saw (a player sees down through a pond; live 16:37 11-12, review 164147-15: the made way dug a staircase down a pond's bank, only its surface known, the pond came into the cut and he floated in it ~30 min; stage 1679). */
        boolean seenWater(BlockPos p) { for (int k = 0; k < 16 && water(p.above(k)); k++) if (com.claudemod.entity.life.Perception.knowsWater(g, p.above(k))) return true; return false; }
        boolean solid(BlockPos p) { return closed.contains(p) || (fl(p) & (F_EMPTY | F_LOW)) == 0; }
        final java.util.Map<BlockPos, Boolean> lavaBodyMemo = new java.util.HashMap<>(); // (a pool's cells, once per plan)
        boolean lavaBy(BlockPos p) {
            for (Direction d : Direction.values()) { BlockPos n0 = p.relative(d); if (lava(n0) && lavaBodyMemo.computeIfAbsent(n0.immutable(), k -> com.claudemod.entity.life.Perception.knowsLavaBody(g, level, k))) return true; } // (lava he knows of, the pool he saw included, as doBreak asks) // (lava he knows of: what's in the rock is met as it comes)
            return false;
        }
        int coverLeft; // cells of his cover the search wouldn't dig
        private Boolean shooters; // (once a plan)
        boolean shootersAbout() { if (shooters == null) shooters = !level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(32), m -> m.isAlive() && (m instanceof net.minecraft.world.entity.monster.Blaze || m instanceof net.minecraft.world.entity.monster.Ghast || m instanceof net.minecraft.world.entity.monster.RangedAttackMob && m instanceof net.minecraft.world.entity.monster.Enemy)).isEmpty(); return shooters; }
        /** His own build: never dug through (the rows of his mine and his house's door are the way). */
        final java.util.Set<BlockPos> straySaid = new java.util.HashSet<>(); // (each said once a plan)
        final java.util.Set<BlockPos> intactSaid = new java.util.HashSet<>(); // (a structure's blocks kept: said once a plan)
        final java.util.Set<BlockPos> plugSaid = new java.util.HashSet<>(); // (his plugs refused: said once a plan)
        /** A plain block of clutter in a cell his nook keeps open (ClaudeLife.nookStray): digging it is the nook's own plan, so a way may go through it. */
        boolean stray(BlockPos p) {
            if (!com.claudemod.director.ClaudeLife.nookStray(g, level, p)) return false;
            if (straySaid.add(p.immutable())) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} sits in a cell his nook keeps open (its pocket): clutter, not his build: a way through it, dug (ActionPath.hisBuild)", bs(p).getBlock().getName().getString(), p.toShortString());
            return true;
        }
        boolean hisBuild(BlockPos p) {
            if (com.claudemod.director.ClaudeLife.nookShell(g, p)) return mode != Mode.MAY_CUT_NOOK; // his nook's walls and roof: never a way through (12:21 a walk to his junk chest cut its roof from the cave above, five digs to save the walk round); only with no way at all, dearly, patched behind him
            if (stray(p)) return false; // (before the nook's and the bed's walls below: those cells refused his own pillar in the pocket, and from the ledge every way into it was "no way", live 14:53-15:01)
            if (bp && g.blueprint.isShell(p) && !g.landingCells.contains(p) && !g.notches.contains(p) && !((mode == Mode.MAY_REOPEN || mode == Mode.MAY_CUT_SHELL) && reopenable(g, level, p) > 0) && !((mode == Mode.MAY_CUT_SHELL || mode == Mode.MAY_DIG && g.blueprint.roleAt(p) != com.claudemod.entity.life.MineBlueprint.Role.FLOOR) && cuttableShell(g, level, p))) return true; // (his floor: no MAY_DIG way through it, only the bend's; a cut there to stand in 2 off a cave cell under it was put back and cut again 15+ min, live 04:22 12-13, stage 2323) // (his own patch, or the cell under/over it, reopening: out and back) // (the cut out of his tunnel over to a pool is the obsidian work's: through his wall there, as the user did)
            if (house && g.house.isStructure(p)) return true;
            if (com.claudemod.entity.life.WatchBuild.keeps(g, level, p)) return true; // a block of a build of his going up or finished, as planned (a ladder rung of his lookout dug out by his own way up it: stage 2058)
            if (com.claudemod.entity.life.TempLedger.built(g, p) && !(bp && g.blueprint.isShell(p))) return true; // a block a build system of his put there (his bedroom's wall: 05:30 the walk to his bed dug the room he had just walled); the shell keeps its own rule, its reopen included
            if (com.claudemod.director.ClaudeLife.inHisNook(g, p)) return true;
            for (var nk : com.claudemod.director.ClaudeLife.allNooks(g)) { BlockPos bh = nk.bedHead(), bf = nk.bedFoot(); if (bh != null && Math.max(Math.abs(p.getX() - bh.getX()), Math.max(Math.abs(p.getY() - bh.getY()), Math.abs(p.getZ() - bh.getZ()))) <= 3 || bf != null && Math.max(Math.abs(p.getX() - bf.getX()), Math.max(Math.abs(p.getY() - bf.getY()), Math.abs(p.getZ() - bf.getZ()))) <= 3) return true; } // (his bedroom's walls, 3 round his nook bed: -25,-57,-228 is past the nook's own cells) // his base nook (bedroom, chests, furnaces): the walk to the lava west of it dug through his bedroom wall, his bedroom walled it again, twice in a minute (live 13:09)
            if (com.claudemod.entity.life.PitGuard.isCap(g, p)) return true; // (the mouth of the hole by his door he closed, and the fill under it: a walk dug through it, 2026-10-30)
            if (g.farm != null && g.farm.touches(p) && !bs(p).is(BlockTags.DIRT) && !bs(p).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) return true;
            return bs(p).is(BlockTags.BEDS);
        }
        boolean besideHisBuild(BlockPos p) {
            for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if ((bp && g.blueprint.isShell(q)) || (house && g.house.isStructure(q))) return true; }
            return false;
        }
        /** Seconds to dig it, or -1 when it stays (not allowed in this mode, bedrock, their block, a station, his build, a hazard's wall, a block holding water back). */
        final it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap digMemo = new it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap(); { digMemo.defaultReturnValue(Double.NaN); } // (one plan, one world: every neighbour move re-priced the same cell, 36 hazard lookups each; long keys: BlockPos ones fell into tree bins, 2522's profile)
        double digSeconds(BlockPos p) { long k = p.asLong(); double m = digMemo.get(k); if (Double.isNaN(m)) { m = digSeconds0(p); digMemo.put(k, m); } return m; }
        double digSeconds0(BlockPos p) {
            if (closed.contains(p)) return -1;
            if (g != null && com.claudemod.entity.life.Gate.keptFromDig(g, p)) return -1;
            if (g != null && com.claudemod.entity.life.Gate.heldFromDig(g, p)) return -1; // (its dig ended with nothing changed and the queue turns it away till something does: no way through it, stage 1860) // (the referee kept it: live 15:07 11-08 the way dug it again and was refused, stage 1049)
            BlockState s = bs(p);
            if (lava(p)) return -1; // lava has no collision: it read as a free 0 s "dig" for the cell he steps into, his head's cell and the cells he drops through (the Nether shore deaths)
            if (s.getCollisionShape(level, p).isEmpty()) return 0;
            boolean cover = g.coverCell(p); if (cover && !his()) { coverLeft++; return -1; } // the cover he's making or in: never a way through it (live 04:42 a route back into his box dug out its west wall)
            if (doorStations.contains(p)) return w("route.door_station_s", 2); // his own empty station in the way to his door: picked up on his way, in any mode (its break takes it up, WorkGoal.doBreak)
            if (mode == Mode.NO_DIG && !(s.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock && !s.getValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT))) return -1; // (a tree's own leaves are no dig: a player swats one out of his way on any walk; a hedge someone put there stays; review 37, stage 1171)
            var foe = opensOnto(g, p); if (foe != null && (!his() || kills(foe))) { if (g.blockPosition().distManhattan(p) <= 1 && g.tickCount % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] not digging {}: it opens onto a {} after him at {} (ActionPath.digSeconds)", p.toShortString(), foe.getType().getDescription().getString(), foe.blockPosition().toShortString()); return -1; } // ponytail: live 2026-11-01, his explore route dug out the plug he'd just put in against 6 hoglins; a player never opens a wall onto a mob after him
            if (s.getDestroySpeed(level, p) < 0 || s.hasBlockEntity()) return -1;
            if (g != null && !g.mayWork(p)) return -1; // the game won't let him dig it (spawn protection on a server, the world border): a block no player breaks there, as bedrock
            if (s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) && !com.claudemod.director.ClaudeLife.isTempStation(g, p) && !com.claudemod.director.ClaudeLife.stationPickup(p)) return -1; // a table is a station with no block entity: the dig guard refuses it, so a route never plans one (the planner dug it, the guard said no, the route came back)
            String bend = foe != null ? (cover ? "his cover, with a " : "a wall with a ") + foe.getType().getDescription().getString() + " behind it" : cover ? "his cover" : null; // (MAY_BEND: the soft rule this dig bends)
            { var te = com.claudemod.entity.life.TempLedger.entry(g, p); if (te != null && "cover".equals(te.why) && shootersAbout()) { if (mode != Mode.MAY_BEND) { coverLeft++; return -1; } bend = "his cover, shooters about"; } } // his cover stands while shooters are about: no walk digs it (D2D death 19:38:42 11-12, a walk to a Place dug his blaze cover with 8+ blazes about; stage 1688)
            if (s.is(net.minecraft.tags.BlockTags.LOGS) && !(p.getX() == g.getBlockX() && p.getZ() == g.getBlockZ() && p.getY() < g.getBlockY() && bs(g.blockPosition().below()).is(net.minecraft.tags.BlockTags.LOGS))) { if (mode != Mode.MAY_BEND) return -1; bend = "the tree rule (a log cut out of a standing tree)"; } // a tree is felled whole or left standing: never a log cut out of it for a way through (the trunk he's standing on is the exception: digging down it is taking that tree down, from the top)
            if (owner != null && com.claudemod.director.ClaudeLife.protectedBlock(g, owner, p)) return -1;
            boolean plug = mode != Mode.MAY_BEND && com.claudemod.entity.life.TempLedger.isPlug(g, p) && !(bp && g.blueprint.isShell(p)) && !(house && g.house.isStructure(p)) && !com.claudemod.director.ClaudeLife.inHisNook(g, p), plugWet = false; // his own plug outside his mine's shell, house and nook: priced as a dig like any other, by what's behind it (rehearsal s1-dd23 21:52:07-21:55:20: the walk home with the obsidian "BLOCKED_BLOCK cobbled_deepslate at 503, 19, -197", his water plug, 3 min in a water pocket; stage 2704)
            if (plug) for (Direction d : Direction.values()) if (fs(p.relative(d)).is(net.minecraft.tags.FluidTags.WATER)) plugWet = true;
            if (plug && plugWet && (com.claudemod.director.ClaudeLife.inHisMine(g, p) || com.claudemod.director.ClaudeLife.touchesMine(g, p))) plug = false; // (water behind it into his mine matters most: the hard rule below; live 16:50 11-07 an ore walk cut his water plug, the old mine flooded, drowned 17:04)
            if (com.claudemod.director.ClaudeLife.nookShell(g, p) && mode == Mode.MAY_BEND) bend = "his nook's shell";
            else if (hisBuild(p) && !plug) { if (mode != Mode.MAY_BEND) return -1; String by = com.claudemod.entity.life.TempLedger.builtCells(g).get(p); bend = bp && g.blueprint.isShell(p) ? "his mine's shell" : house && g.house.isStructure(p) ? (g.house.roleAt(p) == com.claudemod.entity.life.HouseBlueprint.Role.ROOF || p.getY() >= (g.house.design != null ? g.house.corner.getY() : g.house.origin.getY()) + 2 ? "his house's roof" : "his house") /* (his roof, its chimney, anything of his house over his head: a tower up to it and a hole up top; stage 2297 went up through the chimney once the roof was dear) */ : by != null ? "his build (" + by + ")" : "his build"; }
            if (com.claudemod.director.ClaudeLife.hazard(g, level, p, 1) != null || lavaBy(p)) return -1;
            { String ik = com.claudemod.director.Structures.intactKind(s); if (ik != null && !com.claudemod.entity.life.TempLedger.built(g, p)) { if (intactSaid.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} is {}'s: kept intact, the way goes round or through its doorways (ActionPath.digSeconds)", s.getBlock().getName().getString(), p.toShortString(), ik); intactSaid.add(p.immutable()); } } // (the structure-intact rule: his own placed bricks aside; a structure block is very dear below, never a wall: shut in with no way round, one is dug and put back, ActionPath.tasks)
            if (!plug) for (Direction d : Direction.values()) { BlockPos n0 = p.relative(d); if ((fs(n0).isSource() || water(n0) /* flowing water too: fed by a pond it pours on into the hole (stage 1680) */ || mode == Mode.MAY_BEND && !fs(n0).isEmpty()) && (seenWater(n0) || com.claudemod.entity.life.Perception.knowsLava(g, n0)) && !inMyWater(n0)) return -1; } // (bending never opens water he knows of, flowing or still) // (holding water back; in the water, only the water he's in may be dug out of: live 00:09 11-05 the rule was off whenever he was wet, and his walk dug his own plugs and his nook's wall into the flooded pocket)
            if (plug) { Long fc = FLOODED_CUT.get(p); if (fc != null && level.getGameTime() - fc < 20 * 300 && level.getGameTime() >= fc) { if (plugSaid.add(p.immutable())) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} is his plug where his cut flooded {} s ago: the water behind it known, not dug through again (ActionPath.digSeconds)", s.getBlock().getName().getString(), p.toShortString(), (level.getGameTime() - fc) / 20); return -1; } } // (a cut the water came into, plugged: dug again it floods the way again; the next way cut the other side, then this plug again, "ended at once" every second, stage 2767 in a batch)
            double plugS = 0; if (plug) { if (plugWet) { plugS = w("route.plug_replug_s", 3); REPLUG.put(p.immutable(), level.getGameTime()); } if (plugSaid.add(p.immutable())) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} is his own plug: {} (ActionPath.digSeconds)", s.getBlock().getName().getString(), p.toShortString(), plugWet ? "water behind it still: dug for the way and put back once he's past, priced with it (" + plugS + " s), against the way round" : "no water behind it now: dug like any block"); }
            else if (com.claudemod.entity.life.TempLedger.isPlug(g, p)) { if (mode == Mode.MAY_BEND) bend = "his own water plug (no water he knows of on it)"; /* the last-resort way only, dug and patched back behind him; known water on it was refused just above (live 07:36-07:38 11-11, D2D review 134: shut in a one-cell pocket by his own dry plugs, even the bent search "no way", 90 s stuck, stage 1507) */ else { if (plugSaid.add(p.immutable())) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} at {} is his own plug (water or lava behind it): never a way through it (ActionPath.digSeconds)", s.getBlock().getName().getString(), p.toShortString()); return -1; } } // (a hard rule, no bend: live 16:50 11-07 an ore walk cut his water plug at -85,18,-19 as a "shell cut, put back once past", the old mine flooded, drowned 17:04)
            if (s.getBlock() instanceof net.minecraft.world.level.block.FallingBlock && !floor(p)) return -1; // gravel over nothing: it comes down on him
            if (p.getX() == g.getBlockX() && p.getZ() == g.getBlockZ() && p.getY() == g.getBlockY() + 2 && bs(p.above()).getBlock() instanceof net.minecraft.world.level.block.FallingBlock) return -1; // the block over his head with loose ground on it: the same (rehearsed 12-15 13:18:59: sand, then the lake over it, down on him in a 1 x 1 cell, drowned)
            boolean right = !s.requiresCorrectToolForDrops();
            float speed = 1f; // bare hands
            for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.isEmpty()) continue; speed = Math.max(speed, it.getDestroySpeed(s)); if (!right && it.isCorrectToolForDrops(s)) right = true; }
            float hard = s.getDestroySpeed(level, p);
            if (!right && quickByHand(hard, speed)) hand.add(p.immutable()); // netherrack by hand is 2 s: an ordinary dig at its real time, not a bend (live World 21 12-14: pick worn out, shut in netherrack, every way "no way"; stage 2367)
            else if (!right) { if (mode != Mode.MAY_BEND) return -1; bend = bend == null ? BY_HAND : bend + "; " + BY_HAND; } // the user: stone with bare hands is no way (7.5 s a block, nothing drops): round it, dirt, or a block put down; the last way only, shut in with no tool, a player punches out (live 06:02 11-19, stage 1780)
            float prog = hard <= 0 ? 1f : speed / hard / (right ? 30f : 100f); // (vanilla: a block that wants a tool breaks at a third the speed without it) // (the best tool on him: the dig equips it; what's in his hand at planning time was the old price)
            if (prog <= 0) return -1;
            double fat = com.claudemod.entity.life.Decide.fatigueAt(g, level, p); // Mining Fatigue there (a seen monument's elder guardians, or on him now): ~2 min a block, priced so (live 23:41-00:40 11-28/29: steps cut through the rock at ~10 s each, an open way up beside him; stage 1811)
            double sec = Math.min(fat < 1 ? 600 : 10, 1.0 / (prog * fat * 20)) + (structure(p) ? 40 + (pieceFits(p, s) ? 0 : w("route.theirs_left_open_s", 120)) : 0); // a structure's own block: very dear (round it, its doorway, a bridge); dug only with no way round, and put back (tasks)
            if (mode == Mode.MAY_REOPEN || mode == Mode.MAY_CUT_SHELL) { int r = reopenable(g, level, p); if (r == 1) return sec + 1.5; if (r == 2) return sec + 2.5; if (mode == Mode.MAY_CUT_SHELL && bp && g.blueprint.isShell(p)) return sec + 9; sec += 3; } // (a cut through his virgin shell: the dearest dig, only where nothing cheaper gets there) // reopening: his own patch at a modest price, the shell cell under/over it a bit more, virgin rock always dearer (04:25 a 30-block cut round a patch)
            boolean shellCut = mode == Mode.MAY_DIG && bp && g.blueprint.isShell(p);
            if (shellCut) sec += w("route.shell_cut_s", 1); // (its real cost: the block put back behind him and a little; priced at 9 + 4 beside his build, two cells read as 27 s and the search ran out of budget before it, stage 935) // a cut through his mine's wall, put back once he's past (tasks): dear, never banned (reviews 24, 107, 229 11-07: a 105-walk way round for one stone of his wall, a 3000-node search for a 1-block step, the bend pass doing it after)
            if (besideHisBuild(p) && !shellCut) sec += 4; // a one-wide cut along his mine or house: dear, not forbidden
            if (yardBox != null && p.getY() >= yardY - 6 && p.getY() <= yardY + 1 && p.getX() >= yardBox[0] - 12 && p.getX() <= yardBox[2] + 12 && p.getZ() >= yardBox[1] - 12 && p.getZ() <= yardBox[3] + 12 && !com.claudemod.entity.life.TempLedger.has(g, p) && !hisBuild(p)) sec += w("route.yard_dig_s", 6); // his yard's ground: a hole by his house to fill back after (the user 12-15, World 21's holes by his door): dear, never banned
            if (s.is(net.minecraft.tags.BlockTags.GUARDED_BY_PIGLINS)) sec += 15 * com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(p).inflate(16), m -> m.isAlive()).size(); // gold ore, gilded blackstone, a chest with piglins about: they turn on him, a fight priced in (review-45; a cost, not a ban)
            if (!forAir && faceFill(level, p) != null) sec += w("route.face_fill_s", 1.5); // (the land's face opened: its fill back once he's past, priced, against a block he steps up on and takes back; stage 2684)
            sec += plugS; // (his wet plug: its put-back once he's past)
            if (foe != null) { double hit = foeHit(foe); sec += com.claudemod.entity.life.Decide.hpS(g, 0, hit * openHits(), hit); } // (what it lands on him while the hole is open, at the health he has: the side away from them is the cheap one. Shut in at 2 health with rock to the west, no walk of his mind's could begin, "no way found there", dead 7 s on; rehearsal 06:23:45 12-22, stage 2027)
            if (bend != null) { bent.put(p.immutable(), bend); sec += 9 + (bend.startsWith("his house's roof") ? w("route.house_roof_bend_s", 240) : bend.startsWith("his house") ? w("route.house_bend_s", 60) : 0); } // (a bent rule: the dearest dig, the plan that bends the fewest) (his house dear, its roof dearest: a cut in his wall before a hole in his roof, and either only when no other way bends less; rehearsal s1-54ae 03:35:29, "bent: his house at 381, 73, -256" at 9 s like any rule, his roof's stair dug as his way out; stage 2297)
            if (mode == Mode.MAY_CUT_NOOK && com.claudemod.director.ClaudeLife.nookShell(g, p)) sec += 9; // (his nook's shell: the dearest dig, only where nothing else gets there)
            return sec;
        }
        /** His mind's own walk, no other way there: his cover's walls and the mobs behind a wall are prices on it, no bars. */
        boolean his() { return mode == Mode.MAY_BEND && g.work.mindsWay(); }
        double foeHit(net.minecraft.world.entity.Mob foe) { return com.claudemod.entity.life.Decide.throughArmor(g, com.claudemod.entity.life.Decide.rawHit(foe)); }
        double openHits() { return w("danger.hits_per_s_on_him", 0.5) * w("route.wall_open_s", 2); }
        /** Its hits while the hole is open and one more would kill him: his body doesn't walk out there by itself, his mind hears why (shutBy) and can still say `dig` or `attack`. */
        boolean kills(net.minecraft.world.entity.Mob foe) { return foeHit(foe) * (openHits() + 1) >= g.getHealth(); }
        boolean mine(BlockPos p) { return com.claudemod.director.ClaudeLife.isMineCell(g, p); }
        private final it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap lavaMemo = new it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap(); { lavaMemo.defaultReturnValue(Double.NaN); }
        /** A step to t with lava he knows beside his feet or head (its flow spreads in, a knock puts him in it) or at the floor beside him: its price, once a cell (12 reads a move were 15% of a node, 2522's profile). */
        double lavaBeside(BlockPos t) {
            long k = t.asLong(); double m = lavaMemo.get(k); if (!Double.isNaN(m)) return m;
            double lb = 0; for (Direction hd : Direction.Plane.HORIZONTAL) for (int up = -1; up <= 1; up++) { BlockPos n0 = t.relative(hd).above(up); var lf = fs(n0); if (!lf.is(net.minecraft.tags.FluidTags.LAVA) || !com.claudemod.entity.life.Perception.knowsLava(g, n0)) continue; lb = Math.max(lb, up < 0 ? w("path.lava_beside_floor", 4) : lf.isSource() ? w("path.lava_beside_source", 10) : w("path.lava_beside_flow", 14)); }
            lavaMemo.put(k, lb); return lb;
        }
        final java.util.Map<BlockPos, Leaps.Fall> floorFalls = new java.util.HashMap<>(); // (the fall under a floor dug out: once a cell)
        private final it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap lavaDownMemo = new it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap();
        /** Lava under this cell within 64, nothing solid between, as the world has it (a cell this way dug aside: a price, not a rule): once a cell. Two 64-cell scans a bridge move were 31% of a plan over open air (2522's profile). */
        boolean lavaDown(BlockPos p) {
            long k = p.asLong(); if (lavaDownMemo.containsKey(k)) return lavaDownMemo.get(k);
            int dm = dugMark; dugMark = -1; boolean r = false;
            try { for (int i = 1; i <= 64; i++) { BlockPos q = p.below(i); if (lava(q)) { r = true; break; } if (solid(q)) break; } } finally { dugMark = dm; }
            lavaDownMemo.put(k, r); return r;
        }
        boolean missedHere(BlockPos land) { if (failedAt == null) return false; Integer t = failedAt.get(land); return t != null && now - t < 20 * 120; }
        double failPenalty(BlockPos p) { if (failedAt == null) return 0; Integer t = failedAt.get(p); return t != null && now - t < 20 * 60 ? 6 : 0; }
        /** Standing in or on it hurts: not a cell he lands, swims or cuts a corner into (the walk and climb moves price it: harmS). */
        boolean hurts(BlockPos feet) { return hurts(feet, false); }
        /** blockGoesUnder: a block is put into the cell under (lava there is replaced by it: no hurt from it). */
        boolean hurts(BlockPos feet, boolean blockGoesUnder) {
            int in = fl(feet), on = fl(feet.below()); // (in: cactus, a berry bush, fire, a wither rose, powder snow, dripstone, lava; on: magma, a campfire, cactus, lava unless a block goes in it)
            return (in & (F_HURT_IN | F_LAVA)) != 0 || (on & F_HURT_ON) != 0 || !blockGoesUnder && (on & F_LAVA) != 0 || fragile() && besideHurt(feet);
        }
        private Boolean fragileMemo;
        /** One tick of anything takes him (ClaudeLife.fragile): a cell beside what hurts is his life too, a slip or a knock from it. */
        boolean fragile() { if (fragileMemo == null) fragileMemo = g != null && com.claudemod.director.ClaudeLife.fragile(g); return fragileMemo; }
        /** What hurts in or on a cell round this one, at his feet, his head or his floor. */
        boolean besideHurt(BlockPos feet) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { if (dx == 0 && dz == 0) continue; BlockPos n = feet.offset(dx, 0, dz);
                if ((fl(n) & (F_HURT_IN | F_LAVA)) != 0 || (fl(n.above()) & (F_HURT_IN | F_LAVA)) != 0 || (fl(n.below()) & (F_HURT_ON | F_LAVA)) != 0) return true; }
            return false;
        }
        /** Lava in or under it (unless a block goes in), or powder snow (a trap, not a touch): no cell he walks to. A touch that hurts is priced, harmS. */
        boolean burns(BlockPos feet, boolean blockGoesUnder) { int in = fl(feet), on = fl(feet.below()); return (in & F_LAVA) != 0 || !blockGoesUnder && (on & F_LAVA) != 0 || bs(feet).getBlock() instanceof net.minecraft.world.level.block.PowderSnowBlock || fragile() && besideHurt(feet); } // (and fragile, beside what hurts: one tick of it is his life, as hurts() has it)
        /** The HP a step into this cell costs him, as path cost: his body in it and on its floor (ContactHarm.crossS, sure), the cells beside him his box may brush (brushS, a chance). Priced by his health: cheap at 20, near-forbidden at 1 (rr-audit death 2, 18:14: at 0.8 HP the walk beside a fire burned him). */
        /** Standing on a floor that falls when anything by it updates (ActionPath.unstable), as path cost: what the fall lands him in, lava a death, a drop its HP, water little. An expert never stands on gravel over lava, or builds beside it (rehearsal s1-944e0434 05:10:43, stage 2830). */
        double fallS(BlockPos floor) {
            var s = bs(floor); if (!(s.getBlock() instanceof net.minecraft.world.level.block.FallingBlock || s.getBlock() instanceof net.minecraft.world.level.block.BrushableBlock) || !net.minecraft.world.level.block.FallingBlock.isFree(bs(floor.below()))) return 0;
            double perS = w("path.dig_per_s", 5.6), dead = (g == null ? w("danger.death_s", 1800) : com.claudemod.entity.life.Decide.deathS(g)) * perS;
            for (int d = 1; d <= 40; d++) { BlockPos q = floor.below(d); var qs = bs(q);
                if (qs.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return dead;
                if (qs.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) return w("unstable.water_s", 2) * perS;
                if (!qs.getCollisionShape(level, q).isEmpty()) return com.claudemod.entity.life.ContactHarm.crossS(g, Math.max(0, d - 3)) * perS; }
            return dead;
        }
        /** A put or a dig beside the floor he stands on for it, or steps onto after: its update drops that floor if it falls (fallS), the whole fall priced. His crossing's first put beside his own gravel over lava dropped him in it (rehearsal s1-944e0434 05:10:43, stage 2830). */
        double besideFall(BlockPos feet, BlockPos t, List<Act> acts) {
            double c = 0;
            for (BlockPos f : new BlockPos[] {feet.below(), t.below()}) { double fs = -1;
                for (Act a : acts) { BlockPos at = a instanceof Act.Put pu ? pu.pos() : a instanceof Act.Dig dg ? dg.pos() : null; if (at == null || at.equals(f) || at.distManhattan(f) != 1) continue;
                    if (fs < 0) fs = fallS(f); c += fs; break; } }
            return c;
        }
        double harmS(BlockPos t) {
            double cross = 0, brush = 0;
            if ((fl(t) & F_HURT_IN) != 0) cross += com.claudemod.entity.life.ContactHarm.in(g, level, t, bs(t));
            if ((fl(t.above()) & F_HURT_IN) != 0) cross += com.claudemod.entity.life.ContactHarm.in(g, level, t.above(), bs(t.above()));
            if ((fl(t.below()) & F_HURT_ON) != 0) cross += com.claudemod.entity.life.ContactHarm.on(g, level, t.below(), bs(t.below()));
            for (Direction d : Direction.Plane.HORIZONTAL) for (int dy = 0; dy <= 1; dy++) { BlockPos q = t.relative(d).above(dy); if ((fl(q) & F_HURT_IN) != 0) brush = Math.max(brush, com.claudemod.entity.life.ContactHarm.in(g, level, q, bs(q))); }
            if (cross <= 0 && brush <= 0) return 0;
            return (com.claudemod.entity.life.ContactHarm.crossS(g, cross) + com.claudemod.entity.life.ContactHarm.brushS(g, brush)) * w("path.dig_per_s", 5.6);
        }

        /** Every move from here: 4 ways flat / one up / down to 3, a door opened on the way, up or down a ladder, straight up a block (placed under him), each with the digs and placements it takes. */
        List<Move> moves(BlockPos feet) {
            List<Move> out = new ArrayList<>();
            boolean swimming = water(feet), underWater = swimming && (water(feet.above()) || !passable(feet.above())); // (into a swim takes his eyes under water, or he's swimming a flooded 1-high gap already: wading with his head out he doesn't fit one, live 05:25-05:40 11-19, stage 1778)
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos ahead = feet.relative(d);
                // flat, or one up, or down 1..3: the cell he ends up standing in
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos t = ahead.above(dy);
                    List<Act> acts = new ArrayList<>();
                    double cost = dy == 0 ? 1.0 : dy == 1 ? 1.6 : 1.0 + (-dy) * 0.8;
                    if (dy == 1 && sunk(feet)) continue; // (a step up from his bed's top is 1.44 high: he was planned up onto the wall beside it, "1 walk", and stood on the bed 40 s; stage 2064)
                    if (dy == 1 && swimming && (drag(feet) || drag(feet.above()))) continue; // (a step up out of a magma column: its drag holds him under as it does a swim up; the magma dug first is the swim-up move's. Live 05:55-06:00 12-10 at 497,-2,1550: every way out a 1-walk step up onto a ledge, 5 min on the magma; stage 1155)
                    boolean ok = true;
                    // the cells he passes through: ahead at his level and head, plus (going up) the head room above him; (going down) the column he drops through
                    List<BlockPos> through = new ArrayList<>();
                    if (dy == 1) { through.add(feet.above()); through.add(feet.above(2)); through.add(ahead.above()); through.add(ahead.above(2)); } // (his own head cell too: swum into a 1-high flooded gap, rock over him, a step up and on out of it went through the corner past both, planned and never walked, a drowning's way held 58 ticks at air 0; stage 1011 after 2767)
                    else if (dy == 0) { through.add(ahead); through.add(ahead.above()); }
                    else { through.add(ahead); through.add(ahead.above()); for (int k = -1; k >= dy; k--) through.add(ahead.above(k)); }
                    for (BlockPos q : through) {
                        if (underWater && dy == 0 && q.equals(ahead.above()) && water(ahead) && !passable(q)) { cost += 2.0; continue; } // a flooded 1-high gap: swum through flat, like a player
                        if (door(q) && !doorOpen(q) && dy == 0) { cost += 1.5; acts.add(new Act.Door(q.immutable())); continue; } // a closed door or gate: opened on the way
                        if (q.equals(t.above()) || q.equals(feet.above(2)) || dy < 0 && q.equals(ahead.above()) ? head(q) : passable(q)) { if (water(q)) cost += q.equals(t.above()) ? 0 : !q.equals(t) || water(q.below()) ? w("path.swim_extra", 0.44) : w("path.wade_extra", 1.8); continue; } // (water by his time against a 5.6 b/s sprint: a swim 3.9 b/s, +0.44 a cell; a wade, the bottom under him and no sprint, 2.0 b/s, +1.8; under water at the same pace, his air capped by swimCap. It was +1.5 a water cell, head and feet: a swim 2.5 or 4 steps, he went round water a player swims; the user 12-12) // (a head cell: no low floor in it, a lily pad blocks him; review 143)
                        double sec = digSeconds(q);
                        if (sec < 0) { ok = false; break; }
                        cost += (sec * wetDig(feet) + w("path.dig_overhead_s", 0.05)) * digPerS() + (sec > 0 ? digWorld(q) : 0); acts.add(new Act.Dig(q.immutable())); // (its real time: the break with his best tool, plus 0.05 s from one block to the next, measured: 8 netherrack with an iron pick in 23 ticks, stage 986; a flat 6 walk-steps a dig made an 11-down staircase ~237 against an 8 HP drop's ~51, review 244. Etiquette, structures and his builds are their own seconds in sec) // (in walk-steps: his dig time at a sprint's 5.6 b/s plus the swing, the pickup and the hole; the user 11-06: digging and putting down weighed well under walking the terrain)
                    }
                    boolean lavaFloor = dy == 0 && canPlace && lava(t.below()) && !floor(t) && !reserved.contains(t.below()); // a gap over lava: a block put into the lava is the way across (a player bridging a lava lake), never a jump
                    if (!ok || burns(t, lavaFloor)) continue;
                    cost += harmS(t) + fallS(t.below()) * w("unstable.stand_risk", 0.05); // (standing on a floor that falls when something by it updates: a share of its fall, the chance something does: a crust of gravel over a lava lake is walked, stage 2830) (magma underfoot, a berry bush, fire beside: priced by his health, as a player crosses a bush at full health and goes round it at 2)
                    if (dy < 0 && acts.isEmpty() && !water(ahead) && !water(ahead.below()) && !climbable(ahead) && !climbable(ahead.below())) { String no = offWhy(feet, ahead); if (no != null) { refuse("drop off " + feet.toShortString() + " " + d.getName(), no); continue; } } // (the walk off the lip, the walker's lip guard's own answer: the step down planned 3 onto a nylium strip in the lava sea and refused at the lip for 20 s, rehearsal s1-17cebccb 5:49:48; stage 2770)
                    if (dy < 0 && trample(t) && stand(feet) - stand(t) > 0.5) cost += w("path.trample", 40); // (by the real drop: grass onto farmland in the same field is 1/16, no trample) // a step down onto farmland tramples it to dirt and pops its crop (the game: a fall past half a block); dear, so he goes round where he can, as a player keeps off their farm's edge (request bench 31: over his new wall and down into their wheat, a crop lost; stage 2260)
                    // something under his feet there: a solid block, water to swim in, a ladder; else a block put down (a bridge, a step), if he can
                    BlockPos under = t.below();
                    if (tall(under) && (dy > 0 || !head(t.above(2)) || !head(feet.above(2)))) continue; /* (and the room over his own cell: the step up the half block onto it starts there, his head rising into a lid over him; D2D death 03:43:56 11-13, 22 ticks pressed against 313, 65, 486 from under 313, 67, 487; stage 1708) */ // (a fence or wall is 1.5 high: no jump gets onto one from a block lower, and on top his head is in the cell above)
                    if (!solid(under) && !water(t)) { // ponytail: live 14:32, vines -49,40..44,-887: stepped into mid-vine he slid off and spun at the foot; a vine is got onto at its foot (ground under it), then the climb move below
                        if (dy != 0 || !canPlace) continue; // (a block put down is a flat bridge or a tower step, never a step down into a drop: the body can't set one from up there)
                        if (!lavaFloor && (floor(under) || water(under.below())) && (fl(under) & F_HURT_IN) == 0) continue; /* (a cell that hurts, a fire, is no flat ground: a block put in it covers it, as a player crosses a fire; read as ground he towered up and bridged a level over it, 19 s for boots 1 off him, stage 2799) */ // the user: a block put down for movement is for real terrain (a gap, a drop), never a raised line over flat ground or a causeway over water he can swim
                        boolean against = dy == 0 && (!swimming && !climbable(feet) || floor(feet)) || solid(under.relative(d.getOpposite())) || floor(under) || solid(under.relative(d)) || solid(under.relative(d.getClockWise())) || solid(under.relative(d.getCounterClockWise())); // flat: against the block he stands on (his own last bridge block counts, the plan knows it is there); swimming he stands on nothing, so a face of the world round the cell or none: the waterfall's "Place 580, 19, -242" planned from the fall, NO_FACE live, rehearsal s1-8bb4 05:27:40, stage 2579; in a vine or on a ladder he stands on nothing either (out of the water and off a climb a flat step's node stands on the world or this way's last put, which the plan doesn't keep, stage 541): "Put 88, 37, 38" planned from the weeping vines at 87, 38, 38, NO_FACE, the walk onto it off the vines into the lava, rehearsal s1-40f7 14:05:14, stage 2744; a drop: something in the world
                        if (!against) continue;
                        if (reserved.contains(under) || !bs(under).canBeReplaced() || g != null && !g.mayWork(under)) continue; // (and never where the game won't take a block from him: spawn protection, the world border) // (another job's cell; ponytail: a block goes only where vanilla lets one in: never into twisting vines, live 16:24 refused 3 times in 9 s)
                        if (com.claudemod.entity.life.Gate.keptOpen(g, under)) continue; /* (ruled open: his held notch, or the referee kept it dug; audit 1) */ { Integer pf = g.attempts.of(com.claudemod.entity.life.Attempts.Kind.PLACE).get(under); if (pf != null && now - pf < 20 * 300) continue; } // ponytail: the body's own place memory (WorkGoal.doPlace refuses for 5 min), so the plan and the body agree; live 14:22, the body refused this put (no face he can reach) and the plan made the same put 3 times in 9 s: a put that failed lately is off the plan, the way round instead
                        boolean overLava = lavaDown(under), onBridge = lavaDown(feet);
                        cost += w("path.put_bridge", 12) + (nether ? putWorld : 0) + ((lavaFloor || overLava) && !onBridge ? 16 : 0); /* (a block put down out here is also one to go back for and take up: ~2 s, 12 walk-steps; the user 11-06: tree to tree on bridges in a warped forest) */ /* (a lava bridge, into it or over it however far down, paid once, stepping off real ground: a way over land wins. Per cell, 8 a block ran both searches out of budget on a 12-wide crossing; a price stopping at a depth made the bridge one higher, on a pillar, the cheap way; stages 386 and 541) */ acts.add(new Act.Put(under.immutable()));
                    }
                    if (dy < 0 && water(t)) cost += 1; // a drop into water: fine, a bit slower
                    if (mine(t)) cost *= 0.7; // his own tunnels: the way he knows
                    if (stray(feet.below())) cost += 3; // (stepping off his own pillar in his nook's pocket: dearer than digging it down under him, so the way in takes the whole tower down, never leaves its foot in front of his chest)
                    cost += failPenalty(t);
                    cost += lavaBeside(t); // a step with lava beside his feet or head (a fall's flow spreads into the cell, a knock-back or a strafe puts him in it) or at the floor beside him (one step sideways off the shore): priced, so a way a block off wins, the only way still walked (the user 11-05 20:45: "steer away from standing near lava in the nether... path around lava falls"; World 17 20:41, burned beside one at -108, 50, 9)
                    { double av = avoidCost(t); if (av < 0) continue; cost += av; } // (a crowd of hostiles: round them, like a player)
                    cost += threatCost(t); // (the blazes' sight and the wither skeletons he knows of: round them where there's a way)
                    cost += besideFall(feet, t, acts);
                    acts.add(new Act.Walk(t.immutable()));
                    out.add(new Move(t.immutable(), cost, acts));
                }
            }
            // diagonals (the user 14:10: "he should be able to path diagonally too. and jump diagonally"): a flat step to a corner cell, no digs or puts, both side cells open at feet and head
            // so his box never catches the corner; tunnels stay straight (digs are 4-way only)
            if (!swimming) for (int[] dd : new int[][] {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                BlockPos t = feet.offset(dd[0], 0, dd[1]), s1 = feet.offset(dd[0], 0, 0), s2 = feet.offset(0, 0, dd[1]);
                if (!passable(t) || !head(t.above()) || !passable(s1) || !head(s1.above()) || !passable(s2) || !head(s2.above())) continue;
                if (water(t) || !floor(t) || tall(t.below()) || hurts(t) || hurts(s1) || hurts(s2) || door(s1) || door(s2)) continue;
                double cost = 1.414 + failPenalty(t); if (mine(t)) cost *= 0.7;
                double av = avoidCost(t); if (av < 0) continue; cost += av + threatCost(t);
                List<Act> acts = new ArrayList<>(); acts.add(new Act.Walk(t.immutable())); out.add(new Move(t.immutable(), cost, acts));
            }
            // off an edge, 4 or more down (the user, 16:42: "he should be able to calculate fall damage and assess risk"): vanilla's fall worked out tick by tick (Leaps.fall:
            // water, a cobweb, a ladder or vine take all of it, hay and a bed some), its HP the move's price, taken only while what's left keeps his margin; never onto lava,
            // fire or magma, never a landing he can't see from the lip (16:31 he stood on his bridge 15 over them: "no way", 40 walks ended at once)
            if (!swimming && floor(feet)) for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos ahead = feet.relative(d);
                if (!passable(ahead) || !head(ahead.above()) || water(ahead) || floor(ahead) || water(ahead.below()) || climbable(ahead) || climbable(ahead.below())) continue;
                Leaps.Fall f = fallOff(feet, ahead);
                if (f.down() <= 3 && f.ok()) continue; // (up to three down: the ordinary step down above)
                String what = "drop off " + feet.toShortString() + " " + d.getName();
                String why = dropWhy(feet, ahead, f); // (the planner's answer, the walker's lip guard's too: walkOffWhy)
                boolean clutched = clutch && f.down() >= 6 && !water(f.land()) && bs(f.land().below()).isFaceSturdy(level, f.land().below(), Direction.UP); // (water placed on the landing's top as he comes down: the fall does nothing; live 17:13-17:28 12-12 World 20 he stood on his own floating block 35 up with a water bucket, every drop "0 after, under the 6 he keeps", 15 min; stage 2312)
                float fhp0 = clutched ? 0f : f.hp();
                if (why != null) { refuse(what, Leaps.cost(f) + ": " + why); continue; }
                double cost = 1.2 + f.down() * 0.05 + fallCost(fhp0) + keepCost(fhp0) + lowCost(f.land(), fhp0) + (clutched ? w("path.clutch_risk", 0.05) * hpCost(f.hp()) + 2 : 0) + f.extraSec() * 2 + (water(f.land()) ? 1 : 0) + failPenalty(f.land()) + (trample(f.land()) ? w("path.trample", 40) : 0);
                double av = avoidCost(f.land()); if (av < 0) continue; cost += av + ledgeRisk(f.land(), clutched);
                List<Act> acts = new ArrayList<>(); acts.add(new Act.Leap(feet.immutable(), f.land().immutable(), Leaps.DROP, f.down(), fhp0, cost));
                out.add(new Move(f.land().immutable(), cost, acts));
            }
            // the floor in front of him dug out and dropped through (live 05:02 11-09, review 116: a 1-thick soul-soil floor over a hollow, his goal on its bottom 10 down, "no way with every planner"; review 91 the same over a hall to his road): the block under the cell ahead dug, the fall into what's under it priced like any drop; the leap looks down the open hole before he steps off (Leaps.drop)
            if (!swimming && floor(feet)) for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos ahead = feet.relative(d), fl = ahead.below();
                if (!passable(ahead) || !head(ahead.above()) || water(ahead) || !solid(fl) || !passable(fl.below()) || water(fl.below()) || lavaBy(fl)) continue;
                double sec = digSeconds(fl); if (sec < 0) continue;
                Leaps.Fall f = floorFalls.computeIfAbsent(fl.immutable(), k -> Leaps.fall(g, level, k, k.getY() - 0.001, 0)); // (from just under the dug block: what's under it)
                int down = ahead.getY() - f.land().getY();
                if (!f.ok() || down <= 3) continue; // (lava, fire, no bottom; up to 3 down the ordinary step down digs it)
                if (!water(f.land()) && hurts(f.land())) continue;
                float fhp = water(f.land()) ? 0 : Leaps.damage(g, level, down, bs(f.land().below()));
                String what = "dig the floor off " + feet.toShortString() + " " + d.getName() + " and drop";
                if (crowd(f.land()) != null) { refuse(what, crowd(f.land())); continue; }
                if (hp - hurtNow - fhp < margin) { refuse(what, down + " down is " + Leaps.fmt(fhp) + " HP: he's at " + Leaps.fmt(hp - hurtNow) + ", under the " + (int) margin + " he keeps"); continue; }
                double cost = (sec + w("path.dig_overhead_s", 0.05)) * digPerS() + (sec > 0 ? digWorld(fl) : 0) + 1.2 + down * 0.05 + fallCost(fhp) + keepCost(fhp) + lowCost(f.land(), fhp) + failPenalty(f.land());
                double av = avoidCost(f.land()); if (av < 0) continue; cost += av + ledgeRisk(f.land(), clutch && down >= 6 && !water(f.land()));
                List<Act> acts = new ArrayList<>(); acts.add(new Act.Dig(fl.immutable())); acts.add(new Act.Leap(feet.immutable(), f.land().immutable(), Leaps.DROP, down, fhp, cost));
                out.add(new Move(f.land().immutable(), cost, acts));
            }
            // a jump over a gap (the user, 16:48: "he should get better and jumping across platforms and parkour. and use it in his pathing"): vanilla's motion (Leaps.reach, jumpKind):
            // a walk-jump over 1, a sprint-jump over 2 (up one), 3 and 4 (down); priced by the chance of a miss times what's under the gap; a miss onto lava, no bottom or
            // past his margin: no jump, a bridge (or the way round) instead
            if (!swimming && floor(feet) && !sunk(feet) && !climbable(feet) && head(feet.above(2))) { /* (a gap jump's reach is from a full block's top) */
                boolean canSprint = g.getFoodData().getFoodLevel() > 6;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    float missHp = 0; int missDepth = 0; String missWhy = null;
                    for (int i = 1; i <= 4; i++) {
                        BlockPos gc = feet.relative(d, i);
                        if (!passable(gc) || !head(gc.above()) || !head(gc.above(2)) || water(gc) || climbable(gc)) break;
                        if (floor(gc)) break; // ground right there: a walk, not a gap (water under it is a gap a jump saves swimming)
                        Leaps.Fall mf = fallAt(gc); // a miss: down this cell
                        if (!mf.ok()) missWhy = mf.why();
                        else if (bs(mf.land()).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) missWhy = "powder snow";
                        else { missHp = Math.max(missHp, mf.hp()); missDepth = Math.max(missDepth, mf.down()); }
                        BlockPos col = feet.relative(d, i + 1);
                        for (int dy = 1; dy >= -3; dy--) {
                            int kind = Leaps.jumpKind(i, dy, canSprint);
                            if (kind < 0) continue;
                            BlockPos land = col.above(dy);
                            if (!passable(land) || !head(land.above()) || water(land.above())) continue;
                            if (dy == 1 && !head(land.above(2))) continue; // the arc's top over a landing one up
                            boolean clear = true; for (int k = dy + 1; k <= 1; k++) if (!passable(col.above(k)) || climbable(col.above(k))) { clear = false; break; } // (a vine or ladder on the way down catches him there, short of the landing: D2D review 115, stage 1555) // the cells he comes down through at the landing
                            if (!clear) continue;
                            if (!(floor(land) || water(land))) continue; // ponytail: live 14:30, twisting vines -49,40..41,-889: a jump "landed" mid-vine, he slid off to the nylium and jumped again every 4 s; no standing mid-vine, so a vine landing needs ground under it like any other
                            if (!water(land) && hurts(land)) continue;
                            String what = Leaps.kindName(kind) + " off " + feet.toShortString() + " " + d.getName() + " over " + i + (dy > 0 ? " up 1" : dy < 0 ? " down " + -dy : "");
                            if (missWhy != null) { refuse(what, "a miss falls onto " + missWhy + ": a bridge instead"); continue; }
                            if (hp - hurtNow - missHp < margin) { refuse(what, "a miss is " + missDepth + " down, " + Leaps.fmt(missHp) + " HP (he's at " + Leaps.fmt(hp - hurtNow) + ", keeps " + (int) margin + "): a bridge instead"); continue; }
                            if (!seesLanding(feet, d, land)) { refuse(what, "he can't see the landing"); continue; }
                            if (missedHere(land)) { refuse(what, "he missed that landing in the last 2 min: the way round"); continue; } /* live 00:13: the same sprint-jump over 2 up 1 missed 5 times in 10 s; a +6 penalty was still cheaper than the hill */
                            float jhp = water(land) || climbable(land) ? 0 : Leaps.damage(g, level, 1.2522f - dy, bs(land.below())); // (the arc's top counts: coming down 2 is 1 HP, 3 is 2)
                            if (hp - hurtNow - jhp < margin) { refuse(what, Leaps.fmt(jhp) + " HP coming down, under the " + (int) margin + " he keeps"); continue; }
                            double cost = (i + 1) * 0.8 + 0.6 + (kind == Leaps.SPRINT_JUMP ? 0.4 : 0) + hpCost(jhp) + keepCost(jhp) + lowCost(land, jhp) + Leaps.missRisk(i, dy) * (hpCost(missHp) * 4 + missDepth * 2 + 4) + failPenalty(land) + (trample(land) ? w("path.trample", 40) : 0); // (a jump's landing tramples farmland at any height)
                            double av = avoidCost(land); if (av < 0) continue; cost += av;
                            List<Act> acts = new ArrayList<>(); acts.add(new Act.Leap(feet.immutable(), land.immutable(), kind, Math.max(0, -dy), jhp, cost));
                            out.add(new Move(land.immutable(), cost, acts));
                        }
                    }
                }
            }
            // a jump over a gap on a diagonal (the user 14:10): over 1 corner cell is 2.83 centre to centre (a sprint-jump, like a straight 2), over 2 is 4.24 (like a straight 4, down only);
            // every cell the box sweeps (the gap cells and the side cells between them) open 3 high for the arc
            if (!swimming && floor(feet) && !sunk(feet) && !climbable(feet) && head(feet.above(2))) { /* (a gap jump's reach is from a full block's top) */
                boolean canSprint = g.getFoodData().getFoodLevel() > 6;
                for (int[] dd : new int[][] {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                    float missHp = 0; int missDepth = 0; String missWhy = null;
                    for (int i = 1; i <= 2; i++) {
                        boolean open = true;
                        for (int k = 0; k <= i && open; k++) for (BlockPos q : new BlockPos[] {feet.offset(dd[0] * (k + 1), 0, dd[1] * k), feet.offset(dd[0] * k, 0, dd[1] * (k + 1)), feet.offset(dd[0] * k, 0, dd[1] * k)}) {
                            if (k == 0 && q.equals(feet)) continue;
                            if (!passable(q) || !head(q.above()) || !head(q.above(2)) || water(q) || climbable(q)) { open = false; break; } }
                        if (!open) break;
                        BlockPos gc = feet.offset(dd[0] * i, 0, dd[1] * i);
                        if (floor(gc)) break; // ground on the diagonal: the diagonal walk, not a gap
                        Leaps.Fall mf = fallAt(gc);
                        if (!mf.ok()) missWhy = mf.why();
                        else if (bs(mf.land()).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) missWhy = "powder snow";
                        else { missHp = Math.max(missHp, mf.hp()); missDepth = Math.max(missDepth, mf.down()); }
                        int eq = i == 1 ? 2 : 4;
                        BlockPos col = feet.offset(dd[0] * (i + 1), 0, dd[1] * (i + 1));
                        for (int dy = 1; dy >= -3; dy--) {
                            int kind = Leaps.jumpKind(eq, dy, canSprint);
                            if (kind < 0) continue;
                            BlockPos land = col.above(dy);
                            if (!passable(land) || !head(land.above()) || water(land.above())) continue;
                            if (dy == 1 && !head(land.above(2))) continue;
                            boolean clear = true; for (int k = dy + 1; k <= 1; k++) if (!passable(col.above(k)) || climbable(col.above(k))) { clear = false; break; } // (a vine or ladder on the way down catches him there, short of the landing: D2D review 115, stage 1555)
                            if (!clear) continue;
                            if (!(floor(land) || water(land))) continue; // ponytail: live 14:30, twisting vines -49,40..41,-889: a jump "landed" mid-vine, he slid off to the nylium and jumped again every 4 s; no standing mid-vine, so a vine landing needs ground under it like any other
                            if (!water(land) && hurts(land)) continue;
                            String what = Leaps.kindName(kind) + " off " + feet.toShortString() + " diagonally over " + i + (dy > 0 ? " up 1" : dy < 0 ? " down " + -dy : "");
                            if (missWhy != null) { refuse(what, "a miss falls onto " + missWhy); continue; }
                            if (hp - hurtNow - missHp < margin) { refuse(what, "a miss is " + missDepth + " down, " + Leaps.fmt(missHp) + " HP"); continue; }
                            if (!Leaps.seesOver(level, feet, feet.offset(dd[0], 0, dd[1]), land)) { refuse(what, "he can't see the landing"); continue; }
                            if (missedHere(land)) { refuse(what, "he missed that landing in the last 2 min"); continue; }
                            float jhp = water(land) || climbable(land) ? 0 : Leaps.damage(g, level, 1.2522f - dy, bs(land.below()));
                            if (hp - hurtNow - jhp < margin) { refuse(what, Leaps.fmt(jhp) + " HP coming down"); continue; }
                            double cost = (i + 1) * 1.13 + 0.6 + (kind == Leaps.SPRINT_JUMP ? 0.4 : 0) + hpCost(jhp) + keepCost(jhp) + lowCost(land, jhp) + Leaps.missRisk(eq, dy) * (hpCost(missHp) * 4 + missDepth * 2 + 4) + failPenalty(land) + (trample(land) ? w("path.trample", 40) : 0);
                            double av = avoidCost(land); if (av < 0) continue; cost += av;
                            List<Act> acts = new ArrayList<>(); acts.add(new Act.Leap(feet.immutable(), land.immutable(), kind, Math.max(0, -dy), jhp, cost));
                            out.add(new Move(land.immutable(), cost, acts));
                        }
                    }
                }
            }
            // straight down through his own block under him (his pillar left in his nook's pocket): dug from the top, onto what's under it (up to 2 down), as a player takes his tower down to get back in
            if (!swimming && (stray(feet.below()) || g != null && com.claudemod.entity.life.TempLedger.towerBlock(g, feet.below()))) { // (or his own tower: a player digs down through his pillar, the block under him, to get off it; s1-2370 19:10:15, stage 2562)
                BlockPos below = feet.below(); double sec = digSeconds(below);
                if (sec >= 0) {
                    BlockPos land = below; int k = 0;
                    while (k < 2 && passable(land.below()) && !water(land.below())) { land = land.below(); k++; }
                    if ((floor(land) || water(land)) && !hurts(land)) { List<Act> acts = new ArrayList<>(); acts.add(new Act.Dig(below.immutable())); acts.add(new Act.Walk(land.immutable())); out.add(new Move(land.immutable(), 2.5 + sec * 2 + k * 0.8 + failPenalty(land), acts)); }
                }
            }
            // a ladder or vine: straight up or down it
            if (climbable(feet)) {
                for (int dy : new int[] {1, -1}) {
                    BlockPos t = feet.above(dy);
                    if (!passable(t) || (dy == 1 && !head(t.above())) || burns(t, false)) continue;
                    if (!climbable(t) && dy == 1 && !floor(t)) continue;
                    List<Act> acts = new ArrayList<>(); acts.add(new Act.Walk(t.immutable()));
                    out.add(new Move(t.immutable(), 1.5 + failPenalty(t) + harmS(t) + fallS(t.below()) * w("unstable.stand_risk", 0.05), acts));
                }
            }
            // up through water, a waterfall's falling water too: a player holds jump and swims up it (live 05:50 11-19: down a 1-wide waterfall into a pocket closed all round with no pick, and no move back up it; stage 1779)
            if (swimming && water(feet.above()) && passable(feet.above()) && head(feet.above(2)) && !hurts(feet.above())) {
                List<Act> acts = new ArrayList<>(); double cost = 2.0; boolean ok = true;
                if (drag(feet) || drag(feet.above())) { // a magma column: each of its cells his body is in drags him down 0.03 a tick, a held jump lifts 0.04: no swim up it. Its magma dug out from where he is ends the column, then the plain water is swum up (live 20:09-20:20 12-04, death at -288,36,49: 9 min on the magma, every way planned a swim up the column; stage 1865)
                    BlockPos foot = feet; while (foot.getY() > feet.getY() - 3 && drag(foot.below())) foot = foot.below();
                    BlockPos magma = foot.below(); double sec = bs(magma).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK) ? digSeconds(magma) : -1; // (deeper than his reach, or kept: no move up from here; the column takes him to its foot)
                    if (sec < 0) ok = false; else { cost += (sec * wetDig(feet) + w("path.dig_overhead_s", 0.05)) * digPerS() + (sec > 0 ? digWorld(magma) : 0) + 1.0; acts.add(new Act.Dig(magma.immutable())); }
                }
                if (ok) { acts.add(new Act.Walk(feet.above().immutable())); out.add(new Move(feet.above().immutable(), cost + failPenalty(feet.above()), acts)); }
            }
            // Afloat at the water's top with water under him and air over him (a 1-wide flooded hole, its rim up past a swim's reach): a block into the water under him, then the tower step off it, like a player (the reflex's hole after a drowning: no move out at all, a notch dug in its wall flooded, was plugged and planned again; stage 2768)
            if (canPlace && (g == null || g.mayWork(feet) && g.mayWork(feet.below())) && swimming && water(feet) && !floor(feet) && water(feet.below()) && floor(feet.below()) && fs(feet.above()).isEmpty() && passable(feet.above()) && head(feet.above(2)) && bs(feet.below()).canBeReplaced() && !reserved.contains(feet.below()) && !reserved.contains(feet)) {
                BlockPos up = feet.above(); double cost = 2 * (w("path.put_tower", 14) + (nether ? putWorld : 0)); double av = avoidCost(up);
                if (av >= 0) { List<Act> acts = new ArrayList<>(); acts.add(new Act.Put(feet.below().immutable())); acts.add(new Act.Put(feet.immutable())); acts.add(new Act.Walk(up.immutable())); out.add(new Move(up.immutable(), cost + av + threatCost(up) + failPenalty(up), acts)); }
            }
            // Solid footing and air above shallow water let his swim-jump clear the cell for a block.
            if (canPlace && (!swimming || floor(feet) && fs(feet.above()).isEmpty())) {
                BlockPos up = feet.above();
                List<Act> acts = new ArrayList<>();
                double cost = w("path.put_tower", 14) + (nether ? putWorld : 0); // (a tower step: the jump, the put, and the take-down after)
                BlockPos head = feet.above(2);
                boolean ok = true;
                if (!passable(head)) { double sec = digSeconds(head); if (sec < 0) ok = false; else { cost += (sec * wetDig(feet) + w("path.dig_overhead_s", 0.05)) * digPerS() + (sec > 0 ? digWorld(head) : 0); acts.add(new Act.Dig(head.immutable())); } }
                if (ok && !passable(up)) ok = false;
                if (sunk(feet)) ok = false; // (no block under himself from a bed's top: the jump can't clear it; "jump too low" and the same way planned again, 20 min on his cabin's bed, stage 2055 1 run of 6)
                if (reserved.contains(feet) || !bs(feet).canBeReplaced() || g != null && !g.mayWork(feet)) ok = false; // (and never where the game won't take a block from him) // (another job's cell: the stump a sapling is for; a vine he hangs in takes no block)
                if (ok) { double av = avoidCost(up); if (av < 0) ok = false; else cost += av + threatCost(up); } // (a tower step pays the known blazes' sight and the crowd like a walk there: death 86, live 03:38 11-11, a tower up into two blazes' open air, its top where he died; stage 1485)
                if (ok) { acts.add(new Act.Put(feet.immutable())); acts.add(new Act.Walk(up.immutable())); out.add(new Move(up.immutable(), cost + failPenalty(up), acts)); }
            }
            return out;
        }
    }
}
