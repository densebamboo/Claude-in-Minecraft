package com.claudemod.director;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;

/**
 * The pages a mod's guide book and the pack's quest book hold, as a player reads them (the pack map 12-21, its move 10: 12 mods; Lore
 * reads translations, so a book kept as files was out of his reach: AE2's 125 markdown pages, the drawing of a portal's frame, every quest).
 * Read by their shape, no mod by name: a data file with a list of pages (and a drawing's pattern with its key), a markdown page, and
 * a quest book in the pack's config (chapters beside their texts). He gets one by asking for its thing, its title or words in it (look_up,
 * know); nothing here is ever told unasked.
 */
public final class Pages {
    private Pages() {}

    /** One page: its book, the chapter in it, its title, the things it's about (ids) and what it says. */
    record Page(String book, String chapter, String title, Set<String> about, String text, Quests.Quest quest, String named, String worded) { // (quest: null on a guide's page; the last two: its title and text as plain words, for finding it)
        Page(String book, String chapter, String title, Set<String> about, String text, Quests.Quest quest) { this(book, chapter, title, about, text, quest, norm(title), norm(text)); } }

    private static final int PART = 900; // (characters of a page told at once; the rest by "part 2")
    /** Folders of a mod's files that hold the game's own kinds of file, never a page. */
    private static final Set<String> NOT_PAGES = Set.of("textures", "models", "blockstates", "sounds", "lang", "shaders", "particles", "atlases", "font", "recipe", "recipes", "loot_table", "loot_tables", "loot_modifiers", "tags", "worldgen", "structure", "structures", "advancement", "advancements", "neoforge", "damage_type", "enchantment", "data_maps", "dimension", "dimension_type", "texts");
    private static final Pattern OTHER_LANGUAGE = Pattern.compile("_?(?!en_us$)[a-z]{2}_[a-z]{2,3}");
    private static CompletableFuture<List<Page>> read;

    /** Off the server's thread, as the world starts: hundreds of jars. */
    public static synchronized void load() { read = CompletableFuture.supplyAsync(Pages::readAll); }
    private static synchronized List<Page> all() { if (read == null) load(); return read.join(); }
    /** Those of the pack's quest book. */
    static List<Page> quests() { return all().stream().filter(p -> p.quest != null).toList(); }

    // ------------------------------------------------------------------ what he asks

    /** What the books say to that: a list of them, one's titles, or the page on a thing, by a title or with those words. "" with nothing. */
    static String on(com.claudemod.entity.ClaudeEntity who, List<String> asked, Set<String> ids) {
        List<Page> all = all(); if (all.isEmpty() || asked.isEmpty()) return "";
        List<String> w = new ArrayList<>(asked); int part = 1;
        if (w.size() > 2 && w.get(w.size() - 2).equals("part") && w.get(w.size() - 1).matches("\\d{1,3}")) { part = Integer.parseInt(w.get(w.size() - 1)); w = w.subList(0, w.size() - 2); }
        String name = norm(String.join(" ", w).replaceFirst("^[a-z0-9_.-]+:", "")); if (name.isEmpty()) return "";
        if (Set.of("guides", "guide", "books", "quests", "quest book", "guide books").contains(name)) return shelf(all, name.startsWith("quest"), who);
        List<Page> in = all.stream().filter(p -> norm(p.book).equals(name) || norm(p.chapter).equals(name)).toList();
        if (in.size() > 1 && all.stream().noneMatch(p -> p.named.equals(name))) { Quests.State own = Quests.state(who, in); return " Pages in " + in.get(0).book + (norm(in.get(0).chapter).equals(name) ? ", chapter " + in.get(0).chapter : "") + ": " + String.join("; ", in.stream().map(p -> p.title + (own == null || p.quest == null ? "" : own.mark(p.quest))).distinct().limit(60).toList()) + "."; }
        List<String> need = List.of(name.split(" ")); Map<Page, Integer> rank = new LinkedHashMap<>();
        for (Page p : all) { int r = p.named.equals(name) ? 0 : p.about.stream().anyMatch(ids::contains) ? 1 : has(p.named, need) ? 2 : has(p.worded, need) ? 3 : 9; if (r < 9) rank.put(p, r); }
        List<Page> by = rank.keySet().stream().sorted(Comparator.<Page>comparingInt(rank::get).thenComparingInt(p -> p.title.length())).toList(); if (by.isEmpty()) return "";
        StringBuilder b = new StringBuilder(); Set<Page> told = new LinkedHashSet<>();
        Page g = by.stream().filter(p -> p.quest == null && (rank.get(p) < 3 || ids.isEmpty())).findFirst().orElse(null); // (a page that only mentions a thing he can look up is named at the end, not told)
        if (g != null) { List<String> parts = parts(g.text); int at = part; if (rank.get(g) == 3 && part == 1) for (int i = 0; i < parts.size(); i++) if (has(norm(parts.get(i)), need)) { at = i + 1; break; } // (found by its words: the part they're in)
            at = Math.min(at, parts.size()); told.add(g);
            b.append(" The page \"").append(g.title).append("\" in ").append(g.book).append(parts.size() > 1 ? " (part " + at + " of " + parts.size() + "; the others: \"" + g.title + " part N\")" : "").append(": ").append(RECIPE.matcher(parts.get(at - 1)).replaceAll(m -> { String r = Knowledge.recipe((net.minecraft.server.level.ServerLevel) who.level(), m.group(1)); return java.util.regex.Matcher.quoteReplacement(r == null ? "(The recipe drawn there, " + m.group(1) + ", isn't in this game.)" : r); })); }
        List<Page> quests = by.stream().filter(p -> p.quest != null).toList(); Quests.State own = Quests.state(who, quests); int best = quests.isEmpty() ? 9 : rank.get(quests.get(0));
        for (Page q : quests) if (told.size() < (g == null ? 3 : 4) && (rank.get(q) <= 1 || rank.get(q) == best && ids.isEmpty())) { told.add(q); b.append(" Quest \"").append(q.title).append("\" (").append(q.chapter).append("): ").append(q.text.length() > 500 ? q.text.substring(0, 497) + "..." : q.text).append(own == null ? "" : own.yours(q.quest)); }
        List<String> more = by.stream().filter(p -> !told.contains(p)).map(Page::title).distinct().limit(6).toList();
        if (!more.isEmpty()) b.append(" Also named in the pages: ").append(String.join("; ", more)).append(".");
        return b.toString();
    }
    private static String shelf(List<Page> all, boolean quests, com.claudemod.entity.ClaudeEntity who) {
        Map<String, Map<String, Integer>> books = new TreeMap<>(); for (Page p : all) if (p.quest != null || !quests) books.computeIfAbsent(p.book, k -> new LinkedHashMap<>()).merge(p.chapter, 1, Integer::sum);
        if (books.isEmpty()) return quests ? " There's no quest book in this game." : "";
        List<String> l = new ArrayList<>(); books.forEach((k, v) -> l.add(k + " (" + v.values().stream().mapToInt(i -> i).sum() + " pages; " + String.join(", ", v.keySet().stream().filter(c -> !c.isEmpty()).limit(40).toList()) + ")"));
        return " Written in this game: " + String.join(". ", l) + ". Ask for a chapter for its titles, a title for its page." + (quests ? Quests.all(who) : "");
    }
    private static String norm(String t) { return String.join(" ", Hands.words(t.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}0-9]+", " ").trim())); }
    private static boolean has(String text, List<String> words) { String t = " " + text + " "; for (String w : words) if (!t.contains(" " + w + " ") && !t.contains(" " + w + "s ")) return false; return true; }
    /** A page's text in pieces he's told one at a time, cut between words. */
    private static List<String> parts(String t) {
        List<String> out = new ArrayList<>(); String rest = t;
        while (rest.length() > PART) { int cut = rest.lastIndexOf(". ", PART); if (cut < PART / 2) cut = rest.lastIndexOf(' ', PART); if (cut < PART / 2) cut = PART - 1; out.add(rest.substring(0, cut + 1).trim()); rest = rest.substring(cut + 1); }
        out.add(rest.trim()); return out;
    }

    // ------------------------------------------------------------------ the files

    private static List<Page> readAll() {
        long t0 = System.nanoTime(); Map<String, JsonObject> json = new LinkedHashMap<>(); Map<String, String> plans = new HashMap<>(); List<Page> out = new ArrayList<>();
        for (var f : net.neoforged.fml.ModList.get().getModFiles()) for (String top : List.of("assets", "data")) {
            Path root = f.getFile().findResource(top); if (!Files.isDirectory(root)) continue;
            each(root, 12, p -> {
                String rel = root.relativize(p).toString().replace('\\', '/'), low = rel.toLowerCase(Locale.ROOT); if (rel.indexOf('/') < 0 || low.contains("readme")) return;
                if (low.endsWith(".md")) { Page m = markdown(rel, Files.readString(p)); if (m != null) out.add(m); }
                else if (low.endsWith(".json")) { String s = Files.readString(p); boolean pages = s.contains("\"pages\""), plan = s.contains("\"pattern\"") && s.contains("\"mapping\""); if (!pages && !plan) return;
                    JsonElement j = JsonParser.parseString(s); if (!j.isJsonObject()) return; JsonObject o = j.getAsJsonObject();
                    if (o.has("pages") && o.get("pages").isJsonArray()) json.put(rel, o); else if (o.has("pattern")) plans.put(rel.substring(0, rel.indexOf('/')) + ":" + stem(rel), plan(o)); } });
        }
        json.forEach((rel, o) -> { try { Page p = pages(rel, o, plans); if (p != null) out.add(p); } catch (RuntimeException e) { ClaudeMod.LOGGER.info("[Claude pages] {} can't be read: {} (Pages.readAll)", rel, e.toString()); } });
        int guides = out.size(); Path config = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        each(config, 6, p -> { if (p.getFileName().toString().equals("en_us.snbt") && p.getParent().getFileName().toString().equals("lang") && Files.isDirectory(p.getParent().resolveSibling("chapters"))) quests(p, p.getParent().resolveSibling("chapters"), out); });
        ClaudeMod.LOGGER.info("[Claude pages] {} guide pages and {} quests read in {} ms (Pages.readAll)", guides, out.size() - guides, (System.nanoTime() - t0) / 1_000_000);
        return List.copyOf(out);
    }
    private interface Read { void at(Path p) throws Exception; }
    private static void each(Path root, int depth, Read r) {
        try { Files.walkFileTree(root, Set.of(), depth, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path d, BasicFileAttributes a) { String n = d.getFileName() == null ? "" : d.getFileName().toString().replace("/", ""); return !d.equals(root) && (root.relativize(d).getNameCount() == 2 && NOT_PAGES.contains(n) || OTHER_LANGUAGE.matcher(n).matches()) ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE; }
            @Override public FileVisitResult visitFile(Path p, BasicFileAttributes a) { try { r.at(p); } catch (Exception | LinkageError e) { ClaudeMod.LOGGER.info("[Claude pages] {} can't be read: {} (Pages.each)", p, e.toString()); } return FileVisitResult.CONTINUE; }
            @Override public FileVisitResult visitFileFailed(Path p, IOException e) { return FileVisitResult.CONTINUE; } });
        } catch (IOException e) { ClaudeMod.LOGGER.info("[Claude pages] {} can't be walked: {} (Pages.each)", root, e.toString()); }
    }
    private static String stem(String rel) { String n = rel.substring(rel.lastIndexOf('/') + 1); return n.substring(0, n.lastIndexOf('.')); }
    /** {its book, the chapter in it}, by the folders it lies in: the book is the one its language's folder is in, else the first (ns/books/lexicon/en_us/mana/pool.json is "ns's lexicon", "mana"). */
    private static String[] place(String rel) {
        List<String> d = new ArrayList<>(List.of(rel.split("/"))); String ns = d.remove(0); d.remove(d.size() - 1); int l = d.indexOf("en_us"); if (l >= 0) { d.remove(l); if (l > 1) d.subList(0, l - 1).clear(); }
        return new String[] {ns + "'s " + (d.isEmpty() ? "guide" : d.get(0).replace('_', ' ')), d.size() < 2 ? "" : String.join(" ", d.subList(1, d.size())).replaceAll("[_-]", " ")};
    }

    /** A page in markdown: the title and the things it's about from its head, links to a thing as that thing's name, the other tags out. */
    private static Page markdown(String rel, String s) {
        String ns = rel.substring(0, rel.indexOf('/')), head = "", body = s.replace("\r", ""); Set<String> about = new LinkedHashSet<>(Set.of(ns + ":" + stem(rel)));
        if (body.startsWith("---\n") && body.indexOf("\n---", 4) > 0) { int e = body.indexOf("\n---", 4); head = body.substring(4, e); body = body.substring(e + 4); }
        var t = Pattern.compile("(?m)^\\s*title:\\s*[\"']?(.+?)[\"']?\\s*$").matcher(head); var h = Pattern.compile("(?m)^#\\s+(.+)$").matcher(body); String title = t.find() ? t.group(1) : h.find() ? h.group(1) : stem(rel).replaceAll("[_-]", " ");
        var ids = Pattern.compile("(?m)^\\s*-\\s*([a-z0-9_.-]+:[a-z0-9_./-]+)\\s*$").matcher(head); while (ids.find()) about.add(ids.group(1));
        body = Pattern.compile("<\\w*Link\\b[^>]*?\\bid=\"([^\"]+)\"[^>]*>").matcher(body).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(shown(m.group(1).contains(":") ? m.group(1) : ns + ":" + m.group(1))));
        body = body.replaceAll("(?s)<!--.*?-->|<[^>]*>", " ").replaceAll("!\\[[^\\]]*]\\([^)]*\\)", " ").replaceAll("(?m)^#+\\s*(.+)$", "$1.").replaceAll("\\*\\*|`", "");
        body = Lore.plain(body); String[] at = place(rel); return body.length() < 20 ? null : new Page(at[0], at[1], Lore.plain(title), about, body, null);
    }
    /** A page's links and colour marks as they read: [the bowl](entry://x) is "the bowl", [](item://a:b) that item's name, [#](ff0000) nothing. */
    static String links(String v) { return Pattern.compile("\\[([^\\]]*)]\\(([^)]*)\\)").matcher(v).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(m.group(1).equals("#") ? "" : m.group(1).isEmpty() && m.group(2).startsWith("item://") ? shown(m.group(2).substring(7)) : m.group(1))); }
    private static String shown(String id) { var k = ResourceLocation.tryParse(id); return k != null && BuiltInRegistries.ITEM.containsKey(k) ? BuiltInRegistries.ITEM.get(k).getDescription().getString() : id.substring(id.indexOf(':') + 1).replace('_', ' '); }

    /** A recipe drawn on a page, by its id: what it says is looked up as he reads it, for the pack may have changed it. (A ritual's page told him all about it but what it takes: main, 12-30 02:01, his own report) */
    private static final Pattern RECIPE = Pattern.compile("\u27e6([^\u27e7]+)\u27e7");
    private static final Set<String> TEXT = Set.of("text", "title", "heading", "header", "subtitle", "description", "translate", "literal");
    /** A guide's entry kept as data: its name, the things it shows, and each page's words and drawing. */
    private static Page pages(String rel, JsonObject o, Map<String, String> plans) {
        String ns = rel.substring(0, rel.indexOf('/')); Set<String> about = new LinkedHashSet<>(Set.of(ns + ":" + stem(rel))); if (o.has("icon")) things(o.get("icon"), about);
        List<String> said = new ArrayList<>(); for (JsonElement p : o.getAsJsonArray("pages")) if (p.isJsonPrimitive()) said.add(words(p)); else body(p, "", said, about, plans);
        String title = o.has("name") ? words(o.get("name")) : o.has("title") ? words(o.get("title")) : stem(rel).replace('_', ' ');
        String text = String.join(" ", said.stream().filter(x -> !x.isBlank()).toList()).trim(); String[] at = place(rel); return text.length() < 20 ? null : new Page(at[0], at[1], title, about, text, null);
    }
    private static void body(JsonElement j, String key, List<String> said, Set<String> about, Map<String, String> plans) {
        if (j.isJsonArray()) { j.getAsJsonArray().forEach(x -> body(x, key, said, about, plans)); return; }
        if (j.isJsonPrimitive()) { String v = j.getAsString(); if (TEXT.contains(key)) said.add(words(j)); else if (plans.containsKey(v)) said.add(plans.get(v)); else if (key.contains("recipe") && v.contains(":") && ResourceLocation.tryParse(v) != null) said.add("\u27e6" + v + "\u27e7"); else if (key.equals("item")) things(j, about); return; }
        if (!j.isJsonObject()) return; JsonObject o = j.getAsJsonObject(); if (o.has("pattern") && o.has("mapping")) { said.add(plan(o)); return; }
        o.entrySet().stream().sorted(Comparator.comparingInt(e -> e.getKey().equals("title") || e.getKey().equals("heading") ? 0 : 1)).forEach(e -> body(e.getValue(), e.getKey(), said, about, plans));
    }
    private static String words(JsonElement j) { if (j.isJsonObject()) { List<String> l = new ArrayList<>(); body(j, "", l, new LinkedHashSet<>(), Map.of()); return String.join(" ", l); } return j.isJsonPrimitive() ? Lore.plain(Language.getInstance().getOrDefault(j.getAsString(), j.getAsString())) : ""; }
    private static void things(JsonElement j, Set<String> about) { if (j.isJsonObject()) j.getAsJsonObject().entrySet().forEach(e -> things(e.getValue(), about)); else if (j.isJsonPrimitive()) { String id = j.getAsString().replaceAll("[\\[{#].*", ""); var k = ResourceLocation.tryParse(id); if (id.contains(":") && k != null && BuiltInRegistries.ITEM.containsKey(k)) about.add(id); } }
    /** A drawing of something built of blocks, as its layers and its key. */
    private static String plan(JsonObject o) {
        List<String> layers = new ArrayList<>(), key = new ArrayList<>(); for (JsonElement l : o.getAsJsonArray("pattern")) { List<String> rows = new ArrayList<>(); if (l.isJsonArray()) l.getAsJsonArray().forEach(r -> rows.add(r.getAsString())); else rows.add(l.getAsString()); layers.add(String.join("/", rows)); }
        if (o.get("mapping").isJsonObject()) for (var e : o.getAsJsonObject("mapping").entrySet()) { String v = e.getValue().isJsonPrimitive() ? e.getValue().getAsString() : e.getValue().isJsonObject() ? e.getValue().getAsJsonObject().entrySet().stream().filter(x -> !x.getKey().equals("type") && x.getValue().isJsonPrimitive()).map(x -> x.getValue().getAsString()).findFirst().orElse("") : ""; if (!v.isEmpty()) key.add(e.getKey() + " = " + v); }
        return "How it's built, layer by layer from the top, a layer's rows between slashes: " + String.join(" | ", layers) + "; " + String.join(", ", key) + " (a space or _: any block).";
    }

    /** The pack's quest book: every quest with its text, what it asks, what it comes after and what it gives. */
    private static void quests(Path lang, Path chapters, List<Page> out) throws Exception {
        String mod = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().relativize(lang).getName(0).toString(); ClientEcho.messages(mod); // (its folder has its mod's name; its code is read from now on, not at his first click)
        CompoundTag said = snbt(Files.readString(lang)); List<CompoundTag> files = new ArrayList<>(); try (var s = Files.list(chapters)) { for (Path p : s.filter(x -> x.toString().endsWith(".snbt")).sorted().toList()) files.add(snbt(Files.readString(p))); }
        Map<String, String> titles = new HashMap<>(); for (CompoundTag ch : files) for (Tag t : ch.getList("quests", Tag.TAG_COMPOUND)) { CompoundTag q = (CompoundTag) t; String id = q.getString("id"), n = text(said, "quest." + id + ".title"); titles.put(id, n.isEmpty() ? asks(said, q, "tasks", false).values().stream().findFirst().orElse("") : n); }
        for (CompoundTag ch : files) { String chapter = text(said, "chapter." + ch.getString("id") + ".title"); if (chapter.isEmpty()) chapter = ch.getString("filename").replace('_', ' ');
            for (Tag t : ch.getList("quests", Tag.TAG_COMPOUND)) { CompoundTag q = (CompoundTag) t; String id = q.getString("id"); if (q.getBoolean("invisible")) continue; Set<String> about = new LinkedHashSet<>(); for (Tag k : q.getList("tasks", Tag.TAG_COMPOUND)) ids(k, about);
                List<String> after = new ArrayList<>(); Set<Long> its = new LinkedHashSet<>(); for (Tag d : q.getList("dependencies", Tag.TAG_STRING)) { after.add("\"" + titles.getOrDefault(d.getAsString(), "another quest") + "\""); its.add(Long.parseUnsignedLong(d.getAsString(), 16)); } int least = q.getInt("min_required_dependencies"), need = least > 0 ? Math.min(least, its.size()) : q.getString("dependency_requirement").startsWith("one") ? Math.min(1, its.size()) : its.size();
                String words = text(said, "quest." + id + ".quest_subtitle") + " " + text(said, "quest." + id + ".quest_desc"), todo, gives; Map<Long, String> tasks = asks(said, q, "tasks", true), rewards = asks(said, q, "rewards", true); todo = String.join(", ", tasks.values()); gives = String.join(", ", rewards.values());
                out.add(new Page("the quest book", chapter, titles.get(id), about, (words.trim() + (todo.isEmpty() ? "" : " To do: " + todo + ".") + (after.isEmpty() ? "" : " Comes after " + String.join(", ", after) + (need < its.size() ? " (any " + (need == 1 ? "one" : need) + " of them)" : "") + ".") + (gives.isEmpty() ? "" : " Gives: " + gives + ".")).trim(), new Quests.Quest(mod, Long.parseUnsignedLong(id, 16), its, need, tasks, rewards))); } }
    }
    private static String text(CompoundTag said, String key) { Tag t = said.get(key); String v = t instanceof ListTag l ? String.join(" ", l.stream().map(Tag::getAsString).toList()) : t instanceof StringTag s ? s.getAsString() : ""; return Lore.plain(v.replaceAll("(?<!\\\\)&[0-9a-fk-or]|\\{[^}]*}", "").replace("\\&", "&")); }
    /** What a quest asks or gives, by its number, in its own words or its data's: "16 brass_ingot", "dimension the_nether". */
    private static Map<Long, String> asks(CompoundTag said, CompoundTag q, String list, boolean all) {
        Map<Long, String> l = new LinkedHashMap<>(); for (Tag t : q.getList(list, Tag.TAG_COMPOUND)) { if (!all && !l.isEmpty()) break; CompoundTag c = (CompoundTag) t; long at = Long.parseUnsignedLong(c.getString("id"), 16); String own = text(said, (list.equals("tasks") ? "task." : "reward.") + c.getString("id") + ".title"), type = c.getString("type"); if (type.equals("choice")) { l.put(at, Quests.PICK); continue; } if (!own.isEmpty() || type.equals("command")) { l.put(at, own.isEmpty() ? "runs " + c.getString("command") : own); continue; }
            if (c.contains("item")) { CompoundTag i = c.getCompound("item"); String id = i.isEmpty() ? c.getString("item") : i.getString("id"); long n = Math.max(1, c.getLong("count")) * Math.max(1, i.getInt("count")); l.put(at, (all ? n + " " : "") + Knowledge.id(ResourceLocation.parse(id))); continue; }
            List<String> v = new ArrayList<>(); for (String k : c.getAllKeys().stream().sorted().toList()) if (!Set.of("id", "type", "icon").contains(k) && !(c.get(k) instanceof CompoundTag)) { String x = c.get(k) instanceof NumericTag n ? String.valueOf(n.getAsNumber()) : c.get(k).getAsString(); if (!x.isEmpty()) v.add((k.equals(type) ? "" : k + " ") + x); }
            l.put(at, (type.replace('_', ' ') + " " + String.join(", ", v)).trim()); }
        return l;
    }
    private static void ids(Tag t, Set<String> about) { if (t instanceof CompoundTag c) for (String k : c.getAllKeys()) { Tag v = c.get(k); if (v instanceof StringTag s && s.getAsString().contains(":") && !k.equals("type") && !k.equals("advancement")) about.add(s.getAsString()); else ids(v, about); } }
    /** The game's own text form of data, but with line ends where it wants commas. */
    private static CompoundTag snbt(String s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        StringBuilder b = new StringBuilder(); boolean in = false; char last = '{';
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i);
            if (in) { if (c == '\\' && i + 1 < s.length()) { char n = s.charAt(++i); b.append(n == '"' || n == '\\' ? "\\" + n : " "); continue; } b.append(c); if (c == '"') in = false; continue; }
            if (c == '"') in = true; if (c == '\n' && "{[,:".indexOf(last) < 0) { b.append(','); last = ','; } b.append(c); if (!Character.isWhitespace(c)) last = c; }
        String t = b.toString().trim(); return TagParser.parseTag(t.endsWith(",") ? t.substring(0, t.length() - 1) : t);
    }
}
