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
            case 2548: return st2548(stage, t, c, h, level, mock);
            case 2549: return st2549(stage, t, c, h, level, mock);
            case 2547: return st2547(stage, t, c, h, level, mock);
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

    /** Stage 2547 (counted run 1 on 091b9554 12-16 21:10:14-21:17:37: his way to an ore went into a pond and dug down from its floor, "cost 51.3", each dig there priced by its time alone while his air ran on, doBreak's own word "floating in the water ... ~100 s a block"; drowned three times, 20 -> 5). A 3x3 pond 5 deep in obsidian, the stone under it the only way down (steps cut from its floor), the goal 4 under its floor, a stone pickaxe: five digs at a fifth of their speed in the water, ~19 s, on a 15 s breath. No way of his digs there under water past his air. */
    static boolean st2547(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52200, 80, 44200), goal = o.offset(0, -10, 0), me = o.offset(3, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] != 20) return true;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -12, -8), o.offset(8, -1, 8))) level.setBlock(q, Blocks.OBSIDIAN.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(8, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, -5, -1), o.offset(1, -1, 1))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // (the pond, 5 deep)
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, -10, -1), o.offset(1, -6, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (the one way down: the stone under it, steps cut down from its floor)
        c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
        c.getFoodData().setFoodLevel(20); c.setHealth(20f); c.setAirSupply(c.getMaxAirSupply());
        c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
        var pl = com.claudemod.entity.nav.ActionPath.plan(c, level, me, goal, 0.5, false, 8000);
        String acts = pl == null ? "none" : pl.acts().toString();
        int wetDigs = 0; if (pl != null) for (var a : pl.acts()) if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Dig d && Math.abs(d.pos().getX() - o.getX()) <= 1 && Math.abs(d.pos().getZ() - o.getZ()) <= 1 && d.pos().getY() <= o.getY() - 6) wetDigs++;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -12, -8), o.offset(8, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        check(pl == null || wetDigs == 0, "a way down through the pond's floor, " + wetDigs + " stone dug from under its water with a stone pick (~" + wetDigs * 19 / 5 + " s at a fifth of the speed, his breath 15 s): " + acts);
        pass(stage, t, "no way of his digs under water past his air (" + acts + ")");
        return true;
    }

    private static int s2548T = -1; private static java.util.List<BlockPos> s2548W;
    /** Stage 2548 (counted run 1 on 091b9554 12-16 21:29:35-21:30:01: walled in up his 4-high tower, shot by a skeleton, he dug down through its middle and left its walls hanging 4-5 over the ground; each take-up after: "his dirt (cover) at 561, 83, -237: the way to it puts 1 block(s) down, each one more to take up: left standing"; floating blocks at the surface). Six blocks of his hanging 4 and 5 up round an empty column, him on the ground by it with blocks to put, a take-up queued on each: all six his again in 40 s, nothing of his left hanging. */
    static boolean st2548(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52400, 80, 44400);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2548T = -1; s2548W = null; mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -8), o.offset(8, -1, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(8, 10, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 40)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20f);
            c.teleportTo(level, o.getX() + 0.5, o.getY() + 4, o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.fallDistance = 0;
            s2548W = new java.util.ArrayList<>(); // (his walls, round the column he stood in 4 up, booked as he put them)
            for (int y = 4; y <= 5; y++) for (BlockPos q : new BlockPos[] {o.offset(0, y, -1), o.offset(1, y, 0), o.offset(0, y, 1)}) { level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.DIRT.defaultBlockState(), Blocks.AIR.defaultBlockState()); s2548W.add(q.immutable()); }
        }
        if (t[0] == 24) { // (down the column he dug, onto the ground beside it)
            c.teleportTo(level, o.getX() + 2.5, o.getY(), o.getZ() + 2.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0;
            int booked = 0; for (BlockPos q : s2548W) if (com.claudemod.entity.life.TempLedger.entry(c, q) != null) booked++;
            check(booked == s2548W.size(), "setup: " + booked + " of his " + s2548W.size() + " walls on his book");
            c.tasks.clear(); for (BlockPos q : s2548W) c.tasks.add(new com.claudemod.entity.life.Task.Break(q)); s2548T = t[0]; // (the take-up, as his litter fetch queues it)
        }
        if (s2548T < 0 || t[0] <= s2548T) return true;
        int left = 0; for (BlockPos q : s2548W) if (!level.getBlockState(q).isAir()) left++;
        if (left > 0 && t[0] - s2548T < 20 * 40) return true;
        java.util.List<String> hanging = new java.util.ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 1, -8), o.offset(8, 10, 8))) if (!level.getBlockState(q).isAir() && com.claudemod.entity.life.TempLedger.entry(c, q) != null && level.getBlockState(q.below()).isAir()) hanging.add(q.subtract(o).toShortString());
        int secs = (t[0] - s2548T) / 20; String now = String.valueOf(c.currentTask);
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -8), o.offset(8, 10, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(16))) e.discard();
        check(left == 0, "his walls hanging 4-5 up after he dug down his tower: " + left + " of " + s2548W.size() + " still up after " + secs + " s (doing " + now + ")");
        check(hanging.isEmpty(), "blocks of his left hanging: " + hanging);
        pass(stage, t, "all " + s2548W.size() + " walls his again in " + secs + " s, nothing of his left hanging");
        return true;
    }

    private static int s2549T = -1, s2549Fight; private static net.minecraft.world.entity.monster.Zombie s2549Z;
    /** Stage 2549 (D2D's stage 2536 on a64211f0 12-16 22:10:25: in his tunnel 3 under a cave's floor, "a Zombie 10.4 off is coming for him (heard, on him in ~2.1 s ...): squared up", "fight ~102 s ...: fight", the Attack "can hit false, its way to him false", 15 s lost). A zombie after him on the cave floor 10 off, him in his sealed tunnel 3 under it, his walk east along it: no fight, no stand, the walk done. */
    static boolean st2549(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52600, 80, 44600), to = o.offset(30, -3, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2549T = -1; s2549Fight = 0; if (s2549Z != null) s2549Z.discard(); s2549Z = null; mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60), m -> m != s2549Z)) m.discard();
        if (t[0] == 20) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -8, -10), o.offset(36, 10, 10))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -6), o.offset(12, 6, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave
            for (BlockPos q : BlockPos.betweenClosed(o.offset(5, -3, 0), o.offset(31, -2, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // his tunnel, 3 under its floor, sealed
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            c.setHealth(12f); c.getFoodData().setFoodLevel(17); level.setDayTime(3000);
            c.teleportTo(level, o.getX() + 21.5, o.getY() - 3, o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.fallDistance = 0;
        }
        if (t[0] == 40) {
            var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 11.5, o.getY(), o.getZ() + 0.5, 0, 0); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2549Z = z;
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; s2549T = t[0]; // (standing between his digs, as live: the walk on in 15 s)
        }
        if (s2549T < 0 || t[0] <= s2549T) return true;
        if (s2549Z != null && s2549Z.isAlive()) s2549Z.setTarget(c);
        if (t[0] - s2549T < 20 * 15) { if (!(c.currentTask instanceof com.claudemod.entity.life.Task.Attack) && !c.tasks.stream().anyMatch(k -> k instanceof com.claudemod.entity.life.Task.Attack)) { c.tasks.clear(); c.currentTask = null; } } else if (t[0] - s2549T == 20 * 15) c.tasks.addLast(new com.claudemod.entity.life.Task.GoTo(to, 1));
        boolean fight = c.currentTask instanceof com.claudemod.entity.life.Task.Attack || c.tasks.stream().anyMatch(k -> k instanceof com.claudemod.entity.life.Task.Attack);
        if (fight) s2549Fight++;
        if ((t[0] - s2549T) % 20 == 0) { var zp = s2549Z == null ? null : s2549Z.getNavigation().createPath(c, 1); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2549 {} s: he at {}, zombie at {} ({} off), its path {} (reach {}), fight ticks {}, doing {}", (t[0] - s2549T) / 20, c.blockPosition().subtract(o).toShortString(), s2549Z == null ? "-" : s2549Z.blockPosition().subtract(o).toShortString(), s2549Z == null ? -1 : (int) s2549Z.distanceTo(c), zp == null ? "null" : zp.getEndNode(), zp != null && zp.canReach(), s2549Fight, c.currentTask); }
        boolean there = c.blockPosition().getX() >= to.getX() - 1;
        if ((!there || t[0] - s2549T < 20 * 15) && t[0] - s2549T < 20 * 40) return true;
        int secs = (t[0] - s2549T) / 20; String at = c.blockPosition().subtract(o).toShortString(), now = String.valueOf(c.currentTask);
        if (s2549Z != null) s2549Z.discard(); s2549Z = null; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -8, -10), o.offset(36, 10, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setHealth(20f);
        check(s2549Fight == 0, "a zombie 10 off on the cave floor over his sealed tunnel, no way either way, fought: " + s2549Fight / 20.0 + " s of Attack, at " + at + " after " + secs + " s (doing " + now + ")");
        check(there, "his walk along his tunnel not done 25 s after it was given: at " + at + " (doing " + now + ")");
        pass(stage, t, "no fight with the zombie he can't get to nor it to him, his walk done in " + secs + " s");
        return true;
    }
}
