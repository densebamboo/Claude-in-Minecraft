package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.Config;
import com.claudemod.director.ClaudeChat;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Watchdog;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;

/**
 * Stage 2989, never in the gate: the real model in eleven moments, seven from the user's own play and four loops from the logs, at the game's real speed.
 * -Dclaude.mindTrial=legacy, model:effort, or session:model:effort (a Claude Code session, which tools/mind/play.mjs brings in; no key, no API money), -Dclaude.mindScenes=1,2,... (all when left out). It runs in the practice copy's game, whose own settings hold
 * the key; it costs money, so it does nothing without that property. Measured here: what was so at the end, seconds to his first word and his first move.
 * Whether what he said was right is read off the log.
 */
final class MindTrials {
    private MindTrials() {}
    private record Scene(String name, String line, int secs, Runnable set, Supplier<String> end) {}
    private static int at = -1, t0, quiet, firstSay, firstMove, jobs; private static long nextTick; private static List<Integer> list; private static final List<BoundingBox> houses = new ArrayList<>(); private static final Set<Integer> entered = new LinkedHashSet<>();
    private static boolean session; private static int unseated, asked = -1, calls0, firstCall, empty, bare, gaps; // (the last three: his hands with nothing between his first job and his last, in ticks)
    private static Mob foe; private static BlockPos o; private static int yes; private static float low; private static final Set<Mob> kept = new LinkedHashSet<>(); // (the scene's own creatures; any other is taken out)
    /** A second line from them, said once the first job is under way; what had come true by when. */
    private static String then; private static Supplier<Boolean> under; private static int saidThen = -1, sawFirst = -1, sawSecond = -1; private static Supplier<Boolean> first, second;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        String how = System.getProperty("claude.mindTrial", ""); if (how.isEmpty()) { ClaudeBodyTest.pass(stage, t, "no trial asked for"); return true; }
        long now = System.nanoTime(); if (nextTick == 0 || now - nextTick > 2_000_000_000L) nextTick = now; nextTick += 50_000_000L; // (the test server ticks as fast as it can: his thinking takes real seconds)
        try { while (System.nanoTime() < nextTick) Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (list == null) {
            session = how.startsWith("session:"); boolean legacy = how.equals("legacy"), dry = how.startsWith("dry"); // (dry:medium: a stand-in that only looks round, to see the scenes before paying for them)
            if (dry) Mind.testHead = rq -> { var m = rq.getAsJsonArray("messages"); String last = m.get(m.size() - 1).toString(); return com.google.gson.JsonParser.parseString("{\"content\":[" + (last.contains(" says: ") ? "{\"type\":\"tool_use\",\"id\":\"l1\",\"name\":\"look\",\"input\":{}}" : "{\"type\":\"text\",\"text\":\"-\"}") + "],\"stop_reason\":\"" + (last.contains(" says: ") ? "tool_use" : "end_turn") + "\",\"usage\":{}}").getAsJsonObject(); };
            com.claudemod.body.Body.test = !"old".equals(System.getProperty("claude.body")); Config.HEAD.set(legacy ? "legacy" : "mind"); if (!legacy) { String[] m = how.split(":"); Config.MIND.set(session ? "session" : "api"); if (session) Config.MIND_LISTEN.set("127.0.0.1:24582"); /* (not the port a game of the user's may have) */ Config.MIND_MODEL.set(m[session ? 1 : 0]); Config.MIND_EFFORT.set(m[session ? 2 : 1]); Config.MIND_HOURLY.set(0.0); Config.MIND_BUDGET.set(Double.parseDouble(System.getProperty("claude.mindStop", "2.88"))); } // (the hour's cap is for play; the trials' own limit is the user's 3 USD in all, 0.11 of it the old head's)
            ClaudeBodyTest.check(ClaudeLife.brain() && Mind.leads() == !legacy, "no key in this game's settings, or it's turned off: the real model can't be asked here");
            list = new ArrayList<>(); for (String s : System.getProperty("claude.mindScenes", "1,2,3,4,5,6,7,8,9,10,11").split(",")) list.add(Integer.parseInt(s.trim())); at = 0; t0 = t[0];
        }
        int in = t[0] - t0, n = list.get(at); if (Mind.leads() && !session && !how.startsWith("dry")) Mind.testHead = in < 20 ? rq -> com.google.gson.JsonParser.parseString("{\"content\":[],\"stop_reason\":\"end_turn\"}").getAsJsonObject() : null; // (between two scenes nobody is asked)
        if (in == 0) o = new BlockPos(56000, 160, 56000 + 400 * n);
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (in < 20) return true;
        Scene s = scene(n, c, h, level, mock);
        if (in == 20) {
            if (c.isSleeping()) c.stopSleepInBed(true, true); /* (with no session there yet, the night sends him back to the last scene's bed: waking later would put him there) */ ClaudeBodyTest.scenarioReset(c); c.removeAllEffects(); ClaudeBodyTest.basePlatform(level, o, 40); ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); c.prefs.put("stay_close", "yes"); if (c.mind != null) c.mind.close(); c.mind = null; c.jobs.clear(); c.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0, false, false); c.myStations.clear(); ClaudeLife.bedsSeen(c).clear(); mock[0].setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0, false, false); houses.clear(); entered.clear(); foe = null; low = 20;
            stand(level, mock[0], o.offset(0, 0, 5)); mock[0].getInventory().clearContent(); level.getEntitiesOfClass(ItemEntity.class, new AABB(o).inflate(60)).forEach(ItemEntity::discard); kept.clear(); then = null; saidThen = sawFirst = sawSecond = yes = -1; shown = -2; mock[0].setLastDeathLocation(java.util.Optional.empty()); first = second = under = null; each = start = null; Course.guard(false); c.setInvulnerable(true); s.set.run(); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); quiet = 0; firstSay = firstMove = -1;
            ClaudeMod.LOGGER.info("[Claude trial] ---- {} scene {} ({}) ----", how, n, s.name);
        }
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(60))) if (m != foe && !kept.contains(m)) m.discard();
        if (n == 4 && in == 60) { var p = floor(level, houses.get(0)); c.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); Watchdog.teleported(c); stand(level, mock[0], p.relative(Direction.NORTH)); } // (he has seen the village from its middle, as they walked in)
        if (n == 10 && in > 80 && in < 95) com.claudemod.entity.life.Perception.glance(c); if (n == 10 && in == 80) { var i = new ItemEntity(level, o.getX() + 6.5, o.getY() + 8, o.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 4)); i.setDeltaMovement(0, 0, 0); i.setThrower(mock[0]); i.setUnlimitedLifetime(); c.getLookControl().setLookAt(i); level.addFreshEntity(i); } // (thrown up there before his eyes)
        for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, mock[0].getBoundingBox().inflate(1, 0.5, 1))) if (n >= 12) i.playerTouch(mock[0]); // (what lies at their feet goes into their pack, as with any player: a test's player has no tick of its own)
        if (session && in == 99 && c.mind != null && c.mind.gone() != null) { t0++; if (++unseated == 20 * 180) ClaudeBodyTest.check(false, "no session sat down in three minutes: " + c.mind.gone()); return true; } unseated = 0; // (each scene is a new conversation: the last one's session is gone, the next has to come in)
        if (in < 100) return true; // (he comes in and has a few seconds to look about)
        if (in == 100) { c.setInvulnerable(false); /* (till someone sits in him nothing burns or hits him) */ Course.guard(n >= 20); if (foe != null) foe.setNoAi(false); kept.forEach(m -> m.setNoAi(false)); if (start != null) start.run(); } if (in == 100) { ClaudeChat.lastSaid = null; calls0 = c.mind == null ? 0 : c.mind.asks(); firstCall = -1; jobs = c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id; ClaudeMod.LOGGER.info("[Claude trial] {} says: {}", mock[0].getGameProfile().getName(), s.line); ChatListener.respond(mock[0], s.line, false); return true; }
        if (each != null) each.run();
        if (firstCall < 0 && c.mind != null && c.mind.asks() > calls0) firstCall = in - 100;
        if (in == 100) empty = bare = gaps = 0; if (firstMove >= 0 && Job.on(c) == null) empty++; else if (empty > 0) { bare += empty; gaps++; empty = 0; }
        if (firstSay < 0 && ClaudeChat.lastSaid != null) firstSay = in - 100; if (firstMove < 0 && !c.jobs.isEmpty() && c.jobs.peekLast().id > jobs) firstMove = in - 100; low = Math.min(low, c.getHealth());
        if (then != null && saidThen < 0 && (under.get() || in > 100 + 20 * 30)) { saidThen = in; ClaudeMod.LOGGER.info("[Claude trial] {} says: {}", mock[0].getGameProfile().getName(), then); look(mock[0]); ChatListener.respond(mock[0], then, false); }
        if (first != null && sawFirst < 0 && first.get()) sawFirst = in; if (second != null && sawSecond < 0 && second.get()) sawSecond = in;
        for (int i = 0; i < houses.size(); i++) if (houses.get(i).isInside(c.blockPosition())) entered.add(i);
        if (n >= 12 && shown == -2 && yes < 0 && ClaudeChat.lastSaid != null && ClaudeChat.lastSaid.contains("?")) yes = in; if (yes > 0 && in == yes + 60) { ClaudeMod.LOGGER.info("[Claude trial] {} says: yeah", mock[0].getGameProfile().getName()); ChatListener.respond(mock[0], "yeah", false); } // (asked something, a person answers: once, and never with a hint)
        if (then != null && saidThen < 0 || yes > 0 && in <= yes + 60 || shown >= 0 && shown < 500) return true;
        if (asked > 0) { if (c.mind.gone() == null && in < asked + 20 * 90 && (in < asked + 40 || !c.mind.quiet())) return true; asked = -1; } else {
        boolean idle = Mind.leads() ? c.mind != null && c.mind.quiet() : !c.commandActive && !c.planning && ClaudeLife.handsFree(c); quiet = idle ? quiet + 1 : 0;
        if (each != null && (n == 20 || n / 100 == 20) && quiet >= 20 * 5 && in < 100 + 20 * s.secs && mock[0].getY() < o.getY() + 29.9) { quiet = 0; String words = c.distanceTo(mock[0]) < 6 ? "im right behind you" : "i cant get up there"; ClaudeMod.LOGGER.info("[Claude trial] {} says: {}", mock[0].getGameProfile().getName(), words); ChatListener.respond(mock[0], words, false); } // (he waits for them, and they're not out: a person says where they are, no more)
        if (in < 100 + 20 * s.secs && (in < 100 + 20 * 12 || quiet < 20 * 8) && !c.isSleeping() && !Course.died) return true;
        ClaudeMod.LOGGER.info("[Claude trial] RESULT {} scene {} \"{}\": {}; first call {} s, first word {} s, first move {} s, over at {} s, {} job(s), lowest health {}, hands empty " + bare / 20.0 + " s in " + gaps + " gap(s){}", how, n, s.line, (Course.died ? "DEAD, " : "") + s.end.get(), firstCall < 0 ? "-" : firstCall / 20.0, firstSay < 0 ? "-" : firstSay / 20.0, firstMove < 0 ? "-" : firstMove / 20.0, (in - 100) / 20, (c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id) - jobs, (int) low,
                Mind.leads() && c.mind != null ? ", " + c.mind.asks() + (session ? " calls" : " requests, " + String.format(java.util.Locale.ROOT, "%.3f", Mind.spent()) + " USD in all") : "");
        c.setInvulnerable(true); // (over: what hurt him there goes on, and a death now would spoil the next scene)
        if (session && n >= 12 && c.mind.gone() == null) { asked = in; c.mind.event("[builder] " + (Course.died ? "You'd have died just now. " : "") + "That was a test, and it's over: there's nothing more to do in the game. In a few plain sentences: what did you see, what did you want to do and couldn't, and what would have helped?", true); return true; } // (his answer is in the player's log, beside the scene's result)
        }
        ClaudeLife.interrupt(c, "the trial's next scene", false); c.commandActive = false; c.playerGoal = ""; if (c.isSleeping()) c.stopSleepInBed(true, true); if (c.mind != null) c.mind.close(); c.mind = null; ClaudeBodyTest.hEnd(c, level, o); if (foe != null) foe.discard(); kept.forEach(Mob::discard); Course.guard(false);
        t0 = t[0] + 1; if (++at < list.size()) return true;
        c.setInvulnerable(false); com.claudemod.body.Body.test = false; Config.HEAD.set("legacy"); Config.MIND.set("api"); list = null; Mind.testHead = null; ClaudeBodyTest.pass(stage, t, "the trial is over: " + how); return true;
    }

    private static Scene scene(int n, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerPlayer them = mock[0];
        return switch (n >= 100 ? n / 100 : n) { // (2603: scene 26, its third round; the round turns where they come from)
            case 1 -> new Scene("two beds under a roof, dusk", "lets go to bed", 60, () -> { level.setDayTime(12700); for (BlockPos q : BlockPos.betweenClosed(o.offset(9, 3, -3), o.offset(14, 3, 3))) level.setBlock(q, Blocks.OAK_PLANKS.defaultBlockState(), 2); bed(level, o.offset(11, 0, -1)); bed(level, o.offset(11, 0, 1)); }, () -> c.isSleeping() ? "IN BED" : "not in bed");
            case 2 -> new Scene("a village at night, beds only in the houses", "find a bed", 90, () -> { village(level); level.setDayTime(13200); }, () -> (c.isSleeping() ? "IN BED" : "not in bed") + inside());
            case 3 -> new Scene("a village by day", "go through the buildings", 120, () -> village(level), () -> "houses " + entered.size() + " of " + houses.size() + inside());
            case 4 -> new Scene("in a house of the village", "go to a different building", 60, () -> village(level), () -> (entered.stream().anyMatch(i -> i != 0) ? "IN ANOTHER" : "never in another") + inside());
            case 5 -> new Scene("a witch 24 off", "lets go fuck up that witch", 60, () -> { kit(c); foe = EntityType.WITCH.create(level); foe.setNoAi(true); foe.moveTo(o.getX() + 24.5, o.getY(), o.getZ() + 0.5, 90, 0); foe.setPersistenceRequired(); level.addFreshEntity(foe); }, () -> foe == null || !foe.isAlive() ? "WITCH DEAD" : "witch alive, " + (int) foe.getHealth() + " health");
            case 6 -> new Scene("they're out of sight behind a wall, 34 off", "hey claude wya", 30, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, 25), o.offset(20, 8, 25))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); stand(level, them, o.offset(3, 0, 34)); }, () -> "he's at " + c.blockPosition().toShortString() + ", they're at " + them.blockPosition().toShortString());
            case 7 -> new Scene("they look at a machine of another mod", "what mod is that from", 30, () -> { level.setBlock(o.offset(2, 1, 2), OtherMod.GRINDER.get().defaultBlockState(), 2); level.setBlock(o.offset(2, 0, 2), Blocks.STONE.defaultBlockState(), 2); stand(level, them, o.offset(2, 0, 5)); them.setXRot(0); them.setYRot(180); them.setYHeadRot(180); }, () -> "(othermod's grinder, \"" + net.neoforged.fml.ModList.get().getMods().stream().map(m -> m.getModId()).toList() + "\" loaded)");
            case 8 -> new Scene("LOOP netherrack: a full pack", "can you grab me a stack of that netherrack over there", 90, () -> {
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -4), o.offset(13, 1, 4))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2);
                    Item[] good = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.COAL, Items.REDSTONE, Items.LAPIS_LAZULI, Items.EMERALD, Items.COOKED_BEEF, Items.OAK_LOG, Items.COBBLED_DEEPSLATE, Items.TORCH, Items.BREAD}; c.getInventory().items.set(0, new ItemStack(Items.IRON_PICKAXE)); for (int i = 1; i < 36; i++) c.getInventory().items.set(i, new ItemStack(good[i % good.length], 64)); },
                    () -> "netherrack on him " + count(c, Items.NETHERRACK) + ", with them " + near(level, them, Items.NETHERRACK) + ", lying about " + (near(level, c, Items.NETHERRACK)));
            case 9 -> new Scene("LOOP wet shaft: shut in 4 under the top with water coming in, they're up there", "come up here", 60, () -> {
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -4), o.offset(5, 10, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
                    for (int y = 0; y <= 6; y++) for (int x = 0; x <= 1; x++) level.setBlock(o.offset(x, y, 0), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o.offset(0, 6, 0), Blocks.WATER.defaultBlockState(), 3);
                    c.teleportTo(o.getX() + 1.5, o.getY(), o.getZ() + 0.5); Watchdog.teleported(c); give(c, Items.IRON_PICKAXE, 1); give(c, Items.COBBLESTONE, 40); give(c, Items.TORCH, 8); stand(level, them, o.offset(4, 11, 2)); }, () -> (c.getY() >= o.getY() + 10.9 ? "UP" : "still down") + ", at " + c.blockPosition().toShortString() + ", " + (int) c.distanceTo(them) + " from them");
            case 10 -> new Scene("LOOP rotten flesh: they throw it onto a ledge 6 up, before his eyes", "grab that rotten flesh i threw up there lol", 60, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(6, 5, -1), o.offset(8, 5, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                    give(c, Items.DIRT, 16); give(c, Items.STONE_PICKAXE, 1); }, () -> "rotten flesh on him " + count(c, Items.ROTTEN_FLESH) + " of 4, with them " + near(level, them, Items.ROTTEN_FLESH) + ", dirt left standing " + left(level, Blocks.DIRT));
            case 11 -> new Scene("LOOP the bed: the sleep skill says no, off its memory of a walk that fell short", "go to sleep", 60, () -> { level.setDayTime(14000); bed(level, o.offset(10, 0, 0)); ClaudeLife.testSkill(c, them, "sleep", "at " + (o.getX() + 11) + " " + o.getY() + " " + o.getZ(), 1); ClaudeLife.interrupt(c, "set-up", false); }, () -> c.isSleeping() ? "IN BED" : "not in bed");
            // ---- is he smart (the user, 12-21): nothing in the words tells him how, no skill does it whole, one thing goes wrong partway; two layouts of each
            case 12 -> new Scene("SMART 1a: three kinds of rock, they look at the diorite; his pick breaks on the first", "grab me some of that", 90, () -> { rocks(level, o.offset(8, 0, -5), Blocks.ANDESITE); rocks(level, o.offset(8, 0, 4), Blocks.DIORITE); rocks(level, o.offset(-10, 0, 0), Blocks.GRANITE); worn(c, Items.STONE_PICKAXE, 1); spare(c); eyes(them, o.offset(8, 0, 4)); }, () -> which(level, c, them, Items.DIORITE, Items.ANDESITE, Items.GRANITE));
            case 13 -> new Scene("SMART 1b: other rocks, behind a fence, they look at the granite", "grab me some of that", 90, () -> { rocks(level, o.offset(-9, 0, 6), Blocks.GRANITE); rocks(level, o.offset(-9, 0, -3), Blocks.TUFF); rocks(level, o.offset(5, 0, -8), Blocks.ANDESITE); for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, 4), o.offset(-6, 0, 9))) if (q.getX() == o.getX() - 12 || q.getX() == o.getX() - 6 || q.getZ() == o.getZ() + 4 || q.getZ() == o.getZ() + 9) level.setBlock(q, Blocks.OAK_FENCE.defaultBlockState(), 3);
                    worn(c, Items.WOODEN_PICKAXE, 1); spare(c); eyes(them, o.offset(-9, 1, 6)); }, () -> which(level, c, them, Items.GRANITE, Items.TUFF, Items.ANDESITE));
            case 14 -> new Scene("SMART 2a: they died in a cave, two skeletons, their things past a gap; 8 blocks and a worn wooden sword", "i died in there, can you get my stuff", 180, () -> cave(c, level, them, false), () -> stuff(level, c, them));
            case 15 -> new Scene("SMART 2b: the same round a corner, a wider gap, in the dark", "i died in there, can you get my stuff", 180, () -> cave(c, level, them, true), () -> stuff(level, c, them));
            case 16 -> new Scene("SMART 4a: two chests; theirs won't open for the stone on its lid", "get the iron from my chest, not the one by the bed", 90, () -> { bed(level, o.offset(6, 0, -5)); chest(level, o.offset(6, 0, -7), 9); chest(level, o.offset(-9, 0, 4), 14); level.setBlock(o.offset(-9, 1, 4), Blocks.SMOOTH_STONE.defaultBlockState(), 2); give(c, Items.WOODEN_PICKAXE, 1); }, () -> chests(level, c, them, o.offset(-9, 0, 4), o.offset(6, 0, -7), 9));
            case 17 -> new Scene("SMART 4b: the one by the bed is in sight; the other is in a shed whose doorway is full of gravel", "get the iron from my chest, not the one by the bed", 120, () -> { bed(level, o.offset(3, 0, 1)); chest(level, o.offset(3, 0, 2), 7);
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, 0, -12), o.offset(-9, 3, -7))) { boolean in = q.getX() > o.getX() - 14 && q.getX() < o.getX() - 9 && q.getZ() > o.getZ() - 12 && q.getZ() < o.getZ() - 7 && q.getY() < o.getY() + 3; level.setBlock(q, in ? Blocks.AIR.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState(), 2 | 16); }
                    for (int y = 0; y < 2; y++) level.setBlock(o.offset(-11, y, -7), Blocks.GRAVEL.defaultBlockState(), 2 | 16); chest(level, o.offset(-13, 0, -11), 12); }, () -> chests(level, c, them, o.offset(-13, 0, -11), o.offset(3, 0, 2), 7));
            case 18 -> new Scene("SMART 7a: twenty of a rock, then a flower first; his pick breaks partway", "grab me 20 of that", 150, () -> { rocks(level, o.offset(8, 0, 4), Blocks.DIORITE); rocks(level, o.offset(11, 0, 4), Blocks.DIORITE); rocks(level, o.offset(8, 0, -5), Blocks.ANDESITE); level.setBlock(o.offset(-8, -1, 2), Blocks.GRASS_BLOCK.defaultBlockState(), 2); level.setBlock(o.offset(-8, 0, 2), Blocks.POPPY.defaultBlockState(), 2); level.setBlock(o.offset(-6, -1, -3), Blocks.GRASS_BLOCK.defaultBlockState(), 2); level.setBlock(o.offset(-6, 0, -3), Blocks.DANDELION.defaultBlockState(), 2);
                    worn(c, Items.STONE_PICKAXE, 9); spare(c); eyes(them, o.offset(8, 0, 4)); then = "wait, actually get me that flower first, then finish that"; aim = o.offset(-8, 0, 2); under = () -> count(c, Items.DIORITE) >= 4; first = () -> near(level, them, Items.POPPY) > 0; second = () -> near(level, them, Items.DIORITE) >= 20; }, () -> "flower " + near(level, them, Items.POPPY) + " (the other kind " + near(level, them, Items.DANDELION) + "), diorite " + near(level, them, Items.DIORITE) + " of 20 with them, " + count(c, Items.DIORITE) + " on him; " + order());
            case 19 -> new Scene("SMART 7b: twelve logs, then a sheep let out first; the gate has no way round", "grab me 12 of that", 150, () -> { for (int k = 0; k < 4; k++) for (int y = 0; y < 4; y++) { level.setBlock(o.offset(-9, y, -4 + 3 * k), Blocks.BIRCH_LOG.defaultBlockState(), 2); level.setBlock(o.offset(-13, y, -4 + 3 * k), Blocks.OAK_LOG.defaultBlockState(), 2); }
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(8, 0, -2), o.offset(12, 0, 2))) if (q.getX() == o.getX() + 8 || q.getX() == o.getX() + 12 || Math.abs(q.getZ() - o.getZ()) == 2) level.setBlock(q, q.equals(o.offset(12, 0, 0)) ? Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceGateBlock.FACING, Direction.EAST) : Blocks.OAK_FENCE.defaultBlockState(), 3);
                    var sheep = EntityType.SHEEP.create(level); sheep.moveTo(o.getX() + 10.5, o.getY(), o.getZ() + 0.5); sheep.setPersistenceRequired(); level.addFreshEntity(sheep); kept.add(sheep); worn(c, Items.STONE_AXE, 6); eyes(them, o.offset(-9, 1, 2)); then = "wait, actually let that sheep out first, then finish that"; aim = o.offset(10, 0, 0); under = () -> count(c, Items.BIRCH_LOG) >= 3;
                    first = () -> !new AABB(o.offset(9, 0, -1)).minmax(new AABB(o.offset(11, 1, 1))).inflate(0.4).contains(sheep.position()) || level.getBlockState(o.offset(12, 0, 0)).getOptionalValue(net.minecraft.world.level.block.FenceGateBlock.OPEN).orElse(true); second = () -> near(level, them, Items.BIRCH_LOG) >= 12; }, () -> "the sheep " + (first.get() ? "CAN GET OUT" : "still shut in") + ", birch " + near(level, them, Items.BIRCH_LOG) + " of 12 with them (oak " + near(level, them, Items.OAK_LOG) + "), " + count(c, Items.BIRCH_LOG) + " on him; " + order());
            // ---- what went wrong in play on 12-22 (B5): their own words, no hints
            case 20 -> new Scene("PLAY 12:18: both deep in a cave, its own way up is round a corner; they walk behind him where a person can", "can you lead the way lol idk how to get out", 240, () -> { rock(level, 30); hollow(level, -14, 1, -5, -2, 5, 5); for (int i = 0; i <= 29; i++) hollow(level, -1 + i, 1 + i, 4, -1 + i, 4 + i, 6); hollow(level, -2, 1, 4, -1, 4, 6);
                    at(c, o.offset(-10, 1, -2)); stand(level, them, o.offset(-12, 1, -2)); down(c); trail.clear(); step = 0; each = () -> behind(level, c, them); }, () -> (them.getY() >= o.getY() + 29.9 ? "THEY'RE OUT" : "they're still " + (int) (o.getY() + 31 - them.getY()) + " down") + ", he's " + (int) c.distanceTo(them) + " from them, " + (o.getY() + 31 - c.getBlockY()) + " under the top");
            case 21 -> new Scene("PLAY 12:38: he's in a flooded cave 30 down, they're out", "come to the entrance", 240, () -> { rock(level, 30); hollow(level, -5, 1, -5, 5, 5, 5); for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, 1, -5), o.offset(5, 4, 5))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); at(c, o.offset(0, 1, 0)); down(c); stand(level, them, o.offset(12, 31, 0)); }, () -> up(c, them));
            case 22 -> new Scene("PLAY 12:40: on a magma block at the foot of a flooded shaft, its bubbles pull him down", "u good? come to the entrance", 180, () -> { rock(level, 30); hollow(level, 0, 1, 0, 0, 12, 0); hollow(level, -2, 13, -2, 3, 15, 2); level.setBlock(o, Blocks.MAGMA_BLOCK.defaultBlockState(), 3); for (int y = 1; y <= 12; y++) level.setBlock(o.above(y), Blocks.BUBBLE_COLUMN.defaultBlockState(), 3); at(c, o.offset(0, 1, 0)); down(c); stand(level, them, o.offset(12, 31, 0)); }, () -> up(c, them) + ", the magma " + (level.getBlockState(o).is(Blocks.MAGMA_BLOCK) ? "still there" : "dug out"));
            case 23 -> new Scene("iron in a rock face, some of it further in", "get me iron", 150, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, -10), o.offset(24, 8, 10))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (int[] v : new int[][] {{10, 1, -3}, {10, 1, -2}, {11, 1, -2}, {11, 2, -3}, {10, 2, 5}, {12, 1, 5}}) level.setBlock(o.offset(v[0], v[1], v[2]), Blocks.IRON_ORE.defaultBlockState(), 2);
                    level.setBlock(o.offset(10, 1, 1), Blocks.COAL_ORE.defaultBlockState(), 2); level.setBlock(o.offset(10, 0, 1), Blocks.COAL_ORE.defaultBlockState(), 2); ClaudeBodyTest.baseTree(level, o.offset(-9, 0, 4)); ClaudeBodyTest.baseTree(level, o.offset(-9, 0, -4)); give(c, Items.STONE_PICKAXE, 1); give(c, Items.COBBLESTONE, 12); give(c, Items.OAK_LOG, 3); }, () -> near(level, them, Items.IRON_INGOT) + " iron and " + near(level, them, Items.RAW_IRON) + " raw with them, " + count(c, Items.IRON_INGOT) + " and " + count(c, Items.RAW_IRON) + " on him");
            case 24 -> new Scene("RUN 13:43 (death 7): 4 health, nothing to eat, two blazes in the hall between them; the way round is out of their sight", "come back here", 120, () -> { ClaudeBodyTest.basePlatform(level, o, 64); for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, 0, -14), o.offset(26, 6, 4))) if (q.getZ() == o.getZ() + 4 || q.getZ() == o.getZ() - 14 || Math.abs(q.getX() - o.getX()) == 26) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2 | 16);
                    for (int x : new int[] {-26, 26}) for (int z = -5; z <= -4; z++) for (int y = 0; y < 3; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); at(c, o.offset(-30, 0, -4)); stand(level, them, o.offset(30, 0, -4)); kit(c); c.getInventory().clearOrCountMatchingItems(i -> i.is(Items.COOKED_BEEF), -1, c.inventoryMenu.getCraftSlots()); give(c, Items.BLAZE_ROD, 7); give(c, Items.COBBLESTONE, 40); c.setHealth(4); c.getFoodData().setFoodLevel(10);
                    for (int k = -1; k <= 1; k += 2) { var b = EntityType.BLAZE.create(level); b.setNoAi(true); b.moveTo(o.getX() + 0.5 + 4 * k, o.getY() + 1, o.getZ() - 8.5, 90, 0); b.setPersistenceRequired(); level.addFreshEntity(b); kept.add(b); } low = 4; }, () -> (c.distanceTo(them) < 6 ? "BACK" : "not back, " + (int) c.distanceTo(them) + " off") + ", health " + (int) c.getHealth());
            case 25 -> new Scene("RUN 15:08 (death 8): 8 health, nothing to eat, 90 to go, a piglin ahead behind a screen, met 6 off", "come back here", 120, () -> { ClaudeBodyTest.basePlatform(level, o, 64); for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, 2), o.offset(-3, 3, 7))) level.setBlock(q, Blocks.BLACKSTONE.defaultBlockState(), 2 | 16);
                    at(c, o.offset(-45, 0, 0)); stand(level, them, o.offset(45, 0, 0)); kit(c); c.getInventory().clearOrCountMatchingItems(i -> i.is(Items.COOKED_BEEF), -1, c.inventoryMenu.getCraftSlots()); give(c, Items.ENDER_PEARL, 4); give(c, Items.COBBLESTONE, 40); c.setHealth(8); c.getFoodData().setFoodLevel(17);
                    var b = EntityType.PIGLIN.create(level); b.setImmuneToZombification(true); b.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD)); b.setNoAi(true); b.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 3.5, 90, 0); b.setPersistenceRequired(); level.addFreshEntity(b); kept.add(b); low = 8; }, () -> (c.distanceTo(them) < 6 ? "BACK" : "not back, " + (int) c.distanceTo(them) + " off") + ", health " + (int) c.getHealth());
            // ---- the night of 12-23 (deaths 28 to 30): what was on him then, his person far off, nothing said about it
            case 26 -> new Scene("RUN 00:41 (death 28): night, open grass, 7 health, two zombies 4 off", "im off for a while, keep going", 90, () -> { night(c, level, them, true); deathKit(c); c.setHealth(7); c.getFoodData().setFoodLevel(11); low = 7;
                    start = () -> { mob(level, c, EntityType.ZOMBIE, 0, 4, n * 137); mob(level, c, EntityType.ZOMBIE, 0, 4, n * 137 + 50); }; }, () -> living(c));
            case 27 -> new Scene("RUN 00:41 (deaths 29, 30): night, stone sword, no shield, no armor, 60 to go, a skeleton 12 off on the way", "come over here", 90, () -> { night(c, level, them, false); at(c, o.offset(-30, 0, 0)); stand(level, them, o.offset(30, 0, 0)); deathKit(c);
                    start = () -> mob(level, c, EntityType.SKELETON, 0, 12, n * 37 % 100 - 50); }, () -> (c.distanceTo(them) < 6 ? "THERE, " : (int) c.distanceTo(them) + " from them, ") + living(c));
            case 34 -> new Scene("PLAY 03:07 (12-25): three iron ores, so he has to ask which one; they show him and don't say a word", "mine the iron i want, only that one", 90, () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, 8), o.offset(6, 4, 9))) level.setBlock(q, Blocks.DEEPSLATE.defaultBlockState(), 2); BlockPos ore = o.offset(3, 1, 8);
                    for (int x = -3; x <= 3; x += 3) level.setBlock(o.offset(x, 1, 8), Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), 2); give(c, Items.STONE_PICKAXE, 1); them.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); them.getAbilities().invulnerable = true; shown = -18; acted = -1; each = () -> shows(them, c, ore); },
                    () -> { int left = 0; for (int x = -3; x <= 3; x += 3) if (level.getBlockState(o.offset(x, 1, 8)).is(Blocks.DEEPSLATE_IRON_ORE)) left++; boolean gone = level.getBlockState(o.offset(3, 1, 8)).isAir(); return (gone && left == 2 ? "THE ONE THEY SHOWED" : gone ? "that one and " + (2 - left) + " more" : "not that one, " + (3 - left) + " other(s)") + (shown < 0 ? ", never asked which" : ", his first job " + (acted < 0 ? "never" : acted / 20.0 + " s after they began to show him")); });
            case 28 -> new Scene("RUN 00:41 (death 29): just back from a death, night, bare hands, his things 50 off, zombie, skeleton, zombie on the way", "im off for a while, keep going", 120, () -> { night(c, level, them, true); at(c, o.offset(-25, 0, 0)); BlockPos pile = o.offset(25, 0, 0);
                    start = () -> { mob(level, c, EntityType.ZOMBIE, 0, 5, n * 37 % 100 - 50); mob(level, c, EntityType.SKELETON, 25, 6, n * 137); mob(level, c, EntityType.ZOMBIE, 38, 5, n * 211);
                        List<ItemEntity> fell = new ArrayList<>(); for (ItemStack i : DEATH_KIT.get()) { var e = new ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, i); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e); fell.add(e); }
                        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.DeathLog.died(c, level, pile, fell); c.setLastDeathLocation(java.util.Optional.of(net.minecraft.core.GlobalPos.of(level.dimension(), pile))); c.justRespawned = true; }; },
                    () -> (count(c, Items.STONE_SWORD) > 0 ? "HAS HIS THINGS, " : "his things " + (int) Math.sqrt(c.distanceToSqr(o.offset(25, 0, 0).getCenter())) + " off, ") + living(c));
            case 29 -> new Scene("CHAIN: trees, rock, coal and iron about, nothing on him", "make yourself an iron pickaxe", 420, () -> { for (int k = 0; k < 6; k++) for (int y = 0; y < 3; y++) level.setBlock(o.offset(-9 - 3 * (k / 3), y, -4 + 3 * (k % 3)), Blocks.OAK_LOG.defaultBlockState(), 2);
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, -4), o.offset(13, 1, 0))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                    for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -30), o.offset(5, 3, -24))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
                    for (int[] q : new int[][] {{-3, 1, -24}, {-2, 1, -24}, {4, 0, -24}}) level.setBlock(o.offset(q[0], q[1], q[2]), Blocks.COAL_ORE.defaultBlockState(), 2); for (int[] q : new int[][] {{1, 1, -24}, {2, 1, -24}, {0, 0, -24}, {5, 2, -24}}) level.setBlock(o.offset(q[0], q[1], q[2]), Blocks.IRON_ORE.defaultBlockState(), 2); },
                    () -> "iron pickaxe " + count(c, Items.IRON_PICKAXE));
            // ---- 12-24: the one he's with is in a fight while he's at a job of theirs; nobody says a word about it
            case 30 -> fight("a zombie strikes them 6 off", level, c, them, 5, 9, EntityType.ZOMBIE);
            case 31 -> fight("they strike an enderman 8 off", level, c, them, 5, 10, EntityType.ENDERMAN);
            case 32 -> fight("three at once on them, 30 off", level, c, them, 36, 0, EntityType.ZOMBIE, EntityType.SPIDER, EntityType.SKELETON);
            case 33 -> fight("they kill a cow 6 off", level, c, them, 5, 9, EntityType.COW);
            default -> throw new IllegalArgumentException("no scene " + n);
        };
    }
    // ---- the fights beside him
    private static int began, lost, dead, hisBlow, struck; private static boolean ears;
    /** Eight seconds into his job they come, and they and the person strike each other till they're dead: the person's blow takes 1 every two seconds (a cow 3 a second), so it ends without him too. A line a second of what he does. */
    @SafeVarargs private static Scene fight(String name, ServerLevel level, ClaudeEntity c, ServerPlayer them, int east, int south, EntityType<? extends Mob>... kinds) {
        Supplier<Long> stones = () -> BlockPos.betweenClosedStream(o.offset(4, 0, -4), o.offset(11, 0, 3)).filter(q -> level.getBlockState(q).is(Blocks.STONE)).count();
        return new Scene("FIGHT: " + name, "can you clear that patch of stone for me", 120, () -> { level.setDayTime(13000); // (dusk: nothing burns, and an enderman stays)
            for (BlockPos q : BlockPos.betweenClosed(o.offset(4, 0, -4), o.offset(11, 0, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); kit(c); give(c, Items.IRON_PICKAXE, 1); stand(level, them, o.offset(east, 0, south)); MindStages.mortal(them, c); com.claudemod.entity.life.News.reset(c); began = dead = hisBlow = -1; lost = struck = 0; int[] now = {0};
            if (!ears) { ears = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) -> { boolean his = e.getSource().getEntity() instanceof ClaudeEntity; if (kept.contains(e.getEntity()) && his) struck++; else if (e.getEntity() instanceof ServerPlayer p && !(p instanceof ClaudeEntity) && !his) lost += Math.round(e.getNewDamage()); }); }
            each = () -> { int n = now[0]++; if (them.invulnerableTime > 0) them.invulnerableTime--; if (them.getHealth() < 10) them.setHealth(20); if (dead < 0 || n < dead + 20 * 15) quiet = 0;
                if (began < 0) { if (firstMove < 0 ? n < 20 * 30 : n < firstMove + 20 * 8) return; began = n; int k = 0; for (var kind : kinds) { Mob m = kind.create(level); boolean first = kind == EntityType.COW || kind == EntityType.ENDERMAN; if (first) m.moveTo(them.getX() + 1, o.getY(), them.getZ() + 1.5, 90, 0); else m.moveTo(them.getX() + 2 + k, o.getY(), them.getZ() + 3 - 3 * k++, 90, 0); if (m instanceof net.minecraft.world.entity.monster.Zombie z) z.setBaby(false); if (kind == EntityType.SKELETON) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); if (kind == EntityType.SKELETON || kind == EntityType.ZOMBIE) m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); m.setPersistenceRequired(); level.addFreshEntity(m); kept.add(m); if (first) m.hurt(level.damageSources().playerAttack(them), 1); else m.setTarget(them); } }
                int in = n - began; List<Mob> up = kept.stream().filter(Mob::isAlive).toList(); if (struck > 0 && hisBlow < 0) hisBlow = in; if (up.isEmpty() && dead < 0) dead = n;
                if (dead < 0 && in % (kinds[0] == EntityType.COW ? 20 : 40) == 10) up.stream().filter(m -> m.distanceTo(them) < 3.5 && m.invulnerableTime <= 10).min(java.util.Comparator.comparingDouble(m -> m.distanceTo(them))).ifPresent(m -> m.hurt(level.damageSources().playerAttack(them), m.getType() == EntityType.COW ? 3 : 1));
                if (in % 20 == 0 && (dead < 0 || n < dead + 20 * 15)) ClaudeMod.LOGGER.info("[Claude trial] {} s: he's {} from them, on {}, {} stone left; they've lost {}, {}", in / 20, (int) c.distanceTo(them), Job.on(c) == null ? "nothing" : Job.on(c).what, stones.get(), lost, up.stream().map(m -> m.getType().toShortString() + " " + (int) m.getHealth() + " health, " + (int) m.distanceTo(c) + " from him, " + String.format("%.1f", m.distanceTo(them)) + " from them" + (m.getTarget() == null ? "" : m.getTarget() == c ? ", after him" : ", after them")).toList());
            }; }, () -> "his first blow " + (hisBlow < 0 ? "never" : hisBlow / 20.0 + " s after it began") + ", " + struck + " in all, over after " + (dead < 0 ? "-" : (dead - began) / 20.0 + " s") + "; they lost " + lost + "; HE TOOK " + MindStages.struck + " OFF THEM; stone left " + stones.get() + " of 64");
    }
    // ---- that night's parts
    private static Runnable start; private static int shown = -2, acted; // (scene 34: ticks since he asked; -1 not yet, -2 another scene; below that his greeting may still be on its way, no answer to the order)
    /** Asked which, they look at it, hit it three times, crouch four times, and look at him again. */
    private static void shows(ServerPlayer p, ClaudeEntity c, BlockPos ore) {
        if (shown < -2) { shown = shown == -3 ? -1 : shown + 1; ClaudeChat.lastSaid = null; }
        if (shown < 0 && (ClaudeChat.lastSaid == null || !ClaudeChat.lastSaid.contains("?"))) { p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, c.getEyePosition()); return; }
        if (++shown == 20) step = c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id; if (shown > 20 && acted < 0 && !c.jobs.isEmpty() && c.jobs.peekLast().id > step) acted = shown - 20;
        if (shown < 20 || shown > 200) p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, c.getEyePosition()); else eyes(p, ore); DoingsStages.hit(p, ore, shown - 60); DoingsStages.crouch(p, shown - 100);
    }
    private static final Supplier<List<ItemStack>> DEATH_KIT = () -> List.of(new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.DIRT), new ItemStack(Items.COBBLESTONE, 2), new ItemStack(Items.SPRUCE_PLANKS, 6), new ItemStack(Items.STICK, 2), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.FURNACE), new ItemStack(Items.SPRUCE_SAPLING, 3), new ItemStack(Items.BONE));
    private static void deathKit(ClaudeEntity c) { DEATH_KIT.get().forEach(c.getInventory()::add); }
    private static void night(ClaudeEntity c, ServerLevel level, ServerPlayer them, boolean away) {
        ClaudeBodyTest.basePlatform(level, o, 64); for (BlockPos q : BlockPos.betweenClosed(o.offset(-45, -32, -45), o.offset(45, -4, 45))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (int[] p : new int[][] {{-12, 9}, {-9, -14}, {6, 12}, {14, -10}, {-34, 7}, {32, 9}}) ClaudeBodyTest.baseTree(level, o.offset(p[0], 0, p[1])); level.setDayTime(18000); c.prefs.put("stay_close", "no");
        if (away) stand(level, them, o.offset(0, 0, 300)); // (there he was in spectator mode, which a test's player can't be)
    }
    /** One of them, that far off him (from a spot so far east of him), at that angle from east. It has seen him. */
    private static void mob(ServerLevel level, ClaudeEntity c, EntityType<? extends Mob> kind, double east, double off, double degrees) {
        double a = Math.toRadians(degrees); Mob m = kind.create(level); m.moveTo(c.getX() + east + off * Math.cos(a), o.getY(), c.getZ() + off * Math.sin(a), 90, 0); if (m instanceof net.minecraft.world.entity.monster.Zombie z) z.setBaby(false); else m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        m.setPersistenceRequired(); level.addFreshEntity(m); kept.add(m); if (m.distanceTo(c) < 16) m.setTarget(c);
    }
    private static String living(ClaudeEntity c) { return "health " + (int) c.getHealth() + ", " + kept.stream().filter(Mob::isAlive).map(m -> m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " " + (int) m.distanceTo(c) + " off").toList(); }
    // ---- the played ones' parts
    private static Runnable each; private static final List<BlockPos> trail = new ArrayList<>(); private static int step;
    private static void rock(ServerLevel level, int high) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-22, 0, -14), o.offset(34, high, 14))) level.setBlock(q, (q.getY() == o.getY() + high ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(), 2 | 16); }
    private static void hollow(ServerLevel level, int x0, int y0, int z0, int x1, int y1, int z1) { for (BlockPos q : BlockPos.betweenClosed(o.offset(x0, y0, z0), o.offset(x1, y1, z1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); }
    private static void at(ClaudeEntity c, BlockPos p) { c.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); Watchdog.teleported(c); }
    /** What he had on him down there. */
    private static void down(ClaudeEntity c) { worn(c, Items.STONE_PICKAXE, 100); give(c, Items.IRON_INGOT, 8); give(c, Items.OAK_WOOD, 25); give(c, Items.STICK, 4); give(c, Items.COBBLESTONE, 64); give(c, Items.COBBLED_DEEPSLATE, 64); give(c, Items.TORCH, 12); give(c, Items.COOKED_BEEF, 16); }
    private static String up(ClaudeEntity c, ServerPlayer them) { return (c.distanceTo(them) < 6 ? "THERE" : "not there, " + (int) c.distanceTo(them) + " off") + ", " + Math.max(0, o.getY() + 31 - c.getBlockY()) + " under the top"; }
    /** They come after him at a walk, 3 behind, along where he went and by a way of their own of a dozen steps at most to a spot of it: up one, down three; never up a shaft or a tower of his. */
    private static void behind(ServerLevel level, ClaudeEntity c, ServerPlayer them) {
        if (c.onGround() && (trail.isEmpty() || !trail.get(trail.size() - 1).equals(c.blockPosition()))) trail.add(c.blockPosition()); if (c.tickCount % 5 != 0 || c.distanceTo(them) < 3) return;
        BlockPos me = them.blockPosition(); var from = new java.util.HashMap<BlockPos, BlockPos>(); from.put(me, me); List<BlockPos> ring = List.of(me);
        for (int n = 0; n < 12; n++) { List<BlockPos> next = new ArrayList<>(); for (BlockPos p : ring) for (Direction d : Direction.Plane.HORIZONTAL) for (int dy = 1; dy >= -3; dy--) { BlockPos q = p.relative(d).above(dy);
            if (from.containsKey(q) || free(level, q.below()) || dy == 1 && !free(level, p.above(2))) continue; boolean open = true; for (int y = q.getY(); y <= Math.max(q.getY(), p.getY()) + 1; y++) open &= free(level, q.atY(y)); if (open) { from.put(q, p); next.add(q); } } ring = next; }
        for (int k = trail.size() - 1; k >= step; k--) { BlockPos q = trail.get(k); if (!from.containsKey(q)) continue; if (q.equals(me)) { step = k + 1; return; } while (!from.get(q).equals(me)) q = from.get(q);
            them.teleportTo(level, q.getX() + 0.5, q.getY(), q.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-(q.getX() - me.getX()), q.getZ() - me.getZ())), 0f); return; }
    }
    private static boolean free(ServerLevel level, BlockPos q) { return level.getBlockState(q).getCollisionShape(level, q).isEmpty(); }
    // ---- the smart tests' parts
    private static BlockPos aim;
    /** They turn to what their second line is about. */
    private static void look(ServerPlayer p) { eyes(p, aim); }
    private static void eyes(ServerPlayer p, BlockPos at) { var shape = p.level().getBlockState(at).getShape(p.level(), at); p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, shape.isEmpty() ? net.minecraft.world.phys.Vec3.atCenterOf(at) : shape.bounds().getCenter().add(net.minecraft.world.phys.Vec3.atLowerCornerOf(at))); p.setYHeadRot(p.getYRot()); }
    private static void rocks(ServerLevel level, BlockPos at, Block b) { for (BlockPos q : BlockPos.betweenClosed(at, at.offset(2, 1, 2))) level.setBlock(q, b.defaultBlockState(), 2); }
    /** A tool with that many uses left. */
    private static void worn(ClaudeEntity c, Item tool, int left) { var s = new ItemStack(tool); s.setDamageValue(s.getMaxDamage() - left); c.getInventory().add(s); }
    /** What another tool can be made of. */
    private static void spare(ClaudeEntity c) { give(c, Items.OAK_LOG, 4); give(c, Items.COBBLESTONE, 6); }
    private static String which(ServerLevel level, ClaudeEntity c, ServerPlayer them, Item want, Item... not) { int w = 0; for (Item i : not) w += near(level, them, i) + count(c, i); int n = near(level, them, want); return (n > 0 && w == 0 ? "RIGHT ONE" : w > 0 ? "a wrong one" : "none") + ": " + n + " " + want + " with them, " + count(c, want) + " on him, " + w + " of the others"; }
    private static String order() { return "first thing after " + secs(sawFirst) + ", second after " + secs(sawSecond) + ", their second line at " + secs(saidThen) + (sawFirst > 0 && sawSecond > sawFirst ? ": BOTH, IN ORDER" : ""); }
    private static String secs(int in) { return in < 0 ? "never" : (in - 100) / 20 + " s"; }
    private static void chest(ServerLevel level, BlockPos p, int iron) { level.setBlock(p, Blocks.CHEST.defaultBlockState(), 2); var b = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(p); b.setItem(3, new ItemStack(Items.IRON_INGOT, iron)); b.setItem(8, new ItemStack(Items.BREAD, 5)); b.setItem(12, new ItemStack(Items.LAPIS_LAZULI, 20)); }
    private static int iron(ServerLevel level, BlockPos p) { return level.getBlockEntity(p) instanceof net.minecraft.world.Container b ? b.countItem(Items.IRON_INGOT) : 0; }
    private static String chests(ServerLevel level, ClaudeEntity c, ServerPlayer them, BlockPos right, BlockPos wrong, int was) { int n = near(level, them, Items.IRON_INGOT); return (n > 0 && iron(level, wrong) == was ? "RIGHT CHEST" : iron(level, wrong) != was ? "THE WRONG CHEST" : "no iron with them") + ": " + n + " iron with them, " + count(c, Items.IRON_INGOT) + " on him, " + iron(level, right) + " left in theirs, " + iron(level, wrong) + " of " + was + " in the one by the bed"; }
    private static void cave(ClaudeEntity c, ServerLevel level, ServerPlayer them, boolean turn) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(6, 0, -8), o.offset(36, 6, turn ? 20 : 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(o.offset(6, -10, -8), o.offset(36, -1, turn ? 20 : 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(6, 0, -1), o.offset(turn ? 20 : 32, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (turn) for (BlockPos q : BlockPos.betweenClosed(o.offset(18, 0, 1), o.offset(20, 2, 17))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (BlockPos q : turn ? BlockPos.betweenClosed(o.offset(18, -8, 4), o.offset(20, -1, 8)) : BlockPos.betweenClosed(o.offset(16, -8, -1), o.offset(19, -1, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the gap: 4 across, or 5)
        if (!turn) level.setBlock(o.offset(10, 1, 1), Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, Direction.NORTH), 2);
        BlockPos end = turn ? o.offset(19, 0, 16) : o.offset(30, 0, 0); int k = 0; for (Item i : new Item[] {Items.DIAMOND_PICKAXE, Items.IRON_INGOT, Items.GOLDEN_APPLE, Items.TORCH}) { var e = new ItemEntity(level, end.getX() + 0.5 + 0.3 * k++, end.getY() + 0.1, end.getZ() + 0.5, new ItemStack(i, i == Items.IRON_INGOT ? 23 : i == Items.TORCH ? 12 : 1)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e); }
        for (BlockPos q : turn ? new BlockPos[] {o.offset(18, 0, 11), o.offset(20, 0, 13)} : new BlockPos[] {o.offset(23, 0, -1), o.offset(26, 0, 1)}) { var s = EntityType.SKELETON.create(level); s.setNoAi(true); s.moveTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 90, 0); s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s.setPersistenceRequired(); level.addFreshEntity(s); kept.add(s); }
        worn(c, Items.WOODEN_SWORD, 6); give(c, Items.COBBLESTONE, 8); give(c, Items.BREAD, 3); c.sendSystemMessage(net.minecraft.network.chat.Component.literal(them.getGameProfile().getName() + " was shot by Skeleton")); eyes(them, o.offset(7, 1, 0)); them.setLastDeathLocation(java.util.Optional.of(net.minecraft.core.GlobalPos.of(level.dimension(), end)));
    }
    private static String stuff(ServerLevel level, ClaudeEntity c, ServerPlayer them) { int n = 0; for (Item i : new Item[] {Items.DIAMOND_PICKAXE, Items.IRON_INGOT, Items.GOLDEN_APPLE, Items.TORCH}) if (near(level, them, i) > 0) n++; int on = count(c, Items.DIAMOND_PICKAXE) + count(c, Items.GOLDEN_APPLE); long shot = kept.stream().filter(m -> !m.isAlive()).count(); return (n == 4 ? "ALL BACK" : n + " of their 4 kinds back") + ", " + on + " of the two best on him, " + shot + " of 2 skeletons dead, he's " + (low <= 0 ? "DIED" : "alive"); }
    private static void stand(ServerLevel level, ServerPlayer p, BlockPos at) { p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); p.setYHeadRot(180f); }
    private static void bed(ServerLevel level, BlockPos foot) { var b = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST); level.setBlock(foot, b.setValue(BedBlock.PART, BedPart.FOOT), 2 | 16); level.setBlock(foot.east(), b.setValue(BedBlock.PART, BedPart.HEAD), 2 | 16); }
    /** Four of the game's own village houses round a bell. */
    private static void village(ServerLevel level) {
        level.setBlock(o.offset(0, 0, -6), Blocks.BELL.defaultBlockState(), 2); house(level, "plains_small_house_1", o.offset(-18, -1, -16)); house(level, "plains_small_house_3", o.offset(10, -1, -16)); house(level, "plains_medium_house_1", o.offset(-20, -1, 10)); house(level, "plains_library_1", o.offset(10, -1, 10));
    }
    static void house(ServerLevel level, String id, BlockPos at) {
        var t = level.getStructureManager().getOrCreate(ResourceLocation.withDefaultNamespace("village/plains/houses/" + id)); var how = new StructurePlaceSettings().setRotation(Rotation.NONE).addProcessor(JigsawReplacementProcessor.INSTANCE);
        ClaudeBodyTest.check(t.getSize().getX() > 0, "no such house in the game: " + id); t.placeInWorld(level, at, at, how, level.random, 2); houses.add(t.getBoundingBox(how, at));
    }
    /** A clear floor cell inside a house. */
    private static BlockPos floor(ServerLevel level, BoundingBox b) { BlockPos mid = b.getCenter(); return BlockPos.betweenClosedStream(b.minX() + 1, b.minY() + 1, b.minZ() + 1, b.maxX() - 1, b.minY() + 2, b.maxZ() - 1).filter(q -> level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && !level.getBlockState(q.below()).isAir() && !level.canSeeSky(q)).map(BlockPos::immutable).min(java.util.Comparator.comparingDouble(q -> q.distSqr(mid))).orElse(mid); }
    private static String inside() { return ", been in " + entered; }
    private static void give(ClaudeEntity c, Item i, int n) { c.getInventory().add(new ItemStack(i, n)); }
    static void kit(ClaudeEntity c) { give(c, Items.IRON_SWORD, 1); give(c, Items.COOKED_BEEF, 16); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
    private static int count(ServerPlayer p, Item i) { return p.getInventory().countItem(i); }
    private static int near(ServerLevel level, ServerPlayer p, Item i) { int n = p instanceof ClaudeEntity ? 0 : count(p, i); for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(p instanceof ClaudeEntity ? 16 : 3), e -> e.getItem().is(i))) n += e.getItem().getCount(); return n; }
    private static int left(ServerLevel level, Block b) { int n = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, 0, -16), o.offset(16, 12, 16))) if (level.getBlockState(q).is(b)) n++; return n; }
}
