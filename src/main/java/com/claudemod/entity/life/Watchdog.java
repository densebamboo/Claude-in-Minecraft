package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The no-progress watchdog (queue item 1, 2026-10-31): one layer under every task and skill.
 *
 * Each action has its own progress measure: a walk, a dig, a placement or a leap gets nearer its target than his best on it
 * (by a block), or gets it done; anything gets an item, breaks a block or heals. ClaudeLife.noticeStuck reads that measure on a
 * clock. This class adds what the clock can't see: the same action (same kind, same target) ending again and again without
 * getting there. The live cases: a sprint-jump missed 5 times in 10 s, a long-walk hop re-picking its own target every 2 s, a
 * craft failing on the same missing item over and over. Each restart looked like a fresh task to the clock.
 *
 * The ladder, rung by rung, for one action that keeps failing:
 *  1. another way to it: digging, bridging, pillaring, swimming (ClaudeLife.escapeStuck, an ActionPath MAY_DIG plan);
 *  2. round it: the target written off in Attempts and its copies dropped, so the planner picks another spot for the job;
 *  3. tell them, once, exactly what failed and what he tried; never wait for an answer, the plan goes on without it.
 * Every trip is logged with "[Claude watchdog]".
 */
public final class Watchdog {
    /** No-progress ends of one action, inside this window, before it trips. */
    public static final int REPEATS = 3;
    public static final int WINDOW = 20 * 60;
    /** A tripped action stays tripped this long: started again inside it, it goes straight to the next rung. */
    public static final int MEMORY = 20 * 120;
    /** The same failed skill line this many times within SKILL_WINDOW: the skill-level trip. */
    public static final int SKILL_REPEATS = 2;
    public static final int SKILL_WINDOW = 20 * 300;

    static final class St {
        final java.util.Map<String, Integer> placeGaveUp = new java.util.HashMap<>(); // item|cell -> tick of its last give-up (PLACE_REPEAT)
        int dragTicks; String dragBlock = ""; BlockPos dragAt; // walking into a block (leaves, a wall) and sliding along it
        int wetSince = -1, wetWalkT; double wetX, wetY, wetZ;              // in water since, from where
        double wetPath, wetWalkD, wetLx, wetLz;                    // blocks swum in all, and while walking (the way, not start to end)
        java.util.Map<String, Integer> wetJobs = new java.util.LinkedHashMap<>(); // every job he was at in the water, in ticks (D2D review 010339-22 11-11: 272 swum read as a walk to a furnace 32 off; it was 14 salmon caught by hand while the furnace cooked)
        String wetDoing = "nothing"; boolean wetWalk;             // what he was at in the water (the walk ends as he lands)
        int idleSince = -1; double idleX, idleZ;                  // no task, no queue, standing, since (IDLE)
        long stillPos = Long.MIN_VALUE; BlockPos stillWant, walkTo; int stillSince, stillBroken, stillItems, walkSeen; // same block, the same walk queued, nothing dug, nothing got, since (STUCK)
        long ssPos = Long.MIN_VALUE; int ssSince, ssBroken, ssPlaced, ssItems, ssRef, placedN; // same block, nothing dug, put down or got, whatever the task, and his refusals since (a standstill: Stuck)
        int startEst; String startWhat = "";                      // the running action's player-pace estimate in ticks, and what it is (SLOW)
        int tripAt = -1, tripBroken, tripItems; BlockPos tripPos; String tripWhat = ""; double legRun; // legRun: the legs of one walk so far (a leg with the next one queued is no trip) // a 16+ block walk that got there: something done within 10 s? (WASTED_TRIP)
        int handRun;                                              // tool blocks broken by hand in a row (BARE_HANDS)
        final Map<UUID, Integer> tossed = new HashMap<>();        // his junk throws still on the ground: entity -> tick (THROW_LOOP)
        final Map<net.minecraft.world.item.Item, Integer> tossedItem = new HashMap<>(); // last throw tick per item (THROW_LOOP)
        final Map<BlockPos, int[]> placedAt = new HashMap<>();    // his placements: {tick, blocks broken then, items then} (PLACE_BREAK)
        Object stepRef; String stepName = ""; int stepStart, stepBudget, stepExcused, stepNoTask; final Map<String, int[]> stepUse = new HashMap<>(); // the plan step under way: its player-pace budget and where its time went {ticks, budget} (PACE)
        int waitSince = -1, waitBroken; BlockPos waitAt;          // at a furnace, waiting (FURNACE_WAIT)
        final java.util.ArrayDeque<int[]> walks = new java.util.ArrayDeque<>(); // the last walks: {end tick, from x, z, to x, z, broken, items} (WASTED_WALK)
        double walked, lastWX = Double.NaN, lastWZ, lastWX0, lastWZ0; double pathLen = -1; // the walk under way: distance walked, its first path's length (ROUTE_DETOUR)
        final Map<String, Integer> fetched = new HashMap<>();     // chest|item -> tick he took it out (REPEAT_FETCH)
        final Map<String, int[]> jobs = new HashMap<>();          // skill target -> {tick it began, step identity} (SPLIT_JOB)
        final Map<String, int[]> ends = new HashMap<>();     // action key -> {no-progress ends, first tick}
        final Map<String, int[]> rung = new HashMap<>();     // action key -> {rung reached, tick}
        final Map<String, int[]> skills = new HashMap<>();   // failed skill line -> {times, first tick}
        final Map<String, Long> lastFeet = new HashMap<>();
        final Map<String, double[]> lastEnd = new HashMap<>(); // dig/place key -> {blocks broken, items, best distance, tick} at its last end
        final Map<String, String> tried = new HashMap<>();   // action key -> the ways tried so far, for the line to them
        final Map<String, String> what = new HashMap<>();    // action key -> what failed and how, from its trip
        final java.util.Set<String> told = new java.util.HashSet<>();
        int airRouteTick = -100000; float airRouteDig;                          // when drowningOut queued a dug way to air (the swim-up reflex stands aside for 10 s)
        java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> faceDug = new java.util.LinkedHashMap<>(); java.util.Map<BlockPos, Integer> faceDugAt = new java.util.HashMap<>(); // the land's face he opened while drowning (the escape's cut or the reflex's dig for air): its fill, put back once he's breathing and safe, whatever became of the way that dug it
        int droppedSaid = -100000; java.util.Set<Task> airRouteBefore; java.util.List<Task> airRouteDropped = new java.util.ArrayList<>(); // his queue as it stood before the dug way; the way's own steps dropped at a hand-back (never run after it)
        java.util.List<Task> airRouteSteps; double airRouteWet = 1, airRouteHave, airRoutePriced, airRouteRem0; // the dug way's own steps as queued: what is left of them is priced against his air each tick, its digs at the pace it was priced at
        BlockPos airRouteTo, airRouteAim; double airRouteD, airRouteBest; int airRouteBestTick; // its air cell, his eyes' distance to it then, the nearest since and when
        boolean airRouteShort; // the way can't finish before his air and health run out: getting nearer buys it no time from the reflex
        final java.util.Map<BlockPos, Integer> airFailed = new java.util.HashMap<>(); // air cells a dug way to got him no nearer (or was priced past his air), and when: back in the choice as tried (stage 1806)
        final Map<String, int[]> means = new HashMap<>();    // action key -> {ends excused as "something in front of it first", first tick}
        Task started; int startTick, startBroken, startItems; double startDist; // the action now running, as it began
        Map<String, Integer> bagAtStart;                     // (a chest action only: what he had going in)
        int broken;                                          // blocks he's broken (ClaudeLife.noteBroken)
        int made;                                            // crafts and furnace takes (a craft or smelt leaves fewer items than went in)
        String pending;                                      // a line to say on the next ClaudeLife tick (it has the player)
        final java.util.ArrayDeque<double[]> samples = new java.util.ArrayDeque<>(); // {tick, x, y, z, health, food, fire ticks}, one a second, the last 60
        double px = Double.NaN, py, pz; int pTick; Object pDim; int handOff = -100000; // (the last tick he was handing things over: give, a chest, a deposit)          // his position last tick (the silent-move check)
        java.util.UUID atkTarget; int atkSince; float atkHp; // the fight under way: whom, since when, its health then
        float plannedHp; int plannedAt = -100000; // a planned drop's damage as Leaps planned it (HEALTH FALLING leaves it out)
        int lastFall = -100000, lastNoEffect = -100000, lastMove = -100000; // (each detector says so at most every 30 s)
        java.util.Map<String, Integer> gear;                 // his important gear by item, a second ago
        java.util.Set<String> worn;                          // the kinds of it with a stack under a tenth of its wear, a second ago
        String quickLine; int quickTick, quickN;             // a skill line coming straight back
        String lastTold = ""; int lastTellTick = -1;                                // (stages read it)
        int trips;
        Task lastTargeted; int lastTargetedTick;             // the last task that had a cell to get to (a give-up often fires after its task was replaced)
        final java.util.ArrayDeque<Object[]> trace = new java.util.ArrayDeque<>(); // {first tick, last tick, line}: his body tick by tick and his tasks' starts and ends, the last 10 s (every incident prints it)
    }
    private static final Map<UUID, St> ST = new HashMap<>();
    private static int now(ClaudeEntity g) { return g.getServer().getTickCount(); } // ponytail: his own tickCount restarts at 0 on every dimension change; this state outlives the entity
    private static St st(ClaudeEntity g) { return ST.computeIfAbsent(g.getUUID(), k -> new St()); }
    public static void reset(ClaudeEntity g) { ST.remove(g.getUUID()); }
    public static void forgetFiled() { filed.clear(); } // (tests: the 10-min window past, or a restart)
    /** Parked lifted this job (the block arrived, he moved off, time passed): its trip and write-off go with it, so it runs again. */
    public static void cleared(ClaudeEntity g, Task t) { St s = ST.get(g.getUUID()); String k = key(t); if (s == null || k == null) return; s.rung.remove(k); s.ends.remove(k); s.told.remove(k); }
    public static int incidents; public static String lastIncident = ""; // (stages read them)
    public static final java.util.ArrayDeque<String> recentKinds = new java.util.ArrayDeque<>(); // the last 50 incidents' kinds (stages)
    public static String lastTold(ClaudeEntity g) { St s = ST.get(g.getUUID()); return s == null ? "" : s.lastTold; }
    public static int trips(ClaudeEntity g) { St s = ST.get(g.getUUID()); return s == null ? 0 : s.trips; }
    /** That action written off by the watchdog (tripped, within its 2 minutes): its source should not queue it again. */
    public static boolean off(ClaudeEntity g, Task t) { String k = key(t); return k != null && rung(g, k) > 0; }
    /** A block to break that a picker should pass over: written off here, or its reach or break failed in the last 2 minutes. The obsidian picker chose a written-off block 3 times a second (13:05 and 13:09, 2026-11-02) until the whole skill tripped. */
    public static boolean skipBreak(ClaudeEntity g, BlockPos p) { return off(g, new Task.Break(p)) || g.attempts.within(Attempts.Kind.REACH, p, g.tickCount, MEMORY) || g.attempts.within(Attempts.Kind.BREAK, p, g.tickCount, MEMORY); }
    public static int rung(ClaudeEntity g, String key) { St s = ST.get(g.getUUID()); int[] r = s == null ? null : s.rung.get(key); return r == null || now(g) - r[1] > MEMORY ? 0 : r[0]; }

    // ---------------------------------------------------------------- the measures

    /** What the action is for, as a cell: a walk's spot, a dig's block, a placement's cell, a leap's landing; null: no target. */
    public static BlockPos target(Task t) {
        return t instanceof Task.GoTo x ? x.pos() : t instanceof Task.Break x ? x.pos() : t instanceof Task.Place x ? x.pos() : t instanceof Task.Leap x ? x.land()
                : t instanceof Task.UseDoor x ? x.pos() : t instanceof Task.Chest x ? x.pos() : t instanceof Task.Deposit x ? x.pos() : t instanceof Task.Till x ? x.pos()
                : t instanceof Task.WallTorch x ? x.pos() : t instanceof Task.Replant x ? x.pos() : t instanceof Task.FurnaceTake x ? x.pos() : t instanceof Task.FurnaceLoad x ? x.pos() : null;
    }
    /** How far his feet are from the action's target; -1: no target (the clock's move measure applies). */
    public static double targetDist(ClaudeEntity g, Task t) { BlockPos p = t == null ? null : target(t); return p == null ? -1 : Math.sqrt(p.distToCenterSqr(g.position())); }

    /** One action, whatever record carries it: the same leap re-planned or the same walk re-issued is the same action. */
    public static String key(Task t) {
        if (t instanceof Task.GoTo x) return "walk to " + x.pos().toShortString();
        if (t instanceof Task.Break x) return "break " + x.pos().toShortString();
        if (t instanceof Task.Place x) return "place at " + x.pos().toShortString();
        if (t instanceof Task.Leap x) return com.claudemod.entity.nav.Leaps.kindName(x.kind()) + " from " + x.from().toShortString() + " to " + x.land().toShortString();
        return null;
    }

    /** Did the ended action get what it was for? null: it can't be told from here (no verdict, nothing counted). */
    public static Boolean achieved(ClaudeEntity g, Task t) {
        var level = g.level();
        BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        if (t instanceof Task.GoTo x) return Math.sqrt(x.pos().distToCenterSqr(g.position())) <= x.within() + 1.5 || g.work != null && g.work.inReachOf(x.pos()) && !level.getBlockState(x.pos()).getCollisionShape(level, x.pos()).isEmpty() && !com.claudemod.entity.goals.WorkGoal.legCell(level, x.pos(), x.within()); // (never a rung or a carpet he was to be in: every failed climb read as done) (a walk to a block, his furnace: in his reach is there, as walkTo ends it; 3 such ends at 5 off tripped it and a new furnace went down 2 off, live 16:28:12 11-11, D2D review 162904-23; stage 1565)
        if (t instanceof Task.Break x) { var s = level.getBlockState(x.pos()); return s.isAir() || s.canBeReplaced(); }
        if (t instanceof Task.Place x) { var b = net.minecraft.world.level.block.Block.byItem(x.item()); return b == net.minecraft.world.level.block.Blocks.AIR ? null : level.getBlockState(x.pos()).is(b) || level.getBlockState(x.pos()).getBlock().asItem() == x.item(); } // (on a wall a torch, a sign, a banner or a head is another block: 7 torches of his that were in, told as 7 failures, 00:51 12-22; stage 2923)
        if (t instanceof Task.FurnaceTake x && com.claudemod.mind.Mind.leftCooking(g, x.pos())) return true;
        if (t instanceof Task.Leap x) return Math.abs(feet.getX() - x.land().getX()) + Math.abs(feet.getZ() - x.land().getZ()) <= 1 && Math.abs(feet.getY() - x.land().getY()) <= 1;
        return null;
    }

    // ---------------------------------------------------------------- the action layer (WorkGoal)

    /**
     * WorkGoal is about to start this action. A tripped one (still in memory) isn't run as it was: false means drop it, the
     * ladder has queued the next way (or written it off). True: run it.
     */
    public static void noteBroken(ClaudeEntity g) { st(g).broken++; }
    /** He crafted something or took a furnace's output: work done, though his item count went down. */
    public static void noteMade(net.minecraft.world.entity.player.Player p) { if (p instanceof ClaudeEntity g) st(g).made++; }
    /** A walk ended again no nearer than his best on that walk within the window (a step cut and climbed back is no gain; blocks broken on the way don't count for a walk). Nearer by a block, and its count starts over. */
    private static boolean walkNoGain(St s, String k, ClaudeEntity g, Task t) {
        double d = targetDist(g, t); double[] last = s.lastEnd.get(k);
        boolean same = last != null && now(g) - last[3] <= WINDOW && d > last[2] - 1.0;
        s.lastEnd.put(k, new double[] {0, 0, same ? last[2] : Math.min(d, s.startDist), now(g)}); // (the mark stays put till he's a block past it: steps of 0.9 each add up; a stair climb out of a cave 50 up was written off on its 3rd step, D2D 182057-43, stage 1528)
        if (!same && last != null) s.ends.remove(k);
        return true;
    }
    /** The task put itself back with something in front of it (a step out of the cell, a walk to a stand spot, a wait, the block in front): its own bounded retry, not the loop (the gate's nook move: a double chest's two cells and his feet, stepped round in 2 s). */
    private static boolean meansFirst(ClaudeEntity g, Task t) { Task head = g.tasks.peek(); return head != null && !head.equals(t) && g.tasks.contains(t); }
    /** meansFirst, excused 3 times per action in the window; past that, what it keeps putting in front isn't working (a swim to the shore in front of the same walk, 3 h at 541,12,126 on 2026-11-02, never counted). */
    private static boolean meansAgain(St s, String k, ClaudeEntity g, Task t) {
        if (!meansFirst(g, t)) return false;
        int[] m = s.means.get(k); if (m == null || now(g) - m[1] > WINDOW) { m = new int[] {0, now(g)}; s.means.put(k, m); }
        return ++m[0] <= 3;
    }
    /** The same dig or placement ended again with nothing gained since its last end: no block broken, no item got, not nearer its cell, and his feet in the same cell. Any of those, and its count starts over (the block in front cleared first, a nudge to a stand spot: progress). */
    private static boolean repeatNoGain(St s, String k, ClaudeEntity g, Task t) {
        double d = targetDist(g, t); int it = items(g); long feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()).asLong();
        double[] last = s.lastEnd.get(k);
        boolean same = last != null && last[0] == s.broken && last[1] == it && d > last[2] - 1.0 && now(g) - last[3] <= WINDOW && s.lastFeet.getOrDefault(k, Long.MIN_VALUE) == feet; // (standing where he stood: a step out of the cell first, a nudge to a stand spot, moves him; that's a means, not the loop)
        s.lastEnd.put(k, new double[] {s.broken, it, Math.min(d, last != null && same ? last[2] : d), now(g)}); s.lastFeet.put(k, feet); // (the cell as a long, apart: a double loses it at these coordinates)
        if (!same && last != null) s.ends.remove(k);
        return true;
    }
    private static int items(ClaudeEntity g) { int n = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) n += g.inventory.items.getItem(i).getCount(); return n; }
    public static boolean starting(ClaudeEntity g, Task t) {
        St s0 = st(g); s0.started = t; s0.startTick = now(g); s0.startBroken = s0.broken; s0.startItems = items(g); s0.startDist = targetDist(g, t);
        if (t instanceof Task.GoTo w) { s0.walkSeen = now(g); s0.walkTo = w.pos(); } // (a walk that starts and ends between two of stuck()'s looks still counts as queued)
        if (t instanceof Task.Chest) { s0.bagAtStart = new HashMap<>(); for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (!it.isEmpty()) s0.bagAtStart.merge(it.getHoverName().getString(), it.getCount(), Integer::sum); } } else s0.bagAtStart = null;
        try { paceAndSight(g, s0, t); } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude watchdog] pace estimate threw", e); }
        if (target(t) != null) { s0.lastTargeted = t; s0.lastTargetedTick = now(g); }
        record(s0, now(g), "START " + t + (s0.startDist >= 0 ? String.format(" (%.1f off)", s0.startDist) : ""));
        String k = key(t); if (k == null) return true;
        int r = rung(g, k); if (r == 0) return true;
        Boolean got = achieved(g, t); if (Boolean.TRUE.equals(got) && !(t instanceof Task.GoTo)) return true; // (already done: the task ends at once by itself)
        if (t instanceof Task.GoTo && r < 2) return true; // a walk on rung 1 runs behind its MAY_DIG way (that's the way)
        if (r >= 3) { StringBuilder nx = new StringBuilder(); int i = 0; for (Task q : g.tasks) { if (i++ >= 4) break; nx.append(q).append(" by ").append(ClaudeEntity.originOf(q)).append("; "); }
            ClaudeMod.LOGGER.info("[Claude watchdog] {} picked again, written off and told: not run; queued by {}, current {}, next [{}] (Watchdog.starting)", k, ClaudeEntity.originOf(t), g.currentTask, nx); return false; } // (who keeps queuing it: 326 of these in 31 s at 07:21 11-05, REVIEW-145, its source never named)
        ClaudeMod.LOGGER.info("[Claude watchdog] {} again after it tripped (rung {}): not run as it was, next way (Watchdog.starting)", k, r);
        climb(g, t, k, ClaudeChat_describe(g, t) + ": picked again after it kept failing");
        return false;
    }

    /** WorkGoal: the action ended (why: its exit line, or null). Counts it if it ended without its progress. */
    public static void ended(ClaudeEntity g, Task t, String why) {
        { double d = targetDist(g, t); record(st(g), now(g), "END " + t + " after " + (g.work == null ? "?" : g.work.taskAge()) + "t" + (d >= 0 ? String.format(", %.1f off", d) : "") + (why == null ? "" : ": " + why)); }
        try { endChecks(g, st(g), t); } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude watchdog] end checks threw", e); }
        String k = key(t); if (k == null) return;
        Boolean got = achieved(g, t); if (got == null) return;
        St s = st(g);
        if (got) { s.ends.remove(k); return; }
        // Counted: a leap that came down off its landing (or wasn't taken), and a walk that ran and ended no nearer, nothing
        // broken or picked up on the way. Not counted: digs and placements (their exits re-queue them by design: the block in
        // front first, a nudge to a stand spot; the clock covers them), and a walk that ended at once (the walker turned it down
        // itself: its own "skipped this time (n of 3)" and MindLog's conflict line cover those).
        boolean mine = t.equals(s.started); // (the same action, the record that started it: by value, as the keys are)
        int ran = mine ? now(g) - s.startTick : 0;
        boolean madeSome = mine && (s.broken != s.startBroken || items(g) != s.startItems);
        boolean counted = t instanceof Task.Leap
                || t instanceof Task.GoTo && mine && ran > 3 && !meansAgain(s, k, g, t) && walkNoGain(s, k, g, t) // (nearer than his best on that walk over the window, or it's no progress: a one-block step cut and undone the next moment isn't; live 09:48 World 15, 21 "stepping off" in 80 s, net nothing) // (a leg that hands over to its own route's digs, blocks broken between legs and him nearer: progress; live 06:47 World 15 digging stairs home, 130 -> 113 off, tripped every few seconds)
                || (t instanceof Task.Break || t instanceof Task.Place) && mine && !madeSome && !meansAgain(s, k, g, t) && repeatNoGain(s, k, g, t); // (a dig or a placement refused and re-queued with nothing broken, nothing got and no nearer since its last end: live 03:18 World 15, 270 refused digs and the watchdog never saw them)
        if (!counted) { if (t instanceof Task.GoTo || t instanceof Task.Leap) ClaudeMod.LOGGER.info("[Claude watchdog] {} ended short, not counted ({}) (Watchdog.ended)", k, !mine || ran <= 3 ? (why != null ? "ended at once: " + why : "ended at once: the walker's own refusal") : madeSome ? "broke or got something on the way" : meansFirst(g, t) ? "something queued in front of it first" : "got nearer"); return; } // (the rung stays for MEMORY: it came good, but a fresh trip on it climbs on)
        int[] e = s.ends.get(k);
        if (e == null || now(g) - e[1] > WINDOW) { e = new int[] {0, now(g)}; s.ends.put(k, e); }
        e[0]++;
        ClaudeMod.LOGGER.info("[Claude watchdog] {} ended without getting there ({}): {} in {} s (Watchdog.ended)", k, why == null ? "no reason given" : why, e[0], (now(g) - e[1]) / 20);
        if (e[0] >= REPEATS) { s.ends.remove(k); trip(g, t, k, e[0] + " times in " + Math.max(1, (now(g) - e[1]) / 20) + " s" + (why == null ? "" : " (" + why + ")")); }
    }

    /**
     * MindLog's [Claude conflict] (the same thing refused 3 times in 60 s). Logged against the running action only: a refusal is
     * one of his own rules holding him, and the next ways (digging to it, going round) would walk him through that rule (the gate:
     * a follow walk held in place, written off, sent him off; a dig re-queued behind the block in front is progress).
     */
    public static void conflict(ClaudeEntity g, BlockPos pos, String job) {
        Task t = g.currentTask; if (t == null || !pos.equals(target(t))) return;
        ClaudeMod.LOGGER.info("[Claude watchdog] conflict on the running action {}: {} (logged, not acted on) (Watchdog.conflict)", key(t), job);
    }

    /** The clock (ClaudeLife.noticeStuck, 45 s) dropped this action after his own way out didn't get him nearer: on the ladder at "gone round", so picking it again tells them. */
    public static void writtenOff(ClaudeEntity g, String k, String what) {
        if (k == null) return;
        St s = st(g); s.trips++;
        s.rung.put(k, new int[] {2, now(g)}); s.what.put(k, what);
        s.tried.put(k, "the straight way, " + com.claudemod.director.ClaudeLife.escapeSaid(g) + ", dropping it for another"); // (what his own way out was, as escapeStuck found it: live 04:53 11-12 "his own way out (digging, bridging, pillaring)" said over a way of 0 digs, 0 put down; stage 1596)
        ClaudeMod.LOGGER.info("[Claude watchdog] {}: written off by the clock ({}): picked again, they're told (Watchdog.writtenOff)", k, what);
    }

    private static void trip(ClaudeEntity g, Task t, String k, String how) {
        St s = st(g); s.trips++;
        String what = ClaudeChat_describe(g, t) + ": " + how;
        ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: {}", k, what);
        incident(g, "TRIP", k + ": " + what);
        s.what.put(k, what);
        mark(g, t);
        climb(g, t, k, what);
    }

    /** The failed target in Attempts, by kind (the planners read these: another tree, another stand spot, the way round). */
    private static void mark(ClaudeEntity g, Task t) {
        BlockPos at = g.blockPosition();
        if (t instanceof Task.GoTo x) g.attempts.fail(Attempts.Kind.WALK, x.pos(), g.tickCount, at);
        else if (t instanceof Task.Break x) g.attempts.fail(Attempts.Kind.REACH, x.pos(), g.tickCount, at);
        else if (t instanceof Task.Place x) g.attempts.fail(Attempts.Kind.PLACE, x.pos(), g.tickCount, at);
        else if (t instanceof Task.Leap x) g.attempts.fail(Attempts.Kind.WALK, x.land(), g.tickCount, x.from());
    }

    /** One rung up the ladder for this action. */
    private static void climb(ClaudeEntity g, Task t, String k, String what) {
        St s = st(g);
        int[] r = s.rung.get(k); if (r == null || now(g) - r[1] > MEMORY) r = new int[] {0, 0};
        r[0]++; r[1] = now(g); s.rung.put(k, r);
        if (r[0] > 3) r[0] = 3;
        String tried = s.tried.getOrDefault(k, "the straight way");
        if (r[0] == 1 && !(t instanceof Task.Leap) && com.claudemod.director.ClaudeLife.escapeStuck(g, (ServerLevel) g.level(), t)) {
            s.tried.put(k, tried + ", " + com.claudemod.director.ClaudeLife.escapeSaid(g));
            ClaudeMod.LOGGER.info("[Claude watchdog] {}: rung 1, his own way to it (dig, bridge, pillar, swim) in front (Watchdog.climb)", k);
            return;
        }
        if (r[0] <= 2) {
            boolean noOwnWay = r[0] == 1 && !(t instanceof Task.Leap); // (escapeStuck just looked and found none; a second trip had its plan already, a leap never asks)
            r[0] = 2;
            int n = 0; for (var it = g.tasks.iterator(); it.hasNext(); ) if (k.equals(key(it.next()))) { it.remove(); n++; }
            mark(g, t);
            s.tried.put(k, tried + (noOwnWay ? ", no way to dig, bridge or pillar to it found" : "") + ", going round"); // (was "digging/bridging (no way found)" whatever had been tried: D2D reviews 16 and 84, a dig dropped after 1 tick and no bridge, said as tried)
            ClaudeMod.LOGGER.info("[Claude watchdog] {}: rung 2, written off ({} queued copies dropped): the way round, another spot for the job (Watchdog.climb)", k, n);
            return;
        }
        String tr = s.tried.getOrDefault(k, tried); boolean ownWay = (tr.contains("my own way:") || tr.contains("a walk round (")) && !tr.contains("no way to dig, bridge or pillar"); /* (his own way was made and didn't hold: a hand there changes nothing; live 20:29:13 11-12, his walk's put held back by his own ore-hole rule, "a hand there would help" read as asking for help, review 203000-43) */
        tell(g, k, "stuck: " + s.what.getOrDefault(k, what) + "; tried " + tr + ". moving on to something else" + (ownWay ? "" : ", a hand there would help"));
        for (var it = g.tasks.iterator(); it.hasNext(); ) if (k.equals(key(it.next()))) it.remove();
    }

    // ---------------------------------------------------------------- the skill layer (ClaudeLife's plan steps)

    /** A plan step's result: the same failure again inside SKILL_WINDOW, nothing it lacked come in, is no progress on that step. */
    public static void skillRan(ClaudeEntity g, Skills.Step step, String result) {
        if (result == null) return;
        String sk = step.skill() + (step.target() == null || step.target().isBlank() ? "" : " " + step.target());
        St s = st(g);
        if (!result.startsWith("failed")) { if (result.startsWith("done") || result.startsWith("crafted") || result.startsWith("smelted")) { s.skills.keySet().removeIf(x -> x.startsWith(sk + "|")); s.rung.keySet().removeIf(x -> x.startsWith("skill " + sk + "|")); } return; }
        if (result.contains("it's night") || result.contains("it's day,")) return; // (a wait, not a failure)
        String k = sk + "|" + result.replaceAll("\\d+", "#"); // (counts in the line aren't a new failure)
        int[] e = s.skills.get(k);
        if (e == null || now(g) - e[1] > SKILL_WINDOW) { e = new int[] {0, now(g)}; s.skills.put(k, e); }
        e[0]++;
        ClaudeMod.LOGGER.info("[Claude watchdog] {} -> {}: {} time(s) in {} s (Watchdog.skillRan)", sk, result, e[0], (now(g) - e[1]) / 20);
        if (e[0] < SKILL_REPEATS) return;
        s.trips++;
        String fk = sk; String lacks = missing(result);
        int r = s.rung.containsKey("skill " + k) && now(g) - s.rung.get("skill " + k)[1] <= SKILL_WINDOW ? s.rung.get("skill " + k)[0] : 0; // (a trip hours old starts over at rung 0, its recoveries included, as the action layer forgets after MEMORY)
        s.rung.put("skill " + k, new int[] {r + 1, now(g)});
        if (r == 0 && "craft".equals(step.skill()) && lacks != null && gatherable(lacks) == null) { // the next way for a craft short of what it's made of: obtain it, the whole chain worked out (mine, smelt, then craft), not the bare craft again (live World 15: "craft iron_pickaxe -> missing iron_ingot" with raw iron and coal on him; "craft diamond_leggings -> missing diamond", 5 of 7)
            g.skillQueue.addFirst(new Skills.Step("obtain", step.target(), Math.max(1, step.count())));
            g.nextPlanTick = Math.min(g.nextPlanTick, g.tickCount);
            ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: \"{}\" {} times: obtain {} instead (its {} smelted, mined or made first) (Watchdog.skillRan)", sk, result, e[0], step.target(), lacks);
            return;
        }
        if (r == 0 && lacks == null && (result.contains("no building blocks") || result.matches("(?s).*collect (logs|stone|cobblestone|cobble)( or (logs|stone|cobblestone))? first.*"))) { // ("build_here -> failed: no building blocks (collect logs or stone first)": the line says what to get)
            g.skillQueue.addFirst(step); g.skillQueue.addFirst(new Skills.Step("collect", "cobblestone", 16));
            g.nextPlanTick = Math.min(g.nextPlanTick, g.tickCount);
            ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: \"{}\" {} times: cobblestone first, then the step again (Watchdog.skillRan)", sk, result, e[0]);
            return;
        }
        if (r == 0 && lacks != null && gatherable(lacks) != null) { // the next way: get what it lacks first, then the step again
            String gat = gatherable(lacks);
            g.skillQueue.addFirst(step);
            g.skillQueue.addFirst(new Skills.Step("collect", gat, gat.equals("logs") ? 6 : Math.max(0, com.claudemod.director.ClaudeLife.collectHeld(g, gat)) + 8)); // (collect's count is the total on him: 8 over what he holds)
            g.nextPlanTick = Math.min(g.nextPlanTick, g.tickCount);
            ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: \"{}\" {} times: the {} it lacks first (collect {}), then the step again (Watchdog.skillRan)", sk, result, e[0], lacks, gat);
            return;
        }
        if (r == 0) { // the first time round it is his to think through: what is going on, what the step was for, every way a player could get there (live 14:20 12-04: use_entity villager fletcher refused twice in 8 s where he took three planks for a village; skipped, "could you help with that?" said 28 s into the job, the trade dropped for good two minutes on)
            g.blockedOn = sk + " -> " + result + " (" + e[0] + " times in " + Math.max(1, (now(g) - e[1]) / 20) + " s)";
            g.nextPlanTick = Math.min(g.nextPlanTick, g.tickCount);
            ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: \"{}\" {} times: his to think through (the next plan is asked what is going on and for every way to what the step was for); no skip, nobody asked (Watchdog.skillRan)", sk, result, e[0]);
            s.skills.remove(k);
            return;
        }
        g.failCount.put(fk, 3); // (the plan runner skips a step at 3: the planner picks another way)
        String line = sk.replace('_', ' ') + " keeps failing: " + result.substring(result.indexOf(':') + 1).trim().split("[:;]", 2)[0].trim() + " (" + e[0] + " times in " + Math.max(1, (now(g) - e[1]) / 20) + " s" /* (the gist, as a player says it: the skill's list of what it weighed stays in his log and his planner's view; rr-audit 02:30:13 12-20 "no bed to sleep in: the free bed at 98, 68, 171: someone's in it; ... a stronghold within 5 (seen or heard) ..." in chat) */
                + (r > 0 ? ", " + triedFirst(step.skill(), lacks) + " and it still failed" : "") + "). " + ((step.skill().equals("recover_drops") || step.skill().equals("enter_portal")) && !g.commandActive && DeathLog.of(g).stream().anyMatch(DeathLog.Death::pending) ? "I'm not leaving my things at that, I'll come back at it" : "doing something else for now") + ", could you help with that?"; // (his run's own step: it comes back as a priced choice, ClaudeLife.runBlocked)
        ClaudeMod.LOGGER.info("[Claude watchdog] TRIP {}: \"{}\" {} times: skipped, the planner told, them told (Watchdog.skillRan)", sk, result, e[0]);
        tell(g, "skill " + sk, line, plain(sk, result) + (line.contains("come back at it") ? ". not leaving it at that though, i'll be back at it" : "") + (lacks != null ? ". got any?" : ". can you help me out?"));
        s.skills.remove(k);
    }

    /** "missing cobblestone" / "you are missing 3 oak planks" -> the thing it lacks; null if the line names none. */
    public static String missing(String result) {
        var m = java.util.regex.Pattern.compile("missing (?:\\d+ |#\\s?)?([a-z_ ]+?)(?:\\)|,|;|$| for | to | \\()").matcher(result.toLowerCase());
        return m.find() ? m.group(1).trim() : null;
    }
    /** What a collect step gets for it (the same words the craft skill's own gather uses), or null. */
    /** What rung 0 did before this trip, said as it was (live 03:41: "got more null first" when it had gone to obtain the iron). */
    static String triedFirst(String skill, String lacks) {
        return gatherable(lacks) != null ? "got more " + gatherable(lacks) + " first" : "craft".equals(skill) && lacks != null ? "went for the " + lacks.replace('_', ' ') + " first" : "thought it through and tried another way first";
    }
    static String gatherable(String lacks) {
        if (lacks == null) return null;
        return lacks.contains("cobble") || lacks.equals("stone") ? "cobblestone" : lacks.contains("plank") || lacks.contains("log") || lacks.contains("stick") ? "logs" : null;
    }

    // ---------------------------------------------------------------- telling them

    /** Once per action, a line to them (said on the next ClaudeLife tick, which has the player). Never waits for an answer. */
    public static void tellOnce(ClaudeEntity g, String k, String line) { tell(g, k, line); }
    public static String triedForTest(ClaudeEntity g, String k) { return st(g).tried.get(k); } // (tests)
    private static void tell(ClaudeEntity g, String k, String line) { tell(g, k, line, line); }
    /** A failed step as he'd type it to a friend: what he can't do and what's missing. No step names, counts, or what he weighed (rr-audit 18:14:18 12-21: "sleep keeps failing: no bed to sleep in (2 times in 7 s, thought it through and tried another way first and it still failed)", stage 2847). */
    public static String plain(String step, String result) {
        String sk = step.trim().replaceAll(" x\\d+$", "").replace('_', ' '), lacks = missing(result);
        for (String[] w : new String[][] {{"go to", "get to"}, {"obtain", "get"}, {"collect", "get"}, {"craft", "make"}, {"recover drops", "get my stuff back"}, {"enter portal", "get through the portal"}, {"use entity", "do anything with the"}, {"use on", "use the thing at"}}) if (sk.equals(w[0]) || sk.startsWith(w[0] + " ")) { sk = w[1] + sk.substring(w[0].length()); break; }
        return "can't " + sk + ", " + (lacks != null ? "i need " + lacks.replace('_', ' ') : result.substring(result.indexOf(':') + 1).trim().split("[:;(]", 2)[0].trim().replace('_', ' '));
    }
    private static void tell(ClaudeEntity g, String k, String line, String say) {
        St s = st(g);
        if (s.told.contains(k)) { ClaudeMod.LOGGER.info("[Claude watchdog] {}: already told them once, not again (Watchdog.tell)", k); return; }
        if (now(g) - s.lastTellTick < 20 * 120 && s.lastTellTick > 0) { ClaudeMod.LOGGER.info("[Claude watchdog] {}: told them something {} s ago, not another line yet (at most one every 2 min): \"{}\" (Watchdog.tell)", k, (now(g) - s.lastTellTick) / 20, line); return; } // (live 06:47: 12 "stuck" lines in 2 minutes)
        s.told.add(k); s.lastTellTick = now(g);
        s.pending = say; s.lastTold = line;
        com.claudemod.director.ClaudeLife.lesson(g, line);
        ClaudeMod.LOGGER.info("[Claude watchdog] telling them: \"{}\"{} (Watchdog.tell)", line, say.equals(line) ? "" : ", as \"" + say + "\"");
    }
    /** ClaudeLife.noticeStuck: the pending line said. */
    public static void flush(ClaudeEntity g, ServerPlayer player) {
        St s = ST.get(g.getUUID()); if (s == null || s.pending == null || player == null) return;
        com.claudemod.director.ClaudeChat.say(player, s.pending, "watchdog: no progress");
        s.pending = null;
    }

    /** For the chat's truth: what he's on and how long it's gone nowhere; null if it's moving. */
    public static String stuckLine(ClaudeEntity g) {
        if (g.currentTask == null || g.progressTick <= 0) return null;
        int secs = (g.tickCount - g.progressTick) / 20;
        return secs < 10 ? null : ClaudeChat_describe(g, g.currentTask) + ", no nearer in " + secs + " s";
    }

    private static String ClaudeChat_describe(ClaudeEntity g, Task t) { try { return com.claudemod.director.ClaudeChat.describe(g, t); } catch (RuntimeException e) { return t.getClass().getSimpleName(); } }

    // ---------------------------------------------------------------- the every-tick detectors (WorkGoal.reflexes: any state)

    /** Important gear: iron or better tools, weapons and armor, a shield, a bow, flint and steel (the user's important-gear rule). One about to wear out isn't counted: its breaking is no loss to report. */
    static boolean important(net.minecraft.world.item.ItemStack st) {
        if (st.isEmpty()) return false;
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath();
        if (st.isDamageableItem()) return id.startsWith("iron_") || id.startsWith("diamond_") || id.startsWith("netherite_") || id.equals("shield") || id.equals("bow") || id.equals("crossbow") || id.equals("flint_and_steel");
        return false; // (diamonds, rods, pearls, eyes and buckets get used up in crafts and throws: no telling a loss from a use)
    }
    /** His important gear: pack, armor and off hand (a shield he put up there is still his: D2D bench 1103, stage 994). */
    private static java.util.Map<String, Integer> gearOf(ClaudeEntity g) {
        java.util.Map<String, Integer> m = new java.util.TreeMap<>();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var st = g.inventory.items.getItem(i); if (important(st)) m.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath(), st.getCount(), Integer::sum); }
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) { var st = g.getItemBySlot(sl); if ((sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) && important(st)) m.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath(), st.getCount(), Integer::sum); }
        return m;
    }

    /** Every tick, from the hazard layer: what no single task watches. */
    // ---- log-line detectors (the user 11-05: "everything that constitutes a bug logged properly"; docs/bugs/coverage.md): a failed step, a conflict, litter he logged, each an incident once per kind and spot in 10 min
    private static final java.util.concurrent.ConcurrentLinkedQueue<String> LOGGED = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static final java.util.Map<String, Integer> filed = new java.util.HashMap<>();
    public static boolean linesInTests = false; // (off in the gate: every stage's failed lines would file one; the line stage turns it on)
    /** One [Claude ...] line (from MindLog's appender, any thread). */
    public static void logged(String m) { if (!m.startsWith("[Claude incident]") && lineKind(m) != null) LOGGED.add(m); }
    static String lineKind(String m) {
        if (m.startsWith("[Claude litter]")) return "LITTER";
        if (m.startsWith("[Claude move] spin") || m.startsWith("[Claude move] shuffle")) return "SPIN";
        if (m.startsWith("[Claude smelt] fuel")) return m.contains("(whole logs)") ? "LOG_FUEL" : null; // (the user 11-04: "turn them into planks first": a log is 1.5 items of fuel, its 4 planks 6)
        if (m.startsWith("[Claude conflict]")) return m.contains("in his cover") ? null : "CONFLICT"; // (the night hold's status line repeats by design: not a fight)
        return m.contains("-> failed") ? "FAILED" : null;
    }
    /** The rate-limit key: the kind, the spot for litter, and its words without numbers or the [Claude x] tag (a skill line and the watchdog's echo of it are one). */
    static String lineKey(String kind, String m) {
        var spot = java.util.regex.Pattern.compile("-?\\d+, -?\\d+, -?\\d+").matcher(m);
        String words = m.replaceFirst("^\\[Claude [a-z]+\\] ", "").replaceAll("\\([^()]*\\)", "").replaceAll("\\d+", "#").replaceAll("[^A-Za-z#]+", " ").trim(); // (punctuation differs between a line and its echo)
        return kind + "|" + (kind.equals("LITTER") && spot.find() ? spot.group() : "") + "|" + words.substring(0, Math.min(50, words.length())); // (litter: each spot is its own mess; a conflict or failure is one rule's bug wherever it hits: by spot it was 90 an hour, World 17)
    }
    private static void lineIncidents(ClaudeEntity g) {
        for (String m; (m = LOGGED.poll()) != null; ) {
            if (com.claudemod.entity.ClaudeSpawner.testing && !linesInTests) continue;
            String kind = lineKind(m);
            if (kind.equals("LITTER") && litterSeen(g, m)) continue;
            fileOnce(g, kind, lineKey(kind, m), m.length() > 400 ? m.substring(0, 400) : m);
        }
    }
    private static java.util.Map<Long, String> litterFiled; // cell -> the block there when its LITTER was filed (kept in claude/litter-filed.txt over restarts)
    /** LITTER once per cell until the block there changes: the 10-min window and every restart refiled a block left standing (D2D 11-09: 304 incidents on 107 cells in 15 min, one cell 7 times). True: filed already for this block. */
    static boolean litterSeen(ClaudeEntity g, String m) {
        var sp = java.util.regex.Pattern.compile("(-?\\d+), (-?\\d+), (-?\\d+)").matcher(m); if (!sp.find()) return false;
        BlockPos at = new BlockPos(Integer.parseInt(sp.group(1)), Integer.parseInt(sp.group(2)), Integer.parseInt(sp.group(3)));
        java.nio.file.Path f = com.claudemod.entity.ClaudeSpawner.testing || g.getServer() == null ? null : g.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve("litter-filed.txt");
        if (litterFiled == null) { litterFiled = new java.util.HashMap<>();
            if (f != null && java.nio.file.Files.exists(f)) try { for (String ln : java.nio.file.Files.readAllLines(f)) { String[] kv = ln.split(" ", 2); if (kv.length == 2) litterFiled.put(Long.parseLong(kv[0]), kv[1]); } } catch (Exception e) { ClaudeMod.LOGGER.info("[Claude watchdog] litter-filed.txt unread: {}", e.toString()); } }
        String b = nm(g.level().getBlockState(at));
        if (b.equals(litterFiled.get(at.asLong()))) return true;
        litterFiled.put(at.asLong(), b);
        if (f != null) try { StringBuilder sb = new StringBuilder(); for (var e : litterFiled.entrySet()) sb.append(e.getKey()).append(' ').append(e.getValue()).append('\n'); java.nio.file.Files.createDirectories(f.getParent()); java.nio.file.Files.writeString(f, sb); } catch (Exception e) { ClaudeMod.LOGGER.info("[Claude watchdog] litter-filed.txt unwritten: {}", e.toString()); }
        return false;
    }
    /** An incident once per key in 10 min. */
    private static void fileOnce(ClaudeEntity g, String kind, String k, String why) {
        Integer t0 = filed.get(k);
        if (t0 != null && now(g) - t0 < 20 * 600 && now(g) >= t0) return;
        if (filed.size() > 500) filed.clear();
        filed.put(k, now(g));
        incident(g, kind, why);
    }
    /**
     * Movement a player wouldn't make, logged (World 17: dragging along leaves, a slow river crossing, neither in the log):
     * pushing forward into a block for 1 s+ ([Claude move] dragging, incident DRAG), and every spell in water with its length and
     * time ([Claude move] in water, incident WATER over 5 s while on a walk).
     */
    private static void dragAndWater(ClaudeEntity g, St s) {
        if (g.horizontalCollision && Math.abs(g.zza) > 0.1f && !g.isInWater()) {
            if (s.dragTicks++ == 0) {
                net.minecraft.world.phys.Vec3 f = net.minecraft.world.phys.Vec3.directionFromRotation(0, g.getYRot());
                BlockPos ahead = BlockPos.containing(g.getX() + f.x * 0.6, g.getY() + 0.5, g.getZ() + f.z * 0.6);
                if (g.level().getBlockState(ahead).isAir()) ahead = ahead.above();
                s.dragAt = ahead.immutable(); s.dragBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(g.level().getBlockState(ahead).getBlock()).getPath();
            }
            if (s.dragTicks == 20) { // (at 1 s, not at the end: pushing into a wall can go on for ever)
                String line = "dragging along " + s.dragBlock + " at " + s.dragAt.toShortString() + " for 1 s, now at " + g.blockPosition().toShortString() + ", doing " + (g.currentTask == null ? "nothing" : g.currentTask);
                ClaudeMod.LOGGER.info("[Claude move] {}", line);
                if (!com.claudemod.entity.ClaudeSpawner.testing || linesInTests) fileOnce(g, "DRAG", "DRAG|" + s.dragAt.asLong(), line);
            }
        } else s.dragTicks = 0;
        boolean wet = g.isInWater(); // (WATER files on the time walking in it: 50 s fishing in the shallows and a step out read as "52 s in water for 2 blocks", review 339; stage 996)
        if (wet && s.wetSince < 0) { s.wetSince = now(g); s.wetX = g.getX(); s.wetY = g.getY(); s.wetZ = g.getZ(); s.wetWalk = false; s.wetWalkT = 0; s.wetDoing = "nothing"; s.wetJobs.clear(); s.wetPath = 0; s.wetWalkD = 0; s.wetLx = g.getX(); s.wetLz = g.getZ(); }
        double wetStep = 0; if (wet) { wetStep = Math.hypot(g.getX() - s.wetLx, g.getZ() - s.wetLz); s.wetPath += wetStep; s.wetLx = g.getX(); s.wetLz = g.getZ(); }
        if (wet && g.currentTask != null) { s.wetDoing = g.currentTask.toString(); s.wetJobs.merge(g.currentTask.getClass().getSimpleName(), 1, Integer::sum); if (g.currentTask instanceof Task.GoTo) { s.wetWalk = true; s.wetWalkT++; s.wetWalkD += wetStep; } }
        else if (!wet && g.onGround() && s.wetSince >= 0) { // (landed: swimming bobs him out of the water every stroke)
            int ticks = now(g) - s.wetSince; s.wetSince = -1;
            if (ticks >= 20) {
                double d = Math.sqrt(Math.pow(g.getX() - s.wetX, 2) + Math.pow(g.getZ() - s.wetZ, 2));
                double pace = s.wetWalkT == 0 ? 0 : s.wetWalkD / (s.wetWalkT / 20.0);
                String line = String.format("in water %.1f s, ended %.0f blocks from where he went in (%.0f %.0f %.0f to %.0f %.0f %.0f, %.0f swum in all), doing %s now; walking %.1f s of it, %.0f blocks at %.1f a second", ticks / 20.0, d, s.wetX, s.wetY, s.wetZ, g.getX(), g.getY(), g.getZ(), s.wetPath, s.wetDoing, s.wetWalkT / 20.0, s.wetWalkD, pace)
                        + (s.wetJobs.size() > 1 ? "; his jobs in it: " + s.wetJobs.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).map(e -> e.getKey() + " " + String.format("%.1f", e.getValue() / 20.0) + " s").collect(java.util.stream.Collectors.joining(", ")) : "");
                ClaudeMod.LOGGER.info("[Claude move] {}", line);
                if (s.wetWalkT > 20 * 5 && s.wetWalk && pace < Weights.w("water.slow_bps", 1.8) && (!com.claudemod.entity.ClaudeSpawner.testing || linesInTests)) fileOnce(g, "WATER", "WATER|" + BlockPos.containing(s.wetX, s.wetY, s.wetZ).asLong(), line);
            }
        }
    }

    private static boolean on() { return !com.claudemod.entity.ClaudeSpawner.testing || linesInTests; }
    private static String nm(net.minecraft.world.level.block.state.BlockState st) { return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath(); }
    /** Any face of the block in his line of sight (a player sees a chest by its side, not only its middle). */
    public static boolean seen(ClaudeEntity g, BlockPos p) { // any of a face's centre and four corners in view: a player sees a face side-on too (live 07:59, a furnace beside his corridor)
        for (var d : net.minecraft.core.Direction.values()) for (int k = 0; k < 5; k++) {
            double u = k == 0 ? 0 : (k & 1) == 1 ? 0.4 : -0.4, v = k == 0 ? 0 : k < 3 ? 0.4 : -0.4;
            var at = net.minecraft.world.phys.Vec3.atCenterOf(p).add(d.getStepX() * 0.45 + (d.getAxis() == net.minecraft.core.Direction.Axis.X ? 0 : u), d.getStepY() * 0.45 + (d.getAxis() == net.minecraft.core.Direction.Axis.Y ? 0 : d.getAxis() == net.minecraft.core.Direction.Axis.X ? u : v), d.getStepZ() * 0.45 + (d.getAxis() == net.minecraft.core.Direction.Axis.Z ? 0 : v));
            if (g.level().clip(new net.minecraft.world.level.ClipContext(g.getEyePosition(), at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getBlockPos().equals(p)) return true;
        }
        return false;
    }
    /** A player's ticks to break this block with the best tool he carries (no enchantments: the estimate errs long). */
    static int breakTicks(ClaudeEntity g, BlockPos p, net.minecraft.world.level.block.state.BlockState st) {
        float h = st.getDestroySpeed(g.level(), p); if (h < 0) return -1; if (h == 0) return 1;
        float best = 1f; boolean harvest = !st.requiresCorrectToolForDrops();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); best = Math.max(best, it.getDestroySpeed(st)); if (it.isCorrectToolForDrops(st)) harvest = true; }
        return (int) Math.ceil(h * (harvest ? 30 : 100) / best);
    }
    private static final double PACE = Clocks.SPRINT / 20; // blocks a tick, a player sprinting
    /** Ore with every face against an opaque block: nothing a player could have seen it by. */
    public static boolean hiddenOre(net.minecraft.world.level.Level l, BlockPos p) {
        if (!l.getBlockState(p).is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) return false;
        for (var d : net.minecraft.core.Direction.values()) { var n = l.getBlockState(p.relative(d)); if (!n.canOcclude() || n.isAir()) return false; }
        return true;
    }
    /** A placement given up (WorkGoal's "placing X at P gave up"): the same item at the same cell again within 10 s is PLACE_REPEAT (Day to Day review 98/15/29, 11-05: tables and saplings into a filled cell or his own). */
    /** The one of this tool or station he carries already, in good shape (worn under watch.dup_worn of its life), said for the line; null: none, or it's not a tool or station. */
    public static String dupHeld(ClaudeInventory inv, net.minecraft.world.item.Item target) {
        boolean kind = target instanceof net.minecraft.world.item.DiggerItem || target instanceof net.minecraft.world.item.SwordItem || target instanceof net.minecraft.world.item.ShieldItem
                || target == net.minecraft.world.item.Items.CRAFTING_TABLE || target == net.minecraft.world.item.Items.FURNACE || target == net.minecraft.world.item.Items.SMOKER || target == net.minecraft.world.item.Items.BLAST_FURNACE;
        if (!kind) return null;
        for (int i = 0; i < inv.items.getContainerSize(); i++) { var st = inv.items.getItem(i); if (!st.is(target)) continue;
            if (!st.isDamageableItem() || st.getDamageValue() < st.getMaxDamage() * Weights.w("watch.dup_worn", 0.75)) return st.isDamageableItem() ? (st.getMaxDamage() - st.getDamageValue()) + " of " + st.getMaxDamage() + " uses left" : st.getCount() + " packed"; }
        return null;
    }
    /** STEP_DONE_IGNORED (Day to Day, review 117: "strip_mine iron_ore x9 -> no iron yet: pushing my branch" with 14-20 raw iron on him): a step goes on with "no X yet" while his pack already holds its count of X (tools and armor not counted). */
    public static String stepDone(ClaudeEntity g, Skills.Step st, String result) {
        if (st == null || result == null || st.count() <= 0) return null;
        var m = java.util.regex.Pattern.compile("\\bno ([a-z_]+(?: [a-z_]+)?) yet").matcher(result.toLowerCase()); if (!m.find()) return null;
        String what = m.group(1).trim().replace(' ', '_'); int have = 0; java.util.Set<String> kinds = new java.util.TreeSet<>();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.isEmpty() || it.isDamageableItem()) continue;
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it.getItem()).getPath(); if (!id.contains(what)) continue; have += it.getCount(); kinds.add(id); }
        if (have < st.count()) return null;
        String d = String.format("step %s %s x%d said \"%s\" with %d %s on him already, at %s", st.skill(), st.target(), st.count(), result.length() > 120 ? result.substring(0, 120) : result, have, String.join("/", kinds), g.blockPosition().toShortString());
        if (on()) fileOnce(g, "STEP_DONE_IGNORED", "STEP_DONE_IGNORED|" + st.skill() + "|" + st.target() + "|" + now(g) / 1200, d);
        return d;
    }
    /** DUP_CRAFT (Day to Day, review 111/126): a tool or station made with one already on him in good shape. */
    public static void dupCraft(ClaudeEntity g, net.minecraft.world.item.Item target, String had) {
        if (!on()) return; String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(target).getPath();
        fileOnce(g, "DUP_CRAFT", "DUP_CRAFT|" + name + "|" + now(g) / 1200, String.format("made a %s with one on him already (%s); step %s, at %s", name, had, g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target(), g.blockPosition().toShortString()));
    }
    public static void placeGaveUp(ClaudeEntity g, net.minecraft.world.item.Item item, BlockPos p, String why) {
        if (!on()) return; St s = st(g);
        String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath(), k = name + "|" + p.asLong();
        if (s.placeGaveUp.size() > 128) s.placeGaveUp.clear();
        Integer t0 = s.placeGaveUp.put(k, now(g));
        if (t0 != null && now(g) - t0 <= 200) fileOnce(g, "PLACE_REPEAT", "PLACE_REPEAT|" + k, String.format("placing %s at %s gave up again %d s after the last time (%s); he's at %s", name, p.toShortString(), (now(g) - t0) / 20, why, g.blockPosition().toShortString()));
    }
    /** At an action's start: its player-pace estimate (SLOW), and ore targeted with no face open to see it by (SIGHT). */
    private static void paceAndSight(ClaudeEntity g, St s, Task t) {
        s.startEst = -1; s.startWhat = "";
        if (t instanceof Task.GoTo) { s.walked = 0; s.pathLen = -1; s.lastWX = g.getX(); s.lastWZ = g.getZ(); s.lastWX0 = g.getX(); s.lastWZ0 = g.getZ(); }
        if (on() && t instanceof Task.GoTo go && s.startDist >= 20 && g.lastStep != null && java.util.Set.of("craft", "obtain", "gear_up").contains(g.lastStep.skill())) { // a walk to an old crafting table with a new one on him (4 planks) (FAR_STATION; Day to Day review 260/27, 11-05: 24 and 51 blocks)
            int planks = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.PLANKS)), logs = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.LOGS));
            if (planks >= 4 || logs >= 1) for (BlockPos q : BlockPos.betweenClosed(go.pos().offset(-2, -1, -2), go.pos().offset(2, 1, 2))) if (g.level().isLoaded(q) && g.level().getBlockState(q).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
                fileOnce(g, "FAR_STATION", "FAR_STATION|" + q.asLong(), String.format("off to the crafting table at %s, %.0f away, for step %s, with %d planks and %d logs on him (a table is 4 planks)", q.toShortString(), s.startDist, g.lastStep.skill(), planks, logs)); break; }
        }
        BlockPos st0 = t instanceof Task.FurnaceLoad x ? x.pos() : t instanceof Task.Smelt x ? x.pos() : t instanceof Task.Deposit x ? x.pos() : null;
        if (on() && st0 != null && s.startDist > 10) { // a furnace (an empty one) or a chest of his within 6 would do (FAR_STATION)
            boolean furnace = !(t instanceof Task.Deposit);
            for (BlockPos o : furnace ? g.myStations : g.storageChests) {
                if (o.equals(st0) || o.distToCenterSqr(g.position()) > 36 || !g.level().isLoaded(o)) continue;
                var be = g.level().getBlockEntity(o);
                boolean does = furnace ? be instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f && f.getItem(0).isEmpty() && f.getItem(2).isEmpty() : be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity;
                if (does) { fileOnce(g, "FAR_STATION", "FAR_STATION|" + st0.asLong(), String.format("off to the %s at %s, %.0f away, with his %s at %s %.0f off doing the same (%s)", furnace ? "furnace" : "chest", st0.toShortString(), s.startDist, furnace ? "empty furnace" : "chest", o.toShortString(), Math.sqrt(o.distToCenterSqr(g.position())), t)); break; }
            }
        }
        if (t instanceof Task.GoTo && s.startDist >= 8) { s.startEst = (int) (s.startDist / PACE); s.startWhat = "walk"; }
        if (t instanceof Task.Break b) {
            var st = g.level().getBlockState(b.pos()); int bt = breakTicks(g, b.pos(), st);
            if (bt > 0) { s.startEst = bt + (int) (Math.max(0, s.startDist - 4.5) / PACE); s.startWhat = "breaking " + nm(st); }
            if (on() && hiddenOre(g.level(), b.pos())) {
                fileOnce(g, "SIGHT", "SIGHT|" + b.pos().asLong(), "targeting " + nm(st) + " at " + b.pos().toShortString() + " with every face closed (he can't have seen it); he's at " + g.blockPosition().toShortString() + ", step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()));
            }
        }
    }
    /** At an action's end: slower than twice a player's pace (SLOW); a 16+ block walk arrived (armed for WASTED_TRIP); a chest/furnace used unseen (SIGHT). */
    private static void endChecks(ClaudeEntity g, St s, Task t) {
        if (!on() || !t.equals(s.started)) return;
        int ran = now(g) - s.startTick;
        boolean got = t instanceof Task.GoTo ? Boolean.TRUE.equals(achieved(g, t)) : t instanceof Task.Break && s.broken != s.startBroken;
        { int[] u = s.stepUse.computeIfAbsent(kindOf(t), k -> new int[2]); u[1] += budget(g, s, t, ran); } // (the step's budget: this action at a player's pace)
        if (got && s.startEst > 0 && ran > 1.5 * s.startEst && ran - s.startEst >= 200)
            fileOnce(g, "SLOW", "SLOW|" + s.startWhat, String.format("%s took %.1f s, a player %.1f s (%s, from %.1f off)", s.startWhat, ran / 20.0, s.startEst / 20.0, t, s.startDist));
        String step = g.lastStep == null ? "" : g.lastStep.skill();
        boolean leg = t instanceof Task.GoTo && got && (g.tasks.peekFirst() instanceof Task.GoTo || g.tasks.peekFirst() instanceof Task.Leap); // (one walk's legs, the next under way: judged at the walk's end; live 16:39, a flight a leg out of his mine, WASTED_TRIP at each; stage 920) (a jump next is his walk going on too: review 225, stage 992)
        double walked = s.startDist + (t instanceof Task.GoTo && got ? s.legRun : 0); s.legRun = leg ? walked : 0;
        if (t instanceof Task.GoTo && got && !leg && walked >= 16 && !g.commandActive && !g.holdingNight() && !java.util.Set.of("explore", "go_to", "follow", "come", "scout").contains(step)) {
            s.tripAt = now(g); s.tripBroken = s.broken; s.tripItems = items(g); s.tripPos = g.blockPosition().immutable(); s.tripWhat = String.format("%.0f blocks to %s (step %s)", walked, ((Task.GoTo) t).pos().toShortString(), step.isEmpty() ? "-" : step + " " + g.lastStep.target());
        }
        BlockPos c = t instanceof Task.Chest x ? x.pos() : t instanceof Task.Deposit x ? x.pos() : t instanceof Task.Smelt x ? x.pos() : t instanceof Task.FurnaceLoad x ? x.pos() : t instanceof Task.FurnaceTake x ? x.pos() : null;
        net.minecraft.world.item.Item in = t instanceof Task.FurnaceLoad x ? x.input() : t instanceof Task.Smelt x ? x.input() : null;
        if (in != null && items(g) != s.startItems) { // a load went in: more of it on him or in his chests, and no other load of it coming (SMALL_BATCH)
            int bag = g.inventory.count(x -> x.is(in)), chests = g.level() instanceof ServerLevel sl ? ChestLedger.count(g, sl, in) : 0;
            boolean more = g.tasks.stream().anyMatch(x -> x instanceof Task.FurnaceLoad f && f.input() == in || x instanceof Task.Smelt f2 && f2.input() == in);
            if (bag + chests >= 8 && !more) fileOnce(g, "SMALL_BATCH", "SMALL_BATCH|" + c.asLong(), "loaded " + Math.abs(s.startItems - items(g)) + " " + in + " into the furnace at " + c.toShortString() + " with " + bag + " more on him and " + chests + " in his chests, no other load of it queued (" + t + ")");
        }
        if (t instanceof Task.Chest ch && ch.take() && items(g) > s.startItems) { // the same chest, the same item, again within 5 min (REPEAT_FETCH)
            for (var e : gained(s, g).entrySet()) {
                String k = ch.pos().asLong() + "|" + e.getKey(); Integer t0 = s.fetched.put(k, now(g));
                if (t0 != null && now(g) - t0 <= 20 * 300) fileOnce(g, "REPEAT_FETCH", "REPEAT_FETCH|" + k, "took " + e.getKey() + " out of the chest at " + ch.pos().toShortString() + " again, " + (now(g) - t0) / 20 + " s after the last time (one trip for the lot would do)");
            }
            if (s.fetched.size() > 128) s.fetched.clear();
        }
        if (t instanceof Task.GoTo && got && s.pathLen > 0 && s.walked > 1.5 * s.pathLen && s.walked - s.pathLen > 8) // walked half as far again as the path he planned (ROUTE_DETOUR)
            fileOnce(g, "ROUTE_DETOUR", "ROUTE_DETOUR|" + ((Task.GoTo) t).pos().asLong(), String.format("walked %.0f blocks on a %.0f-block path to %s (%.0f straight)", s.walked, s.pathLen, ((Task.GoTo) t).pos().toShortString(), s.startDist));
        if (t instanceof Task.GoTo) { s.walks.addLast(new int[] {now(g), (int) s.lastWX0, (int) s.lastWZ0, g.getBlockX(), g.getBlockZ(), s.broken, items(g)}); while (s.walks.size() > 8) s.walks.removeFirst(); backtrack(g, s); }
        if (c != null && items(g) != s.startItems && Math.sqrt(c.distToCenterSqr(g.getEyePosition())) <= 6 && !seen(g, c))
            fileOnce(g, "SIGHT", "SIGHT|" + c.asLong(), "used the " + nm(g.level().getBlockState(c)) + " at " + c.toShortString() + " without seeing it (" + t + ", from " + g.blockPosition().toShortString() + ")");
    }
    public static int stuckTicks = 20 * 180; // (stage 811 shortens it)
    /** The same block 3 min while a walk waits in his queue, whatever task holds him (live 09:52-10:31: 40 min of planned cover Waits, no incident). Not holding the night, asleep, staying where told, or in their lesson. */
    private static void stuck(ClaudeEntity g, St s) {
        BlockPos want = g.currentTask instanceof Task.GoTo c ? c.pos() : null;
        if (want == null) for (Task t : g.tasks) if (t instanceof Task.GoTo q) { want = q.pos(); break; }
        long pos = g.blockPosition().asLong();
        boolean excused = g.holdingNight() || g.isSleeping() || g.staying || Consent.lesson(g) || !on() || bedHold(g); // (by his bed for the morning: live 07:26 11-09, STUCK 3)
        int have = items(g); if (have < s.stillItems) s.stillItems = have; // (a toss or a craft: only a gain counts below)
        if (want != null) { s.walkSeen = now(g); s.walkTo = want; } else if (s.walkTo != null && now(g) - s.walkSeen <= 200) want = s.walkTo; // the same walk off his queue a moment, a cycle queueing it again: still the one stuck (live 12-14 09:37-09:56 World 21: [GoTo, Pickup, Bore] round and round 19 min, the walk gone between, no minute ever counted)
        if (excused || want == null || pos != s.stillPos || !want.equals(s.stillWant) || s.broken != s.stillBroken || have > s.stillItems) { s.stillPos = pos; s.stillWant = want; s.stillSince = now(g); s.stillBroken = s.broken; s.stillItems = have; return; } // (digging from one spot is work: an obsidian pocket's 10 blocks) // (and something got from one spot is work too: a catch on his rod, live 08:53 11-11 STUCK 466 mid-fishing)
        if (now(g) - s.stillSince >= 20 * 60 && now(g) - s.stillSince < 20 * 61) Stuck.ask(g, "at " + g.blockPosition().toShortString() + " a minute with the walk to " + want.toShortString() + " queued all that time and nothing dug or got"); // (a real stuck: his head asked with the picture, long before the 3-min incident)
        if (now(g) - s.stillSince >= stuckTicks)
            fileOnce(g, "STUCK", "STUCK|" + pos + "|" + want.asLong(), String.format("at %s for %d s with the walk to %s queued all that time, doing %s (queue %d, step %s)", g.blockPosition().toShortString(), (now(g) - s.stillSince) / 20, want.toShortString(), g.currentTask, g.tasks.size(), g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()));
    }
    public static int standstillTicks = 20 * 120;
    /** The same block 2 min, nothing broken, put down or got, whatever the task, while his rules keep refusing what is asked of him: a standstill, his head's (live World 21 12:00-13:18 12-14: a ChopTree's scaffold takedown asked the same refused Break every tick for 80 min with no walk queued, and nothing asked his head; stage 2333). Not holding the night, asleep, staying where told or in their lesson. */
    private static void standstill(ClaudeEntity g, St s) {
        long pos = g.blockPosition().asLong(); int have = items(g);
        boolean excused = g.holdingNight() || g.isSleeping() || g.staying || Consent.lesson(g) || bedHold(g);
        if (excused || pos != s.ssPos || s.broken != s.ssBroken || s.placedN != s.ssPlaced || have > s.ssItems) { s.ssPos = pos; s.ssSince = now(g); s.ssBroken = s.broken; s.ssPlaced = s.placedN; s.ssItems = have; s.ssRef = Stuck.refusals(g); return; }
        if (have < s.ssItems) s.ssItems = have; // (a meal or a toss: only a gain is headway)
        int refused = Stuck.refusals(g) - s.ssRef;
        if (now(g) - s.ssSince < standstillTicks || refused < 10) return;
        Task cur = g.currentTask != null ? g.currentTask : g.tasks.peekFirst();
        Stuck.standstill(g, "at " + g.blockPosition().toShortString() + " " + (now(g) - s.ssSince) / 20 + " s with nothing broken, put down or got, while " + refused + " move(s) asked of him were refused and asked again (doing " + (cur == null ? "nothing" : cur + ", queued by " + ClaudeEntity.originOf(cur)) + ")");
        s.ssSince = now(g); s.ssRef = Stuck.refusals(g); // (asked: the next one is another 2 min of the same)
    }
    /** sleepIfNight holding him by his bed tonight, the walks waiting for the morning: a night hold like holdingNight. */
    private static boolean bedHold(ClaudeEntity g) { return g.level() instanceof net.minecraft.server.level.ServerLevel sl && com.claudemod.director.ClaudeLife.nightBedHold(g, sl) != null; }
    /** No task, nothing queued, standing still 20 s+ (not holding the night, asleep, held by them, or thinking under 45 s). */
    private static void idle(ClaudeEntity g, St s) {
        boolean still = s.idleSince >= 0 && Math.abs(g.getX() - s.idleX) + Math.abs(g.getZ() - s.idleZ) < 2;
        boolean excused = g.holdingNight() || g.isSleeping() || g.staying || g.planning && g.tickCount - g.planStartTick < 20 * 45 || bedHold(g);
        if (g.currentTask != null || !g.tasks.isEmpty() || excused || !on()) { s.idleSince = -1; return; }
        if (!still) { s.idleSince = now(g); s.idleX = g.getX(); s.idleZ = g.getZ(); return; }
        if (now(g) - s.idleSince >= 20 * 20)
            fileOnce(g, "IDLE", "IDLE|" + g.blockPosition().getX() / 8 + "," + g.blockPosition().getZ() / 8, String.format("no task for %d s at %s%s; plan %s; last line %s", (now(g) - s.idleSince) / 20, g.blockPosition().toShortString(), g.planning ? ", thinking" : "", g.skillQueue, g.lastSkillLine == null ? "-" : g.lastSkillLine));
    }
    /** 10 s after a 16+ block walk got there: nothing broken, nothing gained, nothing handed over, and no work on that spot: a wasted trip. */
    private static void wastedTrip(ClaudeEntity g, St s) {
        if (s.tripAt < 0 || now(g) - s.tripAt < 200) return;
        int at = s.tripAt; s.tripAt = -1;
        if (!on() || s.broken != s.tripBroken || items(g) != s.tripItems || s.handOff >= at || g.isSleeping()) return;
        BlockPos w = g.currentTask == null || g.currentTask instanceof Task.GoTo ? null : target(g.currentTask);
        if (w != null && w.distSqr(s.tripPos) <= 36 || g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Fish || g.currentTask instanceof Task.Smelt) return; // (at work there)
        fileOnce(g, "WASTED_TRIP", "WASTED_TRIP|" + s.tripPos.asLong(), "walked " + s.tripWhat + " and did nothing there in 10 s; now " + (g.currentTask == null ? "no task" : g.currentTask) + " at " + g.blockPosition().toShortString());
    }
    /** He threw something out as junk (ClaudeLife's toss): the same one-of item thrown again within 2 min means he took it back (THROW_LOOP); armor, iron+ tools and ingots/gems thrown at all is THREW_VALUABLE (Day to Day 11-05, live 05:16-05:17: iron boots, golden boots, an iron helmet thrown three times). */
    public static void thrown(ClaudeEntity g, net.minecraft.world.entity.item.ItemEntity e) {
        if (e == null || !on()) return;
        St s = st(g); var it = e.getItem(); String n = it.getHoverName().getString();
        if (s.tossed.size() > 256) s.tossed.clear();
        s.tossed.put(e.getUUID(), now(g));
        Integer last = s.tossedItem.put(it.getItem(), now(g));
        if (it.getMaxStackSize() == 1 && last != null && now(g) - last <= 2400) fileOnce(g, "THROW_LOOP", "THROW_LOOP|" + n, "threw out " + n + " again " + (now(g) - last) / 20 + " s after the last time: he took it back in between");
        if (valuable(it)) fileOnce(g, "THREW_VALUABLE", "THREW_VALUABLE|" + n, "threw out " + it.getCount() + " " + n + " as junk: a player stashes or keeps armor, iron+ tools, ingots, diamonds and emeralds");
    }
    /** He picked an item up: one he threw out within 2 min is a THROW_LOOP. */
    public static void pickedUp(ClaudeEntity g, UUID entity, net.minecraft.world.item.ItemStack what) {
        if (!on()) return;
        Integer t = st(g).tossed.remove(entity);
        if (t != null && now(g) - t <= 2400) fileOnce(g, "THROW_LOOP", "THROW_LOOP|" + what.getHoverName().getString(), "picked back up the " + what.getHoverName().getString() + " he threw out " + (now(g) - t) / 20 + " s ago");
    }
    public static boolean valuable(net.minecraft.world.item.ItemStack it) {
        if (it.is(net.minecraft.world.item.Items.ENDER_EYE) || it.is(net.minecraft.world.item.Items.BLAZE_ROD) || it.is(net.minecraft.world.item.Items.BLAZE_POWDER) || it.is(net.minecraft.world.item.Items.ENDER_PEARL)) return true; // the dragon run's Nether work: never thrown for room (live 21:32:31 11-14: 10 eyes dropped for a mangrove propagule; stage 1756)
        if (it.getItem() instanceof net.minecraft.world.item.ArmorItem || it.is(net.neoforged.neoforge.common.Tags.Items.INGOTS) || it.is(net.minecraft.world.item.Items.DIAMOND) || it.is(net.minecraft.world.item.Items.EMERALD)) return true; // (of the gems, diamonds and emeralds (his trading) only: quartz, lapis and amethyst are a dragon run's junk; 6 quartz tossed in the Nether filed THREW_VALUABLE, D2D 02:12 11-11)
        return it.getItem() instanceof net.minecraft.world.item.TieredItem t && t.getTier() != net.minecraft.world.item.Tiers.WOOD && t.getTier() != net.minecraft.world.item.Tiers.STONE; // (spent wood/stone tools are a player's junk too)
    }
    /** Leaps: a planned drop landed for the damage it planned (no more): that much falling health is his plan, not a threat. */
    public static void plannedHurt(ClaudeEntity g, float hp) { St s = st(g); s.plannedHp = hp; s.plannedAt = now(g); }
    /** He put a block down (the place event). */
    public static void placedOwn(ClaudeEntity g, BlockPos p) { St s = st(g); s.placedN++; if (s.placedAt.size() > 256) s.placedAt.clear(); s.placedAt.put(p.immutable(), new int[] {now(g), s.broken, items(g), s.made}); }
    /** He broke a block (the break event, before the drop): his own placement undone with nothing done (PLACE_BREAK); a tool block by hand or with the wrong tool (BARE_HANDS). */
    public static void brokeOwn(ClaudeEntity g, BlockPos p, net.minecraft.world.level.block.state.BlockState st) {
        if (g.isInWater() && (airRoute(g) || g.getAirSupply() < 120) && g.level() instanceof ServerLevel fl) { var ff = com.claudemod.entity.nav.ActionPath.faceFill(fl, p); if (ff != null) { St f0 = st(g); if (f0.faceDug.putIfAbsent(p.immutable(), ff) == null) { f0.faceDugAt.put(p.immutable(), now(g)); ClaudeMod.LOGGER.info("[Claude watchdog] the land's face at {} opened while drowning: booked to go back ({}) once he's breathing and safe (Watchdog.brokeOwn)", p.toShortString(), ff.getBlock().getName().getString()); } } } // (a hole he leaves is litter: the escape's put-back went with its dropped steps, the reflex's own dig for air had none; stage 2762 in a batch)
        if (!on()) return;
        St s = st(g);
        int[] pl = s.placedAt.remove(p);
        boolean undone = pl != null && now(g) - pl[0] <= 20 * 60 && s.broken == pl[1] && items(g) <= pl[2] && s.made == pl[3];
        if (undone) Stuck.placeBreak(g, p, ClaudeEntity.originOf(g.currentTask)); // (his own block undone: a conflict loop when the cell is fought over)
        if (undone)
            fileOnce(g, "PLACE_BREAK", "PLACE_BREAK|" + p.asLong(), "put " + nm(st) + " down at " + p.toShortString() + " and broke it " + (now(g) - pl[0]) / 20 + " s later with nothing broken, made or gained between; doing " + (g.currentTask == null ? "-" : g.currentTask + " (queued by " + ClaudeEntity.originOf(g.currentTask) + ")") + ", step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()));
        boolean axe = st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE), pick = st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE);
        if (!axe && !pick) return;
        var held = g.getMainHandItem(); float hs = held.getDestroySpeed(st), best = hs; String bestName = "";
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); float v = it.getDestroySpeed(st); if (v > best) { best = v; bestName = it.getHoverName().getString(); } }
        boolean wrongTool = hs <= 1 || st.requiresCorrectToolForDrops() && !held.isCorrectToolForDrops(st); // (a tool for it that drops it is right: stone picks for all a stone pick mines, the user's rule; a stone pick on his furnace with a diamond one on him filed it, review-58 07:06)
        if (wrongTool && best >= 2 * hs && best > 1) { fileOnce(g, "BARE_HANDS", "BARE_HANDS|wrong|" + nm(st), "broke " + nm(st) + " at " + p.toShortString() + " with " + (held.isEmpty() ? "his hand" : held.getHoverName().getString()) + " while carrying " + bestName); s.handRun = 0; return; }
        if (hs > 1) { s.handRun = 0; return; }
        int planks = 0, logs = 0;
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.is(net.minecraft.tags.ItemTags.PLANKS)) planks += it.getCount(); if (it.is(net.minecraft.tags.ItemTags.LOGS)) logs += it.getCount(); }
        if (++s.handRun >= 4 && planks + 4 * logs >= 9) // (the makings of a wooden tool and a table: 3 head, 2 sticks, 4 table)
            fileOnce(g, "BARE_HANDS", "BARE_HANDS|hand|" + (axe ? "axe" : "pick"), s.handRun + " " + (axe ? "axe" : "pickaxe") + " blocks by hand in a row (now " + nm(st) + " at " + p.toShortString() + ") with the makings of a tool on him (logs " + logs + ", planks " + planks + ")");
    }

    private static String kindOf(Task t) { return t instanceof Task.GoTo ? "walking" : t instanceof Task.Break || t instanceof Task.ChopTree || t instanceof Task.FinishTree ? "digging" : t instanceof Task.Place ? "placing" : t instanceof Task.FurnaceTake || t instanceof Task.Smelt || t instanceof Task.Wait ? "waiting" : t instanceof Task.Attack || t instanceof Task.Flee ? "fighting" : t instanceof Task.Chest || t instanceof Task.Deposit || t instanceof Task.FurnaceLoad ? "chests and furnaces" : "other"; }
    /** An action's ticks at a player's pace: walks and digs by their estimate (and only when they got done), a placement or a chest 0.5-1 s plus the walk into reach; the rest (waits, fights, chores) as they ran: other detectors judge those. */
    private static int budget(ClaudeEntity g, St s, Task t, int ran) {
        int walk = (int) (Math.max(0, s.startDist - 4.5) / PACE);
        if (t instanceof Task.GoTo) return s.startEst > 0 ? Math.min(ran, s.startEst) : Math.min(ran, (int) (Math.max(0, s.startDist) / PACE) + 10);
        if (t instanceof Task.Break) return s.startEst > 0 ? Math.min(ran, s.startEst) : Math.min(ran, 10);
        if (t instanceof Task.Place) return Math.min(ran, 10 + walk);
        if (t instanceof Task.Chest || t instanceof Task.Deposit || t instanceof Task.FurnaceLoad) return Math.min(ran, 20 + walk);
        return ran;
    }
    private static Map<String, Integer> gained(St s, ClaudeEntity g) { // what came into his bag since the action began: the bag now against the start snapshot is rough, by item name (start count kept only as a total)
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (!it.isEmpty()) m.merge(it.getHoverName().getString(), it.getCount(), Integer::sum); }
        if (s.bagAtStart != null) for (var e : s.bagAtStart.entrySet()) m.merge(e.getKey(), -e.getValue(), Integer::sum);
        m.values().removeIf(v -> v <= 0); return m;
    }
    /**
     * PACE (the user 11-05: "everything in the same vein constitutes as slow"): each plan step's time against a player's: the sum of
     * its actions at a player's pace plus a second. Night holds, sleep and their stays don't count. Over 1.5x and 10 s+ over: SLOW, with
     * where the time went (walking, digging, waiting, no task: idle or re-planning).
     */
    private static void pace(ClaudeEntity g, St s) {
        Object ref = g.lastStep;
        if (ref != s.stepRef) {
            if (s.stepRef != null && on()) {
                int took = now(g) - s.stepStart - s.stepExcused, budget = 20 + s.stepUse.values().stream().mapToInt(u -> u[1]).sum();
                if (took > 1.5 * budget && took - budget >= 200) {
                    StringBuilder b = new StringBuilder();
                    for (var e : s.stepUse.entrySet()) b.append(String.format("%s %.1f s (a player %.1f s), ", e.getKey(), e.getValue()[0] / 20.0, e.getValue()[1] / 20.0));
                    fileOnce(g, "SLOW", "SLOW|step|" + s.stepName.split(" ")[0], String.format("the step %s took %.1f s, a player %.1f s: %sno task %.1f s (idle or re-planning)", s.stepName, took / 20.0, budget / 20.0, b, s.stepNoTask / 20.0));
                }
            }
            s.stepRef = ref; s.stepStart = now(g); s.stepExcused = 0; s.stepNoTask = 0; s.stepUse.clear();
            s.stepName = g.lastStep == null ? "" : g.lastStep.skill() + " " + g.lastStep.target() + " x" + g.lastStep.count();
            if (g.lastStep != null && on()) { // the same job again within 5 min, a new step for it (SPLIT_JOB): one run of the total would do
                String k = g.lastStep.skill() + " " + g.lastStep.target(); int[] j = s.jobs.get(k);
                if (j != null && now(g) - j[0] <= 20 * 300 && j[1] != System.identityHashCode(ref) && java.util.Set.of("smelt", "craft", "collect", "strip_mine", "fetch", "obtain").contains(g.lastStep.skill()))
                    fileOnce(g, "SPLIT_JOB", "SPLIT_JOB|" + k, "a new " + k + " x" + g.lastStep.count() + " step " + (now(g) - j[0]) / 20 + " s after the last one (one run of the total would do); plan " + g.skillQueue);
                s.jobs.put(k, new int[] {now(g), System.identityHashCode(ref)}); if (s.jobs.size() > 64) s.jobs.clear();
            }
        }
        if (s.stepRef == null) return;
        if (g.holdingNight() || g.isSleeping() || g.staying) { s.stepExcused++; return; }
        if (g.currentTask == null) s.stepNoTask++;
        else s.stepUse.computeIfAbsent(kindOf(g.currentTask), k -> new int[2])[0]++;
    }
    /** The walk under way: distance walked, and the length of the first path planned for it. */
    private static void walkLedger(ClaudeEntity g, St s) {
        if (!(g.currentTask instanceof Task.GoTo)) return;
        if (!Double.isNaN(s.lastWX)) s.walked += Math.sqrt(Math.pow(g.getX() - s.lastWX, 2) + Math.pow(g.getZ() - s.lastWZ, 2));
        s.lastWX = g.getX(); s.lastWZ = g.getZ();
        var p = g.getNavigation().getPath();
        if (s.pathLen < 0 && p != null && p.getNodeCount() > 1) { double l = 0; for (int i = 1; i < p.getNodeCount(); i++) l += Math.sqrt(p.getNodePos(i).distSqr(p.getNodePos(i - 1))); s.pathLen = l; }
    }
    /** Out and back: a walk ending within 3 of where a walk 8+ away began, inside 60 s, nothing done between (WASTED_WALK). */
    private static void backtrack(ClaudeEntity g, St s) {
        if (!on() || s.walks.size() < 2) return;
        int[] last = s.walks.peekLast(); java.util.List<int[]> ws = new java.util.ArrayList<>(s.walks);
        for (int i = 0; i < ws.size() - 1; i++) {
            int[] w = ws.get(i); if (last[0] - w[0] > 20 * 60) continue;
            double out = 0; for (int j = i; j < ws.size(); j++) out = Math.max(out, Math.hypot(ws.get(j)[3] - w[1], ws.get(j)[4] - w[2])); // (the furthest he got: a long walk comes in legs)
            double back = Math.hypot(last[3] - w[1], last[4] - w[2]);
            if (out >= 8 && back <= 3 && last[5] == w[5] && last[6] == w[6]) { fileOnce(g, "WASTED_WALK", "WASTED_WALK|" + w[1] + "," + w[2], String.format("walked %.0f out from %d, %d and back again within %d s with nothing done (%s)", out, w[1], w[2], (last[0] - w[0]) / 20, g.lastStep == null ? "no step" : g.lastStep.skill() + " " + g.lastStep.target())); return; }
        }
    }
    /** At a furnace 20 s+ waiting with nothing else done (FURNACE_WAIT): a player loads it and goes on working. */
    private static void furnaceWait(ClaudeEntity g, St s) {
        BlockPos f = g.currentTask instanceof Task.FurnaceTake x ? x.pos() : g.currentTask instanceof Task.Smelt x ? x.pos() : null;
        if (f == null || !on()) { s.waitSince = -1; return; }
        if (s.waitSince < 0 || !f.equals(s.waitAt) || s.broken != s.waitBroken) { s.waitSince = now(g); s.waitAt = f.immutable(); s.waitBroken = s.broken; return; }
        if (now(g) - s.waitSince >= 20 * 20) fileOnce(g, "FURNACE_WAIT", "FURNACE_WAIT|" + f.asLong(), "waiting at the furnace at " + f.toShortString() + " " + (now(g) - s.waitSince) / 20 + " s with nothing else done (" + g.currentTask + ", step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()) + ")");
    }
    /** One of his furnaces cooking while 2+ of his others within 6 stand empty and the input it's cooking is still on him (IDLE_FURNACES). */
    private static void idleFurnaces(ClaudeEntity g) {
        if (!on()) return;
        for (BlockPos f : g.myStations) {
            if (!g.level().isLoaded(f) || !(g.level().getBlockEntity(f) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity fe) || fe.getItem(0).isEmpty()) continue;
            var in = fe.getItem(0).getItem(); int left = g.inventory.count(x -> x.is(in)); if (left == 0) continue;
            int empty = 0; for (BlockPos o : g.myStations) if (!o.equals(f) && o.distSqr(f) <= 36 && g.level().isLoaded(o) && g.level().getBlockEntity(o) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity oe && oe.getItem(0).isEmpty() && oe.getItem(2).isEmpty()) empty++;
            if (empty >= 2) fileOnce(g, "IDLE_FURNACES", "IDLE_FURNACES|" + f.asLong(), "the furnace at " + f.toShortString() + " cooks " + fe.getItem(0).getCount() + " " + in + " while " + empty + " of his furnaces beside it stand empty and " + left + " more is on him");
        }
    }

    // furnace output done and sitting (input empty) over 30 s in one of his furnaces while he isn't on his way to it (World 17 23:35: charcoal left in it)
    private static final java.util.Map<BlockPos, Integer> doneSince = new java.util.HashMap<>();
    private static void furnaceLeft(ClaudeEntity g) {
        if (com.claudemod.entity.ClaudeSpawner.testing && !linesInTests) return;
        Task cur = g.currentTask;
        for (BlockPos f : g.myStations) {
            if (!g.level().isLoaded(f) || !(g.level().getBlockEntity(f) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity fe) || fe.getItem(2).isEmpty() || !fe.getItem(0).isEmpty()) { doneSince.remove(f); continue; }
            int since = doneSince.computeIfAbsent(f.immutable(), k -> now(g));
            boolean heading = cur != null && f.equals(target(cur)) || g.tasks.stream().anyMatch(t -> t instanceof Task.FurnaceTake ft && ft.pos().equals(f) && cur instanceof Task.GoTo);
            if (heading) { doneSince.put(f.immutable(), now(g)); continue; }
            if (now(g) - since > 20 * 30) fileOnce(g, "FURNACE_LEFT", "FURNACE_LEFT|" + f.asLong(), fe.getItem(2).getCount() + " " + fe.getItem(2).getHoverName().getString() + " done in his furnace at " + f.toShortString() + " for " + (now(g) - since) / 20 + " s; he's " + Math.round(Math.sqrt(f.distToCenterSqr(g.position()))) + " off, doing " + (cur == null ? "nothing" : cur));
        }
    }

    public static void tick(ClaudeEntity g) {
        if (!g.isAlive()) return;
        LogReviewer.tick(g);
        lineIncidents(g);
        if (now(g) % 20 == 0) { furnaceLeft(g); idle(g, st(g)); stuck(g, st(g)); standstill(g, st(g)); wastedTrip(g, st(g)); furnaceWait(g, st(g)); idleFurnaces(g); }
        pace(g, st(g)); walkLedger(g, st(g));
        if (now(g) % 20 == 7 && !st(g).faceDug.isEmpty()) faceBack(g, st(g));
        dragAndWater(g, st(g));
        St s = st(g);
        // 1. a move no planned move made: more than 3 blocks in one tick (a knock, a fall through, an unlogged teleport)
        if (!Double.isNaN(s.px) && now(g) == s.pTick + 1 && g.level().dimension() == s.pDim) { // (a portal trip is a planned move)
            double d = Math.sqrt(Math.pow(g.getX() - s.px, 2) + Math.pow(g.getY() - s.py, 2) + Math.pow(g.getZ() - s.pz, 2));
            if (d > 3 && com.claudemod.entity.nav.Leaps.control(g) == null && now(g) - s.lastMove > 20 * 5) { s.lastMove = now(g); incident(g, "UNPLANNED MOVE", String.format("%.1f blocks in one tick, from %.1f %.1f %.1f to %.1f %.1f %.1f, doing %s", d, s.px, s.py, s.pz, g.getX(), g.getY(), g.getZ(), g.currentTask == null ? "-" : g.currentTask.getClass().getSimpleName())); }
        }
        s.px = g.getX(); s.py = g.getY(); s.pz = g.getZ(); s.pTick = now(g); s.pDim = g.level().dimension();
        record(s, now(g), bodyLine(g));
        if (g.currentTask instanceof Task.Toss || g.currentTask instanceof Task.Chest || g.currentTask instanceof Task.Deposit) s.handOff = now(g);
        if (now(g) % 20 != 0) return;
        s.samples.addLast(new double[] {now(g), g.getX(), g.getY(), g.getZ(), g.getHealth(), g.getFoodData().getFoodLevel(), g.getRemainingFireTicks(), g.getAirSupply(), g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? 1 : 0, g.level().getBlockState(net.minecraft.core.BlockPos.containing(g.getEyePosition()).above()).blocksMotion() ? 1 : 0}); // + air, eyes under water, a solid block over his head (two drownings 17:09/18:11 had none of it)
        while (s.samples.size() > 60) s.samples.pollFirst();
        // 2. health falling 5+ in 10 s with no answer to it (not running, not eating)
        double[] ten = null; for (double[] x : s.samples) if (now(g) - x[0] <= 20 * 10) { ten = x; break; }
        double planned = now(g) - s.plannedAt <= 20 * 10 ? s.plannedHp : 0; // (a drop he planned and took as planned: 08:10:22 a 9-block leap for its 6 HP read as HEALTH FALLING)
        if (ten != null && ten[4] - g.getHealth() - planned >= 5 && !(g.currentTask instanceof Task.Flee) && !(g.currentTask instanceof Task.Eat) && now(g) - s.lastFall > 20 * 30) { s.lastFall = now(g); incident(g, "HEALTH FALLING", String.format("%.0f -> %.0f in %d s, no flee or eat (doing %s, on fire %s, in lava %s)%s", ten[4], g.getHealth(), (now(g) - (int) ten[0]) / 20, g.currentTask == null ? "-" : g.currentTask.getClass().getSimpleName(), g.isOnFire(), g.isInLava(), drowningOut(g)) + (g.work == null ? "" : g.work.healthFalling())); } // (its answer, not only its line: rr-audit 18:13:13 12-20 it was filed and he walked on through what hurt him)
        // 3. a fight with no effect: 15 s in an attack, its target no worse off
        if (g.currentTask instanceof Task.Attack a && g.level() instanceof ServerLevel sl && sl.getEntity(a.target()) instanceof net.minecraft.world.entity.LivingEntity foe) {
            if (!a.target().equals(s.atkTarget)) { s.atkTarget = a.target(); s.atkSince = now(g); s.atkHp = foe.getHealth(); }
            else if (foe.getHealth() < s.atkHp) { s.atkHp = foe.getHealth(); s.atkSince = now(g); }
            else if (g.work.coverHolding(a.target())) s.atkSince = now(g); // a fight held in cover on purpose: its own clocks end it (D2D review 48; stage 1554)
            else if (now(g) - s.atkSince > 20 * 15 && now(g) - s.lastNoEffect > 20 * 30) { s.lastNoEffect = now(g); incident(g, "FIGHT NO EFFECT", "15 s attacking a " + foe.getType().getDescription().getString() + " " + String.format("%.1f", foe.distanceTo(g)) + " off, not a hit landed (it's at " + (int) foe.getHealth() + "): breaking it off"); if (g.tasks.isEmpty()) com.claudemod.mind.Job.cut(g, "15 s at the " + foe.getType().getDescription().getString() + " " + (int) foe.distanceTo(g) + " off and not a hit landed: he broke it off"); g.dropCurrent = true; s.atkTarget = null; }
        } else s.atkTarget = null;
        // 4. important gear gone with no death (smelted, dropped, broken)
        var now = gearOf(g);
        if (s.gear != null && now(g) - s.handOff > 40) { java.util.List<String> lost = new java.util.ArrayList<>(); for (var e : s.gear.entrySet()) { int left = now.getOrDefault(e.getKey(), 0); if (left >= e.getValue()) continue; final String key = e.getKey(); if (s.tossedItem.entrySet().stream().anyMatch(x -> now(g) - x.getValue() <= 40 && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(x.getKey()).getPath().equals(key))) continue; // thrown, not lost or worn out: the toss said so (live 21:29:10 11-15: a spare iron sword under a tenth, thrown into lava, logged "gone at the end of its wear"; stage 1145)
                if (s.worn != null && s.worn.contains(e.getKey())) { String lb = OwnEvents.lastBroke; int at = lb.indexOf('@'); boolean said = at > 0 && lb.substring(0, at).equals(e.getKey()) && g.tickCount - Integer.parseInt(lb.substring(at + 1)) <= 40;
                    if (!said) com.claudemod.ClaudeMod.LOGGER.info("[Claude gear] his {} gone at the end of its wear (under a tenth left a second before): worn out, read by his gear count, doing {} (Watchdog)", e.getKey(), g.currentTask == null ? "-" : g.currentTask.getClass().getSimpleName());
                    continue; } /* (worn out, not lost: important() once left worn gear out of the count instead, so wearing past a tenth read as GEAR GONE: D2D 22:04:58 sword, 22:15:39 shield; stage 1697) */
                lost.add((e.getValue() - left) + " " + e.getKey()); } if (!lost.isEmpty()) incident(g, "GEAR GONE", String.join(", ", lost) + " (doing " + (g.currentTask == null ? "-" : g.currentTask.getClass().getSimpleName()) + ", step " + (g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()) + ")"); }
        s.gear = now; s.worn = wornOf(g);
    }
    private static java.util.Set<String> wornOf(ClaudeEntity g) {
        java.util.Set<String> m = new java.util.HashSet<>(); java.util.List<net.minecraft.world.item.ItemStack> all = new java.util.ArrayList<>(); for (int i = 0; i < g.inventory.items.getContainerSize(); i++) all.add(g.inventory.items.getItem(i)); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) all.add(g.getItemBySlot(sl));
        for (var st : all) if (important(st) && st.getMaxDamage() - st.getDamageValue() < st.getMaxDamage() / 10) m.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath());
        return m;
    }

    /**
     * Drowning with his health already falling: the swim-up reflex (WorkGoal, air under 120) has failed, so the way to air is
     * planned like a stuck escape, digging allowed (two drownings in his own mine, 17:09 and 18:11 on 2026-11-02, with the reflex
     * there both times). Returns what it did, for the incident line.
     */
    public static boolean airRoute(ClaudeEntity g) {
        St s = ST.get(g.getUUID()); if (s == null || now(g) - s.airRouteTick >= 20 * 10) return false;
        if (s.airRouteTo == null) return true;
        double d = g.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(s.airRouteAim != null ? s.airRouteAim : s.airRouteTo)); // (measured to his first breath along the way, not its end: a way east through a flooded tunnel to a shaft, then back west over the top, read "further from it than it started" in 0.2 s and was given up mid-swim; stage 2762)
        if (d < s.airRouteBest - 0.3) { s.airRouteBest = d; if (!s.airRouteShort) s.airRouteBestTick = now(g); } // (one that can't finish: a creep 0.4 nearer kept the reflex off 13 ticks more, 44 against main's 31, stage 1261)
        { float dig = g.digProgressNow(), rate = dig - s.airRouteDig; if (!s.airRouteShort && rate > 0.001f && (1 - dig) / rate <= Math.max(Weights.w("drown.air_route_stall_ticks", 30), g.getAirSupply())) s.airRouteBestTick = now(g); s.airRouteDig = dig; } /* (one that can't finish keeps its 31 ticks however its digs go, as its creeps do: three digs reset the clock and it held the reflex off 60 ticks, stage 1011 after 2767) */ // a block of the way coming out before his air does is progress: under water a dig runs 5x slow and outlasted the 30 ticks, the way dropped mid-dig (stage 1655); one that outlasts his air is not (stage 1011: 140 ticks floating at air 0, the swim 3 cells)
        if (!s.airRouteShort && s.airRouteSteps != null) { double rem = remainingS(g, s.airRouteSteps, s.airRouteWet) * s.airRoutePriced / Math.max(0.1, s.airRouteRem0), left = Math.min(Math.max(0, g.getAirSupply()) / 20.0 + Math.max(0, g.getHealth() - 4) / 2.0, s.airRouteHave - (now(g) - s.airRouteTick) / 20.0); /* (left: his air and health as the way was priced, less the time it has run; a stall spends it a second a second) */ // (by pace, not by any movement: a way that could finish, the steps left priced against his air and health now; 4.7 s against 5.0 had no room for a stall, a creep reset its clock and it held the reflex off 58 ticks at air 0, stage 1011 after 2767)
            if (rem > left + 0.25) { s.airRouteTick = -100000; s.airFailed.put(s.airRouteTo, now(g)); dropWay(g, s); ClaudeMod.LOGGER.info("[Claude watchdog] the dug way to air at {} has fallen behind: ~{} s of it left against ~{} s of air and health: the swim-up reflex takes back over (Watchdog.airRoute)", s.airRouteTo.toShortString(), String.format("%.1f", rem), String.format("%.1f", left)); return false; } }
        boolean further = d > s.airRouteD + 1.5, stalled = now(g) - s.airRouteBestTick > Weights.w("drown.air_route_stall_ticks", 30);
        if (!further && !stalled) return true;
        s.airRouteTick = -100000; s.airFailed.put(s.airRouteTo, now(g)); dropWay(g, s); // (the next dug way goes somewhere else: the same cell, planned again from the same spot, was the same stalled way, 9 times till he drowned, stage 1806)
        ClaudeMod.LOGGER.info("[Claude watchdog] the dug way to air at {} {}: the swim-up reflex takes back over (Watchdog.airRoute)", s.airRouteTo.toShortString(), further ? "has him further from it than it started" : "got him no nearer in " + (now(g) - s.airRouteBestTick) + " ticks");
        return false; // (only while it gets him nearer: live 17:04:19 11-07 its dig went round to a view cell, he stood 3 s, a 31-block shore swim took over, 14 -> 0, the air 3 cells off; stage 1011)
    }
    public static String drowningOutForTest(ClaudeEntity g) { return drowningOut(g); } // (tests: the HEALTH FALLING drowning branch at the moment it fires)
    static String drowningOut(ClaudeEntity g) {
        if (!g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) || g.getAirSupply() > 0 || !(g.level() instanceof ServerLevel lv)) return "";
        if (airRoute(g)) { St s1 = st(g); return "; drowning: the dug way to air at " + (s1.airRouteTo == null ? "-" : s1.airRouteTo.toShortString()) + " already under way"; } // (one at a time: HEALTH FALLING firing mid-way re-queued it and restarted its stall clock, the swim-up reflex held off twice as long: stage 1261)
        { var back = g.work.breathWayBack(); double swimS = back == null ? 0 : back.size() * Weights.w("drown.swim_cell_s", 0.3); if (back != null && !back.isEmpty() && swimS <= g.getAirSupply() / 20.0 + Math.max(0, g.getHealth() - 4) / 2.0 /* (his air and health, as the dug ways are priced; shortcut: a swim back past them falls to the dug ways unpriced against it, compare when one shows) */) { BlockPos to = back.get(back.size() - 1); ClaudeMod.LOGGER.info("[Claude watchdog] drowning at {}: the swim back to the air over {} his breath found ({} cells, ~{} s): his way, no dug way over it (Watchdog.drowningOut)", g.blockPosition().toShortString(), to.toShortString(), back.size(), String.format("%.1f", swimS)); return "; drowning: the swim back to the air over " + to.toShortString() + " (" + back.size() + " cells, ~" + String.format("%.1f", swimS) + " s), the breath's own"; } } // (it priced only dug ways, 18.7-21.9 s on ~4.7 s of air, queued one and the breath stood aside, six 4000-node plans in one 1082 ms tick; the swim back to his tunnel's air was 10 cells: rehearsal s1-f81f 19:22:52, stage 2754)
        BlockPos best = airNear(g, lv); if (best == null) return "; drowning, no air within 6";
        boolean planned = dugWayToAir(g, lv, best, "with the swim-up failing");
        return planned ? "; drowning: a dug way to air at " + best.toShortString() + " queued" : "; drowning: no way to air at " + best.toShortString();
    }
    /** The nearest cell he can breathe in within 6 of his eye: air or water to stand in, with air over it (his head out of the water: a tunnel's flooded floor with air over it counts, as for the reflex; live 18:20 11-28 death 703, stage 1806). */
    public static BlockPos airNear(ClaudeEntity g, ServerLevel lv) { return airNear(g, lv, java.util.Set.of()); }
    static BlockPos airNear(ClaudeEntity g, ServerLevel lv, java.util.Set<BlockPos> skip) {
        BlockPos me = BlockPos.containing(g.getEyePosition()), best = null; var failed = st(g).airFailed; failed.values().removeIf(t0 -> now(g) - t0 > 20 * 30 || t0 > now(g));
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-6, -3, -6), me.offset(6, 6, 6))) // the nearest cell he can breathe in: air, with air over it (one a dug way just failed to get him to is tried as such: another first)
            if (!failed.containsKey(q) && !skip.contains(q) && (lv.getBlockState(q).isAir() || lv.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER) && lv.getBlockState(q).getCollisionShape(lv, q).isEmpty()) && com.claudemod.entity.goals.WorkGoal.breathAt(lv, q.above()) && (best == null || q.distSqr(me) < best.distSqr(me))) best = q.immutable();
        return best;
    }
    /** A dug way to the air at best, queued (escapeStuck: his own way with digs), the swim-up reflex standing aside while it runs. Also from the reflex itself the moment no air is in swimming reach (D2D death 10:39:46 11-12: "back toward the air ... instead of digging up into it" every tick for 15 s at air he couldn't reach, this dug way only at air 0; stage 1655). */
    public static boolean dugWayToAir(ClaudeEntity g, ServerLevel lv, BlockPos best, String why) {
        com.claudemod.entity.nav.ActionPath.forAir = true; PLANS.clear(); try { return dugWayToAir0(g, lv, best, why); } finally { com.claudemod.entity.nav.ActionPath.forAir = false; com.claudemod.entity.nav.ActionPath.swimDear = 0; } // (time to air only: the land's face fill is tidying for once he's breathing; stage 1011)
    }
    private static final java.util.Map<BlockPos, com.claudemod.entity.nav.ActionPath.Plan> PLANS = new java.util.HashMap<>(); // (the way airWayS priced to each air cell: the one picked is the one walked, never planned again on other costs; stage 2762)
    private static boolean dugWayToAir0(ClaudeEntity g, ServerLevel lv, BlockPos best, String why) {
        BlockPos me = BlockPos.containing(g.getEyePosition());
        { // priced: the nearest air cells (one a dug way just failed to get him to is out), each way's digs at his pace where he is (5x slow with his eyes under water, 5x more with no floor to dig from), the quickest taken (the nearest alone was 4 digs at 25x slow against 5.5 s of air, the same way 9 times till he drowned, with a 2-dig way to the other tunnel; stage 1806)
            double have = g.getAirSupply() / 20.0 + Math.max(0, g.getHealth() - 4) / 2.0, pickS = Double.MAX_VALUE; BlockPos pick = null, c = best; java.util.Set<BlockPos> seen = new java.util.HashSet<>(); StringBuilder said = new StringBuilder();
            for (int k = 0; k < 6 && c != null; k++) { double need = airWayS(g, lv, c); said.append(k == 0 ? "" : ", ").append(c.toShortString()).append(Double.isNaN(need) ? " a swim (the reflex's)" : " ~" + (need > 1e6 ? "no way" : String.format("%.1f s", need))); if (Double.isNaN(need)) { seen.add(c.immutable()); c = airNear(g, lv, seen); continue; } if (need > 1e6) st(g).airFailed.put(c.immutable(), now(g)); /* (no way to it at all: tried, not searched again each tick for 30 s: 500 ms a search, stage 2480) */ if (need < pickS) { pickS = need; pick = c; } if (need <= have / 2) break; seen.add(c.immutable()); c = airNear(g, lv, seen); }
            ClaudeMod.LOGGER.info("[Claude watchdog] drowning at {}: dug ways to air priced {} against ~{} s of air and health: {} (Watchdog.dugWayToAir)", me.toShortString(), said, String.format("%.1f", have), pick == null || pickS > 1e6 ? "none" : pick.toShortString() + (pickS > have ? ", the quickest, though it can't finish in time" : ""));
            if (pick == null || pickS > 1e6) return false;
            { BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); com.claudemod.entity.nav.ActionPath.digDear = DIG_DEAR; // (a second look at the pick: the way with fewest digs, often a swim most of the way, priced in seconds against the planner's first; the planner's own costs took a 5-dig stair, 10.5 s, over a 1-dig swim of 7.2 s, out at 9.7 s and 4 HP down, stage 2762)
              try { var dp = com.claudemod.entity.nav.ActionPath.plan(g, lv, feet, pick, 1.0, true, 4000, com.claudemod.entity.nav.ActionPath.Mode.MAY_DIG, g.attempts.of(Attempts.Kind.WALK), g.tickCount); double ds = dp == null || dp.digs() + dp.puts() == 0 ? Double.MAX_VALUE : pricedS(g, lv, feet, dp); /* (no digs but blocks put, a tower up a shaft, is no swim of the reflex's: a way of his own, priced; stage 2762 after the water tower move) */
                if (ds < pickS - 0.25) { ClaudeMod.LOGGER.info("[Claude watchdog] drowning at {}: the way to {} with fewest digs ({} dug, {} moves) ~{} s against ~{} s: that one (Watchdog.dugWayToAir)", me.toShortString(), pick.toShortString(), dp.digs(), dp.acts().size() - dp.digs(), String.format("%.1f", ds), String.format("%.1f", pickS)); PLANS.put(pick.immutable(), dp); pickS = ds; }
              } finally { com.claudemod.entity.nav.ActionPath.digDear = 1; } }
            best = pick; st(g).airRouteShort = pickS > have; st(g).airRoutePriced = pickS;
        }
        java.util.Set<Task> before = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()); before.addAll(g.tasks); if (g.currentTask != null) before.add(g.currentTask);
        boolean planned = com.claudemod.director.ClaudeLife.escapeStuck(g, lv, new Task.GoTo(best, 0.5), PLANS.get(best));
        java.util.List<Task> steps = new java.util.ArrayList<>(); for (Task q : g.tasks) if (!before.contains(q)) steps.add(q);
        if (planned) { St s0 = st(g); s0.airRouteTick = now(g); s0.airRouteTo = best; s0.airRouteAim = firstBreath(lv, PLANS.get(best), best); s0.airRouteSteps = steps; s0.airRouteBefore = before; s0.airRouteDropped.clear(); s0.airRouteHave = g.getAirSupply() / 20.0 + Math.max(0, g.getHealth() - 4) / 2.0; { BlockPos ft = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); s0.airRouteWet = (g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? 5 : 1) * (g.onGround() || !lv.getBlockState(ft.below()).getCollisionShape(lv, ft.below()).isEmpty() ? 1 : 5); } s0.airRouteRem0 = remainingS(g, steps, s0.airRouteWet); /* (the steps' own price at the start: what is left of them is scaled to the plan's seconds, the units the way was priced and chosen in) */ s0.airRouteD = s0.airRouteBest = g.getEyePosition().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(s0.airRouteAim)); s0.airRouteBestTick = now(g); }
        ClaudeMod.LOGGER.info("[Claude watchdog] drowning at {} {}: {} air at {} (Watchdog.drowningOut)", me.toShortString(), why, planned ? "a dug way to the" : "no way found to the", best.toShortString());
        return planned;
    }

    /** Seconds for his own way to that air cell as escapeStuck would plan it: each dig at his pace where he is now (his best tool; x5 with his eyes under water, x5 more with no floor under him to dig from, as vanilla's dig speed), 0.5 s a move. */
    /** The first cell of that way where his head is out in the air (or its end): what the way is measured against, as he swims it. */
    private static BlockPos firstBreath(ServerLevel lv, com.claudemod.entity.nav.ActionPath.Plan plan, BlockPos end) { if (plan != null) for (var a : plan.acts()) if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Walk wk) { BlockPos hd = wk.feet().above(); if (com.claudemod.entity.goals.WorkGoal.breathAt(lv, hd)) return wk.feet().immutable(); } return end; }
    /** The priced seconds of a dug way's steps still to do: a leg 0.5 s a block from where he is (or the last leg), a dig at his pace where he is now (its crack so far off it), a block put 0.25 s. */
    private static double remainingS(ClaudeEntity g, java.util.List<Task> steps, double wet) { // (wet: the pace its digs were priced at, as he stood when it was planned; afloat mid-way the price would jump x5 and end a way on its schedule)
        double t = 0; net.minecraft.world.phys.Vec3 at = g.position(); var lv = g.level();
        for (Task q : steps) { if (g.currentTask != q && g.tasks.stream().noneMatch(x -> x == q)) continue;
            if (q instanceof Task.GoTo go) { net.minecraft.world.phys.Vec3 to = net.minecraft.world.phys.Vec3.atBottomCenterOf(go.pos()); t += 0.5 * Math.max(0, at.distanceTo(to) - go.within()); at = to; }
            else if (q instanceof Task.Break bk) { var bs = lv.getBlockState(bk.pos()); float hard = bs.getDestroySpeed(lv, bk.pos()); if (hard < 0) return Double.MAX_VALUE; float best = 1f; boolean right = !bs.requiresCorrectToolForDrops(); for (int i = 0; i < g.getInventory().getContainerSize(); i++) { var it = g.getInventory().getItem(i); best = Math.max(best, it.getDestroySpeed(bs)); right |= it.isCorrectToolForDrops(bs); } double sec = wet * Math.max(hard, 0.01) * (right ? 30 : 100) / best / 20.0; if (g.currentTask == q) sec *= Math.max(0, 1 - g.digProgressNow()); t += sec + (bs.isAir() ? 0 : 0.3); }
            else if (q instanceof Task.Place) t += 0.25; }
        return t;
    }
    /** A dug way handed back to the reflex: every step queued since it began goes (its legs, its digs, the ones queued in their way, its put-backs: the face it opened is booked apart, faceDug). Left queued they ran after the hand-back, a dig refused as "open water up top" and the face back past 15 s (stage 2762 in a batch); the flooded fissure's loop was the same family, queued Breaks of a dropped way diving him again. */
    private static void dropWay(ClaudeEntity g, St s) {
        if (s.airRouteBefore == null) return; java.util.Set<Task> keep = s.airRouteBefore; int n = 0;
        for (var it = g.tasks.iterator(); it.hasNext(); ) { Task q = it.next(); if (!keep.contains(q)) { it.remove(); s.airRouteDropped.add(q); n++; } }
        if (g.currentTask != null && !keep.contains(g.currentTask)) { s.airRouteDropped.add(g.currentTask); com.claudemod.director.ClaudeLife.dropCurrent(g); n++; }
        s.airRouteBefore = null; s.airRouteSteps = null;
        if (n > 0) ClaudeMod.LOGGER.info("[Claude watchdog] the dug way handed back: its {} leftover step(s) dropped, never run after it (Watchdog.dropWay)", n);
    }
    /** A step of the dug way dropped at its last hand-back (his queue refuses it: nothing queues it again). */
    public static boolean droppedStep(ClaudeEntity g, Task t) { St s = ST.get(g.getUUID()); if (s == null || s.airRouteDropped.isEmpty()) return false; for (Task q : s.airRouteDropped) if (q == t) { if (now(g) - s.droppedSaid > 20) { s.droppedSaid = now(g); ClaudeMod.LOGGER.info("[Claude watchdog] {} was a step of the dug way handed back: not queued again (Watchdog.droppedStep)", t); } return true; } return false; }
    /** Tests: a step of a dug way dropped at its hand-back is running or queued again. */
    public static boolean droppedRunningForTest(ClaudeEntity g) { St s = ST.get(g.getUUID()); if (s == null) return false; for (Task q : s.airRouteDropped) if (g.currentTask == q || g.tasks.stream().anyMatch(x -> x == q)) return true; return false; }
    /** The land's face he opened while drowning, put back once he's breathing and safe: out of the water on a full breath, no dug way running, health 6 or more, no hostile he knows of within 8. Each open cell a Place at the head of his queue (its own ground if he has it, else rock or dirt he carries); filled ones leave the book, so do ones 5 min old or 32 off. */
    private static void faceBack(ClaudeEntity g, St s) {
        if (!(g.level() instanceof ServerLevel lv)) return;
        s.faceDug.keySet().removeIf(q -> { Integer at = s.faceDugAt.get(q); boolean gone = !lv.isLoaded(q) || !lv.getBlockState(q).canBeReplaced() || at == null || now(g) - at > 20 * 300 || now(g) < at || q.distSqr(g.blockPosition()) > 32 * 32; if (gone) s.faceDugAt.remove(q); return gone; });
        if (s.faceDug.isEmpty() || g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) || g.getAirSupply() < g.getMaxAirSupply() || airRoute(g) || g.getHealth() < 6) return;
        if (!Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(8), m -> m.isAlive()).isEmpty()) return;
        int n = 0; for (var e : s.faceDug.entrySet()) { BlockPos q = e.getKey();
            if (g.attempts.skipped(Attempts.Kind.PLACE, q, g.tickCount, 20 * 60)) continue;
            BlockPos off = null; if (Math.abs(g.getX() - (q.getX() + 0.5)) < 0.8 && Math.abs(g.getZ() - (q.getZ() + 0.5)) < 0.8 && g.getY() < q.getY() + 1) { for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos n0 = q.relative(d); if (!lv.getBlockState(n0).getCollisionShape(lv, n0).isEmpty() && lv.getBlockState(n0.above()).getCollisionShape(lv, n0.above()).isEmpty() && lv.getFluidState(n0.above()).isEmpty() && lv.getBlockState(n0.above(2)).getCollisionShape(lv, n0.above(2)).isEmpty()) { off = n0.above(); break; } } if (off == null) continue; } // (in it or in the hole under it, as the reflex left him after digging up through it: out onto the ground beside it first, like a player; the place itself won't put a block where he stands, "out of the hole first", and asked again each second it looped)
            final BlockPos offF = off; boolean going = offF != null && (g.currentTask instanceof Task.GoTo cg && cg.pos().equals(offF) || g.tasks.stream().anyMatch(x -> x instanceof Task.GoTo xg && xg.pos().equals(offF))); if (going) continue;
            boolean queued = g.currentTask instanceof Task.Place cp && cp.pos().equals(q) || g.tasks.stream().anyMatch(x -> x instanceof Task.Place xp && xp.pos().equals(q)); if (queued) continue;
            var want = e.getValue(); final net.minecraft.world.item.Item own = want.getBlock().asItem(); net.minecraft.world.item.Item item = own;
            if (g.inventory.count(x -> x.is(own)) == 0) { item = null; for (var alt : new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.COBBLESTONE, net.minecraft.world.item.Items.COBBLED_DEEPSLATE, net.minecraft.world.item.Items.DIRT, net.minecraft.world.item.Items.NETHERRACK}) if (g.inventory.count(x -> x.is(alt)) > 0) { item = alt; break; } if (item == null) continue; want = ((net.minecraft.world.item.BlockItem) item).getBlock().defaultBlockState(); }
            g.tasks.addFirst(new Task.Place(q, item, null, want)); if (off != null) g.tasks.addFirst(new Task.GoTo(off, 0.6)); n++; }
        if (n > 0) ClaudeMod.LOGGER.info("[Claude watchdog] breathing and safe: {} cell(s) of the land's face he opened while drowning put back (Watchdog.faceBack)", n);
    }
    private static final double DIG_DEAR = 5; // (digs priced 5 times over: the way with fewest of them)
    private static final double DEAR_S = 200; // (on a swum cell: more than any dig he'd choose, so the dug way shows where there is one; 20 was under one stone dig afloat with his eyes under water as now priced, 25x, and the dear plan swam on, no dug way, stage 1261 after 1011)
    static double airWayS(ClaudeEntity g, ServerLevel lv, BlockPos to) {
        BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        var plan = com.claudemod.entity.nav.ActionPath.plan(g, lv, feet, to, 1.0, true, 4000, com.claudemod.entity.nav.ActionPath.Mode.MAY_DIG, g.attempts.of(Attempts.Kind.WALK), g.tickCount);
        if (plan == null) return Double.MAX_VALUE;
        if (plan.digs() + plan.puts() == 0) { // (nothing to dig or put: a swim, the swim-up reflex's own, with its swim pose and its breath; run as the dug way's walks at no air it got him no nearer, stage 1011) ... only when it is one: through water, to the air the reflex swims for
            boolean wetWay = false; BlockPos end = feet; for (var a : plan.acts()) if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Walk wk) { end = wk.feet(); if (!lv.getFluidState(wk.feet()).isEmpty() || !lv.getFluidState(wk.feet().above()).isEmpty()) wetWay = true; }
            if (wetWay) { BlockPos aim = g.work.breathSwimAim(); if (aim != null && (aim.closerThan(to, 2) || aim.closerThan(end, 2))) return Double.NaN; // (the reflex's own swim there)
                if (com.claudemod.entity.nav.ActionPath.swimDear > 0) return Double.NaN; // (the water dear and still no dig: only a swim)
                com.claudemod.entity.nav.ActionPath.swimDear = DEAR_S; try { return airWayS(g, lv, to); } finally { com.claudemod.entity.nav.ActionPath.swimDear = 0; } } // (the planner only preferred the water: the dug way it passed over, with the water made dear; that way kept as priced)
        }
        double t = pricedS(g, lv, feet, plan); PLANS.put(to.immutable(), plan); return t;
    }
    /** That plan's seconds to the air: each dig at his pace where he is (his best tool; x5 with his eyes under water, x5 more with no floor under him), each other move 0.5 s. */
    private static double pricedS(ClaudeEntity g, ServerLevel lv, BlockPos feet, com.claudemod.entity.nav.ActionPath.Plan plan) {
        double t = 0, wet = (g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? 5 : 1) * (g.onGround() || !lv.getBlockState(feet.below()).getCollisionShape(lv, feet.below()).isEmpty() ? 1 : 5); // (a floor under his cell: he sinks onto it to dig, mining keeps him down)
        for (var a : plan.acts()) {
            if (!(a instanceof com.claudemod.entity.nav.ActionPath.Act.Dig dg)) { t += 0.5; continue; }
            var bs = lv.getBlockState(dg.pos()); float hard = bs.getDestroySpeed(lv, dg.pos()); if (hard < 0) return Double.MAX_VALUE;
            float best = 1f; boolean right = !bs.requiresCorrectToolForDrops();
            for (int i = 0; i < g.getInventory().getContainerSize(); i++) { var it = g.getInventory().getItem(i); best = Math.max(best, it.getDestroySpeed(bs)); right |= it.isCorrectToolForDrops(bs); }
            t += wet * Math.max(hard, 0.01) * (right ? 30 : 100) / best / 20.0 + 0.3;
        }
        return t;
    }

    /** A skill line coming straight back (under 1 s, 3 times running): it returns at once and is queued again (live 12:30 World 15 "collect beef" 9 times in 2 s). */
    public static void quickReturn(ClaudeEntity g, String line) {
        St s = st(g);
        if (line.equals(s.quickLine) && now(g) - s.quickTick < 20) s.quickN++; else s.quickN = 1;
        s.quickLine = line; s.quickTick = now(g);
        if (s.quickN == 3) incident(g, "INSTANT REPEAT", "the same step result 3 times inside a second each: " + line);
    }

    /** A move his own code made (the catch-up teleport): not an unplanned one. */
    public static void teleported(ClaudeEntity g) { st(g).px = Double.NaN; }

    /** A death: the incident with its last minute. */
    public static void death(ClaudeEntity g, String how) { incident(g, "DEATH", how); }

    /** Layers feet-1..feet+3, 7x7 (x across, z down): @ him, ~ fluid, g gravel/sand, # solid, . open. */
    static String blockMap(net.minecraft.world.level.Level lv, BlockPos at) {
        StringBuilder sb = new StringBuilder(" (x across, z down; # solid, . open, g falling block, L lava source, 1-7 lava flow, F falling lava, W water source, w water flow, @ him):"); // (death 30: a lava slot rebuilt as sources passed 3/3, the flows that held him weren't on record)
        for (int dy = -2; dy <= 3; dy++) {
            sb.append("\n  y").append(at.getY() + dy).append(": ");
            for (int dz = -3; dz <= 3; dz++) {
                for (int dx = -3; dx <= 3; dx++) {
                    BlockPos q = at.offset(dx, dy, dz); var s = lv.getBlockState(q);
                    var fq = lv.getFluidState(q); sb.append(dx == 0 && dz == 0 && (dy == 0 || dy == 1) ? '@' : !fq.isEmpty() ? fluidChar(fq) : s.getBlock() instanceof net.minecraft.world.level.block.FallingBlock ? 'g' : s.getCollisionShape(lv, q).isEmpty() ? '.' : '#');
                }
                if (dz < 3) sb.append('|');
            }
        }
        sb.append("\n  his cells: feet ").append(lv.getFluidState(at).isEmpty() ? (lv.getBlockState(at).getCollisionShape(lv, at).isEmpty() ? '.' : '#') : fluidChar(lv.getFluidState(at)))
          .append(", head ").append(lv.getFluidState(at.above()).isEmpty() ? (lv.getBlockState(at.above()).getCollisionShape(lv, at.above()).isEmpty() ? '.' : '#') : fluidChar(lv.getFluidState(at.above())));
        return sb.toString();
    }
    static char fluidChar(net.minecraft.world.level.material.FluidState f) {
        boolean lava = f.is(net.minecraft.tags.FluidTags.LAVA);
        if (f.isSource()) return lava ? 'L' : 'W';
        if (!lava) return 'w';
        return f.getValue(net.minecraft.world.level.material.FlowingFluid.FALLING) ? 'F' : (char) ('0' + Math.max(1, Math.min(7, f.getAmount())));
    }

    /**
     * One self-contained incident block (the user: "account for more scenarios so you can piece together more context"): where,
     * how he's been, what he was doing and why, what's about him, his recent log. To the log, one [Claude incident] line pointing
     * at it, and to claude-incidents/<world>/<time>.txt (with -Dclaude.record=true).
     */
    /** A trace entry: the same line as the last one only stretches its tick span; entries older than 10 s go. */
    static void record(St s, int tick, String line) {
        Object[] last = s.trace.peekLast();
        if (last != null && last[2].equals(line)) last[1] = tick; else s.trace.addLast(new Object[] {tick, tick, line});
        while (s.trace.size() > 400 || !s.trace.isEmpty() && tick - (int) s.trace.peekFirst()[1] > 200) s.trace.pollFirst();
    }
    /** His body this tick: where, how he's moving, what his legs and hands were told (the walk's target, the path's next node, a jump), and what task. */
    static String bodyLine(ClaudeEntity g) {
        var v = g.getDeltaMovement(); var nav = g.getNavigation(); var path = nav.getPath();
        String next = path == null ? "no path" : path.isDone() ? "path done" : "next " + path.getNextNodePos().toShortString() + " (" + path.getNextNodeIndex() + "/" + path.getNodeCount() + ")";
        return String.format("at %.2f %.2f %.2f v %.2f %.2f %.2f%s%s%s%s pose %s look %.0f/%.0f in %.2f/%.2f%s | %s | want %s%s | %s age %s",
                g.getX(), g.getY(), g.getZ(), v.x, v.y, v.z, g.onGround() ? " ground" : " air", g.horizontalCollision ? " hcoll" : "", g.isInWater() ? (g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? " under water" : " in water") + flow(g) : "", g.isInLava() ? " LAVA" : "",
                g.getPose(), g.getYRot(), g.getXRot(), g.zza, g.xxa, g.isJumpingNow() ? " jumping" : "", next, g.getMoveControl().debug(), g.getJumpControl().pressed() ? " JUMP" : "", g.currentTask == null ? "no task" : g.currentTask, g.work == null ? "?" : g.work.taskAge());
    }
    /** The current at his feet (a 1-deep stream ran him at 0.35 blocks/s, live 04:08 11-08: the push that would prove it was never logged). */
    static String flow(ClaudeEntity g) { var q = g.blockPosition(); var f = g.level().getFluidState(q).getFlow(g.level(), q); return f.lengthSqr() < 1e-4 ? "" : String.format(" flow %.2f/%.2f", f.x, f.z); }
    /** The context sections every incident carries: the target's own surroundings, his path, and the last 10 s tick by tick. */
    public static String context(ClaudeEntity g) { St s = st(g);
        StringBuilder b = new StringBuilder(); var lv = g.level();
        Task cur = g.currentTask != null ? g.currentTask : s.started;
        BlockPos t = cur == null ? null : target(cur);
        if (t == null && s.lastTargeted != null) { b.append("(now ").append(cur == null ? "no task" : cur).append("; the last task with a target began ").append((now(g) - s.lastTargetedTick) / 20).append(" s ago)\n"); cur = s.lastTargeted; t = target(cur); }
        if (t != null && !(t.distSqr(g.blockPosition()) <= Weights.w("watchdog.read_range", 48) * Weights.w("watchdog.read_range", 48) && lv.hasChunkAt(t))) b.append("target: ").append(cur).append(" -> ").append(t.toShortString()).append(String.format(", %.1f off, past watchdog.read_range or unloaded: not read (a block read or a sight line out there loads chunks on the server thread: the test server hung twice, 06 Nov 04:10 and 04:39, with both ends loaded)", Math.sqrt(t.distToCenterSqr(g.position())))).append('\n');
        else if (t != null) {
            b.append("target: ").append(cur).append(" -> ").append(t.toShortString()).append(" is ").append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(lv.getBlockState(t).getBlock()).getPath())
             .append(String.format(", %.1f off (%d across, %d up)", Math.sqrt(t.distToCenterSqr(g.position())), (int) Math.round(Math.sqrt(Math.pow(t.getX() - g.getBlockX(), 2) + Math.pow(t.getZ() - g.getBlockZ(), 2))), t.getY() - g.getBlockY()))
             .append(", in sight ").append(lv.clip(new net.minecraft.world.level.ClipContext(g.getEyePosition(), net.minecraft.world.phys.Vec3.atCenterOf(t), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getBlockPos().equals(t)).append('\n');
            b.append("blocks round the target").append(blockMap(lv, t).replace("(x across, z down)", "(x across, z down; @ the target's column)")).append('\n');
        } else b.append("target: none (").append(cur == null ? "no task" : cur).append(")\n");
        var path = g.getNavigation().getPath();
        if (path != null) {
            StringBuilder ps = new StringBuilder(); for (int i = path.getNextNodeIndex(); i < path.getNodeCount() && i < path.getNextNodeIndex() + 16; i++) ps.append(' ').append(path.getNodePos(i).toShortString()).append(';');
            b.append("his path: to ").append(path.getTarget().toShortString()).append(", reaches it ").append(path.canReach()).append(", node ").append(path.getNextNodeIndex()).append('/').append(path.getNodeCount()).append(", next:").append(ps).append('\n');
        } else b.append("his path: none\n");
        b.append("the last 10 s, tick by tick (ticks ago; a span = the same for those ticks):\n");
        int nw = now(g); for (Object[] e : s.trace) { int a = nw - (int) e[0], z = nw - (int) e[1]; b.append(a == z ? String.format("  -%d: ", a) : String.format("  -%d..-%d: ", a, z)).append(e[2]).append('\n'); }
        return b.toString();
    }
    public static void incident(ClaudeEntity g, String kind, String why) {
        StringBuilder b = new StringBuilder();
        var lv = g.level(); BlockPos at = g.blockPosition();
        b.append("INCIDENT ").append(kind).append(": ").append(why).append('\n');
        b.append("when: tick ").append(now(g)).append(", day time ").append(lv.getDayTime() % 24000).append('\n');
        b.append("where: ").append(lv.dimension().location()).append(' ').append(at.toShortString()).append(", under him ").append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(lv.getBlockState(at.below()).getBlock()).getPath()).append(g.isInLava() ? ", IN LAVA" : "").append(g.isOnFire() ? ", on fire" : "").append('\n');
        St s = st(g); StringBuilder tr = new StringBuilder();
        for (double[] x : s.samples) if (now(g) - x[0] <= 20 * 30) tr.append(String.format(" %ds: hp %.0f food %.0f fire %.0f at %.0f %.0f %.0f%s;", (int) (x[0] - now(g)) / 20, x[4], x[5], x[6], x[1], x[2], x[3], x.length > 9 && (x[7] < 300 || x[8] > 0) ? String.format(" air %.0f%s%s", x[7], x[8] > 0 ? " eyes under water" : "", x[9] > 0 ? " roof over head" : "") : ""));
        b.append("blocks round him").append(blockMap(lv, at)).append('\n'); // (the 3 h water loop of Nov 3 couldn't be proven: no picture of the pocket)
        b.append("last 30 s:").append(tr.length() == 0 ? " -" : tr).append('\n');
        b.append("goal: ").append(g.goal == null ? "-" : g.goal).append("; their goal: ").append(g.playerGoal == null ? "-" : g.playerGoal).append("; on their job: ").append(g.commandActive).append(g.staying ? "; STAYING (their hold)" : "").append('\n');
        b.append("step: ").append(g.lastStep == null ? "-" : g.lastStep.skill() + " " + g.lastStep.target()).append("; last line: ").append(g.lastSkillLine == null ? "-" : g.lastSkillLine).append("; plan: ").append(g.skillQueue).append('\n');
        b.append("task: ").append(g.currentTask == null ? "-" : g.currentTask).append(" (age ").append(g.work == null ? "?" : g.work.taskAge()).append("t); queue ").append(g.tasks.size()).append(": ").append(g.tasks.stream().limit(6).toList()).append('\n');
        StringBuilder mobs = new StringBuilder();
        for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(24), x -> x.isAlive() && x instanceof net.minecraft.world.entity.monster.Enemy)) mobs.append(' ').append(m.getType().getDescription().getString()).append(String.format(" %.0f off%s;", m.distanceTo(g), g.hasLineOfSight(m) ? " in sight" : ""));
        b.append("hostiles known within 24:").append(mobs.length() == 0 ? " none" : mobs).append('\n');
        b.append("watchdog: ").append(s.trips).append(" trip(s); tripped lately: ").append(s.rung.entrySet().stream().filter(x -> now(g) - x.getValue()[1] <= MEMORY).map(java.util.Map.Entry::getKey).toList()).append("; told: ").append(s.lastTold.isEmpty() ? "-" : s.lastTold).append('\n');
        try { b.append(context(g)); } catch (RuntimeException e) { b.append("context: threw ").append(e).append('\n'); }
        b.append(MindLog.recent());
        String text = b.toString();
        incidents++; lastIncident = kind + ": " + why; recentKinds.addLast(kind); while (recentKinds.size() > 50) recentKinds.removeFirst();
        String file = "-";
        final boolean record = com.claudemod.context.PlayerTrace.recording() && !com.claudemod.context.PlayerTrace.onServer(); // (what others told him is in these too)
        if (record && !com.claudemod.entity.ClaudeSpawner.testing && g.getServer() != null) {
            try {
                java.nio.file.Path dir = incidentDir(g.getServer());
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Path f = dir.resolve(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + kind.toLowerCase().replace(' ', '_') + "-" + incidents + ".txt"); // (two in one second overwrote each other)
                java.nio.file.Files.writeString(f, text); file = f.toString(); if (incidents % 50 == 1) keepNewest(dir, "\\d{8}-\\d{6}-.*\\.txt", (int) Weights.w("record.incidents_kept", 2000));
            } catch (Exception e) { file = "unwritten (" + e.getClass().getSimpleName() + ")"; }
        }
        if (!record && !com.claudemod.entity.ClaudeSpawner.testing) ClaudeMod.LOGGER.info("[Claude incident] {}: {}", kind, why);
        else if (file.startsWith("unwritten") || "-".equals(file)) ClaudeMod.LOGGER.info("[Claude incident] {}: {} (file {})\n{}", kind, why, file, text);
        else ClaudeMod.LOGGER.info("[Claude incident] {}: {} (file {})", kind, why, file); // (the whole context is in the file: the log keeps the line)
    }

    /** Beside the saves, a folder a world: claude-incidents/<world>. In the world folder every copy and backup of it carried them. */
    static java.nio.file.Path incidentDir(net.minecraft.server.MinecraftServer s) { return s.getServerDirectory().resolve("claude-incidents").resolve(s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString()); }
    /** The newest {@code n} files there of that name, the older ones gone (by name: it starts with the time). Only this folder's own; the ones saved in a world before are left alone. */
    public static void keepNewest(java.nio.file.Path dir, String name, int n) throws java.io.IOException {
        java.util.List<java.nio.file.Path> all; try (var s = java.nio.file.Files.list(dir)) { all = new java.util.ArrayList<>(s.filter(p -> p.getFileName().toString().matches(name)).sorted(java.util.Comparator.comparing(p -> p.getFileName().toString())).toList()); }
        for (int i = 0; i < all.size() - n; i++) java.nio.file.Files.deleteIfExists(all.get(i));
    }

    /** Self-check of the pure parts. */
    public static void main(String[] a) {
        if (!"cobblestone".equals(missing("failed: to craft furnace you are missing cobblestone"))) throw new AssertionError(missing("failed: to craft furnace you are missing cobblestone"));
        if (!"oak planks".equals(missing("failed: missing 3 oak planks (the table)"))) throw new AssertionError(missing("failed: missing 3 oak planks (the table)"));
        if (!"cobblestone".equals(gatherable("cobbled deepslate"))) throw new AssertionError("deepslate");
        if (!"LOG_FUEL".equals(lineKind("[Claude smelt] fuel at 1, 2, 3: 2 oak log for 3 items (whole logs)")) || lineKind("[Claude smelt] fuel at 1, 2, 3: 2 oak planks for 3 items") != null) throw new AssertionError("log fuel");
        if (!"SPIN".equals(lineKind("[Claude move] spin at -89, 22, -22 doing GoTo to -91, 23, -24 next node -90,22,-22 (294 deg in 19 ticks)"))) throw new AssertionError("spin");
        if (lineKind("[Claude move] in water 8.8 s, 30 blocks") != null || lineKind("[Claude move] dragging along oak_leaves") != null) throw new AssertionError("own move lines refiled");
        if (lineKind("[Claude conflict] 3 times in 59 s: [Claude life] holding in his cover at 0, 66, 0 for the night") != null) throw new AssertionError("night hold is a conflict");
        if (!lineKey("FAILED", "[Claude skill] collect logs x2 -> failed: it's night (no iron armor)").equals(lineKey("FAILED", "[Claude watchdog] collect logs x5 -> failed: it's night: 1 time(s) in 0 s"))) throw new AssertionError("skill line and its echo differ: " + lineKey("FAILED", "[Claude skill] collect logs x2 -> failed: it's night (no iron armor)"));
        if (lineKey("LITTER", "[Claude litter] the tree at -7, 79, 5 isn't finished").equals(lineKey("LITTER", "[Claude litter] the tree at -11, 78, 13 isn't finished"))) throw new AssertionError("two trees, one key");
        if (triedFirst("craft", "iron_ingot").contains("null") || !triedFirst("craft", "iron_ingot").contains("iron ingot")) throw new AssertionError(triedFirst("craft", "iron_ingot"));
        if (!triedFirst("build_here", null).equals("tried another way first")) throw new AssertionError(triedFirst("build_here", null));
        System.out.println("Watchdog self-check passed");
    }
}
