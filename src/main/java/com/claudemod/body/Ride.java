package com.claudemod.body;

import java.util.List;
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
 * Straight there; a creature round what's in between (Road). shortcut: with anything else no way round, he's told where it stopped and goes on in legs; a planned one when that's too slow for him.
 */
public final class Ride implements Move {
    private final Supplier<BlockPos> to; private final double within; private Entity on; private Vec3 was; private float facing; private double near = 1e9, turn; private int nearAt = -1, went, held; private double edge; /** Not a step on the way to it: off one it's in the air when it should jump. */ private boolean flat; private boolean over; /** Where he was off to a tick ago: somebody who rides on as fast as he does gets no nearer, and he goes on all the same. */ private BlockPos heads;
    /** The way round he's looking for, and the one he rides: as far as `at` it's straight on. */ private Road road, eyes; private List<Road.Spot> path = List.of(); private int at, plans, rounds; private Vec3 sought, since, ditchBy = Vec3.ZERO; private final List<Vec3> looked = new java.util.ArrayList<>(); private double best = 1e9;
    /** No jump of its gets it up there, it has tried; what lies ahead is no ditch it leaps; why there's no way. */ private boolean low; private String ditch = "", lost = ""; private final it.unimi.dsi.fastutil.longs.LongSet shut = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(), barred = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
    /** For the log, a fall too deep: where and how it left the ground. (Once in some forty rides down steep steps it flew past one and hurt itself; why isn't known.) */ private String lift = ""; private boolean pushed, sunk;
    public Ride(Supplier<BlockPos> to, double within) { this(to, within, false); }
    /** any: at whatever height, he only said where on the map. */ private final boolean any; Ride(Supplier<BlockPos> to, double within, boolean any) { this.to = to; this.within = Math.max(2.5, within); this.any = any; }

    @Override public boolean shown(Entity e, String sign) { return e == on && sign.isEmpty(); }
    @Override public String now() { return "riding to " + Job.xyz(to.get()); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        pushed = presses = false; End e = ride(g, k); if (!presses && !over && held > 0) { if (gone < 0.02) held = 0; else k.jump = true; } return e; // (the jump key let go is a jump, half a one too: once it's down he keeps it down till it stands, or a leap he thought better of takes it over the edge)
    }
    private boolean presses; private double gone;
    private End ride(ClaudeEntity g, Keys k) {
        Entity v = g.getVehicle(); Vec3 p = g.position(); if (on == null && v != null) { on = v; was = p; facing = v.getYRot(); nearAt = g.tickCount; } String what = name(on); if (v != on) return End.cant("you're off the " + what + ", at " + Job.xyz(g.blockPosition()));
        boolean reins = v instanceof LivingEntity; Vec3 goal = Vec3.atBottomCenterOf(to.get()), go = p.subtract(was).multiply(1, 0, 1); double d = goal.subtract(p).horizontalDistance(), pace = gone = go.length(); was = p; String still = ". You're still on the " + what + "; `go` with `on_foot` gets off it";
        if (reins && v.getVehicle() != null) return End.cant("the " + what + " sits in the " + name(v.getVehicle()) + " at " + Job.xyz(v.getVehicle().blockPosition()) + " itself, and as long as it does it goes nowhere: you're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        double up = goal.y - v.getY(); boolean level = !reins || any || Math.abs(up) <= 2.5; if (d <= within && level) return End.done("you're at " + Job.xyz(g.blockPosition()) + still); Vec3 aim = reins ? steer(g, v, v.position(), goal, pace) : goal; if (!lost.isEmpty()) return End.cant(lost + ". You're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + (level ? "" : " and " + Math.round(Math.abs(up)) + (up > 0 ? " under it" : " over it")) + still);
        if (reins && v.onGround()) { lift = v.position() + " at " + v.getDeltaMovement() + ", key " + pushed + ", " + path.size() + " steps of a way" + (road == null ? "" : ", looking for one"); sunk = false; } else if (reins && !sunk && v.fallDistance > safe(v)) { sunk = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] the {} falls {} deep at {}, more than it takes: it left the ground at {} (Ride.tick)", what, v.fallDistance, v.position(), lift); }
        boolean waits = aim == null; if (waits) { aim = goal; nearAt = g.tickCount; } Vec3 way = aim.subtract(p).multiply(1, 0, 1); double leg = way.length(), left = path.isEmpty() ? d : leg + path.get(path.size() - 1).cost - path.get(at).cost; if (!to.get().equals(heads)) { heads = to.get(); if (pace > 0.05) near = 1e9; } if (left < near - 0.5) { near = left; nearAt = g.tickCount; } if (pace > 0.02) went++;
        if (g.tickCount - nearAt >= 60 && !path.isEmpty() && plans < 30) { low |= path.get(at).jumps; leave(g); return null; } // (held on it by what he didn't reckon with: another)
        if (g.tickCount - nearAt >= (went == 0 ? 60 : 100)) return End.cant((went == 0 ? "the " + what + " doesn't go by your keys" : "the " + what + " gets no nearer") + (v.horizontalCollision ? BlockPos.betweenClosedStream(v.getBoundingBox().deflate(0, 0.1, 0).move(way.normalize().scale(0.2))).filter(q -> !g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty()).findFirst().map(q -> ", " + Way.name(g.level().getBlockState(q)) + " is in the way at " + Job.xyz(q)).orElse("") : "") + ": you're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        boolean own = v.getControllingPassenger() == g; float is = reins && over && !v.onGround() ? facing /* (a leap is ridden to its end, whatever he makes of the way meanwhile) */ : reins ? yaw(way) : own || pace < 0.02 ? own ? v.getYRot() : facing : yaw(go); turn = Mth.lerp(0.3, turn, Mth.wrapDegrees(is - facing)); facing = is; // (what he sits on may be a part of something bigger that turns and not itself: then the way it goes is the way it faces)
        Vec3 a = Vec3.directionFromRotation(0, is); if (over && v.onGround() && held++ > 1) { over = false; held = 0; } String no = !over && !waits && (pace > 0.02 || reins) && (!reins || v.onGround() || v.isInWater()) ? ahead(g, v, p, a, Math.min(!path.isEmpty() ? leg + 0.3 : level ? Math.max(0, d - within) + 1.5 : d, 2 + pace * 15)) : "";
        double run = edge - 0.3 - pace; boolean leaps = !no.isEmpty() && (run > pace * 11 && jumps(v) || flat && leaps(g, v, a, pace, Math.max(0, run), held + (int) (Math.max(0, run) / pace) + 1)); // (over a ditch: the key goes down eleven ticks before the edge and up at it. Till then he only rides up to it)
        if (no.isEmpty() && reins && !waits && !over && pace < 0.02 && v.onGround() && !(no = comes(g, (LivingEntity) v, a)).isEmpty()) edge = 1; // (at this pace it would sail over the next ledge as well)
        if (!no.isEmpty() && !leaps && reins) Body.why(g, "you held the " + what + ": " + no, "the {} held at {}: {}; {} (Ride.ride)", what, v.position(), no, path.isEmpty() ? "straight there" : "on its way to " + path.get(at).at() + ", step " + at + " of " + path.size());
        if (!no.isEmpty() && !leaps && reins && (!path.isEmpty() || ditch.isEmpty())) { // (no leap of its gets over that: round it, then. He sees now how far along it goes)
            if (path.isEmpty()) { ditch = no; ditchBy = p; } else { Road.Spot s = path.get(at); barred.add(Road.key(s.x, s.y, s.z)); } BlockPos on = floor(g, p); Vec3 e = p.add(a.scale(edge)); for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) if (!bad(g, v, on, e.add(x, 0, z)).isEmpty()) shut.add(BlockPos.asLong(Mth.floor(e.x + x), 0, Mth.floor(e.z + z))); leave(g); return null;
        }
        if (!no.isEmpty() && !leaps) return End.cant("you stopped: " + no + ". You're at " + Job.xyz(g.blockPosition()) + ", " + Math.round(d) + " short of it" + still);
        no = reins && !waits && !over && !leaps && pace >= 0.02 ? comes(g, (LivingEntity) v, a) : ""; // (the key let go before a ledge it would sail over, and on when it's slow enough)
        if (no.isEmpty() && reins && !waits && pace >= 0.02 && v.onGround() && slides((LivingEntity) v, a)) no = "it slides onto a seat"; // (after a turn at a gallop it goes on sideways for half a block)
        double off = Mth.wrapDegrees(yaw(way) - is) - turn * 6; k.look = g.getEyePosition().add(a.scale(8)); k.exact = true; // (a turn goes on a while after the key is let go)
        boolean rim = false; for (int i = Math.max(0, at - 1); i < Math.min(at + 2, path.size()); i++) rim |= path.get(i).rim; // (along a rim at a walk: at a gallop it carried him over it in the bend)
        boolean push = !waits && no.isEmpty() && !(rim && pace > 0.2 && v.onGround()) && (!level || d > within + pace * (reins ? 1 : 8)) && (reins || !own || Math.abs(off) < 60); pushed = push; if (push) k.walk = a; if (!reins && Math.abs(off) > 5) k.walk = k.walk.add(Vec3.directionFromRotation(0, is + (off > 0 ? 90 : -90)));
        if (push && (leaps ? run <= pace * 11 : v.horizontalCollision && !over && (path.isEmpty() || path.get(at).jumps || g.tickCount - nearAt > 20)) && v instanceof PlayerRideableJumping j && j.canJump() && j.getJumpCooldown() == 0) { presses = true; if (!(k.jump = ++held <= (leaps ? run <= 0 ? 1 : 99 : 10))) { held = 0; over = leaps; } } // (something it doesn't step up: the jump key held half a second and let go, as high as it jumps)
        return null;
    }
    /** The key down for two ticks more, and it ends up on a seat. */
    private boolean slides(LivingEntity v, Vec3 dir) {
        Ghost z = new Ghost(v); for (int n = 0; n < 14; n++) { z.tick(n < 2 ? dir : null, false, false); if (eyes.grips(z.at.x, z.at.y, z.at.z, 0.02) != null) return true; } return false;
    }
    /** Where he rides next: straight there as long as that's open, else on along the way round. Null: he holds it, he's still looking for one. */
    private Vec3 steer(ClaudeEntity g, Entity v, Vec3 p, Vec3 goal, double pace) {
        int now = g.tickCount; double d = goal.subtract(p).horizontalDistance(); if (since == null || off(goal, since) > 8) { since = goal; best = 1e9; low = false; ditch = ""; looked.clear(); barred.clear(); } if (d < best - 8) { best = d; plans = rounds = 0; if (path.isEmpty()) ditch = ""; } boolean looks = eyes == null || now % 5 == 0; if (looks) eyes = new Road(g, v, goal, within, any, low, shut, looked);
        Vec3 dir = goal.subtract(p).multiply(1, 0, 1).normalize(); boolean open = false;
        if (path.isEmpty() && road == null || looks && d < 32) { double far = Math.max(0, d - within), most = path.isEmpty() ? 16 : 32; open = eyes.free(p, p.add(dir.scale(Math.min(far, most)))) && !eyes.rim && (far > most || eyes.level(eyes.last)) && (ditch.isEmpty() || ahead(g, v, p, dir, Math.min(far, most)).isEmpty()); if (open || path.isEmpty() && eyes.falls && ditch.isEmpty()) { if (!path.isEmpty()) leave(g); road = null; return goal; } } // (before a ditch: on, it may leap it)
        if (!path.isEmpty()) {
            for (int n = 0; n < 2 && at + 1 < path.size(); n++) { Road.Spot s = path.get(at), t = path.get(at + 1); if (Math.hypot(s.x - p.x, s.z - p.z) < 0.5 && Math.abs(s.y - p.y) < 0.6 || !s.jumps && !t.jumps && Math.hypot(t.x - p.x, t.z - p.z) < 16 && eyes.leads(p, t) && !eyes.dim && !eyes.rim) at++; else break; }
            if (looks && at > 0 && !path.get(at).jumps && !eyes.leads(p, path.get(at)) && !eyes.deep) for (int j = at - 1; j >= Math.max(0, at - 16); j--) if (eyes.leads(p, path.get(j))) { at = j; break; } else if (j == Math.max(0, at - 16) && v.onGround()) { leave(g); break; } // (the corner he cut isn't clear after all: round it by the way itself)
        }
        if (!path.isEmpty()) {
            Road.Spot s = path.get(at); if (at == path.size() - 1 && Math.hypot(s.x - p.x, s.z - p.z) < 0.5) { if (road == null) leave(g); }
            else if (looks) { boolean shut = false; for (int i = at; i < Math.min(at + 16, path.size() - 1) && !shut; i++) if (shut = !path.get(i + 1).jumps && !eyes.leads(path.get(i).at(), path.get(i + 1)) && (!eyes.deep || eyes.blind)) path = path.subList(0, i + 1); /* (no further than that while he looks for another: he rode on into a lake) */ if (road == null && (shut || off(goal, sought) > Math.max(4, d / 4))) seek(g, v, goal); } // (he sees by now that it's shut; or they've gone on)
        }
        if (path.isEmpty() && road == null) seek(g, v, goal);
        if (road != null && road.run(pace < 0.02 ? 10000000 : 5000000)) {
            Road r = road; road = null; boolean nears = r.end == null && r.gains() && looked.stream().noneMatch(q -> q.distanceToSqr(r.near.at()) < 9); Road.Spot to = r.end != null ? r.end : nears ? r.near : rounds++ < 3 ? r.look : null; // (as near as it gets, once; then three corners, then he says so)
            BlockPos sits = to == null ? null : Road.way(to).stream().map(s -> r.grips(s.x, s.y, s.z, 0.05)).filter(java.util.Objects::nonNull).findFirst().orElse(null); if (sits != null) to = null; // (only over a seat, and there the ride would end)
            if (to != null && r.end == null) looked.add(to.at()); if (to != null && plans <= 30) { path = Road.way(to); at = 0; near = 1e9; nearAt = now; }
            else { path = List.of(); BlockPos q = sits != null ? sits : r.wall(); lost = !ditch.isEmpty() && p.distanceTo(ditchBy) < 24 /* (and not the one at the start, two hundred blocks back) */ ? "you stopped: " + ditch : "no way there for the " + name(v) + " over what you've seen" + (q == null ? "" : ": " + Way.name(g.level().getBlockState(q)) + " is in the way at " + Job.xyz(q)) + ". It takes a gap " + r.across + " wide and " + r.up + " high"; }
            com.claudemod.ClaudeMod.LOGGER.info("[Claude body] a way for the {} to {}: {} (Ride.steer)", name(v), Job.xyz(BlockPos.containing(goal)), (to == null ? lost : path.size() + " steps, " + (r.end != null ? "" : nears ? "as near as it gets, " : "for a look round, ") + "to " + Job.xyz(BlockPos.containing(to.at()))) + "; " + r.cost());
        }
        if (!path.isEmpty() && at == path.size() - 1 && Math.hypot(path.get(at).x - p.x, path.get(at).z - p.z) < 0.5) return null; return !path.isEmpty() ? path.get(at).at() : lost.isEmpty() && ditch.isEmpty() && eyes.free(p, p.add(dir.scale(Math.min(d, 3 + pace * 8)))) ? goal : null;
    }
    private void seek(ClaudeEntity g, Entity v, Vec3 goal) { plans++; /* (somebody who rides on: counted from where they are by now) */ sought = goal; road = new Road(g, v, goal, within, any, low, shut, looked); road.barred = barred; }
    /** With only a spot on the map its height is a guess, another one with each look: that's no other goal (where he had been for a look was forgotten with it, and he rode there again). */
    private double off(Vec3 a, Vec3 b) { return any ? a.subtract(b).horizontalDistance() : a.distanceTo(b); }
    /** Off that way: from here he looks anew. */
    private void leave(ClaudeEntity g) { path = List.of(); at = 0; road = null; near = 1e9; nearAt = g.tickCount; }
    static float yaw(Vec3 way) { return (float) Math.toDegrees(Math.atan2(-way.x, way.z)); }
    /** That deep it falls for nothing: a horse by its own number, and that counts for its rider too (AbstractHorse.causeFallDamage); any other hands the fall on to him, and a boat breaks. */
    static double safe(Entity v) { return v instanceof AbstractHorse h ? h.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) : 3; }
    /** What it comes to with the key held two ticks more and then let go: too deep a fall in one go, or lava. */
    private static String comes(ClaudeEntity g, LivingEntity v, Vec3 dir) {
        Ghost z = new Ghost(v); Vec3 stood = z.at;
        for (int n = 0; n < 200 && !(z.ground && n > 2 && z.v.horizontalDistance() < 0.02); n++) {
            if (z.ground) stood = z.at; if (!FarSight.there(g.level(), z.at, z.v)) return "the land ahead isn't there yet"; z.tick(n < 2 ? dir : null, false, false); BlockPos q = BlockPos.containing(z.at); var f = g.level().getFluidState(q);
            if (f.is(FluidTags.LAVA) && !v.canStandOnFluid(f)) return "there's lava at " + Job.xyz(q); if (Math.max(z.landed, z.fell - 14) > safe(v)) return "at " + Job.xyz(q.atY(Mth.floor(stood.y))) + " it goes down " + Math.round(stood.y - z.at.y) + " blocks" + (z.ground ? "" : " or more");
        }
        return "";
    }
    /** What nobody rides into with his eyes open: a drop deeper than that, or lava what carries him can't stand on. edge: how far off that begins. */
    private String ahead(ClaudeEntity g, Entity v, Vec3 p, Vec3 dir, double far) {
        BlockPos on = floor(g, p); flat = true; for (edge = 0.25; edge <= far; edge += 0.25) { Vec3 at = p.add(dir.scale(edge)); String no = bad(g, v, on, at); if (!no.isEmpty()) return no; BlockPos n = floor(g, at); flat &= n.getY() == on.getY(); on = n; } // (each step down by itself: a slope of any height is ridden down)
        return "";
    }
    private static String bad(ClaudeEntity g, Entity v, BlockPos on, Vec3 at) {
        BlockPos q = BlockPos.containing(at); if (!FarSight.there(g.level(), q, q)) return "the land ahead isn't there yet"; q = floor(g, at); var f = g.level().getFluidState(q); int down = on.getY() - q.getY();
        return f.is(FluidTags.LAVA) && !(v instanceof LivingEntity l && l.canStandOnFluid(f)) ? "there's lava at " + Job.xyz(q) : down > safe(v) ? "at " + Job.xyz(q.atY(on.getY())) + " it goes down " + down + " blocks" + (down > 15 ? " or more" : "") : "";
    }
    /** It jumps as the game's own horses do. shortcut: a camel's dash and a mod's own leap aren't known, before a ditch he stops with those. */
    static boolean jumps(Entity v) {
        if (!(v instanceof AbstractHorse h) || !h.canJump()) return false; for (Class<?> k = v.getClass(); k != AbstractHorse.class; k = k.getSuperclass()) for (var m : k.getDeclaredMethods()) if (m.getName().equals("executeRidersJump")) return false; return true;
    }
    /** Its jump, begun `run` further on at this pace with the key held t ticks, comes down on ground, and there's ground for two more blocks: by the game's own steps (AbstractHorse.executeRidersJump, LivingEntity.travel). shortcut: too slow for it, he doesn't go back for a run by himself. */
    private static boolean leaps(ClaudeEntity g, Entity v, Vec3 dir, double pace, double run, int t) {
        if (!jumps(v) || pace < 0.05) return false; LivingEntity h = (LivingEntity) v; int up = Keys.up(Math.max(0, t - 2)); /* (the tick it goes down is 0, the last one lets go) */ double s = up >= 90 ? 1 : 0.4 + 0.4 * up / 90, x = run, y = 0, vx = pace + 0.4 * s, vy = h.getAttributeValue(Attributes.JUMP_STRENGTH) * s; double top = 0;
        for (int n = 0; n < 100 && top - y < safe(v) + 1; n++) {
            x += vx; var box = v.getBoundingBox().move(dir.x * x, y, dir.z * x); if (!g.level().noCollision(v, box)) return false;
            if (!g.level().noCollision(v, box.move(0, vy, 0))) { BlockPos on = floor(g, v.position().add(dir.scale(x))); for (int n2 = 0; n2 < 3; n2++) if (!bad(g, v, on, v.position().add(dir.scale(x + n2))).isEmpty()) return false; return vy < 0 && top - y <= safe(v); }
            top = Math.max(top, y += vy); vx = 0.98 /* (HisHurtMixin: what he steers) */ * vx * (n == 0 ? 0.546 : 0.91) + 0.1 * h.getAttributeValue(Attributes.MOVEMENT_SPEED); vy = (vy - 0.08) * 0.98 * 0.98;
        }
        return false;
    }
    /** What's under there, from a block over his seat. */
    private static BlockPos floor(ClaudeEntity g, Vec3 at) { BlockPos q = BlockPos.containing(at).above(); for (int n = 0; n < 20 && g.level().getFluidState(q).isEmpty() && g.level().getBlockState(q).getCollisionShape(g.level(), q).isEmpty(); n++) q = q.below(); return q; }
    static String name(Entity e) { return e == null ? "" : e.getName().getString().toLowerCase(java.util.Locale.ROOT); }
}
