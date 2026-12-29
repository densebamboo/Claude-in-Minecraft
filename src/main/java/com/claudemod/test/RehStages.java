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
            case 2781: return st2781(stage, t, c, h, level, mock);
            case 2782: return st2782(stage, t, c, h, level, mock);
            case 2783: return st2783(stage, t, c, h, level, mock);
            case 2784: return st2784(stage, t, c, h, level, mock);
            case 2785: return st2785(stage, t, c, h, level, mock);
            case 2786: return st2786(stage, t, c, h, level, mock);
            case 2787: return st2787(stage, t, c, h, level, mock);
            case 2788: return st2788(stage, t, c, h, level, mock);
            case 2793: return st2793(stage, t, c, h, level, mock);
            case 2794: case 2795: return st2794(stage, t, c, h, level, mock);
            case 2796: case 2797: return st2796(stage, t, c, h, level, mock);
            case 2798: return st2798(stage, t, c, h, level, mock);
            case 2791: return st2791(stage, t, c, h, level, mock);
            case 2792: return st2792(stage, t, c, h, level, mock);
            case 2826: case 2827: case 2832: return st2826(stage, t, c, h, level, mock);
            case 2828: return st2828(stage, t, c, h, level, mock);
            case 2829: return st2829(stage, t, c, h, level, mock);
            case 2834: return st2834(stage, t, c, h, level, mock);
            case 2835: return st2835(stage, t, c, h, level, mock);
            case 2836: return st2836(stage, t, c, h, level, mock);
            case 2837: return st2837(stage, t, c, h, level, mock);
            case 2838: return st2838(stage, t, c, h, level, mock);
            case 2839: case 2840: return st2839(stage, t, c, h, level, mock);
            case 2990: return st2990(stage, t, c, h, level, mock);
            case 3139: return st3139(stage, t, c, h, level, mock);
            case 2991: return st2991(stage, t, c);
            case 2992: return st2992(stage, t, c, mock);
            case 2995: return st2995(stage, t, c, h, level, mock);
            case 2999: return st2999(stage, t, c, h, level);
            case 2988: return st3000(stage, t, c, h, level);
            case 2947: return st2947(stage, t, c, h);
            case 2996: case 2997: return st2996(stage, t, c, h, level);
            case 2994: return st2994(stage, t, c, level, mock);
            case 2998: return st2998(stage, t, c, h, level);
            case 2993: return st2993(stage, t, c, level);
            default: return false;
        }
    }
    private static net.minecraft.world.entity.item.ItemEntity agedItem(ServerLevel l, BlockPos at, ItemStack it, int leftS) { var e = new net.minecraft.world.entity.item.ItemEntity(l, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, it); e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(10); l.addFreshEntity(e); e.lifespan = e.getAge() + leftS * 20; return e; }
    /**
     * Stage 2835 (rehearsal s1-d20bed26-1 on d20bed26, 08:24:40-08:31:33, wip/reh-s1-d20bed26-1.log): his tidy took his old pillar down a
     * cave (392, 12-21, -290) lot by lot and left him on its floor; a spider, a flee to 366, 20, -330. At 08:27:32 the walk to portal #7
     * (537, -18, -213) read his trail out two ways 13 s apart: the walker's "back out the way he came ~33 s (73 cells of his trail)" up the
     * emptied column as if it were walked, WaysOut's "no way up over his trail from 366, 20, -330 as he walked it, 46 of its cells
     * reached". The shaft it took instead met an aquifer at y 47-57 three times, 4 min, the run stopped. The save's cells at 08:27:32
     * (w21_cave0827: the run's end, his shaft's cells put back from the save), his trail as the save kept it to that cell (w21_trail0827),
     * the cave as he saw it walking it, dusk, his kit: his trail up is a way of his, priced with the blocks its climb puts back (the one
     * reading the walker's way out has too).
     */
    private static boolean st2835(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(366, 20, -330), portal = new BlockPos(537, -18, -213);
        var w = ClaudeBodyTest.w15(level, "w21_cave0827"); var wp = ClaudeBodyTest.w15(level, "w21_portal7"); /* (the save's cells round #7 too: the spot under its rock, as the walk read it live) */
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2835Half = -1; s2835Built = s2835Go = s2835Out = s2835Shaft = s2835Wet = -1; s2835Low = 99; s2835Said = ""; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) { for (int x = 340; x <= 440; x += 16) for (int z = -350; z <= -240; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); for (int x = 525; x <= 605; x += 16) for (int z = -255; z <= -195; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); }
        if (t[0] < 20) return true;
        if (s2835Half < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2835Half = t[0]; return true; }
        if (s2835Built < 0) { if (!KitPlugStages.caveSlice(level, wp, t[0] - s2835Half - 1)) return true; s2835Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(335, -10, -355, 445, 130, -235))) m.discard();
        if (t[0] == s2835Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock);
            com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c);
            KitPlugStages.caveKit(c, 56, 47); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 27)); /* (his kit at 08:27:25: cobble 56, deepslate 47, torches 14, logs 28, iron pick, diamond sword, armor 8) */
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(12160); /* (the save's clock at 08:27:32: 17143 at the close, 249 s on) */
            java.util.List<int[]> rows = new java.util.ArrayList<>();
            try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(RehStages.class.getResourceAsStream("/claude_testterrain/w21_trail0827.gz"))))) { String ln; while ((ln = in.readLine()) != null) { String[] p = ln.trim().split(" "); rows.add(new int[] {0, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])}); } } catch (java.io.IOException e) { check(false, "setup: " + e); }
            for (int i = 0; i < rows.size(); i++) rows.get(i)[0] = -(rows.size() - i); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            for (int i = Math.max(0, rows.size() - 330); i < rows.size(); i += 2) { int[] r = rows.get(i); c.setPos(r[1] + 0.5, r[2], r[3] + 0.5); com.claudemod.entity.life.CaveMap.lookRound(c, level); } /* (the cave as he saw it, down from the land and over its floor to here) */
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            return true; }
        if (t[0] < s2835Built + 30) return true;
        if (t[0] == s2835Built + 30) { s2835Go = t[0]; s2835Said = "ways out: " + com.claudemod.entity.nav.WaysOut.optsForTest(c, portal); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2835 {}", s2835Said); c.tasks.add(new Task.GoTo(portal, 3.0)); return true; }
        int s = t[0] - s2835Go; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ());
        if (s2835Shaft < 0 && c.currentTask instanceof Task.Shaft) s2835Shaft = s; if (s2835Wet < 0 && c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) s2835Wet = s; s2835Low = Math.min(s2835Low, c.getHealth());
        if (s2835Out < 0 && f.getY() >= level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, f.getX(), f.getZ()) - 1) s2835Out = s;
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2835 {} s: at {}, doing {}, {} queued", s / 20, f.toShortString(), c.currentTask, c.tasks.size());
        if (s2835Out < 0 && s < 20 * 240) return true;
        String said = s2835Said + String.format("; %s, at %s; a shaft %s; eyes in water %s; lowest %.1f HP", s2835Out < 0 ? "never out in 240 s" : "out on the land at " + s2835Out / 20.0 + " s", f.toShortString(), s2835Shaft < 0 ? "never" : "at " + s2835Shaft / 20.0 + " s", s2835Wet < 0 ? "never" : "at " + s2835Wet / 20.0 + " s", s2835Low);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.DeathLog.reset(c); KitPlugStages.caveClear(level, w); KitPlugStages.caveClear(level, wp); TripStages.home(c, h, level);
        check(!s2835Said.contains("his trail up, then over the land out"), "his trail up read as no way while the walker's own reading of it walked it (live 08:27:19-32: \"back out the way he came ~33 s\" against \"no way up over his trail\"): " + said);
        // (where he ends is said, not asserted: on these cells the shaft his price picks goes aside into the magma column at 361, 48-50, -329 on d20bed26 and on its fix alike, held there; backlog, the water family)
        pass(stage, t, said);
        return true;
    }
    /**
     * Stage 2836 (rehearsal s1-d20bed26-1 on d20bed26, 08:27:37-08:31:33): his shaft up from 369, 23, -340 to the land met an aquifer at
     * 369, 47, -340, 369, 49, -338 and 374, 52, -331 and ended at 371, 45, -332 ("no cell of dry rock beside him", his shaft filled under
     * him, his trail back down it shut); his way out thought again at 08:28:59 picked a shaft 4 across from the last of them (374, 49,
     * -335: "~58 s"), water again at 374, 57, -335, then a third from 374, 49, -327, 4 min. The water he met was priced only where a
     * shaft had stopped (its own column refused, ~7 s 4 across). The save's cells (w21_cave0827, w21_portal7), him in the cell his shaft
     * ended in, the water he met and the three stops on record, his kit, dusk: the shaft his way out picks goes up ways.wet_reach or more
     * across from the water he met at its level, and he's out of the ground.
     */
    private static boolean st2836(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(371, 45, -332), portal = new BlockPos(537, -18, -213); BlockPos[] heads = {new BlockPos(369, 47, -340), new BlockPos(369, 49, -338), new BlockPos(374, 52, -331)};
        var w = ClaudeBodyTest.w15(level, "w21_cave0827"); var wp = ClaudeBodyTest.w15(level, "w21_portal7");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2836Half = s2836Built = s2836Go = s2836Out = -1; s2836Said = ""; s2836Feet.clear(); s2836Near.clear(); s2836Cur = null; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) { for (int x = 340; x <= 440; x += 16) for (int z = -350; z <= -240; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); for (int x = 525; x <= 605; x += 16) for (int z = -255; z <= -195; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); }
        if (t[0] < 20) return true;
        if (s2836Half < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2836Half = t[0]; return true; }
        if (s2836Built < 0) { if (!KitPlugStages.caveSlice(level, wp, t[0] - s2836Half - 1)) return true; s2836Built = t[0];
            for (BlockPos q : new BlockPos[] {me, me.above(), me.west(), me.west().above()}) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16); return true; } /* (the cell his shaft ended in, and the one aside he came by) */
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(335, -10, -355, 445, 130, -235))) m.discard();
        if (t[0] == s2836Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock);
            com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c);
            KitPlugStages.caveKit(c, 56, 47); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 27));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(12190);
            int wet = 0; for (BlockPos hd : heads) { for (BlockPos q : BlockPos.betweenClosed(hd.offset(-1, -1, -1), hd.offset(1, 3, 1))) if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER)) { com.claudemod.entity.life.Perception.sawCell(c, level, q.immutable()); wet++; } com.claudemod.entity.nav.WaysOut.blockedAt(c, hd); } /* (the water at each stop, seen as he capped it; each stop on record) */
            s2836Said = wet + " water cell(s) seen at his three stops";
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.life.CaveMap.lookRound(c, level); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            return true; }
        if (t[0] < s2836Built + 30) return true;
        if (t[0] == s2836Built + 30) { s2836Go = t[0]; var sh = com.claudemod.entity.nav.WaysOut.shaft(c, level); s2836Pick = sh == null ? 99 : nearWet(c, sh.foot(), sh.top());
            s2836Said += "; his shaft out from here: " + (sh == null ? "none" : "from " + sh.foot().toShortString() + ", " + s2836Pick + " across from the water he met at its level") + "; ways out: " + com.claudemod.entity.nav.WaysOut.optsForTest(c, portal);
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2836 {}", s2836Said); c.tasks.add(new Task.GoTo(portal, 3.0)); return true; }
        int s = t[0] - s2836Go; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ());
        if (c.currentTask instanceof Task.Shaft sh && (s2836Cur == null || !s2836Cur.equals(sh.foot()))) { s2836Cur = sh.foot(); s2836Feet.add(sh.foot().immutable()); s2836Near.add(nearWet(c, sh.foot(), sh.top())); }
        if (s2836Out < 0 && f.getY() >= level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, f.getX(), f.getZ()) - 1) s2836Out = s;
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2836 {} s: at {}, doing {}, {} queued, shafts from {}", s / 20, f.toShortString(), c.currentTask, c.tasks.size(), s2836Feet);
        if (s2836Out < 0 && s < 20 * 150) return true;
        int stops = com.claudemod.entity.nav.WaysOut.stopsForTest(c) - 3;
        String said = s2836Said + String.format("; shafts from %s, the water he had met across from each: %s; %d stop(s) since; %s, at %s", s2836Feet, s2836Near, stops, s2836Out < 0 ? "never out in 150 s" : "out on the land at " + s2836Out / 20.0 + " s", f.toShortString());
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c); KitPlugStages.caveClear(level, w); KitPlugStages.caveClear(level, wp); TripStages.home(c, h, level);
        check(s2836Said.matches("^[1-9].*"), "setup: no water seen at his stops: " + said);
        check(s2836Pick >= com.claudemod.entity.life.Weights.w("ways.wet_reach", 12), "his shaft out picked within ways.wet_reach of the water he had met at its level (live 08:28:59: 374, 49, -335, 4 across): " + said);
        check(stops <= 0, "his way out met water again: " + said);
        check(s2836Out >= 0, "not out of the ground in 150 s: " + said);
        pass(stage, t, said);
        return true;
    }
    private static int nearWet(ClaudeEntity c, BlockPos foot, int top) { int d = 99; for (BlockPos k : com.claudemod.entity.life.Perception.knownWater(c)) if (k.getY() >= foot.getY() + 2 && k.getY() <= top) d = Math.min(d, Math.max(Math.abs(k.getX() - foot.getX()), Math.abs(k.getZ() - foot.getZ()))); return d; }
    private static int s2836Half = -1, s2836Built = -1, s2836Go = -1, s2836Out = -1, s2836Pick = 99; private static String s2836Said = ""; private static BlockPos s2836Cur;
    private static final java.util.List<BlockPos> s2836Feet = new java.util.ArrayList<>(); private static final java.util.List<Integer> s2836Near = new java.util.ArrayList<>();
    /**
     * Stage 2837 (rehearsal s1-d20bed26-1 on d20bed26, 08:24:40-08:27:32): off through his portal, his leaving tidy took 2 of his old pillar's
     * blocks at 393, 26-27, -291 and left him in their cell at 393, 26, -291, 44 under the land, his walk on to his furnaces at 364, 63, -247 and #7.
     * The tidy on that walk then priced the rest of that old pillar, up a cave's chimney under him (392, 12-21, -290), "take them up now
     * ~3 s (there and back, 7 blocks)": dug down through it from its top, then "~4 s" for its last 3 from their top, then 2 cover
     * blocks on the cave's floor: at y 9 with the climb back out undone, a spider, the walk to #7 from the cave's floor (stages 2835,
     * 2836), 7 min. The save's cells as they were (w21_cave0827, the pillar put back), his trail to there (w21_trail0824), the pillar on
     * his book, day, his kit: the walk on goes up and out by his trail; the pillar he'd have to climb back up stays.
     */
    private static boolean st2837(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(393, 26, -291), furnaces = new BlockPos(364, 63, -247), portal = new BlockPos(537, -18, -213);
        var w = ClaudeBodyTest.w15(level, "w21_cave0827"); var wp = ClaudeBodyTest.w15(level, "w21_portal7");
        String[] pillar = {"spruce_log", "spruce_log", "cobblestone", "cobblestone", "cobblestone", "dirt", "cobblestone", "dirt", "spruce_log", "cobblestone"}; // (392, 12..21, -290 as the save had them)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2837Half = s2837Built = s2837Go = s2837Out = -1; s2837Low = 999; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) { for (int x = 340; x <= 440; x += 16) for (int z = -350; z <= -240; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); for (int x = 525; x <= 605; x += 16) for (int z = -255; z <= -195; z += 16) KitPlugStages.caveTickets(level, new BlockPos(x, 0, z)); }
        if (t[0] < 20) return true;
        if (s2837Half < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2837Half = t[0]; return true; }
        if (s2837Built < 0) { if (!KitPlugStages.caveSlice(level, wp, t[0] - s2837Half - 1)) return true; s2837Built = t[0];
            for (int i = 0; i < pillar.length; i++) level.setBlock(new BlockPos(392, 12 + i, -290), net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(pillar[i])).defaultBlockState(), 2 | 16);
            level.setBlock(new BlockPos(392, 16, -291), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16); return true; } /* (put after 08:24:40) */
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(335, -10, -355, 445, 130, -235))) m.discard();
        if (t[0] == s2837Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock);
            com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c);
            for (int i = 0; i < pillar.length; i++) com.claudemod.entity.life.TempLedger.bookForTest(c, new BlockPos(392, 12 + i, -290), pillar[i], "pillar");
            KitPlugStages.caveKit(c, 56, 47); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 27));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(8720); c.playerGoal = "beat the ender dragon"; /* (the save's clock at 08:24:40) */
            java.util.List<int[]> rows = new java.util.ArrayList<>();
            try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(RehStages.class.getResourceAsStream("/claude_testterrain/w21_trail0824.gz"))))) { String ln; while ((ln = in.readLine()) != null) { String[] p = ln.trim().split(" "); rows.add(new int[] {0, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])}); } } catch (java.io.IOException e) { check(false, "setup: " + e); }
            for (int i = 0; i < rows.size(); i++) rows.get(i)[0] = -(rows.size() - i); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            for (int i = Math.max(0, rows.size() - 80); i < rows.size(); i += 2) { int[] r = rows.get(i); c.setPos(r[1] + 0.5, r[2], r[3] + 0.5); com.claudemod.entity.life.CaveMap.lookRound(c, level); }
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            return true; }
        if (t[0] < s2837Built + 30) return true;
        if (t[0] == s2837Built + 30) { s2837Go = t[0]; c.tasks.add(new Task.GoTo(furnaces, 3.0)); c.tasks.add(new Task.GoTo(portal, 3.0)); com.claudemod.entity.life.TempLedger.tick(c, level); return true; } /* (his ledger's look on that walk while he still stands by them, as live 1.6 s in: its once-a-second tick) */
        int s = t[0] - s2837Go; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); s2837Low = Math.min(s2837Low, f.getY());
        if (s2837Out < 0 && f.getY() >= level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, f.getX(), f.getZ()) - 1) s2837Out = s;
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2837 {} s: at {}, doing {}, {} queued", s / 20, f.toShortString(), c.currentTask, c.tasks.size());
        if (s2837Out < 0 && s < 20 * 120) return true;
        int stand = 0; for (int i = 0; i < pillar.length; i++) if (!level.getBlockState(new BlockPos(392, 12 + i, -290)).isAir()) stand++;
        String said = String.format("%s, at %s; lowest y %d; of his old pillar's 10 blocks %d still up", s2837Out < 0 ? "never out in 120 s" : "out on the land at " + s2837Out / 20.0 + " s", f.toShortString(), s2837Low, stand);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.DeathLog.reset(c); KitPlugStages.caveClear(level, w); KitPlugStages.caveClear(level, wp); TripStages.home(c, h, level);
        check(s2837Low >= 20, "down his old pillar after its blocks, the climb back out undone (live 08:24:40-08:26:26: to y 9): " + said);
        check(s2837Out >= 0 && s2837Out <= 20 * 60, "not out of the ground by his trail in a player's time (60 s): " + said);
        pass(stage, t, said);
        return true;
    }
    private static int s2837Half = -1, s2837Built = -1, s2837Go = -1, s2837Out = -1, s2837Low = 999;
    /**
     * Stage 2838 (rehearsal s1-846f5d54-1 on 846f5d54, 10:08:48-10:15:00): the dragon run's "64 blocks to bridge and wall with" dug in the
     * Nether, 64 netherrack, and the moment that row was met nothing queued named it: "pack full and nothing junk in it: dropping the 64
     * netherrack to make room; next:  ", nether.blocks asked for it back 6 s on, dug again, 52 dropped at 10:14:13. And his 20 stems out for
     * leather at 10:07:53, logs asked at 10:09:09. His pack as logged at 10:11:29, no slot free, the food row the open one: three of his
     * looks at the full pack leave his blocks at 64 or more. Then the 20 stems and 1 leather lying there: the stems stay.
     */
    private static boolean st2838(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(59500, 70, 59500);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2838Said = ""; s2838Low = 999; c.prefs.put("stay_close", "no"); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5 || t[0] % 100 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] < 20) return true;
        java.util.function.IntSupplier blocks = () -> c.inventory.count(com.claudemod.entity.life.ClaudeInventory::isBuildingBlock);
        if (t[0] == 20) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-9, -2, -9), o.offset(9, 5, 9))) nl.setBlock(q, (q.getY() < o.getY() ? net.minecraft.world.level.block.Blocks.NETHERRACK : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); com.claudemod.entity.life.DeathLog.reset(c); c.storageChests.clear();
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c); return true; }
        if (t[0] % 10 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 40) { c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            ItemStack[] pack = {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.BUCKET), new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.COAL, 9), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.COOKED_PORKCHOP, 10), new ItemStack(Items.COOKED_SALMON), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.CRIMSON_PLANKS, 12), new ItemStack(Items.CRIMSON_STEM, 4), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FLINT, 6), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.FURNACE, 4), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.PORKCHOP), new ItemStack(Items.RAW_IRON, 2), new ItemStack(Items.SHIELD), new ItemStack(Items.STICK, 4), new ItemStack(Items.STONE_AXE), new ItemStack(Items.TORCH, 22), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.SHIELD)};
            for (int i = 0; i < 36; i++) c.getInventory().items.set(i, pack[i].copy()); c.getInventory().selected = 0;
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon"; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.lastStep = null; return true; }
        if (t[0] < 45) return true;
        if (t[0] <= 85) { if (t[0] % 20 == 5) { if (t[0] == 45) s2838Said = "blocks " + blocks.getAsInt() + ", open rows " + com.claudemod.director.ClaudeLife.dragonOpenSteps(c); com.claudemod.director.ClaudeLife.dumpJunkTest(c); s2838Low = Math.min(s2838Low, blocks.getAsInt()); s2838Said += "; a look: " + blocks.getAsInt() + " blocks, queued " + c.tasks; } return true; }
        if (t[0] == 86) { s2838Said += "; lying about: " + nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(12)).stream().map(e -> e.getItem().toString()).toList(); return true; }
        if (t[0] == 87) { c.tasks.clear(); c.currentTask = null; for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(12))) e.discard();
            for (int i = 0; i < 36; i++) if (c.getInventory().items.get(i).isEmpty() || c.getInventory().items.get(i).is(Items.NETHERRACK) || c.getInventory().items.get(i).is(Items.CRIMSON_PLANKS)) c.getInventory().items.set(i, new ItemStack(Items.IRON_PICKAXE)); /* (10:07:53: no rock on him, 20 stems) */
            for (int i = 0; i < 36; i++) if (c.getInventory().items.get(i).is(Items.CRIMSON_STEM)) c.getInventory().items.set(i, new ItemStack(Items.CRIMSON_STEM, 20));
            com.claudemod.director.ClaudeLife.makeRoom(c, c.position().add(2, 0, 0), new ItemStack(Items.LEATHER)); return true; }
        int stems = c.getInventory().countItem(Items.CRIMSON_STEM); String said = s2838Said + "; asked room for 1 leather: " + stems + " stems on him";
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(16))) e.discard();
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s2838Low >= 64, "the blocks the dragon run's row asks for thrown for room, asked back at once (live 10:11:33, 10:14:13): " + said);
        check(stems == 20, "20 stems thrown for 1 leather, logs asked for next (live 10:07:53, 10:09:09): " + said);
        pass(stage, t, said); return true;
    }
    /**
     * Stages 2839, 2840 (rehearsal s1-846f5d54-1 on 846f5d54, 09:39:56-09:40:22, 20 -> 6 HP): his own stair cut up through the rock into a
     * cave floor over him, a spider, a zombie and two skeletons there, all heard before.
     * 2839, from 09:40:07: at the stair's top under the cave's floor, "shut in ~1.4 s, the first on it (Zombie 6.2 off) in ~1.8 s" with the
     * spider 6 off not counted; 2 of the 5 blocks in, the spider stood in the lid's cell, cover lost, run on, cornered. The spider set
     * in the lid's cell as the walls go up: hit back out of it and the lid in, never the shelter given up; 12 s of it over 8 HP.
     * 2840, from 09:39:56: 5 under the cave, rock all round, the four known 6-8 off to the north over him, the walk far north and up: the
     * cutter's first step goes up a side away from them; with none known, toward where he's going.
     */
    private static boolean st2839(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean cut = stage[0] == 2840; BlockPos o = new BlockPos(cut ? 59800 : 59700, 20, 59700), me = cut ? o.offset(0, -5, 0) : o.offset(0, -2, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2839On = false; s2839In = false; s2839Low = 99; s2839Lost = ""; s2839Pick = ""; s2839Dig = ""; s2839Alone = ""; s2839M.clear(); c.prefs.put("stay_close", "no"); s2839Tap(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, o, o.offset(16, 0, 0), o.offset(-16, 0, 0), o.offset(0, 0, 16), o.offset(0, 0, -16));
        if (t[0] < 20) return true;
        if (t[0] == 20) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-22, -10, -22), o.offset(22, 14, 22))) { boolean cave = q.getY() >= o.getY() && q.getY() <= o.getY() + 4 && Math.abs(q.getX() - o.getX()) <= 9 && q.getZ() - o.getZ() <= (cut ? -2 : 9) && q.getZ() - o.getZ() >= (cut ? -14 : -9); level.setBlock(q, (cave ? net.minecraft.world.level.block.Blocks.CAVE_AIR : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2 | 16); }
            for (int k = 0; k < 4; k++) for (int y = 0; y < 3; y++) if (k > 0 || y < 2 || !cut) level.setBlock(me.offset(0, y - k, k), net.minecraft.world.level.block.Blocks.CAVE_AIR.defaultBlockState(), 2 | 16); return true; } /* (his stair behind him, up from the south) */
        if (t[0] == 30) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); level.setDayTime(18000);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
            KitPlugStages.caveKit(c, 64, 64); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); for (int i = 0; i < c.getInventory().items.size(); i++) if (c.getInventory().items.get(i).has(net.minecraft.core.component.DataComponents.FOOD)) c.getInventory().items.set(i, ItemStack.EMPTY); /* (0 meals on him) */
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 180f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(15); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < 40) return true;
        if (t[0] == 40) { Object[][] who = cut ? new Object[][] {{net.minecraft.world.entity.EntityType.SPIDER, 1, -6}, {net.minecraft.world.entity.EntityType.ZOMBIE, -1, -6}, {net.minecraft.world.entity.EntityType.SKELETON, 2, -8}, {net.minecraft.world.entity.EntityType.SKELETON, -3, -8}}
                : new Object[][] {{net.minecraft.world.entity.EntityType.SPIDER, -5, 3}, {net.minecraft.world.entity.EntityType.ZOMBIE, 5, -1}, {net.minecraft.world.entity.EntityType.SKELETON, 6, 3}, {net.minecraft.world.entity.EntityType.SKELETON, 8, 8}};
            for (Object[] w : who) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) w[0]).create(level); m.moveTo(o.getX() + (int) w[1] + 0.5, o.getY(), o.getZ() + (int) w[2] + 0.5, 0, 0); m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), net.minecraft.world.entity.MobSpawnType.COMMAND, null); m.setPersistenceRequired(); if (m instanceof net.minecraft.world.entity.monster.Zombie z) z.setBaby(false); level.addFreshEntity(m); s2839M.add(m); if (!cut) m.setTarget(c); com.claudemod.entity.life.Perception.felt(c, m); }
            s2839On = true; if (!cut) { c.tasks.add(new Task.GoTo(o.offset(13, 45, -87), 3.0)); return true; }
            try { var dg = c.work.getClass().getDeclaredMethod("digStepUp", BlockPos.class, double.class); dg.setAccessible(true); dg.invoke(c.work, o.offset(13, 45, -87), 3.0); } catch (Exception e) { check(false, "setup: digStepUp " + e); } /* (the cutter itself: live the planner's own ways out had been tried 5 s before) */
            for (Task k : c.tasks) if (k instanceof Task.Break b) s2839Dig += b.pos().subtract(me).toShortString() + "; "; c.tasks.clear();
            for (var m : s2839M) m.discard(); com.claudemod.entity.life.Perception.reset(c); c.attempts.clear(); return true; }
        if (cut && t[0] == 60) { try { var sd = c.work.getClass().getDeclaredField("stepUpDir"); sd.setAccessible(true); sd.set(c.work, null); var dg = c.work.getClass().getDeclaredMethod("digStepUp", BlockPos.class, double.class); dg.setAccessible(true); dg.invoke(c.work, o.offset(13, 45, -87), 3.0); } catch (Exception e) { check(false, "setup: digStepUp " + e); }
            s2839Alone = ""; for (Task k : c.tasks) if (k instanceof Task.Break b) s2839Alone += b.pos().subtract(me).toShortString() + "; "; c.tasks.clear(); }
        int s = t[0] - 40; s2839Low = Math.min(s2839Low, c.getHealth()); BlockPos f = c.blockPosition();
        if (!cut && !s2839Pick.isEmpty() && !s2839In && level.getBlockState(me.above(2)).canBeReplaced()) { s2839In = true; var sp = s2839M.get(0); sp.moveTo(me.getX() + 0.5, me.getY() + 2, me.getZ() + 0.5); sp.setTarget(c); } /* (as live 1.3 s into it: the spider in the lid's cell, over his head) */
        if (s % 20 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {}, {} HP, doing {}", stage[0], s / 20, f.toShortString(), c.getHealth(), c.currentTask);
        if (c.isAlive() && s < 20 * (cut ? 2 : 12)) return true;
        String said = String.format("%s after %d s, lowest %.1f HP; picks: %s; cover lost: %s; its digs with the four known %s with none %s", f.subtract(o).toShortString(), s / 20, s2839Low, s2839Pick, s2839Lost.isEmpty() ? "never" : s2839Lost, s2839Dig, s2839Alone);
        s2839On = false; for (var m : s2839M) m.discard(); s2839M.clear(); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) e.discard(); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); TripStages.home(c, h, level);
        if (cut) { check(s2839Alone.contains(", -1;"), "nothing known about: the stair toward where he's going, north, not cut: " + said); check(!s2839Dig.isEmpty() && !s2839Dig.contains(", -1;"), "his stair cut up at the four mobs he had heard, another side to hand (live 09:39:56-09:40:07): " + said); }
        else { check(s2839In, "setup: no shut-in picked, or its lid in before the spider: " + said); check(!s2839Lost.contains("stands in its wall"), "the shelter he picked given up, part built, for a mob in one wall's cell (live 09:40:09.113, the spider, 2 of 5 in): " + said); check(s2839Low >= 8, "down to " + s2839Low + " HP at the mouth of his stair (live 20 -> 6): " + said); }
        pass(stage, t, said); return true;
    }
    private static boolean s2839In;
    private static boolean s2839On, s2839Tapped; private static float s2839Low; private static String s2839Lost = "", s2839Pick = ""; private static String s2839Dig = "", s2839Alone = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2839M = new java.util.ArrayList<>();
    private static void s2839Tap() { if (s2839Tapped) return; s2839Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2839", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2839On) return; String m = e.getMessage().getFormattedMessage();
            if (m.contains("(WorkGoal.coverLost)")) s2839Lost += m.substring(m.indexOf("is none ("), Math.min(m.length(), m.indexOf("is none (") + 70)) + "; "; if (m.contains("shutting himself in at")) s2839Pick += m.substring(m.indexOf("shut in ~"), m.indexOf(" HP of arrows")) + "; "; } };
        app.start(); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    /** Stage 2990 (audit 2026-12-21, finding 16: 11 GB of traces in one instance, 91,202 incident files in one save, on by default). Without -Dclaude.record a trace line and an incident write no file; and of 7 incident files the newest 3 are kept, another file there left alone. */
    private static boolean st2990(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var root = level.getServer().getServerDirectory(); var trace = root.resolve("claude-traces").resolve(java.time.LocalDate.now() + "-" + mock[0].getGameProfile().getName() + ".jsonl"); String mark = "s2990-" + s2990;
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2990 = System.nanoTime(); try (var s = java.nio.file.Files.walk(root.resolve("claude-incidents"))) { for (var p : s.filter(q -> q.getFileName().toString().contains("asked_2990")).toList()) java.nio.file.Files.delete(p); } catch (java.io.IOException e) { /* none from a run before */ } return true; }
        if (t[0] == 10) { boolean was = com.claudemod.entity.ClaudeSpawner.testing; com.claudemod.entity.ClaudeSpawner.testing = false; try { com.claudemod.context.PlayerTrace.temp(mock[0], "stage", "\"mark\":\"" + mark + "\""); com.claudemod.entity.life.Watchdog.incident(c, "STAGE 2990", "no recording asked for"); System.setProperty("claude.record", "true"); com.claudemod.entity.life.Watchdog.incident(c, "ASKED 2990", "recording asked for"); } finally { com.claudemod.entity.ClaudeSpawner.testing = was; System.clearProperty("claude.record"); } return true; }
        if (t[0] < 40) return true;
        boolean wrote; long files, asked; String kept;
        try { wrote = java.nio.file.Files.exists(trace) && java.nio.file.Files.readString(trace).contains(mark);
            try (var s = java.nio.file.Files.walk(root)) { files = s.filter(p -> p.getFileName().toString().contains("stage_2990")).count(); }
            try (var s = java.nio.file.Files.walk(root.resolve("claude-incidents"))) { asked = s.filter(p -> p.getFileName().toString().contains("asked_2990")).count(); } catch (java.nio.file.NoSuchFileException e) { asked = 0; }
            var dir = java.nio.file.Files.createTempDirectory("claude2990"); for (int i = 1; i <= 7; i++) java.nio.file.Files.writeString(dir.resolve("2026122" + i + "-000000-death-1.txt"), "x"); java.nio.file.Files.writeString(dir.resolve("notes.txt"), "x");
            com.claudemod.entity.life.Watchdog.class.getMethod("keepNewest", java.nio.file.Path.class, String.class, int.class).invoke(null, dir, "\\d{8}-\\d{6}-.*\\.txt", 3);
            try (var s = java.nio.file.Files.list(dir)) { kept = s.map(p -> p.getFileName().toString().substring(0, 8)).sorted().toList().toString(); }
        } catch (NoSuchMethodException e) { wrote = true; files = -1; asked = 0; kept = "no limit at all"; } catch (Exception e) { check(false, "setup: " + e); return true; }
        String said = "a trace line on file " + wrote + ", incident files " + files + ", with claude.record on " + asked + " beside the saves, kept of seven: " + kept;
        check(!wrote && files == 0, "recordings written with nobody asking for them: " + said); check(asked == 1, "none written, or not beside the saves, with claude.record on: " + said); check(kept.equals("[20261225, 20261226, 20261227, notes.tx]"), "not the newest three, or another file taken: " + said);
        pass(stage, t, said); return true;
    }
    /** Stage 3139 (the user, 12-23: his exact movements recorded on main, and only his). On a server with others on it he and one more walk, break a block and say "mark": his day file has it, theirs isn't written, no incident file, and of his old days the newest 14 are kept, theirs left alone. */
    private static boolean st3139(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.context.PlayerTrace.onStopping(null); return true; }
        var dir = level.getServer().getServerDirectory().resolve("claude-traces"); String day = java.time.LocalDate.now() + "-", his = c.getGameProfile().getName() + ".jsonl", other = mock[0].getGameProfile().getName() + ".jsonl"; var theirs = dir.resolve(day + other);
        try {
            if (t[0] == 10) { boolean was = com.claudemod.entity.ClaudeSpawner.testing; com.claudemod.entity.ClaudeSpawner.testing = false; com.claudemod.context.PlayerTrace.asServer = true; System.setProperty("claude.record", "true");
                try { java.nio.file.Files.createDirectories(dir); java.nio.file.Files.deleteIfExists(theirs); java.nio.file.Files.deleteIfExists(dir.resolve(day + his)); java.nio.file.Files.writeString(dir.resolve("2020-01-01-" + other), "x"); for (int i = 1; i <= 20; i++) java.nio.file.Files.writeString(dir.resolve(String.format("2020-01-%02d-", i) + his), "x");
                    for (ServerPlayer p : new ServerPlayer[] {mock[0], c}) { p.setPos(p.getX() + 0.25, p.getY(), p.getZ()); com.claudemod.context.PlayerTrace.onTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p)); com.claudemod.context.PlayerTrace.block(p, "break", "minecraft:dirt", p.blockPosition().below()); com.claudemod.context.PlayerTrace.onChat(new net.neoforged.neoforge.event.ServerChatEvent(p, "mark 3139", net.minecraft.network.chat.Component.literal("mark 3139"))); }
                    com.claudemod.entity.life.Watchdog.incident(c, "SERVER 3139", "on a server with others");
                } finally { com.claudemod.entity.ClaudeSpawner.testing = was; System.clearProperty("claude.record"); } }
            if (t[0] < 40) return true; com.claudemod.context.PlayerTrace.asServer = false;
            String got = java.nio.file.Files.exists(dir.resolve(day + his)) ? java.nio.file.Files.readString(dir.resolve(day + his)) : ""; boolean wrote = java.nio.file.Files.exists(theirs), left = java.nio.file.Files.deleteIfExists(dir.resolve("2020-01-01-" + other)); long days, files;
            try (var s = java.nio.file.Files.list(dir)) { var all = s.filter(p -> p.getFileName().toString().endsWith("-" + his)).toList(); days = all.size(); for (var p : all) if (p.getFileName().toString().startsWith("2020-")) java.nio.file.Files.delete(p); }
            try (var s = java.nio.file.Files.walk(level.getServer().getServerDirectory().resolve("claude-incidents"))) { files = s.filter(p -> p.getFileName().toString().contains("server_3139")).peek(p -> p.toFile().delete()).count(); } catch (java.nio.file.NoSuchFileException e) { files = 0; }
            String said = "his file has his step " + got.contains("\"k\":\"s\"") + ", his block " + got.contains("\"k\":\"break\"") + "; a file of the other player " + wrote + ", incident files " + files + ", days of his kept " + days + ", the other's old one left alone " + left;
            check(got.contains("\"k\":\"s\"") && got.contains("\"k\":\"break\""), "he isn't recorded: " + said); check(!wrote && files == 0, "somebody else is recorded on a server: " + said); check(days == 14 && left, "not his newest 14 days: " + said); pass(stage, t, said); return true;
        } catch (java.io.IOException e) { check(false, "setup: " + e); return true; }
    }
    /** Stage 2991 (audit 2026-12-21, finding 12): his lessons file with its second line of three cut short. The other two are read, the file as it was is kept as .bad, and the next save writes both back; the read stopped at the bad line, and the save after it wrote the third away for good. */
    private static boolean st2991(int[] stage, int[] t, ClaudeEntity c) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; }
        if (t[0] < 10) return true;
        var f = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("claude").resolve("lessons.jsonl"); var bad = f.resolveSibling("lessons.jsonl.bad"); String said;
        try { com.claudemod.director.Lessons.clearTest(); java.nio.file.Files.deleteIfExists(bad); java.nio.file.Files.createDirectories(f.getParent());
            java.util.function.Function<String, String> line = k -> "{\"key\":\"" + k + "\",\"blocked\":\"" + k + "\",\"why\":\"w\",\"steps\":\"way " + k + "\",\"model\":\"m\",\"worked\":0,\"failed\":2,\"lastFail\":\"x\"}\n";
            String was = line.apply("first") + line.apply("second").substring(0, 40) + "\n" + line.apply("third"); java.nio.file.Files.writeString(f, was); com.claudemod.director.Lessons.reloadTest();
            boolean one = com.claudemod.director.Lessons.failedWay("first") != null, three = com.claudemod.director.Lessons.failedWay("third") != null;
            var sv = com.claudemod.director.Lessons.class.getDeclaredMethod("save"); sv.setAccessible(true); sv.invoke(null);
            String now = java.nio.file.Files.readString(f); boolean kept = java.nio.file.Files.exists(bad) && java.nio.file.Files.readString(bad).equals(was), tmp = java.nio.file.Files.exists(f.resolveSibling("lessons.jsonl.tmp"));
            said = "read: first " + one + ", third " + three + "; saved: first " + now.contains("way first") + ", third " + now.contains("way third") + "; the damaged file kept " + kept + "; a temp file left " + tmp;
            com.claudemod.director.Lessons.clearTest(); java.nio.file.Files.deleteIfExists(bad);
            check(one && three && now.contains("way first") && now.contains("way third") && kept && !tmp, "one bad line and lessons gone: " + said);
        } catch (java.io.IOException | ReflectiveOperationException e) { check(false, "setup: " + e); return true; }
        pass(stage, t, said); return true;
    }
    /** Stage 2992 (audit 2026-12-21, finding 12). His memory file cut short on the disk: the one before it is read, the damaged one kept as .bad; a blank memory was saved over it 10 s on. And one part of it that can't be read (his temporary blocks', a world id that is none): the rest is all loaded, and the file as it was kept as .bad; everything after it stayed blank and was saved blank. */
    private static boolean st2992(int[] stage, int[] t, ClaudeEntity c, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; }
        if (t[0] < 10) return true;
        var P = mock[0]; String said; boolean ok; var was = com.claudemod.context.PlayerProfile.mine(P);
        var f = P.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve(com.claudemod.entity.ClaudeSpawner.profile().getId() + "-claude.dat"); var bad = f.resolveSibling(f.getFileName() + ".bad");
        try { java.nio.file.Files.deleteIfExists(bad);
            var m = new net.minecraft.nbt.CompoundTag(); m.putString("wornChoice", "s2992 before"); com.claudemod.context.PlayerProfile.setMine(P, m); com.claudemod.context.PlayerProfile.setInventory(P, null);
            m = new net.minecraft.nbt.CompoundTag(); m.putString("wornChoice", "s2992 last"); com.claudemod.context.PlayerProfile.setMine(P, m); com.claudemod.context.PlayerProfile.setInventory(P, null);
            com.claudemod.context.PlayerProfile.written(); byte[] all = java.nio.file.Files.readAllBytes(f); java.nio.file.Files.write(f, java.util.Arrays.copyOf(all, all.length / 2)); com.claudemod.context.PlayerProfile.clear();
            String read; try { var back = com.claudemod.context.PlayerProfile.mine(P); read = back == null ? "nothing" : back.getString("wornChoice"); } catch (RuntimeException x) { read = "thrown out of the load, " + x; } boolean kept = java.nio.file.Files.exists(bad) && java.nio.file.Files.size(bad) == all.length / 2;
            m = new net.minecraft.nbt.CompoundTag(); var temps = new net.minecraft.nbt.CompoundTag(); var e = new net.minecraft.nbt.ListTag(); var one = new net.minecraft.nbt.CompoundTag(); one.putLong("p", BlockPos.ZERO.asLong()); one.putString("i", "dirt"); one.putString("w", "bridge"); one.putString("dim", "NOT A WORLD"); e.add(one); temps.put("e", e); m.put("temps", temps); m.putString("wornChoice", "s2992 part"); var st = new net.minecraft.nbt.CompoundTag(); m.put("standing", st); m.putLongArray("landings", new long[] {BlockPos.ZERO.above(77).asLong()});
            com.claudemod.context.PlayerProfile.setMine(P, m); com.claudemod.context.PlayerProfile.setInventory(P, null); java.nio.file.Files.deleteIfExists(bad); String threw = "no"; try { c.loadMineTest(P); } catch (RuntimeException x) { threw = x.getClass().getSimpleName(); } c.saveMine(P); var now = java.nio.file.Files.exists(bad) ? net.minecraft.nbt.NbtIo.readCompressed(bad, net.minecraft.nbt.NbtAccounter.unlimitedHeap()).getCompound("mine") : new net.minecraft.nbt.CompoundTag();
            boolean part = now.getCompound("temps").toString().contains("NOT A WORLD");
            said = "the file cut short: read " + read + ", the damaged one kept " + kept + "; a part that can't be read: loading threw " + threw + ", what's round it loaded " + c.wornChoice + ", the file as it was kept " + part; ok = read.startsWith("s2992") && kept && threw.equals("no") && c.wornChoice.equals("s2992 part") && part;
            java.nio.file.Files.deleteIfExists(bad); com.claudemod.context.PlayerProfile.setMine(P, was); com.claudemod.context.PlayerProfile.setInventory(P, null); c.wornChoice = ""; com.claudemod.entity.life.TempLedger.reset(c);
        } catch (java.io.IOException | RuntimeException x) { var w = x.getStackTrace(); check(false, "a bad read of his memory threw out of the load: " + x + " at " + (w.length == 0 ? "?" : w[0])); return true; }
        check(ok, "his memory of the world lost to one bad read: " + said); pass(stage, t, said); return true;
    }
    /** Stage 2995 (rr-audit 22:05:22 2026-12-21, "Fat_Herobrine was slain by Claude", 213,61,-91: side by side with them against Kobblins in a spot 2 high, he swung on the ground with them 0.5-1.3 off, "sweeps the Player beside it: the jump 3 ticks ago never left the ground", twice into them). A room 3 by 3 and 2 high, them at 3 health 0.8 beside him, two zombies on him, his wooden sword: they take nothing from him and both zombies die. Four times: every swing full at once, as that pack's old combat mod has it (attack speed 1024), and vanilla's cooldown; each fed at full health, then too hungry to sprint at 7. */
    private static int s2995At, s2995Pass; private static String s2995Said = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2995M = new java.util.ArrayList<>();
    private static boolean st2995(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 22, 8)); ServerPlayer P = mock[0];
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2995At = 0; s2995Pass = 0; s2995Said = ""; for (var m : s2995M) m.discard(); s2995M.clear(); level.setDayTime(6000); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] < 10) return true;
        if (s2995At == 0) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) e.discard();
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 3; y++) level.setBlock(o.offset(x, y, z), (Math.abs(x) <= 1 && Math.abs(z) <= 1 && (y == 0 || y == 1) ? net.minecraft.world.level.block.Blocks.AIR : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2);
            c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.WOODEN_SWORD)); c.getInventory().selected = 0;
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.9); c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED).setBaseValue(s2995Pass < 2 ? 1024 : 4); c.setHealth(s2995Pass % 2 == 0 ? 20 : 7); c.getFoodData().setFoodLevel(s2995Pass % 2 == 0 ? 20 : 5); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            P.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); P.teleportTo(level, o.getX() + 1.3, o.getY(), o.getZ() + 0.9, 180, 0); P.setHealth(3);
            s2995At = t[0]; return true; }
        int in = t[0] - s2995At; if (in < 70) { P.getAbilities().invulnerable = false; level.getServer().setPvpAllowed(true); } if (in == 40) { P.setHealth(3); P.invulnerableTime = 0; try { var si = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime"); si.setAccessible(true); int was = si.getInt(P); si.setInt(P, 0); boolean took = P.hurt(level.damageSources().playerAttack(c), 1); check(took && P.getHealth() < 3, "setup: a hit of his on the player beside him does nothing: took " + took + ", health " + P.getHealth() + ", just-in time " + was + ", invulnerable " + P.isInvulnerableTo(level.damageSources().playerAttack(c)) + " " + P.getAbilities().invulnerable + ", may harm " + P.canHarmPlayer(c) + ", alive " + P.isAlive() + ", removed " + P.isRemoved() + ", age " + P.tickCount + ", mode " + P.gameMode.getGameModeForPlayer()); } catch (ReflectiveOperationException x) { check(false, "setup: " + x); } }
        if (in == 65) P.hurt(level.damageSources().generic(), 0.01f); // (the last harm on them isn't his)
        if (in < 70) { P.setHealth(3); return true; }
        if (in == 70) { // (the mobs only now: he goes at them by himself, and the player is back on 3 and out of the last hurt's frames)
            for (int i = 0; i < 2; i++) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 0.9 - i * 0.9, o.getY(), o.getZ() - 0.4, 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2995M.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); }
            for (var m : s2995M) c.tasks.add(new Task.Attack(m.getUUID(), 20 * 40)); return true; }
        boolean his = P.getLastDamageSource() != null && P.getLastDamageSource().getEntity() == c, hit = P.getHealth() < 3 || his; int left = (int) s2995M.stream().filter(net.minecraft.world.entity.Entity::isAlive).count();
        if (!hit && left > 0 && in < 70 + 20 * 40) return true;
        s2995Said += (s2995Pass == 0 ? "" : "; ") + (s2995Pass < 2 ? "no cooldown, " : "vanilla's, ") + (s2995Pass % 2 == 0 ? "fed: " : "hungry: ") + "them at " + P.getHealth() + " of 3" + (hit ? " (by him: " + his + ")" : "") + ", " + left + " zombie(s) left after " + (in - 70) / 20.0 + " s";
        for (var m : s2995M) m.discard(); s2995M.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
        if (!hit && left == 0 && s2995Pass++ < 3) { s2995At = 0; return true; }
        c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED).setBaseValue(4);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2995 {}", s2995Said); P.setHealth(20); P.getAbilities().invulnerable = true; P.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getInventory().clearContent();
        check(!hit, "his swing hit the player beside him: " + s2995Said); check(left == 0, "the mobs weren't killed: " + s2995Said); pass(stage, t, s2995Said); return true;
    }
    /** Stage 2999 (rr-audit 22:00:00 2026-12-21, 193,62,-92 for 1216,64,-1152, a boat on him: "UnsupportedOperationException" out of Route.withBoats, 4 times, the walk dropped and them waiting 275 off): the land plan ends out on the water and its shore is the cell beside him, so its legs end where he stands and only the crossing is left. A cell off open water as far as the land is loaded, told to a spot 1,500 over it: in his boat and well out inside 25 s. */
    private static int s2999T;
    private static boolean st2999(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        BlockPos o = new BlockPos(8200, 70, 9000); int w = 150;
        if (t[0] == 1) { level.getServer().getPlayerList().setSimulationDistance(8); level.getServer().getPlayerList().setViewDistance(8); ClaudeBodyTest.scenarioReset(c); s2999T = 0; level.setDayTime(6000); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (int x = -4; x <= w; x++) for (int z = -140; z <= 140; z++) for (int y = -4; y <= -1; y++) level.setBlock(o.offset(x, y, z), (x >= 1 && y >= -3 ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(w + 20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.BREAD, 8)); c.getInventory().add(new ItemStack(Items.OAK_BOAT)); c.getFoodData().setFoodLevel(20); c.setHealth(20);
            c.teleportTo(level, o.getX() - 0.5, o.getY(), o.getZ() + 0.5, 0, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; }
        if (s2999T == 0 && t[0] >= 200 && (t[0] >= 1200 || java.util.stream.Stream.of(o.offset(118, 0, 0), o.offset(100, 0, 100), o.offset(100, 0, -100), o.offset(0, 0, 118), o.offset(0, 0, -118)).allMatch(level::isLoaded))) { // (the water loaded all round, as live: with less of it the search gets to a swimmer's last cell, one past where a boat fits, and the plan is a swim)
            c.tasks.add(new Task.GoTo(o.offset(1500, 0, 0), 0.3)); s2999T = t[0]; }
        if (s2999T == 0) return true;
        double s = (t[0] - s2999T) / 20.0, out = c.getX() - o.getX(); boolean boat = c.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat; if (!(boat && out > 30) && s < 25) return true;
        String said = (boat ? "in his boat" : "in no boat") + ", " + String.format("%.0f", out) + " out after " + s + " s, " + c.currentTask + ", " + com.claudemod.entity.nav.Route.lastWhy; boolean ok = boat && out > 30;
        c.stopRiding(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.vehicle.Boat.class, new net.minecraft.world.phys.AABB(o).inflate(w + 20))) e.discard();
        c.getInventory().clearContent(); BlockPos home = h.absolutePos(new BlockPos(2, 2, 2)); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0); com.claudemod.entity.life.Watchdog.teleported(c);
        check(ok, "the crossing from the shore he stands on not begun: " + said); pass(stage, t, said); return true;
    }
    /** Stage 2988 (rr-audit 21:57:50 2026-12-21, a go_to 1,787 blocks off: the server 16.7 s in one tick, the walk's own ladder check reading the block at its far end before asking whether it was in his column, and the land there made for it). A walk 1,500 off, then one his route has no legs for (his walker's alone): no chunk at its end is loaded in 10 s of either. */
    private static int s3000T, s3000Part; private static BlockPos s3000Far; private static boolean s3000Listen; private static String s3000By = ""; // (s3000By: whose read had it loaded)
    private static boolean st3000(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s3000T = 0; s3000Part = 0; level.setDayTime(6000); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); if (t[0] < 30) return true;
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), far = o.offset(1500, 0, s3000Part * 400);
        if (s3000T == 0) {
            c.getInventory().clearContent(); c.getFoodData().setFoodLevel(20); c.setHealth(20); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); com.claudemod.entity.life.Watchdog.teleported(c); c.skillQueue.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
            check(level.getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) == null, "setup: the far end is loaded already");
            if (s3000Part == 1) try { var f = com.claudemod.entity.goals.WorkGoal.class.getDeclaredField("hopsTried"); f.setAccessible(true); @SuppressWarnings("unchecked") var m = (java.util.Map<BlockPos, Integer>) f.get(java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? null : c.work); m.put(far, c.tickCount); } catch (ReflectiveOperationException x) { check(false, "setup: " + x); }
            s3000Far = far; s3000By = ""; if (!s3000Listen) { s3000Listen = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> { if (s3000Far != null && s3000By.isEmpty() && !e.getLevel().isClientSide() && e.getChunk().getPos().equals(new net.minecraft.world.level.ChunkPos(s3000Far))) s3000By = java.util.Arrays.stream(Thread.currentThread().getStackTrace()).filter(x -> x.getClassName().startsWith("com.claudemod.") && !x.getClassName().contains(".test.")).limit(4).map(x -> x.getClassName().substring(x.getClassName().lastIndexOf('.') + 1) + "." + x.getMethodName() + ":" + x.getLineNumber()).toList().toString(); }); }
            c.tasks.add(new Task.GoTo(far, 0.3)); s3000T = t[0]; return true; }
        boolean loaded = level.getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) != null; if (!loaded && t[0] - s3000T < 200) return true;
        String said = (s3000Part == 0 ? "a walk 1,500 off" : "his walker's alone") + ": its end " + (loaded ? "loaded " + (t[0] - s3000T) + " tick(s) in by " + s3000By : "never loaded in 10 s") + ", he's " + (int) c.position().distanceTo(o.getBottomCenter()) + " on his way, " + c.currentTask;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2988 {}", said); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; check(!loaded, "the land at the walk's far end made on the server's tick: " + said);
        if (s3000Part++ == 0) { s3000T = 0; return true; } c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 0); com.claudemod.entity.life.Watchdog.teleported(c); pass(stage, t, said); return true;
    }
    /** Stage 2947: iron on him but for his head, no sword and no pick. At vanilla's speed a sword's fights saved are worth more an ingot than the pick (0.625 s a swing); at rr-audit's, where a hurt mob's half second is all he waits, the pick is: with three ingots that's what he makes. */
    private static boolean st2947(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; } if (t[0] < 10) return true;
        var speed = c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED); boolean set = c.ironSetMade; c.ironSetMade = false; c.getInventory().clearContent();
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY);
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        if (t[0] < 30) return true; // (the armor's points are on him a tick after)
        String[] said = new String[2]; for (int k = 0; k < 2; k++) { speed.setBaseValue(k == 0 ? 4 : 1024); var l = new java.util.ArrayList<>(com.claudemod.director.Kit.missing(c, true).keySet()); said[k] = l.stream().map(i -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath()).filter(n -> n.equals("iron_sword") || n.equals("iron_pickaxe")).toList().toString(); }
        speed.setBaseValue(4); c.ironSetMade = set; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        String how = "armor " + c.getArmorValue() + ", at vanilla's speed " + said[0] + ", at 1024 " + said[1];
        check(said[0].equals("[iron_sword, iron_pickaxe]") && said[1].equals("[iron_pickaxe, iron_sword]"), "the kit's order doesn't read his swing: " + how); pass(stage, t, how); return true;
    }
    /** Stages 2996 and 2997 (the user 2026-12-21: does he use a mod that takes the attack cooldown off to his advantage? On rr-audit his swings were full every tick, and he priced a fight at 0.92 s a swing over 47 prices and took the sword). Three zombies in reach, an iron sword and an iron axe on him, his record of slow fights at vanilla's speed. 2996, his attack speed raised to 1024: the price is at the half second a hurt mob takes no more, the axe in hand, all three dead in near the least time that allows. 2997, vanilla's speed: the sword, his record's pace, as before. */
    private static int s2996T; private static String s2996Said = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2996M = new java.util.ArrayList<>();
    private static boolean st2996(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        BlockPos o = h.absolutePos(new BlockPos(8, 22, 8)); boolean fast = stage[0] == 2996; var speed = c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2996T = 0; for (var m : s2996M) m.discard(); s2996M.clear(); level.setDayTime(6000); }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no");
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) e.discard();
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) for (int y = -1; y <= 4; y++) level.setBlock(o.offset(x, y, z), (y == -1 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            c.getInventory().items.set(0, new ItemStack(Items.IRON_SWORD)); c.getInventory().items.set(1, new ItemStack(Items.IRON_AXE)); c.getInventory().selected = 0; speed.setBaseValue(fast ? 1024 : 4);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; return true; }
        if (t[0] == 30) {
            com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); var L = com.claudemod.entity.life.CombatLog.class;
            try { L.getMethod("paceForTest", ClaudeEntity.class, double.class, double.class).invoke(null, c, 1.6, 2.0); } catch (ReflectiveOperationException e) { com.claudemod.entity.life.CombatLog.paceForTest(c, 2.0); } // (his record at a sword's 1.6 a second; on the code before, one record for every speed)
            for (int i = 0; i < 3; i++) { double a = i * 2 * Math.PI / 3; var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); z.moveTo(o.getX() + 0.5 + 2.2 * Math.cos(a), o.getY(), o.getZ() + 0.5 + 2.2 * Math.sin(a), 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2996M.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); }
            String price = c.work.fleeOddsForTest(s2996M.get(0)); String best = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(com.claudemod.entity.goals.WorkGoal.bestWeapon(c).getItem()).getPath(); double pace = com.claudemod.entity.life.CombatLog.secsPerSwing(c);
            s2996Said = "his weapon " + best + ", his record's pace here " + pace + ", " + price; for (var m : s2996M) c.tasks.add(new Task.Attack(m.getUUID(), 20 * 30)); s2996T = t[0]; return true; }
        if (s2996T == 0) return true;
        int left = (int) s2996M.stream().filter(net.minecraft.world.entity.Entity::isAlive).count(); double s = (t[0] - s2996T) / 20.0; if (left > 0 && s < 40) return true;
        s2996Said = "three zombies, " + left + " left after " + s + " s with the " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(c.getMainHandItem().getItem()).getPath() + "; " + s2996Said; for (var m : s2996M) m.discard(); s2996M.clear(); speed.setBaseValue(4); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, ItemStack.EMPTY);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] {} {}", stage[0], s2996Said);
        check(left == 0, "not killed: " + s2996Said); check(s2996Said.contains("his weapon " + (fast ? "iron_axe" : "iron_sword")), "the wrong weapon: " + s2996Said); check(s2996Said.contains("pace here " + (fast ? "NaN" : "2.0")), "another speed's pace in the price: " + s2996Said); check(s <= (fast ? 4.5 : 12), "slow: " + s2996Said);
        pass(stage, t, s2996Said); return true;
    }
    /** Stage 2994 (audit 2026-12-21, finding 14: "Fat_Herobrine left the game" 846 times in the logs, Claude never: his disconnect stopped half way, so nothing was saved on it and the server's stop took him out unseen). All in one tick, since it takes his body out (run it alone or last): in a boat with nobody of his about he is disconnected: off the list, his memory written; back in: in his boat, his pack as it was. The server stopping: off, his memory written. Dead when he logs off: he comes back to a respawn, not on his feet where he died. Dead with nobody left on: saved dead, so his pack isn't on him and on the ground both. */
    private static boolean st2994(int[] stage, int[] t, ClaudeEntity c, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; }
        if (t[0] < 10) return true;
        var srv = level.getServer(); var list = srv.getPlayerList(); ServerPlayer P = mock[0]; java.util.List<String> bad = new java.util.ArrayList<>(); String said = "";
        java.util.function.Predicate<ClaudeEntity> in = x -> list.getPlayers().contains(x);
        java.util.function.Supplier<String> worn = () -> { var m = com.claudemod.context.PlayerProfile.mine(P); return m == null ? "" : m.getString("wornChoice"); };
        try {
            var loaded = ClaudeEntity.class.getDeclaredField("mineLoaded"); loaded.setAccessible(true);
            var respawn = com.claudemod.entity.ClaudeSpawner.class.getDeclaredMethod("respawn", net.minecraft.server.MinecraftServer.class); respawn.setAccessible(true);
            java.nio.file.Path dat = srv.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).resolve(c.getUUID() + ".dat");
            // 1: a disconnect, in a boat
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND, 7)); c.setTarget(null); c.wornChoice = "s2994 off"; loaded.setBoolean(c, true);
            var boat = net.minecraft.world.entity.EntityType.BOAT.create(level); boat.moveTo(c.getX(), c.getY(), c.getZ(), 0, 0); level.addFreshEntity(boat); c.startRiding(boat, true); java.util.UUID boatId = boat.getUUID();
            c.connection.disconnect(net.minecraft.network.chat.Component.literal("nobody to play with"));
            boolean off = !in.test(c); said += "disconnected: off the list " + off + ", his memory written '" + worn.get() + "'"; if (!off) bad.add("a disconnect leaves him in the game"); if (!worn.get().equals("s2994 off")) bad.add("his memory isn't written as he logs off"); if (!off) list.remove(c);
            // 2: back in, in his boat
            ClaudeEntity n = com.claudemod.entity.ClaudeSpawner.join(srv, null); boolean rides = n.getVehicle() != null && n.getVehicle().getUUID().equals(boatId); int dia = n.getInventory().countItem(Items.DIAMOND);
            said += "; back in: in his boat " + rides + ", diamonds " + dia; if (!rides) bad.add("what he rode is gone"); if (dia != 7) bad.add("his pack changed"); n.stopRiding(); for (var b : level.getEntitiesOfClass(net.minecraft.world.entity.vehicle.Boat.class, n.getBoundingBox().inflate(8))) b.discard();
            // 3: the server stopping
            n.wornChoice = "s2994 stop"; loaded.setBoolean(n, true); net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.server.ServerStoppingEvent(srv));
            off = !in.test(n); said += "; the server stopping: off " + off + ", his memory written '" + worn.get() + "'"; if (!worn.get().equals("s2994 stop")) bad.add("his memory isn't written as the server stops"); if (!off) list.remove(n);
            // 3b: the same, another mod's log-off handler throwing
            n = com.claudemod.entity.ClaudeSpawner.join(srv, null); n.addTag("othermod_leaves"); n.wornChoice = "s2994 thrown"; loaded.setBoolean(n, true); n.getInventory().add(new ItemStack(Items.EMERALD, 5)); com.claudemod.entity.ClaudeSpawner.onStopping(new net.neoforged.neoforge.event.server.ServerStoppingEvent(srv));
            var kept = net.minecraft.nbt.NbtIo.readCompressed(dat, net.minecraft.nbt.NbtAccounter.unlimitedHeap()).getList("Inventory", 10).toString().contains("emerald"); off = !in.test(n) && level.getEntity(n.getUUID()) == null;
            said += "; a mod's handler throwing: off " + off + ", his memory '" + worn.get() + "', his pack saved " + kept; if (!off || !kept || !worn.get().equals("s2994 thrown")) bad.add("another mod's throw keeps him in");
            // 4: dead as he logs off
            n = com.claudemod.entity.ClaudeSpawner.join(srv, null); n.removeTag("othermod_leaves"); n.kill(); boolean died = n.isDeadOrDying(); n.connection.disconnect(net.minecraft.network.chat.Component.literal("nobody to play with")); if (in.test(n)) list.remove(n);
            com.claudemod.entity.ClaudeSpawner.clear(); n = com.claudemod.entity.ClaudeSpawner.join(srv, null); boolean waits = n.isDeadOrDying() && com.claudemod.entity.ClaudeSpawner.pendingRespawn(n); ClaudeEntity up = n;
            if (waits) { respawn.invoke(null, srv); up = ClaudeEntity.any(srv).orElse(null); }
            boolean fresh = up != null && up != n && up.isAlive() && up.getInventory().countItem(Items.DIAMOND) == 0;
            said += "; logged off dead " + died + ": back in to a respawn " + waits + ", up in a new body with an empty pack " + fresh; if (!died || !waits || !fresh) bad.add("a dead body stands up where it died"); if (up == null) up = com.claudemod.entity.ClaudeSpawner.join(srv, null);
            // 5: dead, and everyone gone before he's back
            up.getInventory().add(new ItemStack(Items.DIAMOND, 3)); list.saveAll(); for (ServerPlayer x : java.util.List.copyOf(list.getPlayers())) if (!(x instanceof ClaudeEntity)) list.remove(x);
            up.setTarget(null); up.kill(); respawn.invoke(null, srv); var tag = net.minecraft.nbt.NbtIo.readCompressed(dat, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); float hp = tag.getFloat("Health"); int stacks = tag.getList("Inventory", 10).size();
            said += "; dead with nobody left: off " + !in.test(up) + ", saved with health " + hp + " and " + stacks + " stack(s)"; if (in.test(up) || hp > 0 || stacks > 0) bad.add("his pack saved on him and dropped on the ground");
        } catch (ReflectiveOperationException | java.io.IOException | RuntimeException x) { var w = x.getStackTrace(); check(false, "threw: " + x + " cause " + x.getCause() + " at " + (w.length == 0 ? "?" : w[0]) + "; " + said); return true; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2994 {}", said);
        check(bad.isEmpty(), String.join("; ", bad) + " | " + said); pass(stage, t, said); return true;
    }
    /** Stage 2998 (rr-audit 22:44:31-22:49 2026-12-21, alone at 42,64,222 inside the server's spawn protection, no op): a tower, then "two down and a lid" there, every dig and block turned away by the game, "his cover is none", the same hole again, 850 times in 5 min. At night with one zombie he knows of 12 off, the ground within 6 of him protected (here a cancelled break or place, and what he can know of it), dirt all round: he is down his hole outside it inside 30 s, and dug in once. */
    private static BlockPos s2998O; private static int s2998T; private static boolean s2998Listen; private static java.util.function.Predicate<BlockPos> s2998Prot; private static int s2998Turned; private static net.minecraft.world.entity.Mob s2998Z;
    private static boolean st2998(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2998T = 0; s2998Turned = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); if (t[0] < 10) return true;
        BlockPos o = h.absolutePos(new BlockPos(16, 22, 16));
        if (t[0] == 10) { s2998O = o; level.setDayTime(14000);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48))) e.discard();
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -6, -16), o.offset(16, 8, 16))) { int y = q.getY() - o.getY(); level.setBlock(q, (y >= 0 ? net.minecraft.world.level.block.Blocks.AIR : y == -1 ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK : y >= -4 ? net.minecraft.world.level.block.Blocks.DIRT : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2); }
            s2998Prot = q -> Math.abs(q.getX() - o.getX()) <= 6 && Math.abs(q.getZ() - o.getZ()) <= 6; ClaudeEntity.protectedForTest = s2998Prot;
            if (!s2998Listen) { s2998Listen = true; net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) -> { if (s2998Prot != null && s2998Prot.test(e.getPos())) { e.setCanceled(true); s2998Turned++; } }); net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent e) -> { if (s2998Prot != null && s2998Prot.test(e.getPos())) { e.setCanceled(true); s2998Turned++; } }); }
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 12)); c.getInventory().add(new ItemStack(Items.WOODEN_PICKAXE)); c.getInventory().add(new ItemStack(Items.STONE_SWORD));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(18); c.getFoodData().setFoodLevel(15); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            s2998Z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); s2998Z.moveTo(o.getX() + 0.5, o.getY(), o.getZ() - 12.5, 0, 0); s2998Z.setNoAi(true); s2998Z.setPersistenceRequired(); level.addFreshEntity(s2998Z); return true; }
        com.claudemod.entity.life.Perception.noteSeenTest(c, s2998Z);
        if (t[0] == 30) { c.lastStep = new com.claudemod.entity.life.Skills.Step("shelter", "", 1); c.work.shelter(); s2998T = t[0]; return true; }
        if (s2998T == 0) return true;
        double s = (t[0] - s2998T) / 20.0; boolean in = c.getY() <= o.getY() - 1.9 && !level.getBlockState(c.blockPosition().above(2)).isAir(); if (!in && s < 30) return true;
        if (in && s2998Turned == 0 && t[0] % 100 != 0) return true; // (a few seconds more in it: it holds)
        String said = (in ? "down his hole" : "no cover") + " at " + c.blockPosition().subtract(o).toShortString() + " from where he stood after " + s + " s, " + s2998Turned + " dig(s) and block(s) turned away, " + c.currentTask;
        s2998Prot = null; ClaudeEntity.protectedForTest = null; s2998Z.discard(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); level.setDayTime(6000); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2998 {}", said);
        check(in, "no cover made where the game lets him work: " + said); pass(stage, t, said); return true;
    }
    /** Stage 2993 (audit 2026-12-21, finding 11: some 300 static maps hold what he knows, keyed by his id, the same in every world, and a server start cleared three things: world A's piles, portals, ore and house in world B, and saved into B's file 10 s on). Things of this world put in seven of them, a server starting: none of it is left; and his next body's clock goes on from the last one's. Run it alone or last: that next body takes this one's place in the world, and both are gone after it. */
    private static boolean st2993(int[] stage, int[] t, ClaudeEntity c, ServerLevel level) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; }
        if (t[0] < 10) return true;
        BlockPos p = new BlockPos(1234, 50, 4321); var L = com.claudemod.director.ClaudeLife.class; String left;
        java.util.function.Function<String, Object> f = n -> { try { var x = L.getDeclaredField(n); x.setAccessible(true); return x.get(null); } catch (ReflectiveOperationException e) { return "no field " + n; } };
        com.claudemod.entity.life.DeathLog.died(c, level, p, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(level, p.getX(), p.getY(), p.getZ(), new ItemStack(Items.DIAMOND_PICKAXE))));
        com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, p, "him", "lit"); com.claudemod.director.ClaudeLife.seenOre(c).add(p); com.claudemod.director.ClaudeLife.lavaSeen(c).add(p); com.claudemod.director.ClaudeLife.bridgeBlocks().add(p); com.claudemod.director.ClaudeLife.netherPortal.put(c.getUUID(), p); com.claudemod.entity.life.TempLedger.bookForTest(c, p, "dirt", "bridge");
        java.util.function.Supplier<String> has = () -> { StringBuilder b = new StringBuilder(); try { var a = com.claudemod.entity.life.DeathLog.class.getDeclaredField("all"); a.setAccessible(true); var m = (java.util.Map<?, ?>) a.get(null); if (m != null && m.containsKey(c.getUUID())) b.append("his piles, "); } catch (ReflectiveOperationException e) { b.append(e); }
            if (com.claudemod.director.ClaudeLife.netherPortal.containsKey(c.getUUID())) b.append("his Nether portal, "); if (((java.util.Map<?, ?>) f.apply("seenOre")).containsKey(c.getUUID())) b.append("the ore he saw, "); if (com.claudemod.director.ClaudeLife.lavaSeen(c).contains(p)) b.append("the lava he saw, "); if (com.claudemod.director.ClaudeLife.bridgeBlocks().contains(p)) b.append("his bridge, "); if (com.claudemod.entity.life.PortalMap.net(c).portals.stream().anyMatch(q -> q.at.equals(p))) b.append("his portal map, "); if (com.claudemod.entity.life.TempLedger.has(c, p)) b.append("his temporary blocks, "); return b.toString(); };
        String before = has.get();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.server.ServerStartingEvent(level.getServer())); left = has.get();
        int was = c.tickCount; ClaudeEntity n = com.claudemod.entity.ClaudeSpawner.join(level.getServer(), null); int now = n.tickCount; level.getServer().getPlayerList().remove(n);
        String said = "put in: " + before + "after a server start still there: " + (left.isEmpty() ? "nothing" : left) + " the clock " + was + ", in his next body " + now;
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.director.ClaudeLife.seenOre(c).clear(); com.claudemod.director.ClaudeLife.netherPortal.remove(c.getUUID()); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.bridgeBlocks().clear();
        check(before.split(", ").length == 7, "setup: " + said); check(left.isEmpty(), "one world's memory in the next: " + said); check(now >= was, "his clock back at the start with the old stamps about: " + said);
        pass(stage, t, said); return true;
    }
    private static long s2990;
    private static String s2838Said = ""; private static int s2838Low = 999;
    private static int s2835Half = -1, s2835Built = -1, s2835Go = -1, s2835Out = -1, s2835Shaft = -1, s2835Wet = -1; private static float s2835Low = 99; private static String s2835Said = "";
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
        if (t[0] == s2777Built + 30) { s2777Go = t[0]; s2777GoN = -1; s2777MaxN = 0; String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2777 under the ledge with 0 blocks: recover_drops -> {} | queue {}", r, c.skillQueue); return true; }
        if (t[0] < s2777Built + 30) return true;
        boolean got = c.getInventory().countItem(Items.DIAMOND_PICKAXE) > 0 && c.getInventory().countItem(Items.BOW) > 1; /* (his own bow besides C's) */ s2777Top = Math.max(s2777Top, c.getBlockY());
        if (got && s2777Got < 0) s2777Got = t[0]; s2777Top = Math.max(s2777Top, c.getBlockY());
        { int nr = com.claudemod.entity.nav.ActionPath.moveBlocks(c) - com.claudemod.entity.nav.ActionPath.spareWood(c); s2777MaxN = Math.max(s2777MaxN, nr); s2777GoN = s2777MaxN; } // (the most blocks he held for the climb, as pileBlocksFirst counts them: the run's blocks step's take)
        if (!got && t[0] - s2777Go < 20 * 120) return true;
        String said = s2777Room + String.format("; under the ledge with 0 blocks: %d blocks at most, up to y %d (the ledge is y 51), C's pick and bow %s, at %s, %d block(s) on him", s2777GoN, s2777Top, got ? "in hand " + (s2777Got - s2777Go) / 20.0 + " s on" : "not got in 120 s", c.blockPosition().toShortString(), com.claudemod.entity.nav.ActionPath.moveBlocks(c) - com.claudemod.entity.nav.ActionPath.spareWood(c));
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(!s2777Room.contains("golden chestplate thrown"), "his gold piece thrown in the Nether for pile room: " + said);
        check(s2777Pack, "through his portal without room for the valuable stacks his piles hold (the bore's rock kept past the run's blocks): " + said);
        java.util.regex.Matcher mb = java.util.regex.Pattern.compile("blocks kept (\\d+)").matcher(s2777Room); int kept = mb.find() ? Integer.parseInt(mb.group(1)) : -1;
        check(kept >= 64, "the run's blocks thrown for pile room: " + said);
        check(s2777GoN >= 16, "up C's ledge with " + s2777GoN + " blocks at most, under the 16 the run's blocks step works to (the collect's first batch in sight, 9-13 of the 32 asked: the climb ran out 2 off the pile, a third of the runs on ac1eca73 and 37922089): " + said);
        check(got, "0 blocks and a pick under C's 15-up ledge: C's pick and bow not in hand in 120 s (live: 2.5 min at 83, 42, 39 and 83, 36, 49): " + said); /* (the diagonal step up by the drop at 84, 51, 41 his plain route took and his body refused: one judgement now, Controls.diagonalDrop, stage 2778) */
        pass(stage, t, said);
        return true;
    }
    private static int s2777Built = -1, s2777Go = -1, s2777Got = -1, s2777Top = -99, s2777GoN = -1, s2777MaxN = 0; private static String s2777Room = ""; private static boolean s2777Pack;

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

    /**
     * Stage 2781 (rehearsal s1-71d160c0-1 on 71d160c0, 14:01:59-14:03:23, wip/reh-s1-71d160c0-1.log): in the save's cave at night with a
     * wooden sword, his pile at 368, 0, -246 a few off: pileArm "my stone axe out of my chest first" (384, 69, -250, 70 off and up), the
     * axe's step in front of the run. The pile collected at 14:02:09, a diamond sword made at 14:02:34: both reasons gone, the step ran at
     * 14:03:15 all the same, 70 off through the dark cave, three zombies and a skeleton, 20 -> 6 HP. The save's cave (w21_cave374), the
     * same queue, then the pile in hand and a diamond sword on him: the axe's step never starts.
     */
    private static boolean st2781(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(374, 3, -246), pile = new BlockPos(368, 0, -246), chest = new BlockPos(384, 69, -250), pC = new BlockPos(89, 51, 47);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2781Built = -1; s2781Go = -1; s2781Said = ""; s2781Near = 999; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); }
        if (s2781Go < 0) c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2781Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2781Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 75, -230))) m.discard();
        if (t[0] == s2781Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 57), new ItemStack(Items.COBBLED_DEEPSLATE, 20), new ItemStack(Items.COOKED_COD, 3), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 1)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.ChestLedger.book(c).put(chest, new com.claudemod.entity.life.ChestLedger.Entry("minecraft:overworld", new java.util.HashMap<>(java.util.Map.of(Items.STONE_AXE, 1, Items.STRING, 4)), level.getGameTime())); // (his chest up top, as the save has it: "my stone_axe is in my chest at 384, 69, -250")
            var lC = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}) lC.add(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(it)));
            BlockPos pB = new BlockPos(110, 37, 73); var lB = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET, Items.SHIELD, Items.FLINT_AND_STEEL}) lB.add(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, lB); com.claudemod.entity.life.DeathLog.died(c, nl, pC, lC); // (both Nether piles pending, as live: the trip plan's first stop is the pile beside him)
            s2781Pile.clear(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.SHIELD), new ItemStack(Items.BOW), new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.COBBLED_DEEPSLATE, 19)}) s2781Pile.add(agedItem(level, pile, x, 240)); com.claudemod.entity.life.DeathLog.died(c, level, pile, new java.util.ArrayList<>(s2781Pile)); // (its record as the save has it, the valuables in it: the trip plan's first stop)
            c.tasks.add(new Task.Wait(20 * 60, false)); // (busy till the stage asks the run: no step of his own before it)
            level.setDayTime(19000); return true; }
        if (t[0] < s2781Built + 30) return true;
        if (t[0] == s2781Built + 30) { s2781Go = t[0]; s2781Tap(); s2781Starts = 0; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.attempts.counters.remove("pileArm" + pile.asLong()); /* (the ask made before the stage's own, while he waited: not this run's) */ String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); c.tasks.add(new Task.Wait(200, false)); /* (his cover's wait, as live: in it 14:02:00-14:03:14 while both reasons went) */ s2781Said = "recover_drops -> " + r + "; queue " + c.skillQueue; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2781 {}", s2781Said); return true; }
        if (t[0] == s2781Go + 1) { s2781On = true; // both of its reasons gone while he waits, as live: the pile in hand (14:02:09) and a diamond sword made (14:02:34)
            for (var e : s2781Pile) if (e.isAlive()) { e.teleportTo(c.getX(), c.getY(), c.getZ()); e.setPickUpDelay(0); } // (picked up where he stands, as live: collected 2 off in his cover)
            c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.nextPlanTick = c.tickCount; return true; } // (the planner on from here, as live)
        s2781Near = Math.min(s2781Near, Math.sqrt(c.blockPosition().distSqr(chest)));
        if (t[0] - s2781Go < 20 * 120 && s2781Starts == 0) return true; // (live: 76 s in his cover before the step ran; here his work before it is what he finds to do)
        s2781On = false; var dn = com.claudemod.entity.life.DeathLog.of(c).stream().filter(d -> d.at.equals(pile)).findFirst().orElse(null);
        String said = s2781Said + String.format("; %.1f s on: at %s, nearest his chest %.1f (from %.1f), the axe's step started %d time(s), the pile at %s %s, queue %s, doing %s", (t[0] - s2781Go) / 20.0, c.blockPosition().toShortString(), s2781Near, Math.sqrt(me.distSqr(chest)), s2781Starts, pile.toShortString(), dn == null ? "off his book" : dn.status, c.skillQueue, c.currentTask);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.attempts.counters.remove("runNightWait"); TripStages.home(c, h, level);
        check(s2781Said.contains("out of my chest first") || s2781Said.contains("making a stone sword first"), "setup: no weapon step queued for the pile: " + said); // (his axe out of his chest as live, or since c680f24c's recovery.arm the stone sword made where he stands: either is the step whose reasons go)
        check(dn == null || !dn.pending(), "setup: his pile at 368, 0, -246 not collected: " + said);
        check(s2781Starts == 0, "the weapon step ran with both its reasons gone (the pile in hand, a diamond sword on him): live the stone axe 70 off through the dark cave at night (14:03:15): " + said);
        pass(stage, t, said);
        return true;
    }
    private static volatile int s2781Starts; private static volatile boolean s2781On, s2781Tapped;
    private static void s2781Tap() { if (s2781Tapped) return; s2781Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2781", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (s2781On && (m.startsWith("[Claude skill] obtain stone_axe ->") || m.startsWith("[Claude life] getting stone_axe from his chest") || m.startsWith("[Claude skill] craft stone_sword ->"))) s2781Starts++; if (s2782On && m.startsWith("[Claude skill] obtain stone_axe ->") && s2782Errand < 0) s2782Errand = s2782Now; if (s2782On && m.startsWith("[Claude decide] cover.leave (") && m.endsWith(" (Decide.choose)") && s2782Pick.isEmpty()) { s2782Line = m; String pk = m.substring(m.lastIndexOf(": ") + 2, m.length() - " (Decide.choose)".length()); if (!pk.equals("stay up")) { s2782Pick = pk; s2782Box = s2782Now; } } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static int s2781Built = -1, s2781Go = -1; private static double s2781Near = 999; private static String s2781Said = ""; private static final java.util.List<net.minecraft.world.entity.item.ItemEntity> s2781Pile = new java.util.ArrayList<>();

    /**
     * Stage 2782 (the same run, 14:03:09-14:03:23): in his cover in the save's cave at night, 20 HP, a diamond sword, one skeleton heard 12
     * off and not seen, a step queued (his stone axe out of his chest 70 off). cover.leave: "stay up ~300 s; out to them out (...the fight
     * with them, priced as that); fight ~148 s (Skeleton: kill in 3, ~10 HP of hits)": fight, "out to deal with it". What ran was the queued
     * step, the walk to his chest; the zombies came, 20 -> 6 HP. The save's cave (w21_cave374), his box, the skeleton, the step: once
     * cover.leave picks the fight, the fight runs (an Attack on the skeleton), the queued step behind it.
     */
    private static boolean st2782(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(374, 3, -246), chest = new BlockPos(384, 69, -250);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2782Built = -1; s2782T = -1; s2782Box = -1; s2782Errand = -1; s2782Attack = -1; s2782Pick = ""; s2782CL = null; s2782Line = null; if (s2782S != null) s2782S.discard(); s2782S = null; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); }
        if (s2782T < 0) c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2782Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2782Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 75, -230), m -> m != s2782S)) m.discard();
        if (t[0] == s2782Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c);
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.lastStep = null; c.attempts.clear(); c.pillarBlocks.clear(); c.work.forgetFight();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 56), new ItemStack(Items.COBBLED_DEEPSLATE, 28), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.ChestLedger.book(c).put(chest, new com.claudemod.entity.life.ChestLedger.Entry("minecraft:overworld", new java.util.HashMap<>(java.util.Map.of(Items.STONE_AXE, 1, Items.STRING, 4)), level.getGameTime()));
            level.setDayTime(19000); return true; }
        if (t[0] < s2782Built + 30) return true;
        if (s2782T < 0) { // walled in as walling himself in leaves him (2573's box), its wait on; the skeleton down the cave, heard, never seen; his step queued behind the box
            java.util.List<BlockPos> cells = new java.util.ArrayList<>(); for (int y = 0; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) cells.add(o.above(y).relative(d)); cells.add(o.above(2)); cells.removeIf(q -> !level.getBlockState(q).isAir()); // (the cave's own rock stays his walls, as live: 373, 3 and the -245 side)
            java.util.List<Task> box = new java.util.ArrayList<>(), down = new java.util.ArrayList<>(); for (BlockPos q : cells) box.add(new Task.Place(q, Items.COBBLESTONE)); var wait = new Task.Wait(1200, false); box.add(wait);
            for (int i = cells.size() - 1; i >= 0; i--) down.add(new Task.Break(cells.get(i))); down.add(new Task.Pickup(40)); box.addAll(down);
            for (BlockPos q : cells) { level.setBlock(q, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            BlockPos sk = null, heard = new BlockPos(362, 0, -246); for (BlockPos q : BlockPos.betweenClosed(heard.offset(-3, -3, -3), heard.offset(3, 3, 3))) if (level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && level.getBlockState(q.below()).isSolidRender(level, q.below()) && (sk == null || q.distSqr(heard) < sk.distSqr(heard))) sk = q.immutable(); // (12 off down the cave floor west, by where he ran at 14:03:28-31; live heard one about 363, -1, -239)
            if (sk == null) { check(false, "setup: no floor cell by 362, 0, -246 in the cave for the skeleton"); return true; }
            s2782S = net.minecraft.world.entity.EntityType.SKELETON.create(level); s2782S.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s2782S.moveTo(sk.getX() + 0.5, sk.getY(), sk.getZ() + 0.5, 0, 0); s2782S.setNoAi(true); s2782S.setPersistenceRequired(); level.addFreshEntity(s2782S);
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.dropCurrent = true;
            set(c, "digInAt", o.immutable()); set(c, "digInTick", c.tickCount); set(c, "digInRise", 0); set(c, "digInTasks", box); set(c, "shutTasks", box);
            for (var x : down) com.claudemod.entity.life.Gate.shelter(c, x); c.tasks.add(wait); c.tasks.addAll(down);
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("obtain", "stone_axe", 1)); // (his errand behind the box, as live: "my stone axe out of my chest")
            s2782CL = com.claudemod.entity.life.MindLog.lastAbout("[Claude decide] cover.leave"); s2782T = t[0]; s2782On = true; s2781Tap(); c.nextPlanTick = c.tickCount; return true; }
        s2782Now = t[0]; if (s2782S != null && s2782S.isAlive() && t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, s2782S);
        String cl = s2782Line;
        if (s2782Attack < 0 && s2782S != null && (c.currentTask instanceof Task.Attack a && a.target().equals(s2782S.getUUID()) || !s2782S.isAlive())) s2782Attack = t[0];
        if ((t[0] - s2782T) % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2782 {} s: health {}, at {}, doing {}, {} task(s), queue {}, skeleton {} off, alive {}, pick '{}'", (t[0] - s2782T) / 20, c.getHealth(), c.blockPosition().toShortString(), c.currentTask, c.tasks.size(), c.skillQueue, s2782S == null ? -1 : (int) s2782S.distanceTo(c), s2782S != null && s2782S.isAlive(), s2782Pick);
        if (c.isAlive() && s2782Errand < 0 && (s2782Box < 0 || t[0] - s2782Box < 20 * 25 && s2782S.isAlive()) && t[0] - s2782T < 20 * 90) return true;
        s2782On = false; boolean alive = c.isAlive(), skDead = s2782S != null && !s2782S.isAlive();
        String said = String.format("cover.leave picked '%s' %s; the fight on the skeleton %s; the queued step started %s; skeleton %s; health %.0f, at %s; last cover.leave: %s", s2782Pick, s2782Box < 0 ? "never" : (s2782Box - s2782T) / 20.0 + " s in", s2782Attack < 0 ? "never ran" : (s2782Attack - s2782T) / 20.0 + " s in", s2782Errand < 0 ? "not yet" : (s2782Errand - s2782T) / 20.0 + " s in", skDead ? "dead" : "alive", alive ? c.getHealth() : 0, c.blockPosition().toShortString(), cl == null ? "none" : cl.length() > 400 ? cl.substring(0, 400) : cl);
        if (s2782S != null) s2782S.discard(); s2782S = null; for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(1, 2, 1))) if (level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2); // (the next stage rebuilds the slice)
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; c.pillarBlocks.clear(); set(c, "digInAt", null); set(c, "digInTasks", null); set(c, "shutTasks", null); c.attempts.clear(); c.work.forgetFight(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000); if (alive) c.setHealth(20);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(alive, "dead: " + said);
        check(s2782Pick.equals("fight"), "setup: cover.leave never picked the fight with the skeleton (live: fight ~148 s against stay up ~300 s): " + said);
        check(s2782Errand < 0 || s2782Attack >= 0 && s2782Attack <= s2782Errand, "cover.leave picked the fight and the queued step ran instead, the skeleton let be (live 14:03:15, the walk 70 off through the dark cave): " + said);
        check(s2782Attack >= 0, "cover.leave picked the fight and no fight ran: " + said);
        pass(stage, t, said);
        return true;
    }
    private static void set(ClaudeEntity c, String f, Object v) { try { var fl = c.work.getClass().getDeclaredField(f); fl.setAccessible(true); fl.set(c.work, v); } catch (Exception e) { check(false, "setup: WorkGoal." + f + " not set (" + e + ")"); } }
    private static volatile int s2782Errand = -1, s2782T = -1, s2782Now; private static volatile boolean s2782On; private static int s2782Built = -1, s2782Attack = -1; private static volatile int s2782Box = -1; private static volatile String s2782Pick = "", s2782CL, s2782Line; private static net.minecraft.world.entity.monster.Skeleton s2782S;

    /**
     * Stage 2783 (rehearsal s1-8548809a-1 on 8548809a, 15:19:34-15:19:40, wip/reh-s1-8548809a-1.log): in the save's cave at night, 12 HP,
     * a diamond sword just made, "waiting: 3 mob(s) still standing over my things at 368, 0, -246"; the run kit's gear_up asked iron for a
     * shield and strip_mine took ClaudeLife.oreInView: "3 of it in his sight within 12 (the nearest at 361, -1, -249): mined where it is,
     * no trip, no kit", the ore 7 off them. A zombie on him, a skeleton's arrows, 12 -> 9 -> 6. The walk priced by its distance alone, the
     * third of the day (the cleanup walk, the stale axe errand). The save's cave (w21_cave374), him where he stood, the mobs by the ore, 12 HP,
     * strip_mine iron_ore: the ore in view is priced with what stands by it (Decide.walkRisk), never "mined where it is" into them at 12 HP.
     */
    private static boolean st2783(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(370, 2, -246), ore = new BlockPos(361, -1, -249);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2783Built = -1; s2783Go = -1; s2783Said = ""; s2783Near = 999; s2783Pick = ""; for (var m : s2783M) if (m != null) m.discard(); s2783M.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2783Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2783Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 75, -230), m -> !s2783M.contains(m))) m.discard();
        if (t[0] == s2783Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.lastStep = null; c.attempts.clear(); c.work.forgetFight();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 5)}) c.getInventory().add(x);
            c.setHealth(12); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.playerGoal = "beat the ender dragon"; level.setDayTime(18212); return true; }
        if (t[0] < s2783Built + 30) return true;
        if (s2783Go < 0) { // the three over his pile as live (two zombies, a skeleton), on the cave floor by the ore, standing; known to him (seen or heard)
            Object[][] ms = {{net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(363, 0, -246)}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(362, 0, -245)}, {net.minecraft.world.entity.EntityType.SKELETON, new BlockPos(360, 0, -247)}};
            for (Object[] o : ms) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) o[0]).create(level); BlockPos at = (BlockPos) o[1]; if (m instanceof net.minecraft.world.entity.monster.Skeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); s2783M.add(m); com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); s2783Go = t[0]; s2783On = true; s2783Tap();
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "strip_mine", "iron_ore", 1); s2783Said = "strip_mine iron_ore -> " + r + "; queue " + c.skillQueue; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2783 {}", s2783Said); return true; }
        if (t[0] % 20 == 0) for (var m : s2783M) if (m.isAlive()) com.claudemod.entity.life.Perception.noteHeardTest(c, m);
        s2783Near = Math.min(s2783Near, Math.sqrt(c.blockPosition().distSqr(ore)));
        if (t[0] - s2783Go < 20 * 15) return true;
        s2783On = false; boolean alive = c.isAlive();
        String said = s2783Said + String.format("; 15 s on: at %s, health %.0f, nearest the ore %.1f (from %.1f); ore.in_view: %s", c.blockPosition().toShortString(), alive ? c.getHealth() : 0, s2783Near, Math.sqrt(me.distSqr(ore)), s2783Pick.isEmpty() ? "never asked" : s2783Pick);
        for (var m : s2783M) m.discard(); s2783M.clear();
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000); if (alive) c.setHealth(20);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(alive, "dead: " + said);
        check(!s2783Said.startsWith("strip_mine iron_ore -> the iron ore's right here in sight"), "at 12 HP in the dark cave at night, the ore 7 off the three mobs over his pile \"mined where it is\", the walk priced by its distance alone (live 15:19:34, 12 -> 6): " + said);
        check(s2783Near > 4, "walked to the ore by the mobs at 12 HP: " + said);
        pass(stage, t, said);
        return true;
    }
    private static volatile boolean s2783On, s2783Tapped; private static volatile String s2783Pick = "";
    private static void s2783Tap() { if (s2783Tapped) return; s2783Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2783", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (s2783On && m.startsWith("[Claude decide] ore.in_view") && s2783Pick.isEmpty()) s2783Pick = m.length() > 600 ? m.substring(0, 600) : m; } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static int s2783Built = -1, s2783Go = -1; private static double s2783Near = 999; private static String s2783Said = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2783M = new java.util.ArrayList<>();

    /**
     * Stage 2784 (Day to Day 12-20, the walk-danger family on the run's own path: s1-71d160c0-1's stone axe 70 off through the dark cave,
     * s1-8548809a-1's iron 7 off three mobs, both at low HP at night): a roofed corridor in the dark at night, 12 HP, two zombies and a
     * skeleton standing by the near target 10 east, the same target 14 west with nothing by it. Each chooser on the run's path, priced by
     * Decide.walkRisk, takes the far safe one or what needs no walk: collect's block (the iron), pileArm's weapon (his axe in the chest by
     * them, or a stone sword made here), fromMyChests (bread in a chest by them and in one by nothing).
     */
    private static boolean st2784(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61000, 90, 61000), east = o.offset(10, 0, 0), west = o.offset(-14, 0, 0);
        if (t[0] == 1 || t[0] % 20 == 0) for (BlockPos q : new BlockPos[] {o, east, west, o.offset(16, 0, 0), o.offset(-20, 0, 0)}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q); // (every chunk of the corridor loaded with its entities: the mobs 10-13 east were never in the world past one ticket at o)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2784Said = ""; for (var m : s2784M) if (m != null) m.discard(); s2784M.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] > 1 && t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(40), m -> !s2784M.contains(m))) m.discard();
        if (t[0] == 10) { // the corridor: stone round a 1-wide, 2-high way 40 long, roofed, no light
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -2), o.offset(16, 3, 2))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-18, 0, 0), o.offset(14, 1, 0))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {east.offset(0, 1, 1), west.offset(0, 1, 1)}) level.setBlock(q, net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState(), 2 | 16); // (in the wall at eye height, its face on the way: in his sight) for (BlockPos q : new BlockPos[] {east.offset(0, 0, -2), west.offset(0, 0, -2), east.offset(1, 0, -2)}) level.setBlock(q, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 2 | 16); // (his chests behind the wall, out of his sight: as he left them, on his ledger; a chest in his sight he'd look at again)
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); level.setDayTime(18212);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 30), new ItemStack(Items.SPRUCE_PLANKS, 4), new ItemStack(Items.COOKED_COD, 2)}) c.getInventory().add(x);
            c.setHealth(12); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.playerGoal = ""; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear();
            for (BlockPos ch : new BlockPos[] {east.offset(0, 0, -2), west.offset(0, 0, -2)}) com.claudemod.entity.life.ChestLedger.book(c).put(ch, new com.claudemod.entity.life.ChestLedger.Entry("minecraft:overworld", new java.util.HashMap<>(java.util.Map.of(Items.BREAD, 8)), level.getGameTime())); // (his chests in the walls by each, on his ledger)
            com.claudemod.entity.life.ChestLedger.book(c).put(east.offset(1, 0, -2), new com.claudemod.entity.life.ChestLedger.Entry("minecraft:overworld", new java.util.HashMap<>(java.util.Map.of(Items.STONE_AXE, 1)), level.getGameTime())); // (his axe only in the one by them)
            return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) {
            Object[][] ms = {{net.minecraft.world.entity.EntityType.ZOMBIE, east.offset(1, 0, 0)}, {net.minecraft.world.entity.EntityType.ZOMBIE, east.offset(2, 0, 0)}, {net.minecraft.world.entity.EntityType.SKELETON, east.offset(3, 0, 0)}};
            for (Object[] m0 : ms) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) m0[0]).create(level); BlockPos at = (BlockPos) m0[1]; if (m instanceof net.minecraft.world.entity.monster.Skeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setNoAi(true); m.setPersistenceRequired(); if (!level.addFreshEntity(m)) check(false, "setup: the " + m.getType().getDescription().getString() + " at " + at.toShortString() + " never came into the world"); s2784M.add(m); com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
            return true; }
        if (t[0] == 40) {
            StringBuilder sb = new StringBuilder(); String collectFirst = "none", armSaid = "?", chestSaid = "?"; Runnable heard = () -> { for (var m : s2784M) com.claudemod.entity.life.Perception.noteHeardTest(c, m); }; // (known to him as each chooser asks: heard just now, as live)
            // collect's block: the iron 10 east by them or 14 west by nothing
            heard.run();
            c.tasks.clear(); c.skillQueue.clear(); String r1 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "collect", "raw_iron", 1);
            for (Task x : c.tasks) if (x instanceof Task.Break b) { collectFirst = b.pos().equals(east.offset(0, 1, 1)) ? "east (by them)" : b.pos().equals(west.offset(0, 1, 1)) ? "west (by nothing)" : b.pos().toShortString(); break; }
            sb.append("known " + com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(32)).size() + " of " + s2784M.size() + " (alive " + s2784M.stream().filter(net.minecraft.world.entity.Entity::isAlive).count() + ", at " + s2784M.get(0).blockPosition().toShortString() + "); ");
            sb.append("collect raw_iron -> ").append(r1).append(": first ").append(collectFirst);
            // pileArm: his axe in the chest by them, or a stone sword made here
            heard.run();
            c.tasks.clear(); c.skillQueue.clear();
            try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("pileArm", ClaudeEntity.class, ServerLevel.class, BlockPos.class, com.claudemod.entity.life.Skills.Step.class, int.class); m.setAccessible(true); armSaid = String.valueOf(m.invoke(null, c, level, west.offset(-2, 0, 0), new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1), 0)); } catch (Exception e) { armSaid = "threw " + e; }
            sb.append("; pileArm -> ").append(armSaid);
            // fromMyChests: bread in the chest by them (10 off) and in the one by nothing (14 off)
            heard.run();
            c.tasks.clear(); c.skillQueue.clear();
            try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("fromMyChests", ClaudeEntity.class, ServerLevel.class, java.util.function.Predicate.class, com.claudemod.entity.life.Skills.Step.class); m.setAccessible(true); java.util.function.Predicate<ItemStack> wantB = x -> x.is(Items.BREAD); chestSaid = String.valueOf(m.invoke(null, c, level, wantB, new com.claudemod.entity.life.Skills.Step("obtain", "bread", 8))); } catch (Exception e) { chestSaid = "threw " + e; }
            sb.append("; fromMyChests -> ").append(chestSaid); for (BlockPos ch : new BlockPos[] {east.offset(0, 0, -2), west.offset(0, 0, -2)}) { double d = Math.sqrt(ch.distSqr(c.blockPosition())); var r = com.claudemod.entity.life.Decide.walkRisk(c, level, c.blockPosition(), ch, 2 * d / 5.6, 3, c.getHealth()); sb.append(String.format(" [%s: %.0f off, risk ~%.0f s: %s]", ch.toShortString(), d, r.s(), r.said())); }
            s2784Said = sb.toString(); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2784 {}", s2784Said);
            String eastC = east.offset(0, 0, -2).toShortString(), westC = west.offset(0, 0, -2).toShortString();
            for (var m : s2784M) m.discard(); s2784M.clear(); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.setHealth(20); level.setDayTime(6000);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -2, -2), o.offset(16, 3, 2))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.DeathLog.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); TripStages.home(c, h, level);
            check(!collectFirst.equals("none"), "setup: collect queued no break of the iron: " + s2784Said);
            check(!collectFirst.startsWith("east"), "collect's block: the iron 10 off by the two zombies and the skeleton at 12 HP in the dark at night, over the same 14 off by nothing (the nearest, the walk priced by its distance alone): " + s2784Said);
            check(!armSaid.contains("out of my chest first"), "pileArm's weapon: his axe from the chest by them at 12 HP in the dark, over a stone sword made where he stands (s1-71d160c0-1 14:01:59: the chest 70 off through the dark cave): " + s2784Said);
            check(chestSaid.contains(westC) || !chestSaid.contains(eastC), "fromMyChests: the bread in the chest by them over the same 4 further on by nothing: " + s2784Said);
            pass(stage, t, s2784Said); return true; }
        return true;
    }
    private static String s2784Said = ""; private static final java.util.List<net.minecraft.world.entity.Mob> s2784M = new java.util.ArrayList<>();

    /**
     * Stage 2785 (rehearsal s1-9d0a716c-1 on 9d0a716c, 17:04:52, wip/reh-s1-9d0a716c-1.log): portal.base priced "go by #7 ~6560 s", ~1087 s
     * each way from his house by his trail (251 s in s1-8548809a-1, 365 s in s1-71d160c0-1, the same save). The save's trail (4000 cells,
     * the last walked kept), the house-to-#7 leg on it; then the cells this run walked before 17:04:52 (the trace, w21_walk_9d0a: 626 new
     * cells, the start cave, the flight east, the strip-mine 136 off his house) into it as his steps put them; the same leg again.
     */
    private static boolean st2785(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        if (t[0] < 10) return true;
        if (t[0] == 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); return true; }
        if (t[0] < 20) return true;
        String said; double s0 = -1, s1 = -1; int before = 0, after = 0;
        try {
            var house = c.house; com.claudemod.entity.life.PortalMap.Portal far = null; for (var p : com.claudemod.entity.life.PortalMap.net(c).portals) if (p.id == 7) far = p;
            if (house == null || far == null || far.at == null) { check(false, "setup: no house or no portal #7 from the save (house " + house + ", #7 " + far + ")"); return true; }
            BlockPos home = house.outside(), to = far.at;
            var sd = com.claudemod.entity.life.TripPlan.class.getDeclaredMethod("sameDim", ClaudeEntity.class, String.class, BlockPos.class, BlockPos.class); sd.setAccessible(true);
            var f = com.claudemod.entity.nav.Route.class.getDeclaredField("trail"); f.setAccessible(true); @SuppressWarnings("unchecked") var all = (java.util.Map<java.util.UUID, java.util.LinkedHashMap<BlockPos, Integer>>) f.get(null);
            var m = all.get(c.getUUID()); before = m == null ? 0 : m.size();
            var l0 = (com.claudemod.entity.life.TripPlan.Leg) sd.invoke(null, c, com.claudemod.entity.life.PortalMap.OW, home, to); s0 = l0.s();
            int tick = c.tickCount; java.util.List<BlockPos> walk = new java.util.ArrayList<>();
            try (var in = RehStages.class.getResourceAsStream("/claude_testterrain/w21_walk_9d0a.txt"); var r = new java.io.BufferedReader(new java.io.InputStreamReader(in))) { for (String ln; (ln = r.readLine()) != null; ) { String[] a = ln.trim().split(" "); if (a.length == 3) walk.add(new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]))); } }
            if (m == null) { check(false, "setup: no trail from the save"); return true; }
            for (BlockPos q : walk) m.put(q, ++tick); after = m.size();
            var l1 = (com.claudemod.entity.life.TripPlan.Leg) sd.invoke(null, c, com.claudemod.entity.life.PortalMap.OW, home, to); s1 = l1.s();
            said = String.format("house %s to #7 at %s: on the save's trail (%d cells) ~%.0f s (%s); after this run's %d walked cells (%d on his trail) ~%.0f s (%s)", home.toShortString(), to.toShortString(), before, s0, l0.how(), walk.size(), after, s1, l1.how());
        } catch (Exception e) { said = "threw " + e; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2785 {}", said);
        com.claudemod.entity.nav.Route.forgetTrail(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(s0 > 0 && s1 > 0, "setup: no leg priced: " + said);
        check(s1 <= s0 * 1.5, "his house-to-#7 walk priced " + (s0 > 0 ? String.format("%.1f", s1 / s0) : "?") + "x after a wander elsewhere (live 17:04:52: ~1087 s a way against 251-365 s in the runs before): " + said);
        pass(stage, t, said); return true;
    }

    /**
     * Stage 2786 (rehearsal s1-9d0a716c-1 on 9d0a716c, 17:13:18-27, death 116, wip/reh-s1-9d0a716c-1.log): in the Nether at 85, 35, 52 on his
     * way to pile B (~84 s on its clock), health 20, food 9, no meals but rotten flesh, a golden chestplate (armor 5), a diamond sword and a
     * shield. A hoglin 9 off came at him: fight.pile "run on ~264 s (~4.4 HP to expect on the way over 10 s)" over "fight ~3063 s (~6 s of it:
     * his pile's clock runs out in it)"; running on, no swing, three rotten flesh eaten in its reach; 20 -> 12 -> 9 -> 4 -> 0 in 6 s. The save's
     * Nether (w21_pileb), the same: alive, and B in hand or its loss priced as it is.
     */
    private static boolean st2786(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(85, 35, 52), pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2786Built = -1; s2786Go = -1; s2786Said = ""; s2786Low = 20; s2786Hog = null; s2786Swings = 0; s2786Eats = 0; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2786Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2786Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101), m -> m != s2786Hog)) m.discard();
        if (t[0] == s2786Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.ROTTEN_FLESH, 16), new ItemStack(Items.BOW), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.TORCH, 5)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(9); c.getFoodData().setSaturation(0); c.playerGoal = "beat the ender dragon";
            var mine = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 84 * 20; dl.get(dl.size() - 1).what = "diamond_sword, shield, diamond_helmet, diamond_leggings, diamond_chestplate, diamond_boots";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.SHIELD, Items.DIAMOND_HELMET, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_BOOTS}) mine.add(agedItem(nl, pB, new ItemStack(it), 84));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 295 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW}) mine.add(agedItem(nl, pC, new ItemStack(it), 295)); com.claudemod.director.ClaudeLife.ownAgain(c, mine);
            c.tasks.add(new Task.Wait(20 * 60, false)); // (busy till the stage asks the run, as live mid-way on it: no pickup of C's own first)
            return true; }
        if (t[0] < s2786Built + 30) return true;
        if (s2786Go < 0) { // the hoglin where live heard it (about 81, 40, 46), on the ground there, after him; the run to B asked
            BlockPos hp = null, near = new BlockPos(81, 39, 45); for (BlockPos q : BlockPos.betweenClosed(near.offset(-3, -4, -3), near.offset(3, 3, 3))) if (nl.getBlockState(q).isAir() && nl.getBlockState(q.above()).isAir() && nl.getBlockState(q.below()).isSolidRender(nl, q.below()) && (hp == null || q.distSqr(near) < hp.distSqr(near))) hp = q.immutable();
            if (hp == null) { check(false, "setup: no ground for the hoglin by 81, 39, 45"); return true; }
            var hog = net.minecraft.world.entity.EntityType.HOGLIN.create(nl); hog.moveTo(hp.getX() + 0.5, hp.getY(), hp.getZ() + 0.5, 0, 0); hog.setImmuneToZombification(true); hog.setPersistenceRequired(); if (!nl.addFreshEntity(hog)) { check(false, "setup: the hoglin never came into the world"); return true; } s2786Hog = hog;
            s2786Go = t[0]; s2786C = c; s2786On = true; s2786Tap(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2786Said = "recover_drops -> " + r + "; the hoglin at " + hp.toShortString(); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2786 {}", s2786Said); return true; }
        if (s2786Hog != null && s2786Hog.isAlive()) { s2786Hog.setTarget(c); if (t[0] % 20 == 0) com.claudemod.entity.life.Perception.noteHeardTest(c, s2786Hog); }
        if (c.isAlive()) s2786Low = Math.min(s2786Low, c.getHealth());
        boolean bIn = com.claudemod.entity.life.DeathLog.of(c).stream().noneMatch(d -> d.at.equals(pB) && d.pending());
        if (c.isAlive() && t[0] - s2786Go < 20 * 100 && !(bIn && (s2786Hog == null || !s2786Hog.isAlive()))) return true; // (B's 84 s and a margin)
        s2786On = false; boolean alive = c.isAlive(), hogDead = s2786Hog != null && !s2786Hog.isAlive(); var dB = com.claudemod.entity.life.DeathLog.of(c).stream().filter(d -> d.at.equals(pB)).findFirst().orElse(null);
        String said = s2786Said + String.format("; %.1f s on: %s, lowest %.0f HP, the hoglin %s, %d swing(s) at it, %d meal(s) eaten in its reach; B %s; last fight.pile: %s", (t[0] - s2786Go) / 20.0, alive ? "alive at " + c.getHealth() : "dead", s2786Low, hogDead ? "dead" : "alive", s2786Swings, s2786Eats, dB == null ? "off his book" : dB.status, s2786Pick.isEmpty() ? "never asked" : s2786Pick);
        if (s2786Hog != null) s2786Hog.discard(); s2786Hog = null;
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; if (!alive) { /* (the next stage's own reset) */ } else c.setHealth(20); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(alive, "dead to the hoglin on the run to B (live 17:13:27: run on, no swing, rotten flesh in its reach): " + said);
        check(s2786Eats == 0, "a meal begun with the hoglin in reach before it's down: " + said);
        check(bIn, "B not in hand on its 84 s (the hoglin met on the way): " + said);
        pass(stage, t, said); return true;
    }
    private static volatile boolean s2786On, s2786Tapped; private static volatile int s2786Swings, s2786Eats; private static volatile String s2786Pick = "";
    private static void s2786Tap() { if (s2786Tapped) return; s2786Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2786", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2786On) return; String m = e.getMessage().getFormattedMessage();
            if (m.startsWith("[Claude decide] fight.pile")) s2786Pick = m.length() > 500 ? m.substring(0, 500) : m;
            if (m.startsWith("[Claude eat] ate") && s2786Hog != null && s2786Hog.isAlive() && s2786Hog.distanceTo(s2786C) < 6) s2786Eats++;
            if (m.startsWith("[Claude piglin] he hurt a Hoglin") || m.startsWith("[Claude fight] killed the Hoglin") || m.contains("he hurt a Hoglin")) s2786Swings++; } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static int s2786Built = -1, s2786Go = -1; private static float s2786Low = 20; private static String s2786Said = ""; private static net.minecraft.world.entity.monster.hoglin.Hoglin s2786Hog; private static ClaudeEntity s2786C;

    /**
     * Stage 2787 (rehearsal s1-9d0a716c-1 on 9d0a716c, 16:55:01): in the save's cave at night, 2 meals, food 20, his piles up in the Nether.
     * recovery.run_food: "food first out (nothing to get it from now); on as he is ~1801 s (... then ~45 food points got in the Nether)" while
     * kit.food priced "fish with a rod ~1204 s (~232 s of it waiting for first light)": the night took the option away instead of pricing its
     * wait. He ate both meals healing and went in with none; a hoglin killed him with no regen at 17:13:27 (stage 2786). The same cave and
     * night: food first is priced (the kit's own pick with its wait), never out as nothing to get it from.
     */
    private static boolean st2787(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(370, 2, -246), pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2787Built = -1; s2787Line = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2787Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2787Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 75, -230))) m.discard();
        if (t[0] == s2787Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 58), new ItemStack(Items.COBBLED_DEEPSLATE, 35), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FURNACE)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.playerGoal = "beat the ender dragon"; level.setDayTime(18300);
            var l = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}) l.add(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, l);
            var lB = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.DIAMOND_LEGGINGS, Items.SHIELD}) lB.add(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, lB);
            return true; }
        if (t[0] < s2787Built + 30) return true;
        if (t[0] == s2787Built + 30) { s2787On = true; s2787Tap(); String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2787Said = "recover_drops -> " + r; return true; }
        if (s2787Line.isEmpty() && t[0] - s2787Built < 30 + 20 * 10) return true;
        s2787On = false; String said = s2787Said + "; run_food: " + (s2787Line.isEmpty() ? "never asked" : s2787Line);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(!s2787Line.isEmpty(), "setup: recovery.run_food never asked: " + said);
        check(!s2787Line.contains("food first out (nothing to get it from now)"), "at night the run's food first out as nothing to get it from, the kit's fish priced with its wait all the while (live 16:55:01; in with 0 meals, dead at 17:13:27): " + said);
        pass(stage, t, said); return true;
    }
    private static volatile boolean s2787On, s2787Tapped; private static volatile String s2787Line = ""; private static String s2787Said = ""; private static int s2787Built = -1;
    private static void s2787Tap() { if (s2787Tapped) return; s2787Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2787", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { String m = e.getMessage().getFormattedMessage(); if (s2787On && m.startsWith("[Claude decide] recovery.run_food") && s2787Line.isEmpty()) s2787Line = m.length() > 900 ? m.substring(0, 900) : m; } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }

    /**
     * Stage 2788 (rehearsal s1-5ae78053-1 on 5ae78053, 18:02:07, wip/reh-s1-5ae78053-1.log): at 87, 35, 54 in the Nether, pile B on 66 s
     * (leg 43 s [26-74]), pile C on 252 s (leg 16 s), both in a crimson forest, C's diamond set fallen below its ledge. "his way to B turned:
     * C, B beats it by 408 s", B at 42% in that order, and lost; pickupSkip read B at -50 s to spare while the plan read +23 s. The save's
     * Nether (w21_pileb), the same: B first, B in hand, then C; pickupSkip and his plan read B's spare alike.
     */
    private static boolean st2788(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(87, 35, 54), pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2788Built = -1; s2788Go = -1; s2788Said = ""; s2788First = ""; s2788BAt = -1; s2788CAt = -1; s2788Plan = ""; s2788Skip = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2788Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2788Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) m.discard();
        if (t[0] == s2788Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(85, 34, 52), new BlockPos(89, 34, 55))) if (nl.getBlockState(q).isAir() || !nl.getFluidState(q).isEmpty()) nl.setBlock(q, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 2); // (his bridge where live stood on it at 87, 35, 54; the save has the lava under it)
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 82), new ItemStack(Items.COBBLED_DEEPSLATE, 58), new ItemStack(Items.COOKED_SALMON, 2), new ItemStack(Items.TORCH, 5)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            var mine = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); var dB = dl.get(dl.size() - 1); dB.loadedTicks = 6000 - 52 * 20; dB.biome = "crimson_forest"; // (52 s: his legs here read 37 s [22-63] to B where live's read 48 s [29-81] by his own roads; 52 s on it is live's 72% for B first)
            dB.what = "arrow 32, bow, bucket, coal 11, crimson_stem 38, diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_sword, fishing_rod, flint 4, flint_and_steel, gold_ingot, golden_boots, netherrack 67, obsidian, quartz 19, shield, torch 17";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.DIAMOND_BOOTS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET, Items.DIAMOND_LEGGINGS, Items.SHIELD, Items.FLINT_AND_STEEL, Items.GOLD_INGOT, Items.GOLDEN_BOOTS, Items.BOW, Items.FISHING_ROD}) mine.add(agedItem(nl, pB, new ItemStack(it), 52));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); var dC = dl.get(dl.size() - 1); dC.loadedTicks = 6000 - 252 * 20; dC.biome = "crimson_forest";
            dC.what = "bow, cobblestone 7, cooked_cod 2, diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_pickaxe, furnace, stone_pickaxe 2, stone_sword";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW}) mine.add(agedItem(nl, pC, new ItemStack(it), 252));
            Object[][] fell = {{Items.DIAMOND_LEGGINGS, new BlockPos(79, 41, 42)}, {Items.DIAMOND_BOOTS, new BlockPos(86, 33, 45)}, {Items.DIAMOND_HELMET, new BlockPos(84, 36, 42)}, {Items.DIAMOND_CHESTPLATE, new BlockPos(83, 35, 44)}}; // (C's set where live saw it, fallen below its ledge)
            for (Object[] f : fell) mine.add(agedItem(nl, (BlockPos) f[1], new ItemStack((net.minecraft.world.item.Item) f[0]), 252));
            com.claudemod.director.ClaudeLife.ownAgain(c, mine);
            c.tasks.add(new Task.Wait(20 * 60, false)); return true; }
        if (t[0] < s2788Built + 30) return true;
        if (s2788Go < 0) { s2788Go = t[0]; s2788On = true; s2788Tap(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2788Said = "recover_drops -> " + r; com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2788 {}", s2788Said); return true; }
        com.claudemod.entity.life.DeathLog.Death dB = com.claudemod.entity.life.DeathLog.of(c).stream().filter(d -> d.at.equals(pB)).findFirst().orElse(null), dC = com.claudemod.entity.life.DeathLog.of(c).stream().filter(d -> d.at.equals(pC)).findFirst().orElse(null);
        if (s2788BAt < 0 && dB != null && !dB.pending()) s2788BAt = t[0]; if (s2788CAt < 0 && dC != null && !dC.pending()) s2788CAt = t[0];
        if (s2788First.isEmpty()) { BlockPos aim = com.claudemod.entity.life.TripPlan.aimedAt(c, "the_nether"); if (aim != null) s2788First = aim.equals(pB) ? "B" : aim.equals(pC) ? "C" : aim.toShortString(); }
        if (c.isAlive() && t[0] - s2788Go < 20 * 120 && (s2788BAt < 0 || s2788CAt < 0)) return true;
        s2788On = false; boolean alive = c.isAlive(); int sets = 0; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) { var st = c.getItemBySlot(sl); if (st.is(Items.DIAMOND_BOOTS) || st.is(Items.DIAMOND_LEGGINGS) || st.is(Items.DIAMOND_CHESTPLATE) || st.is(Items.DIAMOND_HELMET)) sets++; } sets += c.getInventory().countItem(Items.DIAMOND_BOOTS) + c.getInventory().countItem(Items.DIAMOND_LEGGINGS) + c.getInventory().countItem(Items.DIAMOND_CHESTPLATE) + c.getInventory().countItem(Items.DIAMOND_HELMET); int picks = c.getInventory().countItem(Items.DIAMOND_PICKAXE), bows = c.getInventory().countItem(Items.BOW);
        String said = s2788Said + String.format("; %d diamond armor piece(s) on him, %d diamond pick(s), %d bow(s)", sets, picks, bows) + String.format("; first aimed %s; B %s, C %s; the plan: %s; pickupSkip: %s", s2788First, dB == null ? "?" : dB.status + (s2788BAt < 0 ? "" : " at " + (s2788BAt - s2788Go) / 20.0 + " s"), dC == null ? "?" : dC.status + (s2788CAt < 0 ? "" : " at " + (s2788CAt - s2788Go) / 20.0 + " s"), s2788Plan.isEmpty() ? "none logged" : s2788Plan, s2788Skip.isEmpty() ? "none" : s2788Skip);
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); if (alive) c.setHealth(20);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level);
        check(alive, "dead: " + said);
        check(s2788First.equals("B"), "C first with B on 66 s at 43 s and C on 252 s at 16 s (live 18:02:07, \"C, B beats it by 408 s\", B lost): " + said);
        check(dB != null && !dB.pending() && dB.status.startsWith("collected"), "B not in hand: " + said);
        check(picks >= 1 && sets >= 8, "after B, C's pick and its spare diamond set not taken with 252 s on C's clock (a spare set is worth its taking when it's cheap): " + said);
        check(s2788Skip.isEmpty() || !s2788Skip.contains("110, 37, 73 runs out first (-"), "pickupSkip read B as already out while his plan made it (live: -50 s against +23 s): " + said);
        pass(stage, t, said); return true;
    }
    private static volatile boolean s2788On, s2788Tapped; private static volatile String s2788Plan = "", s2788Skip = ""; private static String s2788Said = "", s2788First = ""; private static int s2788Built = -1, s2788Go = -1, s2788BAt = -1, s2788CAt = -1;
    private static void s2788Tap() { if (s2788Tapped) return; s2788Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2788", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2788On) return; String m = e.getMessage().getFormattedMessage();
            if (s2788Plan.isEmpty() && (m.startsWith("[Claude trip] plan from") || m.startsWith("[Claude trip] his way to") || m.startsWith("[Claude trip] re-aimed"))) s2788Plan = m.length() > 1600 ? m.substring(0, 1600) : m;
            if (s2788Skip.isEmpty() && m.startsWith("[Claude pickup] not going for") && m.contains("runs out first")) s2788Skip = m.length() > 300 ? m.substring(0, 300) : m; } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }

    /**
     * Stage 2793 (rehearsal s1-5ae78053-1, 18:02:07; was 2789, clashed with Loops): the trip's order on live's own numbers, priced as TripPlan prices an order (price):
     * from 87, 35, 54, B (110, 37, 73) 66 s on its clock, C (89, 51, 47) 252 s, both crimson forest; legs as live's two tables read them
     * (to B 48 s [29-81], to C 16 s [9-27], B to C 68 s [41-116], C to B 43 s [26-74]); their records as the save has them; the spare set's
     * banking ~370 s from either. Live: "C, B beats it by 408 s", B lost, C's diamond set a second copy of B's counted in full. Its price reproduced (C, B by ~408 s); which order the run should take waits on the user's bar.
     */
    private static boolean st2793(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] < 10) return true;
        String said, stakes = "?"; double gBC = Double.NaN, gCB = Double.NaN;
        try {
            var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47), me = new BlockPos(87, 35, 54);
            loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); // (his chests on his books as the save has them: Storage is inventory)
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.FLINT, 2), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.FURNACE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COOKED_COD, 3)}) c.getInventory().add(x); // (his kit at 18:02, as the log has it)
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); var dB = dl.get(dl.size() - 1); dB.biome = "crimson_forest";
            dB.what = "arrow 32, bow, bucket, coal 11, crimson_fungus 3, crimson_roots 8, crimson_stem 38, diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_sword, fishing_rod, flint 4, flint_and_steel, gold_ingot, gold_nugget 37, golden_boots, magma_block 2, nether_wart_block 8, netherrack 67, obsidian, quartz 19, shield, shroomlight 3, spruce_stairs 67, stick 2, torch 17, twisting_vines 2, warped_fungus, warped_nylium, warped_roots, weeping_vines 2, wooden_axe, wooden_pickaxe";
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); var dC = dl.get(dl.size() - 1); dC.biome = "crimson_forest";
            dC.what = "arrow 32, bow, charcoal 2, cobblestone 7, cooked_cod 2, crafting_table, crimson_roots, diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_pickaxe, fishing_rod, flint_and_steel, furnace, gunpowder, netherrack 127, phantom_membrane 3, pufferfish 9, quartz 2, rotten_flesh 79, salmon, sand, snowball 31, spruce_log 29, spruce_planks, stick 2, stone_axe, stone_pickaxe 2, stone_sword, string 7, torch 16, water_bucket, white_dye";
            Class<?> tp = com.claudemod.entity.life.TripPlan.class;
            var sB = new com.claudemod.entity.life.TripPlan.Stop("B", "the_nether", pB, com.claudemod.entity.life.DeathLog.worthS(dB.what), 66 * 20, true, 4, dB);
            var sC = new com.claudemod.entity.life.TripPlan.Stop("C", "the_nether", pC, com.claudemod.entity.life.DeathLog.worthS(dC.what), 252 * 20, true, 4, dC);
            java.util.List<com.claudemod.entity.life.TripPlan.Stop> stops = java.util.List.of(sB, sC);
            java.util.function.Function<double[], com.claudemod.entity.life.TripPlan.Leg> leg = v -> new com.claudemod.entity.life.TripPlan.Leg(v[0], v[1], v[2], 0, v[0], 0, "live's", java.util.List.of(new com.claudemod.entity.life.TripPlan.Point("the_nether", me, 0)));
            com.claudemod.entity.life.TripPlan.Leg[][] legs = new com.claudemod.entity.life.TripPlan.Leg[3][2];
            legs[2][0] = leg.apply(new double[] {48, 29, 81}); legs[2][1] = leg.apply(new double[] {16, 9, 27}); legs[0][1] = leg.apply(new double[] {68, 41, 116}); legs[1][0] = leg.apply(new double[] {43, 26, 74});
            var bank = new com.claudemod.entity.life.Decide.Option[] {com.claudemod.entity.life.Decide.Option.of("carry it", 370, ""), com.claudemod.entity.life.Decide.Option.of("carry it", 370, "")};
            var rf = tp.getDeclaredField("RISK"); rf.setAccessible(true); @SuppressWarnings("unchecked") var risk = (java.util.Map<Object, double[]>) rf.get(null); risk.clear(); var prk = tp.getDeclaredMethod("piglinRisk", ClaudeEntity.class, com.claudemod.entity.life.TripPlan.Stop.class); prk.setAccessible(true); double[] rB = (double[]) prk.invoke(null, c, sB), rC = (double[]) prk.invoke(null, c, sC); risk.put(dB, rB); risk.put(dC, rC); stakes = String.format("B at stake %.0f, C %.0f (rate 1/%.0f s)", rB[1], rC[1], 1 / rB[0]); // (the stakes as TripPlan.piglinRisk prices them off the records: live logged 3150 and 2880, the whole of each)
            var pm = tp.getDeclaredMethod("price", ClaudeEntity.class, int.class, java.util.List.class, com.claudemod.entity.life.TripPlan.Leg[][].class, com.claudemod.entity.life.Decide.Option[].class, int[].class, int.class, double.class, double.class, double[][].class); pm.setAccessible(true);
            gBC = (double) pm.invoke(null, c, 12, stops, legs, bank, new int[] {0, 1}, 2, 1.0, 0.0, null); gCB = (double) pm.invoke(null, c, 12, stops, legs, bank, new int[] {1, 0}, 2, 1.0, 0.0, null);
            risk.clear(); com.claudemod.entity.life.DeathLog.reset(c);
            said = String.format("B worth %.0f, C worth %.0f, %s; B then C ~%.0f, C then B ~%.0f (%s by %.0f s)", sB.worthS(), sC.worthS(), stakes, gBC, gCB, gBC >= gCB ? "B first" : "C first", Math.abs(gBC - gCB));
        } catch (Exception e) { said = "threw " + e; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2793 {}", said);
        check(!Double.isNaN(gBC) && !Double.isNaN(gCB), "setup: an order not priced: " + said);
        check(gBC >= gCB, "on live's own legs and clocks, C first over B with a piglin find priced as getting its gear back off the piglin (recover.fight's price, at most its worth; live 18:02:07: \"C, B beats it by 408 s\", B lost): " + said);
        pass(stage, t, said); return true;
    }

    /**
     * Stages 2794 and 2795 (Day to Day 12-20, rehearsal s1-a0834df2-1 on a0834df2, wip/reh-s1-a0834df2-1.log, his yard at night after the
     * store). 2794, 20:31:49: a creeper 6 off after him by his door, cover.house "into his house ~9 s (in by his door to 390, 69, -255, his
     * way in made: 1 dig(s), 1 block(s) put, ~4 s of it, 1 taken up and picked up, his door 2 time(s))" over "cover out here ~16 s", the
     * house priced by its seconds alone and its made way never asked whether it walks past them; the creeper blew by his door at 20:31:57
     * (20 -> 17, his door and the wall by it gone, a crater). World 21's house as the save has it (his table over the pit at 389, 69, -258),
     * him at 386, 69, -259, the creeper after him at 392, 70, -259 between him and his door: no way in past it while it's there.
     * 2795, 20:32:08: 17 HP in that crater at 391, 67, -259, the zombie at 6 HP 3 off, a skeleton 6 off with a line on him, a creeper 18 off;
     * fight.flee "fight ~324 s" against "run ~182 s (~2 HP getting away ...)", the run his way into his house, ten picks of it in 21 s,
     * BLOCKED_MOB twice and "back on: the mob in the way moved off" 0.1 s later, 7 arrows, 17 -> 0. The fight wins, or a real run out of
     * their sight, and he lives above 6 HP; his house is not picked again within 30 s of its way being blocked.
     */
    private static boolean st2794(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean b = stage[0] == 2795; BlockPos o = new BlockPos(b ? 51500 : 51400, 140, 41000);
        if (t[0] % 20 != 0 || t[0] < 12) HouseStages.s215Tick(t, c, level, mock, o); // (its mob sweep every 20 ticks skipped once his mobs are in)
        if (t[0] == 10) {
            var hb = HouseStages.s2247House(c, level, o); c.myStations.add(o.offset(10, 0, 0).immutable()); com.claudemod.director.BaseYard.craters(c).clear();
            if (b) for (int i = 0; i < S2795_CRATER.length; i += 4) level.setBlock(o.offset(S2795_CRATER[i], S2795_CRATER[i + 1], S2795_CRATER[i + 2]), S2795_CRATER[i + 3] == 0 ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2 | 16); // (the first blast's cells as the run's save has them, nearer it than the second: his door, the wall by it and the pit before it gone, his three dirt in it)
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 42), new ItemStack(Items.COBBLED_DEEPSLATE, 25), new ItemStack(Items.DIRT, b ? 13 : 1), new ItemStack(Items.COOKED_COD, b ? 2 : 3), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.TORCH, 13), new ItemStack(Items.RAW_IRON, 6), new ItemStack(Items.BOW)}) c.getInventory().add(x);
            com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.blastsForTest(c, false, 1, 0, 0); com.claudemod.entity.life.CombatLog.blastsForTest(c, true, 13, 0, 0); // (his creeper record as the run read it: bare 0/1, shield 0/13) com.claudemod.entity.life.CombatLog.paceForTest(c, 3.2); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|bare", 19, 100); // (his 3.2 a second and a zombie's 0.19 a swing of his, his record as fight.flee read it at 20:32:00)
            c.prefs.put("stay_close", "no");             c.setHealth(b ? 17 : 20); c.getFoodData().setFoodLevel(b ? 19 : 20); c.getFoodData().setSaturation(b ? 2 : 5); c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear(); c.work.forgetFight(); level.setDayTime(18000);
            BlockPos me = b ? o.offset(12, -2, -1) : o.offset(7, 0, -1); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, b ? 90f : -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            for (var m : s2794M) m.discard(); s2794M.clear(); s2794Lines.clear(); s2794Low = c.getHealth(); s2794Go = t[0];
            Object[][] ms = b ? new Object[][] {{net.minecraft.world.entity.EntityType.ZOMBIE, o.offset(9, -3, -1), false}, {net.minecraft.world.entity.EntityType.SKELETON, o.offset(16, 1, 3), false}, {net.minecraft.world.entity.EntityType.CREEPER, o.offset(27, 0, 9), true}}
                : new Object[][] {{net.minecraft.world.entity.EntityType.CREEPER, o.offset(13, 1, -1), false}}; // (2794's creeper walks at him as live's did: the rule that asks is the one it triggers)
            for (Object[] e : ms) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) e[0]).create(level); BlockPos at = (BlockPos) e[1]; if (m instanceof net.minecraft.world.entity.monster.Skeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setNoAi((Boolean) e[2]); m.setPersistenceRequired(); level.addFreshEntity(m); if (m instanceof net.minecraft.world.entity.monster.Zombie) m.setHealth(6); m.setTarget(c); com.claudemod.entity.life.Perception.felt(c, m); s2794M.add(m); }
            s2794On = true; s2794Tap(); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] stage {}: World 21's house facing {}, door {}, him at {} ({} HP), {}", stage[0], hb.facing.getName(), hb.doorCell().toShortString(), me.toShortString(), (int) c.getHealth(), s2794M.stream().map(m -> m.getType().getDescription().getString() + " at " + m.blockPosition().toShortString()).toList());
            return true;
        }
        s2794T = t[0]; if (t[0] < 12 || s2794Go < 0) return true;
        for (var m : s2794M) if (m.isAlive() && (m.isNoAi() || m.getTarget() == null)) { m.setTarget(c); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.felt(c, m); }
        s2794Low = Math.min(s2794Low, c.isAlive() ? c.getHealth() : 0);
        var cr = s2794M.get(b ? 2 : 0); var zo = b ? s2794M.get(0) : null; var sk = b ? s2794M.get(1) : null;
        boolean in = c.house != null && c.house.roleAt(c.blockPosition()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR;
        boolean done = !c.isAlive() || (b ? t[0] - s2794Go >= 20 * 25 : t[0] - s2794Go >= 20 * 6);
        if (!done) return true;
        s2794On = false; java.util.List<String> ls; synchronized (s2794Lines) { ls = new java.util.ArrayList<>(s2794Lines); }
        String first = ls.stream().filter(x -> x.contains("[Claude decide] fight.flee") || x.contains("[Claude decide] cover.house")).findFirst().map(x -> x.length() > 420 ? x.substring(0, 420) : x).orElse("none");
        long ways = ls.stream().filter(x -> x.contains("into his house by his door: his way in made first")).count(), picks = ls.stream().filter(x -> x.contains("escape: into his house at")).count();
        int again = 0; { int blockedAt = -1; for (String x : ls) { int tk = Integer.parseInt(x.substring(0, x.indexOf(' '))); if (x.contains("escape hide at") && x.contains("blocked")) blockedAt = tk; else if (blockedAt >= 0 && tk - blockedAt <= 20 * 30 && x.contains("escape: into his house at")) again++; } }
        boolean seen = sk != null && sk.isAlive() && c.isAlive() && c.hasLineOfSight(sk); boolean zoUp = zo != null && zo.isAlive(), skUp = sk != null && sk.isAlive();
        String said = String.format("%s %.1f s: %s at %s, lowest %.1f HP%s; his house way queued %d time(s), escape into his house %d, again within 30 s of its way blocked %d; first: %s", b ? "20:32:08" : "20:31:49", (t[0] - s2794Go) / 20.0, c.isAlive() ? "alive " + (int) c.getHealth() + " HP" : "dead", c.blockPosition().toShortString(), s2794Low, b ? ", zombie " + (zo.isAlive() ? "alive" : "dead") + ", skeleton " + (sk.isAlive() ? (seen ? "alive with a line on him" : "alive, out of its sight") : "dead") : ", creeper " + (cr.isAlive() ? "alive" : "dead") + (in ? ", in his house" : ""), ways, picks, again, first);
        for (var m : s2794M) m.discard(); s2794M.clear(); s2794Go = -1;
        com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); level.setDayTime(6000); c.tasks.clear(); c.currentTask = null; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); if (c.isAlive()) c.setHealth(20);
        if (!b) { long early = ls.stream().filter(x -> x.contains("into his house by his door: his way in made first") && x.contains("creeper-alive")).count();
            check(early == 0, "the way into his house taken past the creeper 6 off after him (a dig, a put and his table taken up by his door, it between): " + said); }
        else { check(s2794Low > 0, "dead in his yard: " + said); check(s2794Low >= 6, "under 6 HP in his yard (17 -> 0 live, the run his way into his house): " + said); check(again == 0, "his house picked again within 30 s of its way blocked (live: back on 0.1 s later, ten picks): " + said); check(!zoUp && !skUp || !seen, "25 s on with the skeleton alive and a line on him: neither the fight nor a run out of its sight: " + said); }
        pass(stage, t, said); return true;
    }
    private static final int[] S2795_CRATER = {7,-1,-2,0, 7,-1,-1,1, 7,-1,0,0, 7,0,-3,0, 7,0,-2,0, 7,0,-1,0, 7,0,0,0, 8,-3,-1,0, 8,-2,-2,0, 8,-2,-1,0, 8,-2,0,0, 8,-1,-3,0, 8,-1,-2,0, 8,-1,-1,0, 8,-1,0,0, 8,0,-3,0, 8,0,-2,0, 8,0,0,0, 8,2,0,0, 8,2,1,0, 9,-4,0,0, 9,-3,-2,0, 9,-3,-1,0, 9,-3,0,0, 9,-3,1,0, 9,-2,-3,0, 9,-2,-2,0, 9,-2,-1,0, 9,-2,0,0, 9,-2,1,0, 9,-1,-3,0, 9,-1,-2,0, 9,-1,0,0, 9,-1,1,0, 9,0,-3,0, 9,0,0,0, 9,2,0,0, 10,-4,-2,0, 10,-4,-1,0, 10,-4,0,0, 10,-4,1,0, 10,-3,-2,0, 10,-3,-1,0, 10,-3,0,1, 10,-2,-3,0, 10,-2,-2,0, 10,-2,0,1, 10,-1,-3,0, 10,-1,-2,0, 10,-1,0,1, 10,-1,1,0, 10,0,-4,0, 10,0,-3,0, 10,0,-2,0, 10,0,0,0, 10,0,1,0, 10,1,1,0, 10,2,0,0, 11,-3,-2,0, 11,-3,-1,0, 11,-3,2,0, 11,-2,-3,0, 11,-2,-2,0, 11,-2,-1,0, 11,-2,1,0, 11,-1,-3,0, 11,-1,-2,0, 11,-1,-1,0, 11,-1,1,0, 11,0,-4,0, 11,0,-3,0, 11,0,-2,0, 11,0,-1,0, 11,0,1,0, 11,1,1,0, 11,2,0,0, 11,2,1,0, 11,2,2,0, 12,-3,1,0, 12,-2,-3,0, 12,-2,-2,0, 12,-2,-1,0, 12,-2,1,0, 12,-1,-3,0, 12,-1,-2,0, 12,-1,-1,0, 12,-1,0,0, 12,-1,1,0, 12,0,-4,0, 12,0,-3,0, 12,0,-2,0, 12,0,-1,0, 12,1,1,0, 12,2,0,0, 13,-1,-2,0, 13,-1,-1,0, 13,0,-2,0, 13,0,-1,0, 13,1,-3,0, 13,1,-2,0, 13,1,-1,0, 13,1,1,0};
    private static int s2794Go = -1; private static double s2794Low = 20; private static final java.util.List<net.minecraft.world.entity.Mob> s2794M = new java.util.ArrayList<>(); private static final java.util.List<String> s2794Lines = new java.util.ArrayList<>();
    private static volatile boolean s2794On, s2794Tapped; private static volatile int s2794T;
    private static void s2794Tap() { if (s2794Tapped) return; s2794Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2794", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2794On) return; String m = e.getMessage().getFormattedMessage();
            if (m.startsWith("[Claude decide] fight.flee") || m.startsWith("[Claude decide] cover.house") || m.startsWith("[Claude life] into his house by his door") || m.startsWith("[Claude life] escape") || m.startsWith("[Claude decide] flee.cornered")) { var cr0 = s2794M.isEmpty() ? null : s2794M.get(s2794M.size() == 1 ? 0 : 2); String tag = cr0 != null && cr0.isAlive() && s2794M.size() == 1 ? " creeper-alive" : ""; synchronized (s2794Lines) { s2794Lines.add(s2794T + tag + " " + (m.length() > 700 ? m.substring(0, 700) : m)); } } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }

    /**
     * Stage 2796 (Day to Day 12-20, rehearsal s1-a61e7f46-1 on a61e7f46, wip/reh-s1-a61e7f46-1.log 22:05:26-46): down his shaft into the
     * flooded cave at 580, 11, -244 on his way to portal #7, in the waterfall's water, two zombies after him (11 and 15 off) and more in the
     * cave, a skeleton 20 off. fight.flee "fight ~1858 s (6 swings, ~29 HP of hits, ~12 of it from the ~10 that join as it goes (a cave),
     * ~5 s of swim each way on 13 s of air (~15 HP drowning) ...); run ~201 s (~2 HP getting away ...)": run; pickEscape then held "out of
     * the shooters' sight at 587, 10, -235", three zombies walked in on it, "holding, hitting what comes in reach", 7 hits in 13 s, 20 -> 0.
     * The save's cave (w21_cave1916), him in the water at 580, 11, -243 by dry ground, his kit and record as live, the zombies, skeleton and
     * creepers where the log puts them, all on: the fight's price has no swim to them and back, the escape he makes is the one fight.flee
     * priced, no hide held with more walking in than it priced, and he lives above 6 HP for 30 s.
     */
    private static boolean st2796(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean hide = stage[0] == 2797; BlockPos at = hide ? new BlockPos(586, 10, -235) : new BlockPos(580, 11, -243), portal = new BlockPos(537, -18, -213); // (2797: 22:05:30, his run's end reached, the skeleton shooting him from 9 south, three zombies 12-14 off after him, a hide 2 off)
        if (t[0] == 1 || t[0] % 10 == 0) KitPlugStages.caveTickets(level, at, portal, new BlockPos(560, 0, -230), new BlockPos(590, 10, -225));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2796Built = -1; s2796Go = -1; for (var m : s2796M) m.discard(); s2796M.clear(); synchronized (s2796Lines) { s2796Lines.clear(); } com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_cave1916");
        if (s2796Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2796Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) if (!s2796M.contains(m)) m.discard();
        if (t[0] == s2796Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(23500); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); KitPlugStages.caveKit(c, 64, 0); return true; }
        if (t[0] == s2796Built + 30) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.attempts.clear(); c.work.forgetFight();
            if (!hide) { level.setBlock(at, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2 | 16); level.setBlock(at.above(), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2 | 16); } // (the waterfall's foot he stood in, eyes under: "13 s of air")
            com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.paceForTest(c, 1.7); com.claudemod.entity.life.CombatLog.hitsForTest(c, "zombie|shield", 12, 100); // (his 4.1 a second with his diamond sword and a zombie's 0.12 a swing of his, his record as fight.flee read it)
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
            Object[][] mobs = hide ? new Object[][] {{net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(578, 10, -246), true}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(578, 12, -251), true}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(574, 10, -250), true}, {net.minecraft.world.entity.EntityType.SKELETON, new BlockPos(586, 12, -226), true}, {net.minecraft.world.entity.EntityType.CREEPER, new BlockPos(584, 12, -218), false}, {net.minecraft.world.entity.EntityType.CREEPER, new BlockPos(578, 12, -220), false}} /* (22:05:30: zombies 14, 18 and 19 off, one within 16 as the hide's old rule counted; the skeleton 9 south with a line on him; creepers 17 off) */ : new Object[][] {{net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(574, 10, -251), true}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(572, 10, -252), true}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(578, 10, -230), true}, {net.minecraft.world.entity.EntityType.SKELETON, new BlockPos(584, 11, -228), false}, {net.minecraft.world.entity.EntityType.CREEPER, new BlockPos(572, 11, -228), false}, {net.minecraft.world.entity.EntityType.CREEPER, new BlockPos(590, 12, -228), false}}; /* (as the log has them: zombies 11 and 15 off after him and one 14 south that walked in on his hide, the skeleton 20 off with no target, creepers 16-18 off) */
            for (Object[] mo : mobs) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) mo[0]).create(level); BlockPos p = (BlockPos) mo[1]; if (m instanceof net.minecraft.world.entity.monster.Skeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0); m.setPersistenceRequired(); if (hide) m.setNoAi(true); level.addFreshEntity(m); if ((Boolean) mo[2]) m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); s2796M.add(m); } // (2797 asks the decision: where they stand at 22:05:30, held there)
            s2796Go = t[0]; s2796Low = 20; s2796On = true; s2796Tap(); return true; }
        if (s2796Go < 0) return true;
        s2796T = t[0]; s2796Low = Math.min(s2796Low, c.isAlive() ? c.getHealth() : 0);
        if (hide && t[0] % 10 == 0) for (var m : s2796M) if (m.isAlive()) { if (!(m instanceof net.minecraft.world.entity.monster.Creeper)) m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); }
        if (hide && t[0] == s2796Go + 20) { s2796Odds = c.work.fleeOddsForTest(s2796M.get(0)); var ms = new java.util.ArrayList<net.minecraft.world.entity.Mob>(); for (var m : s2796M) if (m.isAlive()) ms.add(m); c.work.pickEscapeNow(ms); s2796Kind = String.valueOf(c.work.escapeKind()); } // (as live: his run's end reached, them still on him, "on from here": fight.flee's price, then the escape he makes)
        if (c.isAlive() && t[0] - s2796Go < (hide ? 30 : 20 * 30)) return true;
        s2796On = false; java.util.List<String> ls; synchronized (s2796Lines) { ls = new java.util.ArrayList<>(s2796Lines); }
        String first = ls.stream().filter(x -> x.contains("[Claude decide] fight.flee")).findFirst().map(x -> x.length() > 900 ? x.substring(0, 900) : x).orElse("none");
        long held = ls.stream().filter(x -> x.contains("holding, hitting what comes in reach")).count(), repriced = ls.stream().filter(x -> x.contains("its price had")).count(), hides = ls.stream().filter(x -> x.contains("escape: out of the shooters' sight")).count();
        int dead = 0; for (var m : s2796M) if (!m.isAlive()) dead++;
        String said = String.format((hide ? "22:05:30" : "22:05:26") + " %.1f s: %s at %s, lowest %.1f HP, %d of %d mobs dead; hides %d, held %d, re-priced %d; first: %s", (t[0] - s2796Go) / 20.0, c.isAlive() ? "alive " + (int) c.getHealth() + " HP" : "dead", c.blockPosition().toShortString(), s2796Low, dead, s2796M.size(), hides, held, repriced, first);
        for (var m : s2796M) m.discard(); s2796M.clear(); s2796Go = -1;
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); KitPlugStages.caveClear(level, w); TripStages.home(c, h, level); if (c.isAlive()) c.setHealth(20);
        if (hide) { String full = ls.stream().filter(x -> x.contains("[Claude decide] fight.flee")).findFirst().orElse(""); String pick = full.contains("): ") ? full.substring(full.lastIndexOf("): ") + 3).replace(" (Decide.choose)", "").trim() : "?"; String esc = ls.stream().filter(x -> x.contains("[Claude life] escape: ") && !x.contains("holding") && !x.contains("cheapest escape")).findFirst().map(x -> x.substring(x.indexOf("escape: "))).orElse("none") + " (kind " + s2796Kind + ")";
            boolean match = switch (pick) { case "run" -> esc.startsWith("escape: running") || esc.startsWith("escape: every way out") || esc.startsWith("escape: no run end") || esc.startsWith("escape: run end") || esc.startsWith("escape: no walk all the way"); case "out of their sight" -> esc.startsWith("escape: out of the shooters' sight"); case "into his house" -> esc.startsWith("escape: into his house"); case "through the gap" -> esc.startsWith("escape: the 1-wide gap"); case "through the portal" -> esc.startsWith("escape: the portal"); default -> pick.equals("fight") || pick.equals("tower") || pick.equals("shut in"); };
            check(match, "fight.flee picked \"" + pick + "\", the escape he made: " + (esc.length() > 200 ? esc.substring(0, 200) : esc) + " (live 22:05:30: run priced, a hide held, three zombies walking in, 20 -> 0): " + said); }
        if (!hide) check(!first.contains("s of swim each way"), "his fight priced with a swim to them and back from the waterfall's foot, dry ground beside him (live: ~5 s each way, ~15 HP drowning): " + said);
        if (!hide) check(s2796Low > 0, "dead in the cave: " + said);
        if (!hide) check(s2796Low >= 6, "under 6 HP in the cave (live 20 -> 0, a hide held with three zombies walking in): " + said);
        pass(stage, t, said); return true;
    }
    private static int s2796Built = -1, s2796Go = -1; private static double s2796Low = 20; private static final java.util.List<net.minecraft.world.entity.Mob> s2796M = new java.util.ArrayList<>(); private static final java.util.List<String> s2796Lines = new java.util.ArrayList<>();
    private static volatile boolean s2796On, s2796Tapped; private static volatile int s2796T; private static String s2796Odds = "", s2796Kind = "";
    private static void s2796Tap() { if (s2796Tapped) return; s2796Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2796", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2796On) return; String m = e.getMessage().getFormattedMessage();
            if (m.startsWith("[Claude decide] fight.flee") || m.startsWith("[Claude life] escape") || m.startsWith("[Claude hurt]")) synchronized (s2796Lines) { s2796Lines.add(s2796T + " " + (m.length() > 1200 && !m.startsWith("[Claude decide] fight.flee") ? m.substring(0, 1200) : m)); } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }

    /**
     * Stage 2798 (Day to Day 12-20, rehearsal s1-4e6da0a9-1 on 4e6da0a9, wip/reh-s1-4e6da0a9-1.log 23:28:37): the save's start, 5 HP in
     * the start cave at 370, 2, -246, a zombie 6.6 off coming (heard at 364, 0, -244), a skeleton 8 east, a zombie 15 east above.
     * flee.shut_in "shut in ~243 s" over "run on ~540 s"; "to a cell he shuts himself in at 371, 2, -246, 1 dig(s) and 5 block(s)", its
     * stand 370, 2, -246 beside it; there "no shutting himself in at 370, 2, -246 now: no cell within 0 steps ... (0 looked at)", the
     * shut-in dropped, the run, cornered, dead 7 s later. The save's cave (w21_cave374), the mobs where the log has them: a shut-in he
     * chooses is made, not dropped at its stand.
     */
    private static boolean st2798(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(370, 2, -246);
        var w = ClaudeBodyTest.w15(level, "w21_cave374");
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2798Built = -1; s2798Go = -1; for (var m : s2798M) if (m != null) m.discard(); s2798M.clear(); synchronized (s2798Lines) { s2798Lines.clear(); } com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) KitPlugStages.caveTickets(level, new BlockPos(365, 0, -300), new BlockPos(395, 0, -300), new BlockPos(420, 0, -300), new BlockPos(365, 0, -270), new BlockPos(395, 0, -270), new BlockPos(420, 0, -270), new BlockPos(365, 0, -240), new BlockPos(395, 0, -240), new BlockPos(420, 0, -240));
        if (t[0] < 20) return true;
        if (s2798Built < 0) { if (!KitPlugStages.caveSlice(level, w, t[0] - 20)) return true; s2798Built = t[0]; return true; }
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(355, -10, -315, 430, 75, -230), m -> !s2798M.contains(m))) m.discard();
        if (t[0] == s2798Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.lastStep = null; c.attempts.clear(); c.work.forgetFight();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.TORCH, 14), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 5)}) c.getInventory().add(x);
            c.setHealth(5); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0); c.playerGoal = "beat the ender dragon"; level.setDayTime(18212); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < s2798Built + 30) return true;
        if (s2798Go < 0) { // the three as the log has them at 23:28:37: the zombie heard 6.6 off coming, a skeleton 8 east, a zombie 15 east above
            Object[][] ms = {{net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(364, 0, -244)}, {net.minecraft.world.entity.EntityType.SKELETON, new BlockPos(377, 3, -248)}, {net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(381, 5, -250)}};
            for (Object[] o : ms) { var m = (net.minecraft.world.entity.Mob) ((net.minecraft.world.entity.EntityType<?>) o[0]).create(level); BlockPos at = (BlockPos) o[1]; if (m instanceof net.minecraft.world.entity.monster.Skeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, m); s2798M.add(m); } s2798Moved = false; // (the first zombie brought on as it came: below)
            c.teleportTo(level, me.getX() + 0.5, me.getY() + 0.9, me.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(0, 0.1, 0); com.claudemod.entity.life.Watchdog.teleported(c); // (as live: "at 370, 3, -246" as it came, off the ground over the cell's stand)
            s2798Go = t[0]; s2798Low = c.getHealth(); s2798On = true; s2798Tap(); return true; }
        s2798T = t[0]; s2798Low = Math.min(s2798Low, c.isAlive() ? c.getHealth() : 0);
        if (!s2798Moved) { boolean planned; synchronized (s2798Lines) { planned = s2798Lines.stream().anyMatch(x -> x.contains("to a cell he shuts himself in at")); } if (planned) { s2798Moved = true; var z = s2798M.get(0); z.teleportTo(367.5, 0.0, -245.5); z.setTarget(c); com.claudemod.entity.life.Perception.noteHeardTest(c, z); } } // (as it came on while he landed at the cell's stand: 3 off by then, its way through the pool; live's re-time there dropped the cell)
        if (c.isAlive() && t[0] - s2798Go < 20 * 15) return true;
        s2798On = false; java.util.List<String> ls; synchronized (s2798Lines) { ls = new java.util.ArrayList<>(s2798Lines); }
        String chosen = ls.stream().filter(x -> x.contains("[Claude decide] flee.shut_in") && x.contains(": shut in (Decide.choose)")).findFirst().orElse(""), toCell = ls.stream().filter(x -> x.contains("to a cell he shuts himself in at")).findFirst().orElse(""), dropped = ls.stream().filter(x -> x.contains("no shutting himself in at")).findFirst().orElse(""), made = ls.stream().filter(x -> x.contains("[Claude life] shutting himself in at")).findFirst().orElse("");
        String said = String.format("23:28:37 %.1f s: %s at %s, lowest %.1f HP; shut in chosen %s; %s; %s; %s", (t[0] - s2798Go) / 20.0, c.isAlive() ? "alive " + (int) c.getHealth() + " HP" : "dead", c.blockPosition().toShortString(), s2798Low, !chosen.isEmpty(), toCell.isEmpty() ? "no walk to a cell" : toCell.substring(toCell.indexOf("to a cell")), made.isEmpty() ? "never made" : made.substring(made.indexOf("shutting himself in at")), dropped.isEmpty() ? "never dropped" : dropped.substring(dropped.indexOf("no shutting")));
        for (var m : s2798M) m.discard(); s2798M.clear(); s2798Go = -1;
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000); if (c.isAlive()) c.setHealth(20);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.ChestLedger.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); TripStages.home(c, h, level);
        check(!chosen.isEmpty() || !made.isEmpty(), "setup: no shut-in chosen at 5 HP in the start cave (live: \"shut in ~243 s\"): " + said);
        check(dropped.isEmpty(), "a shut-in chosen at 5 HP and dropped at its stand (live 23:28:37, 5 -> 0 in 7 s): " + said);
        check(!made.isEmpty() && made.contains("371, 2, -246"), "no shut-in made in its planned cell 371, 2, -246: " + said);
        check(s2798Low > 0, "dead in the start cave at 5 HP: " + said);
        pass(stage, t, said); return true;
    }
    private static int s2798Built = -1, s2798Go = -1; private static double s2798Low = 20; private static final java.util.List<net.minecraft.world.entity.Mob> s2798M = new java.util.ArrayList<>(); private static final java.util.List<String> s2798Lines = new java.util.ArrayList<>();
    private static volatile boolean s2798On, s2798Tapped; private static volatile int s2798T; private static boolean s2798Moved;
    private static void s2798Tap() { if (s2798Tapped) return; s2798Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2798", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2798On) return; String m = e.getMessage().getFormattedMessage();
            if (m.startsWith("[Claude decide] flee.shut_in") || m.contains("shuts himself in") || m.contains("shutting himself in")) synchronized (s2798Lines) { s2798Lines.add(s2798T + " " + (m.length() > 600 ? m.substring(0, 600) : m)); } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }

    /**
     * Stage 2791 (Day to Day 12-21, rehearsal s1-c976322f-1 on c976322f, 00:27:22-00:30): dusk set his fish step aside till morning ("fish
     * set aside till morning: his lit mine"), then at his house by the water kit.food priced "fish with a rod ~243 s (4 fish at 361, 62,
     * -249, 0 off ...)" as if he could fish now, recover_drops asked "first obtain cooked_cod", the fish step refused "set aside till
     * morning at dusk, the night's price said so", and the plan asked again every 0.2 s. At his house (stage 2773's pool, 3 salmon), a rod,
     * one meal, after dusk with the fish step set aside: the rod priced held till first light (the one night judgement), the run's ask no
     * "obtain cooked_cod" now.
     */
    private static boolean st2791(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(386, 69, -254), pool = o.offset(3, -1, 0); if (t[0] == 1 || t[0] % 10 == 0) KitPlugStages.caveTickets(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2791Said = new String[] {"", "", ""}; s2773Fish.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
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
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.FISHING_ROD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.FURNACE), new ItemStack(Items.COAL, 8), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 20), new ItemStack(Items.SHIELD), new ItemStack(Items.COOKED_COD, 1)}) c.getInventory().add(x);
            c.playerGoal = "beat the ender dragon"; level.setDayTime(6000); return true; }
        if (t[0] == 10) { for (int i = 0; i < 3; i++) { var f = net.minecraft.world.entity.EntityType.SALMON.create(level); f.moveTo(pool.getX() + 0.5 + (i - 1) * 0.6, pool.getY() + 0.2, pool.getZ() + 0.5, 0, 0); f.setNoAi(true); f.setPersistenceRequired(); level.addFreshEntity(f); s2773Fish.add(f); } return true; }
        if (t[0] > 10 && t[0] % 20 == 0) for (var f : s2773Fish) com.claudemod.entity.life.Perception.felt(c, f);
        if (t[0] == 30) { level.setDayTime(12300); c.attempts.counters.put("duskAside:fish ", c.tickCount); /* (dusk's verdict, as Decide.dusk put it at 00:27:22: "fish  set aside till morning") */
            com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); s2791Said[0] = com.claudemod.director.Kit.foodSaidTest(c); s2791Said[1] = String.valueOf(com.claudemod.director.Kit.heldForLight(c));
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2791Said[2] = r + " | queue " + c.skillQueue;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2791 kit.food: {} | held: {} | the run: {}", s2791Said[0], s2791Said[1], s2791Said[2]); return true; }
        if (t[0] < 35) return true;
        for (var f : s2773Fish) f.discard(); s2773Fish.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); level.setDayTime(6000); TripStages.home(c, h, level); c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; c.attempts.counters.keySet().removeIf(k -> k.startsWith("runFood") || k.startsWith("duskAside")); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.director.Kit.forgetFoodAsk(c);
        String food = s2791Said[0], held = s2791Said[1], run = s2791Said[2];
        java.util.regex.Matcher mr = java.util.regex.Pattern.compile("fish with a rod ~\\d+ s \\(([^)]*)").matcher(food); String rod = mr.find() ? mr.group(1) : "";
        String said = "kit.food: " + (food.length() > 500 ? food.substring(0, 500) : food) + " | held for light: " + held + " | the run: " + (run.length() > 300 ? run.substring(0, 300) : run);
        check(food.contains("fish with a rod"), "setup: no rod pick priced: " + said);
        check(rod.contains("waiting for first light (set aside till morning"), "the rod priced as if he could fish now, dusk having set the fish step aside till morning (live 00:29:17: \"fish with a rod ~243 s\", the step refused, asked again every 0.2 s): " + said);
        check(!run.contains("obtain cooked_cod") || !"null".equals(held), "the run asked \"obtain cooked_cod\" now with fishing set aside till first light: " + said);
        pass(stage, t, said); return true;
    }
    private static String[] s2791Said = {"", "", ""};

    /**
     * Stage 2792 (Day to Day 12-21, rehearsal s1-c976322f-1 on c976322f, 00:15:49-00:16:05): the kit rule said "what the kit lacks lies on
     * his pile: the run back gives it, no gear_up", the dragon roadmap's next step said gear_up, gear_up said "done: the rest of my kit
     * (flint_and_steel, diamond_leggings, diamond_helmet, stone_pickaxe) is on my pile", and the rules picked it again every 0.1 s. His
     * save's chests, the kit he has, fed, the rest of it lying on his pile at 89, 51, 47 in the Nether: the roadmap's next step is not
     * gear_up, the kit rule's reading.
     */
    private static boolean st2792(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] < 10) return true;
        if (t[0] == 10) { ClaudeBodyTest.scenarioReset(c); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COOKED_BEEF, 32), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 20), new ItemStack(Items.GOLDEN_CHESTPLATE)}) c.getInventory().add(x);
            c.playerGoal = "beat the ender dragon"; level.setDayTime(6000); return true; }
        if (t[0] != 14) return true;
        String said; 
        var miss = new java.util.LinkedHashMap<>(com.claudemod.director.Kit.missing(c, true)); miss.remove(Items.BOW); miss.remove(Items.ARROW);
        java.util.List<String> ids = new java.util.ArrayList<>(); boolean food = false; for (var it : miss.keySet()) { if (it.components().has(net.minecraft.core.component.DataComponents.FOOD)) food = true; else ids.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it).getPath()); }
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pC = new BlockPos(89, 51, 47);
        com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); var dl = com.claudemod.entity.life.DeathLog.of(c); var dC = dl.get(dl.size() - 1);
        dC.what = "arrow 32, bow, charcoal 2, cobblestone 7, " + String.join(", ", ids) + ", netherrack 127"; /* (what the kit lacks, on his pile as live's: flint_and_steel, diamond_leggings, diamond_helmet, stone_pickaxe) */
        var step = com.claudemod.director.ClaudeLife.dragonNext(c, level);
        said = "the kit lacks " + miss.keySet().stream().map(i -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath()).toList() + " (food among them " + food + "), all on his pile at 89, 51, 47; the roadmap's next step: " + (step == null ? "none" : step.skill() + " " + step.target());
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(!ids.isEmpty() && !food, "setup: the kit lacks nothing but what the pile holds: " + said);
        check(step == null || !step.skill().equals("gear_up"), "the roadmap's next step gear_up with what the kit lacks on his pile (gear_up says done, asked again every 0.1 s, live 00:16:04): " + said);
        pass(stage, t, said); return true;
    }

    /**
     * Stage 2826 (Day to Day 12-21, rehearsal s1-4ee20d9f-1 on 4ee20d9f, wip/reh-s1-4ee20d9f-1.log 03:05:47-03:07:23): a piglin took pile B's
     * sword, diamond set and golden boots at 03:00:24-42; recover.fight "fight it now ~310 s (it alone)" over "leave them ~1779 s" three times
     * with it 118-125 off, each "attack on Piglin over at once: too far" (doAttack drops a target past 64 on its first tick), then the porkchop
     * hunt and his portal home with the set left on it. The save's Nether (w21_pileb), him at 50, 36, -31 as live, the piglin at 108, 35, 72
     * (118 off) in his diamond chestplate, leggings and helmet, golden boots and his diamond sword, held where live had it till he's within 16:
     * recover_drops fights it, and its drops are his within 120 s, never under 6 HP on the way or in the fight (on the walk fix alone: 12 HP of
     * planned drops "keeps 6" on the way, the fight priced "1.4 s to kill" through none of its armor, 20 -> 3).
     */
    private static boolean st2826(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean near = stage[0] == 2832; // (2832: 2826's flake at 05:19:54, him come down at 111, 41, 73 at 14 HP, the piglin in his set at it; its first hit on his shield down at contact, a third through his shield up 3 ticks, 20 -> 2)
        boolean ledge = stage[0] == 2827; // (2827: him on C's ledge at 100, 65, 58, 30 up, where a hard margin of 6 + the fight's HP left "no way at all" and the 3000-node search ran out)
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = near ? new BlockPos(111, 41, 73) : ledge ? new BlockPos(100, 65, 58) : new BlockPos(50, 36, -31), pB = new BlockPos(110, 37, 73), at = new BlockPos(108, 35, 72);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2826Built = -1; s2826Ask = -1; s2826Low = 99; s2826Plan = ""; s2832App = 0; s2832Fight = 0; s2832Blocked = 0; s2832Hit = false; s2832On = near; if (near) s2832Tap(); s2826Drops.clear(); s2826Burnt.clear(); s2826Got = -1; s2826Near = -1; s2826Said = ""; if (s2826P != null) s2826P.discard(); s2826P = null; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2826Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2826Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(20, 20, -45, 140, 80, 105), m -> m != s2826P)) m.discard();
        if (t[0] == s2826Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); loadSave(c, mock); com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); /* (armor 11, a shield, as live) */
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLED_DEEPSLATE, 55), new ItemStack(Items.TORCH, 17), new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.COOKED_COD, 1), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.BOW), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.SNOWBALL, 15)}) c.getInventory().add(x);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "beat the ender dragon";
            var pg = net.minecraft.world.entity.EntityType.PIGLIN.create(nl); pg.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
            var wear = new Object[][] {{net.minecraft.world.entity.EquipmentSlot.MAINHAND, Items.DIAMOND_SWORD}, {net.minecraft.world.entity.EquipmentSlot.CHEST, Items.DIAMOND_CHESTPLATE}, {net.minecraft.world.entity.EquipmentSlot.LEGS, Items.DIAMOND_LEGGINGS}, {net.minecraft.world.entity.EquipmentSlot.HEAD, Items.DIAMOND_HELMET}, {net.minecraft.world.entity.EquipmentSlot.FEET, Items.GOLDEN_BOOTS}};
            for (var w0 : wear) { var sl = (net.minecraft.world.entity.EquipmentSlot) w0[0]; pg.setItemSlot(sl, new ItemStack((net.minecraft.world.item.Item) w0[1])); pg.setGuaranteedDrop(sl); } // (picked-up gear drops for sure, Mob.equipItemIfPossible)
            pg.setImmuneToZombification(true); pg.setPersistenceRequired(); pg.setNoAi(true); nl.addFreshEntity(pg); s2826P = pg;
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); var dB = dl.get(dl.size() - 1); dB.biome = "crimson_forest";
            dB.byMob = "diamond_sword, diamond_chestplate, diamond_leggings, diamond_helmet, golden_boots"; dB.what = "netherrack 67, crimson_stem 38"; dB.holder = pg.getUUID(); dB.holders.add(pg.getUUID()); dB.holderAt = at; dB.holderKind = "Piglin"; dB.status = "taken by a mob: " + dB.byMob + " on a Piglin last at " + at.toShortString();
            return true; }
        if (t[0] < s2826Built + 30) return true;
        if (t[0] == s2826Built + 30 && ledge) { /* (the budget link: his way down with no drop over 1 HP, as the hard margin had it, at the planner's 3000 nodes and at 30000) */ c.setHealth(7); String pr = "";
            for (int bud : new int[] {3000, 30000}) { long t0 = System.nanoTime(); var p = com.claudemod.entity.nav.ActionPath.plan(c, nl, c.blockPosition(), at, 4, true, bud); pr += String.format(" %d nodes: %s (%d ms);", bud, p == null ? "no way" : p.acts().size() + " acts, " + p.digs() + " digs, " + p.puts() + " puts, " + p.walks() + " walks", (System.nanoTime() - t0) / 1000000); }
            c.setHealth(20); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2827 from C's ledge to the piglin with no drop over 1 HP:{}", pr); }
        if (t[0] == s2826Built + 30) { if (near) c.setHealth(14); /* (as live, come down to it at ~14) */ s2826Ask = t[0]; s2826Said = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2826 the piglin {} off in pile B's set: recover_drops -> {} | tasks {}", (int) s2826P.distanceTo(c), s2826Said, c.tasks); return true; }
        s2826Low = Math.min(s2826Low, c.isAlive() ? c.getHealth() : 0);
        if (s2826Plan.isEmpty() && (c.currentTask instanceof Task.GoTo || c.currentTask instanceof Task.Attack) && c.work.fightAheadHp() > 0 && t[0] > s2826Ask + 40) { // (a trip re-plan mid-walk: its stand-in piglin's price leaves his fight state and kept margin as they were)
            BlockPos pC = new BlockPos(89, 51, 47); com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); var dl0 = com.claudemod.entity.life.DeathLog.of(c); var dC = dl0.get(dl0.size() - 1); dC.biome = "crimson_forest"; dC.what = "diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_pickaxe, bow";
            String before = c.work.fightStateForTest(); var sC = new com.claudemod.entity.life.TripPlan.Stop("C", "the_nether", pC, com.claudemod.entity.life.DeathLog.worthS(dC.what), 200 * 20, true, 4, dC);
            try { var prk = com.claudemod.entity.life.TripPlan.class.getDeclaredMethod("piglinRisk", ClaudeEntity.class, com.claudemod.entity.life.TripPlan.Stop.class); prk.setAccessible(true); prk.invoke(null, c, sC); } catch (Exception e) { check(false, "setup: " + e); } /* (the re-plan's piglin price alone: TripPlan.best would aim his run at this stand-in pile) */
            String after = c.work.fightStateForTest(); dl0.remove(dC);
            s2826Plan = before.equals(after) ? "same" : "before: " + before + " || after: " + after; }
        if (near && s2826P != null && s2826P.isAlive() && s2826P.distanceTo(c) < 10 && t[0] > s2826Ask) { var vv = c.getViewVector(1f); var to = s2826P.position().subtract(c.position()); double face = new net.minecraft.world.phys.Vec3(vv.x, 0, vv.z).normalize().dot(new net.minecraft.world.phys.Vec3(to.x, 0, to.z).normalize());
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2832 tick {}: {} off (dy {}), it targets him {}, its swing {} (t {}), cooling {}; his shield {} {}t blocking {}, facing {}, health {}, doing {}", t[0] - s2826Ask, String.format("%.2f", s2826P.distanceTo(c)), String.format("%.1f", s2826P.getY() - c.getY()), s2826P.getTarget() == c, s2826P.swinging, s2826P.swingTime, s2826P.getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_COOLING_DOWN), c.isUsingItem() && c.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND ? "up" : "down", c.getTicksUsingItem(), c.isBlocking(), String.format("%.2f", face), String.format("%.1f", c.getHealth()), c.currentTask == null ? "-" : c.currentTask.getClass().getSimpleName()); }
        if (s2826P != null && s2826P.isNoAi() && (s2826P.distanceTo(c) < 16 && !near || near && t[0] > s2826Ask && s2826Ask > 0)) { s2826P.setNoAi(false); s2826Near = t[0]; } // (live's piglin about the pile; its own fight once he's on it)
        { var seen = new java.util.HashSet<java.util.UUID>(); for (var ie : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(24), x -> x.isAlive())) { var it0 = ie.getItem().getItem(); if (it0 == Items.DIAMOND_SWORD || it0 == Items.DIAMOND_CHESTPLATE || it0 == Items.DIAMOND_LEGGINGS || it0 == Items.DIAMOND_HELMET || it0 == Items.GOLDEN_BOOTS) { seen.add(ie.getUUID()); s2826Drops.put(ie.getUUID(), new Object[] {it0, ie.blockPosition()}); } }
          for (var en : new java.util.ArrayList<>(s2826Drops.entrySet())) if (!seen.contains(en.getKey())) { s2826Drops.remove(en.getKey()); BlockPos lp = (BlockPos) en.getValue()[1]; var it0 = (net.minecraft.world.item.Item) en.getValue()[0]; BlockPos lv = nl.getFluidState(lp).is(net.minecraft.tags.FluidTags.LAVA) ? lp : nl.getFluidState(lp.below()).is(net.minecraft.tags.FluidTags.LAVA) ? lp.below() : null;
              if (lv != null) { s2826Burnt.add(it0); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2826 the piglin's {} burnt in the lava at {}: the world's, not his to get (an expert kills it where its drops land safe: backlog)", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it0).getPath(), lv.toShortString()); } } } // (a drop gone into lava, the cell named; one gone any other way is his pickup's to explain)
        java.util.function.Function<net.minecraft.world.item.Item, Integer> has = it -> { int n = c.getInventory().countItem(it); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if ((sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) && c.getItemBySlot(sl).is(it)) n++; return n; };
        java.util.function.BiPredicate<net.minecraft.world.item.Item, Integer> his = (it, n) -> has.apply(it) >= n || s2826Burnt.contains(it);
        boolean got = his.test(Items.DIAMOND_LEGGINGS, 1) && his.test(Items.GOLDEN_BOOTS, 1) && his.test(Items.DIAMOND_CHESTPLATE, 2) && his.test(Items.DIAMOND_HELMET, 2) && his.test(Items.DIAMOND_SWORD, 2);
        if (got && s2826Got < 0) s2826Got = t[0];
        if (!got && t[0] - s2826Ask < 20 * (ledge || near ? 60 : 120) && c.isAlive()) return true; // (a player: the 118 off in ~60 s and the fight; down off the ledge and the fight in well under a minute)
        String said = String.format("recover_drops -> %s; a trip re-plan mid-walk: %s; he %s, at %s, health %.0f, lowest %.0f; on him within 16 %s; the piglin %s; its set %s%s", s2826Said, s2826Plan.isEmpty() ? "never asked" : s2826Plan, c.isAlive() ? "alive" : "dead", c.blockPosition().toShortString(), c.getHealth(), s2826Low, s2826Near < 0 ? "never" : (s2826Near - s2826Ask) / 20.0 + " s on", s2826P == null ? "none" : s2826P.isAlive() ? "alive at " + s2826P.blockPosition().toShortString() + ", " + (int) s2826P.distanceTo(c) + " off" : "dead", got ? "his " + (s2826Got - s2826Ask) / 20.0 + " s on" : "not his in 120 s", s2826Burnt.isEmpty() ? "" : " (burnt in lava, the world's: " + s2826Burnt.stream().map(i -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath()).toList() + ")");
        c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        if (s2826P != null) s2826P.discard(); s2826P = null; for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(20, 20, -45, 140, 80, 105))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); TripStages.home(c, h, level);
        check(s2826Said.startsWith("fighting the Piglin"), "setup: the piglin 118 off in his set not fought by price: " + said);
        check(got, (ledge ? "off C's ledge 30 up, the piglin 34 off below in pile B's set: the set not his in 60 s (the hard margin: 'no way at all', 23 s+ up there, never down) " : "") + "the fight priced and picked, the piglin 118 off in pile B's set: the set not his in 120 s (live 03:05:47-03:07:23: \"attack on Piglin over at once: too far\" three times, the set left): " + said);
        check(s2826Plan.equals("same"), "a trip re-plan during his walk to the piglin changed his fight state or the margin his drops keep for it (its stand-in piglin's price wrote them): " + said);
        if (near) { s2832On = false; said += String.format("; the piglin's hits on him: %d before his first on it unblocked, %d after unblocked, %d blocked", s2832App, s2832Fight, s2832Blocked); }
        if (near) check(s2832App == 0, "the piglin in his set as he came to it (2826 at 05:19:54): its hit landed on his shield down before the fight's first swing of his: " + said);
        check(s2826Low >= 6, "under 6 HP getting pile B's set back off the piglin (on the walk fix alone 20 -> 3: 12 HP of drops on the way \"keeps 6\", the fight priced through none of its armor): " + said);
        pass(stage, t, said); return true;
    }
    private static volatile boolean s2832On, s2832Tapped, s2832Hit; private static volatile int s2832App, s2832Fight, s2832Blocked;
    private static void s2832Tap() { if (s2832Tapped) return; s2832Tapped = true; // (the piglin's hits on him as his body read them: blocked or not, before his first hit on it or after)
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2832", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2832On) return; String m = e.getMessage().getFormattedMessage();
            if (m.startsWith("[Claude piglin] he hurt a Piglin")) s2832Hit = true;
            if (m.startsWith("[Claude hurt]") && m.contains("from mob (Piglin")) { if (m.contains("blocked by his shield")) s2832Blocked++; else if (m.contains("health ")) { if (s2832Hit) s2832Fight++; else s2832App++; } } } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static float s2826Low = 99; private static String s2826Plan = ""; private static final java.util.Map<java.util.UUID, Object[]> s2826Drops = new java.util.HashMap<>(); private static final java.util.Set<net.minecraft.world.item.Item> s2826Burnt = new java.util.HashSet<>(); private static int s2826Built = -1, s2826Ask = -1, s2826Got = -1, s2826Near = -1; private static String s2826Said = ""; private static net.minecraft.world.entity.monster.piglin.Piglin s2826P;

    /**
     * Stage 2828 (Day to Day 12-21, rehearsal s1-944e0434-1 on 944e0434, 04:50:25-04:51:25): both piles in hand, a piglin by pile C holding its
     * furnace, his junk (bone, planks) on the ground under it; "his furnace on a Piglin ~0 s ... the ground first", "his drops at 81, 40, 43:
     * worth 0 against risk 1 (1 mob(s), day, a weapon on him): waiting", "waiting: 1 mob(s) still standing over my things" 11 times in 100 s.
     * Him by his junk, a piglin holding his furnace over it: recover_drops lets the junk go, no wait, and asked again it doesn't wait either.
     */
    private static boolean st2828(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59400, 70, 59400), pp = o.offset(4, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); if (s2828P != null) s2828P.discard(); s2828P = null; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5 || t[0] % 100 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] < 10) return true;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -1, -8), o.offset(16, 4, 8))) level.setBlock(q, (q.getY() == o.getY() - 1 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); level.setDayTime(6000);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(24), e -> !(e instanceof ServerPlayer) && e != c)) e.discard();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_PORKCHOP, 8));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null;
            var fu = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.FURNACE));
            var bone = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 1.5, new ItemStack(Items.BONE, 2)); bone.setDeltaMovement(0, 0, 0); level.addFreshEntity(bone);
            var pl = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 1.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.CRIMSON_PLANKS)); pl.setDeltaMovement(0, 0, 0); level.addFreshEntity(pl);
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(fu, bone, pl)); var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1);
            var pg = net.minecraft.world.entity.EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 0.5, pp.getY(), pp.getZ() - 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.FURNACE)); pg.setGuaranteedDrop(net.minecraft.world.entity.EquipmentSlot.MAINHAND); pg.setImmuneToZombification(true); pg.setPersistenceRequired(); pg.setNoAi(true); level.addFreshEntity(pg); s2828P = pg;
            d.byMob = "furnace"; d.what = "bone 2, crimson_planks"; d.holder = pg.getUUID(); d.holders.add(pg.getUUID()); d.holderAt = pg.blockPosition(); d.holderKind = "Piglin"; d.status = "collected"; /* (C collected, its furnace in a piglin's hand, his junk under it) */
            return true; }
        if (t[0] < 20) return true;
        if (t[0] == 20) { s2828R1 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2828W1 = c.tasks.stream().anyMatch(x -> x instanceof Task.Wait); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            s2828R2 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); s2828W2 = c.tasks.stream().anyMatch(x -> x instanceof Task.Wait); return true; }
        String said = "first: \"" + s2828R1 + "\" (a wait queued " + s2828W1 + "); again: \"" + s2828R2 + "\" (a wait queued " + s2828W2 + ")";
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (s2828P != null) s2828P.discard(); s2828P = null; for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(24))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o); TripStages.home(c, h, level);
        check(!String.valueOf(s2828R1).startsWith("waiting") && !s2828W1 && !String.valueOf(s2828R2).startsWith("waiting") && !s2828W2, "his junk (bone, planks, worth 0) under a piglin holding his furnace, his piles settled: recover_drops waits it out (live 04:50:25-04:51:25, 11 waits in 100 s): " + said);
        pass(stage, t, said); return true;
    }
    private static String s2828R1, s2828R2; private static boolean s2828W1, s2828W2; private static net.minecraft.world.entity.monster.piglin.Piglin s2828P;

    /**
     * Stage 2829 (Day to Day 12-21, rehearsal s1-944e0434-1 on 944e0434, 05:11:03 on): respawned at night with nothing, 3 diamonds in his chest
     * 47 off; "0 iron and 3 diamonds on hand (pocket and chests): making craft diamond_pickaxe 1 now", "diamond in his chest at 385, 69, -252
     * (47 off): not out to it tonight", "craft diamond_pickaxe -> failed: it's night ...", round in circles, every 0.6 s: the kit rule asked again
     * each time, the chest trip's night refusal never heard where the piece is asked. Here: at night, ungeared, 3 diamonds in his chest 47 off:
     * the kit rule queues no piece that waits on that trip; by day it does (the trip priced, not removed).
     */
    private static boolean st2829(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59800, 70, 59400), chest = o.offset(47, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5 || t[0] % 100 == 0) for (int k = 0; k <= 3; k++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k * 16, 0, 0)), 2, o);
        if (t[0] < 10) return true;
        if (t[0] == 10) { for (int x = -6; x <= 52; x++) for (int z = -4; z <= 4; z++) for (int y = -1; y <= 3; y++) level.setBlock(o.offset(x, y, z), (y < 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
            level.setBlock(chest, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); /* (respawned with nothing, as live) */
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64))) e.discard();
            c.myStations.clear(); c.myStations.add(chest);
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.setItem(0, new ItemStack(Items.DIAMOND, 3));
            com.claudemod.entity.life.ChestLedger.look(c, level, chest); return true; }
        if (t[0] < 14) return true;
        if (t[0] == 14) { level.setDayTime(18000); c.skillQueue.clear(); c.lastStep = null; com.claudemod.director.ClaudeLife.ironPiecemealNow(c, level); s2829Night = String.valueOf(c.skillQueue);
            c.skillQueue.clear(); c.lastStep = null; level.setDayTime(6000); com.claudemod.director.ClaudeLife.ironPiecemealNow(c, level); s2829Day = String.valueOf(c.skillQueue); c.skillQueue.clear(); return true; }
        String said = "at night: queued " + s2829Night + "; by day: queued " + s2829Day;
        c.myStations.clear(); level.setBlock(chest, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o); TripStages.home(c, h, level);
        check(s2829Day.contains("diamond_pickaxe"), "setup: by day, 3 diamonds in his chest 47 off and no pick: no diamond pickaxe asked (the rule's trip not priced as live's): " + said);
        check(!s2829Night.contains("diamond_pickaxe"), "at night, ungeared, his diamonds in a chest 47 off: the kit rule queued the diamond pickaxe whose chest trip the night refuses (live 05:11:03, every 0.6 s): " + said);
        pass(stage, t, said); return true;
    }
    private static String s2829Night = "", s2829Day = "";

    /**
     * Stage 2834 (Day to Day 12-21, rehearsal s1-f51ef256-1 on f51ef256): his skytower cover from strays at 435, 66, -223 and 421, 64, -216
     * (07:23, knocked off it, fled), LITTER at 07:31:45 and 07:35:02, still standing under the sky when he went through his portal at 07:41:32:
     * the on-the-way tidy keeps to his way and the idle one waited on his job's next stop and the night; the run's surface bar failed. Two
     * lots of his cover up in the open 30-40 off, day, his portal step starting: their take-back is queued before it.
     */
    private static boolean st2834(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60200, 70, 59400), a = o.offset(40, 0, 0), b = o.offset(28, 0, 14);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5 || t[0] % 100 == 0) for (int k = 0; k <= 3; k++) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k * 16, 0, 0)), 2, o);
        if (t[0] < 10) return true;
        if (t[0] == 10) { for (int x = -6; x <= 46; x++) for (int z = -6; z <= 20; z++) for (int y = -1; y <= 4; y++) level.setBlock(o.offset(x, y, z), (y < 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); level.setDayTime(6000);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(64))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null;
            s2834Cells.clear(); for (int y = 0; y < 3; y++) { s2834Cells.add(a.above(y)); } s2834Cells.add(b); s2834Cells.add(b.above());
            for (BlockPos p : s2834Cells) { level.setBlock(p, net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 3); com.claudemod.entity.life.TempLedger.bookForTest(c, p, "cobbled_deepslate", "cover"); }
            return true; }
        if (t[0] < 14) return true;
        if (t[0] == 14) { com.claudemod.entity.life.TempLedger.stepStart(c, level, "collect"); c.tasks.clear(); /* (his last step something else) */ int n = com.claudemod.entity.life.TempLedger.stepStart(c, level, "enter_portal");
            java.util.Set<BlockPos> breaks = new java.util.HashSet<>(); for (var x : c.tasks) if (x instanceof Task.Break br) breaks.add(br.pos());
            int got = 0; for (BlockPos p : s2834Cells) if (breaks.contains(p)) got++;
            s2834Said = String.format("his portal step's start: %d task(s) queued, %d of his %d cover blocks up in the open 30-40 off to be taken up: %s", n, got, s2834Cells.size(), c.tasks);
            s2834Got = got; return true; }
        c.tasks.clear(); c.currentTask = null; for (BlockPos p : s2834Cells) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); com.claudemod.entity.life.TempLedger.reset(c);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); ClaudeBodyTest.hEnd(c, level, o); TripStages.home(c, h, level);
        check(s2834Got == s2834Cells.size(), "off through his portal with his cover standing in the open 30-40 off (live s1-f51ef256-1 07:41: three blocks left under the sky): " + (s2834Said.length() > 700 ? s2834Said.substring(0, 700) : s2834Said));
        pass(stage, t, s2834Said.length() > 300 ? s2834Said.substring(0, 300) : s2834Said); return true;
    }
    private static final java.util.List<BlockPos> s2834Cells = new java.util.ArrayList<>(); private static String s2834Said = ""; private static int s2834Got;
}
