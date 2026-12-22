package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Watchdog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * One job of his, from the call to its real end. A skill's own line says how it began ("spotted 3 logs, going to mine 3"); nothing knew when the work was
 * over, that all three digs had failed, or that something else had wiped it, and a wiped job was reported as finished (audit finding 5; live 11-04 01:13:52).
 * Here: what was asked, whose idea it was, what its steps said, which parts did not do what they were for and why, what stopped it, what his pack gained.
 * Facts only: whether that is what was wanted is his head's to say. Kept on him (ClaudeEntity.jobs), the last ones for looking back.
 */
public final class Job {
    public final int id, began; public final String what; public final boolean asked;
    public final List<String> said = new ArrayList<>();
    private final Map<Item, Integer> pack; private final Map<String, Integer> missed = new LinkedHashMap<>();
    private String why0; private boolean starting = true, keeps; private int parts;
    public String cut = ""; public int ended = -1; public String result = "";
    /** What it looked like taking when it began, in seconds (0: nobody priced it); the mind's own notes on it. */
    public double price; boolean lateSaid; private boolean fresh; /** A walk's end, and what stands in it when it isn't a spot to stand on. */
    BlockPos to; String beside = ""; double within = 0.8;
    private String twice; /** What its steps said since it last got anywhere, and how often. */ final Map<String, Integer> lines = new java.util.HashMap<>(); private final Map<String, Integer> fails = new java.util.HashMap<>(); private final java.util.Set<String> did = new java.util.HashSet<>();

    private static final String SAME = "Your pack is as it was.";

    private Job(ClaudeEntity g, int id, String what, boolean asked) { this.id = id; this.what = what; this.asked = asked; began = g.tickCount; pack = pack(g); }

    /** The job he's on, or null. */
    public static Job on(ClaudeEntity g) { Job j = g.jobs.peekLast(); return j == null || j.ended >= 0 ? null : j; }
    public static Job last(ClaudeEntity g) { return g.jobs.peekLast(); }

    /** A job begins; one still open is over: this took its place. */
    public static Job start(ClaudeEntity g, String what, boolean asked) {
        over(g, "set aside for " + what);
        Job j = new Job(g, g.jobs.isEmpty() ? 1 : g.jobs.peekLast().id + 1, what, asked);
        g.jobs.addLast(j); while (g.jobs.size() > 24) g.jobs.removeFirst();
        return j;
    }
    /** A step of it was called and said this. From here a wipe of his queue is a wipe of the job (a step clearing the way for its own work isn't). */
    public static void said(ClaudeEntity g, String line) { Job j = on(g); if (j == null) return; j.starting = false; if (j.said.isEmpty() || !j.said.get(j.said.size() - 1).equals(line)) j.said.add(line); if (j.said.size() > 8) j.said.remove(0);
        if (j.lines.merge(line, 1, Integer::sum) == 3) j.twice = "a step of it has said the same three times over, with nothing gained in between: \"" + line + "\""; }

    /** WorkGoal: a part begins (why: the last part's exit line, still standing) ... */
    public static void partStarted(ClaudeEntity g, String why) { Job j = on(g); if (j != null) j.why0 = why; }
    /** ... and ends. One that did what it was for is counted; one that did not is kept with its why. */
    public static void partEnded(ClaudeEntity g, Task t, String why) {
        Job j = on(g); if (j == null || g.tasks.contains(t) || g.coverTasks().stream().anyMatch(x -> x == t)) return; // (put back by itself: not its end. His cover is the body's own)
        Boolean ok = Watchdog.achieved(g, t); if (why == j.why0) why = null; // (the part before it left that line)
        if (why != null) why = why.replaceFirst("^NO_PATH ", "").replaceFirst("no way with every planner \\((NO|MAY)_DIG, (\\d+) blocks on him\\)", "no way found there on foot, digging: $1, with $2 block(s) on you to put down").replace("digging: NO,", "not digging,").replace("digging: MAY,", "digging allowed,");
        j.parts++;
        if (!Boolean.TRUE.equals(ok) && (ok != null || why != null)) { String part = say(g, t), w = why == null ? "no reason given" : why; j.missed.merge(part + ": " + w, 1, Integer::sum); if (j.fails.merge(part, 1, Integer::sum) == 2) j.twice = part + " has now failed twice, the last time: " + w; }
        else if (!(t instanceof Task.GoTo) && !(t instanceof Task.Pickup) && j.did.add(say(g, t))) j.fresh = true; // (a walk's headway is the ground under him, a pickup's is his pack)
    }
    /** A part got done since the last look that this job had not done before (the same block dug twice is no headway). */
    boolean fresh() { boolean f = fresh; fresh = false; return f; }
    /** A part that has now failed twice (whatever the words: the second is often "failed a moment ago"), told once. */
    String twice() { String t = twice; twice = null; return t; }
    /** What went wrong in it so far, for a job still running. */
    String sofar() { return missed.isEmpty() ? "" : " So far " + missed.values().stream().mapToInt(x -> x).sum() + " of " + parts + " parts missed, the last: " + List.copyOf(missed.keySet()).get(missed.size() - 1) + "."; }
    private int held = -1, dry; private com.claudemod.entity.life.Skills.Step step;
    /** The step of this job his hands are on (null: it has none, or none yet; the one before it was another job's). */
    public static com.claudemod.entity.life.Skills.Step step(ClaudeEntity g) { Job j = on(g); return j == null ? null : j.step; }
    public static void step(ClaudeEntity g, com.claudemod.entity.life.Skills.Step st) { Job j = on(g); if (j != null) j.step = st; }
    /** A collect digs what is in sight and ends: short of its own count it goes on, like a player asked for a stack, until two goes in a row gain nothing (18 calls for one stack of netherrack, 21:50 12-21). */
    public static com.claudemod.entity.life.Skills.Step more(ClaudeEntity g, int has) {
        Job j = on(g); var st = step(g); if (j == null || has < 0 || !j.cut.isEmpty() || has >= st.count() || j.said.isEmpty() || j.said.get(j.said.size() - 1).startsWith("failed")) return null;
        j.dry = has > j.held ? 0 : j.dry + 1; j.held = has; return j.dry >= 2 ? null : st;
    }
    /** The walk this job is, while he isn't there yet: his body's run or cover puts its steps down, never the walk (rr-audit 00:39:04 and 00:40:04 12-22: a run from a zombie ended his `go` to the guild twice, 1729 blocks left both times; stage 2945). Null: it is no walk, or he's there. */
    public static Task.GoTo walk(ClaudeEntity g) { Job j = on(g); return j == null || j.to == null || !j.cut.isEmpty() || Math.sqrt(j.to.distSqr(g.blockPosition())) <= j.within ? null : new Task.GoTo(j.to, j.within); }
    /** Something wiped his work (not the job's own first step). It is over once his hands are empty, and the end says this. */
    public static void cut(ClaudeEntity g, String why) { Job j = on(g); if (j != null && !j.starting && j.cut.isEmpty()) j.cut = why; }
    /** The part in hand was taken off him. Put back or with other work queued it is a detour; with nothing left behind it, the job was wiped (its last walk is in hand, not in the queue: stage 2976). */
    public static void dropped(ClaudeEntity g, Task t) {
        Job j = on(g); if (j == null) return; boolean own = j.keeps; j.keeps = false;
        if (own || t == null || t instanceof Task.Wait || !g.tasks.isEmpty() || Boolean.TRUE.equals(Watchdog.achieved(g, t)) || g.coverTasks().stream().anyMatch(x -> x == t)) return;
        cut(g, "something of your own dropped " + say(g, t) + " before it was done");
    }
    /** The next drop is the job's own doing (an exact walk held short of a cell someone stepped onto). */
    public static void keeps(ClaudeEntity g) { Job j = on(g); if (j != null) j.keeps = true; }
    /** Stopped or replaced: over now. */
    public static void over(ClaudeEntity g, String why) { Job j = on(g); if (j == null) return; if (j.cut.isEmpty()) j.cut = why; close(g); }

    /** Nothing of it is left to do: its end, written down. Null when he was on none. */
    public static Job close(ClaudeEntity g) {
        Job j = on(g); if (j == null) return null;
        j.ended = g.tickCount; j.result = j.tell(g);
        ClaudeMod.LOGGER.info("[Claude job] {} {}: {}", j.id, j.what, j.result);
        return j;
    }
    /** How the jobs since that tick really ended, oldest first ("" when each of them went through clean). */
    public static String trouble(ClaudeEntity g, int since) {
        List<String> out = new ArrayList<>();
        for (Job j : g.jobs) if (j.began >= since && j.ended >= 0 && j.trouble()) out.add(j.what + ": " + j.result);
        return String.join(" | ", out);
    }
    /** Cut off, or parts that failed and nothing in his pack to show for it (one walk short of a job that went well is no trouble). */
    public boolean trouble() { return !cut.isEmpty() || !missed.isEmpty() && result.endsWith(SAME); }

    private String tell(ClaudeEntity g) {
        StringBuilder b = new StringBuilder(cut.isEmpty() ? "over after " : "stopped before its end, after ").append(secs(ended - began)).append(cut.isEmpty() ? "." : ": " + cut + ".");
        if (to != null) { double d = Math.sqrt(to.distSqr(g.blockPosition())); b.append(d < 1 ? " You're there." : " You're " + (d < 10 ? String.format(java.util.Locale.ROOT, "%.1f", d) : "" + (int) d) + " blocks from it" + (!beside.isEmpty() && d <= 4 ? ", beside the " + beside + " that fills that spot" : "") + "."); }
        if (!missed.isEmpty()) {
            int n = missed.values().stream().mapToInt(x -> x).sum(), i = 0; b.append(" ").append(n).append(" of ").append(parts).append(" parts did not do what they were for: ");
            for (var e : missed.entrySet()) { if (i == 4) { b.append("; and ").append(missed.size() - 4).append(" more"); break; } b.append(i++ == 0 ? "" : "; ").append(e.getKey()).append(e.getValue() > 1 ? " (" + e.getValue() + " times)" : ""); }
            b.append(".");
        }
        return b.append(" ").append(gained(g)).toString();
    }
    /** What his pack gained and lost since it began. */
    private String gained(ClaudeEntity g) {
        Map<Item, Integer> now = pack(g); List<String> up = new ArrayList<>(), down = new ArrayList<>(); var all = new java.util.LinkedHashSet<>(now.keySet()); all.addAll(pack.keySet());
        for (Item i : all) { int d = now.getOrDefault(i, 0) - pack.getOrDefault(i, 0); if (d > 0) up.add(d + " " + id(i)); else if (d < 0) down.add(-d + " " + id(i)); }
        return up.isEmpty() && down.isEmpty() ? SAME : (up.isEmpty() ? "" : "Got " + String.join(", ", up) + ".") + (down.isEmpty() ? "" : (up.isEmpty() ? "" : " ") + "Gone from your pack: " + String.join(", ", down) + ".");
    }
    static Map<Item, Integer> pack(ClaudeEntity g) {
        Map<Item, Integer> m = new LinkedHashMap<>(); var inv = g.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { var s = inv.getItem(i); if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum); }
        return m;
    }
    static String id(Item i) { var k = BuiltInRegistries.ITEM.getKey(i); return k.getNamespace().equals("minecraft") ? k.getPath() : k.toString(); }
    static String secs(int ticks) { return ticks < 200 ? String.format(java.util.Locale.ROOT, "%.1f s", ticks / 20.0) : ticks / 20 + " s"; }
    static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    /** A part of his work in words. */
    public static String say(ClaudeEntity g, Task t) {
        return switch (t) {
            case null -> "nothing";
            case Task.GoTo x -> "the walk to " + xyz(x.pos());
            case Task.Break x -> "the dig at " + xyz(x.pos());
            case Task.Place x -> "the " + id(x.item()) + " to go down at " + xyz(x.pos());
            case Task.Attack x -> { var e = ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(x.target()); yield "the fight with " + (e == null ? "one that's gone now" : "the " + e.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT)); }
            case Task.Pickup x -> "picking up what lies there";
            default -> { BlockPos p = Watchdog.target(t); yield t.getClass().getSimpleName().replaceAll("(?<=[a-z])(?=[A-Z])", " ").toLowerCase(java.util.Locale.ROOT) + (p == null ? "" : " at " + xyz(p)); }
        };
    }
}
