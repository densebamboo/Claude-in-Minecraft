package com.claudemod.entity.goals;

import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A lit creeper by him or them: his moves priced on its fuse clock (Day to Day 12-12/12-13; stages 2271-2273; World 20 01:34 and 02:12, a hit then a walk backwards and it blew on him).
 *  Vanilla: it swells one a tick while the one it lit for is within 7 and in sight (SwellGoal keeps that target: a hit that turns it on him doesn't move its fuse), stands still while it swells, runs back down past 7 and goes at 30.
 *  His hit knocks it 0.4 away from him, a sprint-hit 0.5 more along his facing: ~3.4 blocks (the first tick's friction is the ground's, then ~10 in the air).
 *  The blast (radius 3) hurts nobody past 6 from its spot; a shield warm (5 ticks up) and facing it takes all of it, for its holder only.
 *  So: sprint-hits from the side away from them carry it off them; a sprint away past 7 (never a walk backwards) runs its fuse down when it lit for him; the shield when neither does. */
final class CreeperDefuse {
    static final int FUSE = 30; // Creeper.maxSwell
    enum Kind { HIT, RUN, SHIELD, HIDE }
    /** HIT: from stand (here: where he is), hits of them, the first in inTicks; RUN: along dir; SHIELD: up, facing it. Then: defused (at endTick) or the bang's hurt on them and on him. */
    record Plan(Kind kind, Vec3 stand, boolean here, int hits, int inTicks, Vec3 dir, boolean defused, int endTick, double hurtThem, double hurtHim, double score) {}

    /** Ticks to the bang: its swell climbs to 30, one a tick (getSwelling is swell / 28). */
    static int fuseLeft(Creeper c) { return FUSE - Math.round(c.getSwelling(1f) * (FUSE - 2)); }

    /** How far he's got k ticks after turning to run: a tick to turn, then the push (0.13 a tick sprinting, 0.1 walking; grass/stone friction 0.546) up to ~0.28 (~0.22 walking). */
    static final double[] RUN = runs(0.1274), WALK = runs(0.098);
    private static double[] runs(double a) { double[] r = new double[80]; double d = 0, v = 0; for (int k = 2; k < 80; k++) { d += v + a; v = (v + a) * 0.546; r[k] = d; } return r; }

    /** His best move: hits (from where he is if it's in reach, or from a spot round it he gets to in time, then a sprint away), a sprint away along an open line, out of its sight round a bend, or the shield; null with none (nothing open, no shield).
     *  charge: ticks till his weapon's swing is back (a swap to it resets it, vanilla); shieldWarm: ticks till his shield blocks (0: up and blocking; -1: none); delay: his weapon's swing time.
     *  (World 21 00:20:59-00:21:01, death 95: "in 0 ticks" priced with cobblestone in hand; the walls of his mine's bends uncounted, "defused" each time; the shield up at 16 ticks dropped at 5 for a hit, 24.2 on him; stages 2288, 2289) */
    static Plan plan(ClaudeEntity g, Creeper c, LivingEntity them, Entity litFor, boolean sprint, boolean inReach, int charge, int shieldWarm, double delay) { return plan(g, c, them, litFor, sprint, inReach, charge, shieldWarm, delay, java.util.List.of()); }
    /** shooters: the others on him with a bow or a crossbow; a spot in one's line is no hide (s1-171a 18:12:37-47: the bend "out of its sight" was in a stray's line, the creeper re-lit ~60 times in 10 s and the stray shot him there, 15 -> 5; stage 2624). */
    static Plan plan(ClaudeEntity g, Creeper c, LivingEntity them, Entity litFor, boolean sprint, boolean inReach, int charge, int shieldWarm, double delay, java.util.List<? extends Entity> shooters) {
        int left = fuseLeft(c), every = (int) Math.ceil(0.9 * delay);
        double ground = c.onGround() ? c.getY() : floor(c.level(), c);
        double[] run = sprint ? RUN : WALK;
        Plan best = null;
        for (int i = -1; i < 48; i++) { // hits
            Vec3 s = i < 0 ? g.position() : new Vec3(c.getX() + (i < 24 ? 2.4 : 2.9) * Math.cos(i * Math.PI / 12), g.getY(), c.getZ() + (i < 24 ? 2.4 : 2.9) * Math.sin(i * Math.PI / 12));
            if (i < 0 ? !inReach : !standable(g, s, g.position())) continue;
            int t1 = Math.max(i < 0 ? 0 : (int) Math.ceil(Math.hypot(s.x - g.getX(), s.z - g.getZ()) / 0.25), charge); // (his sprint: ~0.28 a tick once going)
            double dx = c.getX() - s.x, dz = c.getZ() - s.z, d = Math.hypot(dx, dz);
            if (d < 0.1 || t1 >= left - 1) continue;
            for (int hits = 1; hits <= 3; hits++) best = better(best, judge(g, c, them, litFor, Kind.HIT, s, i < 0, hits, t1, new Vec3(-dx / d, 0, -dz / d), every, left, sprint, run, ground));
        }
        double wx = g.getX() - c.getX(), wz = g.getZ() - c.getZ(), w = Math.hypot(wx, wz); if (w < 0.1) { wx = 1; wz = 0; w = 1; }
        for (int a : new int[] {0, 30, -30, 60, -60, 90, -90, 120, -120}) { // runs: straight away first, then round
            double th = Math.toRadians(a), ux = (wx * Math.cos(th) - wz * Math.sin(th)) / w, uz = (wx * Math.sin(th) + wz * Math.cos(th)) / w;
            Vec3 dir = new Vec3(ux, 0, uz);
            if (!standable(g, g.position().add(dir.scale(3)), g.position()) || !standable(g, g.position().add(dir.scale(6)), g.position())) continue;
            best = better(best, judge(g, c, them, litFor, Kind.RUN, g.position(), true, 0, 0, dir, every, left, sprint, run, ground));
        }
        if (shieldWarm >= 0 && left > shieldWarm) best = better(best, judge(g, c, them, litFor, Kind.SHIELD, g.position(), true, 0, 0, Vec3.ZERO, every, left, sprint, run, ground)); // (5 ticks up before it blocks; up already, what's left of that: never lowered at the last ticks for a worse move)
        if (litFor == g) best = better(best, hide(g, c, left, sprint, shooters));
        return best;
    }

    /** Out of its sight in time: the nearest spot his feet get to round a bend (or past its 7) before the bang. Vanilla's SwellGoal swells only while it sees the one it lit for; out of sight its swell runs back down. Its first step is `stand`. */
    static Plan hide(ClaudeEntity g, Creeper c, int left, boolean sprint, java.util.List<? extends Entity> shooters) {
        Level lv = g.level(); BlockPos start = g.blockPosition(); Vec3 eye = c.getEyePosition(); double speed = sprint ? 0.26 : 0.2;
        int maxSteps = (int) Math.min(12, (left - 3) * speed); if (maxSteps < 1) return null;
        java.util.Map<BlockPos, BlockPos> parent = new java.util.HashMap<>(); java.util.Map<BlockPos, Integer> dist = new java.util.HashMap<>(); java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
        parent.put(start, start); dist.put(start, 0); q.add(start);
        while (!q.isEmpty()) {
            BlockPos p = q.poll(); int d = dist.get(p);
            if (d > 0) {
                Vec3 at = new Vec3(p.getX() + 0.5, p.getY() + g.getEyeHeight(), p.getZ() + 0.5);
                boolean hidden = lv.clip(new net.minecraft.world.level.ClipContext(eye, at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, c)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
                boolean far = c.position().distanceToSqr(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) > 49;
                int t = 2 + (int) Math.ceil(d / speed);
                if ((hidden || far) && t < left - 1 && shooters.stream().noneMatch(sh -> com.claudemod.entity.life.Perception.clear((net.minecraft.server.level.ServerLevel) lv, sh.getEyePosition(), at))) { BlockPos s = p; while (!parent.get(s).equals(start)) s = parent.get(s); Vec3 to = Vec3.atBottomCenterOf(s);
                    return new Plan(Kind.HIDE, to, false, 0, 0, to.subtract(g.position()).normalize(), true, t, 0, 0, 400 - t); }
            }
            if (d >= maxSteps) continue;
            for (net.minecraft.core.Direction dd : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int dy = -1; dy <= 1; dy++) {
                BlockPos n = p.relative(dd).above(dy); if (parent.containsKey(n) || !standCell(lv, n) || dy > 0 && !lv.getBlockState(p.above(2)).getCollisionShape(lv, p.above(2)).isEmpty()) continue;
                parent.put(n, p); dist.put(n, d + 1); q.add(n);
            }
        }
        return null;
    }
    private static boolean standCell(Level lv, BlockPos f) {
        return lv.getBlockState(f).getCollisionShape(lv, f).isEmpty() && lv.getBlockState(f.above()).getCollisionShape(lv, f.above()).isEmpty() && lv.getFluidState(f).isEmpty() && lv.getFluidState(f.above()).isEmpty()
                && !lv.getBlockState(f.below()).getCollisionShape(lv, f.below()).isEmpty();
    }
    /** How far his body goes along dir from `from` before a wall stops it (up to 8). */
    static double free(ClaudeEntity g, Vec3 from, Vec3 dir) {
        Level lv = g.level(); net.minecraft.world.phys.AABB b = g.getBoundingBox().move(from.x - g.getX(), from.y - g.getY(), from.z - g.getZ());
        for (double s = 0.2; s <= 8; s += 0.2) if (!lv.noCollision(g, b.move(dir.x * s, 0, dir.z * s))) return s - 0.2;
        return 8;
    }

    private static Plan better(Plan a, Plan b) { return b == null ? a : a == null || b.score() > a.score() ? b : a; } // (no hiding spot: null)

    /** One move played out tick by tick: its flight under his hits, his way (to the spot, chasing 2.6 behind it between hits, then away along dir), its fuse following the one it lit for. */
    static Plan judge(ClaudeEntity g, Creeper c, LivingEntity them, Entity litFor, Kind kind, Vec3 spot, boolean here, int hits, int t1, Vec3 dir, int every, int left, boolean sprint, double[] run, double ground) {
        Level lv = c.level();
        double x = c.getX(), y = c.getY(), z = c.getZ(), vx = c.getDeltaMovement().x, vy = c.getDeltaMovement().y, vz = c.getDeltaMovement().z, px = g.getX(), pz = g.getZ(), lx = px, lz = pz;
        boolean on = c.onGround(); int done = 0, last = 0, end = left; boolean defused = false;
        double runFree = kind == Kind.RUN ? free(g, g.position(), dir) : 8, awayFree = 8; // (his own way's walls: a sprint "away" into the bend's wall gets no farther than it)
        net.minecraft.world.phys.AABB box = c.getBoundingBox();
        for (int k = 0; k < left; k++) {
            if (kind == Kind.RUN) { double r = Math.min(run[Math.min(k, 79)], runFree); px = g.getX() + dir.x * r; pz = g.getZ() + dir.z * r; }
            else if (kind == Kind.HIT) {
                if (done == 0) { double f = t1 == 0 ? 1 : Math.min(1, (double) k / t1); px = g.getX() + (spot.x - g.getX()) * f; pz = g.getZ() + (spot.z - g.getZ()) * f; }
                else if (done < hits) { px = x + dir.x * 2.6; pz = z + dir.z * 2.6; }
                else { double r = Math.min(run[Math.min(k - last, 79)], awayFree); px = lx + dir.x * r; pz = lz + dir.z * r; } }
            double ax = litFor == g ? px : litFor.getX(), ay = litFor == g ? g.getY() : litFor.getY(), az = litFor == g ? pz : litFor.getZ();
            if ((x - ax) * (x - ax) + (y - ay) * (y - ay) + (z - az) * (z - az) > 49) { defused = true; end = k; break; }
            if (kind == Kind.HIT && done < hits && k >= t1 && (k - t1) % every == 0) { // LivingEntity.hurt's knockback(0.4), then Player.attack's sprint knockback(0.5) along his facing
                vx = vx / 2 - dir.x * 0.4; vz = vz / 2 - dir.z * 0.4; if (on) vy = Math.min(0.4, vy / 2 + 0.4);
                if (sprint) { vx = vx / 2 - dir.x * 0.5; vz = vz / 2 - dir.z * 0.5; if (on) vy = Math.min(0.4, vy / 2 + 0.5); }
                lx = x + dir.x * 2.6; lz = z + dir.z * 2.6; last = k; done++; if (done == hits) { lx = px; lz = pz; awayFree = free(g, new Vec3(lx, g.getY(), lz), dir); } } // (away from where he stands at the last hit)
            double f = on ? 0.546 : 0.91; // (grass/stone 0.6 x 0.91 on the ground, 0.91 in the air)
            net.minecraft.world.phys.AABB at = box.move(x - c.getX(), y - c.getY(), z - c.getZ()); // a wall stops it: its box, axis by axis as the game moves it (its middle alone carried it 0.3 into the dead end's wall: "defused" where it hadn't moved)
            if (!lv.noCollision(c, at.move(vx, 0, 0))) vx = 0;
            if (!lv.noCollision(c, at.move(vx, 0, vz))) vz = 0;
            x += vx; z += vz; y += vy;
            if (y <= ground) { y = ground; vy = 0; on = true; } else { on = false; vy = (vy - 0.08) * 0.98; }
            vx *= f; vz *= f;
        }
        double hurtThem = 0, hurtHim = 0;
        if (!defused) {
            if (them != null) hurtThem = blastOn(them, Math.sqrt((x - them.getX()) * (x - them.getX()) + (y - them.getY()) * (y - them.getY()) + (z - them.getZ()) * (z - them.getZ())));
            if (kind != Kind.SHIELD) hurtHim = blastOn(g, Math.sqrt((x - px) * (x - px) + (y - g.getY()) * (y - g.getY()) + (z - pz) * (z - pz)));
        }
        double score = -hurtThem * 1000 - hurtHim * 10 + (defused ? 400 - end + (kind == Kind.HIT ? 6 : 0) : 0); // them unhurt first, then no bang at all (soonest; a hit worth a few ticks: it's hurt), then the least on him
        return new Plan(kind, spot, here, hits, t1, dir, defused, end, hurtThem, hurtHim, score);
    }

    /** The blast's hurt on e d off its spot (radius 3, so out to 6), by the difficulty, through e's armor. */
    static double blastOn(LivingEntity e, double d) {
        double i = 1 - d / 6; if (i <= 0) return 0;
        double raw = (int) ((i * i + i) / 2 * 7 * 6 + 1);
        raw = switch (e.level().getDifficulty()) { case PEACEFUL -> 0; case EASY -> Math.min(raw / 2 + 1, raw); case HARD -> raw * 1.5; default -> raw; };
        return net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(e, (float) raw, e.damageSources().generic(), e.getArmorValue(), (float) e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS));
    }

    /** A spot he can stand on at his level, with a clear line to it from `from`. */
    static boolean standable(ClaudeEntity g, Vec3 s, Vec3 from) {
        Level lv = g.level(); BlockPos f = BlockPos.containing(s.x, s.y + 0.1, s.z);
        return lv.getBlockState(f).getCollisionShape(lv, f).isEmpty() && lv.getBlockState(f.above()).getCollisionShape(lv, f.above()).isEmpty() && lv.getFluidState(f).isEmpty()
                && !lv.getBlockState(f.below()).getCollisionShape(lv, f.below()).isEmpty()
                && lv.clip(new net.minecraft.world.level.ClipContext(from.add(0, 0.5, 0), s.add(0, 0.5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private static double floor(Level lv, Creeper c) {
        BlockPos p = c.blockPosition();
        for (int k = 0; k < 5; k++, p = p.below()) if (!lv.getBlockState(p.below()).getCollisionShape(lv, p.below()).isEmpty()) return p.getY();
        return c.getY() - 5;
    }
}
