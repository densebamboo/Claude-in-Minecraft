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
    private boolean asking, /* his last answer was words alone: "Said." is no reason to ask him again */ spoke; private int retryAt = -1, fails, asks, gen;
    Api(Mind m) { this.m = m; }

    @Override public void answer(Call c, String text, String status) {
        JsonObject b = new JsonObject(); b.addProperty("type", "tool_result"); b.addProperty("tool_use_id", c.id); b.addProperty("content", Mind.esc(text)); if (status != null) b.addProperty("status", status);
        results.put(c.id, b); if (c.told && !"running".equals(status)) { m.wake = true; m.late = true; }
    }
    @Override public boolean busy() { return asking || !m.owed.isEmpty(); }
    @Override public boolean quiet() { return !asking && retryAt < 0 && m.owed.isEmpty() && (results.isEmpty() || spoke); }
    @Override public String gone() { return Spend.over() ? Spend.till() : null; }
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
        boolean waited = !m.owed.isEmpty() && m.hands == null && m.line.isEmpty() && m.owed.values().stream().allMatch(c -> c.name.equals("wait")); if (waited) m.late = true; // (what he waited for is done)
        if (!again && !m.wake && (!m.owed.isEmpty() && !waited || results.isEmpty() || spoke)) return; // (his answer's calls still at work are held open; nothing new to say otherwise)
        if (m.resting()) return;
        if (Spend.over()) { if (!Spend.said) { Spend.said = true; ClaudeMod.LOGGER.warn("[Claude mind] {} USD spent, {} of it this hour: he isn't asked {}", Spend.total(), Spend.hour(), Spend.till()); } return; }
        Spend.said = false;
        retryAt = -1; spoke = false;
        boolean alone = m.late && m.person && Config.MIND_MODEL.get().contains("haiku"); // (it passes over a late result more often with a person's words in the same message)
        for (Call c : List.copyOf(m.owed.values())) {
            if (c.name.equals("wait")) m.answer(c, (m.late ? "A result arrived." : "No news. The wait ended after " + (m.g.tickCount - c.at) / 20 + " seconds.") + (m.person && !alone && (m.hands != null || !m.line.isEmpty()) ? MORE : ""), null);
            else m.running(c);
        }
        JsonArray add = new JsonArray(); results.values().forEach(add::add); results.clear(); m.late = false;
        if (!alone) { for (String n : m.news) { JsonObject b = new JsonObject(); b.addProperty("type", "text"); b.addProperty("text", n); add.add(b); } m.news.clear(); m.person = false; }
        m.wake = alone;
        merge(add);
        if (messages.isEmpty()) return;
        asking = true; asks++; int mine = ++gen; long t0 = System.nanoTime(); JsonObject body = body(); var server = m.g.getServer();
        ClaudeMod.LOGGER.info("[Claude mind] ask {} ({} messages)", asks, messages.size());
        ask(body).whenComplete((r, err) -> { if (server.isStopped() || !server.isRunning()) { ClaudeMod.LOGGER.info("[Claude mind] an answer came after the server stopped: dropped"); return; }
            server.execute(() -> { if (mine == gen) got(r, err, (System.nanoTime() - t0) / 1e9); }); });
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
        JsonObject sys = new JsonObject(); sys.addProperty("type", "text"); sys.addProperty("text", Tools.system()); sys.add("cache_control", hour.deepCopy()); JsonArray s = new JsonArray(); s.add(sys); b.add("system", s);
        JsonObject th = new JsonObject(); th.addProperty("type", "adaptive"); th.addProperty("display", "summarized"); b.add("thinking", th);
        JsonObject oc = new JsonObject(); oc.addProperty("effort", Config.MIND_EFFORT.get()); b.add("output_config", oc);
        b.add("tools", Tools.schemas()); b.add("messages", messages.deepCopy());
        return b;
    }

    private static CompletableFuture<JsonObject> ask(JsonObject body) {
        if (Mind.testHead != null) try { return CompletableFuture.completedFuture(Mind.testHead.apply(body)); } catch (RuntimeException e) { return CompletableFuture.failedFuture(e); }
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
            retryAt = m.g.tickCount + 20 * wait; ClaudeMod.LOGGER.warn("[Claude mind] no answer ({}): again in {} s", c.getMessage(), wait); return; }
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
        boolean blocked = false;
        for (Call c : calls) m.owed.put(c.id, c); spoke = calls.stream().allMatch(c -> c.name.equals("say"));
        for (Call c : calls) {
            c.at = m.g.tickCount;
            if (c.name.equals("stop")) { m.answer(c, m.stop(), null); blocked = false; }
            else if (c.name.equals("wait")) continue;
            else if (blocked || Tools.hands(c.name) && (m.hands != null || !m.line.isEmpty())) { if (!blocked) m.wake = true; m.line.add(c); blocked = true; } // (behind an older job: told so at once)
            else { m.begin(c); blocked = m.hands == c; }
        }
        // (a wait beside a call that came straight back isn't held: the message would hold that result up. "Said." is no news, and a call his hands are on has none yet)
        boolean idle = m.hands == null && m.line.isEmpty(), quick = calls.stream().anyMatch(x -> results.containsKey(x.id) && !x.name.equals("say"));
        for (Call c : calls) if (c.name.equals("wait") && (idle || quick)) m.answer(c, idle ? "No call is running." : "No news. The wait ended after 0 seconds.", null);
    }
    /** The conversation can't go on: a new one, his hands and what he was told still there. */
    private void fresh() {
        while (!messages.isEmpty()) messages.remove(0); m.owed.clear(); results.clear(); m.wake = false; m.late = false; m.line.clear();
        if (m.hands != null) { ClaudeLife.interrupt(m.g, "his conversation was lost", false); m.hands = null; } m.g.commandActive = false;
        m.news.add(0, "[session] Your conversation up to here was lost; this is a new one. " + Tools.arrival(m.g, m.g.owner())); gen++;
    }
}
