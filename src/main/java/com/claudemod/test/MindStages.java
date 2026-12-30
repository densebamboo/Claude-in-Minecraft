package com.claudemod.test;

import com.claudemod.ClaudeMod;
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
import net.minecraft.world.entity.EquipmentSlot;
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
                case 2939, 2940, 3031, 2942, 2943, 2945, 2946 -> st2945(stage, t, c, h, level, mock);
                case 3036 -> st3036(stage, t, c, h, level, mock);
                case 3034 -> st3034(stage, t, c, h, level, mock);
                case 3035 -> st3035(stage, t, c, h, level, mock);
                case 3033 -> st3033(stage, t, c, h, level, mock);
                case 3032 -> st3032(stage, t, c, h, level, mock);
                case 2977 -> st2977(stage, t, c, h, level, mock);
                case 2978 -> st2978(stage, t, c, h, level, mock);
                case 2979 -> st2979(stage, t, c, h, level, mock);
                case 2980 -> st2980(stage, t, c, h, level, mock);
                case 2982 -> st2982(stage, t, c, h, level, mock);
                case 2983 -> st2983(stage, t, c, h, level, mock);
                case 2984 -> st2984(stage, t, c, h, level, mock);
                case 2985 -> st2985(stage, t, c, h, level, mock);
                case 2986 -> st2986(stage, t, c, h, level, mock);
                case 2987 -> st2987(stage, t, c, h, level, mock);
                case 2971 -> st2971(stage, t, c, h, level, mock);
                case 3177 -> st3177(stage, t, c, h, level, mock);
                case 3180 -> st3180(stage, t, c, h, level, mock);
                case 3181 -> st3181(stage, t, c, h, level, mock); case 3217 -> st3217(stage, t, c, h, level, mock);
                case 2970 -> st2970(stage, t, c, h, level, mock);
                case 2972 -> st2972(stage, t, c, h, level, mock);
                case 2973 -> st2973(stage, t, c, h, level, mock);
                case 2962 -> st2962(stage, t, c, h, level, mock);
                case 2968, 2969 -> st2968(stage, t, c, h, level, mock); case 3030 -> st3030(stage, t, c, h, level, mock);
                case 2964, 2965, 2966, 2967 -> st2964(stage, t, c, h, level, mock);
                case 2961 -> st2961(stage, t, c, h, level, mock);
                case 2960 -> st2960(stage, t, c, h, level, mock);
                case 2959 -> st2959(stage, t, c, h, level, mock);
                case 2951 -> st2951(stage, t, c, h, level, mock);
                case 2952 -> st2952(stage, t, c, h, level, mock);
                case 2963 -> st2963(stage, t, c, h, level, mock);
                case 2953 -> st2953(stage, t, c, h, level, mock);
                case 2003 -> st2003(stage, t, c, h, level, mock);
                case 2004 -> st2004(stage, t, c, h, level, mock);
                case 2005 -> st2005(stage, t, c, h, level, mock);
                case 2006 -> st2006(stage, t, c, h, level, mock);
                case 2009 -> st2009(stage, t, c, h, level, mock);
                case 2010 -> st2010(stage, t, c, h, level, mock);
                case 2017 -> st2017(stage, t, c, h, level, mock);
                default -> st2981(stage, t, c, h, level, mock);
            };
        } catch (AssertionError e) { Mind.testHead = null; Mind.Spend.testOver = false; System.clearProperty("claude.playAlone"); AloneStages.listed(level, mock[0], true); c.mind = null; throw e; }
    }

    /** The API's place: takes each request as the API would (what it would turn away is `wrong`), hands the script the new message's text, sends back its content blocks. */
    static final class Api implements Function<JsonObject, JsonObject> {
        final Function<String, String> head; final List<String> wrong = new ArrayList<>(), heard = new ArrayList<>(); JsonArray prev; private String fixed;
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
            if (!out.isEmpty() && !out.toString().contains(MADE_UP)) { JsonObject a = new JsonObject(); a.addProperty("role", "assistant"); a.add("content", out.deepCopy()); prev.add(a); }
            JsonObject r = new JsonObject(); r.add("content", out); boolean tool = false; for (JsonElement e : out) tool |= e.getAsJsonObject().get("type").getAsString().equals("tool_use"); r.addProperty("stop_reason", tool ? "tool_use" : "end_turn"); return r;
        }
        private static String role(JsonArray m, int i) { return m.get(i).getAsJsonObject().get("role").getAsString(); }
        String all() { return String.join("\n", heard); }
    }
    static String call(String id, String name, String in) { return "{\"type\":\"tool_use\",\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"input\":{" + in + "}}"; }
    static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    static Api api; static int t0, mark;

    static boolean said(String what) { return what.equals(com.claudemod.director.ClaudeChat.lastSaid); }
    /** What his hand has taken off somebody since `mortal`. */ static float struck; private static ServerPlayer watched;
    /** Somebody he can hurt, shown by a hit of his that counts: the test server allows no hits between players, and whoever has just come in takes none, so a scene that asks "did he hurt them" could never fail. */
    static void mortal(ServerPlayer p, ClaudeEntity by) {
        if (watched == null) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e) -> { if (e.getEntity() == watched && e.getSource().getEntity() instanceof ClaudeEntity) struck += e.getNewDamage(); });
        watched = p; struck = 0; p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getAbilities().invulnerable = false; p.server.setPvpAllowed(true); p.invulnerableTime = 0; p.setHealth(20);
        try { var f = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime"); f.setAccessible(true); f.setInt(p, 0); } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        p.hurt(p.damageSources().playerAttack(by), 1); ClaudeBodyTest.check(struck > 0, "setup: a hit of his on them does nothing: health " + p.getHealth() + ", removed " + p.isRemoved() + ", between worlds " + p.isChangingDimension() + ", cooldown " + p.invulnerableTime + ", can be harmed " + p.canHarmPlayer(by) + ", untouchable " + p.isInvulnerable() + "/" + p.getAbilities().invulnerable + ", absorbs " + p.getAbsorptionAmount() + ", team " + p.getTeam()); struck = 0; p.setHealth(20); p.invulnerableTime = 0;
    }
    static BlockPos scene(int[] t, int z, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53154, 160, z);
        if (t[0] == 1 || t[0] == 9 /* (it lasts 300 ticks, and he may wait there longer) */ || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { foes.forEach(net.minecraft.world.entity.Entity::discard); foes.clear(); ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 16); c.mind = null; c.jobs.clear(); com.claudemod.director.ClaudeChat.lastSaid = null; api = null; t0 = -1; mark = -1; }
        if (t[0] < 10) c.nextPlanTick = c.tickCount + 20 * 600; // (while the land is on its way the old head had time for a plan, "gear_up", and walked him off with his back to it all: 3360 and 3361 as the first of a run)
        if (t[0] == 9 && !net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(o), 1).allMatch(q -> level.isPositionEntityTicking(q.getWorldPosition()))) { t[0]--; c.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); c.resetFallDistance(); /* (the last one's floor is gone: he fell all that time and died of it on the new floor, a new body the test doesn't steer) */ java.util.concurrent.locks.LockSupport.parkNanos(10_000_000); } // (fresh land: till the game has released it, its look for creatures finds none, and the first scene of a run heard "you neither see nor hear a zombie")
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new AABB(o).inflate(48))) if (!(m instanceof net.minecraft.world.entity.TamableAnimal) && !foes.contains(m)) m.discard();
        if (t[0] == 10) { if (c.isSleeping()) c.stopSleepInBed(true, true); ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); } // (the old head had put him in the last stage's bed: he stayed in it, 2983 red after 2982)
        if (t[0] >= 10 && t[0] <= 12) { mock[0].teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 5.5, 180f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); }
        return o;
    }
    static void lead(Function<String, String> head) { api = new Api(head); Mind.testHead = api; }
    static void rules() { ClaudeBodyTest.check(api.wrong.isEmpty(), "the API would turn that away: " + String.join("; ", api.wrong)); }
    static void done(int[] stage, int[] t, ClaudeEntity c, ServerLevel level, BlockPos o, String what) { Mind.testHead = null; c.mind = null; ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, what); }

    /** Stage 3032 (the dragon run of 12-22, BUGS G43): 08:32:41 his new shield went into his other hand by itself, and he heard "Not done: 0 of 1 shield on you", then "you have no shield on you"; `look at me` had it twice, once like a spare, and no word of its wear;
     *  two were blocked to pieces among the blazes (08:03:10, 08:10:07) and he wasn't told. One made here is done, is where it is, and he hears when it's nearly through and when it's gone; a worn pick with a fresh one beside it is no news. */
    private static boolean st3032(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock); var off = net.minecraft.world.entity.EquipmentSlot.OFFHAND;
        if (t[0] == 10) { for (ItemStack s : new ItemStack[] {new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.OAK_PLANKS, 6), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE)}) c.getInventory().add(s);
            for (int i = 0; i < 9; i++) if (c.getInventory().getItem(i).is(Items.STONE_PICKAXE)) { c.getInventory().selected = i; c.getInventory().getItem(i).setDamageValue(126); break; } }
        if (t[0] == 20) lead(said -> said.contains("make a shield") ? call("a1", "skill", "\"name\":\"obtain\",\"target\":\"shield\",\"count\":1,\"for\":\"me\"") : said.contains("{a1}") ? call("b1", "put", "\"what\":\"shield\",\"to\":\"offhand\"") + "," + call("b2", "look", "\"at\":\"me\"") : said.contains("nearly worn out") ? call("c1", "look", "\"at\":\"me\"") : "");
        if (t[0] == 60) ChatListener.respond(mock[0], "make a shield", false);
        if (t[0] < 61) return true; String all = api.all(); ItemStack held = c.getItemBySlot(off);
        if (mark < 0 && all.contains("{b2}")) { rules(); mark = t[0];
            ClaudeBodyTest.check(held.is(Items.SHIELD) && c.getInventory().items.stream().noneMatch(s -> s.is(Items.SHIELD)), "setup: the one shield isn't in his other hand: " + held + "; " + all);
            ClaudeBodyTest.check(!all.contains("Not done: 0 of 1 shield"), "the shield is in his other hand, and he heard: " + all);
            ClaudeBodyTest.check(all.contains("{b1}") && !all.contains("no shield on you"), "into the hand it's in: " + all);
            String me = all.substring(all.indexOf("{b2}")); ClaudeBodyTest.check(me.contains("other hand: 1 shield") && me.indexOf("1 shield") == me.lastIndexOf("1 shield"), "one shield, and he saw: " + me);
            ClaudeBodyTest.check(!all.contains("worn out"), "a fresh shield and two picks: " + all); held.setDamageValue(held.getMaxDamage() - 30); }
        if (mark > 0 && all.contains("{c1}")) {
            if (!held.isEmpty()) { ClaudeBodyTest.check(all.substring(all.indexOf("{c1}")).contains("1 shield (30 of 336 uses left)"), "its wear, as he saw it: " + all); held.hurtAndBreak(40, c, off); mark = t[0]; return true; }
            if (all.contains("wore out")) { ClaudeBodyTest.check(all.contains("Your shield wore out") && !all.contains("stone_pickaxe is nearly"), "what he heard of his gear: " + all);
                var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.setNoAi(true); z.moveTo(c.getX() + 4, c.getY(), c.getZ()); level.addFreshEntity(z); foes.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); String bare = com.claudemod.mind.Tools.you(c); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 200)); String now = com.claudemod.mind.Tools.you(c), again = com.claudemod.mind.Tools.you(c); c.removeAllEffects(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, ItemStack.EMPTY);
                ClaudeBodyTest.check(bare.contains(" No armor on.") && bare.contains(" In hand: ") && bare.contains(" Near you: a zombie 4 off") && !now.contains("No armor") && now.contains("other hand: 1 iron_helmet.") && now.contains(" On you: Poison, 10 s."), "his line about himself: " + bare + " // " + now); ClaudeBodyTest.check(!again.contains("iron_helmet"), "the same helmet, told once more (main, 12-25: 131,000 of the 1,829,000 letters he read): " + again);
                for (int y : new int[] {24, 2}) level.setBlock(o.offset(6, y, 6), Blocks.STONE.defaultBlockState(), 2); for (int k = -1; k <= 1; k += 2) level.setBlock(o.offset(6, -1, 6 + k), Blocks.LAVA.defaultBlockState(), 2); level.setBlock(o.offset(7, 24, 6), Blocks.STONE.defaultBlockState(), 2);
                c.moveTo(o.getX() + 6.5, o.getY() + 25, o.getZ() + 6.5); c.setOnGround(true); String high = com.claudemod.mind.Tools.you(c); for (int k = -1; k <= 1; k += 2) level.setBlock(o.offset(6, -1, 6 + k), Blocks.STONE.defaultBlockState(), 2); c.moveTo(o.getX() + 6.5, o.getY() + 3, o.getZ() + 6.5); c.setOnGround(true); String low = com.claudemod.mind.Tools.you(c); c.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); for (int y : new int[] {24, 2}) level.setBlock(o.offset(6, y, 6), Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.offset(7, 24, 6), Blocks.AIR.defaultBlockState(), 2);
                ClaudeBodyTest.check(high.contains(" A drop right beside you: north and south 25 down to lava; west 25 down to ") && !low.contains("A drop"), "on a block one wide, 25 over lava, then 3 over the ground: " + high + " // " + low);
                done(stage, t, c, level, o, "a shield made is a shield on him, once and with its wear; nearly through and gone, he hears it, and of no pick with a spare"); return true; } }
        ClaudeBodyTest.check(t[0] < (mark < 0 ? 60 + 20 * 60 : mark + 20 * 10), "not through: other hand " + held + ", " + c.currentTask + "; told: " + all);
        return true;
    }

    /** Stage 3033 (the dragon run of 12-22, 09:29:00, BUGS G49): "a bed you know of at 85 44 67" was the furnace he had set in the Nether: any station of his out of loaded land passed for a bed, in any world, for the look and for where he'd spend the night. A bed he set and left is still one; a furnace isn't. */
    private static boolean st3033(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock), bed = o.offset(800, 0, 0), oven = o.offset(-800, 0, 0);
        if (t[0] == 10) for (BlockPos p : new BlockPos[] {bed, oven}) { level.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true); level.setBlock(p.below(), Blocks.STONE.defaultBlockState(), 2); level.setBlock(p, (p == bed ? Blocks.RED_BED : Blocks.FURNACE).defaultBlockState(), 2); if (p == bed) level.setBlock(p.north(), Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2); c.myStations.add(p.immutable()); }
        if (t[0] == 20) { lead(said -> said.contains("how are you") ? call("a1", "look", "\"at\":\"me\"") : ""); mark = -1; }
        if (t[0] == 160) for (BlockPos p : new BlockPos[] {bed, oven}) level.setChunkForced(p.getX() >> 4, p.getZ() >> 4, false);
        if (t[0] < 170) return true; boolean gone = !level.isLoaded(bed) && !level.isLoaded(oven); ClaudeBodyTest.check(gone || t[0] < 170 + 20 * 60, "setup: the land out there is still loaded");
        if (mark < 0) { if (gone) { mark = t[0]; ChatListener.respond(mock[0], "how are you", false); } return true; }
        String all = api.all(); if (all.contains("{a1}")) { rules(); var nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            ClaudeBodyTest.check(all.contains("a bed at " + xyz(bed)), "a bed he set and left: " + all); ClaudeBodyTest.check(!all.contains(xyz(oven)), "his furnace, told as a bed: " + all);
            ClaudeBodyTest.check(com.claudemod.director.ClaudeLife.knownBeds(c, nether).isEmpty(), "beds of his in the Nether: " + com.claudemod.director.ClaudeLife.knownBeds(c, nether));
            c.myStations.remove(bed); c.myStations.remove(oven); done(stage, t, c, level, o, "a bed left behind is a bed, a furnace is none, and there are none in the Nether"); return true; }
        ClaudeBodyTest.check(t[0] < mark + 20 * 15, "not through; told: " + all);
        return true;
    }

    /** Stage 3034 (the dragon run of 12-22, 09:44:20): his raw iron set to cook, and in the same breath the shield to make of it. The furnace he had left cooking was booked as a try that did nothing: "craft shield" failed twice on it ("ended 0 s ago with nothing changed (no reason given)"), and he opened, looked in and shut it by hand, four calls for one ingot. The craft stands by till its ingot is out. */
    private static boolean st3034(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock), at = o.offset(3, 0, 0), table = o.offset(3, 0, 2);
        if (t[0] == 10) { level.setBlock(at, Blocks.FURNACE.defaultBlockState(), 3); level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); Perception.sawCell(c, level, at); Perception.sawCell(c, level, table); c.getInventory().add(new ItemStack(Items.RAW_IRON)); c.getInventory().add(new ItemStack(Items.COAL)); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 8)); }
        if (t[0] == 20) lead(said -> said.contains("{a1}") ? call("a2", "skill", "\"name\":\"craft\",\"target\":\"shield\",\"for\":\"me\"") : said.contains("shield") && said.contains("says") ? call("a1", "skill", "\"name\":\"smelt\",\"target\":\"iron_ingot\",\"count\":1,\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "make yourself a shield", false);
        if (t[0] < 41) return true; String all = api.all(); boolean got = c.getInventory().countItem(Items.SHIELD) + (c.getOffhandItem().is(Items.SHIELD) ? 1 : 0) > 0;
        ClaudeBodyTest.check(!all.contains("no word why"), "a furnace left cooking told as nothing done: " + all); ClaudeBodyTest.check(!all.contains("{a2} failed") && !all.contains("nothing changed"), "the shield failed on a furnace still cooking: " + all);
        if (got && com.claudemod.director.ClaudeLife.handsFree(c)) { if (mark < 0) mark = t[0]; if (t[0] < mark + 40) return true; rules(); ClaudeBodyTest.check(!all.contains("[world] The furnace"), "he took it out himself, and was told it's done: " + all); done(stage, t, c, level, o, "raw iron to a shield in " + (mark - 40) / 20 + " s, two calls"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "no shield in 40 s; " + c.currentTask + " " + c.tasks + " " + c.skillQueue + "; told: " + all);
        return true;
    }

    /** Stage 3035 (the same run, 07:32, 07:50, 10:12): "obtain cooked_porkchop" was over with the meat still in the fire, "Not done: 0 of 10 cooked_porkchop on you". What he asked to have on him he stands by for; ten seconds in he hears how long it takes and that it cooks on without him. */
    private static boolean st3035(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock), at = o.offset(3, 0, 0);
        if (t[0] == 10) { level.setBlock(at, Blocks.FURNACE.defaultBlockState(), 3); Perception.sawCell(c, level, at); c.getInventory().add(new ItemStack(Items.PORKCHOP, 3)); c.getInventory().add(new ItemStack(Items.COAL, 2)); }
        if (t[0] == 20) lead(said -> said.contains("says") ? call("a1", "skill", "\"name\":\"obtain\",\"target\":\"cooked_porkchop\",\"count\":3,\"for\":\"me\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "cook that meat", false);
        if (t[0] < 41) return true; String all = api.all(); int got = c.getInventory().countItem(Items.COOKED_PORKCHOP);
        ClaudeBodyTest.check(!all.contains("Not done"), "over with the meat still in the fire: " + all);
        if (got == 3 && com.claudemod.director.ClaudeLife.handsFree(c)) { if (mark < 0) mark = t[0]; if (t[0] < mark + 40) return true; rules();
            ClaudeBodyTest.check(all.contains("{a1 running}") && all.contains("You stand by the furnace at " + xyz(at) + " for this job: 2 porkchop in"), "how long he stands there, told while he does: " + all); ClaudeBodyTest.check(!all.contains("[world] The furnace"), "he took it out himself, and was told it's done: " + all);
            done(stage, t, c, level, o, "3 porkchops cooked and on him in " + (mark - 40) / 20 + " s, one call"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, got + " of 3 cooked in a minute; " + c.currentTask + " " + c.tasks + " " + c.skillQueue + "; told: " + all);
        return true;
    }

    /** Stage 3036 (deaths 5 and 6 of the dragon run of 12-22): in his pocket by the spawner he killed a blaze with one hit at 10:44:01.2, and at 10:44:11.2 his mind heard "nothing gained for 30 s", four times in four minutes with four of them dead; it stopped the job, and at its end that read "over, with nothing to show for it and no word why". 71 s later he was dead. The hit that kills counts, and the kills are told. */
    private static boolean st3036(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54450, c, h, level, mock), cage = o.offset(-5, 0, 0); var pk = com.claudemod.entity.life.FortressFight.pocket(cage, cage.east());
        if (t[0] == 1) { com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 12) { level.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : pk.walls()) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", cage); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); }
        if (t[0] == 20) lead(said -> said.contains("isn't getting on: no new ground") ? call("a2", "stop", "") : said.contains("some rods") ? call("a1", "go", "\"to\":\"" + xyz(o.offset(10, 0, 8)) + "\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "get us some rods", false);
        if (t[0] < 41) return true; String all = api.all(), told = all;
        if (mark < 0) { ClaudeBodyTest.check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            c.tasks.clear(); c.dropCurrent = true; c.teleportTo(level, pk.cell().getX() + 0.5, pk.cell().getY(), pk.cell().getZ() + 0.5, 90f, 0f); c.tasks.add(new Task.Pocket(cage, pk.cell(), 7, 20 * 240)); mark = t[0]; return true; }
        if (t[0] == mark + 20 * 20) { var b = net.minecraft.world.entity.EntityType.BLAZE.create(level); b.moveTo(pk.window().getX() + 0.5, pk.window().getY(), pk.window().getZ() + 0.5, 0, 0); b.setHealth(5); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); foes.add(b); level.addFreshEntity(b); }
        boolean dead = !foes.isEmpty() && !foes.get(0).isAlive(), quiet = told.contains("isn't getting on: no new ground"); if (dead && t0 < 0) t0 = t[0];
        ClaudeBodyTest.check(!quiet || t0 > 0 && t[0] >= t0 + 20 * 28, "told he isn't getting on " + (t0 < 0 ? "with the blaze still up" : (t[0] - t0) / 20 + " s after he killed one") + ": " + told);
        ClaudeBodyTest.check(t[0] < mark + 20 * 90, "90 s in: blaze dead " + dead + ", told " + quiet + ", doing " + c.currentTask); if (!quiet || !told.contains("[body] Job 1 ") || !told.contains("stopped before its end")) return true;
        ClaudeBodyTest.check(told.contains("Killed in it so far: 1 Blaze"), "the kill not named while the job goes on: " + told); ClaudeBodyTest.check(told.contains("You killed the Blaze") && !told.contains("nothing to show"), "the job's end: " + told);
        rules(); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.FortressFight.reset(c); done(stage, t, c, level, o, "the killing hit counts: told of the quiet " + (t[0] - t0) / 20 + " s after it, with the kill named, and at the job's end"); return true;
    }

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
            ClaudeBodyTest.check(all.contains("[session]") && all.contains(who + ", who you're with,") && all.contains(" says: \"can you grab me 2 cobble from those rocks\"") /* (between them, whom they look at: the test player faces him or not, as the stage before left it) */, "what he was told: " + all);
            ClaudeBodyTest.check(all.contains("{b1} Job 1 ") && all.contains("Got 2 cobblestone"), "the dig's end as told to him: " + all);
            ClaudeBodyTest.check(all.contains("{b2} Job 2 ") && all.contains("Gone from your pack: 2 cobblestone"), "the hand-over's end as told to him: " + all);
            ClaudeBodyTest.check(asks == 3, asks + " requests, 3 wanted (their line, look and say, the two jobs; his last word is none)");
            done(stage, t, c, level, o, "two cobble asked for, dug and handed over by his own calls, 3 requests, " + (t0 - 40) / 20 + " s"); return true;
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
            ClaudeBodyTest.check(all.contains("{c1} Stopped: go ") && all.contains("{b1 failed} You stopped `go ") && all.contains("{a1} Job " + mark), "stop: " + all);
            ClaudeBodyTest.check(all.contains("{d1} A result arrived.") && c.blockPosition().distSqr(near) <= 9, "held till he was there: at " + xyz(c.blockPosition()) + "; " + all);
            done(stage, t, c, level, o, "told running on their word, the second walk told it waits, stopped and turned in one answer, held till there; " + api.heard.size() + " requests"); return true;
        }
        ClaudeBodyTest.check(t[0] < 60 + 20 * 30, "not back after 30 s, " + c.currentTask + "; told: " + all);
        return true;
    }

    /** Stage 2979: his hands on a job that goes nowhere, up and down the same two spots. He's woken after about 30 s with what, where and what is in the way, his hands still on it; on his `stop` they're free. Then one that ends the same way twice: told at the second. */
    private static boolean st2979(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54550, c, h, level, mock), a = o.offset(5, 0, 0), b = o.offset(-3, 0, 0), /* (he turns 2 before them, well inside his squares of ground: on the edge of one, a first step over it half a minute on was new ground) */ top = o.offset(0, 9, -8);
        if (t[0] == 10) level.setBlock(top.below(), Blocks.STONE.defaultBlockState(), 2);
        if (t[0] == 20) lead(said -> said.contains("walk a bit") ? call("a1", "go", "\"to\":\"" + xyz(a) + "\"") : said.contains("up there") ? call("c1", "go", "\"to\":\"" + xyz(top) + "\"") : said.contains("{c1}") ? call("c2", "go", "\"to\":\"" + xyz(top) + "\"") : said.contains("{c2}") ? call("c3", "go", "\"to\":\"" + xyz(o.offset(14, 0, 14)) + "\"") : said.contains("some iron") ? call("e1", "go", "\"to\":\"" + xyz(o.offset(-14, 0, 14)) + "\"") : said.contains("three times over") ? call("f1", "stop", "") : said.contains("isn't getting on") ? call(said.contains("failed twice") ? "d1" : "b1", "stop", "") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "walk a bit", false);
        if (t[0] == 42) Job.on(c).price = 0; // (a walk priced at a second is told late after 16 s: here it is the ground and the pack that say it)
        if (t[0] >= 42 && t[0] % 10 == 2 && mark < 0 && c.tasks.size() < 6 && Job.on(c) != null) { c.tasks.addFirst(new Task.GoTo(a.offset(0, 0, t[0] / 10 % 3 - 1), 2)); c.tasks.addFirst(new Task.GoTo(b.offset(0, 0, t[0] / 10 % 3 - 1), 2)); } // (what a gather that walks past the same drops does to him)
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

    /** Stages 2964 to 2967 (G30, the dragon run of 12-22: his branch hit lava at 05:05:54, the end wall before it went on his lava list, and build_portal said "no lava in sight and none I've seen: branching" six times till 05:19, 17 minutes of it): lava shut in by his own mine is lava he knows. An iron pick on him; 2964: diamonds for a pick too; 2965: none, an empty bucket; 2966: a full one and the way out a few steps, so the lava by the bucket is cheaper; 2967 (05:24:48): the pick made, the bucket empty and the only water up at his mine's entrance. */
    private static boolean st2964(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean far = stage[0] == 2967, gems = stage[0] == 2964 || far, full = stage[0] != 2965; int up = 20, w = 50; // (2966: diamonds, but the way out so short that the bucket is cheaper)
        BlockPos o = scene(t, 55050, c, h, level, mock), mouth = o.offset(5, 0, -1), wall = mouth.north(6); // (the end wall, the pool behind it; he's in the tunnel at o)
        if (far && (t[0] == 1 || t[0] % 10 == 0)) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.west(w + up)), 4, o.west(w + up));
        if (t[0] == 9) { // (before he's set down in it)
            com.claudemod.entity.life.LessonWords.reset(c); // (the pocket of the stage before, solid rock in this one)
            for (BlockPos p : BlockPos.betweenClosed(o.offset(far ? -w - up - 14 : -5, -4, -14), o.offset(12, far ? up + 4 : 6, 3))) level.setBlock(p, (!far && p.getY() == o.getY() + 6 || p.getY() == o.getY() + up - 1 ? Blocks.GRASS_BLOCK : p.getY() < o.getY() + up ? Blocks.DEEPSLATE : Blocks.AIR).defaultBlockState(), 2);
            var b = new com.claudemod.entity.life.MineBlueprint(far ? o.offset(-w - up, up, 0) : o.west(5), net.minecraft.core.Direction.EAST, 1, 3); b.segments.get(0).n = far ? up + 1 : 1; b.invalidate();
            BlockPos foot = b.rows().get(b.rows().size() - 1).feet()[0].east();
            b.segments.add(new com.claudemod.entity.life.MineBlueprint.Segment(com.claudemod.entity.life.MineBlueprint.Kind.FLAT, foot, net.minecraft.core.Direction.EAST, o.getX() + 8 - foot.getX(), null)); b.invalidate();
            if (far) { ClaudeBodyTest.check(foot.getY() == o.getY(), "the stairs end at " + foot + ", the tunnel is at " + o); for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) level.setBlock(o.offset(-w - up - 9 + x, up - 1, -4 + z), Blocks.WATER.defaultBlockState(), 2); }
            b.segments.add(new com.claudemod.entity.life.MineBlueprint.Segment(com.claudemod.entity.life.MineBlueprint.Kind.BRANCH, mouth, net.minecraft.core.Direction.NORTH, 6, null)); b.invalidate();
            for (var r : b.rows()) for (BlockPos f : r.feet()) for (int yy = 0; yy < r.height(); yy++) level.setBlock(f.above(yy), Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos p : BlockPos.betweenClosed(wall.offset(-3, 0, -4), wall.offset(1, 2, -1))) level.setBlock(p, Blocks.LAVA.defaultBlockState(), 2);
            for (int k = 0; k <= 1; k++) level.setBlock(wall.offset(-1, 2, k), Blocks.LAVA.defaultBlockState(), 2); // (as his lay: 526 -56 -259 and -260 beside the branch, a cell over his head)
            mine = b;
        }
        if (t[0] == 10) {
            var L = com.claudemod.director.ClaudeLife.lavaSeen(c); L.clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.attempts.clear(); c.house = null; c.prefs.put("mine_model", "blueprint");
            c.blueprint = mine; com.claudemod.director.ClaudeLife.bpSync(c); mine.lavaHit = wall; // (as the branch leaves it: noteLava puts it on his list)
            for (var it : new ItemStack[] {new ItemStack(far ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(full && !far ? Items.WATER_BUCKET : Items.BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.STICK, 4), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.TORCH, 16), new ItemStack(Items.BREAD, 8)}) c.getInventory().add(it);
            if (full) c.getInventory().add(new ItemStack(Items.DIAMOND, 17));
            if (stage[0] == 2964) mine.entrance = o.offset(-150, 122, 0); // (as far as his was: 374 64 -296 from 527 -58 -259)
        }
        if (t[0] == 20) lead(said -> said.contains("a portal") && said.contains("says") ? call("a1", "skill", "\"name\":\"build_portal\",\"for\":\"me\"") : "");
        if (t[0] == 160) { ClaudeBodyTest.check(com.claudemod.director.ClaudeLife.lavaSeen(c).contains(wall), "the end wall isn't on his lava list: " + com.claudemod.director.ClaudeLife.lavaSeen(c)); ChatListener.respond(mock[0], "make yourself a portal", false); }
        if (t[0] < 161) return true;
        String last = String.valueOf(c.lastSkillLine); ClaudeBodyTest.check(!last.contains("none I've seen"), "with the pool behind " + wall.toShortString() + " on his list: " + last);
        ClaudeBodyTest.check(c.getHealth() >= 19 && !c.isOnFire(), "hurt at the lava (" + c.getHealth() + ") at " + c.blockPosition().toShortString() + ": " + last);
        int obs = c.getInventory().countItem(Items.OBSIDIAN); boolean open = !level.getBlockState(wall).isSolid() || !level.getBlockState(wall.above()).isSolid(), sees = Perception.knownLava(c).stream().anyMatch(q -> q.distSqr(wall) <= 16 && level.getFluidState(q).isSource());
        if (!gems && open && sees && mark < 0) mark = t[0];
        if (gems ? obs >= 2 : mark > 0 && t[0] > mark + 100) { rules(); c.blueprint = null; c.prefs.put("mine_model", "legacy"); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); done(stage, t, c, level, o, gems ? (far ? "down his mine with the water, and " : "a diamond pick out of his diamonds, and ") + obs + " obsidian at the pool behind his wall in " + (t[0] - 160) / 20 + " s" : "the pool behind his wall open and in sight " + (mark - 160) / 20 + " s after the word, unhurt; then: " + last); return true; }
        ClaudeBodyTest.check(t[0] < 160 + 20 * (far ? 180 : gems ? 120 : 60), (gems ? obs + " obsidian" : "wall open " + open + ", lava in sight " + sees) + "; " + last + "; " + c.currentTask + " " + c.tasks + " " + c.skillQueue + " at " + c.blockPosition().toShortString());
        return true;
    }
    private static com.claudemod.entity.life.MineBlueprint mine;

    /** Stages 2968 and 2969 (G31, the dragon run of 12-22: ten stacks of cobbled deepslate on him from 05:13 on, no slot for a stone pick, the iron one on the rock). 2968: his pack is full in the middle of a job (05:05:26, 05:13:27: he stopped jobs of 471 s to throw it out; 05:17:13: no pick made, and only the log knew): he hears what his job goes without and what fills his pack, and throws it out while the job goes on. 2969 (05:13:27, 05:15:20: 575 thrown at his feet, 511 back on him 7 s later, then 640 in 20 s): what he threw out with his hands free stays out while he works on the same spot, and `take` gets it back. */
    private static boolean st2968(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean free = stage[0] == 2969; BlockPos o = scene(t, 55150, c, h, level, mock); int deep = c.getInventory().countItem(Items.COBBLED_DEEPSLATE), tuff = c.getInventory().countItem(Items.TUFF);
        if (t[0] == 9) for (BlockPos p : BlockPos.betweenClosed(o.offset(4, 0, -4), o.offset(9, 4, 4))) level.setBlock(p, Blocks.TUFF.defaultBlockState(), 2); // (a hill of tuff before him)
        if (t[0] == 25) { // (his mind on since 20: before that his body throws its own junk out of a full pack)
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); for (int k = 0; k < 10; k++) c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 64));
            for (var it : new net.minecraft.world.item.Item[] {Items.TUFF, Items.BREAD, Items.STICK, Items.CRAFTING_TABLE, Items.FEATHER, Items.STRING, Items.COAL, Items.FURNACE, Items.FLINT_AND_STEEL, Items.RAW_IRON, Items.GOLD_INGOT, Items.BOW, Items.IRON_SWORD, Items.BUCKET, Items.TORCH, Items.REDSTONE, Items.BOOK, Items.PAPER, Items.LEATHER, Items.LAPIS_LAZULI, Items.FLINT, Items.GUNPOWDER, Items.BONE, Items.QUARTZ, Items.SUGAR, Items.CLAY_BALL}) c.getInventory().add(new ItemStack(it, it.getDefaultMaxStackSize() == 1 ? 1 : it == Items.STICK ? 8 : 2));
        }
        if (t[0] == 20) lead(said -> said.contains("some tuff") ? call("a1", "skill", "\"name\":\"collect\",\"target\":\"tuff\",\"count\":24") : said.contains("[body] No free slot") || said.contains("lighten") ? call("a2", "put", "\"what\":\"cobbled_deepslate\",\"count\":576,\"to\":\"ground\"") : said.contains("back again") ? call("a3", "take", "\"what\":\"cobbled_deepslate\"") : "");
        if (free && t[0] < 80) { c.setYRot(-90); c.setYHeadRot(-90); c.setXRot(0); } // (his eyes on the hill, where he'll work)
        if (t[0] == 60) { ClaudeBodyTest.check(deep == 640 && c.getInventory().getFreeSlot() < 0, "set up with " + deep + " cobbled deepslate, free slot " + c.getInventory().getFreeSlot()); ChatListener.respond(mock[0], free ? "lighten your pack" : "get me some tuff", false); }
        if (t[0] < 61) return true; String all = api.all(), end = all.substring(Math.max(0, all.length() - 1500));
        if (free) {
            if (t[0] == 100) { ClaudeBodyTest.check(deep == 64, "576 thrown out, " + deep + " on him: " + end); ChatListener.respond(mock[0], "and now some tuff", false); }
            if (mark < 0 && t[0] > 100) { ClaudeBodyTest.check(deep <= 64, "he had thrown 576 out, and at his work " + (deep - 64) + " are back on him: " + end); if (tuff >= 24) { mark = t[0]; ChatListener.respond(mock[0], "I want it back again, take it", false); } }
            if (mark > 0 && deep >= 256) { rules(); done(stage, t, c, level, o, "576 thrown out, none back on him over " + tuff + " tuff dug on the same spot; taken back at his word: " + deep); return true; }
            ClaudeBodyTest.check(t[0] < 60 + 20 * 90, tuff + " of 24 tuff, " + deep + " cobbled deepslate on him: " + end); return true;
        }
        if (mark < 0 && all.contains("{a2}")) mark = t[0];
        if (mark > 0 && t[0] == mark + 60) { ClaudeBodyTest.check(deep <= 64, "3 s after his word to throw 576 out in the middle of the job, " + deep + " on him: " + end); ClaudeBodyTest.check(all.contains("your job would make") && all.contains("10 slots of cobbled_deepslate (640)"), "what his job goes without and what fills his pack he wasn't told: " + end); }
        if (mark > 0 && tuff >= 24 && t[0] > mark + 60) { ClaudeBodyTest.check(c.getInventory().countItem(Items.STONE_PICKAXE) > 0, "nine slots free, and no stone pick made for the rest of the rock: " + end); ClaudeBodyTest.check(deep <= 64, "thrown out, and " + deep + " on him at the job's end: " + end); rules(); done(stage, t, c, level, o, "his pack full in the middle of a job: told what fills it, 576 thrown out while the job went on, " + tuff + " tuff in " + (t[0] - 60) / 20 + " s"); return true; }
        ClaudeBodyTest.check(t[0] < 60 + 20 * 90, tuff + " of 24 tuff, " + deep + " cobbled deepslate on him: " + end);
        return true;
    }

    /** Stage 2960 (the dragon run of 12-22, 04:14:43: 2 salmon set to cook in the middle of gear_up, and he left for the mine with 0 meals, three of them cooked behind him; in the zombies' cave with 9 food): what a job cooks for its own next step it stands by for. */
    private static boolean st2960(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54850, c, h, level, mock), at = o.offset(3, 0, 0), table = o.offset(3, 0, 2);
        if (t[0] == 10) { level.setBlock(at, Blocks.FURNACE.defaultBlockState(), 3); level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); Perception.sawCell(c, level, at); Perception.sawCell(c, level, table); c.getInventory().add(new ItemStack(Items.RAW_IRON, 6)); c.getInventory().add(new ItemStack(Items.COAL, 4)); }
        if (t[0] == 20) lead(said -> said.contains("bucket") && said.contains("says") ? call("a1", "skill", "\"name\":\"obtain\",\"target\":\"bucket\",\"count\":2,\"for\":\"" + mock[0].getGameProfile().getName() + "\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "make us two buckets", false);
        if (t[0] < 41) return true; String all = api.all(); int got = c.getInventory().countItem(Items.BUCKET);
        if (got == 2) { rules(); ClaudeBodyTest.check(!all.contains("isn't getting on"), "he stood by the furnace, and was told it isn't getting on: " + all); done(stage, t, c, level, o, "6 raw iron to two buckets in " + (t[0] - 40) / 20 + " s"); return true; } // (60 s of cooking)
        ClaudeBodyTest.check(t[0] < 40 + 20 * 100, got + " buckets after 100 s; " + c.currentTask + " " + c.tasks + " " + c.skillQueue + " at " + c.blockPosition() + "; told: " + all);
        return true;
    }

    /** Stage 2961 (the dragon run of 12-22, 04:37:03: at the lake's edge with an empty bucket, "that spot is empty: the click goes on a face beside it", then "no water in your sight", and off to the caves without water): the bucket on water fills, by the spot and by name. */
    private static boolean st2961(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54850, c, h, level, mock), pond = o.offset(3, -1, 0); // (two sources in the floor, two blocks before him)
        if (t[0] == 10) { for (int x = 0; x < 2; x++) { level.setBlock(pond.offset(x, -1, 0), Blocks.STONE.defaultBlockState(), 3); level.setBlock(pond.offset(x, 0, 0), Blocks.WATER.defaultBlockState(), 3); } c.getInventory().add(new ItemStack(Items.BUCKET, 2)); }
        if (t[0] == 20) lead(said -> said.contains("by the spot") ? call("a1", "use", "\"with\":\"bucket\",\"on\":\"" + xyz(pond) + "\"") : said.contains("by its name") ? call("a2", "use", "\"with\":\"bucket\",\"on\":\"water\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "water, by the spot", false);
        if (t[0] < 41) return true; String all = api.all(); int got = c.getInventory().countItem(Items.WATER_BUCKET);
        if (t[0] == 160) { ClaudeBodyTest.check(got == 1, "the bucket on the water at " + xyz(pond) + ": " + all); ChatListener.respond(mock[0], "and by its name", false); }
        if (got == 2) { rules(); done(stage, t, c, level, o, "both buckets full, by the spot and by name"); return true; }
        ClaudeBodyTest.check(t[0] < 300, "the bucket on \"water\" with one source left two blocks off: " + all);
        return true;
    }

    /** Stage 2962 (the dragon run of 12-22: lava stopped his body three times while his mind looked for lava, and nobody told it; gravel in two of his looks, then "no gravel lying open within 44 blocks", 41 from it): what his eyes pass while his hands work he hears of once, and finds again by its name. */
    private static boolean st2962(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54950, c, h, level, mock), gap = o.offset(15, 0, -9), gravel = o.offset(9, 0, -13), lava = o.offset(12, -1, -12); // (a shed with one opening: nothing in it shows from outside)
        if (t[0] == 2) { for (int y = 0; y < 5; y++) { for (int x = 4; x <= 13; x++) level.setBlock(o.offset(x, y, -9), Blocks.STONE.defaultBlockState(), 3); for (int z = -16; z <= -9; z++) level.setBlock(o.offset(4, y, z), Blocks.STONE.defaultBlockState(), 3); } level.setBlock(gravel, Blocks.GRAVEL.defaultBlockState(), 3); level.setBlock(lava, Blocks.LAVA.defaultBlockState(), 3); }
        if (t[0] == 20) lead(said -> said.contains("over there") ? call("a1", "go", "\"to\":\"" + xyz(gap) + "\"") : said.contains("any lava") ? call("a2", "look", "\"at\":\"lava\"") : said.contains("back here") ? call("a3", "go", "\"to\":\"" + xyz(o.offset(-10, 0, 6)) + "\"") : said.contains("seen gravel") ? call("a4", "look", "\"at\":\"gravel\"") : said.contains("dig some") ? call("a5", "skill", "\"name\":\"collect\",\"target\":\"gravel\",\"count\":1") : said.contains("walk to it") ? call("a6", "go", "\"to\":\"gravel\"") : "");
        if (t[0] == 60) ChatListener.respond(mock[0], "go over there", false);
        if (t[0] < 60) return true; String all = api.all();
        if (t[0] == 260) { ClaudeBodyTest.check(c.blockPosition().closerThan(gap, 3), "not at the opening: " + c.blockPosition()); String s = String.valueOf(c.mind.kinds()); for (BlockPos q : List.of(gravel, lava)) ClaudeBodyTest.check(s.contains(xyz(q)), "he stood before " + xyz(q) + " and it left nothing with him: " + s); ChatListener.respond(mock[0], "any lava?", false); }
        if (t[0] == 300) { String s = all; for (String w : List.of("gravel at " + xyz(gravel), "lava at " + xyz(lava))) ClaudeBodyTest.check(s.matches("(?s).*New to your eyes: [^\n]*" + w + ".*"), "he stood before the " + w + " and was told nothing: " + s); ClaudeBodyTest.check(s.contains("lava in sight at " + xyz(lava)), "looking for lava with it before him: " + s); ChatListener.respond(mock[0], "come back here", false); }
        if (t[0] == 560) { ClaudeBodyTest.check(!c.blockPosition().closerThan(gravel, 20), "not back: " + c.blockPosition()); ChatListener.respond(mock[0], "have you seen gravel?", false); }
        if (t[0] == 600) { ClaudeBodyTest.check(all.contains("You last saw gravel at " + xyz(gravel)), "asked where gravel is: " + all.substring(Math.max(0, all.length() - 900))); ChatListener.respond(mock[0], "so walk to it", false); }
        if (t[0] > 600 && c.blockPosition().closerThan(gravel, 4)) { rules(); done(stage, t, c, level, o, "told of the lava and the gravel once, and back at the gravel by its name"); return true; }
        ClaudeBodyTest.check(t[0] < 1000, "told to walk to the gravel he saw, he's at " + c.blockPosition() + ": " + all.substring(Math.max(0, all.length() - 900)));
        return true;
    }

    /** Stage 2981: what binds his tools. A block they set, their dog, a thing they dropped: not without their own words, and words they never said don't count. What lies behind a wall isn't listed, and a spot he hasn't seen isn't told. */
    private static boolean st2981(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 54750, c, h, level, mock), theirs = o.offset(3, 0, 0), box = o.offset(-6, 0, 0); String quote = "\"permission\":\"sure break it\"";
        if (t[0] == 10) {
            level.setBlock(theirs, Blocks.STONE.defaultBlockState(), 2); com.claudemod.entity.life.Owners.put(mock[0], level, theirs); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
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
    private static void drop(ServerLevel level, BlockPos p, Item it, ServerPlayer by) { var e = new ItemEntity(level, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, new ItemStack(it)); e.setDeltaMovement(0, 0, 0); if (by != null) { e.setThrower(by); e.getPersistentData().putUUID("claude:owner", by.getUUID()); /* (as a throw marks it: Owners.onToss) */ } e.setPickUpDelay(32767); level.addFreshEntity(e); }

    /**
     * Stage 2003 (audit of the body 12-22, row 6; rr-audit 00:50:03: he asked for wool for a bed, "failed: it's night and I've nothing proper to fight with or wear ... shelter till morning"). The last 30 s of the night, so any trip out is
     * priced against a short wait, with a stone pickaxe and nothing on: a sheep 10 off, logs off a tree 9 off, wool again with no sheep in sight, a look round. What he decided on is begun, not refused, and its end says what the dark was
     * worth. The body's own asking, no step of his, still hears no.
     */
    private static boolean st2003(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56250, c, h, level, mock); final int late = 23460 - 20 * 30;
        if (t[0] == 10) { off.clear(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); ClaudeBodyTest.baseTree(level, o.offset(-9, 0, 0)); }
        if (t[0] == 20) { foe(level, net.minecraft.world.entity.EntityType.SHEEP, o.offset(0, 0, -10)); String wool = "\"name\":\"collect\",\"target\":\"white_wool\",\"count\":1", round = "\"name\":\"explore\"";
            lead(said -> said.contains("a bed") ? call("a1", "skill", wool) : said.contains("{a1}") ? call("b1", "skill", "\"name\":\"collect\",\"target\":\"logs\",\"count\":2") : said.contains("{b1}") ? call("c1", "skill", wool)
                : said.contains("that'll do") ? call("c2", "stop", "") + "," + call("d1", "skill", round) : said.contains("{c1}") && !said.contains("{c2}") ? call("d1", "skill", round) : ""); }
        if (t[0] == 40) { level.setDayTime(late); ChatListener.respond(mock[0], "we need a bed", false); }
        if (t[0] < 41) return true; level.setDayTime(late); if (c.getHealth() < 10) c.setHealth(20); String all = api.all(), on = Job.on(c) == null ? "" : Job.on(c).what; boolean walks = c.currentTask instanceof Task.GoTo;
        if (t[0] == 60 && com.claudemod.director.ClaudeLife.nightOutsideNo(c, level, o.offset(12, 0, 0), 120, false) == null) off.add("the body's own asking hears no night any more");
        if (mark < 0 && all.contains("{b1}") && on.contains("white_wool") && walks) { mark = t[0]; ChatListener.respond(mock[0], "that'll do", false); }
        boolean out = on.contains("explore") && walks && all.contains("{c1}"); /* (the stopped search's end goes out with his next request) */ if (!out && !all.contains("{d1}") && t[0] < 40 + 20 * 90) return true;
        for (String id : new String[] {"a1", "b1", "c1", "d1"}) { String l = all.lines().filter(x -> x.contains("{" + id + "}")).findFirst().orElse("");
            if (l.contains("it's night and I") || l.contains("shelter till morning")) off.add("refused: " + l); else if (l.isEmpty() && !(id.equals("d1") && out)) off.add(id + " has no end"); else if ((id.equals("b1") || id.equals("c1")) && !l.contains("HP of hits")) off.add("its end doesn't say what the dark was worth: " + l); }
        int wool = c.inventory.count(s -> s.is(Items.WHITE_WOOL)), logs = c.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.LOGS)); if (wool < 1) off.add("no wool off the sheep"); if (logs < 2) off.add(logs + " logs off the tree");
        rules(); String why = String.join("; ", off); level.setDayTime(6000); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), why + "; told: " + all);
        done(stage, t, c, level, o, "by night with nothing on: " + wool + " wool, " + logs + " logs, the search and the look round begun, told what the dark was worth; the body's own asking still hears no"); return true;
    }

    /**
     * Stage 2004 (audit of the body 12-22, row 7; rr-audit 01:33:55-01:34:34: "protecting them from a crab" six times in 40 s). A zombie 3 off them and a creeper 5 off that aren't after them: he lets both be, and his mind is told of each once.
     * The zombie has hit them: he's on it. With a husk on them, no sword and the makings of one, he makes none, and his mind hears it. A creeper that goes for them is met.
     */
    private static boolean st2004(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56350, c, h, level, mock); ServerPlayer p = mock[0]; String who = p.getGameProfile().getName();
        if (t[0] == 10) { off.clear(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setLastHurtByMob(null); }
        if (t[0] == 20) lead(said -> "");
        if (t[0] == 40) { foe(level, net.minecraft.world.entity.EntityType.ZOMBIE, o.offset(3, 0, 5)).setNoAi(true); foe(level, net.minecraft.world.entity.EntityType.CREEPER, o.offset(-5, 0, 6)).setNoAi(true); }
        if (t[0] < 41) return true; p.setHealth(20); c.setHealth(20); level.setDayTime(18000); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.glance(c);
        var z = foes.get(0); int hit = 40 + 20 * 10, bare = hit + 20 * 8, last = bare + 20 * 6;
        if (t[0] < hit) { if (off.isEmpty() && (c.urgentAttacker != null || c.currentTask instanceof Task.Attack)) off.add("two by them that aren't after them, and " + (t[0] - 40) / 20.0 + " s in he goes for one"); if (t[0] == hit - 40) ChatListener.respond(p, "all good?", false); return true; }
        if (t[0] == hit) { for (String k : new String[] {"zombie", "creeper"}) { long n = api.all().lines().filter(x -> x.contains("[world]") && x.toLowerCase(java.util.Locale.ROOT).contains(k) && x.contains(who)).count(); if (n != 1) off.add("his mind was told " + n + " times of the " + k + " by them"); }
            foes.get(1).discard(); c.urgentAttacker = null; c.dropCurrent = true; z.setHealth(z.getMaxHealth()); c.lastGuardTarget = null; p.setLastHurtByMob(z); return true; }
        if (t[0] < bare) { if (mark < 0 && (z.getUUID().equals(c.urgentAttacker) || z.getHealth() < z.getMaxHealth())) mark = t[0]; if (t[0] == bare - 1 && mark < 0) off.add("it hit them, and in 8 s he wasn't on it"); return true; }
        if (t[0] == bare) { z.discard(); p.setLastHurtByMob(null); c.urgentAttacker = null; c.dropCurrent = true; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 8)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 8)); c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE));
            var husk = foe(level, net.minecraft.world.entity.EntityType.HUSK, o.offset(2, 0, 7)); husk.setNoAi(true); p.setLastHurtByMob(husk); return true; }
        if (t[0] == last - 40) ChatListener.respond(p, "you there?", false);
        if (t[0] < last) return true;
        if (t[0] == last) { if (c.inventory.count(s -> s.getItem() instanceof net.minecraft.world.item.SwordItem) > 0 || c.inventory.count(s -> s.is(Items.CRAFTING_TABLE)) < 1) off.add("a husk on them, and he crafts"); if (!api.all().toLowerCase(java.util.Locale.ROOT).contains("husk")) off.add("a husk on them, no sword on him, and his mind isn't told");
            foes.get(2).discard(); p.setLastHurtByMob(null); c.urgentAttacker = null; c.dropCurrent = true; c.getInventory().add(new ItemStack(Items.IRON_SWORD)); { var nc = foe(level, net.minecraft.world.entity.EntityType.CREEPER, o.offset(5, 0, 8)); nc.setNoAi(true); nc.setTarget(p); } return true; }
        var cr = foes.get(3); cr.setTarget(p); boolean met = c.currentTask instanceof Task.Attack ca && ca.target().equals(cr.getUUID()) || cr.getHealth() < cr.getMaxHealth(); /* (the slot alone was green while he ran from it) */ if (!met && t[0] < last + 20 * 8) return true; if (!met) off.add("a creeper goes for them, and in 8 s he wasn't on it");
        cr.discard(); rules(); String why = String.join("; ", off); level.setDayTime(6000); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), why + "; told: " + api.all());
        done(stage, t, c, level, o, "let be while they only stand by, told of each once; on the one that hit them after " + (mark - hit) + " ticks; no sword made; the creeper after them met in " + (t[0] - last) + " ticks"); return true;
    }
    private static net.minecraft.world.entity.Mob foe(ServerLevel level, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> k, BlockPos at) { var m = k.create(level); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); m.setPersistenceRequired(); level.addFreshEntity(m); foes.add(m); return m; }
    /**
     * Stage 2005 (rr-audit 02:30:05 12-22, BUGS.md G9: guard took him out of his tunnel for a king crab on them, rightly, and his mind heard nothing: his next torch was meant for where he no longer stood). He digs at a wall and a zombie 8 off
     * hits them: he goes for it, and his mind hears as it begins what for and from where, and after it that it's dead and where he is now, once each. A husk that vanishes mid-fight isn't called dead, and with his hands free he hears it at once.
     */
    private static boolean st2005(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56750, c, h, level, mock); ServerPlayer p = mock[0]; String who = p.getGameProfile().getName();
        if (t[0] == 10) { off.clear(); spots.clear(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setLastHurtByMob(null);
            for (int k = 0; k < 8; k++) level.setBlockAndUpdate(o.offset(2, k % 2, k / 2 - 2), Blocks.STONE.defaultBlockState()); }
        if (t[0] == 20) { String at = java.util.stream.IntStream.range(0, 8).mapToObj(k -> "\"" + xyz(o.offset(2, 1 - k % 2, k / 2 - 2)) + "\"").collect(java.util.stream.Collectors.joining(",")); lead(said -> said.contains("dig that wall") ? call("d1", "dig", "\"at\":[" + at + "]") : ""); }
        if (t[0] == 40) ChatListener.respond(p, "dig that wall", false);
        if (t[0] < 70) return true; p.setHealth(20); c.setHealth(20); level.setDayTime(18000); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.glance(c);
        if (t[0] == 70) { if (com.claudemod.director.ClaudeLife.handsFree(c)) off.add("he isn't at the wall yet"); var z = foe(level, net.minecraft.world.entity.EntityType.ZOMBIE, o.offset(4, 0, 7)); z.setNoAi(true); p.setLastHurtByMob(z); return true; }
        var m = foes.get(foes.size() - 1); boolean second = foes.size() > 1; String kind = second ? "husk" : "zombie"; int from = second ? mark : 70;
        if (!spots.contains("on")) { spots.add(xyz(c.blockPosition())); if (c.currentTask instanceof Task.Attack a && a.target().equals(m.getUUID())) { spots.add("on"); hitAt = t[0]; } }
        if (second && !m.isRemoved()) { m.setHealth(m.getMaxHealth()); if (spots.contains("on") && t[0] - hitAt >= 10) m.discard(); }
        var told = api.all().lines().filter(x -> x.contains("[body]") && x.toLowerCase(java.util.Locale.ROOT).contains(kind)).distinct().dropWhile(x -> x.contains("New to your eyes")).toList(); // (a turn asked again with his job still running carries the same line again; seen before it struck, it was new to his eyes, after that it isn't)
        if ((m.isAlive() || told.size() < 2 || !com.claudemod.director.ClaudeLife.handsFree(c)) && t[0] < from + 20 * 25) return true;
        if (!spots.contains("on")) off.add("a " + kind + " has hit them, and he never went for it"); else if (told.size() != 2) off.add("he went for the " + kind + " and is at " + xyz(c.blockPosition()) + ", was at " + spots.get(0) + ", and his mind was told of it " + told.size() + " times, not as it began and once it was over");
        else { String a = told.get(0), b = told.get(1); if (!a.contains(who) || spots.stream().noneMatch(a::contains)) off.add("as it begins he doesn't hear for whom and from where: " + a);
            if (b.contains("is dead") == second || spots.stream().noneMatch(b::contains)) off.add("after it he doesn't hear what became of the " + kind + " and where he was: " + b); }
        if (!second && off.isEmpty()) { mark = t[0]; spots.clear(); var k = foe(level, net.minecraft.world.entity.EntityType.HUSK, o.offset(-4, 0, 7)); k.setNoAi(true); p.setLastHurtByMob(k); return true; }
        foes.forEach(net.minecraft.world.entity.Entity::discard); rules(); String why = String.join("; ", off); level.setDayTime(6000); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), why + "; told: " + api.all());
        done(stage, t, c, level, o, "told as he was pulled off, for whom and from where; told the zombie is dead, and of the husk only that it's gone"); return true;
    }
    private static final List<String> spots = new ArrayList<>(); private static int hitAt;
    /**
     * Stage 2006 (rr-audit 03:13:53-03:14:03 12-22: a second caveclops 15 off hit him and he went for it; a second later guard saw a rotatick on them and went unheard, his own fight on, and he was led 6 -> 36 blocks off while they took seven hits).
     * Three fights, a hit on him each time. A skeleton 15 off shoots him and nobody is on them: he goes for it, as ever; on his way a zombie is on them, the other side: he turns for it, then for the husk that joins it, and the skeleton that shoots him still comes last.
     * A husk one swing from dead at his side, a zombie on them: the swing first. A skeleton that lets him be once he's on his way, a zombie on them: the zombie, and no walk back after the skeleton.
     */
    private static boolean st2006(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56850, c, h, level, mock); ServerPlayer p = mock[0]; var skel = net.minecraft.world.entity.EntityType.SKELETON; var zombie = net.minecraft.world.entity.EntityType.ZOMBIE; var husk = net.minecraft.world.entity.EntityType.HUSK;
        if (t[0] == 10) { off.clear(); spots.clear(); part = 0; c.getInventory().add(new ItemStack(Items.IRON_SWORD)); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setLastHurtByMob(null); }
        if (t[0] == 20) lead(said -> "");
        if (t[0] < 60) return true; p.setHealth(20); c.setHealth(20); level.setDayTime(18000); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.glance(c);
        if (t[0] == 60 || mark == -2) { foes.forEach(net.minecraft.world.entity.Entity::discard); foes.clear(); spots.clear(); p.setLastHurtByMob(null); c.tasks.clear(); c.dropCurrent = true; c.urgentAttacker = null; c.lastGuardTarget = null; c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); Watchdog.teleported(c); mark = -3; hitAt = t[0]; return true; }
        if (mark == -3) { if (t[0] < hitAt + 20) return true; mark = -1; hitAt = t[0]; var one = foe(level, part == 1 ? husk : skel, part == 1 ? o.offset(2, 0, 0) : o.offset(0, 0, -15)); one.setNoAi(true); one.setTarget(c); if (part == 1) one.setHealth(5); }
        var his = foes.get(0); if ((t[0] - hitAt) % 25 == 0 && his.isAlive() && his.getTarget() == c) c.hurt(level.damageSources().mobAttack(his), 2);
        if (mark < 0 && (part == 1 || c.distanceTo(his) < 11)) { mark = t[0]; var z = foe(level, zombie, o.offset(0, 0, 7)); z.setNoAi(true); if (part == 2) his.setTarget(null); }
        if (part == 0 && foes.size() == 2 && foes.get(1).getHealth() < 20) foe(level, husk, o.offset(3, 0, 6)).setNoAi(true);
        for (int k = 1; k < foes.size(); k++) if (foes.get(k).isAlive()) { foes.get(k).setTarget(p); p.setLastHurtByMob(foes.get(k)); }
        for (var m : foes) { String n = m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); if (!m.isAlive() && !spots.contains(n)) { spots.add(n); hitAt2 = t[0]; } }
        List<String> want = part == 0 ? List.of("zombie", "husk", "skeleton") : part == 1 ? List.of("husk", "zombie") : List.of("zombie"); boolean all = spots.size() >= want.size(); if (mark > 0 && all && part == 2 && t[0] < hitAt2 + 80 && !spots.contains("skeleton")) return true;
        if (!all && t[0] < (mark > 0 ? mark : hitAt) + 20 * 30) return true;
        String how = new String[] {"a skeleton shooting him from 15 off, then a zombie and a husk on them", "a husk one swing from dead on him, a zombie on them", "a skeleton that has let him be, a zombie on them"}[part];
        if (mark < 0) off.add(how + ": hit with nobody on them, and he never went for it"); else if (!spots.equals(want)) off.add(how + ": down went " + (spots.isEmpty() ? "none" : String.join(", ", spots)) + " in " + (t[0] - mark) / 20 + " s, not " + String.join(", ", want)); else took += (took.isEmpty() ? "" : ", ") + (hitAt2 - mark) / 20.0 + " s";
        if (part < 2) { part++; mark = -2; return true; }
        foes.forEach(net.minecraft.world.entity.Entity::discard); p.setLastHurtByMob(null); rules(); String why = String.join("; ", off), s = took; took = ""; level.setDayTime(6000); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), why);
        done(stage, t, c, level, o, "the ones on them first and his own after, one a swing from dead first, one that let him be let go (" + s + ")"); return true;
    }
    private static int part, hitAt2; private static String took = "";
    /** What went wrong in a stage of several parts. */
    /** A creeper whose pathfinder says it reaches whoever it is asked about and whose way ends where it stands, as a zombie's over his sealed tunnel did (stage 2549). */
    private static net.minecraft.world.entity.Mob sureCreeper(ServerLevel level, BlockPos at) {
        var m = new net.minecraft.world.entity.monster.Creeper(net.minecraft.world.entity.EntityType.CREEPER, level) {
            @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level l) { return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, l) {
                @Override public net.minecraft.world.level.pathfinder.Path createPath(BlockPos to, int near) { BlockPos p = mob.blockPosition(); return new net.minecraft.world.level.pathfinder.Path(List.of(new net.minecraft.world.level.pathfinder.Node(p.getX(), p.getY(), p.getZ())), to, true); }
                @Override public net.minecraft.world.level.pathfinder.Path createPath(net.minecraft.world.entity.Entity to, int near) { return createPath(to.blockPosition(), near); } }; } };
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); foes.add(m); return m;
    }
    private static void iron(ClaudeEntity c) { c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        for (var i : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.BREAD, 8)}) c.getInventory().add(i); }
    /**
     * Stage 2009 (rr-audit 04:26:19-21 12-22, BUGS.md G28). By day in full iron in his own tunnel, 40 cells, shut with cobblestone where it met a cave; a zombie 3 off behind that wall and a creeper 6 off in a cave above, both only heard.
     * Neither is a fight or a reason to back off, and the shelter his mind calls for is done where he stands: "you're shut in", nothing dug. The wall gone and the zombie on its way in, he meets it.
     */
    private static boolean st2009(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56950, c, h, level, mock), b = o.offset(0, 1, -8); BlockPos[] wall = {b.offset(1, 1, 0), b.offset(0, 1, 1), b.offset(0, 0, 2)};
        if (t[0] == 10) { off.clear(); iron(c); var air = Blocks.AIR.defaultBlockState();
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, 0, -15), o.offset(15, 9, -3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(b.offset(1, 0, -1), b.offset(14, 1, -1))) level.setBlock(q, air, 2); for (BlockPos q : BlockPos.betweenClosed(b.offset(14, 0, -5), b.offset(14, 1, -2))) level.setBlock(q, air, 2);
            for (BlockPos q : new BlockPos[] {b, b.above(), b.south(), b.east()}) level.setBlock(q, air, 2);
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, 0, 3), b.offset(1, 1, 4))) level.setBlock(q, air, 2); for (BlockPos q : BlockPos.betweenClosed(b.offset(2, 4, 2), b.offset(4, 5, 4))) level.setBlock(q, air, 2);
            for (BlockPos q : wall) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            c.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5); Watchdog.teleported(c); }
        if (t[0] == 20) lead(said -> said.contains("get some rest") ? call("a1", "skill", "\"name\":\"shelter\",\"why\":\"stay safe while resting\"") : "");
        if (t[0] == 25) { foe(level, net.minecraft.world.entity.EntityType.ZOMBIE, b.south(3)).setNoAi(true); sureCreeper(level, b.offset(3, 4, 3)); }
        if (t[0] < 26) return true; c.setHealth(20); foes.forEach(m -> { if (m.isAlive()) com.claudemod.entity.life.Perception.noteHeardTest(c, m); });
        if (t[0] == 36) ChatListener.respond(mock[0], "get some rest", false);
        String all = api.all(); var z = foes.get(0);
        if (mark < 0) {
            String moved = c.currentTask instanceof Task.Attack || c.currentTask instanceof Task.Flee ? "on " + c.currentTask : c.urgentAttacker != null ? "a fight armed" : c.distanceToSqr(b.getX() + 0.5, b.getY(), b.getZ() + 0.5) > 1.7 * 1.7 ? "at " + xyz(c.blockPosition()) : java.util.Arrays.stream(wall).anyMatch(q -> !level.getBlockState(q).is(Blocks.COBBLESTONE)) ? "his wall open" : null;
            if (moved != null && off.isEmpty()) off.add("shut in, both of them behind rock, and " + (t[0] - 25) / 20.0 + " s in: " + moved);
            if (t[0] < 36 + 20 * 8 || !all.contains("{a1}") && t[0] < 36 + 20 * 30) return true;
            String end = all.contains("{a1}") ? all.substring(all.lastIndexOf("{a1}")) : "nothing in 30 s"; if (!end.contains("Done: you're shut in") || end.contains("no cover") || end.contains("no hole")) off.add("the shelter he called for, as told to him: " + end.lines().findFirst().orElse(""));
            foes.get(1).discard(); for (BlockPos q : new BlockPos[] {wall[1], wall[2], wall[2].above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 3); c.urgentAttacker = null; z.setNoAi(false); mark = t[0]; return true; }
        z.setTarget(c); boolean met = c.currentTask instanceof Task.Attack a && a.target().equals(z.getUUID()) || !z.isAlive() || z.getHealth() < z.getMaxHealth(); if (!met && t[0] < mark + 20 * 8) return true; if (!met) off.add("the wall gone and the zombie coming in, and in 8 s he wasn't on it");
        rules(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, 0, -15), o.offset(15, 9, -3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), String.join("; ", off));
        done(stage, t, c, level, o, "shut in with a zombie and a creeper behind the rock he stays as he is, his shelter is done where he stands, and once the wall is open he's on the zombie in " + (t[0] - mark) + " ticks"); return true;
    }
    /** Stage 2010 (the same minute: "past the early game (armor 16): no hole tonight" to a shelter his mind called for). At night in the open in full iron, nothing about: it's made, he hears that he could do without it and what it costs, and he stays in. */
    private static boolean st2010(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 57050, c, h, level, mock);
        if (t[0] == 10) { off.clear(); iron(c); level.setDayTime(14000); }
        if (t[0] == 20) lead(said -> said.contains("hide") ? call("a1", "skill", "\"name\":\"shelter\"") : "");
        if (t[0] == 36) ChatListener.respond(mock[0], "hide", false);
        if (t[0] < 41) return true; String all = api.all();
        if (t0 < 0 && all.contains("{a1}")) { t0 = t[0]; String end = all.substring(all.lastIndexOf("{a1}")).lines().findFirst().orElse(""); if (!end.contains("you're shut in, safe")) off.add("the shelter he called for, as told to him: " + end); if (!end.contains("could do without a cover") || !end.contains("first light")) off.add("he doesn't hear what it's worth: " + end); }
        if (t0 < 0 && t[0] < 36 + 20 * 40) return true; if (t0 < 0) off.add("no end to it in 40 s: " + c.currentTask);
        if (off.isEmpty() && t[0] < t0 + 100) { if (!c.holdingCover()) off.add("out of it by itself after " + (t[0] - t0) / 20.0 + " s"); else return true; }
        rules(); level.setDayTime(6000); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), String.join("; ", off));
        done(stage, t, c, level, o, "his own shelter call past the early game is done in " + (t0 - 36) / 20.0 + " s, and he hears what it's worth"); return true;
    }
    /** Stage 2017 (G28's open end). By day in the open with nothing about he calls for shelter: it stands till he says otherwise (it came down after 2 s), he's told so, a quiet minute in there wakes him once, and his word opens it. */
    private static boolean st2017(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 57150, c, h, level, mock);
        if (t[0] == 10) { off.clear(); at2 = -1; for (var i : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.BREAD, 8)}) c.getInventory().add(i); }
        if (t[0] == 20) lead(said -> said.contains("hide") ? call("a1", "skill", "\"name\":\"shelter\"") : said.contains("free for 1m") ? call("b1", "stop", "\"only\":\"cover\"") : "");
        if (t[0] == 36) ChatListener.respond(mock[0], "hide", false);
        if (t[0] < 41) return true; String all = api.all(); boolean in = c.holdingCover();
        if (t0 < 0 && all.contains("{a1}")) { t0 = t[0]; String end = all.substring(all.lastIndexOf("{a1}")).lines().findFirst().orElse(""); if (!end.contains("you're shut in, safe") || !end.contains("till you say otherwise")) off.add("the shelter he called for, as told to him: " + end); }
        if (t0 < 0 && t[0] < 36 + 20 * 40) return true; if (t0 < 0) off.add("no end to it in 40 s: " + c.currentTask);
        if (at2 < 0 && all.contains("free for 1m")) { at2 = t[0]; int s = (at2 - t0) / 20; if (s < 55 || s > 75) off.add("woken " + s + " s in"); }
        if (off.isEmpty() && at2 < 0) { if (!in) off.add("out of it by itself after " + (t[0] - t0) / 20.0 + " s"); else if (t[0] > t0 + 20 * 80) off.add("80 s in there by day with nothing about, and nothing wakes him"); else return true; }
        if (off.isEmpty() && in) { if (t[0] < at2 + 20 * 10) return true; off.add("still shut in 10 s after his word"); }
        int woken = all.split("free for 1m", -1).length - 1; if (off.isEmpty() && woken != 1) off.add("woken " + woken + " times");
        rules(); if (!off.isEmpty()) ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(off.isEmpty(), String.join("; ", off));
        done(stage, t, c, level, o, "his own shelter by day stands for " + (at2 - t0) / 20 + " s, a quiet minute wakes him once, and his word opens it"); return true;
    }
    private static final List<String> off = new ArrayList<>();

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
        if (t[0] < 41) return true; String all = api.all(); if (all.contains("{a1}") && t0 < 0 && c.hasEffect(net.minecraft.world.effect.MobEffects.POISON)) { c.removeAllEffects(); c.setHealth(20); } // (being poisoned is news that wakes him; the second walk is for the open calls)
        if (all.contains("{b1") && all.contains("Job 2") && !all.contains("{b1 running}") && t0 < 0) { t0 = t[0]; ClaudeBodyTest.check(all.split("You're there\\.", -1).length == 3, "two walks, the first with poison in him, and he didn't get there both times: " + all);
            ClaudeBodyTest.check(t0 < 40 + 20 * 14, "14 blocks with poison in him and 28 without took " + (t0 - 40) / 20 + " s"); ClaudeBodyTest.check(!all.contains("No news"), "asked again with nothing new to tell him: " + all); c.removeAllEffects(); c.setHealth(20);
            Item[] good = {Items.IRON_INGOT, Items.DIAMOND, Items.COAL, Items.REDSTONE, Items.OAK_LOG, Items.COBBLED_DEEPSLATE, Items.TORCH, Items.BREAD}; for (int i = 0; i < 36; i++) c.getInventory().items.set(i, new ItemStack(good[i % good.length], 64)); level.setBlock(o.offset(-12, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); }
        if (t0 > 0 && t[0] == t0 + 30) ChatListener.respond(mock[0], "make a chest", false);
        if (all.contains("{c1}") && mark < 0) { mark = t[0]; return true; }
        if (mark > 0 && t[0] == mark + 60) { ClaudeBodyTest.check(api.heard.stream().noneMatch(x -> x.contains("{c2}")), "asked again for nothing but his own \"Said.\": " + all); ChatListener.respond(mock[0], "ah ok", false); }
        if (all.contains("{c2}")) { rules(); int lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(40)).size();
            ClaudeBodyTest.check(lying == 0, lying + " stack(s) of his thrown on the ground for a chest nobody told him to make room for: " + all); ClaudeBodyTest.check(c.inventory.count(s -> s.is(Items.OAK_LOG)) >= 64 * 4, "his logs went: " + c.inventory.count(s -> s.is(Items.OAK_LOG)));
            ClaudeBodyTest.check(all.contains("room in"), "why there's no chest, as told to him: " + all); done(stage, t, c, level, o, "a walk poisoned and one after it, " + (t0 - 40) / 20 + " s for both; a full pack said so, nothing thrown"); return true; }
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

    private static final List<String> thrown = new ArrayList<>(), wide = new ArrayList<>(); private static double least;
    /**
     * Stage 2985 (2977 on 23:19:41 12-21: "Gone from your pack: 2 cobblestone", and three seconds on he had them again): what he hands over lands in their reach and out of his own, whichever
     * way they stand from him, close up or at arm's length. The game gives a thing on the ground to whoever stands by it, two seconds after it's thrown, him too.
     */
    private static boolean st2985(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55150, c, h, level, mock); if (t[0] == 20) { thrown.clear(); wide.clear(); lead(said -> ""); } if (t[0] < 60) return true; // (his mind has nothing to say: his hands are still between two throws, no life of his own runs him about)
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
            if (back > 0) thrown.add(at + "he has it again"); else if (off < 1.45) thrown.add(at + String.format("at the edge of his own reach, %.2f", off)); else if (!reach) wide.add(at + "out of their reach");
        }
        if (n < 16) return true;
        ClaudeBodyTest.check(thrown.isEmpty(), thrown.size() + " of 16 throws: " + String.join("; ", thrown));
        ClaudeBodyTest.check(wide.size() < 3, wide.size() + " of 16 throws: " + String.join("; ", wide)); // (the game scatters every throw: across a corner from close up, 4 in 100 land a step past them)
        done(stage, t, c, level, o, "sixteen throws, none back with him and " + (16 - wide.size()) + " in their reach; the nearest " + String.format("%.2f", least) + " from him on its longer axis (his reach: 1.43)"); return true;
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

    private static final String MADE_UP = "[world] somebody broke grass_block at 1 2 3";
    /**
     * Stage 2987: what reaches him, and what doesn't. rr-audit 12-21: the game had told him where the guild is, "nothing told me, i swear". The game's line is in his conversation word for word and is
     * no reason to ask him; the same bar with other numbers is one line; his own line isn't told back to him. A player's line says what they look at. A line of the game's that he made up
     * himself (13 of Opus's 179 answers) is out of the conversation, and he is asked again. Being put in the world is no reason to speak.
     */
    private static boolean st2987(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55350, c, h, level, mock), rock = o.offset(4, 1, 5); String guild = "The Guild lies at X: 1216, Z: -1152, 1830 blocks from you. Seek it out!";
        if (t[0] == 10) level.setBlock(rock, Blocks.ANDESITE.defaultBlockState(), 2);
        if (t[0] == 20) lead(said -> said.contains("some of that") ? "{\"type\":\"text\",\"text\":\"" + (api.heard.size() == 1 ? MADE_UP : "that andesite") + "\"}" + (api.heard.size() == 1 ? "" : "," + call("a1", "say", "\"text\":\"on it\"")) : said.contains("still there") ? call("b1", "say", "\"text\":\"yep\"") : "");
        if (t[0] >= 20 && t[0] < 40) c.displayClientMessage(net.minecraft.network.chat.Component.literal("Mana " + t[0] + "/100"), true);
        if (t[0] == 30) { c.sendSystemMessage(net.minecraft.network.chat.Component.literal(guild)); c.sendSystemMessage(net.minecraft.network.chat.Component.literal(guild)); }
        if (t[0] == 60) { ClaudeBodyTest.check(api.heard.isEmpty(), "asked with nobody saying anything: " + api.all()); mock[0].lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, net.minecraft.world.phys.Vec3.atCenterOf(rock)); ChatListener.respond(mock[0], "grab me some of that", false); }
        if (t[0] == 160) { mock[0].lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, c.getEyePosition()); ChatListener.respond(mock[0], "you still there", false); }
        if (t[0] < 260) return true; String all = api.all(), who = mock[0].getGameProfile().getName(); rules();
        ClaudeBodyTest.check(all.split("The Guild lies at", -1).length == 3 && all.contains("[game] \"" + guild + "\""), "the game's line, once, in its own words (it is in the request asked twice): " + all);
        ClaudeBodyTest.check(all.split("Mana ", -1).length == 3, "one line of the bar: " + all);
        ClaudeBodyTest.check(all.contains(who + ", who you're with, looking at the andesite at " + xyz(rock) + ", says: \"grab me some of that\""), "what they look at: " + all);
        ClaudeBodyTest.check(all.contains(who + ", who you're with, looking at you, says: \"you still there\""), "looking at him: " + all);
        ClaudeBodyTest.check(!all.contains("on it"), "his own words told back to him: " + all);
        ClaudeBodyTest.check(api.heard.size() == 3 && said("yep"), "3 requests wanted (their line, again after a line he made up, their second line), " + api.heard.size() + "; last said " + com.claudemod.director.ClaudeChat.lastSaid + ": " + all);
        done(stage, t, c, level, o, "the game's line once and word for word, what they look at, and no line of his own making kept"); return true;
    }

    /** Stage 2971: a window is worked whole by his own calls: it opens and says what it takes, a sword goes in, is given a name and comes out, and it's closed. A crouched click puts a block onto the anvil's side instead of opening it. Each call says why. */
    private static boolean st2971(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55450, c, h, level, mock), anvil = o.offset(4, 0, 0); String at = "\"on\":\"" + xyz(anvil) + "\"";
        if (t[0] == 10) { level.setBlock(anvil, Blocks.ANVIL.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4)); c.giveExperienceLevels(5); }
        if (t[0] == 20) lead(said -> said.contains("name a sword") ? call("a1", "use", at + ",\"why\":\"to name it\"") : said.contains("{a1}") ? call("a2", "put", "\"what\":\"iron_sword\",\"to\":\"slot 0\"") + "," + call("a3", "use", "\"on\":\"name Old Reliable\"") + "," + call("a4", "take", "\"what\":\"slot 2\",\"from\":\"window\"") + "," + call("a5", "use", "\"on\":\"close\"")
                : said.contains("{a5}") ? call("b1", "use", at + ",\"with\":\"cobblestone\",\"crouch\":true") : said.contains("{b1}") ? call("c1", "say", "\"text\":\"there\"") : "");
        if (t[0] == 40) { mark = c.experienceLevel; ChatListener.respond(mock[0], "name a sword for me", false); }
        if (t[0] < 41) return true; String all = api.all();
        if (said("there")) {
            rules(); String first = api.heard.stream().filter(x -> x.contains("{a1}")).findFirst().orElse("");
            ClaudeBodyTest.check(first.contains("WINDOW OPEN") && first.contains("\"name TEXT\"") && !first.contains("gui"), "what the window told him: " + first);
            ClaudeBodyTest.check(c.getInventory().items.stream().anyMatch(s -> s.is(Items.IRON_SWORD) && s.getHoverName().getString().equals("Old Reliable")), "no sword of that name on him: " + all);
            ClaudeBodyTest.check(c.containerMenu == c.inventoryMenu && all.contains("closed the window"), "the window is still open: " + all);
            int put = 0; for (BlockPos q : BlockPos.betweenClosed(anvil.offset(-1, -1, -1), anvil.offset(1, 1, 1))) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) put++;
            ClaudeBodyTest.check(put == 1, "a crouched click with cobblestone put " + put + " of it by the anvil: " + all);
            for (var e : com.claudemod.mind.Mind.of(c).toolList()) { var x = e.getAsJsonObject(); boolean hands = x.has("input_schema") && !java.util.List.of("look", "know", "note", "report", "say", "stop").contains(x.get("name").getAsString()); ClaudeBodyTest.check(hands == (x.has("input_schema") && x.getAsJsonObject("input_schema").getAsJsonObject("properties").has("why")), "why, on " + x.get("name")); }
            done(stage, t, c, level, o, "a sword named in the anvil's window by his own calls, and a crouched click"); return true;
        }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 40, "not through in 40 s; " + c.currentTask + "; told: " + all);
        return true;
    }

    /**
     * Stage 2973 (smart test 2 on Sonnet, 00:50:29-00:51:17 12-22: at 16 health, already out of the two skeletons' sight, his body put 7 of his 8 blocks round him and dug them out
     * again by hand for 45 s; all he was told was "the dig at 56005 161 61599"). Two skeletons between him and where he's sent, a worn wooden sword, 8 blocks: none of them goes round
     * him while he has more than 8 health, and he hears that a reflex has him, and from what.
     */
    private static boolean st2973(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55750, c, h, level, mock);
        if (t[0] == 10) { c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 8)); }
        if (t[0] == 20) lead(said -> "");
        if (t[0] == 25) for (int k : new int[] {-2, 2}) { var s = net.minecraft.world.entity.EntityType.SKELETON.create(level); s.moveTo(o.getX() + 8.5, o.getY(), o.getZ() + 0.5 + k, 90, 0); s.setNoAi(true); s.setPersistenceRequired(); level.addFreshEntity(s); c.getLookControl().setLookAt(s); foes.add(s); }
        if (t[0] > 25 && t[0] < 60) { foes.forEach(s -> { if (s.isRemoved()) return; s.setRemainingFireTicks(0); s.setHealth(s.getMaxHealth()); }); com.claudemod.entity.life.Perception.glance(c); }
        if (t[0] == 35) { c.setHealth(16); String why = c.work.digInForTest(); ClaudeBodyTest.check(why.contains("his mind's to call") && !c.buildingCover(), "at 16 health, two shooters in sight: " + why); }
        if (t[0] == 40) { c.setHealth(8); String why = c.work.digInForTest(); ClaudeBodyTest.check(why.startsWith("cover queued"), "at 8 health his body looks after itself: " + why); }
        if (t[0] < 60) return true;
        ClaudeBodyTest.check(api.all().contains("[body] A reflex has your body: it's walling you in from a skeleton 8 off") || t[0] < 200, "a reflex he never heard of: " + api.all());
        if (!api.all().contains("A reflex has")) return true;
        foes.forEach(net.minecraft.world.entity.Entity::discard); foes.clear();
        done(stage, t, c, level, o, "no cover by itself at 16 health, cover at 8, and he hears whose doing it is"); return true;
    }
    /**
     * Stage 2952 (body audit row 5: 47 times in one evening his body priced hold, tunnel, run and fight by itself, 44% of his working time in a hole, none of it seen by his mind).
     * At 8 health with a zombie in sight his body walls him in: a reflex. Over 8 with it still 9 off he hears at once where he is, what's there and that coming out is his call, and he
     * stays in till he says so (his body went out by itself, "their order waiting", 7 to 12 blocks from it). His word takes him out and his job goes on. At 8 again his word isn't enough, and he hears why.
     */
    private static boolean st2952(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56250, c, h, level, mock), far = o.offset(-13, 0, 0);
        if (t[0] == 10) { bad.clear(); at2 = at3 = -1; c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.BREAD, 8)); }
        if (t[0] == 20) lead(said -> said.contains("over there") ? call("a1", "go", "\"to\":\"" + xyz(far) + "\"") : said.contains("you coming") ? call("s1", "stop", "\"only\":\"cover\"") : said.contains("out of there") ? call("s2", "stop", "\"only\":\"cover\"") : "");
        if (t[0] == 25) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 0.5, o.getY(), o.getZ() - 8.5, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); foes.add(z); }
        if (t[0] > 25) { foes.forEach(z -> { z.setRemainingFireTicks(0); z.setHealth(z.getMaxHealth()); z.setTarget(c); }); com.claudemod.entity.life.Perception.glance(c); }
        if (t[0] >= 35 && t0 < 0 || at2 > 0 && t[0] >= at2 + 40 && at3 < 0) c.setHealth(8); // (held there till the walls are up: he heals past it in a second)
        if (t[0] == 36) ChatListener.respond(mock[0], "meet me over there", false);
        if (t[0] < 41) return true; String all = api.all();
        if (t0 < 0 && c.holdingCover()) { t0 = t[0]; c.setHealth(16); }
        if (t0 > 0 && t[0] == t0 + 30 && all.lines().noneMatch(x -> x.contains("You're shut in") && x.contains("zombie") && x.contains("health 1") && x.contains("your call"))) bad.add("1.5 s after his walls are up and he's at 16 health he hasn't heard it: " + all);
        if (t0 > 0 && t[0] > t0 && t[0] < t0 + 120 && !c.isUsingItem() && !c.holdingCover()) { bad.add("his body took him out by itself after " + (t[0] - t0) / 20.0 + " s, the zombie " + (int) c.distanceTo(foes.get(0)) + " off"); throw new AssertionError(String.join(" | ", bad)); }
        if (t0 > 0 && t[0] == t0 + 120) ChatListener.respond(mock[0], "you coming", false);
        if (t0 > 0 && at2 < 0 && c.jobs.stream().anyMatch(j -> j.ended >= 0 && j.what.startsWith("go "))) { at2 = t[0]; ClaudeBodyTest.check(c.jobs.stream().anyMatch(j -> j.result.contains("You're there.")), "his walk, once he said to come out: " + all); ClaudeBodyTest.check(at2 < t0 + 120 + 20 * 15, "out and there took " + (at2 - t0 - 120) / 20 + " s"); }
        if (at2 > 0 && t[0] == at2 + 40) { foes.get(0).moveTo(c.getX() + 7, o.getY(), c.getZ(), 90, 0); }
        if (at2 > 0 && t[0] > at2 + 40 && at3 < 0 && c.holdingCover()) { at3 = t[0]; ChatListener.respond(mock[0], "get out of there", false); }
        if (at3 > 0) c.setHealth(8);
        if (at3 > 0 && t[0] == at3 + 80) { rules(); if (!c.holdingCover()) bad.add("at " + (int) c.getHealth() + " health his word opened it"); if (!all.contains("{s2 failed}") || !all.substring(all.lastIndexOf("{s2 failed}")).contains("at 8 health or less")) bad.add("why it stays shut, as told to him: " + all);
            ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); done(stage, t, c, level, o, "shut in by his body, told at once, out on his word in " + (at2 - t0 - 120) / 20.0 + " s and on with his walk; at 8 health it stays shut"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "not through in a minute; " + c.currentTask + ", holding " + c.holdingCover() + "; " + String.join(" | ", bad) + "; told: " + all);
        return true;
    }
    /**
     * Stage 3030 (G40, death 2 of the dragon run, 12-22 06:21:25 to 06:23:44): shut in at 5 health with 17 food and nothing to eat, his job waiting. His body knew "hold: heals nothing"; he heard
     * "your job waits for it" and then nothing for 139 s, waiting to heal. He hears that he doesn't heal in there and why, that his job stands still, and his word opens it: 8 health never comes.
     */
    private static boolean st3030(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56950, c, h, level, mock), far = o.offset(-13, 0, 0);
        if (t[0] == 10) { com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|bare", 0, 0); com.claudemod.entity.life.CombatLog.paceForTest(c, Double.NaN); /* (no fights on record: by the one its folder has saved he fought or hid, 12-23) */ bad.clear(); at2 = -1; c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); }
        if (t[0] == 20) lead(said -> said.contains("over there") ? call("a1", "go", "\"to\":\"" + xyz(far) + "\"") : said.contains("get out of there") ? call("s1", "stop", "\"only\":\"cover\"") : "");
        if (t[0] == 25) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 0.5, o.getY(), o.getZ() - 8.5, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); foes.add(z); }
        if (t[0] > 25) { foes.forEach(z -> { z.setRemainingFireTicks(0); z.setHealth(z.getMaxHealth()); z.setTarget(c); }); com.claudemod.entity.life.Perception.glance(c); }
        if (t[0] >= 35) { c.setHealth(5); c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); }
        if (t[0] == 36) ChatListener.respond(mock[0], "meet me over there", false);
        if (t[0] < 41) return true; String all = api.all();
        if (t0 < 0 && c.holdingCover()) t0 = t[0];
        if (t0 > 0 && t[0] == t0 + 40 && all.lines().noneMatch(x -> x.contains("You're shut in") && x.contains("zombie") && x.contains("don't heal in there") && x.contains("17"))) bad.add("2 s in his cover at 5 health, 17 food and nothing to eat, he hasn't heard that he doesn't heal in there: " + all);
        if (t0 > 0 && t[0] == t0 + 20 * 40) { if (!all.contains("isn't getting on: no new ground")) bad.add("40 s in there, and nobody told him his job stands still: " + all); ChatListener.respond(mock[0], "get out of there", false); }
        if (t0 > 0 && t[0] == t0 + 20 * 40 + 40) { rules(); if (all.contains("{s1 failed}") || !all.contains("{s1}")) bad.add("waiting for more than 8 health that never comes, his word doesn't open it: " + all.substring(Math.max(0, all.length() - 900)));
            ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); }
        if (t0 > 0 && t[0] > t0 + 20 * 40 + 40 && c.blockPosition().distSqr(far) <= 4) { done(stage, t, c, level, o, "shut in where he doesn't heal: told at once and why, told his job stands still, out on his word and there " + (t[0] - t0 - 800) / 20 + " s after it"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 75, "not through in 75 s; " + c.currentTask + ", holding " + c.holdingCover() + "; told: " + all);
        return true;
    }
    /**
     * Stage 2963 (rr-audit 02:17:00 and 02:19:47-02:20:10 12-22). Someone behind a wall: he reads their name tag through it, as any player does, and that's what he's told ("you last saw them ... 0 s ago; you
     * can't see them now", and in the same look the same person again, 9 s old, elsewhere). Going along with someone he can't get to (N37): 23 s on one spot and nobody told him; "Your hands were free already" to his `stop`.
     */
    private static boolean st2963(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56450, c, h, level, mock), over = o.offset(-5, 18, 0); String who = mock[0].getGameProfile().getName();
        if (t[0] == 10) { bad.clear(); at2 = -1; com.claudemod.body.Body.test = true; }
        if (t[0] == 14) mock[0].teleportTo(level, o.getX() + 14.5, o.getY(), o.getZ() + 0.5, 90f, 0f);
        if (t[0] > 14 && t[0] < 50) c.getLookControl().setLookAt(mock[0]);
        if (t[0] == 20) lead(said -> said.contains("where am i") ? call("a1", "look", "") : said.contains("follow me") ? call("b1", "go", "\"to\":\"" + who + "\",\"follow\":true") : said.contains("are you broken") ? call("r1", "look", "\"at\":\"record\"") : said.contains("wait there") ? call("c1", "stop", "") : "");
        if (t[0] == 48) { com.claudemod.entity.life.Perception.glance(c); ClaudeBodyTest.check(com.claudemod.entity.life.Whereabouts.seesNow(c, mock[0]), "scene: he never saw them"); }
        if (t[0] == 50) { for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -8), o.offset(8, 5, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); mock[0].teleportTo(level, o.getX() + 18.5, o.getY(), o.getZ() + 0.5, 90f, 0f); } // (seen at 14, then on behind the wall to 18)
        if (t[0] == 90) ChatListener.respond(mock[0], "where am i", false);
        if (t[0] < 91) return true; String all = api.all();
        if (t0 < 0 && all.contains("{a1}")) { t0 = t[0]; String look = all.substring(all.indexOf("{a1}"));
            if (!look.contains("name tag") || look.contains("0 s ago") || !look.contains(xyz(o.offset(18, 0, 0)).replace(" ", ", "))) bad.add("them behind a wall, as told to him: " + look); if (look.contains("player 1")) bad.add("the same person a second time: " + look);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -8), o.offset(8, 5, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(over.offset(-1, -1, -1), over.offset(11, -1, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(3, 3, 3))) if (Math.abs(q.getX() - o.getX()) == 3 || Math.abs(q.getZ() - o.getZ()) == 3 || q.getY() == o.getY() + 3) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); // (a room without a door, and they're up over it)
            mock[0].teleportTo(level, over.getX() + 0.5, over.getY(), over.getZ() + 0.5, 90f, 0f); c.getInventory().clearContent(); }
        if (t0 > 0 && t[0] == t0 + 20) ChatListener.respond(mock[0], "follow me", false);
        if (t0 > 0 && at2 < 0) c.getLookControl().setLookAt(mock[0]); // (up at their name tag, through the roof)
        if (t0 > 0 && at2 < 0 && t[0] % 60 == 0) mock[0].teleportTo(level, over.getX() + (t[0] / 60 % 2) * 10 + 0.5, over.getY(), over.getZ() + 0.5, 90f, 0f); // (they walk about up there: with each eight blocks of theirs his count began anew, and he stood 48 s without a word of it; main, 12-29 22:49)
        if (t0 > 0 && t[0] == t0 + 20 + 20 * 8 && !all.contains("a `go` to them without `follow` digs and builds")) bad.add("8 s in a room with no door, along with someone who walks about over it, and he isn't told what gets him there");
        if (t0 > 0 && t[0] == t0 + 20 + 20 * 25) { if (!all.contains("aren't getting any closer to " + who)) bad.add("25 s along with someone he can't get to, and not a word of it; he's at " + xyz(c.blockPosition())); long n = api.heard.stream().mapToInt(s -> s.split("\\[body\\] You aren't getting any closer", -1).length - 1).max().orElse(0); if (n > 3) bad.add("told " + n + " times"); at2 = t[0]; ChatListener.respond(mock[0], "wait there", false); }
        if (t0 > 0 && t[0] == t0 + 20 + 20 * 22) for (int i = 1; i <= 5; i++) com.claudemod.body.Trace.add(c, "line " + i + " of five");
        if (t0 > 0 && t[0] == t0 + 20 + 20 * 22) ChatListener.respond(mock[0], "are you broken?", false); // (he looks it up, and it says what he did, that he stood there and why)
        if (at2 > 0 && all.contains("{c1}")) { String r = all.contains("{r1}") ? all.substring(all.indexOf("{r1}")) : "nothing"; for (String s : new String[] {"Your record, ", "you called go {", "odd: stood still for 10 s at " + xyz(c.blockPosition()), "along with somebody, no way there on foot", "line 1 of five | ", "line 5 of five (5 times in a row)"}) if (!r.contains(s)) bad.add("his record has no \"" + s + "\": " + r);
            com.claudemod.body.Body.test = false; rules(); String end = all.substring(all.lastIndexOf("{c1}")); if (!end.contains("going along with " + who)) bad.add("what his stop ended, as told to him: " + end); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad));
            done(stage, t, c, level, o, "a name tag through a wall is told as that, one place for one person; told he isn't getting any closer, and what his stop ended"); return true; }
        ClaudeBodyTest.check(t[0] < 90 + 20 * 60, "not through in a minute; " + c.currentTask + "; " + String.join(" | ", bad) + "; told: " + all);
        return true;
    }
    private static int at2, at3;
    /** Stage 2953: a shelter he asked for himself, at night with a zombie about. It ends as his job, "you're shut in", and nobody tells him a reflex did it; he stays in; his next walk takes him out. */
    private static boolean st2953(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 56350, c, h, level, mock), far = o.offset(-13, 0, 0);
        if (t[0] == 10) { bad.clear(); at2 = -1; level.setDayTime(14000); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); }
        if (t[0] == 20) lead(said -> said.contains("hide") ? call("a1", "skill", "\"name\":\"shelter\"") : said.contains("come out") ? call("b1", "go", "\"to\":\"" + xyz(far) + "\"") : "");
        if (t[0] == 25) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 0.5, o.getY(), o.getZ() - 8.5, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); foes.add(z); }
        if (t[0] > 25) { foes.forEach(z -> { z.setRemainingFireTicks(0); z.setHealth(z.getMaxHealth()); }); com.claudemod.entity.life.Perception.glance(c); }
        if (t[0] == 36) ChatListener.respond(mock[0], "hide", false);
        if (t[0] < 41) return true; String all = api.all();
        if (t0 < 0 && all.contains("you're shut in, safe")) t0 = t[0];
        if (t0 > 0 && t[0] > t0 && t[0] < t0 + 120 && !c.holdingCover()) throw new AssertionError("out of the shelter he asked for by itself after " + (t[0] - t0) / 20.0 + " s: " + all);
        if (t0 > 0 && t[0] == t0 + 60) { // ("shut in, safe" is said of four closed sides: death 2 of the dragon run, 12-22 06:20:59, hit through an open one)
            BlockPos w = c.blockPosition().above().west(), f = w.below(); var was = level.getBlockState(w); var under = level.getBlockState(f); String shut = com.claudemod.mind.Mind.gap(c);
            level.setBlock(f, Blocks.STONE.defaultBlockState(), 2); level.setBlock(w, Blocks.AIR.defaultBlockState(), 2); String open = com.claudemod.mind.Mind.gap(c); level.setBlock(w, was, 2); level.setBlock(f, under, 2);
            if (!shut.isEmpty() || !open.equals(" open at " + xyz(w))) bad.add("closed all round he reads \"" + shut + "\", with a side out \"" + open + "\""); }
        if (t0 > 0 && t[0] == t0 + 120) { if (all.contains("A reflex has")) bad.add("told a reflex did what he asked for: " + all); ChatListener.respond(mock[0], "come out", false); }
        if (all.contains("{b1}")) { rules(); if (!all.contains("You're there.")) bad.add("his walk out of it: " + all.substring(all.lastIndexOf("{b1}"))); level.setDayTime(1000); ClaudeBodyTest.check(bad.isEmpty(), String.join(" | ", bad)); done(stage, t, c, level, o, "a shelter he asked for is his own doing, and his next walk takes him out of it in " + (t[0] - t0 - 120) / 20.0 + " s"); return true; }
        ClaudeBodyTest.check(t[0] < 40 + 20 * 60, "not through in a minute; " + c.currentTask + ", holding " + c.holdingCover() + "; told: " + all);
        return true;
    }
    static final List<net.minecraft.world.entity.Mob> foes = new ArrayList<>(); private static final List<String> bad = new ArrayList<>();
    private static void want(boolean ok, String else_) { if (!ok) bad.add(else_); }

    /**
     * Stage 2959 (the audit of 12-22: "hurt by a spider: 17 -> 5" was a zombie's four hits and one of the spider's, and he heard it three seconds after the last): what his body tells him.
     * A pack that fills, frees a slot and fills again on one job is told once. Hits are told while they still come, with who did how much. The one he goes along with
     * is lost, then gone from the game: he hears both.
     */
    private static boolean st2959(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55850, c, h, level, mock); String who = mock[0] == null ? "" : mock[0].getGameProfile().getName();
        if (t[0] == 10) { com.claudemod.body.Body.test = true; bad.clear(); for (var type : List.of(net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.SPIDER)) { var m = type.create(level); m.moveTo(o.getX() + 0.5 + foes.size() * 3, o.getY(), o.getZ() - 9.5, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); foes.add(m); } }
        if (t[0] == 20) lead(said -> said.contains("walk over") ? call("a1", "go", "\"to\":\"" + xyz(o.offset(14, 0, 0)) + "\"") : said.contains("come with me") ? call("b1", "go", "\"to\":\"" + who + "\",\"follow\":true") : "{\"type\":\"text\",\"text\":\"Well.\"}");
        foes.forEach(m -> { m.setRemainingFireTicks(0); m.setHealth(m.getMaxHealth()); });
        if (t[0] == 30) { c.teleportTo(level, o.getX() - 13.5, o.getY(), o.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c); }
        if (t[0] == 40) ChatListener.respond(mock[0], "walk over there", false);
        if (t[0] >= 50 && t[0] <= 130 && (t[0] - 50) % 20 == 0) { boolean fill = (t[0] - 50) % 40 == 0; for (int i = 0; i < 36; i++) c.getInventory().items.set(i, !fill && i == 20 ? ItemStack.EMPTY : new ItemStack(Items.DIRT, 64)); }
        if (t[0] == 152) { int n = api.all().split("Your pack is full", -1).length - 1; want(n == 1, "a pack full three times on one job was told " + n + " times"); c.getInventory().clearContent(); }
        if (t[0] == 200) { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(10); c.getFoodData().setSaturation(0); mark = api.heard.size(); }
        if (t[0] == 210 || t[0] == 225 || t[0] == 255) c.hurt(level.damageSources().mobAttack(foes.get(0)), 3); if (t[0] == 240) c.hurt(level.damageSources().mobAttack(foes.get(1)), 2);
        if (t[0] == 270) { String now = String.join("\n", api.heard.subList(mark, api.heard.size())); want(now.contains("hurt by a zombie"), "a second after the last of four hits he has heard: " + now); }
        if (t[0] == 340) { ChatListener.respond(mock[0], "come with me", false); }
        if (t[0] == 370) { mock[0].teleportTo(level, o.getX() + 0.5, o.getY() - 100, o.getZ() + 5.5, 0f, 0f); } // (further than the name over their head is seen: 64)
        if (t[0] < 371) return true;
        if (t0 < 0) { if (!api.all().contains("lost sight of " + who) && t[0] < 370 + 20 * 30) return true; want(api.all().contains("lost sight of " + who), "the one he goes along with is out of sight for 30 s, and he heard no word of it"); t0 = t[0]; AloneStages.listed(level, mock[0], false); return true; }
        if (t[0] < t0 + 50) return true; if (t[0] == t0 + 50) { want(api.all().contains(who + " has left the game, and you were going along"), "the one he goes along with left the game, and he heard: " + api.heard.get(api.heard.size() - 1)); AloneStages.listed(level, mock[0], true); }
        want(api.all().contains("a zombie (9)") && api.all().contains("a spider (2)"), "who did how much, as told: " + api.all()); /* (the sum rides along with whatever he hears next) */
        com.claudemod.body.Body.test = false; rules(); foes.forEach(net.minecraft.world.entity.Entity::discard); foes.clear(); ClaudeBodyTest.check(bad.isEmpty(), bad.size() + " of 5: " + String.join(" | ", bad));
        done(stage, t, c, level, o, "a full pack told once a job; hits told as they come, a zombie's and a spider's apart; the one he went along with lost and gone, and he heard"); return true;
    }

    private static int refuse, longest;
    /**
     * Stage 2951 (the audit of 12-22): the API turns him away. Not for the conversation's sake (a spend limit reached is a 400 too): it's kept, his hands go on, whoever speaks is told.
     * For the conversation's sake: a new one, his hands still go on and he hears how the job ended. And two letters they once wrote are no leave to break what's theirs: only a whole line of theirs, and a recent one.
     */
    private static boolean st2951(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55950, c, h, level, mock), theirs = o.offset(0, 0, -5), far = o.offset(14, 0, 0), back = o.offset(-14, 0, 0);
        if (t[0] == 10) { bad.clear(); refuse = 0; level.setBlock(theirs, Blocks.STONE.defaultBlockState(), 2); com.claudemod.entity.life.Owners.put(mock[0], level, theirs); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); }
        if (t[0] == 20) { lead(said -> said.contains("dont break") ? call("p1", "dig", "\"at\":[\"" + xyz(theirs) + "\"],\"permission\":\"ok\"") : said.contains("walk over") ? call("a1", "go", "\"to\":\"" + xyz(far) + "\"") : said.contains("and back") ? call("b1", "go", "\"to\":\"" + xyz(back) + "\"") : "");
            Mind.testHead = rq -> { JsonArray m = rq.getAsJsonArray("messages"); if (refuse == 1 || refuse == 2 && m.size() > 1) return JsonParser.parseString("{\"refused\":400}").getAsJsonObject();
                if (rq.get("max_tokens").getAsInt() < 100) return JsonParser.parseString("{\"stop_reason\":\"max_tokens\",\"content\":[]}").getAsJsonObject(); longest = m.size(); if (m.size() == 1) api.prev = null; return api.apply(rq); }; } // (the short one: is it the conversation, or everything?)
        if (t[0] == 30) ChatListener.respond(mock[0], "ok lets go, dont break anything", false);
        if (t[0] == 90) { want(level.getBlockState(theirs).is(Blocks.STONE), "\"ok\" out of \"ok lets go, dont break anything\" was leave to break their block"); ChatListener.respond(mock[0], "walk over there", false); }
        if (t[0] == 100) { want(Job.on(c) != null, "he never set off"); refuse = 1; ChatListener.respond(mock[0], "nice weather", false); }
        if (t[0] == 115) { want(Job.on(c) != null && Job.on(c).what.startsWith("go "), "the API turned everything away and his walk ended with it"); want(c.mind.gone() != null && c.mind.gone().contains("turned him away"), "whoever speaks is told: " + c.mind.gone()); refuse = 0; }
        if (t[0] < 116) return true;
        if (t0 < 0) { if ((!api.all().contains("nice weather") || !api.all().contains("{a1}")) && t[0] < 115 + 20 * 25) return true; want(api.all().contains("{a1}") && longest > 2, "the API is back, and the conversation holds " + longest + " message(s): " + api.all()); t0 = t[0]; ChatListener.respond(mock[0], "and back again", false); return true; }
        if (t[0] == t0 + 15) { want(Job.on(c) != null, "he never set off back"); refuse = 2; ChatListener.respond(mock[0], "good boy", false); }
        if (t[0] == t0 + 40) want(Job.on(c) != null && Job.on(c).what.startsWith("go "), "his conversation was turned away and his walk ended with it");
        if (t[0] < t0 + 41 || !api.all().contains("blocks off. It is over after") && t[0] < t0 + 20 * 20 || t[0] < t0 + 20 * 8) return true;
        String last = String.join("\n", api.heard.subList(Math.max(0, api.heard.size() - 3), api.heard.size())); want(last.contains("Your conversation up to here was lost") && last.contains("good boy") && last.contains("[body] Job"), "in the new conversation he heard: " + last);
        refuse = 0; ClaudeBodyTest.check(bad.isEmpty(), bad.size() + " of 7: " + String.join(" | ", bad)); done(stage, t, c, level, o, "turned away by the API his hands went on both times: the conversation kept while everything was refused, a new one when only it was; and \"ok\" is no leave"); return true;
    }

    /**
     * Stage 2972 (smart test 2 on Sonnet, 00:28:52-00:31:17 12-22: "can you get my stuff", past a gap in a cave). look said nothing of the gap;
     * to get his own block out with no pickaxe his body went 60 blocks off for trees. And 00:31:50: "obtain diorite" with diorite in view: "quartz
     * comes from the nether". Here: east of him 5 open, a gap 3 across, then a wall; a block of his own to be dug with no pickaxe on him.
     */
    private static boolean st2972(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55650, c, h, level, mock), own = o.offset(0, 0, -3); 
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(6, -8, -2), o.offset(8, -1, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(13, 0, -2), o.offset(13, 3, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(own, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.bookForTest(c, own, "cobblestone", "cover"); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 8));
        }
        if (t[0] == 20) lead(said -> said.contains("dig that out") ? call("a1", "look", "\"at\":\"east\"") + "," + call("a2", "dig", "\"at\":[\"" + xyz(own) + "\"],\"why\":\"my own\"") : "");
        if (t[0] == 30) {
            var plan = com.claudemod.director.Procure.plan(c, level, Items.DIORITE, 4); ClaudeBodyTest.check(plan.steps().stream().anyMatch(x -> x.skill().equals("collect") && x.target().equals("diorite")), "diorite by: " + plan);
        }
        if (t[0] == 40) ChatListener.respond(mock[0], "dig that out", false);
        if (t[0] < 60) return true;

        ClaudeBodyTest.check(c.skillQueue.stream().noneMatch(x -> x.skill().equals("obtain")), "off for a tool: " + c.skillQueue);
        if (!level.getBlockState(own).isAir() || !com.claudemod.director.ClaudeLife.handsFree(c)) { ClaudeBodyTest.check(t[0] < 520, "his own cobblestone still up after 24 s: " + c.jobs.peekLast().result); return true; }
        ClaudeBodyTest.check(c.jobs.peekLast().ended >= 0 || t[0] < 540, "the job never ended"); if (c.jobs.peekLast().ended < 0) return true;
        String east = api.all(); if (!east.contains("The ground east") && t[0] < 600) return true; // (told with the next request)
        ClaudeBodyTest.check(east.contains("The ground east of you: open 5, a gap 3 across") && east.contains("open 4, stone in the way"), "the lay to the east: " + east);
        ClaudeBodyTest.check(c.position().distanceTo(o.getCenter()) < 8, "he's gone off to " + c.blockPosition().toShortString());
        done(stage, t, c, level, o, "the gap in his look, his own block out by hand, diorite is dug: " + c.jobs.peekLast().result); return true;
    }

    /**
     * Stage 2970: what must hold before he plays with the user. The old head gets him back in the middle of a walk, and the new one again after it. With the hour's money gone he isn't asked, and hears it all when
     * there is some again. With nobody on he is told once, isn't asked any more five minutes on, and is asked again when something hurts him and when someone is back.
     */
    private static boolean st2970(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55550, c, h, level, mock);
        if (t[0] == 20) lead(said -> said.contains("over there") ? call("a1", "go", "\"to\":\"" + xyz(o.offset(-15, 0, -15)) + "\"") : said.contains("hello") ? call("b1", "say", "\"text\":\"hi\"") : "");
        if (t[0] == 40) ChatListener.respond(mock[0], "go over there", false);
        if (t[0] == 60) { ClaudeBodyTest.check(Job.on(c) != null && !com.claudemod.director.ClaudeLife.handsFree(c), "no walk to break into: " + api.all()); Mind.testHead = null; }
        if (t[0] == 62) { ClaudeBodyTest.check(c.mind == null && (Job.on(c) == null || !Job.on(c).what.startsWith("go ")) && !c.commandActive && !(c.currentTask instanceof Task.GoTo g && g.pos().distSqr(o.offset(-15, 0, -15)) < 9), "the old head has him, and still: mind " + c.mind + ", job " + (Job.on(c) == null ? "none" : Job.on(c).what) + ", " + c.currentTask); Mind.testHead = api; api.heard.clear(); api.prev = null; }
        if (t[0] == 64) for (String w : new String[] {"mind", "legacy"}) { level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "claude head " + w); ClaudeBodyTest.check(com.claudemod.Config.HEAD.get().equals(w), "/claude head " + w + " left it on " + com.claudemod.Config.HEAD.get()); }
        if (t[0] == 70) { Mind.Spend.testOver = true; ChatListener.respond(mock[0], "hello", false); }
        if (t[0] == 110) { ClaudeBodyTest.check(api.heard.isEmpty(), "asked with the hour's money gone: " + api.all()); Mind.Spend.testOver = false; }
        if (t[0] == 130) { ClaudeBodyTest.check(api.all().contains("hello") && api.all().contains("[session]") && said("hi"), "what he heard with money again: " + api.all());
            String f = "2.500000 0.900000 1000"; ClaudeBodyTest.check(Mind.Spend.more(f, 0.2, 1000 + 600_000).equals("2.700000 1.100000 1000") && Mind.Spend.more(f, 0.2, 1000 + 3_600_000).equals("2.700000 0.200000 3601000") && Mind.Spend.more("2.216172", 0.1, 5000).equals("2.316172 0.100000 5000"), "the count of an hour: " + Mind.Spend.more(f, 0.2, 601_000) + " | " + Mind.Spend.more(f, 0.2, 3_601_000) + " | " + Mind.Spend.more("2.216172", 0.1, 5000));
            System.setProperty("claude.playAlone", "true"); AloneStages.listed(level, mock[0], false); mark = api.heard.size(); }
        if (t[0] == 150) c.tickCount += 20 * 62; // (a minute with free hands and nobody on: nothing to wake him for, rr-audit 02:14:28 12-22)
        if (t[0] == 170) { ClaudeBodyTest.check(api.heard.size() == mark + 1 && api.all().contains("Nobody else is on now"), "told that they left, and nothing more: " + api.all()); mark = api.heard.size(); c.tickCount += 20 * 300; c.mind.event("[world] It's morning.", true); }
        if (t[0] == 200) { ClaudeBodyTest.check(api.heard.size() == mark, "asked at rest: " + api.all()); c.hurt(level.damageSources().generic(), 14); }
        if (t[0] == 300) { ClaudeBodyTest.check(api.heard.size() > mark && api.heard.get(api.heard.size() - 1).contains("You were hurt"), "hurt at rest: " + api.all()); mark = api.heard.size(); c.tickCount += 20 * 61; c.mind.event("[world] It's morning.", true); }
        if (t[0] == 330) { ClaudeBodyTest.check(api.heard.size() == mark, "asked again at rest: " + api.all()); AloneStages.listed(level, mock[0], true); }
        if (t[0] < 370) return true; System.clearProperty("claude.playAlone");
        ClaudeBodyTest.check(api.heard.size() == mark + 1, "someone's back and he isn't asked: " + api.all()); rules();
        done(stage, t, c, level, o, "the other head took over and gave him back mid-walk; quiet with no money and with nobody on, and himself again after"); return true;
    }
    /** Stage 3177 (user 12-23, for the main server): two are on. With nobody named both wake him; with one named the other's words wait for the next thing he hears, and once only the other is on he has nobody. */
    private static final List<String> missed = new ArrayList<>();
    private static boolean st3177(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55650, c, h, level, mock); var wakes = com.claudemod.Config.MIND_WAKES;
        if (t[0] == 20) { lead(said -> said.contains("off to bed") ? call("z1", "wait", "\"timeout_seconds\":240") : said.contains("seen any beds") ? call("z2", "look", "\"at\":\"#beds\"") + "," + call("z3", "look", "\"at\":\"around\"") : ""); wakes.set(""); guest = RequestScene.named(h, "guest"); guest.teleportTo(level, o.getX() + 3.5, o.getY(), o.getZ() + 0.5, 0f, 0f); }
        if (t[0] == 60) { mark = api.heard.size(); ChatListener.respond(guest, "one is here", false); }
        if (t[0] == 100) { ClaudeBodyTest.check(api.heard.size() == mark + 1 && api.all().contains("one is here"), "nobody named, and the guest didn't wake him: " + api.all()); wakes.set("someone, " + mock[0].getGameProfile().getName().toUpperCase(java.util.Locale.ROOT)); mark = api.heard.size(); ChatListener.respond(guest, "two is here", false); }
        if (t[0] == 140) { ClaudeBodyTest.check(api.heard.size() == mark, "the guest woke him: " + api.all()); ChatListener.respond(mock[0], "three is here", false); }
        if (t[0] == 180) { ClaudeBodyTest.check(api.heard.size() == mark + 1 && api.heard.get(mark).contains("two is here") && api.heard.get(mark).contains("three is here"), "his own person spoke: " + api.all()); mark = api.heard.size(); System.setProperty("claude.playAlone", "true"); AloneStages.listed(level, mock[0], false); }
        if (t[0] == 220) { ClaudeBodyTest.check(api.heard.size() == mark + 1 && api.heard.get(mark).contains("Nobody who can wake you is on now"), "only the guest is left: " + api.all()); AloneStages.listed(level, mock[0], true); wakes.set(""); System.clearProperty("claude.playAlone"); RequestScene.gone(guest); }
        // (somebody lies down: main, 12-23, 13:22:07, "1/2 players sleeping" rode along, he sat in `wait` and came 57 s later, when they called him; and `where` had nothing of it two blocks off, `look` no "#beds")
        BlockPos bed = o.offset(2, 0, 3); Runnable lies = () -> { mock[0].startSleeping(bed); level.updateSleepingPlayerList(); };
        if (t[0] == 230) { missed.clear(); level.setDayTime(13000); for (var half : net.minecraft.world.level.block.state.properties.BedPart.values()) level.setBlock(half == net.minecraft.world.level.block.state.properties.BedPart.FOOT ? bed.north() : bed, Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.PART, half).setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.SOUTH), 18); ChatListener.respond(mock[0], "i'm off to bed", false); }
        if (t[0] == 280) { mark = api.heard.size(); lies.run(); }
        if (t[0] == 320) { if (api.heard.size() == mark || !api.heard.get(mark).contains("players sleeping")) missed.add("they lay down and it didn't wake him"); ChatListener.respond(mock[0], "seen any beds?", false); }
        if (t[0] == 380) { if (!api.all().contains("red_bed in sight")) missed.add("`look` at #beds"); if (!api.all().contains("asleep in bed")) missed.add("`look` around says nothing of their lying in it"); mark = api.heard.size(); mock[0].stopSleepInBed(true, true); }
        if (t[0] == 420) { if (api.heard.size() != mark) missed.add("their getting up woke him"); lies.run(); }
        // (up and down again within the minute is told each time; the next night's first is as new as the last one's; his own lying down is no news)
        if (t[0] == 460) { if (api.heard.size() == mark || api.heard.get(mark).split("players sleeping", -1).length < 3) missed.add("up and down again: " + String.join(" | ", api.heard.subList(mark, api.heard.size())));
            try { var up = ServerLevel.class.getDeclaredMethod("wakeUpAllPlayers"); up.setAccessible(true); up.invoke(level); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } level.setDayTime(24000 + 13000); mark = api.heard.size(); lies.run(); }
        if (t[0] == 500) { if (api.heard.size() == mark) missed.add("the next night's didn't wake him"); mock[0].stopSleepInBed(true, true); }
        if (t[0] == 540) c.startSleeping(bed); // (the first time he's asked what he keeps of what they said, stage 3219; the second there's nothing new)
        if (t[0] == 580) c.stopSleepInBed(true, true);
        if (t[0] == 590) { mark = api.heard.size(); c.startSleeping(bed); level.updateSleepingPlayerList(); }
        if (t[0] == 630) { if (api.heard.size() != mark) missed.add("his own lying down woke him"); c.stopSleepInBed(true, true); ClaudeBodyTest.check(missed.isEmpty(), String.join("; ", missed) + ". He heard: " + api.all()); }
        if (t[0] < 640) return true;
        done(stage, t, c, level, o, "the one named wakes him, the other's words ride along, and alone with the other he has nobody; somebody lying down wakes him, and he sees them in it"); return true;
    }
    /** Stage 3180 (death 48, 12-23): his food falls while he walks, with nothing to eat on him. He hears it at 17, once, as he stops healing (33 of 53 deaths since 12-22 came under that), and at 10, once, before he can't sprint any more; not while he has something to eat. */
    private static boolean st3180(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55650, c, h, level, mock); String low = "of 20, and there's nothing to eat on you"; java.util.function.Supplier<java.util.List<String>> said = () -> SessionStages.told(low);
        if (t[0] == 10) { com.claudemod.body.Body.test = true; c.body = null; }
        if (t[0] == 20) { lead(x -> ""); ItemStack pie = new ItemStack(Items.PUMPKIN_PIE, 2); com.claudemod.entity.life.FoodLog.ate(c, pie); com.claudemod.entity.life.FoodLog.hurt(c, c.damageSources().onFire(), 1); // (he burned as he ate one, and his old record holds it against them: "nothing to eat on you" with 2 cooked_porkchop, 12-23, 22:12:30)
            c.getInventory().add(pie); c.getFoodData().setFoodLevel(10); }
        if (t[0] == 50) { ClaudeBodyTest.check(said.get().isEmpty(), "two pies on him, and told he has nothing to eat: " + api.all()); c.getInventory().clearContent(); c.getFoodData().setFoodLevel(18); }
        if (t[0] == 80) { ClaudeBodyTest.check(said.get().isEmpty(), "told at 18 already: " + api.all()); c.getFoodData().setFoodLevel(17); }
        if (t[0] == 110) { ClaudeBodyTest.check(said.get().size() == 1 && said.get().get(0).contains("Your food is at 17 " + low + ". Under 18 you don't heal."), "at 17 with nothing to eat he heard: " + api.all()); mark = api.heard.size(); c.getFoodData().setFoodLevel(11); }
        if (t[0] == 140) { ClaudeBodyTest.check(said.get().size() == 1, "told again at 11: " + api.all()); c.getInventory().add(new ItemStack(Items.ROTTEN_FLESH, 2)); c.getFoodData().setFoodLevel(10); }
        if (t[0] == 170) { ClaudeBodyTest.check(said.get().size() == 2 && said.get().get(1).contains("Your food is at 10 " + low + " but 2 rotten_flesh. At 6 you can't sprint any more."), "at 10 with rotten flesh and no more he heard: " + api.all()); mark = api.heard.size(); c.getFoodData().setFoodLevel(9); }
        if (t[0] == 198) ClaudeBodyTest.check(said.get().size() == 2, "told again: " + api.all());
        // (and what his body eats by itself, 12-23, 10:30:15: it rides along, and doesn't wake him)
        if (t[0] == 200) { c.getFoodData().setFoodLevel(14); c.getInventory().add(new ItemStack(Items.COOKED_SALMON, 3)); }
        if (t[0] == 280) { ClaudeBodyTest.check(c.getInventory().countItem(Items.COOKED_SALMON) == 2 && c.getFoodData().getFoodLevel() == 20, "setup: he hasn't eaten one, food " + c.getFoodData().getFoodLevel()); ClaudeBodyTest.check(!api.all().contains("You ate a cooked_salmon"), "woken for a meal: " + api.all()); ChatListener.respond(mock[0], "well?", false); }
        if (t[0] == 320) ClaudeBodyTest.check(api.all().split("You ate a cooked_salmon: food 14 -> 20, 2 left", -1).length == 2, "of his meal he heard: " + api.all());
        // (the last one does: death 57 of 12-23, his body ate the third of three at 10:33:04, he saw it for himself at 10:34:42, hurt and with no way to heal)
        if (t[0] == 330) { mark = api.heard.size(); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COOKED_SALMON)); c.getInventory().add(new ItemStack(Items.ROTTEN_FLESH, 2)); c.getFoodData().setFoodLevel(14); }
        if (t[0] == 410) ClaudeBodyTest.check(c.getInventory().countItem(Items.COOKED_SALMON) == 0 && api.heard.size() > mark && api.all().contains("You ate your last meal, a cooked_salmon: food 14 -> 20. Nothing to eat left on you but 2 rotten_flesh."), "of his last meal he heard, " + c.getInventory().countItem(Items.COOKED_SALMON) + " left: " + api.all());
        if (t[0] < 420) return true;
        com.claudemod.body.Body.test = false; c.body = null; c.getFoodData().setFoodLevel(20); done(stage, t, c, level, o, "at 10 food with nothing to eat on him he hears it, once; what his body ate, without waking for it; and the last meal, awake"); return true;
    }
    /** Stage 3217 (the dragon run of 12-24, 01:52 to 01:54: two deaths 7 above each other in a river, and he was told only of the later one; he fetched its cobblestone while the older one's diamond boots ran out of time, and the record said "collected"). Two piles in water, 100 s and 300 s left: he hears of both as he comes back near them, each with its own clock; behind what he picks up stands what still lies there; what fell at the one counts to that one wherever it drifts, and its end says what he took and what is gone. */
    private static boolean st3217(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 60050, c, h, level, mock), f = o.offset(400, 0, 0), low = f.offset(5, 1, 0), high = f.offset(5, 9, 0); var list = com.claudemod.entity.life.DeathLog.of(c);
        java.util.function.BiConsumer<BlockPos, ItemStack[]> pile = (p, items) -> { List<net.minecraft.world.entity.item.ItemEntity> l = new ArrayList<>(); for (ItemStack i : items) { var e = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, i, 0, 0, 0); level.addFreshEntity(e); com.claudemod.entity.life.Perception.shown(c, e); if (p.equals(low)) e.lifespan = 2000; l.add(e); } com.claudemod.entity.life.DeathLog.died(c, level, p, l); };
        if (t[0] == 10) { com.claudemod.body.Body.test = true; c.body = null; com.claudemod.entity.life.DeathLog.reset(c); }
        if (t[0] < 14 || t[0] > 300 && t[0] < 310) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT, new net.minecraft.world.level.ChunkPos(f), 3, c.getId()); if ((t[0] == 13 || t[0] == 309) && !level.isPositionEntityTicking(f)) { t[0]--; return true; } // (the land is there before he is)
        if (t[0] == 14) c.teleportTo(level, f.getX() + 1.5, f.getY() + 11, f.getZ() + 0.5, -90f, 0f);
        if (t[0] == 15) { WalkStages.fill(level, f.offset(0, -1, -3), f.offset(9, 10, 3), Blocks.STONE.defaultBlockState()); for (int y : new int[] {0, 8}) WalkStages.fill(level, f.offset(4, y, -1), f.offset(6, y == 0 ? 1 : 10, 1), Blocks.WATER.defaultBlockState()); }
        if (t[0] == 40) { pile.accept(low, new ItemStack[] {new ItemStack(Items.GOLD_INGOT, 20), new ItemStack(Items.BLAZE_POWDER), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.IRON_SWORD)}); list.get(0).loadedTicks = 4000; } // (the boots, as that night: with every good piece taken the pile is closed there and then, the rest told as "there still", and one run in five the look at it fell into the second before the rest was gone)
        if (t[0] == 160) { lead(said -> "{\"type\":\"text\",\"text\":\"Well.\"}"); pile.accept(high, new ItemStack[] {new ItemStack(Items.COBBLESTONE, 30), new ItemStack(Items.DIRT, 9), new ItemStack(Items.TORCH, 5)}); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); c.justRespawned = true; }
        if (t[0] == 300) { ClaudeBodyTest.check(!level.isPositionEntityTicking(low), "setup: the land there still runs"); String died = api.all(); ClaudeBodyTest.check(died.contains("Your things lie where you died, at " + xyz(high)) && died.contains("In the same place, 8 blocks off at " + xyz(low) + ", lies what fell when you died there before: "), "dead a second time in one place, he heard: " + died); list.forEach(d -> d.told -= 1200); mark = api.heard.size(); }
        if (t[0] == 310) c.teleportTo(level, f.getX() + 1.5, f.getY() + 11, f.getZ() + 0.5, -90f, 0f);
        if (t[0] == 460) { String s = String.join("\n", api.heard.subList(mark, api.heard.size())); int i = 0;
            for (BlockPos p : new BlockPos[] {low, high}) { var m = java.util.regex.Pattern.compile("Your things lie where you died, at " + xyz(p) + ": [^\\n]*?(\\d+) s left on them, and running").matcher(s); boolean told = m.find(); int left = told ? Integer.parseInt(m.group(1)) : -1; ClaudeBodyTest.check(i++ == 0 ? left > 70 && left < 98 : left > 270 && left < 300, "back by both, of the one at " + xyz(p) + " he heard " + (told ? left + " s left" : "nothing") + ": " + s); }
            boolean[] sent = {false}; lead(said -> !sent[0] && said.contains("get the cobblestone") && (sent[0] = true) ? call("a1", "pick_up", "\"what\":\"cobblestone\"") : "{\"type\":\"text\",\"text\":\"Well.\"}"); ChatListener.respond(mock[0], "get the cobblestone", false); }
        if (t[0] == 660) { String s = api.heard.stream().filter(x -> x.contains("Got 30 cobblestone")).findFirst().orElse(""); ClaudeBodyTest.check(java.util.regex.Pattern.compile("Still lying where you died, at " + xyz(low) + ": [^;]*gold_ingot 20[^;]*; [5-9]\\d s left on them").matcher(s).find(), "behind the cobblestone he picked up stands: " + s + "; all: " + api.all());
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(low).inflate(3))) if (e.getItem().is(Items.IRON_SWORD)) { e.setNoPickUpDelay(); e.setPos(high.getX() + 0.5, high.getY(), high.getZ() + 0.5); e.playerTouch(c); } else e.lifespan = e.getAge() + 20; list.get(0).loadedTicks = 5900; }
        if (t[0] == 900) { var d = list.get(0); ClaudeBodyTest.check(d.took.equals("iron_sword") && !list.get(1).took.contains("sword") && d.status.startsWith("collected: iron_sword; gone, their time was up: ") && d.status.contains("gold_ingot 20") && d.status.contains("blaze_powder") && d.status.contains("diamond_boots"), "the record of the older one: took " + d.took + ", " + d.status + "; the later one: took " + list.get(1).took); ChatListener.respond(mock[0], "well?", false); }
        if (t[0] < 940) return true; ClaudeBodyTest.check(api.all().contains("Your things from where you died, at " + xyz(low) + ": you took iron_sword; gone, their time was up: "), "of its end he heard: " + api.all());
        com.claudemod.body.Body.test = false; c.body = null; com.claudemod.entity.life.DeathLog.reset(c); done(stage, t, c, level, o, "two piles in one place, each told with its own clock, what still lies there behind what he picks up, and at the end what he took and what is gone"); return true;
    }
    /** Stage 3181 (death 59, 12-23): the new body never read what became of a pile of his. He takes it all and hears that's all of it; another's time runs out while he stands by, and he hears it's gone; a third, emptied behind a wall: no word till he sees the spot. */
    private static boolean st3181(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = scene(t, 55650, c, h, level, mock); java.util.function.BiFunction<BlockPos, ItemStack, net.minecraft.world.entity.item.ItemEntity> pile = (p, i) -> { var e = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, i, 0, 0, 0); level.addFreshEntity(e); com.claudemod.entity.life.Perception.shown(c, e); com.claudemod.entity.life.DeathLog.died(c, level, p, List.of(e)); return e; };
        if (t[0] == 10) { com.claudemod.body.Body.test = true; c.body = null; com.claudemod.entity.life.DeathLog.reset(c); }
        if (t[0] == 20) { boolean[] sent = {false}; lead(said -> !sent[0] && said.contains("fetch it") && (sent[0] = true) ? call("a1", "pick_up", "") : ""); pile.apply(o.offset(6, 0, 0), new ItemStack(Items.BLAZE_ROD, 7)); }
        if (t[0] == 140) ChatListener.respond(mock[0], "fetch it", false);
        if (t[0] == 360) { ClaudeBodyTest.check(c.getInventory().countItem(Items.BLAZE_ROD) == 7, "setup: the rods aren't on him"); ChatListener.respond(mock[0], "well?", false); }
        if (t[0] == 380) { ClaudeBodyTest.check(api.all().contains("Your things from where you died, at " + xyz(o.offset(6, 0, 0)) + ": you took blaze_rod 7, that's all of them."), "of the pile he took he heard: " + api.all()); pile.apply(o.offset(-6, 0, 0), new ItemStack(Items.IRON_INGOT, 9)).lifespan = 60; com.claudemod.entity.life.DeathLog.of(c).get(1).loadedTicks = 5900; mark = api.heard.size(); }
        if (t[0] == 600) { ClaudeBodyTest.check(api.heard.size() > mark && api.all().contains("Your things from where you died, at " + xyz(o.offset(-6, 0, 0)) + ": gone, their time was up: iron_ingot 9."), "of the pile whose time ran out he heard: " + api.all()); WalkStages.fill(level, o.offset(-8, 0, -6), o.offset(-4, 3, -2), Blocks.STONE.defaultBlockState()); level.setBlock(o.offset(-6, 0, -4), Blocks.AIR.defaultBlockState(), 3); pile.apply(o.offset(-6, 0, -4), new ItemStack(Items.GOLD_INGOT, 9)).discard(); mark = api.heard.size(); }
        if (t[0] == 820) { ClaudeBodyTest.check(!api.all().contains("not there any more: gold_ingot 9") && com.claudemod.entity.life.DeathLog.of(c).get(2).pending(), "of the pile behind a wall he heard: " + api.all()); WalkStages.fill(level, o.offset(-8, 0, -6), o.offset(-4, 3, -2), Blocks.AIR.defaultBlockState()); }
        if (t[0] == 1000) ClaudeBodyTest.check(api.all().contains("Your things from where you died, at " + xyz(o.offset(-6, 0, -4)) + ": not there any more: gold_ingot 9."), "at the empty spot he heard: " + api.all());
        // (what stood on his list from before: read off the file, which things were his forgotten, none of it there any more, a cobblestone somebody dropped beside it. And two piles 6 apart, he takes the one)
        if (t[0] == 1010) { pile.apply(o.offset(-6, 0, 0), new ItemStack(Items.RAW_IRON, 19)).discard(); level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, o.getX() - 4, o.getY(), o.getZ() + 0.5, new ItemStack(Items.COBBLESTONE), 0, 0, 0)); com.claudemod.entity.life.DeathLog.reloadForTest(c); com.claudemod.director.ClaudeLife.forgetOwnDropsForTest(); }
        if (t[0] == 1130) { ClaudeBodyTest.check(api.all().contains("Your things from where you died, at " + xyz(o.offset(-6, 0, 0)) + ": not there any more: raw_iron 19."), "of what stood on his list from before he heard: " + api.all());
            boolean[] sent = {false}; lead(said -> !sent[0] && said.contains("the rods") && (sent[0] = true) ? call("a9", "pick_up", "\"what\":\"blaze_rod\"") : ""); pile.apply(o.offset(2, 0, 6), new ItemStack(Items.BLAZE_ROD, 3)); pile.apply(o.offset(8, 0, 6), new ItemStack(Items.DIAMOND, 2)); com.claudemod.entity.life.DeathLog.reloadForTest(c); com.claudemod.director.ClaudeLife.forgetOwnDropsForTest(); ChatListener.respond(mock[0], "the rods", false); }
        if (t[0] == 1330) { var l = com.claudemod.entity.life.DeathLog.of(c); ClaudeBodyTest.check(l.get(l.size() - 2).status.equals("collected") && l.get(l.size() - 1).pending() && l.get(l.size() - 1).took.isEmpty(), "two piles side by side, the rods taken: " + l.stream().map(d -> d.what + " " + d.status + " took " + d.took).toList()); }
        if (t[0] < 1340) return true;
        com.claudemod.body.Body.test = false; c.body = null; com.claudemod.entity.life.DeathLog.reset(c); done(stage, t, c, level, o, "his pile taken: that's all of it; its time up: gone; behind a wall: no word till he sees it; an entry from before comes off; of two side by side the one he took"); return true;
    }
    private static ServerPlayer guest;
    private static net.minecraft.world.entity.Mob[] n6Mobs; private static float n6Low; private static double n6Far; private static boolean n6Cover, n6In; private static int n6Ins, n6Out, n6Rel, n6Turn;
    /**
     * Stage 2945 (rr-audit 00:38:48-00:41 12-22, N6): his mind's `go` over open ground by day, no armor, three zombies and two archers near the start. Live the run
     * from the zombie dropped the walk ("retreating at health 17: the job there (2 tasks) is dropped", WorkGoal 740), the job was "stopped before its end, after 24 s:
     * something of your own took the work off your hands (WorkGoal.java:740)" with him in a cover, called again and wiped again after 55 s, 1729 blocks left both times. The
     * run and the cover are his body's; the walk is his mind's and goes on after them, from where he is. The one call ends there.
     * 2942: the same at 6 health. Not past them then: under cover, alive, and on with the walk after; no cover only on a line round them where nothing touches him.
     * 2946 (N17, 01:02:06-01:04:30, 13 covers dug and 12 left in 2 min 15 s, no damage): the same walk with flying ones heard 10-15 off, not after him, shut in rock with no way to him
     * (Wilden Stalkers live, Vexes here), 17 health, a stone sword. Going in priced ten seconds stood among all it knew of within 12, coming out asked only for none within 6. He walks by.
     * 2939: with digging to do there and no walk to be on: whatever he picks, the way out is that same choice, never in and out again.
     * 2940: that at 6 health with meals on him, one in sight till he's under, then only heard, staying where it is the whole time: his mind on, he heals in there, comes out by himself and gets the digging done.
     * 3031: 2940 with 17 health and 17 food once he's in: he held it for 18 and ate only under 16, so he sat there for good with 8 beef on him.
     * 2943: 2946's walk, and as he comes by the third it leaves its rock for him: the price turns with it, he meets it, runs or covers, and gets there.
     */
    private static boolean st2945(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean hurt = stage[0] == 2942, heals = stage[0] == 2940 || stage[0] == 3031, digs = stage[0] == 2939 || heals, comes = stage[0] == 2943, calm = stage[0] == 2946 || comes || digs; BlockPos o = new BlockPos(53154, 160, hurt ? 56550 : heals ? 57150 : digs ? 56950 : comes ? 57350 : calm ? 56750 : 56350), far = o.offset(100, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) for (int x = 0; x <= 100; x += 50) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, 0)), 4, o.offset(x, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.mind = null; c.jobs.clear(); api = null; n6Mobs = null; n6Low = 20; n6Cover = n6In = false; n6Ins = 0; n6Out = n6Rel = n6Turn = -1; }
        if (t[0] >= 2 && t[0] < 30) { for (int x = -40 + (t[0] - 2) * 6; x < -40 + (t[0] - 1) * 6; x++) for (int z = -45; z <= 45; z++) for (int y = -6; y <= 6; y++) level.setBlock(o.offset(x, y, z), (y == -1 ? Blocks.GRASS_BLOCK : y < -1 && y > -5 ? Blocks.DIRT : y <= -5 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2); return true; }
        if (t[0] == 30) { ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); level.setDayTime(1000); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 59)); c.getInventory().add(new ItemStack(Items.CARROT, 3)); }
        if (t[0] < 50) return true; if (t[0] == 50 && hurt) c.setHealth(6); if (t[0] == 50 && calm) { c.setHealth(heals ? 6 : 17); c.getInventory().clearContent(); if (heals) c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); for (var it : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 18), new ItemStack(Items.DIRT, 20)}) c.getInventory().add(it); }
        if (t[0] == 50) {
            n6Mobs = new net.minecraft.world.entity.Mob[5]; int[][] at = {{10, 6}, {-9, 9}, {-10, -8}, {23, -12}, {26, 9}};
            if (calm) for (int i = 0; i < 5; i++) { BlockPos b = heals && i == 0 ? o.offset(6, 0, -7) /* (9 to 11 from all of his digging) */ : o.offset(14 + i * 14, 0, i % 2 == 0 ? 9 : -9); for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, -1, -1), b.offset(1, 2, 1))) level.setBlock(q, (q.equals(b) || q.equals(b.above()) ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2);
                if (heals && i == 0) for (int y = 0; y < 2; y++) level.setBlock(b.offset(0, y, 1), Blocks.AIR.defaultBlockState(), 2); /* (in his sight till he's under) */ var m = net.minecraft.world.entity.EntityType.VEX.create(level); m.setPersistenceRequired(); m.setNoAi(true); m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200); m.setHealth(200); /* (no quick kill, as a Stalker isn't: its fight priced ~193 s) */ m.moveTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0, 0); level.addFreshEntity(m); n6Mobs[i] = m; }
            else for (int i = 0; i < 5; i++) { var m = i < 3 ? net.minecraft.world.entity.EntityType.ZOMBIE.create(level) : net.minecraft.world.entity.EntityType.BOGGED.create(level); m.setPersistenceRequired(); m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); if (i >= 3) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); // (helmets: no sun takes them off him)
                m.moveTo(o.getX() + at[i][0] + 0.5, o.getY(), o.getZ() + at[i][1] + 0.5, 0, 0); level.addFreshEntity(m); if (i < 3) m.setTarget(c); n6Mobs[i] = m; }
            if (heals) lead(said -> ""); if (digs) return true;
            lead(said -> said.contains("it's day") ? call("a1", "go", "\"to\":\"" + xyz(far) + "\",\"within\":6") : ""); ChatListener.respond(mock[0], "it's day, off you go to " + xyz(far), false); return true;
        }
        if (digs && t[0] > 50) { c.commandActive = true; if (t[0] % 60 == 0) for (var m : n6Mobs) m.playAmbientSound(); if (t[0] == 52) { n6Ins = 0; for (int i = 0; i < 40; i++) { BlockPos q = o.offset(2 + i % 10, i / 10 % 2, i / 20 == 0 ? 3 : 4); level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); } for (int i = 0; i < 40; i++) c.tasks.add(new com.claudemod.entity.life.Task.Break(o.offset(2 + i % 10, i / 10 % 2, i / 20 == 0 ? 3 : 4))); }
            boolean in = c.holdingCover(); if (heals && n6Ins == 0) c.setHealth(6); /* (hurt when he goes in) */ if (stage[0] == 3031 && in && !n6In && n6Ins == 0) { c.setHealth(17); c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); } if (in && !n6In) { n6Ins++; if (n6Ins == 1) { n6Rel = t[0]; if (heals) for (int y = 0; y < 2; y++) level.setBlock(o.offset(6, y, -6), Blocks.STONE.defaultBlockState(), 2); } } if (!in && n6In && n6Out < 0) { n6Out = t[0]; n6Low = c.getHealth(); } n6In = in; ClaudeBodyTest.check(c.isAlive() && c.getHealth() > 0, "dead digging, nothing after him");
            int undug = 0; for (int i = 0; i < 40; i++) if (!level.getBlockState(o.offset(2 + i % 10, i / 10 % 2, i / 20 == 0 ? 3 : 4)).isAir()) undug++;
            if (heals) { if (undug > 2 || t[0] < 60) { ClaudeBodyTest.check(t[0] < 50 + 20 * 240, "240 s, " + undug + " of 40 undug; in cover " + n6Ins + " time(s), first " + (n6Rel - 50) / 20 + " s in, out after " + (n6Out < 0 ? "never" : (n6Out - n6Rel) / 20 + " s at " + (int) n6Low + " health") + ", now at " + (int) c.getHealth() + ", in it " + in + ", doing " + c.currentTask); return true; }
                c.commandActive = false; for (var m : n6Mobs) m.discard(); ClaudeBodyTest.check(n6Ins == 1 && n6Out > 0, "scene: " + n6Ins + " covers"); ClaudeBodyTest.check((n6Out - n6Rel) / 20 <= 120, "sat " + (n6Out - n6Rel) / 20 + " s"); rules(); done(stage, t, c, level, o, "at 6 health in his cover " + (n6Out - n6Rel) / 20 + " s with five heard staying put, out by himself at " + (int) n6Low + ", the digging done after " + (t[0] - 50) / 20 + " s"); return true; }
            if (t[0] < 50 + 20 * 55) return true;
            c.commandActive = false; for (var m : n6Mobs) m.discard(); ClaudeBodyTest.check(n6Ins <= 1, n6Ins + " covers in 55 s against one 11 off that never came, health " + (int) c.getHealth()); done(stage, t, c, level, o, n6Ins + " cover(s) in 55 s of digging with five heard behind rock, " + undug + " of 40 undug, in it at the end " + in); return true; }
        if (calm && t[0] % 60 == 0) for (var m : n6Mobs) m.playAmbientSound();
        if (Job.on(c) != null) n6Far = Math.sqrt(c.blockPosition().distSqr(far)); n6Low = Math.min(n6Low, c.getHealth()); n6Cover |= !c.coverTasks().isEmpty();
        if (t[0] == 90) ClaudeBodyTest.check(Job.on(c) != null && calm || Job.on(c) != null && java.util.Arrays.stream(n6Mobs).anyMatch(m -> m.getTarget() == c), "scene: job " + (Job.on(c) == null ? "none" : Job.on(c).what) + ", nobody after him; " + api.all());
        if (comes) { var v = n6Mobs[2]; if (n6Rel < 0 && c.getX() >= v.getX() - 8) { n6Rel = t[0]; v.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD)); v.setNoAi(false); v.setHealth(14); v.setTarget(c); } // (a vex as the game has it)
            if (n6Rel >= 0 && n6Turn < 0 && (c.currentTask instanceof com.claudemod.entity.life.Task.Attack || c.currentTask instanceof com.claudemod.entity.life.Task.Flee || !c.coverTasks().isEmpty())) { n6Turn = t[0]; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] it came at him: {} after {} ticks, it {} off, health {}", c.currentTask, n6Turn - n6Rel, (int) v.distanceTo(c), (int) c.getHealth()); } }
        Job j = Job.last(c); int s = (t[0] - 50) / 20;
        ClaudeBodyTest.check(c.isAlive() && c.getHealth() > 0, "dead after " + s + " s, " + (int) n6Far + " blocks short");
        if (j != null && j.ended >= 0) {
            int left = (int) Math.sqrt(c.blockPosition().distSqr(far));
            ClaudeBodyTest.check(left <= 7, "his walk over after " + s + " s, " + left + " of 100 blocks short (health " + (int) c.getHealth() + "): " + j.result);
            ClaudeBodyTest.check(hurt ? n6Cover || n6Low >= 6 : s <= (comes ? 75 : 45), hurt ? "at 6 health past them with no cover, and hit on the way, lowest " + (int) n6Low : "there after " + s + " s: a player runs it in 20 to 30 (lowest health " + (int) n6Low + ")");
            if (comes) { ClaudeBodyTest.check(n6Rel >= 0, "scene: none came"); ClaudeBodyTest.check(n6Low >= 16.5 || n6Turn >= 0 && n6Turn - n6Rel <= 40, "it came at him and he walked on: " + (n6Turn < 0 ? "never turned" : "turned after " + (n6Turn - n6Rel) + " ticks") + ", lowest " + n6Low); ClaudeBodyTest.check(n6Low >= 8, "17 health down to " + n6Low + " by one vex"); }
            ClaudeBodyTest.check(!calm || comes || n6Low >= 16.5, "17 health down to " + n6Low + " on a walk with nothing after him");
            rules(); for (var m : n6Mobs) m.discard(); done(stage, t, c, level, o, (comes ? "100 blocks, one of the five heard behind rock coming for him by the way (turned " + (n6Turn < 0 ? "never" : (n6Turn - n6Rel) + " ticks after") + ")" : calm ? "100 blocks past five it hears behind rock on the one call" : "100 blocks over open ground past three zombies and two archers with no armor on the one call") + (hurt ? (n6Cover ? ", at 6 health, under cover first" : ", at 6 health, round them unhurt, no cover") : n6Cover ? ", with a cover on the way" : "") + ": " + s + " s, health " + (int) c.getHealth() + ", lowest health " + (int) n6Low); return true;
        }
        ClaudeBodyTest.check(s < (hurt ? 400 : 150), "not there after " + s + " s, " + (int) n6Far + " of 100 blocks left, lowest health " + (int) n6Low + ", doing " + c.currentTask + ", queued " + c.tasks);
        return true;
    }
}
