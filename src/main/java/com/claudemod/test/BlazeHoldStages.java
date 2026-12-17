package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2541-2542 (his box by a blaze spawner with nothing to eat, rehearsal s1-2370 12-16): their own class, ClaudeBodyTest's constant pool is full. */
final class BlazeHoldStages {
    private BlazeHoldStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2541: return st2541(stage, t, c, h, level, mock);
            case 2542: return st2542(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    private static int s2541T = -1;
    /** Stage 2541 (rehearsal s1-2370 12-16 19:10:48-19:36:40, World 21's copy on 2370ff02: at 7 HP, food 15 and nothing to eat he walled himself in at 117, 54, 58 on the fortress deck, the blaze spawner at 122, 57, 59 seen 6 off; then "healing out of their sight" for 26 min, "no cover from the blazes within 10" x1181, "the same fight goes on from cover" x117, his portal walk home queued behind it: under 18 food nothing heals, and the spawner's blazes never run out). Here: a fortress deck cut into a mass of netherrack, a blaze spawner 6 east of him, two of its blazes up, him in his 7-block box at its west end at 7 HP, food 15, nothing to eat, his diamond pick and 64 netherrack, his walk to a portal 40 west through the rock queued behind the fight. Within 60 s he has dug off out of the spawner's reach (14+ from it) and is on his way, alive. */
    static boolean st2541(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16800, 64, 9800), cage = o.offset(7, 0, 0), me = o.offset(1, 0, 0), portal = o.offset(-40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2541T = -1; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (BlockPos q : new BlockPos[] {o, portal}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 2, q);
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5) {
            for (int x = -46; x <= 12; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), (y < 0 || y == 6 ? Blocks.NETHER_BRICKS : Blocks.NETHERRACK).defaultBlockState(), 2);
            for (int x = 0; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the deck)
            for (int z = -1; z <= 1; z++) for (int y = 0; y <= 2; y++) nl.setBlock(portal.offset(0, y, z), Blocks.AIR.defaultBlockState(), 2); // (where his walk goes)
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); if (nl.getBlockEntity(cage) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sb) sb.setEntityId(EntityType.BLAZE, nl.getRandom());
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(50), e -> !(e instanceof ServerPlayer))) e.discard();
            var inv = c.getInventory(); inv.clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.SPRUCE_LOG, 56), new ItemStack(Items.TORCH, 31), new ItemStack(Items.COAL, 11), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 33), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET)}) inv.add(it); // (his pack at 19:15, no meal in it)
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (armor 14 and a shield, as the retreat priced him)
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.prefs.put("stay_close", "no");
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0);
        }
        if (t[0] == 8) com.claudemod.entity.life.FortressFight.blazeSpawner(c, nl, 16); // (he saw it, 6 off, before he walled himself in: "Monster Spawner at 122, 57, 59 ... a mob spawner")
        if (t[0] == 10) {
            for (BlockPos q : new BlockPos[] {me.west(), me.west().above(), me.east(), me.east().above(), me.north(), me.north().above(), me.south(), me.south().above(), me.above(2)}) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // (his box: walls to his head, a roof)
            for (int k = -1; k <= 1; k += 2) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(cage.getX() + 1.5, cage.getY() + 2, cage.getZ() + 0.5 + k * 2, 90, 0); bz.setPersistenceRequired(); nl.addFreshEntity(bz); bz.setTarget(c); }
        }
        if (t[0] == 14) { var b = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(30)).get(0);
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.tasks.clear(); c.skillQueue.clear();
            c.tasks.add(new Task.Attack(b.getUUID(), 20 * 30)); c.tasks.add(new Task.GoTo(portal.immutable(), 2)); // (the fight from his box, his walk to his portal behind it)
            s2541T = t[0]; }
        if (s2541T < 0 || t[0] <= s2541T) return true;
        c.getFoodData().setFoodLevel(Math.min(15, c.getFoodData().getFoodLevel())); c.getFoodData().setSaturation(0); // (no regen: under 18, as it was)
        double off = Math.sqrt(c.blockPosition().distSqr(cage)); boolean dead = !c.isAlive() || c.getHealth() <= 0;
        if (!dead && off < 14 && t[0] - s2541T < 20 * 60) return true;
        String at = c.blockPosition().subtract(o).toShortString(); float hp = c.getHealth(); int secs = (t[0] - s2541T) / 20; var now = c.currentTask;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int x = -46; x <= 12; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
        check(!dead, "dead in his box by the spawner (" + secs + " s)");
        check(off >= 14, "boxed by a blaze spawner at 7 HP, food 15, nothing to eat: still " + Math.round(off) + " off it after " + secs + " s (at " + at + " o-relative, health " + hp + ", doing " + now + ")");
        pass(stage, t, "dug off to " + Math.round(off) + " from the spawner in " + secs + " s, health " + hp);
        return true;
    }

    private static int s2542T = -1; private static double s2542Near; private static int s2542Out;
    /** Stage 2542 (the same box as 2541, as he knew the spawner live: seen as "a mob spawner" by his senses (Perception.scanSigns, "saw Monster Spawner at 122, 57, 59 from 114, 55, 58"), never put on his map of blaze spawners; his way on runs east past it). The hold heals nothing and never ends, and no tunnel of his ends in the spawner's reach: within 60 s he is out of his box and 14 off the spawner, never within 4 of it on the way, alive. */
    static boolean st2542(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(17000, 64, 10000), cage = o.offset(7, 0, 0), me = o.offset(1, 0, 0), portal = o.offset(40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2542T = -1; s2542Near = 99; s2542Out = -1; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (BlockPos q : new BlockPos[] {o, portal}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 2, q);
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5) {
            for (int x = -24; x <= 46; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), (y < 0 || y == 6 ? Blocks.NETHER_BRICKS : Blocks.NETHERRACK).defaultBlockState(), 2);
            for (int x = 0; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the deck)
            for (int z = -1; z <= 1; z++) for (int y = 0; y <= 2; y++) nl.setBlock(portal.offset(0, y, z), Blocks.AIR.defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); if (nl.getBlockEntity(cage) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sb) sb.setEntityId(EntityType.BLAZE, nl.getRandom());
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
            var inv = c.getInventory(); inv.clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.SPRUCE_LOG, 56), new ItemStack(Items.TORCH, 31), new ItemStack(Items.COAL, 11), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 33), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.prefs.put("stay_close", "no");
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0);
        }
        if (t[0] == 8) com.claudemod.entity.life.Perception.scanSigns(c, nl); // (seen by his senses, as live: on no map of blaze spawners)
        if (t[0] == 10) {
            for (BlockPos q : new BlockPos[] {me.west(), me.west().above(), me.east(), me.east().above(), me.north(), me.north().above(), me.south(), me.south().above(), me.above(2)}) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            for (int k = -1; k <= 1; k += 2) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(cage.getX() + 1.5, cage.getY() + 2, cage.getZ() + 0.5 + k * 2, 90, 0); bz.setPersistenceRequired(); nl.addFreshEntity(bz); bz.setTarget(c); }
        }
        if (t[0] == 14) { var b = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(30)).get(0);
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.tasks.clear(); c.skillQueue.clear();
            c.tasks.add(new Task.Attack(b.getUUID(), 20 * 30)); c.tasks.add(new Task.GoTo(portal.immutable(), 2));
            s2542T = t[0]; }
        if (s2542T < 0 || t[0] <= s2542T) return true;
        c.getFoodData().setFoodLevel(Math.min(15, c.getFoodData().getFoodLevel())); c.getFoodData().setSaturation(0);
        double off = Math.sqrt(c.blockPosition().distSqr(cage)); s2542Near = Math.min(s2542Near, off); if (s2542Out < 0 && Math.sqrt(c.blockPosition().distSqr(me)) >= 3) s2542Out = t[0] - s2542T;
        boolean dead = !c.isAlive() || c.getHealth() <= 0;
        if (!dead && s2542Near > 4 && off < 14 && t[0] - s2542T < 20 * 60) return true; // (his way out of the box: done once he is 14 off it; the walk on from there is his route's, not the cover's)
        String at = c.blockPosition().subtract(o).toShortString(); float hp = c.getHealth(); int secs = (t[0] - s2542T) / 20; var now = c.currentTask;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(70), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int x = -24; x <= 46; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
        check(!dead, "dead in his box by the spawner (" + secs + " s)");
        check(s2542Near > 4, "the spawner known by his senses, his way on past it: within " + Math.round(s2542Near) + " of it (at " + at + " o-relative after " + secs + " s, health " + hp + ", doing " + now + ")");
        check(off >= 14, "boxed by a spawner he saw, nothing to eat: still " + Math.round(off) + " off it after " + secs + " s (doing " + now + ")");
        check(s2542Out >= 0, "boxed by a spawner he saw, nothing to eat: never out of his box in " + secs + " s (doing " + now + ")");
        pass(stage, t, "out of his box at " + s2542Out / 20 + " s, never nearer the spawner than " + Math.round(s2542Near) + ", health " + hp);
        return true;
    }
}
