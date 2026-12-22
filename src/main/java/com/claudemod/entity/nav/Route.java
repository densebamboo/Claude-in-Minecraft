package com.claudemod.entity.nav;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.MineBlueprint;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The whole way somewhere, planned before he sets off, the way a player knows his world: over the land (round cliffs, trees,
 * lava, across water) in legs his walker takes one at a time; into his mine by its way in and down its rows when the spot is
 * down his mine, and back out the same way. A GoTo farther than his walker plans, or one that goes between the surface and his
 * mine, becomes those legs. A leg he can't walk: the rest of that route dropped and the walk planned again round it (however many times: a count that handed a 47-block Nether walk to his 28-block walker was a lock, 13:05 11-05).
 * Land not loaded yet: planned up to its edge, then planned again from there.
 */
public final class Route {
    private Route() {}

    /** Farther than this across (blocks) and the walk gets a route; nearer, his walker plans it itself. */
    public static final int FAR = 24;
    private static final int LEG = 10; // blocks a surface leg covers
    private static final int BUDGET = 60000; // columns looked at per surface plan

    /** A route he's queued: its end, its legs (cells), the GoTos it queued in order (by identity), its end's GoTo, how far along it he is. */
    private static final class Active {
        final BlockPos target; final double within; final Set<BlockPos> legs; final List<Task> order; final Task dest; final boolean destIsLeg; final int at; final Map<Task, Integer> idx = new java.util.IdentityHashMap<>();
        int progress = -1; // the last leg he's passed (on this route: only while he walks it)
        int onSince; boolean off; // when he (re)joined it: his trail counts from then; off: another walk is running in its place
        Active(BlockPos target, double within, Set<BlockPos> legs, List<Task> order, boolean destIsLeg, int at) { this.target = target; this.within = within; this.legs = legs; this.order = order; this.dest = order.get(order.size() - 1); this.destIsLeg = destIsLeg; this.at = at; this.onSince = at; for (int i = 0; i < order.size(); i++) idx.put(order.get(i), i); }
        int indexOf(Task t) { Integer i = idx.get(t); return i == null ? -1 : i; }
        int legIndex(BlockPos p) { for (int i = 0; i < order.size(); i++) if (order.get(i) instanceof Task.GoTo go && go.pos().equals(p)) return i; return -1; }
    }
    private static final Map<UUID, Active> active = new HashMap<>(); // the latest
    private static final Map<UUID, List<Active>> routes = new HashMap<>(); // every route whose end is still queued (or walked), oldest first
    private static final Map<UUID, java.util.LinkedHashMap<BlockPos, Integer>> trail = new HashMap<>(); // the cells he's walked through lately (the last 4000), when
    // His trail is his own way there and back: kept per dimension through a portal and across a relaunch (live 03:09 and 03:33 12-12 World 19: 470 blocks bored and bridged out to the warped forest, the trail gone at a relaunch and at each crossing, "his trail (1770 cells) comes within 291 of the goal", home by a new tunnel at half a block a second and every trip out the same again; stage 2116)
    private static final Map<UUID, Map<String, List<BlockPos>>> parked = new HashMap<>(); // his trails in the dimensions he isn't in, oldest cell first
    private static final Map<UUID, String> trailDim = new HashMap<>(); // the dimension the trail in hand is of
    private static final int OLD = 1000000; // (a kept trail's cells are stamped this long ago, in their order: his way on record, never "the last minutes" a drowning escape or a way-in check asks for)
    private static String dimKey(ClaudeEntity g) { return g.level().dimension().location().toString(); }
    private static java.util.LinkedHashMap<BlockPos, Integer> newTrail() { return new java.util.LinkedHashMap<>(512, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<BlockPos, Integer> e) { return size() > 4000; } }; }
    private static List<BlockPos> inOrder(java.util.LinkedHashMap<BlockPos, Integer> m) { List<Map.Entry<BlockPos, Integer>> es = new ArrayList<>(m.entrySet()); es.sort(Map.Entry.comparingByValue()); List<BlockPos> out = new ArrayList<>(es.size()); for (var e : es) out.add(e.getKey()); return out; }
    private static java.util.LinkedHashMap<BlockPos, Integer> restamped(ClaudeEntity g, List<BlockPos> cells) { var m = newTrail(); int n = cells.size(); for (int i = 0; i < n; i++) m.put(cells.get(i), g.tickCount - OLD - (n - i)); return m; }
    /** Through a portal (or any move to another dimension): the trail he walked there is kept, the one he walked here before is his again. */
    public static void changedDimension(ClaudeEntity g) {
        String to = dimKey(g), from = trailDim.put(g.getUUID(), to); if (to.equals(from)) return;
        var by = parked.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); var cur = trail.remove(g.getUUID()); near.remove(g.getUUID());
        if (cur != null && from != null && !cur.isEmpty()) by.put(from, inOrder(cur));
        List<BlockPos> back = by.remove(to); if (back != null && !back.isEmpty()) trail.put(g.getUUID(), restamped(g, back));
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] into {}: his trail in {} kept ({} cells), his trail here from before {} cells (Route.changedDimension)", to, from, cur == null ? 0 : cur.size(), back == null ? 0 : back.size());
    }
    public static net.minecraft.nbt.CompoundTag save(ClaudeEntity g) {
        var tag = new net.minecraft.nbt.CompoundTag(); Map<String, List<BlockPos>> all = new HashMap<>(parked.getOrDefault(g.getUUID(), Map.of()));
        var cur = trail.get(g.getUUID()); if (cur != null && !cur.isEmpty()) all.put(trailDim.getOrDefault(g.getUUID(), dimKey(g)), inOrder(cur));
        for (var e : all.entrySet()) tag.putLongArray(e.getKey(), e.getValue().stream().mapToLong(BlockPos::asLong).toArray());
        return tag;
    }
    public static void load(ClaudeEntity g, net.minecraft.nbt.CompoundTag tag) {
        String here = dimKey(g); var by = parked.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); int n = 0;
        for (String k : tag.getAllKeys()) { List<BlockPos> cells = new ArrayList<>(); for (long l : tag.getLongArray(k)) cells.add(BlockPos.of(l)); if (cells.isEmpty()) continue; n += cells.size();
            var cur = trail.get(g.getUUID());
            if (k.equals(here)) { if (cur == null || cur.isEmpty()) { trail.put(g.getUUID(), restamped(g, cells)); trailDim.put(g.getUUID(), here); } } // (memory still in hand: a reload in the same run never rewinds it)
            else by.putIfAbsent(k, cells); }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} trail cell(s) in {} dimension(s) from his saved state (Route.load)", n, tag.getAllKeys().size());
    }
    /** Every tick he's on a job: the cell he's in, on his trail (a leg of a route he walked through, whatever walk took him there, is passed). */
    public static void step(ClaudeEntity g) {
        { String d = dimKey(g), was = trailDim.get(g.getUUID()); if (was == null) trailDim.put(g.getUUID(), d); else if (!was.equals(d)) changedDimension(g); }
        var m = trail.computeIfAbsent(g.getUUID(), k -> newTrail());
        BlockPos p = g.blockPosition().immutable();
        boolean wet = g.isInWater() || !g.level().getFluidState(p).isEmpty() || g.onClimbable(); // (water cells stay: the drowning escape swims back along them; ladders and vines too)
        if (!wet && g.onGround()) { BlockPos on = g.getOnPos(); if (g.level().getBlockState(p.below()).getCollisionShape(g.level(), p.below()).isEmpty() && g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty() && !g.level().getBlockState(on).getCollisionShape(g.level(), on).isEmpty()) p = on.above().immutable(); } // (on a ledge's edge his cell is already over the drop: the cell over the block holding him)
        else if (!wet) { // in the air (a jump, a drop): the cell he lands in, never the one he passes over (the way back built a pillar up to it and took it down a tick later: live 17:07:46 11-08, audit 6, stage 1206); water cells stay, the drowning escape swims back along them
            var lv = g.level(); BlockPos q = null;
            for (int d = 0; d <= 2 && q == null; d++) { BlockPos c = p.below(d); if (lv.getBlockState(c).getCollisionShape(lv, c).isEmpty() && !lv.getBlockState(c.below()).getCollisionShape(lv, c.below()).isEmpty()) q = c.immutable(); }
            if (q == null) return; p = q; }
        if (m.put(p, g.tickCount) == null) { // a new cell: the 4-block sections his window of 6 touches are ground he's stood by, known from now on (the window round him only, forgotten a step later, flipped his Nether route 12 times in 70 s, live 11:38)
            var n = near.computeIfAbsent(g.getUUID(), k -> new java.util.LinkedHashMap<>(512, 0.75f, false) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Boolean> e) { return size() > 60000; } });
            // shortcut: 4-block grain, so up to 9 out rather than 6; finer only if the extra reach ever plans him wrong
            for (int sx = (p.getX() - 6) >> 2; sx <= (p.getX() + 6) >> 2; sx++)
                for (int sy = (p.getY() - 6) >> 2; sy <= (p.getY() + 6) >> 2; sy++)
                    for (int sz = (p.getZ() - 6) >> 2; sz <= (p.getZ() + 6) >> 2; sz++) n.put(BlockPos.asLong(sx, sy, sz), Boolean.TRUE);
        }
    }
    private static final Map<UUID, java.util.LinkedHashMap<Long, Boolean>> near = new HashMap<>(); // 4-block sections he's stood within 6 of (the last 60000)
    /** A cell in a 4-block section he's stood within 6 of, in this dimension. */
    public static boolean stoodBy(ClaudeEntity g, int x, int y, int z) { var n = near.get(g.getUUID()); return n != null && n.containsKey(BlockPos.asLong(x >> 2, y >> 2, z >> 2)); }
    /** The cells he passed in the last {@code ticks}, newest first: the way he came (the drowning escape swims back along it). */
    public static boolean walked(ClaudeEntity g, BlockPos p) { var m = trail.get(g.getUUID()); return m != null && m.containsKey(p); }
    public static void trailForTest(ClaudeEntity g, int[][] rows) { var m = new java.util.LinkedHashMap<BlockPos, Integer>(512, 0.75f, true); for (int[] r : rows) m.put(new BlockPos(r[1], r[2], r[3]), g.tickCount + r[0]); trail.put(g.getUUID(), m); } // (tests: a live trail, {ticks before now, x, y, z})
    /** His trail in {@code dim} ("minecraft:the_nether"), oldest cell first: the one in hand or the one kept from his last time there (TripPlan's legs over his own way). */
    public static List<BlockPos> trailIn(ClaudeEntity g, String dim) { if (dim.equals(trailDim.getOrDefault(g.getUUID(), dimKey(g)))) { var m = trail.get(g.getUUID()); return m == null ? List.of() : inOrder(m); } var by = parked.get(g.getUUID()); List<BlockPos> l = by == null ? null : by.get(dim); return l == null ? List.of() : l; }
    public static void parkForTest(ClaudeEntity g, String dim, List<BlockPos> cells) { parked.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).put(dim, new ArrayList<>(cells)); }
    public static void forgetTrail(ClaudeEntity g) { trail.remove(g.getUUID()); near.remove(g.getUUID()); parked.remove(g.getUUID()); trailDim.remove(g.getUUID()); } // (no trail at all, in any dimension: the tests' clean slate)
    /**
     * The way back to the first cell of his trail that is {@code goal}, as the fewest steps over the cells he stood on (each a step
     * from the next: the 26 round it), not the order he walked them: ground he went round and round walks back as the one way
     * through it, and the walking of a try that was cut short never makes the next try longer (World 21 05:02-05:17 12-14: for a
     * chest 65-75 off, "back along his trail ... (676 steps)", then 854, 1088, 1186, the queue at 258 and 322; stage 2379).
     * Newest first, as {@link #wayBack}; with no goal on the trail, the trail as it was.
     */
    public static List<BlockPos> shortcut(ClaudeEntity g, List<BlockPos> back, java.util.function.Predicate<BlockPos> goal) { return shortcut(g, back, goal, q -> false); }
    /** Lava in or beside a cell, feet or head (it may have run there since he passed, D2D 12:17): no step of a way back. */
    public static boolean nearLava(net.minecraft.world.level.Level lv, BlockPos q) {
        for (BlockPos c0 : new BlockPos[] {q, q.above()}) { if (lv.getFluidState(c0).is(net.minecraft.tags.FluidTags.LAVA)) return true; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (lv.getFluidState(c0.relative(d)).is(net.minecraft.tags.FluidTags.LAVA)) return true; }
        return false;
    }
    /** As {@link #shortcut(ClaudeEntity, List, java.util.function.Predicate)}, never by a cell {@code avoid} holds (lava by it), his own first cell aside; an empty list when no way over his trail reaches {@code goal}: the walker's way out (WorkGoal.wayOut) and his way back into his mine (ClaudeLife.bpWalkTo) read his trail the one way (World 21 05:01: one said "none joins the open sky", the other walked it 676 steps). */
    public static List<BlockPos> shortcut(ClaudeEntity g, List<BlockPos> back, java.util.function.Predicate<BlockPos> goal, java.util.function.Predicate<BlockPos> avoid) {
        if (back.isEmpty()) return back; BlockPos start = back.get(0).immutable();
        List<BlockPos> w = overTrail(g, g.level(), back, p -> p.equals(start), goal, avoid); return w == null ? new ArrayList<>() : w; // (no way over his trail to it: empty)
    }
    /** The last {@link #overTrail}: the cells of his trail it reached, and the blocks its way puts back to climb where his trail can't be walked up. */
    public static int overSeen, overPuts;
    /**
     * His trail read as a way: the one reading his ways out of the ground (WaysOut), the walker's way out (WorkGoal.wayOut) and his way
     * back into his mine (ClaudeLife.bpWalkTo) all go by. From a cell of it that is {@code start} to the first that is {@code end}, the
     * cheapest: each step one of the 26 cells of it round a cell, or the next cell of it as he walked it (4 across: a gap it didn't keep),
     * never onto a cell {@code avoid} holds or across what shuts it now (TripPlan.stillOpen). A climb his trail can't be walked up (2 or
     * more, or straight up its own column: a fall or a dig down he took) is a pillar, a block put back for each, ways.pillar_s apiece and
     * only with the blocks on him; a drop is a drop. Run s1-d20bed26-1 08:27:19-32: the column his tidy had just emptied, the walker's way
     * out "back out the way he came ~33 s (73 cells)", WaysOut "no way up over his trail" 13 s later; the shaft it took instead ran into an
     * aquifer, 4 min (stage 2835). Null: none.
     */
    public static List<BlockPos> overTrail(ClaudeEntity g, net.minecraft.world.level.Level lv, List<BlockPos> trail, java.util.function.Predicate<BlockPos> start, java.util.function.Predicate<BlockPos> end, java.util.function.Predicate<BlockPos> avoid) {
        Map<BlockPos, Integer> idx = new HashMap<>(); for (int i = 0; i < trail.size(); i++) idx.put(trail.get(i).immutable(), i);
        int have = ActionPath.moveBlocks(g); double cellS = com.claudemod.entity.life.Weights.w("ways.trail_cell_s", 0.25), putS = com.claudemod.entity.life.Weights.w("ways.pillar_s", 0.5), dropS = com.claudemod.entity.life.Weights.w("ways.drop_s", 3);
        Map<BlockPos, double[]> best = new HashMap<>(); Map<BlockPos, BlockPos> prev = new HashMap<>(); PriorityQueue<Object[]> q = new PriorityQueue<>(java.util.Comparator.comparingDouble(o -> (double) o[1]));
        for (BlockPos p : trail) if (start.test(p)) { BlockPos s0 = p.immutable(); best.put(s0, new double[] {0, 0}); prev.put(s0, s0); q.add(new Object[] {s0, 0.0}); }
        while (!q.isEmpty()) { Object[] o = q.poll(); BlockPos p = (BlockPos) o[0]; double[] bp = best.get(p); if ((double) o[1] > bp[0]) continue;
            if (end.test(p)) { List<BlockPos> out = new ArrayList<>(); for (BlockPos c = p; ; c = prev.get(c)) { out.add(c); if (c.equals(prev.get(c))) break; } java.util.Collections.reverse(out); overSeen = best.size(); overPuts = (int) bp[1]; return out; }
            int i = idx.get(p); List<BlockPos> to = new ArrayList<>();
            for (BlockPos n : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) if (idx.containsKey(n) && !n.equals(p)) to.add(n.immutable());
            for (int j : new int[] {i - 1, i + 1}) if (j >= 0 && j < trail.size()) { BlockPos n = trail.get(j).immutable(); if (Math.max(Math.abs(n.getX() - p.getX()), Math.abs(n.getZ() - p.getZ())) <= 4) to.add(n); } // (the next cell back or on as he walked it: a gap in his trail, a climb or a drop it didn't keep)
            for (BlockPos n : to) { if (avoid.test(n) || !com.claudemod.entity.life.TripPlan.stillOpen(g, p, n)) continue;
                int puts = climbPuts(lv, p, n); if (bp[1] + puts > have) continue;
                double s = bp[0] + (p.getY() - n.getY() > 3 ? dropS : Math.sqrt(p.distSqr(n)) * cellS) + puts * putS;
                double[] bn = best.get(n); if (bn == null || s < bn[0]) { best.put(n, new double[] {s, bp[1] + puts}); prev.put(n, p); q.add(new Object[] {n, s}); } } }
        overSeen = best.size(); overPuts = 0; return null;
    }
    /** The blocks a step up his trail from {@code p} to {@code n} puts back: none for a walk, a jump (up 1 across), a swim or a ladder; straight up its own column one a block; up 2 or more across all but the last. */
    public static int climbPuts(net.minecraft.world.level.Level lv, BlockPos p, BlockPos n) {
        int dy = n.getY() - p.getY(); if (dy <= 0) return 0;
        if (lv != null && lv.isLoaded(n) && (!lv.getFluidState(n).isEmpty() || !lv.getFluidState(p).isEmpty() || lv.getBlockState(n).is(BlockTags.CLIMBABLE) || lv.getBlockState(p).is(BlockTags.CLIMBABLE))) return 0;
        return n.getX() == p.getX() && n.getZ() == p.getZ() ? dy : dy - 1;
    }
    public static List<BlockPos> wayBack(ClaudeEntity g, int ticks) {
        List<BlockPos> out = new ArrayList<>(); var m = trail.get(g.getUUID()); if (m == null) return out;
        List<Map.Entry<BlockPos, Integer>> es = new ArrayList<>(); for (var e : m.entrySet()) if (g.tickCount - e.getValue() <= ticks && e.getValue() <= g.tickCount) es.add(e); // (entrySet, never get: the map is access-ordered, oldest visit first)
        es.sort(Map.Entry.comparingByValue()); for (var e : es) out.add(e.getKey()); // (by the tick he stood there, not the map's order: any read of a cell (Route.alongRoutes, walked) moved it to the newest end and the way back started there; stage 643)
        java.util.Collections.reverse(out); return out;
    }
    private static boolean live(ClaudeEntity g, Active r) { if (g.currentTask == r.dest) return true; for (Task q : g.tasks) if (q == r.dest) return true; return false; }
    /** expand's answer "his walker takes it as it is". */
    public static boolean walkerTakes(List<Task> legs) { return legs == MARK; }
    /** A walk one of his routes queued (its own copy). */
    public static boolean owns(ClaudeEntity g, Task t) { List<Active> rs = routes.get(g.getUUID()); if (rs == null || t == null) return false; for (Active r : rs) if (r.indexOf(t) >= 0) return true; return false; }

    /** {@code t} is the end of a route of his that stopped short: planned again from the leg before it, so that leg is stood on, never run through (stage 2134). */
    public static boolean plannedAgainAfter(ClaudeEntity g, Task t) { List<Active> rs = routes.get(g.getUUID()); if (rs == null || t == null) return false; for (Active r : rs) if (r.dest == t && !r.destIsLeg) return true; return false; }
    /** A route that stopped short at {@code legs}, as finish queues it (stages). */
    public static List<Task> finishForTest(ClaudeEntity g, BlockPos to, double within, List<BlockPos> legs) { List<Double> slack = new ArrayList<>(); for (BlockPos p : legs) slack.add(1.5); return finish(g, to, within, new ArrayList<>(legs), slack, true, "a stage's route that stopped short"); }
    /** A leg of the route he's on (never expanded again). */
    public static boolean isLeg(ClaudeEntity g, BlockPos p) { List<Active> rs = routes.get(g.getUUID()); if (rs != null) for (Active r : rs) if (r.legs.contains(p) && live(g, r)) return true; return false; }

    /** A leg he couldn't walk: the rest of the route dropped, and the walk to its end planned again round the failed spot. */
    public static void legFailed(ClaudeEntity g, BlockPos p) {
        Active a = active.get(g.getUUID()); if (a == null || !a.legs.contains(p)) return;
        boolean still = g.tasks.stream().anyMatch(t -> t instanceof Task.GoTo go && (a.legs.contains(go.pos()) || go.pos().equals(a.target)));
        if (!still && !p.equals(a.target)) { active.remove(g.getUUID()); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] leg {} failed after the route to {} was dropped: not planned again", p.toShortString(), a.target.toShortString()); return; }
        int before = g.tasks.size();
        g.tasks.removeIf(t -> t instanceof Task.GoTo go && a.legs.contains(go.pos()));
        active.remove(g.getUUID());
        g.tasks.addFirst(new Task.GoTo(a.target, a.within));
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] leg {} failed: {} legs dropped, planning the way to {} again round it", p.toShortString(), before - g.tasks.size() + 1, a.target.toShortString());
    }

    /**
     * The legs for a walk to {@code to}, or null when his walker takes it as it is (near, or nothing a route adds: a cave off his
     * mine, a spot under the ground away from his mine).
     */
    public static List<Task> expand(ClaudeEntity g, ServerLevel level, BlockPos to, double within) {
        { List<Task> seen = alongRoutes(g, to); if (seen != null) return seen == MARK ? null : seen; } // (dropped: empty; his walker's: null; back on a route after other walks: the walk to its end, planned again from here) // (a leg behind him: dropped; a leg ahead of him: his walker's)
        BlockPos me = g.blockPosition();
        if (level.dimensionType().hasCeiling() && walledIn(g, level)) { // walled in with a mob on him: the walk waits in his cover, never planned out through his own walls each second (Day to Day: hoglins about, explore warped_forest re-planned every second, each leg failing at once)
            net.minecraft.world.entity.Mob on = null; for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(16), m0 -> m0.isAlive() && m0.getTarget() == g && m0.distanceTo(g) >= 2.5 && !(m0 instanceof net.minecraft.world.entity.monster.Blaze))) on = m; /* (a blaze keeps to its spawner: waiting never sees it go, the fight or the run is FortressFight's; live 06:53-06:56+ 11-12 walled in 180 s at full health by a spawner, stage 1598) */ // (a mob at his cell isn't kept off by his walls: no cover from it, live 09:53-10:31 11-05 40 min 'Skeleton 0 off', stage 671)
            if (on != null) { long now = level.getGameTime(); Long said = coverSaid.get(g.getUUID());
                if (said == null || now - said > 200 || now < said) { coverSaid.put(g.getUUID(), now); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {}: walled in at {} with the {} {} off on him: waiting in cover, the walk after (Route.expand)", to.toShortString(), me.toShortString(), on.getType().getDescription().getString(), (int) on.distanceTo(g)); }
                return new ArrayList<>(List.of(new Task.Wait(40, false), new Task.GoTo(to, within))); }
        }
        BlockPos toDeck0 = level.dimensionType().hasCeiling() ? FortressEnds.deckNear(level, to) : null;
        boolean intoFortress0 = toDeck0 != null && toDeck0.distSqr(to) <= 4 * 4 && !com.claudemod.entity.life.FortressScout.onFortress(g) && me.distSqr(to) > 4 * 4;
        FortressEnds.Door door0 = intoFortress0 ? FortressEnds.highwayDoor(g, level, toDeck0) : null; // (his highway's doorway in, when it has one, stays the way in: the user 20:10 11-07)
        if (intoFortress0 && Math.hypot(to.getX() - me.getX(), to.getZ() - me.getZ()) <= FAR) { /* his highway's doorway priced with the open ends, never a pass on his own few steps (D2D death 09:37:20 11-12: 5 blocks onto the deck sent 50 west by the doorway at 242,60,509, past the wither skeletons that killed him; stage 1619) */ // a few blocks onto its deck: his own way when it keeps every brick standing (his planner never digs a structure's blocks) and beats the way round by an open end; the user's rule is his tunnels joining the ends (D2D 141425-12, live 14:09-14:13 11-11: 4 off the deck, sent round by the end at 312,65,511, which doesn't join it: off its lip 4 down, 5 times)
            var plain = ActionPath.plan(g, level, me, to, Math.max(within, 1.0), false, 3000, ActionPath.Mode.MAY_DIG, g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK), g.tickCount);
            if (plain != null) { double own = plain.walks() + com.claudemod.entity.life.Weights.w("route.dig_in_steps", 3) * (plain.digs() + plain.puts()), round = Double.MAX_VALUE;
                for (FortressEnds.End e : FortressEnds.entries(g, level, me, to)) round = Math.min(round, Math.sqrt(me.distSqr(e.outside())) + Math.sqrt(e.deck().distSqr(to)));
                if (door0 != null && door0.end().deck().distSqr(toDeck0) <= Math.pow(com.claudemod.entity.life.Weights.w("fortress.door_reach", 64), 2)) round = Math.min(round, Math.sqrt(me.distSqr(door0.end().outside())) + Math.sqrt(door0.end().deck().distSqr(to)));
                if (own < round) { intoFortress0 = false; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off, onto the fortress's deck): his own way ~{} ({} walks, {} digs, {} put down, no brick of it broken) beats round by an open end or his doorway ~{}: his walker's (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), (int) own, plain.walks(), plain.digs(), plain.puts(), round == Double.MAX_VALUE ? "none" : String.valueOf((int) round)); } }
        } // (into a fortress from off it, near or far: by its open end, the user's rule; a walk he plans himself would cut through its side)
        if (level.dimensionType().hasCeiling() && (Math.hypot(to.getX() - me.getX(), to.getZ() - me.getZ()) > FAR || intoFortress0)) { // the Nether: no sky, so none of the land plans below; the long way over columns (NetherRoute), its legs his walker plans in full
            BlockPos from = me, aim = to; List<BlockPos> pre = new ArrayList<>(), post = new ArrayList<>(); String via = ""; // (a fortress joined at its bridges' open ends, never through a side: the user, 2026-11-01)
            BlockPos toDeck = toDeck0; boolean intoFortress = toDeck != null && toDeck.distSqr(to) <= 4 * 4;
            boolean onFortress = com.claudemod.entity.life.FortressScout.onFortress(g);
            if (onFortress != intoFortress) com.claudemod.entity.life.FarSight.lookAllRound(g, level); // (a look round first: the fortress's ends count once seen)
            if (onFortress && !intoFortress) { FortressEnds.End ex = FortressEnds.exit(g, level, me, to);
                if (ex != null && ex.outside().distSqr(to) < me.distSqr(to)) { pre.add(ex.deck()); pre.add(ex.outside()); from = ex.outside(); via = "out by the fortress's open end at " + ex.deck().toShortString() + " (" + ex.out().getName() + "), then "; } }
            NetherRoute.Plan np = null; boolean planned = false; FortressEnds.Door doorCut = null;
            FortressEnds.Door door = !onFortress && intoFortress ? FortressEnds.highwayDoor(g, level, toDeck) : null; // his highway to its doorway first: the way he paths to this fortress (the user 20:10 11-07), the open ends only when there's none or no way along it
            if (door != null && door.end().deck().distSqr(toDeck) <= Math.pow(com.claudemod.entity.life.Weights.w("fortress.door_reach", 64), 2)) {
                NetherRoute.Plan p = me.distSqr(door.end().outside()) <= 6 * 6 ? new NetherRoute.Plan(List.of(), false, 0, 0, 0, 0, 0, 0) : NetherRoute.plan(g, level, me, door.end().outside()); if (p == NetherRoute.PENDING) return PENDING;
                if (p != null) { planned = true; np = p; FortressEnds.picked = door.end(); doorCut = door; aim = door.end().outside(); post.add(door.end().outside()); post.add(door.end().deck());
                    via = "along his highway to its doorway into the fortress at " + door.end().deck().toShortString() + (door.bricks().isEmpty() ? " (open)" : " (" + door.bricks().size() + " brick(s) to cut, 3 tall)") + ", in; ";
                } else com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {}: his highway's doorway at {} has no way to it from here: by the fortress's open ends (Route.expand)", to.toShortString(), door.end().deck().toShortString());
            }
            if (!planned && !onFortress && intoFortress) { FortressEnds.End en = null; double bs = Double.MAX_VALUE; StringBuilder priced = new StringBuilder();
                List<FortressEnds.End> ends = FortressEnds.entries(g, level, me, to); StringBuilder among = new StringBuilder(); FortressEnds.End keptE = null; double keptS = 0; NetherRoute.Plan keptP = null; for (FortressEnds.End e : ends) among.append(e.out().getName());
                for (FortressEnds.End e : ends) { // (each end by its planned way there and the walk along the deck: a player takes the end his way reaches soonest, not the one nearest as the crow flies)
                    NetherRoute.Plan p = me.distSqr(e.outside()) <= 6 * 6 ? new NetherRoute.Plan(List.of(), false, 0, 0, 0, 0, 0, 0) : NetherRoute.plan(g, level, me, e.outside()); if (p == NetherRoute.PENDING) return PENDING;
                    if (p == null) { priced.append(" ").append(e.out().getName()).append(" no way;"); continue; }
                    double s = p.seconds() + Math.sqrt(e.deck().distSqr(toDeck)) * com.claudemod.entity.life.Weights.w("fortress.deck_s_per_block", 0.25) + (p.partial() ? com.claudemod.entity.life.Weights.w("fortress.partial_way_s", 30) : 0);
                    priced.append(" ").append(e.out().getName()).append(" at ").append(e.deck().toShortString()).append(" ~").append((int) s).append(" s;");
                    if (s < bs) { bs = s; en = e; np = p; }
                    if (FortressEnds.picked != null && e.deck().equals(FortressEnds.picked.deck())) { keptE = e; keptS = s; keptP = p; } }
                // the end he's making for holds unless another is clearly sooner (D2D 17:40 11-07: re-planned from each cell of the blaze hunt's short walks, the pick flipped 273,60,497 -> 298,65,503 -> 309,58,506 on a few seconds' swing)
                if (keptE != null && keptE != en && keptS - bs < com.claudemod.entity.life.Weights.w("fortress.end_switch_s", 15)) { priced.append(" kept the end he was making for (the other ").append((int) (keptS - bs)).append(" s sooner);"); en = keptE; np = keptP; bs = keptS; }
                if (en != null) { planned = true; FortressEnds.pickedAmong = among.toString(); FortressEnds.picked = en; aim = en.outside(); post.add(en.outside()); post.add(en.deck()); via = "to the fortress's open end at " + en.deck().toShortString() + " (from the " + en.out().getName() + "; ends priced:" + priced + "), in along it; "; } }
            if (!via.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {}: {}{} (FortressEnds)", to.toShortString(), via, doorCut != null ? "his own doorway, never another way through its side" : "never through its side");
            if (!planned) np = from.distSqr(aim) <= 6 * 6 ? new NetherRoute.Plan(List.of(), false, 0, 0, 0, 0, 0, 0) : NetherRoute.plan(g, level, from, aim);
            if (np == NetherRoute.PENDING) return PENDING; // (his walk's Nether search still being made, a slice a tick: WorkGoal asks again next tick)
            if (np == null) return null;
            List<BlockPos> nl = new ArrayList<>(pre); nl.addAll(np.legs()); if (!np.partial()) nl.addAll(post);
            List<Double> ns = new ArrayList<>(); for (int i = 0; i < nl.size(); i++) ns.add(post.contains(nl.get(i)) || pre.contains(nl.get(i)) ? 0.9 : 1.5);
            if (doorCut != null && !np.partial() && !doorCut.bricks().isEmpty()) { // the doorway cut on the way: the bricks before the walk in (his own way in, kept open after)
                List<Task> out0 = finish(g, to, within, nl, ns, false, via + "across the Nether (" + (int) np.seconds() + " s)");
                int at = -1; for (int i = 0; i < out0.size(); i++) if (out0.get(i) instanceof Task.GoTo go && go.pos().equals(doorCut.end().deck())) { at = i; break; }
                List<Task> cut = new ArrayList<>(); for (BlockPos q : doorCut.bricks()) cut.add(new Task.Break(q));
                if (at >= 0) out0.addAll(at, cut); else out0.addAll(cut);
                return out0;
            }
            return finish(g, to, within, nl, ns, np.partial(), via + "across the Nether (" + (int) np.seconds() + " s: " + np.digs() + " dug, " + np.puts() + " put down, " + np.climb() + " up" + (np.partial() ? "; as far as the loaded land goes, planned again from there" : "") + ")");
        }
        MineBlueprint b = g.blueprint; boolean mine = b != null && !b.isEmpty();
        int meNook = -1, toNook = -1; // a nook's pocket (his nooks, the one being moved) hangs off its mouth row: in his mine, never "on the land" (from the old pocket under the grass: out by his door and round, 12 legs for 8 blocks)
        if (mine) { meNook = com.claudemod.director.ClaudeLife.nookRowAt(g, b, me); if (meNook < 0) meNook = com.claudemod.director.ClaudeLife.nookRowAt(g, b, me.above()); toNook = com.claudemod.director.ClaudeLife.nookRowAt(g, b, to); if (toNook < 0) toNook = com.claudemod.director.ClaudeLife.nookRowAt(g, b, to.above()); }
        boolean meIn = mine && (b.isWalk(me) || b.isWalk(me.above()) || b.isWalk(me.below()) || meNook >= 0)
                && !(me.distSqr(b.outside()) <= 9 || me.distSqr(b.entrance) <= 9); // at his mine's door he's out already: "up the rows and out" from there replanned to the same door, forever (starving at -20, 66, 76)
        boolean toIn = mine && (b.isWalk(to) || b.isWalk(to.above()) || b.isWalk(to.below()) || toNook >= 0 || under(g, level, to) && near(b, to, 16));
        if (mine && !toIn && under(g, level, to) && me.distSqr(to) > FAR * FAR) toIn = ownWayIn(g, level, b, to, within);
        if (toIn && !meIn && !(b.isWalk(to) || b.isWalk(to.above()) || b.isWalk(to.below()) || toNook >= 0)) { // in his mine only by being under cover near it (a cave off it, or a spot by the lake under an overhang): his walker's when a plain walk gets there, not the way in by the door (World 17 17:22-18:22: his furnace 3 off by the lake, "26 legs, over the land to his mine, in, down its rows", the walker back up and out, 58 times)
            var plain = ActionPath.plan(g, level, me, to, Math.max(within, 1.0), false, 3000, ActionPath.Mode.MAY_DIG, g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK), g.tickCount, java.util.List.of(), ActionPath.lineWeight(level, me, to)); // (MAY_DIG: a block of sand in the way is a dig, not the way round by his door; greedy as his walker plans it: a way that is mostly digging ran the plain search out, "no way of his own from here", in by his door ~867 for a chest 84 off, D2D review 202949-93)
            double door = Math.sqrt(me.distSqr(b.entrance)) + Math.sqrt(b.entrance.distSqr(to)), own = plain == null ? -1 : plain.walks() + com.claudemod.entity.life.Weights.w("route.dig_in_steps", 3) * plain.digs(); // (the door's way at its shortest, against his own: a dug block ~3 steps)
            double line = plain == null ? lineOwn(level, me, to) : -1;
            if (plain == null && line < door) { toIn = false; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover near his mine, the search ran out on his own way; by the straight line it's ~{} against in by his door ~{}: the walker takes it (its plan runs over several ticks) (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), (int) line, (int) door); }
            else if (plain != null && own < door) { toIn = false; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover near his mine, his own way (the walker's) ~{} ({} walks, {} digs) beats in by his door ~{}: the walker takes it (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), (int) own, plain.walks(), plain.digs(), (int) door); }
            else com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover near his mine, {}: in by his door ~{} (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), plain == null ? "no way of his own found in time, the straight line ~" + (int) line + " longer still" : "his own way ~" + (int) own + " is longer", (int) door);
        }
        final int meRow = meNook >= 0 ? meNook : mine ? nearestRow(b, me) : -1, toRow = toNook >= 0 ? toNook : mine ? nearestRow(b, to) : -1; // (from or to a pocket: its mouth row)
        boolean meTop = !under(g, level, me) || mine && (me.distSqr(b.outside()) <= 9 || me.distSqr(b.entrance) <= 9); // at his mine's door he's out (as meIn says): the arch's roof over its steps is no cover to plan round (live 01:26:52 12-10: no legs from his door to the stronghold 1677 off, the walk written off; stage 1996)
        double across = Math.hypot(to.getX() - me.getX(), to.getZ() - me.getZ());
        List<BlockPos> legs = new ArrayList<>(); List<Double> slack = new ArrayList<>(); List<BlockPos> takeUp = new ArrayList<>(); List<Task.Boat> boats = new ArrayList<>(); List<BlockPos> ownDown;
        String why;
        if (toIn && !meIn) { // down his mine from outside it: over the land to its way in, in, down the rows
            if (!meTop) return null; // (in a cave off his mine: his walker)
            BlockPos out = b.outside();
            double off = Math.hypot(out.getX() - me.getX(), out.getZ() - me.getZ()); String land = "over the land";
            if (off > 4 || Math.abs(out.getY() - me.getY()) > 1) { // (under his door, down the cave beside it, is not at it: 5 below it at -18, 62, -29 the walker stalled at the foot of the wall, 04:52)
                Surface s = surface(g, level, me, out);
                if (s == null && off > FAR) return null;
                if (s == null && Math.abs(out.getY() - me.getY()) > 1 && off <= 24) { // (the climb to his door: planned here, steps cut or blocks put down, not handed to his walker, which turned a 5-up wall down at once 38 times in 5 min, World 15 16:09)
                    var inv = g.inventory; net.minecraft.world.item.Item scaff = inv.count(x -> x.is(net.minecraft.world.item.Items.COBBLESTONE)) > 0 ? net.minecraft.world.item.Items.COBBLESTONE : inv.count(x -> x.is(net.minecraft.world.item.Items.COBBLED_DEEPSLATE)) > 0 ? net.minecraft.world.item.Items.COBBLED_DEEPSLATE : inv.count(x -> x.is(net.minecraft.world.item.Items.DIRT)) > 0 ? net.minecraft.world.item.Items.DIRT : null;
                    var climb = ActionPath.plan(g, level, me, out, 1.5, scaff != null, 4000, ActionPath.Mode.MAY_DIG, g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK), g.tickCount);
                    if (climb != null) {
                        List<Task> up = new ArrayList<>(ActionPath.tasks(climb, me, scaff == null ? net.minecraft.world.item.Items.COBBLESTONE : scaff, out, 1.5, level));
                        up.add(new Task.GoTo(to, within)); // (from the door: in and down, planned again there)
                        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] no way over the land from {} to his mine's door at {} ({} up): the climb planned ({} digs, {} blocks put down, {} walks), then in (Route.expand)", me.toShortString(), out.toShortString(), out.getY() - me.getY(), climb.digs(), climb.puts(), climb.walks());
                        return up;
                    }
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] no way over the land from {} to his mine's door at {} ({} up), and no climb to plan either (blocks on him: {}): his walker's (Route.expand)", me.toShortString(), out.toShortString(), out.getY() - me.getY(), scaff == null ? "none" : "yes");
                }
                else if (s == null) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] no way over the land from {} to his mine's door at {} ({} below it): the legs to the door stay, the climb his walker's (Route.expand)", me.toShortString(), out.toShortString(), out.getY() - me.getY());
                else {
                    land = s.say(land); for (BlockPos p : s.legs) { legs.add(p); slack.add(1.5); } boats.addAll(s.boats);
                    if (s.partial) return withBoats(finish(g, to, within, legs, slack, true, "to his mine's way in (as far as the plan goes: planned again from there)"), boats, to, within);
                }
            }
            for (BlockPos q : b.wayInCells(false)) { // his own station standing in his way in (a temp furnace by the door): taken up on the way in, after the leg to the door
                BlockState qs = level.getBlockState(q);
                if (!(qs.is(Blocks.FURNACE) || qs.is(Blocks.CRAFTING_TABLE) || qs.is(Blocks.SMOKER) || qs.is(Blocks.BLAST_FURNACE))) continue;
                boolean his = g.myStations.contains(q) || g.tempStations.contains(q) || com.claudemod.entity.life.TempLedger.has(g, q);
                if (!his) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] a {} stands in his mine's way in at {}, not his: left, he walks round it (Route.expand)", qs.getBlock().getName().getString(), q.toShortString()); continue; }
                com.claudemod.director.ClaudeLife.takeUpStation(q); takeUp.add(q.immutable());
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] his own {} stands in his mine's way in at {}: taken up on the way in (Route.expand)", qs.getBlock().getName().getString(), q.toShortString());
            }
            legs.add(out); slack.add(1.5); legs.add(b.entrance); slack.add(0.8);
            if (flooded(level, b.routeFeet(0, toRow), "down")) return null;
            for (BlockPos p : b.walkCells(0, toRow)) { legs.add(p); slack.add(0.8); }
            why = land + " to his mine, in, down its rows";
        } else if (meIn && !toIn && (across > FAR || !under(g, level, to) && to.getY() - me.getY() > 3)) { // out of his mine to somewhere off it: up the rows, out, then over the land (planned from the door); a spot up on the open ground however near across: his stairs, the only way up (review 479: his portal 24 across, 49 up, the walker's way dead-ended on his mine's floor under it, 20 s)
            if (under(g, level, to)) { // an underground spot off his mine: his own way there (along his rows, through the rock) priced against up the rows, out by his door and over the land, as the way in is (review 83 11-10: a furnace 43 on through the rock from near his row's far end, "47 legs, up his mine's rows and out", the 380-block row walked back, a 40-block swim; stage 1476)
                var plain = ActionPath.plan(g, level, me, to, Math.max(within, 1.0), false, 3000, ActionPath.Mode.MAY_DIG, g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK), g.tickCount, java.util.List.of(), ActionPath.lineWeight(level, me, to)); // (greedy as his walker plans it: a way that is mostly digging runs the plain search out of its 500 ms)
                double door = 0; BlockPos at = me; for (BlockPos p : b.walkCells(meRow, 0)) { door += Math.sqrt(at.distSqr(p)); at = p; } door += Math.sqrt(at.distSqr(b.entrance)) + Math.sqrt(b.outside().distSqr(to)); double own = plain == null ? -1 : plain.walks() + com.claudemod.entity.life.Weights.w("route.dig_in_steps", 3) * plain.digs(); // (the door's way at its shortest: along the rows' stops to his door, then the line to it, the way down to it not counted)
                double line = plain == null ? lineOwn(level, me, to) : -1;
                if (plain == null && line < door) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover off his mine, the search ran out on his own way; by the straight line it's ~{} against up his rows and out by his door ~{}: his walker's (its plan runs over several ticks) (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), (int) line, (int) door); return null; }
                if (plain != null && own < door) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover off his mine, his own way ~{} ({} walks, {} digs) beats up his rows and out by his door ~{}: his walker's (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), (int) own, plain.walks(), plain.digs(), (int) door); return null; }
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): under cover off his mine, {}: up his rows and out by his door ~{} (Route.expand)", to.toShortString(), (int) Math.sqrt(me.distSqr(to)), plain == null ? "no way of his own found in time, the straight line ~" + (int) line + " longer still" : "his own way ~" + (int) own + " is longer", (int) door);
            }
            if (flooded(level, b.routeFeet(meRow, 0), "up")) return null;
            for (BlockPos p : b.walkCells(meRow, 0)) { legs.add(p); slack.add(0.8); }
            legs.add(b.entrance); slack.add(0.8); legs.add(b.outside()); slack.add(1.5);
            return finish(g, to, within, legs, slack, true, "up his mine's rows and out, then over the land");
        } else if (meIn && toIn && across > FAR) { // along his mine: its rows as they join
            if (flooded(level, b.routeFeet(meRow, toRow), "along")) return null;
            for (BlockPos p : b.walkCells(meRow, toRow)) { legs.add(p); slack.add(0.8); }
            why = meNook >= 0 || toNook >= 0 ? "along his mine's rows (from or to his nook's mouth row)" : "along his mine's rows";
        } else if (!meIn && !toIn && meTop && under(g, level, to) && (ownDown = WaysOut.downPays(g, level, me, to)) != null) { // his own way down into the ground to it, the way he went before (World 21: portal #7's caves from the cave mouth at 580,72,-240, taken 08:54 and 16:28 12-14; the grass over it is no way in)
            int on = -1; for (int i = 1; i < ownDown.size(); i++) { BlockPos c0 = ownDown.get(i); if (Math.abs(c0.getX() - me.getX()) <= 1 && Math.abs(c0.getZ() - me.getZ()) <= 1 && Math.abs(c0.getY() - me.getY()) <= 2) on = i; } // (on his own way down already: fallen in at its shaft, or standing in it; its mouth and the cells above him are passed)
            if (on > 0) { WaysOut.legs(ownDown.subList(on + 1, ownDown.size()), legs, slack); return withBoats(finish(g, to, within, legs, slack, true, "on his own way down already, beside " + ownDown.get(on).toShortString() + ", " + (ownDown.size() - on - 1) + " cells of its trail on from there"), boats, to, within); } // (rehearsal s1-d732 00:45:49: fallen 4 into his shaft past its mouth, the walk planned "over the land to his own way down at 578, 74, -243", the mouth above him; its made way dug 14 cells of hillside up to it; stage 2640)
            BlockPos mouth = ownDown.get(0);
            if (Math.hypot(mouth.getX() - me.getX(), mouth.getZ() - me.getZ()) > FAR) { Surface s = surface(g, level, me, mouth); if (s == null) return null;
                for (BlockPos p : s.legs) { legs.add(p); slack.add(1.5); } boats.addAll(s.boats);
                if (s.partial) return withBoats(finish(g, to, within, legs, slack, true, s.say("over the land") + " to his own way down at " + mouth.toShortString() + " (as far as the plan goes: planned again from there)"), boats, to, within); }
            legs.add(mouth); slack.add(1.5); WaysOut.legs(ownDown, legs, slack); why = "over the land to his own way down at " + mouth.toShortString() + ", " + ownDown.size() + " cells of his trail down to it";
        } else if (!meIn && !toIn && meTop && (across > FAR || g.inOwnBoat()) && (!under(g, level, to) || across > com.claudemod.entity.life.Weights.w("route.under_far", 96))) { // over the land (to a spot under the ground far off, a stronghold's bricks: to the ground over it, the last of the way down his walker's; live 02:25:26 12-10 "no legs" 1410 off, stage 1997)
            BlockPos aim = under(g, level, to) ? to.atY(landY(g, level, to) + 1) : to;
            Surface s = surface(g, level, me, aim);
            if (s == null) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): no land plan from {}: his walker's (Route.expand)", to.toShortString(), (int) across, me.toShortString()); return null; }
            for (BlockPos p : s.legs) { legs.add(p); slack.add(1.5); } boats.addAll(s.boats);
            if (s.partial) return withBoats(finish(g, to, within, legs, slack, true, s.say("over the land") + " (as far as the plan goes: planned again from there)"), boats, to, within);
            why = s.say("over the land");
        } else if (!meIn && !meTop && across > FAR && under(g, level, to) && !level.dimensionType().hasCeiling()) { // under the ground away from his mine, to a spot under it far off: every way out of here priced to its end (World 21 12-15: "no legs" from the cave 170 off his portal, 18 times in 11 min)
            return WaysOut.plan(g, level, to, within);
        } else { if (across > FAR) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} off): no legs (in his mine {}, to his mine {}, on top {}, the spot under cover {}): his walker's (Route.expand)", to.toShortString(), (int) across, meIn, toIn, meTop, under(g, level, to)); return null; }
        List<Task> plan = withBoats(finish(g, to, within, legs, slack, false, why), boats, to, within);
        if (plan != null && !takeUp.isEmpty()) { // after the leg to his door: the station broken (in reach from there) and picked up, then in
            int i0 = 0; while (i0 < plan.size() && !(plan.get(i0) instanceof Task.GoTo go0 && go0.pos().equals(b.outside()))) i0++;
            List<Task> up = new ArrayList<>(); for (BlockPos q : takeUp) up.add(new Task.Break(q)); up.add(new Task.Pickup(40));
            if (plan == MARK) { plan = up; plan.add(new Task.GoTo(to, within)); } else plan.addAll(Math.min(i0 + 1, plan.size()), up); // (at his door already: MARK takes no steps, as in withBoats)
        }
        return plan;
    }

    /** Each boat crossing goes in right after the leg to its shore (first, when he stands on that shore already). */
    private static List<Task> withBoats(List<Task> plan, List<Task.Boat> boats, BlockPos to, double within) {
        if (plan == null) return null;
        if (plan == MARK && !boats.isEmpty()) plan = new ArrayList<>(List.of(new Task.GoTo(to, within))); // (no leg to walk, he stands on the shore: the crossing is the way, then the walk again from over there. Into MARK itself it threw and the walk was dropped, rr-audit 22:00 12-21; stage 2999)
        for (Task.Boat b : boats) { int k = -1; for (int i = 0; i < plan.size(); i++) if (plan.get(i) instanceof Task.GoTo go && go.pos().equals(b.shore())) { k = i; break; } plan.add(k + 1, b); }
        return plan;
    }
    /** A row of his mine with his head under water on it: no legs down it (they swam him 10 cells into a flooded row and he drowned, 12:02 11-04); his walker plans it, his air counted. */
    private static boolean flooded(ServerLevel level, List<BlockPos> cells, String way) {
        for (BlockPos p : cells) if (level.getFluidState(p.above()).is(net.minecraft.tags.FluidTags.WATER)) {
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] his mine's row at {} is flooded to head height: no legs {} its rows, his walker's way instead (Route.expand)", p.toShortString(), way);
            return true;
        }
        return false;
    }

    /**
     * Before a walk to {@code to}: where he is on every route still queued. On the route this walk belongs to, every leg before it
     * is behind him; on another, the farthest leg he's standing at and all before it (he walked through them). Those still queued
     * come off his queue. Back: an empty list when this walk is itself behind him on a route he's on (dropped), null-wrapped as
     * "his walker's" (a non-empty marker) when it's a leg ahead on one, or null when it's a walk of its own to plan.
     */
    private static List<Task> alongRoutes(ClaudeEntity g, BlockPos to) {
        List<Active> rs = routes.computeIfAbsent(g.getUUID(), k -> new ArrayList<>());
        Task cur = g.currentTask; BlockPos here = g.blockPosition(); int now = g.tickCount;
        var tr = trail.get(g.getUUID());
        for (var it = rs.iterator(); it.hasNext(); ) { Active r = it.next(); if (!live(g, r)) { it.remove(); if (r.legs.contains(to) && r.indexOf(cur) < 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} was a leg of a route of his he's done with (to {}): a new walk, planned as one (Route.alongRoutes)", to.toShortString(), r.target.toShortString()); } }
        for (var it = rs.iterator(); it.hasNext(); ) { // a route whose end he's stood at since it was planned (whatever walk took him there): done
            Active r = it.next(); if (r.indexOf(cur) >= 0) continue;
            Integer w = tr == null ? null : tr.get(r.target);
            if (w == null || w < r.at || w > now) continue; // (w > now: a mark from his last life, the tick clock restarts on respawn: live 16:58 a fresh route to where he died was dropped as walked)
            final Active rr = r; int before = g.tasks.size(); g.tasks.removeIf(q -> rr.indexOf(q) >= 0); it.remove();
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] he's been at the end of his route to {} since it was planned ({} s ago, on another walk): its {} walk(s) left off his queue (Route.alongRoutes)", r.target.toShortString(), (now - w) / 20, before - g.tasks.size());
        }
        for (Active r : rs) {
            int ci = r.indexOf(cur), was = r.progress;
            boolean copy = ci < 0 && !owns(g, cur) && cur instanceof Task.GoTo cg0 && (r.legs.contains(cg0.pos()) || cg0.pos().equals(r.target)); // (a walker's copy of one of its legs: still on it; another route's own leg over the same cell is that route's, never this one's)
            if (ci < 0 && !copy) { if (cur instanceof Task.GoTo && !r.off) { r.off = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] off his route to {} for a walk to {} (its leg {} of {} passed): nothing of it counts till he's back on it (Route.alongRoutes); queue head {}", r.target.toShortString(), to.toShortString(), r.progress + 1, r.order.size(), g.tasks.stream().limit(14).map(q -> q instanceof Task.GoTo qg ? qg.pos().toShortString() + (r.indexOf(q) >= 0 ? "*" : "") : q.getClass().getSimpleName()).toList()); } continue; }
            if (r.off) { // back on it after other walks: measured again from where he rejoins
                r.off = false; r.onSince = now;
                double off = Math.sqrt(to.distSqr(here));
                if (ci >= 1 && r.order.get(ci - 1) instanceof Task.GoTo pg) off = Math.min(off, Math.sqrt(pg.pos().distSqr(here))); // (at the leg before this one: where he left it, the legs still good; review 44 live 11:45, a made way to a leg read as off, 31 walks wiped and replanned at each leg)
                if (ci >= 0 && off > 4) {
                    final Active rr = r; int before = g.tasks.size(); g.tasks.removeIf(q -> q != cur && rr.indexOf(q) >= 0);
                    rs.remove(r); if (active.get(g.getUUID()) == r) active.remove(g.getUUID());
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] back on his route to {} at {} after other walks, its next leg {} {} off him: its {} other walk(s) off his queue, the way to its end planned again from here (Route.alongRoutes)", r.target.toShortString(), here.toShortString(), to.toShortString(), (int) off, before - g.tasks.size());
                    return List.of(new Task.GoTo(r.target, r.within));
                }
            }
            if (ci >= 0) r.progress = Math.max(r.progress, ci - 1); // the route he's walking: what's before this leg is behind him
            int upTo = ci >= 0 ? ci - 1 : r.legIndex(cur instanceof Task.GoTo cg1 ? cg1.pos() : to) - 1;
            for (int i = upTo; i > r.progress; i--) if (r.order.get(i) instanceof Task.GoTo go) { Integer w = tr == null ? null : tr.get(go.pos()); if (w != null && w >= r.onSince) { r.progress = i; break; } } // a leg further on he walked through on it, since he (re)joined it
            if (r.progress == was) continue;
            final Active rr = r; int before = g.tasks.size();
            g.tasks.removeIf(q -> q != cur && rr.indexOf(q) >= 0 && rr.indexOf(q) <= rr.progress);
            if (g.tasks.size() < before) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] {} leg(s) of his route to {} behind him at {} (its leg {} of {} passed, walking it): off his queue (Route.alongRoutes)", before - g.tasks.size(), r.target.toShortString(), here.toShortString(), r.progress + 1, r.order.size());
        }
        for (Active r : rs) {
            int ci = r.indexOf(cur);
            if (ci >= 0 && ci <= r.progress) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] the walk to {} is behind him on his route to {} (he's at {}): dropped, not walked back to (Route.alongRoutes)", to.toShortString(), r.target.toShortString(), here.toShortString()); return List.of(); }
            if (ci >= 0) return cur == r.dest && !r.destIsLeg ? null : MARK; // a leg of the route he's on, ahead of him: never expanded again (the end of a route that stopped short is planned again from there)
        }
        for (Active r : rs) { // a walk of some other job's to a cell of a route he's on
            if (!r.legs.contains(to) || r.off) continue; // (a route he's off: its cells are just cells)
            int li = r.legIndex(to);
            if (li >= 0 && li <= r.progress && to.distSqr(here) > 4) { // ponytail: a passed leg right beside him is a step back onto his route, not a walk back (live 20:0x: his own 3-step climb began on one; dropping it left the 2-up step, stalled)
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] the walk to {} is a leg behind him on his route to {} (he's at {}, walking it): dropped, not walked back to (Route.alongRoutes)", to.toShortString(), r.target.toShortString(), here.toShortString()); return List.of(); }
            return MARK; // ahead of him on it: his walker's, as the leg itself
        }
        return null;
    }
    private static final List<Task> MARK = List.of(new Task.Wait(0, false)); // (alongRoutes: "his walker takes it")
    /** expand's answer "his Nether search is still being made, a slice a tick (NetherRoute.sliced): ask again next tick". */
    public static final List<Task> PENDING = java.util.Collections.unmodifiableList(new ArrayList<>());

    /** The legs as GoTos, the walk's own end last (a leg too, or, when the plan stops short, left to be planned again from there). */
    public static volatile String lastWhy = ""; // the last route's why, as said (stage 833)
    /** Legs another planner laid (his mine's rows, his trail back into it): walked as one of his routes, so legs he's past drop off and a detour off it re-plans from where he rejoins. */
    public static List<Task> asRoute(ClaudeEntity g, List<BlockPos> legs, List<Double> slack, String why) { if (legs.isEmpty()) return List.of(); return finish(g, legs.get(legs.size() - 1), slack.get(slack.size() - 1), legs, slack, false, why); }
    static List<Task> finish(ClaudeEntity g, BlockPos to, double within, List<BlockPos> legs, List<Double> slack, boolean again, String why) {
        List<Task> out = new ArrayList<>(); Set<BlockPos> mark = new HashSet<>();
        BlockPos last = null, me = g.blockPosition(), feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); boolean started = false, atLeg = false;
        int upTo = legs.size(); while (upTo > 0 && legs.get(upTo - 1).equals(to)) upTo--; // the end's own walk covers every leg at the end equal to it (two equal walks side by side: the duplicate drop took the end, 12:31; "entrance, entrance" kept one as a leg, the end was dropped and the route planned again 12 times, 22:42 11-04)
        for (int i = 0; i < upTo; i++) {
            BlockPos p = legs.get(i); if (p.equals(last)) continue;
            if (!started && p.equals(me)) continue; // (where he stands: his start is no leg; it stayed queued behind him, 12:30)
            if (!started && Math.sqrt(feet.distSqr(p)) <= slack.get(i)) { atLeg = true; continue; } // (a leg he's within the reach of already: its walk ends at once; rehearsal s1-17cebccb 05:56:32, "as far as 26, 60, 44" from 26, 59, 44, the same walk asked 3-4 times a second for 14 min)
            started = true; out.add(new Task.GoTo(p, slack.get(i))); mark.add(p.immutable()); last = p;
        }
        if (!started && (atLeg || again)) { lastWhy = why; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} blocks off): {}: " + (atLeg ? "its legs end where he stands, no step of it to walk" : "no leg but the walk itself") + ": no route, the walk's own (Route.finish)", to.toShortString(), (int) Math.sqrt(g.blockPosition().distSqr(to)), why); return MARK; } // (the walk itself again: its no is the walker's, heard by the walk's asker, never the same legs again. Planned again from its end with no leg before that end, it was split into itself: 428 times in 23 s, rr-audit 02:19:47 12-22, stage 2949; one kept as a leg, again false, is never expanded)
        out.add(new Task.GoTo(to, within)); if (!again) mark.add(to.immutable());
        Active a = new Active(to.immutable(), within, mark, out, !again, g.tickCount);
        active.put(g.getUUID(), a); List<Active> rs = routes.computeIfAbsent(g.getUUID(), k -> new ArrayList<>()); rs.add(a); while (rs.size() > 8) rs.remove(0);
        lastWhy = why; com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {} ({} blocks off): {} legs, {}", to.toShortString(), (int) Math.sqrt(g.blockPosition().distSqr(to)), out.size(), why);
        return out;
    }

    private static final Map<UUID, Long> coverSaid = new HashMap<>();
    /** Every side of him shut at feet and head (a wall-in, a nook, his box). */
    static boolean walledIn(ClaudeEntity g, ServerLevel level) {
        BlockPos f = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (BlockPos q : new BlockPos[] {f.relative(d), f.relative(d).above()}) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty()) return false;
        return true;
    }

    /** Below the ground's top there by more than 3 (a cave, his mine), as far as the loaded land says; unloaded: not. */
    public static boolean under(ClaudeEntity g, ServerLevel level, BlockPos p) { int y = landY(g, level, p); return y != Integer.MIN_VALUE && p.getY() < y - 3; }
    /** The top of the ground at that column. Under a block of his own builds (his roof) it's the nearest column's without one: his roof is no ground (rehearsed World 21 12-15 14:26: his house's floor read as 5 down in the ground, a way "down" to it through the roof over and over; stage 2432). MIN_VALUE: unloaded. */
    public static int landY(ClaudeEntity g, ServerLevel level, BlockPos p) {
        int y0 = Integer.MIN_VALUE; for (int r = 0; r <= 16; r++) { int best = Integer.MIN_VALUE, bd = Integer.MAX_VALUE;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) { if (Math.max(Math.abs(x), Math.abs(z)) != r || x * x + z * z >= bd) continue;
                LevelChunk ch = level.getChunkSource().getChunkNow(p.getX() + x >> 4, p.getZ() + z >> 4); if (ch == null) continue;
                int y = ch.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX() + x & 15, p.getZ() + z & 15); if (r == 0) y0 = y;
                if (!ours(g, new BlockPos(p.getX() + x, y, p.getZ() + z))) { best = y; bd = x * x + z * z; } }
            if (best != Integer.MIN_VALUE || r == 0 && y0 == Integer.MIN_VALUE) return best; }
        return y0;
    }
    private static boolean ours(ClaudeEntity g, BlockPos q) { return com.claudemod.entity.life.TempLedger.built(g, q) || g.house != null && g.house.touches(q); }
    /** His own way by the straight line, as the planner prices it: a step per block across, each solid cell on it a dig (~3 steps); an unloaded cell counts as rock. For when the search runs out of time on a way that is mostly digging (D2D review 202949-93). */
    public static double lineOwn(ServerLevel level, BlockPos a, BlockPos c) {
        int steps = Math.max(Math.abs(c.getY() - a.getY()), Math.max(Math.abs(c.getX() - a.getX()), Math.abs(c.getZ() - a.getZ()))), digs = 0; Set<BlockPos> seen = new HashSet<>();
        for (int i = 1; i <= steps; i++) { BlockPos c0 = BlockPos.containing(net.minecraft.world.phys.Vec3.atBottomCenterOf(a).lerp(net.minecraft.world.phys.Vec3.atBottomCenterOf(c), (double) i / steps));
            for (BlockPos q : new BlockPos[] {c0, c0.above()}) { if (q.equals(c) || !seen.add(q)) continue; LevelChunk ch = level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4);
                if (ch == null || !ch.getBlockState(q).getCollisionShape(level, q).isEmpty()) digs++; } }
        return steps + com.claudemod.entity.life.Weights.w("route.dig_in_steps", 3) * digs;
    }
    /**
     * A spot under the ground off his mine's rows that his own way (a walk, a dig, as his walker plans it) reaches from the row
     * nearest it, sooner than down through the rock from the ground over it: a spot of his mine's, in by his door and down its rows.
     * The ground over it was its only way in, and from his mine the door's way was priced by the straight line through the rock
     * (World 21 16:26-18:10 12-14: portal #7 88 under the grass, ~90 off his rows, "his own way ~383 is longer: up his rows and out
     * by his door ~367", then "16 legs, over the land" to the grass over it and "no way at all" down, 29 tries; stage 2392).
     */
    private static boolean ownWayIn(ClaudeEntity g, ServerLevel level, MineBlueprint b, BlockPos to, double within) {
        BlockPos rc = null; for (var row : b.rows()) for (BlockPos f : row.feet()) if (rc == null || f.distSqr(to) < rc.distSqr(to)) rc = f;
        if (rc == null || rc.distSqr(to) > 96 * 96) return false; // (past what one search walks: his mine is no way in)
        BlockPos top = new BlockPos(to.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, to.getX(), to.getZ()), to.getZ());
        double down = lineOwn(level, top, to), across = Math.sqrt(rc.distSqr(to));
        var own = down <= across ? null : ActionPath.plan(g, level, rc, to, Math.max(within, 1.0), false, 3000, ActionPath.Mode.MAY_DIG, g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK), g.tickCount, List.of(), ActionPath.lineWeight(level, rc, to));
        double cost = own == null ? -1 : own.walks() + com.claudemod.entity.life.Weights.w("route.dig_in_steps", 3) * own.digs();
        boolean in = own != null && cost < down;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] to {}: under cover {} off his mine's rows, {}, ~{} down through the rock from the ground over it at {}: {} (Route.expand)", to.toShortString(), (int) across,
                down <= across ? "his row at " + rc.toShortString() + " no nearer" : own == null ? "no way of his own from his row at " + rc.toShortString() : "his own way from his row at " + rc.toShortString() + " ~" + (int) cost + " (" + own.walks() + " walks, " + own.digs() + " digs)", (int) down, top.toShortString(), in ? "in by his mine's door and down its rows" : "not by his mine");
        return in;
    }
    private static boolean near(MineBlueprint b, BlockPos p, int r) { for (var row : b.rows()) for (BlockPos f : row.feet()) if (f.distSqr(p) <= r * r) return true; return false; }
    /** The row nearest p, branches and runs too (a spot at a branch's end is reached by that branch). */
    static int nearestRow(MineBlueprint b, BlockPos p) {
        var rs = b.rows(); int bi = 0; double bd = Double.MAX_VALUE;
        for (int i = 0; i < rs.size(); i++) for (BlockPos f : rs.get(i).feet()) { double d = f.distSqr(p); if (d < bd) { bd = d; bi = i; } }
        return bi;
    }

    // ---- over the land: A* over the ground's columns ----

    private record Surface(List<BlockPos> legs, boolean partial, double cost, int blocks, int swim, List<Task.Boat> boats, int boat) {
        /** "over the land", and how much of it is swimming or by boat (22:38 World 17: "7 legs, over the land", then 29.8 s in the water). */
        String say(String what) { return what + (swim > 0 || boat > 0 ? " (" + (swim > 0 ? swim + " of its " + blocks + " blocks swimming" : "") + (swim > 0 && boat > 0 ? ", " : "") + (boat > 0 ? boat + (swim > 0 ? "" : " of its " + blocks + " blocks") + " by boat in " + boats.size() + " crossing(s)" : "") + ")" : ""); }
    }
    private static final int BAD = Integer.MIN_VALUE, UNKNOWN = Integer.MIN_VALUE + 1;
    private record Col(int feet, boolean water, double extra, boolean deep, boolean ice) { Col(int feet, boolean water, double extra) { this(feet, water, extra, false, false); } } // deep: water under the water he's in (a swim; else a wade); ice: ice under his feet (a boat goes on it)

    /**
     * Where he'd stand in column (x, z) coming from feet height `ref`: the same height, a step up, or a drop of up to 4, whichever
     * is open (feet and head clear, no lava, ground under, or the water's top to swim at). The ground's top alone was wrong under
     * an overhang (the roof read as the ground: a 3-high wall round where he stood).
     */
    private static Col col(ServerLevel level, Map<Long, Col> cache, int x, int z, int ref) {
        long k = colKey(x, z, ref); Col c = cache.get(k); if (c != null) return c;
        LevelChunk ch = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
        if (ch == null) c = new Col(UNKNOWN, false, 0);
        else {
            c = new Col(BAD, false, 0);
            for (int y : new int[] {ref, ref + 1, ref - 1, ref - 2, ref - 3, ref - 4, ref + 2}) { // (a 2-high step last: only when nothing lower stands)
                BlockPos feet = new BlockPos(x, y, z); BlockState fs = ch.getBlockState(feet), hs = ch.getBlockState(feet.above()), gs = ch.getBlockState(feet.below());
                if (!open(level, feet, fs) || !open(level, feet.above(), hs)) continue;
                if (fs.getFluidState().is(FluidTags.LAVA) || hs.getFluidState().is(FluidTags.LAVA) || gs.getFluidState().is(FluidTags.LAVA)) { c = new Col(BAD, false, 0); break; }
                boolean water = fs.getFluidState().is(FluidTags.WATER) && hs.getFluidState().isEmpty(); // at the water's top: swimming
                boolean ground = !gs.getCollisionShape(level, feet.below()).isEmpty() || water && gs.getFluidState().is(FluidTags.WATER); // (water under him is footing only swimming at its top: the air over a lake read as dry land, routes "over the land" straight across it with no swim counted, 173 / stage 846)
                if (!ground && !water) continue; // (open air under: falls on to a lower candidate)
                if (gs.is(BlockTags.LEAVES)) continue; // (a tree's canopy is no footing: legs up on it had him pillar 5 high to reach them)
                if (com.claudemod.entity.life.ContactHarm.on(null, level, feet.below(), gs) > 0 || com.claudemod.entity.life.ContactHarm.in(null, level, feet, fs) > 0 || com.claudemod.entity.life.ContactHarm.in(null, level, feet.above(), hs) > 0 || fs.getBlock() instanceof net.minecraft.world.level.block.PowderSnowBlock) { c = new Col(BAD, false, 0); break; } // (what hurts on contact, the one judgement the walker prices by: ContactHarm; by vanilla's names it put a leg's end in a mod's sourceberry bush, rr-audit 12-20 18:13)
                if (fs.getFluidState().is(FluidTags.WATER) && !water) continue; // under the water's top: not a walk
                c = new Col(y, water, 0, water && gs.getFluidState().is(FluidTags.WATER), !water && gs.is(BlockTags.ICE)); // (swimming's price is its time, in surface(): 3.9 b/s sprint-swimming against a 5.6 sprint)
                break;
            }
        }
        cache.put(k, c);
        return c;
    }
    /** He can be in it: nothing to bump into (air, grass, flowers, water). */
    private static boolean open(ServerLevel level, BlockPos p, BlockState s) { return (s.getCollisionShape(level, p).isEmpty() || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && !s.is(Blocks.IRON_DOOR) || s.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) && !s.is(Blocks.POWDER_SNOW); } // (a door or a gate he opens as he goes, the walker's own rule (ActionPath door): read as a wall, no land plan left his house, 56 columns looked at and "no legs" to his portal 179 off, rehearsed 12-16 01:20:19; stage 2476)
    public static long colKey(int x, int z, int ref) { return node(x, z, ref); } // (key(x, z) * 31 + ref: (x, z, y) and (x, z - 1, y + 31) shared one entry)
    private static long key(int x, int z) { return ((long) x << 32) | (z & 0xffffffffL); }

    private record N(int x, int z, int feet, double g, double f, boolean boat) {}
    private static long nk(int x, int z, int feet, boolean boat) { return (node(x, z, feet) << 1) | (boat ? 1 : 0); } // (a column at a height, on foot or in a boat)
    /** What hurts standing in or on it, col()'s own list (magma, a campfire, a cactus, fire, a berry bush, powder snow). shortcut: names vanilla's blocks as col() does; one universal read for both once the damaging-blocks fix lands. */
    private static boolean hazard(ServerLevel level, BlockPos q, BlockState s) { return com.claudemod.entity.life.ContactHarm.in(null, level, q, s) > 0 || com.claudemod.entity.life.ContactHarm.on(null, level, q, s) > 0 || s.getBlock() instanceof net.minecraft.world.level.block.PowderSnowBlock; } // (what hurts on contact, the one judgement: ContactHarm; was vanilla's blocks by name)
    /** A hazard, or lava, in a column beside this one at its feet height, one up or one down: a slip or a knock from here lands in it. */
    private static boolean besideBad(ServerLevel level, Map<Long, Col> cache, int x, int z, int feet) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (dx != 0 || dz != 0) for (int dy = -1; dy <= 1; dy++) { BlockPos q = new BlockPos(x + dx, feet + dy, z + dz); var s = level.getBlockState(q); if (s.getFluidState().is(FluidTags.LAVA) || hazard(level, q, s)) return true; }
        return false;
    }
    private static boolean sitsCol(ServerLevel level, Map<Long, Col> cache, int x, int z, int feet) { Col c = col(level, cache, x, z, feet); return c.feet == feet && (c.water || c.ice); }

    /** The way over the land from `from` to `to`'s column, as leg ends every LEG blocks (and at the water's edges); null if there's none in the loaded land. */
    static Surface surface(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) { return surface(g, level, from, to, BUDGET, Double.MAX_VALUE, -1); }

    /**
     * The real walk over the land from {@code from} to beside {@code to} (within {@code dy} of its height), in blocks of route, or -1
     * when there's none as short as {@code maxLen} (an animal up a cliff, across a ravine: no plan walks there, or only a long way round).
     */
    public static double walkLength(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double maxLen, int dy) {
        Surface s = surface(g, level, from, to, 20000, maxLen, dy);
        return s == null || s.partial ? -1 : s.cost;
    }

    static Surface surface(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, int budget, double maxCost, int atDy) {
        long t0 = System.nanoTime(); double goalG = 0;
        Map<Long, Col> cache = new HashMap<>(); final boolean fragile = g != null && com.claudemod.director.ClaudeLife.fragile(g);
        // (nodes keyed by column AND height: the cave floor under the ground and the ground over it are two places; one height a
        // column made the overhang's top unreachable once the floor under it was found first)
        Map<Long, Double> best = new HashMap<>(); Map<Long, Long> parent = new HashMap<>(); Map<Long, int[]> at = new HashMap<>();
        Set<Long> unknown = new HashSet<>(); // (columns)
        var failed = g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK); int now = g.tickCount;
        List<BlockPos> recentFails = new ArrayList<>(); for (var e : failed.entrySet()) if (now - e.getValue() < 20 * 120) recentFails.add(e.getKey());
        PriorityQueue<N> open = new PriorityQueue<>((a, b2) -> Double.compare(a.f, b2.f));
        int tx = to.getX(), tz = to.getZ(), ty = to.getY();
        // the spot's own height: where its columns stand within 2 of it, the plan ends there at that height, never in the pit beside it
        // (to his door at -18, 67, -29 the plan ended 6 under it at -17, 61, -29: "a column within 1" took any height, and he spun at
        // the foot of the wall, 04:03 and 04:52)
        // (and where nothing stands at its height in its 3x3 (a lava pool, a pond), the nearest ring that has somewhere, never "any height":
        // to surface lava at 51, 71, -57 the plan took the ravine floor 56 under it, 13:33)
        int ring = atDy >= 0 ? 1 : standRing(level, cache, tx, tz, ty), gr = ring > 0 ? ring : 1, tol = atDy >= 0 ? atDy : ring > 0 ? 2 : 6;
        boolean wantH = atDy < 0;
        if (wantH && (ring != 1)) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] land plan to {}: nowhere to stand at its height right by it (lava, water, a drop): {} (Route.surface)", to.toShortString(), ring > 0 ? "the plan ends " + ring + " out from it at its height" : "nowhere within 4 either: the plan ends by it within 6 of its height");
        int deep = Math.min(from.getY(), ty) - 4; // (more than 4 under both ends: a ravine, a cave; dear)
        boolean riding = g.inOwnBoat() && atDy < 0; // (in his boat: the plan goes on from it, from the water's level under it)
        if (riding) { BlockPos bp = g.getVehicle().blockPosition(); if (level.getFluidState(bp).isEmpty() && !level.getFluidState(bp.below()).isEmpty()) bp = bp.below(); from = bp; }
        long sk = nk(from.getX(), from.getZ(), from.getY(), riding);
        open.add(new N(from.getX(), from.getZ(), from.getY(), 0, h(from.getX(), from.getZ(), tx, tz), riding)); best.put(sk, 0.0); at.put(sk, new int[] {from.getX(), from.getZ(), from.getY(), riding ? 1 : 0});
        // every step priced in his time, a unit a block of sprint (5.6 b/s): a swim 3.9 b/s sprinting (2.0 paddling when he can't sprint, or wading), a boat 8 on water and 40 on ice, its launch, its landing and its making seconds of their own (the user 12-12: swim or boat, by his time)
        final double U = com.claudemod.entity.life.Weights.w("route.sprint_bps", 5.6);
        double swimPB = U / (g.getFoodData().getFoodLevel() > 6 ? com.claudemod.entity.life.Weights.w("route.swim_bps", 3.9) : com.claudemod.entity.life.Weights.w("route.paddle_bps", 2.0)), wadePB = U / com.claudemod.entity.life.Weights.w("route.wade_bps", 2.0);
        boolean hasBoat = Boats.has(g) || riding, boatOk = atDy < 0 && (hasBoat || Boats.makes(g) != null && Boats.tableToo(g));
        double launchCost = U * (com.claudemod.entity.life.Weights.w("route.boat_in_s", 1.4) + (hasBoat ? 0 : com.claudemod.entity.life.Weights.w("route.boat_make_s", 5.0))), outCost = U * com.claudemod.entity.life.Weights.w("route.boat_out_s", 1.8);
        long goal = Long.MIN_VALUE, closest = sk; double closestH = h(from.getX(), from.getZ(), tx, tz), closest3 = closestH + (wantH ? 3 * Math.abs(from.getY() - ty) : 0);
        double underG = -1; int underFeet = 0; BlockPos under = null; // the first way to its columns at the wrong height
        int expanded = 0;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        while (!open.isEmpty() && expanded++ < budget) {
            N n = open.poll(); long nk = nk(n.x, n.z, n.feet, n.boat);
            if (n.g > best.getOrDefault(nk, Double.MAX_VALUE) + 1e-9) continue;
            if (n.f > maxCost) break; // (nothing left that could be that short)
            if (underG >= 0 && n.f > underG * 1.6 + 24) break; // (only the pit's floor under it so far, and no way round to its height a player would walk: as near as it gets)
            double hn = h(n.x, n.z, tx, tz), hn3 = hn + (wantH ? 3 * Math.abs(n.feet - ty) : 0); // (as near as it gets: the height off counts 3 times over)
            if (hn3 < closest3) { closest3 = hn3; closestH = hn; closest = nk; } // (in a boat too: a crossing past the loaded land's edge is ridden to it, the rest planned from the boat)
            boolean atCols = Math.abs(n.x - tx) <= gr && Math.abs(n.z - tz) <= gr;
            if (atCols && !n.boat && Math.abs(n.feet - ty) <= tol) { goal = nk; goalG = n.g; break; }
            if (atCols && wantH && underG < 0 && !n.boat) { underG = n.g; underFeet = n.feet; under = new BlockPos(n.x, n.feet, n.z); } // under it (or over it), not at it: a way to its height is looked for a while longer
            if (unknown.contains(key(n.x, n.z))) continue; // (the plan stops at the loaded land's edge)
            if (n.boat) { // in a boat: on over the water (or ice) at its level, room for its 1.375 width, or out onto a bank
                for (int[] d : dirs) {
                    int x = n.x + d[0], z = n.z + d[1]; boolean diag = d[0] != 0 && d[1] != 0;
                    Col c = col(level, cache, x, z, n.feet); if (c.feet == BAD || c.feet == UNKNOWN) continue;
                    boolean on; double cost;
                    if (c.feet == n.feet && (c.water || c.ice) && (diag ? sitsCol(level, cache, n.x + d[0], n.z, n.feet) && sitsCol(level, cache, n.x, n.z + d[1], n.feet) : sitsCol(level, cache, x + d[1], z + d[0], n.feet) || sitsCol(level, cache, x - d[1], z - d[0], n.feet))) { on = true; cost = (diag ? 1.414 : 1.0) * U / Boats.bps(level, new BlockPos(x, c.feet, z)); }
                    else if (!diag && !c.water && !c.ice && (c.feet == n.feet || c.feet == n.feet + 1)) { on = false; cost = 1.0 + (c.feet > n.feet ? 0.4 : 0) + outCost; }
                    else continue;
                    double hf = on ? Math.min(1.0, U / Boats.bps(level, new BlockPos(x, c.feet, z))) : 1.0; // (a boat's rest at its own pace: a walk's block in the guess read a boat crossing as dear as walking, and the walk was found first, stage 2245)
                    long k = nk(x, z, c.feet, on); double ng = n.g + cost;
                    if (ng >= best.getOrDefault(k, Double.MAX_VALUE)) continue;
                    best.put(k, ng); parent.put(k, nk); at.put(k, new int[] {x, z, c.feet, on ? 1 : 0});
                    open.add(new N(x, z, c.feet, ng, ng + h(x, z, tx, tz) * hf, on));
                }
                continue;
            }
            for (int[] d : dirs) {
                int x = n.x + d[0], z = n.z + d[1];
                boolean start = n.x == from.getX() && n.z == from.getZ() && n.feet == from.getY();
                Col c = col(level, cache, x, z, n.feet);
                if (start && c.feet == BAD) c = col(level, cache, x, z, n.feet - 5); // (from up a tree or a ledge: the ground under it, 5-9 down)
                int feet = c.feet;
                boolean unk = feet == UNKNOWN;
                if (feet == BAD) continue;
                if (fragile && !unk && besideBad(level, cache, x, z, feet)) continue; // (one tick of anything takes him: a column beside a hazard is his life, ClaudeLife.fragile)
                if (unk) feet = n.feet;
                int dy = feet - n.feet;
                Col here = col(level, cache, n.x, n.z, n.feet);
                if (boatOk && !unk && !here.water && d[0] * d[1] == 0 && (c.water || c.ice) && (dy == 0 || dy == -1) && sitsCol(level, cache, x + d[0], z + d[1], feet)) { // a launch: his boat on the water off this bank (room for it past the edge)
                    double pb = U / Boats.bps(level, new BlockPos(x, feet, z)); long kb = nk(x, z, feet, true); double ngb = n.g + pb + launchCost;
                    if (ngb < best.getOrDefault(kb, Double.MAX_VALUE)) { best.put(kb, ngb); parent.put(kb, nk); at.put(kb, new int[] {x, z, feet, 1}); open.add(new N(x, z, feet, ngb, ngb + h(x, z, tx, tz) * Math.min(1.0, pb), true)); }
                }
                boolean swim = c.water || here.water;
                if (dy >= 3) continue; // a cliff: round it (a 2-high step is cut into, below)
                if (dy <= -4 && !c.water && !(start && dy >= -9)) continue; // a drop that hurts: round it, unless into water; from where he stands it's the way down (up a tree he was chopping, every column round him 4+ down: "1 columns looked at", no legs, the walk straight at the goal 150 the wrong way; D2D review 211145-20, stage 1577), his walker's descent, priced below
                double cost = (d[0] != 0 && d[1] != 0 ? 1.414 : 1.0) * (swim ? (c.water && !c.deep || here.water && !here.deep ? wadePB : swimPB) : 1.0) + (c.water && !here.water ? com.claudemod.entity.life.Weights.w("route.swim_in", 3.0) : 0) + (dy == 1 ? 0.4 : 0) + (dy == 2 ? 16.0 : 0) + (dy <= -2 ? 1.0 : 0) + c.extra + (unk ? 0.5 : 0)
                        + (atDy < 0 && feet < deep ? 0.5 * (deep - feet) : 0) + (start && dy <= -4 ? 2.0 * (-dy - 3) : 0); // (the way down from his start: ~a heart a block past 3; under both ends by more than 4: dear, a ravine's floor only when the spot's down there or nothing else gets there)
                if (d[0] != 0 && d[1] != 0) { // a diagonal: both sides open at about this height (no corner cutting through a trunk)
                    Col a = col(level, cache, n.x + d[0], n.z, n.feet), b2 = col(level, cache, n.x, n.z + d[1], n.feet);
                    if (a.feet == BAD || b2.feet == BAD || a.feet != UNKNOWN && Math.abs(a.feet - n.feet) > 1 || b2.feet != UNKNOWN && Math.abs(b2.feet - n.feet) > 1) continue;
                }
                for (BlockPos f : recentFails) if (Math.abs(f.getX() - x) <= 2 && Math.abs(f.getZ() - z) <= 2) { cost += 40; break; } // where a walk failed lately: round it
                long k = nk(x, z, feet, false); double ng = n.g + cost;
                if (ng >= best.getOrDefault(k, Double.MAX_VALUE)) continue;
                best.put(k, ng); parent.put(k, nk); at.put(k, new int[] {x, z, feet, 0}); if (unk) unknown.add(key(x, z));
                open.add(new N(x, z, feet, ng, ng + h(x, z, tx, tz), false));
            }
        }
        boolean partial = goal == Long.MIN_VALUE;
        if (atDy >= 0) return partial ? null : new Surface(List.of(), false, goalG, 0, 0, List.of(), 0); // (a length asked for, not legs)
        long end = partial ? closest : goal;
        boolean edge = false; for (Long k = end; k != null && !edge; k = parent.get(k)) { int[] q = at.get(k); edge = unknown.contains(key(q[0], q[1])); }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] land plan {} -> {}: {} columns looked at, {} ms{}", from.toShortString(), to.toShortString(), expanded, (System.nanoTime() - t0) / 1_000_000, !partial ? "" : edge ? " (to the loaded land's edge)" : " (no way through found: as near as it gets)");
        if (under != null && !partial) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] land plan to {}: the near way reaches it {} below it at {} (a pit or a drop beside it): round by its height instead, {} blocks of route against {} (Route.surface)", to.toShortString(), ty - underFeet, under.toShortString(), (int) goalG, (int) underG);
        else if (under != null) { int[] q = at.get(end); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] land plan to {}: its columns are reached only {} below it at {} (a pit beside it) and no way round to its height within {} blocks: as near as it gets, {}, the climb his walker's (Route.surface)", to.toShortString(), ty - underFeet, under.toShortString(), (int) (underG * 1.6 + 24), q[0] + ", " + q[2] + ", " + q[1]); }
        if (partial && closestH > h(from.getX(), from.getZ(), tx, tz) - 12) return null; // nowhere much nearer: no plan
        List<long[]> path = new ArrayList<>(); // x, z, feet
        for (Long k = end; k != null; k = parent.get(k)) { int[] q = at.get(k); path.add(new long[] {q[0], q[1], q[2], q[3]}); }
        java.util.Collections.reverse(path);
        // the plan ends where the loaded land does: the rest is planned again from there
        int cut = path.size();
        for (int i = 0; i < path.size(); i++) if (unknown.contains(key((int) path.get(i)[0], (int) path.get(i)[1]))) { cut = i; partial = true; break; }
        List<BlockPos> legs = new ArrayList<>(); List<Task.Boat> boats = new ArrayList<>(); int boat = 0;
        int sinceLeg = 0; boolean wasWater = col(level, cache, from.getX(), from.getZ(), from.getY()).water;
        for (int i = 1; i < cut; i++) {
            long[] p = path.get(i); boolean water = col(level, cache, (int) p[0], (int) p[1], (int) p[2]).water;
            if (p[3] == 1) { // a boat's crossing: the shore a leg, the boat its own task (Route.expand puts it after the shore's leg), the landing the next leg
                int j = i; while (j + 1 < cut && path.get(j + 1)[3] == 1) j++;
                boolean stay = j + 1 >= cut; // (the plan ends on the water, the loaded land's edge: he stays in there, the rest planned from the boat)
                long[] s0 = path.get(i - 1), l0 = path.get(stay ? j : j + 1); BlockPos shore = new BlockPos((int) s0[0], (int) s0[2], (int) s0[1]), landing = new BlockPos((int) l0[0], (int) l0[2], (int) l0[1]);
                List<BlockPos> run = new ArrayList<>(); for (int k = i; k <= j; k++) run.add(new BlockPos((int) path.get(k)[0], (int) path.get(k)[2], (int) path.get(k)[1]));
                if (legs.isEmpty() ? !shore.equals(from) : !legs.get(legs.size() - 1).equals(shore)) legs.add(shore);
                boats.add(new Task.Boat(shore, run.get(0), Boats.straight(level, run), landing, stay)); boat += run.size();
                if (stay) { partial = true; break; }
                legs.add(landing); sinceLeg = 0; wasWater = false; i = j + 1; continue;
            }
            if (p[2] - path.get(i - 1)[2] >= 2) { // a step to cut: a leg ends at its foot and on its top, the climb a short move of its own
                long[] q = path.get(i - 1); BlockPos foot = new BlockPos((int) q[0], (int) q[2], (int) q[1]);
                if (i > 1 && (legs.isEmpty() || !legs.get(legs.size() - 1).equals(foot))) legs.add(foot);
                legs.add(new BlockPos((int) p[0], (int) p[2], (int) p[1])); sinceLeg = 0; wasWater = water; continue;
            }
            sinceLeg++;
            if (sinceLeg >= LEG || water != wasWater || i == cut - 1) { legs.add(new BlockPos((int) p[0], (int) p[2], (int) p[1])); sinceLeg = 0; }
            wasWater = water;
        }
        if (legs.isEmpty() && boats.isEmpty()) return null;
        com.claudemod.entity.life.PitGuard.planned(g, level, path.subList(0, cut)); // (a hole by his door this way skirts: noted, the second time closed)
        int swim = 0; for (int i = 1; i < cut; i++) if (path.get(i)[3] == 0 && col(level, cache, (int) path.get(i)[0], (int) path.get(i)[1], (int) path.get(i)[2]).water) swim++;
        if (!boats.isEmpty()) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] land plan {} -> {}: by boat {} ({} his; launch {} s, out {} s, a swim {} b/s): {} (Route.surface)", from.toShortString(), to.toShortString(), boats.stream().map(b -> b.shore().toShortString() + " -> " + b.landing().toShortString() + " (" + b.way().size() + " points)").toList(), hasBoat ? "a boat of" : "one made from wood of", String.format("%.1f", launchCost / U), String.format("%.1f", outCost / U), String.format("%.1f", U / swimPB));
        return new Surface(legs, partial, goalG, cut, swim, boats, boat);
    }
    /** The nearest ring round the spot (1 = its 3x3, up to 4) with a column he can stand in within 2 of its height; -1: none within 4. */
    private static int standRing(ServerLevel level, Map<Long, Col> cache, int tx, int tz, int ty) {
        for (int r = 1; r <= 4; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r && r > 1) continue;
            Col c = col(level, cache, tx + dx, tz + dz, ty); if (c.feet != BAD && c.feet != UNKNOWN && Math.abs(c.feet - ty) <= 2) return r;
        }
        return -1;
    }
    private static long node(int x, int z, int feet) { return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | ((feet + 2048) & 0xFFF); }
    private static double h(int x, int z, int tx, int tz) { double dx = Math.abs(x - tx), dz = Math.abs(z - tz); return Math.max(dx, dz) + 0.414 * Math.min(dx, dz); }
}
