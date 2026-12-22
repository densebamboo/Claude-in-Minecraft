package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2586-2588 (rehearsal s1-904b 12-17: a kit piece of his own rule and its far chest on his run to his piles; the plug hold with no end at full health, fed, at night): their own class, ClaudeBodyTest's constant pool is full. */
final class KitPlugStages {
    private KitPlugStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2586: return st2586(stage, t, c, h, level, mock);
            case 2587: return st2587(stage, t, c, h, level, mock);
            case 2588: return st2588(stage, t, c, h, level, mock);
            case 2591: return st2591(stage, t, c, h, level, mock);
            case 2592: return st2592(stage, t, c, h, level, mock);
            case 2593: return st2593(stage, t, c, h, level, mock);
            case 2596: return st2596(stage, t, c, h, level, mock);
            case 2598: return st2598(stage, t, c, h, level, mock);
            case 2599: return st2599(stage, t, c, h, level, mock);
            case 2600: case 2613: case 2629: return st2600(stage, t, c, h, level, mock); // (2613: 2600's run and its food ask, the ask's size read; 2629: a few points short, no food trip)
            case 2601: return st2601(stage, t, c, h, level, mock);
            case 2602: return st2602(stage, t, c, h, level, mock);
            case 2606: return st2606(stage, t, c, h, level, mock);
            case 2607: return st2607(stage, t, c, h, level, mock);
            case 2611: return st2611(stage, t, c, h, level, mock);
            case 2617: case 2618: case 2622: case 2633: return st2617(stage, t, c, h, level, mock);
            case 2621: return st2621(stage, t, c, h, level, mock);
            case 2620: return st2620(stage, t, c, h, level, mock);
            case 2625: return st2625(stage, t, c, h, level, mock);
            case 2637: return st2637(stage, t, c, h, level, mock);
            case 2636: return st2636(stage, t, c, h, level, mock);
            case 2651: return st2651(stage, t, c, h, level, mock);
            case 2653: case 2656: case 2665: return st2653(stage, t, c, h, level, mock);
            case 2657: return st2657(stage, t, c, h, level, mock);
            case 2664: return st2664(stage, t, c, h, level, mock);
            case 2666: return st2666(stage, t, c, h, level, mock);
            case 2667: return st2667(stage, t, c, h, level, mock);
            case 2668: return st2668(stage, t, c, h, level, mock);
            case 2673: return st2673(stage, t, c, h, level, mock);
            case 2672: return st2672(stage, t, c, h, level, mock);
            case 2677: return st2677(stage, t, c, h, level, mock);
            case 2678: return st2678(stage, t, c, h, level, mock);
            case 2681: return st2681(stage, t, c, h, level, mock);
            case 2684: return st2684(stage, t, c, h, level, mock);
            case 2689: return st2689(stage, t, c, h, level, mock);
            case 2692: return st2692(stage, t, c, h, level, mock);
            case 2697: return st2697(stage, t, c, h, level, mock);
            case 2698: return st2698(stage, t, c, h, level, mock);
            case 2701: return st2701(stage, t, c, h, level, mock);
            case 2702: return st2702(stage, t, c, h, level, mock);
            case 2703: return st2703(stage, t, c, h, level, mock);
            case 2704: return st2704(stage, t, c, h, level, mock);
            case 2705: return st2705(stage, t, c, h, level, mock);
            case 2706: return st2706(stage, t, c, h, level, mock);
            case 2707: return st2707(stage, t, c, h, level, mock);
            case 2708: return st2708(stage, t, c, h, level, mock);
            case 2709: return st2709(stage, t, c, h, level, mock);
            case 2712: return st2712(stage, t, c, h, level, mock);
            case 2718: return st2718(stage, t, c, h, level, mock);
            case 2719: return st2719(stage, t, c, h, level, mock);
            case 2724: return st2724(stage, t, c, h, level, mock);
            case 2727: return st2727(stage, t, c, h, level, mock);
            case 2734: return st2734(stage, t, c, h, level, mock);
            case 2735: return st2735(stage, t, c, h, level, mock);
            case 2741: return st2741(stage, t, c, h, level, mock);
            case 2742: return st2742(stage, t, c, h, level, mock);
            case 2743: return st2743(stage, t, c, h, level, mock);
            case 2750: return st2750(stage, t, c, h, level, mock);
            case 2755: case 2757: return st2755(stage, t, c, h, level, mock);
            case 2756: return st2756(stage, t, c, h, level, mock);
            case 2758: return st2758(stage, t, c, h, level, mock);
            case 2759: return st2759(stage, t, c, h, level, mock);
            case 2760: return st2760(stage, t, c, h, level, mock);
            case 2764: return st2764(stage, t, c, h, level, mock);
            case 2765: return st2765(stage, t, c, h, level, mock);
            case 2766: return st2766(stage, t, c, h, level, mock);
            case 2663: return st2663(stage, t, c, h, level, mock);
            case 2662: return st2662(stage, t, c, h, level, mock);
            case 2652: return st2652(stage, t, c, h, level, mock);
            case 2648: return st2648(stage, t, c, h, level, mock);
            case 2644: return st2644(stage, t, c, h, level, mock);
            case 2643: return st2643(stage, t, c, h, level, mock);
            case 2639: return st2639(stage, t, c, h, level, mock);
            case 2630: return st2630(stage, t, c, h, level, mock);
            case 2626: return st2626(stage, t, c, h, level, mock);
            case 2615: case 2616: return stage[0] == 2616 && t[0] > 15 ? st2616End(stage, t, c, h, level) : st2614(stage, t, c, h, level, mock);
            case 2612: return st2612(stage, t, c, h, level, mock);
            case 2594: return st2594(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    /** Stage 2594 (rehearsal s1-ea5a 12:22:04-12:22:28 on ea5a8fad: a tower to fight from stopped 2 up at 590, 73-74, -252 by night, him 4 off it on his walk to his portal; "tidy.fetch (2 of his temporary blocks at 590, 74, -252 ...): take them up now ~112 s (~6 s there and back, 16 blocks, dark there (light 4) ~67 s ...); leave them for now ~30 s (their worth and the litter; weighed again in a minute)": left, the walk took him off for good, the stub stood in the open). Here: 2 dirt of his stacked on the open ground by night, 20 behind him, his walk 100 on queued, a stray by it: taken up before he goes. In 40 s. */
    private static int s2594T0 = -1; private static net.minecraft.world.entity.monster.Stray s2594S; private static net.minecraft.world.entity.monster.Creeper s2594K;
    private static boolean st2594(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59200, 100, 59400), stub = o.offset(20, 0, 0), far = o.offset(-100, 0, 0); // (20 behind him: past what he takes in passing, in his walk-time tidy's 24, which prices it)
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -112; k <= 32; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2594T0 = -1; c.prefs.put("stay_close", "no"); if (s2594S != null) s2594S.discard(); s2594S = null; if (s2594K != null) s2594K.discard(); s2594K = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        level.setDayTime(18000); if (t[0] % 20 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(140, 40, 40))) if (e != s2594S && e != s2594K) e.discard(); // (the night's own spawns: not this stage's)
        if (s2594T0 < 0) {
            if (!level.isPositionEntityTicking(o) || !level.isPositionEntityTicking(far)) { check(t[0] < 20 * 30, "setup: the chunks not ticking after 30 s"); return true; }
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-106, -2, -6), o.offset(26, 8, 6))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); com.claudemod.entity.life.TempLedger.reset(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); // (armor 8, as live)
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(x);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.setHealth(20); // (his standing order, as live: no next stop for it to wait for) c.getFoodData().setFoodLevel(20);
            for (int y = 0; y < 2; y++) { level.setBlock(stub.above(y), Blocks.DIRT.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, stub.above(y), Blocks.DIRT.defaultBlockState(), Blocks.AIR.defaultBlockState()); } // (his tower's 2 blocks, stopped)
            s2594S = EntityType.STRAY.create(level); BlockPos sp = stub.offset(0, 0, 5); s2594S.moveTo(sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 0, 0); s2594S.setNoAi(true); s2594S.setPersistenceRequired(); level.addFreshEntity(s2594S); s2594K = EntityType.CREEPER.create(level); BlockPos kp = stub.offset(3, 0, -6); s2594K.moveTo(kp.getX() + 0.5, kp.getY(), kp.getZ() + 0.5, 0, 0); s2594K.setNoAi(true); s2594K.setPersistenceRequired(); level.addFreshEntity(s2594K); // (a stray and a creeper by it, as live: the caves round his portal's way full of creepers, a stray 13-19 off him through the fight)
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.currentTask = null; c.tasks.add(new Task.Wait(10, false)); s2594T0 = t[0]; return true; }
        if (t[0] == s2594T0 + 8) { c.setHealth(17); c.getFoodData().setFoodLevel(16); c.tasks.clear(); c.currentTask = null; // (health 17, food 16, as live after the fight at the shaft's top)
            c.dropCurrent = true; c.tasks.add(new Task.GoTo(far, 2)); // (setting off, his armor on him by now: his walk-time tidy asked as he goes, as live; its own tick raced a sprint out of its 24)
            try { var m = com.claudemod.entity.life.TempLedger.class.getDeclaredMethod("tidy", ClaudeEntity.class, ServerLevel.class, boolean.class); m.setAccessible(true); m.invoke(null, c, level, true); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); } }
        if (t[0] < s2594T0 + 8) return true;
        int up = 0; for (int y = 0; y < 2; y++) if (level.getBlockState(stub.above(y)).is(Blocks.DIRT)) up++;
        double off = Math.sqrt(c.blockPosition().distSqr(stub));
        if (up == 0) { if (s2594S != null) s2594S.discard(); if (s2594K != null) s2594K.discard(); c.tasks.clear(); c.dropCurrent = true; c.playerGoal = null; com.claudemod.entity.life.TempLedger.reset(c); pass(stage, t, "his stub in the open taken up by night before his walk off for good, in " + (t[0] - s2594T0) / 20 + " s"); return true; }
        if (off > 48 || t[0] > s2594T0 + 20 * 40) { if (s2594S != null) s2594S.discard(); if (s2594K != null) s2594K.discard(); String l = c.lastSkillLine; c.tasks.clear(); c.dropCurrent = true; c.playerGoal = null; com.claudemod.entity.life.TempLedger.reset(c); check(false, "his 2-block stub left standing in the open by night, him " + (int) off + " off on his walk off for good, " + up + " still up: " + l); }
        return true;
    }
    /** Stage 2598 (rehearsal s1-5c1c 13:45:40-13:46:20 on 5c1c4202: every valuable off pile B picked up, the diamond set, sword and shield; its junk then despawned and the line read "his pile at 110, 37, 73 in the_nether: gone (none of it picked up)"). Here: his pile, a diamond sword he picks up and netherrack he leaves, the netherrack then gone: the pile is collected, not "none of it picked up". In 20 s. */
    private static net.minecraft.world.entity.item.ItemEntity s2598Junk; private static int s2598Got = -1;
    private static boolean st2598(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); s2598Junk = null; s2598Got = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(16))) e.discard();
            var sword = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 3.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)); sword.setNoPickUpDelay(); level.addFreshEntity(sword);
            s2598Junk = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() - 4.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.NETHERRACK, 10)); s2598Junk.setNeverPickUp(); level.addFreshEntity(s2598Junk);
            com.claudemod.entity.life.DeathLog.died(c, level, me, java.util.List.of(sword, s2598Junk));
            c.teleportTo(me.getX() + 3.5, me.getY(), me.getZ() + 0.5); c.fallDistance = 0; return true; // (on the sword: picked up as he lands)
        }
        if (s2598Got < 0 && c.getInventory().countItem(Items.DIAMOND_SWORD) > 0) { s2598Got = t[0]; c.teleportTo(me.getX() + 16.5, me.getY(), me.getZ() + 0.5); } // (off it, as live: 30 off when its junk went)
        if (s2598Got > 0 && t[0] == s2598Got + 120) { try { var f = net.minecraft.world.entity.item.ItemEntity.class.getDeclaredField("age"); f.setAccessible(true); f.setInt(s2598Junk, s2598Junk.lifespan - 2); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); } } // (the junk despawns off his pile, as live)
        var dl = com.claudemod.entity.life.DeathLog.of(c); String st = dl.isEmpty() ? "none" : dl.get(dl.size() - 1).status;
        if (s2598Got > 0 && !st.equals("pending")) { com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); check(st.equals("collected"), "his diamond sword picked up off his pile, its netherrack gone: the pile reads \"" + st + "\""); pass(stage, t, "his pile: " + st); return true; }
        if (t[0] > 10 + 20 * 20) { com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); check(false, "20 s: sword " + (s2598Got > 0 ? "picked up" : "not picked up") + ", the pile " + st); }
        return true;
    }
    /** Stage 2607 (rehearsal s1-2812 15:47:48 on 28129b98: pile B's diamond set, sword and shield all picked up, its junk left lying, its clock out: "his pile at 110, 37, 73 in the_nether: gone (despawned) (310 s loaded; he took netherrack, ..., diamond_sword, ...)"). Here 2598's pile, its netherrack still lying when its clock runs out: collected, what he came for taken. */
    private static net.minecraft.world.entity.item.ItemEntity s2607Junk; private static int s2607Got = -1;
    private static boolean st2607(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); s2607Junk = null; s2607Got = -1; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); c.getInventory().clearContent(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(16))) e.discard();
            var sword = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 3.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)); sword.setNoPickUpDelay(); level.addFreshEntity(sword);
            s2607Junk = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() - 4.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.NETHERRACK, 10)); s2607Junk.setNeverPickUp(); level.addFreshEntity(s2607Junk);
            com.claudemod.entity.life.DeathLog.died(c, level, me, java.util.List.of(sword, s2607Junk));
            c.teleportTo(me.getX() + 3.5, me.getY(), me.getZ() + 0.5); c.fallDistance = 0; return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1); String st = d == null ? "none" : d.status;
        if (s2607Got < 0 && c.getInventory().countItem(Items.DIAMOND_SWORD) > 0) { s2607Got = t[0]; if (d != null) d.loadedTicks = 6150; } // (its clock all but out, the netherrack still lying by him)
        if (s2607Got > 0 && !st.equals("pending")) { boolean junk = s2607Junk.isAlive(); s2607Junk.discard(); com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent();
            check(junk, "setup: the netherrack gone before the clock ran out");
            check(st.equals("collected"), "his diamond sword picked up off his pile, its netherrack left when its clock ran out: the pile reads \"" + st + "\""); pass(stage, t, "his pile: " + st); return true; }
        if (t[0] > 10 + 20 * 20) { s2607Junk.discard(); com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); check(false, "20 s: sword " + (s2607Got > 0 ? "picked up" : "not picked up") + ", the pile " + st); }
        return true;
    }
    /** Stage 2600 (rehearsal s1-5c1c 13:30:51-13:43:05 on 3268b204: up out of the ground on his run, "kit.food (31 food points short ...): fish with a rod -> 3 cooked_cod"; the fish got, and eaten on the way as his hunger fell to 6; "kit.food (37 food points short ...)" at the portal and the run on with 0 meals: "asked for N s ago, this is what came of it"). Stage 2423's run and its food ask up top; the ask's food got and eaten (the same food in him as on him a moment ago): the run asks its food again, short as it is. */
    private static int s2600Ate = -1, s2600Eat = -1;
    private static boolean st2600(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(14100, 60, 9900), pile = o.offset(300, 3, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); s2600Ate = -1; s2600Eat = -1; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] > 4 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 119)); c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 37)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 22)); c.getInventory().add(new ItemStack(Items.SPRUCE_PLANKS, 1)); /* (what he carried live, wip/reh-s1-5c1c.log 13:30: cobble 119, deepslate 37, logs 22, planks 1: the furnace and its fuel on him, priced since stage 2692) */ c.playerGoal = "beat the ender dragon"; c.ironSetMade = true;
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null;
            if (stage[0] != 2629) com.claudemod.entity.life.Atlas.note(c, nl, "fortress", pile.offset(10, -3, 5)); // (2629: no fortress by it, as pile B live)
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st -> new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, st);
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_PICKAXE)), at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.BLAZE_ROD, 1))));
            var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1); d.threat = 3; d.hit = 8;
            for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.WATER.defaultBlockState(), 2); // a pond by him, a rod on him (stage 2423's)
            BlockPos me = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0;
        }
        BlockPos roof = h.absolutePos(new BlockPos(8, 5, 8));
        java.util.function.Predicate<com.claudemod.entity.life.Skills.Step> eats = s0 -> s0 != null && s0.skill().equals("obtain") && new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(s0.target()))).get(net.minecraft.core.component.DataComponents.FOOD) != null;
        if (t[0] == 20) {
            c.setHealth(20); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(2); c.skillQueue.clear(); c.tasks.clear(); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k); com.claudemod.director.Kit.forgetFoodAsk(c);
            for (BlockPos q : BlockPos.betweenClosed(roof.offset(-2, 0, -2), roof.offset(2, 0, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); c.tasks.add(new Task.Wait(400, false)); // on his way to the portal, the rock over him
        }
        if (t[0] == 60) for (BlockPos q : BlockPos.betweenClosed(roof.offset(-2, 0, -2), roof.offset(2, 0, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // and out of it
        if (t[0] > 60 && t[0] < 160 && s2600Ate < 0 && (eats.test(c.lastStep) || c.skillQueue.stream().anyMatch(eats))) s2600Ate = t[0] - 60;
        if (stage[0] == 2629 && t[0] == 61) { // Stage 2629 (rehearsal s1-34fe 22:53:18 on 34fedb18: "46 food points toward it ..., the run takes 49": "on as he is ~139 s (... then ~3 food points got in the Nether ~125 s)", food first ~50 s, a fishing trip at dusk that looped with his shelter). Up out of the ground on his run, less than a meal short of it: on with the run, no food trip for it
            var dl = com.claudemod.entity.life.DeathLog.of(c); double need = com.claudemod.entity.life.Decide.runTrip(c, level, dl.get(dl.size() - 1)).need(); double cod = 1 + 6; // (a cooked cod eaten at 19: 1 + its saturation; Food.worth on the fix)
            int k = (int) Math.max(0, Math.floor((need - 18 - 1) / cod)); c.getInventory().add(new ItemStack(Items.COOKED_COD, k)); level.setDayTime(12600); // (as live: 22:53:18, tick 12550, the first spawns 31 s off) c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0); c.skillQueue.clear(); c.tasks.clear(); c.lastStep = null; c.attempts.counters.remove("recoverGear"); for (String k0 : new String[] {"runFoodAsk", "runUnder"}) c.attempts.counters.remove(k0);
            double shortP = need - 18 - k * cod; String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); String q = c.skillQueue.toString(); boolean food = c.skillQueue.stream().anyMatch(eats);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; c.ironSetMade = false; com.claudemod.entity.life.DeathLog.reset(c); for (String k0 : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k0); level.setDayTime(6000);
            for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState(), 2);
            check(shortP > 0 && shortP <= cod, "setup: not under a meal short (" + shortP + ")");
            check(!food, Math.round(shortP) + " food points short of the run, under a cooked cod: a food trip first (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
            pass(stage, t, Math.round(shortP) + " short: on with the run: " + (r.length() > 120 ? r.substring(0, 120) : r)); return true; }
        if (stage[0] == 2613 && (s2600Ate >= 0 || t[0] == 160)) { // Stage 2613 (rehearsal s1-5c1c 13:30:51 / s1-2812 15:28:16: "kit.food (31 food points short ...): fish with a rod -> 3 cooked_cod", the 3 eaten at 19 as he eats, each adding 1 + its 6 saturation: 21 of the 31). The ask's food, eaten as he eats it (at 19, his saturation gone), covers what the run's short of
            double shortP = com.claudemod.director.Kit.foodShort(c); var ask = c.skillQueue.stream().filter(eats).findFirst().orElse(eats.test(c.lastStep) ? c.lastStep : null);
            var it = ask == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(ask.target())); var f = it == null ? null : new ItemStack(it).get(net.minecraft.core.component.DataComponents.FOOD);
            double each = f == null ? 0 : Math.min(20, 19 + f.nutrition()) - 19 + Math.min(20, f.saturation()), got = ask == null ? 0 : ask.count() * each; String q = c.skillQueue.toString();
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; c.ironSetMade = false; com.claudemod.entity.life.DeathLog.reset(c); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k);
            for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState(), 2);
            check(ask != null, "setup: no food asked up top (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
            check(got >= shortP - 0.5, "the run " + Math.round(shortP) + " food points short: asked " + ask.count() + " " + ask.target() + ", eaten as he eats (at 19) " + Math.round(got) + " of it");
            pass(stage, t, "short " + Math.round(shortP) + ", asked " + ask.count() + " " + ask.target() + " = " + Math.round(got) + " as he eats them"); return true; }
        if (s2600Ate >= 0 && s2600Eat < 0 || t[0] == 160 && s2600Eat < 0) { s2600Eat = t[0]; c.skillQueue.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; // the ask's fish got: 3 cooked cod, two of them eaten as his hunger slips under full (the user's rule), one left on him
            c.getInventory().add(new ItemStack(Items.COOKED_COD, 3)); c.getFoodData().setFoodLevel(19); c.getFoodData().setSaturation(0); c.tasks.add(new Task.Eat(Items.COOKED_COD)); }
        if (s2600Eat > 0 && t[0] == s2600Eat + 40) { c.getFoodData().setFoodLevel(19); c.getFoodData().setSaturation(0); c.tasks.add(new Task.Eat(Items.COOKED_COD)); }
        if (s2600Eat > 0 && t[0] == s2600Eat + 80) {
            int ate = s2600Ate; c.skillQueue.clear(); c.tasks.clear(); c.lastStep = null; c.attempts.counters.remove("recoverGear"); int left = c.getInventory().countItem(Items.COOKED_COD);
            var dl = com.claudemod.entity.life.DeathLog.of(c); double need = com.claudemod.entity.life.Decide.runTrip(c, nl, dl.get(dl.size() - 1)).need();
            c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation((float) Math.max(0, Math.min(20, need - 3 - 20 - com.claudemod.director.Kit.carried(c)))); // (in him and on him 3 short of the run, as at the portal: "44 food points on him (hunger 20, 1 meal(s)), the run takes 47", rehearsal s1-2812 15:33:18)
            check(left == 1, "setup: two of the 3 cod eaten, " + left + " left");
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); String after = c.skillQueue.toString(); boolean again = c.skillQueue.stream().anyMatch(eats);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; c.ironSetMade = false; com.claudemod.entity.life.DeathLog.reset(c); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k);
            for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState(), 2);
            check(ate >= 0, "setup: up out of the ground on his run, no food asked first");
            check(again, "its food got, two eaten, 1 meal on him and 3 short of the run counting what's in him: on with the run, no food asked again (" + r + "; queue " + (after.length() > 300 ? after.substring(0, 300) : after) + ")");
            pass(stage, t, "the run's food got and eaten: asked again: " + (after.length() > 200 ? after.substring(0, 200) : after));
        }
        return true;
    }
    /** Stage 2612 (rehearsal s1-2812 15:38:07-15:39:46 on 28129b98: on his way to portal #7, night, 0 meals, "his cobblestone pillar from 571, 10, -248 (45 block(s), its top 37 up): a tower of 34 beside it", an old pillar of his (958 min) taken down, ~90 s). Here: on his run at night with no meal, his old pillar 30 tall 6 off, its top asked for: no tower up to it now, it stays on his list. */
    private static int s2612High = Integer.MIN_VALUE; private static String s2612Night;
    private static boolean st2612(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), p = me.offset(6, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); s2612High = Integer.MIN_VALUE; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-6, 0, -6), me.offset(14, 34, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(18000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(48))) e.discard();
            com.claudemod.entity.life.TempLedger.reset(c); c.pillarBlocks.clear();
            for (int y = 0; y <= 30; y++) { BlockPos q = p.above(y); level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(18); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
            c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1); // on his run
            c.tasks.add(new Task.Break(p.above(30))); return true;
        }
        s2612High = Math.max(s2612High, c.getBlockY());
        if (t[0] == 10 + 20 * 15) {
            boolean tower = c.tasks.stream().anyMatch(x -> x instanceof Task.Pillar) || c.currentTask instanceof Task.Pillar || s2612High > me.getY() + 1; int high = s2612High - me.getY(); boolean standing = level.getBlockState(p.above(30)).is(Blocks.COBBLESTONE);
            check(!tower, "on his run at night with no meal: a tower up to his old pillar's top 30 up (" + high + " up)");
            s2612Night = standing ? "his old pillar left on his list for now, standing" : "night: gone";
            c.tasks.clear(); c.dropCurrent = true; c.lastStep = null; level.setDayTime(6000); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.attempts.any.clear(); s2612High = Integer.MIN_VALUE;
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.add(new Task.Break(p.above(30))); // by day, fed, no run on: the same top asked for
        }
        if (t[0] == 10 + 20 * 45) {
            int high = s2612High - me.getY(); c.tasks.clear(); c.dropCurrent = true; for (int y = 0; y <= 34; y++) level.setBlock(p.above(y), Blocks.AIR.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.reset(c);
            check(high >= 10, "by day, fed, no run on: his old pillar not taken down (" + high + " up at most)");
            pass(stage, t, s2612Night + "; by day his tower went " + high + " up for it"); }
        return true;
    }
    /** Stages 2615, 2616 (rehearsal s1-d779 17:06:41-17:08:50 on d7793198, by his house: a 2-block walk to his chest got "the made way": his table at 389, 69, -258 dug, 389, 68, -258 bridged; "his block at 389, 68, -258: his build at 388, 69, -257 between, left for a way round", then left as litter; the table "stays where it is: not one set down for now" by repocketTable and "stands in none of his builds" by doBreak). (2614, the walker pricing his yard's puts, not made: no way round existed there, the hole in front of his door under his door table, and his yard's digs and every put are priced already: route.yard_dig_s, path.put_bridge.) 2615: setting off, his block put down for now at the surface past his chest: it comes up. 2616: his table set down for now by him is his to take up for both readers, and so is a loose one in his yard in none of his builds (litter, the user 12-15), off his for-now list. */
    private static boolean st2614(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); // (no owner's build round him: the stage reads his own rules)
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-8, 0, -8), me.offset(14, 6, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(32))) e.discard();
            c.house = null; c.projectOrigin = me.immutable(); // (no house going up: its scaffold rule aside)
            com.claudemod.entity.life.TempLedger.reset(c); c.storageChests.clear(); c.myStations.clear(); c.tempStations.clear(); c.notches.clear();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.IRON_SHOVEL)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; return true;
        }
        if (t[0] != 15) return true;
        String out;
        if (stage[0] == 2615) {
            BlockPos chest = me.offset(1, 0, 0), x = me.offset(3, -1, 0); level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3); c.storageChests.add(chest.immutable());
            for (int k = 0; k <= 2; k++) level.setBlock(x.below(k), Blocks.AIR.defaultBlockState(), 2); level.setBlock(x.below(3), Blocks.GRASS_BLOCK.defaultBlockState(), 2); // a hole 3 deep in his yard, bridged at its top, as by his door
            level.setBlock(x.above(3), Blocks.SPRUCE_STAIRS.defaultBlockState(), 2); // an eave over it, as over his door: no sky, still the surface
            level.setBlock(x, Blocks.COBBLESTONE.defaultBlockState(), 2); c.currentTask = new Task.Place(x, Items.COBBLESTONE); com.claudemod.entity.life.TempLedger.placed(c, level, x, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null;
            var e0 = com.claudemod.entity.life.TempLedger.entry(c, x); if (e0 != null) e0.triedAt = -1;
            c.tasks.clear(); c.tasks.add(new Task.GoTo(me.offset(-60, 0, 0), 1.5)); boolean took = false;
            try { var m = com.claudemod.entity.life.TempLedger.class.getDeclaredMethod("leaving", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); took = (boolean) m.invoke(null, c, level); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
            boolean queued = c.tasks.contains(new Task.Break(x)); String q = String.valueOf(c.tasks);
            try { var e1 = com.claudemod.entity.life.TempLedger.entry(c, x); String dbg = "ground " + c.onGround() + ", why " + (e1 == null ? "-" : e1.why);
                for (String mn : new String[] {"handy", "doneWith", "takeable"}) for (var m : com.claudemod.entity.life.TempLedger.class.getDeclaredMethods()) if (m.getName().equals(mn) && (m.getParameterCount() == 5 && mn.equals("handy") || m.getParameterCount() == 4 && mn.equals("doneWith") || m.getParameterCount() == 3 && mn.equals("takeable"))) { m.setAccessible(true);
                    Object r = mn.equals("handy") ? m.invoke(null, c, level, e1, c.blockPosition(), c.getEyePosition()) : mn.equals("doneWith") ? m.invoke(null, c, level, e1, false) : m.invoke(null, c, level, e1); dbg += ", " + mn + " " + r; }
                q += " [" + dbg + (e1 == null ? "" : ", blocked " + e1.blocked) + "]"; } catch (ReflectiveOperationException ex) { q += " [" + ex + "]"; }
            level.setBlock(chest, Blocks.AIR.defaultBlockState(), 3); c.storageChests.clear();
            check(com.claudemod.entity.life.TempLedger.has(c, x), "setup: his block not on his ledger");
            check(queued, "setting off, his block put down for now at the surface 3 off, his chest between: left standing (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
            out = "his block comes up as he sets off";
        } else {
            BlockPos tbl = me.offset(2, 0, 0), base = me.offset(-2, 0, 0), other = me.offset(-6, 0, 3); level.setBlock(other, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.myStations.add(other.immutable()); // his base's own table
            level.setBlock(tbl, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.currentTask = new Task.Place(tbl, Items.CRAFTING_TABLE); com.claudemod.entity.life.TempLedger.placed(c, level, tbl, Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null; // his table set down for now
            boolean booked = c.tempStations.contains(tbl);
            boolean asked = false; try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("repocketTable", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); m.invoke(null, c, level); asked = c.tasks.contains(new Task.Break(tbl)); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
            level.setBlock(base, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.currentTask = new Task.Place(base, Items.CRAFTING_TABLE); com.claudemod.entity.life.TempLedger.placed(c, level, base, Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null;
            c.tempStations.remove(base); // (as live: set down for now by his base, then off his for-now list as his base's (pickUpTempStations), still on his ledger)
            String p1 = placeOf(c, level, tbl), p2 = placeOf(c, level, base); check(booked && com.claudemod.entity.life.TempLedger.has(c, base), "setup: his tables not booked for now");
            c.tasks.clear(); c.dropCurrent = true; c.tasks.add(new Task.Break(base)); // a dig asks for it
            out = p1 + "/" + p2 + "/" + asked;
            s2616 = new Object[] {p1, p2, asked};
        }
        if (stage[0] != 2616) { c.tasks.clear(); c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c); c.house = null; c.projectOrigin = null; pass(stage, t, out); }
        return true;
    }
    private static Object[] s2616;
    private static String placeOf(ClaudeEntity c, ServerLevel level, BlockPos p) { try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("stationPlace", ClaudeEntity.class, ServerLevel.class, BlockPos.class); return String.valueOf(m.invoke(null, c, level, p)); } catch (ReflectiveOperationException e) { return "none (main)"; } } // (main has no stationPlace: read by reflection)
    static boolean st2616End(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), tbl = me.offset(2, 0, 0), base = me.offset(-2, 0, 0);
        if (t[0] < 15 + 60) return true;
        boolean standing = level.getBlockState(base).is(Blocks.CRAFTING_TABLE) && !com.claudemod.director.ClaudeLife.stationPickup(base); Object[] s = s2616; // (taken up: doBreak's own word, whatever a build of the owner's round it says after)
        c.tasks.clear(); c.dropCurrent = true; level.setBlock(tbl, Blocks.AIR.defaultBlockState(), 3); level.setBlock(base, Blocks.AIR.defaultBlockState(), 3); level.setBlock(me.offset(-6, 0, 3), Blocks.AIR.defaultBlockState(), 3); c.myStations.clear(); c.tempStations.clear(); com.claudemod.entity.life.TempLedger.reset(c); c.house = null; c.projectOrigin = null;
        check((boolean) s[2], "his table set down for now 2 off, him by it: repocketTable left it (" + s[0] + ")");
        check(!standing && !"base".equals(s[1]), "a dig asked for his loose table in his yard, in none of his builds, off his for-now list (" + s[1] + "): it stays as his base's (the user 12-15: a table blocking his door is litter)");
        pass(stage, t, "his for-now table taken up, the loose one in his yard too (" + s[0] + "/" + s[1] + ")"); return true;
    }
    /** Stage 2626 (rehearsal s1-2142 21:17:42 on 2142a514: "put down crafting_table at 360, 64, -247 (craft table): ... task Break[pos=360,63,-247]", his table set down on the furnace he was about to break, floating once it was gone). Here him on a block in a hole, his furnace beside him on another, its top the only dry cell in reach, its break his task: no table on it. */
    private static boolean st2626(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), fur = me.offset(1, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] != 10) return true;
        ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-5, -3, -5), me.offset(5, 3, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(me.below(), Blocks.STONE.defaultBlockState(), 2); level.setBlock(fur.below(), Blocks.STONE.defaultBlockState(), 2); level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3);
        c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE));
        c.currentTask = new Task.Break(fur.immutable()); BlockPos at = com.claudemod.director.ClaudeLife.testPlaceNextTo(c, level, Items.CRAFTING_TABLE); c.currentTask = null;
        boolean onIt = fur.above().equals(at); for (BlockPos q : new BlockPos[] {fur, fur.above(), me.below(), fur.below()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 3); c.getInventory().clearContent();
        check(!onIt, "his table set down on the furnace he's about to break, at " + at);
        pass(stage, t, "no table on the block he's breaking: " + at); return true;
    }
    /** Stage 2630 (rehearsal s1-34fe 23:03:05-43 on 34fedb18: off to his piles with 35 logs, fish, two rods, three furnaces and three stone picks on him, only his valuables stored ("first my valuables into my storage"), 5 free slots at pile B; there "pack full for what he came for: 2 dirt ... 1 fishing_rod thrown out", his body took the pile's junk, and its diamond chestplate, leggings, helmet and shield despawned). 2630: before the portal on a pile run, the pack's store makes room for the piles' stacks of what the run doesn't need. */
    private static void s2630Pack(ClaudeEntity c) {
        c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.TORCH, 14));
        for (int k = 0; k < 3; k++) { c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.FURNACE)); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); } c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
        c.getInventory().add(new ItemStack(Items.ROTTEN_FLESH, 22)); c.getInventory().add(new ItemStack(Items.PUFFERFISH, 3)); c.getInventory().add(new ItemStack(Items.COD, 4)); c.getInventory().add(new ItemStack(Items.SALMON, 4)); // (what his pack held live, all of it what his pack keeps: logs, planks, food, tools, stations, stone)
        boolean logs = true; while (s2630Free(c) > 2) { c.getInventory().add(new ItemStack(logs ? Items.SPRUCE_LOG : Items.SPRUCE_PLANKS, 64)); logs = !logs; }
    }
    private static boolean st2630(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), chest = me.offset(2, 0, 0), np = new BlockPos(14600, 63, 9900);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, 0, -4), me.offset(6, 3, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(16), e -> !(e instanceof ServerPlayer))) e.discard();
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; s2630Pack(c);
            {
                level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3); c.storageChests.clear(); c.storageChests.add(chest.immutable());
                java.util.List<net.minecraft.world.entity.item.ItemEntity> drops = new java.util.ArrayList<>(); for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS, Items.SHIELD, Items.BUCKET, Items.ARROW, Items.COAL, Items.QUARTZ, Items.NETHERRACK, Items.CRIMSON_STEM, Items.TORCH, Items.BOW, Items.FLINT_AND_STEEL, Items.WARPED_FUNGUS, Items.SHROOMLIGHT, Items.BLACKSTONE, Items.MAGMA_BLOCK, Items.GOLD_INGOT, Items.OBSIDIAN}) drops.add(new net.minecraft.world.entity.item.ItemEntity(nl, np.getX() + 0.5, np.getY(), np.getZ() + 0.5, new ItemStack(it)));
                com.claudemod.entity.life.DeathLog.died(c, nl, np, drops); // his pile in the Nether, 20 stacks, its clock stopped there
                try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("stashForTrip", ClaudeEntity.class, ServerLevel.class, com.claudemod.entity.life.Skills.Step.class); m.setAccessible(true); m.invoke(null, c, level, new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
                c.skillQueue.removeIf(s0 -> s0.skill().equals("enter_portal")); String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "store", "", 1); s2630Said = r; return true;
            }
        }
        if (t[0] < 10 + 20 * 12) return true;
        int free = s2630Free(c);
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); com.claudemod.entity.life.DeathLog.reset(c); c.storageChests.clear(); level.setBlock(chest, Blocks.AIR.defaultBlockState(), 3);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(16))) e.discard();
        check(free >= 15, "off to his piles' 20 stacks with his pack full of logs, planks, spares and odds: " + free + " free after the store (" + s2630Said + ")"); pass(stage, t, free + " free for his piles");
        return true;
    }
    private static String s2630Said;
    /** Stage 2643 (rehearsal s1-ca26 02:41:05-02:42:39 on ca268ceb: "cover.dig_in (weak kit, 1 hostile(s), health 5, armor 6, night)", 23 s shut in to 18 HP with a wooden sword, 5 diamonds and 23 logs on him, out with the wooden sword, and "made a diamond_sword for the fight" 70 s later in the fight itself). Shut in for want of a weapon, with what makes one on him: the sword is made in the hole. */
    private static boolean st2643(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); s2643Shut = -1; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(18000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND, 5)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 23)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 5)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE));
            c.setHealth(5); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90);
            BlockPos zc = me.offset(7, 0, 0); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == 2) level.setBlock(zc.offset(dx, dy, dz), Blocks.GLASS.defaultBlockState(), 3); // (a zombie 7 off that he sees and hears, as live, caged: the hold is the cover's own)
            var z = EntityType.ZOMBIE.create(level); z.moveTo(zc.getX() + 0.5, zc.getY(), zc.getZ() + 0.5, 90, 0); z.setPersistenceRequired(); level.addFreshEntity(z);
            return true;
        }
        c.nextPlanTick = c.tickCount + 20 * 600;
        boolean proper = c.getInventory().contains(st0 -> st0.getItem() instanceof net.minecraft.world.item.SwordItem && !st0.is(Items.WOODEN_SWORD)), shut = c.getBlockY() <= me.getY() - 2; // (down in his cover's hole, two down and a lid)
        if (shut && s2643Shut < 0) s2643Shut = t[0];
        if (t[0] < 10 + 20 * 160 && !(s2643Shut > 0 && t[0] > s2643Shut + 20 * 12)) return true;
        String inv = String.valueOf(c.getInventory().items.stream().filter(s0 -> !s0.isEmpty()).map(s0 -> s0.getItem().toString()).toList());
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); level.setDayTime(6000); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(7 + dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
        check(s2643Shut > 0, "setup: never shut in for want of a weapon (" + inv + ")");
        check(proper, "shut in 12 s (from t " + s2643Shut + " to " + t[0] + ") for want of a weapon, a wooden sword, 5 diamonds and 23 logs on him: no better sword made in the hole, the one the fight made 70 s later live (" + inv + ")");
        pass(stage, t, "the sword made in his cover: " + inv); return true;
    }
    private static int s2643Shut = -1;
    /** Stage 2644 (rehearsal s1-ca26 02:44:09-13 on ca268ceb: up his shaft under a frozen lake, "sand over 364, 51, -257 comes down into it", then "gravel at 364, 49, -257 coming down by him: nowhere clear to step, holding still", 7 HP of inWall in 3 s). In a one-wide shaft, gravel comes down into him: dug out as it lands, never held still in it. */
    private static boolean st2644(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); s2644Low = 20; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(16), e -> !(e instanceof ServerPlayer))) e.discard();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 20; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2 | 16); // a one-wide shaft, rock all round
            for (int dy = 0; dy <= 2; dy++) level.setBlock(me.above(dy), Blocks.AIR.defaultBlockState(), 2 | 16);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.TORCH, 14)); // (14 torches on him, as live)
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            return true;
        }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) { for (int dy = 3; dy <= 8; dy++) level.setBlock(me.above(dy), dy % 3 == 0 ? Blocks.SAND.defaultBlockState() : Blocks.GRAVEL.defaultBlockState(), 3); return true; } // the gravel over his shaft comes down (its fall tick scheduled as it's set on air)
        if (t[0] > 20) s2644Low = Math.min(s2644Low, c.getHealth());
        if (t[0] < 20 + 20 * 14) return true;
        boolean buried = !level.getBlockState(BlockPos.containing(c.getEyePosition())).getCollisionShape(level, BlockPos.containing(c.getEyePosition())).isEmpty(); float low = s2644Low;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 20; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(16), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.setHealth(20);
        check(!buried && low >= 17, "a lake bed's sand and gravel, 6 deep, down his one-wide shaft onto him: " + (buried ? "still buried" : "out") + ", lowest health " + low + " (held still in it)");
        pass(stage, t, "dug out of the gravel, lowest " + low); return true;
    }
    private static float s2644Low = 20;
    /** Stage 2663 (rehearsal s1-595a 08:49:56-08:50:40 on 595a6015: "obtain cooked_salmon x2 -> to get 2 cooked_salmon: collect salmon 2, smelt cooked_salmon 2 (fetching from my chests: 2 spruce_log at 384, 69, -250, 4 blocks off)", then "smelt cooked_salmon x2 -> failed: no fuel (coal, charcoal, logs or planks)" three times, and off on his run with 0 meals). Raw salmon on him, no fuel, 2 logs in his chest 4 off and his furnace by it: the salmon cooked. */
    private static boolean st2663(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6)), chest = me.offset(4, 0, 0), fur = me.offset(4, 0, 2);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; com.claudemod.entity.life.ChestLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.SALMON, 2)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16));
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3); if (level.getBlockEntity(chest) instanceof net.minecraft.world.Container box) box.setItem(0, new ItemStack(Items.SPRUCE_LOG, 2));
            level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3); c.storageChests.clear(); c.storageChests.add(chest.immutable()); c.myStations.add(fur.immutable()); c.myStations.add(chest.immutable());
            com.claudemod.entity.life.ChestLedger.look(c, level, chest); com.claudemod.entity.life.ChestLedger.look(c, level, fur);
            return true;
        }
        if (t[0] == 20) { s2663Said = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "smelt", "cooked_salmon", 2); return true; }
        if (t[0] < 20 + 20 * 40 && c.getInventory().countItem(Items.COOKED_SALMON) < 2) return true;
        int cooked = c.getInventory().countItem(Items.COOKED_SALMON); String said = s2663Said;
        level.setBlock(chest, Blocks.AIR.defaultBlockState(), 3); level.setBlock(fur, Blocks.AIR.defaultBlockState(), 3); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.storageChests.clear(); c.myStations.clear(); com.claudemod.entity.life.ChestLedger.reset(c);
        check(cooked >= 2, "2 raw salmon on him, no fuel, 2 logs in his chest 4 off: " + cooked + " cooked in 40 s (\"" + said + "\")");
        pass(stage, t, cooked + " cooked salmon: " + said); return true;
    }
    private static String s2663Said;
    /** Stage 2666 (rehearsal s1-d195 09:50:28-31 on d195d619: his for-now table at 358, 63, -292 set down for a craft, taken back up by ClaudeLife.repocketTable, set down there again by WorkGoal.doBoat for a boat, then "Break 358, 63, -292 asked by ClaudeLife.repocketTable:1617: refused, the cell is ruled solid", left by the lake, LITTER). The same table cell set down, taken up, set down by another of his systems for a craft, and taken up again: let in, for a table and for a furnace. */
    private static boolean st2666(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6)), p = me.offset(1, 0, 0), q = me.offset(-1, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Gate.reset(c); c.tempStations.clear(); }
        if (t[0] < 10) return true;
        c.nextPlanTick = c.tickCount + 20 * 600; c.tasks.clear(); c.skillQueue.clear();
        if (t[0] == 10) { ClaudeBodyTest.flatBox(h); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); return true; }
        java.util.function.BiFunction<BlockPos, net.minecraft.world.level.block.Block, String> cycle = (cell, blk) -> {
            String[][] steps = {{"put", "ClaudeLife.ensureCraftingTable:10630"}, {"dig", "ClaudeLife.repocketTable:1617"}, {"put", "WorkGoal.doBoat:9792"}};
            for (String[] s : steps) { Task task = s[0].equals("put") ? new Task.Place(cell.immutable(), blk.asItem()) : new Task.Break(cell.immutable()); com.claudemod.entity.ClaudeEntity.ORIGIN.put(task, s[1]);
                if (!com.claudemod.entity.life.Gate.admits(c, task)) return "refused at " + s[0] + " by " + s[1];
                com.claudemod.entity.life.Gate.started(c, task, null); level.setBlock(cell, s[0].equals("put") ? blk.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3); com.claudemod.entity.life.Gate.ended(c, task, "done");
                if (s[0].equals("put") && !c.tempStations.contains(cell)) c.tempStations.add(cell.immutable()); }
            var take = new Task.Break(cell.immutable()); com.claudemod.entity.ClaudeEntity.ORIGIN.put(take, "ClaudeLife.repocketTable:1617");
            return com.claudemod.entity.life.Gate.admits(c, take) ? "let in" : "refused: " + com.claudemod.entity.life.Gate.ruledSolid(c, cell); };
        if (t[0] == 20) { String a = cycle.apply(p, Blocks.CRAFTING_TABLE), b = cycle.apply(q, Blocks.FURNACE);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3); level.setBlock(q, Blocks.AIR.defaultBlockState(), 3); c.tempStations.clear(); com.claudemod.entity.life.Gate.reset(c);
            check(a.equals("let in"), "his for-now table set down, taken up, set down for a boat, its take-up: " + a);
            check(b.equals("let in"), "his for-now furnace the same: " + b);
            pass(stage, t, "table " + a + ", furnace " + b); return true; }
        return true;
    }
    /** Stage 2664 (rehearsal s1-595a 08:52:05-08:58:20 on 595a6015: "2 rabbit(s) seen at 540, 71, -218", then kit.food "the animals I saw at 540, 71, -218 ~165 s (2 of the herd seen there, 71 off) -> 3 cooked_beef": 71 back and up top, "collect beef x3 -> failed: no cow within 48", ~4 min of his run for nothing). The herd he saw last was 2 rabbits 70 off, his kit short of food: never cooked beef asked of them. */
    private static boolean st2664(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(48), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getFoodData().setFoodLevel(6); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            var rb = EntityType.RABBIT.create(level); rb.moveTo(me.getX() + 3.5, me.getY(), me.getZ() + 0.5, 0, 0); var rb2 = EntityType.RABBIT.create(level); rb2.moveTo(me.getX() + 4.5, me.getY(), me.getZ() + 1.5, 0, 0); rb.setNoAi(true); rb2.setNoAi(true); level.addFreshEntity(rb); level.addFreshEntity(rb2);
            return true;
        }
        if (t[0] >= 12 && t[0] < 50) { c.setYRot(-90); c.setYHeadRot(-90); c.setXRot(10); if (t[0] % 10 == 0) { com.claudemod.entity.life.Perception.lookNow(c); com.claudemod.director.ClaudeLife.noteAnimals(c, level); } return true; } // (he sees the 2 rabbits: the herd he knows of)
        if (t[0] == 50) { for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.animal.Rabbit.class, new net.minecraft.world.phys.AABB(me).inflate(48))) e.discard(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5 - 70 + 70); c.teleportTo(me.getX() + 70.5, me.getY(), me.getZ() + 0.5); return true; } // (70 off them now, out of sight)
        if (t[0] < 60) return true;
        c.getInventory().add(new ItemStack(Items.COOKED_COD, 6)); c.tickCount += 100; var ask = com.claudemod.director.Kit.foodAsk(c); /* (past the ask's 2 s memo) */ BlockPos ka = com.claudemod.director.ClaudeLife.knownAnimals(c); // (6 cod on him: a few meals short, as live, the herd an option)
        c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.getFoodData().setFoodLevel(20);
        check(ka != null, "setup: the 2 rabbits not remembered");
        String said = com.claudemod.director.Kit.foodSaidTest(c); int i0 = said.indexOf("the animals I saw"); String opt = i0 < 0 ? "(none)" : said.substring(i0, Math.min(said.length(), said.indexOf(";", i0) < 0 ? said.length() : said.indexOf(";", i0)));
        check(!opt.matches("(?s).*the animals I saw at [^;]*~[0-9]+ s.*") || !said.contains("the animals I saw") || opt.contains(" out "), "the herd he saw was 2 rabbits 70 off: priced as meat to be had (" + opt + "; " + (said.length() > 200 ? said.substring(said.length() - 200) : said) + ")");
        pass(stage, t, "the animals he saw: " + opt + " | " + (said.length() > 400 ? said.substring(0, 400) : said)); return true;
    }
    /** Stage 2662 (rehearsal s1-595a 09:06:13 on 595a6015: pile C abandoned ("looked: worth ~4074 s, the run ~5710 s"), then "going to get my stuff back (41 stacks at 110, 37, 73), keeping it (4m39s left on them ...)": pile B's 36 stacks and C's, read as B's with C's younger clock; he went for C's things and B's diamond set and sword despawned on their own 2m00s). Two piles 20 apart, the younger given up: the older one's things are its own, never the other's. */
    private static boolean st2662(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pb = me.offset(2, 0, 2), pc = me.offset(12, 0, 12);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            java.util.List<net.minecraft.world.entity.item.ItemEntity> b = new java.util.ArrayList<>(), cc = new java.util.ArrayList<>();
            for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.DIAMOND_BOOTS}) b.add(new net.minecraft.world.entity.item.ItemEntity(level, pb.getX() + 0.5, pb.getY(), pb.getZ() + 0.5, new ItemStack(it)));
            for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.SNOWBALL, Items.CHARCOAL, Items.STONE_SWORD}) cc.add(new net.minecraft.world.entity.item.ItemEntity(level, pc.getX() + 0.5, pc.getY(), pc.getZ() + 0.5, new ItemStack(it)));
            for (var e : b) { e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(32767); level.addFreshEntity(e); } for (var e : cc) { e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(32767); level.addFreshEntity(e); }
            com.claudemod.entity.life.DeathLog.died(c, level, pb, b); com.claudemod.entity.life.DeathLog.died(c, level, pc, cc);
            var dl = com.claudemod.entity.life.DeathLog.of(c); com.claudemod.entity.life.DeathLog.abandon(c, dl.get(dl.size() - 1), "looked: worth ~0 s, the run ~41 s"); // (pile C given up, its junk lying)
            return true;
        }
        if (t[0] < 20) return true;
        var dl = com.claudemod.entity.life.DeathLog.of(c); var dB = dl.get(dl.size() - 2); var its = com.claudemod.entity.life.DeathLog.itemsOf(c, level, dB);
        String what = String.valueOf(its.stream().map(i -> i.getItem().getItem().toString()).toList()); boolean mixed = its.stream().anyMatch(i -> i.getItem().is(Items.SNOWBALL) || i.getItem().is(Items.CHARCOAL) || i.getItem().is(Items.STONE_SWORD));
        com.claudemod.entity.life.DeathLog.reset(c); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
        check(!mixed, "pile B 14 from pile C, C given up: B's things read with C's (" + what + ")");
        pass(stage, t, "pile B's own: " + what); return true;
    }
    /** Stage 2657 (rehearsal s1-2a37 06:38:21 on 2a37adc3: "off to collect: 9 of his temporary blocks round him back up first: [... cobblestone (nerd-pole) at 390, 70, -262 ...]", 390, 70 and 390, 69 taken, the top at 390, 71, -262 not on the list (out of his sight from where he stood) and left floating by his house to the run's end). His 3-high nerd-pole 5 off, its top out of his sight: never its lower blocks taken from under it. */
    private static boolean st2657(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(3, 2, 6)), col = me.offset(5, 0, 0), wall = me.offset(3, 2, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setYRot(-90);
            level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3); // (his house's eave between him and the pole's top, as live)
            c.lastStep = new com.claudemod.entity.life.Skills.Step("smelt", "iron_ingot", 6); c.currentTask = new Task.Pillar(3);
            for (int dy = 0; dy <= 2; dy++) { level.setBlock(col.above(dy), Blocks.COBBLESTONE.defaultBlockState(), 3); com.claudemod.entity.life.TempLedger.placed(c, level, col.above(dy), Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); }
            c.currentTask = null; c.dropCurrent = true; return true;
        }
        if (t[0] == 10 + 20 * 3) { c.lastStep = new com.claudemod.entity.life.Skills.Step("collect", "logs", 4); com.claudemod.entity.life.TempLedger.stepStart(c, level, "collect"); return true; } // (off to collect: his blocks round him back up first)
        if (t[0] < 10 + 20 * 15) return true;
        boolean floating = !level.getBlockState(col.above(2)).isAir() && level.getBlockState(col.above(1)).isAir() || !level.getBlockState(col.above(1)).isAir() && level.getBlockState(col).isAir();
        String cells = level.getBlockState(col).getBlock().getName().getString() + " / " + level.getBlockState(col.above()).getBlock().getName().getString() + " / " + level.getBlockState(col.above(2)).getBlock().getName().getString();
        for (int dy = 0; dy <= 2; dy++) level.setBlock(col.above(dy), Blocks.AIR.defaultBlockState(), 3); level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); com.claudemod.entity.life.TempLedger.reset(c);
        check(!floating, "his nerd-pole 5 off, its top out of his sight: taken from under it, a block of his left floating (bottom up: " + cells + ")");
        pass(stage, t, "the pole: " + cells); return true;
    }
    /** Stage 2653 (World 21's start save: pile C's diamond chestplate mid-fall at 85.4, 47.7, 45.5 from the pile's spot at 89, 51, 47, to come to rest at 83, 35, 44 on nylium over lava, 16 under the spot; the pile read "collected" with it down there, rehearsals s1-ea95 to s1-1ede). His pile's chestplate gone down the slope from its spot, lava beside it: still his pile, gone for, and the pile not "collected" till it's in his pack. */
    private static boolean st2653(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 1)), spot = me.offset(-3, 0, 0), cp = spot.offset(14, 0, 13), lava = cp.offset(-1, -1, 0); // (14 off the spot each way: past the 12 round it a run gathered, the 8 its line counted)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            level.setBlock(lava, Blocks.LAVA.defaultBlockState(), 3); // (lava a block down beside where it lies, its own pool)
            java.util.List<net.minecraft.world.entity.item.ItemEntity> pile = new java.util.ArrayList<>();
            for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.STICK, Items.BOW}) pile.add(new net.minecraft.world.entity.item.ItemEntity(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, new ItemStack(it)));
            pile.add(new net.minecraft.world.entity.item.ItemEntity(level, cp.getX() + 0.5, cp.getY(), cp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)));
            if (stage[0] == 2656) for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.NETHERRACK, Items.DIRT}) pile.add(new net.minecraft.world.entity.item.ItemEntity(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 14.5, new ItemStack(it, 64))); // (2656: its junk 14 down the other way, as pile C's below its spot: not worth his walk with 32 cobble on him)
            for (var e : pile) { e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(40); level.addFreshEntity(e); } com.claudemod.entity.life.DeathLog.died(c, level, spot, pile); // (his pile lying as he comes to it: its spot's things there when his run is planned)
            if (stage[0] == 2665) com.claudemod.director.ClaudeLife.forgetOwnDropsForTest(); // (2665: after a restart, as the rehearsals start: which things were his isn't kept, his record is)
            return true;
        }
        if (t[0] == 20) { com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); return true; }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1); boolean got = c.getInventory().countItem(Items.DIAMOND_CHESTPLATE) > 0, lying = !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(cp).inflate(3), i -> i.getItem().is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        if (d != null && d.status.equals("collected") && lying) { s2653Said = d.status + " with the chestplate still lying"; }
        if (t[0] < 20 + 20 * 40 && !got) return true;
        if (stage[0] == 2656) { if (s2656Got < 0) s2656Got = t[0]; if (t[0] < s2656Got + 20 * 15 && !(d != null && d.status.equals("collected"))) return true; } // (2656: the pile's line once he's done there)
        String st = d == null ? "no pile" : d.status, said = s2653Said;
        level.setBlock(lava, Blocks.STONE.defaultBlockState(), 3); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c); s2653Said = null;
        if (stage[0] == 2656) { s2656Got = -1; check(st.equals("collected"), "his pile's valuables all taken, only its netherrack and dirt lying 14 off its spot: it reads \"" + st + "\", not collected"); pass(stage, t, "the pile " + st); return true; }
        check(said == null, "his pile read \"" + said + "\" 14 off its spot");
        check(got, "his pile's diamond chestplate 14 off its spot by the lava, not gone for in 40 s (pile " + st + ")");
        pass(stage, t, "the chestplate taken, the pile " + st); return true;
    }
    private static String s2653Said; private static int s2656Got = -1;
    /** Stage 2651 (rehearsal s1-1ede 05:37 on 1edee0d7: at pile B he took its crimson_stem 38, netherrack 64 and the rest, 2 free at pile C, where "not going for ... no room for it in his pack"). At a pile with another pending: its valuables first, its junk only with room to spare for the valuables still lying in his piles. */
    private static boolean st2651(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6)), pc = me.offset(10, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (Object[] st : new Object[][] {{Items.IRON_PICKAXE, 1}, {Items.DIAMOND_SWORD, 1}, {Items.STONE_AXE, 1}, {Items.BUCKET, 1}, {Items.FLINT_AND_STEEL, 1}, {Items.GOLDEN_CHESTPLATE, 1}, {Items.IRON_CHESTPLATE, 1}, {Items.IRON_INGOT, 5}, {Items.RAW_IRON, 8}, {Items.COBBLED_DEEPSLATE, 64}, {Items.COBBLESTONE, 40}, {Items.CRAFTING_TABLE, 1}, {Items.ROTTEN_FLESH, 9}, {Items.SPRUCE_LOG, 2}, {Items.COAL, 11}, {Items.TORCH, 32}, {Items.COOKED_BEEF, 4}, {Items.DIAMOND, 3}, {Items.GOLD_INGOT, 1}, {Items.OBSIDIAN, 1}, {Items.ARROW, 32}, {Items.BOW, 1}, {Items.FISHING_ROD, 1}, {Items.RAW_COPPER, 9}, {Items.LAPIS_LAZULI, 10}, {Items.REDSTONE, 10}, {Items.ENDER_PEARL, 2}}) c.getInventory().add(new ItemStack((net.minecraft.world.item.Item) st[0], (Integer) st[1])); // (his pack as at pile B live: his kit, his ores and gear, 9 free)
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            java.util.List<net.minecraft.world.entity.item.ItemEntity> b = new java.util.ArrayList<>(), cc = new java.util.ArrayList<>();
            net.minecraft.world.item.Item[] bv = {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS}; Object[][] bj = {{Items.CRIMSON_STEM, 38}, {Items.NETHERRACK, 64}, {Items.SPRUCE_STAIRS, 64}, {Items.QUARTZ, 19}, {Items.STRING, 4}, {Items.FLINT, 4}, {Items.CRIMSON_ROOTS, 8}, {Items.SHROOMLIGHT, 3}};
            for (int k = 0; k < bj.length; k++) b.add(new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 0.5 + (k % 3) - 1, me.getY(), me.getZ() + 0.5 + (k / 3) - 1, new ItemStack((net.minecraft.world.item.Item) bj[k][0], (Integer) bj[k][1]))); // (the junk nearest him)
            for (int k = 0; k < bv.length; k++) b.add(new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 3.5, me.getY(), me.getZ() + 0.5 + k - 1.5, new ItemStack(bv[k])));
            for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.SHIELD, Items.BOW}) cc.add(new net.minecraft.world.entity.item.ItemEntity(level, pc.getX() + 0.5, pc.getY(), pc.getZ() + 0.5, new ItemStack(it)));
            for (var e : b) { e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(10); level.addFreshEntity(e); } for (var e : cc) { e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(10); level.addFreshEntity(e); }
            com.claudemod.entity.life.DeathLog.died(c, level, pc, cc); com.claudemod.entity.life.DeathLog.died(c, level, me, b); // (pile C, then pile B where he stands, as live: B first, C pending)
            return true;
        }
        if (t[0] == 30) { c.tasks.add(new Task.Pickup(300)); return true; }
        if (t[0] < 30 + 20 * 20 && !(t[0] > 60 && c.tasks.isEmpty() && c.currentTask == null)) return true;
        int vals = 0; for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS}) vals += c.getInventory().countItem(it); // (armor slots counted with it)
        int free = s2630Free(c); String inv = String.valueOf(c.getInventory().items.stream().filter(s0 -> !s0.isEmpty() && !s0.is(Items.SPRUCE_LOG)).map(s0 -> s0.getItem().toString() + " " + s0.getCount()).toList());
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c);
        check(vals == 4 && free >= 3, "pile B taken with pile C's 3 valuables still lying: " + vals + " of its 4 diamond pieces, " + free + " free after it for pile C (" + inv + ")");
        pass(stage, t, vals + " pieces taken, " + free + " free for pile C"); return true;
    }
    /** Stage 2652 (rehearsal s1-1ede on 1edee0d7: pile C's diamond chestplate fell 16 under the pile's spot, onto nylium with lava a block under it, and was gone by the run's end with no line in the log, not in the save, not on a mob). An item of his pile lost in lava 14 off the pile's spot: the loss is logged and on the pile's record. */
    private static boolean st2652(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), spot = h.absolutePos(new BlockPos(4, 14, 6)), lava = h.absolutePos(new BlockPos(9, 1, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            var stick = new net.minecraft.world.entity.item.ItemEntity(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, new ItemStack(Items.STICK, 2)); stick.setNoGravity(true); stick.setDeltaMovement(0, 0, 0); stick.setUnlimitedLifetime();
            var cp = new net.minecraft.world.entity.item.ItemEntity(level, lava.getX() + 0.5, lava.getY() + 4, lava.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); cp.setDeltaMovement(0, 0, 0);
            level.addFreshEntity(stick); level.addFreshEntity(cp); com.claudemod.entity.life.DeathLog.died(c, level, spot, java.util.List.of(stick, cp)); // his pile's spot up the slope, the chestplate fallen 12 down it
            level.setBlock(lava, Blocks.LAVA.defaultBlockState(), 3); return true;
        }
        if (t[0] < 10 + 20 * 6) return true;
        var dl = com.claudemod.entity.life.DeathLog.of(c); String lost = dl.isEmpty() ? "" : dl.get(dl.size() - 1).lost; boolean gone = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(lava).inflate(4), i -> i.getItem().is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        level.setBlock(lava, Blocks.GRASS_BLOCK.defaultBlockState(), 3); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard(); com.claudemod.entity.life.DeathLog.reset(c);
        check(gone, "setup: the chestplate didn't burn");
        check(lost.contains("diamond_chestplate"), "his pile's diamond chestplate burned in lava 12 under its spot: nothing on its record of it (lost: \"" + lost + "\")");
        pass(stage, t, "lost: " + lost); return true;
    }
    /** Stage 2648 (rehearsal s1-ca26 02:44:01-08 on ca268ceb: his table set in a notch at 365, 47, -257, then from a cell up his shaft "stone at 365, 48, -257 is in the way of crafting table at 365, 47, -257: that first, then it", and "365, 48, -257 claimed by two of his systems: WorkGoal.doBreak wants it dug out, then WorkGoal.shaftNext wants it filled"). Up his shaft over his notch table, the rock in the way of it dug to take it: the same pickup patches it, one answer for the cell. */
    private static boolean st2648(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 3, 6)), tb = me.offset(1, -1, 0), way = me.offset(1, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(16), e -> !(e instanceof ServerPlayer))) e.discard();
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -2; dy <= 3; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2 | 16); // his shaft, rock all round (two thick: as in the ground, nothing open past the notch)
            for (int dy = 0; dy <= 3; dy++) level.setBlock(me.above(dy), Blocks.AIR.defaultBlockState(), 2 | 16);
            level.setBlock(tb, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.tempStations.add(tb.immutable()); // his table in its notch, a cell under his feet's level
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
            return true;
        }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) { c.tasks.addFirst(new Task.Break(tb.immutable())); return true; } // done at the table: back in his pack
        if (t[0] < 20 + 20 * 10 && !(c.getInventory().countItem(Items.CRAFTING_TABLE) > 0 && c.tasks.isEmpty() && c.currentTask == null)) return true;
        boolean got = c.getInventory().countItem(Items.CRAFTING_TABLE) > 0, open = level.getBlockState(way).getCollisionShape(level, way).isEmpty(); String at = level.getBlockState(way).getBlock().getName().getString();
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -2; dy <= 3; dy++) level.setBlock(me.offset(dx, dy, dz), dy <= -2 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(16), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.tempStations.clear();
        check(!open, "his notch table taken up through the rock over it: the cell he opened left open for another system to fill (" + at + ")");
        check(got, "his notch table not taken up (" + at + " at the cell over it)");
        pass(stage, t, "the table taken, the cell over it patched (" + at + ")"); return true;
    }
    /** Stage 2639 (rehearsal s1-d732 00:44:45-00:45:01 on d7328414: "room for his piles' 27 stack(s) (2 free)", then at his house's blocks chest "5 of 19 stack(s) on him are its kind", the misc chest after it "stored 6", the ask spent: 5 free at the portal). 2630 in his designed house: the room for his piles made through each kind's own chest. */
    private static boolean st2639(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47600, 140, 41000), np = new BlockPos(14800, 63, 9900); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { try { var m = ClaudeBodyTest.class.getDeclaredMethod("baseStageReset", ClaudeEntity.class); m.setAccessible(true); m.invoke(null, c); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); } com.claudemod.entity.life.DeathLog.reset(c); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 30, o.getZ() + 0.5, 0f, 0f); level.setDayTime(1000); }
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10) return true;
        if (t[0] == 10) {
            var hb = ClaudeBodyTest.s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            s2630Pack(c); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            java.util.List<net.minecraft.world.entity.item.ItemEntity> drops = new java.util.ArrayList<>(); for (net.minecraft.world.item.Item it : new net.minecraft.world.item.Item[] {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS, Items.SHIELD, Items.BUCKET, Items.ARROW, Items.COAL, Items.QUARTZ, Items.NETHERRACK, Items.CRIMSON_STEM, Items.TORCH, Items.BOW, Items.FLINT_AND_STEEL, Items.WARPED_FUNGUS, Items.SHROOMLIGHT, Items.BLACKSTONE, Items.MAGMA_BLOCK, Items.GOLD_INGOT, Items.OBSIDIAN}) drops.add(new net.minecraft.world.entity.item.ItemEntity(nl, np.getX() + 0.5, np.getY(), np.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, np, drops); // his pile in the Nether, 20 stacks, its clock stopped there
            try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("stashForTrip", ClaudeEntity.class, ServerLevel.class, com.claudemod.entity.life.Skills.Step.class); m.setAccessible(true); s2630Said = String.valueOf(m.invoke(null, c, level, new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1))); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
            c.skillQueue.removeIf(s0 -> s0.skill().equals("enter_portal")); com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "store", "", 1); return true;
        }
        if (t[0] < 10 + 20 * 40 && !(t[0] > 10 + 20 * 5 && c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty())) return true;
        int free = s2630Free(c); String inv = String.valueOf(c.getInventory().items.stream().filter(s0 -> !s0.isEmpty()).map(s0 -> s0.getItem().toString() + " " + s0.getCount()).toList());
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); com.claudemod.entity.life.DeathLog.reset(c); c.storageChests.clear(); c.house = null;
        check(free >= 15, "off to his piles' 20 stacks from his house, his pack full of logs, planks, spares and odds: " + free + " free after the store through his sorted chests (" + s2630Said + "; " + (inv.length() > 220 ? inv.substring(0, 220) : inv) + ")");
        pass(stage, t, free + " free for his piles"); return true;
    }
    /** Stage 2667 (rehearsal s1-ffd4 10:57:46 on ffd42054: pile C's diamond leggings had fallen to 79, 41, 42, 15 off its death spot at 89, 51, 47; a piglin there picked them up and wore them (the save after the run has it), no line said so, and C read "collected (... he took ... diamond_pickaxe ...)" with its junk lying). A piglin 18 off his pile's spot puts on its diamond leggings, its rotten flesh still lying: the pile's line names the mob and reads "taken by a mob", never "collected". */
    private static boolean st2667(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(3, 2, 8)), pp = h.absolutePos(new BlockPos(0, 2, 0)), lp = h.absolutePos(new BlockPos(13, 2, 13));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); /* (his gold piece on: the piglin lets him be) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile is the piglin's to take)
            var legs = new net.minecraft.world.entity.item.ItemEntity(level, lp.getX() + 0.5, lp.getY(), lp.getZ() + 0.5, new ItemStack(Items.DIAMOND_LEGGINGS)); legs.setDeltaMovement(0, 0, 0); level.addFreshEntity(legs); // (fallen 18 off the spot, as live 15)
            var flesh = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 63)); flesh.setDeltaMovement(0, 0, 0); level.addFreshEntity(flesh); // (its junk, lying at the spot)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(legs, flesh)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "diamond_pickaxe", 1); // (he took its diamond pickaxe off it, as live)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(lp.getX() + 1.7, lp.getY(), lp.getZ() + 0.5, 90, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(lp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS)).isEmpty();
        if (!(worn && d != null && !d.pending()) && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status, by = d == null ? "" : s2636By(d);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(worn, "setup: the piglin didn't put on the leggings (" + st + ")");
        check(by.contains("diamond_leggings"), "a piglin 18 off his pile's spot put on its diamond leggings: nothing names it (" + by + ", the pile reads \"" + st + "\")");
        check(st.startsWith("taken by a mob") && st.contains("Piglin"), "a piglin wears his pile's diamond leggings, its rotten flesh lying: the pile reads \"" + st + "\"");
        pass(stage, t, st); return true;
    }
    /** Stage 2668 (rehearsal s1-ffd4 10:57:02 on ffd42054: off from pile B to pile C, his cobblestone put down 8 s before at 108, 35, 72, "1 of his temporary blocks left standing for now, his things at 89, 51, 47 with 195 s on their clock, ~25 s off: ~37 s of them for these ~2 s, against ~15 s of litter"; never weighed again, LITTER at 10:57:34). His pile 195 s on its clock and a few seconds off: his block 2 off comes back up before he sets off, ~2 s against minutes to spare. */
    private static boolean st2668(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(3, 2, 3)), bp = me.offset(2, 0, 0), pp = h.absolutePos(new BlockPos(13, 2, 13)), dest = me.offset(40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); s2668Left = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] > 10 && t[0] != 40) { c.tasks.clear(); c.currentTask = null; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setChunkForced((me.getX() >> 4) + dx, (me.getZ() >> 4) + dz, true); // (his pile's clock running, as by pile C)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 30)); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20);
            level.setBlock(bp.above(3), Blocks.STONE.defaultBlockState(), 3); // (no sky over it, as in the Nether: not up in the open; 30 ticks before for the light)
            return true;
        }
        if (t[0] < 40) return true;
        if (t[0] == 40) {
            level.setBlock(bp, Blocks.COBBLESTONE.defaultBlockState(), 3); c.currentTask = new Task.Pillar(1); com.claudemod.entity.life.TempLedger.placed(c, level, bp, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null; c.tasks.clear(); // (his pillar's block, just put down)
            var fell = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>();
            for (var st : new ItemStack[] {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.FURNACE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.ROTTEN_FLESH, 64), new ItemStack(Items.SNOWBALL, 31), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_SWORD)}) { var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, st); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e); fell.add(e); } // (pile C as it lay: "leave them ~3546 s")
            com.claudemod.entity.life.DeathLog.died(c, level, pp, fell); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 195 * 20; // (195 s on its clock, as live)
            c.tasks.add(new Task.GoTo(dest, 1.5)); // (setting off, 40 on)
            { var sb = new StringBuilder(); double ck = com.claudemod.entity.life.TempLedger.pileClockS(c, level, 1.75, sb, true); var lg = com.claudemod.entity.life.TripPlan.leg(c, level.dimension().location().getPath(), c.blockPosition(), level.dimension().location().getPath(), pp); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2668: the pile's ticking {}, its clock's price of ~2 s {}{}, the run {}", level.isPositionEntityTicking(pp), ck, sb, lg == null ? "none" : lg.s() + " [" + lg.lo() + "-" + lg.hi() + "]"); }
            boolean r; try { var m = com.claudemod.entity.life.TempLedger.class.getDeclaredMethod("leaving", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); r = (boolean) m.invoke(null, c, level); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); return true; }
            s2668Up = r && c.tasks.contains(new Task.Break(bp)); s2668Left = r + " / " + c.tasks + " / " + com.claudemod.entity.life.DeathLog.worthS(dl.get(dl.size() - 1).what) + " s the pile"; return true;
        }
        boolean up = s2668Up;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
        level.setBlock(bp, Blocks.AIR.defaultBlockState(), 3); level.setBlock(bp.above(3), Blocks.AIR.defaultBlockState(), 3); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setChunkForced((me.getX() >> 4) + dx, (me.getZ() >> 4) + dz, false);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent();
        check(up, "his pile 195 s on its clock and a few seconds off, his pillar's block 2 off as he sets off: left standing (" + s2668Left + ")");
        pass(stage, t, s2668Left); return true;
    }
    private static String s2668Left; private static boolean s2668Up;
    private static String s2636By(Object d) { try { return String.valueOf(d.getClass().getField("byMob").get(d)); } catch (ReflectiveOperationException ex) { return ""; } } // (main has no such field)
    /** Stage 2637 (rehearsal s1-34fe 23:01:50-23:03:05 on 34fedb18: pile B's clock at 1m53s when he came through, a piglin by it took its diamond chestplate, leggings, helmet and shield 40-56 s later). A piglin he sees 4 off his chestplate, as far as he is: (a) the pile's clock is the piglin's, a wait costs the pile; (b) at the pile the chestplate the piglin wants comes before the junk nearer him. */
    private static boolean st2637(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 6)), cp = me.offset(4, 0, 0), pg0 = me.offset(8, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); s2637Wait = -1; s2637First = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setChunkForced((me.getX() >> 4) + dx, (me.getZ() >> 4) + dz, true); // (the arena entity-ticking, as a pile by him is: its clock running)
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.tasks.clear(); c.dropCurrent = true; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setYRot(-90); // (his gold piece on, as live: the piglin lets him be)
            c.setYHeadRot(-90); c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
            java.util.List<net.minecraft.world.entity.item.ItemEntity> drops = new java.util.ArrayList<>();
            net.minecraft.world.item.Item[] junk = {Items.NETHERRACK, Items.CRIMSON_STEM, Items.COBBLESTONE, Items.DIRT, Items.CRIMSON_ROOTS, Items.WEEPING_VINES};
            for (int k = 0; k < junk.length; k++) drops.add(new net.minecraft.world.entity.item.ItemEntity(level, me.getX() - 2.5 - (k % 3), me.getY(), me.getZ() + (k < 3 ? -1.5 : 2.5), new ItemStack(junk[k], 8)));
            drops.add(new net.minecraft.world.entity.item.ItemEntity(level, cp.getX() + 0.5, cp.getY(), cp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)));
            for (var e : drops) { e.setDeltaMovement(0, 0, 0); try { var f = net.minecraft.world.entity.item.ItemEntity.class.getDeclaredField("age"); f.setAccessible(true); f.setInt(e, 6000 - 20 * 113); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); } level.addFreshEntity(e); } // (1m53s on the clock, as live)
            com.claudemod.entity.life.DeathLog.died(c, level, me, drops);
            var pg = EntityType.PIGLIN.create(level); pg.moveTo(pg0.getX() + 0.5, pg0.getY(), pg0.getZ() + 0.5, 90, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); pg.setImmuneToZombification(true); pg.setPersistenceRequired(); pg.setNoAi(true); /* (a crossbow in hand, as the piglins by pile B had) */ level.addFreshEntity(pg); // (still till he has seen it)
            return true;
        }
        if (t[0] < 40) return true;
        if (t[0] == 40) { for (var p0 : level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(me).inflate(20))) { p0.setNoAi(false); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2637: the piglin at {}, known to him {}, wants the chestplate {}", p0.blockPosition().toShortString(), com.claudemod.entity.life.Perception.aware(c, p0), p0.wantsToPickUp(new ItemStack(Items.DIAMOND_CHESTPLATE))); } s2637Wait = com.claudemod.director.ClaudeLife.pileLostToWaitS(c, level, 20); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2637: pile {}, spare {} s, wait {}", com.claudemod.entity.life.Clocks.pile(c, level), com.claudemod.entity.life.Clocks.spare(c, level, me), s2637Wait); c.tasks.add(new Task.Pickup(200)); return true; }
        if (t[0] > 40 && s2637First == null) { var f0 = c.getInventory().items.stream().filter(s0 -> !s0.isEmpty()).findFirst(); if (f0.isPresent()) s2637First = f0.get().getItem().toString(); else if (c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)) s2637First = "diamond_chestplate"; }
        if (t[0] < 40 + 20 * 8) return true;
        boolean got = c.getInventory().countItem(Items.DIAMOND_CHESTPLATE) > 0; String inv = String.valueOf(c.getInventory().items.stream().filter(s0 -> !s0.isEmpty()).map(s0 -> s0.getItem().toString()).toList());
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setChunkForced((me.getX() >> 4) + dx, (me.getZ() >> 4) + dz, false);
        check(s2637Wait > 0, "a piglin he sees 4 off his pile's diamond chestplate: a 20 s wait priced as costing none of the pile (" + s2637Wait + ")");
        check(got && String.valueOf(s2637First).contains("diamond_chestplate"), "a piglin 4 off his diamond chestplate, he as near: the junk behind him first (" + s2637First + ", then " + inv + ")");
        pass(stage, t, "the wait costs the pile (" + Math.round(s2637Wait) + "), the chestplate first"); return true;
    }
    private static double s2637Wait = -1; private static String s2637First;
    /** Stage 2636 (rehearsal s1-34fe 23:02:30-46 on 34fedb18: a piglin by pile B picked up its diamond chestplate, leggings, helmet and shield while he was 19-31 off, the save after the run has it wearing them; the pile's line read "collected (... he took diamond_boots, ...)" and nothing said where the set went). A piglin by his pile takes its diamond chestplate: the pile's line names the mob and reads "taken by a mob", never "collected". */
    private static boolean st2636(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pp = me.offset(7, 0, 4);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); /* (as live at pile B: armor 8 and a diamond sword; his gold piece on, the piglin lets him be and goes for the chestplate) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile's clock is the piglin's)
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "torch", 3); // (he took his torches off it, as live his boots and sword)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 1.2, pp.getY(), pp.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); /* (in reach of it: as live, the piglin at the pile) */ pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        if (d != null && d.pending() && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status, by = d == null ? "" : s2636By(d), done = com.claudemod.entity.life.DeathLog.nothingLeft(c, level.dimension().location().getPath(), true);
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        if (worn) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3); // (out of his cell for the run back)
        String rr = worn ? com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1) : "-"; String tq = String.valueOf(c.tasks); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; // (his run back for them: the piglin wearing them is the recovery fight's, WorkGoal.recoverFrom)
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(worn, "setup: the piglin didn't take the chestplate (" + st + ")");
        check(st.startsWith("taken by a mob") && st.contains("Piglin") && by.contains("diamond_chestplate"), "a piglin by his pile put on its diamond chestplate: the pile reads \"" + st + "\"");
        check(!done.contains("back in my pack") || done.contains("Piglin"), "his last word on the pile says it's back: " + done);
        check(rr.startsWith("fighting the Piglin") && tq.contains("Attack") && tq.contains("Pickup") || rr.startsWith("waiting for the Piglin"), "recover_drops with the piglin wearing his chestplate: no recovery fight priced (" + rr + " / " + tq + ")");
        pass(stage, t, st + " / " + rr); return true;
    }
    private static int s2630Free(ClaudeEntity c) { int n = 0; for (var st : c.getInventory().items) if (st.isEmpty()) n++; return n; }
    /** Stage 2692 (rehearsal s1-9f30 17:36:15 on 9f30f779: "fish with a rod ~222 s (5 fish ...)", its cooking at 5 s a fish, then "obtain cooked_cod x8 -> to get 8 cooked_cod: craft furnace 1, collect cod 6, collect logs 4, smelt cooked_cod 6": no furnace near or on him, 2 planks for 6 fish). Stage 1908's pond and rod: priced with his furnace by him and coal on him, then with neither: the second costs the furnace made and the fuel fetched. */
    private static boolean st2692(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(5, 2, 10)), fur = h.absolutePos(new BlockPos(5, 2, 12));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(3000); ClaudeBodyTest.flatBox(h); }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(80))) e.discard();
            for (int x = 10; x <= 14; x++) for (int z = 8; z <= 12; z++) level.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.WATER.defaultBlockState(), 2); // a pond, one deep
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
            c.attempts.counters.put("searchT", 20 * 360); // (his search for animals empty already)
        }
        if (t[0] > 10 && t[0] < 70) { c.tasks.clear(); c.skillQueue.clear(); level.setDayTime(3000); }
        if (t[0] == 70) {
            var rod = java.util.regex.Pattern.compile("fish with a rod ~(\\d+) s");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 5)); c.getInventory().add(new ItemStack(Items.COAL, 8));
            level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3); c.myStations.add(fur.immutable());
            com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); String with = com.claudemod.director.Kit.foodSaidTest(c); var m1 = rod.matcher(with); int withS = m1.find() ? Integer.parseInt(m1.group(1)) : -1;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 5)); c.getInventory().add(new ItemStack(Items.SPRUCE_PLANKS, 2)); // (2 planks: fuel for 3, as live)
            level.setBlock(fur, Blocks.AIR.defaultBlockState(), 3); c.myStations.remove(fur);
            com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); String without = com.claudemod.director.Kit.foodSaidTest(c); var m2 = rod.matcher(without); int withoutS = m2.find() ? Integer.parseInt(m2.group(1)) : -1;
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.attempts.clear(); c.prefs.remove("stay_close"); com.claudemod.director.Kit.forgetFoodAsk(c);
            for (int x = 10; x <= 14; x++) for (int z = 8; z <= 12; z++) level.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.DIRT.defaultBlockState(), 2);
            check(withS > 0 && withoutS > 0, "setup: the rod not priced both times: " + with + " // " + without);
            check(withoutS >= withS + 30, "the rod with his furnace by him and coal on him ~" + withS + " s, with no furnace and 2 planks ~" + withoutS + " s: the furnace made and the fuel fetched not in it (" + without + ")");
            pass(stage, t, "the rod ~" + withS + " s by his furnace with coal, ~" + withoutS + " s with neither");
        }
        return true;
    }
    /** Stage 2698 (rehearsal s1-dd23 21:43:55-21:46:10 on dd239e24: "his furnace, diamond_leggings on a Piglin ~840 s ... against the 16 stack(s) of his on the ground ...: the ground first"; the ground picked, the step ended and "enter_portal home" went next, the tick's "back for it" half a second late, him through #8). A piglin wearing his pile's diamond chestplate, 16 of his diamonds on the ground worth more: the ground first, and his run back for the piglin comes next, before his plan's next step. */
    private static boolean st2698(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pp = me.offset(7, 0, 4);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); /* (as live at pile B: armor 8 and a diamond sword; his gold piece on, the piglin lets him be and goes for the chestplate) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile's clock is the piglin's)
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            var junk = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() - 1.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND, 16)); junk.setDeltaMovement(0, 0, 0); level.addFreshEntity(junk); // (its junk lying, as pile C's rotten flesh)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e, junk)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "diamond_pickaxe", 1); // (he took its pickaxe, as live)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 1.2, pp.getY(), pp.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); /* (in reach of it: as live, the piglin at the pile) */ pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        if (d != null && d.pending() && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status, by = d == null ? "" : s2636By(d), done = com.claudemod.entity.life.DeathLog.nothingLeft(c, level.dimension().location().getPath(), true);
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        if (worn) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3); // (out of his cell for the run back)
        c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "home", 1)); String rr = worn ? com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1) : "-"; String tq = String.valueOf(c.tasks), sq = String.valueOf(c.skillQueue); boolean next = c.skillQueue.peekFirst() != null && c.skillQueue.peekFirst().skill().equals("recover_drops"); // (his plan's next step behind it: "enter_portal home", as live) c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; // (his run back for them: the piglin wearing them is the recovery fight's, WorkGoal.recoverFrom)
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(worn, "setup: the piglin didn't take the chestplate (" + st + ")");
        check(next, "a piglin wearing his diamond chestplate, 16 diamonds of his on the ground: the ground first, and after it his run back for the piglin before his plan's next step: " + rr + " / " + (sq.length() > 200 ? sq.substring(0, 200) : sq));
        pass(stage, t, rr + " / " + sq); return true;
    }
    /** Stage 2697 (rehearsal s1-ae67 19:51:55-19:54:16 on ae672ed3: one piglin put on pile C's diamond leggings, another took its furnace in hand; the pile kept only the last, "recover.fight (Piglin 67 off carrying his Furnace ...): leave them ~0 s", then "left to it by price", the leggings with it). One piglin wearing his pile's diamond chestplate, a second holding its furnace and the last to take from it: the chestplate's piglin is the one his recovery goes after. */
    private static boolean st2697(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pp = me.offset(7, 0, 4);
        if (t[0] == 1) { s2697Set = false; s2697Open = -1; s2697Saw = null; s2697Fu = null; s2697P2 = null; ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (s2697Open < 0) { c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; } }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); /* (as live at pile B: armor 8 and a diamond sword; his gold piece on, the piglin lets him be and goes for the chestplate) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile's clock is the piglin's)
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            var junk = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() - 1.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 63)); junk.setDeltaMovement(0, 0, 0); level.addFreshEntity(junk); // (its junk lying, as pile C's rotten flesh)
            var fu = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 6.5, new ItemStack(Items.FURNACE)); fu.setDeltaMovement(0, 0, 0); s2697Fu = fu; // (its furnace, on file with the pile, lying out only once the first piglin wears the chestplate: the second to take is the last on record, as live)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e, junk, fu)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "diamond_pickaxe", 1); // (he took its pickaxe, as live)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 1.2, pp.getY(), pp.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); /* (in reach of it: as live, the piglin at the pile) */ pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            var pg2 = EntityType.PIGLIN.create(level); pg2.moveTo(pp.getX() + 0.5, pp.getY(), pp.getZ() + 7.5, 0, 0); pg2.setImmuneToZombification(true); pg2.setPersistenceRequired(); pg2.setNoAi(true); level.addFreshEntity(pg2); s2697P2 = pg2; // (a second piglin, empty-handed, held still till the furnace lies by it)
            return true;
        }
        if (s2697Fu != null && !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty()) { level.addFreshEntity(s2697Fu); s2697Fu = null; if (s2697P2 != null) s2697P2.setNoAi(false); }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        if (d != null && d.pending() && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status;
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        boolean held = s2697P2 != null && s2697P2.getMainHandItem().is(Items.FURNACE);
        if (s2697Open < 0) { if (!worn || !held || d == null || d.pending()) { if (t[0] < 10 + 20 * 30) return true; } else { for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null; s2697Open = t[0]; s2697Set = true; s2697Saw = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); return true; } } // (out of his cell, his recovery asked at once: which piglin it goes after) // (out of his cell, nothing queued: his pile read "taken by a mob")
        if (s2697Open > 0 && t[0] < s2697Open + 2) return true;
        String line = String.valueOf(c.lastSkillLine);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(s2697Set, "setup: never one piglin wearing his chestplate and the other holding his furnace with the pile read taken (" + st + ")");
        check(String.valueOf(s2697Saw).startsWith("fighting the Piglin for my Diamond Chestplate") || String.valueOf(s2697Saw).startsWith("waiting for the Piglin with my Diamond Chestplate"), "his pile read \"" + st + "\", one piglin wearing his diamond chestplate, the last on record holding his furnace: recover_drops " + s2697Saw);
        pass(stage, t, st + " / " + s2697Saw); return true;
    }
    private static boolean s2697Set; private static int s2697Open = -1; private static String s2697Saw; private static net.minecraft.world.entity.item.ItemEntity s2697Fu; private static net.minecraft.world.entity.monster.piglin.Piglin s2697P2;
    /** Stage 2689 (rehearsal s1-9f30 17:50:07-17:51:42 on 9f30f779: a piglin wore pile C's diamond leggings; recover_drops priced "the ground first" twice, then C read "taken by a mob: diamond_leggings on a Piglin" and nothing came back for it: once not pending, no run for it again). His pile read "taken by a mob", the piglin wearing his diamond chestplate in sight, nothing queued: his recovery comes back for it, priced. */
    private static boolean st2689(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pp = me.offset(7, 0, 4);
        if (t[0] == 1) { s2689Open = -1; s2689Saw = null; ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (s2689Open < 0) { c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; } }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); /* (as live at pile B: armor 8 and a diamond sword; his gold piece on, the piglin lets him be and goes for the chestplate) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile's clock is the piglin's)
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            var junk = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() - 1.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 63)); junk.setDeltaMovement(0, 0, 0); level.addFreshEntity(junk); // (its junk lying, as pile C's rotten flesh)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e, junk)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "diamond_pickaxe", 1); // (he took its pickaxe, as live)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 1.2, pp.getY(), pp.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); /* (in reach of it: as live, the piglin at the pile) */ pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        if (d != null && d.pending() && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status;
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        if (s2689Open < 0) { if (!worn || d == null || d.pending()) { if (t[0] < 10 + 20 * 30) return true; } else { for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null; s2689Open = t[0]; return true; } } // (out of his cell, nothing queued: his pile read "taken by a mob")
        if (s2689Open > 0 && s2689Saw == null) { if (c.tasks.stream().anyMatch(x -> x instanceof Task.Attack) || c.currentTask instanceof Task.Attack || String.valueOf(c.lastSkillLine).startsWith("recover_drops -> fighting the Piglin") || String.valueOf(c.lastSkillLine).startsWith("recover_drops -> waiting for the Piglin")) s2689Saw = String.valueOf(c.lastSkillLine); else if (t[0] < s2689Open + 20 * 40) return true; }
        String line = String.valueOf(c.lastSkillLine);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(worn && st.startsWith("taken by a mob"), "setup: the piglin didn't put his chestplate on, or the pile didn't read taken (" + st + ")");
        check(s2689Saw != null, "his pile read \"" + st + "\", the piglin 7 off wearing his diamond chestplate, nothing queued: 40 s on, no go at it (last line: " + line + ")");
        pass(stage, t, st + " / " + s2689Saw); return true;
    }
    private static int s2689Open = -1; private static String s2689Saw;
    /** Stage 2672 (rehearsal s1-fdc4 12:28:11-12:29:16 on fdc46b48: a piglin wore pile C's diamond helmet, chestplate and leggings, the pile read "taken by a mob", and its junk still lay there: recover_drops goes after the mob only once nothing of his lies on the ground). A piglin wearing his pile's diamond chestplate, its rotten flesh lying: his chestplate on the piglin is priced against the rotten flesh, and goes first. */
    private static boolean st2672(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(2, 2, 2)), pp = me.offset(7, 0, 4);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.skillQueue.clear(); if (t[0] > 10) { c.tasks.clear(); c.currentTask = null; }
        if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); /* (as live at pile B: armor 8 and a diamond sword; his gold piece on, the piglin lets him be and goes for the chestplate) */
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) if (dx != 0 || dz != 0 || dy == -1 || dy == 2) level.setBlock(me.offset(dx, dy, dz), Blocks.BEDROCK.defaultBlockState(), 3); // (shut in: the pile's clock is the piglin's)
            var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            var junk = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() - 1.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 63)); junk.setDeltaMovement(0, 0, 0); level.addFreshEntity(junk); // (its junk lying, as pile C's rotten flesh)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e, junk)); com.claudemod.entity.life.DeathLog.tookOff(c, pp, "diamond_pickaxe", 1); // (he took its pickaxe, as live)
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, level.getServer()); var pg = EntityType.PIGLIN.create(level); pg.moveTo(pp.getX() + 1.2, pp.getY(), pp.getZ() + 0.5, 0, 0); pg.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); /* (in reach of it: as live, the piglin at the pile) */ pg.setImmuneToZombification(true); pg.setPersistenceRequired(); level.addFreshEntity(pg);
            return true;
        }
        var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.isEmpty() ? null : dl.get(dl.size() - 1);
        if (d != null && d.pending() && t[0] < 10 + 20 * 30) return true;
        String st = d == null ? "no pile" : d.status, by = d == null ? "" : s2636By(d), done = com.claudemod.entity.life.DeathLog.nothingLeft(c, level.dimension().location().getPath(), true);
        boolean worn = !level.getEntitiesOfClass(net.minecraft.world.entity.monster.piglin.Piglin.class, new net.minecraft.world.phys.AABB(pp).inflate(12), p -> p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)).isEmpty();
        if (worn) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3); // (out of his cell for the run back)
        String rr = worn ? com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1) : "-"; String tq = String.valueOf(c.tasks); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; // (his run back for them: the piglin wearing them is the recovery fight's, WorkGoal.recoverFrom)
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(20), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -1; dy <= 2; dy++) level.setBlock(me.offset(dx, dy, dz), dy == -1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(worn, "setup: the piglin didn't take the chestplate (" + st + ")");
        check(rr.startsWith("fighting the Piglin") && tq.contains("Attack") || rr.startsWith("waiting for the Piglin"), "a piglin wearing his pile's diamond chestplate, its rotten flesh lying by him: recover_drops " + rr + " / " + (tq.length() > 200 ? tq.substring(0, 200) : tq));
        pass(stage, t, st + " / " + rr); return true;
    }
    /** Stage 2625 (rehearsal s1-2142 21:17:42-43 on 2142a514: his old furnace at the edge of his lake, on its water, ice beside it, snow on it, taken up: "hit water at 360, 63, -247: plugging 1 source block(s) around it", "cobblestone at 360, 62, -247 ... his build, it stays", a cobble left in his lake). The plug came from his own table, set down on the furnace a second before to make a pick for it, read as a roof over the water. Here the same column by a lake under the sky, his table on the furnace: taken up, nothing put down in the lake. */
    private static boolean st2625(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), fur = me.offset(3, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, 0, -6), me.offset(12, 6, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(me.offset(2, -4, -5), me.offset(10, -1, 5))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2); // his lake, its surface a cell under his feet
            for (BlockPos q : BlockPos.betweenClosed(me.offset(2, -1, -5), me.offset(10, -1, 5))) if (!q.equals(fur.below())) level.setBlock(q, Blocks.ICE.defaultBlockState(), 2); // iced over, as in the cold
            level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3); // his furnace on the water's surface
            com.claudemod.entity.life.TempLedger.reset(c); c.currentTask = new Task.Place(fur, Items.FURNACE); com.claudemod.entity.life.TempLedger.placed(c, level, fur, Blocks.FURNACE.defaultBlockState(), Blocks.WATER.defaultBlockState()); c.currentTask = null; c.tempStations.add(fur.immutable());
            level.setBlock(fur.above(), Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.currentTask = new Task.Place(fur.above(), Items.CRAFTING_TABLE); com.claudemod.entity.life.TempLedger.placed(c, level, fur.above(), Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.SNOW.defaultBlockState()); c.currentTask = null; // his table set down on it for the pick he made to take it up, as live
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(32))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.mineShape = new ClaudeEntity.MineShape(2, 3, 4, 8, 6, "right"); c.mineCells.clear(); c.mineSpine.clear(); c.mineFace = me.offset(-8, -20, 0); // (his mine's face under the ground 13 off, its rows not traced: World 21's, by his house and lake)
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            c.tasks.add(new Task.Break(fur.immutable())); return true;
        }
        if (t[0] < 10 + 20 * 15) return true;
        int put = 0; for (BlockPos q : BlockPos.betweenClosed(me.offset(1, -5, -6), me.offset(11, 1, 6))) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) put++;
        boolean gone = !level.getBlockState(fur).is(Blocks.FURNACE); c.tasks.clear(); c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c); c.tempStations.clear(); c.mineShape = null; c.mineFace = null;
        check(gone, "setup: his furnace by the lake not taken up");
        check(put == 0, "his furnace on his lake's edge taken up: " + put + " cobble put down in the lake, left there");
        pass(stage, t, "furnace up, the lake left as it was"); return true;
    }
    /** Stage 2620 (the coordinator 12-17: "if there's no bed, the house"). Night, no bed, his house built, him in his yard 6 off his door, ungeared: his shelter is his house, never a hole in his yard. */
    private static boolean st2620(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48500, 140, 40600);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] != 10) return true;
        var hb = HouseStages.s216House(c, level, mock[0], o, "designed"); check(hb != null, "setup: no house"); if (hb == null) return true;
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, 30, 30))) if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BedBlock) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // no bed
        BlockPos door = hb.doorCell(), at = door.relative(hb.facing, 6); level.setDayTime(18000);
        c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
        c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.playerGoal = "";
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "shelter", "", 1); String q = c.skillQueue + " " + c.tasks;
        boolean hole = c.tasks.stream().anyMatch(x -> x instanceof Task.Break br && br.pos().getY() < c.getBlockY() || x instanceof Task.Pillar), inside = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo gt && hb.roleAt(gt.pos()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR) || c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("sleep"));
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; level.setDayTime(6000);
        check(inside && !hole, "night, no bed, his house 6 off his door: his shelter not his house: " + r + " | " + (q.length() > 200 ? q.substring(0, 200) : q));
        pass(stage, t, "into his house: " + r); return true;
    }
    /** Stage 2621 (the coordinator 12-17 on 2617: at night a bed of his in reach, his shelter digs a hole by it; a player at home sleeps and the night's gone in seconds). Night, ungeared, his bed 20 off on open ground: his shelter is the bed. */
    private static boolean st2621(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), bed = me.offset(20, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] != 10) return true;
        ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, 0, -4), me.offset(26, 4, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        level.setDayTime(18000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(64))) e.discard();
        var foot = Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST); level.setBlock(bed, foot, 3); level.setBlock(bed.east(), foot.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3); c.myStations.add(bed.east().immutable());
        c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE));
        c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "shelter", "", 1); boolean sleeps = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("sleep")); String q = c.skillQueue + " " + c.tasks;
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; level.setBlock(bed, Blocks.AIR.defaultBlockState(), 3); level.setBlock(bed.east(), Blocks.AIR.defaultBlockState(), 3); c.myStations.clear(); level.setDayTime(6000);
        check(sleeps, "night, a bed of his 20 off: his shelter is no sleep in it: " + r + " | " + (q.length() > 200 ? q.substring(0, 200) : q));
        pass(stage, t, "to bed: " + r); return true;
    }
    /** Stages 2617, 2618 (rehearsal s1-171a 18:11:51-18:12:53 on 171abadc: up out of the ground by his house at night, armor 6, a wooden sword, 5 diamonds on him; night.out "wait for first light" three times; "out of his box by ...: on to 537, -18, -213", the run's walk to portal #7 kept and walked 90 over the land, a spider and strays, dead; the run's own step never ran, so no sword was made at home). 2617: his run's walk queued at night near dawn, 90 over open land to his portal, ungeared: held, not walked. 2618: out of his box with his run's step still to come: the walk it had queued isn't kept, the step plans it with its prep. 2622 (the coordinator: by what was priced, never by the run's name): the same walk on a fishing step that priced no dark: held too. */
    private static int s2617X;
    private static boolean st2617(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), portal = me.offset(90, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.house = null; c.projectOrigin = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, -1, -4), me.offset(94, -1, 4))) level.setBlock(q, Blocks.GRASS_BLOCK.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, 0, -4), me.offset(94, 4, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(stage[0] == 2633 ? 16000 : stage[0] != 2618 ? 20700 : 6000); // (138 s to dawn, as live; 2633: mid-night, as s1-34fe 22:55) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(80))) e.discard();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS)); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.DIAMOND, 5)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 3));
            com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, portal, "him", "lit");
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            if (stage[0] == 2633) { c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); } // (2633: armor 6, a diamond sword and a shield, as s1-34fe)
            if (stage[0] == 2622) c.lastStep = new com.claudemod.entity.life.Skills.Step("fish", "", 3); else c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); s2617X = me.getX(); // (2622: a fishing walk, no run, nothing priced the dark for it)
            if (stage[0] != 2618) { for (int k = 15; k <= 90; k += 15) c.tasks.add(new Task.GoTo(me.offset(k, 0, 0), 2)); return true; } // the run's walk, its legs, over the land
            c.tasks.add(new Task.Break(me.offset(0, -1, 0).immutable())); c.tasks.add(new Task.GoTo(portal, 2)); // a box's queue: its way out, then the run's walk
            try { var m = com.claudemod.entity.goals.WorkGoal.class.getDeclaredMethod("leaveBy", java.util.List.class); m.setAccessible(true); m.invoke(c.work, new java.util.ArrayList<Task>(java.util.List.of(new Task.Wait(2, false)))); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
            boolean kept = c.tasks.contains(new Task.GoTo(portal, 2)); String q = String.valueOf(c.tasks);
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; com.claudemod.entity.life.PortalMap.net(c).portals.clear();
            check(!kept, "out of his box, his run's step still to come: the walk to his portal it had queued kept, past its prep (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
            pass(stage, t, "the run's walk left to its step"); return true;
        }
        if (stage[0] == 2633 && t[0] == 10 + 20 * 3) { BlockPos land = me.offset(90, 0, 0); boolean asked = c.attempts.counters.containsKey("nightPrice:" + land.asLong()); String q = String.valueOf(c.tasks) + " / " + c.skillQueue;
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; com.claudemod.entity.life.PortalMap.net(c).portals.clear(); level.setDayTime(6000);
            check(asked, "at night, armor 6 with a diamond sword and a shield: the walk 90 over the land to his portal started with no night price asked (" + (q.length() > 160 ? q.substring(0, 160) : q) + ")");
            pass(stage, t, "the night's price asked for the walk, his gear in it"); return true; }
        if (stage[0] == 2618 || stage[0] == 2633 || t[0] < 10 + 20 * 20) return true;
        int went = c.getBlockX() - s2617X; String q = String.valueOf(c.tasks) + " / " + c.skillQueue;
        c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; com.claudemod.entity.life.PortalMap.net(c).portals.clear(); level.setDayTime(6000);
        check(went < 10, "at night, armor 3, a wooden sword: " + (stage[0] == 2622 ? "a fishing walk nobody priced the dark for" : "his run's walk") + " 90 over open land walked " + went + " blocks in 20 s (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
        pass(stage, t, "held: " + went + " blocks, " + (q.length() > 120 ? q.substring(0, 120) : q)); return true;
    }
    /** Stage 2611 (rehearsal s1-2812 15:36:41-15:41:03 on 28129b98: on a floor over a cave on his way to portal #7, "on toward 537, -18, -213 through the rock from 571, 10, -247: 3 down under the floor", then "not digging the block under his feet at 571, 7, -247 out: a 6-block drop under it", "up out of the way he was digging ...: dropped, the way on asked again", 5 times). Here: shut in his box on a floor one block thick over a cave 6 deep, the spot he wants under the rock 30 east: the dug way he's handed isn't one whose first dig under his feet is refused. */
    private static String s2611Plan;
    private static boolean st2611(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)).above(10), to = me.offset(30, -8, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); s2611Plan = null; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-6, -12, -6), me.offset(36, 8, 6))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(me, me.above())) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // his box, shut round him as his cover was
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-1, -7, -1), me.offset(1, -2, 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // the cave under its floor, unseen
            level.setDayTime(18000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(40))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; c.attempts.counters.keySet().removeIf(k -> k.startsWith("boreOn"));
            return true;
        }
        if (t[0] == 14) com.claudemod.entity.life.CaveMap.reset(c); // (what he'd seen there before: the cave under the floor is unseen, as it was live)
        if (t[0] == 15) { var plan = com.claudemod.entity.nav.WaysOut.boreOn(c, level, to, true); s2611Plan = String.valueOf(plan) + " [rock " + com.claudemod.entity.nav.WaysOut.rock(c, level, me.below()) + ", unseen " + com.claudemod.entity.nav.WaysOut.unseenRock(c, me.below(2)) + "/" + com.claudemod.entity.nav.WaysOut.unseenRock(c, me.below(3)) + ", seen open " + com.claudemod.entity.life.CaveMap.seenOpen(c, me.below(2)) + "]"; if (plan != null) c.tasks.addAll(plan); return true; }
        if (t[0] == 15 + 100) {
            boolean refused = false; for (int k = 1; k <= 3; k++) refused |= c.attempts.last(com.claudemod.entity.life.Attempts.Kind.BREAK, me.below(k)) != null;
            String plan = s2611Plan; c.tasks.clear(); c.dropCurrent = true;
            check(!refused, "on a floor over a cave: a dug way down under his feet he's handed, and its first dig refused for the drop: " + (plan.length() > 240 ? plan.substring(0, 240) : plan));
            pass(stage, t, "no way down handed that his dig refuses: " + (plan.length() > 160 ? plan.substring(0, 160) : plan)); }
        return true;
    }
    /** Stage 2606 (rehearsal s1-2812 15:22:46-15:22:56 on 28129b98: out of his shaft in the lake by his house, swimming at its edge under its sand bank, "sand at 374, 62, -247 in his way ... (swimming): cut it", "sand over 374, 62, -247 comes down into it: dug again till it stays open", the bank's sand down on him, 8 hits in the wall, 20 -> 13, and a dent in the bank's top). Here: him in a pond at its east edge, a sand bank 4 high east of him, the land beyond: out of the water without the bank's sand down on him or its top dug. */
    private static float s2606Low = 20;
    private static boolean st2606(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(6, 2, 6)), goal = o.offset(10, 3, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); s2606Low = 20; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -6, -6), o.offset(14, 8, 6))) level.setBlock(q, (q.getY() < o.getY() - 5 ? Blocks.STONE : q.getX() > o.getX() && q.getY() <= o.getY() + 2 ? Blocks.SAND : q.getY() <= o.getY() + 2 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2); // the bank: sand to 3 over the water east, the land beyond on its top; stone round the rest
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -5, -3), o.offset(0, 0, 3))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2); // the pond: 6 deep, its surface at his feet, afloat as he was out of his shaft
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(32))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SHOVEL)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            c.tasks.add(new Task.GoTo(goal, 1.5)); return true;
        }
        if (t[0] == 12) c.setHealth(20); // (the arena set round him where the last stage left him: a hit in the wall before he's placed isn't the bank's)
        if (t[0] > 12) s2606Low = Math.min(s2606Low, c.getHealth());
        boolean there = c.blockPosition().distSqr(goal) <= 9, out = t[0] >= 10 + 20 * 60;
        if (there || out) { int dug = 0, cut = 0; for (int dx = 1; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) { if (!level.getBlockState(o.offset(dx, 2, dz)).is(Blocks.SAND)) dug++; for (int dy = 0; dy <= 1; dy++) if (!level.getBlockState(o.offset(dx, dy, dz)).is(Blocks.SAND)) cut++; } // the bank's top by the pond (a step cut into it is one cell), and the bank under it at the water
            String at = c.blockPosition().toShortString(); float low = s2606Low; c.tasks.clear(); c.dropCurrent = true;
            check(there, "not up on the land in 60 s: at " + at);
            check(low >= 20 && cut == 0 && dug <= 1, "out of the pond: the bank cut at the water (" + cut + " cell(s)), " + dug + " cell(s) of its top gone, lowest health " + low + " (the sand down on him)");
            pass(stage, t, "out over the bank, its top whole, health " + low + ", " + (t[0] - 10) / 20 + " s"); }
        return true;
    }
    /** Stage 2602 (rehearsal s1-5c1c on 3268b204: "[Claude trip] plan ... B, C" 15 times in 25 min, the same order each time, the plan made again every 5 s it was asked, its route searches 4 to 1761 ms, 2 lag ticks). Here: his run to two piles in the Nether on, him standing still in the Overworld: in 60 s the plan isn't made again more than twice with nothing it depends on changed. */
    private static int s2602Made, s2602Last = Integer.MIN_VALUE;
    private static boolean st2602(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(14100, 60, 9900), pa = o.offset(300, 3, 0), pb = o.offset(330, 3, 40);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TripPlan.aim(c, null); s2602Made = 0; s2602Last = Integer.MIN_VALUE; } // (aim: the stage before's pile at these same coords, still aimed at, re-aimed him "from 14400, 63, 9900 to 14400, 63, 9900" and walked him off: 5 re-plans in a batch)
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] > 4 && t[0] % 10 == 0) for (BlockPos p : new BlockPos[] {o, pa, pb}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(p), 2, p);
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 16)); c.playerGoal = "beat the ender dragon";
            for (BlockPos p : new BlockPos[] {pa, pb}) { var it = new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); com.claudemod.entity.life.DeathLog.died(c, nl, p, java.util.List.of(it)); }
            com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, h.absolutePos(new BlockPos(8, 2, 30)), "him", "lit"); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, o, "him", "lit");
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.tasks.add(new Task.Wait(20 * 120, false)); c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1));
            com.claudemod.entity.life.TripPlan.firstPile(c, level); return true;
        }
        if (t[0] < 12) return true;
        try { var f = com.claudemod.entity.life.TripPlan.class.getDeclaredField("memo"); f.setAccessible(true); Object[] m = ((java.util.Map<java.util.UUID, Object[]>) f.get(null)).get(c.getUUID()); if (m != null && (int) m[0] != s2602Last) { s2602Last = (int) m[0]; s2602Made++; } } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
        if (t[0] >= 12 + 20 * 60) { int n = s2602Made; c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.playerGoal = null;
            check(n <= 3, "standing still 60 s on his run, nothing it depends on changed: the plan made again " + n + " times"); pass(stage, t, "the plan made " + n + " time(s) in 60 s standing still"); }
        return true;
    }
    /** Stage 2601 (rehearsal s1-5c1c 13:36:04-13:36:33 on 3268b204: in the field 50 off his two furnaces, cobble on him, "smelt cooked_salmon x3 -> ... craft furnace 1 ...": a crafting table put down, a furnace made and set down there for 2 salmon; his own two never priced, Procure's 32-block cutoff with stone on him). Here: 2 raw salmon on him, stone and planks, his furnace 50 off on open ground: the walk to his own priced against making one, never a furnace made by a cutoff. */
    private static boolean st2601(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 4)), fur = me.offset(48, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); c.myStations.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-6, -1, -6), me.offset(54, 4, 6))) level.setBlock(q, (q.getY() < me.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2); // open ground to his furnace
            level.setBlock(fur, Blocks.FURNACE.defaultBlockState(), 3); c.myStations.add(fur.immutable()); level.setDayTime(6000);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(64))) e.discard();
            c.getInventory().clearContent(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.SALMON, 2), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.SPRUCE_PLANKS, 8), new ItemStack(Items.COAL, 4), new ItemStack(Items.IRON_PICKAXE)}) c.getInventory().add(x);
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "smelt", "cooked_salmon", 2); String q = c.skillQueue + " " + c.tasks;
            boolean made = r.contains("craft furnace") || q.contains("target=furnace") || r.contains("crafting table");
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); c.myStations.clear(); level.setBlock(fur, Blocks.AIR.defaultBlockState(), 3);
            check(!made, "his furnace 48 off on open ground, stone on him: a furnace made for 2 salmon, his own not priced: " + r + " | " + (q.length() > 200 ? q.substring(0, 200) : q));
            pass(stage, t, "2 salmon, his furnace 48 off: " + r); return true;
        }
        return true;
    }
    /** Stage 2599 (with 2597, rehearsal s1-5c1c 13:25:39-13:26:59: his walk to #7 written off by the clock, rung 2; enter_portal's "his walk to it 0 s ago left him no nearer ... no failed walk to it on record: taken off him ...; walking again" queued the same walk every tick and the Watchdog refused it each time, "round in circles"). Here: his portal 100 off, the walk to it written off: enter_portal says so, never queues the walk his watchdog won't run. */
    private static boolean st2599(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(4, 2, 0)), portal = me.offset(100, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.Watchdog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, portal, "him", "lit");
            String k = com.claudemod.entity.life.Watchdog.key(new Task.GoTo(portal, 2)); com.claudemod.entity.life.Watchdog.writtenOff(c, k, "walking to " + portal.toShortString() + ", no nearer in 45 s");
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.getInventory().clearContent(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COOKED_BEEF, 32), new ItemStack(Items.CHARCOAL, 8), new ItemStack(Items.TORCH, 32), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.OAK_LOG, 32)}) c.getInventory().add(x); // (his kit on him: the walk is the step, as on his run live)
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1); boolean walk = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo gt && gt.pos().equals(portal));
            c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.Watchdog.reset(c);
            check(!walk, "his walk to his portal written off (rung " + 2 + "), enter_portal queued it again: " + r);
            pass(stage, t, "the walk to his portal written off: " + r); return true;
        }
        return true;
    }
    /** Stage 2684 (stage 2681's first build on e521c58d: his table taken up from a pit 2 deep, the pickup's way out "MAY_DIG: 1 digs, 0 blocks put down, 2 walks", a step cut into the grass bank and walked up; the cell stayed open at the land's face). Out of a pit 2 deep onto the grass by a made way: whatever he opens in the land's face goes back with the ground's own block, or a block he steps up on comes back up; no hole left at the surface. */
    private static boolean st2684(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 0, 8)), goal = h.absolutePos(new BlockPos(10, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.house = null; ClaudeBodyTest.flatBox(h); level.setDayTime(6000); s2684Out = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(40))) m.discard();
            level.setBlock(me, Blocks.AIR.defaultBlockState(), 3); level.setBlock(me.above(), Blocks.AIR.defaultBlockState(), 3); // (a pit 2 deep in the grass)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); if (s2684Blocks) { c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.DIRT, 7)); } // (with blocks: a step put down and taken back is his to price; without: the step cut, and its fill)
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; com.claudemod.entity.life.TempLedger.reset(c);
            return true; }
        if (t[0] == 30) { c.tasks.clear(); c.tasks.add(new Task.GoTo(goal, 0.9)); c.dropCurrent = true; return true; }
        if (t[0] < 30) return true;
        if (s2684Out < 0 && c.blockPosition().distSqr(goal) <= 2 * 2) s2684Out = t[0];
        boolean idle = c.tasks.isEmpty() && c.currentTask == null;
        if (!(s2684Out > 0 && idle) && t[0] < 30 + 20 * 25) return true;
        java.util.List<String> holes = new java.util.ArrayList<>(), odd = new java.util.ArrayList<>();
        for (int x = 4; x <= 11; x++) for (int z = 6; z <= 10; z++) { BlockPos q = h.absolutePos(new BlockPos(x, 1, z)); if (q.equals(me.above())) continue; var st = level.getBlockState(q); if (st.isAir()) holes.add(q.subtract(me).toShortString()); else if (!st.is(Blocks.GRASS_BLOCK) && !st.is(Blocks.DIRT)) odd.add(q.subtract(me).toShortString() + " " + st.getBlock().getName().getString()); BlockPos up = q.above(); if (!level.getBlockState(up).isAir()) odd.add(up.subtract(me).toShortString() + " " + level.getBlockState(up).getBlock().getName().getString()); }
        String at = c.blockPosition().subtract(me).toShortString(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent();
        check(s2684Out > 0, "setup: not out of his pit to the goal in 25 s (at " + at + " of the pit)");
        check(holes.isEmpty(), "out of his pit onto the grass: the land's face left open at " + holes + " (of the pit)");
        check(odd.isEmpty(), "out of his pit onto the grass: blocks of his left at the land's face " + odd);
        if (!s2684Blocks) { s2684Blocks = true; t[0] = 0; return true; } // (again, with blocks on him)
        s2684Blocks = false; pass(stage, t, "out in " + (s2684Out - 30) / 20.0 + " s with blocks on him and without, the land's face whole both times"); return true;
    }
    private static int s2684Out = -1; private static boolean s2684Blocks;
    /** Stage 2681 (rehearsal s1-362d 14:06:31-37 on 362de223: his crafting table set on the grass by his house at 404, 70, -244, taken back up from below it through the grass at 402, 68, -243 and 403, 69, -243: "cobblestone at 404, 70, -244 put down by WorkGoal.doBreak:3018: his build, it stays", and at both grass cells; cobble at the land's face where grass and air were). His table on the grass, taken up from a hole through the grass in the way: the grass cell gets the ground's own block, the table's open-air cell stays open. */
    private static boolean st2681(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos tb = h.absolutePos(new BlockPos(8, 2, 8)), way = h.absolutePos(new BlockPos(7, 1, 8)), way1 = h.absolutePos(new BlockPos(6, 0, 8)), me = h.absolutePos(new BlockPos(5, -1, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.house = null; ClaudeBodyTest.flatBox(h); level.setDayTime(6000); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(tb).inflate(40))) m.discard();
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) { int top = x <= 5 ? -2 : x == 6 ? 0 : 1; for (int y = -3; y <= 13; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), (y > top ? Blocks.AIR : y == top ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(), 3); } // (a bank of grass rising a block a step to the grass his table stands on, him at its foot in the low ground: every line to it through the bank's grass, as live from 401, 67, -242 through 402, 68 and 403, 69)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.DIRT, 7)); // (as live: cobble and some dirt on him)
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setYRot(-90); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null;
            level.setBlock(tb, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.currentTask = new Task.Place(tb, Items.CRAFTING_TABLE); com.claudemod.entity.life.TempLedger.placed(c, level, tb, Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null; if (!c.tempStations.contains(tb)) c.tempStations.add(tb); // (his for-now table, put down on the grass)
            return true; }
        if (t[0] == 30) { c.tasks.clear(); c.tasks.add(new Task.Break(tb)); c.dropCurrent = true; return true; }
        if (t[0] < 30) return true;
        boolean done = !level.getBlockState(tb).is(Blocks.CRAFTING_TABLE) && c.tasks.isEmpty() && c.currentTask == null;
        if (!done && t[0] < 30 + 20 * 20) return true;
        String tbNow = level.getBlockState(tb).getBlock().getName().getString(), wayNow = level.getBlockState(way).getBlock().getName().getString(); boolean got = c.getInventory().countItem(Items.CRAFTING_TABLE) > 0;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.tempStations.remove(tb); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent();
        check(!level.getBlockState(tb).is(Blocks.CRAFTING_TABLE) && got, "setup: his table not taken back up in 20 s (" + tbNow + ", in his pack " + got + ")");
        String way1Now = level.getBlockState(way1).getBlock().getName().getString(); check(!level.getBlockState(way).is(Blocks.COBBLESTONE) && !level.getBlockState(way).isAir() && !level.getBlockState(way1).is(Blocks.COBBLESTONE) && !level.getBlockState(way1).isAir(), "the grass dug to reach his table: " + way1Now + ", " + wayNow + " there now, never cobble or a hole at the land's face");
        check(level.getBlockState(tb).isAir(), "his table's cell, open air on the grass before it: " + tbNow + " there now");
        pass(stage, t, "the grass cells " + level.getBlockState(way1).getBlock().getName().getString() + ", " + wayNow + ", the table's cell " + tbNow); return true;
    }
    /** Stage 2678 (rehearsal s1-362d 13:44:28.799-.808 on 362de223: "out of his cover, then on to 537, -18, -213 where he was going: no walk of his queued to take him there, no step waiting", then 8 ms on "the run back first, by the rules"; the walk, 45 legs, ran to his portal with "step: -", the run's prep never asked at home, and from the portal "craft fishing_rod -> my string is in my chest at 384, 69, -250"). Shut in with nothing queued, out by a tunnel, then his run's own step queued: the walk his way out put on goes, the tunnel stays. */
    private static boolean st2678(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)); java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { put.add(o.relative(d)); put.add(o.relative(d).above()); } put.add(o.above(2));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); s2678Said = null; }
        c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] == 10) {
            for (int x = -2; x <= 18; x++) for (int z = -2; z <= 18; z++) for (int y = -6; y <= 12; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), (y <= 6 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2 | 16);
            for (int y = 0; y <= 1; y++) level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2 | 16); for (BlockPos q : put) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); level.setDayTime(6000);
            com.claudemod.entity.life.DeathLog.reset(c); BlockPos pp = o.offset(10, 5, 0); var e = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); e.setDeltaMovement(0, 0, 0); level.addFreshEntity(e);
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(e)); // (his pile on file, up on the land over him: where he was going)
            return true; }
        if (t[0] < 30) return true;
        if (t[0] == 30) { c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.work.shutInForTest(o, put); c.work.tunnelFromCoverForTest(3, net.minecraft.core.Direction.EAST, 4); s2678Said = String.valueOf(c.tasks); return true; } // shut in with nothing queued, then "down 3, tunnel east": his way out, and the walk on to where he was going after it
        if (t[0] == 31) { c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); return true; } // (the plan's start, a tick on: the run back first)
        if (t[0] < 40) return true;
        String q = String.valueOf(c.tasks), cur = String.valueOf(c.currentTask); BlockPos pp = o.offset(10, 5, 0); boolean walk = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo go && go.pos().distSqr(pp) <= 3 * 3) || c.currentTask instanceof Task.GoTo cg && cg.pos().distSqr(pp) <= 3 * 3;
        boolean tunnel = c.tasks.stream().anyMatch(x -> x instanceof Task.Bore || x instanceof Task.Break) || c.currentTask instanceof Task.Bore || c.currentTask instanceof Task.Break;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); com.claudemod.entity.life.DeathLog.reset(c); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(24))) e.discard();
        check(String.valueOf(s2678Said).contains("GoTo"), "setup: his way out put no walk on to where he was going: " + s2678Said);
        check(tunnel, "his way out of his box went with the walk: " + cur + " / " + q);
        check(!walk, "his run's own step queued a tick after his way out: the walk on to where he was going still in front of it (" + cur + " / " + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
        pass(stage, t, "the walk gave way, his way out kept: " + cur); return true;
    }
    private static String s2678Said;
    /** Stage 2677 (rehearsal s1-fdc4 12:09:59-12:11:39 on fdc46b48: "kit.food ...: fish with a rod ~676 s (7 fish ...)" priced with dusk ~2 min off, as if all of it were day; 100 s on "fish with a rod out (it's night ...; the hunt waits for first light)", and its own steps, logs 76 off up top for the rod, ran in the dark). Stage 1908's pond and rod: the rod's price at dusk ~90 s off counts its part after dark at the night's price, dearer than the same at mid-morning. */
    private static boolean st2677(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(3000); ClaudeBodyTest.flatBox(h); }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(80))) e.discard();
            for (int x = 10; x <= 14; x++) for (int z = 8; z <= 12; z++) level.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.WATER.defaultBlockState(), 2); // a pond, one deep
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 16)); // (a few fish short: a job of a minute or two, all of it by day mid-morning)
            BlockPos me = h.absolutePos(new BlockPos(5, 2, 10)); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
            c.attempts.counters.put("searchT", 20 * 360); // (his search for animals empty already)
        }
        if (t[0] > 10 && t[0] < 70) { c.tasks.clear(); c.skillQueue.clear(); level.setDayTime(3000); }
        if (t[0] == 70) {
            var rod = java.util.regex.Pattern.compile("fish with a rod ~(\\d+) s");
            level.setDayTime(3000); com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); String day = com.claudemod.director.Kit.foodSaidTest(c); var md = rod.matcher(day); int dayS = md.find() ? Integer.parseInt(md.group(1)) : -1;
            level.setDayTime(13188 - 20 * 90); com.claudemod.director.Kit.forgetFoodAsk(c); com.claudemod.director.Kit.foodAsk(c); String dusk = com.claudemod.director.Kit.foodSaidTest(c); var mk = rod.matcher(dusk); int duskS = mk.find() ? Integer.parseInt(mk.group(1)) : -1;
            level.setDayTime(6000); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.attempts.clear(); c.prefs.remove("stay_close"); com.claudemod.director.Kit.forgetFoodAsk(c);
            for (int x = 10; x <= 14; x++) for (int z = 8; z <= 12; z++) level.setBlock(h.absolutePos(new BlockPos(x, 1, z)), Blocks.DIRT.defaultBlockState(), 2);
            check(dayS > 90 && dayS < 400, "set up: the rod priced mid-morning, a job longer than the 90 s to dusk, all by day: " + day);
            check(duskS > dayS, "the rod's ~" + dayS + " s job priced with dusk 90 s off at ~" + duskS + " s, as if all of it were day (" + dusk + ")");
            pass(stage, t, "the rod ~" + dayS + " s mid-morning, ~" + duskS + " s with dusk 90 s off");
        }
        return true;
    }
    /** Stage 2673 (rehearsal s1-fdc4 12:18:53-59 on fdc46b48: up his shaft at 582, -259 from the cave, its last cells the land's dirt; each dirt he dug fell into the cell under him and was still lying there as his pillar's block went in ("the Dirt in 582, 71, -259 pops up onto the block when it goes in"), none on him yet, so cobble went in: the land's face at 71-72 cobble where it was dirt, 4 dirt on him a second later). The land there: rock to 70, dirt 71-74, the grass over it, the land at 76 (his shaft's 'the land at y 76'), so 71-72 were under the 3 cells his shaft gave the ground's own block. Here: the same, rock, 4 cells of dirt and the grass, no dirt on him: the land's dirt put back as dirt, never cobble. */
    private static boolean st2673(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos foot = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s2673Said = null; }
        if (t[0] == 10) {
            for (int x = -8; x <= 24; x++) for (int z = -8; z <= 24; z++) for (int y = -3; y <= 14; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), (y <= 4 ? Blocks.STONE : y <= 8 ? Blocks.DIRT : y == 9 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 2); // rock, then the land's dirt and grass: the land at y 10
            level.setBlock(foot, Blocks.AIR.defaultBlockState(), 2); level.setBlock(foot.above(), Blocks.AIR.defaultBlockState(), 2); // (the cave's end: him in the rock under the land)
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(foot).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            level.setDayTime(6000); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.TORCH, 13)); // (no dirt on him, his torches, as live)
            c.teleportTo(foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
        }
        if (t[0] == 20) { c.tasks.clear(); c.tasks.add(new Task.Shaft(foot, h.absolutePos(new BlockPos(8, 10, 8)).getY())); c.dropCurrent = true; }
        if (t[0] <= 20) return true;
        boolean out = c.getBlockY() >= h.absolutePos(new BlockPos(8, 10, 8)).getY() && c.onGround() && c.tasks.stream().noneMatch(x -> x instanceof Task.Shaft) && !(c.currentTask instanceof Task.Shaft);
        if (!out && t[0] < 20 + 20 * 40) return true;
        String face = ""; boolean cob = false; for (int y = 5; y <= 9; y++) { var st = level.getBlockState(h.absolutePos(new BlockPos(8, y, 8))); face += (face.isEmpty() ? "" : ", ") + st.getBlock().getName().getString(); if (st.is(Blocks.COBBLESTONE) || st.getCollisionShape(level, h.absolutePos(new BlockPos(8, y, 8))).isEmpty()) cob = true; }
        c.tasks.clear(); c.dropCurrent = true;
        check(out, "setup: not up his shaft onto the land in 40 s (at " + c.blockPosition().subtract(foot).toShortString() + ", " + c.currentTask + ")");
        check(!cob, "up his shaft through the land's dirt with none on him: the land's cells are " + face + " (its 4 dirt and the grass, bottom up)");
        pass(stage, t, "the land's face: " + face); return true;
    }
    private static String s2673Said;
    /** Stage 2593 (rehearsal s1-ea5a 12:21:39-12:21:47 on ea5a8fad: his shaft 2 short of the land at 586, 72, -251, a spider and two zombies at its top; out of it by the fight, "out at 590, 73, -250 already (65 up in 85 s, the shaft for y 73): its 2 step(s) left dropped", and its top stayed open in the grass, 586, 72-73, -251). Here: a hill of rock, his shaft up it with his pillar to 3 short of the land, its top 2 cells open, him out on the land beside it by another job, the shaft still queued behind that job: the top closed at the land's face. In 20 s. */
    private static BlockPos s2593Col;
    private static boolean st2593(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos foot = h.absolutePos(new BlockPos(8, 2, 8)), top1 = foot.above(3), top2 = foot.above(4); // (the hill's top block at foot + 4: the land at foot + 5)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; s2593Col = foot; c.prefs.put("stay_close", "no"); }
        if (t[0] == 10) {
            for (int x = -8; x <= 24; x++) for (int z = -8; z <= 24; z++) for (int y = -3; y <= 12; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), y <= 6 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); // a hill of rock, its top at y 6
            for (int y = 2; y <= 6; y++) level.setBlock(foot.atY(h.absolutePos(new BlockPos(0, y, 0)).getY()), Blocks.AIR.defaultBlockState(), 2); // his shaft's column, dug
            for (int y = 2; y <= 4; y++) level.setBlock(foot.atY(h.absolutePos(new BlockPos(0, y, 0)).getY()), Blocks.COBBLESTONE.defaultBlockState(), 2); // his pillar up it, 2 short of the top
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(64))) e.discard();
            level.setDayTime(6000);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.DIRT, 16));
            BlockPos out = h.absolutePos(new BlockPos(10, 7, 8)); c.teleportTo(out.getX() + 0.5, out.getY(), out.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
        }
        BlockPos h1 = h.absolutePos(new BlockPos(8, 5, 8)), h2 = h.absolutePos(new BlockPos(8, 6, 8)); // (the shaft's top 2 cells, left open)
        if (t[0] == 14) { // (out on the land by another job, the shaft still queued behind it, as live by the fight)
            try { var sh = new Task.Shaft(foot, h.absolutePos(new BlockPos(8, 7, 8)).getY()); var wg = com.claudemod.entity.goals.WorkGoal.class;
                var f = wg.getDeclaredField("shaftRun"); f.setAccessible(true); f.set(c.work, sh); f = wg.getDeclaredField("shaftLast"); f.setAccessible(true); f.set(c.work, h1);
                f = wg.getDeclaredField("shaftFrom"); f.setAccessible(true); f.setInt(c.work, foot.getY()); f = wg.getDeclaredField("shaftStart"); f.setAccessible(true); f.setInt(c.work, c.tickCount);
                c.tasks.clear(); c.tasks.add(new Task.Wait(60, false)); c.tasks.add(sh); c.dropCurrent = true;
            } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
        }
        if (t[0] > 14) {
            boolean shut = !level.getBlockState(h2).getCollisionShape(level, h2).isEmpty(); // (the cell at the land's face: under it, out of sight, may stay open)
            if (shut) { String l = level.getBlockState(h2).getBlock().getName().getString(); c.tasks.clear(); c.dropCurrent = true; pass(stage, t, "out of his shaft beside it by another job, its top closed at the land's face in " + (t[0] - 14) / 20 + " s: " + l); return true; }
            if (t[0] >= 14 + 20 * 20) { String now = c.currentTask + " " + c.tasks; c.tasks.clear(); c.dropCurrent = true; check(false, "20 s out of his shaft beside it by another job, its top still open at the land's face: " + (now.length() > 200 ? now.substring(0, 200) : now)); }
        }
        return true;
    }
    /** Stage 2592 (rehearsal s1-ea5a 12:11:04 on ea5a8fad: in his shaft at 367, 63, -278, sea level, 3 under the land, "up out of the ground at 367, 63, -278 on the run to his pile: the run back to my things needs obtain cooked_cod first", 6 tasks dropped with the Shaft among them: the walk dug out through the bank and left the shaft's top open in the grass). Here: stage 2423's run (his pile by a fortress in the Nether, no meal, a rod, a pond), him in his shaft in a pillar of rock at one under sea level, the land 5 over him: on up his shaft to the land, never set aside under it. In 60 s. */
    private static BlockPos s2592Me; private static int s2592Top, s2592Gone = -1;
    private static boolean st2592(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return climb(stage, t, c, h, level, mock, false); }
    /** Stage 2596 (rehearsal s1-5c1c 13:30:51 on 5c1c4202: on his walker's own pillars up under his house at 384, 63, -251, sea level, 6 under the land, "up out of the ground ... needs obtain cooked_cod first": the climb set aside). As 2592, his climb his own pillar up an open column 5 under sea level to 3 over it, under the land's top block: never set aside under it. In 60 s. */
    private static boolean st2596(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return climb(stage, t, c, h, level, mock, true); }
    private static boolean climb(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, boolean pillar) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(14100, 60, 9900), pile = o.offset(300, 3, 0); int sea = level.getSeaLevel();
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); s2592Gone = -1; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] > 4 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.playerGoal = "beat the ender dragon"; c.ironSetMade = true;
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null;
            com.claudemod.entity.life.Atlas.note(c, nl, "fortress", pile.offset(10, -3, 5));
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st -> new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, st);
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_PICKAXE)), at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.BLAZE_ROD, 1))));
            var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1); d.threat = 3; d.hit = 8;
            int up = pillar ? 10 : 4; BlockPos me = h.absolutePos(new BlockPos(8, 2, 8)).atY(sea - (pillar ? 5 : 1)); s2592Me = me;
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-8, -2, -8), me.offset(8, up, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); // a hill of rock, its top at sea level + 3 (+ 5 for the pillar's): the land over him
            if (pillar) for (int y = 2; y < up; y++) level.setBlock(me.above(y), Blocks.AIR.defaultBlockState(), 2); // (the column he climbs on his own pillar, open to under the land's top block)
            for (BlockPos q : BlockPos.betweenClosed(me.offset(3, up - 1, -2), me.offset(8, up, 2))) { level.setBlock(q, Blocks.WATER.defaultBlockState(), 2); com.claudemod.entity.life.Perception.sawCell(c, level, q.immutable()); } // (a pond on the hill he has seen, a rod on him: the run's food asked up top, as live by the river he fished)
            level.setBlock(me, Blocks.AIR.defaultBlockState(), 2); level.setBlock(me.above(), Blocks.AIR.defaultBlockState(), 2); // his shaft's cell in it
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0;
        }
        if (t[0] == 20) {
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.skillQueue.clear(); c.tasks.clear(); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k); com.claudemod.director.Kit.forgetFoodAsk(c);
            c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1));
            s2592Top = com.claudemod.entity.nav.WaysOut.land(level, s2592Me); if (pillar) { s2592Top -= 3; c.tasks.add(new Task.Pillar(8)); c.tasks.add(new Task.Wait(100, false)); } else c.tasks.add(new Task.Shaft(s2592Me, s2592Top)); // (on his run's way up, as live: his shaft; his walker's own pillar up, to under the land's top block)
        }
        if (t[0] > 20) {
            int y = c.getBlockY(); boolean shaft = pillar ? c.currentTask instanceof Task.Pillar || c.currentTask instanceof Task.Wait || c.tasks.stream().anyMatch(x -> x instanceof Task.Pillar || x instanceof Task.Wait) : c.currentTask instanceof Task.Shaft || c.tasks.stream().anyMatch(x -> x instanceof Task.Shaft);
            if (y >= s2592Top) { String up = c.lastSkillLine; c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; com.claudemod.entity.life.DeathLog.reset(c); pass(stage, t, "up his shaft to the land at y " + y + " in " + (t[0] - 20) / 20 + " s; then: " + up); return true; }
            if (!shaft && y < s2592Top) { if (s2592Gone < 0) s2592Gone = t[0]; } else s2592Gone = -1;
            if (s2592Gone > 0 && t[0] - s2592Gone > 10 || t[0] > 20 + 20 * 60) { String now = c.lastSkillLine + " | " + c.currentTask + " " + c.tasks; c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; com.claudemod.entity.life.DeathLog.reset(c); check(false, "his shaft set aside at y " + y + ", " + (s2592Top - y) + " under the land (sea level " + sea + "): " + (now.length() > 300 ? now.substring(0, 300) : now)); }
        }
        return true;
    }
    /** Stage 2591 (rehearsal s1-ea5a 12:26:18-12:29:13 on ea5a8fad: his bore toward his portal dropped off a ledge, queuing a walk to 594, 14, -241; a creeper, a run, his box at 571, 9, -226; out of it by "down 3, tunnel west, 34 blocks" to 538, 6, -226 by his portal, and the queue from before the box (that walk, the bore's leg to 582, 6, -241, a tidy fetch's dig, then his portal) walked him 58 back into the crowd he'd boxed from: fight, run, fight, 20 -> 8 HP). Here: shut in a cell in solid stone, his queue from before it a walk 12 back west, a bore on west, a dig there, then the walk on 24 east, and a meal; out of his box by a tunnel 16 east: on east from where he comes out, never back west, the meal kept. In 90 s. */
    private static int s2591Least;
    private static boolean st2591(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2591Least = 0; c.nextPlanTick = c.tickCount + 20 * 600; }
        if (t[0] == 10) {
            for (int x = -24; x <= 40; x++) for (int z = -4; z <= 20; z++) for (int y = -3; y <= 7; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), x == 8 && (y == 2 || y == 3) && z == 8 ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2); // his box: a cell in solid rock
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(64))) e.discard();
            level.setDayTime(6000);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 4));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
        }
        if (t[0] == 14) { // (his queue from before the box, as live: a leg back where he came from, its bore on, a tidy dig there, then where he's going)
            c.tasks.clear(); c.tasks.add(new Task.Eat(Items.COOKED_BEEF)); c.tasks.add(new Task.GoTo(me.west(12), 1.0)); c.tasks.add(new Task.Bore(me.west(16), me.getY())); c.tasks.add(new Task.Break(me.west(16).above(3))); c.tasks.add(new Task.GoTo(me.east(24), 1.0)); // (and a meal, bound to no spot: rehearsal s1-5c1c 13:22:40, his queued meal went with the rest at low health)
            c.work.tunnelFromCoverForTest(0, net.minecraft.core.Direction.EAST, 16);
            if (c.tasks.stream().noneMatch(x -> x instanceof Task.Eat)) { String q = String.valueOf(c.tasks); c.tasks.clear(); c.dropCurrent = true; check(false, "out of his box: his queued meal dropped with the stale walk: " + (q.length() > 200 ? q.substring(0, 200) : q)); }
        }
        if (t[0] > 14) {
            c.setHealth(20); c.getFoodData().setFoodLevel(20);
            int dx = c.blockPosition().getX() - me.getX(); s2591Least = Math.min(s2591Least, dx);
            if (dx <= -3) { String now = String.valueOf(c.currentTask) + " " + c.tasks; c.tasks.clear(); c.dropCurrent = true; check(false, "out of his box by a tunnel 16 east, then back west to " + dx + " of it on his queue from before the box: " + (now.length() > 300 ? now.substring(0, 300) : now)); }
            if (dx >= 20) { c.tasks.clear(); c.dropCurrent = true; pass(stage, t, "out by the tunnel and on east to " + dx + " in " + (t[0] - 14) / 20 + " s, never back west of " + s2591Least); return true; }
            if (t[0] >= 14 + 20 * 90) { String now = String.valueOf(c.currentTask) + " " + c.tasks; c.tasks.clear(); c.dropCurrent = true; check(false, "90 s and at " + dx + " east of his box (least " + s2591Least + "), doing " + (now.length() > 300 ? now.substring(0, 300) : now)); }
        }
        return true;
    }

    /** Stage 2586 (rehearsal 12-17 on 904b9f35, World 21's copy: "0 iron and 3 diamonds on hand (pocket and chests): making craft diamond_pickaxe 1 now" at 10:21:42, 1 s into enter_portal on his run to his piles, 2 blocks from the chest; it came up 207 s on at 565, 7, -251 in a mob cave, "my diamond is in my chest at 385, 69, -252, getting it", 190 back, and the run was given up behind a creeper on that way. His diamond pickaxe lay in the run's second pile all along: the rule read the first pile alone). Here, his run back to his pile queued each time: (1) 3 diamonds on him, his diamond pickaxe in a second pile in the Nether: none made again; (2) the diamonds in his chest 64 off: no piece queued for them; (3) the piece, queued when he was by the chest, comes up 64 off: no walk to the chest, the step over; (4) 2 from his chest, 3 diamonds on him, his run back about to start: the piece goes in front of it (the rule's switch on for that step's start alone). Each check's own line: a red one says which. */
    private static String s2586Q1, s2586Q2, s2586Next, s2586Q4, s2586Q5; private static java.util.List<String> s2586Lines; private static int s2586T4 = -1; private static boolean s2586Done3;
    private static boolean st2586(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58600, 70, 58600), chest = o.offset(64, 0, 0), pile = o.offset(-14, 0, 0); String dim = level.dimension().location().getPath();
        var run = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; com.claudemod.entity.life.DeathLog.reset(c); level.setDayTime(6000); s2586Lines = new java.util.ArrayList<>(); s2586Q1 = s2586Q2 = s2586Next = s2586Q4 = null; s2586T4 = -1; s2586Done3 = false; }
        if (t[0] == 10) {
            for (int x = -20; x <= 68; x++) for (int z = -4; z <= 4; z++) for (int y = -1; y <= 3; y++) level.setBlock(o.offset(x, y, z), (y < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STICK, 2), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.DIAMOND, 3)}) c.getInventory().add(it);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.fallDistance = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.prefs.put("stay_close", "no");
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(48))) e.discard();
            c.myStations.clear(); c.myStations.add(chest);
            try { var k = com.claudemod.entity.life.DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); k.setAccessible(true);
                com.claudemod.entity.life.DeathLog.of(c).add((com.claudemod.entity.life.DeathLog.Death) k.newInstance(dim, pile, level.getGameTime() - 20 * 60, "diamond_boots, diamond_chestplate, diamond_helmet, diamond_leggings, diamond_sword, ender_pearl 13", "pending", 0));
                com.claudemod.entity.life.DeathLog.of(c).add((com.claudemod.entity.life.DeathLog.Death) k.newInstance("the_nether", new BlockPos(40, 60, 40), level.getGameTime() - 20 * 60, "diamond_pickaxe, obsidian 4", "pending", 0)); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); return true; }
            c.skillQueue.add(run); /* (the run back queued, as at his respawn) */
        }
        if (t[0] == 14) {
            var next = com.claudemod.entity.life.DeathLog.next(c, dim); s2586Next = next == null ? "none" : next.at.toShortString();
            com.claudemod.director.ClaudeLife.ironPiecemealNow(c, level); s2586Q1 = String.valueOf(c.skillQueue); // (1)
            c.skillQueue.clear(); c.lastStep = null; com.claudemod.director.ClaudeLife.ironPiecemealNow(c, level); s2586Q5 = String.valueOf(c.skillQueue); c.skillQueue.clear(); c.skillQueue.add(run); // (5): the same, no run queued just now (its skip cleared it, rehearsal s1-5c1c 13:25:39-13:25:41: a diamond pickaxe made with his own in pile C)
            com.claudemod.entity.life.DeathLog.of(c).removeIf(d -> d.dim.equals("the_nether")); // (2) and (3): no pile with the pick in it, the diamonds in his chest
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STICK, 2), new ItemStack(Items.CRAFTING_TABLE)}) c.getInventory().add(it);
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.setItem(0, new ItemStack(Items.DIAMOND, 3));
            com.claudemod.entity.life.ChestLedger.look(c, level, chest);
            c.skillQueue.clear(); c.skillQueue.add(run); c.lastStep = null;
            com.claudemod.director.ClaudeLife.ironPiecemealNow(c, level); s2586Q2 = String.valueOf(c.skillQueue); // (2)
            c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("craft", "diamond_pickaxe", 1, "kit")); c.skillQueue.add(run); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.lastSkillLine = ""; // (3): as his rule queued it by the chest, come up here
        }
        if (t[0] > 14 && s2586T4 < 0) {
            String ln = c.lastSkillLine; if (ln != null && ln.startsWith("craft diamond_pickaxe") && (s2586Lines.isEmpty() || !s2586Lines.get(s2586Lines.size() - 1).equals(ln))) s2586Lines.add(ln);
            boolean fetch = s2586Lines.stream().anyMatch(x -> x.contains("getting it")), notNow = s2586Lines.stream().anyMatch(x -> x.contains("-> not now"));
            if (!s2586Done3 && !fetch && !notNow && t[0] < 14 + 100) return true;
            if (!s2586Done3) { s2586Done3 = true; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; }
            if (c.tickCount % 100 >= 25) return true; // (4) set up clear of the rule's own 5 s tick (50 of 100): only his next step's start asks it
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; // (4): 2 from his chest, 3 diamonds on him, nothing in the chest, his run back to start
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.clearContent(); com.claudemod.entity.life.ChestLedger.look(c, level, chest);
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.STICK, 2), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.DIAMOND, 3)}) c.getInventory().add(it);
            c.teleportTo(chest.getX() - 1.5, chest.getY(), chest.getZ() + 0.5); c.fallDistance = 0; c.skillQueue.add(run); s2586T4 = t[0];
            com.claudemod.entity.ClaudeSpawner.testing = false; // (the rule is off in stages: on for that step's start alone)
            return true;
        }
        if (s2586T4 > 0 && s2586Q4 == null) {
            if (c.lastStep == null && t[0] - s2586T4 < 15) return true;
            com.claudemod.entity.ClaudeSpawner.testing = true; s2586Q4 = c.lastStep == null ? "no step started" : c.lastStep.skill() + " " + c.lastStep.target() + ", then " + c.skillQueue;
            String q1 = s2586Q1, q2 = s2586Q2, q4 = s2586Q4, next = s2586Next, lines = String.valueOf(s2586Lines);
            boolean fetch = s2586Lines.stream().anyMatch(x -> x.contains("getting it")), notNow = s2586Lines.stream().anyMatch(x -> x.contains("-> not now"));
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; c.getInventory().clearContent(); c.myStations.clear(); com.claudemod.entity.life.DeathLog.reset(c);
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.clearContent();
            com.claudemod.entity.life.ChestLedger.forget(c, chest, "the stage is over"); level.setBlock(chest, Blocks.AIR.defaultBlockState(), 3);
            java.util.List<String> red = new java.util.ArrayList<>();
            if (!next.equals(pile.toShortString())) red.add("setup: the pile here not his run's next one (" + next + ")");
            if (String.valueOf(s2586Q5).contains("target=diamond_pickaxe")) red.add("(5) 3 diamonds on him, his diamond pickaxe in a pending pile, no run queued just now: another one queued: " + s2586Q5);
            if (q1.contains("target=diamond_pickaxe")) red.add("(1) 3 diamonds on him, his run back queued, his diamond pickaxe in the run's second pile: another one queued: " + q1);
            if (q2.contains("skill=craft")) red.add("(2) 3 diamonds in his chest 64 off, none on him, his run back to his pile 14 off queued: a piece queued for them: " + q2);
            if (fetch || !notNow) red.add("(3) his rule's diamond pickaxe came up 64 from the chest with its diamonds, his run back queued behind it: " + lines);
            if (!q4.startsWith("craft diamond_pickaxe")) red.add("(4) 2 from his chest with 3 diamonds on him, his run back starting: the first step " + q4);
            check(red.isEmpty(), String.join(" | ", red));
            pass(stage, t, "no pickaxe made with his own in the run's second pile, none queued for diamonds a trip off, the one queued by the chest ended where it came up: " + lines + "; by the chest the piece went first: " + q4);
        }
        return true;
    }
    /** Stage 2587 (rehearsal 12-17 on 904b9f35, World 21's copy, 10:28:07-10:36:46: "creeper 6 blocks off down here: walling it off at 483, 8, -251" in his own bore at health 20, food 20, by night; his walk to 483, 9, -251 on their side held "back among 1 ~1138 s against flee.job_drop_s 60: behind it till they're gone" and dropped after 60 s; then enter_portal's bore on through the rock refused at his plug and the wall beside it ("his escape plug, with them across it") for 7 min, enter_portal failed 3 times, never off: plugLeave asked its priced choice only unfed and by day). Here as live: a 1x2 cell in solid stone, his plug across its gap, a creeper 4 off beyond it, health 20, fed, at night; his job given again whenever his queue is empty: first the walk to the cell by the creeper, then the bore on past it. Once the hold's own 60 s is sat out he leaves by a tunnel that ends clear of it, the plug shut. In 150 s. Stage 2588: the bore alone. */
    private static boolean st2587(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return plugJob(stage, t, c, h, level, true); }
    private static boolean st2588(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) { return plugJob(stage, t, c, h, level, false); }
    private static net.minecraft.world.entity.monster.Creeper s2587C; private static BlockPos s2587At; private static String s2587Broke; private static int s2587Plugged = -1, s2587Jobs;
    private static boolean plugJob(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, boolean walkFirst) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); if (s2587C != null) s2587C.discard(); s2587C = null; s2587Broke = null; s2587Plugged = -1; s2587Jobs = 0; c.nextPlanTick = c.tickCount + 20 * 600; }
        BlockPos g0 = h.absolutePos(new BlockPos(8, 2, 5)), g1 = g0.above();
        if (t[0] == 10) {
            for (int x = -24; x <= 40; x++) for (int z = -24; z <= 30; z++) for (int y = -3; y <= 7; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), x == 8 && (y == 2 || y == 3) && z >= 4 && z <= 9 ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2); // his cell at z 4, the gap at z 5, the creeper's end at z 9: rock all round, as in his own bore
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(64))) e.discard();
            level.setDayTime(18000);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE));
            BlockPos me = h.absolutePos(new BlockPos(8, 2, 4)); s2587At = me; c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setYRot(0); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true;
            s2587C = EntityType.CREEPER.create(level); BlockPos wp = h.absolutePos(new BlockPos(8, 2, 9)); s2587C.moveTo(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5, 180, 0); s2587C.setNoAi(true); s2587C.setPersistenceRequired(); level.addFreshEntity(s2587C);
        }
        if (t[0] == 14) {
            try {
                var wg = com.claudemod.entity.goals.WorkGoal.class;
                var se = wg.getDeclaredMethod("setEscape", String.class, BlockPos.class, BlockPos.class); se.setAccessible(true); se.invoke(c.work, "gap", c.blockPosition().immutable(), g0);
                var ae = wg.getDeclaredMethod("atEscape", java.util.List.class); ae.setAccessible(true); Object r = ae.invoke(c.work, java.util.List.of(s2587C));
                var ce = wg.getDeclaredMethod("clearEscape"); ce.setAccessible(true); ce.invoke(c.work);
                if (!Integer.valueOf(2).equals(r)) s2587Broke = "setup: atEscape returned " + r + ", no plug";
            } catch (Exception e) { s2587Broke = "setup threw " + e; }
        }
        if (t[0] > 14) {
            if (s2587Broke != null) { String b = s2587Broke; if (s2587C != null) s2587C.discard(); check(false, b); }
            c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(18000); // (whole, fed, by night: nothing to wait for behind it)
            if (t[0] % 20 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(48))) if (e != s2587C) e.discard(); // (the dark's own spawns: not this stage's)
            boolean shut = !level.getBlockState(g0).getCollisionShape(level, g0).isEmpty() && !level.getBlockState(g1).getCollisionShape(level, g1).isEmpty();
            double off = Math.sqrt(c.blockPosition().distSqr(s2587At));
            if (t[0] == 30 && !shut) { level.setBlock(g0, Blocks.COBBLESTONE.defaultBlockState(), 3); level.setBlock(g1, Blocks.COBBLESTONE.defaultBlockState(), 3); shut = true; } // (the plug whole)
            if (s2587Plugged < 0) { if (shut) s2587Plugged = t[0]; else { check(t[0] < 14 + 20 * 10, "10 s and the gap isn't plugged: the stage proves nothing"); return true; } }
            if (!shut) { String at = c.blockPosition().toShortString(); s2587C.discard(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; check(false, "his plug opened with the creeper across it (at " + at + ", " + (t[0] - s2587Plugged) / 20 + " s after it went in)"); }
            if (off >= 12) { String at = c.blockPosition().toShortString(); s2587C.discard(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; pass(stage, t, "off by a tunnel to " + at + ", " + (int) off + " from his plug, " + (t[0] - s2587Plugged) / 20 + " s after it went in, the plug shut, " + s2587Jobs + " job(s) given"); return true; }
            if (t[0] >= s2587Plugged + 40 && c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty()) { // (his job again whenever his queue is empty, as his run's recover_drops gave enter_portal again live)
                s2587Jobs++; c.tasks.add(walkFirst && s2587Jobs == 1 ? new Task.GoTo(h.absolutePos(new BlockPos(8, 2, 8)), 1.0) : new Task.Bore(h.absolutePos(new BlockPos(8, 2, 28)), g0.getY()));
            }
            if (t[0] >= s2587Plugged + 20 * 150) { String now = String.valueOf(c.currentTask); s2587C.discard(); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; check(false, "150 s behind his plug at health 20, fed, at night, the creeper 4 off across it, " + s2587Jobs + " job(s) given: still " + (int) off + " from where he stood, doing " + now); }
        }
        return true;
    }
    /** Stage 2701 (rehearsal s1-dd23 21:30:14-21:33:59 on dd239e24: the walk to the fish skill's bank at 599, 63, -215, 50 up, met water behind the rock at 599, 48, -215; the plug "didn't go in" and dropStepsOn took "1 step(s) standing on it" with it: the walk to the bank, 15 up the same column. doFish then cast from the lake's floor at 600, 46, -215, 15 under the ice: 222 s in the water, 6 bites, 1 cod got). First the plug's drop as live: a walk onto the block goes, the walk 15 up its column stays. Then the cast: a tank 11 deep, the rod skill asked on its rim, him at its floor with the walk to the bank gone: he goes up to the bank and casts from there, and the catch comes to him. */
    private static boolean st2701(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos rim = h.absolutePos(new BlockPos(10, 13, 7)), floor = h.absolutePos(new BlockPos(7, 2, 7));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(6000); ClaudeBodyTest.flatBox(h); s2701Cast = -1; s2701Eye = 0; s2701Had = 0; s2701Say = ""; }
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000); }
        if (t[0] == 5) { // the plug's drop, as live: [the walk onto it, the walk 15 up its column, the rest]
            BlockPos p = h.absolutePos(new BlockPos(3, 5, 3)); c.tasks.clear(); c.tasks.add(new Task.GoTo(p.above(), 0.9)); c.tasks.add(new Task.GoTo(p.above(15), 0.6)); c.tasks.add(new Task.Wait(20, false));
            try { var m = com.claudemod.entity.goals.WorkGoal.class.getDeclaredMethod("dropStepsOn", BlockPos.class); m.setAccessible(true); m.invoke(c.work, p); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            String q = c.tasks.toString(); boolean onIt = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo g0 && g0.pos().equals(p.above())), up = c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo g0 && g0.pos().equals(p.above(15))); c.tasks.clear();
            check(!onIt, "the walk onto the block that didn't go in kept: " + q);
            check(up, "the walk 15 up the same column dropped with the block that didn't go in (the fish skill's walk to its bank, live): " + q);
        }
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(80))) e.discard();
            for (int x = 4; x <= 10; x++) for (int z = 4; z <= 10; z++) { for (int y = 2; y <= 12; y++) { boolean pool = x >= 6 && x <= 8 && z >= 6 && z <= 8; h.setBlock(new BlockPos(x, y, z), pool ? Blocks.WATER : Blocks.STONE); } for (int y = 13; y <= 16; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR); } // a tank 11 deep, 3 across, its rim 2 wide
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.FISHING_ROD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            c.teleportTo(rim.getX() + 0.5, rim.getY(), rim.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(rim.getX() + 0.5, rim.getY() + 40, rim.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
        }
        if (t[0] == 14) { // the rod asked on the rim; then him at the floor with the walk to the bank gone, as dropStepsOn left it
            s2701Say = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "fish", "", 2);
            c.tasks.removeIf(x -> x instanceof Task.GoTo); c.teleportTo(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setAirSupply(c.getMaxAirSupply());
            s2701Had = c.getInventory().items.stream().filter(s -> !s.isEmpty() && !s.is(Items.FISHING_ROD) && !s.is(Items.IRON_PICKAXE) && !s.is(Items.COBBLESTONE)).mapToInt(ItemStack::getCount).sum();
            check(s2701Say.startsWith("fishing at") && c.tasks.stream().anyMatch(x -> x instanceof Task.Fish), "setup: the rod skill on the rim queued no Fish: " + s2701Say + " " + c.tasks);
        }
        if (t[0] > 14) {
            if (s2701Cast < 0 && c.fishing != null) { s2701Cast = t[0]; s2701Eye = c.getEyeY(); }
            int got = c.getInventory().items.stream().filter(s -> !s.isEmpty() && !s.is(Items.FISHING_ROD) && !s.is(Items.IRON_PICKAXE) && !s.is(Items.COBBLESTONE)).mapToInt(ItemStack::getCount).sum() - s2701Had;
            boolean under = s2701Cast > 0 && s2701Eye < floor.getY() + 11;
            if (under || got > 0 || t[0] >= 14 + 20 * 100) {
                String at = c.blockPosition().toShortString(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent();
                for (int x = 4; x <= 10; x++) for (int z = 4; z <= 10; z++) for (int y = 2; y <= 16; y++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                check(!under, "cast from under the water: his eyes at y " + String.format("%.1f", s2701Eye) + ", the water's top at " + (floor.getY() + 10) + " (what bites floats up off the line, never to him; live 222 s, 6 bites, 1 cod)");
                check(got > 0, "no catch came to him in 100 s (at " + at + ", first cast " + (s2701Cast < 0 ? "never" : "at t " + s2701Cast + ", eyes at y " + String.format("%.1f", s2701Eye)) + ")");
                pass(stage, t, "up to the bank and cast from there (eyes at y " + String.format("%.1f", s2701Eye) + "), the catch in his pack " + (t[0] - 14) / 20 + " s after the floor");
            }
        }
        return true;
    }
    private static int s2701Cast, s2701Had; private static double s2701Eye; private static String s2701Say;
    /** Stage 2702 (rehearsal s1-dd23 21:28:57 and 21:33:59 on dd239e24: "obtain cooked_cod x6 -> to get 6 cooked_cod: collect cod 4, collect logs 3, smelt cooked_cod 4" with no coal or wood on him; a coal dug up at 21:30:07 on the way to the water; then "collect logs x3 -> no trees close by; nearest ones are ~51 blocks north" with 1 raw cod and that coal in his pack: ~8 min underground, no log got). His live pack at the plan, the plan made; the catch and the coal in his pack as live; the log step at its turn: done, the coal cooks it. */
    private static boolean st2702(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(5, 2, 5));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(6000); ClaudeBodyTest.flatBox(h); s2702Q.clear(); }
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); }
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(80))) e.discard();
            c.getInventory().clearContent(); for (var s : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FURNACE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.COBBLESTONE, 34), new ItemStack(Items.COBBLED_DEEPSLATE, 21), new ItemStack(Items.TORCH, 14), new ItemStack(Items.DIRT, 64), new ItemStack(Items.STONE_AXE)}) c.getInventory().add(s); // his pack at 21:28:57: no coal, no wood
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
        }
        if (t[0] == 12) { s2702Say = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "obtain", "cooked_cod", 6); s2702Q.addAll(c.skillQueue); c.skillQueue.clear(); c.tasks.clear(); }
        if (t[0] == 60) { // the fishing done (1 cod), the coal dug up on the way: the log step's turn
            var logs = s2702Q.stream().filter(s -> s.skill().equals("collect") && s.target() != null && s.target().contains("log")).findFirst().orElse(null);
            c.getInventory().clearContent(); for (var s : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FURNACE), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.COOKED_COD, 1), new ItemStack(Items.COD, 1), new ItemStack(Items.COAL, 1), new ItemStack(Items.COBBLESTONE, 120), new ItemStack(Items.COBBLED_DEEPSLATE, 21), new ItemStack(Items.TORCH, 12), new ItemStack(Items.DIRT, 56), new ItemStack(Items.STONE_AXE)}) c.getInventory().add(s); // his pack at 21:33:59
            String r = "";
            if (logs != null) try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("runSkill", ClaudeEntity.class, ServerPlayer.class, com.claudemod.entity.life.Skills.Step.class); m.setAccessible(true); r = String.valueOf(m.invoke(null, c, mock[0], logs)); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            String q = c.tasks.toString(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent();
            check(logs != null, "setup: the plan had no log step: " + s2702Say);
            check(r.startsWith("done"), "the plan's log step (" + logs + ") went for logs with 1 raw cod and a coal on him: \"" + r + "\" " + q + " (plan: " + s2702Say + ")");
            pass(stage, t, "\"" + r + "\" (plan: " + s2702Say + ")");
        }
        return true;
    }
    private static final java.util.List<com.claudemod.entity.life.Skills.Step> s2702Q = new java.util.ArrayList<>(); private static String s2702Say = "";
    /** Stage 2703 (rehearsal s1-dd23 21:28:57 on dd239e24: the fish walk to its bank 50 up began with him in the air at 589.6, 12.4, -234.4, "planned once he's landed"; the underground exit rule asked only on tick 2, on the ground, so it never asked; the plan dug 35 up under a lake and swam 12 up through it, 77 s to y 46, the water breached his cut; at 21:34:11 from the lake's floor walk.out said "back out the way he came ~23 s"). Stage 1422's cave, his trail in down the stairs and along the tunnel, the walk to the ground above begun with him a block in the air: out the way he came, not dug up through the rock. */
    private static boolean st2703(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(9860, 50, 9700), to = at.offset(10, 22, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s2703T = -1; s2703D = 0; s2703Air = false; s2703Seen = 0; for (var mb : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(64))) mb.discard(); }
        if (t[0] == 10) {
            for (int x = -118; x <= 16; x++) for (int z = -5; z <= 5; z++) for (int y = -2; y <= 25; y++) level.setBlock(at.offset(x, y, z), (y <= 21 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2); // rock, the ground 22 up
            for (int y = 0; y <= 2; y++) level.setBlock(at.above(y), Blocks.AIR.defaultBlockState(), 2); // his cell, 3 high: a block to fall
            for (int x = 1; x <= 90; x++) for (int y = 0; y <= 1; y++) level.setBlock(at.offset(-x, y, 0), Blocks.AIR.defaultBlockState(), 2); // the tunnel he came along, 90 (live: 109 cells of his trail out; a short one his made way walks itself)
            for (int k = 1; k <= 22; k++) for (int y = k - 1; y <= k + 2; y++) level.setBlock(at.offset(-90 - k, y, 0), Blocks.AIR.defaultBlockState(), 2); // and the staircase he came down
            level.setDayTime(1000);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 16)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.nav.Route.forgetTrail(c);
            for (int k = 22; k >= 1; k--) { c.teleportTo(at.getX() - 90 - k + 0.5, at.getY() + k - 1, at.getZ() + 0.5); com.claudemod.entity.nav.Route.step(c); } // his trail: down the stairs
            for (int x = 90; x >= 1; x--) { c.teleportTo(at.getX() - x + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.nav.Route.step(c); } // and along the tunnel
            c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.nav.Route.step(c); com.claudemod.entity.life.Watchdog.teleported(c);
            mock[0].teleportTo(to.getX() + 0.5, to.getY() + 2, to.getZ() + 0.5);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        }
        if (t[0] == 12) { c.teleportTo(at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5); c.setDeltaMovement(0, 0, 0); c.tasks.add(new Task.GoTo(to, 2.0)); } // the walk to the ground above, begun a block in the air (live: in the air at the walk's tick 2)
        if (c.currentTask instanceof Task.GoTo g0 && g0.pos().equals(to) && s2703Seen < 2) { s2703Seen++; s2703Air |= !c.onGround(); } // (his walk's first two ticks: in the air, as live; the chunk can start ticking late)
        if (t[0] > 12) { int dug = 0; for (int x = -1; x <= 16; x++) for (int y = 1; y <= 21; y++) for (int z = -2; z <= 2; z++) { BlockPos q = at.offset(x, y, z); if (x >= 0 && level.getBlockState(q).isAir() && !(x == 0 && y <= 2 && z == 0)) dug++; } s2703D = Math.max(s2703D, dug); if (s2703T < 0 && c.blockPosition().distSqr(to) <= 9) s2703T = t[0]; }
        if (t[0] == 12 + 20 * 90 || s2703T > 0 && t[0] == s2703T + 2) {
            int took = s2703T < 0 ? -1 : s2703T - 12, dug = s2703D; BlockPos me = c.blockPosition();
            c.tasks.clear(); c.dropCurrent = true;
            for (int x = -118; x <= 16; x++) for (int z = -5; z <= 5; z++) for (int y = 0; y <= 25; y++) level.setBlock(at.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the floor left)
            check(s2703Air, "setup: on the ground at the walk's first two ticks (" + s2703Seen + " seen)");
            check(took >= 0, "the walk to the ground 22 above, 10 across, begun in the air: not there in 90 s (at " + me.toShortString() + ", " + dug + " cells dug)");
            check(dug <= 2, "the walk to the ground above begun in the air dug " + dug + " cells of rock up through it, not out the way he came");
            pass(stage, t, "out the way he came and over in " + took + " ticks, " + dug + " dug");
        }
        return true;
    }
    private static int s2703T, s2703D, s2703Seen; private static boolean s2703Air;
    /** Stage 2704 (rehearsal s1-dd23 21:51:57-21:55:20 on dd239e24: in a water pocket by a cave pool, his water plug at 503, 19, -197 "put down by WorkGoal.doBreak: his build, it stays (never temporary, never dug through by a walk)"; the walk home with the obsidian "BLOCKED_BLOCK cobbled_deepslate at 503, 19, -197", refused three times, 3 min there). A bedrock pocket, its one way out through two plugs of his (the lower with the pool's water behind it, the upper dry now), the pool, a ledge past it: he digs through, and the wet one goes back once he's past. */
    private static boolean st2704(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(14, 3, 7)), to = h.absolutePos(new BlockPos(5, 4, 7)), wet = h.absolutePos(new BlockPos(12, 3, 7)), dry = h.absolutePos(new BlockPos(12, 4, 7));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(6000); ClaudeBodyTest.flatBox(h); s2704T = -1; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(80))) e.discard();
            for (int x = 2; x <= 15; x++) for (int y = 2; y <= 7; y++) for (int z = 5; z <= 9; z++) h.setBlock(new BlockPos(x, y, z), Blocks.BEDROCK); // rock he can't dig: the plugs are the way
            for (int x = 13; x <= 14; x++) for (int y = 3; y <= 4; y++) h.setBlock(new BlockPos(x, y, 7), Blocks.AIR); // his pocket
            for (int x = 7; x <= 11; x++) { h.setBlock(new BlockPos(x, 3, 7), Blocks.WATER); for (int y = 4; y <= 5; y++) h.setBlock(new BlockPos(x, y, 7), Blocks.AIR); } // the pool, open over it
            for (int x = 4; x <= 6; x++) for (int y = 4; y <= 5; y++) h.setBlock(new BlockPos(x, y, 7), Blocks.AIR); // the ledge past it
            for (BlockPos p : new BlockPos[] {wet, dry}) { level.setBlock(p, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 3); com.claudemod.entity.life.TempLedger.placed(c, level, p, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.WATER.defaultBlockState()); com.claudemod.entity.life.TempLedger.builtCells(c).put(p.immutable(), "WorkGoal.doBreak:3209"); } // his plugs, as doBreak's water plug books them
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 64)); c.getInventory().add(new ItemStack(Items.OBSIDIAN, 10));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
        }
        if (t[0] == 14) c.tasks.add(new Task.GoTo(to, 0.9)); // the walk out past the pool
        if (t[0] > 14 && s2704T < 0 && c.blockPosition().distSqr(to) <= 2) s2704T = t[0];
        if (t[0] == 14 + 20 * 40 || s2704T > 0 && t[0] == s2704T + 40) {
            String at = c.blockPosition().toShortString(), wetNow = level.getBlockState(wet).getBlock().getName().getString(), dryNow = level.getBlockState(dry).getBlock().getName().getString(), q = String.valueOf(c.currentTask) + " " + c.tasks;
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); com.claudemod.entity.life.TempLedger.builtCells(c).remove(wet); com.claudemod.entity.life.TempLedger.builtCells(c).remove(dry);
            for (int x = 2; x <= 15; x++) for (int y = 2; y <= 7; y++) for (int z = 5; z <= 9; z++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
            check(s2704T > 0, "the walk out through his own plugs: not past the pool in 40 s (at " + at + ", the wet plug's cell " + wetNow + ", the dry one's " + dryNow + "; " + q + ")");
            check(wetNow.contains("Deepslate") || wetNow.contains("deepslate"), "his plug with the pool behind it dug for the way and not put back once past: its cell is " + wetNow);
            pass(stage, t, "out through his plugs in " + (s2704T - 14) / 20 + " s; the wet one back (" + wetNow + "), the dry one's cell " + dryNow);
        }
        return true;
    }
    private static int s2704T;
    /** Stage 2705 (rehearsal s1-5e4c 23:25:46-23:28:00 on 5e4c16ce: "not going for 1 Diamond Leggings at 79, 41, 42: no room for it in his pack"; pile B's leggings a spare (he wore pile C's), his pack full with spare iron boots and chestplate, a wooden pick, two stone picks, a stone axe, his cobble in hand; a spare's room came only from junk or stone; they despawned 2 off him). His pack and armor as live, the leggings at his feet: room made from his spare gear, the leggings in his pack. */
    private static boolean st2705(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(5, 2, 5));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(6000); ClaudeBodyTest.flatBox(h); s2705Say = ""; }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, c.getBoundingBox().inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.storageChests.clear(); c.storageChests.add(me.offset(-300, 30, -280)); // (his storage at home, as live: his raw ores are for it, no junk to toss)
        }
        if (t[0] == 14) {
            var inv = c.getInventory(); inv.clearContent();
            ItemStack[] pack = {new ItemStack(Items.COBBLESTONE, 9), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.TORCH, 25), new ItemStack(Items.CRIMSON_PLANKS, 17), new ItemStack(Items.COOKED_SALMON, 4), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.SHIELD),
                new ItemStack(Items.BOW), new ItemStack(Items.BOW), new ItemStack(Items.BUCKET), new ItemStack(Items.CHARCOAL, 2), new ItemStack(Items.COAL, 11), new ItemStack(Items.CRAFTING_TABLE, 2), new ItemStack(Items.CRIMSON_STEM, 33), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET),
                new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.FURNACE, 2), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.RAW_COPPER, 3), new ItemStack(Items.RAW_GOLD, 3),
                new ItemStack(Items.STICK, 6), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.WOODEN_PICKAXE)}; // his pack at 23:25:51, 0 free slots
            for (int i = 0; i < pack.length; i++) inv.items.set(i, pack[i]); inv.selected = 0; // (his cobble in hand)
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); // armor 18, as live
            c.playerGoal = "beat the ender dragon"; // (his goal, as live: the dragon run's open steps hold his sticks and bow)
            var legs = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 1.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.DIAMOND_LEGGINGS)); legs.setNoPickUpDelay(); /* (a pile's item, lying there minutes: no delay) */ level.addFreshEntity(legs); s2705L = legs;
            s2705Say = String.valueOf(com.claudemod.entity.goals.WorkGoal.pickupSkip(c, legs)); s2705Free = (int) c.getInventory().items.stream().filter(ItemStack::isEmpty).count(); /* (the pack set and asked in one tick: his own tick tosses nothing between) */
        }
        if (t[0] == 80) {
            int got = (int) c.getInventory().items.stream().filter(s -> s.is(Items.DIAMOND_LEGGINGS)).count(); /* (in his pack; his worn pair aside) */ boolean lying = s2705L != null && s2705L.isAlive(); String pack = c.getInventory().items.stream().filter(s -> !s.isEmpty()).map(s -> s.getCount() + " " + s.getItem()).toList().toString();
            java.util.List<String> thrown = new java.util.ArrayList<>(); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, c.getBoundingBox().inflate(12))) { if (e != s2705L) thrown.add(e.getItem().getCount() + " " + e.getItem().getItem()); e.discard(); }
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.storageChests.clear(); c.playerGoal = null;
            check(!s2705Say.startsWith("no room") && s2705Free >= 1, "(" + s2705Free + " free after the ask) " + "pile B's spare diamond leggings at his feet, a full pack of spare iron, stone and wood gear: \"" + s2705Say + "\" (thrown " + thrown + ")");
            check(got == 1 && !lying, "the spare diamond leggings not in his pack (" + got + ", lying " + lying + "; thrown " + thrown + "; the pickup's word \"" + s2705Say + "\")");
            check(thrown.stream().noneMatch(s -> s.contains("diamond") || s.contains("stem") || s.contains("planks") || s.contains("furnace") || s.contains("torch") || s.contains("coal")), "room for a spare made from what's worth more: thrown " + thrown);
            pass(stage, t, "room made (thrown " + thrown + "), the spare diamond leggings in his pack");
        }
        return true;
    }
    private static String s2705Say = ""; private static int s2705Free; private static net.minecraft.world.entity.item.ItemEntity s2705L;
    /** Stage 2706 (rehearsal s1-5e4c 23:27:54 on 5e4c16ce: "his drops at 89, 51, 47: 6s left on them, getting to them ~17s (the run): gone before he gets there", the spot on record 14 off, pile B's diamond leggings lying 2 off him; then the lost race left pending: recovery.trip, the race, "his things wait for him" and recover_drops again, 3 times a tick, the loop guard, again). A pile on record 14 off him with 2 s left, its leggings 2 off him and 12 off the spot: the race is to where they lie, he goes. Then a pile all 20 off with 2 s left: the race lost, on record, never asked again. */
    private static boolean st2706(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(1, 2, 1)), pp = me.offset(14, 0, 0); // (as live: the spot on record 14 off him, its leggings 12 off it and 2 off him)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); c.commandActive = false; level.setDayTime(6000); ClaudeBodyTest.flatBox(h); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.Clocks.forgetForTest(c); s2706A = ""; s2706B = ""; s2706St = ""; }
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); }
        if (t[0] == 10) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(me).inflate(40), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_PORKCHOP, 8));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); mock[0].teleportTo(me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5);
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear();
            var legs = new net.minecraft.world.entity.item.ItemEntity(level, me.getX() + 2.5, me.getY(), me.getZ() + 0.5, new ItemStack(Items.DIAMOND_LEGGINGS)); legs.setDeltaMovement(0, 0, 0); legs.setPickUpDelay(400); level.addFreshEntity(legs); legs.lifespan = legs.getAge() + 40; // (2 off him, 2 s left)
            var junk = new net.minecraft.world.entity.item.ItemEntity(level, pp.getX() + 0.5, pp.getY(), pp.getZ() + 0.5, new ItemStack(Items.ROTTEN_FLESH, 64)); junk.setDeltaMovement(0, 0, 0); junk.setPickUpDelay(400); level.addFreshEntity(junk); junk.lifespan = junk.getAge() + 40; // (on the spot on record)
            com.claudemod.entity.life.DeathLog.died(c, level, pp, java.util.List.of(legs, junk));
        }
        if (t[0] == 14) { s2706A = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1)); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(40))) e.discard(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.Clocks.forgetForTest(c);
            BlockPos far = me.offset(14, 0, 14); // (all of it 20 off, 2 s left)
            var legs = new net.minecraft.world.entity.item.ItemEntity(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, new ItemStack(Items.DIAMOND_LEGGINGS)); legs.setDeltaMovement(0, 0, 0); legs.setPickUpDelay(400); level.addFreshEntity(legs); legs.lifespan = legs.getAge() + 60;
            com.claudemod.entity.life.DeathLog.died(c, level, far, java.util.List.of(legs)); }
        if (t[0] == 16) { s2706B = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1)); var dl = com.claudemod.entity.life.DeathLog.of(c); s2706St = dl.isEmpty() ? "none" : dl.get(dl.size() - 1).status; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; }
        if (t[0] == 18) {
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(me).inflate(40))) e.discard(); com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent();
            check(!s2706A.startsWith("done"), "his leggings 2 off him with 2 s left, the spot on record 14 off: \"" + s2706A + "\" (the race priced to the spot, not where they lie)");
            check(!s2706B.startsWith("done") || !s2706St.equals("pending"), "a race lost (\"" + s2706B + "\") left his pile pending: his plan asks for it again at once (" + s2706St + ")");
            pass(stage, t, "near: \"" + s2706A + "\"; lost: \"" + s2706B + "\", the pile " + s2706St);
        }
        return true;
    }
    private static String s2706A = "", s2706B = "", s2706St = "";
    /** Stage 2707 (rehearsal s1-5e4c 23:32:28-23:40 on 5e4c16ce, in the Nether by his piles, the kit behind him: the dragon row's "obtain cobblestone x18" for its 64 blocks, "it comes from my mine in the Overworld", round in circles; then "obtain cooked_porkchop x4 -> done: already have 12" 27 times, the row still short; and between them the rules' fallback "collect logs x8" with 64 crimson stems on him, 7 min). His pack as live at 23:32:21 in a netherrack field: the row asks the Nether's own stone and that step plans; at 23:34:21 with hoglins about: the food ask counts what's on him, no "done"; and with the row's step failed out, no logs chore with a stack of them on him. */
    private static boolean st2707(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16900, 64, 9900), me = o.offset(0, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; s2707 = new String[6]; java.util.Arrays.fill(s2707, ""); }
        if (t[0] % 10 == 0 || t[0] < 10) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); }
        if (t[0] == 5) {
            for (int x = -20; x <= 20; x++) for (int z = -12; z <= 12; z++) for (int y = -3; y <= 8; y++) nl.setBlock(o.offset(x, y, z), (y < 0 || Math.abs(x) == 20 || Math.abs(z) == 12 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2); // (a netherrack field, walled)
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(40), e -> !(e instanceof ServerPlayer))) e.discard();
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.prefs.put("stay_close", "no"); c.playerGoal = "beat the ender dragon"; c.failCount.clear();
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (t[0] == 20) { // his pack at 23:32:21 (his porkchops just out of his furnaces): 29 crimson stems, 15 crimson planks, no stone: the row's 64 blocks short
            s2707Pack(c, 0); com.claudemod.director.Kit.forgetFoodAsk(c);
            var s = com.claudemod.director.ClaudeLife.ruleStep(c, mock[0]); s2707[0] = s.skill() + " " + s.target() + " " + s.count();
            s2707[1] = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], s.skill(), s.target(), s.count())); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
            var first = c.skillQueue.peekFirst(); if (first != null && first.skill().equals("collect")) s2707[1] += " / " + com.claudemod.director.ClaudeLife.testSkill(c, mock[0], first.skill(), first.target(), first.count()); // (its plan's collect, run: the rock round him)
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        }
        if (t[0] == 30) { // his pack at 23:34:21: 48 stems, 12 cooked porkchops, hoglins about: the row's food short
            s2707Pack(c, 1); for (int k = 0; k < 4; k++) { var hg = EntityType.HOGLIN.create(nl); hg.moveTo(me.getX() + 8.5 + k, me.getY(), me.getZ() + 3.5, 0, 0); hg.setNoAi(true); hg.setPersistenceRequired(); hg.setImmuneToZombification(true); nl.addFreshEntity(hg); }
            com.claudemod.director.Kit.forgetFoodAsk(c);
            var s = com.claudemod.director.ClaudeLife.ruleStep(c, mock[0]); s2707[2] = s.skill() + " " + s.target() + " " + s.count();
            s2707[3] = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], s.skill(), s.target(), s.count())); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            var s2 = com.claudemod.director.ClaudeLife.ruleStep(c, mock[0]); s2707[4] = s2.skill() + " " + s2.target() + " " + s2.count(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
        }
        if (t[0] == 40) { // the row's step failed out (as "obtain cobblestone" was, 3 times): the fallback, with 64 crimson stems on him
            s2707Pack(c, 2); com.claudemod.director.Kit.forgetFoodAsk(c);
            var d = com.claudemod.director.ClaudeLife.dragonNext(c, nl); if (d != null) c.failCount.put(d.skill() + (d.target().isBlank() ? "" : " " + d.target()), 3);
            var s = com.claudemod.director.ClaudeLife.ruleStep(c, mock[0]); s2707[5] = s.skill() + " " + s.target() + " " + s.count() + " (the row's " + (d == null ? "none" : d.skill() + " " + d.target()) + " failed out)";
        }
        if (t[0] == 42) {
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(40), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; c.failCount.clear(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            BlockPos back = h.absolutePos(new BlockPos(5, 2, 5)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
            check(!s2707[0].startsWith("obtain cobblestone") && !s2707[1].startsWith("failed") && !s2707[1].contains("/ failed"), "the row's blocks in the Nether: \"" + s2707[0] + "\" -> \"" + s2707[1] + "\" (live: \"comes from my mine in the Overworld\", round in circles)");
            check(!s2707[3].startsWith("done"), "the row's food with 12 cooked porkchops on him: \"" + s2707[2] + "\" -> \"" + s2707[3] + "\", and the rules ask again \"" + s2707[4] + "\" (live: done 27 times)");
            check(!s2707[5].startsWith("collect logs"), "the rules' fallback with 64 crimson stems on him: \"" + s2707[5] + "\" (live: 7 min of it)");
            pass(stage, t, "blocks: \"" + s2707[0] + "\" -> \"" + s2707[1] + "\"; food: \"" + s2707[2] + "\" -> \"" + s2707[3] + "\"; fallback: \"" + s2707[5] + "\"");
        }
        return true;
    }
    private static String[] s2707 = new String[6];
    private static void s2707Pack(ClaudeEntity c, int phase) {
        var inv = c.getInventory(); inv.clearContent(); c.commandActive = false;
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (armor 18 as live, his gold piece on)
        for (var s : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.BOW), new ItemStack(Items.BUCKET), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COAL, 11), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.COOKED_SALMON, 3), new ItemStack(Items.CRAFTING_TABLE),
                new ItemStack(Items.CRIMSON_PLANKS, phase == 0 ? 15 : 14), new ItemStack(Items.CRIMSON_STEM, phase == 0 ? 29 : phase == 1 ? 48 : 64), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.FISHING_ROD), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.GOLD_INGOT),
                new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.OBSIDIAN), new ItemStack(Items.RAW_COPPER, 3), new ItemStack(Items.RAW_GOLD, 3), new ItemStack(Items.STICK, 6), new ItemStack(Items.STONE_AXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.TORCH, 25), new ItemStack(Items.WOODEN_PICKAXE)}) inv.add(s);
        inv.add(new ItemStack(Items.COOKED_PORKCHOP, 12)); if (phase >= 1) inv.add(new ItemStack(Items.FURNACE, 2)); // (at 23:32 the 12 were in his two furnaces by him, his "15 meals on him")
    }
    /** Stage 2708 (rehearsal s1-5e4c 23:16:18-23:17:53 on 5e4c16ce: his shaft straight up from 366, 2, -271 under a frozen pond, "to the land at y 63" (the ice's top); water in at 366, 57, -273, aside twice to 366, -275 under the bank, its grass at 63 one higher; "out at 366, 63, -275" inside the grass layer, the cell dug and left open, a hole at the pond's edge 29 off his house; under it his pillar's fill in the cells he dug, no water in them). A small pond iced at 62 beside his column (its edge ice over the bank's ground), the bank's grass at 63 under snow, the land read off the pond's column: up and out on top of his own column, never a block short in the grass, its face whole before his next walk (the hole's fill, stage 2708's first fix, the backstop). */
    private static boolean st2708(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58512, 52, 52612); int top = 63; BlockPos to = new BlockPos(o.getX() - 7, top + 1, o.getZ() - 16);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s2708T = -1; s2708Out = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -3, -20), new BlockPos(o.getX() + 10, top + 6, o.getZ() + 10))) { int y = q.getY(); boolean pond = q.getZ() > o.getZ() && q.getZ() <= o.getZ() + 3 && Math.abs(q.getX() - o.getX()) <= 1 && (y == top - 1 || q.getZ() > o.getZ() + 1 && y >= top - 4 && y <= top - 1); /* (its edge by his column ice over the bank's ground, as live at 366, 62, -274 over grass) */ level.setBlock(q, (y == top + 1 && !(q.getZ() > o.getZ() && q.getZ() <= o.getZ() + 3 && Math.abs(q.getX() - o.getX()) <= 1) ? Blocks.SNOW : y > top ? Blocks.AIR : pond ? (y == top - 1 ? Blocks.ICE : Blocks.WATER) : y == top && q.getZ() > o.getZ() && q.getZ() <= o.getZ() + 3 && Math.abs(q.getX() - o.getX()) <= 1 ? Blocks.AIR : y == top ? Blocks.GRASS_BLOCK : y >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16); } // (a small pond beside his column, iced at 62, the bank's grass at 63 round it under a layer of snow, as live at 366, -274/-275)
            for (int y = 0; y <= 1; y++) level.setBlock(o.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); var in = c.getInventory(); in.clearContent();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.COBBLESTONE, 34), new ItemStack(Items.DIRT, 6), new ItemStack(Items.TORCH, 13), new ItemStack(Items.SPRUCE_LOG, 21)}) in.add(x); // (his pack's blocks then)
        }
        if (t[0] == 30) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new Task.Shaft(o, top)); c.tasks.add(new Task.GoTo(to, 2)); } // (the land as live read it from the pond's column he started under, the ice's top: his shaft moved aside to the bank beside it; then his next walk, the furnace live)
        if (t[0] > 32 && s2708Out < 0 && !(c.currentTask instanceof Task.Shaft) && c.tasks.stream().noneMatch(x -> x instanceof Task.Shaft) && c.getY() >= top - 1.5) { s2708Out = t[0]; s2708Hole = c.blockPosition().immutable(); }
        if (t[0] > 32 && s2708T < 0 && (s2708Out > 0 && c.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(to)) <= 9 || t[0] >= 30 + 20 * 120)) s2708T = t[0];
        if (s2708T > 0) {
            BlockPos hole = s2708Hole == null ? o : s2708Hole; String cell = level.getBlockState(hole).getBlock().getName().getString(), at = c.blockPosition().toShortString(), atTop = hole.getY() == top ? " (in the bank's grass layer, as live)" : "", cap = level.getBlockState(new BlockPos(hole.getX(), top, hole.getZ())).getBlock().getName().getString();
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -3, -20), new BlockPos(o.getX() + 10, top + 6, o.getZ() + 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.check(s2708Out > 0, "setup: not up out of the ground in 120 s (at " + at + ")");
            ClaudeBodyTest.check(hole.getY() > top, "out a block short at " + hole.toShortString() + atTop + ": the land over that column read off the pond beside it, not the column itself (the cell then " + cell + ")");
            ClaudeBodyTest.check(!cap.equals("Air"), "the land's face over his column at y " + top + " left open (" + cap + "), him on his next walk at " + at);
            ClaudeBodyTest.pass(stage, t, "out at " + hole.toShortString() + ", on top of his column (the land's face there " + cap + "), on to his walk");
            t[0] = 100000;
        }
        return true;
    }
    private static int s2708T, s2708Out; private static BlockPos s2708Hole;
    /** Stage 2709 (rehearsals s1-dd23 and s1-8b87 on dd239e24 and 8b87fe65: out of #8 at 58, 35, -34, his run to 110, 37, 73 first (115 s on its clock), 89, 51, 47 after it (295 s), both in a crimson forest; on his way he passed 8 off and 6 under 89's diamond leggings at 79, 41, 42, a piglin wore them 75 s into its clock, his turn for them ~120 s on). The live geometry from his portal: both piles filed in a crimson forest (the biome on the record, priced from anywhere), his run to 110 asked: the leggings by his way are grabbed on the way, the detour priced against their piglin risk till their own turn. */
    private static boolean st2709(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(17200, 64, 10200), b = o.offset(31, 16, 81), legsAt = o.offset(21, 6, 76), cc = o.offset(52, 2, 107); // (as live from #8: 89's spot 16 up the pillar he died on, its leggings fallen to a ledge 6 up, 110 2 up)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); s2709Say = ""; s2709First = ""; }
        if (t[0] < 12 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, b, cc, legsAt}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); }
        if (t[0] == 6) {
            for (int x = -4; x <= 58; x++) for (int z = -4; z <= 112; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 20; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (int y = 0; y <= 15; y++) nl.setBlock(b.atY(o.getY() + y), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 5; y++) nl.setBlock(legsAt.atY(o.getY() + y), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 1; y++) nl.setBlock(cc.atY(o.getY() + y), Blocks.NETHERRACK.defaultBlockState(), 2);
            var src = level.getServer().createCommandSourceStack().withSuppressedOutput().withLevel(nl);
            for (BlockPos q : new BlockPos[] {b, cc, legsAt}) level.getServer().getCommands().performPrefixedCommand(src, "fillbiome " + (q.getX() - 6) + " " + (q.getY() - 4) + " " + (q.getZ() - 6) + " " + (q.getX() + 6) + " " + (q.getY() + 4) + " " + (q.getZ() + 6) + " minecraft:crimson_forest"); // (both piles in a crimson forest, as live)
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(140), e -> !(e instanceof ServerPlayer))) e.discard();
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.prefs.put("stay_close", "no");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 57)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 8)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (t[0] == 10) {
            java.util.List<net.minecraft.world.entity.item.ItemEntity> bi = new java.util.ArrayList<>(), ci = new java.util.ArrayList<>();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.ROTTEN_FLESH, 64)}) bi.add(s2709Item(nl, b, it, 295));
            bi.add(s2709Item(nl, legsAt, new ItemStack(Items.DIAMOND_LEGGINGS), 295));
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.SHIELD), new ItemStack(Items.GOLDEN_BOOTS), new ItemStack(Items.SPRUCE_STAIRS, 64), new ItemStack(Items.TORCH, 17)}) ci.add(s2709Item(nl, cc, it, 115));
            com.claudemod.entity.life.DeathLog.died(c, nl, b, bi); com.claudemod.entity.life.DeathLog.died(c, nl, cc, ci); // (89 on record first, 110 after it, as his death list had them)
        }
        if (t[0] == 16) { // his run to 110 first, as live
            s2709Say = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", cc.getX() + " " + cc.getY() + " " + cc.getZ() + " nether", 1));
            java.util.List<BlockPos> walks = c.tasks.stream().filter(x -> x instanceof Task.GoTo).map(x -> ((Task.GoTo) x).pos()).toList(); int toC = -1, toLegs = -1; for (int k = 0; k < walks.size(); k++) { if (toC < 0 && walks.get(k).distSqr(cc) <= 4 * 4) toC = k; if (toLegs < 0 && walks.get(k).distSqr(legsAt) <= 3 * 3) toLegs = k; }
            var go = walks.isEmpty() ? null : walks.get(0); s2709First = go == null ? "none" : go.toShortString() + " (" + (int) Math.sqrt(go.distSqr(legsAt)) + " off the leggings, " + (int) Math.sqrt(go.distSqr(b)) + " off 89's spot)";
            boolean near = toLegs >= 0 && (toC < 0 || toLegs < toC); String q = c.tasks.stream().limit(8).toList().toString();
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(140))) e.discard(); com.claudemod.entity.life.DeathLog.reset(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, ItemStack.EMPTY); BlockPos back = h.absolutePos(new BlockPos(5, 2, 5)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
            check(near, "his run to 110 with 89's diamond leggings 14 off his way in a crimson forest, 295 s on their clock, his turn for them ~2 min off: no walk to the leggings before 110 (first walk " + s2709First + "); \"" + s2709Say + "\" " + q);
            pass(stage, t, "the leggings grabbed on the way: first walk to " + s2709First + "; \"" + s2709Say + "\"");
        }
        return true;
    }
    private static String s2709First = "";
    private static String s2709Say = "";
    private static net.minecraft.world.entity.item.ItemEntity s2709Item(ServerLevel nl, BlockPos at, ItemStack it, int leftS) { var e = new net.minecraft.world.entity.item.ItemEntity(nl, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, it); e.setDeltaMovement(0, 0, 0); e.setPickUpDelay(400); nl.addFreshEntity(e); e.lifespan = e.getAge() + leftS * 20; return e; }
    /** Stage 2712 (29 rehearsal legs 110, 37, 73 -> 89, 51, 47, 12-14..12-19, TripPlan.measured: planned from the overworld with the Nether unloaded "65 s" for the 36 blocks, walked in 24-117 s, median 42; each run's first leg across worlds raised the Nether's ground factor 1.00 -> 1.05-1.38 off the overworld's night and fights; a 0 s leg read twice dropped the trail factor 1.10 -> 0.49). That leg in unloaded Nether ground priced near what it took; a leg across worlds and a 0 s leg measured: no factor moved. */
    private static boolean st2712(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.TripPlan.forgetCalibForTest(c); }
        if (t[0] == 5) {
            BlockPos a = new BlockPos(900110, 37, 900073), bb = a.offset(-21, 14, -26); // (the live leg's shape, in Nether ground nobody has loaded)
            var l = com.claudemod.entity.life.TripPlan.leg(c, "the_nether", a, "the_nether", bb); double est = l == null ? -1 : l.s(), dig = com.claudemod.entity.nav.NetherRoute.priceS(c, a, bb); /* (NetherRoute's dig estimate for it: 65 s for him live, his records' off-road pace) */
            double fg0, fg1, ft0, ft1;
            try { var f = com.claudemod.entity.life.TripPlan.class.getDeclaredMethod("f", ClaudeEntity.class, String.class); f.setAccessible(true);
                var stop = new com.claudemod.entity.life.TripPlan.Stop("C", "the_nether", bb, 100, -1, false, 4, null);
                fg0 = (double) f.invoke(null, c, "ground.the_nether"); com.claudemod.entity.life.TripPlan.measured(c, 1, stop, new com.claudemod.entity.life.TripPlan.Leg(673, 528, 1010, 100, 300, 4, "across worlds", java.util.List.of()), 1977); fg1 = (double) f.invoke(null, c, "ground.the_nether");
                ft0 = (double) f.invoke(null, c, "trail"); com.claudemod.entity.life.TripPlan.measured(c, 1, stop, new com.claudemod.entity.life.TripPlan.Leg(0.6, 0.6, 0.6, 0.6, 0, 0, "nothing", java.util.List.of()), 0.0); ft1 = (double) f.invoke(null, c, "trail");
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            com.claudemod.entity.life.TripPlan.forgetCalibForTest(c);
            check(Math.abs(est / dig - 0.65) <= 0.08, "the live leg's shape in unloaded Nether ground priced " + Math.round(est) + " s against its dig estimate " + Math.round(dig) + " s (" + (l == null ? "-" : l.how()) + "); his 29 such legs took 0.65 of it (65 s planned, median 42 walked)");
            check(Math.abs(fg1 - fg0) < 1e-9, "a leg across worlds (its time the overworld's too) moved the Nether's ground factor " + fg0 + " -> " + fg1);
            check(Math.abs(ft1 - ft0) < 1e-9, "a leg of nothing (0.6 s planned, 0 s taken) moved the trail factor " + ft0 + " -> " + ft1);
            pass(stage, t, "the leg priced " + Math.round(est) + " s (" + l.how() + "); no factor moved by a leg across worlds or a leg of nothing");
        }
        return true;
    }
    /** Stage 2718 (rehearsal s1-54ae 03:33:15 on 54ae2200, and s1-8b87 01:27:30: his made way to his furnace dug his own table at 389, 69, -258 in front of his door, "his own crafting table ... stands in none of his builds, empty: taking it up", and in that tick repocketTable "stays where it is: null"; a zombie cut the break short and the table was off every list of his, nobody's, never taken up: his door shut the rest of the run, as it is in the live save). His loose table in his yard, a dig's take-up begun and cut short: still his, and up within a minute. */
    private static boolean st2718(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), tbl = me.offset(3, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); s2718Cut = -1; s2718Place = ""; }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-8, 0, -8), me.offset(14, 6, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(32))) e.discard();
            c.house = null; c.projectOrigin = me.immutable(); // (his base round him: the table stands in his yard)
            com.claudemod.entity.life.TempLedger.reset(c); c.storageChests.clear(); c.myStations.clear(); c.tempStations.clear(); c.notches.clear();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE));
            level.setBlock(tbl, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.myStations.add(tbl.immutable()); // his own, empty, loose in his yard
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null; return true;
        }
        if (t[0] == 12) { c.tasks.add(new Task.Break(tbl)); return true; } // a made way's dig asks for it
        if (s2718Cut == -1 && t[0] > 12 && c.currentTask instanceof Task.Break b && b.pos().equals(tbl)) { s2718Cut = -2 - t[0]; return true; }
        if (s2718Cut < -1 && t[0] >= -s2718Cut - 2 + 3) { // three ticks into the break: a zombie on him, the break cut short
            s2718Cut = t[0]; c.tasks.clear(); c.dropCurrent = true; s2718Place = placeOf(c, level, tbl) + " (his station " + c.myStations.contains(tbl) + ", for now " + c.tempStations.contains(tbl) + ")"; return true; }
        if (s2718Cut < 0) { if (t[0] > 12 + 200) check(false, "setup: the dig for his table never began: " + c.currentTask + " " + c.tasks); return true; }
        boolean up = !level.getBlockState(tbl).is(Blocks.CRAFTING_TABLE) && c.getInventory().countItem(Items.CRAFTING_TABLE) >= 1;
        if (!up && t[0] < s2718Cut + 20 * 60) return true;
        String q = String.valueOf(c.tasks); level.setBlock(tbl, Blocks.AIR.defaultBlockState(), 3); c.myStations.clear(); c.tempStations.clear(); c.tasks.clear(); c.dropCurrent = true; c.projectOrigin = null;
        check(up, "his own empty table in his yard, its take-up cut short 3 ticks in: still standing a minute on, read " + s2718Place + " (" + (q.length() > 160 ? q.substring(0, 160) : q) + ")");
        pass(stage, t, "his table up " + (t[0] - s2718Cut) / 20 + " s after the cut; read " + s2718Place); return true;
    }
    private static int s2718Cut = -1; private static String s2718Place = "";
    /** Stage 2719 (rehearsal s1-54ae 03:43:50-03:46:10 and 03:55:15-03:59 on 54ae2200: shut in his house, his made way out a pillar of 3 dirt at 382, 69..71, -256 up through a gap in his roof; its top taken up behind him, then tidy.fetch "take them up now ~1-3 s" for the other two from the roof, 4-5 below him: down the gap to them, the pillar gone, shut in again, the same pillar again, 4 times). A closed room, a gap in its roof, his pillar's lower 2 blocks under it, him on the roof by the gap on his walk off: they stay. */
    private static boolean st2719(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), o = me.offset(-3, 0, -3), p0 = o.offset(3, 0, 3), p1 = o.offset(3, 1, 3), roofAt = o.offset(4, 5, 3);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-8, 0, -8), me.offset(14, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setDayTime(6000); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(32))) e.discard();
            c.house = null; c.projectOrigin = null; com.claudemod.entity.life.TempLedger.reset(c); c.myStations.clear(); c.tempStations.clear();
            for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) { for (int y = 0; y <= 3; y++) if (x == 0 || x == 6 || z == 0 || z == 6) level.setBlock(o.offset(x, y, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2); level.setBlock(o.offset(x, 4, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2); } // a closed room, 4 high, roofed
            level.setBlock(o.offset(3, 4, 3), Blocks.AIR.defaultBlockState(), 2); // the gap in its roof
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.IRON_SHOVEL)); c.getInventory().add(new ItemStack(Items.DIRT, 10));
            c.teleportTo(roofAt.getX() + 0.5, roofAt.getY(), roofAt.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.lastStep = null;
            for (BlockPos q : new BlockPos[] {p0, p1}) { level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2); c.currentTask = new Task.Pillar(1); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.DIRT.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.currentTask = null; var e0 = com.claudemod.entity.life.TempLedger.entry(c, q); if (e0 != null) e0.triedAt = -1; } // his pillar's lower two, its top taken up behind him
            return true;
        }
        if (t[0] != 15) return true;
        check(com.claudemod.entity.life.TempLedger.has(c, p0) && com.claudemod.entity.life.TempLedger.has(c, p1), "setup: his pillar not on his ledger");
        c.tasks.clear(); c.tasks.add(new Task.GoTo(me.offset(-40, 0, 0), 1.5));
        try { var m = com.claudemod.entity.life.TempLedger.class.getDeclaredMethod("tidy", ClaudeEntity.class, ServerLevel.class, boolean.class); m.setAccessible(true); m.invoke(null, c, level, true); } catch (ReflectiveOperationException ex) { check(false, "setup: " + ex); }
        boolean fetch = c.tasks.contains(new Task.Break(p0)) || c.tasks.contains(new Task.Break(p1)); String q = String.valueOf(c.tasks);
        c.tasks.clear(); c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos x : BlockPos.betweenClosed(o, o.offset(6, 4, 6))) level.setBlock(x, Blocks.AIR.defaultBlockState(), 2); c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5);
        check(!fetch, "on the roof by the gap, his pillar's lower two 4-5 below him in his shut room: taken up now, to be shut in again (" + (q.length() > 200 ? q.substring(0, 200) : q) + ")");
        pass(stage, t, "his pillar's foot stays: from there no walk back up to him"); return true;
    }
    /** Stage 2724 (rehearsal s1-b0e6 06:16:23 on b0e6b517, the server down with a StackOverflowError: his run's plan priced its leg from where he stood under the ground by WaysOut, its way up and over the land at dusk into the dark (nightOutS), whose wait for first light asked which pile was next (pileGoneByDawnS -> DeathLog.next), which asked his run's plan again: TripPlan.firstPile within itself, round and round). Under the ground, his recover_drops queued, two piles 250 off at the surface, half a minute before dark: his next pile is answered. */
    private static boolean st2724(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); ClaudeBodyTest.flatBox(h); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(32))) e.discard();
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, 0, -3), me.offset(3, 10, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); level.setBlock(me, Blocks.AIR.defaultBlockState(), 2); level.setBlock(me.above(), Blocks.AIR.defaultBlockState(), 2); // him shut in the rock, 9 of it over his head
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 8));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.commandActive = false;
            java.util.List<net.minecraft.world.entity.item.ItemEntity> a = new java.util.ArrayList<>(), b = new java.util.ArrayList<>();
            BlockPos pa = me.offset(250, 0, 0), pb = me.offset(250, 0, 30);
            a.add(new net.minecraft.world.entity.item.ItemEntity(level, pa.getX(), pa.getY(), pa.getZ(), new ItemStack(Items.DIAMOND_CHESTPLATE))); b.add(new net.minecraft.world.entity.item.ItemEntity(level, pb.getX(), pb.getY(), pb.getZ(), new ItemStack(Items.DIAMOND_LEGGINGS)));
            com.claudemod.entity.life.DeathLog.died(c, level, pa, a); com.claudemod.entity.life.DeathLog.died(c, level, pb, b); // two piles of his in this world: his run's plan orders them
            return true;
        }
        if (t[0] != 15) return true;
        level.setDayTime(12480); c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); // half a minute before dark, his run to them queued
        String got; boolean over = false;
        try { var d = com.claudemod.entity.life.DeathLog.next(c, "overworld"); got = d == null ? "none" : d.at.toShortString(); } catch (StackOverflowError e) { over = true; java.util.Set<String> cyc = new java.util.LinkedHashSet<>(); for (var f : e.getStackTrace()) { if (cyc.size() >= 12) break; if (f.getClassName().startsWith("com.claudemod")) cyc.add(f.getClassName().replaceAll(".*\\.", "") + "." + f.getMethodName()); } got = "a StackOverflowError round " + cyc; }
        c.skillQueue.clear(); com.claudemod.entity.life.DeathLog.reset(c); level.setDayTime(6000);
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, 0, -3), me.offset(3, 10, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(!over, "under the ground at dusk, his recover_drops queued, two piles 250 off: which is next ran into itself (" + got + ")");
        pass(stage, t, "his next pile: " + got); return true;
    }
    /** Stage 2727 (rehearsal s1-2248 07:49:26 on 224821c5: recover_drops' run through his portal for his pile in the Nether set off with 0 blocks on him, its kit "his pick does (the rock gives the blocks)"; at 07:37:21 his way down to #7 had read "64 across ahead takes 66, 0 on him: back to the rock 16 off for 37 block(s) first", five on him in that dark cave, and back up he went, round and round). Out in the night, his pick and sword on him, no blocks, 170 cobblestone in his chest 30 off, his pile in the Nether: his run's kit has the blocks first. */
    private static boolean st2727(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), chest = me.offset(30, 0, 0); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); ClaudeBodyTest.flatBox(h); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(40))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 16));
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.commandActive = false;
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3); if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.setItem(0, new ItemStack(Items.COBBLESTONE, 64)); box.setItem(1, new ItemStack(Items.COBBLESTONE, 64)); box.setItem(2, new ItemStack(Items.COBBLESTONE, 42)); }
            c.storageChests.clear(); c.storageChests.add(chest.immutable()); com.claudemod.entity.life.ChestLedger.look(c, level, chest); // his blocks chest, 170 cobblestone as live
            BlockPos pile = new BlockPos(17289, 51, 10247); nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(pile), 2, pile);
            java.util.List<net.minecraft.world.entity.item.ItemEntity> it = new java.util.ArrayList<>(); it.add(new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX(), pile.getY(), pile.getZ(), new ItemStack(Items.DIAMOND_CHESTPLATE)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, it); return true;
        }
        if (t[0] != 15) return true;
        level.setDayTime(18000); // the middle of the night, as live
        var dn = com.claudemod.entity.life.DeathLog.of(c).stream().filter(com.claudemod.entity.life.DeathLog.Death::pending).findFirst().orElse(null);
        check(dn != null, "setup: no pile of his pending in the Nether");
        var kit = com.claudemod.entity.life.Decide.runKit(c, level, dn); String first = String.valueOf(kit.first());
        boolean blocks = kit.first().stream().anyMatch(st -> st.skill().equals("obtain") && st.target().equals("cobblestone") && st.count() >= 32);
        level.setBlock(chest, Blocks.AIR.defaultBlockState(), 3); c.storageChests.clear(); com.claudemod.entity.life.DeathLog.reset(c); level.setDayTime(6000);
        check(blocks, "his run through his portal for his pile in the Nether, 0 blocks on him, 170 in his chest 30 off: no blocks in his run's kit (" + first + "; " + kit.why() + ")");
        pass(stage, t, "his run's kit: " + first); return true;
    }
    /** Stage 2734 (rehearsal s1-c12f 09:00:28 on c12f0854: recovery.run_food read "~11 HP of hits: ~4 under the ground on the way to 537, -18, -213" (the dark's rate over his way down), on as he is with 2 meals; the walk into #7 took an 8 HP fall and a 6.5 creeper blast, 15 HP in all, and both meals before the portal. 35 walks into #7 over the rehearsals lost 15.5 HP each on average). His portal at the surface 40 off with two timed walks into it, 15 and 14 HP lost, his pile in the Nether: the run's hits on the way to it are his walks' of it, not the dark's flat rate. */
    private static boolean st2734(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = h.absolutePos(new BlockPos(6, 2, 6)), portal = me.offset(40, 0, 0); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) {
            c.setTarget(null); ClaudeBodyTest.flatBox(h); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(40))) e.discard();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 2)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); // (a gold piece on him, as live: the piglins let him be)
            c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.commandActive = false;
            var p = com.claudemod.entity.life.PortalMap.note(c, "overworld", portal, "him", "lit"); p.trips.clear(); p.trips.add(new double[] {152, 15, 0, me.getX(), me.getY(), me.getZ()}); p.trips.add(new double[] {300, 14, 0, me.getX(), me.getY(), me.getZ()}); // his two walks into it, as live
            BlockPos pile = new BlockPos(17289, 51, 10247); java.util.List<net.minecraft.world.entity.item.ItemEntity> it = new java.util.ArrayList<>(); it.add(new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX(), pile.getY(), pile.getZ(), new ItemStack(Items.DIAMOND_CHESTPLATE)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, it); return true;
        }
        if (t[0] != 15) return true;
        var dn = com.claudemod.entity.life.DeathLog.of(c).stream().filter(com.claudemod.entity.life.DeathLog.Death::pending).findFirst().orElse(null);
        check(dn != null, "setup: no pile of his pending in the Nether");
        var tr = com.claudemod.entity.life.Decide.runTrip(c, level, dn);
        var p7 = com.claudemod.entity.life.PortalMap.net(c).portals.get(0); p7.trips.clear(); for (double[] w0 : new double[][] {{152, 15}, {300, 14}}) p7.trips.add(new double[] {w0[0], w0[1], 0, portal.getX() - 180, portal.getY(), portal.getZ()}); // (the same two walks, set off from his house 180 off it, him 40 off it now: s1-6d7f 12:21:31, 52 off #7)
        var tr2 = com.claudemod.entity.life.Decide.runTrip(c, level, dn);
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, ItemStack.EMPTY);
        check(tr2.hp() <= 6, "his walks into his portal set off 180 off it, him 40 off it now: the run priced ~" + Math.round(tr2.hp()) + " HP of hits for the 40 left (" + tr2.said() + ")");
        check(tr.hp() >= 13, "his walks into his portal lost 15 and 14 HP: the run to his pile through it priced ~" + Math.round(tr.hp()) + " HP of hits (" + tr.said() + ")");
        pass(stage, t, "the run's hits: " + tr.said()); return true;
    }
    /** Stage 2735 (rehearsal s1-c12f 09:04:52 on c12f0854: his way home from 110, 37, 73 to his portal at 58, 35, -34, "11 legs, across the Nether (59 s: 7 dug, 18 put down, 22 up)", its nodes 110,42,77 114,45,73 114,44,65 110,55,61 110,55,57 106,55,53 110,55,49 114,49,45: up over the fortress he knew, 1863 of its cells seen and a wither skeleton heard at 95, 51, 59 34 s before; two wither skeletons and four blazes on him there, 20 -> 6 HP, then pinned 3.5 min. The way's price had the land's biome and a blaze or two, no wither skeleton). Flat ground, his portal 60 off, a wither skeleton heard half a minute ago 30 along the straight line (a fortress's mob: its ground, though his ear has let it go), armor 18 and no food on him as live: his way goes round that ground. */
    private static boolean st2735(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(17600, 64, 10600), to = o.offset(60, 0, 0);
        if (t[0] < 12 || t[0] % 10 == 0) for (int k = -16; k <= 80; k += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 3, o.offset(k, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.FortressScout.reset(c); com.claudemod.entity.life.FarSight.forgetSurfaces(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (int x = -10; x <= 72; x++) for (int z = -30; z <= 30; z++) { for (int y = -6; y <= -1; y++) nl.setBlock(o.offset(x, y, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 12; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(100), e -> !(e instanceof ServerPlayer))) if (e != c) e.discard();
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.prefs.put("stay_close", "no");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 46)); c.setHealth(20); c.getFoodData().setFoodLevel(20); // (no food on him, as live)
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); // (armor 18, as live: the set off his piles)
            return true;
        }
        if (t[0] == 14) com.claudemod.entity.life.FortressScout.heard(c, net.minecraft.world.phys.Vec3.atCenterOf(o.offset(30, 1, 2)), net.minecraft.world.entity.EntityType.WITHER_SKELETON, 30); // heard on its deck, as live
        if (t[0] != 14 + 20 * 30) return true; // half a minute on: out of his ear's memory, its fortress still his to know
        for (int x = -10; x <= 72; x += 2) for (int z = -30; z <= 30; z += 2) { com.claudemod.entity.life.FarSight.sawCell(c, o.getX() + x, o.getY() - 1, o.getZ() + z); com.claudemod.entity.life.FarSight.sawCell(c, o.getX() + x, o.getY() + 2, o.getZ() + z); } // (the ground about him seen, as live: he had walked it)
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2735 scene: biome {}, atlas fortress {}, blaze spawners {}, sightings {}, health {}, armor {}", nl.getBiome(o.offset(30, 0, 0)).unwrapKey().map(k -> k.location().getPath()).orElse("?"), com.claudemod.entity.life.Atlas.spots(c, nl, "fortress"), com.claudemod.entity.life.Atlas.spots(c, nl, "blaze_spawner"), com.claudemod.entity.life.Perception.sightings(c).size(), c.getHealth(), c.getArmorValue());
        var p = com.claudemod.entity.nav.NetherRoute.plan(c, nl, o, to); String legs = p == null ? "none" : String.valueOf(p.legs());
        int on = 0; if (p != null) { BlockPos prev = o; for (BlockPos q : p.legs()) { for (int k = 1; k <= 8; k++) { int x = prev.getX() + (q.getX() - prev.getX()) * k / 8 - o.getX(), z = prev.getZ() + (q.getZ() - prev.getZ()) * k / 8 - o.getZ(); if ((x - 30) * (x - 30) + (z - 2) * (z - 2) <= 10 * 10) on++; } prev = q; } }
        for (int x = -10; x <= 72; x++) for (int z = -30; z <= 30; z++) for (int y = -6; y <= -1; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        BlockPos back = h.absolutePos(new BlockPos(5, 2, 5)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.FortressScout.reset(c); for (var sl : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) c.setItemSlot(sl, ItemStack.EMPTY);
        check(p != null, "no way home at all");
        check(on == 0, "his way home across the ground where he heard a wither skeleton half a minute ago, no food on him: " + on + " of its points within 10 of it (" + legs + ", " + Math.round(p.seconds()) + " s)");
        pass(stage, t, "round the fortress: " + legs + ", " + Math.round(p.seconds()) + " s"); return true;
    }
    /** Stage 2741 (rehearsal s1-6d7f 12:28:24-12:34:48 on 6d7f430d: dusk's night price set his run aside till first light; at 365, 63, -244 the shelter step said "done: past the early game (armor 6): no hole tonight; a bed if there's one, else on with the work", no bed of his anywhere, his house 24 off and his mine's mouth 54 off, past the yard's 12 and the mine's 24 the shelter looks; recover_drops "failed: set aside till morning ... shelter till first light", its loop guard, "his run again from here", 40 re-asks in 2 min "round in circles", him stood by the lake in the dark). Night, armor 6, his run set aside till first light: (a) his house 24 out from his door, no bed: the shelter step walks him to his house; (b) his bed, his spawn point, 60 off: to bed; (c) the run's loop guard on that verdict: the night's answer first, the run behind it. */
    private static boolean st2741(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48800, 140, 40900), me = h.absolutePos(new BlockPos(6, 2, 6)), bed = me.offset(60, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.prefs.put("stay_close", "no"); com.claudemod.entity.life.DeathLog.reset(c); s2741 = new String[3]; s2741Wait = 0; }
        if (t[0] >= 8 && t[0] <= 15) for (BlockPos q : new BlockPos[] {o, c.blockPosition()}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q); // (his house's land and his own ticking: him on it, his gear worn)
        c.nextPlanTick = c.tickCount + 20 * 900;
        var run = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
        java.util.function.Consumer<BlockPos> kit = at -> { c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 8)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 17)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); // (armor 6 and his blocks, as live)
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; c.commandActive = false; c.playerGoal = ""; };
        Runnable aside = () -> { for (var m0 : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, c.getBoundingBox().inflate(120))) m0.discard(); level.setDayTime(18000); c.lastStep = run; c.attempts.counters.put("duskAside:recover_drops ", c.tickCount); c.tasks.clear(); c.skillQueue.clear(); }; // dusk set his run aside till first light
        if (t[0] == 10) { // (a) no bed, his house 24 out from his door
            var hb = HouseStages.s216House(c, level, mock[0], o, "designed"); check(hb != null, "setup: no house"); if (hb == null) return true; s2741Hb = hb;
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60, 30, 60))) m.discard();
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, 30, 30))) if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BedBlock) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // no bed
            BlockPos door = hb.doorCell(); var side = hb.facing.getClockWise();
            for (int k = 2; k <= 27; k++) for (int w = -2; w <= 2; w++) { BlockPos f = door.relative(hb.facing, k).relative(side, w); level.setBlock(f.below(), Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 3; y++) level.setBlock(f.above(y), Blocks.AIR.defaultBlockState(), 2); } // (the ground out from his door, walked)
            c.myStations.clear(); c.setRespawnPosition(level.dimension(), null, 0f, false, false); kit.accept(door.relative(hb.facing, 24)); return true; }
        if (t[0] == 14 && !com.claudemod.director.ClaudeLife.pastEarly(c) && s2741Wait++ < 200) { t[0] = 13; return true; } // (his armor counted once he has ticked in it)
        if (t[0] == 14) { aside.run(); String pre = "armor " + c.getArmorValue() + ", past early " + com.claudemod.director.ClaudeLife.pastEarly(c) + ", house " + (c.house != null) + ", day " + level.getDayTime() % 24000 + ", chest " + c.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST); s2741[0] = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "shelter", "", 1) + " (" + pre + "; " + c.skillQueue + " " + c.tasks.stream().limit(3).toList() + ")"; c.house = null; c.tasks.clear(); c.skillQueue.clear(); c.dropCurrent = true; return true; }
        if (t[0] == 16) { // (b) his bed, his spawn point, 60 off on open ground, no house
            ClaudeBodyTest.flatBox(h); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, 0, -4), me.offset(64, 4, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (int x = -2; x <= 64; x++) for (int z = -2; z <= 2; z++) level.setBlock(me.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            var bs = Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST);
            level.setBlock(bed.west(), bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 3); level.setBlock(bed, bs.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 3);
            c.setRespawnPosition(level.dimension(), bed.immutable(), 0f, true, false); kit.accept(me); return true; }
        if (t[0] == 20) { aside.run(); s2741[1] = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "shelter", "", 1) + " (" + c.skillQueue + " " + c.tasks.stream().limit(3).toList() + ")"; c.skillQueue.clear(); c.tasks.clear(); c.dropCurrent = true;
            // (c) the run's loop guard on that verdict
            BlockPos pile = me.offset(400, 0, 0); java.util.List<net.minecraft.world.entity.item.ItemEntity> it = new java.util.ArrayList<>(); it.add(new net.minecraft.world.entity.item.ItemEntity(level, pile.getX(), pile.getY(), pile.getZ(), new ItemStack(Items.DIAMOND_CHESTPLATE)));
            com.claudemod.entity.life.DeathLog.died(c, level, pile, it); aside.run();
            c.failCount.put("recover_drops", 3); c.failReason.put("recover_drops", "failed: set aside till morning at dusk, the night's price said so: shelter till first light");
            String first = "-";
            try { var dn = com.claudemod.entity.life.DeathLog.of(c).stream().filter(com.claudemod.entity.life.DeathLog.Death::pending).findFirst().orElse(null);
                var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("runBlocked", ClaudeEntity.class, ServerLevel.class, com.claudemod.entity.life.DeathLog.Death.class); m.setAccessible(true); m.invoke(null, c, level, dn);
                first = c.skillQueue.isEmpty() ? "none" : c.skillQueue.peekFirst().skill(); } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
            s2741[2] = first + " " + c.skillQueue;
            c.skillQueue.clear(); c.tasks.clear(); c.dropCurrent = true; c.lastStep = null; c.failCount.clear(); c.failReason.clear(); c.attempts.counters.remove("duskAside:recover_drops "); level.setDayTime(6000);
            level.setBlock(bed, Blocks.AIR.defaultBlockState(), 3); level.setBlock(bed.west(), Blocks.AIR.defaultBlockState(), 3); c.setRespawnPosition(level.dimension(), null, 0f, false, false); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c);
            for (int x = -2; x <= 64; x++) for (int z = -2; z <= 2; z++) if (x < 0 || x > 15 || z < 0 || z > 15) level.setBlock(me.offset(x, -1, z), Blocks.AIR.defaultBlockState(), 2);
            check(s2741[0].startsWith("to my house"), "(a) night, armor 6, his run set aside till first light, no bed, his house 24 out from his door: the shelter step said \"" + s2741[0] + "\"");
            check(s2741[1].startsWith("to bed"), "(b) the same, his own bed (his spawn point) 60 off: the shelter step said \"" + s2741[1] + "\"");
            check(s2741[2].startsWith("shelter"), "(c) his run's loop guard on \"set aside till morning\": the night's answer not first, the queue " + s2741[2]);
            pass(stage, t, "(a) \"" + s2741[0] + "\"; (b) \"" + s2741[1] + "\"; (c) " + s2741[2]); }
        return true;
    }
    private static int s2741Wait = 0; private static String[] s2741 = new String[3]; private static com.claudemod.entity.life.HouseBlueprint s2741Hb;
    /** Stage 2742 (rehearsal s1-40f7 14:05:17 on 40f7a951: tick 21680 took 1935 ms, the server thread at FileDispatcherImpl.write0 under PlayerTrace.log's flush, a busy disk; he walked off his made way into lava the second after). A trace line: written to its file, not by the server thread. */
    private static boolean st2742(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2742 = "s2742-" + System.nanoTime(); }
        if (t[0] == 10) { boolean was = com.claudemod.entity.ClaudeSpawner.testing; com.claudemod.entity.ClaudeSpawner.testing = false; System.setProperty("claude.record", "true"); try { com.claudemod.context.PlayerTrace.temp(mock[0], "stage", "\"mark\":\"" + s2742 + "\""); } finally { com.claudemod.entity.ClaudeSpawner.testing = was; System.clearProperty("claude.record"); } }
        if (t[0] != 40) return true;
        String th = "none (no record of it)"; try { var f = com.claudemod.context.PlayerTrace.class.getField("lastWriteThread"); th = String.valueOf(f.get(null)); } catch (ReflectiveOperationException e) { }
        String server = level.getServer().getRunningThread().getName(); boolean onFile = false;
        try { var file = level.getServer().getServerDirectory().resolve("claude-traces").resolve(java.time.LocalDate.now() + "-" + mock[0].getGameProfile().getName() + ".jsonl"); onFile = java.nio.file.Files.exists(file) && java.nio.file.Files.readString(file).contains(s2742); } catch (java.io.IOException e) { }
        check(onFile, "the trace line never reached its file");
        check(!th.isEmpty() && !th.startsWith("none") && !th.equals(server), "the trace line written by " + th + " (the server thread is " + server + ")");
        pass(stage, t, "written by " + th + ", on file"); return true;
    }
    private static String s2742 = "";
    /** Stage 2743 (rehearsal s1-40f7 14:04:21 on 40f7a951: at 85, 40, 48 on his way to 110, 37, 73, its clock 43 s and the walk 37 s, "trip.detour (his Diamond Leggings at 79, 41, 42, 8 off, by his way to 110, 37, 73): grab it on the way ~4 s": the leggings were behind him, read "by his way" with his way's point clamped to where he stood; he turned back for them, the plan turned to 89 first at 81, 37, 44, and 110's diamond set despawned unvisited). His pile 35 off with 43 s on its clock, the other pile's leggings 8 behind him: his first walk is toward his pile, not back for the leggings. */
    private static boolean st2743(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(17800, 64, 10800), b = o.offset(25, 0, 25), legs = o.offset(-6, 0, -6), cSpot = o.offset(4, 0, -1);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); }
        if (t[0] < 12 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, b}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] > 1) { c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear(); }
        if (t[0] == 6) {
            for (int x = -12; x <= 32; x++) for (int z = -12; z <= 32; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 8; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(80), e -> !(e instanceof ServerPlayer))) e.discard();
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput().withLevel(nl), "fillbiome " + (o.getX() - 12) + " " + (o.getY() - 4) + " " + (o.getZ() - 12) + " " + (o.getX() + 32) + " " + (o.getY() + 8) + " " + (o.getZ() + 32) + " minecraft:crimson_forest"); // (both piles in a crimson forest, as live)
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.prefs.put("stay_close", "no");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 8)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (t[0] == 10) {
            java.util.List<net.minecraft.world.entity.item.ItemEntity> bi = new java.util.ArrayList<>(), ci = new java.util.ArrayList<>();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.SHIELD)}) bi.add(s2709Item(nl, b, it, 43)); // his pile 35 off, 43 s on its clock, as live
            ci.add(s2709Item(nl, legs, new ItemStack(Items.DIAMOND_LEGGINGS), 224)); ci.add(s2709Item(nl, cSpot, new ItemStack(Items.BOW), 224)); // the other pile's leggings 8 behind him, as live
            com.claudemod.entity.life.DeathLog.died(c, nl, cSpot, ci); com.claudemod.entity.life.DeathLog.died(c, nl, b, bi);
        }
        if (t[0] == 16) {
            String said = String.valueOf(com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", b.getX() + " " + b.getY() + " " + b.getZ() + " nether", 1));
            var go = c.tasks.stream().filter(x -> x instanceof Task.GoTo).map(x -> ((Task.GoTo) x).pos()).findFirst().orElse(null); String q = c.tasks.stream().limit(5).toList().toString();
            boolean back = go != null && go.distSqr(legs) <= 3 * 3;
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(80))) e.discard(); com.claudemod.entity.life.DeathLog.reset(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, ItemStack.EMPTY); BlockPos back0 = h.absolutePos(new BlockPos(5, 2, 5)); c.teleportTo(level, back0.getX() + 0.5, back0.getY(), back0.getZ() + 0.5, 0f, 0f);
            check(go != null && !back, "his pile 35 off with 43 s on its clock, the other pile's leggings 8 behind him: his first walk is " + (go == null ? "none" : go.toShortString()) + (back ? ", back for the leggings" : "") + "; \"" + said + "\" " + q);
            pass(stage, t, "first walk to " + go.toShortString() + ", not back for the leggings; \"" + said + "\"");
        }
        return true;
    }
    /** Stage 2750 (rehearsal s1-bdbf 17:46:46-17:50:28 on bdbf562d, World 21's copy): out of his cover at 550, -1, -214 by his bore south to 550, -1, -208, his walk to portal #7 at 537, -18, -213 at once. Three zombies on his cover's ledge after him, sealed out, "has no way to him on foot" every 10 s. walk.blocked: "a Zombie 5 off after him: no way round what walks after him", wait out ("it comes to him"), clear them ~234 s, "turn back ~201 s" picked: nothing carried it out (fight.flee never calls on a mob with no way to him), the walk written off BLOCKED_MOB, the gate refused it again and run.blocked waited 30, 60, 120 s: 3.7 min still in his tunnel. The box: w21_borewater (the pristine save's cells, the same as the run's start) with his cells of the run up to then: his way in from the east, his cover's walls, his bore, his plugs. His kit as at 17:46:48. On his way within 30 s: 3+ blocks from where he stood. */
    private static boolean st2750(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(550, -1, -208), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {at, portal}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 2, q);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2750Built = s2750T = -1; s2750Far = 0; s2750Idle = s2750IdleMax = 0; s2750Z.clear(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_borewater");
        if (s2750Built < 0) { if (!ClaudeBodyTest.w15Slice(level, w, t[0] - 20)) return true;
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, w.y0() - 1, w.z1() + 1))) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 13, w.z0()), new BlockPos(w.x1(), 16, w.z1()))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 48, w.z0()), new BlockPos(w.x1(), 48, w.z1()))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); /* (the land over it: water down here is no pond up top) */
            java.util.List<BlockPos> air = new java.util.ArrayList<>(java.util.List.of(new BlockPos(550, 0, -214), new BlockPos(552, 1, -214), new BlockPos(553, 1, -214), new BlockPos(554, 1, -213), new BlockPos(554, 2, -213), new BlockPos(554, 1, -212), new BlockPos(554, 2, -212))); /* (his way in from the east and his cover's head cell) */
            for (int z = -213; z <= -208; z++) { air.add(new BlockPos(550, -1, z)); air.add(new BlockPos(550, 0, z)); } /* (his bore south) */
            for (BlockPos q : air) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {new BlockPos(549, -1, -214), new BlockPos(550, -1, -215), new BlockPos(551, -1, -214), new BlockPos(551, 0, -214)}) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); /* (his cover's walls) */
            for (BlockPos q : new BlockPos[] {new BlockPos(550, -2, -214), new BlockPos(553, -1, -214)}) level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2 | 16);
            for (BlockPos q : new BlockPos[] {new BlockPos(550, 1, -209), new BlockPos(550, 1, -208), new BlockPos(554, 1, -211)}) { level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.builtCells(c).put(q, "WorkGoal.blockWaterInflow"); } /* (his plugs in the aquifer) */
            level.setBlock(new BlockPos(554, 0, -214), Blocks.TORCH.defaultBlockState(), 2 | 16);
            s2750Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) if (!s2750Z.contains(m)) m.discard();
        if (t[0] == s2750Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(4160); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_AXE), new ItemStack(Items.BOW), new ItemStack(Items.COBBLESTONE, 44), new ItemStack(Items.COBBLED_DEEPSLATE, 37), new ItemStack(Items.DIRT, 54), new ItemStack(Items.TORCH, 10), new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.COOKED_SALMON, 2), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.FLINT, 2), new ItemStack(Items.ROTTEN_FLESH)}) c.getInventory().add(x);
            return true; }
        if (t[0] < s2750Built + 40) return true;
        if (t[0] == s2750Built + 40) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.2); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); /* (the cell's north side: his bore came in from the north; the nearest zombie "5 off") */
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
            for (double[] p : new double[][] {{552.31, -1, -213.31}, {552.7, -1, -214.3}, {554.5, 1, -211.5}, {553.5, 0, -214.5}, {556.5, 1, -213.5}, {552.5, -6, -218.5}}) { var z = EntityType.ZOMBIE.create(level); z.moveTo(p[0], p[1], p[2], 0, 0); z.setNoAi(true); z.setPersistenceRequired(); level.addFreshEntity(z); z.setOnGround(true); z.setTarget(c); s2750Z.add(z); } /* (on his cover's ledge and in his way in, after him, sealed out: they stood there the 3.7 min, "not closer"; three more in the cave behind, as live: "~8 that join as it goes") */
            return true; }
        for (var z : s2750Z) { z.setOnGround(true); z.setTarget(c); if (t[0] % 60 == 0 && z.isAlive()) z.playAmbientSound(); } /* (their groans: heard, as live, "heard the Zombie again 5 blocks off") */
        if (t[0] < s2750Built + 45) return true;
        if (t[0] == s2750Built + 45) { s2750T = t[0]; c.tasks.add(new Task.GoTo(portal, 3.0)); return true; } /* (enter_portal's walk) */
        int s = t[0] - s2750T; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); s2750Far = Math.max(s2750Far, f.distManhattan(at)); s2750Idle = c.tasks.isEmpty() && c.currentTask == null && f.distSqr(portal) > 3 * 3 ? s2750Idle + 1 : 0; /* (at his portal his walk is done: no idle) */ s2750IdleMax = Math.max(s2750IdleMax, s2750Idle);
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2750 {} s: at {}, {} off his portal, health {}, doing {}, {} queued, {} the farthest from where he stood", s / 20, f.toShortString(), (int) Math.sqrt(f.distSqr(portal)), c.getHealth(), c.currentTask, c.tasks.size(), s2750Far);
        if (s < 20 * 30) return true;
        String how = "at " + f.toShortString() + " (" + (int) Math.sqrt(f.distSqr(portal)) + " off his portal), " + s2750Far + " the farthest from 550, -1, -208, " + s2750IdleMax / 20.0 + " s the longest with nothing in hand, health " + c.getHealth() + ", doing " + c.currentTask + ", " + c.tasks.size() + " queued";
        int far = s2750Far, idle = s2750IdleMax; float hp = c.getHealth(); boolean alive = c.isAlive();
        for (var z : s2750Z) z.discard(); s2750Z.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); if (alive) c.setHealth(20); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, 17, w.z1() + 1))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0(), 48, w.z0()), new BlockPos(w.x1(), 48, w.z1()))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        TripStages.home(c, h, level);
        check(alive && hp >= 14, "hurt in his tunnel: " + how);
        check(idle <= 20 * 5, "his walk to his portal written off, nothing in hand after it (a player digs his own way down to it): " + how);
        check(far >= 3, "sealed in his tunnel, three zombies after him on his cover's ledge with no way to him, his walk to his portal 21 off: not on his way in 30 s (a player digs his own way down to it): " + how);
        pass(stage, t, how);
        return true;
    }
    private static int s2750Built = -1, s2750T = -1, s2750Far = 0, s2750Idle = 0, s2750IdleMax = 0; private static final java.util.List<net.minecraft.world.entity.monster.Zombie> s2750Z = new java.util.ArrayList<>();
    /** World 21's cave box (535..600, -25..76, -255..-205: his cave down to portal #7 and the land over it) built at its real place, one x slice a tick, no roof; its sides carry the box's edge cells on, and the air over it is cleared. True once it's all in. */
    static boolean caveSlice(ServerLevel l, ClaudeBodyTest.W15 w, int i) {
        int x = w.x0() - 1 + i; if (x > w.x1() + 1) return true;
        for (int z = w.z0() - 1; z <= w.z1() + 1; z++) for (int y = w.y0() - 1; y <= w.y1() + 40; y++) {
            var st = y < w.y0() ? Blocks.BEDROCK.defaultBlockState() : y > w.y1() ? Blocks.AIR.defaultBlockState() : w.at(Math.max(w.x0(), Math.min(w.x1(), x)), y, Math.max(w.z0(), Math.min(w.z1(), z)));
            l.setBlock(new BlockPos(x, y, z), st, 2 | 16); }
        return false;
    }
    static void caveClear(ServerLevel l, ClaudeBodyTest.W15 w) { for (BlockPos q : BlockPos.betweenClosed(new BlockPos(w.x0() - 1, w.y0() - 1, w.z0() - 1), new BlockPos(w.x1() + 1, w.y1() + 40, w.z1() + 1))) l.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); }
    static void caveTickets(ServerLevel l, BlockPos... at) { for (BlockPos q : at) l.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q); }
    /** His trail as the save held it on his way down to #7 at 19:16:43 (s1-f81f): oldest first, his box's cell last. */
    static void caveTrail(ClaudeEntity c) {
        java.util.List<int[]> rows = new java.util.ArrayList<>();
        try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(KitPlugStages.class.getResourceAsStream("/claude_testterrain/w21_trail1916.gz"))))) { String ln; while ((ln = in.readLine()) != null) { String[] p = ln.trim().split(" "); rows.add(new int[] {0, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])}); } } catch (java.io.IOException e) { throw new RuntimeException(e); }
        for (int i = 0; i < rows.size(); i++) rows.get(i)[0] = -(rows.size() - i);
        com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
    }
    static void caveKit(ClaudeEntity c, int cobble, int deep) {
        c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.COBBLESTONE, cobble), new ItemStack(Items.COBBLED_DEEPSLATE, deep), new ItemStack(Items.TORCH, 14), new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.SPRUCE_LOG, 1), new ItemStack(Items.COOKED_COD, 3), new ItemStack(Items.DIRT, 51), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.FLINT, 2)}) c.getInventory().add(x);
    }
    /** Stage 2755 (rehearsal s1-f81f 19:16:43 on f81f64ee, World 21's copy): shut in his box at 583, 11, -244 in the dark cave, on his way down to portal #7 at 537, -18, -213 (76 off); six about (four creepers, a spider, a zombie), health 20, armor 6. cover.leave: "up to the surface ~601 s (64 up from under his floor ~141 s ... then over the land to 537, -18, -213)", the way it priced from in there WaysOut.quickest's, and that table unsaid. The same table from the same cells (the save's, his box, his way down from the land), his trail as it was then (it runs on from his box's cell down the cave to #7, as he walked it before) and his kit: his own way there over his trail priced, the walls of his own box no shut step on it. */
    private static boolean st2755(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(583, 11, -244), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, at, portal, new BlockPos(560, 0, -230));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2755Built = -1; s2755Z.clear(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_cave1916");
        if (s2755Built < 0) { if (!caveSlice(level, w, t[0] - 20)) return true;
            for (BlockPos q : new BlockPos[] {new BlockPos(580, 51, -240), new BlockPos(579, 52, -241), new BlockPos(580, 52, -241), new BlockPos(579, 53, -241), new BlockPos(580, 53, -241), new BlockPos(579, 54, -241)}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (his way down from the land, dug before) */
            s2755Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) if (!s2755Z.contains(m)) m.discard();
        if (t[0] == s2755Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(12100); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); caveKit(c, 43, 22); return true; }
        if (t[0] == s2755Built + 30) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            for (BlockPos q : new BlockPos[] {new BlockPos(582, 12, -244), new BlockPos(583, 11, -243), new BlockPos(584, 13, -244), new BlockPos(583, 13, -244), new BlockPos(583, 12, -243)}) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.bookForTest(c, q, "cobblestone", "cover"); } /* (his box: "shutting himself in at 583, 11, -244, 0 dig(s) and 5 block(s)") */
            caveTrail(c);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
            Object[][] mobs = {{EntityType.CREEPER, 586.5, 11.0, -240.5}, {EntityType.CREEPER, 588.5, 12.0, -240.5}, {EntityType.CREEPER, 587.5, 12.0, -238.5}, {EntityType.CREEPER, 589.5, 13.0, -236.5}, {EntityType.SPIDER, 573.5, 10.0, -241.5}, {EntityType.ZOMBIE, 587.5, 12.0, -231.5}}; /* (as cover.leave counted them: creepers 4, 6, 6, 8 off, a spider 10, a zombie 12) */
            for (Object[] mo : mobs) { var m = (net.minecraft.world.entity.Mob) ((EntityType<?>) mo[0]).create(level); m.moveTo((double) mo[1], (double) mo[2], (double) mo[3], 0, 0); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); m.setOnGround(true); m.setTarget(c); s2755Z.add(m); }
            return true; }
        if (t[0] > s2755Built + 30) for (var m : s2755Z) { m.setTarget(c); if (t[0] % 40 == 0 && m.isAlive()) m.playSound(net.minecraft.sounds.SoundEvents.STONE_STEP, 0.15f, 1f); } /* (their steps on the rock: heard, as live, "unseen" every one) */
        if (t[0] < s2755Built + 60) return true;
        if (stage[0] == 2757) return s2757Eval(stage, t, c, h, level, mock, w, at, portal);
        String table = "", own = "none"; String no = "?"; var q0 = com.claudemod.entity.nav.WaysOut.quickest(c, portal);
        try { var mw = com.claudemod.entity.nav.WaysOut.class.getDeclaredMethod("ways", ClaudeEntity.class, ServerLevel.class, BlockPos.class); mw.setAccessible(true); Object ws = mw.invoke(null, c, level, portal);
            var mo = ws.getClass().getDeclaredMethod("opts"); mo.setAccessible(true); @SuppressWarnings("unchecked") var opts = (java.util.List<com.claudemod.entity.life.Decide.Option>) mo.invoke(ws);
            StringBuilder sb = new StringBuilder(); for (var o : opts) { sb.append(o.name()).append(o.no() != null ? " out (" + o.no() + ")" : " ~" + Math.round(o.s()) + " s (" + o.detail() + ")").append("; "); if (o.name().equals("his own way there")) { own = o.no() != null ? "out" : "~" + Math.round(o.s()) + " s"; no = o.no(); } } table = sb.toString();
        } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
        String quick = q0 == null ? "none" : q0.opt().name() + " ~" + Math.round(q0.opt().s()) + " s";
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2755 ways out of his box at 583, 11, -244 to 537, -18, -213: {} | quickest: {}", table, quick);
        for (var m : s2755Z) m.discard(); s2755Z.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); caveClear(level, w); TripStages.home(c, h, level);
        check(no == null, "in his box at 583, 11, -244 his trail runs on from his cell down the cave to #7: his own way there " + own + (no == null ? "" : " (" + no + ")") + "; the table: " + table + " quickest: " + quick);
        pass(stage, t, "his own way there " + own + ", quickest " + quick);
        return true;
    }
    private static int s2755Built = -1; private static final java.util.List<net.minecraft.world.entity.Mob> s2755Z = new java.util.ArrayList<>();
    /** WaysOut's own table to that spot (its private ways(), as quickest reads it): {the table said, his own way there's option}. */
    static Object[] waysOwn(ClaudeEntity c, ServerLevel level, BlockPos to) {
        try { var mw = com.claudemod.entity.nav.WaysOut.class.getDeclaredMethod("ways", ClaudeEntity.class, ServerLevel.class, BlockPos.class); mw.setAccessible(true); Object ws = mw.invoke(null, c, level, to);
            var mo = ws.getClass().getDeclaredMethod("opts"); mo.setAccessible(true); @SuppressWarnings("unchecked") var opts = (java.util.List<com.claudemod.entity.life.Decide.Option>) mo.invoke(ws);
            StringBuilder sb = new StringBuilder(); com.claudemod.entity.life.Decide.Option own = null; for (var o : opts) { sb.append(o.name()).append(o.no() != null ? " out (" + o.no() + ")" : " ~" + Math.round(o.s()) + " s").append("; "); if (o.name().equals("his own way there")) own = o; }
            return new Object[] {sb.toString(), own};
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    private static String ownSaid(Object[] r) { var o = (com.claudemod.entity.life.Decide.Option) r[1]; return o == null ? "none" : o.no() != null ? "out (" + o.no() + ")" : "~" + Math.round(o.s()) + " s"; }
    /** Stage 2757 (risk of 3dc631cd, which read a block of his cover as one dig on his trail): stage 2755's box, his trail and the six about. (a) water over his box's roof at 583, 14, -244: the roof holds it back, a shut step; (b) lava there: the same; (c) the six about against none: what opening his box lets in priced on his own way there. */
    private static boolean s2757Eval(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock, ClaudeBodyTest.W15 w, BlockPos at, BlockPos portal) {
        BlockPos over = new BlockPos(583, 14, -244);
        level.setBlock(over, Blocks.WATER.defaultBlockState(), 2 | 16); com.claudemod.entity.life.Perception.sawCell(c, level, over); var a = waysOwn(c, level, portal);
        level.setBlock(over, Blocks.LAVA.defaultBlockState(), 2 | 16); com.claudemod.entity.life.Perception.sawCell(c, level, over); var b = waysOwn(c, level, portal);
        level.setBlock(over, Blocks.AIR.defaultBlockState(), 2 | 16); com.claudemod.entity.life.Perception.sawCell(c, level, over); var c1 = waysOwn(c, level, portal);
        for (var m : s2755Z) m.discard(); s2755Z.clear(); com.claudemod.entity.life.Perception.reset(c); var c2 = waysOwn(c, level, portal);
        String how = "(a) water over his roof: his own way there " + ownSaid(a) + "; (b) lava there: " + ownSaid(b) + "; (c) the six about: " + ownSaid(c1) + ", none about: " + ownSaid(c2);
        com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2757 {} | tables: (a) {} (b) {} (c) {} / {}", how, a[0], b[0], c1[0], c2[0]);
        var oa = (com.claudemod.entity.life.Decide.Option) a[1]; var ob = (com.claudemod.entity.life.Decide.Option) b[1]; var o1 = (com.claudemod.entity.life.Decide.Option) c1[1]; var o2 = (com.claudemod.entity.life.Decide.Option) c2[1];
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); caveClear(level, w); TripStages.home(c, h, level);
        check(oa != null && oa.no() != null, "water held back by his box's roof read as one dig on his trail: " + how);
        check(ob != null && ob.no() != null, "lava held back by his box's roof read as one dig on his trail: " + how);
        check(o1 != null && o2 != null && o1.no() == null && o2.no() == null && o1.s() > o2.s() + 30, "the six about his box not priced on his way out of it (opening it lets them in): " + how);
        pass(stage, t, how);
        return true;
    }
    /** Stage 2756 (rehearsal s1-f81f 19:22:29-31 on f81f64ee, World 21's copy): his shaft up from his cover, stopped by the aquifer and moved aside 19 cells, broke into the flooded column at 594, 32..33, -234; in it, water 14 and more over him, each run of the shaft decided shaft.water again ("swim up out (no air seen over it); aside in the rock") and put its cap over his head, every one refused NO_FACE (open water round it: 594, 35..39, -234), the gate refusing it again, 7 runs till "no cell of dry rock beside him ... the shaft ends". The cells as the run left them (the save after it; the lake's cell he set his footing in after this put back), his kit then, the shaft and his walk on queued: decided once, no cap put where nothing holds it. */
    private static boolean st2756(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(594, 33, -234), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, at, portal, new BlockPos(560, 0, -230));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2756Built = -1; s2756Puts = 0; s2756Shaft = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_cave1922");
        if (s2756Built < 0) { if (!caveSlice(level, w, t[0] - 20)) return true; level.setBlock(new BlockPos(587, 36, -229), Blocks.WATER.defaultBlockState(), 3); s2756Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
        if (t[0] == s2756Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(12600); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); caveKit(c, 64, 22); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 34)); return true; }
        if (t[0] < s2756Built + 30) return true;
        if (t[0] == s2756Built + 30) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.setAirSupply(c.getMaxAirSupply()); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            c.tasks.add(new Task.Shaft(at, 72)); c.tasks.add(new Task.GoTo(portal, 3.0)); s2756T = t[0]; s2756Tick = c.tickCount; return true; } /* ("next: [Shaft, GoTo 537, -18, -213]") */
        int s = t[0] - s2756T;
        if (s2756Shaft < 0 && !(c.currentTask instanceof Task.Shaft) && c.tasks.stream().noneMatch(x -> x instanceof Task.Shaft)) s2756Shaft = s;
        if (s < 20 * 4) return true;
        for (int y = 33; y <= 50; y++) { Integer f = c.attempts.last(com.claudemod.entity.life.Attempts.Kind.PLACE, new BlockPos(594, y, -234)); if (f != null && f >= s2756Tick) s2756Puts++; } /* (each cap refused there: NO_FACE, on his attempts) */
        String how = s2756Puts + " cap put(s) refused in his column at 594, -234, the shaft " + (s2756Shaft < 0 ? "still in hand at 4 s" : "done at " + s2756Shaft / 20.0 + " s") + ", at " + c.blockPosition().toShortString() + ", air " + c.getAirSupply() + ", doing " + c.currentTask;
        int puts = s2756Puts, end = s2756Shaft;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.setAirSupply(c.getMaxAirSupply()); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); caveClear(level, w); TripStages.home(c, h, level);
        check(puts <= 1, "in the flooded column, open water round the cell over his head: the cap put there again and again (nothing to set it against): " + how);
        check(end >= 0 && end <= 20, "his shaft in open water with no cap and no rock beside him: not decided once and done in 1 s: " + how);
        pass(stage, t, how);
        return true;
    }
    private static int s2756Built = -1, s2756T = -1, s2756Tick = 0, s2756Puts = 0, s2756Shaft = -1;
    /** Stage 2758 (rehearsal s1-f81f 19:21:46-19:22:29 on f81f64ee, World 21's copy): his shaft up from 599, 35, -248 met the aquifer twice (599, 39, -248; then 599, 38, -246, "3 of it up to stone"), and its second way aside, "19 cell(s) aside in the rock, 4 lower to under the land he walked at 588, 72, -238", ran at y 32-33 right under the aquifer he had met at y 34-38 (593, 34, -236 at 19:21:04, 595, 36, -242 at 19:18:15): its head dig at 594, 33, -234 opened 594, 34, -234, and he swam in it. The cells as they stood at 19:21:46 (the run's end, the 47 cells his shaft and that aside dug put back from the save), the water he had seen at those two (their sides), his trail to then, his kit: on his shaft and its ways aside a minute, never under the water. */
    private static final int[][] S2758_DUG = {{594, 32, -239}, {594, 32, -238}, {594, 32, -237}, {594, 32, -236}, {594, 32, -235}, {594, 32, -234}, {594, 33, -239}, {594, 33, -238}, {594, 33, -237}, {594, 33, -236}, {594, 33, -235}, {594, 33, -234}, {595, 32, -241}, {595, 32, -240}, {595, 32, -239}, {595, 33, -241}, {595, 33, -240}, {595, 33, -239}, {596, 32, -246}, {596, 32, -245}, {596, 32, -244}, {596, 32, -243}, {596, 32, -242}, {596, 32, -241}, {596, 33, -246}, {596, 33, -245}, {596, 33, -244}, {596, 33, -243}, {596, 33, -242}, {596, 33, -241}, {596, 34, -246}, {597, 33, -246}, {597, 34, -246}, {597, 35, -246}, {598, 34, -246}, {598, 35, -246}, {598, 36, -246}, {599, 35, -247}, {599, 35, -246}, {599, 36, -247}, {599, 36, -246}, {599, 37, -248}, {599, 37, -247}, {599, 37, -246}, {599, 38, -248}, {599, 38, -246}, {599, 39, -248}};
    private static boolean st2758(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos at = new BlockPos(599, 35, -248), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, at, portal, new BlockPos(560, 0, -230), c.blockPosition());
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2758Built = -1; s2758Wet = -1; s2758Low = 999; s2758Far = 0; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_cave1922");
        if (s2758Built < 0) { if (!caveSlice(level, w, t[0] - 20)) return true;
            var w0 = ClaudeBodyTest.w15(level, "w21_cave1916"); for (int[] q : S2758_DUG) level.setBlock(new BlockPos(q[0], q[1], q[2]), w0.at(q[0], q[1], q[2]), 2 | 16); /* (as the save had them: stone, the aquifer's water) */
            level.setBlock(new BlockPos(587, 36, -229), Blocks.WATER.defaultBlockState(), 2 | 16); s2758Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(60))) m.discard();
        if (t[0] == s2758Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, at); level.setDayTime(12500); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); caveKit(c, 64, 22); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 57)); return true; }
        if (t[0] < s2758Built + 30) return true;
        if (t[0] == s2758Built + 30) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.setAirSupply(c.getMaxAirSupply()); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            java.util.List<int[]> rows = new java.util.ArrayList<>();
            try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(new java.util.zip.GZIPInputStream(KitPlugStages.class.getResourceAsStream("/claude_testterrain/w21_trail1921.gz"))))) { String ln; while ((ln = in.readLine()) != null) { String[] p = ln.trim().split(" "); rows.add(new int[] {0, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])}); } } catch (java.io.IOException e) { throw new RuntimeException(e); }
            for (int i = 0; i < rows.size(); i++) rows.get(i)[0] = -(rows.size() - i); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][]));
            for (int i = Math.max(0, rows.size() - 135); i < rows.size(); i += 2) { int[] r = rows.get(i); c.setPos(r[1] + 0.5, r[2], r[3] + 0.5); com.claudemod.entity.life.CaveMap.lookRound(c, level); } c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); /* (his tunnels since his cover, as he saw them going through: CaveMap) */
            for (BlockPos hd : new BlockPos[] {new BlockPos(593, 34, -236), new BlockPos(595, 36, -242)}) for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) com.claudemod.entity.life.Perception.sawCell(c, level, hd.relative(d)); /* (the water over his head there, seen as he capped it) */
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(586, 25, -244), new BlockPos(594, 31, -232))) if (!level.getFluidState(q).isEmpty()) com.claudemod.entity.life.Perception.sawCell(c, level, q.immutable()); /* (his flooded tunnels under there, swum 19:21:25-34: "in water 26.2 s ... 29 swum in all") */
            c.mineFace = new BlockPos(389, 3, -245); /* (his mine 210 off, as it was: no ore on the way out of the ground) */ c.tasks.add(new Task.Shaft(at, 72)); c.tasks.add(new Task.GoTo(portal, 3.0)); s2758T = t[0]; return true; } /* ("straight up from 599, 35, -248 to the land at y 72") */
        int s = t[0] - s2758T; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ());
        if (s2758Wet < 0 && c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) s2758Wet = s; s2758Low = Math.min(s2758Low, f.getY()); s2758Far = Math.max(s2758Far, f.distManhattan(at));
        if (s % 100 == 0) com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2758 {} s: at {}, eyes in water {}, doing {}, {} queued", s / 20, f.toShortString(), c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER), c.currentTask, c.tasks.size());
        if (s < 20 * 60 && s2758Wet < 0) return true;
        String how = (s2758Wet < 0 ? "never under water in 60 s" : "under water at " + s2758Wet / 20.0 + " s") + ", at " + f.toShortString() + ", lowest y " + s2758Low + ", " + s2758Far + " the farthest from his shaft's foot, doing " + c.currentTask;
        int wet = s2758Wet;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.mineFace = null; ClaudeBodyTest.hEnd(c, level, at); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.setAirSupply(c.getMaxAirSupply()); level.setDayTime(6000);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); caveClear(level, w); TripStages.home(c, h, level);
        check(wet < 0, "his shaft's way aside under the aquifer he had met at y 34-38 dug into it: " + how);
        pass(stage, t, how);
        return true;
    }
    private static int s2758Built = -1, s2758T = -1, s2758Wet = -1, s2758Low = 999, s2758Far = 0;
    /** Stage 2759 (2272a1ff's last way): his shaft up from the end of his tunnel stopped by water he knows over the block over his head (an aquifer at y+2..+4 east of him); every step aside (north, south, east) has that water's level at its roof, none goes down (his own bridge blocks under them, known water under his own floor), his tunnel back west 40 along his trail to where he's going. The wet step priced against ending the shaft: here the stone over his head is rock he saw beside each roof, so the step with its roof capped as it opens (~3 s) against his way back (~11 s); never under water, his cut dry. Red on 2272a1ff: the wet step taken bare, the cut flooded, him in it. */
    private static boolean st2759(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(31000, 50, 31000), to = o.offset(-40, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, o, to, o.offset(-20, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2759T = -1; s2759Wet = -1; s2759End = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        if (t[0] == 20) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-44, -4, -6), o.offset(8, 16, 6))) level.setBlock(q, (q.getY() <= o.getY() - 4 ? Blocks.BEDROCK : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-44, 17, -6), o.offset(8, 30, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (int x = -40; x <= 0; x++) for (int y = 0; y <= 1; y++) level.setBlock(o.offset(x, y, 0), Blocks.AIR.defaultBlockState(), 2 | 16); /* (his tunnel, and his cell at its end) */
            for (BlockPos q : BlockPos.betweenClosed(o.offset(0, 2, -4), o.offset(5, 4, 4))) if (!q.equals(o.above(2))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); /* (the aquifer east of him, its floor at his roofs' level) */
            level.setBlock(o.below(2), Blocks.WATER.defaultBlockState(), 2 | 16); /* (water under his own floor) */
            for (BlockPos q : new BlockPos[] {o.offset(0, -1, -1), o.offset(0, -1, 1), o.offset(1, -1, 0)}) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.builtCells(c).put(q.immutable(), "WorkGoal.doPlace"); } /* (his own bridge blocks under the cells aside) */
            return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        if (t[0] == 30) { ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(6000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); caveKit(c, 64, 22); return true; }
        if (t[0] < 50) return true;
        if (t[0] == 50) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.setAirSupply(c.getMaxAirSupply()); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            int[][] rows = new int[41][]; for (int i = 0; i <= 40; i++) rows[i] = new int[] {-(41 - i) * 10, o.getX() - 40 + i, o.getY(), o.getZ()}; com.claudemod.entity.nav.Route.trailForTest(c, rows); /* (his way in along his tunnel) */
            com.claudemod.entity.life.Perception.sawCell(c, level, o.above(3)); com.claudemod.entity.life.Perception.sawCell(c, level, o.below(2)); /* (the water over the block over his head, and under his floor) */
            c.tasks.add(new Task.Shaft(o, o.getY() + 16)); c.tasks.add(new Task.GoTo(to, 2.0)); s2759T = t[0]; return true; }
        int s = t[0] - s2759T;
        boolean wet = false; for (BlockPos q : new BlockPos[] {o, o.above(), o.offset(0, 0, -1), o.offset(0, 1, -1), o.offset(0, 0, 1), o.offset(0, 1, 1), o.offset(1, 0, 0), o.offset(1, 1, 0)}) if (!level.getFluidState(q).isEmpty()) wet = true;
        if (c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && s2759Wet < 0) s2759Wet = s;
        if (s2759End < 0 && !(c.currentTask instanceof Task.Shaft) && c.tasks.stream().noneMatch(x -> x instanceof Task.Shaft)) s2759End = s;
        if (s < 20 * 10) return true;
        String how = (s2759Wet < 0 ? "never under water" : "under water at " + s2759Wet / 20.0 + " s") + ", " + (wet ? "water in his cut at 10 s" : "his cut dry at 10 s") + ", the shaft " + (s2759End < 0 ? "still in hand" : "done at " + s2759End / 20.0 + " s") + ", at " + c.blockPosition().toShortString() + ", doing " + c.currentTask + ", " + c.tasks.size() + " queued";
        int wt = s2759Wet; boolean flooded = wet;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, o); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.setAirSupply(c.getMaxAirSupply());
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-44, -4, -6), o.offset(8, 30, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); TripStages.home(c, h, level);
        check(wt < 0 && !flooded, "every step aside opening the water he knew, none down, his tunnel back 40 along his trail: his cut flooded: " + how);
        pass(stage, t, how);
        return true;
    }
    private static int s2759T = -1, s2759Wet = -1, s2759End = -1;
    /** Stage 2760 (user 12-19, "Yes, price it in": the pile run's way into the Nether priced between #7 down its dark cave and a portal at his base first, his pick whichever costs less). The rehearsal start: his save as World 21's copy holds it (his house, his portals #1-#8, the lava he knows, his two Nether piles, his trails) read in as a relaunch reads it, his pack at 17:37:59 (5 diamonds, flint, a water bucket, no iron), #7's cave from the save; at his house as his run sends him to #7. portal.base: "a portal at his base" priced (his way to #7 for the lava by it and the obsidian he saw standing there, a pick from 3 of his diamonds, the build, its light, the Nether leg from where it lands), not out for "its lava is by #7 itself"; then the work its pick starts. */
    private static boolean st2760(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos house = new BlockPos(386, 69, -254), portal = new BlockPos(537, -18, -213);
        if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, house, portal, new BlockPos(560, 0, -230), c.blockPosition());
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2760Built = -1; s2760T = -1; s2760Table = ""; s2760Lines.clear(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.DeathLog.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] < 20) return true;
        var w = ClaudeBodyTest.w15(level, "w21_cave1916");
        if (s2760Built < 0) { if (!caveSlice(level, w, t[0] - 20)) return true; s2760Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(house).inflate(48))) m.discard();
        if (t[0] == s2760Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, house); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            try (var in = KitPlugStages.class.getResourceAsStream("/claude_testterrain/w21_start_mine.dat")) { var tag = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); com.claudemod.context.PlayerProfile.setMine(mock[0], tag.getCompound("mine")); c.loadMineTest(mock[0]); } catch (java.io.IOException e) { check(false, "setup: " + e); }
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.STONE_PICKAXE, 1), new ItemStack(Items.WOODEN_PICKAXE), new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.FLINT, 2), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_PLANKS, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COOKED_SALMON, 1), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.ROTTEN_FLESH, 9), new ItemStack(Items.GRAVEL, 4)}) c.getInventory().add(x); /* (his pack at 17:37:59) */
            ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); /* (his two piles in the Nether, as the rehearsal's start has them: his diamond pick in the one at 89, 51, 47) */
            java.util.function.BiFunction<BlockPos, net.minecraft.world.item.Item[], java.util.List<net.minecraft.world.entity.item.ItemEntity>> pile = (p, its) -> { var l = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : its) l.add(new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(it))); return l; };
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(110, 37, 73), pile.apply(new BlockPos(110, 37, 73), new net.minecraft.world.item.Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}));
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(89, 51, 47), pile.apply(new BlockPos(89, 51, 47), new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.DIAMOND_SWORD, Items.SHIELD, Items.BOW}));
            c.playerGoal = "beat the ender dragon"; return true; }
        if (t[0] == s2760Built + 20) { BlockPos at = c.house != null ? c.house.outside() : house; for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, -1, 2))) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty()) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 1, 1))) if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); return true; }
        if (t[0] < s2760Built + 40) return true;
        if (t[0] == s2760Built + 40) { com.claudemod.entity.life.PortalMap.Portal far = null; for (var p : com.claudemod.entity.life.PortalMap.net(c).portals) if (p.id == 7) far = p;
            if (far == null) { check(false, "setup: no #7 in his save (" + com.claudemod.entity.life.PortalMap.net(c).portals.size() + " portals)"); return true; }
            var step = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1);
            String r = com.claudemod.director.BaseYard.portalFirst(c, level, far, step); s2760Table = com.claudemod.director.BaseYard.lastTable;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2760 portal.base at his house ({}): {} | returned {} | queue {}", c.blockPosition().toShortString(), s2760Table, r, c.skillQueue);
            if (r == null) c.skillQueue.addFirst(step); /* (his run's step goes on as the choice left it) */
            s2760T = t[0]; return true; }
        int s = t[0] - s2760T;
        if (c.lastSkillLine != null && !c.lastSkillLine.isEmpty() && (s2760Lines.isEmpty() || !s2760Lines.get(s2760Lines.size() - 1).equals(c.lastSkillLine))) s2760Lines.add(c.lastSkillLine);
        if (s < 20 * 20) return true;
        String table = s2760Table, lines = String.join(" | ", s2760Lines), pick = table.contains("-> ") ? table.substring(table.indexOf("-> ") + 3) : "none";
        boolean pickOk = c.getInventory().countItem(Items.DIAMOND_PICKAXE) > 0, walk = lines.contains("enter_portal ->"); /* (his run on to #7: its kit first, or the walk) */
        String how = "pick: " + pick + "; diamond pick on him " + pickOk + "; his lines: " + lines + "; doing " + c.currentTask + ", queue " + c.skillQueue;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; ClaudeBodyTest.hEnd(c, level, house); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.house = null; caveClear(level, w); TripStages.home(c, h, level);
        check(table.contains("a portal at his base ~"), "the pile run at his house: a portal at his base not priced against #7: " + table);
        check(pick.startsWith("a portal at his base from") ? walk : pick.startsWith("a portal at his base") ? pickOk || lines.contains("diamond_pickaxe") || lines.contains("build_portal") || lines.contains("obsidian") : walk, "the work his pick starts not begun in 20 s: " + how);
        pass(stage, t, table + " || " + how);
        return true;
    }
    private static int s2760Built = -1, s2760T = -1; private static String s2760Table = ""; private static final java.util.List<String> s2760Lines = new java.util.ArrayList<>();
    /** Stage 2764 (rehearsal s1-6dac 22:25:47-22:26:27 on 6dac7dd8): at his house, 1 meal on him, his pile up in the Nether; recovery.run_food: "food first ~1142 s (1 cooked_salmon)", the try came up empty in 40 s ("collect salmon -> failed: came up empty"), and the re-ask struck it out: "food first out (asked for 40 s ago, this is what came of it (the same again: fish))", 3 fish by him, and the run went into the Nether with 0 meals. His save (portals, trails), his pile filed, a pool by him with 3 salmon; the run's prep asked, then asked again 40 s on with nothing come of it: food first still priced (its last try's time on it), not struck out. */
    private static boolean st2764(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(386, 69, -254), pool = o.offset(3, -1, 0); if (t[0] == 1 || t[0] % 10 == 0) caveTickets(level, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2764[0] = s2764[1] = ""; s2764Fish.clear(); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, -3, -3), o.offset(6, -1, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(o.offset(-3, 0, -3), o.offset(6, 4, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(pool.offset(-1, -1, -1), pool.offset(1, 0, 1))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 3); /* (by his house as the run asked: a pool with a school in it) */
            try (var in = KitPlugStages.class.getResourceAsStream("/claude_testterrain/w21_start_mine.dat")) { var tag = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); com.claudemod.context.PlayerProfile.setMine(mock[0], tag.getCompound("mine")); c.loadMineTest(mock[0]); } catch (java.io.IOException e) { check(false, "setup: " + e); }
            com.claudemod.entity.life.DeathLog.reset(c); c.house = null; c.mineFace = null;
            ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pC = new BlockPos(89, 51, 47);
            var l = new java.util.ArrayList<net.minecraft.world.entity.item.ItemEntity>(); for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET, Items.ARROW, Items.CHARCOAL, Items.COOKED_COD, Items.CRAFTING_TABLE, Items.FURNACE, Items.STONE_PICKAXE}) l.add(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(it)));
            com.claudemod.entity.life.DeathLog.died(c, nl, pC, l);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.STONE_SHOVEL), new ItemStack(Items.WOODEN_PICKAXE), new ItemStack(Items.BOW), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.COOKED_COD, 1), new ItemStack(Items.PUFFERFISH, 1), new ItemStack(Items.ROTTEN_FLESH, 9), new ItemStack(Items.SNOWBALL, 12), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 1), new ItemStack(Items.COBBLESTONE, 42), new ItemStack(Items.COBBLED_DEEPSLATE, 32), new ItemStack(Items.DIRT, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.FLINT, 2), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.CRAFTING_TABLE)}) c.getInventory().add(x); /* (his pack at 22:25:47: 1 meal, 7 food points, his diamond sword, a gold piece) */
            c.playerGoal = "beat the ender dragon"; return true; }
        if (t[0] == 10) { for (int i = 0; i < 3; i++) { var f = EntityType.SALMON.create(level); f.moveTo(pool.getX() + 0.5 + (i - 1) * 0.6, pool.getY() + 0.2, pool.getZ() + 0.5, 0, 0); f.setNoAi(true); f.setPersistenceRequired(); level.addFreshEntity(f); s2764Fish.add(f); } return true; }
        if (t[0] > 10 && t[0] % 20 == 0) for (var f : s2764Fish) com.claudemod.entity.life.Perception.felt(c, f); /* (in sight by him: the school he saw) */
        if (t[0] == 30) { var dn = com.claudemod.entity.life.DeathLog.of(c).stream().filter(com.claudemod.entity.life.DeathLog.Death::pending).findFirst().orElse(null);
            if (dn == null) { check(false, "setup: no pile on file"); return true; }
            var k1 = com.claudemod.entity.life.Decide.runKit(c, level, dn); s2764[0] = k1.first().toString();
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2764 first ask: {} | {}", k1.first(), k1.why());
            int now = level.getServer().getTickCount(); c.attempts.counters.put("runFoodAsk", now - 20 * 40); c.attempts.counters.put("runFoodAskUnder", 0); c.attempts.counters.put("runFoodAskPick", java.util.Objects.hashCode(com.claudemod.director.Kit.foodSig(c))); c.attempts.counters.put("runFoodAskHad", (int) Math.round(com.claudemod.director.Kit.carried(c))); /* (the ask 40 s ago, as runAsked files it; nothing came of it) */
            var k2 = com.claudemod.entity.life.Decide.runKit(c, level, dn); s2764[1] = k2.first().toString();
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2764 asked again 40 s on: {} | {}", k2.first(), k2.why()); return true; }
        if (t[0] < 40) return true;
        String first = s2764[0], again = s2764[1];
        for (var f : s2764Fish) f.discard(); s2764Fish.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); TripStages.home(c, h, level); c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; c.attempts.counters.keySet().removeIf(k -> k.startsWith("runFood")); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.house = null; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent();
        check(first.contains("obtain"), "setup: the first ask didn't put food first: " + first);
        check(again.contains("obtain"), "1 meal on him, 3 fish in the pool by him, his last try 40 s ago come to nothing: food first not asked again: " + again);
        pass(stage, t, "first " + first + "; again " + again);
        return true;
    }
    private static final String[] s2764 = new String[2]; private static final java.util.List<net.minecraft.world.entity.Mob> s2764Fish = new java.util.ArrayList<>();
    /** Stage 2765 (rehearsal s1-6dac 22:34:04 on 6dac7dd8, the link): the plan that turned away from pile B priced C to B "26 s [16-44] ... the straight line by his dig estimate" after its 60 ms of route searches were spent, against 59 s searched straight to B; on the same cells the search gives ~49 s. The save's Nether (w21_pileb), his save's trails, him at 86, 37, 36, piles B (59 s) and C (245 s): (1) C to B with the searches spent, on loaded land, priced near what the search gives there; (2) that spent price not kept as his leg for 30 s (asked again with a search to spare, the search's); (3) the two-stop plan with the start legs searched and C to B spent keeps B first. */
    private static boolean st2765(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos me = new BlockPos(86, 37, 36), pB = new BlockPos(110, 37, 73), pC = new BlockPos(89, 51, 47);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2765Built = -1; s2765Said = ""; s2765Blocked = ""; s2765R = null; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5 || t[0] % 100 == 0) for (int cx = 1; cx <= 8; cx++) for (int cz = -3; cz <= 6; cz++) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cx, cz), 2, new BlockPos(cx * 16, 40, cz * 16));
        if (t[0] < 20) return true;
        if (s2765Built < 0) { if (!ClaudeBodyTest.w15Slice(nl, ClaudeBodyTest.w15(nl, "w21_pileb"), t[0] - 20)) return true; s2765Built = t[0]; return true; }
        if (t[0] % 20 == 0) for (var m : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) m.discard();
        if (t[0] == s2765Built + 10) { ClaudeBodyTest.hStart(c, h, level, mock, h.absolutePos(new BlockPos(2, 2, 2))); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            try (var in = KitPlugStages.class.getResourceAsStream("/claude_testterrain/w21_start_mine.dat")) { var tag = net.minecraft.nbt.NbtIo.readCompressed(in, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); com.claudemod.context.PlayerProfile.setMine(mock[0], tag.getCompound("mine")); c.loadMineTest(mock[0]); } catch (java.io.IOException e) { check(false, "setup: " + e); }
            com.claudemod.entity.life.DeathLog.reset(c);
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.TORCH, 6), new ItemStack(Items.IRON_INGOT, 6)}) c.getInventory().add(x);
            c.setHealth(16); c.getFoodData().setFoodLevel(11); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.DeathLog.died(c, nl, pB, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pB.getX() + 0.5, pB.getY(), pB.getZ() + 0.5, new ItemStack(Items.DIAMOND_SWORD)))); var dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 59 * 20; dl.get(dl.size() - 1).what = "diamond_sword, shield, diamond_helmet, diamond_chestplate, diamond_leggings, diamond_boots"; for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_SWORD, Items.SHIELD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) s2709Item(nl, pB, new ItemStack(it), 59);
            return true; }
        if (t[0] == s2765Built + 20) { var d0 = com.claudemod.entity.life.TripPlan.firstPile(c, nl); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2765 on his way to {} (pile B alone, as at 22:33:14)", d0 == null ? "none" : d0.at.toShortString()); /* (his way to B, the plan begun) */
            var dl = com.claudemod.entity.life.DeathLog.of(c); com.claudemod.entity.life.DeathLog.died(c, nl, pC, java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, pC.getX() + 0.5, pC.getY(), pC.getZ() + 0.5, new ItemStack(Items.DIAMOND_PICKAXE)))); dl = com.claudemod.entity.life.DeathLog.of(c); dl.get(dl.size() - 1).loadedTicks = 6000 - 245 * 20; dl.get(dl.size() - 1).what = "diamond_pickaxe, bow, diamond_boots, diamond_leggings"; for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS}) s2709Item(nl, pC, new ItemStack(it), 245); /* (C open again by him, as at 22:34:04) */
            return true; }
        if (t[0] < s2765Built + 30) return true;
        if (t[0] == s2765Built + 30) {
            try { var T = com.claudemod.entity.life.TripPlan.class; var fEnd = T.getDeclaredField("searchEndNs"); fEnd.setAccessible(true); var fLeg = T.getDeclaredField("legMemo"); fLeg.setAccessible(true); var fSeen = T.getDeclaredField("seenMemo"); fSeen.setAccessible(true);
                var legMemo = (java.util.Map<?, ?>) fLeg.get(null); var seenMemo = (java.util.Map<?, ?>) fSeen.get(null); String N = com.claudemod.entity.life.PortalMap.NETHER;
                legMemo.clear(); seenMemo.clear(); fEnd.setLong(null, Long.MAX_VALUE); /* (the searches to spare: his searched legs, the start ones and C to B, as a plan with time makes them) */
                var mb = com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pB); var mc = com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pC); var cbS = com.claudemod.entity.life.TripPlan.leg(c, N, pC, N, pB);
                legMemo.clear(); seenMemo.clear(); fEnd.setLong(null, 0L); /* (the plan's searches spent, as at 22:34:04 after five) */
                var cbF = com.claudemod.entity.life.TripPlan.leg(c, N, pC, N, pB);
                fEnd.setLong(null, Long.MAX_VALUE); seenMemo.clear(); var cbAgain = com.claudemod.entity.life.TripPlan.leg(c, N, pC, N, pB); /* (asked again inside 30 s with a search to spare) */
                legMemo.clear(); seenMemo.clear(); fEnd.setLong(null, Long.MAX_VALUE); com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pB); com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pC); fEnd.setLong(null, 0L); com.claudemod.entity.life.TripPlan.leg(c, N, pC, N, pB); com.claudemod.entity.life.TripPlan.leg(c, N, pB, N, pC); /* (the 22:34:04 table: start legs searched, C to B spent) */ var fMemo = com.claudemod.entity.life.TripPlan.class.getDeclaredField("memo"); fMemo.setAccessible(true); ((java.util.Map<?, ?>) fMemo.get(null)).clear(); /* (the plan made again now, a pile new by him) */
                var d = com.claudemod.entity.life.TripPlan.firstPile(c, nl);
                s2765R = new double[] {cbS.s(), cbF.s(), cbAgain.s()}; s2765Said = String.format("me to B %.0f s (%s); me to C %.0f s; C to B searched %.0f s (%s), with the searches spent %.0f s (%s), asked again with a search to spare %.0f s (%s); first pile %s", mb.s(), mb.how(), mc.s(), cbS.s(), cbS.how(), cbF.s(), cbF.how(), cbAgain.s(), cbAgain.how(), d == null ? "none" : d.at.toShortString());
            } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2765 {}", s2765Said); return true; }
        if (t[0] == s2765Built + 35) { /* (the other side: B's way made dear, a lava lake round it, and C's clock short; every leg searched, nothing on estimate: the searched price turns him) */
            for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) { if (dx * dx + dz * dz > 81) continue; boolean isle = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                nl.setBlock(pB.offset(dx, -1, dz), isle ? Blocks.NETHERRACK.defaultBlockState() : Blocks.LAVA.defaultBlockState(), 2);
                for (int dy = 0; dy <= 3; dy++) if (!(isle && dy == 0)) nl.setBlock(pB.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pC).inflate(3))) e.discard();
            var dl = com.claudemod.entity.life.DeathLog.of(c); for (var d0 : dl) if (d0.at.equals(pC)) d0.loadedTicks = 6000 - 100 * 20;
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.BOW, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS}) s2709Item(nl, pC, new ItemStack(it), 100);
            return true; }
        if (t[0] == s2765Built + 38) {
            try { var T = com.claudemod.entity.life.TripPlan.class; var fEnd = T.getDeclaredField("searchEndNs"); fEnd.setAccessible(true); var fLeg = T.getDeclaredField("legMemo"); fLeg.setAccessible(true); var fSeen = T.getDeclaredField("seenMemo"); fSeen.setAccessible(true); var fMemo = T.getDeclaredField("memo"); fMemo.setAccessible(true); String N = com.claudemod.entity.life.PortalMap.NETHER;
                ((java.util.Map<?, ?>) fLeg.get(null)).clear(); ((java.util.Map<?, ?>) fSeen.get(null)).clear(); fEnd.setLong(null, Long.MAX_VALUE);
                var mb = com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pB); var mc = com.claudemod.entity.life.TripPlan.leg(c, N, c.blockPosition(), N, pC); var cb = com.claudemod.entity.life.TripPlan.leg(c, N, pC, N, pB); var bc = com.claudemod.entity.life.TripPlan.leg(c, N, pB, N, pC);
                ((java.util.Map<?, ?>) fMemo.get(null)).clear(); var d = com.claudemod.entity.life.TripPlan.firstPile(c, nl);
                s2765Blocked = String.format("B in a lava lake, C 100 s left, all searched: me to B %.0f s (%s), me to C %.0f s, C to B %.0f s, B to C %.0f s; first pile %s", mb.s(), mb.how(), mc.s(), cb.s(), bc.s(), d == null ? "none" : d.at.toShortString());
            } catch (ReflectiveOperationException e) { check(false, "setup: " + e); }
            com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2765 {}", s2765Blocked); return true; }
        if (t[0] < s2765Built + 40) return true;
        String said = s2765Said; double[] r = s2765R;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.playerGoal = ""; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(30, 26, -45, 131, 71, 101))) e.discard();
        com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); c.house = null; c.setHealth(20); TripStages.home(c, h, level);
        if (r == null) { check(false, "setup: no legs priced: " + said); return true; }
        check(Math.abs(r[1] - r[0]) <= 0.3 * r[0], "C to B with the plan's searches spent priced far off what the search gives on the same cells: " + said);
        check(Math.abs(r[2] - r[0]) <= 0.15 * r[0], "the spent price kept as his leg: asked again with a search to spare it read the same: " + said);
        check(said.endsWith("first pile " + pB.toShortString()), "on his way to B 59 s from despawning, C open again 245 s up its ledge, C to B priced with the searches spent: turned away from B: " + said);
        check(s2765Blocked.endsWith("first pile " + pC.toShortString()), "B's way made dear (a lava lake round it) and C's clock short, every leg searched: still held to B (a searched price must still turn him): " + s2765Blocked);
        pass(stage, t, said + " | " + s2765Blocked);
        return true;
    }
    private static String s2765Blocked = ""; private static int s2765Built = -1; private static String s2765Said = ""; private static double[] s2765R;
    /** Stage 2766 (rehearsal s1-6dac 22:33-22:41 on 6dac7dd8, in the Nether on the run back to his piles, 0 meals): "kit.food ... hunt hoglins" said 182 times, "nether.food ... under the line: the food trip goes ahead" every 10 s while no trip went (the run owns its food: "its food was the run's to price, no trip home for it"), and at 22:35:42 gear_up's "collect porkchop x20 -> failed: it's night and I'm not geared for the open ... shelter till morning", the overworld's night held over a world with no night. In the Nether, the overworld at midnight, 0 meals, his run's step in his queue, hoglins by him: (1) no "the food trip goes ahead" said while the run owns the food; (2) the kit's food price said once for the same pick, not each time a hoglin moves; (3) collect porkchop not refused for the night. */
    private static boolean st2766(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(3000, 70, 3000);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2766Lines.clear(); s2766On = false; s2766Hog.clear(); s2766Collect = ""; com.claudemod.entity.life.DeathLog.reset(c); s2766Tap(); }
        c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no");
        if (t[0] == 5) { nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -3, -12), o.offset(12, -1, 12))) nl.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -12), o.offset(12, 8, 12))) nl.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WOODEN_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.FURNACE), new ItemStack(Items.COAL, 8)}) c.getInventory().add(x);
            c.setHealth(16); c.getFoodData().setFoodLevel(12); level.setDayTime(18000); c.playerGoal = "beat the ender dragon";
            com.claudemod.entity.life.DeathLog.died(c, nl, o.offset(200, 0, 200), java.util.List.of(new net.minecraft.world.entity.item.ItemEntity(nl, o.getX() + 200.5, o.getY(), o.getZ() + 200.5, new ItemStack(Items.DIAMOND_CHESTPLATE)))); /* (his pile further on: his run's own) */
            c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
            com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, o.offset(-60, 0, -60), "him", "lit"); /* (his portal #8 ~100 off, as live: the come-back line priced by it) */
            for (int i = 0; i < 2; i++) { var hg = EntityType.HOGLIN.create(nl); hg.moveTo(o.getX() + 6.5 + i * 2, o.getY(), o.getZ() + 3.5, 0, 0); hg.setNoAi(true); hg.setPersistenceRequired(); nl.addFreshEntity(hg); s2766Hog.add(hg); }
            return true; }
        if (t[0] > 5 && t[0] % 20 == 0) for (var hg : s2766Hog) com.claudemod.entity.life.Perception.felt(c, hg);
        if (t[0] == 20) s2766On = true;
        if (t[0] >= 20 && t[0] <= 220 && t[0] % 45 == 20) { int k = (t[0] - 20) / 45; for (var hg : s2766Hog) hg.teleportTo(hg.getX() + (k % 2 == 0 ? 1 : -1), hg.getY(), hg.getZ()); com.claudemod.director.ClaudeLife.netherFoodTest(c, nl); com.claudemod.director.Kit.foodAsk(c); } /* (his checks ask the food price again as the hoglins shift about) */
        if (t[0] == 238) { for (var hg : s2766Hog) hg.discard(); s2766Hog.clear(); for (int i = 0; i < 2; i++) { var hg = EntityType.HOGLIN.create(nl); hg.moveTo(o.getX() + 6.5 + i * 2, o.getY(), o.getZ() + 3.5, 0, 0); hg.setNoAi(true); hg.setPersistenceRequired(); nl.addFreshEntity(hg); s2766Hog.add(hg); com.claudemod.entity.life.Perception.felt(c, hg); } return true; } /* (fresh ones for the collect: the arena's mob sweep takes the first) */
        if (t[0] == 240) { s2766On = false; c.skillQueue.clear(); c.lastStep = null; s2766Collect = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "collect", "porkchop", 2); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] 2766 collect porkchop in the Nether at the overworld's midnight: {} (him at {} in {}, hoglins {})", s2766Collect, c.blockPosition().toShortString(), c.level().dimension().location(), s2766Hog.stream().map(m0 -> m0.blockPosition().toShortString() + (m0.isAlive() ? "" : " dead") + " " + m0.level().dimension().location()).toList()); return true; }
        if (t[0] < 250) return true;
        com.claudemod.entity.life.PortalMap.net(c).portals.clear();
        long goes = s2766Lines.stream().filter(l -> l.startsWith("[Claude decide] nether.food") && l.contains("the food trip goes ahead")).count(), kit = s2766Lines.stream().filter(l -> l.startsWith("[Claude decide] kit.food")).count(); String col = s2766Collect;
        for (var hg : s2766Hog) hg.discard(); s2766Hog.clear(); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.playerGoal = ""; level.setDayTime(6000); com.claudemod.entity.life.DeathLog.reset(c); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        c.teleportTo(level, h.absolutePos(new BlockPos(2, 2, 2)).getX() + 0.5, h.absolutePos(new BlockPos(2, 2, 2)).getY(), h.absolutePos(new BlockPos(2, 2, 2)).getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); com.claudemod.entity.nav.Route.changedDimension(c); TripStages.home(c, h, level);
        check(goes == 0, "on the run back to his pile, the run owning its food: \"the food trip goes ahead\" said " + goes + " time(s) with no trip going");
        check(kit <= 1, "the kit's food price said " + kit + " times for the same pick as the hoglins shifted: " + s2766Lines.stream().filter(l -> l.startsWith("[Claude decide] kit.food")).limit(2).toList());
        check(!col.startsWith("failed: it's night"), "collect porkchop in the Nether refused by the overworld's night: " + col);
        pass(stage, t, "trip-goes-ahead lines " + goes + ", kit.food lines " + kit + ", collect: " + col);
        return true;
    }
    private static final java.util.List<String> s2766Lines = java.util.Collections.synchronizedList(new java.util.ArrayList<>()); private static volatile boolean s2766On, s2766Tapped; private static final java.util.List<net.minecraft.world.entity.Mob> s2766Hog = new java.util.ArrayList<>(); private static String s2766Collect = "";
    private static void s2766Tap() { if (s2766Tapped) return; s2766Tapped = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2766", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2766On) return; String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude decide] kit.food") || m.startsWith("[Claude decide] nether.food")) s2766Lines.add(m); } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
}
