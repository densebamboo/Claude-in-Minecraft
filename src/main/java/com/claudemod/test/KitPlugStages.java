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
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    /** Stage 2586 (rehearsal 12-17 on 904b9f35, World 21's copy: "0 iron and 3 diamonds on hand (pocket and chests): making craft diamond_pickaxe 1 now" at 10:21:42, 1 s into enter_portal on his run to his piles, 2 blocks from the chest; it came up 207 s on at 565, 7, -251 in a mob cave, "my diamond is in my chest at 385, 69, -252, getting it", 190 back, and the run was given up behind a creeper on that way. His diamond pickaxe lay in the run's second pile all along: the rule read the first pile alone). Here, his run back to his pile queued each time: (1) 3 diamonds on him, his diamond pickaxe in a second pile in the Nether: none made again; (2) the diamonds in his chest 64 off: no piece queued for them; (3) the piece, queued when he was by the chest, comes up 64 off: no walk to the chest, the step over; (4) 2 from his chest, 3 diamonds on him, his run back about to start: the piece goes in front of it (the rule's switch on for that step's start alone). Each check's own line: a red one says which. */
    private static String s2586Q1, s2586Q2, s2586Next, s2586Q4; private static java.util.List<String> s2586Lines; private static int s2586T4 = -1; private static boolean s2586Done3;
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
}
