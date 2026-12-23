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
        try { return stage[0] == 3128 ? st3128(stage, t, c, h, level, mock) : stage[0] == 3126 ? st3126(stage, t, c, h, level, mock) : stage[0] == 3125 ? st3125(stage, t, c, h, level, mock) : stage[0] == 3124 ? st3124(stage, t, c, h, level, mock) : stage[0] == 3117 ? st3117(stage, t, c, h, level, mock) : stage[0] == 3118 ? st3118(stage, t, c, h, level, mock) : stage[0] == 3119 ? st3119(stage, t, c, h, level, mock) : stage[0] == 3120 ? st3120(stage, t, c, h, level, mock) : stage[0] == 3121 ? st3121(stage, t, c, h, level, mock) : stage[0] == 3122 ? st3122(stage, t, c, h, level, mock) : stage[0] == 3123 ? st3123(stage, t, c, h, level, mock) : st2958(stage, t, c, h, level, mock); }
        catch (AssertionError | RuntimeException e) { end(c); throw e instanceof AssertionError a ? a : new AssertionError(e.toString(), e); }
    }
    private static void end(ClaudeEntity c) { Mind.testHead = null; com.claudemod.body.Body.test = false; if (c.mind != null) c.mind.close(); c.mind = null; if (one != null) one.live = false; if (two != null) two.live = false; one = two = null; for (ServerPlayer p : out) AloneStages.listed(p.serverLevel(), p, true); out = java.util.List.of(); if (was != null) { Config.HEAD.set(was[0]); Config.MIND.set(was[1]); Config.MIND_LISTEN.set(was[2]); was = null; } }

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
    private static int answers, still, from; private static String told;
    /** 5 s after something reached him his answer is there. */
    private static boolean thought() { if (from == 0) from = at; if (at - from < 100) return false; from = 0; answers++; return true; }
    /**
     * Stage 3117 (the user 12-22, "he should be able to multitask to avoid lag time"; in the dragon run his hands had nothing for 19 of 148 minutes while he thought): two walks one after the other,
     * and a mind that takes 5 s for each answer. He hears of the end before it's there, what he calls then waits behind the walk, and his feet never stand. No more answers than without it.
     */
    private static boolean st3117(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { Thread.sleep(Math.max(0, 48 - (System.nanoTime() - last) / 1_000_000)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } last = System.nanoTime();
        BlockPos o = new BlockPos(53154, 160, 54900), far = o.offset(60, 0, 0);
        if (t[0] == 1) { step = at = answers = still = from = 0; told = ""; ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 16); c.mind = null; c.jobs.clear();
            for (BlockPos q : BlockPos.betweenClosed(o.offset(17, -1, -2), o.offset(63, 4, 2))) level.setBlock(q, (q.getY() < o.getY() ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16); }
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 5.5, 180f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); com.claudemod.body.Body.test = true;
            was = new String[] {Config.HEAD.get(), Config.MIND.get(), Config.MIND_LISTEN.get()}; Config.HEAD.set("mind"); Config.MIND.set("session"); Config.MIND_LISTEN.set("127.0.0.1:0"); }
        if (t[0] < 20) return true; at++; var keys = com.claudemod.body.Body.of(c).keys;
        ClaudeBodyTest.check(at < 20 * 40, "stuck at step " + step + ": call " + show(call) + ", he's at " + c.blockPosition());
        if (step > 2 && !(step > 4 && c.blockPosition().distSqr(o) <= 4) && keys.walk.lengthSqr() < 1e-6 && !keys.jump) still++;
        switch (step) {
            case 0 -> { if (!Files.exists(file())) return true; one = new Seat(); ClaudeBodyTest.check(one.post("/start", "").join().startsWith("200"), "the seat was refused"); one.beat(); next = one.next(); ChatListener.respond(mock[0], "run over there and back", false); step(1); }
            case 1 -> { if (next.isDone() && thought()) { call = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); one.ends(); step(2); } }
            case 2 -> { if (c.blockPosition().distSqr(o) > 9) step(3); }
            case 3 -> { if (call.isDone() && thought()) { told = show(call).replace("\n", " "); call = one.tool("go", "{\"to\":\"" + xyz(o) + "\"}"); one.ends(); step(4); } }
            case 4 -> { if (c.blockPosition().distSqr(far) <= 4) step(5); }
            case 5 -> { if (call.isDone() && thought()) { next = one.next(); step(6); } } // (nothing more to do: his turn ends)
            case 6 -> { if (at < 100 && !next.isDone()) return true; next = CompletableFuture.completedFuture(show(call).replace("\n", " ") + "|" + show(next)); // (two calls in one answer, and the first can't be: the other never begins)
                call = one.tool("craft", "{\"item\":\"diamond_pickaxe\"}"); step(7); }
            case 7 -> { if (at == 10) { ClaudeBodyTest.check(call.isDone(), "setup: the craft that can't be isn't over yet: " + show(call)); more = one.tool("go", "{\"to\":\"" + xyz(far) + "\"}"); one.ends(); } if (at < 40) return true; String[] w = next.join().split("\\|", 2); String b = w[0], n = w[1], fell = show(call) + show(more); int stood = still, asked = answers, jobs = c.jobs.size(); end(c); ClaudeBodyTest.hEnd(c, level, o);
                ClaudeBodyTest.check(stood <= 4, "two walks in a row, and no key held for " + stood + " ticks in between; " + asked + " answers. He heard " + told + " and " + b); ClaudeBodyTest.check(asked == 3, asked + " answers for two walks");
                ClaudeBodyTest.check(told.contains("left on job 1, nothing after it") && b.contains("[body] Job 1 ") && b.contains("It is done") && b.contains("left on job 2"), "he heard " + told + " and " + b); ClaudeBodyTest.check(n.contains("It is done"), "the last walk is over, and he heard: " + n);
                ClaudeBodyTest.check(fell.contains("fell away") && fell.contains("diamond_pickaxe"), "a craft that can't be with a walk behind it in one answer: " + jobs + " jobs, and he heard " + fell);
                ClaudeBodyTest.pass(stage, t, "two walks in a row with 5 s of thought for each answer: " + stood + " ticks with no key, " + asked + " answers"); }
        }
        return true;
    }
    private static void fire(ServerLevel level, BlockPos o, net.minecraft.world.item.Item in) { var f = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(o.offset(-3, 0, 5)); f.setItem(0, new net.minecraft.world.item.ItemStack(in)); f.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL)); }
    private static final java.util.List<String> table = new java.util.ArrayList<>(); private static int near, says;
    /** Stage 3118: how long he's told a job still takes is about right, for each kind that says so; two in a row cost one answer each; and one that fails after all, the next already in line, he hears of at once. */
    private static boolean st3118(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; step = 0; at = 0; table.clear(); } BlockPos o = MindStages.scene(t, 54700, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-8, 0, 0); if (t[0] < 20) return true;
        String[][] all = {{"go", "\"to\":\"" + xyz(a) + "\""}, {"dig", "\"at\":\"" + xyz(o.offset(10, 0, 4)) + "\""}, {"dig", "\"at\":\"" + xyz(o.offset(4, 0, 4)) + "\",\"to\":\"" + xyz(o.offset(6, 1, 4)) + "\""}, {"collect", "\"what\":\"oak_log\",\"count\":4,\"theirs\":true"},
            {"pick_up", "\"what\":\"diamond\""}, {"smelt", "\"item\":\"raw_iron\",\"fuel\":\"coal\""}, {"go", "\"to\":\"" + xyz(a) + "\""}, {"go", "\"to\":\"" + xyz(a) + "\""}};
        if (t[0] == 20) { MindStages.lead(said -> { for (int i = 0; i < all.length; i++) if (said.contains("number " + i)) return MindStages.call("a" + i, all[i][0], all[i][1]); return step >= 6 && said.contains("left on job") && !said.contains("{b") ? MindStages.call("b" + step, "go", "\"to\":\"" + xyz(b) + "\"") : ""; });
            level.setBlock(o.offset(10, 0, 4), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3); for (int x = 4; x < 7; x++) for (int y = 0; y < 2; y++) level.setBlock(o.offset(x, y, 4), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 3);
            for (int x = 0; x < 4; x++) level.setBlock(o.offset(-6 + 2 * x, 0, -5), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 3); level.setBlock(o.offset(-3, 0, 5), net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState(), 3); }
        if (t[0] < 30) return true; if (at == 0) { if (step == 4) for (int x = 0; x < 2; x++) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, a.getX() - 4 * x, a.getY(), a.getZ() - 9.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND), 0, 0, 0));
            if (step == 5) { c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON)); c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL)); c.teleportTo(o.getX() - 2.5, o.getY(), o.getZ() + 3.5); }
            if (step == 5) { fire(level, o, net.minecraft.world.item.Items.RAW_IRON); c.openMenu((net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(o.offset(-3, 0, 5))); } // (it burns and its window is open: a smelt from the line is asked how long it takes before its first tick)
            if (step >= 6) c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5); near = -1; from = MindStages.api.heard.size(); }
        at++; if (at == 10 && step == 5) { ClaudeBodyTest.check(c.containerMenu instanceof net.minecraft.world.inventory.AbstractFurnaceMenu m && m.isLit() && ((com.claudemod.body.Move) com.claudemod.body.Body.make(c.mind, "smelt", JsonParser.parseString("{\"item\":\"raw_iron\"}").getAsJsonObject())).left(c) < 0, "a smelt that hasn't begun says how long it takes"); fire(level, o, net.minecraft.world.item.Items.AIR); } if (at == 25) ChatListener.respond(mock[0], "please do number " + step, false); if (at < 30) return true;
        var heard = MindStages.api.heard.subList(from, MindStages.api.heard.size()); var job = c.jobs.peekLast(); ClaudeBodyTest.check(at < 20 * 60, all[step][0] + " isn't over after a minute: " + heard);
        if (near < 0 && job != null) for (String s : heard) { var m = java.util.regex.Pattern.compile("About (\\d+) s left on job " + job.id + ", nothing after it").matcher(s); if (m.find()) { near = at; says = Integer.parseInt(m.group(1)); if (step == 7) for (BlockPos q : BlockPos.betweenClosed(a.offset(-1, 0, -1), a.offset(1, 2, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 3); break; } }
        if (step < 6) { if (job.ended < 0) return true; int took = c.tickCount - job.ended; double real = (at - took - near) / 20.0; table.add(all[step][0] + " " + (near < 0 ? "no word" : says + " s, it was " + real) + (job.trouble() ? " (" + job.result + ")" : "")); ClaudeBodyTest.check(!job.trouble() && near >= 0 && Math.abs(says - real) <= 1.6, "how long it still takes: " + table);
            String[] how = {"you'll be at " + xyz(a), "stone at " + xyz(o.offset(10, 0, 4)), " of 6 are clear", " of 4 on you", "1 diamond at ", "0 of 1 done"}, s = String.join(" ", heard).split("left on job " + job.id + ", nothing after it. ", 2); ClaudeBodyTest.check(s.length > 1 && (s[1].startsWith("On track: ") || step == 3 && s[1].startsWith("So far: ")) && s[1].split("\n")[0].contains(how[step]), all[step][0] + ": how it's going, and he heard " + heard); }
        else { if (!c.mind.quiet() || (step == 6 ? c.blockPosition().distSqr(b) > 4 : near < 0 || job.ended < 0)) return true; String after = heard.size() < 3 ? "" : heard.get(2);
            if (step == 6) ClaudeBodyTest.check(heard.size() == 4 && after.contains("{a6} Job") && after.contains("It is done") && after.contains("left on job"), "two walks in a row, and he was asked: " + heard); // (the order; the first one's end is near; how it went, with the second one's; the second is over)
            else ClaudeBodyTest.check(after.contains("{a7} Job") && after.contains("not done") && after.contains("{b7 failed}") && after.contains("fell away"), "the first walk failed with the next in line, and he was asked: " + heard); }
        step++; at = 0; if (step < all.length) return true;
        com.claudemod.body.Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "told of an end before it came: " + String.join("; ", table) + ". One answer a job, and a failure at once"); return true;
    }
    /**
     * Stage 3119 (his own words, 12-22: "I'd line up at once if I knew a queued job gets dropped if the one before fails"): what waits behind a call that failed falls away, and he hears it with the failure: behind one that can't even begin, in the middle of an answer
     * (his `say` with it: he'd have said he got there), and behind a walk he lined it up on later. A look still comes.
     */
    private static boolean st3119(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; step = at = 0; } BlockPos o = MindStages.scene(t, 54500, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-8, 0, 0), z = o.offset(-8, 0, 8); if (t[0] < 20) return true;
        if (t[0] == 20) MindStages.lead(said -> { String go = "\"to\":\"" + xyz(a) + "\"", back = "\"to\":\"" + xyz(z) + "\"";
            return said.contains("number 0") ? MindStages.call("x0", "craft", "\"item\":\"diamond_pickaxe\"") + "," + MindStages.call("y0", "go", back) + "," + MindStages.call("z0", "look", "\"at\":\"me\"")
                : said.contains("number 1") ? MindStages.call("x1", "go", go) + "," + MindStages.call("y1", "go", back) + "," + MindStages.call("z1", "say", "\"text\":\"got there\"")
                : said.contains("number 2") ? MindStages.call("x2", "go", go) : said.contains("after that") ? MindStages.call("y2", "go", back) : ""; });
        if (t[0] < 30) return true; if (at == 0) { for (BlockPos q : BlockPos.betweenClosed(a.offset(-1, 0, -1), a.offset(1, 2, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5); from = MindStages.api.heard.size(); answers = c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id; }
        at++; if (at == 20) ChatListener.respond(mock[0], "please do number " + step + " \uE0C0", false); if (at == 40 && step == 2) ChatListener.respond(mock[0], "and back after that", false);
        if (at == 50 && step > 0) for (BlockPos q : BlockPos.betweenClosed(a.offset(-1, 0, -1), a.offset(1, 2, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.BEDROCK.defaultBlockState(), 3);
        if (at < 60 || !c.mind.quiet() && at < 20 * 40) return true;
        String heard = String.join("\n", MindStages.api.heard.subList(from, MindStages.api.heard.size())), last = MindStages.api.heard.stream().filter(s -> s.contains("{y" + step + " failed}")).findFirst().orElse(""); int jobs = c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id - answers;
        ClaudeBodyTest.check(last.contains("{x" + step) && last.contains("fell away") && !last.contains("{y" + step + " failed} You stopped"), "number " + step + ": the first failed, what waited behind it: " + heard);
        ClaudeBodyTest.check(jobs == 1 && c.blockPosition().distSqr(z) > 25, "number " + step + ": " + jobs + " jobs begun, he's at " + c.blockPosition() + ": " + heard);
        ClaudeBodyTest.check(step != 0 || last.contains("{z0} You're at "), "a look behind it: " + heard); ClaudeBodyTest.check(heard.contains("number " + step + " [gold purse]"), "a picture of a mod's font in their line: " + heard); ClaudeBodyTest.check(!MindStages.said("got there"), "he said he got there: " + heard);
        at = 0; if (++step < 3) return true;
        com.claudemod.body.Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "what waits behind a call that failed falls away, told with it: in one answer, behind a walk, lined up later; a look still comes"); return true;
    }
    private static final int[] rays = new int[2]; private static final java.util.List<String> got = new java.util.ArrayList<>();
    /** Stage 3128 (main's mods on this PC, 12-23 05:01: four ticks of 1.6 to 3.3 s, the server waiting for land a ship's ray had asked for). Him up high with the land ending round him, and each second a bit more of it on its way in, asked for but not there yet: his rays for ships, his line of sight and the word on what stands far off get no land by asking. */
    private static boolean st3128(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; rays[0] = rays[1] = 0; got.clear(); } BlockPos o = MindStages.scene(t, 56100, c, h, level, mock); if (t[0] < 20) return true;
        var land = level.getChunkSource(); var at = new net.minecraft.world.level.ChunkPos(o); int n = t[0] / 20; var next = new net.minecraft.world.level.ChunkPos(at.x + (n % 4 < 2 ? 1 : -1) * (7 + n % 3), at.z + (n % 2 == 0 ? 1 : -1) * (7 + n % 5));
        java.util.function.IntSupplier there = () -> { int k = 0; for (int x = -22; x <= 22; x++) for (int z = -22; z <= 22; z++) if (land.getChunkNow(at.x + x, at.z + z) != null) k++; return k; };
        if (t[0] % 20 == 0) { land.addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, next, 1, next.getWorldPosition()); land.hasChunk(next.x, next.z); land.tick(() -> false, false); if (land.hasChunk(next.x, next.z) && land.getChunkNow(next.x, next.z) == null) rays[1]++; }
        int a = there.getAsInt(); rays[0] += com.claudemod.entity.life.FarSight.shipsForTest(c, level); int b = there.getAsInt(); if (b != a) got.add("the rays for ships " + (b - a));
        com.claudemod.entity.life.Perception.clear(level, c.getEyePosition(), net.minecraft.world.phys.Vec3.atCenterOf(next.getMiddleBlockPosition(165))); a = there.getAsInt(); if (a != b) got.add("a line of sight " + (a - b)); com.claudemod.entity.life.FarSight.standing(c, level); b = there.getAsInt(); if (b != a) got.add("what stands far off " + (b - a));
        if (t[0] < 220) return true; com.claudemod.body.Body.test = false;
        ClaudeBodyTest.check(rays[0] > 300 && rays[1] > 3 && got.isEmpty(), "land got by looking " + got.size() + " times: " + got + "; " + rays[0] + " rays, " + rays[1] + " times land was on its way in"); MindStages.done(stage, t, c, level, o, rays[0] + " rays and " + rays[1] + " times land on its way in, and none of it got by looking"); return true;
    }
    /** Stage 3126 (the audit of 12-23: 11 of 25 deaths on the surface at night, 10 lives ended hurt and too hungry to heal, death 36 after a salmon 50 off): what he knew of all that and wasn't told. Sundown, a job that leads him away, hurt with nothing to eat, and back from a death at night with his things 13 off. */
    private static boolean st3126(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) com.claudemod.body.Body.test = true; BlockPos o = MindStages.scene(t, 55700, c, h, level, mock), at = o.offset(-13, 0, -13), bed = o.offset(-4, 0, 2); if (t[0] < 20) return true;
        if (t[0] == 20) { answers = (int) (level.getDayTime() % 24000); ClaudeBodyTest.basePlatform(level, o, 60); MindStages.lead(said -> said.contains("get that pig") ? MindStages.call("p", "fight", "\"who\":\"pig\"") : ""); c.getInventory().clearContent(); level.setDayTime(10700);
            level.setBlock(bed, net.minecraft.world.level.block.Blocks.RED_BED.defaultBlockState(), 2); level.setBlock(bed.north(), net.minecraft.world.level.block.Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2); c.setRespawnPosition(level.dimension(), bed, 0, true, false);
            var p = new net.minecraft.world.entity.animal.Pig(net.minecraft.world.entity.EntityType.PIG, level); p.setNoAi(true); p.moveTo(o.getX() + 9.5, o.getY(), o.getZ() + 0.5, 0, 0); p.setPersistenceRequired(); level.addFreshEntity(p); MindStages.foes.add(p); }
        var pig = MindStages.foes.get(0); if (t[0] == 100) ChatListener.respond(mock[0], "get that pig", false);
        if (t[0] > 100 && t[0] < 400) { pig.setHealth(10); if (pig.getX() < o.getX() + 45 && pig.distanceTo(c) < 6) pig.teleportTo(pig.getX() + 3, pig.getY(), pig.getZ()); if (t[0] == 399) pig.discard(); }
        if (t[0] < 420) { c.setHealth(20); c.getFoodData().setFoodLevel(20); } if (t[0] == 420) { c.setHealth(9); c.getFoodData().setFoodLevel(6); } if (t[0] == 700) { c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(14000); JobStages.pile(c, level, at, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE)); c.justRespawned = true; }
        if (t[0] < 740) return true; String all = MindStages.api.all(); JobStages.unpile(c, level, at); level.setDayTime(answers); com.claudemod.body.Body.test = false; java.util.List<String> no = new java.util.ArrayList<>();
        String cost = "Out in the open at night something has got at you about every \\d+ s so far, for about \\d+ health each time\\. You know of a bed at [^.]* off";
        for (String[] w : new String[][] {{"sundown", "The sun is going down: dark in \\d+ s\\. On you for a fight: no proper weapon, armor 0\\. " + cost}, {"led away", "Job \\d+ \\(fight[^)]*\\) has led you 3\\d off from where it began, " + xyz(o)}, {"hurt and hungry", "You don't heal: that takes 18 food, you're at 6 and have nothing to eat on you\\. Nor can you sprint"}, {"a death at night", "You died[^\\n]*" + cost}, {"his things", "Your things lie where you died[^\\n]*The way: ~\\d+ s there; nothing known there\\. On you for a fight"}}) { var p = java.util.regex.Pattern.compile(w[1]); long n = MindStages.api.heard.stream().mapToLong(s -> p.matcher(s).results().count()).max().orElse(0); if (n != 1) no.add(w[0] + " (" + n + ")"); } // (a request carries the last ones' words once more: the most in one)
        ClaudeBodyTest.check(no.isEmpty(), "not told once: " + no + "; all: " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, "told what the night has cost, where a job led him, why he doesn't heal, and what fetching his things takes"); return true;
    }
    /** Stage 3125 (the user, 12-23: "he should be able to see from render distance"): what he asks for by name, by spot, what somebody looks at, what he watches for and what's new to him, all of it 60 to 140 off in plain sight, where his eyes ended at 24, 32 or 128. Behind him a wall: what it hides stays hidden. */
    private static boolean st3125(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; step = 0; } BlockPos o = MindStages.scene(t, 55500, c, h, level, mock), wall = o.offset(60, 0, 0), gold = o.offset(50, 0, 30), cow = o.offset(135, 1, -35), mint = o.offset(-20, 0, -50), hid = o.offset(-60, 1, 0), hay = o.offset(40, 0, -22), gem = o.offset(34, 0, 14);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 11, o); if (t[0] < 20) return true; var view = level.getServer().getPlayerList();
        if (t[0] == 20) { answers = view.getViewDistance(); view.setViewDistance(10); ClaudeBodyTest.basePlatform(level, o, 72); String[] at = {"cow", "pig", xyz(wall.above(3)), "stone_bricks"};
            MindStages.lead(said -> { for (int i = 0; i < 4; i++) if (said.contains("number " + i)) return MindStages.call("n" + i, "look", "\"at\":\"" + at[i] + "\""); if (said.contains("look round")) return MindStages.call("r", "look", ""); return said.contains("watch out") ? MindStages.call("w", "look", "\"at\":\"gold_block\",\"watch\":true") : ""; });
            for (BlockPos q : BlockPos.betweenClosed(wall.offset(0, 0, -6), wall.offset(1, 9, 6))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(-50, 0, -14), o.offset(-49, 9, 14))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (var e : java.util.List.of(new net.minecraft.world.entity.animal.Cow(net.minecraft.world.entity.EntityType.COW, level), new net.minecraft.world.entity.animal.Pig(net.minecraft.world.entity.EntityType.PIG, level))) { BlockPos q = e instanceof net.minecraft.world.entity.animal.Cow ? cow : hid; e.setNoAi(true); e.setNoGravity(true); e.moveTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 0, 0); e.setPersistenceRequired(); level.addFreshEntity(e); MindStages.foes.add(e); }
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(gem).inflate(8)).forEach(net.minecraft.world.entity.Entity::discard); var i = new net.minecraft.world.entity.item.ItemEntity(level, gem.getX() + 0.5, gem.getY(), gem.getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND), 0, 0, 0); i.setPickUpDelay(32767); level.addFreshEntity(i); }
        if (t[0] == 40 && ++step < 1200 && MindStages.foes.stream().anyMatch(e -> level.getEntity(e.getUUID()) == null)) { t[0]--; return true; } // (the land out there is still loading)
        if (t[0] == 41) level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, c.getBoundingBox().inflate(200), e -> !MindStages.foes.contains(e)).forEach(net.minecraft.world.entity.Entity::discard); // (the last run's)
        c.setHealth(20); String all = MindStages.api.all(); if (t[0] > 30 && t[0] < 700) { var eye = mock[0].getEyePosition(); var to = net.minecraft.world.phys.Vec3.atCenterOf(wall.offset(0, 4, 5)).subtract(eye); mock[0].setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z))); mock[0].setYHeadRot(mock[0].getYRot()); mock[0].setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()))); }
        if (t[0] >= 60 && t[0] < 300 && t[0] % 60 == 0) ChatListener.respond(mock[0], "number " + (t[0] / 60 - 1), false); if (t[0] == 300) { ChatListener.respond(mock[0], "watch out for gold", false); }
        if (t[0] == 340) for (BlockPos q : BlockPos.betweenClosed(gold.offset(-3, 0, 0), gold.offset(3, 7, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState(), 2); if (t[0] == 420) for (BlockPos q : BlockPos.betweenClosed(mint.offset(-4, 0, 0), mint.offset(4, 8, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.EMERALD_BLOCK.defaultBlockState(), 2); if (t[0] == 320 || t[0] == 440) for (BlockPos q : BlockPos.betweenClosed(hay.offset(0, 0, -3), hay.offset(0, 6, 3))) level.setBlock(q, (t[0] == 320 ? net.minecraft.world.level.block.Blocks.HAY_BLOCK : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2); if (t[0] == 560) ChatListener.respond(mock[0], "look round", false); if (t[0] == 640) ChatListener.respond(mock[0], "anything?", false);
        if (t[0] < 700) return true; view.setViewDistance(answers); com.claudemod.body.Body.test = false; java.util.List<String> no = new java.util.ArrayList<>(); // (all of it at once: each is a place of its own in the code)
        if (!java.util.regex.Pattern.compile("\\{n0} 1 cow about, at [^(]*\\(1[34]\\d off\\)").matcher(all).find()) no.add("a cow 140 off by its name"); if (!all.contains("{n1} No pig in your sight. ")) no.add("no pig, the wall hides it, and he looked as far as he sees");
        if (!all.contains("{n2} " + xyz(wall.above(3)) + ": minecraft:stone_bricks")) no.add("a spot 60 off"); String look = all.replaceFirst("(?s)^.*?\\{r}", ""); if (!look.contains("On the ground: 1 diamond at " + xyz(gem))) no.add("a diamond lying 37 off"); if (!java.util.regex.Pattern.compile("New to your eyes: [^.]*hay_block at").matcher(all).find() || look.replaceFirst("(?s)\\{\\w+}.*", "").contains("hay_block")) no.add("a stack of hay 46 off, seen, then gone and not told of any more"); if (!all.contains("looking at the stone_bricks at ")) no.add("what they look at, 60 off");
        var news = java.util.regex.Pattern.compile("In sight now, what you're watching for: gold_block at [^(]*\\((5\\d|6\\d) off\\)").matcher(all); var gone = news.results().map(java.util.regex.MatchResult::group).collect(java.util.stream.Collectors.toSet()); if (gone.size() != 1) no.add("gold he watches for, 58 off, once: " + gone);
        var a = com.claudemod.mind.Tools.aim(c.mind, com.google.gson.JsonParser.parseString("{\"to\":\"stone_bricks\"}").getAsJsonObject()); if (a.no() != null || a.at().distManhattan(wall) > 20) no.add("`go` to stone_bricks 60 off: " + a);
        if (!java.util.regex.Pattern.compile("New to your eyes: [^.]*emerald_block at [^(]*\\(5\\d off\\)").matcher(all).find()) no.add("a kind of block new to him, 60 off"); ClaudeBodyTest.check(no.isEmpty(), "not so: " + no + "; all: " + all);
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "seen and told as far as his eyes go: by name, by spot, theirs, watched for, new"); return true;
    }
    /** Stage 3124 (rr-audit, 12-23 01:48:24, "wtf is that a colisseum?": an arena of plain stone bricks stood 45 off, and he saw nothing). A look round tells what stands far off that isn't plain land: which way, how far, how big, of what; whichever way his head points, and nothing of what a hill hides or of the trees. */
    private static boolean st3124(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) com.claudemod.body.Body.test = true; BlockPos o = MindStages.scene(t, 55300, c, h, level, mock), a = o.offset(-57, 0, 0), hut = o.offset(8, 0, 44), tree = o.offset(0, 0, -40); if (t[0] == 1) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 7, o); if (t[0] < 20) return true;
        if (t[0] == 20) { MindStages.lead(said -> said.contains("what's that") ? MindStages.call("l", "look", "") : ""); ClaudeBodyTest.basePlatform(level, o, 72);
            for (int y = 0; y < 14; y++) for (int i = -12; i <= 12; i++) for (BlockPos q : java.util.List.of(a.offset(i, y, -12), a.offset(i, y, 12), a.offset(-12, y, i), a.offset(12, y, i))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(hut.offset(-3, 0, -3), hut.offset(3, 4, 3))) level.setBlock(q, net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(hut.offset(-14, 0, -12), hut.offset(14, 14, -8))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(tree.offset(-4, 4, -4), tree.offset(4, 8, 4))) level.setBlock(q, net.minecraft.world.level.block.Blocks.OAK_LEAVES.defaultBlockState(), 2); for (int y = 0; y < 5; y++) level.setBlock(tree.above(y), net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), 2); }
        c.setYRot(-90f); c.setYHeadRot(-90f); c.setXRot(0f); /* (east, his back to the arena) */ if (t[0] == 300) ChatListener.respond(mock[0], "what's that over there", false); if (t[0] < 340) return true; com.claudemod.body.Body.test = false;
        String all = MindStages.api.all(), far = all.replaceFirst("(?s)^.*?Standing further off", "").replaceFirst("(?s)The land further off.*", ""); if (far.equals(all)) far = ""; ClaudeBodyTest.check(all.contains("{l} You're at "), "setup: no look: " + all);
        var m = java.util.regex.Pattern.compile("about (\\d+) blocks west[^;]*?: stone_bricks[^;]*?(\\d+) across and (\\d+) high").matcher(far); ClaudeBodyTest.check(m.find(), "the arena 45 blocks west of him, 25 across and 14 high: \"" + far + "\", all: " + all);
        ClaudeBodyTest.check(Math.abs(Integer.parseInt(m.group(1)) - 45) <= 5 && Integer.parseInt(m.group(2)) >= 20 && Integer.parseInt(m.group(2)) <= 25 && Integer.parseInt(m.group(3)) >= 9 && Integer.parseInt(m.group(3)) <= 14, "how far and how big: " + far);
        ClaudeBodyTest.check(!far.contains("quartz") && !far.contains("oak"), "what a hill hides, or trees: " + far); MindStages.rules(); MindStages.done(stage, t, c, level, o, far); return true;
    }
    /** Stage 3123 (rr-audit, 12-23 01:42): he stood on a house, the user poured water for him 25 down and 11 across, and `look water` was "No water in your sight within 24 blocks" ("wym you cant see it?"). What he asks for he's told of as far as he sees, the nearest first; what's behind something he isn't. */
    private static boolean st3123(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; step = at = 0; table.clear(); } BlockPos o = MindStages.scene(t, 55100, c, h, level, mock), a = o.offset(11, -1, 0), b = o.offset(14, -1, 5), top = o.above(25); if (t[0] < 20) return true;
        if (t[0] == 20) { MindStages.lead(said -> { for (int i = 0; i < 4; i++) if (said.contains("number " + i)) return MindStages.call("w" + i, "look", "\"at\":\"" + (i == 3 ? "sponge" : "water") + "\""); return ""; });
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(1, 24, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); c.teleportTo(top.getX() + 1.5, top.getY(), top.getZ() + 0.5);
            for (BlockPos q : java.util.List.of(a, b)) level.setBlock(q, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2); }
        c.setHealth(20); at++; var view = level.getServer().getPlayerList(); if (at == 10) { from = MindStages.api.heard.size(); if (step == 0) { answers = view.getViewDistance(); view.setViewDistance(10); } if (step > 0) level.setBlock(a.above(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); if (step == 2) level.setBlock(b.above(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); ChatListener.respond(mock[0], "do number " + step, false); } if (at < 40 || !c.mind.quiet() && at < 400) return true; if (step == 3) view.setViewDistance(answers); // (the test server's own is 0)
        String mine = "{w" + step + "}", heard = String.join("\n", MindStages.api.heard.subList(from, MindStages.api.heard.size())).lines().filter(l -> l.startsWith(mine)).collect(java.util.stream.Collectors.joining()); boolean seesA = heard.contains("water in sight at " + xyz(a).replace(" ", ", ")) || heard.contains("water in sight at " + xyz(a)), seesB = heard.contains("in sight at " + xyz(b)) || heard.contains("in sight at " + xyz(b).replace(" ", ", "));
        if (step == 0) ClaudeBodyTest.check(seesA, "water 25 down and 11 across, in plain sight: " + heard); // (the nearer of the two is named first)
        if (step == 1) ClaudeBodyTest.check(!seesA && seesB, "a block over the near one, the far one open: " + heard);
        if (step >= 2) ClaudeBodyTest.check(!heard.contains("in sight at ") && heard.contains("No " + (step == 3 ? "sponge" : "water") + " in your sight") && !heard.contains("within 24"), "none to be seen, and he looked as far as he sees: " + heard);
        at = 0; if (++step < 4) return true; com.claudemod.body.Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "water 27 off told of from the top, the next one 30 off with a block over the first, none under two"); return true;
    }
    /** Stage 3122 (the dragon run of 12-23, 01:14:36, death 33): "about 6 s left" on a walk, then his own backing off took him off its way; nine blocks he wanted round himself stood in line behind it, and as its end was "near" nobody told him: 9 s. The word counts for as long as it said. */
    private static boolean st3122(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; at = still = -1; } BlockPos o = MindStages.scene(t, 54900, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-14, 0, 0); if (t[0] < 20) return true;
        if (t[0] == 20) { c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 9)); MindStages.lead(said -> said.contains("off you go") ? MindStages.call("g", "go", "\"to\":\"" + xyz(a) + "\"")
            : said.contains("left on job 1") ? MindStages.call("p", "place", "\"item\":\"cobblestone\",\"at\":\"" + xyz(b.offset(0, 0, 3)) + "\"") + "," + MindStages.call("q", "place", "\"item\":\"cobblestone\",\"at\":\"" + xyz(b.offset(0, 0, -3)) + "\"") : ""); }
        if (t[0] == 30) ChatListener.respond(mock[0], "off you go", false); if (t[0] < 40) return true; String all = MindStages.api.all(); var word = java.util.regex.Pattern.compile("About (\\d+) s left on job 1").matcher(all);
        if (at < 0 && word.find()) { at = t[0]; from = Integer.parseInt(word.group(1)); } if (at < 0 && t[0] < 400) return true; ClaudeBodyTest.check(at > 0, "setup: no word that the walk ends soon: " + all);
        if (still < 0) c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5); /* (whatever keeps him from it) */ if (still < 0 && all.contains("Not begun yet: it waits for your hands behind job 1")) still = t[0] - at; if (still < 0 && t[0] < at + 20 * (from + 5)) return true; com.claudemod.body.Body.test = false;
        ClaudeBodyTest.check(still >= 20 * from - 10 && still <= 20 * (from + 1) + 15, "the word said " + from + " s, and that his blocks wait he heard after " + still + " ticks: " + all); ClaudeBodyTest.check(all.contains("{p running}") && all.contains("{q running}"), "both of them: " + all);
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "a word of " + from + " s ran out, and he heard after " + still + " ticks that his blocks wait"); return true;
    }
    /** Stage 3121 (his real mind on an iron pickaxe, 12-23): "collect, craft, look" in one answer, and the word that the collecting is about to end never came, as something stood behind it: two seconds with nothing in his hands after each such chain. It comes when all that's behind is done in a moment; what he calls then follows on, and none of those ends asks him again. */
    private static boolean st3121(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; still = -1; } BlockPos o = MindStages.scene(t, 54800, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-8, 0, 0); if (t[0] < 20) return true;
        if (t[0] == 20) { c.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, 2)); MindStages.lead(said -> said.contains("off you go") ? MindStages.call("g", "go", "\"to\":\"" + xyz(a) + "\"") + "," + MindStages.call("p", "craft", "\"item\":\"oak_planks\"") + "," + MindStages.call("l", "look", "\"at\":\"me\"")
            : said.contains("left on job 1") ? MindStages.call("n", "go", "\"to\":\"" + xyz(b) + "\"") : ""); }
        if (t[0] == 30) ChatListener.respond(mock[0], "off you go", false); if (t[0] < 40) return true;
        if (com.claudemod.mind.Job.on(c) == null && c.blockPosition().distSqr(b) > 9) still++; String all = MindStages.api.all(); if (c.blockPosition().distSqr(b) > 4 && t[0] < 20 * 30 || !c.mind.quiet() && t[0] < 20 * 30) return true; com.claudemod.body.Body.test = false;
        ClaudeBodyTest.check(all.contains("left on job 1, and after it only `craft {\"item\":\"oak_planks\"}`") && all.contains("On track: you'll be at " + xyz(a)), "a walk about to end with a craft and a look behind it, and he heard: " + all);
        ClaudeBodyTest.check(still <= 2 && c.blockPosition().distSqr(b) <= 4, "his hands had nothing for " + still + " ticks between, he's at " + c.blockPosition() + ": " + all); int asked = MindStages.api.heard.size();
        ClaudeBodyTest.check(asked <= 5 && all.contains("made 4 oak_planks"), asked + " questions: " + all); MindStages.rules(); MindStages.done(stage, t, c, level, o, "the word comes with a craft and a look behind the job: " + still + " ticks between, " + asked + " questions"); return true;
    }
    /** Stage 3120 (the dragon run of 12-23, 00:39:22, death 28): a hole to hide in at 7 health, and his own "back off below 10" ran him 110 blocks from it before a zombie; for 95 s nobody told him his dig got no turn. He hears it after 8 s of that, and again each time it has doubled. */
    private static boolean st3120(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; at = 0; } BlockPos o = MindStages.scene(t, 54600, c, h, level, mock), hole = o.offset(1, -1, 0); if (t[0] == 11) ClaudeBodyTest.basePlatform(level, o, 40); if (t[0] < 20) return true;
        if (t[0] == 20) MindStages.lead(said -> said.contains("hide") ? MindStages.call("s", "stance", "\"back_off_below\":10,\"hit_back\":false") + "," + MindStages.call("d", "dig", "\"at\":\"" + xyz(hole) + "\",\"to\":\"" + xyz(hole.offset(2, 0, 2)) + "\"") : "");
        if (t[0] == 30) { ChatListener.respond(mock[0], "hide in a hole", false); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0, 0); }
        if (t[0] == 60) { c.setHealth(7); var z = new net.minecraft.world.entity.monster.Husk(net.minecraft.world.entity.EntityType.HUSK, level); z.moveTo(o.getX() - 5.5, o.getY(), o.getZ() + 0.5, 0, 0); z.setPersistenceRequired(); level.addFreshEntity(z); MindStages.foes.add(z); z.setTarget(c); }
        if (t[0] > 60) { MindStages.foes.forEach(m -> m.setTarget(c)); c.setHealth(7); if (com.claudemod.body.Body.of(c).reflex.does != null) at++; }
        if (t[0] < 70 || at < 20 * 40 && t[0] < 20 * 90) return true;
        java.util.List<String> kept = MindStages.api.heard.stream().flatMap(String::lines).filter(s -> s.contains("got no turn")).distinct().toList(); com.claudemod.body.Body.test = false; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] after {} s of his body's own: {}", at / 20, kept);
        ClaudeBodyTest.check(kept.size() >= 2 && kept.size() <= 3, "his body had his feet for " + at / 20 + " s, and of his dig he heard " + kept + "; all: " + MindStages.api.all());
        ClaudeBodyTest.check(kept.get(0).matches(".*[Jj]ob \\d+ \\(dig .*for 8 of its \\d+ s: you back off from it.* blocks from .*On you: husk \\d+ off.*"), "what he heard: " + kept);
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "his order gets no turn, and he hears it: " + kept); return true;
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
