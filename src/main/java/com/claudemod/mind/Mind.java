package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Clocks;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Whereabouts;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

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
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final String MORE = " If a message from a person follows that you have not answered and it needs a tool call, make that call now. Do not call wait in that response.";
    static final int WAIT_MAX = 600;

    /** One tool call of his. */
    static final class Call {
        final String id, name; final JsonObject in; Job job; boolean told; int at;
        Call(String id, String name, JsonObject in) { this.id = id; this.name = name; this.in = in; }
        String says() { return name + (in.size() == 0 ? "" : " " + in); }
    }

    ClaudeEntity g;
    private final JsonArray messages = new JsonArray();
    private final Map<String, Call> owed = new LinkedHashMap<>();            // his last answer's calls with no result yet
    private final Map<String, JsonObject> results = new LinkedHashMap<>();   // results to send
    private final List<String> news = new ArrayList<>();                     // lines to send after them
    private final ArrayDeque<Call> line = new ArrayDeque<>();                // calls waiting for his hands, in order
    private Call hands;                                                      // the call his hands are on
    private boolean wake, late, asking, person; private int retryAt = -1, fails, asks, gen;
    public UUID follow;
    private boolean packFull, /* his last answer was words alone: "Said." is no reason to ask him again */ spoke;
    /** The spots his looks named: seen. */
    public final it.unimi.dsi.fastutil.longs.LongOpenHashSet shown = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(); String window = "";
    private final List<String[]> heard = new ArrayList<>();                  // what people really said: {name, words}
    private final Map<String, Integer> warned = new HashMap<>(), told = new LinkedHashMap<>(); // (told: the game's lines, when each last came)
    private int aloneAt = -1;                                                // when the last other player left (-1: somebody is on)
    /** A line only the game or a person sends, in his own writing. */
    private static final java.util.regex.Pattern MADE_UP = java.util.regex.Pattern.compile("(?m)^\\s*(\\[[^\\]\\n]{2,40}] |\\S+(, [^:\\n]*)? says( to you)?: \")");
    private final Map<BlockPos, String> cooking = new LinkedHashMap<>();
    // the watch on the job in hand
    private Job watched; private int lastGain, nextSay; private final Set<Long> ground = new HashSet<>(); private final Map<Item, Integer> most = new HashMap<>(); private float foe;
    // the body, for its events
    private float hp = -1, hpFrom; private int hurtAt = -1, freeSince = -1; private String hurtBy = ""; private long dayTime = -1; private boolean freeSaid, begun;

    private Mind(ClaudeEntity g) { this.g = g; }

    /** The new head leads (the setting, with a key to ask with; or a stage's stand-in). */
    public static boolean leads() {
        if (testHead != null) return true;
        return "mind".equalsIgnoreCase(Config.HEAD.get()) && Config.ENABLE_LLM.get() && !Config.ANTHROPIC_API_KEY.get().isBlank();
    }
    public static boolean on(ClaudeEntity g) { return g != null && leads(); }
    public static Mind of(ClaudeEntity g) { if (g.mind == null) g.mind = new Mind(g); g.mind.g = g; return g.mind; }

    // ------------------------------------------------------------------ what he hears

    /** Someone said something in chat. Who and what, never what it means: that, and whether to answer, is his. */
    public static void heard(ServerPlayer from, String words, boolean directed) {
        for (ServerPlayer p : from.server.getPlayerList().getPlayers()) if (p instanceof ClaudeEntity c && c != from) {
            Mind m = of(c); String who = from.getGameProfile().getName();
            m.heard.add(new String[] {who, words}); if (m.heard.size() > 200) m.heard.remove(0);
            com.claudemod.entity.life.Perception.glance(c); String at = Tools.gaze(c, from); // (he turns to whoever speaks)
            m.person = true; m.event(who + (from == c.owner() ? ", who you're with," : "") + (at == null ? "" : (from == c.owner() ? " " : ", ") + "looking at " + at + ",") + " says" + (directed ? " to you" : "") + ": \"" + esc(words) + "\"", true);
            if (Spend.over()) from.sendSystemMessage(Component.literal(g(c) + " can't think or answer " + Spend.till() + ".").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }
    /** A line the game put in his chat or over his hotbar, word for word: read with the next thing sent, never a reason to ask him. Not his own, and not one that is still coming (a bar's changing numbers are the same line). */
    public void game(String text, boolean bar) {
        String s = text.replace('\n', ' ').trim(); if (s.startsWith("<" + g.getGameProfile().getName() + ">")) return;
        Integer was = told.put(bar ? s.replaceAll("\\d+", "#") : s, g.tickCount); if (told.size() > 200) told.remove(told.keySet().iterator().next());
        if (was == null || g.tickCount - was > 1200) event("[game] \"" + esc(s.length() > 600 ? s.substring(0, 600) + "..." : s) + "\"", false);
    }
    /** A line about the world or his body. wakes: he hears it now; else it rides along with the next thing sent. */
    public void event(String text, boolean wakes) {
        news.add(text); wake |= wakes;
        if (news.size() > 30) { int old = 0; while (old < news.size() && !news.get(old).startsWith("[game]")) old++; news.remove(old < news.size() ? old : 0); } // (the game's chatter goes before anyone's words)
        ClaudeMod.LOGGER.info("[Claude mind] event{}: {}", wakes ? "" : " (rides along)", text);
    }
    private static String g(ClaudeEntity c) { return c.getGameProfile().getName(); }
    static String esc(String s) { return s.replace('\n', ' ').replace("<", "&lt;").replace(">", "&gt;"); }
    /** Did that person really say that (the words he leans on for touching what is theirs)? */
    boolean said(String who, String words) {
        String w = plain(words); if (w.length() < 2) return false;
        return heard.stream().anyMatch(h -> (who == null || h[0].equalsIgnoreCase(who)) && (" " + plain(h[1]) + " ").contains(" " + w + " "));
    }
    private static String plain(String s) { return s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim(); }
    /** A risk is told once; the same call again within two minutes is his decision. */
    public boolean warned(String key) { Integer t = warned.put(key, g.tickCount); return t != null && g.tickCount - t < 2400; }
    /** His furnace is loaded and cooking: no job for a pair of hands. True: leave it, he hears when it's done. */
    public static boolean leaves(ClaudeEntity g, BlockPos at, AbstractFurnaceBlockEntity f) {
        if (!on(g)) return false; Mind m = of(g);
        if (m.cooking.putIfAbsent(at.immutable(), Tools.stack(f.getItem(0))) == null) Job.said(g, "loaded: " + Tools.stack(f.getItem(0)) + " in the furnace at " + Job.xyz(at) + ", " + Clocks.furnace(f, (ServerLevel) g.level()) + ". You'll hear when it's done; then take it out");
        return true;
    }

    // ------------------------------------------------------------------ each tick

    public void tick(ServerPlayer them) {
        if (!begun) { begun = true; ClaudeLife.interrupt(g, "your new head takes over", false); g.playerGoal = ""; g.commandActive = false; g.staying = false;
            event(Tools.arrival(g, them), false); } // (how things stand is no reason to speak: every restart had him greet and ask what's up)
        ClaudeLife.mindTick(g, them);
        body(them);
        if (hands != null && hands.job.ended < 0) { if (ClaudeLife.handsFree(g)) Job.close(g); else if (onlyCover()) { Job.said(g, "you're shut in, safe" + Tools.dawn(g) + ". Your body climbs out by itself when it's light"); Job.close(g); } } // (a night in cover is no job for a pair of hands)
        if (hands != null && hands.job.ended >= 0) end();
        while (hands == null && !line.isEmpty()) begin(line.poll());
        if (hands != null) headway(); else along();
        for (Call c : List.copyOf(owed.values())) if (c.name.equals("wait") && g.tickCount - c.at >= 20 * Math.min(WAIT_MAX, Tools.num(c.in, "timeout_seconds", WAIT_MAX)))
            answer(c, "No news. The wait ended after " + (g.tickCount - c.at) / 20 + " seconds.", null);
        send();
    }

    /** The other head takes over (the setting changed while he plays): his hands empty, this conversation over. */
    public void leave() { close(); stop(); g.mind = null; ClaudeMod.LOGGER.info("[Claude mind] his old head has him again (Mind.leave)"); }
    /** Nobody else is on and he has had his five minutes: he isn't asked till someone is back or something hurts him. His hands finish what they're on. */
    private boolean resting() { return aloneAt >= 0 && g.tickCount - aloneAt > ALONE; }
    private static final int ALONE = 20 * 300;

    /** Sat in his cover with nothing else left to do. */
    private boolean onlyCover() { var cover = g.coverTasks(); return g.holdingCover() && g.skillQueue.isEmpty() && g.tasks.stream().allMatch(t -> cover.stream().anyMatch(x -> x == t)); }

    /** Going along with someone: the near stretch is FollowGoal's, a longer one a walk to where he last knew them. */
    private void along() {
        if (follow == null || !line.isEmpty() || !ClaudeLife.handsFree(g) || g.tickCount % 10 != 4) return;
        ServerPlayer p = g.getServer().getPlayerList().getPlayer(follow); if (p == null || p.level() != g.level() || !Whereabouts.current(g, p) || g.distanceTo(p) <= 8) return;
        g.tasks.add(new Task.GoTo(ClaudeLife.groundUnder(g, p), 4));
    }

    /** His hands are off the last job: the call's result, what came of it and where that leaves him. */
    private void end() {
        Call c = hands; hands = null; Job j = c.job; g.commandActive = false; Job was = null;
        for (Job o : g.jobs) if (o != j && o.what.equals(j.what) && o.ended >= 0 && g.tickCount - o.ended < 20 * 600) was = o;
        String again = was != null && was.trouble() && j.trouble() ? " This is the same as last time, " + (g.tickCount - was.ended) / 20 + " s ago." : "";
        answer(c, "Job " + j.id + " " + String.join("; ", j.said.subList(Math.max(0, j.said.size() - 4), j.said.size())) + (j.said.isEmpty() ? "" : ". ") + "It is " + j.result + again + " " + Tools.you(g), null);
        freeSince = g.tickCount; freeSaid = false;
    }
    /** One call of his, its turn come. */
    private void begin(Call c) {
        String r;
        try { r = Tools.run(this, c); }
        catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude mind] {} threw", c.says(), e); r = "failed: the tool broke (" + e.getClass().getSimpleName() + "). That's a fault in it, not in what you asked."; }
        if (r != null) { answer(c, r, r.startsWith("failed") ? "failed" : null); return; }
        hands = c; watched = null;
    }
    private void answer(Call c, String text, String status) {
        JsonObject b = new JsonObject(); b.addProperty("type", "tool_result"); b.addProperty("tool_use_id", c.id); b.addProperty("content", esc(text)); if (status != null) b.addProperty("status", status);
        results.put(c.id, b); owed.remove(c.id); if (c.told && !"running".equals(status)) { wake = true; late = true; }
        ClaudeMod.LOGGER.info("[Claude mind] {} -> {}{}", c.says(), status == null ? "" : "(" + status + ") ", text.replace("\n", " // "));
    }
    /** `stop`: his hands empty at once, every call before it over. */
    String stop() {
        String was = hands == null ? line.isEmpty() ? null : "nothing yet" : hands.job.what;
        ClaudeLife.interrupt(g, "you stopped it", false); follow = null; List<Call> off = new ArrayList<>(line); line.clear();
        if (hands != null) end();
        for (Call c : off) answer(c, "You stopped it before it began.", "failed");
        return was == null ? "Your hands were free already." : "Stopped: " + was + "." + (g.holdingCover() ? " You're still shut in your cover." : "");
    }
    /** Nothing on his mind: no answer awaited, no call open, nothing to send. */
    public boolean quiet() { return !asking && retryAt < 0 && hands == null && line.isEmpty() && owed.isEmpty() && (results.isEmpty() || spoke) && !wake; }
    public int asks() { return asks; }
    public JsonArray toolList() { return Tools.schemas(); }
    /** Done with this conversation: an answer still on its way is dropped. */
    public void close() { gen++; }
    public static double spent() { return Spend.total(); }

    // ------------------------------------------------------------------ what wakes him by itself

    private int reflexAt = -999;
    private void body(ServerPlayer them) {
        float now = g.getHealth(); int t = g.tickCount;
        if (g.justRespawned) { g.justRespawned = false; hp = now; hurtAt = -1; event("[body] You died" + Tools.death(g) + " and came back. " + Tools.you(g), true); }
        if (hp >= 0 && now < hp - 0.01f) { if (hurtAt < 0) hpFrom = hp; hurtAt = t; var src = g.getLastDamageSource(); hurtBy = src == null ? "something" : src.getEntity() != null ? "a " + src.getEntity().getType().getDescription().getString().toLowerCase(Locale.ROOT) : src.getMsgId(); }
        hp = now;
        if (hurtAt >= 0 && t - hurtAt > 60 && now > 0) { if (hpFrom - now >= 6 || now <= 8 && hpFrom - now >= 2) event("[body] You were hurt by " + hurtBy + ": " + (int) Math.ceil(hpFrom) + " -> " + (int) Math.ceil(now) + " health. " + Tools.you(g), true); hurtAt = -1; }
        var step = Job.step(g); boolean cover = (g.buildingCover() || g.holdingCover()) && (step == null || !step.skill().equals("shelter")), back = g.currentTask instanceof Task.Flee; // (a reflex took his hands: he hears it as it starts, and what set it off)
        if ((cover || back) && t - reflexAt > 300) { reflexAt = t; event("[body] A reflex has your body: it's " + (cover ? "walling you in" : "backing off") + Tools.after(g) + ". Your job waits for it. " + Tools.you(g), true); }
        if (hurtAt == t && resting()) aloneAt = t - ALONE + 20 * 60; // (a minute to deal with it)
        if (t % 20 != 5) return;
        if (Config.MIND_ALONE.get() || g.getServer().getPlayerList().getPlayers().stream().anyMatch(p -> !(p instanceof ClaudeEntity))) aloneAt = -1;
        else if (aloneAt < 0) { aloneAt = t; event("[session] Nobody else is on now. In " + ALONE / 1200 + " minutes you rest till someone is back: you can't think or act then, and your body stays where it is.", true); }
        boolean full = g.getInventory().getFreeSlot() < 0; if (full && !packFull && hands != null) event("[body] Your pack is full.", true); packFull = full;
        ServerLevel level = (ServerLevel) g.level();
        if (!level.dimensionType().hasFixedTime()) { long d = level.getDayTime() % 24000;
            if (dayTime >= 0) { if (dayTime < 10742 && d >= 10742 && d < 12542) event("[world] The sun is going down: dark in " + (12542 - d) / 20 + " s.", true);
                if (dayTime > 12542 && d < 12000) event("[world] It's morning.", true); }
            dayTime = d; }
        for (var it = cooking.entrySet().iterator(); it.hasNext(); ) { var e = it.next(); if (!level.isLoaded(e.getKey())) continue;
            if (!(level.getBlockEntity(e.getKey()) instanceof AbstractFurnaceBlockEntity f)) { it.remove(); continue; }
            boolean lit = level.getBlockState(e.getKey()).getValue(net.minecraft.world.level.block.AbstractFurnaceBlock.LIT);
            if (f.getItem(0).isEmpty() || !lit && f.getItem(1).isEmpty()) { it.remove(); event("[world] The furnace at " + Job.xyz(e.getKey()) + " is done with your " + e.getValue() + ": " + (f.getItem(2).isEmpty() ? "nothing in it" : Tools.stack(f.getItem(2)) + " in it") + (f.getItem(0).isEmpty() ? "." : ", and it's out of fuel with " + Tools.stack(f.getItem(0)) + " still raw."), true); } }
        if (hands != null || !line.isEmpty() || asking || !owed.isEmpty() || g.isSleeping() || g.holdingCover() || follow != null) { freeSince = -1; return; }
        if (freeSince < 0) freeSince = t; else if (!freeSaid && t - freeSince > 1200) { freeSaid = true; event("[body] Your hands have been free for a minute. " + Tools.you(g), true); }
    }

    /**
     * A job that isn't getting anywhere, told as a fact: his hands carry on until he says otherwise. Headway is new ground under him, more of something in
     * his pack than this job ever had, a part of it done that wasn't done before, or the one he fights losing health. Digging the same block again,
     * picking up what he just threw and walking up and down the same shaft are none of these.
     */
    private void headway() {
        Job j = hands.job; int t = g.tickCount;
        if (j != watched) { watched = j; ground.clear(); most.clear(); foe = Float.MAX_VALUE; lastGain = t; nextSay = 600; }
        if (t % 10 != 0) return;
        boolean gain = ground.add(BlockPos.asLong(g.getBlockX() >> 2, g.getBlockY() >> 2, g.getBlockZ() >> 2)) | j.fresh();
        for (var e : Job.pack(g).entrySet()) if (e.getValue() > most.getOrDefault(e.getKey(), 0)) { gain |= t > j.began + 10; most.put(e.getKey(), e.getValue()); }
        if (g.currentTask instanceof Task.Attack a && ((ServerLevel) g.level()).getEntity(a.target()) instanceof net.minecraft.world.entity.LivingEntity e && e.getHealth() < foe) { foe = e.getHealth(); gain = true; }
        if (gain || g.isSleeping() || g.holdingCover()) { lastGain = t; nextSay = 600; j.lines.clear(); }
        String twice = j.twice(), why = twice != null ? twice : t - lastGain >= nextSay ? "no new ground and nothing gained for " + (t - lastGain) / 20 + " s" : j.price > 0 && !j.lateSaid && t - j.began > 40 * j.price + 300 ? "it has run " + (t - j.began) / 20 + " s, and looked like " + Math.max(1, (int) j.price) + " s when it began" : null;
        if (why == null) return;
        if (twice == null) { if (t - lastGain >= nextSay) nextSay *= 2; else j.lateSaid = true; }
        event("[body] Job " + j.id + " (" + j.what + ") isn't getting on: " + why + ". Right now: " + (g.currentTask == null && g.tasks.peek() != null ? "about to begin " + Job.say(g, g.tasks.peek()) : Job.say(g, g.currentTask)) + "." + j.sofar() + " It goes on unless you stop it. " + Tools.you(g), true);
    }

    // ------------------------------------------------------------------ the conversation

    private void send() {
        if (asking || g.tickCount < retryAt) return;
        boolean again = retryAt >= 0;
        boolean waited = !owed.isEmpty() && hands == null && line.isEmpty() && owed.values().stream().allMatch(c -> c.name.equals("wait")); if (waited) late = true; // (what he waited for is done)
        if (!again && !wake && (!owed.isEmpty() && !waited || results.isEmpty() || spoke)) return; // (his answer's calls still at work are held open; nothing new to say otherwise)
        if (resting()) return;
        if (Spend.over()) { if (!Spend.said) { Spend.said = true; ClaudeMod.LOGGER.warn("[Claude mind] {} USD spent, {} of it this hour: he isn't asked {}", Spend.total(), Spend.hour(), Spend.till()); } return; }
        Spend.said = false;
        retryAt = -1; spoke = false;
        boolean alone = late && person && Config.MIND_MODEL.get().contains("haiku"); // (it passes over a late result more often with a person's words in the same message)
        for (Call c : List.copyOf(owed.values())) {
            if (c.name.equals("wait")) answer(c, (late ? "A result arrived." : "No news. The wait ended after " + (g.tickCount - c.at) / 20 + " seconds.") + (person && !alone && (hands != null || !line.isEmpty()) ? MORE : ""), null);
            else { answer(c, c == hands ? "Job " + c.job.id + " is still running, " + (g.tickCount - c.job.began) / 20 + " s so far." + c.job.sofar() : "Not begun yet: it waits for your hands behind " + ahead(c) + ". `stop` first if it can't wait.", "running"); c.told = true; }
        }
        JsonArray add = new JsonArray(); results.values().forEach(add::add); results.clear(); late = false;
        if (!alone) { for (String n : news) { JsonObject b = new JsonObject(); b.addProperty("type", "text"); b.addProperty("text", n); add.add(b); } news.clear(); person = false; }
        wake = alone;
        merge(add);
        if (messages.isEmpty()) return;
        asking = true; asks++; int mine = ++gen; long t0 = System.nanoTime(); JsonObject body = body(); var server = g.getServer();
        ClaudeMod.LOGGER.info("[Claude mind] ask {} ({} messages)", asks, messages.size());
        ask(body).whenComplete((r, err) -> { if (server.isStopped() || !server.isRunning()) { ClaudeMod.LOGGER.info("[Claude mind] an answer came after the server stopped: dropped"); return; }
            server.execute(() -> { if (mine == gen) got(r, err, (System.nanoTime() - t0) / 1e9); }); });
    }
    private String ahead(Call c) { Call b = hands; for (Call x : line) { if (x == c) break; b = x; } return b == null ? "what your body is doing" : b.job != null ? "job " + b.job.id + " (" + b.job.what + ", " + (g.tickCount - b.job.began) / 20 + " s so far)" : b.says(); }

    /** The next message: a new one after his answer; into the last one when that has had none (a failed or an empty response). */
    private void merge(JsonArray add) {
        JsonObject last = messages.isEmpty() ? null : messages.get(messages.size() - 1).getAsJsonObject();
        if (last == null || !last.get("role").getAsString().equals("user")) { if (add.isEmpty()) return; JsonObject m = new JsonObject(); m.addProperty("role", "user"); m.add("content", add); messages.add(m); return; }
        JsonArray res = new JsonArray(), txt = new JsonArray(); Map<String, JsonObject> byId = new LinkedHashMap<>();
        for (JsonArray a : List.of(last.getAsJsonArray("content"), add)) for (JsonElement e : a) { JsonObject b = e.getAsJsonObject(); if (b.has("tool_use_id")) byId.put(b.get("tool_use_id").getAsString(), b); else txt.add(b); }
        byId.values().forEach(res::add); res.addAll(txt); last.add("content", res);
    }

    private JsonObject body() {
        JsonObject b = new JsonObject(); b.addProperty("model", Config.MIND_MODEL.get()); b.addProperty("max_tokens", 16000);
        JsonObject hour = new JsonObject(); hour.addProperty("type", "ephemeral"); hour.addProperty("ttl", "1h"); b.add("cache_control", hour);
        JsonObject sys = new JsonObject(); sys.addProperty("type", "text"); sys.addProperty("text", Tools.system()); sys.add("cache_control", hour.deepCopy()); JsonArray s = new JsonArray(); s.add(sys); b.add("system", s);
        JsonObject th = new JsonObject(); th.addProperty("type", "adaptive"); th.addProperty("display", "summarized"); b.add("thinking", th);
        JsonObject oc = new JsonObject(); oc.addProperty("effort", Config.MIND_EFFORT.get()); b.add("output_config", oc);
        b.add("tools", Tools.schemas()); b.add("messages", messages.deepCopy());
        return b;
    }

    private static CompletableFuture<JsonObject> ask(JsonObject body) {
        if (testHead != null) try { return CompletableFuture.completedFuture(testHead.apply(body)); } catch (RuntimeException e) { return CompletableFuture.failedFuture(e); }
        HttpRequest rq = HttpRequest.newBuilder(URI.create("https://api.anthropic.com/v1/messages")).timeout(Duration.ofSeconds(120)).header("x-api-key", Config.ANTHROPIC_API_KEY.get())
                .header("anthropic-version", "2026-10-21").header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)).build();
        return HTTP.sendAsync(rq, HttpResponse.BodyHandlers.ofString()).thenApply(r -> {
            if (r.statusCode() != 200) throw new Refused(r.statusCode(), r.body().length() > 600 ? r.body().substring(0, 600) : r.body(), r.headers().firstValue("retry-after").orElse(""));
            return JsonParser.parseString(r.body()).getAsJsonObject(); });
    }
    private static final class Refused extends RuntimeException { final int code; final String after; Refused(int code, String body, String after) { super(code + ": " + body); this.code = code; this.after = after; } }

    /** His answer. */
    private void got(JsonObject r, Throwable err, double secs) {
        asking = false;
        if (err != null) { Throwable c = err.getCause() != null ? err.getCause() : err; fails++; int wait = 5 * (1 << Math.min(fails, 6));
            if (c instanceof Refused f) { if (f.code == 400) { ClaudeMod.LOGGER.warn("[Claude mind] the request was refused, a fresh conversation from the next thing he hears: {}", f.getMessage()); fresh(); return; }
                try { wait = Math.max(1, Integer.parseInt(f.after.trim())); } catch (NumberFormatException e) { /* no retry-after */ } }
            retryAt = g.tickCount + 20 * wait; ClaudeMod.LOGGER.warn("[Claude mind] no answer ({}): again in {} s", c.getMessage(), wait); return; }
        String stop = r.has("stop_reason") && !r.get("stop_reason").isJsonNull() ? r.get("stop_reason").getAsString() : "end_turn"; double usd = r.has("usage") ? Spend.add(Config.MIND_MODEL.get(), r.getAsJsonObject("usage")) : 0;
        JsonArray content = r.getAsJsonArray("content"); List<Call> calls = new ArrayList<>(); StringBuilder text = new StringBuilder(), thought = new StringBuilder();
        for (JsonElement e : content) { JsonObject b = e.getAsJsonObject(); switch (b.get("type").getAsString()) {
            case "tool_use" -> calls.add(new Call(b.get("id").getAsString(), b.get("name").getAsString(), b.getAsJsonObject("input")));
            case "text" -> text.append(b.get("text").getAsString()); case "thinking" -> thought.append(b.get("thinking").getAsString()); default -> { } } }
        ClaudeMod.LOGGER.info("[Claude mind] answer {} in {} s ({}{}): {}{}{}", asks, String.format(Locale.ROOT, "%.1f", secs), stop, usd == 0 ? "" : String.format(Locale.ROOT, ", %.4f USD, %.3f in all; %s", usd, Spend.total(), r.get("usage")),
                calls.isEmpty() ? "no call" : String.join(" | ", calls.stream().map(Call::says).toList()), text.isEmpty() ? "" : " | wrote: " + text, thought.isEmpty() ? "" : " | thought: " + thought);
        if (!stop.equals("tool_use") && !stop.equals("end_turn")) { // cut off, refused, not to its schema: left out of the conversation, none of its calls run; asked again unless it was a refusal
            if (!stop.equals("refusal") && ++fails <= 3) retryAt = g.tickCount + 20; else ClaudeMod.LOGGER.warn("[Claude mind] left at that ({}): he goes on from the next thing he hears", stop); return; }
        if (calls.isEmpty() && MADE_UP.matcher(text).find()) { // 13 times in 179 answers of Opus, 12-21: "[world] test-mock-player broke grass_block", which nobody did; kept, he would believe it later
            ClaudeMod.LOGGER.warn("[Claude mind] he wrote a line only the game or a person sends: left out of the conversation"); if (++fails <= 2) retryAt = g.tickCount + 20; return; }
        String near = Spend.near(); if (near != null) event(near, false);
        fails = 0;
        if (content.isEmpty()) return; // (nothing to add: the next message goes into the last one)
        JsonObject m = new JsonObject(); m.addProperty("role", "assistant"); m.add("content", content); messages.add(m);
        if (!stop.equals("tool_use")) return;
        boolean blocked = false;
        for (Call c : calls) owed.put(c.id, c); spoke = calls.stream().allMatch(c -> c.name.equals("say"));
        for (Call c : calls) {
            c.at = g.tickCount;
            if (c.name.equals("stop")) { answer(c, stop(), null); blocked = false; }
            else if (c.name.equals("wait")) continue;
            else if (blocked || Tools.hands(c.name) && (hands != null || !line.isEmpty())) { if (!blocked) wake = true; line.add(c); blocked = true; } // (behind an older job: told so at once)
            else { begin(c); blocked = hands == c; }
        }
        // (a wait beside a call that came straight back isn't held: the message would hold that result up. "Said." is no news, and a call his hands are on has none yet)
        boolean idle = hands == null && line.isEmpty(), news = calls.stream().anyMatch(x -> results.containsKey(x.id) && !x.name.equals("say"));
        for (Call c : calls) if (c.name.equals("wait") && (idle || news)) answer(c, idle ? "No call is running." : "No news. The wait ended after 0 seconds.", null);
    }
    /** The conversation can't go on: a new one, his hands and what he was told still there. */
    private void fresh() {
        while (!messages.isEmpty()) messages.remove(0); owed.clear(); results.clear(); wake = false; late = false; line.clear();
        if (hands != null) { ClaudeLife.interrupt(g, "his conversation was lost", false); hands = null; } g.commandActive = false;
        news.add(0, "[session] Your conversation up to here was lost; this is a new one. " + Tools.arrival(g, g.owner())); gen++;
    }

    /** A line of his in chat, as a player's: everyone on the server reads it. */
    void speak(String text) {
        String s = text.replace('\n', ' ').trim();
        while (!s.isEmpty()) { int cut = s.length() <= 256 ? s.length() : s.lastIndexOf(' ', 256) > 0 ? s.lastIndexOf(' ', 256) : 256; String one = s.substring(0, cut); s = s.substring(cut).trim();
            g.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Claude> " + one), false); com.claudemod.director.ClaudeChat.lastSaid = one;
            ClaudeMod.LOGGER.info("[Claude -> all] \"{}\"  <- his mind", one); }
    }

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
