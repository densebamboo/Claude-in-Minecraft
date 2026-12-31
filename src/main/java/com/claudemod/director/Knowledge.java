package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.claudemod.ClaudeMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * What a thing is and where it comes from, read from the game itself (its registries, recipes, loot tables and tags), never from a
 * list in here: so it holds for another mod's items, blocks and mobs the same as for vanilla's (the user 12-04: "universal mod
 * support"). A name is found in any namespace; a card is what a player looks up in a recipe book or a wiki, for his planner to plan
 * from; a raw thing no recipe makes is traced to the block that drops it and the pick that block takes (Procure's last resort).
 */
public final class Knowledge {
    private Knowledge() {}

    /** A name as they or his planner say it: "create:shaft" as given; "oak_log" vanilla's first; else the one thing of that name any mod has. */
    static <T> T find(Registry<T> reg, String name) {
        if (name == null) return null;
        String t = name.trim().toLowerCase().replace(' ', '_');
        if (t.isEmpty()) return null;
        ResourceLocation rl = t.contains(":") ? ResourceLocation.tryParse(t) : ResourceLocation.tryBuild("minecraft", t);
        if (rl == null) return null;
        if (reg.containsKey(rl)) return reg.get(rl);
        if (t.contains(":") || !modded()) return null; // (no other mod's things in the game: a bare name is vanilla's or nothing)
        for (ResourceLocation k : reg.keySet()) if (k.getPath().equals(t)) return reg.get(k); // (another mod's: its path alone names it)
        return null;
    }
    private static Boolean modded;
    /** Another mod's things are in this game (so a bare name may be one of theirs). */
    static boolean modded() {
        if (modded == null) { boolean m = false; for (Registry<?> r : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE)) for (ResourceLocation k : r.keySet()) if (!k.getNamespace().equals("minecraft") && !k.getNamespace().equals(ClaudeMod.MODID)) { m = true; break; } modded = m; }
        return modded;
    }
    /** Every thing a name can mean, vanilla's first: a bare name that two mods have is both ("hamburger" was createfood's with 32 of farmersdelight's before him, 01:13:11 12-22; stage 2919). */
    static <T> List<T> named(Registry<T> reg, String name) {
        T one = find(reg, name); String t = name == null ? "" : name.trim().toLowerCase().replace(' ', '_'); if (one == null) return List.of();
        List<T> all = new ArrayList<>(List.of(one)); if (!t.contains(":") && modded()) for (ResourceLocation k : reg.keySet()) if (k.getPath().equals(t) && reg.get(k) != one) all.add(reg.get(k));
        return all;
    }
    /** By its id or by what's written on it, as a player reads it (one mod's "Steel Ingot" is steel_ingot, another's ingot_steel). Vanilla's stays first; else those there's a way to in this game. */
    public static List<Item> itemsNamed(String name) {
        String t = name == null ? "" : name.trim().toLowerCase().replace(' ', '_'); var had = found.get(t); if (had != null) return had;
        List<Item> all = named(BuiltInRegistries.ITEM, t).stream().filter(i -> i != Items.AIR).toList();
        if (!t.isEmpty() && !t.contains(":") && modded() && (all.isEmpty() || !vanilla(BuiltInRegistries.ITEM.getKey(all.get(0))))) {
            var lang = net.minecraft.locale.Language.getInstance(); Set<Item> both = new LinkedHashSet<>(all); for (Item i : BuiltInRegistries.ITEM) if (lang.getOrDefault(i.getDescriptionId()).toLowerCase().replace(' ', '_').equals(t)) both.add(i);
            all = both.size() < 2 ? List.copyOf(both) : bestFirst(t, both); }
        if (all.isEmpty() && t.contains(":")) { var k = ResourceLocation.tryParse(t); if (k != null) { var words = Set.copyOf(List.of(k.getPath().split("_"))); all = BuiltInRegistries.ITEM.keySet().stream().filter(i -> i.getNamespace().equals(k.getNamespace()) && i.getPath().length() == k.getPath().length() && Set.copyOf(List.of(i.getPath().split("_"))).equals(words)).map(BuiltInRegistries.ITEM::get).toList(); } } // (12-28 23:11:09: asked for a metal as x_ingot, which is ingot_x there, he got a page of the quest book)
        found.put(t, all); return all;
    }
    private static boolean vanilla(ResourceLocation k) { return k.getNamespace().equals("minecraft"); }
    /** What each name he used stands for; forgotten as new loot tables and recipes come in. */ private static final Map<String, List<Item>> found = new java.util.concurrent.ConcurrentHashMap<>();
    /** A pack with three mods' steel leaves one of them its recipes: first what there's a way to, then what a recipe takes, then the one with the most ways. */
    private static List<Item> bestFirst(String t, Set<Item> all) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); if (server == null) return List.copyOf(all); ServerLevel level = server.overworld(); index(level); long t0 = System.nanoTime();
        Map<Item, Integer> ways = new HashMap<>(); Set<Item> used = new HashSet<>();
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) { if (Lore.own(h.value())) continue; ItemStack res; try { res = h.value().getResultItem(level.registryAccess()); } catch (RuntimeException e) { continue; }
            for (Item i : all) if (res.is(i)) ways.merge(i, 1, Integer::sum); else if (!res.isEmpty() && !used.contains(i)) for (Ingredient in : h.value().getIngredients()) if (in.test(new ItemStack(i))) { used.add(i); break; } }
        for (Lore.Made m : Lore.recipes(level)) for (Item i : all) if (m.out().contains(i)) ways.merge(i, 1, Integer::sum); else if (!used.contains(i) && m.uses(new ItemStack(i))) used.add(i);
        for (Item i : all) if (fromMobs.containsKey(i) || fromBlocks.getOrDefault(i, List.of()).stream().anyMatch(b -> b.asItem() != i)) ways.merge(i, 1, Integer::sum);
        List<Item> out = all.stream().sorted(java.util.Comparator.comparing((Item i) -> !ways.containsKey(i)).thenComparing(i -> !used.contains(i)).thenComparing(i -> -ways.getOrDefault(i, 0))).toList();
        ClaudeMod.LOGGER.info("[Claude knowledge] \"{}\" can be: {}, {} ms (Knowledge.bestFirst)", t, out.stream().map(i -> id(i) + ", " + ways.getOrDefault(i, 0) + " way(s) to it" + (used.contains(i) ? "" : ", nothing takes it")).toList(), (System.nanoTime() - t0) / 1_000_000); return out;
    }
    /** Those his word for the item stands for first: item and block are one thing to him. */
    public static List<Block> blocksNamed(String name) {
        List<Block> all = named(BuiltInRegistries.BLOCK, name).stream().filter(b -> b != Blocks.AIR).toList(); if (all.isEmpty()) all = named(BuiltInRegistries.FLUID, name).stream().map(f -> f.defaultFluidState().createLegacyBlock().getBlock()).filter(b -> b != Blocks.AIR).distinct().toList(); if (name == null || name.contains(":") || !all.isEmpty() && vanilla(BuiltInRegistries.BLOCK.getKey(all.get(0)))) return all;
        Set<Block> both = new LinkedHashSet<>(); for (Item i : itemsNamed(name)) if (i instanceof BlockItem bi && !vanilla(BuiltInRegistries.ITEM.getKey(i))) both.add(bi.getBlock()); both.addAll(all); return List.copyOf(both);
    }
    /** An advancement by the name on its screen, or by its id: what a player reads there, and whether he has it. A hidden one shows nobody its text before it's done. Null: none of that name (BUGS N18; stage 2919). */
    static String advancement(com.claudemod.entity.ClaudeEntity g, String name) {
        String n = name.trim().toLowerCase().replaceAll("[ _]+", " "); if (n.isEmpty()) return null;
        for (var a : g.getServer().getAdvancements().getAllAdvancements()) {
            var d = a.value().display().orElse(null); if (d == null) continue; String title = d.getTitle().getString(), path = a.id().getPath();
            if (!title.trim().equalsIgnoreCase(n) && !a.id().toString().equals(name.trim().toLowerCase()) && !path.substring(path.lastIndexOf('/') + 1).replace('_', ' ').equals(n)) continue;
            boolean has = g.getAdvancements().getOrStartProgress(a).isDone(); var up = a.value().parent().map(p -> g.getServer().getAdvancements().get(p)).flatMap(p -> p.value().display()).orElse(null);
            return "\"" + title + "\" is an advancement (" + mod(a.id()) + "). " + (d.isHidden() && !has ? "It's a hidden one: nobody sees what it wants before they've done it." : d.getDescription().getString() + (d.getDescription().getString().endsWith(".") ? "" : ".") + (up == null ? "" : " It comes after \"" + up.getTitle().getString() + "\"."))
                + (has ? " You have it." : " You don't have it.");
        }
        return null;
    }
    /** Names in the game with that word in them (for "nothing called X": what they may have meant). */
    static String like(String name) {
        String t = name == null ? "" : name.trim().toLowerCase().replace(' ', '_'); if (t.contains(":")) t = t.substring(t.indexOf(':') + 1);
        List<String> out = new ArrayList<>(); if (t.length() < 3) return "";
        for (Registry<?> r : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE)) for (ResourceLocation k : r.keySet()) if (k.getPath().contains(t) && !out.contains(id(k)) && out.size() < 8) out.add(id(k));
        return out.isEmpty() ? "" : " (names with that in them: " + String.join(", ", out) + ")";
    }
    /** Every item, every block and creature that is none, of any mod and the game's own. */
    private static java.util.stream.Stream<ResourceLocation> things() { return called().keySet().stream(); }
    private record Called(net.minecraft.locale.Language in, Map<ResourceLocation, String> all) {} private static volatile Called called;
    /** Each of them, and in small letters its id and what's on its label. None of that changes while the game runs, and to put a big pack's 20,000 together for each question held the server up. */
    static Map<ResourceLocation, String> called() {
        var lang = net.minecraft.locale.Language.getInstance(); Called had = called; if (had != null && had.in == lang) return had.all; Map<ResourceLocation, String> all = new java.util.LinkedHashMap<>();
        for (Registry<?> r : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE)) for (ResourceLocation k : r.keySet()) all.computeIfAbsent(k, x -> (k + " " + lang.getOrDefault(k.toLanguageKey("item"), "") + " " + lang.getOrDefault(k.toLanguageKey("block"), "") + " " + lang.getOrDefault(k.toLanguageKey("entity"), "")).toLowerCase(java.util.Locale.ROOT));
        called = new Called(lang, all); return all;
    }
    /** Names cut at each "_": what comes behind a front, and what before an end. */
    private record Cuts(Map<String, Set<String>> ends, Map<String, Set<String>> fronts) {
        static Cuts of(java.util.stream.Stream<String> names) { var c = new Cuts(new HashMap<>(), new HashMap<>()); names.forEach(n -> { for (int i = n.indexOf('_'); i > 0; i = n.indexOf('_', i + 1)) { String a = n.substring(0, i), z = n.substring(i + 1); c.ends.computeIfAbsent(a, k -> new HashSet<>()).add(z); c.fronts.computeIfAbsent(z, k -> new HashSet<>()).add(a); } }); return c; }
        static Set<String> both(Map<String, Set<String>> a, Map<String, Set<String>> b, String k) { var x = a.getOrDefault(k, Set.of()); var y = b.getOrDefault(k, Set.of()); if (x.isEmpty() || y.isEmpty()) return x.isEmpty() ? y : x; var all = new HashSet<>(x); all.addAll(y); return all; }
    }
    private static Cuts plain; // (the game's own, always the same)
    /** Those names, short and none left out: what comes in the game's colours, woods or metals, or in the mod's own, stands once with its kinds. What goes before a name counts as such a kind where at least four ends take it that take six and more others. (165 mods' 20,700 things are 83,000 tokens that way; a page of one is some hundred) */
    public static List<String> folded(java.util.Collection<String> names) {
        Set<String> all = new java.util.TreeSet<>(); for (String n : names) all.add(n.replace('/', '_')); Cuts own = Cuts.of(all.stream()), game = plain == null ? plain = Cuts.of(things().filter(Knowledge::vanilla).map(ResourceLocation::getPath)) : plain;
        Map<String, List<String>> kinds = new java.util.TreeMap<>(); Set<String> out = new java.util.TreeSet<>();
        for (String n : all) { String end = null; for (int i = n.lastIndexOf('_'); i > 0 && end == null; i = n.lastIndexOf('_', i - 1)) if (Cuts.both(own.ends, game.ends, n.substring(0, i)).stream().filter(z -> Cuts.both(own.fronts, game.fronts, z).size() >= 6).count() >= 4) end = n.substring(i + 1); if (end == null) out.add(n); else kinds.computeIfAbsent(end, k -> new ArrayList<>()).add(n.substring(0, n.length() - end.length() - 1)); }
        kinds.forEach((z, l) -> { if (l.size() == 1) { out.add(l.get(0) + "_" + z); return; } if (out.remove(z)) l.add(0, "plain"); out.add(z + (l.size() > 5 ? " (" + l.size() + " kinds)" : " (" + String.join(", ", l) + ")")); }); return List.copyOf(out);
    }
    private static String cut(String list, int max) { int i = list.length() <= max ? -1 : list.lastIndexOf(", ", max); return i < 0 ? list : list.substring(0, i) + ", and " + (list.substring(i + 2).split(", ").length) + " more: `know` with the mod's name and a word (its name and \"wheel\") shows those of that word"; }
    /** All that has each of those words in its id or on its label, by mod, as a recipe viewer's search has it. Nothing has them all: what has at least half of them, and which it hasn't, so one wrong word hides nothing. "" for nothing. */
    static String having(List<String> words) {
        Map<List<String>, Map<String, List<String>>> by = new HashMap<>(); var w = words.stream().map(x -> x.toLowerCase(java.util.Locale.ROOT)).toList(); if (w.stream().allMatch(x -> x.length() < 3)) return "";
        called().forEach((k, is) -> { var not = w.stream().filter(x -> !is.contains(x)).toList();
            if (not.size() * 2 <= w.size()) by.computeIfAbsent(not, x -> new java.util.TreeMap<>()).computeIfAbsent(k.getNamespace(), x -> new ArrayList<>()).add(k.getPath()); });
        var all = by.get(List.<String>of()); if (all != null) return "Everything with that in its name: " + cut(listed(all), 4000) + ".";
        var near = by.keySet().stream().filter(not -> by.keySet().stream().noneMatch(x -> x.size() < not.size() && not.containsAll(x)) && by.get(not).values().stream().mapToInt(List::size).sum() <= 40).sorted(java.util.Comparator.comparingInt((List<String> not) -> not.size()).thenComparing(Object::toString)).limit(4).map(not -> "without \"" + String.join(" ", not) + "\": " + listed(by.get(not))).toList();
        return near.isEmpty() ? "" : "Nothing has all of that in its name; " + String.join("; ", near) + ".";
    }
    private static String listed(Map<String, List<String>> by) { return String.join("; ", by.entrySet().stream().map(e -> e.getKey() + ": " + String.join(", ", folded(e.getValue()))).toList()); }
    /** What else goes by a word of that thing's name, where that's a dozen at most: "ingot" says nothing, "saw" leads to a better one. (Main, 12-31: he looked up the one he knew, and nothing there told of its bigger cousin he had been asked for. Stage 3983) */
    static String near(String asked) {
        var m = RECIPES.matcher(asked.strip().toLowerCase(java.util.Locale.ROOT)); Item i = item((m.matches() ? m.group(2).strip() : asked).replace(' ', '_')); if (i == null) return ""; var id = BuiltInRegistries.ITEM.getKey(i); Set<String> out = new LinkedHashSet<>();
        for (String w : id.getPath().split("[_/]")) { if (w.length() < 4) continue; var l = things().filter(k -> !k.equals(id) && ("_" + k.getPath().replace('/', '_') + "_").contains("_" + w + "_")).limit(13).map(Knowledge::id).toList(); if (l.size() < 13) out.addAll(l); }
        return out.isEmpty() ? "" : " Near it by name: " + String.join(", ", out) + ".";
    }
    /** For his instructions: which mods there are. Without it he only knew of those he ran into. */
    public static String present() { var s = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); String ids = s == null ? "" : modIds(s); return ids.isEmpty() ? "" : "- The mods here that bring things of their own (`know` and one of these is its page, with every thing it has; `know` and a word is every thing with that in its name): " + ids + ".\n"; }
    public static Item item(String name) { var all = itemsNamed(name); return all.isEmpty() ? null : all.get(0); }
    public static Block block(String name) { var all = blocksNamed(name); return all.isEmpty() ? null : all.get(0); }
    public static EntityType<?> entity(String name) { return find(BuiltInRegistries.ENTITY_TYPE, name); }

    /** The tags a general word names, in any namespace ("bed" -> minecraft:beds, "wool", "ore" -> c:ores): the game's own lists of a kind, every mod's things in them. */
    static <T> List<net.minecraft.tags.TagKey<T>> tags(Registry<T> reg, String name) {
        String t = name == null ? "" : name.trim().toLowerCase().replace(' ', '_').replaceFirst("^#", ""), w = t.substring(t.indexOf(':') + 1);
        return w.length() < 3 ? List.of() : reg.getTagNames().filter(k -> { String p = k.location().getPath(); return p.equals(w) || p.equals(w + "s") || p.equals(w + "es"); }).toList();
    }
    /** What a word names: the one thing of that name, else everything in the tags of that name; null: neither (rr-audit 18:13:44 12-21: "find bed -> nothing called that in this game"). */
    public static java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> blocks(String name) { var b = blocksNamed(name); return b.isEmpty() ? kind(name) : s -> b.contains(s.getBlock()); }
    /** The kind of that name alone, every mod's in it, for when the very thing isn't there: another mod's loot chest is a chest to a player; null: no such kind. */
    public static java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> kind(String name) { var k = tags(BuiltInRegistries.BLOCK, name); return k.isEmpty() ? null : s -> k.stream().anyMatch(s::is); }
    public static java.util.function.Predicate<net.minecraft.world.item.ItemStack> items(String name) { var all = itemsNamed(name); if (all.size() > 1) return s -> all.contains(s.getItem()); Item i = ClaudeLife.item(name); if (i != null) return s -> s.is(i); var k = tags(BuiltInRegistries.ITEM, name); return k.isEmpty() ? null : s -> k.stream().anyMatch(s::is); }
    public static java.util.function.Predicate<EntityType<?>> entities(String name) { var e = named(BuiltInRegistries.ENTITY_TYPE, name); if (!e.isEmpty()) return e::contains; var k = tags(BuiltInRegistries.ENTITY_TYPE, name); return k.isEmpty() ? null : x -> k.stream().anyMatch(x::is); }

    /** The name his steps use: vanilla's bare ("oak_log"), another mod's with its namespace ("create:shaft"). */
    static String id(ResourceLocation k) { return k.getNamespace().equals("minecraft") ? k.getPath() : k.toString(); }
    public static String id(Item i) { return id(BuiltInRegistries.ITEM.getKey(i)); }
    /** With the name it bears where that says more than its kind's: which wood, which potion, what an anvil wrote on it. (12-24 18:03: a chest of another wood than he was asked for, and all he had read was the item's id) */
    public static String id(ItemStack s) { return id(s.getItem()) + bears(s); }
    private static String bears(ItemStack s) { String n = s.getHoverName().getString(); return n.equals(new ItemStack(s.getItem()).getHoverName().getString()) ? "" : " \"" + n + "\""; }
    public static String id(Block b) { return id(BuiltInRegistries.BLOCK.getKey(looks(b))); }
    /** As it stands there: water that runs goes by the game's own name for it, and so does any mod's. A bucket takes none of that. */
    public static String id(net.minecraft.world.level.block.state.BlockState s) { return s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && !s.getFluidState().isSource() ? id(BuiltInRegistries.FLUID.getKey(s.getFluidState().getType())) : id(s.getBlock()); }
    /** What it is to whoever sees it: a stone with a silverfish in it looks like any other. */
    public static Block looks(Block b) { return b instanceof net.minecraft.world.level.block.InfestedBlock i ? i.getHostBlock() : b; }
    public static String id(EntityType<?> e) { return id(BuiltInRegistries.ENTITY_TYPE.getKey(e)); }
    private static final Map<EntityType<?>, String> BREEDING = new HashMap<>();
    /** What an animal is bred with and walks after, read off the game itself (its own isFood over every item, its own goals): a mod's animals the same way. Empty: not an animal, or nothing feeds it. */
    static String breeding(ServerLevel level, EntityType<?> type) {
        return BREEDING.computeIfAbsent(type, t -> {
            try { if (!(t.create(level) instanceof net.minecraft.world.entity.animal.Animal a)) return "";
                List<String> food = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) if (i != Items.AIR && food.size() < 8 && a.isFood(new ItemStack(i))) food.add(id(i));
                if (food.isEmpty()) return "";
                boolean follows = a.goalSelector.getAvailableGoals().stream().anyMatch(x -> x.getGoal() instanceof net.minecraft.world.entity.ai.goal.TemptGoal);
                return "Bred with " + String.join(", ", food) + ": two grown ones each fed one make a young one, each of the pair is ready again 5 min later, and the young one is grown in 20 min (fed, sooner). "
                    + (follows ? "It walks after a player within 10 blocks who holds that food in either hand, for as long as it is held. " + (a.getBbWidth() > 0.5f ? String.format(java.util.Locale.ROOT, "It is %.1f wide: through a 1-block gap one at a time, and a herd pressing at one jams there, two side by side holding each other out; an opening 2 wide lets a herd through. ", a.getBbWidth()) : "") : "");
            } catch (RuntimeException e) { return ""; } }); // (a mob that can't be made off the world: no word on it)
    }
    static String mod(ResourceLocation k) {
        if (k.getNamespace().equals("minecraft")) return "vanilla";
        return net.neoforged.fml.ModList.get().getModContainerById(k.getNamespace()).map(c -> c.getModInfo().getDisplayName()).orElse(k.getNamespace());
    }

    /** The mods whose things are in this game, for his situation (null: vanilla only). */
    public static String modsLine() {
        var srv = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); if (srv == null || roster(srv).isEmpty()) return null; // (the list itself rides in his system prompt, cached: MODS IN THIS GAME)
        return "MODS: the list is in your instructions (MODS IN THIS GAME); their items, blocks, mobs and machines are real things here like any other: look_up <name> tells you how one is made or where it drops, look_up <mod id> what that mod adds; name them with the mod's id in front, like create:shaft\n";
    }

    // ------------------------------------------------------------------ the mods in this game: his planner's roster, look_up mods and look_up <mod>

    private static Object rosterFor; private static String roster = ""; private static Map<String, int[]> rosterN = Map.of();
    private static final String[] KINDS = {"mobs", "items", "blocks", "dimensions", "structures"};
    /** What each namespace adds (mobs, items, blocks, dimensions, structures), read off the registries; vanilla's and his own left out. */
    private static Map<String, int[]> perNamespace(net.minecraft.server.MinecraftServer server) {
        Map<String, int[]> n = new java.util.TreeMap<>();
        for (ResourceLocation k : BuiltInRegistries.ENTITY_TYPE.keySet()) n.computeIfAbsent(k.getNamespace(), x -> new int[5])[0]++;
        for (ResourceLocation k : BuiltInRegistries.ITEM.keySet()) n.computeIfAbsent(k.getNamespace(), x -> new int[5])[1]++;
        for (ResourceLocation k : BuiltInRegistries.BLOCK.keySet()) n.computeIfAbsent(k.getNamespace(), x -> new int[5])[2]++;
        for (var k : server.levelKeys()) n.computeIfAbsent(k.location().getNamespace(), x -> new int[5])[3]++;
        server.registryAccess().registry(Registries.STRUCTURE).ifPresent(r -> { for (ResourceLocation k : r.keySet()) n.computeIfAbsent(k.getNamespace(), x -> new int[5])[4]++; });
        n.remove("minecraft"); n.remove(ClaudeMod.MODID);
        return n;
    }
    private static String counts(int[] v) { List<String> p = new ArrayList<>(); for (int i = 0; i < 5; i++) if (v[i] > 0) p.add(v[i] + " " + (v[i] == 1 ? KINDS[i].substring(0, KINDS[i].length() - 1) : KINDS[i])); return p.isEmpty() ? "nothing registered" : String.join(", ", p); }
    /** A mod's description to its first sentence, at most max characters. */
    private static String blurb(String d, int max) { if (d == null) return ""; String s = d.replaceAll("\\s+", " ").trim(); int dot = s.indexOf(". "); if (dot > 0) s = s.substring(0, dot + 1); return s.length() <= max ? s : s.substring(0, max - 3).trim() + "..."; }
    /**
     * The game's mod list for his planner, read once per server: each namespace with things of its own, its mod's name and version and
     * a line of its description (ModList), what it adds by kind; the mods with nothing registered (libraries, tweaks) on one line. ""
     * in a vanilla game. The user 12-20: "he should know what mods are in the game" - so the planner brings its own knowledge of a mod
     * it recognises, at no extra call (it rides in the cached system prompt).
     */
    /** Those mods, each with how many things. */ public static Map<String, Integer> mods(net.minecraft.server.MinecraftServer server) { roster(server); Map<String, Integer> n = new java.util.TreeMap<>(); rosterN.forEach((k, v) -> n.put(k, v[0] + v[1] + v[2])); return n; }
    /** Just the ids of the mods with things of their own in this game. */
    public static String modIds(net.minecraft.server.MinecraftServer server) { roster(server); return String.join(", ", rosterN.keySet()); }
    public static String roster(net.minecraft.server.MinecraftServer server) {
        if (server == null) return "";
        if (rosterFor == server) return roster;
        Map<String, int[]> n = perNamespace(server); rosterN = n; rosterFor = server;
        if (n.isEmpty()) return roster = "";
        StringBuilder sb = new StringBuilder("MODS IN THIS GAME (the game's own mod list and what each adds here; what you know of a mod you recognise holds while look_up <its id> and what you see agree with it):\n");
        for (var e : n.entrySet()) { var c = net.neoforged.fml.ModList.get().getModContainerById(e.getKey());
            sb.append("- ").append(e.getKey());
            if (c.isPresent()) sb.append(" \"").append(c.get().getModInfo().getDisplayName()).append("\" ").append(c.get().getModInfo().getVersion());
            sb.append(": ").append(counts(e.getValue()));
            String b = c.map(m -> blurb(m.getModInfo().getDescription(), 70)).orElse(""); sb.append(c.isEmpty() ? " (no mod of that id: another mod's or a datapack's)" : b.isEmpty() ? "" : " - " + b).append("\n"); }
        List<String> rest = new ArrayList<>(); for (var m : net.neoforged.fml.ModList.get().getMods()) if (!n.containsKey(m.getModId()) && !m.getModId().equals("minecraft") && !m.getModId().equals(ClaudeMod.MODID)) rest.add(m.getModId());
        if (!rest.isEmpty()) sb.append("- loaded with nothing of their own registered (libraries, tweaks): ").append(String.join(", ", rest)).append("\n");
        roster = sb.toString(); ClaudeMod.LOGGER.info("[Claude mods] the roster: {} namespace(s) with things of their own, {} more loaded, {} characters (Knowledge.roster)", n.size(), rest.size(), roster.length());
        return roster;
    }
    static java.util.stream.Stream<net.neoforged.neoforgespi.language.IModInfo> others() { return net.neoforged.fml.ModList.get().getMods().stream().filter(m -> !Set.of("minecraft", "neoforge", ClaudeMod.MODID).contains(m.getModId())); }
    private static String named(net.neoforged.neoforgespi.language.IModInfo m, int max) { String id = m.getModId(), n = m.getDisplayName(), b = blurb(m.getDescription(), max); return id + (n.replaceAll("[^A-Za-z0-9]", "").equalsIgnoreCase(id.replaceAll("[^A-Za-z0-9]", "")) ? "" : " \"" + n + "\"") + (b.isEmpty() ? "" : ": " + b); }
    /**
     * know "mods": every mod in this game. Those with nothing of their own registered tell in their own words what they do: just they change how the game goes, and no item or mob leads him to them.
     * (Coop world 12-24: he was told the list is in his instructions, where it isn't, and those stood nowhere but by id, as "libraries, tweaks".)
     */
    public static String modList(net.minecraft.server.MinecraftServer server) {
        roster(server); var has = rosterN; List<String> by = new ArrayList<>(), lib = new ArrayList<>();
        others().filter(m -> !has.containsKey(m.getModId())).sorted(java.util.Comparator.comparing(m -> m.getModId())).forEach(m -> { if (m.getOwningFile().getFile().getDiscoveryAttributes().parent() == null) by.add("- " + named(m, 100)); else lib.add(m.getModId()); });
        return has.isEmpty() && by.isEmpty() && lib.isEmpty() ? "No mods: this is a vanilla game." : "\"know\" and a mod's id says more of it, \"code of\" and its id how it goes about it.\nWith things of their own: " + String.join(", ", has.keySet()) + (by.isEmpty() ? "" : "\nWith none, so what they do is in how the game goes:\n" + String.join("\n", by)) + (lib.isEmpty() ? "" : "\nBrought along inside another mod: " + String.join(", ", lib));
    }
    /** The mods somebody put in (none that came along inside another), each with its version. */
    public static Map<String, String> versions() { var all = new java.util.TreeMap<String, String>(); others().filter(m -> m.getOwningFile().getFile().getDiscoveryAttributes().parent() == null).forEach(m -> all.put(m.getModId(), m.getVersion().toString())); return all; }
    /** What's another in the game's mods than those were; "" for nothing. (Main, 12-31: asked what's new in the update, he had no way to tell. Stage 3986) */
    public static String changed(Map<String, String> was) {
        var now = versions(); List<String> in = new ArrayList<>(), up = new ArrayList<>(), out = was.keySet().stream().filter(k -> !now.containsKey(k)).sorted().toList();
        others().sorted(java.util.Comparator.comparing(m -> m.getModId())).forEach(m -> { String v = now.get(m.getModId()), old = was.get(m.getModId()); if (v == null || v.equals(old)) return; if (old == null) in.add(named(m, 80)); else up.add(m.getModId() + " " + old + " to " + v); });
        return in.isEmpty() && up.isEmpty() && out.isEmpty() ? "" : "This game's mods aren't as they were when you were last in it." + some("New", in) + some("Another version", up) + some("Gone", out) + (in.isEmpty() ? "" : " `know` and a mod's id says more of it.");
    }
    private static String some(String what, List<String> l) { return l.isEmpty() ? "" : " " + what + ": " + String.join("; ", l.subList(0, Math.min(20, l.size()))) + (l.size() > 20 ? " and " + (l.size() - 20) + " more" : "") + "."; }
    /** The mods in whose name or own words some of those words are, a rare one counting more, one in the name twice. "" with none. */
    static String modsWith(List<String> words) {
        var all = others().toList(); Map<net.neoforged.neoforgespi.language.IModInfo, Double> hit = new java.util.LinkedHashMap<>(); Map<net.neoforged.neoforgespi.language.IModInfo, String> own = new java.util.HashMap<>(); for (var m : all) own.put(m, " " + m.getDescription().toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", " "));
        for (String w : words) { if (w.length() < 3) continue; String k = w.toLowerCase(java.util.Locale.ROOT); final String s = k.substring(0, Math.min(k.length(), Math.max(4, k.length() - 3))); // (chopping, harvester: the end of a word goes)
            var name = all.stream().filter(m -> (m.getModId() + " " + m.getDisplayName()).toLowerCase(java.util.Locale.ROOT).contains(s)).toList(); var said = all.stream().filter(m -> own.get(m).contains(" " + s)).toList();
            Set<net.neoforged.neoforgespi.language.IModInfo> has = new java.util.HashSet<>(name); has.addAll(said); if (has.size() > 3 + all.size() / 10) continue; for (var m : has) hit.merge(m, (name.contains(m) ? 2.0 : 1.0) / has.size(), Double::sum); }
        return hit.isEmpty() ? "" : "Mods here with some of those words in their name or their own words: " + String.join("; ", hit.entrySet().stream().sorted((a, b) -> Double.compare(b.getValue(), a.getValue())).limit(5).map(e -> named(e.getKey(), 140)).toList()) + " (\"code of\" and its id shows how one goes about it)";
    }
    /** The id of the mod of that id or name; null: none. */
    public static String modNamed(String name) {
        String want = name.trim().toLowerCase(java.util.Locale.ROOT).replace(' ', '_'); if (rosterN.containsKey(want)) return want;
        return net.neoforged.fml.ModList.get().getMods().stream().filter(m -> !Set.of("minecraft", ClaudeMod.MODID).contains(m.getModId())).filter(m -> m.getModId().equals(want) || m.getDisplayName().toLowerCase(java.util.Locale.ROOT).replace(' ', '_').equals(want)).map(m -> m.getModId()).findFirst().orElse(null);
    }
    /** look_up <mod id or name>: what that mod adds, read off the game (its mobs by kind, its weapons, tools and armor, its dimensions and structures). Null: no namespace by that name. */
    static String modCard(ServerLevel level, String name) {
        roster(level.getServer()); String ns = modNamed(name); if (ns == null) return null;
        final String nsF = ns; var c = net.neoforged.fml.ModList.get().getModContainerById(ns);
        StringBuilder sb = new StringBuilder(ns); c.ifPresent(m -> sb.append(" \"").append(m.getModInfo().getDisplayName()).append("\" ").append(m.getModInfo().getVersion()).append(": ").append(blurb(m.getModInfo().getDescription(), 240)));
        if (!rosterN.containsKey(ns)) return sb + " It adds nothing of its own: what it does is in how the game goes, and \"code of " + ns + "\" shows it.";
        sb.append(" It adds ").append(counts(rosterN.get(ns))).append(".");
        Map<String, List<String>> monsters = new java.util.LinkedHashMap<>(); for (String s : List.of("Monsters that go for players on sight", "Monsters that leave players alone till one hits them", "Monsters whose data can't say whether they go for players")) monsters.put(s, new ArrayList<>()); List<List<String>> by = new ArrayList<>(monsters.values()); List<String> other = new ArrayList<>(); // (what each does, not its category: stage 2885)
        for (var e : BuiltInRegistries.ENTITY_TYPE.entrySet()) { var k = e.getKey().location(); if (!k.getNamespace().equals(nsF) || e.getValue().getCategory() == MobCategory.MISC) continue; MobCard mc = e.getValue().getCategory() == MobCategory.MONSTER ? MobCard.of(level, e.getValue()) : null; (e.getValue().getCategory() != MobCategory.MONSTER ? other : by.get(mc == null ? 2 : mc.start().ordinal())).add(k.getPath()); }
        monsters.forEach((what, l) -> { if (!l.isEmpty()) sb.append(" ").append(what).append(": ").append(String.join(", ", l.subList(0, Math.min(30, l.size())))).append(l.size() > 30 ? " and " + (l.size() - 30) + " more" : "").append("."); });
        if (!other.isEmpty()) sb.append(" Other creatures: ").append(String.join(", ", other.subList(0, Math.min(15, other.size())))).append(other.size() > 15 ? " and " + (other.size() - 15) + " more" : "").append(".");
        List<String> gear = new ArrayList<>(); for (var e : BuiltInRegistries.ITEM.entrySet()) { if (!e.getKey().location().getNamespace().equals(nsF) || gear.size() >= 15) continue; boolean[] g0 = {false}; new ItemStack(e.getValue()).getAttributeModifiers().forEach(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (a, m) -> g0[0] |= a.is(Attributes.ATTACK_DAMAGE)); for (var sl : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) new ItemStack(e.getValue()).getAttributeModifiers().forEach(sl, (a, m) -> g0[0] |= a.is(Attributes.ARMOR)); if (g0[0]) gear.add(e.getKey().location().getPath()); }
        if (!gear.isEmpty()) sb.append(" Weapons, tools and armor: ").append(String.join(", ", gear)).append(rosterN.get(ns)[1] > 0 ? " (some of them)" : "").append(".");
        List<String> dims = new ArrayList<>(); for (var k : level.getServer().levelKeys()) if (k.location().getNamespace().equals(ns)) dims.add(k.location().getPath()); if (!dims.isEmpty()) sb.append(" Dimensions: ").append(String.join(", ", dims)).append(".");
        String every = String.join(", ", folded(things().filter(k -> k.getNamespace().equals(nsF)).map(ResourceLocation::getPath).toList())); if (!every.isEmpty()) sb.append(" Everything it has, by name (the kinds of one thing together): ").append(cut(every, 9000)).append(".");
        sb.append(" look_up <any of its things> gives that one's card.");
        return sb.toString();
    }
    /** look_up's words that ask for the mod list itself ("mods", "mod list", "modpack", "what mods are in the game"). */
    public static boolean asksMods(String name) { String w = " " + name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", " ").trim() + " "; return w.matches(".* (mods|modlist|modpack|mod list|mod pack) .*"); }

    // ------------------------------------------------------------------ what drops what (every loot table, read once per data load)

    private static Object indexedFor; private static Map<Item, List<Block>> fromBlocks = Map.of(); private static Map<Item, List<EntityType<?>>> fromMobs = Map.of();
    private static Map<Block, Set<Item>> blockDrops = Map.of(); private static Map<EntityType<?>, Set<Item>> mobDrops = Map.of();

    static synchronized void index(ServerLevel level) {
        var regs = level.getServer().reloadableRegistries();
        if (indexedFor == regs) return;
        long t0 = System.nanoTime();
        var ops = regs.get().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        Map<Item, List<Block>> fb = new HashMap<>(); Map<Item, List<EntityType<?>>> fm = new HashMap<>(); Map<Block, Set<Item>> bd = new HashMap<>(); Map<EntityType<?>, Set<Item>> md = new HashMap<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            var key = b.getLootTable(); if (key == BuiltInLootTables.EMPTY) continue;
            Set<Item> d = drops(regs.getLootTable(key), ops); if (d.isEmpty()) continue;
            bd.put(b, d); for (Item i : d) fb.computeIfAbsent(i, k -> new ArrayList<>()).add(b);
        }
        for (EntityType<?> e : BuiltInRegistries.ENTITY_TYPE) {
            var key = e.getDefaultLootTable(); if (key == BuiltInLootTables.EMPTY) continue;
            Set<Item> d = drops(regs.getLootTable(key), ops); if (d.isEmpty()) continue;
            md.put(e, d); for (Item i : d) fm.computeIfAbsent(i, k -> new ArrayList<>()).add(e);
        }
        fromBlocks = fb; fromMobs = fm; blockDrops = bd; mobDrops = md; indexedFor = regs; found.clear();
        ClaudeMod.LOGGER.info("[Claude knowledge] read {} block and {} mob loot tables in {} ms (Knowledge.index)", bd.size(), md.size(), (System.nanoTime() - t0) / 1_000_000);
    }

    /** Every item a loot table can give, read off its own data (its item and tag entries, however nested). */
    static Set<Item> drops(LootTable table, com.mojang.serialization.DynamicOps<JsonElement> ops) {
        Set<Item> out = new LinkedHashSet<>();
        try { LootTable.DIRECT_CODEC.encodeStart(ops, table).result().ifPresent(j -> walk(j, out)); } catch (RuntimeException e) { /* a table that won't write itself out: nothing known of it */ }
        return out;
    }
    private static void walk(JsonElement j, Set<Item> out) {
        if (j.isJsonArray()) { for (JsonElement e : j.getAsJsonArray()) walk(e, out); return; }
        if (!j.isJsonObject()) return;
        JsonObject o = j.getAsJsonObject();
        if (o.has("type") && o.has("name") && o.get("type").isJsonPrimitive() && o.get("name").isJsonPrimitive()) {
            String ty = o.get("type").getAsString(), nm = o.get("name").getAsString();
            if (ty.equals("minecraft:item")) { Item i = item(nm); if (i != null) out.add(i); }
            else if (ty.equals("minecraft:tag")) { ResourceLocation rl = ResourceLocation.tryParse(nm); if (rl != null) BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, rl)).ifPresent(hs -> hs.forEach(h -> out.add(h.value()))); }
        }
        for (var e : o.entrySet()) walk(e.getValue(), out);
    }

    /** The pick a block takes, as Procure counts them (0 wood, 1 stone, 2 iron, 3 diamond); -1: none needed, or no pick's job. */
    public static int pickTier(BlockState s) {
        if (!s.is(BlockTags.MINEABLE_WITH_PICKAXE)) return -1;
        if (s.is(BlockTags.NEEDS_DIAMOND_TOOL)) return 3;
        if (s.is(BlockTags.NEEDS_IRON_TOOL)) return 2;
        if (s.is(BlockTags.NEEDS_STONE_TOOL)) return 1;
        return s.requiresCorrectToolForDrops() ? 0 : -1;
    }
    private static final Item[] PICKS = {Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE};
    static String tool(BlockState s) {
        int t = pickTier(s);
        if (t >= 0) return (t == 2 ? "an " : "a ") + new String[] {"wooden", "stone", "iron", "diamond"}[t] + " pickaxe or better";
        String kind = s.is(BlockTags.MINEABLE_WITH_PICKAXE) ? "pickaxe" : s.is(BlockTags.MINEABLE_WITH_AXE) ? "axe" : s.is(BlockTags.MINEABLE_WITH_SHOVEL) ? "shovel" : s.is(BlockTags.MINEABLE_WITH_HOE) ? "hoe" : null;
        return kind == null ? "any tool or a bare hand" : "any tool (" + (kind.matches("[aeiou].*") ? "an " : "a ") + kind + " is quickest)";
    }

    /** Broken with a plain tool of the kind it takes (no silk touch), does this block give the item? Tried a few times: some drops are a chance. */
    static boolean givesPlain(ServerLevel level, Block b, Item item) { return givesPlain(level, b.defaultBlockState(), item); }
    private static boolean givesPlain(ServerLevel level, BlockState s, Item item) {
        int t = pickTier(s);
        ItemStack tool = new ItemStack(t >= 0 ? PICKS[t] : s.is(BlockTags.MINEABLE_WITH_AXE) ? Items.IRON_AXE : s.is(BlockTags.MINEABLE_WITH_SHOVEL) ? Items.IRON_SHOVEL : s.is(BlockTags.MINEABLE_WITH_HOE) ? Items.IRON_HOE : Items.IRON_PICKAXE);
        try { for (int k = 0; k < 24; k++) for (ItemStack d : Block.getDrops(s, level, BlockPos.ZERO, null, null, tool)) if (d.is(item)) return true; } catch (RuntimeException e) { return false; }
        return false;
    }

    /** Where a raw thing comes from when no recipe makes it: the block to dig up (its name as collect takes it) and the pick it takes. Null: no block gives it. */
    public record Raw(String skill, String target, int tier, String how, Block block) {}
    private static Object sourcesLoot, sourcesRecipes; private static final Map<Item, java.util.Optional<Raw>> sources = new HashMap<>(); private static Set<Item> recipeMade = Set.of();
    /** (kept per data load: asked of every member of a tag a recipe slot takes, and another mod's pack has hundreds of logs and tens of thousands of recipes: each ask scanned them all, a plan for a modded pickaxe ran minutes inside one tick: the pack benchmark, tools/request_bench.md, request 107) */
    public static Raw source(ServerLevel level, Item item) {
        index(level);
        var rm = level.getRecipeManager();
        if (sourcesLoot != indexedFor || sourcesRecipes != rm) { Set<Item> made = new HashSet<>();
            for (var h : rm.getRecipes()) { try { ItemStack r = h.value().getResultItem(level.registryAccess()); if (!r.isEmpty()) made.add(r.getItem()); } catch (RuntimeException e) { /* a recipe with no plain result */ } }
            recipeMade = made; sources.clear(); sourcesLoot = indexedFor; sourcesRecipes = rm; }
        java.util.Optional<Raw> known = sources.get(item);
        if (known == null) { known = java.util.Optional.ofNullable(source0(level, item)); sources.put(item, known); }
        return known.orElse(null);
    }
    /** Some recipe makes it. */
    public static boolean crafted(ServerLevel level, Block b) { source(level, b.asItem()); return recipeMade.contains(b.asItem()); }
    /** A block nobody can carry off and set down again: it drops nothing and no recipe makes it (a monster spawner, a vault), so where it stands no player put it. */
    public static boolean nobodys(ServerLevel level, Block b) { Item i = b.asItem(); if (i == net.minecraft.world.item.Items.AIR) return false; source(level, i); return !blockDrops.containsKey(b) && !recipeMade.contains(i); }
    private static Raw source0(ServerLevel level, Item item) {
        List<Block> cands = new ArrayList<>(fromBlocks.getOrDefault(item, List.of()));
        if (item instanceof BlockItem bi) { cands.remove(bi.getBlock()); if (!recipeMade.contains(item)) cands.add(0, bi.getBlock()); } // (the thing itself, dug up, first; never a block some recipe makes: a block of rubies isn't found lying about, and "9 rubies from a ruby block you collect" is no way to rubies)
        for (Block b : cands) {
            if (b.defaultDestroyTime() < 0 || !givesPlain(level, b, item)) continue;
            return new Raw("collect", BuiltInRegistries.BLOCK.getKey(b).getPath(), pickTier(b.defaultBlockState()), id(b) + " dug up with " + tool(b.defaultBlockState()), b);
        }
        for (EntityType<?> e : fromMobs.getOrDefault(item, List.of())) return new Raw("fight", BuiltInRegistries.ENTITY_TYPE.getKey(e).getPath(), -1, "dropped by " + id(e), null); // (no block gives it: the mob that drops it)
        return null;
    }

    // ------------------------------------------------------------------ where an ore lies (the game's own ore features)

    private static Object oreYFor; private static final Map<Block, Integer> oreYs = new HashMap<>(); private static final Map<Block, double[]> oreWs = new HashMap<>();
    /** How thick it lies at that level, by the same count as oreY: the ore blocks a chunk holds per layer there (each try a vein of its size), the 7 layers round it averaged. 0: no ore feature puts it there. */
    public static double orePerLayer(ServerLevel level, Block ore, int y) {
        if (oreY(level, ore) == null) return 0;
        double[] w = oreWs.get(ore); if (w == null) return 0;
        int k = y - level.getMinBuildHeight(), n = 0; double v = 0;
        for (int j = Math.max(0, k - 3); j <= Math.min(w.length - 1, k + 3); j++) { v += w[j]; n++; }
        return n == 0 ? 0 : v / n / 400.0;
    }
    /** The level a block lies thickest at in the rock, by the game's own ore features: each placed feature that puts it there has its placement rules run a few hundred times (how many tries a chunk, at what heights), each try weighted by the vein's size. The best y at or under 48 (a mine's levels; with none of it that low, the best anywhere), never down in the bedrock. Null: no ore feature places it. */
    public static Integer oreY(ServerLevel level, Block ore) { return oreY(level, level.getChunkSource().getGenerator(), ore); }
    /** (by the generator given: the level's own; in tests a real overworld's, the flat test world having no rock of its own) */
    public static Integer oreY(ServerLevel level, net.minecraft.world.level.chunk.ChunkGenerator gen, Block ore) {
        if (ore == null) return null;
        var reg = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        if (oreYFor != gen) { oreYs.clear(); oreWs.clear(); oreYFor = gen; }
        if (oreYs.containsKey(ore)) return oreYs.get(ore);
        int minY = level.getMinBuildHeight(), h = level.getHeight(); double[] w = new double[h]; boolean any = false;
        var ctx = new net.minecraft.world.level.levelgen.placement.PlacementContext(level, gen, java.util.Optional.empty()); var biomes = gen.getBiomeSource().possibleBiomes();
        var rnd = net.minecraft.util.RandomSource.create(42L); BlockPos origin = new BlockPos(0, minY, 0);
        for (var pf : reg) {
            if (!(pf.feature().value().config() instanceof net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration oc) || oc.targetStates.stream().noneMatch(t -> t.state.is(ore))) continue;
            long in = biomes.stream().filter(b -> b.value().getGenerationSettings().hasFeature(pf)).count(); if (in == 0) continue; // (no biome of this world grows it)
            double share = (double) in / biomes.size(); // (a feature of a few biomes only, the badlands' extra gold: weighed by how much of the world has it)
            for (int i = 0; i < 400; i++) {
                java.util.stream.Stream<BlockPos> st = java.util.stream.Stream.of(origin);
                for (var m : pf.placement()) if (m instanceof net.minecraft.world.level.levelgen.placement.CountPlacement || m instanceof net.minecraft.world.level.levelgen.placement.RarityFilter || m instanceof net.minecraft.world.level.levelgen.placement.InSquarePlacement || m instanceof net.minecraft.world.level.levelgen.placement.HeightRangePlacement) { final var mm = m; st = st.flatMap(p -> mm.getPositions(ctx, rnd, p)); } // (how often and how high: the rules that ask nothing of the world; biome and surface filters say where on the map, not what level)
                for (BlockPos p : (Iterable<BlockPos>) st::iterator) { int k = p.getY() - minY; if (k >= 0 && k < h) { w[k] += oc.size * share; any = true; } }
            }
        }
        Integer y = null;
        if (any) {
            int best = -1; double bv = 0;
            for (int cap : new int[] {48 - minY, h - 1}) { // (a mine's levels first)
                for (int k = 0; k <= Math.min(cap, h - 1); k++) { double v = 0; for (int j = Math.max(0, k - 3); j <= Math.min(h - 1, k + 3); j++) v += w[j]; if (v > bv) { bv = v; best = k; } }
                if (best >= 0) break;
            }
            y = Math.max(minY + 6, best + minY);
        }
        oreWs.put(ore, w); oreYs.put(ore, y);
        ClaudeMod.LOGGER.info("[Claude knowledge] {} lies thickest at y {} (Knowledge.oreY)", id(ore), y == null ? "nowhere in the rock: no ore feature places it" : y + " by its ore features");
        return y;
    }

    /** What a block gives when dug up plainly (the first thing its loot table gives that isn't itself); null: only itself, or nothing. */
    public static Item dropOf(ServerLevel level, Block b) { index(level); for (Item i : blockDrops.getOrDefault(b, Set.of())) if (i != b.asItem()) return i; return null; }

    /** What digging the block of that name plainly gives instead of itself (raw iron for iron ore, cobblestone for stone). Null: itself, or nothing. */
    public static Item insteadOf(ServerLevel level, String name) { Block b = block(name); return b == null || givesPlain(level, b, b.asItem()) ? null : dropOf(level, b); }

    /** Another mod's block by that name (null for vanilla's: those have his own tuned ways). */
    public static Block modBlock(String name) { Block b = name == null ? null : block(name); return b == null || BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("minecraft") ? null : b; }

    // ------------------------------------------------------------------ trades (the game's own trade tables and job blocks)

    /** One trade a villager can offer: who (its trade), the rank it comes at, what it hands over, what it takes. */
    private record Trade(String who, int rank, ItemStack gives, ItemStack takes, ItemStack takes2) {}
    private static List<Trade> trades; private static Map<String, String> jobBlocks = Map.of();
    private static final String[] RANKS = {"", "novice", "apprentice", "journeyman", "expert", "master"};
    /** Every trade the game's villagers can offer and each trade's job block, read off the game's own tables once (another mod's with them). An offer is drawn from each listing as a villager draws it; the map sellers are left out (drawing one searches the world for its structure). */
    /** True while this thread reads the trade tables: a map seller's draw then searches nothing (MapSearchMixin). Thread-local and set only in trades()' try/finally, so a throw can't leave every cartographer's and loot map's search off. */
    public static boolean readingTrades() { return READING.get(); }
    private static final ThreadLocal<Boolean> READING = ThreadLocal.withInitial(() -> Boolean.FALSE);
    /** Map searches a trade draw asked for and was spared (MapSearchMixin): what reading the tables would have searched. */
    public static int mapSearchesKept;
    private static List<Trade> trades(ServerLevel level) {
        if (trades != null) return trades;
        List<Trade> out = new ArrayList<>(); Map<String, String> jobs = new HashMap<>();
        var trader = EntityType.VILLAGER.create(level); var rnd = net.minecraft.util.RandomSource.create(7L);
        var pois = BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders().toList();
        READING.set(Boolean.TRUE); try { // (drawing an offer to read it: no map's structure searched; rr-audit 05:11 12-20, a villager pack's explorer map hung the server 18 min)
        for (var e : net.minecraft.world.entity.npc.VillagerTrades.TRADES.entrySet()) {
            String who = id(BuiltInRegistries.VILLAGER_PROFESSION.getKey(e.getKey()));
            List<String> blocks = new ArrayList<>();
            for (var poi : pois) if (e.getKey().heldJobSite().test(poi)) for (BlockState bs : poi.value().matchingStates()) { String b = id(bs.getBlock()); if (!blocks.contains(b)) blocks.add(b); }
            if (!blocks.isEmpty()) jobs.put(who, String.join(" or ", blocks));
            for (var lv : e.getValue().int2ObjectEntrySet()) for (var listing : lv.getValue()) {
                if (listing == null || listing.getClass().getSimpleName().contains("TreasureMap")) continue;
                try { var offer = listing.getOffer(trader, rnd); if (offer != null) out.add(new Trade(who, lv.getIntKey(), offer.getResult(), offer.getBaseCostA(), offer.getCostB())); } catch (RuntimeException ex) { /* a listing that needs more than a villager to draw: left out */ }
            }
        }
        } finally { READING.set(Boolean.FALSE); }
        if (trader != null) trader.discard();
        out.sort(java.util.Comparator.comparingInt(Trade::rank)); // (the trades a fresh villager has first)
        jobBlocks = jobs; trades = out;
        ClaudeMod.LOGGER.info("[Claude knowledge] {} villager trades over {} trades with a job block, read off the game's tables (Knowledge.trades)", out.size(), jobs.size());
        return out;
    }
    private static String stack(ItemStack s) { return s.getCount() + " " + id(s); }
    private static String rank(Trade t) { return t.rank >= 1 && t.rank <= 5 ? RANKS[t.rank] : "rank " + t.rank; }
    /** What stands with every word out of the trade tables: a pack puts its own shops in their place, and the tables never hear of it. */
    static final String LISTS = "by the game's own lists";
    public static String tradesOf(ServerLevel level, Item item) { return tradesOf(level, item, true); }
    /** What villagers trade for an item, by the game's own tables: who sells it and for what (and what that same trade pays emeralds for), who takes it and what for; each trade's job block. "" with none. Not priced: this world's traders ask something else (Mind.ownPrices). */
    private static String tradesOf(ServerLevel level, Item item, boolean priced) {
        List<String> sell = new ArrayList<>(), buy = new ArrayList<>(); Set<String> whos = new LinkedHashSet<>();
        for (Trade t : trades(level)) {
            if (t.gives.is(item) && sell.size() < 4) { sell.add("a " + t.who + " (" + rank(t) + ") sells " + stack(t.gives) + (!priced ? "" : " for " + stack(t.takes) + (t.takes2.isEmpty() ? "" : " and " + stack(t.takes2)))); whos.add(t.who); }
            else if ((t.takes.is(item) || t.takes2.is(item)) && buy.size() < 4) { buy.add("a " + t.who + " (" + rank(t) + ") " + (!priced ? "takes it" : "gives " + stack(t.gives) + " for " + stack(t.takes) + (t.takes2.isEmpty() ? "" : " and " + stack(t.takes2)))); whos.add(t.who); }
        }
        if (sell.isEmpty() && buy.isEmpty()) return "";
        List<String> pays = new ArrayList<>(); // (how the seller is paid: what the same trade hands emeralds over for, the first ranks first)
        if (priced && !sell.isEmpty() && item != Items.EMERALD) for (Trade t : trades(level)) if (t.gives.is(Items.EMERALD) && t.takes2.isEmpty() && whos.contains(t.who) && pays.size() < 3) pays.add(stack(t.takes) + " to a " + t.who + " (" + rank(t) + ") for " + stack(t.gives));
        List<String> jobs = new ArrayList<>(); for (String w : whos) if (jobBlocks.containsKey(w)) jobs.add("a " + w + "'s is " + jobBlocks.get(w));
        return "Villagers trade it, " + LISTS + ": " + String.join("; ", sell) + (sell.isEmpty() || buy.isEmpty() ? "" : "; ") + String.join("; ", buy) + (pays.isEmpty() ? "" : ". Emeralds come from the same trade: " + String.join("; ", pays))
            + (jobs.isEmpty() ? "" : ". A villager's trade comes from its job block, and one with no job takes the trade of a free job block it can walk to " + JOB_TAKE + ": " + String.join(", ", jobs) + ". " + JOB_DRAW) + ". ";
    }
    private static final String JOB_TAKE = "(it has the job once it stands within 2 blocks of the block; one that can't walk, riding a minecart or a boat or boxed in, needs the block set down right beside it)";
    private static final String JOB_DRAW = "What a villager offers is drawn by chance from its trade's list when it takes the job (which enchantment a librarian's book holds, and its level, too); one never traded with gives its job up when its job block is gone and draws anew at the next; a trade with it locks the offers it has for good, so one trades only once it offers what is wanted";

    // ------------------------------------------------------------------ enchantments and villager trades by name
    /** Whether villager trades here are drawn by the trade-rebalance experiment. A test scene that draws the standard trades says so here; null: the world's own flag. */
    public static Boolean tradeRebalance;
    static boolean rebalance(ServerLevel level) { return tradeRebalance != null ? tradeRebalance : level.enabledFeatures().contains(net.minecraft.world.flag.FeatureFlags.TRADE_REBALANCE); }

    /**
     * look_up <enchantment>: its top level, what it goes on and where it comes from (the table, a librarian's book, loot), read
     * off the sets the game's data keeps it in. Null: no enchantment of that name. (Request bench 15 by chat, 01:45 12-12:
     * "look_up mending -> nothing called that in this game", then "mending's treasure-only, so no librarian sells it, sorry".)
     */
    static String enchant(ServerLevel level, String name) {
        for (var x : level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) {
            ResourceLocation k = x.key().location();
            if (!k.getPath().equals(name) && !k.toString().equals(name)) continue;
            Set<String> in = new java.util.TreeSet<>(); for (var tag : x.tags().toList()) in.add(tag.location().getPath());
            var items = x.value().definition().supportedItems(); List<String> some = new ArrayList<>(); for (var it : items) if (some.size() < 6) some.add(id(it.value()));
            StringBuilder sb = new StringBuilder(id(k)).append(": an enchantment (").append(mod(k)).append("), top level ").append(x.value().getMaxLevel())
                .append(", goes on ").append(items.unwrapKey().map(t -> "the " + t.location().getPath().replace("enchantable/", "").replace('_', ' ') + " kind of item").orElse("these items"))
                .append(" (").append(String.join(", ", some)).append(items.size() > some.size() ? " and " + (items.size() - some.size()) + " more" : "").append("). ");
            if (in.contains("curse")) sb.append("It is a curse. ");
            sb.append(in.contains("in_enchanting_table") ? "The enchanting table can give it. " : "The enchanting table never gives it" + (in.contains("treasure") ? " (a treasure enchantment)" : "") + ". ");
            if (!rebalance(level)) sb.append(in.contains("tradeable") ? "A librarian can sell its book: it is on the list a librarian's enchanted book is drawn from by chance" + (in.contains("double_trade_price") ? ", at double the price" : "") + " (look_up librarian). " : "No villager sells its book. ");
            else { List<String> kinds = new ArrayList<>(); for (String p : in) if (p.startsWith("trades/")) kinds.add(p.substring(7).replace('_', ' '));
                sb.append(kinds.isEmpty() ? "With this world's villager trade rebalance no librarian sells its book. " : "With this world's villager trade rebalance only a librarian of these villager kinds sells its book: " + String.join(", ", kinds) + ". "); }
            if (in.contains("on_random_loot")) sb.append("It also comes on randomly enchanted loot (books and gear in chests). ");
            return sb.append("A book's enchantment goes onto an item at an anvil.").toString();
        }
        return null;
    }
    /**
     * The cards of the enchantments and villager trades their words name: the chat knows what the game says of them before it
     * answers, as with the potions (brewsNamed). (Bench 15 by chat, 03:07 12-12: "heads up villagers dont normally sell mending,
     * its treasure only", said before any look_up, and no step taken.)
     */
    public static String named(ServerLevel level, String words) {
        String w = " " + (words == null ? "" : words.toLowerCase().replaceAll("[^a-z]+", " ")) + " ";
        List<String> cards = new ArrayList<>();
        for (var x : level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList()) { String p = x.key().location().getPath(); if (cards.size() < 6 && w.contains(" " + p.replace('_', ' ') + " ")) cards.add(enchant(level, p)); } // shortcut: a name that is also a plain word ("power the lamp") brings its card along, upgrade when one misleads a reply
        for (var e : BuiltInRegistries.VILLAGER_PROFESSION.entrySet()) { String p = e.getKey().location().getPath(), q = " " + p.replace('_', ' ');
            if (cards.size() < 8 && (w.contains(q + " ") || w.contains(q + "s "))) { String j = job(level, p, true); if (j != null) cards.add(j); } }
        return cards.isEmpty() ? "" : "WHAT THE GAME SAYS OF THE ENCHANTMENTS AND VILLAGER TRADES THEY NAMED (read off its data; say nothing of them that goes against it):\n" + String.join("\n", cards) + "\n";
    }
    /** The enchantments a librarian's enchanted book is drawn from, by the game's own sets. */
    private static String bookDraw(ServerLevel level) {
        var all = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().toList();
        if (!rebalance(level)) { List<String> n = new ArrayList<>(); for (var x : all) if (x.tags().anyMatch(k -> k.location().getPath().equals("tradeable"))) n.add(id(x.key().location())); java.util.Collections.sort(n);
            return "Its enchanted book holds one enchantment, drawn by chance from this list, at any of its levels: " + String.join(", ", n) + ". "; }
        Map<String, List<String>> by = new java.util.TreeMap<>();
        for (var x : all) for (var k : x.tags().toList()) { String p = k.location().getPath(); if (p.startsWith("trades/")) by.computeIfAbsent(p.substring(7).replace('_', ' '), q -> new ArrayList<>()).add(id(x.key().location())); }
        List<String> parts = new ArrayList<>(); for (var e : by.entrySet()) parts.add(e.getKey() + ": " + String.join(", ", e.getValue()));
        return "With this world's villager trade rebalance its enchanted book is drawn by the villager's kind (its biome): " + String.join("; ", parts) + ". ";
    }
    /** look_up <a villager's trade> ("librarian"): its job block, what it can offer at each rank, and for an enchanted book the enchantments it is drawn from; off the game's tables. Null: no trade of that name. */
    static String job(ServerLevel level, String name, boolean priced) {
        List<Trade> all = trades(level); // shortcut: the standard tables, in a trade-rebalance world too (its own table differs in places); read the experimental table when a world with it on matters
        if (!jobBlocks.containsKey(name) && all.stream().noneMatch(t -> t.who.equals(name))) return null;
        List<String> lines = new ArrayList<>(); boolean book = false;
        for (Trade t : all) { if (!t.who.equals(name)) continue; book |= t.gives.is(Items.ENCHANTED_BOOK);
            String l = rank(t) + ": " + (t.gives.is(Items.EMERALD) ? "takes " + (priced ? stack(t.takes) + " for " + stack(t.gives) : id(t.takes)) : "sells " + stack(t.gives) + (!priced ? "" : " for " + stack(t.takes) + (t.takes2.isEmpty() ? "" : " and " + stack(t.takes2))));
            if (!lines.contains(l) && lines.size() < 30) lines.add(l); }
        return name + ": a villager's trade (its job)" + (jobBlocks.containsKey(name) ? ", taken at its job block: " + jobBlocks.get(name) + " " + JOB_TAKE : "") + ". What it can offer " + LISTS + ", by rank (a villager holds a few of each rank's; prices vary): " + String.join("; ", lines) + ". " + (book ? bookDraw(level) : "") + JOB_DRAW + ".";
    }

    /** The trade a block gives a villager with no job ("" for a block that is no job block). */
    public static String jobOf(ServerLevel level, Block b) { trades(level); String n = id(b); for (var e : jobBlocks.entrySet()) if (java.util.Arrays.asList(e.getValue().split(" or ")).contains(n)) return e.getKey(); return ""; }

    // ------------------------------------------------------------------ the card

    private static String ings(List<Ingredient> list) {
        Map<String, Integer> n = new LinkedHashMap<>();
        for (Ingredient ing : list) {
            if (ing.isEmpty()) continue;
            ItemStack[] opts = ing.getItems(); if (opts.length == 0) continue;
            String k = id(opts[0].getItem()); if (opts.length > 1) k += " (or " + id(opts[1].getItem()) + (opts.length > 2 ? " and " + (opts.length - 2) + " more kinds" : "") + ")";
            n.merge(k, 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder(); for (var e : n.entrySet()) sb.append(sb.length() == 0 ? "" : " + ").append(e.getValue()).append(' ').append(e.getKey());
        return sb.toString();
    }

    /** What a player looks up: what it is, how it's made, what gives it, what it takes to dig, what it's used for. Null: nothing by that name in the game. */
    // ---------------------------------------------------------------- potions: brewed, not crafted (the game's own brewing mixes)
    /** The potion a name means ("awkward_potion", "potion_of_strength", "splash_potion_of_healing"), or null. */
    static net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion(String name) {
        if (name == null || !name.toLowerCase().contains("potion")) return null;
        String n = name.toLowerCase().trim().replace(' ', '_').replaceAll("^(splash|lingering)_", "").replaceAll("^potions?_of_", "").replaceAll("_potions?$", "");
        ResourceLocation rl = n.isEmpty() ? null : ResourceLocation.tryParse(n);
        return rl == null ? null : BuiltInRegistries.POTION.getHolder(rl).orElse(null);
    }
    /** The bottle a potion name comes in (potion, splash_potion, lingering_potion); null when it names no potion. shortcut: by bottle kind, not by the potion in it; a give of "awkward_potion" with other potions on him wants a component match. */
    public static Item potionItem(String name) { if (potion(name) == null) return null; String n = name.toLowerCase(); return n.contains("splash") ? Items.SPLASH_POTION : n.contains("lingering") ? Items.LINGERING_POTION : Items.POTION; }
    /** How that potion is brewed: the chain from a water bottle, one ingredient a step, read off the game's mixes. Null: no such potion, or no chain. */
    public static String brew(ServerLevel level, String name) {
        var want = potion(name); if (want == null) return null;
        var pb = level.potionBrewing();
        List<Item> ings = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) if (pb.isIngredient(new ItemStack(i))) ings.add(i);
        Map<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>, String> how = new LinkedHashMap<>(); how.put(net.minecraft.world.item.alchemy.Potions.WATER, "a water bottle (glass_bottle filled at water)");
        List<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>> edge = List.of(net.minecraft.world.item.alchemy.Potions.WATER);
        for (int depth = 0; depth < 5 && !how.containsKey(want); depth++) {
            List<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>> next = new ArrayList<>();
            for (var from : edge) { ItemStack in = net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, from);
                for (Item i : ings) { ItemStack ing = new ItemStack(i); if (!pb.hasMix(in, ing)) continue;
                    var pc = pb.mix(ing, in).get(DataComponents.POTION_CONTENTS); var to = pc == null ? null : pc.potion().orElse(null);
                    if (to != null && !how.containsKey(to)) { how.put(to, how.get(from) + " + " + id(i) + " -> " + to.unwrapKey().map(k -> k.location().getPath()).orElse("?")); next.add(to); } } }
            edge = next;
        }
        String chain = how.get(want); if (chain == null) return null;
        String n = name.toLowerCase();
        return name + " is brewed, not crafted: " + chain + (n.contains("splash") || n.contains("lingering") ? ", then + gunpowder -> splash" + (n.contains("lingering") ? ", then + dragon_breath -> lingering" : "") : "") + ". Each step is one brew in a brewing stand: bottles in slots 0-2, the ingredient in slot 3, blaze_powder in slot 4 as fuel; about 20 s, and one ingredient does all three bottles";
    }
    /** The brew chains of the potions their words name (only when they speak of a potion or a brew): the chat knows the recipe before it answers ("1 wart, so one awkward for now" with three bottles and a wart on him, bench 6). */
    public static String brewsNamed(ServerLevel level, String words) {
        String w = " " + (words == null ? "" : words.toLowerCase().replaceAll("[^a-z]+", " ")) + " ";
        if (!w.matches(".* (potions?|brew(ing|ed|s)?) .*")) return "";
        StringBuilder sb = new StringBuilder();
        for (var e : BuiltInRegistries.POTION.entrySet()) { String p = e.getKey().location().getPath(); if (p.equals("water") || p.startsWith("long_") || p.startsWith("strong_") || !w.contains(" " + p.replace('_', ' ') + " ")) continue;
            String b = brew(level, p + "_potion"); if (b != null) sb.append("\n").append(b); }
        return sb.length() == 0 ? "" : "POTIONS THEY NAMED, HOW EACH IS BREWED (the skill brew <potion> <count> does all of it: the stand, the bottles filled, each ingredient, the fuel, the waits):" + sb + "\n";
    }
    /** A step's target that names no item: said with what it is when the game knows it another way (a potion: how it's brewed). */
    public static String noItem(com.claudemod.entity.ClaudeEntity g, String target) { String b = brew((ServerLevel) g.level(), target); return "failed: no such item '" + target + "'" + (b == null ? "" : ": " + b + " (brew " + target + ")"); }

    /** What it adds in a hand or worn: hit, pace, armor, toughness. */
    private static double[] stats(ItemStack st) { double[] a = new double[4]; for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) st.getAttributeModifiers().forEach(slot, (attr, mod) -> { if (mod.operation() != net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) return; if (attr.is(Attributes.ATTACK_DAMAGE)) a[0] = Math.max(a[0], mod.amount()); else if (attr.is(Attributes.ATTACK_SPEED)) a[1] = Math.min(a[1], mod.amount()); else if (attr.is(Attributes.ARMOR)) a[2] = Math.max(a[2], mod.amount()); else if (attr.is(Attributes.ARMOR_TOUGHNESS)) a[3] = Math.max(a[3], mod.amount()); }); return a; }
    /** What's made mostly of a thing and is worn, hits or digs; and what things smelt to. Read once per set of recipes, off the server's thread (Lore.ahead). (The bots' server, 12-28: 9 of a mod's raw metal in one's pack, 4 in another's, ore after ore told of by name only, all of them short of iron; a player's word, and two minutes later the first had boots of it on) */
    private record Gear(ItemStack out, int need) { }
    private static Object gearFor; private static Map<Item, List<Gear>> gears = Map.of(); private static Map<Item, Item> smelts = Map.of();
    static synchronized void gear(ServerLevel level) {
        Object now = level.getRecipeManager().getRecipes(); if (now == gearFor) return; long t0 = System.nanoTime(); Map<Item, List<Gear>> all = new HashMap<>(); Map<Item, Item> hot = new HashMap<>();
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) {
            if (Lore.own(h.value())) continue; ItemStack res; try { res = h.value().getResultItem(level.registryAccess()); } catch (RuntimeException e) { continue; } if (res.isEmpty()) continue;
            if (h.value() instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe c) { for (Ingredient in : c.getIngredients()) for (ItemStack i : in.getItems()) hot.putIfAbsent(i.getItem(), res.getItem()); continue; }
            double[] a = stats(res); if (a[0] <= 0 && a[2] <= 0) continue;
            List<Ingredient> of = h.value().getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            for (Ingredient in : new LinkedHashSet<>(of)) { int n = java.util.Collections.frequency(of, in); if (2 * n > of.size()) for (ItemStack i : in.getItems()) all.computeIfAbsent(i.getItem(), k -> new ArrayList<>()).add(new Gear(res, n)); } // (the stick in a sword isn't what it's made of) shortcut: a smithing table's upgrades aren't in it, `know` has them
        }
        gears = all; smelts = hot; gearFor = now; ClaudeMod.LOGGER.info("[Claude knowledge] gear is made of {} things, {} ms (Knowledge.gear)", all.size(), (System.nanoTime() - t0) / 1_000_000);
    }
    /** What a material is worth in gear, itself or smelted, the best of each kind; "": nothing. Of one of the game's own only what a mod makes better of it than the game does (copper here: the game makes no gear of it, a mod does); the rest he knows. */
    public static String gearOf(ServerLevel level, Item i) {
        gear(level); Item of = i; var l = gears.get(i); if (l == null) l = gears.get(of = smelts.getOrDefault(i, i)); if (l == null) return "";
        java.util.function.Predicate<Gear> own = x -> vanilla(BuiltInRegistries.ITEM.getKey(x.out.getItem())); l = l.stream().sorted(java.util.Comparator.comparing((Gear x) -> !own.test(x))).toList(); // (as good as the game's own: that one)
        Map<net.minecraft.world.entity.EquipmentSlot, Gear> worn = new HashMap<>(); Gear hits = null, digs = null; List<String> s = new ArrayList<>(); var stone = Blocks.STONE.defaultBlockState();
        for (Gear x : l) { double[] a = stats(x.out); var on = net.minecraft.world.item.Equipable.get(x.out);
            if (a[2] > 0) { if (on != null) worn.merge(on.getEquipmentSlot(), x, (p, q) -> stats(q.out)[2] > stats(p.out)[2] ? q : p); }
            else if (x.out.is(net.minecraft.tags.ItemTags.PICKAXES)) { if (digs == null || x.out.getDestroySpeed(stone) > digs.out.getDestroySpeed(stone)) digs = x; }
            else if (!x.out.is(net.minecraft.tags.ItemTags.AXES) && !x.out.is(net.minecraft.tags.ItemTags.SHOVELS) && !x.out.is(net.minecraft.tags.ItemTags.HOES) && (hits == null || a[0] > stats(hits.out)[0])) hits = x; }
        if (vanilla(BuiltInRegistries.ITEM.getKey(i))) { worn.values().removeIf(own); if (hits != null && own.test(hits)) hits = null; if (digs != null && own.test(digs)) digs = null; }
        if (!worn.isEmpty()) { double armor = 0, tough = 0; int need = 0; for (Gear x : worn.values()) { double[] a = stats(x.out); armor += a[2]; tough += a[3]; need += x.need; } s.add(String.format(java.util.Locale.ROOT, "armor %.0f%s in %d piece%s, %d of it", armor, tough > 0 ? String.format(java.util.Locale.ROOT, " toughness %.0f", tough) : "", worn.size(), worn.size() == 1 ? "" : "s", need)); }
        if (hits != null) s.add(String.format(java.util.Locale.ROOT, "%s hits for %.1f, %d of it", id(hits.out.getItem()), 1 + stats(hits.out)[0], hits.need));
        if (digs != null) { var d = digs.out; s.add(String.format(java.util.Locale.ROOT, "%s digs what %s one does, speed %.0f, %d of it", id(d.getItem()), d.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()) ? "a diamond" : d.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()) ? "an iron" : d.isCorrectToolForDrops(Blocks.IRON_ORE.defaultBlockState()) ? "a stone" : "a wooden", d.getDestroySpeed(stone), digs.need)); }
        return s.isEmpty() ? "" : id(i) + (of == i ? "" : " smelts to " + id(of)) + ", gear of it: " + String.join("; ", s);
    }
    /** The same of what a block gives. */
    public static String gearOf(ServerLevel level, Block b) { index(level); for (Item i : blockDrops.getOrDefault(b, Set.of())) { String s = i == b.asItem() ? "" : gearOf(level, i); if (!s.isEmpty()) return "gives " + s; } return ""; }

    private static final java.util.regex.Pattern RECIPES = java.util.regex.Pattern.compile("(?:all |every |other |more )?(ways?|recipes?|uses?)(?: (?:to (?:make|get|craft)|for|of))* (.+)");
    /**
     * Every way to make a thing ("ways to make"), or all that's made with it ("uses of"), as a player pages through a recipe book; or one recipe by its id. Null: that isn't asked.
     * (Main, 12-29, 15:58: four of the six ways to andesite he read were from andesite, the one he could use was among "6 more ways", and he asked who he was with to look it up. Stage 2062)
     */
    public static String recipes(ServerLevel level, String asked) {
        String s = asked.strip().toLowerCase(java.util.Locale.ROOT); var m = RECIPES.matcher(s); String of = m.matches() ? m.group(2).strip() : s; Item item = item(of.replace(' ', '_'));
        if (item == null || !m.matches()) {
            return item == null && block(of) == null && of.contains(":") ? recipe(level, of) : null;
        }
        if (m.group(1).startsWith("use")) { Set<String> all = uses(level, item, Integer.MAX_VALUE); return id(item) + (all.isEmpty() ? " is used to make nothing." : " is used to make " + String.join(", ", all.stream().limit(150).toList()) + (all.size() > 150 ? " and " + (all.size() - 150) + " more" : "") + "."); }
        var ways = ways(level, item, ofIt(level, item)); return id(item) + ": " + (ways.isEmpty() ? "no recipe makes it." : Lore.ways(ways, 40, " of these kinds").trim());
    }
    /** One recipe by its id; null: this game has none of that id. */
    static String recipe(ServerLevel level, String of) {
        var id = net.minecraft.resources.ResourceLocation.tryParse(of); var h = id == null ? null : level.getRecipeManager().byKey(id).orElse(null); if (h == null) return null;
        if (Lore.own(h.value())) return Lore.recipes(level).stream().filter(r -> r.id().equals(id.toString())).findFirst().map(r -> "The recipe " + id + " makes " + String.join(", ", r.out().stream().map(Knowledge::id).toList()) + ": " + r.line().toLowerCase(java.util.Locale.ROOT) + ".").orElse(null);
        ItemStack res = h.value().getResultItem(level.registryAccess()); return "The recipe " + id + " makes " + id(res.getItem()) + ": " + line(h.value(), res).toLowerCase(java.util.Locale.ROOT) + ".";
    }
    private static String line(Recipe<?> r, ItemStack res) { String in = ings(r.getIngredients()); return "Made by " + id(BuiltInRegistries.RECIPE_TYPE.getKey(r.getType())) + (in.isEmpty() ? "" : " from " + in) + (res.getCount() > 1 || !bears(res).isEmpty() ? " (makes " + res.getCount() + bears(res) + ")" : ""); }
    /** What a recipe of the game's own kinds makes; another mod's kind is read off its own data (Lore). */
    private static ItemStack makes(ServerLevel level, Recipe<?> r) { try { return Lore.own(r) ? ItemStack.EMPTY : r.getResultItem(level.registryAccess()); } catch (RuntimeException e) { return ItemStack.EMPTY; } }
    /** Every way to a thing. ofIt: what's made of it alone; a way from one of those only turns it back. */
    private static List<Lore.Way> ways(ServerLevel level, Item item, Set<Item> ofIt) {
        List<Lore.Way> ways = new ArrayList<>();
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) { ItemStack res = makes(level, h.value()); if (!res.is(item)) continue;
            var in = h.value().getIngredients().stream().filter(i -> !i.isEmpty()).toList(); boolean back = !in.isEmpty() && in.stream().allMatch(i -> i.getItems().length > 0 && ofIt.contains(i.getItems()[0].getItem()));
            ways.add(new Lore.Way(id(BuiltInRegistries.RECIPE_TYPE.getKey(h.value().getType())), line(h.value(), res), in.size() + (back ? Lore.BACK : 0))); }
        for (Lore.Made m : Lore.recipes(level)) if (m.out().contains(item)) // (a machine's or a mod's own kind of recipe: what it takes, gives and wants, where it's made)
            ways.add(new Lore.Way(m.type(), m.line(), (m.first() == item ? 0 : 100) + m.takes().size() + (m.takes().size() == 1 && m.in().stream().anyMatch(ofIt::contains) ? Lore.BACK : 0)));
        return ways;
    }
    /** What's made of a thing and nothing else: its slabs, its block. */
    private static Set<Item> ofIt(ServerLevel level, Item item) {
        Set<Item> all = new java.util.HashSet<>(); ItemStack st = new ItemStack(item);
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) { ItemStack res = makes(level, h.value()); if (res.isEmpty()) continue; var in = h.value().getIngredients().stream().filter(i -> !i.isEmpty()).toList(); if (!in.isEmpty() && in.stream().allMatch(i -> i.test(st))) all.add(res.getItem()); }
        for (Lore.Made m : Lore.recipes(level)) if (m.takes().size() == 1 && m.uses(st)) all.addAll(m.out());
        return all;
    }
    /** What's made with a thing, up to cap. */
    private static Set<String> uses(ServerLevel level, Item item, int cap) {
        Set<String> uses = new java.util.LinkedHashSet<>(); ItemStack st = new ItemStack(item);
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) { if (uses.size() >= cap) return uses; ItemStack res = makes(level, h.value()); if (res.isEmpty() || res.is(item)) continue; for (Ingredient ing : h.value().getIngredients()) if (ing.test(st)) { uses.add(id(res.getItem())); break; } }
        for (Lore.Made m : Lore.recipes(level)) { if (uses.size() >= cap) return uses; if (!m.out().contains(item) && m.uses(st)) for (Item o : m.out()) if (uses.add(id(o))) break; }
        return uses;
    }

    public static String card(ServerLevel level, String name) { return card(level, name, true); }
    static String card(ServerLevel level, String name, boolean priced) {
        { String b = brew(level, name); if (b != null) return b; }
        Item item = item(name); Block block = block(name); EntityType<?> mob = entity(name);
        if (item == null && block != null && block.asItem() != Items.AIR) item = block.asItem();
        if (block == null && item instanceof BlockItem bi) block = bi.getBlock();
        if (item == null && block == null && mob == null) { if (asksMods(name)) { String r = roster(level.getServer()); return r.isEmpty() ? "no mods: this is a vanilla game" : r.trim(); } String place = PlaceCard.about(level, name); if (place != null) return place; String mc = modCard(level, name); if (mc != null) return mc; String e = enchant(level, name); return e != null ? e : job(level, name, priced); } // (no thing of that name: the mod list, a mod, an enchantment, a villager's trade)
        index(level);
        StringBuilder sb = new StringBuilder();
        if (item != null) {
            ItemStack st = new ItemStack(item); var key = BuiltInRegistries.ITEM.getKey(item);
            sb.append(id(item)).append(": an item (").append(mod(key)).append("), stacks to ").append(st.getMaxStackSize());
            var food = st.get(DataComponents.FOOD); if (food != null) { sb.append(", food (").append(food.nutrition()).append(" hunger, ").append(String.format(java.util.Locale.ROOT, "%.1f", food.saturation())).append(" saturation"); for (var pe : food.effects()) { var ef = pe.effect(); if (ef != null) sb.append(", ").append(ef.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL ? "harmful: " : "").append(ef.getEffect().getRegisteredName()).append(String.format(java.util.Locale.ROOT, " for %d s", ef.getDuration() / 20)).append(pe.probability() < 1 ? String.format(java.util.Locale.ROOT, " (%.0f%% of the time)", pe.probability() * 100) : ""); } sb.append(")"); } // (its label, as the game has it: what it fills and any effect it can put on him, any mod's; what it does that the label doesn't say is his record's, FoodLog)
            if (st.getMaxDamage() > 0) sb.append(", ").append(st.getMaxDamage()).append(" uses");
            int burn = st.getBurnTime(RecipeType.SMELTING); if (burn > 0) sb.append(", fuel (smelts ").append(String.format("%.1f", burn / 200.0)).append(")");
            { double[] a = stats(st);
              if (a[0] > 0) sb.append(String.format(java.util.Locale.ROOT, ", hits for %.1f", 1 + a[0])).append(a[1] < 0 ? String.format(java.util.Locale.ROOT, " (%.1f swings a second)", 4 + a[1]) : ""); if (a[2] > 0) sb.append(String.format(java.util.Locale.ROOT, ", armor %.0f", a[2])).append(a[3] > 0 ? String.format(java.util.Locale.ROOT, " toughness %.0f", a[3]) : ""); } // (a weapon's hit and pace, a piece's armor, off the item's own modifiers: another mod's sword or armor the same as vanilla's)
            sb.append(". ");
            List<Lore.Way> ways = ways(level, item, Set.of()); if (ways.size() > 6) ways = ways(level, item, ofIt(level, item)); Set<String> uses = uses(level, item, 8);
            sb.append(Lore.ways(ways, 6, ": look_up \"ways to make " + id(item) + "\"")); // (a way of each kind before a second of any: nine-nuggets and block crafts hid the machine that makes it)
            if (ways.isEmpty()) sb.append("No recipe makes it. ");
            List<String> from = new ArrayList<>(); for (Block b : fromBlocks.getOrDefault(item, List.of())) if (b != block && from.size() < 5 && givesPlain(level, b, item)) from.add(id(b) + " (" + tool(b.defaultBlockState()) + ")");
            if (!from.isEmpty()) sb.append("Drops from the block ").append(String.join(", ", from)).append(". ");
            List<String> mobs = new ArrayList<>(); for (EntityType<?> e : fromMobs.getOrDefault(item, List.of())) if (mobs.size() < 6) mobs.add(id(e));
            if (!mobs.isEmpty()) sb.append("Dropped by ").append(String.join(", ", mobs)).append(". ");
            if (!uses.isEmpty()) sb.append("Used to make ").append(String.join(", ", uses)).append(uses.size() < 8 ? ". " : " (all of them: look_up \"uses of " + id(item) + "\"). ");
            { String s = gearOf(level, item); if (!s.isEmpty()) sb.append(s).append(". "); }
            sb.append(tradesOf(level, item, priced));
        }
        if (block != null) {
            BlockState s = block.defaultBlockState();
            sb.append(item == null ? id(block) + ": a block (" + mod(BuiltInRegistries.BLOCK.getKey(block)) + "). " : "As a block: ");
            sb.append(block.defaultDestroyTime() < 0 ? "can't be broken" : "dug with " + tool(s));
            Set<Item> d = blockDrops.getOrDefault(block, Set.of()); List<String> dn = new ArrayList<>(); for (Item i : d) if (dn.size() < 5 && givesPlain(level, block, i)) dn.add(id(i));
            if (!dn.isEmpty()) sb.append(", gives ").append(String.join(", ", dn)); { String worth = gearOf(level, block); if (!worth.isEmpty()) sb.append(" (").append(worth.substring(6)).append(")"); }
            for (var q : s.getProperties()) if (q instanceof net.minecraft.world.level.block.state.properties.IntegerProperty a && a.getName().equals("age")) { // (grown up it gives something else: wheat, not its seeds)
                int max = java.util.Collections.max(a.getPossibleValues()); List<String> ripe = new ArrayList<>(); for (Item i : d) if (!dn.contains(id(i)) && givesPlain(level, s.setValue(a, max), i)) ripe.add(id(i));
                if (!ripe.isEmpty()) sb.append(", ripe (age ").append(max).append(") ").append(String.join(", ", ripe)); }
            sb.append(Design.standsOn(level, block));
            if (block instanceof net.minecraft.world.level.block.EntityBlock) sb.append("; it holds something or does work: use_on it to see what it opens");
            { String job = jobOf(level, block); if (!job.isEmpty()) sb.append("; a villager's job block: one with no job that can walk to a free one (or has it right beside it, when it can't walk) becomes a ").append(job); }
            { Integer oy = oreY(level, block); if (oy != null) sb.append("; an ore in the rock, thickest around y ").append(oy).append(" (strip_mine ").append(BuiltInRegistries.BLOCK.getKey(block).getPath()).append(" digs for it at that level)"); }
            sb.append(". ");
        }
        if (mob != null) {
            sb.append(id(mob)).append(": a ").append(mob.getCategory() == MobCategory.MONSTER ? "monster" : mob.getCategory() == MobCategory.MISC ? "thing in the world" : "creature (" + mob.getCategory().getName() + ")").append(" (").append(mod(BuiltInRegistries.ENTITY_TYPE.getKey(mob))).append(")");
            { MobCard c = MobCard.of(level, mob); if (c != null) { String l = c.line(level); sb.append("; ").append(l.substring(l.indexOf("): ") + 3)); } } // (its card: attributes at this difficulty, pace, how it attacks and moves, where it spawns; MobCard)
            List<String> dn = new ArrayList<>(); for (Item i : mobDrops.getOrDefault(mob, Set.of())) if (dn.size() < 6) dn.add(id(i));
            if (!dn.isEmpty()) sb.append(", drops ").append(String.join(", ", dn));
            sb.append(". ").append(breeding(level, mob));
        }
        { ResourceLocation k = item != null ? BuiltInRegistries.ITEM.getKey(item) : block != null ? BuiltInRegistries.BLOCK.getKey(block) : BuiltInRegistries.ENTITY_TYPE.getKey(mob); // what the game's own text says of it: a mod's tooltips and guide book (Lore.text)
          String shown = item != null ? new ItemStack(item).getHoverName().getString() : block != null ? block.getName().getString() : mob.getDescription().getString();
          sb.append(Lore.text(k.getNamespace(), k.getPath(), shown)); }
        return sb.toString().trim();
    }
}
