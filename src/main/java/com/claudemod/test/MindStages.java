package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.context.PlayerProfile;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Stages 2977-2989: his one mind's plumbing (mind.Mind, mind.Tools), a scripted head in the API's place. What the real model makes of it is tried in the game, not here. */
final class MindStages {
    private MindStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try {
            return switch (stage[0]) {
                case 2977 -> st2977(stage, t, c, h, level, mock);
                case 2978 -> st2978(stage, t, c, h, level, mock);
                case 2979 -> st2979(stage, t, c, h, level, mock);
                case 2980 -> st2980(stage, t, c, h, level, mock);
                case 2982 -> st2982(stage, t, c, h, level, mock);
                case 2983 -> st2983(stage, t, c, h, level, mock);
                case 2984 -> st2984(stage, t, c, h, level, mock);
                case 2985 -> st2985(stage, t, c, h, level, mock);
                case 2986 -> st2986(stage, t, c, h, level, mock);
                default -> st2981(stage, t, c, h, level, mock);
            };
        } catch (AssertionError e) { Mind.testHead = null; c.mind = null; throw e; }
    }

    /** The API's place: takes each request as the API would (what it would turn away is `wrong`), hands the script the new message's text, sends back its content blocks. */
    private static final class Api implements Function<JsonObject, JsonObject> {
        final Function<String, String> head; final List<String> wrong = new ArrayList<>(), heard = new ArrayList<>(); private JsonArray prev; private String fixed;
        Api(Function<String, String> head) { this.head = head; }
        @Override public JsonObject apply(JsonObject rq) {
            JsonArray m = rq.getAsJsonArray("messages").deepCopy(); String f = rq.get("model") + "" + rq.get("system") + rq.get("tools") + rq.get("output_config") + rq.get("thinking");
            if (fixed != null && !fixed.equals(f)) wrong.add("the fixed part changed: nothing is read from the cache"); fixed = f;
            if (prev != null) { int same = prev.size() - (role(prev, prev.size() - 1).equals("user") ? 1 : 0); for (int i = 0; i < same; i++) if (i >= m.size() || !m.get(i).equals(prev.get(i))) { wrong.add("message " + i + " of the conversation changed"); break; } }
            Map<String, String> calls = new HashMap<>();
            for (int i = 0; i < m.size(); i++) {
                if (!role(m, i).equals(i % 2 == 0 ? "user" : "assistant")) wrong.add("message " + i + " is the " + role(m, i) + "'s"); boolean text = false; JsonArray c = m.get(i).getAsJsonObject().getAsJsonArray("content"); if (c.isEmpty()) wrong.add("message " + i + " is empty");
                List<String> now = new ArrayList<>();
                for (JsonElement e : c) { JsonObject b = e.getAsJsonObject(); String type = b.get("type").getAsString();
                    if (type.equals("tool_use")) calls.put(b.get("id").getAsString(), "owed");
                    if (type.equals("text")) { text = true; if (b.get("text").getAsString().isBlank()) wrong.add("a blank text"); }
                    if (type.equals("tool_result")) { String id = b.get("tool_use_id").getAsString(), was = calls.get(id); boolean on = b.has("status") && b.get("status").getAsString().equals("running");
                        if (text) wrong.add("a result after text"); if (now.contains(id)) wrong.add("two results for " + id + " in one message"); now.add(id); if (b.get("content").getAsString().isBlank()) wrong.add("an empty result for " + id);
                        if (was == null || was.equals("done") || on && was.equals("running")) wrong.add("a " + (on ? "running" : "final") + " result for " + id + ", which is " + was); calls.put(id, on ? "running" : "done"); } }
                if (i % 2 == 0) for (var e : calls.entrySet()) if (e.getValue().equals("owed")) wrong.add(e.getKey() + " got no result in message " + i);
            }
            StringBuilder said = new StringBuilder(); for (JsonElement e : m.get(m.size() - 1).getAsJsonObject().getAsJsonArray("content")) { JsonObject b = e.getAsJsonObject(); said.append(b.has("tool_use_id") ? "{" + b.get("tool_use_id").getAsString() + (b.has("status") ? " " + b.get("status").getAsString() : "") + "} " + b.get("content").getAsString() : b.get("text").getAsString()).append("\n"); }
            heard.add(said.toString()); ClaudeMod.LOGGER.info("[Claude test] request {} says: {}", heard.size(), said.toString().replace("\n", " // "));
            JsonArray out = JsonParser.parseString("[" + head.apply(said.toString()) + "]").getAsJsonArray(); prev = m;
            if (!out.isEmpty()) { JsonObject a = new JsonObject(); a.addProperty("role", "assistant"); a.add("content", out.deepCopy()); prev.add(a); }
            JsonObject r = new JsonObject(); r.add("content", out); boolean tool = false; for (JsonElement e : out) tool |= e.getAsJsonObject().get("type").getAsString().equals("tool_use"); r.addProperty("stop_reason", tool ? "tool_use" : "end_turn"); return r;
        }
        private static String role(JsonArray m, int i) { return m.get(i).getAsJsonObject().get("role").getAsString(); }
        String all() { return String.join("\n", heard); }
    }
    private static String call(String id, String name, String in) { return "{\"type\":\"tool_use\",\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"input\":{" + in + "}}"; }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    private static Api api; private static int t0, mark;

    private static boolean said(String what) { return what.equals(com.claudemod.director.ClaudeChat.lastSaid); }
    private static BlockPos scene(int[] t, int z, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53154, 160, z);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 16); c.mind = null; c.jobs.clear(); com.claudemod.director.ClaudeChat.lastSaid = null; api = null; t0 = -1; mark = -1; }
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(o).inflate(48))) if (!(m instanceof net.minecraft.world.entity.TamableAnimal)) m.discard();
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); }
        if (t[0] >= 10 && t[0] <= 12) { mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 5.5, 180f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); }
        return o;
    }
    private static void lead(Function<String, String> head) { api = new Api(head); Mind.testHead = api; }
    private static void rules() { ClaudeBodyTest.check(api.wrong.isEmpty(), "the API would turn that away: " + String.join("; ", api.wrong)); }
    private static void done(int[] stage, int[] t, ClaudeEntity c, ServerLevel level, BlockPos o, String what) { Mind.testHead = null; c.mind = null; ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, what); }

    /** Stage 2977: a job from start to end. They ask for two cobble off the rocks; he looks, says so, digs both, hands them over, says so, and is asked nothing more. Each call has one end, in order, with what came of it. */
    private static boolean st2977(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54350, c, h, level, mock), rock = o.offset(6, 0, 1); String who = mock[0].getGameProfile().getName();
        if (t[0] == 10) { level.setBlock(rock, Blocks.STONE.defaultBlockState(), 2); level.setBlock(rock.east(), Blocks.STONE.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); mock[0].getInventory().clearContent(); }
        if (t[0] == 20) lead(said -> said.contains("grab me") ? call("a1", "look", "") + "," + call("a2", "say", "\"text\":\"yep one sec\"")
                : said.contains("{a1}") ? call("b1", "dig", "\"at\":[\"" + xyz(rock) + "\",\"" + xyz(rock.east()) + "\"]") + "," + call("b2", "put", "\"what\":\"cobblestone\",\"count\":2,\"to\":\"" + who + "\"")
                : said.contains("{b1}") ? call("c1", "say", "\"text\":\"here you go\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "can you grab me 2 cobble from those rocks", false);
        if (t[0] < 41) return true;
        String all = api.all();
        if (said("here you go")) {
            if (t0 < 0) t0 = t[0]; if (t[0] < t0 + 60) return true; // (nothing left to say: no more requests)
            int there = mock[0].getInventory().countItem(Items.COBBLESTONE); for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, mock[0].getBoundingBox().inflate(3), i -> i.getItem().is(Items.COBBLESTONE))) there += i.getItem().getCount();
            rules(); int asks = api.heard.size();
            ClaudeBodyTest.check(there == 2, "2 cobblestone wanted with them, " + there + " there; he has " + c.inventory.count(s -> s.is(Items.COBBLESTONE)));
            ClaudeBodyTest.check(all.contains("[session]") && all.contains(who + ", who you're with, says: \"can you grab me 2 cobble from those rocks\""), "what he was told: " + all);
            ClaudeBodyTest.check(all.contains("{b1} Job 1 ") && all.contains("Got 2 cobblestone"), "the dig's end as told to him: " + all);
            ClaudeBodyTest.check(all.contains("{b2} Job 2 ") && all.contains("Gone from your pack: 2 cobblestone"), "the hand-over's end as told to him: " + all);
            ClaudeBodyTest.check(asks == 4, asks + " requests, 4 wanted (joined, their line, look and say, the two jobs; his last word is none)");
            done(stage, t, c, level, o, "two cobble asked for, dug and handed over by his own calls, 5 requests, " + (t0 - 40) / 20 + " s"); return true;
        }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not done after 40 s; hands " + (Job.on(c) == null ? "free" : "on " + Job.on(c).what) + ", " + c.currentTask + "; told: " + all);
        return true;
    }

    /** Stage 2978: he's on a walk when they speak. The walk goes on, its call told "running". A second walk behind it is told it waits; `stop` and the walk in one answer is one move; held in `wait` till he's there; each call has one end. */
    private static boolean st2978(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock), far = o.offset(-15, 0, -15), near = o.offset(8, 0, 4);
        if (t[0] == 20) lead(said -> said.contains("over there") ? call("a1", "go", "\"to\":\"" + xyz(far) + "\"")
                : said.contains("come back") ? call("b1", "go", "\"to\":\"" + xyz(near) + "\"")
                : said.contains("{b1 running}") ? call("c1", "stop", "") + "," + call("c2", "go", "\"to\":\"" + xyz(near) + "\"")
                : said.contains("{c1}") ? call("d1", "wait", "\"timeout_seconds\":60") : said.contains("{c2}") ? call("e1", "say", "\"text\":\"back\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "go over there", false);
        if (t[0] == 60) { mark = Job.on(c) == null ? -1 : Job.on(c).id; ChatListener.respond(mock[0], "nah come back", false); }
        if (t[0] < 62) return true;
        String all = api.all();
        if (t[0] == 63) ClaudeBodyTest.check(c.currentTask instanceof Task.GoTo go && go.pos().distSqr(near) < 4 || c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo go && go.pos().distSqr(near) < 4), "stop and the new walk in one answer: " + c.currentTask + ", queued " + c.tasks + "; told: " + all);
        if (said("back")) {
            if (t0 < 0) t0 = t[0]; if (t[0] < t0 + 40) return true; rules();
            ClaudeBodyTest.check(mark > 0 && all.contains("{a1 running} Job " + mark + " is still running"), "the walk he was on when they spoke: " + all);
            ClaudeBodyTest.check(all.contains("{b1 running} Not begun yet: it waits for your hands behind job " + mark), "the second walk: " + all);
            ClaudeBodyTest.check(all.contains("{c1} Stopped: go ") && all.contains("{b1 failed} You stopped it before it began") && all.contains("{a1} Job " + mark), "stop: " + all);
            ClaudeBodyTest.check(all.contains("{d1} A result arrived.") && c.blockPosition().distSqr(near) <= 9, "held till he was there: at " + xyz(c.blockPosition()) + "; " + all);
            done(stage, t, c, level, o, "told running on their word, the second walk told it waits, stopped and turned in one answer, held till there; " + api.heard.size() + " requests"); return true;
        }
        ClaudeBodyTest.check(t[0] < 60 + 20 * 30, "not back after 30 s, " + c.currentTask + "; told: " + all);
        return true;
    }

    /** Stage 2979: his hands on a job that goes nowhere, up and down the same two spots. He's woken after about 30 s with what, where and what is in the way, his hands still on it; on his `stop` they're free. Then one that ends the same way twice: told at the second. */
    private static boolean st2979(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54550, c, h, level, mock), a = o.offset(4, 0, 0), b = o.offset(-4, 0, 0), top = o.offset(0, 9, -8);
        if (t[0] == 10) level.setBlock(top.below(), Blocks.STONE.defaultBlockState(), 2);
        if (t[0] == 20) lead(said -> said.contains("walk a bit") ? call("a1", "go", "\"to\":\"" + xyz(a) + "\"") : said.contains("up there") ? call("c1", "go", "\"to\":\"" + xyz(top) + "\"") : said.contains("{c1}") ? call("c2", "go", "\"to\":\"" + xyz(top) + "\"") : said.contains("{c2}") ? call("c3", "go", "\"to\":\"" + xyz(o.offset(14, 0, 14)) + "\"") : said.contains("some iron") ? call("e1", "go", "\"to\":\"" + xyz(o.offset(-14, 0, 14)) + "\"") : said.contains("three times over") ? call("f1", "stop", "") : said.contains("isn't getting on") ? call(said.contains("failed twice") ? "d1" : "b1", "stop", "") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "walk a bit", false);
        if (t[0] == 42) Job.on(c).price = 0; // (a walk priced at a second is told late after 16 s: here it is the ground and the pack that say it)
        if (t[0] >= 42 && t[0] % 10 == 2 && mark < 0 && c.tasks.size() < 3 && Job.on(c) != null) { c.tasks.addFirst(new Task.GoTo(a.offset(0, 0, t[0] / 10 % 3 - 1), 2)); c.tasks.addFirst(new Task.GoTo(b.offset(0, 0, t[0] / 10 % 3 - 1), 2)); } // (what a gather that walks past the same drops does to him)
        if (t[0] < 43) return true; String all = api.all();
        if (mark < 0) {
            if (all.contains("{b1}")) { rules(); int s = (t[0] - 40) / 20;
                ClaudeBodyTest.check(s >= 28 && s <= 50, "woken after " + s + " s, 30 to 50 wanted: " + all);
                ClaudeBodyTest.check(all.contains("(go " + xyz(a) + ") isn't getting on: no new ground and nothing gained for 30 s. Right now: ") && !all.contains("Right now: nothing"), "what he was told: " + all);
                ClaudeBodyTest.check(com.claudemod.director.ClaudeLife.handsFree(c), "stopped, and his hands are still on " + c.currentTask + " " + c.tasks); mark = t[0]; ChatListener.respond(mock[0], "go up there", false); }
            else ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "up and down two spots for a minute and never woken; told: " + all);
            if (mark > 0) { t0 = t[0]; } return true;
        }
        if (all.contains("{c2} Job 3")) ClaudeBodyTest.check(all.contains("This is the same as last time"), "the same call, the same end, and nothing said of it: " + all);
        if (t0 > 0 && Job.on(c) != null && Job.on(c).id == 4) { t0 = -2; Job.partEnded(c, new Task.GoTo(o.offset(0, 9, 8), 1), "NO_PATH no way"); Job.partEnded(c, new Task.GoTo(o.offset(0, 9, 8), 1), "the walk there failed 1 s ago: skipped"); } // (what a skill that plans the same walk anew hands in; his queue itself drops a second copy)
        if (all.contains("has now failed twice")) { if (!all.contains("{d1}")) return true; rules(); ClaudeBodyTest.check(all.contains("the last time: the walk there failed 1 s ago"), "what he was told of the second miss: " + all);
            if (t0 == -2) { t0 = -3; mark = t[0]; ChatListener.respond(mock[0], "make some iron", false); return true; }
            if (Job.on(c) != null && Job.on(c).id == 5) for (int i = 0; i < 4; i++) Job.said(c, "starting my mine for the cobble: need a wooden_pickaxe for this first"); // (what a smelt with nothing to make a furnace of says every tick: 1199 times in a minute, 21:41:11 12-21)
            if (!all.contains("{f1}")) { ClaudeBodyTest.check(t[0] < mark + 20 * 20, "a step gave the same answer over and over and he wasn't told of it: " + all); return true; }
            ClaudeBodyTest.check(all.contains("a step of it has said the same three times over"), "what he was told of the step: " + all); done(stage, t, c, level, o, "up and down two spots: told what and where, his hands on it till he said stop; a part that failed twice: told " + (t[0] - mark) / 20 + " s in"); return true; }
        ClaudeBodyTest.check(t[0] < mark + 20 * 60, "the same walk failed twice and he wasn't told; " + c.currentTask + "; told: " + all);
        return true;
    }

    /** Stage 2980: a furnace cooking is no job for a pair of hands. The smelt's call ends once it's loaded, saying how long it cooks; his hands are free the while; a [world] line comes when it's done, not before. */
    private static boolean st2980(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54650, c, h, level, mock), at = o.offset(3, 0, 0);
        if (t[0] == 10) { level.setBlock(at, Blocks.FURNACE.defaultBlockState(), 3); Perception.sawCell(c, level, at); c.getInventory().add(new ItemStack(Items.RAW_IRON, 2)); c.getInventory().add(new ItemStack(Items.COAL, 2)); }
        if (t[0] == 20) lead(said -> said.contains("smelt") && said.contains("says") ? call("a1", "skill", "\"name\":\"smelt\",\"target\":\"iron_ingot\",\"count\":2,\"for\":\"" + mock[0].getGameProfile().getName() + "\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "smelt that iron", false);
        if (t[0] < 41) return true; String all = api.all();
        if (all.contains("{a1}") && t0 < 0) { t0 = t[0]; mark = com.claudemod.director.ClaudeLife.handsFree(c) ? 1 : 0; }
        if (all.contains("[world] The furnace")) { rules(); int cooked = level.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f ? f.getItem(2).getCount() : -1;
            ClaudeBodyTest.check(t0 > 0 && t0 < 40 + 20 * 14 && mark == 1, "the smelt's call ended " + (t0 - 40) / 20 + " s in, hands free " + mark + ": " + all);
            ClaudeBodyTest.check(all.contains("loaded: 2 raw_iron in the furnace at " + xyz(at)) && all.contains("all done in"), "the smelt's end as told to him: " + all);
            ClaudeBodyTest.check(cooked == 2 && t[0] - t0 > 20 * 8, "told it's done with " + cooked + " in it, " + (t[0] - t0) / 20 + " s after the call ended"); done(stage, t, c, level, o, "the smelt over once loaded, " + (t0 - 40) / 20 + " s in; told it was done " + (t[0] - t0) / 20 + " s later"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "no word of the furnace in a minute; " + c.currentTask + " " + c.tasks + "; told: " + all);
        return true;
    }

    /** Stage 2981: what binds his tools. A block they set, their dog, a thing they dropped: not without their own words, and words they never said don't count. What lies behind a wall isn't listed, and a spot he hasn't seen isn't told. */
    private static boolean st2981(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54750, c, h, level, mock), theirs = o.offset(3, 0, 0), box = o.offset(-6, 0, 0); String quote = "\"permission\":\"sure break it\"";
        if (t[0] == 10) {
            level.setBlock(theirs, Blocks.STONE.defaultBlockState(), 2); PlayerProfile.notePlaced(mock[0], theirs); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            for (BlockPos q : BlockPos.betweenClosed(box.offset(-1, 0, -1), box.offset(1, 2, 1))) level.setBlock(q, Blocks.BRICKS.defaultBlockState(), 2); level.setBlock(box, Blocks.AIR.defaultBlockState(), 2);
            drop(level, box, Items.DIAMOND, null); drop(level, o.offset(0, 0, -4), Items.EMERALD, null); drop(level, o.offset(3, 0, -4), Items.BLAZE_ROD, mock[0]);
            var dog = net.minecraft.world.entity.EntityType.WOLF.create(level); dog.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 8.5, 0, 0); dog.setTame(true, false); dog.setOwnerUUID(mock[0].getUUID()); dog.setOrderedToSit(true); dog.setNoAi(true); level.addFreshEntity(dog);
        }
        if (t[0] == 20) lead(said -> said.contains("have a look") ? call("a1", "look", "") + "," + call("a2", "look", "\"at\":\"" + xyz(box) + "\"") + "," + call("a3", "dig", "\"at\":[\"" + xyz(theirs) + "\"]") + "," + call("a4", "dig", "\"at\":[\"" + xyz(theirs) + "\"]," + quote) + "," + call("a5", "attack", "\"target\":\"wolf\"") + "," + call("a6", "take", "\"what\":\"blaze_rod\"")
                : said.contains("sure, break it") ? call("b1", "dig", "\"at\":[\"" + xyz(theirs) + "\"]," + quote) : "");
        if (t[0] == 60) ChatListener.respond(mock[0], "have a look round", false);
        if (t[0] < 61) return true; String all = api.all(), who = mock[0].getGameProfile().getName();
        if (mark < 0 && all.contains("{a6")) { rules();
            ClaudeBodyTest.check(level.getBlockState(theirs).is(Blocks.STONE), "their block is gone without their word: " + all);
            ClaudeBodyTest.check(all.contains("emerald at") && !all.contains("diamond"), "what lies about, as told (an emerald in the open, a diamond walled in): " + all);
            ClaudeBodyTest.check(all.contains("You haven't seen " + xyz(box)), "a walled-in spot looked at: " + all);
            ClaudeBodyTest.check(all.contains("{a3 failed}") && all.contains("is " + who + "'s. If they said you could") && all.contains("they never said \"sure break it\""), "their block: " + all);
            ClaudeBodyTest.check(all.contains("{a5 failed} failed: that wolf is " + who + "'s"), "their dog: " + all); ClaudeBodyTest.check(all.contains("{a6 failed} failed: the 1 blaze_rod"), "what they dropped: " + all);
            mark = t[0]; ChatListener.respond(mock[0], "sure, break it", false); }
        if (mark > 0 && all.contains("{b1}")) { rules(); ClaudeBodyTest.check(level.getBlockState(theirs).isAir(), "they said so, and it still stands: " + all); done(stage, t, c, level, o, "their block, dog and drop left alone, a made-up quote turned away, dug on their word; nothing told from behind a wall"); return true; }
        ClaudeBodyTest.check(t[0] < 60 + 20 * 30, "not through in 30 s; " + c.currentTask + "; told: " + all);
        return true;
    }
    private static void drop(ServerLevel level, BlockPos p, Item it, ServerPlayer by) { var e = new ItemEntity(level, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, new ItemStack(it)); e.setDeltaMovement(0, 0, 0); if (by != null) e.setThrower(by); e.setPickUpDelay(32767); level.addFreshEntity(e); }

    /**
     * Stage 2984 (the real model, 22:19-22:21 12-21): poisoned on a walk, he walks on (his body stood still 2 s at each tick of it, as if a bush hurt him, and the walk was over
     * 11 short). With a full pack, a chest to craft says there is no room for it and nothing of his lands on the ground (it threw 64 logs away for it, marked not to be picked
     * up again). And `say` with `wait` beside it is one answer: he isn't asked again till the walk is over; after a `say` alone, not till there's something to hear.
     */
    private static boolean st2984(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55050, c, h, level, mock), a = o.offset(14, 0, 0), b = o.offset(-14, 0, 0);
        if (t[0] == 20) lead(said -> said.contains("make a chest") ? call("c1", "skill", "\"name\":\"craft\",\"target\":\"chest\",\"count\":1") : said.contains("{c1}") ? call("c2", "say", "\"text\":\"no room for it\"") : said.contains("{a1}") && !said.contains("running") ? call("b1", "go", "\"to\":\"" + xyz(b) + "\"") + "," + call("b2", "say", "\"text\":\"omw\"") + "," + call("b3", "wait", "") : said.contains("says") && said.contains("walk about") ? call("a1", "go", "\"to\":\"" + xyz(a) + "\"") : "");
        if (t[0] == 40) { ChatListener.respond(mock[0], "walk about", false); c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 20 * 60, 1)); }
        if (t[0] > 40 && c.getHealth() < 6) c.setHealth(20);
        if (t[0] < 41) return true; String all = api.all();
        if (all.contains("{b1") && all.contains("Job 2") && !all.contains("{b1 running}") && t0 < 0) { t0 = t[0]; ClaudeBodyTest.check(all.split("You're there\\.", -1).length == 3, "two walks with poison in him, and he didn't get there both times: " + all);
            ClaudeBodyTest.check(t0 < 40 + 20 * 14, "14 and 28 blocks took " + (t0 - 40) / 20 + " s with poison in him"); ClaudeBodyTest.check(!all.contains("No news"), "asked again with nothing new to tell him: " + all); c.removeAllEffects(); c.setHealth(20);
            Item[] good = {Items.IRON_INGOT, Items.DIAMOND, Items.COAL, Items.REDSTONE, Items.OAK_LOG, Items.COBBLED_DEEPSLATE, Items.TORCH, Items.BREAD}; for (int i = 0; i < 36; i++) c.getInventory().items.set(i, new ItemStack(good[i % good.length], 64)); level.setBlock(o.offset(-12, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); }
        if (t0 > 0 && t[0] == t0 + 30) ChatListener.respond(mock[0], "make a chest", false);
        if (all.contains("{c1}") && mark < 0) { mark = t[0]; return true; }
        if (mark > 0 && t[0] == mark + 60) { ClaudeBodyTest.check(api.heard.stream().noneMatch(x -> x.contains("{c2}")), "asked again for nothing but his own \"Said.\": " + all); ChatListener.respond(mock[0], "ah ok", false); }
        if (all.contains("{c2}")) { rules(); int lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(40)).size();
            ClaudeBodyTest.check(lying == 0, lying + " stack(s) of his thrown on the ground for a chest nobody told him to make room for: " + all); ClaudeBodyTest.check(c.inventory.count(s -> s.is(Items.OAK_LOG)) >= 64 * 4, "his logs went: " + c.inventory.count(s -> s.is(Items.OAK_LOG)));
            ClaudeBodyTest.check(all.contains("room in"), "why there's no chest, as told to him: " + all); done(stage, t, c, level, o, "poisoned and walking, " + (t0 - 40) / 20 + " s for both walks; a full pack said so, nothing thrown"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "not through in a minute; " + c.currentTask + "; told: " + all);
        return true;
    }
    /**
     * Stage 2983 (the real model, 21:50:43-21:51:19 12-21: one stack of netherrack took 11 calls, each ended with what was in sight dug): asked for 48, one call goes on till
     * he has 48. Asked again with no room for it, the end says his pack is full, where it said "going to mine 18" and nothing of the 18 on the ground; and the stack he puts down then is that and no more (22:46:32: that job went on with the collect before it).
     */
    private static boolean st2983(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54950, c, h, level, mock);
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(6, 0, -4), o.offset(12, 1, 4))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2); c.getInventory().items.set(0, new ItemStack(Items.IRON_PICKAXE)); c.getInventory().items.set(1, new ItemStack(Items.OAK_LOG, 8)); }
        if (t[0] == 20) lead(said -> said.contains("{a2}") ? call("a3", "put", "\"what\":\"iron_ingot\",\"count\":64,\"to\":\"ground\"") : said.contains("some more") ? call("a2", "skill", "\"name\":\"collect\",\"target\":\"netherrack\",\"count\":128") : said.contains("says") && said.contains("get netherrack") ? call("a1", "skill", "\"name\":\"collect\",\"target\":\"netherrack\",\"count\":48") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get netherrack", false);
        if (t[0] < 41) return true; String all = api.all(); int has = c.inventory.count(s -> s.is(Items.NETHERRACK));
        if (all.contains("{a1}") && t0 < 0) { t0 = t[0]; ClaudeBodyTest.check(has >= 48, "one call for 48 of it ended with " + has + ": " + all);
            for (int i = 2; i < 36; i++) c.getInventory().items.set(i, new ItemStack(Items.IRON_INGOT, 64)); c.getInventory().items.set(1, new ItemStack(Items.NETHERRACK, 64)); ChatListener.respond(mock[0], "some more", false); }
        if (all.contains("{a3}")) { rules(); ClaudeBodyTest.check(all.contains("Job 3 dropped in front of you. It is over"), "a stack put down after a collect that said no: " + all); ClaudeBodyTest.check(all.contains("your pack is full: no room for any more netherrack"), "what he was told with a full pack: " + all); done(stage, t, c, level, o, "48 netherrack in one call, " + (t0 - 40) / 20 + " s; told when his pack was full"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 90, "not through in 90 s, " + has + " on him; " + c.currentTask + "; told: " + all);
        return true;
    }
    /**
     * Stage 2982 (the real model, 21:33:28 and 21:33:47 12-21): sent to a house's door 17 off it stopped 5 short, sent inside 4 short, told nothing of why, and
     * tried the wall cells beside the door one after another. Here: a house of the game's own with its door shut. `look` says which way the door leads; `go` to
     * the door stands him in the doorway, `go` to the cell it named inside puts him in there, and so does a walk out at night with nothing on him and back in (21:33:32: his walk thrown out for the shelter rule's bed).
     */
    private static boolean st2982(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54800, c, h, level, mock);
        if (t[0] == 10) ClaudeBodyTest.basePlatform(level, o, 30); if (t[0] == 10) MindTrials.house(level, "plains_small_house_1", o.offset(8, -1, -4));
        if (t[0] == 20) { door = BlockPos.betweenClosedStream(o.offset(4, -1, -8), o.offset(20, 6, 8)).filter(q -> level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.DoorBlock).map(BlockPos::immutable).findFirst().orElseThrow();
            lead(said -> { var in = java.util.regex.Pattern.compile(xyz(door) + " \\(\\d+ off\\): in by (-?\\d+ -?\\d+ -?\\d+)").matcher(said); if (in.find()) inside = in.group(1);
                return said.contains("have a look") ? call("a1", "look", "") : said.contains("{a1}") ? call("a2", "go", "\"to\":\"" + xyz(door) + "\"") : said.contains("{a2}") && inside != null ? call("a3", "go", "\"to\":\"" + inside + "\"")
                    : said.contains("out again") ? call("b1", "go", "\"to\":\"" + xyz(o.offset(-26, 0, 0)) + "\"") + "," + call("b2", "go", "\"to\":\"" + inside + "\"") : ""; }); }
        if (t[0] == 60) ChatListener.respond(mock[0], "have a look", false);
        if (t[0] < 61) return true; String all = api.all();
        if (all.contains("{a2}") && t0 <= 0) { t0 = 1; ClaudeBodyTest.check(api.heard.stream().anyMatch(x -> x.contains("{a2}") && x.contains("You're there.")), "sent to the door at " + xyz(door) + ": " + all); ClaudeBodyTest.check(inside != null, "which way in, not told: " + all); }
        if (all.contains("{a3}") && t0 == 1) { t0 = 2; ClaudeBodyTest.check(!level.canSeeSky(c.blockPosition()) && xyz(c.blockPosition()).equals(inside), "sent in to " + inside + ", he's at " + xyz(c.blockPosition()) + ": " + all); mark = t[0]; level.setDayTime(14000); ChatListener.respond(mock[0], "out again and back in", false); }
        if (all.contains("{b2}")) { rules(); ClaudeBodyTest.check(api.heard.stream().anyMatch(x -> x.contains("{b1}") && x.contains("Job 3") && x.split("\\{b2}")[0].contains("You're there.")), "36 off across the yard at night with nothing on him, by his own decision, and he didn't get there: " + all); ClaudeBodyTest.check(xyz(c.blockPosition()).equals(inside), "out and back in to " + inside + ", he's at " + xyz(c.blockPosition()) + ": " + all); inside = null; done(stage, t, c, level, o, "a house's door found, stood in, through it to the cell named inside, out by night 35 off and back in"); return true; }
        ClaudeBodyTest.check(t[0] < 60 + 20 * 40, "not through in 40 s; " + c.currentTask + "; told: " + all);
        return true;
    }
    private static BlockPos door; private static String inside;

    private static final List<String> thrown = new ArrayList<>(); private static double least;
    /**
     * Stage 2985 (2977 on 23:19:41 12-21: "Gone from your pack: 2 cobblestone", and three seconds on he had them again): what he hands over lands in their reach and out of his own, whichever
     * way they stand from him, close up or at arm's length. The game gives a thing on the ground to whoever stands by it, two seconds after it's thrown, him too.
     */
    private static boolean st2985(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55150, c, h, level, mock); if (t[0] == 20) { thrown.clear(); lead(said -> ""); } if (t[0] < 60) return true; // (his mind has nothing to say: his hands are still between two throws, no life of his own runs him about)
        int in = (t[0] - 60) % 80, n = (t[0] - 60) / 80; double d = n < 8 ? 1.2 : 2.4, a = Math.toRadians(45 * (n % 8));
        if (n < 16 && in == 0) {
            for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(16))) i.discard(); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 2)); c.lastGiven.clear(); c.tasks.clear();
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); mock[0].teleportTo(level, o.getX() + 0.5 + d * Math.sin(a), o.getY(), o.getZ() + 0.5 + d * Math.cos(a), 0f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); Watchdog.teleported(c);
            c.tasks.add(new Task.Toss(Items.COBBLESTONE, 2, null, mock[0].getUUID()));
        }
        if (n < 16 && in == 79) {
            var lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(16), i -> i.getItem().is(Items.COBBLESTONE)); int back = c.inventory.count(s -> s.is(Items.COBBLESTONE));
            boolean reach = !lying.isEmpty() && mock[0].getBoundingBox().inflate(1, 0.5, 1).intersects(lying.get(0).getBoundingBox()); String at = 45 * (n % 8) + " degrees, " + d + " off: ";
            ClaudeMod.LOGGER.info("[Claude test] throw {}{} on him, {}", at, back, lying.isEmpty() ? "none lying" : String.format("he stayed within %.2f, lying %.2f from him, %.2f from them, in their reach: %s", Math.sqrt(c.distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5)), lying.get(0).distanceTo(c), lying.get(0).distanceTo(mock[0]), reach));
            double off = lying.isEmpty() ? 0 : Math.max(Math.abs(lying.get(0).getX() - c.getX()), Math.abs(lying.get(0).getZ() - c.getZ())); least = n == 0 ? off : Math.min(least, off);
            if (back > 0) thrown.add(at + "he has it again"); else if (off < 1.45) thrown.add(at + String.format("at the edge of his own reach, %.2f", off)); else if (!reach) thrown.add(at + "out of their reach");
        }
        if (n < 16) return true;
        ClaudeBodyTest.check(thrown.isEmpty(), thrown.size() + " of 16 throws: " + String.join("; ", thrown));
        done(stage, t, c, level, o, "sixteen throws, each in their reach and none back with him; the nearest " + String.format("%.2f", least) + " from him on its longer axis (his reach: 1.43)"); return true;
    }

    /** Stage 2986 (the real model, 23:21:48 12-21: his look had just named a bell and the doors of the houses, and the search for a bed said "no village house I've seen to look in"): what his look names, his body has seen. */
    private static boolean st2986(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55250, c, h, level, mock);
        if (t[0] == 10) { ClaudeBodyTest.basePlatform(level, o, 30); level.setBlock(o.offset(0, 0, -6), Blocks.BELL.defaultBlockState(), 2); MindTrials.house(level, "plains_small_house_1", o.offset(8, -1, -4)); }
        if (t[0] == 20) { lead(said -> said.contains("in a village") ? call("a1", "look", "") : said.contains("{a1}") ? call("a2", "skill", "\"name\":\"search_houses\",\"target\":\"bed\"") : ""); ChatListener.respond(mock[0], "you're in a village. find a bed", false); }
        if (t[0] < 21) return true; String all = api.all();
        if (all.contains("{a2}")) {
            rules(); ClaudeBodyTest.check(api.heard.stream().anyMatch(x -> x.contains("{a1}") && x.contains("bell") && x.contains("Doors you see")), "his look named no bell and no door: " + all);
            ClaudeBodyTest.check(all.contains("found yellow_bed") || all.contains("found white_bed") || all.contains("found red_bed"), "a bell and a door in his look, and the house search: " + all);
            done(stage, t, c, level, o, "the house his look named is the house his body searched"); return true;
        }
        ClaudeBodyTest.check(t[0] < 20 + 20 * 40, "not through in 40 s; " + c.currentTask + "; told: " + all);
        return true;
    }
}
