package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.DeathLog;
import com.claudemod.entity.life.PortalMap;
import com.claudemod.entity.life.Skills.Step;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages on what the run back to a pile in another world needs, and when it's asked (see CoverTest for how a class of stages is hooked up). */
final class RunStages {
    private RunStages() {}

    private static final String[] RUN = {"recoverGear", "recoverGearAt", "runFoodAsk", "runFoodAskUnder", "runFoodAskPick", "runUnder"};
    private static int refused; private static boolean food, wentOn; private static String saw = "";
    private static boolean isFood(Step s) { return s != null && java.util.Set.of("obtain", "collect", "smelt", "fish", "gear_up").contains(s.skill()) && (s.skill().equals("fish") || s.skill().equals("gear_up") && s.target().equals("basic") || s.target().matches("(raw_|cooked_)?(beef|cod|salmon|porkchop|mutton|chicken|rabbit)")); }
    private static String cut(Object o) { String s = String.valueOf(o); return s.length() > 260 ? s.substring(0, 260) : s; }

    /** World 21's moment: his diamond kit in a pile ~21 s from his Nether portal, by the fortress he knows; him in iron with a gold piece, a diamond sword and a shield; his overworld portal at {@code ow}. */
    private static void world21(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, BlockPos at, BlockPos ow) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos in = new BlockPos(14100, 60, 10400), pile = in.offset(95, 3, 0);
        ClaudeBodyTest.hStart(c, h, level, mock, at); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getFoodData().setSaturation(2); for (String k : RUN) c.attempts.counters.remove(k); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runAsk:"));
        c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 64)}) c.getInventory().add(x);
        c.playerGoal = "beat the ender dragon"; c.ironSetMade = true; c.lastStep = null; com.claudemod.entity.life.Atlas.note(c, nl, "fortress", pile.offset(12, 0, 62));
        PortalMap.net(c).portals.clear(); PortalMap.note(c, PortalMap.OW, ow, "him", "lit"); PortalMap.note(c, PortalMap.NETHER, in, "him", "lit");
        var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
        for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD, Items.SHIELD, Items.BOW}) fell.add(new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(it)));
        DeathLog.reset(c); DeathLog.died(c, nl, pile, fell); var dl = DeathLog.of(c); var d = dl.get(dl.size() - 1); d.threat = 3; d.hit = 8; com.claudemod.director.Kit.forgetFoodAsk(c);
    }
    private static void done(ClaudeEntity c, ServerLevel level, BlockPos at) {
        PortalMap.net(c).portals.clear(); DeathLog.reset(c); c.ironSetMade = false; for (String k : RUN) c.attempts.counters.remove(k); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runAsk:")); c.setLastDeathLocation(java.util.Optional.empty()); c.justRespawned = false; c.recoverPending = false;
        ClaudeBodyTest.hEnd(c, level, at); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.TripPlan.aim(c, null); com.claudemod.entity.life.TripPlan.firstPile(c, level); // (world21's fortress off his book, his run's aim off; no pile on file now: his run's plan ends with them. Left on, the next stage's run was "re-aimed" from this one's pile in the middle of its prep; stage 1872 in a batch, 12-16 00:15:25)
    }

    /**
     * World 21 rehearsed 12-15 21:18-21:31 (wip/reh-run1-0e98.log), his pile in the Nether, portal #7 170 off and 80 under the ground.
     * 2446: up on the land at 20 HP, food 20, one cooked cod on him, a rod and a pond by him: "on as he is", and at the portal's level "needs obtain cooked_cod first
     * (hunger 17, no meal)", 60 back up, fishing, 60 down, 7.5 min. Here: the food before he goes down, for the whole trip; with enough on him, straight on.
     * 2447: at the portal's level by night, 20 HP, hunger 16, no meal, cows he knows of 60 over him: "needs obtain cooked_beef first", "failed: it's night and I'm down my mine",
     * the portal again, the same need, in one second till the loop guard dropped the portal's step. Here: no food trip, on to the portal within 5 s, its step kept.
     * 2448: the same shape in another need: no pickaxe, and no wood for one: asked for once at the portal, not got, and on without it.
     * 2449: the food asked for, then thrown out of his queue by the late "respawned: going back for his things first" (21:14:19), and "asked 38 s ago, this is what came of it" (21:14:39). Here: asked for again.
     */
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int n = stage[0]; BlockPos o = n == 2447 ? new BlockPos(57612, 24, 53812) : h.absolutePos(new BlockPos(8, 2, 8)), ow = n == 2447 ? o.offset(30, -10, 10) : o.offset(170, -80, 0);
        if (n == 2447 && (t[0] == 1 || t[0] % 10 == 0)) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); refused = 0; food = wentOn = false; saw = ""; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            if (n == 2447) for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -14, -16), o.offset(38, 60, 18))) level.setBlock(q, (q.getY() > o.getY() + 50 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            if (n == 2447) for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(6, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            world21(c, h, level, mock, o, ow);
            if (n == 2446 || n == 2449) { for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.WATER.defaultBlockState(), 2); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.attempts.counters.put("searchT", 20 * 1210); c.attempts.counters.put("searchF", 80); } // (his search's record there: a herd priced at 810 s)
            return true; }
        if (n == 2448) { // (asked at the portal, and again with nothing come of it)
            if (t[0] != 20) return true; c.getInventory().clearContent(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 8)}) c.getInventory().add(x);
            String[] r = new String[2]; for (int k = 0; k < 2; k++) { c.tasks.clear(); c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1)); r[k] = cut(com.claudemod.director.ClaudeLife.gearFirstNow(c, level, new Step("enter_portal", "", 1), true)); }
            done(c, level, o); ClaudeBodyTest.check(r[0].contains("pickaxe"), "no pickaxe on him at the portal: none asked for (" + r[0] + ")");
            ClaudeBodyTest.check(r[1].equals("null"), "the pickaxe asked for and not got: the portal held up for it again: " + r[1]); ClaudeBodyTest.pass(stage, t, r[0] + "; then on without it"); return true; }
        if (n == 2446) { // (the question itself, twice: short of the trip's food, and not)
            if (t[0] != 20) return true;
            String[] r = new String[2], q = new String[2]; boolean[] ate = new boolean[2];
            for (int k = 0; k < 2; k++) { c.skillQueue.clear(); c.tasks.clear(); c.getInventory().add(new ItemStack(Items.COOKED_COD, k == 0 ? 1 : 12)); c.skillQueue.add(new Step("recover_drops", "", 1)); com.claudemod.director.Kit.forgetFoodAsk(c); for (String key : RUN) c.attempts.counters.remove(key);
                c.getFoodData().setSaturation(2.4f); r[k] = com.claudemod.director.ClaudeLife.gearFirstNow(c, level, new Step("enter_portal", "", 1), true); q[k] = cut(c.skillQueue); ate[k] = c.skillQueue.stream().anyMatch(RunStages::isFood); }
            done(c, level, o);
            ClaudeBodyTest.check(ate[0], "20 HP, food 20, one cod on him, 170 and 80 down to the portal, a rod and a pond by him: on without the trip's food (" + cut(r[0]) + "; queue " + q[0] + ")");
            ClaudeBodyTest.check(!ate[1], "13 cod on him: held up for food (" + cut(r[1]) + "; queue " + q[1] + ")"); ClaudeBodyTest.pass(stage, t, "food here first: " + cut(r[0])); return true; }
        if (t[0] == 20) {
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null;
            if (n == 2447) { level.setDayTime(14000); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(0);
                try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("animalsSeen"); m.setAccessible(true); @SuppressWarnings("unchecked") var seen = (java.util.Map<java.util.UUID, BlockPos>) m.invoke(null); seen.put(c.getUUID(), o.offset(20, 51, 0)); } catch (ReflectiveOperationException ex) { throw new RuntimeException(ex); } }
            if (n == 2449) { c.getFoodData().setFoodLevel(14); c.getFoodData().setSaturation(0); c.skillQueue.add(new Step("obtain", "cooked_cod", 5)); int now = level.getServer().getTickCount(); for (String k : new String[] {"runFoodAsk", "recoverGear"}) c.attempts.counters.put(k, now); c.attempts.counters.put("runFoodAskUnder", 0);
                c.setLastDeathLocation(java.util.Optional.of(net.minecraft.core.GlobalPos.of(net.minecraft.world.level.Level.OVERWORLD, o.offset(40, 0, 40)))); c.justRespawned = true; c.tasks.add(new Task.Wait(60, false)); }
            else { c.skillQueue.add(new Step("enter_portal", "", 1)); c.skillQueue.add(new Step("recover_drops", "", 1)); }
            return true; }
        if (t[0] < 22) return true;
        String now = "last " + c.lastStep + ", queue " + cut(c.skillQueue) + ", doing " + c.currentTask; if (saw.length() < 600 && !saw.contains(String.valueOf(c.lastStep))) saw += c.lastStep + "; ";
        if (n != 2449 && t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        boolean portal = c.lastStep != null && c.lastStep.skill().equals("enter_portal") || c.skillQueue.stream().anyMatch(s -> s.skill().equals("enter_portal"));
        if (isFood(c.lastStep) || c.skillQueue.stream().anyMatch(RunStages::isFood)) food = true; if (!portal) refused++; String line = String.valueOf(c.lastSkillLine);
        if (portal && c.lastStep != null && c.lastStep.skill().equals("enter_portal") && line.contains("walking to portal")) wentOn = true;
        if (n == 2449 ? t[0] < 60 : !wentOn && t[0] < 20 + 20 * 5 || wentOn && t[0] < 60) return true;
        boolean ate = food, on = wentOn; int lost = refused; String how = (t[0] - 20) / 20.0 + " s: steps " + saw + now; done(c, level, o); if (n == 2447) com.claudemod.director.Kit.forgetFoodAsk(c);
        if (n == 2449) { ClaudeBodyTest.check(ate, "the run's food thrown out of his queue by the respawn, and never asked again: " + how); ClaudeBodyTest.pass(stage, t, "asked again: " + how); return true; }
        ClaudeBodyTest.check(!ate, "20 HP, hunger 16, the portal 30 off, by night under 50 of rock: off for food, " + how);
        ClaudeBodyTest.check(on && lost == 0, "20 HP at the portal's level, the portal's step " + (lost > 0 ? "gone from his queue" : "never begun") + ": " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int hurtT, hurtAt, hurtShelters, hurtPortal; private static float hurtWent; private static Step hurtWas; private static String hurtNight = ""; private static boolean hurtKept;
    /**
     * The coordinator 12-15: "At 5 HP with nothing to eat, make sure a refusal leads somewhere (shut in and heal, or food), not to a portal step that asks again."
     * At the portal's level by night, 5 HP. 2453: hunger 18 and 3 cooked cod: "as he is" counted the healing and nothing had him sit for it; here shut in till he's
     * 14 HP at least, then on to the portal within 90 s. 2454: hunger 14 and nothing to eat, none to be had in the dark: shut in till first light, the 60 s of it watched:
     * the portal's step and recover_drops wait in his queue, never walked at, two goes at a cover at most; then it's day: out, and the food asked for within 30 s, the run behind it.
     */
    static boolean hurt(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean meal = stage[0] == 2453; BlockPos o = new BlockPos(57612, 24, 54612), ow = o.offset(30, -10, 10);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); hurtT = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -14, -16), o.offset(38, 60, 18))) level.setBlock(q, (q.getY() > o.getY() + 50 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(6, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            world21(c, h, level, mock, o, ow); return true; }
        if (t[0] == 20) { level.setDayTime(14000); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null; c.setHealth(5); c.getFoodData().setFoodLevel(meal ? 18 : 14); c.getFoodData().setSaturation(0); if (meal) c.getInventory().add(new ItemStack(Items.COOKED_COD, 3));
            c.skillQueue.add(new Step("enter_portal", "", 1)); c.skillQueue.add(new Step("recover_drops", "", 1)); hurtT = t[0]; hurtAt = -1; hurtShelters = hurtPortal = 0; hurtWas = null; return true; }
        if (hurtT < 0) return true; int s = t[0] - hurtT; if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        if (c.lastStep != hurtWas) { hurtWas = c.lastStep; if (hurtWas != null && hurtWas.skill().equals("shelter")) hurtShelters++; }
        boolean kept = c.lastStep != null && c.lastStep.skill().equals("enter_portal") || c.skillQueue.stream().anyMatch(x -> x.skill().equals("enter_portal") || x.skill().equals("recover_drops"));
        if (hurtAt < 0 && c.lastStep != null && c.lastStep.skill().equals("enter_portal") && String.valueOf(c.lastSkillLine).contains("walking to portal")) { hurtAt = s; hurtWent = c.getHealth(); }
        if (!meal && s == 20 * 60 && hurtAt < 0) { hurtNight = "by night " + hurtShelters + " shelter step(s), doing " + c.currentTask + ", run kept " + kept; hurtKept = kept && c.currentTask instanceof Task.Wait; level.setDayTime(1000); }
        boolean fed = !meal && s > 20 * 60 && (isFood(c.lastStep) || c.skillQueue.stream().anyMatch(RunStages::isFood));
        if (hurtAt < 0 && !fed && s < 20 * 90) return true;
        String how = s / 20.0 + " s: health " + c.getHealth() + ", off to the portal " + (hurtAt < 0 ? "never" : "at " + hurtAt / 20.0 + " s with " + hurtWent) + ", " + hurtShelters + " shelter step(s), last " + c.lastStep + " \"" + cut(c.lastSkillLine) + "\", queue " + cut(c.skillQueue) + ", doing " + c.currentTask; float went = hurtAt < 0 ? -1 : hurtWent; int covers = hurtShelters; hurtT = -1;
        if (meal) { done(c, level, o); ClaudeBodyTest.check(went >= 14, "5 HP with 3 cod on him: not healed first and on: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        done(c, level, o); com.claudemod.director.Kit.forgetFoodAsk(c); how = hurtNight + "; " + how;
        ClaudeBodyTest.check(went < 0, "5 HP and nothing to eat: off to the portal: " + how); ClaudeBodyTest.check(covers >= 1 && covers <= 2 && hurtKept, "5 HP and nothing to eat: not shut in once for the night with the run kept: " + how); ClaudeBodyTest.check(fed && kept, "it's day: no food asked for, or the run gone from his queue: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    /**
     * Stage 2458: 5 HP, hunger 14, nothing to eat, the run's food asked for a minute ago in the night under the ground and not got; now it's day.
     * Its price says food first again (the day changed it), the step's own ten minutes said "tried 61 s ago and not got", and recover_drops
     * failed with the pile waiting (stage 2454 in a batch, 12-15 23:09:39). Here: the food asked for again, the run behind it.
     */
    static boolean again(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 24, 54612), ow = o.offset(30, -10, 10);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -14, -16), o.offset(38, 60, 18))) level.setBlock(q, (q.getY() > o.getY() + 50 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(6, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            world21(c, h, level, mock, o, ow); return true; }
        if (t[0] == 20) { level.setDayTime(1000); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null; c.setHealth(5); c.getFoodData().setFoodLevel(14); c.getFoodData().setSaturation(0);
            var dn = DeathLog.next(c, "overworld"); ClaudeBodyTest.check(dn != null, "setup: no pile of his pending"); int was = level.getServer().getTickCount() - 20 * 60;
            c.attempts.counters.put("recoverGear", was); c.attempts.counters.put("recoverGearAt", dn.at.hashCode()); c.attempts.counters.put("runFoodAsk", was); c.attempts.counters.put("runFoodAskUnder", 3);
            for (String f : new String[] {"beef", "cod", "salmon", "chicken", "porkchop", "mutton"}) c.attempts.counters.put("runAsk:obtain cooked_" + f, was);
            c.skillQueue.add(new Step("recover_drops", "", 1)); return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        boolean fed = isFood(c.lastStep) || c.skillQueue.stream().anyMatch(RunStages::isFood), kept = c.skillQueue.stream().anyMatch(x -> x.skill().equals("recover_drops")), no = String.valueOf(c.lastSkillLine).contains("still needs");
        if (!(fed && kept) && !no && t[0] < 20 + 20 * 15) return true;
        String how = (t[0] - 20) / 20.0 + " s: \"" + cut(c.lastSkillLine) + "\", queue " + cut(c.skillQueue); done(c, level, o); com.claudemod.director.Kit.forgetFoodAsk(c);
        ClaudeBodyTest.check(fed && kept && !no, "its food asked for in the night and not got, now it's day: not asked for again with the run behind it: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    /** Stage 2456: no armor on, his pile waiting, recover_drops queued, a zombie and a skeleton by him under the ground: the fight's price looked at the pile, the pile at its run, the run at the ways out, they at the caves, and the caves at the fight's price, till the stack ran out and the game with it (stage 2439 in a batch, 12-15 22:41:41). Here: a price. */
    static boolean odds(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 24, 54612);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -14, -16), o.offset(38, 60, 18))) level.setBlock(q, (q.getY() > o.getY() + 50 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(10, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            world21(c, h, level, mock, o, o.offset(30, -10, 10)); c.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY); c.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY); level.setDayTime(14000); DeathLog.reset(c);
            for (int k = 0; k < 2; k++) { var m = (net.minecraft.world.entity.Mob) (k == 0 ? net.minecraft.world.entity.EntityType.ZOMBIE : net.minecraft.world.entity.EntityType.SKELETON).create(level); m.setNoAi(true); m.moveTo(o.getX() + 5.5 + 2 * k, o.getY(), o.getZ() + 0.5, 90, 0); if (k == 1) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); level.addFreshEntity(m); }
            return true; }
        if (t[0] < 20) return true;
        var them = com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(32), m -> m.isAlive());
        if (them.size() < 2) { c.tasks.clear(); c.currentTask = null; c.getLookControl().setLookAt(o.getX() + 6.5, o.getY() + 1.5, o.getZ() + 0.5); ClaudeBodyTest.check(t[0] < 120, "setup: he knows of " + them.size() + " of the 2 by him after 5 s"); return true; } // (his senses take a moment after the move: none known at tick 20 in a batch)
        BlockPos at = o.offset(34, -8, 12); var ov = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); // (his pile now, the mobs known already: its way is priced once and kept 30 s)
        for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.ENDER_EYE}) ov.add(new net.minecraft.world.entity.item.ItemEntity(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, new ItemStack(it)));
        DeathLog.died(c, level, at, ov); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1));
        String r = c.work.fleeOddsForTest(them.get(0)); done(c, level, o); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
        ClaudeBodyTest.pass(stage, t, r); return true;
    }

    /** Stage 2457: his shaft's wait two under the grass (a block over him, the night's hold) has the shape of his covered pit from before a restart, and was taken for one: a 20 s wait, the lid dug, a pillar of whatever he had, a spruce log left showing at the shaft's top (stage 2433 in a batch, 12-15 23:11:47). Here: the shaft stays a shaft, and he's out on the grass. */
    static boolean pit(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57900, 90, 54900);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -4, -6), o.offset(6, 12, 6))) level.setBlock(q, (q.getY() > o.getY() + 2 ? Blocks.AIR : q.getY() == o.getY() + 2 ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(), 2 | 16);
            level.setBlock(o, Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2); level.setDayTime(6000);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 13)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 20.5, 0f, 0f);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.tasks.add(new Task.Wait(60, false)); c.tasks.add(new Task.Shaft(o, o.getY() + 3)); return true; }
        if (t[0] < 12) return true;
        boolean pit = c.currentTask instanceof Task.Wait w0 && w0.ticks() == 400 || c.tasks.stream().anyMatch(x -> x instanceof Task.Wait w1 && w1.ticks() == 400);
        if (pit || t[0] >= 10 + 20 * 20 || c.getY() >= o.getY() + 3) { String at = c.blockPosition().toShortString() + ", " + (t[0] - 10) / 20.0 + " s, doing " + c.currentTask + ", then " + c.tasks; done(c, level, o);
            ClaudeBodyTest.check(!pit, "his shaft's wait two under the grass taken for a covered pit: " + at); ClaudeBodyTest.check(c.getY() >= o.getY() + 3, "not out of his shaft in 20 s: " + at);
            ClaudeBodyTest.pass(stage, t, "the shaft's wait under the grass no covered pit: out at " + at); }
        return true;
    }

    /** Stage 2459: shut in his cell on a cave's floor at 20 HP, a skeleton he knows of in the cave: the way up from in here is his lid dug and a pole through the cave's air, in its line. Its price was the fight's (caveS: "passed or fought, the cheaper"), "up to the surface ~153 s" with a wooden sword against hold's 300, and he was shot off the pole (stage 2439 in a batch, 12-15 23:53:15). Here: that way up costs the same whatever sword he has. */
    static boolean pole(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57900, 30, 55300);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -4, -8), o.offset(10, 36, 8))) level.setBlock(q, (q.getY() > o.getY() + 30 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -3), o.offset(6, 4, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(o.below(), Blocks.BEDROCK.defaultBlockState(), 2); // (his cell's floor no rock to go down into: the columns reached under his floor are stage 2535's, this one is the cave way's price)
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.WOODEN_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(15000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            var m = net.minecraft.world.entity.EntityType.SKELETON.create(level); m.setNoAi(true); m.moveTo(o.getX() + 2.5, o.getY(), o.getZ() + 1.5, 90, 0); /* (2 off his cell, as 2439's stood: in his sword's reach by the count, his own wall between them) */ m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setPersistenceRequired(); level.addFreshEntity(m); return true; }
        if (t[0] < 20) return true;
        var them = com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(32), m -> m.isAlive());
        if (them.isEmpty()) { c.tasks.clear(); c.currentTask = null; c.getLookControl().setLookAt(o.getX() + 2.5, o.getY() + 1.5, o.getZ() + 1.5); ClaudeBodyTest.check(t[0] < 120, "setup: he knows of none in the cave after 5 s"); return true; }
        var cob = Blocks.COBBLESTONE.defaultBlockState(); java.util.List<BlockPos> cell = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { cell.add(o.relative(d)); cell.add(o.relative(d).above()); } cell.add(o.above(2));
        for (BlockPos p : cell) { level.setBlock(p, cob, 2); com.claudemod.entity.life.TempLedger.placed(c, level, p, cob, Blocks.AIR.defaultBlockState()); } // (his cell and its lid, the cave's air over it)
        c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); // (back in it: at the sight of the skeleton he may be a step toward it before these walls stand, one of them in his own cell; run after 2472, 12-16 00:31:43)
        var a = com.claudemod.entity.nav.WaysOut.shaft(c, level);
        c.getInventory().clearOrCountMatchingItems(x -> x.is(Items.WOODEN_SWORD), -1, c.inventoryMenu.getCraftSlots()); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        var b = com.claudemod.entity.nav.WaysOut.shaft(c, level); String how = a == null || b == null ? "no way up priced (" + a + ", " + b + ")" : a.seen() + " cell(s) of it open cave, from " + a.foot().subtract(o).toShortString() + " of his cell: ~" + Math.round(a.s()) + " s with a wooden sword, ~" + Math.round(b.s()) + " s with a diamond sword and a shield (the time alone ~" + Math.round(a.time()) + " s)";
        com.claudemod.entity.life.TempLedger.reset(c); done(c, level, o); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(32))) m.discard();
        ClaudeBodyTest.check(a != null && b != null && a.seen() > 0 && a.foot().equals(o), "setup: the way up from in his cell through the cave over it: " + how);
        ClaudeBodyTest.check(Math.abs(a.s() - b.s()) < 1, "a pole through the cave's air in a skeleton's line priced as a fight with it: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int turnT;
    /**
     * Stage 2472: the run's prep in hand (a diamond pick from his chest's diamonds, its recover_drops behind it) as his plan's first stop turns,
     * the pile it was made for no longer on file. The 5 s re-aim cleared his tasks, dropped the chest fetch and put recover_drops first, which
     * read its own prep as "tried 0 s ago and not got" and failed (stage 1872 in a batch, 12-16 00:15:25). Here: stage 1872's ground, a plan
     * for a pile that's gone, the run queued 13 ticks before the re-aim's tick: the pick made, never "still needs".
     */
    static boolean turned(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57900, 140, 55700), chest = o.offset(4, 0, 3), table = o.offset(5, 0, 3), pile = o.offset(-1000, -104, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); turnT = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(1000); for (String k : RUN) c.attempts.counters.remove(k); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runAsk:")); DeathLog.reset(c);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(8, 4, 6))) level.setBlock(q, (q.getY() == o.getY() - 2 ? Blocks.STONE : q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2);
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2); level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity ce) ce.setItem(0, new ItemStack(Items.DIAMOND, 9));
            c.myStations.add(chest); c.myStations.add(table); c.storageChests.add(chest); com.claudemod.entity.life.ChestLedger.look(c, level, chest); c.gatherForCraftTick = -100000; c.expandTicks.clear();
            c.getInventory().add(new ItemStack(Items.OAK_LOG, 5)); return true; }
        if (t[0] < 30) return true;
        if (turnT < 0) { if (c.tickCount % 100 != 90) return true; /* (the re-aim's tick is 3 in 100: 13 ticks into the prep) */
            ClaudeBodyTest.check(!level.isPositionEntityTicking(pile), "setup: the pile's chunk is entity-ticking");
            for (BlockPos p : new BlockPos[] {pile.offset(0, 0, 300), pile}) { var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.ENDER_EYE, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_PICKAXE}) fell.add(new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(it)));
                if (p == pile) DeathLog.reset(c); /* (the first: planned for, then gone from his file) */ DeathLog.died(c, level, p, fell); if (p != pile) ClaudeBodyTest.check(com.claudemod.entity.life.TripPlan.firstPile(c, level) != null, "setup: no plan for the first pile"); }
            c.tasks.clear(); c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1)); if (stage[0] == 2481) { c.lastStep = new Step("store", "", 1); c.tasks.add(new Task.Wait(60, false)); } /* (2481: a step of his own in hand, not the prep's: World 21 rehearsed 12-16 01:15:54, "re-aimed" with "step: store" in hand, his pillar half down, "dropping the current task (Break) at TripPlan.java:305") */ turnT = t[0]; return true; }
        boolean got = c.getInventory().countItem(Items.DIAMOND_PICKAXE) > 0, no = String.valueOf(c.lastSkillLine).contains("still needs");
        boolean other = stage[0] == 2481, kept = c.lastStep != null && c.lastStep.skill().equals("store") && (c.currentTask instanceof Task.Wait || c.tasks.stream().anyMatch(x -> x instanceof Task.Wait));
        if (other ? t[0] - turnT < 25 : !got && !no && t[0] - turnT < 20 * 60) return true;
        String how = (t[0] - turnT) / 20.0 + " s: \"" + cut(c.lastSkillLine) + "\", queue " + cut(c.skillQueue) + (other ? ", the step in hand " + (c.lastStep == null ? "none" : c.lastStep.skill()) + ", doing " + c.currentTask : ""); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
        c.myStations.clear(); c.storageChests.clear(); com.claudemod.entity.life.ChestLedger.reset(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(8, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); done(c, level, o);
        if (other) ClaudeBodyTest.check(kept, "his plan's first stop turned with a step of his ahead of the run (store, its recover_drops behind it), and the step was cut: " + how); else ClaudeBodyTest.check(got && !no, "his plan's first stop turned while the run's prep was in hand, and the prep went with it: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int backT; private static double backMin;
    /** Stage 2455 (World 21 rehearsed 12-15 21:29:23-21:29:30): off to the portal, 16 cells back down the cave he'd come along for one cobblestone of his box, past the zombies there. Here: that tunnel, the block 14 behind him; he goes on, the block stays. */
    static boolean back(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 30, 55012), to = o.offset(44, 0, 0), his = o.offset(-14, 0, 1);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); backT = -1; com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-18, -4, -6), o.offset(48, 40, 6))) level.setBlock(q, (q.getY() > o.getY() + 36 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, 0, -1), to.offset(0, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(x); return true; }
        if (t[0] == 30) { c.teleportTo(level, his.getX() + 1.5, o.getY(), o.getZ() + 0.5, 90f, 0f); level.setBlock(his, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, his, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f);
            ClaudeBodyTest.check(com.claudemod.entity.life.TempLedger.has(c, his), "setup: his block not booked"); c.tasks.clear(); c.currentTask = null; c.tasks.add(new Task.GoTo(to, 1.5)); backT = t[0]; backMin = 0; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (backT < 0 || t[0] <= backT) return true;
        backMin = Math.min(backMin, c.getX() - o.getX()); boolean there = c.blockPosition().distSqr(to) <= 5; if (!there && t[0] - backT < 20 * 30) return true;
        String how = (t[0] - backT) / 20.0 + " s, " + String.format("%.1f", -backMin) + " back at most, at " + c.blockPosition().subtract(o).toShortString(); double back = backMin; backT = -1; com.claudemod.entity.life.TempLedger.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o);
        ClaudeBodyTest.check(back > -3, "back through the caves for one cobblestone: " + how); ClaudeBodyTest.check(there, "never there: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int caveT, caveHits, caveFight; private static float caveLow, caveWas;
    /**
     * Stage 2450 (World 21 rehearsed 12-15 21:29:30-21:29:56, wip/reh-run1-0e98.log): in the portal's cave, the portal 44 off and 30 down, "on toward it through the rock ~138 s (86 digs"
     * chosen, and his walker went along the open cave on the same line: two zombies and a skeleton, 20 -> 12 HP in 26 s, a box again. Here: that cave, eight of them 15-22 off on the line ("8 about", 21:19:37), his walk to a cell in
     * the rock 44 off and 16 down: down under the floor and shut behind him, there with 4 HP lost at most. 2451: nothing in it and well fed: on through it, there in 45 s.
     * 2452: three of them in it, 20 HP and well fed, a diamond sword and a shield: a fight he wins on the way, not "~2646 s" and a tunnel: there in 45 s over 12 HP. Known red, out of the gate: the skeleton approach (the last skeleton 6-10 off, he closes on it at ~0.15 blocks a second behind his shield: the fight 21-120 s in 9 games of 21 on main and here alike, 12-16 00:36-01:05).
     */
    static boolean cave(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 30, 54212), to = o.offset(40, -16, 10);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); caveT = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -20, -14), o.offset(48, 40, 18))) level.setBlock(q, (q.getY() > o.getY() + 36 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -8), o.offset(30, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); for (int y = 0; y <= 1; y++) level.setBlock(to.above(y), Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 64)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) {
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) m.discard();
            boolean none = stage[0] != 2450; c.setHealth(20); c.getFoodData().setFoodLevel(none ? 20 : 16); c.getFoodData().setSaturation(none ? 10 : 0); c.tasks.clear(); c.currentTask = null; c.tasks.add(new Task.GoTo(to, 1.2));
            var kinds = new net.minecraft.world.entity.EntityType<?>[] {net.minecraft.world.entity.EntityType.ZOMBIE, net.minecraft.world.entity.EntityType.SKELETON}; int[][] at = {{15, -5}, {20, 3}, {16, 5}, {20, -3}, {18, -2}, {22, 0}, {19, 2}, {17, 6}};
            for (int k = 0; k < (none ? stage[0] == 2452 ? 3 : 0 : 8); k++) { var m = (net.minecraft.world.entity.Mob) kinds[k == 1 || k == 3 || k == 5 ? 1 : 0].create(level); m.moveTo(o.getX() + at[k][0] + 0.5, o.getY(), o.getZ() + at[k][1] + 0.5, 90, 0); if (k == 1 || k == 3 || k == 5) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setPersistenceRequired(); level.addFreshEntity(m); }
            caveT = t[0]; caveHits = caveFight = 0; caveLow = caveWas = 20; return true; }
        if (caveT < 0 || t[0] <= caveT) return true;
        float hp = c.isAlive() ? c.getHealth() : 0; if (hp < caveWas - 0.1f) caveHits++; if (c.currentTask instanceof Task.Attack) caveFight++; caveWas = hp; caveLow = Math.min(caveLow, hp); boolean there = c.blockPosition().distSqr(to) <= 4;
        if (hp > 0 && !there && t[0] - caveT < 20 * 120) return true;
        String how = (t[0] - caveT) / 20.0 + " s, at " + c.blockPosition().subtract(o).toShortString() + " of " + to.subtract(o).toShortString() + ", " + caveHits + " hit(s), " + caveFight / 20.0 + " s of it fighting, lowest " + caveLow + ", doing " + c.currentTask;
        int was = caveT; caveT = -1; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        ClaudeBodyTest.check(hp > 0 && there, "never there: " + how); ClaudeBodyTest.check(caveLow >= (stage[0] == 2452 ? 12 : 16), "through the cave among them: " + how); ClaudeBodyTest.check(stage[0] == 2450 || t[0] - was <= 20 * 45, "little or nothing in the cave and slow through it: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int s2477Seen; private static String s2478Said = "", s2478Goal; private static int s2478Circle, s2478Kit; private static BlockPos s2478P0;
    /** Stage 2477 (World 21 rehearsed 12-16 01:19:11-01:20:19, wip/reh-trace-1.log: 16 food points on him for a run of 49, "food first ~125 s (3 cooked_cod ...)", "obtain cooked_cod x3 -> collect cod 3, smelt cooked_cod 3", the rod's catch 2 salmon and a pufferfish, "smelt cooked_cod x3 -> nothing on me smelts into cooked_cod yet", and on to the portal at hunger 12 with the salmon raw in his pack). The ask is food points; its cooking step named one fish. Here: 2 raw salmon and that pufferfish on him, his furnace by him, the step "smelt cooked_cod x3": the salmon cooked within 40 s. */
    static boolean cooks(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), fp = o.offset(2, 0, 0);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, o); level.setBlock(fp, Blocks.FURNACE.defaultBlockState(), 3); c.myStations.add(fp); s2477Seen = 0;
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.SALMON, 2), new ItemStack(Items.PUFFERFISH), new ItemStack(Items.SPRUCE_PLANKS, 8)}) c.getInventory().add(x);
            c.skillQueue.add(new Step("smelt", "cooked_cod", 3)); return true; }
        s2477Seen = Math.max(s2477Seen, c.getInventory().countItem(Items.COOKED_SALMON)); if (s2477Seen < 2 && t[0] < 10 + 20 * 40) return true;
        String how = (t[0] - 10) / 20.0 + " s, " + s2477Seen + " cooked salmon and " + c.getInventory().countItem(Items.SALMON) + " raw on him, his last step: " + cut(c.lastSkillLine) + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.myStations.remove(fp); level.setBlock(fp, Blocks.AIR.defaultBlockState(), 3); ClaudeBodyTest.hEnd(c, level, o);
        ClaudeBodyTest.check(s2477Seen >= 2, "asked to cook cod with 2 raw salmon on him, his furnace by him: the salmon not cooked: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2478 (the same rehearsal, 01:13:18: 0 meals down the cave at night, his kit short of flint and steel: "kit first, before strip_mine: missing flint_and_steel, stone_pickaxe -> strip_mine iron_ore 1, smelt iron_ingot 1, craft flint_and_steel 1", and that strip_mine iron_ore asked the kit again, 8 times in 0.3 s till "round in circles ... stopping that"; three times that minute, his way up dropped each time). A need asked once: the kit's own errand is not asked the kit again. Here: under the ground at night with no food, the dragon run's kit short of flint and steel, the step "strip_mine iron_ore": it digs, the kit asked at most once. Stage 2483 (rehearsed 12-16 03:43:17-03:44:10: "gear_up run -> missing shield: ..., strip_mine iron_ore 1, smelt iron_ingot 1, ..., craft shield 1", and "kit first, before strip_mine: missing flint_and_steel, stone_pickaxe" went in front of it: the run's ingot made a flint and steel, its second strip_mine ended "done: already have 7 raw_iron" and the plan was thought again, no shield, "the pile keeps (other work first)", 4 min 30 s of diamonds and fishing): the same step with recover_drops queued behind it is the run's prep, the trip kit not asked at all. */
    static boolean errand(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 24, 54212);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -6, -8), o.offset(8, 14, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(1, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.FLINT), new ItemStack(Items.SPRUCE_LOG, 16), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.TORCH, 32)}) c.getInventory().add(x);
            s2478Goal = c.playerGoal; s2478P0 = com.claudemod.director.ClaudeLife.hisPortal.get(c.getUUID()); c.playerGoal = "beat the ender dragon"; c.ironSetMade = true; com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), o.offset(40, 30, 0)); com.claudemod.director.Kit.forgetFoodAsk(c);
            s2478Said = ""; s2478Circle = 0; s2478Kit = 0; c.lastSkillLine = ""; c.skillQueue.add(new Step("strip_mine", "iron_ore", 1)); if (stage[0] == 2483) c.skillQueue.add(new Step("recover_drops", "", 1)); return true; }
        String line = String.valueOf(c.lastSkillLine); if (!line.equals(s2478Said)) { if (line.contains("round in circles") || line.contains("going round")) s2478Circle++; if (line.contains("kit first")) s2478Kit++; s2478Said = line; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2478 {} s: {} | queue {}", (t[0] - 10) / 20.0, cut(line), c.skillQueue.stream().map(s -> s.skill() + " " + s.target()).toList()); }
        long again = c.skillQueue.stream().filter(s -> s.skill().equals("strip_mine") && s.target().equals("iron_ore")).count(); String fr = c.failReason.get("strip_mine");
        if (t[0] < 10 + 20 * 5 && again <= 2 && s2478Circle == 0 && (fr == null || !fr.contains("circles"))) return true;
        String how = (t[0] - 10) / 20.0 + " s, the kit asked " + s2478Kit + " time(s), " + again + " strip_mine iron_ore step(s) queued, its failure " + cut(fr) + ", his last step: " + cut(line) + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.failReason.remove("strip_mine"); c.playerGoal = s2478Goal; c.ironSetMade = false; if (s2478P0 == null) com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); else com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), s2478P0);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -6, -8), o.offset(8, 14, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        ClaudeBodyTest.check(s2478Circle == 0 && again <= 2 && (fr == null || !fr.contains("circles")), "strip_mine iron_ore for his kit's flint and steel asked the kit again and again: " + how); ClaudeBodyTest.check(s2478Kit <= 1, "the kit asked " + s2478Kit + " times of its own errand: " + how); ClaudeBodyTest.check(stage[0] != 2483 || s2478Kit == 0, "the trip kit asked inside the run's prep (recover_drops queued behind the step): " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static void ticket(ServerLevel l, BlockPos p) { l.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(p), 2, p); }
    /** Stages 2484-2486, World 21's Nether leg rehearsed 12-16 03:51:54-03:53:36 (wip/reh-trace-2.log): out of portal #8 with 1m53s on his diamond set 116 off, there 14 s too late. */
    static boolean leg(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return stage[0] == 2484 ? seam(stage, t, c, h, level, mock) : stage[0] == 2485 ? tidy(stage, t, c, h, level, mock) : round(stage, t, c, h, level, mock); }
    /** Stage 2484: his trail there is two walks with his death between them: in from far off to where he died (pile B), then out of the portal to pile C, passing 12 off B. NetherRoute.trail read it by index, nearest cell to nearest cell, across the death's jump: "a gap", null, no line, and the walk was a search through rock ("no whole way in the budget (searched 12001 nodes)", ~103 s) where the trip plan priced "his trail 103 cells, 33 blocks of ground he hasn't walked", ~57 s. Here: his route from the portal to B goes along his second walk as far as it helps, nothing dug on it. */
    private static boolean seam(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(3900, 100, 3900), b = o.offset(30, 0, -6);
        java.util.List<BlockPos> one = new java.util.ArrayList<>(), two = new java.util.ArrayList<>();
        for (int z = -16; z <= -6; z++) one.add(o.offset(30, 0, z)); // the first walk: in from the north to where he died
        for (int z = 0; z <= 6; z++) two.add(o.offset(0, 0, z)); for (int x = 1; x <= 40; x++) two.add(o.offset(x, 0, 6)); // the second: out of the portal, south 6, east 40
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); PortalMap.net(c).segments.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -1; cx <= 3; cx++) for (int cz = -2; cz <= 1; cz++) ticket(nl, o.offset(cx * 16, 0, cz * 16));
        if (t[0] == 40) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -3, -22), o.offset(46, 5, 12))) nl.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2);
            for (var w : java.util.List.of(one, two)) for (BlockPos p : w) for (int y = 0; y <= 2; y++) nl.setBlock(p.above(y), Blocks.AIR.defaultBlockState(), 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard(); }
        if (t[0] < 60) return true;
        int n = one.size() + two.size(), i = 0; int[][] rows = new int[n][]; for (var w : java.util.List.of(one, two)) for (BlockPos p : w) { rows[i] = new int[] {i - n, p.getX(), p.getY(), p.getZ()}; i++; }
        boolean there = c.level() == nl; com.claudemod.entity.nav.Route.trailForTest(c, rows);
        var p = there ? com.claudemod.entity.nav.NetherRoute.plan(c, nl, o, b) : null; int on = 0; if (p != null) for (BlockPos q : p.legs()) if (two.contains(q)) on++;
        BlockPos last = p == null || p.legs().isEmpty() ? null : p.legs().get(p.legs().size() - 1);
        String how = p == null ? "no plan" : p.legs().size() + " legs, " + on + " on his second walk, " + p.digs() + " dug, ~" + (int) p.seconds() + " s, part way " + p.partial() + ", its end " + (last == null ? "-" : last.subtract(o).toShortString() + " of the portal, " + (int) Math.sqrt(last.distSqr(b)) + " off the pile") + ": " + cut(p.legs());
        com.claudemod.entity.nav.Route.forgetTrail(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -3, -22), o.offset(46, 5, 12))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2); TripStages.home(c, h, level);
        ClaudeBodyTest.check(there, "setup: not in the Nether");
        ClaudeBodyTest.check(p != null && on == p.legs().size() && on > 0 && p.digs() == 0 && last.distSqr(b) <= 16 * 16, "his trail from the portal passes 12 off his pile (two walks, his death between them): the route there not along it: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int tidyT0, tidyDown, tidyOut; private static String tidySaid = "";
    /** Stage 2485: "tidy.fetch (4 of his temporary blocks at 54, 41, -13 ...): take them up now ~21 s ...; leave them for now ~60 s", his pile's clock in neither price: the pillar he had just climbed taken down and built again, ~19 s of the 113. And "going to get my stuff back (36 stacks at 110, 37, 73), keeping it (4m58s left on them, ~27s away)": his other pile's clock, a line's guess beside the route's ~103 s. Here, as live: his pile B 330 off, its route ~103 s (his ground pace set to it), with 113 s on it, C 150 off another way with 298 s (among the drops round him, as it was), his own 4-block pillar 3 off as the run starts: the pillar stands while he runs, and the line gives the clock of the pile it names. */
    private static boolean tidy(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 100, 55700), base = o.offset(3, 0, 2), pb = o.offset(330, 0, 0), pc = o.offset(0, 0, 150);
        if (t[0] == 1 || t[0] % 10 == 0) { for (int k = -16; k <= 80; k += 16) ticket(level, o.offset(k, 0, 0)); ticket(level, pb); ticket(level, pc); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); tidyT0 = -1; tidyDown = 0; tidyOut = 0; tidySaid = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        var cob = Blocks.COBBLESTONE.defaultBlockState();
        if (tidyT0 < 0) { if (!level.isPositionEntityTicking(pb) || !level.isPositionEntityTicking(pc)) { ClaudeBodyTest.check(t[0] < 20 * 30, "setup: his piles' chunks not ticking after 30 s"); return true; } // (new chunks: his piles' clocks run only once they tick)
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(70, 8, 6))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            for (BlockPos p : new BlockPos[] {pb, pc}) for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 3, 2))) level.setBlock(q, (q.getY() < p.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); for (String k : RUN) c.attempts.counters.remove(k); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runAsk:"));
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(x);
            c.playerGoal = "beat the ender dragon"; c.ironSetMade = true; c.lastStep = null; DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); com.claudemod.director.Kit.forgetFoodAsk(c);
            { String dim = level.dimension().location().getPath(); var lg0 = com.claudemod.entity.life.TripPlan.leg(c, dim, c.blockPosition(), dim, pb); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); // (his ground pace set so the route to B is live's ~103 s: "keeping it (1m53s left on them)" beside the route's ~103 s, rehearsed 12-16 03:51:58)
              try { var cf = com.claudemod.entity.life.TripPlan.class.getDeclaredField("calib"); cf.setAccessible(true); @SuppressWarnings("unchecked") var cm = (java.util.Map<String, double[]>) cf.get(null); cm.put("ground." + dim, new double[] {103.0 / lg0.s(), 1}); } catch (ReflectiveOperationException ex) { ClaudeBodyTest.check(false, "setup: " + ex); }
              var lg1 = com.claudemod.entity.life.TripPlan.leg(c, dim, c.blockPosition(), dim, pb); tidyRouteS = lg1.s(); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2485: the route to B ~{} s [{}-{}], 113 s on its clock", Math.round(lg1.s()), Math.round(lg1.lo()), Math.round(lg1.hi())); }
            for (int y = 0; y < 4; y++) { level.setBlock(base.above(y), cob, 2); com.claudemod.entity.life.TempLedger.placed(c, level, base.above(y), cob, Blocks.AIR.defaultBlockState()); for (BlockPos w : new BlockPos[] {base.above(y).east(), base.above(y).west(), base.above(y).south()}) level.setBlock(w, Blocks.STONE.defaultBlockState(), 2); } // (rock on 3 sides of it, as his pillar by his Nether portal stood in the rock live: not up in the open, which stage 2594 prices at his run's clean bar)
            for (BlockPos p : new BlockPos[] {pb, pc}) { int left = (p == pb ? 113 : 298) * 20; var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); // (as he died: B first, then C)
                for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD, Items.SHIELD, Items.BOW}) { var e = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(it)); e.setDeltaMovement(0, 0, 0); e.lifespan = left; level.addFreshEntity(e); fell.add(e); }
                DeathLog.died(c, level, p, fell); var dl = DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - left; }
            c.skillQueue.add(new Step("recover_drops", "", 1)); tidyT0 = t[0]; return true; }
        level.setDayTime(6000); String line = String.valueOf(c.lastSkillLine); if (tidySaid.isEmpty() && line.contains("going to get my stuff back")) tidySaid = line;
        int standing = 0; for (int y = 0; y < 4; y++) if (level.getBlockState(base.above(y)).is(Blocks.COBBLESTONE)) standing++;
        if (standing < 4 && tidyDown == 0) tidyDown = t[0];
        if (tidyOut == 0 && c.getX() > o.getX() + 40) tidyOut = t[0];
        if (tidyDown == 0 && tidyOut == 0 && t[0] < tidyT0 + 20 * 40) return true;
        String how = (tidyOut > 0 ? "40 out in " + (tidyOut - tidyT0) / 20.0 + " s" : "not 40 out, " + c.blockPosition().subtract(o).toShortString() + " of his start after " + (t[0] - tidyT0) / 20.0 + " s") + ", his pillar " + (tidyDown == 0 ? "standing" : "first block down at " + (tidyDown - tidyT0) / 20.0 + " s") + ", his line: " + cut(tidySaid.isEmpty() ? line : tidySaid);
        com.claudemod.entity.life.TempLedger.reset(c); for (BlockPos p : new BlockPos[] {pb, pc}) { for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(p).inflate(8))) e.discard(); for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 3, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); }
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(70, 8, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); done(c, level, o); TripStages.home(c, h, level); // (off the floor before it's gone: he fell with it and died of the fall on the next stage's teleport, 2486 after this one)
        ClaudeBodyTest.check(tidyDown == 0, "his pillar taken down at the start of the run to his pile, 113 s on its clock and ~" + Math.round(tidyRouteS) + " s to it: " + how);
        ClaudeBodyTest.check(tidyOut > 0, "setup: the run to his pile not 40 out in 40 s: " + how);
        ClaudeBodyTest.check(tidySaid.contains(pb.toShortString()) && tidySaid.contains("(1m"), "the run's line doesn't give the clock of the pile it names (113 s at " + pb.toShortString() + "): " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static double tidyRouteS;
    private static int roundT, roundAt; private static double roundNorth;
    /** Stage 2486: a leg of his route 5 on through netherrack (the route priced it dug), and an open cell beside the leg's cell joined to him only by a 31-cell way round: the pathfinder's way to that cell counted as reaching the leg, and he walked it ("target: 61, 35, 17 is netherrack, 10.1 off", "his path: to 59, 35, 17, reaches it true": 45 cells back over his bridge and round, 14 s for 4 blocks). Here: at the route's end by its line, never round the loop. */
    private static boolean round(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(3900, 100, 4100), leg = o.offset(5, 0, 0), end = o.offset(9, 0, 0), far = o.offset(13, 0, 0); // (end: its second leg; a route's last walk is planned again, no leg)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); roundT = -1; roundAt = -1; roundNorth = 0; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -1; cx <= 1; cx++) for (int cz = -2; cz <= 1; cz++) ticket(nl, o.offset(cx * 16, 0, cz * 16));
        if (t[0] == 40) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -3, -18), o.offset(16, 5, 6))) nl.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2);
            java.util.List<BlockPos> loop = new java.util.ArrayList<>(); for (int z = 0; z >= -12; z--) loop.add(o.offset(0, 0, z)); for (int x = 1; x <= 7; x++) loop.add(o.offset(x, 0, -12)); for (int z = -11; z <= -2; z++) loop.add(o.offset(7, 0, z)); loop.add(o.offset(6, 0, -2)); loop.add(o.offset(5, 0, -2));
            for (BlockPos p : loop) for (int y = 0; y <= 1; y++) nl.setBlock(p.above(y), Blocks.AIR.defaultBlockState(), 2);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(x);
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard(); }
        if (t[0] < 60) return true;
        if (t[0] == 60) { c.tasks.clear(); c.currentTask = null; c.tasks.addAll(com.claudemod.entity.nav.Route.finishForTest(c, far, 1.5, java.util.List.of(leg, end))); roundT = t[0]; return true; }
        roundNorth = Math.min(roundNorth, c.getZ() - o.getZ());
        if (roundAt < 0 && c.level() == nl && c.blockPosition().distSqr(end) <= 2.5 * 2.5) roundAt = t[0];
        if (roundAt < 0 && roundNorth > -5 && t[0] < roundT + 20 * 20) return true;
        boolean there = c.level() == nl; String how = (roundAt > 0 ? "at its second leg in " + (roundAt - roundT) / 20.0 + " s" : "not at its second leg, " + c.blockPosition().subtract(o).toShortString() + " of his start after " + (t[0] - roundT) / 20.0 + " s") + ", " + String.format("%.1f", -roundNorth) + " north of its line at the most, doing " + cut(c.currentTask);
        com.claudemod.entity.nav.Route.forgetTrail(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -3, -18), o.offset(16, 5, 6))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2); TripStages.home(c, h, level);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(30))) e.discard();
        ClaudeBodyTest.check(there, "setup: not in the Nether");
        ClaudeBodyTest.check(roundNorth > -5, "a leg of his route 5 on through netherrack walked 31 cells round by the pathfinder's way to the cell beside it: " + how);
        ClaudeBodyTest.check(roundAt > 0 && roundAt - roundT <= 20 * 10, "the route's 9 blocks through netherrack not done in 10 s: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static java.util.List<Task> upFirst = java.util.List.of(); private static int upT, notchT; private static String upRan = "", notchBad = ""; private static net.minecraft.core.Direction notchDir;
    /** Stages 2491-2492, run 1 of the three on 670c8228 (wip/reh-run-1.log, 12-16 04:51-04:58): the way up out of the cave. */
    static boolean out(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return stage[0] == 2491 ? oneShaft(stage, t, c, h, level, mock) : stage[0] == 2492 ? notch(stage, t, c, h, level, mock) : stage[0] == 2493 ? wayDown(stage, t, c, h, level, mock) : stage[0] == 2494 ? bank(stage, t, c, h, level, mock) : stage[0] == 2496 ? onAfter(stage, t, c, h, level, mock) : stage[0] == 2497 ? rockDown(stage, t, c, h, level, mock) : stage[0] == 2499 || stage[0] == 2500 ? meal(stage, t, c, h, level, mock) : stage[0] == 2502 ? hitStamp(stage, t, c, h, level, mock) : stage[0] == 2503 ? pileGate(stage, t, c, h, level, mock) : stage[0] == 2504 ? portalMark(stage, t, c, h, level, mock) : stage[0] == 2505 || stage[0] == 2506 ? kitAgain(stage, t, c, h, level, mock) : stage[0] == 2507 || stage[0] == 2508 ? aside(stage, t, c, h, level, mock) : stage[0] == 2509 ? leftBehind(stage, t, c, h, level, mock) : stage[0] >= 2510 && stage[0] <= 2516 ? lake(stage, t, c, h, level, mock) : stage[0] == 2517 || stage[0] == 2518 ? ledge(stage, t, c, h, level, mock) : stage[0] == 2519 ? boreWater(stage, t, c, h, level, mock) : stage[0] == 2520 ? portalDug(stage, t, c, h, level, mock) : stage[0] == 2524 ? stashFoot(stage, t, c, h, level, mock) : stage[0] == 2526 ? walkTaken(stage, t, c, h, level, mock) : stage[0] == 2528 || stage[0] == 2529 ? lakePlug(stage, t, c, h, level, mock) : stage[0] == 2531 ? cookAll(stage, t, c, h, level, mock) : stage[0] == 2532 ? prepCut(stage, t, c, h, level, mock) : stage[0] == 2533 ? holeHolds(stage, t, c, h, level, mock) : stage[0] == 2540 ? shaftFoot(stage, t, c, h, level, mock) : stage[0] == 2537 ? oreByPond(stage, t, c, h, level, mock) : stage[0] == 2580 ? lakeCraft(stage, t, c, h, level, mock) : stage[0] == 2581 ? notchBack(stage, t, c, h, level, mock) : stage[0] == 2582 ? footing(stage, t, c, h, level, mock) : stage[0] == 2583 ? bucketSword(stage, t, c, h, level, mock) : stage[0] == 2574 || stage[0] == 2577 || stage[0] == 2578 ? fallFetch(stage, t, c, h, level, mock) : stage[0] == 2572 ? notchAgain(stage, t, c, h, level, mock) : stage[0] == 2558 ? stationSideTrip(stage, t, c, h, level, mock) : stage[0] == 2559 ? stationNoWalk(stage, t, c, h, level, mock) : stage[0] == 2570 ? shaftUnderLip(stage, t, c, h, level, mock) : stage[0] == 2556 ? boxOnce(stage, t, c, h, level, mock) : stage[0] == 2557 ? holdForNothing(stage, t, c, h, level, mock) : stage[0] == 2551 ? stationOverWater(stage, t, c, h, level, mock) : stage[0] == 2552 ? furnaceOffIce(stage, t, c, h, level, mock) : stage[0] == 2553 ? torchOffIce(stage, t, c, h, level, mock) : stage[0] == 2554 || stage[0] == 2641 || stage[0] == 2650 || stage[0] == 2655 ? coverOpens(stage, t, c, h, level, mock) : stage[0] == 2555 ? blockedInCover(stage, t, c, h, level, mock) : stage[0] == 2538 ? pileGone(stage, t, c, h, level, mock) : stage[0] == 2539 ? shaftTop(stage, t, c, h, level, mock) : stage[0] == 2534 ? stationNotch(stage, t, c, h, level, mock) : stage[0] == 2535 || stage[0] == 2536 ? oneChoice(stage, t, c, h, level, mock) : stage[0] == 2527 ? runKept(stage, t, c, h, level, mock) : holdDown(stage, t, c, h, level, mock); }
    /** Stage 2491: the walk's way up queued (10 cells along to its shaft's foot, the shaft, the walk's end), he shuts in half way and "cover.leave ... up to the surface" puts the shaft from in his cover in front of it. Both stayed queued: the second ended in a lake at 412, 17, -241 and the first one's "Break 373, 1, -244" ran next, 42 blocks back down the cave, 6 arrows, the shaft dug twice (04:54:36-04:58:32). Here: the walk's way up 6 cells off, the cover's shaft from his cell, 8 of rock over him: up once, then on to the walk's end. */
    private static boolean oneShaft(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 30, 55300), end = o.offset(10, 9, 0);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); upFirst = java.util.List.of(); upT = -1; upRan = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, -3, -5), o.offset(14, 16, 5))) level.setBlock(q, (q.getY() > o.getY() + 8 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            level.setBlock(o, Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2);
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(6000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        if (t[0] < 20) return true;
        if (upT < 0) {
            var a = com.claudemod.entity.nav.WaysOut.shaft(c, level);
            if (a == null) { done(c, level, o); ClaudeBodyTest.check(false, "setup: no way up priced from his cell"); return true; }
            upFirst = new java.util.ArrayList<>(com.claudemod.entity.nav.WaysOut.intoShaft(c, new com.claudemod.entity.nav.WaysOut.Shaft(o.offset(6, 0, 0), o, a.top(), a.digs(), a.seen(), a.s(), a.time(), a.theirs())));
            c.tasks.addAll(upFirst); c.tasks.addLast(new Task.GoTo(end, 1.5)); // the walk's way up and its end, as the route queued them
            c.work.upFromCoverForTest(a); upT = t[0]; return true; } // "up to the surface" from in his cover
        for (Task x : upFirst) if (x == c.currentTask && upRan.isEmpty()) upRan = x + " at y " + c.blockPosition().getY() + ", " + (t[0] - upT) / 20 + " s in";
        boolean there = c.blockPosition().distSqr(end) <= 3 * 3, late = t[0] - upT > 20 * 75;
        if (upRan.isEmpty() && !there && !late) return true;
        String how = (there ? "at the walk's end" : "at " + c.blockPosition().subtract(o).toShortString() + " of his cell") + " in " + (t[0] - upT) / 20 + " s, health " + (int) c.getHealth() + ", " + c.tasks.stream().filter(x -> x instanceof Task.Shaft).count() + " shaft(s) still queued";
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, -3, -5), o.offset(14, 16, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(upRan.isEmpty(), "up by the shaft from in his cover, then the walk's first way up ran as well: " + upRan + " (" + how + ")");
        ClaudeBodyTest.check(there, "not at the walk's end 75 s after the way up from his cover: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2492: his stone pick wears out in the tunnel his shaft cuts aside (04:52:41), "tools.pick ... a stone pick ~33 s", and "a notch for his crafting_table at 385, 1, -238 (east of him at 384, 1, -238)": the rock he was breaking for that tunnel, the walls read off his mine's direction 160 blocks away. The table went in, the dig it was set in broke it a second later (PLACE_BREAK, queued by WorkGoal.shaftNext), one cell on each time: 22 times in 70 s, no stone pick made in the run. Here: the same tunnel end, his mine's direction across it, the cell ahead his queue's next dig and step. */
    private static boolean notch(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 30, 55340), east = o.east(), e2 = east.east();
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); notchT = -1; notchBad = ""; notchDir = c.mineDir; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -3, -5), o.offset(6, 6, 5))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (int x = -8; x <= 0; x++) { level.setBlock(o.offset(x, 0, 0), Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.offset(x, 1, 0), Blocks.AIR.defaultBlockState(), 2); }
            level.setBlock(east.above(), Blocks.AIR.defaultBlockState(), 2); // (the block over it dug with the pick's last use)
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.STICK, 4), new ItemStack(Items.CRAFTING_TABLE)}) c.getInventory().add(it);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(6000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.notches.clear(); c.mineDir = net.minecraft.core.Direction.SOUTH;
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        if (t[0] < 20) return true;
        if (notchT < 0) { for (Task x : new Task[] {new Task.Break(east), new Task.GoTo(east, 0.3), new Task.Break(e2.above()), new Task.Break(e2), new Task.GoTo(e2, 0.3)}) c.tasks.addLast(x); notchT = t[0]; return true; } // the shaft's next two steps aside (the pick is made at the first rock dug with a table standing)
        if (notchBad.isEmpty() && (level.getBlockState(east).is(Blocks.CRAFTING_TABLE) || level.getBlockState(e2).is(Blocks.CRAFTING_TABLE))) notchBad = "his table set in the cell his queue digs and walks into next, " + (t[0] - notchT) + " ticks in";
        boolean pick = c.getInventory().countItem(Items.STONE_PICKAXE) > 0, there = c.blockPosition().equals(e2), late = t[0] - notchT > 20 * 25;
        BlockPos table = null; for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -3, -5), o.offset(6, 6, 5))) if (level.getBlockState(q).is(Blocks.CRAFTING_TABLE)) table = q.immutable();
        boolean back = table == null && c.getInventory().countItem(Items.CRAFTING_TABLE) > 0;
        if (notchBad.isEmpty() && !(pick && there && back) && !late) return true;
        String how = (pick ? "a stone pick made" : "no stone pick made") + ", " + (there ? "through both cells" : "at " + c.blockPosition().subtract(o).toShortString() + " of his start") + " in " + (t[0] - notchT) / 20.0 + " s, his table " + (table == null ? "back in his pack (" + c.getInventory().countItem(Items.CRAFTING_TABLE) + ")" : "standing " + table.subtract(o).toShortString() + " of his start");
        c.mineDir = notchDir; c.notches.clear(); done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -3, -5), o.offset(6, 6, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(notchBad.isEmpty(), notchBad + ": " + how);
        ClaudeBodyTest.check(pick && there, "his pick worn out in the tunnel, a table and its makings on him: 25 s on, " + how);
        ClaudeBodyTest.check(back, "the pick made at the table he set down for it, and the table left in the wall of his shaft's tunnel: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int holdT, holdOut; private static float holdLow; private static final java.util.List<net.minecraft.world.entity.Mob> holdM = new java.util.ArrayList<>();
    /** Stage 2495 (run 1 of the three, 05:08:31-05:14:24 at 542, 18, -215): shut in his box at 3 HP, food 15 and nothing to eat, the cave's mobs about, portal #7 36 under him through the rock. "cover.leave (health 3, 8 about, on his way to 537, -18, -213): hold ~355 s (heals nothing (food 15, none on him): waits the camper out); ...; tunnel on from in here ~569 s (down under the floor and the line to 537, -18, -213 dug, his walls never opened); ...: hold", asked again every second for 6 min, to the run's end: the wait priced with nothing for that same way on at 3 HP after it, the tunnel with ~514 s for it. Here: his box on a ledge over a hall (no floor each way but along the ledge, water in the rock under that), three zombies under it, his way on 5 west, 2 south and 36 down: out of his box down through the rock within 20 s, there within 150 s, never hit. */
    private static boolean holdDown(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 44, 55400), to = o.offset(-5, -36, 2), lo = o.offset(-14, -40, -12), hi = o.offset(14, 8, 12);
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(o.relative(d)); put.add(o.relative(d).above()); } put.add(o.above(2));
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); holdT = -1; holdOut = -1; holdM.forEach(m -> m.discard()); holdM.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !holdM.contains(m))) m.discard(); // (nothing else spawns in his hall)
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -6, -9), o.offset(10, 5, 9))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the hall
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -6, -2), o.offset(1, -1, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // the ledge he's on, 5 wide, out from the west wall
            level.setBlock(o.offset(-2, -2, 0), Blocks.WATER.defaultBlockState(), 2); // (water in its rock: "down 3, tunnel west out (fluid or unbreakable ...)")
            for (BlockPos q : BlockPos.betweenClosed(to.offset(-1, 0, -1), to.offset(1, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // where he's going
            for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // his box
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(it);
            level.setDayTime(18000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f);
            c.setHealth(3); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            for (BlockPos at : new BlockPos[] {o.offset(4, -6, 3), o.offset(-4, -6, -4), o.offset(3, -6, -5)}) { var m = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); holdM.add(m); }
            return true; }
        if (t[0] < 30) return true;
        if (holdT < 0) { c.setHealth(3); c.tasks.addLast(new Task.GoTo(to, 2)); c.work.shutInForTest(o, put); holdT = t[0]; holdLow = 3; return true; } // shut in, his way on behind the wait
        BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); float hp = c.isAlive() ? c.getHealth() : 0; holdLow = Math.min(holdLow, hp);
        if (holdOut < 0 && f.getY() <= o.getY() - 3) holdOut = t[0];
        if ((t[0] - holdT) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2495 {} s: at {} of his box, health {}, doing {}, {} queued", (t[0] - holdT) / 20, f.subtract(o).toShortString(), hp, c.currentTask, c.tasks.size());
        boolean there = f.distSqr(to) <= 3 * 3, late = holdOut < 0 ? t[0] - holdT > 20 * 40 : t[0] - holdT > 20 * 150;
        if (c.isAlive() && !there && !late) return true;
        String how = (there ? "at his way's end" : "at " + f.subtract(o).toShortString() + " of his box") + " in " + (t[0] - holdT) / 20 + " s, out of his box " + (holdOut < 0 ? "never" : "at " + (holdOut - holdT) / 20.0 + " s") + ", health " + hp + " (lowest " + holdLow + "), doing " + c.currentTask;
        boolean alive = c.isAlive(), wet = !level.getFluidState(o.offset(-2, -2, 0)).isEmpty(); holdM.forEach(m -> m.discard()); holdM.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.work.forgetFight(); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20);
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead on his way out of his box: " + how);
        ClaudeBodyTest.check(holdOut > 0, "still in his box 40 s on, nothing to heal on and nothing the wait ends, the rock under him a way on: " + how);
        ClaudeBodyTest.check(holdOut - holdT <= 20 * 20, "out of his box late: " + how);
        ClaudeBodyTest.check(there, "not at his way's end 150 s on: " + how);
        ClaudeBodyTest.check(holdLow >= 3, "hit on the way: " + how);
        ClaudeBodyTest.check(!wet, "the water in the rock his steps opened (2 west, 2 down of his box) left running: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2493 (run 1 of the three, 05:04:19-05:05:34): "to 537, -18, -213 under the ground: his own way down from 579, 73, -242 ~71 s (77 cells), down through the rock from the ground over it ~327 s: his own way", by time alone, at hunger 13 with 3 rotten flesh; 17 HP of arrows in its caves that nothing on him healed, and the run's food had read "~4 HP under the ground" (60 s of it at most). Here: his own way 60 down and 100 along a cave, 160 cells, the same spot under 60 of rock. Nothing to eat at hunger 13: the rock; fed: the rock too (live run 1, 05:04: his own way cost 17 HP of arrows; at the cave rate his portal walks measured it reads ~18 HP, D2D 12-19; it was "fed: his own way" at the old 0.05). And the run's food reads his own way's hits, the whole of it, fed or not (what going on as he is costs where food is to be had). */
    private static boolean wayDown(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 80, 55460), ow = o.offset(170, -60, 0), lo = o.offset(-4, -63, -2), hi = o.offset(174, -1, 2);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, ow); ticket(level, o.offset(85, 0, 0)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -2), o.offset(174, 6, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = 0;
            for (int k = 0; k <= 60; k++) { BlockPos q = o.offset(10 + k, -k, 0); for (int y = 0; y <= 2; y++) level.setBlock(q.above(y), Blocks.AIR.defaultBlockState(), 2); rows.add(new int[] {-5000 + n++, q.getX(), q.getY(), q.getZ()}); } // his way down: steps
            for (int j = 1; j <= 100; j++) { BlockPos q = o.offset(70 + j, -60, 0); for (int y = 0; y <= 1; y++) level.setBlock(q.above(y), Blocks.AIR.defaultBlockState(), 2); rows.add(new int[] {-5000 + n++, q.getX(), q.getY(), q.getZ()}); } // and a cave along
            world21(c, h, level, mock, o, ow); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); level.setDayTime(6000); return true; }
        if (t[0] != 30) return true;
        var dl = DeathLog.of(c); var dn = dl.get(dl.size() - 1); String[] said = new String[2]; boolean[] own = new boolean[2]; double[] hp = new double[2], trip = new double[2];
        for (int k = 0; k < 2; k++) { // nothing to eat at hunger 13, then fed
            c.getInventory().clearOrCountMatchingItems(x -> x.has(net.minecraft.core.component.DataComponents.FOOD), 999, c.inventoryMenu.getCraftSlots()); c.setHealth(20); c.getFoodData().setFoodLevel(k == 0 ? 13 : 20); c.getFoodData().setSaturation(k == 0 ? 0 : 5);
            if (k == 1) c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 16)); com.claudemod.director.Kit.forgetFoodAsk(c);
            var down = com.claudemod.entity.nav.WaysOut.downTo(c, level, ow); if (down == null) { done(c, level, o); ClaudeBodyTest.check(false, "setup: no way down of his own read off his trail"); return true; }
            own[k] = com.claudemod.entity.nav.WaysOut.downPays(c, level, c.blockPosition(), ow) != null; var rt = com.claudemod.entity.life.Decide.runTrip(c, level, dn); said[k] = rt.said();
            var m = java.util.regex.Pattern.compile("~(\\d+) (?:under the ground )?on the way to").matcher(rt.said()); trip[k] = m.find() ? Double.parseDouble(m.group(1)) : -1;
            double per = com.claudemod.entity.life.Decide.throughArmor(c, com.claudemod.entity.life.Decide.hitHp()); hp[k] = com.claudemod.entity.nav.WaysOut.wayS(down) * com.claudemod.entity.life.Decide.caveHitRate(c) * per; }
        String how = "nothing to eat at hunger 13: " + (own[0] ? "his own way" : "the rock") + ", the run's food reads " + said[0] + "; fed: " + (own[1] ? "his own way" : "the rock") + ", " + said[1];
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(!own[0], "his own way down through 160 cells of cave picked by its time alone, the hits in it nothing on him heals: " + how);
        ClaudeBodyTest.check(!own[1], "fed, his own way down through 160 cells of cave picked over the rock (live run 1, 05:04: his own way cost 17 HP of arrows): " + how);
        for (int k = 0; k < 2; k++) ClaudeBodyTest.check(trip[k] >= hp[k] - 1, "the run's food reads ~" + trip[k] + " HP on his way down, his own way down has ~" + String.format("%.1f", hp[k]) + ": " + how); // (at least his own way's hits: his record of his walks to the portal is more where it says so, stage 2734)
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2494 (run 1 of the three, 05:02:55-05:03:57): "food first ~132 s (3 cooked_cod ...)", at the bank 370, 63, -253 "the line stops 2 blocks out every cast, whatever the aim (something in the way): not fishing from here", the same water again from one cell over, the same end; then "food first out (asked for 44 s ago, this is what came of it)" and down to the portal at hunger 13, while his kit still read "fish with a rod ~102 s (3 fish at 366, 61, -255, 19 off)". Here: a pond by him, a rod, hunger 14 and nothing to eat. The food asked; the cast from the bank it names blocked: asked again from another bank, never that one; blocked there too: that water's bites dearer each time, till its price passes going on as he is or another food (8 asked here). */
    private static boolean bank(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), ow = o.offset(170, -80, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { world21(c, h, level, mock, o, ow); for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.WATER.defaultBlockState(), 2);
            c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.attempts.counters.put("searchT", 20 * 1210); c.attempts.counters.put("searchF", 80); c.attempts.counters.keySet().removeIf(k -> k.startsWith("rodNo:") || k.startsWith("rodDry:")); return true; }
        if (t[0] != 20) return true;
        c.getInventory().clearOrCountMatchingItems(x -> x.has(net.minecraft.core.component.DataComponents.FOOD), 999, c.inventoryMenu.getCraftSlots()); c.setHealth(20); c.getFoodData().setFoodLevel(14); c.getFoodData().setSaturation(0); java.util.List<BlockPos> stood = new java.util.ArrayList<>(); java.util.List<String> asked = new java.util.ArrayList<>(); String again = "";
        for (int k = 0; k < 8; k++) { // each ask, then its cast blocked as WorkGoal.doFish leaves it
            c.skillQueue.clear(); c.tasks.clear(); c.skillQueue.add(new Step("recover_drops", "", 1)); com.claudemod.director.Kit.forgetFoodAsk(c);
            String r = com.claudemod.director.ClaudeLife.gearFirstNow(c, level, new Step("enter_portal", "", 1), true); boolean food = c.skillQueue.stream().anyMatch(RunStages::isFood); asked.add(food ? "food" : "on");
            if (!food) break;
            BlockPos[] spot = com.claudemod.director.ClaudeLife.fishSpot(c, level, 48); if (spot == null || !com.claudemod.director.Kit.rodPick(c)) { asked.set(k, "food another way (" + com.claudemod.director.Kit.foodPick(c) + ")"); break; }
            for (BlockPos s : stood) if (s.distSqr(spot[1]) <= 4 * 4 && again.isEmpty()) again = "ask " + (k + 1) + " names the bank at " + spot[1].subtract(o).toShortString() + ", " + (int) Math.sqrt(s.distSqr(spot[1])) + " from the one at " + s.subtract(o).toShortString() + " his line was blocked at";
            stood.add(spot[1].immutable()); c.work.castBlockedForTest(spot[0], spot[1]); }
        String how = asked.size() + " ask(s): " + asked + ", his casts blocked from " + stood.stream().map(s -> s.subtract(o).toShortString()).toList();
        done(c, level, o); c.attempts.counters.keySet().removeIf(k -> k.startsWith("rodNo:") || k.startsWith("rodDry:")); for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.check(!asked.isEmpty() && asked.get(0).equals("food"), "setup: hunger 14, nothing to eat, a rod and a pond: no food asked for (" + how + ")");
        ClaudeBodyTest.check(asked.size() >= 2 && asked.get(1).equals("food"), "his line blocked from one bank and the run's food struck out with it, the pond's other banks and his rod still there: " + how);
        ClaudeBodyTest.check(again.isEmpty(), again + ": " + how);
        ClaudeBodyTest.check(!asked.get(asked.size() - 1).equals("food"), "bank after bank at the one pond with nothing caught, never on as he is nor to another food: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static boolean hasWalk(ClaudeEntity c) { for (Task q : c.tasks) if (q instanceof Task.GoTo) return true; return false; }
    private static String stepName(Step s) { return s == null ? "none" : s.skill() + (s.target().isBlank() ? "" : " " + s.target()); }
    /** Stage 2502 (the rehearsals on World 21's copy, 12-16 08:21:39-08:25:39 and 08:43:50-08:46:20: "[Claude trip] the run's plan not made again now: hit in the last 5 s" every 30 s for his first 4 min 33 s with no mob's hit on him; his saved data holds HurtByTimestamp 5368 and his tick count starts again at 0, and TripPlan.reaimHeld read the stamp alone). Here: his data read back with the stamp 5368 ticks ahead of his tick count, as a reopen leaves it: the re-aim isn't held; a zombie's hit: held; the zombie forgotten, as vanilla does 5 s on (it sets the stamp again): not held. */
    private static boolean hitStamp(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        c.tasks.clear(); c.currentTask = null; c.urgentAttacker = null; String reopened, hit, forgot;
        try { var m = com.claudemod.entity.life.TripPlan.class.getDeclaredMethod("reaimHeld", ClaudeEntity.class); m.setAccessible(true);
            var tag = new net.minecraft.nbt.CompoundTag(); c.addAdditionalSaveData(tag); tag.putInt("HurtByTimestamp", c.tickCount + 5368); c.readAdditionalSaveData(tag);
            reopened = (String) m.invoke(null, c);
            c.setLastHurtByMob(net.minecraft.world.entity.EntityType.ZOMBIE.create(level)); hit = (String) m.invoke(null, c);
            c.setLastHurtByMob(null); forgot = (String) m.invoke(null, c);
        } catch (ReflectiveOperationException e) { ClaudeBodyTest.check(false, "setup: " + e); return true; }
        String how = "after a reopen (the stamp 5368 ticks ahead of his tick count): " + reopened + "; a zombie's hit: " + hit + "; the zombie forgotten: " + forgot;
        ClaudeBodyTest.check(reopened == null, "the re-aim held by a hit from before the reopen: " + how);
        ClaudeBodyTest.check("hit in the last 5 s".equals(hit), "a mob's hit this tick doesn't hold the re-aim: " + how);
        ClaudeBodyTest.check(forgot == null, "the re-aim held with no mob on him (vanilla set the stamp when it forgot the zombie): " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int gateT, gateAt3; private static double gateD0, gateD10; private static String gate3 = "";
    /** Stage 2503 (the rehearsal on World 21's copy, 12-16 08:48:32-08:51:29: through his portal with a craft as his step and the run back queued behind it, 1 meal, the pile with his diamond armor 118 off and 1 min 49 s on its clock; "home through his portal for food", "enter_portal home", the run planned 14 times in the portal, "collect logs" for 50 s by the rules after the watchdog's skip; the pile went with him 43 off). Here, in the Nether, as at 08:49:48: his pile 100 off down a corridor with 115 s on its clock, 1 meal, a craft his last step, the run skipped by the watchdog and queued behind the rules' 8 logs (a crimson stem 6 high beside him): the run is his step within 3 s, he's 20 nearer in 10 s, the chestplate off the pile on him within 45 s. (With a step ahead that isn't first in his queue, DeathLog.tick's own pull already puts the run first: the first form of this stage passed on main.) */
    private static boolean pileGate(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(3000, 100, 3600), pile = o.offset(100, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); gateT = -1; gateAt3 = 0; gate3 = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = -1; cx <= 7; cx++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(cx * 16, 0, 0)), 2, o.offset(cx * 16, 0, 0));
        if (t[0] == 40) { TripStages.netherBox(nl, o, -8, 108, -2, 2);
            for (int y = 0; y < 6; y++) nl.setBlock(o.offset(-4, y, 1), Blocks.CRIMSON_STEM.defaultBlockState(), 2 | 16);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack s0 : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 44), new ItemStack(Items.OAK_LOG, 16), new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.STICK, 4), new ItemStack(Items.COOKED_COD, 1)}) c.getInventory().add(s0);
            for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(120))) m.discard();
            var it = new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); it.setPickUpDelay(10); it.lifespan = 2300; nl.addFreshEntity(it);
            try { var kd = DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); kd.setAccessible(true);
                DeathLog.of(c).add(kd.newInstance("the_nether", pile, 1L, "diamond_chestplate, diamond_helmet, diamond_leggings, shield", "pending", 3700)); } catch (ReflectiveOperationException e) { ClaudeBodyTest.check(false, "setup: " + e); } }
        if (t[0] < 60) return true;
        if (t[0] % 5 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(120))) m.discard();
        if (t[0] == 60) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.lastStep = new Step("craft", "diamond_pickaxe", 1);
            c.failCount.put("recover_drops", 3); c.skillQueue.add(new Step("collect", "logs", 8)); c.skillQueue.add(new Step("recover_drops", "", 1));
            gateT = t[0]; gateD0 = Math.sqrt(c.blockPosition().distSqr(pile)); return true; }
        int s = t[0] - gateT; double far = Math.sqrt(c.blockPosition().distSqr(pile)); var dl = DeathLog.of(c); String st0 = dl.isEmpty() ? "off his list" : dl.get(0).status;
        if (s == 60) { gate3 = stepName(c.lastStep); gateAt3 = 1; }
        if (s == 200) gateD10 = gateD0 - far;
        if (s % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2503 {} s: {} off his pile ({}), step {}, doing {}, queue {}", s / 20, (int) far, st0, stepName(c.lastStep), c.currentTask, c.skillQueue);
        boolean got = c.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE); for (int i = 0; i < c.getInventory().getContainerSize(); i++) got |= c.getInventory().getItem(i).is(Items.DIAMOND_CHESTPLATE);
        if (c.isAlive() && !got && s < 20 * 45) return true;
        String how = "3 s on his step was " + gate3 + "; " + (int) gateD10 + " nearer in 10 s; " + s / 20 + " s on the chestplate " + (got ? "on him" : "not on him") + ", the pile " + st0 + ", he " + (int) far + " off it";
        boolean alive = c.isAlive(); done(c, level, h.absolutePos(new BlockPos(2, 2, 2))); c.attempts.counters.remove("runKitLost"); c.attempts.counters.remove("pileAhead"); for (int y = 0; y < 6; y++) nl.setBlock(o.offset(-4, y, 1), Blocks.AIR.defaultBlockState(), 2 | 16); c.failCount.remove("recover_drops"); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead: " + how);
        ClaudeBodyTest.check(gate3.startsWith("recover_drops"), "his pile on its clock (115 s) and another step went ahead of its run: " + how);
        ClaudeBodyTest.check(gateD10 >= 20, "10 s on he was not 20 nearer his pile: " + how);
        ClaudeBodyTest.check(got, "the chestplate off his pile not on him within 45 s: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2504 (the same rehearsal, 08:48:41-08:49:28: "34 task(s) off his queue at once by removeIf at PortalMap.java:105", 14 times: he had stepped into his portal for home, his pile's run was put ahead of that step, and the stepping-in mark went on taking every walk off his queue while he stood in the portal). Here: in a portal block with the mark on him: (a) his step is recover_drops and a walk is queued: the walk stays and the mark is gone; (b) his step is the portal's: the walk comes off, as before. */
    private static boolean portalMark(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 80, 55900);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { level.setBlock(o.below(), Blocks.STONE.defaultBlockState(), 2 | 16); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o, Blocks.NETHER_PORTAL.defaultBlockState(), 2 | 16);
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); return true; }
        if (t[0] < 13) return true;
        java.util.Map<java.util.UUID, Object[]> en;
        try { var f = PortalMap.class.getDeclaredField("entering"); f.setAccessible(true); if (f.get(null) == null) f.set(null, new java.util.HashMap<java.util.UUID, Object[]>());
            @SuppressWarnings("unchecked") var m0 = (java.util.Map<java.util.UUID, Object[]>) f.get(null); en = m0; } catch (ReflectiveOperationException e) { ClaudeBodyTest.check(false, "setup: " + e); return true; }
        String dim = level.dimension().location().getPath(); boolean in = level.getBlockState(c.blockPosition()).is(Blocks.NETHER_PORTAL);
        en.put(c.getUUID(), new Object[] {dim, c.tickCount, 8}); c.tasks.clear(); c.currentTask = null; c.lastStep = new Step("recover_drops", "", 1); c.tasks.add(new Task.GoTo(o.offset(40, 0, 0), 2)); PortalMap.tick(c);
        boolean kept = hasWalk(c), cleared = !en.containsKey(c.getUUID());
        en.put(c.getUUID(), new Object[] {dim, c.tickCount, 8}); c.tasks.clear(); c.lastStep = new Step("enter_portal", "home", 1); c.tasks.add(new Task.GoTo(o.offset(40, 0, 0), 2)); PortalMap.tick(c);
        boolean held = !hasWalk(c);
        en.remove(c.getUUID()); c.tasks.clear(); c.lastStep = null; level.setBlock(o, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o.below(), Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        String how = "in the portal block " + in + "; his step recover_drops: the walk " + (kept ? "stays" : "taken off") + ", the mark " + (cleared ? "gone" : "still on") + "; his step enter_portal: the walk " + (held ? "taken off" : "stays");
        ClaudeBodyTest.check(in, "setup: not standing in the portal block: " + how);
        ClaudeBodyTest.check(kept && cleared, "his pile's run ahead of the portal step, and the stepping-in mark still took its walk: " + how);
        ClaudeBodyTest.check(held, "stepping in for the portal, his walk not held: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static String kitQ = "", kit0 = "", kit1 = ""; private static boolean kitAsk0;
    /** Stages 2505, 2506 (the rehearsal on World 21's copy, 12-16 08:30:19-08:37:44: the run's kit, a shield, asked and after 290 s in a flooded cave not got; "the run's prep asked 290 s ago and not got ...: the plan's to make, not the pile-first rule's", "by the rules (no planner): gear_up", "gearing up, missing 2 cooked_cod, flint_and_steel, shield, diamond_leggings, diamond_boots, diamond_helmet: ... strip_mine diamond_ore 16", the three on his pile at 110, 37, 73: World 21's death 4 by another door). 2505: an iron chestplate on, his Nether pile holds leggings, boots and helmet (iron and diamond) and a shield, the run skipped by the watchdog, so the rules have the plan: no step of it makes a piece that lies on the pile. 2506: his pile by a fortress, the run kit a shield with a dig for its iron, asked 300 s ago and not got: priced again by those 300 s, on as he is or the kit again, never the rules' whole gear_up. */
    private static boolean kitAgain(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean fort = stage[0] == 2506; var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos f0 = new BlockPos(9717, 52, fort ? 9904 : 10104), pile = f0.offset(2, -1, -47);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.commandActive = false; DeathLog.reset(c); com.claudemod.entity.life.Atlas.reset(c); kitQ = ""; }
        if (t[0] < 40) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) { ClaudeBodyTest.flatBox(h); level.setDayTime(6000); BlockPos me = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 30, me.getZ() + 0.5);
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = "beat the ender dragon";
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.justRespawned = false; c.recoverPending = false; c.failCount.clear();
            java.util.function.Function<net.minecraft.world.item.Item, net.minecraft.world.entity.item.ItemEntity> at = i0 -> new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(i0));
            int now = level.getServer().getTickCount();
            if (fort) { com.claudemod.entity.life.Atlas.note(c, nl, "fortress", f0); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
                for (ItemStack s0 : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.OAK_LOG, 23), new ItemStack(Items.COOKED_COD, 5)}) c.getInventory().add(s0);
                DeathLog.died(c, nl, pile, java.util.List.of(at.apply(Items.DIAMOND_LEGGINGS), at.apply(Items.DIAMOND_BOOTS), at.apply(Items.DIAMOND_HELMET), at.apply(Items.SHIELD), at.apply(Items.BOW)));
                var d = DeathLog.of(c).get(DeathLog.of(c).size() - 1); var k0 = com.claudemod.entity.life.Decide.runKit(c, level, d); kit0 = k0.why(); kitAsk0 = k0.first().stream().anyMatch(s0 -> s0.skill().equals("gear_up") && s0.target().equals("run"));
                c.attempts.counters.put("recoverGear", now - 20 * 300); c.attempts.counters.put("recoverGearAt", d.at.hashCode()); c.attempts.counters.put("runAsk:gear_up run", now - 20 * 300);
                kit1 = com.claudemod.entity.life.Decide.runKit(c, level, d).why();
            } else { c.setHealth(20); c.getFoodData().setFoodLevel(20); c.ironSetMade = true; c.failCount.put("recover_drops", 3); c.getInventory().add(new ItemStack(Items.COOKED_COD, 5)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
                for (ItemStack s0 : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.OAK_LOG, 23)}) c.getInventory().add(s0);
                DeathLog.died(c, nl, pile, java.util.List.of(at.apply(Items.DIAMOND_LEGGINGS), at.apply(Items.DIAMOND_BOOTS), at.apply(Items.DIAMOND_HELMET), at.apply(Items.IRON_LEGGINGS), at.apply(Items.IRON_BOOTS), at.apply(Items.IRON_HELMET), at.apply(Items.SHIELD), at.apply(Items.FLINT_AND_STEEL), at.apply(Items.BOW)));
}
            return true; }
        if (t[0] == 40) c.nextPlanTick = c.tickCount;
        if (t[0] > 40 && t[0] < 100) { String q = stepName(c.lastStep) + " | " + c.skillQueue; if (kitQ.isEmpty() && (c.lastStep != null || !c.skillQueue.isEmpty())) kitQ = q; else if (!kitQ.isEmpty() && !kitQ.contains(q) && kitQ.length() < 1500) kitQ += " ; " + q; }
        if (t[0] < 100) return true;
        String how = (fort ? "the kit priced fresh: " + (kitAsk0 ? "asked" : "not asked") + "; after 300 s on it: " + kit1.replaceAll("(?s).*?(a run kit first[^;]*|the fortress at[^;]*).*", "$1") + "; " : "") + "his plan: " + kitQ;
        done(c, level, c.blockPosition()); c.attempts.counters.remove("runKitLost"); c.failCount.remove("recover_drops"); TripStages.home(c, h, level);
        boolean whole = kitQ.matches("(?s)(.* ; )?gear_up \\|.*") || kitQ.contains("skill=gear_up, target=,");
        if (fort) { ClaudeBodyTest.check(kitAsk0, "setup: the run kit not asked when fresh: " + kit0);
            ClaudeBodyTest.check(!whole && !kitQ.contains("diamond_ore") && !kitQ.contains("diamond_leggings"), "the run kit asked 300 s ago and not got, and the rules' whole gear_up next: " + how);
            ClaudeBodyTest.check(kitQ.contains("recover_drops") || kitQ.contains("enter_portal") || kitQ.contains("target=run"), "neither on as he is nor the kit again: " + how); }
        else ClaudeBodyTest.check(!kitQ.matches("(?s).*target=(iron|diamond)_(leggings|boots|helmet).*") && !kitQ.matches("(?s).*target=diamond_ore, count=(\\d\\d+|[4-9]),.*") && !kitQ.contains("target=shield") && !kitQ.contains("target=flint_and_steel"), "his diamond pieces and shield lie on his pile, and the rules' gear_up makes them again: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int lkT, lkCol, lkOutT; private static float lkHp; private static double lkFar; private static String lkUp = "", lkWay = "";
    /** Stages 2510-2513 (World 21's copy 12-16 10:42:05-10:47:35, wip/reh-r47-1.log: his shaft came up under a frozen lake, "water in over his head at 359, 50, -238, 11 of it up to ice", "swim up ~9 s (his air does 11 s, the ice dug from under it)"; 0.8 s on "breathing: toward 358, 57, -237 (a straight swim)", a magma column's bubbles on the lake's floor, and the shaft ended there: "swim up out (a magma column in it drags him down)", then "a shaft straight up, then over the land out (no pick, or no column of rock by him ...)" with an iron pickaxe on him. His walk on swam 19 cells under the ice; at it with air 119 "the ice over him, dug", 13 ticks on "back the way he came, 24 cells" (a flat 5 s for the ice against his air), and "ice at 375, 62, -237: went under on a full breath (299) and it still stands: past one breath from there, left" a tick after he got to it; back at the column on air 3, 17, 6, 18, for 5 min 19 s till the run was stopped). A frozen lake 10 deep, rock under it, the land past its bank 29-36 off (his walk on by his route's legs, as in the run). 2510: his shaft from 12 under its floor, a magma column 2 off where it comes up: up through the ice and on to the land, never to the column. 2511: under the ice with air 119 on his walk to the land, the hole he came in by 22 cells back: the ice over him dug, out there. 2512: gone under on a full breath a while back, air 170, his walk's dig of the ice 5 over him in hand: dug, not written off. 2513: on the magma at the lake's floor on a full breath, the land 29 off: the way up through the water priced as a way out, and taken. 2514 (stage 2512's first form on the lake fix, wip/keep-2512-476c2fae+wt-ways-1.log 11:10:23: up through the ice, then his walk to the land 12 off swam back under it, "dirt at 58323, 66, 57900 in his way ... (12 off, swimming): cut it", "floating in the water ... a Cobblestone in under his feet at 58322, 65", "GUARD open water up top", not on the land in 30 s): coming up under the hole in the ice, his eyes still under, the land 12 off (his plain route starts in the water at his level and finds none, "his path no path", and the walk swims straight at its end in the swim pose, pressed under the ice): up through the hole, onto the ice and over it, the bank whole, nothing of his in the lake. Afloat in the hole with his head out he climbs onto the ice as he is. 2516: the same under whole ice on a full breath: the ice over him dug, then over it. 2515: he has walked the lake's ice end to end, then 12 under its floor: no shaft priced up under it (a frozen lake's top is ice, no water to the check for a lake he has stood by). */
    private static boolean lake(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int k = stage[0] - 2510, top = 67; BlockPos o = new BlockPos(58300, top - 23, 57300 + 300 * k), in = o.offset(4, 0, 0), mag = new BlockPos(in.getX() + 1, top - 11, in.getZ() + 2), end = o.offset(stage[0] == 2514 || stage[0] == 2516 ? 30 : 34, 24, 0), lo = o.offset(-18, -4, -14), hi = o.offset(40, 31, 14);
        BlockPos at = k == 0 ? in : k == 1 ? new BlockPos(o.getX() - 2, top - 3, o.getZ()) : k == 2 ? new BlockPos(o.getX() - 2, top - 7, o.getZ()) : k == 4 ? new BlockPos(o.getX() + 18, top - 1, o.getZ()) : k == 6 ? new BlockPos(o.getX() + 18, top - 2, o.getZ()) : k == 5 ? in.atY(top + 1) : mag.above(), ice = new BlockPos(o.getX() - 2, top, o.getZ());
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, end); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); lkT = lkOutT = -1; lkCol = 0; lkFar = 0; lkUp = lkWay = ""; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 6, top - 10, o.getZ() - 6), new BlockPos(o.getX() + 22, top, o.getZ() + 6))) level.setBlock(q, (q.getY() == top ? Blocks.ICE : Blocks.WATER).defaultBlockState(), 2 | 16);
            if (k == 0 || k == 3) { level.setBlock(mag, Blocks.MAGMA_BLOCK.defaultBlockState(), 2 | 16); for (int y = 1; y <= 10; y++) level.setBlock(mag.above(y), Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(net.minecraft.world.level.block.BubbleColumnBlock.DRAG_DOWN, true), 2 | 16); }
            if (k == 0 || k == 5) { level.setBlock(in, Blocks.AIR.defaultBlockState(), 2); level.setBlock(in.above(), Blocks.AIR.defaultBlockState(), 2); }
            if (k == 4) level.setBlock(at.above(), Blocks.WATER.defaultBlockState(), 2 | 16); // (the hole he comes up by, right over him, his eyes still under: broken ice leaves water. Afloat in it with his head out he climbs onto the ice as he is)
            if (k == 1) level.setBlock(new BlockPos(o.getX() + 20, top, o.getZ()), Blocks.AIR.defaultBlockState(), 2 | 16); // (the hole in the ice he came in by)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.setAirSupply(300); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = -4000; for (int z = -2; z <= 2; z++) rows.add(new int[] {n++, end.getX(), top + 1, o.getZ() + z});
            if (k == 1) { n = -600; rows.add(new int[] {n, o.getX() + 20, top - 1, o.getZ()}); for (int x = o.getX() + 20; x >= at.getX(); x--) rows.add(new int[] {n += 20, x, top - 2, o.getZ()}); }
            com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            if (k == 3) lkWay = String.valueOf(com.claudemod.entity.nav.WaysOut.shaft(c, level));
            if (k == 0) c.tasks.add(new Task.Shaft(in, top + 1)); if (k != 2 && k != 5) c.tasks.add(new Task.GoTo(end, 1.5)); if (k == 1) c.setAirSupply(119); if (k == 2) c.tasks.add(new Task.Wait(3, false)); /* (work in hand as he goes under: the air he went under on is read then) */ lkT = k == 2 || k == 5 ? -1 : t[0]; lkHp = 20; return true; }
        if (k == 5 && t[0] == 46) { for (int dx = -4; dx <= 20; dx += 4) { c.teleportTo(o.getX() + dx + 0.5, top + 1, o.getZ() + 0.5); com.claudemod.entity.nav.Route.step(c); } c.teleportTo(in.getX() + 0.5, in.getY(), in.getZ() + 0.5); return true; } // (he has walked its ice end to end, his stood-by ground 6 out from each step; now 12 under the lake's floor)
        if (k == 5 && t[0] == 50) { var s5 = com.claudemod.entity.nav.WaysOut.shaft(c, level); boolean iced = s5 != null && level.getBlockState(new BlockPos(s5.foot().getX(), top, s5.foot().getZ())).is(Blocks.ICE); String how5 = "from 12 under the floor of the frozen lake he has walked the ice of: " + s5;
            mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); done(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
            ClaudeBodyTest.check(!iced, "a shaft priced up under its ice: " + how5); ClaudeBodyTest.pass(stage, t, how5); return true; }
        if (k == 2 && t[0] == 44) { c.setAirSupply(170); return true; } // (under since tick 40 on a full breath; his way to the ice begins on what's left of it)
        if (k == 2 && t[0] == 45) { c.tasks.add(new Task.Break(ice)); c.tasks.add(new Task.GoTo(end, 1.5)); lkT = t[0]; return true; }
        if (lkT < 0) return true;
        int s = t[0] - lkT, lim = k == 0 ? 75 : k == 1 ? 25 : k == 2 ? 30 : k == 4 ? 15 : k == 6 ? 20 : 40; lkHp = Math.min(lkHp, c.isAlive() ? c.getHealth() : 0); boolean under = c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER), there = c.blockPosition().distSqr(end) <= 3 * 3;
        if (k == 0 && level.getBlockState(c.blockPosition()).is(Blocks.BUBBLE_COLUMN) || k == 4 && under && s > 20) lkCol++;
        if ((k == 4 || k == 6) && s <= 60 && s % 4 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} tick {}: at {} {} swimming {} air {}, his path {}", stage[0], s, String.format("%.2f %.2f %.2f", c.getX(), c.getY(), c.getZ()), c.getPose(), c.isSwimming(), c.getAirSupply(), c.getNavigation().around());
        if (under) lkFar = Math.max(lkFar, Math.hypot(c.getX() - at.getX() - 0.5, c.getZ() - at.getZ() - 0.5));
        if (lkOutT < 0 && !under && c.getY() >= top - 1.3) { lkOutT = s; lkUp = c.blockPosition().subtract(o).toShortString() + " on air " + c.getAirSupply(); }
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} of the rock under the lake, air {}, doing {}, {} queued", stage[0], s / 20, c.blockPosition().subtract(o).toShortString(), c.getAirSupply(), c.currentTask, c.tasks.size());
        if (c.isAlive() && !there && s < 20 * lim) return true;
        String how = s / 20.0 + " s, at " + c.blockPosition().subtract(o).toShortString() + " of the rock under the lake, health " + (int) c.getHealth() + " (lowest " + (int) lkHp + "), air " + c.getAirSupply() + ", his head out of the water " + (lkOutT < 0 ? "never" : "at " + lkOutT / 20.0 + " s at " + lkUp) + ", " + String.format("%.1f", lkFar) + " cells across under water at the most" + (k == 0 ? ", " + lkCol + " tick(s) in the magma column" : k == 4 ? ", " + lkCol + " tick(s) under water after the first second" : "") + ", doing " + c.currentTask; boolean alive = c.isAlive(), off = k == 2 && c.attempts.last(com.claudemod.entity.life.Attempts.Kind.REACH, ice) != null; int left = 0, bank = 0;
        for (int dz = -1; dz <= 1; dz++) for (int y = top - 1; y <= top; y++) { var b = level.getBlockState(new BlockPos(o.getX() + 23, y, o.getZ() + dz)); if (!b.is(Blocks.DIRT) && !b.is(Blocks.GRASS_BLOCK)) bank++; }
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 6, top - 2, o.getZ() - 6), new BlockPos(o.getX() + 22, top + 3, o.getZ() + 6))) { var b = level.getBlockState(q); if (!b.isAir() && !b.is(Blocks.ICE) && !b.is(Blocks.WATER) && !b.is(Blocks.BUBBLE_COLUMN)) left++; }
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); done(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && lkHp > 18, "hurt in the lake: " + how);
        ClaudeBodyTest.check(there, "not on the land past the lake in " + lim + " s (" + (k == 0 ? "12 of rock, 10 of water, the ice, 30 across" : k == 4 ? "up through the hole in the ice over him, 12 across" : k == 6 ? "the ice over him, a full breath, 12 across" : k == 3 ? "10 of water, the ice, 29 across" : "the ice over him, 36 across") + "): " + how);
        ClaudeBodyTest.check(lkFar <= 3.5, "off across the lake under its ice, the ice over him a 3 s dig with his iron pickaxe: " + how);
        if (k == 4) ClaudeBodyTest.check(lkCol == 0, "under the water still a second on, the hole in the ice right over him: " + how);
        if (k == 4 || k == 6) { ClaudeBodyTest.check(bank == 0, bank + " block(s) of the lake's bank dug out: " + how); }
        if (k == 0) ClaudeBodyTest.check(lkCol == 0, "in the magma column's bubbles on the lake's floor, his swim up priced to the ice over his shaft: " + how);
        if (k == 3) ClaudeBodyTest.check(!lkWay.equals("null"), "no way up through the water priced from the lake's floor (10 of it, the ice, a full breath, an iron pickaxe): " + how);
        ClaudeBodyTest.check(!off, "the ice over him written off as past one breath, his way to it begun on air 170: " + how);
        ClaudeBodyTest.check(left == 0, left + " block(s) of his left standing on the lake: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int lpT, lpBuilt, lpIdle, lpStill, lpStillMax; private static float lpHp; private static BlockPos lpLast; private static String lpStood = ""; private static java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> lpBed; private static final java.util.Set<BlockPos> lpCut = new java.util.LinkedHashSet<>();
    /** Stages 2528 and 2529 (World 21's copy 12-16, run s1-2370, wip/reh-s1-2370.log: 19:00:41 "in his cover with 4 about: tunnel on from in here to 537, -18, -213", his steps down from 546, 13, -211 came to the lake's edge at 538, -1, -211; 19:01:30 "hit water at 538, 0, -211: plugging 1 source block(s)", 19:01:32 "537, 0, -211 claimed by two of his systems: WorkGoal.doBreak wants it filled, then WorkGoal.doBore wants it dug out, 2 s apart", 19:01:33 "hit water at 537, -1, -211: plugging 1 source block(s)", "nothing to place 536, -1, -211 against: a footing at 537, -1, -211 first", then the walk to the spot that sees that source's face, cut through the lake's bed: 47 made ways, 42 times "water behind the rock came into his cut", till 19:07:31, 17 blocks over his portal). The save's own ground (w21_borewater), the land's rock over it.
     *  2528: his cell at 546, 13, -211 and WaysOut.boreOn's steps down to his portal, as his cover's way out queued them. His steps' business over in a player's time (100 s: ~28 down is ~60 s of digging), then his portal step's own walk on: at his portal in 150 s, never 20 s in one spot, him dry, the lake's bed opened no more than his steps and his way down beside it account for (each such cell plugged from where he stands, the water in mine rule).
     *  2529: at the foot of those steps, 538, -1, -211, the plug he set at 537, 0, -211 in, and the next cell of his line dug: 537, -1, -211, the source past it with water on every other side. In 20 s: nothing left in hand, that one cell of the bed all he opened, shut again, no water in his cells. */
    private static boolean lakePlug(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean tun = stage[0] == 2528; BlockPos at = tun ? new BlockPos(546, 13, -211) : new BlockPos(538, -1, -211), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, at);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); lpT = lpBuilt = lpIdle = -1; lpStill = lpStillMax = 0; lpLast = null; lpStood = ""; lpBed = null; lpCut.clear(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_borewater");
        if (lpBuilt < 0) { if (!ClaudeBodyTest.w15Slice(level, w, t[0] - 20)) return true;
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, w.y0() - 1, w.z1() + 1))) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 13, w.z0()), new BlockPos(w.x1(), 16, w.z1()))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (the rock over the box)
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 48, w.z0()), new BlockPos(w.x1(), 48, w.z1()))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (and the land 60 over it: water down here is no pond up top, WorkGoal.doBreak reads that off the height of the land)
            if (tun) for (int yy = 13; yy <= 14; yy++) level.setBlock(new BlockPos(546, yy, -211), Blocks.AIR.defaultBlockState(), 2 | 16); // (the cell he shut himself in)
            else { for (int x = 538; x <= 546; x++) for (int yy = -1; yy <= 0; yy++) level.setBlock(new BlockPos(x, yy, -211), Blocks.AIR.defaultBlockState(), 2 | 16); // (his steps' last level run, as his bore left it)
                for (BlockPos q : new BlockPos[] {new BlockPos(538, -2, -211), new BlockPos(539, -2, -211)}) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.builtCells(c).put(q, "WorkGoal.doBore:4454"); } // (its floor over the cave under it)
                BlockPos pl = new BlockPos(537, 0, -211); level.setBlock(pl, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.builtCells(c).put(pl, "WorkGoal.blockWaterInflow"); // (the plug he set in the lake's edge there, a plug to his ledger)
                for (net.minecraft.core.Direction d0 : net.minecraft.core.Direction.values()) com.claudemod.entity.life.Perception.sawCell(c, level, pl.relative(d0)); }
            lpBed = new java.util.HashMap<>(); // the lake's bed: the rock with a water source against it, as it stands now
            for (BlockPos q0 : BlockPos.betweenClosed(new BlockPos(523, -6, -219), new BlockPos(550, 11, -191))) { var st = level.getBlockState(q0); if (st.getCollisionShape(level, q0).isEmpty()) continue;
                for (net.minecraft.core.Direction d0 : net.minecraft.core.Direction.values()) { var fl = level.getFluidState(q0.relative(d0)); if (fl.is(net.minecraft.tags.FluidTags.WATER) && fl.isSource()) { lpBed.put(q0.immutable(), st); break; } } }
            lpBuilt = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
        if (t[0] == lpBuilt + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.mineFace = new BlockPos(389, 3, -245); // (his mine 150 off, as it was)
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COOKED_COD, 20)}) c.getInventory().add(x);
            return true; }
        if (t[0] < lpBuilt + 40) return true;
        if (t[0] == lpBuilt + 40) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < lpBuilt + 45) return true;
        if (t[0] == lpBuilt + 45) { lpT = t[0]; lpHp = 20;
            if (tun) { var in = com.claudemod.entity.nav.WaysOut.boreOn(c, level, portal, true); if (in == null) { lpEnd(c, level, mock, w, h, at); ClaudeBodyTest.check(false, "setup: no steps down from his cell at " + at.toShortString() + " to his portal (WaysOut.boreOn)"); return false; } c.tasks.addAll(in); }
            else c.tasks.add(new Task.Break(new BlockPos(537, -1, -211)));
            return true; }
        int s = t[0] - lpT; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); float hp = c.getHealth(); lpHp = Math.min(lpHp, hp);
        if (s % 5 == 0) for (var e : lpBed.entrySet()) if (level.getBlockState(e.getKey()) != e.getValue()) lpCut.add(e.getKey());
        boolean idle = c.tasks.isEmpty() && c.currentTask == null;
        if (lpIdle < 0) { if (lpLast == null || f.distManhattan(lpLast) >= 2) { lpLast = f; lpStill = 0; } else if (++lpStill > lpStillMax) { lpStillMax = lpStill; lpStood = f.toShortString() + (c.isInWater() ? " in water" : "") + " doing " + c.currentTask; }
            if (idle) { lpIdle = s; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} nothing left in hand at {} s: at {}, {} cell(s) of the lake's bed opened {}", stage[0], s / 20.0, f.toShortString(), lpCut.size(), lpCut.stream().map(BlockPos::toShortString).toList());
                if (tun) c.tasks.add(new Task.GoTo(portal, 1.5)); } } // (his portal step's own walk, as it asks it once his steps are done)
        else if (!tun && !idle) lpIdle = -1; // (2529: the quiet that lasts)
        boolean there = tun ? f.distSqr(portal) <= 3 * 3 && c.onGround() && idle : lpIdle >= 0 && s >= lpIdle + 100; // (2528: his walk's last task done, the water of his landing back in his bucket)
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {}, health {}, in water {}, doing {}, {} queued, {} of the bed opened, {} s in one spot at the longest ({})", stage[0], s / 20, f.toShortString(), hp, c.isInWater(), c.currentTask, c.tasks.size(), lpCut.size(), lpStillMax / 20, lpStood);
        if (c.isAlive() && !there && s < 20 * (tun ? 240 : 90)) return true;
        int wet = 0, open = 0; for (BlockPos q : tun ? java.util.List.of(f, f.above()) : java.util.List.of(new BlockPos(538, -1, -211), new BlockPos(538, 0, -211), new BlockPos(539, -1, -211), new BlockPos(539, 0, -211))) if (!level.getFluidState(q).isEmpty()) wet++;
        for (BlockPos q : lpCut) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty()) open++;
        String how = (lpIdle < 0 ? "never with nothing in hand" : "nothing left in hand at " + lpIdle / 20.0 + " s") + ", " + lpCut.size() + " cell(s) of the lake's bed opened (" + open + " open still) " + lpCut.stream().limit(12).map(BlockPos::toShortString).toList() + (tun ? ", " + (there ? "at his portal at " + s / 20.0 + " s" : "not at his portal at 240 s (" + (int) Math.sqrt(f.distSqr(portal)) + " off)") : "") + ", at " + f.toShortString() + ", " + wet + " of his cells wet, health " + (int) hp + " (lowest " + (int) lpHp + "), " + lpStillMax / 20 + " s in one spot at the longest (" + lpStood + "), doing " + c.currentTask + ", " + c.tasks.size() + " queued";
        boolean alive = c.isAlive(); int idleAt = lpIdle, cuts = lpCut.size(), still = lpStillMax; float low = lpHp;
        lpEnd(c, level, mock, w, h, at);
        ClaudeBodyTest.check(alive && low >= 14, "hurt at the lake's bed: " + how);
        ClaudeBodyTest.check(idleAt >= 0 && idleAt <= 20 * (tun ? 100 : 20), (tun ? "his steps down to his portal met the lake's bed and their business wasn't over in 100 s (a player's ~60 s)" : "a source no plain walk sees a face of: not done with it in 20 s (a player: the block back in his cut, 2 s)") + ": " + how);
        ClaudeBodyTest.check(!tun || there && s <= 20 * 150, "not at his portal 17 under the lake's edge in 150 s: " + how);
        ClaudeBodyTest.check(cuts <= (tun ? 12 : 1), "cuts made in the lake's bed past " + (tun ? "what his steps and his way down beside it open (12 at most; 33 and counting with the walks cut to his plugs)" : "his own one cell") + ": " + how);
        ClaudeBodyTest.check(open == 0 || tun, "the lake's bed left open: " + how);
        ClaudeBodyTest.check(wet == 0, "water in his own cells: " + how);
        ClaudeBodyTest.check(still <= 20 * 20, "20 s in one spot: " + how);
        ClaudeBodyTest.pass(stage, t, (tun ? "his steps down met the lake's bed: " : "a source out of his reach: ") + how); return true;
    }
    private static void lpEnd(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, ClaudeBodyTest.W15 w, GameTestHelper h, BlockPos at) {
        boolean alive = c.isAlive(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.mineFace = null; if (alive) c.setHealth(20);
        done(c, level, at); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, 17, w.z1() + 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 48, w.z0()), new BlockPos(w.x1(), 48, w.z1()))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        TripStages.home(c, h, level);
    }
    private static String caSaid = "";
    /** Stage 2531 (World 21's copy 12-16, run s1-2370, wip/reh-s1-2370.log: 18:56:55 two raw salmon caught for the run's food, 18:57:01 "smelt cooked_salmon -> smelting 1 salmon in 1 furnace at once" at his own furnace, off at 18:57:20 with one cooked and one raw; 18:59:30, a meal eaten on the way, 13 food points short again: "the run back to my things needs obtain cooked_salmon first", "over to my furnace at 542, 17, -216", 25 off up a dark cave, and four mobs on him there). Here: smelt cooked_salmon 1 at his furnace with 2 raw salmon on him: both cooked in the one stop, none left raw. */
    private static boolean cookAll(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 100, 11960), fur = o.offset(4, 2, 0);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); caSaid = ""; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; }
        if (t[0] == 5) {
            for (int x = -6; x <= 10; x++) for (int z = -6; z <= 6; z++) { for (int y = 0; y <= 1; y++) level.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 2; y <= 6; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3); c.myStations.add(fur.immutable());
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.SALMON, 2), new ItemStack(Items.COAL, 8), new ItemStack(Items.IRON_SWORD)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.attempts.clear(); level.setDayTime(6000);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY() + 2, o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() - 1.5, o.getY() + 2, o.getZ() - 1.5, 0f, 0f);
        }
        if (t[0] < 5) return true;
        level.setDayTime(6000); mock[0].teleportTo(level, o.getX() - 1.5, o.getY() + 2, o.getZ() - 1.5, 0f, 0f); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(20f); // (full: none of it eaten)
        if (t[0] == 20) c.skillQueue.add(new Step("smelt", "cooked_salmon", 1));
        if (t[0] < 20) return true;
        if (c.lastSkillLine != null && c.lastSkillLine.startsWith("smelt")) caSaid = c.lastSkillLine;
        int raw = c.getInventory().countItem(Items.SALMON), cooked = c.getInventory().countItem(Items.COOKED_SALMON);
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (cooked < 2 && !(idle && t[0] > 60) && t[0] <= 20 + 20 * 60) return true;
        String why = cooked + " cooked and " + raw + " raw salmon on him after " + (t[0] - 20) / 20 + " s; said: " + caSaid;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.prefs.remove("stay_close"); c.myStations.remove(fur);
        for (int x = -6; x <= 10; x++) for (int z = -6; z <= 6; z++) for (int y = 0; y <= 6; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        TripStages.home(c, h, level);
        ClaudeBodyTest.check(cooked == 2 && raw == 0, "smelt cooked_salmon 1 at his furnace, 2 raw salmon on him: " + why);
        ClaudeBodyTest.pass(stage, t, why); return true;
    }
    /** Stage 2532 (World 21's copy 12-16, run s1-2370, wip/reh-s1-2370.log: 18:59:30 "the run back to my things needs obtain cooked_salmon first", the walk to his furnace cut by 3 mobs, 6 min in a lake's bed with "smelt cooked_salmon" still his step, 19:07:22 the 90 s stuck rung "dropping 9 queued tasks ... at ClaudeLife.java:9134" with his queue, then "recovery.run_food (20 food points on him (hunger 20, 0 meal(s)), the run takes 43 ...): food first out (asked for 471 s ago, this is what came of it (the same again: cook his raw))" and through his portal with 0 meals). Here: World 21's run, nothing cooked on him, a raw salmon, stone and a table for a furnace: the food asked for at the portal, the same 90 s rung on a walk that gets nowhere with that food still queued, and the portal's step again: the food asked for again. */
    private static boolean prepCut(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), ow = o.offset(170, -80, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { world21(c, h, level, mock, o, ow); return true; }
        if (t[0] != 20) return true;
        c.getInventory().clearContent(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COAL, 4), new ItemStack(Items.SALMON)}) c.getInventory().add(x);
        c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0); com.claudemod.director.Kit.forgetFoodAsk(c); for (String key : RUN) c.attempts.counters.remove(key);
        String[] r = new String[2], q = new String[2]; boolean[] ate = new boolean[2];
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1));
        r[0] = cut(com.claudemod.director.ClaudeLife.gearFirstNow(c, level, new Step("enter_portal", "", 1), true)); q[0] = cut(c.skillQueue); ate[0] = c.skillQueue.stream().anyMatch(RunStages::isFood);
        boolean rung = false; String err = "";
        if (ate[0]) try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("noticeStuck", ClaudeEntity.class, ServerPlayer.class); m.setAccessible(true);
            c.tasks.add(new Task.GoTo(o.offset(30, 0, 0), 1.5)); m.invoke(null, c, mock[0]); // (the first look: his spot and his things noted)
            c.progressTick = c.tickCount - 20 * 91; c.stuckLevel = 2; m.invoke(null, c, mock[0]); // (91 s on, no nearer: the 90 s rung)
            rung = c.skillQueue.isEmpty() && c.tasks.isEmpty(); } catch (ReflectiveOperationException ex) { err = String.valueOf(ex.getCause() == null ? ex : ex.getCause()); }
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1));
        r[1] = cut(com.claudemod.director.ClaudeLife.gearFirstNow(c, level, new Step("enter_portal", "", 1), true)); q[1] = cut(c.skillQueue); ate[1] = c.skillQueue.stream().anyMatch(RunStages::isFood);
        done(c, level, o); com.claudemod.director.Kit.forgetFoodAsk(c); for (String key : RUN) c.attempts.counters.remove(key); for (String key : new String[] {"runFoodLost", "runFoodLostAt"}) c.attempts.counters.remove(key);
        ClaudeBodyTest.check(ate[0], "setup: 20 food points on him, a raw salmon and a furnace's stone: no food asked for at the portal (" + r[0] + "; queue " + q[0] + ")");
        ClaudeBodyTest.check(rung, "setup: the 90 s stuck rung didn't throw his queue out " + err);
        ClaudeBodyTest.check(ate[1], "the run's food went out of his queue undone with the 90 s stuck rung, and it wasn't asked for again: " + r[1] + "; queue " + q[1]);
        ClaudeBodyTest.pass(stage, t, "asked again: " + r[1] + "; queue " + q[1]); return true;
    }
    private static int hhT; private static boolean hhAsked; private static String hhSaid = ""; private static net.minecraft.world.entity.Mob hhMob;
    /** Stage 2533 (the same run: 19:09:30 "recovery.trip (7 stack(s) of his at 89, 51, 47, 34 off): go for them ~2778 s (...3 hostile(s) known there); leave them ~426 s: leave them", "his pile at 89, 51, 47 in the_nether: abandoned: looked: worth ~426 s, the run ~2777 s"; 19:10:09 "at health 16 with nothing to eat and 1 hostile(s) about: holing up"; 19:10:15 "his things at 89, 51, 47 are 154s from vanishing: out of the hole for them now" (WorkGoal.doWait), out, up onto the fortress, 16 -> 7). Here: shut in at 16 HP with nothing to eat, his diamond things 30 off with 100 s on their clock, their pile priced out on his list: no run for them queued in 10 s. */
    private static boolean holeHolds(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 102, 12020), pile = o.offset(30, 0, 0);
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(o.relative(d)); put.add(o.relative(d).above()); } put.add(o.above(2));
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, pile); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); hhT = -1; hhAsked = false; hhSaid = ""; DeathLog.reset(c); if (hhMob != null) hhMob.discard(); hhMob = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); level.setDayTime(6000);
        if (t[0] > 1 && t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64), m0 -> m0 != hhMob)) m.discard();
        if (t[0] == 5) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(36, -1, 6))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -6), o.offset(36, 5, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(x);
            mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0f, 0f);
            c.setHealth(16); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0f, 0f); // (them over him all the while: his goals stand still with them out of the world's loaded part)
        if (t[0] < 30) return true;
        if (hhT < 0) { java.util.List<net.minecraft.world.entity.item.ItemEntity> fell = new java.util.ArrayList<>();
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}) { var e = new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(it)); e.setDeltaMovement(0, 0, 0);
                var tag = e.saveWithoutId(new net.minecraft.nbt.CompoundTag()); tag.putShort("Age", (short) 4000); e.load(tag); level.addFreshEntity(e); fell.add(e); } // (200 s lain, 100 s left on their clock)
            com.claudemod.director.ClaudeLife.ownAgain(c, fell); DeathLog.died(c, level, pile, fell); var dl = DeathLog.of(c); DeathLog.abandon(c, dl.get(dl.size() - 1), "looked: worth ~426 s, the run ~2777 s");
            hhMob = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); hhMob.moveTo(o.getX() + 10.5, o.getY(), o.getZ() + 0.5, 0, 0); hhMob.setNoAi(true); hhMob.setPersistenceRequired(); level.addFreshEntity(hhMob); com.claudemod.entity.life.Perception.noteHeardTest(c, hhMob); // (the one that keeps him in: heard 10 off, never nearer)
            c.setHealth(16); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.work.shutInForTest(o, put); hhT = t[0]; return true; } // (dropCurrent: the wait his hands took when they found him in the box is not this cover's wait)
        c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); if (c.isAlive()) c.setHealth(16); // (as he was: hurt, nothing to heal on)
        if (hhMob != null && t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, hhMob);
        boolean asked = c.lastStep != null && c.lastStep.skill().equals("recover_drops") || c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("recover_drops"));
        if (asked && !hhAsked) { hhAsked = true; hhSaid = (t[0] - hhT) / 20.0 + " s in: last " + c.lastStep + ", queue " + cut(c.skillQueue); }
        if (!hhAsked && t[0] < hhT + 20 * 10) return true;
        var dl = DeathLog.of(c); String how = (hhAsked ? "a run for them queued " + hhSaid : "no run for them queued in 10 s") + ", his pile " + (dl.isEmpty() ? "off his list" : dl.get(dl.size() - 1).status) + ", him at " + c.blockPosition().toShortString() + " doing " + c.currentTask + ", " + c.tasks.size() + " queued";
        boolean went = hhAsked; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.getInventory().clearContent(); c.prefs.remove("stay_close"); DeathLog.reset(c); com.claudemod.director.ClaudeLife.forgetOwnDropsForTest(); c.setHealth(20); c.getFoodData().setFoodLevel(20); if (hhMob != null) hhMob.discard(); hhMob = null;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pile).inflate(6))) e.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(36, 5, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        TripStages.home(c, h, level);
        ClaudeBodyTest.check(!went, "shut in at 16 HP with nothing to eat, his things 30 off on a pile he priced out (leave them): out of his hole for them all the same: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2534 (World 21's copy 12-16 20:47:47, wip/reh-s1-429a.log: "station.back (his furnace at 384, -16, -246, down a cave): back for it out (no way to it on foot); left there ~8 s (another made from what's on him): left there", he at 385, -16, -246, the furnace in the notch he had cut for it in his tunnel's wall 43 s before, one block off). Here: his furnace in a notch of a tunnel's wall, rock over it, he beside it with a furnace's stone on him: back for it. */
    private static boolean stationNotch(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57700, 30, 53612), p = o.offset(0, 0, 1); if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10 || t[0] > 10 && t[0] != 60) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -2, -4), o.offset(6, 12, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, 0), o.offset(4, 1, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // (his tunnel)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); return true; }
        level.setBlock(p, Blocks.FURNACE.defaultBlockState(), 3); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setOnGround(true); c.tasks.clear(); c.currentTask = null; c.lastStep = null; c.planning = false; c.attempts.clear(); c.tablePlacedTick = -100000; c.tempStations.clear(); c.tempStations.add(p); c.setHealth(20);
        try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("pickUpTempStations", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); m.invoke(null, c, level); } catch (ReflectiveOperationException ex) { throw new RuntimeException(ex); }
        boolean goes = c.tasks.contains(new Task.Break(p)); String how = "his furnace in the notch at " + p.subtract(o).toShortString() + " of him, rock over it: " + (goes ? "back for it" : "left there") + ", queue " + cut(c.tasks);
        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3); c.tasks.clear(); c.tempStations.clear(); ClaudeBodyTest.hEnd(c, level, o);
        ClaudeBodyTest.check(goes, how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int ocT, ocUp, ocLow; private static BlockPos ocTop; private static final java.util.List<net.minecraft.world.entity.Mob> ocM = new java.util.ArrayList<>();
    private static void ocRock(ServerLevel level, BlockPos lo, BlockPos hi, int top) { for (BlockPos q : BlockPos.betweenClosed(lo, hi.atY(top))) level.setBlock(q, (q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : q.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState(), 2 | 16); }
    /** Stages 2535 and 2536 (World 21's copy 12-16 20:45:05-20:49:27, wip/reh-s1-429a.log: in his box at 371, 2, -246 on a cave's floor, "cover.leave (health 18, 5 about, on his way to 537, -18, -213): hold ~1290 s; ...; tunnel on from in here ~991 s (down under the floor and the line to 537, -18, -213 dug, his walls never opened); up to the surface ~3804 s (61 up from in here ~3490 s, 13 cell(s) of it open cave, then over the land): tunnel on from in here", 31 blocks in 64 s down to 386, -16, -246, and there "ways.out: a shaft straight up, then over the land ~278 s (79 up from 385, -16, -237 ~204 s (75 digs) ...)": 16 down for a shaft 18 longer, and the price he chose by never the way he took. Here: his box on a cave's floor 7 from its wall, the cave 14 high over it and seen, three zombies in it, an iron pick his only one, his way on 150 east and 20 under him: up at the land within 180 s, by a shaft no more than 12 from his box and never more than 4 under its floor, its walls whole. 2535: healed, 20 HP (campHold's choice). 2536: 12 HP, hunger 17 and nothing to eat (leaveCover's), his box at y 4 in stone, a diamond pick his only one, his way on 150 east up on the land: a tunnel 16 toward it is quick to dig, and saves him 3 s of the land's walk, not 24. */
    private static boolean oneChoice(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean hurt = stage[0] == 2536; int top = 67; BlockPos o = new BlockPos(59212, hurt ? 4 : 1, 52412), at = o.offset(5, 0, 0), to = new BlockPos(o.getX() + 150, hurt ? top + 1 : o.getY() - 20, o.getZ()), lo = o.offset(-18, -25, -14), hi = o.offset(44, 0, 14);
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(at.relative(d)); put.add(at.relative(d).above()); } put.add(at.above(2));
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(32, 0, 0)); ticket(level, to); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); ocT = ocUp = -1; ocTop = null; ocM.forEach(m -> m.discard()); ocM.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80), m -> !ocM.contains(m))) m.discard(); // (nothing else spawns in his cave)
        if (t[0] == 10) {
            ocRock(level, lo, hi, top); ocRock(level, to.offset(-6, -4, -6), to.offset(6, 0, 6), top); // the ground over him, and over where he's going
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -8), o.offset(12, 14, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave
            for (BlockPos q : BlockPos.betweenClosed(to.offset(-1, 0, -1), to.offset(1, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // where he's going
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (var it : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(hurt ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_COD, hurt ? 0 : 5)}) if (!it.isEmpty()) c.getInventory().add(it);
            level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, at.getX() + 0.5, top + 30, at.getZ() + 0.5, 0f, 0f);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        if (t[0] == 30) { com.claudemod.entity.life.CaveMap.lookRound(c, level); return true; } // the cave seen, its cells over where his box goes too
        if (t[0] < 40) return true;
        if (ocT < 0) {
            for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // his box
            for (BlockPos p : new BlockPos[] {o.offset(-4, 0, 3), o.offset(-4, 0, -3), o.offset(0, 0, -3)}) { var m = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); ocM.add(m); }
            c.setHealth(hurt ? 12 : 20); if (hurt) { c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); } c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.addLast(new Task.GoTo(to, 2)); c.dropCurrent = true; c.work.shutInForTest(at, put); ocT = t[0]; ocLow = at.getY(); return true; } // shut in, his way on behind the wait
        BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); ocLow = Math.min(ocLow, f.getY());
        if (ocUp < 0 && f.getY() >= top + 1) { ocUp = t[0]; ocTop = f; }
        if ((t[0] - ocT) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} of his box, health {}, doing {}, {} queued", stage[0], (t[0] - ocT) / 20, f.subtract(at).toShortString(), c.getHealth(), c.currentTask, c.tasks.size());
        if (c.isAlive() && ocUp < 0 && t[0] - ocT <= 20 * 240) return true;
        int walls = 0; for (BlockPos q : put) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) walls++; int off = ocTop == null ? -1 : Math.max(Math.abs(ocTop.getX() - at.getX()), Math.abs(ocTop.getZ() - at.getZ()));
        String how = (ocUp < 0 ? "at " + f.subtract(at).toShortString() + " of his box 240 s on" : "up at the land " + off + " from his box in " + (ocUp - ocT) / 20 + " s") + ", " + (at.getY() - ocLow) + " down at his lowest, " + walls + " of his box's " + put.size() + " blocks standing, health " + (c.isAlive() ? c.getHealth() : 0) + ", doing " + c.currentTask;
        boolean alive = c.isAlive(); ocM.forEach(m -> m.discard()); ocM.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.work.forgetFight(); if (alive) c.setHealth(20);
        done(c, level, at); for (BlockPos q : BlockPos.betweenClosed(lo, hi.atY(top))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(to.offset(-6, -4, -6), to.offset(6, 0, 6).atY(top))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead on his way out of his box: " + how);
        ClaudeBodyTest.check(ocUp > 0, "not up at the land: " + how);
        ClaudeBodyTest.check(off <= 12 && at.getY() - ocLow <= 4, "a tunnel toward his place first and the shaft from its end, not the one way priced in his box: " + how);
        ClaudeBodyTest.check(ocUp - ocT <= 20 * 180, "up late: " + how);
        ClaudeBodyTest.check(walls == put.size(), "his box opened on the way out: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static void wg(ClaudeEntity c, String f, Object v) { try { var fl = c.work.getClass().getDeclaredField(f); fl.setAccessible(true); fl.set(c.work, v); } catch (Exception e) { ClaudeBodyTest.check(false, "setup: WorkGoal." + f + " not set (" + e + ")"); } }
    private static boolean plainIce(ServerLevel level, BlockPos p, int reach) { for (BlockPos q : BlockPos.betweenClosed(p.offset(-reach, -reach, -reach), p.offset(reach, reach, reach))) if (q.distManhattan(p) <= reach && (level.getBlockState(q).is(Blocks.ICE) || level.getBlockState(q).is(Blocks.FROSTED_ICE))) return true; return false; }
    /** A frozen lake 25 across at sea level (plain ice at y 62 over 5 of water), a grass bank flush with the ice all round; roof: stone 4 over it all (a cave's lake, dark by day). */
    private static void frozenLake(ServerLevel level, BlockPos o, boolean roof, boolean gone) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -7, -20), o.offset(24, 6, 20))) { int dy = q.getY() - o.getY(); boolean lake = Math.abs(q.getX() - o.getX()) <= 12 && Math.abs(q.getZ() - o.getZ()) <= 12;
            level.setBlock(q, (gone ? Blocks.AIR : dy == -7 ? Blocks.STONE : dy <= -2 ? (lake ? Blocks.WATER : Blocks.STONE) : dy == -1 ? (lake ? Blocks.ICE : Blocks.GRASS_BLOCK) : roof && dy == 4 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); }
    }
    private static int swT; private static BlockPos swF;
    /** Stage 2551 (World 21's copy 12-17 01:40:29-01:41:18, wip/reh-s1-852a.log: his furnace set on the lake's ice at 397, 63, -180, the ice under it thawed by its own fire inside 29 s (the 01:40:58 incident's map: water under it), his salmon cooked, "enter_portal -> walking to portal #7", and at 01:41:18 "[Claude litter] left his furnace at 397, 63, -180 standing (... a drop of 2+ under it: it stays ...)": the take-up as he walks off skips a station with water under it, by no line, and his ledger reads that water as a drop). Here: his furnace set down by his own hand on stone, the stone under it gone to water 2 deep, and a walk 40 off begun from beside it: within 20 s no furnace stands there and it is in his pack. */
    private static boolean stationOverWater(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60412, 63, 52412), far = o.offset(40, 0, 0), lo = o.offset(-8, -5, -8), hi = o.offset(48, 5, 8);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(20, 0, 0)); ticket(level, far); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); swT = -1; swF = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.lastStep = null;
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.FURNACE), new ItemStack(Items.COOKED_COD, 5)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { // his furnace down by his own hand, the ice it stood on thawed (water under it, 2 deep), and he walks off from beside it. Nothing of his is cleared once it stands: his own going back for it is his to keep (in a batch that job, queued as it went down, was wiped by this stage's own clear, and he was 38 off before his ledger fetched it)
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            swF = com.claudemod.director.ClaudeLife.testPlaceNextTo(c, level, Items.FURNACE); ClaudeBodyTest.check(swF != null && c.tempStations.contains(swF), "setup: his furnace not set down as a station for now (" + swF + ")");
            level.setBlock(swF.below(), Blocks.WATER.defaultBlockState(), 2 | 16); level.setBlock(swF.below(2), Blocks.WATER.defaultBlockState(), 2 | 16);
            c.tasks.add(new Task.GoTo(far, 2)); swT = t[0]; return true; }
        boolean stands = level.getBlockState(swF).is(Blocks.FURNACE); int have = c.getInventory().countItem(Items.FURNACE);
        if ((stands || have < 1) && t[0] - swT < 20 * 20) return true;
        int lying = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(swF).inflate(8), e -> e.getItem().is(Items.FURNACE)).size();
        String how = "his furnace " + (stands ? "still stands" : "is gone from its place") + " " + (t[0] - swT) / 20.0 + " s after he walked off, " + have + " on him, " + lying + " lying there, him " + (int) Math.sqrt(c.blockPosition().distSqr(swF)) + " off doing " + cut(c.currentTask) + "; last about it: " + cut(com.claudemod.entity.life.MindLog.lastAbout(swF.toShortString()));
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.myStations.clear(); c.tempStations.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(!stands && have >= 1, "his furnace with water under it (the ice it stood on, thawed) left where it stands as he walks off: " + how);
        ClaudeBodyTest.pass(stage, t, "taken back up: " + how); return true;
    }
    private static String fiSaid = "";
    /** Stage 2552 (the same minute: "smelt cooked_salmon x2 -> no room for a furnace right here: over to open ground at 397, 63, -179 to set it down", the lake's ice, and the furnace down on it at 397, 63, -180: block light 13 at a lit furnace leaves 11 or more on plain ice up to 2 cells off, ice thaws at 11, and 29 s on there was water under it). Here: a frozen lake 25 across at sea level, its ice flush with the bank, him on the ice 7 from the bank with a furnace, 3 raw salmon and coal: within 30 s of the ask a furnace of his is cooking, and no plain ice lies within 2 of it. */
    private static boolean furnaceOffIce(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60612, 63, 52412), at = o.offset(6, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(16, 0, 0)); ticket(level, o.offset(-16, 0, 0)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); fiSaid = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) m.discard();
        if (t[0] == 10) { frozenLake(level, o, false, false);
            ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.lastStep = null; c.attempts.clear();
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.FURNACE), new ItemStack(Items.SALMON, 3), new ItemStack(Items.COAL, 4), new ItemStack(Items.COOKED_BEEF, 3)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { fiSaid = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "smelt", "cooked_salmon", 3); return true; }
        BlockPos fur = null; for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, -20), o.offset(24, 1, 20))) if (level.getBlockState(q).is(Blocks.FURNACE)) fur = q.immutable();
        boolean cooking = fur != null && level.getBlockEntity(fur) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f && (!f.getItem(0).isEmpty() || !f.getItem(2).isEmpty());
        if (!cooking && t[0] < 30 + 20 * 30) return true;
        boolean icy = fur != null && plainIce(level, fur, 2);
        String how = "his furnace " + (fur == null ? "is nowhere" : "at " + fur.subtract(o).toShortString() + " of the lake's middle (its ice runs 12 out), " + (icy ? "plain ice within 2 of it" : "no ice within 2 of it")) + ", " + (cooking ? "cooking " : "not cooking ") + (t[0] - 30) / 20.0 + " s after the ask; him " + (c.isInWater() ? "in the water" : "dry") + " at " + c.blockPosition().subtract(o).toShortString() + "; the ask's answer: \"" + cut(fiSaid) + "\"";
        ClaudeBodyTest.hEnd(c, level, at); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.myStations.clear(); c.tempStations.clear(); com.claudemod.entity.life.TempLedger.reset(c); frozenLake(level, o, false, true); TripStages.home(c, h, level);
        ClaudeBodyTest.check(cooking, "30 s after the ask no furnace of his is cooking (a player: 8 blocks to the bank, the furnace down, ~5 s): " + how);
        ClaudeBodyTest.check(!icy, "his furnace set down where its fire thaws the lake's ice (block light 13: plain ice within 2 goes to water in a minute or so): " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static String tiSaid = ""; private static int tiT;
    /** Stage 2553 (the coordinator, on the same: "Same for torches he sets on ice": a torch's light, 14, leaves 11 or more on plain ice up to 3 cells off; set on the ice it thaws its own floor and falls in). Here: the same lake under a cave's roof, dark by day, him on the ice 5 from the bank with 8 torches and "light up" asked for 4: within 30 s a torch of his stands, and none within 3 of plain ice. */
    private static boolean torchOffIce(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60812, 63, 52412), at = o.offset(8, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(16, 0, 0)); ticket(level, o.offset(-16, 0, 0)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); tiSaid = ""; tiT = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) m.discard();
        if (t[0] == 10) { frozenLake(level, o, true, false);
            ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear();
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.TORCH, 8), new ItemStack(Items.COOKED_BEEF, 3)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { tiSaid = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "light_up", "", 4); tiT = t[0]; return true; }
        if (t[0] - tiT < 20 * 30 && !(t[0] - tiT > 20 && c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty())) return true;
        int torches = 0, bad = 0; BlockPos first = null;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, -20), o.offset(24, 2, 20))) if (level.getBlockState(q).is(Blocks.TORCH) || level.getBlockState(q).is(Blocks.WALL_TORCH)) { torches++; if (plainIce(level, q, 3)) { bad++; if (first == null) first = q.immutable(); } }
        String how = torches + " torch(es) of his standing " + (t[0] - tiT) / 20.0 + " s after the ask, " + bad + " of them within 3 of plain ice" + (first == null ? "" : " (one at " + first.subtract(o).toShortString() + " of the lake's middle, its ice 12 out)") + "; " + c.getInventory().countItem(Items.TORCH) + " left on him; the ask's answer: \"" + cut(tiSaid) + "\"";
        ClaudeBodyTest.hEnd(c, level, at); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); com.claudemod.entity.life.TempLedger.reset(c); frozenLake(level, o, true, true); TripStages.home(c, h, level);
        ClaudeBodyTest.check(bad == 0, "a torch set where its light thaws the lake's ice (14 at the torch: plain ice within 3 goes to water, the torch with it): " + how);
        ClaudeBodyTest.check(torches > 0, "no torch set in 30 s with the dark bank 5 off him: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static String coLeave; private static int coT, coEnd; private static String coSaid = ""; private static BlockPos coP; private static Task.Wait coW; private static java.util.List<BlockPos> coAll = java.util.List.of(); private static final java.util.List<net.minecraft.world.entity.Mob> coM = new java.util.ArrayList<>();
    /** Stage 2554 (World 21's copy 12-17 01:42:50-01:53:31, wip/reh-s1-852a.log: on his run to his piles in a cave, up a 3-high bare tower at 570, 13, -245, "3 hostile(s) on the way to 537, -18, -213, a Spider 0 off after him: no way round what walks after him", "up a bare tower with a shooter about: walling himself in up here (13 blocks)"; 60 s in "cover.leave (4 hostile(s) about, health 20, 60 s in): stay up ~60 s; out to them ~329 s; fight ~27 s (3 on him ...): fight", "out to deal with it", and a tick on "13 task(s) off his queue at once by removeIf at WorkGoal.java:7567 < WorkGoal.java:590", "his cover at 570, 13, -246 stays up: 4 hostile(s) he knows of within 12": the teardown's hostile gate took the opening his own choice had asked for. From in there "enter_portal -> failed: couldn't get to portal #7 at 537, -18, -213 (56 off) on the last try: 3 hostile(s) on the way, no way round them" 3 times in 0.2 s, "run.blocked ...: wait ~577 s, then his run", and he sat it out shut in; the tidy opened it 10 min on). Here: the same in a cave: a 3-high bare tower, him walled in on its top by the same 14 blocks, healed in iron with a diamond sword and a shield on his run to his pile, a zombie at the tower's foot on the side his portal is, another and a skeleton by it, his portal 29 off across the cave and his walk to it from up here stopped by them: when his cover's wait ends on his own choice, within 15 s his wall on the side they are on is open, and no other block of his box. */
    /* Stage 2650 (D2D 12-18, rehearsal s1-fc34's next run s1-9b6d on 9b6d7d1a, wip/reh-s1-9b6d.log 04:42:54 at 571, 10, -247: "cover.leave (5 hostile(s) about, health 20, 6 s in): stay up ~512 s; out to them ~588 s; ...; fight ~305 s (3 on him: fight ~79 s (~9 HP) ..., then among the other 2 ~15 s ...): fight", out of his box, then cornered by 5-7, 20 -> 9): the same box, a zombie at its foot, a spider on its side, a zombie villager 5 off after him, a creeper and a zombie 9 off about him not after him yet, armor 8, 14 food points; out to them is a fight with all five, so his box stays shut. */
    private static boolean coverOpens(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 67, high = 3; BlockPos o = new BlockPos(61012, 1, 52412), at = o.offset(5, 0, 0), P = at.above(high), ow = o.offset(-24, 0, 0), lo = o.offset(-36, -6, -14), hi = o.offset(20, 0, 14);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, ow); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); coT = coEnd = -1; coLeave = null; c.work.coverFightForTest = ""; coW = null; coP = null; coSaid = ""; coM.forEach(m -> m.discard()); coM.clear(); }
        c.prefs.put("stay_close", "no"); if (coT < 0) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80), m -> !coM.contains(m))) m.discard();
        if (t[0] == 10) {
            ocRock(level, lo, hi, top); for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, 0, -8), o.offset(12, 14, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave
            world21(c, h, level, mock, at, ow); frame(level, ow, true); if (stage[0] == 2650 || stage[0] == 2655) { c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 1)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 1)); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|shield", 53, 355); com.claudemod.entity.life.CombatLog.hitsForTest(c, "spider|shield", 7, 54); com.claudemod.entity.life.CombatLog.hitsForTest(c, "creeper|shield", 1, 102); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie_villager|shield", 0, 3); com.claudemod.entity.life.CombatLog.paceForTest(c, 1.67); com.claudemod.entity.life.CombatLog.blastsForTest(c, true, 25, 1, 5.7); } /* (his record as the rehearsal read it: "zombie|shield 53/355, spider|shield 7/54 ... 1.67 s a swing ... shield 1/25 (5.7 HP)") */ else c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 20)); /* (2650: 14 food points on him, as live) */ level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.commandActive = false;
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, at.getX() + 0.5, top + 30, at.getZ() + 0.5, 0f, 0f);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        if (t[0] == 30) { com.claudemod.entity.life.CaveMap.lookRound(c, level); return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) { // them where his tower goes up, and his walk to his portal begun
            BlockPos[] ms = stage[0] == 2655 ? new BlockPos[] {at.offset(-1, 0, 1), at.offset(0, 1, -1), at.offset(4, 0, -2), at.offset(-10, 0, 3)} : stage[0] == 2650 ? new BlockPos[] {at.offset(-1, 0, 0), at.offset(0, 1, -1), at.offset(4, 0, 2), at.offset(-7, 0, 5), at.offset(6, 0, -6)} : stage[0] == 2641 ? new BlockPos[] {at.offset(0, 1, -1), at.offset(-1, 1, -1)} : new BlockPos[] {at.offset(-1, 0, 0), at.offset(2, 0, 1), at.offset(1, 0, 3)}; /* (2641: two spiders on his tower's side 2 under him (as live: REACH at 546, 10, -260 and 545, 10, -260, him at 546, 12, -261), and no shooter, as rehearsal s1-d732 00:46:52-00:49:41 had them: the wait's own clock ended it, "his cover's wait is up (30 s, 2 hostile(s) within 8, no shooter about): out", the teardown kept for them, "his cover at 546, 9, -261 stays up", and his walk to portal #7 from inside it, "walk.blocked ... clear them" and "no fight through it" 890 times in 2.3 min) */
            for (int i = 0; i < ms.length; i++) { net.minecraft.world.entity.Mob m = stage[0] == 2655 ? (net.minecraft.world.entity.Mob) (i == 1 ? net.minecraft.world.entity.EntityType.SPIDER : net.minecraft.world.entity.EntityType.ZOMBIE).create(level) : stage[0] == 2650 ? (net.minecraft.world.entity.Mob) (i == 1 ? net.minecraft.world.entity.EntityType.SPIDER : i == 2 ? net.minecraft.world.entity.EntityType.ZOMBIE_VILLAGER : i == 3 ? net.minecraft.world.entity.EntityType.CREEPER : net.minecraft.world.entity.EntityType.ZOMBIE).create(level) : stage[0] == 2641 ? net.minecraft.world.entity.EntityType.SPIDER.create(level) : i < 2 ? net.minecraft.world.entity.EntityType.ZOMBIE.create(level) : net.minecraft.world.entity.EntityType.SKELETON.create(level); if (i == 2) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
                m.moveTo(ms[i].getX() + 0.5, ms[i].getY(), ms[i].getZ() + (stage[0] == 2641 || (stage[0] == 2650 || stage[0] == 2655) && i == 1 ? 0.29 : 0.5), 0, 0); /* (2641: a spider is 1.4 wide; centred in its cell its side was in his pillar, and it choked) */ m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(stage[0] == 2650 && i >= 3 ? null : c); coM.add(m); }
            coSaid = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1); return true; }
        if (t[0] < 46) return true;
        if (coT < 0) { // up his bare tower, that walk stopped by them from up here (his walker's own record of it), and walled in as "walling himself in up here" leaves him: three rings from the top tower block up, a lid off the north wall; its wait, then its teardown, then down his tower
            for (var p : PortalMap.net(c).portals) if (PortalMap.OW.equals(p.dim)) coP = p.at;
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); for (int y = -1; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(P.above(y).relative(d)); cells.add(P.above(2).north()); cells.add(P.above(2)); coAll = cells;
            java.util.List<Task> hut = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); for (BlockPos q : cells) hut.add(new Task.Place(q, Items.COBBLESTONE)); coW = new Task.Wait(600, false); hut.add(coW);
            for (int i = cells.size() - 1; i >= 0; i--) down.add(new Task.Break(cells.get(i))); down.add(new Task.Pillar(-1)); hut.addAll(down);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.pillarBlocks.clear(); c.failCount.clear(); c.failReason.clear(); c.lastStep = null;
            if (stage[0] != 2641 && stage[0] != 2650 && stage[0] != 2655) c.failCount.put("enter_portal", 2); if (stage[0] != 2641 && stage[0] != 2650 && stage[0] != 2655) c.failReason.put("enter_portal", "failed: couldn't get to portal #1 at " + ow.toShortString() + " (29 off) on the last try: 3 hostile(s) on the way, no way round them"); // (as live: it had failed twice from up here before he walled himself in, 01:42:50.574 and .661)
            for (int k = 0; k < high; k++) { level.setBlock(at.above(k), Blocks.COBBLESTONE.defaultBlockState(), 2); c.pillarBlocks.addFirst(at.above(k)); } for (BlockPos q : cells) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, P.getX() + 0.5, P.getY(), P.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.setHealth(20);
            if (coP != null && stage[0] != 2641 && stage[0] != 2650 && stage[0] != 2655) c.attempts.fail(com.claudemod.entity.life.Attempts.Kind.WALK, coP, c.tickCount, P, com.claudemod.entity.life.Attempts.Reason.BLOCKED_MOB, "3 hostile(s) on the way, no way round them", coM.get(0).getUUID());
            wg(c, "digInAt", P.immutable()); wg(c, "digInTick", c.tickCount); wg(c, "digInRise", high); wg(c, "digInTasks", hut);
            for (Task x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(coW); c.tasks.addAll(down); // (as queueCover leaves them)
            for (BlockPos q : cells) { com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); } // his box's blocks on his ledger, as his own hand books them
            c.nextPlanTick = c.tickCount; coT = t[0]; coLeave = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("cover.leave (")); return true; }
        if (t[0] % 10 == 0) for (var m : coM) if (m.isAlive()) { com.claudemod.entity.life.Perception.felt(c, m); if (stage[0] == 2641 || stage[0] == 2655 || stage[0] == 2650 && coM.indexOf(m) < 3) m.setTarget(c); else if (stage[0] == 2650) m.setTarget(null); } // heard at his tower's foot, as live ("unseen"); 2641's spiders after him all the while, as live
        if (coEnd < 0 && c.currentTask != coW && c.tasks.stream().noneMatch(x -> x == coW)) { coEnd = t[0]; c.tickCount += (10 - c.tickCount % 10) % 10; } // (his clock set to the tick after a tenth: the teardown's gate ran every 10th tick, and from here its first dig had 9 ticks to itself, a diamond pick through cobblestone takes 8. The base session saw it once under load, the lid out a tick before the gate chose his way toward them)
        net.minecraft.core.Direction sd = stage[0] == 2641 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.WEST; /* (the side they're on) */
        int gone = 0; boolean side = true; for (BlockPos q : coAll) if (!level.getBlockState(q).is(Blocks.COBBLESTONE)) { gone++; side &= q.equals(P.relative(sd)) || q.equals(P.above().relative(sd)); }
        boolean open = !level.getBlockState(P.relative(sd)).is(Blocks.COBBLESTONE) && !level.getBlockState(P.above().relative(sd)).is(Blocks.COBBLESTONE), left = c.blockPosition().distSqr(P) > 2;
        if ((t[0] - coT) % 200 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] " + stage[0] + " {} s: at {} of his box's cell, health {}, holding {}, doing {}, {} queued, steps {}, {} of his box out, its wait {}", (t[0] - coT) / 20, c.blockPosition().subtract(P).toShortString(), c.getHealth(), c.work.holdingCover(), c.currentTask, c.tasks.size(), c.skillQueue, gone, coEnd < 0 ? "on" : "over " + (t[0] - coEnd) / 20 + " s");
        if (stage[0] == 2655 ? c.isAlive() && gone == 0 && !left && t[0] - coT <= 20 * 45 : stage[0] == 2650 ? c.isAlive() && t[0] - coT <= 20 * 40 && (coLeave == null || coLeave.equals(com.claudemod.entity.life.MindLog.lastAbout("cover.leave ("))) : c.isAlive() && !open && !left && (coEnd < 0 ? t[0] - coT <= 20 * 240 : t[0] - coEnd <= 20 * 15)) return true;
        boolean walkOn = coP != null && c.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.WALK, coP, c.tickCount, 20 * 120);
        String how = (coEnd < 0 ? "its wait still on " + (t[0] - coT) / 20 + " s in" : "its wait over after " + (coEnd - coT) / 20 + " s; " + (t[0] - coEnd) / 20.0 + " s on " + gone + " of his box's " + coAll.size() + " blocks are out" + (gone == 0 ? "" : side ? ", all on the side they're on" : ", not only on the side they're on") + ", him " + (left ? "out of it" : "in it")) + ", health " + (c.isAlive() ? c.getHealth() : 0) + ", doing " + cut(c.currentTask) + ", " + c.tasks.size() + " queued; his cover: " + cut(com.claudemod.entity.life.MindLog.lastAbout("his cover at")) + "; his run: " + cut(com.claudemod.entity.life.MindLog.lastAbout("run.blocked")) + "; his portal step at the start: \"" + cut(coSaid) + "\"";
        if (stage[0] == 2650 || stage[0] == 2655) com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c);
        boolean alive = c.isAlive(); coM.forEach(m -> m.discard()); coM.clear(); frame(level, ow, false); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.work.forgetFight(); if (alive) c.setHealth(20); c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.failCount.clear(); c.failReason.clear(); c.attempts.clear(); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runBlocked"));
        done(c, level, at); for (BlockPos q : BlockPos.betweenClosed(lo, hi.atY(top))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level); c.nextPlanTick = c.tickCount + 20 * 900;
        ClaudeBodyTest.check(alive, "dead: " + how);
        if (stage[0] == 2655) { ClaudeBodyTest.check(gone == 0 && !left, "out of his box at 20 HP, armor 8, 14 food points, to a fight with the four after him in a cave: " + how + " || cover.leave: " + cut(com.claudemod.entity.life.MindLog.lastAbout("cover.leave ("))); ClaudeBodyTest.pass(stage, t, how); return true; }
        if (stage[0] == 2650) { String lv = com.claudemod.entity.life.MindLog.lastAbout("cover.leave ("); boolean asked = lv != null && !lv.equals(coLeave); String counted = c.work.coverFightForTest; ClaudeBodyTest.check(asked, "setup: no cover.leave asked in 40 s: " + how); ClaudeBodyTest.check(counted.equals("5 of 5"), "the fight out of his box priced on " + counted + " of those about him, the rest as a walk among them: " + how); ClaudeBodyTest.pass(stage, t, "cover.leave's fight priced on " + counted + " about him || " + how); return true; }
        ClaudeBodyTest.check(!coSaid.startsWith("failed") && coP != null, "setup: his walk to his portal never began: " + how);
        ClaudeBodyTest.check(coEnd > 0, "240 s in his box and its wait never ended, no choice to meet them to test: " + how);
        ClaudeBodyTest.check(open || left, "his cover's wait ended on his own choice with them still about, and 15 s on he's still shut in up his tower" + (walkOn ? "" : " (his walk's record gone meanwhile)") + ": " + how);
        ClaudeBodyTest.check(side, "his box opened on a side they aren't on, or by more than his way to them: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int rbT, rbAsk; private static boolean rbHeld; private static String rbDoing = ""; private static final java.util.List<net.minecraft.world.entity.Mob> rbM = new java.util.ArrayList<>();
    /** Stage 2555 (the same minute, 01:43:54.5: shut in his cover with its wait and teardown off his queue, "enter_portal ... failed: couldn't get to portal #7 at 537, -18, -213 (56 off) on the last try: 3 hostile(s) on the way, no way round them" three times in 0.2 s, and "run.blocked (...): his run again from here out (nothing has changed since it failed 0 s ago); wait ~577 s, then his run ~1010 s (...)": a wait of the run's own, cover.leave never asked in it, 577 s. The coordinator: "when the run was blocked by his own shut cover, a wait is never the answer"; "While it waits, cover.leave is still asked ..., so a cover he can leave ends the wait"). Here: World 21's moment (stage 2527's), him shut in his box with nothing of it queued, three husks 3 off on the side his portal is, his portal step failed 3 times on record: 3 s after his run's block is decided he is holding in his cover (its own wait, its own choice), his run still his job; and within 150 s that choice has him out, his box opened on the side they are on and no other, or left by the rock with its walls whole. */
    private static boolean blockedInCover(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), ow = o.offset(40, 0, 0);
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(o.relative(d)); put.add(o.relative(d).above()); } put.add(o.above(2));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); rbT = rbAsk = -1; rbHeld = false; rbDoing = ""; rbM.forEach(m -> m.discard()); rbM.clear(); }
        c.prefs.put("stay_close", "no"); if (rbT < 0) c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60), m -> !rbM.contains(m))) m.discard();
        if (t[0] == 10) { world21(c, h, level, mock, o, ow); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 20)); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.commandActive = false; frame(level, ow, true); return true; }
        if (t[0] < 30) return true;
        if (rbT < 0) { // shut in his box, its wait and teardown off his queue as the hostile gate leaves them, his portal step failed 3 times from in here
            for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            for (BlockPos p : new BlockPos[] {o.offset(3, 0, 1), o.offset(3, 0, -1), o.offset(4, 0, 0)}) { net.minecraft.world.entity.Mob m = net.minecraft.world.entity.EntityType.HUSK.create(level); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); rbM.add(m); com.claudemod.entity.life.Perception.felt(c, m); }
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.work.shutInForTest(o, put); c.tasks.clear();
            c.failCount.clear(); c.failCount.put("enter_portal", 3); c.failReason.put("enter_portal", "failed: couldn't get to portal #1 at " + ow.toShortString() + " (40 off) on the last try: 3 hostile(s) on the way, no way round them");
            c.lastStep = null; c.nextPlanTick = c.tickCount; rbT = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : rbM) if (m.isAlive()) com.claudemod.entity.life.Perception.felt(c, m);
        if (rbAsk < 0 && c.failCount.getOrDefault("enter_portal", 0) < 3) rbAsk = t[0];
        if (rbAsk < 0 && t[0] - rbT < 20 * 20) return true;
        if (rbAsk > 0 && t[0] - rbAsk < 60) return true;
        if (rbAsk > 0 && t[0] - rbAsk == 60) { rbHeld = c.work.holdingCover(); rbDoing = cut(c.currentTask) + ", " + c.tasks.size() + " queued, steps " + cut(c.skillQueue); }
        int gone = 0; boolean side = true; for (BlockPos q : put) if (!level.getBlockState(q).is(Blocks.COBBLESTONE)) { gone++; side &= q.equals(o.east()) || q.equals(o.east().above()); }
        boolean left = c.blockPosition().distSqr(o) > 2;
        if ((t[0] - rbT) % 200 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2555 {} s: holding {}, doing {}, {} queued, steps {}, {} of his box out", (t[0] - rbT) / 20, c.work.holdingCover(), c.currentTask, c.tasks.size(), c.skillQueue, gone);
        if (rbAsk > 0 && rbHeld && gone == 0 && !left && c.isAlive() && t[0] - rbAsk < 20 * 150) return true;
        boolean alive = c.isAlive(), kept = c.skillQueue.stream().anyMatch(x -> x.skill().equals("recover_drops") || x.skill().equals("enter_portal")) || c.lastStep != null && (c.lastStep.skill().equals("recover_drops") || c.lastStep.skill().equals("enter_portal"));
        String how = rbAsk < 0 ? "his run's block not decided in 20 s (failed " + c.failCount + ", doing " + cut(c.currentTask) + ", steps " + cut(c.skillQueue) + ")" : "3 s after his run's block was decided he was " + (rbHeld ? "holding in his cover" : "not holding in his cover") + ", doing " + rbDoing + "; " + (t[0] - rbAsk) / 20.0 + " s after it " + gone + " of his box's 9 blocks are out" + (gone == 0 ? "" : side ? ", all on the side they're on" : ", not only on the side they're on") + (left ? ", him out of it" : ", him in it") + ", health " + (alive ? c.getHealth() : 0) + "; his run.blocked: " + cut(com.claudemod.entity.life.MindLog.lastAbout("run.blocked")) + "; his cover: " + cut(com.claudemod.entity.life.MindLog.lastAbout("his cover at"));
        rbM.forEach(m -> m.discard()); rbM.clear(); frame(level, ow, false); for (BlockPos q : put) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.failCount.clear(); c.failReason.remove("enter_portal"); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runBlocked")); c.work.forgetFight(); c.pillarBlocks.clear(); done(c, level, o); c.nextPlanTick = c.tickCount + 20 * 900;
        ClaudeBodyTest.check(alive, "dead: " + how);
        ClaudeBodyTest.check(rbAsk > 0, "setup: " + how);
        ClaudeBodyTest.check(rbHeld, "his run was blocked from inside his own shut cover and took a wait of its own, his cover's hold not on and its choice not asked: " + how);
        ClaudeBodyTest.check(kept, "his run is no job of his after the block: " + how);
        ClaudeBodyTest.check(gone > 0 || left, "150 s on, his cover's own choice hasn't let him out: " + how);
        ClaudeBodyTest.check(side, "his box opened on a side they aren't on, or by more than his way to them: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int boT, boUp, boDown, boDup, boAgain; private static boolean boCorner; private static Task.Wait boW; private static java.util.List<BlockPos> boAll = java.util.List.of();
    /** Stage 2556 (World 21's copy 12-17 03:12:58-03:21:54, wip/reh-s1-0a01.log: a skeleton on him in the cave, "walling himself in at 575, 2, -227 (17 blocks, corners first; Skeleton 10 off)"; a corner with no face yet went behind the placements still queued, "dropping 23 queued tasks (first: Place) at WorkGoal.java:5292 (keeping 34 of the cover he's in: out of it first)", then keeping 68, 135, 268 inside 0.7 s: the re-queue copied his queue, wiped it through clearTasks, which keeps his cover's tasks, and added the copy back, so his box was in his queue 16 times, 550 tasks. 03:17:15 "252 s in his cover ... out to deal with it", all 17 blocks down by 03:17:32 and the next copy put them back in the same second with no choice made; 03:21:19 out again, back again, 481 still queued). Here: in a cave, his box's tasks as his cover leaves them, its first block a corner over a water cell with no face till the wall beside it is in: his queue holds each task once all through, the corner goes in, and once he's taken his box down nothing of it goes up again. */
    private static boolean boxOnce(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 67; BlockPos o = new BlockPos(61212, 1, 52412), at = o, corner = at.offset(1, 0, 1), lo = o.offset(-14, -6, -12), hi = o.offset(14, 0, 12);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); boT = boUp = boDown = -1; boDup = boAgain = 0; boCorner = false; boW = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
        if (t[0] == 10) {
            ocRock(level, lo, hi, top); for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -6), o.offset(8, 5, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave
            level.setBlock(corner.below(), Blocks.WATER.defaultBlockState(), 2 | 16); // (a water cell in the floor under the corner: nothing to set it against, and no column up from below)
            ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear();
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); return true; }
        if (t[0] < 30) return true;
        if (boT < 0) { // his box as walling himself in queues it: the corner first, the sides at his feet and head, a block to hang the lid off, the lid; its wait; down the other way round; its pickup
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); cells.add(corner); for (int y = 0; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(at.above(y).relative(d)); cells.add(at.above(2).north()); cells.add(at.above(2)); boAll = cells;
            java.util.List<Task> box = new java.util.ArrayList<>(); for (BlockPos q : cells) box.add(new Task.Place(q, Items.COBBLESTONE)); boW = new Task.Wait(400, false); box.add(boW);
            for (int i = cells.size() - 1; i >= 0; i--) box.add(new Task.Break(cells.get(i))); box.add(new Task.Pickup(40));
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true;
            for (Task x : box) if (x instanceof Task.Place || x instanceof Task.Break) com.claudemod.entity.life.Gate.shelter(c, x); for (BlockPos q : cells) c.pillarBlocks.addFirst(q);
            wg(c, "digInAt", at.immutable()); wg(c, "digInTick", c.tickCount); wg(c, "digInRise", 0); wg(c, "digInTasks", box); c.tasks.addAll(box); boT = t[0]; return true; }
        java.util.Set<Task> once = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()); once.addAll(c.tasks); boDup = Math.max(boDup, c.tasks.size() - once.size());
        int in = 0; for (BlockPos q : boAll) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) in++; boCorner |= level.getBlockState(corner).is(Blocks.COBBLESTONE);
        if (boUp < 0 && in >= boAll.size() - 1) boUp = t[0]; if (boUp > 0 && boDown < 0 && in == 0) boDown = t[0]; if (boDown > 0) boAgain = Math.max(boAgain, in);
        boolean idle = c.tasks.isEmpty() && c.currentTask == null;
        if (!(boDown > 0 && (idle && t[0] - boDown > 40 || t[0] - boDown > 20 * 20)) && t[0] - boT < 20 * 90) return true;
        String how = (boUp < 0 ? "his box never up in " + (t[0] - boT) / 20 + " s (" + in + " of " + boAll.size() + " in)" : "his box up " + (boUp - boT) / 20.0 + " s in" + (boDown < 0 ? ", never down again" : ", down " + (boDown - boT) / 20.0 + " s in; " + (t[0] - boDown) / 20.0 + " s on " + (boAgain == 0 ? "nothing of it has gone up again" : boAgain + " block(s) of it went up again"))) + "; the most tasks in his queue twice at once: " + boDup + "; its corner over the water " + (boCorner ? "went in" : "never went in") + "; " + c.tasks.size() + " queued, doing " + cut(c.currentTask) + "; last about his queue: " + cut(com.claudemod.entity.life.MindLog.lastAbout("queue"));
        for (BlockPos q : BlockPos.betweenClosed(lo, hi.atY(top))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); wg(c, "digInAt", null); wg(c, "digInTasks", null); c.attempts.clear();
        ClaudeBodyTest.hEnd(c, level, at); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        ClaudeBodyTest.check(boUp > 0 && boDown > 0, "setup: " + how);
        ClaudeBodyTest.check(boDup == 0, "his cover's tasks in his queue twice after one block of it was put behind the others for its face: " + how);
        ClaudeBodyTest.check(boAgain == 0, "his box went up again once he had taken it down, with no choice made: " + how);
        ClaudeBodyTest.check(boCorner, "the corner put behind the others for its face never went in: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int hfT, hfEnd; private static Task.Wait hfW; private static net.minecraft.world.entity.Mob hfM; private static java.util.List<BlockPos> hfAll = java.util.List.of();
    /** Stage 2557 (the same run: in that box with one skeleton heard 10-13 off, health 17 with food 17 and nothing to eat, so no healing to come, "cover.leave (1 hostile(s) about (0 creeper(s)), health 17, armor 6, 70 s in): stay up ~70 s (70 s sat out so far); out to them ~223 s (0 creeper(s) and 1 other(s) to meet); fight ~540 s": stay up, and so on every 10 s till the seconds sat passed 223, "252 s in his cover with Skeleton 13 off (heard or felt) still about: out to deal with it"; 221 s the next time at 20 HP. The hold was priced by what he had sat, not by what holding still gained him. The coordinator: "the hold's price is what holding gains from now on (healing he still needs, the mob leaving), never the seconds already sat"). Here: in a cave in his box, iron chestplate and a diamond sword, health 17 and food 17 with nothing to eat, one skeleton heard 10 off: when its minute is up he is out to it, within 75 s of walling in. */
    private static boolean holdForNothing(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 67; BlockPos o = new BlockPos(61412, 1, 52412), at = o, lo = o.offset(-14, -6, -12), hi = o.offset(18, 0, 12);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); hfT = hfEnd = -1; hfW = null; if (hfM != null) hfM.discard(); hfM = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(80), m -> m != hfM)) m.discard();
        if (t[0] == 10) {
            ocRock(level, lo, hi, top); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -6), o.offset(13, 5, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave
            ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight();
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); return true; }
        if (t[0] < 30) return true;
        if (hfT < 0) { // walled in as walling himself in leaves him, its blocks in and its wait on; the skeleton out in the cave 10 off, heard through his walls
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); for (int y = 0; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(at.above(y).relative(d)); cells.add(at.above(2)); hfAll = cells;
            java.util.List<Task> box = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); for (BlockPos q : cells) box.add(new Task.Place(q, Items.COBBLESTONE)); hfW = new Task.Wait(400, false); box.add(hfW);
            for (int i = cells.size() - 1; i >= 0; i--) down.add(new Task.Break(cells.get(i))); down.add(new Task.Pickup(40)); box.addAll(down);
            for (BlockPos q : cells) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            hfM = net.minecraft.world.entity.EntityType.SKELETON.create(level); hfM.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); hfM.moveTo(at.getX() + 10.5, at.getY(), at.getZ() + 0.5, 90, 0); hfM.setNoAi(true); hfM.setPersistenceRequired(); level.addFreshEntity(hfM);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true; c.setHealth(17); c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0);
            wg(c, "digInAt", at.immutable()); wg(c, "digInTick", c.tickCount); wg(c, "digInRise", 0); wg(c, "digInTasks", box);
            for (Task x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(hfW); c.tasks.addAll(down); hfT = t[0]; return true; }
        if (t[0] % 20 == 0 && hfM.isAlive()) com.claudemod.entity.life.Perception.noteHeardTest(c, hfM);
        if (hfEnd < 0 && c.currentTask != hfW && c.tasks.stream().noneMatch(x -> x == hfW)) hfEnd = t[0];
        if ((t[0] - hfT) % 200 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2557 {} s: health {}, food {}, holding {}, doing {}, {} queued; {}", (t[0] - hfT) / 20, c.getHealth(), c.getFoodData().getFoodLevel(), c.work.holdingCover(), c.currentTask, c.tasks.size(), cut(com.claudemod.entity.life.MindLog.lastAbout("cover.leave")));
        if (c.isAlive() && hfEnd < 0 && t[0] - hfT < 20 * 85) return true;
        int gone = 0; for (BlockPos q : hfAll) if (!level.getBlockState(q).is(Blocks.COBBLESTONE)) gone++;
        String how = (hfEnd < 0 ? "its wait still on " + (t[0] - hfT) / 20 + " s in" : "its wait over " + (hfEnd - hfT) / 20.0 + " s in") + ", health " + (c.isAlive() ? c.getHealth() : 0) + ", food " + c.getFoodData().getFoodLevel() + ", " + gone + " of his box's " + hfAll.size() + " blocks out, doing " + cut(c.currentTask) + "; his choice: " + cut(com.claudemod.entity.life.MindLog.lastAbout("cover.leave"));
        boolean alive = c.isAlive(); hfM.discard(); hfM = null; for (BlockPos q : BlockPos.betweenClosed(lo, hi.atY(top))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); wg(c, "digInAt", null); wg(c, "digInTasks", null); c.attempts.clear(); c.work.forgetFight(); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20);
        ClaudeBodyTest.hEnd(c, level, at); c.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead: " + how);
        ClaudeBodyTest.check(hfEnd > 0 && hfEnd - hfT <= 20 * 75, "healed as far as he can be, one skeleton heard 10 off, and he sits on in his box past its minute for the seconds he has sat, which gain him nothing: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int ssT, ssLeft, ssBroke; private static BlockPos ssF; private static boolean ssCooked;
    /** Stage 2558 (World 21's copy 12-17 03:56:19-03:59:26, wip/reh-s1-b82c.log: his furnace set down at 354, 65, -251 with 3 cod in it; "while the furnace works (3 left, 29s): spotted 3 logs blocks nearby", a walk 46 off with its take queued behind it. The take-up as he walks off read that as leaving it for good: it marked its one go (5 minutes) and, with no plain walk to that spot, said "left for when he's next by it". 40 s later he stood beside it taking his fish and the mark kept it standing; "[Claude litter] left his furnace at 354, 65, -251 standing" at 03:59:26, there when the run ended. With a walk to it, the same pass takes a furnace up with its fish half cooked). Here: his furnace set down by his own hand on open stone, a raw cod and fuel in it, its take in his queue behind a walk 22 off: it stands till his fish is out, and when he then walks 40 off it is in his pack. */
    private static boolean stationSideTrip(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61612, 63, 52412), side = o.offset(22, 0, 0), far = o.offset(40, 0, 3), lo = o.offset(-8, -5, -8), hi = o.offset(48, 5, 8);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(20, 0, 0)); ticket(level, far); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); ssT = ssLeft = ssBroke = -1; ssF = null; ssCooked = false; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.lastStep = null;
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.FURNACE)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { // his furnace down by his own hand and loaded, the smelt his step, a walk 22 off and its take behind that: his side job while it cooks
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            ssF = com.claudemod.director.ClaudeLife.testPlaceNextTo(c, level, Items.FURNACE); ClaudeBodyTest.check(ssF != null && c.tempStations.contains(ssF) && level.getBlockEntity(ssF) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity, "setup: his furnace not set down as a station for now (" + ssF + ")");
            var fe = (net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity) level.getBlockEntity(ssF); fe.setItem(0, new ItemStack(Items.COD, 1)); fe.setItem(1, new ItemStack(Items.OAK_PLANKS, 2));
            c.lastStep = new com.claudemod.entity.life.Skills.Step("smelt", "cooked_cod", 1, "near_you");
            c.tasks.add(new Task.GoTo(side, 1.5)); c.tasks.add(new Task.FurnaceTake(ssF)); ssT = t[0]; return true; }
        boolean stands = level.getBlockState(ssF).is(Blocks.FURNACE); int cooked = c.getInventory().countItem(Items.COOKED_COD), have = c.getInventory().countItem(Items.FURNACE);
        if (!stands && ssBroke < 0) { ssBroke = t[0]; ssCooked = cooked >= 1; }
        if (ssLeft < 0 && stands && cooked >= 1 && c.tasks.isEmpty() && c.currentTask == null) { c.lastStep = null; c.tasks.add(new Task.GoTo(far, 2)); ssLeft = t[0]; } // his fish is out: now he leaves for good
        if (!(ssBroke > 0 && (!ssCooked || have >= 1 || t[0] - ssBroke > 20 * 10)) && t[0] - ssT < 20 * 75) return true;
        int raw = c.getInventory().countItem(Items.COD);
        String how = "his furnace " + (ssBroke < 0 ? "still stands " + (t[0] - ssT) / 20 + " s on" : "taken up " + (ssBroke - ssT) / 20.0 + " s after its fish went in" + (ssCooked ? ", his fish out before that" : ", its own take still in his queue")) + (ssLeft > 0 ? "; he left for good " + (ssLeft - ssT) / 20.0 + " s in" : "; he never left for good") + "; on him: " + cooked + " cooked, " + raw + " raw, " + have + " furnace(s); him " + (int) Math.sqrt(c.blockPosition().distSqr(ssF)) + " off doing " + cut(c.currentTask) + "; last about it: " + cut(com.claudemod.entity.life.MindLog.lastAbout(ssF.toShortString()));
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.myStations.clear(); c.tempStations.clear(); c.lastStep = null; com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(ssBroke < 0 || ssCooked, "his furnace taken up while its fish cooked, with its own take in his queue behind a walk: " + how);
        ClaudeBodyTest.check(ssBroke > 0 && have >= 1 && cooked >= 1, "his furnace left standing after he took his fish and walked off: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2559 (the same run 03:56:19: fishing from his bank at 357, 63, -249 he set his furnace at 354, 65, -251, the top of an iceberg 3 off across the water and 2 over his feet, the nearest cell in his hand's reach that the water rule left him. "no plain walk back to it from 356, 62, -250"; the way to its take was "made one (MAY_DIG: 8 digs)", 8 packed ice dug out of the berg, and it stood there when the run ended). Here: on a one-block islet in water, a block of packed ice 3 off whose top is the only floor in his hand's reach: no furnace goes down on it, and it stays in his pack. */
    private static boolean stationNoWalk(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61812, 63, 52412), lo = o.offset(-10, -6, -10), hi = o.offset(10, 6, 10);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() < o.getY() - 3 ? Blocks.STONE : q.getY() < o.getY() ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int y = o.getY() - 3; y < o.getY(); y++) level.setBlock(o.atY(y), Blocks.STONE.defaultBlockState(), 2 | 16); // his islet
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -3, -1), o.offset(-3, 1, 1))) level.setBlock(q, Blocks.PACKED_ICE.defaultBlockState(), 2 | 16); // the berg: its top 2 over his feet, 3 off
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 2, -1), o.offset(-4, 2, 1))) level.setBlock(q, Blocks.PACKED_ICE.defaultBlockState(), 2 | 16); // (a higher back to it: a face he sees from the islet)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.lastStep = null;
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.FURNACE)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
        BlockPos f = com.claudemod.director.ClaudeLife.testPlaceNextTo(c, level, Items.FURNACE); int have = c.getInventory().countItem(Items.FURNACE);
        String how = (f == null ? "no furnace set down, " + have + " in his pack" : "his furnace set down at " + f.subtract(o).toShortString() + " from his feet (" + (f.getY() - o.getY()) + " up, across the water), " + have + " in his pack") + "; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("not setting his furnace down"));
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.myStations.clear(); c.tempStations.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(f == null && have == 1, "his furnace set where his hand reaches and no walk does, on an islet with a berg's top the only floor in reach: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int ffT, ffAsk, ffEnd, ffHeld, ffIn; private static String ffLine, ffAgain; private static boolean ffTap, ffOn; private static final java.util.List<String> ffSaid = new java.util.concurrent.CopyOnWriteArrayList<>();
    /** The cave by 581, 21, -244 in World 21's save, read 12-17: x 574..586 along each row, y 31 down to 8 ('/' between rows), one string a z from -246 to -237. '.' air, '#' rock, 'c' cobblestone, 'k' cobbled deepslate, 'S' a water source, 'f' falling water, 1-7 flowing water of that level. */
    private static final String[] FF_ROWS = {
        "...##########/......#######/............./............./............./............./............./............./............./............./............./............./............./............./............./............./............./............./...........##/.........####/........#####/......#######/6543#########/#############",
        ".....########/............./............./............./............./............./............./............./............./............./............./............./............./............./............./............./............./............./............#/.........####/.......######/....#########/54321########/#############",
        "........#####/............#/............#/............./............#/............./............./............./.......c...../.......c...../.......c...../............./.......c...../............./............./............./............./............./............./..........###/....2..##.###/....f########/4321f1#######/#############",
        ".....ff....##/.....ff....##/.....ff.....#/.....ff.....#/.....ff....##/.....ff.....#/.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff....../.....ff11..##/....1ff##.2##/....f####1f##/4321f1##2c###/########f####",
        "....f...1f.#S/....f...ff##S/....f...ff##S/....f...ff##S/....f...ff.##/....f...ff..#/....f...ff..#/....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ff.../....f...ffc../....f.11ff.##/....f1fc##1##/....f#fc#2###/3211f1fc1f###/#######cff###",
        ".....ff11c##S/.....ffffc##S/.....ffffc##S/.....ffff1##S/.....fffff.#S/.....fffff.##/.....fffff..#/.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff.../.....fffff1../.....ffffff../.....ffffff.#/....1fff##f##/..6.fff######/#1f1ffk######/######k######",
        ".......fff##S/.......fff.#S/.......fff##S/.......fff##S/.......fff##S/.......fff###/.......fff..#/.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../.......fff.../....211fff###/..5##########/##k2##.######/######..#####",
        ".........f.#S/.........f.#S/.........f.#S/.........f.#S/.........f.#S/.........f###/.........f..#/.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.........f.../.....2211f#.#/..43######..#/##########..#/##########.##",
        "...........#S/...........#S/...........#S/...........#S/...........#S/..........###/...........##/............./............./............./............./............./............./............./............./............./............./............./............./............./.....33221###/54321f#######/f############/#############",
        "...........#S/...........#S/...........#S/...........#S/...........#S/..........##S/...........##/............#/............./............./............./............./............./............./............./............./............./............./............./............./......4332###/.54321f######/1f###########/#############"
    };
    /** Full lines of his fetch choices (his mind log keeps 60 lines cut at 220 characters, and a price sits further along its line). */
    private static void tapFetch() { if (ffTap) return; ffTap = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2574", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!ffOn) return; String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude decide] tidy.fetch") || m.contains("gave up reaching")) ffSaid.add(m); } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static int priced(String line, String option) { var m = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(option) + " ~(\\d+) s").matcher(line == null ? "" : line); return m.find() ? Integer.parseInt(m.group(1)) : -1; }
    private static String picked(String line) { return line == null ? "nothing asked" : line.substring(line.lastIndexOf(": ") + 2).replace(" (Decide.choose)", ""); }
    private static String prices(String line) { if (line == null) return "nothing asked"; String p = line.substring(Math.max(0, line.indexOf("take them up now"))).replace(" (Decide.choose)", ""); return p.length() > 420 ? p.substring(0, 420) + "..." : p; }
    /** Stage 2574 (World 21's copy 12-17 05:24:45-05:28:39, wip/reh-s1-8bb4.log: at the foot of his route's 44-block drop into the water at 579, 11, -240, "tidy.fetch (3 of his temporary blocks at 581, 21, -244: ...): take them up now ~7 s (~6 s there and back, 16 blocks, dark there (light 0) ~1 s ...); leave them for now ~45 s". An old pillar of his, 12 up beside a waterfall. "no way to the cobblestone at 581, 23, -244 on foot: made one (0 digs, 1 blocks put down, 14 walks; 139 ms)", up the falling water: a made way with nothing dug kept the straight line's price. 131 s at the fall's foot ("WALK at 579, 12, -241 failed: NO_PATH", "stuck for 45s at 578, 11, -240"), 13 s up it, "PLACE at 580, 19, -242 failed: NO_FACE nothing to place it against", "gave up reaching 581, 23, -244 (he's at 579, 27, -243)", down and the same again for the next block; two of the three taken from the pillar's top at 05:28:37, back on his route at 05:28:39. 3 min 50 s for a fetch priced ~7 s). Here: that cave cell for cell, him at the fall's foot on a walk 58 west, the three on his ledger. A fetch he takes is over within 1.5 times its own price + 5 s and no later than leaving them was priced; one he leaves has him on his walk again within 15 s.
     *  Stage 2577: a go that doesn't go as it was priced. A plain tunnel, his three blocks 12 east of him, his walk 51 west; the stage sets him back at his start each time he is within 7 of them (out of his reach). His go is over once it has cost what leaving them was priced at, and his next pass from there prices them with what that go cost.
     *  Stage 2578: the fall itself, as a way made for him takes it: from its foot to its cell 9 up (580, 20, -241) within 20 s. In the run his path finder, asked from inside the fall, started from the column's top and its first step led him back out at the foot. */
    private static boolean fallFetch(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean washed = stage[0] == 2577, climb = stage[0] == 2578;
        BlockPos o = new BlockPos(62412, 30, 52412), far = o.offset(-53, 2, 6), lo = o.offset(-62, -1, -1), hi = o.offset(13, 24, 10), top = o.offset(6, 12, 5); // o: the save's 574, 8, -246; top: the fall's cell 580, 20, -241
        BlockPos foot = washed ? o.offset(-2, 2, 6) : o.offset(5, 3, 6); // (the save's 579, 11, -240, where his drop ended)
        BlockPos[] pile = washed ? new BlockPos[] {o.offset(10, 4, 6), o.offset(10, 3, 6), o.offset(10, 2, 6)} : new BlockPos[] {o.offset(7, 15, 2), o.offset(7, 14, 2), o.offset(7, 13, 2), o.offset(7, 11, 2)}; // his old pillar's 581, 23/22/21, -244 and the one under them at 19 (a drop of 2 under it: it stays)
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, far}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 4, q); // (4: the cave spans four chunks, and with 2 only the middle one ticked him; each crossing stood him still till his own tickets moved)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); ffT = ffAsk = ffEnd = ffHeld = ffIn = -1; ffLine = ffAgain = null; ffSaid.clear(); tapFetch(); ffOn = true; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-61, 2, 5), o.offset(washed ? 12 : -1, 4, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave on west, where his route went: a plain walk
            if (washed) for (BlockPos q : pile) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16);
            else for (int z = 0; z < FF_ROWS.length; z++) { String[] ys = FF_ROWS[z].split("/"); for (int r = 0; r < ys.length; r++) for (int x = 0; x < ys[r].length(); x++) { char k = ys[r].charAt(x); BlockPos q = o.offset(x, ys.length - 1 - r, z);
                if (k != '#') level.setBlock(q, k == '.' ? Blocks.AIR.defaultBlockState() : k == 'c' ? Blocks.COBBLESTONE.defaultBlockState() : k == 'k' ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, k == 'S' ? 0 : k == 'f' ? 8 : k - '0'), 2 | 16);
                if (r == 0 && (k == 'f' || k == 'S')) level.setBlock(q.above(), Blocks.WATER.defaultBlockState(), 2 | 16); } } // (the fall comes from higher up: a source in the roof over each of its columns, rock round it)
            ClaudeBodyTest.hStart(c, h, level, mock, foot); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_SALMON, 2)}) c.getInventory().add(it);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); return true; }
        if (t[0] < 70) return true; // (the water settled as the save had it)
        if (ffT < 0) { ffT = t[0]; c.teleportTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5);
            if (climb) { c.tasks.add(new Task.GoTo(top, 0.9)); return true; }
            try { var k = com.claudemod.entity.life.TempLedger.Entry.class.getDeclaredConstructor(BlockPos.class, String.class, String.class, long.class, String.class, String.class); k.setAccessible(true);
                for (BlockPos q : pile) com.claudemod.entity.life.TempLedger.book(c).put(q.immutable(), k.newInstance(q.immutable(), "cobblestone", "pillar", level.getGameTime(), "", "")); } catch (Exception e) { ClaudeBodyTest.check(false, "setup: no ledger entry: " + e); }
            c.tickCount += (32 - c.tickCount % 20) % 20; // (the tidy asks once a second, on tick 13 of 20: on his next tick. His walk is 51 off and a far walk 48: a batch's tick phase had him inside 48 before it asked)
            c.tasks.add(new Task.GoTo(far, 2)); return true; }
        if (climb) { BlockPos me = c.blockPosition();
            if (ffIn < 0 && me.getY() > foot.getY() && level.getFluidState(me).is(net.minecraft.tags.FluidTags.WATER) && level.getFluidState(me.above()).is(net.minecraft.tags.FluidTags.WATER)) ffIn = t[0]; // off the shelf, in the fall
            if (ffEnd < 0 && me.getY() >= top.getY() && Math.abs(me.getX() - top.getX()) <= 1 && Math.abs(me.getZ() - top.getZ()) <= 1) ffEnd = t[0];
            if (ffEnd < 0 && t[0] - ffT < 20 * 120) return true;
            String how = (ffIn < 0 ? "never in the fall" : "in the fall " + (ffIn - ffT) / 20.0 + " s on") + ", " + (ffEnd < 0 ? "not at its cell 9 up in " + (t[0] - ffT) / 20.0 + " s, him at " + me.subtract(o).offset(574, 8, -246).toShortString() + " of the save" : "at its cell 9 up " + (ffEnd - ffT) / 20.0 + " s on (" + String.format("%.2f", (ffEnd - ffIn) / 20.0 / 8) + " s a cell up it)") + ", health " + c.getHealth() + ", air " + c.getAirSupply() + ", doing " + (c.currentTask == null ? "null" : c.currentTask.getClass().getSimpleName()) + ", " + c.tasks.size() + " queued";
            ffOn = false; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.getNavigation().stop(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, foot);
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
            ClaudeBodyTest.check(ffEnd > 0 && ffEnd - ffT <= 20 * 20, "from the fall's foot to its cell 9 up, a way made for him up the falling water, not in 20 s: " + how);
            ClaudeBodyTest.pass(stage, t, how); return true; }
        java.util.function.Predicate<BlockPos> onIt = q -> new Task.Break(q).equals(c.currentTask) || c.tasks.contains(new Task.Break(q));
        int up = 0, going = 0; for (int i = 0; i < 3; i++) { if (level.getBlockState(pile[i]).is(Blocks.COBBLESTONE)) up++; if (onIt.test(pile[i])) going++; }
        if (ffLine == null) for (String m : ffSaid) if (m.startsWith("[Claude decide] tidy.fetch") && m.contains("temporary blocks at " + pile[2].toShortString())) { ffLine = m; ffAsk = t[0]; break; }
        int take = priced(ffLine, "take them up now"), leave = priced(ffLine, "leave them for now"); boolean took = picked(ffLine).equals("take them up now");
        if (washed && ffHeld < 0 && c.getX() >= pile[0].getX() - 7) c.teleportTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5); // set back at his start: the way didn't go as it was priced
        if (washed && ffAsk > 0 && took && ffHeld < 0 && going == 0 && t[0] - ffAsk > 40) { ffHeld = t[0]; // his go at them is over with them still up: by them again a minute on, his next pass
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getNavigation().stop(); c.teleportTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5);
            for (int i = 0; i < 3; i++) { var e = com.claudemod.entity.life.TempLedger.entry(c, pile[i]); if (e != null) { e.triedAt = -1; e.blocked = ""; e.awayAfterTry = false; } }
            return true; }
        if (washed && ffHeld > 0 && ffAgain == null) { if (t[0] == ffHeld + 5) try { var m = com.claudemod.entity.life.TempLedger.class.getDeclaredMethod("tidy", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); m.invoke(null, c, level); } catch (Exception e) { ClaudeBodyTest.check(false, "no call: " + e); }
            if (t[0] > ffHeld + 5) for (String m : ffSaid) if (m != ffLine && m.startsWith("[Claude decide] tidy.fetch") && m.contains("temporary blocks at ")) ffAgain = m; }
        if (!washed && ffEnd < 0 && ffAsk > 0 && c.getX() < o.getX() - 3) ffEnd = t[0]; // in the cave on west: on his walk again
        boolean over = washed ? ffAgain != null || ffHeld > 0 && t[0] > ffHeld + 40 : ffEnd > 0;
        if (!over && t[0] - ffT < 20 * 300 && !(ffAsk < 0 && t[0] - ffT > 20 * 30)) return true;
        long gaveUp = ffSaid.stream().filter(m -> m.contains("gave up reaching")).count(); double goS = ((washed ? ffHeld : ffEnd) - ffAsk) / 20.0;
        String how = "asked " + (ffAsk < 0 ? "never" : (ffAsk - ffT) / 20.0 + " s into his walk") + ": " + prices(ffLine) + "; "
            + (washed ? (ffHeld < 0 ? "his go at them never over in " + (t[0] - Math.max(ffAsk, ffT)) / 20.0 + " s" : "his go at them over after " + goS + " s") + "; his next pass: " + prices(ffAgain)
                      : ffEnd < 0 ? "not back on his walk in " + (t[0] - Math.max(ffAsk, ffT)) / 20.0 + " s, him at " + c.blockPosition().subtract(o).offset(574, 8, -246).toShortString() + " of the save" : "back on his walk " + goS + " s on")
            + ", " + up + " of 3 still up, " + gaveUp + " gave-up line(s), health " + c.getHealth() + ", doing " + (c.currentTask == null ? "null" : c.currentTask.getClass().getSimpleName()) + ", " + c.tasks.size() + " queued";
        ffOn = false; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.getNavigation().stop(); com.claudemod.entity.life.TempLedger.reset(c);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, foot);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(ffAsk > 0, "setup: the tidy never asked about his pile: " + how);
        if (!washed) ClaudeBodyTest.check(ffEnd > 0 && goS <= (took ? Math.min(1.5 * take + 5, leave) : 15), took ? "a fetch of 3 blocks up beside a waterfall took longer than 1.5 times its own price + 5 s, or longer than leaving them was priced: " + how : "he left his 3 blocks by the waterfall and was not on his walk again in 15 s: " + how);
        else { ClaudeBodyTest.check(took, "setup: he left them at the first ask, no go to set back: " + how);
            ClaudeBodyTest.check(ffHeld > 0 && goS <= Math.max(leave, 2 * take) + 5, "set back at his start again and again, his go at them went on past what leaving them was priced at: " + how);
            ClaudeBodyTest.check(ffAgain != null && priced(ffAgain, "take them up now") >= goS - 2 && picked(ffAgain).equals("leave them for now"), "his next pass priced the pile as if the last go had never been: " + how); }
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int lcT, lcEnd, nbT, nbEnd, fzT, fzEnd, bsT, bsAfterPour; private static boolean fzPut, bsPour; private static java.util.Map<BlockPos, net.minecraft.world.level.block.Block> lcWas; private static net.minecraft.core.Direction nbDir; private static ClaudeEntity.MineShape nbShape; private static net.minecraft.world.entity.Mob bsM;
    /** Stage 2580 (World 21's copy 12-17 08:07:59-08:08:07, wip/reh-s1-f155.log: at the top of his shaft in the lake by his house, floating at 373, 62, -247 under the shore's lip, "craft diamond_pickaxe -> over to the crafting table first": "a notch for his crafting_table at 374, 62, -247 (east of him at 373, 62, -247)" into the bank's sand, "a Cobblestone in under his feet at 373, 61, -247, the dig from standing", "sand over 374, 62, -247 comes down into it: dug again till it stays open", the sand over his head down on him (2 HP), "placing crafting_table at 374, 62, -247 gave up ...: the cell's filled already, sand there", a second notch north in the sandstone under three more sand. Left: a slot four deep in the bank about 10 from his house, a cobblestone in the lake). Here: the lake's corner under such a bank (sand east of him, sandstone under sand north, ice on the lake, a lip over his head), one craft asked where he floats: made, his table back in his pack, every block of the bank and the lake as it was. */
    private static boolean lakeCraft(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int sea = level.getSeaLevel(), W = sea >= 40 && sea <= 120 ? sea - 1 : 64; // (the lake's top a cell under sea level as in the save, where his rule for a station by water applies)
        BlockPos a = new BlockPos(62612, W, 52412), lo = a.offset(-12, -6, -12), hi = a.offset(12, 8, 12);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, a);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); lcT = lcEnd = -1; lcWas = null; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(a).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) { boolean lake = q.getX() <= a.getX() && q.getZ() >= a.getZ(); int y = q.getY(); // the lake a quarter of the box, 3 deep, iced over; the shore sand 4 high round it
                level.setBlock(q, (y > W + 3 ? Blocks.AIR : lake ? (y > W ? Blocks.AIR : y == W ? Blocks.ICE : y >= W - 2 ? Blocks.WATER : Blocks.STONE) : y >= W ? Blocks.SAND : Blocks.STONE).defaultBlockState(), 2 | 16); }
            level.setBlock(a, Blocks.WATER.defaultBlockState(), 2 | 16); level.setBlock(a.north(), Blocks.SANDSTONE.defaultBlockState(), 2 | 16); // his cell open water; the bank's foot north of him sandstone under its sand
            level.setBlock(a.above(2), Blocks.SANDSTONE.defaultBlockState(), 2 | 16); level.setBlock(a.above(3), Blocks.SANDSTONE.defaultBlockState(), 2 | 16); // the lip over his head (sandstone here: sand set by hand falls)
            ClaudeBodyTest.hStart(c, h, level, mock, a); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.pillarBlocks.clear(); c.myStations.clear(); c.tempStations.clear(); c.notches.clear();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.STICK, 4)}) c.getInventory().add(x);
            return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) {
            c.teleportTo(a.getX() + 0.5, a.getY(), a.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            lcWas = new java.util.HashMap<>(); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) lcWas.put(q.immutable(), level.getBlockState(q).getBlock());
            c.skillQueue.add(new Step("craft", "stone_sword", 1)); lcT = t[0]; return true; }
        boolean idle = c.currentTask == null && c.tasks.isEmpty() && c.skillQueue.isEmpty(), tableBack = c.getInventory().countItem(Items.CRAFTING_TABLE) == 1, made = c.getInventory().countItem(Items.STONE_SWORD) > 0;
        if (lcEnd < 0 && idle && tableBack && made) lcEnd = t[0];
        if (!(lcEnd > 0 && t[0] - lcEnd >= 60) && t[0] - lcT < 20 * 60) return true;
        java.util.List<String> changed = new java.util.ArrayList<>(); int ice = 0; for (var e : lcWas.entrySet()) { var now = level.getBlockState(e.getKey()).getBlock(); if (e.getValue() == Blocks.ICE && now == Blocks.WATER) ice++; /* (his way out of the hole in the ice, under the lip: the walk's own dig) */ else if (now != e.getValue()) changed.add(e.getValue().getName().getString() + " -> " + now.getName().getString() + " at " + e.getKey().subtract(a).toShortString()); }
        java.util.Collections.sort(changed);
        String how = (made ? "the sword made" : "no sword") + (lcEnd < 0 ? ", not done " + (t[0] - lcT) / 20 + " s in" : ", done " + (lcEnd - lcT) / 20.0 + " s in") + ", his table " + (tableBack ? "back in his pack" : "not in his pack (" + c.getInventory().countItem(Items.CRAFTING_TABLE) + ")") + ", him at " + c.blockPosition().subtract(a).toShortString() + " of the lake's top cell, health " + c.getHealth() + "; " + changed.size() + " cell(s) of the bank and the lake changed, " + ice + " ice broken on his way out" + (changed.isEmpty() ? "" : ": " + cut(changed.subList(0, Math.min(8, changed.size())))) + "; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("crafting_table"));
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.pillarBlocks.clear(); c.notches.clear(); c.myStations.clear(); c.tempStations.clear(); com.claudemod.entity.life.TempLedger.reset(c); ClaudeBodyTest.hEnd(c, level, a); com.claudemod.entity.nav.Route.forgetTrail(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(made && lcEnd > 0 && lcEnd - lcT <= 20 * 40, "a craft asked at the top of his shaft in the lake: not made with his table back in his pack in 40 s: " + how);
        ClaudeBodyTest.check(changed.isEmpty() && ice <= 2, "one craft at the lake's edge, and the bank or the lake is not as it was: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2581 (the same seconds: "done at the table at 373, 62, -248: back in his pocket", and the notch he had cut for it stayed open; in his mine an emptied notch is his wall's own and takes the next craft's table, stage 2572, anywhere else it is a hole he left). Here: sealed in two cells of a tunnel in plain stone, no mine of his near, one craft: made, his table back in his pack, and 10 s on no cell of his walls open. */
    private static boolean notchBack(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62812, 30, 52412), lo = o.offset(-8, -4, -8), hi = o.offset(8, 6, 8);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); nbT = nbEnd = -1; nbDir = c.mineDir; nbShape = c.mineShape; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {o, o.above(), o.east(), o.east().above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.notches.clear(); c.lastStep = null;
            c.mineDir = net.minecraft.core.Direction.SOUTH; if (c.mineShape == null) c.mineShape = new ClaudeEntity.MineShape(2, 3, 4, 8, 6, "left"); // (a mine of his somewhere, as in the world: the walls are read off its settings)
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.STICK, 4)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (nbT < 0) { nbT = t[0]; c.skillQueue.add(new Step("craft", "stone_sword", 1)); return true; }
        boolean idle = c.currentTask == null && c.tasks.isEmpty() && c.skillQueue.isEmpty(), tableBack = c.getInventory().countItem(Items.CRAFTING_TABLE) == 1, made = c.getInventory().countItem(Items.STONE_SWORD) > 0;
        if (nbEnd < 0 && idle && tableBack && made) nbEnd = t[0];
        if (!(nbEnd > 0 && t[0] - nbEnd >= 200) && t[0] - nbT < 20 * 45) return true;
        java.util.List<String> open = new java.util.ArrayList<>(); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty() && !(q.getY() - o.getY() >= 0 && q.getY() - o.getY() <= 1 && q.getZ() == o.getZ() && q.getX() - o.getX() >= 0 && q.getX() - o.getX() <= 1)) open.add(q.subtract(o).toShortString());
        int patched = 0; for (BlockPos q : BlockPos.betweenClosed(lo, hi)) if (!level.getBlockState(q).is(Blocks.STONE) && !level.getBlockState(q).getCollisionShape(level, q).isEmpty()) patched++;
        String how = (made ? "the sword made" : "no sword") + (nbEnd < 0 ? ", not done " + (t[0] - nbT) / 20 + " s in" : ", done " + (nbEnd - nbT) / 20.0 + " s in") + ", his table " + (tableBack ? "back in his pack" : "not in his pack (" + c.getInventory().countItem(Items.CRAFTING_TABLE) + ")") + "; open cells of his walls 10 s on: " + (open.isEmpty() ? "none" : open) + ", " + patched + " cell(s) filled with other than their stone; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("notch"));
        c.mineDir = nbDir; c.mineShape = nbShape; c.notches.clear(); c.myStations.clear(); c.tempStations.clear(); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(made && nbEnd > 0 && nbEnd - nbT <= 20 * 20, "sealed in a tunnel, one craft: not made with his table back in his pack in 20 s: " + how);
        ClaudeBodyTest.check(open.isEmpty(), "the notch he cut for his table, in no mine of his, still open 10 s after the table went back in his pack: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2582 (the same seconds: "sand at 374, 62, -247: floating in the water at 373, 62, -247 it's ~4 s a block, a Cobblestone in under his feet at 373, 61, -247, the dig from standing". Put into water, that block read as a plug and was on none of his lists). Here: floating at the top of a column of water three deep in plain stone, a dig asked into the stone beside him: the block goes in under his feet, the dig is done from standing, and 10 s on that block is back in his pack and the water where it was. */
    private static boolean footing(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63012, 30, 52412), lo = o.offset(-5, -5, -5), hi = o.offset(5, 5, 5), dig = o.east();
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); fzT = fzEnd = -1; fzPut = false; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (int k = 0; k <= 2; k++) level.setBlock(o.below(k), Blocks.WATER.defaultBlockState(), 2 | 16); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o.above(2), Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.pillarBlocks.clear();
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 16)}) c.getInventory().add(it); return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new Task.Break(dig)); fzT = t[0]; return true; }
        fzPut |= level.getBlockState(o.below()).is(Blocks.COBBLESTONE);
        if (fzEnd < 0 && level.getBlockState(dig).isAir()) fzEnd = t[0];
        if (!(fzEnd > 0 && t[0] - fzEnd >= 200) && t[0] - fzT < 20 * 45) return true;
        boolean up = !level.getBlockState(o.below()).is(Blocks.COBBLESTONE), wet = !level.getFluidState(o.below()).isEmpty(); int cobble = c.getInventory().countItem(Items.COBBLESTONE);
        String how = (fzEnd < 0 ? "the dig not done " + (t[0] - fzT) / 20 + " s in" : "the dig done " + (fzEnd - fzT) / 20.0 + " s in") + ", a block under his feet for it " + (fzPut ? "set" : "never set") + "; 10 s on that cell holds " + level.getBlockState(o.below()).getBlock().getName().getString() + ", cobblestone on him " + cobble + " of 16, him at " + c.blockPosition().subtract(o).toShortString() + " of the water's top; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("under his feet"));
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(fzPut, "setup: he dug it floating, no block set under his feet: " + how);
        ClaudeBodyTest.check(fzEnd > 0 && fzEnd - fzT <= 20 * 20, "the dig from standing in the water not done in 20 s: " + how);
        ClaudeBodyTest.check(up && wet && cobble >= 16, "the block he set under his feet for the dig still stands in the water 10 s after it, or is not back in his pack: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2583 (World 21's copy 12-17 08:13:04, wip/reh-s1-f155.log, GEAR GONE 1 diamond_sword: his clutch's water poured on a 13-block fall onto a zombie, "Zombie 1.6 off: his Diamond Sword out (WorkGoal.drawFor)" and "filled his bucket at 531, -18, -215" in one tick, then "made a iron_sword for the fight"; his pack before: diamond_sword 1, after: none. The sound of his own bucket, played where he stands, was given to the zombie standing on him, 1.6 off being his own eye height; the sword came into his hand in the middle of the bucket's use and the bucket's result was set into his hand over it). Here: a zombie standing on him, his water poured at his feet and taken back: his sword, and one full bucket, still his. */
    private static boolean bucketSword(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63212, 30, 52412), lo = o.offset(-6, -3, -6), hi = o.offset(6, 5, 6);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); bsT = bsAfterPour = -1; bsPour = false; if (bsM != null) bsM.discard(); bsM = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null;
            c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.WATER_BUCKET)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            var m = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); m.moveTo(o.getX() + 1.1, o.getY(), o.getZ() + 0.5, 90, 0); m.setNoAi(true); m.setSilent(true); m.setPersistenceRequired(); level.addFreshEntity(m); bsM = m; bsT = t[0]; return true; }
        if (t[0] == 45) { bsPour = c.hold(s -> s.is(Items.WATER_BUCKET)); c.getLookControl().faceNow(net.minecraft.world.phys.Vec3.atCenterOf(o.below()).add(0, 0.5, 0)); bsPour = bsPour && c.useHeld(); bsAfterPour = c.getInventory().countItem(Items.DIAMOND_SWORD); return true; } // his water at his own feet, as his clutch pours it
        if (t[0] == 50) { c.clutchAt = o; c.clutchTick = c.tickCount; com.claudemod.director.ClaudeLife.fillBucket(c, level); return true; } // and taken back, as his clutch takes it
        if (t[0] < 70) return true;
        int sword = c.getInventory().countItem(Items.DIAMOND_SWORD), full = c.getInventory().countItem(Items.WATER_BUCKET), empty = c.getInventory().countItem(Items.BUCKET);
        String how = "his water " + (bsPour ? "poured at his feet" : "not poured") + " with a zombie standing on him: diamond swords on him after the pour " + bsAfterPour + ", after the refill " + sword + "; water buckets " + full + ", empty buckets " + empty + ", in hand " + c.getMainHandItem().getItem() + "; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("drawFor"));
        if (bsM != null) bsM.discard(); bsM = null; c.work.forgetFight(); c.urgentAttacker = null; c.clutchAt = null; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setHealth(20);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(bsPour, "setup: his water never poured: " + how);
        ClaudeBodyTest.check(bsAfterPour == 1 && sword == 1, "his own bucket's click, a zombie standing on him, and his diamond sword is gone from his pack: " + how);
        ClaudeBodyTest.check(full == 1 && empty == 0, "his water not back in his one bucket: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int naT, naK, naEnd; private static net.minecraft.core.Direction naDir; private static ClaudeEntity.MineShape naShape;
    /** Stage 2572 (World 21's copy 12-17 05:17:51-05:18:30, wip/reh-s1-8bb4.log: sealed in his own tunnel at 408, 26, -241 he made a pick, a sword and a furnace, one craft after the other. "a notch for his crafting_table at 407, 26, -241 (west of him at 408, 26, -241)", the table back in his pack after the craft; the next craft read that emptied notch as a hole in the wall and dug a second one north; the third had no wall left: "could not find a spot to put a crafting table at 408, 26, -241: 410, 26, -241 across a hole in the wall; 406, 26, -241 across a hole in the wall; 408, 26, -243 across a hole in the wall; 411, 26, -244 no plain walk to it", "craft furnace -> failed: to craft furnace you are missing a crafting table nearby", and a way through the rock to his mine's table 24 off, 31 s for a 3 s craft). Here: sealed in two cells of a tunnel in plain stone, three crafts one after the other: all three made where he stands, his table back in his pack, one notch in his walls. */
    private static boolean notchAgain(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62212, 30, 52412), lo = o.offset(-8, -4, -8), hi = o.offset(8, 6, 8);
        net.minecraft.world.item.Item[] want = {Items.STONE_SWORD, Items.STONE_SHOVEL, Items.FURNACE}; String[] names = {"stone_sword", "stone_shovel", "furnace"};
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TempLedger.reset(c); naT = naEnd = -1; naK = 0; naDir = c.mineDir; naShape = c.mineShape; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {o, o.above(), o.east(), o.east().above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // his tunnel's two cells, shut at both ends
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.myStations.clear(); c.tempStations.clear(); c.notches.clear(); c.lastStep = null;
            c.mineDir = net.minecraft.core.Direction.SOUTH; if (c.mineShape == null) c.mineShape = new ClaudeEntity.MineShape(2, 3, 4, 8, 6, "left"); // (a mine of his somewhere, as in the world: the walls are read off its settings)
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COBBLESTONE, 16), new ItemStack(Items.STICK, 4)}) c.getInventory().add(it); return true; }
        if (t[0] < 30) return true;
        if (naT < 0) naT = t[0];
        boolean idle = c.currentTask == null && c.tasks.isEmpty() && c.skillQueue.isEmpty(), tableBack = c.getInventory().countItem(Items.CRAFTING_TABLE) == 1;
        int made = 0; for (var w : want) if (c.getInventory().countItem(w) > 0) made++;
        if (idle && tableBack && made == naK && naK < want.length) { c.skillQueue.add(new Step("craft", names[naK], 1)); naK++; return true; } // one craft, the table back in his pack, then the next: as the run's separate plans did
        if (naEnd < 0 && idle && tableBack && made == want.length) naEnd = t[0];
        if (naEnd < 0 && t[0] - naT < 20 * 45) return true;
        int open = -4; for (BlockPos q : BlockPos.betweenClosed(lo, hi)) if (!level.getBlockState(q).is(Blocks.STONE)) open++;
        boolean here = c.blockPosition().equals(o) || c.blockPosition().equals(o.east());
        String how = made + " of 3 made in " + ((naEnd < 0 ? t[0] : naEnd) - naT) / 20.0 + " s (" + naK + " asked), his table " + (tableBack ? "back in his pack" : "not in his pack (" + c.getInventory().countItem(Items.CRAFTING_TABLE) + ")") + ", " + open + " cell(s) of his walls no longer their rock, him " + (here ? "where he stood" : "at " + c.blockPosition().subtract(o).toShortString() + " of his start") + "; said: " + cut(com.claudemod.entity.life.MindLog.lastAbout("could not find a spot"));
        c.mineDir = naDir; c.mineShape = naShape; c.notches.clear(); c.myStations.clear(); c.tempStations.clear(); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(made == want.length && naEnd > 0 && naEnd - naT <= 20 * 25, "sealed in his tunnel, three crafts one after the other, not all made where he stood in 25 s: " + how);
        ClaudeBodyTest.check(open <= 1 && here, "a new hole in his wall for each craft, or out of his tunnel for a table: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int slT, slEnd; private static boolean slRan, slLake; private static float slHp;
    /** Stage 2570 (the same run 03:47:51-03:47:56, and counted runs s1-2b63 and s1-0a01 before it: his shaft up from his first cover came up through the lake by his house at 373, 62, -247, under a lip of the shore two sand thick with open air between it and the water; the lake's ice, open to the sky, on two sides of him. The land over his own column read 66, so with his head out of the water he was "4 under the land": the open cells beside his head at 372, 63, -247 and 373, 63, -246 were walled as gaps in his shaft, "put down by WorkGoal.doShaft: his build, it stays", and the lip dug. Two blocks on the lake by his house in each of those runs). Here: up through 5 of rock and 3 of water under such a lip (sandstone here: sand set by hand falls), ice on the lake beside him: his shaft ends with his head out, nothing of his set over the lake's top, the lip whole. */
    private static boolean shaftUnderLip(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int W = 64; BlockPos o = new BlockPos(62012, W - 9, 52412), a = o.atY(W), shore = new BlockPos(o.getX() + 5, W + 4, o.getZ() - 5), lo = new BlockPos(o.getX() - 12, W - 14, o.getZ() - 12), hi = new BlockPos(o.getX() + 12, W + 8, o.getZ() + 12);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); slT = slEnd = -1; slRan = slLake = false; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) { boolean lake = q.getX() <= o.getX() && q.getZ() >= o.getZ(); int y = q.getY(); // the lake a quarter of the box, 3 deep, iced over; the shore sand 4 high round it
                level.setBlock(q, (y > W + 3 ? Blocks.AIR : lake ? (y > W ? Blocks.AIR : y == W ? Blocks.ICE : y >= W - 2 ? Blocks.WATER : Blocks.STONE) : y >= W ? Blocks.SAND : Blocks.STONE).defaultBlockState(), 2 | 16); }
            level.setBlock(a, Blocks.WATER.defaultBlockState(), 2 | 16); level.setBlock(a.above(2), Blocks.SANDSTONE.defaultBlockState(), 2 | 16); level.setBlock(a.above(3), Blocks.SANDSTONE.defaultBlockState(), 2 | 16); // his column: open water at the top, air, the shore's lip over that
            level.setBlock(o, Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); // (under the ground from the first tick: from the shore he can see the lake's open water, and a shaft that knows of water over it goes aside in the rock and never comes up in the lake. On unchanged code this stage passed that way at the start of a batch)
 mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.lastStep = null; c.pillarBlocks.clear();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = -4000; for (int z = -2; z <= 2; z++) rows.add(new int[] {n++, shore.getX(), shore.getY(), shore.getZ() + z}); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            c.tasks.add(new Task.Shaft(o, W + 1)); slT = t[0]; slHp = 20; return true; }
        if (!slLake) for (BlockPos q : BlockPos.betweenClosed(a.offset(-3, -3, -3), a.offset(3, 0, 3))) com.claudemod.entity.life.Perception.forgetWater(c, q); // (a drip from the rock over him can tell him of the lake a second before he digs into it, and then he rightly goes round in the rock: not this stage's case. "water dripping from the ceiling at 62012, 61, 52412", 1 batch in 3)
        slHp = Math.min(slHp, c.isAlive() ? c.getHealth() : 0); boolean shaft = c.currentTask instanceof Task.Shaft || c.tasks.stream().anyMatch(x -> x instanceof Task.Shaft); slRan |= c.currentTask instanceof Task.Shaft; slLake |= c.isInWater() && c.getBlockX() == a.getX() && c.getBlockZ() == a.getZ();
        if (slEnd < 0 && slRan && !shaft) slEnd = t[0];
        if (c.isAlive() && !(slEnd > 0 && t[0] - slEnd >= 40) && t[0] - slT < 20 * 60) return true;
        java.util.List<String> put = new java.util.ArrayList<>(); for (BlockPos q : BlockPos.betweenClosed(a.offset(-3, 1, 0), a.offset(0, 3, 3))) if (!(q.getX() == a.getX() && q.getZ() == a.getZ()) && !level.getBlockState(q).isAir()) put.add(level.getBlockState(q).getBlock().getName().getString() + " at " + q.subtract(a).toShortString());
        boolean lip = level.getBlockState(a.above(2)).is(Blocks.SANDSTONE) && level.getBlockState(a.above(3)).is(Blocks.SANDSTONE), alive = c.isAlive();
        String how = (slEnd < 0 ? "his shaft still on " + (t[0] - slT) / 20 + " s in" : "his shaft over " + (slEnd - slT) / 20.0 + " s in") + ", him at " + c.blockPosition().subtract(a).toShortString() + " from the lake's top cell, health " + (alive ? c.getHealth() : 0) + " (lowest " + slHp + "); over the lake's top beside him: " + (put.isEmpty() ? "nothing" : put) + "; the lip over him " + (lip ? "whole" : "dug") + "; last of his shaft: " + cut(com.claudemod.entity.life.MindLog.lastAbout("[Claude shaft]"));
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.pillarBlocks.clear(); com.claudemod.entity.life.TempLedger.reset(c); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && slEnd > 0 && slEnd - slT <= 20 * 45, "not out of his shaft in 45 s, 5 of rock and 3 of water: " + how);
        ClaudeBodyTest.check(put.isEmpty(), "his shaft walled the open air at the lake's top, his blocks left standing on the ice: " + how);
        ClaudeBodyTest.check(lip, "his head out of the water with open sky beside it, and the shore's lip over him dug as ground still to go: " + how);
        ClaudeBodyTest.check(slLake, "setup: his shaft never came up through the lake (he knew of its water and went round in the rock): " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static String obA;
    /** Stage 2537 (World 21's copy 12-16 21:10:14, counted run 1 on 091b9554: "ore.where (iron_ore): the iron_ore seen at 385, 47, -236 ~12 s (16 off, there and back, ...); my mine ~148 s", the ore 16 under the sand he stood on, shut in since he filled his shaft beside it, a pond 3 off. His walker's way to it went down through the pond: 240 s, out of air three times, 20 -> 5 HP, both his meals). Here: an iron ore he saw, shut in the stone 16 under him, a pond 3 off that he has looked at, his mine 100 off: the mine, not that ore. Then the same ore under a spot with no water he knows of: that ore, its dig in the price. */
    private static boolean oreByPond(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59812, 68, 52412), dry = o.offset(24, 0, 0); if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; var seen = com.claudemod.director.ClaudeLife.seenOre(c); Step st = new Step("strip_mine", "iron_ore", 1, "near_you");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -22, -10), o.offset(34, 6, 10))) level.setBlock(q, (q.getY() >= o.getY() ? Blocks.AIR : q.getY() >= o.getY() - 3 ? Blocks.SAND : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -6, -3), o.offset(-1, -1, -2))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // (the pond, its top level with the sand, where the live one lay from him: 383-384, 56..62, -240..-239 from 385, 63, -237)
            for (BlockPos p : new BlockPos[] {o, dry}) level.setBlock(p.offset(0, -16, 1), Blocks.IRON_ORE.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_COD, 5)}) c.getInventory().add(it);
        }
        if (t[0] == 30) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear(); c.stairStart = o.offset(100, 0, 0);
            seen.clear(); seen.add(o.offset(0, -16, 1)); com.claudemod.entity.life.Perception.lookRound(c, null); } // (he saw it on his way up, and looks round where he stands)
        if (t[0] == 90) { boolean knows = false; for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -6, -3), o.offset(-1, -1, -2))) knows |= com.claudemod.entity.life.Perception.knowsWater(c, q);
            ClaudeBodyTest.check(knows, "setup: the pond 2 off him not seen in a look round");
            c.tasks.clear(); obA = com.claudemod.director.ClaudeLife.seenOreFirst(c, mock[0], level, st, "iron_ore"); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear();
            c.teleportTo(dry.getX() + 0.5, dry.getY(), dry.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); seen.clear(); seen.add(dry.offset(0, -16, 1)); }
        if (t[0] == 100) { String b = com.claudemod.director.ClaudeLife.seenOreFirst(c, mock[0], level, st, "iron_ore"), how = "an iron ore shut in the stone 16 under him, his mine 100 off; a pond he knows 2 off: " + (obA == null ? "the mine" : cut(obA)) + "; no water known: " + (b == null ? "the mine" : cut(b));
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear(); seen.clear(); c.stairStart = null; ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            ClaudeBodyTest.check(obA == null, "the ore under the pond's bank taken at a straight line's price: " + how); ClaudeBodyTest.check(b != null, "a shut-in ore with no water by it left for the mine: " + how); ClaudeBodyTest.pass(stage, t, how); }
        return true;
    }
    private static net.minecraft.world.entity.item.ItemEntity pgA, pgB; private static int pgT;
    /** Stage 2538 (counted run 1 on 091b9554 21:37:17-19: all 36 stacks of his pile at 110, 37, 73 "left the world: ... (despawned), age 6000 ticks (295 s counted on the pile)", him 12-17 off; 2 s on, him on the spot, "his pile at 110, 37, 73 in the_nether: collected (300 s loaded)"). Here: his pile 3 off him, none of it his to pick up, both its stacks despawned: gone, not collected, and his word for it not "back in my pack". */
    private static boolean pileGone(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60012, 100, 52412), pile = o.offset(-3, 0, 0); // (the pile well inside his chunk, dropped still: a stack that hops over the chunk's edge is out of the ticking one and never ages) if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); DeathLog.reset(c); pgA = pgB = null; pgT = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, 3, 6))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); }
        if (t[0] >= 20 && pgT < 0) { if (!level.isPositionEntityTicking(pile) && t[0] < 400) return true; pgT = t[0]; // (dropped once its chunk ticks: in one not yet ticking the stacks don't age)
            pgA = new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD), 0, 0, 0); pgB = new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 1.5, new ItemStack(Items.SHIELD), 0, 0, 0);
            pgA.setPickUpDelay(32767); pgB.setPickUpDelay(32767); level.addFreshEntity(pgA); level.addFreshEntity(pgB); DeathLog.died(c, level, pile, java.util.List.of(pgA, pgB)); pgA.lifespan = pgA.getAge() + 10; pgB.lifespan = pgB.getAge() + 10;
        }
        if (pgT > 0 && t[0] > pgT + 5 && (!pgA.isAlive() && !pgB.isAlive() || t[0] >= pgT + 400)) { boolean gone = !pgA.isAlive() && !pgB.isAlive(); // (their age runs behind the stage's count) if (!gone) { pgA.discard(); pgB.discard(); }
            DeathLog.tick(c, level); var l = DeathLog.of(c); String st = l.isEmpty() ? "no death on file" : l.get(l.size() - 1).status, word = DeathLog.nothingLeft(c, level.dimension().location().getPath(), true);
            String how = "his pile 3 off, both its stacks despawned, none picked up: \"" + st + "\"; his word: " + cut(word);
            DeathLog.reset(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); pgA = pgB = null; pgT = 0; ClaudeBodyTest.hEnd(c, level, o);
            ClaudeBodyTest.check(gone, "setup: the pile's stacks didn't despawn"); ClaudeBodyTest.check(st.startsWith("gone") && !word.contains("back in my pack"), how); ClaudeBodyTest.pass(stage, t, how); }
        return true;
    }
    private static int stHold, stDay;
    /** Stage 2539 (World 21's copy 12-16 21:08:42-21:10:12, counted run 1 on 091b9554: his shaft held "3 under the land at 386, 60, -236: ... it's night"; 11 s on, "dropping 2 queued tasks (first: Shaft) at ClaudeLife.java:519" and "respawned: going back for his things first", no death: the restart's pending-pile flag, held back 3m45s by the mobs at his last death, his run back queued since 21:05:38. The hold was then read as "a covered pit ... its state lost to a restart" and left at first light by a pillar of spruce logs, 39 cobblestone and 63 cobbled deepslate on him; logs at 386, 57..62, -236, the top one in the beach's sand). Here: a shaft up under 5 of sand at night, his run back queued, that flag set as he holds: at first light he's out by the shaft, no log in its column, its last 3 blocks sand, no hole. */
    private static boolean shaftTop(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60212, 55, 52412); int top = 67; BlockPos to = new BlockPos(o.getX() + 170, top + 1, o.getZ()); if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o); // (his walk on 170 off, dawn 80 s off, as then: the wait is the cheaper)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); DeathLog.reset(c); stHold = stDay = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -4, -8), new BlockPos(o.getX() + 14, top + 6, o.getZ() + 8))) { int y = q.getY(); level.setBlock(q, (y > top ? Blocks.AIR : y >= top - 4 ? Blocks.SAND : y >= top - 7 ? Blocks.SANDSTONE : Blocks.STONE).defaultBlockState(), 2 | 16); }
            for (int y = 0; y <= 1; y++) level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(22300); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 39), new ItemStack(Items.COBBLED_DEEPSLATE, 63), new ItemStack(Items.SPRUCE_LOG, 19), new ItemStack(Items.DIRT, 4), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 5)}) c.getInventory().add(x); // (his pack of 21:08:42)
            return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.recoverPending = false;
            c.skillQueue.add(new Step("recover_drops", "", 1)); c.tasks.add(new Task.Shaft(o, top + 1)); c.tasks.add(new Task.GoTo(to, 2)); return true; } // (his run back queued, the way out of the ground in hand first: 21:05:38)
        if (stHold < 0) { boolean late = t[0] > 30 + 20 * 60; if (c.getY() >= top - 2.1 && c.currentTask instanceof Task.Wait || late) { stHold = t[0]; c.recoverPending = true;
                if (late) { String at = c.blockPosition().toShortString() + " doing " + c.currentTask; c.tasks.clear(); c.skillQueue.clear(); c.recoverPending = false; level.setDayTime(3000); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.check(false, "setup: no hold under the land at night in 60 s: at " + at); } }
            return true; }
        if (stDay < 0) { if (t[0] >= stHold + 20 * 12) { stDay = t[0]; level.setDayTime(1000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(48))) e.discard(); } return true; }
        boolean busy = c.currentTask instanceof Task.Shaft || c.currentTask instanceof Task.Pillar || c.tasks.stream().anyMatch(x -> x instanceof Task.Shaft || x instanceof Task.Pillar), up = c.getY() >= top + 0.9 && c.onGround() && !busy;
        if (!up && t[0] < stDay + 20 * 60) return true;
        int logs = 0, open = 0, odd = 0; String col = ""; for (int y = o.getY(); y <= top; y++) { BlockPos q = o.atY(y); var s = level.getBlockState(q); if (s.is(net.minecraft.tags.BlockTags.LOGS)) logs++; if (s.getCollisionShape(level, q).isEmpty()) open++; if (y >= top - 2 && !s.is(Blocks.SAND) && !s.is(Blocks.DIRT)) odd++; if (y >= top - 7) col += (col.isEmpty() ? "" : ", ") + s.getBlock().getName().getString(); }
        String how = (up ? "out at the land " : "not out (at " + c.blockPosition().toShortString() + " doing " + c.currentTask + ") ") + (t[0] - stDay) / 20 + " s after first light, his column's top 8 from under: " + col + "; " + logs + " log(s), " + open + " open cell(s) in it";
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.recoverPending = false; DeathLog.reset(c); level.setDayTime(3000); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); com.claudemod.entity.nav.Route.forgetTrail(c);
        ClaudeBodyTest.check(up, how); ClaudeBodyTest.check(logs == 0, "his logs up his shaft with 39 cobblestone and 63 cobbled deepslate on him: " + how); ClaudeBodyTest.check(open == 0 && odd == 0, "his shaft's top not like the ground round it: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2540 (stage 2439 in a batch on the change of 2535, 12-16 22:40:34: "up to the surface ~90 s (22 up from 3 under his floor and 7 along": the dig down refused, "a 6-block drop under it", the line's digs "no way to it", then "[Claude shaft] straight up from 52811, 58, 52812", one down in his own cell: up through his lid to the two skeletons). The shaft priced is that column: a way in that ended short of its foot is no shaft from where he stands. Here: shut in a cell in the rock, a shaft in hand whose foot is 5 off and 3 down, no way in dug: 3 s on he's in his cell and its roof stands. */
    private static boolean shaftFoot(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60412, 40, 52412); int top = 67; if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -6, -8), new BlockPos(o.getX() + 8, top + 6, o.getZ() + 8))) level.setBlock(q, (q.getY() > top ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (int y = 0; y <= 1; y++) level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new Task.Shaft(o.offset(5, -3, 0), top + 1)); return true; }
        if (t[0] < 30 + 20 * 3) return true;
        boolean roof = level.getBlockState(o.above(2)).is(Blocks.STONE), in = c.blockPosition().equals(o); String how = "3 s on " + (in ? "in his cell" : "at " + c.blockPosition().subtract(o).toShortString() + " of it") + ", its roof " + (roof ? "standing" : "dug") + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ClaudeBodyTest.check(roof && in, "a shaft started 5 off its foot, up from where he stood: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int bwT, bwBuilt, bwPast, bwStill, bwStillMax, pfT; private static float bwHp; private static BlockPos bwLast; private static String bwStood = "", pfSaid = "";
    /** Stage 2519 (World 21's copy 12-16 14:01:18-14:03:25, wip/reh-r6f-1.log: his steps down to the lava at 532, -21, -201 for his portal's obsidian came down on a lake under the rock: a breach at his level plugged, then "3 down under the floor" beside it, "hit water at 532, 0, -202: plugging 3 source block(s)", "placing cobblestone at 532, -1, -202 gave up ...: never a block under himself", "gave up walking to 532, -1, -202 after 20s ...: BLOCKED_FLUID", "stuck for 45s ... UNKNOWN (no target)" twice: 124 s afloat in his own hole till the plan thought again). The save's own ground (tools/mca_extract.py, w21_borewater: x 522..556, y -26..12, z -220..-190), him at the foot of his steps at 532, 2, -202 with the breach west of it plugged and known, his mine 150 off, the same walk. Past the lake in a player's time: dry, 6 off his steps' foot and 6 under it within 75 s, never 20 s in one spot, never hurt. Where he is at 150 s is said, not asserted: from the lake's far side the way on to the lava lies down a cave 12 high, his walker's (stages 2522, 2523). */
    private static boolean boreWater(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(532, 2, -202), lava = new BlockPos(532, -21, -201);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, at);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); bwT = bwBuilt = bwPast = -1; bwStill = bwStillMax = 0; bwLast = null; bwStood = ""; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_borewater");
        if (bwBuilt < 0) { if (!ClaudeBodyTest.w15Slice(level, w, t[0] - 20)) return true;
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, w.y0() - 1, w.z1() + 1))) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2 | 16); // (the box's own floor: its lava lake lies on its lowest row)
            bwBuilt = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
        if (t[0] == bwBuilt + 10) {
            for (int i = 0; i <= 3; i++) for (int yy = 2; yy <= 3; yy++) level.setBlock(new BlockPos(532 + i, yy + i, -202), Blocks.AIR.defaultBlockState(), 2 | 16); // his steps' last four cells, down from the east
            for (BlockPos q : new BlockPos[] {new BlockPos(531, 2, -202), new BlockPos(531, 2, -203)}) { // the breach his level cut opened, plugged: the water he saw there, as his dig showed it to him
                for (net.minecraft.core.Direction d0 : net.minecraft.core.Direction.values()) com.claudemod.entity.life.Perception.sawCell(c, level, q.relative(d0)); com.claudemod.entity.life.Perception.sawCell(c, level, q);
                level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.builtCells(c).put(q, "WorkGoal.doBreak:3109"); }
            ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.mineFace = new BlockPos(389, 3, -245); // (his mine 150 off, as it was: no ore of these caves is his to stop for, ClaudeLife.mineSpottedOre)
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 13), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COOKED_COD, 20)}) c.getInventory().add(x);
            return true; }
        if (t[0] == bwBuilt + 40) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            com.claudemod.entity.nav.Route.trailForTest(c, new int[][] {{-80, 536, 6, -202}, {-60, 535, 5, -202}, {-40, 534, 4, -202}, {-20, 533, 3, -202}, {0, 532, 2, -202}}); // (the steps he came down by)
            c.tasks.add(new Task.GoTo(lava, 6.0)); bwT = t[0]; bwHp = 20; return true; } // (build_portal's own walk to the lava he had seen: within 6 of it)
        if (bwT < 0) return true;
        int s = t[0] - bwT; float hp = c.isAlive() ? c.getHealth() : 0; bwHp = Math.min(bwHp, hp); BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ());
        if (bwPast < 0) { if (bwLast == null || f.distManhattan(bwLast) >= 2) { bwLast = f; bwStill = 0; } else if (++bwStill > bwStillMax) { bwStillMax = bwStill; bwStood = f.toShortString() + (c.isInWater() ? " in water" : "") + " doing " + c.currentTask; }
            if (c.onGround() && !c.isInWater() && f.getY() <= at.getY() - 6 && Math.abs(f.getX() - at.getX()) + Math.abs(f.getZ() - at.getZ()) >= 6) { bwPast = s; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2519 past the lake at {} s: at {}", s / 20.0, f.toShortString()); } }
        boolean there = f.distSqr(lava) <= 7 * 7 && (c.onGround() || c.isInWater());
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2519 {} s: at {}, health {}, in water {}, doing {}, {} queued, {} s in one spot at the longest ({})", s / 20, f.toShortString(), hp, c.isInWater(), c.currentTask, c.tasks.size(), bwStillMax / 20, bwStood);
        if (c.isAlive() && !there && s < 20 * 150) return true;
        String how = (bwPast < 0 ? "never past the lake" : "past the lake at " + bwPast / 20.0 + " s") + ", " + (there ? "by the lava at " + s / 20.0 + " s" : "not by the lava at 150 s") + ", at " + f.toShortString() + " (" + (int) Math.sqrt(f.distSqr(lava)) + " off it), health " + (int) hp + " (lowest " + (int) bwHp + "), " + bwStillMax / 20 + " s in one spot at the longest on his way past (" + bwStood + "), doing " + c.currentTask + ", " + c.tasks.size() + " queued";
        boolean alive = c.isAlive(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.mineFace = null; if (alive) c.setHealth(20);
        done(c, level, at); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, w.y1() + 1, w.z1() + 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && bwHp >= 14, "hurt on his way down: " + how);
        ClaudeBodyTest.check(bwPast >= 0 && bwPast <= 20 * 75, "not past the lake in 75 s (dry, 6 off his steps' foot and 6 under it; a player's ~40 s): " + how);
        ClaudeBodyTest.check(bwStillMax <= 20 * 20, "over 20 s in one spot on his way past the lake: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2520 (the same run, 14:03:25: 13 blocks of rock from his lit portal #7, "enter_portal -> walking to my portal at 537, -18, -213", "the walk to 537, -18, -213 failed 0 s ago: skipped this time (1 of 3)", and a tenth of a second on "enter_portal -> failed: no lit portal within 24, and none of mine I know of"; iron boots smelted instead). His portal lit in its room, him shut in rock 5 west of it, 18 over it and 11 south as he was: no step of his fails, and he stands in his portal inside 100 s, dug to. */
    private static boolean portalDug(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 70, 60300), p = o.offset(5, -18, -11), lo = o.offset(-8, -24, -20), hi = o.offset(14, 6, 8);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, p); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); pfT = -1; pfSaid = ""; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, 0, -2), p.offset(3, 3, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the portal's room
            for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) level.setBlock(p.offset(x, y, 0), (x >= 0 && x <= 1 && y >= 0 && y <= 2 ? Blocks.NETHER_PORTAL : Blocks.OBSIDIAN).defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {o, o.above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // his cell in the rock
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 13), new ItemStack(Items.COOKED_COD, 12)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), p); c.skillQueue.add(new Step("enter_portal", "", 1)); pfT = t[0]; return true; }
        if (pfT < 0) return true;
        int s = t[0] - pfT; BlockPos f = c.blockPosition(); boolean went = c.level() != level, in = went || level.getBlockState(f).is(Blocks.NETHER_PORTAL) || level.getBlockState(f.above()).is(Blocks.NETHER_PORTAL);
        if (pfSaid.isEmpty() && s > 2) { String l = com.claudemod.entity.life.MindLog.lastAbout("enter_portal -> failed"); if (!l.startsWith("(no line")) pfSaid = l; }
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2520 {} s: at {} ({} off his portal), doing {}, {} queued, steps {}", s / 20, f.subtract(o).toShortString(), (int) Math.sqrt(f.distSqr(p)), c.currentTask, c.tasks.size(), c.skillQueue);
        if (c.isAlive() && !in && pfSaid.isEmpty() && s < 20 * 100) return true;
        String how = s / 20.0 + " s, at " + f.subtract(o).toShortString() + " of his cell (" + (int) Math.sqrt(f.distSqr(p)) + " off his portal), doing " + c.currentTask + ", " + c.tasks.size() + " queued, steps " + c.skillQueue;
        boolean alive = c.isAlive(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.skillQueue.clear(); com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID());
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the portal gone before its 4 s are up)
        if (!went) { done(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); TripStages.home(c, h, level); }
        ClaudeBodyTest.check(alive, "dead on his way to his portal: " + how);
        ClaudeBodyTest.check(pfSaid.isEmpty(), "his portal's step failed with a lit portal of his 13 blocks of rock away: " + pfSaid + "; " + how);
        ClaudeBodyTest.check(in, "not in his portal in 100 s: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2524 (World 21's copy 12-16 16:35:10, wip/reh-r2e-1.log: at the bottom of a cave 61 under his house, his pile's clock running, "3 valuables on him he won't use on the trip: into his storage at 391, 69, -256 first": the stash read "in reach" as 64 blocks in a straight line, and he dug 61 up through the rock for them, ~115 s). His chest up top, him shut in the rock 20 under it with raw iron and lapis on him: no stash from there, they ride along, and a big haul's stash prices the way up and down again; on the land beside the chest the rule holds as it did. */
    private static boolean stashFoot(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 70, 61200), ch = o.offset(2, 0, 3), u = o.below(20);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -24, -8), o.offset(8, -1, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(8, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {u, u.above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // his cell in the rock
            level.setBlock(ch, Blocks.CHEST.defaultBlockState(), 3);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.storageChests.clear(); c.myStations.clear(); c.storageChests.add(ch); c.myStations.add(ch);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.RAW_IRON, 3), new ItemStack(Items.LAPIS_LAZULI), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.TORCH, 13), new ItemStack(Items.COOKED_COD, 12)}) c.getInventory().add(x);
            return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) { c.teleportTo(u.getX() + 0.5, u.getY(), u.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 45) return true;
        c.lastStep = new Step("enter_portal", "nether", 1); c.attempts.clear(); c.tasks.clear(); c.skillQueue.clear();
        boolean under = com.claudemod.entity.nav.Route.under(c, level, c.blockPosition()); BlockPos at = c.blockPosition().immutable();
        String r = com.claudemod.director.ClaudeLife.stashForTripTest(c, level); boolean queued = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("store")); c.skillQueue.clear(); c.tasks.clear(); c.attempts.clear();
        var so = com.claudemod.director.ClaudeLife.stashOptions(c, level, at, 2000); double priced = so.opts().stream().filter(o0 -> o0.name().equals("his storage") && o0.no() == null).mapToDouble(o0 -> o0.s()).findFirst().orElse(-1), line = 2 * so.sd() / 5.6 + 8; // (a big haul's stash, as stash.spare prices it: the straight line there and back and the store)
        c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0;
        String r2 = com.claudemod.director.ClaudeLife.stashForTripTest(c, level); boolean queued2 = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("store"));
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.skillQueue.clear(); c.lastStep = null; c.attempts.clear(); c.storageChests.clear(); c.myStations.clear();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -24, -8), o.offset(8, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        done(c, level, o); TripStages.home(c, h, level);
        ClaudeBodyTest.check(under, "setup: " + at.toShortString() + " isn't under the ground as he reads it");
        ClaudeBodyTest.check(r == null && !queued && priced > line + 10, "shut in the rock at " + at.subtract(o).toShortString() + " of the land over him, his chest " + (int) Math.sqrt(at.distSqr(ch)) + " off through it: \"" + r + "\"" + (queued ? ", the store queued" : "") + "; a big haul's stash there priced ~" + (int) priced + " s, the straight line's ~" + (int) line + " s (no way up in it)");
        ClaudeBodyTest.check(r2 != null && r2.startsWith("first my valuables into my storage") && queued2, "on the land 4 from his chest the stash no longer holds: \"" + r2 + "\"" + (queued2 ? "" : ", no store queued"));
        ClaudeBodyTest.pass(stage, t, "from the rock under it: carried on, a big haul's stash ~" + (int) priced + " s against the line's ~" + (int) line + " s; on the land by it: \"" + r2 + "\""); return true;
    }
    /** His portal at p, lit in its frame (up), or the ground as it was. Standing for real: a portal only on his map is seen "gone" from 40 off within 2 s, and his step then knows of none. */
    private static void frame(ServerLevel level, BlockPos p, boolean up) { for (int x = -1; x <= 2; x++) for (int y = 3; y >= -1; y--) level.setBlock(p.offset(x, y, 0), up ? (x >= 0 && x <= 1 && y >= 0 && y <= 2 ? Blocks.NETHER_PORTAL : Blocks.OBSIDIAN).defaultBlockState() : y < 0 ? level.getBlockState(p.offset(-3, -1, 0)) : Blocks.AIR.defaultBlockState(), 2 | 16); }
    /** Stage 2526 (World 21's copy 12-16, run s1-5efd, wip/reh-s1-5efd.log: 17:56:12 "enter_portal -> walking to portal #7 at 537, -18, -213", his shaft begun; 17:56:34 "retreating at health 18: the job there (4 tasks) is dropped", six mobs on him; 17:57:50 "enter_portal -> failed: couldn't get to portal #7 at 537, -18, -213 (175 off) on the last try" three times in 0.2 s, "skipped enter_portal: failed 3 times in a row", "round in circles on recover_drops ...: stopping that", then gear_up and iron ore by the rules: a walk begun under 2 min ago that left him no nearer read as a walk that failed). His portal 40 off, by his portal map and then as the one he lit: the walk queued, dropped as the retreat drops his job, the step asked again: a new walk. With a failed walk to it on record from where he stands: "couldn't get to", as before. */
    private static boolean walkTaken(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), ow = o.offset(40, 0, 0);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); if (t[0] < 10) return true;
        if (t[0] == 10) { world21(c, h, level, mock, o, ow); frame(level, ow, true); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 20)); level.setDayTime(3000); return true; }
        if (t[0] != 30) return true;
        Step st = new Step("enter_portal", "", 1); String[] r = new String[5]; boolean[] walk = new boolean[5]; var WALK = com.claudemod.entity.life.Attempts.Kind.WALK;
        java.util.function.IntConsumer ask = k -> { c.skillQueue.clear(); c.skillQueue.add(new Step("recover_drops", "", 1)); r[k] = cut(k < 3 ? PortalMap.enterStep(c, level, st, "") : com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1));
            walk[k] = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo gt && gt.pos().equals(ow)); com.claudemod.director.ClaudeLife.clearTasks(c); c.skillQueue.clear(); }; // (clearTasks: the retreat's own drop of his job, WorkGoal.tick)
        ask.accept(0); ask.accept(1);
        c.attempts.fail(WALK, ow, c.tickCount, c.blockPosition(), com.claudemod.entity.life.Attempts.Reason.NO_PATH, "no way to it (the stage's)"); ask.accept(2);
        c.attempts.forget(ow); PortalMap.net(c).portals.clear(); com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), ow); // the portal he lit, none on his map
        ask.accept(3); ask.accept(4);
        frame(level, ow, false); com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.attempts.forget(ow); c.attempts.counters.keySet().removeIf(k -> k.startsWith("portalWalk:")); done(c, level, o); c.tasks.clear(); c.skillQueue.clear();
        ClaudeBodyTest.check(r[0].startsWith("walking to portal") && walk[0], "his portal 40 off on his map: no walk to it queued: \"" + r[0] + "\"");
        ClaudeBodyTest.check(r[1].startsWith("walking to portal") && walk[1], "his walk to his portal taken off him (his job dropped, as a retreat drops it), the step asked again: \"" + r[1] + "\"");
        ClaudeBodyTest.check(r[2].startsWith("failed: couldn't get to portal"), "a failed walk to his portal on record from where he stands, and the step went on as if there were none: \"" + r[2] + "\"");
        ClaudeBodyTest.check(r[3].startsWith("walking to my portal") && walk[3], "the portal he lit, none on his map: no walk to it queued: \"" + r[3] + "\"");
        ClaudeBodyTest.check(r[4].startsWith("walking to my portal") && walk[4], "his walk to the portal he lit taken off him, the step asked again: \"" + r[4] + "\"");
        ClaudeBodyTest.pass(stage, t, "the walk taken off him: \"" + r[1] + "\"; a failed walk on record: \"" + r[2] + "\"; the portal he lit: \"" + r[4] + "\""); return true;
    }
    private static String rkOther = "";
    /** Stage 2527 (the same run, 17:57:50-18:03: the portal step's three failures, "skipped enter_portal: failed 3 times in a row", "round in circles on recover_drops ...: stopping that", the watchdog's "skipped, the planner told", then gear_up and 5 min of iron ore by the rules, his piles in the Nether). His pile in the Nether, his portal 40 off with a failed walk to it on record from where he stands, his portal standing lit, so his portal step fails three times for real: 60 s on his run is still his job (waited on, asked again), a run.blocked choice is priced in his log, and no other job of the rules has begun. */
    private static boolean runKept(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), ow = o.offset(40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); rkOther = ""; }
        c.prefs.put("stay_close", "no"); if (t[0] <= 30) c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) { world21(c, h, level, mock, o, ow); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 20)); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.commandActive = false;
            frame(level, ow, true); return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { c.skillQueue.clear(); PortalMap.enterStep(c, level, new Step("enter_portal", "", 1), ""); com.claudemod.director.ClaudeLife.clearTasks(c); c.skillQueue.clear(); // (his walk to it begun: the guard's own stamp)
            c.attempts.fail(com.claudemod.entity.life.Attempts.Kind.WALK, ow, c.tickCount, c.blockPosition(), com.claudemod.entity.life.Attempts.Reason.NO_PATH, "no way to it (the stage's)");
            c.failCount.clear(); c.lastStep = null; c.skillQueue.add(new Step("recover_drops", "", 1)); c.nextPlanTick = c.tickCount; return true; }
        int s = t[0] - 30; Step ls = c.lastStep;
        if (rkOther.isEmpty() && ls != null && !ls.skill().equals("recover_drops") && !ls.skill().equals("enter_portal")) rkOther = ls.skill() + (ls.target().isBlank() ? "" : " " + ls.target()) + " " + s / 20.0 + " s on";
        if (s % 200 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2527 {} s: steps {}, doing {}, {} queued, failed {}, last {}", s / 20, c.skillQueue, c.currentTask, c.tasks.size(), c.failCount, c.lastSkillLine);
        if (s < 20 * 60 && rkOther.isEmpty()) return true;
        boolean kept = c.skillQueue.stream().anyMatch(x -> x.skill().equals("recover_drops")), asked = c.attempts.counters.containsKey("runBlockedAt");
        String how = "steps " + cut(c.skillQueue) + ", doing " + c.currentTask + ", failed " + c.failCount + ", last \"" + cut(c.lastSkillLine) + "\"", said = com.claudemod.entity.life.MindLog.lastAbout("run.blocked");
        frame(level, ow, false);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.failCount.clear(); c.attempts.forget(ow); c.attempts.counters.keySet().removeIf(k -> k.startsWith("runBlocked")); done(c, level, o); c.nextPlanTick = c.tickCount + 20 * 900;
        ClaudeBodyTest.check(rkOther.isEmpty(), "his portal step failed for real and another job took his run's place: " + rkOther + " (" + how + ")");
        ClaudeBodyTest.check(kept, "60 s after his portal step began failing his run isn't queued: " + how);
        ClaudeBodyTest.check(asked, "his run's step ended by its loop guard and no run.blocked choice priced: " + how);
        ClaudeBodyTest.pass(stage, t, "his run kept: " + cut(said)); return true;
    }
    private static int ldT, ldDownT, ldBackT; private static float ldHp; private static double ldLow; private static boolean ldArmed, ldSet, ldOff; private static String ldWord = "", ldOn = "", ldBy = ""; private static net.minecraft.world.entity.Mob ldM;
    /** Stages 2517, 2518 (World 21's copy 12-16 12:16:26-12:16:31, wip/reh-r9e-1.log: "drop off 554, 0, -214 onto 555, -15, -214 (15 down, 0 HP; he's at 20, keeps 10), cost 20.6", onto the corner of a floor, open west and south with 19 more beside it; a Spider came for him as he fell, "standing behind his shield for it", "falling (13 blocks so far): water bucket under his feet on 555, -16, -214", and his fight and his raised shield kept the water out of his bucket: it ran off the corner with him, "16.0 damage from fall at 554, -34, -213 ...: health 20 -> 4", the bucket empty; 56 s on "drop ...: MISSED, came down at 557, -38, -211, took 1.7 HP (planned 0), at 18.3, 1111 ticks in the air"). A shelf 15 over a floor, the floor's corner under its lip open west and south over a pit 19 deeper, a second lip 8 along over the floor's middle. 2517: off the lip onto the corner, a zombie coming for him as he falls: his water back in his bucket within half a second of his landing, never off the corner, the leap's word said then with the landing's own numbers. 2518: a walk to the floor from by the first lip: down onto a landing with no fall beside it (by the other lip, or by his own cut through the shelf's rock), never onto the corner, in a player's time. */
    private static boolean ledge(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int k = stage[0] - 2517; BlockPos o = new BlockPos(58300, 70, 59400 + 300 * k), land = o.offset(1, -15, 0), goal = o.offset(5, -15, 3), lo = o.offset(-6, -38, -6), hi = o.offset(13, 5, 12), at = k == 0 ? o : o.offset(-1, 0, 1);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, o.offset(8, 0, 0)); } // (the hall's far half is the next chunk: its zombie stood frozen there)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Leaps.reset(c); ldT = ldDownT = ldBackT = -1; ldArmed = ldSet = ldOff = false; ldWord = ldOn = ldBy = ""; if (ldM != null) ldM.discard(); ldM = null; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60), m -> m != ldM)) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, 0), o.offset(0, 2, 9))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the shelf, rock along its edge
            for (BlockPos q : BlockPos.betweenClosed(o.offset(1, -15, 0), o.offset(10, -1, 9))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the hall under it, its floor 15 down
            for (int z : new int[] {0, 8}) for (int y = 0; y <= 2; y++) level.setBlock(o.offset(1, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); // the two lips
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -34, -3), o.offset(0, -2, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the pit: under the first lip
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -34, -3), o.offset(4, -13, -1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // and south of the floor's corner
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.STONE_SWORD), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_COD, 8)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            c.tasks.add(k == 0 ? new Task.Leap(o, land, com.claudemod.entity.nav.Leaps.DROP, 15, 0f) : new Task.GoTo(goal, 1)); ldT = t[0]; ldHp = 20; ldLow = at.getY(); return true; }
        if (ldT < 0) return true;
        int s = t[0] - ldT; float hp = c.isAlive() ? c.getHealth() : 0; ldHp = Math.min(ldHp, hp); ldLow = Math.min(ldLow, c.getY()); BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); boolean full = c.getInventory().countItem(Items.WATER_BUCKET) > 0, there = f.distSqr(goal) <= 2 * 2;
        if (k == 0 && ldM == null && c.getY() <= o.getY() - 6) { // (as he falls: one walking in on him over the floor, 7.6 off his landing, in its reach some 2 s after it)
            var m = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); BlockPos zp = land.offset(7, 0, 3); m.moveTo(zp.getX() + 0.5, zp.getY(), zp.getZ() + 0.5, 90, 0); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); ldM = m; }
        if (k == 0 && ldM != null && !ldSet && c.getY() <= land.getY() + 3.5) { ldSet = true; c.urgentAttacker = ldM.getUUID(); } // (squared up to as the run's Spider was, a tick before his water: under 4 over it, so no "4 below with no way down on foot")
        if (ldDownT < 0 && c.getY() < o.getY() - 3 && (c.onGround() || c.isInWater())) { ldDownT = s; ldOn = f.subtract(o).toShortString(); ldBy = String.valueOf(c.currentTask) + (c.isUsingItem() ? ", shield up" : ""); }
        if (ldDownT >= 0 && s <= ldDownT + 10 && (c.currentTask instanceof Task.Attack || c.currentTask instanceof Task.Flee || c.isUsingItem())) ldArmed = true;
        if (ldDownT >= 0 && ldBackT < 0 && full) ldBackT = s;
        if (ldDownT >= 0 && (f.getX() <= o.getX() || f.getZ() < o.getZ())) ldOff = true; // (west or south of the floor: over the pit)
        if (ldWord.isEmpty()) for (String w : new String[] {": landed", ": MISSED"}) { String l = com.claudemod.entity.life.MindLog.lastAbout("to " + land.toShortString() + w); if (!l.startsWith("(no line")) ldWord = l; }
        if (s % 20 == 0 || ldDownT >= 0 && s <= ldDownT + 70 && s % 5 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} tick {}: at {} ({}), health {}, bucket {}, doing {}{}", stage[0], s, f.subtract(o).toShortString(), String.format("%.2f %.2f %.2f", c.getX(), c.getY(), c.getZ()), hp, full ? "full" : "empty", c.currentTask, (c.isUsingItem() ? ", using " + c.getUseItem().getItem() : "") + (ldM == null ? "" : String.format("; the zombie %.1f off at %.2f %.2f %.2f, v %.3f %.3f", ldM.distanceTo(c), ldM.getX(), ldM.getY(), ldM.getZ(), ldM.getDeltaMovement().x, ldM.getDeltaMovement().z)));
        if (c.isAlive() && (k == 0 ? (ldDownT < 0 ? s < 20 * 20 : s < ldDownT + 70) : !there && s < 20 * 25)) return true;
        int wet = 0, left = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, -34, -3), o.offset(10, -1, 9))) { var b = level.getBlockState(q); if (!level.getFluidState(q).isEmpty()) wet++; else if (!b.isAir() && q.getX() > o.getX() && q.getY() >= o.getY() - 15 && q.getZ() >= o.getZ()) left++; }
        String corner = land.subtract(o).toShortString(), how = s / 20.0 + " s, at " + f.subtract(o).toShortString() + " of the lip, down at " + (ldDownT < 0 ? "never" : ldDownT / 20.0 + " s onto " + ldOn + " (doing " + ldBy + ")") + ", his water back in his bucket " + (ldBackT < 0 ? "never" : (ldBackT - ldDownT) + " tick(s) on") + ", " + String.format("%.1f", land.getY() - ldLow) + " under the floor at the lowest" + (ldOff ? ", over the pit" : "") + ", health " + (int) hp + " (lowest " + (int) ldHp + "), " + wet + " cell(s) of water left, the leap's word: " + (ldWord.isEmpty() ? "not said" : ldWord);
        boolean alive = c.isAlive(); if (ldM != null) ldM.discard(); ldM = null; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.work.forgetFight(); c.urgentAttacker = null; c.tasks.clear(); if (alive) c.setHealth(20);
        done(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.nav.Leaps.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && ldHp > 19, "hurt on the way down: " + how);
        ClaudeBodyTest.check(ldDownT >= 0, "never down off the shelf: " + how);
        if (k == 0) {
            ClaudeBodyTest.check(ldOn.equals(corner), "not down on the floor's corner he was sent onto: " + how);
            ClaudeBodyTest.check(ldArmed, "no fight in hand as he landed (the stage's own premise): " + how);
            ClaudeBodyTest.check(ldBackT >= 0 && ldBackT - ldDownT <= 10, "his clutch's water not back in his bucket half a second after he landed in it, a fight in hand: " + how);
            ClaudeBodyTest.check(!ldOff && ldLow >= land.getY() - 1.5, "carried off the floor's corner, over the pit 19 deeper: " + how);
            ClaudeBodyTest.check(ldWord.contains(": landed, took 0 HP"), "the leap's word not said at his landing with the landing's own numbers: " + how);
        } else {
            ClaudeBodyTest.check(!ldOn.equals(corner), "down onto the floor's corner (open west and south, 19 more beside it), the floor's middle under the other lip 8 along: " + how);
            ClaudeBodyTest.check(there, "not at his walk's end on the floor in 25 s: " + how);
            ClaudeBodyTest.check(full, "his water not back in his bucket: " + how);
            ClaudeBodyTest.check(left == 0, left + " block(s) of his left standing in the hall: " + how);
        }
        ClaudeBodyTest.check(wet == 0, wet + " cell(s) of his water left running: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int asT, asWet, asCave, asOutT, lbT, lbLeft; private static float asHp; private static boolean asBack;
    /** Stages 2507, 2508 (World 21's copy 12-16 08:23:55-08:24:21, wip/reh-r4d-1.log: "water in over his head at 407, 32, -240: 2 cell(s) aside in the rock, 2 lower", the step aside and down dug as two cells and a walk, the cell over the step left in the rock under the water he'd just seen: no headroom to step into it, so his walker made its own way to the cell, "4 digs, 0 blocks put down, 6 walks", out of his rock and round through the cave beside it, a flooded one; "hit water at 406, 30, -239", plugs, and 25 s on "no cell of dry rock beside him to go round it ...: the shaft ends at 407, 29, -241"). 2507: rock, water over the cells north of his column from 5 up, a dry cave two cells west: aside and down in the cells he digs himself, never out into the cave, out on the land in a player's time. 2508: a cell with open cave on its four sides under that water, so the shaft ends at its first stop, the walk's end on the land 30 off queued behind it: there by another way in a player's time. */
    private static boolean aside(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean pocket = stage[0] == 2508; int up = 14; BlockPos o = new BlockPos(58300, 40, pocket ? 56900 : 56600), end = o.offset(30, up + 1, 0), far = o.offset(pocket ? 36 : 10, up + 8, 8);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, end); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); asT = asOutT = -1; asWet = asCave = 0; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -7, -14), far)) level.setBlock(q, (q.getY() > o.getY() + up ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            if (pocket) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 3, -2), o.offset(2, 4, 2))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16);
                for (int y = 0; y <= 1; y++) for (int[] d : new int[][] {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) level.setBlock(o.offset(d[0], y, d[1]), Blocks.AIR.defaultBlockState(), 2 | 16); }
            else { for (BlockPos q : BlockPos.betweenClosed(o.offset(0, 5, -4), o.offset(3, 6, -1))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16);
                level.setBlock(o, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2 | 16);
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 3, -1), o.offset(-2, 4, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
                for (int y = 2; y <= 4; y++) level.setBlock(o.offset(-1, y, -1), Blocks.AIR.defaultBlockState(), 2 | 16); }
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            c.tasks.add(new Task.Shaft(o, o.getY() + up + 1)); if (pocket) c.tasks.add(new Task.GoTo(end, 1.5)); asT = t[0]; asHp = 20; return true; }
        if (asT < 0) return true;
        int s = t[0] - asT; asHp = Math.min(asHp, c.isAlive() ? c.getHealth() : 0); if (c.isInWater()) asWet++; if (c.getX() < o.getX()) asCave++;
        boolean out = pocket ? c.blockPosition().distSqr(end) <= 3 * 3 : c.getY() >= o.getY() + up + 0.8 && c.onGround();
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} of his cell, doing {}, {} queued", stage[0], s / 20, c.blockPosition().subtract(o).toShortString(), c.currentTask, c.tasks.size());
        if (c.isAlive() && !out && s < 20 * (pocket ? 150 : 120) && (pocket || asCave == 0)) return true;
        String how = s / 20.0 + " s, at " + c.blockPosition().subtract(o).toShortString() + " of his cell (" + up + " of rock over it), health " + (int) c.getHealth() + " (lowest " + (int) asHp + "), " + asWet / 20.0 + " s in water, " + asCave + " tick(s) west of his column" + (pocket ? "" : " (the cave)") + ", doing " + c.currentTask; boolean alive = c.isAlive();
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); done(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -7, -14), far)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && asHp > 14, "hurt on his way up: " + how);
        if (!pocket) ClaudeBodyTest.check(asCave == 0, "the step aside and down took him out of his rock into the cave beside it: " + how);
        ClaudeBodyTest.check(out, (pocket ? "not at the walk's end on the land 30 off in 150 s, his shaft ended under the water: " : "not out on the land in 120 s: ") + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2509 (World 21's copy 12-16: 08:21:11 "a notch for his crafting_table at 371, 2, -246" for a stone sword with a zombie on him at 5 HP, shut in beside it; 08:21:53 "up to the surface" from his cover put the shaft in front of the notch's two tasks; 08:24:25, the shaft ended 36 off and 27 up, "REACH at 371, 2, -246 failed: BLOCKED_FLUID under water past one breath (went under on air 299)": back for the notch through a flooded cave). Here: shut in under 8 of rock, the notch for his table queued beside him (its dig, the table into it), "up to the surface" picked: out on the land, the notch's tasks gone with the place, never back down for it. */
    private static boolean leftBehind(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 30, 57200), p = o.west();
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); lbT = asOutT = -1; lbLeft = -1; asBack = false; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, -3, -5), o.offset(8, 16, 5))) level.setBlock(q, (q.getY() > o.getY() + 8 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2 | 16);
            level.setBlock(o, Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2);
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(6000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); return true; }
        if (t[0] < 20) return true;
        if (lbT < 0) {
            var a = com.claudemod.entity.nav.WaysOut.shaft(c, level);
            if (a == null) { done(c, level, o); ClaudeBodyTest.check(false, "setup: no way up priced from his cell"); return true; }
            c.tasks.add(new Task.Break(p)); c.tasks.add(new Task.Place(p, Items.CRAFTING_TABLE)); c.notches.add(p); // as ClaudeLife.ensureCraftingTable queues a notch
            c.work.upFromCoverForTest(a); lbT = t[0]; // "up to the surface" from in his cover
            lbLeft = (int) c.tasks.stream().filter(x -> x instanceof Task.Place pl && pl.pos().equals(p) || x instanceof Task.Break br && br.pos().equals(p)).count(); return true; }
        int s = t[0] - lbT; if (c.getY() >= o.getY() + 8.8 && asOutT < 0) asOutT = t[0]; if (asOutT >= 0 && c.getY() < o.getY() + 7) asBack = true;
        boolean table = level.getBlockState(p).is(Blocks.CRAFTING_TABLE);
        if (!asBack && !table && (asOutT < 0 ? s < 20 * 60 : t[0] - asOutT < 20 * 15)) return true;
        String how = lbLeft + " of the notch's task(s) left behind his way out; " + (asOutT < 0 ? "not out in " + s / 20 + " s" : "out on the land in " + (asOutT - lbT) / 20 + " s") + (asBack ? ", then back down to y " + (c.blockPosition().getY() - o.getY()) + " of his cell" : "") + (table ? ", the table in the notch" : "") + ", doing " + c.currentTask;
        c.notches.remove(p); done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(o.offset(-5, -3, -5), o.offset(8, 16, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(lbLeft == 0, "a notch for his table beside the cell he leaves, its tasks kept behind his way out: " + how);
        ClaudeBodyTest.check(asOutT >= 0, "not out on the land in 60 s: " + how);
        ClaudeBodyTest.check(!asBack && !table, "out, then back down for the notch: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int mealT, mealAte, mealOff; private static double mealGap; private static net.minecraft.world.entity.Mob mealMob;
    /** Stages 2499, 2500 (stage 488 in a batch, 12-16 07:13:31 and 07:26:33: 6 HP, hunger 14, 8 cooked beef, "doing GoTo -> 80812, 72, 52412, 1 more queued ... next: [Eat]", the arrow half a second on, "health 6 -> 2", dead): his meal sat first in his queue behind the walk in hand, and ClaudeLife.eatIfHungry only brought one forward that was not first. 2499: a walk of 64 in hand, then 6 HP and hunger 14 with 8 beef on him, a skeleton shut in a cell 7 off (near, no line on him): the meal down within 5 s, then the walk to its end. 2500: a fight in hand, its zombie 33 off and coming, then the same: the meal in that pause, before it is in his reach. */
    private static boolean meal(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean fight = stage[0] == 2500; BlockPos o = new BlockPos(58300, 80, fight ? 55700 : 55640), to = o.offset(64, 0, 0), lo = o.offset(-6, -3, -10), hi = o.offset(70, 4, 10);
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, to); ticket(level, o.offset(32, 0, 0)); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); mealT = -1; mealAte = -1; mealMob = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(96))) if (m != mealMob) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, (q.getY() < o.getY() || q.getY() == hi.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16); // a floor and a roof (no sun on the zombie), 4 of air between
            if (!fight) for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -8), o.offset(1, 2, -6))) if (q.getX() != o.getX() || q.getZ() != o.getZ() - 7 || q.getY() == o.getY() + 2) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // the skeleton's cell, shut
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); for (var it : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.COOKED_BEEF, 8)}) c.getInventory().add(it);
            level.setDayTime(6000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0f, 0f);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            return true; }
        if (t[0] < 30) return true;
        if (mealT < 0) {
            BlockPos at = fight ? o.offset(33, 0, 0) : o.offset(0, 0, -7); var m = (net.minecraft.world.entity.Mob) (fight ? net.minecraft.world.entity.EntityType.ZOMBIE : net.minecraft.world.entity.EntityType.SKELETON).create(level);
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90, 0); if (!fight) m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); mealMob = m;
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(fight ? new Task.Attack(m.getUUID(), 20 * 60) : new Task.GoTo(to, 1.5)); mealT = t[0] + 10; return true; }
        if (t[0] < mealT) return true;
        if (t[0] == mealT) { // the walk (the fight) in hand for half a second, fed and whole: now hurt and hungry
            if (!(fight ? c.currentTask instanceof Task.Attack : c.currentTask instanceof Task.GoTo)) { mealMob.discard(); done(c, level, o); ClaudeBodyTest.check(false, "setup: " + (fight ? "the fight" : "the walk") + " not in hand half a second on, doing " + c.currentTask); return true; }
            c.setHealth(6); c.getFoodData().setFoodLevel(14); c.getFoodData().setSaturation(0); }
        int s = t[0] - mealT, beef = c.getInventory().countItem(Items.COOKED_BEEF); BlockPos f = c.blockPosition(); boolean there = f.distSqr(to) <= 3 * 3;
        if (mealAte < 0 && beef < 8) { mealAte = s; mealOff = (int) Math.sqrt(f.distSqr(o)); mealGap = mealMob.isAlive() ? mealMob.distanceTo(c) : -1;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} his meal down {} ticks in, {} off his start, the {} {}", stage[0], s, mealOff, mealMob.getType().getDescription().getString(), mealGap < 0 ? "dead" : String.format("%.1f off", mealGap)); }
        if (s % 40 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} of his start, health {}, hunger {}, {} beef, doing {}, next {}", stage[0], s / 20, f.subtract(o).toShortString(), c.getHealth(), c.getFoodData().getFoodLevel(), beef, c.currentTask, c.tasks.peek());
        if (c.isAlive() && (fight ? mealMob.isAlive() && s < 20 * 20 || mealAte < 0 && s < 20 * 20 : !there && s < 20 * 40)) return true;
        String how = (mealAte < 0 ? "no meal" : "his meal down " + mealAte + " ticks in, " + mealOff + " off his start, the " + (fight ? "zombie " : "skeleton ") + (mealGap < 0 ? "dead by then" : String.format("%.1f off then", mealGap))) + "; " + s / 20 + " s on: health " + (c.isAlive() ? c.getHealth() : 0) + ", hunger " + c.getFoodData().getFoodLevel() + ", " + beef + " beef, " + (fight ? "the zombie " + (mealMob.isAlive() ? "alive at " + mealMob.getHealth() : "dead") : there ? "at his walk's end" : "at " + f.subtract(o).toShortString() + " of his start") + ", doing " + c.currentTask;
        boolean alive = c.isAlive(); mealMob.discard(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); if (alive) c.setHealth(20);
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead with his beef on him: " + how);
        if (fight) ClaudeBodyTest.check(mealAte >= 0 && mealAte <= 100 && mealGap > 3.5, "6 HP, hunger 14, 8 beef, the zombie 33 off and coming: no meal in that pause before it was in his reach: " + how);
        else { ClaudeBodyTest.check(mealAte >= 0 && mealAte <= 100, "6 HP, hunger 14, 8 beef and a walk of 64 in hand: no meal within 5 s, it waited behind the walk: " + how); ClaudeBodyTest.check(there, "his walk not taken up again after the meal: " + how); }
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int onT, onEnd, onIdle, rockT; private static BlockPos onBed; private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> onBedDim;
    /** Stage 2496 (stage 2438 in a batch, 12-16 06:02:32): boxed in a cave at 18 HP with nothing queued, his home on the land 194 off; "down 3, tunnel east ~814 s" picked against "up to the surface ~862 s", each priced to his home; the tunnel dug in 27 s, then nothing queued for 145 s. Here: boxed in the rock, nothing queued, his home 40 off through it; out by a tunnel 3 down and 8 east: his walk home after it (his box taken down first, as any he leaves with nothing about), there within 120 s. */
    private static boolean onAfter(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 20, 55520), home = o.offset(40, 0, 0), lo = o.offset(-8, -8, -6), hi = o.offset(48, 30, 6); // (the land 30 over him: 8 over, "a shaft straight up, then over the land ~131 s" stood a second off "on toward it through the rock ~130 s" and the pick turned with where he stood)
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(o.relative(d)); put.add(o.relative(d).above()); } put.add(o.above(2));
        if (t[0] == 1 || t[0] % 10 == 0) { ticket(level, o); ticket(level, home); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); onT = -1; onEnd = -1; onIdle = 0; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (int y = 0; y <= 1; y++) level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(home.offset(-1, 0, -1), home.offset(1, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // his home, a room in the rock
            for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // his box
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(it);
            level.setDayTime(18000); DeathLog.reset(c); PortalMap.net(c).portals.clear(); com.claudemod.entity.life.TempLedger.reset(c); onBed = c.getRespawnPosition(); onBedDim = c.getRespawnDimension(); c.setRespawnPosition(level.dimension(), home, 0, true, false); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 44, o.getZ() + 0.5, 0f, 0f);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            return true; }
        if (t[0] < 30) return true;
        if (onT < 0) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.work.shutInForTest(o, put); c.work.tunnelFromCoverForTest(3, net.minecraft.core.Direction.EAST, 8); onT = t[0]; return true; } // shut in with nothing queued, then "down 3, tunnel east" as leaveCover queues it
        BlockPos f = c.blockPosition(); boolean there = f.distSqr(home) <= 3 * 3;
        if (onEnd < 0 && f.getY() <= o.getY() - 3 && f.getX() >= o.getX() + 6 && !(c.currentTask instanceof Task.Bore)) onEnd = t[0];
        if (onEnd > 0 && c.currentTask == null && c.tasks.isEmpty()) onIdle++;
        if ((t[0] - onT) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2496 {} s: at {} of his box, doing {}, {} queued", (t[0] - onT) / 20, f.subtract(o).toShortString(), c.currentTask, c.tasks.size());
        if (c.isAlive() && !there && onIdle <= 20 * 20 && t[0] - onT <= 20 * 120) return true;
        String how = (there ? "home" : "at " + f.subtract(o).toShortString() + " of his box, his home " + (int) Math.sqrt(f.distSqr(home)) + " off") + " in " + (t[0] - onT) / 20 + " s, his tunnel out done " + (onEnd < 0 ? "never" : "at " + (onEnd - onT) / 20.0 + " s") + ", " + onIdle / 20 + " s with nothing queued after it, doing " + c.currentTask;
        boolean alive = c.isAlive(), right = home.equals(PortalMap.home(c)); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setRespawnPosition(onBedDim, onBed, 0, true, false); // (his home as the stage found it: left here it was every later stage's "where he was going", 4000 s off, and 2418 left its box at 18 HP for it)
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive && right && onEnd > 0, "setup: alive " + alive + ", his home the room " + right + ", his tunnel out dug " + (onEnd > 0) + ": " + how);
        ClaudeBodyTest.check(there, "out of his box by a tunnel and no walk on to where he was going: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2497 (what stage 2493's "the rock" sets off): "down through the rock from the ground over it ~327 s" is a price, and the way it stands for was his walker's searches: 33 down from his cell they ran out twice in 500 ms ("no way: the search budget ran out ... nearest 58295, 29, 55402, 21.0 off", stage 2495's first run, 12-16 06:05:35). Here: on the land over a spot 40 under him through the rock, his walk to it: there within 150 s, the land shut over him. */
    private static boolean rockDown(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58300, 80, 55580), to = o.offset(2, -40, 0), lo = o.offset(-12, -46, -6), hi = o.offset(12, -1, 6);
        if (t[0] == 1 || t[0] % 10 == 0) ticket(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); rockT = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -6), o.offset(12, 40, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the land's top, open to the sky
            for (BlockPos q : BlockPos.betweenClosed(to.offset(-1, 0, -1), to.offset(1, 2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // where he's going
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(it);
            level.setDayTime(6000); DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0f, 0f);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear();
            return true; }
        if (t[0] < 30) return true;
        if (rockT < 0) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new Task.GoTo(to, 2)); rockT = t[0]; return true; }
        BlockPos f = c.blockPosition(); boolean there = f.distSqr(to) <= 3 * 3;
        if ((t[0] - rockT) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2497 {} s: at {} of his start, health {}, doing {}, {} queued", (t[0] - rockT) / 20, f.subtract(o).toShortString(), c.getHealth(), c.currentTask, c.tasks.size());
        if (c.isAlive() && !there && t[0] - rockT <= 20 * 150) return true;
        int open = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -1, -6), o.offset(12, -1, 6))) if (level.getBlockState(q).isAir()) open++;
        String how = (there ? "down at it" : "at " + f.subtract(o).toShortString() + " of his start") + " in " + (t[0] - rockT) / 20 + " s, health " + (c.isAlive() ? c.getHealth() : 0) + ", " + open + " cell(s) of the land's top left open, doing " + c.currentTask;
        boolean alive = c.isAlive(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); if (alive) c.setHealth(20);
        done(c, level, o); for (BlockPos q : BlockPos.betweenClosed(lo, hi)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        ClaudeBodyTest.check(alive, "dead on his way down: " + how);
        ClaudeBodyTest.check(there, "the spot 40 under him through the rock, and no way dug to it in 150 s: " + how);
        ClaudeBodyTest.check(open == 0, "his way down left open at the land: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
}
