package com.claudemod.llm;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.claudemod.Config;
import com.claudemod.ClaudeMod;
import com.claudemod.context.PlayerContext;
import com.claudemod.context.PlayerProfile;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.server.level.ServerPlayer;

public final class ClaudeApi {
    private static final String ENDPOINT = "https://api.anthropic.com/v1/messages";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final int MEMORY_LINES = 24;
    private static final Map<UUID, Deque<String[]>> MEMORY = new ConcurrentHashMap<>();

    private ClaudeApi() {}

    /** The player said something to him (directed = /claude ask, otherwise chat near him). */
    public static CompletableFuture<JsonObject> conversation(ServerPlayer player, String message, String truthBlock, boolean directed) {
        return complete(player, truthBlock, Persona.CONVERSATION_GUIDE, Persona.conversationTurn(player.getGameProfile().getName(), message, directed));
    }

    /** Something happened with them and nobody spoke (News): the same reply as to their chat. */
    public static CompletableFuture<JsonObject> happened(ServerPlayer player, String what, String truthBlock) {
        String turn = Persona.happenedTurn(player.getGameProfile().getName(), what);
        if (testHead != null) return CompletableFuture.completedFuture(testHead.apply(truthBlock + "\n" + turn)); // (tests: the head stood in for)
        return complete(player, truthBlock, Persona.CONVERSATION_GUIDE, turn);
    }

    /** Records a line in the per-player memory Claude sees on every call. Cleared on restart. */
    public static void remember(ServerPlayer player, String speaker, String line) {
        Deque<String[]> log = memory(player);
        synchronized (log) {
            log.addLast(new String[] {String.valueOf(System.currentTimeMillis()), speaker, line.replace('\t', ' ').replace('\n', ' ')});
            while (log.size() > MEMORY_LINES) log.removeFirst();
            StringBuilder sb = new StringBuilder();
            for (String[] e : log) sb.append(e[0]).append('\t').append(e[1]).append('\t').append(e[2]).append('\n');
            PlayerProfile.saveText(player, "memory", sb.toString());
        }
    }

    /** Did they, or the game, tell him a line like that (his own lines don't count)? */
    public static boolean toldYou(ServerPlayer player, java.util.function.Predicate<String> line) { Deque<String[]> log = memory(player); synchronized (log) { return log.stream().anyMatch(e -> !e[1].equals("you") && line.test(e[2])); } }

    /** The conversation so far, loaded from the world folder the first time (it survives restarts). */
    private static Deque<String[]> memory(ServerPlayer player) {
        return MEMORY.computeIfAbsent(player.getUUID(), k -> {
            Deque<String[]> log = new ArrayDeque<>();
            for (String l : PlayerProfile.loadText(player, "memory").split("\n")) {
                String[] parts = l.split("\t", 3);
                if (parts.length == 3) log.addLast(parts);
            }
            return log;
        });
    }

    /** A new world: the last world's lines never carry over into its memory file. */
    public static void forget() { MEMORY.clear(); }

    /** True if Claude already said this line (or one starting with the same four words) recently. */
    public static boolean saidBefore(ServerPlayer player, String line) {
        Deque<String[]> log = MEMORY.get(player.getUUID());
        if (log == null) return false;
        String key = openingWords(line);
        synchronized (log) {
            for (String[] e : log) {
                if (e[1].startsWith("you") && openingWords(e[2]).equals(key)) return true;
            }
        }
        return false;
    }

    private static String openingWords(String line) {
        String[] words = line.toLowerCase().replaceAll("[^a-z0-9' ]", " ").trim().split("\\s+");
        return String.join(" ", java.util.Arrays.copyOf(words, Math.min(4, words.length)));
    }

    private static String memoryBlock(ServerPlayer player) {
        Deque<String[]> log = memory(player);
        StringBuilder sb = new StringBuilder("THINGS ALREADY SAID (oldest first):\n");
        if (log == null || log.isEmpty()) return sb.append("  (nothing yet. this is the first time you speak to them.)\n").toString();
        long now = System.currentTimeMillis();
        synchronized (log) {
            for (String[] e : log) {
                long ageMin = (now - Long.parseLong(e[0])) / 60_000L;
                sb.append("  [").append(ageMin == 0 ? "just now" : ageMin + "m ago").append("] ")
                  .append(e[1]).append(": ").append(e[2]).append('\n');
            }
        }
        return sb.toString();
    }

    /** Picks Claude's next activity in his own life. Returns {activity, why}. */
    public static CompletableFuture<JsonObject> plan(ServerPlayer player, String turn, boolean simple) {
        // ponytail: simple job -> the cheap chat model plans it; anything tricky gets the reasoning model
        String model = simple ? Config.CHAT_MODEL.get() : Config.PLAN_MODEL.get();
        if (testHead != null) return CompletableFuture.completedFuture(testHead.apply(turn)); // (tests: the head stood in for)
        if (capturing()) { String name = player.getGameProfile().getName(); capture("chattpl", requestBody(Persona.systemPrompt(name), Persona.CONVERSATION_GUIDE, contextFor(player, com.claudemod.director.ClaudeChat.truthFor(player), Persona.conversationTurn(name, "<<MSG>>", true)), SPEECH_SCHEMA, "high", Config.CHAT_MODEL.get())); } // the chat request of this same moment, their words to be filled in
        ClaudeMod.LOGGER.info("[Claude plan] thinking with {} ({})", model, simple ? "simple job" : "needs reasoning");
        return complete(Persona.systemPrompt(player.getGameProfile().getName()), Persona.LIFE_GUIDE, contextFor(player, "", turn), PLAN_SCHEMA, simple ? "medium" : "high", model) // real planning thinks harder
                .thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }

    private static final JsonObject PLAN_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["goal", "steps", "why"],
             "properties": {
               "goal": {"type": "string"},
               "why": {"type": "string"},
               "steps": {"type": "array", "items": {"type": "object", "additionalProperties": false,
                 "required": ["skill", "target", "count", "where"],
                 "properties": {"skill": {"type": "string"}, "target": {"type": "string"}, "count": {"type": "integer"},
                   "where": {"type": "string", "enum": ["near_you", "near_them", "looked_at", "exact_them", "exact"]}}}}}}
            """).getAsJsonObject();

    private static final JsonObject THINK_SCHEMA = PLAN_SCHEMA.deepCopy(); // (a plan's shape; its own object so the call gets the long timeout and the room to reason)
    /** A blocked need thought through (Persona.blockedTurn in the turn): a plan back from the think model, 16000 tokens and 120 s for it. */
    /** The model the last think-through went to. */
    public static volatile String lastThink = "";
    public static CompletableFuture<JsonObject> think(ServerPlayer player, String turn, boolean stuck) {
        final String plan = Config.PLAN_MODEL.get(), model = stuck ? stuckModel(Config.THINK_MODEL.get(), plan, Config.THINK_PER_HOUR.get(), System.currentTimeMillis()) : thinkModel(Config.THINK_MODEL.get(), plan, Config.THINK_PER_HOUR.get(), System.currentTimeMillis());
        lastThink = model; // (his splits count the think-throughs per segment, and which went to the think model)
        ClaudeMod.LOGGER.info("[Claude think] thinking a blocked need through with {}{}{} (ClaudeApi.think)", model, stuck ? " (a real stuck: the think model past its hourly cap, " + stuckThinks.size() + " of " + STUCK_PER_HOUR + " this hour)" : "", !Config.THINK_MODEL.get().isBlank() && model.equals(plan) && !plan.equals(Config.THINK_MODEL.get()) ? " (the think model has had its " + Config.THINK_PER_HOUR.get() + (stuck ? " and its " + STUCK_PER_HOUR + " stuck thinks" : "") + " this hour)" : "");
        if (testHead != null) return CompletableFuture.completedFuture(testHead.apply(turn)); // (tests: the head's answer stood in for, from the turn it was given)
        final String sys = Persona.systemPrompt(player.getGameProfile().getName()), ctx = contextFor(player, "", turn);
        final String[] own = thinkParts(player.getGameProfile().getName(), com.claudemod.director.Knowledge.modIds(player.getServer()), turn); // (the strong model's: short and uncached, it comes once an hour or less)
        ClaudeMod.LOGGER.info("[Claude think] its prompt in characters: who {}, guide {}, his situation {} of which the plan's turn {} (ClaudeApi.think)", model.equals(plan) ? sys.length() : own[0].length(), model.equals(plan) ? Persona.LIFE_GUIDE.length() : own[1].length(), ctx.length(), turn.length());
        CompletableFuture<String> call = model.equals(plan) ? complete(sys, Persona.LIFE_GUIDE, ctx, THINK_SCHEMA, "high", model) : complete(own[0], own[1] + "\n" + ctx, THINK_SCHEMA, "high", model);
        if (!model.equals(plan)) call = call.exceptionallyCompose(ex -> { // (the stronger model refused, timed out or isn't there for this key: the think still happens)
            ClaudeMod.LOGGER.warn("[Claude think] the think model {} failed ({}): the same think on the plan model {} (ClaudeApi.think)", model, ex.getMessage(), plan);
            return complete(sys, Persona.LIFE_GUIDE, ctx, THINK_SCHEMA, "high", plan); });
        return call.thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }
    private static final java.util.ArrayDeque<Long> thinks = new java.util.ArrayDeque<>(); // when the think model was used, for its hourly cap
    /** The strong model's think: who he is, and the guide cut to this trouble (what the turn says after the plan's own lines). */
    public static String[] thinkParts(String playerName, String modIds, String turn) {
        int i = turn.indexOf("Return a goal and 1 to 4 steps");
        return new String[] {Persona.thinkSystem(playerName, modIds), Persona.thinkGuide(i < 0 ? turn : turn.substring(i))};
    }
    /** Tests: stands in for the head (the think and plan calls answer with it, from their turn); null in play. */
    public static java.util.function.Function<String, JsonObject> testHead;
    public static final int STUCK_PER_HOUR = 2; // (a stuck's think past the hourly cap: 2 an hour at most, so a stuck loop can't burn money; the user's ~25 cents an hour)
    private static final java.util.ArrayDeque<Long> stuckThinks = new java.util.ArrayDeque<>();
    /** A real stuck's think (no way out at all, or a minute with no progress): the think model even past its hourly cap, at most STUCK_PER_HOUR an hour of its own; past that the usual pick (thinkModel). */
    public static synchronized String stuckModel(String think, String plan, int perHour, long now) {
        if (think == null || think.isBlank()) return plan;
        while (!stuckThinks.isEmpty() && now - stuckThinks.peekFirst() > 3_600_000L) stuckThinks.pollFirst();
        if (stuckThinks.size() >= STUCK_PER_HOUR) return thinkModel(think, plan, perHour, now);
        stuckThinks.addLast(now); return think;
    }
    /** The model a think-through goes to now: the think model at most perHour times in any hour; past that, or with none set, the plan model. */
    public static synchronized String thinkModel(String think, String plan, int perHour, long now) {
        if (think == null || think.isBlank()) return plan;
        while (!thinks.isEmpty() && now - thinks.peekFirst() > 3_600_000L) thinks.pollFirst();
        if (thinks.size() >= perHour) return plan;
        thinks.addLast(now); return think;
    }

    /** Rewrites Claude's long-term notes about the player from what they have done. */
    public static CompletableFuture<JsonObject> observe(String notesPrompt) {
        return complete(Persona.OBSERVER_SYSTEM, notesPrompt, READ_SCHEMA, "medium", Config.PLAN_MODEL.get())
                .thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }

    /** The log reviewer's read of a few minutes of his log (LogReviewer): {findings: [{what, expert, lines}]} as text. The cheap model, always. */
    public static CompletableFuture<String> review(String prompt, String log) { return complete(prompt, log, REVIEW_SCHEMA, "medium", "claude-haiku-5-5"); }

    /** A build's design, written by his planner in his build language (BuildSpec.DOC) for a request and its site: one call a build. The spec as JSON text. */
    public static CompletableFuture<String> design(String language, String ask) { return complete("You design buildings for a Minecraft player to build by hand, block by block, in survival. Answer with one build spec in this language and nothing else.\n\n" + language, ask, DESIGN_SCHEMA, "medium", Config.PLAN_MODEL.get()); }
    private static final JsonObject DESIGN_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["name", "palette", "ops"],
             "properties": {"name": {"type": "string"},
               "palette": {"type": "array", "items": {"type": "object", "additionalProperties": false, "required": ["role", "block"], "properties": {"role": {"type": "string"}, "block": {"type": "string"}}}},
               "ops": {"type": "array", "items": {"type": "object", "additionalProperties": false, "required": ["op", "from", "to", "block", "type", "facing"],
                 "properties": {"op": {"type": "string"}, "from": {"type": "array", "items": {"type": "integer"}}, "to": {"type": "array", "items": {"type": "integer"}}, "block": {"type": "string"}, "type": {"type": "string"}, "facing": {"type": "string"}}}}}}
            """).getAsJsonObject();

    private static final JsonObject REVIEW_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["findings"],
             "properties": {"findings": {"type": "array", "items": {"type": "object", "additionalProperties": false, "required": ["what", "expert", "lines"],
               "properties": {"what": {"type": "string"}, "expert": {"type": "string"}, "lines": {"type": "array", "items": {"type": "string"}}}}}}}
            """).getAsJsonObject();

    /** One chat line Claude sends on his own (reports, remarks). Returns {text}. */
    public static CompletableFuture<JsonObject> line(ServerPlayer player, String truthBlock, String turn) {
        if (testHead != null) return CompletableFuture.completedFuture(testHead.apply(turn)); // (tests: the head stood in for)
        return complete(Persona.systemPrompt(player.getGameProfile().getName()), contextFor(player, truthBlock, turn), LINE_SCHEMA, "high", Config.CHAT_MODEL.get())
                .thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }

    /** His report when their steps ran out and nothing they named says whether the ask is met: the line for them, and finished (false: those steps were its first part and he goes on with it). Returns {text, finished}. */
    public static CompletableFuture<JsonObject> report(ServerPlayer player, String truthBlock, String turn) {
        if (testHead != null) return CompletableFuture.completedFuture(testHead.apply(turn)); // (tests: the head stood in for)
        return complete(Persona.systemPrompt(player.getGameProfile().getName()), contextFor(player, truthBlock, turn), REPORT_SCHEMA, "high", Config.CHAT_MODEL.get())
                .thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }
    private static final JsonObject REPORT_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["left", "finished", "text"], "properties": {"left": {"type": "string"}, "finished": {"type": "boolean"}, "text": {"type": "string"}}}
            """).getAsJsonObject();

    private static final JsonObject LINE_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["text"], "properties": {"text": {"type": "string"}}}
            """).getAsJsonObject();

    private static String contextFor(ServerPlayer player, String truthBlock, String turn) {
        return PlayerContext.buildDirectorPromptBlock(player) + "\n"
                + PlayerProfile.notesBlock(player) + "\n"
                + (truthBlock.isBlank() ? "" : truthBlock + "\n\n")
                + memoryBlock(player) + "\n" + turn;
    }

    private static CompletableFuture<JsonObject> complete(ServerPlayer player, String truthBlock, String guide, String turn) {
        return complete(Persona.systemPrompt(player.getGameProfile().getName()), guide, contextFor(player, truthBlock, turn), SPEECH_SCHEMA, "high", Config.CHAT_MODEL.get())
                .thenApply(text -> JsonParser.parseString(text).getAsJsonObject());
    }

    private static final JsonObject SPEECH_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["text", "action", "new_goal", "steps", "plan_change", "standing"],
             "properties": {
               "text": {"type": "string"},
               "action": {"type": "string", "enum": ["none", "follow", "stay", "come", "fight", "stop", "resume"]},
               "new_goal": {"type": "string"},
               "plan_change": {"type": "string", "enum": ["none", "replace", "add_after", "do_first"]},
               "standing": {"type": "array", "items": {"type": "object", "additionalProperties": false, "required": ["key", "value"],
                 "properties": {"key": {"type": "string", "enum": ["torches_while_digging", "torch_every", "torch_side", "tunnel_width", "new_mine", "stay_close", "build_with", "pick_up_stations", "tunnel_height", "branch_every", "branch_length", "ongoing_job", "storage_at", "gear_before_caves", "mine_heading", "village_mode", "mine_model", "house_model", "diamonds_for", "dropped_things", "base_role", "house_size", "house_at_mine"]},
                   "value": {"type": "string"}}}},
               "steps": {"type": "array", "items": {"type": "object", "additionalProperties": false,
                 "required": ["skill", "target", "count", "where"],
                 "properties": {"skill": {"type": "string"}, "target": {"type": "string"}, "count": {"type": "integer"},
                   "where": {"type": "string", "enum": ["near_you", "near_them", "looked_at", "exact_them", "exact"]}}}}}}
            """).getAsJsonObject();
    static { var keys = SPEECH_SCHEMA.getAsJsonObject("properties").getAsJsonObject("standing").getAsJsonObject("items").getAsJsonObject("properties").getAsJsonObject("key").getAsJsonArray("enum"); for (String k : com.claudemod.entity.life.JobSpec.specKeys()) keys.add(k); } // their specs for a kind of job (JobSpec): the planner can say them

    private static final JsonObject READ_SCHEMA = JsonParser.parseString("""
            {"type": "object", "additionalProperties": false, "required": ["notes", "read"],
             "properties": {"notes": {"type": "string"}, "read": {"type": "string"}}}
            """).getAsJsonObject();

    private static CompletableFuture<String> complete(String systemPrompt, String userMessage, JsonObject schema, String effortLevel, String model) {
        return complete(systemPrompt, null, userMessage, schema, effortLevel, model);
    }

    private static CompletableFuture<String> complete(String systemPrompt, String guide, String userMessage, JsonObject schema, String effortLevel, String model) {
        if (com.claudemod.mind.Mind.leads()) return CompletableFuture.failedFuture(new IllegalStateException("his one mind leads (head = mind): the old head isn't asked")); // (one place: planner, chat, notes, reviewer and think-throughs all come through here)
        if (!Config.ENABLE_LLM.get()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("Claude LLM integration is disabled in config."));
        }
        String apiKey = Config.ANTHROPIC_API_KEY.get();
        if (apiKey == null || apiKey.isBlank()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("Anthropic API key is not configured. Set anthropicApiKey in config/claude-common.toml."));
        }

        JsonObject body = requestBody(systemPrompt, guide, userMessage, schema, effortLevel, model);
        capture(kindOf(schema, effortLevel), body);

        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(Duration.ofMillis(timeoutMs(schema)))
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2026-10-21")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        if (Config.DEBUG_LOGGING.get()) {
            ClaudeMod.LOGGER.info("[Claude] Claude request ({} chars of context)", userMessage.length());
        }

        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .exceptionallyCompose(ex -> { // a timeout: once more, then the failure as before (Day to Day 22:02 and 22:03: two plans dropped on HttpTimeoutException)
                    Throwable c = ex instanceof java.util.concurrent.CompletionException && ex.getCause() != null ? ex.getCause() : ex;
                    if (!(c instanceof java.net.http.HttpTimeoutException)) return CompletableFuture.failedFuture(c);
                    ClaudeMod.LOGGER.info("[Claude] the {} call timed out after {} ms: once more", kindOf(schema, effortLevel), timeoutMs(schema));
                    return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString());
                })
                .thenCompose(r -> { // overloaded or rate-limited (429, 529, 5xx): once more after its retry-after (else 3 s), not dropped
                    if (r.statusCode() != 429 && r.statusCode() < 500) return CompletableFuture.completedFuture(r);
                    long wait = r.headers().firstValue("retry-after").map(v -> { try { return Long.parseLong(v.trim()) * 1000; } catch (NumberFormatException e) { return 3000L; } }).orElse(3000L);
                    ClaudeMod.LOGGER.info("[Claude] the {} call got {}: once more in {} ms", kindOf(schema, effortLevel), r.statusCode(), Math.min(wait, 30000));
                    return CompletableFuture.supplyAsync(() -> null, CompletableFuture.delayedExecutor(Math.min(wait, 30000), java.util.concurrent.TimeUnit.MILLISECONDS)).thenCompose(x -> HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()));
                })
                .thenApply(ClaudeApi::extractContent);
    }

    // ---- capture for the model comparison: on only while <game dir>/claude-capture exists
    private static final java.util.concurrent.atomic.AtomicInteger CAPTURED = new java.util.concurrent.atomic.AtomicInteger();
    public static java.nio.file.Path captureDir() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("claude-capture"); }
    static boolean capturing() { return java.nio.file.Files.isDirectory(captureDir()) && CAPTURED.get() < 120; }
    /** The review runs in the background with nothing waiting on it and took 14-19 s when it got through (live 11-05: every call after 03:04 hit the shared 20 s limit), so it gets 120 s. */
    static long timeoutMs(JsonObject schema) { return schema == REVIEW_SCHEMA || schema == THINK_SCHEMA ? 120_000 : schema == PLAN_SCHEMA ? Math.max(120_000, Config.REQUEST_TIMEOUT_MS.get()) : Config.REQUEST_TIMEOUT_MS.get(); } // (a plan: in the background too, and one that writes a design runs past 20 s; a config written under the old 20 s default still holds it, and both tries of the piston door's plan timed out, request bench 8)

    public static String kindOf(JsonObject schema, String effort) {
        return schema == PLAN_SCHEMA ? "plan-" + effort : schema == THINK_SCHEMA ? "think" : schema == SPEECH_SCHEMA ? "chat" : schema == LINE_SCHEMA ? "line" : schema == REPORT_SCHEMA ? "report" : schema == READ_SCHEMA ? "notes" : schema == REVIEW_SCHEMA ? "review" : "other";
    }
    /** Saves one request body (no key: that's a header) while capturing; a failure never touches the call. */
    public static void capture(String kind, JsonObject body) {
        if (!capturing()) return;
        try {
            int n = CAPTURED.incrementAndGet();
            java.nio.file.Files.writeString(captureDir().resolve(kind + "-" + System.currentTimeMillis() + "-" + n + ".json"), body.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude] prompt capture failed: {}", e.toString()); }
    }

    /** The request: the system prompt cached, then (with a guide) the fixed instructions as a cached first block and the live state after them. */
    public static JsonObject thinkBody(String who, String guide, String ctx) { return requestBody(who, null, guide + "\n" + ctx, THINK_SCHEMA, "high", "think"); }
    public static JsonObject requestBody(String systemPrompt, String guide, String userMessage, JsonObject schema, String effortLevel, String model) {
        JsonArray messages = new JsonArray();
        if (guide == null) messages.add(message("user", userMessage));
        else { // the fixed instructions first, cached (the same bytes every call), then the live state: a cache only matches up to the first change, and with the live state first the fixed text was billed in full every call
            JsonObject g0 = new JsonObject(); g0.addProperty("type", "text"); g0.addProperty("text", guide);
            JsonObject c0 = new JsonObject(); c0.addProperty("type", "ephemeral"); c0.addProperty("ttl", "1h"); g0.add("cache_control", c0); // (an hour: his calls come minutes apart, past the 5-minute default)
            JsonObject u0 = new JsonObject(); u0.addProperty("type", "text"); u0.addProperty("text", userMessage);
            JsonArray parts = new JsonArray(); parts.add(g0); parts.add(u0);
            JsonObject m = new JsonObject(); m.addProperty("role", "user"); m.add("content", parts);
            messages.add(m);
        }

        JsonObject effort = new JsonObject();
        effort.addProperty("effort", effortLevel);
        if (schema != null) {
            JsonObject format = new JsonObject();
            format.addProperty("type", "json_schema");
            format.add("schema", schema);
            effort.add("format", format);
        }

        JsonObject body = new JsonObject();
        body.addProperty("model", model);
        // The system prompt never changes between calls, so it is cached (cache reads cost a tenth of normal input).
        JsonObject cache = new JsonObject();
        cache.addProperty("type", "ephemeral");
        cache.addProperty("ttl", "1h"); // plans come ~6 minutes apart: the 5-minute default had always expired (a write every call, never a read)
        JsonObject systemBlock = new JsonObject();
        systemBlock.addProperty("type", "text");
        systemBlock.addProperty("text", systemPrompt);
        if (!(schema == THINK_SCHEMA && guide == null)) systemBlock.add("cache_control", cache); // (the strong model's think: an hour's cache write costs twice the tokens, and no second one comes to read it)
        JsonArray system = new JsonArray();
        system.add(systemBlock);
        body.add("system", system);
        body.add("messages", messages);
        body.add("output_config", effort);
        // Thinking counts toward max_tokens; reply length is held by the prompt and cleanReply's cap.
        body.addProperty("max_tokens", schema == REVIEW_SCHEMA || schema == THINK_SCHEMA || schema == PLAN_SCHEMA ? 16000 : 8192); // (a plan too: one that designs a build thought through all 8192 and came back with no plan, stop_reason=max_tokens, request bench 8; only used tokens are billed) // (8192: live 12-04 a plan's thinking took all 4096 and no plan came back) // room for thinking plus the answer; only used tokens are billed (a review of 5 minutes ran past 4096)
        return body;
    }

    private static String extractContent(HttpResponse<String> response) {
        if (response.statusCode() / 100 != 2) {
            throw new RuntimeException("Claude HTTP " + response.statusCode() + ": " + errorMessage(response.body()));
        }
        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        if (root.has("usage")) { // (always: what each call cost is read off the log, not guessed)
            JsonObject u = root.getAsJsonObject("usage");
            ClaudeMod.LOGGER.info("[Claude] tokens ({}): in={} cached={} cache_write={} out={}",
                    root.get("model"), u.get("input_tokens"), u.get("cache_read_input_tokens"), u.get("cache_creation_input_tokens"), u.get("output_tokens"));
        }
        String stop = root.has("stop_reason") && !root.get("stop_reason").isJsonNull() ? root.get("stop_reason").getAsString() : "";
        if (stop.equals("refusal") || stop.equals("schema_enforcement_failed")) { // (what came is not to the schema: thrown here, so the caller's fallback still gets its turn)
            throw new RuntimeException("Claude " + (stop.equals("refusal") ? "refused: " : "answered off its schema: ") + response.body());
        }
        StringBuilder text = new StringBuilder();
        JsonArray content = root.getAsJsonArray("content");
        if (content != null) {
            for (var el : content) {
                JsonObject block = el.getAsJsonObject();
                if ("text".equals(block.get("type").getAsString())) text.append(block.get("text").getAsString());
            }
        }
        if (text.toString().isBlank()) {
            throw new RuntimeException("Claude response has no text (stop_reason=" + stop + "): " + response.body());
        }
        return text.toString().trim();
    }

    private static JsonObject message(String role, String content) {
        JsonObject m = new JsonObject();
        m.addProperty("role", role);
        m.addProperty("content", content);
        return m;
    }

    private static String errorMessage(String body) {
        try {
            JsonObject root = JsonParser.parseString(body).getAsJsonObject();
            JsonObject error = root.getAsJsonObject("error");
            if (error != null && error.has("message") && !error.get("message").isJsonNull()) {
                return truncate(error.get("message").getAsString());
            }
        } catch (RuntimeException ignored) {
            // Fall through to a trimmed raw body.
        }
        return truncate(body);
    }

    private static String truncate(String text) {
        if (text == null) return "";
        String oneLine = text.replace('\n', ' ').replace('\r', ' ').trim();
        return oneLine.length() > 220 ? oneLine.substring(0, 220).trim() + "..." : oneLine;
    }
}
