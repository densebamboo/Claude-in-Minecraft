package com.claudemod.entity.nav;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * The long way across the Nether (the current major, checkpoint 5: "reach a fortress from his portal"). The Nether has no sky,
 * so Route's land plan never ran there, and his walker plans only 28 out: from a ledge or a basalt pocket by his portal a deck
 * 100-300 off was "no way at all". This is the plan a player makes looking over the Nether: a coarse search over columns every
 * 4 blocks, any height, with every move he has costed in seconds and risk:
 * <ul>
 * <li>walk (sprint pace), up to 3 down or 1 up a column;</li>
 * <li>tunnel: each solid block on the way dug, at the pace of the best tool on him (netherrack is near instant with a pick);</li>
 * <li>climb: steps cut up or a pillar, about a second a block; drop: steps dug down or a fall within his health;</li>
 * <li>bridge: a block put down for every cell with nothing under it; over lava 2 wide and dear (the risk of a knock off it);</li>
 * <li>never through lava, bedrock or a block that holds lava back; a structure's blocks (the fortress) very dear, as ActionPath.</li>
 * </ul>
 * The answer is a string of leg ends about 12 apart, each a walk ActionPath plans in full (digs, puts, pillars, leaps). Only
 * loaded land is read: past its edge the plan stops at the nearest point and is planned again from there (Route.finish, again).
 */
public final class NetherRoute {
    private NetherRoute() {}

    static final int S = 4;            // the grid: one node every 4 blocks across
    static final int LEG_NODES = 3;    // a leg end every 3 nodes (about 12 blocks)
    static final int BUDGET = 12000;   // nodes expanded per plan (nether.route_budget)
    public static boolean capped;      // (his own walks, WorkGoal.routeOut: the search stops at nether.route_ms once it has a part-way end, the rest planned from there; LagWatch live 12:58-13:09 11-10, a 12001-node search held the whole server 4-7 s every ~30 s; stage 1430)
    public static int testBudget = 0;  // (a stage cuts it to make the budget run out on a small map)
    static boolean pricing;            // (TripPlan's legs: the search's own seconds read off it, quiet, capped at trip.route_ms, none of his walk's state touched: priceSeen)
    static final double WALK = 1 / 5.6, CLIMB = 0.9, DESCEND = 0.35, PUT = 0.6, SHORE_RISK = 0.8;

    /** The plan: leg ends (feet cells), whether it stops short of the goal (the land past it not loaded), its cost in seconds, and what it does. */
    public record Plan(List<BlockPos> legs, boolean partial, double seconds, int digs, int puts, int climb, int nodes, long ms) {}

    private record Node(int x, int y, int z, double g, double f, Node from, int digs, int puts) {}

    /** The way from {@code from} to within reach of {@code to}, or null when the loaded land holds none in the budget. */
    public static Plan plan(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) {
        // his own trail, when it runs from him to the goal: a way he's walked, priced against the search (live 22:05 11-06: 661 cells to the portal unused, the search ran out of nodes and dug at the rock nearest the goal; stage 924)
        boolean q0 = quiet; quiet = sliced && pendingFrom(g, from); // (a sliced plan asked again next tick: the look and its lines once)
        try {
        if (!quiet) { com.claudemod.entity.life.FarSight.lookAllRound(g, level); com.claudemod.entity.life.PortalMap.seeRoads(g, level); } // (a look round, and the roads in it on record: his own and anyone's; stage 928)
        Plan tp = road(g, level, from, to); boolean roadWait = tp == PENDING; if (roadWait) tp = trail(g, from, to); // (his highway's search not answered yet: his trail meanwhile, weighed as below. Rehearsal r6f-1 14:14:23 on 6f03e3ff: a search onto the crossing he laid at his set, a slice a tick, and the road waited on it and dropped his trail, ~52 s; the straight line through the rock instead, the set lost 22 off; stage 2471)
        if (tp != null && tp.partial() && !tp.legs().isEmpty()) { BlockPos e = tp.legs().get(tp.legs().size() - 1); double eh = Math.hypot(e.getX() - to.getX(), e.getZ() - to.getZ()), fh = Math.hypot(from.getX() - to.getX(), from.getZ() - to.getZ());
            if (eh >= fh - 12) { if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: his own way stops part way at {}, {} off the goal against his {}: no headway, not a way (NetherRoute.plan)", from.toShortString(), to.toShortString(), e.toShortString(), (int) eh, (int) fh); tp = null; } } // (the search's own rule for a part-way end: 12 nearer. Its end beside where he stood was "planned again from there", the same plan every 4 s, 380 times, D2D 181625-14 live 18:12 11-12; stage 1640)
        if (roadWait) { if (!pileClockAt(g, level, to)) return PENDING; if (tp != null) return ownNow(from, to, tp); return search(g, level, from, to, false); } // (no clock: he waits for his roads' answer, as before. On a clock with no headway on his trail: the search to the goal runs too, both a slice a tick, the first answer his; stage 2471)
        double straight = h(from.getX(), from.getY(), from.getZ(), to);
        if (tp != null && tp.seconds() <= straight * com.claudemod.entity.life.Weights.w("nether.trail_ok_ratio", 1.5)) return tp;
        Plan sp = search(g, level, from, to, false);
        if (sp == PENDING) return tp != null && pileClockAt(g, level, to) ? ownNow(from, to, tp) : PENDING; // (the cheapest way he knows: Day to Day 12-16, rehearsal r9e-1; stage 2470)
        if (tp == null) return sp;
        double est = sp == null ? Double.MAX_VALUE : sp.partial() && !sp.legs().isEmpty() ? sp.seconds() + offS(g, reader(g), sp.legs().get(sp.legs().size() - 1), to) : sp.seconds(); // (the rest past what it read, priced as the highway's way off is: ground with no way of his yet)
        if (tp.seconds() < est) { com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: his own way, ~{} s, over the search's ~{} s{} (NetherRoute.plan)", from.toShortString(), to.toShortString(), (int) tp.seconds(), sp == null ? "-" : String.valueOf((int) est), sp != null && sp.partial() ? " (part way, the rest at a sprint)" : ""); return tp; }
        return sp;
        } finally { quiet = q0; }
    }

    /** His pile's clock runs and this walk is to it: no standing while a search runs. */
    static boolean pileClockAt(ClaudeEntity g, ServerLevel level, BlockPos to) { var pile = com.claudemod.entity.life.DeathLog.ticking(g, level); return pile != null && pile.at.closerThan(to, 8); }
    private static Plan ownNow(BlockPos from, BlockPos to, Plan tp) { if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: his pile's clock running: his own way, ~{} s, now, not a wait for the search (NetherRoute.plan)", from.toShortString(), to.toShortString(), (int) tp.seconds()); return tp; }
    /** A leg's seconds as his own search walks the land he has seen (cells he hasn't seen read as netherrack, dug), the rest past where it stops (unloaded land, or its time cap) at h x offRoad: {seconds, 1 if some of it is that rest}; null when it finds no way. Quiet, capped at trip.route_ms, none of his walk's own state touched: TripPlan's legs (Day to Day 12-15: 18 s priced, 4.0 s walked, down an open corridor he'd seen; stage 2461). */
    public static double[] priceSeen(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) {
        boolean p0 = pricing; pricing = true;
        try { Plan sp = searchOnce(g, level, from, to, false); if (sp == null || sp == RETRY) return null;
            if (!sp.partial() || sp.legs().isEmpty()) return new double[] {sp.seconds(), 0};
            BlockPos e = sp.legs().get(sp.legs().size() - 1); return new double[] {sp.seconds() + offS(g, reader(g), e, to), 1}; }
        finally { pricing = p0; }
    }
    /** His highways' way from a to b in seconds (onto any of his roads), or infinity: none. */
    public static double highwayS(ClaudeEntity g, BlockPos from, BlockPos to) { Plan hw = highway(g, from, to, false, true); return hw == null ? Double.POSITIVE_INFINITY : hw.seconds(); }
    /** As road, its searches capped as TripPlan's legs are (trip.route_ms), the rest past where one stops priced as Nether ground: FortressScout.travel's walk/bridge/bore choice reads its seconds, and the walk it picks plans the way itself (rehearsal 12-16 08:48: road's search onto his highway, uncapped, 2.3-3.7 s in one tick each time recover_drops asked; stage 2469). */
    public static Plan roadPriced(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) { boolean p0 = pricing; double c0 = pricingMs; pricing = true; pricingMs = com.claudemod.entity.life.Weights.w("travel.route_ms", 40); try { return road(g, level, from, to); } finally { pricing = p0; pricingMs = c0; } } // (40 ms, once a run: its search gets far enough into the rock to price it as dug, not as open ground; stage 1315)
    private static double pricingMs = 0; // (a pricing search's cap when set, else trip.route_ms)
    /** His own ways there: his trail, or his highways on record (onto one within reach), the cheaper; null when neither runs there. FortressScout.travel prices it with the walk, bridge and bore. */
    public static Plan road(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) {
        Plan tp = trail(g, from, to), hp = highway(g, from, to, true); if (hp == null) hp = ontoHighway(g, level, from, to); if (hp == PENDING) return PENDING; if (tp == null || hp != null && hp.seconds() < tp.seconds()) tp = hp; // (his highways on record outlive a restart; his trail doesn't: D2D 22:50, the user "he's not using the highway for pathing"; stage 925)
        return tp;
    }

    /** Along his trail by his own steps only, read as the trip plan reads it (TripPlan.trailReach, the one trail reader: his steps either way and the cuts between two of his passes, never across the seam of a death or a portal), from the cell of it nearest him (within 6): all the way where his steps come within 8 of the goal, else as far as the cell that leaves him the least to it, part way, the rest priced as ground off his roads. Leg ends every 8 cells and at each height change of 2; null when it takes him no nearer. It was read by index, nearest cell to nearest cell: World 21's trail is two walks, the cell by the portal (3803) and the cell by pile B (3797) had his death's 118-block jump between them, "a gap", null with no line, and the walk was a search through rock, ~103 s against the plan's ~57 s (rehearsed 12-16 03:51:58; stage 2484). */
    private static int seamSaid = -100000;
    static Plan trail(ClaudeEntity g, BlockPos from, BlockPos to) {
        long t0 = System.nanoTime(); List<BlockPos> tr = Route.wayBack(g, Integer.MAX_VALUE); if (tr.size() < 2) return null; java.util.Collections.reverse(tr); // (oldest first, the order he walked it, as trailReach reads it: newest first every drop he took read as a climb of 2+, no step, and his trail broke at each one; 48, 40, 11 -> 48, 37, 12 off his bridge, rehearsal 12-16 12:19:56, stage 2470)
        int ia = -1, ib = -1; double da = Double.MAX_VALUE, db = Double.MAX_VALUE;
        for (int i = 0; i < tr.size(); i++) { BlockPos q = tr.get(i); double a = q.distSqr(from), b = q.distSqr(to); if (a < da) { da = a; ia = i; } if (b < db) { db = b; ib = i; } }
        if (da > 36 || ia == ib) return null;
        Map<BlockPos, Double> dist = new HashMap<>(); Map<BlockPos, BlockPos> prev = new HashMap<>(); com.claudemod.entity.life.TripPlan.trailReach(g, com.claudemod.entity.life.PortalMap.dim(g.level()), tr, ia, dist, prev);
        boolean whole = dist.keySet().stream().anyMatch(q -> q.distSqr(to) <= 64); double off = offRoad(g), ev = Double.MAX_VALUE; BlockPos end = null; // (his steps come to the goal: all the way on them, as the plan's leg, never off them through ground nobody has seen)
        for (var e : dist.entrySet()) { BlockPos q = e.getKey(); if (whole && q.distSqr(to) > 64) continue; double v = e.getValue() + h(q.getX(), q.getY(), q.getZ(), to) * off; if (v < ev) { ev = v; end = q; } } // (where he leaves his trail: the cell his steps and the ground off them make quickest)
        if (db <= 64 && !whole && (g.tickCount - seamSaid > 600 || g.tickCount < seamSaid)) { seamSaid = g.tickCount; // (said once in 30 s: every plan of the walk reads it)
            BlockPos e0 = end == null ? tr.get(ia) : end, q = null; double qd = Double.MAX_VALUE; Map<BlockPos, Double> distB = new HashMap<>(); com.claudemod.entity.life.TripPlan.trailReach(g, com.claudemod.entity.life.PortalMap.dim(g.level()), tr, ib, distB, new HashMap<>());
            for (BlockPos c : distB.keySet()) { double dd = c.distSqr(e0); if (dd < qd) { qd = dd; q = c; } } // (where the walk at the goal comes nearest the end of his steps from here: the real break. The first gap by index was a cell walked back over, its old place in the order left empty: "a seam at 84,35,51 -> 84,35,44, 7 apart", rehearsal 12-16 12:20:55, one bridge walked out and back, joined by its cells side by side)
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: his trail comes within {} of the goal at {}, not by his own steps from here: {}; along it as far as {} (NetherRoute.trail)", from.toShortString(), to.toShortString(), (int) Math.sqrt(db), tr.get(ib).toShortString(), q == null ? "no step of his joins the two walks" : "the walk that reaches it comes nearest at " + q.toShortString() + ", " + (int) Math.sqrt(qd) + " from " + e0.toShortString() + " (a death, a portal or ground he never walked between them)", end == null || end.equals(tr.get(ia)) ? "nowhere: no nearer by it" : end.toShortString() + ", " + (int) Math.sqrt(end.distSqr(to)) + " off the goal"); }
        if (end == null || end.equals(tr.get(ia))) return null;
        List<BlockPos> path = new ArrayList<>(); for (BlockPos q = end; ; q = prev.get(q)) { path.add(q); if (q.equals(tr.get(ia))) break; } java.util.Collections.reverse(path);
        Reader rd = reader(g); int climb = 0, since = 0; double s = Math.sqrt(da) * WALK + dist.get(end) + (whole ? 0 : offS(g, rd, end, to)); List<BlockPos> legs = new ArrayList<>(); BlockPos at = path.get(0), lastEnd = at;
        double hits = 0, blazeS = 0, fortS = 0, risk = 0; if (rd != null) { rd.to = to; // (what lives along it, priced as the search beside it prices its own way: by his steps alone his old way past the spawner was "~50 s" against the search's ~207, and at 9 health with nothing to eat it took him back among its blazes, death 7, dragon run 13:42:31-13:44:15 12-22; stage 3105)
            for (int i = 1; i < path.size(); i++) { BlockPos q = path.get(i); if (!rd.loaded(q.getX(), q.getZ())) continue; double st = dist.get(q) - dist.get(path.get(i - 1)); hits += st * rd.rate(q.getX(), q.getY(), q.getZ()); blazeS += st * rd.blazesSee(q.getX(), q.getY(), q.getZ()); if (rd.fortGround(q.getX(), q.getY(), q.getZ())) fortS += st; }
            risk = rd.riskS(hits, blazeS, fortS); s += risk; }
        for (int i = 1; i < path.size(); i++) { BlockPos q = path.get(i); climb += Math.max(0, q.getY() - at.getY());
            if (++since >= 8 || i == path.size() - 1 || Math.abs(q.getY() - lastEnd.getY()) >= 2) { legs.add(q); lastEnd = q; since = 0; }
            at = q; }
        if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: along his trail, {} cells, {} legs, ~{} s{}{} (the straight sprint ~{} s; {} ms) (NetherRoute.trail)", from.toShortString(), to.toShortString(), path.size() - 1, legs.size(), (int) s, risk < 1 ? "" : ", ~" + (int) risk + " of it for what's along it (" + (int) blazeS + " s in blazes' sight, " + (int) fortS + " s on fortress ground)", whole ? "" : ", part way: to " + end.toShortString() + ", the " + (int) Math.sqrt(end.distSqr(to)) + " past it as ground off his roads", (int) h(from.getX(), from.getY(), from.getZ(), to), (System.nanoTime() - t0) / 1000000);
        return new Plan(legs, !whole, s, 0, 0, climb, 0, (System.nanoTime() - t0) / 1000000);
    }

    /** Along his highways on record (PortalMap segments, kept over restarts): onto the one he's by, along them and across their joins (the turn, a staircase), off by the goal; null when he or the goal isn't by one. */
    /** Off his highway: the search to the point of a segment where the way costs least (the climb or dig to it priced at a dig a block, then along it), then along it; null when none is within nether.highway_reach (48) or the search can't reach it whole. */
    static Plan ontoHighway(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to) {
        BlockPos best = null; double bc = Double.MAX_VALUE; Plan bh = null; double reach = h(from.getX(), from.getY(), from.getZ(), to) / WALK; // (any highway nearer than the goal itself: the price decides, not a fixed 48; live 15:05-15:10 11-10 ~100 off his highway to the fortress, 200+ blocks tunnelled and two lava crossings beside it, D2D review-8/9, stage 1466)
        for (var sg : com.claudemod.entity.life.PortalMap.net(g).segments) { if (!com.claudemod.entity.life.PortalMap.NETHER.equals(sg.dim)) continue;
            BlockPos q = feet(sg, Math.max(sg.lo(), Math.min(sg.hi(), along(sg, from)))); double d = Math.sqrt(q.distSqr(from)); if (d > reach) continue;
            Plan hw = highway(g, q, to, false); if (hw == null) continue;
            double c = d * com.claudemod.entity.life.Weights.w("nether.onto_highway_s_per_block", 1.0) + hw.seconds(); if (c < bc) { bc = c; best = q; bh = hw; } }
        if (best == null) { if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: no highway of his on record nearer than the goal ({}) with a way along it to it (NetherRoute.ontoHighway)", from.toShortString(), to.toShortString(), (int) reach); return null; }
        Plan s = search(g, level, from, best, true); if (s == PENDING) return PENDING; boolean q1 = quiet; quiet |= sliced && fromMemory; try { // (answered from memory, the plan made again a tick later: said when it was made; "3 times in 0 s", stage 2469)
        if (s == null) { if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: onto his highway at {}: the search found no way (NetherRoute.ontoHighway)", from.toShortString(), to.toShortString(), best.toShortString()); return null; }
        if (s.partial()) { // into rock he hasn't seen: the rest to the highway priced as Nether ground, the plan walked as far as it goes and made again from there (Loops' sink 3, live 17:00:19 11-09: the whole highway dropped, a 1566-dig bore priced and his pile abandoned; stage 1315)
            BlockPos end = s.legs().isEmpty() ? from : s.legs().get(s.legs().size() - 1); double rest = offS(g, reader(g), end, best);
            if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: onto his highway at {}: the search got only part way, to {} (~{} s), the rest to it ~{} s as Nether ground, then along it ({} legs, ~{} s) (NetherRoute.ontoHighway)", from.toShortString(), to.toShortString(), best.toShortString(), end.toShortString(), (int) s.seconds(), (int) rest, bh.legs().size(), (int) bh.seconds());
            return new Plan(new ArrayList<>(s.legs()), true, s.seconds() + rest + bh.seconds(), s.digs(), s.puts(), s.climb() + bh.climb(), s.nodes(), s.ms() + bh.ms()); }
        List<BlockPos> legs = new ArrayList<>(s.legs()); legs.addAll(bh.legs());
        if (!quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: onto his highway at {} (~{} s: {} dug, {} put, {} up), then along it ({} legs, ~{} s) (NetherRoute.ontoHighway)", from.toShortString(), to.toShortString(), best.toShortString(), (int) s.seconds(), s.digs(), s.puts(), s.climb(), bh.legs().size(), (int) bh.seconds());
        return new Plan(legs, bh.partial(), s.seconds() + bh.seconds(), s.digs(), s.puts(), s.climb() + bh.climb(), s.nodes(), s.ms() + bh.ms());
        } finally { quiet = q1; }
    }

    /** The way from {@code from} to {@code to} in the Nether priced off his records alone (no search: the far side of a portal isn't loaded): onto the highway segment nearest, as Nether ground, then along his highways, or straight as Nether ground, the cheaper; recover_drops prices the Nether run with it from the Overworld side (stage 1315). */
    public static double priceS(ClaudeEntity g, BlockPos from, BlockPos to) {
        double best = offS(g, reader(g), from, to);
        Plan hw = highway(g, from, to, false, true); if (hw != null) best = Math.min(best, hw.seconds()); // (onto any road of his as Nether ground, all in one search: one search per road froze the server ~1.5 s every 10 s with 120 on record, live 08:44-10:02 11-29; stage 1816)
        return best;
    }

    static Plan highway(ClaudeEntity g, BlockPos from, BlockPos to, boolean log) { return highway(g, from, to, log, false); }
    /** anyEntry: onto any segment from {@code from} as Nether ground (h x offRoad), not only one within 4 of him. */
    static Plan highway(ClaudeEntity g, BlockPos from, BlockPos to, boolean log, boolean anyEntry) {
        long t0 = System.nanoTime(); List<com.claudemod.entity.life.PortalMap.Segment> segs = new ArrayList<>(); Reader rd = reader(g);
        for (var sg : com.claudemod.entity.life.PortalMap.net(g).segments) if (com.claudemod.entity.life.PortalMap.NETHER.equals(sg.dim)) segs.add(sg);
        if (segs.isEmpty()) return null;
        List<BlockPos> pt = new ArrayList<>(); List<Integer> on = new ArrayList<>(); // nodes: 0 him, 1 the goal, then points on segments (which segment)
        pt.add(from); on.add(-1); pt.add(to); on.add(-1);
        for (int i = 0; i < segs.size(); i++) { var sg = segs.get(i);
            pt.add(feet(sg, sg.lo())); on.add(i); pt.add(feet(sg, sg.hi())); on.add(i);
            for (BlockPos p : new BlockPos[] {from, to}) { BlockPos q = feet(sg, Math.max(sg.lo(), Math.min(sg.hi(), along(sg, p)))); if (p == to || anyEntry && p == from || Math.abs(across(sg, p) - sg.line()) <= sg.width + 1 && Math.abs(p.getY() - q.getY()) <= 3 && Math.sqrt(p.distSqr(q)) <= (p == from ? 4 : 8)) { pt.add(q); on.add(i); } } }
        for (int i = 0; i < segs.size(); i++) for (int e = 0; e < 2; e++) { var si = segs.get(i); BlockPos end = feet(si, e == 0 ? si.lo() : si.hi()); // a T: a road's end by another's side (a path joined to his highway part way along it)
            for (int j = 0; j < segs.size(); j++) { if (j == i) continue; var sj = segs.get(j); BlockPos q = feet(sj, Math.max(sj.lo(), Math.min(sj.hi(), along(sj, end)))); if (q.distSqr(end) <= 36) { pt.add(q); on.add(j); } } }
        { var st = com.claudemod.entity.life.PortalMap.net(g).stairs; // his staircases: each a link between the two runs it joins
          for (int k = 0; k < st.size(); k++) for (BlockPos e : st.get(k)) { pt.add(e); on.add(-10 - k);
              for (int j = 0; j < segs.size(); j++) { var sj = segs.get(j); BlockPos q = feet(sj, Math.max(sj.lo(), Math.min(sj.hi(), along(sj, e)))); if (q.distSqr(e) <= 4) { pt.add(q); on.add(j); } } } }
        int n = pt.size(); double[] dist = new double[n]; int[] prev = new int[n]; boolean[] done = new boolean[n]; java.util.Arrays.fill(dist, Double.MAX_VALUE); java.util.Arrays.fill(prev, -1); dist[0] = 0;
        for (int it = 0; it < n; it++) { int u = -1; for (int k = 0; k < n; k++) if (!done[k] && dist[k] < Double.MAX_VALUE && (u < 0 || dist[k] < dist[u])) u = k; if (u < 0 || u == 1) break; done[u] = true;
            for (int v = 0; v < n; v++) { if (v == u || done[v]) continue; BlockPos a = pt.get(u), b = pt.get(v); double d = Math.sqrt(a.distSqr(b)), c;
                if (on.get(u) >= 0 && on.get(u).equals(on.get(v))) c = d * WALK; // along one segment
                else if (on.get(u) <= -10 && on.get(u).equals(on.get(v))) c = (Math.abs(b.getX() - a.getX()) + Math.abs(b.getZ() - a.getZ())) * WALK + Math.max(0, b.getY() - a.getY()) * 0.5; // down or up his staircase
                else if ((on.get(u) <= -10 && on.get(v) >= 0 || on.get(v) <= -10 && on.get(u) >= 0) && d <= 2) c = d * WALK; // off the staircase onto the run it joins
                else if (u == 0 && on.get(v) >= 0 && d <= 4 || v == 1 && on.get(u) >= 0 && d <= 8) c = d * WALK + Math.max(0, b.getY() - a.getY()) * 0.5; // onto it by him, off it by the goal
                else if (anyEntry && u == 0 && on.get(v) >= 0) c = offS(g, rd, a, b); // onto it anywhere, the way to it as Nether ground (priceS)
                else if (v == 1 && on.get(u) >= 0) c = offS(g, rd, a, b); // off it anywhere: the rest priced as Nether ground with no way of his yet (the straight line alone is never dearer than the road: every plan left it at his feet), and planned from there (D2D 11-08: off only within 8 of the goal, a goal past the road's end got no highway at all; stage 1192)
                else if (on.get(u) >= 0 && on.get(v) >= 0 && d <= 6) c = d * WALK + Math.max(0, b.getY() - a.getY()) * 0.5; // a join: the turn, a staircase between two runs
                else c = -1;
                if (c >= 0 && dist[u] + c < dist[v]) { dist[v] = dist[u] + c; prev[v] = u; } } }
        if (prev[1] < 0) return null;
        List<Integer> path = new ArrayList<>(); for (int k = 1; k >= 0; k = prev[k]) path.add(0, k);
        List<BlockPos> legs = new ArrayList<>(); int climb = 0;
        for (int i = 1; i < path.size() - 1; i++) { BlockPos a = pt.get(path.get(i - 1)), b = pt.get(path.get(i)); climb += Math.max(0, b.getY() - a.getY());
            if (on.get(path.get(i - 1)) >= 0 && on.get(path.get(i - 1)).equals(on.get(path.get(i)))) { int len = (int) Math.round(Math.sqrt(a.distSqr(b))); for (int k = 8; k < len; k += 8) legs.add(new BlockPos(a.getX() + (b.getX() - a.getX()) * k / len, b.getY(), a.getZ() + (b.getZ() - a.getZ()) * k / len)); }
            if (legs.isEmpty() || !legs.get(legs.size() - 1).equals(b)) legs.add(b); }
        boolean offRoad = Math.sqrt(pt.get(path.get(path.size() - 2)).distSqr(to)) > 8; // (the road ends short of the goal: the plan stops at the exit, the rest planned from there)
        if (legs.isEmpty() || offRoad && legs.get(legs.size() - 1).distSqr(from) <= 8 * 8) return null; // (already at the exit: nothing to ride)
        if (log && !quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: along his highway on record, {} legs, ~{} s (the straight sprint ~{} s) (NetherRoute.highway)", from.toShortString(), to.toShortString(), legs.size(), (int) dist[1], (int) h(from.getX(), from.getY(), from.getZ(), to));
        return new Plan(legs, offRoad, dist[1], 0, 0, climb, 0, (System.nanoTime() - t0) / 1000000);
    }
    /** A point of his road tree: his highway runs from that portal to within 8 of it, whole (the user 11-10: "each poi should branch off the existing highway"). */
    public static boolean onTree(ClaudeEntity g, BlockPos portalAt, BlockPos p) { Plan hp = highway(g, portalAt, p, false); return hp != null && !hp.partial(); }
    /** Where a road to {@code dest} leaves this segment, and the axis it leaves along: square off it where dest is beside it, on from its end where dest is past it; null when dest is on its line already. */
    public static Object[] branchPoint(com.claudemod.entity.life.PortalMap.Segment s, BlockPos dest) {
        int al = along(s, dest); if (al >= s.lo() && al <= s.hi()) return across(s, dest) == s.line() ? null : new Object[] {feet(s, al), s.axis == net.minecraft.core.Direction.Axis.X ? net.minecraft.core.Direction.Axis.Z : net.minecraft.core.Direction.Axis.X};
        return new Object[] {feet(s, al < s.lo() ? s.lo() : s.hi()), s.axis}; }
    static int along(com.claudemod.entity.life.PortalMap.Segment s, BlockPos p) { return s.axis == net.minecraft.core.Direction.Axis.X ? p.getX() : p.getZ(); }
    static int across(com.claudemod.entity.life.PortalMap.Segment s, BlockPos p) { return s.axis == net.minecraft.core.Direction.Axis.X ? p.getZ() : p.getX(); }
    /** The feet cell on a segment's line at that point along it. */
    static BlockPos feet(com.claudemod.entity.life.PortalMap.Segment s, int al) { return s.axis == net.minecraft.core.Direction.Axis.X ? new BlockPos(al, s.y() + 1, s.line()) : new BlockPos(s.line(), s.y() + 1, al); }

    /** Floors he looked for from the edge and still couldn't see (cell key -> tick): no node there till he sees it (D2D review 150220-35, live 14:53-15:01 11-12; stage 1671). */
    private static final java.util.WeakHashMap<ClaudeEntity, Map<BlockPos, Integer>> UNSEEN_FLOORS = new java.util.WeakHashMap<>();
    /** The unseen floors he's gone to look at: {floor cell, tick, where he planned the look from} (a second look from somewhere else, still unseen, rules it out: live 16:10-16:15 11-12, stage 1674). */
    private static final java.util.WeakHashMap<ClaudeEntity, List<long[]>> LOOKS = new java.util.WeakHashMap<>();
    private static boolean unseenFloorOut(ClaudeEntity g, int x, int y, int z) { var m = UNSEEN_FLOORS.get(g); if (m == null) return false; for (var e : m.entrySet()) { BlockPos q = e.getKey(); if (g.tickCount - e.getValue() < 20 * 120 && g.tickCount >= e.getValue() && Math.abs(q.getX() - x) <= 1 && Math.abs(q.getY() - y) <= 1 && Math.abs(q.getZ() - z) <= 1) return true; } return false; }
    private static final Plan RETRY = new Plan(List.of(), true, 0, 0, 0, 0, 0, 0);
    private static Plan search(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, boolean entering) {
        if (sliced && !pricing) return searchSliced(g, level, from, to, entering);
        Plan p = RETRY; for (int i = 0; i < 4 && p == RETRY; i++) p = searchOnce(g, level, from, to, entering);
        return p == RETRY ? null : p;
    }
    private static Plan searchOnce(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, boolean entering) { return new Run(g, level, from, to, entering).step(Long.MAX_VALUE); }

    /** A walk's search still being made, a slice a tick (searchSliced): ask again next tick. */
    public static final Plan PENDING = new Plan(List.of(), true, 0, 0, 0, 0, 0, 0);
    /** His walk's own searches (WorkGoal.routeOut sets it round Route.expand) spread over ticks: at most nether.slice_ms of search a tick, the rest next tick, PENDING till done; the time cap counts his search time, not the ticks it spans. The same leg asked again with no walk of his failed since is answered from memory for nether.reuse_s. Any other caller searches whole, as before (Day to Day 12-16, rehearsal wip/reh-r7d-1.log 08:48-08:54: 2.3-3.7 s of search in one tick, "Can't keep up! ... 1051 ticks behind", the same leg searched 14 times in 47 s; stage 2469). */
    public static boolean sliced;
    static boolean quiet; // (a sliced plan asked again in the next tick: its trail and highway lines said once)
    private static boolean fromMemory; // (the last sliced search answered from memory: its lines were said when it was made)
    private static final java.util.WeakHashMap<ClaudeEntity, Map<String, Run>> RUNS = new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<ClaudeEntity, java.util.ArrayDeque<Object[]>> RAN = new java.util.WeakHashMap<>(); // the last 8 finished: {key, plan, tick}
    private static final java.util.WeakHashMap<ClaudeEntity, long[]> SLICE_USED = new java.util.WeakHashMap<>(); // {tick, ns of search in it}
    /** A sliced search from here was asked for last tick and isn't done. */
    static boolean pendingFrom(ClaudeEntity g, BlockPos from) { var runs = RUNS.get(g); if (runs == null) return false; for (Run r0 : runs.values()) if (r0.from.equals(from) && g.tickCount - r0.lastTick <= 1 && g.tickCount >= r0.lastTick) return true; return false; }
    private static Plan searchSliced(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, boolean entering) {
        var wf = g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK); int lastFail = 0; if (wf != null) for (int v : wf.values()) lastFail = Math.max(lastFail, v);
        String key = to.asLong() + "|" + entering + "|" + capped + "|" + (wf == null ? 0 : wf.size()) + "@" + lastFail; int tick = g.tickCount; // (a walk of his failed since: searched again, round it) // (by its goal: a run goes on from where it began while he takes the straight line toward it, WorkGoal.routeOut)
        var ran = RAN.computeIfAbsent(g, k -> new java.util.ArrayDeque<>());
        fromMemory = false; for (Object[] f0 : ran) { BlockPos at = BlockPos.of((long) f0[3]); if (f0[0].equals(key) && (at.equals(from) || !(boolean) f0[4] && at.closerThan(from, ON_WAY)) && tick >= (int) f0[2] && tick - (int) f0[2] <= 20 * com.claudemod.entity.life.Weights.w("nether.reuse_s", 30)) { fromMemory = true; f0[3] = from.asLong(); f0[4] = Boolean.TRUE; return (Plan) f0[1]; } } // (asked again from here; or found while he walked toward it, not handed out yet)
        var runs = RUNS.computeIfAbsent(g, k -> new HashMap<>()); runs.values().removeIf(r0 -> tick - r0.lastTick > 20 * 10 || tick < r0.lastTick);
        long[] u = SLICE_USED.computeIfAbsent(g, k -> new long[] {-1, 0}); if (u[0] != tick) { u[0] = tick; u[1] = 0; }
        while (true) {
            long left = (long) (com.claudemod.entity.life.Weights.w("nether.slice_ms", 15) * 1e6) - u[1]; if (left <= 0) return PENDING;
            long t0 = System.nanoTime(); Run run = runs.get(key); if (run != null && !run.from.closerThan(from, ON_WAY)) { runs.remove(key); run = null; } // (he's come further than its start: searched again from here)
            if (run == null) { run = new Run(g, level, from, to, entering); run.firstTick = tick; runs.put(key, run); }
            run.lastTick = tick; Plan p = run.step(t0 + left);
            if (p == RETRY && run.tries < 3) { Run nr = new Run(g, level, from, to, entering); nr.tries = run.tries + 1; nr.firstTick = run.firstTick; nr.lastTick = tick; nr.spentNs += run.spentNs; runs.put(key, nr); u[1] += System.nanoTime() - t0; continue; } // (a look first, then the search again: as search() does)
            u[1] += System.nanoTime() - t0;
            if (p == PENDING) return PENDING;
            runs.remove(key); Plan out = p == RETRY ? null : p;
            ran.addFirst(new Object[] {key, out, tick, from.asLong(), Boolean.TRUE}); while (ran.size() > 8) ran.removeLast();
            if (tick > run.firstTick) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: searched over {} ticks, {} ms of search, {} ms a tick at most (NetherRoute.searchSliced)", from.toShortString(), to.toShortString(), tick - run.firstTick + 1, run.spentNs / 1_000_000, (int) com.claudemod.entity.life.Weights.w("nether.slice_ms", 15));
            return out;
        }
    }
    static final double ON_WAY = 16; // (a run goes on, and its plan is his, within this of where it began)
    /** WorkGoal.routeOut: his walk's search for this goal goes on a slice a tick while he takes the straight line toward it (his pile's clock running), not only when the walk asks. */
    public static void onTheWay(ClaudeEntity g, BlockPos to) { var runs = RUNS.get(g); if (runs != null) for (var e : runs.entrySet()) if (e.getKey().startsWith(to.asLong() + "|") || e.getValue().lastTick == g.tickCount) e.getValue().onWay = true; } // (and any asked for this walk this tick: the road's search onto his highway too, which crawled 15 ms an ask while he stepped; stage 2471)
    /** Each tick of his work (WorkGoal): a slice of any search on the way (onTheWay) not asked this tick; done, its plan waits in memory for the walk's next ask (searchSliced). */
    public static void tickPending(ClaudeEntity g) {
        var runs = RUNS.get(g); if (runs == null || runs.isEmpty()) return; int tick = g.tickCount;
        long[] u = SLICE_USED.computeIfAbsent(g, k -> new long[] {-1, 0}); if (u[0] != tick) { u[0] = tick; u[1] = 0; }
        for (var it = runs.entrySet().iterator(); it.hasNext(); ) { var e = it.next(); Run run = e.getValue(); if (!run.onWay || run.lastTick == tick) continue;
            long left = (long) (com.claudemod.entity.life.Weights.w("nether.slice_ms", 15) * 1e6) - u[1]; if (left <= 0) return;
            long t0 = System.nanoTime(); Plan p = run.step(t0 + left); u[1] += System.nanoTime() - t0;
            if (p == PENDING) continue;
            it.remove(); if (p == RETRY) continue; // (a look first: the walk's next ask searches again from where he is)
            var ran = RAN.computeIfAbsent(g, k -> new java.util.ArrayDeque<>()); ran.addFirst(new Object[] {e.getKey(), p, tick, run.from.asLong(), Boolean.FALSE}); while (ran.size() > 8) ran.removeLast();
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: searched over {} ticks while he took the straight line, {} ms of search (NetherRoute.tickPending)", run.from.toShortString(), run.to.toShortString(), tick - run.firstTick + 1, run.spentNs / 1_000_000); }
    }
    /** One search, its state kept between slices. */
    private static final class Run {
        final ClaudeEntity g; final BlockPos from, to; final boolean pricing; final Reader r; final double hf; final Node start; final long capNs; final int budget, edgeNodes;
        final PriorityQueue<Node> open = new PriorityQueue<>((a, b) -> Double.compare(a.f, b.f)); final it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap best = new it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap(); { best.defaultReturnValue(Double.NaN); } // (primitive keys: boxed Longs in HashMaps were 62% of the search, stage 2470)
        Node near; double nearH; int expanded = 0, tries, firstTick, lastTick; boolean edge = false, outOfTime = false, edgeStop = false, onWay; long spentNs, sliceT0; final boolean restPriced = NetherRoute.pricingMs > 0;
        Run(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, boolean entering) {
            long t0 = System.nanoTime(); this.g = g; this.from = from; this.to = to; this.pricing = NetherRoute.pricing;
            if (!pricing) com.claudemod.entity.life.FarSight.lookAllRound(g, level); // (a look all round first: the way is planned over what he sees)
            r = new Reader(g, level); r.to = to; r.entering = entering;
            hf = 1 + r.minRate() * r.hitS(); // (each second in the open costs at least the least risky land's hits at his health now: the estimate keeps up, still under the true cost)
            start = new Node(from.getX(), from.getY(), from.getZ(), 0, h(from.getX(), from.getY(), from.getZ(), to) * hf, null, 0, 0);
            open.add(start); best.put(key(start.x, start.y, start.z), 0.0);
            near = start; nearH = start.f + Math.abs(start.y - to.getY()) * WALK;
            budget = testBudget > 0 ? testBudget : (int) com.claudemod.entity.life.Weights.w("nether.route_budget", BUDGET);
            capNs = pricing ? (long) ((pricingMs > 0 ? pricingMs : com.claudemod.entity.life.Weights.w("trip.route_ms", 20)) * 1e6) : capped && !NetherRoute.sliced ? (long) (com.claudemod.entity.life.Weights.w("nether.route_ms", 200) * 1e6) : Long.MAX_VALUE; // (sliced: the whole budget, 15 ms a tick; capped at 200 ms it stopped at 512 nodes and each part way pointed somewhere new, rehearsal 12-16 12:20:44-12:21:15, stage 2470)
            edgeNodes = NetherRoute.sliced && !pricing ? (int) com.claudemod.entity.life.Weights.w("nether.edge_nodes", 2000) : Integer.MAX_VALUE; // (his walk's search once its land runs out short of the goal: no whole way to find, the part way is all it gives, and the whole budget there was 12001 nodes, ~100 ticks a search; three fortress ends in a row past routeOut's 10 s, stage 538. Nodes, not the clock: a busy server shrinks a clock, Day to Day 12-16)
            spentNs = System.nanoTime() - t0;
        }
        long searchNs() { return spentNs + System.nanoTime() - sliceT0; }
        /** The way on from where a capped search stopped, priced as the search prices ground: a straight line to the goal, each block walked where his cells are open and dug where they're rock (rock he hasn't seen is netherrack), land not loaded as Nether ground (offRoad), lava or a chest on it three walks. So the whole price hardly moves with how far the search got in its time: it was the rest as open ground, ~114 s sealed in rock against ~147 s searched whole (stage 1315). */
        double restS(Node a) {
            int dx = to.getX() - a.x, dy = to.getY() - a.y, dz = to.getZ() - a.z, n = Math.max(1, Math.max(Math.abs(dy), Math.max(Math.abs(dx), Math.abs(dz)))); double s = 0, off = offRoad(g);
            double extra = com.claudemod.entity.life.Weights.w("netherroute.dig_extra_s", 1.0); int py = a.y;
            for (int k = 1; k <= n; k++) { int x = a.x + dx * k / n, y = a.y + dy * k / n, z = a.z + dz * k / n; s += y > py ? CLIMB : y < py ? DESCEND : 0; py = y; // (as move: a block up a climb, down a step dug)
                if (!r.loaded(x, z)) { s += WALK * off; continue; }
                double d0 = r.dig(x, y, z), d1 = r.dig(x, y + 1, z); s += d0 < 0 || d1 < 0 ? 3 * WALK : WALK + (d0 > 0 ? d0 + extra : 0) + (d1 > 0 ? d1 + extra : 0); } // (each cell dug its swing and the extra move charges)
            return s;
        }
        long t0e() { return System.nanoTime() - searchNs(); } // (done's clock: the search's own time, not the ticks it spans)
        /** On until done or the clock passes {@code until}: PENDING then, the state kept for the next slice. */
        Plan step(long until) {
            sliceT0 = System.nanoTime();
            try {
            while (!open.isEmpty()) {
                if (until != Long.MAX_VALUE && (expanded & 7) == 0 && System.nanoTime() > until) return PENDING;
                if (!(expanded++ < budget)) break;
                if ((expanded & (pricing ? 7 : 63)) == 0 && searchNs() > capNs && (pricing || stepNearer(near, start, from, to))) { outOfTime = true; break; }
                if (edge && expanded >= edgeNodes && stepNearer(near, start, from, to)) { edgeStop = true; break; } // (its land ran out: the part way it has, once a step nearer) // (pricing: the clock looked at every 8 nodes, each one's cells read by a ray from his eye: at 64 one search ran 182 ms past its 20) // (a part-way end a step nearer, across or in height, in hand: no more thinking in this tick; waiting for one 12 nearer held it 2.4 s in stage 1430. With none, on to the budget as before: a "no way" there sent him boring)
                Node n = open.poll();
                double was = best.get(key(n.x, n.y, n.z)); if (!Double.isNaN(was) && was < n.g - 1e-9) continue;
                double hz = Math.hypot(n.x - to.getX(), n.z - to.getZ());
                if (hz <= 8 && Math.abs(n.y - to.getY()) <= 6 && (r.stand(n.x, n.y, n.z) || r.standNear(n.x, n.y, n.z))) return pricing ? new Plan(List.of(new BlockPos(n.x, n.y, n.z)), false, n.g, n.digs, n.puts, 0, expanded, searchNs() / 1000000) : done(r, n, false, expanded, t0e(), from, to);
                double hn = h(n.x, n.y, n.z, to) + Math.abs(n.y - to.getY()) * WALK; if (hn < nearH) { nearH = hn; near = n; } // (any node the moves reach: a tunnel's end is stood on once dug; counting only cells standable as they are, a way through rock never made headway and "no way in the loaded land" came back every few seconds, D2D live 14:00, stage 910) // ponytail: the part-way end counts height off the goal as a full walk each way (live 16:38: h's 0.15 a block down made the column 42 over the goal "nearest", 23 pillared up to then come 42 down)
                { double[] dn = r.downHis(n.x, n.y, n.z); // straight down his own tower
                  if (dn != null) { int ny = (int) dn[0]; double ng = n.g + dn[1]; long k = key(n.x, ny, n.z); double b0 = best.get(k);
                      if (Double.isNaN(b0) || b0 > ng) { best.put(k, ng); open.add(new Node(n.x, ny, n.z, ng, ng + 1.3 * h(n.x, ny, n.z, to) * hf, n, n.digs + (int) dn[2], n.puts)); } } }
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int cx = n.x + dx * S, cz = n.z + dz * S;
                    if (!r.loaded(cx, cz)) { edge = true; continue; }
                    for (int ny : r.heights(cx, n.y, cz)) {
                        double[] c = r.move(n.x, n.y, n.z, cx, ny, cz);
                        if (c == null) continue;
                        if (n.puts + c[2] > r.blocks) continue; // (blocks he hasn't got: no bridge, no pillar)
                        double ng = n.g + c[0];
                        long k = key(cx, ny, cz); double b0 = best.get(k);
                        if (!r.known(cx, ny - 1, cz) && unseenFloorOut(g, cx, ny, cz)) continue; // (its floor unseen from the edge he looked from)
                        if (!Double.isNaN(b0) && b0 <= ng) continue;
                        best.put(k, ng);
                        open.add(new Node(cx, ny, cz, ng, ng + 1.3 * h(cx, ny, cz, to) * hf, n, n.digs + (int) c[1], n.puts + (int) c[2]));
                    }
                }
            }
            if (near != start && (edge || open.isEmpty() || expanded >= budget || outOfTime) && (outOfTime || edgeStop || Math.hypot(near.x - to.getX(), near.z - to.getZ()) < Math.hypot(from.getX() - to.getX(), from.getZ() - to.getZ()) - 12)) {
                if (pricing) { boolean whole = restPriced && outOfTime; return new Plan(List.of(new BlockPos(near.x, near.y, near.z)), !whole, near.g + (whole ? restS(near) : 0), near.digs, near.puts, 0, expanded, searchNs() / 1000000); } // (travel's price: the rest as the search prices it, not as open ground)
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: {} (searched {} nodes): as far as {} for now, planned again from there (NetherRoute.plan)", from.toShortString(), to.toShortString(), outOfTime ? "out of time (" + searchNs() / 1000000 + " ms)" : edge ? "the land past it isn't loaded" : "no whole way in the budget", expanded, new BlockPos(near.x, near.y, near.z).toShortString());
                return done(r, near, true, expanded, t0e(), from, to);
            }
            if (!pricing) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: no way in the loaded land ({} nodes searched, {} ms){} (NetherRoute.plan)", from.toShortString(), to.toShortString(), expanded, searchNs() / 1000000, edge ? "; the land runs out short of it" : "");
            return null;
            } finally { spentNs += System.nanoTime() - sliceT0; }
        }
    }

    /** The search's nearest end so far is a grid step nearer the goal than he is, across or in height (stage 1430: the goal 32 down, the first ends found were on the way down). */
    private static boolean stepNearer(Node near, Node start, BlockPos from, BlockPos to) { return near != start && (Math.hypot(near.x - to.getX(), near.z - to.getZ()) < Math.hypot(from.getX() - to.getX(), from.getZ() - to.getZ()) - S || Math.abs(near.y - to.getY()) < Math.abs(from.getY() - to.getY()) - S); }

    private static Plan done(Reader r, Node end, boolean partial, int nodes, long t0, BlockPos from, BlockPos to) {
        List<Node> path = new ArrayList<>(); for (Node k = end; k != null; k = k.from) path.add(k);
        java.util.Collections.reverse(path);
        for (int i = 1; i < path.size(); i++) if (!r.known(path.get(i).x, path.get(i).y, path.get(i).z) || r.known(path.get(i).x, path.get(i).y, path.get(i).z) && !r.solid(path.get(i).x, path.get(i).y, path.get(i).z) && !r.known(path.get(i).x, path.get(i).y - 1, path.get(i).z)) { // into ground he hasn't seen: a leg into it, then a look and the plan again from there (what he sees there decides the rest)
            boolean noFloor = r.known(path.get(i).x, path.get(i).y, path.get(i).z); /* open air he sees, its floor unseen (a cell in rock he hasn't seen is a bore, the old rule: stage 910) */ // a floor he hasn't seen (the open air over it in view): no leg ends on it, the legs stop at the edge he looks down from (reviews 75, 138 11-10: legs on "Air (unseen, read as netherrack)" over 26-37 drops; stage 1472)
            if (noFloor) { // a look already made at this floor, from somewhere else, and still unseen: ruled out, the search again (live 16:10-16:15 11-12: 516 plans to the edge from one side, 506 back from the other, the floor 9 under the ground he stood on; stage 1674)
                Node b0 = path.get(i), s00 = path.get(0); BlockPos nb = new BlockPos(b0.x, b0.y, b0.z), st0 = new BlockPos(s00.x, s00.y, s00.z);
                var looks = LOOKS.computeIfAbsent(r.g, q -> new ArrayList<>()); looks.removeIf(e -> r.g.tickCount - e[1] > 20 * 60 || r.g.tickCount < e[1]);
                long[] was = looks.stream().filter(e -> BlockPos.of(e[0]).closerThan(nb, 2.5) && !BlockPos.of(e[2]).closerThan(st0, 1.5)).findFirst().orElse(null);
                if (was != null) {
                    UNSEEN_FLOORS.computeIfAbsent(r.g, q -> new HashMap<>()).put(nb, r.g.tickCount);
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: the floor under {},{},{} still unseen, looked for from {} {} s ago: no way over it till he sees it, the search again (NetherRoute.done)", from.toShortString(), to.toShortString(), b0.x, b0.y, b0.z, BlockPos.of(was[2]).toShortString(), (r.g.tickCount - was[1]) / 20);
                    return RETRY;
                }
                looks.add(new long[] {nb.asLong(), r.g.tickCount, st0.asLong()});
            }
            if (noFloor && i == 1) { // the first node's floor unseen from where he stands: the leg ends at the edge toward it, the last cell he sees a floor under (live 14:53 11-12: keep = max(2, i) put the leg on it, air over a lava sea 26 down; stage 1671)
                Node s0 = path.get(0), b = path.get(1); int[] edge = null; int steps = Math.max(Math.abs(b.x - s0.x), Math.abs(b.z - s0.z));
                for (int k = 1; k <= steps; k++) { int ex = s0.x + Math.round((b.x - s0.x) * k / (float) steps), ez = s0.z + Math.round((b.z - s0.z) * k / (float) steps), ey = Integer.MIN_VALUE;
                    for (int dy : new int[] {0, -1, 1}) if (r.known(ex, s0.y + dy - 1, ez) && r.known(ex, s0.y + dy, ez) && r.stand(ex, s0.y + dy, ez)) { ey = s0.y + dy; break; }
                    if (ey == Integer.MIN_VALUE) break; edge = new int[] {ex, ey, ez}; }
                if (edge != null && Math.hypot(edge[0] - s0.x, edge[2] - s0.z) <= 1.5) edge = null; // (an edge in the walk's own reach: he's at it, the walk would end at once)
                if (edge == null) { // he's at the edge and still can't see it: no node there, the search again
                    UNSEEN_FLOORS.computeIfAbsent(r.g, q -> new HashMap<>()).put(new BlockPos(b.x, b.y, b.z), r.g.tickCount);
                    com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: the floor under {},{},{} unseen from the edge he's at: no way over it till he sees it, the search again (NetherRoute.done)", from.toShortString(), to.toShortString(), b.x, b.y, b.z);
                    return RETRY;
                }
                Node at = new Node(edge[0], edge[1], edge[2], Math.hypot(edge[0] - s0.x, edge[2] - s0.z) * WALK, 0, s0, 0, 0);
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: into ground he hasn't seen at {},{},{} (its floor unseen): as far as the edge at {},{},{}, a look down and the plan again from there (NetherRoute.done)", from.toShortString(), to.toShortString(), b.x, b.y, b.z, at.x, at.y, at.z);
                path.clear(); path.add(s0); path.add(at); end = at; partial = true; break;
            }
            int keep = noFloor ? i : Math.min(path.size(), i + LEG_NODES);
            if (noFloor && keep < path.size()) { Node s0 = path.get(0), at0 = path.get(keep - 1); if (Math.hypot(at0.x - s0.x, at0.z - s0.z) <= 1.5 && Math.abs(at0.y - s0.y) <= 1) { // (the edge he'd look from is where he stands: he's at it and still can't see it, as the first node's own case above; rehearsal s1-17cebccb 05:56:32, "as far as 26,60,44" from 26,59,44, 14 min)
                UNSEEN_FLOORS.computeIfAbsent(r.g, q -> new HashMap<>()).put(new BlockPos(path.get(i).x, path.get(i).y, path.get(i).z), r.g.tickCount);
                com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: the floor under {},{},{} unseen from {},{},{}, where he stands: no way over it till he sees it, the search again (NetherRoute.done)", from.toShortString(), to.toShortString(), path.get(i).x, path.get(i).y, path.get(i).z, at0.x, at0.y, at0.z);
                return RETRY; } }
            if (keep < path.size()) { Node at = path.get(keep - 1); com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: into ground he hasn't seen at {},{},{}{}: as far as {},{},{} for now, a look and the plan again from there (NetherRoute.done)", from.toShortString(), to.toShortString(), path.get(i).x, path.get(i).y, path.get(i).z, noFloor ? " (its floor unseen)" : "", at.x, at.y, at.z); while (path.size() > keep) path.remove(path.size() - 1); end = at; partial = true; }
            break;
        }
        { StringBuilder fl = new StringBuilder(); for (int i = 1; i < path.size() && i <= 3; i++) { Node b = path.get(i); var fp = new BlockPos(b.x, b.y - 1, b.z); // (the first legs' footing: seen, or read as netherrack? review 153: three plans in a row ended a leg on "Air on Air" by his trench and no line said what the route took the floor for)
            fl.append(i == 1 ? "" : "; ").append(b.x).append(',').append(b.y).append(',').append(b.z).append(" on ").append(r.level.getBlockState(fp).getBlock().getName().getString()).append(r.known(b.x, b.y - 1, b.z) ? " (seen)" : " (unseen, read as netherrack)").append(r.known(b.x, b.y, b.z) ? "" : ", the cell unseen"); }
          if (fl.length() > 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: the first nodes' footing: {} (NetherRoute.done)", from.toShortString(), to.toShortString(), fl); }
        { StringBuilder nb = new StringBuilder(); for (int i = 0; i < path.size() && i < 40; i++) { Node b = path.get(i); nb.append(i == 0 ? "" : " ").append(b.x).append(',').append(b.y).append(',').append(b.z).append('(').append((int) b.g).append(')'); }
          com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: its nodes (x,y,z, (s so far)): {} (NetherRoute.plan)", from.toShortString(), to.toShortString(), nb); } // (Day to Day 14:48: a way over the warped canopy, 38 up; the nodes prove why next time)
        if (path.size() > 2 && path.get(1).y >= path.get(0).y + 2 && path.stream().anyMatch(k -> k.y <= path.get(0).y - 4)) { // up first, then down past where he started (review 8, live 23:15:30 11-09: 4 up a pillar, then 17 down through it): each way down from the start priced, to prove why
            Node s0 = path.get(0); StringBuilder dn = new StringBuilder();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { if (dx == 0 && dz == 0) continue; int cx = s0.x + dx * S, cz = s0.z + dz * S; if (!r.loaded(cx, cz)) continue;
                for (int ny : r.heights(cx, s0.y, cz)) if (ny < s0.y) { double[] c = r.move(s0.x, s0.y, s0.z, cx, ny, cz); dn.append(cx).append(',').append(ny).append(',').append(cz).append(c == null ? " no" : " " + (int) c[0] + " s").append(r.why.isEmpty() ? "" : " (" + r.why + ")").append("; "); } }
            com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: up {} first, then down past the start; the ways down from it: {}(NetherRoute.done)", from.toShortString(), to.toShortString(), path.get(1).y - path.get(0).y, dn.length() == 0 ? "none offered " : dn);
        }
        List<BlockPos> legs = new ArrayList<>(); int climb = 0;
        for (int i = 1; i < path.size(); i++) {
            Node a = path.get(i - 1), b = path.get(i); climb += Math.max(0, b.y - a.y);
            boolean last = i == path.size() - 1, big = Math.abs(b.y - a.y) >= 2 || b.digs - a.digs >= 3; // (a climb or drop of 2+ ends a leg there, its foot a leg end too: one walk plans its steps or pillar whole (Day to Day 15:04:48: a leg 3 above the one before, his body refused the jump, 6 s shuffling); so does a tunnel's every node: 12 across of tunnel, 24 cells dug, was past his walker's search and every leg "no way", stage 538)
            for (int up = a.y + 8; up < b.y; up += 8) legs.add(new BlockPos(b.x, up, b.z)); // a climb over 8: a leg end every 8 up its column (one walk plans a climb that size; 32 up in one leg was past the walker's reach, stage 535)
            if (last || big || i % LEG_NODES == 0 || i + 1 < path.size() && Math.abs(path.get(i + 1).y - b.y) >= 2) {
                BlockPos p = new BlockPos(b.x, b.y, b.z); if (legs.isEmpty() || !legs.get(legs.size() - 1).equals(p)) legs.add(p);
            }
        }
        long ms = (System.nanoTime() - t0) / 1000000;
        Plan p = new Plan(legs, partial, end.g, end.digs, end.puts, climb, nodes, ms);
        { int onTrail = 0, unseen = 0; for (int i = 1; i < path.size(); i++) { Node b = path.get(i); if (Route.walked(r.g, new BlockPos(b.x, b.y, b.z)) || Route.walked(r.g, new BlockPos(b.x, b.y - 1, b.z))) onTrail++; else if (!r.known(b.x, b.y - 1, b.z)) unseen++; }
          BlockPos trailNear = null; double td = Double.MAX_VALUE; for (BlockPos q : Route.wayBack(r.g, Integer.MAX_VALUE)) { double d = q.distSqr(to); if (d < td) { td = d; trailNear = q; } }
          com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: its {} nodes: {} on his trail, {} on ground he hasn't seen; his trail ({} cells) comes within {} of the goal{} (NetherRoute.done)", from.toShortString(), to.toShortString(), path.size() - 1, onTrail, unseen, Route.wayBack(r.g, Integer.MAX_VALUE).size(), trailNear == null ? "-" : (int) Math.sqrt(td), trailNear == null ? "" : " at " + trailNear.toShortString()); } // (D2D 01:50: "a rough time pathing back to his portal"; is his own way back on record, and does the plan use it? proven before a fix)
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether {} -> {}: {} legs over {} nodes{}, about {} s: {} dug, {} put down, {} up ({} searched, {} ms; unseen cells read as netherrack) (NetherRoute.plan)",
                from.toShortString(), to.toShortString(), legs.size(), path.size(), partial ? " (part way)" : "", (int) end.g, end.digs, end.puts, climb, nodes, ms);
        return p;
    }

    static long key(int x, int y, int z) { return (((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | ((y + 2048) & 0xFFF)) * 0x9E3779B97F4A7C15L; } // (times an odd constant: still one key a cell. Unmixed, a few thousand cells near each other shared buckets 8 and 10 deep and the maps' tree lookups were 65% of the search, ~400 us a node; rehearsal 12-16 12:20, stage 2470)
    /** At least the time a sprint straight there takes, the climb counted too. */
    /** Nether ground with no way of his yet, against a sprint: what the search reads it as (netherrack, tunnelled 2 high with the pickaxe on him), never under PortalMap.NETHER_OFF_ROAD.
     * (The user 15:08 11-10, "why is he digging there when he has a perfectly good highway": the rest past a part-way search was priced at 1.6x a sprint, ~0.3 s a block, while the
     * search's own legs through that rock ran ~3 s a block; his highway lost to it and he tunnelled 230 blocks in 6 min; stage 1391.) */
    public static double offRoad(ClaudeEntity g) {
        net.minecraft.world.level.block.state.BlockState rack = net.minecraft.world.level.block.Blocks.NETHERRACK.defaultBlockState(); float speed = 0; // (0: nothing on him takes it)
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack it = g.inventory.items.getItem(i); if (!it.isEmpty() && it.isCorrectToolForDrops(rack)) speed = Math.max(speed, it.getDestroySpeed(rack)); }
        double dig = (speed <= 0 ? 1.0 / (1.0 / 0.4 / 100 * 20) : Math.min(10, 1.0 / (speed / 0.4 / 30 * 20))) + 0.25; // (by hand: vanilla's wrong-tool 1/100, 2 s a netherrack; it was 10 s, a portal 80 off priced ~1600 s each way, stage 1458) // (Reader.dig's sum: hardness 0.4, + aiming and the pickup)
        return Math.max(com.claudemod.entity.life.PortalMap.NETHER_OFF_ROAD, (WALK + 2 * dig) / WALK);
    }
    /**
     * Ground with no way of his yet, a to b: the straight line at offRoad's rate, and each block of it he has seen open over
     * lava (within 6 under) the 2-wide crossing on top, as the search's move prices one; rock or land he hasn't seen stays
     * offRoad's guess. It was offRoad's alone, rock to dig: past his trail's end a lava lake he had seen, 29 blocks, ~24 s,
     * crossed in ~38 s with the 2-wide line (rehearsal s1-2370 19:08:27-19:09:25; stage 2561). Past nether.line_read_blocks,
     * or with no Reader (he isn't in the Nether), offRoad's alone.
     */
    static double offS(ClaudeEntity g, Reader r, BlockPos a, BlockPos b) {
        double s = h(a.getX(), a.getY(), a.getZ(), b) * offRoad(g);
        int dx = b.getX() - a.getX(), dy = b.getY() - a.getY(), dz = b.getZ() - a.getZ(), n = Math.max(Math.abs(dy), Math.max(Math.abs(dx), Math.abs(dz)));
        if (r == null || n == 0 || n > com.claudemod.entity.life.Weights.w("nether.line_read_blocks", 96)) return s;
        double cross = 2 * com.claudemod.entity.life.Weights.w("netherroute.cross_put_s", 0.5) + com.claudemod.entity.life.Weights.w("netherroute.cross_fall_per_block", 0.0002) * r.lavaDeathS();
        for (int k = 1; k <= n; k++) { int x = a.getX() + dx * k / n, y = a.getY() + dy * k / n, z = a.getZ() + dz * k / n;
            if (!r.loaded(x, z) || r.solid(x, y, z) || r.solid(x, y + 1, z)) continue; // (rock, or a cell he hasn't seen: read as netherrack, offRoad's)
            for (int u = 1; u <= 6 && !r.solid(x, y - u, z); u++) if (r.lava(r.bs(x, y - u, z))) { s += cross; break; } }
        return s;
    }
    /** A cell reader for offS while he is in the Nether (his eye's sight is this level's), else null. */
    static Reader reader(ClaudeEntity g) { return g.level() instanceof ServerLevel sl && com.claudemod.entity.life.PortalMap.NETHER.equals(com.claudemod.entity.life.PortalMap.dim(sl)) ? new Reader(g, sl) : null; }
    static double h(int x, int y, int z, BlockPos to) { double dx = Math.abs(x - to.getX()), dz = Math.abs(z - to.getZ()); return (Math.max(dx, dz) + 0.414 * Math.min(dx, dz)) * WALK + Math.max(0, to.getY() - y) * 0.5 + Math.max(0, y - to.getY()) * 0.15; }

    /** The world as the plan reads it: loaded chunks only, each column's standing heights and each block's dig time kept for the plan. */
    static final class Reader {
        final ClaudeEntity g; final ServerLevel level; final int minY, maxY;
        final int blocks; // what he carries to put down: a way needing more isn't his
        final Map<Long, LevelChunk> chunks = new HashMap<>();
        final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<int[]> standCache = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>();
        final Map<BlockState, Double> digCache = new HashMap<>();
        java.util.List<BlockPos> failedLegs; // (his walk failures of the last 2 min: Attempts WALK)
        boolean failedNear(int x, int y, int z) {
            if (failedLegs == null) { failedLegs = new java.util.ArrayList<>(); var m = g.attempts.of(com.claudemod.entity.life.Attempts.Kind.WALK); if (m != null) for (var e : m.entrySet()) if (g.tickCount - e.getValue() < 20 * 120 && g.tickCount >= e.getValue()) failedLegs.add(e.getKey()); }
            for (BlockPos f : failedLegs) if (Math.abs(f.getX() - x) <= 3 && Math.abs(f.getZ() - z) <= 3 && Math.abs(f.getY() - y) <= 3) return true;
            return false;
        }
        /** A walk that failed (last 2 min) within 8 across of this column, ending 4+ below where this move starts: the walker searched that drop and found no way down. */
        boolean failedDrop(int cx, int fromY, int cz) { failedNear(cx, fromY, cz); for (BlockPos f : failedLegs) if (Math.abs(f.getX() - cx) <= 8 && Math.abs(f.getZ() - cz) <= 8 && f.getY() <= fromY - 4) return true; return false; }
        Reader(ClaudeEntity g, ServerLevel level) { this.g = g; this.level = level; this.eye = g.getEyePosition(); this.sight = com.claudemod.entity.life.FarSight.reach(level); this.minY = level.getMinBuildHeight() + 1; this.blocks = com.claudemod.director.Kit.buildingBlocks(g); this.maxY = Math.min(118, Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight()) - 3); } // (never up by the bedrock roof)
        private int lastCx = Integer.MIN_VALUE, lastCz; private LevelChunk lastC;
        LevelChunk chunk(int x, int z) { int cx = x >> 4, cz = z >> 4; if (cx == lastCx && cz == lastCz) return lastC; long k = (((long) cx << 32) ^ (cz & 0xffffffffL)) * 0x9E3779B97F4A7C15L; LevelChunk c = chunks.computeIfAbsent(k, kk -> level.getChunkSource().getChunkNow(cx, cz)); lastCx = cx; lastCz = cz; lastC = c; return c; } // (the one before kept: most reads are in the chunk the last was; cx ^ cz alone put (a, b) and (b, a) in one bucket)
        boolean loaded(int x, int z) { return chunk(x, z) != null; }
        boolean entering; // the goal is in his highway: its shell by the goal is a way in (a block out, then put back), not a shortcut through it
        BlockPos to; // the goal: he knows where he's headed (a sighting, his atlas), so its cells within 8 are read as they are
        private final it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<byte[]> knownSecs = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>(); private long lastSec = Long.MIN_VALUE; private byte[] lastArr; // (a 16-cube a byte a cell, 0 not asked yet, 1 unseen, 2 seen: a node reads ~5000 cells, a hash map lookup each was most of its ~250 us; stage 2470)
        /** A cell he hasn't seen, walked or stood by reads as netherrack: rock at its dig price till he sees it (never a cave he never saw). */
        final net.minecraft.world.phys.Vec3 eye; final double sight; // where he looks from as he plans, and how far he sees (the Nether's fog)
        boolean known(int x, int y, int z) { if (to != null && Math.abs(x - to.getX()) <= 8 && Math.abs(y - to.getY()) <= 8 && Math.abs(z - to.getZ()) <= 8) return true;
            long sk = ((long) (x >> 4) << 42) ^ ((long) (z >> 4) & 0x3FFFFFL) << 20 ^ ((y >> 4) & 0xFFFFF); byte[] a = sk == lastSec ? lastArr : null; if (a == null) { a = knownSecs.get(sk); if (a == null) { a = new byte[4096]; knownSecs.put(sk, a); } lastSec = sk; lastArr = a; }
            int i = (y & 15) << 8 | (z & 15) << 4 | (x & 15); byte m = a[i]; if (m != 0) return m == 2;
            boolean v = com.claudemod.entity.life.FarSight.known(g, x, y, z) || com.claudemod.entity.life.PortalMap.nearHighway(g, com.claudemod.entity.life.PortalMap.NETHER, x, y, z, 32, 8, 4) // (his own highway: read as it is, never as unseen rock; the user 11-06 21:07 "he's not using the highway for pathing")
                || (x + 0.5 - eye.x) * (x + 0.5 - eye.x) + (y + 0.5 - eye.y) * (y + 0.5 - eye.y) + (z + 0.5 - eye.z) * (z + 0.5 - eye.z) <= sight * sight && clearPastHis(eye, new net.minecraft.world.phys.Vec3(x + 0.5, y + (openTop(x, y, z) ? 0.95 : 0.5), z + 0.5)) && seen(x, y, z);
            a[i] = v ? (byte) 2 : (byte) 1; return v; }
        /** A block or lava with open air over it, his eye above it: he sees its top, as a player sees a floor or a lava sea. Aimed at its middle the ray ran through the floor or the lava beside it: a lava sea past a few blocks read as unseen netherrack, legs were planned over it and each look failed ("the floor under 76,32,57 still unseen", the search again elsewhere; rehearsal 12-16 12:20:44-12:21:23, stage 2470); a flat floor 12 off read as unseen ("into ground he hasn't seen at 12707,64,8122 (its floor unseen)", a look and the plan again, stage 1329). */
        private boolean openTop(int x, int y, int z) { LevelChunk c = chunk(x, z); if (c == null || eye.y <= y + 1) return false; BlockPos p = new BlockPos(x, y, z); return !c.getBlockState(p).isAir() && c.getBlockState(p.above()).isAir(); }
        /** Perception.clear, his own blocks seen past: the bridge or floor he put down over the void hid the cavern under it from the middle of it, so the cavern read as rock and legs were planned standing in mid-air (live 11-08: reviews 55, 127, 128, 165, 167; stage 1047). He put them there over open air; he knows what's behind them. */
        boolean clearPastHis(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to) {
            BlockPos fromCell = BlockPos.containing(from), toCell = BlockPos.containing(to); int[] leaves = {0};
            Boolean ok = net.minecraft.world.level.BlockGetter.traverseBlocks(from, to, level, (lv, pos) -> {
                if (pos.equals(fromCell) || pos.equals(toCell)) return null;
                var st = lv.getBlockState(pos);
                if (lv.getFluidState(pos).is(FluidTags.LAVA)) return Boolean.FALSE;
                if (st.is(BlockTags.LEAVES) && ++leaves[0] >= 3) return Boolean.FALSE;
                if (!st.canOcclude() || com.claudemod.entity.life.TempLedger.built(g, pos) || com.claudemod.entity.life.TempLedger.has(g, pos)) return null;
                return st.getShape(lv, pos).clip(from, to, pos) != null ? Boolean.FALSE : null;
            }, lv -> Boolean.TRUE);
            return ok == null || ok;
        }
        private boolean seen(int x, int y, int z) { com.claudemod.entity.life.FarSight.sawCell(g, x, y, z); return true; } // (in plain view from where he stands: the void he looks across is air, not rock (Day to Day 15:17 11-05: the route tunnelled through the air over a lava sea); the ray fan alone leaves holes a block wide at 10 off; out to his sight, not 24: a void past a 24 cut-off read as floor again, stage 535)
        BlockState bs(int x, int y, int z) { LevelChunk c = chunk(x, z); return c == null || y < minY - 1 || y > maxY + 3 ? Blocks.BEDROCK.defaultBlockState() : !known(x, y, z) ? Blocks.NETHERRACK.defaultBlockState() : c.getBlockState(new BlockPos(x, y, z)); }
        boolean lava(BlockState s) { return s.getFluidState().is(FluidTags.LAVA); }
        boolean solid(int x, int y, int z) { BlockState s = bs(x, y, z); return !s.getCollisionShape(level, new BlockPos(x, y, z)).isEmpty(); }
        boolean bad(BlockState s) { return lava(s) || s.is(BlockTags.FIRE) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.BEDROCK); }
        /** He can stand here as it is: feet and head open and dry, a sturdy floor that doesn't burn. */
        boolean stand(int x, int y, int z) {
            BlockState f = bs(x, y, z), hd = bs(x, y + 1, z), u = bs(x, y - 1, z); BlockPos up = new BlockPos(x, y - 1, z);
            if (!f.getCollisionShape(level, new BlockPos(x, y, z)).isEmpty() || !hd.getCollisionShape(level, new BlockPos(x, y + 1, z)).isEmpty()) return false;
            if (!f.getFluidState().isEmpty() || !hd.getFluidState().isEmpty() || f.is(BlockTags.FIRE)) return false;
            return u.getFluidState().isEmpty() && !u.is(Blocks.MAGMA_BLOCK) && u.isFaceSturdy(level, up, net.minecraft.core.Direction.UP);
        }
        /** A spot to stand on within 2 across and 1 up or down: the grid is 4 apart, a 3-wide deck between its columns is still arrived at (538: the fortress's corridors fell between them, "no way" in 12000 nodes; the walker plans that last bit in full). */
        boolean standNear(int x, int y, int z) { for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -1; dy <= 1; dy++) if (stand(x + dx, y + dy, z + dz)) return true; return false; }
        /** The heights a move into column (x, z) from height y may end at: the standing heights within 32 up and down (the nearest three each way), and y itself (a tunnel or a bridge on at his level). */
        int[] heights(int x, int y, int z) {
            long k = key(x, y, z); int[] c = standCache.get(k); if (c != null) return c;
            List<Integer> up = new ArrayList<>(), down = new ArrayList<>();
            for (int d = 0; d <= 32 && (up.size() < 3 || down.size() < 3); d++) {
                if (up.size() < 3 && y + d <= maxY && stand(x, y + d, z)) up.add(y + d);
                if (d > 0 && down.size() < 3 && y - d >= minY && stand(x, y - d, z)) down.add(y - d);
            }
            List<Integer> all = new ArrayList<>(up); all.addAll(down);
            if (up.isEmpty() && y + 8 <= maxY) { boolean ok = true; for (int yy = y; yy <= y + 9 && ok; yy++) ok = bs(x, yy, z).isAir(); if (ok) all.add(y + 8); } // an open shaft he's seen, nothing to stand on within 32 up: 8 up it, a pillar (538 11-05: under a fortress deck 37 over him, no way up once the shaft read as the air it is). Never in rock: there every column offered it and searches ran 12000 nodes, 2+ s (535)
            if (!all.contains(y) && !lava(bs(x, y, z)) && !lava(bs(x, y + 1, z)) && bs(x, y, z).getDestroySpeed(level, BlockPos.ZERO) >= 0 && bs(x, y + 1, z).getDestroySpeed(level, BlockPos.ZERO) >= 0) all.add(y);
            if (to != null && to.getY() != y) { int ty = y + Integer.signum(to.getY() - y) * Math.min(4, Math.abs(to.getY() - y)); // steps cut through the rock toward the goal's height (only his own level or a cell to stand on was offered: 12 under his highway he went down to the void and round, never up through the rock, live 23:05 11-06 "digging up and around or down"; stage 926)
                if (!all.contains(ty) && ty >= minY && ty + 1 <= maxY && !lava(bs(x, ty, z)) && !lava(bs(x, ty + 1, z)) && bs(x, ty, z).getDestroySpeed(level, BlockPos.ZERO) >= 0 && bs(x, ty + 1, z).getDestroySpeed(level, BlockPos.ZERO) >= 0) all.add(ty); }
            c = all.stream().mapToInt(Integer::intValue).toArray(); standCache.put(k, c); return c;
        }
        /**
         * Hits a second he can expect walking this land in the open, by its biome: crimson forest's hoglins (and its piglins with no gold
         * on him), soul sand valley's skeletons and ghasts, basalt deltas' magma cubes, the wastes' ghasts; a warped forest's endermen
         * leave him be. A tunnel he digs is out of it. (D2D death-81, 00:45 11-10: home at 5 HP with no food and 7 rods, straight through
         * a crimson forest, a hoglin and a piglin's arrow; the route priced the land's blocks only.)
         */
        final Map<Long, Double> rateMemo = new HashMap<>(); double hitS = -1;
        double rate(int x, int y, int z) {
            return rateMemo.computeIfAbsent(key(x >> 2, y >> 2, z >> 2), k -> {
                String b = level.getBiome(new BlockPos(x, y, z)).unwrapKey().map(r -> r.location().getPath()).orElse("");
                boolean gold = false; for (var sl : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) if (g.getItemBySlot(sl).is(net.minecraft.tags.ItemTags.PIGLIN_LOVED)) gold = true;
                return switch (b) {
                    case "crimson_forest" -> com.claudemod.entity.life.Weights.w("netherroute.hits_s_crimson", 0.01) * (gold ? 0.6 : 1);
                    case "soul_sand_valley" -> com.claudemod.entity.life.Weights.w("netherroute.hits_s_soul_sand", 0.006);
                    case "basalt_deltas" -> com.claudemod.entity.life.Weights.w("netherroute.hits_s_basalt", 0.006);
                    case "warped_forest" -> com.claudemod.entity.life.Weights.w("netherroute.hits_s_warped", 0.001);
                    default -> com.claudemod.entity.life.Weights.w("netherroute.hits_s_wastes", 0.003);
                };
            });
        }
        /**
         * Blazes that would see him standing here: the ones he knows of, and each blaze spawner on his map as
         * netherroute.spawner_blazes of them at its cage (it keeps them coming while he's by it), within 24 with a clear line to
         * his head. Death 18 (live 10:57:28 12-08): at 6 HP with nothing to eat the route climbed out of the rock by the spawner at
         * -57, 70, 40 and across the fortress deck, "13 blaze(s) on him on the way", dead in 5 s; the land was priced by its biome only.
         */
        java.util.List<net.minecraft.world.phys.Vec3> blazeEyes; final Map<Long, Integer> blazeMemo = new HashMap<>(); double perBlazeHpS = -1;
        final java.util.List<net.minecraft.world.phys.Vec3> fortEyes = new ArrayList<>(); int fortPer; final Map<Long, Boolean> fortMemo = new HashMap<>(); // the fortress bricks he has seen, one per 8-block bucket: a fortress counts once a cell, however many of its parts see it; its line asked once per 2x2 column bin (a clip a cell cost the search its budget inside a fortress, stage 1329)
        int blazesSee(int x, int y, int z) {
            if (blazeEyes == null) { blazeEyes = new ArrayList<>();
                for (var e : com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.Blaze.class, g.getBoundingBox().inflate(64), m -> m.isAlive())) blazeEyes.add(e.getEyePosition());
                int per = (int) com.claudemod.entity.life.Weights.w("netherroute.spawner_blazes", 2);
                for (BlockPos q : com.claudemod.entity.life.Atlas.spots(g, level, "blaze_spawner")) if (q.distSqr(g.blockPosition()) <= 128 * 128) for (int k = 0; k < per; k++) blazeEyes.add(net.minecraft.world.phys.Vec3.atCenterOf(q).add(0, 2, 0));
                int perF = (int) com.claudemod.entity.life.Weights.w("netherroute.fortress_blazes", 1); // a fortress on his atlas: its blazes are about it, seen or not (they spawn anywhere in its bounds); World 21 live 15:08 12-14: at 4 HP, nothing to eat, the route walked the open ground beside a fortress he had on record, priced as blaze-free; a blaze 31 off, unseen till it shot, lit him and the burn killed him (stage 2400)
                for (BlockPos q : com.claudemod.entity.life.Atlas.spots(g, level, "fortress")) if (q.distSqr(g.blockPosition()) <= 128 * 128) for (int k = 0; k < perF; k++) blazeEyes.add(net.minecraft.world.phys.Vec3.atCenterOf(q).add(0, 2, 0));
                fortPer = perF; for (var s : com.claudemod.entity.life.Perception.sightings(g)) if (s.dim() == level.dimension() && "fortress".equals(com.claudemod.director.Structures.key(s.id()))) { java.util.Set<Long> bucket = new java.util.HashSet<>(); for (BlockPos q : s.cells()) if (q.distSqr(g.blockPosition()) <= 128 * 128 && bucket.add(BlockPos.asLong(q.getX() >> 3, q.getY() >> 3, q.getZ() >> 3))) fortEyes.add(net.minecraft.world.phys.Vec3.atCenterOf(q).add(0, 2, 0)); } } // a fortress's bricks he has seen are the fortress, not its atlas point alone (World 21 death 3, live 21:22:50 12-14: he poled and bridged up in the open 5 off the box of the 1165 bricks he'd seen of it, 95 off its atlas point, priced blaze-free; stage 2405)
            if (blazeEyes.isEmpty() && fortEyes.isEmpty()) return 0;
            return blazeMemo.computeIfAbsent(key(x, y, z), k -> { net.minecraft.world.phys.Vec3 head = new net.minecraft.world.phys.Vec3(x + 0.5, y + 1.62, z + 0.5); int n = 0; net.minecraft.world.phys.Vec3 last = null; boolean lastSaw = false;
                for (var e : blazeEyes) { if (e.distanceToSqr(head) > 24 * 24) continue; if (!e.equals(last)) { last = e; lastSaw = level.clip(new net.minecraft.world.level.ClipContext(e, head, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getType() == net.minecraft.world.phys.HitResult.Type.MISS; } if (lastSaw) n++; }
                if (fortPer > 0 && fortMemo.computeIfAbsent(key(x >> 1, y, z >> 1), q -> { net.minecraft.world.phys.Vec3 h2 = new net.minecraft.world.phys.Vec3((x & ~1) + 1.0, y + 1.62, (z & ~1) + 1.0), f0 = null; double fd = 24 * 24; for (var e : fortEyes) { double d = e.distanceToSqr(h2); if (d <= fd) { fd = d; f0 = e; } } // shortcut: the line from its nearest seen part only, once a 2x2 column bin; finer cost the search its budget inside a fortress (stage 1329)
                    return f0 != null && level.clip(new net.minecraft.world.level.ClipContext(f0, h2, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getType() == net.minecraft.world.phys.HitResult.Type.MISS; })) n += fortPer;
                return n; });
        }
        /** A second in the sight of one blaze, as his time: its fireballs that land (blaze.shots_per_s x blaze.shot_hit_chance, 5 through his armor and the burning after, as FortressFight prices them) at his health and food now. */
        double blazeSecS() {
            if (perBlazeHpS < 0) { double armor = g.getArmorValue(), tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), fb = com.claudemod.entity.life.Weights.w("blaze.fireball_hp", 5);
                double perB = fb * (1 - Math.min(20, Math.max(armor / 5, armor - fb / (2 + tough / 4))) / 25) + (g.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) ? 0 : com.claudemod.entity.life.Weights.w("blaze.fire_hp", 3));
                perBlazeHpS = com.claudemod.entity.life.Weights.w("blaze.shots_per_s", 0.6) * com.claudemod.entity.life.Weights.w("blaze.shot_hit_chance", 0.5) * com.claudemod.entity.life.Decide.hpS(g, 0, perB, perB); }
            return perBlazeHpS;
        }
        java.util.List<BlockPos> fortPlaces; final Map<Long, Boolean> fortGroundMemo = new HashMap<>(); double fortMeet = -1;
        /** One meeting with a fortress's mobs on its ground, as his time: netherroute.fortress_meet_hits of a wither skeleton's hits (recovery.fortress_hits' 4) through his armor in one burst, at his health and food now: a few seconds fed and whole, a near death at no food. */
        double fortMeetS() { if (fortMeet < 0) { double per = com.claudemod.entity.life.Decide.throughArmor(g, com.claudemod.entity.life.Weights.w("netherroute.fortress_hit_hp", 8)); fortMeet = com.claudemod.entity.life.Decide.hpS(g, 0, com.claudemod.entity.life.Weights.w("netherroute.fortress_meet_hits", 4) * per, per); } return fortMeet; }
        /** Ground within netherroute.fortress_r across and netherroute.fortress_dy up or down of a fortress he knows (FortressScout.knownPlaces: its bricks seen, his atlas, a blaze or wither skeleton heard), where its mobs walk. */
        boolean fortGround(int x, int y, int z) {
            if (fortPlaces == null) { fortPlaces = com.claudemod.entity.life.FortressScout.knownPlaces(g, level, g.blockPosition(), 192); int n0 = fortPlaces.size(); boolean own = to != null && n0 > 0 && fortGround(to.getX(), to.getY(), to.getZ()); if (own) fortPlaces = java.util.List.of();
                if (n0 > 0 && !NetherRoute.pricing && !NetherRoute.quiet) com.claudemod.ClaudeMod.LOGGER.info("[Claude route] Nether to {}: {} place(s) of a fortress he knows within 192: {} (NetherRoute.fortGround)", to == null ? "-" : to.toShortString(), n0, own ? "his goal is on its ground, the trip's own: not priced" : "its ground priced by its mobs"); } // (going to it, its ground is the trip's: his blaze hunt walking the fortress, a pile by it; its fights priced where they're chosen, stage 1329)
            if (fortPlaces.isEmpty()) return false;
            return fortGroundMemo.computeIfAbsent(key(x >> 2, y >> 2, z >> 2), k -> { double r = com.claudemod.entity.life.Weights.w("netherroute.fortress_r", 16), vy = com.claudemod.entity.life.Weights.w("netherroute.fortress_dy", 10);
                for (BlockPos q : fortPlaces) { double dx = q.getX() - x, dz = q.getZ() - z; if (dx * dx + dz * dz <= r * r && Math.abs(q.getY() - y) <= vy) return true; } return false; });
        }
        /** What a way's hits, its seconds in blazes' sight (each blaze its own) and its seconds on a fortress's ground come to, as his time: one price for the search's ways and his own trail. */
        double riskS(double hits, double blazeS, double fortS) { return hits * hitS() + (blazeS > 0 ? blazeS * blazeSecS() : 0) + (fortS > 0 ? fortS * com.claudemod.entity.life.Weights.w("netherroute.fortress_meet_s", 0.05) * fortMeetS() : 0); }
        double minRate() { return Math.min(com.claudemod.entity.life.Weights.w("netherroute.hits_s_warped", 0.001), com.claudemod.entity.life.Weights.w("netherroute.hits_s_wastes", 0.003)); }
        /** One expected hit (a hoglin's, through his armor) at his health and food now, the rods and pearls on him in its death price: a few seconds fed and whole, most of an hour at 5 HP with nothing to eat. */
        double lavaDeath = -1; double lavaDeathS() { if (lavaDeath < 0) lavaDeath = com.claudemod.entity.life.Decide.lavaDeathS(g); return lavaDeath; } // (his death in lava with all he has, once a search)
        double hitS() { if (hitS < 0) hitS = com.claudemod.entity.life.Decide.hpS(g, 0, 1, com.claudemod.entity.life.Decide.throughArmor(g, com.claudemod.entity.life.Weights.w("netherroute.hit_hp", 6))); return hitS; }
        /** Seconds to dig it with the best tool on him, -1 never (bedrock, lava, a block entity, nothing that takes it). */
        double dig(int x, int y, int z) {
            BlockState s = bs(x, y, z); BlockPos p = new BlockPos(x, y, z);
            if (lava(s)) return -1;
            if (s.getCollisionShape(level, p).isEmpty()) return s.getFluidState().isEmpty() ? 0 : -1;
            if (s.hasBlockEntity()) return -1;
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (lava(bs(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ())) && d != net.minecraft.core.Direction.DOWN) return -1; // (a block holding lava back: dug, the lava comes in on him)
            Double c = digCache.get(s);
            if (c == null) {
                float hard = s.getDestroySpeed(level, p);
                if (hard < 0) c = -1.0;
                else {
                    boolean right = !s.requiresCorrectToolForDrops(); float speed = 1f;
                    for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack it = g.inventory.items.getItem(i); if (it.isEmpty()) continue; speed = Math.max(speed, it.getDestroySpeed(s)); if (!right && it.isCorrectToolForDrops(s)) right = true; }
                    if (!right && !ActionPath.quickByHand(hard, speed)) c = -1.0; // (no tool for it: netherrack by hand, 2 s, is a dig like any; stone-hard is never one: stage 2367)
                    else { float prog = hard <= 0 ? 1f : speed / hard / (right ? 30f : 100f); c = Math.min(10, 1.0 / (prog * 20)) + 0.25; } // (+ aiming at it and picking it up)
                }
                digCache.put(s, c);
            }
            if (c < 0) return -1;
            if (com.claudemod.entity.life.PortalMap.highwayBlock(g, com.claudemod.entity.life.PortalMap.NETHER, p, s)) return c + (entering && Math.abs(x - to.getX()) <= 3 && Math.abs(z - to.getZ()) <= 3 && Math.abs(y - to.getY()) <= 3 ? com.claudemod.entity.life.Weights.w("netherroute.highway_entry_s", 3) : com.claudemod.entity.life.Weights.w("netherroute.highway_dig_s", 40)); /* (stepping into it by where it is joined: stage 926, the search found no way in through 40 s walls) */ // (his own highway: walked, never dug through for a shortcut; the user 11-06 21:07 "he's not using the highway for pathing")
            return c + (known(x, y, z) && ActionPath.structureBlock(level, p) && !com.claudemod.entity.life.TempLedger.built(g, p) ? 40 : 0); // (a fortress's own block: very dear, round it or its doorways)
        }
        /**
         * Straight down through his own tower under him (pillar, nerd-pole, his cover's: TempLedger.towerBlock), each block dug from
         * the top and dropped onto the next, to the first block under it that isn't his tower's: {feet y, seconds, digs}, or null.
         * Each a dig and its aim, no hole-left charge (his tower comes back up anyway, his litter), and only onto ground: never his
         * last block over air or lava. The grid's moves were 4 across only, so the way down was off the tower's side: s1-2370
         * 19:10:15, boxed on his 6-high cover pillar, "a sheer fall of 6, 3 HP" at 167 s, and the walk home went up 13 onto a
         * fortress deck, a wither skeleton and a blaze spawner, walled in at 7 HP for 26 min (stage 2562).
         */
        double[] downHis(int x, int y, int z) {
            int ny = y; double sec = 0;
            while (ny - 2 > minY && com.claudemod.entity.life.TempLedger.towerBlock(g, new BlockPos(x, ny - 1, z)) && solid(x, ny - 2, z) && !bad(bs(x, ny - 2, z))) {
                double d = dig(x, ny - 1, z); if (d <= 0) break;
                sec += d + DESCEND; ny--; }
            return ny == y ? null : new double[] {ny, sec, y - ny};
        }
        /** {seconds, digs, puts} for the move from (x, y, z) to (cx, ny, cz), or null when it can't be made. */
        String why = ""; // (the last move's turn-down or dear part: the up-then-down log)
        double[] move(int x, int y, int z, int cx, int ny, int cz) {
            why = "";
            double len = Math.hypot(cx - x, cz - z); int steps = (int) Math.ceil(len);
            double sec = len * WALK; int digs = 0, puts = 0;
            double PUT = com.claudemod.entity.life.Weights.w("netherroute.put_s", 5.4); // (5.4 s, ~30 walk-steps, as ActionPath's bridge put with the world it changes: a last resort, the user 15:2x 11-10) // (a put out here is also one to go back for and take up: ~12 walk-blocks; was 0.6, 3 walk-blocks, and he bridged tree to tree, the user 11-06)
            int dy = ny - y;
            if (dy > 1) sec += (dy - 1) * CLIMB; // steps cut up or a pillar
            if (dy < -3) sec += (-dy - 3) * DESCEND; // steps dug down, or a drop he can take
            boolean flat = Math.abs(dy) <= 3;
            int prevPy = y; double hits = 0, blazeS = 0, fortS = 0, stepS = len * WALK / Math.max(1, steps);
            for (int i = 1; i <= steps; i++) {
                boolean dugHere = false, crossed = false;
                double f = (double) i / steps;
                int px = (int) Math.floor(x + 0.5 + (cx - x) * f), pz = (int) Math.floor(z + 0.5 + (cz - z) * f);
                int py = dy > 0 ? Math.min(ny, y + (int) Math.ceil(dy * Math.min(1.0, f * 1.5))) : dy < 0 ? (int) Math.round(y + dy * f) : y; // (going up: the climb early, at the wall; going down: an even slope)
                for (int yy = Math.min(prevPy, py); yy <= Math.max(prevPy, py) + 1; yy++) { // (every cell of height this step passes, feet to head: a steep step down sampled one cell a block and planned through bedrock under it, stage 545)
                    double d0 = dig(px, yy, pz);
                    if (d0 < 0) { why = "a cell it can't dig at " + px + "," + yy + "," + pz; return null; }
                    if (d0 > 0) { sec += d0 + com.claudemod.entity.life.Weights.w("netherroute.dig_extra_s", 1.0); digs++; dugHere = true; } // (the swing, the pickup and the hole left: the user 11-06, "digging way too much unnecessarily")
                }
                prevPy = py;
                if (!dugHere) { hits += stepS * rate(px, py, pz); blazeS += stepS * blazesSee(px, py, pz); if (fortGround(px, py, pz)) fortS += stepS; } // (a fortress's ground he knows: its mobs meet him there, each meeting a burst of their hits, besides its blazes' fireballs; s1-c12f 09:05:14, two wither skeletons' 8s on the deck his way home went over, then its blazes and hoglins, 20 -> 6; stage 2735) // (out in the land: what lives there, the blazes that see the step; a tunnel's step is out of it)
                if (dy > 0 && i == 1) { double d2 = dig(x, y + 2, z); if (d2 < 0 && solid(x, y + 2, z)) { why = "no head room"; return null; } } // (head room over him to step or pillar up)
                if (flat || i == steps) { // what's under him on the way
                    if (!solid(px, py - 1, pz)) {
                        int k = 1; boolean lavaUnder = false;
                        while (k <= 6 && !solid(px, py - k, pz)) { if (lava(bs(px, py - k, pz))) { lavaUnder = true; break; } k++; }
                        if (lavaUnder) { sec += 2 * com.claudemod.entity.life.Weights.w("netherroute.cross_put_s", 0.5) + com.claudemod.entity.life.Weights.w("netherroute.cross_fall_per_block", 0.0002) * lavaDeathS(); puts += 2; crossed = true; } // (over lava: the 2-wide line the walker lays (ActionPath.tasks; a highway piece only with its blocks and 32 more on him), kept, never taken back up: a row a second, live 12-14 21:22:45-49; a knock off it his death in lava with all he has, at a tenth of the 1-wide loose block's chance Highway prices (highway.gap_fall_per_cell): a knock sideways lands on the bridge. It was 6 blocks at 5.4 s each and 2.5 s, the highway piece at a litter put's price: a 25-block crossing past the 52 on him, never planned at any budget, and his diamond set lost across 29 blocks of lava, rehearsal 12-16 12:20:39-12:21:39; stage 2470)
                        else if (k > 6) { sec += PUT + 1.0; puts++; } // (nothing under it for 6+: in the Nether a fall that far is lava or death, a careful bridge)
                        else if (k > 3 || i == steps) { sec += PUT; puts++; } // (a drop of 3 or less is walked down)
                    }
                    if (!crossed) for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (lava(bs(px + d.getStepX(), py, pz + d.getStepZ())) || lava(bs(px + d.getStepX(), py - 1, pz + d.getStepZ()))) { sec += SHORE_RISK; break; } // (lava beside the way: slower, careful steps; a crossing's are in its own price)
                }
            }
            if (dy > 1 && digs == 0) puts += dy - 1; // (nothing cut for the climb: a pillar, one block a step up)
            if (bad(bs(cx, ny - 1, cz)) && !lava(bs(cx, ny - 1, cz))) { why = "onto magma or fire"; return null; } // (never onto magma or fire)
            if (dy < -1 && !solid(cx, ny - 1, cz)) { why = "no ground to land on"; return null; } // (a way down lands on ground: no block is put under a spot 2+ below him, nothing to set it against on the way down; the plan stepped down the open cavern on blocks it would put in mid-air, stage 1047)
            if (failedNear(cx, ny, cz)) { why = "a walk there failed lately"; return null; } // (the walker found no way there in the last 2 min: not that spot again, not even dearer; +20 s left the next plan a block over the same fall, live 14:04-14:06 11-08, reviews 127/128, stage 1047)
            if (dy < -3 && failedDrop(cx, y, cz)) { why = "a way down near there failed lately"; return null; } // (a way down near one the walker found none at, from about this height: the same drop a few blocks over) // (a leg that ended there failed in the last 2 min: the way round it, never the same spot again; live -303,87,-63, a 40 s shuffle re-planned onto the node that failed)
            if (dy < -3) { // a sheer fall into that column (nothing to cut steps in): its damage against what he keeps (Leaps.margin)
                boolean sheer = true; for (int yy = ny + 1; yy <= y; yy++) if (solid(cx, yy, cz)) { sheer = false; break; }
                if (sheer) { float hp = -dy - 3; if (Leaps.health(g) - hp < Leaps.margin(g)) { why = "a sheer fall of " + (-dy) + " past his HP margin"; return null; } sec += 1 + hp * 1.5 * Leaps.hpPrice(g); why = "a sheer fall of " + (-dy) + ", " + (int) hp + " HP at x" + String.format("%.1f", Leaps.hpPrice(g)); }
            }
            sec += riskS(hits, blazeS, fortS);
            return new double[] {sec, digs, puts};
        }
    }
}
