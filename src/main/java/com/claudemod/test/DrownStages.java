package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2480-2489 (drowning: the dug way to air; side session 12-15): their own class, ClaudeBodyTest's constant pool is full. */
final class DrownStages {
    private DrownStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2480: return st2480(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /**
     * Stage 2480 (stage 1806's cause, built plainly): in a sealed water pocket, water over its roof, air 110. The nearest air is a
     * pocket sealed in obsidian (his stone pick can't get through it in any time he has); a room of air is a cell further, behind
     * two stone blocks. On main the dug way went to the nearest air cell, stalled, and was planned again to the same cell till he
     * drowned. A player sees which way he can dig before his air is gone: the stone, into the room.
     */
    private static BlockPos sO; private static int sT0, sLow;
    private static boolean st2480(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 12000; c.prefs.put("stay_close", "no"); sO = null; sLow = 9999; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 12000;
        if (t[0] > 10 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(40))) e.discard();
        if (t[0] == 10) {
            BlockPos o = h.absolutePos(new BlockPos(8, 3, 8)); sO = o;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -2, -4), o.offset(5, 5, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(o, Blocks.WATER.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.WATER.defaultBlockState(), 2); level.setBlock(o.above(3), Blocks.WATER.defaultBlockState(), 2); // his pocket, and water over its roof
            BlockPos a = o.offset(-1, 2, -1); // the near air: two cells diagonal off his head, every side of them obsidian (his pocket's own water left as it is)
            for (BlockPos q : BlockPos.betweenClosed(a.offset(-1, -1, -1), a.offset(1, 2, 1))) if (level.getBlockState(q).is(Blocks.STONE)) level.setBlock(q, Blocks.OBSIDIAN.defaultBlockState(), 2);
            level.setBlock(a, Blocks.AIR.defaultBlockState(), 2); level.setBlock(a.above(), Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(2, 0, -1), o.offset(3, 3, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // the room, behind (1,0,0) and (1,1,0)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); c.getInventory().add(new ItemStack(Items.COOKED_SALMON, 9));
            c.teleportTo(o.getX() + 0.5, o.getY() + 0.2, o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setAirSupply(110); sT0 = t[0];
        }
        if (sO == null || t[0] < 14) return true;
        sLow = Math.min(sLow, c.getAirSupply());
        boolean out = !c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && c.isAlive();
        if (out || !c.isAlive() || c.getHealth() <= 2 || t[0] - sT0 >= 20 * 30) {
            double s = (t[0] - sT0) / 20.0; BlockPos at = c.blockPosition().subtract(sO); float hp = c.getHealth(); String q = c.currentTask + " " + c.tasks.stream().limit(4).toList();
            for (BlockPos q0 : BlockPos.betweenClosed(sO.offset(-4, -2, -4), sO.offset(5, 5, 4))) level.setBlock(q0, Blocks.AIR.defaultBlockState(), 2);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setAirSupply(c.getMaxAirSupply()); c.setHealth(20); sO = null;
            String said = "at " + at.toShortString() + " after " + s + " s, health " + (int) hp + ", lowest air " + sLow;
            ClaudeBodyTest.check(out, "drowning in the pocket: his head not out into the room behind two stone (the obsidian-sealed air nearer), " + said + ", " + q);
            ClaudeBodyTest.check(s <= 15, "out, but slower than two stone digs under water and a step (~8 s): " + said);
            ClaudeBodyTest.pass(stage, t, "head out into the room " + said); return true;
        }
        return true;
    }
}
