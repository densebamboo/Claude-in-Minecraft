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
    enum Kind { HIT, RUN, SHIELD }
    /** HIT: from stand (here: where he is), hits of them, the first in inTicks; RUN: along dir; SHIELD: up, facing it. Then: defused (at endTick) or the bang's hurt on them and on him. */
    record Plan(Kind kind, Vec3 stand, boolean here, int hits, int inTicks, Vec3 dir, boolean defused, int endTick, double hurtThem, double hurtHim, double score) {}

    /** Ticks to the bang: its swell climbs to 30, one a tick (getSwelling is swell / 28). */
    static int fuseLeft(Creeper c) { return FUSE - Math.round(c.getSwelling(1f) * (FUSE - 2)); }

    /** How far he's got k ticks after turning to run: a tick to turn, then the push (0.13 a tick sprinting, 0.1 walking; grass/stone friction 0.546) up to ~0.28 (~0.22 walking). */
    static final double[] RUN = runs(0.1274), WALK = runs(0.098);
    private static double[] runs(double a) { double[] r = new double[80]; double d = 0, v = 0; for (int k = 2; k < 80; k++) { d += v + a; v = (v + a) * 0.546; r[k] = d; } return r; }

    /** His best move: hits (from where he is if it's in reach, or from a spot round it he gets to in time, then a sprint away), a sprint away along an open line, or the shield; null with none (nothing open, no shield). */
    static Plan plan(ClaudeEntity g, Creeper c, LivingEntity them, Entity litFor, boolean sprint, boolean inReach, int charge, boolean shield) {
        int left = fuseLeft(c), every = (int) Math.ceil(0.9 * g.getCurrentItemAttackStrengthDelay());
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
        if (shield && left >= 6) best = better(best, judge(g, c, them, litFor, Kind.SHIELD, g.position(), true, 0, 0, Vec3.ZERO, every, left, sprint, run, ground)); // (5 ticks up before it blocks)
        return best;
    }

    private static Plan better(Plan a, Plan b) { return a == null || b.score() > a.score() ? b : a; }

    /** One move played out tick by tick: its flight under his hits, his way (to the spot, chasing 2.6 behind it between hits, then away along dir), its fuse following the one it lit for. */
    static Plan judge(ClaudeEntity g, Creeper c, LivingEntity them, Entity litFor, Kind kind, Vec3 spot, boolean here, int hits, int t1, Vec3 dir, int every, int left, boolean sprint, double[] run, double ground) {
        Level lv = c.level();
        double x = c.getX(), y = c.getY(), z = c.getZ(), vx = c.getDeltaMovement().x, vy = c.getDeltaMovement().y, vz = c.getDeltaMovement().z, px = g.getX(), pz = g.getZ(), lx = px, lz = pz;
        boolean on = c.onGround(); int done = 0, last = 0, end = left; boolean defused = false;
        for (int k = 0; k < left; k++) {
            if (kind == Kind.RUN) { px = g.getX() + dir.x * run[Math.min(k, 79)]; pz = g.getZ() + dir.z * run[Math.min(k, 79)]; }
            else if (kind == Kind.HIT) {
                if (done == 0) { double f = t1 == 0 ? 1 : Math.min(1, (double) k / t1); px = g.getX() + (spot.x - g.getX()) * f; pz = g.getZ() + (spot.z - g.getZ()) * f; }
                else if (done < hits) { px = x + dir.x * 2.6; pz = z + dir.z * 2.6; }
                else { double r = run[Math.min(k - last, 79)]; px = lx + dir.x * r; pz = lz + dir.z * r; } }
            double ax = litFor == g ? px : litFor.getX(), ay = litFor == g ? g.getY() : litFor.getY(), az = litFor == g ? pz : litFor.getZ();
            if ((x - ax) * (x - ax) + (y - ay) * (y - ay) + (z - az) * (z - az) > 49) { defused = true; end = k; break; }
            if (kind == Kind.HIT && done < hits && k >= t1 && (k - t1) % every == 0) { // LivingEntity.hurt's knockback(0.4), then Player.attack's sprint knockback(0.5) along his facing
                vx = vx / 2 - dir.x * 0.4; vz = vz / 2 - dir.z * 0.4; if (on) vy = Math.min(0.4, vy / 2 + 0.4);
                if (sprint) { vx = vx / 2 - dir.x * 0.5; vz = vz / 2 - dir.z * 0.5; if (on) vy = Math.min(0.4, vy / 2 + 0.5); }
                lx = x + dir.x * 2.6; lz = z + dir.z * 2.6; last = k; done++; }
            double f = on ? 0.546 : 0.91; // (grass/stone 0.6 x 0.91 on the ground, 0.91 in the air)
            BlockPos nx = BlockPos.containing(x + vx, y + 0.5, z + vz);
            if (!lv.getBlockState(nx).getCollisionShape(lv, nx).isEmpty()) { vx = 0; vz = 0; } // a wall stops it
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
