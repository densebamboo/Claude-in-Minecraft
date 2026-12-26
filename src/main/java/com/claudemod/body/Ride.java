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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;

/**
 * On something that carries him, whatever it is: a boat, a horse, a mod's wagon. He drives it with a player's keys and goes by what they do to it: a creature goes where he looks, anything else is turned with left and right and pushed with ahead.
 * Straight there. shortcut: no way round what's in between, he's told where it stopped and goes on in legs; a planned one when that's too slow for him.
 */
final class Ride implements Move {
    private final Supplier<BlockPos> to; private final double within; private Entity on; private Vec3 was; private float facing; private double near = 1e9, turn; private int nearAt = -1, went, held; private double edge; private boolean over;
    Ride(Supplier<BlockPos> to, double within) { this.to = to; this.within = Math.max(2.5, within); }

    @Override public String now() { return "riding to " + Job.xyz(to.get()); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        Entity v = g.getVehicle(); Vec3 p = g.position(); if (on == null && v != null) { on = v; was = p; facing = v.getYRot(); nearAt = g.tickCount; } String what = name(on); if (v != on) return End.cant("you're off the " + what + ", at " + Job.xyz(g.blockPosition()));
        Vec3 way = Vec3.atBottomCenterOf(to.get()).subtract(p).multiply(1, 0, 1), go = p.subtract(was).multiply(1, 0, 1); double d = way.length(), pace = go.length(); was = p; String still = ". You're still on the " + what + "; `go` with `on_foot` gets off it";
        if (d <= within) return End.done("you're at " + Job.xyz(g.blockPosition()) + still); if (d < near - 0.5) { near = d; nearAt = g.tickCount; } if (pace > 0.02) went++;
        if (g.tickCount - nearAt >= (went == 0 ? 60 : 100)) return End.cant((went == 0 ? "the " + what + " doesn't go by your keys" : "the " + what + " gets no nearer") + (v.horizontalCollision ? BlockPos.betweenClosedStream(v.getBoundingBox().deflate(0, 0.1, 0).move(way.normalize().scale(0.2))).filter(q -> !g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty()).findFirst().map(q -> ", " + Way.name(g.level().getBlockState(q)) + " is in the way at " + Job.xyz(q)).orElse("") : "") + ": you're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        boolean reins = v instanceof LivingEntity, own = v.getControllingPassenger() == g; float is = reins ? yaw(way) : own || pace < 0.02 ? own ? v.getYRot() : facing : yaw(go); turn = Mth.lerp(0.3, turn, Mth.wrapDegrees(is - facing)); facing = is; // (what he sits on may be a part of something bigger that turns and not itself: then the way it goes is the way it faces)
        Vec3 a = Vec3.directionFromRotation(0, is); if (over && v.onGround() && held++ > 1) { over = false; held = 0; } String no = !over && (pace > 0.02 || reins) ? ahead(g, v, p, a, Math.min(d, 2 + pace * 15)) : "";
        double run = edge - 0.3 - pace; boolean leaps = !no.isEmpty() && (run > pace * 10 && jumps(v) || leaps(g, v, a, pace, Math.max(0, run), held + (int) (Math.max(0, run) / pace) + 1)); // (over a ditch: the key goes down ten ticks before the edge and up at it. Till then he only rides up to it)
        if (!no.isEmpty() && !leaps) return End.cant("you stopped: " + no + ". You're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        double off = Mth.wrapDegrees(yaw(way) - is) - turn * 6; k.look = g.getEyePosition().add(a.scale(8)); k.exact = true; // (a turn goes on a while after the key is let go)
        boolean push = d > within + pace * (reins ? 1 : 8) && (reins || !own || Math.abs(off) < 60); if (push) k.walk = a; if (Math.abs(off) > 5) k.walk = k.walk.add(Vec3.directionFromRotation(0, is + (off > 0 ? 90 : -90)));
        if (push && (leaps ? run <= pace * 10 : v.horizontalCollision && !over) && v instanceof PlayerRideableJumping j && j.canJump() && j.getJumpCooldown() == 0 && ++held > (leaps ? run <= 0 ? 0 : 99 : 9)) { int up = up(held); held = 0; over = leaps; k.work = () -> { j.onPlayerJump(up); j.handleStartJump(up); }; } // (something it doesn't step up: the jump key held half a second and let go, as high as it jumps)
        return null;
    }
    static float yaw(Vec3 way) { return (float) Math.toDegrees(Math.atan2(-way.x, way.z)); }
    /** What nobody rides into with his eyes open: a drop of more than three, or lava what carries him can't stand on. edge: how far off that begins. */
    private String ahead(ClaudeEntity g, Entity v, Vec3 p, Vec3 dir, double far) {
        BlockPos here = floor(g, p); for (double r = 1; r <= far; r++) if (!bad(g, v, here, p.add(dir.scale(r))).isEmpty()) for (edge = r - 0.75; ; edge += 0.25) { String no = bad(g, v, here, p.add(dir.scale(edge))); if (!no.isEmpty()) return no; }
        return "";
    }
    private static String bad(ClaudeEntity g, Entity v, BlockPos here, Vec3 at) {
        BlockPos q = BlockPos.containing(at); if (!FarSight.there(g.level(), q, q)) return "the land ahead isn't there yet"; q = floor(g, at); var f = g.level().getFluidState(q); int down = here.getY() - q.getY();
        return f.is(FluidTags.LAVA) && !(v instanceof LivingEntity l && l.canStandOnFluid(f)) ? "there's lava at " + Job.xyz(q) : down > 3 ? "at " + Job.xyz(q.atY(here.getY())) + " it goes down " + down + " blocks" + (down > 15 ? " or more" : "") : "";
    }
    /** How high it jumps, of a hundred, with the key held that many ticks (LocalPlayer.aiStep). */
    static int up(int t) { return (int) ((t < 10 ? t * 0.1 : 0.8 + 0.2 / (t - 9)) * 100); }
    /** It jumps as the game's own horses do. shortcut: a camel's dash and a mod's own leap aren't known, before a ditch he stops with those. */
    private static boolean jumps(Entity v) {
        if (!(v instanceof AbstractHorse h) || !h.canJump()) return false; for (Class<?> k = v.getClass(); k != AbstractHorse.class; k = k.getSuperclass()) for (var m : k.getDeclaredMethods()) if (m.getName().equals("executeRidersJump")) return false; return true;
    }
    /** Its jump, begun `run` further on at this pace with the key held t ticks, comes down on ground, and there's ground for two more blocks: by the game's own steps (AbstractHorse.executeRidersJump, LivingEntity.travel). shortcut: too slow for it, he doesn't go back for a run by himself. */
    private static boolean leaps(ClaudeEntity g, Entity v, Vec3 dir, double pace, double run, int t) {
        if (!jumps(v) || pace < 0.05) return false; LivingEntity h = (LivingEntity) v; double s = up(t) >= 90 ? 1 : 0.4 + 0.4 * up(t) / 90, x = run, y = 0, vx = pace + 0.4 * s, vy = h.getAttributeValue(Attributes.JUMP_STRENGTH) * s; BlockPos here = floor(g, v.position());
        for (int n = 0; n < 100 && y > -3.5; n++) {
            x += vx; var box = v.getBoundingBox().move(dir.x * x, y, dir.z * x); if (!g.level().noCollision(v, box)) return false;
            if (!g.level().noCollision(v, box.move(0, vy, 0))) { for (int on = 0; on < 3; on++) if (!bad(g, v, here, v.position().add(dir.scale(x + on))).isEmpty()) return false; return vy < 0; }
            y += vy; vx = 0.98 /* (HisHurtMixin: what he steers) */ * vx * (n == 0 ? 0.546 : 0.91) + 0.098 * h.getAttributeValue(Attributes.MOVEMENT_SPEED); vy = (vy - 0.08) * 0.98 * 0.98;
        }
        return false;
    }
    /** What's under there, from a block over his seat. */
    private static BlockPos floor(ClaudeEntity g, Vec3 at) { BlockPos q = BlockPos.containing(at).above(); for (int n = 0; n < 20 && g.level().getFluidState(q).isEmpty() && g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty(); n++) q = q.below(); return q; }
    static String name(Entity e) { return e == null ? "" : e.getName().getString().toLowerCase(java.util.Locale.ROOT); }
}
