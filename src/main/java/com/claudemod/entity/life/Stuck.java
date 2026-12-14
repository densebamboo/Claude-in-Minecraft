package com.claudemod.entity.life;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stuck solver (live World 20 12-13 00:00-00:25: sealed in a 1x1 pocket by his own pit cap, his walk's bent way planned 1215
 * times and each of its digs refused by the cap rule, while his head thought three times about "the trees are out of reach" and
 * was never told he was sealed in). What his body's rules refused (the cell, the rule, its file:line and reason), his last walk
 * with no way, the ground round him and what he carries go to his head's think as the real picture. Each refusal by a rule of his
 * own that may bend is a priced way out (the step bend_rule x y z), and his head's pick is carried out once: that rule says yes to
 * those cells for a minute, used up by the dig, the bent way's own block put back behind him (WorkGoal.bendWay). Hazards (lava,
 * a drop) and their build never bend. A real stuck (a bent way refused again and again, no way even bent, a minute without
 * progress) asks his head at once, on the think model past its hourly cap (ClaudeApi.stuckModel).
 */
public final class Stuck {
    private Stuck() {}

    /** A refused move: the cell, its block, the rule (Consent's kind; null: a guard that isn't one of his that bends), its reason, the code line that asked, what the refused job said, who queued it, how often, when. */
    static final class Refusal { BlockPos cell; String block = "", kind, why, at, said = "", by = ""; int first, last = -100000, n; }
    static final class State {
        final Map<BlockPos, Refusal> refused = new LinkedHashMap<>();
        BlockPos wayTo, noneTo, wayFrom; double within; List<Task> wayTasks = List.of(); Map<BlockPos, String> bent = Map.of(); int wayTick = -100000, noneTick = -100000, reached = -1; // (the last way that bends a rule of his, and the last walk with none even bent: kept apart, a later "none" never wipes the way)
        final Map<BlockPos, Integer> permit = new HashMap<>(); String permitWhy = ""; long bendGame = Long.MIN_VALUE; // (in the world's game time, Gate's clock)
        int askTick = -100000, refusals; boolean real; String askWhy = ""; // (refusals: every refused move counted, one a tick: the watchdog's standstill reads its growth)
        final Map<BlockPos, Contest> contests = new LinkedHashMap<>();
        final Map<BlockPos, Integer> decided = new HashMap<>(); // (a fight his head settled, till when: the loser's refused tries there are no new rounds)
    }
    /** A cell two of his systems fight over, one digging it out and one filling it back (ClaudeEntity's owner line, a PLACE_BREAK): who on each side, from where, how often. */
    static final class Contest { BlockPos cell; String digBy = "?", digAt = "?", fillBy = "?", fillAt = "?"; int first, last, n; boolean digClaimed; } // digClaimed: the last round counted was a dig's claim, made when it was queued; its landing (a PLACE_BREAK) is that same round
    static final int CONTEST_KEEP = 20 * 600, YIELD = 20 * 600;
    private static final Map<UUID, State> STATES = new HashMap<>();
    static State st(ClaudeEntity g) { return STATES.computeIfAbsent(g.getUUID(), k -> new State()); }
    public static void reset(ClaudeEntity g) { STATES.remove(g.getUUID()); } // (tests)
    static final int KEEP = 20 * 180, PERMIT = 20 * 60, ASK_GAP = 20 * 120;
    /** The rule may bend on his head's decision: one of his own (not a hazard, not their build). */
    public static boolean bends(String kind) { return kind != null && !Consent.hazard(kind) && !kind.equals("their build"); }
    private static final StackWalker WALK = StackWalker.getInstance();
    static BlockPos me(ClaudeEntity g) { return g.blockPosition(); }
    static String xyz(BlockPos p) { return p == null ? "?" : p.getX() + " " + p.getY() + " " + p.getZ(); }

    private static Refusal at(State s, BlockPos cell, int now) {
        Refusal r = s.refused.get(cell);
        if (r == null || now - r.last > KEEP) { if (s.refused.size() > 64) s.refused.clear(); r = new Refusal(); r.cell = cell.immutable(); r.first = now; s.refused.put(r.cell, r); }
        if (r.last != now) { r.n++; s.refusals++; } // (one refusal a tick: the rule and the dig that ended on it are the same move)
        r.last = now; return r;
    }

    /** Consent.theirWord said no: the rule, its reason, and the code line that asked (file:line). */
    public static void rule(ClaudeEntity g, BlockPos cell, String kind, String why) {
        if (why != null && why.startsWith("his head's decision")) return; // (his own head's ruling on a fight: no rule to overrule)
        Refusal r = at(st(g), cell, g.tickCount); r.kind = kind; r.why = why;
        if (r.at == null) r.at = WALK.walk(s -> s.filter(f -> !f.getClassName().endsWith(".Consent") && !f.getClassName().endsWith(".Stuck")).findFirst()
                .map(f -> f.getFileName() + ":" + f.getLineNumber() + " (" + f.getClassName().substring(f.getClassName().lastIndexOf('.') + 1) + "." + f.getMethodName() + ")").orElse("?"));
    }

    /** MindLog.refused: a dig ended with its block still standing (every refused dig passes there). A bent way's dig refused 3 times (its record kept while refusals come within 3 min) is a real stuck. */
    public static void dig(ClaudeEntity g, BlockPos cell, String job) {
        State s = st(g); int now = g.tickCount; Refusal r = at(s, cell, now); r.said = job;
        String[] w = job.split(" "); if (w.length > 1 && w[0].equals("breaking")) r.block = w[1];
        int q = job.lastIndexOf(" queued by "); if (q >= 0) r.by = job.substring(q + 11);
        if ((s.bent.containsKey(cell) || r.by.startsWith("WorkGoal.bendWay")) && r.n >= 3) // (still refused after his head's answer: asked again, once in 2 min; the think model's share of it capped in ClaudeApi.stuckModel)
            ask(g, "his way out to " + xyz(s.wayTo) + " goes through his own " + (r.kind == null ? "build" : r.kind) + " at " + xyz(cell) + " and that rule refused its dig " + r.n + " times in " + Math.max(1, (now - r.first) / 20) + " s");
    }

    /** WorkGoal.bendWay: no way to {@code to} with his rules kept; {@code bent} the cells the way bends a rule of his at, {@code steps} the way as queued, his blocks' put-backs in it (null: no way even bent). */
    public static void way(ClaudeEntity g, BlockPos to, double within, Map<BlockPos, String> bent, List<Task> steps) {
        State s = st(g); s.reached = com.claudemod.entity.nav.ActionPath.lastReached;
        if (bent == null) { s.noneTo = to.immutable(); s.noneTick = g.tickCount; return; }
        s.wayTo = to.immutable(); s.within = within; s.wayTick = g.tickCount; s.bent = new LinkedHashMap<>(); bent.forEach((p, why) -> s.bent.put(p.immutable(), why));
        s.wayTasks = List.copyOf(steps); s.wayFrom = g.blockPosition().immutable();
    }
    /** ClaudeEntity.noteOrigin: the same cell claimed by two of his systems, one wanting it dug out and one filled. The second time it's a loop (each undoes the other, neither gets anywhere): a real stuck, his head decides which yields. */
    public static void contest(ClaudeEntity g, BlockPos p, String whoA, String kindA, String atA, String whoB, String kindB, String atB) { contest(g, p, whoA, kindA, atA, whoB, kindB, atB, true); }
    static void contest(ClaudeEntity g, BlockPos p, String whoA, String kindA, String atA, String whoB, String kindB, String atB, boolean claim) {
        State s = st(g); int now = g.tickCount; Contest c = s.contests.get(p);
        Integer settled = s.decided.get(p); if (settled != null && now <= settled) return; // (his head's call stands there: the loser's tries are refused, not a fight)
        if (c == null || now - c.last > CONTEST_KEEP) { if (s.contests.size() > 32) s.contests.clear(); c = new Contest(); c.cell = p.immutable(); c.first = now; s.contests.put(c.cell, c); }
        c.n++; c.last = now; c.digClaimed = claim && !kindB.equals("filled");
        boolean aDigs = !kindA.equals("filled"), bDigs = !kindB.equals("filled");
        if (aDigs && !bDigs) { c.digBy = whoA; c.digAt = atA; c.fillBy = whoB; c.fillAt = atB; } else if (bDigs && !aDigs) { c.digBy = whoB; c.digAt = atB; c.fillBy = whoA; c.fillAt = atA; }
        if (c.n >= 2) ask(g, xyz(p) + " fought over by two of his systems, " + c.n + " times in " + Math.max(1, (now - c.first) / 20) + " s: " + c.digBy + " digs it out, " + c.fillBy + " fills it back");
    }
    /** Watchdog.brokeOwn: his own block there broken again with nothing gained (PLACE_BREAK): one round of a fight over the cell. */
    public static void placeBreak(ClaudeEntity g, BlockPos p, String breaker) {
        Contest c = st(g).contests.get(p);
        if (c != null && c.digClaimed && g.tickCount - c.last <= CONTEST_KEEP) { c.digClaimed = false; ClaudeMod.LOGGER.info("[Claude stuck] {}: the dig counted when {} queued it has landed: one undo, one round ({} so far) (Stuck.placeBreak)", xyz(p), c.digBy, c.n); return; } // (counted twice, its claim and its PLACE_BREAK, one take-up read as a loop: "2 times in 1 s" and his head asked, live 12-13 05:24 the highway's dig of a scaffold in its walkway, 06:45 again, 08:02 his blaze cover; stage 2324)
        contest(g, p, "his own placement", "filled", "?", breaker.replaceAll(":\\d+$", ""), "dug out", breaker, false);
    }
    /** WorkGoal.walkTo: no way with every planner and every fallback of the walker's; with 8 cells or fewer to walk to, no way out at all: a real stuck. */
    public static void noWay(ClaudeEntity g, BlockPos to) {
        int reached = com.claudemod.entity.nav.ActionPath.lastReached;
        if (reached >= 0 && reached <= 8) ask(g, "no way to " + xyz(to) + " with every planner, even bending his own rules, " + reached + " cell(s) he can walk to");
    }
    /** Gate: his head decided a bend at or after that game time (what was refused then may go now: the queue's "nothing changed since" is over). */
    public static boolean bentSince(ClaudeEntity g, long gameTime) { State s = STATES.get(g.getUUID()); return s != null && s.bendGame >= gameTime; } // (>=: the refusal ended in the very tick he decided; game time, as Gate keeps it, not his own tickCount: stage 2330)

    /** A real stuck: his head is asked now, with the picture (once in 2 min); that think goes to the think model past its hourly cap (ClaudeApi.stuckModel, its own small cap). */
    public static void ask(ClaudeEntity g, String why) { ask(g, why, false); }
    static void ask(ClaudeEntity g, String why, boolean allTasks) {
        State s = st(g); if (g.tickCount - s.askTick < ASK_GAP) return;
        if (!ClaudeEntity.brainDriven() && com.claudemod.llm.ClaudeApi.testHead == null) return; // (no head to answer: the rules' own steps go on)
        var foe = g.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(16), m -> m.isAlive() && m.getTarget() == g).stream().findFirst();
        if (foe.isPresent() || g.holdingNight() || g.isSleeping() || g.staying) { ClaudeMod.LOGGER.info("[Claude stuck] {}: not asked now: {} (Stuck.ask)", why, foe.isPresent() ? "a " + foe.get().getType().getDescription().getString() + " is after him, his cover and the fight come first" : g.isSleeping() ? "asleep" : g.staying ? "staying where told" : "holding the night"); s.askTick = g.tickCount - ASK_GAP + 20 * 15; return; } // (walled in on purpose mid-fight is no stuck: a blaze fight's box read as one and its job was dropped, stage 1724; asked again in 15 s)
        s.askTick = g.tickCount; s.real = true; s.askWhy = why;
        if (g.blockedOn == null) g.blockedOn = "stuck: " + why; // (a step's own failure already on it keeps its words; the picture goes with either)
        g.nextPlanTick = Math.min(g.nextPlanTick, g.tickCount);
        String dropped = "";
        if (!g.commandActive) { // his own plan's steps were made blind to this, its walks go nowhere: his head plans now from the picture (a queued collect and its 45 s walk held the think back, stage 2331); their order's steps stay theirs
            int steps = g.skillQueue.size(); g.skillQueue.clear(); int walks = 0;
            for (var it = g.tasks.iterator(); it.hasNext();) { Task t = it.next(); String o = ClaudeEntity.originOf(t); if (allTasks || t instanceof Task.GoTo || o.startsWith("WorkGoal.walkTo") || o.startsWith("WorkGoal.bendWay")) { it.remove(); walks++; } }
            if (allTasks ? g.currentTask != null : g.currentTask instanceof Task.GoTo) { g.dropCurrent = true; walks++; }
            if (steps + walks > 0) dropped = "; his plan's " + steps + " step(s) left and " + walks + (allTasks ? " task(s) (the one asking again with them)" : " walk task(s)") + " dropped for it";
        }
        ClaudeMod.LOGGER.info("[Claude stuck] {}: a real stuck, his head asked to think it through with the picture of it{} (Stuck.ask)", why, dropped);
    }
    /** Refused moves counted so far (the watchdog's standstill: refused and asked again with nothing changing). */
    public static int refusals(ClaudeEntity g) { State s = STATES.get(g.getUUID()); return s == null ? 0 : s.refusals; }
    /** Watchdog.standstill: the same block minutes on, nothing changing, his rules refusing what is asked: a real stuck, and the task that keeps asking goes with his plan (it would hold his head's plan off for good, as the ChopTree did for 80 min). */
    public static void standstill(ClaudeEntity g, String why) { ask(g, why, true); }
    /** ClaudeLife.startPlan: this think is a real stuck's (read once). */
    public static boolean takeReal(ClaudeEntity g) { State s = STATES.get(g.getUUID()); if (s == null || !s.real) return false; s.real = false; return true; }

    /** Seconds to dig it with the best tool on him: the game's own sum, hardness x 1.5 with a tool that takes it (x 5 without) over the tool's speed. shortcut: no Efficiency, Haste or water, upgrade when a price turns on them. */
    public static double digS(ClaudeEntity g, ServerLevel lv, BlockPos p) {
        BlockState bs = lv.getBlockState(p); float hard = bs.getDestroySpeed(lv, p); if (hard <= 0) return 0;
        float speed = 1; boolean right = !bs.requiresCorrectToolForDrops();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack it = g.inventory.items.getItem(i); if (it.isEmpty()) continue; speed = Math.max(speed, it.getDestroySpeed(bs)); if (it.isCorrectToolForDrops(bs)) right = true; }
        return hard * (right ? 1.5 : 5.0) / speed;
    }

    /** The picture for his head's think: where he is and the room he has, his last walk with no way, what his rules refused near him (rule, reason, file:line, how often), the ground round him, what he carries, and the ways out that bend a rule of his own, priced. */
    public static String snapshot(ClaudeEntity g) {
        State s = st(g); ServerLevel lv = (ServerLevel) g.level(); int now = g.tickCount; BlockPos me = g.blockPosition();
        s.refused.values().removeIf(r -> now - r.last > KEEP);
        StringBuilder b = new StringBuilder("\nYOUR BODY AS IT IS (the real picture, not only the failed step's words)\nyou're at ").append(xyz(me)).append(" in the ").append(lv.dimension().location().getPath());
        if (now - s.askTick <= KEEP && !s.askWhy.isEmpty()) b.append("; the stuck your body sees (").append((now - s.askTick) / 20).append(" s ago): ").append(s.askWhy); // (a step's own failure words may be what failed above: the body's reason is said here too)
        boolean way = now - s.wayTick <= KEEP && s.wayTo != null;
        if (s.reached >= 0 && (way || now - s.noneTick <= KEEP)) b.append("; the last search for a way found ").append(s.reached).append(" cell(s) you can walk to from where you stand");
        if (now - s.noneTick <= KEEP) b.append("; your walk to ").append(xyz(s.noneTo)).append(" (").append((now - s.noneTick) / 20).append(" s ago) had no way even bending your own rules (what they refused is held till something changes)");
        if (way) b.append("; your walk to ").append(xyz(s.wayTo)).append(" (").append((now - s.wayTick) / 20).append(" s ago) had no way with your rules kept, ").append(s.bent.isEmpty() ? "its way bending nothing of yours" : "its way bending them goes through " + bentText(s.bent));
        b.append('\n');
        List<Refusal> near = s.refused.values().stream().filter(r -> r.cell.distSqr(me) <= 16 * 16).sorted((x, y) -> y.last - x.last).limit(8).toList();
        if (!near.isEmpty()) {
            b.append("refused by your own rules near you (last 3 min):\n");
            for (Refusal r : near) b.append("- ").append(r.block.isEmpty() ? "" : r.block + " at ").append(xyz(r.cell)).append(": ")
                    .append(r.kind == null ? r.said : "your " + r.kind + " rule, \"" + r.why + "\"" + (bends(r.kind) ? "" : " (it never bends)"))
                    .append(r.at == null ? "" : ", refused at " + r.at).append(", ").append(r.n).append(" time(s) in ").append(Math.max(1, (r.last - r.first) / 20)).append(" s")
                    .append(r.by.isEmpty() ? "" : ", the move queued by " + r.by).append('\n');
        }
        List<Contest> fights = s.contests.values().stream().filter(c -> now - c.last <= CONTEST_KEEP && c.cell.distSqr(me) <= 32 * 32).toList();
        if (!fights.isEmpty()) {
            b.append("TWO OF YOUR SYSTEMS FIGHT OVER A CELL (each undoes the other, neither gets anywhere):\n");
            for (Contest c : fights) b.append("- ").append(xyz(c.cell)).append(" (now ").append(lv.getBlockState(c.cell).isAir() ? "open" : lv.getBlockState(c.cell).getBlock().getName().getString()).append("): ").append(c.digBy).append(" digs it out (").append(c.digAt).append("), ").append(c.fillBy).append(" fills it back (").append(c.fillAt).append("); ")
                    .append(c.n).append(" round(s) in ").append(Math.max(1, (c.last - c.first) / 20)).append(" s, each ~").append(Math.round((digS(g, lv, c.cell) + 1) * 10) / 10.0).append(" s of digging and placing, a block and some of a pick's wear\n");
        }
        b.append("blocks round you").append(Watchdog.blockMap(lv, me)).append("\n  (its first column is x ").append(me.getX() - 3).append(", its first row z ").append(me.getZ() - 3).append(")\n");
        b.append("on you: ").append(g.inventory.summary()).append('\n');
        String opts = options(g, s, lv, way);
        b.append(opts.isEmpty() ? "no rule of your own that may bend refused you here: the way out is in the world (dig, pillar, bridge, round) or another job\n"
                : "YOUR WAYS OUT THAT BEND ONE OF YOUR OWN RULES, PRICED (the step bend_rule <x y z> is your own decision to bend that rule once: your body digs through, goes on, and puts your own block back behind you; hazards and their build never bend):\n" + opts);
        return b.toString();
    }
    static String bentText(Map<BlockPos, String> bent) { StringBuilder t = new StringBuilder(); bent.forEach((p, why) -> t.append(t.length() == 0 ? "" : ", ").append(why).append(" at ").append(xyz(p))); return t.toString(); }

    static String options(ClaudeEntity g, State s, ServerLevel lv, boolean way) {
        StringBuilder o = new StringBuilder(); Set<BlockPos> done = new java.util.HashSet<>(); BlockPos me = g.blockPosition(); int now = g.tickCount;
        for (Contest c : s.contests.values()) { if (now - c.last > CONTEST_KEEP || c.cell.distSqr(me) > 32 * 32) continue; done.add(c.cell);
            double round = digS(g, lv, c.cell) + 1;
            o.append("- bend_rule ").append(xyz(c.cell)).append(" filled: ").append(c.fillBy).append(" wins, ").append(c.digBy).append(" yields there for ").append(YIELD / 1200).append(" min (no dig of it: that job goes another way or waits); the loop's ~").append(Math.round(round)).append(" s a round ends\n");
            o.append("- bend_rule ").append(xyz(c.cell)).append(" open: ").append(c.digBy).append(" wins, ").append(c.fillBy).append(" yields there for ").append(YIELD / 1200).append(" min (it stays dug out: a gap in what ").append(c.fillBy).append(" keeps filled); the loop's ~").append(Math.round(round)).append(" s a round ends\n"); }
        if (way && !s.bent.isEmpty() && s.bent.keySet().stream().allMatch(p -> { Refusal r = s.refused.get(p); return r == null || r.kind == null || bends(r.kind); })) {
            BlockPos first = s.bent.keySet().iterator().next(); Refusal r = s.refused.get(first);
            double dig = 0; for (BlockPos p : s.bent.keySet()) dig += digS(g, lv, p);
            double walk = Math.sqrt(s.wayTo.distSqr(me)) / Decide.sprint(), back = s.bent.size();
            o.append("- bend_rule ").append(xyz(first)).append(": dig through ").append(bentText(s.bent)).append(", walk on to ").append(xyz(s.wayTo)).append(", your ").append(s.bent.size()).append(" block(s) put back behind you: ~")
             .append(Math.round(dig + walk + back)).append(" s (dig ~").append(Math.round(dig * 10) / 10.0).append(" s, walk ~").append(Math.round(walk)).append(" s, put back ~").append(Math.round(back)).append(" s); the cost to the rule: ")
             .append(r == null || r.why == null ? "its cells open for those seconds" : "\"" + r.why + "\" open for those seconds").append('\n');
            done.addAll(s.bent.keySet());
        }
        List<Refusal> ruled = s.refused.values().stream().filter(r -> "referee".equals(r.kind) && !done.contains(r.cell) && r.cell.distSqr(me) <= 3 * 3).toList();
        if (!ruled.isEmpty()) { double dig = 0; for (Refusal r : ruled) dig += digS(g, lv, r.cell);
            o.append("- bend_rule ").append(xyz(ruled.get(0).cell)).append(": overrule the referee once on the ").append(ruled.size()).append(" cell(s) round you it ruled (\"").append(ruled.get(0).why).append("\")").append(s.noneTo == null ? "" : ", your walk to " + xyz(s.noneTo) + " planned again through them, your own blocks put back behind you").append(": at most ~").append(Math.round(dig)).append(" s of digging; the cost to the rule: two of your systems may undo each other there again\n");
            for (Refusal r : ruled) done.add(r.cell); }
        for (Refusal r : s.refused.values()) if (!done.contains(r.cell) && bends(r.kind) && r.cell.distSqr(me) <= 8 * 8)
            if ("litter".equals(r.kind)) o.append("- bend_rule ").append(xyz(r.cell)).append(": let your own block go in there once against your litter rule (\"").append(r.why).append("\"), your place_at after it; nothing dug\n");
            else o.append("- bend_rule ").append(xyz(r.cell)).append(": dig the ").append(r.block.isEmpty() ? "block" : r.block).append(" there once against your ").append(r.kind).append(" rule (\"").append(r.why).append("\"): ~")
             .append(Math.round(digS(g, lv, r.cell) * 10) / 10.0).append(" s; it stays open unless you put it back (place_at)\n");
        return o.toString();
    }

    static final Pattern XYZ = Pattern.compile("(-?\\d+)[ ,_]+(-?\\d+)[ ,_]+(-?\\d+)");
    /** The step bend_rule x y z: his head's decision to bend his own rule there once (a cell of YOUR WAYS OUT). The cells' permit for a minute, each used up by its dig; the bent way's walk queued again (its block put back behind him by WorkGoal.bendWay), or a lone cell's dig. */
    public static String bend(ClaudeEntity g, Skills.Step step) {
        Matcher m = XYZ.matcher(step.target()); if (!m.find()) return "failed: bend_rule takes the x y z of a way out your own rules refused (YOUR WAYS OUT)";
        BlockPos p = new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        State s = st(g); int now = g.tickCount; Refusal r = s.refused.get(p); if (r != null && now - r.last > KEEP) r = null;
        Contest fight = s.contests.get(p); String side = step.target().toLowerCase().replaceAll(".*-?\\d+[ ,_]+-?\\d+[ ,_]+-?\\d+", "").trim();
        if (fight != null && now - fight.last <= CONTEST_KEEP && (side.startsWith("fill") || side.startsWith("open") || side.startsWith("dug"))) { // a fight between two of his systems: one yields there for a while, his head's call
            boolean solid = side.startsWith("fill"); String won = solid ? fight.fillBy : fight.digBy, lost = solid ? fight.digBy : fight.fillBy;
            String why = "his head's decision on " + xyz(p) + ": " + won + " keeps it " + (solid ? "filled" : "open") + ", " + lost + " yields there for " + YIELD / 1200 + " min (" + fight.n + " rounds of the two undoing each other)";
            Gate.rule(g, p, solid, why, YIELD); s.contests.remove(p); if (s.decided.size() > 64) s.decided.clear(); s.decided.put(p.immutable(), now + YIELD);
            int dropped = 0; for (var it = g.tasks.iterator(); it.hasNext();) { Task t = it.next(); if (solid ? t instanceof Task.Break br && br.pos().equals(p) : t instanceof Task.Place pl && pl.pos().equals(p)) { it.remove(); dropped++; } }
            ClaudeMod.LOGGER.info("[Claude stuck] {}; {} queued job(s) of {} there dropped (Stuck.bend)", why, dropped, lost);
            return "deciding the fight over " + xyz(p) + ": " + won + " keeps it " + (solid ? "filled" : "open") + ", " + lost + " yields there for " + YIELD / 1200 + " min";
        }
        boolean ofWay = now - s.wayTick <= KEEP && s.bent.containsKey(p);
        if (r == null && !ofWay) { ClaudeMod.LOGGER.info("[Claude stuck] bend_rule {}: no rule of his refused that cell in the last 3 min: nothing to bend (Stuck.bend)", xyz(p)); return "failed: bend_rule " + xyz(p) + ": no rule of mine refused that cell in the last 3 min, nothing to bend there"; }
        boolean ruled = !ofWay && r != null && "referee".equals(r.kind); // (a referee's ruling seals the cells it ruled round him: a ruled cell is never planned through, so the ruling on all of them is overruled, and his walk with no way goes again, planned through them)
        Set<BlockPos> cells = ofWay ? s.bent.keySet() : ruled ? new java.util.HashSet<>(s.refused.values().stream().filter(x -> "referee".equals(x.kind) && now - x.last <= KEEP && x.cell.distSqr(me(g)) <= 3 * 3).map(x -> x.cell).toList()) : Set.of(p);
        if (ruled) cells.add(p);
        for (BlockPos q : cells) { Refusal rq = s.refused.get(q); if (rq != null && rq.kind != null && !bends(rq.kind)) { ClaudeMod.LOGGER.info("[Claude stuck] bend_rule {}: the {} rule at {} never bends (Stuck.bend)", xyz(p), rq.kind, xyz(q)); return "failed: bend_rule " + xyz(p) + ": the " + rq.kind + " rule at " + xyz(q) + " never bends (" + (Consent.hazard(rq.kind) ? "a hazard: my life" : "their build") + ")"; } }
        for (BlockPos q : cells) { s.permit.put(q.immutable(), now + PERMIT); if (ruled) Gate.unrule(g, q); }
        s.bendGame = g.level().getGameTime();
        s.permitWhy = "his head's decision (bend_rule " + xyz(p) + ")";
        com.claudemod.entity.nav.ActionPath.forget(g); // (plans from before the decision: asked afresh)
        for (Task t : s.wayTasks) { if (t instanceof Task.GoTo go) g.attempts.forget(Attempts.Kind.WALK, go.pos()); else if (t instanceof Task.Break br) g.attempts.forget(Attempts.Kind.BREAK, br.pos()); } // (his failure memory's "nothing changed since" for the way's legs: his decision is the change; the replayed way's legs were skipped as failed 0 s ago, stage 2330)
        if (s.wayTo != null) g.attempts.forget(Attempts.Kind.WALK, s.wayTo);
        if (ofWay && me(g).equals(s.wayFrom) && !s.wayTasks.isEmpty()) { // the very way he was shown and priced, its put-backs in it (a walk planned again took the roof, then another wall: digs the bend didn't cover, refused again; stage 2330)
            for (int i = s.wayTasks.size() - 1; i >= 0; i--) { Task t = s.wayTasks.get(i); g.tasks.addFirst(t); com.claudemod.entity.ClaudeEntity.ORIGIN.put(t, t instanceof Task.Place pl && s.bent.containsKey(pl.pos()) ? (PitGuard.isCap(g, pl.pos()) ? "PitGuard.resume" : "ClaudeLife.nookCutsBack") : "WorkGoal.bendWay"); } }
        else if (ofWay) g.tasks.addFirst(new Task.GoTo(s.wayTo, s.within)); // (moved off its start since: the walk again, planned from here, the permit on those cells)
        else if (ruled && s.noneTo != null && now - s.noneTick <= KEEP) { g.attempts.forget(Attempts.Kind.WALK, s.noneTo); g.tasks.addFirst(new Task.GoTo(s.noneTo, 1.0)); } // (the walk the rulings left with no way: planned again through the cells, his builds patched back by the bent way)
        else if (!"litter".equals(r.kind)) g.tasks.addFirst(new Task.Break(p.immutable())); // (a litter refusal refused a placement: the bend lets that block in, his place_at after it; it dug the cell, live 06:33:20 12-13 at 829,66,-28, his highway's wall, and the highway filled it back: a fight; stage 2327)
        String what = ofWay ? "the way to " + xyz(s.wayTo) + " through " + bentText(s.bent) + ", my block(s) put back behind me" : ruled ? "the referee's ruling on " + cells.size() + " cell(s) round me overruled once" + (s.noneTo != null && now - s.noneTick <= KEEP ? ", the walk to " + xyz(s.noneTo) + " again through them" : "") : "litter".equals(r.kind) ? "a block of mine may go in at " + xyz(p) + " once (place_at)" : "the " + (r.block.isEmpty() ? "block" : r.block) + " at " + xyz(p) + " dug once";
        ClaudeMod.LOGGER.info("[Claude stuck] his head's decision: his own {} rule bent once at {} ({}; refused {} time(s){}): {} (Stuck.bend)", r == null || r.kind == null ? "build" : r.kind, cells.stream().map(Stuck::xyz).toList(), r == null || r.why == null ? "his build" : r.why, r == null ? 0 : r.n, r == null || r.at == null ? "" : " at " + r.at, what);
        return "bending my own rule once: " + what;
    }

    /** Consent.theirWord / Gate: his head's decision covers this cell now (null: no). */
    public static String permit(ClaudeEntity g, BlockPos cell) {
        State s = STATES.get(g.getUUID()); if (s == null || s.permit.isEmpty()) return null;
        Integer until = s.permit.get(cell); if (until == null) return null;
        if (g.tickCount > until) { s.permit.remove(cell); ClaudeMod.LOGGER.info("[Claude stuck] his head's bend at {} ran out unused ({} s) (Stuck.permit)", xyz(cell), PERMIT / 20); return null; }
        return s.permitWhy;
    }
    /** Consent.broke: the block is out; a bend for it is used up. */
    public static void used(ClaudeEntity g, BlockPos pos) {
        State s = STATES.get(g.getUUID()); if (s == null || s.permit.remove(pos) == null) return;
        ClaudeMod.LOGGER.info("[Claude stuck] {}: taken on his head's decision, used up ({} left) (Stuck.used)", xyz(pos), s.permit.size());
    }
}
