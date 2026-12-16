package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2473, 2487-2489 (skeleton fights: the approach, the shield, the price; Day to Day 12-16): their own class, ClaudeBodyTest's constant pool is full. */
final class SkeletonStages {
    private SkeletonStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2473: return st2473(stage, t, c, h, level, mock);
            case 2487: return st2487(stage, t, c, h, level, mock);
            case 2488: return st2488(stage, t, c, h, level, mock);
            case 2489: return st2489(stage, t, c, h, level, mock);
            case 2490: return st2490(stage, t, c, h, level, mock);
            case 2498: return st2498(stage, t, c, h, level, mock);
            case 2501: return st2501(stage, t, c, h, level, mock);
            default: return false;
        }
    }

    /**
     * Stage 2473 (D2D 12-16, the helper's stage 2452 on main: the last skeleton in a cave 6-10 off, he closed at ~0.15 blocks a second
     * behind his raised shield, "FIGHT NO EFFECT: 15 s attacking a Skeleton 10.2 off, not a hit landed" up to 12 times a fight, 198 of 201
     * ticks at a fifth of his pace; World 21's practice run lost 8 HP and a meal twice in the cave by his portal): a skeleton 10 off on
     * open floor that never draws (no AI), three of its arrows stuck in the floor between them. Nothing is coming at him: he sprints
     * in with his shield down and lands a hit in about two seconds, as a player does.
     */
    private static Skeleton sSk; private static int sT, sUp; private static final java.util.List<Arrow> sArrows = new java.util.ArrayList<>();
    private static boolean st2473(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); sSk = null; sArrows.clear(); sUp = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) if (e != sSk) e.discard();
        if (t[0] == 10) {
            for (int x = -12; x <= 30; x++) for (int z = -12; z <= 12; z++) { level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 6; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0;
            for (var sl : EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5);
            level.setDayTime(18000);
        }
        if (t[0] == 20) {
            sSk = EntityType.SKELETON.create(level); sSk.moveTo(o.getX() + 10.5, o.getY(), o.getZ() + 0.5, 90, 0); sSk.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); sSk.setNoAi(true); sSk.setPersistenceRequired(); level.addFreshEntity(sSk);
            for (int k = 0; k < 3; k++) { Arrow a = new Arrow(level, sSk, new ItemStack(Items.ARROW), null); a.setPos(o.getX() + 3.5 + 2 * k, o.getY() + 0.6, o.getZ() + 0.5 + (k - 1) * 0.4); a.setDeltaMovement(-1.0, -0.5, 0); level.addFreshEntity(a); sArrows.add(a); } // (its shots that fell short, flying his way when they stuck)
        }
        if (t[0] == 30) {
            for (Arrow a : sArrows) ClaudeBodyTest.check(a.isAlive() && a.position().distanceToSqr(new net.minecraft.world.phys.Vec3(a.xo, a.yo, a.zo)) < 1e-6, "setup: an arrow not stuck in the floor at " + a.position());
            c.tasks.add(new Task.Attack(sSk.getUUID(), 20 * 30)); sT = t[0];
        }
        if (t[0] > 30 && sSk != null) {
            if (c.isUsingItem() && c.getUseItem().is(Items.SHIELD)) sUp++;
            boolean hit = sSk.getHealth() < sSk.getMaxHealth() || !sSk.isAlive();
            if (hit || t[0] >= sT + 120) {
                int took = t[0] - sT, up = sUp; String at = String.format("%.1f", sSk.distanceTo(c));
                sSk.discard(); sSk = null; for (Arrow a : sArrows) a.discard(); sArrows.clear(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true;
                c.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY); for (var sl : EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); level.setDayTime(6000);
                ClaudeBodyTest.check(up <= 5, "a skeleton 10 off that never drew, arrows stuck in the floor: his shield up " + up + " of " + took + " ticks on the way in (" + at + " off at the end)");
                ClaudeBodyTest.check(hit && took <= 60, "a skeleton 10 off on open floor: " + (hit ? "first hit after " + took + " ticks" : "no hit in " + took + " ticks, " + at + " off") + " (a player: a sprint and a swing, 2 s)");
                ClaudeBodyTest.pass(stage, t, "in and a hit in " + took + " ticks, shield up " + up);
            }
        }
        return true;
    }

    /** A roofed stone hall: floor at y -1, air y 0..4, a stone roof at y 5 (no sun: skeletons don't burn, no night rules). */
    static void hall(ServerLevel level, BlockPos o, int x0, int x1, int z0, int z1) {
        for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) for (int y = -1; y <= 5; y++) {
            boolean in = x >= x0 && x <= x1 && z >= z0 && z <= z1 && y >= 0 && y <= 4;
            level.setBlock(o.offset(x, y, z), in ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2); }
    }
    static void kitSk(ClaudeEntity c, float hp) {
        c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 46)); // (his run-1 kit: a diamond sword and pick, a shield, iron chest and boots, no food)
        for (var sl : EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        c.setHealth(hp); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
    }
    static Skeleton skel(ServerLevel level, BlockPos o, double x, double z, boolean ai) {
        Skeleton s = EntityType.SKELETON.create(level); s.moveTo(o.getX() + x, o.getY(), o.getZ() + z, 0, 0); s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s.setNoAi(!ai); s.setPersistenceRequired(); level.addFreshEntity(s); return s;
    }
    static void endSk(ClaudeEntity c, ServerLevel level, BlockPos o) {
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(50), e -> e instanceof net.minecraft.world.entity.Mob || e instanceof Arrow)) e.discard();
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.stopUsingItem(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); c.setHealth(20);
    }

    /**
     * Stage 2487 (rehearsal run 1 12-16, the cave by portal #7: in a fight with skeletons the arrows of the ones he wasn't fighting
     * met his shield up 1-2 ticks, "not facing it or not warm": the fight's shield watched only its own target's draw, the others'
     * shots seen only in flight, too late for a shield's 5 ticks): fighting a skeleton in his reach that never draws, a second
     * one behind him shooting, seen. Its arrows go on the shield: none of them on him in 10 s (main: 1-2 in each of 4 runs).
     */
    private static Skeleton s87A, s87B; private static int s87T, s87Hits;
    private static boolean st2487(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s87A = s87B = null; s87Hits = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(50))) if (e != s87A && e != s87B) e.discard();
        if (t[0] == 10) { hall(level, o, -14, 12, -8, 8); kitSk(c, 20); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000); }
        if (t[0] == 20) { s87A = skel(level, o, 2.6, 0.5, false); s87A.setInvulnerable(true); s87B = skel(level, o, -7.5, 4.5, true); s87B.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, s87B); /* (one he knows of: a bow drawn makes no sound, one behind him he never saw gets its first shot in, whatever he does) */ c.tasks.add(new Task.Attack(s87A.getUUID(), 20 * 30)); s87T = t[0]; }
        if (t[0] > 20 && s87A != null) {
            if (s87B.getTarget() != c) s87B.setTarget(c);
            if (c.getHealth() < 20) { if (c.getLastDamageSource() != null && c.getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.ARROW)) s87Hits++; c.setHealth(20); } // (kept at full health: the fight, not a flight, is the test)
            if (t[0] >= s87T + 200) {
                int hits = s87Hits; endSk(c, level, o);
                ClaudeBodyTest.check(hits == 0, "fighting one skeleton, a second behind him shooting: " + hits + " of its arrows on him in 10 s, his shield never on its draw");
                ClaudeBodyTest.pass(stage, t, hits + " arrow(s) on him in 10 s from the one behind him");
            }
        }
        return true;
    }

    /**
     * Stage 2488 (rehearsal run 1 12-16: "fight ~126 s (6 swings, ~2 HP of hits)" at 10 HP with three skeletons on him in the
     * cave, 12 HP taken in the next 3 s; the price ran each shooter at the melee rate cut for knockback, took a quarter of their
     * arrows through his shield, and left out one that saw him with its bow on another skeleton): three skeletons that see him
     * 3, 8 and 9 off, one of them on the other. All three priced, at least 4 HP of arrows (main: two of them, ~3 HP).
     */
    private static boolean st2488(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8));
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); }
        if (t[0] == 10) { hall(level, o, -4, 14, -8, 8); kitSk(c, 10); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); level.setDayTime(6000);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(50))) e.discard(); }
        if (t[0] == 20) {
            Skeleton a = skel(level, o, 3.5, 0.5, false), b = skel(level, o, 8.5, 3.5, false), d = skel(level, o, 9.5, -3.5, false); a.setTarget(c); b.setTarget(c); d.setTarget(a);
            for (var s : new Skeleton[] {a, b, d}) com.claudemod.entity.life.Perception.noteSeenTest(c, s);
            String odds;
            try { var sf = com.claudemod.entity.goals.WorkGoal.class.getDeclaredMethod("shouldFlee", net.minecraft.world.entity.Entity.class, boolean.class); sf.setAccessible(true); sf.invoke(c.work, a, false);
                var f = com.claudemod.entity.goals.WorkGoal.class.getDeclaredField("fightOdds"); f.setAccessible(true); odds = String.valueOf(f.get(c.work)); } catch (ReflectiveOperationException e) { odds = "threw " + e; }
            endSk(c, level, o);
            var m = java.util.regex.Pattern.compile("~(\\d+) HP of hits").matcher(odds); int hp = m.find() ? Integer.parseInt(m.group(1)) : -1;
            int counted = odds.contains("counted ") ? odds.substring(odds.indexOf("counted ")).split("Skeleton", -1).length - 1 : 0;
            ClaudeBodyTest.check(counted >= 3, "three skeletons that see him, one with its bow on another: " + counted + " priced (" + odds + ")");
            ClaudeBodyTest.check(hp >= 4, "three skeletons 3, 8 and 9 off at 10 HP, armor 8, a shield: ~" + hp + " HP of arrows priced (" + odds + ")");
            ClaudeBodyTest.pass(stage, t, odds);
        }
        return true;
    }

    /**
     * Stage 2489 (rehearsal run 1 12-16, 05:05:06-34, the cave by portal #7: three skeletons and a creeper, him on his way past them
     * with a shield, a diamond sword, armor 8 and no food; every arrow on him "shield down": walking past, putting up his shut-in,
     * walking his way down, towering; 20 -> 7): the cave, the three and the creeper, his walk through it. Their arrows met on the
     * shield whatever he's doing out of a fight: of the shots that reach him while he isn't fighting, more on the shield than on him (main: none on it, the shield never up out of a fight), and alive.
     */
    private static int s89T, s89Out, s89In, s89Blk, s89Dv; private static float s89Low; private static String s89Saw; private static final String[] s89Was = new String[4];
    private static boolean st2489(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), to = o.offset(34, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s89T = -1; }
        if (t[0] > 4 && t[0] < 20 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) e.discard();
        if (t[0] == 10) { hall(level, o, -2, 36, -6, 6); kitSk(c, 20); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000); }
        if (t[0] == 20) {
            for (double[] p : new double[][] {{12.5, 4.5}, {17.5, -4.5}, {21.5, 3.5}}) skel(level, o, p[0], p[1], true).setTarget(c);
            var cr = EntityType.CREEPER.create(level); cr.moveTo(o.getX() + 27.5, o.getY(), o.getZ() - 3.5, 0, 0); cr.setPersistenceRequired(); level.addFreshEntity(cr);
            c.tasks.add(new Task.GoTo(to, 1.0)); s89T = t[0]; s89Out = 0; s89In = 0; s89Blk = 0; s89Dv = 0; s89Low = 20; s89Saw = "";
        }
        if (s89T > 0 && t[0] > s89T) {
            float hp = c.isAlive() ? c.getHealth() : 0;
            String was = s89Was[t[0] % 4]; // (what he was doing 4 ticks ago: the fight a hit arms in the same tick is not what it caught him at)
            if (c.hurtTime == 9 && c.getLastDamageSource() != null && c.getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.ARROW)) { if ("Attack".equals(was)) s89In++; else { s89Out++; s89Saw += (s89Saw.isEmpty() ? "" : ", ") + was; } }
            int dv = c.getOffhandItem().is(Items.SHIELD) ? c.getOffhandItem().getDamageValue() : s89Dv; if (dv > s89Dv && !"Attack".equals(was)) s89Blk++; s89Dv = dv; // (a blocked shot wears his shield)
            s89Was[t[0] % 4] = c.currentTask == null ? "-" : c.currentTask.getClass().getSimpleName();
            s89Low = Math.min(s89Low, hp);
            boolean there = c.blockPosition().distSqr(to) <= 4;
            if (hp <= 0 || there || t[0] >= s89T + 20 * 40) {
                int out = s89Out, in = s89In, blk = s89Blk; float low = s89Low; String saw = s89Saw, at = c.blockPosition().subtract(o).toShortString(); int took = (t[0] - s89T) / 20; s89T = -1; endSk(c, level, o);
                ClaudeBodyTest.check(hp > 0, "dead in the cave among three skeletons and a creeper (" + out + " arrow(s) on him out of a fight: " + saw + "; " + in + " in one)");
                ClaudeBodyTest.check(out == 0 || blk > out, "through the cave past three skeletons: " + out + " arrow(s) on him while he wasn't fighting (" + saw + ") and " + blk + " on his shield, " + in + " in a fight, lowest " + low + ", at " + at + " after " + took + " s");
                ClaudeBodyTest.pass(stage, t, out + " arrow(s) on him out of a fight and " + blk + " on his shield, " + in + " in one, lowest " + low + ", " + (there ? "through in " + took + " s" : "at " + at + " after " + took + " s"));
            }
        }
        return true;
    }

    /**
     * Stage 2490 (D2D 12-16, 2452 once in 4 on e443d9b8: "walk.blocked ... clear them ~151 s; wait ~90 s (for them to move off his way;
     * the walk written off till then)": wait, and the walk was gone, nothing to bring it back with no planner; dropping his portal step
     * that way stranded him in a run that day): a 1-wide corridor, no pick, three skeletons standing in it, him on the way through with
     * a sword and nothing else. They move off after 6 s: he waits, then walks on and is through in 40 s.
     */
    private static Skeleton[] s90; private static int s90T;
    private static boolean st2490(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), to = o.offset(28, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s90 = null; s90T = -1; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(50))) if (s90 == null || !java.util.Arrays.asList(s90).contains(e)) e.discard();
        if (t[0] == 10) {
            for (int x = -3; x <= 32; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 3; y++) level.setBlock(o.offset(x, y, z), (z == 0 && x >= 0 && x <= 29 && (y == 0 || y == 1) ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2);
            for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().selected = 0;
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000);
        }
        if (t[0] == 20) { s90 = new Skeleton[] {skel(level, o, 8.5, 0.5, false), skel(level, o, 10.5, 0.5, false), skel(level, o, 12.5, 0.5, false)}; for (var s : s90) com.claudemod.entity.life.Perception.noteSeenTest(c, s); }
        if (t[0] == 24) { c.tasks.add(new Task.GoTo(to, 1.0)); s90T = t[0]; }
        if (s90T > 0 && t[0] == s90T + 120 && s90 != null) { for (var s : s90) s.discard(); s90 = null; } // (they move off his way)
        if (s90T > 0 && t[0] > s90T) {
            boolean there = c.blockPosition().distSqr(to) <= 4;
            if (there || t[0] >= s90T + 20 * 40) {
                String at = c.blockPosition().subtract(o).toShortString(), doing = String.valueOf(c.currentTask), q = c.tasks.toString(); int took = (t[0] - s90T) / 20; s90T = -1; endSk(c, level, o);
                ClaudeBodyTest.check(there, "three skeletons standing in his way gone after 6 s: not through in 40 s, at " + at + " doing " + doing + ", queue " + (q.length() > 200 ? q.substring(0, 200) : q));
                ClaudeBodyTest.pass(stage, t, "waited them out and through in " + took + " s");
            }
        }
        return true;
    }

    /**
     * Stage 2498 (D2D 12-16, 2452 with four servers on one machine: "plan ... stopped at 500 ms ... no way found in time", the greedy
     * pass "none either", then "no way to ... skipping it" / "couldn't get to ..., skipping that spot": the walk dropped with nothing
     * to bring it back, no planner in the rehearsals): a 3-thick stone wall across a closed room, his walk to the far side (a dig
     * through it, nothing vanilla's path finds), the machine busy for the first 5 s (each node of his search 1 ms). His search keeps
     * its node budget, spread over more ticks: through and there in 40 s (it was the 500 ms clock: no way found in time).
     */
    private static int s98T;
    private static boolean st2498(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), to = o.offset(20, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s98T = -1; com.claudemod.entity.nav.ActionPath.testSlowNs = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(50))) e.discard();
        if (t[0] == 10) {
            hall(level, o, -2, 24, -8, 8); for (int x = 10; x <= 12; x++) for (int z = -8; z <= 8; z++) for (int y = 0; y <= 4; y++) level.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2);
            for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().selected = 0;
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000);
        }
        if (t[0] == 20) { com.claudemod.entity.nav.ActionPath.testSlowNs = 1_000_000; c.tasks.add(new Task.GoTo(to, 1.0)); s98T = t[0]; } // (a busy machine: each node of his search 1 ms, 15 a tick; on the 500 ms clock it stopped at ~500, no way found in time)
        if (s98T > 0 && t[0] == s98T + 100) com.claudemod.entity.nav.ActionPath.testSlowNs = 0; // (the machine free again)
        if (s98T > 0 && t[0] > s98T) {
            boolean there = c.blockPosition().distSqr(to) <= 4;
            if (there || t[0] >= s98T + 20 * 40) {
                String at = c.blockPosition().subtract(o).toShortString(), doing = String.valueOf(c.currentTask), q = c.tasks.toString(); int took = (t[0] - s98T) / 20; s98T = -1; com.claudemod.entity.nav.ActionPath.testSlowNs = 0; endSk(c, level, o);
                ClaudeBodyTest.check(there, "his walk's search on a busy machine for 5 s, then the machine free: not there in 40 s, at " + at + " doing " + doing + ", queue " + (q.length() > 200 ? q.substring(0, 200) : q));
                ClaudeBodyTest.pass(stage, t, "his search's budget kept on a busy machine, there in " + took + " s");
            }
        }
        return true;
    }

    /**
     * Stage 2501 (D2D 12-16, stage 488 after 2482: a walk in hand, the skeleton on him standing in its way, "walk.blocked ... wait ~90 s
     * (for them to move off his way, the walk again after it)": he stood waiting in its line, an arrow 6 -> 2 within a second, dead):
     * a 1-wide corridor, a skeleton in it after him with its line on him, him at 6 HP, no armor, an iron sword and beef, his walk
     * through it. No wait for it to move off: it doesn't, it shoots. None of its arrows on him while he waits.
     */
    private static Skeleton s01; private static int s01T, s01Wait, s01WaitAt;
    private static boolean st2501(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = h.absolutePos(new BlockPos(8, 2, 8)), to = o.offset(24, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; c.prefs.put("stay_close", "no"); s01 = null; s01T = -1; s01Wait = 0; }
        if (t[0] > 4 && t[0] % 5 == 0) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(50))) if (e != s01) e.discard();
        if (t[0] == 10) {
            for (int x = -3; x <= 28; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 4; y++) level.setBlock(o.offset(x, y, z), (z == 0 && x >= 0 && x <= 25 && y >= 0 && y <= 2 ? Blocks.AIR : Blocks.STONE).defaultBlockState(), 2);
            for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.getInventory().clearContent(); c.getInventory().items.set(0, new ItemStack(Items.IRON_SWORD)); c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.setYRot(-90); c.setYHeadRot(-90); c.setHealth(6); c.getFoodData().setFoodLevel(14); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            mock[0].teleportTo(o.getX() + 0.5, o.getY() + 45, o.getZ() + 0.5); level.setDayTime(6000);
        }
        if (t[0] == 20) { s01WaitAt = -100; s01 = skel(level, o, 6.5, 0.5, true); s01.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, s01); c.tasks.add(new Task.GoTo(to, 1.0)); s01T = t[0]; }
        if (s01T > 0 && t[0] > s01T) {
            if (s01.isAlive() && s01.getTarget() != c) s01.setTarget(c);
            if (c.currentTask instanceof Task.Wait || c.tasks.peekFirst() instanceof Task.Wait) s01WaitAt = t[0]; // (a wait in hand or next: the arrow that lands a tick after it's queued is the wait's)
            if (c.hurtTime == 9 && t[0] - s01WaitAt <= 20 && c.getLastDamageSource() != null && c.getLastDamageSource().is(net.minecraft.world.damagesource.DamageTypes.ARROW)) s01Wait++;
            if (t[0] >= s01T + 20 * 15 || !c.isAlive()) {
                int waited = s01Wait; String at = c.blockPosition().subtract(o).toShortString(); s01T = -1; endSk(c, level, o); s01 = null;
                ClaudeBodyTest.check(waited == 0, "a skeleton after him in the corridor on his way, its line on him: " + waited + " of its arrow(s) on him while he stood waiting for it to move off (at " + at + ")");
                ClaudeBodyTest.pass(stage, t, "no arrow on him waiting in its line");
            }
        }
        return true;
    }
}
