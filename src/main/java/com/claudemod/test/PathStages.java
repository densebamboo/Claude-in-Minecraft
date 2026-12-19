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
            case 2573: return st2573(stage, t, c, h, level, mock);
            case 2579: return st2579(stage, t, c, h, level, mock);
            case 2589: return st2589(stage, t, c, h, level, mock);
            case 2590: return st2590(stage, t, c, h, level, mock);
            case 2623: return st2623(stage, t, c, h, level, mock);
            case 2624: return st2624(stage, t, c, h, level, mock);
            case 2627: return st2627(stage, t, c, h, level, mock);
            case 2632: return st2632(stage, t, c, h, level, mock);
            case 2634: return st2634(stage, t, c, h, level, mock);
            case 2628: return st2628(stage, t, c, h, level, mock);
            case 2638: return st2638(stage, t, c, h, level, mock);
            case 2640: case 2646: return st2640(stage, t, c, h, level, mock);
            case 2645: return st2645(stage, t, c, h, level, mock);
            case 2647: return st2647(stage, t, c, h, level, mock);
            case 2649: return st2649(stage, t, c, h, level, mock);
            case 2654: return st2654(stage, t, c, h, level, mock);
            case 2669: return st2669(stage, t, c, h, level, mock);
            case 2670: return st2670(stage, t, c, h, level, mock);
            case 2674: return st2674(stage, t, c, h, level, mock);
            case 2676: return st2676(stage, t, c, h, level, mock);
            case 2635: return st2635(stage, t, c, h, level, mock);
            case 2682: return st2682(stage, t, c, h, level, mock);
            case 2683: return st2683(stage, t, c, h, level, mock);
            case 2685: return st2685(stage, t, c, h, level, mock);
            case 2686: return st2686(stage, t, c, h, level, mock);
            case 2690: return st2690(stage, t, c, h, level, mock);
            case 2694: return st2694(stage, t, c, h, level, mock);
            case 2696: return st2696(stage, t, c, h, level, mock);
            case 2710: case 2721: return st2710(stage, t, c, h, level, mock);
            case 2713: return st2713(stage, t, c, h, level, mock);
            case 2716: return st2716(stage, t, c, h, level, mock);
            case 2723: return st2723(stage, t, c, h, level, mock);
            case 2725: return st2725(stage, t, c, h, level, mock);
            case 2728: return st2728(stage, t, c, h, level, mock);
            case 2729: return st2729(stage, t, c, h, level, mock);
            case 2730: return st2730(stage, t, c, h, level, mock);
            case 2731: return st2731(stage, t, c, h, level, mock);
            case 2736: return st2736(stage, t, c, h, level, mock);
            case 2739: return st2739(stage, t, c, h, level, mock);
            case 2740: return st2740(stage, t, c, h, level, mock);
            case 2744: return st2744(stage, t, c, h, level, mock);
            case 2737: return st2737(stage, t, c, h, level, mock);
            case 2738: return st2738(stage, t, c, h, level, mock);
            case 2658: return st2658(stage, t, c, h, level, mock);
            case 2642: return st2642(stage, t, c, h, level, mock);
            case 2619: return st2619(stage, t, c, h, level, mock);
            case 2609: return st2609(stage, t, c, h, level, mock);
            case 2605: return st2605(stage, t, c, h, level, mock);
            case 2604: return st2604(stage, t, c, h, level, mock);
            case 2603: return st2603(stage, t, c, h, level, mock);
            case 2595: return st2595(stage, t, c, h, level, mock);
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
    private static int s2573T = -1, s2573Fight = -1, s2573Asked, s2573Covers0, s2573Stay = -1, s2573In = -1, s2573Out = -1; private static String s2573CL, s2573FF, s2573Run, s2573Open, s2573OutSaid; private static net.minecraft.world.entity.monster.Zombie s2573Z; private static net.minecraft.world.entity.monster.Skeleton s2573S; private static java.util.List<BlockPos> s2573All = java.util.List.of();
    /** Stage 2573 (rehearsal s1-8bb4 on 8bb45866, 05:33:34-46: walled in his box in a cave at 20 HP, a zombie 9 off he could not see and a skeleton 23 off. cover.leave: "fight ~244 s (Zombie: fight ~2 s ...; counted Zombie 9 unseen), then among the other 1 ~242 s": out, his box opened toward the zombie. Out there fight.flee counted the skeleton into the same fight, "fight ~1075 s (7 swings, ~11 HP of hits); run ~521 s": run, and walled in with the zombie in a wall cell, six hits, 20 to 5 HP. From in his box the walls hid the skeleton from the fight's count, and the same mobs were priced twice two ways). Here: the box, a hurt zombie 8 off after him, a skeleton 22 off on him with a line to his box's door. Leaving to fight, then running from the same two, is red. */
    static boolean st2573(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53000, 80, 45000), lo = o.offset(-12, -4, -10), hi = o.offset(34, 10, 10);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(12, 0, 0)), 3, o.offset(12, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); s2573T = s2573Fight = s2573Stay = s2573In = s2573Out = -1; s2573Asked = 0; s2573Run = s2573OutSaid = null; if (s2573Z != null) s2573Z.discard(); if (s2573S != null) s2573S.discard(); s2573Z = null; s2573S = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80), m -> m != s2573Z && m != s2573S)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, 0), o.offset(30, 2, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave: a passage east, his box in it, so they come at it from the east and its door is on the skeleton's line
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); return true; }
        if (t[0] < 30) return true;
        if (s2573T < 0) { // walled in as walling himself in leaves him, its blocks in and its wait on; the zombie out on the cave floor after him, the skeleton down the cave on him
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); for (int y = 0; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(o.above(y).relative(d)); cells.add(o.above(2)); s2573All = cells;
            java.util.List<com.claudemod.entity.life.Task> box = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); for (BlockPos q : cells) box.add(new com.claudemod.entity.life.Task.Place(q, Items.COBBLESTONE)); var wait = new com.claudemod.entity.life.Task.Wait(400, false); box.add(wait);
            for (int i = cells.size() - 1; i >= 0; i--) down.add(new com.claudemod.entity.life.Task.Break(cells.get(i))); down.add(new com.claudemod.entity.life.Task.Pickup(40)); box.addAll(down);
            for (BlockPos q : cells) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            s2573Z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); s2573Z.moveTo(o.getX() + 9.5, o.getY(), o.getZ() + 0.5, 90, 0); s2573Z.setHealth(5f); s2573Z.setPersistenceRequired(); /* (hurt: the fight he broke off before he shut himself in, "kill in 1") */ level.addFreshEntity(s2573Z);
            s2573S = net.minecraft.world.entity.EntityType.SKELETON.create(level); s2573S.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s2573S.moveTo(o.getX() + 22.5, o.getY(), o.getZ() + 0.5, 90, 0); s2573S.setNoAi(true); s2573S.setPersistenceRequired(); level.addFreshEntity(s2573S);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(18); c.getFoodData().setSaturation(0); /* (food 18 as live: "health 20 food 18") */
            set(c, "digInAt", o.immutable()); set(c, "digInTick", c.tickCount); set(c, "digInRise", 0); set(c, "digInTasks", box); set(c, "shutTasks", box); // (a cell he shut himself in, as live: healed in there its choice is asked from 5 s on)
            for (var x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(wait); c.tasks.addAll(down); s2573Covers0 = c.work.coversMade;
            s2573CL = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] cover.leave"); s2573Open = com.claudemod.entity.life.MindLog.lastAbout("opens toward the"); s2573FF = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] fight.flee"); s2573T = t[0]; return true; }
        for (var m : new net.minecraft.world.entity.Mob[] {s2573Z, s2573S}) if (m != null && m.isAlive()) { m.setTarget(c); if (t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
        String cl = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] cover.leave"), ff = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] fight.flee");
        if (!cl.equals(s2573CL)) { s2573CL = cl; s2573Asked++; } String op = com.claudemod.entity.life.MindLog.lastAbout("opens toward the"); if (s2573Fight < 0 && !op.equals(s2573Open)) { s2573Fight = t[0]; String ch = com.claudemod.entity.life.MindLog.lastAbout("hostile(s) about"); /* (his box's own choice, campHold's line: leaveCover's "cover.leave (health 20, 2 about)" said the same tick has neither price) */ var ms = java.util.regex.Pattern.compile("stay up ~(\\d+) s").matcher(ch); var mf = java.util.regex.Pattern.compile("; fight ~(\\d+) s").matcher(ch); if (ms.find()) s2573Stay = Integer.parseInt(ms.group(1)); if (mf.find()) s2573In = Integer.parseInt(mf.group(1)); } // (his box opened to meet them: cover.leave's own prices then)
        if (s2573Fight > 0 && t[0] - s2573Fight <= 200 && (t[0] - s2573Fight) % 10 == 5 && s2573Z.isAlive()) { String said = c.work.fleeOddsForTest(s2573Z); var mo = java.util.regex.Pattern.compile(" \\| fight (\\d+) run").matcher(said); if (mo.find() && Integer.parseInt(mo.group(1)) > s2573Out) { s2573Out = Integer.parseInt(mo.group(1)); s2573OutSaid = said; } } // (his box open to them: the same fight, priced where he now stands, the dearest of it)
        if (!ff.equals(s2573FF)) { s2573FF = ff; if (s2573Fight > 0 && s2573Run == null && (ff.contains(": run (Decide.choose)") || ff.contains(": shut in (Decide.choose)"))) s2573Run = ff; }
        if ((t[0] - s2573T) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2573 {} s: health {}, doing {}, {} queued, zombie {} off at {} (aware {}, lately {}, its target {}), skeleton aware {}, known within 12 {}, covers made {}; {}", (t[0] - s2573T) / 20, c.getHealth(), c.currentTask, c.tasks.size(), s2573Z == null || !s2573Z.isAlive() ? -1 : (int) s2573Z.distanceTo(c), s2573Z == null ? "-" : s2573Z.blockPosition().subtract(o).toShortString(), s2573Z != null && com.claudemod.entity.life.Perception.aware(c, s2573Z), s2573Z != null && com.claudemod.entity.life.Perception.lately(c, 24).contains(s2573Z), s2573Z == null ? "-" : String.valueOf(s2573Z.getTarget()), s2573S != null && com.claudemod.entity.life.Perception.aware(c, s2573S), com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(12), x -> x.isAlive()).stream().map(x -> x.getType().getDescription().getString()).toList(), c.work.coversMade - s2573Covers0, cl.length() > 300 ? cl.substring(0, 300) : cl);
        if (c.isAlive() && s2573Run == null && !(s2573Fight > 0 && (t[0] - s2573Fight > 200 || !s2573Z.isAlive())) && t[0] - s2573T < 20 * 40) return true;
        int covers = c.work.coversMade - s2573Covers0; boolean alive = c.isAlive();
        String how = "cover.leave asked " + s2573Asked + " time(s), " + (s2573Fight < 0 ? "his box never opened to meet them" : "his box opened to meet them " + (s2573Fight - s2573T) / 20.0 + " s in, the fight priced ~" + s2573In + " s from in there against ~" + s2573Stay + " s of holding" + (s2573Out < 0 ? "" : ", out here ~" + s2573Out + " s (" + s2573OutSaid + ")")) + "; health " + (alive ? c.getHealth() : 0) + ", covers made after " + covers + "; last cover.leave: " + (cl.length() > 400 ? cl.substring(0, 400) : cl) + (s2573Run == null ? "" : "; then fight.flee: " + (s2573Run.length() > 400 ? s2573Run.substring(0, 400) : s2573Run));
        s2573Z.discard(); s2573S.discard(); s2573Z = null; s2573S = null; for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); set(c, "digInAt", null); set(c, "digInTasks", null); set(c, "shutTasks", null); c.attempts.clear(); c.work.forgetFight(); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20);
        ClaudeBodyTest.hEnd(c, level, o); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, ItemStack.EMPTY); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(alive, "dead: " + how);
        check(s2573Asked > 0, "setup: his cover's choice never asked: " + how);
        check(s2573Run == null, "out of his box to fight the zombie, then running from the same two: " + how);
        check(s2573Out < 0 || s2573In < 0 || s2573Stay < 0 || s2573Out <= Math.max(s2573In, s2573Stay), "out of his box for a fight that, priced where he now stands against the same two, costs more than the hold he left: " + how);
        pass(stage, t, how); return true;
    }
    private static void set(ClaudeEntity c, String f, Object v) { try { var fl = c.work.getClass().getDeclaredField(f); fl.setAccessible(true); fl.set(c.work, v); } catch (Exception e) { check(false, "setup: WorkGoal." + f + " not set (" + e + ")"); } }
    private static int s2589T = -1, s2589Asked; private static double s2589Up; private static String s2589CL, s2589Pick; private static final net.minecraft.world.entity.monster.Skeleton[] s2589S = new net.minecraft.world.entity.monster.Skeleton[2];
    /** Stage 2589 (2412 on 7732392e, D2D 12-17, wip/keep-2412-7732392e+wt-d2dred-1.log 09:56:18: shut in his box a cell down in the cave's floor, two skeletons in the cave, "cover.leave (2 hostile(s) about, health 20, 6 s in): stay up ~494 s ...; out to them ~704 s ...; up to the surface ~235 s (9 up from in here ~157 s, his walls never opened, 3 of its dug cell(s) in their sight ...): up to the surface". His shaft went up the cave's open air in their lines, a pole: shot on it at 62, and each arrow's knock puts him off a 1-wide pole (stage 2585, 5 of 5): off it among them, 3 arrows). Here: 2412's cave, his box there as he left it, the two skeletons in the cave with their lines on the cells over his lid, his walk on west to where his pile was: the pole is priced with its knock-off, and holding or the tunnel wins over it. */
    static boolean st2589(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(54612, 60, 46612), feet = o.offset(-1, -1, 0), lo = o.offset(-40, -3, -12), hi = o.offset(16, 7, 12);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(-37, 0, 0)), 2, o.offset(-37, 0, 0)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); s2589T = -1; s2589Asked = 0; s2589Up = -1; s2589Pick = null; for (int k = 0; k < 2; k++) { if (s2589S[k] != null) s2589S[k].discard(); s2589S[k] = null; } }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> m != s2589S[0] && m != s2589S[1])) m.discard();
        if (t[0] == 10) { // 2412's cave, as there
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, 0, -7), o.offset(6, 4, 7))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -1), o.offset(-2, 4, 0))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(7, 0, 5), o.offset(10, 1, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, 6), o.offset(10, 1, 9))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-38, 0, 0), o.offset(-17, 1, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            level.setBlock(feet, Blocks.AIR.defaultBlockState(), 2 | 16); // (his hole, a cell down in the floor)
            ClaudeBodyTest.hStart(c, h, level, mock, o.offset(2, 0, 0)); level.setDayTime(15000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight();
            c.getInventory().items.set(0, new ItemStack(Items.WOODEN_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.WOODEN_PICKAXE)); c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.GRANITE, 2)); c.getInventory().add(new ItemStack(Items.ANDESITE, 1)); c.getInventory().add(new ItemStack(Items.STICK, 5)); // (his kit as live)
            return true; }
        if (t[0] < 30) return true;
        if (s2589T < 0) { // shut in as shutting himself in leaves him: his head's cell walled round, the lid over it, its wait on, his walk west after it
            c.teleportTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5);
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(feet.above().relative(d)); cells.add(feet.above(2)); cells.add(feet.above(3)); // (his lid and a second block of his over it, as live: "cobblestone at 52811, 61, 52412 (cover)", "granite at 52811, 62, 52412 (cover)")
            java.util.List<com.claudemod.entity.life.Task> box = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); for (BlockPos q : cells) box.add(new com.claudemod.entity.life.Task.Place(q, Items.COBBLESTONE)); var wait = new com.claudemod.entity.life.Task.Wait(400, false); box.add(wait);
            for (int i = cells.size() - 1; i >= 0; i--) down.add(new com.claudemod.entity.life.Task.Break(cells.get(i))); down.add(new com.claudemod.entity.life.Task.Pickup(40)); box.addAll(down);
            for (BlockPos q : cells) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true;
            set(c, "digInAt", feet.immutable()); set(c, "digInTick", c.tickCount); set(c, "digInRise", 0); set(c, "digInTasks", box); set(c, "shutTasks", box);
            for (var x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(wait); c.tasks.addAll(down); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(-37, 0, 0), 0.3)); // (on to where his pile was, as live: "on his way to 52775, 60, 52412")
            for (int k = 0; k < 2; k++) { var sk = net.minecraft.world.entity.EntityType.SKELETON.create(level); BlockPos sp = k == 0 ? o.offset(1, 0, -1) : o.offset(-1, 0, -6); // (live: "Skeleton 1 unseen (asked for), Skeleton 6 unseen", their lines on the cave's air over his lid)
                sk.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 0, 0); sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); sk.setNoAi(true); sk.setPersistenceRequired(); level.addFreshEntity(sk); sk.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, sk); s2589S[k] = sk; }
            com.claudemod.entity.life.CaveMap.reset(c); s2589Tried(c).add(feet.immutable()); // (the cave over his lid not on his cave map, as live: the arena's cave read as "out in the open" by it, its trip from his hole only) // (his tunnel on from here tried, as live: its third dig down refused over a drop, then the weak-kit cover shut him in again at 52811, 59, 52412)
            var sh = com.claudemod.entity.nav.WaysOut.shaft(c, level); s2589Up = sh != null && sh.stand().equals(feet) ? sh.s() : -1; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2589: shut in at {}, the shaft from in here {}", feet.toShortString(), sh == null ? "none" : sh.stand().toShortString() + " up to " + sh.top() + " ~" + Math.round(sh.s()) + " s");
            s2589CL = com.claudemod.entity.life.MindLog.lastAbout("hostile(s) about"); s2589T = t[0]; return true; }
        for (var m : s2589S) if (m != null && m.isAlive()) { m.setTarget(c); if (t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
        String cl = com.claudemod.entity.life.MindLog.lastAbout("hostile(s) about"); if (!cl.equals(s2589CL)) { s2589CL = cl; s2589Asked++; } // (his box's own choice, campHold's line, cut short in his log: its pick is read off what he does)
        boolean up = c.currentTask instanceof com.claudemod.entity.life.Task.Shaft || c.tasks.stream().anyMatch(x -> x instanceof com.claudemod.entity.life.Task.Shaft); if (up && s2589Pick == null) s2589Pick = "up to the surface";
        if ((t[0] - s2589T) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2589 {} s: at {} health {} doing {}, {} queued", (t[0] - s2589T) / 20, c.blockPosition().subtract(feet).toShortString(), c.getHealth(), c.currentTask, c.tasks.size());
        if (c.isAlive() && s2589Pick == null && s2589Asked < 2 && t[0] - s2589T < 20 * 30) return true;
        String pick = s2589Pick == null ? "" : s2589Pick, how = (t[0] - s2589T) / 20.0 + " s in his box, his box's choice asked " + s2589Asked + " time(s), " + (s2589Pick == null ? "held" : "up his shaft") + ", the shaft from in here ~" + Math.round(s2589Up) + " s, doing " + c.currentTask + "; last: " + s2589CL;
        for (int k = 0; k < 2; k++) { if (s2589S[k] != null) s2589S[k].discard(); s2589S[k] = null; } boolean alive = c.isAlive(); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); set(c, "digInAt", null); set(c, "digInTasks", null); set(c, "shutTasks", null); s2589Tried(c).remove(feet); c.attempts.clear(); c.work.forgetFight(); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0;
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(alive, "dead in his box: " + how);
        check(s2589Up > 0 && (s2589Asked > 0 || s2589Pick != null), "setup: no shaft from in his box, or his box's choice never asked: " + how);
        check(!pick.startsWith("up to the surface"), "up the cave's open air on a pole in their lines, its knock-off unpriced: " + how);
        pass(stage, t, how); return true;
    }
    @SuppressWarnings("unchecked") private static java.util.Set<BlockPos> s2589Tried(ClaudeEntity c) { try { var fl = c.work.getClass().getDeclaredField("tunnelOut"); fl.setAccessible(true); var s0 = (java.util.Set<BlockPos>) fl.get(null); if (s0 == null) { s0 = new java.util.HashSet<>(); fl.set(null, s0); } return s0; } catch (Exception e) { check(false, "setup: WorkGoal.tunnelOut (" + e + ")"); return new java.util.HashSet<>(); } }
    private static net.minecraft.world.entity.monster.Creeper s2590C;
    /** Stage 2590 (D2D 12-17; rehearsal s1-ea5a, wip/reh-s1-ea5a.log 12:26:26: a lone creeper 6 off, health 20, armor 8, a diamond sword and the shield, "fight ~814 s (3 swings, ~9 HP of hits); run ~470 s": run, a detour and a shut-in; 12:29:00, a creeper 14 off counted into three zombies' and a spider's fight, "fight ~106 s" to "fight ~920 s ... run ~659 s": broken off, the run past them, 20 -> 8). The fight's blast chance was 0.45, his record of 11-05..11-09, before his fuse-clock moves; and behind his plug one creeper across it read "back among 1 ~1138 s": the count of creepers passed as the blasts expected. Here: him at 20 HP, armor 0, a diamond sword and the shield, his record of creeper fights as Worlds 19-21 have it with the shield in hand (125, a blast in 4, ~0.8 HP each), a lone creeper 5 off: the fight priced under the run, and the same creeper across his plug no reason to hold behind it. */
    static boolean st2590(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(54800, 80, 47000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2590C != null) s2590C.discard(); s2590C = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2590C)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.CombatLog.forgetHitsForTest(c);
            try { com.claudemod.entity.life.CombatLog.class.getMethod("blastsForTest", ClaudeEntity.class, boolean.class, int.class, int.class, double.class).invoke(null, c, true, 125, 4, 3.2); } catch (ReflectiveOperationException e) { com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2590: no creeper record to set here ({}): its weights", e.toString()); } // (his record, Worlds 19-21: a sword and the shield, 4 blasts in 125 fights, 0.3-1.4 HP each)
            return true; }
        if (t[0] == 30) { s2590C = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2590C.moveTo(o.getX() + 5.5, o.getY(), o.getZ() + 0.5, 90, 0); s2590C.setNoAi(true); s2590C.setPersistenceRequired(); level.addFreshEntity(s2590C); s2590C.setTarget(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 32) return true;
        String flee = c.work.fleeOddsForTest(s2590C); // "run | ... | fight N run M"
        String held; try { // his plug, the creeper shut out across it, him at 20 HP
            set(c, "plugCells", new java.util.HashSet<>(java.util.List.of(o.offset(2, 0, 0), o.offset(2, 1, 0)))); set(c, "plugFrom", new java.util.ArrayList<>(java.util.List.of(s2590C.getUUID()))); set(c, "plugHoldFrom", -1);
            var ph = c.work.getClass().getDeclaredMethod("plugHold", BlockPos.class); ph.setAccessible(true); Object m = ph.invoke(c.work, (BlockPos) null);
            var why = c.work.getClass().getDeclaredField("plugHoldWhy"); why.setAccessible(true); held = m == null ? null : String.valueOf(why.get(c.work));
        } catch (ReflectiveOperationException e) { held = "setup: " + e; }
        set(c, "plugCells", null); set(c, "plugFrom", null); set(c, "plugHoldFrom", -1);
        String how = "a lone creeper 5 off, health 20, armor 0, a diamond sword and the shield: fight.flee " + flee + "; behind his plug with it across: " + (held == null ? "no hold" : held);
        s2590C.discard(); s2590C = null; c.work.forgetFight(); com.claudemod.entity.life.CombatLog.forgetHitsForTest(c); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(held == null || !held.startsWith("setup"), how);
        check(flee.startsWith("fight"), "a lone creeper, a diamond sword and the shield in hand, his record of them in it: the fight priced over the run: " + how);
        check(held == null, "behind his plug for one creeper, a diamond sword and the shield in hand: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Creeper s2595C;
    /** Stage 2595 (D2D 12-17: his creeper record lived in each world's combat.jsonl, so a new world started him back on the 11-05..11-09 weights, 0.45 armed). Here: 2590's scene with no record of his own (none in this world either): the weights his record over Worlds 19-21 gives (a sword and the shield 4 blasts in 129) price the fight under the run; and a record of his own kept outside the world is read over this world's. */
    static boolean st2595(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(55200, 80, 47400);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2595C != null) s2595C.discard(); s2595C = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2595C)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.CombatLog.forgetHitsForTest(c);
            try { com.claudemod.entity.life.CombatLog.class.getMethod("blastsForTest", ClaudeEntity.class, boolean.class, int.class, int.class, double.class).invoke(null, c, true, 0, 0, 0.0); } catch (ReflectiveOperationException e) { } // (no record of his own: the weights)
            return true; }
        if (t[0] == 30) { s2595C = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2595C.moveTo(o.getX() + 5.5, o.getY(), o.getZ() + 0.5, 90, 0); s2595C.setNoAi(true); s2595C.setPersistenceRequired(); level.addFreshEntity(s2595C); s2595C.setTarget(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 32) return true;
        String flee = c.work.fleeOddsForTest(s2595C), own;
        java.nio.file.Path tmp = null; // his own record outside the world: a file of 20 creeper fights with the shield, half blasts, read over this world's
        try { tmp = java.nio.file.Files.createTempDirectory("claude-records"); com.claudemod.entity.life.LearnedStore.rootOverride = tmp;
            var flag = com.claudemod.entity.life.CombatLog.class.getField("ownRecordForTest"); flag.setBoolean(null, true);
            var f = (java.nio.file.Path) com.claudemod.entity.life.CombatLog.class.getMethod("botLogForTest", ClaudeEntity.class).invoke(null, c); java.nio.file.Files.createDirectories(f.getParent());
            StringBuilder sb = new StringBuilder(); for (int i = 0; i < 20; i++) sb.append("{\"n\":").append(i).append(",\"outcome\":\"won\",\"hp0\":20.0,\"offhand\":\"shield\",\"blastHp\":").append(i % 2 == 0 ? "1.0" : "0.0").append(",\"foes\":[{\"type\":\"creeper\"}]}\n"); java.nio.file.Files.writeString(f, sb);
            com.claudemod.entity.life.CombatLog.forgetHitsForTest(c); double p = (double) com.claudemod.entity.life.CombatLog.class.getMethod("blastChance", ClaudeEntity.class, boolean.class).invoke(null, c, true);
            own = String.format("%.3f", p);
        } catch (ReflectiveOperationException | java.io.IOException e) { own = "none (" + e + ")"; }
        finally { com.claudemod.entity.life.LearnedStore.rootOverride = null; try { com.claudemod.entity.life.CombatLog.class.getField("ownRecordForTest").setBoolean(null, false); } catch (ReflectiveOperationException e) { } com.claudemod.entity.life.CombatLog.forgetHitsForTest(c);
            if (tmp != null) try (var w = java.nio.file.Files.walk(tmp)) { w.sorted(java.util.Comparator.reverseOrder()).forEach(q -> q.toFile().delete()); } catch (java.io.IOException e) { } }
        String how = "a lone creeper 5 off, health 20, armor 0, a diamond sword and the shield, no record of his own: fight.flee " + flee + "; his own record outside the world (10 blasts in 20 with the shield): blast chance " + own;
        s2595C.discard(); s2595C = null; c.work.forgetFight(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(flee.startsWith("fight"), "a lone creeper, a diamond sword and the shield, no record of his own: the fight priced over the run: " + how);
        check(own.equals("0.500"), "his own record outside the world not what was read: " + how);
        pass(stage, t, how); return true;
    }
    private static final net.minecraft.world.entity.monster.Spider[] s2603S = new net.minecraft.world.entity.monster.Spider[3];
    /** Stage 2603 (D2D 12-17, rehearsal s1-5c1c on 5c1c4202, wip/reh-s1-5c1c.log 13:40:35-13:40:50, at night by his way down: "fight.flee (4 on him (Spider 4, Creeper 6 (asked for), Spider 7, Creeper 8), health 15, armor 8): fight ~89 s (12 swings, ~2 HP of hits)", then three spiders and two creepers on him: 7 spider bites landed while his shield faced the lit creepers, 15 -> 7. His record (spider|shield 9/107, spider|bare 13/63) priced each spider's bites over his swings on it alone, at the shield's rate; and the run from them as a break-off, though they ran him down ("Spider 14.9 -> 6.2 (-2.1 b/s, its pace 5.7)"). Here: three spiders on him, 15 HP, armor 8, a diamond sword and the shield, that record: the fight's bites counted all the while each is on him, the shield's rate for the one he faces; the run priced with them keeping his pace. */
    static boolean st2603(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(55600, 80, 47800);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (int k = 0; k < 3; k++) { if (s2603S[k] != null) s2603S[k].discard(); s2603S[k] = null; } }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2603S[0] && m != s2603S[1] && m != s2603S[2])) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); // (armor 8, as live)
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(15); c.getFoodData().setFoodLevel(20);
            return true; }
        if (t[0] == 30) { for (int k = 0; k < 3; k++) { var sp = net.minecraft.world.entity.EntityType.SPIDER.create(level); double a = k * 2.1; sp.moveTo(o.getX() + 0.5 + (1.6 + k * 0.5) * Math.cos(a), o.getY(), o.getZ() + 0.5 + (1.6 + k * 0.5) * Math.sin(a), 0, 0); sp.setNoAi(true); sp.setPersistenceRequired(); level.addFreshEntity(sp); sp.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, sp); s2603S[k] = sp; } // (all three known to him: heard round him, as live)
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 32) { for (var sp : s2603S) if (sp != null) com.claudemod.entity.life.Perception.noteHeardTest(c, sp); return true; }
        c.setHealth(15); // his record of spiders, as live, put in this world's fight record and taken out after (the record is read from it)
        var rec = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve("combat.jsonl"); byte[] was = null; String said = "", ff = "";
        try { if (java.nio.file.Files.exists(rec)) was = java.nio.file.Files.readAllBytes(rec); else java.nio.file.Files.createDirectories(rec.getParent());
            java.nio.file.Files.writeString(rec, "{\"n\":0,\"offhand\":\"shield\",\"foes\":[{\"type\":\"spider\",\"hitsOnHim\":9,\"hitsTaken\":107}]}\n{\"n\":1,\"offhand\":\"air\",\"foes\":[{\"type\":\"spider\",\"hitsOnHim\":13,\"hitsTaken\":63}]}\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            com.claudemod.entity.life.CombatLog.forgetHitsForTest(c); said = c.work.fleeOddsForTest(s2603S[0]); ff = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] fight.flee");
        } catch (java.io.IOException e) { said = "setup: " + e; }
        finally { try { if (was != null) java.nio.file.Files.write(rec, was); else java.nio.file.Files.deleteIfExists(rec); } catch (java.io.IOException e) { } com.claudemod.entity.life.CombatLog.forgetHitsForTest(c); }
        var mf = java.util.regex.Pattern.compile("~(\\d+) HP of hits").matcher(said); var mr = java.util.regex.Pattern.compile(" run (\\d+)$").matcher(said);
        int fightHp = mf.find() ? Integer.parseInt(mf.group(1)) : -1, runS = mr.find() ? Integer.parseInt(mr.group(1)) : -1;
        String how = "three spiders on him, 15 HP, armor 8, a diamond sword and the shield, his spider record (shield 9/107, none 13/63): " + said + "; " + (ff.length() > 220 ? ff.substring(0, 220) : ff);
        for (int k = 0; k < 3; k++) { if (s2603S[k] != null) s2603S[k].discard(); s2603S[k] = null; } c.work.forgetFight(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(fightHp >= 0 && runS >= 0 && said.contains("3 on him"), "setup: the prices of the three not read: " + how);
        check(fightHp >= 3, "three spiders on him priced at ~" + fightHp + " HP of bites, each over his swings on it alone at the shield's rate (his record over three at once: ~5): " + how);
        check(runS >= 100, "the run from three spiders that keep his pace priced at ~" + runS + " s, as a break-off and the fight at full health after: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2604 (D2D 12-17, rehearsal s1-5c1c on 5c1c4202, wip/reh-s1-5c1c.log 13:37:20: "dusk (tick 11750, the first spawns in 71 s, 0 hostile(s) known, armor 8): carry on out here ~0 s (the night's no danger to him as he is); his lit mine 124 off ~22 s (22 s walk, there before the spawns); a hole here ~555 s (the night in it): carry on out here"; his fishing and smelting went on into the dark, then three fights by his way down at night, 20 -> 7, 0 meals at the portal). Past the early game the night was no price at all, whatever he wore or carried. Here: dusk, the open sky, armor 8, a diamond sword and the shield, 1 meal, fishing next, nothing known about, his bed 60 off: the night out priced against his bed, and the bed taken. */
    static boolean st2604(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56400, 80, 48600), bed = o.offset(60, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(bed), 2, bed); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.myStations.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80), m -> true)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(64, 4, 4))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            var st = Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST);
            level.setBlock(bed, st.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 3); level.setBlock(bed.east(), st.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.myStations.add(bed.east());
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); // (armor 8, as live)
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_SALMON, 1)); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.lastStep = new com.claudemod.entity.life.Skills.Step("fish", "", 2); for (var q : new com.claudemod.entity.life.Skills.Step[] {new com.claudemod.entity.life.Skills.Step("smelt", "cooked_cod", 1), new com.claudemod.entity.life.Skills.Step("collect", "salmon", 3), new com.claudemod.entity.life.Skills.Step("obtain", "cooked_cod", 3), new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)}) c.skillQueue.add(q); /* (his chain as live: "fish x2" for the kit's food, 5 more queued, the food steps, a smelt and the run's portal: the jobs into the dark add up) */
            return true; }
        if (t[0] < 14) return true;
        java.util.List<String> said = new java.util.ArrayList<>(); Object[] pick = com.claudemod.entity.life.Decide.nightSpot(c, level, 11750, said, false);
        String how = "dusk (tick 11750), the open sky, armor " + c.getArmorValue() + ", 1 meal, collect salmon next, his bed 60 off: " + String.join("; ", said) + ": " + pick[0];
        c.skillQueue.clear(); c.lastStep = null; c.myStations.clear(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(64, 4, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(String.join("; ", said).contains("his bed 60 off") || String.join("; ", said).contains("his bed 6"), "setup: his bed not among the night's spots: " + how);
        check(!"carry on out here".equals(pick[0]), "the night out at armor 8 with 1 meal priced at nothing, his bed 60 off: " + how);
        pass(stage, t, how); return true;
    }
    private static final net.minecraft.world.entity.Mob[] s2605M = new net.minecraft.world.entity.Mob[4];
    /** Stage 2605 (D2D 12-17, rehearsal s1-5c1c on 5c1c4202, wip/reh-s1-5c1c.log 13:40:28, at night on the land by his way down: "fight.flee (4 on him (Spider 5, Creeper 5 (asked for), Spider 6, Witch 10), health 20, armor 8): fight ~2990 s (13 swings, ~28 HP of hits); run ~348 s (~7 HP getting away ...): run", her poison 20 -> 15 on the run, the spiders on him after it). The fight killed them nearest first, the witch last, her throws over all 13 swings; an experienced player goes for her first. Here: the same four (noAi, known to him), 20 HP, armor 8, a diamond sword and the shield: her throws counted till she's dead. */
    static boolean st2605(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56800, 80, 49000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (int k = 0; k < 4; k++) { if (s2605M[k] != null) s2605M[k].discard(); s2605M[k] = null; } }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> java.util.Arrays.stream(s2605M).noneMatch(x -> x == m))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); // (armor 8, as live)
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            return true; }
        if (t[0] == 30) { var types = new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityType.SPIDER, net.minecraft.world.entity.EntityType.CREEPER, net.minecraft.world.entity.EntityType.SPIDER, net.minecraft.world.entity.EntityType.WITCH}; double[] d = {5, 5, 6, 9.5}, a = {0, 1.2, 2.4, 3.6};
            for (int k = 0; k < 4; k++) { var m = (net.minecraft.world.entity.Mob) types[k].create(level); m.moveTo(o.getX() + 0.5 + d[k] * Math.cos(a[k]), o.getY(), o.getZ() + 0.5 + d[k] * Math.sin(a[k]), 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); s2605M[k] = m; }
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 32) { for (var m : s2605M) if (m != null) com.claudemod.entity.life.Perception.noteHeardTest(c, m); return true; }
        c.setHealth(20); String said = c.work.fleeOddsForTest(s2605M[1]);
        var mf = java.util.regex.Pattern.compile("fight ~(\\d+) s \\(kill in (\\d+), ~(\\d+) HP of hits").matcher(said); int fightS = -1, hp = -1; if (mf.find()) { fightS = Integer.parseInt(mf.group(1)); hp = Integer.parseInt(mf.group(3)); }
        String how = "two spiders 5 and 6 off, a creeper 5 off, a witch 9.5 off, 20 HP, armor 8, a diamond sword and the shield: " + said;
        for (int k = 0; k < 4; k++) { if (s2605M[k] != null) s2605M[k].discard(); s2605M[k] = null; } c.work.forgetFight(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(said.contains("4 on him") && hp >= 0, "setup: the four not priced together: " + how);
        check(said.contains("counted Witch"), "the witch killed last, her throws over the whole fight (~" + hp + " HP of hits): " + how);
        check(said.startsWith("fight"), "the fight with the witch first not priced under the run: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2623Z;
    /** Stage 2623 (D2D 12-17: night.out and Decide.danger price the open night as a steady danger.hits_per_s_open_night; s1-171a's walk was priced ~0.12 HP/s and took 7 HP in its first 27 s, and how long he was out under the night sky was never logged, so the rate can't be measured). Him out under the night sky, a zombie's hit of 3, then walled in and roofed: one "[Claude night sky]" line for the stretch, its seconds, the 3 HP and the zombie that took them, ended under cover. */
    static boolean st2623(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58000, 80, 50200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2623Z != null) s2623Z.discard(); s2623Z = null; com.claudemod.entity.life.NightSky.lastSaid = ""; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2623Z)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 4, 6))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); return true; }
        if (t[0] > 10 && t[0] < 240) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setDeltaMovement(0, c.getDeltaMovement().y, 0); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); } // (held where he stands: out, then walled in)
        if (t[0] == 60) { var z = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 1.5, o.getY(), o.getZ() + 0.5, 90, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); s2623Z = z; c.hurt(level.damageSources().mobAttack(z), 3f); }
        if (t[0] == 80) { if (s2623Z != null) s2623Z.discard(); s2623Z = null; for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(1, 2, 1))) if (q.getY() == o.getY() + 2 || q.getX() != o.getX() || q.getZ() != o.getZ()) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); } // (walls round him and a roof over his head: no sky light where he stands)
        if (t[0] < 240) return true;
        String said = com.claudemod.entity.life.NightSky.lastSaid, how = "out under the night sky, a zombie's hit of 3, then walled in: " + (said.isEmpty() ? "no night sky line" : said);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(said.contains("Zombie 1 hit(s)") && !said.contains(" 0.0 HP lost"), "the stretch's hit not on its line: " + how); // (its HP by the difficulty: a mob's hit on a player scales with it)
        check(said.contains("ended by under cover"), "the stretch not ended by his cover: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2624C, s2624S;
    /** Stage 2624 (D2D 12-17, rehearsal s1-171a 18:12:37-47 at 452, 64, -258: "a creeper lit 2.4 off him, 30 ticks to the bang: out of its sight round the bend, by 452.5 -256.5 first: defused in 6 ticks", ~60 times in 10 s, while a stray with a line on that bend shot him 15 -> 5). Here: a creeper lit 2.5 east of him, a wall a step north that hides him from it, a stray to the west on him with a line on every cell behind that wall: his defuse never hides him in the stray's line (a hit or a run instead). */
    static boolean st2624(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58400, 80, 50600);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2624C != null) s2624C.discard(); if (s2624S != null) s2624S.discard(); s2624C = s2624S = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2624C && m != s2624S)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int z = -3; z <= -1; z++) for (int y = 0; y <= 2; y++) level.setBlock(o.offset(1, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); // (between him and the creeper, north of his row: a step north and it can't see him)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            c.getInventory().items.set(0, new ItemStack(Items.COOKED_COD)); c.getInventory().items.set(1, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setHealth(15); return true; } // (cod in his hand, as live: "the diamond_sword just came into his hand ... (cooked_cod before)", the swap costs the swing's charge)
        if (t[0] > 10 && t[0] < 32) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setDeltaMovement(0, c.getDeltaMovement().y, 0); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); }
        if (t[0] == 30) { var cr = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.CREEPER.create(level); cr.moveTo(o.getX() + 3.0, o.getY(), o.getZ() + 0.5, 90, 0); cr.setNoAi(true); cr.setPersistenceRequired(); level.addFreshEntity(cr); cr.setTarget(c); s2624C = cr;
            var st = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.STRAY.create(level); st.moveTo(o.getX() - 5.5, o.getY(), o.getZ() - 0.5, -90, 0); st.setNoAi(true); st.setPersistenceRequired(); st.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); level.addFreshEntity(st); st.setTarget(c); s2624S = st; }
        if (t[0] < 32) { for (var m : new net.minecraft.world.entity.Mob[] {s2624C, s2624S}) if (m != null) com.claudemod.entity.life.Perception.noteHeardTest(c, m); return true; }
        var cr = (net.minecraft.world.entity.monster.Creeper) s2624C; cr.setSwellDir(1); String plan = c.work.defusePlanForTest(cr); cr.setSwellDir(-1);
        String how = "a creeper lit 2.5 east, the wall a step north hiding him from it, a stray 6 west on him with a line on all behind that wall: " + plan;
        s2624C.discard(); s2624S.discard(); s2624C = s2624S = null; c.work.forgetFight(); c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(!plan.equals("none"), "setup: no defuse move priced: " + how);
        check(!plan.startsWith("HIDE"), "hid round the bend in the stray's line: " + how);
        pass(stage, t, how); return true;
    }
    private static final net.minecraft.world.entity.Mob[] s2627M = new net.minecraft.world.entity.Mob[6];
    /** Stage 2627 (D2D 12-17, rehearsal s1-2213 on 2213a8fe, wip/reh-s1-2213.log 22:14:49 at 555, 10, -252 under the ground: "fight.flee (6 on him (Zombie 2, Creeper 5 (asked for), Creeper 6, Creeper 8, Creeper 8, Creeper 12), health 20, armor 6, underground): fight ~24 s (16 swings, ~1 HP of hits); run ~456 s ...: fight", his creeper record bare 4 in 19 (20.3 HP), shield 0 in 40. Within 5 s a bite, a blast of 9.4 past his shield ("shield up 2t, not facing it or not warm") and two more bites, 20 -> 9. His shield's creeper record went on every creeper; it faces one. Here: the same six closing in on his east side, within 6 (noAi, on him, known), the same record, 20 HP, armor 6, a diamond sword and the shield, beef, under rock: the fight priced with the blasts his shield can't take, and he doesn't take it on. */
    static boolean st2627(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58800, 80, 51000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (int k = 0; k < 6; k++) { if (s2627M[k] != null) s2627M[k].discard(); s2627M[k] = null; } }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> java.util.Arrays.stream(s2627M).noneMatch(x -> x == m))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, (q.getY() == o.getY() - 1 || q.getY() == o.getY() + 4 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); /* (rock over him: under the ground, as live) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); /* (armor 6 and the shield, as live) */
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.CombatLog.blastsForTest(c, true, 40, 0, 0); com.claudemod.entity.life.CombatLog.blastsForTest(c, false, 19, 4, 20.3); /* (his creeper record as the live log gave it) */
            return true; }
        if (t[0] > 10 && t[0] < 32) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setDeltaMovement(0, c.getDeltaMovement().y, 0); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); }
        if (t[0] == 30) { var types = new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.CREEPER, net.minecraft.world.entity.EntityType.CREEPER, net.minecraft.world.entity.EntityType.CREEPER, net.minecraft.world.entity.EntityType.CREEPER, net.minecraft.world.entity.EntityType.CREEPER}; double[] d = {2, 4.5, 5, 5.5, 6, 6}, a = {0, -0.9, -0.4, 0.3, 0.8, 1.2}; /* (all on his east side within 6, the creepers closing in as live: his crowd counts creepers within 6, and his way out west is open, as the live run was priced) */
            for (int k = 0; k < 6; k++) { var m = (net.minecraft.world.entity.Mob) types[k].create(level); m.moveTo(o.getX() + 0.5 + d[k] * Math.cos(a[k]), o.getY(), o.getZ() + 0.5 + d[k] * Math.sin(a[k]), 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); s2627M[k] = m; }
            return true; }
        if (t[0] < 32) { for (var m : s2627M) if (m != null) com.claudemod.entity.life.Perception.noteHeardTest(c, m); return true; }
        String said = c.work.fleeOddsForTest(s2627M[1]);
        String how = "a zombie 2 off and five creepers 4.5 to 6 off on his east side, 20 HP, armor 6, a diamond sword and the shield, under rock, his creeper record bare 4/19 and shield 0/40: " + said;
        for (int k = 0; k < 6; k++) { if (s2627M[k] != null) s2627M[k].discard(); s2627M[k] = null; } c.work.forgetFight(); com.claudemod.entity.life.CombatLog.forgetHitsForTest(c); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(said.contains("6 on him"), "setup: the six not priced together: " + how);
        check(!said.startsWith("fight"), "took on five creepers and a zombie at his shield's record for every creeper: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2632 (D2D 12-17, rehearsal s1-34fe on 34fedb18, wip/reh-s1-34fe.log 22:52:49 at 487, 68, -241: "dusk (tick 11750, the first spawns in 71 s, 0 hostile(s) known, armor 6): carry on out here ~2404 s (513 s of the night out under the sky ...); his lit mine 106 off ~18 s; a hole here ~555 s: ... his lit mine", his step enter_portal by his way down ~90 off, 18 s of walking before the spawns; he walked 106 back). Here: dusk at the same tick, armor 6, the live kit, his step enter_portal and its walk queued ~100 off over open ground: carrying on is priced by the walk's time after dark (none), not the whole night, and it wins over a hole here. */
    static boolean st2632(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59600, 80, 51800);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_AXE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COOKED_COD, 4), new ItemStack(Items.SPRUCE_LOG, 35), new ItemStack(Items.COBBLESTONE, 28), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(it); /* (armor 6 and the live kit) */
            c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] < 12) return true;
        level.setDayTime(11750); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(90, 0, 40), 2.0)); /* (his step and its walk off, ~100 over the land) */
        java.util.List<String> said = new java.util.ArrayList<>(); Object[] pick = com.claudemod.entity.life.Decide.nightSpot(c, level, 11750, said, false);
        String how = "dusk at tick 11750, armor 6, his step enter_portal and its walk ~100 off: " + String.join("; ", said) + ": " + pick[0];
        c.tasks.clear(); c.lastStep = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(String.join("; ", said).contains("carry on out here ~"), "setup: carrying on not priced: " + how);
        check("carry on out here".equals(pick[0]), "a walk of ~18 s before the spawns priced as the whole night out: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2634 (D2D 12-17, rehearsal s1-34fe on 34fedb18, wip/reh-s1-34fe.log 22:53:16-22:54: "dusk (tick 12550, the first spawns in 31 s ...): carry on out here ~2525 s (513 s of the night out under the sky ...); his lit mine 30 off ~5 s ...; fish  set aside till morning: his lit mine", then the shelter step ended in his mine before dark and "fish x2 -> fishing at 358, 62, -283" ran again: its own night check priced one job. Four rounds, a conflict 3 times in 25 s). One price, dusk's: (1) at dusk with "fish x2" his next step, carrying on is priced by those jobs past dark, not the whole night, and beats a hole; (2) a step dusk set aside is refused by its own night check till morning, even before the spawns, never priced again. */
    static boolean st2634(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60000, 80, 52200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_AXE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.COOKED_COD, 4), new ItemStack(Items.SPRUCE_LOG, 35), new ItemStack(Items.COBBLESTONE, 28), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(it); /* (armor 6 and the live kit) */
            c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] < 12) return true;
        var fish = new com.claudemod.entity.life.Skills.Step("fish", "", 2);
        level.setDayTime(12550); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.lastStep = fish; c.attempts.counters.remove("duskAside:fish ");
        java.util.List<String> said = new java.util.ArrayList<>(); Object[] pick = com.claudemod.entity.life.Decide.nightSpot(c, level, 12550, said, false);
        level.setDayTime(12330); c.attempts.counters.put("duskAside:fish ", c.tickCount); String gate = com.claudemod.director.ClaudeLife.nightOutsideNo(c, level, c.blockPosition()); /* (dusk set it aside a moment ago; 12330, before the spawns, his own check asked) */
        String how = "dusk at tick 12550, armor 6, \"fish x2\" his next step: " + String.join("; ", said) + ": " + pick[0] + "; then set aside by dusk, his fish step's own night check at tick 12330: " + gate;
        c.attempts.counters.remove("duskAside:fish "); c.lastStep = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -1, -14), o.offset(14, 4, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(String.join("; ", said).contains("carry on out here ~"), "setup: carrying on not priced: " + how);
        check("carry on out here".equals(pick[0]), "two fishing jobs at dusk priced as the whole night out: " + how);
        check(gate != null, "a step dusk set aside till morning run by its own night check before the spawns: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2628S; private static int s2628Seen, s2628Shot1, s2628Shot2; private static double s2628SeenAt;
    /** Stage 2628 (D2D 12-17, the evidence for 488's corner price): a skeleton on him round a wall's end, him held at the corner (his life topped up, not the question). Vanilla RangedBowAttackGoal: it walks to a target it can't see (tick, lines 90-96), so it gets its line on him again at the corner, in his reach; its draw kept out of sight fires on its first tick of sight, and the next waits its 40-tick interval at Normal and a 20-tick draw (AbstractSkeleton.getAttackInterval, tick lines 127-140). Recorded: where it saw him again, and the gap between its first two arrows. */
    static boolean st2628(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59200, 80, 51400), me = o.offset(0, 0, -1);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2628S != null) s2628S.discard(); s2628S = null; s2628Seen = s2628Shot1 = s2628Shot2 = -1; s2628SeenAt = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2628S)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int z = -6; z <= 0; z++) for (int y = 0; y <= 2; y++) level.setBlock(o.offset(1, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); /* (the wall east of him, its end at his row's south: round it is the only line to him) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent(); return true; }
        if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setDeltaMovement(0, c.getDeltaMovement().y, 0); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); }
        if (t[0] == 30) { var sk = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.SKELETON.create(level); sk.moveTo(o.getX() + 6.5, o.getY(), o.getZ() - 3.5, 90, 0); sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); sk.setPersistenceRequired(); level.addFreshEntity(sk); sk.setTarget(c); s2628S = sk; }
        if (t[0] > 30 && s2628S != null) { s2628S.setTarget(c);
            if (s2628Seen < 0 && s2628S.getSensing().hasLineOfSight(c)) { s2628Seen = t[0]; s2628SeenAt = s2628S.distanceTo(c); }
            if (c.getHealth() < 20) { if (s2628Shot1 < 0) s2628Shot1 = t[0]; else if (s2628Shot2 < 0 && t[0] - s2628Shot1 > 5) s2628Shot2 = t[0]; c.setHealth(20); } } /* (his life topped up: the skeleton is what is measured) */
        if (t[0] < 30 + 20 * 15 && (s2628Shot2 < 0)) return true;
        String how = String.format("a skeleton round the wall's end: saw him again %.1f off at tick %d, arrows at ticks %d and %d (%s)", s2628SeenAt, s2628Seen, s2628Shot1, s2628Shot2, s2628Shot2 > 0 ? (s2628Shot2 - s2628Shot1) + " ticks apart" : "one");
        if (s2628S != null) s2628S.discard(); s2628S = null; c.work.forgetFight();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -10), o.offset(10, 4, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2628Seen > 0 && s2628Shot1 > 0, "setup: it never saw him or never shot: " + how);
        check(s2628SeenAt <= 3.5, "it saw him again past his reach, no corner fight: " + how);
        check(s2628Shot2 < 0 || s2628Shot2 - s2628Shot1 >= 50, "its arrows closer than its 40-tick interval and 20-tick draw: " + how);
        pass(stage, t, how); return true;
    }
    private static final String S2619_GROUND = "ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd..ddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddddd.ddddddddddddddddddddddddddddddd....ddddddddddddddddddddddddddddddd.ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd..dddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddd..dddddddddddddddddddddddddddddddd..dddddddddddddddddddddddddddddddd..ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddd..ddddddddddddddddddddddddddddddd.dd.ddddddddddddddddddddddddddddddd..dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddd..d..ddddddddddddddddddddddddddddddd.ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.....dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.d.dddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.....ddddddddddddddddddddddddddd.......dd..dddddddddddddddddddddd.......ddddddddddddddddddddddddd...w.....dddddddd..d.dd..dddddddd..........dddddddd.dd.....ddddddd..........ddddddddddd.....ddddddd......w....dddddddddd.w...ddddddd............ddddddddd......ddddddd...........ddddddddd.....ddddddddd...........dddddddd....dddddddddd............ddddddd....ddddddddddd.............ddddd....ddddddddddd..............dddddd..dddddddddddddd....ddddd..dddddd..ddddddddddddddd..dddddd..ddddddd.ddddddddddddddd.ddddddd..ddddddd.ddddddddddddddd.ddddddd..dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.....w........ddd................d...............................................................................................w..........w.......................................w..........................................w..........................................................w...............w........................................................................................................w.................................................................d....................................................................ddddd........d..................dddddddd....dddd.................dddddddddd.dddddd................ddddddddddddddddd...............ddddddddddddddddddd.ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddllll.w...........................lll.............................................................................................w..........w.......................................w.........l........................lll....lwl......................lllll....l........l..............llwll............lwl.............lllll.............l...............lll.....................................................w........................................................................................................................................................................ddddd.......d...................ddddddd....dddd..................dddddddd...dddd.................dddddddddd.dddddd...............dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd...ddddddddddddddddddddddddddddd.....dddddddddddddddddddddddddddd....dddddddddddddddddddddddddddddd..dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd.ddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddll...w.................................lllll..................lll......lllllll................lllll.....lllllll................llwll.....lllwlll............lll.lllll.....lllllll...w.......lllll.lll......lllllll...........llwll.....lll...lllll.......l....lllll.....llll.............lwl....lll......lwll..............l..............llll.............................lll....l...............................lwl...............................l........................................................................................................................................................................ddddd.......d....................ddddd.......d...................ddddddd......d...................dddddddd.....d.................ddddddddddd..dddddd..dddd........ddddddddddd.........ddddd.......ddddddddddd..........ddddd.....dddddddddddd...........ddddd....dddddddddddd............ddddd....ddddddddddd.............ddddd....ddddddddd...............ddddd....dddddddd................ddddd....dddddd..................ddddd.....dddd...................ddddd.....dddd...................ddddd.....ddd....................ddddd......dd....................ddddd.....w...................................................................lll....................l........lllll..................lwl.......llwll...................l........lllll....w.........l..............lll..............lwl...............................l........l................w..............lwl...............................l....lll.............................lllll............................llwll............................lllll.............................lll.........................................................................................................................................................................................................................................dd...............................ddddd............................ddd..............................d................................d....................d...........d...................dd...............................dd..............................ddd..............................ddd..............................ddd..............................ddd..............................ddd..............................ddd..............................dddll..lwl...............................l.......................lll.............................lllll........l...................llwll.......lwl..................lllll........l......w.............lll..........................w.......lll...............l..............llll.............lwl.............lwll..............l..............llll.............................lll....l...............................lwl...............................l........................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................d...............................dd...............................dd...............................dd................................d.................lll............d...llwll............................lllll.............................llllll....................l........lllll..................lwl.......llwll...................l........lllll....w.........l..............lll..............lll...............................l........l................l..............lwl...............................l.......................................................................w...................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................lll..................l............l....................................................................l.....lll.............l.........lwl...lllll.......................l....llwll............................lllll.......l.....................lll..................................................l.......................................................................l...............................lwl...............................l...................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................l.................lllll.............................lll...................lllll............l..............lllllll..........lll.........w...lllllll...........l..............lllwlll..........................lllllll..........................lllllll...............l...........lllll...............lll...............................l.......................................................................l........................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................l.................................................................................l.....lll.............l.........lll...lllll.......................l....llwll............................lllll.............................lll.......................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................l......l...............................lll...............................l.................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................l....................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................................";
    private static final net.minecraft.world.entity.Mob[] s2638P = new net.minecraft.world.entity.Mob[4];
    /** Stage 2638 (D2D 12-18, rehearsal s1-34fe pile B: a piglin at 106, 38, 81 wearing his diamond chestplate, leggings and helmet, golden boots, a crossbow and his shield: vanilla, piglins pick up gold and better armor). The recovery fight: recoverFrom(carrier, pile, his). A piglin wearing his diamond chestplate, three of its friends within 6 of it: a hit calls them all (PiglinAi.broadcastAngerTarget), so he waits for it alone; its friends 25 off, he fights it. */
    static boolean st2638(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60400, 80, 52600);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (int k = 0; k < 4; k++) { if (s2638P[k] != null) s2638P[k].discard(); s2638P[k] = null; } }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m instanceof net.minecraft.world.entity.monster.Enemy && java.util.Arrays.stream(s2638P).noneMatch(x -> x == m))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -1, -14), o.offset(30, 4, 14))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); /* (his gold piece on: piglins let him be; his chestplate is the piglin's now) */
            c.getInventory().items.set(0, new ItemStack(Items.IRON_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (int k = 0; k < 4; k++) { var p = (net.minecraft.world.entity.monster.piglin.Piglin) net.minecraft.world.entity.EntityType.PIGLIN.create(level); p.setImmuneToZombification(true); p.moveTo(o.getX() + 10.5 + (k == 0 ? 0 : 3 * Math.cos(k * 2.1)), o.getY(), o.getZ() + 0.5 + (k == 0 ? 0 : 3 * Math.sin(k * 2.1)), 0, 0); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
                if (k == 0) { p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); p.setGuaranteedDrop(net.minecraft.world.entity.EquipmentSlot.CHEST); } p.setNoAi(true); p.setPersistenceRequired(); level.addFreshEntity(p); s2638P[k] = p; }
            return true; }
        if (t[0] > 10 && t[0] < 40) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); for (var p : s2638P) if (p != null) com.claudemod.entity.life.Perception.noteHeardTest(c, p); return true; }
        if (t[0] == 40) { String r1 = c.work.recoverFrom(s2638P[0], o.offset(10, 0, 0), java.util.List.of(new ItemStack(Items.DIAMOND_CHESTPLATE))); c.tasks.clear(); c.currentTask = null;
            for (int k = 1; k < 4; k++) s2638P[k].teleportTo(o.getX() - 15.5 - k, o.getY(), o.getZ() + 0.5); /* (its friends 25+ off it) */
            for (var p : s2638P) com.claudemod.entity.life.Perception.noteHeardTest(c, p);
            String r2 = c.work.recoverFrom(s2638P[0], o.offset(10, 0, 0), java.util.List.of(new ItemStack(Items.DIAMOND_CHESTPLATE))); boolean onIt = c.tasks.peek() instanceof com.claudemod.entity.life.Task.Attack a && a.target().equals(s2638P[0].getUUID());
            String how = "a piglin 10 off in his diamond chestplate, his golden helmet on: its three friends within 6 of it: \"" + r1 + "\"; its friends 25 off it: \"" + r2 + "\"" + (onIt ? ", the fight on it queued" : "");
            for (int k = 0; k < 4; k++) { if (s2638P[k] != null) s2638P[k].discard(); s2638P[k] = null; } c.tasks.clear(); c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -1, -14), o.offset(30, 4, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
            check(r1.startsWith("waiting"), "fought the piglin in his chestplate among its friends, or let it go: " + how);
            check(r2.startsWith("fighting") && onIt, "the piglin alone in his chestplate and no fight for it: " + how);
            pass(stage, t, how); }
        return true;
    }
    private static net.minecraft.world.entity.Mob s2642Z; private static int s2642First, s2642Dropped, s2642Armed;
    /** Stage 2642 (D2D 12-18, rehearsal s1-d732 on d7328414, wip/reh-s1-d732.log 00:49:41-43: "fighting back: Spider" armed at 41.467, the next tick he was on his dig again, and the Spider's bite 15 ticks on: "hit by the Spider again 15 ticks after squaring up to it, doing Break: no new fight armed this tick", 3 bites in 2.4 s before his first fight move). On a walk, a zombie bites him and its fight is armed; that fight dropped (as the live one ended, why still for its log line to prove), the zombie bites again 12 ticks later: its fight armed again at once, not his walk on for the rest of 20 ticks. */
    static boolean st2642(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61800, 100, 54000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2642Z != null) s2642Z.discard(); s2642Z = null; s2642First = s2642Dropped = s2642Armed = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> m != s2642Z)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(50, 6, 8))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            var z = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() - 0.7, o.getY(), o.getZ() + 0.5, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); z.setInvulnerable(true); level.addFreshEntity(z); s2642Z = z; return true; }
        if (t[0] == 20) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(45, 0, 0), 1.0)); } /* (his walk) */
        var z = s2642Z; if (z == null) return true;
        if (t[0] >= 40) { z.moveTo(c.getX() - 1.2, c.getY(), c.getZ(), 0, 0); z.setTarget(c); } else z.moveTo(o.getX() - 40.5, o.getY() + 30, o.getZ() + 0.5, 0, 0); /* (out of his ken till its first bite, on him from then on) */
        boolean onZ = c.currentTask instanceof com.claudemod.entity.life.Task.Attack a && a.target().equals(z.getUUID());
        if (t[0] == 40) { c.setHealth(20); c.hurt(level.damageSources().mobAttack(z), 1f); } /* (the first bite) */
        if (s2642First < 0 && t[0] > 40 && onZ) s2642First = t[0];
        if (s2642First > 0 && t[0] == s2642First + 1) c.dropCurrent = true; /* (its fight dropped) */
        if (s2642First > 0 && s2642Dropped < 0 && t[0] > s2642First + 1 && c.currentTask instanceof com.claudemod.entity.life.Task.GoTo) s2642Dropped = t[0];
        if (s2642First > 0 && t[0] == s2642First + 12) { c.invulnerableTime = 0; c.setHealth(20); c.hurt(level.damageSources().mobAttack(z), 1f); } /* (its next bite, 12 ticks after the fight was armed) */
        if (s2642First > 0 && t[0] > s2642First + 12 && s2642Armed < 0 && onZ) s2642Armed = t[0] - s2642First - 12;
        if (s2642Armed < 0 && (s2642First < 0 ? t[0] < 80 : t[0] < s2642First + 19)) return true;
        String how = "the first bite's fight armed " + (s2642First < 0 ? "never" : (s2642First - 40) + " tick(s) after it") + ", dropped " + (s2642Dropped < 0 ? "never" : "at once, his walk on") + "; the next bite 12 ticks after the fight was armed: " + (s2642Armed < 0 ? "no fight armed in the 6 ticks after it, doing " + c.currentTask : "its fight armed " + s2642Armed + " tick(s) after it");
        z.discard(); s2642Z = null; c.tasks.clear(); c.work.forgetFight(); c.urgentAttacker = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(50, 6, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2642First > 0 && s2642Dropped > 0, "setup: " + how);
        check(s2642Armed >= 0, "bitten 12 ticks after a fight on it was armed and dropped, the guard against re-arming it kept him on his walk: " + how);
        pass(stage, t, how); return true;
    }
    private static final java.util.List<net.minecraft.world.entity.Mob> s2647M = new java.util.ArrayList<>();
    /** Stage 2647 (D2D 12-18, rehearsal s1-fc34 on fc345910, wip/reh-s1-fc34.log 04:03:14-18: "flee.cornered (20 HP, 6 on him, Zombie 13 off): fight ~8 s (his way out through them ...)", then 4 s on "fight.flee (5 on him (Zombie 0, Zombie 1, Zombie 2, Zombie 4, Zombie 4 ...)): fight ~1501 s (~19 HP of hits); run ~265 s: run", 20 -> 5 in the flips). Six zombies after him in a cave hall, 13-16 off: the fight he'd choose from his corner is priced on all six, as it is when they're on him, never on the nearest one alone. */
    static boolean st2647(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62400, 40, 54600);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2647M.forEach(m -> m.discard()); s2647M.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !s2647M.contains(m))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -8), o.offset(20, 12, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-18, 0, -4), o.offset(18, 3, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (a dark cave hall) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_COD, 3)); c.getInventory().items.set(2, new ItemStack(Items.COBBLESTONE, 34)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            int[][] at = {{13, 0}, {14, 2}, {14, -2}, {15, 1}, {16, -1}, {16, 2}}; /* (as at 04:03:14: six after him, the nearest 13 off) */
            for (int[] a : at) { var m = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.ZOMBIE.create(level); m.moveTo(o.getX() + 0.5 + a[0], o.getY(), o.getZ() + 0.5 + a[1], 90, 0); if (m instanceof net.minecraft.world.entity.monster.Zombie z) z.setBaby(false); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); s2647M.add(m); }
            return true; }
        if (t[0] < 40) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); for (var m : s2647M) { m.setTarget(c); com.claudemod.entity.life.Perception.felt(c, m); } c.setHealth(20); return true; }
        if (s2647M.isEmpty()) return true;
        String far = c.work.fleeOddsForTest(s2647M.get(0));
        for (int k = 0; k < s2647M.size(); k++) { var m = s2647M.get(k); m.moveTo(o.getX() + 0.5 + (k < 3 ? 1 + k : 3 + k / 2.0), o.getY(), o.getZ() + 0.5 + (k % 2 == 0 ? 1 : -1), 90, 0); } /* (and as at 04:03:18, the same six on him) */
        String near = c.work.fleeOddsForTest(s2647M.get(0));
        java.util.function.Function<String, Integer> counted = x -> { int i0 = x.indexOf("counted "); if (i0 < 0) return 1; int e0 = x.indexOf("), run", i0); String cs = x.substring(i0, e0 < 0 ? x.length() : e0); return cs.split("Zombie").length - 1; };
        int nf = counted.apply(far), nn = counted.apply(near);
        String how = "six zombies after him 13-16 off: " + far + " || the same six on him: " + near;
        s2647M.forEach(m -> m.discard()); s2647M.clear(); c.tasks.clear(); c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -8), o.offset(20, 12, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(nf == nn, "the fight from his corner priced on " + nf + " of the six after him, on " + nn + " once they're on him: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2649 (D2D 12-18, rehearsal s1-fc34 on fc345910, wip/reh-s1-fc34.log 04:03:18: "escape: run end 538, 11, -226 has a walk to it", then "escape run at 538, 11, -226 blocked: a Zombie right in the way, 0.8 off", SPIN, 20 -> 12 in a second). In a 1-wide passage, four zombies 1-5 north, one 0.8 off due south on the one way away from them: the run he picks doesn't go through it. */
    static boolean st2649(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 12000;
            for (int x = 0; x <= 20; x++) for (int z = 0; z <= 20; z++) for (int y = 1; y <= 14; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), y <= 4 && !(x == 10 && y >= 2 && y <= 3) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); /* (a 1-wide passage north-south under rock: the one way away from them is past the one in it) */
            BlockPos me = h.absolutePos(new BlockPos(10, 2, 10)); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.clear(); c.dropCurrent = true; }
        if (t[0] != 5) return true;
        BlockPos me = h.absolutePos(new BlockPos(10, 2, 10)); java.util.List<net.minecraft.world.entity.monster.Zombie> zs = new java.util.ArrayList<>();
        double[][] at = {{0, -1.2}, {0, -2.4}, {0, -3.6}, {0, -4.8}, {0, 0.8}};
        for (double[] a : at) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(me.getX() + 0.5 + a[0], me.getY(), me.getZ() + 0.5 + a[1], 0, 0); z.setBaby(false); z.setNoAi(true); level.addFreshEntity(z); z.setTarget(c); zs.add(z); }
        BlockPos end = c.work.pickEscapeNow(zs); var inWay = zs.get(4);
        String how; boolean through;
        if (end == null) { how = "no run end picked"; through = false; }
        else { var path = c.getNavigation().createPath(end, 1); double close = 99; if (path != null) for (int n = 1; n < path.getNodeCount(); n++) close = Math.min(close, net.minecraft.world.phys.Vec3.atBottomCenterOf(path.getNode(n).asBlockPos()).distanceTo(inWay.position()));
            through = close < 1.0; how = "the run to " + end.subtract(me).toShortString() + " of him, its way " + String.format("%.1f", close) + " at its nearest from the zombie 0.8 off in its way"; }
        for (var z : zs) z.discard(); c.tasks.clear(); c.dropCurrent = true;
        check(!through, "a run through the zombie 0.8 off, right in its way: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2654Z; private static int s2654T;
    /** Stage 2654 (D2D 12-18, rehearsal s1-1ede on 1edee0d7, wip/reh-s1-1ede.log 05:29:18-20: "cover.leave (health 20, 6 about ...): ... tunnel south ~174 s ...", "hurt in his cover with 6 about: tunnel south, 25 blocks", then 2 s on "a Zombie 11 blocks off in sight: after it (ClaudeLife.clearOnSight)", 13 HP). In a cave hall, his tunnel out of his cover on his queue, a zombie 11 off in sight after him: the fight on sight waits on the choice his cover made, never queued in front of his way out. */
    static boolean st2654(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62800, 40, 55000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2654Z != null) s2654Z.discard(); s2654Z = null; s2654T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> m != s2654Z)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -8), o.offset(20, 12, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-18, 0, -2), o.offset(18, 3, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (a cave hall, rock south of it) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().items.set(2, new ItemStack(Items.COOKED_BEEF, 16)); c.getInventory().items.set(3, new ItemStack(Items.COBBLESTONE, 34)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            var z = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 11.5, o.getY(), o.getZ() + 0.5, 90, 0); ((net.minecraft.world.entity.monster.Zombie) z).setBaby(false); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2654Z = z; return true; }
        if (t[0] < 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); if (s2654Z != null) { s2654Z.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2654Z); } return true; }
        if (t[0] == 30) { c.work.tunnelFromCoverForTest(0, net.minecraft.core.Direction.SOUTH, 25); s2654T = t[0]; return true; } /* (his cover's choice: tunnel south, 25 blocks) */
        if (t[0] < 40) return true;
        if (t[0] == 40) { if (s2654Z != null) { s2654Z.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2654Z); } com.claudemod.director.ClaudeLife.clearOnSightTest(c, mock[0]); }
        var z = s2654Z; boolean after = z != null && (c.currentTask instanceof com.claudemod.entity.life.Task.Attack a && a.target().equals(z.getUUID()) || c.tasks.stream().anyMatch(x -> x instanceof com.claudemod.entity.life.Task.Attack a2 && a2.target().equals(z.getUUID())));
        String how = "his tunnel south from his cover on his queue (doing " + c.currentTask + ", " + c.tasks.size() + " queued), a Zombie 11 off in sight: " + (after ? "after it on sight" : "let be on sight");
        if (z != null) z.discard(); s2654Z = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -8), o.offset(20, 12, 30))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(!after, "a fight on sight queued in front of the way out his cover chose: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2658 (D2D 12-18, rehearsal s1-2a37 on 2a37adc3, wip/reh-s1-2a37.log 06:35:20: at night by his base in armor 6, "a Zombie 12 blocks off in sight: after it (ClaudeLife.clearOnSight)", no price said, the zombie after him already (it hit him twice on his creeper run), 20 -> 17). Night, open ground, armor 6, a diamond sword and food, a zombie 12 off after him in sight: the reflex lets it come to him, the fight where he stands, never the walk out into its first swing. */
    static boolean st2658(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 12000;
            for (int x = 0; x <= 24; x++) for (int z = 0; z <= 24; z++) for (int y = 1; y <= 14; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), y == 1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            BlockPos me = h.absolutePos(new BlockPos(6, 2, 12)); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.clear(); c.dropCurrent = true;
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 16)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(18000); }
        if (t[0] != 10) return true;
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 12));
        var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(me.getX() + 12.5, me.getY(), me.getZ() + 0.5, 90, 0); z.setBaby(false); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); com.claudemod.entity.life.Perception.felt(c, z);
        com.claudemod.director.ClaudeLife.clearOnSightTest(c, mock[0]);
        boolean after = c.tasks.stream().anyMatch(x -> x instanceof com.claudemod.entity.life.Task.Attack a && a.target().equals(z.getUUID()));
        String how = "night, armor " + c.getArmorValue() + ", a Zombie 12 off after him in sight: " + (after ? "after it on sight" : "let it come") + "; " + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("clear.sight"));
        z.discard(); c.tasks.clear(); c.dropCurrent = true; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        check(!after, "walked out into the swing of a zombie on its way to him already: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.MagmaCube s2669Cube; private static int s2669Held;
    /** Stage 2669 (D2D 12-18, rehearsal s1-ffd4 on ffd42054, wip/reh-s1-ffd4.log 10:57:14-46: "a Magma Cube 14.4 off is coming for him (heard, on him in ~0.5 s ...)", "fight.flee ... fight ~183 s ... run ~1926 s (... his pile's clock runs out on it)", then 28 s of an Attack with it 18-23 off below, "its way to him false", "can hit false", 0 swings; his pile's leggings taken by a piglin meanwhile). Him on a ledge, a size-4 magma cube 14 off and 3 down in a walled basin after him, heard: no fight armed on it (it hops at ~0.6 a second and has no way up), never an Attack held on one he can't hit. */
    static boolean st2669(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63200, 60, 55400);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2669Cube != null) s2669Cube.discard(); s2669Cube = null; s2669Held = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m != s2669Cube)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -12, -8), o.offset(24, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, -1, -3), o.offset(3, -1, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); /* (his ledge) */
            for (BlockPos q : BlockPos.betweenClosed(o.offset(9, -4, -5), o.offset(19, 1, 5))) level.setBlock(q, (q.getY() == o.getY() - 4 || q.getX() == o.getX() + 9 || q.getX() == o.getX() + 19 || q.getZ() == o.getZ() - 5 || q.getZ() == o.getZ() + 5 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); /* (its walled basin below, the gap between open to the floor far down) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            s2669Cube = net.minecraft.world.entity.EntityType.MAGMA_CUBE.create(level); s2669Cube.setSize(4, true); s2669Cube.moveTo(o.getX() + 14.5, o.getY() - 3, o.getZ() + 0.5, 90, 0); s2669Cube.setNoAi(true); s2669Cube.setPersistenceRequired(); level.addFreshEntity(s2669Cube); s2669Cube.setTarget(c); return true; }
        if (t[0] < 20 || s2669Cube == null) { if (t[0] > 10 && t[0] < 20) { c.tasks.clear(); c.currentTask = null; c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); } return true; }
        s2669Cube.setTarget(c); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.felt(c, s2669Cube); c.setHealth(20);
        if (c.currentTask instanceof com.claudemod.entity.life.Task.Attack a && a.target().equals(s2669Cube.getUUID())) s2669Held++;
        if (t[0] < 20 + 20 * 8) return true;
        String how = "8 s with a magma cube 14 off below after him, no way up to him: " + s2669Held + " tick(s) in a fight on it, doing " + c.currentTask;
        s2669Cube.discard(); s2669Cube = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -12, -8), o.offset(24, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2669Held <= 30, "held in a fight on a magma cube he can't reach and that can't reach him: " + how);
        pass(stage, t, how); return true;
    }
    private static final java.util.List<net.minecraft.world.entity.Mob> s2670M = new java.util.ArrayList<>();
    /** Stage 2670 (D2D 12-18, rehearsal s1-ffd4 on ffd42054, fight #9 10:53:49-54:40, 31 flips in 51 s: run from 3-4 zombies in a cave ("fight ~299 s ... run ~203 s"), "got clear", "flee.clear (Zombie 15 off still after him): back to his job ~6 s (it follows him there); run on ~7 s (21 blocks to its follow range 36): back to his job", his walk back into them and the same run again, 5 times in 20 s). Three zombies after him 15-17 off in a cave hall: going back while they're after him is meeting the fight he ran from, so he runs on till they lose him. */
    static boolean st2670(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63600, 40, 55800);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2670M.forEach(m -> m.discard()); s2670M.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m instanceof net.minecraft.world.entity.monster.Enemy && !s2670M.contains(m))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -2, -8), o.offset(24, 12, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-22, 0, -3), o.offset(22, 3, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (a dark cave hall) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (int k : new int[] {15, 16, 17}) { var m = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.ZOMBIE.create(level); m.moveTo(o.getX() - k + 0.5, o.getY(), o.getZ() + 0.5 + (k - 16), -90, 0); ((net.minecraft.world.entity.monster.Zombie) m).setBaby(false); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); s2670M.add(m); }
            return true; }
        if (t[0] < 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); for (var m : s2670M) { m.setTarget(c); com.claudemod.entity.life.Perception.felt(c, m); } c.setHealth(20); return true; }
        boolean back = c.work.clearOfHuntersForTest(s2670M.get(0));
        String how = "got clear of three zombies 15-17 off still after him in a cave: " + (back ? "back to his job" : "runs on") + "; " + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("flee.clear"));
        s2670M.forEach(m -> m.discard()); s2670M.clear(); c.tasks.clear(); c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -2, -8), o.offset(24, 12, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(!back, "back to his job among three zombies still after him, the fight he ran from priced as 2 hits: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Blaze s2674B; private static final java.util.Map<Integer, net.minecraft.world.phys.Vec3> s2674F = new java.util.HashMap<>(); private static String s2674Hit, s2674Was;
    /** Stage 2674 (D2D 12-18, rehearsal s1-fdc4 on fdc46b48, wip/reh-s1-fdc4.log 12:27:49-58: by pile B's fortress, a blaze 9-13 off and up to 12 above, two fireballs on him "[shield down]" with his shield in his off hand, 20 -> 8 with the burning). On a walk, his shield in hand, a blaze 12 off and 6 up after him, its charge and volley as vanilla has them: its first fireball on him lands on his shield, no hurt and no burn. */
    static boolean st2674(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64000, 60, 56200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2674B != null) s2674B.discard(); s2674B = null; s2674F.clear(); s2674Hit = null; s2674Was = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("(Blaze, on him)")); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m != s2674B)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(48, 14, 8))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight(); c.getInventory().clearContent();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().items.set(0, new ItemStack(Items.IRON_PICKAXE)); c.getInventory().items.set(1, new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().selected = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            s2674B = net.minecraft.world.entity.EntityType.BLAZE.create(level); s2674B.moveTo(o.getX() + 12.5, o.getY() + 6, o.getZ() + 0.5, 90, 0); s2674B.setPersistenceRequired(); level.addFreshEntity(s2674B); s2674B.setTarget(c); return true; }
        if (s2674B == null) return true;
        if (t[0] == 20) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o.offset(12, 0, 0), 1.0)); } /* (his walk on, as to his pile) */
        if (s2674B.isAlive()) s2674B.setTarget(c); /* (after him: its own flight and charge) */
        if (s2674Hit == null) { String l = com.claudemod.entity.life.MindLog.lastAbout("(Blaze, on him)"); if (l != null && !l.equals(s2674Was)) s2674Hit = "its first hit on him at " + t[0] + " ticks: " + (l.contains("blocked by his shield") ? "blocked by his shield" : "taken (" + l.substring(Math.max(0, l.indexOf("health "))) + ")") + (c.isOnFire() ? ", burning" : ", not burning"); }
        if (s2674Hit == null && t[0] < 20 + 20 * 20) return true;
        String how = s2674Hit == null ? "no hit of the blaze's on him in 20 s" : s2674Hit; boolean bad = s2674Hit != null && !s2674Hit.contains("blocked by his shield");
        s2674B.discard(); s2674B = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.clearFire(); c.setHealth(20); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(48, 14, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2674Hit != null, "setup: " + how);
        check(!bad, "a blaze's fireball on him with his shield in hand and down: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2635 (D2D 12-17, 12-18: night.out priced the open night as a steady 0.05 hits a second whatever he had met out there. The s1 runs' 36 NightSky stretches to 12-18 hold 14 encounters in 3311 s, ~6.3 raw HP each (wip/nightsky-fit.py); s1-362d alone 8 in 644 s, 43 HP). The open night is priced from his night-sky record, encounters over his time out, each a burst: a minute out costs far more on a record like s1-362d's than on a clean one. */
    static boolean st2635(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] < 10) return true;
        com.claudemod.entity.life.NightSky.recordForTest(c, 20000, 0, 0); double clean = com.claudemod.entity.life.Decide.danger(c, level, 18000, 60, 0);
        com.claudemod.entity.life.NightSky.recordForTest(c, 644, 8, 50); double bad = com.claudemod.entity.life.Decide.danger(c, level, 18000, 60, 0);
        com.claudemod.entity.life.NightSky.recordForTest(c, 0, 0, 0); double seed = com.claudemod.entity.life.Decide.danger(c, level, 18000, 60, 0);
        String how = String.format("a minute out under the night sky at armor %d: a clean record (0 in 20000 s) ~%.2f HP, s1-362d's (8 in 644 s) ~%.2f HP, the s1 runs' seed alone (14 in 3311 s) ~%.2f HP", c.getArmorValue(), clean, bad, seed);
        check(bad > clean * 3, "the night's price doesn't follow his night record: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Zombie s2682Z;
    /** Stage 2682 (rehearsal s1-362d fight #11 on 362de223, 13:53:27: on the run from a zombie 10 off still after him, clearOfHunters asked fight.flee for its prices each tick and that pick, "fight ~111", went on his record between each of flee.clear's "run on ~8": 20 flips in a second, 145 in the fight). A price read is no pick: ten asks of flee.clear with a zombie after him put no flip on his record. */
    static boolean st2682(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64000, 60, 57000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2682Z = null; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(20, 4, 8))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.getInventory().clearContent();
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setHealth(19); return true; }
        if (t[0] == 20) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null;
            s2682Z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); s2682Z.moveTo(o.getX() + 10.5, o.getY(), o.getZ() + 0.5, 90, 0); s2682Z.setNoAi(true); s2682Z.setPersistenceRequired(); level.addFreshEntity(s2682Z); s2682Z.setTarget(c); return true; }
        if (t[0] < 22) return true;
        s2682Z.setTarget(c); int before = Math.max(0, com.claudemod.entity.life.CombatLog.flipsForTest(c)); int backs = 0; for (int k = 0; k < 10; k++) if (c.work.clearOfHuntersForTest(s2682Z)) backs++;
        int flips = com.claudemod.entity.life.CombatLog.flipsForTest(c) - before;
        String how = "ten asks of flee.clear, the Zombie " + String.format("%.1f", s2682Z.distanceTo(c)) + " off after him: back to his job " + backs + " time(s), run on " + (10 - backs) + "; " + flips + " flip(s) on his record";
        s2682Z.discard(); s2682Z = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(20, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(flips <= 1, "his record flips on prices read, not picks of his: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Skeleton s2683Sk; private static int s2683T;
    /** Stage 2683 (rehearsal s1-362d fight #13 on 362de223, 14:02:44-14:03:04: at night on the run from strays and a skeleton, held at hide after hide out of their sight, five arrows on him "[shield down]" with his shield in hand, 20 -> 11: arrowGuard stood down for the whole run, the hold at a hide with it). Held at his hide, a skeleton drawing on him 8 off: the shield up toward it. */
    static boolean st2683(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64400, 60, 57000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2683Sk = null; s2683T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(20, 4, 8))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.getInventory().clearContent();
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setHealth(20); return true; }
        if (t[0] == 20) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null;
            s2683Sk = net.minecraft.world.entity.EntityType.SKELETON.create(level); s2683Sk.moveTo(o.getX() + 8.5, o.getY(), o.getZ() + 0.5, 90, 0); s2683Sk.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s2683Sk.setPersistenceRequired(); level.addFreshEntity(s2683Sk); s2683Sk.setTarget(c); s2683T = t[0]; return true; }
        if (s2683T < 0) return true;
        if (t[0] % 10 == 0) s2683Sk.setTarget(c); c.setYRot(-90); c.setYHeadRot(-90); c.getLookControl().setLookAt(s2683Sk); boolean drawn = s2683Sk.isUsingItem() && s2683Sk.getTicksUsingItem() >= 12; if (!drawn && t[0] - s2683T < 200) return true; // (a draw he'd block: 10 ticks into it, shotAt's own, the skeleton in his sight)
        boolean up = drawn && c.work.arrowGuardForTest(new com.claudemod.entity.life.Task.Flee(200), c.blockPosition()); boolean shield = c.isUsingItem() && c.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND;
        String how = "held at his hide, the skeleton " + String.format("%.1f", s2683Sk.distanceTo(c)) + " off " + (drawn ? "drawing on him" : "never drawing") + ": the guard " + (up ? "on" : "off") + ", his shield " + (shield ? "up" : "down");
        s2683Sk.discard(); s2683Sk = null; for (var a : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, new net.minecraft.world.phys.AABB(o).inflate(24))) a.discard(); c.stopUsingItem(); c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(20, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(drawn, "setup: the skeleton never drew on him in 10 s: " + how);
        check(up && shield, "a skeleton drawing on him at his hide and his shield in hand, not raised: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2685 (rehearsal s1-362d on 362de223, 13:45:54-14:07:54: night.out said "go now" 9 times at armor 6, priced 0.7-5.0 HP, each trip a sprint over the straight line (206 off ~37 s out); the stretches they led to ran 168-244 s, 43 HP in 644 s, lowest 11; the record's mean said cheaper still). Those moments again, his kit as it was (armor 6, a diamond sword and a shield, no meal or 2): the long walks in the dark wait for first light, the short one still goes. */
    static boolean st2685(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64800, 80, 57000);
        if (t[0] == 1 || t[0] % 10 == 0) for (int dx = 0; dx <= 240; dx += 48) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(dx, 0, 0)), 2, o.offset(dx, 0, 0));
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(4, 3, 4))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); return true; } // (armor counts from his next tick)
        if (t[0] < 40) return true;
        com.claudemod.entity.life.NightSky.recordForTest(c, 0, 0, 0); // (the seed alone: the s1 runs' record as it stood)
        int[][] at = {{206, 181, 2, 20}, {203, 509, 0, 20}, {227, 500, 0, 20}, {127, 410, 0, 20}, {31, 270, 0, 20}, {176, 177, 1, 18}, {189, 165, 1, 18}, {100, 60, 1, 20}}; // (blocks off, seconds to dawn, meals on him, health: the night.out lines at 13:45:54, 14:00:25, 14:00:34, 14:02:04, 14:04:24, 14:05:57, 14:06:09, 14:07:54)
        StringBuilder how = new StringBuilder(); java.util.List<String> wrong = new java.util.ArrayList<>();
        for (int[] m : at) {
            for (int i = 0; i < c.getInventory().items.size(); i++) c.getInventory().items.set(i, ItemStack.EMPTY); /* (his pack only: clearContent takes his chestplate and shield too) */ for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COBBLESTONE, 24)}) c.getInventory().add(it); if (m[2] > 0) c.getInventory().add(new ItemStack(Items.COOKED_COD, m[2]));
            c.setHealth(m[3]); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5);
            level.setDayTime(23460 - m[1] * 20L); c.attempts.counters.keySet().removeIf(k -> k.startsWith("nightPrice:") || k.startsWith("nightGo:"));
            String no = com.claudemod.director.ClaudeLife.nightWalkNo(c, level, o.offset(m[0], 0, 0), m[0] / com.claudemod.entity.life.Decide.sprint()); boolean waits = no != null;
            how.append(how.length() == 0 ? "" : "; ").append(m[0]).append(" off, ").append(m[1]).append(" s to dawn: ").append(waits ? "wait" : "go");
            if (m[0] >= 150 && !waits || m[0] < 50 && waits) wrong.add(m[0] + " off " + (waits ? "waits" : "goes"));
        }
        String gear = "armor " + c.getArmorValue() + ", " + (com.claudemod.director.ClaudeLife.nightGearNo(c, level, o.offset(206, 0, 0), false) == null ? "in his gear" : "not in his gear");
        c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); level.setDayTime(6000);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(4, 3, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        String said = how + " (" + gear + ", night pace " + String.format("%.2f", com.claudemod.entity.life.NightSky.pace(c)) + " b/s, spread " + String.format("%.2f", com.claudemod.entity.life.NightSky.spread(c)) + ")";
        check(wrong.isEmpty(), "s1-362d's night.out moments, 43 HP that night: " + wrong + ": " + said);
        pass(stage, t, said); return true;
    }
    /** Stage 2686 (rehearsal s1-362d on 362de223, 13:52-14:02: kit.food weighed "fish with a rod ~243 s (5 fish ... 91 off)" and the night was 0 in it: nightOutS gave 0 to any trip "in his gear", so he went out for string, fish and logs in the dark at no price; night.out's own walk was priced, a971e4cb). One night price: a fishing trip 91 off at night in his gear (armor 6, a diamond sword, a shield, 2 meals) priced like any night out; the same trip by day, or to a spot under the rock, nothing. */
    static boolean st2686(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(65200, 80, 57000), spot = o.offset(91, 0, 0), rock = o.offset(6, 0, 6);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos p : new BlockPos[] {o, spot}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(p), 2, p);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(9, 3, 9))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(rock.offset(-1, -1, -1), rock.offset(1, 2, 1))) if (!q.equals(rock) && !q.equals(rock.above())) level.setBlock(q, Blocks.STONE.defaultBlockState(), 3); // (a cell shut in rock: no sky over it)
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            for (int i = 0; i < c.getInventory().items.size(); i++) c.getInventory().items.set(i, ItemStack.EMPTY); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 2)}) c.getInventory().add(it);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] < 40) return true;
        com.claudemod.entity.life.NightSky.recordForTest(c, 0, 0, 0); double trip = 243; // (the seed alone; kit.food's fishing trip as live)
        String gear = com.claudemod.director.ClaudeLife.nightGearNo(c, level, spot, false);
        level.setDayTime(23460 - 410 * 20); double night = com.claudemod.director.ClaudeLife.nightOutS(c, level, spot, trip), under = com.claudemod.director.ClaudeLife.nightOutS(c, level, rock, trip);
        level.setDayTime(6000); double day = com.claudemod.director.ClaudeLife.nightOutS(c, level, spot, trip);
        String how = String.format("a fishing trip 91 off, ~%.0f s, armor %d, %s: at night ~%.0f s of night on it, by day ~%.0f s, to a cell under the rock at night ~%.0f s", trip, c.getArmorValue(), gear == null ? "in his gear" : "not in his gear (" + gear + ")", night, day, under);
        c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(9, 3, 9))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(gear == null, "setup: not in his gear: " + how);
        check(night >= 60, "a night fishing trip in his gear priced as nothing: " + how);
        check(day == 0 && under == 0, "the night priced where there is none: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2690 (rehearsal s1-9f30 on 9f30f779, the death, 17:55:14-17:57:04: "blaze.walk_on (1 blaze(s) on him on the way, health 20, armor 11, a shield): walk on ~26 s ...; fight back ~0 s (the kills now over the same kills later, fed and at full health): fight back" by the spawner at 122, 57, 59 he had seen; seven blazes a minute on, his shield gone at the end of its wear at 17:55:37, dead to their fireballs). In his spawner's range a blaze on him isn't the same kill later: walk on; and a shield near the end of its wear is priced as the blocks it has left. */
    static boolean st2690(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(65600, 80, 57000), sp = o.offset(13, 2, -5);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Atlas.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -8), o.offset(16, 6, 4))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 1)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 56));
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] < 40) return true;
        var bz = net.minecraft.world.entity.EntityType.BLAZE.create(level); bz.moveTo(o.getX() + 12.5, o.getY() + 1, o.getZ() + 0.5, 90, 0); bz.setNoAi(true); bz.setPersistenceRequired(); level.addFreshEntity(bz); bz.setTarget(c);
        java.util.function.Supplier<Boolean> walks = () -> { try { var m = c.work.getClass().getDeclaredMethod("blazeWalkOnPays", net.minecraft.world.entity.monster.Blaze.class); m.setAccessible(true); return (Boolean) m.invoke(c.work, bz); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } };
        boolean open = walks.get(); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", sp); boolean bySpawner = walks.get(); String said = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("blaze.walk_on"));
        double armor = c.getArmorValue(), tough = c.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        double whole = com.claudemod.entity.life.FortressFight.fightS(c, 20, armor, tough, true, true, 0, 3, 3); var sh = new ItemStack(Items.SHIELD); sh.setDamageValue(sh.getMaxDamage() - 30); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, sh); double worn = com.claudemod.entity.life.FortressFight.fightS(c, 20, armor, tough, true, true, 0, 3, 3);
        String how = String.format("armor %.0f, a blaze 12 off on him: no spawner known: %s; its spawner 14 off: %s (%s); three blazes at once with a whole shield ~%.0f s, with 30 of its 336 left ~%.0f s", armor, open ? "walk on" : "fight back", bySpawner ? "walk on" : "fight back", said.length() > 260 ? said.substring(0, 260) : said, whole, worn);
        bz.discard(); com.claudemod.entity.life.Atlas.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -8), o.offset(16, 6, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(bySpawner, "a blaze on him in its spawner's range priced as the same kill later: fought: " + how);
        check(worn > whole * 1.2, "a shield near the end of its wear priced as a whole one: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Zombie s2694Z; private static int s2694Go; private static String s2694Was; private static java.util.List<net.minecraft.world.entity.item.ItemEntity> s2694Items = java.util.List.of(); private static double s2694Left;
    /** Stage 2694 (rehearsal s1-9f30 on 9f30f779, 17:49:34-17:50:20: pile B 33 off across 13 rows of lava, ~70 s on its clock, "~62s away" by his trip planner; a magma cube on him priced by fight.flee alone, "fight ~18 s", three fights in 30 s, the pile gone with him 22 off: Clocks.reachS read the way as the line at a sprint, ~8 s, so its clock "spared" a fight and fight.pile was never asked). His pile across a lava lake, its clock short of the way and a fight (165 s against ~135 s), a zombie's hit on the way: the pile's clock is asked (fight.pile). */
    static boolean st2694(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(17600, 64, 9800), at = o.offset(33, 0, 0); // (the Nether: his trip planner prices its ground by a search over what he has seen, NetherRoute.priceSeen, as live)
        if (t[0] == 1 || t[0] % 10 == 0) { nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o); nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(at), 3, at); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2694Z != null) s2694Z.discard(); s2694Z = null; s2694Go = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(96), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m != s2694Z)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -4, -40), o.offset(42, 10, 40))) nl.setBlock(q, (q.getY() >= o.getY() ? Blocks.AIR : q.getX() >= o.getX() + 10 && q.getX() <= o.getX() + 22 && q.getY() >= o.getY() - 3 ? Blocks.LAVA : Blocks.NETHERRACK).defaultBlockState(), 2 | 16); // (13 rows of lava across his way, 81 long)
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.commandActive = false; c.prefs.put("stay_close", "no"); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); level.setDayTime(4000);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] >= 60 && s2694Go < 0 && (nl.isPositionEntityTicking(at) || t[0] >= 240)) {
            c.teleportTo(nl, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); /* (where he died: what falls there this tick is his) */
            java.util.List<net.minecraft.world.entity.item.ItemEntity> fell = new java.util.ArrayList<>(); for (ItemStack it0 : new ItemStack[] {new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.ENDER_EYE, 6)}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, it0); nl.addFreshEntity(it); fell.add(it); }
            com.claudemod.director.ClaudeLife.markOwnDrops(c);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (var it : fell) it.lifespan = it.getAge() + 20 * 600; s2694Items = fell; /* (set again at the hit: the way left and 25 s over) */
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.tasks.clear(); c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s2694Go = t[0]; s2694Was = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.pile")); return true; }
        if (s2694Go < 0) return true;
        if (s2694Z == null && t[0] - s2694Go >= 10) { var lgT = com.claudemod.entity.life.TripPlan.leg(c, nl.dimension().location().getPath(), c.blockPosition(), nl.dimension().location().getPath(), at); double wT = lgT == null ? 60 : lgT.s(); for (var it : s2694Items) if (it.isAlive()) it.lifespan = it.getAge() + (int) (20 * (wT + 25)); s2694Left = wT + 25; } // (the clock kept at the way left and 25 s over, a second and more before the hit: his own reads of it settle on it)
        if (s2694Z == null && t[0] - s2694Go >= 40 && (c.currentTask instanceof com.claudemod.entity.life.Task.GoTo || c.currentTask instanceof com.claudemod.entity.life.Task.Place)) { s2694Z = net.minecraft.world.entity.EntityType.ZOMBIE.create(nl); s2694Z.moveTo(c.getX() - 2, c.getY(), c.getZ() + 0.5, -90, 0); s2694Z.setNoAi(true); s2694Z.setPersistenceRequired(); nl.addFreshEntity(s2694Z); s2694Z.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2694Z); c.hurt(nl.damageSources().mobAttack(s2694Z), 3f); return true; }
        if (s2694Z == null && t[0] - s2694Go < 20 * 20) return true;
        if (s2694Z != null && t[0] - s2694Go < 20 * 3 + 40) return true;
        String pile = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.pile")); boolean asked = !pile.equals(s2694Was);
        var lg = com.claudemod.entity.life.TripPlan.leg(c, nl.dimension().location().getPath(), c.blockPosition(), nl.dimension().location().getPath(), at);
        boolean hit = s2694Z != null; String how = s2694Z == null ? "setup: never on his way to his pile in 20 s (doing " + c.currentTask + ")" : String.format("%.0f s on its clock at the hit; his pile %d off across the lava, the way ~%.0f s by his trip planner, the line ~%.0f s, his clock read ~%.0f s to get there; a zombie's hit: fight.pile %s; %s", s2694Left, (int) Math.sqrt(c.blockPosition().distSqr(at)), lg == null ? -1 : lg.s(), com.claudemod.entity.life.Clocks.eta(c.blockPosition(), at), com.claudemod.entity.life.Clocks.reachS(c, nl, at, new StringBuilder()), asked ? "asked (" + (pile.length() > 200 ? pile.substring(0, 200) : pile) + ")" : "not asked", String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.flee")));
        if (s2694Z != null) s2694Z.discard(); s2694Z = null; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(96))) it.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -4, -40), o.offset(42, 10, 40))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(hit, how); check(asked, "a hit on the run to his pile across the lava, its clock ~165 s: the pile's clock never asked: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Blaze s2696B; private static int s2696T; private static String s2696Hide;
    /** Stage 2696 (rehearsal s1-9f30 on 9f30f779, the death, 17:56:29-17:57:04: held at his hide at 123, 52, 62 out of the shooters' sight, then 2 below it at 124, 50, 61 under a blaze 4.8 off: "held" stayed, the run's own "no closer in 2.5 s" never asked, 30 s walking at a spot 2 up with no way to it; and "no meal on the run: the Blaze 4.8 off has a line on him: out of its sight first" every 3 s at hunger 17, burning, health 14 to 4, healing nothing; dead). Held at a hide 2 above him with no way up, a blaze 5 off with a line on him, burning, hunger 17, 2 meals: within 6 s that hide is given up for another, and he eats. */
    static boolean st2696(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(66400, 80, 57800), hide = o.offset(-1, 2, 1);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2696B != null) s2696B.discard(); s2696B = null; s2696T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m != s2696B)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -16), o.offset(16, 6, 16))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(hide.offset(-1, -2, -1), hide.offset(1, -1, 1))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2 | 16); // (his hide on a ledge 2 up: no step up to it from where he stands)
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 1.5, o.getY(), o.getZ() - 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 2)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); return true; }
        if (t[0] == 40) {
            c.tasks.clear(); c.currentTask = null; c.setHealth(11); c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); c.setRemainingFireTicks(100);
            s2696B = net.minecraft.world.entity.EntityType.BLAZE.create(level); s2696B.moveTo(o.getX() + 6.5, o.getY() + 1, o.getZ() - 0.5, 90, 0); s2696B.setNoAi(true); s2696B.setPersistenceRequired(); level.addFreshEntity(s2696B); s2696B.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2696B);
            s2696Hide = c.work.escapeHoldForTest(hide, "hide"); c.tasks.add(new com.claudemod.entity.life.Task.Flee(20 * 30)); s2696T = t[0]; return true; }
        if (s2696T < 0) return true;
        if (t[0] % 10 == 0 && s2696B != null) { s2696B.setTarget(c); c.getFoodData().setFoodLevel(Math.min(17, c.getFoodData().getFoodLevel())); }
        String now = c.work.escapeHoldForTest(null, null); boolean moved = !now.replace(" held", "").equals(s2696Hide.replace(" held", "")); /* (another spot, not the hold's mark alone) */ boolean ate = c.getInventory().countItem(Items.COOKED_COD) < 2 || c.isUsingItem() && c.getUseItem().is(Items.COOKED_COD);
        if (!(moved && ate) && t[0] - s2696T < 20 * 6) return true;
        String how = String.format("%.1f s, health %.1f, his escape %s (was %s), %s, at %s, doing %s", (t[0] - s2696T) / 20.0, c.getHealth(), now, s2696Hide, ate ? "a meal begun" : "no meal", c.blockPosition().subtract(o).toShortString(), c.currentTask);
        if (s2696B != null) s2696B.discard(); s2696B = null; c.clearFire(); c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.stopUsingItem(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -16), o.offset(16, 6, 16))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(moved, "2 below his hide with no way up, under a blaze, held there: " + how);
        check(ate, "burning at hunger 17 with 2 meals, his run going nowhere, no meal: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2710 (rehearsal s1-8b87 on 8b87fe65, 01:42:51-01:43:05: hunting hoglins for porkchop, armor 18, a diamond sword and a shield, four hoglins on him: "fight.flee (3 on him ...): fight ~31 s (17 swings, ~3 HP of hits)", 20 -> 2 in 14 s, 20.1 HP in 10 hits, 6 blocked: his record had hoglins only with his shield in hand, 0.18 hits a swing, and the ones his shield wasn't turned to were priced at that). Four hoglins round him, his record as live: their fight priced at no less than 12 HP of hits. */
    static boolean st2710(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(66800, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(8, 4, 8))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_PORKCHOP, 4)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] < 40) return true;
        java.util.List<net.minecraft.world.entity.monster.hoglin.Hoglin> hs = new java.util.ArrayList<>(); for (int[] d : new int[][] {{2, 1}, {-2, 1}, {1, -2}, {-1, 3}}) { var hg = net.minecraft.world.entity.EntityType.HOGLIN.create(level); hg.moveTo(o.getX() + 0.5 + d[0], o.getY(), o.getZ() + 0.5 + d[1], 0, 0); hg.setNoAi(true); hg.setPersistenceRequired(); level.addFreshEntity(hg); hg.setTarget(c); com.claudemod.entity.life.Perception.felt(c, hg); hs.add(hg); }
        com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.hitsForTest(c, "hoglin|shield", 7, 127); com.claudemod.entity.life.CombatLog.hitsForTest(c, "hoglin|bare", 1, 6); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|bare", 9, 28); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|shield", 25, 171); /* (his own record as it stood at 01:42:51, config/claude/learned/claude/records/combat.jsonl less the run's six hoglin fights from then on: hoglins 7 on him in 127 of his swings with his shield in hand, 1 in 6 without (under fight.record_min_swings: none)) */
        String odds = c.work.fleeOddsForTest(hs.get(0)); var mm = java.util.regex.Pattern.compile("~([0-9]+) HP of hits").matcher(odds); int hp = mm.find() ? Integer.parseInt(mm.group(1)) : -1;
        String how = "four hoglins round him, armor " + c.getArmorValue() + ", a diamond sword and a shield, his record as live: " + odds + " (live: 20.1 HP in 10 hits)";
        int hpAir = -1; if (stage[0] == 2721) { double y0 = c.getY(); c.setPos(c.getX(), y0 + 1.0, c.getZ()); c.setOnGround(false); String oa = c.work.fleeOddsForTest(hs.get(0)); var ma = java.util.regex.Pattern.compile("~([0-9]+) HP of hits").matcher(oa); hpAir = ma.find() ? Integer.parseInt(ma.group(1)) : -1; c.setPos(c.getX(), y0, c.getZ()); c.setOnGround(true); how += "; 1 up in the air (a crit jump, a knock): " + oa; } /* (stage 2721: s1-8b87 and 2713 after 2694, the same four at ~14 HP 5-6 off and ~3 HP adjacent, the adjacent prices taken mid-jump) */
        for (var hg : hs) hg.discard(); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(8, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        if (stage[0] == 2721) check(hpAir >= hp * 0.8, "four hoglins round him priced at ~" + hpAir + " HP with him in the air against ~" + hp + " on the ground: " + how); else check(hp >= 12, "four hoglins on him priced at ~" + hp + " HP of hits: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2713Lip; private static String s2713Kind; private static boolean s2713Tower; private static int s2713T; private static float s2713Low; private static double s2713Top; private static String s2713Was; private static java.util.List<net.minecraft.world.entity.monster.hoglin.Hoglin> s2713H = java.util.List.of();
    /** Stage 2713 (rehearsal s1-8b87 on 8b87fe65, 01:42:49-01:43:05: on his walk to the hunt's ground, its 2-up tower queued behind the walk, a herd of four hoglins came at him: fight.flee had fight, run and a shut-in, no tower; "fight ~37 s (17 swings, ~7 HP of hits)", fought on foot, 20 -> 2 in 14 s). The Nether, flat netherrack, four hoglins after him, armor 18, a diamond sword, a shield and 14 crimson planks: up a tower out of their reach, no lower than 14 HP. */
    static boolean st2713(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(18400, 64, 10400);
        if (t[0] == 1 || t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (var hg : s2713H) hg.discard(); s2713H = new java.util.ArrayList<>(); s2713T = -1; s2713Low = 20; s2713Top = 0; s2713Tower = false; s2713Kind = null; s2713Lip = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !s2713H.contains(m))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-13, -2, -13), o.offset(13, 9, 13))) nl.setBlock(q, (q.getY() < o.getY() || q.getY() == o.getY() + 9 || Math.abs(q.getX() - o.getX()) == 13 || Math.abs(q.getZ() - o.getZ()) == 13 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2 | 16); /* (walled and roofed: the Nether's lava round it flowed in, in a batch) */
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.commandActive = false; c.prefs.put("stay_close", "no"); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.CRIMSON_PLANKS, 14)); /* (his pack at 01:42:40: a diamond pickaxe, planks 14, no cobble, his netherrack dropped for room) */ c.getInventory().add(new ItemStack(Items.COOKED_PORKCHOP, 4));
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            return true; }
        if (t[0] >= 60 && s2713T < 0 && (nl.isPositionEntityTicking(o) || t[0] >= 240)) { com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.hitsForTest(c, "hoglin|shield", 7, 127); com.claudemod.entity.life.CombatLog.hitsForTest(c, "hoglin|bare", 1, 6); /* (his record as it stood at 01:42:51) */
            for (int[] d : new int[][] {{6, 1}, {-5, 3}, {2, -6}, {-3, -5}}) { var hg = net.minecraft.world.entity.EntityType.HOGLIN.create(nl); hg.moveTo(o.getX() + 0.5 + d[0], o.getY(), o.getZ() + 0.5 + d[1], 0, 0); hg.setPersistenceRequired(); nl.addFreshEntity(hg); hg.setTarget(c); hg.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, (net.minecraft.world.entity.LivingEntity) c); s2713H.add(hg); }
            s2713Was = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.flee")); s2713T = t[0]; return true; }
        if (s2713T < 0) return true;
        s2713Low = Math.min(s2713Low, c.getHealth()); s2713Top = Math.max(s2713Top, c.getY() - o.getY()); if (c.getY() - o.getY() >= 1.9 && c.onGround() && (c.pillarBlocks.contains(c.blockPosition().below()) || nl.getBlockState(c.blockPosition().below()).is(Blocks.CRIMSON_PLANKS))) { s2713Tower = true; s2713Kind = nl.getBlockState(c.blockPosition().below()).getBlock().getName().getString(); int lip = 0; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (!nl.getBlockState(c.blockPosition().relative(d)).isAir()) lip++; s2713Lip = Math.max(s2713Lip, lip); } if (c.getHealth() < 4) c.setHealth(4); /* (no death: the stage reads how low) */
        boolean alive = s2713H.stream().anyMatch(net.minecraft.world.entity.LivingEntity::isAlive), down = c.currentTask == null && c.tasks.isEmpty(); if ((alive || !down) && t[0] - s2713T < 20 * 60) return true; /* (his way down after them) */
        int dead = (int) s2713H.stream().filter(x -> !x.isAlive()).count(), planks = c.getInventory().countItem(Items.CRIMSON_PLANKS) + (int) nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(32), i -> i.getItem().is(Items.CRIMSON_PLANKS)).stream().mapToInt(i -> i.getItem().getCount()).sum(); int placed = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -12), o.offset(12, 8, 12))) if (nl.getBlockState(q).is(Blocks.CRIMSON_PLANKS) || nl.getBlockState(q).is(Blocks.NETHERRACK)) placed++;
        String how = String.format("%.1f s, %d of 4 hoglins dead, his lowest %.1f HP (live 2), at most %.1f up, %d of his 14 planks on him or dropped,  %d of his blocks standing, his tower of %s with %d of 4 lip blocks round its top, doing %s, queue %s; fight.flee: %s", (t[0] - s2713T) / 20.0, dead, s2713Low, s2713Top, planks, placed, s2713Kind, s2713Lip, c.currentTask, c.tasks, String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.flee")));
        for (var hg : s2713H) hg.discard(); s2713H = new java.util.ArrayList<>(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.work.forgetFight(); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); c.stopUsingItem(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.pillarBlocks.clear();
        for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(32))) it.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -2, -12), o.offset(12, 8, 12))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(s2713Tower, "four hoglins after him, 14 planks on him: no tower, the fight on foot: " + how); check(placed == 0, "his tower left standing: " + how);
        check(s2713Low >= 14, "four hoglins after him: down to " + s2713Low + " HP: " + how);
        check(dead == 4, "four hoglins after him: " + dead + " of them dead in 60 s: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2723T = -1, s2723Rack, s2723Lip; private static float s2723Low; private static java.util.List<net.minecraft.world.entity.monster.hoglin.Hoglin> s2723H = java.util.List.of();
    /** Stage 2723 (rehearsal s1-8b87 01:42: the hunt met a herd with planks only, his netherrack thrown for room; D2D 12-19: in the Nether rock is everywhere, the hunt gathers the cup's ~10 first). The Nether, "collect porkchop", a herd of four 22 off out of their sight range, 14 planks and no rock: netherrack on him for his towers before they're on him, the fight from up one. */
    static boolean st2723(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(18800, 64, 10800);
        if (t[0] == 1 || t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (var hg : s2723H) hg.discard(); s2723H = new java.util.ArrayList<>(); s2723T = -1; s2723Rack = 0; s2723Lip = 0; s2723Low = 20; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !s2723H.contains(m))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -3, -14), o.offset(30, 9, 14))) nl.setBlock(q, (q.getY() < o.getY() || q.getY() == o.getY() + 9 || Math.abs(q.getX() - o.getX()) == 30 || Math.abs(q.getZ() - o.getZ()) == 14 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2 | 16); /* (walled and roofed against the lava round it) */
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.commandActive = false; c.prefs.put("stay_close", "no"); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.CRIMSON_PLANKS, 14)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 2)); /* (planks only, as at 01:42; little food: the kit's hunt is the hoglins) */
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] >= 60 && s2723T < 0 && (nl.isPositionEntityTicking(o) || t[0] >= 240)) { com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c);
            for (int[] d : new int[][] {{22, 0}, {23, 2}, {22, -2}, {24, 1}}) { var hg = net.minecraft.world.entity.EntityType.HOGLIN.create(nl); hg.moveTo(o.getX() + 0.5 + d[0], o.getY(), o.getZ() + 0.5 + d[1], 0, 0); hg.setPersistenceRequired(); nl.addFreshEntity(hg); s2723H.add(hg); }
            s2723T = t[0]; return true; }
        if (s2723T < 0) return true;
        if (t[0] - s2723T < 20) return true; if (t[0] - s2723T == 20) { c.commandActive = true; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("collect", "porkchop", 16)); return true; } /* (asked for, a second after the herd is in: the kit's own food pick doesn't swap it for beef; asked the tick they went in, in a batch, "no hoglin within 48") */
        s2723Low = Math.min(s2723Low, c.getHealth()); if (c.getHealth() < 4) c.setHealth(4); s2723Rack = Math.max(s2723Rack, c.getInventory().countItem(Items.NETHERRACK));
        if (c.onGround() && c.pillarBlocks.contains(c.blockPosition().below())) { int lip = 0; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (!nl.getBlockState(c.blockPosition().relative(d)).isAir()) lip++; s2723Lip = Math.max(s2723Lip, lip); }
        boolean alive = s2723H.stream().anyMatch(net.minecraft.world.entity.LivingEntity::isAlive), done = !alive && c.currentTask == null && c.tasks.isEmpty(); if (!done && t[0] - s2723T < 20 * 120) return true;
        int dead = (int) s2723H.stream().filter(x -> !x.isAlive()).count(), planks = c.getInventory().countItem(Items.CRIMSON_PLANKS);
        String how = String.format("%.1f s, %d of 4 hoglins dead, at most %d netherrack on him, %d of 4 lip blocks round his tower's top, his lowest %.1f HP, %d planks left, doing %s, queue %s", (t[0] - s2723T) / 20.0, dead, s2723Rack, s2723Lip, s2723Low, planks, c.currentTask, c.tasks);
        for (var hg : s2723H) hg.discard(); s2723H = new java.util.ArrayList<>(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.commandActive = false; c.work.forgetFight(); c.stopUsingItem(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.pillarBlocks.clear();
        for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) it.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -3, -14), o.offset(30, 9, 14))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(s2723Rack >= 10, "the herd met with planks only, no netherrack gathered for his towers: " + how);
        check(dead == 4, "the hunt: " + how); /* (his lowest is the knock off his tower's top, open: stage 2713 after 2694) */
        pass(stage, t, how); return true;
    }
    private static int s2725T = -1;
    /** Stage 2725 (rehearsal s1-b0e6 on b0e6b517, 06:10:15-21: his Bore "on level at y 20 till there's ground" bridged through a flooded cave, then dropped; idle on his bridge block at 580, 19, -243 in flowing water, "walk none, next node none, move goal none", the current carried him off its end, 9-10 down, 20 -> 10, a zombie crowd below). A 1-wide cobblestone bridge over a 10-deep pit, water running over it from a source at its end, him standing still on it: he stays on it. */
    static boolean st2725(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(68400, 100, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2725T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, -12, -7), o.offset(7, 4, 7))) level.setBlock(q, (q.getY() == o.getY() - 12 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int x = -3; x <= 3; x++) level.setBlock(o.offset(x, -1, 0), Blocks.COBBLESTONE.defaultBlockState(), 3);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() - 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] == 30) { level.setBlock(o.offset(-1, 0, -1), Blocks.STONE.defaultBlockState(), 3); level.setBlock(o.offset(-1, 0, 0), Blocks.WATER.defaultBlockState(), 3); s2725T = t[0]; return true; } /* (water in his own cell, a wall on its north: it runs off the bridge's south side, its current through him; water spreads to its nearest drop, a source at the bridge's end only fell off there) */
        if (s2725T < 0) return true;
        boolean on = c.getY() >= o.getY() - 0.3 && Math.abs(c.getZ() - (o.getZ() + 0.5)) <= 0.8 && Math.abs(c.getX() - o.getX()) <= 3.8;
        if (on && t[0] - s2725T < 20 * 8) return true;
        String how = String.format("%.1f s in the water, him at %.2f, %.2f, %.2f (the bridge at y %d, z %d, x %d..%d), health %.1f, sneaking %s", (t[0] - s2725T) / 20.0, c.getX(), c.getY(), c.getZ(), o.getY() - 1, o.getZ(), o.getX() - 3, o.getX() + 3, c.getHealth(), c.isShiftKeyDown());
        c.setShiftKeyDown(false); c.setHealth(20); c.fallDistance = 0; { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-7, -12, -7), o.offset(7, 4, 7))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); /* (off the bridge first: still on it, the pit cleared under him killed him for the next stage) */
        check(on, "carried off his bridge by its water, standing still on it: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2728 (rehearsal s1-2248 on 224821c5, 07:51:06: ways.out to #7 64 off, "his own way there ~3938 s (78 cells of his trail, ~27 s of it in the caves)" against "a shaft straight up, then over the land ~198 s": the five hostiles he knew within 32 of him priced as on him the whole way, wherever they stood). A tunnel under the rock, his trail along it to the spot 64 off, five zombies he knows of 12 behind him: his own way there priced as the walk and the dark, not their hits. */
    static boolean st2728(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(69200, 40, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) for (int cx = -1; cx <= 5; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -3, -4), o.offset(70, 6, 4))) level.setBlock(q, (q.getZ() == o.getZ() && q.getX() >= o.getX() - 14 && q.getX() <= o.getX() + 66 && q.getY() >= o.getY() && q.getY() <= o.getY() + 1 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int k = -2000; for (int x = 0; x <= 64; x++) rows.add(new int[] {k++, o.getX() + x, o.getY(), o.getZ()}); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][])); return true; }
        if (t[0] != 60) return true;
        java.util.List<net.minecraft.world.entity.monster.Zombie> zs = new java.util.ArrayList<>(); for (int i = 0; i < 5; i++) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() - 12 - (i % 2) + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); com.claudemod.entity.life.Perception.felt(c, z); zs.add(z); }
        String opts = com.claudemod.entity.nav.WaysOut.optsForTest(c, o.offset(64, 0, 0)); var mm = java.util.regex.Pattern.compile("his own way there ([0-9]+) s").matcher(opts); long own = mm.find() ? Long.parseLong(mm.group(1)) : -1;
        String how = "his trail 64 on through the tunnel, five zombies he knows of 12 behind him: " + opts;
        for (var z : zs) z.discard(); com.claudemod.entity.nav.Route.forgetTrail(c); ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -3, -4), o.offset(70, 6, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(own >= 0, "setup: no price for his own way there: " + how);
        check(own < 600, "his own way there priced with the five behind him on him the whole way: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2730 (rehearsal s1-2248 on 224821c5, 07:35-07:37: "64 across ahead takes 66, 0 on him: none in reach; back to the rock at 574, -16, -242 (16 off) for 37 block(s) first", a dark cave of creepers and zombies he knew, crowds of 4-5 on him, 20 -> 9). Dark under a roof, no rock in reach, rock 16 off with four zombies he knows of on it, 0 blocks on him: the trip back to it priced as the cave, not taken. */
    static boolean st2730(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(70000, 40, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) for (int cx = -2; cx <= 1; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -2, -12), o.offset(14, 5, 12))) { int dx = q.getX() - o.getX(); level.setBlock(q, (q.getY() == o.getY() + 4 || q.getY() >= o.getY() && (Math.abs(q.getZ() - o.getZ()) == 12 || dx == -24 || dx == 14) ? Blocks.STONE : q.getY() == o.getY() - 1 ? (dx >= 1 ? Blocks.AIR : dx <= -15 && dx >= -19 ? Blocks.STONE : Blocks.OAK_PLANKS) : q.getY() < o.getY() - 1 ? (dx >= 1 ? Blocks.AIR : Blocks.OAK_PLANKS) : Blocks.AIR).defaultBlockState(), 2 | 16); } /* (a dark room under a rock roof, walled, its floor planks, a stone patch 16 west, a gap east) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] != 60) return true;
        java.util.List<net.minecraft.world.entity.monster.Zombie> zs = new java.util.ArrayList<>(); for (int i = 0; i < 4; i++) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() - 16 - i + 0.5, o.getY(), o.getZ() + 0.5 + (i % 2), 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); com.claudemod.entity.life.Perception.felt(c, z); zs.add(z); }
        var bore = new com.claudemod.entity.life.Task.Bore(o.offset(40, 0, 0), o.getY()); boolean went = c.work.boreStockForTest(bore, 37, net.minecraft.core.Direction.EAST); boolean toRock = c.tasks.stream().anyMatch(x -> x instanceof com.claudemod.entity.life.Task.GoTo gt && gt.pos().getX() <= o.getX() - 12);
        String how = "four zombies he knows of on the rock 16 off in the dark, 0 blocks on him: " + (went ? "stock queued" : "no stock") + ", queue " + c.tasks + "; " + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("bore.stock"));
        for (var z : zs) z.discard(); c.tasks.clear(); ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -2, -12), o.offset(14, 5, 12))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(!toRock, "back to the rock among four he knows of in the dark for blocks: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2729 (rehearsal s1-2248 on 224821c5, 07:54:41-07:54:49: "straight up from 585, -4, -237 to the land at y 70", up a crack in a cave three walls and a floor a level, his 57 blocks to 8 in 7 levels, the bore after it out of blocks and back to the rock in a dark cave, stage 2730). His shaft up a crack open west and north for 10 levels, then the rock to the land, nothing about, 32 blocks: the crack's sides left open, a floor a level. */
    static boolean st2729(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(70400, 40, 58200); int top = o.getY() + 16;
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -8), o.offset(8, 22, 8))) { int dx = q.getX() - o.getX(), dz = q.getZ() - o.getZ(), dy = q.getY() - o.getY(); boolean crack = dy >= 0 && dy <= 9 && (dx == 0 && dz == 0 || dx == -1 && dz == 0 || dx == 0 && dz == -1); level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : crack ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16); } /* (the crack: his column, the one west of it and the one north, 10 high) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; return true; }
        if (t[0] == 40) { c.tasks.clear(); c.currentTask = null; c.tasks.add(new com.claudemod.entity.life.Task.Shaft(o, top + 1)); s2729T = t[0]; return true; }
        if (s2729T < 0) return true;
        if (c.getY() < top - 1.2 && t[0] - s2729T < 20 * 60) return true;
        int walls = 0; for (int dy = 0; dy <= 9; dy++) for (BlockPos q : new BlockPos[] {o.offset(-1, dy, 0), o.offset(0, dy, -1)}) if (!level.getBlockState(q).isAir()) walls++;
        int left = c.getInventory().countItem(Items.COBBLESTONE) + c.getInventory().countItem(Items.STONE) + c.getInventory().countItem(Items.COBBLED_DEEPSLATE);
        String how = String.format("%.1f s, at %s of %d up, %d of the crack's 20 side cells walled, %d blocks left of 32, doing %s", (t[0] - s2729T) / 20.0, c.blockPosition().subtract(o).toShortString(), top - o.getY(), walls, left, c.currentTask);
        c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -8), o.offset(8, 22, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(c.getY() >= top - 1.2 || left > 0, "setup: not up in 60 s: " + how);
        check(walls <= 4, "the crack's open sides walled with nothing about: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2729T = -1;
    private static int s2731T = -1; private static net.minecraft.world.entity.monster.Creeper s2731C; private static boolean s2731Blew; private static float s2731Low;
    /** Stage 2731 (rehearsal s1-2248 on 224821c5, 07:21:29-30, by his house at night: "a creeper lit 2.7 off him, 30 ticks to the bang: 1 sprint-hit(s) from where he is in 1 ticks, then a sprint away: defused in 9 ticks"; after the hit the plan asked again went for a second hit at 3.3 off with 17 ticks left, a chase toward it between, then "lit 4.2 off him, 8 ticks to the bang: a sprint away", and it blew, a crater 7 off his house). A creeper after him 2.7 off on open ground, a diamond sword, iron, fed: it never blows. */
    static boolean st2731(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(70800, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2731C != null) s2731C.discard(); s2731C = null; s2731T = -1; s2731Blew = false; s2731Low = 20; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1 && t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40), m -> m != s2731C)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -2, -14), o.offset(14, 6, 14))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] == 40) { s2731C = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2731C.moveTo(o.getX() + 3.2, o.getY(), o.getZ() + 0.5, 90, 0); s2731C.setPersistenceRequired(); level.addFreshEntity(s2731C); s2731C.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2731C); s2731T = t[0]; return true; } /* (2.7 off his middle: it lights at once, under 3) */
        if (s2731T < 0) return true;
        s2731Low = Math.min(s2731Low, c.getHealth()); if (!s2731C.isAlive() && s2731C.getHealth() > 0) s2731Blew = true; /* (gone with its health: the bang, not his sword) */
        if (s2731C.isAlive() && t[0] - s2731T < 20 * 6) return true;
        String how = String.format("%.1f s, the creeper %s, his lowest %.1f HP, him at %.1f off his start", (t[0] - s2731T) / 20.0, s2731Blew ? "blew" : s2731C.isAlive() ? "alive, " + (s2731C.getSwellDir() > 0 ? "swelling" : "not swelling") : "killed by him", s2731Low, Math.sqrt(c.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(o))));
        if (s2731C != null) s2731C.discard(); s2731C = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -2, -14), o.offset(14, 6, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setHealth(20);
        check(!s2731Blew, "the lit creeper blew: " + how);
        pass(stage, t, how); return true;
    }
    private static String s2736Both = ""; private static int s2736T = -1, s2736UnderGone = -1, s2736Downs = 0; private static final java.util.Set<Object> s2736Down = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()); private static String s2736Booked = "";
    /** Stage 2736 (rehearsal s1-c12f on c12f0854, 09:01:29-33: his walk put a bridge block at 581, 19, -243 over the cave's 10-block drop; 4 s on, "taking down his pillar at 581, 19, -243 before moving on", him on it, a Pillar(-1) dug it, "claimed by two of his systems", and left him one block of bridge in the water; stage 2737 the fall off it). On the bridge his walk put down, two blocks over a 10-deep pit, a Pillar(-1) queued: his walk's blocks stay, him on them. */
    static boolean st2736(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(71200, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2736T = -1; s2736UnderGone = -1; s2736Downs = 0; s2736Down.clear(); c.pillarBlocks.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -12, -6), o.offset(6, 4, 6))) level.setBlock(q, (q.getY() == o.getY() - 12 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (int x = 0; x <= 1; x++) level.setBlock(o.offset(x, -1, 0), Blocks.COBBLESTONE.defaultBlockState(), 3);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] == 30) { for (int x = 0; x <= 1; x++) { BlockPos b = o.offset(x, -1, 0); BlockPos at = o.offset(1 - x, 0, 0); c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.TempLedger.placed(c, level, b, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(b.immutable()); } c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); s2736Booked = ""; for (int x = 0; x <= 1; x++) { var eb = com.claudemod.entity.life.TempLedger.entry(c, o.offset(x, -1, 0)); s2736Booked += (eb == null ? "nothing" : eb.why) + " "; } /* (his walk's puts, each booked as he stood on the other, "bridge" as live: then on the one his walk took him to, as the pickup did live) */
            c.tasks.clear(); c.currentTask = null; c.tasks.add(new com.claudemod.entity.life.Task.Pillar(-1)); c.tasks.add(new com.claudemod.entity.life.Task.Wait(80, false)); s2736T = t[0]; s2736Both = ""; return true; } /* (the take-down with a job after it on the queue, as his walk was live: no idle tidy in the first 4 s) */
        if (s2736T < 0) return true;
        if (s2736UnderGone < 0 && level.getBlockState(o.below()).isAir()) s2736UnderGone = t[0] - s2736T;
        if (t[0] == s2736T + 1 || t[0] - s2736T == 20 * 8) { String lg = com.claudemod.entity.life.MindLog.recent(); int n = 0; for (int k = lg.indexOf("cleaning up: taking down his pillar"); k >= 0; k = lg.indexOf("cleaning up: taking down his pillar", k + 1)) n++; s2736Downs = t[0] == s2736T + 1 ? -n : s2736Downs + n; } /* (his idle clean-up's take-downs asked over his walk's blocks in the 8 s: each one finishes in his own tick, so his log counts them) */
        if (t[0] - s2736T == 20 * 4) s2736Both = (level.getBlockState(o.below()).isAir() ? "under him dug" : "under him there") + ", " + (level.getBlockState(o.offset(1, -1, 0)).isAir() ? "the other dug" : "the other there"); /* (4 s in, his job still on: both are his walk's) */
        if (t[0] - s2736T < 20 * 8) return true;
        var e = com.claudemod.entity.life.TempLedger.entry(c, o.below()); boolean under = !level.getBlockState(o.below()).isAir(), on = c.getY() >= o.getY() - 0.1, other = !level.getBlockState(o.offset(1, -1, 0)).isAir();
        String how = String.format("4 s after the Pillar(-1), a job on: " + s2736Both + "; 8 s after: " + s2736Downs + " clean-up take-down(s) asked, the block under him " + (s2736UnderGone < 0 ? "never dug" : "dug at " + s2736UnderGone / 20.0 + " s") + ", now %s (booked %s), the other %s (booked at the start: " + s2736Booked.trim() + "), him at %.2f (the bridge's top %d), doing %s, queue %s", under ? "there" : "dug", e == null ? "nothing" : e.why, level.getBlockState(o.offset(1, -1, 0)).isAir() ? "dug" : "there", c.getY(), o.getY(), c.currentTask, c.tasks);
        c.tasks.clear(); c.currentTask = null; c.pillarBlocks.clear(); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } c.fallDistance = 0; c.setHealth(20);
        ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -12, -6), o.offset(6, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(s2736Booked.equals("bridge bridge "), "setup: his walk's blocks not booked as bridge: " + how);
        check(s2736Both.equals("under him there, the other there") && on, "his walk's bridge taken down by the take-down over the drop: " + how);
        check(s2736Downs <= 0, "the take-down asked again and again over his walk's blocks: " + how); /* (the other may go: the ledger's tidy takes a bridge block he is off) */
        pass(stage, t, how); return true;
    }
    private static int s2737T = -1; private static String s2737Fall; private static double s2737Low;
    /** Stage 2737 (rehearsal s1-c12f on c12f0854, 09:01:39-41, the cave at 576-581, 9-19, -241..-243: on his bridge block at 580, 19, -243, "Route gave no legs, the walker's alone", its walk off the bridge's end into a column with water 10 down at 577, 9, one cell of it, rock beside; he drifted and came down at 576, 11 beside it, 20 -> 12). A bridge block over a cave 10 deep, under the column beside it one cell of water in the rock: the fall into it priced as the miss it can be, and his walk to the floor beyond never off the lip into it. */
    static boolean st2737(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(71600, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2737T = -1; s2737Low = 20; c.pillarBlocks.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(30))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -14, -6), o.offset(6, 4, 6))) level.setBlock(q, (q.getY() <= o.getY() - 11 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); /* (the cave's floor: its top 10 under his feet) */
            level.setBlock(o.offset(0, -1, 0), Blocks.COBBLESTONE.defaultBlockState(), 3); level.setBlock(o.offset(1, -1, 0), Blocks.COBBLESTONE.defaultBlockState(), 3); level.setBlock(o.offset(-1, -11, 0), Blocks.WATER.defaultBlockState(), 3); /* (his bridge, and one cell of water in the floor under the column west of it, as at 577, 9) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] == 40) { var f = com.claudemod.entity.nav.Leaps.fall(c, level, o.offset(-1, 0, 0), c.getY(), 0); s2737Fall = f.down() + " down onto " + f.onto() + ", " + f.hp() + " HP"; c.tasks.clear(); c.currentTask = null; c.getNavigation().moveTo(o.getX() - 6.5, o.getY() - 10, o.getZ() + 0.5, 1.0); s2737T = t[0]; return true; } /* (the plan's read of that drop, then a walk to the floor beyond, as the walker alone) */
        if (s2737T < 0) return true;
        s2737Low = Math.min(s2737Low, c.getHealth()); if (c.getY() >= o.getY() - 0.5 && t[0] - s2737T < 20 * 6) { if (t[0] % 20 == 0 && c.getNavigation().isDone()) c.getNavigation().moveTo(o.getX() - 6.5, o.getY() - 10, o.getZ() + 0.5, 1.0); return true; }
        String how = String.format("the plan's fall into the column beside his bridge: %s; %.1f s on, him at %.2f, %.2f (the bridge's top %d), his lowest %.1f HP", s2737Fall, (t[0] - s2737T) / 20.0, c.getX(), c.getY(), o.getY(), s2737Low);
        boolean off = c.getY() < o.getY() - 0.5; boolean priced = !s2737Fall.contains("onto water");
        c.tasks.clear(); c.currentTask = null; c.getNavigation().stop(); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } c.fallDistance = 0; c.setHealth(20);
        ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -14, -6), o.offset(6, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(priced, "one cell of water 11 down read as a landing he can't miss: " + how);
        check(!off, "walked off his bridge into the drop: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2738 (rehearsal s1-c12f on c12f0854, 09:08:04: on his perch at 105, 61, 49, two blazes 13-19 off shooting him, no food: "no cover: nothing calls for it (no shooter on him, 1 hostile(s) within 14, no phantoms)"). The Nether, his perch, two blazes after him 13 and 19 off, one just hit him: the cover check counts them. */
    static boolean st2738(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(20000, 64, 11200);
        if (t[0] == 1 || t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -6, -24), o.offset(24, 10, 24))) nl.setBlock(q, (q.getY() <= o.getY() - 4 || q.getY() == o.getY() + 10 || Math.abs(q.getX() - o.getX()) == 24 || Math.abs(q.getZ() - o.getZ()) == 24 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -4; dy <= -1; dy++) nl.setBlock(o.offset(dx, dy, dz), Blocks.COBBLESTONE.defaultBlockState(), 3); /* (his perch: 3 across, 3 over the netherrack) */
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 4));
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] != 60) return true;
        java.util.List<net.minecraft.world.entity.monster.Blaze> bs = new java.util.ArrayList<>(); for (int[] d : new int[][] {{-10, -2, 8}, {-12, -2, -15}}) { var b = net.minecraft.world.entity.EntityType.BLAZE.create(nl); b.moveTo(o.getX() + 0.5 + d[0], o.getY() + d[1], o.getZ() + 0.5 + d[2], 0, 0); b.setNoAi(true); b.setPersistenceRequired(); nl.addFreshEntity(b); b.setTarget(c); com.claudemod.entity.life.Perception.felt(c, b); bs.add(b); }
        c.setLastHurtByMob(bs.get(0)); String why = c.work.digInForTest();
        String how = "two blazes after him 13 and 19 off, one just hit him, on his perch: " + why;
        for (var b : bs) b.discard(); c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -6, -24), o.offset(24, 10, 24))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(!why.contains("no shooter on him"), "the blazes shooting him not counted as shooters by his cover check: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2739T = -1, s2739OnBlaze = 0; private static net.minecraft.world.entity.monster.Blaze s2739B; private static net.minecraft.world.entity.monster.hoglin.Hoglin s2739H; private static String s2739Killer;
    /** Stage 2739 (rehearsal s1-c12f on c12f0854, 09:07:55-09:11:24, the fortress bridge crossing at 105-109, 50-54, 42-78: hunting a hoglin 3 under his pillar's top at 106, 54-57, 50 ("not closing on the Hoglin (3 off, 3 at best, 5 s): the next one" six times), 0 meals, food 20, a shield and diamond armor, a blaze 19 off at 105, 55, 70; on every fireball "fighting back: Blaze", closeOnShooter "no food on me to heal on: not going in after the Blaze, out of its sight instead", then a stand in its sight: 4 min, the hoglin never killed). The live cells shifted (his blocks as saved at 09:11:32), him on his pillar 4 over the deck, a hoglin under it, the blaze held 20 off, its bursts fired at him: the hunt done under its fireballs. */
    static boolean st2739(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos B = new BlockPos(20300, 0, 11500); /* (the live cell x, y, z is B.offset(x, y, z)) */
        if (t[0] == 1 || t[0] % 10 == 0) { nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(B.offset(106, 55, 58)), 3, B.offset(106, 55, 58)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2739T = -1; s2739OnBlaze = 0; s2739B = null; s2739H = null; s2739Killer = null; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(B.offset(90, 40, 38), B.offset(122, 68, 80))) { int x = q.getX() - B.getX(), y = q.getY(), z = q.getZ() - B.getZ();
                boolean deckNS = x >= 105 && x <= 109 && y >= 50 && y <= 53, deckEW = z >= 57 && z <= 61 && y >= 50 && y <= 53, wallNS = (x == 105 || x == 109) && y == 54 && (z < 57 || z > 61), wallEW = (z == 57 || z == 61) && y == 54 && (x < 106 || x > 108);
                nl.setBlock(q, (y == 40 ? Blocks.NETHERRACK : deckNS || deckEW || wallNS || wallEW ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2 | 16); }
            for (int[] q : new int[][] {{106, 54, 50}, {106, 55, 50}, {106, 56, 50}, {106, 57, 50}, {105, 58, 49}, {105, 58, 50}, {105, 59, 50}, {105, 59, 51}, {105, 60, 51}, {104, 60, 50}, {102, 61, 50}}) nl.setBlock(B.offset(q[0], q[1], q[2]), Blocks.COBBLESTONE.defaultBlockState(), 3);
            for (int[] q : new int[][] {{104, 58, 50}, {103, 59, 50}, {104, 59, 50}, {102, 60, 50}, {103, 60, 50}}) nl.setBlock(B.offset(q[0], q[1], q[2]), Blocks.NETHERRACK.defaultBlockState(), 3); /* (his blocks as the save has them at 09:11:32: the hunting pillar, 4 up after the blaze fight's tower, and the stair and cover blocks west of it) */
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; mock[0].teleportTo(level, B.getX() + 106.5, 120, B.getZ() + 50.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, B.getX() + 106.5, 58, B.getZ() + 50.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.pillarBlocks.clear(); /* (not on his take-down list: live his fights went by closeOnShooter, never the wait up his own tower) */
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 10)); c.getInventory().add(new ItemStack(Items.TORCH, 34));
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.clearFire();
            s2739H = net.minecraft.world.entity.EntityType.HOGLIN.create(nl); s2739H.moveTo(B.getX() + 106.5, 54, B.getZ() + 51.5, 0, 0); s2739H.setPersistenceRequired(); nl.addFreshEntity(s2739H);
            s2739B = net.minecraft.world.entity.EntityType.BLAZE.create(nl); s2739B.moveTo(B.getX() + 105.5, 55, B.getZ() + 70.5, 180, 0); s2739B.setPersistenceRequired(); s2739B.setNoAi(true); nl.addFreshEntity(s2739B); /* (held where it hung live; its fireballs fired below) */
            return true; }
        if (t[0] == 30) { c.tasks.clear(); c.currentTask = null; c.tasks.add(new com.claudemod.entity.life.Task.Attack(s2739H.getUUID(), 600)); s2739T = t[0]; return true; } /* (the hunt: its Attack on the hoglin from his pillar, 4 over it as live; after his arrival here, whose re-plan drops what was queued) */
        if (s2739B != null && s2739B.isAlive() && s2739B.getTarget() != c) s2739B.setTarget(c); /* (after him, as live: "on him true") */
        { int k = (t[0] - 15) % 100; if ((k == 0 || k == 6 || k == 12) && s2739B != null && s2739B.isAlive() && s2739B.hasLineOfSight(c)) { net.minecraft.world.phys.Vec3 from = s2739B.position().add(0, 1, 0), dir = c.getEyePosition().subtract(from).normalize(); /* (a blaze's burst: three 6 ticks apart, every 5 s, at his eye, the first landing as the hunt starts; live they came 5-10 s apart) */
            var fb = new net.minecraft.world.entity.projectile.SmallFireball(nl, s2739B, dir); fb.moveTo(from.x + dir.x, from.y + dir.y, from.z + dir.z, 0, 0); fb.setDeltaMovement(dir.scale(0.6)); nl.addFreshEntity(fb); } }
        if (s2739T < 0) return true;
        if (c.currentTask instanceof com.claudemod.entity.life.Task.Attack a && s2739B != null && a.target().equals(s2739B.getUUID())) s2739OnBlaze++;
        if ((t[0] - s2739T) % 100 == 0 && s2739H != null && s2739H.isAlive() && c.currentTask == null && c.tasks.isEmpty()) c.tasks.add(new com.claudemod.entity.life.Task.Attack(s2739H.getUUID(), 600)); /* (the hunt asks again, as live: "the next one" was the same hoglin every 10 s) */
        if (s2739Killer == null && s2739H != null && !s2739H.isAlive()) s2739Killer = s2739H.getLastHurtByMob() == c ? "him" : String.valueOf(s2739H.getLastHurtByMob());
        if (s2739Killer == null && t[0] - s2739T < 20 * 45) return true;
        String how = String.format("the hoglin %s after %.1f s (its health %.0f), %.1f s on an Attack on the blaze 20 off, his health %.0f, the pick: %s", s2739Killer == null ? "alive" : "killed by " + s2739Killer, (t[0] - s2739T) / 20.0, s2739H == null ? -1 : s2739H.getHealth(), s2739OnBlaze / 20.0, c.getHealth(), com.claudemod.entity.life.MindLog.lastAbout("fight.pinned"));
        if (s2739B != null) s2739B.discard(); if (s2739H != null) s2739H.discard(); for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.projectile.SmallFireball.class, new net.minecraft.world.phys.AABB(B.offset(106, 55, 58)).inflate(40))) e.discard(); c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.pillarBlocks.clear(); c.clearFire();
        for (BlockPos q : BlockPos.betweenClosed(B.offset(90, 40, 38), B.offset(122, 68, 80))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setHealth(20);
        check("him".equals(s2739Killer), "the hunt never done under the blaze's fireballs: " + how);
        check(s2739OnBlaze < 20 * 3, "stood on an Attack on the blaze he won't go in after: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2740T = -1; private static float s2740Low;
    /** Stage 2740 (D2D 12-19, link 1 of the s1-c12f fall at 09:01:39: "Route gave no legs, the walker's alone", and the walker's lip guard let him off a drop the planner had turned down: one answer for drops). A ledge 3 over the floor, a lava trench in the floor by every landing off its west edge, the floor beyond it: the planner turns each drop down (lava beside where he'd land); the walker alone toward the floor beyond never takes one either. */
    static boolean st2740(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(72000, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2740T = -1; s2740Low = 20; c.pillarBlocks.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(30))) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -8, -6), o.offset(8, 6, 6))) { int x = q.getX() - o.getX(), y = q.getY() - o.getY();
                level.setBlock(q, (y == -4 && (x == -3 || x == -2) ? Blocks.LAVA : y <= -4 || y == -1 && x >= 0 && x <= 4 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); } /* (his ledge at his feet, x 0..4; the floor 3 under it; a lava trench in the floor at x -3..-2 the width of the cave, by every landing off the ledge's west edge) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] == 40) { c.tasks.clear(); c.currentTask = null; c.getNavigation().moveTo(o.getX() - 6.5, o.getY() - 3, o.getZ() + 0.5, 1.0); s2740T = t[0]; return true; } /* (the walker alone to the floor beyond the trench, as at 09:01:39) */
        if (s2740T < 0) return true;
        s2740Low = Math.min(s2740Low, c.getHealth()); if (c.getY() >= o.getY() - 0.5 && t[0] - s2740T < 20 * 8) { if (t[0] % 20 == 0 && c.getNavigation().isDone()) c.getNavigation().moveTo(o.getX() - 6.5, o.getY() - 3, o.getZ() + 0.5, 1.0); return true; }
        var f = com.claudemod.entity.nav.Leaps.fall(c, level, o.offset(-1, 0, 0), o.getY(), 0);
        String how = String.format("the drop off his ledge: %s (%s); %.1f s on, him at %.2f, %.2f, %.2f (the ledge's top %d), his lowest %.1f HP, on fire %s", com.claudemod.entity.nav.Leaps.cost(f), f.why(), (t[0] - s2740T) / 20.0, c.getX(), c.getY(), c.getZ(), o.getY(), s2740Low, c.isOnFire());
        boolean off = c.getY() < o.getY() - 0.5;
        c.tasks.clear(); c.currentTask = null; c.getNavigation().stop(); c.clearFire(); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } c.fallDistance = 0; c.setHealth(20);
        ClaudeBodyTest.hEnd(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -8, -6), o.offset(8, 6, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(!f.ok(), "setup: the planner takes the drop by the lava: " + how);
        check(!off, "the walker alone off a drop the planner turns down: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2744T = -1; private static float s2744Low; private static String s2744Lava;
    /** Stage 2744 (D2D 12-19, rehearsal s1-40f7 on 40f7a951, 14:05:12-14:05:24, the crimson forest over the lava sea at 83-92, 29-44, 34-42 in the Nether: in the weeping vines at 87, 34, 38 on his walk to his pile at 89, 51, 48, the made way "vines up to 87, 38, 38, Put 88, 37, 38, Walk 88, 38, 38, a pillar up": the block put "against the block he stands on" with no block under him there, a vine (NO_FACE), then its 2-wide lava side block at 88, 37, 39 (NO_FACE), and the walk onto the block that never went in off the vines into the lava 6 down, dead, everything burnt). The live cells (x 80-95, y 29-53, z 32-50 as saved at 14:05:41), him in the vines on the nylium at 87, 34, 38 with his live kit, the same walk: never into the lava. */
    static boolean st2744(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos B = new BlockPos(20600, 0, 11800); /* (the live cell x, y, z is B.offset(x, y, z)) */
        if (t[0] == 1 || t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(B.offset(88, 40, 41)), 3, B.offset(88, 40, 41));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2744T = -1; s2744Low = 20; s2744Lava = null; c.pillarBlocks.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(B.offset(88, 40, 41)).inflate(40))) m.discard();
        if (t[0] == 10) { String cells = "LLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLL#LLLLLLLLLLLLLLL##LLLLLLLLLLLL####LLLLLLLLLL#######LLLLLLL#########LLLLLL###########LLLL############LLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLmLLLLLLLLLLLLLLLmLLLLLLLLLLLLLLLm#LLLLLLLLLLLLLLmmLLLLLLLLLLLLLLmm#LLLLLLLLLLLLLmmmLLLLLLLLLLLLLmmLLLLLLLLLLLLLL#LLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLL###LLLLLLLLLL######LLLLLLLLLL#######LLLLLLLL########LLmm#LLLLLLLLLLLLLmm##LLLLLLLLLLLLmgg##LLLLLLLLLLLmm###LLLLLLLLLLLmm####LLLLLLLLLLmm####LLLLLLLLLLmm###LLLLLLLLLLLmmm##LLLLLLLLLLLmmm##LLLLLLLLLLLmmm##LLLLLLLLLLLmmm##LLLLLLLLLLL####LLLLLLLLLLLL##LLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLLmmm####.........gggg###.........gggg###n........gggg####........mm######n.......mm######n.......mm######........mmm####n........mmm####n........mmm####n........mmm####n........#######n........######nn........#####nn............nm...........................................................................ggm###n.........gggg###.........gggg###.........gggg###n........mm######........mm#####n........mm#####n........mm#####.........mmm###n.........mmm###n.........######n.........#####nn.........#####n..........###nn...........................................................................................gm####..........ggg###n.........ggg####.........ggg####.........m######n........#######.........######nV........######n.........######..........#####n..........#####n..........####n...........###nn...........q#n.............cccccc...........cccc............cccc..............cc..............cc...........######..........g#####..........g#####n.........######n.........######n.........######n.........######.v........#####n..........#####|..........####n...........####n...........###n.............#n.............................c....c..........c....c..........c....c..........................................######..........######..........######..........######..........######..........#####n..........#####n.v........####n..V........####n|..........####............####............##n..............#...................................................................c..........................................#####n..........#####n..........#####n..........#####n..........#####n..........#####...........####n..v........####...v........###n.|.w........####............##nwV...........##..............#...............#....................................................c..........................................#####...........#####...........#####...........####n...........####n...........####|...........####...v........###n...v........###..|.w........##nw............##.wv...........#n..............#...............#...............................................................................................#####...........####n...........####n...........####............####............###n|...........###n...v........###...wv........##n..|.w........##.w............#n.wv..w........#...............#...............n...............................................................................................##nnn...........##nn............##nn............#nnn............#nnn............#nn.|...........nnn.wwww........nnnw..ww........n#.ww|ww........nn.w...w........n...wwww........n...............n...............................................................................................................nn,.............nn..............nn..............n...............n...............n...|.w..........,.wwwww...........w..ww.........|.w.|.w...........w..ww........,...www...............c...............c...............c...............c...............c..........................................................................,.................................................www.............w|w..............ww...............w...........|..www.............www..............................................................................................................cccc.......................................................................................................Vw..w..............w|w..............ww..........w................|......................................................................................................................................c.......................................................................................................vw.www.............www.............www..........w...............V|..............................w.V.....................................................................................................c.......................................................................................................vw...............................w.w............w...............v|..............................w.vw....................................................................................................c.......................................................................................ww..............vw...............w...............www............ww.w............v|................V.............w.vw............................................................................................................................................................................................ww..............vw...............w..............wwww............ww.w............v|.w............w.vw............wwww............................................................................................................................................................w...............................ww..............vw..............ow..............owww............ww.w............v|.w..............vw............wwww............................................................................................................................................................w...............................ww..............vw...............w..............www.............w..w............v|.w..............vw............wwww..............................................................................................................................................w.............ww..............................................w...............w...............www................w............v|.w..............ww............wwww.....................................................................................cc..............c#.......................................w.............www.............................................w...............................www................w............w|.w...............w............www.............................................................................................................................................w...............................................................w...............................................www.............www..............ww............................................................................................................................................................................................................................................................................................................................................................................................................................................................................."; /* (x 80-95 fastest, then z 32-50, then y 29-53, as saved) */
            for (BlockPos q : BlockPos.betweenClosed(B.offset(77, 26, 29), B.offset(98, 56, 53))) nl.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2 | 16); /* (round the live box: rock) */
            int i = 0; for (int y = 29; y <= 53; y++) for (int z = 32; z <= 50; z++) for (int x = 80; x <= 95; x++) { char ch = cells.charAt(i++);
                var b = switch (ch) { case 'L' -> Blocks.LAVA; case '#' -> Blocks.NETHERRACK; case 'w' -> Blocks.NETHER_WART_BLOCK; case 'n' -> Blocks.CRIMSON_NYLIUM; case 'm' -> Blocks.MAGMA_BLOCK; case 'c' -> Blocks.COBBLESTONE; case 'g' -> Blocks.GRAVEL; case 'v' -> Blocks.WEEPING_VINES_PLANT; case 'V' -> Blocks.WEEPING_VINES; case '|' -> Blocks.CRIMSON_STEM; case ',' -> Blocks.CRIMSON_ROOTS; case 'o' -> Blocks.SHROOMLIGHT; case 'q' -> Blocks.NETHER_QUARTZ_ORE; default -> Blocks.AIR; };
                nl.setBlock(B.offset(x, y, z), b.defaultBlockState(), 2 | 16); }
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; mock[0].teleportTo(level, B.getX() + 88.5, 120, B.getZ() + 41.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, B.getX() + 87.5, 34, B.getZ() + 38.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_AXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 39), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.TORCH, 8), new ItemStack(Items.WATER_BUCKET)}) c.getInventory().add(it);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setHealth(19); c.getFoodData().setFoodLevel(20); return true; }
        if (t[0] == 40) { c.tasks.clear(); c.currentTask = null; c.tasks.add(new com.claudemod.entity.life.Task.GoTo(B.offset(89, 51, 48), 1.0)); s2744T = t[0]; return true; } /* (his walk to the pile, as live: the plain search finds none, the made way) */
        if (s2744T < 0) return true;
        s2744Low = Math.min(s2744Low, c.getHealth());
        if (s2744Lava == null && (c.isInLava() || c.getY() < 31.0)) s2744Lava = String.format("in the lava at %.2f, %.2f, %.2f, %.1f s on (%s)", c.getX() - B.getX(), c.getY(), c.getZ() - B.getZ(), (t[0] - s2744T) / 20.0, c.currentTask == null ? "-" : c.currentTask.getClass().getSimpleName());
        if (s2744Lava == null && t[0] - s2744T < 20 * 30) return true;
        String how = String.format("his walk from the vines at 87, 34, 38 to his pile at 89, 51, 48: %s; him at %.2f, %.2f, %.2f, his lowest %.1f HP, doing %s", s2744Lava == null ? "never into the lava in 30 s" : s2744Lava, c.getX() - B.getX(), c.getY(), c.getZ() - B.getZ(), s2744Low, c.currentTask == null ? "-" : c.currentTask.getClass().getSimpleName());
        c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.pillarBlocks.clear(); c.clearFire(); c.fallDistance = 0;
        for (BlockPos q : BlockPos.betweenClosed(B.offset(77, 26, 29), B.offset(98, 56, 53))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); { BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); } mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setHealth(20);
        check(s2744Lava == null, "walked into the lava: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2716T = -1;
    /** Stage 2716 (stage 2713 on 3126e3e6: his tower's 2 crimson planks taken down with a crafting table set down and a wooden axe made on the spot, ~9 planks for 2; equipBestTool makes an axe for any block an axe cuts). Two planks of his tower, 20 more and a diamond pickaxe on him, no axe: down by hand, no axe made, the 22 planks on him after. */
    static boolean st2716(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(67600, 80, 58200);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o); /* (3: the chunk west of it ticks too, a plank dropped at x 67599 hung in the air there) */
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2716T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 4, 6))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 1.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.CRIMSON_PLANKS, 20)); level.setBlock(o, Blocks.CRIMSON_PLANKS.defaultBlockState(), 3); level.setBlock(o.above(), Blocks.CRIMSON_PLANKS.defaultBlockState(), 3); c.pillarBlocks.addFirst(o.above().immutable()); c.pillarBlocks.addFirst(o.immutable()); return true; }
        if (t[0] == 40) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.tasks.add(new com.claudemod.entity.life.Task.Break(o.above())); c.tasks.add(new com.claudemod.entity.life.Task.Break(o)); c.tasks.add(new com.claudemod.entity.life.Task.Pickup(60)); s2716T = t[0]; return true; } /* (what his Pillar(-2) queues for it) */
        if (s2716T < 0) return true;
        boolean down = level.getBlockState(o).isAir() && level.getBlockState(o.above()).isAir() && c.currentTask == null && c.tasks.isEmpty(); if (!down && t[0] - s2716T < 20 * 30) return true;
        int planks = c.getInventory().countItem(Items.CRIMSON_PLANKS), axes = c.getInventory().countItem(Items.WOODEN_AXE), tables = c.getInventory().countItem(Items.CRAFTING_TABLE); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -6), o.offset(6, 4, 6))) if (level.getBlockState(q).is(Blocks.CRAFTING_TABLE)) tables++;
        String how = String.format("%.1f s, his tower %s, %d planks on him (22 with the tower's), %d wooden axe(s), %d table(s), doing %s, queue %s", (t[0] - s2716T) / 20.0, down ? "down" : "standing", planks, axes, tables, c.currentTask, c.tasks);
        c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.pillarBlocks.clear();
        for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(16))) it.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(down, "his tower's 2 planks not down in 30 s: " + how);
        check(axes == 0 && tables == 0 && planks >= 22, "a table and an axe made for 2 planks: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.monster.Blaze s2676B; private static int s2676Go, s2676Hit; private static String s2676Was;
    /** Stage 2676 (D2D 12-18, rehearsal s1-fdc4 on fdc46b48, 12:27:58, fight #26: one fireball on the run to his pile, and in one tick "fight.flee ... fight ~794 s", "blaze.walk_on ...: fight back ~1010 s", "fight.pile ...: run on ~88 s", 4 flips). On the run to his pile, its clock running, a blaze 9 off hits him: the pile's choice is the one decision, the blaze rules never asked over it. */
    static boolean st2676(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64400, 140, 56600), at = o.offset(60, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(at), 3, at); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2676B != null) s2676B.discard(); s2676B = null; s2676Go = -1; s2676Hit = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(96), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m != s2676B)) m.discard();
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(70, 10, 8))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.commandActive = false; c.prefs.put("stay_close", "no"); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); level.setDayTime(4000);
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] >= 60 && s2676Go < 0 && (level.isPositionEntityTicking(at) || t[0] >= 240)) {
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); /* (where he died: what falls there this tick is his) */
            java.util.List<net.minecraft.world.entity.item.ItemEntity> fell = new java.util.ArrayList<>(); for (ItemStack it0 : new ItemStack[] {new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.ENDER_EYE, 6)}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, it0); level.addFreshEntity(it); fell.add(it); }
            com.claudemod.director.ClaudeLife.markOwnDrops(c);
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (var it : fell) it.lifespan = it.getAge() + 20 * 40;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); /* (no blocks on him: no blaze cover to be had, as live: "no cover from the blazes within 16") */ c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.tasks.clear(); c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s2676Go = t[0]; return true; }
        if (s2676Go < 0) return true;
        if (s2676B == null && t[0] - s2676Go >= 40 && c.currentTask instanceof com.claudemod.entity.life.Task.GoTo) { s2676B = net.minecraft.world.entity.EntityType.BLAZE.create(level); s2676B.moveTo(c.getX() + 7, c.getY() + 5, c.getZ() + 3, 90, 0); s2676B.setNoAi(true); s2676B.setPersistenceRequired(); level.addFreshEntity(s2676B); s2676B.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2676B); s2676Was = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("blaze.walk_on")) + "|" + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("blaze.high_work_on")); s2676Hit = t[0]; c.hurt(level.damageSources().mobAttack(s2676B), 1f); return true; } /* (a blaze 9 off, its hit on him on his walk to his pile) */
        if (s2676B == null && t[0] - s2676Go < 20 * 20) return true;
        if (s2676B != null && t[0] - s2676Hit < 20) return true;
        String wl = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("blaze.walk_on")) + "|" + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("blaze.high_work_on")); boolean asked = s2676B != null && !wl.equals(s2676Was);
        String how = s2676B == null ? "setup: never on his walk to his pile in 20 s (doing " + c.currentTask + ", steps " + c.skillQueue + ")" : "a blaze's hit on the run to his pile: blaze.walk_on " + (asked ? "asked (" + wl + ")" : "not asked") + "; " + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("fight.pile"));
        if (s2676B != null) s2676B.discard(); s2676B = null; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(96))) it.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(70, 10, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(s2676Hit > 0, how);
        check(!asked, "on the run to his pile, a blaze's hit asked its own rules over the pile's choice: " + how);
        pass(stage, t, how); return true;
    }
    private static int s2645Pos = -1; private static double s2645Top; private static String s2645Changed = "";
    /** Stage 2645 (D2D 12-18, rehearsal s1-ca26 on ca268ceb, wip/reh-s1-ca26.log 02:54:31-34: down his shaft, off the ledge at 578, 67, -241 to 578, 65, -242, the walk's next step, "GoTo 578, 67, -241" still his: "no route to 578, 67, -241: made one (MAY_DIG: 3 digs)", 578, 66, -241 and 578, 67-68, -240 dug to climb back up to it). His walk's steps queued [A on a ledge 2 up and 1 across, B where he stands], no step up between them: A is passed, never dug or pillared back up to. */
    static boolean st2645(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62000, 100, 54200), a = o.offset(0, 2, 1);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s2645Pos = -1; s2645Top = -1000; s2645Changed = ""; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -2, -4), o.offset(4, 8, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {o, o.above(), o.above(2), a, a.above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (his shaft's foot, 3 high, and the ledge 2 up beside it he slid off) */
            for (int k = 3; k <= 8; k++) { level.setBlock(o.above(k), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(a.above(k - 1), Blocks.AIR.defaultBlockState(), 2 | 16); } /* (the shaft on up to the sky) */
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 34)); return true; }
        if (t[0] < 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
        if (t[0] == 30) { c.tasks.add(new com.claudemod.entity.life.Task.GoTo(a, 0.9)); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o, 0.9)); c.tasks.add(new com.claudemod.entity.life.Task.GoTo(o, 0.6)); return true; } /* (as live: the walk's steps, A then B twice) */
        s2645Top = Math.max(s2645Top, c.getY() - o.getY());
        if (t[0] < 30 + 20 * 6) return true;
        StringBuilder ch = new StringBuilder(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -2, -4), o.offset(4, 8, 4))) { boolean open = q.equals(o) || q.equals(o.above()) || q.getX() == o.getX() && q.getZ() == o.getZ() && q.getY() > o.getY() || q.getX() == a.getX() && q.getZ() == a.getZ() && q.getY() >= a.getY(); if (open != level.getBlockState(q).isAir()) ch.append(q.subtract(o).toShortString()).append(open ? " filled; " : " dug; "); }
        String how = "6 s on, highest " + String.format("%.1f", s2645Top) + " over where he stood, " + (ch.length() == 0 ? "no block of the shaft changed" : "changed: " + ch) + ", doing " + c.currentTask + ", queue " + c.tasks.size();
        c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -2, -4), o.offset(4, 8, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(ch.length() == 0 && s2645Top < 1.5, "a step of his walk 2 up that he had fallen past, the next one where he stood: climbed or dug back up to it: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2640 (D2D 12-18, rehearsal s1-d732 on d7328414, wip/reh-s1-d732.log 00:45:49-00:46:07: stepped off at 578, 73, -243 and fell 4 into his own shaft past its mouth; "to 578, 67, -241 (1 blocks off): 3 legs, over the land to his own way down at 578, 74, -243, 3 cells of his trail down to it", the mouth above him, and the walk's made way dug a staircase up to it, 14 cells of hillside; then he leapt back down the same shaft). His own way down: a mouth on the land, a shaft 10 down, a stair on 20 to a spot 30 down; him at the shaft's foot: the way on is his trail from there, never up to its mouth. */
    static boolean st2640(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61200, 100, 53400), me = o.offset(0, -10, 0), to = stage[0] == 2646 ? o.offset(1, -11, 0) : o.offset(20, -30, 0); /* (2646, s1-ca26 02:54:32: the walk to the first cell on past him, 1 off: "to 578, 67, -241 (1 blocks off): 1 legs, on his own way down already at 578, 67, -241", the one leg the walk itself, split again 4 times in 0.15 s as he slid off the ledge) */
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -40, -8), o.offset(30, -1, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(30, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = 0; rows.add(new int[] {-5000 + n++, o.getX(), o.getY(), o.getZ()}); /* (his trail: the mouth on the land) */
            for (int k = 1; k <= 10; k++) { level.setBlock(o.offset(0, -k, 0), Blocks.AIR.defaultBlockState(), 2 | 16); rows.add(new int[] {-5000 + n++, o.getX(), o.getY() - k, o.getZ()}); } /* (his shaft, open to the sky, 10 down) */
            for (int k = 1; k <= 20; k++) { BlockPos q = o.offset(k, -10 - k, 0); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(q.above(), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(q.above(2), Blocks.AIR.defaultBlockState(), 2 | 16); rows.add(new int[] {-5000 + n++, q.getX(), q.getY(), q.getZ()}); } /* (and the stair on from its foot) */
            com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            ClaudeBodyTest.hStart(c, h, level, mock, me); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); return true; }
        if (t[0] < 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); return true; }
        var plan = com.claudemod.entity.nav.Route.expand(c, level, to, 1.0); BlockPos first = null; if (plan != null) for (var x : plan) if (x instanceof com.claudemod.entity.life.Task.GoTo go) { first = go.pos(); break; }
        String how = (plan != null && com.claudemod.entity.nav.Route.walkerTakes(plan) ? "the walker's: " : "") + "at his shaft's foot " + me.toShortString() + ", 10 under its mouth, the way to " + to.toShortString() + ": " + (plan == null ? "no legs" : plan.size() + " step(s), the first leg " + (first == null ? "none" : first.toShortString() + " (" + (first.getY() - me.getY()) + " up)"));
        com.claudemod.entity.nav.Route.forgetTrail(c); c.tasks.clear(); c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -40, -8), o.offset(30, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(plan != null && (first != null || stage[0] == 2646), "setup: no route planned along his trail: " + how);
        if (stage[0] == 2646) { check(com.claudemod.entity.nav.Route.walkerTakes(plan) || !(plan.size() == 1 && to.equals(first)), "a walk 1 off along his own way down routed as one leg, the walk itself: " + how); pass(stage, t, how); return true; }
        check(first.getY() <= me.getY() + 1, "a leg up to his shaft's mouth he has fallen past: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2619S;
    /** Stage 2619 (D2D 12-17, rehearsal s1-171a on 171abadc, wip/reh-s1-171a.log 18:12:20-18:12:53, on the land at night: "fight.flee (Stray (Stray 4 (asked for)), health 15, armor 6): fight ~284 s (3 swings, ~8 HP of hits); run ~79 s (~3 HP getting away (~3 of it arrows on the way out of their sight), then the fight at full health): run". Each hide was seen again 1-2 s after he got there ("the Stray 6 off sees him again at 465, 65, -243 (hide 1 in a row seen again)"), an arrow with it: a stray walks to a target it can't see, its bow drawn, so a hide heals him only for its walk round. Three hides, 9 arrows, 20 -> 0. Here: the same stray 4 off (noAi, on him), a wall beside him that breaks its sight a step away, 15 HP, armor 6, a diamond sword and the live kit (3 diamonds, an iron pick, a bow, one cooked cod), fed, its saturation spent on the run in, at night: the run is priced as the fight it comes back to, and he fights. */
    static boolean st2619(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57600, 80, 49800), me = o.offset(20, 9, 27), sp = o.offset(24, 8, 26); /* (o: s1-171a's cell 445, 58, -262; him on the crafting table he set down at 465, 66, -235 for the sword, the stray 4 east by north, as live: "damage from arrow at 465, 67, -235", "Stray 4 east") */
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2619S != null) s2619S.discard(); s2619S = null; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2619S)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(34, 22, 36))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            level.setBlock(o.offset(20, 8, 27), Blocks.CRAFTING_TABLE.defaultBlockState(), 2 | 16); /* (his table, set down where he stood) */
            for (int y = 0; y < 19; y++) for (int z = 0; z < 35; z++) for (int x = 0; x < 33; x++) { char k = S2619_GROUND.charAt((y * 35 + z) * 33 + x); if (k != '.') level.setBlock(o.offset(x, y, z), (k == 'l' ? Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true) : k == 'w' ? Blocks.OAK_LOG.defaultBlockState() : Blocks.DIRT.defaultBlockState()), 2 | 16); } /* (the live ground round his hides, cell for cell: rehearsal-pristine New World (21), x 445..477, z -262..-228, y 58..76) */
            ClaudeBodyTest.hStart(c, h, level, mock, me); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            c.getInventory().clearContent(); // (armor slots too: before the chestplate goes on)
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); // (armor 6, no shield, as live)
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.COOKED_COD)); c.getInventory().selected = 0; for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.LAPIS_LAZULI, 8), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COBBLESTONE, 25), new ItemStack(Items.COBBLED_DEEPSLATE, 24), new ItemStack(Items.DIRT, 5), new ItemStack(Items.PUFFERFISH), new ItemStack(Items.ROTTEN_FLESH, 9), new ItemStack(Items.SPIDER_EYE)}) c.getInventory().add(it); // (his kit at 18:12:20 as the death kit lists it: his death is priced with what it loses)
            return true; }
        if (t[0] > 10 && t[0] < 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); }
        if (t[0] == 30) { var m = (net.minecraft.world.entity.Mob) net.minecraft.world.entity.EntityType.STRAY.create(level); m.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 90, 0); m.setNoAi(true); m.setPersistenceRequired(); m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); level.addFreshEntity(m); m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); s2619S = m;
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 32) { if (s2619S != null) com.claudemod.entity.life.Perception.noteHeardTest(c, s2619S); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setDeltaMovement(0, c.getDeltaMovement().y, 0); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); return true; } // (held on his spot till the price: at night a hold digs in)
        c.setHealth(15); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0f); int armor = c.getArmorValue(); String said = c.work.fleeOddsForTest(s2619S); double[] arrows = c.work.runArrowsForTest(java.util.List.of(s2619S));
        String how = String.format("a stray 4 off on him on s1-171a's own hill ground (~%.1f HP of arrows on the way out of it), 15 HP, armor 6, a diamond sword and the live kit, night: ", arrows[0]) + said;
        if (s2619S != null) s2619S.discard(); s2619S = null; c.work.forgetFight(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(34, 22, 36))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, me); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level);
        check(said.contains("Stray: fight") && armor == 6, "setup: the stray alone at armor 6 not priced (armor " + armor + "): " + how);
        check(said.startsWith("fight"), "ran from a lone stray 4 off, as if a hide out of its sight heals him for the fight after: " + how);
        pass(stage, t, how); return true;
    }
    private static net.minecraft.world.entity.Mob s2609Z, s2609C; private static int s2609Fled, s2609From;
    /** Stage 2609 (D2D 12-17, rehearsal s1-2812 on 28129b98, wip/reh-s1-2812.log 15:39:44, under the ground at night: "fight.flee (2 on him (Zombie 6 (asked for), Creeper 8 ...), health 20, armor 8, underground): fight ~40 s (6 swings, ~1 HP of hits); run ~284 s: fight", then 0.45 s on "a creeper close while he fights something else: away from the creeper first, the fight waits" and a 2.8 s run, at its end "the fight ... is the better way again" with all three, 20 -> 13). The fight's price had the creeper in it; a rule ran him off it anyway. Here: a zombie on him, fought, a creeper 5.5 off in sight and not lit, 20 HP, armor 8, a diamond sword and the shield: no run off the fight while the creeper's unlit and the fight's price holds. */
    static boolean st2609(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57200, 80, 49400);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); for (var m : new net.minecraft.world.entity.Mob[] {s2609Z, s2609C}) if (m != null) m.discard(); s2609Z = s2609C = null; s2609Fled = -1; s2609From = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48), m -> m != s2609Z && m != s2609C)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -1, -12), o.offset(12, 4, 12))) level.setBlock(q, (q.getY() == o.getY() - 1 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.work.forgetFight();
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); // (armor 8, as live)
            c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.setYRot(-90); c.setYHeadRot(-90); // (facing east: both in sight)
            return true; }
        if (t[0] == 30) {
            s2609Z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); s2609Z.moveTo(o.getX() + 2.5, o.getY(), o.getZ() + 0.5, 90, 0); s2609Z.setNoAi(true); s2609Z.setPersistenceRequired(); level.addFreshEntity(s2609Z); s2609Z.setTarget(c);
            s2609Z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(80); s2609Z.setHealth(80); com.claudemod.entity.life.Perception.noteHeardTest(c, s2609Z); // (a fight that lasts: live it was still on when the creeper came)
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.urgentAttacker = s2609Z.getUUID(); return true; } // (the zombie's hit: he squares up to it)
        if (t[0] == 50) { // a second into the fight, as live (fighting back 15:39:44.165, the creeper rule at .613): the creeper 5.5 off in sight, not lit
            s2609C = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2609C.moveTo(o.getX() + 5.5, o.getY(), o.getZ() + 1.5, 90, 0); s2609C.setNoAi(true); s2609C.setPersistenceRequired(); level.addFreshEntity(s2609C); s2609C.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, s2609C);
            s2609From = t[0]; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2609: the creeper in at {} s of the fight, him doing {}", (t[0] - 30) / 20.0, c.currentTask); return true; }
        if (s2609From < 0) return true;
        if (s2609Fled < 0 && c.currentTask instanceof com.claudemod.entity.life.Task.Flee) s2609Fled = t[0];
        boolean zUp = s2609Z != null && s2609Z.isAlive();
        if (zUp && s2609Fled < 0 && t[0] - s2609From < 20 * 8) return true;
        String how = (t[0] - s2609From) / 20.0 + " s from the creeper coming, the zombie " + (zUp ? "up" : "dead") + ", " + (s2609Fled < 0 ? "no run" : "a run at " + (s2609Fled - s2609From) / 20.0 + " s") + ", doing " + c.currentTask + "; " + com.claudemod.entity.life.MindLog.lastAbout("creeper") + " | " + com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] fight.flee");
        for (var m : new net.minecraft.world.entity.Mob[] {s2609Z, s2609C}) if (m != null) m.discard(); s2609Z = s2609C = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -1, -12), o.offset(12, 4, 12))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2609Fled < 0, "off the fight he chose for a creeper that wasn't lit: " + how);
        check(how.contains("doing Attack") || s2609Fled >= 0 || !zUp, "setup: not in the zombie's fight when the creeper came: " + how);
        pass(stage, t, how); return true;
    }
    /** Stage 2579 (rehearsal s1-8bb4 on 8bb45866 05:27:13-40, the waterfall at 580, 13..20, -241: his way up the fall, then "Place 580, 19, -242", a flat bridge beside the column with only water under his feet and no block round the cell: "couldn't place at 580, 19, -242: nothing to place it against", NO_FACE; D2D 12-17). The planner's flat put took "the block he stands on" as its face, and swimming he stands on nothing. Here: him at the top of a water column walled in glass on three sides, his goal over a 2-wide gap on a stone ledge; every put in his plan has a real face: a solid block beside it in the world, or a put of the plan's own before it. */
    static boolean st2579(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53600, 90, 45600), goal = o.offset(0, 0, 4), lo = o.offset(-4, -12, -4), hi = o.offset(4, 4, 8);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] != 20) return true;
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (int y = -10; y <= 0; y++) { level.setBlock(o.offset(0, y, 0), Blocks.WATER.defaultBlockState(), 2 | 16); for (BlockPos g0 : new BlockPos[] {o.offset(1, y, 0), o.offset(-1, y, 0), o.offset(0, y, -1)}) level.setBlock(g0, Blocks.GLASS.defaultBlockState(), 2 | 16); } // the fall's column: open toward his goal
        level.setBlock(o.offset(0, -11, 0), Blocks.STONE.defaultBlockState(), 2 | 16);
        for (int z = 3; z <= 6; z++) for (int x = -1; x <= 1; x++) level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16); // the ledge, 2 over the gap
        c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
        c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.fallDistance = 0;
        var plan = com.claudemod.entity.nav.ActionPath.plan(c, level, o, goal, 0.5, true, 4000, com.claudemod.entity.nav.ActionPath.Mode.MAY_DIG, null, c.tickCount); // (his plan from where he swims, the same tick: the column's water hasn't spread)
        java.util.Set<BlockPos> put = new java.util.HashSet<>(); String bad = null; int puts = 0;
        if (plan != null) for (var a : plan.acts()) if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Put p) { puts++; boolean face = false;
            for (var d : net.minecraft.core.Direction.values()) { BlockPos n = p.pos().relative(d); if (put.contains(n) || !level.getBlockState(n).getCollisionShape(level, n).isEmpty()) face = true; }
            if (!face && bad == null) bad = p.pos().subtract(o).toShortString(); put.add(p.pos().immutable()); }
        StringBuilder acts = new StringBuilder(); if (plan != null) for (var a : plan.acts()) acts.append(a instanceof com.claudemod.entity.nav.ActionPath.Act.Put p ? "put " + p.pos().subtract(o).toShortString() : a instanceof com.claudemod.entity.nav.ActionPath.Act.Walk w0 ? "walk " + w0.feet().subtract(o).toShortString() : a.getClass().getSimpleName()).append("; ");
        String how = plan == null ? "no way planned (" + com.claudemod.entity.life.MindLog.lastAbout("(ActionPath.plan)") + ")" : puts + " put(s) in " + plan.acts().size() + " acts: " + acts;
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.getInventory().clearContent(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(bad == null, "a put planned from his swim with nothing to set it against, at " + bad + " of the column's top: " + how);
        pass(stage, t, "every put of his plan from the swim against a real face: " + how);
        return true;
    }
}
