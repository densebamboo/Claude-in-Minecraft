package com.claudemod.body;

import java.util.function.Supplier;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.mind.Job;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.phys.Vec3;

/**
 * On something that carries him, whatever it is: a boat, a horse, a mod's wagon. He drives it with a player's keys and goes by what they do to it: a creature goes where he looks, anything else is turned with left and right and pushed with ahead.
 * Straight there. shortcut: no way round what's in between, he's told where it stopped and goes on in legs; a planned one when that's too slow for him.
 */
final class Ride implements Move {
    private final Supplier<BlockPos> to; private final double within; private Entity on; private Vec3 was; private float facing; private double near = 1e9, turn; private int nearAt = -1, went, held;
    Ride(Supplier<BlockPos> to, double within) { this.to = to; this.within = Math.max(2.5, within); }

    @Override public String now() { return "riding to " + Job.xyz(to.get()); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        Entity v = g.getVehicle(); Vec3 p = g.position(); if (on == null && v != null) { on = v; was = p; facing = v.getYRot(); nearAt = g.tickCount; } String what = name(on); if (v != on) return End.cant("you're off the " + what + ", at " + Job.xyz(g.blockPosition()));
        Vec3 way = Vec3.atBottomCenterOf(to.get()).subtract(p).multiply(1, 0, 1), go = p.subtract(was).multiply(1, 0, 1); double d = way.length(), pace = go.length(); was = p; String still = ". You're still on the " + what + "; `go` with `on_foot` gets off it";
        if (d <= within) return End.done("you're at " + Job.xyz(g.blockPosition()) + still); if (d < near - 0.5) { near = d; nearAt = g.tickCount; } if (pace > 0.02) went++;
        if (g.tickCount - nearAt >= (went == 0 ? 60 : 100)) return End.cant((went == 0 ? "the " + what + " doesn't go by your keys" : "the " + what + " gets no nearer") + ": you're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        boolean reins = v instanceof LivingEntity, own = v.getControllingPassenger() == g; float is = reins ? yaw(way) : own || pace < 0.02 ? own ? v.getYRot() : facing : yaw(go); turn = Mth.lerp(0.3, turn, Mth.wrapDegrees(is - facing)); facing = is; // (what he sits on may be a part of something bigger that turns and not itself: then the way it goes is the way it faces)
        String no = pace > 0.02 || reins ? ahead(g, p, Vec3.directionFromRotation(0, is), 2 + pace * 15) : ""; if (!no.isEmpty()) return End.cant("you stopped: " + no + ". You're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        double off = Mth.wrapDegrees(yaw(way) - is) - turn * 6; Vec3 a = Vec3.directionFromRotation(0, is); k.look = g.getEyePosition().add(a.scale(8)); k.exact = true; // (a turn goes on a while after the key is let go)
        boolean push = d > within + pace * (reins ? 1 : 8) && (reins || !own || Math.abs(off) < 60); if (push) k.walk = a; if (Math.abs(off) > 5) k.walk = k.walk.add(Vec3.directionFromRotation(0, is + (off > 0 ? 90 : -90)));
        if (push && v.horizontalCollision && v instanceof PlayerRideableJumping j && j.canJump() && j.getJumpCooldown() == 0 && ++held > 10) { held = 0; k.work = () -> { j.onPlayerJump(100); j.handleStartJump(100); }; } // (something it doesn't step up: the jump key held half a second and let go, as high as it jumps; LocalPlayer.aiStep. shortcut: over a ditch it doesn't jump)
        return null;
    }
    static float yaw(Vec3 way) { return (float) Math.toDegrees(Math.atan2(-way.x, way.z)); }
    /** What nobody rides into with his eyes open: a drop of more than three, or lava. */
    private static String ahead(ClaudeEntity g, Vec3 p, Vec3 dir, double far) {
        BlockPos here = floor(g, p); for (double r = 1; r <= far; r++) { Vec3 at = p.add(dir.scale(r)); BlockPos q = BlockPos.containing(at); if (!FarSight.there(g.level(), q, q)) return "the land ahead isn't there yet"; q = floor(g, at); if (g.level().getFluidState(q).is(FluidTags.LAVA)) return "there's lava at " + Job.xyz(q); if (here.getY() - q.getY() > 3) return "at " + Job.xyz(q.atY(here.getY())) + " it goes down " + (here.getY() - q.getY()) + " blocks" + (here.getY() - q.getY() > 15 ? " or more" : ""); }
        return "";
    }
    /** What's under there, from a block over his seat. */
    private static BlockPos floor(ClaudeEntity g, Vec3 at) { BlockPos q = BlockPos.containing(at).above(); for (int n = 0; n < 20 && g.level().getFluidState(q).isEmpty() && g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty(); n++) q = q.below(); return q; }
    static String name(Entity e) { return e == null ? "" : e.getName().getString().toLowerCase(java.util.Locale.ROOT); }
}
