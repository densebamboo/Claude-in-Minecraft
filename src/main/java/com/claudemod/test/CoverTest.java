package com.claudemod.test;

import com.claudemod.ClaudeMod;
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

/** Stages of ClaudeBodyTest's list in a class of their own: that one is at Java's limit of 65535 constants ("too many constants", 12-15). His cover down a cave. Another class of stages: package-private static boolean stN(stage, t, c, h, level, mock) in this package, a case for it in ClaudeBodyTest.stages494 (four or so constants each), its number in tools/gate_linux.sh. */
final class CoverTest {
    private CoverTest() {}

    /** Stages 2413, 2414 (World 21, the close at 00:30:29 12-15, wip/w21-0025-0031.log, and that moment rehearsed on a copy, wip/reh-main-*.log): down a deep cave at night with 5 HP, an iron chestplate and a wooden sword, an iron pickaxe and 64 cobblestone on him, a zombie 5 off, skeletons round the cave, no 1-wide gap near. "no cover: in the water", "cover out (a melee mob 4.0 off: the Zombie 4.0 off needs 6.0+, a hole 12+)", run after run through the cave, each waking more of it, hide after hide seen again: 5 -> 1. An expert runs to the wall, digs in and plugs it behind him, or walls himself in, timed against the zombie, and heals.
     *  2416 (the same cave, rehearsed 12-15 12:30:19 and 12:33:04): 20 HP, a diamond sword, a shield, iron on his head and chest, a zombie and a skeleton 8-9 off: a minute in a box is no answer, they are still outside after it; he fights or runs, never shut in, and lives through 30 s.
     *  2417, 2418 (rehearsed 12-15 12:49:22 on, boxed in at 16 HP, food 17, no meal but 14 rotten flesh: no health comes back under food 18, and he waited for it with no end): 2413 with food 17 and nothing to eat, his job 40 east through the rock: out of the box and on through the rock within 75 s; with rotten flesh: eaten, healed to 18, out within 120 s.
     *  2425-2428 (rehearsal clean-1, 14:53:04-14:53:24 12-15, dead 2 off his own box: raw iron in a wall's cell walked him out of it, the referee kept another open for his crafting table's notch, and the wait asked for that block 316 times, every tick, standing outside): 2413 with
     *  2425 every cell of the floor round him ruled open by the referee; 2426 raw iron falling into a wall's cell as he builds, and another job's walk and pickup put in front of it; 2427 a minecart in the lid's cell, 2430 in a side wall's: no block goes in there, the next cell shut within 3 s of that (2427 passed at 1.97 HP and then died at 22 s: six walls left for the lid, every other cell too late); 2431 his box half built as the first pile of his run is gone and its plan turned to the other: the box first; 2428 once shut in, a wall of it gone and ruled open and him 2 off outside.
     *  2413: that kit, a cave 35 x 18, 6 high, the wall 6 off him; 2414: no pickaxe, 9 blocks of four kinds (3 of any one at most), 8 HP, the cave 3 high. Both: shut in on every side and over his head within 15 s, hit once at most, never in there, healed to 14 in 60 s. */
    private static int s2413Turned; private static int s2413Moved, s2413Errand, s2413No, s2413NoHits; private static BlockPos s2413Gap; private static int s2413T = -1, s2413Shut, s2413Shot, s2413Draw, s2413Hits, s2413After; private static float s2413Hp, s2413Low; private static final java.util.List<net.minecraft.world.entity.Mob> s2413M = new java.util.ArrayList<>(); private static java.util.Random s2413Rng; private static BlockPos s2413Cell; private static int s2413Out;
    static boolean st2413(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean mix = stage[0] == 2414, fit = stage[0] == 2416, hungry = stage[0] == 2417 || stage[0] == 2418; int apart = stage[0] >= 2425 ? stage[0] : 0; BlockPos o = new BlockPos(53212 + 400 * (stage[0] - 2413), 60, 52412);
        if (t[0] == 1 || t[0] == 9 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (apart == 2431 && t[0] == 9 && !level.isPositionEntityTicking(o.offset(21, 0, 0))) { t[0] = 8; return true; } // (his far pile's chunk loaded first: in a batch he was in his box before it ticked, the pile read off its file and its things gone unseen)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2413T = -1; s2413Moved = -1; s2413Errand = 0; s2413Turned = -1; s2413No = -1; s2413Gap = null; s2413M.forEach(m -> m.discard()); s2413M.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !s2413M.contains(m))) m.discard(); // (his cave is dark: nothing else spawns in on him)
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -4, -18), o.offset(hungry ? 60 : 22, 11, 12))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, -12), o.offset(14, mix ? 2 : 5, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave, 35 x 18
            for (BlockPos p : new BlockPos[] {o.offset(-2, 0, -6), o.offset(6, 0, -4), o.offset(-10, 0, 1)}) for (BlockPos q : BlockPos.betweenClosed(p, p.offset(1, 5, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // rock pillars, their shadows no cover for long
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(17160); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            var in = c.getInventory(); in.items.set(0, new ItemStack(Items.WOODEN_SWORD)); in.selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            if (mix) for (ItemStack x : new ItemStack[] {new ItemStack(Items.SPRUCE_LOG, 3), new ItemStack(Items.SPRUCE_PLANKS, 3), new ItemStack(Items.GRANITE, 2), new ItemStack(Items.ANDESITE, 1), new ItemStack(Items.COOKED_COD, 5)}) in.add(x);
            else for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 5), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COOKED_SALMON), new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.STICK, 5)}) in.add(x);
            if (hungry) { in.clearOrCountMatchingItems(x -> x.is(Items.COOKED_COD) || x.is(Items.COOKED_SALMON), 64, c.inventoryMenu.getCraftSlots()); if (stage[0] == 2418) in.add(new ItemStack(Items.ROTTEN_FLESH, 14)); }
            if (fit) { in.items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
            return true;
        }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(fit ? 20 : mix ? 8 : 5.33f); c.getFoodData().setFoodLevel(hungry ? 17 : 20); c.getFoodData().setSaturation(0); c.fallDistance = 0; s2413Cell = null; s2413Out = -1;
            BlockPos[] at = {o.offset(mix || fit ? -9 : -5, 0, 1), o.offset(-17, 0, 3), o.offset(-3, 0, -11), o.offset(-19, 0, -9)}; // a zombie on him, one further, a skeleton 12 off behind a pillar, one 21 off
            for (int k = 0; k < 4; k++) { net.minecraft.world.entity.Mob m = k < 2 ? EntityType.ZOMBIE.create(level) : EntityType.SKELETON.create(level); m.moveTo(at[k].getX() + 0.5, at[k].getY(), at[k].getZ() + 0.5, -90, 0);
                if (k >= 2) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); s2413M.add(m); }
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); if (hungry) c.tasks.add(new Task.GoTo(o.offset(54, 0, 0), 2));
            s2413Rng = new java.util.Random(2413); s2413T = t[0]; s2413Shut = -1; s2413Shot = -100; s2413Draw = 0; s2413Hits = 0; s2413After = 0; s2413Hp = s2413Low = c.getHealth();
            if (apart == 2425) for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -12), o.offset(14, 0, 6))) com.claudemod.entity.life.Gate.rule(c, q.immutable(), false, "his crafting table's notch");
            return true;
        }
        if (s2413T < 0) return true;
        // the skeletons' shots as their bow goal looses them, landing half the time (as stage 2412's): only where one has a line on him within 15
        for (var a : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class, new net.minecraft.world.phys.AABB(o).inflate(64))) a.discard();
        net.minecraft.world.entity.Mob by = null; for (var m : s2413M) if (m instanceof net.minecraft.world.entity.monster.Skeleton && m.isAlive() && c.isAlive() && m.distanceTo(c) <= 15 && m.hasLineOfSight(c)) by = m;
        if (apart > 0 && s2413Gap == null && c.currentTask instanceof Task.Place p0 && c.coverCell(p0.pos()) && c.tasks.stream().filter(x -> x instanceof Task.Place).count() >= 1) { for (Task x : c.tasks) if (x instanceof Task.Place p) s2413Gap = p.pos(); // his box going up: the cell of its last wall
            if (apart == 2426) { var e = new net.minecraft.world.entity.item.ItemEntity(level, s2413Gap.getX() + 0.5, s2413Gap.getY() + 0.1, s2413Gap.getZ() + 0.5, new ItemStack(Items.RAW_IRON, 8), 0, 0, 0); e.setPickUpDelay(60); level.addFreshEntity(e); c.tasks.addFirst(new Task.Pickup(100)); c.tasks.addFirst(new Task.GoTo(o.offset(-8, 0, 0), 1)); }
            if (apart == 2431) { BlockPos pa = o.offset(21, 0, 0), pb = o.offset(-12, 0, 0); level.setBlock(pa, Blocks.AIR.defaultBlockState(), 2); com.claudemod.entity.life.DeathLog.reset(c); // (two piles, his run on to A; A's things go, and his run's own look at its plan, every 100 ticks, comes next tick)
                for (BlockPos p : new BlockPos[] {pa, pb}) { var it = new net.minecraft.world.entity.item.ItemEntity(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(Items.DIAMOND_CHESTPLATE)); it.setPickUpDelay(32767); if (p == pa) it.lifespan = 1200; level.addFreshEntity(it);
                    try { var kd = com.claudemod.entity.life.DeathLog.Death.class.getDeclaredConstructor(String.class, BlockPos.class, long.class, String.class, String.class, int.class); kd.setAccessible(true); com.claudemod.entity.life.DeathLog.of(c).add(kd.newInstance("overworld", p, 1L, "diamond_chestplate, diamond_helmet, diamond_sword", "pending", 0)); } catch (ReflectiveOperationException e) { ClaudeBodyTest.check(false, "setup: " + e); } }
                var first = com.claudemod.entity.life.TripPlan.firstPile(c, level); com.claudemod.entity.life.TripPlan.aim(c, first); c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1);
                if (first != null) for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(first.at).inflate(2))) it.discard(); var then = com.claudemod.entity.life.TripPlan.firstPile(c, level); if (first != null && then != null && then != first) s2413Turned = t[0]; c.tickCount += 102 - c.tickCount % 100; }
            if (apart == 2430) for (Task x : c.tasks) if (x instanceof Task.Place p && p.pos().getY() == o.getY() + 1) s2413Gap = p.pos(); // (the last side's head cell)
            if (apart == 2427 || apart == 2430) { var e = EntityType.MINECART.create(level); e.moveTo(s2413Gap.getX() + 0.5, s2413Gap.getY(), s2413Gap.getZ() + 0.5, 0, 0); e.setNoGravity(true); level.addFreshEntity(e); } }
        if (apart == 2426 && s2413Gap != null && s2413Shut < 0 && (c.currentTask instanceof Task.Pickup || c.currentTask instanceof Task.GoTo)) s2413Errand++;
        if ((apart == 2427 || apart == 2430) && s2413Gap != null && s2413No < 0 && s2413Shut < 0 && !(c.currentTask instanceof Task.Place p1 && p1.pos().equals(s2413Gap)) && c.tasks.stream().noneMatch(x -> x instanceof Task.Place p && p.pos().equals(s2413Gap))) { s2413No = t[0]; s2413NoHits = s2413Hits; } // (asked for and not in)
        if (apart == 2428 && s2413Moved < 0 && s2413Shut > 0 && t[0] == s2413Shut + 60) { s2413Moved = t[0]; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos out = s2413Cell.relative(d, 2); if (!level.getBlockState(out).isAir() || !level.getBlockState(out.above()).isAir()) continue;
            for (int y = 0; y <= 1; y++) { level.setBlock(s2413Cell.relative(d).above(y), Blocks.AIR.defaultBlockState(), 3); com.claudemod.entity.life.Gate.rule(c, s2413Cell.relative(d).above(y), false, "his crafting table's notch"); }
            c.teleportTo(out.getX() + 0.5, out.getY(), out.getZ() + 0.5); s2413Shut = -1; s2413Cell = null; s2413Hits = s2413After = 0; s2413T = t[0]; break; } }
        if (apart == 2431 && s2413Turned > 0 && s2413Shut < 0 && !c.work.underCover()) s2413Errand++;
        s2413Draw = by == null ? 0 : s2413Draw + 1;
        if (by != null && s2413Draw >= 20 && t[0] - s2413Shot >= 40) { s2413Shot = t[0]; if (s2413Rng.nextBoolean()) c.hurt(level.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(level, by, new ItemStack(Items.ARROW), null), by), 4f); }
        float hp = c.isAlive() ? c.getHealth() : 0; if (hp < s2413Hp - 0.5f) { s2413Hits++; if (s2413Shut > 0) s2413After++; } s2413Hp = hp; s2413Low = Math.min(s2413Low, hp);
        BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); int open = 0; // the cells round his body, and over his head
        for (BlockPos q : new BlockPos[] {f.north(), f.south(), f.east(), f.west(), f.above().north(), f.above().south(), f.above().east(), f.above().west(), f.above(2)}) if (!level.getBlockState(q).isCollisionShapeFullBlock(level, q)) open++;
        if (open == 0 && c.isAlive() && s2413Shut < 0) { s2413Shut = t[0]; s2413Cell = f; }
        if (s2413Cell != null && s2413Out < 0 && f.distSqr(s2413Cell) >= 4) s2413Out = t[0];
        if ((t[0] - s2413T) % 40 == 0) ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} health {} open sides {} doing {} | {}", stage[0], (t[0] - s2413T) / 20, f.subtract(o).toShortString(), hp, open, c.currentTask, s2413M.stream().map(m -> m.isAlive() ? m.blockPosition().subtract(o).toShortString() : "dead").toList());
        if (hungry && c.isAlive() && s2413Out < 0 && t[0] - s2413T < 20 * (stage[0] == 2418 ? 120 : 75)) return true;
        boolean healed = s2413Shut > 0 && hp >= 14 && t[0] - s2413Shut >= 20 * 8; // (and 8 s shut at least, them at his walls)
        if (!hungry && (fit ? c.isAlive() && s2413Shut < 0 && t[0] - s2413T < 20 * 30 : c.isAlive() && !healed && t[0] - s2413T < 20 * 60)) return true;
        boolean alive = c.isAlive(); String how = (t[0] - s2413T) / 20 + " s, at " + f.subtract(o).toShortString() + ", health " + hp + " (lowest " + s2413Low + "), shut in " + (s2413Shut < 0 ? "never" : "at " + (s2413Shut - s2413T) / 20.0 + " s") + ", hit " + s2413Hits + " time(s), " + s2413After + " of them shut in, " + open + " open side(s), doing " + c.currentTask;
        s2413M.forEach(m -> m.discard()); s2413M.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(64), x -> x instanceof net.minecraft.world.entity.item.ItemEntity || x instanceof net.minecraft.world.entity.vehicle.Minecart)) e.discard();
        ClaudeBodyTest.hEnd(c, level, o); c.work.forgetFight(); c.removeAllEffects(); if (apart > 0) com.claudemod.entity.life.Gate.reset(c); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0;
        ClaudeBodyTest.check(alive, "dead in the cave with a kit that shuts him in: " + how);
        if (apart > 0) { ClaudeBodyTest.check(apart != 2428 || s2413Moved > 0, "setup: never out of his box: " + how); ClaudeBodyTest.check(s2413Shut > 0 && s2413Shut - s2413T <= 20 * 20, "not shut in within 20 s: " + how); ClaudeBodyTest.check(apart != 2427 && apart != 2430 || s2413No > 0 && s2413Shut - s2413No <= 20 * 3 && s2413Hits - s2413After - s2413NoHits <= 1, "the block refused at " + (s2413No - s2413T) / 20.0 + " s, shut in " + (s2413Shut - s2413No) / 20.0 + " s after it, hit " + (s2413Hits - s2413After - s2413NoHits) + " time(s) meanwhile: " + how); ClaudeBodyTest.check(s2413Hits <= 3, "hit " + s2413Hits + " times: " + how); ClaudeBodyTest.check(healed, "not healed behind his walls: " + how); if (apart == 2431) { com.claudemod.entity.life.DeathLog.reset(c); c.skillQueue.clear(); c.lastStep = null; ClaudeBodyTest.check(s2413Turned > 0, "setup: his plan never turned to the other pile: " + how); } ClaudeBodyTest.check(s2413Errand == 0, "his box half built, " + s2413Errand + " tick(s) off it for a drop or a walk: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        if (hungry) { how += ", out of it " + (s2413Out < 0 ? "never" : "at " + (s2413Out - s2413T) / 20.0 + " s"); ClaudeBodyTest.check(s2413Shut > 0, "never shut in: " + how); ClaudeBodyTest.check(s2413Out > 0, "still in his box, nothing to wait for: " + how); ClaudeBodyTest.check(stage[0] == 2417 || hp >= 16, "out before his food had healed him: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        if (fit) { ClaudeBodyTest.check(s2413Shut < 0, "shut himself in at 20 HP with a diamond sword and a shield: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        ClaudeBodyTest.check(s2413Shut > 0 && s2413Shut - s2413T <= 20 * 15, "not shut in within 15 s: " + how);
        ClaudeBodyTest.check(s2413Hits <= 1, "hit " + s2413Hits + " times: " + how); // (the first shot of a skeleton he hasn't seen yet; a second is the cave at his heels, live down to 1)
        ClaudeBodyTest.check(s2413After == 0, "hit in his own shut cell: " + how);
        ClaudeBodyTest.check(healed, "not healed to 14 in 60 s: " + how);
        ClaudeBodyTest.pass(stage, t, how);
        return true;
    }

    private static int s2434T, s2434Dry; private static float s2434Low;
    /** Stages 2434, 2435 (World 21's way out of the cave rehearsed 12-15, wip/reh-far-2.log and reh-far-4.log, drowned both times with a full pack of blocks on him).
     *  2434 (far-2, 13:19:13-13:19:28 at 373,52,-242): a cell of his own in the rock, the sand over him come down round his legs and the lake after it by the opening at his head, no air in sight; his trail's nearest open cell 44 under him, and "back the way he came, toward 381, 8, -247" stood him still in it 15 s. The opening shut, the water in his cell runs dry.
     *  2435 (far-4, 14:14:13-14:14:31 at 369,47,-238): a flooded way he dug, the air 6 cells back along it, rock over the next cell: he swam against that rock, his body half a block too high for the gap, 17 s.
     *  Both from air 119: his head in air with at most 2 HP lost, and full of breath, within 15 s. */
    static boolean st2434(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean cell = stage[0] == 2434; BlockPos o = new BlockPos(cell ? 61012 : 61212, 60, 52412);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, cell ? -50 : -8, -8), o.offset(14, 10, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            if (cell) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 4, -4), o.offset(6, 8, 4))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // the lake
                for (BlockPos q : BlockPos.betweenClosed(o.offset(8, -44, -6), o.offset(10, -42, -4))) level.setBlock(q, (q.getY() == o.getY() - 44 ? Blocks.WATER : Blocks.AIR).defaultBlockState(), 2 | 16); // the cave he came from, a pool in it
                level.setBlock(o.below(), Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); for (BlockPos q : new BlockPos[] {o, o.above(), o.offset(1, 1, 0)}) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); }
            else for (int[] q : new int[][] {{0, 0}, {0, 1}, {1, 1}, {1, 0}, {1, -1}, {2, 0}, {2, -1}, {3, -1}, {4, -1}, {5, 0}, {5, -1}, {6, 0}, {6, -1}, {7, 0}}) level.setBlock(o.offset(q[0], q[1], 0), (q[1] == 1 ? Blocks.AIR : Blocks.WATER).defaultBlockState(), 2 | 16); // his way, west to the air
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            var in = c.getInventory(); for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 21), new ItemStack(Items.COBBLED_DEEPSLATE, 14), new ItemStack(Items.TORCH, 14)}) in.add(x);
            return true; }
        if (t[0] == 30) { c.teleportTo(o.getX() + (cell ? 0.5 : 5.3), o.getY() - (cell ? 0 : 0.42), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(16); c.getFoodData().setFoodLevel(17); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            int[][] way = new int[cell ? 4 : 8][]; int n = 0; if (cell) for (int x = 8; x <= 10; x++) way[n++] = new int[] {-200 + n, o.getX() + x, o.getY() - 44, o.getZ() - 5}; else for (int[] q : new int[][] {{0, 0}, {1, 0}, {1, -1}, {2, -1}, {3, -1}, {4, -1}, {5, -1}}) way[n++] = new int[] {-200 + n, o.getX() + q[0], o.getY() + q[1], o.getZ()}; // the way he came (2434: all of it his own blocks since, but for the cave)
            way[n] = new int[] {-100, c.blockPosition().getX(), c.blockPosition().getY(), c.blockPosition().getZ()}; com.claudemod.entity.nav.Route.trailForTest(c, way);
            if (cell) level.setBlock(o, Blocks.SAND.defaultBlockState(), 3); if (cell) level.setBlock(o.offset(1, 2, 0), Blocks.AIR.defaultBlockState(), 3); if (cell) level.setBlock(o.offset(1, 3, 0), Blocks.AIR.defaultBlockState(), 3); // the lake comes in
            s2434T = -1; s2434Low = 16; s2434Dry = 0; return true; }
        if (t[0] < 30) return true;
        if (s2434T < 0) { if (!c.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) { if (t[0] > 30 + 20 * 10) ClaudeBodyTest.check(false, "setup: the water never came over his head (at " + c.position().subtract(o.getX(), o.getY(), o.getZ()) + ")"); c.setAirSupply(300); return true; } s2434T = t[0]; c.setAirSupply(119); }
        float hp = c.isAlive() ? c.getHealth() : 0; s2434Low = Math.min(s2434Low, hp); s2434Dry = c.getAirSupply() >= 280 ? s2434Dry + 1 : 0;
        if ((t[0] - s2434T) % 20 == 0) ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} air {} health {} pose {} doing {}", stage[0], (t[0] - s2434T) / 20, c.position().subtract(o.getX(), o.getY(), o.getZ()), c.getAirSupply(), hp, c.getPose(), c.currentTask);
        if (c.isAlive() && s2434Dry < 5 && t[0] - s2434T < 20 * 25) return true;
        boolean alive = c.isAlive(); int took = t[0] - s2434T; String how = took / 20.0 + " s, at " + c.position().subtract(o.getX(), o.getY(), o.getZ()) + ", air " + c.getAirSupply() + ", lowest health " + s2434Low + " of 16, doing " + c.currentTask; mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, cell ? -50 : -8, -8), o.offset(14, 10, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.hEnd(c, level, o); if (alive) c.setHealth(20); c.setAirSupply(300); c.getFoodData().setFoodLevel(20); com.claudemod.entity.nav.Route.forgetTrail(c);
        ClaudeBodyTest.check(alive, "drowned with blocks on him: " + how); ClaudeBodyTest.check(s2434Dry >= 5 && took <= 20 * 15 && s2434Low >= 14, "not back to air in 15 s at 2 HP at most: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
}
