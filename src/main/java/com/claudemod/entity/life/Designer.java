package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * What he builds, decided for where and why (the user 12-11: "it shouldnt be the same thing every time, he should be capable of
 * building whatever is appropriate based on biome, terrain, user requests etc"). A design is a BuildSpec. Three ways to one:
 * - his own need (his house): from the site's facts, here, at no cost: the biome's palette and roof, the wood that grows by it or
 *   that he carries, the windows he has glass for, sizes and details varied by the site (never the same house twice);
 * - their words read here (sizes, woods, stone, the roof, a chimney, "door facing ..."): what they said exactly, the rest from the site;
 * - their words given to his planner with the site's facts and the language: one design call a build, for anything the reading
 *   here doesn't cover.
 */
public final class Designer {
    private Designer() {}

    /** What a design is made for: the biome, the wood about, whether there's glass, water under it, how far the ground falls, a number that varies it. */
    public record Site(String biome, String wood, boolean glass, boolean water, int slope, long seed) {}

    static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry"};

    /** The site's facts as a player reads them standing there: the biome (F3), the logs in sight round it and in his pack, glass on him or in his chests, water and the fall of the ground under the footprint. */
    public static Site site(ClaudeEntity g, ServerLevel level, BlockPos at, int w, int d) {
        var biome = level.getBiome(at);
        String b = biome.unwrapKey().map(k -> k.location().getPath()).orElse("plains");
        Map<String, Integer> woods = new HashMap<>();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-20, -2, -20), at.offset(20, 12, 20))) { BlockState s = level.getBlockState(q); if (!s.is(BlockTags.LOGS)) continue; String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); for (String wd : WOODS) if (id.equals(wd + "_log")) woods.merge(wd, 1, Integer::sum); }
        for (String wd : WOODS) { Item log = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(wd + "_log")), pl = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(wd + "_planks"));
            int n = g.inventory.count(x -> x.is(log)) * 4 + g.inventory.count(x -> x.is(pl)) + ChestLedger.count(g, level, log) * 4 + ChestLedger.count(g, level, pl); if (n > 0) woods.merge(wd, n, Integer::sum); }
        String wood = woods.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(biome.is(BiomeTags.IS_TAIGA) ? "spruce" : biome.is(BiomeTags.IS_JUNGLE) ? "jungle" : biome.is(BiomeTags.IS_SAVANNA) ? "acacia" : b.contains("birch") ? "birch" : b.contains("dark") ? "dark_oak" : b.contains("cherry") ? "cherry" : b.contains("mangrove") ? "mangrove" : "oak");
        int glass = g.inventory.count(x -> x.is(Items.GLASS) || x.is(Items.GLASS_PANE)) + ChestLedger.count(g, level, Items.GLASS) + ChestLedger.count(g, level, Items.GLASS_PANE);
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; boolean water = false;
        for (int dx = -w / 2; dx <= w / 2; dx++) for (int dz = -d / 2; dz <= d / 2; dz++) { int x = at.getX() + dx, z = at.getZ() + dz, top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            lo = Math.min(lo, top); hi = Math.max(hi, top); if (!level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty() || !level.getFluidState(new BlockPos(x, top, z)).isEmpty()) water = true; }
        return new Site(b, wood, glass >= 2, water, hi - lo, at.getX() * 31L + at.getZ() * 17L + level.getSeed());
    }

    // ---------------------------------------------------------------- the spec, written

    static JsonArray xyz(int x, int y, int z) { JsonArray a = new JsonArray(); a.add(x); a.add(y); a.add(z); return a; }
    static void op(JsonArray ops, String op, int x0, int y0, int z0, int x1, int y1, int z1, String block, String type, String facing) {
        JsonObject o = new JsonObject(); o.addProperty("op", op); o.add("from", xyz(x0, y0, z0)); o.add("to", xyz(x1, y1, z1)); o.addProperty("block", block); o.addProperty("type", type); o.addProperty("facing", facing); ops.add(o);
    }
    /** A design from before the chimney cleared the roof: a 1x1 "base" column standing on the roof's eave course, 2 up (a stub at the roof's edge in a stair's place that reads as a pillar, World 21: the user 12-15, "a pillar of cobble ... coming out of his roof") becomes a chimney op (BuildSpec.chimney: up the slope, one over the ridge). Whether it changed. */
    public static boolean upgrade(JsonObject spec) {
        if (spec == null || !spec.has("ops") || !spec.get("ops").isJsonArray()) return false;
        Integer roofY = null; for (var e : spec.getAsJsonArray("ops")) { JsonObject o = e.getAsJsonObject(); if (o.has("op") && "roof".equals(o.get("op").getAsString()) && o.has("from") && o.get("from").isJsonArray()) roofY = o.getAsJsonArray("from").get(1).getAsInt(); }
        if (roofY == null) return false; boolean changed = false;
        for (var e : spec.getAsJsonArray("ops")) { JsonObject o = e.getAsJsonObject();
            if (!o.has("op") || !"fill".equals(o.get("op").getAsString()) || !o.has("block") || !"base".equals(o.get("block").getAsString()) || !o.has("from") || !o.has("to") || !o.get("from").isJsonArray() || !o.get("to").isJsonArray()) continue;
            JsonArray a = o.getAsJsonArray("from"), b = o.getAsJsonArray("to");
            if (a.size() < 3 || b.size() < 3 || a.get(0).getAsInt() != b.get(0).getAsInt() || a.get(2).getAsInt() != b.get(2).getAsInt() || a.get(1).getAsInt() != roofY || b.get(1).getAsInt() <= roofY) continue;
            o.addProperty("op", "chimney"); o.add("to", a.deepCopy()); changed = true; }
        return changed;
    }
    static JsonArray palette(Map<String, String> p) { JsonArray a = new JsonArray(); for (var e : p.entrySet()) { JsonObject o = new JsonObject(); o.addProperty("role", e.getKey()); o.addProperty("block", e.getValue()); a.add(o); } return a; }

    /**
     * A safehouse (the user 12-14: "a modest safehouse with storage, crafting and furnaces but not get fancy with it. That way he can have
     * a centralized workstation"): 5 by 5 inside, one door, walls, floor and a flat roof of the one block he carries most of (ask
     * "block"), lit, two double chests that take anything, a table, three furnaces and his bed. A few minutes' build on a timed run.
     */
    static JsonObject safehouse(Site s, Map<String, String> ask) {
        String b = ask.getOrDefault("block", "cobblestone"), wd = s.wood(); int w = 7, d = 7, h = 3, back = d - 1, mid = w / 2;
        Map<String, String> p = new LinkedHashMap<>(); for (String r : new String[] {"wall", "frame", "floor", "roof", "roof_block"}) p.put(r, b); p.put("door", wd + "_door"); p.put("wood", wd); if (ask.containsKey("bed")) p.put("bed", ask.get("bed"));
        JsonArray ops = new JsonArray();
        op(ops, "fill", 0, -1, 0, w - 1, -1, back, "floor", "", "");
        op(ops, "walls", 0, 0, 0, w - 1, h - 1, back, "wall", "", "");
        op(ops, "door", mid, 0, 0, mid, 0, 0, "door", "", "front");
        op(ops, "roof", 0, h, 0, w - 1, h, back, "roof", "flat:0", "");
        op(ops, "chest", 1, 0, 1, 1, 0, 2, "", "all", "right"); op(ops, "chest", 1, 0, 3, 1, 0, 4, "", "all", "right"); // (his storage: anything goes in, no sorting on a timed run)
        for (int z = 1; z <= 3; z++) op(ops, "furnace", w - 2, 0, z, w - 2, 0, z, "", "", "left");
        op(ops, "bed", w - 3, 0, back - 2, w - 3, 0, back - 2, "", "", "back");
        op(ops, "table", 2, 0, back - 1, 2, 0, back - 1, "", "", "");
        op(ops, "set", mid, h - 1, 1, mid, h - 1, 1, "wall_torch[facing=south]", "light", ""); op(ops, "set", mid, h - 1, back - 1, mid, h - 1, back - 1, "wall_torch[facing=north]", "light", "");
        JsonObject spec = new JsonObject(); spec.addProperty("name", "safehouse"); spec.add("palette", palette(p)); spec.add("ops", ops);
        return spec;
    }
    /** The darker wood a player roofs these walls with. */
    static String trimWood(String wd) { return switch (wd) { case "spruce", "jungle", "acacia", "mangrove", "cherry" -> "dark_oak"; default -> "spruce"; }; }
    /** The biome's way of building, with the wood about: walls, frame, footing, floor, roof and its form, windows (panes with glass on hand, else the wood's fence), the door. */
    static Map<String, String> paletteFor(Site s, int pick) { return paletteFor(s, pick, false); }
    /** woodAsked: they named the wood, so it is a wooden build whatever the biome builds in. */
    static Map<String, String> paletteFor(Site s, int pick, boolean woodAsked) {
        Map<String, String> p = new LinkedHashMap<>(); String wd = s.wood(), b = woodAsked ? "forest" : s.biome();
        boolean desert = b.contains("desert") || b.contains("badlands"), cold = b.contains("snowy") || b.contains("taiga") || b.contains("grove") || b.contains("frozen") || b.contains("ice"), stony = b.contains("stony") || b.contains("peaks") || b.contains("windswept") || b.contains("meadow");
        if (desert) { boolean red = b.contains("badlands"); String sand = red ? "red_sandstone" : "sandstone";
            p.put("wall", sand); p.put("frame", "cut_" + sand); p.put("base", sand); p.put("floor", "smooth_" + sand); p.put("roof", sand + "_slab"); p.put("roof_block", sand); p.put("roof_form", "flat"); }
        else if (stony) { p.put("wall", "cobblestone"); p.put("frame", wd + "_log"); p.put("base", "cobblestone"); p.put("floor", wd + "_planks"); p.put("roof", wd + "_stairs"); p.put("roof_block", wd + "_planks"); p.put("roof_form", "gable"); }
        else { p.put("wall", wd + "_planks"); p.put("frame", wd + "_log"); p.put("base", "cobblestone"); p.put("floor", wd + "_planks");
            String tw = pick % 3 == 1 && !cold ? trimWood(wd) : wd; // the walls' own wood over them, or a darker wood that sets them off (the user 12-13: "oak or spruce stairs"; a cobblestone roof on an oak house "does not match the palette of the rest of the house at all"); stone roofs go on stone walls (desert, stony)
            p.put("roof", tw + "_stairs"); p.put("roof_block", tw + "_planks"); if (!tw.equals(wd)) p.put("trim", tw);
            p.put("roof_form", "gable"); } // shortcut: his own houses keep to the roofs his hands have built end to end (gable, flat); a hip roof is built on request; widen once a stage builds one
        p.put("window", s.glass() ? "glass_pane" : wd + "_fence"); p.put("door", wd + "_door"); p.put("fence", wd + "_fence"); p.put("stairs", wd + "_stairs"); p.put("wood", wd);
        return p;
    }

    /**
     * His house, for this site: a living room (bed, crafting table, furnace, his gear chest by the door) and a storage room behind it
     * (four double chests: valuables, blocks, food, the rest), lit, with windows and a roof that closes it. Its width, depth, wall
     * height, footing, roof form and material, chimney and windows come from the site's biome, wood and seed.
     */
    public static JsonObject house(Site s) { return house(s, new LinkedHashMap<>()); }
    /** The same with what they asked for exactly (w, d, h, wood, wall, base, roof, roof_form, chimney, windows, name) set first. */
    public static JsonObject house(Site s, Map<String, String> ask) {
        java.util.Random rnd = new java.util.Random(s.seed() * 0x9E3779B97F4A7C15L); int pick = rnd.nextInt(12); // (each choice its own draw off the site's seed: neighbouring sites share none)
        Site st = ask.containsKey("wood") ? new Site(s.biome(), ask.get("wood"), s.glass(), s.water(), s.slope(), s.seed()) : s;
        Map<String, String> p = paletteFor(st, pick, ask.containsKey("wood"));
        { String tw = p.remove("trim"); if (tw != null && ask.containsKey("woods") && !java.util.Arrays.asList(ask.get("woods").split(",")).contains(tw)) { p.put("roof", st.wood() + "_stairs"); p.put("roof_block", st.wood() + "_planks"); } } // (a trim wood he can't get here: the walls' own, never a trip for a roof)
        for (String k : new String[] {"wall", "base", "roof", "roof_form", "floor", "frame", "window", "bed"}) if (ask.containsKey(k)) p.put(k, ask.get(k));
        if (ask.containsKey("roof") && !ask.containsKey("roof_block")) p.remove("roof_block");
        if ("safehouse".equals(ask.get("form"))) return safehouse(st, ask);
        boolean storage = !"no".equals(ask.get("storage"));
        int mine = ask.containsKey("mine") ? Math.max(1, Math.min(3, Integer.parseInt(ask.get("mine")))) : 0; // the house takes in his mine's door: a room behind the storage room, its back wall open onto the door, that wide
        int w = ask.containsKey("w") ? Integer.parseInt(ask.get("w")) : 7; rnd.nextBoolean(); if (w % 2 == 0 && !ask.containsKey("w")) w++; w = Math.max(5, w); // (an even width asked for is built: the gable's two top courses meet back to back, a two-block ridge; Day to Day 12-13, stage 2285) // shortcut: 7 across and 3 high unless asked: the span and height whose roof his hands reach from his towers and its own courses; wider and taller once the walk up onto a high roof is reliable
        int rows = mine == 0 && ask.containsKey("rows") ? Math.max(2, Math.min(3, Integer.parseInt(ask.get("rows")))) : 2; // chest pairs down each side of the storage room: a third when his stores need it
        int living = rnd.nextBoolean() ? 6 : 7, d = ask.containsKey("d") ? Math.max(5, Integer.parseInt(ask.get("d"))) : (storage ? living + 2 * rows + 1 : living) + (mine > 0 ? 4 : 0);
        if (ask.containsKey("d")) { storage = storage && d >= 11; living = storage ? d - 5 : d; mine = 0; }
        int h = ask.containsKey("h") ? Math.max(3, Integer.parseInt(ask.get("h"))) : 3; rnd.nextInt(3);
        boolean footing = rnd.nextBoolean() || ask.containsKey("base"), chimney = rnd.nextInt(3) == 0; chimney = ask.containsKey("chimney") ? !"no".equals(ask.get("chimney")) : chimney || s.biome().contains("taiga") || s.biome().contains("snowy");
        String form = p.getOrDefault("roof_form", "gable"); p.remove("roof_form");
        if ("wide".equals(ask.get("form")) && storage && mine == 0 && !ask.containsKey("w") && !ask.containsKey("d")) return wide(ask, p, h, footing, chimney, form, rows);
        JsonArray ops = new JsonArray(); int mid = w / 2, back = d - 1;
        op(ops, "fill", 0, -1, 0, w - 1, -1, back, "floor", "", "");
        if (footing) op(ops, "walls", 0, 0, 0, w - 1, 0, back, "base", "", "");
        op(ops, "walls", 0, footing ? 1 : 0, 0, w - 1, h - 1, back, "wall", "", "");
        op(ops, "frame", 0, 0, 0, w - 1, h - 1, back, "frame", "", "");
        if (storage) { op(ops, "fill", 1, 0, living - 1, w - 2, h - 1, living - 1, "wall", "", ""); op(ops, "frame", 0, 0, living - 1, w - 1, h - 1, living - 1, "frame", "", ""); op(ops, "clear", mid + 1, 0, living - 1, mid + 1, 1, living - 1, "", "", ""); } // the wall between the rooms, its doorway off the bed's side
        boolean pair = "double".equals(ask.get("doors")); // (a pair of doors, a 2-wide doorway: his priced choice, ClaudeLife.hbDesigned; or theirs)
        if (pair) { op(ops, "door", mid, 0, 0, mid, 0, 0, "door", "right", "front"); op(ops, "door", mid + 1, 0, 0, mid + 1, 0, 0, "door", "left", "front"); }
        else op(ops, "door", mid, 0, 0, mid, 0, 0, "door", "", "front");
        if (!"no".equals(ask.get("windows"))) { int wy = h >= 4 ? 2 : 1;
            for (int x : new int[] {0, w - 1}) op(ops, "window", x, wy, living / 2, x, wy, living / 2, "window", "", "");
            if (w >= 9) for (int x : new int[] {mid - 2, mid + 2}) op(ops, "window", x, wy, 0, x, wy, 0, "window", "", "");
            if (mine == 0) op(ops, "window", mid, wy, back, mid, wy, back, "window", "", ""); }
        if (mine > 0) { int rooms = back - 4, ox = mid - mine / 2; // the mine room: the wall between it and the storage room with its doorway, smelting by the stairs, the back wall open onto his mine's door
            op(ops, "fill", 1, 0, rooms, w - 2, h - 1, rooms, "wall", "", ""); op(ops, "frame", 0, 0, rooms, w - 1, h - 1, rooms, "frame", "", ""); op(ops, "clear", mid, 0, rooms, mid, 1, rooms, "", "", "");
            op(ops, "clear", ox, 0, back, ox + mine - 1, h - 1, back, "", "", "");
            for (int k = 0; k < mine; k++) op(ops, "set", ox + k, -1, back, ox + k, -1, back, "floor", "minedoor", "");
            op(ops, "furnace", 1, 0, rooms + 2, 1, 0, rooms + 2, "", "", "right");
            op(ops, "set", w - 2, h - 1, rooms + 2, w - 2, h - 1, rooms + 2, "wall_torch[facing=west]", "light", ""); }
        op(ops, "roof", 0, h, 0, w - 1, h, back, "roof", form + (mine > 0 ? ":0" : ""), mine > 0 && !form.equals("flat") ? "z" : "");
        if (mine > 0 && ask.containsKey("mine_h") && Integer.parseInt(ask.get("mine_h")) > h) op(ops, "clear", mid - mine / 2, h, back, mid - mine / 2 + mine - 1, Integer.parseInt(ask.get("mine_h")) - 1, back, "", "", ""); // the opening as tall as his mine's walk: the gable over it would stand in the walk's own headroom (his mine's rounds asked to dig it, his house refused: a conflict every round, stage 2059) // (taking in the mine's door: no overhang, so nothing of it lies over the mine's arch; its ridge front to back)
        if (chimney) op(ops, "chimney", w - 2, h, living - 3, w - 2, h, living - 3, "base", "", ""); // over the furnace, up the roof's slope to clear its ridge (BuildSpec.chimney)
        op(ops, "bed", 1, 0, living - 3, 1, 0, living - 3, "", "", "back");
        op(ops, "table", w - 2, 0, living - 2, w - 2, 0, living - 2, "", "", "");
        op(ops, "furnace", w - 2, 0, living - 3, w - 2, 0, living - 3, "", "", "left");
        op(ops, "chest", w - 2, 0, 1, w - 2, 0, 2, "", "gear", "left");
        op(ops, "set", mid - 1, h - 1, 1, mid - 1, h - 1, 1, "wall_torch[facing=south]", "light", "");
        if (storage && mine > 0) back -= 4; // (the storage room's own back wall: the mine room is past it)
        if (storage) {
            op(ops, "chest", 1, 0, living, 1, 0, living + 1, "", "valuables", "right"); op(ops, "chest", 1, 0, living + 2, 1, 0, living + 3, "", "blocks", "right");
            op(ops, "chest", w - 2, 0, living, w - 2, 0, living + 1, "", "food", "left"); op(ops, "chest", w - 2, 0, living + 2, w - 2, 0, living + 3, "", "misc", "left");
            if (rows == 3) { op(ops, "chest", 1, 0, living + 4, 1, 0, living + 5, "", "blocks", "right"); op(ops, "chest", w - 2, 0, living + 4, w - 2, 0, living + 5, "", "misc", "left"); }
            op(ops, "set", mid - 1, h - 1, back - 1, mid - 1, h - 1, back - 1, "wall_torch[facing=north]", "light", ""); }
        JsonObject spec = new JsonObject();
        spec.addProperty("name", ask.getOrDefault("name", "house")); spec.add("palette", palette(p)); spec.add("ops", ops);
        return spec;
    }

    /**
     * The rooms side by side (the user 12-12: "it looks like he's using the exact same template"): the living room and the storage
     * room under one ridge along the front, the door in the living room's front, a doorway between them; across the ridge the same
     * 7-block span as the long house, the roof his hands reach. rows: chest pairs along the storage room's back wall (its far side
     * takes food and the rest). Which form a site gets is priced by the site chooser (ClaudeLife.hbDesigned), never drawn.
     */
    static JsonObject wide(Map<String, String> ask, Map<String, String> p, int h, boolean footing, boolean chimney, String form, int rows) {
        int lw = 7, sw = 2 * rows + 3, W = lw + sw - 1, D = 7, sx = lw - 1, mid = lw / 2, back = D - 1, wy = h >= 4 ? 2 : 1;
        JsonArray ops = new JsonArray();
        op(ops, "fill", 0, -1, 0, W - 1, -1, back, "floor", "", "");
        if (footing) op(ops, "walls", 0, 0, 0, W - 1, 0, back, "base", "", "");
        op(ops, "walls", 0, footing ? 1 : 0, 0, W - 1, h - 1, back, "wall", "", "");
        op(ops, "frame", 0, 0, 0, W - 1, h - 1, back, "frame", "", "");
        op(ops, "fill", sx, 0, 1, sx, h - 1, back - 1, "wall", "", ""); op(ops, "frame", sx, 0, 0, sx, h - 1, back, "frame", "", ""); op(ops, "clear", sx, 0, 3, sx, 1, 3, "", "", ""); // the wall between the rooms, its doorway in the middle
        if ("double".equals(ask.get("doors"))) { op(ops, "door", mid, 0, 0, mid, 0, 0, "door", "right", "front"); op(ops, "door", mid + 1, 0, 0, mid + 1, 0, 0, "door", "left", "front"); }
        else op(ops, "door", mid, 0, 0, mid, 0, 0, "door", "", "front");
        if (!"no".equals(ask.get("windows"))) { for (int[] wv : new int[][] {{0, 3}, {W - 1, 3}, {sx + sw / 2, 0}, {mid, back}}) op(ops, "window", wv[0], wy, wv[1], wv[0], wy, wv[1], "window", "", ""); }
        op(ops, "roof", 0, h, 0, W - 1, h, back, "roof", form, "");
        if (chimney) op(ops, "chimney", lw - 2, h, 1, lw - 2, h, 1, "base", "", ""); // over the furnace, up the roof's slope to clear its ridge (BuildSpec.chimney)
        op(ops, "chest", 1, 0, 1, 1, 0, 2, "", "gear", "right");
        op(ops, "bed", 1, 0, back - 2, 1, 0, back - 2, "", "", "back");
        op(ops, "furnace", lw - 2, 0, 1, lw - 2, 0, 1, "", "", "left");
        op(ops, "table", lw - 2, 0, back - 1, lw - 2, 0, back - 1, "", "", "");
        op(ops, "set", 2, h - 1, 1, 2, h - 1, 1, "wall_torch[facing=south]", "light", "");
        String[] kinds = rows == 3 ? new String[] {"valuables", "blocks", "blocks"} : new String[] {"valuables", "blocks"};
        for (int k = 0; k < rows; k++) op(ops, "chest", sx + 1 + 2 * k, 0, back - 1, sx + 2 + 2 * k, 0, back - 1, "", kinds[k], "front");
        op(ops, "chest", W - 2, 0, 1, W - 2, 0, 2, "", "food", "left"); op(ops, "chest", W - 2, 0, 3, W - 2, 0, 4, "", "misc", "left");
        op(ops, "set", sx + sw / 2, h - 1, 1, sx + sw / 2, h - 1, 1, "wall_torch[facing=south]", "light", "");
        JsonObject spec = new JsonObject();
        spec.addProperty("name", ask.getOrDefault("name", "house")); spec.add("palette", palette(p)); spec.add("ops", ops);
        return spec;
    }

    /** A lookout: four posts, a ladder up a backing wall, a railed platform under a small roof. */
    public static JsonObject lookout(Site s, Map<String, String> ask) {
        Map<String, String> p = paletteFor(s, 0); p.remove("roof_form"); String wd = ask.getOrDefault("wood", s.wood());
        p.put("frame", wd + "_log"); p.put("floor", wd + "_planks"); p.put("fence", wd + "_fence"); p.put("roof", wd + "_stairs");
        int h = ask.containsKey("h") ? Math.max(4, Integer.parseInt(ask.get("h"))) : 6 + (int) (Math.abs(s.seed()) % 3);
        JsonArray ops = new JsonArray();
        op(ops, "frame", 0, 0, 0, 4, h + 3, 4, "frame", "", "");
        op(ops, "fill", 2, 0, 4, 2, h - 1, 4, "floor", "", ""); // the ladder's backing, up the back
        for (int y = 0; y <= h; y++) op(ops, "set", 2, y, 3, 2, y, 3, "ladder[facing=north]", "ladder", "");
        op(ops, "fill", 0, h, 0, 4, h, 4, "floor", "", ""); op(ops, "set", 2, h, 3, 2, h, 3, "ladder[facing=north]", "ladder", "");
        op(ops, "walls", 0, h + 1, 0, 4, h + 1, 4, "fence", "", ""); op(ops, "frame", 0, h + 1, 0, 4, h + 3, 4, "frame", "", "");
        op(ops, "roof", 0, h + 4, 0, 4, h + 4, 4, "roof", "hip", "");
        op(ops, "set", 1, h + 1, 1, 1, h + 1, 1, "torch", "light", "");
        JsonObject spec = new JsonObject(); spec.addProperty("name", ask.getOrDefault("name", "lookout")); spec.add("palette", palette(p)); spec.add("ops", ops);
        return spec;
    }

    // ---------------------------------------------------------------- their words

    static final Pattern DIMS = Pattern.compile("\\b(\\d{1,2})\\s*(?:x|by)\\s*(\\d{1,2})\\b"), TALL = Pattern.compile("\\b(\\d{1,2})\\s*(?:blocks? )?(?:high|tall)\\b");
    static final String[][] STONES = {{"stone brick", "stone_bricks"}, {"cobble", "cobblestone"}, {"sandstone", "sandstone"}, {"brick", "bricks"}, {"deepslate", "cobbled_deepslate"}, {"stone", "stone"}};
    /** What their words say exactly, as the design's settings: sizes ("7x9", "5 high"), a wood, stone for the walls / base / roof, the roof's form, a chimney, windows or none; "what" is the kind of thing (house, lookout). */
    public static Map<String, String> read(String words) {
        Map<String, String> ask = new LinkedHashMap<>(); String low = words.toLowerCase().replace('_', ' ');
        Matcher m = DIMS.matcher(low); if (m.find()) { ask.put("w", m.group(1)); ask.put("d", m.group(2)); }
        m = TALL.matcher(low); if (m.find()) ask.put("h", m.group(1));
        if (!ask.containsKey("w") && low.matches("(?s).*\\b(small|little|tiny|cozy|cosy)\\b.*")) { ask.put("w", "5"); ask.put("d", "7"); } // (a small one: a room for one)
        for (String wd : WOODS) if (low.contains(wd.replace('_', ' '))) { ask.put("wood", wd); break; }
        for (String part : new String[] {"base", "wall", "roof"}) for (String[] st : STONES) { Matcher sm = Pattern.compile("\\b" + st[0] + "s? (?:" + part + "|" + (part.equals("base") ? "foundation|footing" : part + "s") + ")\\b").matcher(low);
            if (sm.find() && !ask.containsKey(part)) ask.put(part, part.equals("roof") ? st[1].replace("bricks", "brick") + "_stairs" : st[1]); }
        for (String form : new String[] {"flat", "gable", "hip", "shed"}) if (low.matches("(?s).*\\b" + form + "(ped|d)? roof\\b.*")) ask.put("roof_form", form);
        if (low.contains("chimney")) ask.put("chimney", low.matches("(?s).*\\bno chimney\\b.*") ? "no" : "yes");
        if (low.matches("(?s).*\\b(no|without) windows?\\b.*")) ask.put("windows", "no");
        ask.put("what", low.matches("(?s).*\\b(lookout|watch ?tower|tower)\\b.*") ? "lookout" : "house");
        if (!low.matches("(?s).*\\b(my|your|his) (house|home|base|place)\\b.*") && !low.matches("(?s).*\\b(storage|store ?room|chests)\\b.*")) ask.put("storage", "no"); // (a cabin they ask for is a room, not his whole base)
        Matcher nm = Pattern.compile("\\b(cabin|cottage|hut|shed|house|lookout|watch ?tower|tower|barn|shack|lodge)\\b").matcher(low); if (nm.find()) ask.put("name", (ask.containsKey("wood") ? ask.get("wood").replace('_', ' ') + " " : "") + nm.group(1));
        return ask;
    }
    /** Which way "door facing ..." points from the site: a compass word, them, the water in sight, his mine's door; null: not said. */
    public static Direction frontFor(ClaudeEntity g, ServerLevel level, ServerPlayer player, String words, BlockPos at) {
        String low = words.toLowerCase(); Matcher m = Pattern.compile("\\b(?:door|front|entrance|facing|faces?)\\b[^,.;]*?\\b(north|south|east|west|me|us|the (?:lake|water|river|sea|ocean|pond)|the mine|my mine|your mine)\\b").matcher(low);
        if (!m.find()) return null; String to = m.group(1);
        Direction d = Direction.byName(to); if (d != null) return d;
        BlockPos target = null;
        if (to.equals("me") || to.equals("us")) target = player == null ? null : player.blockPosition();
        else if (to.contains("mine")) target = g.blueprint != null && !g.blueprint.isEmpty() ? g.blueprint.entrance : g.stairStart;
        else { double bd = Double.MAX_VALUE; for (BlockPos q : BlockPos.betweenClosed(at.offset(-32, -6, -32), at.offset(32, 4, 32))) { if (!level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER) || !level.getBlockState(q.above()).isAir()) continue; double dd = q.distSqr(at); if (dd < bd && Perception.seesBlock(g, level, q)) { bd = dd; target = q.immutable(); } } }
        if (target == null) { ClaudeMod.LOGGER.info("[Claude design] \"{}\": no {} he knows of from {}: the front left to the site (Designer.frontFor)", words, to, at.toShortString()); return null; }
        return Direction.getNearest(target.getX() - at.getX(), 0, target.getZ() - at.getZ());
    }
    /** Their words as a design, read here: the kind of thing, what they said exactly, the rest from the site. */
    public static JsonObject fromWords(String words, Site s) { Map<String, String> ask = read(words); ask.putIfAbsent("woods", s.wood()); /* (their house: its roof in the wood they named or the site's, no trim wood sent for unasked) */ return "lookout".equals(ask.get("what")) ? lookout(s, ask) : house(s, ask); }

    // ---------------------------------------------------------------- his planner's design (one call a build)

    /** A design his planner wrote for a request, by the step that asked (null until it answers); tests set testReply instead of a call. */
    private static final Map<UUID, Object[]> ASKED = new HashMap<>(); // {step words, tick asked, reply or null, failed why}
    public static String testReply;
    public static void reset(ClaudeEntity g) { ASKED.remove(g.getUUID()); }

    /** The prompt's site part: what he'd tell a builder about the spot. */
    static String facts(Site s, String words) {
        return "Request: " + words + "\nSite: biome " + s.biome().replace('_', ' ') + "; the wood about is " + s.wood().replace('_', ' ') + "; " + (s.glass() ? "glass on hand for panes" : "no glass on hand (use the wood's fence in windows, or leave them open)") + "; the ground under it falls " + s.slope() + " block(s)" + (s.water() ? ", some of it water (stand it on legs: the builder adds a foundation down to the ground)" : "") + ".\nBuild what they asked, exactly where they were exact (sizes, materials, parts), fitting the site where they weren't. Keep it under 700 blocks.";
    }
    /**
     * The design for their words: "words read here" when what they said is all sizes, materials and parts this class knows, else his
     * planner's (asked once: null while the answer's on its way; after 60 s, or with no planner, the reading here). The second
     * element says where it came from.
     */
    public static Object[] design(ClaudeEntity g, ServerPlayer player, String words, Site s) {
        Object[] a = ASKED.get(g.getUUID());
        if (testReply != null) { String r = testReply; testReply = null; return new Object[] {JsonParser.parseString(r).getAsJsonObject(), "his planner's design"}; }
        boolean plain = words.toLowerCase().replaceAll("\\b(build|make|me|a|an|the|please|with|and|of|out|in|on|at|by|here|there|that|this|over|near|for|us|small|little|big|large|cozy|cosy|nice|simple|\\d+\\s*(x|by)\\s*\\d+|\\d+|blocks?|high|tall|wide|deep|long|base|foundation|footing|walls?|roof|chimney|windows?|door|facing|front|hill|north|south|east|west|lake|water|river|mine|my|your|flat|gable|hip|shed|no|without|cabin|cottage|hut|house|lookout|watch ?tower|tower|shack|lodge|barn|oak|spruce|birch|jungle|acacia|dark oak|mangrove|cherry|cobble(stone)?|stone|bricks?|sandstone|deepslate|wood(en)?|planks?|logs?)\\b", "").replaceAll("[^a-z]", "").isEmpty();
        if (plain || com.claudemod.entity.ClaudeSpawner.testing || !com.claudemod.Config.ENABLE_LLM.get()) return new Object[] {fromWords(words, s), plain ? "their words read here (sizes, materials and parts, the rest from the site)" : "their words read here (no planner to ask)"};
        if (a == null || !words.equals(a[0])) {
            Object[] slot = new Object[] {words, g.tickCount, null, null}; ASKED.put(g.getUUID(), slot);
            com.claudemod.llm.ClaudeApi.design(BuildSpec.DOC, facts(s, words)).whenComplete((text, err) -> { if (err != null) slot[3] = String.valueOf(err.getMessage()); else slot[2] = text; });
            ClaudeMod.LOGGER.info("[Claude design] \"{}\": asked his planner for the design, one call (site: {}) (Designer.design)", words, s);
            return null;
        }
        if (a[2] != null) { ASKED.remove(g.getUUID()); try { return new Object[] {JsonParser.parseString((String) a[2]).getAsJsonObject(), "his planner's design"}; } catch (RuntimeException e) { ClaudeMod.LOGGER.info("[Claude design] his planner's design for \"{}\" doesn't read ({}): their words read here instead (Designer.design)", words, e.toString()); return new Object[] {fromWords(words, s), "their words read here (the planner's design didn't read)"}; } }
        if (a[3] != null || g.tickCount - (int) a[1] > 20 * 60) { ASKED.remove(g.getUUID()); ClaudeMod.LOGGER.info("[Claude design] no design from his planner for \"{}\" ({}): their words read here (Designer.design)", words, a[3] != null ? a[3] : "60 s and no answer"); return new Object[] {fromWords(words, s), "their words read here (no answer from the planner)"}; }
        return null;
    }
}
