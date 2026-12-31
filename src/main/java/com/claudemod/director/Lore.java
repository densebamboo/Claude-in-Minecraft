package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluids;

/**
 * What the game itself says of a thing beyond the crafting grid (the user 12-11: "he should be able to figure stuff out on his
 * own based on the mod code and wiki rather than having direct infrastructure"). Two readers, neither knowing any mod:
 * - recipes of another mod's kind: a machine's recipe has no grid, so the game's own getIngredients() and getResultItem() say
 *   little or nothing of it (look_up of a mod's dust said "Made by mekanism:enriching" and no more). Its data says it all: each
 *   recipe is written out by its own codec (the JSON a data pack holds) and walked. What sits under a result/output key is what
 *   it gives, the rest what it takes (items, tags, fluids, with counts and chances); the plain values beside them (heat, time,
 *   energy) are its conditions; the block its type shows itself by, where it has one, is where it's made.
 * - the game's text: a mod ships its tooltips, its guide book and its hints as translations. The entries whose key names the
 *   thing, then the ones whose words name it, are the mod's own wiki on it (how a machine is fed, how a portal is lit).
 */
public final class Lore {
    private Lore() {}

    /** One recipe of another mod's kind, as its own data reads. */
    /** A way a thing is made, as look_up says it: its kind, its line, how plain it is (fewer things in, and the thing its main product: lower). */
    record Way(String type, String line, int rank) {}
    /** On a way's rank: it only turns back what was made of the thing itself (its slabs, its block). */ static final int BACK = 1000;
    /** The ways to list, most of all a way of each kind: the plainest of every kind first, then the next plainest, and what only turns it back after all others, up to cap; the rest counted, and more says where they are. */
    static String ways(List<Way> all, int cap, String more) {
        StringBuilder sb = new StringBuilder(); int said = 0;
        for (boolean back : new boolean[] {false, true}) {
            Map<String, List<Way>> by = new LinkedHashMap<>();
            all.stream().filter(w -> w.rank() >= BACK == back).sorted(java.util.Comparator.comparingInt(Way::rank)).forEach(w -> by.computeIfAbsent(w.type(), k -> new ArrayList<>()).add(w));
            for (int round = 0; said < cap && round < cap; round++) for (List<Way> l : by.values()) if (round < l.size() && said < cap) { sb.append(l.get(round).line()).append(". "); said++; }
        }
        if (all.size() > said) sb.append("(").append(all.size() - said).append(" more ways").append(more).append(") ");
        return sb.toString();
    }

    record Made(String id, String type, String at, Map<String, Double> takes, Map<String, Double> gives, List<String> notes, java.util.LinkedHashSet<Item> out, Set<Item> in, Set<TagKey<Item>> inTags) {
        Item first() { return out.isEmpty() ? null : out.iterator().next(); } // what it is for: the first thing it gives (the rest are by-products)
        boolean uses(ItemStack st) { if (in.contains(st.getItem())) return true; for (TagKey<Item> t : inTags) if (st.is(t)) return true; return false; }
        String line() {
            StringBuilder sb = new StringBuilder("Made by ").append(type);
            if (at != null) sb.append(" (at ").append(at).append(")");
            if (!takes.isEmpty()) sb.append(" from ").append(list(takes, " + "));
            if (gives.size() > 1 || gives.values().stream().anyMatch(v -> v != 1)) sb.append(" (gives ").append(list(gives, ", ")).append(")");
            if (!notes.isEmpty()) sb.append("; ").append(String.join(", ", notes));
            return sb.toString();
        }
    }
    private static String list(Map<String, Double> m, String sep) {
        StringBuilder sb = new StringBuilder();
        for (var e : m.entrySet()) { double v = e.getValue(); sb.append(sb.length() == 0 ? "" : sep).append(v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v)).append(' ').append(e.getKey()); }
        return sb.toString();
    }

    /** A recipe kind that isn't vanilla's (those read well off the game's own calls: Knowledge.card). */
    static boolean own(Recipe<?> r) { var k = BuiltInRegistries.RECIPE_TYPE.getKey(r.getType()); return k != null && !k.getNamespace().equals("minecraft"); }

    private static Object readFor, asked; private static List<Made> made = List.of();
    /** What his first question or craft would stand the server still for, read off its thread. Again when a mod puts its recipes in once the world is up: that threw the first reading away, and he paid for it all the same (12-24, 21:58:44: 14005, then 15142). */
    public static void ahead(ServerLevel level) {
        Object now = level.getRecipeManager().getRecipes(); if (now == asked) return; asked = now;
        java.util.concurrent.CompletableFuture.runAsync(() -> { Modpack.read(); Knowledge.called(); recipes(level); Knowledge.index(level); Knowledge.gear(level); com.claudemod.body.Craft.load(level); ClientEcho.index(); Modpack.others(level); }).exceptionally(e -> { ClaudeMod.LOGGER.warn("[Claude lore] the recipes couldn't be read ahead, the first one who asks reads them (Lore.ahead)", e); return null; });
    }
    /** Every recipe of another mod's kind, read once per data load (ahead). Who needs them before that's done waits for it. */
    public static synchronized List<Made> recipes(ServerLevel level) {
        var rm = level.getRecipeManager(); if (rm.getRecipes() == readFor) return made;
        long t0 = System.nanoTime(); List<Made> out = new ArrayList<>(); int unread = 0;
        var ops = level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        for (RecipeHolder<?> h : rm.getRecipes()) {
            if (!own(h.value())) continue;
            try { JsonElement j = Recipe.CODEC.encodeStart(ops, h.value()).result().orElse(null);
                Made m = j != null && j.isJsonObject() ? read(h.id().toString(), Knowledge.id(BuiltInRegistries.RECIPE_TYPE.getKey(h.value().getType())), h.value(), j.getAsJsonObject()) : null;
                if (m != null) out.add(m); else unread++;
            } catch (RuntimeException | LinkageError e) { unread++; }
        }
        made = out; readFor = rm.getRecipes();
        ClaudeMod.LOGGER.info("[Claude lore] {} recipes of other mods' kinds read off their own data in {} ms ({} with nothing readable) (Lore.recipes)", out.size(), (System.nanoTime() - t0) / 1_000_000, unread);
        return out;
    }

    private static final Pattern OUT = Pattern.compile("result|output|product");
    private static final Set<String> NOT_NOTES = Set.of("type", "group", "category", "show_notification", "neoforge:conditions", "conditions");

    static Made read(String id, String type, Recipe<?> r, JsonObject j) {
        String at = null;
        try { ItemStack s = r.getToastSymbol(); if (!s.isEmpty() && !s.is(Items.CRAFTING_TABLE)) at = Knowledge.id(s.getItem()); } catch (RuntimeException | LinkageError e) { /* a kind with no block of its own to show */ }
        Made m = new Made(id, type, at, new LinkedHashMap<>(), new LinkedHashMap<>(), new ArrayList<>(), new java.util.LinkedHashSet<>(), new HashSet<>(), new HashSet<>());
        for (var e : j.entrySet()) {
            String k = e.getKey(); boolean out = OUT.matcher(k.toLowerCase(Locale.ROOT)).find();
            if (NOT_NOTES.contains(k)) continue;
            if (e.getValue().isJsonPrimitive() && !(out && item(e.getValue().getAsString()) != null)) { if (m.notes.size() < 5) m.notes.add(k.replace('_', ' ') + " " + e.getValue().getAsString()); continue; }
            walk(e.getValue(), out, m, 0);
        }
        return m.gives.isEmpty() ? null : m;
    }

    private static void walk(JsonElement j, boolean out, Made m, int depth) {
        if (depth > 10 || j == null || j.isJsonNull()) return;
        if (j.isJsonArray()) { // (an array inside an array is one slot's alternatives: its first stands for it)
            for (JsonElement e : j.getAsJsonArray()) { if (e.isJsonArray()) { JsonArray alts = e.getAsJsonArray(); if (!alts.isEmpty()) walk(alts.get(0), out, m, depth + 1); } else walk(e, out, m, depth + 1); }
            return; }
        if (j.isJsonPrimitive()) { Item i = out && j.getAsJsonPrimitive().isString() ? item(j.getAsString()) : null; if (i != null) add(m, true, Knowledge.id(i), 1, i, null); return; }
        JsonObject o = j.getAsJsonObject();
        double n = num(o, "count", num(o, "amount", 1)), chance = num(o, "chance", 1);
        String id = str(o, "item"); if (id == null) id = str(o, "id"); String fluid = str(o, "fluid"), tag = str(o, "tag");
        Item i = id == null ? null : item(id);
        if (i != null) { add(m, out, Knowledge.id(i) + (chance < 1 ? " (" + Math.round(chance * 100) + "% of the time)" : ""), n, i, null); return; }
        String fl = fluid(fluid != null ? fluid : id);
        if (fl != null) { add(m, out, "mB of " + fl, o.has("amount") ? n : 1000, null, null); return; }
        if (tag != null) { ResourceLocation t = ResourceLocation.tryParse(tag.startsWith("#") ? tag.substring(1) : tag);
            if (t != null) { TagKey<Item> key = TagKey.create(Registries.ITEM, t); var first = BuiltInRegistries.ITEM.getTag(key).flatMap(s -> s.stream().findFirst());
                if (first.isPresent()) add(m, out, Knowledge.id(first.get().value()) + (BuiltInRegistries.ITEM.getTag(key).get().size() > 1 ? " (or another #" + t + ")" : ""), n, out ? first.get().value() : null, out ? null : key);
                else add(m, out, (o.has("amount") ? "mB of " : "") + "any #" + t, n, null, null); }
            return; }
        if (id != null && (o.has("amount") || o.has("count"))) { add(m, out, id, n, null, null); return; } // (a thing of some other registry, a mod's gas or essence: by its own id)
        for (var e : o.entrySet()) walk(e.getValue(), out || OUT.matcher(e.getKey().toLowerCase(Locale.ROOT)).find(), m, depth + 1);
    }

    private static void add(Made m, boolean out, String name, double n, Item item, TagKey<Item> tag) {
        (out ? m.gives : m.takes).merge(name, n, Double::sum);
        if (item != null) (out ? m.out : m.in).add(item);
        if (tag != null) m.inTags.add(tag);
    }
    private static String str(JsonObject o, String k) { return o.has(k) && o.get(k).isJsonPrimitive() && o.getAsJsonPrimitive(k).isString() ? o.get(k).getAsString() : null; }
    private static double num(JsonObject o, String k, double or) { return o.has(k) && o.get(k).isJsonPrimitive() && o.getAsJsonPrimitive(k).isNumber() ? o.get(k).getAsDouble() : or; }
    private static Item item(String id) { ResourceLocation k = ResourceLocation.tryParse(id); return k != null && BuiltInRegistries.ITEM.containsKey(k) ? BuiltInRegistries.ITEM.get(k) : null; }
    private static String fluid(String id) { ResourceLocation k = id == null ? null : ResourceLocation.tryParse(id); return k != null && BuiltInRegistries.FLUID.containsKey(k) && BuiltInRegistries.FLUID.get(k) != Fluids.EMPTY ? Knowledge.id(k) : null; }

    // ------------------------------------------------------------------ the game's text

    /** v has w in it, small letters or not; w is in small ones. (A copy of each of a pack's 100,000 lines in small letters for each question held the server up) */
    static boolean has(String v, String w) { if (w.isEmpty()) return true; char a = w.charAt(0), b = Character.toUpperCase(a); for (int i = 0, n = v.length() - w.length(); i <= n; i++) { char c = v.charAt(i); if ((c == a || c == b) && v.regionMatches(true, i, w, 0, w.length())) return true; } return false; }
    private static int words(String v) { int n = 1; for (int i = 0; i < v.length(); i++) if (v.charAt(i) == ' ') n++; return n; }
    static String plain(String v) { // (colour codes, a guide book's macros, emphasis marks)
        if (v.contains("](")) v = Pages.links(v);
        return v.replaceAll("§.", "").replaceAll("\\$\\([^)]*\\)", " ").replaceAll("(?<![A-Za-z0-9])_|_(?![A-Za-z0-9])", "").replaceAll("\\s+", " ").trim(); }
    private static String clean(String v) { v = plain(v);
        return v.length() > 260 ? v.substring(0, 257) + "..." : v;
    }
    private static String quote(List<String[]> hits, int most, int budget, Set<String> said) {
        StringBuilder sb = new StringBuilder(); int n = 0;
        for (String[] h : hits) { String v = clean(h[1]); if (n >= most || sb.length() + v.length() > budget) break; if (!said.add(v.toLowerCase(Locale.ROOT))) continue; sb.append(sb.length() == 0 ? "" : " | ").append('"').append(v).append('"'); n++; }
        return sb.toString();
    }

    /** What the game's own text says of a thing: the entries whose key names it (a tooltip, a description, a guide page), then the ones whose words do. "" with none. */
    static String text(String ns, String path, String shown) {
        Map<String, String> data = net.minecraft.locale.Language.getInstance().getLanguageData(); if (data.isEmpty() || path == null) return "";
        String tok = "." + path, low = shown == null ? null : shown.toLowerCase(Locale.ROOT);
        Pattern phrase = low == null || low.length() < 4 ? null : Pattern.compile("(?<![a-z])" + Pattern.quote(low) + "(?![a-z])");
        List<String[]> byKey = new ArrayList<>(), byWords = new ArrayList<>();
        for (var e : data.entrySet()) {
            String k = e.getKey(), v = e.getValue(); if (v == null || v.length() < 12) continue;
            int at = k.indexOf(tok); if (at < 0 && (phrase == null || !has(v, low)) || words(v) < 3) continue;
            if (at >= 0 && (at + tok.length() == k.length() || k.charAt(at + tok.length()) == '.')) { if (!v.equalsIgnoreCase(shown)) byKey.add(new String[] {k, v}); continue; }
            if (phrase != null && v.length() >= 30 && words(v) >= 6 && phrase.matcher(v.toLowerCase(Locale.ROOT)).find()) byWords.add(new String[] {k, v});
        }
        java.util.function.Function<String[], Integer> mine = h -> h[0].contains(ns) ? 0 : 1; // (its own mod's text first)
        byKey.sort(java.util.Comparator.comparing(mine).thenComparing(h -> words(h[1]) >= 8 ? 0 : 1).thenComparing(h -> h[0])); // (what reads as a sentence before a setting's label)
        byWords.sort(java.util.Comparator.comparing(mine).thenComparing(h -> h[1].length()));
        Set<String> said = new HashSet<>(); String a = quote(byKey, 6, 700, said), b = quote(byWords, 4, 1000 - a.length(), said);
        return a.isEmpty() && b.isEmpty() ? "" : " The game's own text on it: " + a + (a.isEmpty() || b.isEmpty() ? "" : " | ") + b + ".";
    }

    /** The game's text that has all those words (for a look-up of something that is no item, block or mob by name: a process, a place). "" with none. */
    static String search(List<String> words) {
        Map<String, String> data = net.minecraft.locale.Language.getInstance().getLanguageData(); List<String[]> hits = new ArrayList<>();
        entries: for (var e : data.entrySet()) {
            String v = e.getValue(); if (v == null || v.length() < 30) continue; for (String w : words) if (!has(v, w)) continue entries; if (words(v) < 6) continue;
            hits.add(new String[] {e.getKey(), v});
        }
        hits.sort(java.util.Comparator.comparing(h -> h[1].length()));
        String q = quote(hits, 6, 1000, new HashSet<>());
        return q.isEmpty() ? "" : "The game's own text with those words: " + q + ".";
    }
    private static String modsSaid; // (the registries stand once the game is up)
    /** What of this world isn't vanilla's, for his prompts (ClaudeChat.truthFor): that it is modded (the biggest of the other mods by the game's own item registry; Knowledge.modsLine lists them all for his plans) and their plain blocks in his sight, by name (the ones he can work are Hands.inSight's). Nothing in a vanilla world. (Asked to mill wheat, a mod's millstone 4 blocks off, his planner answered "no flour in vanilla, sorry": nothing it was told said the world held more than vanilla: tools/request_bench.md, request 102 by chat.) */
    public static String worldLine(com.claudemod.entity.ClaudeEntity g) {
        if (modsSaid == null) {
            Map<String, Integer> n = new java.util.TreeMap<>();
            for (ResourceLocation k : BuiltInRegistries.ITEM.keySet()) if (!k.getNamespace().equals("minecraft") && !k.getNamespace().equals(ClaudeMod.MODID)) n.merge(k.getNamespace(), 1, Integer::sum);
            List<Map.Entry<String, Integer>> by = new ArrayList<>(n.entrySet()); by.sort((x, y) -> y.getValue() - x.getValue());
            StringBuilder sb = new StringBuilder(); int items = 0; for (var e : by) items += e.getValue();
            for (int k = 0; k < by.size() && k < 8; k++) sb.append(k == 0 ? "" : ", ").append(by.get(k).getKey()).append(" ").append(by.get(k).getValue());
            modsSaid = by.isEmpty() ? "" : "THIS WORLD IS MODDED (" + by.size() + " other mod(s) add " + items + " items vanilla doesn't have; the biggest: " + sb + (by.size() > 8 ? ", and more" : "") + "). Their things are as real here as vanilla's: never answer from vanilla alone that a thing doesn't exist or can't be made. look_up <name or a few words> reads the game's own data and text on a thing of theirs (how it's made, what it's for, how its machine is fed and worked): look up what you aren't sure of before you answer or plan; a name takes its mod's prefix (as the blocks in your sight are named below) when the bare one isn't found.\n";
        }
        if (modsSaid.isEmpty()) return "";
        ServerLevel level = g.serverLevel(); net.minecraft.core.BlockPos me = g.blockPosition(); Map<net.minecraft.world.level.block.Block, net.minecraft.core.BlockPos> near = new LinkedHashMap<>();
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(me.offset(-10, -3, -10), me.offset(10, 4, 10))) {
            var b = level.getBlockState(p).getBlock(); String ns = BuiltInRegistries.BLOCK.getKey(b).getNamespace(); if (ns.equals("minecraft") || ns.equals(ClaudeMod.MODID)) continue;
            if (Hands.usable(level, p, level.getBlockState(p)) > 0) continue; // (those are in BLOCKS YOU CAN USE: Hands.inSight)
            net.minecraft.core.BlockPos had = near.get(b); if (had != null && had.distSqr(me) <= p.distSqr(me)) continue;
            if (com.claudemod.entity.life.FarSight.seeCell(g, level, p) != null) near.put(b, p.immutable()); // (by his own eyes only)
        }
        List<Map.Entry<net.minecraft.world.level.block.Block, net.minecraft.core.BlockPos>> by = new ArrayList<>(near.entrySet()); by.sort(java.util.Comparator.comparingDouble(e -> e.getValue().distSqr(me)));
        StringBuilder seen = new StringBuilder();
        for (int k = 0; k < by.size() && k < 10; k++) { var e = by.get(k); net.minecraft.core.BlockPos p = e.getValue();
            seen.append(k == 0 ? "" : "; ").append(BuiltInRegistries.BLOCK.getKey(e.getKey())).append(" ").append((int) Math.round(Math.sqrt(p.distSqr(me)))).append(" ").append(com.claudemod.entity.life.Perception.compassOf(net.minecraft.world.phys.Vec3.atCenterOf(p).subtract(g.position()))); }
        return modsSaid + "OTHER MODS' PLAIN BLOCKS IN YOUR SIGHT (ores, frames and the like, within 10 blocks; use_on, toss and look_up take these names; the ones with a window or a state of their own are under BLOCKS YOU CAN USE): " + (seen.length() == 0 ? "none" : seen) + ".\n";
    }
}
