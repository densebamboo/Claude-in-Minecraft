package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2398, 2399 (his trip in the Nether; Day to Day 12-15): their own class, ClaudeBodyTest's constant pool is full. */
final class TripStages {
    private TripStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2398: return st2398(stage, t, c, h, level, mock);
            case 2399: return st2399(stage, t, c, h, level, mock);
            case 2460: return st2460(stage, t, c, h, level, mock);
            case 2461: return st2461(stage, t, c, h, level, mock);
            case 2462: return st2462(stage, t, c, h, level, mock);
            case 2463: return st2463(stage, t, c, h, level, mock);
            case 2464: return st2464(stage, t, c, h, level, mock);
            case 2465: return st2465(stage, t, c, h, level, mock);
            case 2466: return st2466(stage, t, c, h, level, mock);
            case 2467: return st2467(stage, t, c, h, level, mock);
            case 2468: return st2468(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }
    /** A closed stone box in the Nether (no lava or mob in from outside), floor at o.y - 1. */
    static void netherBox(ServerLevel nl, BlockPos o, int x0, int x1, int z0, int z1) {
        for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) for (int y = -1; y <= 3; y++) {
            boolean shell = y == -1 || y == 3 || x < x0 || x > x1 || z < z0 || z > z1;
            nl.setBlock(o.offset(x, y, z), shell ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); }
    }
    static void home(ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent();
        BlockPos back = h.absolutePos(new BlockPos(2, 2, 2)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0, 0); com.claudemod.entity.life.Watchdog.teleported(c);
    }

    /** Stage 2398 (Day to Day 12-15: cb35f825's re-aim and leg timing sat below ClaudeLife.tick's Nether branch, which returns first, so neither ran in the Nether, where World 21's two piles are; 2393-2397 all ran with him in the overworld): stage 2397 in the Nether. Two piles of his down a Nether corridor, 60 either side, A's items 40 s from their end, B's 300 s; his run starts for A, then he's held where he stands: the run re-aimed for B before A's clock is out, with B sure. Then let go: he walks to B, that leg timed against its estimate, B picked up, and no next stop (A's gone). */
    private static boolean st2398(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3000, 100, 3000), a = o.offset(60, 0, 0), b = o.offset(-60, 0, 0); // (60 either side: priced exactly, a pile 20 off is unmakeable only in its last 2 s, inside the 5 s between re-aims)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.nextPlanTick = c.tickCount + 20 * 900; c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s98Aim = -1; s98Free = -1; s98First = ""; s98Why = ""; s98Legs = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -5; cx <= 5; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0)); // (renewed: both piles loaded and ticking, as by him live)
        if (t[0] == 40) { netherBox(nl, o, -64, 64, -2, 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); // (his kit: an empty pack prices Nether ground at 4.7 s a block)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(p.equals(a) ? 32767 : 10); it.lifespan = p.equals(a) ? 800 : 6000; nl.addFreshEntity(it); }
            try { var kd = com.claudemod.entity.life.DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); kd.setAccessible(true);
                com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance("the_nether", a, 1L, "diamond_chestplate, diamond_helmet, diamond_sword", "pending", 0)); com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance("the_nether", b, 2L, "diamond_leggings, diamond_boots, diamond_pickaxe", "pending", 0)); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); } }
        if (t[0] < 60) return true; // (2 s for the far chunks to load and tick)
        if (s98Free < 0) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } } // (held where he stands: the fight on the way; pinned, or his own-stuff pickup walks him to A)
        if (t[0] == 60) { var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, nl); s98First = d0 == null ? "none" : d0.at.toShortString(); s98Legs = legs(c);
            c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1); s98T0 = t[0]; }
        var aIt = nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(a).inflate(3)); int aLeft = aIt.isEmpty() ? 0 : com.claudemod.entity.life.Clocks.left(aIt.get(0));
        var cur = com.claudemod.entity.life.TripPlan.current(c);
        boolean onB = cur != null && !cur.order().isEmpty() && b.equals(cur.order().get(0).at());
        if (s98Aim < 0 && onB && t[0] > 61) { s98Aim = t[0]; s98ALeft = aLeft; s98Free = t[0]; for (var it : aIt) it.setPickUpDelay(0); /* (let go: A's things his to take again, as live) */ s98Why = String.format("in %s: re-aimed %.1f s into the hold, A's clock %.1f s left; plan %s", c.level().dimension().location().getPath(), (t[0] - s98T0) / 20.0, aLeft / 20.0, cur.table().replace('\n', '|')); }
        boolean got = c.getInventory().countItem(Items.DIAMOND_LEGGINGS) > 0 || c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS);
        var bD = com.claudemod.entity.life.DeathLog.of(c).stream().filter(d -> d.at.equals(b)).findFirst().orElse(null);
        int legsNow = legs(c);
        boolean done = s98Free > 0 && got && legsNow > s98Legs && (bD == null || !bD.pending()) && com.claudemod.entity.life.DeathLog.next(c, "the_nether") == null;
        if (done || s98Aim < 0 && t[0] > s98T0 + 20 * 60 || s98Free > 0 && t[0] > s98Free + 20 * 60) {
            String why = "first " + s98First + " (A " + a.toShortString() + ", B " + b.toShortString() + "); " + (s98Aim > 0 ? s98Why : "never re-aimed in 60 s, in " + c.level().dimension().location().getPath())
                + (s98Free > 0 ? String.format("; let go: A taken %s, B picked up %s in %.1f s, legs timed %d -> %d, B %s, next %s, at %s", c.getInventory().countItem(Items.DIAMOND_CHESTPLATE) > 0 || c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), got, (t[0] - s98Free) / 20.0, s98Legs, legsNow, bD == null ? "off his list" : bD.status, java.util.Optional.ofNullable(com.claudemod.entity.life.DeathLog.next(c, "the_nether")).map(d -> d.at.toShortString()).orElse("none"), c.blockPosition().toShortString()) : "");
            boolean inNether = c.level() == nl;
            home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(80))) it.discard();
            check(inNether, "he wasn't in the Nether for it: " + why);
            check(s98First.equals(a.toShortString()), "his first wasn't the urgent pile A: " + why);
            check(s98Aim > 0 && s98Why.contains("100% chance"), "held on the way to A in the Nether, the run never turned for B while B was sure: " + why);
            check(s98ALeft > 0, "turned for B only once A's pile was gone, not when it could no longer be made: " + why);
            check(done, "let go for B in the Nether: not picked up, its leg not timed, or a next stop still chosen in 60 s: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static int s98Aim = -1, s98Free = -1, s98T0, s98ALeft, s98Legs = -1; private static String s98First = "", s98Why = "";
    /** Legs of his measured so far over Nether ground (TripPlan's calibration count). */
    private static int legs(ClaudeEntity c) {
        try { var m = com.claudemod.entity.life.TripPlan.class.getDeclaredMethod("measuredLegs", ClaudeEntity.class, String.class); m.setAccessible(true); return (int) m.invoke(null, c, "ground.the_nether"); } catch (ReflectiveOperationException e) { return -1; }
    }

    /** Stage 2399 (Day to Day 12-15: pickWatch sat below ClaudeLife.tick's Nether branch too, so it never ran in the Nether, where World 21's diamond pick wore out, 13:49 12-14; stage 2389 ran in the overworld): in the Nether, a stone pick with 20 uses left, 3 cobblestone, 2 sticks and a table on him: the next pick made before it breaks. */
    private static boolean st2399(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3200, 100, 3300);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); s99T0 = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.getFoodData().setFoodLevel(20);
        if (t[0] == 5 || t[0] % 100 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 20) { netherBox(nl, o, -8, 8, -8, 8);
            c.getInventory().clearContent(); ItemStack p = new ItemStack(Items.STONE_PICKAXE); p.setDamageValue(p.getMaxDamage() - 20); c.getInventory().add(p); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getInventory().add(new ItemStack(Items.COBBLESTONE, 3)); c.getInventory().add(new ItemStack(Items.STICK, 2)); c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE));
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; s99T0 = t[0];
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard(); }
        if (s99T0 < 0) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; return true; }
        boolean got = false; for (int i = 0; i < c.inventory.items.getContainerSize(); i++) { ItemStack s = c.inventory.items.getItem(i); if (s.is(Items.STONE_PICKAXE) && s.getDamageValue() == 0) got = true; }
        String why = "in " + c.level().dimension().location().getPath() + ": " + (t[0] - s99T0) / 20 + " s, a new stone pick " + got + ", queue " + c.skillQueue + ", now " + c.currentTask + ", last " + c.lastSkillLine;
        if (got || t[0] - s99T0 > 20 * 45) { boolean inNether = c.level() == nl; home(c, h, level);
            check(inNether, "he wasn't in the Nether for it: " + why);
            check(got, "in the Nether, a pick with 20 uses left and the makings on him: no new pick in 45 s: " + why);
            pass(stage, t, why); }
        return true;
    }
    private static int s99T0 = -1;

    /** An open strip of stone in the test arena, {@code x0..x1} along x, 5 wide, 3 high. */
    static void strip(ServerLevel level, BlockPos o, int x0, int x1) {
        for (int x = x0; x <= x1; x++) for (int z = -2; z <= 2; z++) { level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 2; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
    }
    static void deaths(ClaudeEntity c, String dim, BlockPos... at) {
        try { var kd = com.claudemod.entity.life.DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); kd.setAccessible(true);
            long k = 1; for (BlockPos p : at) com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance(dim, p, k++, "diamond_chestplate, diamond_leggings, diamond_helmet, diamond_boots", "pending", 0)); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
    }
    static boolean has(ClaudeEntity c, net.minecraft.world.item.Item it) { if (c.getInventory().countItem(it) > 0) return true; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (c.getItemBySlot(sl).is(it)) return true; return false; }

    /** Stage 2460 (Day to Day 12-15: a flat 5 s margin left a pile 2 off with 4 s on it out as "no chance": he could turn his back on diamond armor at his feet): his diamond chestplate 3 off with 4 s on its clock, his leggings 20 off the other way with 300 s. The plan takes the chestplate first, a sure thing, and he has both. */
    private static boolean st2460(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), a = o.offset(3, 0, 0), b = o.offset(-20, 0, 0); // (3 off: at 2 his pickup reach could take it in the hold, before the plan)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s60First = ""; s60T0 = -1; s60A = -1; s60B = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { strip(level, o, -24, 6); level.setDayTime(6000);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = p.equals(a) ? 20 + 80 : 6000; level.addFreshEntity(it); } // (A: 4 s left at the plan, 20 ticks from now)
            deaths(c, "overworld", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; } // (held till the plan)
        if (t[0] == 60) { var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, level); var p = com.claudemod.entity.life.TripPlan.current(c);
            s60First = d0 == null ? "none" : d0.at.toShortString(); s60Chance = p == null || p.chance().length == 0 ? 0 : p.chance()[0]; s60Table = p == null ? "no plan" : p.table().replace('\n', '|');
            c.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s60T0 = t[0]; }
        if (s60A < 0 && has(c, Items.DIAMOND_CHESTPLATE)) s60A = t[0]; if (s60B < 0 && has(c, Items.DIAMOND_LEGGINGS)) s60B = t[0];
        if (s60A > 0 && s60B > 0 || t[0] > s60T0 + 20 * 40) {
            String why = String.format("first %s (A %s, B %s), its chance %.0f%%; chestplate %s, leggings %s; plan %s", s60First, a.toShortString(), b.toShortString(), 100 * s60Chance, s60A > 0 ? String.format("taken at %.1f s", (s60A - s60T0) / 20.0) : "lost", s60B > 0 ? String.format("taken at %.1f s", (s60B - s60T0) / 20.0) : "not taken", s60Table);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) it.discard();
            check(s60First.equals(a.toShortString()) && s60Chance >= 0.9, "his chestplate 2 off with 4 s on it not his sure first stop: " + why);
            check(s60A > 0, "his chestplate at his feet lost: " + why);
            check(s60B > 0, "his leggings not taken in 40 s: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    /** Stage 2461 (Day to Day 12-15: Nether ground priced ~4x too slow where he has seen it open; 2398's leg down an open corridor priced 18 s, walked in 4.0): a Nether corridor he has looked down, his piles 30 off either way: the plan's first leg priced by his own route over what he sees, within half of what it takes him. */
    private static boolean st2461(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3400, 100, 3400), a = o.offset(30, 0, 0), b = o.offset(-30, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s61T0 = -1; s61At = -1; s61Est = ""; s61Go = null; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -3; cx <= 3; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { netherBox(nl, o, -34, 34, -2, 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it); }
            deaths(c, "the_nether", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); if (t[0] == 55) { c.setYRot(-90f); com.claudemod.entity.life.FarSight.lookAllRound(c, nl); } return true; } // (held; a look round down the corridor as he arrives)
        if (t[0] == 60) { com.claudemod.entity.life.TripPlan.firstPile(c, nl); var p = com.claudemod.entity.life.TripPlan.current(c);
            if (p != null && !p.order().isEmpty()) { var l = p.legs().get(0); s61Go = p.order().get(0).at(); s61S = l.s(); s61Lo = l.lo(); s61Hi = l.hi(); s61Est = p.table().replace('\n', '|'); }
            c.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s61T0 = t[0]; }
        if (s61Go != null && s61At < 0 && c.level() == nl && c.position().distanceToSqr(s61Go.getX() + 0.5, s61Go.getY(), s61Go.getZ() + 0.5) <= 2.5 * 2.5) s61At = t[0];
        if (s61At > 0 || t[0] > s61T0 + 20 * 60) {
            double took = s61At > 0 ? (s61At - s61T0) / 20.0 : -1;
            String why = String.format("first leg to %s priced %.1f s [%.1f-%.1f], took %s; plan %s", s61Go == null ? "-" : s61Go.toShortString(), s61S, s61Lo, s61Hi, took < 0 ? "not there in 60 s" : String.format("%.1f s (%+.0f%%)", took, 100 * (s61S - took) / took), s61Est);
            boolean inNether = c.level() == nl; home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(80))) it.discard();
            check(inNether && took > 0, "his first pile down the corridor not reached in 60 s: " + why);
            check(Math.abs(s61S - took) <= 0.5 * took && took >= s61Lo && took <= s61Hi, "the leg down an open corridor he has seen priced off what he took (over half out, or outside its own range): " + why);
            pass(stage, t, why);
        }
        return true;
    }
    /** Stage 2462 (Day to Day 12-15: the idle pickup's sweep went nearest first, 20 the other way, for a pile his run's plan had dropped): his chestplate 12 off with 300 s on it, his leggings 22 the other way with 11 s. The plan: the leggings first. His sweep of his own things goes in the plan's order, and the leggings are his. */
    private static boolean st2462(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), a = o.offset(12, 0, 0), b = o.offset(-22, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s62GoAt = null; s62T0 = -1; s62A = -1; s62B = -1; s62Go = ""; s62First = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { strip(level, o, -26, 16); level.setDayTime(6000);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = p.equals(a) ? 6000 : 20 + 220; level.addFreshEntity(it); } // (B: 11 s left at the plan)
            deaths(c, "overworld", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
        if (t[0] == 60) { var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, level); s62First = d0 == null ? "none" : d0.at.toShortString(); var p = com.claudemod.entity.life.TripPlan.current(c); s62Table = p == null ? "no plan" : p.table().replace('\n', '|');
            com.claudemod.director.ClaudeLife.ownAgain(c, level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(30))); // (his own, as DeathLog.tick marks them a few seconds in)
            try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("fetchOwnDrops", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); m.invoke(null, c, level); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
            for (var q : c.tasks) if (q instanceof com.claudemod.entity.life.Task.GoTo go) { s62Go = go.pos().toShortString(); s62GoAt = go.pos(); break; }
            s62T0 = t[0]; }
        if (s62A < 0 && has(c, Items.DIAMOND_CHESTPLATE)) s62A = t[0]; if (s62B < 0 && has(c, Items.DIAMOND_LEGGINGS)) s62B = t[0];
        boolean bGone = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(b).inflate(3), i -> i.getItem().is(Items.DIAMOND_LEGGINGS)).isEmpty();
        if (s62A > 0 && s62B > 0 || bGone && s62B < 0 || t[0] > s62T0 + 20 * 40) {
            String why = String.format("plan's first %s (A %s, B %s); the sweep's first walk to %s; leggings %s, chestplate %s; plan %s", s62First, a.toShortString(), b.toShortString(), s62Go.isEmpty() ? "none" : s62Go, s62B > 0 ? String.format("taken at %.1f s", (s62B - s62T0) / 20.0) : "lost", s62A > 0 ? String.format("taken at %.1f s", (s62A - s62T0) / 20.0) : "not taken", s62Table);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) it.discard();
            check(s62First.equals(b.toShortString()), "setup: the plan didn't put the leggings with 11 s first: " + why);
            check(s62GoAt != null && s62GoAt.distSqr(b) <= 2 * 2, "his sweep's first walk not to the plan's first pile: " + why);
            check(s62B > 0, "the leggings lost to the sweep's order: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static BlockPos s62GoAt; private static String s62First = "", s62Go = "", s62Table = ""; private static int s62T0 = -1, s62A = -1, s62B = -1;

    /** Stage 2463 (Day to Day 12-15: in the Nether with a pick and cobble but no wood, recover_drops asked for a stone sword it couldn't make, round and round, and never went): his pile 20 off down a Nether corridor, no sword, no stick or wood on him: he decides once and goes as he is, and has it. */
    private static boolean st2463(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3600, 100, 3600), a = o.offset(20, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s63T0 = -1; s63A = -1; s63Sword = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { netherBox(nl, o, -4, 24, -2, 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); // (no sword, no stick, no wood)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
            var it = new net.minecraft.world.entity.item.ItemEntity(nl, a.getX() + 0.5, a.getY(), a.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it);
            deaths(c, "the_nether", a); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
        if (t[0] == 60) { c.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s63T0 = t[0]; }
        if (s63A < 0 && has(c, Items.DIAMOND_CHESTPLATE)) s63A = t[0];
        if (s63T0 > 0 && s63Sword.isEmpty()) { var q = c.skillQueue.stream().filter(s -> s.target().equals("stone_sword") || s.target().equals("logs")).findFirst().orElse(null); if (q != null) s63Sword = q.skill() + " " + q.target() + " queued at " + (t[0] - s63T0) / 20 + " s"; else if (c.lastSkillLine != null && c.lastSkillLine.contains("stone sword")) s63Sword = "\"" + c.lastSkillLine + "\""; }
        if (s63A > 0 && t[0] > s63A + 20 * 10 || t[0] > s63T0 + 20 * 40) { // (10 s on after the pickup: what he queues after it counts too)
            String why = String.format("in %s: the chestplate %s; a sword he can't make: %s; queue %s, last %s", c.level().dimension().location().getPath(), s63A > 0 ? String.format("taken at %.1f s", (s63A - s63T0) / 20.0) : "not taken in 40 s", s63Sword.isEmpty() ? "never asked for" : s63Sword, c.skillQueue, c.lastSkillLine);
            boolean inNether = c.level() == nl; home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(60))) it.discard();
            check(inNether && s63A > 0, "no sword and no wood in the Nether: his pile 20 off not taken in 40 s: " + why);
            check(s63Sword.isEmpty(), "no wood in the Nether: a stone sword or a log run asked for all the same: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    /** Stage 2464 (Day to Day 12-15: "after the last pile there's no leg home"): two piles of his 20 off either way, the same worth and clocks, his storage chest 40 off east. The run ends at his chest, so it ends with the pile nearer home: west first, then east, and the plan shows the leg home. */
    private static boolean st2464(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), a = o.offset(20, 0, 0), b = o.offset(-20, 0, 0), chest = o.offset(40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 3; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { strip(level, o, -24, 44); level.setDayTime(6000); level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.storageChests.clear(); c.storageChests.add(chest);
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); it.setPickUpDelay(32767); it.lifespan = 6000; level.addFreshEntity(it); }
            deaths(c, "overworld", a, b); }
        if (t[0] < 40) return true;
        c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); // (held at the middle: the two piles alike from him)
        if (t[0] < 60) return true;
        var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, level); var p = com.claudemod.entity.life.TripPlan.current(c);
        String order = p == null ? "none" : String.join(", ", p.order().stream().map(s -> s.at().toShortString()).toList()), table = p == null ? "no plan" : p.table().replace('\n', '|');
        String why = String.format("first %s (east %s, west %s, his chest %s east); order %s; plan %s", d0 == null ? "none" : d0.at.toShortString(), a.toShortString(), b.toShortString(), chest.toShortString(), order, table);
        c.storageChests.clear(); com.claudemod.entity.life.DeathLog.reset(c); level.setBlock(chest, Blocks.AIR.defaultBlockState(), 2);
        for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) it.discard();
        check(d0 != null && d0.at.equals(b), "the run doesn't end with the pile nearer his chest (west first, then east): " + why);
        check(table.contains("then the spare set") && table.contains("his storage"), "the plan's end isn't the spare set banked in his storage: " + why);
        pass(stage, t, why);
        return true;
    }
    /** Stage 2465 (Day to Day 12-15: the plan's end and stash.spare (8b51d48a) must agree: in the Nether stash.spare banks the second set in a chest by his portal, so the plan mustn't price a walk home for it): two full diamond sets of his 20 and 40 off down a Nether corridor, his portal 40 off the other way, a chest on him, blaze_rods next. The plan ends with the set in a chest by his portal; he takes both piles, leaves the second set in a chest by his portal, and goes on to the blazes. */
    private static boolean st2465(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3800, 100, 3800), a = o.offset(20, 0, 0), b = o.offset(40, 0, 0), po = o.offset(-40, 0, 2);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); s65T0 = -1; s65Plan = ""; s65Both = -1; s65Stash = -1; s65Blaze = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -4; cx <= 4; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { for (int x = -47; x <= 47; x++) for (int z = -5; z <= 5; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), Math.abs(x) == 47 || Math.abs(z) == 5 || y < 0 || y == 6 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); // (a netherrack hall 9 wide, 6 high, as Nether ground is: his stash chest goes in its wall, as at 2170)
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 8), new ItemStack(Items.CHEST)}) c.getInventory().add(x);
            for (int dx = -1; dx <= 2; dx++) for (int dy = -1; dy <= 3; dy++) { boolean in = dx >= 0 && dx <= 1 && dy >= 0 && dy <= 2; nl.setBlock(po.offset(dx, dy, 0), in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            com.claudemod.entity.life.PortalMap.note(c, "the_nether", po, "him", "lit"); // (his portal's Nether side, framed and lit, 40 off the other way by the wall)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) for (var it0 : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(it0)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it); }
            deaths(c, "the_nether", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
        if (t[0] == 60) { com.claudemod.entity.life.TripPlan.firstPile(c, nl); var p = com.claudemod.entity.life.TripPlan.current(c); s65Plan = p == null ? "no plan" : p.table().replace('\n', '|');
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "", 6)); s65T0 = t[0]; }
        int helmets = c.getInventory().countItem(Items.DIAMOND_HELMET) + (c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET) ? 1 : 0);
        if (s65Both < 0 && helmets >= 2) s65Both = t[0];
        BlockPos box = null; for (BlockPos q : BlockPos.betweenClosed(po.offset(-8, -1, -8), po.offset(8, 4, 4))) if (nl.getBlockState(q).is(Blocks.CHEST) && nl.getBlockEntity(q) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity ch) { for (int i = 0; i < ch.getContainerSize(); i++) if (ch.getItem(i).is(Items.DIAMOND_HELMET) || ch.getItem(i).is(Items.DIAMOND_CHESTPLATE)) { box = q.immutable(); break; } }
        if (s65Stash < 0 && box != null) { s65Stash = t[0]; s65Box = box; }
        if (s65Blaze < 0 && s65Stash > 0 && c.lastStep != null && c.lastStep.skill().equals("blaze_rods") && c.skillQueue.stream().noneMatch(q -> q.skill().equals("store"))) s65Blaze = t[0];
        if (s65Blaze > 0 || t[0] > s65T0 + 20 * 120) {
            String why = String.format("plan %s; both sets on him %s; the second set in a chest by his portal %s; on to the blazes %s; last %s", s65Plan, s65Both > 0 ? String.format("at %.1f s", (s65Both - s65T0) / 20.0) : "never", s65Stash > 0 ? String.format("at %s, %.1f s", s65Box.toShortString(), (s65Stash - s65T0) / 20.0) : "never", s65Blaze > 0 ? String.format("at %.1f s", (s65Blaze - s65T0) / 20.0) : "never", c.lastSkillLine);
            boolean inNether = c.level() == nl; home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.storageChests.removeIf(q -> q.distSqr(po) <= 10 * 10); c.myStations.removeIf(q -> q.distSqr(po) <= 10 * 10);
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(80))) it.discard();
            check(s65Plan.contains("then the spare set") && s65Plan.contains("a chest by his portal"), "the plan's end isn't the second set into a chest by his portal (what stash.spare does in the Nether): " + why);
            check(inNether && s65Both > 0, "both sets not on him: " + why);
            check(s65Stash > 0, "the second set not left in a chest by his portal: " + why);
            check(s65Blaze > 0, "not on to the blazes after the stash: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static int s65T0 = -1, s65Both = -1, s65Stash = -1, s65Blaze = -1; private static String s65Plan = ""; private static BlockPos s65Box;
    /** Stage 2466 (Day to Day 12-15, rods and pearls: which forest, the way back to his portal counted, by his own legs): in a Nether hall, his portal 80 west, a warped forest 55 east and another 65 west, the pearls his last errand before home. The west forest, by his way there and the way home from it; the straight line x the dig estimate, the nearest, took the east one. */
    private static boolean st2466(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1) { s66O = null; for (BlockPos q : new BlockPos[] {new BlockPos(4200, 100, 4200), new BlockPos(-4300, 100, 4300), new BlockPos(4300, 100, -4300), new BlockPos(-4300, 100, -4300), new BlockPos(7000, 100, 0), new BlockPos(0, 100, 7000)}) if (s66O == null && !nl.getBiome(q).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST)) s66O = q; if (s66O == null) s66O = new BlockPos(4200, 100, 4200); } // (out of any warped forest: the forest he'd be in is a patrol of its own)
        BlockPos o = s66O, east = o.offset(55, 0, 0), west = o.offset(-65, 0, 0), po = o.offset(-80, 0, 2);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -6; cx <= 4; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { for (int x = -85; x <= 61; x++) for (int z = -5; z <= 5; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), x == -85 || x == 61 || Math.abs(z) == 5 || y < 0 || y == 6 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (int dx = -1; dx <= 2; dx++) for (int dy = -1; dy <= 3; dy++) { boolean in = dx >= 0 && dx <= 1 && dy >= 0 && dy <= 2; nl.setBlock(po.offset(dx, dy, 0), in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 8)}) c.getInventory().add(x);
            for (var a0 : new net.minecraft.world.item.Item[] {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS}) c.setItemSlot(((net.minecraft.world.item.ArmorItem) a0).getEquipmentSlot(), new ItemStack(a0)); // (his iron on: the hunt's fight as he'd go into it)
            com.claudemod.entity.life.PortalMap.note(c, "the_nether", po, "him", "lit");
            for (BlockPos f : new BlockPos[] {east, west}) for (int dz = -3; dz <= 3; dz += 3) com.claudemod.entity.life.Atlas.note(c, nl, "warped_forest", f.offset(0, 0, dz)); // (each forest a few spots of his atlas)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(100))) m.discard(); }
        if (t[0] < 40) return true;
        c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
        if (t[0] < 60) return true;
        if (t[0] == 60) { c.setYRot(90f); com.claudemod.entity.life.FarSight.lookAllRound(c, nl); }
        if (t[0] < 70) return true;
        String biome = nl.getBiome(o).unwrapKey().map(k -> k.location().getPath()).orElse("");
        var nx = com.claudemod.entity.life.HuntPatrol.decide(c, nl, true);
        String why = "biome here " + biome + "; next " + (nx == null ? "none" : nx.kind() + " " + (nx.to() == null ? "" : nx.to().toShortString()) + " (" + nx.why() + ")") + " (east " + east.toShortString() + ", west " + west.toShortString() + ", his portal " + po.toShortString() + "); last decision " + c.lastSkillLine;
        boolean inNether = c.level() == nl; home(c, h, level); com.claudemod.entity.life.PortalMap.net(c).portals.clear();
        check(inNether && !biome.equals("warped_forest"), "setup: not in the Nether hall, or the hall stands in a warped forest (its own patrol): " + why);
        check(nx != null && "go".equals(nx.kind()) && nx.to() != null && nx.to().distSqr(west) <= 4 * 4, "the pearls not taken at the forest by his portal (his legs there, the way home from it): " + why);
        pass(stage, t, why);
        return true;
    }
    /** Stage 2467 (Day to Day 12-15, rods and pearls: which fortress, by his own legs and the way on): in a Nether hall, two blaze spawners he knows, 40 east and 44 west, his warped forest 64 west and his portal 74 west, the pearls after the rods. The rods at the west spawner, on his way to the forest; the nearest by the straight line was the east one. */
    private static boolean st2467(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1) { s66O = null; for (BlockPos q : new BlockPos[] {new BlockPos(-4300, 100, 4300), new BlockPos(4300, 100, -4300), new BlockPos(-4300, 100, -4300), new BlockPos(7000, 100, 0), new BlockPos(0, 100, 7000), new BlockPos(4200, 100, 4200)}) if (s66O == null && !nl.getBiome(q).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST)) s66O = q; if (s66O == null) s66O = new BlockPos(-4300, 100, 4300); }
        BlockPos o = s66O.offset(0, 0, 40), s1 = o.offset(40, 0, 0), s2 = o.offset(-44, 0, 0), forest = o.offset(-64, 0, 0), po = o.offset(-74, 0, 2); // (both within the 48 his spawner pocket looks)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); s67Line = ""; s67Go = null; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -6; cx <= 4; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { for (int x = -85; x <= 46; x++) for (int z = -5; z <= 5; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), x == -85 || x == 46 || Math.abs(z) == 5 || y < 0 || y == 6 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (int dx = -1; dx <= 2; dx++) for (int dy = -1; dy <= 3; dy++) { boolean in = dx >= 0 && dx <= 1 && dy >= 0 && dy <= 2; nl.setBlock(po.offset(dx, dy, 0), in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            for (BlockPos s : new BlockPos[] {s1, s2}) nl.setBlock(s.above(4), Blocks.SPAWNER.defaultBlockState(), 2); // (up by the hall's roof: a spawner of no mob, his to find)
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (var a0 : new net.minecraft.world.item.Item[] {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS}) c.setItemSlot(((net.minecraft.world.item.ArmorItem) a0).getEquipmentSlot(), new ItemStack(a0)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 64)}) c.getInventory().add(x);
            com.claudemod.entity.life.PortalMap.note(c, "the_nether", po, "him", "lit");
            for (BlockPos s : new BlockPos[] {s1, s2}) com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", s.above(4));
            for (int dz = -3; dz <= 3; dz += 3) com.claudemod.entity.life.Atlas.note(c, nl, "warped_forest", forest.offset(0, 0, dz));
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(100))) m.discard(); }
        if (t[0] < 40) return true;
        if (t[0] < 70) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); if (t[0] == 60) com.claudemod.entity.life.FarSight.lookAllRound(c, nl); return true; }
        if (t[0] == 70) { c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("ender_pearls", "", 12));
            s67Line = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "blaze_rods", "", 6);
            for (var q : c.tasks) if (q instanceof com.claudemod.entity.life.Task.GoTo go) { s67Go = go.pos(); break; } }
        if (t[0] < 72) return true;
        String why = "\"" + s67Line + "\"; its first walk to " + (s67Go == null ? "none" : s67Go.toShortString()) + " (east spawner " + s1.above(4).toShortString() + ", west " + s2.above(4).toShortString() + ", his forest " + forest.toShortString() + ", his portal " + po.toShortString() + ")";
        boolean inNether = c.level() == nl; home(c, h, level); com.claudemod.entity.life.PortalMap.net(c).portals.clear();
        check(inNether && s67Line != null && s67Line.contains("spawner at"), "setup: the rods' step didn't go for a spawner he knows: " + why);
        check(s67Line.contains(s2.above(4).toShortString()), "the rods not at the spawner on his way to the forest (his legs there, the way on from it): " + why);
        pass(stage, t, why);
        return true;
    }
    private static String s67Line = ""; private static BlockPos s67Go;
    private static BlockPos s66O; private static int s63T0 = -1, s63A = -1; private static String s63Sword = "";
    private static BlockPos s61Go; private static double s61S, s61Lo, s61Hi; private static int s61T0 = -1, s61At = -1; private static String s61Est = "";
    private static String s60First = "", s60Table = ""; private static double s60Chance; private static int s60T0 = -1, s60A = -1, s60B = -1;
    /** Stage 2468 (Day to Day 12-16, rehearsal wip/reh-trace-1.log 01:11-01:18: his plan went "B, C" / "C, B" every 5-10 s in a cave, both piles in the Nether. Leg 1, the way out of the cave, was a shaft up (191-237 s) or the rock (566-661 s) by where in the cave he stood; and each pile's chance was read off the whole way's spread, though its clock starts only once he's in the Nether by it: at 01:16:31 C's 9% short lay all before its clock started, B's 62% short as the second stop all in leg 1): a wide cave 66 under the land, his portal 194 east on it, two piles of his in the Nether 30 and 45 off its other side, A's clock 115 s, B's 295 s. Planned by the cave's wall and from its middle: both piles sure each time (each a walk of well under a minute once its clock starts), and the same order. */
    private static boolean st2468(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59612, 1, 53612), to = new BlockPos(o.getX() + 194, 68, o.getZ()), np = new BlockPos(to.getX() / 8, 60, to.getZ() / 8), a = np.offset(30, 0, 0), b = np.offset(30, 0, 33); int top = 67;
        BlockPos[] spot = {o.offset(12, 0, 0), o}; // (2 off the east wall; the middle, 14 from every wall)
        if (t[0] == 1 || t[0] % 10 == 0) for (int x = -32; x <= 64; x += 48) { BlockPos q = o.offset(x, 0, 0); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 4, q); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); s68.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 20, o.getY() - 4, o.getZ() - 20), new BlockPos(o.getX() + 20, top, o.getZ() + 20))) level.setBlock(q, (q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : q.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 3, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the cave: 29 across, 4 high)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            return true;
        }
        if (t[0] < 40) return true;
        if (t[0] == 40) { c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 8), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.PortalMap.note(c, "overworld", to, "him", "lit"); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, np, "him", "lit");
            try { var kd = com.claudemod.entity.life.DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); kd.setAccessible(true);
                com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance("the_nether", a, 1L, "diamond_sword, diamond_pickaxe, diamond_boots", "pending", 3600)); // (115 s left on file: 6000 - 3600 - a step of 100)
                com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance("the_nether", b, 2L, "diamond_helmet, diamond_chestplate, diamond_leggings, diamond_boots", "pending", 0)); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); } }
        int k = t[0] < 80 ? 0 : 1; BlockPos at = spot[k];
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5) > 0.25) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } // (held where he stands)
        if (t[0] == 70 || t[0] == 110) { var w = com.claudemod.entity.nav.WaysOut.quickest(c, to); var p = com.claudemod.entity.life.TripPlan.best(c, level, "overworld", c.blockPosition(), com.claudemod.entity.life.TripPlan.piles(c, level));
            double least = 1; for (double ch : p.chance()) least = Math.min(least, ch);
            s68.add(new Object[] {String.join(", ", p.order().stream().map(com.claudemod.entity.life.TripPlan.Stop::name).toList()), least, w == null ? "none" : w.opt().name() + " ~" + Math.round(w.timeS()) + " s", p.table().replace('\n', '|')}); }
        if (t[0] < 110) return true;
        StringBuilder why = new StringBuilder(); for (int i = 0; i < s68.size(); i++) { Object[] r = s68.get(i); why.append(String.format("%s: order %s, the least chance %.2f, way out %s; plan %s. ", i == 0 ? "by the wall" : "in the middle", r[0], (double) r[1], r[2], r[3])); }
        home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear();
        check(s68.size() == 2, "not planned at both spots: " + why);
        if (s68.size() == 2) { check((double) s68.get(0)[1] >= 0.95 && (double) s68.get(1)[1] >= 0.95, "a pile short of sure, its clock starting only in the Nether by it: " + why); check(s68.get(0)[0].equals(s68.get(1)[0]), "the order turned with where in the cave he stood: " + why); }
        pass(stage, t, why.toString());
        return true;
    }
    private static final java.util.List<Object[]> s68 = new java.util.ArrayList<>();
}
