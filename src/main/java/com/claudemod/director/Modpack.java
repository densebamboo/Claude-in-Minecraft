package com.claudemod.director;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.claudemod.ClaudeMod;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * What this pack changes beyond its mods, as far as the running game doesn't say it itself (recipes and tags do): its own scripts, and settings that aren't as the mods ship them.
 * (The user, 12-24: "not just the individual mods. the modpack bc things can change within a modpack". One pack locks 14 mods behind three stages in 124 lines of script, and he'd have found out at the crafting table.)
 * Read by the files' shape, no pack, mod or script engine by name; told only when he asks, as it stands there: what it means for him he judges.
 */
public final class Modpack {
    private Modpack() {}

    /** A script: its file under the game's folder, its lines, the namespaces it names (its folder's own name among them: what a pack adds itself goes by that, and the script leaves it out). */
    record Script(String file, List<String> lines, Set<String> spaces) {}
    /** Where in a script a name stands. */
    record Spot(Script in, int line, int at) {}

    private static final Pattern SCRIPT = Pattern.compile("(?i).*(?<!\\.d)\\.(js|ts|zs|groovy)");
    private static final Set<String> NOT_ITS = Set.of("mods", "config", "defaultconfigs", "logs", "libraries", "node_modules");
    /** What's called so may open something: it's told nobody. */
    private static final String OPENS = "token|secret|password|passwd|passphrase|credential|webhook|auth(?!or(?!i[sz]))"; // (authorization, not an author)
    private static final Pattern HUSH = Pattern.compile("(?i)key|user|address|cookie|" + OPENS);
    private static final Pattern HUSHED = Pattern.compile("(?i)((?:(?:key|user|address)\\w{0,80}[\"'`]?\\s*[:=(]|(?:" + OPENS + "|cookie(?<!:\\w{0,60}cookie))[\\w-]{0,80}[\"'`]?\\s*[:=(,])\\s*([\"'`]))(?:(?!\\2).)*+|(?<!\\w)\\w++://[^\\s\"'`]+"); // (a:honey_cookie is one to eat)

    /** A line in small letters, and what its maker wrote over it. */
    private record Said(Spot at, String over, String line) {}
    /** Its scripts, their lines, and where in them which names stand, and which patterns. */
    private record Index(int scripts, List<Said> lines, Map<String, List<Spot>> named, Map<Pattern, Spot> shapes) {}
    private static volatile Index its = new Index(0, List.of(), Map.of(), Map.of());

    /** Read anew with each data load, off the server's thread (Lore.ahead). */
    static void read() {
        long t = System.nanoTime(); its = index(scripts(net.neoforged.fml.loading.FMLPaths.GAMEDIR.get()));
        ClaudeMod.LOGGER.info("[Claude pack] {} scripts of its own, {} names in them, read in {} ms (Modpack.read)", its.scripts, its.named.size(), (System.nanoTime() - t) / 1_000_000);
    }

    static List<Script> scripts(Path game) {
        List<Path> files = new ArrayList<>(); List<Script> out = new ArrayList<>();
        try { Files.walkFileTree(game, Set.of(), 7, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path d, BasicFileAttributes a) { String n = String.valueOf(d.getFileName()); return !d.equals(game) && (n.startsWith(".") || NOT_ITS.contains(n) || Files.exists(d.resolve("level.dat")) || Files.exists(d.resolve("index.html"))) ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE; }
            @Override public FileVisitResult visitFile(Path p, BasicFileAttributes a) { if (a.isRegularFile() && a.size() < 1 << 20 && !p.getParent().equals(game) && SCRIPT.matcher(p.getFileName().toString()).matches()) files.add(p); return FileVisitResult.CONTINUE; }
            @Override public FileVisitResult visitFileFailed(Path p, IOException e) { return FileVisitResult.CONTINUE; } });
        } catch (IOException e) { ClaudeMod.LOGGER.info("[Claude pack] {} can't be walked: {} (Modpack.scripts)", game, e.toString()); }
        Set<String> tops = files.stream().map(p -> game.relativize(p).getName(0).toString()).collect(Collectors.toSet());
        for (Path p : files.stream().sorted().toList()) { Path r = game.relativize(p); if (Stream.iterate(1, i -> i < r.getNameCount() - 1, i -> i + 1).anyMatch(i -> tops.contains(r.getName(i).toString()))) continue; // (a script folder inside another one: a copy somebody laid aside)
            try { String s = HUSHED.matcher(new String(Files.readAllBytes(p), StandardCharsets.UTF_8)).replaceAll(m -> Matcher.quoteReplacement(m.group(1) == null ? "(left out)" : m.group(1) + "(left out)")); Set<String> spaces = new HashSet<>(Set.of(r.getName(0).toString())); Matcher m = SPACE.matcher(s); while (m.find()) spaces.add(m.group(1)); out.add(new Script(r.toString().replace('\\', '/'), List.of(s.split("\\R")), spaces)); }
            catch (IOException e) { ClaudeMod.LOGGER.info("[Claude pack] {} can't be read: {} (Modpack.scripts)", r, e.toString()); } }
        return out;
    }

    private static final Pattern SPACE = Pattern.compile("(?<![a-z0-9_.-])([a-z0-9_.-]++):");
    /** A name as scripts write them: with its namespace, or by itself in quotes. What goes on into a wildcard is none. (All these start at a word's start and never go back: a line of 200,000 letters took minutes.) */
    private static final Pattern NAME = Pattern.compile("(?<![\\w.-])[\\w.-]++(?::[\\w./-]+)+(?![\\w./-]|[$*+?({\\[\\\\|^])|(?<=[\"'`@])[\\w.-]+(?=[\"'`])");
    /** Many names at once: /a regex/, `a ${template}`, "a glob*". */
    private static final Pattern SHAPE = Pattern.compile("/((?:\\\\.|[^/\\\\\\s:])*+:(?:\\\\.|[^/\\\\\\s])*+)/|`([^`\\s]*:[^`\\s]*\\$\\{[^`\\s]*)`|[\"']([^\"'\\s]*:[^\"'\\s]*\\*[^\"'\\s]*)[\"']");
    private static Index index(List<Script> scripts) {
        Map<String, List<Spot>> n = new HashMap<>(); Map<Pattern, Spot> w = new LinkedHashMap<>(); List<Said> all = new ArrayList<>(); StringBuilder over = new StringBuilder();
        for (Script s : scripts) for (int i = 0; i < s.lines.size(); i++) { String l = s.lines.get(i), low = l.toLowerCase(java.util.Locale.ROOT); if (i == 0) over.setLength(0); if (note(l)) { over.append(low).append('\n'); continue; } all.add(new Said(new Spot(s, i, 0), over.toString(), low)); over.setLength(0); // (a line put out of use does nothing)
            Matcher m = NAME.matcher(l); while (m.find()) { String[] p = m.group().split(":"); String k = p.length < 2 ? p[0] : p[p.length - 2] + ":" + p[p.length - 1]; Spot at = new Spot(s, i, m.start()); n.computeIfAbsent(k, x -> new ArrayList<>()).add(at); if (p.length > 1) n.computeIfAbsent(":" + p[p.length - 1], x -> new ArrayList<>()).add(at); }
            m = SHAPE.matcher(l); while (m.find()) try { w.put(Pattern.compile(m.group(1) != null ? m.group(1) : Stream.of((m.group(2) != null ? m.group(2) : m.group(3)).split("\\$\\{[^}]*}|\\*", -1)).map(Pattern::quote).collect(Collectors.joining(".*", "^", "$"))), new Spot(s, i, m.start())); } catch (PatternSyntaxException e) { /* (no regex after all) */ } }
        return new Index(scripts.size(), all, n, w);
    }

    /** What its scripts say of the thing of that name: where it, its mod or a tag it's in is named. "" with nothing. */
    static String on(ServerLevel level, String name) {
        Index at = its; String mod = Knowledge.modNamed(name); var named = at.named; var item = Knowledge.item(name); var block = Knowledge.block(name); var mob = Knowledge.entity(name); if (item == null && block != null) item = Knowledge.item(Knowledge.id(block)); if (block == null && item instanceof net.minecraft.world.item.BlockItem b) block = b.getBlock();
        Set<String> ids = new HashSet<>(), tags = new HashSet<>(); Map<Spot, Integer> rank = new LinkedHashMap<>();
        if (item != null) { ids.add(BuiltInRegistries.ITEM.getKey(item).toString()); item.builtInRegistryHolder().tags().forEach(t -> tags.add(t.location().toString())); }
        if (block != null) { ids.add(BuiltInRegistries.BLOCK.getKey(block).toString()); block.builtInRegistryHolder().tags().forEach(t -> tags.add(t.location().toString())); }
        if (mob != null) { ids.add(BuiltInRegistries.ENTITY_TYPE.getKey(mob).toString()); mob.builtInRegistryHolder().tags().forEach(t -> tags.add(t.location().toString())); }
        if (ids.isEmpty()) for (String n : mod == null ? List.of(name, ":" + name) : List.<String>of()) for (Spot s : named.getOrDefault(n, List.of())) rank.put(s, 0); // (a dimension, a structure, a stage)
        for (String id : ids) { String[] p = id.split(":", 2); for (Spot s : named.getOrDefault(id, List.of())) rank.put(s, 0); for (Spot s : named.getOrDefault(p[1], List.of())) if (s.in.spaces.contains(p[0])) rank.putIfAbsent(s, 0); }
        if (item != null) for (String r : recipes(level, item)) for (Spot s : named.getOrDefault(r, List.of())) rank.putIfAbsent(s, 0); // (a lock on how it's made names the recipe, not the thing)
        at.shapes.forEach((p, s) -> { if (ids.stream().anyMatch(i -> p.matcher(i).find())) rank.putIfAbsent(s, 1); });
        for (String ns : mod != null ? Set.of(mod) : ids.stream().map(i -> i.substring(0, i.indexOf(':'))).collect(Collectors.toSet())) if (!ns.equals("minecraft")) for (Spot s : named.getOrDefault(ns, List.of())) rank.putIfAbsent(s, 1);
        for (String t : tags) for (Spot s : named.getOrDefault(t, List.of())) rank.putIfAbsent(s, 2);
        if (rank.isEmpty() && ids.isEmpty() && mod == null) said(at.lines, name).forEach(x -> rank.put(x, 0));
        String said = say(rank, 5, 2, 2200); return other(item) + of(mod != null ? mod : name) + (said.isEmpty() ? "" : "\nThis pack's own scripts on it:" + said) + (mod == null ? "" : set(mod));
    }
    /** No thing goes by that name ("steel", "make steel"): the three lines with the most of its words, what the maker wrote over them first. */
    private static List<Spot> said(List<Said> lines, String name) {
        List<String> words = Stream.of(name.toLowerCase(java.util.Locale.ROOT).split("[_ ]+")).filter(w -> w.length() > 3).toList(); Map<Spot, int[]> hit = new LinkedHashMap<>(); if (words.isEmpty()) return List.of();
        for (Said s : lines) { int why = 2 * (int) words.stream().filter(s.over::contains).count(), n = why + (int) words.stream().filter(s.line::contains).count(); if (n > 0) hit.put(new Spot(s.at.in, s.at.line, Math.max(0, words.stream().mapToInt(s.line::indexOf).max().orElse(0))), new int[] {n, why}); }
        return hit.entrySet().stream().sorted(Comparator.comparingInt(e -> -100 * e.getValue()[0] - e.getValue()[1])).limit(3).map(Map.Entry::getKey).toList();
    }
    private static Set<String> recipes(ServerLevel level, net.minecraft.world.item.Item item) {
        Set<String> out = new HashSet<>(); for (Lore.Made m : Lore.recipes(level)) if (m.out().contains(item)) out.add(m.id());
        for (RecipeHolder<?> h : level.getRecipeManager().getRecipes()) if (!Lore.own(h.value())) try { if (h.value().getResultItem(level.registryAccess()).is(item)) out.add(h.id().toString()); } catch (RuntimeException e) { /* (one that has none by itself) */ }
        for (Other o : others.getOrDefault(item, List.of())) out.add(o.id); return out; // (one that's gone is still named where it was taken out)
    }

    /** A recipe that isn't as its maker wrote it: is any of it left, and whose file did that ("" for none: it was done with the game loaded). */
    private record Other(String id, boolean gone, String by) {}
    private static volatile Map<Item, List<Other>> others = Map.of(); private static volatile int many = -1;
    /**
     * Each recipe's first file against the recipe this game has: the first is what he remembers. (Coop world 12-25: he told recipes from memory that the pack had changed.) Off the server's thread (Lore.ahead).
     * shortcut: one that's missing and had a condition of its own counts as its maker's will, until a pack is seen that takes such a one out.
     */
    static void others(ServerLevel level) {
        long t = System.nanoTime(); var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE); var rm = level.getRecipeManager(); Map<Item, List<Other>> out = new HashMap<>(); int n = 0, unread = 0; String why = "";
        for (var e : level.getServer().getResourceManager().listResourceStacks("recipe", k -> k.getPath().endsWith(".json")).entrySet()) try {
            var id = FileToIdConverter.json("recipe").fileToId(e.getKey()); List<Resource> files = e.getValue(); if (files.size() > 1 && files.get(1).sourcePackId().equals("mod/neoforge")) files = files.subList(1, files.size()); // (the loader names a tag in 190 of the game's own, in every modded game)
            JsonObject first = json(files.get(0)), top = files.size() > 1 ? json(files.getLast()) : null; var now = rm.byKey(id).orElse(null);
            if (now == null && first.has("neoforge:conditions")) continue; Recipe<?> was = Recipe.CODEC.parse(ops, first).result().orElse(null); if (was == null) continue; // (of a mod that isn't here)
            JsonElement old = Recipe.CODEC.encodeStart(ops, was).getOrThrow(), is = now == null ? null : Recipe.CODEC.encodeStart(ops, now.value()).getOrThrow(); if (old.equals(is)) continue;
            boolean file = top != null && (now == null ? top.has("neoforge:conditions") : Recipe.CODEC.parse(ops, top).flatMap(r -> Recipe.CODEC.encodeStart(ops, r)).result().filter(is::equals).isPresent());
            ItemStack made = was.getResultItem(level.registryAccess()); Lore.Made m = made.isEmpty() ? Lore.read(id.toString(), "", was, old.getAsJsonObject()) : null; n++;
            for (Item i : m != null ? m.out() : Set.of(made.getItem())) out.computeIfAbsent(i, k -> new ArrayList<>()).add(new Other(id.toString(), now == null, file ? files.getLast().sourcePackId() : ""));
        } catch (IOException | RuntimeException | LinkageError x) { if (unread++ == 0) why = " (" + e.getKey() + ": " + x + ")"; }
        others = out; many = n; ClaudeMod.LOGGER.info("[Claude pack] {} recipes aren't as their makers wrote them, {} unread{}, {} ms (Modpack.others)", n, unread, why, (System.nanoTime() - t) / 1_000_000);
    }
    private static JsonObject json(Resource r) throws IOException { try (var in = r.openAsReader()) { return GsonHelper.parse(in); } }
    private static String how(Other o) { return (o.gone ? "taken out by " : "changed by ") + (o.by.isEmpty() ? "a script or a mod's code" : o.by); }
    private static String other(Item item) {
        List<Other> all = item == null ? List.of() : others.getOrDefault(item, List.of()); if (all.isEmpty()) return "";
        return "\nNot as its maker wrote it: " + all.stream().limit(4).map(o -> "the recipe " + o.id + ", " + how(o)).collect(Collectors.joining("; ")) + (all.size() > 4 ? "; and " + (all.size() - 4) + " more" : "") + ".";
    }
    /** A mod's recipes that aren't as it ships them (or the game's own, "minecraft"), by whose doing that is. */
    private static String of(String mod) {
        Map<String, List<String>> by = others.values().stream().flatMap(List::stream).distinct().filter(o -> o.id.startsWith(mod + ":")).sorted(Comparator.comparing(Other::id)).collect(Collectors.groupingBy(Modpack::how, TreeMap::new, Collectors.mapping(o -> o.id.substring(mod.length() + 1), Collectors.toList())));
        return by.isEmpty() ? "" : "\nIts recipes that aren't as " + mod + " ships them: " + by.entrySet().stream().map(e -> e.getKey() + ": " + String.join(", ", e.getValue().stream().limit(40).toList()) + (e.getValue().size() > 40 ? " and " + (e.getValue().size() - 40) + " more" : "")).collect(Collectors.joining("; ")) + ".";
    }
    /** The most changed first; past some 150 letters only how many more there are. */
    public static String most(Map<String, Long> of) {
        StringBuilder s = new StringBuilder(); long[] rest = {0, 0};
        of.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey())).forEach(e -> { if (s.length() < 150) s.append(s.isEmpty() ? "" : ", ").append(e.getKey()).append(" (").append(e.getValue()).append(")"); else { rest[0] += e.getValue(); rest[1]++; } });
        return rest[1] == 0 ? s.toString() : s + " and " + rest[0] + " of " + rest[1] + " other mods";
    }
    /** Are the recipes compared? A server's first seconds: no. */
    public static boolean compared() { return many >= 0; }
    /** For his instructions: what sets this game apart from the one he remembers; "" for the plain one. */
    public static String game() {
        long mods = Knowledge.others().count(); int scripts = its.scripts; if (mods == 0 && scripts == 0 && many <= 0) return "";
        String most = most(others.values().stream().flatMap(List::stream).distinct().collect(Collectors.groupingBy(o -> o.id.substring(0, o.id.indexOf(':')), Collectors.counting())));
        return "- This isn't the plain game: it has " + mods + (mods == 1 ? " mod" : " mods") + (scripts == 0 ? "" : " and " + scripts + " scripts of the pack's own") + " (`know` \"mods\")." + (many <= 0 ? "" : " Changed in this pack, so not as you remember them: recipes of " + most + " (`know` and the mod's name lists them).") + "\n";
    }

    /** Those places as the scripts have them, the closest to it first; at most so many, and so many of them for a tag. */
    private static String say(Map<Spot, Integer> rank, int most, int loose, int letters) {
        StringBuilder b = new StringBuilder(); Set<String> had = new HashSet<>(); int told = 0; List<String> left = new ArrayList<>();
        for (Spot s : rank.keySet().stream().sorted(Comparator.comparingInt(rank::get)).toList()) {
            if (had.contains(s.in.file + s.line)) continue; if (told >= most || b.length() > letters || rank.get(s) == 2 && loose-- <= 0) { if (had.add(s.in.file + s.line)) { String l = s.in.lines.get(s.line).strip(); left.add(s.in.file + ", line " + (s.line + 1) + ": " + (l.length() > 90 ? l.substring(0, 90) + "..." : l)); } continue; }
            b.append("\n[").append(s.in.file).append(", line ").append(s.line + 1).append("]\n").append(passage(s, had)); told++; }
        for (int i = 0; i < left.size() && i < 20; i++) b.append(i == 0 ? "\nand, only how they begin:\n" : "\n").append(left.get(i)); return b + (left.size() > 20 ? "\n(and " + (left.size() - 20) + " more)" : "");
    }
    /** That line with what it stands in, what the file says about it, and what's done with the list it's in. */
    private static String passage(Spot s, Set<String> had) {
        List<String> l = s.in.lines; int i = s.line; TreeMap<Integer, String> say = new TreeMap<>(); say.put(i, cut(l.get(i), s.at)); int top = i;
        for (int j = i - 1, d = deep(l.get(i)); j >= 0 && d > 0; j--) { String x = l.get(j); if (x.isBlank() || note(x) || deep(x) >= d) continue; d = deep(x); say.put(j, cut(x, 0)); top = j;
            for (int k = i + 1; k < l.size(); k++) if (!l.get(k).isBlank() && deep(l.get(k)) <= d) { if (l.get(k).matches("\\s*[\\])}].*[a-zA-Z].*")) say.put(k, cut(l.get(k), 0)); break; } }
        for (int k = i + 1, d = deep(l.get(i)); k < l.size() && k < i + 14; k++) { String x = l.get(k); boolean in = x.isBlank() || deep(x) > d; if (in ? !x.isBlank() : say.lastKey() > i && x.matches("\\s*[\\])}].*")) say.put(k, cut(x, 0)); if (!in) break; } // (what a handler or a new thing is made to do stands under it)
        for (int j : List.copyOf(say.keySet())) { Matcher m = LIST.matcher(l.get(j)); if (!m.find()) continue; Pattern used = Pattern.compile("(?<![\\w.])" + Pattern.quote(m.group(1)) + "(?!\\w)"); int n = 0; for (int k = 0; k < l.size() && n < 2; k++) if (!say.containsKey(k) && !note(l.get(k)) && used.matcher(l.get(k)).find()) { say.put(k, cut(l.get(k), 0)); n++; } }
        String why = notes(l, i - 1); if (why.isEmpty()) why = notes(l, top - 1); if (why.isEmpty()) { int e = 0; while (e < l.size() && note(l.get(e))) e++; why = notes(l, e - 1); }
        StringBuilder b = new StringBuilder(why.isEmpty() || !had.add(why) ? "" : why + "\n"); int last = -1; for (var e : say.entrySet()) { b.append(last >= 0 && e.getKey() > last + 1 ? "...\n" : "").append(e.getValue()).append('\n'); last = e.getKey(); had.add(s.in.file + e.getKey()); }
        return b.toString().stripTrailing();
    }
    private static final Pattern LIST = Pattern.compile("^\\s*(?:\\w+\\s+)?(\\w+)\\s*(?:(?::|as)\\s*[\\w\\[\\]<>]+\\s*)?=(?![=>])");
    private static int deep(String l) { int n = 0; while (n < l.length() && Character.isWhitespace(l.charAt(n))) n++; return n; }
    private static boolean note(String l) { return l.strip().matches("(//|#|/\\*|\\*).*"); }
    /** The words the pack's maker wrote over that line. */
    private static String notes(List<String> l, int end) { int from = end + 1; while (from > 0 && note(l.get(from - 1))) from--; String s = String.join("\n", l.subList(from, end + 1).stream().map(String::strip).toList()); return s.length() > 400 ? s.substring(0, 400) + "..." : s; }
    /** A line of hundreds of names: how it begins, where that one stands, how it ends. */
    private static String cut(String l, int at) {
        String s = l.strip(); at -= deep(l); if (s.length() <= 360) return s; int from = Math.max(180, at - 20), to = Math.min(s.length() - 120, at + 80);
        return s.substring(0, 180) + (to > from ? (from > 180 ? " ... " : "") + s.substring(from, to) : "") + " ... " + s.substring(s.length() - 120);
    }

    // ------------------------------------------------------------------ the mods' settings

    private static void settings(UnmodifiableConfig in, List<String> out) {
        for (Object v : in.valueMap().values()) if (v instanceof UnmodifiableConfig c) settings(c, out); else if (v instanceof ModConfigSpec.ConfigValue<?> s) try {
            String name = String.join(".", s.getPath()), is = word(s.get()), was = word(s.getDefault()); if (!is.equals(was) && !HUSH.matcher(name).find() && !(is + was).contains("://")) out.add(name + " = " + shown(is) + " (the mod's own: " + shown(was) + ")"); } catch (RuntimeException e) { /* (a default that wants more than is there yet) */ }
    }
    private static String word(Object v) { return v instanceof Number n && n.doubleValue() == Math.rint(n.doubleValue()) && Math.abs(n.doubleValue()) < 1e15 ? "" + n.longValue() : v instanceof Enum<?> e ? e.name() : String.valueOf(v); }
    private static String shown(String v) { return v.length() > 120 ? v.substring(0, 120) + "... (" + v.length() + " letters)" : v; }
    /** Which settings of that mod aren't as it ships them, whose code gives only its own: what the loader has loaded, no file read. His own mod's are nobody's business. */
    static String set(String mod) {
        List<String> l = new ArrayList<>(); if (!mod.equals(ClaudeMod.MODID)) for (var c : ModConfigs.getModConfigs(mod)) if (c.getSpec() instanceof ModConfigSpec s && s.isLoaded()) settings(s.getValues(), l); if (l.isEmpty()) return "";
        StringBuilder b = new StringBuilder("\nSettings of " + mod + " that aren't here as its code has them:"); int n = 0; while (n < l.size() && b.length() < 2000) b.append("\n- ").append(l.get(n++)); return b + (n < l.size() ? "\n(and " + (l.size() - n) + " more)" : "");
    }
}
