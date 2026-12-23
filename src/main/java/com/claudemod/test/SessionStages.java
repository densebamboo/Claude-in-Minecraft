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
        try { return stage[0] == 3117 ? st3117(stage, t, c, h, level, mock) : stage[0] == 3118 ? st3118(stage, t, c, h, level, mock) : st2958(stage, t, c, h, level, mock); }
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
            case 6 -> { if (at < 100 && !next.isDone()) return true; String b = show(call).replace("\n", " "), n = show(next); int stood = still, asked = answers; end(c); ClaudeBodyTest.hEnd(c, level, o);
                ClaudeBodyTest.check(stood <= 4, "two walks in a row, and no key held for " + stood + " ticks in between; " + asked + " answers. He heard " + told + " and " + b); ClaudeBodyTest.check(asked == 3, asked + " answers for two walks");
                ClaudeBodyTest.check(told.contains("left on job 1, nothing after it") && b.contains("[body] Job 1 ") && b.contains("It is done") && b.contains("left on job 2"), "he heard " + told + " and " + b); ClaudeBodyTest.check(n.contains("It is done"), "the last walk is over, and he heard: " + n);
                ClaudeBodyTest.pass(stage, t, "two walks in a row with 5 s of thought for each answer: " + stood + " ticks with no key, " + asked + " answers"); }
        }
        return true;
    }
    private static void fire(ServerLevel level, BlockPos o, net.minecraft.world.item.Item in) { var f = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(o.offset(-3, 0, 5)); f.setItem(0, new net.minecraft.world.item.ItemStack(in)); f.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL)); }
    private static final java.util.List<String> table = new java.util.ArrayList<>(); private static int near, says;
    /** Stage 3118: how long he's told a job still takes is about right, for each kind that says so; two in a row cost one answer each; and one that fails after all, the next already in line, he hears of at once. */
    private static boolean st3118(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { com.claudemod.body.Body.test = true; step = 0; at = 0; table.clear(); } BlockPos o = MindStages.scene(t, 54700, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-8, 0, 0); if (t[0] < 20) return true;
        String[][] all = {{"go", "\"to\":\"" + xyz(a) + "\""}, {"dig", "\"at\":\"" + xyz(o.offset(10, 0, 4)) + "\""}, {"dig", "\"at\":\"" + xyz(o.offset(4, 0, 4)) + "\",\"to\":\"" + xyz(o.offset(6, 1, 4)) + "\""}, {"collect", "\"what\":\"oak_log\",\"count\":4"},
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
        if (step < 6) { if (job.ended < 0) return true; int took = c.tickCount - job.ended; double real = (at - took - near) / 20.0; table.add(all[step][0] + " " + (near < 0 ? "no word" : says + " s, it was " + real) + (job.trouble() ? " (" + job.result + ")" : "")); ClaudeBodyTest.check(!job.trouble() && near >= 0 && Math.abs(says - real) <= 1.6, "how long it still takes: " + table); }
        else { if (!c.mind.quiet() || c.blockPosition().distSqr(b) > 4) return true; String after = heard.size() < 3 ? "" : heard.get(2);
            if (step == 6) ClaudeBodyTest.check(heard.size() == 4 && after.contains("{a6} Job") && after.contains("It is done") && after.contains("left on job"), "two walks in a row, and he was asked: " + heard); // (the order; the first one's end is near; how it went, with the second one's; the second is over)
            else ClaudeBodyTest.check(after.contains("{a7} Job") && after.contains("not done") && after.contains("{b7 running}"), "the first walk failed with the next in line, and he was asked: " + heard); }
        step++; at = 0; if (step < all.length) return true;
        com.claudemod.body.Body.test = false; MindStages.rules(); MindStages.done(stage, t, c, level, o, "told of an end before it came: " + String.join("; ", table) + ". One answer a job, and a failure at once"); return true;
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
