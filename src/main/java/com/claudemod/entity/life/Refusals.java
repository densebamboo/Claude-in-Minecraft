package com.claudemod.entity.life;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

/**
 * What the game said back when he used or placed a thing: a message on his action bar or in chat during his own click (a bed's
 * "You may not rest now", or a pack's lock: an era, a stage, a quest not done). Kept per item for this world, so a lock he has met
 * is known before the next try, by his planner and by look_up. Read off the click itself, never off any one pack's scripts: every
 * gate that tells the player why reads the same way (the user 12-20: era locks "learned from the game's refusals ... never from
 * one pack's scripts"). Kept in world/claude/game-answers.tsv (a pack's locks are this world's), the newest per item and words.
 */
public final class Refusals {
    private Refusals() {}

    static final class Said { final String item, what, text; int n; long last; Said(String item, String what, String text) { this.item = item; this.what = what; this.text = text; } }
    private static final Map<String, Said> BY = new LinkedHashMap<>(); private static Object forServer;

    private static Path file(ClaudeEntity g) { return g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("game-answers.tsv"); }
    private static void load(ClaudeEntity g) {
        if (forServer == g.getServer()) return; forServer = g.getServer(); BY.clear();
        try { Path f = file(g); if (Files.exists(f)) for (String l : Files.readAllLines(f, StandardCharsets.UTF_8)) { String[] p = l.split("\t"); if (p.length >= 4) { Said s = BY.computeIfAbsent(p[0] + "\t" + p[2], k -> new Said(p[0], p[1], p[2])); s.n++; s.last = Long.parseLong(p[3]); } } }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude refusal] couldn't read the game's past answers: {} (Refusals.load)", e.toString()); }
    }

    /** The game told him this while he clicked (ClaudeEntity.heard, his click in hand): what he held, what the click was, its words. */
    public static void onClick(ClaudeEntity g, String subject, String what, String text) {
        if (g.getServer() == null || text == null || text.isBlank()) return; load(g);
        String item = subject == null ? "his hand" : subject, w = what == null ? "a click" : what; Said s = BY.computeIfAbsent(item + "\t" + text, k -> new Said(item, w, text)); s.n++; s.last = g.level().getGameTime();
        ClaudeMod.LOGGER.info("[Claude refusal] the game said \"{}\" to his click ({}: {}; {} time(s) now) (Refusals.onClick)", text, item, w, s.n);
        try { Path f = file(g); Files.createDirectories(f.getParent()); Files.writeString(f, item + "\t" + w + "\t" + text.replace('\t', ' ').replace('\n', ' ') + "\t" + s.last + "\n", StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND); }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude refusal] couldn't keep it: {} (Refusals.onClick)", e.toString()); }
    }
    /** What the game has said to his uses of this item ("" when nothing), for its card. */
    public static String line(ClaudeEntity g, Item item) {
        if (g.getServer() == null) return ""; load(g); String id = com.claudemod.director.Knowledge.id(item); List<String> out = new ArrayList<>();
        for (Said s : BY.values()) if (s.item.equals(id)) out.add("\"" + s.text + "\" (" + s.what + ", " + s.n + " time" + (s.n == 1 ? "" : "s") + ")");
        return out.isEmpty() ? "" : "The game's answer when you used it here: " + String.join("; ", out) + ".";
    }
    /** For his planner: the game's latest answers to his clicks, per item (a lock a pack puts on a thing reads like these). "" when none. */
    public static String describe(ClaudeEntity g) {
        if (g.getServer() == null) return ""; load(g); if (BY.isEmpty()) return "";
        List<Said> all = new ArrayList<>(BY.values()); all.sort((a, b) -> Long.compare(b.last, a.last));
        StringBuilder sb = new StringBuilder("THE GAME'S ANSWERS TO YOUR CLICKS (what it said when you used or placed a thing; a pack's lock reads like these, and holds till what it names is done): ");
        for (int i = 0; i < Math.min(6, all.size()); i++) { Said s = all.get(i); sb.append(i == 0 ? "" : "; ").append(s.item).append(", ").append(s.what).append(": \"").append(s.text).append("\" x").append(s.n); }
        return sb.append("\n").toString();
    }
    /** (tests) forget them in memory (the file stays). */
    public static void forgetForTest() { BY.clear(); forServer = null; }
}
