package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Mind;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Stages 2036 on: where his eyes are, and what of what's round him his mind is told. A scripted head stands in for the model (MindStages). */
final class EyesStages {
    private EyesStages() {}

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        try { return st2037(stage, t, c, h, level, mock); }
        catch (AssertionError e) { Mind.testHead = null; c.mind = null; throw e; }
    }
    /** Stage 2037 (rr-audit 03:05:12-03:05:47 12-22, G21): they threw him a water bucket and their pick. "they tossed him 1 water_bucket" went in the log and not to his mind, which made a second bucket and asked for theirs. One line, all of it in, and it wakes him. */
    private static boolean st2037(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 57650, c, h, level, mock); String who = mock[0].getGameProfile().getName();
        if (t[0] == 20) MindStages.lead(said -> "");
        for (int i = 0; i < 3; i++) if (t[0] == 30 + i * 8) { var e = mock[0].drop(i == 0 ? new ItemStack(Items.WATER_BUCKET) : i == 1 ? new ItemStack(Items.DIAMOND_PICKAXE) : new ItemStack(Items.TORCH, 16), false, true); e.setNoPickUpDelay(); e.setDeltaMovement(Vec3.ZERO); e.setPos(c.position()); }
        if (t[0] == 60) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, c.getX(), c.getY(), c.getZ(), new ItemStack(Items.DIRT, 5))); // (nobody's: no line)
        if (t[0] < 140) return true; String all = MindStages.api.all();
        ClaudeBodyTest.check(c.getInventory().countItem(Items.WATER_BUCKET) == 1 && c.getInventory().countItem(Items.DIAMOND_PICKAXE) == 1 && c.getInventory().countItem(Items.TORCH) == 16 && c.getInventory().countItem(Items.DIRT) == 5, "scene: not all of it picked up: " + c.getInventory().items.stream().filter(s -> !s.isEmpty()).toList());
        ClaudeBodyTest.check(all.contains("what " + who + " threw: 1 water_bucket, 1 diamond_pickaxe, 16 torch"), "handed him a bucket, a pick and torches, and he was told: " + (all.isEmpty() ? "nothing" : all));
        ClaudeBodyTest.check(all.split(who + " threw", -1).length == 2 && !all.contains("dirt"), "more than the one line: " + all); MindStages.rules();
        MindStages.done(stage, t, c, level, o, "what they threw him, in one line to his mind"); return true;
    }
}
