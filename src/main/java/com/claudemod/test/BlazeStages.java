package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 1238, 2033, 2575 and 2576 (a blaze fight with a second blaze watching, and one alone; Day to Day 12-15): their own class, ClaudeBodyTest's constant pool is full. */
final class BlazeStages {
    private BlazeStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 1238: return watched(stage, t, c, h, level, mock, false);
            case 2575: return watched(stage, t, c, h, level, mock, true);
            case 2576: return st2576(stage, t, c, h, level, mock);
            case 2033: return st2033(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /** Nether brick floor, open air over it, wide and high (the terrain round the arena moves with the stage list: a hill in the blazes' sight lines took his cover away); with the wall, a nether brick wall 6 high at x 4, z -10..1, its ends corners to peek round. */
    static void arena(ServerLevel level, BlockPos o, boolean wall) {
        for (int x = -30; x <= 34; x++) for (int z = -26; z <= 26; z++) { level.setBlock(o.offset(x, -1, z), Blocks.NETHER_BRICKS.defaultBlockState(), 2); for (int y = 0; y <= 20; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
        if (wall) for (int z = -10; z <= 1; z++) for (int y = 0; y <= 5; y++) level.setBlock(o.offset(4, y, z), Blocks.NETHER_BRICKS.defaultBlockState(), 2);
    }
    static void kit(ClaudeEntity c) {
        c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.IRON_SWORD)); c.getInventory().selected = 0;
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
    }
    static Blaze blaze(ServerLevel level, BlockPos o, double x, int y, double z) {
        Blaze b = EntityType.BLAZE.create(level); b.moveTo(o.getX() + x, o.getY() + y, o.getZ() + z, 0, 0); b.setPersistenceRequired(); b.setNoAi(true); level.addFreshEntity(b); return b;
    }
    static boolean fleeing(ClaudeEntity c) { return c.currentTask instanceof Task.Flee || c.tasks.stream().anyMatch(x -> x instanceof Task.Flee); }

    /**
     * Stage 1238 (D2D death 115, live 05:44 11-09 at the fortress by 200,58,514: fighting a blaze from a corner, "closing in: the blaze is quiet,
     * 13 off" out into the open with 3 more blazes about; they lit up and hit him there, 20 -> 14 -> 8, dead at 05:45:29): the blaze he fights past
     * a wall's end, a second one quiet in plain view of where he'd stand to hit it. He waits in cover till no other blaze sees that spot, then closes in.
     * Restaged 12-15: it passed about half the time (main 3 of 7). The second blaze 19.8 off was just clipped by the wall's end from where he stood:
     * the scan, which counts the blazes he knows of, picked a cover it saw, the hold counted every blaze within 24 and held him, the cover went
     * once he saw it, none within 10 and a fight priced in the open, "breaking off"; which way a sight line through the corner fell moved with the
     * arena's coordinates. Now the second one is in his sight from the start, well clear of the corners, and sees every spot south of the wall.
     *
     * Stage 2575 (the same, D2D 12-15 from 1238's runs): him south of the wall's end, in the second blaze's sight; the only cover out of both is the
     * corner past the wall's far end, 15 off. Was "no cover from the blazes within 10", a fight priced in the open and broken off. Now: that corner,
     * held while the second one sees his spot, in on the first once it's gone.
     */
    private static final java.util.List<Blaze> sMore = new java.util.ArrayList<>(); // (with the second one the three of death 115: one quiet one 14 off for the 4 s of it is priced about even with the hold, three are ~95 s against 16; stage 2033's price, 12-22)
    private static Blaze sA, sB; private static int sT, sNear, sFlee; private static BlockPos sAt;
    private static boolean watched(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, boolean farCover) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); sA = sB = null; sMore.clear(); sNear = 0; sFlee = 0; sAt = null; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) if (e != sA && e != sB && !sMore.contains(e)) e.discard();
        if (t[0] == 10) {
            arena(level, o, true); kit(c);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + (farCover ? 3.5 : -2.5)); mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5);
            level.setDayTime(6000);
        }
        if (t[0] == 20) {
            sA = blaze(level, o, 9.5, 0, -2.5); sB = blaze(level, o, 8.5, 1, 11.5); // (the second: 16 from where he starts, in his sight past the wall's end; it sees him at each spot he'd hit the first from, and none round the far end)
            sMore.add(blaze(level, o, 9.5, 1, 12.5)); sMore.add(blaze(level, o, 10.5, 1, 11.5));
            c.tasks.add(new Task.Attack(sA.getUUID(), 20 * 30)); sT = t[0];
        }
        if (t[0] > 20 && sA != null) {
            double d = sA.distanceTo(c);
            if (sB != null) { if (d < 4.5) sNear++; if (fleeing(c)) sFlee++; }
            if (sB != null && t[0] == sT + 160) {
                BlockPos me = c.blockPosition(), far = o.offset(3, 0, -12);
                ClaudeBodyTest.check(com.claudemod.entity.life.FortressFight.sees(level, sB, BlockPos.containing(sA.getX() - 2.7, o.getY(), sA.getZ())), "setup: the second blaze has no sight of where he'd stand to hit the first");
                ClaudeBodyTest.check(sNear == 0, "closed in on the blaze in plain view of a second (quiet) one: " + sNear + " ticks within 4.5 of it, at " + me.toShortString());
                ClaudeBodyTest.check(sFlee == 0, "broke off the fight " + sFlee + " ticks at full health with cover " + (farCover ? "15" : "10") + " off");
                if (farCover) ClaudeBodyTest.check(me.distSqr(far) <= 2, "not in the cover past the wall's far end at " + far.toShortString() + " after 8 s: at " + me.toShortString());
                sAt = me; sB.discard(); sB = null; sMore.forEach(Blaze::discard); sMore.clear(); sT = t[0]; sNear = 0;
            }
            if (sB == null) {
                if (d < 4.5) sNear++;
                if (sNear > 0 || !sA.isAlive() || t[0] > sT + 200) {
                    boolean went = sNear > 0 || !sA.isAlive();
                    sA.discard(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.getInventory().clearContent();
                    ClaudeBodyTest.check(went, "the second blaze gone, still never closed in on the first in 10 s (at " + c.blockPosition().toShortString() + ")");
                    ClaudeBodyTest.pass(stage, t, "held in cover at " + sAt.toShortString() + " while a second blaze saw the spot; in on the first once it was gone");
                }
            }
        }
        return true;
    }

    /**
     * Stage 2033 (dragon run, live 08:00-08:10 12-22 at the blaze spawner at 122 57 59: 98 "one at a time" holds, 5 swings, 113 fireballs, both his shields gone, one blaze dead; 51 of 85 holds for a blaze 24 or more off, whose fireballs hit one time in five or six).
     * 1238's corner with his gear of that day: diamond armor, a diamond sword, a shield, fed. The blaze he fights 9 off and quiet, the second one 27 from the spot he'd hit it from, quiet too and there to stay. He weighs it against the time he's held already and goes in: dead inside a player's half minute.
     */
    private static boolean st2033(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); sA = sB = null; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) if (e != sA && e != sB) e.discard();
        if (t[0] == 10) {
            arena(level, o, true); kit(c); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8));
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() - 1.5); mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000);
        }
        if (t[0] == 20) { sA = blaze(level, o, 9.5, 0, -2.5); sB = blaze(level, o, 8.5, 1, 24.5); c.tasks.add(new Task.Attack(sA.getUUID(), 20 * 60)); sT = t[0]; }
        if (t[0] <= 20 || sA == null) return true;
        if (t[0] == 30) ClaudeBodyTest.check(com.claudemod.entity.life.FortressFight.sees(level, sB, BlockPos.containing(sA.getX() - 2.7, o.getY(), sA.getZ())), "setup: the second blaze has no sight of where he'd stand to hit the first");
        int s = (t[0] - sT) / 20; boolean dead = !sA.isAlive(); if (!dead && s < 30) return true;
        String at = c.blockPosition().toShortString(), hp = sA.getHealth() + " HP, " + String.format("%.1f", sA.distanceTo(c)) + " off", on = c.currentTask + ", " + c.tasks.size() + " queued";
        sA.discard(); sB.discard(); sA = sB = null; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent();
        ClaudeBodyTest.check(dead, "a quiet blaze 9 off, another 27 from the spot: 30 s on it stands at " + hp + ", he at " + at + ", doing " + on);
        ClaudeBodyTest.pass(stage, t, "the second blaze 27 off weighed against the hold: the first dead in " + s + " s, at " + at); return true;
    }

    /** Stage 2576 (D2D 12-15, from 1238's runs: one quiet blaze 7 off, him at 20 HP with a shield and an iron sword, no armor, no food, no cover: "fight ~3839 s, run ~3835 s", broken off): open floor, one blaze, nothing to hide behind or build with. A player fights it, shield up for its volleys; the live record has 38 such kills with a shield and no death. He fights it. */
    private static Blaze s58; private static int s58T, s58Flee;
    private static boolean st2576(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s58 = null; s58Flee = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) if (e != s58) e.discard();
        if (t[0] == 10) {
            arena(level, o, false); kit(c);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5);
            level.setDayTime(6000);
        }
        if (t[0] == 20) { s58 = blaze(level, o, 7.5, 1, 0.5); c.tasks.add(new Task.Attack(s58.getUUID(), 20 * 30)); s58T = t[0]; }
        if (t[0] > 20 && s58 != null) {
            if (fleeing(c)) s58Flee++;
            if (!s58.isAlive() || s58Flee > 0 || t[0] > s58T + 300) {
                boolean dead = !s58.isAlive(); int flee = s58Flee; String at = c.blockPosition().toShortString();
                s58.discard(); s58 = null; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.getInventory().clearContent();
                ClaudeBodyTest.check(flee == 0, "one quiet blaze, 20 HP and a shield, no cover: broke off the fight (at " + at + ")");
                ClaudeBodyTest.check(dead, "one quiet blaze, 20 HP and a shield, no cover: not killed in 15 s (at " + at + ")");
                ClaudeBodyTest.pass(stage, t, "fought the one blaze in the open and killed it in " + (t[0] - s58T) / 20 + " s");
            }
        }
        return true;
    }
}
