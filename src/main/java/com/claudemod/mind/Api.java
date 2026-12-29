package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.director.ClaudeLife;
import com.claudemod.mind.Mind.Call;
import com.claudemod.mind.Mind.Spend;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** His mind over the API: one conversation, append-only, one request at a time. It dies with the server. */
final class Api implements Mind.Talk {
    private final Mind m;
    private final JsonArray messages = new JsonArray();
    private final Map<String, JsonObject> results = new LinkedHashMap<>();   // results to send
    private boolean asking, /* his last answer was words alone: "Said." is no reason to ask him again */ spoke; private int retryAt = -1, fails, asks, gen; private String away;
    Api(Mind m) { this.m = m; }

    @Override public void answer(Call c, String text, String status) {
        JsonObject b = new JsonObject(); b.addProperty("type", "tool_result"); b.addProperty("tool_use_id", c.id); b.addProperty("content", Mind.esc(text)); if (status != null) b.addProperty("status", status);
        results.put(c.id, b); if (c.told && !"running".equals(status) && !m.rides(c)) { m.wake = true; m.late = true; }
    }
    private int read;
    @Override public int read(Call c) { return read; }
    @Override public boolean hears() { return !asking; }
    @Override public boolean busy() { return asking || !pausing(); }
    @Override public boolean quiet() { return !asking && retryAt < 0 && pausing() && (results.isEmpty() || spoke); }
    private boolean pausing() { return m.owed.values().stream().allMatch(c -> c.name.equals("wait")); }
    @Override public String gone() { return Spend.over() ? Spend.till() : away != null ? "now: " + away + (retryAt < 0 ? "" : ". He tries again in " + Math.max(1, (retryAt - m.g.tickCount) / 20) + " s") : null; }
    /** Done with this conversation: an answer still on its way is dropped. */
    @Override public void close() { gen++; }
    @Override public int asks() { return asks; }

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final String MORE = " If a message from a person follows that you have not answered and it needs a tool call, make that call now. Do not call wait in that response.";
    /** A line only the game or a person sends, in his own writing. */
    private static final java.util.regex.Pattern MADE_UP = java.util.regex.Pattern.compile("(?m)^\\s*(\\[[^\\]\\n]{2,40}] |\\S+(, [^:\\n]*)? says( to you)?: \")");
    @Override public void tick() {
        if (asking || m.g.tickCount < retryAt) return;
        boolean again = retryAt >= 0;
        boolean waited = !m.owed.isEmpty() && m.owed.values().stream().allMatch(c -> c.name.equals("wait") ? m.over(c) : c.behind != null && Tools.head(c.name)); if (waited) m.late = true; // (what he waited for is done)
        if (!again && !m.wake && !waited && (!m.owed.isEmpty() || results.isEmpty() || spoke)) return; // (his answer's calls still at work are held open; nothing new to say otherwise)
        if (m.resting()) return;
        if (Spend.over()) { if (!Spend.said) { Spend.said = true; ClaudeMod.LOGGER.warn("[Claude mind] {} USD spent, {} of it this hour: he isn't asked {}", Spend.total(), Spend.hour(), Spend.till()); } return; }
        Spend.said = false;
        retryAt = -1; spoke = false;
        boolean alone = m.late && m.person && Config.MIND_MODEL.get().contains("haiku"); // (it passes over a late result more often with a person's words in the same message)
        m.cut(); for (Call c : List.copyOf(m.owed.values())) {
            if (c.name.equals("wait")) m.answer(c, (m.late ? "A result arrived." : "No news. The wait ended after " + (m.g.tickCount - c.at) / 20 + " seconds.") + (m.person && !alone && (m.hands != null || !m.line.isEmpty()) ? MORE : ""), null);
            else m.running(c);
        }
        JsonArray add = new JsonArray(); results.values().forEach(add::add); results.clear(); m.late = false; m.unheard = false;
        if (!alone) { for (String n : m.news) { JsonObject b = new JsonObject(); b.addProperty("type", "text"); b.addProperty("text", n); add.add(b); } m.news.clear(); m.person = false; m.died = false; read = m.g.tickCount; }
        m.wake = alone; if (!add.isEmpty()) { JsonObject b = new JsonObject(); b.addProperty("type", "text"); b.addProperty("text", Tools.clock(m.g)); add.add(b); }
        merge(add);
        if (messages.isEmpty()) return;
        asks++; long t0 = System.nanoTime(); ClaudeMod.LOGGER.info("[Claude mind] ask {} ({} messages)", asks, messages.size());
        send(body(), (r, err) -> got(r, err, (System.nanoTime() - t0) / 1e9));
    }
    private void send(JsonObject body, java.util.function.BiConsumer<JsonObject, Throwable> then) {
        asking = true; int mine = ++gen; var server = m.g.getServer();
        ask(body).whenComplete((r, err) -> { if (server.isStopped() || !server.isRunning()) { ClaudeMod.LOGGER.info("[Claude mind] an answer came after the server stopped: dropped"); return; }
            server.execute(() -> { if (mine == gen) { asking = false; then.accept(r, err); } }); });
    }

    /** The next message: a new one after his answer; into the last one when that has had none (a failed or an empty response). */
    private void merge(JsonArray add) {
        JsonObject last = messages.isEmpty() ? null : messages.get(messages.size() - 1).getAsJsonObject();
        if (last == null || !last.get("role").getAsString().equals("user")) { if (add.isEmpty()) return; JsonObject u = new JsonObject(); u.addProperty("role", "user"); u.add("content", add); messages.add(u); return; }
        JsonArray res = new JsonArray(), txt = new JsonArray(); Map<String, JsonObject> byId = new LinkedHashMap<>();
        for (JsonArray a : List.of(last.getAsJsonArray("content"), add)) for (JsonElement e : a) { JsonObject b = e.getAsJsonObject(); if (b.has("tool_use_id")) byId.put(b.get("tool_use_id").getAsString(), b); else txt.add(b); }
        byId.values().forEach(res::add); res.addAll(txt); last.add("content", res);
    }

    private JsonObject body() {
        JsonObject b = new JsonObject(); b.addProperty("model", Config.MIND_MODEL.get()); b.addProperty("max_tokens", 16000);
        JsonObject hour = new JsonObject(); hour.addProperty("type", "ephemeral"); hour.addProperty("ttl", "1h"); b.add("cache_control", hour);
        JsonObject sys = new JsonObject(); sys.addProperty("type", "text"); sys.addProperty("text", Tools.system(m.g.getGameProfile().getName())); sys.add("cache_control", hour.deepCopy()); JsonArray s = new JsonArray(); s.add(sys); b.add("system", s);
        JsonObject th = new JsonObject(); th.addProperty("type", "adaptive"); th.addProperty("display", "summarized"); b.add("thinking", th);
        JsonObject oc = new JsonObject(); oc.addProperty("effort", Config.MIND_EFFORT.get()); b.add("output_config", oc);
        b.add("tools", Tools.schemas()); b.add("messages", messages.deepCopy());
        return b;
    }

    private static CompletableFuture<JsonObject> ask(JsonObject body) {
        if (Mind.testHead != null) try { JsonObject r = Mind.testHead.apply(body); if (r.has("refused")) throw new Refused(r.get("refused").getAsInt(), "a stage's", ""); return Mind.testLate == null ? CompletableFuture.completedFuture(r) : Mind.testLate.thenApply(v -> r); } catch (RuntimeException e) { return CompletableFuture.failedFuture(e); }
        HttpRequest rq = HttpRequest.newBuilder(URI.create("https://api.anthropic.com/v1/messages")).timeout(Duration.ofSeconds(120)).header("x-api-key", Config.ANTHROPIC_API_KEY.get())
                .header("anthropic-version", "2026-10-21").header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)).build();
        return HTTP.sendAsync(rq, HttpResponse.BodyHandlers.ofString()).thenApply(r -> {
            if (r.statusCode() != 200) throw new Refused(r.statusCode(), r.body().length() > 600 ? r.body().substring(0, 600) : r.body(), r.headers().firstValue("retry-after").orElse(""));
            return JsonParser.parseString(r.body()).getAsJsonObject(); });
    }
    private static final class Refused extends RuntimeException { final int code; final String after; Refused(int code, String body, String after) { super(code + ": " + body); this.code = code; this.after = after; } }

    /** His answer. */
    private void got(JsonObject r, Throwable err, double secs) {
        if (err != null) { Throwable c = err.getCause() != null ? err.getCause() : err; if (c instanceof Refused f && f.code == 400 && messages.size() > 1) which(f); else later(c); return; }
        away = null;
        String stop = r.has("stop_reason") && !r.get("stop_reason").isJsonNull() ? r.get("stop_reason").getAsString() : "end_turn"; double usd = r.has("usage") ? Spend.add(Config.MIND_MODEL.get(), r.getAsJsonObject("usage")) : 0;
        JsonArray content = r.getAsJsonArray("content"); List<Call> calls = new ArrayList<>(); StringBuilder text = new StringBuilder(), thought = new StringBuilder();
        for (JsonElement e : content) { JsonObject b = e.getAsJsonObject(); switch (b.get("type").getAsString()) {
            case "tool_use" -> calls.add(new Call(b.get("id").getAsString(), b.get("name").getAsString(), b.getAsJsonObject("input")));
            case "text" -> text.append(b.get("text").getAsString()); case "thinking" -> thought.append(b.get("thinking").getAsString()); default -> { } } }
        ClaudeMod.LOGGER.info("[Claude mind] answer {} in {} s ({}{}): {}{}{}", asks, String.format(Locale.ROOT, "%.1f", secs), stop, usd == 0 ? "" : String.format(Locale.ROOT, ", %.4f USD, %.3f in all; %s", usd, Spend.total(), r.get("usage")),
                calls.isEmpty() ? "no call" : String.join(" | ", calls.stream().map(Call::says).toList()), text.isEmpty() ? "" : " | wrote: " + text, thought.isEmpty() ? "" : " | thought: " + thought);
        if (!stop.equals("tool_use") && !stop.equals("end_turn")) { // cut off, refused, not to its schema: left out of the conversation, none of its calls run; asked again unless it was a refusal
            if (!stop.equals("refusal") && ++fails <= 3) retryAt = m.g.tickCount + 20; else ClaudeMod.LOGGER.warn("[Claude mind] left at that ({}): he goes on from the next thing he hears", stop); return; }
        if (calls.isEmpty() && MADE_UP.matcher(text).find()) { // 13 times in 179 answers of Opus, 12-21: "[world] test-mock-player broke grass_block", which nobody did; kept, he would believe it later
            ClaudeMod.LOGGER.warn("[Claude mind] he wrote a line only the game or a person sends: left out of the conversation"); if (++fails <= 2) retryAt = m.g.tickCount + 20; return; }
        String near = Spend.near(); if (near != null) m.event(near, false);
        fails = 0;
        if (content.isEmpty()) return; // (nothing to add: the next message goes into the last one)
        JsonObject a = new JsonObject(); a.addProperty("role", "assistant"); a.add("content", content); messages.add(a);
        if (!stop.equals("tool_use")) return;
        boolean blocked = false, ahead = false; Call pause = null; m.bad = null;
        for (Call c : calls) m.owed.put(c.id, c); spoke = calls.stream().allMatch(Tools::words);
        for (Call c : calls) {
            m.came(c); if (m.now(c)) blocked = false;
            if (c.name.equals("stop")) { m.stop(c); blocked = false; }
            else if (c.name.equals("wait")) { c.after = ahead; if (pause == null && c.in.has("timeout_seconds")) pause = c; continue; }
            else if (m.bad != null && c.name.equals("say")) m.unsaid(c);
            else if (m.died && Tools.hands(c.name)) m.tooLate(c);
            else if (pause != null) { c.behind = pause; m.line.add(c); }
            else if (blocked || Tools.hands(m, c) && (m.hands != null || !m.line.isEmpty())) { if (!blocked && !m.nearly()) m.wake = true; m.line.add(c); blocked = true; } // (behind an older job: told so at once, unless he knows it's about to end)
            else { if (!m.begin(c)) m.fall(c); blocked = m.hands == c; }
            ahead |= !c.name.equals("say");
        }
        // (a wait without a time beside calls that all came straight back isn't held: the message would hold those results up. "Said." is no news, and with one still open it's held anyway)
        boolean quick = pausing() && calls.stream().anyMatch(x -> results.containsKey(x.id) && !x.name.equals("say"));
        if (quick) for (Call c : calls) if (c.name.equals("wait") && !c.in.has("timeout_seconds")) m.answer(c, "No news. The wait ended after 0 seconds.", null);
    }
    /** Not now: again in a while, with everything kept. Longer than ten seconds, and whoever speaks to him is told. */
    private void later(Throwable c) {
        fails++; int wait = 5 * (1 << Math.min(fails, 6)); if (c instanceof Refused f) try { wait = Math.max(1, Integer.parseInt(f.after.trim())); } catch (NumberFormatException e) { /* no retry-after */ }
        away = wait < 10 ? null : c instanceof Refused f ? "the API turned him away (" + f.code + ")" : "the API doesn't answer"; retryAt = m.g.tickCount + 20 * wait; ClaudeMod.LOGGER.warn("[Claude mind] no answer ({}): again in {} s", c.getMessage(), wait);
    }
    /** Turned away with a 400. Is it this conversation, or everything (a spend limit reached is a 400 too)? The same request with one word in its place tells. */
    private void which(Refused why) {
        JsonObject b = body(), u = new JsonObject(); u.addProperty("role", "user"); u.addProperty("content", "-"); JsonArray one = new JsonArray(); one.add(u); b.add("messages", one); b.addProperty("max_tokens", 16);
        send(b, (r, err) -> { if (err != null) { later(why); return; } if (r.has("usage")) Spend.add(Config.MIND_MODEL.get(), r.getAsJsonObject("usage"));
            ClaudeMod.LOGGER.warn("[Claude mind] this conversation was refused, and only it: a new one ({})", why.getMessage()); fresh(); });
    }
    /** The conversation can't go on: a new one. His hands go on, and what he was last told and never answered is told again. */
    private void fresh() {
        List<String> last = new ArrayList<>(); JsonObject u = messages.get(messages.size() - 1).getAsJsonObject();
        if (u.get("role").getAsString().equals("user")) for (JsonElement e : u.getAsJsonArray("content")) { JsonObject b = e.getAsJsonObject(); if (b.has("text")) last.add(b.get("text").getAsString()); else if (!b.has("status") && !b.get("content").getAsString().equals("Said.")) last.add("[body] " + b.get("content").getAsString()); }
        while (!messages.isEmpty()) messages.remove(0); results.clear(); spoke = false; m.news.addAll(0, last); m.anew("Your conversation up to here was lost; this is a new one."); m.wake = true; m.late = false; gen++;
    }
}
