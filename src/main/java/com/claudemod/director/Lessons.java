package com.claudemod.director;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.neoforged.fml.loading.FMLPaths;

/**
 * What his think-throughs taught him, kept by how they turned out. A block (a step that failed twice the same way) he thought
 * through puts the way he came up with on trial: its steps all run with no failure and it worked, a step of it fails and it didn't.
 * A way that has worked more often than not is handed to his everyday planner the next time the same block comes up (no think
 * needed); the ways that failed are told to the next think. One line a block in config/claude/lessons.jsonl, outside any world:
 * his in every world, and the record of which of his own solutions hold up (the ones worth building in).
 */
public final class Lessons {
    private Lessons() {}
    static final class Lesson { String key, blocked, why, steps, model, lastFail = ""; int worked, failed; long wonAt; }
    static final class Trial { String key, last; boolean reached; String fail; }
    private static Map<String, Lesson> all;
    private static final Map<UUID, Trial> trials = new java.util.HashMap<>();

    static String say(String s) { return s.replace(" -> failed: ", ": "); } // (for his log: a line with "-> failed" in it is filed as a failed skill)
    static Path file() { return FMLPaths.CONFIGDIR.get().resolve("claude").resolve("lessons.jsonl"); }
    /** The block without its counts: the step and why it failed ("... (2 times in 8 s)" and every number left out). */
    public static String key(String blocked) { return blocked.replaceAll(" \\(\\d+ times in \\d+ s\\)$", "").replaceAll("-?\\d+", "#"); }

    private static Map<String, Lesson> all() {
        if (all != null) return all;
        all = new LinkedHashMap<>();
        try { if (Files.exists(file())) for (String ln : Files.readAllLines(file())) { if (ln.isBlank()) continue; JsonObject o = JsonParser.parseString(ln).getAsJsonObject(); Lesson l = new Lesson();
                l.key = o.get("key").getAsString(); l.blocked = o.get("blocked").getAsString(); l.why = o.get("why").getAsString(); l.steps = o.get("steps").getAsString(); l.model = o.get("model").getAsString(); l.lastFail = o.get("lastFail").getAsString(); l.worked = o.get("worked").getAsInt(); l.failed = o.get("failed").getAsInt(); all.put(l.key, l); }
        } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude learn] his lessons file couldn't be read ({}): starting with what loaded, {} (Lessons.all)", e.toString(), all.size()); }
        return all;
    }
    private static void save() {
        StringBuilder sb = new StringBuilder();
        for (Lesson l : all().values()) { JsonObject o = new JsonObject(); o.addProperty("key", l.key); o.addProperty("blocked", l.blocked); o.addProperty("why", l.why); o.addProperty("steps", l.steps); o.addProperty("model", l.model); o.addProperty("worked", l.worked); o.addProperty("failed", l.failed); o.addProperty("lastFail", l.lastFail); sb.append(o).append("\n"); }
        try { Files.createDirectories(file().getParent()); Files.writeString(file(), sb.toString()); } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude learn] his lessons couldn't be written to {}: {} (Lessons.save)", file(), e.toString()); }
    }

    /** A plan for a block landed (a think's, or a known way taken again): on trial, n steps to run. A think's way replaces a way that has failed more than it worked. */
    public static void onTrial(UUID who, String blocked, String why, String steps, String model, int n, boolean fromThink) {
        String k = key(blocked); Lesson l = all().get(k);
        if (fromThink && (l == null || l.failed >= l.worked)) { boolean fresh = l == null; if (fresh) { l = new Lesson(); l.key = k; all().put(k, l); } else if (!steps.equals(l.steps)) { l.worked = 0; l.failed = 0; } l.blocked = blocked; l.why = why; l.steps = steps; l.model = model; save(); }
        Trial t = new Trial(); t.key = k; t.last = steps.substring(steps.contains("; ") ? steps.lastIndexOf("; ") + 2 : 0).replaceAll(" x[0-9]+$", "").trim(); trials.put(who, t); // (the way's own last step: what it was for)
        ClaudeMod.LOGGER.info("[Claude learn] on trial for \"{}\": {} ({} step(s); {}) (Lessons.onTrial)", say(k), steps, n, fromThink ? "thought through just now" : "a way that worked before");
    }
    /** Each plan step's result while a way is on trial. */
    public static void stepRan(UUID who, String step, String result) {
        Trial t = trials.get(who); if (t == null || result == null) return;
        if (result.startsWith("failed") && !result.contains("it's night") && !result.contains("it's day,")) { if (t.fail == null) t.fail = step + " -> " + result; } else if (step.equals(t.last)) t.reached = true; // (its own last step got its turn: the steps a step breaks into are not the way's steps; live 15:24 12-04 four of those counted as the four, "worked" with the arrows never crafted)
    }
    /** The next plan is asked for: the way on trial is judged. Worked: its last step got its turn and nothing failed. Failed: a step did. Cut short before its last step (an order, a danger, a replan): no verdict. */
    public static void judge(UUID who) {
        Trial t = trials.remove(who); if (t == null) return; Lesson l = all().get(t.key); if (l == null) return;
        if (t.fail != null) { l.failed++; l.lastFail = t.fail; } else if (t.reached) { l.worked++; l.wonAt = System.currentTimeMillis(); } else { ClaudeMod.LOGGER.info("[Claude learn] the way on trial for \"{}\" was cut short (its last step, {}, never ran): no verdict (Lessons.judge)", say(t.key), t.last); return; }
        save();
        ClaudeMod.LOGGER.info("[Claude learn] the way for \"{}\" {}: worked {} time(s), failed {} ({}) (Lessons.judge)", say(t.key), t.fail != null ? "did not work (" + say(t.fail) + ")" : "worked", l.worked, l.failed, l.steps);
    }
    /** The same block again within 10 minutes of a way "working" for it: it did not hold, the win is taken back. */
    public static void cameBack(String blocked) {
        Lesson l = all().get(key(blocked)); if (l == null || l.wonAt == 0 || System.currentTimeMillis() - l.wonAt > 600_000L) return;
        l.wonAt = 0; l.worked = Math.max(0, l.worked - 1); l.failed++; l.lastFail = "the same block came back within minutes of it"; save();
        ClaudeMod.LOGGER.info("[Claude learn] \"{}\" is back within minutes of the way that \"worked\": it did not hold, the win is taken back (worked {}, failed {}) (Lessons.cameBack)", say(l.key), l.worked, l.failed);
    }
    /** A way that has worked for this block more often than it failed: {why, steps, worked}; null with none. */
    public static String[] worked(String blocked) { Lesson l = all().get(key(blocked)); return l == null || l.worked <= l.failed ? null : new String[] {l.why, l.steps, String.valueOf(l.worked)}; }
    /** The way tried for this block that failed more than it worked, for the next think: "steps (failed: why)"; null with none. */
    public static String failedWay(String blocked) { Lesson l = all().get(key(blocked)); return l == null || l.failed == 0 || l.worked > l.failed ? null : l.steps + " (failed " + l.failed + " time(s), last: " + l.lastFail + ")"; }
    /** (tests) Memory and file emptied; reload: memory dropped, read from the file again as at a relaunch. */
    public static void clearTest() { all = new LinkedHashMap<>(); trials.clear(); try { Files.deleteIfExists(file()); } catch (Exception e) { /* nothing to delete */ } }
    public static void reloadTest() { all = null; }
}
