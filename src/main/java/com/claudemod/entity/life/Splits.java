package com.claudemod.entity.life;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

/**
 * His run's clock, kept as a speedrunner keeps splits: the first time he holds each kind of thing, the first time he stands in each
 * dimension, and the dragon run's milestones (MILES: the order, first iron, ... the dragon dead), each stamped with the world's own
 * play time (its ticks: only time the game ran, restarts and closed time left out). A milestone's line carries the run's clock (play
 * since the dragon order), its segment (play since the milestone before it) and the deaths and think-throughs in that segment.
 * Every milestone is read off what really happened (his pockets and chests, where he stands, what he has seen), never his plan's
 * words. One line each in his log and in a record per world outside the world save (config/claude/splits/, like his lessons),
 * which tools-d2d/splits.py reads against the best run and an expert's.
 */
public final class Splits {
    private Splits() {}

    /** The dragon run's milestones in a runner's order; each is a split the first look it holds. */
    record Mile(String name, BiPredicate<ClaudeEntity, ServerLevel> reached) {}
    static final List<Mile> MILES = List.of(
        new Mile("dragon order", (g, l) -> dragonGoal(g)),
        new Mile("first iron", (g, l) -> has(g, s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().startsWith("iron_"))), // (an ingot, or anything made of one)
        new Mile("iron armor done", (g, l) -> { for (EquipmentSlot sl : EquipmentSlot.values()) if (sl.isArmor() && !(g.getItemBySlot(sl).getItem() instanceof ArmorItem a && (a.getMaterial().is(ArmorMaterials.IRON) || a.getMaterial().is(ArmorMaterials.DIAMOND) || a.getMaterial().is(ArmorMaterials.NETHERITE)))) return false; return true; }), // (worn, iron or better in every slot)
        new Mile("diamond pick", (g, l) -> has(g, s -> s.is(Items.DIAMOND_PICKAXE) || s.is(Items.NETHERITE_PICKAXE))),
        new Mile("Nether kit done", (g, l) -> l.dimension() == Level.OVERWORLD && card(g, l, 0) && card(g, l, 2)), // (the run card's kit and Nether prep rows; away, the kit row reads "behind you", no proof)
        new Mile("portal lit", (g, l) -> PortalMap.litPortal(g) || l.dimension() == Level.NETHER),
        new Mile("entered the Nether", (g, l) -> l.dimension() == Level.NETHER),
        new Mile("fortress found", (g, l) -> FortressScout.found(g) != null), // (seen with his own eyes: his scout's find or his atlas)
        new Mile("rods done", (g, l) -> card(g, l, 3)), // (the card's count: on him and banked, powder as half a rod, as many as the eyes still to make need)
        new Mile("pearls done", (g, l) -> card(g, l, 4)),
        new Mile("eyes crafted", (g, l) -> card(g, l, 5)),
        new Mile("stronghold found", (g, l) -> EyeHunt.found(g) != null || StrongholdRoom.known(g) > 0),
        new Mile("end portal lit", (g, l) -> PortalMap.endPortal(g) != null),
        new Mile("entered the End", (g, l) -> l.dimension() == Level.END),
        new Mile("dragon dead", (g, l) -> com.claudemod.director.ClaudeLife.dragonDone(g)));

    /** One bot's record in one world: what he has had, each milestone's tick (-1: reached before the record), the deaths and thinks. */
    static final class Run {
        final Set<String> had = new LinkedHashSet<>(); final Map<String, Long> at = new LinkedHashMap<>();
        final List<Long> deaths = new ArrayList<>(), thinks = new ArrayList<>(), deep = new ArrayList<>(); // (deep: on the think model, not the plan model)
        boolean first = true; boolean[] card; // (card: the run card's done rows, read at most once a look)
    }
    private static Map<UUID, Run> runs; // (static, lazy: fields added live start null)
    private static Run cur; // (the run whose look is underway: card() keeps its rows there)
    public static String lastMile; // (the last milestone's record row: for the stage)

    static boolean dragonGoal(ClaudeEntity g) { return g.playerGoal != null && g.playerGoal.toLowerCase().contains("dragon"); }
    static boolean has(ClaudeEntity g, java.util.function.Predicate<ItemStack> p) {
        for (EquipmentSlot sl : EquipmentSlot.values()) if (p.test(g.getItemBySlot(sl))) return true;
        return g.inventory.count(p) > 0;
    }
    static boolean card(ClaudeEntity g, ServerLevel l, int row) {
        if (!dragonGoal(g)) return false; // (the card is the dragon run's: no order, no rows)
        if (cur.card == null) cur.card = com.claudemod.director.ClaudeLife.dragonRows(g, l);
        return row < cur.card.length && cur.card[row];
    }

    /** The record: config/claude/splits/<world folder>-<his id>.tsv (outside the world save, like his lessons). */
    static Path file(ClaudeEntity g) {
        String world = g.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().replaceAll("[^A-Za-z0-9 ()._-]", "_");
        return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("claude").resolve("splits").resolve(world + "-" + g.getUUID() + ".tsv");
    }
    private static Path oldFile(ClaudeEntity g) { return g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("splits-" + g.getUUID() + ".tsv"); } // (where it was kept before 12-13: in the world save)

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

    static Run run(ClaudeEntity g) {
        if (runs == null) runs = new HashMap<>();
        Run r = runs.get(g.getUUID()); if (r != null) return r;
        r = new Run(); runs.put(g.getUUID(), r);
        if (com.claudemod.entity.ClaudeSpawner.testing) return r; // (a test run keeps its splits in memory: no file for the test world)
        try {
            Path f = file(g), old = oldFile(g);
            if (!Files.exists(f) && Files.exists(old)) { Files.createDirectories(f.getParent()); Files.copy(old, f); ClaudeMod.LOGGER.info("[Claude split] his splits moved out of the world save to {} (Splits.run)", f); }
            if (Files.exists(f)) {
                List<String> lines = Files.readAllLines(f, StandardCharsets.UTF_8); long last = 0, now = g.getServer().overworld().getGameTime();
                for (String s : lines) { String[] p = s.split("\t"); if (p.length >= 4) try { last = Math.max(last, Long.parseLong(p[0])); } catch (NumberFormatException e) {} }
                if (last > now + 20 * 60) { // (a record from further on than this world has run: another world of the same name, made since)
                    Files.move(f, f.resolveSibling(f.getFileName() + ".old"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    ClaudeMod.LOGGER.info("[Claude split] his record there reads {} of play, this world {}: another world's, set aside as .old (Splits.run)", clock(last), clock(now));
                } else for (String s : lines) read(r, s);
            }
        } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude split] couldn't read his splits: {}", e.toString()); }
        return r;
    }
    static void read(Run r, String line) {
        String[] p = line.split("\t"); if (p.length < 4) return;
        long t; try { t = Long.parseLong(p[0]); } catch (NumberFormatException e) { return; }
        String k = p[3].replace(" (had when the clock started)", "");
        if (k.equals("death")) r.deaths.add(t);
        else if (k.startsWith("think ")) { r.thinks.add(t); if (k.startsWith("think deep ")) r.deep.add(t); }
        else if (k.startsWith("M ")) r.at.put(k.substring(2), line.contains("\tbefore the record") ? -1L : t);
        else r.had.add(k);
    }
    private static void write(ClaudeEntity g, String lines) {
        if (com.claudemod.entity.ClaudeSpawner.testing) return;
        try { Path f = file(g); Files.createDirectories(f.getParent()); Files.writeString(f, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude split] couldn't write his splits: {}", e.toString()); }
    }
    private static String row(long ticks, String what) { return ticks + "\t" + clock(ticks) + "\t" + java.time.LocalDateTime.now().withNano(0) + "\t" + what; }

    /** A death ("death") or a think-through (the model it went to; deep: the think model's, not the plan model's), on the record: each milestone's line counts those in its segment. */
    public static void event(ClaudeEntity g, String what, boolean deep) {
        if (g.getServer() == null) return;
        Run r = run(g); long t = g.getServer().overworld().getGameTime();
        if (what.equals("death")) r.deaths.add(t); else { r.thinks.add(t); if (deep) r.deep.add(t); }
        write(g, row(t, what.equals("death") ? "death" : "think " + (deep ? "deep " : "") + what) + "\n");
    }

    /** With his where line, every 10 s: whatever is new since the last look goes on the list, each milestone reached a split. Returns the new ones (for the stage). */
    public static List<String> look(ClaudeEntity g) {
        if (g.getServer() == null || !(g.level() instanceof ServerLevel level)) return List.of();
        Run r = run(g); boolean start = r.first && r.had.isEmpty(); // (no list yet in this world: what he has now was reached before the clock, and says so)
        long ticks = g.getServer().overworld().getGameTime(); List<String> fresh = new ArrayList<>(); StringBuilder out = new StringBuilder();
        for (String k : now(g)) if (r.had.add(k)) { fresh.add(k); out.append(row(ticks, k)).append(start ? " (had when the clock started)" : "").append('\n'); }
        if (!fresh.isEmpty()) {
            if (start) ClaudeMod.LOGGER.info("[Claude split] his run's clock starts at {} of play in this world, {} thing(s) reached before it (Splits.look)", clock(ticks), fresh.size());
            else ClaudeMod.LOGGER.info("[Claude split] {} of play: first {} (Splits.look)", clock(ticks), String.join(", ", fresh));
        }
        boolean pre = r.first && r.at.isEmpty() && ticks > 20 * 60 * 5; // (the first look at a world played before its record had milestones: what holds now holds from before, with no time to it; a new world's first minutes count)
        cur = r; r.card = null;
        try { for (Mile m : MILES) if (!r.at.containsKey(m.name())) { boolean yes; try { yes = m.reached().test(g, level); } catch (RuntimeException e) { yes = false; } if (yes) { fresh.add("M " + m.name()); out.append(mile(r, m.name(), ticks, pre)).append('\n'); } } }
        finally { cur = null; r.card = null; }
        r.first = false;
        if (out.length() > 0) write(g, out.toString());
        return fresh;
    }

    /** A milestone reached at ticks: its line in the log; returns its record row. */
    static String mile(Run r, String name, long ticks, boolean pre) {
        if (pre) { r.at.put(name, -1L); ClaudeMod.LOGGER.info("[Claude split] {}: reached before this world's record (first look at {} of play), no time to it (Splits.look)", name, clock(ticks)); return row(ticks, "M " + name) + "\tbefore the record"; }
        Long order = r.at.get("dragon order"); if (order != null && order < 0) order = null;
        String prev = null; long from = 0; // (the segment runs from the latest milestone with a time to it)
        for (var e : r.at.entrySet()) if (e.getValue() >= from && e.getValue() <= ticks) { prev = e.getKey(); from = e.getValue(); }
        long f0 = from; int deaths = (int) r.deaths.stream().filter(t -> t > f0 && t <= ticks).count(), thinks = (int) r.thinks.stream().filter(t -> t > f0 && t <= ticks).count(), deep = (int) r.deep.stream().filter(t -> t > f0 && t <= ticks).count();
        r.at.put(name, ticks);
        String run = name.equals("dragon order") ? "0:00:00" : order == null ? "-" : ticks >= order ? clock(ticks - order) : "-" + clock(order - ticks), seg = clock(ticks - from);
        ClaudeMod.LOGGER.info("[Claude split] {}: run {}{}, segment {} since {}, {} death(s), {} think-through(s) ({} on the think model) in it; {} of play, wall {} (Splits.look)",
            name, run, name.equals("dragon order") ? " (the run's clock starts)" : order == null ? " (no dragon order yet)" : "", seg, prev == null ? "the world began" : prev, deaths, thinks, deep, clock(ticks), java.time.LocalDateTime.now().withNano(0));
        return lastMile = row(ticks, "M " + name) + "\trun=" + run + "\tseg=" + seg + "\tprev=" + (prev == null ? "-" : prev) + "\tdeaths=" + deaths + "\tthinks=" + thinks + "\tdeep=" + deep;
    }

    /** For the stage: his list forgotten. */
    /** The overworld's milestones: the nights of the run ahead are slept or waited out only while these are left (the Nether and the End have none). */
    static final Set<String> OVERWORLD_MILES = Set.of("first iron", "iron armor done", "diamond pick", "Nether kit done", "portal lit", "stronghold found", "end portal lit");
    /** His run's pace off his splits, for a price that needs the run ahead: {play ticks since the dragon order, milestones reached since it, milestones left, overworld ones left, deaths since}; null: no dragon order with a time on his record. */
    public static long[] pace(ClaudeEntity g) {
        if (g.getServer() == null) return null; Run r = run(g); Long t0 = r.at.get("dragon order"); if (t0 == null || t0 < 0) return null;
        long now = g.getServer().overworld().getGameTime(), done = 0, left = 0, ow = 0, deaths = r.deaths.stream().filter(d -> d >= t0).count();
        for (Mile m : MILES) { if (m.name().equals("dragon order")) continue; Long at = r.at.get(m.name()); if (at != null) { if (at >= t0) done++; } else { left++; if (OVERWORLD_MILES.contains(m.name())) ow++; } }
        return new long[] {now - t0, done, left, ow, deaths};
    }
    public static void resetTest(ClaudeEntity g) { if (runs != null) runs.remove(g.getUUID()); }
}
