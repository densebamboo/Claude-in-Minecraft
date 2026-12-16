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

/** Stages 1545, 2437 and 1147 (creepers after him; Day to Day 12-15): their own class, ClaudeBodyTest's constant pool is full. */
final class CreeperStages {
    private CreeperStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 1545: return st1545(stage, t, c, h, level, mock);
            case 2437: return st2437(stage, t, c, h, level, mock);
            case 1147: return st1147(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /** Stage 1545 (D2D death 55, live 02:57:42 11-12: 20 HP, armor 0, a stone axe, a creeper 2.4 off after him on his walk, a zombie 3 and a skeleton 5 off; walk.blocked queued the Attack, doAttack broke off, and the walk again: 9 rounds in 0.7 s, never a step away, blown up). The creeper on his way: one Attack queued at most, then never in its blast (it goes off 6+ off him, or it's dead by his hand).
     *  Restaged 12-15: the creeper has its own AI. It had none, so it never lit (vanilla's SwellGoal lights one under 3 blocks of the one it's after, with a line on him) and he fought a creeper that stood unlit beside him; the getaway check failed alone on every build back to 256e9df0 (5 of 5 each on 256e9df0, 238ae339, a6ec8dfe, 175b7f18) and passed in a batch only when earlier stages' fight records tipped walk.blocked to the run. With its AI on main: one swing, the break-off on its hiss, a sprint north-west, it went off 6.3-6.9 off him (9 of 9 runs). He takes no damage here (invulnerable): its blast is judged by where he was when it went (vanilla: none past 6 for a creeper's). */
    private static net.minecraft.world.entity.Mob[] sM; private static int sT, sFlee, sAtk, sEnd; private static double sLastD, sMinD; private static String sHow; private static Task sLast;
    private static boolean st1545(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); sM = null; sT = -1; sFlee = 0; sAtk = 0; sEnd = -1; sLastD = -1; sMinD = 99; sHow = null; sLast = null; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (sM == null || !java.util.Arrays.asList(sM).contains(e)) e.discard();
        if (t[0] == 10) {
            arena(level, o, Blocks.STONE);
            c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.STONE_AXE)); c.getInventory().items.set(1, new ItemStack(Items.COBBLESTONE, 8)); c.getInventory().selected = 0;
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear(); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f);
            c.setInvulnerable(true); level.setDayTime(6000);
        }
        if (t[0] == 20) { // (the zombie, the skeleton and the far creeper still, as before: the creeper on his way is the test)
            sM = new net.minecraft.world.entity.Mob[] {EntityType.CREEPER.create(level), EntityType.ZOMBIE.create(level), EntityType.SKELETON.create(level), EntityType.CREEPER.create(level)}; double[][] at = {{2.9, 0.5}, {0.5, 3.5}, {-4.5, 0.5}, {0.5, -11.5}};
            for (int k = 0; k < sM.length; k++) { var m = sM[k]; m.moveTo(o.getX() + at[k][0], o.getY(), o.getZ() + at[k][1], 90, 0); m.setPersistenceRequired(); m.setNoAi(k > 0); level.addFreshEntity(m); m.setTarget(c); com.claudemod.entity.life.Perception.felt(c, m); }
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.tasks.add(new Task.GoTo(o.offset(4, 0, 0), 1.0)); sT = t[0]; digIn(c, o.above(2), new Task.Pickup(100)); // (as live: the walk is his cover's teardown pickup, a step of his dig-in, and he stands in its hole's cells)
        }
        if (t[0] > 10) c.nextPlanTick = c.tickCount + 20 * 600;
        if (sT > 0 && t[0] > sT && sEnd < 0) {
            for (int k = 1; k < sM.length; k++) if (sM[k].isAlive()) sM[k].setTarget(c);
            var cr = sM[0]; Task cur = c.currentTask;
            if (cur != sLast && t[0] <= sT + 60 && cur instanceof Task.Attack a && a.target().equals(cr.getUUID())) sAtk++; sLast = cur; // (the 11-12 loop: 9 rounds in 0.7 s; later fights with it are fights)
            if (cur instanceof Task.Flee) sFlee++;
            if (cr.isAlive()) { sLastD = c.distanceTo(cr); sMinD = Math.min(sMinD, sLastD); }
            else { sHow = cr.getHealth() > 0 ? "went off" : "killed"; sEnd = t[0]; }
            if (t[0] >= sT + 300) { sHow = "still about"; sEnd = t[0]; } // (15 s: still about and unlit then is no blast; one that lights later in it is judged as any)
        }
        if (sEnd > 0 && t[0] == sEnd) {
            String how = sHow; double lastD = sLastD, minD = sMinD; int fl = sFlee, atk = sAtk;
            for (var m : sM) m.discard(); c.setInvulnerable(false); digIn(c, null);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.setHealth(20); c.attempts.clear(); try { var nw = c.work.getClass().getDeclaredField("noWayOutTick"); nw.setAccessible(true); nw.setInt(c.work, -100000); } catch (ReflectiveOperationException e) { }
            arena(level, o, Blocks.GRASS_BLOCK); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
            check(atk <= 1, "a creeper 2.4 off after him on his walk: the Attack on it queued " + atk + " times in 3 s (walk.blocked vs doAttack's break-off), " + fl + " ticks running");
            check(!"went off".equals(how) || lastD >= 6, String.format("a creeper 2.4 off after him on his walk, 20 HP, armor 0, a stone axe: it went off %.1f off him (in its blast: under 6), %d ticks running, %.1f nearest", lastD, fl, minD));
            pass(stage, t, String.format("one Attack on the creeper, then out of its blast: it %s, %.1f off at the end, %.1f nearest, %d ticks running", how, lastD, minD, fl));
        }
        return true;
    }
    /** Stage 2437 (Day to Day 12-15: 1545 after stages 2430 2431 2427 2414 2418 in one server, 1 of 2 "it went off 4.8 off him". His fight record from them priced the run over the fight, so he broke off at once, still in his cover's cells, and WorkGoal.tick skipped the lit-creeper defuse there ("digging in, in his hole": the cover holds) the 9 ticks he stood in them, and again when its hit spot put him back in them; out at 5 ticks to the bang, too late). His cover's wait on, its walls not there, him in its cells on open ground, its pickup queued after, a creeper with its own AI 2.4 off after him: it lights seeing him, so his cover covers him from nothing; never in its blast (it goes off 6+ off him, or dies by his hand). Invulnerable here: its blast judged by where he was when it went. */
    private static net.minecraft.world.entity.monster.Creeper s7Cr; private static int s7T, s7End, s7Lit, s7First; private static double s7D, s7Min; private static String s7How;
    private static boolean st2437(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s7Cr = null; s7T = -1; s7End = -1; s7Lit = -1; s7First = -1; s7D = -1; s7Min = 99; s7How = null; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (e != s7Cr) e.discard();
        if (t[0] == 10) {
            arena(level, o, Blocks.STONE);
            c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.STONE_AXE)); c.getInventory().items.set(1, new ItemStack(Items.COBBLESTONE, 8)); c.getInventory().selected = 0;
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear(); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f);
            c.setInvulnerable(true); level.setDayTime(6000);
        }
        if (t[0] == 40) { // (his swing charged: the stage's axe went in at 10)
            s7Cr = EntityType.CREEPER.create(level); s7Cr.moveTo(o.getX() + 2.9, o.getY(), o.getZ() + 0.5, 90, 0); s7Cr.setPersistenceRequired(); level.addFreshEntity(s7Cr); s7Cr.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s7Cr);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; s7T = t[0]; digIn(c, o.above(2), new Task.Wait(200, false), new Task.Pickup(100)); // (his cover's wait, its walls not there, him in its cells, its pickup after: as 1545's run with the pickup behind it)
        }
        if (t[0] > 10) c.nextPlanTick = c.tickCount + 20 * 600;
        if (s7T > 0 && t[0] > s7T && s7End < 0) {
            if (s7Cr.isAlive()) { s7D = c.distanceTo(s7Cr); s7Min = Math.min(s7Min, s7D); if (s7Lit < 0 && s7Cr.getSwellDir() > 0) s7Lit = t[0]; if (s7First < 0 && s7Lit > 0 && c.distanceTo(s7Cr) > s7Min + 0.5) s7First = t[0]; }
            else { s7How = s7Cr.getHealth() > 0 ? "went off" : "killed"; s7End = t[0]; }
            if (t[0] >= s7T + 200) { s7How = "still about"; s7End = t[0]; }
        }
        if (s7End > 0 && t[0] == s7End) {
            String how = s7How; double d = s7D, min = s7Min; int lit = s7Lit < 0 ? -1 : s7End - s7Lit, away = s7First < 0 || s7Lit < 0 ? -1 : s7First - s7Lit;
            s7Cr.discard(); c.setInvulnerable(false); digIn(c, null);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.setHealth(20); c.attempts.clear();
            arena(level, o, Blocks.GRASS_BLOCK); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
            check(!"went off".equals(how) || d >= 6, String.format("a creeper lit 2.4 off him in his cover's cells on open ground (his cover's wait on): it went off %.1f off him (in its blast: under 6), %.1f nearest, %d ticks lit, his first step off it %d ticks after it lit", d, min, lit, away));
            pass(stage, t, String.format("a creeper lit by his cover's cells: it %s, %.1f off him, %.1f nearest, his first step off it %d ticks after it lit", how, d, min, away));
        }
        return true;
    }
    /** Stage 1147 (death 02:06 11-09 and the creeper family: 95 blasts on him against 27 creepers killed since 11-05, 14 deaths; 26 of the blasts right after "escape run's end ... the fight with the Creeper is the better way again"): two creepers after him, a stone sword, no armor, 20 HP, his run on. Both count all the way (one dropped from the crowd past 6 was priced as a lone fight and he walked back into both): no Attack on either, and never in a blast (each goes off 6+ off him, or dies by his hand).
     *  Restaged 12-15: its creepers had no AI and its ground was flatBox's 16 across, raised 2 over the world round it: his escape found no run end 6+ further from them, read the run as none (noWayOutTick) and turned to the fight, the same on every build back to 12-08 at least (3 of 3 on main 3c0ff243 and on 256e9df0). Now open ground 49 across, a 2-block ledge down to the west with a 3-deep ditch past it, a slope up to the north and a step up to the south, the creepers with their own AI: on main he ran north-west, got clear, ran again when they came to 5-6, both counted each time, 0 Attacks, never in a blast (8 of 8 runs). Invulnerable here: each blast judged by where he was when it went. */
    private static net.minecraft.world.entity.monster.Creeper[] s6Cr; private static int s6T, s6Flee, s6Atk, s6End; private static double[] s6D = new double[2], s6Min = new double[2]; private static String[] s6How = new String[2]; private static Task s6Last;
    private static boolean st1147(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s6Cr = null; s6T = -1; s6Flee = 0; s6Atk = 0; s6End = -1; s6D = new double[] {-1, -1}; s6Min = new double[] {99, 99}; s6How = new String[2]; s6Last = null; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (s6Cr == null || !java.util.Arrays.asList(s6Cr).contains(e)) e.discard();
        if (t[0] == 10) {
            land(level, o, false);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_SWORD)); c.getInventory().add(new ItemStack(Items.COOKED_MUTTON, 4));
            for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.attempts.clear(); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f);
            c.setInvulnerable(true); level.setDayTime(6000);
            BlockPos[] at = {o.east(9), o.east(8).south(4)}; s6Cr = new net.minecraft.world.entity.monster.Creeper[2]; // (as 1147: 9 and 9 off)
            for (int i = 0; i < 2; i++) { var cr = EntityType.CREEPER.create(level); cr.moveTo(at[i].getX() + 0.5, at[i].getY(), at[i].getZ() + 0.5, 90, 0); cr.setPersistenceRequired(); level.addFreshEntity(cr); cr.setTarget(c); s6Cr[i] = cr; }
        }
        if (t[0] == 12) { c.setYRot(-90f); c.setYHeadRot(-90f); c.yBodyRot = -90f; c.setXRot(0); com.claudemod.entity.life.Perception.lookNow(c); c.tasks.clear(); c.currentTask = null; c.tasks.add(new Task.Flee(600)); s6T = t[0]; } // (seen, both after him, his run on: as 1147)
        if (t[0] > 10) c.nextPlanTick = c.tickCount + 20 * 600;
        if (s6T > 0 && t[0] > s6T && s6End < 0) {
            Task cur = c.currentTask; if (cur != s6Last && cur instanceof Task.Attack a && java.util.Arrays.stream(s6Cr).anyMatch(cr -> cr.getUUID().equals(a.target()))) s6Atk++; s6Last = cur;
            if (cur instanceof Task.Flee) s6Flee++;
            boolean any = false;
            for (int i = 0; i < 2; i++) { var cr = s6Cr[i]; if (s6How[i] != null) continue;
                if (cr.isAlive()) { any = true; cr.setTarget(c); s6D[i] = c.distanceTo(cr); s6Min[i] = Math.min(s6Min[i], s6D[i]); }
                else s6How[i] = cr.getHealth() > 0 ? "went off" : "killed"; }
            if (!any || t[0] >= s6T + 600) s6End = t[0];
        }
        if (s6End > 0 && t[0] == s6End) {
            String r = ""; boolean inBlast = false;
            for (int i = 0; i < 2; i++) { String how = s6How[i] == null ? "still about" : s6How[i]; inBlast |= "went off".equals(how) && s6D[i] < 6; r += String.format("%s creeper %d %s %.1f off him (%.1f nearest)", i == 0 ? "" : ";", i + 1, how, s6D[i], s6Min[i]); }
            int fl = s6Flee, atk = s6Atk, secs = (s6End - s6T) / 20;
            for (var cr : s6Cr) cr.discard(); c.setInvulnerable(false);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); c.setHealth(20); c.attempts.clear(); try { var nw = c.work.getClass().getDeclaredField("noWayOutTick"); nw.setAccessible(true); nw.setInt(c.work, -100000); } catch (ReflectiveOperationException e) { }
            land(level, o, true); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
            check(atk == 0, "two creepers after him on open ground, a stone sword, no armor: " + atk + " Attack(s) on them (one dropped from the crowd, priced as a lone fight):" + r + "; " + fl + " ticks running, " + secs + " s");
            check(!inBlast, "two creepers after him on open ground, a stone sword, no armor: in a blast:" + r + "; " + fl + " ticks running, " + atk + " Attack(s) on them, " + secs + " s");
            pass(stage, t, "two creepers after him on open ground: no fight, never in a blast:" + r + "; " + fl + " ticks running, " + atk + " Attack(s) on them, " + secs + " s");
        }
        return true;
    }
    /** Open ground round o, 49 across: level, a 2-block ledge down to the west (x <= -6) with a 3-deep ditch in it at x -13/-12, a slope up to the north (z <= -6, a block each 2), a step up to the south (z >= 9); flat grass to clear it. */
    private static void land(ServerLevel level, BlockPos o, boolean clear) {
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            int s = clear ? 0 : x <= -6 ? (x == -13 || x == -12 ? -5 : -2) : z <= -6 ? Math.min(4, 1 + (-6 - z) / 2) : z >= 9 ? 1 : 0;
            for (int y = -7; y <= 10; y++) level.setBlock(o.offset(x, y, z), y < s - 1 ? Blocks.STONE.defaultBlockState() : y == s - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
    }
    /** His dig-in as live: its spot and its tasks, queued after what's already on; a null spot clears it. */
    private static void digIn(ClaudeEntity c, BlockPos at, Task... ts) {
        for (Task k : ts) if (k != null) c.tasks.add(k);
        try { var wc = c.work.getClass(); var da = wc.getDeclaredField("digInAt"); da.setAccessible(true); da.set(c.work, at); var dt = wc.getDeclaredField("digInTasks"); dt.setAccessible(true); dt.set(c.work, at == null ? java.util.List.of() : new java.util.ArrayList<Task>(java.util.List.of(ts))); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    /** The 1545 ground: open air over a flat floor, and rock under it for any crater. */
    private static void arena(ServerLevel level, BlockPos o, net.minecraft.world.level.block.Block floor) {
        for (int x = -16; x <= 26; x++) for (int z = -10; z <= 10; z++) { for (int y = 0; y <= 5; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.offset(x, -1, z), floor.defaultBlockState(), 2); for (int y = -4; y <= -2; y++) level.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2); }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }
}
