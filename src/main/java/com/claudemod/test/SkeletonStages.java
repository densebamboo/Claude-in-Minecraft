package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2473-2474 (a skeleton fight's approach; Day to Day 12-16): their own class, ClaudeBodyTest's constant pool is full. */
final class SkeletonStages {
    private SkeletonStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2473: return st2473(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /**
     * Stage 2473 (D2D 12-16, the helper's stage 2452 on main: the last skeleton in a cave 6-10 off, he closed at ~0.15 blocks a second
     * behind his raised shield, "FIGHT NO EFFECT: 15 s attacking a Skeleton 10.2 off, not a hit landed" up to 12 times a fight, 198 of 201
     * ticks at a fifth of his pace; World 21's practice run lost 8 HP and a meal twice in the cave by his portal): a skeleton 10 off on
     * open floor that never draws (no AI), three of its arrows stuck in the floor between them. Nothing is coming at him: he sprints
     * in with his shield down and lands a hit in about two seconds, as a player does.
     */
    private static Skeleton sSk; private static int sT, sUp; private static final java.util.List<Arrow> sArrows = new java.util.ArrayList<>();
    private static boolean st2473(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); sSk = null; sArrows.clear(); sUp = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (e != sSk) e.discard();
        if (t[0] == 10) {
            for (int x = -12; x <= 30; x++) for (int z = -12; z <= 12; z++) { level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 6; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0;
            for (var sl : EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5);
            level.setDayTime(18000);
        }
        if (t[0] == 20) {
            sSk = EntityType.SKELETON.create(level); sSk.moveTo(o.getX() + 10.5, o.getY(), o.getZ() + 0.5, 90, 0); sSk.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); sSk.setNoAi(true); sSk.setPersistenceRequired(); level.addFreshEntity(sSk);
            for (int k = 0; k < 3; k++) { Arrow a = new Arrow(level, sSk, new ItemStack(Items.ARROW), null); a.setPos(o.getX() + 3.5 + 2 * k, o.getY() + 0.6, o.getZ() + 0.5 + (k - 1) * 0.4); a.setDeltaMovement(-1.0, -0.5, 0); level.addFreshEntity(a); sArrows.add(a); } // (its shots that fell short, flying his way when they stuck)
        }
        if (t[0] == 30) {
            for (Arrow a : sArrows) ClaudeBodyTest.check(a.isAlive() && a.position().distanceToSqr(new net.minecraft.world.phys.Vec3(a.xo, a.yo, a.zo)) < 1e-6, "setup: an arrow not stuck in the floor at " + a.position());
            c.tasks.add(new Task.Attack(sSk.getUUID(), 20 * 30)); sT = t[0];
        }
        if (t[0] > 30 && sSk != null) {
            if (c.isUsingItem() && c.getUseItem().is(Items.SHIELD)) sUp++;
            boolean hit = sSk.getHealth() < sSk.getMaxHealth() || !sSk.isAlive();
            if (hit || t[0] >= sT + 120) {
                int took = t[0] - sT, up = sUp; String at = String.format("%.1f", sSk.distanceTo(c));
                sSk.discard(); sSk = null; for (Arrow a : sArrows) a.discard(); sArrows.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
                c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); level.setDayTime(6000);
                ClaudeBodyTest.check(up <= 5, "a skeleton 10 off that never drew, arrows stuck in the floor: his shield up " + up + " of " + took + " ticks on the way in (" + at + " off at the end)");
                ClaudeBodyTest.check(hit && took <= 60, "a skeleton 10 off on open floor: " + (hit ? "first hit after " + took + " ticks" : "no hit in " + took + " ticks, " + at + " off") + " (a player: a sprint and a swing, 2 s)");
                ClaudeBodyTest.pass(stage, t, "in and a hit in " + took + " ticks, shield up " + up);
            }
        }
        return true;
    }
}
