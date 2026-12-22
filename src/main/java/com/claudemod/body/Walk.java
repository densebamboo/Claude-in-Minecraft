package com.claudemod.body;

import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Getting somewhere on foot. Way finds the steps; each tick a few ways of taking the next ones are tried on paper (Ghost) and the one that gets him farthest along is pressed: that is when to jump, how to cut a corner and
 * where to take off, all in one. The next stretch is found while he walks this one. He changes nothing in the world but the doors he opens.
 */
public final class Walk implements Move {
    static final Act GO = new Act("go", "Walk somewhere. Your body finds the quickest way on foot over what you've seen, and goes by what it sees on the way: it opens doors, swims, climbs and jumps gaps. It digs and builds nothing.",
        "{\"type\":\"object\",\"properties\":{\"to\":{\"type\":\"string\",\"description\":\"x y z, a person's name, a thing you see by its name, or a place of yours: home, farm, chests, mine, portal\"},\"within\":{\"type\":\"number\",\"description\":\"how close, in blocks; left out, close enough to use what is there\"},\"follow\":{\"type\":\"boolean\",\"description\":\"a person: go along with them from now on, whenever your hands are free\"}},\"required\":[\"to\"]}",
        (m, in) -> {
            Tools.Aim a = Tools.aim(m, in); if (a.no() != null) return a.no();
            return new Walk(a.who() == null ? a::at : () -> { BlockPos q = ClaudeLife.groundUnder(m.g, a.who()); return q == null ? a.at() : q; }, a.within());
        });

    private final Supplier<BlockPos> to; private final double within;
    private BlockPos goal; private List<Way.Step> path; private int i; private boolean last;
    /** The stretch being looked for while he walks, and the step of `path` it goes on from (-1: from where he stands). */
    private Way next; private int from; private int soughtAt;
    /** Steps his body can't take from where it stood, by its own physics, or where something held him. */
    private final LongOpenHashSet bad = new LongOpenHashSet();
    private double best; private int bestStep, bestAt, lost;
    /** Ticks the whole way looked like when he was last told. */
    private double told;

    public Walk(Supplier<BlockPos> to, double within) { this.to = to; this.within = within; }

    @Override public String now() { return "walking to " + Job.xyz(goal == null ? to.get() : goal) + (path == null ? ", finding the way" : ""); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        BlockPos was = goal; goal = to.get(); if (was != null && was.distSqr(goal) > 2) last = false; // (they've moved on)
        boolean stands = g.onGround() || g.isInWater() || g.onClimbable();
        if (stands && Math.sqrt(goal.distSqr(g.blockPosition())) <= within) {
            Ghost z = new Ghost(g); for (int n = 0; n < 8 && z.v.horizontalDistance() > 0.01; n++) z.tick(null, false, false);
            if (z.at.y > g.getY() - 1 || g.isInWater() || g.getDeltaMovement().horizontalDistance() < 0.01) return End.done("");
            k.sneak = true; return null; // (he'd slide over the edge)
        }
        End e = plan(g, stands); if (e != null) return e;
        if (path == null) return null;
        if (g.isInWater()) swim(g, k); else walk(g, k);
        doors(g, k);
        return null;
    }

    // ------------------------------------------------------------------ the way

    private End plan(ClaudeEntity g, boolean stands) {
        if (path != null) {
            Along at = along(g.position()); i = at.step; Vec3 left = path.get(path.size() - 1).at().subtract(g.position());
            if (stands && at.off > 1.3) { path = null; next = null; } // (knocked off it)
            else if (stands && next == null && i >= path.size() - 2 && left.horizontalDistance() < 0.4 && Math.abs(left.y) < 0.6) path = null; // (at the end of it: on from here)
            if (path != null && g.tickCount % 4 == 0) for (int n = i + 1; n < path.size() && n < i + 7; n++) if (!Way.now(g, path.get(n)).same(path.get(n).c) && !(path.get(n).c.door)) { path = null; next = null; break; } // (it isn't as it was)
        }
        if (path == null && !stands) return null;
        if (next == null) {
            if (path == null) seek(g, Way.here(g), -1);
            else if (!last && g.tickCount - soughtAt >= (i + 8 >= path.size() - 1 ? 5 : 30)) seek(g, path.get(Math.min(path.size() - 1, i + 6)), Math.min(path.size() - 1, i + 6));
        }
        if (next == null || !next.run(path == null ? 15_000_000 : 2_000_000)) return null;
        Way w = next; next = null;
        if (w.end == null) {
            if (from < 0) return End.cant("no way there on foot over what you've seen: " + w.none());
            last = true; path = new ArrayList<>(path.subList(0, from + 1)); return null; // (the rest was no way: from the end of this one he looks once more)
        }
        if (from >= 0 && i > from) { path = null; return plan(g, stands); } // (he's past where it goes on from)
        List<Way.Step> on = w.steps(); double all = w.end.cost + w.end.left;
        if (w.unseen() && on.size() == 1 && from < 0) Body.of(g).seen.add(w.end.cell().asLong()); // (he stands right by it)
        if (from >= 0) { List<Way.Step> p = new ArrayList<>(path.subList(i, from)); p.addAll(on); on = p; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] way {}: {} steps, {} {} ({} s in all), at {}", from < 0 ? "from here" : "on from " + Job.xyz(on.get(0).cell()), on.size(), w.unseen() ? "to where he can't see yet," : "there,", Job.xyz(w.end.cell()), Math.round(all / 20), g.position());
        path = on; i = 0; last = !w.unseen(); bestStep = -1; bestAt = g.tickCount;
        if (told == 0) told = all; else if (all > 2 * told + 200) { told = all; Body.tell(g, "The way to " + Job.xyz(goal) + " is longer than it looked: about " + Math.round(all / 20) + " s from here, by " + Job.xyz(path.get(path.size() - 1).cell()) + ". You go on.", true); }
        if (path.size() < 2 && !last) path = null;
        return null;
    }
    private void seek(ClaudeEntity g, Way.Step s, int n) { next = new Way(g, s, goal, within, bad); from = n; soughtAt = g.tickCount; }

    /** How far along the way a spot is: the step it's past, blocks on from step i, blocks off the way, and how low the way is there. */
    private record Along(int step, double on, double off, double low) { }
    private Along along(Vec3 p) {
        double done = 0; Along r = null;
        for (int n = i; n < path.size() && n < i + 8; n++) {
            Vec3 a = path.get(n).at(), b = path.get(Math.min(n + 1, path.size() - 1)).at(); double x = b.x - a.x, z = b.z - a.z, flat = x * x + z * z, len = flat < 1e-6 ? Math.abs(b.y - a.y) : Math.sqrt(flat);
            double t = flat < 1e-6 ? len < 1e-6 ? 0 : (p.y - a.y) / (b.y - a.y) : ((p.x - a.x) * x + (p.z - a.z) * z) / flat; t = Math.max(0, Math.min(1, t));
            double low = Math.min(a.y, b.y), high = Math.max(a.y, b.y), over = Math.max(0, p.y - high), dy = p.y < low ? low - p.y : flat < 1e-6 ? over : Math.max(0, over - 1.3) + 0.01 * over, off = Math.hypot(a.x + x * t - p.x, a.z + z * t - p.z) + dy;
            if (r == null || off < r.off - 1e-6) r = new Along(n, done + t * len, off, low);
            done += len;
        }
        return r;
    }
    /** The spot that far on along it from step i. */
    private Vec3 spot(double on) {
        for (int n = i; n + 1 < path.size(); n++) {
            Vec3 a = path.get(n).at(), b = path.get(n + 1).at(); double len = Math.hypot(b.x - a.x, b.z - a.z); if (len < 1e-6) len = Math.abs(b.y - a.y);
            if (on <= len) return a.lerp(b, len < 1e-6 ? 1 : on / len); on -= len;
        }
        return path.get(path.size() - 1).at();
    }
    private Way.Step step(int n) { return path.get(Math.min(n, path.size() - 1)); }

    // ------------------------------------------------------------------ on foot

    private static final int NEVER = 0, NOW = 1, EDGE = 2; // (no jump; one now, and from then on where he has to; only where he has to)
    /** Instead of a spot ahead: against the way he's sliding. */
    private static final double BRAKE = 0;
    private Vec3 way; private boolean press; // (what the last try pressed first)

    private void walk(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Way.Step a = step(at.step), b = step(at.step + 1);
        if (g.onClimbable() && a.x == b.x && a.z == b.z || g.onClimbable() && b.c.floor > g.getY() + 0.1) { climb(g, k, a, b); return; }
        if (back != null) { // (first the run-up)
            Vec3 d = back.subtract(g.position()); bestAt = g.tickCount; if (d.horizontalDistance() < 0.3 || !g.onGround()) back = null; else { k.walk = new Vec3(d.x, 0, d.z); return; }
        }
        if (stuck(g, at, 20)) { held(g, a, b); return; }

        boolean runs = Keys.canSprint(g); double most = -1e9; Vec3 dir = null; boolean jump = false, fast = runs;
        for (double ahead : new double[] {4, 2, 1}) {
            for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { double s = attempt(g, ahead, how, runs); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = runs; } }
            if (most > at.on + 4) break; // (as fast as he runs)
        }
        if (most < at.on + 0.5) for (double ahead : new double[] {0.6, BRAKE}) for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { double s = attempt(g, ahead, how, false); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = false; } }
        if (most < -1e6) { // nothing he can press takes him on from here
            com.claudemod.ClaudeMod.LOGGER.info("[Claude body] no key takes him on at {} from {} to {} (Walk.walk)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()));
            k.sneak = true; if (g.onGround() && runUp(g, a, b)) return;
            if (g.onGround() && g.getDeltaMovement().horizontalDistance() < 0.03 && ++lost > 3) { lost = 0; bad.add(Way.key(a, b)); if (a != b) for (int n = at.step + 1; n < path.size() && n < at.step + 3; n++) bad.add(Way.key(a, step(n))); path = null; next = null; }
            return;
        }
        lost = 0; k.walk = dir == null ? Vec3.ZERO : dir; k.jump = jump; k.sprint = fast;
    }

    /** Those keys on paper till he stands again: how far along that gets him, a tick lost counted as the blocks it's worth. No good at all: off the way and down, into lava, or a fall that hurts. */
    private double attempt(ClaudeEntity g, double ahead, int how, boolean sprint) {
        Ghost z = new Ghost(g); double safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); int n = 0; Along a = along(z.at);
        for (; n < 40; n++) {
            Vec3 to = ahead == BRAKE && z.v.horizontalDistance() > 0.03 ? z.v.scale(-1) : spot(a.on + ahead).subtract(z.at); Vec3 dir = to.horizontalDistanceSqr() < 0.0025 ? null : new Vec3(to.x, 0, to.z).normalize();
            boolean jump = z.ground && (how == NOW && n == 0 || how != NEVER && must(z, a, dir, sprint)); if (n == 0) { way = dir; press = jump; }
            z.tick(dir, jump, sprint); a = along(z.at);
            if (z.at.y < a.low - 0.7 && !z.water || z.landed > safe && !z.water || g.level().getFluidState(BlockPos.containing(z.at)).is(net.minecraft.tags.FluidTags.LAVA)) return -1e9;
            if (n >= 17 && (z.ground || z.water || z.climbs && z.v.horizontalDistance() < 0.05)) break;
        }
        return a.on - 0.28 * (n - 17) - 4 * Math.max(0, a.off - 0.5);
    }
    /** A tick later and he's off the edge he has to leap from, or against what he has to jump up. */
    private boolean must(Ghost z, Along a, Vec3 dir, boolean sprint) {
        Vec3 p = step(a.step).at(), q = step(a.step + 1).at(); boolean gap = Math.hypot(q.x - p.x, q.z - p.z) > 1.5; if (!gap && q.y - p.y <= 0.6) return false;
        Ghost t = new Ghost(z); t.tick(dir, false, sprint); return gap ? !t.ground : t.bumped;
    }
    /** Too slow for that leap from here: as far back as there's ground to run up on, two blocks at most. Once for each leap. */
    private boolean runUp(ClaudeEntity g, Way.Step a, Way.Step b) {
        double far = Math.hypot(b.x - a.x, b.z - a.z); if (far <= 1.5 || !ran.add(Way.key(a, b))) return false;
        int dx = Integer.signum(b.x - a.x), dz = Integer.signum(b.z - a.z), n = Way.behind(g, a, dx, dz); if (n > 0) back = a.at().subtract(dx * n, 0, dz * n);
        return n > 0;
    }
    private Vec3 back; private final LongOpenHashSet ran = new LongOpenHashSet();

    private boolean stuck(ClaudeEntity g, Along at, int ticks) {
        if (at.step > bestStep || at.on > best + 0.3) { bestStep = at.step; best = at.on; bestAt = g.tickCount; }
        return g.tickCount - bestAt > ticks;
    }
    /** A second on the ground and no nearer: something the way didn't count on. That step is out for this walk. */
    private void held(ClaudeEntity g, Way.Step a, Way.Step b) {
        Entity by = null; for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(0.6), Entity::isPushable)) by = e;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] held at {} on the way from {} to {}{} (Walk.held)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()), by == null ? "" : " by a " + by.getType().getDescription().getString());
        bad.add(Way.key(a, b)); path = null; next = null; bestAt = g.tickCount;
    }

    private void climb(ClaudeEntity g, Keys k, Way.Step a, Way.Step b) {
        boolean side = a.x != b.x || a.z != b.z, up = b.c.floor > (side ? g.getY() : a.c.floor); k.jump = up;
        Vec3 to = side ? b.at() : a.at(), d = to.subtract(g.position()); if (side ? !up || g.getY() > b.c.floor - 0.3 : d.horizontalDistance() > 0.15) k.walk = new Vec3(d.x, 0, d.z);
    }

    // ------------------------------------------------------------------ in water

    /** At a sprint-swim, his eyes just over the top where there's air; out of it with a jump against the bank. */
    private void swim(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Way.Step a = step(at.step), b = step(at.step + 1); boolean out = b.c.kind != Way.Kind.SWIM;
        Vec3 to = out ? b.at() : spot(at.on + 2), d = to.subtract(g.position()); k.walk = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z);
        if (out) { k.jump = b.c.floor > g.getY() - 0.1; k.sprint = true; if (k.walk != Vec3.ZERO) k.look = g.getEyePosition().add(k.walk.normalize().scale(4)); return; }
        BlockPos in = g.blockPosition(); boolean air = g.level().getBlockState(b.cell().above()).isAir() && b.c.floor >= in.getY();
        double dy = b.c.floor + (air ? 0.65 : 0.4) - g.getY() - 3.2 * g.getDeltaMovement().y; // (0.75 of his rise or fall is left each tick: that's how far it still takes him)
        if (g.isSwimming() || g.isUnderWater()) { // he goes where he looks
            k.sprint = true; k.look = g.getEyePosition().add(k.walk.normalize().scale(3).add(0, Math.max(-3, Math.min(3, dy * 4)), 0)); k.jump = dy > 0.1; k.sneak = k.walk == Vec3.ZERO && dy < -0.1;
        } else if (g.level().getFluidState(in.below()).is(net.minecraft.tags.FluidTags.WATER) || !air) { k.sneak = true; k.sprint = true; } // (his eyes under, and the sprint is a swim)
        else k.jump = dy > 0;
        if (stuck(g, at, 40)) held(g, a, b);
    }

    // ------------------------------------------------------------------ doors

    private void doors(ClaudeEntity g, Keys k) {
        if (path == null) return; // (lost it this tick)
        for (int n = i; n < path.size() && n < i + 3; n++) {
            BlockPos q = path.get(n).cell(); if (!path.get(n).c.door || !Way.opens(g.level().getBlockState(q))) continue;
            Vec3 at = g.level().getBlockState(q).getShape(g.level(), q).bounds().getCenter().add(q.getX(), q.getY(), q.getZ());
            if (at.distanceTo(g.getEyePosition()) > g.blockInteractionRange()) return;
            k.look = at; k.exact = true; k.jump = false; k.on = q;
            k.work = () -> { if (g.pick(g.blockInteractionRange(), 1, false) instanceof BlockHitResult h && h.getBlockPos().equals(q) && g.gameMode.useItemOn(g, g.level(), g.getMainHandItem(), InteractionHand.MAIN_HAND, h).consumesAction()) g.swing(InteractionHand.MAIN_HAND, true); }; return;
        }
    }
}
