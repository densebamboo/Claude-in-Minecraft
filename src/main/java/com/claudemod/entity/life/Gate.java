package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The no-progress gate (the user 11-08: "why is he pacing and spinning", a universal fix, not pair by pair). Every job of his
 * goes through g.tasks; this measures each job with a target from its start to its end: his feet against the target, the
 * target block (state and contents), his pack. A job that ended with none of them changed is on record; the identical job
 * (same record, same target) is refused at the queue until something about it changes: the block, his pack, his spot by 2+,
 * or 2 minutes (mobs move, the world goes on). A job that puts itself back (a nudge, a walk in front of it) is its own
 * bounded retry and never recorded. The refusal names who asked (MindLog, the conflict line) and the skill that asked
 * hears it as a failure (ClaudeLife.runSkill), so the plan decides instead of asking again.
 */
public final class Gate {
    private Gate() {}

    /** The world as the job saw it: his feet, the target cell's block and contents, his pack, the hostiles he knows are after him (a leap refused for a spider on him is no loop once it's gone: stage 978, red since this gate). */
    record Snap(BlockPos feet, String block, int pack, double dist, int foes) {}
    /** A job that ended with nothing changed: the world then, when, why it ended, and who first queued it. */
    record Rec(Snap at, long tick, String why, String origin) {}

    private static final Map<UUID, Map<Task, Rec>> BOOK = new HashMap<>();
    private static final Map<UUID, Map<Task, Long>> SAID = new HashMap<>();
    private static final Map<UUID, Object[]> START = new HashMap<>(); // {task, snap}
    /** Refusals so far (ClaudeLife.runSkill reads the count around a skill; stages read it). */
    public static final Map<UUID, Integer> REFUSED = new HashMap<>();
    public static final Map<UUID, String> LAST_WHY = new HashMap<>();
    public static final long MEMORY = 20 * 120;
    /** A dig or a fill that changed its cell: what it was, what it left, who queued it. */
    record Change(Task task, String before, String after, String origin, long tick) {}
    private static final Map<UUID, Map<Long, Change[]>> HIST = new HashMap<>(); // cell -> {the one before, the last}
    /** The referee's losers: the job not to queue again while the cell stays as the winner left it. */
    /** One owner per cell (audit 1): a ruling on a cell's open/solid state, by the referee or a held notch. Holds while the cell stays as ruled (keep: its block then; null: till unruled), for MEMORY at most unless held. */
    record Verdict(boolean solid, String keep, long tick, boolean held, String why) {}
    private static final Map<UUID, Map<Long, Verdict>> VERDICT = new HashMap<>();
    private static final Map<UUID, Map<Long, Long>> VSAID = new HashMap<>();
    /** The referee's ruling that keeps p solid (its why), or null. */
    public static String ruledSolid(ClaudeEntity g, BlockPos p) { Verdict v = verdictAt(g, p); return v != null && v.solid() ? v.why() : null; }
    private static Verdict verdictAt(ClaudeEntity g, BlockPos p) {
        Map<Long, Verdict> m = VERDICT.get(g.getUUID()); if (m == null) return null; Verdict v = m.get(p.asLong()); if (v == null) return null;
        if (!v.held() && (now(g) - v.tick() > MEMORY || v.keep() != null && !snap(g, p).block().equals(v.keep()))) { m.remove(p.asLong()); return null; }
        if (v.held() && UNTIL.containsKey(p.asLong()) && now(g) > UNTIL.get(p.asLong())) { m.remove(p.asLong()); UNTIL.remove(p.asLong()); com.claudemod.ClaudeMod.LOGGER.info("[Claude referee] {}: the ruling ran out ({}) (Gate.verdictAt)", p.toShortString(), v.why()); return null; }
        return v;
    }
    /** A ruling set by one of his systems (a held access notch: open till unruled at its seal). */
    public static void rule(ClaudeEntity g, BlockPos p, boolean solid, String why) { Map<Long, Verdict> m = VERDICT.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); if (m.size() > 512) m.clear(); m.put(p.asLong(), new Verdict(solid, null, now(g), true, why)); if (solid) Stuck.rule(g, p, "referee", why); com.claudemod.entity.nav.ActionPath.forget(g); }
    private static final Map<Long, Long> UNTIL = new HashMap<>(); // (a held ruling that runs out: his head's decision on a cell two of his systems fought over)
    /** A ruling for so many ticks (game time), then gone. */
    public static void rule(ClaudeEntity g, BlockPos p, boolean solid, String why, long ticks) { rule(g, p, solid, why); if (UNTIL.size() > 512) UNTIL.clear(); UNTIL.put(p.asLong(), now(g) + ticks); }
    public static void unrule(ClaudeEntity g, BlockPos p) { Map<Long, Verdict> m = VERDICT.get(g.getUUID()); if (m != null && m.remove(p.asLong()) != null) com.claudemod.entity.nav.ActionPath.forget(g); }
    private static boolean fullFill(ClaudeEntity g, Task t, BlockPos p) { return t instanceof Task.Place pl && pl.item() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock().defaultBlockState().isCollisionShapeFullBlock(g.level(), p); }
    public static final Map<UUID, Integer> REFEREED = new HashMap<>();

    private static Map<Task, Rec> book(ClaudeEntity g) { return BOOK.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); }
    private static long now(ClaudeEntity g) { return g.level().getGameTime(); }
    public static void reset(ClaudeEntity g) { BOOK.remove(g.getUUID()); SAID.remove(g.getUUID()); START.remove(g.getUUID()); HIST.remove(g.getUUID()); VERDICT.remove(g.getUUID()); VSAID.remove(g.getUUID()); }
    /** A cell one job opens and shuts on purpose (his spawner pocket's window: shut to heal, opened again): its flips are that job's plan, not two systems undoing each other; the history is cleared as it toggles it (stage 1724). */
    public static void ownToggle(ClaudeEntity g, BlockPos p) { Map<Long, Change[]> h = HIST.get(g.getUUID()); if (h != null) h.remove(p.asLong()); }
    /** A cell his cover digs or fills with mobs about: his life is the claim on it, over a ruling between two of his jobs, their flips and its own last try (rehearsed 12-15 14:53: a wall's cell "ruled open" for the crafting table he had just taken up there, his box open on that side till he was shot dead; stage 2425). */
    public static void shelter(ClaudeEntity g, Task t) {
        BlockPos p = Watchdog.target(t); if (p == null) return; ownToggle(g, p); book(g).remove(t);
        Verdict v = verdictAt(g, p); if (v == null) return;
        ClaudeMod.LOGGER.info("[Claude referee] {}: ruled {} ({}), his cover needs it: the ruling goes (Gate.shelter)", p.toShortString(), v.solid() ? "solid" : "open", v.why()); unrule(g, p); }
    public static int refused(ClaudeEntity g) { return REFUSED.getOrDefault(g.getUUID(), 0); }

    /** The jobs it measures: those with a target cell, the fight and the flight left out (D2D's combat rewrite owns those). */
    private static BlockPos target(Task t) {
        if (t instanceof Task.Attack || t instanceof Task.Flee || t instanceof Task.Wait || t instanceof Task.Pillar || t instanceof Task.Dragon) return null;
        return Watchdog.target(t);
    }

    static Snap snap(ClaudeEntity g, BlockPos p) {
        var level = g.level(); String block = "";
        if (p != null && level.isLoaded(p)) {
            block = level.getBlockState(p).toString();
            var be = level.getBlockEntity(p);
            // (a container by its contents only: a lit furnace's clocks tick every tick, its output slot is what a take waits on)
            if (be instanceof net.minecraft.world.Container c) { int h = 1; for (int i = 0; i < c.getContainerSize(); i++) { var st = c.getItem(i); h = h * 31 + (st.isEmpty() ? 0 : st.getItem().hashCode() * 67 + st.getCount()); } block += "#" + h; }
            else if (be != null) { try { block += "#" + be.saveWithoutMetadata(level.registryAccess()).hashCode(); } catch (RuntimeException e) { block += "#?"; } }
        }
        int pack = 1;
        for (var list : java.util.List.of(g.getInventory().items, g.getInventory().armor, g.getInventory().offhand))
            for (var st : list) pack = pack * 31 + (st.isEmpty() ? 0 : st.getItem().hashCode() * 67 + st.getCount());
        int foes = 1; for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(16), m -> m.isAlive() && m instanceof net.minecraft.world.entity.monster.Enemy && m.getTarget() == g)) foes = foes * 31 + m.getUUID().hashCode();
        BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        return new Snap(feet, block, pack, p == null ? -1 : Math.sqrt(p.distToCenterSqr(g.position())), foes);
    }

    /** WorkGoal: the job starts (after Watchdog.starting let it run). */
    public static void started(ClaudeEntity g, Task t) {
        BlockPos p = target(t); if (p == null) { START.remove(g.getUUID()); return; }
        START.put(g.getUUID(), new Object[] {t, snap(g, p)});
    }

    /** WorkGoal: the job ended (why: its exit line). Nothing changed and not put back by itself: on record. */
    public static void ended(ClaudeEntity g, Task t, String why) {
        Object[] s0 = START.remove(g.getUUID());
        BlockPos p = target(t); if (p == null || s0 == null || !t.equals(s0[0])) return;
        Snap a = (Snap) s0[1], b = snap(g, p);
        if (!a.block().equals(b.block()) && (t instanceof Task.Break || t instanceof Task.Place)) { // (the referee's history: who changed the cell to what)
            Map<Long, Change[]> h = HIST.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); if (h.size() > 2000) h.clear();
            Change[] was = h.get(p.asLong());
            if (t instanceof Task.Place pl && pl.want() != null && was != null && was[1] != null && was[1].task() instanceof Task.Break && was[1].before().equals(b.block())) h.remove(p.asLong()); // a door: his way's dig put back as it was (ActionPath's restore), no change to referee; the next way's dig there read as a flip, refused, and the way re-planned through the next wall cell, 4 times in a second (live 20:18:33 11-12, D2D 202028-52, stage 1648)
            else h.put(p.asLong(), new Change[] {was == null ? null : was[1], new Change(t, a.block(), b.block(), ClaudeEntity.originOf(t), now(g))});
        }
        if (g.tasks.contains(t)) return; // (put itself back: a nudge, the block in front first, a walk to a stand spot; its own bounded retry)
        if (Boolean.TRUE.equals(Watchdog.achieved(g, t))) { book(g).remove(t); return; }
        boolean nearer = a.dist() >= 0 && b.dist() <= a.dist() - 1.0;
        if (nearer || !a.block().equals(b.block()) || a.pack() != b.pack()) { book(g).remove(t); return; }
        book(g).put(t, new Rec(b, now(g), why == null ? "no reason given" : why, ClaudeEntity.originOf(t)));
    }

    /**
     * The queue (ClaudeEntity.tasks): may this job go in? False, said with who asked, when the identical job ended last time with
     * nothing changed and nothing has changed since. The running job putting itself back is always let in.
     */
    private static final StackWalker WALK = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    /** Who is queuing it now: the first frame outside the queue and the gate (class.method:line). */
    private static String asker() {
        return WALK.walk(st -> st.filter(f -> !java.util.ArrayDeque.class.isAssignableFrom(f.getDeclaringClass()) && f.getDeclaringClass() != Gate.class && !f.getClassName().startsWith("java.")).findFirst()
                .map(f -> f.getDeclaringClass().getSimpleName() + "." + f.getMethodName() + ":" + f.getLineNumber()).orElse("?"));
    }

    /** Their word for that job came in: what turned it away before is over (their "yes, break it" was answered "ok, breaking" and the dig refused here, stage 401). */
    static void allow(ClaudeEntity g, Task t) { Map<Task, Rec> bk = BOOK.get(g.getUUID()); if (bk != null) bk.remove(t); }
    /** What has changed since that job ended with nothing changed; null: nothing, the record stands. */
    private static String changedSince(ClaudeEntity g, BlockPos p, Rec r) {
        Snap now0 = snap(g, p);
        if (now(g) - r.tick() > MEMORY) return "2 min passed";
        if (Stuck.bentSince(g, r.tick())) return "his head decided to bend a rule of his since (Stuck.bend)";
        if (!now0.block().equals(r.at().block())) return "the block there changed";
        if (now0.pack() != r.at().pack()) return "his pack changed";
        if (now0.feet().distSqr(r.at().feet()) >= 4) return "he moved " + (int) Math.sqrt(now0.feet().distSqr(r.at().feet())) + " off";
        if (!now0.feet().equals(r.at().feet()) && (now0.feet().distSqr(p) <= 2 || r.at().feet().distSqr(p) <= 2)) return "he stands in another cell by it"; // (a job on the cell under or beside him is ruled by where he stands: live 12-04 18:28 the dig of his block was refused while he stood on it, then for 2 min more from the cell beside it; stage 1860)
        if (now0.foes() != r.at().foes()) return "the mobs after him changed";
        return null;
    }
    /** The queue would turn a dig of this cell away now (it ended with nothing changed, and nothing has since): the route planner reads it, so no way is made through a dig that only gets refused (live 12-04 18:26: the same way made and dropped 2,387 times, ten a second; stage 1860). Asks only: nothing logged, nothing counted. */
    public static boolean heldFromDig(ClaudeEntity g, BlockPos p) {
        Map<Task, Rec> bk = BOOK.get(g.getUUID()); if (bk == null || bk.isEmpty()) return false;
        Rec r = bk.get(new Task.Break(p)); return r != null && changedSince(g, p, r) == null;
    }
    /** The same for a placement at p, whatever block: the bore prices its plugs by it, so no plug is planned that only gets refused (rehearsal s1-09de3fc6 13:18-13:25, "plugged" said every tick with the Place turned away; stage 2780). Asks only. */
    public static boolean heldFromPlace(ClaudeEntity g, BlockPos p) {
        Map<Task, Rec> bk = BOOK.get(g.getUUID()); if (bk == null || bk.isEmpty()) return false;
        for (var e : bk.entrySet()) if (e.getKey() instanceof Task.Place pl && pl.pos().equals(p) && changedSince(g, p, e.getValue()) == null) return true;
        return false;
    }
    /** The same for walks: each spot a walk of his ended at with nothing changed, and nothing has since. A search reads them once, so no way goes by a leg the queue turns away (the same way planned and dropped 230 rounds in a minute at one ladder, rr-audit 01:40 12-22; stage 2564). Asks only. */
    public static java.util.Set<BlockPos> heldWalks(ClaudeEntity g) {
        Map<Task, Rec> bk = BOOK.get(g.getUUID()); if (bk == null || bk.isEmpty()) return java.util.Set.of();
        java.util.Set<BlockPos> out = new java.util.HashSet<>(); for (var e : bk.entrySet()) if (e.getKey() instanceof Task.GoTo go && !go.equals(g.currentTask) && changedSince(g, go.pos(), e.getValue()) == null) out.add(go.pos());
        return out;
    }
    public static boolean admits(ClaudeEntity g, Task t) {
        if (com.claudemod.mind.Question.holds(g, t)) return false; // (what is somebody's, in a call that didn't name it: his mind is asked first)
        if ((t instanceof Task.Break || t instanceof Task.Place) && !referee(g, t)) return false;
        Map<Task, Rec> bk = BOOK.get(g.getUUID()); if (bk == null || bk.isEmpty()) return true;
        Rec r = bk.get(t); if (r == null) return true;
        if (t.equals(g.currentTask)) return true;
        BlockPos p = target(t); if (p == null) return true;
        String changed = changedSince(g, p, r);
        if (changed != null) { bk.remove(t); return true; }
        String asker = asker();
        REFUSED.merge(g.getUUID(), 1, Integer::sum);
        String why = Watchdog.key(t) != null ? Watchdog.key(t) : t.getClass().getSimpleName() + " at " + p.toShortString();
        String line = why + " ended " + (now(g) - r.tick()) / 20 + " s ago with nothing changed (" + r.why() + "), and nothing has since";
        LAST_WHY.put(g.getUUID(), line);
        Map<Task, Long> said = SAID.computeIfAbsent(g.getUUID(), k -> new HashMap<>());
        Long last = said.get(t);
        if (last == null || now(g) - last > 20 * 20) {
            said.put(t, now(g)); if (said.size() > 256) said.clear();
            ClaudeMod.LOGGER.info("[Claude gate] not queueing {} again for {}: {} (first queued by {}) (Gate.admits)", t, asker, line, r.origin());
        }
        MindLog.refused(g, p, "gate: " + why + " asked again by " + asker);
        return false;
    }

    /** The referee kept this cell against a dig, and it still stands so: the route planner reads it, so the plan and the queue agree (a way through it would only be refused again, stage 1049). */
    public static boolean keptFromDig(ClaudeEntity g, BlockPos p) { Verdict v = verdictAt(g, p); return v != null && v.solid(); }
    /** Ruled open (the referee kept it dug out, or his access notch is held): the planner puts nothing there. */
    public static boolean keptOpen(ClaudeEntity g, BlockPos p) { Verdict v = verdictAt(g, p); return v != null && !v.solid(); }

    /** What his mine's plan wants in a cell: true solid, false open, null no say. */
    private static Boolean planWants(ClaudeEntity g, BlockPos p) {
        if (g.blueprint == null) return null;
        MineBlueprint.Role r = g.blueprint.roleAt(p); if (r == null) return null;
        return r != MineBlueprint.Role.WALK;
    }

    /**
     * The block referee (the user 11-08: "[Claude owner] from a detector into the decision"). A dig or a fill that two of his
     * systems keep flipping: one did it, another undid it, and the first asks again. That third ask is a decision, priced by
     * what his mine's plan wants there (a cell with no plan: the cell stays as it stands, no work); the loser is told
     * and its job is refused while the cell stays as the winner left it (2 min at most).
     */
    /** A craft-site station of his (table, furnace, smoker, blast furnace, smithing table, stonecutter) set down for a craft, or his for-now one taken back up: the set-down and the take-up are one job's cycle, not two systems at odds. His for-now table at 358, 63, -292 taken up by repocketTable, set down there again by doBoat for a boat, then its take-up refused, "the cell is ruled solid", and left by the lake (rehearsal s1-d195 09:50:31). */
    static boolean stationCycle(ClaudeEntity g, Task t, BlockPos p) {
        java.util.function.Predicate<net.minecraft.world.level.block.Block> st = b -> b == net.minecraft.world.level.block.Blocks.CRAFTING_TABLE || b == net.minecraft.world.level.block.Blocks.FURNACE || b == net.minecraft.world.level.block.Blocks.SMOKER || b == net.minecraft.world.level.block.Blocks.BLAST_FURNACE || b == net.minecraft.world.level.block.Blocks.SMITHING_TABLE || b == net.minecraft.world.level.block.Blocks.STONECUTTER;
        if (t instanceof Task.Place pl) return pl.item() instanceof net.minecraft.world.item.BlockItem bi && st.test(bi.getBlock());
        return t instanceof Task.Break && g.tempStations.contains(p) && st.test(g.level().getBlockState(p).getBlock());
    }
    private static boolean referee(ClaudeEntity g, Task t) {
        BlockPos p = Watchdog.target(t); if (p == null) return true;
        if (t instanceof Task.Break && Stuck.permit(g, p) != null) return true; // (his head's decision to bend his rules at this cell, the referee's ruling among them: once, used up by the dig)
        if (stationCycle(g, t, p)) { Map<Long, Verdict> vs0 = VERDICT.get(g.getUUID()); if (vs0 != null) vs0.remove(p.asLong()); return true; } // (a craft-site station set down for a craft and taken back up: his own cycle, whichever of his systems sets it down; stage 2666)
        { Verdict v = verdictAt(g, p); // (a ruling on the cell: any job against it is told, whichever it is; audit 1)
          if (v != null && (t instanceof Task.Break && v.solid() || fullFill(g, t, p) && !v.solid())) {
            Map<Long, Long> said = VSAID.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); Long last = said.get(p.asLong());
            if (last == null || now(g) - last > 20 * 20) { said.put(p.asLong(), now(g)); if (said.size() > 256) said.clear(); ClaudeMod.LOGGER.info("[Claude referee] {} {} asked by {}: refused, the cell is ruled {} ({}) (Gate.referee)", t.getClass().getSimpleName(), p.toShortString(), ClaudeEntity.originOf(t), v.solid() ? "solid" : "open", v.why()); }
            MindLog.refused(g, p, "referee: " + v.why()); REFUSED.merge(g.getUUID(), 1, Integer::sum); LAST_WHY.put(g.getUUID(), v.why()); return false; } }
        Map<Long, Change[]> h = HIST.get(g.getUUID()); if (h == null) return true;
        Change[] c = h.get(p.asLong()); if (c == null || c[0] == null || c[1] == null) return true;
        Change mine = c[0], undo = c[1];
        if ((t instanceof Task.Place) != (mine.task() instanceof Task.Place) || (undo.task() instanceof Task.Place) == (t instanceof Task.Place) || undo.tick() - mine.tick() > 20 * 60 || now(g) - undo.tick() > 20 * 60) return true;
        String here = snap(g, p).block();
        if (!here.equals(mine.before()) || !mine.before().equals(undo.after())) return true; // (not a flip back: something else since)
        if (t.equals(g.currentTask)) return true;
        String redoBy = ClaudeEntity.originOf(t), undoBy = undo.origin();
        if (g.commandActive && !com.claudemod.director.ClaudeLife.onLeg(g) && now(g) - (g.tickCount - g.playerGoalTick) > undo.tick()) { // an order of theirs given since the undo asks for it: their word changed, no flip between two of his systems ("build me a wall", "take it out again", "ok, build that wall again": the third was refused, "the cell is ruled open", and the wall never went back up; stage 2082)
            ClaudeMod.LOGGER.info("[Claude referee] {} {} again by {}: {} had it {} {} s ago, before their order \"{}\" was given: their word since, no flip, let in (Gate.referee)", p.toShortString(), t instanceof Task.Place ? "filled" : "dug out", redoBy, undoBy, t instanceof Task.Place ? "dug out" : "filled", (now(g) - undo.tick()) / 20, g.playerGoal == null ? "" : g.playerGoal.length() > 60 ? g.playerGoal.substring(0, 60) : g.playerGoal);
            return true; }
        if (t instanceof Task.Break && redoBy.equals(undoBy) && redoBy.equals(mine.origin()) && g.tasks.stream().anyMatch(q -> q instanceof Task.Place pl && pl.pos().equals(p))) return true; // his walker's own cut, its own put-back, and this way's put-back queued again: one job reusing its door, no flip between two systems (ruled "leave it filled" at 0 s, the way round cut more of his wall, three plans a second: live 13:14:50 and 12:59-13:05 11-09, reviews 17/156, stage 1271)
        if (t instanceof Task.Place && redoBy.equals(undoBy) && redoBy.equals(mine.origin())) return true; // one job's own set-down, its own dig, its own set-down again, all from the one line of it (his gravel broken over and over till the flint drops; asked as the next go is queued, its dig not queued yet): a cycle of one job, no flip between two systems (stage 1892)
        if (redoBy.startsWith("Primitives.") && undoBy.startsWith("Primitives.") && mine.origin().startsWith("Primitives.")) return true; // a plan's own dig_at and place_at on the cell, each a step written into it: one job's cycle (a job block broken and set down again till the villager's trade is the one wanted), no flip between two systems (request bench 15: the second round's place_at refused)
        boolean full = t instanceof Task.Place pl ? pl.item() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock().defaultBlockState().isCollisionShapeFullBlock(g.level(), p) : g.level().getBlockState(p).isCollisionShapeFullBlock(g.level(), p);
        Boolean wants = full ? planWants(g, p) : null; boolean redoSolid = t instanceof Task.Place; String plan = "his mine's plan";
        if (wants == null && full && g.level() instanceof net.minecraft.server.level.ServerLevel sl) { wants = com.claudemod.director.BaseYard.refereeWants(g, sl, p); plan = "his yard's fill"; } // (a hole of his yard: its fill has the cell, the ground's own block at his grass yard's face; rehearsal s1-2142 21:18:03, "no plan for the cell" kept his cobblestone bridge at the face) // (a torch in his walkway is no wall: the plan has no say on thin blocks)
        { boolean undoLive = ClaudeEntity.originOf(g.currentTask).equals(undoBy) || g.tasks.stream().anyMatch(q -> q != t && ClaudeEntity.originOf(q).equals(undoBy));
          boolean wayDig = undo.task() instanceof Task.Break && (undoBy.startsWith("WorkGoal.walkTo") || undoBy.startsWith("WorkGoal.bendWay") || undoBy.startsWith("WorkGoal.approach")); /* (only a way's dig: it served that walk alone, gone with it; a fill or a job's dig stands for its purpose after its job is done, stage 1205) */
          if (wayDig && !undoLive && (wants == null || wants == redoSolid)) { ClaudeMod.LOGGER.info("[Claude referee] {} {} again by {}: {} had it {} {} s ago, but nothing of that job is left queued: no flip, let in (Gate.referee)", p.toShortString(), t instanceof Task.Place ? "filled" : "dug out", redoBy, undoBy, t instanceof Task.Place ? "dug out" : "filled", (now(g) - undo.tick()) / 20); return true; } } /* a flip is two live claims on the cell: the walk that dug it, dropped for his wall, has none left (live 17:45:37 11-12, D2D review 174651-160: the wall kept open, 14 -> 7 on fire; stage 1681) */
        double work = Weights.w("referee.work_s", 2), against = Weights.w("referee.against_plan_s", 60);
        String what = t instanceof Task.Place ? "filled" : "dug out", other = t instanceof Task.Place ? "dug out" : "filled";
        var keep = Decide.Option.of("leave it " + other + " (" + undoBy + ")", wants == null ? 0 : wants == redoSolid ? against : 0, wants == null ? "no plan for the cell, it stands as it is" : plan + ": " + (wants ? "solid" : "open"));
        var redo = Decide.Option.of(what + " again (" + redoBy + ")", work + (wants == null ? 0 : wants == redoSolid ? 0 : against), "");
        var pick = Decide.choose(g, "referee", p.toShortString() + " " + what + " by " + redoBy + ", then " + other + " by " + undoBy + ", now " + what + " again", true, java.util.List.of(keep, redo));
        REFEREED.merge(g.getUUID(), 1, Integer::sum);
        com.claudemod.entity.nav.ActionPath.forget(g); // (a ruling: plans searched before it are stale)
        Map<Long, Verdict> vs = VERDICT.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); if (vs.size() > 512) vs.clear();
        if (pick == keep) {
            String why = p.toShortString() + " " + what + " again by " + redoBy + ": " + undoBy + " had it " + other + " " + (now(g) - undo.tick()) / 20 + " s ago, the referee kept that (" + keep.detail() + ")";
            ClaudeMod.LOGGER.info("[Claude referee] {} (Gate.referee)", why);
            vs.put(p.asLong(), new Verdict(t instanceof Task.Break, here, now(g), false, why)); if (t instanceof Task.Break) Stuck.rule(g, p, "referee", why); MindLog.refused(g, p, "referee: " + why); REFUSED.merge(g.getUUID(), 1, Integer::sum); LAST_WHY.put(g.getUUID(), why);
            return false;
        }
        String why = p.toShortString() + " " + other + " by " + undoBy + " undid " + redoBy + "; the referee gave it to " + redoBy + " (" + plan + ": " + (wants ? "solid" : "open") + ")";
        ClaudeMod.LOGGER.info("[Claude referee] {} (Gate.referee)", why);
        vs.put(p.asLong(), new Verdict(t instanceof Task.Place, null, now(g), false, why)); if (t instanceof Task.Place) Stuck.rule(g, p, "referee", why); // (the undoing job, told: not again for a while; the cell is the redo's now)
        return true;
    }
}
