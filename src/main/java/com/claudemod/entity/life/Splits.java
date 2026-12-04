package com.claudemod.entity.life;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

/**
 * His run's clock, kept as a speedrunner keeps splits: the first time he holds each kind of thing, the first time he stands in each
 * dimension, and the dragon's death, each stamped with the world's own play time (its ticks: only time the game ran). One line each
 * in the world folder (claude/splits-<id>.tsv) and in his log, so where a run's hours went is read off a file, not dug out of a
 * month of logs. Nothing here is a list of milestones: whatever he comes to hold is one, another mod's things too.
 */
public final class Splits {
    private Splits() {}

    private static Map<UUID, Set<String>> seen; // (static, lazy: fields added live start null)

    private static Path file(ClaudeEntity g) { return g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("splits-" + g.getUUID() + ".tsv"); }

    /** Play time as a clock: hours, minutes and seconds of the world's own ticks. */
    public static String clock(long ticks) { long s = ticks / 20; return s / 3600 + ":" + String.format("%02d:%02d", s / 60 % 60, s % 60); }

    /** What he has reached as of now: each kind of thing on him, where he is, the dragon dead. */
    static Set<String> now(ClaudeEntity g) {
        Set<String> k = new LinkedHashSet<>();
        k.add("in " + g.level().dimension().location().getPath());
        List<ItemStack> on = new ArrayList<>();
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) on.add(g.inventory.items.getItem(i));
        for (EquipmentSlot sl : EquipmentSlot.values()) on.add(g.getItemBySlot(sl));
        for (ItemStack st : on) if (!st.isEmpty()) k.add(BuiltInRegistries.ITEM.getKey(st.getItem()).toString());
        var end = g.getServer() == null ? null : g.getServer().getLevel(Level.END);
        if (end != null && end.getDragonFight() != null && end.getDragonFight().hasPreviouslyKilledDragon()) k.add("the dragon dead");
        return k;
    }

    /** With his where line, every 10 s: whatever is new since the last look goes on the list. Returns the new ones (for the stage). */
    public static List<String> look(ClaudeEntity g) {
        if (g.getServer() == null) return List.of();
        if (seen == null) seen = new HashMap<>();
        boolean test = com.claudemod.entity.ClaudeSpawner.testing; // (a test run keeps its splits in memory: no file in the test world)
        Set<String> had = seen.get(g.getUUID()); boolean start = false;
        if (had == null) {
            had = new LinkedHashSet<>(); seen.put(g.getUUID(), had);
            try { Path f = file(g); if (!test && Files.exists(f)) for (String s : Files.readAllLines(f, StandardCharsets.UTF_8)) { String[] p = s.split("\t", 4); if (p.length == 4) had.add(p[3].replace(" (had when the clock started)", "")); } }
            catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude split] couldn't read his splits: {}", e.toString()); }
            start = had.isEmpty(); // (no list yet in this world: what he has now was reached before the clock, and says so)
        }
        long ticks = g.getServer().overworld().getGameTime(); List<String> fresh = new ArrayList<>(); StringBuilder out = new StringBuilder();
        for (String k : now(g)) if (had.add(k)) { fresh.add(k); out.append(ticks).append('\t').append(clock(ticks)).append('\t').append(java.time.LocalDateTime.now().withNano(0)).append('\t').append(k).append(start ? " (had when the clock started)" : "").append('\n'); }
        if (fresh.isEmpty()) return fresh;
        if (start) ClaudeMod.LOGGER.info("[Claude split] his run's clock starts at {} of play in this world, {} thing(s) reached before it (Splits.look)", clock(ticks), fresh.size());
        else ClaudeMod.LOGGER.info("[Claude split] {} of play: first {} (Splits.look)", clock(ticks), String.join(", ", fresh));
        if (!test) try { Path f = file(g); Files.createDirectories(f.getParent()); Files.writeString(f, out.toString(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude split] couldn't write his splits: {}", e.toString()); }
        return fresh;
    }

    /** For the stage: his list forgotten. */
    public static void resetTest(ClaudeEntity g) { if (seen != null) seen.remove(g.getUUID()); }
}
