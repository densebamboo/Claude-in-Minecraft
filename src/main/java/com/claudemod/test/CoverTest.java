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

/** Stages of ClaudeBodyTest's list in a class of their own: that one is at Java's limit of 65535 constants ("too many constants", 12-15). His cover down a cave, and the ways out of the ground. Another class of stages: package-private static boolean stN(stage, t, c, h, level, mock) in this package, a case for it in ClaudeBodyTest.stages494 (four or so constants each), its number in tools/gate_linux.sh. */
final class CoverTest {
    private CoverTest() {}

    /** Stages 2413, 2414 (World 21, the close at 00:30:29 12-15, wip/w21-0025-0031.log, and that moment rehearsed on a copy, wip/reh-main-*.log): down a deep cave at night with 5 HP, an iron chestplate and a wooden sword, an iron pickaxe and 64 cobblestone on him, a zombie 5 off, skeletons round the cave, no 1-wide gap near. "no cover: in the water", "cover out (a melee mob 4.0 off: the Zombie 4.0 off needs 6.0+, a hole 12+)", run after run through the cave, each waking more of it, hide after hide seen again: 5 -> 1. An expert runs to the wall, digs in and plugs it behind him, or walls himself in, timed against the zombie, and heals.
     *  2416 (the same cave, rehearsed 12-15 12:30:19 and 12:33:04): 20 HP, a diamond sword, a shield, iron on his head and chest, a zombie and a skeleton 8-9 off: a minute in a box is no answer, they are still outside after it; he fights or runs, never shut in, and lives through 30 s.
     *  2417, 2418 (rehearsed 12-15 12:49:22 on, boxed in at 16 HP, food 17, no meal but 14 rotten flesh: no health comes back under food 18, and he waited for it with no end): 2413 with food 17 and nothing to eat, his job 40 east through the rock: out of the box and on through the rock within 75 s; with rotten flesh: eaten, healed to 18, out within 120 s.
     *  2425-2428 (rehearsal clean-1, 14:53:04-14:53:24 12-15, dead 2 off his own box: raw iron in a wall's cell walked him out of it, the referee kept another open for his crafting table's notch, and the wait asked for that block 316 times, every tick, standing outside): 2413 with
     *  2425 every cell of the floor round him ruled open by the referee; 2426 raw iron falling into a wall's cell as he builds, and another job's walk and pickup put in front of it; 2427 a minecart in the lid's cell, 2430 in a side wall's: no block goes in there, the next cell shut within 3 s of that (2427 passed at 1.97 HP and then died at 22 s: six walls left for the lid, every other cell too late); 2431 his box half built as the first pile of his run is gone and its plan turned to the other: the box first; 2428 once shut in, a wall of it gone and ruled open and him 2 off outside.
     *  2475 (2430 red 3 of 7, 12-16 00:36-01:05: the zombie on the wall under that gap as the block was refused, its bite, the hole under him shut 19-20 ticks later and its next swing in before the lid, 3 -> 1; once a cell 14 off past the archers instead, 3 -> 0.5): 2430 on deepslate (his dig 15 ticks for 8: on stone the lid and that swing were a tick apart, either way round) with its zombie not there till the hole under him is his answer to the refusal and its dig in hand, then beside that gap at its height (sooner, his box still going up, the bite is a fight or a run by their prices, and four games of six passed on main that way): bitten once by it at most before he is shut in, and shut in within 3 s of the refusal.
     *  2482 (2430 red 2 of 4, 12-16 02:30:43 and 02:31:58: the zombie on him as his box went up, its bite and the gap's refusal in the same second: his cover lost in the air, "decided on landing" and never decided, a fight at 2 HP, shut in a cell 14 off 9 s later at 0.5 HP): 2430, a zombie set beside the gap as its block is asked for and its bite landed that tick: shut in within 3 s of the refusal all the same.
     *  2679 (the user 12-18, watching s1-362d: "he made this weird pattern encasing himself with logs? he should never use logs as scaffolding. if he needs to, make it into planks at least"): 2414's cave with 40 oak logs, 3 granite and an andesite on him: shut in with no log in his walls (rock first, then planks cut from his logs).
     *  2413: that kit, a cave 35 x 18, 6 high, the wall 6 off him; 2414: no pickaxe, 9 blocks of four kinds (3 of any one at most), 8 HP, the cave 3 high. Both: shut in on every side and over his head within 15 s, hit once at most, never in there, healed to 14 in 60 s. */
    private static int s2413Turned; private static int s2413Moved, s2413Errand, s2413No, s2413NoHits, s2413Bites, s2413AtGap; private static BlockPos s2413Gap; private static int s2413T = -1, s2413Shut, s2413Shot, s2413Draw, s2413Hits, s2413After; private static float s2413Hp, s2413Low; private static final java.util.List<net.minecraft.world.entity.Mob> s2413M = new java.util.ArrayList<>(); private static java.util.Random s2413Rng; private static BlockPos s2413Cell; private static int s2413Out;
    static boolean st2413(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean logs = stage[0] == 2679, mix = stage[0] == 2414 || logs, fit = stage[0] == 2416, hungry = stage[0] == 2417 || stage[0] == 2418; int apart = stage[0] >= 2425 && !logs ? stage[0] : 0; boolean gap = apart == 2427 || apart == 2430 || apart == 2475 || apart == 2482; BlockPos o = new BlockPos(53212 + 400 * (stage[0] - 2413), 60, 52412);
        if (t[0] == 1 || t[0] == 9 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (apart == 2431 && t[0] == 9 && !level.isPositionEntityTicking(o.offset(21, 0, 0))) { t[0] = 8; return true; } // (his far pile's chunk loaded first: in a batch he was in his box before it ticked, the pile read off its file and its things gone unseen)
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2413T = -1; s2413Moved = -1; s2413Errand = 0; s2413Turned = -1; s2413No = -1; s2413Bites = 0; s2413AtGap = -1; s2413Gap = null; s2413M.forEach(m -> m.discard()); s2413M.clear(); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(64), m -> !s2413M.contains(m))) m.discard(); // (his cave is dark: nothing else spawns in on him)
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -6, -18) /* (6 of rock under the floor: a hole in it has ground for "down 3, tunnel"; at 4 that read "no floor" from his hole and he held 300 s, stage 2418 12-16 02:25:35) */, o.offset(hungry ? 60 : 22, 11, 12))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, 0, -12), o.offset(14, mix ? 2 : 5, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave, 35 x 18
            if (apart == 2475) for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -3, -12), o.offset(14, -1, 5))) level.setBlock(q, Blocks.DEEPSLATE.defaultBlockState(), 2 | 16);
            for (BlockPos p : new BlockPos[] {o.offset(-2, 0, -6), o.offset(6, 0, -4), o.offset(-10, 0, 1)}) for (BlockPos q : BlockPos.betweenClosed(p, p.offset(1, 5, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // rock pillars, their shadows no cover for long
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(17160); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            var in = c.getInventory(); in.items.set(0, new ItemStack(Items.WOODEN_SWORD)); in.selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            if (logs) for (ItemStack x : new ItemStack[] {new ItemStack(Items.OAK_LOG, 40), new ItemStack(Items.GRANITE, 3), new ItemStack(Items.ANDESITE, 1), new ItemStack(Items.COOKED_COD, 5)}) in.add(x);
            else if (mix) for (ItemStack x : new ItemStack[] {new ItemStack(Items.SPRUCE_LOG, 3), new ItemStack(Items.SPRUCE_PLANKS, 3), new ItemStack(Items.GRANITE, 2), new ItemStack(Items.ANDESITE, 1), new ItemStack(Items.COOKED_COD, 5)}) in.add(x);
            else for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.SPRUCE_PLANKS, 5), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COOKED_SALMON), new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.STICK, 5)}) in.add(x);
            if (hungry) { in.clearOrCountMatchingItems(x -> x.is(Items.COOKED_COD) || x.is(Items.COOKED_SALMON), 64, c.inventoryMenu.getCraftSlots()); if (stage[0] == 2418) in.add(new ItemStack(Items.ROTTEN_FLESH, 14)); }
            if (fit) { in.items.set(0, new ItemStack(Items.DIAMOND_SWORD)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); }
            return true;
        }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(fit ? 20 : mix ? 8 : 5.33f); c.getFoodData().setFoodLevel(hungry ? 17 : 20); c.getFoodData().setSaturation(0); c.fallDistance = 0; s2413Cell = null; s2413Out = -1;
            BlockPos[] at = {o.offset(mix || fit ? -9 : -5, 0, 1), o.offset(-17, 0, 3), o.offset(-3, 0, -11), o.offset(-19, 0, -9)}; // a zombie on him, one further, a skeleton 12 off behind a pillar, one 21 off
            for (int k = apart == 2475 || apart == 2482 ? 1 : 0; k < 4; k++) { net.minecraft.world.entity.Mob m = k < 2 ? EntityType.ZOMBIE.create(level) : EntityType.SKELETON.create(level); m.moveTo(at[k].getX() + 0.5, at[k].getY(), at[k].getZ() + 0.5, -90, 0);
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
            if (apart == 2430 || apart == 2475 || apart == 2482) for (Task x : c.tasks) if (x instanceof Task.Place p && p.pos().getY() == o.getY() + 1) s2413Gap = p.pos(); // (the last side's head cell)
            if (gap) { var e = EntityType.MINECART.create(level); e.moveTo(s2413Gap.getX() + 0.5, s2413Gap.getY(), s2413Gap.getZ() + 0.5, 0, 0); e.setNoGravity(true); level.addFreshEntity(e); } }
        if (apart == 2426 && s2413Gap != null && s2413Shut < 0 && (c.currentTask instanceof Task.Pickup || c.currentTask instanceof Task.GoTo)) s2413Errand++;
        if (gap && s2413Gap != null && s2413No < 0 && s2413Shut < 0 && !(c.currentTask instanceof Task.Place p1 && p1.pos().equals(s2413Gap)) && c.tasks.stream().noneMatch(x -> x instanceof Task.Place p && p.pos().equals(s2413Gap))) { s2413No = t[0]; s2413NoHits = s2413Hits; } // (asked for and not in)
        if (apart == 2482 && s2413Gap != null && s2413AtGap < 0 && s2413Shut < 0 && c.currentTask instanceof Task.Place p2 && p2.pos().equals(s2413Gap)) { BlockPos fz = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()), zc = s2413Gap.offset(s2413Gap.getZ() - fz.getZ(), 0, s2413Gap.getX() - fz.getX()); level.setBlock(zc.below(), Blocks.STONE.defaultBlockState(), 3); // (where 2475's stands)
            var z = EntityType.ZOMBIE.create(level); z.moveTo(zc.getX() + 0.5, zc.getY(), zc.getZ() + 0.5, 0, 0); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2413M.add(0, z); s2413AtGap = t[0]; z.doHurtTarget(c);
            ClaudeMod.LOGGER.info("[Claude test] 2482: the block at {} asked for: a zombie beside that gap, its bite landed; he is at {} y {}, health {}, {} queued", s2413Gap.toShortString(), c.blockPosition().toShortString(), String.format("%.2f", c.getY()), c.getHealth(), c.tasks.size()); }
        if (apart == 2475 && s2413No > 0 && s2413AtGap < 0 && s2413Shut < 0 && c.currentTask instanceof Task.Break b0 && b0.pos().equals(BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()).below())) {
            { BlockPos fz = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()), zc = s2413Gap.offset(s2413Gap.getZ() - fz.getZ(), 0, s2413Gap.getX() - fz.getX()); level.setBlock(zc.below(), Blocks.STONE.defaultBlockState(), 3); // (beside the cart at the gap's height, a block under it, as it stood in the red games, [-1, 1, 1] of him: in the cart's own cell it pushed the cart into his lid's)
                var z = EntityType.ZOMBIE.create(level); z.moveTo(zc.getX() + 0.5, zc.getY(), zc.getZ() + 0.5, 0, 0); z.setPersistenceRequired(); level.addFreshEntity(z); z.setTarget(c); s2413M.add(0, z); s2413AtGap = t[0];
                ClaudeMod.LOGGER.info("[Claude test] 2475: the block at {} refused at {} s, his hole's dig in hand {} tick(s) on: a zombie beside that gap; he is at {} y {}, doing {}, {} queued", s2413Gap.toShortString(), (s2413No - s2413T) / 20.0, t[0] - s2413No, c.blockPosition().toShortString(), String.format("%.2f", c.getY()), c.currentTask, c.tasks.size()); } }
        if (apart == 2428 && s2413Moved < 0 && s2413Shut > 0 && t[0] == s2413Shut + 60) { s2413Moved = t[0]; for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos out = s2413Cell.relative(d, 2); if (!level.getBlockState(out).isAir() || !level.getBlockState(out.above()).isAir()) continue;
            for (int y = 0; y <= 1; y++) { level.setBlock(s2413Cell.relative(d).above(y), Blocks.AIR.defaultBlockState(), 3); com.claudemod.entity.life.Gate.rule(c, s2413Cell.relative(d).above(y), false, "his crafting table's notch"); }
            c.teleportTo(out.getX() + 0.5, out.getY(), out.getZ() + 0.5); s2413Shut = -1; s2413Cell = null; s2413Hits = s2413After = 0; s2413T = t[0]; break; } }
        if (apart == 2431 && s2413Turned > 0 && s2413Shut < 0 && !c.work.underCover()) s2413Errand++;
        s2413Draw = by == null ? 0 : s2413Draw + 1;
        if (by != null && s2413Draw >= 20 && t[0] - s2413Shot >= 40) { s2413Shot = t[0]; if (s2413Rng.nextBoolean()) c.hurt(level.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(level, by, new ItemStack(Items.ARROW), null), by), 4f); }
        float hp = c.isAlive() ? c.getHealth() : 0; if (hp < s2413Hp - 0.5f) { s2413Hits++; if (s2413Shut > 0) s2413After++; else if (s2413AtGap > 0 && c.getLastHurtByMob() == s2413M.get(0) && c.tickCount - c.getLastHurtByMobTimestamp() <= 1) { s2413Bites++; ClaudeMod.LOGGER.info("[Claude test] 2475: bite {} by it {} tick(s) after it came, him at y {} doing {}, it at {}", s2413Bites, t[0] - s2413AtGap, String.format("%.2f", c.getY()), c.currentTask, s2413M.get(0).position()); } } s2413Hp = hp; s2413Low = Math.min(s2413Low, hp);
        BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ()); int open = 0; // the cells round his body, and over his head
        for (BlockPos q : new BlockPos[] {f.north(), f.south(), f.east(), f.west(), f.above().north(), f.above().south(), f.above().east(), f.above().west(), f.above(2)}) if (!level.getBlockState(q).isCollisionShapeFullBlock(level, q)) open++;
        if (open == 0 && c.isAlive() && s2413Shut < 0) { s2413Shut = t[0]; s2413Cell = f; }
        if (s2413Cell != null && s2413Out < 0 && f.distSqr(s2413Cell) >= 4) s2413Out = t[0];
        if ((t[0] - s2413T) % 40 == 0) ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} health {} open sides {} doing {} | {}", stage[0], (t[0] - s2413T) / 20, f.subtract(o).toShortString(), hp, open, c.currentTask, s2413M.stream().map(m -> m.isAlive() ? m.blockPosition().subtract(o).toShortString() : "dead").toList());
        if (hungry && c.isAlive() && s2413Out < 0 && t[0] - s2413T < 20 * (stage[0] == 2418 ? 120 : 75)) return true;
        boolean healed = s2413Shut > 0 && hp >= 14 && t[0] - s2413Shut >= 20 * 8; // (and 8 s shut at least, them at his walls)
        if (!hungry && (fit ? c.isAlive() && s2413Shut < 0 && t[0] - s2413T < 20 * 30 : c.isAlive() && !healed && t[0] - s2413T < 20 * 60)) return true;
        boolean alive = c.isAlive(); String how = (t[0] - s2413T) / 20 + " s, at " + f.subtract(o).toShortString() + ", health " + hp + " (lowest " + s2413Low + "), shut in " + (s2413Shut < 0 ? "never" : "at " + (s2413Shut - s2413T) / 20.0 + " s") + ", hit " + s2413Hits + " time(s), " + s2413After + " of them shut in, " + open + " open side(s), doing " + c.currentTask;
        int logsPut = 0, planksPut = 0; if (logs) for (BlockPos q : BlockPos.betweenClosed(o.offset(-21, -1, -13), o.offset(15, 3, 6))) { if (level.getBlockState(q).is(net.minecraft.tags.BlockTags.LOGS)) logsPut++; if (level.getBlockState(q).is(net.minecraft.tags.BlockTags.PLANKS)) planksPut++; } // (the cave is stone and air: any wood in it is his)
        s2413M.forEach(m -> m.discard()); s2413M.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(64), x -> x instanceof net.minecraft.world.entity.item.ItemEntity || x instanceof net.minecraft.world.entity.vehicle.Minecart)) e.discard();
        ClaudeBodyTest.hEnd(c, level, o); c.work.forgetFight(); c.removeAllEffects(); if (apart > 0) com.claudemod.entity.life.Gate.reset(c); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0;
        ClaudeBodyTest.check(alive, "dead in the cave with a kit that shuts him in: " + how);
        if (apart > 0) { ClaudeBodyTest.check(apart != 2428 || s2413Moved > 0, "setup: never out of his box: " + how); ClaudeBodyTest.check(s2413Shut > 0 && s2413Shut - s2413T <= 20 * 20, "not shut in within 20 s: " + how); ClaudeBodyTest.check(apart != 2482 || s2413AtGap > 0, "setup: no bite as the gap's block was asked for: " + how); ClaudeBodyTest.check(apart != 2475 || s2413AtGap > 0 && s2413Bites <= 1, "the zombie at the gap of his box " + (s2413AtGap < 0 ? "never (no hole dug under him after the refusal)" : "from his hole's dig on") + ", the block refused at " + (s2413No - s2413T) / 20.0 + " s, bitten " + s2413Bites + " time(s) by it before he was shut in: " + how); ClaudeBodyTest.check(!gap || s2413No > 0 && s2413Shut - s2413No <= 20 * 3 && s2413Hits - s2413After - s2413NoHits <= 1, "the block refused at " + (s2413No - s2413T) / 20.0 + " s, shut in " + (s2413Shut - s2413No) / 20.0 + " s after it, hit " + (s2413Hits - s2413After - s2413NoHits) + " time(s) meanwhile: " + how); ClaudeBodyTest.check(s2413Hits <= 3, "hit " + s2413Hits + " times: " + how); ClaudeBodyTest.check(healed, "not healed behind his walls: " + how); if (apart == 2431) { com.claudemod.entity.life.DeathLog.reset(c); c.skillQueue.clear(); c.lastStep = null; ClaudeBodyTest.check(s2413Turned > 0, "setup: his plan never turned to the other pile: " + how); } ClaudeBodyTest.check(s2413Errand == 0, "his box half built, " + s2413Errand + " tick(s) off it for a drop or a walk: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        if (hungry) { how += ", out of it " + (s2413Out < 0 ? "never" : "at " + (s2413Out - s2413T) / 20.0 + " s"); ClaudeBodyTest.check(s2413Shut > 0, "never shut in: " + how); ClaudeBodyTest.check(s2413Out > 0, "still in his box, nothing to wait for: " + how); ClaudeBodyTest.check(stage[0] == 2417 || hp >= 16, "out before his food had healed him: " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
        if (logs) { how += ", " + logsPut + " log(s) and " + planksPut + " plank(s) put"; ClaudeBodyTest.check(s2413Shut > 0, "never shut in: " + how); ClaudeBodyTest.check(logsPut == 0, logsPut + " oak log(s) in his walls, 4 rock and 40 logs on him (a log is 4 planks, and a player never builds with them): " + how); ClaudeBodyTest.pass(stage, t, how); return true; }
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
    /** Stages 2420, 2421 (World 21 12-15, rehearsed from the close at 00:30:29, wip/reh-fix-3.log and reh-far-1-partial.log: 170 from his portal in a cave at night, "no legs" 18 times, ten blocks at a time through the mobs, back for his cover's blocks, a box again; the user: "digging straight up and pillaring under until he reaches the surface worst case").
     *  2420: a closed cave 66 under the land, no way out of it, at night, a zombie and a skeleton in it, 12 HP and his kit of then (an iron and a stone pickaxe, 64 cobblestone, a wooden sword, an iron chestplate), his walk to a spot on the land 40 off: up at the land (or held a few blocks under it till light) within 3 min, not hit once on his way up.
     *  2422, no cave, the shaft up from a closed cell (rehearsed 13:17-13:19, up under the water by his house, sand down on him, the lake after it, drowned; and 13:30:46-13:32:32, ten shafts a cell apart under it): as 2420, with a lake in the rock 20 over the cave, 17 x 13 round the column he goes up (rehearsed 14:09:10: a layer of gravel its bed, down past him with the water as he opened the cell under it, "no cell of dry rock beside him", 3 min of tunnels in the rock under it), none of it to be seen from below, and 8 of sand under the grass: up within 150 s, 4 HP at most lost on his way up.
     *  2429 (rehearsed 14:52:29: healed in his box, opened for one skeleton, three on him 34 s later, dead): 2420 with no walk queued, a wooden sword his only one, two piles of his in the Nether and the portal to them on the land over there (2438: nothing pending, his home there): healed in his box he goes up from inside it, never out among them: up within 4 min, not hit once from 18 HP on.
     *  2421: a cave 24 down with his own stairs out of it, his way down to a room 20 under the land 124 off known too: there by his own two ways within 90 s, no tunnel through 120 of rock. */
    private static boolean s2420Healed; private static int s2420T = -1, s2420Up, s2420Hits, s2420UpHits, s2420Dug; private static float s2420Hp; private static final java.util.List<net.minecraft.world.entity.Mob> s2420M = new java.util.ArrayList<>();
    static boolean st2420(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean shaft = stage[0] != 2421, wet = stage[0] == 2422, box = stage[0] == 2429 || stage[0] == 2438, bareList = stage[0] == 2438; BlockPos o = box ? new BlockPos(58412, 1, bareList ? 52812 : 52412) : wet ? new BlockPos(57612, 1, 52412) : shaft ? new BlockPos(55812, 1, 52412) : new BlockPos(56612, 44, 52412); int top = 67, ex = shaft ? 46 : 130; BlockPos to = shaft ? new BlockPos(o.getX() + (box ? 194 : 40) /* (as far as his portal was: 40 off, the rock straight there beats the shaft and the night over it, a wooden sword his only one) */, top + 1, o.getZ()) : o.offset(124, 4, 0); // (the land's grass at y 67)
        if (t[0] == 1 || t[0] % 10 == 0) for (int x = -32; x <= ex + 16; x += 48) { BlockPos q = o.offset(x, 0, 0); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 4, q); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2420T = -1; s2420M.forEach(m -> m.discard()); s2420M.clear(); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); s2420Healed = false; if (box) { com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); } }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 1) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(o).inflate(150, 90, 60), m -> !s2420M.contains(m))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - (shaft ? 14 : 34), o.getY() - 4, o.getZ() - (shaft ? 14 : 8)), new BlockPos(o.getX() + (shaft ? 14 : ex), top, o.getZ() + (shaft ? 14 : 8)))) level.setBlock(q, (q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : q.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState(), 2 | 16);
            if (shaft) for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() + 15, top - 2, o.getZ() - 8), new BlockPos(o.getX() + ex, top, o.getZ() + 8))) level.setBlock(q, (q.getY() == top ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2 | 16); // the land on to where he's going
            for (BlockPos q : wet ? BlockPos.betweenClosed(o.offset(4, 0, 0), o.offset(4, 1, 0)) : BlockPos.betweenClosed(o.offset(-6, 0, -4), o.offset(6, 3, 4))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // the cave (2422: the cell he shut himself in)
            if (wet) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 20, -6), o.offset(12, 24, 6))) level.setBlock(q, (q.getY() == o.getY() + 20 ? Blocks.GRAVEL : Blocks.WATER).defaultBlockState(), 2 | 16); // the lake in the rock, a layer of gravel its bed
                for (int x = 6; x <= 12; x++) for (int z = -6; z <= 6; z++) for (int y = 20 - (x - 4) / 2; y <= 20; y++) level.setBlock(o.offset(x, y, z), (y == 20 - (x - 4) / 2 ? Blocks.GRAVEL : Blocks.WATER).defaultBlockState(), 2 | 16); // deeper to the east, where the land he knows is
                for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 14, top - 8, o.getZ() - 14), new BlockPos(o.getX() + 14, top - 1, o.getZ() + 14))) level.setBlock(q, Blocks.SAND.defaultBlockState(), 2 | 16); }
            if (!shaft) { for (int k = 0; k <= top + 1 - o.getY(); k++) for (int y = 0; y <= 2; y++) level.setBlock(o.offset(-6 - k, k + y, 0), Blocks.AIR.defaultBlockState(), 2 | 16); // his stairs up west out of it
                for (int k = 0; k <= top + 1 - to.getY(); k++) for (int y = 0; y <= 2; y++) level.setBlock(to.offset(-k, k + y, 0), Blocks.AIR.defaultBlockState(), 2 | 16); } // and his way down to the far room, from the west too
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(shaft ? 18000 : 3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            var in = c.getInventory(); in.items.set(0, new ItemStack(Items.WOODEN_SWORD)); in.selected = 0; c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 5)}) in.add(x);
            return true;
        }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + (shaft ? 4.5 : 2.5), o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(shaft ? 12 : 20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(0); c.fallDistance = 0;
            if (shaft && !wet) for (int k = 0; k < 2; k++) { net.minecraft.world.entity.Mob m = k == 0 ? EntityType.ZOMBIE.create(level) : EntityType.SKELETON.create(level); m.moveTo(o.getX() - 5.5, o.getY(), o.getZ() + (k == 0 ? 2.5 : -2.5), -90, 0); if (k == 1) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); m.setPersistenceRequired(); level.addFreshEntity(m); m.setTarget(c); s2420M.add(m); }
            else if (!shaft) { java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = -4000; // his trail: down to the far room and back out (a while ago), then over the land and down his stairs into the cave
                for (int k = top + 1 - to.getY(); k >= 0; k--) rows.add(new int[] {n++, to.getX() - k, to.getY() + k, to.getZ()}); n += 500;
                for (int k = top + 1 - o.getY(); k >= 0; k--) rows.add(new int[] {n++, o.getX() - 6 - k, o.getY() + k, o.getZ()}); for (int x = -5; x <= 2; x++) rows.add(new int[] {n++, o.getX() + x, o.getY(), o.getZ()});
                com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][])); }
            c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); if (box) { c.setHealth(8); c.inventory.find(x -> x.is(Items.IRON_PICKAXE)).setDamageValue(28); /* (353 uses on him in all, as there) */ c.inventory.remove(x -> x.is(Items.SPRUCE_LOG), 99); /* (no stone sword made on the way: the wooden one is all he had, and the night is priced for it) */ var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos np = new BlockPos(to.getX() / 8, 60, to.getZ() / 8), pile = np.offset(30, 0, 0); com.claudemod.entity.life.PortalMap.note(c, "overworld", to, "him", "lit"); com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, np, "him", "lit"); if (bareList) { c.setRespawnPosition(level.dimension(), to, 0, true, false); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); }
                else for (int k = 0; k < 2; k++) { BlockPos p = pile.offset(0, 0, 33 * k); com.claudemod.entity.life.DeathLog.died(c, nl, p, java.util.stream.Stream.of(Items.DIAMOND_PICKAXE, Items.DIAMOND_SWORD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS).map(x -> new net.minecraft.world.entity.item.ItemEntity(nl, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, new ItemStack(x))).toList()); } /* (two sets, as lay there) */ }
            if (wet) { c.tasks.add(new Task.Shaft(o.offset(4, 0, 0), top + 1)); com.claudemod.entity.nav.Route.trailForTest(c, new int[][] {{-400, o.getX() + 14, top + 1, o.getZ() - 1}, {-399, o.getX() + 14, top + 1, o.getZ()}, {-398, o.getX() + 14, top + 1, o.getZ() + 1}}); } if (!box) c.tasks.add(new Task.GoTo(to, 2));
            s2420T = t[0]; s2420Up = -1; s2420Hits = 0; s2420UpHits = 0; s2420Hp = c.getHealth(); s2420Dug = 0;
            return true;
        }
        if (s2420T < 0) return true;
        if (box) { c.skillQueue.clear(); if (!s2420Healed && c.getHealth() >= 18) { s2420Healed = true; s2420Hits = s2420UpHits = 0; } }
        if (!box && t[0] % 40 == 0 && c.isAlive() && c.tasks.isEmpty() && c.currentTask == null) c.tasks.add(new Task.GoTo(to, 2)); // (his job again, as the skill asks for it)
        float hp = c.isAlive() ? c.getHealth() : 0; boolean up = c.getY() > o.getY() + 5; if (hp < s2420Hp - 0.5f) { s2420Hits++; if (up) s2420UpHits += wet ? Math.round(s2420Hp - hp) : 1; } s2420Hp = hp; BlockPos f = BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ());
        if (s2420Up < 0 && f.getY() >= top - 3) s2420Up = t[0];
        if ((t[0] - s2420T) % 100 == 0) ClaudeMod.LOGGER.info("[Claude test] {} {} s: at {} health {} doing {}, {} queued", stage[0], (t[0] - s2420T) / 20, f.subtract(o).toShortString(), hp, c.currentTask, c.tasks.size());
        boolean there = shaft ? s2420Up > 0 : c.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(to)) < 9; int max = wet ? 150 : box ? 240 : shaft ? 180 : 90;
        if (c.isAlive() && !there && t[0] - s2420T < 20 * max) return true;
        String how = (t[0] - s2420T) / 20 + " s, at " + f.subtract(o).toShortString() + " of the cave, health " + hp + ", up at the land " + (s2420Up < 0 ? "never" : "at " + (s2420Up - s2420T) / 20.0 + " s") + ", hit " + s2420Hits + " time(s), " + s2420UpHits + " of them on his way up, his route: " + com.claudemod.entity.nav.Route.lastWhy + ", doing " + c.currentTask; boolean alive = c.isAlive();
        s2420M.forEach(m -> m.discard()); s2420M.clear(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear();
        ClaudeBodyTest.hEnd(c, level, o); c.work.forgetFight(); c.removeAllEffects(); if (alive) c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; com.claudemod.entity.nav.Route.forgetTrail(c); if (box) { com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); if (bareList) c.setRespawnPosition(level.dimension(), null, 0, false, false); }
        ClaudeBodyTest.check(alive, "dead on his way out of the ground: " + how);
        ClaudeBodyTest.check(there, (shaft ? "not up at the land in " + max + " s with a pickaxe and 64 blocks: " : "not there in 90 s by the two ways he knows: ") + how);
        if (box) ClaudeBodyTest.check(s2420Healed && s2420Hits == 0, "hit after he had healed in his box: " + how);
        ClaudeBodyTest.check(s2420UpHits <= (wet ? 4 : 0), (wet ? s2420UpHits + " HP lost on his way up: " : "hit on his way up: ") + how);
        ClaudeBodyTest.pass(stage, t, how);
        return true;
    }

    /** Stage 2423 (rehearsed 12-15 13:27-13:38 from World 21's close at 00:30:29, wip/reh-far-3.log: up out of the cave at 13:32:39 with 1 meal, through the portal at 13:37:59 at hunger 17 with none, "collect porkchop x4" among 8 hoglins on the far side). Stage 1940's pile by a fortress, him just up out of the ground on his way to the portal, hunger 20, no meal, a rod on him and a pond beside him: food before the portal; asked for once and not got, on with the run. */
    private static int s2423Ate = -1;
    static boolean st2423(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(14100, 60, 9900), pile = o.offset(300, 3, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 900; c.prefs.put("stay_close", "no"); c.commandActive = false; com.claudemod.entity.life.DeathLog.reset(c); }
        if (t[0] > 1) c.nextPlanTick = c.tickCount + 20 * 900;
        if (t[0] > 4 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        if (t[0] == 10) {
            ClaudeBodyTest.flatBox(h); level.setDayTime(6000);
            c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            c.getInventory().add(new ItemStack(Items.IRON_SWORD)); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 40)); c.getInventory().add(new ItemStack(Items.COBBLED_DEEPSLATE, 4)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 19)); c.getInventory().add(new ItemStack(Items.SPRUCE_PLANKS, 1)); /* (what he carried live, wip/reh-far-3.log 13:32: cobble 40, deepslate 4, logs 19, planks 1: the furnace and its fuel on him, priced since stage 2692) */ c.playerGoal = "beat the ender dragon"; c.ironSetMade = true;
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null;
            com.claudemod.entity.life.Atlas.note(c, nl, "fortress", pile.offset(10, -3, 5));
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st -> new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, st);
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_PICKAXE)), at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.BLAZE_ROD, 1))));
            var dl = com.claudemod.entity.life.DeathLog.of(c); var d = dl.get(dl.size() - 1); d.threat = 3; d.hit = 8;
            c.getInventory().add(new ItemStack(Items.FISHING_ROD)); for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.WATER.defaultBlockState(), 2); // a pond by him, a rod on him
            BlockPos me = h.absolutePos(new BlockPos(8, 2, 8)); c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0;
        }
        BlockPos roof = h.absolutePos(new BlockPos(8, 5, 8));
        java.util.function.Predicate<com.claudemod.entity.life.Skills.Step> eats = s0 -> s0 != null && s0.skill().equals("obtain") && new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(s0.target()))).get(net.minecraft.core.component.DataComponents.FOOD) != null;
        if (t[0] == 20) {
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.getFoodData().setSaturation(5); c.skillQueue.clear(); c.tasks.clear(); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k); com.claudemod.director.Kit.forgetFoodAsk(c); s2423Ate = -1;
            for (BlockPos q : BlockPos.betweenClosed(roof.offset(-2, 0, -2), roof.offset(2, 0, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2);
            c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1)); c.tasks.add(new Task.Wait(400, false)); // on his way to the portal, the rock over him
        }
        if (t[0] == 60) for (BlockPos q : BlockPos.betweenClosed(roof.offset(-2, 0, -2), roof.offset(2, 0, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // and out of it
        if (t[0] > 60 && t[0] < 160 && s2423Ate < 0 && (eats.test(c.lastStep) || c.skillQueue.stream().anyMatch(eats))) s2423Ate = t[0] - 60;
        if (t[0] == 160 || t[0] > 60 && s2423Ate >= 0) {
            String up = c.lastStep + " / " + c.skillQueue; int ate = s2423Ate; c.skillQueue.clear(); c.tasks.clear(); c.lastStep = null; c.attempts.counters.remove("recoverGear");
            { Integer a0 = c.attempts.counters.get("runFoodAsk"); if (a0 != null) c.attempts.counters.put("runFoodAsk", a0 - 20 * 120); } /* (its try: 2 min among the hoglins and nothing got, as the rehearsal's "collect porkchop x4"; its time on the next ask's price since 12-20, stage 2764) */
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "recover_drops", "", 1); String after = c.skillQueue.toString(); boolean again = c.skillQueue.stream().anyMatch(eats); // asked and nothing got: on with the run
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.playerGoal = ""; c.ironSetMade = false; com.claudemod.entity.life.DeathLog.reset(c); for (String k : new String[] {"recoverGear", "runFoodAsk", "runUnder"}) c.attempts.counters.remove(k);
            for (int x = 3; x <= 9; x++) for (int z = 3; z <= 6; z++) for (int y = 0; y <= 1; y++) level.setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState(), 2);
            ClaudeBodyTest.check(ate >= 0, "up out of the ground on the run to his pile by a fortress, no meal on him, a rod and a pond by him: no food first (" + (up.length() > 300 ? up.substring(0, 300) : up) + ")");
            ClaudeBodyTest.check(!again, "its food asked for and not got: held up for it again (" + r + "; queue " + (after.length() > 300 ? after.substring(0, 300) : after) + ")");
            ClaudeBodyTest.pass(stage, t, "food before the portal " + ate + " ticks after he's up, then on with the run: " + (up.length() > 200 ? up.substring(0, 200) : up));
        }
        return true;
    }

    /** Stage 2424 (the user watching, rehearsed 12-15 14:33:29-14:34:52: stopped by the lake, "2 cell(s) aside", his pack full, up and out to his storage at 384,69,-250, the store done; then the shaft's own leftovers, a walk and two digs back at 371,52,-250, took him down again; "out at 371, 57, -250: 51 up" at the bottom of his own hole when the sand over him fell, the land at 63).
     *  A shaft started 12 under the land, then him up on the grass (the way another job took him) with the shaft's leftovers still queued and his walk on after them: never down again, on over the land. Then a shaft under 5 of sand: its end is at the land, not in the hole the sand left open over him. */
    private static int s2424Low, s2424T;
    static boolean st2424(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58412, 55, 52412); int top = 67; BlockPos to = new BlockPos(o.getX() + 24, top + 1, o.getZ()), sandy = o.offset(-12, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); s2424Low = 999; s2424T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -4, -10), new BlockPos(o.getX() + 30, top + 6, o.getZ() + 10))) { int y = q.getY(); level.setBlock(q, (y > top ? Blocks.AIR : y == top ? Blocks.GRASS_BLOCK : Math.abs(q.getX() - sandy.getX()) <= 3 && y >= top - 5 ? Blocks.SAND : Blocks.STONE).defaultBlockState(), 2 | 16); }
            for (BlockPos c0 : new BlockPos[] {o, sandy}) for (int y = 0; y <= 1; y++) level.setBlock(c0.above(y), Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-1, 4, -1), o.offset(1, 5, 1))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // a pocket of water over the first shaft: aside from it
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); var in = c.getInventory();
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_COD, 5)}) in.add(x); // (no torch: the sand falls through past him)
        }
        if (t[0] == 30) { c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.tasks.add(new Task.Shaft(o, top + 1)); c.tasks.add(new Task.GoTo(to, 2)); }
        if (t[0] > 32 && s2424T < 0 && (c.tasks.stream().anyMatch(x -> x instanceof Task.GoTo go && !go.pos().equals(to)) || t[0] == 300)) { ClaudeBodyTest.check(t[0] < 300, "setup: no way aside under way in 13 s (y " + c.getY() + ")"); s2424T = t[0]; c.teleportTo(o.getX() + 3.5, top + 1, o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } // up on the grass by another way, what the shaft queued still on his queue
        if (s2424T > 0 && t[0] > s2424T + 2 && t[0] < 1000) { s2424Low = Math.min(s2424Low, (int) Math.floor(c.getY()));
            if (c.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(to)) > 9 && t[0] < s2424T + 330) return true;
            ClaudeBodyTest.check(s2424Low >= top - 1, "up on the land with the shaft's leftovers queued: down again to y " + s2424Low + " (the land " + (top + 1) + "), " + (t[0] - s2424T) / 20 + " s, doing " + c.currentTask + " " + c.tasks.stream().limit(4).toList());
            ClaudeBodyTest.check(t[0] < s2424T + 330, "not on over the land to 24 off in 16 s: at " + c.blockPosition().toShortString() + " doing " + c.currentTask);
            t[0] = 1000; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; return true; }
        if (t[0] == 1010) { c.teleportTo(sandy.getX() + 0.5, sandy.getY(), sandy.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.tasks.clear(); c.currentTask = null; c.tasks.add(new Task.Shaft(sandy, top + 1)); }
        if (t[0] > 1015) { boolean going = c.currentTask instanceof Task.Shaft || c.tasks.stream().anyMatch(x -> x instanceof Task.Shaft);
            if (going && t[0] < 1010 + 20 * 60 && c.isAlive()) return true;
            String how = "ended at y " + c.getY() + ", the land " + (top + 1) + ", " + (t[0] - 1010) / 20 + " s, health " + c.getHealth(); c.tasks.clear(); ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.setHealth(20); com.claudemod.entity.nav.Route.forgetTrail(c);
            ClaudeBodyTest.check(c.getY() >= top - 0.1, "a hole of his own open to the sky, the sand over him fallen, called out: " + how);
            ClaudeBodyTest.pass(stage, t, "up once, on over the land, never down again (lowest y " + s2424Low + "); the sandy one " + how); }
        return true;
    }

    private static int s2432Cut, s2432Up; private static BlockPos s2432At; private static final java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> s2432Was = new java.util.HashMap<>();
    /** Stage 2432 (World 21 rehearsed 12-15 14:25:52-14:28:10, wip/reh-far-5.log: "to 385, 69, -252 under the ground: his own way down from 382, 71, -250 ~5 s (3 cells)", a fall he had made before his house had its roof; the roof stair cut, put back, cut again). His house with its roof on, his trail from before it was built with a fall through where its eave is now: he goes by the door and the roof stays whole. */
    static boolean st2432(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48300, 140, 41000); ClaudeBodyTest.s215Tick(t, c, level, mock, o);
        if (t[0] == 20) {
            var hb = ClaudeBodyTest.s216House(c, level, mock[0], o, "designed"); ClaudeBodyTest.check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.projectOrigin = hb.centre(); s2432Cut = 0; s2432Up = 0; s2432At = null; s2432Was.clear(); for (var e : hb.plan().entrySet()) if (!e.getValue().isAir()) s2432Was.put(e.getKey(), level.getBlockState(e.getKey()));
            var hm = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; BlockPos eave = null; net.minecraft.core.Direction side = null;
            for (BlockPos q : hb.cells().keySet()) { if (hb.roleAt(q) != com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR || q.getY() != hb.doorCell().getY() || !level.getBlockState(q).isAir() || !level.getBlockState(q.above()).isAir() || level.getHeight(hm, q.getX(), q.getZ()) - q.getY() < 5) continue; // (his room's floor, under the high of the roof)
                for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int k = 2; k <= 4; k++) { BlockPos e = q.relative(d, k), n = e.relative(d); int y = level.getHeight(hm, e.getX(), e.getZ()) - 1; if (hb.touches(e.atY(y)) && y - q.getY() <= 3 && level.getHeight(hm, n.getX(), n.getZ()) <= q.getY() && (s2432At == null || q.distSqr(hb.doorCell()) > s2432At.distSqr(hb.doorCell()))) { s2432At = q.immutable(); eave = e.atY(y); side = d; } } }
            ClaudeBodyTest.check(s2432At != null, "setup: no floor cell by a low eave in his room"); if (s2432At == null) return true;
            BlockPos over = s2432At.relative(side).atY(level.getHeight(hm, s2432At.relative(side).getX(), s2432At.relative(side).getZ())), out = eave.relative(side).atY(s2432At.getY()); // (on the roof beside his floor cell, and the foot of the wall under the eave; live 383, 74, -252 and 382, 68, -250)
            { BlockPos m = out.relative(side, 8); for (BlockPos q : BlockPos.betweenClosed(m.offset(-3, 0, -3), m.offset(3, 6, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 6; y++) level.setBlock(m.above(y), Blocks.AIR.defaultBlockState(), 2); BlockPos in = m.relative(side); level.setBlock(in, Blocks.AIR.defaultBlockState(), 2); level.setBlock(in.above(), Blocks.AIR.defaultBlockState(), 2); // (a hill, a hole down it and a cell off its foot, 6 under the grass: that one is under the ground, and the hole his way down)
                BlockPos lip = m.relative(side.getOpposite()).above(7); com.claudemod.entity.nav.Route.trailForTest(c, new int[][] {{-23999, lip.getX(), lip.getY(), lip.getZ()}, {-23990, m.getX(), m.getY(), m.getZ()}, {-23980, in.getX(), in.getY(), in.getZ()}}); var down = com.claudemod.entity.nav.WaysOut.downTo(c, level, in);
                ClaudeBodyTest.check(com.claudemod.entity.nav.Route.under(c, level, in) && down != null && down.get(0).equals(lip), "a cell 6 under a hill, his hole down to it: under the ground " + com.claudemod.entity.nav.Route.under(c, level, in) + ", his way down " + down); for (BlockPos q : BlockPos.betweenClosed(m.offset(-3, 0, -3), m.offset(3, 6, 3))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); com.claudemod.entity.nav.Route.forgetTrail(c); }
            com.claudemod.entity.nav.Route.trailForTest(c, new int[][] {{-23999, eave.getX(), eave.getY(), eave.getZ()}, {-23990, s2432At.getX(), s2432At.getY(), s2432At.getZ()}, {-20000, over.getX(), over.getY(), over.getZ()}, {-19990, s2432At.getX(), s2432At.getY(), s2432At.getZ()}}); // (two falls into the hole he dug for his floor, from before the roof was over it)
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.STONE_AXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
            c.teleportTo(level, out.getX() + 0.5, out.getY(), out.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.tasks.add(new Task.GoTo(s2432At, 0.6));
            { var l = com.claudemod.entity.life.TripPlan.leg(c, "overworld", over, "overworld", s2432At); ClaudeBodyTest.check(!l.how().startsWith("his trail"), "a trip timed down his old fall through the roof that's there now: " + l.how()); }
            ClaudeMod.LOGGER.info("[Claude test] stage 2432: {} door {}, him at {}, to {}, his old ways in by {} and {}", hb, hb.doorCell().toShortString(), out.toShortString(), s2432At.toShortString(), eave.toShortString(), over.toShortString()); return true; }
        if (t[0] < 22 || s2432At == null) return true;
        for (var e : s2432Was.entrySet()) if (!level.getBlockState(e.getKey()).is(e.getValue().getBlock())) { s2432Cut++; break; }
        if (c.onGround() && c.getY() > s2432At.getY() + 1.6 && c.house.touches(c.blockPosition().below())) s2432Up++; // (on his own roof or eave for a way in that's shut: the cut came from there)
        boolean in = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(s2432At)) < 1.2; if (!in && s2432Cut < 3 && t[0] < 20 + 20 * 40) return true;
        String how = (t[0] - 20) / 20.0 + " s, at " + c.blockPosition().subtract(c.house.doorCell()).toShortString() + " off his door, " + (s2432Cut > 0 ? "a block of his house gone" : "his house whole") + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.nav.Route.forgetTrail(c); BlockPos at = s2432At; s2432At = null; c.house = null;
        ClaudeBodyTest.check(s2432Cut == 0, "through his own roof or wall: " + how); ClaudeBodyTest.check(s2432Up == 0, "up on his own roof for a way in that's shut: " + s2432Up + " ticks, " + how); ClaudeBodyTest.check(in, "not inside in 40 s: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static BlockPos s2476To; private static int s2476Cut;
    /** Stage 2476 (World 21 rehearsed 12-16 01:20:19-01:21:19, wip/reh-trace-1.log: in his house, his pile's portal 179 off under the ground. "his own way down from 579, 73, -242 ~70 s (77 cells)", then "land plan 385, 69, -254 -> 579, 73, -242: 56 columns looked at, 0 ms (no way through found: as near as it gets)" and "Route gave no legs, the walker's alone": over to the grass above the portal, down another cave, 6 off it with no way on, and his run's first leg at 923 s. From the grass outside his door the same plan looked at 12817 columns and had its legs). The land plan's columns took a door for a wall: no plan left his house. In his house with its door shut, his own way down 26 off across the grass: the route has legs from in there, and he is out by his door and down it within 40 s, his house whole. */
    static boolean st2476(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48300, 140, 41400); ClaudeBodyTest.s215Tick(t, c, level, mock, o);
        if (t[0] == 20) {
            var hb = ClaudeBodyTest.s216House(c, level, mock[0], o, "designed"); ClaudeBodyTest.check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.projectOrigin = hb.centre(); s2476Cut = 0; s2476To = null; s2432Was.clear(); for (var e : hb.plan().entrySet()) if (!e.getValue().isAir()) s2432Was.put(e.getKey(), level.getBlockState(e.getKey()));
            BlockPos in0 = null; for (BlockPos q : hb.cells().keySet()) if (hb.roleAt(q) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR && q.getY() == hb.doorCell().getY() && level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && (in0 == null || q.distSqr(hb.doorCell()) > in0.distSqr(hb.doorCell()))) in0 = q.immutable(); // (his room's floor, furthest from his door)
            ClaudeBodyTest.check(in0 != null, "setup: no open floor cell in his room"); if (in0 == null) return true;
            net.minecraft.core.Direction side = net.minecraft.core.Direction.EAST; for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if ((in0.getX() - o.getX()) * d.getStepX() + (in0.getZ() - o.getZ()) * d.getStepZ() < (in0.getX() - o.getX()) * side.getStepX() + (in0.getZ() - o.getZ()) * side.getStepZ()) side = d; // (away from his cell: its mouth more than Route's 24 from him)
            BlockPos m = o.relative(side, 26), lip = m.relative(side.getOpposite()), foot = m.below(5), to = foot.relative(side); // rock under the grass there, a hole 5 down it and a cell off its foot: that one is under the ground, the hole his way down
            for (BlockPos q : BlockPos.betweenClosed(m.offset(-3, -8, -3), m.offset(3, -2, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2); for (int y = 1; y <= 5; y++) level.setBlock(m.below(y), Blocks.AIR.defaultBlockState(), 2); level.setBlock(to, Blocks.AIR.defaultBlockState(), 2); level.setBlock(to.above(), Blocks.AIR.defaultBlockState(), 2);
            com.claudemod.entity.nav.Route.trailForTest(c, new int[][] {{-23999, lip.getX(), lip.getY(), lip.getZ()}, {-23990, foot.getX(), foot.getY(), foot.getZ()}, {-23980, to.getX(), to.getY(), to.getZ()}}); var down = com.claudemod.entity.nav.WaysOut.downTo(c, level, to);
            ClaudeBodyTest.check(com.claudemod.entity.nav.Route.under(c, level, to) && down != null && down.get(0).equals(lip), "setup: a cell 5 under the grass, his hole down to it: under the ground " + com.claudemod.entity.nav.Route.under(c, level, to) + ", his way down " + down);
            c.teleportTo(level, in0.getX() + 0.5, in0.getY(), in0.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null;
            var legs = com.claudemod.entity.nav.Route.expand(c, level, to, 1.0); ClaudeMod.LOGGER.info("[Claude test] stage 2476: {} door {}, him at {} in it, to {} by his way down at {} ({} off): the route's legs {}", hb, hb.doorCell().toShortString(), in0.toShortString(), to.toShortString(), lip.toShortString(), (int) Math.sqrt(in0.distSqr(lip)), legs);
            ClaudeBodyTest.check(legs != null && !legs.isEmpty(), "in his house, his own way down " + (int) Math.sqrt(in0.distSqr(lip)) + " off across the grass: the route gave no legs (the land plan took his door for a wall)");
            s2476To = to; c.tasks.add(new Task.GoTo(to, 1.0)); return true; }
        if (t[0] < 22 || s2476To == null) return true;
        for (var e : s2432Was.entrySet()) if (!level.getBlockState(e.getKey()).is(e.getValue().getBlock())) { s2476Cut++; break; }
        boolean there = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(s2476To)) < 1.6; if (!there && s2476Cut < 3 && c.isAlive() && t[0] < 20 + 20 * 40) return true;
        String how = (t[0] - 20) / 20.0 + " s, at " + c.blockPosition().subtract(s2476To).toShortString() + " off it, health " + c.getHealth() + ", " + (s2476Cut > 0 ? "a block of his house gone" : "his house whole") + ", doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.nav.Route.forgetTrail(c); s2476To = null; c.house = null; c.setHealth(20);
        ClaudeBodyTest.check(s2476Cut == 0, "through his own wall or roof: " + how); ClaudeBodyTest.check(there, "not down his own way in 40 s: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static com.claudemod.entity.nav.WaysOut.Shaft s2479Mid;
    /** Stage 2479 (World 21 rehearsed 12-16 01:11-01:18, wip/reh-trace-1.log: his trip's first leg was "a shaft straight up" ~191-237 s by the cave's wall and "on toward it through the rock" ~566-661 s from its middle, the plan turned over with it every 5-10 s. The shaft search went 8 steps from his cell: no rock in that from the middle of a wide cave; speed-splits' 2468 shows the plan). Here: a cave 29 across and 4 high, 20 under the land, a pick on him, a look round: the search from its middle, 14 from every wall, and from 2 off its east wall: a column both times, the middle's time no more than the wall's and the walk to it. */
    static boolean st2479(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48300, 100, 41800); int top = o.getY() + 20;
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 900; if (t[0] < 10) return true;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -4, -20), o.offset(20, 20, 20))) level.setBlock(q, (q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, 0, -14), o.offset(14, 3, 14))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            ClaudeBodyTest.hStart(c, h, level, mock, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); s2479Mid = null; return true; }
        BlockPos at = t[0] <= 60 ? o : o.offset(12, 0, 0);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; if (c.position().distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5) > 0.25) { c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); } // (held where he stands)
        if (t[0] == 50 || t[0] == 90) com.claudemod.entity.life.CaveMap.lookRound(c, level);
        if (t[0] == 60) s2479Mid = com.claudemod.entity.nav.WaysOut.shaft(c, level);
        if (t[0] < 100) return true;
        var wall = com.claudemod.entity.nav.WaysOut.shaft(c, level); var mid = s2479Mid; s2479Mid = null;
        java.util.function.Function<com.claudemod.entity.nav.WaysOut.Shaft, String> say = s -> s == null ? "none" : "from " + s.stand().subtract(o).toShortString() + " into " + s.foot().subtract(o).toShortString() + " ~" + Math.round(s.s()) + " s (time ~" + Math.round(s.time()) + " s, " + s.digs() + " digs, " + s.seen() + " open)";
        String how = "from the middle " + say.apply(mid) + "; 2 off the wall " + say.apply(wall);
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -4, -20), o.offset(20, 20, 20))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.life.CaveMap.reset(c);
        ClaudeBodyTest.check(wall != null, "setup: no shaft priced 2 off the cave's wall: " + how); ClaudeBodyTest.check(mid != null, "no column found from the middle of the cave, 14 from every wall: " + how);
        ClaudeBodyTest.check(mid == null || wall == null || mid.seen() == 0 && mid.time() <= wall.time() + 14 * 0.25 + 10, "the middle's shaft dearer than the wall's and the walk to it, or up through the open cave: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    /** Stage 2445: held at a lip with a safe next step he sneaks on, but not where a hit would put him over it to his death (Day to Day 12-15): asked at a deep edge with nothing about, with a skeleton in sight of him, with it behind a wall and just hit, and over a fall he walks away from. */
    static boolean st2445(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 130, 53812); if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(12, 4, 4))) level.setBlock(q, (q.getY() < o.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2); ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(18000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); }
        if (t[0] >= 20 && t[0] <= 60) { c.tasks.clear(); c.currentTask = null; c.setHealth(20); c.setLastHurtByMob(null); c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, net.minecraft.world.phys.Vec3.atCenterOf(o.offset(8, 1, 0))); }
        if (t[0] == 40) { ClaudeBodyTest.check(!com.claudemod.entity.body.Controls.hitOffLip(c, 30), "nothing about, and the edge 30 up kept him from sneaking on"); var sk = EntityType.SKELETON.create(level); sk.setNoAi(true); sk.setPersistenceRequired(); sk.moveTo(o.getX() + 8.5, o.getY(), o.getZ() + 0.5, 90, 0); level.addFreshEntity(sk); }
        if (t[0] == 58) { ClaudeBodyTest.check(com.claudemod.entity.body.Controls.hitOffLip(c, 30), "a skeleton 8 off with a line to him, 30 down beside him: he'd sneak on"); ClaudeBodyTest.check(!com.claudemod.entity.body.Controls.hitOffLip(c, 5), "a fall of 5 at 20 HP held him too"); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(30))) if (m instanceof net.minecraft.world.entity.monster.Skeleton s) c.setLastHurtByMob(s); for (int y = 0; y < 4; y++) for (int z = -4; z <= 4; z++) level.setBlock(o.offset(4, y, z), Blocks.STONE.defaultBlockState(), 2); ClaudeBodyTest.check(com.claudemod.entity.body.Controls.hitOffLip(c, 30), "hit this tick from behind a wall: he'd sneak on"); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Skeleton.class, new net.minecraft.world.phys.AABB(o).inflate(30))) m.discard(); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, "sneaks on with nothing about and over a fall he walks away from; not in a skeleton's line, nor just hit, 30 up"); }
        return true;
    }

    private static BlockPos s2440To; private static int s2440T; private static double s2440Fast;
    /** Stage 2444: the same door, 6 off along the wall, the hole past the doorstep in his line: he comes up to it at a sprint and turns in, never over the lip. */
    /** Stage 2440 (World 21 rehearsed 12-15 20:14:50-20:16:58, wip/reh-live-1.log): his crafting table stood right outside his own door, beside a hole 5 deep; he took it up and stood in its place, a tenth of a block off the cell's middle on the side away from the hole. "stopped at the lip 390, 69, -258: 5 down", the door never opened, 2 min, the jobs dropped and begun again. Here: in through his own door from there, as a player would in two seconds. */
    static boolean st2440(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49800, 140, 41000); ClaudeBodyTest.s215Tick(t, c, level, mock, o);
        if (t[0] == 20) {
            s2440To = null; var hb = ClaudeBodyTest.s216House(c, level, mock[0], o, "designed"); ClaudeBodyTest.check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.projectOrigin = hb.centre(); BlockPos door = hb.doorCell(), front = door.relative(hb.facing); var side = hb.facing.getClockWise();
            for (BlockPos q : BlockPos.betweenClosed(front.relative(side, -3).below(8), front.relative(side, 3).relative(hb.facing, 3).below())) level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(front.relative(side), front.relative(side, 3).relative(hb.facing, 3).above(2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(front, front.relative(hb.facing, 3).above(2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(front.relative(side).below(5), front.relative(side, 3).relative(hb.facing, 3).below())) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); /* (the hole beside it) */
            for (BlockPos q : hb.cells().keySet()) if (hb.roleAt(q) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR && q.getY() == door.getY() && level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && Math.abs((q.getX() - door.getX()) * side.getStepX() + (q.getZ() - door.getZ()) * side.getStepZ()) >= 1 && q.distSqr(door) >= 9 /* (aside, as there: past a turn inside) */ && (s2440To == null || q.distSqr(door) < s2440To.distSqr(door))) s2440To = q.immutable();
            ClaudeBodyTest.check(s2440To != null, "setup: no free cell in his room"); if (s2440To == null) return true;
            { var ds = level.getBlockState(door); var open = ds.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true); boolean right = open.getCollisionShape(level, door).bounds().minX > 0.01 == side.getStepX() > 0; /* (its panel on the side away from the hole, as there) */ var hinge = net.minecraft.world.level.block.DoorBlock.HINGE; if (right) open = open.setValue(hinge, open.getValue(hinge) == net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT ? net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT : net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT);
                for (int k = 0; k <= 1; k++) level.setBlock(door.above(k), open.setValue(net.minecraft.world.level.block.DoorBlock.HALF, k == 0 ? net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER : net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2); }
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            if (stage[0] == 2444) { for (BlockPos q : BlockPos.betweenClosed(front.relative(side, -7).below(2), front.relative(side, -1).relative(hb.facing, 2).above(2))) level.setBlock(q, (q.getY() < front.getY() ? Blocks.DIRT : Blocks.AIR).defaultBlockState(), 2); BlockPos far = front.relative(side, -6); c.getFoodData().setFoodLevel(20); s2440Fast = 0; c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.tasks.add(new Task.GoTo(s2440To, 0.6)); s2440T = t[0]; return true; }
            c.teleportTo(level, front.getX() + 0.5 - 0.105 * side.getStepX() + 0.005 * hb.facing.getStepX(), front.getY(), front.getZ() + 0.5 - 0.105 * side.getStepZ() + 0.005 * hb.facing.getStepZ(), 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.tasks.add(new Task.GoTo(s2440To, 0.6)); s2440T = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2440: {} door {} {}, him at {}, the hole at {}, to {}", hb, door.toShortString(), level.getBlockState(door), c.position(), front.relative(side).toShortString(), s2440To.toShortString()); return true; }
        if (t[0] < 22 || s2440To == null) return true;
        s2440Fast = Math.max(s2440Fast, c.position().subtract(c.xo, c.yo, c.zo).horizontalDistance()); ClaudeBodyTest.check(c.getY() > c.house.doorCell().getY() - 0.6, "over the lip beside his door: at " + c.position().subtract(net.minecraft.world.phys.Vec3.atBottomCenterOf(c.house.doorCell())) + " off it, fastest " + String.format("%.2f", s2440Fast) + " a tick");
        boolean in = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(s2440To)) < 1.2; if (!in && t[0] - s2440T < 20 * 30) return true;
        BlockPos out = c.house.doorCell().relative(c.house.facing); if (in && t[0] - s2440T <= 20 * 4 && !s2440To.equals(out) && stage[0] == 2440) { ClaudeMod.LOGGER.info("[Claude test] stage 2440: in after {} s, and out again", (t[0] - s2440T) / 20.0); s2440To = out; s2440T = t[0]; c.tasks.clear(); c.tasks.add(new Task.GoTo(out, 0.6)); return true; }
        String how = (t[0] - s2440T) / 20.0 + " s, at " + c.position().subtract(net.minecraft.world.phys.Vec3.atBottomCenterOf(c.house.doorCell())) + " off his door, fastest " + String.format("%.2f", s2440Fast) + " a tick, doing " + c.currentTask;
        c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.house = null; s2440To = null;
        ClaudeBodyTest.check(in, "still not through his own door: " + how); ClaudeBodyTest.check(t[0] - s2440T <= 20 * 4, "through it, but not in 4 s: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int s2680T; private static float s2680Low;
    /** Stage 2680 (s1-362d on 362de223, 13:54:19 and 13:55:09-21: up his shafts, the gaps beside them patched from wallItems, biggest stack first: his 20 spruce logs over cobblestone 23, cobbled deepslate 19, andesite 13, diorite 17, granite 6 and dirt 7; 16 logs in rings at 512-514, 13, -305..-307 and 533-535, 33-41, -284..-286, booked "his build, it stays". The user: "he made this weird pattern encasing himself with logs? he should never use logs as scaffolding"; rock "weighed MUCH MUCH higher than wood").
     *  His shaft's foot at a tunnel's end, its mouth two gaps beside him, that pack with the cobblestone in two stacks: up and out, no log put anywhere. */
    static boolean st2680(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 67; BlockPos o = new BlockPos(58012, top - 12, 53812);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2680T = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -4, -10), o.offset(12, 20, 10))) level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, 0), o)) { level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); level.setBlock(q.above(), Blocks.AIR.defaultBlockState(), 2); } // (the tunnel he came in by, his shaft's foot at its end)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            var in = c.getInventory(); ItemStack[] pack = {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.SPRUCE_LOG, 20), new ItemStack(Items.COBBLESTONE, 12), new ItemStack(Items.COBBLESTONE, 11), new ItemStack(Items.COBBLED_DEEPSLATE, 19), new ItemStack(Items.DIORITE, 17), new ItemStack(Items.ANDESITE, 13), new ItemStack(Items.GRANITE, 6), new ItemStack(Items.DIRT, 7), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_COD, 8)};
            for (int k = 0; k < pack.length; k++) in.items.set(k, pack[k]); in.selected = 0;
            return true; }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            c.tasks.add(new Task.Shaft(o, top + 1)); s2680T = t[0]; s2680Low = 20; return true; }
        if (s2680T < 0) return true;
        s2680Low = Math.min(s2680Low, c.isAlive() ? c.getHealth() : 0); if (c.isAlive() && c.getY() < top - 1.2 && t[0] - s2680T < 20 * 60) return true;
        int logs = 0; java.util.Map<String, Integer> put = new java.util.TreeMap<>(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -4, -10), o.offset(12, 20, 10))) { var b = level.getBlockState(q); if (b.is(net.minecraft.tags.BlockTags.LOGS)) logs++; if (!b.isAir() && !b.is(Blocks.STONE) && !b.is(Blocks.DIRT) && !b.is(Blocks.GRASS_BLOCK)) put.merge(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(), 1, Integer::sum); } // (stone, dirt and grass the stage's own: anything else is his)
        String how = (t[0] - s2680T) / 20.0 + " s, at " + c.blockPosition().subtract(o).toShortString() + " of 12 up, health " + c.getHealth() + " (lowest " + s2680Low + "), put: " + put + ", doing " + c.currentTask; boolean alive = c.isAlive(), up = c.getY() >= top - 1.2;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c);
        ClaudeBodyTest.check(alive && up, "not up his shaft in 60 s: " + how);
        ClaudeBodyTest.check(logs == 0, logs + " spruce log(s) put round his shaft with 78 rock and 7 dirt on him: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }

    private static int s2691T;
    /** Stage 2691 (rehearsal s1-9f30 on 9f30f779, 17:42:05-17:46:48: up his shaft from 601, 36, -235 to the land at 72, water at 38-41 over a wide stretch under the land he had walked: "water in over his head ... 8 cell(s) aside in the rock, 8 lower to under the land he walked at 600, 72, -245, then on up" six times, each time 1-2 cells from the last, the shaft ended and dug again under the same water, 4.5 min). A water layer 3 up over a 17-wide stretch, the land he walked over its middle: out of the ground within 2 min, stopped by that water 3 times at most. */
    static boolean st2691(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 72; BlockPos o = new BlockPos(58412, top - 36, 54012);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2691T = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40, 50, 40))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -4, -24), o.offset(24, 40, 24))) level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 3, -8), o.offset(8, 5, 8))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // (the water layer over a 17-wide stretch, rock over it to the land)
            level.setBlock(o, Blocks.AIR.defaultBlockState(), 2); level.setBlock(o.above(), Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = -4000; for (int dx = -3; dx <= 3; dx++) rows.add(new int[] {n++, o.getX() + dx, top + 1, o.getZ() + 1}); com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][])); // (the land he walked, over the water's middle)
            c.tasks.add(new Task.Shaft(o, top + 1)); s2691T = t[0]; return true; }
        if (s2691T < 0) return true;
        boolean up = c.getY() >= top + 0.8; if (c.isAlive() && !up && t[0] - s2691T < 20 * 150) return true;
        int stops = com.claudemod.entity.nav.WaysOut.stopsForTest(c); double took = (t[0] - s2691T) / 20.0;
        String how = took + " s, at " + c.blockPosition().subtract(o).toShortString() + " of 36 up, " + stops + " stop(s) under the water, health " + c.getHealth() + ", doing " + c.currentTask;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c);
        ClaudeBodyTest.check(stops <= 3, stops + " stops under the same water: " + how);
        ClaudeBodyTest.check(up && took <= 120, "not out of the ground in 2 min: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int s2700T, s2700Dry;
    /** Stage 2700 (rehearsal s1-dd23 on dd239e24, 21:51:49-21:55:20: afloat in a water pocket at 505, 19, -196, 44 under the land, on his way home with the obsidian; ways.out "his own way there out ...; a shaft straight up, then over the land out (in the water: no rock to dig up from here ...); on toward it through the rock out (he's in Water ...): none he can take", "Route gave no legs, the walker's alone", walk after walk written off, 203 s in the water till a walk east cut the andesite beside him and he stepped into the wall). A pocket 3 deep, him at its east edge in the water, the rock beside him, his walk west over it to the land: out of the water into the rock within 30 s (a batch's server 27 s, alone 13 s; main never in 40). */
    static boolean st2700(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        int top = 74; BlockPos o = new BlockPos(58812, top - 44, 54412), goal = o.offset(-50, 45, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(goal), 2, goal); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2700T = -1; s2700Dry = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60, 60, 60))) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-56, -4, -10), o.offset(10, 48, 10))) level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, -2), o.offset(0, 2, 2))) level.setBlock(q, Blocks.WATER.defaultBlockState(), 2 | 16); // (the pocket, 3 deep, him at its east edge)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.COBBLESTONE, 30), new ItemStack(Items.OBSIDIAN, 10), new ItemStack(Items.TORCH, 29)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) {
            c.teleportTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            c.tasks.add(new Task.GoTo(goal, 2)); s2700T = t[0]; return true; }
        if (s2700T < 0) return true;
        boolean dry = level.getFluidState(BlockPos.containing(c.getX(), c.getY() + 0.2, c.getZ())).isEmpty() && c.onGround(); if (dry && s2700Dry < 0) s2700Dry = t[0];
        if (s2700Dry < 0 && c.isAlive() && t[0] - s2700T < 20 * 40) return true;
        String how = (s2700Dry < 0 ? "still in the water" : "out of the water at " + (s2700Dry - s2700T) / 20.0 + " s") + ", at " + c.blockPosition().subtract(o).toShortString() + ", air " + c.getAirSupply() + ", doing " + c.currentTask + ", queue " + c.tasks.size();
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); c.currentTask = null; ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.WaysOut.forgetStopsForTest(c); c.getInventory().clearContent();
        ClaudeBodyTest.check(s2700Dry > 0 && s2700Dry - s2700T <= 20 * 30, "afloat in a pocket under the ground, the rock beside him: not out of the water in 30 s: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    private static int s2441T; private static float s2441Hp; private static BlockPos s2441Dry;
    /** Stages 2441, 2442 (World 21 rehearsed 12-15 20:12:27-20:14:32, wip/reh-live-1.log): his shaft came up under the lake by his house, "4 cell(s) aside in the rock, 4 lower to under the land he walked at 366, 63, -250": that land was the ice on it, he'd walked over it. Five goes in 95 s, then 11 blocks swum in 3 s. 2441: the lake under ice, his tracks over the ice and, farther, on the land. 2442: no ice, 10 of water up to the air. Both: out within a player's time, the swim up taken, no land seen in the ice. */
    static boolean st2441(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean ice = stage[0] == 2441; int top = 67; BlockPos o = new BlockPos(57612, top - 23, ice ? 53212 : 53412), in = o.offset(4, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2441T = -1; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.life.CaveMap.reset(c); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60, 60, 60))) if (t[0] % 20 == 0) m.discard();
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 18, o.getY() - 4, o.getZ() - 14), new BlockPos(o.getX() + 26, top + 8, o.getZ() + 14))) level.setBlock(q, (q.getY() > top ? Blocks.AIR : q.getY() == top ? Blocks.GRASS_BLOCK : q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos(o.getX() - 6, top - 10, o.getZ() - 8), new BlockPos(o.getX() + 14, top, o.getZ() + 8))) level.setBlock(q, (q.getY() == top && ice ? Blocks.ICE : q.getY() == top ? Blocks.AIR : Blocks.WATER).defaultBlockState(), 2 | 16);
            level.setBlock(in, Blocks.AIR.defaultBlockState(), 2); level.setBlock(in.above(), Blocks.AIR.defaultBlockState(), 2);
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (ItemStack x : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(x);
            return true; }
        if (t[0] == 40) {
            c.teleportTo(in.getX() + 0.5, in.getY(), in.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.fallDistance = 0; c.tasks.clear(); c.currentTask = null; c.skillQueue.clear();
            java.util.List<int[]> rows = new java.util.ArrayList<>(); int n = -4000; for (int z = -2; z <= 2; z++) rows.add(new int[] {n++, o.getX() + 18, top + 1, o.getZ() + z}); if (ice) for (int x = 8; x >= 1; x--) rows.add(new int[] {n++, o.getX() + x, top + 1, o.getZ()});
            com.claudemod.entity.nav.Route.trailForTest(c, rows.toArray(new int[0][])); s2441Dry = com.claudemod.entity.nav.WaysOut.dryLand(c, level, in, 48);
            c.tasks.add(new Task.Shaft(in, top + 1)); s2441T = t[0]; s2441Hp = 20; return true; }
        if (s2441T < 0) return true;
        s2441Hp = Math.min(s2441Hp, c.isAlive() ? c.getHealth() : 0); if (c.isAlive() && c.getY() < top - 1.2 && t[0] - s2441T < 20 * 120) return true;
        String how = (t[0] - s2441T) / 20.0 + " s, at " + c.blockPosition().subtract(o).toShortString() + " of 23 up, health " + c.getHealth() + " (lowest " + s2441Hp + "), air " + c.getAirSupply() + ", doing " + c.currentTask; boolean alive = c.isAlive(), up = c.getY() >= top - 1.2; int took = t[0] - s2441T;
        mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL); c.tasks.clear(); ClaudeBodyTest.hEnd(c, level, o); com.claudemod.entity.nav.Route.forgetTrail(c);
        ClaudeBodyTest.check(alive && s2441Hp > 18, "hurt on his way up through the lake: " + how); ClaudeBodyTest.check(up && took <= 20 * 45, "not up in 45 s, 12 of rock and 10 of water: " + how); ClaudeBodyTest.check(s2441Dry != null && s2441Dry.getX() == o.getX() + 18, "the land he'd come up under: " + s2441Dry + ", the ice on the lake is none"); ClaudeBodyTest.pass(stage, t, how); return true;
    }

    /** Stage 2443 (World 21 rehearsed 12-15 20:11:05-20:11:38): at the foot of his shaft with 23 logs on him, "cleaning up: going back for his crafting_table at 374, 3, -246", 18 off through water with no way up to it, 33 s. Here: one down a cave 26 off by a bent way stays there, and one behind rock; one 3 off, or one on the grass 18 off, comes back up. */
    static boolean st2443(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57612, 30, 53612); if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 4, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        c.nextPlanTick = c.tickCount + 20 * 600; if (t[0] < 10 || t[0] > 10 && t[0] != 60) return true;
        if (t[0] == 10) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -2, -4), o.offset(24, 6, 20))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o, o.offset(10, 1, 0))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, 0), o.offset(10, 1, 16))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); // (a bent cave)
            ClaudeBodyTest.hStart(c, h, level, mock, o); level.setDayTime(3000); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 23)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); return true; }
        BlockPos grass = new BlockPos(o.getX() + 18, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, o.getX() + 18, o.getZ()), o.getZ()); String said = "";
        for (int k = 0; k < 4; k++) { BlockPos p = k == 0 ? o.offset(10, 0, 16) : k == 1 ? o.offset(3, 0, 0) : k == 2 ? grass : o.offset(0, 0, 5); BlockPos at = k == 2 ? grass.offset(-18, 0, 0).atY(level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, o.getX(), o.getZ())) : o;
            level.setBlock(p, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); com.claudemod.entity.life.Watchdog.teleported(c); c.setOnGround(true); c.tasks.clear(); c.currentTask = null; c.lastStep = null; c.planning = false; c.attempts.clear(); c.tablePlacedTick = -100000; c.tempStations.clear(); c.tempStations.add(p); c.setHealth(20);
            try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("pickUpTempStations", ClaudeEntity.class, ServerLevel.class); m.setAccessible(true); m.invoke(null, c, level); } catch (ReflectiveOperationException ex) { throw new RuntimeException(ex); }
            boolean goes = c.tasks.contains(new Task.Break(p)); said += (k == 0 ? "26 off round a cave's bend " : k == 1 ? ", 3 off " : k == 2 ? ", 18 off on the grass " : ", behind 4 of rock ") + (goes ? "back for it" : "left"); ClaudeBodyTest.check(goes == (k == 1 || k == 2), said); level.setBlock(p, Blocks.AIR.defaultBlockState(), 3); }
        c.tasks.clear(); c.tempStations.clear(); ClaudeBodyTest.hEnd(c, level, o); ClaudeBodyTest.pass(stage, t, said); return true;
    }

    private static boolean s2433Held; private static int s2433Out, s2433Cut; private static BlockPos s2433Foot; private static final java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> s2433Was = new java.util.HashMap<>();
    /** Stages 2433, 2436 (World 21 rehearsed 12-15 14:34:50, wip/reh-far-6.log: his shaft came out at 371, 57, -250, 4 off his house, cobblestone in the grass). 2433: shut in the rock 12 under his yard, a way out priced: the column is out past the yard. 2436: a shaft of his right under his house's floor: round it, never through it. Both: out, his house whole, the ground's own kind of block where he came up. */
    static boolean st2433(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        boolean under = stage[0] == 2436; BlockPos o = new BlockPos(under ? 49300 : 48800, 140, 41000); ClaudeBodyTest.s215Tick(t, c, level, mock, o);
        if (t[0] == 20) {
            var hb = ClaudeBodyTest.s216House(c, level, mock[0], o, "designed"); ClaudeBodyTest.check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.projectOrigin = hb.centre(); s2433Out = s2433Cut = 0; s2433Was.clear(); for (var e : hb.plan().entrySet()) if (!e.getValue().isAir()) s2433Was.put(e.getKey(), level.getBlockState(e.getKey()));
            int top = hb.doorCell().getY(); for (BlockPos q : BlockPos.betweenClosed(o.getX() - 28, top - 18, o.getZ() - 28, o.getX() + 28, top - 2, o.getZ() + 28)) if (!hb.touches(q)) level.setBlock(q, (q.getY() >= top - 3 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(o.getX() - 28, top - 1, o.getZ() - 28, o.getX() + 28, top - 1, o.getZ() + 28)) if (!hb.touches(q)) level.setBlock(q, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            int[] b = hb.box(); BlockPos foot = new BlockPos(under ? (b[0] + b[2]) / 2 : b[2] + 5, top - 13, (b[1] + b[3]) / 2); level.setBlock(foot, Blocks.AIR.defaultBlockState(), 3); level.setBlock(foot.above(), Blocks.AIR.defaultBlockState(), 3);
            c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 16)); com.claudemod.entity.nav.Route.forgetTrail(c);
            c.teleportTo(level, foot.getX() + 0.5, foot.getY(), foot.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear();
            if (under) c.tasks.add(new Task.Shaft(foot.immutable(), top)); else { var s = com.claudemod.entity.nav.WaysOut.shaft(c, level); ClaudeBodyTest.check(s != null, "no shaft priced from 12 under his yard"); if (s == null) return true;
                ClaudeBodyTest.check(hb.offBox(s.foot()) > 12, "the column he'd take comes up " + hb.offBox(s.foot()) + " off his house, in his yard: " + s); c.tasks.addAll(com.claudemod.entity.nav.WaysOut.intoShaft(c, s)); }
            s2433Foot = foot; ClaudeMod.LOGGER.info("[Claude test] stage {}: {}, him at {}, {} off it, queue {}", stage[0], hb, foot.toShortString(), hb.offBox(foot), c.tasks); return true; }
        if (t[0] < 22 || s2433Foot == null) return true;
        for (var e : s2433Was.entrySet()) if (!level.getBlockState(e.getKey()).is(e.getValue().getBlock())) { s2433Cut++; break; }
        int top = c.house.doorCell().getY(); boolean up = c.onGround() && c.getY() >= top - 0.1; if (up) s2433Out++;
        if (t[0] == 60) s2433Held = c.work.underCover();
        if (s2433Out < 20 && s2433Cut < 3 && t[0] < 20 + 20 * 120) return true;
        StringBuilder odd = new StringBuilder(); for (BlockPos q : BlockPos.betweenClosed(s2433Foot.offset(-26, 0, -26).atY(top - 1), s2433Foot.offset(26, 0, 26).atY(top))) if (Math.abs(q.getX() - o.getX()) <= 28 && Math.abs(q.getZ() - o.getZ()) <= 28 && !c.house.touches(q)) { var st = level.getBlockState(q); if (q.getY() == top - 1 ? !(st.is(net.minecraft.tags.BlockTags.DIRT) || st.isAir()) : st.is(Blocks.COBBLESTONE) || st.is(net.minecraft.tags.BlockTags.LOGS)) odd.append(' ').append(q.toShortString()).append(' ').append(st.getBlock().getName().getString()); }
        String how = (t[0] - 20) / 20.0 + " s, at " + c.blockPosition().toShortString() + ", " + c.house.offBox(c.blockPosition()) + " off his house, " + (s2433Cut > 0 ? "a block of it gone" : "it's whole") + ", showing in the grass:" + (odd.isEmpty() ? " nothing" : odd) + ", doing " + c.currentTask;
        boolean out = s2433Out > 0; int cut = s2433Cut; c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; s2433Foot = null; int off = c.house.offBox(c.blockPosition()); c.house = null;
        ClaudeBodyTest.check(cut == 0, "up through his own house: " + how); ClaudeBodyTest.check(out, "not out in 120 s: " + how); ClaudeBodyTest.check(under || off > 12, "out in his yard: " + how); ClaudeBodyTest.check(odd.isEmpty(), "his litter showing at the top: " + how); ClaudeBodyTest.check(s2433Held, "a trip's re-aim would have cleared the queue of the shaft he was in: " + how); ClaudeBodyTest.pass(stage, t, how); return true;
    }
}
