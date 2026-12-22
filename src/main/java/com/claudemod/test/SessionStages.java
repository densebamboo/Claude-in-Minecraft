package com.claudemod.test;

import com.claudemod.Config;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Mind;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Stage 2958: a Claude Code session is his mind (mind = session). A stand-in comes in by the same door as the real one, over HTTP: nobody without the token, one at a time.
 * Asked something, he goes; their next line reaches him in the middle of the walk, and he turns round. The session dies on a job: the job ends, whoever speaks
 * is told nobody is there, and the next session hears all of it. Then to the API and back, with no restart. It runs at the game's own pace: the door knows seconds, not ticks.
 */
final class SessionStages {
    private static Seat one, two; private static int step, at; private static long last; private static CompletableFuture<String> next, call, more; private static String[] was; private static BlockPos was2; private static java.util.List<ServerPlayer> out = java.util.List.of();
    private static final StringBuilder api = new StringBuilder();

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return st2958(stage, t, c, h, level, mock); }
        catch (AssertionError | RuntimeException e) { end(c); throw e instanceof AssertionError a ? a : new AssertionError(e.toString(), e); }
    }
    private static void end(ClaudeEntity c) { Mind.testHead = null; if (c.mind != null) c.mind.close(); c.mind = null; if (one != null) one.live = false; if (two != null) two.live = false; one = two = null; for (ServerPlayer p : out) AloneStages.listed(p.serverLevel(), p, true); out = java.util.List.of(); if (was != null) { Config.HEAD.set(was[0]); Config.MIND.set(was[1]); Config.MIND_LISTEN.set(was[2]); was = null; } }

    private static boolean st2958(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { Thread.sleep(Math.max(0, 48 - (System.nanoTime() - last) / 1_000_000)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } last = System.nanoTime();
        BlockPos o = new BlockPos(53154, 160, 55950), far = o.offset(14, 0, 0), back = o.offset(-6, 0, 0); String who = mock[0] == null ? "" : mock[0].getGameProfile().getName();
        if (t[0] == 1) { step = 0; at = 0; api.setLength(0); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o); ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 16); c.mind = null; c.jobs.clear(); }
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 5.5, 180f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position());
            was = new String[] {Config.HEAD.get(), Config.MIND.get(), Config.MIND_LISTEN.get()}; Config.HEAD.set("mind"); Config.MIND.set("session"); Config.MIND_LISTEN.set("127.0.0.1:0"); }
        if (t[0] < 20) return true; at++;
        ClaudeBodyTest.check(at < 20 * 40, "stuck at step " + step + ": next " + show(next) + ", call " + show(call) + ", he's on " + c.currentTask + " at " + c.blockPosition());
        switch (step) {
            case 0 -> { if (!Files.exists(file())) return true; ClaudeBodyTest.check(c.mind.gone() != null && c.mind.gone().contains("no session"), "nobody is there, and he can think: " + c.mind.gone());
                one = new Seat(); two = new Seat(); String token = one.token; one.token = "guessed"; ClaudeBodyTest.check(one.post("/start", "").join().startsWith("401"), "in without the token"); one.token = token;
                String s = one.post("/start", "").join(); ClaudeBodyTest.check(s.startsWith("200") && s.contains("You are Claude, and you're playing Minecraft") && s.contains(Config.MIND_MODEL.get()), "taking the seat: " + s);
                ClaudeBodyTest.check(two.post("/start", "").join().startsWith("409"), "a second session got in beside the first"); one.beat();
                String l = one.rpc("tools/list", "{}").join(); for (String n : new String[] {"look", "go", "stop", "wait", "skill"}) ClaudeBodyTest.check(l.contains("\"name\":\"" + n + "\""), "his tools have no " + n + ": " + l); ClaudeBodyTest.check(l.contains("inputSchema") && !l.contains("input_schema") && !l.contains("wait_2026"), "his tools aren't MCP's: " + l);
                next = one.next(); step(1); }
            case 1 -> { if (at == 10) ClaudeBodyTest.check(!next.isDone(), "woken with nothing to say: " + show(next)); if (at == 12) ChatListener.respond(mock[0], "go over there", false); if (!next.isDone()) return true;
                String n = next.join(); ClaudeBodyTest.check(n.contains("[session] You've just come into this body. You're in the game") && n.contains(who + ", who you're with, says: \\\"go over there\\\""), "his turn began with: " + n); ClaudeBodyTest.check(c.mind.gone() == null, "there, and said not to be: " + c.mind.gone());
                call = one.tool("go", "{\"to\":\"" + xyz(far) + "\",\"why\":\"they asked\"}"); more = one.tool("look", "{}"); one.ends(); step(2); }
            case 2 -> { // the point of it all: their words in the middle of his walk
                if (at < 20) { ClaudeBodyTest.check(!call.isDone(), "the walk's call came back at once: " + show(call)); return true; } if (at == 20) { ClaudeBodyTest.check(c.blockPosition().distSqr(o) > 4, "he hasn't set off: " + c.blockPosition()); ChatListener.respond(mock[0], "wait, come back here", false); }
                if (!call.isDone() || !more.isDone()) { ClaudeBodyTest.check(at < 32, "their words took more than half a second to reach him"); return true; } // (both: the words come with the last of the two)
                String r = show(call) + show(more); ClaudeBodyTest.check(r.contains("is still running") && r.contains("says: \\\"wait, come back here\\\"") && r.contains("notifications/progress"), "what the walk's call came back with: " + r); ClaudeBodyTest.check(c.blockPosition().distSqr(far) > 9, "he was there already");
                // (the dragon run of 12-22, start 7: 18 of 75 looks came back "Not begun yet", up to 31 s after he asked, most of them among blazes)
                ClaudeBodyTest.check(show(more).contains("You're at ") && !show(more).contains("Not begun yet"), "a look behind his walk, and their words broke in: " + show(more));
                more = one.tool("stop", "{}"); call = one.tool("go", "{\"to\":\"" + xyz(back) + "\"}"); one.ends(); step(3); }
            case 3 -> { if (!call.isDone() || !more.isDone()) return true; ClaudeBodyTest.check(more.join().contains("Stopped: go"), "stop said " + show(more)); if (call.join().contains("still running")) { if (c.blockPosition().distSqr(back) > 9) return true; } else ClaudeBodyTest.check(call.join().contains("It is over"), "the way back: " + show(call));
                ClaudeBodyTest.check(c.blockPosition().distSqr(back) <= 9, "he is at " + c.blockPosition() + ", not back at " + back); more = one.tool("say", "{\"text\":\"write to some.one+x@example.com\"}"); one.ends(); step(4); } // (what Claude Code tells a session of the account it runs on is said to nobody)
            case 4 -> { if (at == 20) { ClaudeBodyTest.check(show(more).contains("failed: there's an e-mail address in it") && !show(more).contains("example.com"), "an address in chat: " + show(more)); call = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); one.ends(); }
                if (at == 56) { more = one.tool("stop", "{}"); call = one.tool("go", "{\"to\":\"" + xyz(back) + "\"}"); one.ends(); } // (his own stop is no news: the call after it stays open)
                if (at == 66) { ClaudeBodyTest.check(show(more).contains("Stopped: go") && !call.isDone(), "stop said " + show(more) + ", and the call after it came back: " + show(call)); more = one.tool("stop", "{}"); one.ends(); }
                // (a real session, scene 12: words and a look in one answer, and he stood there nine seconds: the look was back, the words were still held open)
                if (at == 70) { call = one.tool("say", "{\"text\":\"hm\"}"); more = one.tool("look", "{}"); one.ends(); } if (at == 85) ClaudeBodyTest.check(call.isDone() && more.isDone(), "words beside a look: " + show(call) + "; " + show(more));
                if (at == 86) { more = one.tool("look", "{}"); call = one.tool("wait", "{}"); one.ends(); } if (at == 100) ClaudeBodyTest.check(call.isDone() && more.isDone(), "a wait beside a look: " + show(more) + "; " + show(call));
                if (at == 101) { call = one.tool("say", "{\"text\":\"ok\"}"); one.ends(); } if (at == 130) { ClaudeBodyTest.check(!call.isDone(), "words alone, and he is asked again: " + show(call)); ChatListener.respond(mock[0], "you ok?", false); } if (at == 145) ClaudeBodyTest.check(show(call).contains("you ok?"), "their next line, on his open words: " + show(call));
                // (the dragon run of 12-22: every wait of an answer came back "Something happened.", and the next answer had one more of them, up to six)
                if (at == 146) { call = one.tool("wait", "{}"); more = one.tool("wait", "{}"); one.ends(); } if (at == 156) { ClaudeBodyTest.check(!call.isDone() && show(more).contains("You're waiting already"), "a second wait beside the first: " + show(call) + "; " + show(more)); ChatListener.respond(mock[0], "still there?", false); } if (at == 166) ClaudeBodyTest.check(show(call).contains("still there?"), "their next line, on his wait: " + show(call));
                // (death 1 of the dragon run, 12-22 06:10:01: five blocks he meant to set against the lava came to his hands after he was back, 650 blocks off in another world)
                if (at == 170) { call = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); more = one.tool("go", "{\"to\":\"" + xyz(back) + "\"}"); one.ends(); } if (at == 180) c.justRespawned = true;
                if (at == 190) { ClaudeBodyTest.check(show(more).contains("You died before `go") && (show(call) + show(more)).contains("and came back"), "he died with a call waiting behind his walk, and it came back: " + show(more) + "; the walk: " + show(call)); more = one.tool("stop", "{}"); one.ends(); }
                if (at == 200) { was2 = c.blockPosition(); c.justRespawned = true; } if (at == 203) { call = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); more = one.tool("go", "{\"to\":\"" + xyz(back) + "\"}"); one.ends(); }
                if (at == 225) ClaudeBodyTest.check(show(call).contains("You died before `go") && show(more).contains("You died before `go") && c.blockPosition().distSqr(was2) <= 2, "an answer he began before he died, run by the one who came back: " + show(call) + "; " + show(more) + "; he's at " + c.blockPosition() + ", was at " + was2);
                if (at < 230) return true; call = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); one.ends(); step(5); }
            case 5 -> { if (at == 10) one.die(); if (at < 10 || c.mind.gone() == null) return true; ClaudeBodyTest.check(c.mind.gone().contains("no session"), c.mind.gone()); // (dead in the middle of a job: 15 s of silence)
                if (c.blockPosition().distSqr(far) > 9) return true; ChatListener.respond(mock[0], "hello?", false); step(6); }
            case 6 -> { if (at < 10) return true; ClaudeBodyTest.check(two.post("/start", "").join().startsWith("200"), "the empty seat was refused"); two.beat(); next = two.next(); step(7); }
            case 7 -> { if (!next.isDone()) return true; String n = next.join(); ClaudeBodyTest.check(n.contains("You've just come into this body") && n.contains("hello?") && n.contains("(go " ) | n.contains(" to " + xyz(far)) && n.contains("It is over"), "the next session was told: " + n);
                Mind.testHead = rq -> { api.append(rq.get("messages")); return JsonParser.parseString("{\"stop_reason\":\"end_turn\",\"content\":[]}").getAsJsonObject(); }; step(8); } // (to the API)
            case 8 -> { if (at == 10) ChatListener.respond(mock[0], "you there", false); if (at < 30) return true; ClaudeBodyTest.check(api.toString().contains("Another mind had your body till now") && api.toString().contains("you there"), "the API was told: " + api); ClaudeBodyTest.check(!Files.exists(file()), "the door is still open with the API as his mind");
                Mind.testHead = null; two.live = false; step(9); }
            case 9 -> { if (!Files.exists(file()) || at < 5) return true; if (at < 100) { at = 100; two.find(); ClaudeBodyTest.check(two.post("/start", "notes").join().startsWith("200"), "the seat was refused after the door opened again"); two.live = true; two.beat(); next = two.next(); } ClaudeBodyTest.check(at < 160, "back with his notes and nobody has spoken, so he stands there"); if (!next.isDone()) return true; // (and back to the session that was there. The dragon run 12-22 04:35:46: a minute of nothing after a restart)
                String n = next.join(); ClaudeBodyTest.check(n.contains("You've just come into this body. You're in the game") && n.indexOf("[session]") == n.lastIndexOf("[session]"), "back with the session, it was told: " + n);
                next = two.next(); out = level.getServer().getPlayerList().getPlayers().stream().filter(p -> !(p instanceof ClaudeEntity)).toList(); for (ServerPlayer p : out) AloneStages.listed(level, p, false); step(10); }
            // (rr-audit 12-22 03:26: nobody on, he rests, and the line from his builder before a restart lay there unread)
            case 10 -> { if (at < 30) return true; if (at == 30) { ClaudeBodyTest.check(show(next).contains("Nobody else is on now"), "everybody left, and he heard: " + show(next)); next = two.next(); c.tickCount += 20 * 300; } if (at == 100) { ClaudeBodyTest.check(!next.isDone(), "at rest, and woken by nothing: " + show(next)); two.post("/ask", "write down your notes"); }
                if (at < 140) return true; ClaudeBodyTest.check(show(next).contains("[builder] write down your notes"), "at rest, two seconds after his builder's line: " + show(next)); call = two.tool("look", "{}"); two.ends(); step(11); }
            case 11 -> { if (at == 20) { ClaudeBodyTest.check(show(call).contains("You're at"), "awake for his builder, his look came back: " + show(call)); next = two.next(); c.tickCount += 20 * 60; call = two.tool("look", "{}"); two.ends(); } // (a minute, as when he's hurt)
                if (at < 40) return true; ClaudeBodyTest.check(show(call).contains("nobody else is on"), "a minute later he doesn't rest again: " + show(call));
                end(c); ClaudeBodyTest.check(!Files.exists(file()), "the door stays open after him"); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "a session played him: their words reached him mid-walk and he turned round; it died on a job and the next one heard how it went; to the API and back; at rest with nobody on, his builder's line woke him for a minute"); }
            default -> { }
        }
        return true;
    }
    private static void step(int n) { step = n; at = 0; }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    private static String show(CompletableFuture<String> f) { return f == null ? "none" : f.isDone() ? f.join() : "open"; }
    private static Path file() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("claude-mind-session.json"); }

    /** Someone at the door, as tools/mind/play.mjs and Claude Code are. */
    private static final class Seat {
        private static final HttpClient HTTP = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        private final StringBuilder calls = new StringBuilder(); String url, token; final String me = java.util.UUID.randomUUID().toString(); volatile boolean live = true; private int id;
        Seat() { find(); }
        void find() { try { JsonObject j = JsonParser.parseString(Files.readString(file())).getAsJsonObject(); url = j.get("url").getAsString(); token = j.get("token").getAsString(); } catch (java.io.IOException e) { throw new AssertionError("no address to come in at", e); } }
        CompletableFuture<String> post(String path, String body) {
            HttpRequest r = HttpRequest.newBuilder(URI.create(url + path)).header("Authorization", "Bearer " + token).header("X-Player", me).POST(HttpRequest.BodyPublishers.ofString(body)).build();
            return HTTP.sendAsync(r, HttpResponse.BodyHandlers.ofString()).thenApply(a -> a.statusCode() + " " + a.body()).exceptionally(e -> "gone: " + e);
        }
        CompletableFuture<String> rpc(String method, String params) { return post("/mcp", "{\"jsonrpc\":\"2.0\",\"id\":" + ++id + ",\"method\":\"" + method + "\",\"params\":" + params + "}"); }
        CompletableFuture<String> tool(String name, String args) { String was = calls.toString(); calls.append(was.isEmpty() ? "" : ",").append("\"" + me.substring(0, 6)).append(id).append("\":\"").append(name).append("\""); return rpc("tools/call", "{\"name\":\"" + name + "\",\"arguments\":" + args + ",\"_meta\":{\"claudecode/toolUseId\":\"" + me.substring(0, 6) + id + "\",\"progressToken\":" + id + "}}"); }
        /** The calls since the last time were one answer, and it's complete. */
        void ends() { post("/answer", "{" + calls + "}"); calls.setLength(0); }
        /** What begins his next turn: asked again while there's nothing. */
        CompletableFuture<String> next() { return post("/next", "").thenCompose(s -> s.startsWith("204") && live ? next() : CompletableFuture.completedFuture(s)); }
        void beat() { Thread w = new Thread(() -> { while (live) { post("/beat", ""); try { Thread.sleep(3000); } catch (InterruptedException e) { return; } } }, "a session's beat"); w.setDaemon(true); w.start(); }
        void die() { live = false; }
    }
}
