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

    /** Stage 2398 (Day to Day 12-15: cb35f825's re-aim and leg timing sat below ClaudeLife.tick's Nether branch, which returns first, so neither ran in the Nether, where World 21's two piles are; 2393-2397 all ran with him in the overworld): stage 2397 in the Nether. Two piles of his down a Nether corridor, 20 either side, A's items 40 s from their end, B's 300 s; his run starts for A, then he's held where he stands: the run re-aimed for B before A's clock is out, with B sure. Then let go: he walks to B, that leg timed against its estimate, B picked up, and no next stop (A's gone). */
    private static boolean st2398(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(3000, 100, 3000), a = o.offset(20, 0, 0), b = o.offset(-20, 0, 0); // (20 either side: unknown Nether ground is priced ~5x the straight line with a pick, NetherRoute.offRoad)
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
}
