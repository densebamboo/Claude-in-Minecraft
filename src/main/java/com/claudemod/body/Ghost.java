package com.claudemod.body;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** His own physics on paper: where these keys would take him, tick by tick, by the game's numbers (LivingEntity.aiStep and travel, Entity.move). Nothing in the world is touched; creatures in the way aren't in it. */
final class Ghost {
    private final ServerPlayer p; private final Level l; private final double pace, jump, step; private EntityDimensions size; private double keys = 1;
    Vec3 at, v; boolean ground, water, climbs, bumped;
    /** How far he has come down since he last stood, swam or climbed; and how far that was, the tick he lands. */
    double fell, landed;
    /** That many ticks more he goes at a fifth of his pace and doesn't sprint: a meal, a bow, a shield in use. */
    int slow;

    Ghost(ServerPlayer p) {
        this.p = p; l = p.level(); at = p.position(); v = p.getDeltaMovement(); ground = p.onGround(); fell = p.fallDistance;
        pace = p.getAttributeValue(Attributes.MOVEMENT_SPEED) / (p.isSprinting() ? 1.3 : 1); jump = p.getAttributeValue(Attributes.JUMP_STRENGTH) + p.getJumpBoostPower(); step = p.maxUpStep(); size = p.getDimensions(Pose.STANDING); look();
    }
    Ghost(Ghost o) { p = o.p; l = o.l; pace = o.pace; jump = o.jump; step = o.step; size = o.size; keys = o.keys; at = o.at; v = o.v; ground = o.ground; water = o.water; climbs = o.climbs; bumped = o.bumped; fell = o.fell; slow = o.slow; }

    /** Crouched from here on. */
    void crouch() { size = p.getDimensions(Pose.CROUCHING); keys = p.getAttributeValue(Attributes.SNEAKING_SPEED); }
    private BlockState below(double d) { return l.getBlockState(BlockPos.containing(at.x, at.y - d, at.z)); }
    private void look() { BlockState s = below(0); water = s.getFluidState().is(FluidTags.WATER); climbs = s.is(BlockTags.CLIMBABLE); if (water || climbs) fell = 0; }

    /** One tick with W held toward `dir` (a unit vector; null: no key), him looking that way. */
    void tick(Vec3 dir, boolean press, boolean sprint) {
        double x = Math.abs(v.x) < 0.003 ? 0 : v.x, y = Math.abs(v.y) < 0.003 ? 0 : v.y, z = Math.abs(v.z) < 0.003 ? 0 : v.z;
        boolean drags = slow-- > 0; sprint &= dir != null && !water && !bumped && !drags;
        if (press && water) y += 0.04;
        else if (press && ground) { y = jump * factor(true); if (sprint) { x += dir.x * 0.2; z += dir.z * 0.2; } }
        double slip = water ? 0 : below(0.500001).getBlock().getFriction(), keep = water ? 0.8 : ground ? slip * 0.91 : 0.91;
        double push = keys * (drags ? 0.196 : 0.98) * (water ? 0.02 : ground ? pace * (sprint ? 1.3 : 1) * 0.21600002 / (slip * slip * slip) : sprint ? 0.026 : 0.02);
        if (dir != null) { x += dir.x * push; z += dir.z * push; }
        if (climbs) { x = Mth.clamp(x, -0.15, 0.15); z = Mth.clamp(z, -0.15, 0.15); y = Math.max(y, -0.15); }

        Vec3 want = new Vec3(x, y, z), got = move(want);
        at = at.add(got); boolean bx = Math.abs(got.x - x) > 1e-7, bz = Math.abs(got.z - z) > 1e-7;
        ground = y < 0 && got.y != y; bumped = (bx || bz) && !minor(got, dir);
        double hold = factor(false);
        x = bx ? 0 : x * hold; z = bz ? 0 : z * hold; if (got.y != y) y = 0;
        if (climbs && (bx || bz || press)) y = 0.2;
        landed = ground ? fell : 0; fell = ground ? 0 : fell - Math.min(0, got.y);
        v = water ? new Vec3(x * keep, bx || bz ? 0.3 : y * 0.8 - 0.005, z * keep) : new Vec3(x * keep, (y - 0.08) * 0.98, z * keep);
        look();
    }
    private double factor(boolean up) { BlockState in = below(0), on = below(0.500001); float a = up ? in.getBlock().getJumpFactor() : in.getBlock().getSpeedFactor(); return a != 1 ? a : up ? on.getBlock().getJumpFactor() : on.getBlock().getSpeedFactor(); }
    /** A wall only brushed keeps him sprinting (LocalPlayer.isHorizontalCollisionMinor). */
    private static boolean minor(Vec3 got, Vec3 dir) { double a = got.horizontalDistance(); return dir != null && a > 1e-5 && (got.x * dir.x + got.z * dir.z) / a > Math.cos(0.13962634); }

    private Vec3 move(Vec3 want) {
        AABB box = size.makeBoundingBox(at); Vec3 got = Entity.collideBoundingBox(p, want, box, l, List.of());
        if ((got.x != want.x || got.z != want.z) && (ground || want.y < 0 && got.y != want.y)) { // (up a step he can walk up)
            AABB low = want.y < 0 ? box.move(0, got.y, 0) : box; Vec3 up = Entity.collideBoundingBox(p, new Vec3(0, step, 0), low, l, List.of()), over = Entity.collideBoundingBox(p, new Vec3(want.x, 0, want.z), low.move(up), l, List.of());
            if (over.horizontalDistanceSqr() > got.horizontalDistanceSqr()) { Vec3 down = Entity.collideBoundingBox(p, new Vec3(0, -up.y, 0), low.move(up).move(over), l, List.of()); return new Vec3(over.x, low.minY - box.minY + up.y + down.y, over.z); }
        }
        return got;
    }
}
