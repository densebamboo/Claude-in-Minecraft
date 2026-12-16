package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2522-2523 (ActionPath's search: a dig through rock planned in its node budget, never cut short by the clock; Day to Day 12-16): their own class, ClaudeBodyTest's constant pool is full. */
final class PathStages {
    private PathStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2522: return st2522(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    /** Stage 2522 (rehearsal r6f-1 12-16 13:50:37, World 21: the lava at 397, 11, -245, 20 off and 8 up in the rock under his base, priced unworkable: "plan ... stopped at 500 ms (2208 nodes of 8000): no way found in time"; the old 2189 fixture): in a cave in the rock, the lava 28 across and 10 up in a slab of stone, his hands' way to it priced (ClaudeLife.obsReachS, as portal.base prices it). */
    static boolean st2522(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos cave = new BlockPos(52000, 80, 44000), lava = cave.offset(28, 10, 0);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {cave, lava}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, cave.getX() + 0.5, cave.getY() + 40, cave.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(cave).inflate(48, 30, 48))) m.discard();
        if (t[0] != 20) return true;
        for (BlockPos q : BlockPos.betweenClosed(cave.offset(-3, -1, -3), cave.offset(3, 3, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(cave.offset(-2, 0, -2), cave.offset(2, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the cave he's in, the sky shut out)
        for (BlockPos q : BlockPos.betweenClosed(cave.offset(3, -1, -3), cave.offset(31, 13, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (the rock: 2189's old slab)
        level.setBlock(lava, Blocks.LAVA.defaultBlockState(), 2 | 16);
        com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(lava); com.claudemod.director.ClaudeLife.obsTestReset(c);
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.BOW), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COAL, 32)}) c.getInventory().add(it); // (2189's kit)
        c.getFoodData().setFoodLevel(20); c.setHealth(20f);
        c.teleportTo(level, cave.getX() + 0.5, cave.getY(), cave.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
        long t0 = System.nanoTime(); double s = com.claudemod.director.ClaudeLife.obsReachS(c, level, lava); long ms = (System.nanoTime() - t0) / 1_000_000;
        c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c);
        check(s >= 0, "his hands' way to the lava 28 across and 10 up in the rock priced unworkable (" + ms + " ms): no way planned");
        if (s >= 0) pass(stage, t, "the lava 28 across and 10 up in the rock: his hands' way to it planned, ~" + (int) s + " s of work (" + ms + " ms of search)");
        return true;
    }
}
