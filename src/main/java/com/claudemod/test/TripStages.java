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
            case 2468: return st2468(stage, t, c, h, level, mock);
            case 2469: return st2469(stage, t, c, h, level, mock);
            case 2470: return st2470(stage, t, c, h, level, mock, false, false);
            case 2471: return st2470(stage, t, c, h, level, mock, true, false);
            case 2561: return st2470(stage, t, c, h, level, mock, true, true);
            case 2562: return st2562(stage, t, c, h, level, mock);
            case 2563: return st2563(stage, t, c, h, level, mock);
            case 2474: return st2474(stage, t, c, h, level, mock);
            case 2560: return st2560(stage, t, c, h, level, mock);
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 900; c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s98Aim = -1; s98Free = -1; s98First = ""; s98Why = ""; s98Legs = -1; }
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); s99T0 = -1; }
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s60First = ""; s60T0 = -1; s60A = -1; s60B = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { strip(level, o, -24, 6); level.setDayTime(6000);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = p.equals(a) ? 20 + 80 : 6000; level.addFreshEntity(it); } // (A: 4 s left at the plan, 20 ticks from now)
            deaths(c, "overworld", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; } // (held till the plan)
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s61T0 = -1; s61At = -1; s61Est = ""; s61Go = null; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -3; cx <= 3; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { netherBox(nl, o, -34, 34, -2, 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it); }
            deaths(c, "the_nether", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); if (t[0] == 55) { c.setYRot(-90f); com.claudemod.entity.life.FarSight.lookAllRound(c, nl); } return true; } // (held; a look round down the corridor as he arrives)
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s62GoAt = null; s62T0 = -1; s62A = -1; s62B = -1; s62Go = ""; s62First = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { strip(level, o, -26, 16); level.setDayTime(6000);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
            for (BlockPos p : new BlockPos[] {a, b}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(p.equals(a) ? Items.DIAMOND_CHESTPLATE : Items.DIAMOND_LEGGINGS)); it.setPickUpDelay(10); it.lifespan = p.equals(a) ? 6000 : 20 + 220; level.addFreshEntity(it); } // (B: 11 s left at the plan)
            deaths(c, "overworld", a, b); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s63T0 = -1; s63A = -1; s63Sword = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 2; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { netherBox(nl, o, -4, 24, -2, 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); // (no sword, no stick, no wood)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
            var it = new net.minecraft.world.entity.item.ItemEntity(nl, a.getX() + 0.5, a.getY(), a.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it);
            deaths(c, "the_nether", a); }
        if (t[0] < 40) return true;
        if (t[0] < 60) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); s65T0 = -1; s65Plan = ""; s65Both = -1; s65Stash = -1; s65Blaze = -1; }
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
        if (t[0] < 60) { c.tasks.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; }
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
    private static int s63T0 = -1, s63A = -1; private static String s63Sword = "";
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
    /** Stage 2469 (Day to Day 12-16, rehearsal wip/reh-r7d-1.log 08:48-08:54: each pile-run plan by his portal in the Nether a NetherRoute search of 2.3-3.7 s in one tick, "12001 searched, 2285 ms", "Can't keep up! ... 1051 ticks behind", the same search again at each step he took, 14 times in 47 s): him in a room in the Nether, netherrack all round, his highway 100 east on record, his pile on it 125 east. No server tick over 100 ms while he plans and sets off, and 20 on his way within 30 s. */
    private static boolean st2469(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(5200, 70, 5200), pile = o.offset(125, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); s69T0 = -1; s69Max = 0; s69At = ""; s69On = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -1; cx <= 9; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 4, o.offset(cx * 16, 0, 0)); // (4 either side: his looks reach past 2, and a ray into a chunk not made yet made it on the server thread, 250-400 ms of Nether generation read as his route)
        if (t[0] == 40) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -12), o.offset(140, 6, 12))) { int x = q.getX() - o.getX(), y = q.getY() - o.getY(), z = q.getZ() - o.getZ();
                boolean air = y >= 0 && y <= 3 && (Math.abs(x) <= 3 && Math.abs(z) <= 3 || x >= 100 && x <= 138 && Math.abs(z) <= 1); // (his room; his highway, 3 wide)
                nl.setBlock(q, air ? Blocks.AIR.defaultBlockState() : Blocks.NETHERRACK.defaultBlockState(), 2); }
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 8)}) c.getInventory().add(x);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            com.claudemod.entity.life.PortalMap.addSegment(c, com.claudemod.entity.life.PortalMap.NETHER, o.offset(100, -1, 0), o.offset(138, -1, 0), net.minecraft.core.Direction.Axis.X, 3);
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(160))) m.discard();
            for (var it0 : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(it0)); it.setPickUpDelay(10); it.lifespan = 6000; nl.addFreshEntity(it); }
            deaths(c, "the_nether", pile); }
        if (t[0] < 40) return true;
        if (t[0] == 150) { BlockPos w0 = o.offset(60, 0, -8); com.claudemod.entity.life.FortressScout.travel(c, nl, w0); com.claudemod.entity.nav.NetherRoute.capped = true; try { com.claudemod.entity.nav.Route.expand(c, nl, w0, 3); } finally { com.claudemod.entity.nav.NetherRoute.capped = false; } com.claudemod.entity.life.TripPlan.leg(c, "the_nether", o, "the_nether", w0); } // (the route code warmed first, toward another spot, outside the ticks measured: a cold test JVM loads its classes in the first one; live it runs warm)
        if (t[0] < 200) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); return true; } // (8 s for the land round him to be made)
        if (t[0] == 200) { c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s69T0 = t[0]; return true; }
        long ms = com.claudemod.LagWatch.lastTickMs; if (ms > s69Max) { s69Max = ms; s69At = String.format("%.1f s", (t[0] - s69T0) / 20.0); }
        if (s69On < 0 && c.getX() - o.getX() >= 20) s69On = t[0];
        if (s69On > 0 || t[0] > s69T0 + 20 * 30) {
            String why = String.format("the longest tick %d ms at %s; 20 on his way %s; at %s; last %s", s69Max, s69At, s69On > 0 ? String.format("at %.1f s", (s69On - s69T0) / 20.0) : "never", c.blockPosition().toShortString(), c.lastSkillLine);
            home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.segments.clear(); pm.edges.clear();
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(160))) it.discard();
            check(s69Max <= 100, "a tick over 100 ms while he planned his way: " + why);
            check(s69On > 0, "not 20 on his way in 30 s: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static int s69T0 = -1, s69On = -1; private static long s69Max; private static String s69At = "";
    /** Stage 2470 (Day to Day 12-16, rehearsal wip/reh-r9e-1.log 12:19:46-12:21:39; World 21 live 12-14 21:22 the same): World 21's own Nether, the save's blocks round portal #8 (x 30..130, z -45..100), and his own Nether trail from the save. Out of the portal at 58, 35, -35 with his diamond set on its clock at 110, 37, 73, 110 s left. His trail ends on his bridge at 85, 35, 52, 29 off it across a lava sea: every search there stopped part way, each in a new direction (512 nodes in 211 ms), none crossed the lava (6 blocks counted a lava block, 52 on him), and the set was gone. Here: the set in his hands with 10 s or more to spare on its clock, never by falls over the lava (14+ HP). */
    /** Stage 2471 (Day to Day 12-16, rehearsal r6f-1 on 6f03e3ff, wip/reh-r6f-1.log 14:14:21-14:19:23): 2470 with his highways on record as the save holds them, the lava crossings he laid as highway pieces, one at his set itself (104-107, 34, 73). His walk's road asked his trail and a search onto that highway together; the search a slice a tick, the road waited on it and dropped his trail (~52 s, 17 legs): the straight line through the rock 5 cells at a time, ~0.9 blocks a second, 22 off when the clock ran out. */
    /** Stage 2561 (Day to Day 12-16, rehearsal s1-2370 on 2370ff02: out of #8 at 19:07:51 the trip plan priced the leg to his big pile 54 s [32-84]; it took 91 s of the clock. Past his trail's end at 85, 35, 52 the 29 blocks to it were priced as rock to dig, ~24 s (NetherRoute.offRoad); they are a lava lake he had seen, crossed in ~38 s with the 2-wide line, the search's own price ~46 s): 2471, and the trip plan's price of the rest from 32 off (the lake in his view) against the walk it took, within 80-125%. From the portal it is unseen (FarSight's memory is gone over a relaunch): rock is the guess there. */
    private static boolean st2470(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, boolean record, boolean price) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos out = new BlockPos(58, 35, -35), pile = new BlockPos(110, 37, 73); var box = new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); var pm = com.claudemod.entity.life.PortalMap.net(c); pm.portals.clear(); pm.edges.clear(); pm.segments.clear(); com.claudemod.entity.life.TempLedger.reset(c); s70T0 = -1; s70Built = -1; s70Near = 1e9; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 64, cz * 16));
        if (t[0] < 20) return true;
        if (s70Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s70Built = t[0]; return true; } // (a slice a tick, as the World 15 stages build theirs)
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box)) m.discard(); // (the way, not a fight: the rehearsal's creeper and hoglins kept out)
        if (t[0] == s70Built + 20) {
            c.teleportTo(nl, out.getX() + 0.5, out.getY(), out.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(15);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); // (his pack at 12:19:46, armor 6)
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.COBBLESTONE, 31), new ItemStack(Items.COBBLED_DEEPSLATE, 21), new ItemStack(Items.DIRT, 13), new ItemStack(Items.GRANITE, 10), new ItemStack(Items.ANDESITE, 6), new ItemStack(Items.DIORITE, 5), new ItemStack(Items.GRAVEL, 6),
                    new ItemStack(Items.SPRUCE_LOG, 25), new ItemStack(Items.SPRUCE_PLANKS, 3), new ItemStack(Items.TORCH, 14), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 1), new ItemStack(Items.FLINT, 2), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.ROTTEN_FLESH, 12), new ItemStack(Items.PUFFERFISH, 2), new ItemStack(Items.STICK)}) c.getInventory().add(x);
            c.playerGoal = "beat the ender dragon"; c.ironSetMade = true; c.lastStep = null;
            java.util.List<int[]> rows = new java.util.ArrayList<>(); // his Nether trail as the save holds it: walk 1 in from the south-east to 110, 37, 73 (his death), walk 2 out of this portal over his bridge to 85, 35, 52 and up to 89, 51, 47
            try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(TripStages.class.getResourceAsStream("/claude_testterrain/w21_trail.gz"))))) { String ln; while ((ln = in.readLine()) != null) { String[] p = ln.trim().split(" "); rows.add(new int[] {0, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])}); } } catch (java.io.IOException e) { check(false, "setup: his trail " + e); }
            for (int i = 0; i < rows.size(); i++) rows.get(i)[0] = -1000000 - (rows.size() - i); // (stamped as a saved trail is: Route.restamped)
            com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            if (record) for (int[] s : new int[][] {{584, 33, 906, 584, 33, 904, 4, 2}, {394, 31, 223, 402, 31, 223, 4, 0}, {108, 36, 78, 104, 36, 78, 4, 0}, {107, 34, 73, 104, 34, 73, 4, 0}, {48, 39, 3, 48, 39, 11, 1, 2}, {82, 34, 46, 82, 34, 48, 4, 2}}) // (his PortalMap segments in the save, as they are)
                com.claudemod.entity.life.PortalMap.addSegment(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(s[0], s[1], s[2]), new BlockPos(s[3], s[4], s[5]), s[7] == 0 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z, s[6]);
            var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            for (var it0 : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.SHIELD}) { var e = new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(it0)); e.setDeltaMovement(0, 0, 0); e.lifespan = 110 * 20; nl.addFreshEntity(e); fell.add(e); }
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, fell); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 110 * 20;
            s70PriceT = -1;
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s70T0 = t[0]; return true; }
        if (s70T0 < 0) return true;
        double d = Math.sqrt(c.blockPosition().distSqr(pile)); if (c.level() == nl && d < s70Near) { s70Near = d; s70NearAt = (t[0] - s70T0) / 20.0; }
        if (price && s70PriceT < 0 && c.level() == nl && d <= 32) { var lg = com.claudemod.entity.life.TripPlan.leg(c, com.claudemod.entity.life.PortalMap.NETHER, c.blockPosition(), com.claudemod.entity.life.PortalMap.NETHER, pile); s70Price = lg.s(); s70How = c.blockPosition().toShortString() + ": " + lg.how(); s70PriceT = t[0]; } // (32 off, the lake in his view: the price of the rest)
        boolean got = c.getInventory().contains(new ItemStack(Items.DIAMOND_CHESTPLATE)) || c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE);
        if (got || !c.isAlive() || t[0] > s70T0 + 20 * 115) {
            String why = String.format("%s at %.1f s; nearest the pile %d at %.1f s; at %s, health %.0f; last %s", got ? "his set in hand" : !c.isAlive() ? "dead" : "the clock out", (t[0] - s70T0) / 20.0, (int) s70Near, s70NearAt, c.blockPosition().toShortString(), c.getHealth(), c.lastSkillLine);
            home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).segments.clear();
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) it.discard();
            check(got, "his diamond set across the lava, 110 s on its clock, not in his hands: " + why);
            check(t[0] - s70T0 <= 20 * 100, "his set with under 10 s to spare on its 110 s clock: " + why);
            check(c.getHealth() >= 14, "his set by falls over the lava sea (main: pillared to the crimson top at y 65 and dropped 11, 8, then 4 and 2 HP more): " + why);
            if (price) { double took = s70PriceT < 0 ? -1 : (t[0] - s70PriceT) / 20.0; why = String.format("the plan priced the leg ~%.0f s (%s), it took %.1f s; ", s70Price, s70How, took) + why; check(got && took > 0 && s70Price >= 0.8 * took && s70Price <= 1.25 * took, "the trip plan's price of the rest from 32 off, the lake in view, off the walk by more than 80-125%: " + why); }
            pass(stage, t, why);
        }
        return true;
    }
    private static int s70T0 = -1, s70Built = -1; private static double s70Near, s70NearAt, s70Price; private static int s70PriceT = -1; private static String s70How = "";
    /** Stage 2474 (Day to Day 12-16, rehearsal r6f-1 14:16-14:18 on 6f03e3ff): his pile C in the Nether, its record as the save holds it (a diamond set and pick among 34 kinds), on the ground only the junk left of it (7 stacks), him 16 off with his pack as it was (5 free slots). recover_drops priced it ~615 s (what lay there, as he could carry it) and left it; DeathLog.reprice priced it ~4074 s (the record) and set it pending again: abandoned and re-adopted four times in 2 min. Here, him by it 10 s: the record what lies there, and the one figure DeathLog decides by the price recover_drops puts on what lies there. */
    private static boolean st2474(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(5600, 70, 5600), pile = o.offset(16, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); s74T0 = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 3; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { netherBox(nl, o, -6, 24, -3, 3);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.ARROW), new ItemStack(Items.BONE_MEAL), new ItemStack(Items.BOW), new ItemStack(Items.COBBLESTONE, 8), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.CRIMSON_ROOTS), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FLINT), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.GOLD_NUGGET, 10), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.IRON_PICKAXE),
                    new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.NETHERRACK, 38), new ItemStack(Items.PUFFERFISH), new ItemStack(Items.QUARTZ, 4), new ItemStack(Items.ROTTEN_FLESH, 13), new ItemStack(Items.SPRUCE_LOG, 16), new ItemStack(Items.SPRUCE_PLANKS), new ItemStack(Items.SPRUCE_SAPLING), new ItemStack(Items.STICK), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STRING, 2), new ItemStack(Items.TORCH, 13), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.WOODEN_PICKAXE)}) c.getInventory().add(x); // (his pack at 14:15:56, 5 free slots)
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64))) m.discard();
            var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.ROTTEN_FLESH, 64), new ItemStack(Items.ROTTEN_FLESH, 15), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.NETHERRACK, 63), new ItemStack(Items.COBBLESTONE, 7), new ItemStack(Items.ARROW, 32), new ItemStack(Items.SNOWBALL, 16)}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, x); it.setDeltaMovement(0, 0, 0); it.setPickUpDelay(32767); it.lifespan = 6000; nl.addFreshEntity(it); fell.add(it); }
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, fell); var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1); d.loadedTicks = 1200;
            d.what = "arrow 32, bow, charcoal 2, cobblestone 7, cooked_cod 2, crafting_table, crimson_roots, diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_pickaxe, fishing_rod, flint_and_steel, furnace, gunpowder, netherrack 127, phantom_membrane 3, pufferfish 9, quartz 2, rotten_flesh 79, salmon, sand, snowball 31, spruce_log 29, spruce_planks, stick 2, stone_axe, stone_pickaxe 2, stone_sword, string 7, torch 16, water_bucket, white_dye"; // (the save's record of pile C, World 21)
            s74T0 = t[0]; return true; }
        if (s74T0 < 0) return true;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(o.getX() + 0.5, o.getY(), o.getZ() + 0.5) > 0.25) c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); // (held 16 off: what he knows of it from there)
        if (t[0] < s74T0 + 20 * 11) return true;
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1);
        var lying = nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pile).inflate(8), x -> x.isAlive());
        double ground = com.claudemod.director.ClaudeLife.carryWorth(c, lying) * com.claudemod.entity.life.Weights.w("recovery.trip_s_per_point", 3), decides; // (what recover_drops prices standing by it)
        try { decides = (double) d.getClass().getMethod("runWorthS", ClaudeEntity.class).invoke(d, c); } catch (ReflectiveOperationException ex) { decides = com.claudemod.entity.life.DeathLog.worthS(d.what); } // (the figure DeathLog's reprice and next decide by: before it, the record's whole worth)
        String why = String.format("DeathLog decides by ~%d s, recover_drops prices what lies there ~%d s; the record now: %s", (int) decides, (int) ground, d.what);
        home(c, h, level); com.claudemod.entity.life.DeathLog.reset(c);
        for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) it.discard();
        check(!d.what.contains("diamond"), "his record still lists the diamond set that isn't there: " + why);
        check(Math.abs(decides - ground) <= Math.max(3, 0.02 * ground), "two worths for one pile: " + why);
        pass(stage, t, why); return true;
    }
    private static int s74T0 = -1;

    /** Stage 2560 (Day to Day 12-16, rehearsal s1-2370 on 2370ff02: out of #8 with 112 s on the big pile's clock, at 19:08:39 his walk to it turned a 13-row lava run into "a piece of highway, 4 wide with rails (80 blocks), kept" (ActionPath.crossingTasks), ~29 s of the clock; there with 25 s left, the helmet, shield and gold boots gone at 19:09:44): a 12-row lava pool, his pile on the far shore with 60 s on its clock, 128 cobble on him. The crossing on the clock is the line the walk needs, 2 wide: no 4-wide rows, no rails, no highway segment on record. */
    private static boolean st2560(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        final int ox = 5800, oz = 5800; BlockPos me = new BlockPos(ox + 3, 70, oz), pile = new BlockPos(ox + 23, 70, oz);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.getInventory().clearContent(); s60T = -1; s60Go = -1; c.nextPlanTick = c.tickCount + 20 * 900; c.commandActive = false; c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).segments.clear();
            c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(nl, me.getX() + 0.5, 95, me.getZ() + 0.5, 0, 0); c.setNoGravity(true); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] >= 10 && t[0] < 10 + 34) { int x = t[0] - 10 - 3; for (int z = -9; z <= 9; z++) for (int y = 60; y <= 82; y++) { boolean wall = Math.abs(z) == 9 || x == -3 || x == 30 || y == 82, shore = x <= 6 || x >= 19; // (stage 541's pool: lava x 7-18, shores at 69)
            nl.setBlock(new BlockPos(ox + x, y, oz + z), wall ? Blocks.BEDROCK.defaultBlockState() : y <= 66 ? (shore ? Blocks.NETHERRACK : Blocks.LAVA).defaultBlockState() : y <= 69 && shore ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16); } }
        if (t[0] == 50) { c.setNoGravity(false); c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.SHIELD), new ItemStack(Items.GOLDEN_BOOTS), new ItemStack(Items.DIAMOND_CHESTPLATE)}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, x); it.setDeltaMovement(0, 0, 0); it.setPickUpDelay(32767); it.lifespan = 20 * 60; nl.addFreshEntity(it); fell.add(it); } // (60 s on its clock: the walk across with the 2-wide line is ~15 s)
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, fell); s60Go = t[0]; } // (his run for it is DeathLog's "back for it now" and recover_drops' walk, as live; a GoTo of the stage's own was dropped by it mid-plan)
        if (t[0] > 50) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(ox - 20, 0, oz - 20, ox + 50, 128, oz + 20))) m.discard();
        if (s60Go > 0 && s60T < 0 && c.getX() >= ox + 19 && c.onGround()) s60T = t[0];
        if (s60T > 0 && t[0] == s60T + 20 * 3 || t[0] == 50 + 20 * 90) {
            int rows = 0, wide = 0, railed = 0, put = 0;
            for (int x = 7; x <= 18; x++) { rows++; int n = 0; for (int z = -4; z <= 4; z++) if (!nl.getBlockState(new BlockPos(ox + x, 69, oz + z)).isAir() && nl.getFluidState(new BlockPos(ox + x, 69, oz + z)).isEmpty()) n++; if (n >= 3) wide++; put += n;
                int r = 0; for (int z = -5; z <= 5; z++) if (nl.getBlockState(new BlockPos(ox + x, 70, oz + z)).is(Blocks.COBBLESTONE)) r++; if (r >= 2) railed++; }
            var segs = com.claudemod.entity.life.PortalMap.net(c).segments;
            String how = (s60T < 0 ? "not across in 90 s (at " + c.blockPosition().toShortString() + ", task " + c.currentTask + ")" : "across in " + (s60T - s60Go) / 20.0 + " s") + ": " + put + " blocks over the " + rows + " rows, " + wide + " rows 3+ wide, " + railed + " railed, " + (segs.isEmpty() ? "no segment on record" : "segment " + segs.get(0).describe()) + ", " + c.inventory.count(x -> x.is(Items.COBBLESTONE)) + " cobble left";
            boolean noSeg = segs.isEmpty(); c.tasks.clear(); c.dropCurrent = true; c.getInventory().clearContent(); segs.clear(); com.claudemod.entity.life.DeathLog.reset(c);
            for (var it : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pile).inflate(40))) it.discard();
            home(c, h, level);
            check(s60T > 0, "pile crossing: " + how);
            check(wide == 0 && railed == 0, "pile crossing: a highway piece built on the pile's clock: " + how);
            check(noSeg, "pile crossing: " + how);
            check(s60T - s60Go <= 20 * 30, "pile crossing: slower than the 2-wide line takes (30 s): " + how);
            pass(stage, t, how);
        }
        return true;
    }
    private static int s60T = -1, s60Go = -1;

    /** Stage 2562 (Day to Day 12-16, rehearsal s1-2370 19:10:15, wip/reh-s1-2370.log): boxed in his cover on top of his own 6-high pillar at 101, 42, 56, the walk home's search went up 13 onto a fortress deck: its only ways down were off the tower's side, "a sheer fall of 6, 3 HP" at 167 s; no move down his own pillar. Up there a wither skeleton and a blaze spawner, walled in at 7 HP for 26 min. Here: a Nether floor, him walled in on his 6-high pillar (his blocks, booked), a walk 60 along: down through his own pillar, the way a player takes his tower down: there unhurt, never above his cover, the pillar back in his pack. */
    private static boolean st2562(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        final int ox = 5900, oy = 70, oz = 5900; BlockPos top = new BlockPos(ox, oy + 6, oz), goal = new BlockPos(ox + 60, oy, oz);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.getInventory().clearContent(); p62T0 = -1; p62Max = 0; p62Low = 20; c.nextPlanTick = c.tickCount + 20 * 900; c.commandActive = false; c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.PortalMap.net(c).segments.clear();
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(nl, ox + 0.5, 100, oz + 0.5, 0, 0); c.setNoGravity(true); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] >= 10 && t[0] < 10 + 75) { int x = t[0] - 10 - 7; for (int z = -5; z <= 5; z++) for (int y = oy - 2; y <= oy + 19; y++) { boolean wall = Math.abs(z) == 5 || x == -7 || x == 67 || y == oy + 19 || y == oy - 2; // (a hall 18 high, its floor netherrack at 69)
            nl.setBlock(new BlockPos(ox + x, y, oz + z), wall ? Blocks.STONE.defaultBlockState() : y == oy - 1 ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16); } }
        if (t[0] > 85) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(ox - 10, oy - 5, oz - 10, ox + 70, oy + 25, oz + 10))) m.discard();
        if (t[0] == 90) {
            java.util.List<BlockPos> his = new java.util.ArrayList<>(); for (int y = oy; y < top.getY(); y++) his.add(new BlockPos(ox, y, oz)); // his pillar, 6 high
            for (int y = top.getY(); y <= top.getY() + 1; y++) for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) his.add(new BlockPos(ox, y, oz).relative(d)); his.add(top.above(2)); // his cover round him and over his head, as at 19:10:12-15
            for (BlockPos q : his) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            c.setNoGravity(false); c.teleportTo(nl, top.getX() + 0.5, top.getY(), top.getZ() + 0.5, -90f, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            for (BlockPos q : his) com.claudemod.entity.life.TempLedger.placed(c, nl, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); // (booked his, as he put them down)
            return true; }
        if (t[0] == 95) { c.tasks.add(new com.claudemod.entity.life.Task.GoTo(goal, 1.5)); p62T0 = t[0]; }
        if (p62T0 < 0) return true;
        if (c.level() == nl) { p62Max = Math.max(p62Max, c.getY()); p62Low = Math.min(p62Low, c.getHealth()); }
        boolean there = c.level() == nl && Math.hypot(c.getX() - goal.getX() - 0.5, c.getZ() - goal.getZ() - 0.5) <= 2.5 && c.onGround();
        if (there || t[0] >= p62T0 + 20 * 60) {
            int left = 0; for (int y = oy; y < top.getY(); y++) if (!nl.getBlockState(new BlockPos(ox, y, oz)).isAir()) left++;
            String why = String.format("%s in %.1f s, highest %.1f (his feet on the pillar %d), lowest health %.1f, %d of his 6 pillar blocks still standing; at %s, task %s", there ? "there" : "not there", (t[0] - p62T0) / 20.0, p62Max, top.getY(), p62Low, left, c.blockPosition().toShortString(), c.currentTask);
            home(c, h, level); com.claudemod.entity.life.TempLedger.reset(c);
            check(there, "down off his pillar and along: " + why);
            check(p62Max <= top.getY() + 1.3, "up over his own cover for a way down: " + why);
            check(p62Low >= 20, "off his pillar by a fall: " + why);
            check(left == 0, "his pillar left standing (a player digs down through it, his blocks back in his pack): " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static int p62T0 = -1; private static double p62Max, p62Low;

    /** Stage 2563 (Day to Day 12-16, rehearsal s1-2370 19:08:27: at the end of his trail, a lava lake to cross, the walk's plain search ran its 3000 nodes over the land round him in 25 ticks, "no way", then the greedy one had the bridge at once; he stood 1.25 s, and every first crossing in new ground costs the same): stage 541's pool, 12 rows of lava, 128 cobble on him, the walk across ordered: off the spot within 12 ticks, across. */
    private static boolean st2563(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        final int ox = 6100, oz = 6100; BlockPos me = new BlockPos(ox + 3, 70, oz), far = new BlockPos(ox + 23, 70, oz);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.getInventory().clearContent(); q63Go = -1; q63Moved = -1; q63Across = -1; c.nextPlanTick = c.tickCount + 20 * 900; c.commandActive = false; c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).segments.clear();
            c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(nl, me.getX() + 0.5, 95, me.getZ() + 0.5, 0, 0); c.setNoGravity(true); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] >= 10 && t[0] < 10 + 34) { int x = t[0] - 10 - 3; for (int z = -9; z <= 9; z++) for (int y = 60; y <= 82; y++) { boolean wall = Math.abs(z) == 9 || x == -3 || x == 30 || y == 82, shore = x <= 6 || x >= 19;
            nl.setBlock(new BlockPos(ox + x, y, oz + z), wall ? Blocks.BEDROCK.defaultBlockState() : y <= 66 ? (shore ? Blocks.NETHERRACK : Blocks.LAVA).defaultBlockState() : y <= 69 && shore ? Blocks.NETHERRACK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16); } }
        if (t[0] == 50) { c.setNoGravity(false); c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO); c.setHealth(20); c.getFoodData().setFoodLevel(20); }
        if (t[0] > 50) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(ox - 20, 0, oz - 20, ox + 50, 128, oz + 20))) m.discard();
        if (t[0] == 60) { c.tasks.add(new com.claudemod.entity.life.Task.GoTo(far, 1.0)); q63Go = t[0]; }
        if (q63Go > 0 && q63Moved < 0 && Math.hypot(c.getX() - me.getX() - 0.5, c.getZ() - me.getZ() - 0.5) > 0.3) q63Moved = t[0];
        if (q63Go > 0 && q63Across < 0 && c.getX() >= ox + 19 && c.onGround()) q63Across = t[0];
        if (q63Across > 0 || q63Go > 0 && t[0] == q63Go + 20 * 90) {
            String why = String.format("off the spot %s, across %s; at %s, task %s", q63Moved < 0 ? "never" : "after " + (q63Moved - q63Go) + " ticks", q63Across < 0 ? "never in 90 s" : "in " + (q63Across - q63Go) / 20.0 + " s", c.blockPosition().toShortString(), c.currentTask);
            c.tasks.clear(); c.dropCurrent = true; c.getInventory().clearContent(); com.claudemod.entity.life.PortalMap.net(c).segments.clear(); home(c, h, level);
            check(q63Across > 0, "the lava pool: " + why);
            check(q63Moved > 0 && q63Moved - q63Go <= 12, "the lava pool: stood while the plain search ran out over the land round him: " + why);
            pass(stage, t, why);
        }
        return true;
    }
    private static int q63Go = -1, q63Moved = -1, q63Across = -1;
}
