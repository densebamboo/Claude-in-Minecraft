package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Structures;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.BaseChoice;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.TempLedger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2868-2869 and 2872-2876 (rr-audit 18:14-18:21 12-21, a night in a village with the user): whose bed it is, whose room, the building he was told to leave, looking through the houses, their order before his tidying. */
final class BedStages {
    private BedStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); Perception.reset(c); FarSight.reset(c); BaseChoice.reset(c); ClaudeBodyTest.sVilT0 = -1; at = -1; phase = 0; said.setLength(0); }
        if (t[0] % 100 == 5) ClaudeBodyTest.vilTickets(h, level);
        c.nextPlanTick = c.tickCount + 20 * 600; // (his planner has no say here)
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(48))) m.discard(); // (the night's spawns are no part of it)
        String l = c.lastSkillLine == null ? "" : c.lastSkillLine; if (!l.isEmpty() && !said.toString().endsWith(l + " | ")) said.append(l).append(" | ");
        switch (stage[0]) {
            case 2868: return st2868(stage, t, c, h, level, mock);
            case 2869: return st2869(stage, t, c, h, level, mock);
            case 2872: return st2872(stage, t, c, h, level, mock);
            case 2873: return st2873(stage, t, c, h, level, mock);
            case 2874: return st2874(stage, t, c, h, level, mock);
            case 2875: return st2875(stage, t, c, h, level, mock);
            case 2876: return st2876(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    private static final StringBuilder said = new StringBuilder(); private static int at = -1, phase;
    private static void end(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (c.isSleeping()) c.stopSleeping();
        level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, c.getBoundingBox().inflate(64)).forEach(net.minecraft.world.entity.Entity::discard);
        ClaudeBodyTest.vilEnd(c, h, level); c.myStations.clear(); c.pillarBlocks.clear(); c.commandActive = false; c.playerGoal = ""; Perception.reset(c); FarSight.reset(c); BaseChoice.reset(c); TempLedger.reset(c); level.setDayTime(1000);
        mock[0].setRespawnPosition(level.dimension(), null, 0, false, false); c.setRespawnPosition(level.dimension(), null, 0, false, false);
    }
    private static com.google.gson.JsonArray steps(String... skillTarget) {
        var a = new com.google.gson.JsonArray(); for (int i = 0; i < skillTarget.length; i += 2) { var o = new com.google.gson.JsonObject(); o.addProperty("skill", skillTarget[i]); o.addProperty("target", skillTarget[i + 1]); o.addProperty("count", 1); o.addProperty("where", "near_you"); a.add(o); } return a;
    }
    private static void bedAndSeen(ClaudeEntity c, ServerLevel level, BlockPos head) { ClaudeBodyTest.vilBed(level, head); ClaudeLife.bedsSeen(c).addFirst(head.immutable()); }
    private static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    private static boolean onIt(ClaudeEntity c, BlockPos bed) { for (BlockPos q : new BlockPos[] {bed, bed.south()}) if (new Task.Break(q).equals(c.currentTask) || c.tasks.contains(new Task.Break(q))) return true; return false; }

    /** Stage 2868 (18:20:40-18:20:49: "up, his bed at 87, 66, 203 pocketed", "his bed ... is out in the field, not at home: taking it up", a dig queued at it): he slept in the user's bed and came back at it, so it was his to take up at first light. A bed he sleeps in stays where it is; only one he put down is his. */
    private static boolean st2868(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 1, -90f); BlockPos bed = ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0); bedAndSeen(c, level, bed); level.setDayTime(17743);
            mock[0].setRespawnPosition(level.dimension(), bed, 0, true, false); c.setRespawnPosition(level.dimension(), bed, 0, true, false); BlockPos in = ClaudeBodyTest.sVilIn[0]; c.teleportTo(in.getX() + 0.5, in.getY(), in.getZ() + 0.5); c.prefs.put("stay_close", "no"); }
        if (t[0] < 10) return true;
        BlockPos bed = ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0); boolean there = level.getBlockState(bed).is(Blocks.RED_BED);
        if (t[0] == 10 + 220) { if (c.isSleeping()) c.stopSleepInBed(true, true); level.setDayTime(24100); }
        boolean dig = onIt(c, bed);
        if (there && !dig && t[0] < 10 + 220 + 420) return true;
        end(c, h, level, mock);
        ClaudeBodyTest.check(there && !dig, "the bed is theirs (their spawn point, a village's), and in the morning he " + (there ? "is set to break it" : "has broken it"));
        ClaudeBodyTest.pass(stage, t, "slept there, came back there: 21 s into the morning the bed stands and he has no dig at it"); return true;
    }

    /**
     * Stage 2869 (18:14:05: "the magenta_bed at 87, 66, 203 is Fat_Herobrine's: by their bed", and so were a chest, a furnace, a table and two more beds 35 off; 18:19:36 "sharing Fat_Herobrine's base").
     * They sleep a night in a village house he takes for a player's, by its walls. Once he knows it's a village: their bed is theirs that night, the bed next door is free, the furniture nobody's, no base of theirs; the
     * next night their old bed is free too. And his rock-reader calls it a village when FarSight does, never before ("saw village (0 blocks)" beside "no village known there").
     */
    private static String s2869Walls;
    private static boolean st2869(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 2, -90f); BlockPos a = ClaudeBodyTest.sVilIn[0], b = ClaudeBodyTest.sVilIn[1]; level.setDayTime(17743); c.staying = true;
            Perception.reset(c); FarSight.reset(c); level.setBlock(h.absolutePos(new BlockPos(3, 2, 5)), Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos in : ClaudeBodyTest.sVilIn) for (int dz = -1; dz <= 1; dz++) if (!level.getBlockState(in.offset(-2, 1, dz)).isAir()) FarSight.testSaw(c, level, in.offset(-2, 1, dz));
            bedAndSeen(c, level, a.offset(-1, 0, 0)); bedAndSeen(c, level, b.offset(-1, 0, -1)); ClaudeBodyTest.vilChest(level, a.offset(1, 0, 1)); level.setBlock(a.offset(1, 0, -1), Blocks.FURNACE.defaultBlockState(), 2);
            mock[0].setRespawnPosition(level.dimension(), a.offset(-1, 0, 0), 0, true, false); mock[0].resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
            BaseChoice.read(c, level, mock[0]); s2869Walls = Structures.describe(c, level);
            for (int dx = 0; dx <= 1; dx++) { var v = EntityType.VILLAGER.create(level); v.setNoAi(true); v.moveTo(a.getX() + 0.5 + dx, a.getY(), a.getZ() + 0.5, 0, 0); level.addFreshEntity(v); } }
        if (t[0] == 14 || t[0] == 18) for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, c.getBoundingBox().inflate(48))) v.playAmbientSound();
        if (t[0] != 22) return true;
        BlockPos a = ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0), b = ClaudeBodyTest.sVilIn[1].offset(-1, 0, -1); String name = mock[0].getName().getString();
        BaseChoice.read(c, level, mock[0]); String book = BaseChoice.book(c).toString(), village = Structures.describe(c, level); boolean base = BaseChoice.theirs(c, level, mock[0]) != null;
        String mine = ClaudeLife.bedNoGo(c, level, a), next = ClaudeLife.bedNoGo(c, level, b);
        level.setDayTime(24000 + 17743); mock[0].getStats().setValue(mock[0], Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 24000); String later = ClaudeLife.bedNoGo(c, level, a); end(c, h, level, mock);
        ClaudeBodyTest.check(book.equals("{}") && !base, "they slept a night in a village's house, and on his book as theirs: " + book + (base ? ", a base of theirs" : ""));
        ClaudeBodyTest.check(mine != null && mine.contains(name), "the bed they took tonight: " + mine);
        ClaudeBodyTest.check(next == null, "the free bed in the house next door: " + next);
        ClaudeBodyTest.check(later == null, "the night after, they slept elsewhere, the village's bed: " + later);
        ClaudeBodyTest.check(!s2869Walls.contains("village"), "nothing but walls seen, and his rock-reader says: " + s2869Walls);
        ClaudeBodyTest.check(village.contains("village"), "its villagers heard, and his rock-reader says: " + village);
        ClaudeBodyTest.pass(stage, t, "their bed tonight: " + mine + "; next door free; nothing on his book; the night after free; by walls \"" + s2869Walls + "\", then \"" + village + "\""); return true;
    }

    /** Stage 2872 (18:19:39-18:19:48: "go to a different building", their steps "find white_bed", and 3 s after getting out of the bed he was in it again). First the same steps: while that order is on, he isn't back in that house's bed. Then "sleep another": into the next house's bed. */
    private static boolean st2872(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 2, -90f); level.setDayTime(17743); bedAndSeen(c, level, ClaudeBodyTest.sVilIn[1].offset(-1, 0, 0)); bedAndSeen(c, level, ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0)); }
        if (t[0] < 10) return true;
        BlockPos a = ClaudeBodyTest.sVilIn[0].offset(-1, 0, 0), b = ClaudeBodyTest.sVilIn[1].offset(-1, 0, 0), in = ClaudeBodyTest.sVilIn[0], bedIn = c.getSleepingPos().orElse(null);
        if (t[0] == 20) { c.teleportTo(in.getX() + 0.5, in.getY(), in.getZ() + 0.5); c.tasks.clear(); c.startSleepInBed(a); }
        if (t[0] == 30) { ClaudeBodyTest.check(c.isSleeping(), "scene: he isn't in the first bed"); c.setRespawnPosition(level.dimension(), a, 0, true, false); at = t[0]; ClaudeLife.command(c, mock[0], steps("find", "white_bed"), "find a free bed in a different building and sleep", "replace"); return true; }
        if (at < 0 || t[0] <= at + 1) return true;
        int s = (t[0] - at) / 20;
        if (phase == 0) {
            if (a.equals(bedIn)) { String l = said.toString(); end(c, h, level, mock); ClaudeBodyTest.check(false, "told to go to a different building, and " + s + " s later he's in the same bed again; said: " + l); }
            if (!b.equals(bedIn) && s < 25) return true;
            phase = 1; at = t[0]; if (c.isSleeping()) c.stopSleepInBed(true, true); c.tasks.clear(); c.skillQueue.clear(); c.teleportTo(in.getX() + 0.5, in.getY(), in.getZ() + 0.5); c.startSleepInBed(a); return true; }
        if (phase == 1) { if (t[0] < at + 10) return true; phase = 2; at = t[0]; ClaudeBodyTest.check(a.equals(bedIn), "scene: he isn't back in the first bed"); ClaudeLife.command(c, mock[0], steps("sleep", "another"), "sleep in another building", "replace"); return true; }
        if (a.equals(bedIn) || !b.equals(bedIn)) { if (s < 40) return true; String l = said.toString(), p = c.blockPosition().toShortString(); end(c, h, level, mock); ClaudeBodyTest.check(false, "sleep another: 40 s on he's " + (a.equals(bedIn) ? "in the same bed" : "in no bed") + " at " + p + "; said: " + l); }
        end(c, h, level, mock); ClaudeBodyTest.pass(stage, t, "out of that bed for their order and not back in it; \"sleep another\": in the next house's bed " + s + " s after the word"); return true;
    }

    /** Stage 2873 (18:17:25, "go through the buildings and find a bed"): a step for it. Three houses, the bed in the farthest, a chest in the second: search_houses bed walks into them till he sees it and says where; search_houses chest starts over and finds the chest. */
    private static boolean st2873(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 3, -90f); level.setDayTime(17743); ClaudeBodyTest.vilBed(level, ClaudeBodyTest.sVilIn[2].offset(-1, 0, 0)); ClaudeBodyTest.vilChest(level, ClaudeBodyTest.sVilIn[1].offset(1, 0, 1)); c.staying = false; }
        if (t[0] == 20) { said.setLength(0); at = t[0]; ClaudeLife.command(c, mock[0], steps("search_houses", "bed"), "go through the buildings and find a bed", "replace"); return true; }
        if (at < 0 || t[0] <= at + 2) return true;
        String l = said.toString(), want = phase == 0 ? xyz(ClaudeBodyTest.sVilIn[2].offset(-1, 0, 0)) : xyz(ClaudeBodyTest.sVilIn[1].offset(1, 0, 1)); boolean found = l.contains("found ") && l.contains(want); int s = (t[0] - at) / 20;
        if (!found && s < 45) return true;
        if (!found) { String p = c.blockPosition().toShortString(); end(c, h, level, mock); ClaudeBodyTest.check(false, (phase == 0 ? "\"go through the buildings and find a bed\"" : "a chest in one of the houses") + ": not found in " + s + " s, he's at " + p + "; said: " + l); }
        ClaudeMod.LOGGER.info("[Claude test] 2873: {} after {} s: {}", phase == 0 ? "the bed" : "the chest", s, l);
        if (phase == 0) { phase = 1; said.setLength(0); c.lastSkillLine = ""; at = t[0]; ClaudeLife.command(c, mock[0], steps("search_houses", "chest"), "find a chest in the houses", "replace"); return true; }
        end(c, h, level, mock); ClaudeBodyTest.pass(stage, t, "the bed in the third house and the chest in the second, each found by walking the houses; the chest after " + s + " s: " + l); return true;
    }

    /** Stage 2874 (18:19:45: "find white_bed: none in sight within 24", a magenta one by him): the answer names what there is of its kind. A thing with nothing of its kind about is still "none in sight". */
    private static boolean st2874(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 0, 0f); ClaudeBodyTest.vilBed(level, h.absolutePos(new BlockPos(2, 2, 12))); }
        if (t[0] != 20) return true;
        String white = com.claudemod.director.Hands.find(c, mock[0], new Skills.Step("find", "white_bed", 1)), log = com.claudemod.director.Hands.find(c, mock[0], new Skills.Step("find", "oak_log", 1)); end(c, h, level, mock);
        ClaudeBodyTest.check(!white.startsWith("failed") && white.contains("no white_bed") && white.contains("red_bed at"), "\"find white_bed\" with a red one 4 off: " + white);
        ClaudeBodyTest.check(log.contains("none in sight"), "\"find oak_log\" with no log about: " + log);
        ClaudeBodyTest.pass(stage, t, white); return true;
    }

    /**
     * Stage 2875 (18:17:33 "on it, heading to you", 32 off; at 18:18:49 he was still taking his night cover's 13 planks down, round 103, 64, 172): their order first, the tidying after. 14 planks of a cover of his round him on his book,
     * them 40 off, "come here": he's with them in 20 s, and the planks are still on his book to come back for. With one plank by him he takes it up on the way out, as he always has.
     */
    private static boolean st2875(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52875, 160, 53100), them = o.offset(40, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(20, 0, 0)), 5, o);
        if (t[0] == 1) ClaudeBodyTest.basePlatform(level, o.offset(20, 0, 0), 26);
        if (t[0] <= 12) { mock[0].teleportTo(level, them.getX() + 0.5, them.getY(), them.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Whereabouts.toldQuiet(c, mock[0], mock[0].position()); }
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(level, them.getX() + 0.5, them.getY(), them.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Whereabouts.toldQuiet(c, mock[0], mock[0].position());
            c.getInventory().add(new ItemStack(Items.WOODEN_AXE)); c.getInventory().add(new ItemStack(Items.BREAD, 8)); TempLedger.reset(c); c.pillarBlocks.clear();
            for (Direction d : Direction.Plane.HORIZONTAL) for (int y = 0; y <= 1; y++) for (BlockPos q : new BlockPos[] {o.relative(d, 2).above(y), o.relative(d, 2).relative(d.getClockWise()).above(y)}) if (!(d == Direction.EAST && q.getZ() == o.getZ())) plank(c, level, q); }
        if (t[0] == 20) { at = t[0]; ClaudeLife.command(c, mock[0], com.google.gson.JsonParser.parseString("[{\"skill\":\"go_to\",\"target\":\"\",\"count\":1,\"where\":\"near_them\"}]").getAsJsonArray(), "come here", "replace"); return true; }
        if (at < 0) return true;
        int s = (t[0] - at) / 20; boolean with = c.blockPosition().closerThan(them, 5); int up = 0; for (BlockPos q : TempLedger.book(c).keySet()) if (level.getBlockState(q).is(Blocks.OAK_PLANKS)) up++;
        if (!with && s < 90) return true;
        c.pillarBlocks.clear(); TempLedger.reset(c); String p = c.blockPosition().toShortString(); ClaudeBodyTest.hEnd(c, level, o);
        ClaudeBodyTest.check(with && s <= 20, "\"come here\", 40 blocks: " + (with ? "with them after " + s + " s" : "not there after " + s + " s, at " + p) + ", " + up + " of his 14 planks still up");
        ClaudeBodyTest.check(up >= 10, "with them after " + s + " s, but only " + up + " of his 14 planks are on his book to come back for");
        ClaudeBodyTest.pass(stage, t, "with them " + s + " s after \"come here\", 40 blocks off; " + up + " of his 14 planks on his book for later"); return true;
    }
    private static void plank(ClaudeEntity c, ServerLevel level, BlockPos q) { level.setBlock(q, Blocks.OAK_PLANKS.defaultBlockState(), 3); TempLedger.bookForTest(c, q, "oak_planks", "cover"); c.pillarBlocks.add(q.immutable()); }

    /** Stage 2876 (18:19:38: "his bedroom at 87, 66, 202 is open to the cave in 16 places: walling them with dirt", in the room the user slept in): a room he sleeps in isn't his to wall. A hall with a bed in the middle: nothing queued for a bed he didn't put down; his own bed's room is walled as before. */
    private static boolean st2876(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 10) { ClaudeBodyTest.vilStart(c, mock, h, level, 0, 0f); for (int x = 0; x <= 12; x++) for (int z = 2; z <= 14; z++) { boolean wall = x == 0 || x == 12 || z == 2 || z == 14; for (int y = 2; y <= 4; y++) if (wall) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.OAK_PLANKS.defaultBlockState(), 2); level.setBlock(h.absolutePos(new BlockPos(x, 5, z)), Blocks.OAK_PLANKS.defaultBlockState(), 2); }
            ClaudeBodyTest.vilBed(level, h.absolutePos(new BlockPos(6, 2, 7))); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.staying = true; }
        if (t[0] != 20) return true;
        BlockPos bed = h.absolutePos(new BlockPos(6, 2, 7)); c.tasks.clear(); boolean theirs = ClaudeLife.secureBedroom(c, level, bed); int n = c.tasks.size();
        c.tasks.clear(); c.myStations.add(bed); BlockPos foot = bed.south(); boolean his = ClaudeLife.secureBedroom(c, level, foot); int m = c.tasks.size(); end(c, h, level, mock);
        ClaudeBodyTest.check(!theirs && n == 0, "a bed he never put down, and he walls the room round it: " + n + " task(s)");
        ClaudeBodyTest.check(his && m > 0, "his own bed's room, open on every side, isn't walled any more");
        ClaudeBodyTest.pass(stage, t, "someone else's room left as it is; his own walled (" + m + " tasks)"); return true;
    }
}
