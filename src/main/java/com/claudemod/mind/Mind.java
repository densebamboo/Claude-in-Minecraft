package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Clocks;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Whereabouts;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * His one mind: one running conversation with Claude, who plays the body through tools (Tools) and hears what happens as events. Nothing else picks work
 * for him while it leads: ClaudeEntity calls tick() where ClaudeLife.tick was, and ClaudeLife.mindTick runs only the body's senses, clocks and reflexes.
 *
 * A call that needs his hands is held open until its job is really over (Job). When something he has to hear breaks in (a person speaking, a hurt, a job
 * getting nowhere) the open calls are answered "running" and he can act; each one's end follows as a late result (the API's async tools).
 * The conversation is append-only, one request at a time, and belongs to him: it dies with the server.
 */
public final class Mind {
    /** Stages: stands in for the API; takes the request body, gives a response body. Set, it also turns the mind on. */
    public static Function<JsonObject, JsonObject> testHead;
    /** Stages: his answer comes when this is done (null: at once). */
    public static java.util.concurrent.CompletableFuture<Void> testLate;
    static final int WAIT_MAX = 600;

    /** One tool call of his. */
    static final class Call {
        final String id, name; final JsonObject in; Job job; boolean told, /* the conversation that made it is over: its end comes as a line */ loose; int at, /* he has heard that its end is near, and till this tick that counts */ near; Door.In open; /** The `wait` it was called behind, in one answer: while that one is open its turn hasn't come. */ Call behind; /** A `wait` for something: more than words stood ahead of it in the same answer, or his hands were at something while it was open. */ boolean after; /** A `wait`: the job of an earlier answer that he had going, as far as he knew, when he called it. It's for the end of that one. */ Call on;
        /** Which block of a ship he means by a cell in it (FarSight.meant). */ java.util.function.BiPredicate<net.minecraft.core.BlockPos, net.minecraft.core.BlockPos> meant;
        Call(String id, String name, JsonObject in) { this.id = id; this.name = name; this.in = in; }
        String says() { return name + (in.size() == 0 || name.equals("report") ? "" : name.equals("note") && Tools.everywhere(in) ? " {a line for every world}" : " " + ADDRESS.matcher(in.toString()).replaceAll("[address]")); }
    }

    public ClaudeEntity g;
    final Map<String, Call> owed = new LinkedHashMap<>();                    // his calls with no result yet
    final List<String> news = new ArrayList<>();                     // lines to send after them
    final ArrayDeque<Call> line = new ArrayDeque<>();                // calls waiting for his hands, in order
    Call hands;                                                              // the call his hands are on
    boolean wake, late, person; private Talk talk;                           // (talk: the API, or a session)
    public UUID follow; /** ... and gets off what he sits on for it. */ public boolean afoot; /** What stopped his body last on the way along with them. */ public String halt = "";
    /** The mods' mobs he has been told of in this conversation, word for word: once is enough. (Main, 12-24: a fourteenth of all he was told in four hours he had had before, from these) */
    public final Set<String> cards = new HashSet<>();
    private boolean packFull, sheltered;
    /** The spots his looks named: seen. */
    public final it.unimi.dsi.fastutil.longs.LongOpenHashSet shown = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(); String window = "";
    private record Line(String who, String words, int at) { }
    private final List<Line> heard = new ArrayList<>();                      // what people really said
    private final Map<String, Integer> warned = new HashMap<>(), told = new LinkedHashMap<>(); // (told: the game's lines, when each last came)
    /** What fell for him where he dug or struck something down, till it's fetched or he has heard that its time runs out. */ final Set<net.minecraft.world.entity.item.ItemEntity> lying = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private boolean company;                                                // somebody who can wake him was on a second ago
    private int aloneAt = -1;                                                // when the last other player left (-1: somebody is on)
    private final Map<net.minecraft.core.GlobalPos, String> cooking = new LinkedHashMap<>();
    // the watch on the job in hand
    private Job watched; private int lastGain, nextSay, got; private final Set<Long> ground = new HashSet<>(); private final Map<Item, Integer> most = new HashMap<>(); private float foe; private net.minecraft.world.phys.Vec3 setOut, carried;
    // the body, for its events
    private float hp = -1, hpFrom, toldLoss, toldHp; private int hurtAt = -1, freeSince = -1, lostFor, goneFor; private final Map<String, Float> hurts = new LinkedHashMap<>(); private Job fullSaid; private String going = ""; private long dayTime = -1; private boolean begun;

    /** An e-mail address, by its shape. Claude Code tells a session the one of the account it runs on: it goes in no chat, sign or log. */
    static final java.util.regex.Pattern ADDRESS = java.util.regex.Pattern.compile("[\\w.+-]+\\s?[@\uFF20]\\s?[\\w-]+(\\.\\w{2,})+");

    /** The structures he knows by heart, once he has seen enough of them. */
    public final com.claudemod.director.ByHeart heart = new com.claudemod.director.ByHeart();
    private Mind(ClaudeEntity g) { this.g = g; var o = g.getServer() == null || com.claudemod.entity.life.CombatLog.botLog(g) == null ? null : com.claudemod.entity.life.LearnedStore.load(g.getGameProfile().getName(), com.claudemod.entity.life.LearnedStore.Kind.RECORD, "notes"); if (o != null && o.get("lines") instanceof com.google.gson.JsonArray a) for (var l : a) if (l.isJsonPrimitive()) notes.add(new Note(l.getAsString(), null, true)); }

    /** The new head leads (the setting, with a key to ask with; or a stage's stand-in). */
    public static boolean leads() {
        if (testHead != null) return true;
        return "mind".equalsIgnoreCase(Config.HEAD.get()) && Config.ENABLE_LLM.get() && (session() || !Config.ANTHROPIC_API_KEY.get().isBlank());
    }
    /** A Claude Code session is his mind (the setting, read each tick), not the API. */
    public static boolean session() { return testHead == null && "session".equalsIgnoreCase(Config.MIND.get()); }
    public static boolean on(ClaudeEntity g) { return g != null && leads(); }
    public static Mind of(ClaudeEntity g) { if (g.mind == null) g.mind = new Mind(g); g.mind.g = g; return g.mind; }

    // ------------------------------------------------------------------ what he hears

    /** Someone said something in chat. Who and what, never what it means: that, and whether to answer, is his. */
    public static void heard(ServerPlayer from, String words, boolean directed) {
        List<ClaudeEntity> bots = from.server.getPlayerList().getPlayers().stream().filter(p -> p instanceof ClaudeEntity && p != from).map(ClaudeEntity.class::cast).toList(); boolean one = from instanceof ClaudeEntity;
        Meant meant = one || directed ? null : Meant.of(from, words, bots); boolean first = one && Meant.answers((ClaudeEntity) from, words, bots);
        for (ClaudeEntity c : bots) { Mind m = of(c); ClaudeMod.as(g(c), () -> m.says(from, words, directed, meant)); if (!one) { m.shared = meant != null && meant.shared(c); m.first = null; } else if (first && m.shared && m.first == null) m.first = m.news.get(m.news.size() - 1); }
    }
    /** Somebody said that, to all or to him alone. */
    public void says(ServerPlayer from, String words, boolean directed) { says(from, words, directed, null); }
    /** A person's line was for him or another of them, and what one of them has written since: four of them would all answer it in the same moment. */
    private boolean shared; private String first;
    /** Somebody has answered it while he wrote, and he hasn't heard it yet: once he hears that before his own words go out. Null: they go. */
    String beaten() { boolean late = shared && first != null && unheard(first); shared = false; first = null; return late ? "Not said yet: somebody has answered while you were writing, see below. Say it again if there's still something to add." : null; }
    /** meant: whom it's for, where several of them hear it. */
    private void says(ServerPlayer from, String words, boolean directed, Meant meant) {
        Mind m = this; ClaudeEntity c = g; String who = from.getGameProfile().getName();
        m.heard.add(new Line(who, words, c.tickCount)); if (m.heard.size() > 200) m.heard.remove(0); talked(who + ": ", words);
        com.claudemod.entity.life.Perception.glance(c); String at = Tools.gaze(c, from), tag = at == null ? Whereabouts.tag(c, from) : null; Whereabouts.toldLook(c, from, at); // (he turns to whoever speaks)
        if (at != null && (at.startsWith("the ") || at.startsWith("a block at "))) { var q = BOX.matcher(at); if (q.find()) said.add(new Note("day " + (c.level().getDayTime() / 24000 + 1) + ", " + who + ", looking at " + at + ": \"" + esc(words) + "\"", net.minecraft.core.GlobalPos.of(c.level().dimension(), corner(q, 1)), false)); }
        boolean his = meant == null || meant.wakes(c); m.turn(from.getUUID(), null); m.person |= his; m.event(who + (from == c.owner() ? ", who you're with," : "") + (at == null ? "" : (from == c.owner() ? " " : ", ") + "looking at " + at + ",") + (tag == null ? "" : " (you see only " + tag + ")") + " says" + (directed ? " to you" : meant != null ? meant.says(c) : "") + ": \"" + esc(words) + "\"", from instanceof ClaudeEntity ? named(words) : his && wakes(from)); if (!(from instanceof ClaudeEntity) && (meant == null || meant.wakes(c) && !meant.shared(c))) theirs = 0; // (words for all of them gave each the whole count again: 691 lines of theirs in 99 minutes, 12-28)
        String mine = his && !(from instanceof ClaudeEntity) ? m.about(words) : ""; if (!mine.isEmpty()) m.event("[list] On your list, about something " + who + " just named: " + mine + ".", false);
        String thing = his && !(from instanceof ClaudeEntity) ? m.called(words) : ""; if (!thing.isEmpty()) m.event("[game] By the very name " + who + " just used there's something here you've never looked into: " + thing + ".", false);
        String no = m.talk().gone(); if (no != null) from.sendSystemMessage(Component.literal(g(c) + " can't think or answer " + no + ".").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    /** How often another of his kind has woken him since a person last spoke: two of them, each with a last word to the other's, would never end. One of them is forgotten each minute: with a person who only watches, they'd all be deaf to each other after the sixth. */
    private int theirs, theirsAt; private static final int THEIRS = 6, FORGOTTEN = 1200;
    private boolean named(String words) { if (!java.util.regex.Pattern.compile("(?i)\\b" + java.util.regex.Pattern.quote(g(g)) + "\\b").matcher(words).find()) return false;
        int t = g.tickCount, over = theirs == 0 || t < theirsAt ? 0 : (t - theirsAt) / FORGOTTEN; theirs = Math.max(0, theirs - over); theirsAt = theirs == 0 || t < theirsAt ? t : theirsAt + over * FORGOTTEN; // (his ticks begin anew with a new body)
        return theirs < THEIRS && theirs++ >= 0; }
    private int away;
    /** When nobody has been able to think for him for 90 s, whoever is on reads why, once, and once that he's back. (A failed request alone is over after 75: play.mjs tries again after a minute.) */
    private void away() {
        String no = talk.gone(); boolean said = away >= 20 * 90; away = no == null ? 0 : away + 1; if (said == (away >= 20 * 90)) return;
        g.getServer().getPlayerList().broadcastSystemMessage(Component.literal(g(g) + (no == null ? " can think and answer again." : " can't think or answer " + no + ".")).withStyle(net.minecraft.ChatFormatting.GRAY), false);
    }
    /** That player is one he wakes for and has as company (the setting mindWakes). */
    private static boolean wakes(ServerPlayer p) { String who = Config.MIND_WAKES.get(); return who.isBlank() || java.util.Arrays.stream(who.split(",")).anyMatch(n -> n.trim().equalsIgnoreCase(p.getGameProfile().getName())); }
    static String nobody() { return Config.MIND_WAKES.get().isBlank() ? "Nobody else is on" : "Nobody who can wake you is on"; }
    /** A line the game put in his chat or over his hotbar, word for word: read with the next thing sent, never a reason to ask him. Not his own, and not one that is still coming (a bar's changing numbers are the same line). */
    public void game(Component said, boolean bar) {
        String s = said.getString().replace('\n', ' ').trim(); if (s.startsWith("<" + g.getGameProfile().getName() + ">") || beds(said, s)) return;
        Integer was = told.put(bar ? s.replaceAll("\\d+", "#") : s, g.tickCount); if (told.size() > 200) told.remove(told.keySet().iterator().next());
        if (was == null || g.tickCount - was > 1200) event("[game] \"" + esc(s.length() > 600 ? s.substring(0, 600) + "..." : s) + "\"", false);
    }
    /** That line he has already, with more to it: the game's own is no news. */
    public void knows(String line) { told.put(line, g.tickCount); }
    private boolean day;
    /** The tick from which on beds take anybody, by the game's own word (a bed asks for the same; rain and thunder bring it on): at a long job nothing else would tell him. */
    private void dusk() { boolean now = g.level().isDay(); if (day && !now && !g.level().dimensionType().hasFixedTime() && !g.isSleeping()) event("[world] Beds take you from now on." + deep() + evening(), true); day = now; }
    /** Far under the ground the night is none, and he's told so: what he'd sit it out for comes of the dark, at any hour. (12-28: two of them, sixty under the ground in a lit tunnel, stood and waited for the morning) */
    public String deep() { int up = g.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, g.getBlockX(), g.getBlockZ()) - g.getBlockY(); return up <= 16 ? "" : " You're " + up + " below the open sky: down there night and day are the same, and mobs come of the dark at either."; }
    private boolean evening;
    /** What he has on him and where his beds are, once an evening: as beds take him, or sooner where the way is long. (90 s ahead he went at once and stood at his bed, though the clock said how long yet: main, 12-25, 01:33) */
    private String evening() { String s = evening ? "" : Question.night(g); if (s.isEmpty()) return ""; evening = true; return " " + Question.arms(g) + s; }
    private int abed; private long night;
    /** The game's line on who lies in bed, by its key: the number is the news, so it's told each time. Somebody more has lain down and he's up: he hears it now (main, 12-23, 13:22:07: "1/2 players sleeping" rode along, and he sat in `wait` till they called him, 57 s). */
    private boolean beds(Component said, String s) {
        if (!(said.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t) || !t.getKey().matches("sleep\\.(players_sleeping|skipping_night)")) return false;
        int n = t.getArgs().length > 0 && t.getArgs()[0] instanceof Number x ? x.intValue() : 99; long d = g.level().getDayTime() / 24000; // (99: enough of them for the night to pass)
        event("[game] \"" + esc(s) + "\"", n > (d == night ? abed : 0) && !g.isSleeping()); abed = n; night = d; return true;
    }
    private final Map<String, Map<Item, Integer>> given = new LinkedHashMap<>(); private int givenAt;
    /** He picked up what someone threw: told as one line once the last of it is in (G21 12-22: a bucket and a pick thrown to him, his mind never told, and he crafted a bucket). */
    public static void given(ClaudeEntity g, String who, Item item, int n) { if (!on(g)) return; Mind m = of(g); m.given.computeIfAbsent(who, k -> new LinkedHashMap<>()).merge(item, n, Integer::sum); m.givenAt = g.tickCount; }
    private void given() {
        if (given.isEmpty() || g.tickCount - givenAt < 20) return;
        given.forEach((who, what) -> event("[body] You picked up what " + who + " threw: " + String.join(", ", what.entrySet().stream().map(e -> e.getValue() + " " + com.claudemod.director.Knowledge.id(e.getKey())).toList()) + ". You have it on you.", true)); given.clear();
    }
    private final Map<String, Map<Item, Integer>> taken = new LinkedHashMap<>(); private String takenSaid = "";
    /** Somebody took that off the ground before his eyes, his hands on no job: one line of it, which grows till he has heard it. */
    static void took(ClaudeEntity g, String who, Item item, int n) {
        if (!on(g)) return; Mind m = of(g); String was = m.takenSaid; if (!m.unheard(was)) m.taken.clear();
        m.taken.computeIfAbsent(who, k -> new LinkedHashMap<>()).merge(item, n, Integer::sum); m.takenSaid = "[body] " + Job.others(m.taken); m.grows(was, m.takenSaid, false);
    }
    /** That line still waits to be sent to him. */
    public boolean unheard(String line) { return news.contains(line); }
    /** A line that grows till he has heard it: in the place of what it was, else a new one. "": nothing is left of it. */
    public void grows(String was, String line, boolean wakes) { int at = news.indexOf(was); if (at >= 0) news.remove(at); if (!line.isEmpty()) event(line, wakes); }
    /** What takes more than one slot of his pack, the most first. */
    public static String slots(ClaudeEntity g) {
        Map<Item, int[]> n = new LinkedHashMap<>(); for (var s : g.getInventory().items) if (!s.isEmpty()) { int[] v = n.computeIfAbsent(s.getItem(), k -> new int[2]); v[0]++; v[1] += s.getCount(); }
        var l = n.entrySet().stream().filter(e -> e.getValue()[0] > 1).sorted((x, y) -> y.getValue()[0] - x.getValue()[0]).limit(4).map(e -> e.getValue()[0] + " slots of " + com.claudemod.director.Knowledge.id(e.getKey()) + " (" + e.getValue()[1] + ")").toList();
        return l.isEmpty() ? "" : ": " + String.join(", ", l);
    }
    private String lacked = "";
    /** His job wanted a tool made and had no slot for it: told once a job (the dragon run of 12-22, 05:17 to 05:22: 640 cobbled deepslate on him, no stone pick made, the iron one worn on the rock, and only the log knew). */
    public static void noSlot(ClaudeEntity g, Item tool) {
        if (!on(g)) return; Mind m = of(g); if (m.hands == null || m.hands.job == null) return; String key = m.hands.job.id + " " + tool; if (key.equals(m.lacked)) return; m.lacked = key;
        m.event("[body] No free slot in your pack for the " + com.claudemod.director.Knowledge.id(tool) + " your job would make: it goes on without. You carry" + slots(g).replaceFirst("^:", "") + ".", true);
    }
    /** What those who play here with a mind like this want done: one list for all of them. (12-28: four of them, three with their hands free, each waiting for what another would bring) */
    record Want(String by, String text, Set<String> at) {
        @Override public String toString() { return text + " (" + by + " wrote it; " + (at.isEmpty() ? "nobody's at it" : String.join(" and ", at) + (at.size() > 1 ? " are" : " is") + " at it") + ")"; }
    }
    private static final Map<net.minecraft.server.MinecraftServer, List<Want>> WANTS = new java.util.WeakHashMap<>(); // (none for a server: nobody has brought it back or written on it yet)
    List<Want> wants() { return WANTS.computeIfAbsent(g.getServer(), s -> new ArrayList<>()); }
    /** How it stands, as he reads it; "": he's the only one here. */
    public String shared() {
        if (com.claudemod.entity.ClaudeSpawner.names().size() < 2) return ""; var l = WANTS.getOrDefault(g.getServer(), List.of()); if (l.isEmpty()) return " The list you all share is empty.";
        StringBuilder b = new StringBuilder(" On the list you all share:"); for (int i = 0; i < l.size(); i++) b.append(i == 0 ? " " : "; ").append(i + 1).append(". ").append(l.get(i)); return b.append(".").toString();
    }
    /** What he did on it, to the others: whoever's hands are free hears a new line now, and who wrote one hears it's crossed out. */
    void tellAll(String what, String author) { for (ClaudeEntity o : com.claudemod.entity.ClaudeSpawner.all(g.getServer())) if (o != g && on(o)) of(o).event("[list] " + g(g) + " " + what, author == null ? of(o).hands == null : g(o).equals(author)); }
    /** A line about the world or his body. wakes: he hears it now; else it rides along with the next thing sent. */
    public void event(String text, boolean wakes) {
        text = com.claudemod.body.Mods.icons(text); news.add(text); wake |= wakes; if (text.startsWith("[body] ")) placed(text.toLowerCase(java.util.Locale.ROOT));
        if (news.size() > 30) { int old = 0; while (old < news.size() && !news.get(old).startsWith("[game]")) old++; news.remove(old < news.size() ? old : 0); } // (the game's chatter goes before anyone's words)
        ClaudeMod.LOGGER.info("[Claude mind] event{}: {}", wakes ? "" : " (rides along)", hush(text)); if (text.startsWith("[body] ")) com.claudemod.body.Trace.add(g, "told: " + hush(text.substring(7)));
    }
    private static String g(ClaudeEntity c) { return c.getGameProfile().getName(); }
    static String esc(String s) { return s.replace('\n', ' ').replace("<", "&lt;").replace(">", "&gt;"); }
    /** Did that person write that, a whole line of theirs and in the last ten minutes (the words he leans on for touching what is theirs)? */
    boolean said(String who, String words) {
        String w = plain(words); return !w.isEmpty() && heard.stream().anyMatch(h -> h.who.equalsIgnoreCase(who) && g.tickCount - h.at < 20 * 600 && plain(h.words).equals(w));
    }
    /** Did anyone really say a line like that? */
    public boolean heardOne(java.util.function.Predicate<String> line) { return heard.stream().anyMatch(h -> line.test(h.words)); }
    private static String plain(String s) { return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim(); }
    /** A risk is told once; the same call again within two minutes is his decision. */
    public boolean warned(String key) { Integer t = warned.put(key, g.tickCount); return t != null && g.tickCount - t < 2400; }
    /** His furnace is loaded and cooking: no job for a pair of hands. True: a `smelt` leaves it, he hears when it's done. Any other job stands by: it wants what's cooking (its next step does, or he asked to have it on him), and nobody else comes back for it. */
    public static boolean leaves(ClaudeEntity g, BlockPos at, AbstractFurnaceBlockEntity f) {
        if (!on(g)) return false; Mind m = of(g); Job j = Job.on(g); boolean first = m.cooking.putIfAbsent(m.here(at), Tools.stack(f.getItem(0))) == null;
        if (!g.skillQueue.isEmpty() || j != null && !j.what.startsWith("skill smelt ")) { if (j != m.standing) { m.standing = j; m.stands = 0; }
            if (++m.stands == 200) m.event("[body] You stand by the furnace at " + Job.xyz(at) + " for this job: " + Clocks.furnace(f, (ServerLevel) g.level()) + ". `stop` leaves it cooking, and you'd hear when it's done.", true);
            return false; }
        if (first) Job.said(g, "loaded: " + Tools.stack(f.getItem(0)) + " in the furnace at " + Job.xyz(at) + ", " + Clocks.furnace(f, (ServerLevel) g.level()) + ". You'll hear when it's done; then take it out");
        return true;
    }
    private Job standing; private int stands;
    /** He left it cooking: that take did what it was for, and is no try that failed (Watchdog.achieved, stage 3034). */
    public static boolean leftCooking(ClaudeEntity g, BlockPos at) { return on(g) && of(g).cooking.containsKey(of(g).here(at)); }
    /** He took out what was done himself: no news. */
    public static void took(ClaudeEntity g, BlockPos at, AbstractFurnaceBlockEntity f) { if (on(g) && f.getItem(0).isEmpty()) of(g).cooking.remove(of(g).here(at)); }
    /** He closed a furnace, any mod's (Window.shut): with a fire and something still in it, he hears when it's done. */
    public static void left(ClaudeEntity g, BlockPos at) { if (!on(g) || !(g.level().getBlockEntity(at) instanceof AbstractFurnaceBlockEntity f)) return; Mind m = of(g); if (f.getItem(0).isEmpty() || f.getItem(1).isEmpty() && !lit(g.level().getBlockState(at))) m.cooking.remove(m.here(at)); else m.cooking.put(m.here(at), Tools.stack(f.getItem(0))); }
    private static boolean lit(net.minecraft.world.level.block.state.BlockState s) { return s.getOptionalValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT).orElse(false); }
    private net.minecraft.core.GlobalPos here(BlockPos at) { return net.minecraft.core.GlobalPos.of(g.level().dimension(), at.immutable()); }
    /** The furnaces he left cooking in this world. */
    public List<BlockPos> cooking() { return cooking.keySet().stream().filter(p -> p.dimension() == g.level().dimension()).map(net.minecraft.core.GlobalPos::pos).toList(); }

    // ------------------------------------------------------------------ each tick

    public void tick(ServerPlayer them) {
        if (!begun) { begun = true; deaf = g.tickCount; ClaudeLife.interrupt(g, "your new head takes over", false); g.playerGoal = ""; g.commandActive = false; g.staying = false;
            event(Tools.arrival(g, them), false); } // (how things stand is no reason to speak: every restart had him greet and ask what's up)
        talk(); ClaudeLife.mindTick(g, them);
        body(them); begins(); untold(); wear(); given(); if (hands == null && g.tickCount % 20 == 5 && com.claudemod.body.Body.on()) com.claudemod.body.Window.watch(g); watch(); dusk(); doings(); gazing = gaze(them);
        if (hands != null && hands.job.ended < 0 && !ClaudeLife.handsFree(g) && onlyCover()) { Job.said(g, "you're shut in, " + (gap(g).isEmpty() ? "safe" : "but" + gap(g)) + (g.coverStays() ? ". You stay in there till you say otherwise: go anywhere, or `stop` with only \"cover\"" : ". Your body climbs out by itself " + (g.reflexCover() != 0 ? "once what's about has gone" : "when it's light"))); Job.close(g); } // (a night in cover is no job for a pair of hands)
        for (Call c : List.copyOf(owed.values())) if (c.name.equals("wait") && g.tickCount - c.at >= 20 * Math.min(WAIT_MAX, Tools.num(c.in, "timeout_seconds", WAIT_MAX)))
            answer(c, "No news. The wait ended after " + (g.tickCount - c.at) / 20 + " seconds.", null);
        next();
        if (hands != null) { headway(); ending(); overdue(); } else { along(); safe(); }
        eyes(); if (g.tickCount % 40 == 7) packs();
        if (bad != null && hands != null && g.tickCount - badAt >= 10 && hands.at - badAt < 40 && owed.containsKey(hands.id)) { wake = true; badAt = Integer.MAX_VALUE; } // (what failed is back, and he reads it once nothing of that answer is open any more; its next call may come a second behind)
        if (unheard && hands == null && line.isEmpty() && talk.hears()) wake = true; // (he put nothing after it: then the end itself is what he hears next)
        talk.tick(); away();
    }

    /** The first call that waits for his hands; "": none. */
    public String then() { return line.stream().map(c -> c.name).filter(Tools::hands).findFirst().orElse(""); }
    /** Once his hands are free: how it went, and the next in his line begins. */
    public void next() {
        if (hands != null && hands.job.ended < 0 && ClaudeLife.handsFree(g)) Job.close(g);
        if (hands != null && hands.job.ended >= 0) end();
        for (Call w : List.copyOf(owed.values())) if (w.on != null && w.on.job.ended >= 0 && leads(w)) answer(w, "What you waited for is over.", null); // (main, 12-26, 11:41 to 12:22: 13 times what stood behind it was thrown out as the job's end woke him, or he stood there first, 31 s beside a horse with the saddle in his hand. Stage 3509)
        while (hands == null && !line.isEmpty() && (line.peek().behind == null || !owed.containsKey(line.peek().behind.id))) { Call c = line.poll(); if (!begin(c)) fall(c); }
    }

    /** Something for his hands, or words, stands behind that `wait`. */
    private boolean leads(Call w) { return line.stream().anyMatch(c -> c.behind == w && !Tools.head(c.name)); }
    /** The last job that's over. */
    private Call past;
    /** An end he hasn't been told yet, that goes along with the next thing. */
    boolean unheard;
    /**
     * Nothing comes after his job, or only what's done in a moment ("collect, craft, look": stage 3121), and its end is about an answer of his away (9 of 10 took under 5.7 s on 12-22, under 11.1 on 12-24): he hears it now, thinks while his body is still at it, and what he calls waits behind it.
     * Before, his hands had nothing for 19 of 148 minutes of the dragon run (12-22) while he thought. Under a second it isn't worth it: he'd choose without knowing how it went. (stage 3117)
     */
    private void ending() {
        if (hands.near > 0 || !line.stream().allMatch(c -> Tools.brief(c.name)) || resting() || g.tickCount % 5 != 0 || !talk.hears()) return; double n = com.claudemod.body.Body.of(g).left(); if (n < 20 || n > 240) return;
        int till = g.tickCount + (int) n + 20; hands.near = till; line.forEach(c -> c.near = till); /* (it's right to within a second) */ var how = com.claudemod.body.Body.of(g).soon(); // (told only that it was ending, he waited to see how: 7 times out of 7, the dragon run of 12-22)
        event("[body] About " + Math.round(n / 20) + " s left on job " + hands.job.id + (line.isEmpty() ? ", nothing after it." : ", and after it only " + String.join(", ", line.stream().map(c -> "`" + c.says() + "`").toList()) + ".") + (how == null ? "" : (how.ok() ? " On track: " : " So far: ") + how.says() + ".") + " If you know what comes next, call it now instead of `wait`: it begins the moment this is over.", true);
    }
    /** His job is one he knows is about to end, and it isn't late. */
    boolean nearly() { return hands != null && g.tickCount < hands.near; }
    /** It is: what he has called since hears that it waits, as it would have without the word (death 33, the dragon run of 12-23: nine blocks round himself behind a walk his own backing off kept from its end, and 9 s without a word; stage 3122). */
    private void overdue() { if (hands.near > 0 && !nearly()) for (Call c : List.copyOf(line)) if (owed.containsKey(c.id) && (c.behind == null || !owed.containsKey(c.behind.id))) running(c); } // (only they: a `wait` beside them ended with nothing to tell, stage 3506)
    /** That end is no reason to ask him: it went well, and his hands are at the next thing he lined up, or he knew it was coming and has something in line or is thinking of it. (main, 12-29 15:20 to 12-30 04:47: 490 times a job of several ended as he had ordered it, and he was asked: 403 times he went on waiting. Stage 3999) */
    boolean rides(Call c) { boolean r = (c.near > 0 || !then().isEmpty() || owed.values().stream().anyMatch(w -> w.on == c && leads(w))) && c.job != null && !c.job.trouble() && (!line.isEmpty() || !talk.hears()); unheard |= r; return r; }

    /** What somebody does before his eyes. With nothing of his running he hears it now, else with the next thing sent. */
    private void doings() {
        boolean waits = hands == null && line.isEmpty();
        for (ServerPlayer p : g.getServer().getPlayerList().getPlayers()) { if (p == g || p.level() != g.level()) continue; boolean his = p == g.owner(); String who = "[world] " + p.getGameProfile().getName() + (his ? ", who you're with" : ""); var did = Whereabouts.did(g, p, waits, with == null ? his : p.getUUID().equals(with)); if (did != null) { if (!did.calls()) news.removeIf(s -> s.startsWith(who + ", ") && s.contains(" off: looked at ")); /* (the last one only) */ event(who + did.says(), waits && did.calls() && wakes(p) && !(p instanceof ClaudeEntity)); /* (another of his kind says it if it's for him: 204 of 2,439 times one of four was woken it was by where another looked, 12-28) */ } if (did != null && waits) { with = p.getUUID(); spot = null; } /* (and his eyes go there) */
            String at = Whereabouts.atWork(g, p); if (at != null) event(who + ", " + at + ".", false);
            if (p.fallDistance - p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE) <= 4 || p.getAbilities().mayfly || p.isFallFlying()) falling.remove(p.getUUID()); // (over 4 health: the game's own line between a small fall and a big one)
            else if (Whereabouts.seesNow(g, p) && falling.add(p.getUUID())) event(who + (his ? "," : "") + " is falling, " + (int) p.distanceTo(g) + " off: from y " + (int) Math.floor(p.getY() + p.fallDistance) + ", now " + p.getBlockY() + ".", waits && wakes(p)); }
    }

    private final Set<UUID> falling = new HashSet<>(); // (who falls and he has heard it)
    private UUID with; private Vec3 spot; private int turnedAt; private boolean gazing; // (who has his eyes; the spot he looked at last, and when he turned)
    /** A look is his head turning: to that person, who keeps his eyes, or to that spot for a while. Whoever speaks gets them too. */
    void turn(UUID who, Vec3 at) { if (who != null) with = who; spot = at; turnedAt = g.tickCount; }
    public static void lookedAt(ClaudeEntity g, Vec3 at) { if (on(g)) of(g).turn(null, at); }
    /** His eyes were on something of his own this tick (the one he goes along with hasn't got them). */
    public static boolean gazing(ClaudeEntity g) { return on(g) && of(g).gazing; }
    /**
     * Where his eyes are while he stands with his hands free: a moment on whoever or whatever has just turned up before them, then the spot he looked at last, then whoever spoke last, else the one he's with (the user 12-22 03:01, "ur not even
     * looking", "you're staring at a wall"; stage 2036), else whoever he sees (3387). A job, a walk and a facing he was told to take aim his head themselves, and a sound still turns it.
     */
    private boolean gaze(ServerPlayer them) {
        int t = g.tickCount; if (!ClaudeLife.handsFree(g) || !g.getNavigation().isDone() || !g.onGround() || g.isSleeping() || g.holdingCover() || com.claudemod.director.Primitives.facedSince(g, turnedAt)) return false;
        var came = com.claudemod.entity.life.Perception.came(g); if (came != null) { g.getLookControl().setLookAt(came); return true; }
        if (spot != null && t - turnedAt < 400) { g.getLookControl().setLookAt(spot); return true; }
        ServerPlayer p = with == null ? them : g.getServer().getPlayerList().getPlayer(with); if (p == g || p != null && p.level() != g.level()) p = null;
        if (Whereabouts.seesNow(g, p)) { g.getLookControl().setLookAt(p); return true; }
        Vec3 at = p != null && with != null && t - turnedAt < 100 ? Whereabouts.believed(g, p) : null; if (at != null) { g.getLookControl().setLookAt(at.x, at.y + 1.6, at.z); return true; } // (out of his sight: toward where he last knew them, a moment)
        for (ServerPlayer o : g.getServer().getPlayerList().getPlayers()) if (o != g && Whereabouts.seesNow(g, o)) { g.getLookControl().setLookAt(o); return true; } // (then whoever is in his sight)
        return false;
    }

    /** The other head takes over (the setting changed while he plays): his hands empty, this conversation over. One that never had him (somebody only asked it something) takes nothing out of his hands. */
    public void leave() { if (begun) { close(); stop(); ClaudeMod.LOGGER.info("[Claude mind] his old head has him again (Mind.leave)"); } g.mind = null; }
    /** Nobody else is on and he has had his five minutes: he isn't asked till someone is back, something hurts him or his builder has a word for him. His hands finish what they're on. */
    boolean resting() { return aloneAt >= 0 && g.tickCount - aloneAt > ALONE; }
    private static final int ALONE = 20 * 300;
    /** Awake for a minute, if he rests. */
    void stir() { if (resting()) aloneAt = g.tickCount - ALONE + 20 * 60; }

    /** Where he last saw each kind of block, by world. */
    final Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, Map<net.minecraft.world.level.block.Block, BlockPos>> kinds = new java.util.HashMap<>(); private BlockPos eyed, stood; private Tools.Eyes eyes;
    final Spots spots = new Spots();
    public static void clicked(ClaudeEntity g, BlockPos at) { if (g.mind != null) g.mind.spots.worked(g, at); }
    /** Where he last saw one of each kind of creature, and when. */
    private final Map<net.minecraft.world.entity.EntityType<?>, Met> met = new HashMap<>(); private record Met(net.minecraft.core.GlobalPos at, int tick) {}
    /** What his eyes pass while his hands are on something: a kind that's new to them he hears of once, with his next news. */
    private void eyes() {
        var level = (net.minecraft.server.level.ServerLevel) g.level(); if (eyes != null && eyes.level != level) eyes = null;
        spots.tick(this); if (g.tickCount % 20 == 10) for (var m : com.claudemod.entity.life.Perception.inSight(g)) met.put(m.getType(), new Met(net.minecraft.core.GlobalPos.of(level.dimension(), m.blockPosition()), g.tickCount));
        if (g.tickCount % 60 == 30) for (var m : com.claudemod.entity.life.Perception.inSight(g)) if (!lookout.wants(m.getType())) sensed(m.getType(), com.claudemod.director.Knowledge.id(m.getType()), m.blockPosition(), 64, "[body] New to your eyes: ", com.claudemod.director.Knowledge.id(m.getType()) + " at " + Job.xyz(m.blockPosition()) + " (" + (int) m.distanceTo(g) + " off)", false); // (what he watches for has its own word: watch)
        if (g.tickCount % 60 == 30 && !far.isEmpty()) { if (eyed != null && g.tickCount > 300) event("[body] New to your eyes: " + String.join(", ", far.entrySet().stream().map(e -> Tools.named(g, e.getKey(), e.getValue()) + " at " + Job.xyz(e.getValue()) + " (" + (int) Math.sqrt(e.getValue().distSqr(g.blockPosition())) + " off)" + worth(e.getKey())).toList()) + ".", far.keySet().stream().anyMatch(this::nobodys)); far.clear(); } // (his first looks round a place aren't news: all of it would be)
        if (eyes == null) { if (g.tickCount % 40 != 23) return; BlockPos me = g.blockPosition(); boolean still = me.equals(stood) && !me.equals(eyed); stood = me; if (!still && eyed != null && eyed.closerThan(me, 4)) return; /* (once more where he stops: a look begun two steps short of a doorway saw its wall, and in the doorway he never looked; stage 2962) */ eyes = new Tools.Eyes(level, g.blockPosition()); }
        if (!eyes.on(g, 1_000_000)) return;
        boolean first = eyed == null; eyed = eyes.from; var here = kinds.computeIfAbsent(level.dimension(), k -> new java.util.HashMap<>()); List<String> fresh = new ArrayList<>();
        boolean[] wakes = {false}; eyes.found.forEach((k, q) -> { if (news(k, q, here.put(k, q))) { fresh.add(Tools.named(g, k, q) + " at " + Job.xyz(q) + worth(k)); wakes[0] |= nobodys(k); } }); eyes = null;
        var l = (net.minecraft.server.level.ServerLevel) g.level(); here.entrySet().removeIf(e -> e.getKey().defaultBlockState().is(net.minecraft.tags.BlockTags.BEDS) && com.claudemod.entity.life.FarSight.there(l, e.getValue(), e.getValue()) && !l.getBlockState(e.getValue()).is(net.minecraft.tags.BlockTags.BEDS) && com.claudemod.entity.life.Perception.seesBlock(g, l, e.getValue())); // (a bed he sees is gone is no place to sleep)
        if (!first && !fresh.isEmpty()) event("[body] New to your eyes: " + String.join(", ", fresh) + ".", wakes[0]); // (sat down in a place he knows, all of it would be)
    }
    /** What he has asked `know` about. */
    private final Set<String> asked = new HashSet<>();
    void asked(String about) {
        String k = about.trim().toLowerCase(java.util.Locale.ROOT).replace(' ', '_'); asked.add(k); String mod = com.claudemod.director.Knowledge.modNamed(k); if (mod != null) asked.add(mod); var e = com.claudemod.director.Knowledge.entity(k); if (e != null) asked.add(com.claudemod.director.Knowledge.id(e));
        com.claudemod.director.Knowledge.itemsNamed(about).forEach(i -> asked.add(Job.id(i))); com.claudemod.director.Knowledge.blocksNamed(about).forEach(b -> asked.add(com.claudemod.director.Knowledge.id(b))); if (k.equals("this_place")) for (Place p : places()) if (p.at.closerThan(g.blockPosition(), 64)) asked.add(p.what);
    }
    /** What stands near that thing by name, the first time he asks about it. */
    public String near(String about, java.util.function.UnaryOperator<String> of) { return !com.claudemod.body.Body.on() || !hinted.add("near " + about.replaceFirst("(?i)^.*\\b(?:make|get|craft|of|for)\\s+", "").toLowerCase(Locale.ROOT).replace(' ', '_').replaceFirst("^[a-z0-9_.-]+:", "")) ? "" : of.apply(about); }
    /** From mods, met and never asked about: what's on him, and a few of the blocks, the creatures and people, and the places he saw. (12-28: 306 kinds seen on main and 56 looked up; on the bots' server one of the 32 to 49 each) */
    public String strange() {
        Set<String> on = new java.util.LinkedHashSet<>(), blocks = new java.util.LinkedHashSet<>(), who = new java.util.LinkedHashSet<>(), where = new java.util.LinkedHashSet<>(); for (var s : g.getInventory().items) if (!s.isEmpty()) on.add(Job.id(s.getItem()));
        kinds.values().forEach(m -> m.keySet().forEach(b -> blocks.add(com.claudemod.director.Knowledge.id(b)))); met.keySet().forEach(t -> who.add(com.claudemod.director.Knowledge.id(t))); places.values().forEach(l -> l.forEach(p -> { if (!p.his) where.add(p.what); })); blocks.removeAll(on);
        List<String> all = new ArrayList<>(); String[] as = {"on you", "blocks", "creatures and people", "places"}; int n = 0;
        for (var l : List.of(on, blocks, who, where)) { List<String> few = new ArrayList<>(l.stream().filter(k -> k.contains(":") && !asked.contains(k) && !asked.contains(k.substring(k.indexOf(':') + 1))).toList()); if (l != on) java.util.Collections.shuffle(few); if (!few.isEmpty()) all.add(as[n] + " " + String.join(", ", few.stream().limit(3).toList())); n++; }
        var pages = com.claudemod.director.Knowledge.mods(g.getServer()).entrySet().stream().filter(e -> !asked.contains(e.getKey())).sorted(java.util.Comparator.<java.util.Map.Entry<String, Integer>>comparingLong(e -> -java.util.stream.Stream.concat(on.stream(), blocks.stream()).filter(k -> k.startsWith(e.getKey() + ":")).count()).thenComparing(e -> -e.getValue())).map(java.util.Map.Entry::getKey).toList(); // (the one he meets most of comes first, so he gets through all of them, and none by luck: 12-31)
        return (all.isEmpty() ? "" : " From mods, met and never looked into: " + String.join("; ", all) + ".") + (pages.isEmpty() ? "" : " Mods whose page you've never read: " + pages.size() + ", next " + String.join(", ", pages.stream().limit(3).toList()) + ".");
    }
    private String worth(net.minecraft.world.level.block.Block k) { String s = com.claudemod.director.Knowledge.gearOf(g.serverLevel(), k); return s.isEmpty() ? "" : " (" + s + ")"; }
    /** Kinds he has had on him since he sat down: a mod's material that's new among them he hears the worth of once, as a player reads it off the recipes his game shows him. */
    private final Set<Item> packed = new HashSet<>();
    private void packs() { List<String> l = new ArrayList<>(); for (var s : g.getInventory().items) if (!s.isEmpty() && packed.add(s.getItem())) { String w = com.claudemod.director.Knowledge.gearOf(g.serverLevel(), s.getItem()); if (!w.isEmpty()) l.add(w); } if (!l.isEmpty()) event("[body] In your pack: " + String.join(". ", l) + ".", false); }
    /** No player put it there (a spawner, a vault): worth a word at once. */
    private boolean nobodys(net.minecraft.world.level.block.Block b) { return com.claudemod.director.Knowledge.nobodys((net.minecraft.server.level.ServerLevel) g.level(), b); }
    /** A kind his eyes haven't met before (was: where they had), nothing he watches for, and nothing he set down there himself. */
    private boolean news(net.minecraft.world.level.block.Block k, BlockPos q, BlockPos was) { return was == null && !lookout.wants(k) && !com.claudemod.entity.life.Owners.hisOwn((net.minecraft.server.level.ServerLevel) g.level(), q); }
    /** A block his far sight met: one he watches for he hears of at once, a kind new to him with his next news. */
    public void glimpsed(net.minecraft.world.level.block.state.BlockState s, BlockPos q) { lookout.glimpsed(s, q); if (news(s.getBlock(), q, kinds.computeIfAbsent(g.level().dimension(), w -> new java.util.HashMap<>()).putIfAbsent(s.getBlock(), q))) far.put(s.getBlock(), q); }
    private final Map<net.minecraft.world.level.block.Block, BlockPos> far = new LinkedHashMap<>();
    /** What he said he's watching for: told as it comes into his sight, and it wakes him. */
    final com.claudemod.director.Lookout lookout = new com.claudemod.director.Lookout();
    private void watch() { String s = g.tickCount % 20 == 15 ? lookout.tick(g) : null; if (s != null) event("[world] In sight now, what you're watching for: " + s + ".", lookout.fresh); }
    /** What has a name to him, by world: a structure he made out (the last he saw of it), and a block to use he set down himself (his). */
    record Place(String what, BlockPos at, boolean his) {}
    private final Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, List<Place>> places = new java.util.HashMap<>();
    List<Place> places() { return places.computeIfAbsent(g.level().dimension(), w -> new ArrayList<>()); }
    /** That stands there. True: new to him (more than 128 from the last of its kind is another one). */
    public boolean place(String what, BlockPos at) { boolean known = places().removeIf(p -> !p.his && p.what.equals(what) && p.at.closerThan(at, 128)); places().add(new Place(what, at.immutable(), false)); return !known; }
    /** He set that down there; null: he took it away. */
    public void set(BlockPos at, net.minecraft.world.level.block.Block b) { places().removeIf(p -> p.his && p.at.equals(at)); if (b != null) places().add(new Place(com.claudemod.director.Knowledge.id(b), at.immutable(), true)); else cooking.remove(here(at)); }
    /** What he set down there; null: nothing. And all of those spots. */
    public String his(BlockPos at) { return places().stream().filter(p -> p.his && p.at.equals(at)).map(Place::what).findFirst().orElse(null); }
    public List<BlockPos> his() { return places().stream().filter(Place::his).map(Place::at).toList(); }
    /** A line of his own list (`note`), the spot it's about, null for none, and whether it comes with him into every world. He writes it, nobody else, and it never goes through a summary: his plan of 19 raw iron fell out of that, and he died for things long gone (the dragon run of 12-23, death 59). */
    record Note(String text, net.minecraft.core.GlobalPos at, boolean everywhere, Since since) { Note(String text, net.minecraft.core.GlobalPos at, boolean everywhere) { this(text, at, everywhere, new Since()); }
        @Override public String toString() { return "\"" + text + "\"" + (everywhere ? " (everywhere)" : at == null ? "" : " (" + Job.xyz(at.pos()) + ", " + at.dimension().location().getPath() + ")") + since; } }
    /** What became another by that spot since he wrote the line, by his hand ("") or somebody's before his eyes. (He took a statue of his down, and for 23 hours the way there told him of it as if it stood, till he showed it to somebody: main, 12-27. Stage 3579) */
    private static final class Since {
        /** The block that stood there first and who took it, null for none, and who set the one that stands there now. */ private record Cell(Block was, String took, String set) {}
        final java.util.Map<BlockPos, Cell> cells = new java.util.HashMap<>(); long day; /** How many of his were gone when a job's end last said so. */ int told;
        void put(BlockPos p, Block was, Block now, String who, long day) { Cell c = cells.get(p); if (c == null) c = new Cell(was, was == null ? null : who, null); if (now == c.was) cells.remove(p); else { cells.put(p, new Cell(c.was, c.took, now == null ? null : who)); this.day = day; } }
        int took(String who) { return (int) cells.values().stream().filter(c -> who.equals(c.took)).count(); } int set(String who) { return (int) cells.values().stream().filter(c -> who.equals(c.set)).count(); }
        @Override public String toString() { return cells.isEmpty() ? "" : " (since you wrote it, within " + NEAR + " blocks: " + String.join(", ", cells.values().stream().flatMap(c -> java.util.stream.Stream.of(c.took, c.set)).filter(java.util.Objects::nonNull).distinct().sorted().map(w -> { int took = took(w), set = set(w); return (w.isEmpty() ? "you" : w) + (took == 0 ? "" : " took away " + took + (set == 0 ? "" : " and")) + (set == 0 ? "" : " set " + set); }).toList()) + ", the last on day " + day + ")"; }
    }
    private static final int NEAR = 6;
    /** That block became another, by his hand (who: "") or before his eyes. One that's back as it was is no change. */
    public void changed(BlockPos p, BlockState was, BlockState now, String who) {
        if (Broken.second(was) || Broken.second(now)) return; Block a = Broken.stands(was) ? was.getBlock() : null, b = Broken.stands(now) ? now.getBlock() : null; if (a == b) return; BlockPos by = com.claudemod.entity.life.FarSight.shown(g, p);
        for (Note n : notes) if (n.at != null && n.at.dimension() == g.level().dimension() && new net.minecraft.world.level.levelgen.structure.BoundingBox(n.at.pos()).inflatedBy(NEAR).isInside(by)) n.since.put(p.immutable(), a, b, who, g.level().getDayTime() / 24000 + 1);
    }
    /** At a job's end, his lines about a spot he has taken things away from: once three more of his are gone there than he set, and again at twice as many. (Over a day of his on main: two such ends an hour.) */
    String outdated() { List<String> l = new ArrayList<>(); for (int i = 0; i < notes.size(); i++) { Since s = notes.get(i).since; int n = s.took("") - s.set(""); if (n >= Math.max(3, 2 * s.told)) { s.told = n; l.add((i + 1) + ". " + notes.get(i)); } } return l.isEmpty() ? "" : " On your list about where you took blocks away: " + String.join("; ", l) + "."; }
    /** The pieces he wore and had in his other hand when he last read of them. */
    String worn;
    /** The one he crossed out last: its words are no more for the log than when it stood there. */
    Note off;
    final List<Note> notes = new ArrayList<>(); private final java.util.Map<Note, Long> passed = new java.util.HashMap<>();
    /** His lines that share one of the game's names with those words, three at most and each at most once in half an hour; a name more than three lines have tells nothing. What he hears may settle such a line or be at odds with it, and that he sees only beside it. (Main, 12-27: he wrote down what somebody makes a thing for, heard seconds later that they have no use for it, built a farm for it and offered it for four more days. Stage 3986) */
    private String about(String words) {
        var said = things(words); if (said.isEmpty() || notes.isEmpty()) return ""; var has = notes.stream().map(n -> things(n.text)).toList(); var in = new java.util.HashMap<String, Integer>(); for (var h : has) for (String w : h) if (said.contains(w)) in.merge(w, 1, Integer::sum);
        java.util.function.IntUnaryOperator fit = i -> (int) has.get(i).stream().filter(w -> in.getOrDefault(w, 9) <= 3).count(); long now = g.level().getGameTime();
        var l = java.util.stream.IntStream.range(0, notes.size()).filter(i -> fit.applyAsInt(i) > 0 && now - named.getOrDefault(notes.get(i), -HALF_HOUR) >= HALF_HOUR).boxed().sorted(java.util.Comparator.comparing(i -> -fit.applyAsInt(i))).limit(3).sorted().toList(); for (int i : l) named.put(notes.get(i), now);
        return String.join("; ", l.stream().map(i -> (i + 1) + ". " + notes.get(i)).toList());
    }
    private final java.util.Map<Note, Long> named = new java.util.HashMap<>(); private static final long HALF_HOUR = 36_000; private static java.util.Set<String> names;
    /** The words in it, of five letters and more, that something in the game is called by: a thing, a creature, a fluid, an effect, any mod's. One people write in one word may be two there. */
    private static java.util.Set<String> things(String words) {
        if (names == null) { var all = new java.util.HashSet<String>(); for (var r : List.of(net.minecraft.core.registries.BuiltInRegistries.ITEM, net.minecraft.core.registries.BuiltInRegistries.BLOCK, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE, net.minecraft.core.registries.BuiltInRegistries.FLUID, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT)) for (var id : r.keySet()) { String was = ""; for (String w : id.getPath().split("[^a-z]+")) { all.add(one(w)); all.add(one(was + w)); was = w; } } names = all; }
        var l = new java.util.HashSet<String>(); for (String w : words.toLowerCase(Locale.ROOT).split("[^a-z]+")) if (w.length() > 4 && names.contains(one(w))) l.add(one(w)); return l;
    }
    private static String one(String w) { return w.endsWith("s") ? w.substring(0, w.length() - 1) : w; }
    /** What mods have by a name in it, all of that name's words (two at least), that he never asked `know` about: once each. (Main, 12-31: they asked for a thing he'd never met; he took its name for a nickname of another, and it took them four times. Stage 3984) shortcut: a name of one word stays out, half of those are everyday words. */
    private String called(String words) {
        if (full == null) { long from = System.nanoTime(); var all = new java.util.HashMap<String, Set<String>>(); var old = new java.util.HashSet<String>(); var lang = net.minecraft.locale.Language.getInstance();
            for (var r : java.util.Map.of("item", net.minecraft.core.registries.BuiltInRegistries.ITEM, "block", net.minecraft.core.registries.BuiltInRegistries.BLOCK, "entity", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE).entrySet()) for (var id : r.getValue().keySet())
                for (String n : List.of(bare(id.getPath()), bare(lang.getOrDefault(id.toLanguageKey(r.getKey()), "")))) if (id.getNamespace().equals("minecraft")) old.add(n); else if (n.contains(" ")) all.computeIfAbsent(n, k -> new java.util.TreeSet<>()).add(id.toString());
            all.keySet().removeAll(old); full = all; com.claudemod.ClaudeMod.LOGGER.info("[Claude mind] {} names of mods' things, read in {} ms (Mind.called)", all.size(), (System.nanoTime() - from) / 1_000_000); }
        String[] w = bare(words).split(" "); var l = new java.util.LinkedHashSet<String>();
        for (int i = 0; i < w.length; i++) for (int n = Math.min(6, w.length - i); n > 1; n--) { String k = String.join(" ", java.util.Arrays.copyOfRange(w, i, i + n)); var ids = full.get(k); if (ids == null) continue;
            i += n - 1; if (ids.stream().noneMatch(id -> asked.contains(id) || asked.contains(id.substring(id.indexOf(':') + 1))) && hinted.add(k)) ids.stream().limit(3).forEach(l::add); break; }
        return String.join(", ", l);
    }
    private final Set<String> hinted = new HashSet<>(); private static java.util.Map<String, Set<String>> full;
    private static String bare(String s) { return java.util.Arrays.stream(s.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")).filter(x -> !x.isEmpty()).map(Mind::one).collect(java.util.stream.Collectors.joining(" ")); }
    /** The whole of it, "" for none. */
    public String list() { StringBuilder b = new StringBuilder(); int i = 0; for (Note n : notes) b.append(i == 0 ? "\nYour list: " : "; ").append(++i).append(". ").append(n); return (b.isEmpty() ? "" : b.append(".").toString()) + com.claudemod.body.Routine.names(g) + com.claudemod.body.Mine.names(g); }
    /** Those for every world lie outside all of them, by his name. */
    void everywhere() { if (com.claudemod.entity.life.CombatLog.botLog(g) == null) return; var l = new com.google.gson.JsonArray(); for (Note n : notes) if (n.everywhere) l.add(n.text); var o = new JsonObject(); o.add("lines", l); com.claudemod.entity.life.LearnedStore.save(g.getGameProfile().getName(), com.claudemod.entity.life.LearnedStore.Kind.RECORD, "notes", o); }
    /** What was said since he last lay down or was left alone, theirs and his: the game keeps it, so no shortening of his own talk takes any of it. */
    private final List<String> since = new ArrayList<>(); private boolean lain; private static final String LATELY = " What was said lately, theirs and yours:", YOU = "You: ";
    private void talked(String who, String words) { talkedAt = g.tickCount; if (who.equals(YOU) && since.stream().allMatch(s -> s.startsWith(YOU))) since.clear(); since.add(who + "\"" + esc(words) + "\""); if (since.size() > 200) since.remove(0); } // (of his own words before theirs only the last: what they answered)
    /** That talk and his list, his to take from what he wants, or nothing; "" when nobody has said a word to him. */
    private String lately() { if (since.stream().allMatch(s -> s.startsWith(YOU))) return ""; String s = LATELY + "\n" + String.join("\n", since) + (talk() instanceof Session ? "" : list()) + "\nWhat of it do you want to hold on to, in this world or `everywhere`? `note` it in your own words, or leave it. And which line of your list is done with, or no longer so? `note` crosses it `out`."; since.clear(); return s; } // (a session has had his list since it began or was shortened: 30,000 letters again each night. And "somebody has to start it, then show them" stood on it for three days after they had: main, 12-30 01:37)
    /** Of the lines in his chat, how many were there when his conversation began or was last cut: those he no longer has. And which of them came back to him this session. */
    private int had; private final Set<String> recalled = new HashSet<>();
    /** His conversation starts from nothing. */
    void blank() { cards.clear(); had = chat().size(); old = said.size(); }
    private List<String> chat() { try { return com.claudemod.body.Hud.chat(g); } catch (java.io.UncheckedIOException e) { ClaudeMod.LOGGER.warn("[Claude mind] his chat can't be read: {} (Mind.chat)", e.toString()); return List.of(); } }
    private static final java.util.regex.Pattern PLACE = java.util.regex.Pattern.compile("(-?\\d+(?:\\.\\d+)?) (-?\\d+(?:\\.\\d+)?) (-?\\d+(?:\\.\\d+)?)");
    private static final java.util.regex.Pattern LINE = java.util.regex.Pattern.compile("(\\d\\d-\\d\\d \\d\\d:\\d\\d):\\d\\d (\\w+)(?: whispers to you)?: (.*)");
    /** What others said while they looked at a block, with the day, and where that is; and how many of those were there already, as `had`. shortcut: all of them stay, some 8 an hour; the oldest go once that's thousands. */
    private final List<Note> said = new ArrayList<>(); private int old;
    private static final java.util.regex.Pattern BOX = java.util.regex.Pattern.compile("(?<![-\\d.])(-?\\d+) (-?\\d+) (-?\\d+)(?: (-?\\d+) (-?\\d+) (-?\\d+))?(?![\\d.])");
    private static BlockPos corner(java.util.regex.Matcher m, int i) { return new BlockPos(Integer.parseInt(m.group(i)), Integer.parseInt(m.group(i + 1)), Integer.parseInt(m.group(i + 2))); }
    /**
     * What was said of a spot where that call sets or breaks something, or two blocks beside it, and he no longer has in his conversation: word for word, each line once a session, the newest twelve (as many as one job brought at most in 50 hours of the coop world; 4 an hour).
     * (Main, 12-26 20:11: a bridge over a pool he'd been told 250 days before to leave to them. His list had it that the pool stays, and it does under a bridge; the lines said there had him stop, 8 of 8, without them 0 of 8. Stage 3576.) shortcut: not for a `routine`'s own calls; and it goes by where they looked, so an answer to a question of his may lie at another spot, without the question.
     */
    private String there(Call c) {
        if (old == 0 || !Set.of("build", "place", "dig", "tunnel").contains(c.name)) return ""; List<net.minecraft.world.level.levelgen.structure.BoundingBox> at = new ArrayList<>(); List<String> out = new ArrayList<>();
        for (var m = BOX.matcher(c.in.toString()); m.find(); ) at.add(net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(corner(m, 1), corner(m, m.group(4) == null ? 1 : 4)).inflatedBy(2));
        for (int i = Math.min(old, said.size()) - 1; i >= 0 && out.size() < 12; i--) { Note n = said.get(i); if (n.at.dimension() == g.level().dimension() && at.stream().anyMatch(b -> b.isInside(n.at.pos())) && recalled.add(plain(n.text.substring(n.text.indexOf(": \""))))) out.add(0, n.text); }
        return out.isEmpty() ? "" : " Said there before: " + String.join("; ", out) + ".";
    }
    /**
     * What others wrote of a thing he names in that call, itself or the place where he saw it, and he no longer has in his conversation: the newest line about it, two things at most, each line once a session. A thing goes by what's written on it, by its id, and by the last word of both ("drill"), one or many ("shelves").
     * (Told on 12-23 to save the cooked rice for recipes, he took it for a meal on 12-26: one of 35 shortenings had dropped it. Told twice what a drill does, he had it in a line of his list that he crossed out for something else in it. Stage 3498.) shortcut: reads the whole file each time, fine to some 10,000 lines; then keep them in memory.
     */
    private String recall(Call c) {
        if (had == 0 || !Tools.hands(c.name)) return ""; var things = new LinkedHashMap<Item, Map<String, java.util.regex.Pattern>>(); List<String> out = new ArrayList<>();
        for (var e : c.in.entrySet()) if (!e.getKey().equals("why")) for (String w : e.getValue().toString().split("[\",;=\\[\\]{}]+")) {
            for (Item i : com.claudemod.director.Knowledge.itemsNamed(w.replaceFirst("^[-\\d.\\s]+", ""))) things.computeIfAbsent(i, Mind::names);
            var at = PLACE.matcher(w.strip()); if (!at.matches()) continue; BlockPos p = BlockPos.containing(Double.parseDouble(at.group(1)), Double.parseDouble(at.group(2)), Double.parseDouble(at.group(3))); var s = com.claudemod.body.Body.of(g).seen.kept(g.serverLevel(), p, p)[0];
            if (s != null && s.getBlock().asItem() != net.minecraft.world.item.Items.AIR) things.computeIfAbsent(s.getBlock().asItem(), Mind::names); // (what he last saw there: his bed he only ever calls by its place, main, 12-26 08:06)
        }
        if (things.isEmpty()) return ""; List<String> all = chat();
        for (int i = Math.min(had, all.size()) - 1; i >= 0 && out.size() < 2; i--) {
            var m = LINE.matcher(all.get(i)); if (!m.matches() || m.group(2).equals(g(g))) continue; String s = plain(m.group(3)); if (recalled.contains(s) || !things.entrySet().removeIf(e -> about(s, e.getKey(), e.getValue()))) continue;
            recalled.add(s); out.add(0, m.group(1) + " " + m.group(2) + ": \"" + m.group(3) + "\"");
        }
        return out.isEmpty() ? "" : " In your chat before: " + String.join("; ", out) + ".";
    }
    /** What people call it, and how that stands in a line. The last word only if both its names end in it ("Block of Iron" is no iron), and never "block": every third line has that. */
    private static Map<String, java.util.regex.Pattern> names(Item i) {
        String on = plain(i.getDescription().getString()), id = plain(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath()), last = last(id); var l = new LinkedHashMap<String, java.util.regex.Pattern>();
        for (String n : last.equals(last(on)) && !last.equals("block") ? List.of(on, id, last) : List.of(on, id)) {
            String one = n.replaceFirst("(?<=[^s])s$", ""), but = one.substring(0, Math.max(0, one.length() - 1)); l.put(n, java.util.regex.Pattern.compile("(?:(\\S+) )?(?<!\\S)(?:" + one + "(?:e?s)?" + (one.endsWith("f") ? "|" + but + "ves" : one.endsWith("y") ? "|" + but + "ies" : "") + ")(?!\\S)(?: (\\S+))?"));
        }
        return l;
    }
    /** The last real word of a name: a "Limited Barrel I" is a barrel. */
    private static String last(String name) { String s = name.replaceFirst("(?: \\S{1,2})+$", ""); return s.substring(s.lastIndexOf(' ') + 1); }
    /** That line is about that thing: one of its names stands in it, and the word before or behind doesn't make it another one ("cooked rice" isn't rice). */
    private static boolean about(String line, Item thing, Map<String, java.util.regex.Pattern> names) {
        for (var n : names.entrySet()) if (n.getKey().length() > 2 && line.contains(n.getKey().substring(0, n.getKey().length() - 1))) for (var m = n.getValue().matcher(line); m.find(); ) if (!other(m.group(1), n.getKey(), thing) && !other(n.getKey(), m.group(2), thing)) return true;
        return false;
    }
    private static boolean other(String a, String b, Item thing) { return a != null && b != null && java.util.stream.Stream.of(b, b.replaceFirst("s$", "")).map(x -> com.claudemod.director.Knowledge.itemsNamed(a + " " + x)).anyMatch(l -> !l.isEmpty() && !l.contains(thing)); }
    /** For the log: without that talk (it has it), and without what he keeps for every world. */
    private String hush(String s) { int i = s.indexOf(LATELY); if (i >= 0) s = s.substring(0, i) + " (what was said lately, and his list)"; for (Note n : notes) if (n.everywhere) s = s.replace(n.text, "..."); return off != null && off.everywhere ? s.replace(off.text, "...") : s; }
    /** What it says of that way: the lines about a spot by it, and at a portal those about the world it leads to. (At the End portal he heard of the Nether each time, run 6; a mod's may lead to any.) */
    public String noted(List<BlockPos> way) { // (each once a visit: again only when no way of his has gone by it for five minutes. Eight times in 100 s round one house, 12-24 19:05)
        var l = (net.minecraft.server.level.ServerLevel) g.level(); BlockPos end = way.get(way.size() - 1); var gate = !com.claudemod.entity.life.FarSight.there(l, end.offset(-2, 0, -2), end.offset(2, 0, 2)) ? null : BlockPos.betweenClosedStream(end.offset(-2, -1, -2), end.offset(2, 2, 2)).map(p -> l.getBlockState(p).getBlock()).filter(b -> b instanceof net.minecraft.world.level.block.Portal).findFirst().orElse(null);
        var to = gate == net.minecraft.world.level.block.Blocks.NETHER_PORTAL ? net.minecraft.world.level.Level.NETHER : gate == net.minecraft.world.level.block.Blocks.END_PORTAL ? net.minecraft.world.level.Level.END : null; if (to == l.dimension()) to = net.minecraft.world.level.Level.OVERWORLD; var leads = to;
        var by = notes.stream().filter(n -> n.at != null && (n.at.dimension() == l.dimension() ? way.stream().anyMatch(p -> p.closerThan(n.at.pos(), 24)) : gate != null && (leads == null || leads == n.at.dimension()))).filter(n -> { Long was = passed.put(n, l.getGameTime()); return was == null || l.getGameTime() - was > 6000; }).map(Note::toString).toList(); return by.isEmpty() ? "" : " On your list about it: " + String.join("; ", by) + ".";
    }
    /** A trade window he has had open here: the day, whose, where, and each row with a thing in it as he read it. What a pack's own shops ask stands in none of the game's lists. (coop world, 12-26: `know` had a saddle at 6 emeralds, he passed it on, and the traders there take coins. Stage 3499) */
    private record Stall(String who, List<String> rows) {}
    /** The newest last. shortcut: the last 50 windows, several of one trader among them; one entry a trader when that's ever too few. */
    private final List<Stall> stalls = new ArrayList<>(); private Object stall, drawn;
    private static final java.util.regex.Pattern THING = java.util.regex.Pattern.compile("(?<![\\w:])\\d+ ([a-z0-9_.-]+(?::[a-z0-9_./-]+)?)");
    /** That thing stands in that row; null: any thing. */
    private static boolean holds(String row, Item it) { return THING.matcher(row).results().map(m -> net.minecraft.resources.ResourceLocation.tryParse(m.group(1))).anyMatch(id -> id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id).filter(i -> it == null || i == it).isPresent()); }
    /** He reads a trade window: the game's own (drawn: null; all its rows each time), or a mod's, which comes a moment later in that one's place, and maybe shows a part of its rows at a time. */
    public void stall(Object window, Object drawn, String who, List<String> words) {
        List<String> rows = words.stream().filter(w -> holds(w, null)).toList(); if (rows.isEmpty()) return;
        if (stall != window) { stalls.add(new Stall("day " + (g.level().getDayTime() / 24000 + 1) + ", " + who + " at " + Job.xyz(g.blockPosition()), new ArrayList<>())); if (stalls.size() > 50) stalls.remove(0); }
        List<String> kept = stalls.get(stalls.size() - 1).rows; if (drawn == null || this.drawn != drawn) kept.clear(); stall = window; this.drawn = drawn; for (String r : rows) if (!kept.contains(r)) kept.add(r);
    }
    /** Not one trade window he has had open here had emeralds, the lists' money, in even half its rows. */
    public boolean ownPrices() { return !stalls.isEmpty() && stalls.stream().noneMatch(s -> s.rows.stream().filter(r -> holds(r, net.minecraft.world.item.Items.EMERALD)).count() * 2 >= s.rows.size()); }
    /** For `know`: what he read of that thing in trade windows here, the two newest; and if the lists have spoken, whether anything here bears them out. */
    public String traded(Item it, boolean lists) {
        List<String> saw = new ArrayList<>(); for (int i = stalls.size() - 1; it != null && i >= 0 && saw.size() < 2; i--) { Stall s = stalls.get(i); String r = String.join(" | ", s.rows.stream().filter(x -> holds(x, it)).limit(3).toList()); if (!r.isEmpty()) saw.add(s.who + ": \"" + r + "\""); }
        String own = saw.isEmpty() ? "" : " In a trade window here you saw it: " + String.join("; ", saw) + "."; if (!lists) return own; if (stalls.isEmpty()) return " You've had no trade window open here yet."; if (!ownPrices()) return own.isEmpty() ? " You've seen it in no trade window here yet." : own;
        Stall s = stalls.get(stalls.size() - 1); return own + " Those lists have their prices in emeralds, and no trade window you had open here did. The last, " + s.who + ": \"" + String.join(" | ", s.rows.stream().limit(4).toList()) + "\".";
    }
    /** What of the land stays with him over a restart: the last spot of each kind of block he saw, the places, what he left cooking, the trade windows he read. */
    public net.minecraft.nbt.CompoundTag keep() {
        var t = new net.minecraft.nbt.CompoundTag(); var fire = new net.minecraft.nbt.CompoundTag(); cooking.forEach((p, s) -> { var in = fire.getCompound(p.dimension().location().toString()); in.putString(p.pos().asLong() + "", s); fire.put(p.dimension().location().toString(), in); });
        kinds.forEach((w, m) -> { var saw = new net.minecraft.nbt.CompoundTag(); m.forEach((b, p) -> saw.putLong(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).toString(), p.asLong())); var c = t.getCompound(w.location().toString()); c.put("saw", saw); t.put(w.location().toString(), c); });
        places.forEach((w, l) -> { var all = new net.minecraft.nbt.ListTag(); for (Place p : l) { var o = new net.minecraft.nbt.CompoundTag(); o.putString("what", p.what); o.putLong("at", p.at.asLong()); o.putBoolean("his", p.his); all.add(o); } var c = t.getCompound(w.location().toString()); c.put("places", all); t.put(w.location().toString(), c); });
        var mods = new net.minecraft.nbt.CompoundTag(); com.claudemod.director.Knowledge.versions().forEach(mods::putString); t.put("mods", mods);
        var shops = new net.minecraft.nbt.ListTag(); for (Stall s : stalls) { var o = new net.minecraft.nbt.CompoundTag(); o.putString("who", s.who); var rows = new net.minecraft.nbt.ListTag(); for (String r : s.rows) rows.add(net.minecraft.nbt.StringTag.valueOf(r)); o.put("rows", rows); shops.add(o); }
        t.put("stalls", shops); t.put("notes", keep(notes)); t.put("said", keep(said)); t.put("cooking", fire); var talk = new net.minecraft.nbt.ListTag(); for (String s : since) talk.add(net.minecraft.nbt.StringTag.valueOf(s)); t.put("since", talk); var know = new net.minecraft.nbt.ListTag(); for (String s : asked) know.add(net.minecraft.nbt.StringTag.valueOf(s)); t.put("asked", know);
        if (WANTS.containsKey(g.getServer())) { var all = new net.minecraft.nbt.ListTag(); for (Want w : wants()) { var o = new net.minecraft.nbt.CompoundTag(); o.putString("by", w.by); o.putString("text", w.text); o.putString("at", String.join(",", w.at)); all.add(o); } t.put("wants", all); } return t;
    }
    private static net.minecraft.nbt.ListTag keep(List<Note> l) { var own = new net.minecraft.nbt.ListTag(); for (Note n : l) if (!n.everywhere) { var o = new net.minecraft.nbt.CompoundTag(); o.putString("text", n.text); if (n.at != null) { o.putString("in", n.at.dimension().location().toString()); o.putLong("at", n.at.pos().asLong()); } if (!n.since.cells.isEmpty()) { o.putLong("day", n.since.day); o.putInt("told", n.since.told); var since = new net.minecraft.nbt.ListTag(); n.since.cells.forEach((p, c) -> { var x = new net.minecraft.nbt.CompoundTag(); x.putLong("p", p.asLong()); if (c.was != null) { x.putString("was", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(c.was).toString()); x.putString("took", c.took); } if (c.set != null) x.putString("set", c.set); since.add(x); }); o.put("since", since); } own.add(o); } return own; }
    public void back(net.minecraft.nbt.CompoundTag t) {
        if (t.contains("mods")) { var had = t.getCompound("mods"); var was = new java.util.HashMap<String, String>(); for (String k : had.getAllKeys()) was.put(k, had.getString(k)); String now = com.claudemod.director.Knowledge.changed(was); if (!now.isEmpty()) event("[game] " + now, false); }
        if (t.contains("wants") && !WANTS.containsKey(g.getServer())) for (var x : t.getList("wants", 10)) { var o = (net.minecraft.nbt.CompoundTag) x; wants().add(new Want(o.getString("by"), o.getString("text"), new java.util.LinkedHashSet<>(java.util.Arrays.stream(o.getString("at").split(",")).filter(s -> !s.isEmpty()).toList()))); } // (each of them keeps the whole of it; whoever is in first brings it)
        for (String k : List.of("notes", "said")) for (var x : t.getList(k, 10)) { var o = (net.minecraft.nbt.CompoundTag) x; var n = new Note(o.getString("text"), o.contains("at") ? net.minecraft.core.GlobalPos.of(world(o.getString("in")), BlockPos.of(o.getLong("at"))) : null, false); (k.equals("said") ? said : notes).add(n); n.since.day = o.getLong("day"); n.since.told = o.getInt("told");
            for (var y : o.getList("since", 10)) { var s = (net.minecraft.nbt.CompoundTag) y; n.since.cells.put(BlockPos.of(s.getLong("p")), new Since.Cell(s.contains("was") ? net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(s.getString("was"))) : null, s.contains("was") ? s.getString("took") : null, s.contains("set") ? s.getString("set") : null)); } } for (var x : t.getList("since", 8)) since.add(x.getAsString()); for (var x : t.getList("asked", 8)) asked.add(x.getAsString());
        for (var x : t.getList("stalls", 10)) { var o = (net.minecraft.nbt.CompoundTag) x; stalls.add(new Stall(o.getString("who"), new ArrayList<>(o.getList("rows", 8).stream().map(net.minecraft.nbt.Tag::getAsString).toList()))); }
        for (String k : t.getAllKeys()) { if (List.of("notes", "said", "since", "stalls", "asked", "wants", "mods").contains(k)) continue; var c = t.getCompound(k); if (k.equals("cooking")) { for (String w : c.getAllKeys()) for (String p : c.getCompound(w).getAllKeys()) cooking.put(net.minecraft.core.GlobalPos.of(world(w), BlockPos.of(Long.parseLong(p))), c.getCompound(w).getString(p)); continue; }
            var saw = c.getCompound("saw"); var m = kinds.computeIfAbsent(world(k), w -> new java.util.HashMap<>()); for (String b : saw.getAllKeys()) net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.ResourceLocation.parse(b)).ifPresent(x -> m.put(x, BlockPos.of(saw.getLong(b)))); // (a mod that's gone took its blocks along)
            for (var x : c.getList("places", 10)) { var o = (net.minecraft.nbt.CompoundTag) x; places.computeIfAbsent(world(k), w -> new ArrayList<>()).add(new Place(o.getString("what"), BlockPos.of(o.getLong("at")), o.getBoolean("his"))); } }
    }
    private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> world(String id) { return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(id)); }
    /** What his senses caught and he knows of: its name, where, how far round that counts as the same one, and when. What moves is another one after ten minutes; foe: how far off a hostile one was; come at him to half of that, it's news again. */
    private record Caught(String name, net.minecraft.core.GlobalPos at, double r, int tick, boolean moves, double foe) {}
    private final List<Caught> caught = new ArrayList<>();
    /** He has that there: told, or by his own eyes. */
    public boolean knows(String name, BlockPos at) { BlockPos me = g.blockPosition(); double d = Math.sqrt(at.distSqr(me)) * 2; return caught.stream().anyMatch(c -> same(c, name, at) && (d >= c.foe || d >= Math.sqrt(c.at.pos().distSqr(me)) /* (he went to it, not it to him) */)); }
    /** Whoever wrote that line: a creature it names, and how far off it is, is no news to his eyes any more, before them already or not yet (a zombie on its way to him, told by his reflex, was "new to your eyes" 2 s later; stage 2005). Not by the name alone: the cow he hunts would come into his sight without a word. */
    private void placed(String line) {
        if (!line.matches("(?s).*\\d (off|blocks from you).*")) return;
        for (var m : g.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(64), m -> m.isAlive())) { String id = com.claudemod.director.Knowledge.id(m.getType()), called = m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); if (knows(id, m.blockPosition())) continue;
            var said = java.util.regex.Pattern.compile("(?<![\\w])(?:" + java.util.regex.Pattern.quote(id) + "|" + java.util.regex.Pattern.quote(called) + ")(?![\\w])[^.:;()]{0,60}?(\\d{1,3}) (?:off|blocks from you)").matcher(line);
            while (said.find()) if (Math.abs(Integer.parseInt(said.group(1)) - m.distanceTo(g)) <= 2) { catches(m.getType(), id, m.blockPosition(), 64); break; } /* (that one, and no other behind a wall nearer by) */ }
    }
    /** That's his from now on. True: he had it, twice as far off. */
    public boolean catches(Object what, String name, BlockPos at, double r) {
        double foe = what instanceof net.minecraft.world.entity.EntityType<?> k && !k.getCategory().isFriendly() ? Math.sqrt(at.distSqr(g.blockPosition())) : 0; boolean nearer = foe > 0 && caught.removeIf(c -> c.foe > 0 && same(c, name, at));
        caught.add(new Caught(name, here(at), r, g.tickCount, !(what instanceof net.minecraft.world.level.block.Block), foe)); return nearer;
    }
    private boolean same(Caught c, String name, BlockPos at) { return c.name.equals(name) && c.at.dimension() == g.level().dimension() && c.at.pos().closerThan(at, c.r); }
    /** It's before his eyes: no news. */
    public void has(String name, BlockPos at) { caught.add(new Caught(name, here(at), 16, g.tickCount, false, 0)); }
    /**
     * The one way from a sense to his head: each thing once a place. It wakes him if it's worth that or he's looking for one; else it goes along with the next thing sent, all of one sense in one line, of each thing the latest (in the Nether he hears lava five times a minute). What he does about it is his.
     * (The dragon run of 12-23, 16:55 to 17:08: 378 rows dug `until lava`, lava popped 9 to 16 beside him 17 times, only the log had it, and he gave the search up. Stages 3140, 3141.)
     */
    public void sensed(Object what, String name, BlockPos at, double r, String head, String one, boolean wakes) {
        int t = g.tickCount; caught.removeIf(c -> c.moves && (t - c.tick > 20 * 600 || c.tick > t)); if (knows(name, at)) return;
        if (catches(what, name, at, r)) one += ", nearer than before"; wakes |= lookout.wants(what) || com.claudemod.body.Body.after(g, what);
        for (int i = 0; !wakes && i < news.size(); i++) if (news.get(i).startsWith(head)) { List<String> all = new ArrayList<>(List.of(news.get(i).substring(head.length(), news.get(i).length() - 1).split("; "))); all.removeIf(x -> x.startsWith(name + ",") || x.startsWith(name + " at ")); all.add(one); news.set(i, head + String.join("; ", all) + "."); ClaudeMod.LOGGER.info("[Claude mind] event (rides along): {}{}", head, one); return; }
        event(head + one + ".", wakes);
    }
    /** A sound out of his sight: which way, how far, how far out that may be, and the kinds of structure that have it. What nobody crafts, and a creature this land doesn't bring forth, wakes him. */
    public void heard(net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound, net.minecraft.world.entity.Entity by, net.minecraft.world.phys.Vec3 est) {
        var key = sound.value().getLocation(); var level = (net.minecraft.server.level.ServerLevel) g.level(); BlockPos at = BlockPos.containing(est); String name = com.claudemod.entity.life.Perception.name(key.getPath());
        net.minecraft.world.entity.EntityType<?> kind = null; net.minecraft.world.level.block.Block b = null; // (whose it is by the sound alone: a cave spider's is a spider's)
        for (String s : key.getPath().split("\\.")) if (kind == null && b == null) { kind = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(key.withPath(s)).orElse(null); if (kind == null) b = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(key.withPath(s)).orElse(null); }
        String of = ""; if (b != null && !b.defaultBlockState().getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) { // (not water, lava, fire, a berry bush: the land's own noise)
            var s = b.defaultBlockState().getSoundType(); var one = sound.value(); if (one == s.getBreakSound() || one == s.getStepSound() || one == s.getPlaceSound() || one == s.getHitSound() || one == s.getFallSound()) b = null; // (any block of its stuff makes it)
            else { BlockPos eye = kinds.getOrDefault(level.dimension(), Map.of()).get(b); if (eye != null && eye.closerThan(at, 32) && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath().equals(name)) { if (!knows(name, at)) has(name, at); return; } /* (it hums where he has seen it; what it does out of his sight is news) */ of = com.claudemod.director.PlaceCard.of(level, b, null, at); } }
        else if (kind != null && by instanceof net.minecraft.world.entity.Mob) of = com.claudemod.director.PlaceCard.of(level, null, kind, at);
        boolean solid = b != null && !b.defaultBlockState().getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty(); double d = est.distanceTo(g.getEyePosition());
        sensed(kind != null ? kind : b, name, at, 16, "[world] By ear" + (com.claudemod.entity.life.Perception.before(g, est) ? "" : ", out of your sight") + ": ", (key.getNamespace().equals("minecraft") ? "" : key.getNamespace() + ":") + name + ", about " + Math.round(d) + " " + com.claudemod.entity.life.Perception.compassOf(est.subtract(g.position())) + ", near " + Job.xyz(at) + ", up to " + Math.max(1, Math.round(com.claudemod.entity.life.Perception.EAR_V * (d - 2))) + " out"
            + (of.isEmpty() ? "" : kind == null ? " (found in: " + of + ")" : " (this land brings none forth, they live in: " + of + ")"), (kind != null && !of.isEmpty() || solid && !com.claudemod.director.Knowledge.crafted(level, b) && (!of.isEmpty() || !com.claudemod.director.PlaceCard.grows(level, level.getBiome(at), b))) && caught.stream().noneMatch(c -> c.name.equals(name) && c.at.dimension() == level.dimension() && c.at.pos().closerThan(at, 96))); // (a fortress wakes him once, not each blaze in it)
    }
    private int deaf; // (till when nobody listened: what he heard before that is no hole)
    /** What his ears wrote down and he has no word of a second later: a hole between the two, for the log, and red in the scenes (Told), as Body.own is for what his body does. */
    private void untold() { if (!com.claudemod.body.Body.on()) deaf = g.tickCount; else if (g.tickCount % 20 == 0) for (var c : com.claudemod.entity.life.Perception.lately(g)) if (c.tick() > deaf && caught.stream().noneMatch(k -> same(k, com.claudemod.entity.life.Perception.name(c.sound()), BlockPos.containing(c.at())))) ClaudeMod.LOGGER.info("[Claude mind] untold: {} at {}, {} off (Mind.untold)", c.sound(), Job.xyz(BlockPos.containing(c.at())), (int) c.at().distanceTo(g.position())); }
    /** What stands in his line about himself and is danger: he hears of it as it begins, once it has lasted a second, unless an answer has just said so (Tools.you). A good effect, as it's about to end; that he may fly, as something lets him. */
    private final Map<String, Integer> lasts = new HashMap<>();
    private void begins() {
        if (!com.claudemod.body.Body.on() || g.tickCount % 5 != 0 || g.isDeadOrDying()) return; var now = Tools.now(g);
        now.forEach((k, s) -> { int n = lasts.merge(k, 1, Integer::sum); if ((k.startsWith("~") ? lasts.containsKey(k.substring(1)) : (k.startsWith("!") || k.equals("fly")) && n >= 4) && !warned("now " + k)) event("[body]" + s, true); }); lasts.keySet().retainAll(now.keySet());
    }
    /** He has seen that block there and was told. */
    public void saw(net.minecraft.world.level.block.Block k, BlockPos q) { kinds.computeIfAbsent(g.level().dimension(), w -> new java.util.HashMap<>()).put(k, q); shown.add(q.asLong()); com.claudemod.body.Body.saw(g, q); }
    /** For the stages. */
    public List<String> kinds() { return kinds.values().stream().flatMap(k -> k.entrySet().stream()).map(e -> com.claudemod.director.Knowledge.id(e.getKey()) + " " + Job.xyz(e.getValue())).toList(); }
    /** Of a creature. (Main, 12-28 00:47: "he's gone, no idea what got him", and it stood 18 blocks off where he had seen it an hour before) */
    private String lastMet(String name) {
        var is = com.claudemod.director.Knowledge.entities(name.trim().replace(' ', '_')); Met m = is == null ? null : met.entrySet().stream().filter(e -> is.test(e.getKey())).map(Map.Entry::getValue).max(java.util.Comparator.comparingInt(Met::tick)).orElse(null); if (m == null) return "";
        boolean here = m.at.dimension() == g.level().dimension(); return " You last saw one " + com.claudemod.entity.life.ChestLedger.ago(g.tickCount - m.tick) + " at " + Job.xyz(m.at.pos()) + (here ? ", " + (int) Math.sqrt(m.at.pos().distSqr(g.blockPosition())) + " blocks off." : " in " + m.at.dimension().location().getPath() + ".");
    }
    /** Where he last saw something of that name, for when it's out of his sight; "" if never. */
    public static String lastSaw(ClaudeEntity g, String name) { BlockPos q = Tools.lastSaw(g, name); if (q == null && g.mind != null) return g.mind.lastMet(name); var s = q == null ? null : com.claudemod.body.Body.of(g).seen.kept(g.serverLevel(), q, q)[0]; return q == null ? "" : " You last saw " + (s != null && s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock ? com.claudemod.director.Knowledge.id(s) : name) + " at " + Job.xyz(q) + ", " + (int) Math.sqrt(q.distSqr(g.blockPosition())) + " blocks off."; }

    /** Sat in his cover with nothing else left to do. */
    private boolean onlyCover() { var cover = g.coverTasks(); return g.holdingCover() && g.skillQueue.isEmpty() && g.tasks.stream().allMatch(t -> cover.stream().anyMatch(x -> x == t)); }

    /** Nobody can think for him (no session, the money's hour is up): his hands finish what they're on, and at night he shuts himself in, once. */
    private void safe() {
        if (talk.gone() == null) { sheltered = false; goneFor = 0; return; } if (++goneFor < 20 * 30) return; // (one failed request is no reason to dig in)
        long d = g.level().getDayTime() % 24000; if (sheltered || d < 12542 || d > 23000 || g.level().dimensionType().hasFixedTime() || follow != null || g.isSleeping() || g.holdingCover() || !line.isEmpty() || !ClaudeLife.handsFree(g)) return;
        sheltered = true; own("shelter", "nobody can think for you, and it's dark");
    }
    /** A job his body gives itself, his hands free: its end comes to him as a line. */
    private void own(String skill, String why) { if (com.claudemod.body.Body.on()) return; JsonObject in = new JsonObject(); in.addProperty("name", skill); in.addProperty("why", why); Call c = new Call("own", "skill", in); c.loose = true; begin(c); }

    private int spoke = -1; // (the server's tick of his last call that wasn't a wait)
    /** A call of his has come in. */
    void came(Call c) { c.at = g.tickCount; if (acts(c)) com.claudemod.body.Trace.add(g, "you called " + c.says()); c.meant = com.claudemod.entity.life.FarSight.meant(g); if (c.name.equals("wait")) { Call o = hands != null ? hands : past; if (o != null && (o.told || o.loose) && (o == hands || o.job.ended > talk.read(c))) c.on = o; } if (com.claudemod.body.Body.on() && (Tools.hands(c.name) || c.name.equals("stop"))) { var b = com.claudemod.body.Body.of(g); b.word = c.at; b.read = talk.read(c); } if (!c.name.equals("wait")) { spoke = g.getServer().getTickCount(); ownFrom = -1; ownSaid = false; } }
    private int ownFrom = -1, ownLast; private boolean ownSaid; // (a fight of his body's own: since when, counted from his last call; last seen on; told)
    /**
     * His things lie where he died and their clock runs (DeathLog.tick, every 5 s). He hears it once, whatever he's at, and going back is his call. Not a word or a call from him in the 20 s
     * after, and nothing for his hands to do: then his body goes, once, if by its own sums that's worth it.
     */
    public void pile(com.claudemod.entity.life.DeathLog.Death d, boolean worth) {
        Job j = Job.on(g); if (j != null && j.step != null && j.step.skill().equals("recover_drops")) return;
        if (!d.toldRuns) { if (d.told < 0 || g.getServer().getTickCount() - d.told > 20 * 60) event("[body] " + Question.pile(g, d), worth); return; } // (at the edge of what runs round him, not each time he crosses it)
        if (!worth || d.went || spoke >= d.told || g.getServer().getTickCount() - d.told < 20 * 20 || hands != null || !line.isEmpty() || follow != null || g.holdingCover() || !ClaudeLife.handsFree(g) || !(quiet() || gone() != null || resting())) return;
        d.went = true; own("recover_drops", "your things lie where you died, their clock is running, and nothing else is on");
    }

    /** Going along with someone: the near stretch is FollowGoal's, a longer one a walk to where he last knew them. */
    private void along() {
        if (follow == null || !line.isEmpty() || g.tickCount % 10 != 4) return;
        int t = g.tickCount; ServerPlayer p = g.getServer().getPlayerList().getPlayer(follow); boolean sits = afoot && g.isPassenger(), off = p != null && p.level() == g.level() && Whereabouts.current(g, p) && (sits || g.distanceTo(p) > 8 || g.isPassenger() && p.getRootVehicle().onGround() && Math.abs(p.getRootVehicle().getY() - g.getRootVehicle().getY()) > 3.5); // (right under them he isn't with them: he stood in a ditch on his horse, them up over him)
        if (sits && hands == null && !ClaudeLife.handsFree(g)) com.claudemod.body.Body.of(g).stop(); // (`on_foot` is now, not when this ride is over)
        if (p != null && p.level() == g.level() && t % 20 == 4 && !com.claudemod.entity.life.Perception.seesNow(g, p)) com.claudemod.entity.life.Perception.glance(g); // (they've passed him: he turns round for them. He trod water for 15 s, his back to them)
        BlockPos at = !off || g.isSleeping() || g.holdingCover() || g.buildingCover() || g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Flee ? null : Whereabouts.spot(g, p);
        long here = BlockPos.asLong(g.getBlockX() >> 2, g.getBlockY() >> 2, g.getBlockZ() >> 2);
        if (at == null || watched != null || goal == null) { watched = null; goal = at; ground.clear(); lastGain = t; nextSay = 200; halt = ""; } // (he comes from something else, or was with them: this walk begins here)
        else if (goal.distSqr(at) > 64) { goal = at; boolean stood = ground.contains(here); ground.clear(); if (stood) ground.add(here); } // (and a step is one on horseback too, each look of his at a goal 8 further on)
        // (they've gone on: his old ground counts anew, but only a step of his own is one. Main, 12-29 22:49: they walked about above him, no way there on foot, and he stood 48 s without a word of it)
        if (ground.add(here)) { lastGain = t; nextSay = 200; }
        else if (t - lastGain >= (nextSay == 200 && !halt.isEmpty() ? 60 : nextSay)) { nextSay *= 2; String why = halt.isEmpty() && com.claudemod.body.Body.on() ? com.claudemod.body.Body.of(g).why(false) : halt; event("[body] You aren't getting any closer to " + with() + ", who you're going along with: no new ground for " + (t - lastGain) / 20 + " s" + (why.isEmpty() ? "" : ", " + why) + "; " + Tools.where(g, p) + "." + (halt.isEmpty() || g.isPassenger() ? "" : " Along with somebody you only walk; a `go` to them without `follow` digs and builds its way too.") + " Your body keeps trying unless you stop it. " + Tools.you(g), true); }
        if (!off || at == null /* (seen within the last 10 s, and gone from the very spot: a walk with no goal, and every tick of his body broke at it, his reflexes with it) */ || !ClaudeLife.handsFree(g)) return;
        if (com.claudemod.body.Body.on()) { java.util.function.Supplier<BlockPos> to = () -> { BlockPos q = ClaudeLife.groundUnder(g, p); return q == null ? at : q; }; com.claudemod.body.Body.of(g).take(g.isPassenger() && !afoot ? new com.claudemod.body.Ride(to, 4) : new com.claudemod.body.Walk(to, 4)); /* (in the saddle he said he'd ride along with them, and got off to walk: main, 12-27 03:22, stage 3612) */ } else
        g.tasks.add(new Task.GoTo(ClaudeLife.groundUnder(g, p), 4));
    }

    /** A call that does something: what he only looks up or waits for is no doing of his. */
    private static boolean acts(Call c) { return !Tools.head(c.name) && !c.name.equals("wait"); }
    private BlockPos goal; // (where they were when this walk to them began)
    /** He's off after somebody he goes along with, and his hands are free for it. */
    public boolean after() { return follow != null && goal != null && hands == null && line.isEmpty(); }
    /** Who he goes along with, by name. */
    private String with() { var p = g.getServer().getPlayerList().getPlayer(follow); return p == null ? going : p.getGameProfile().getName(); }

    /** His hands are off the last job: the call's result, what came of it and where that leaves him. */
    private void end() {
        Call c = past = hands; hands = null; Job j = c.job; g.commandActive = false; Job was = null;
        for (Job o : g.jobs) if (o != j && o.what.equals(j.what) && o.ended >= 0 && g.tickCount - o.ended < 20 * 600) was = o;
        String again = was != null && was.trouble() && j.trouble() ? " This is the same as last time, " + (g.tickCount - was.ended) / 20 + " s ago." : "";
        answer(c, "Job " + j.id + " " + String.join("; ", j.said.subList(Math.max(0, j.said.size() - 4), j.said.size())) + (j.said.isEmpty() ? "" : ". ") + "It is " + j.result + again + (j.trouble() ? boxes(j.result) : "") + (c.name.equals("pick_up") ? Question.still(g) : "") + (talk() instanceof Session s ? s.where() : " " + Tools.you(g)), null);
        if (j.trouble()) fall(c);
        freeSince = -1;
    }
    private static final java.util.regex.Pattern LACKS = java.util.regex.Pattern.compile("there's no ([a-z0-9_:/-]+) (?:left )?(?:on you|in it)|you're short of \\d+ ([a-z0-9_:/-]+)");
    private final Map<String, Integer> boxed = new HashMap<>();
    /** What he lacked, and which of the boxes he has opened held some; of each thing once in five minutes. (22 times in three days he opened one for iron that had none, and that was all he heard. Stage 3992) */
    public String boxes(String result) {
        var m = LACKS.matcher(result); if (!m.find()) return ""; String of = m.group(1) != null ? m.group(1) : m.group(2); Integer told = boxed.get(of); if (told != null && g.tickCount - told < 6000) return "";
        String all = com.claudemod.entity.life.ChestLedger.holds(g, of); if (!all.isEmpty()) boxed.put(of, g.tickCount); return all;
    }
    /** He died and hasn't been told: what he calls now he meant for the body that died (the dragon run of 12-22, 06:10:01: five blocks against the lava, set 650 off in another world; stage 2958). */
    boolean died; /** ... and the line on the death screen. */ public String diedOf = "";
    /** The same for a portal he has gone through (17:04:17: a step into it, begun behind it, and 107 s through the Nether to the overworld's numbers). */
    private String over = "You died"; private net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> world;
    private void over(String how) { over = how; died = true; List<Call> off = new ArrayList<>(line); line.clear(); for (Call c : off) tooLate(c); }
    void tooLate(Call c) { answer(c, over + " before `" + c.says() + "` began.", "failed"); }
    /** The last call of his hands that failed, and when. */
    Call bad; private int badAt;
    /** A call of his hands failed. What he lined up behind it begins all the same: whether it needed that one the game says, not his body. He hears of it half a second later at most (most of what can't be is over by then too, and it's one message) and can `stop`. (stage 3119) */
    void fall(Call c) { if (!com.claudemod.body.Body.on() || !Tools.hands(c.name)) return; bad = c; badAt = g.tickCount; List<Call> off = line.stream().filter(x -> x.name.equals("say")).toList(); line.removeAll(off); for (Call x : off) unsaid(x); }
    /** Words for after it went well can't be taken back. */
    void unsaid(Call x) { answer(x, "Not said: `" + bad.says() + "` before it failed.", "failed"); }
    /** One call of his, its turn come; false: it failed there and then. */
    public java.util.function.BiPredicate<net.minecraft.core.BlockPos, net.minecraft.core.BlockPos> meant;
    boolean begin(Call c) {
        String r; meant = c.meant;
        try { r = Tools.run(this, c); }
        catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude mind] {} threw", c.says(), e); r = "failed: the tool broke (" + e.getClass().getSimpleName() + "). That's a fault in it, not in what you asked."; }
        if (r != null) { boolean no = r.startsWith("failed"); answer(c, r, no ? "failed" : null); return !no; }
        hands = c; watched = null; return true;
    }
    void answer(Call c, String text, String status) {
        if (c.name.equals("wait")) text += hands != null && hands.job != null ? " Job " + hands.job.id + " (" + hands.job.what + ") goes on." : line.isEmpty() ? " No call of yours is running." : ""; // (12-24, 14:00:32: his fight in the End was over, he waited on for it, and three minutes later she sat 14 off with nobody at her. Stages 2958, 3149)
        text = com.claudemod.body.Mods.icons(text + there(c) + recall(c)); owed.remove(c.id); ClaudeMod.LOGGER.info("[Claude mind] {} -> {}{}", c.says(), status == null ? "" : "(" + status + ") ", hush(text).replace("\n", " // "));
        if (acts(c)) com.claudemod.body.Trace.add(g, c.name + " came back: " + (status == null ? "" : "(" + status + ") ") + hush(text)); if (!List.of("wait", "report").contains(c.name)) lately.put(c.id, first(c.says()) + " -> " + first(hush(text)));
        if (c.loose) event("[body] " + text, true); else talk.answer(c, text, status);
    }
    /** His last six calls and how each came back, for a report of his. */
    private final Map<String, String> lately = new LinkedHashMap<>() { @Override protected boolean removeEldestEntry(Map.Entry<String, String> e) { return size() > 6; } };
    private static String first(String s) { return (s.length() > 200 ? s.substring(0, 200) + "..." : s).replace("\n", " // "); }
    /** His word to those who build his body: a line in the log, with what it's about. */
    String report(String words) {
        if (words.isEmpty()) return "failed: no words in it.";
        ClaudeMod.LOGGER.info("[Claude report] {} | at {}, {} | {}", hush(words).replace('\n', ' '), Job.xyz(g.blockPosition()), g.level().dimension().location().getPath(), String.join(" | ", lately.values())); return "Written down.";
    }
    /**
     * This `wait` is over before its time: what he called ahead of it in the same answer he waits FOR, and it's done, however fast; so is what was going on when he called it. By itself, or with something behind it that isn't only a look, it's a pause and lasts as he said (but for a job of an earlier answer: Call.on).
     * The order tells the two apart, whatever the tool: at his bed "wait, then click" 62 times and "click, then wait" 3; "throw, wait 5, take" at a machine (main and the dragon runs, 12-23 to 12-25). Before, a job over within 2 s left him standing till the time was up: 78 times, 23 minutes of 700. (stages 3149, 3484, 3486)
     */
    boolean over(Call w) {
        if (hands != null || line.stream().anyMatch(c -> c.behind != w || !Tools.head(c.name))) { w.after = true; return false; }
        return w.after;
    }
    /** The wait is over before its time: what he called behind it was for after that, so it isn't begun, and whether it still holds is his to say. */
    void cut() {
        for (Call c : List.copyOf(line)) if (c.behind != null && owed.containsKey(c.behind.id) && !Tools.head(c.name)) { line.remove(c); answer(c, (c.name.equals("say") ? "Not said" : "Not begun") + ": the `wait` before it was cut short. Call it again if you still want it.", null); }
    }
    /** The open calls come back "running" (something he has to hear breaks in): each one's end follows later. */
    void running() {
        for (Call c : List.copyOf(owed.values())) if (c == hands || line.contains(c)) running(c);
    }
    void running(Call c) {
        if (Tools.head(c.name) && line.remove(c)) { begin(c); return; } // (his answer goes back before his hands got that far: he sees what's there now, not that he'd have to stop them for it)
        c.told = true; answer(c, c == hands ? "Job " + c.job.id + " is still running, " + (g.tickCount - c.job.began) / 20 + " s so far" + (com.claudemod.body.Body.on() && !com.claudemod.body.Body.of(g).now().isEmpty() ? ": " + com.claudemod.body.Body.of(g).now() : "") + "." + c.job.sofar() : c.name.equals("say") ? "Not said yet: it will be when " + ahead(c) + " is over." : "Not begun yet: it waits for your hands behind " + ahead(c) + ". `stop` first if it can't wait.", "running");
    }
    private String ahead(Call c) { Call b = hands; for (Call x : line) { if (x == c) break; b = x; } return b == null ? "what your body is doing" : b.job != null ? "job " + b.job.id + " (" + b.job.what + ", " + (g.tickCount - b.job.began) / 20 + " s so far)" : b.says(); }
    /** `stop`, whole or only for the wait in his cover. */
    void stop(Call c) { String r = Tools.str(c.in, "only").equals("cover") ? out() : stop(); answer(c, r, r.startsWith("failed") ? "failed" : null); }
    /** Out of his cover on his word; his job goes on. */
    private String out() {
        if (!g.holdingCover()) return "failed: " + (g.buildingCover() ? "your cover is still going up or coming down." : "you're not shut in.");
        if (g.reflexCover() != 0 && g.getHealth() <= 8 && dry() == null) return "failed: at 8 health or less your body keeps you in by itself. " + Tools.you(g) + " Over 8 it's your call.";
        g.outOfCover(); outAt = g.tickCount; return "Your body no longer holds you in." + (hands == null ? " Go anywhere and it makes its way out." : " Job " + hands.job.id + " (" + hands.job.what + ") goes on.");
    }
    /** His hands empty at once, every call before it over. */
    String stop() { return stop("you stopped it"); }
    /** `shut_in` waits behind nothing: whoever calls that means now. */
    boolean now(Call c) { if (!c.name.equals("shut_in") || !com.claudemod.body.Body.on()) return false; stop("you shut yourself in instead"); return true; }
    private String stop(String why) {
        String was = hands == null ? line.isEmpty() ? null : "nothing yet" : hands.job.what; if (follow != null) was = (was == null ? "" : was + ", and ") + "going along with " + with();
        ClaudeLife.interrupt(g, why, false); follow = null; List<Call> off = new ArrayList<>(line); line.clear();
        if (hands != null) end();
        g.lastStep = null; // (what he was at is none of his now, as when a new job begins: left on enter_portal, he was held in the portal he stood in and through it 4 s after his stop)
        for (Call c : off) answer(c, c.name.equals("say") ? "Not said, as you stopped what it waited for: `" + c.says() + "`." : "You stopped `" + c.says() + "` before it began.", "failed"); bad = null;
        return was == null ? "Your hands were free already." : "Stopped: " + was + "." + (g.holdingCover() ? " You're still shut in your cover" + (gap(g).isEmpty() ? "" : ", but" + gap(g)) + "." : "");
    }
    /** Nothing on his mind: no answer awaited, no call open, nothing to send. */
    public boolean quiet() { return hands == null && line.isEmpty() && !wake && talk().quiet(); }
    public int asks() { return talk().asks(); }
    /** Why he can't think now, or null. */
    public String gone() { return talk().gone(); }
    public JsonArray toolList() { return Tools.schemas(); }
    /** Done with this conversation: an answer still on its way is dropped. */
    public void close() { if (talk != null) talk.close(); }
    public static double spent() { return Spend.total(); }

    // ------------------------------------------------------------------ what wakes him by itself

    /** The sides of his cover something can stand at and reach him through; "" when there are none. */
    public static String gap(ClaudeEntity g) {
        List<String> open = new ArrayList<>(); for (BlockPos p : List.of(g.blockPosition(), g.blockPosition().above())) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = p.relative(d); if (clear(g, q) && !clear(g, q.below())) open.add(Job.xyz(q)); }
        return open.isEmpty() ? "" : " open at " + String.join(" and ", open);
    }
    private static boolean clear(ClaudeEntity g, BlockPos q) { return g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty(); }
    /** Hurt, and he doesn't heal where he is: why. Null: he heals, or has nothing to heal. */
    public String dry() { int food = g.getFoodData().getFoodLevel(); String none = Tools.unfed(g); return g.getHealth() >= g.getMaxHealth() || food >= 18 || none == null ? null : "that takes 18 food, you're at " + food + " and have " + none; }
    private int foodSaid = 20; // (told once at 17 and once at 10, till he has eaten or has something to eat)
    private boolean bareSaid;
    /** Nothing of his is put away: he hears it once, till something is or he has died. "": it isn't so, or he knows. */
    public String bare() {
        boolean some = places.values().stream().flatMap(List::stream).anyMatch(p -> p.his && com.claudemod.entity.life.ChestLedger.entry(g, p.at) instanceof com.claudemod.entity.life.ChestLedger.Entry e && !e.items().isEmpty() && !(net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(p.what)) instanceof net.minecraft.world.level.block.AbstractFurnaceBlock)); // (what's cooking isn't put away)
        if (some || g.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY)) bareSaid = false; else if (!bareSaid) { bareSaid = true; return " Nothing of yours is put away: no box you set down has anything in it, so all you have is on you." + Tools.back(g); } return "";
    }
    private boolean drySaid; private int dryAt; // (told once, till he can heal again, in his cover or out of it: the dragon run of 12-22, 06:21:25 to 06:23:44, 139 s at 2 health waiting for what never came; stage 3030)
    private int outAt = -9999;
    /** He said to come out: that stands a minute or till something hurts him (5 blocks on his body walled him in again for the same zombie; stage 3030). */
    public static boolean saidOut(ClaudeEntity g) { return on(g) && g.mind != null && g.tickCount - g.mind.outAt < 20 * 60; }
    private int reflexAt = -999, coverSaid, inSaid; // (the cover he was told is going up; the one he was told he's in)
    private final Set<Item> low = new HashSet<>(), fast = new HashSet<>(); // (told of as nearly worn out; as going fast)
    /** What the last minute took of what he holds and wears, each time it did. */
    private record Spent(int tick, Item item, int uses) {} private record Held(net.minecraft.world.item.ItemStack s, int left) {}
    private final List<Spent> spent = new ArrayList<>(); private final Map<net.minecraft.world.entity.EquipmentSlot, Held> held = new HashMap<>();
    /** For how many seconds it lasts at the rate of the last minute; 999: nothing does, or one blow only, and that's no rate. */
    private int lasts(net.minecraft.world.item.ItemStack i) { var l = spent.stream().filter(x -> x.item == i.getItem()).toList(); return l.size() < 2 ? 999 : Math.min(999, (i.getMaxDamage() - i.getDamageValue()) * Math.max(100, g.tickCount - l.get(0).tick) / l.stream().mapToInt(Spent::uses).sum() / 20); }
    /** The same for his line about himself; "": it lasts. */
    String rate(net.minecraft.world.item.ItemStack i) { return lasts(i) > 120 ? "" : ", " + Math.round(spent.stream().filter(x -> x.item == i.getItem()).mapToInt(Spent::uses).average().orElse(0)) + " each time, gone in about " + lasts(i) + " s at this rate"; }
    /** The bar under what he holds and wears, once it's nearly down or won't last another minute of this, and he has no other: two shields went among the blazes with no word of it (the dragon run of 12-22, stage 3032), and "27 of 336 uses left" was five fireballs, gone 11.5 s later (12-23, 17:54:29, stage 3141). */
    private void wear() {
        spent.removeIf(x -> g.tickCount - x.tick > 1200 || x.tick > g.tickCount);
        for (var s : net.minecraft.world.entity.EquipmentSlot.values()) {
            var i = g.getItemBySlot(s); if (!i.isDamageableItem()) continue; int left = i.getMaxDamage() - i.getDamageValue(); Held was = held.put(s, new Held(i, left)); if (was != null && was.s == i && was.left > left) spent.add(new Spent(g.tickCount, i.getItem(), was.left - left));
            if (g.tickCount % 10 != 6) continue; boolean tool = s == net.minecraft.world.entity.EquipmentSlot.MAINHAND, down = left * 10 <= i.getMaxDamage(); int lasts = tool ? 999 : lasts(i);
            if (!down) low.remove(i.getItem()); if (lasts > 120) fast.remove(i.getItem()); if (!down && lasts > 60) continue;
            if (Job.pack(g).getOrDefault(i.getItem(), 0) < 2 && (down ? low : fast).add(i.getItem())) event("[body] Your " + Job.id(i.getItem()) + (down ? " is nearly worn out: " : " is going fast: ") + left + " of " + i.getMaxDamage() + " uses left" + rate(i) + ", and you have no other on you.", !tool); // (a tool's next is his body's to make: he hears of it with the next thing)
        }
    }
    /** Something he wore or held is used up. A tool with a spare is no news. */
    public void broke(Item i, net.minecraft.world.entity.EquipmentSlot s) {
        int more = Job.pack(g).getOrDefault(i, 0); boolean tool = s == net.minecraft.world.entity.EquipmentSlot.MAINHAND; if (tool && more > 0) return;
        event("[body] Your " + Job.id(i) + " wore out" + (more > 0 ? "; " + more + " more on you." : ", and you have no other on you" + (tool ? com.claudemod.body.Body.without(g, i) : "") + "."), more == 0);
    }
    private void body(ServerPlayer them) {
        float now = g.getHealth(); int t = g.tickCount;
        if (g.justRespawned) { g.justRespawned = bareSaid = false; hp = now; hurtAt = -1; event("[body] You died" + Tools.death(g) + (diedOf.isEmpty() ? "" : " (\"" + diedOf + "\")") + (g.isSpectator() ? ", and this world is hardcore: you're a spectator now, you see and talk, your hands touch nothing. " : " and came back. ") + (com.claudemod.body.Body.on() ? com.claudemod.body.Body.of(g).fell() : "") + Tools.you(g) + Question.night(g) + Question.lost(g) + Tools.boxes(g) + list() + "\nWhat led to it, and what will you do differently? `note` keeps your answer, and with `at` it comes back to you as you set out for there.", true);
            diedOf = ""; world = g.level().dimension(); over("You died"); }
        if (world != g.level().dimension()) { boolean through = world != null; world = g.level().dimension(); if (through && com.claudemod.body.Body.on()) { event("[body] You've changed worlds. " + Tools.you(g) + Tools.has(g), true); over("You'd changed worlds"); } }
        if (hp >= 0 && now < hp - 0.01f) { if (hurtAt < 0) { hpFrom = hp; hurts.clear(); toldLoss = 0; } hurtAt = t; outAt = -9999; var src = g.getLastDamageSource();
            hurts.merge(src == null ? "something" : src.getEntity() != null ? "a " + src.getEntity().getType().getDescription().getString().toLowerCase(Locale.ROOT) : g.hurtBy != null ? com.claudemod.director.Knowledge.id(g.hurtBy) : src.getMsgId(), hp - now, Float::sum); }
        hp = now;
        if (hurtAt >= 0 && now > 0) { float lost = (float) hurts.values().stream().mapToDouble(x -> x).sum(); boolean over = t - hurtAt > 100; // (who starves is hurt every 80 ticks, stage 3565; told while it goes on, once when it's worth a word and once more when it gets serious; the sum of it rides along, however small. By what he lost, not by what's missing: main, 12-26 19:10, fourteen shocks from a sea grass while he healed, 20 to 15, not a word)
            if (toldLoss == 0 ? lost >= 6 || now <= 8 && lost >= 2 || over : over ? lost > toldLoss + 0.5f : now <= 8 && toldHp > 8) {
                event("[body] You were hurt by " + String.join(" and ", hurts.entrySet().stream().map(e -> e.getKey() + " (" + Math.max(1, Math.round(e.getValue())) + ")").toList()) + ": " + (int) Math.ceil(hpFrom) + " -> " + (int) Math.ceil(now) + " health. " + Tools.you(g), !over); toldLoss = lost; toldHp = now; }
            if (over) hurtAt = -1; }
        int in = g.reflexCover(); boolean back = g.currentTask instanceof Task.Flee; String job = hands == null ? "" : " Your job waits for it."; // (a reflex took his hands: he hears it as it starts, and what set it off)
        if ((in != 0 && in != coverSaid && in != inSaid || back) && t - reflexAt > 300) { reflexAt = t; if (in != 0) coverSaid = in; event("[body] A reflex has your body: it's " + (in != 0 ? "walling you in" : "backing off") + Tools.after(g) + "." + job + " " + Tools.you(g), true); }
        var own = g.work.ownFight(); if (own != null) { ownLast = t; if (ownFrom < 0) ownFrom = t; } else if (t - ownLast > 100) { ownFrom = -1; ownSaid = false; } // (fighting is a reflex as those two: his calls hung 127 s behind one, 20 -> 10 health, the dragon run of 12-22, 10:39:21; one that's over in a few seconds is no news; stage 3050)
        if (own != null && !ownSaid && t - ownFrom >= 100) { ownSaid = true; event("[body] A reflex has your body: it's fighting a " + own.getType().getDescription().getString().toLowerCase(Locale.ROOT) + " " + (int) own.distanceTo(g) + " off." + job + " " + Tools.you(g), true); }
        if (in != 0 && in != inSaid && now > 8 && g.holdingCover()) { inSaid = in; String about = Tools.after(g); event("[body] You're shut in" + (about.isEmpty() ? "" : " with" + about.substring(5)) + "." + job + " When to come out is your call: `stop` with only \"cover\". Else your body comes out by itself once nothing is after you and you've healed. " + Tools.you(g), true); }
        // (a player has that bar before him all the time; he heard of it only once he was hurt: 20 to 6 in 150 s of walking, the dragon run of 12-23, death 48)
        int food = g.getFoodData().getFoodLevel(), low = food > 10 ? 17 : 10; String none = Tools.unfed(g); if (food > 17 || none == null) foodSaid = 20; // (33 of 53 deaths of 12-22 and 12-23: too hungry to heal, and nothing to eat on him)
        else if (low < foodSaid && food > 6 && com.claudemod.body.Body.on()) { foodSaid = low; event("[body] Your food is at " + food + " of 20, and there's " + none + ". " + (food > 10 ? "Under 18 you don't heal." : "At 6 you can't sprint any more."), true); }
        String dry = dry(); boolean shut = g.holdingCover(); if (dry == null) { dryAt = t; drySaid = false; }
        else if (!drySaid && (shut || t - dryAt > 200)) { drySaid = true; String about = Tools.after(g); event("[body] " + (shut ? "You're shut in" + (about.isEmpty() ? "" : " with" + about.substring(5)) + ", and you don't heal in there: " : "You don't heal: ") + dry + "." + (g.getFoodData().getFoodLevel() > 6 ? "" : " Nor can you sprint: that takes more than 6.") + (!shut || gap(g).isEmpty() ? "" : " It's" + gap(g) + ".") + " " + Tools.you(g), true); }
        if (in == 0 && inSaid != 0) { inSaid = 0; if (hands == null) event("[body] Your body no longer holds you in your cover. " + Tools.you(g), true); }
        if (hurtAt == t) stir();
        if (!g.isSleeping()) lain = false; else if (!lain && hands == null && line.isEmpty()) { lain = true; String s = lately(); if (!s.isEmpty()) event("[session] You're in bed." + s, true); } // (as he lies down, once: what's said while he lies there is for the next time. It holds nothing up: he's up when the game has him up)
        if (t % 20 != 5) return;
        boolean on = g.getServer().getPlayerList().getPlayers().stream().anyMatch(p -> !(p instanceof ClaudeEntity) && wakes(p));
        if (on || Config.MIND_ALONE.get()) { aloneAt = -1; if (company && !on) event("[session] " + nobody() + " now.", true); }
        else if (aloneAt < 0) { aloneAt = t; event("[session] " + nobody() + " now. In " + ALONE / 1200 + " minutes you rest till someone is back: you can't think or act then, and your body stays where it is." + lately(), true); }
        company = on;
        lying.removeIf(net.minecraft.world.entity.Entity::isRemoved); int goes = lying.stream().mapToInt(Clocks::left).min().orElse(9999);
        if (goes <= 1800) { var l = lying.stream().filter(i -> Clocks.left(i) <= goes + 600).toList(); lying.removeAll(l); event("[body] Of what you dug or struck down there still lies " + Job.things(g, l) + ", gone in " + Clocks.fmt(goes) + ".", hands == null); }
        if (com.claudemod.body.Body.on() && g.getInventory().items.stream().filter(net.minecraft.world.item.ItemStack::isEmpty).count() <= 18 && bare() instanceof String all && !all.isEmpty()) event("[body] Your pack is half full." + all, false);
        boolean full = g.getInventory().getFreeSlot() < 0; if (g.getInventory().items.stream().filter(net.minecraft.world.item.ItemStack::isEmpty).count() > 2) fullSaid = null; // (once a job, unless he made real room since)
        if (full && !packFull && hands != null && hands.job != fullSaid) { fullSaid = hands.job; event("[body] Your pack is full" + slots(g) + ".", true); } packFull = full;
        if (follow == null) lostFor = 0; else { ServerPlayer p = g.getServer().getPlayerList().getPlayer(follow);
            if (p == null) { follow = null; event("[world] " + going + " has left the game, and you were going along with them: you go along with nobody now.", true); }
            else { going = p.getGameProfile().getName(); if (p.level() == g.level() && Whereabouts.current(g, p)) lostFor = 0; else if (++lostFor == 10) event("[body] You've lost sight of " + going + ", who you're going along with: " + Tools.where(g, p) + ". You stand where you are till you see them again or do something else.", true); } }
        ServerLevel level = (ServerLevel) g.level();
        if (!level.dimensionType().hasFixedTime()) { long d = level.getDayTime() % 24000;
            if (dayTime >= 0) { if (d < 10742) evening = false; else if (!evening && d < 12542 && Question.leave(g, d)) event("[world] The sun is going down." + evening(), true);
                if (dayTime > 12542 && d < 12000) event("[world] It's morning." + Tools.company(g), true); }
            dayTime = d; }
        for (var it = cooking.entrySet().iterator(); it.hasNext(); ) { var e = it.next(); BlockPos at = e.getKey().pos(); if (e.getKey().dimension() != level.dimension() || !com.claudemod.entity.life.FarSight.there(level, at)) continue;
            if (!(level.getBlockEntity(at) instanceof AbstractFurnaceBlockEntity f)) { it.remove(); continue; }
            if (g.currentTask instanceof Task.FurnaceTake ft && ft.pos().equals(at) || com.claudemod.body.Window.at(g, at)) continue; // (he stands at it and takes it out)
            boolean lit = lit(level.getBlockState(at));
            if (f.getItem(0).isEmpty() || !lit && f.getItem(1).isEmpty()) { it.remove(); if (com.claudemod.body.Body.on()) { Map<Item, Integer> has = new LinkedHashMap<>(); for (int i = 0; i < 3; i++) if (!f.getItem(i).isEmpty()) has.merge(f.getItem(i).getItem(), f.getItem(i).getCount(), Integer::sum); com.claudemod.entity.life.ChestLedger.saw(g, level, at, has); } // (his book says what he's told)
                event("[world] The furnace at " + Job.xyz(at) + " is done with " + e.getValue() + ": " + (f.getItem(2).isEmpty() ? "nothing in it" : Tools.stack(f.getItem(2)) + " in it") + (f.getItem(0).isEmpty() ? "." : ", and it's out of fuel with " + Tools.stack(f.getItem(0)) + " still raw."), true); } }
        boolean at = hands != null || follow != null && lostFor < 10 || com.claudemod.body.Body.on() && com.claudemod.body.Body.of(g).reflex.fights(); worked.set(seconds++ % 1800, at);
        if (at || aloneAt >= 0 || g.isSleeping() || g.holdingCover() && g.reflexCover() == 0 && (!ClaudeLife.dayHere(g.level()) || !Tools.after(g).isEmpty())) { freeSince = -1; return; } // (in his own cover the night and what's about are why he sits there; by day with nothing about it's told as anywhere: nothing else would wake him, stage 2017)
        if (freeSince < 0) { freeSince = t; freeTold = 0; freeNext = t + 20 * FREE[0]; }
        Call next = line.peek(); if (next != null && (next.behind == null || t - Math.max(freeSince, next.behind.at) < 600)) return; // (a wait with something behind it is whole for 30 s: "throw, wait 5, take". Longer, he hears it as in any other: stage 3505)
        if (t < freeNext || next == null && talk.busy() /* (what stands behind his wait is open too) */ || talk.gone() != null || t - talkedAt < 200) return; freeNext = t + 20 * FREE[Math.min(++freeTold, FREE.length - 1)];
        event("[body] Your hands have been free for " + Clocks.fmt(t - freeSince) + ". In the last " + Clocks.fmt(20 * Math.min(seconds, 1800)) + " they were at something for " + Clocks.fmt(20 * worked.cardinality()) + "." + (g.level().isDay() ? "" : deep()) + strange() + shared(), true);
    }
    /** After how many seconds with his hands free he hears that they are, each counted from the time before (main, 12-26: 100 of 246 minutes he stood there, and heard of it once, after a minute; stage 3505). */
    private static final int[] FREE = {5, 10, 15, 30, 60};
    private int freeTold, freeNext, seconds, talkedAt = -999; /** In which seconds of the last half hour his hands were at something. */ private final BitSet worked = new BitSet();

    /**
     * A job that isn't getting anywhere, told as a fact: his hands carry on until he says otherwise. Headway is new ground under him, more of something in
     * his pack than this job ever had, a part of it done that wasn't done before, or the one he fights losing health. Digging the same block again,
     * picking up what he just threw and walking up and down the same shaft are none of these.
     */
    private int changed;
    private void headway() {
        Job j = hands.job; int t = g.tickCount;
        if (j != watched) { watched = j; ground.clear(); most.clear(); setOut = g.position(); carried = com.claudemod.body.Body.on() ? com.claudemod.body.Body.of(g).carried() : setOut; foe = Float.MAX_VALUE; got = 0; lastGain = t; nextSay = 600; }
        if (t % 10 != 0) return;
        if (com.claudemod.body.Body.on() && !com.claudemod.body.Body.of(g).goes() && g.position().distanceTo(setOut) > 30 && g.position().subtract(setOut).distanceTo(com.claudemod.body.Body.of(g).carried().subtract(carried)) > 30 /* (what threw him there is no way of the job's: 39 off over the void by the dragon's wings, and he took it for his digging) */ && j.asIs.add("led away")) event("[body] Job " + j.id + " (" + j.what + ") has led you " + (int) g.position().distanceTo(setOut) + " off from where it began, " + Job.xyz(BlockPos.containing(setOut)) + ". Right now: " + com.claudemod.body.Body.of(g).now() + ". It goes on unless you stop it. " + Tools.you(g), true); // (after salmon for food, 50 off into a monument: death 36)
        boolean gain = ground.add(BlockPos.asLong(g.getBlockX() >> 2, g.getBlockY() >> 2, g.getBlockZ() >> 2)) | j.fresh();
        for (var e : Job.pack(g).entrySet()) if (e.getValue() > most.getOrDefault(e.getKey(), 0)) { gain |= t > j.began + 10; most.put(e.getKey(), e.getValue()); }
        if (g.currentTask instanceof Task.Attack a && ((ServerLevel) g.level()).getEntity(a.target()) instanceof net.minecraft.world.entity.LivingEntity e && e.getHealth() < foe) { foe = e.getHealth(); gain = true; }
        if (com.claudemod.body.Body.on()) { int now = com.claudemod.body.Body.of(g).got(); gain |= now > got || j.world.size() > changed; got = Math.max(got, now); }
        gain |= (com.claudemod.body.Body.on() || g.currentTask instanceof Task.Pocket) && g.getLastHurtMobTimestamp() > lastGain; // (the time alone: the game forgets the mob itself once it's dead, and the hit that killed was the one that didn't count, stage 3036; each hit from his pocket by a spawner: one after another in, a blaze dead, and he heard twice that nothing was gained; stage 3042)
        if (gain || g.currentTask instanceof Task.FurnaceTake || g.isSleeping() || g.holdingCover() && g.getHealth() <= 8 && dry() == null) { lastGain = t; nextSay = 600; j.lines.clear(); }
        if (com.claudemod.body.Body.on() && (gain || j.world.size() != changed)) { changed = j.world.size(); com.claudemod.body.Body.of(g).gets(); } // (a block gone or set: that reason is done with, if no headway yet)
        // (what his body knows he hears after 5 s and not 30, once: 80 times in 59 s it had no sight of one ore, bobbing in the water, and he heard "nothing gained", the dragon run of 12-23, 11:52:59)
        String twice = j.twice(); boolean told = t - lastGain >= nextSay; String body = twice != null || !com.claudemod.body.Body.on() || t - lastGain < 100 ? "" : com.claudemod.body.Body.of(g).why(!told);
        String why = twice != null ? twice : told ? "no new ground and nothing gained for " + (t - lastGain) / 20 + " s" + (body.isEmpty() ? "" : ": " + body) : !body.isEmpty() ? body : j.price > 0 && !j.lateSaid && t - j.began > 40 * j.price + 300 ? "it has run " + (t - j.began) / 20 + " s, and looked like " + Math.max(1, (int) j.price) + " s when it began" : null;
        if (why == null) return;
        if (twice == null) { if (told) { nextSay *= 2; if (!body.isEmpty()) com.claudemod.body.Body.of(g).why(true); } else if (body.isEmpty()) j.lateSaid = true; }
        event("[body] Job " + j.id + " (" + j.what + ") isn't getting on: " + why + ". Right now: " + (com.claudemod.body.Body.on() ? com.claudemod.body.Body.of(g).now() : g.currentTask == null && g.tasks.peek() != null ? "about to begin " + Job.say(g, g.tasks.peek()) : Job.say(g, g.currentTask)) + "." + j.sofar() + " It goes on unless you stop it. " + Tools.you(g), true);
    }

    // ------------------------------------------------------------------ how he is reached

    /** The way to him: what he hears and what his calls came to go out by it, his calls come in. */
    interface Talk {
        /** Each tick, when his body has had its turn. */
        void tick();
        /** What came of a call; status "running", "failed" or null. */
        void answer(Call c, String text, String status);
        /** The tick up to which he had read what he was told when he made that call: what came while he was writing it he didn't know yet. */
        int read(Call c);
        /** What wakes him now reaches him now: he isn't in the middle of an answer. */
        boolean hears();
        /** He's at it: thinking, or a call of his still open that isn't just waiting. */
        boolean busy();
        /** Nothing more comes of him until something happens. */
        boolean quiet();
        /** He can't think now: till when or why, for whoever speaks to him. Null: he can. */
        String gone();
        void close();
        /** Requests so far (a session: calls). */
        int asks();
    }
    /** The setting's way to him. Changed while he plays, the other one starts afresh: his hands carry on, and what he was told and hadn't heard goes to the new one. */
    Talk talk() {
        if (talk != null && talk instanceof Session == session()) return talk;
        if (talk != null) { talk.close(); anew("Another mind had your body till now."); }
        return talk = session() ? new Session(this) : new Api(this);
    }
    /** A new conversation in the middle of his day: how things stand, and what his hands are on. */
    void anew(String why) { blank(); recalled.clear();
        for (Call c : owed.values()) c.loose = true; for (Call c : line) c.loose = true; if (hands != null) hands.loose = true; owed.values().removeIf(c -> true);
        news.removeIf(n -> n.startsWith("[session] ") && n.contains("You're in the game.")); news.add(0, "[session] " + why + " " + Tools.arrival(g, g.owner()).substring(10) + (hands == null ? "" : " Your hands are on job " + hands.job.id + " (" + hands.job.what + "), " + (g.tickCount - hands.job.began) / 20 + " s so far: it goes on unless you stop it."));
    }

    /** As the server passes on any player's line (ServerGamePacketListenerImpl.handleChat): other mods see it with who says it, and may change it or hold it back; his name as his team colours it. Nothing of his is signed, that takes an account: where the server wants it signed, every game would throw such a line of a player's away, so there it comes as the server's own word for him. */
    private void chat(String line) {
        g.resetLastActionTime(); var said = net.minecraft.network.chat.PlayerChatMessage.unsigned(g.server.enforceSecureProfile() ? net.minecraft.Util.NIL_UUID : g.getUUID(), line); Component as = net.neoforged.neoforge.common.CommonHooks.getServerChatSubmittedDecorator().decorate(g, said.decoratedContent());
        if (as != null) g.server.getPlayerList().broadcastChatMessage(said.withUnsignedContent(as), g, net.minecraft.network.chat.ChatType.bind(net.minecraft.network.chat.ChatType.CHAT, g));
        if (as != null) heard(g, as.getString(), false); // (the others of his kind)
    }
    /** A line of his in chat, as a player's: everyone on the server reads it. */
    public void speak(String text) {
        String s = text.replace('\n', ' ').trim(); turn(with == null && g.owner() != null ? g.owner().getUUID() : null, null); Whereabouts.spoke(g); // (whom he speaks to gets his eyes, while he waits for the answer too: who spoke last, else who he's with)
        while (!s.isEmpty()) { int cut = s.length() <= 256 ? s.length() : s.lastIndexOf(' ', 256) > 0 ? s.lastIndexOf(' ', 256) : 256; String one = s.substring(0, cut); s = s.substring(cut).trim();
            if (com.claudemod.body.Body.on()) typed.add(new Typed(one, g.tickCount)); else out(one); }
    }
    /** Typed and not out yet: each waits for a tick that can spare his keys (Body.types). */
    public final ArrayDeque<Typed> typed = new ArrayDeque<>(); public record Typed(String words, int at) { }
    public void out(String one) {
        com.claudemod.entity.body.Guard.run("his line of chat", () -> chat(one)); com.claudemod.director.ClaudeChat.lastSaid = one;
        ClaudeMod.LOGGER.info("[Claude -> all] \"{}\"  <- his mind", one); talked(YOU, one); wrote.add(g.tickCount);
        if (com.claudemod.entity.ClaudeSpawner.names().size() > 1 && lines() > 2) event("[session] You've written " + lines() + " lines in the last 5 minutes, all of you together " + com.claudemod.entity.ClaudeSpawner.all(g.getServer()).stream().filter(Mind::on).mapToInt(o -> of(o).lines()).sum() + ". People get every one of them over their game.", false);
    }
    /** When he wrote his lines of the last five minutes. (12-29: each of four heard no more than "Said." to a line of his, and they wrote 45 in that time.) */
    private final ArrayDeque<Integer> wrote = new ArrayDeque<>();
    private int lines() { wrote.removeIf(at -> at > g.tickCount || g.tickCount - at > 6000); return wrote.size(); }

    /** What his thinking has cost, counted in a file across runs: past the budget he isn't asked again. */
    public static final class Spend {
        static boolean said; /** A stage's: the hour is used up. */ public static boolean testOver;
        private static boolean told; private static double total = -1, hour; private static long since;
        private static Path file() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("claude-mind-spend.txt"); }
        /** The file: all he has spent, what of it this hour, when that hour began. */
        static synchronized double total() { if (total < 0) try { read(Files.exists(file()) ? Files.readString(file()) : "0"); } catch (Exception e) { throw new IllegalStateException("can't read " + file() + ": what he has spent isn't known", e); } return total; }
        private static void read(String s) { String[] w = s.trim().split("\\s+"); double t = Double.parseDouble(w[0]); hour = w.length > 2 ? Double.parseDouble(w[1]) : 0; since = w.length > 2 ? Long.parseLong(w[2]) : 0; total = t; }
        /** That file's text with this much more on it: an hour runs from its first cent, and a new one starts at nothing. */
        public static String more(String was, double usd, long now) {
            String[] w = was.trim().split("\\s+"); long from = w.length > 2 ? Long.parseLong(w[2]) : 0; boolean same = w.length > 2 && now - from < HOUR && now >= from;
            return String.format(Locale.ROOT, "%.6f %.6f %d", Double.parseDouble(w[0]) + usd, (same ? Double.parseDouble(w[1]) : 0) + usd, same ? from : now);
        }
        private static final long HOUR = 3_600_000;
        static double hour() { total(); return System.currentTimeMillis() - since < HOUR ? hour : 0; }
        private static boolean spentAll() { return Config.MIND_BUDGET.get() > 0 && total() >= Config.MIND_BUDGET.get(); }
        static boolean over() { return testHead != null ? testOver : spentAll() || Config.MIND_HOURLY.get() > 0 && hour() >= Config.MIND_HOURLY.get(); }
        /** Till when he isn't asked, for whoever speaks to him. */
        static String till() { return testHead == null && spentAll() ? "any more: all the money set aside for his thinking is spent (mindBudget in the config)" : "for another " + Math.max(1, (since + HOUR - System.currentTimeMillis() + 59_999) / 60_000) + " min: this hour's money for his thinking is spent (mindBudgetHour in the config)"; }
        /** Said to him once an hour, with a fifth of it left. */
        static String near() {
            double cap = Config.MIND_HOURLY.get(); if (testHead != null || cap <= 0) return null; if (hour() < 0.8 * cap) { told = false; return null; } if (told) return null; told = true;
            return String.format(Locale.ROOT, "[session] Your thinking has cost %.0f of this hour's %.0f cents. At %.0f you can't think, speak or start anything for the rest of the hour, %d min; your body stays where it is and only looks after itself.", hour * 100, cap * 100, cap * 100, (since + HOUR - System.currentTimeMillis()) / 60_000);
        }
        /** Prices a million tokens (2026-12): in, out, cache read; a write to the hour's cache is twice the input. */
        static synchronized double add(String model, JsonObject u) {
            long in = n(u, "input_tokens"), wr = n(u, "cache_creation_input_tokens"), rd = n(u, "cache_read_input_tokens"), out = n(u, "output_tokens");
            double[] p = model.contains("haiku") ? in + wr + rd > 100_000 ? new double[] {0.5, 2.5, 0.05} : new double[] {0.1, 0.5, 0.01} : model.contains("sonnet") ? new double[] {2, 10, 0.1} : new double[] {4, 20, 0.2};
            double usd = (in * p[0] + wr * 2 * p[0] + rd * p[2] + out * p[1]) / 1e6; total(); String now = more(total + " " + hour + " " + since, usd, System.currentTimeMillis()); read(now);
            try { Files.writeString(file(), now); } catch (java.io.IOException e) { ClaudeMod.LOGGER.warn("[Claude mind] couldn't write down what he spent: {}", e.toString()); }
            return usd;
        }
        private static long n(JsonObject u, String k) { return u.has(k) && !u.get(k).isJsonNull() ? u.get(k).getAsLong() : 0; }
    }
}
