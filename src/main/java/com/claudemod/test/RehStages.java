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
            case 2771: return st2771(stage, t, c, h, level, mock);
            case 2772: return st2772(stage, t, c, h, level, mock);
            case 2773: return st2773(stage, t, c, h, level, mock);
            case 2775: return st2775(stage, t, c, h, level, mock);
            case 2777: return st2777(stage, t, c, h, level, mock);
            case 2779: return st2779(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    private static net.minecraft.world.entity.item.ItemEntity agedItem(ServerLevel l, BlockPos at, ItemStack it, int leftS) { var e = new net.minecraft.world.entity.item.ItemEntity(l, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, it); e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(10); l.addFreshEntity(e); e.lifespan = e.getAge() + leftS * 20; return e; }
    private static void loadSave(ClaudeEntity c, ServerPlayer[] mock) {
        try (var in = RehStages.class.getResourceAsStream("/claude_testterrain/w21_start_mine.dat")) { var tag = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); com.claudemod.context.PlayerProfile.setMine(mock[0], tag.getCompound("mine")); c.loadMineTest(mock[0]); } catch (java.io.IOException e) { check(false, "setup: " + e); }
    }

    /**
     * Stage 2771 (rehearsal s1-d7fd7f1d-1 on d7fd7f1d, wip/reh-s1-d7fd7f1d-1.log): at 07:11:02 Decide.grabAndRun on pile B, 6 hostiles
     * known, "grab and run: ... the 8 valuable stack(s), then straight for his portal at 58, 35, -34", the same moment nextPileNext said
     * "recover_drops again once this pile is in hand, for 89, 51, 47 next". B in hand at 07:12:04 with C ~190 s on its clock and the plan
     * saying C: the queued walk for the portal ran first, north-east by 118, 37, 58, blazes, and C's pick and bow despawned at 07:15. The
     * save's Nether (w21_pileb), him by B, B 66 s and C 190 s on their clocks, hostiles he knows of round B: out of B he heads for C, the trip
     * plan's next stop; no walk to his portal queued.
     */
    private static boolean st2771(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47), portal = new BlockPos(58, 35, -34), wrong = new BlockPos(118, 37, 58), me = new BlockPos(106, 35, 72);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2771Built = -1; s2771In = -1; s2771Said = ""; s2771Mobs.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        if (s2771Built < 0 || t[0] < s2771Built + 40) c.nextPlanTick = c.tickCount + 20 * 900; else if (c.nextPlanTick > c.tickCount + 20 * 60) c.nextPlanTick = c.tickCount; /* (the planner on once the run is asked, as live: it re-asks the run) */ c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2771Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2771Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) if (!s2771Mobs.contains(m)) m.discard();
        if (t[0] == s2771Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, portal, "him", "lit");
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COBBLESTONE, 9), new ItemStack(Items.NETHERRACK, 30), new ItemStack(Items.TORCH, 17), new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.GOLDEN_CHESTPLATE)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(15); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 66 * 20; dl.get(dl.size() - 1).what = "diamond_sword, shield, diamond_leggings, netherrack 64, torch 17, crimson_stem 38";
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.SHIELD), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.TORCH, 17), new ItemStack(Items.CRIMSON_STEM, 38), new ItemStack(Items.ARROW, 32), new ItemStack(Items.COAL, 11)}) agedItem(nl, pB, x, 66);
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 190 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow, diamond_leggings";
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.DIAMOND_LEGGINGS)}) agedItem(nl, pC, x, 190);
            for (int i = 0; i < 6; i++) { var m = net.minecraft.world.entity.EntityType.ZOMBIFIED_PIGLIN.create(nl); m.moveTo(pB.getX() + 14.5 + (i % 3) * 2, 37, pB.getZ() - 6.5 + (i / 3) * 3, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); nl.addFreshEntity(m); s2771Mobs.add(m); }
            return true; }
        if (t[0] > s2771Built + 10 && t[0] % 10 == 0) for (var m : s2771Mobs) com.claudemod.entity.life.Perception.felt(c, m);
        if (t[0] < s2771Built + 40) return true;
        if (t[0] == s2771Built + 40) { var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, nl); /* (the plan: B, then C) */
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1);
            boolean toPortal = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo go && go.pos().distSqr(portal) <= 9);
            s2771Said = "plan first " + (d0 == null ? "none" : d0.at.toShortString()) + "; recover_drops -> " + r + "; a walk to his portal queued: " + toPortal;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2771 {}", s2771Said); return true; }
        if (s2771In < 0) { boolean bIn = c.getInventory().countItem(Items.SHIELD) > 0 && c.getInventory().countItem(Items.DIAMOND_LEGGINGS) > 0; if (bIn) { s2771In = t[0]; s2771Start = c.blockPosition(); } else if (t[0] - s2771Built < 40 + 20 * 40) return true; }
        boolean cIn = c.getInventory().countItem(Items.DIAMOND_PICKAXE) > 0 && c.getInventory().countItem(Items.BOW) > 0;
        if (s2771In > 0 && !cIn && t[0] - s2771In < 20 * 150) return true;
        BlockPos at = c.blockPosition(); double dc0 = s2771Start == null ? -1 : Math.sqrt(s2771Start.distSqr(pC)), dc = Math.sqrt(at.distSqr(pC)), dw = Math.sqrt(at.distSqr(wrong)), dp = Math.sqrt(at.distSqr(portal));
        String said = s2771Said + String.format("; B in hand %s; %s %.1f s on, at %s: %.0f from C (was %.0f), %.0f from 118, 37, 58, %.0f from his portal; queue %s", s2771In > 0 ? "at " + (s2771Start == null ? "?" : s2771Start.toShortString()) : "never", cIn ? "C's pick and bow in hand" : "C not got", s2771In > 0 ? (t[0] - s2771In) / 20.0 : 0, at.toShortString(), dc, dc0, dw, dp, c.skillQueue);
        for (var m : s2771Mobs) m.discard(); s2771Mobs.clear();
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(s2771In > 0, "B's valuables never in hand: " + said);
        check(!s2771Said.endsWith("true"), "a walk to his portal queued off pile B with C next on the plan (live 07:11:02): " + said);
        check(cIn, "out of B, C's pick and bow not got in 150 s (C 57-108 s away by the plan, 190 s on its clock): " + said);
        pass(stage, t, said);
        return true;
    }
    private static int s2771Built = -1, s2771In = -1; private static BlockPos s2771Start; private static String s2771Said = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2771Mobs = new java.util.ArrayList<>();

    /**
     * Stage 2772 (rehearsal s1-d7fd7f1d-1, 07:01:39-07:05:55): at portal #7 with his pile C pending in the Nether, recovery.run_blocks
     * "12 blocks short of 64 (52 on him)", counting cobblestone kinds only (25 cobblestone, 27 cobbled deepslate, 5 tuff on him), "blocks first"
     * -> "obtain cobblestone x37"; fromMyChests "his chest at 383, 69, -252 (211 by his ways) vs digging it here: dug here" returned with
     * nothing queued, and obtain's fallback for a thing with no crafting recipe was "smelt cobblestone": a furnace put down at 575, -13, -230,
     * his cobblestone loaded into it, then "no fuel: 20 spruce_log from my chest at 384, 69, -250", ~200 back. The save's cells round #7
     * (w21_portal7), his pack then, his chest's cobblestone on his books, C pending: no furnace, no walk off to his chests; he mines or uses
     * what he carries.
     */
    private static boolean st2772(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(576, -14, -230), pC = new BlockPos(89, 51, 47);
        var w = ClaudeBodyTest.w15(level, "w21_portal7");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2772Built = -1; s2772Go = -1; s2772Far = 0; s2772Furn = 0; s2772Said = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); }
        if (s2772Go < 0) c.nextPlanTick = c.tickCount + 20 * 900; else if (c.nextPlanTick > c.tickCount + 20 * 60) c.nextPlanTick = c.tickCount; /* (the planner on once the run is asked, as live: it re-asks the run) */ c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(530, 0, -250), new BlockPos(560, 0, -250), new BlockPos(590, 0, -250), new BlockPos(530, 0, -220), new BlockPos(560, 0, -220), new BlockPos(590, 0, -220), new BlockPos(530, 0, -200), new BlockPos(560, 0, -200), new BlockPos(590, 0, -200));
        if (t[0] < 20) return true;
        if (s2772Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2772Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(520, -35, -260, 610, 60, -190))) m.discard();
        if (t[0] == s2772Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.BOW), new ItemStack(Items.COBBLED_DEEPSLATE, 27), new ItemStack(Items.COBBLESTONE, 25), new ItemStack(Items.COOKED_SALMON, 3), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FLINT, 2), new ItemStack(Items.FURNACE), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.GUNPOWDER),
                    new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.ROTTEN_FLESH), new ItemStack(Items.SPRUCE_LOG), new ItemStack(Items.SPRUCE_PLANKS, 2), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.TORCH, 7), new ItemStack(Items.TUFF, 5), new ItemStack(Items.WATER_BUCKET)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            java.util.Map<net.minecraft.world.item.Item, Integer> box = new java.util.LinkedHashMap<>(); box.put(Items.COBBLESTONE, 170); box.put(Items.SPRUCE_LOG, 40);
            com.claudemod.entity.life.ChestLedger.book(c).put(new BlockPos(383, 69, -252), new com.claudemod.entity.life.ChestLedger.Entry(level.dimension().location().toString(), box, level.getGameTime()));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 296 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow, diamond_boots, diamond_leggings, diamond_chestplate, diamond_helmet";
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-24, -12, -24), me.offset(24, 12, 24))) if (level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FURNACE)) s2772Furn++;
            return true; }
        if (t[0] < s2772Built + 30) return true;
        if (t[0] == s2772Built + 30) { s2772Go = t[0]; String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2772Said = "recover_drops -> " + r + "; queue " + c.skillQueue; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2772 {} (blocks he puts down on him: {}) (RehStages)", s2772Said, c.getInventory().items.stream().filter(com.claudemod.entity.nav.ActionPath::moveBlock).mapToInt(ItemStack::getCount).sum()); return true; }
        if (c.level() == level) s2772Far = Math.max(s2772Far, Math.sqrt(c.blockPosition().distSqr(me)));
        boolean gone = c.level() != level, idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (!gone && !idle && t[0] - s2772Go < 20 * 90) return true;
        int furn = 0; for (BlockPos q : BlockPos.betweenClosed(me.offset(-24, -12, -24), me.offset(24, 12, 24))) if (level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FURNACE)) furn++;
        int blocks = c.getInventory().items.stream().filter(com.claudemod.entity.nav.ActionPath::moveBlock).mapToInt(ItemStack::getCount).sum();
        String said = s2772Said + String.format("; after %.1f s: %s, the farthest from where he started %.0f, furnaces round him %d (the save's %d), blocks he puts down on him %d", (t[0] - s2772Go) / 20.0, gone ? "through to " + c.level().dimension().location().getPath() : "at " + c.blockPosition().toShortString(), s2772Far, furn, s2772Furn, blocks);
        if (gone) { c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); }
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(!s2772Said.contains("smelt cobblestone") && furn <= s2772Furn, "his cobblestone smelted for the run's blocks, a furnace put down (live 07:01:39): " + said);
        check(s2772Far < 60, "a walk off toward his chests ~200 back for the run's blocks or their fuel (live 07:03:14; his portal is 41 off): " + said);
        check(blocks >= 64 || gone, "the run's blocks never on him (" + blocks + " of 64) and not through his portal: " + said);
        pass(stage, t, said);
        return true;
    }
    private static int s2772Built = -1, s2772Go = -1, s2772Furn; private static double s2772Far; private static String s2772Said = "";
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

    /**
     * Stage 2773 (rehearsal s1-d66390ae-1, 07:52:23-08:26:36, wip/reh-s1-d66390ae-1.log): at his house with his pile up in the Nether and
     * 0 meals, recovery.run_food put food first for 34 min and he never went: "fish with a rod ~1138 s" priced at 08:19:46 by day with dark
     * coming 4 min into it, then "collect cod -> failed: it's night and I'm under the ground in armor 6; the hunt waits for first light";
     * and each small catch answered the ask ("got 6 points" against the 25-53 it wanted), so cod, salmon, then beef each began with no
     * tries on their price. At his house (his save), 3 salmon in the pool, iron chestplate (armor 6), 0 meals: (1) the fish's price at dusk,
     * its job running past dark, carries the night's wait over its price at noon; (2) the run's food asked for and a salmon got (6 of the
     * ~30 points asked), the ask's time still counts on its price.
     */
    private static boolean st2773(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(386, 69, -254), pool = o.offset(3, -1, 0); if (t[0] == 1 || t[0] % 10 == 0) KitPlugStages.caveTickets(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2773 = new String[] {"", "", ""}; s2773Tried = -1; s2773Fish.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, -3, -3), o.offset(6, -1, 3))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(6, 4, 3))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(pool.offset(-1, -1, -1), pool.offset(1, 0, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2 | 16);
            loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); c.house = null; c.mineFace = null;
            ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pC = new BlockPos(89, 51, 47);
            var l = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}) l.add(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, l);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.FURNACE), new ItemStack(Items.COAL, 8), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 20), new ItemStack(Items.SHIELD)}) c.getInventory().add(x);
            c.playerGoal = "beat the ender dragon"; level.setDayTime(6000); return true; }
        if (t[0] == 10) { for (int i = 0; i < 3; i++) { var f = net.minecraft.world.entity.EntityType.SALMON.create(level); f.moveTo(pool.getX() + 0.5 + (i - 1) * 0.6, pool.getY() + 0.2, pool.getZ() + 0.5, 0, 0); f.setNoAi(true); f.setPersistenceRequired(); level.addFreshEntity(f); s2773Fish.add(f); } return true; }
        if (t[0] > 10 && t[0] % 20 == 0) for (var f : s2773Fish) com.claudemod.entity.life.Perception.felt(c, f);
        if (t[0] == 30) { level.setDayTime(6000); com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); s2773[0] = com.claudemod.director.Kit.foodSaidTest(c);
            level.setDayTime(12400); com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); s2773[1] = com.claudemod.director.Kit.foodSaidTest(c); level.setDayTime(6000); com.claudemod.director.Kit.forgetFoodAsk(c);
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2773 noon: {} | dusk: {}", s2773[0], s2773[1]);
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2773[2] = r + " | queue " + c.skillQueue + " | want " + c.attempts.counters.get("runFoodAskWant");
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.getInventory().add(new ItemStack(Items.COOKED_SALMON)); /* (a salmon got: 6 of the points asked) */
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2773 the run's ask: {}", s2773[2]); return true; }
        if (t[0] < 130) return true;
        if (t[0] == 130) { s2773Tried = com.claudemod.director.ClaudeLife.runFoodTriedS(c); return true; }
        if (t[0] < 135) return true;
        String noon = s2773[0], dusk = s2773[1], ask = s2773[2]; double tried = s2773Tried;
        java.util.regex.Matcher mn = java.util.regex.Pattern.compile("(?:: |; )fish ~(\\d+) s").matcher(noon), md = java.util.regex.Pattern.compile("(?:: |; )fish ~(\\d+) s").matcher(dusk);
        int pn = mn.find() ? Integer.parseInt(mn.group(1)) : -1, pd = md.find() ? Integer.parseInt(md.group(1)) : -1;
        for (var f : s2773Fish) f.discard(); s2773Fish.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level); c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; c.attempts.counters.keySet().removeIf(k -> k.startsWith("runFood")); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        String said = String.format("the fish priced %d s at noon, %d s at dusk (its job past dark, armor 6); the run's ask %s; its time on the next price with a salmon got %.1f s", pn, pd, ask.length() > 300 ? ask.substring(0, 300) + "..." : ask, tried);
        check(pn > 0 && pd > 0, "setup: the fish not priced both times: noon " + noon + " | dusk " + dusk);
        check(ask.contains("obtain"), "setup: the run's food not asked for: " + said);
        check(pd - pn >= 400, "the fish at dusk priced as if the night weren't coming (its job runs past dark, the night rule holds the hunt in armor 6): " + said);
        check(tried > 0, "a salmon got (6 points) answered the run's whole food ask: its time gone from the next price: " + said);
        pass(stage, t, said);
        return true;
    }
    private static String[] s2773 = {"", "", ""}; private static double s2773Tried = -1; private static final java.util.List<net.minecraft.world.entity.Mob> s2773Fish = new java.util.ArrayList<>();

    /**
     * Stage 2775 (rehearsal s1-d8eb6565-1 on d8eb6565, 08:56:21-08:58:17, wip/reh-s1-d8eb6565-1.log): his run kit done at 373, 0, -245 at
     * night, night.out to #7 "go now ~8559 s (~104 HP of hits); wait for first light ~50 s (199 s to dawn)": recover_drops refused and out
     * of his queue, a wait beside the one night hold. TempLedger's cleanup read "night hold false" and at 08:56:52 "tidying up: 11 of his
     * temporary blocks at 376, 9, -262" walked him up into a dark cave; zombies, three skeletons, an escape and "back to his job", cornered,
     * dead at 418, 13, -303. The save's cave (w21_cave374), his cover blocks on his book, his pile up in the Nether, 133 s to dawn: while the
     * run waits for first light, no walk into the dark for his blocks.
     */
    private static boolean st2775(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(373, 0, -245), pC = new BlockPos(89, 51, 47), cov = new BlockPos(377, 9, -263);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2775Built = -1; s2775Go = -1; s2775Near = 99; s2775Far = 0; s2775Said = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        if (s2775Go < 0) c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); /* (the planner on once the run is asked, as live: it re-asks the run) */
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2775Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2775Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 70, -230))) m.discard();
        if (t[0] == s2775Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 50), new ItemStack(Items.COBBLED_DEEPSLATE, 45), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 20), new ItemStack(Items.SPRUCE_PLANKS, 5), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.FURNACE)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            int booked = 0; for (BlockPos q : BlockPos.betweenClosed(new BlockPos(375, 6, -265), new BlockPos(379, 11, -261))) if (level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) { com.claudemod.entity.life.TempLedger.bookForTest(c, q, "cobblestone", "cover"); booked++; }
            var l = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}) l.add(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, l);
            level.setDayTime(20800); s2775Said = booked + " cover blocks of his on his book";
            return true; }
        if (t[0] < s2775Built + 30) return true;
        if (t[0] == s2775Built + 30) { s2775Go = t[0]; String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2775Said += "; recover_drops -> " + r + "; hold " + c.holdingNight(); s2775Asks = 0; s2775On = true; s2775Tap(); c.nextPlanTick = c.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2775 {}", s2775Said); return true; }
        s2775Near = Math.min(s2775Near, Math.sqrt(c.blockPosition().distSqr(cov))); s2775Far = Math.max(s2775Far, Math.sqrt(c.blockPosition().distSqr(me)));
        if (t[0] - s2775Go < 20 * 90 && com.claudemod.director.ClaudeLife.dayHere(level) == false) return true;
        s2775On = false; int left = (int) com.claudemod.entity.life.TempLedger.book(c).keySet().stream().filter(q -> q.distSqr(cov) <= 16).count();
        String said = s2775Said + String.format("; %.1f s on: at %s, nearest his cover blocks %.1f, farthest from where he stood %.1f, %d of them still on his book; night-wait asks %d", (t[0] - s2775Go) / 20.0, c.blockPosition().toShortString(), s2775Near, s2775Far, left, s2775Asks);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.attempts.counters.remove("runNightWait"); TripStages.home(c, h, level);
        check(s2775Said.startsWith("1") || !s2775Said.startsWith("0 "), "setup: no cover blocks of his found to book: " + said);
        check(s2775Asks < 4, "the night's wait asked again and again, an instant repeat (live 12:23: 33 times in a minute, shelter answering no cover tonight, round in circles): " + s2775Asks + " asks in 90 s; " + said);
        check(s2775Near > 4, "while the run waits for first light, a walk up into the dark cave for his cover blocks (live 08:56:52): " + said);
        pass(stage, t, said);
        return true;
    }
    private static volatile int s2775Asks; private static volatile boolean s2775On, s2775Tapped;
    private static void s2775Tap() { if (s2775Tapped) return; s2775Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2775", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (s2775On && e.getMessage().getFormattedMessage().startsWith("[Claude skill] recover_drops -> it's night and he'd be out in the open")) s2775Asks++; } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static int s2775Built = -1, s2775Go = -1; private static double s2775Near = 99, s2775Far; private static String s2775Said = "";

    /**
     * Stage 2777 (rehearsal s1-e9256173-1 on e9256173, 09:46:37-09:50:46, wip/reh-s1-e9256173-1.log): through #7 with 2 slots free (the
     * bore's rock); at the piles the room for 13 valuable stacks threw 167 of his blocks, junk, then his golden and iron chestplates; under
     * C's 15-up ledge at 85, 36, 47 with 0 blocks, nether.blocks priced "netherrack ~13 s" and never asked, C's pick and bow despawned. The
     * save's Nether (w21_pileb): (1) a full pack, 13 valuable stacks due: the room keeps the run's blocks and his gold piece; (2) 0 blocks
     * and a pick under the ledge, C's pick and bow up it with 180 s on their clock: netherrack mined and the climb made in a player's time.
     */
    private static boolean st2777(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(85, 36, 47), pC = new BlockPos(89, 51, 47), pB = new BlockPos(110, 37, 73);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2777Built = -1; s2777Go = -1; s2777Room = ""; s2777Pack = false; s2777Top = -99; s2777Got = -1; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        if (s2777Go < 0) c.nextPlanTick = c.tickCount + 20 * 900; else if (c.nextPlanTick > c.tickCount + 20 * 60) c.nextPlanTick = c.tickCount; /* (the planner on once the run is asked, as live: it re-asks the run) */ c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2777Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2777Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) m.discard();
        if (t[0] == s2777Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 13), new ItemStack(Items.NETHERRACK, 8),
                    new ItemStack(Items.SNOWBALL, 15), new ItemStack(Items.GLOW_INK_SAC, 3), new ItemStack(Items.BONE_MEAL), new ItemStack(Items.STRING, 2), new ItemStack(Items.SPRUCE_SAPLING), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.IRON_CHESTPLATE),
                    new ItemStack(Items.SPRUCE_LOG, 15), new ItemStack(Items.TORCH, 36), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.FURNACE), new ItemStack(Items.BOW), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.RAW_IRON), new ItemStack(Items.PUFFERFISH), new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.ROTTEN_FLESH, 11), new ItemStack(Items.SPIDER_EYE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.GRAVEL, 4)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 1000; dl.get(dl.size() - 1).what = "diamond_sword, shield, diamond_helmet, diamond_chestplate, diamond_leggings, diamond_boots, flint_and_steel, bucket, diamond_pickaxe";
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 180 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow, diamond_leggings, fishing_rod";
            return true; }
        if (t[0] < s2777Built + 20) return true;
        if (t[0] == s2777Built + 20) { /* (1) the room for 13 valuable stacks */
            int due = com.claudemod.entity.life.DeathLog.valuablesDue(c), free0 = 0; for (var st0 : c.getInventory().items) if (st0.isEmpty()) free0++;
            { /* (0) at the portal before the run: room packed for the valuable stacks (his bore's rock past the run's blocks dropped) */
              String packed; try { var mth = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("packForPiles", ClaudeEntity.class); mth.setAccessible(true); var snap = new java.util.ArrayList<ItemStack>(); for (var st0 : c.getInventory().items) snap.add(st0.copy()); mth.invoke(null, c);
                  int fp = 0; for (var st0 : c.getInventory().items) if (st0.isEmpty()) fp++; int bp = com.claudemod.entity.nav.ActionPath.moveBlocks(c) - com.claudemod.entity.nav.ActionPath.spareWood(c); packed = fp + " free, " + bp + " blocks"; s2777Pack = fp >= due && bp >= 64;
                  for (int i = 0; i < snap.size(); i++) c.getInventory().items.set(i, snap.get(i)); for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(8))) e.discard(); }
              catch (ReflectiveOperationException e) { packed = "no packing before the portal"; s2777Pack = false; }
              s2777Room = "packed before the portal: " + packed + "; "; }
            com.claudemod.director.ClaudeLife.keepPileRoom(c, new net.minecraft.world.phys.Vec3(pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5));
            int blocks = com.claudemod.entity.nav.ActionPath.moveBlocks(c) - com.claudemod.entity.nav.ActionPath.spareWood(c); boolean gold = c.getInventory().countItem(Items.GOLDEN_CHESTPLATE) > 0, free1; int f1 = 0; for (var st0 : c.getInventory().items) if (st0.isEmpty()) f1++;
            s2777Room += String.format("%d valuable stacks due, %d free before, %d after; blocks kept %d; golden chestplate %s; iron chestplate %s", due, free0, f1, blocks, gold ? "kept" : "thrown", c.getInventory().countItem(Items.IRON_CHESTPLATE) > 0 ? "kept" : "thrown");
            /* (1b) his pack as it was at 09:48:36 (0 free, no junk, no rock), C's pick at his feet: makeRoom threw his gold piece "worth 5" */
            c.getInventory().clearContent();
            for (var sl : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) c.setItemSlot(sl, new ItemStack(sl == net.minecraft.world.entity.EquipmentSlot.HEAD ? Items.DIAMOND_HELMET : sl == net.minecraft.world.entity.EquipmentSlot.CHEST ? Items.DIAMOND_CHESTPLATE : sl == net.minecraft.world.entity.EquipmentSlot.LEGS ? Items.DIAMOND_LEGGINGS : Items.DIAMOND_BOOTS));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.COAL, 11), new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.STICK, 8), new ItemStack(Items.TORCH, 36), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.FURNACE), new ItemStack(Items.CHEST), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.EMERALD, 2), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.COPPER_INGOT, 5), new ItemStack(Items.RAW_IRON), new ItemStack(Items.RAW_GOLD), new ItemStack(Items.RAW_COPPER),
                    new ItemStack(Items.REDSTONE, 4), new ItemStack(Items.LAPIS_LAZULI, 6), new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.SPRUCE_LOG, 15), new ItemStack(Items.OAK_LOG, 4), new ItemStack(Items.BIRCH_LOG, 4), new ItemStack(Items.JUNGLE_LOG, 4), new ItemStack(Items.ACACIA_LOG, 4), new ItemStack(Items.DARK_OAK_LOG, 4), new ItemStack(Items.SPRUCE_PLANKS, 6), new ItemStack(Items.OAK_PLANKS, 6), new ItemStack(Items.BIRCH_PLANKS, 6), new ItemStack(Items.JUNGLE_PLANKS, 6), new ItemStack(Items.ACACIA_PLANKS, 6), new ItemStack(Items.BLAZE_ROD), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.WATER_BUCKET)}) c.getInventory().add(x); /* (his kit and stores only: no junk, no rock, his gold piece the one spare) */
            var feet = c.position(); agedItem(nl, c.blockPosition(), new ItemStack(Items.DIAMOND_PICKAXE), 180);
            com.claudemod.director.ClaudeLife.makeRoom(c, feet, new ItemStack(Items.DIAMOND_PICKAXE));
            s2777Room += "; a full pack of kit and stores, his gold piece the one spare, C's pick at his feet: golden chestplate " + (c.getInventory().countItem(Items.GOLDEN_CHESTPLATE) > 0 ? "kept" : "thrown");
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2777 room: {}", s2777Room);

            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(12))) e.discard(); /* (what he threw: gone) */
            /* (2) 0 blocks under the ledge, C's pick and bow up it */
            c.getInventory().clearContent(); /* (2) his pack as it was under the ledge at 09:48:03: 0 free slots, 0 blocks */
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.BOW), new ItemStack(Items.BUCKET), new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.COAL, 11), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.FURNACE), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLDEN_CHESTPLATE),
                    new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.PORKCHOP, 4), new ItemStack(Items.PUFFERFISH), new ItemStack(Items.RAW_IRON), new ItemStack(Items.SHIELD), new ItemStack(Items.SPRUCE_LOG, 15), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.TORCH, 36), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.WOODEN_AXE), new ItemStack(Items.WOODEN_PICKAXE), new ItemStack(Items.WOODEN_PICKAXE), new ItemStack(Items.GUNPOWDER)}) c.getInventory().add(x);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW}) agedItem(nl, pC, new ItemStack(it), 180);
            com.claudemod.entity.life.DeathLog.of(c).removeIf(d0 -> d0.at.equals(pB));
            return true; }
        if (t[0] == s2777Built + 30) { s2777Go = t[0]; String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2777 under the ledge with 0 blocks: recover_drops -> {} | queue {}", r, c.skillQueue); return true; }
        if (t[0] < s2777Built + 30) return true;
        boolean got = c.getInventory().countItem(Items.DIAMOND_PICKAXE) > 0 && c.getInventory().countItem(Items.BOW) > 1; /* (his own bow besides C's) */ s2777Top = Math.max(s2777Top, c.getBlockY());
        if (got && s2777Got < 0) s2777Got = t[0]; s2777Top = Math.max(s2777Top, c.getBlockY());
        if (!got && t[0] - s2777Go < 20 * 120) return true;
        String said = s2777Room + String.format("; under the ledge with 0 blocks: up to y %d (the ledge is y 51), C's pick and bow %s, at %s, %d block(s) on him", s2777Top, got ? "in hand " + (s2777Got - s2777Go) / 20.0 + " s on" : "not got in 120 s", c.blockPosition().toShortString(), com.claudemod.entity.nav.ActionPath.moveBlocks(c) - com.claudemod.entity.nav.ActionPath.spareWood(c));
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(!s2777Room.contains("golden chestplate thrown"), "his gold piece thrown in the Nether for pile room: " + said);
        check(s2777Pack, "through his portal without room for the valuable stacks his piles hold (the bore's rock kept past the run's blocks): " + said);
        java.util.regex.Matcher mb = java.util.regex.Pattern.compile("blocks kept (\\d+)").matcher(s2777Room); int kept = mb.find() ? Integer.parseInt(mb.group(1)) : -1;
        check(kept >= 64, "the run's blocks thrown for pile room: " + said);
        check(got, "0 blocks and a pick under C's 15-up ledge: C's pick and bow not in hand in 120 s (live: 2.5 min at 83, 42, 39 and 83, 36, 49): " + said); /* (the diagonal step up by the drop at 84, 51, 41 his plain route took and his body refused: one judgement now, Controls.diagonalDrop, stage 2778) */
        pass(stage, t, said);
        return true;
    }
    private static int s2777Built = -1, s2777Go = -1, s2777Got = -1, s2777Top = -99; private static String s2777Room = ""; private static boolean s2777Pack;

    /**
     * Stage 2779 (rehearsal s1-09de3fc6-1 on 09de3fc6, 12:55:39-12:56:51, wip/reh-s1-09de3fc6-1.log): on his way to pile B ("1m10s left
     * on them, ~50s away") with pile C open too, Clocks.pile read the youngest stack of both, C's 4 min: pileLostToWaitS said the clock
     * spares a run out and back, fight.pile never came up, three hoglin fights (fight.flee) took ~20 s; then a furnace and gunpowder of C's
     * swept up after a kill. B gone at 12:56:51. The save's Nether (w21_pileb), B 40 s and C 260 s, the plan on its way to B: his pile's clock
     * is B's, a 40 s wait loses B, and a furnace of C's 6 off waits.
     */
    private static boolean st2779(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(87, 33, 44), pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2779Built = -1; s2779Said = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2779Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2779Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) m.discard();
        if (t[0] == s2779Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_COD, 3)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 40 * 20; dl.get(dl.size() - 1).what = "diamond_sword, shield, diamond_helmet, diamond_leggings";
            var mine = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.SHIELD, Items.DIAMOND_HELMET, Items.DIAMOND_LEGGINGS}) mine.add(agedItem(nl, pB, new ItemStack(it), 40));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 260 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW}) mine.add(agedItem(nl, pC, new ItemStack(it), 260)); com.claudemod.director.ClaudeLife.ownAgain(c, mine); /* (his own, as at his death) */
            return true; }
        if (t[0] < s2779Built + 20) return true;
        if (t[0] == s2779Built + 20) {
            var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, nl); c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
            var p = com.claudemod.entity.life.Clocks.pile(c, nl); double lost = com.claudemod.director.ClaudeLife.pileLostToWaitS(c, nl, 40);
            var furn = new net.minecraft.world.entity.item.ItemEntity(nl, me.getX() - 7.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.FURNACE)); furn.setPickUpDelay(0); nl.addFreshEntity(furn);
            String skip = com.claudemod.entity.goals.WorkGoal.pickupSkip(c, furn); furn.discard();
            s2779Said = String.format("plan first %s; his pile's clock read at %s (%d s left); a 40 s wait loses ~%.0f s of it; a furnace 8 off, away from B: %s", d0 == null ? "none" : d0.at.toShortString(), p == null ? "none" : p.at().toShortString(), p == null ? -1 : p.left() / 20, lost, skip == null ? "gone for" : skip);
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2779 {}", s2779Said); return true; }
        if (t[0] < s2779Built + 25) return true;
        String said = s2779Said;
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(said.startsWith("plan first " + pB.toShortString()), "setup: the plan not on its way to B: " + said);
        check(!said.contains("his pile's clock read at none") && said.matches("(?s).*clock read at (10[0-9]|11[0-9]), 3[0-9], (6[5-9]|7[0-9]|8[0-1]).*"), "on his way to B with C open too, his pile's clock read off another pile (live: C's 4 min): " + said);
        check(!said.contains("loses ~0 s"), "a 40 s wait on the way to B with 40 s on its clock read as spared (fight.pile never came up, live 12:55:50): " + said);
        check(!said.endsWith("gone for"), "a furnace of C's 8 off gone for with B's clock running out (live 12:56:16): " + said);
        pass(stage, t, said);
        return true;
    }
    private static int s2779Built = -1; private static String s2779Said = "";
}
