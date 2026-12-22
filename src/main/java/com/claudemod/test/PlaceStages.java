package com.claudemod.test;

import com.claudemod.director.Hands;
import com.claudemod.director.PlaceCard;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/** Stages 2877-2879 (the user, 12-21: "he should know what biomes/structures he's in. he should know what various biomes and structures look like"): the cards of structures and biomes, read off the game's data, vanilla's and a mod's, and what the place he sees looks like by them. */
final class PlaceStages {
    private PlaceStages() {}
    private static long since;
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52000 + stage[0] * 200 % 4000, 160, 56000);
        if (t[0] == 1) { since = System.nanoTime(); ClaudeBodyTest.scenarioReset(c); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); PlaceCard.ready(level.getServer()); }
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] < 10) return true;
        if (t[0] == 10) { ClaudeBodyTest.basePlatform(level, o, 26); ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.Watchdog.teleported(c); c.staying = true;
            switch (stage[0]) {
                case 2877 -> { put(level, "minecraft:village/plains/town_centers/plains_meeting_point_1", o.offset(-4, 0, 6)); put(level, "minecraft:village/plains/houses/plains_small_house_1", o.offset(8, 0, -3)); put(level, "minecraft:village/plains/houses/plains_small_house_3", o.offset(-14, 0, -3)); put(level, "minecraft:village/plains/houses/plains_medium_house_1", o.offset(-4, 0, -18)); }
                case 2878 -> { put(level, "othermod:mud_village/square", o.offset(-3, -1, 4)); put(level, "othermod:mud_village/hut_bed", o.offset(7, -1, 0)); put(level, "othermod:mud_village/hut_store", o.offset(-11, -1, 0)); }
                default -> put(level, "othermod:watchtower/tower", o.offset(6, 0, -2)); } }
        if (t[0] < 20) return true;
        if (!PlaceCard.ready(level.getServer())) { ClaudeBodyTest.check(System.nanoTime() - since < 60_000_000_000L, "the structures' cards aren't read after a minute"); t[0]--; return true; } // (by the clock on the wall: they're read off the server's thread, and the test world's ticks run fast)
        String here = ask(c, "this place"), what, biome = null, second = null, walled, bare; boolean ok;
        if (stage[0] == 2877) { what = ask(c, "village"); biome = ask(c, "dark forest"); second = ask(c, "stronghold"); } else if (stage[0] == 2878) { what = ask(c, "mud village"); second = ask(c, "village"); } else what = ask(c, "watchtower");
        BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(2, 3, 2)).forEach(q -> { if (Math.abs(q.getX() - o.getX()) == 2 || Math.abs(q.getZ() - o.getZ()) == 2 || q.getY() == o.getY() + 3) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); }); // (rock all round him, and what he saw forgotten: the place stands there all the same)
        c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); Perception.reset(c); FarSight.reset(c); FarSight.forgetSurfaces(c); walled = ask(c, "this place");
        ClaudeBodyTest.basePlatform(level, o, 26); for (int x = 5; x <= 9; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 3; y++) if (x == 5 || x == 9 || z == -2 || z == 2 || y == 3) level.setBlock(o.offset(x, y, z), Blocks.QUARTZ_BRICKS.defaultBlockState(), 2); // (a hut a player put up)
        FarSight.forgetSurfaces(c); bare = ask(c, "this place"); ClaudeBodyTest.basePlatform(level, o, 26); // and a player's cabin of a village's own blocks: oak and cobblestone, a door, panes, his things in it
        for (int x = 4; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 4; y++) { boolean edge = x == 4 || x == 10 || z == -3 || z == 3; if (y == -1 || y == 0 && edge) level.setBlock(o.offset(x, y, z), Blocks.COBBLESTONE.defaultBlockState(), 2); else if (y == 4 || edge) level.setBlock(o.offset(x, y, z), (y == 2 && (x + z) % 3 == 0 ? Blocks.GLASS_PANE : Blocks.OAK_PLANKS).defaultBlockState(), 2); }
        for (int y = 0; y <= 1; y++) level.setBlock(o.offset(4, y, 0), Blocks.OAK_DOOR.defaultBlockState().setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.EAST).setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true).setValue(net.minecraft.world.level.block.DoorBlock.HALF, y == 0 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        level.setBlock(o.offset(6, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2); level.setBlock(o.offset(7, 0, 2), Blocks.FURNACE.defaultBlockState(), 2); level.setBlock(o.offset(8, 0, 2), Blocks.CHEST.defaultBlockState(), 2); ClaudeBodyTest.vilBed(level, o.offset(8, 0, -2));
        FarSight.forgetSurfaces(c); String cabin = ask(c, "this place"); c.teleportTo(o.getX() + 7.5, o.getY(), o.getZ() + 0.5); cabin += " | from inside: " + ask(c, "this place"); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.basePlatform(level, o, 26);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {}: here: {} | what: {} | biome: {} | second: {} | walled: {} | a player's hut: {} | a player's cabin: {}", stage[0], here, what, biome, second, walled, bare, cabin);
        String name = stage[0] == 2877 ? "village_plains" : stage[0] == 2878 ? "othermod:mud_village" : "othermod:watchtower";
        ClaudeBodyTest.check(here.contains("looks like ") && here.contains(name) && !here.contains("a guess"), "stood in it, \"what is this place\": " + here);
        ClaudeBodyTest.check(walled.contains("Nothing built in sight"), "shut in rock beside it, none of it seen, and he says: " + walled);
        ClaudeBodyTest.check(bare.contains("somebody's own") && !bare.contains("likely") && !bare.contains("nearly certain"), "a player's quartz hut: " + bare);
        ClaudeBodyTest.check(cabin.contains("somebody's own") && !cabin.contains("nearly certain") && !cabin.contains("likely"), "a player's oak cabin: " + cabin);
        if (stage[0] == 2877) {
            ClaudeBodyTest.check(what.contains("beds in") && what.contains("villager") && what.contains("chests with loot in") && what.contains("dirt_path") && !what.contains("armor_stand"), "\"look_up village\": " + what);
            ClaudeBodyTest.check(biome.contains("a biome") && biome.contains("mansion"), "\"look_up dark forest\": " + biome);
            ClaudeBodyTest.check(second.contains("a structure") && second.contains("end_portal_frame"), "\"look_up stronghold\", put up by code: " + second);
        } else if (stage[0] == 2878) {
            ClaudeBodyTest.check(what.contains("beds in") && what.contains("villager") && what.contains("mud_bricks"), "\"look_up mud village\": " + what);
            ClaudeBodyTest.check(second.contains("mud_village") && second.contains("village_plains"), "\"look_up village\" with a mod's in the game: " + second);
        } else ClaudeBodyTest.check(what.contains("ruby_crawler") && what.contains("othermod:ruby") && what.contains("cut_copper"), "\"look_up watchtower\": " + what);
        ClaudeBodyTest.pass(stage, t, here); return true;
    }
    private static String ask(ClaudeEntity c, String of) { return Hands.lookUp(c, new Skills.Step("look_up", of, 1)); }
    private static void put(ServerLevel level, String id, BlockPos at) {
        level.getStructureManager().getOrCreate(ResourceLocation.parse(id)).placeInWorld(level, at, at, new StructurePlaceSettings().addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK).addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), 2);
        level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(16)).forEach(m -> m.setNoAi(true));
    }
}
