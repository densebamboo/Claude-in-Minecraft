package com.claudemod.director;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.loading.FMLPaths;

/**
 * What his think-throughs taught him, kept by how they turned out. A block (a step that failed twice the same way) he thought
 * through puts the way he came up with on trial, and the trial asks one thing: did he get what he was blocked on? An item he was
 * blocked on (collect black_wool, obtain black_bed) counts when more of it is in his pack; anything else when the blocked step
 * itself next ends without failing. A trial stays open up to 10 minutes past its own plan, so a chain of thinks below it (no wool
 * for the bed: think the wool through) gets the credit when the need is met, and the win keeps the steps that actually ran, not the
 * ones first written down, with coordinates left out (his lessons go into every world). A failing step, or the block back, with the
 * need not met: it didn't work. A way that has worked more often than not is handed to his everyday planner the next time the same
 * block comes up (no think needed); the ways that failed are told to the next think. One line a block in config/claude/lessons.jsonl,
 * outside any world: the record of which of his own solutions hold up (the ones worth building in).
 */
public final class Lessons {
    private Lessons() {}
    static final class Lesson { String key, blocked, why, steps, model, lastFail = ""; int worked, failed; long wonAt; }
    static final class Trial { String key, way, last, fail, metBy; boolean own = true, reached, met; long at; final java.util.Set<String> aims = new java.util.LinkedHashSet<>(); final Map<Item, Integer> items = new LinkedHashMap<>(); final List<String> ran = new ArrayList<>(); }
    private static Map<String, Lesson> all;
    private static final Map<UUID, List<Trial>> open = new java.util.HashMap<>();
    private static final Map<UUID, String[]> cur = new java.util.HashMap<>(); // the step running now and its latest result: settled when another starts or a plan is asked (a walk's legs are one step)
    private static final long WINDOW = 600_000L;
    private static final java.util.Set<String> MAKES = java.util.Set.of("obtain", "collect", "craft", "smelt", "fish", "fight", "take_from_chest", "pick_up"); // (skills whose target, when it is an item, is had by having it)

    static String say(String s) { return s.replace(" -> failed: ", ": "); } // (for his log: a line with "-> failed" in it is filed as a failed skill)
    static Path file() { return FMLPaths.CONFIGDIR.get().resolve("claude").resolve("lessons.jsonl"); }
    /** The block without its counts: the step and why it failed ("... (2 times in 8 s)" and every number left out). */
    public static String key(String blocked) { return blocked.replaceAll(" \\(\\d+ times in \\d+ s\\)$", "").replaceAll("-?\\d+", "#"); }
    static String name(String step) { return step.replaceAll(" x[0-9]+$", "").trim(); }
    static Item item(String target) { ResourceLocation rl = ResourceLocation.tryParse(target.contains(":") ? target : "minecraft:" + target); return rl != null && BuiltInRegistries.ITEM.containsKey(rl) ? BuiltInRegistries.ITEM.get(rl) : null; }
    static ClaudeEntity entity(UUID who) {
        var sv = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); if (sv == null) return null;
        for (var lv : sv.getAllLevels()) if (lv.getEntity(who) instanceof ClaudeEntity g) return g;
        return null;
    }

    private static boolean unread; // the file is there and couldn't be opened: read again next time, never written over
    private static Map<String, Lesson> all() {
        if (all != null && !unread) return all;
        Map<String, Lesson> had = all == null ? Map.of() : all; all = new LinkedHashMap<>(); int bad = 0; boolean was = unread; unread = false;
        try { if (Files.exists(file())) for (String ln : new String(Files.readAllBytes(file()), java.nio.charset.StandardCharsets.UTF_8).split("\\R")) { if (ln.isBlank()) continue; try { JsonObject o = JsonParser.parseString(ln).getAsJsonObject(); Lesson l = new Lesson();
                l.key = o.get("key").getAsString(); l.blocked = o.get("blocked").getAsString(); l.why = o.get("why").getAsString(); l.steps = o.get("steps").getAsString(); l.model = o.get("model").getAsString(); l.lastFail = o.get("lastFail").getAsString(); l.worked = o.get("worked").getAsInt(); l.failed = o.get("failed").getAsInt(); all.put(l.key, l); } catch (RuntimeException e) { bad++; } }
            if (bad > 0) { Path keep = file().resolveSibling(file().getFileName() + ".bad"); Files.copy(file(), keep, java.nio.file.StandardCopyOption.REPLACE_EXISTING); ClaudeMod.LOGGER.warn("[Claude learn] {} line(s) of his lessons file couldn't be read and are left out, the other {} loaded; the file as it was is kept at {} (Lessons.all)", bad, all.size(), keep); }
        } catch (java.io.IOException e) { unread = true; if (!was) ClaudeMod.LOGGER.warn("[Claude learn] his lessons file couldn't be read ({}): tried again at the next look, and not written over till then (Lessons.all)", e.toString()); }
        all.putAll(had); return all;
    }
    private static void save() {
        StringBuilder sb = new StringBuilder(); Map<String, Lesson> now = all(); if (unread) return;
        for (Lesson l : now.values()) { JsonObject o = new JsonObject(); o.addProperty("key", l.key); o.addProperty("blocked", l.blocked); o.addProperty("why", l.why); o.addProperty("steps", l.steps); o.addProperty("model", l.model); o.addProperty("worked", l.worked); o.addProperty("failed", l.failed); o.addProperty("lastFail", l.lastFail); sb.append(o).append("\n"); }
        try { Files.createDirectories(file().getParent()); Path tmp = file().resolveSibling(file().getFileName() + ".tmp"); Files.writeString(tmp, sb.toString()); Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING); /* (whole, then swapped in) */ } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude learn] his lessons couldn't be written to {}: {} (Lessons.save)", file(), e.toString()); }
    }

    /** A plan for a block landed (a think's, or a known way taken again): on trial till what he was blocked on is had, 10 minutes at most. A think's way replaces a way that has failed more than it worked. */
    public static void onTrial(UUID who, String blocked, String why, String steps, String model, int n, boolean fromThink) {
        String k = key(blocked); Lesson l = all().get(k);
        if (fromThink && (l == null || l.failed >= l.worked)) { boolean fresh = l == null; if (fresh) { l = new Lesson(); l.key = k; all().put(k, l); } else if (!steps.equals(l.steps)) { l.worked = 0; l.failed = 0; } l.blocked = blocked; l.why = why; l.steps = steps; l.model = model; save(); }
        String[] c = cur.remove(who); if (c != null) settle(who, c); // (the step before this plan is the older trials')
        List<Trial> ts = open.computeIfAbsent(who, u -> new ArrayList<>());
        for (Trial o : new ArrayList<>(ts)) if (o.key.equals(k)) { ts.remove(o); close(o, o.fail != null || o.reached ? Boolean.FALSE : null, "the same block came back before what it was for was had"); }
        Trial t = new Trial(); t.key = k; t.way = steps; t.at = System.currentTimeMillis();
        t.last = name(steps.substring(steps.contains("; ") ? steps.lastIndexOf("; ") + 2 : 0)); // (the way's own last step: run clean with the block back, the way didn't hold; never run, it was cut short)
        String bn = name(blocked.contains(" -> ") ? blocked.substring(0, blocked.indexOf(" -> ")) : blocked); String[] bs = bn.split(" ", 2);
        t.aims.add(bn);
        if (bs.length < 2 || item(bs[1]) == null) for (String st : steps.split("; ")) if (name(st).split(" ", 2)[0].equals(bs[0])) t.aims.add(name(st)); // (a target that is no item, "obtain bed": the way's own step of that skill names what it meant, obtain black_bed)
        ClaudeEntity g = entity(who);
        if (g != null) for (String a : t.aims) { String[] p = a.split(" ", 2); Item it = p.length == 2 && MAKES.contains(p[0]) ? item(p[1]) : null; if (it != null) t.items.put(it, g.getInventory().countItem(it)); }
        ts.add(t);
        while (ts.size() > 6) { Trial o = ts.remove(0); close(o, o.fail != null ? Boolean.FALSE : null, "six newer blocks on trial"); }
        ClaudeMod.LOGGER.info("[Claude learn] on trial for \"{}\": {} ({} step(s); {}); it works when {} (Lessons.onTrial)", say(k), steps, n, fromThink ? "thought through just now" : "a way that worked before",
                t.items.isEmpty() ? String.join(" or ", t.aims) + " next ends without failing" : "more " + String.join(" or ", t.items.keySet().stream().map(i -> BuiltInRegistries.ITEM.getKey(i).getPath()).toList()) + " is in his pack");
    }
    /** Each plan step's result while ways are on trial (a step's legs come one by one: the last one is its result). */
    public static void stepRan(UUID who, String step, String result) {
        if (result == null || !open.containsKey(who)) return;
        String[] c = cur.get(who);
        if (c != null && !c[0].equals(step)) settle(who, c);
        cur.put(who, new String[] {step, result});
        gained(who);
    }
    private static void settle(UUID who, String[] c) {
        String step = c[0], res = c[1]; boolean failed = res.startsWith("failed");
        if (failed && (res.contains("it's night") || res.contains("it's day,"))) return; // (the clock's refusal says nothing of the way)
        for (Trial t : open.getOrDefault(who, List.of())) {
            String aim = t.aims.stream().filter(a -> step.equals(a) || step.startsWith(a + " ")).findFirst().orElse(null);
            if (failed) { if ((t.own || aim != null) && t.fail == null) t.fail = step + " -> " + res; continue; } // (past its own plan only the blocked step failing is the way's: the rest is the chain's)
            if (t.ran.isEmpty() || !t.ran.get(t.ran.size() - 1).equals(step)) { t.ran.add(step); if (t.ran.size() > 40) t.ran.remove(0); }
            if (t.own && name(step).equals(t.last)) t.reached = true;
            Item it = aim == null ? null : item(aim.split(" ", 2).length < 2 ? "" : aim.split(" ", 2)[1]);
            if (aim != null && !t.met && (it == null || !t.items.containsKey(it))) { t.met = true; t.metBy = step + " ended without failing (" + (res.length() > 80 ? res.substring(0, 80) + "..." : res) + ")"; } // (an item aim is had by having it, never by a line that says it's coming)
        }
    }
    private static void gained(UUID who) {
        ClaudeEntity g = null;
        for (Trial t : open.getOrDefault(who, List.of())) if (!t.met && !t.items.isEmpty()) {
            if (g == null && (g = entity(who)) == null) return;
            for (var e : t.items.entrySet()) { int now = g.getInventory().countItem(e.getKey()); if (now > e.getValue()) { t.met = true; t.metBy = now + " " + BuiltInRegistries.ITEM.getKey(e.getKey()).getPath() + " in his pack (" + e.getValue() + " when the way began)"; break; } }
        }
    }
    /** The next plan is asked for: each way on trial is looked at. What it was for is had: it worked. Ten minutes on without that: it didn't if a step of it failed, else no verdict (cut short, or the need never came round again). */
    public static void judge(UUID who) {
        List<Trial> ts = open.get(who); if (ts == null) return;
        String[] c = cur.remove(who); if (c != null) settle(who, c);
        gained(who);
        long now = System.currentTimeMillis();
        for (Trial t : new ArrayList<>(ts)) {
            if (t.met) { ts.remove(t); close(t, Boolean.TRUE, t.metBy); }
            else if (now - t.at > WINDOW) { ts.remove(t); close(t, t.fail != null ? Boolean.FALSE : null, "what it was for wasn't had in 10 minutes"); }
            else t.own = false; // (its own plan is over: from here the steps are the chain's, and what it was for decides)
        }
        if (ts.isEmpty()) open.remove(who);
    }
    private static void close(Trial t, Boolean worked, String why) {
        Lesson l = all().get(t.key);
        if (worked == null || l == null) { ClaudeMod.LOGGER.info("[Claude learn] the way on trial for \"{}\" ({}): no verdict, {} (Lessons.judge)", say(t.key), t.way, l == null ? "no lesson of it kept" : why); return; }
        if (worked) { l.worked++; l.wonAt = System.currentTimeMillis(); String r = ranWay(t); if (!r.isEmpty()) l.steps = r; } else { l.failed++; l.lastFail = t.fail != null ? say(t.fail) : why; }
        save();
        ClaudeMod.LOGGER.info("[Claude learn] the way for \"{}\" {}: worked {} time(s), failed {} ({}) (Lessons.judge)", say(t.key), worked ? "worked, " + why : "did not work (" + l.lastFail + ")", l.worked, l.failed, l.steps);
    }
    /** The steps that ran clean while the way was on trial, in the way's own words where it named them, without coordinates. */
    static String ranWay(Trial t) {
        Map<String, String> said = new LinkedHashMap<>(); for (String st : t.way.split("; ")) said.putIfAbsent(name(st), st.trim());
        List<String> r = t.ran.subList(Math.max(0, t.ran.size() - 12), t.ran.size());
        return String.join("; ", r.stream().map(s -> said.getOrDefault(s, s)).toList()).replaceAll("-?\\d+ -?\\d+ -?\\d+", "# # #");
    }
    /** The same block again: a way on trial for it didn't get there (no verdict if it was cut short); a way that "worked" within 10 minutes didn't hold, the win is taken back. */
    public static void cameBack(String blocked) {
        String k = key(blocked);
        for (List<Trial> ts : open.values()) for (Trial o : new ArrayList<>(ts)) if (o.key.equals(k)) { ts.remove(o); close(o, o.fail != null || o.reached ? Boolean.FALSE : null, "the same block came back before what it was for was had"); }
        Lesson l = all().get(k); if (l == null || l.wonAt == 0 || System.currentTimeMillis() - l.wonAt > WINDOW) return;
        l.wonAt = 0; l.worked = Math.max(0, l.worked - 1); l.failed++; l.lastFail = "the same block came back within minutes of it"; save();
        ClaudeMod.LOGGER.info("[Claude learn] \"{}\" is back within minutes of the way that \"worked\": it did not hold, the win is taken back (worked {}, failed {}) (Lessons.cameBack)", say(l.key), l.worked, l.failed);
    }
    /** A way that has worked for this block more often than it failed: {why, steps, worked}; null with none. */
    public static String[] worked(String blocked) { Lesson l = all().get(key(blocked)); return l == null || l.worked <= l.failed ? null : new String[] {l.why, l.steps, String.valueOf(l.worked)}; }
    /** The way tried for this block that failed more than it worked, for the next think: "steps (failed: why)"; null with none. */
    public static String failedWay(String blocked) { Lesson l = all().get(key(blocked)); return l == null || l.failed == 0 || l.worked > l.failed ? null : l.steps + " (failed " + l.failed + " time(s), last: " + l.lastFail + ")"; }
    /** (tests) Memory and file emptied; reload: memory dropped, read from the file again as at a relaunch. */
    public static void clearTest() { all = new LinkedHashMap<>(); unread = false; open.clear(); cur.clear(); try { Files.deleteIfExists(file()); } catch (Exception e) { /* nothing to delete */ } }
    public static void reloadTest() { all = null; unread = false; }
}
