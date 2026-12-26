package com.claudemod.body;

import java.util.function.Supplier;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.mind.Job;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * On his elytra. Each tick the game's own formula (LivingEntity.travel) tells where a steady angle would bring him down; he holds the one that ends at the spot, turns off what's in the way, and circles while he's too high for any.
 * A rocket each time the glide alone falls short. shortcut: without rockets no dive and climb by turns, which loses no height but needs 60 blocks of free air under him; add it when he has to cross wide land without any.
 */
final class Fly implements Move {
    /** The steepest: beyond it he'd come down faster than half a block a tick, and only then does it hurt. */
    private static final double STEEP = 35;
    /** What a rocket is good for, rather less: one of the shortest took him 260 from flat ground (stage 3380). */
    private static final int EACH = 200;
    private static final int[] TURNS = {0, 15, -15, 30, -30, 50, -50, 75, -75, 110, -110}, UP = {0, 20, 40};
    private final Supplier<BlockPos> to; private final double within; private BlockPos named, goal; private boolean flew; private int tries, downs, lit = -99, had = -1;
    Fly(Supplier<BlockPos> to, double within) { this.to = to; this.within = Math.max(3, within); }

    @Override public String now() { return "flying to " + Job.xyz(to.get()); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        BlockPos at = to.get(); if (goal == null || !at.equals(named) || g.tickCount % 10 == 0) { named = at; goal = ground(g, at); } Vec3 p = g.position(), way = Vec3.atBottomCenterOf(goal).subtract(p); double d = way.horizontalDistance(), h = Math.max(0.1, p.y - goal.getY()); float there = Ride.yaw(way); int slot = rocket(g); int more = g.getInventory().items.stream().filter(Fly::rocket).mapToInt(ItemStack::getCount).sum(); had = Math.max(had, more); String on = had == more ? "" : ", " + (had - more) + " firework rocket(s) used";
        if (g.mayFly() && !g.isFallFlying()) return hover(g, k, way, d);
        if (!g.isFallFlying()) {
            boolean stands = g.onGround() || g.isInWater(); double far = reach(0.28, 0, h + 1.2, 0); boolean short_ = far + within < d; if (flew && stands) { if (d <= within) return End.done("you're down at " + Job.xyz(g.blockPosition()) + on); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] down at {}, {} beside it: named {}, aimed at {}, that ground seen {}, land there {} (Fly.tick)", Job.xyz(g.blockPosition()), Math.round(d), Job.xyz(at), Job.xyz(goal), Way.seen(g, goal.below()), FarSight.there(g.level(), at, at)); if (++downs > 5 || short_ && (slot < 0 || d < 80)) return End.cant("you came down at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + on); flew = false; tries = 0; } // (on a roof or a hilltop: off again)
            if (!g.getItemBySlot(EquipmentSlot.CHEST).canElytraFly(g)) return End.cant("you wear no elytra that still carries you"); Vec3 dir = Vec3.directionFromRotation(0, there); k.walk = dir;
            if (stands) {
                if (far + more * EACH + within < d) return End.cant("from up here you'd glide about " + Math.round(far) + " blocks" + (more == 0 ? "" : ", and about " + EACH + " more with each of your " + more + " firework rockets") + ", and it's " + Math.round(d) + ": from higher up, or with " + (more == 0 ? "" : "more ") + "firework rockets on you, you'd get there"); if (short_ && d < 80) return End.cant("it's " + Math.round(d) + " off and you're not high enough to glide there; a rocket would carry you past it");
                if (++tries > 100) return End.cant("you don't get off the ground here: jump off where nothing is in front of you"); if (short_ && g.getInventory().selected != slot) { k.walk = Vec3.ZERO; k.slot = slot; return null; } k.sprint = k.jump = true;
            } else if (g.getDeltaMovement().y < 0 && !g.onClimbable() && g.tryToStartFallFlying()) flew = true; // (the jump key once more, in the air)
            return null;
        }
        Vec3 v = g.getDeltaMovement(); double pace = v.horizontalDistance(), far = reach(pace, v.y, h, 0), pitch = 0; int turn = 0;
        boolean burns = g.tickCount - lit < 3 || !g.level().getEntitiesOfClass(FireworkRocketEntity.class, g.getBoundingBox().inflate(4), r -> r.getOwner() == g).isEmpty();
        if (burns) pitch = far < d + 20 ? -30 : 0;
        else if (far < d - 1) { if (slot >= 0 && d >= 80) { pitch = -30; k.slot = slot; if (g.getInventory().selected == slot) { k.use = InteractionHand.MAIN_HAND; lit = g.tickCount; } } }
        else if (reach(pace, v.y, h, STEEP) > d) { pitch = h < 25 ? STEEP : 30; turn = d < 60 ? 90 : 60; }
        else { double lo = 0, hi = STEEP; for (int i = 0; i < 8; i++) { double mid = (lo + hi) / 2; if (reach(pace, v.y, h, mid) > d) lo = mid; else hi = mid; } pitch = lo; }
        double best = pitch; int off = turn, most = -1; search: for (int o : TURNS) for (int u : UP) { int free = free(g, v, pitch - u, there + turn + o, burns, goal); if (free > most) { most = free; best = pitch - u; off = turn + o; } if (free >= AHEAD) break search; }
        k.look = g.getEyePosition().add(Vec3.directionFromRotation((float) best, there + off).scale(8)); k.exact = true; return null;
    }

    /** As in creative, where something lets him: up, straight there, over what's in the way (under a roof round it), and down. shortcut: from under a roof he finds only what a turn to the side leads out of. */
    private End hover(ClaudeEntity g, Keys k, Vec3 way, double d) {
        if (!g.getAbilities().flying) {
            if (flew) { if (d <= within) return End.done("you're down at " + Job.xyz(g.blockPosition())); flew = false; if (++downs > 5) return End.cant("you came down at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it"); }
            k.jump = g.tickCount % 2 == 0; return ++tries > 60 ? End.cant("you don't get off the ground here") : null; // (the jump key twice)
        }
        flew = true; AABB box = g.getBoundingBox(); Vec3 dir = Vec3.directionFromRotation(0, Ride.yaw(way)); double glides = g.getDeltaMovement().horizontalDistance() / 0.09; /* (it leaves him 0.91 of it a tick) */ boolean open = open(g, box, dir, Math.min(d, 14)); k.look = g.getEyePosition().add(dir.scale(8));
        if (d < best - 0.5) { best = d; since = g.tickCount; } else if (d > 0.4 && g.tickCount - since > 300) return End.cant("you get no closer than " + Math.round(best) + " blocks, you're at " + Job.xyz(g.blockPosition()) + " on the wing: something is in front of you and over you");
        if (d < 0.4 || d <= within && !open) { k.sneak = true; return g.isInWater() ? End.done("you're down at " + Job.xyz(g.blockPosition()) + ", in the water") : null; }
        boolean up = g.level().noCollision(g, box.move(0, 1, 0)); if (up && (!open || way.y > -0.2)) { k.jump = true; if (!open) return null; }
        if (!open) for (int o : TURNS) { Vec3 side = Vec3.directionFromRotation(0, Ride.yaw(way) + o); if (open(g, box, side, 3)) { k.walk = side; return null; } }
        if (glides < d) k.walk = dir; k.sprint = d > 20; return null;
    }
    private double best = 1e9; private int since;
    private static boolean open(ClaudeEntity g, AABB box, Vec3 dir, double far) { for (double n = Math.min(1, far); n <= far; n++) if (!g.level().noCollision(g, box.move(dir.scale(n)))) return false; return true; }

    /** The ground there, as far as he has seen it: a height is easily named a few blocks off. Not seen yet: as it was named, till he comes closer. */
    private static BlockPos ground(ClaudeEntity g, BlockPos at) {
        if (!FarSight.there(g.level(), at, at)) return at; Way w = new Way(g); BlockPos q = at; while (full(g, w, q) && q.getY() < g.level().getMaxBuildHeight()) q = q.above();
        for (; q.getY() > g.level().getMinBuildHeight(); q = q.below()) { if (full(g, w, q.below())) return q; if (!w.seen(q.getX(), q.getY() - 1, q.getZ())) break; } return at;
    }
    private static boolean full(ClaudeEntity g, Way w, BlockPos q) { var s = g.level().getBlockState(q); return (!s.getFluidState().isEmpty() || !s.getCollisionShape(g.level(), q).isEmpty()) && w.seen(q.getX(), q.getY(), q.getZ()); }
    private static final int AHEAD = 50;
    /** So many ticks nothing is in his way like that; AHEAD where it's the spot itself he comes down on. Land that isn't there yet stops nobody. */
    private int free(ClaudeEntity g, Vec3 v, double pitch, double yaw, boolean burns, BlockPos goal) {
        AABB box = g.getDimensions(Pose.FALL_FLYING).makeBoundingBox(g.position()); double[] a = {v.x, v.y, v.z}; float f = (float) Math.toRadians(pitch); double sin = Math.sin(f), cos = Math.cos(f), x = -Math.sin(Math.toRadians(yaw)), z = Math.cos(Math.toRadians(yaw));
        for (int n = 0; n < AHEAD; n++) {
            step(a, sin, cos, x, z, burns && n < Math.max(3, 24 - g.tickCount + lit)); box = box.move(a[0], a[1], a[2]); if (!FarSight.there(g.level(), BlockPos.containing(box.minX - 1, box.minY, box.minZ - 1), BlockPos.containing(box.maxX + 1, box.maxY, box.maxZ + 1))) return AHEAD; // (the game looks one block round the box)
            if (!g.level().noCollision(g, box)) return box.getCenter().subtract(Vec3.atBottomCenterOf(goal)).horizontalDistance() <= within && box.minY >= goal.getY() - 2 ? AHEAD : n;
        } return AHEAD;
    }
    /** How far along a steady angle takes him till he's that much lower. */
    private static double reach(double pace, double sink, double h, double pitch) { double[] a = {pace, sink, 0}; double f = Math.toRadians(pitch), sin = Math.sin(f), cos = Math.cos(f), x = 0, y = 0; for (int n = 0; n < 4000 && y > -h; n++) { step(a, sin, cos, 1, 0, false); x += a[0]; y += a[1]; } return x; }
    /** One tick on elytra, looking that way: LivingEntity.travel, and the push of a rocket (FireworkRocketEntity.tick). */
    private static void step(double[] v, double sin, double cos, double x, double z, boolean burns) {
        double lx = x * cos, ly = -sin, lz = z * cos; if (burns) { v[0] += lx * 0.1 + (lx * 1.5 - v[0]) * 0.5; v[1] += ly * 0.1 + (ly * 1.5 - v[1]) * 0.5; v[2] += lz * 0.1 + (lz * 1.5 - v[2]) * 0.5; }
        double pace = Math.sqrt(v[0] * v[0] + v[2] * v[2]), lift = cos * cos; v[1] += 0.08 * (-1 + lift * 0.75);
        if (v[1] < 0) { double up = v[1] * -0.1 * lift; v[0] += x * up; v[1] += up; v[2] += z * up; } if (sin < 0) { double up = pace * -sin * 0.04; v[0] -= x * up; v[1] += up * 3.2; v[2] -= z * up; }
        v[0] = (v[0] + (x * pace - v[0]) * 0.1) * 0.99; v[1] *= 0.98; v[2] = (v[2] + (z * pace - v[2]) * 0.1) * 0.99;
    }
    /** One that only pushes: with a star in it, it goes off in his face. */
    private static int rocket(ClaudeEntity g) { var inv = g.getInventory(); if (rocket(inv.getSelected())) return inv.selected; for (int i = 0; i < 36; i++) if (rocket(inv.items.get(i))) return i; return -1; }
    private static boolean rocket(ItemStack s) { var f = s.get(DataComponents.FIREWORKS); return s.is(Items.FIREWORK_ROCKET) && (f == null || f.explosions().isEmpty()); }
}
