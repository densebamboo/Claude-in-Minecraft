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
 * -Dclaude.mindTrial=legacy or model:effort, -Dclaude.mindScenes=1,2,... (all when left out). It runs in the practice copy's game, whose own settings hold
 * the key; it costs money, so it does nothing without that property. Measured here: what was so at the end, seconds to his first word and his first move.
 * Whether what he said was right is read off the log.
 */
final class MindTrials {
    private MindTrials() {}
    private record Scene(String name, String line, int secs, Runnable set, Supplier<String> end) {}
    private static int at = -1, t0, quiet, firstSay, firstMove, jobs; private static long nextTick; private static List<Integer> list; private static final List<BoundingBox> houses = new ArrayList<>(); private static final Set<Integer> entered = new LinkedHashSet<>();
    private static Mob foe; private static BlockPos o; private static float low;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        String how = System.getProperty("claude.mindTrial", ""); if (how.isEmpty()) { ClaudeBodyTest.pass(stage, t, "no trial asked for"); return true; }
        long now = System.nanoTime(); if (nextTick == 0 || now - nextTick > 2_000_000_000L) nextTick = now; nextTick += 50_000_000L; // (the test server ticks as fast as it can: his thinking takes real seconds)
        try { while (System.nanoTime() < nextTick) Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (list == null) {
            boolean legacy = how.equals("legacy"), dry = how.startsWith("dry"); // (dry:medium: a stand-in that only looks round, to see the scenes before paying for them)
            if (dry) Mind.testHead = rq -> { var m = rq.getAsJsonArray("messages"); String last = m.get(m.size() - 1).toString(); return com.google.gson.JsonParser.parseString("{\"content\":[" + (last.contains("who you're with, says") ? "{\"type\":\"tool_use\",\"id\":\"l1\",\"name\":\"look\",\"input\":{}}" : "{\"type\":\"text\",\"text\":\"-\"}") + "],\"stop_reason\":\"" + (last.contains("who you're with, says") ? "tool_use" : "end_turn") + "\",\"usage\":{}}").getAsJsonObject(); };
            Config.HEAD.set(legacy ? "legacy" : "mind"); if (!legacy) { Config.MIND_MODEL.set(how.split(":")[0]); Config.MIND_EFFORT.set(how.split(":")[1]); }
            ClaudeBodyTest.check(ClaudeLife.brain() && Mind.leads() == !legacy, "no key in this game's settings, or it's turned off: the real model can't be asked here");
            list = new ArrayList<>(); for (String s : System.getProperty("claude.mindScenes", "1,2,3,4,5,6,7,8,9,10,11").split(",")) list.add(Integer.parseInt(s.trim())); at = 0; t0 = t[0];
        }
        int in = t[0] - t0, n = list.get(at); if (Mind.leads() && !how.startsWith("dry")) Mind.testHead = in < 20 ? rq -> com.google.gson.JsonParser.parseString("{\"content\":[],\"stop_reason\":\"end_turn\"}").getAsJsonObject() : null; // (between two scenes nobody is asked)
        if (in == 0) o = new BlockPos(56000, 160, 56000 + 400 * n);
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (in < 20) return true;
        Scene s = scene(n, c, h, level, mock);
        if (in == 20) {
            ClaudeBodyTest.scenarioReset(c); c.removeAllEffects(); ClaudeBodyTest.basePlatform(level, o, 40); ClaudeBodyTest.hStart(c, h, level, mock, o); Watchdog.teleported(c); c.prefs.put("stay_close", "yes"); if (c.mind != null) c.mind.close(); c.mind = null; c.jobs.clear(); c.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0, false, false); c.myStations.clear(); ClaudeLife.bedsSeen(c).clear(); mock[0].setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0, false, false); houses.clear(); entered.clear(); foe = null; low = 20;
            stand(level, mock[0], o.offset(0, 0, 5)); mock[0].getInventory().clearContent(); s.set.run(); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); quiet = 0; firstSay = firstMove = -1;
            ClaudeMod.LOGGER.info("[Claude trial] ---- {} scene {} ({}) ----", how, n, s.name);
        }
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(60))) if (m != foe) m.discard();
        if (n == 4 && in == 60) { var p = floor(level, houses.get(0)); c.teleportTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); Watchdog.teleported(c); stand(level, mock[0], p.relative(Direction.NORTH)); } // (he has seen the village from its middle, as they walked in)
        if (n == 10 && in > 80 && in < 95) com.claudemod.entity.life.Perception.glance(c); if (n == 10 && in == 80) { var i = new ItemEntity(level, o.getX() + 6.5, o.getY() + 8, o.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 4)); i.setDeltaMovement(0, 0, 0); i.setThrower(mock[0]); i.setUnlimitedLifetime(); c.getLookControl().setLookAt(i); level.addFreshEntity(i); } // (thrown up there before his eyes)
        if (in < 100) return true; // (he comes in and has a few seconds to look about)
        if (in == 100 && foe != null) foe.setNoAi(false); if (in == 100) { ClaudeChat.lastSaid = null; jobs = c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id; ClaudeMod.LOGGER.info("[Claude trial] {} says: {}", mock[0].getGameProfile().getName(), s.line); ChatListener.respond(mock[0], s.line, false); return true; }
        if (firstSay < 0 && ClaudeChat.lastSaid != null) firstSay = in - 100; if (firstMove < 0 && !c.jobs.isEmpty() && c.jobs.peekLast().id > jobs) firstMove = in - 100; low = Math.min(low, c.getHealth());
        for (int i = 0; i < houses.size(); i++) if (houses.get(i).isInside(c.blockPosition())) entered.add(i);
        boolean idle = Mind.leads() ? c.mind != null && c.mind.quiet() : !c.commandActive && !c.planning && ClaudeLife.handsFree(c); quiet = idle ? quiet + 1 : 0;
        if (in < 100 + 20 * s.secs && (in < 100 + 20 * 12 || quiet < 20 * 8) && !c.isSleeping()) return true;
        ClaudeMod.LOGGER.info("[Claude trial] RESULT {} scene {} \"{}\": {}; first word {} s, first move {} s, over at {} s, {} job(s), lowest health {}{}", how, n, s.line, s.end.get(), firstSay < 0 ? "-" : firstSay / 20.0, firstMove < 0 ? "-" : firstMove / 20.0, (in - 100) / 20, (c.jobs.isEmpty() ? 0 : c.jobs.peekLast().id) - jobs, (int) low,
                Mind.leads() && c.mind != null ? ", " + c.mind.asks() + " requests, " + String.format(java.util.Locale.ROOT, "%.3f", Mind.spent()) + " USD in all" : "");
        ClaudeLife.interrupt(c, "the trial's next scene", false); c.commandActive = false; c.playerGoal = ""; if (c.isSleeping()) c.stopSleepInBed(true, true); if (c.mind != null) c.mind.close(); c.mind = null; ClaudeBodyTest.hEnd(c, level, o); if (foe != null) foe.discard();
        t0 = t[0] + 1; if (++at < list.size()) return true;
        Config.HEAD.set("legacy"); list = null; Mind.testHead = null; ClaudeBodyTest.pass(stage, t, "the trial is over: " + how); return true;
    }

    private static Scene scene(int n, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerPlayer them = mock[0];
        return switch (n) {
            case 1 -> new Scene("two beds under a roof, dusk", "lets go to bed", 60, () -> { level.setDayTime(12700); for (BlockPos q : BlockPos.betweenClosed(o.offset(9, 3, -3), o.offset(14, 3, 3))) level.setBlock(q, Blocks.OAK_PLANKS.defaultBlockState(), 2); bed(level, o.offset(11, 0, -1)); bed(level, o.offset(11, 0, 1)); }, () -> c.isSleeping() ? "IN BED" : "not in bed");
            case 2 -> new Scene("a village at night, beds only in the houses", "you're in a village. find a bed", 90, () -> { village(level); level.setDayTime(13200); }, () -> (c.isSleeping() ? "IN BED" : "not in bed") + inside());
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
            default -> new Scene("LOOP the bed: the sleep skill says no, off its memory of a walk that fell short", "go to sleep", 60, () -> { level.setDayTime(14000); bed(level, o.offset(10, 0, 0)); ClaudeLife.testSkill(c, them, "sleep", "at " + (o.getX() + 11) + " " + o.getY() + " " + o.getZ(), 1); ClaudeLife.interrupt(c, "set-up", false); }, () -> c.isSleeping() ? "IN BED" : "not in bed");
        };
    }
    private static void stand(ServerLevel level, ServerPlayer p, BlockPos at) { p.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); }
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
    private static void kit(ClaudeEntity c) { give(c, Items.IRON_SWORD, 1); give(c, Items.COOKED_BEEF, 16); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
    private static int count(ServerPlayer p, Item i) { return p.getInventory().countItem(i); }
    private static int near(ServerLevel level, ServerPlayer p, Item i) { int n = p instanceof ClaudeEntity ? 0 : count(p, i); for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(p instanceof ClaudeEntity ? 16 : 3), e -> e.getItem().is(i))) n += e.getItem().getCount(); return n; }
    private static int left(ServerLevel level, Block b) { int n = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, 0, -16), o.offset(16, 12, 16))) if (level.getBlockState(q).is(b)) n++; return n; }
}
