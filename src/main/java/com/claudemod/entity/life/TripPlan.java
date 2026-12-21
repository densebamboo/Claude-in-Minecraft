package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * His trips of several stops, priced as a whole (the user 12-15: "everything should be prioritized by time he has left, time it
 * takes to get there, and the whole route from a to b to c to d etc should have accurate estimates. he's an ai and should have
 * ai-precise calculation"). Each leg from the way itself: his own trail where he has walked it (timed step by step), the ground
 * he hasn't as NetherRoute prices it (a range), his portals between the worlds. Each stop's clock: a pile's 6000 ticks run only
 * while its chunk is within his simulation distance, all of them at once, from the moment he comes in range. Every order of the
 * stops is tried, one or more left out too; a stop reached after its clock is worth nothing. The plan is said as a table, and
 * every leg he walks is held against its estimate: the error corrects the next one (TripPlan.tick).
 * World 21 12-14: "~21 s straight from his portal" for a run that took 111 s and still wasn't there; DeathLog.next took the
 * newest pile, never the clocks.
 */
public final class TripPlan {
    private TripPlan() {}

    /** A stop: its worth (s), its clock (ticks left once it runs, -1: none), running already, the work there (s). */
    public record Stop(String name, String dim, BlockPos at, double worthS, int ticksLeft, boolean runningNow, double workS, Object key) {}
    /** A point on the way, s from the leg's start. */
    public record Point(String dim, BlockPos at, double t) {}
    /** A leg as estimated: s (calibrated), its range, the raw parts the feedback corrects, what it goes over, its points. */
    public record Leg(double s, double lo, double hi, double trailRaw, double groundRaw, double crossS, String how, List<Point> pts) {}
    /** The plan: the stops in order, the ones left out (and why), each leg, arrival and clock end per stop (s from now). */
    public record Plan(List<Stop> order, Map<Stop, String> left, List<Leg> legs, double[] arrive, double[] clockEnd, double[] chance, double gain, double totalS, int tried, String table) {}

    static double w(String n, double d) { return Weights.w(n, d); }
    static String full(String dim) { return dim.contains(":") ? dim : "minecraft:" + dim; }

    // ---------------------------------------------------------------- calibration: each leg kind's factor, from his own legs

    private static Map<String, double[]> calib; // kind -> {factor, legs measured}
    private static java.nio.file.Path calibFile(ClaudeEntity g) { return g.getServer() == null ? null : g.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve("trip-calib-" + g.getUUID() + ".tsv"); }
    static double f(ClaudeEntity g, String kind) { load(g); double[] c = calib.get(kind); return c == null ? 1.0 : c[0]; } // (his seen route's Nether pace stays at 1 till his own legs move it: the 29 rehearsal legs 110 -> 89 took 1.46 of it, but each counted his pickup at 110 in it, and a road leg read true, stage 2561)
    static int measuredLegs(ClaudeEntity g, String kind) { load(g); double[] c = calib.get(kind); return c == null ? 0 : (int) c[1]; }
    private static void load(ClaudeEntity g) {
        if (calib != null) return; calib = new HashMap<>();
        try { var p = calibFile(g); if (p != null && java.nio.file.Files.exists(p)) for (String l : java.nio.file.Files.readAllLines(p)) { String[] a = l.split("\t"); if (a.length >= 3) calib.put(a[0], new double[] {Double.parseDouble(a[1]), Double.parseDouble(a[2])}); } }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude trip] calibration unread: {} (TripPlan.load)", e.toString()); }
    }
    private static void saveCalib(ClaudeEntity g) {
        try { var p = calibFile(g); if (p == null) return; java.nio.file.Files.createDirectories(p.getParent()); StringBuilder sb = new StringBuilder(); for (var e : calib.entrySet()) sb.append(e.getKey()).append('\t').append(e.getValue()[0]).append('\t').append((int) e.getValue()[1]).append('\n'); java.nio.file.Files.writeString(p, sb); }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude trip] calibration unsaved: {} (TripPlan.saveCalib)", e.toString()); }
    }
    public static void forgetCalibForTest(ClaudeEntity g) { calib = new HashMap<>(); legMemo.clear(); seenMemo.clear(); reachMemo.clear(); try { var p = calibFile(g); if (p != null) java.nio.file.Files.deleteIfExists(p); } catch (Exception e) { } } // (the file too: a stage's learned factors never carry into the next)

    // ---------------------------------------------------------------- legs

    /** The ground he hasn't walked, raw s: the Nether as NetherRoute prices it off his records (h x off-road, his highways); the overworld as a sprint with its detours, climbs and drops. */
    static double groundS(ClaudeEntity g, String dim, BlockPos a, BlockPos b) {
        if (a.equals(b)) return 0;
        if (PortalMap.NETHER.equals(dim)) { double[] r = seenS(g, a, b); double hw = r == null ? 0 : com.claudemod.entity.nav.NetherRoute.highwayS(g, a, b); if (r != null) groundHow = hw < r[0] ? ", a road of his" : r[1] > 0 ? ", his route over what he has seen, the rest dug" : ", his route over what he has seen"; if (r == null && seenSpent) { var rs = nearRatios(g, a, b); if (!rs.isEmpty()) { double k = Math.max(median(rs), w("trip.nether_unseen_x", 0.65) / f(g, "ground." + PortalMap.NETHER)); /* (never under the unseen land's guess: his searches here only raise it) */ legSpent = true; groundHow = String.format(", the straight line by his dig estimate x%.2f, as his searched legs over this ground ran (the plan's searches spent)", k); return com.claudemod.entity.nav.NetherRoute.priceS(g, a, b) * k; } } /* (the land loaded, its search only not made: priced as his searches here ran, never at the unloaded land's x0.65. Rehearsal s1-6dac 22:34:04: C to B 26 s for 34 blocks by the cut estimate against 59 s searched straight to B, "C, B beats it by 1578 s", B left out 35 s later; the search on the same cells gives ~43-49 s; stage 2765) */ if (r == null) { legSpent |= seenSpent; groundHow = seenSpent ? ", the straight line by his dig estimate (the plan's searches spent)" : ", the straight line by his dig estimate"; } return r == null ? com.claudemod.entity.nav.NetherRoute.priceS(g, a, b) * w("trip.nether_unseen_x", 0.65) / f(g, "ground." + PortalMap.NETHER) : Math.min(r[0], hw); } /* (land not loaded: NetherRoute's dig estimate ran 1.54 times what those legs took, "65 s" planned from the overworld for 36 blocks walked in 24-117 s, median 42, 29 rehearsals: its own measured factor, not the seen route's) */ // (his own route over the land he has seen, or a road of his if quicker; the straight line x the dig estimate only where his search finds nothing)
        double dx = Math.abs(a.getX() - b.getX()), dz = Math.abs(a.getZ() - b.getZ()), dy = b.getY() - a.getY();
        double s = (Math.max(dx, dz) + 0.414 * Math.min(dx, dz)) * w("trip.ow_detour", 1.0) / Decide.sprint() + Math.max(0, dy) * w("trip.up_s", 0.5) + Math.max(0, -dy) * w("trip.ow_down_s", 0.6); // (the grid's way, as NetherRoute's h: no detour guessed, his own legs teach it the ground's)
        return s;
    }
    /** Nether ground a to b as his own search walks it over what he has seen (NetherRoute.priceSeen), kept 30 s per pair of 4-block cells; null: no search there (its land not loaded) or no way found. */
    static double[] seenS(ClaudeEntity g, BlockPos a, BlockPos b) {
        seenSpent = false; if (!(g.level() instanceof ServerLevel sl)) return null; ServerLevel nl = sl.getServer().getLevel(net.minecraft.world.level.Level.NETHER); if (nl == null || !nl.isLoaded(a)) return null;
        boolean spent = System.nanoTime() > searchEndNs; // (this plan's searches past trip.route_total_ms: the rest by the dig estimate, not kept, so the next plan searches them)
        String k = g.getUUID() + "|" + (a.getX() >> 2) + "," + (a.getY() >> 2) + "," + (a.getZ() >> 2) + ">" + (b.getX() >> 2) + "," + (b.getY() >> 2) + "," + (b.getZ() >> 2);
        double[] m = seenMemo.get(k); if (m != null && g.tickCount - m[0] < 600 && g.tickCount >= m[0]) return Double.isNaN(m[1]) ? null : new double[] {m[1], m[2]};
        if (seenMemo.size() > 500) seenMemo.clear();
        if (spent) { seenSpent = true; return null; }
        long s0 = System.nanoTime(); double[] r = com.claudemod.entity.nav.NetherRoute.priceSeen(g, nl, a, b); searchNs += System.nanoTime() - s0; searches++; seenMemo.put(k, new double[] {g.tickCount, r == null ? Double.NaN : r[0], r == null ? 0 : r[1]});
        if (r != null) { double est = com.claudemod.entity.nav.NetherRoute.priceS(g, a, b); if (est > 1) { var q = seenRatio.computeIfAbsent(g.getUUID(), u -> new java.util.ArrayDeque<>()); q.addLast(new double[] {r[0] / est, a.getX(), a.getZ(), b.getX(), b.getZ(), g.tickCount}); while (q.size() > 16) q.pollFirst(); } } // (how his searched legs ran against the cut estimate: the spent ones priced so)
        return r;
    }
    private static final Map<String, double[]> seenMemo = new HashMap<>();
    private static long searchEndNs = Long.MAX_VALUE, searchNs; private static int searches; private static String groundHow = ""; private static boolean seenSpent, legSpent; private static final Map<java.util.UUID, java.util.ArrayDeque<double[]>> seenRatio = new HashMap<>();
    /** His searched legs' price over the cut estimate, from legs ending within 48 of this one's ends in the last 10 min: the ground he is on, not a highway or a stage elsewhere (a far road's x0.18 priced a lava-lake leg 8 s against 49 walked: stage 2561 in a batch). */
    private static List<Double> nearRatios(ClaudeEntity g, BlockPos a, BlockPos b) {
        List<Double> out = new ArrayList<>(); var q = seenRatio.get(g.getUUID()); if (q == null) return out;
        for (double[] e : q) { if (g.tickCount < e[5] || g.tickCount - e[5] > 20 * 600) continue; double near = 48 * 48; boolean ok = false;
            for (BlockPos p : new BlockPos[] {a, b}) for (int i = 1; i <= 3; i += 2) { double dx = p.getX() - e[i], dz = p.getZ() - e[i + 1]; ok |= dx * dx + dz * dz <= near; }
            if (ok) out.add(e[0]); }
        return out; }
    private static double median(java.util.Collection<Double> v) { double[] a = v.stream().mapToDouble(Double::doubleValue).sorted().toArray(); return a.length == 0 ? 1 : a.length % 2 == 1 ? a[a.length / 2] : (a[a.length / 2 - 1] + a[a.length / 2]) / 2; }
    /** The end of a run at a stop: what he'd bank there priced the ways stash.spare prices it (ClaudeLife.stashOptions: carried, his storage there and back, a chest here or by his portal), the cheapest; null: none open. */
    static Decide.Option endAt(ClaudeEntity g, ServerLevel level, Stop s, double spare) {
        ServerLevel at = level.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(full(s.dim())))); if (at == null) return null;
        Decide.Option best = null; for (var o : com.claudemod.director.ClaudeLife.stashOptions(g, at, s.at(), spare).opts()) if (o.no() == null && (best == null || o.s() < best.s())) best = o;
        return best;
    }
    /** His trail, raw s step by step: a sprint step on the level (the diagonal its length), a step up and a drop their own; a drop he took, walked back up (2+ up in one step: no walk does that), a climb: a pillar of what he carries, or a staircase dug when he hasn't the blocks. climbs[0] gets the blocks climbed so. World 21 12-15: into the cave under his base by two drops, 8 and 9; "his trail 258 cells to his portal" priced it as a walk, and Route found no legs out. */
    static double trailS(ClaudeEntity g, List<BlockPos> path, int[] climbs) {
        int blocks = com.claudemod.entity.nav.ActionPath.moveBlocks(g); double s = 0;
        for (int i = 1; i < path.size(); i++) { BlockPos a = path.get(i - 1), b = path.get(i); int dy = b.getY() - a.getY(); boolean pillar = blocks >= dy;
            s += stepS(a, b, pillar); if (dy >= 2) { if (pillar) blocks -= dy; if (climbs != null) climbs[0] += dy; } }
        return s;
    }
    /** One step's raw s on his trail, a to b: a sprint step on the level, a step up, a drop; 2+ up in one step (a drop he took, walked back up) a climb: a pillar if he has the blocks, else a staircase dug. */
    static double stepS(BlockPos a, BlockPos b, boolean blocks) { int dy = b.getY() - a.getY(); double s = Math.hypot(b.getX() - a.getX(), b.getZ() - a.getZ()) / Decide.sprint() + Math.max(0, -dy) * w("trip.down_s", 0.15);
        return s + (dy >= 2 ? dy * (blocks ? w("trip.pillar_s", 1.0) : w("trip.dig_up_s", 1.5)) : Math.max(0, dy) * w("trip.up_s", 0.5)); }
    /** Two cells in a row on his trail a step he took: at most 4 across and 1 up the way he walked it (a drop any depth). Else a seam: a death and his respawn, a portal, a teleport; no way between them. The one check of that for Route, WaysOut and the legs here. */
    public static boolean walkedStep(BlockPos from, BlockPos to) { return Math.max(Math.abs(to.getX() - from.getX()), Math.abs(to.getZ() - from.getZ())) <= 4 && to.getY() - from.getY() <= 1; }
    /** The same, and still open: no way where his own roof stands now across an old fall (rehearsed World 21 12-15 14:26, stage 2432). */
    public static boolean walkedStep(ClaudeEntity g, BlockPos from, BlockPos to) { return walkedStep(from, to) && stillOpen(g, from, to); }
    /** Nothing he knows of shuts a step between those two cells of his trail since: both columns clear from his head's height at each up to the higher one's (a drop's whole fall). Known: his own blocks, and what he sees from here; never read through rock. */
    /** Water or lava against that block: opening it lets the fluid in (his cover's roof under a lake stays shut: stage 2757). */
    private static boolean holdsFluid(ServerLevel lv, BlockPos q) { for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (!lv.getFluidState(q.relative(d)).isEmpty()) return true; return false; }
    public static boolean stillOpen(ClaudeEntity g, BlockPos a, BlockPos b) {
        if (!(g.level() instanceof ServerLevel lv)) return true; int top = Math.max(a.getY(), b.getY()) + 1;
        for (BlockPos p : new BlockPos[] {a, b}) for (int y = p.getY(); y <= top; y++) { BlockPos q = p.atY(y); if (!lv.isLoaded(q)) continue; var s = lv.getBlockState(q); var sh = s.getCollisionShape(lv, q);
            if (sh.isEmpty() || y == p.getY() && !s.isCollisionShapeFullBlock(lv, q) || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || s.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock || s.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock) continue; // (a slab or a step at his feet: stood on)
            { TempLedger.Entry e = TempLedger.entry(g, q); if (e != null && "cover".equals(e.why) && !holdsFluid(lv, q)) continue; } /* (a block of his cover is his to open, one dig: no shut step. Shut in his box on his way down to #7, every step of his trail out of its cell read shut by its own roof, "his own way there ... 1 of its cells reached", a shaft to the land and over it chosen over the way down: rehearsal s1-f81f 19:16:43; stage 2755) */
            if (TempLedger.built(g, q) || TempLedger.has(g, q) || g.house != null && g.house.touches(q) || com.claudemod.director.ClaudeLife.canSee(g, lv, q)) return false; }
        return true;
    }
    /** Every cell of his trail he can reach from cell ia, the quickest way by each step's time: his steps either way (a seam never), and any of his cells beside another (a cut between two of his passes). Out: dist and prev. */
    public static void trailReach(ClaudeEntity g, String dim, List<BlockPos> tr, int ia, Map<BlockPos, Double> dist, Map<BlockPos, BlockPos> prev) {
        boolean blocks = com.claudemod.entity.nav.ActionPath.moveBlocks(g) >= 8, here = dim.equals(PortalMap.dim(g.level())); // (a step shut since is none, where its blocks are the world he's in)
        Map<BlockPos, Integer> idx = new HashMap<>(tr.size() * 2); for (int i = 0; i < tr.size(); i++) idx.putIfAbsent(tr.get(i), i);
        java.util.PriorityQueue<Object[]> q = new java.util.PriorityQueue<>((x, y) -> Double.compare((double) x[1], (double) y[1]));
        BlockPos s0 = tr.get(ia); dist.put(s0, 0.0); prev.put(s0, s0); q.add(new Object[] {s0, 0.0});
        while (!q.isEmpty()) { Object[] e = q.poll(); BlockPos p = (BlockPos) e[0]; double dp = (double) e[1]; if (dp > dist.get(p)) continue;
            int pi = idx.get(p); List<BlockPos> ns = new ArrayList<>();
            if (pi > 0 && walkedStep(tr.get(pi - 1), p)) ns.add(tr.get(pi - 1)); if (pi + 1 < tr.size() && walkedStep(p, tr.get(pi + 1))) ns.add(tr.get(pi + 1));
            for (BlockPos n : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) if (idx.containsKey(n) && !n.equals(p)) ns.add(n.immutable());
            for (BlockPos n : ns) { double nd = dp + stepS(p, n, blocks); if (nd < dist.getOrDefault(n, Double.MAX_VALUE) && (!here || stillOpen(g, p, n))) { dist.put(n, nd); prev.put(n, p); q.add(new Object[] {n, nd}); } } }
    }
    /** The ground's s off his trail at a glance (no records read): the grid's way, the Nether's by his dig rate; for picking where he leaves his trail. */
    static double groundGuess(ClaudeEntity g, String dim, BlockPos a, BlockPos b) { double dx = Math.abs(a.getX() - b.getX()), dz = Math.abs(a.getZ() - b.getZ()), dy = b.getY() - a.getY(); return (Math.max(dx, dz) + 0.414 * Math.min(dx, dz)) / Decide.sprint() * (PortalMap.NETHER.equals(dim) ? com.claudemod.entity.nav.NetherRoute.offRoad(g) : 1) + Math.max(0, dy) * w("trip.up_s", 0.5) + Math.max(0, -dy) * w("trip.down_s", 0.15); }
    static int nearest(List<BlockPos> tr, BlockPos p) { int best = -1; double bd = Double.MAX_VALUE; for (int i = 0; i < tr.size(); i++) { double d = tr.get(i).distSqr(p); if (d < bd) { bd = d; best = i; } } return best; }

    /** One leg within a world: the ground straight, or the ground to his trail, along it as far as it helps (over real steps only: no join across a death or a portal), and the ground off it to the goal: the quicker. World 21 12-15: his Nether trail reaches 110, 37, 73 only across death 2's seam, and 89, 51, 47's walk passes 34 off it. */
    static Leg sameDim(ClaudeEntity g, String dim, BlockPos from, BlockPos to) {
        if (dim.equals(PortalMap.dim(g.level())) && from.equals(g.blockPosition())) { var out = com.claudemod.entity.nav.WaysOut.quickest(g, to); // (under the ground he's in: the way out of it as Route will take it, one estimate for both)
            if (out != null) return new Leg(out.timeS(), out.timeS() * 0.8, out.timeS() * 1.5, 0, 0, 0, "the way out of the ground he's in: " + out.opt().name() + " (" + out.opt().detail() + ")", List.of(new Point(dim, from, 0), new Point(dim, to, out.timeS()))); } // (the time alone: the wear and the mobs in its price run no clock)
        groundHow = ""; double fT = f(g, "trail"), fG = f(g, "ground." + dim), rawG = groundS(g, dim, from, to);
        Leg best = new Leg(rawG * fG, rawG * fG * w("trip.ground_lo", 0.6), rawG * fG * w("trip.ground_hi", 1.7), 0, rawG, 0, "ground he hasn't walked (" + (int) Math.sqrt(from.distSqr(to)) + " blocks" + groundHow + ")", List.of(new Point(dim, from, 0), new Point(dim, to, rawG * fG)));
        List<BlockPos> tr = com.claudemod.entity.nav.Route.trailIn(g, full(dim));
        if (tr.size() < 2) return best;
        int ia = nearest(tr, from); if (ia < 0) return best;
        String rk = g.getUUID() + dim + "|" + tr.size() + "|" + tr.get(0).asLong() + "|" + tr.get(tr.size() - 1).asLong() + "|" + ia; Object[] rc = reachMemo.get(rk); // (one search of his trail per cell he gets on it, for every leg from there: a plan's legs home over 4000 cells each took it ~285 ms)
        Map<BlockPos, Double> dist; Map<BlockPos, BlockPos> prev;
        if (rc != null && g.tickCount - (int) rc[0] < 100 && g.tickCount >= (int) rc[0]) { @SuppressWarnings("unchecked") var d0 = (Map<BlockPos, Double>) rc[1]; @SuppressWarnings("unchecked") var p0 = (Map<BlockPos, BlockPos>) rc[2]; dist = d0; prev = p0; }
        else { dist = new HashMap<>(); prev = new HashMap<>(); trailReach(g, dim, tr, ia, dist, prev); if (reachMemo.size() > 16) reachMemo.clear(); reachMemo.put(rk, new Object[] {g.tickCount, dist, prev}); }
        double onR0 = w("trip.on_trail_blocks", 6); boolean reaches = dist.keySet().stream().anyMatch(c -> c.distSqr(to) <= onR0 * onR0); // (his trail goes there: off it only within the last few blocks, never a straight line through ground nobody has seen; stages 2394, 2396)
        BlockPos exit = null; double ev = Double.MAX_VALUE; for (var e : dist.entrySet()) { if (reaches && e.getKey().distSqr(to) > onR0 * onR0) continue; double v = e.getValue() * fT + groundGuess(g, dim, e.getKey(), to) * fG; if (v < ev) { ev = v; exit = e.getKey(); } } // (where he leaves his trail: the cell his trail and the ground off it make quickest)
        if (exit == null || exit.equals(tr.get(ia))) return best;
        List<BlockPos> path = new ArrayList<>(); for (BlockPos c = exit; ; c = prev.get(c)) { path.add(c); if (c.equals(tr.get(ia))) break; } java.util.Collections.reverse(path);
        int ib = tr.indexOf(exit);
        groundHow = ""; int[] climbs = {0}; double rawT = trailS(g, path, climbs), g1 = groundS(g, dim, from, tr.get(ia)), g2 = groundS(g, dim, tr.get(ib), to), s = rawT * fT + (g1 + g2) * fG;
        double onR = w("trip.on_trail_blocks", 6); boolean onTrail = from.distSqr(tr.get(ia)) <= onR * onR && to.distSqr(tr.get(ib)) <= onR * onR;
        if (!onTrail && s >= best.s()) return best; // (both ends on his trail: that's the way he goes, never a straight line through ground nobody has seen; stage 2394, the S of corridor read as 12 blocks of straight ground, 2.8 s against 9 s walked)
        double err = measuredLegs(g, "trail") > 0 ? w("trip.trail_err", 0.15) : w("trip.trail_err_new", 0.4); // (a trail not yet walked against an estimate: a wide range, till his own legs narrow it)
        double lo = rawT * fT * (1 - err) + (g1 + g2) * fG * w("trip.ground_lo", 0.6), hi = rawT * fT * (1 + err) + (g1 + g2) * fG * w("trip.ground_hi", 1.7);
        List<Point> pts = new ArrayList<>(); pts.add(new Point(dim, from, 0)); double t = g1 * fG; pts.add(new Point(dim, tr.get(ia), t));
        for (int i = 8; i < path.size(); i += 8) pts.add(new Point(dim, path.get(i), t + rawT * fT * i / path.size()));
        t += rawT * fT; pts.add(new Point(dim, tr.get(ib), t)); pts.add(new Point(dim, to, t + g2 * fG));
        String how = "his trail " + path.size() + " cells" + (climbs[0] > 0 ? " (" + climbs[0] + " blocks of drops he took to climb back up)" : "") + (g1 + g2 >= 1 ? ", " + (int) (Math.sqrt(from.distSqr(tr.get(ia))) + Math.sqrt(tr.get(ib).distSqr(to))) + " blocks of ground he hasn't walked" + groundHow : "");
        return new Leg(s, lo, hi, rawT, g1 + g2, 0, how, pts);
    }

    /** A leg from anywhere to anywhere: within a world, or through the lit portal of his that leads there, the quickest. Null: none leads there. */
    public static Leg leg(ClaudeEntity g, String fromDim, BlockPos from, String toDim, BlockPos to) { // (kept 30 s per pair of 2-block cells and his trails' length to 32 cells, dropped when a factor moves: a plan with a leg home over 4000 trail cells took 259 ms, made 3 times a re-plan)
        String k = g.getUUID() + fromDim + (from.getX() >> 1) + "," + (from.getY() >> 1) + "," + (from.getZ() >> 1) + ">" + toDim + (to.getX() >> 1) + "," + (to.getY() >> 1) + "," + (to.getZ() >> 1) + "|" + (com.claudemod.entity.nav.Route.trailIn(g, full(fromDim)).size() >> 5) + "," + (com.claudemod.entity.nav.Route.trailIn(g, full(toDim)).size() >> 5);
        Object[] m = legMemo.get(k); if (m != null && g.tickCount - (int) m[0] < 600 && g.tickCount >= (int) m[0]) return (Leg) m[1];
        legSpent = false; Leg l = legNow(g, fromDim, from, toDim, to); if (legSpent) return l; /* (a leg the plan's spent searches priced by estimate: not kept, the next plan searches it; kept 30 s it read 26 s again with searches to spare: stage 2765) */ if (legMemo.size() > 400) legMemo.clear(); legMemo.put(k, new Object[] {g.tickCount, l}); return l;
    }
    private static final Map<String, Object[]> legMemo = new HashMap<>(), reachMemo = new HashMap<>();
    private static Leg legNow(ClaudeEntity g, String fromDim, BlockPos from, String toDim, BlockPos to) {
        if (fromDim.equals(toDim)) return sameDim(g, fromDim, from, to);
        Leg best = null; double cross = w("recovery.portal_cross_s", 4);
        for (var p : PortalMap.net(g).portals) { if (!p.dim.equals(fromDim) || !"lit".equals(p.state)) continue; var q = PortalMap.leadsTo(g, p); if (q == null || !q.dim.equals(toDim)) continue;
            Leg a = sameDim(g, fromDim, from, p.at), b = sameDim(g, toDim, q.at, to); double s = a.s() + cross + b.s();
            if (best != null && s >= best.s()) continue;
            List<Point> pts = new ArrayList<>(a.pts()); for (Point pt : b.pts()) pts.add(new Point(pt.dim(), pt.at(), pt.t() + a.s() + cross));
            best = new Leg(s, a.lo() + cross + b.lo(), a.hi() + cross + b.hi(), a.trailRaw() + b.trailRaw(), a.groundRaw() + b.groundRaw(), cross, a.how() + " to his portal at " + p.where() + ", through, then " + b.how(), pts); }
        if (best == null) { double flat = w("recovery.other_dim_trip_s", 180) / 2; best = new Leg(flat, flat * 0.5, flat * 2, 0, 0, 0, "no portal of his leads there: a flat price", List.of(new Point(fromDim, from, 0), new Point(toDim, to, flat))); } // (as DeathLog.tripS priced it: a pile across with no portal of his known isn't out of reach, it's unpriced; stage 740)
        return best;
    }

    // ---------------------------------------------------------------- clocks

    /** How far a chunk ticks round him: within his simulation distance, chunk to chunk, the larger of the two axes (the game's ticking ticket spreads a step a chunk, diagonals too; stage 2394 reads it off the server). */
    public static int simChunks(ServerLevel level) { return level.getServer().getPlayerList().getSimulationDistance(); }
    static boolean inRange(int sim, String dimA, BlockPos a, String dimB, BlockPos b) { return dimA.equals(dimB) && Math.max(Math.abs((a.getX() >> 4) - (b.getX() >> 4)), Math.abs((a.getZ() >> 4) - (b.getZ() >> 4))) <= sim; }
    /** The first moment (s) on the way his position brings that spot within range: points checked, and the stretch between two checked every 2 blocks. */
    static double firstInRange(int sim, List<Point> way, String dim, BlockPos at) {
        for (int i = 0; i < way.size(); i++) { Point p = way.get(i);
            if (i > 0) { Point a = way.get(i - 1); if (a.dim().equals(p.dim()) && a.dim().equals(dim)) { int n = Math.max(1, (int) (Math.sqrt(a.at().distSqr(p.at())) / 2)); for (int k = 1; k < n; k++) { double fr = (double) k / n; BlockPos m = BlockPos.containing(a.at().getX() + (p.at().getX() - a.at().getX()) * fr, a.at().getY(), a.at().getZ() + (p.at().getZ() - a.at().getZ()) * fr); if (inRange(sim, a.dim(), m, dim, at)) return a.t() + (p.t() - a.t()) * fr; } } }
            if (inRange(sim, p.dim(), p.at(), dim, at)) return p.t(); }
        return Double.NaN;
    }

    // ---------------------------------------------------------------- the order

    /** Every order of the stops (any of them left out) from where he stands: the most worth home before its clock, less the time it takes. */
    public static Plan best(ClaudeEntity g, ServerLevel level, String startDim, BlockPos start, List<Stop> stops0) { return best(g, level, startDim, start, stops0, null); }
    /** As best, the first stop held to {@code first} when given (the one he's on his way to: what keeping it is worth). */
    public static Plan best(ClaudeEntity g, ServerLevel level, String startDim, BlockPos start, List<Stop> stops0, Object first) {
        long t0 = System.nanoTime(); searchEndNs = t0 + (long) (w("trip.route_total_ms", 60) * 1e6); searchNs = 0; searches = 0; // (his route searches for Nether ground: 60 ms a plan at most, on the server's thread)
        List<Stop> stops = new ArrayList<>(stops0); stops.sort((a, b) -> Double.compare(b.worthS(), a.worthS())); if (stops.size() > 6) stops = new ArrayList<>(stops.subList(0, 6)); // (the 6 most worth: 1957 orders)
        int n = stops.size(), sim = simChunks(level); Leg[][] legs = new Leg[n + 1][n];
        for (int j = 0; j < n; j++) legs[n][j] = leg(g, startDim, start, stops.get(j).dim(), stops.get(j).at());
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i != j) legs[i][j] = leg(g, stops.get(i).dim(), stops.get(i).at(), stops.get(j).dim(), stops.get(j).at());
        double spare = 0, top = 0; for (Stop s : stops) { spare += s.worthS(); top = Math.max(top, s.worthS()); } spare -= top; // (what he'd bank after the run: all of it but the set he wears)
        Decide.Option[] bank = new Decide.Option[n]; if (spare >= w("stash.far_min_s", 900)) for (int j = 0; j < n; j++) bank[j] = endAt(g, level, stops.get(j), spare); // (the run ends with the spare set banked as stash.spare will bank it there, not at the last pile: Day to Day 12-15)
        double timeCost = w("trip.time_cost", 1.0), margin = 0; int[] tried = {0}; // (no flat margin: each leg's own range is its uncertainty, and a loaded pile's clock is read exactly, its spread off it (piles); a flat 5 s left a pile 2 off with 4 s on it out as no chance, stage 2460)
        RISK.clear(); for (Stop s : stops) { double[] r = piglinRisk(g, s); if (r != null) RISK.put(s.key(), r); }
        Object[] bestOut = {null, Double.NEGATIVE_INFINITY}; // {int[] order, gain}
        int[] seq = new int[n]; boolean[] used = new boolean[n];
        java.util.function.IntConsumer[] dfs = new java.util.function.IntConsumer[1];
        List<Stop> fs = stops;
        dfs[0] = depth -> { // the sequence seq[0..depth) is a plan: priced
            tried[0]++; double gain = depth == 0 ? 0 : price(g, sim, fs, legs, bank, seq, depth, timeCost, margin, null);
            if (gain > (double) bestOut[1] + 1e-6 || gain > (double) bestOut[1] - 1e-6 && bestOut[0] != null && depth < ((int[]) bestOut[0]).length) { bestOut[0] = java.util.Arrays.copyOf(seq, depth); bestOut[1] = gain; }
            for (int k = 0; k < fs.size(); k++) { if (used[k] || depth == 0 && first != null && fs.get(k).key() != first) continue; int prev = depth == 0 ? fs.size() : seq[depth - 1]; if (legs[prev][k] == null) continue; used[k] = true; seq[depth] = k; dfs[0].accept(depth + 1); used[k] = false; } };
        dfs[0].accept(0);
        int[] ord = (int[]) bestOut[0]; if (ord == null || first != null && ord.length == 0) ord = new int[0];
        double[] arrive = new double[ord.length], end = new double[ord.length], chance = new double[ord.length], keep = new double[ord.length], worthO = new double[ord.length], stakeO = new double[ord.length];
        price(g, sim, stops, legs, bank, ord, ord.length, timeCost, margin, new double[][] {arrive, end, chance, keep, worthO, stakeO});
        List<Stop> order = new ArrayList<>(); List<Leg> legOut = new ArrayList<>(); for (int i = 0; i < ord.length; i++) { order.add(stops.get(ord[i])); legOut.add(legs[i == 0 ? n : ord[i - 1]][ord[i]]); }
        Map<Stop, String> left = new java.util.LinkedHashMap<>();
        for (int k = 0; k < n; k++) { boolean in = false; for (int o : ord) in |= o == k; if (in) continue; Stop s = stops.get(k); Leg l = legs[n][k];
            if (l == null) { left.put(s, "no way of his leads there"); continue; }
            double st = s.runningNow() ? 0 : firstInRange(sim, l.pts(), s.dim(), s.at()); double endK = s.ticksLeft() < 0 ? Double.POSITIVE_INFINITY : (Double.isNaN(st) ? l.s() : st) + s.ticksLeft() / 20.0;
            left.put(s, l.lo() + margin > endK ? String.format("its clock ends at %.0f s, the soonest he's there %.0f s (%.0f-%.0f): no chance", endK, l.s(), l.lo(), l.hi()) : String.format("not worth its time in this plan (straight there %.0f s (%.0f-%.0f), its clock ends at %.0f s)", l.s(), l.lo(), l.hi(), endK)); }
        double total = ord.length == 0 ? 0 : arrive[ord.length - 1] + order.get(ord.length - 1).workS();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        StringBuilder tb = new StringBuilder(String.format("from %s (%s), %d stop(s) pending, clocks run within %d chunks of him, %d orders tried in %d ms%s: %s", start.toShortString(), startDim, n, sim, tried[0], ms, searches == 0 ? "" : " (" + searchNs / 1000000 + " ms of it in " + searches + " route search(es) of his)", order.isEmpty() ? "none" : String.join(", ", order.stream().map(Stop::name).toList())));
        for (var e : left.entrySet()) tb.append("; ").append(e.getKey().name()).append(" left out: ").append(e.getValue());
        for (int i = 0; i < order.size(); i++) { Stop s = order.get(i); Leg l = legOut.get(i);
            tb.append(String.format("\n  leg %d -> %s %s (%s): %.0f s [%.0f-%.0f] over %s; there at %.0f s", i + 1, s.name(), s.at().toShortString(), s.dim(), l.s(), l.lo(), l.hi(), l.how(), arrive[i]));
            if (s.ticksLeft() >= 0) tb.append(String.format("; its clock %s, %d s on it, ends at %.0f s: %.0f s to spare, a %.0f%% chance he's there in time", s.runningNow() ? "running now" : String.format("starts at %.0f s", end[i] - s.ticksLeft() / 20.0), s.ticksLeft() / 20, end[i], end[i] - arrive[i], 100 * chance[i]));
            double[] rk = RISK.get(s.key()); if (rk != null) tb.append(String.format("; in a %s piglins roam: its gold and armor (~%.0f s to get back off one) a %.0f%% chance still there when he is", rk[2] == 1 ? "crimson forest" : "nether waste", rk[1], 100 * keep[i])); }
        { StringBuilder tm = new StringBuilder(); double tt = 0; for (int i = 0; i < ord.length; i++) { Stop s = order.get(i); double[] rk = RISK.get(s.key()); double lossR = rk == null ? 0 : stakeO[i] * (1 - keep[i]); tm.append(String.format("%s%s worth %.0f%s x chance %.2f%s = %.0f", i == 0 ? "" : " + ", s.name(), worthO[i], worthO[i] < s.worthS() - 0.5 ? String.format(" (of %.0f: what an earlier stop already brings as the spare)", s.worthS()) : "", chance[i], rk == null ? "" : String.format(" (less %.0f of its gold and armor, %.0f%% kept)", lossR, 100 * keep[i]), chance[i] * (worthO[i] - lossR))); tt = arrive[i] + s.workS(); }
          double bk = ord.length > 0 && bank[ord[ord.length - 1]] != null ? bank[ord[ord.length - 1]].s() : 0; tb.append(String.format("\n  its terms: %s; less %.0f s of time; less %.0f s banking the spare set from the last; = %.0f", tm.length() == 0 ? "nothing" : tm.toString(), tt * timeCost, bk, (double) bestOut[1])); } // (each order's own numbers, so a turn says which one moved it: "C, B beats it by 408 s" lost pile B with no term on record, s1-5ae78053-1 18:02:07; stage 2788)
        if (ord.length > 0 && bank[ord[ord.length - 1]] != null) { var e = bank[ord[ord.length - 1]]; tb.append(String.format("\n  then the spare set (~%.0f s of it): %s, ~%.0f s (%s; stash.spare's ways, the cheapest)", spare, e.name(), e.s(), e.detail())); }
        return new Plan(order, left, legOut, arrive, end, chance, (double) bestOut[1], total, tried[0], tb.toString());
    }
    /** One order's worth: each stop's worth by the chance he's there before its clock ends (less the margin), his arrival anywhere in its range alike; less the time. Out: the arrivals, clock ends and chances. */
    static double price(ClaudeEntity g, int sim, List<Stop> stops, Leg[][] legs, Decide.Option[] bank, int[] seq, int depth, double timeCost, double margin, double[][] out) {
        List<Point> way = new ArrayList<>(); double t = 0, tLo = 0, tHi = 0, gain = 0; double[] arr = new double[depth], arrLo = new double[depth], arrHi = new double[depth], t0 = new double[depth];
        for (int i = 0; i < depth; i++) { Leg l = legs[i == 0 ? stops.size() : seq[i - 1]][seq[i]]; t0[i] = t; for (Point p : l.pts()) way.add(new Point(p.dim(), p.at(), p.t() + t)); t += l.s(); tLo += l.lo(); tHi += l.hi(); arr[i] = t; arrLo[i] = tLo; arrHi[i] = tHi; double wk = stops.get(seq[i]).workS(); t += wk; tLo += wk; tHi += wk; }
        for (int i = 0; i < depth; i++) { Stop s = stops.get(seq[i]); double end = Double.POSITIVE_INFINITY, lo = arrLo[i], hi = arrHi[i];
            double worthI = s.worthS();
            if (s.ticksLeft() >= 0) { double st = s.runningNow() ? 0 : firstInRange(sim, way, s.dim(), s.at()); if (Double.isNaN(st)) st = arr[i]; end = st + s.ticksLeft() / 20.0;
                if (st > 0) { lo = st; hi = st; for (int k = 0; k <= i; k++) { Leg l = legs[k == 0 ? stops.size() : seq[k - 1]][seq[k]]; double f = Math.max(0, Math.min(1, (t0[k] + l.s() - Math.max(st, t0[k])) / Math.max(1e-6, l.s()))); lo += f * l.lo(); hi += f * l.hi(); if (k < i && arr[k] >= st) { double wk = stops.get(seq[k]).workS(); lo += wk; hi += wk; } } } } // (only the way after its clock starts spreads his arrival against it: a pile across in the Nether ages once he's by it, so a slow way out of the cave starts its clock that much later too; rehearsal 12-16 01:16:31, C's 9% short lay all in leg 1 before its clock began, and the order turned with leg 1, stage 2468)
            double lim = end - margin, p = hi <= lim ? 1 : lo >= lim ? 0 : (lim - lo) / Math.max(1e-6, hi - lo); // (the chance he's there in time: a stop at its clock's edge is a gamble priced as one, never all or nothing at one end of the range)
            double[] rk = RISK.get(s.key()), keepAt = {1}; if (rk != null) { double st0 = s.runningNow() ? 0 : firstInRange(sim, way, s.dim(), s.at()); if (Double.isNaN(st0)) st0 = arr[i]; keepAt[0] = Math.exp(-rk[0] * Math.max(0, arr[i] - st0)); } // (a piglin about takes its gold and armor: from when its chunk ticks to when he's there; rehearsals s1-dd23 and s1-8b87, pile B's diamond leggings on a piglin 75 s into its clock, him at pile C first; stage 2709)
            if (out != null) { out[0][i] = arr[i]; out[1][i] = end; out[2][i] = p; if (out.length > 3) out[3][i] = keepAt[0]; }
            double stakeI = rk == null ? 0 : rk[1]; if (out != null && out.length > 5) { out[4][i] = worthI; out[5][i] = stakeI; }
            gain += p * (worthI - stakeI * (1 - keepAt[0])); }
        double banked = depth > 0 && bank != null && bank[seq[depth - 1]] != null ? bank[seq[depth - 1]].s() : 0; // (and the spare set banked from the last pile)
        return gain - t * timeCost - banked;
    }

    private static final Map<Object, double[]> RISK = new java.util.IdentityHashMap<>(); // a plan's stops' piglin risks: {rate a second, the worth at stake, 1 crimson forest / 2 nether waste}
    /** A pile of his in the Nether where piglins spawn, as he knows it (its biome, F3, where he died; its gold and armor on record): {the rate a second one finds and takes it, what getting that back costs him (recover.fight's price, at most its worth), the biome}. Null: none. Piglins spawn in crimson forests and nether wastes and take gold and armor better than they wear. shortcut: one rate per biome (tunables pile.piglin_crimson_s 120, pile.piglin_wastes_s 400, live 2 of 3 rehearsals' crimson piles lost a piece in 75-150 s); a bastion near it ought to count more. */
    static double[] piglinRisk(ClaudeEntity g, Stop s) {
        if (!(s.key() instanceof DeathLog.Death d) || !"the_nether".equals(d.dim) || g.getServer() == null) return null;
        String b = DeathLog.biomeOf(g, d); // (where he died, on his record: priced from the overworld too)
        double mean = b.equals("crimson_forest") ? w("pile.piglin_crimson_s", 120) : b.equals("nether_wastes") ? w("pile.piglin_wastes_s", 400) : 0; if (mean <= 0) return null;
        // what one find takes: all the gold it loves (PiglinAi.wantsToPickup), and in each slot it can fill better the best piece for it
        // (Piglin.canReplaceCurrentItem: an empty armor slot or offhand takes any piece, a weapon only off a baby's empty hand, an adult's
        // golden sword or crossbow is kept). Rehearsal s1-4ee20d9f-1 03:00:24-42: one piglin at pile B took its sword, the four diamond
        // pieces, the shield, the gold ingot and the golden boots in 18 s; s1-34fe B the same, off C mostly the leggings, the one piece
        // that slid within its walk. Was the mean piece times 1.2 (0dcd9545); stage 2793.
        double at = 0, gold = 0; java.util.Map<net.minecraft.world.entity.EquipmentSlot, Double> slot = new java.util.EnumMap<>(net.minecraft.world.entity.EquipmentSlot.class); java.util.Map<net.minecraft.world.entity.EquipmentSlot, net.minecraft.world.item.ItemStack> wear = new java.util.EnumMap<>(net.minecraft.world.entity.EquipmentSlot.class);
        for (String part : d.what.split(", ")) { String[] p = part.split(" "); if (p[0].isBlank()) continue; var it = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(p[0])); var st = new net.minecraft.world.item.ItemStack(it);
            boolean loved = st.is(net.minecraft.tags.ItemTags.PIGLIN_LOVED);
            if (!(it instanceof net.minecraft.world.item.ArmorItem || it instanceof net.minecraft.world.item.SwordItem || it instanceof net.minecraft.world.item.CrossbowItem || it instanceof net.minecraft.world.item.ShieldItem || loved)) continue;
            int n = 1; try { if (p.length > 1) n = Integer.parseInt(p[1]); } catch (NumberFormatException e) { } double each = com.claudemod.director.ClaudeLife.worthEach(st); at += each * n;
            if (loved) { gold += each * n; continue; }
            var sl = it instanceof net.minecraft.world.item.ArmorItem a ? a.getEquipmentSlot() : it instanceof net.minecraft.world.item.ShieldItem ? net.minecraft.world.entity.EquipmentSlot.OFFHAND : net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND && each > slot.getOrDefault(sl, 0.0)) wear.put(sl, st);
            slot.merge(sl, each * (sl == net.minecraft.world.entity.EquipmentSlot.MAINHAND ? w("pile.piglin_baby_share", 0.2) : 1), Math::max); } // (a weapon: only a baby's hand is empty, 1 in 5 of those spawned, Piglin.finalizeSpawn)
        if (at <= 0) return null; double take = gold; for (double v : slot.values()) take += v; take = Math.min(at, take);
        // what the find costs him: getting it back, picked-up gear dropping for sure (Mob.equipItemIfPossible): recover.fight's own price on a
        // piglin at the pile wearing what one find takes, from the pile (his trip goes there), never more than its worth (Day to Day 12-21)
        double stake = take * w("recovery.trip_s_per_point", 3); var nl = g.getServer().getLevel(net.minecraft.world.level.Level.NETHER); var pg = nl == null ? null : net.minecraft.world.entity.EntityType.PIGLIN.create(nl);
        if (pg != null) { pg.moveTo(d.at.getX() + 0.5, d.at.getY(), d.at.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_SWORD)); /* (an adult's own) */ for (var e : wear.entrySet()) pg.setItemSlot(e.getKey(), e.getValue());
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) pg.getItemBySlot(sl).forEachModifier(sl, (a, m) -> { var ai = pg.getAttribute(a); if (ai != null && !ai.hasModifier(m.id())) ai.addTransientModifier(m); }); // (worn as a live one wears it, its armor and its hit: no tick puts them on)
            for (var o : g.work.recoverOpts(pg, d.at, stake)) stake = Math.min(stake, o.s()); }
        return new double[] {1 / mean, stake, b.equals("crimson_forest") ? 1 : 2};
    }

    // ---------------------------------------------------------------- his piles

    /** His pending piles as stops: worth (DeathLog.worthS), the clock left (a loaded pile's own items read exactly, else the count on file), running now when its chunk ticks. */
    public static List<Stop> piles(ClaudeEntity g, ServerLevel level) {
        List<Stop> out = new ArrayList<>(); String here = PortalMap.dim(level); char nm = 'A' - 1;
        for (var d : DeathLog.of(g)) { nm++; if (!d.pending()) continue; // (its letter by its place in his death list: the same pile the same letter, one gone or not)
            int left = 6000 - d.loadedTicks - (int) w("trip.count_step_ticks", 100); boolean running = false; // (on file it's counted in steps of 100 ticks while loaded: up to a step more has run than it says, World 21's "3600 of 6000: 2 min, or a few seconds less")
            if (d.dim.equals(here) && level.isLoaded(d.at) && level.isPositionEntityTicking(d.at)) { running = true; int min = Integer.MAX_VALUE; for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(d.at).inflate(8), i -> i.isAlive() && !g.isGift(i))) min = Math.min(min, Clocks.left(it) - (int) Math.ceil(20 * Math.sqrt(it.blockPosition().distSqr(d.at)) / Decide.sprint())); /* (each stack's clock less the steps to it from the pile's spot: the spread) */ if (min != Integer.MAX_VALUE) left = min; else continue; } // (loaded and nothing there: gone or his already, DeathLog.tick settles it; never the count on file again, it read a gone pile as fresh, stage 2397)
            out.add(new Stop(String.valueOf(nm), d.dim, d.at, DeathLog.worthS(d.what), Math.max(0, left), running, w("trip.pickup_s", 4), d)); }
        return out;
    }
    /** The pile his plan goes for first (null: none worth it). Made again every 5 s or when a pile's state changes; the one he's on his way to kept unless it's lost now or another order beats keeping it by trip.switch_s (no flip-flop on a second's difference); the plan said, and walked against its estimates (begin), when it changes. */
    /** His run's first pile. Asked again from inside its own making (a leg's price at dusk asks which pile his wait for first light loses, DeathLog.next): the answer his run holds, the last plan's, never a plan inside the plan (rehearsal s1-b0e6 06:16:23, the server down with a StackOverflowError; stage 2724). */
    public static DeathLog.Death firstPile(ClaudeEntity g, ServerLevel level) {
        if (!making.add(g.getUUID())) { Object[] m = memo.get(g.getUUID()); if (m != null) return (DeathLog.Death) m[2]; Plan cur = current(g); return cur == null || cur.order().isEmpty() ? null : (DeathLog.Death) cur.order().get(0).key(); }
        try { return firstPile0(g, level); } finally { making.remove(g.getUUID()); }
    }
    private static final java.util.Set<UUID> making = new java.util.HashSet<>();
    private static DeathLog.Death firstPile0(ClaudeEntity g, ServerLevel level) {
        closeReached(g); List<Stop> st = piles(g, level); if (st.isEmpty()) { active.remove(g.getUUID()); return null; }
        Active a0 = active.get(g.getUUID()); String key = PortalMap.dim(level) + (g.getBlockX() >> 5) + "," + (g.getBlockZ() >> 5) + (level.canSeeSky(g.blockPosition()) ? " up" : " under") + " leg " + (a0 == null ? -1 : a0.leg) + st.stream().map(s -> s.at().toShortString()).toList(); // (made again when what it rests on changes: his world, his 32-block patch, up or under the ground, a stop reached, a pile got, lost or new; and at most every trip.replan_s. Every 5 s it was made again standing still, its searches up to 1.7 s, 2 lag ticks, rehearsal s1-5c1c; stage 2602)
        boolean clocks = DeathLog.of(g).stream().anyMatch(d -> d.pending() && d.dim.equals(PortalMap.dim(level)) && level.isPositionEntityTicking(d.at)); // (a pile's clock running by him: its chance falls each second, the plan's every 5 s, as before; none running, time alone changes nothing: stages 2397, 2398)
        Object[] m = memo.get(g.getUUID()); if (m != null && key.equals(m[1]) && g.tickCount - (int) m[0] < (clocks ? 100 : 20 * w("trip.replan_s", 30)) && g.tickCount >= (int) m[0]) return (DeathLog.Death) m[2];
        Plan p = best(g, level, PortalMap.dim(level), g.blockPosition(), st), cur = current(g);
        { Stop dflt = null; double most = Double.NEGATIVE_INFINITY; for (Stop s : st) { Leg l = leg(g, PortalMap.dim(level), g.blockPosition(), s.dim(), s.at()); double net = s.worthS() - (l == null ? 1e9 : l.s()); if (net > most) { most = net; dflt = s; } } // his old first: the pile most worth its trip (DeathLog.next's), kept unless another order brings strictly more home; a second saved is no reason to leave a diamond pick for a pile of cobble (stage 740, the blaze session's rule)
          if (dflt != null && !p.order().isEmpty() && p.order().get(0).key() != dflt.key()) { Object dk = dflt.key(); Plan d = best(g, level, PortalMap.dim(level), g.blockPosition(), st, dk); if (!d.order().isEmpty() && d.chance()[0] >= w("trip.keep_first_chance", 0.05) && home(d) >= home(p) - w("trip.more_home_s", 1)) p = d; } } // (only a first stop he can still make: a lost one kept on that tie walked him to nothing, stage 2397)
        Object onWay = cur == null || active.get(g.getUUID()).leg >= cur.order().size() ? null : cur.order().get(active.get(g.getUUID()).leg).key();
        for (int r = 0; r < 2 && onWay != null && !p.order().isEmpty() && p.order().get(0).key() != onWay && st.stream().anyMatch(s -> s.key() == onWay); r++) { // a turn off his way that rests on a leg the plan's spent searches priced by estimate: that leg searched first, then the turn weighed on it (rehearsal s1-6dac 22:34:04: "C, B beats it by 1578 s" on C to B at 26 s by the cut estimate, 43-49 s searched; B left out 35 s later, its sword, shield and set lost; stage 2765)
            List<String> searched = new ArrayList<>(); long end0 = searchEndNs;
            try { searchEndNs = Long.MAX_VALUE; for (int i = 0; i < p.legs().size(); i++) { Leg l = p.legs().get(i); if (l == null || !l.how().contains("searches spent")) continue; Stop to = p.order().get(i); String fd = i == 0 ? PortalMap.dim(level) : p.order().get(i - 1).dim(); BlockPos fp = i == 0 ? g.blockPosition() : p.order().get(i - 1).at(); Leg l2 = leg(g, fd, fp, to.dim(), to.at()); searched.add("to " + to.name() + " " + Math.round(l.s()) + " s by estimate -> " + Math.round(l2.s()) + " s" + l2.how()); } } finally { searchEndNs = end0; }
            if (searched.isEmpty()) break;
            Plan p2 = best(g, level, PortalMap.dim(level), g.blockPosition(), st); ClaudeMod.LOGGER.info("[Claude trip] the turn to {} rested on a leg priced with the plan's route searches spent: searched it ({}), the orders weighed again: {} (TripPlan.firstPile)", String.join(", ", p.order().stream().map(Stop::name).toList()), String.join("; ", searched), String.join(", ", p2.order().stream().map(Stop::name).toList())); p = p2; }
        if (onWay != null && !p.order().isEmpty() && p.order().get(0).key() != onWay && st.stream().anyMatch(s -> s.key() == onWay)) {
            Plan keep = best(g, level, PortalMap.dim(level), g.blockPosition(), st, onWay);
            if (!keep.order().isEmpty() && keep.gain() >= p.gain() - w("trip.switch_s", 20)) { ClaudeMod.LOGGER.info("[Claude trip] his way to {} kept: the best order now ({}) beats it by {} s, under the {} s it takes to change his mind (TripPlan.firstPile)", keep.order().get(0).name(), String.join(", ", p.order().stream().map(Stop::name).toList()), (int) (p.gain() - keep.gain()), (int) w("trip.switch_s", 20)); p = keep; }
            else ClaudeMod.LOGGER.info("[Claude trip] his way to {} turned: {} beats it by {} s; kept it would read {} (TripPlan.firstPile)", keep.order().isEmpty() ? "-" : keep.order().get(0).name(), String.join(", ", p.order().stream().map(Stop::name).toList()), keep.order().isEmpty() ? -1 : (int) (p.gain() - keep.gain()), keep.order().isEmpty() ? "no way" : keep.table()); } // (each turn with the order it left and that order's own numbers, so which number moved is on record: rehearsal s1-40f7 14:03:13-14:04:41 turned four times and only the new orders were logged; stage 2743)
        said(g, p); if (cur == null || !cur.order().stream().map(Stop::key).toList().equals(p.order().stream().map(Stop::key).toList())) begin(g, p);
        DeathLog.Death d = p.order().isEmpty() ? null : (DeathLog.Death) p.order().get(0).key(); memo.put(g.getUUID(), new Object[] {g.tickCount, key, d}); return d;
    }
    private static final Map<UUID, Object[]> memo = new HashMap<>();
    /** What a plan brings home: each stop's worth by its chance of being there in time. */
    static double home(Plan p) { return p.gain() + p.totalS() * w("trip.time_cost", 1.0); }
    private static final Map<UUID, String> saidKey = new HashMap<>(); private static final Map<UUID, Integer> saidTick = new HashMap<>();
    static void said(ClaudeEntity g, Plan p) {
        String key = p.order().stream().map(s -> s.at().toShortString()).toList() + "|" + p.left().keySet().stream().map(s -> s.at().toShortString()).toList();
        if (key.equals(saidKey.get(g.getUUID()))) return; // (said when it changes: the same "B, C" 15 times in 25 min said nothing, rehearsal s1-5c1c)
        saidKey.put(g.getUUID(), key); saidTick.put(g.getUUID(), g.tickCount);
        ClaudeMod.LOGGER.info("[Claude trip] plan {} (TripPlan.best)", p.table());
    }

    // ---------------------------------------------------------------- each leg held against its estimate

    private static final class Active { Plan plan; int leg; int legTick; String dim; }
    private static final Map<UUID, Active> active = new HashMap<>();
    /** The plan he's walking now: each stop reached closes its leg, the time it took against the estimate, the factor of each kind it went over corrected. */
    public static void begin(ClaudeEntity g, Plan p) { if (p.order().isEmpty()) { active.remove(g.getUUID()); return; } Active a = new Active(); a.plan = p; a.leg = 0; a.legTick = g.tickCount; a.dim = PortalMap.dim(g.level()); active.put(g.getUUID(), a); }
    /** The pile his plan is on its way to, its spare as the plan reads it: its clock left now less his leg there by the plan's own leg (the same leg and clock the orders are priced on); MAX_VALUE with none, or no clock running. One read for the pickups beside his way (WorkGoal.pickupSkip): Clocks.spare read pile B at -50 s (a piglin's walk to it as its clock) the second the plan read +23 s, s1-5ae78053-1 18:01:59; stage 2788. */
    public static double aimedSpare(ClaudeEntity g, ServerLevel level) { Active a = active.get(g.getUUID()); if (a == null || a.plan == null || a.leg < 0 || a.leg >= a.plan.order().size()) return Double.MAX_VALUE; Stop s = a.plan.order().get(a.leg);
        if (!(s.key() instanceof DeathLog.Death d) || !d.pending() || !s.dim().equals(PortalMap.dim(level)) || !level.isPositionEntityTicking(d.at)) return Double.MAX_VALUE;
        Leg l = leg(g, s.dim(), g.blockPosition(), s.dim(), s.at()); return (6000 - d.loadedTicks) / 20.0 - (l == null ? 0 : l.s()); }
    public static Plan current(ClaudeEntity g) { Active a = active.get(g.getUUID()); return a == null ? null : a.plan; }
    /** The pile his trip is on its way to now (the plan's stop for the leg in hand) in that dimension, or null. One answer for "his pile" while two are open: the clocks read this one. */
    public static BlockPos aimedAt(ClaudeEntity g, String dim) { Active a = active.get(g.getUUID()); if (a == null || a.plan == null || a.leg < 0 || a.leg >= a.plan.order().size()) return null; Stop s = a.plan.order().get(a.leg); return s.dim().equals(dim) ? s.at() : null; }
    /** The stop his trip plan takes after the pile at spot in dim, or null: none pending after it (the plan's end is home). One answer for where he goes from a pile: recover_drops again for it (nextPileNext) and the run off a pile (Decide.grabAndRun) both read it. */
    public static Stop nextAfter(ClaudeEntity g, String dim, BlockPos spot) {
        Plan tp = current(g); if (tp == null) return null; int i = -1;
        for (int k = 0; k < tp.order().size(); k++) if (tp.order().get(k).dim().equals(dim) && tp.order().get(k).at().distSqr(spot) <= 8 * 8) i = k;
        return i < 0 || i >= tp.order().size() - 1 ? null : tp.order().get(i + 1);
    }
    /** An item of his by his run's plan: its pile's place in the order; -1 at a pile the plan left out (lost by its clock, or not worth its time); Integer.MAX_VALUE with no plan on, or at no pile of it. The idle pickup and recover_drops' look for valuables go by it (Day to Day 12-15: the sweep went 20 the other way for a pile the plan had dropped; stage 2462). */
    public static int rank(ClaudeEntity g, net.minecraft.world.entity.item.ItemEntity it) {
        Plan p = current(g); if (p == null) return Integer.MAX_VALUE; String dim = PortalMap.dim(it.level());
        for (int i = 0; i < p.order().size(); i++) { Stop s = p.order().get(i); if (s.dim().equals(dim) && it.blockPosition().distSqr(s.at()) <= 8 * 8) return i; }
        for (Stop s : p.left().keySet()) if (s.dim().equals(dim) && it.blockPosition().distSqr(s.at()) <= 8 * 8) return -1;
        return Integer.MAX_VALUE;
    }
    private static final Map<UUID, DeathLog.Death> aim = new HashMap<>();
    /** The pile recover_drops set off for: the plan's first stop turns with whoever asks the planner next, and the run then read as sent there already. */
    public static void aim(ClaudeEntity g, DeathLog.Death d) { aim.put(g.getUUID(), d); }
    /** Every second: the next stop reached? Every 5 s on a pile run (no fight on): the plan made again from where he is, and if its first stop isn't the one he's walking to (that one lost now, slowed or fought on the way; or another order far better), the run re-aimed: recover_drops asks DeathLog.next again. Day to Day 12-15: slowed on the way to the urgent pile, does he turn for the safe one while it's still safe? stage 2397 */
    public static void tick(ClaudeEntity g) {
        Active a = active.get(g.getUUID()); if (a == null || !(g.level() instanceof ServerLevel level)) return;
        if (g.tickCount % 100 == 3 && a.leg < a.plan.order().size() && !(g.currentTask instanceof Task.Attack) && !(g.currentTask instanceof Task.Flee)
                && (g.lastStep != null && g.lastStep.skill().equals("recover_drops") || g.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("recover_drops"))) && reaimHeld(g) == null) {
            if (g.work != null && g.work.underCover()) return; // (his box half built, or his way out of it: the turn is for after it; g.tasks.clear() took its walls off his queue, stage 2431)
            if (com.claudemod.director.ClaudeLife.runPrepAhead(g)) return; // (the run's prep in hand, its recover_drops behind it: no pile is walked to yet, the turn is recover_drops' own when it starts. Cleared with his tasks, the prep read "tried 0 s ago and not got" and the run failed: stage 1872 in a batch, 12-16 00:15:25; stage 2472)
            DeathLog.Death sent = g.lastStep != null && g.lastStep.skill().equals("recover_drops") ? aim.get(g.getUUID()) : null; if (sent != null && sent.status.equals("collected")) sent = null;
            Object was = sent != null ? sent : a.plan.order().get(a.leg).key(); DeathLog.Death now = firstPile(g, level);
            if (now != null && now != was) { Plan p = current(g); ClaudeMod.LOGGER.info("[Claude trip] re-aimed: from {} to {} (the plan made again from {}: {}) (TripPlan.tick)", was instanceof DeathLog.Death d0 ? d0.at.toShortString() : was, now.at.toShortString(), g.blockPosition().toShortString(), p == null ? "" : p.table().replace('\n', '|'));
                g.tasks.clear(); com.claudemod.director.ClaudeLife.dropCurrent(g); g.skillQueue.removeIf(s0 -> s0.skill().equals("recover_drops")); g.skillQueue.addFirst(new Skills.Step("recover_drops", "", 1)); return; }
            a = active.get(g.getUUID()); if (a == null) return; }
        if (a.leg >= a.plan.order().size()) { active.remove(g.getUUID()); return; }
        if (closeReached(g)) return;
        Stop s = a.plan.order().get(a.leg); Leg l = a.plan.legs().get(a.leg); double took = (g.tickCount - a.legTick) / 20.0;
        if (took > 3 * l.hi() + 60) { ClaudeMod.LOGGER.info("[Claude trip] leg {} -> {} {}: {} s, past three times its high estimate {} s: the plan's off, made again from here (TripPlan.tick)", a.leg + 1, s.name(), s.at().toShortString(), (int) took, (int) l.hi()); active.remove(g.getUUID()); }
    }
    /** The leg he's on closed if he's at its stop: timed against its estimate, the next leg begun. Asked each second and before any new plan replaces this one (the pickup sends recover_drops straight back to DeathLog.next, and the plan made then dropped the leg he'd just walked untimed: stage 2398). */
    static boolean closeReached(ClaudeEntity g) {
        Active a = active.get(g.getUUID()); if (a == null || a.leg >= a.plan.order().size()) return false;
        Stop s = a.plan.order().get(a.leg); double atR = w("trip.at_blocks", 2.5);
        if (!(s.dim().equals(PortalMap.dim(g.level())) && g.position().distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(s.at())) <= atR * atR)) return false;
        measured(g, a.leg + 1, s, a.plan.legs().get(a.leg), (g.tickCount - a.legTick) / 20.0);
        a.leg++; a.legTick = g.tickCount; if (a.leg >= a.plan.order().size()) active.remove(g.getUUID());
        return true;
    }
    /** Why the run isn't re-aimed now (null: it may be): a fight, a hit in the last 5 s, his cover half built or held. firstPile isn't even asked meanwhile: it would take the new plan as the one he's on, and the run would never turn once the danger's over. */
    static String reaimHeld(ClaudeEntity g) {
        String why = g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Flee || g.urgentAttacker != null ? "a fight on" : g.buildingCover() ? "his cover half built" : g.holdingCover() ? "holding in his cover"
            : g.getLastHurtByMob() != null && g.tickCount - g.getLastHurtByMobTimestamp() < 100 ? "hit in the last 5 s" : null; // (the mob with its stamp, as every other reader of it has it: the stamp alone is saved with him while his tick count starts again at 0, so a reopen read "hit" for the stamp's length, 5368 ticks on World 21's copy 12-16, and vanilla sets it again when it forgets the mob; stage 2502)
        if (why != null && g.tickCount % 600 == 3) ClaudeMod.LOGGER.info("[Claude trip] the run's plan not made again now: {} (TripPlan.tick)", why);
        return why;
    }
    /** One leg's time against its estimate: logged, and each kind's factor moved toward what it took (its share of the leg, damped). */
    public static void measured(ClaudeEntity g, int n, Stop s, Leg l, double took) {
        load(g); double est = l.s(), r = Math.max(0.2, Math.min(5, took / Math.max(0.5, est - l.crossS())));
        if (l.crossS() > 0 || est < w("trip.learn_min_s", 3)) { ClaudeMod.LOGGER.info("[Claude trip] leg {} -> {} {}: estimated {} s, took {} s: not learned from ({}) (TripPlan.measured)", n, s.name(), s.at().toShortString(), (int) Math.round(est), String.format("%.1f", took), l.crossS() > 0 ? "it crosses worlds: its time is the other world's walk, waits and fights too, never this world's ground" : "a leg of nothing: its arrival read twice"); return; } // (29 rehearsals: each run's first leg, overworld to Nether, raised the Nether's ground factor 1.00 -> 1.05-1.38 off the overworld's night and fights; a 0 s leg dropped the trail factor 1.10 -> 0.49)
        double fT = f(g, "trail"), fG = f(g, "ground." + s.dim()), partT = l.trailRaw() * fT, partG = l.groundRaw() * fG, sum = Math.max(1e-6, partT + partG);
        StringBuilder moved = new StringBuilder();
        for (Object[] kv : new Object[][] {{"trail", partT / sum}, {"ground." + s.dim(), partG / sum}}) { String k = (String) kv[0]; double share = (double) kv[1]; if (share < 0.05) continue;
            double[] c = calib.computeIfAbsent(k, kk -> new double[] {1.0, 0}); double old = c[0]; c[0] = Math.max(0.3, Math.min(5, old * Math.pow(r, share * w("trip.learn", 0.5)))); c[1]++; moved.append(String.format("%s %.2f -> %.2f; ", k, old, c[0])); }
        saveCalib(g); legMemo.clear();
        ClaudeMod.LOGGER.info("[Claude trip] leg {} -> {} {}: estimated {} s [{}-{}], took {} s ({}{}%){} (TripPlan.measured)", n, s.name(), s.at().toShortString(), (int) Math.round(est), (int) l.lo(), (int) l.hi(), String.format("%.1f", took), took >= est ? "+" : "", (int) Math.round(100 * (took - est) / Math.max(0.5, est)), moved.length() == 0 ? "" : "; " + moved.toString().trim());
    }
}
