package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2541-2542 (his box by a blaze spawner with nothing to eat, rehearsal s1-2370 12-16): their own class, ClaudeBodyTest's constant pool is full. */
final class BlazeHoldStages {
    private BlazeHoldStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2069, 2089: return st2069(stage, t, c, h, level, mock);
            case 2039: return st2039(stage, t, c, h, level, mock);
            case 3040, 3041: return st3040(stage, t, c, h, level, mock);
            case 3042: return st3042(stage, t, c, h, level, mock);
            case 3043: return st3043(stage, t, c, h, level, mock);
            case 3048: return st3048(stage, t, c, h, level, mock);
            case 3049: return st3049(stage, t, c, h, level, mock);
            case 3051: return st3051(stage, t, c, h, level, mock);
            case 3054: return st3054(stage, t, c, h, level, mock);
            case 3050: return st3050(stage, t, c, h, level, mock);
            case 3066: return st3066(stage, t, c, h, level, mock);
            case 3067: return st3067(stage, t, c, h, level, mock);
            case 3095: return st3095(stage, t, c, h, level, mock);
            case 3096: return st3096(stage, t, c, h, level, mock);
            case 3068: return st3068(stage, t, c, h, level, mock);
            case 3059: return st3059(stage, t, c, h, level, mock);
            case 3058: return st3058(stage, t, c, h, level, mock);
            case 3105: return st3105(stage, t, c, h, level, mock);
            case 3057: return st3057(stage, t, c, h, level, mock);
            case 3055: return st3055(stage, t, c, h, level, mock);
            case 3056: return st3056(stage, t, c, h, level, mock);
            case 2093: return st2093(stage, t, c, h, level, mock);
            case 2541: return st2541(stage, t, c, h, level, mock);
            case 2542: return st2542(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    private static int s2069T; private static double s2069East; private static String s2069At;
    /**
     * Stages 2069 and 2089 (dragon run, death 08:20:58 12-22): 6 HP, food 17 and nothing to eat, shut in up his 5-high tower on a fortress deck, blazes 13-19 off to the east by their spawner, his walk 29 off to the west behind the hold. Out he came after 6 s, down and 16 blocks east along the deck at them, dead 8 s later.
     * 2069 as it was: the spawner he has seen is 18 off, out of its reach of his box, and a blaze's voice nearer by was down as a second one, "keeps sending them: no end to it". 2089: the spawner itself 14 off, so the hold has no end, and a way out on both sides. In neither does he go at them.
     */
    static boolean st2069(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); boolean near = stage[0] == 2089;
        BlockPos o = new BlockPos(near ? 17600 : 17300, 64, 10400), cage = o.offset(near ? 14 : 18, 3, 0), go = o.offset(-23, 0, -2); int[][] at = {{17, 3, 1}, {14, 3, 0}, {13, 1, -2}, {19, 3, 2}};
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2069T = -1; s2069East = -99; s2069At = ""; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -32; x <= 32; x += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, 0)), 2, o.offset(x, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; var foes = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(50), b -> b.isNoAi());
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (!foes.contains(e)) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-32, -9, -12), o.offset(32, 14, 12))) nl.setBlock(p, (p.getY() == o.getY() - 1 && Math.abs(p.getZ() - o.getZ()) <= 3 ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            for (BlockPos q : new BlockPos[] {o.offset(1, 1, 0), o.offset(4, 1, 0)}) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // (what was left of his last cover)
            for (int x = 5; x <= 7; x++) { for (int y = 0; y <= 1; y++) for (int z = -1; z <= 1; z += 2) nl.setBlock(o.offset(x, y, z), Blocks.NETHERRACK.defaultBlockState(), 2); nl.setBlock(o.offset(x, 2, 0), Blocks.NETHERRACK.defaultBlockState(), 2); } // (a roofed piece of the way east: a few cells less of it in their sight than west, as it was)
            for (int k = 0; k <= 4; k++) nl.setBlock(o.above(k), Blocks.NETHERRACK.defaultBlockState(), 2);
            for (int k = 4; k <= 6; k++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) nl.setBlock(o.above(k).relative(d), Blocks.NETHERRACK.defaultBlockState(), 2);
            nl.setBlock(o.above(7).north(), Blocks.NETHERRACK.defaultBlockState(), 2); nl.setBlock(o.above(7), Blocks.NETHERRACK.defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.COBBLESTONE, 4)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
            for (int[] q : at) { var b = EntityType.BLAZE.create(nl); b.moveTo(o.getX() + q[0] + 0.5, o.getY() + q[1], o.getZ() + q[2] + 0.5, 90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); nl.addFreshEntity(b); }
            c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.lastStep = null; c.pillarBlocks.clear();
            c.teleportTo(nl, cage.getX() - 4.5, o.getY(), cage.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.setNoGravity(false); // (by the spawner first, as he was 20 min before: heard, then seen)
        }
        if (t[0] > 10 && t[0] < 22) { c.tasks.clear(); c.currentTask = null; c.setHealth(20); }
        if (t[0] == 14 || t[0] == 24) for (int i = 0; i < 2; i++) nl.playSound(null, o.getX() + at[i][0] + 0.5, o.getY() + at[i][1], o.getZ() + at[i][2] + 0.5, net.minecraft.sounds.SoundEvents.BLAZE_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 1f, 1f);
        if (t[0] == 16) { com.claudemod.entity.life.Perception.scanSigns(c, nl); check("a mob spawner".equals(com.claudemod.entity.life.Perception.signAt(c, cage)), "setup: the spawner 4 off not seen"); }
        if (t[0] == 22) { c.teleportTo(nl, o.getX() + 0.5, o.getY() + 5, o.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; }
        if (t[0] == 26) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(6);
            c.work.towerCoverForTest(o, 5, new Task.Wait(20 * 600, false)); c.tasks.add(new Task.GoTo(go, 1.5)); s2069T = t[0]; }
        if (s2069T < 0 || t[0] <= s2069T) return true;
        c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); if (t[0] % 10 == 0) for (var b : foes) com.claudemod.entity.life.Perception.noteSeenTest(c, b);
        double east = c.getX() - (o.getX() + 0.5); if (east > s2069East) { s2069East = east; s2069At = c.blockPosition().subtract(o).toShortString() + " after " + (t[0] - s2069T) / 20 + " s"; }
        if (s2069East <= 5 && c.isAlive() && t[0] - s2069T < 20 * 40) return true;
        boolean alive = c.isAlive(), held = c.work.holdingCover(); String end = c.blockPosition().subtract(o).toShortString() + ", doing " + c.currentTask; double most = s2069East; String heard = String.valueOf(com.claudemod.entity.life.Perception.nearestSign(c, o.above(5), 16, "a mob spawner"));
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-32, -9, -12), o.offset(32, 14, 12))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        check(alive, "dead out of his box, most " + Math.round(most) + " east of it at " + s2069At);
        check(most <= 5, "6 HP in his shut box, the blazes and their spawner east, his way west: out of it and " + Math.round(most) + " east towards them (at " + s2069At + ", a spawner within 16 of his box by his book: " + heard + ")");
        if (!near) check(held, "6 HP in his shut box, out of the spawner's reach: out of it (at " + end + ", a spawner within 16 by his book: " + heard + ")");
        pass(stage, t, (held ? "held his box" : "out of it, away from them") + ", at " + end); return true;
    }

    private static int s2039T, s2039Off; private static double s2039X;
    /**
     * Stage 2039 (dragon run 08:20:16-08:20:35 12-22): shot at his work beside the spawner he ran west out of the blazes' sight, and at 3 s, 13 HP, the run's clock was out, "run on" his last word on it: not a line, the next thing in his queue was the block he'd been digging, and he was 5 back towards them and hit again within 2 s. Five seconds on the same, to the cover he'd meant to build there: 13 -> 2 HP.
     * Here: that deck, four blazes and their spawner east, four blocks to dig 9-12 from them in their sight, a run of 3 s just begun. The run over, he isn't walked back to that work.
     */
    static boolean st2039(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(17900, 64, 10400), cage = o.offset(17, 3, 0); int[][] at = {{15, 3, 1}, {14, 3, 0}, {16, 1, -2}, {18, 3, 2}};
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2039T = s2039Off = -1; s2039X = 0; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -48; x <= 32; x += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, 0)), 2, o.offset(x, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; var foes = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(60), b -> b.isNoAi());
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(70))) if (!foes.contains(e)) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-48, -3, -8), o.offset(24, 12, 8))) nl.setBlock(p, (p.getY() == o.getY() - 1 && Math.abs(p.getZ() - o.getZ()) <= 3 ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            for (int x = 4; x <= 7; x++) for (int z = -1; z <= 3; z++) { nl.setBlock(o.offset(-x, -1, z - 2), Blocks.AIR.defaultBlockState(), 2); nl.setBlock(o.offset(-x - 6, -1, z), Blocks.AIR.defaultBlockState(), 2); } // (round two holes in the deck: no run's end in 3 s, as with his old walls in the way)
            for (int x = 2; x <= 5; x++) nl.setBlock(o.offset(x, 1, 1), Blocks.COBBLESTONE.defaultBlockState(), 2); nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 4)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
            for (int[] q : at) { var b = EntityType.BLAZE.create(nl); b.moveTo(o.getX() + q[0] + 0.5, o.getY() + q[1], o.getZ() + q[2] + 0.5, 90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); nl.addFreshEntity(b); }
            c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 90f, 0f); c.fallDistance = 0; c.setNoGravity(false); c.pillarBlocks.clear();
        }
        if (t[0] > 10 && t[0] < 30) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.setHealth(20); }
        if (t[0] >= 20) for (var b : foes) { b.setTarget(c); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.noteSeenTest(c, b); }
        if (t[0] == 30) { c.setHealth(14); c.dropCurrent = true; c.tasks.add(new Task.Flee(60)); for (int x = 2; x <= 5; x++) c.tasks.add(new Task.Break(o.offset(x, 1, 1))); s2039T = t[0]; }
        if (s2039T < 0 || t[0] <= s2039T + 5) return true;
        c.getFoodData().setFoodLevel(17); c.getFoodData().setSaturation(0); if (c.getHealth() < 14) c.setHealth(14);
        if (s2039Off < 0) { if (c.currentTask instanceof Task.Flee && t[0] < s2039T + 20 * 20) return true; s2039Off = t[0]; s2039X = c.getX(); check(o.getX() - s2039X > 8, "setup: his run took him " + Math.round(o.getX() - s2039X) + " blocks only, doing " + c.currentTask); }
        s2039X = Math.min(s2039X, c.getX()); double back = c.getX() - s2039X; int s = (t[0] - s2039Off) / 20; if (back <= 5 && c.isAlive() && s < 15) return true;
        String end = c.blockPosition().subtract(o).toShortString() + ", doing " + c.currentTask + ", then " + c.tasks.peek();
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(70), e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-48, -3, -8), o.offset(24, 12, 8))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        check(back <= 5, "14 HP, his run from four blazes at their spawner over: " + s + " s on he's " + Math.round(back) + " back towards them, at " + end);
        pass(stage, t, "his run over, " + s + " s on no more than " + Math.round(back) + " back towards them, at " + end); return true;
    }

    private static int s3040T, s3040Flee, s3040In; private static float s3040Hp, s3040Lost;
    /**
     * Stages 3040 and 3041 (dragon run, death 09:28:35 12-22): in his pocket beside the spawner, walled in, 17 fireballs on his shield and none on him in 65 s. Then his mind stopped the rods job and said `attack blaze`, and his body knew of no pocket any more: "no cover for this Blaze here", "breaking off the fight: run",
     * 56 s of a run with no way out of his own walls, the shield down, 2 blocked and 12 landed, 20 -> 0. 3040: the fight ordered in there is fought from there. 3041: `blaze_rods` again finds the pocket he stands in (all its walls up, it had no way in and was none).
     */
    static boolean st3040(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); boolean rods = stage[0] == 3041; BlockPos cell = new BlockPos(rods ? 21100 : 20800, 70, 16300), cage = cell.south(); var all = new net.minecraft.world.phys.AABB(cell).inflate(48);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s3040T = -1; s3040Flee = s3040In = 0; s3040Lost = 0; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -32; x <= 32; x += 16) for (int z = -32; z <= 32; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cell.offset(x, 0, z)), 2, cell.offset(x, 0, z));
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] > 4 && t[0] < 40 && t[0] % 4 == 0) for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(cell.offset(-30, -2, -30), cell.offset(30, 10, 30))) nl.setBlock(p, (p.getY() < cell.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2); // (open all round, as the spawner's deck was)
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : com.claudemod.entity.life.FortressFight.pocket(cage, cell).walls()) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.prefs.put("stay_close", "no"); c.pillarBlocks.clear(); c.lastStep = null;
        }
        if (t[0] >= 10 && t[0] < 40) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.teleportTo(nl, cell.getX() + 0.5, cell.getY(), cell.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.setNoGravity(false); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.clearFire(); }
        var blazes = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, all);
        if (t[0] == 40) { for (int[] q : new int[][] {{0, 2, 5}, {1, 3, 7}, {-1, 3, 7}, {2, 4, 9}, {-2, 4, 9}, {-2, 0, 0}, {3, 1, 0}, {-2, 1, -2}}) { var b = EntityType.BLAZE.create(nl); if (blazes.size() >= 5) { b.setNoAi(true); b.setNoGravity(true); } // (three stay by his walls, as they did)
                b.moveTo(cell.getX() + q[0] + 0.5, cell.getY() + q[1], cell.getZ() + q[2] + 0.5, 180, 0); b.setPersistenceRequired(); nl.addFreshEntity(b); b.setTarget(c); blazes.add(b); }
            if (rods) c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "blaze_rod", 7, "near_you")); else c.tasks.add(new Task.Attack(blazes.get(0).getUUID(), 300)); s3040T = t[0]; s3040Hp = 20; }
        if (s3040T < 0) return true;
        for (var b : blazes) if (b.getTarget() != c) b.setTarget(c);
        s3040Lost += Math.max(0, s3040Hp - c.getHealth()); s3040Hp = c.getHealth(); if (c.currentTask instanceof Task.Flee) s3040Flee++; boolean in = c.blockPosition().equals(cell); if (in) s3040In++;
        int n = t[0] - s3040T, s = n / 20; boolean his = c.currentTask instanceof Task.Pocket p && p.cell().equals(cell) || c.tasks.stream().anyMatch(x -> x instanceof Task.Pocket p && p.cell().equals(cell));
        if (s3040Hp > 6 && (rods ? !his && s < 10 : s < 30)) return true;
        String end = "at " + c.blockPosition().subtract(cell).toShortString() + " from his cell, doing " + c.currentTask + ", then " + c.tasks.peek(); int left = (int) blazes.stream().filter(net.minecraft.world.entity.Entity::isAlive).count(); float hp = s3040Hp, lost = s3040Lost; int fled = s3040Flee, inS = s3040In / 20;
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(cell.offset(-30, -2, -30), cell.offset(30, 10, 30))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        if (rods) { check(his, "blaze_rods asked in his own walled pocket by the spawner, eight blazes about: " + s + " s on he isn't at it from there, health " + (int) hp + ", " + end); pass(stage, t, "blaze_rods asked in his own pocket: at it from there after " + String.format("%.1f", n / 20.0) + " s"); return true; }
        check(hp > 6 && fled <= 20, "told to fight a blaze from inside his walled pocket, eight about: " + s + " s on health " + (int) hp + ", " + (int) lost + " HP lost, " + fled / 20 + " s of it \"running\", " + inS + " s in the cell, " + end);
        pass(stage, t, "a fight ordered in his pocket, eight blazes about: " + s + " s, health " + (int) hp + ", " + (int) lost + " HP lost, " + left + " blaze(s) left, " + inS + " s in the cell, " + end); return true;
    }

    private static int s3043Up, s3043Got;
    /**
     * Stage 3043 (stage 1724 red at 09:48:13 12-22): out of his pocket by its side wall for a rod 4 off, back in 9 s later, and his own two blocks were refused him, "the cell is ruled open": the referee took the pocket's dig and the pocket's fill for two systems at odds. The side stood open to the blazes for the rest of it, 20 -> 9.
     */
    static boolean st3043(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos cell = new BlockPos(21400, 70, 16300), cage = cell.south(); var walls = com.claudemod.entity.life.FortressFight.pocket(cage, cell).walls(); var all = new net.minecraft.world.phys.AABB(cell).inflate(40);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s3043Up = s3043Got = -1; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -16; x <= 16; x += 16) for (int z = -16; z <= 16; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cell.offset(x, 0, z)), 2, cell.offset(x, 0, z));
        c.nextPlanTick = c.tickCount + 20 * 600; for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, all)) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(cell.offset(-12, -2, -12), cell.offset(12, 8, 12))) nl.setBlock(p, (p.getY() < cell.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.prefs.put("stay_close", "no"); c.pillarBlocks.clear(); c.lastStep = null;
        }
        if (t[0] >= 10 && t[0] < 40) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.teleportTo(nl, cell.getX() + 0.5, cell.getY(), cell.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.setNoGravity(false); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.clearFire(); }
        if (t[0] == 40) c.tasks.add(new Task.Pocket(cage, cell, 7, 20 * 240));
        if (t[0] <= 40) return true;
        long open = walls.stream().filter(q -> nl.getBlockState(q).getCollisionShape(nl, q).isEmpty()).count(); int rods = c.getInventory().countItem(Items.BLAZE_ROD);
        if (s3043Up < 0) { check(t[0] < 40 + 20 * 30, "setup: not walled in after 30 s: " + open + " open, at " + c.blockPosition().subtract(cell).toShortString() + ", doing " + c.currentTask); if (open > 0) return true; s3043Up = t[0];
            var it = new net.minecraft.world.entity.item.ItemEntity(nl, cell.getX() + 3.5, cell.getY() + 0.1, cell.getZ() + 0.5, new ItemStack(Items.BLAZE_ROD)); it.setDeltaMovement(0, 0, 0); nl.addFreshEntity(it); return true; }
        if (s3043Got < 0) { check(t[0] < s3043Up + 20 * 30, "setup: the rod 3 off his pocket not got in 30 s: " + open + " open, at " + c.blockPosition().subtract(cell).toShortString() + ", doing " + c.currentTask + ", then " + c.tasks.peek()); if (rods == 0) return true; s3043Got = t[0]; return true; }
        boolean shut = open == 0 && c.blockPosition().equals(cell); int n = t[0] - s3043Got; if (!shut && n < 20 * 12) return true;
        String end = open + " of its walls open, at " + c.blockPosition().subtract(cell).toShortString() + " from his cell, doing " + c.currentTask + ", then " + c.tasks.peek();
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(cell.offset(-12, -2, -12), cell.offset(12, 8, 12))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        check(shut, "12 s after he got the rod outside his pocket: " + end); pass(stage, t, "out of his pocket for a rod and walled in again " + String.format("%.1f", n / 20.0) + " s after he got it"); return true;
    }

    /**
     * Stage 3048 (dragon run 10:04:11-10:04:52 12-22): 14 health, 17 food and no meal on him, 18 off the pocket: the rods step sent him into it (it heals him first only with a meal on him), the pocket sent him back, "the step heals him first", 57 times in 4 s of it, and the job was over: "40 goes at the blazes since the last rod: not getting them here". With nothing to heal on he goes in as he is.
     */
    static boolean st3048(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos cell = new BlockPos(21700, 70, 16300), cage = cell.south(), from = cell.north(16); var all = new net.minecraft.world.phys.AABB(cell).inflate(40);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -32; x <= 32; x += 16) for (int z = -32; z <= 32; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cell.offset(x, 0, z)), 2, cell.offset(x, 0, z));
        c.nextPlanTick = c.tickCount + 20 * 600; for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, all)) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(cell.offset(-12, -2, -22), cell.offset(12, 8, 12))) nl.setBlock(p, (p.getY() < cell.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.prefs.put("stay_close", "no"); c.pillarBlocks.clear(); c.lastStep = null;
        }
        if (t[0] >= 10 && t[0] < 40) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.teleportTo(nl, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0f, 0f); c.fallDistance = 0; c.setNoGravity(false); c.setHealth(14); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(0); c.clearFire(); }
        if (t[0] == 40) c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "blaze_rod", 7, "near_you")); c.commandActive = t[0] >= 40; // (called for by his mind, as it was: his own idea of it would be "food first")
        if (t[0] <= 40) return true;
        boolean in = com.claudemod.entity.life.FortressFight.madePocket(c, nl) != null, over = c.skillQueue.isEmpty() && c.tasks.isEmpty() && c.currentTask == null; int s = (t[0] - 40) / 20; if (!in && !over && s < 40) return true;
        String end = s + " s on, at " + c.blockPosition().subtract(cell).toShortString() + " from the cell, health " + (int) c.getHealth() + ", doing " + c.currentTask + ", then " + c.tasks.peek() + ", steps left " + c.skillQueue;
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(cell.offset(-12, -2, -22), cell.offset(12, 8, 12))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        check(in, "at 14 health with nothing to eat, sent for rods 16 off the spawner, he isn't walled in beside it" + (over ? " and the step is over" : "") + ": " + end); pass(stage, t, "nothing to heal on: walled in by the spawner as he is, " + end); return true;
    }


    private static int s3051T, s3051Case, s3051Mark; private static float s3051Hp; private static String s3051Said;
    /**
     * Stage 3051 (dragon run 10:48:00-10:48:17 12-22, death 6): out of his pocket for a blaze rod, a charged blaze came on to him, 0.6 to 1.3 off, and touched him nine times, 20 -> 0. A blaze that near only touches (vanilla's BlazeAttackGoal under 2 blocks) and stays lit all the while, and
     * his body read it as a shot coming on every tick: shield up, his walk stopped, the fight never its turn, not one swing in 17 s. Here he's on an errand when one 5 off, 3 s charged, comes on to him: he's at it within 4 s, three blows in within 10. Then the same with two more lit ones 9 off: fought too, or run from, 8 off it.
     */
    static boolean st3051(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60550, c, h, level, mock);
        if (t[0] == 1) { s3051T = -1; s3051Case = 0; s3051Said = ""; com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -1, -10), o.offset(26, -1, 10))) if (Math.abs(q.getX() - o.getX()) > 16) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); /* (ground beyond both ends of his errand: the blaze drifted off over the edge, 6 off and no way to it, red once in five) */ var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("over there") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(12, 0, 0)) + "\"") : said.contains("back here") ? MindStages.call("a2", "go", "\"to\":\"" + MindStages.xyz(o.offset(-12, 0, 0)) + "\"") : "");
        if (t[0] == 40) { s3051Mark = t[0]; com.claudemod.llm.ChatListener.respond(mock[0], "go over there", false); }
        if (t[0] < 41) return true;
        if (s3051T < 0) { check(t[0] < s3051Mark + 20 * 10, "setup: no job after 10 s: " + MindStages.api.all()); if (!(c.currentTask instanceof Task.GoTo)) return true; int way = s3051Case == 0 ? 1 : -1;
            for (int[] q : s3051Case == 0 ? new int[][] {{5, 0, 0}} : new int[][] {{5, 0, 0}, {9, 3, 4}, {9, 3, -4}}) { var b = EntityType.BLAZE.create(level); b.moveTo(c.getX() + q[0] * way, c.getY() + q[1], c.getZ() + q[2], 0, 0); b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200); b.setHealth(200); b.setNoAi(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b);
                try { var m = net.minecraft.world.entity.monster.Blaze.class.getDeclaredMethod("setCharged", boolean.class); m.setAccessible(true); m.invoke(b, true); } catch (Exception e) { check(false, "setup: a blaze can't be lit: " + e); } }
            s3051T = t[0]; return true; }
        var b = (net.minecraft.world.entity.monster.Blaze) MindStages.foes.get(0); int n = t[0] - s3051T; for (var e : MindStages.foes) { ((net.minecraft.world.entity.Mob) e).setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, (net.minecraft.world.entity.LivingEntity) e); } if (c.getHealth() < 14) c.setHealth(14);
        if (n < 60) return true;
        if (n == 60) { b.setNoAi(false); b.moveTo(c.getX() + 1, c.getY(), c.getZ(), 0, 0); s3051Hp = b.getHealth(); return true; }
        float off = s3051Hp - b.getHealth(); int s = (n - 60) / 20; String end = String.format("%.1f s with it on him%s, %.0f HP off it, %.1f off him, he's lit by it %s, doing %s, shield %s", (n - 60) / 20.0, s3051Case == 0 ? "" : ", two more lit 9 off", off, b.distanceTo(c), b.isOnFire(), c.currentTask, c.isBlocking() ? "up" : "down");
        boolean gone = s3051Case == 1 && b.distanceTo(c) > 8, first = off > 0 || gone, three = off >= 18 || gone; if (three || s >= 10 || !first && s >= 4) {
            for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.clearFire();
            if (!three) { c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); } check(three, "a charged blaze come on to him on his errand, not fought off: " + end);
            s3051Said += (s3051Said.isEmpty() ? "" : "; ") + end; if (s3051Case++ == 0) { s3051T = -1; s3051Mark = t[0]; com.claudemod.llm.ChatListener.respond(mock[0], "now back here", false); return true; }
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.FortressFight.reset(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -1, -10), o.offset(26, -1, 10))) if (Math.abs(q.getX() - o.getX()) > 16) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); MindStages.rules(); MindStages.done(stage, t, c, level, o, s3051Said); }
        return true;
    }

    private static int s3054T, s3054Case, s3054Hits, s3054Shots, s3054All; private static float s3054Hp; private static boolean s3054Was; private static String s3054Said; private static final java.util.List<String> s3054Off = new java.util.ArrayList<>();
    /**
     * Stage 3054 (dragon run 11:21:54 and 11:45:14 12-22, on his way with his things): a piglin 5 off with a crossbow, its arrow in him, his shield in hand and up 4 and 3 ticks when it struck (a block needs 5). A loaded crossbow looses within two seconds, and its bolt is there in 3 ticks from 5 off:
     * the shield has to be up while it's loaded, and out of a fight nothing looked at the crossbow at all. Here he walks past one three times, 5 off, its crossbow loaded; then he's in the air over a gap of three as it gets loaded, and lands on the far side (the shield up there, he fell short).
     */
    static boolean st3054(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60850, c, h, level, mock), me = o.above(6);
        if (t[0] == 1) { s3054T = -1; s3054Case = s3054Hits = s3054Shots = s3054All = 0; s3054Said = ""; s3054Was = false; s3054Off.clear(); }
        if (t[0] == 12) { c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, -1, -1), me.offset(9, -1, 1))) if (q.getX() <= me.getX() || q.getX() >= me.getX() + 4) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2); level.setBlock(me.offset(2, -1, 5), Blocks.NETHERRACK.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "I'm off, back soon", false);
        if (t[0] < 60) return true;
        boolean walk = s3054Case < 3; BlockPos at = walk ? o.offset(0, 0, 5) : me.offset(2, 0, 5);
        if (MindStages.foes.isEmpty()) { var pg = EntityType.PIGLIN.create(level); pg.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 90, 0); pg.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW)); pg.setImmuneToZombification(true); pg.setPersistenceRequired(); pg.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0); pg.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(200); pg.setHealth(200); pg.setNoAi(!walk); level.addFreshEntity(pg); MindStages.foes.add(pg);
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getNavigation().stop(); c.urgentAttacker = null; BlockPos from = walk ? o.offset(-4, 0, 0) : me.west(3); c.teleportTo(level, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, -90f, 0f); c.setHealth(20); c.getFoodData().setFoodLevel(17); s3054T = -1; s3054Was = false; s3054Hp = 20; return true; }
        var pg = (net.minecraft.world.entity.monster.piglin.Piglin) MindStages.foes.get(0); pg.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, c); com.claudemod.entity.life.Perception.noteSeenTest(c, pg); boolean loaded = net.minecraft.world.item.CrossbowItem.isCharged(pg.getMainHandItem());
        String end; if (walk) { if (s3054Was && !loaded) s3054Shots++; s3054Was = loaded;
            if (s3054T < 0) { check(t[0] < 60 + 20 * 60, "setup: its crossbow never loaded"); if (!loaded) return true; s3054T = t[0]; c.tasks.add(new Task.GoTo(o.offset(12, 0, 0), 1)); }
            if (c.getHealth() < s3054Hp - 0.5f) { s3054Hits++; c.setHealth(20); } s3054Hp = c.getHealth(); if (t[0] - s3054T < 20 * 4) return true;
            end = "walk " + (s3054Case + 1) + " past it, 4 s: " + s3054Shots + " shots, " + s3054Hits + " in him, now at " + c.blockPosition().subtract(o).toShortString() + ", doing " + c.currentTask; s3054All += s3054Shots; if (s3054Hits > 0) s3054Off.add(end);
        } else { BlockPos in = c.blockPosition().subtract(me); if (s3054T < 0) { s3054T = t[0]; c.tasks.add(new Task.GoTo(me.east(8), 1)); }
            if (in.getX() >= 1 && in.getX() <= 3 && !c.onGround() && !loaded) { pg.setNoAi(false); pg.getMainHandItem().set(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.of(new ItemStack(Items.ARROW))); s3054Was = true; }
            boolean fell = in.getY() < -1, over = in.getX() >= 4 && c.onGround(); if (!fell && !over && t[0] - s3054T < 20 * 10) return true; check(s3054Was, "setup: never in the air over the gap, at " + in.toShortString() + ", doing " + c.currentTask);
            end = "a jump as it's loaded: " + (over ? "over" : "not over, at " + in.toShortString()); if (!over) s3054Off.add(end); }
        s3054Said += (s3054Said.isEmpty() ? "" : "; ") + end; pg.discard(); MindStages.foes.clear(); s3054Hits = s3054Shots = 0; for (var a : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, new net.minecraft.world.phys.AABB(o).inflate(30))) a.discard();
        if (s3054Case++ < 3) return true;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); for (BlockPos q : BlockPos.betweenClosed(me.offset(-4, -1, -1), me.offset(9, -1, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(s3054All > 1, "setup: it hardly shot: " + s3054Said); check(s3054Off.isEmpty(), "a loaded crossbow 5 off, his shield in hand: " + String.join("; ", s3054Off)); MindStages.rules(); MindStages.done(stage, t, c, level, o, s3054Said); return true;
    }
    private static int s3055T;
    /**
     * Stage 3055 (dragon run 11:33:45 on 12-22, 75 34 31 in the Nether): in his own tunnel through a magma bed, two minutes and more on one cell, walking at the wall beside him. His plain route to the cell four on led through 76 34 30, a solid magma block: the game's path search types a block that burns before it asks whether it's solid, and his price for "burns" made it a cell to step through.
     * The tunnel here is that one, read from the save: a step down, a step up, two on.
     */
    static boolean st3055(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60950, c, h, level, mock), me = o.above(3);
        String[][] rows = {{"######", "######", "######", "######", "####g#", "###ggg"}, {"##mm##", "##mmm#", "##mmm#", "##.mm#", "###mmm", "###mmg"}, {"#m.mm#", "#m.mm#", "#m.mmm", "#m.mmm", "##.mmm", "##.mmm"}, {"#m.mm#", "#m.mmm", "#m.mmm", "#m.mmm", "##.mmm", "##.mmm"}, {"##.m##", "##.mm#", "##.mmm", "##..mm", "##m.mm", "##m.mm"}, {"##.###", "##.###", "##.mm#", "##..m#", "#...mm", "#...mm"}}; // (y 32 to 37, z 27 to 32, x 73 to 78)
        if (t[0] == 1) s3055T = -1;
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, -3, -5), me.offset(4, 5, 3))) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2);
            for (int y = 0; y < 6; y++) for (int z = 0; z < 6; z++) for (int x = 0; x < 6; x++) { char b = rows[y][z].charAt(x); level.setBlock(me.offset(x - 2, y - 2, z - 4), (b == 'm' ? Blocks.MAGMA_BLOCK : b == 'g' ? Blocks.GRAVEL : b == '.' ? Blocks.AIR : Blocks.NETHERRACK).defaultBlockState(), 2); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); }
        if (t[0] < 20) return true;
        if (s3055T < 0) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getNavigation().stop(); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 180f, 0f); c.setHealth(20); s3055T = t[0]; return true; }
        int n = t[0] - s3055T; if (n == 5) c.tasks.add(new Task.GoTo(me.north(4), 0.9)); BlockPos in = c.blockPosition().subtract(me); boolean there = in.getZ() <= -4; if (n < 6 || !there && n < 20 * 8) return true;
        String end = String.format("%.1f s, at %s from where he stood, health %.0f", (n - 5) / 20.0, in.toShortString(), c.getHealth()); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent();
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, -3, -5), me.offset(4, 5, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(there, "four on in his tunnel through magma, a step down and one up: " + end); MindStages.done(stage, t, c, level, o, "through his magma tunnel: " + end); return true;
    }
    private static int s3056In;
    /**
     * Stage 3056 (dragon run 10:47:25-10:48:17 12-22, death 6; G57): walled into his pocket by the spawner, a blaze rod two blocks outside it. He hears "nothing gained for 30 s", his pocket "the wait ... what comes to its window is hit", and not a word of the rod or of when the pocket fetches it. He stopped it and went out for the rod himself among three lit blazes, 20 -> 0.
     * Here: his pocket, a blaze killed at its window, its rod on the floor outside, another blaze hanging three off by its wall, so that he's right not to go out yet. He's told of the rod, and what the pocket does about it.
     */
    static boolean st3056(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61050, c, h, level, mock), cage = o.offset(-5, 0, 0); var pk = com.claudemod.entity.life.FortressFight.pocket(cage, cage.east());
        if (t[0] == 1) { s3056In = -1; com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 12) { level.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : pk.walls()) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", cage); var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("some rods") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(10, 0, 8)) + "\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get us some rods", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (s3056In < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.tasks.clear(); c.dropCurrent = true; c.teleportTo(level, pk.cell().getX() + 0.5, pk.cell().getY(), pk.cell().getZ() + 0.5, 90f, 0f); c.tasks.add(new Task.Pocket(cage, pk.cell(), 7, 20 * 240));
            for (BlockPos q : new BlockPos[] {pk.window(), pk.cell().offset(3, 0, 0)}) { var b = EntityType.BLAZE.create(level); b.moveTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, 0, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); MindStages.foes.add(b); level.addFreshEntity(b); } ((net.minecraft.world.entity.LivingEntity) MindStages.foes.get(0)).setHealth(10); /* (two blows: dead on the first, he never saw it before it died) */ s3056In = t[0]; return true; }
        int n = t[0] - s3056In; var near = MindStages.foes.get(0); BlockPos lie = pk.window().getY() > pk.cell().getY() ? new BlockPos(pk.window().getX(), o.getY(), pk.window().getZ() + 2) : pk.window().offset(0, 0, 2);
        if (near.isAlive()) { check(n < 20 * 15, "setup: the blaze at his window lives, 15 s on, doing " + c.currentTask); s3056Down = -1; return true; }
        if (s3056Down < 0) { s3056Down = t[0]; for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(16))) it.discard(); c.getInventory().clearOrCountMatchingItems(x -> x.is(Items.BLAZE_ROD), -1, c.getInventory()); var rod = new net.minecraft.world.entity.item.ItemEntity(level, lie.getX() + 0.5, lie.getY(), lie.getZ() + 0.5, new ItemStack(Items.BLAZE_ROD)); rod.setDeltaMovement(0, 0, 0); level.addFreshEntity(rod); return true; }
        int s = (t[0] - s3056Down) / 20; String told = all.substring(Math.max(0, all.indexOf("{a1}"))); boolean word = told.contains("blaze rod lies outside it") && told.contains(MindStages.xyz(lie)) && told.contains("by yourself between two volleys"), asked = told.contains("isn't getting on: no new ground"); if (!(word && asked) && s < 45) return true;
        String end = s + " s on, doing " + c.currentTask + ", rods on him " + c.inventory.count(x -> x.is(Items.BLAZE_ROD)) + ": " + told; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
        check(asked, "setup: never the word that nothing's gained: " + end); check(word, "a rod " + Math.round(Math.sqrt(lie.distSqr(pk.cell()))) + " off outside his pocket, and he isn't told of it or what the pocket does about it: " + end); MindStages.rules(); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.FortressFight.reset(c); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        MindStages.done(stage, t, c, level, o, "a rod outside his pocket: he hears of it, and when it's fetched, " + s + " s on"); return true;
    }
    private static int s3056Down;
    private static int s3049T;
    /**
     * Stage 3049 (dragon run 10:06:01-10:06:31 12-22): on the steps of the spawner among four blazes, breaking off the fight: "no run end he can walk to", "straight out on the best heading", "cornered: on another way", over and over for 30 s on one cell, 20 -> 16 and then 5 HP. The walker his run asks steps and doesn't jump; his own route search had the way out by then, two jumps of it. Here he stands on a 3x3 islet, the deck two blocks of air off, three blazes behind him.
     */
    static boolean st3049(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60350, c, h, level, mock), me = o.above(6); // (a miss is 6 down, 3 HP; 24 up his own search turns the jump down, and is right to)
        if (t[0] == 1) { s3049T = -1; com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(me.offset(-1, -1, -1), me.offset(1, -1, 1))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, -1, 4), me.offset(3, -1, 26))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE)}) inv.add(it); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("over there") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(10, 0, 8)) + "\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "go over there", false);
        if (t[0] < 41) return true;
        if (s3049T < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + MindStages.api.all()); if (!(c.currentTask instanceof Task.GoTo)) return true;
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.getNavigation().stop(); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); c.setHealth(19); c.getFoodData().setFoodLevel(20);
            for (int[] q : new int[][] {{0, 1, -4}, {2, 2, -4}, {-2, 2, -4}}) { var b = EntityType.BLAZE.create(level); b.moveTo(me.getX() + q[0] + 0.5, me.getY() + q[1], me.getZ() + q[2] + 0.5, 0, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b); b.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, b); }
            c.tasks.add(new Task.Flee(600)); s3049T = t[0]; return true; }
        int s = (t[0] - s3049T) / 20; BlockPos at = c.blockPosition().subtract(me); boolean over = at.getZ() >= 4 && at.getY() >= -1 && c.onGround(), fell = at.getY() < -3; if (!over && !fell && s < 10) return true;
        String end = s + " s on, at " + at.toShortString() + " from where he stood, health " + (int) c.getHealth() + ", doing " + c.currentTask + ", then " + c.tasks.peek();
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); for (BlockPos q : BlockPos.betweenClosed(me.offset(-3, -1, -1), me.offset(3, -1, 26))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(over, "running from three blazes on an islet, the deck a jump of two off: " + end); MindStages.rules(); com.claudemod.entity.life.FortressFight.reset(c);
        MindStages.done(stage, t, c, level, o, "his run took the jump off the islet: " + end); return true;
    }

    private static int s3042In, s3042Off;
    /**
     * Stage 3042 (the same death, 09:27:04 and 09:27:34): hit after hit in from his pocket, one blaze dead, nothing on him, and his mind heard twice "Job 18 (skill blaze_rods 7 me) isn't getting on: no new ground and nothing gained for 30 s. Right now: pocket"; four seconds after the second it stopped the job. Here a blaze that lasts sits
     * at his window: while his hits land nobody says so. Then none comes for 30 s: he's told that, with where he is and since when.
     */
    static boolean st3042(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60150, c, h, level, mock), cage = o.offset(-5, 0, 0);
        if (t[0] == 1) { s3042In = s3042Off = -1; com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 12) { level.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : com.claudemod.entity.life.FortressFight.pocket(cage, cage.east()).walls()) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", cage); var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("some rods") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(10, 0, 8)) + "\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get us some rods", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        var pk = com.claudemod.entity.life.FortressFight.pocket(cage, cage.east());
        if (s3042In < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true; // (blaze_rods itself is refused out here: his job goes on in the pocket, as it did)
            c.tasks.clear(); c.dropCurrent = true; c.teleportTo(level, pk.cell().getX() + 0.5, pk.cell().getY(), pk.cell().getZ() + 0.5, 90f, 0f); c.tasks.add(new Task.Pocket(cage, pk.cell(), 7, 20 * 240));
            var b = EntityType.BLAZE.create(level); b.moveTo(pk.window().getX() + 0.5, pk.window().getY(), pk.window().getZ() + 0.5, 0, 0); b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); b.setHealth(1000); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); MindStages.foes.add(b); level.addFreshEntity(b); s3042In = t[0]; return true; }
        int s = (t[0] - s3042In) / 20, took = MindStages.foes.isEmpty() ? 0 : (int) (1000 - ((net.minecraft.world.entity.LivingEntity) MindStages.foes.get(0)).getHealth()); String told = all.substring(Math.max(0, all.indexOf("{a1}")));
        check(s3042Off >= 0 || !told.contains("isn't getting on: no new ground"), s + " s in his pocket, " + took + " HP off the blaze at its window by then, and he's told: " + told);
        if (s < 65) return true; if (s3042Off < 0) { check(took > 100, "setup: " + took + " HP off the blaze at his window in 65 s, doing " + c.currentTask); for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); s3042Off = t[0]; }
        boolean quiet = told.contains("isn't getting on: no new ground"); check(quiet || t[0] < s3042Off + 20 * 40, "40 s with nothing at his window and nobody told him"); if (!quiet) return true;
        check(told.contains("in your pocket by the spawner at " + MindStages.xyz(cage)) && told.contains("your last hit from it "), "told of the quiet as: " + told); MindStages.rules(); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.FortressFight.reset(c); c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        MindStages.done(stage, t, c, level, o, "65 s of hits from his pocket and not a word that he isn't getting on; then the quiet, told with where he is and his last hit"); return true;
    }

    private static int s2093T; private static java.util.List<BlockPos> s2093Dug; private static final java.util.Set<BlockPos> s2093Asked = new java.util.HashSet<>(), s2093In = new java.util.HashSet<>();
    /** Stage 2093 (dragon run 08:18:34-08:20:38 12-22): his mind had him dig his own old cover out of the way, and for the two minutes after his body wasn't let put a block there: "not filling 105, 54, 59 with cobblestone: their word opened it", 43 times, his box open on two sides under 7 blazes, 20 -> 2 HP. Here he digs the ring of it round him away at his mind's call, then three blazes on him at 13 HP: every cell of that ring his cover asks for gets its block. */
    static boolean st2093(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59950, c, h, level, mock); if (t[0] == 1) { s2093T = -1; s2093Asked.clear(); s2093In.clear(); }
        if (t[0] == 12) { c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 40)); BlockPos me = c.blockPosition(); s2093Dug = new java.util.ArrayList<>(); for (BlockPos q : BlockPos.betweenClosed(me.offset(-1, 0, -1), me.offset(1, 0, 1))) if (q.getX() != me.getX() || q.getZ() != me.getZ()) s2093Dug.add(q.immutable()); for (BlockPos q : s2093Dug) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("out of your way") ? MindStages.call("a1", "dig", "\"at\":[" + String.join(",", s2093Dug.stream().map(q -> "\"" + MindStages.xyz(q) + "\"").toList()) + "]") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get those blocks out of your way", false);
        if (t[0] < 41) return true;
        if (s2093T < 0) { boolean out = s2093Dug.stream().allMatch(q -> level.getBlockState(q).isAir()); check(out || t[0] < 40 + 20 * 40, "setup: his old cover not dug: " + MindStages.api.all()); if (!out || c.currentTask != null || !c.tasks.isEmpty()) return true;
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); // (back in the middle of it from picking the blocks up)
            for (int[] q : new int[][] {{-7, 3, -4}, {-6, 4, 6}, {8, 3, 5}}) { var b = EntityType.BLAZE.create(level); b.moveTo(c.getX() + q[0], c.getY() + q[1], c.getZ() + q[2], 0, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b); b.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, b); }
            c.setHealth(13); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5, 0f, 0f); c.tasks.add(new Task.Attack(MindStages.foes.get(0).getUUID(), 20 * 60)); s2093T = t[0]; return true; }
        if (c.getHealth() < 13) c.setHealth(13); for (Task x : java.util.stream.Stream.concat(java.util.stream.Stream.ofNullable(c.currentTask), c.tasks.stream()).toList()) if (x instanceof Task.Place p && s2093Dug.contains(p.pos())) s2093Asked.add(p.pos());
        for (BlockPos q : s2093Asked) if (!level.getBlockState(q).isAir()) s2093In.add(q);
        if ((c.currentTask instanceof Task.Flee || Math.hypot(c.getX() - o.getX() - 0.5, c.getZ() - o.getZ() - 0.5) > 3) && (s2093Asked.isEmpty() || s2093In.size() < s2093Asked.size())) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.tasks.add(new Task.Attack(MindStages.foes.get(0).getUUID(), 20 * 60)); } // (off on a run before the block's turn came: back on his spot, the cover's what is asked here)
        int s = (t[0] - s2093T) / 20, open = s2093Asked.size() - s2093In.size(); if (s < 6 || open > 0 && s < 15) return true;
        String where = c.blockPosition().subtract(o).toShortString() + ", doing " + c.currentTask + ", asked for " + s2093Asked.stream().map(q -> q.subtract(o).toShortString()).toList(); check(!s2093Asked.isEmpty(), "setup: his cover asked for none of the cells he dug, at " + where);
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getInventory().clearContent();
        check(open == 0, "three blazes on him at 13 HP where he had just dug his old cover away: " + s + " s on, " + open + " of the " + s2093Asked.size() + " cell(s) of it his new one asks for never got a block, at " + where);
        MindStages.done(stage, t, c, level, o, "all " + s2093Asked.size() + " cell(s) he had dug that his cover asked for went in, at " + where); return true;
    }

    private static int s2541T = -1;
    /** Stage 2541 (rehearsal s1-2370 12-16 19:10:48-19:36:40, World 21's copy on 2370ff02: at 7 HP, food 15 and nothing to eat he walled himself in at 117, 54, 58 on the fortress deck, the blaze spawner at 122, 57, 59 seen 6 off; then "healing out of their sight" for 26 min, "no cover from the blazes within 10" x1181, "the same fight goes on from cover" x117, his portal walk home queued behind it: under 18 food nothing heals, and the spawner's blazes never run out). Here: a fortress deck cut into a mass of netherrack, a blaze spawner 6 east of him, two of its blazes up, him in his 7-block box at its west end at 7 HP, food 15, nothing to eat, his diamond pick and 64 netherrack, his walk to a portal 40 west through the rock queued behind the fight. Within 60 s he has dug off out of the spawner's reach (14+ from it) and is on his way, alive. */
    static boolean st2541(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16800, 64, 9800), cage = o.offset(7, 0, 0), me = o.offset(1, 0, 0), portal = o.offset(-40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2541T = -1; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (BlockPos q : new BlockPos[] {o, portal}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 2, q);
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5) {
            for (int x = -46; x <= 12; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), (y < 0 || y == 6 ? Blocks.NETHER_BRICKS : Blocks.NETHERRACK).defaultBlockState(), 2);
            for (int x = 0; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the deck)
            for (int z = -1; z <= 1; z++) for (int y = 0; y <= 2; y++) nl.setBlock(portal.offset(0, y, z), Blocks.AIR.defaultBlockState(), 2); // (where his walk goes)
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); if (nl.getBlockEntity(cage) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sb) sb.setEntityId(EntityType.BLAZE, nl.getRandom());
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(50), e -> !(e instanceof ServerPlayer))) e.discard();
            var inv = c.getInventory(); inv.clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.SPRUCE_LOG, 56), new ItemStack(Items.TORCH, 31), new ItemStack(Items.COAL, 11), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 33), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET)}) inv.add(it); // (his pack at 19:15, no meal in it)
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (armor 14 and a shield, as the retreat priced him)
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.prefs.put("stay_close", "no");
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0);
        }
        if (t[0] == 8) com.claudemod.entity.life.FortressFight.blazeSpawner(c, nl, 16); // (he saw it, 6 off, before he walled himself in: "Monster Spawner at 122, 57, 59 ... a mob spawner")
        if (t[0] == 10) {
            for (BlockPos q : new BlockPos[] {me.west(), me.west().above(), me.east(), me.east().above(), me.north(), me.north().above(), me.south(), me.south().above(), me.above(2)}) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); // (his box: walls to his head, a roof)
            for (int k = -1; k <= 1; k += 2) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(cage.getX() + 1.5, cage.getY() + 2, cage.getZ() + 0.5 + k * 2, 90, 0); bz.setPersistenceRequired(); nl.addFreshEntity(bz); bz.setTarget(c); }
        }
        if (t[0] == 14) { var b = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(30)).get(0);
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.tasks.clear(); c.skillQueue.clear();
            c.tasks.add(new Task.Attack(b.getUUID(), 20 * 30)); c.tasks.add(new Task.GoTo(portal.immutable(), 2)); // (the fight from his box, his walk to his portal behind it)
            s2541T = t[0]; }
        if (s2541T < 0 || t[0] <= s2541T) return true;
        c.getFoodData().setFoodLevel(Math.min(15, c.getFoodData().getFoodLevel())); c.getFoodData().setSaturation(0); // (no regen: under 18, as it was)
        double off = Math.sqrt(c.blockPosition().distSqr(cage)); boolean dead = !c.isAlive() || c.getHealth() <= 0;
        if (!dead && off < 14 && t[0] - s2541T < 20 * 60) return true;
        String at = c.blockPosition().subtract(o).toShortString(); float hp = c.getHealth(); int secs = (t[0] - s2541T) / 20; var now = c.currentTask;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int x = -46; x <= 12; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
        check(!dead, "dead in his box by the spawner (" + secs + " s)");
        check(off >= 14, "boxed by a blaze spawner at 7 HP, food 15, nothing to eat: still " + Math.round(off) + " off it after " + secs + " s (at " + at + " o-relative, health " + hp + ", doing " + now + ")");
        pass(stage, t, "dug off to " + Math.round(off) + " from the spawner in " + secs + " s, health " + hp);
        return true;
    }

    private static int s2542T = -1; private static double s2542Near; private static int s2542Out;
    /** Stage 2542 (the same box as 2541, as he knew the spawner live: seen as "a mob spawner" by his senses (Perception.scanSigns, "saw Monster Spawner at 122, 57, 59 from 114, 55, 58"), never put on his map of blaze spawners; his way on runs east past it). The hold heals nothing and never ends, and no tunnel of his ends in the spawner's reach: within 60 s he is out of his box and 14 off the spawner, never within 4 of it on the way, alive. */
    static boolean st2542(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(17000, 64, 10000), cage = o.offset(7, 0, 0), me = o.offset(1, 0, 0), portal = o.offset(40, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2542T = -1; s2542Near = 99; s2542Out = -1; com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (BlockPos q : new BlockPos[] {o, portal}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 2, q);
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 5) {
            for (int x = -24; x <= 46; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), (y < 0 || y == 6 ? Blocks.NETHER_BRICKS : Blocks.NETHERRACK).defaultBlockState(), 2);
            for (int x = 0; x <= 10; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the deck)
            for (int z = -1; z <= 1; z++) for (int y = 0; y <= 2; y++) nl.setBlock(portal.offset(0, y, z), Blocks.AIR.defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); if (nl.getBlockEntity(cage) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sb) sb.setEntityId(EntityType.BLAZE, nl.getRandom());
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(60), e -> !(e instanceof ServerPlayer))) e.discard();
            var inv = c.getInventory(); inv.clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.NETHERRACK, 64), new ItemStack(Items.COBBLESTONE, 5), new ItemStack(Items.SPRUCE_LOG, 56), new ItemStack(Items.TORCH, 31), new ItemStack(Items.COAL, 11), new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 33), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.teleportTo(nl, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.prefs.put("stay_close", "no");
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0);
        }
        if (t[0] == 8) com.claudemod.entity.life.Perception.scanSigns(c, nl); // (seen by his senses, as live: on no map of blaze spawners)
        if (t[0] == 10) {
            for (BlockPos q : new BlockPos[] {me.west(), me.west().above(), me.east(), me.east().above(), me.north(), me.north().above(), me.south(), me.south().above(), me.above(2)}) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            for (int k = -1; k <= 1; k += 2) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(cage.getX() + 1.5, cage.getY() + 2, cage.getZ() + 0.5 + k * 2, 90, 0); bz.setPersistenceRequired(); nl.addFreshEntity(bz); bz.setTarget(c); }
        }
        if (t[0] == 14) { var b = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(o).inflate(30)).get(0);
            c.setHealth(7); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); c.tasks.clear(); c.skillQueue.clear();
            c.tasks.add(new Task.Attack(b.getUUID(), 20 * 30)); c.tasks.add(new Task.GoTo(portal.immutable(), 2));
            s2542T = t[0]; }
        if (s2542T < 0 || t[0] <= s2542T) return true;
        c.getFoodData().setFoodLevel(Math.min(15, c.getFoodData().getFoodLevel())); c.getFoodData().setSaturation(0);
        double off = Math.sqrt(c.blockPosition().distSqr(cage)); s2542Near = Math.min(s2542Near, off); if (s2542Out < 0 && Math.sqrt(c.blockPosition().distSqr(me)) >= 3) s2542Out = t[0] - s2542T;
        boolean dead = !c.isAlive() || c.getHealth() <= 0;
        if (!dead && s2542Near > 4 && off < 14 && t[0] - s2542T < 20 * 60) return true; // (his way out of the box: done once he is 14 off it; the walk on from there is his route's, not the cover's)
        String at = c.blockPosition().subtract(o).toShortString(); float hp = c.getHealth(); int secs = (t[0] - s2542T) / 20; var now = c.currentTask;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(70), e -> !(e instanceof ServerPlayer))) e.discard();
        for (int x = -24; x <= 46; x++) for (int z = -6; z <= 6; z++) for (int y = -2; y <= 6; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        BlockPos back = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, back.getX() + 0.5, back.getY(), back.getZ() + 0.5, 0f, 0f);
        check(!dead, "dead in his box by the spawner (" + secs + " s)");
        check(s2542Near > 4, "the spawner known by his senses, his way on past it: within " + Math.round(s2542Near) + " of it (at " + at + " o-relative after " + secs + " s, health " + hp + ", doing " + now + ")");
        check(off >= 14, "boxed by a spawner he saw, nothing to eat: still " + Math.round(off) + " off it after " + secs + " s (doing " + now + ")");
        check(s2542Out >= 0, "boxed by a spawner he saw, nothing to eat: never out of his box in " + secs + " s (doing " + now + ")");
        pass(stage, t, "out of his box at " + s2542Out / 20 + " s, never nearer the spawner than " + Math.round(s2542Near) + ", health " + hp);
        return true;
    }

    private static boolean s3057Hit; private static int s3057T, s3057Hid, s3057At, s3057Case, s3057Mark; private static double s3057Far, s3057Back; private static String s3057Said;
    /**
     * Stage 3057 (dragon run 11:46:50-11:48:29 12-22, G60): at 12 health his mind said stop, then `go 90 56 50`, "get out of blaze range and heal". His body boxed him in, healed him to 16, dug off and ran, out of every blaze's sight and 10 from where he was told to go, and there it turned round: "the fight
     * is the better way again", 100 to 116, in among five of them at 16 health with nothing to eat, his walk waiting behind it. Here he's on such a walk with four blazes behind him and a wall ahead that hides him from them, 9 off and then 17 off (a run first, as it was): he gets there at a walker's pace, and takes up no fight once he's out of their sight. One fireball gets him each time: as he comes round the near wall, and in the open before the far one.
     */
    static boolean st3057(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61150, c, h, level, mock), to = o.offset(s3057Case == 0 ? 24 : 34, 0, -4); int wall = s3057Case == 0 ? 9 : 17;
        if (t[0] == 1) { s3057T = s3057Hid = -1; s3057At = s3057Case = 0; s3057Far = -99; s3057Back = 0; s3057Said = ""; s3057Mark = 40; com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] == 12) for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(38, -1, 8))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
        if (t[0] == s3057Mark - 28) { for (BlockPos q : BlockPos.betweenClosed(o.offset(wall, 0, -8), o.offset(wall, 7, 4))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
            var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); if (s3057Case == 0) inv.add(new ItemStack(Items.COBBLESTONE, 14)); c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("get away") || said.contains("once more") ? MindStages.call(s3057Case == 0 ? "a1" : "a2", "go", "\"to\":\"" + MindStages.xyz(o.offset(s3057Case == 0 ? 24 : 34, 0, -4)) + "\",\"why\":\"get out of blaze range and heal\"") : "");
        if (t[0] == s3057Mark) com.claudemod.llm.ChatListener.respond(mock[0], s3057Case == 0 ? "get away from there" : "and once more", false);
        if (t[0] <= s3057Mark) return true; String all = MindStages.api.all();
        if (s3057T < 0) { check(t[0] < s3057Mark + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            for (int[] q : new int[][] {{-8, 2, 0}, {-10, 3, 4}, {-10, 1, -4}, {-12, 2, 2}}) { var b = EntityType.BLAZE.create(level); b.moveTo(o.getX() + 0.5 + q[0], o.getY() + q[1], o.getZ() + 0.5 + q[2], -90, 0); b.setPersistenceRequired(); b.setTarget(c); level.addFreshEntity(b); MindStages.foes.add(b); }
            c.setHealth(16); c.getFoodData().setFoodLevel(17); s3057Hit = false; s3057T = t[0]; return true; }
        boolean seen = false; for (var e : MindStages.foes) if (e instanceof net.minecraft.world.entity.monster.Blaze b && b.isAlive()) { b.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, b); if (com.claudemod.entity.life.FortressFight.sees(level, b, BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()))) seen = true; }
        int n = t[0] - s3057T; double x = c.getX() - o.getX(); if (c.getHealth() < 12) c.setHealth(12);
        if (s3057Case == 1 && x > 14 && c.inventory.count(q -> q.is(Items.COBBLESTONE)) == 0) c.getInventory().add(new ItemStack(Items.COBBLESTONE, 14)); // (no cover to build where the run began, one where it ended: as it was)
        if (!s3057Hit && x > (s3057Case == 0 ? wall + 1 : 3)) { s3057Hit = true; var b = (net.minecraft.world.entity.monster.Blaze) MindStages.foes.get(0); c.hurt(level.damageSources().fireball(new net.minecraft.world.entity.projectile.SmallFireball(level, b, new net.minecraft.world.phys.Vec3(1, 0, 0)), b), 5); }
        if (x > wall && !seen && s3057Hid < 0) s3057Hid = n; if (s3057Hid >= 0) { s3057Far = Math.max(s3057Far, x); s3057Back = Math.max(s3057Back, s3057Far - x); if (c.currentTask instanceof Task.Attack || c.tasks.stream().anyMatch(q -> q instanceof Task.Attack)) s3057At++; }
        boolean there = c.blockPosition().distSqr(to) <= 4; if (!there && n < 20 * 45) return true;
        String end = String.format("the wall " + wall + " off: %s after %.1f s, out of their sight at %.1f s, %.1f back toward them after that, %.2f s of it with a fight in hand or queued, health %.0f, doing %s", there ? "there" : "not there", n / 20.0, s3057Hid / 20.0, s3057Back, s3057At / 20.0, c.getHealth(), c.currentTask);
        for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.clearFire(); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.FortressFight.reset(c); for (BlockPos q : BlockPos.betweenClosed(o.offset(wall, 0, -8), o.offset(wall, 7, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        s3057Said += (s3057Said.isEmpty() ? "" : "; ") + end; if (!there || n > 20 * 18 || s3057At > 0) s3057Said = "BAD " + s3057Said;
        if (s3057Case++ == 0) { c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); s3057T = s3057Hid = -1; s3057At = 0; s3057Far = -99; s3057Back = 0; s3057Mark = t[0] + 60; return true; }
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -8), o.offset(38, 9, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        s3057Case = 0; check(!s3057Said.startsWith("BAD"), "his walk away from the blazes: " + s3057Said); MindStages.rules(); MindStages.done(stage, t, c, level, o, s3057Said); return true;
    }

    private static int s3058T;
    /**
     * Stage 3058 (dragon run 11:47:15-11:47:48 12-22, G63): walled in by the spawner at 16 health, food 17 and nothing to eat, so the hold healed nothing, and his `go` away from there waiting behind the fight. At 11:47:18 every tunnel out ended by a blaze; they moved on, and he asked again at 11:47:48, his 30 s clock, and was off at once.
     * Here: shut in in rock under a spawner, a blaze over each side of him; five seconds on one of them goes over to the other side and the way east is clear. He's on it within ten seconds.
     */
    static boolean st3058(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61250, c, h, level, mock), to = o.offset(20, 0, 0);
        if (t[0] == 1) { s3058T = -1; com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("get away") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get away from there", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (s3058T < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            for (int k = -22; k <= 22; k++) for (int w = -2; w <= 2; w++) for (int y = -6; y <= 4; y++) for (BlockPos q : new BlockPos[] {o.offset(k, y, w), o.offset(w, y, k)}) level.setBlock(q, Blocks.NETHERRACK.defaultBlockState(), 2);
            for (BlockPos q : new BlockPos[] {o, o.above(), to, to.above()}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(o.above(8), Blocks.SPAWNER.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", o.above(8));
            for (int k = -1; k <= 1; k += 2) { var b = EntityType.BLAZE.create(level); b.moveTo(o.getX() + 0.5 + 8 * k, o.getY() + 2, o.getZ() + 0.5 + 8 * k, 0, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b); com.claudemod.entity.life.Perception.noteSeenTest(c, b); }
            var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); inv.add(new ItemStack(Items.STONE_PICKAXE)); inv.add(new ItemStack(Items.COBBLESTONE, 14)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.fallDistance = 0; c.setHealth(16); c.getFoodData().setFoodLevel(16); c.getFoodData().setSaturation(5);
            c.tasks.addFirst(c.currentTask); c.tasks.addFirst(new Task.Attack(MindStages.foes.get(0).getUUID(), 20 * 60)); c.dropCurrent = true; s3058T = t[0]; return true; }
        int n = t[0] - s3058T; for (var e : MindStages.foes) com.claudemod.entity.life.Perception.noteSeenTest(c, (net.minecraft.world.entity.LivingEntity) e);
        if (n == 100) { check(c.blockPosition().equals(o) && c.currentTask instanceof Task.Attack, "setup: out before a way was clear, at " + c.blockPosition().subtract(o).toShortString() + ", doing " + c.currentTask); MindStages.foes.get(1).moveTo(o.getX() - 7.5, o.getY() + 2, o.getZ() + 8.5, 0, 0); }
        boolean off = n > 100 && (c.currentTask instanceof Task.Bore || c.blockPosition().distSqr(o) >= 4); if (!off && n < 20 * 45) return true;
        String end = String.format("the way east clear, %s %.1f s after that, at %s, health %.0f, doing %s", off ? "off" : "not off", (n - 100) / 20.0, c.blockPosition().subtract(o).toShortString(), c.getHealth(), c.currentTask);
        for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); level.setBlock(o.above(8), Blocks.AIR.defaultBlockState(), 2);
        for (int k = -22; k <= 22; k++) for (int w = -2; w <= 2; w++) for (int y = -6; y <= 4; y++) for (BlockPos q : new BlockPos[] {o.offset(k, y, w), o.offset(w, y, k)}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(off && n - 100 <= 200, "healed in his box, nothing to eat, his walk waiting: " + end); MindStages.rules(); MindStages.done(stage, t, c, level, o, end); return true;
    }

    /**
     * Stage 3059 (dragon run 11:45:31 12-22): at 10:47:57 he shut the window of his pocket by the spawner "to go", and stood a block in its cell a second later. Back an hour on: "no pocket at the spawner at 122, 57, 59: no cell beside the cage with room to stand and the cell over it open", and he fought five blazes in the open, 20 -> 10, back out with 1 rod.
     * Here: that window and that cell as he left them, three other sides of the cage free, him 6 off with the rods to get. Within 30 s he stands in a pocket beside the cage, its window open.
     */
    static boolean st3059(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos old = new BlockPos(21400, 70, 16300), cage = old.south(); var all = new net.minecraft.world.phys.AABB(old).inflate(48);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) for (int x = -32; x <= 32; x += 16) for (int z = -32; z <= 32; z += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(old.offset(x, 0, z)), 2, old.offset(x, 0, z));
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] > 4 && t[0] < 40 && t[0] % 4 == 0) for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        if (t[0] == 10) {
            for (BlockPos p : BlockPos.betweenClosed(old.offset(-30, -2, -30), old.offset(30, 10, 30))) nl.setBlock(p, (p.getY() < old.getY() ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2);
            nl.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : com.claudemod.entity.life.FortressFight.pocket(cage, old).walls()) nl.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2);
            for (BlockPos q : new BlockPos[] {cage.above(), old}) nl.setBlock(q, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage);
            var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it);
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.prefs.put("stay_close", "no"); c.pillarBlocks.clear(); c.lastStep = null;
        }
        if (t[0] >= 10 && t[0] < 40) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.teleportTo(nl, cage.getX() + 0.5, cage.getY(), cage.getZ() + 6.5, 180f, 0f); c.fallDistance = 0; c.setNoGravity(false); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.clearFire(); }
        if (t[0] == 40) c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("blaze_rods", "blaze_rod", 7, "near_you"));
        if (t[0] < 41) return true;
        int n = t[0] - 40; BlockPos at = c.blockPosition(); boolean in = at.distManhattan(cage) == 1 && at.getY() == cage.getY() && com.claudemod.entity.life.FortressFight.madePocket(c, nl) != null && nl.getBlockState(cage.above()).isAir(); if (!in && n < 20 * 30) return true;
        String end = "at " + at.subtract(cage).toShortString() + " from the cage, the window " + (nl.getBlockState(cage.above()).isAir() ? "open" : "shut") + ", health " + (int) c.getHealth() + ", doing " + c.currentTask;
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos p : BlockPos.betweenClosed(old.offset(-30, -2, -30), old.offset(30, 10, 30))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20); ClaudeBodyTest.nsHome(c, h, level);
        check(in, "back at the spawner whose window he shut himself last time: 30 s on no pocket with its window open, " + end); pass(stage, t, "his old window shut at the spawner: in a pocket there, its window open, after " + String.format("%.1f", n / 20.0) + " s"); return true;
    }

    private static int s3066T, s3066Open;
    /**
     * Stage 3066 (stage 3036 red at 12:40:51 12-22): the blaze dead at his window dropped its rod there, 1.5 off, his to have the moment it can be picked up at all. He was told that it "lies outside it", and dug at his own wall to go out for it.
     * Here: in his pocket, a rod in the window. It's on him two seconds later, his walls never touched, and not a word of a rod outside.
     */
    static boolean st3066(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61350, c, h, level, mock), cage = o.offset(-5, 0, 0); var pk = com.claudemod.entity.life.FortressFight.pocket(cage, cage.east());
        if (t[0] == 1) { s3066T = -1; s3066Open = 0; com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); }
        if (t[0] == 12) { level.setBlock(cage, Blocks.SPAWNER.defaultBlockState(), 2); for (BlockPos q : pk.walls()) level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.Atlas.note(c, level, "blaze_spawner", cage); var inv = c.getInventory(); inv.clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 64)}) inv.add(it); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("some rods") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(10, 0, 8)) + "\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get us some rods", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (s3066T < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            c.tasks.clear(); c.dropCurrent = true; c.teleportTo(level, pk.cell().getX() + 0.5, pk.cell().getY(), pk.cell().getZ() + 0.5, 90f, 0f); c.tasks.add(new Task.Pocket(cage, pk.cell(), 7, 20 * 240)); s3066T = t[0]; return true; }
        int n = t[0] - s3066T; if (n == 40) { var rod = new net.minecraft.world.entity.item.ItemEntity(level, pk.window().getX() + 0.5, pk.window().getY(), pk.window().getZ() + 0.5, new ItemStack(Items.BLAZE_ROD)); rod.setDeltaMovement(0, 0, 0); rod.setPickUpDelay(10); level.addFreshEntity(rod); }
        for (BlockPos q : pk.walls()) if (level.getBlockState(q).isAir()) s3066Open++;
        if (n < 40 + 20 * 5) return true;
        int got = c.inventory.count(x -> x.is(Items.BLAZE_ROD)); boolean word = all.contains("outside it"); String end = "5 s on " + got + " rod(s) on him, his walls open for " + s3066Open + " tick(s), " + (word ? "told of a rod outside" : "no word of one outside") + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        check(got == 1 && s3066Open == 0 && !word, "a rod in the window of his pocket, in his reach: " + end); MindStages.rules(); MindStages.done(stage, t, c, level, o, "a rod in his pocket's window: " + end); return true;
    }

    private static int s3050T, s3050On;
    /**
     * Stage 3050 (dragon run 10:39:21-10:41:29 12-22): he called `eat`, `take` and `look at me` together with blazes about; the salmon was down in 7 s, his body went on fighting them of its own accord inside that job, and for 127 s, 20 -> 10 health, none of
     * the three came back: nothing told him, his mind could decide nothing. A fight of his body's own is a reflex like the walls and the run, and those he hears of. First a husk with 4 health on him: dead in a second or two, no word of it. Then he eats and looks
     * with a blaze hovering out of his reach that keeps hitting him: within 10 s of that fight he knows of it and his calls are back.
     */
    static boolean st3050(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 60450, c, h, level, mock);
        if (t[0] == 1) { s3050T = -1; s3050On = 0; com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] == 12) { var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("a bite") ? MindStages.call("a1", "skill", "\"name\":\"eat\",\"for\":\"me\"") + "," + MindStages.call("a2", "look", "\"at\":\"me\"") : "");
        if (t[0] == 25) { var z = EntityType.HUSK.create(level); z.moveTo(o.getX() + 2.5, o.getY(), o.getZ() + 0.5, 90, 0); z.setHealth(4); z.setPersistenceRequired(); level.addFreshEntity(z); MindStages.foes.add(z); com.claudemod.entity.life.Perception.noteSeenTest(c, z); c.hurt(level.damageSources().mobAttack(z), 1); }
        if (t[0] < 160) return true; String all = MindStages.api.all();
        if (t[0] == 160) { check(!MindStages.foes.get(0).isAlive(), "setup: the husk with 4 health still up after 7 s, doing " + c.currentTask); check(!all.contains("A reflex has"), "a husk dead in a blow or two is no news: " + all); MindStages.foes.clear();
            c.getFoodData().setFoodLevel(10); c.getFoodData().setSaturation(0); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 1)); com.claudemod.llm.ChatListener.respond(mock[0], "have a bite and look at yourself", false); return true; }
        if (s3050T < 0) { check(t[0] < 160 + 20 * 10, "setup: no job after 10 s: " + all); if (c.jobs.isEmpty()) return true;
            var b = EntityType.BLAZE.create(level); b.moveTo(o.getX() + 9.5, o.getY(), o.getZ() + 0.5, 90, 0); b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); b.setHealth(1000); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b); com.claudemod.entity.life.Perception.noteSeenTest(c, b); s3050T = t[0]; }
        var b = (net.minecraft.world.entity.LivingEntity) MindStages.foes.get(0); int n = t[0] - s3050T; if (n % 40 == 0) { c.setHealth(20); c.invulnerableTime = 0; c.hurt(level.damageSources().mobAttack(b), 1); }
        if (c.currentTask instanceof Task.Attack a && a.target().equals(b.getUUID())) s3050On++;
        String told = all.substring(all.indexOf("have a bite")); boolean back = told.contains("{a2"), knows = told.contains("A reflex has your body: it's fighting a blaze "); if ((!back || !knows) && n < 20 * 15) return true;
        String end = String.format("%.1f s on, %.1f s of them at the blaze, food %d, doing %s", n / 20.0, s3050On / 20.0, c.getFoodData().getFoodLevel(), c.currentTask);
        MindStages.foes.forEach(net.minecraft.world.entity.Entity::discard); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(s3050On > (back && knows ? 60 : 200), "setup: hardly at the blaze: " + end); check(back && knows, "his body at a blaze of its own accord, his `look` " + (back ? "answered" : "still open") + (knows ? "" : ", not a word that it fights") + ": " + end + "; told: " + told);
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "his body's own fight told as it went on, his calls back: " + end); return true;
    }

    private static int s3067T, s3067Most, s3067Box, s3067Hits, s3067Done; private static String s3067At;
    /**
     * Stage 3067 (G54, stage 1714 at 12:49:52 and 12:56:59 12-22): walling himself in from the blazes, he put the fight on his queue again each tick he took to the middle of his block, and with each hit a second and third box, with its fight, over the first. The first let go, the copies began it again for minutes: no hit, no rod.
     * Here: three blazes up, 16 health and burning, off the middle of his cell, and hit twice while the walls go up. Never two fights with the same blaze on his queue, never a wall queued twice, and he's walled in within 5 s (11.4 s: each hit took him off the half-built box on a run through their fire, to a new one).
     */
    static boolean st3067(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(13420, 70, 8240); var all = new net.minecraft.world.phys.AABB(o).inflate(40);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s3067T = -1; s3067Most = s3067Box = s3067Hits = 0; s3067Done = -1; s3067At = ""; com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear();
        if (t[0] == 5) {
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -2, -14), o.offset(14, 12, 14))) { int x = Math.abs(p.getX() - o.getX()), y = p.getY() - o.getY(), z = Math.abs(p.getZ() - o.getZ()); nl.setBlock(p, (y < 0 || y == 12 || x == 14 || z == 14 ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2); }
            ClaudeBodyTest.nsKit(c); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 46)); c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 0.05, o.getY(), o.getZ() + 0.95, 90f, 0f); c.fallDistance = 0;
        }
        if (t[0] == 15) for (int k = -1; k <= 1; k++) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(o.getX() - 8.5, o.getY() + 4, o.getZ() + 0.5 + k * 3, 270, 0); bz.setNoAi(true); bz.setPersistenceRequired(); nl.addFreshEntity(bz); }
        var bs = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, all);
        if (t[0] == 20) { c.setHealth(16); c.setRemainingFireTicks(100); c.tasks.clear(); c.tasks.add(new Task.Attack(bs.get(0).getUUID(), 20 * 30)); s3067T = t[0]; }
        if (s3067T < 0) return true;
        int n = t[0] - s3067T; BlockPos f = c.blockPosition(); int walls = 0; for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int y = 0; y < 2; y++) if (!nl.getBlockState(f.relative(d).above(y)).isAir()) walls++;
        boolean shut = walls == 8 && !nl.getBlockState(f.above(2)).isAir(); if (shut && s3067Done < 0) s3067Done = n;
        if (s3067Hits < 2 && walls >= 2 + 3 * s3067Hits) { s3067Hits++; c.invulnerableTime = 0; var b = bs.get(0); c.hurt(nl.damageSources().fireball(new net.minecraft.world.entity.projectile.SmallFireball(nl, b, new net.minecraft.world.phys.Vec3(1, 0, 0)), b), 2); }
        int most = c.tasks.stream().filter(x -> x instanceof Task.Attack).collect(java.util.stream.Collectors.groupingBy(x -> ((Task.Attack) x).target(), java.util.stream.Collectors.counting())).values().stream().mapToInt(Long::intValue).max().orElse(0), box = c.tasks.stream().filter(x -> x instanceof Task.Place).collect(java.util.stream.Collectors.groupingBy(x -> ((Task.Place) x).pos(), java.util.stream.Collectors.counting())).values().stream().mapToInt(Long::intValue).max().orElse(0);
        if (most > s3067Most || box > s3067Box) s3067At += " " + n + ":" + most + "/" + box; s3067Most = Math.max(s3067Most, most); s3067Box = Math.max(s3067Box, box);
        if (n < 20 * 15 && (s3067Done < 0 || n < s3067Done + 20)) return true;
        String end = (s3067Done < 0 ? "not walled in in 15 s" : "walled in after " + String.format("%.1f", s3067Done / 20.0) + " s") + ", hit " + s3067Hits + " time(s) in it, the same fight " + s3067Most + " time(s) on his queue, the same wall " + s3067Box + " (tick:fights/walls" + s3067At + "), health " + (int) c.getHealth();
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; c.clearFire(); com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer) && e != c)) e.discard(); for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -2, -14), o.offset(14, 12, 14))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.nsHome(c, h, level); check(s3067Done >= 0 && s3067Done <= 20 * 5 && s3067Hits > 0 && s3067Most <= 1 && s3067Box <= 1, "walling in under fire: " + end); pass(stage, t, "walling in under fire: " + end); return true;
    }

    private static int s3068T;
    /**
     * Stage 3068 (G54, stage 1714 at 12:49:54 12-22): a blaze 16 below, out of his sight and not after him, was let go 33 times in 4 min: the fight in hand ended, the next one with the same blaze began behind it, and his walk to the pocket waited under them.
     * Here: such a blaze, its fight on his queue four times, a walk behind them. Let go once, and he walks.
     */
    static boolean st3068(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(13420, 80, 8340); var all = new net.minecraft.world.phys.AABB(o).inflate(40);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s3068T = -1; com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] % 10 == 0 || t[0] < 10) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        c.nextPlanTick = c.tickCount + 20 * 600; c.skillQueue.clear();
        if (t[0] == 5) { for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -18, -14), o.offset(14, 6, 14))) { int y = p.getY() - o.getY(); nl.setBlock(p, (y == -1 || y == -18 ? Blocks.NETHER_BRICKS : Blocks.AIR).defaultBlockState(), 2); }
            ClaudeBodyTest.nsKit(c); c.prefs.put("stay_close", "no"); c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 90f, 0f); c.fallDistance = 0; }
        if (t[0] == 15) { var bz = EntityType.BLAZE.create(nl); bz.moveTo(o.getX() - 8.5, o.getY() - 16, o.getZ() + 0.5, 270, 0); bz.setNoAi(true); bz.setPersistenceRequired(); nl.addFreshEntity(bz); }
        if (t[0] == 20) { var b = nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, all).get(0).getUUID(); c.setHealth(20); c.tasks.clear(); for (int k = 0; k < 4; k++) c.tasks.addLast(new Task.Attack(b, 20 * 14 + k)); c.tasks.addLast(new Task.GoTo(o.offset(9, 0, 0), 1)); s3068T = t[0]; }
        if (s3068T < 0) return true;
        int n = t[0] - s3068T; boolean there = c.blockPosition().distManhattan(o.offset(9, 0, 0)) <= 2; if (!there && n < 20 * 30) return true;
        String end = (there ? "at the walk's end after " : "not there after ") + String.format("%.1f", n / 20.0) + " s, doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.urgentAttacker = null; com.claudemod.entity.life.Gate.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, all, e -> !(e instanceof ServerPlayer) && e != c)) e.discard(); for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, -18, -14), o.offset(14, 6, 14))) nl.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        ClaudeBodyTest.nsHome(c, h, level); check(there && n <= 20 * 8, "a blaze 16 below, out of sight, its fight queued four times: " + end); pass(stage, t, "let go once: " + end); return true;
    }

    private static int s3095T, s3095At, s3095Ends; private static String s3095Was; private static boolean s3095Ran;
    /**
     * Stage 3095 (dragon run 13:14:57 and 13:15:42-13:15:48 12-22): his mind's walk out of the blazes' range, 4 health, nothing to eat. Hit by a blaze up out of his reach, his body ran, and its clock was out after 3 s with the hoglin 7 off and the blaze 17: "its fight's own cover first" in front of his walk to the portal, the hoglin on him again, the job dropped. 12 -> 4 the first time.
     * Here two blazes high up keep 13 behind him as far as x 10, a wall 20 off to be got behind. One hit: he runs till he's clear of them, takes up no fight, and gets to where he was told to go.
     */
    static boolean st3095(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61450, c, h, level, mock), to = o.offset(36, 0, -4);
        if (t[0] == 1) { s3095T = -1; s3095At = s3095Ends = 0; s3095Was = ""; s3095Ran = false; com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -10), o.offset(40, -1, 10))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(20, 0, -10), o.offset(20, 9, 5))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
            var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("get away") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"why\":\"get out of blaze range\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "get away from there", false);
        if (t[0] < 41) return true; String all = MindStages.api.all();
        if (s3095T < 0) { check(t[0] < 40 + 20 * 10, "setup: no job after 10 s: " + all); if (!(c.currentTask instanceof Task.GoTo)) return true;
            for (int k = 0; k < 2; k++) { var b = EntityType.BLAZE.create(level); b.moveTo(o.getX() - 9.5, o.getY() + 6, o.getZ() + 0.5 + 4 * k, -90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b); com.claudemod.entity.life.Perception.noteSeenTest(c, b); }
            c.setHealth(9); c.getFoodData().setFoodLevel(14); c.getFoodData().setSaturation(0); s3095T = t[0]; return true; }
        int n = t[0] - s3095T; boolean seen = false;
        for (int k = 0; k < 2; k++) { var b = (net.minecraft.world.entity.monster.Blaze) MindStages.foes.get(k); b.setTarget(c); b.moveTo(Math.min(o.getX() + 10.5, Math.max(b.getX(), c.getX() - 13)), b.getY(), b.getZ(), -90, 0); if (com.claudemod.entity.life.FortressFight.sees(level, b, BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()))) { seen = true; com.claudemod.entity.life.Perception.noteSeenTest(c, b); } }
        if (n == 5) { var b = (net.minecraft.world.entity.monster.Blaze) MindStages.foes.get(0); c.hurt(level.damageSources().fireball(new net.minecraft.world.entity.projectile.SmallFireball(level, b, new net.minecraft.world.phys.Vec3(1, 0, 0)), b), 5); }
        String now = c.currentTask == null ? "-" : c.currentTask.getClass().getSimpleName(); s3095Ran |= c.currentTask instanceof Task.Flee; if (s3095Was.equals("Flee") && !now.equals("Flee") && seen) s3095Ends++; s3095Was = now;
        if (c.currentTask instanceof Task.Attack || c.tasks.stream().anyMatch(q -> q instanceof Task.Attack)) s3095At++;
        boolean there = c.blockPosition().distSqr(to) <= 4; if (!there && n < 20 * 40) return true;
        String end = String.format("%s after %.1f s, %d time(s) a run was over with one of them still seeing him, %.2f s with a fight in hand or queued, health %.0f, doing %s", there ? "there" : "not there", n / 20.0, s3095Ends, s3095At / 20.0, c.getHealth(), c.currentTask);
        for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.clearFire(); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -10), o.offset(40, 9, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(s3095Ran, "setup: he never ran: " + end); check(there && n <= 20 * 20 && s3095At == 0 && s3095Ends == 0, "his walk away from blazes high up, one hit: " + end); MindStages.rules(); MindStages.done(stage, t, c, level, o, end); return true;
    }

    private static int s3096T, s3096Go;
    /**
     * Stage 3096 (dragon run 13:15:02-13:15:23 12-22): 4 health, food 15 and nothing to eat, his body's own fight with a blaze: "healing in cover", where nothing heals him, and his mind's `go`, away from them, behind it for 21 s till his mind gave up on it.
     * Here: 5 health behind a wall's end, a blaze past it, that fight on; then he's told to go. He's there within 15 s.
     */
    static boolean st3096(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 61550, c, h, level, mock), to = o.offset(26, 0, -4);
        if (t[0] == 1) { s3096T = s3096Go = -1; com.claudemod.entity.life.FortressFight.reset(c); }
        if (t[0] == 12) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -10), o.offset(30, -1, 10))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -10), o.offset(-2, 7, 0))) level.setBlock(q, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
            var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("get away") ? MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"why\":\"get away from blazes, low health\"") : "");
        if (t[0] == 40) { var b = EntityType.BLAZE.create(level); b.moveTo(o.getX() - 11.5, o.getY() + 1, o.getZ() - 2.5, -90, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); level.addFreshEntity(b); MindStages.foes.add(b);
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 90f, 0f); c.setHealth(5); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); com.claudemod.entity.life.Perception.noteSeenTest(c, b); c.tasks.clear(); c.work.queueOwnFight(b, 600); c.dropCurrent = true; s3096T = t[0]; }
        if (s3096T < 0) return true; int n = t[0] - s3096T; var foe = (net.minecraft.world.entity.monster.Blaze) MindStages.foes.get(0); foe.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, foe); c.getFoodData().setFoodLevel(15);
        if (n == 60) { check(c.currentTask instanceof Task.Attack, "setup: no fight 3 s on, doing " + c.currentTask); com.claudemod.llm.ChatListener.respond(mock[0], "get away from there", false); }
        if (s3096Go < 0 && n > 60 && com.claudemod.mind.Job.on(c) != null) s3096Go = n; if (s3096Go < 0) { check(n < 60 + 20 * 10, "setup: no job after 10 s: " + MindStages.api.all()); return true; }
        boolean there = c.blockPosition().distSqr(to) <= 4; if (!there && n - s3096Go < 20 * 30) return true;
        String end = String.format("%s %.1f s after he was told, health %.0f, at %s, doing %s", there ? "there" : "not there", (n - s3096Go) / 20.0, c.getHealth(), c.blockPosition().subtract(o).toShortString(), c.currentTask);
        for (var e : MindStages.foes) e.discard(); MindStages.foes.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.clearFire(); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.FortressFight.reset(c);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -10), o.offset(30, 7, 10))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        check(there && n - s3096Go <= 20 * 15, "in cover where nothing heals him, told to go: " + end); MindStages.rules(); MindStages.done(stage, t, c, level, o, end); return true;
    }
    /**
     * Stage 3105 (death 7, dragon run 13:42:31-13:44:15 12-22): at 9 health, food 15 and nothing to eat, 7 rods on him, his way home to the portal was his own old trail, "~50 s, over the search's ~207 s": back up past the blaze spawner he'd just got away from. Four of its blazes shot at him from 4 to 8 off, 9 -> 3, and a hoglin had the rest.
     * Here: his trail runs straight to the portal 60 off, past a spawner he knows with three blazes at it; a ridge along his right hides the ground behind it. His way keeps off that ground.
     */
    static boolean st3105(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos o = new BlockPos(17600, 64, 11200), to = o.offset(60, 0, 0), cage = o.offset(30, 2, -3);
        if (t[0] < 12 || t[0] % 10 == 0) for (int k = -16; k <= 80; k += 16) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 3, o.offset(k, 0, 0));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.commandActive = false; com.claudemod.entity.life.FortressScout.reset(c); com.claudemod.entity.life.FortressFight.reset(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FarSight.forgetSurfaces(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.net(c).segments.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (int x = -10; x <= 72; x++) for (int z = -30; z <= 34; z++) { for (int y = -6; y <= -1; y++) nl.setBlock(o.offset(x, y, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 12; y++) nl.setBlock(o.offset(x, y, z), (z == 14 && x >= 6 && x <= 54 && y <= 8 ? Blocks.NETHERRACK : Blocks.AIR).defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(100), e -> !(e instanceof ServerPlayer))) if (e != c) e.discard();
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.prefs.put("stay_close", "no");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 64)); c.getInventory().add(new ItemStack(Items.BLAZE_ROD, 7)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); return true; }
        if (t[0] == 12) for (int k = 0; k < 3; k++) { var b = EntityType.BLAZE.create(nl); b.moveTo(cage.getX() - 1.5 + 2 * k, cage.getY() + 1, cage.getZ() + 0.5, 0, 0); b.setNoAi(true); b.setNoGravity(true); b.setPersistenceRequired(); nl.addFreshEntity(b); }
        if (t[0] != 20) return true;
        com.claudemod.entity.life.Atlas.note(c, nl, "blaze_spawner", cage); for (var b : nl.getEntitiesOfClass(net.minecraft.world.entity.monster.Blaze.class, new net.minecraft.world.phys.AABB(cage).inflate(12))) com.claudemod.entity.life.Perception.noteSeenTest(c, b);
        for (int x = -10; x <= 72; x += 2) for (int z = -30; z <= 34; z += 2) { com.claudemod.entity.life.FarSight.sawCell(c, o.getX() + x, o.getY() - 1, o.getZ() + z); com.claudemod.entity.life.FarSight.sawCell(c, o.getX() + x, o.getY() + 2, o.getZ() + z); } /* (the ground about him seen, as live) */
        int[][] rows = new int[61][]; for (int k = 0; k <= 60; k++) rows[k] = new int[] {c.tickCount - 4000 + 4 * k, o.getX() + 60 - k, o.getY(), o.getZ()}; com.claudemod.entity.nav.Route.trailForTest(c, rows);
        c.setHealth(9); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); long t0 = System.nanoTime();
        var tr = com.claudemod.entity.nav.NetherRoute.road(c, nl, o, to); long ms = (System.nanoTime() - t0) / 1000000; var p = com.claudemod.entity.nav.NetherRoute.plan(c, nl, o, to); int near = 0; BlockPos prev = o;
        if (p != null) for (BlockPos q : p.legs()) { for (int k = 1; k <= 8; k++) { double x = prev.getX() + (q.getX() - prev.getX()) * k / 8.0 - cage.getX(), z = prev.getZ() + (q.getZ() - prev.getZ()) * k / 8.0 - cage.getZ(); if (x * x + z * z <= 10 * 10) near++; } prev = q; }
        String end = (tr == null ? "no trail" : "his trail ~" + Math.round(tr.seconds()) + " s (" + ms + " ms)") + "; his way " + (p == null ? "none" : "~" + Math.round(p.seconds()) + " s, " + near + " of its points within 10 of the spawner: " + p.legs().stream().map(q -> q.subtract(o).toShortString()).toList());
        for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(100), e -> !(e instanceof ServerPlayer))) if (e != c) e.discard();
        for (int x = -10; x <= 72; x++) for (int z = -30; z <= 34; z++) for (int y = -6; y <= 12; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
        c.setHealth(20); c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.Atlas.reset(c); com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.FortressScout.reset(c); com.claudemod.entity.life.FortressFight.reset(c);
        ClaudeBodyTest.nsHome(c, h, level); check(tr != null, "setup: his trail gives no way"); check(p != null && near == 0, "home past the blazes, 9 health: " + end); pass(stage, t, end); return true;
    }
}
