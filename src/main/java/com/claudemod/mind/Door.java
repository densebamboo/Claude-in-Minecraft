package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeSpawner;
import com.claudemod.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.server.MinecraftServer;

/**
 * Where a Claude Code session comes in to play him (mind = session): his tools as an MCP server, for one session at a time, to whoever has this start's token.
 * One server for all who play here, a seat for each: the token says whose.
 * It knows nothing of the world: calls are handed to Session, which takes them on the server's thread, and a call's answer stays open till Session has one.
 *
 * /start   takes the seat: his system text, model and effort. Refused while another session has it, and to a model of another maker than he is named after (X-Model). With a body, he has notes of before: he goes on at once.
 * /mcp     the tools (MCP over HTTP).
 * /next    his turn has ended: what begins the next one, held till there is something (204 after a while: ask again).
 * /beat    every few seconds, that he's there; with words in it, why he can't think.
 * /diary   lines for his diary: what he noted as his conversation was shortened, "MM-dd HH:mm:ss words" each.
 * /answer  an answer of his is complete: which calls were in it, {id: tool}. The calls themselves come in one by one while he still writes.
 * /ask     a line from the session that builds him.
 *
 * Any other program that speaks MCP plays him through /mcp alone, with nothing but the address and the token ("Authorization: Bearer ..."): a guest. What /start gives is in its answer to `initialize`, what /next gives comes with its calls,
 * and a call is its sign of life: its first one takes the seat, `DELETE` gives it back. shortcut: the protocol up to 2025-11-25, with its sessions; whoever speaks only the one of 2026-07-28 finds no way in, build that when one turns up.
 */
final class Door {
    /** One tool call, open till it is answered. */
    static final class In {
        final long rpc, at = System.nanoTime(); /** From a program of another make, that can't be woken and waits a minute at most. */ final boolean guest; final String id, name, as; final JsonObject args; private volatile boolean cut; /** What he asked to see, when it's drawn: the answer goes out with it. */ CompletableFuture<byte[]> picture = CompletableFuture.completedFuture(null); /** Words his eyes are still at: they come first. */ CompletableFuture<String> first = CompletableFuture.completedFuture("");
        private final CompletableFuture<JsonObject> out = new CompletableFuture<>();
        In(long rpc, String as, boolean guest, String id, String name, JsonObject args) { this.rpc = rpc; this.as = as; this.guest = guest; this.id = id; this.name = name; this.args = args; }
        /** How long it may stay open, in seconds. (Claude Code 2.1.216 may give up on one after five minutes, others after one) */
        int patience() { return guest ? GUEST : 240; }
        /** What to do with nobody there: he's woken, a guest isn't. */
        String rest(String ours) { return guest ? "Call `wait`, and again each time it comes back, till someone is." : ours; }
        /** He no longer waits for it. */
        boolean cut() { return cut; }
        void reply(String text, boolean failed) {
            first.whenComplete((words, x) -> picture.whenComplete((png, e) -> {
                if (x != null) ClaudeMod.LOGGER.warn("[Claude mind] the cells he asked for came to nothing (Door.reply)", x);
                if (e != null) ClaudeMod.LOGGER.warn("[Claude mind] the picture he asked for came to nothing (Door.reply)", e);
                JsonObject t = new JsonObject(); t.addProperty("type", "text"); t.addProperty("text", (x == null ? words : "(What's in those cells came to nothing: a fault in the tool.)\n") + text + (e == null ? "" : "\n(The picture came to nothing.)")); JsonArray c = new JsonArray(); c.add(t);
                if (png != null) { JsonObject p = new JsonObject(); p.addProperty("type", "image"); p.addProperty("data", Base64.getEncoder().encodeToString(png)); p.addProperty("mimeType", "image/png"); c.add(p); }
                JsonObject r = new JsonObject(); r.add("content", c); r.addProperty("isError", failed); out.complete(r);
            }));
        }
    }
    private static final int GUEST = 45; private static long count;
    private static final String BUSY = "Another session is playing him now. Once it has been silent for 15 seconds, whoever calls next gets him.",
        ALONE = "\n\nThe program you run in can't wake you, whatever is said above: once your turn has ended you hear nothing, and stand where you are. So as long as you play, don't end it: with nothing left to do, call `wait`, and again each time it comes back. No call stays open for more than " + GUEST + " seconds: a longer job comes back \"running\" and goes on.";
    /** By name: whoever plays here. */
    private static final Map<String, Door> SEATS = new ConcurrentHashMap<>();
    static Door of(String name) { return SEATS.computeIfAbsent(name, Door::new); }
    private final String name, token; private boolean told; // (told: the file that says where he comes in is written)
    private Door(String name) { this.name = name; byte[] b = new byte[32]; new SecureRandom().nextBytes(b); token = Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    private final Queue<In> calls = new ConcurrentLinkedQueue<>(); private final Set<In> open = ConcurrentHashMap.newKeySet();
    private final java.util.Deque<Map<String, String>> answers = new java.util.concurrent.ConcurrentLinkedDeque<>();
    private final Queue<String> asked = new ConcurrentLinkedQueue<>();
    private static volatile HttpServer http; private static volatile String broken; private static long triedAt;
    /** His own list, for the one that keeps it for him over a shortening (play.mjs): he doesn't read it with every line of it that changes. */
    volatile String list; private volatile String given;
    /** The one that keeps it has it as it stands: nothing on it is newer than the last beat. */
    boolean knows() { return java.util.Objects.equals(list, given); }
    /** Where his diary is, once he's in a world. */
    volatile Path diary;
    private volatile String player, state = "", early; private volatile boolean fresh, notes, shortened; private volatile long beat, ticked, idleAt;
    private volatile CompletableFuture<String> next;

    // ------------------------------------------------------------------ Session's side, on the server's thread

    void tick(MinecraftServer server) {
        ticked = System.nanoTime(); if (http != null && told || triedAt != 0 && broken != null && ticked - triedAt < 30e9) return; triedAt = ticked;
        try { if (http == null) listen(server); tell(); broken = null; }
        catch (IOException | RuntimeException e) { broken = e.getMessage() == null ? e.toString() : e.getMessage(); ClaudeMod.LOGGER.warn("[Claude mind] no session can come in ({}): {}", Config.MIND_LISTEN.get(), broken); }
    }
    /** The next call, in the order he made them: two of one answer can come in crossed, so the last one in is given a moment (60 ms). */
    In next() {
        In first = calls.stream().min(Comparator.comparingLong(i -> i.rpc)).orElse(null); long now = System.nanoTime();
        if (first == null || calls.stream().anyMatch(i -> now - i.at < 60_000_000)) return null;
        calls.remove(first); return first;
    }
    /** A session has just sat down. */
    boolean notes() { return notes; }
    /** His conversation has just become a summary. */
    boolean shortened() { boolean s = shortened; shortened = false; return s; }
    /** He sat down before the pack's recipes were compared, and they are now: what he was told of it as it stands now, once, if that's any different. */
    String late() { String was = early; if (was == null || !com.claudemod.director.Modpack.compared()) return ""; early = null; String now = com.claudemod.director.Modpack.game(); return now.equals(was) ? "" : now; }
    boolean fresh() { boolean f = fresh; fresh = false; return f; }
    List<String> asked() { List<String> l = new ArrayList<>(); for (String s; (s = asked.poll()) != null; ) l.add(s); return l; }
    /** The calls of the answer this one was in, {id: tool}; null while he's still writing it. */
    Map<String, String> with(String id) { for (var a : answers) if (a.containsKey(id)) return a; return null; }
    /** His turn is over: he waits for the next thing. */
    boolean waiting() { var n = next; if (n != null && !n.isDone()) idleAt = System.nanoTime(); return idleAt != 0 && System.nanoTime() - idleAt < 3e9; }
    boolean wake(String text) { var n = next; return n != null && n.complete(text); }
    /** Every call still open is over, with these words. */
    void drop(String why) { calls.clear(); for (In i : open) i.reply(why, true); }
    String gone() {
        return broken != null ? "now: his tool server can't listen at " + Config.MIND_LISTEN.get() + " (" + broken + ")" : player == null || System.nanoTime() - beat > 15e9 ? "now: no session is playing him" : state.isEmpty() ? null : "now: " + state;
    }

    // ------------------------------------------------------------------ the server

    private Path file() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve(com.claudemod.entity.life.LearnedStore.slug(name) + "-mind-session.json"); }
    /** Where he comes in, and with what: for whoever runs his mind. */
    private void tell() throws IOException {
        var a = http.getAddress(); String h = a.getAddress().getHostAddress(); JsonObject o = new JsonObject(); o.addProperty("url", "http://" + (h.contains(":") ? "[" + h + "]" : h) + ":" + a.getPort()); o.addProperty("token", token);
        com.claudemod.entity.life.LearnedStore.own(file()); Files.writeString(file(), o.toString()); told = true;
        ClaudeMod.LOGGER.info("[Claude mind] a session can come in at {} (the token is in {})", o.get("url").getAsString(), file().getFileName());
    }
    private static void listen(MinecraftServer server) throws IOException {
        String at = Config.MIND_LISTEN.get().trim(); int colon = at.lastIndexOf(':'); if (colon < 1) throw new IOException("mindListen is host:port");
        String host = at.substring(0, colon); int port = Integer.parseInt(at.substring(colon + 1)); InetAddress a = host.equals("private") ? own() : InetAddress.getByName(host);
        if (!a.isLoopbackAddress() && !a.isSiteLocalAddress()) throw new IOException(host + " isn't this machine alone or a private network");
        HttpServer s = HttpServer.create(new InetSocketAddress(a, port), 0); s.setExecutor(Executors.newVirtualThreadPerTaskExecutor()); s.createContext("/", Door::enter);
        s.start(); http = s;
        Thread w = new Thread(() -> { while (http == s) { if (server.isStopped()) { shut(); return; } // (its own thread would keep the game from closing)
            for (Door d : SEATS.values()) if (System.nanoTime() - d.ticked > 10e9) for (In i : d.calls) if (!i.name.equals("wait") && d.calls.remove(i)) i.reply("failed: you aren't in the game now (nobody is on, or it's paused). " + i.rest("End your turn: you'll be woken when you're back."), true);
            try { Thread.sleep(1000); } catch (InterruptedException e) { return; } } }, "Claude mind door"); w.setDaemon(true); w.start();
    }
    private static InetAddress own() throws IOException {
        for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) if (n.isUp() && !n.isLoopback()) for (InetAddress a : Collections.list(n.getInetAddresses())) if (a.isSiteLocalAddress() && a instanceof java.net.Inet4Address) return a;
        throw new IOException("this machine has no address on a private network");
    }
    /** Nobody comes in any more (the setting changed, or the server is stopping). */
    static synchronized void shut() { SEATS.values().forEach(Door::leave); }
    /** This seat is closed: he left the game, or another mind has him. The others go on. */
    void leave() { synchronized (Door.class) {
        told = false; player = null; /* (whoever sits down when it opens again begins afresh) */ var n = next; if (n != null) n.cancel(false);
        try { Files.deleteIfExists(file()); } catch (IOException e) { ClaudeMod.LOGGER.warn("[Claude mind] couldn't remove {}: {}", file(), e.toString()); }
        HttpServer s = http; if (s != null && SEATS.values().stream().noneMatch(d -> d.told)) { http = null; triedAt = 0; s.stop(1); }
    } }

    private static void enter(HttpExchange x) throws IOException {
        if (x.getRequestHeaders().containsKey("Origin")) { try (x) { send(x, 403, null); } return; } // (a web page always says where it's from: none has any business here)
        String auth = x.getRequestHeaders().getFirst("Authorization"); byte[] a = (auth == null ? "" : auth).getBytes(StandardCharsets.UTF_8); Door his = null;
        for (Door d : SEATS.values()) if (MessageDigest.isEqual(a, ("Bearer " + d.token).getBytes(StandardCharsets.UTF_8))) his = d;
        if (his == null) { try (x) { send(x, 401, null); } } else { Door to = his; ClaudeMod.as(his.name, () -> { try { to.handle(x); } catch (IOException e) { throw new java.io.UncheckedIOException(e); } }); }
    }
    private void handle(HttpExchange x) throws IOException {
        try (x) {
            var h = x.getRequestHeaders(); String who = h.getFirst("X-Player"), path = x.getRequestURI().getPath();
            byte[] raw = x.getRequestBody().readNBytes(1 << 20); String body = new String(raw, StandardCharsets.UTF_8);
            if (path.equals("/ask")) { asked.add(Mind.esc(body)); send(x, 200, "{}"); return; }
            if (who == null && path.equals("/mcp")) { guest(x, h.getFirst("Mcp-Session-Id"), body); return; }
            if (path.equals("/start") && other(h.getFirst("X-Model")) instanceof String no) { ClaudeMod.LOGGER.warn("[Claude mind] {}", no); JsonObject o = new JsonObject(); o.addProperty("error", no); send(x, 409, o.toString()); return; }
            synchronized (Door.class) {
                if (path.equals("/start") && who != null && !taken(who)) sit(who, !body.isEmpty());
                if (who == null || !who.equals(player)) { send(x, 409, "{\"error\":\"another session is playing him\"}"); return; }
                beat = System.nanoTime();
            }
            switch (path) {
                case "/start" -> { JsonObject o = new JsonObject(); o.addProperty("system", system()); o.addProperty("model", Config.MIND_MODEL.get()); o.addProperty("effort", Config.MIND_EFFORT.get()); send(x, 200, o.toString()); ClaudeMod.LOGGER.info("[Claude mind] a session sat down ({}, {})", Config.MIND_MODEL.get(), Config.MIND_EFFORT.get()); }
                case "/beat" -> { String was = state; state = body.length() > 200 ? body.substring(0, 200) : body; if (!was.equals(state)) ClaudeMod.LOGGER.info("[Claude mind] the session {}", state.isEmpty() ? "can think again" : "can't think: " + state); JsonObject o = new JsonObject(); String l = list; if (l != null) { o.addProperty("list", l); given = l; } send(x, 200, o.toString()); }
                case "/shortened" -> { shortened = true; send(x, 200, "{}"); }
                case "/diary" -> { Path to = diary; int code = 503; if (to != null) try { ClaudeMod.LOGGER.info("[Claude mind] {} new lines in his diary, of {}", com.claudemod.body.Hud.write(to, body), body.lines().count()); code = 200; } catch (IOException | java.io.UncheckedIOException e) { ClaudeMod.LOGGER.warn("[Claude mind] his diary can't be written: {}", e.toString()); } send(x, code, "{}"); } // (refused, play.mjs keeps them and tries again)
                case "/answer" -> { Map<String, String> a = new java.util.LinkedHashMap<>(); JsonParser.parseString(body).getAsJsonObject().entrySet().forEach(e -> a.put(e.getKey(), e.getValue().getAsString())); answers.addFirst(a); while (answers.size() > 20) answers.pollLast(); send(x, 200, "{}"); }
                case "/next" -> {
                    CompletableFuture<String> f = new CompletableFuture<>(); next = f; String text = null;
                    try { text = f.get(25, TimeUnit.SECONDS); } catch (TimeoutException e) { if (!f.cancel(false) && !f.isCompletedExceptionally()) text = f.join(); } catch (Exception e) { /* shut meanwhile */ }
                    if (text == null) send(x, 204, null); else { idleAt = 0; JsonObject o = new JsonObject(); o.addProperty("text", text); send(x, 200, o.toString()); } }
                case "/mcp" -> { if (x.getRequestMethod().equals("POST")) mcp(x, JsonParser.parseString(body).getAsJsonObject(), false); else send(x, x.getRequestMethod().equals("DELETE") ? 200 : 405, null); }
                default -> send(x, 404, null);
            }
        } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude mind] a request to his tool server went wrong", e); }
    }
    /** Why this model can't play him: he has the name and the skin of another maker's. Null: it can. */
    private String other(String model) {
        String of = ClaudeSpawner.maker(model == null ? "" : model), his = ClaudeSpawner.maker(name); return of.isEmpty() || his.isEmpty() || of.equals(his) ? null : model + " doesn't play " + name + ": name, skin and model go together";
    }
    private boolean taken(String who) { return player != null && !player.equals(who) && System.nanoTime() - beat <= 15e9; }
    private void sit(String who, boolean kept) { player = who; state = ""; list = given = null; idleAt = 0; for (In i : open) i.cut = true; notes = kept; fresh = true; }
    private String system() { early = com.claudemod.director.Modpack.compared() ? null : com.claudemod.director.Modpack.game(); return Tools.system(name); }
    /** A program of another make: see above. */
    private void guest(HttpExchange x, String session, String body) throws IOException {
        String verb = x.getRequestMethod(), who = "mcp " + session; if (verb.equals("DELETE")) { synchronized (Door.class) { if (who.equals(player)) player = null; } send(x, 200, null); return; }
        if (!verb.equals("POST")) { send(x, 405, null); return; }
        JsonObject q; try { q = JsonParser.parseString(body).getAsJsonObject(); } catch (RuntimeException e) { send(x, 400, error(null, -32700, "that isn't one JSON-RPC message")); return; }
        String method = q.has("method") ? q.get("method").getAsString() : "";
        if (method.equals("initialize")) { if (q.get("params") instanceof JsonObject in && in.get("clientInfo") instanceof JsonObject i && i.has("name") && other(i.get("name").getAsString()) instanceof String no) { send(x, 200, error(q.get("id"), -32000, no)); return; } if (taken(who)) { send(x, 200, error(q.get("id"), -32000, BUSY)); return; } x.getResponseHeaders().set("Mcp-Session-Id", java.util.UUID.randomUUID().toString()); }
        else if (session == null) { send(x, 400, error(q.get("id"), -32600, "no session: begin with `initialize`")); return; } // (one that tries the protocol of 2026-07-28 first goes back to `initialize` on this)
        else if (method.equals("tools/call")) {
            boolean no; synchronized (Door.class) { no = taken(who); if (!no) { if (!who.equals(player)) { sit(who, true); ClaudeMod.LOGGER.info("[Claude mind] a program of another make sat down (MCP)"); } beat = System.nanoTime(); } }
            if (no) { In i = new In(0, "", true, "", "", null); i.reply(BUSY, true); send(x, 200, rpc(q.get("id"), "result", i.out.join()).toString()); return; }
        }
        mcp(x, q, true);
    }
    /** It (a guest, or another maker's program that play.mjs runs: no toolUseId) never says which calls were one answer: those that are open together are, as it waits for all of them before the next. And words alone don't end its turn, so there is always more in it than those. */
    private synchronized void together(In c) {
        Map<String, String> a = new java.util.LinkedHashMap<>(); if (!answers.isEmpty() && open.stream().anyMatch(i -> !i.cut)) a.putAll(answers.pollFirst()); a.put("", "wait"); a.put(c.id, c.name); answers.addFirst(a); while (answers.size() > 20) answers.pollLast(); open.add(c);
    }
    private static void send(HttpExchange x, int code, String json) throws IOException {
        byte[] b = json == null ? new byte[0] : json.getBytes(StandardCharsets.UTF_8); if (b.length > 0) x.getResponseHeaders().set("Content-Type", "application/json");
        x.sendResponseHeaders(code, b.length == 0 ? -1 : b.length); if (b.length > 0) x.getResponseBody().write(b);
    }
    private static JsonObject rpc(JsonElement id, String key, JsonElement value) { JsonObject o = new JsonObject(); o.addProperty("jsonrpc", "2.0"); if (id != null) o.add("id", id); o.add(key, value); return o; }

    private static String error(JsonElement id, int code, String words) { JsonObject e = new JsonObject(); e.addProperty("code", code); e.addProperty("message", words); return rpc(id, "error", e).toString(); }

    private void mcp(HttpExchange x, JsonObject q, boolean guest) throws IOException {
        JsonElement id = q.get("id"); JsonObject in = q.has("params") ? q.getAsJsonObject("params") : new JsonObject(); String method = q.has("method") ? q.get("method").getAsString() : "";
        if (id == null) { if (method.equals("notifications/cancelled") && in.has("requestId")) for (In i : open) if (i.as.equals(in.get("requestId").getAsString())) i.cut = true; send(x, 202, null); return; }
        switch (method) {
            case "initialize" -> { JsonObject r = new JsonObject(), c = new JsonObject(), s = new JsonObject(); String v = in.has("protocolVersion") ? in.get("protocolVersion").getAsString() : ""; r.addProperty("protocolVersion", Set.of("2024-11-05", "2025-03-26", "2025-06-18").contains(v) ? v : "2025-11-25"); if (guest) r.addProperty("instructions", system() + ALONE); c.add("tools", new JsonObject()); r.add("capabilities", c); s.addProperty("name", "game"); s.addProperty("version", "1"); r.add("serverInfo", s); send(x, 200, rpc(id, "result", r).toString()); }
            case "ping" -> send(x, 200, rpc(id, "result", new JsonObject()).toString());
            case "tools/list" -> { JsonObject r = new JsonObject(); r.add("tools", tools(guest)); send(x, 200, rpc(id, "result", r).toString()); }
            case "tools/call" -> {
                JsonObject meta = in.has("_meta") ? in.getAsJsonObject("_meta") : new JsonObject(); JsonElement p = meta.get("progressToken"), use = meta.get("claudecode/toolUseId"); long n; synchronized (Door.class) { n = ++count; } // (a guest's ids may be words)
                In c = new In(guest ? n : id.getAsLong(), id.getAsString(), guest, guest || use == null ? "call" + n : use.getAsString(), in.get("name").getAsString(), in.has("arguments") && in.get("arguments").isJsonObject() ? in.getAsJsonObject("arguments") : new JsonObject());
                x.getResponseHeaders().set("Content-Type", "text/event-stream"); x.sendResponseHeaders(200, 0); var out = x.getResponseBody(); idleAt = 0; if (guest || use == null) together(c); else open.add(c); calls.add(c);
                try {
                    for (int k = 1; ; k++) { // (told every ten seconds that it's still going: a silent call is given up on)
                        if (p == null) out.write(": \n\n".getBytes(StandardCharsets.UTF_8)); else { JsonObject g = new JsonObject(); g.add("progressToken", p); g.addProperty("progress", k); JsonObject o = rpc(null, "params", g); o.addProperty("method", "notifications/progress"); event(out, o); }
                        out.flush();
                        try { event(out, rpc(id, "result", c.out.get(10, TimeUnit.SECONDS))); out.flush(); return; } catch (TimeoutException e) { if (guest) { beat = System.nanoTime(); if (k == 5) { c.cut = true; calls.remove(c); c.reply("failed: no answer from the game in 50 seconds: it's paused, or far behind. What had begun goes on when it does.", true); } } }
                    }
                } catch (IOException e) { c.cut = true; ClaudeMod.LOGGER.info("[Claude mind] he stopped waiting for {}", c.name);
                } catch (InterruptedException | java.util.concurrent.ExecutionException e) { Thread.currentThread().interrupt();
                } finally { open.remove(c); }
            }
            default -> send(x, 200, error(id, -32601, "no such method"));
        }
    }
    private static void event(java.io.OutputStream out, JsonObject o) throws IOException { out.write(("event: message\ndata: " + o + "\n\n").getBytes(StandardCharsets.UTF_8)); }
    /** The API's tools as MCP lists them. All of them may run side by side: what has to wait for his hands is Session's to know (`readOnlyHint` says so to Claude Code; a guest's own program asks its user as it sees fit). The API's own `wait` becomes one of ours. */
    private static JsonArray tools(boolean guest) {
        JsonArray a = new JsonArray();
        for (JsonElement e : Tools.schemas()) { JsonObject t = e.getAsJsonObject(); if (!t.has("input_schema")) t = JsonParser.parseString("{\"name\":\"wait\",\"description\":\"Let time pass. It comes back as soon as something happens that you should hear, and after " + (guest ? GUEST + " seconds at the latest. Nobody wakes you once your turn has ended: as long as you play, call this again each time it comes back and there's nothing to do." : "four minutes at the latest.") + " What you call behind it in the same answer begins when its time is up; if it comes back before that, it isn't begun.\",\"input_schema\":{\"type\":\"object\",\"properties\":{\"timeout_seconds\":{\"type\":\"integer\",\"description\":\"come back after this long even if nothing has happened\"}}}}").getAsJsonObject();
            t.add("inputSchema", t.remove("input_schema")); if (!guest) { JsonObject n = new JsonObject(); n.addProperty("readOnlyHint", true); t.add("annotations", n); } a.add(t); }
        return a;
    }
}
