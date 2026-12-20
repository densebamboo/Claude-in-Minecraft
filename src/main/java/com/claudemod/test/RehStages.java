package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Stages from the World 21 rehearsal series (Day to Day 12-20) on the save's own cells: their own class, ClaudeBodyTest's constant pool is full. */
final class RehStages {
    private RehStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2769: return st2769(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    /**
     * Stage 2769 (rehearsal s1-17cebccb-1 on 17cebccb, 05:56:24-06:10:29, wip/reh-s1-17cebccb-1.log): in the Nether with his piles done,
     * explore asked for 21, 60, 60; FortressScout.travel's 8000-node search came within 3.3 of it, "walk part way, to 18, 59, 61". From
     * 32, 60, 44 and then 26, 59, 44 every search to 18, 59, 61 ran out at 3000 nodes ("0 blocks to put": Route's own-way probe asks with
     * no puts), NetherRoute gave "2 legs ... 3 dug, 1 put down, 1 up; as far as the loaded land goes", its first leg the cell he stood on,
     * and the same GoTo came round 3-4 times a second for 14 minutes, each "ended short, not counted": no LOOP, no give-up, explore never
     * told. The save's Nether cells (w21_neth18, the run's end state), his kit then (0 cobblestone, 63 cobbled deepslate, 90 netherrack),
     * explore's travel to 21, 60, 60 from 32, 60, 44: within a player's time he gets there by the way his own search found, or the walk is
     * given up and explore/travel hears it; never a minute in one place.
     */
    private static boolean st2769(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos start = new BlockPos(32, 60, 44), nd = new BlockPos(21, 60, 60), part = new BlockPos(18, 59, 61);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2769Built = -1; s2769Go = -1; s2769Anchor = null; s2769AnchorT = 0; s2769Stall = 0; s2769Said = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -2; cx <= 5; cx++) for (int cz = -1; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 60, cz * 16));
        if (t[0] < 20) return true;
        if (s2769Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_neth18"), t[0] - 20)) return true; s2769Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(-30, 35, -10, 81, 96, 106))) m.discard();
        if (t[0] == s2769Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.teleportTo(nl, start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_AXE),
                    new ItemStack(Items.COBBLED_DEEPSLATE, 63), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.NETHERRACK, 26), new ItemStack(Items.CRIMSON_STEM, 39), new ItemStack(Items.SPRUCE_LOG, 25), new ItemStack(Items.COOKED_COD, 4), new ItemStack(Items.COOKED_PORKCHOP, 2), new ItemStack(Items.COOKED_SALMON, 2), new ItemStack(Items.PORKCHOP, 4),
                    new ItemStack(Items.BOW), new ItemStack(Items.BOW), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FURNACE, 2), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.FLINT, 2), new ItemStack(Items.STICK, 4), new ItemStack(Items.CHARCOAL), new ItemStack(Items.FISHING_ROD),
                    new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.ROTTEN_FLESH, 64), new ItemStack(Items.SNOWBALL, 31), new ItemStack(Items.LEATHER), new ItemStack(Items.SHROOMLIGHT)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon"; c.tasks.clear(); c.skillQueue.clear();
            return true; }
        if (t[0] < s2769Built + 40) return true;
        if (t[0] == s2769Built + 40) { /* (explore's leg, as runSkill0 queues it: the travel's pick kept to the spot) */
            c.lastStep = new com.claudemod.entity.life.Skills.Step("explore", "", 1);
            Task tr = com.claudemod.entity.life.FortressScout.travel(c, nl, nd); c.tasks.add(com.claudemod.entity.life.FortressScout.keep(tr, nd, 4)); s2769Go = t[0];
            BlockPos deck = com.claudemod.entity.nav.FortressEnds.deckNear(nl, part); /* (Route.expand's own-way probe into a fortress asks ActionPath with canPlace false: its "0 blocks to put" is that probe's, not his pack's) */
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2769 explore's leg to {} from {}: travel gave {}; his blocks to put (ActionPath.moveBlocks, what a search with puts allowed counts): {} (cobbled deepslate {}, netherrack {}); the fortress deck nearest {}: {} ({} off: Route.expand's into-a-fortress probe, canPlace false, {}) (RehStages)", nd.toShortString(), c.blockPosition().toShortString(), tr, com.claudemod.entity.nav.ActionPath.moveBlocks(c), c.getInventory().countItem(Items.COBBLED_DEEPSLATE), c.getInventory().countItem(Items.NETHERRACK), part.toShortString(), deck == null ? "none" : deck.toShortString(), deck == null ? "-" : String.format("%.1f", Math.sqrt(deck.distSqr(part))), deck != null && deck.distSqr(part) <= 16 ? "runs" : "doesn't run");
            return true; }
        BlockPos at = c.blockPosition(); boolean busy = !c.tasks.isEmpty() || c.currentTask != null;
        if (s2769Anchor == null || at.distSqr(s2769Anchor) > 9 || !busy) { s2769Anchor = at; s2769AnchorT = t[0]; }
        s2769Stall = Math.max(s2769Stall, t[0] - s2769AnchorT);
        boolean reached = at.distSqr(nd) <= 4.5 * 4.5 || at.distSqr(part) <= 2 * 2, given = !busy;
        int el = t[0] - s2769Go;
        if (!reached && !given && el < 20 * 120 && s2769Stall < 20 * 60) return true;
        String said = String.format("after %.1f s at %s (%.1f from %s, %.1f from %s), the longest in one spot with the walk in hand %.1f s; tasks %d%s", el / 20.0, at.toShortString(), Math.sqrt(at.distSqr(nd)), nd.toShortString(), Math.sqrt(at.distSqr(part)), part.toShortString(), s2769Stall / 20.0, c.tasks.size(), c.tasks.isEmpty() ? "" : " first " + c.tasks.peek());
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        TripStages.home(c, h, level);
        check(s2769Stall < 20 * 60, "a minute or more in one spot with explore's walk to " + nd.toShortString() + " in hand (live: 14 min at 26, 59, 44, the same GoTo 3-4 times a second): " + said);
        check(reached || given, "neither there nor given up in 120 s: " + said);
        pass(stage, t, (reached ? "there: " : "given up, explore told: ") + said);
        return true;
    }
    private static int s2769Built = -1, s2769Go = -1, s2769AnchorT, s2769Stall; private static BlockPos s2769Anchor; private static String s2769Said = "";
}
