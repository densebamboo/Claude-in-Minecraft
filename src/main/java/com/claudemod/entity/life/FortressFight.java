package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Fortress fights the way an expert does them (patch_blaze_loot.py, live 2026-10-30 16:52-17:02): blazes and wither skeletons
 * from cover, the rods counted to the number asked, and the facts about the dragon-path mobs he deals with, exact.
 *
 * Blaze (vanilla BlazeAttackGoal, 1.21): only with him in its line of sight does its volley clock run: it glows (charged) for 60
 * ticks, then 3 small fireballs 6 ticks apart (5 damage and 5 s of fire each), then 100 ticks quiet. So a corner that breaks its
 * sight stops the volley, the glow he sees tells him when the shots come, a shield takes them, and the quiet 5 s are when he
 * closes in. It has 20 health: a diamond axe crit (13.5) and one more hit, an iron sword in 3 crits.
 * Wither skeleton: 2.4 tall, so it can't stand in a 2-high cell, and its reach is its box widened ~0.83 sideways only: from a
 * cell with no 2.4-high standing room on any of its 8 sides it can't touch him, and he hits it 2 cells off (his reach is 3).
 */
public final class FortressFight {
    private FortressFight() {}

    /** Where he fights from: cover (out of its sight / out of its reach), peek (one step out, in sight of it), what it's about. */
    public record Cover(BlockPos cover, BlockPos peek, BlockPos anchor, String kind, String how, int tick) {}

    private static Map<UUID, Cover> covers; // per bot (static: fields added live start null)
    private static Map<UUID, Cover> covers() { if (covers == null) covers = new HashMap<>(); return covers; }
    private static Map<UUID, long[]> nones; // per bot: {tick, his cell, blaze 1 / wither 0} of the last scan that found no cover (static: fields added live start null)
    private static Map<UUID, long[]> nones() { if (nones == null) nones = new HashMap<>(); return nones; }
    /** Cover scans run (for the stages). */
    public static int scans;
    private static Map<UUID, Integer> chargedSince; // per blaze: the tick he first saw it glow this volley
    private static Map<UUID, Integer> chargedSince() { if (chargedSince == null) chargedSince = new HashMap<>(); return chargedSince; }
    private static Map<UUID, Integer> riskSaid; // per bot: when the risk was said for this rod run
    private static Map<UUID, Integer> riskSaid() { if (riskSaid == null) riskSaid = new HashMap<>(); return riskSaid; }
    private static Map<UUID, int[]> runs; // per bot: {goal rods, passes with no rod gained, rods at the last pass, walks}
    private static Map<UUID, Integer> outOfReach; // when the blazes in view were last all out of his reach, with nothing to shoot them with (static: fields added live start null)
    private static Map<UUID, Integer> outOfReach() { if (outOfReach == null) outOfReach = new HashMap<>(); return outOfReach; }
    private static Map<UUID, int[]> runs() { if (runs == null) runs = new HashMap<>(); return runs; }
    private static Map<UUID, long[]> blazeLast; // per bot: {the cell, the tick} of the last blaze he saw, and the waits for the next since (static: fields added live start null)
    private static Map<UUID, long[]> blazeLast() { if (blazeLast == null) blazeLast = new HashMap<>(); return blazeLast; }
    /** Server ticks: his own tickCount starts again at 0 after a portal trip, and a time kept from before it read wrong. */
    private static java.util.Map<java.util.UUID, long[]> crowds; // {centre, until server tick}: a crowd he left to hunt elsewhere
    /** The crowd of blazes he left, while he keeps away from it, or null. */
    public static BlockPos crowdLeft(ClaudeEntity g) { if (crowds == null) return null; long[] c = crowds.get(g.getUUID()); return c == null || serverT(g) > c[1] ? null : BlockPos.of(c[0]); }
    private static Map<UUID, Object[]> walkStop; // (the blaze that last stopped his walk, and when: lazy, fields added live start null)
    /** Each tick: on a blaze_rods step, a walk off elsewhere (its end 32+ off, the blaze not there) with a blaze he knows of within 24 (seen or heard, not a crowd let be) stops, so the step weighs it; each blaze once in 30 s. D2D review 130724-84, live 13:03:28-13:05:42 11-12: "to the blaze spawner he found at 315, 63, 489 (581 off)", a blaze heard 14 off, the walk went on. Stage 1667. */
    public static void tick(ClaudeEntity g) {
        if (g.tickCount % 10 == 0 && g.currentTask instanceof Task.Attack at && g.level() instanceof ServerLevel lv0 && lv0.getEntity(at.target()) instanceof Blaze bz && bz.isAlive() && bz.getBoundingBox().minY > g.getY() + 3.2 && !rangedKit(g) && !bowNeeded(g, lv0)) { // the blaze he fights floats over his swing and he has no bow and arrows: the bow is what the rods want (D2D 11-12: 18 of 23 out-of-reach blaze fights with no working bow kit; noteBowNeeded had no caller since 11-10; stage 1669)
            noteBowNeeded(g, lv0); ClaudeMod.LOGGER.info("[Claude fight] the blaze {} up floats over his swing and he has no bow and arrows: a bow and arrows into the rods' kit (FortressFight.tick)", Math.round(bz.getY() - g.getY())); }
        if (g.tickCount % 10 != 0 || g.tasks.isEmpty() && g.currentTask == null || !(g.level() instanceof ServerLevel level)) return;
        var head = g.skillQueue.peekFirst(); if (head == null || !"blaze_rods".equals(head.skill())) return;
        BlockPos end = null; for (var t : g.tasks) { if (t instanceof Task.GoTo gt) end = gt.pos(); else if (!(t instanceof Task.Bore)) return; }
        if (g.currentTask != null) { if (g.currentTask instanceof Task.GoTo gt) { if (end == null) end = gt.pos(); } else if (!(g.currentTask instanceof Task.Bore)) return; }
        if (end != null && end.distSqr(g.blockPosition()) < 32 * 32) { /* a short look-walk: a blaze he hears and doesn't see is weighed here, the walk on into its view in the open against cover and letting it come (live 14:43:13-35 11-12, review 144447-79: "heard a Blaze 14 blocks off, not in sight", the walk went on over the open deck, 2 fireballs and their fire, 20 -> 11; stage 1672) */
            for (Blaze b : Perception.known(g, Blaze.class, g.getBoundingBox().inflate(24), Entity::isAlive)) {
                if (b.distanceTo(g) > 24 || Perception.seesNow(g, b) || byCrowd(g, b.blockPosition())) continue;
                if (walkStop == null) walkStop = new HashMap<>(); Object[] last = walkStop.get(g.getUUID());
                if (last != null && b.getUUID().equals(last[0]) && g.tickCount - (int) last[1] < 20 * 30) continue;
                walkStop.put(g.getUUID(), new Object[] {b.getUUID(), g.tickCount});
                double armor = g.getArmorValue(), tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), fb = Weights.w("blaze.fireball_hp", 5);
                double perB = fb * (1 - Math.min(20, Math.max(armor / 5, armor - fb / (2 + tough / 4))) / 25) + (g.hasEffect(MobEffects.FIRE_RESISTANCE) ? 0 : Weights.w("blaze.fire_hp", 3));
                double onHp = Weights.w("blaze.backout_exposed_s", 3) * Weights.w("blaze.shots_per_s", 0.6) * Weights.w("blaze.shot_hit_chance", 0.5) * perB; // (it sees him first, in the open, before he's back in cover: walking, no shield up)
                double walkOn = Decide.hpS(g, 0, onHp, perB);
                Cover cv = coverFor(g, level, b); double toCover = cv == null ? 0 : Math.sqrt(cv.cover().distSqr(g.blockPosition())) / Decide.sprint(), come = Math.min(Weights.w("blaze.come_wait_s_max", 15), b.distanceTo(g) / Weights.w("blaze.come_bps", 2));
                var pick = Decide.choose(g, "blaze.heard", "a blaze heard " + (int) b.distanceTo(g) + " off, not in view, his walk to " + end.toShortString(), true, List.of(
                    Decide.Option.of("walk on", walkOn, "into its view in the open, ~" + String.format("%.1f", onHp) + " HP before he's in cover"),
                    cv == null ? Decide.Option.out("cover, let it come", "no corner out of its sight near") : Decide.Option.of("cover, let it come", toCover + come, "to " + cv.cover().toShortString() + " (" + (int) Math.sqrt(cv.cover().distSqr(g.blockPosition())) + " off), ~" + (int) come + " s for it to come into view")));
                if (pick == null || !pick.name().startsWith("cover")) return;
                com.claudemod.mind.Job.cut(g, "a blaze " + (int) b.distanceTo(g) + " off, heard and not in view: the walk to " + end.toShortString() + " stopped, into cover at " + cv.cover().toShortString() + " to let it come");
                g.tasks.clear(); g.dropCurrent = true;
                if (!cv.cover().equals(g.blockPosition())) g.tasks.add(new Task.GoTo(cv.cover(), 0.5));
                g.tasks.add(new Task.Wait((int) (come * 20), false));
                ClaudeMod.LOGGER.info("[Claude fight] blaze_rods: a blaze heard {} off, not in view: his walk to {} stops, into cover at {} to let it come (FortressFight.tick)", (int) b.distanceTo(g), end.toShortString(), cv.cover().toShortString());
                return;
            }
            return;
        }
        if (end == null) return;
        for (Blaze b : Perception.known(g, Blaze.class, g.getBoundingBox().inflate(24), Entity::isAlive)) {
            if (b.distanceTo(g) > 24 || b.blockPosition().distSqr(end) < 24 * 24 || byCrowd(g, b.blockPosition())) continue;
            if (walkStop == null) walkStop = new HashMap<>(); Object[] last = walkStop.get(g.getUUID());
            if (last != null && b.getUUID().equals(last[0]) && g.tickCount - (int) last[1] < 20 * 30) continue;
            walkStop.put(g.getUUID(), new Object[] {b.getUUID(), g.tickCount});
            ClaudeMod.LOGGER.info("[Claude fight] blaze_rods: a blaze {} off ({}) on his walk to {}: the walk stops, the rods step weighs it (FortressFight.tick)", (int) b.distanceTo(g), Perception.seesNow(g, b) ? "in view" : "known, out of view", end.toShortString());
            com.claudemod.mind.Job.cut(g, "a blaze " + (int) b.distanceTo(g) + " off on the walk to " + end.toShortString() + ": it stopped there"); g.tasks.clear(); g.dropCurrent = true; return;
        }
    }
    /**
     * Of a fortress he has seen nothing but wall, nothing of it to stand on, and he's outside it: that's not looked in. 24 blocks on past it, the way he sees it from, once for each piece; what he sees from there is walked like any deck. (One brick at 59 49 57 at the end of his tunnel, "no part of the fortress i've seen left to look in" the second it was found: dragon run 07:55:03 12-22, stage 2032.) Null: there's deck to walk, or he has been past it.
     */
    private static BlockPos pastWall(ClaudeEntity g, ServerLevel level) {
        if (FortressScout.onFortress(g)) return null; BlockPos wall = null;
        for (var s : Perception.sightings(g)) { if (s.dim() != level.dimension() || !s.id().contains("fortress")) continue; boolean been = false; BlockPos near = null;
            for (BlockPos c : s.cells()) { if (level.isLoaded(c) && FortressScout.stand(level, c.above())) return null; been |= Math.abs(g.tickCount - g.attempts.counters.getOrDefault("fortressWall:" + c.asLong(), -20 * 600)) < 20 * 300; if (near == null || c.distSqr(g.blockPosition()) < near.distSqr(g.blockPosition())) near = c; }
            if (!been && near != null && (wall == null || near.distSqr(g.blockPosition()) < wall.distSqr(g.blockPosition()))) wall = near; }
        if (wall == null) return null; double dx = wall.getX() + 0.5 - g.getX(), dz = wall.getZ() + 0.5 - g.getZ(), d = Math.hypot(dx, dz); if (d < 0.5) return null;
        g.attempts.counters.put("fortressWall:" + wall.asLong(), g.tickCount); BlockPos to = BlockPos.containing(wall.getX() + 0.5 + dx / d * 24, g.getY(), wall.getZ() + 0.5 + dz / d * 24);
        ClaudeMod.LOGGER.info("[Claude fight] only the fortress's wall seen, at {}, nothing of it to stand on: on past it to {}, and a look from there (FortressFight.pastWall)", wall.toShortString(), to.toShortString()); return to;
    }
    /**
     * A blaze has shot him on the rods step's own way (its look along the deck, a wait, a step to a rod): that way is over and the step is asked again, with the blazes it was looking for in view: its pocket, the crowd let be, its cover, its fight. True: his tasks are dropped for it.
     * A fight of self-defence's own put the rest of the look behind it and armed itself again at each shot: 15 times in 2 min 44 s at the spawner, 38 fireballs on his shield, 3 blazes grown to 12, the step never asked (dragon run 08:00:15-08:02:59 12-22). Not where the step's own fight is queued already, nor on his way off a crowd.
     */
    public static boolean toStep(ClaudeEntity g, Blaze b) {
        var head = g.skillQueue.peekFirst(); if (head == null || !"blaze_rods".equals(head.skill()) || crowdLeft(g) != null || g.tasks.stream().anyMatch(t -> t instanceof Task.Attack || t instanceof Task.Pocket)) return false;
        noteBlaze(g, b.blockPosition()); String was = g.currentTask == null ? "nothing" : g.currentTask.getClass().getSimpleName();
        ClaudeMod.LOGGER.info("[Claude fight] blaze_rods: shot at by a blaze {} off (health {}), doing {}, {} task(s) queued: that way's over, the rods step weighs the blazes (FortressFight.toStep)", (int) b.distanceTo(g), (int) g.getHealth(), was, g.tasks.size());
        com.claudemod.mind.Job.cut(g, "a blaze " + (int) b.distanceTo(g) + " off shot at you: what you were on for the rods stopped there, the blazes first"); g.tasks.clear(); return true;
    }
    static boolean byCrowd(ClaudeEntity g, BlockPos p) { BlockPos c = crowdLeft(g); double r = Weights.w("blaze.crowd_keep_away_blocks", 32); return c != null && c.distSqr(p) <= r * r; }
    /** A cell to stand on about 40 off the crowd, out of their sight, the nearest to him; null: none. */
    static BlockPos awayFrom(ClaudeEntity g, ServerLevel level, BlockPos crowd, List<Blaze> them) {
        double r = Weights.w("blaze.crowd_leave_blocks", 40); BlockPos best = null; double bd = Double.MAX_VALUE;
        for (int a = 0; a < 48; a++) { double th = a * Math.PI / 24; for (int dy = -4; dy <= 4; dy++) { BlockPos q = BlockPos.containing(crowd.getX() + 0.5 + r * Math.cos(th), g.getY() + dy, crowd.getZ() + 0.5 + r * Math.sin(th));
            if (!level.isLoaded(q) || !stand(level, q)) continue; boolean seen = false; for (Blaze b : them) if (sees(level, b, q)) { seen = true; break; } if (seen) continue;
            double d = q.distSqr(g.blockPosition()); if (d < bd) { bd = d; best = q.immutable(); } } }
        return best;
    }
    public static void crowdForgetTest(ClaudeEntity g) { if (crowds != null) crowds.remove(g.getUUID()); }
    static long serverT(ClaudeEntity g) { return g.getServer() == null ? g.tickCount : g.getServer().getTickCount(); }
    /** A blaze seen at {@code at}: where their spawner or spawning ground is. */
    public static void noteBlaze(ClaudeEntity g, BlockPos at) { blazeLast().put(g.getUUID(), new long[] {at.asLong(), serverT(g), 0}); }

    public static void reset(ClaudeEntity g) { POCKET_BARREN.remove(g.getUUID()); covers().remove(g.getUUID()); nones().remove(g.getUUID()); runs().remove(g.getUUID()); riskSaid().remove(g.getUUID()); blazeLast().remove(g.getUUID()); BOW_NEEDED.remove(g.getUUID()); }

    private static java.util.Map<java.util.UUID, BlockPos> lastGap; // the last 2-high gap he fought a wither skeleton from (static: fields added live start null)
    public static boolean coverMob(Entity e) { return e instanceof Blaze || e instanceof WitherSkeleton; }

    // ------------------------------------------------------------------ geometry

    static Vec3 eyeOf(BlockPos feet) { return new Vec3(feet.getX() + 0.5, feet.getY() + 1.62, feet.getZ() + 0.5); }
    static boolean clear(ServerLevel level, Vec3 a, Vec3 b, Entity ctx) { return level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, ctx)).getType() == HitResult.Type.MISS; }
    static boolean open(ServerLevel level, BlockPos p) { return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty(); }
    static boolean floor(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty(); }
    /** He can stand there: floor, two open cells, no fire, no lava. */
    private static final Map<UUID, Integer> wideLook = new HashMap<>(); // (the wide search's last tick: once in 10 s)
    public static boolean stand(ServerLevel level, BlockPos feet) {
        return open(level, feet) && open(level, feet.above()) && floor(level, feet.below()) && !level.getBlockState(feet).is(BlockTags.FIRE)
                && !level.getBlockState(feet.below()).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK);
    }
    /** A 2.4-tall mob (a wither skeleton) stands there: floor and three open cells. */
    static boolean tall(ServerLevel level, BlockPos feet) { return floor(level, feet.below()) && open(level, feet) && open(level, feet.above()) && open(level, feet.above(2)); }
    /** No cell round it (its 8 sides, a step up, one or two down) where a wither skeleton stands: from here its sword can't reach him. */
    /** Hit by a wither skeleton's sword in the last second, standing in that cell: whatever its shape, it isn't keeping the sword out (D2D death 01:51:49 11-13: three 8.0 hits in the gap, "healing in cover" held through them). */
    private static java.util.Map<java.util.UUID, java.util.Map<Long, Integer>> swordCells; // cells a wither skeleton's sword reached him in, and when (static: fields added live start null)
    static boolean swordReached(ClaudeEntity g, BlockPos cell) { var m = swordCells == null ? null : swordCells.get(g.getUUID()); Integer at = m == null ? null : m.get(cell.asLong()); return at != null && g.tickCount - at < 20 * 60 && g.tickCount >= at; }
    static boolean swordIn(ClaudeEntity g, BlockPos cell) { return g.getLastHurtByMob() instanceof net.minecraft.world.entity.monster.WitherSkeleton && g.tickCount - g.getLastHurtByMobTimestamp() <= 20 && feet(g).equals(cell); }
    /** A melee mob with a way to him on foot as things stand (its own path finder): a wither skeleton stranded up on a fortress deck has none. */
    public static boolean reachesHim(net.minecraft.world.entity.Mob m, ClaudeEntity g) { var p = m.getNavigation().createPath(g, 1); return p == null || p.canReach(); } /* (no path asked, in the air or knocked back: a way as far as he knows, as way() reads it; stage 1065) */
    /** Where he believes the melee mobs he knows of (seen or heard) are: a wither skeleton, a magma cube, a hoglin, a neutral one only when angry at him; one with no way to him walks into no cover of his (World 21 live 21:23 12-14: one stranded 4 up on the deck vetoed every cover cell within 8 of it while the blazes shot him, "142 ... by a melee mob"; stage 2403). */
    static List<Vec3> meleeSpots(ClaudeEntity g, ServerLevel level, BlockPos at) { List<Vec3> out = new ArrayList<>();
        for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, new AABB(at).inflate(24), m -> m.isAlive() && (m instanceof net.minecraft.world.entity.monster.WitherSkeleton || m instanceof net.minecraft.world.entity.monster.Enemy && !(m instanceof net.minecraft.world.entity.monster.RangedAttackMob) && !(m instanceof Blaze) && !(m instanceof net.minecraft.world.entity.monster.Ghast) && !(m instanceof net.minecraft.world.entity.NeutralMob nm && !nm.isAngryAt(g))) && reachesHim(m, g))) { Vec3 v = Perception.believedAt(g, m); if (v != null) out.add(v); }
        return out; }
    /** A melee mob he knows of within cover.melee_clear_blocks of the cell: a corner out of the blazes' sight is no cover with one of those beside it, it walks in while he waits (D2D death-728, live 06:35:14 11-14: a corner picked 5 off a wither skeleton he'd just heard, two 8s in it, 14 -> 4; stage 1729). */
    static boolean meleeBy(List<Vec3> spots, BlockPos c) { double r = Weights.w("cover.melee_clear_blocks", 8); Vec3 v = Vec3.atBottomCenterOf(c); for (Vec3 m : spots) if (m.distanceTo(v) <= r) return true; return false; }
    static boolean witherSafe(ServerLevel level, BlockPos c) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = -2; dy <= 1; dy++) { /* (two down too: 2.4 tall, one standing two down beside the gap reaches his feet; D2D death 01:51:49 11-13, stage 1706) */ if (dx == 0 && dz == 0) continue; if (tall(level, c.offset(dx, dy, dz))) return false; }
        return true;
    }
    public static BlockPos feet(ClaudeEntity g) { return BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); }
    public static boolean at(ClaudeEntity g, BlockPos cell) {
        return cell != null && Math.abs(g.getX() - (cell.getX() + 0.5)) < 0.35 && Math.abs(g.getZ() - (cell.getZ() + 0.5)) < 0.35 && Math.abs(g.getY() - cell.getY()) < 0.6;
    }

    // ------------------------------------------------------------------ cover

    /** The cover for this fight: kept while it still works (out of the foes' sight / reach), else picked again. Null: none here. */
    public static Cover coverFor(ClaudeEntity g, ServerLevel level, LivingEntity foe) {
        Cover c = covers().get(g.getUUID());
        boolean blaze = foe instanceof Blaze;
        String kind = blaze ? "blaze" : "wither";
        if (c != null && c.kind().equals(kind) && g.tickCount - c.tick() < 20 * 20 && c.cover().closerThan(g.blockPosition(), 16) && stillGood(g, level, c, foe)) return c;
        if (c != null && c.kind().equals(kind) && g.tickCount - c.tick() < 20) return c; // (picked under a second ago: no re-scan every tick)
        { long[] nn = nones().get(g.getUUID()); if (nn != null && g.tickCount - nn[0] < 20 && g.tickCount >= nn[0] && nn[1] == g.blockPosition().asLong() && nn[2] == (blaze ? 1 : 0)) return null; } // (none from this cell under a second ago: no re-scan every tick either; live 00:07:47-00:08:23 11-10 walled in by the blazes, the scan and its walk plan 20 times a second, the server 10 s behind; stage 1292)
        scans++;
        c = blaze ? pickBlaze(g, level, foe) : pickWither(g, level, foe);
        if (c == null) { covers().remove(g.getUUID()); nones().put(g.getUUID(), new long[] {g.tickCount, g.blockPosition().asLong(), blaze ? 1 : 0}); return null; }
        nones().remove(g.getUUID());
        covers().put(g.getUUID(), c);
        if (!blaze) { if (lastGap == null) lastGap = new java.util.HashMap<>(); lastGap.put(g.getUUID(), c.cover()); }
        ClaudeMod.LOGGER.info("[Claude fight] cover for the {}: {} (FortressFight.coverFor)", foe.getType().getDescription().getString(), c.how());
        return c;
    }

    private static Map<UUID, Map<Long, Integer>> burnt; // per bot: blaze cover cells a fireball reached him in, and when (static: fields added live start null)
    private static Map<Long, Integer> burnt(ClaudeEntity g) { if (burnt == null) burnt = new HashMap<>(); return burnt.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); }
    /** A cell a fireball got him in within cover.hit_forget_s: no cover, whatever the sight lines say. */
    public static boolean burntCell(ClaudeEntity g, BlockPos c) { Integer t = burnt(g).get(c.asLong()); return t != null && g.tickCount - t >= 0 && g.tickCount - t < 20 * Weights.w("cover.hit_forget_s", 30); }

    /** A blaze's fireball hurt him: in his blaze cover, that cover failed him, so it's dropped and its cell left out of the next pick (D2D death 74, live 07:10:40-07:11:35 11-10 at 285,65,500: six fireballs in "cover cutting the sight of 5 blazes", re-picked every time, 20 -> 0; stage 1376). The shooter's eye, his spot and the sight model's answer go to the log. */
    public static void fireballHit(ClaudeEntity g, Entity fireball) {
        if (!(g.level() instanceof ServerLevel level)) return;
        Cover c = covers().get(g.getUUID());
        if (c == null || !c.kind().equals("blaze") || !at(g, c.cover())) return;
        Entity owner = fireball instanceof net.minecraft.world.entity.projectile.Projectile pr ? pr.getOwner() : null;
        int seeing = 0; for (Blaze b : level.getEntitiesOfClass(Blaze.class, new AABB(c.cover()).inflate(SHOT_RANGE), Entity::isAlive)) if (sees(level, b, c.cover())) seeing++;
        ClaudeMod.LOGGER.info("[Claude fight] fireball got him in cover at {}: he's at {}, the shot from {} (its blaze {}{}), the blaze's eye {}; the sight model: it sees the cell {}, he knows of {} blaze(s), {} within {} see the cell: cover dropped, the cell left out {} s (FortressFight.fireballHit)",
            c.cover().toShortString(), String.format("%.2f,%.2f,%.2f", g.getX(), g.getY(), g.getZ()), String.format("%.1f,%.1f,%.1f", fireball.getX(), fireball.getY(), fireball.getZ()),
            owner == null ? "gone" : owner.blockPosition().toShortString(), owner == null ? "" : String.format(", %.1f off", owner.distanceTo(g)),
            owner == null ? "?" : String.format("%.1f,%.1f,%.1f", owner.getEyePosition().x, owner.getEyePosition().y, owner.getEyePosition().z),
            owner instanceof LivingEntity lo ? String.valueOf(sees(level, lo, c.cover())) : "?", blazesNear(g, level, c.cover(), SHOT_RANGE).size(), seeing, SHOT_RANGE, (int) Weights.w("cover.hit_forget_s", 30));
        burnt(g).put(c.cover().asLong(), g.tickCount);
        covers().remove(g.getUUID()); nones().remove(g.getUUID());
    }

    static boolean stillGood(ClaudeEntity g, ServerLevel level, Cover c, LivingEntity foe) {
        if (!stand(level, c.cover())) return false;
        if (c.kind().equals("blaze") && (burntCell(g, c.cover()) || meleeBy(meleeSpots(g, level, c.cover()), c.cover()))) return false;
        if (c.kind().equals("wither")) { if (swordIn(g, c.cover())) { if (swordCells == null) swordCells = new java.util.HashMap<>(); swordCells.computeIfAbsent(g.getUUID(), k -> new java.util.HashMap<>()).put(c.cover().asLong(), g.tickCount); if (lastGap != null && c.cover().equals(lastGap.get(g.getUUID()))) lastGap.remove(g.getUUID()); ClaudeMod.LOGGER.info("[Claude fight] the gap at {} is no cover: the wither skeleton's sword reached him in it (FortressFight.stillGood)", c.cover().toShortString()); return false; } return witherSafe(level, c.cover()) && blazeSees(g, level, c.cover()) == null; }
        List<BlockPos> put = builds().get(g.getUUID()); if (put != null && !c.cover().equals(buildFor().get(g.getUUID()))) put = null;
        for (Blaze b : blazesNear(g, level, c.cover(), SHOT_RANGE)) if (sees(level, b, c.cover()) && (put == null || seenPast(level, b.getEyePosition(), c.cover(), put, g))) return false;
        return true;
    }

    /** A wither skeleton nearer the gap than he is and within 1.5 of the straight way there: the gap is past it, or null. */
    static net.minecraft.world.entity.monster.WitherSkeleton pastWither(ClaudeEntity g, ServerLevel level, BlockPos me, BlockPos gap) {
        Vec3 a = Vec3.atBottomCenterOf(me), b = Vec3.atBottomCenterOf(gap); Vec3 ab = b.subtract(a); double len2 = ab.x * ab.x + ab.z * ab.z;
        for (var w : level.getEntitiesOfClass(net.minecraft.world.entity.monster.WitherSkeleton.class, new AABB(me).inflate(16), Entity::isAlive)) {
            Vec3 p = w.position(); if (p.distanceToSqr(b) >= a.distanceToSqr(b)) continue;
            double f = len2 < 1e-6 ? 0 : Math.max(0, Math.min(1, ((p.x - a.x) * ab.x + (p.z - a.z) * ab.z) / len2));
            double dx = a.x + ab.x * f - p.x, dz = a.z + ab.z * f - p.z; if (dx * dx + dz * dz <= 1.5 * 1.5 && Math.abs(p.y - (a.y + ab.y * f)) <= 2.5) return w;
        }
        return null;
    }
    /** How far a blaze shoots: its follow range (vanilla 48), any it sees within that it fires on. Cover is out of sight of all of them (24 left the ones 27 off out: "healing in cover" under their fireballs, World 17 16:12 death 7; stage 1135). */
    public static final int SHOT_RANGE = 48;
    /** A blaze he knows of with sight of the cell, or null. */
    /** How many blazes in shot range see the cell. */
    public static int blazesSeeing(ClaudeEntity g, ServerLevel level, BlockPos cell) { int n = 0; for (Blaze b : blazesNear(g, level, cell, SHOT_RANGE)) if (sees(level, b, cell)) n++; return n; }
    static Blaze blazeSees(ClaudeEntity g, ServerLevel level, BlockPos cell) { for (Blaze b : blazesNear(g, level, cell, SHOT_RANGE)) if (sees(level, b, cell)) return b; return null; }

    /** The blazes about that he knows of: in his line of sight, or within 16 (their breathing and crackle carry), or already on his senses' record. The one list of the blazes that count: the cover scan here, and the fight's hold and its price (WorkGoal.knownBlazes). */
    public static List<Blaze> blazesNear(ClaudeEntity g, ServerLevel level, BlockPos at, int r) {
        java.util.Set<Blaze> known = new java.util.HashSet<>(Perception.known(g, Blaze.class, new AABB(at).inflate(r), Entity::isAlive));
        return level.getEntitiesOfClass(Blaze.class, new AABB(at).inflate(r), b -> b.isAlive() && (known.contains(b) || b.distanceTo(g) <= 16 || g.hasLineOfSight(b)));
    }
    /** The points of a player standing in the cell a shot can land on: his eyes, middle, feet and the four corners of the top of his head. A fireball flies straight: any clear line to his body is a hit (live 09:52:14 11-11, fight 29: one came in over a wall at 67.1, above his eyes at 66.6, "it sees the cell false"; stage 1494). */
    static Vec3[] body(BlockPos c) { double x = c.getX() + 0.5, y = c.getY(), z = c.getZ() + 0.5;
        return new Vec3[] {eyeOf(c), new Vec3(x, y + 0.9, z), new Vec3(x, y + 0.2, z), new Vec3(x - 0.25, y + 1.75, z - 0.25), new Vec3(x + 0.25, y + 1.75, z - 0.25), new Vec3(x - 0.25, y + 1.75, z + 0.25), new Vec3(x + 0.25, y + 1.75, z + 0.25)}; }
    public static boolean sees(ServerLevel level, LivingEntity mob, BlockPos cell) {
        Vec3 from = mob.getEyePosition();
        for (Vec3 p : body(cell)) if (clear(level, from, p, mob)) return true;
        return false;
    }

    /** A blaze spawner he can see (the blaze turning in the cage), or null. */
    public static BlockPos blazeSpawner(ClaudeEntity g, ServerLevel level, int r) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(g.blockPosition().offset(-r, -8, -r), g.blockPosition().offset(r, 8, r))) {
            if (!level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.SPAWNER)) continue;
            if (!(level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity sb)) continue;
            Entity shown = null; try { shown = sb.getSpawner().getOrCreateDisplayEntity(level, p); } catch (RuntimeException e) { }
            if (!(shown instanceof Blaze)) continue;
            if (!com.claudemod.director.ClaudeLife.canSee(g, level, p) && !com.claudemod.director.ClaudeLife.visibleBlock(g, level, p)) continue;
            double d = p.distSqr(g.blockPosition());
            if (d < bd) { bd = d; best = p.immutable(); }
        }
        if (best != null) Atlas.note(g, level, "blaze_spawner", best); // a player remembers where the spawner is (D2D review 45, live 13:47:54 11-11: none within 20, he walked unseen pieces 51 and 44 blocks before the spawner room he fought in; stage 1559)
        return best;
    }

    /**
     * Blazes: a standing cell none of them (nor the spawner's top) can see, with a step beside it that sees what he's fighting:
     * he waits in the corner, steps out to draw or strike, steps back in before the volley. Walls on more sides (a doorway's
     * jamb, a corner) and 4-12 off the spawner are better; the nearest of those he can walk to.
     */
    private static Map<UUID, List<BlockPos>> builds; // per bot: the blocks his built blaze cover wants (static: fields added live start null)
    private static Map<UUID, List<BlockPos>> builds() { if (builds == null) builds = new HashMap<>(); return builds; }
    private static Map<UUID, BlockPos> buildFor; // per bot: the cover cell those blocks are for
    private static Map<UUID, BlockPos> buildFor() { if (buildFor == null) buildFor = new HashMap<>(); return buildFor; }
    /** The blocks his blaze cover still wants put down (open cells), or an empty list: none, or the cover is found, not built. */
    public static List<BlockPos> unbuilt(ClaudeEntity g, ServerLevel level, Cover c) {
        List<BlockPos> put = builds().get(g.getUUID());
        if (put == null || c == null || !c.cover().equals(buildFor().get(g.getUUID()))) return List.of();
        List<BlockPos> out = new ArrayList<>(); for (BlockPos q : put) if (level.getBlockState(q).canBeReplaced()) out.add(q); return out;
    }
    /** What he walls with in the Nether, as WorkGoal.scaffoldBlock picks it there: cobblestone or deepslate first (ghast-proof), else netherrack or dirt. */
    public static net.minecraft.world.item.Item wallItem(ClaudeEntity g) { return wallItem(g, (int) Weights.w("blaze.cover_build_max", 8)); }
    private static final net.minecraft.world.item.Item[] WALLS = {Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.STONE, Items.DEEPSLATE, Items.BLACKSTONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF, Items.STONE_BRICKS, Items.POLISHED_BLACKSTONE, Items.POLISHED_BLACKSTONE_BRICKS, Items.NETHER_BRICKS, Items.NETHERRACK, Items.DIRT, Items.SOUL_SOIL, Items.SOUL_SAND, Items.MAGMA_BLOCK};
    /** The block for a wall of n: a ghast-proof one when he has n of it, else the kind he has most of (2 cobblestone and 112 netherrack: "too few blocks to wall in", ran in their sight and burned, live 17:05 11-11, D2D death 57; stage 1567). Counted over all his stacks. */
    public static net.minecraft.world.item.Item wallItem(ClaudeEntity g, int n) {
        net.minecraft.world.item.Item best = null; int bestN = 0;
        for (int i = 0; i < WALLS.length; i++) { final var it = WALLS[i]; int c = g.inventory.count(x -> x.is(it)); if (i <= 12 && c >= n) return it; if (c > bestN) { best = it; bestN = c; } }
        return best;
    }
    /** The pocket beside a blaze spawner, the way players farm one: a cell level with the cage and beside it, walled feet and head on its three other sides, roofed, the cell over the cage left open (the window) and capped, so a hole looks out over the cage: nothing gets in at him but through it, and what comes to it is in his reach, only the blazes in front of the window see him, and the fresh ones (within 4 of the cage) come to his sword. */
    public record Pocket(BlockPos cell, BlockPos window, List<BlockPos> walls) {}
    public static Pocket pocket(BlockPos sp, BlockPos cell) {
        Direction toCell = null; for (Direction e : Direction.Plane.HORIZONTAL) if (sp.relative(e).equals(cell)) toCell = e;
        if (toCell == null) return null;
        List<BlockPos> walls = new ArrayList<>(); walls.add(cell.below().immutable());
        for (Direction e : Direction.Plane.HORIZONTAL) if (e != toCell.getOpposite()) { walls.add(cell.relative(e).immutable()); walls.add(cell.relative(e).above().immutable()); }
        for (Direction e : Direction.Plane.HORIZONTAL) if (e.getAxis() != toCell.getAxis()) walls.add(cell.relative(e).above(2).immutable()); // (a block on each side wall's top: the roof goes against them, as a player props a roof; none had a face, and the pocket stayed open to the blazes over it, stage 1714)
        walls.add(cell.above(2).immutable()); // (the roof; no cap over the window: from inside he sees no face to set one against, 36 tries in a fight, stage 1714; a blaze or a wither skeleton up in the window is in his reach)
        return new Pocket(cell.immutable(), sp.above().immutable(), walls);
    }
    /** The pocket's walls still open, each a block to put, bottom up (each against the one under or beside it). */
    public static List<BlockPos> pocketOpen(ServerLevel level, Pocket p) { List<BlockPos> out = new ArrayList<>(); BlockPos roof = p.cell().above(2); boolean roofIn = !level.getBlockState(roof).getCollisionShape(level, roof).isEmpty();
        for (BlockPos q : p.walls()) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty() && !(roofIn && q.getY() == roof.getY())) out.add(q); // (a prop is only the roof's footing: with the roof in, none is wanted; from inside it has no face, ~30 tries in a fight, stage 1714)
        out.sort(java.util.Comparator.comparingInt(BlockPos::getY)); return out; }
    /** The pocket he stands in beside a spawner, its walls up but for two at most that he has the blocks for; null: none. By what stands there, not by a job of his: stopped, it's his cover still (stage 3040). */
    public static Pocket madePocket(ClaudeEntity g, ServerLevel level) {
        BlockPos me = feet(g);
        for (Direction e : Direction.Plane.HORIZONTAL) { if (!level.getBlockState(me.relative(e)).is(net.minecraft.world.level.block.Blocks.SPAWNER)) continue;
            Pocket p = pocket(me.relative(e), me); int open = pocketOpen(level, p).size(); if (open == 0 || open <= 2 && wallItem(g, open) != null) return p; }
        return null;
    }
    /** The pocket to make at this spawner: a cell beside the cage with room to stand, the cell over the cage open, every open wall cell one a block goes in; fewest blocks, then nearest him. Null: none. */
    public static Pocket pocketAt(ClaudeEntity g, ServerLevel level, BlockPos sp) {
        Pocket in = madePocket(g, level); if (in != null && in.window().below().equals(sp)) return in; // (his own, he stands in it: no way in wanted, its window shut or not; stage 3041)
        if (!level.getBlockState(sp.above()).getCollisionShape(level, sp.above()).isEmpty() && (com.claudemod.entity.nav.ActionPath.structureBlock(level, sp.above()) || level.getBlockState(sp.above()).getDestroySpeed(level, sp.above()) < 0)) return null; // (a block that isn't the fortress's over the cage is a window shut last time, mostly by himself "to go": he opens it from inside; stage 3059)
        Pocket best = null; double bs = Double.MAX_VALUE;
        for (Direction e : Direction.Plane.HORIZONTAL) { BlockPos c = sp.relative(e);
            if (!open(level, c) || !open(level, c.above())) continue;
            boolean door = open(level, c.above(2)) && open(level, sp.above(2)); /* (down off the cage top, its roof not in yet) */ for (Direction d : Direction.Plane.HORIZONTAL) if (!c.relative(d).equals(sp) && open(level, c.relative(d)) && open(level, c.relative(d).above())) door = true; // a way in on foot: a side open feet and head (walled behind him from inside), or the drop off the cage; walled all round and roofed, its only way in was through a fortress block kept intact, 3 min on the cage top burning (live 06:18 12-11, death 3; stage 1740)
            if (!door) continue;
            Pocket p = pocket(sp, c); List<BlockPos> put = pocketOpen(level, p); boolean ok = true;
            for (BlockPos q : put) if (!level.getBlockState(q).canBeReplaced()) { ok = false; break; }
            if (!ok) continue;
            double s = put.size() + Math.sqrt(c.distSqr(g.blockPosition())) * 0.3;
            if (s < bs) { bs = s; best = p; } }
        return best;
    }
    /** A cover his own walker reaches (no digging, a block put down where he has them); a way that puts one over lava is said, with the cells: D2D death-220 / Loops asked whether the cover at 326,61,497 (live 21:52:35 11-09) was reached only by bridging over the drop the bridge rule forbids under fire; the log there didn't show the way's acts, and no stage repro'd it (a 1-wide gap with lava 30 down: no way at all), so this says it next time. */
    static boolean reachNoLavaPut(ClaudeEntity g, ServerLevel level, BlockPos me, BlockPos c, int budget) {
        var p = com.claudemod.entity.nav.ActionPath.plan(g, level, me, c, 0.5, true, budget, com.claudemod.entity.nav.ActionPath.Mode.NO_DIG, null, 0);
        if (p == null) return false;
        List<BlockPos> hot = new ArrayList<>(); for (var a : p.acts()) if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Put put && overLava(level, put.pos())) hot.add(put.pos());
        if (!hot.isEmpty()) ClaudeMod.LOGGER.info("[Claude fight] the way to cover at {} puts {} block(s) over lava ({}), {} walk(s), {} put(s) in all: taken as it is (FortressFight.reachNoLavaPut)", c.toShortString(), hot.size(), hot.stream().map(BlockPos::toShortString).toList(), p.walks(), p.puts());
        return true;
    }
    /** Lava under the cell, down through open air (a fall into it). */
    static boolean overLava(ServerLevel level, BlockPos p) {
        for (int d = 0; d <= 48; d++) { BlockPos q = p.below(d); if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) return true; if (d > 0 && !level.getBlockState(q).getCollisionShape(level, q).isEmpty()) return false; }
        return false;
    }
    /** The cells along the line from a to b, in order (eighth-block steps). */
    static List<BlockPos> cellsOn(Vec3 a, Vec3 b) { List<BlockPos> out = new ArrayList<>(); int n = Math.max(1, (int) Math.ceil(a.distanceTo(b) * 8)); for (int i = 0; i <= n; i++) { BlockPos p = BlockPos.containing(a.lerp(b, i / (double) n)); if (out.isEmpty() || !out.get(out.size() - 1).equals(p)) out.add(p); } return out; }
    /** An eye still sees the cell (any point of his body: FortressFight.body) with the blocks of {@code put} standing, each a full block. */
    static boolean seenPast(ServerLevel level, Vec3 eye, BlockPos c, List<BlockPos> put, Entity ctx) {
        for (Vec3 p : body(c)) { if (!clear(level, eye, p, ctx)) continue; boolean cut = false; for (BlockPos q : cellsOn(p, eye)) if (put.contains(q)) { cut = true; break; } if (!cut) return true; }
        return false;
    }
    /**
     * Cover put up where there's none to find, as a player does on an open fortress bridge (live 04:39-04:48 11-09: "no cover from the
     * blazes ... 0 spots out of sight" the whole fight, 7 blazes, 20 -> 2; ~360 such lines against ~50 covers found, 11-07..09): a cell
     * near him, a block in each line of sight to it (the first cell out of his own two that the line crosses: a wall in front, a roof
     * when they're above), and a step beside it, clear of the blocks, that sees what he's fighting. Fewest blocks, then nearest.
     */
    /** A face to put a block in q against: a solid block beside it, or one of {@code up} (put there before it). */
    public static boolean faced(ServerLevel level, BlockPos q, List<BlockPos> up) { for (Direction d : Direction.values()) { BlockPos n = q.relative(d); if (up.contains(n) || !level.getBlockState(n).getCollisionShape(level, n).isEmpty()) return true; } return false; }
    private static String buildWhy = ""; // why the last buildBlaze built nothing (for the no-cover line)
    static Cover buildBlaze(ClaudeEntity g, ServerLevel level, List<Vec3> eyes, Vec3 anchor, int seen, BlockPos spawner, LivingEntity foe) {
        var item = wallItem(g); if (item == null || eyes.isEmpty()) { buildWhy = item == null ? "; no blocks to build with" : ""; return null; }
        int max = (int) Math.min(g.inventory.count(x -> x.is(item)), Weights.w("blaze.cover_build_max", 8));
        BlockPos me = feet(g); List<Vec3> melee = meleeSpots(g, level, me);
        record Cand(BlockPos c, BlockPos peek, List<BlockPos> put, double score) {}
        Cand best = null; int[] no = new int[6]; // why the cells were passed over: {can't stand / near the anchor, a line's first cell can't take a block, too many blocks, a block with no face, no peek, no walk}
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (int dy = -1; dy <= 1; dy++) {
            BlockPos c = me.offset(dx, dy, dz);
            if (!stand(level, c) || Math.sqrt(c.distToCenterSqr(anchor)) < 3.0 || burntCell(g, c) || meleeBy(melee, c)) { no[0]++; continue; }
            List<BlockPos> put = new ArrayList<>(); boolean ok = true;
            for (Vec3 e : eyes) {
                for (Vec3 p : body(c)) { // (every line a shot can take to him: a block in each)
                    if (!clear(level, e, p, g)) continue;
                    List<BlockPos> line = cellsOn(p, e); boolean cut = false; for (BlockPos q : line) if (put.contains(q)) { cut = true; break; } if (cut) continue;
                    BlockPos first = null; for (BlockPos q : line) if (!q.equals(c) && !q.equals(c.above())) { first = q; break; }
                    if (first == null || g.attempts.within(Attempts.Kind.PLACE, first, g.tickCount, 20 * 60) || !level.getBlockState(first).canBeReplaced() || !level.getFluidState(first).isEmpty() || !level.getEntitiesOfClass(LivingEntity.class, new AABB(first), x -> x != g).isEmpty()) { ok = false; break; }
                    put.add(first.immutable());
                }
                if (!ok) { no[1]++; break; }
                if (put.size() > max) { ok = false; no[2]++; break; }
            }
            if (!ok) continue;
            put.sort(java.util.Comparator.comparingInt(BlockPos::getY)); // (each against one under or beside it: bottom up)
            List<BlockPos> up = new ArrayList<>();
            for (BlockPos q : put) { // a block with nothing to go against gets one under it first (or beside it, on something), as a player props a roof
                if (up.contains(q)) continue;
                if (!faced(level, q, up)) { BlockPos prop = null;
                    for (BlockPos n : new BlockPos[] {q.below(), q.north(), q.south(), q.east(), q.west()}) if (!n.equals(c) && !n.equals(c.above()) && !up.contains(n) && level.getBlockState(n).canBeReplaced() && level.getFluidState(n).isEmpty() && faced(level, n, up)) { prop = n.immutable(); break; }
                    if (prop == null) { ok = false; break; } up.add(prop); }
                up.add(q); }
            if (ok && up.size() > max) { no[2]++; continue; }
            if (!ok) { no[3]++; continue; }
            BlockPos peek = null; double pd = Double.MAX_VALUE;
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos q = c.relative(d); if (up.contains(q) || up.contains(q.above()) || !stand(level, q) || !clear(level, eyeOf(q), anchor, g)) continue;
                boolean cut = false; for (BlockPos x : cellsOn(eyeOf(q), anchor)) if (up.contains(x)) { cut = true; break; } if (cut) continue;
                double qd = q.distToCenterSqr(anchor); if (qd < pd) { pd = qd; peek = q.immutable(); } }
            if (peek == null) { no[4]++; continue; }
            double score = up.size() * Weights.w("blaze.cover_block_weight", 1.0) + Math.sqrt(c.distSqr(me)) * 0.6 + Math.abs(Math.sqrt(c.distToCenterSqr(anchor)) - 7) * 0.2;
            if (best != null && best.score() <= score) continue;
            if (!c.equals(me) && !reachNoLavaPut(g, level, me, c, 400)) { no[5]++; continue; }
            best = new Cand(c.immutable(), peek, up, score);
        }
        if (best == null) { buildWhy = "; none to build with " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath() + ": " + no[0] + " no standing/by the anchor/by a melee mob, " + no[1] + " a line's cell can't take a block, " + no[2] + " over " + max + " blocks, " + no[3] + " a block with no face, " + no[4] + " no peek, " + no[5] + " no walk"; return null; }
        builds().put(g.getUUID(), best.put()); buildFor().put(g.getUUID(), best.c());
        return new Cover(best.c(), best.peek(), spawner != null ? spawner : foe.blockPosition(), "blaze",
                "to build: " + best.put().size() + " " /* (a plan, its puts when he's there: "built" read as cover in place, D2D death 04:54:09 11-13, 8 claims in 18 s, none put) */ + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath() + " at " + best.c().toShortString() + " cutting the sight of " + seen + " blaze(s)" + (spawner != null ? " and the spawner at " + spawner.toShortString() : "") + " (no cover to find here), stepping out to " + best.peek().toShortString(), g.tickCount);
    }
    /** The solid cells in the line from his eyes to a blaze's: at most 3, the first in his reach, each soft (netherrack, soul soil...), no fortress block, no lava beside any; null when that's no window to cut. */
    static List<BlockPos> windowTo(ServerLevel level, ClaudeEntity g, Blaze b) {
        Vec3 a = g.getEyePosition(), e = b.getEyePosition(); List<BlockPos> cells = new ArrayList<>(); int n = (int) Math.ceil(a.distanceTo(e) * 4);
        for (int i = 1; i < n; i++) { BlockPos p = BlockPos.containing(a.lerp(e, i / (double) n)); if (cells.contains(p)) continue;
            var st = level.getBlockState(p); if (st.getCollisionShape(level, p).isEmpty()) continue;
            float hard = st.getDestroySpeed(level, p);
            if (cells.size() >= 3 || hard < 0 || hard > com.claudemod.entity.life.Weights.w("blaze.window_hardness", 1.5) || st.hasBlockEntity() || com.claudemod.entity.nav.ActionPath.structureBlock(level, p)) return null;
            if (cells.isEmpty() && Vec3.atCenterOf(p).distanceTo(a) > 4.5) return null;
            for (Direction d : Direction.values()) if (level.getFluidState(p.relative(d)).is(net.minecraft.tags.FluidTags.LAVA)) return null;
            cells.add(p.immutable()); }
        return cells.isEmpty() ? null : cells;
    }
    static Cover pickBlaze(ClaudeEntity g, ServerLevel level, LivingEntity foe) {
        BlockPos spawner = blazeSpawner(g, level, 20);
        List<Vec3> eyes = new ArrayList<>(); List<Blaze> bl = blazesNear(g, level, g.blockPosition(), SHOT_RANGE); if (foe instanceof Blaze b0 && !bl.contains(b0)) bl.add(b0);
        for (Blaze b : bl) eyes.add(b.getEyePosition());
        if (spawner != null && open(level, spawner.above())) eyes.add(Vec3.atCenterOf(spawner.above()));
        Vec3 anchor = spawner != null ? Vec3.atCenterOf(spawner.above()) : foe.getEyePosition();
        BlockPos me = feet(g); List<Vec3> melee = meleeSpots(g, level, me); int byMelee = 0;
        record Cand(BlockPos c, BlockPos peek, double score, int walls, double da) {}
        List<Cand> cands = new ArrayList<>(); int reach = 10, far = (int) Weights.w("blaze.cover_reach_far", 16);
        for (int ring = 0; ring < 2; ring++) { // (within 10, then, none there and nothing to build with, on out to 16: the corner past a wall's far end 13 off, "no cover from the blazes within 10" and a fight priced in the open, stage 2575)
        if (ring == 1) { Cover built = buildBlaze(g, level, eyes, anchor, bl.size(), spawner, foe); if (built != null) return built; cands.clear(); reach = far; }
        for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) for (int dy = -3; dy <= 3; dy++) {
            if (ring == 1 && (Math.max(Math.abs(dx), Math.abs(dz)) <= 10 || dx * dx + dz * dz >= reach * reach)) continue; // (the near ring was looked at; past 16 coverFor drops a cover as too far)
            BlockPos c = me.offset(dx, dy, dz);
            if (!stand(level, c) || burntCell(g, c)) continue;
            double da = Math.sqrt(c.distToCenterSqr(anchor));
            if (da < 3.0 || da > 18) continue;
            boolean seen = false; for (Vec3 e : eyes) { for (Vec3 p : body(c)) if (clear(level, e, p, g)) { seen = true; break; } if (seen) break; } // (any point of him: FortressFight.body)
            if (seen) continue;
            BlockPos peek = null; double pd = Double.MAX_VALUE;
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos q = c.relative(d); if (!stand(level, q) || !clear(level, eyeOf(q), anchor, g)) continue; double qd = q.distToCenterSqr(anchor); if (qd < pd) { pd = qd; peek = q; } }
            if (peek == null) continue;
            if (meleeBy(melee, c)) { byMelee++; continue; }
            int walls = 0; for (Direction d : Direction.Plane.HORIZONTAL) if (!open(level, c.relative(d).above())) walls++;
            cands.add(new Cand(c.immutable(), peek.immutable(), Math.sqrt(c.distSqr(me)) * 0.6 + Math.abs(da - 7) * 0.5 - walls * 1.5, walls, da));
        }
        cands.sort(java.util.Comparator.comparingDouble(Cand::score));
        for (int i = 0; i < Math.min(12, cands.size()); i++) {
            Cand k = cands.get(i);
            // reached by his own walker (no digging, a block put down where he has them), not vanilla's: live 17:37 11-07 "12 spots out of sight, none walkable" with 4 blazes on him, every spot refused by createPath
            if (!k.c().equals(me) && !reachNoLavaPut(g, level, me, k.c(), 800)) continue;
            builds().remove(g.getUUID()); buildFor().remove(g.getUUID());
            String shape = k.walls() >= 3 ? "a nook" : k.walls() == 2 ? "a doorway's side" : "a corner";
            return new Cover(k.c(), k.peek(), spawner != null ? spawner : foe.blockPosition(), "blaze",
                    shape + " at " + k.c().toShortString() + " out of sight of " + bl.size() + " blaze(s)" + (spawner != null ? " and the spawner at " + spawner.toShortString() : "") + ", stepping out to " + k.peek().toShortString() + " (" + (int) k.da() + " off, " + cands.size() + " spots looked at" + (ring == 1 ? ", " + (int) Math.sqrt(k.c().distSqr(me)) + " from him: none within 10" : "") + ")", g.tickCount);
        }
        }
        com.claudemod.director.ClaudeLife.nookSay(g, "blazeNoCover", "[Claude fight] no cover from the blazes within " + far + " of " + g.blockPosition().toShortString() + " (" + cands.size() + " spots out of sight, none walkable or with a step that sees them" + (byMelee > 0 ? ", " + byMelee + " more by a melee mob he knows of" : "") + buildWhy + ") (FortressFight.pickBlaze)"); /* once per spot (the backlog: every few seconds at the fortress, 03:54) */ // ponytail: once per 5 s, one shared clock (it is asked every tick, 20 lines a second live)
        return null;
    }

    /** Wither skeletons: a cell with no 2.4-high standing room on any side (a 2-high gap, two deep), with a spot 2 off it can walk up to, in his sight. */
    static Cover pickWither(ClaudeEntity g, ServerLevel level, LivingEntity foe) {
        BlockPos me = feet(g);
        record Cand(BlockPos c, BlockPos front, double score) {}
        List<Cand> cands = new ArrayList<>();
        for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) for (int dy = -2; dy <= 2; dy++) {
            BlockPos c = me.offset(dx, dy, dz);
            if (!stand(level, c) || !witherSafe(level, c) || swordReached(g, c)) continue;
            BlockPos front = null;
            for (int ox = -2; ox <= 2 && front == null; ox++) for (int oz = -2; oz <= 2 && front == null; oz++) {
                if (Math.max(Math.abs(ox), Math.abs(oz)) != 2) continue;
                for (int oy = -1; oy <= 1 && front == null; oy++) { BlockPos m = c.offset(ox, oy, oz); if (tall(level, m) && clear(level, eyeOf(c), new Vec3(m.getX() + 0.5, m.getY() + 1.2, m.getZ() + 0.5), g)) front = m.immutable(); }
            }
            if (front == null) continue;
            cands.add(new Cand(c.immutable(), front, Math.sqrt(c.distSqr(me)) + 0.2 * Math.sqrt(c.distToCenterSqr(foe.position()))));
        }
        cands.sort(java.util.Comparator.comparingDouble(Cand::score));
        for (int i = 0; i < Math.min(12, cands.size()); i++) {
            Cand k = cands.get(i);
            // reached by his own walker (no digging, a block put down where he has them), not vanilla's: live 17:37 11-07 "12 spots out of sight, none walkable" with 4 blazes on him, every spot refused by createPath
            if (pastWither(g, level, me, k.c()) != null) continue; // (a gap with a wither skeleton between him and it: each step in meets its sword and the knockback throws him back out; death 53, 11-08: 14 hits on the way, 20 -> 5)
            if (blazeSees(g, level, k.c()) != null) continue; // (out of the sword's reach is no cover with a blaze in sight of it: death 53, two fireballs and the burn in the gap)
            if (!k.c().equals(me) && com.claudemod.entity.nav.ActionPath.plan(g, level, me, k.c(), 0.5, true, 800, com.claudemod.entity.nav.ActionPath.Mode.NO_DIG, null, 0) == null) continue;
            return new Cover(k.c(), k.front(), foe.blockPosition(), "wither", "a 2-high gap at " + k.c().toShortString() + " (no 3-high room on any side: its sword can't reach in), hitting it at " + k.front().toShortString() + " 2 off (" + cands.size() + " gaps looked at)", g.tickCount);
        }
        BlockPos last = lastGap == null ? null : lastGap.get(g.getUUID()); // (none within 10: the gap that held a wither skeleton off before, within 24, as a player goes back to the spot that worked; live 13:59 11-04 it was 15 off and he ran instead)
        if (last != null && last.closerThan(me, 24) && stand(level, last) && witherSafe(level, last) && !swordReached(g, last)) {
            BlockPos front = null;
            for (int ox = -2; ox <= 2 && front == null; ox++) for (int oz = -2; oz <= 2 && front == null; oz++) { if (Math.max(Math.abs(ox), Math.abs(oz)) != 2) continue; for (int oy = -1; oy <= 1 && front == null; oy++) { BlockPos m = last.offset(ox, oy, oz); if (tall(level, m)) front = m.immutable(); } }
            var path = front == null ? null : g.getNavigation().createPath(last, 0);
            if (path != null && path.canReach()) return new Cover(last, front, foe.blockPosition(), "wither", "back to the 2-high gap at " + last.toShortString() + " that held one off before (" + (int) Math.sqrt(last.distSqr(me)) + " off; none nearer)", g.tickCount);
        }
        if (g.tickCount % 40 == 0) ClaudeMod.LOGGER.info("[Claude fight] no 2-high gap within 10 to fight the wither skeleton from ({} out of its reach, none walkable): shield and crits in the open, off at 10 health (FortressFight.pickWither)", cands.size()); // ponytail: said once per 2 s, it runs every tick (live 15:04: 2 lines a tick)
        return null;
    }

    // ------------------------------------------------------------------ blaze volleys

    /** What he sees of each blaze's glow: the tick it lit up (first seen lit: counted as half-way through its charge). */
    public static void observe(ClaudeEntity g, ServerLevel level) {
        for (Blaze b : blazesNear(g, level, g.blockPosition(), 32)) {
            if (!g.hasLineOfSight(b)) continue;
            noteBlaze(g, b.blockPosition()); // (where the blazes are: their spawner or their spawning ground is round there)
            if (b.isOnFire()) { Integer un = unlitSeen().get(b.getUUID()); chargedSince().putIfAbsent(b.getUUID(), un == null ? g.tickCount - 40 : Math.max(un + 1, g.tickCount - 40)); } // (Blaze.isOnFire is its charged flag: the glow and smoke a player sees; watched lighting up, its charge starts then: every light-up read as 40 ticks in had his shield up 4 ticks after any glow, 56 before its shots, stage 1714)
            else { chargedSince().remove(b.getUUID()); unlitSeen().put(b.getUUID(), g.tickCount); }
        }
        if (chargedSince().size() > 64) chargedSince().clear();
        if (unlitSeen().size() > 64) unlitSeen().clear();
    }
    private static Map<UUID, Integer> unlitSeen; private static Map<UUID, Integer> unlitSeen() { if (unlitSeen == null) unlitSeen = new HashMap<>(); return unlitSeen; } // (the last tick he saw each blaze unlit)
    /** Ticks since that blaze lit up, or -1 when it isn't glowing. */
    public static int chargeAge(ClaudeEntity g, Blaze b) { if (!b.isOnFire()) return -1; Integer t = chargedSince().get(b.getUUID()); return t == null ? 999 : g.tickCount - t; }

    /** The blaze whose volley is due at him now (lit 44+ ticks, in sight of him), or one with a fireball coming his way; null: none. */
    public static LivingEntity volleyDue(ClaudeEntity g, ServerLevel level) { return volleyDue(g, level, 44); }
    /** The same, a blaze counted due from the given age of its charge (its shots come at 60, 66, 72; a shield blocks once up 5 ticks). */
    public static LivingEntity volleyDue(ClaudeEntity g, ServerLevel level, int minAge) {
        observe(g, level); // (each tick he asks: the glow read as he sees it; read only by the rods planner, every lit blaze in the pocket fight counted 999 ticks charged, his shield up ~90% of the time under 5 blazes, stage 1714)
        for (Blaze b : blazesNear(g, level, g.blockPosition(), 32)) {
            int age = chargeAge(g, b);
            if (age >= minAge && clear(level, b.getEyePosition(), g.getEyePosition(), b)) return b;
        }
        for (var f : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.SmallFireball.class, g.getBoundingBox().inflate(12), f -> f.getOwner() != g)) {
            if (f.getDeltaMovement().dot(g.getEyePosition().subtract(f.position())) > 0 && clear(level, g.getEyePosition(), f.position(), g)) return f.getOwner() instanceof LivingEntity l ? l : blazesNear(g, level, g.blockPosition(), 32).stream().findFirst().orElse(null);
        }
        return null;
    }

    // ------------------------------------------------------------------ the rod run

    static int rods(ClaudeEntity g) { return g.inventory.count(s -> s.is(Items.BLAZE_ROD)); }

    /** What he says once before the rods: the risks he sees in his kit, and where he'll fight from. */
    static String riskLine(ClaudeEntity g, Cover c) {
        boolean fireRes = g.hasEffect(MobEffects.FIRE_RESISTANCE) || g.inventory.count(s -> s.is(Items.POTION) && String.valueOf(s.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS)).contains("fire_resistance")) > 0;
        boolean bow = g.inventory.count(s -> s.is(Items.BOW)) > 0 && g.inventory.count(s -> s.is(Items.ARROW)) > 0;
        boolean shield = g.getOffhandItem().is(Items.SHIELD) || g.inventory.count(s -> s.is(Items.SHIELD)) > 0;
        List<String> no = new ArrayList<>();
        if (!fireRes) no.add("no fire res"); if (!bow) no.add(g.inventory.count(x -> x.is(Items.BOW)) > 0 ? "no arrows" : "no bow"); /* (a bow and no arrows: live 14:39:01 11-12 said "no bow"; stage 1670) */ if (!shield) no.add("no shield");
        String where = c == null ? "from the best corner i can find" : c.how().startsWith("a doorway") ? "from that doorway" : c.how().startsWith("a nook") ? "from that nook" : "from that corner";
        if (no.isEmpty()) return "blaze time: shield up for the volleys, fighting them " + where;
        return String.join(" and ", no) + ": i'll fight them " + where + ", it's risky";
    }

    /** "obtain blaze_rod N": find blazes (a spawner he can see, or blazes in view), fight from cover, count the rods, stop at N. */
    /** Where to stand on the fortress piece round {@code c}: the nether brick with two clear cells over it nearest the piece's middle (its floor or deck, not the lava under it). */
    public static BlockPos deckCellTest(ServerLevel level, BlockPos c) { return deckCell(level, c); }
    static BlockPos deckCell(ServerLevel level, BlockPos c) {
        BlockPos best = null; double bs = -Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-12, -10, -12), c.offset(12, 14, 12))) {
            if (!level.isLoaded(q) || !level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.NETHER_BRICKS)) continue;
            BlockPos f = q.above(); if (!level.getBlockState(f).getCollisionShape(level, f).isEmpty() || !level.getBlockState(f.above()).getCollisionShape(level, f.above()).isEmpty() || !level.getFluidState(f).isEmpty()) continue;
            int walls = 0; for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos a = f.relative(dir), b = a.above(); if (level.getBlockState(a).isCollisionShapeFullBlock(level, a) && level.getBlockState(b).isCollisionShapeFullBlock(level, b)) walls++; }
            if (walls >= 2) continue; // (a 1-wide bore, his own through its pillar: not its floor; live 21:32 11-09, "the fortress I found at 310, 33, 402", 12 under its deck; stage 1320)
            double score = -f.distSqr(c); if (score > bs) { bs = score; best = f.immutable(); } // (nearest its middle: its floor or deck, not a corridor's roof, the highest bricks)
        }
        return best;
    }

    /**
     * Seconds the rods still to come cost in blaze fights: per blaze (blaze.rods_per_kill rods each) the approach and the swings
     * (HuntPatrol.melee), and the fireballs that land (blaze.hits_per_blaze, a shield's blaze.shield_factor of them) at 5 through
     * his armor (vanilla's sum) plus the burning after (blaze.fire_hp, none on fire resistance), each blaze priced by Decide.hpS
     * from the given health, at his food or fed.
     */
    /** Blazes out by their spawner: fight on at his health, or back out past its 16 blocks (it stops spawning), heal to full and come back to fight at full health. True: back out. */
    public static boolean swarmBackOut(ClaudeEntity g, int n, boolean shield, boolean fed, BlockPos spawner) {
        double armor = g.getArmorValue(), tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        double on = fightS(g, g.getHealth(), armor, tough, shield, fed, 0, n);
        double fb = Weights.w("blaze.fireball_hp", 5), perB = fb * (1 - Math.min(20, Math.max(armor / 5.0, armor - fb / (2 + tough / 4))) / 25) + Weights.w("blaze.fire_hp", 3);
        double walk = 2 * Math.max(0, Weights.w("blaze.spawner_range_blocks", 17) - Math.sqrt(spawner.distSqr(g.blockPosition()))) / Decide.sprint();
        double leaveHp = n * Weights.w("blaze.backout_exposed_s", 3) * Weights.w("blaze.shots_per_s", 0.6) * Weights.w("blaze.shot_hit_chance", 0.5) * perB * (shield ? Weights.w("blaze.shield_factor", 0.4) : 1);
        double back = walk + Decide.hpS(g, 0, leaveHp, perB) + Food.regenS(g, g.getMaxHealth() - Math.max(1, g.getHealth() - leaveHp)) + fightS(g, g.getMaxHealth(), armor, tough, shield, fed, 0, n);
        var pick = Decide.choose(g, "blaze.swarm", n + " blazes out by the spawner, health " + (int) g.getHealth() + ", armor " + (int) armor + (shield ? ", a shield" : ""), true, java.util.List.of(
            Decide.Option.of("fight on", on, "at " + (int) g.getHealth() + " HP"),
            Decide.Option.of("back out and heal", back, "past its " + (int) Weights.w("blaze.spawner_range_blocks", 17) + " blocks ~" + Math.round(walk) + " s there and back, ~" + Math.round(leaveHp) + " HP of fireballs leaving, then the fight at full health")));
        return pick != null && pick.name().equals("back out and heal");
    }
    public static double fightS(ClaudeEntity g, double health, double armor, double tough, boolean shield, boolean fed, int rodsLeft) { return fightS(g, health, armor, tough, shield, fed, rodsLeft, -1); }
    /** The same for a given number of blazes (blazesN >= 0), not rods: the fight-or-run price on the ones in front of him (Loops, WorkGoal.shouldFlee). */
    public static double fightS(ClaudeEntity g, double health, double armor, double tough, boolean shield, boolean fed, int rodsLeft, double blazesN) { return fightS(g, health, armor, tough, shield, fed, rodsLeft, blazesN, 1); }
    /** The same with {@code together} of them shooting at him at once (a crowd by a spawner): each kill takes that many blazes' fireballs. */
    public static double fightS(ClaudeEntity g, double health, double armor, double tough, boolean shield, boolean fed, int rodsLeft, double blazesN, double together) {
        double[] m = HuntPatrol.melee(g); double kill = Math.ceil(Weights.w("blaze.hp", 20) / m[0]) * m[1] + Weights.w("blaze.approach_s", 8);
        double dmg = Weights.w("blaze.fireball_hp", 5), perHit = dmg * (1 - Math.min(20, Math.max(armor / 5, armor - dmg / (2 + tough / 4))) / 25) + (g.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) ? 0 : Weights.w("blaze.fire_hp", 3));
        // fireballs at him a kill, and the shield's share of them through: his own fights 11-10 (217 at him in 9 kills, 60 through the shield, 157 blocked; was 1.5 x 0.4, a tenth of it: "fight now ~38 s" with 3 meals and 6 rods on him, the meals gone in 3 min, dead at 00:45, the rods lost; stage 1458)
        double blazes = blazesN >= 0 ? blazesN : Math.ceil(Math.max(0, rodsLeft) / Weights.w("blaze.rods_per_kill", 0.5)), per = Weights.w("blaze.hits_per_blaze", 24) * Math.max(1, together), thru = shield ? Weights.w("blaze.shield_factor", 0.28) : 1;
        if (shield) { var sh = g.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND); if (sh.is(net.minecraft.world.item.Items.SHIELD)) { double left = (sh.getMaxDamage() - sh.getDamageValue()) / (1 + Math.floor(dmg)), blocked = Math.max(1, blazes) * per * (blazes <= 1 && together <= 1 ? Weights.w("blaze.lone_hits_share", 0.33) : 1) * (1 - thru); if (left < blocked) thru = 1 - (1 - thru) * left / blocked; } } // (the blocks his shield has left: a fireball wears 1 + its 5 off it, as vanilla has it; rehearsal s1-9f30 17:55:37, under a tenth left at the spawner, gone a block later, the fight priced as with a whole one)
        double hits = per * thru;
        if (blazes <= 1 && together <= 1) hits *= Weights.w("blaze.lone_hits_share", 0.33); // one blaze, nobody else shooting: the live record (555 blaze fights to 12-15), one blaze with a shield 2.2 fireballs landed a kill in 114 fights (38 kills, no death in them), two or more 6.1 a kill, the 24 x 0.28 above; one quiet blaze at full health with a shield read "fight ~3839 s" (stage 2576)
        var fd = g.getFoodData(); double food = fed ? 20 : fd.getFoodLevel(), sat = fed ? Weights.w("food.fed_saturation", 5) : fd.getSaturationLevel();
        double burst = hits * Weights.w("blaze.burst_share", 0.33); // the run of them that lands before he can eat between volleys: what kills (deaths 70-75: 15-17 HP in 10-20 s)
        double heal = Food.regenS(g, blazes * hits * perHit, food, sat); // (the meals on him, plus a caller's what-if: blazeRods' "ready" sets gear_up's own top-up, never an assumed 16: in-fight callers got 16 meals they didn't have) // the meals on him win back the whole fight's HP once (each blaze was healed from the same meals again)
        int most = (int) Math.ceil(burst) + 2; double pDie = Decide.dieP(health, burst * perHit, perHit, most), carried = Decide.deathS(g) - Weights.w("danger.death_s", 1800);
        // the rods etc. on him are lost once at most: riskS adds them each blaze (12 blazes at 18% read as 2.2 losses of his 1 rod, ~650 s: live 23:38:54 11-11 "get ready first" home to bank it, 485 s+ of walking; stage 1582)
        return blazes * (kill + Decide.riskS(g, health, burst * perHit, perHit, most) - pDie * carried) + (1 - Math.pow(1 - pDie, Math.max(0, blazes))) * carried + heal;
    }

    /** Short of the health the walk into a pocket wants, with something to heal on: a meal, or hunger that heals by itself (18). Asked by the rods step and by the pocket's own walk in alike: the step asked for a meal, the pocket didn't, and with none on him they sent him to and fro, 57 goes in 4 s (live 10:04:11 12-22, stage 3048). */
    public static boolean healFirst(ClaudeEntity g) { return g.getHealth() < Weights.w("blaze.pocket_go_hp", 16) && (com.claudemod.director.Kit.food(g) > 0 || g.getFoodData().getFoodLevel() >= 18); }

    /** Healing up where he is, his step queued again: out of a blaze's sight first (a wait in its view heals into its fireballs: live 01:33:11 11-12, review 013454-45, "healing before I go on" in a dug-in cover they saw into, 11 -> 5), else a wait while regen and his meals do it. */
    public static String healHere(ClaudeEntity g, ServerLevel level, String why) {
        Blaze seen = null; for (Blaze b : blazesNear(g, level, g.blockPosition(), 32)) if (b.hasLineOfSight(g)) seen = b;
        g.tasks.add(seen != null ? new Task.Flee(20 * 6) : new Task.Wait(40, false));
        ClaudeMod.LOGGER.info("[Claude fight] healing here first at health {}: {} ({}) (FortressFight.healHere)", (int) g.getHealth(), seen != null ? "out of the sight of the blaze at " + seen.blockPosition().toShortString() + " first" : "out of their sight, waiting on regen", why);
        return "healing here first (health " + (int) g.getHealth() + ")" + (seen != null ? ": out of the blazes' sight, then" : ":") + " back to full before the fight (" + why + ")";
    }
    public static String blazeRods(ClaudeEntity g, ServerPlayer player, ServerLevel level, Skills.Step st) {
        String target = st.target().toLowerCase();
        int onHim = rods(g), have = onHim + com.claudemod.director.ClaudeLife.stored(g, level).getOrDefault(Items.BLAZE_ROD, 0); // (rods in his chests count: banked ones are the job's too, never a reset of it; live 15:43 11-12, review 154353-38; stage 1677)
        int[] run = runs().get(g.getUUID());
        int goal;
        int at = target.indexOf('@');
        if (at >= 0) { try { goal = Integer.parseInt(target.substring(at + 1)); } catch (NumberFormatException e) { goal = have + st.count(); } }
        else { goal = have + Math.max(1, st.count()); run = null; } // a new ask: the count is what's to come in on top of what he has
        if (run == null || run[0] != goal) { run = new int[] {goal, 0, have, 0, 0, 0}; runs().put(g.getUUID(), run); riskSaid().remove(g.getUUID()); } // {goal, goes since a rod, rods then, walks, shield asked}
        if (have >= goal) { ClaudeMod.LOGGER.info("[Claude fight] {} blaze rods of {}: done (FortressFight.blazeRods)", have, goal); runs().remove(g.getUUID()); covers().remove(g.getUUID()); return "done: " + have + " blaze rods (" + goal + " wanted)"; }
        if (have > run[2]) { run[1] = 0; run[2] = have; } else run[1]++;
        if (run[1] > 40) { runs().remove(g.getUUID()); return "failed: 40 goes at the blazes since the last rod (" + have + " of " + goal + "): not getting them here as things stand"; }
        Skills.Step again = new Skills.Step("blaze_rods", "blaze_rod@" + goal, st.count(), st.where());
        // weapon and food: no fight without a blade or something to regen with (the combat rule; their ask overrides the food part, said once)
        boolean blade = g.inventory.count(s -> s.getItem() instanceof net.minecraft.world.item.SwordItem || s.getItem() instanceof net.minecraft.world.item.AxeItem) > 0;
        if (!blade) return "failed: no sword or axe for the blazes (20 health each: an iron sword or a diamond axe)";
        int food = com.claudemod.director.Kit.food(g);
        if (food == 0 && !g.commandActive) return "failed: no food to regen on between volleys: food first";
        { String fr = com.claudemod.director.Brewing.fireResFor(g, "the blazes"); if (fr != null) { g.skillQueue.addFirst(again); return fr; } } // (fire resistance on before the fight: their fireballs and the fire they leave do nothing then)
        // a shield first when he can make one (6 planks, an iron ingot): it takes the whole volley (FortressFight.blazeRods)
        boolean shield = g.getOffhandItem().is(Items.SHIELD) || g.inventory.count(s -> s.is(Items.SHIELD)) > 0;
        int iron = g.inventory.count(s -> s.is(Items.IRON_INGOT)), planks = g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)), logs = g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.LOGS));
        int life = shieldLife(g), wear = shieldWear(g);
        if ((!shield || life < wear) && iron >= 1 && planks + logs * 4 >= 6 && run[4] == 0) { // (none, or too few uses left in the ones on him for the rods' blocks: a spare)
            run[4] = 1; // (once a run: a craft that can't be done here isn't asked for again)
            g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("craft", "shield", 1));
            ClaudeMod.LOGGER.info("[Claude fight] {}, {} iron and {} planks' worth on him: a shield first, it blocks every fireball of a volley (FortressFight.blazeRods)", shield ? "his shields' " + life + " uses left under the ~" + wear + " the rods' blocks want" : "no shield", iron, planks + logs * 4);
            return "a shield first (6 planks and an iron ingot): it takes the blazes' fireballs";
        }
        { // the spawner pocket (the user 11-13: rods "preferably without dying"; six deaths at the fortress that day, each a fight in the open or from cover found on the spot): a spawner he knows of near and blocks enough: walled in beside the cage, the blazes come to him (stage 1714)
          BlockPos sp = blazeSpawner(g, level, 20);
          if (sp == null) for (BlockPos q : Atlas.spots(g, level, "blaze_spawner")) if (level.isLoaded(q) && level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.SPAWNER) && q.distSqr(g.blockPosition()) <= 48 * 48 && (sp == null || q.distSqr(g.blockPosition()) < sp.distSqr(g.blockPosition()))) sp = q;
          if (sp != null) { Pocket pk = pocketAt(g, level, sp); int blocks = 0; for (var it0 : WALLS) blocks += g.inventory.count(x -> x.is(it0));
            int need = pk == null ? 0 : pocketOpen(level, pk).size();
            if (pk != null && blocks >= need && !feet(g).equals(pk.cell()) && healFirst(g)) { g.skillQueue.addFirst(again); return healHere(g, level, "the walk into the pocket at " + pk.cell().toShortString() + " is under their fire: " + (int) Weights.w("blaze.pocket_go_hp", 16) + "+ health first, he's at " + (int) g.getHealth()); } /* (a player heals before he goes in: 11 HP on arrival, dead at the pocket's edge, stage 1714) */
            if (pk != null && blocks >= need && !feet(g).equals(pk.cell()) && g.getHealth() < Weights.w("blaze.pocket_go_hp", 16) && com.claudemod.mind.Mind.on(g)) com.claudemod.mind.Question.asIs(g, "blaze_rods", "healing", "The walk into the pocket by the spawner is under their fire, and your body would want " + (int) Weights.w("blaze.pocket_go_hp", 16) + " health or more for it: you go in at " + (int) g.getHealth() + ", with nothing to eat and too hungry to heal by yourself.");
            final BlockPos sp0 = sp; int crowd = pk == null ? 0 : (int) level.getEntitiesOfClass(Blaze.class, new net.minecraft.world.phys.AABB(sp).inflate(12), x -> x.isAlive() && g.hasLineOfSight(x)).size(); // (the ones he sees round the cage: a room full is thinned from cover first, the walk in under 5 of them took 20 -> 9 and he died a step off the cell, stage 1714)
            if (pk != null && blocks >= need && crowd > Weights.w("blaze.pocket_go_blazes", 2) && Math.sqrt(pk.cell().distSqr(feet(g))) > 2.5) ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} blazes in sight round the spawner at {}: thinned from cover before the walk into the pocket at {} (FortressFight.blazeRods)", have, goal, crowd, sp0.toShortString(), pk.cell().toShortString());
            else if (pk != null && blocks >= need && pocketBarren(g, level, sp)) { // his last pocket here ran its time with the sword alone and not a kill: never the same wait again unchanged; the user 11-13: "he should patrol the fortress if that's the case, or find a spawner he can access", or arrows, priced (live 20:43-20:56, 12 min, 0 kills, the same pocket every 4 min; stage 1725)
                int left = Math.max(1, goal - have); double perKill = Weights.w("blaze.elsewhere_find_s", 60), kills = Math.ceil(left / Weights.w("blaze.rods_per_kill", 0.5));
                BlockPos deck = FortressScout.onFortress(g) ? FortressScout.deckStep(g, level) : null;
                BlockPos other = null; for (BlockPos q : Atlas.spots(g, level, "blaze_spawner")) if (!q.equals(sp) && (other == null || q.distSqr(g.blockPosition()) < other.distSqr(g.blockPosition()))) other = q;
                var pick = Decide.choose(g, "blaze.barren", "his pocket at the spawner at " + sp.toShortString() + " got no kill in 4 min with the sword alone, " + left + " rod(s) to go", true, List.of(
                    deck == null ? Decide.Option.out("patrol the fortress", "no deck of it left unwalked from here") : Decide.Option.of("patrol the fortress", Math.sqrt(deck.distSqr(g.blockPosition())) / Decide.sprint() + kills * perKill, "along its deck to " + deck.toShortString() + ", the fortress's own blazes fought as they come in reach, " + (int) kills + " kill(s) at ~" + (int) perKill + " s"),
                    other == null ? Decide.Option.out("another spawner", "no other blaze spawner on his map") : Decide.Option.of("another spawner", Math.sqrt(other.distSqr(g.blockPosition())) / Decide.sprint() + Weights.w("blaze.pocket_s", 240), "the one at " + other.toShortString() + ", " + (int) Math.sqrt(other.distSqr(g.blockPosition())) + " off, a pocket there"),
                    Decide.Option.of("arrows first", Weights.w("blaze.arrows_trip_s", 900), "home through the portal for arrows (skeletons at night, or flint and feathers), back with a bow that reaches them")));
                String name = pick == null ? "arrows first" : pick.name();
                if (name.equals("patrol the fortress")) {
                    if (crowds == null) crowds = new HashMap<>(); crowds.put(g.getUUID(), new long[] {sp.asLong(), serverT(g) + 20L * (long) Weights.w("blaze.crowd_memory_s", 600)});
                    g.tasks.add(new Task.GoTo(deck, 2.0)); g.skillQueue.addFirst(again);
                    ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the pocket at {} got nothing with the sword: patrolling the fortress, along its deck to {} (FortressFight.blazeRods)", have, goal, sp.toShortString(), deck.toShortString());
                    return "patrolling the fortress: my pocket at the spawner at " + sp.toShortString() + " got no kill in 4 min (they hang in sight out of reach), so the fortress's own blazes, along its deck to " + deck.toShortString() + " (" + have + "/" + goal + " rods)"; }
                if (name.equals("another spawner")) {
                    g.tasks.add(new Task.GoTo(other, 4.0)); g.skillQueue.addFirst(again);
                    ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the pocket at {} got nothing with the sword: to the spawner at {} (FortressFight.blazeRods)", have, goal, sp.toShortString(), other.toShortString());
                    return "to the other blaze spawner at " + other.toShortString() + ": my pocket at " + sp.toShortString() + " got no kill in 4 min (" + have + "/" + goal + " rods)"; }
                noteBowNeeded(g, level); runs().remove(g.getUUID());
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: his last pocket at the spawner at {} ran its time with the sword alone and not a kill: a bow and arrows first (FortressFight.blazeRods)", have, goal, sp.toShortString());
                return "failed: my pocket at the spawner at " + sp.toShortString() + " got no kill in 4 min with the sword alone: the blazes hang in sight out of reach and only come in when they lose sight of me; a bow and arrows is what this needs (" + have + "/" + goal + " rods)"; }
            else if (pk != null && blocks >= need) {
                g.tasks.add(new Task.Pocket(sp, pk.cell(), onHim + goal - have, 20 * 240)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the pocket beside the spawner at {}: {}, {} block(s) to wall it, the window over the cage at {} (FortressFight.blazeRods)", have, goal, sp.toShortString(), pk.cell().toShortString(), need, pk.window().toShortString());
                return "blaze rods " + have + "/" + goal + ": into a pocket beside the spawner at " + sp.toShortString() + " (" + need + " block(s) to wall it), the blazes hit as they come to the window over the cage";
            }
            if (pk == null || blocks < need) com.claudemod.director.ClaudeLife.nookSay(g, "blazeNoPocket", "[Claude fight] no pocket at the spawner at " + sp.toShortString() + ": " + (pk == null ? "no cell beside the cage with room to stand and the cell over it open" : blocks + " wall block(s) on him, " + need + " wanted") + " (FortressFight.blazeRods)");
          } }
        { // fight now or get ready first, priced (D2D 04:52 World 17: no armor, every fireball the full 5, 20 -> 3 in 18 s, burned to death; the user's rule: a price, never a gate)
          double tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS); int left = goal - have;
          // the crowd where he'd fight: the blazes about the spawner (or him) shoot at once, not one after another (D2D death 07:13:08 11-12: 16 blazes, 56 shots in 23 s by the spawner at 315,63,489; the job walked him back to it each time; stage 1613)
          BlockPos crowdAt = blazeSpawner(g, level, 20); if (crowdAt == null) crowdAt = g.blockPosition(); List<Blaze> crowdL = blazesNear(g, level, crowdAt, 16); int crowd = crowdL.size();
          double together = Math.max(1, crowd * Weights.w("blaze.crowd_share", 0.5)); // (cover cuts some of their sight: a share of them at a time)
          var portal = PortalMap.net(g).portals.stream().filter(p0 -> PortalMap.NETHER.equals(p0.dim)).min(java.util.Comparator.comparingDouble(p0 -> p0.at.distSqr(g.blockPosition()))).orElse(null);
          double trip = portal == null ? Weights.w("pearls.no_portal_s", 1800) : 2 * (com.claudemod.entity.nav.NetherRoute.priceS(g, g.blockPosition(), portal.at) + Weights.w("highway.portal_s", 8)); // (his way there as NetherRoute prices it: live 13:03 11-10 "through the portal and back ~152 s" for ~400 blocks walked in ~10 min)
          // "ready" is what gear_up's own kit makes of him, read off the same list (D2D 13:03-13:31 11-10: priced at armor 15 and 16 meals, gear_up stopped at 12-13 meals and no armor: 3 trips home for nothing, stage 1461)
          var kit = com.claudemod.director.Kit.ready(g); boolean inVain = HuntPatrol.readiedInVain(g); double readyArmor = inVain ? g.getArmorValue() : kit.armor(); boolean readyShield = shield || kit.shield() && !inVain;
          // HP past his meals out here is a trip home for a kit of food, not 60 s an HP found from nothing (that priced 3 meals at ~2000 s and the trip won every time)
          int kitMeals = Math.max((int) Weights.w("trip.food_back_meals", 6), com.claudemod.director.Kit.food(g) + kit.meals()); double hpPerMeal = Food.mealPts() / 1.5;
          Double wasNf = Food.noFoodHpWhatIf; int wasM = Food.mealsWhatIf; double now, ready, healHere = Double.NaN;
          try { Food.noFoodHpWhatIf = (trip + Weights.w("blaze.ready_s", 240)) / (kitMeals * hpPerMeal) + 4;
            now = fightS(g, g.getHealth(), g.getArmorValue(), tough, shield, false, left, -1, together);
            if (g.getHealth() < g.getMaxHealth() - 1 && food > 0) healHere = Food.regenS(g, g.getMaxHealth() - g.getHealth()) + Weights.w("blaze.heal_backout_s", 15) + fightS(g, g.getMaxHealth(), g.getArmorValue(), tough, shield, false, left, -1, together); // (out of their sight, his meals, back to full here: live 01:33:58 11-12, review 013454-46, at 15 HP the fight read ~16938 s against ~10998 s for a 594-block walk home, the only way to 20 HP on offer; stage 1586)
            Food.mealsWhatIf = kit.meals(); if (onHim > 0) Decide.carriedWhatIf = 0.0; // (home first banks the rods he has: the fight after it risks none of them)
            ready = fightS(g, 20, readyArmor, tough, readyShield, true, left, -1, together);
          } finally { Food.noFoodHpWhatIf = wasNf; Food.mealsWhatIf = wasM; Decide.carriedWhatIf = null; }
          boolean adds = onHim > 0 || readyArmor > g.getArmorValue() || readyShield && !shield || kit.meals() > 0;
          BlockPos away = crowd >= 3 ? awayFrom(g, level, crowdAt, crowdL) : null; double elsewhere = Double.NaN;
          if (away != null) { double fb = Weights.w("blaze.fireball_hp", 5), perB = fb * (1 - Math.min(20, Math.max(g.getArmorValue() / 5.0, g.getArmorValue() - fb / (2 + tough / 4))) / 25) + Weights.w("blaze.fire_hp", 3);
              double leaveHp = crowd * Weights.w("blaze.backout_exposed_s", 3) * Weights.w("blaze.shots_per_s", 0.6) * Weights.w("blaze.shot_hit_chance", 0.5) * perB * (shield ? Weights.w("blaze.shield_factor", 0.4) : 1);
              elsewhere = Math.sqrt(away.distSqr(g.blockPosition())) / Decide.sprint() + Decide.hpS(g, 0, leaveHp, perB) + Math.ceil(left / Weights.w("blaze.rods_per_kill", 0.5)) * Weights.w("blaze.elsewhere_find_s", 60) + Food.regenS(g, g.getMaxHealth() - Math.max(1, g.getHealth() - leaveHp)) + fightS(g, g.getMaxHealth(), g.getArmorValue(), tough, shield, false, left); } // (healed out of their sight before the hunt, as the spawner back-out prices it)
          var ways = new java.util.ArrayList<>(List.of(
              Double.isNaN(elsewhere) ? Decide.Option.out("hunt them elsewhere", crowd < 3 ? "no crowd here (" + crowd + ")" : "no cell " + (int) Weights.w("blaze.crowd_leave_blocks", 40) + " off out of their sight") : Decide.Option.of("hunt them elsewhere", elsewhere, "to " + away.toShortString() + " out of their sight, then the fortress's own spawns 1-2 at a time, ~" + Math.round(Weights.w("blaze.elsewhere_find_s", 60)) + " s to find each"),
              Decide.Option.of("fight now", now, (int) g.getHealth() + " HP, armor " + g.getArmorValue() + (shield ? ", a shield" : ", no shield")),
              Double.isNaN(healHere) ? Decide.Option.out("heal here first", g.getHealth() >= g.getMaxHealth() - 1 ? "at full health" : "no food on him") : Decide.Option.of("heal here first", healHere, "out of their sight, his " + food + " meal(s), back to " + (int) g.getMaxHealth() + " HP here, then the fight"),
              portal == null ? Decide.Option.out("get ready first", "no portal of mine in the Nether on record: no way home to gear up") /* (priced as a flat pearls.no_portal_s trip it won, then "no lit portal within 24, and none of mine I know of" and he drifted off to logs, a blaze hanging 7 up unshot: stage 540, red since c7f62b99) */ : !adds ? Decide.Option.out("get ready first", inVain && (kit.armor() > g.getArmorValue() || kit.shield()) ? "the last go home for armor brought none (armor " + g.getArmorValue() + "), and nothing else of gear_up's kit to add" : "gear_up's kit adds nothing to him (armor " + g.getArmorValue() + (shield ? ", a shield" : "") + ", " + com.claudemod.director.Kit.food(g) + " meals): kitted out already") : Decide.Option.of("get ready first", trip + Weights.w("blaze.ready_s", 240) + ready, "through the portal and back ~" + Math.round(trip) + " s, gear_up's kit, then the fight at 20 HP, armor " + (int) readyArmor + (readyShield ? ", a shield" : "") + (kit.meals() > 0 ? ", +" + kit.meals() + " meal(s)" : "") + (onHim > 0 ? ", his " + onHim + " rod(s) in his chest first" : "") + (inVain ? " (no armor came of the last go)" : "")))); var pick = Decide.choose(g, "blaze.ready", left + " rod(s) to go, " + crowd + " blaze(s) about " + (crowdAt.equals(g.blockPosition()) ? "him" : "the spawner at " + crowdAt.toShortString()), true, ways);
          if (com.claudemod.mind.Mind.on(g) && pick != null && pick.name().equals("get ready first")) { // his mind called for the rods: the trip home for the kit is told with its price, and the fight goes on with what is on him
              com.claudemod.mind.Question.asIs(g, "blaze_rods", pick.name(), "By your body's sums the fight as you are, " + (int) g.getHealth() + " health, armor " + g.getArmorValue() + (shield ? ", a shield" : ", no shield") + ", is dearer (~" + Math.round(now) + " s) than this first (~" + Math.round(pick.s()) + " s): " + pick.name() + ", " + pick.detail() + ".");
              ways.remove(pick); pick = Decide.choose(g, "blaze.ready", "as his mind called for it", true, ways); }
          if (pick != null && pick.name().equals("hunt them elsewhere")) {
              if (crowds == null) crowds = new HashMap<>(); crowds.put(g.getUUID(), new long[] {crowdAt.asLong(), serverT(g) + 20L * (long) Weights.w("blaze.crowd_memory_s", 600)});
              g.tasks.add(new Task.GoTo(away, 2.0)); g.skillQueue.addFirst(again);
              ClaudeMod.LOGGER.info("[Claude fight] {} blazes about {}: away to {} out of their sight, the rods from the fortress's own spawns elsewhere, that crowd let be for {} s (FortressFight.blazeRods)", crowd, crowdAt.toShortString(), away.toShortString(), (int) Weights.w("blaze.crowd_memory_s", 600));
              return "hunting them elsewhere: " + crowd + " blazes about " + crowdAt.toShortString() + ", away to " + away.toShortString() + " for the fortress's own spawns, 1-2 at a time (" + have + "/" + goal + " rods)"; }
          if (pick != null && pick.name().equals("heal here first")) { g.skillQueue.addFirst(again); return healHere(g, level, "the fight at " + (int) g.getHealth() + " HP priced ~" + Math.round(now) + " s, healed here ~" + Math.round(healHere) + " s"); }
          if (pick != null && pick.name().equals("get ready first")) {
              HuntPatrol.readying(g); g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("enter_portal", "", 1)); g.skillQueue.addFirst(new Skills.Step("gear_up", "", 1)); if (onHim > 0) g.skillQueue.addFirst(new Skills.Step("store", "", 1)); g.skillQueue.addFirst(new Skills.Step("enter_portal", "", 1));
              java.util.List<String> gets = new java.util.ArrayList<>(); if (readyArmor > g.getArmorValue()) gets.add("armor " + (int) readyArmor); if (readyShield && !shield) gets.add("a shield"); if (kit.meals() > 0) gets.add(kit.meals() + " more meal(s)"); if (g.getHealth() < 20) gets.add("full health"); // (what the trip adds, not a fixed "armor and a shield": live 02:20:48 11-11 said that at armor 14 with a shield in hand)
              return "getting ready first: through the portal" + (onHim > 0 ? " to bank my " + onHim + " rod(s) and" : "") + " for " + (gets.isEmpty() ? "gear_up's kit" : String.join(", ", gets)) + " (the blazes' fireballs at armor " + g.getArmorValue() + " priced ~" + Math.round(now) + " s against ~" + Math.round(trip + Weights.w("blaze.ready_s", 240) + ready) + " s geared)";
          } }
        { int blocks = 0; for (var it0 : WALLS) blocks += g.inventory.count(x -> x.is(it0)); int want = (int) Weights.w("blaze.kit_blocks", 24); // (blocks to wall in with when there's nowhere out of their sight: live 01:57 11-12, D2D death, "too few blocks to wall in" with 9 on him, 20 -> 0 in their fire; stage 1589)
          if (blocks < want && run.length > 5 && run[5] == 0 && level.dimension() == net.minecraft.world.level.Level.NETHER && g.inventory.count(s -> s.getItem() instanceof net.minecraft.world.item.PickaxeItem) > 0) {
              run[5] = 1; g.skillQueue.addFirst(again); g.skillQueue.addFirst(new Skills.Step("collect", "netherrack", com.claudemod.director.ClaudeLife.collectHeld(g, "netherrack") + want - blocks));
              ClaudeMod.LOGGER.info("[Claude fight] {} block(s) to wall in with on him, {} wanted for a fight with nowhere out of their sight: {} netherrack first, a few seconds' digging (FortressFight.blazeRods)", blocks, want, want - blocks);
              return "blocks first: " + (want - blocks) + " netherrack to wall in with if there's nowhere out of the blazes' sight (" + blocks + " on me)"; } } // (after the ready choice: blocks for the fight he's about to have, not before a trip home for armor: stage 844)
        observe(g, level);
        List<Blaze> bl = blazesNear(g, level, g.blockPosition(), 32);
        bl.removeIf(b -> !g.hasLineOfSight(b) && b.distanceTo(g) > 12 && !Perception.aware(g, b)); // in view, close enough he hears it, or one he knows of (heard 14 off, live 13:05:39 11-12: dropped here, the spawner 581 off walked to; stage 1667)
        BlockPos spawner = blazeSpawner(g, level, 20);
        if (bl.isEmpty() && spawner == null) {
            { BlockPos known = null; for (BlockPos q : Atlas.spots(g, level, "blaze_spawner")) if ((!level.isLoaded(q) || level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.SPAWNER)) && !byCrowd(g, q) && (known == null || q.distSqr(g.blockPosition()) < known.distSqr(g.blockPosition()))) known = q; // (one broken since: not that)
              if (known != null && known.distSqr(g.blockPosition()) > 12 * 12) { run[3]++; g.tasks.add(new Task.GoTo(known, 4.0)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude fight] no blaze in view: to the blaze spawner he found at {} ({} off), where they come from (FortressFight.blazeRods)", known.toShortString(), (int) Math.sqrt(known.distSqr(g.blockPosition())));
                return "no blaze in view: to the blaze spawner I found at " + known.toShortString() + " (" + have + "/" + goal + " rods)"; } }
            // none in view: walk the fortress he has seen, piece by piece (each piece once a while), looking
            if (FortressScout.onFortress(g)) { BlockPos step = FortressScout.deckStep(g, level); long[] last = blazeLast().get(g.getUUID()); // where the last blaze was, or along the deck into pieces he hasn't seen, priced (D2D 07:20 11-07: one blaze killed, 0/6, he walked the deck to 297,65,485 into a wither skeleton and piglins and died; a player waits where the blazes come from)
              if (last != null && serverT(g) - last[1] < 20 * Weights.w("blaze.wait_memory_s", 600) && !byCrowd(g, BlockPos.of(last[0]))) { BlockPos lastAt = BlockPos.of(last[0]); double age = (serverT(g) - last[1]) / 20.0, far = Math.sqrt(lastAt.distSqr(g.blockPosition()));
                double waitS = far / Decide.sprint() + Weights.w("blaze.wait_s", 30) * (1 + last[2] * 10 / Weights.w("blaze.spawner_max_s", 40)) * (1 + age / 300); // (a spawner sends more every 10-40 s while he's within 16: the longer he's waited past that with none, and the older the sighting, the less likely one's there)
                double lookS = step == null ? Double.MAX_VALUE : Math.sqrt(step.distSqr(g.blockPosition())) / Decide.sprint() + Weights.w("fortress.look_risk_s", 45); // (pieces he hasn't seen: wither skeletons, a skeleton group, piglins, met out of cover)
                var pick = Decide.choose(g, "blaze.look", "no blaze in view; the last one " + Math.round(age) + " s ago at " + lastAt.toShortString() + ", " + last[2] + " wait(s) since", true, List.of(
                    Decide.Option.of("wait where they were", waitS, Math.round(far) + " blocks there, then the next one's spawn"), Decide.Option.of("walk the deck to look", lookS, step == null ? "no deck he hasn't seen" : "to " + step.toShortString() + ", pieces he hasn't seen")));
                if (pick != null && pick.name().startsWith("wait")) { last[2]++; g.tasks.add(far > 6 ? new Task.GoTo(lastAt, 4.0) : new Task.Wait(20 * 10, false)); g.skillQueue.addFirst(again); return "no blaze in view: waiting where the last one was (" + lastAt.toShortString() + ", " + Math.round(age) + " s ago) for the next (" + have + "/" + goal + " rods)"; } }
              if (step != null) { run[3]++; g.tasks.add(new Task.GoTo(step, 1.0)); g.skillQueue.addFirst(again); return "no blaze in view: along the fortress deck to " + step.toShortString() + " to look (" + have + "/" + goal + " rods)"; } } // (on its deck: along it, never back down to a box's middle)
            BlockPos best = null; double bd = Double.MAX_VALUE;
            // a piece counts as looked in once he's been at it, not when the walk there is queued (live 21:30:55 11-09, D2D 171/170: each pick wrote its piece off at once, the step ran again that second, every piece read "walked lately" and the skill failed 12 below the fortress, never having looked; stage 1319)
            for (var s : Perception.sightings(g)) { if (s.dim() != level.dimension() || !s.id().contains("fortress")) continue; BlockPos c = s.box().getCenter(), dk = deckCell(level, c);
                if (c.distSqr(g.blockPosition()) <= 10 * 10 || dk != null && dk.distSqr(g.blockPosition()) <= 6 * 6) g.attempts.fail(Attempts.Kind.WALK, c, g.tickCount); }
            if (com.claudemod.director.Structures.testPiece != null && com.claudemod.director.Structures.testPiece.distSqr(g.blockPosition()) <= 10 * 10) g.attempts.fail(Attempts.Kind.WALK, com.claudemod.director.Structures.testPiece, g.tickCount);
            // onto its deck first: the nearest brick of it he has seen with room to stand on, on deck he hasn't walked; from there the deck walk (deckStep) follows its bridges and corridors out (D2D 25/27/44/108, live 02:24-02:31 11-10: the box's middle, 312,47,399, was mid-air with nothing to stand on within 12; he pillared at it, wrote it off, failed, and the plan's explore took him off east and back, the spawner never found; stage 1329)
            BlockPos onto = null; double od = Double.MAX_VALUE; java.util.Set<Long> walkedDeck = FortressScout.deckSeen(g);
            for (var s : Perception.sightings(g)) {
                if (s.dim() != level.dimension() || !s.id().contains("fortress")) continue;
                for (BlockPos c : s.cells()) { BlockPos f = c.above();
                    if (!level.isLoaded(c) || !level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.NETHER_BRICKS) || walkedDeck.contains(FortressScout.deckKey(f)) || !FortressScout.stand(level, f) || g.attempts.within(Attempts.Kind.WALK, f, g.tickCount, 20 * 300)) continue;
                    double d = f.distSqr(g.blockPosition()); if (d < od) { od = d; onto = f.immutable(); } }
            }
            if (onto != null) { best = onto; bd = od; }
            else for (var s : Perception.sightings(g)) { // (none of its deck seen to stand on: its box's middle, as before)
                if (s.dim() != level.dimension() || !s.id().contains("fortress")) continue;
                BlockPos c = s.box().getCenter(); if (g.attempts.within(Attempts.Kind.WALK, c, g.tickCount, 20 * 300)) continue;
                double d = c.distSqr(g.blockPosition()); if (d < bd && d > 6 * 6) { bd = d; best = c.immutable(); }
            }
            if (best == null && com.claudemod.director.Structures.testPiece != null && !g.attempts.within(Attempts.Kind.WALK, com.claudemod.director.Structures.testPiece, g.tickCount, 20 * 300)) best = com.claudemod.director.Structures.testPiece;
            if (best == null) best = pastWall(g, level);
            if (best == null) { long[] last = blazeLast().get(g.getUUID()); // where he saw blazes last, however long ago: their spawner or their spawning ground is round there (D2D 171: five fought round 300-319,60,487-515 50 min before "nothing left to look in")
                if (last != null && last[2] < Weights.w("blaze.last_spot_waits", 6)) { BlockPos lastAt = BlockPos.of(last[0]); double far = Math.sqrt(lastAt.distSqr(g.blockPosition())), age = (serverT(g) - last[1]) / 20.0;
                    if (far > 8) g.tasks.add(new Task.GoTo(lastAt, 4.0)); else { last[2]++; g.tasks.add(new Task.Wait(20 * 10, false)); } g.skillQueue.addFirst(again);
                    ClaudeMod.LOGGER.info("[Claude fight] no blaze in view, every fortress piece he has seen looked in: {} where he saw blazes last ({}, {} s ago, {} off, {} wait(s) there) (FortressFight.blazeRods)", far > 8 ? "back to" : "waiting at", lastAt.toShortString(), Math.round(age), Math.round(far), last[2]);
                    return "no blaze in view: " + (far > 8 ? "back to where I last saw blazes, " + lastAt.toShortString() : "waiting where the blazes were for the next") + " (" + have + "/" + goal + " rods)"; }
                if (last != null) ClaudeMod.LOGGER.info("[Claude fight] where he saw blazes last ({}): {} waits there with none come: no spawner round it (FortressFight.blazeRods)", BlockPos.of(last[0]).toShortString(), last[2]);
                blazeLast().remove(g.getUUID());
                ClaudeMod.LOGGER.info("[Claude fight] no blaze or blaze spawner in view, every fortress piece he has seen walked lately (FortressFight.blazeRods)"); runs().remove(g.getUUID()); return "failed: no blaze or blaze spawner in view, and no part of the fortress i've seen left to look in (find the fortress's spawner room first)"; }
            { String k = "blazePiece:" + best.asLong(); int n = g.attempts.counters.getOrDefault(k, 0) + 1; g.attempts.counters.put(k, n); // (a piece he never gets to: written off after its 4th pick, said)
              if (n >= 4) { g.attempts.fail(Attempts.Kind.WALK, best, g.tickCount); g.attempts.counters.remove(k); ClaudeMod.LOGGER.info("[Claude fight] the fortress piece at {}: picked {} times, never got to: written off for now (FortressFight.blazeRods)", best.toShortString(), n); } }
            run[3]++;
            BlockPos deck = best.equals(onto) ? onto : deckCell(level, best); // (onto its deck, the bricks he can stand on: the box's middle is in its wall or under it, and the route there went by the lava sea)
            g.tasks.add(new Task.GoTo(deck != null ? deck : best, deck != null ? 1.5 : 3));
            g.skillQueue.addFirst(again);
            ClaudeMod.LOGGER.info("[Claude fight] no blaze in view: walking the fortress to its piece at {} to look (FortressFight.blazeRods)", best.toShortString());
            return "no blaze in view: walking the fortress to " + best.toShortString() + " to look for them (" + have + "/" + goal + " rods)";
        }
        { // blazes he can't reach and nothing to shoot them with (World 15 01:27: 4 blazes hovering 7-14 off a hall, 5 min, 0 rods, not one swing): vanilla's blaze never closes on a player it sees (it hangs back and shoots; out of sight it drifts in 5 ticks and stops), so a sword gets one only at its spawner, where they appear within 4 of the cage
            boolean ranged = g.inventory.count(s0 -> s0.is(Items.BOW)) > 0 && g.inventory.count(s0 -> s0.is(Items.ARROW)) > 0;
            boolean shieldOn = g.getOffhandItem().is(Items.SHIELD) || g.inventory.count(s0 -> s0.is(Items.SHIELD)) > 0;
            boolean reachable = false; for (Blaze b0 : bl) if (b0.getBoundingBox().minY <= g.getY() + 3.2 && b0.distanceTo(g) <= 14 && (shieldOn || !(b0.isOnFire() && !b0.hasLineOfSight(g)))) reachable = true; // (lit and out of his sight, no shield: vanilla's blaze stays charged till it sees him, its volley the moment it does, so he can't close on it unhit; it counts as out of reach. World 15: "waiting at cover: lit 999" and "drawing its shots" loops at -98 75 61)
            int nowT = g.getServer() == null ? g.tickCount : g.getServer().getTickCount(); // (server ticks: his own tickCount starts at 0 again after every portal trip, and a time kept from before it read as never passing)
            if (Boolean.getBoolean("claude.debugBlazes")) for (Blaze b0 : bl) ClaudeMod.LOGGER.info("[Claude debug] blaze {} at {} lit {} sees him {} minY {} his y {} dist {}", b0.getId(), b0.blockPosition().toShortString(), b0.isOnFire(), b0.hasLineOfSight(g), String.format("%.1f", b0.getBoundingBox().minY), String.format("%.1f", g.getY()), String.format("%.1f", b0.distanceTo(g)));
            Integer since = outOfReach().get(g.getUUID());
            if (ranged || reachable || bl.isEmpty() || spawner != null && spawner.distSqr(g.blockPosition()) <= 8 * 8) outOfReach().remove(g.getUUID());
            else if (since == null || since > nowT) outOfReach().put(g.getUUID(), nowT);
            else if (nowT - since >= 20 * 15) {
                outOfReach().remove(g.getUUID());
                BlockPos cage = spawner != null ? spawner : Perception.nearestSign(g, g.blockPosition(), 128, "a mob spawner");
                String why = bl.size() + " blaze(s) out of reach 15 s (they hang back and shoot at a player they see) and no bow and arrows on me";
                if (cage != null) {
                    BlockPos by = null; double bd0 = Double.MAX_VALUE; // (a cell beside the cage he can stand in: fresh blazes appear within 4 of it, in sword reach)
                    for (BlockPos q : BlockPos.betweenClosed(cage.offset(-3, -2, -3), cage.offset(3, 1, 3))) { if (q.distSqr(cage) < 2 * 2 || !stand(level, q)) continue; double dq = q.distSqr(g.blockPosition()); if (dq < bd0) { bd0 = dq; by = q.immutable(); } }
                    if (by != null) { g.tasks.add(new Task.GoTo(by, 1.0)); g.skillQueue.addFirst(again);
                        ClaudeMod.LOGGER.info("[Claude fight] {}: to the blaze spawner at {}, beside it at {}; new ones appear within 4 of it, in reach (FortressFight.blazeRods)", why, cage.toShortString(), by.toShortString());
                        return "the blazes here stay out of my reach and i've no bow: to their spawner at " + cage.toShortString() + ", where new ones appear right by me (" + have + "/" + goal + " rods)"; }
                }
                if (FortressScout.onFortress(g)) { BlockPos step = FortressScout.deckStep(g, level); if (step != null) { g.tasks.add(new Task.GoTo(step, 1.0)); g.skillQueue.addFirst(again);
                    ClaudeMod.LOGGER.info("[Claude fight] {}, no spawner known: along the deck to {} for the spawner room (FortressFight.blazeRods)", why, step.toShortString());
                    return "the blazes here stay out of my reach and i've no bow: looking along the fortress for their spawner (" + have + "/" + goal + " rods)"; } }
                ClaudeMod.LOGGER.info("[Claude fight] {}, no spawner known and no deck left to look along: a bow is what this needs (FortressFight.blazeRods)", why);
                noteBowNeeded(g, level);
                runs().remove(g.getUUID());
                return "failed: the blazes stay out of sword reach, I know of no spawner to fight them at, and I've no bow and arrows (a bow, or their spawner, is what this needs)";
            }
        }
        if (bl.size() >= 2 && g.getHealth() < g.getMaxHealth() && spawner != null && swarmBackOut(g, bl.size(), shield, food > 0, spawner)) { // swarming and he's losing: a spawner only works with a player within 16 (torches don't stop a blaze spawner: blazes spawn in any light), so out of its range and heal; priced (blaze.swarm), was "4+ blazes at health 12 or less"
            g.skillQueue.addFirst(again); g.tasks.add(new Task.Flee(20 * 12));
            ClaudeMod.LOGGER.info("[Claude fight] {} blazes out and health {}: backing out past the spawner's 16 blocks to heal (it stops spawning without a player in range) (FortressFight.blazeRods)", bl.size(), (int) g.getHealth());
            return "too many blazes (" + bl.size() + ") at health " + (int) g.getHealth() + ": backing out of the spawner's range to heal, then back in";
        }
        { // rods on the ground in sight: picked up between volleys (stage 556, live blazes: 16 killed, mostly by arrow 10-20 off, the rods lay on the deck out of the kill's 8-block sweep and he fought on: 2 of 3 in 180 s)
            var due = volleyDue(g, level);
            int rodsAbout = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, g.getBoundingBox().inflate(24, 8, 24), x -> x.isAlive() && x.getItem().is(Items.BLAZE_ROD)).size();
            if (rodsAbout > 0 && (due != null || g.getHealth() < 10)) ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} rod(s) on the ground within 24, not now: {} (FortressFight.blazeRods)", have, goal, rodsAbout, due != null ? "a volley due from the " + due.getType().getDescription().getString() + " " + (int) due.distanceTo(g) + " off" : "health " + (int) g.getHealth());
            if (due == null && g.getHealth() >= 10) {
                net.minecraft.world.entity.item.ItemEntity rod = null;
                for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, g.getBoundingBox().inflate(24, 8, 24), x -> x.isAlive() && x.getItem().is(Items.BLAZE_ROD) && level.getFluidState(x.blockPosition()).isEmpty())) {
                    if (!clear(level, g.getEyePosition(), it.position().add(0, 0.15, 0), g) && it.distanceTo(g) > 4) continue; // (a line from his eyes: the rod's own cell is air, a block-sight check never passes)
                    if (rod == null || it.distanceToSqr(g) < rod.distanceToSqr(g)) rod = it; }
                if (rod == null && rodsAbout > 0) { StringBuilder each = new StringBuilder(); for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, g.getBoundingBox().inflate(24, 8, 24), x -> x.isAlive() && x.getItem().is(Items.BLAZE_ROD))) { BlockPos ip = it.blockPosition(); var hit = level.clip(new net.minecraft.world.level.ClipContext(g.getEyePosition(), it.position().add(0, 0.15, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)); each.append(String.format("%s (y %.2f, %.1f off, in %s on %s%s, the look %s); ", ip.toShortString(), it.getY(), it.distanceTo(g), level.getBlockState(ip).getBlock().getName().getString() + (level.getFluidState(ip).isEmpty() ? "" : " / " + level.getFluidState(ip).getType()), level.getBlockState(ip.below()).getBlock().getName().getString(), it.onGround() ? "" : ", in the air", hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? "clear" : "stopped by " + level.getBlockState(hit.getBlockPos()).getBlock().getName().getString() + " at " + hit.getBlockPos().toShortString())); } /* (which check passed each one over: live 19:33 11-12, a rod on a fence "none in sight" every round, cause unproven; a stage with the rod on a post in view picked it up) */
                    ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} rod(s) on the ground within 24, none in sight on dry ground: {}him at {} eye y {} (FortressFight.blazeRods)", have, goal, rodsAbout, each, g.blockPosition().toShortString(), String.format("%.2f", g.getEyeY())); }
                if (rod != null) { var path = g.getNavigation().createPath(rod.blockPosition(), 1);
                    if (path == null || !path.canReach()) ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the rod {} off at {} has no walk to it (FortressFight.blazeRods)", have, goal, (int) rod.distanceTo(g), rod.blockPosition().toShortString());
                    if (path != null && path.canReach()) {
                        g.tasks.add(new Task.GoTo(rod.blockPosition(), 1.0)); g.tasks.add(new Task.Pickup(60)); g.skillQueue.addFirst(again);
                        ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: a rod on the ground {} off at {}, no volley due: picking it up first (FortressFight.blazeRods)", have, goal, (int) rod.distanceTo(g), rod.blockPosition().toShortString());
                        return "blaze rods " + have + "/" + goal + ": picking up a rod " + (int) rod.distanceTo(g) + " off between volleys"; } }
            }
        }
        LivingEntity foe = bl.stream().filter(g::hasLineOfSight).min(java.util.Comparator.comparingDouble(b -> b.distanceToSqr(g))).orElse(null); // (one he can see: World 15 04:01, the nearest was behind basalt, the attack let it be at once and he re-picked it 5 times standing still)
        if (foe == null && !bl.isEmpty()) { // all of them behind rock: out of sight a blaze drifts in and stops, so he holds here till one comes round into view
            for (Blaze b0 : bl.stream().sorted(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(g))).limit(3).toList()) { // a thin wall of soft rock to the nearest: a window cut through it, like a player (live 17:40-17:42 11-07: 3-8 blazes behind 1-2 netherrack, 75 s "waiting for one to come into view", then 40 goes and the job failed)
                List<BlockPos> win = windowTo(level, g, b0); if (win == null) continue;
                for (BlockPos q : win) g.tasks.add(new Task.Break(q)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} blaze(s) about, none in sight: a window through {} block(s) of {} at {} toward the blaze {} off (FortressFight.blazeRods)", have, goal, bl.size(), win.size(), level.getBlockState(win.get(0)).getBlock().getName().getString(), win.get(0).toShortString(), (int) b0.distanceTo(g));
                return "blaze rods " + have + "/" + goal + ": cutting a window through " + win.size() + " block(s) toward a blaze " + (int) b0.distanceTo(g) + " off";
            }
            { Blaze b0 = bl.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(g))).get(); BlockPos me = feet(g); List<BlockPos> looks = new ArrayList<>(); // a step to where he sees it, like a player to the deck's edge (D2D review 61, live 13:53:39-45 11-11: a blaze 6 under the bridge he stood on, 4 waits in 6 s; stage 1560)
              for (BlockPos q : BlockPos.betweenClosed(me.offset(-8, -6, -8), me.offset(8, 2, 8))) if (!q.equals(me) && b0.distanceToSqr(Vec3.atBottomCenterOf(q)) > 3 * 3 && stand(level, q) && sees(level, b0, q)) looks.add(q.immutable());
              if (looks.isEmpty() && g.tickCount - wideLook.getOrDefault(g.getUUID(), -100000) >= 200) { wideLook.put(g.getUUID(), g.tickCount); BlockPos bz = b0.blockPosition(); // none within 8 of him sees it (a spawner room's walls between): the spots round the blaze itself that do, once in 10 s (live 07:33-07:38 12-06, World 18: "1 blaze(s) behind the rock, waiting for one to come into sight" 32 times, 40 goes, no rod; stage 1934)
                for (BlockPos q : BlockPos.betweenClosed(bz.offset(-10, -8, -10), bz.offset(10, 3, 10))) if (!q.equals(me) && b0.distanceToSqr(Vec3.atBottomCenterOf(q)) > 3 * 3 && stand(level, q) && sees(level, b0, q)) looks.add(q.immutable());
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: no spot within 8 of him sees the blaze {} off: {} spot(s) round it do (FortressFight.blazeRods)", have, goal, (int) b0.distanceTo(g), looks.size()); }
              looks.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(me)));
              for (BlockPos q : looks.subList(0, Math.min(4, looks.size()))) { var path = g.getNavigation().createPath(q, 0); if (path == null || !path.canReach()) continue;
                g.tasks.add(new Task.GoTo(q, 0.5)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} blaze(s) about, none in sight: a step to {} ({} off), where the one {} off is in view (FortressFight.blazeRods)", have, goal, bl.size(), q.toShortString(), (int) Math.sqrt(q.distSqr(me)), (int) b0.distanceTo(g));
                return "blaze rods " + have + "/" + goal + ": a step to " + q.toShortString() + " to see the blaze " + (int) b0.distanceTo(g) + " off"; }
              if (!looks.isEmpty()) ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} spot(s) within 8 see the blaze, none of the nearest 4 with a walk to it (FortressFight.blazeRods)", have, goal, looks.size());
              for (BlockPos q : looks) { if (g.attempts.within(Attempts.Kind.WALK, q, g.tickCount, 20 * 60)) continue; // (his own walker's way to the nearest he hasn't just failed to reach: vanilla's walk test can't step a fence, bridge a gap or dig; live 06:48-06:49 12-06, boxed in his cover slot by the fortress's bricks, "41-55 spot(s) within 8 see the blaze, none of the nearest 4 with a walk to it", 40 waits and the rods job failed; stage 1933)
                g.tasks.add(new Task.GoTo(q, 0.5)); g.skillQueue.addFirst(again);
                ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: no plain walk to the nearest spots that see the blaze: his own way to {} ({} off; steps, bridges and digs priced), where the one {} off is in view (FortressFight.blazeRods)", have, goal, q.toShortString(), (int) Math.sqrt(q.distSqr(me)), (int) b0.distanceTo(g));
                return "blaze rods " + have + "/" + goal + ": my own way to " + q.toShortString() + " to see the blaze " + (int) b0.distanceTo(g) + " off"; } }
            g.tasks.add(new Task.Wait(40, false)); g.skillQueue.addFirst(again);
            ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: {} blaze(s) about, none in sight (all behind rock): waiting for one to come into view (FortressFight.blazeRods)", have, goal, bl.size());
            return "blaze rods " + have + "/" + goal + ": " + bl.size() + " blaze(s) behind the rock, waiting for one to come into sight";
        }
        Cover c = foe != null ? coverFor(g, level, foe) : null;
        if (foe == null) { // only the spawner: wait by it, out of sight, for the next blazes (it spawns 1-4 every 10-40 s with him within 16)
            var fake = net.minecraft.world.entity.EntityType.BLAZE.create(level);
            if (fake != null) { fake.moveTo(spawner.getX() + 0.5, spawner.getY() + 1, spawner.getZ() + 0.5); c = covers().get(g.getUUID()); if (c == null || !c.kind().equals("blaze")) { c = pickBlaze(g, level, fake); if (c != null) covers().put(g.getUUID(), c); } fake.discard(); }
        }
        if (!riskSaid().containsKey(g.getUUID())) {
            riskSaid().put(g.getUUID(), g.tickCount);
            String line = riskLine(g, c);
            ClaudeMod.LOGGER.info("[Claude fight] the risk, said once: \"{}\" (FortressFight.blazeRods)", line);
            if (player != null) com.claudemod.director.ClaudeChat.say(player, line, "blaze risk");
        }
        if (c != null && !at(g, c.cover()) && !g.blockPosition().closerThan(c.cover(), 1.5)) g.tasks.add(new Task.GoTo(c.cover(), 0.4));
        if (foe != null) {
            g.tasks.add(new Task.Attack(foe.getUUID(), 20 * 60));
            g.skillQueue.addFirst(again);
            ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the {} blaze(s) in view, the nearest {} off; {} (FortressFight.blazeRods)", have, goal, bl.size(), (int) foe.distanceTo(g), c == null ? "no cover found: shield and timing in the open" : "from " + c.how());
            return "blaze rods " + have + "/" + goal + ": fighting the blaze " + (int) foe.distanceTo(g) + " off " + (c == null ? "in the open, shield up for the volleys" : "from cover at " + c.cover().toShortString());
        }
        g.tasks.add(new Task.Wait(60, false));
        g.skillQueue.addFirst(again);
        ClaudeMod.LOGGER.info("[Claude fight] rods {}/{}: the spawner at {} and no blaze out yet: waiting {} for them (FortressFight.blazeRods)", have, goal, spawner.toShortString(), c == null ? "by it" : "in cover at " + c.cover().toShortString());
        return "blaze rods " + have + "/" + goal + ": waiting by the spawner at " + spawner.toShortString() + " for the next blazes";
    }

    private static Map<UUID, int[]> standSaid; // per bot: {tick, 1 = fight here} of the last walk-or-fight pick (static: fields added live start null)
    /**
     * A wither skeleton in its sword's reach and his cover a walk off: the walk priced against the fight where he stands (D2D, live death
     * 14:28 11-08: at 15 HP with Wither on, the gap 12 off, the skeleton 1 off keeping pace; sprinting there with his shield down he
     * took 5 hits and never swung). The walk: its hits on his back the whole way (it keeps pace), then the kill from the gap. Here: the
     * kill with sword and shield, its hits while he swings. True: fight it here. Picked again every second.
     */
    public static boolean standAndFight(ClaudeEntity g, LivingEntity mob, BlockPos cover) {
        if (!(mob instanceof WitherSkeleton)) return false;
        double reach = Weights.w("wither.keep_pace_reach", 3.5);
        if (mob.distanceTo(g) > reach) return false;
        if (standSaid == null) standSaid = new HashMap<>(); int[] last = standSaid.get(g.getUUID());
        if (last != null && g.tickCount - last[0] < 20 && g.tickCount >= last[0]) return last[1] == 1;
        boolean fresh = last == null || g.tickCount - last[0] > 100 || g.tickCount < last[0]; /* (a new fight says its price: live 18:27 12-07 the pick matched one left from 16:30 and the whole fight's pricing went unlogged) */
        double far = walkBlocks(g, cover); // the way his feet take, not the crow's: live 07:20 11-09 (death 220) the gap was 2.2 off straight but 2 up with no step to it, so "near" skipped this pricing and he walked at it shield up, 0 swings, 13 -> 0
        if (far < Weights.w("wither.gap_near_blocks", 2.5)) { standSaid.put(g.getUUID(), new int[] {g.tickCount, 0}); return false; }
        double[] m = HuntPatrol.melee(g); double killS = Math.ceil(mob.getHealth() / m[0]) * m[1];
        List<WitherSkeleton> crowd = new ArrayList<>(Perception.known(g, WitherSkeleton.class, g.getBoundingBox().inflate(Weights.w("wither.crowd_blocks", 6)), o -> o != mob && o.isAlive())); /* (the others about him hit too: live death 18:28 12-07, 3 on him 2-3 off, "fight it here" priced on the one, 7 swings in 14 s in the open, 20 -> 0; stage 1946) */
        crowd.sort(java.util.Comparator.comparingDouble(o -> o.distanceTo(g)));
        double rate = Weights.w("wither.hits_per_s", 0.8), dmg = Weights.w("wither.hit_hp", 8), armor = g.getArmorValue(), tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        double perHit = dmg * (1 - Math.min(20, Math.max(armor / 5, armor - dmg / (2 + tough / 4))) / 25) + Weights.w("wither.wither_hp", 2);
        boolean shield = g.getOffhandItem().is(Items.SHIELD) && !g.getCooldowns().isOnCooldown(Items.SHIELD);
        double walkS = far / Decide.sprint(), walkHits = Math.ceil(walkS * rate), hereHits = killS * rate * (shield ? Weights.w("wither.shield_factor", 0.5) : 1);
        double hereS = killS; for (var o : crowd) { hereS += Math.ceil(o.getHealth() / m[0]) * m[1]; hereHits += hereS * rate * (shield ? Weights.w("wither.shield_factor", 0.5) : 1); if (o.distanceTo(g) <= reach) walkHits += Math.ceil(walkS * rate); } // (each swings till it's down, killed nearest first; on the walk the ones in reach keep pace as this one does)
        double fromGap = hereS - killS; /* (the rest killed from the gap too, out of their reach) */
        double walk = walkS + killS + fromGap + Decide.hpS(g, g.getHealth(), 0, walkHits * perHit, perHit, (int) walkHits + 1), here = hereS + Decide.hpS(g, g.getHealth(), 0, hereHits * perHit, perHit, (int) Math.ceil(hereHits) + 1);
        var pick = Decide.choose(g, "wither.cover_walk", "a wither skeleton " + String.format("%.1f", mob.distanceTo(g)) + " off" + (crowd.isEmpty() ? "" : " and " + crowd.size() + " more within " + Math.round(Weights.w("wither.crowd_blocks", 6))) + ", his gap " + (far >= 64 ? "with no walk to it" : Math.round(far) + " off on foot") + ", health " + (int) g.getHealth() + (shield ? ", shield" : ", no shield"), fresh || last[1] != (here < walk ? 1 : 0), List.of(
            Decide.Option.of("walk to the gap", walk, "~" + String.format("%.1f", walkS) + " s with it on his back, ~" + Math.round(walkHits) + " hit(s) of ~" + Math.round(perHit) + ", then the kill from the gap"),
            Decide.Option.of("fight it here", here, "~" + Math.round(hereS) + " s of swings" + (shield ? " behind his shield" : "") + ", ~" + String.format("%.1f", hereHits) + " hit(s) of ~" + Math.round(perHit))));
        boolean fight = pick != null && pick.name().equals("fight it here");
        standSaid.put(g.getUUID(), new int[] {g.tickCount, fight ? 1 : 0});
        return fight;
    }

    /** Blocks of walking to the cell on his own walker (no digging, no blocks put down: the cover walk is a plain walk), or 64 when there's no such way. */
    static double walkBlocks(ClaudeEntity g, BlockPos to) {
        BlockPos me = feet(g); if (me.equals(to)) return 0;
        var p = com.claudemod.entity.nav.ActionPath.plan(g, (ServerLevel) g.level(), me, to, 0.5, false, 400, com.claudemod.entity.nav.ActionPath.Mode.NO_DIG, null, 0);
        if (p == null) return 64;
        double d = 0; BlockPos at = me;
        for (var a : p.acts()) { BlockPos n = a instanceof com.claudemod.entity.nav.ActionPath.Act.Walk w ? w.feet() : a instanceof com.claudemod.entity.nav.ActionPath.Act.Leap l ? l.land() : null; if (n == null) continue; d += Math.sqrt(at.distSqr(n)) + (n.getY() > at.getY() ? 0.5 : 0); at = n; } // (a step up is a jump: slower than the flat)
        return Math.max(d, Math.sqrt(me.distSqr(to)));
    }

    // ------------------------------------------------------------------ mob facts

    /** One table: exact vanilla facts (1.21) for the dragon-path mobs, keyed by entity id. */
    static final Map<String, String> FACTS = Map.of(
            "blaze", "blaze: 20 health, fire-proof, floats; it shoots only with you in its line of sight: it glows ~3 s (charging), then 3 small fireballs 0.3 s apart (5 damage and 5 s of fire each), then ~5 s quiet; a shield blocks the fireballs, a corner or doorway breaks its sight and stops the volley, the quiet 5 s are when you close in; a snowball does 3, water hurts it; drops 0-1 blaze rod, only when a player kills it (Looting adds 1 a level); fortress spawners make them (1-4 every 10-40 s while you're within 16, up to 6 about) whatever the light, and they spawn on fortress ground",
            "wither_skeleton", "wither skeleton: 20 health, 2.4 tall: it can't get into a 2-high gap, and its sword reaches only about 0.8 past its sides, so from 2 cells into a 2-high gap you hit it and it can't hit you; on Normal its stone sword does 8 and puts Wither on you for 10 s (1 damage every 2 s, it can kill; it outruns slow regen, so heal after it wears off; milk clears it); drops coal, bones and 2.5% a skull (player kills; Looting +1% a level); only in fortresses",
            "ghast", "ghast: 10 health, flies, shoots an exploding fireball from up to ~64 blocks when it sees you; hit the fireball (any swing or arrow) and it flies back: a reflected one kills the ghast outright; drops a ghast tear (often into lava) and gunpowder; cover it can't see through stops it",
            "piglin", "piglin: leaves you alone while you wear at least one gold armor piece; turns hostile, with every piglin near, if you hit one, open a chest or barrel where one within 16 sees you, or break a chest, gold block, gold ore, nether gold ore or gilded blackstone with one within 16, seen or not; give an adult gold (right-click it with an ingot, or drop one by it; a baby keeps it) and after ~6 s of looking at it, it barters: ender pearls ~2.2% a trade (2-4, so ~15 ingots a pearl), obsidian ~9%, crying obsidian ~9%, fire resistance potions ~1.7% each (plain and splash), string ~4% (3-9), quartz, soul sand ~9%, leather, gravel, blackstone; the barter skill does it; adults bring their gold armor and crossbows; a piglin brute ignores gold and always attacks; bastions: treasure room (the most gold, brutes), bridge, hoglin stables (hoglins), housing units (most piglins)",
            "enderman", "enderman: 40 health, 2.9 tall (a 2-high gap keeps it out), hits for 7; neutral until you look at its head or hit it; teleports away from arrows and water; drops 0-1 ender pearl (Looting adds 1 a level); many in warped forests and soul sand valleys");
    static final String DESPAWN = "despawning (every hostile, spawner mobs too): gone at once past 128 blocks from every player, by chance past 32 once it has been idle 30 s, never within 32 of a player; a name tag or picked-up item keeps it";

    /** The facts for the mobs known within 32 of him, or named in their ask (null: none). Shown so neither chat nor planner guesses. */
    public static String mobFacts(ClaudeEntity g, String ask) {
        if (g == null) return "";
        String a = ask == null ? "" : ask.toLowerCase();
        java.util.LinkedHashSet<String> keys = new java.util.LinkedHashSet<>();
        for (var e : Perception.known(g, LivingEntity.class, g.getBoundingBox().inflate(32), Entity::isAlive)) {
            String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            if (id.equals("piglin_brute")) id = "piglin";
            if (FACTS.containsKey(id)) keys.add(id);
        }
        for (String k : FACTS.keySet()) if (a.contains(k.replace('_', ' ')) || a.contains(k) || (k.equals("wither_skeleton") && a.contains("wither")) || (k.equals("enderman") && (a.contains("endermen") || a.contains("ender man")))) keys.add(k);
        boolean despawnAsk = a.contains("despawn");
        if (keys.isEmpty() && !despawnAsk) return "";
        StringBuilder sb = new StringBuilder("MOB FACTS (exact vanilla rules: say these, never guess): ");
        for (String k : keys) sb.append(FACTS.get(k)).append(". ");
        sb.append(DESPAWN).append(".\n");
        return sb.toString();
    }

    /** When his rods last failed for want of a bow (game time, so a portal trip's tick reset doesn't lose it): the bow is then the rods' own need, not just the End's (live 23:20 11-09: "a bow is what this needs", then "the bow is stuck waiting on string" with 17 string in his chests; stage 1360). */
    private static final java.util.Map<java.util.UUID, Long> BOW_NEEDED = new java.util.HashMap<>(); // shortcut: in memory, lost on a restart; the next out-of-reach fight sets it again
    /** A bow and arrows enough to shoot a blaze down (blaze.arrows_per_kill). */
    public static boolean rangedKit(ClaudeEntity g) { return g.inventory.count(s -> s.is(Items.BOW)) > 0 && g.inventory.count(s -> s.is(Items.ARROW)) >= Weights.w("blaze.arrows_per_kill", 5); }
    /** Arrows for the rods still to come: a blaze a blaze.rods_per_kill of them, blaze.out_of_reach_share of those out of sword reach (23 of 33 no-kill fights 11-0x..11-12), blaze.arrows_per_kill each; 16 to 64. Rods on him and in his chests count. */
    /** The uses left in the shields on him (off hand and pack). */
    public static int shieldLife(ClaudeEntity g) { int n = 0; net.minecraft.world.item.ItemStack off = g.getOffhandItem(); if (off.is(Items.SHIELD)) n += off.getMaxDamage() - off.getDamageValue(); for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { net.minecraft.world.item.ItemStack s = g.inventory.items.getItem(i); if (s.is(Items.SHIELD)) n += s.getMaxDamage() - s.getDamageValue(); } return n; }
    /** The shots left in the bows on him (his main slots, the one in hand among them). */
    public static int bowLife(ClaudeEntity g) { int n = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { net.minecraft.world.item.ItemStack s = g.inventory.items.getItem(i); if (s.is(Items.BOW)) n += s.getMaxDamage() - s.getDamageValue(); } return n; }
    /** Shield wear the rods still to come want: blaze.blocks_per_kill fireballs blocked a kill (World 20 live 12-13: 38 blocked for ~5 rods), each 6 of its uses (1 and the fireball's 5). His only shield wore out 3 min into that pocket fight with no iron on him to make another; the fight after it killed him. */
    public static int shieldWear(ClaudeEntity g) {
        int have = rods(g) + (g.level() instanceof ServerLevel sl ? com.claudemod.director.ClaudeLife.stored(g, sl).getOrDefault(Items.BLAZE_ROD, 0) : 0), left = Math.max(1, (int) Weights.w("blaze.rods_goal", 7) - have);
        return (int) Math.ceil(Math.ceil(left / Weights.w("blaze.rods_per_kill", 0.5)) * Weights.w("blaze.blocks_per_kill", 4) * 6);
    }
    public static int blazeArrows(ClaudeEntity g) {
        int have = rods(g) + (g.level() instanceof ServerLevel sl ? com.claudemod.director.ClaudeLife.stored(g, sl).getOrDefault(Items.BLAZE_ROD, 0) : 0), left = Math.max(1, (int) Weights.w("blaze.rods_goal", 7) - have);
        double kills = Math.ceil(left / Weights.w("blaze.rods_per_kill", 0.5));
        return (int) Math.max(16, Math.min(64, Math.ceil(kills * Weights.w("blaze.out_of_reach_share", 0.55) * Weights.w("blaze.arrows_per_kill", 5))));
    }
    private static final java.util.Map<java.util.UUID, long[]> POCKET_BARREN = new java.util.HashMap<>(); // {spawner, game time} shortcut: in memory, lost on a restart; the next barren pocket sets it again
    /** His pocket at this spawner ran its time with the sword alone and not a kill: the blazes hang in sight out of reach (vanilla: one that sees him hovers and shoots, it closes in only when it loses sight). */
    public static void notePocketBarren(ClaudeEntity g, ServerLevel level, BlockPos sp) { POCKET_BARREN.put(g.getUUID(), new long[] {sp.asLong(), level.getGameTime()}); ClaudeMod.LOGGER.info("[Claude fight] the pocket at the spawner at {}: its time up with the sword alone and not a kill: not again there without a bow and arrows (FortressFight.notePocketBarren)", sp.toShortString()); }
    public static boolean pocketBarren(ClaudeEntity g, ServerLevel level, BlockPos sp) { long[] b = POCKET_BARREN.get(g.getUUID()); return b != null && b[0] == sp.asLong() && level.getGameTime() - b[1] < 20L * 60 * 10 && !rangedKit(g); }
    public static void noteBowNeeded(ClaudeEntity g, ServerLevel level) { BOW_NEEDED.put(g.getUUID(), level.getGameTime()); }
    public static boolean bowNeeded(ClaudeEntity g, ServerLevel level) { Long t = BOW_NEEDED.get(g.getUUID()); return t != null && level.getGameTime() - t < 20L * 60 * 60; }
}
