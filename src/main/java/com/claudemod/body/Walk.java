package com.claudemod.body;

import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Harm;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Getting somewhere on foot. Way finds the steps; each tick a few ways of taking the next ones are tried on paper (Ghost) and the one that gets him farthest along is pressed: that is when to jump, how to cut a corner and
 * where to take off, all in one. The next stretch is found while he walks this one. What the way needs of his hands (a block gone, one set down) they do as he comes up to it.
 */
public final class Walk implements Move {
    static final Act GO = new Act("go", "Go somewhere. Your body takes the quickest way over what you've seen, and goes by what it sees on the way: it runs, climbs, swims, jumps gaps and opens doors, and digs through, bridges or towers up on blocks of yours where that's quicker.",
        "{\"type\":\"object\",\"properties\":{\"to\":{\"type\":\"string\",\"description\":\"x y z, a person's name, a thing you see by its name, or a place of yours: home, farm, chests, mine, portal\"},\"within\":{\"type\":\"number\",\"description\":\"how close, in blocks; left out, close enough to use what is there\"},\"follow\":{\"type\":\"boolean\",\"description\":\"a person: go along with them from now on, whenever your hands are free\"},\"on_foot\":{\"type\":\"boolean\",\"description\":\"true: break nothing and set nothing down\"}," + Until.SAYS + "," + Body.THEIRS + "},\"required\":[\"to\"]}",
        (m, in) -> {
            Tools.Aim a = Tools.aim(m, in); if (a.no() != null) return a.no();
            return new Walk(a.who() == null ? a::at : () -> { BlockPos q = ClaudeLife.groundUnder(m.g, a.who()); return q == null ? a.at() : q; }, a.within(), null, in.has("on_foot") && in.get("on_foot").getAsBoolean(), Body.theirs(in));
        });

    private final Supplier<BlockPos> to; private final double within; private final Predicate<Vec3> ok; private final boolean foot, theirs;
    private ClaudeEntity me; private BlockPos goal; private List<Way.Step> path; private int i; private boolean last;
    /** The stretch being looked for while he walks, and the step of `path` it goes on from (-1: from where he stands). */
    private Way next; private int since; private int soughtAt;
    /** Steps his body can't take from where it stood, by its own physics, or where something held him. */
    private final LongOpenHashSet bad = new LongOpenHashSet();
    private double best; private int bestStep, bestAt, lost;
    /** Ticks the whole way looked like when he was last told. */
    private double told;

    /** What his hands did on the way. */
    private final List<BlockPos> set = new ArrayList<>(); private int dug;
    /** When it began, and how far off it was then. */
    private int began = -1; private double far; private String by = "";

    /** On foot: nothing broken, nothing set down. */
    public Walk(Supplier<BlockPos> to, double within) { this(to, within, null, true, false); }
    /** ok: what else has to hold where he stands at the end of it. foot: with nothing broken and nothing set down. theirs: what is somebody's may be broken too. */
    Walk(Supplier<BlockPos> to, double within, Predicate<Vec3> ok, boolean foot, boolean theirs) { this.to = to; this.within = within; this.ok = ok; this.foot = foot; this.theirs = theirs; }
    /** For work beside him: only over what he has seen. (On foot, with no spot to do it from, he ran round all he hadn't seen yet for one: 53 s for a coal.) */
    private boolean known; Walk known(boolean only) { known = only; return this; }

    @Override public String now() { return "walking to " + Job.xyz(goal == null ? to.get() : goal) + (path == null ? ", finding the way" : ""); }
    @Override public End soon(ClaudeEntity g) { return path == null || !last ? null : End.done("you'll be at " + Job.xyz(path.get(path.size() - 1).cell())); }
    /** At the pace he has had: a way is reckoned at a sprint, and over open ground he jumps along, a fifth quicker. */
    @Override public double left(ClaudeEntity g) { if (path == null || !last) return -1; double n = Way.time(g, path, i); return n * Math.max(0.8, Math.min(1, (g.tickCount - began) / Math.max(1, told - n))); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        BlockPos was = goal; goal = to.get(); me = g; double d = Math.sqrt(goal.distSqr(g.blockPosition())); if (was == null || was.distSqr(goal) > 2) { last = false; began = g.tickCount; far = d; } // (they've moved on)
        boolean stands = g.onGround() || g.isInWater() || g.onClimbable();
        if (stands && d <= within && (ok == null || ok.test(g.position()))) return End.done(hands());
        if (!named && within < 1 && d < 8) for (Mob m : g.level().getEntitiesOfClass(Mob.class, new AABB(goal), m -> m.isAlive() && m.isPushable() && Perception.aware(g, m))) { inWay(g, m, goal, "right where you want to stand"); break; }
        undone(); End e = plan(g, stands); if (e != null) return e;
        if (path == null) return null;
        undone(); if (g.isInWater()) swim(g, k); else walk(g, k);
        if (k.work == null) doors(g, k);
        return null;
    }
    private String hands() { return String.join(", ", java.util.stream.Stream.of(dug == 0 ? "" : "you broke " + dug + " block(s) on the way", set.isEmpty() ? "" : "you set " + set.size() + " down, from " + Job.xyz(set.get(0)) + " to " + Job.xyz(set.get(set.size() - 1))).filter(x -> !x.isEmpty()).toList()); }

    // ------------------------------------------------------------------ the way

    private End plan(ClaudeEntity g, boolean stands) {
        if (path != null) {
            Along at = along(g.position()); i = at.step; Vec3 left = path.get(path.size() - 1).at().subtract(g.position());
            if (stands && at.off > 1.3) { if (g.isInWater() || !rejoin(g)) { path = null; next = null; } } // (knocked off it. A swim drifts: from where it has taken him)
            else if (stands && i >= path.size() - 2 && left.horizontalDistance() < 0.4 && Math.abs(left.y) < 0.6) { bestAt = g.tickCount; if (next == null) path = null; } // (at the end of it: on from here, or as soon as he's found the rest)
            if (path != null && stands && g.tickCount % 4 == 0) for (int n = i + 1; n < path.size() && n <= stop && n < i + 7; n++) if (Way.pressed(g, shy(g), path.get(n - 1), path.get(n)) || (n < stop ? !path.get(n).c.door && !Way.now(g, path.get(n)).same(path.get(n).c) : !path.get(n).c.dug && !Way.inWay(g, path.get(n - 1), path.get(n)).isEmpty())) { path = null; next = null; break; } // (it isn't as it was. In a leap he steers by it all the same: without one he pressed nothing, and fell short)
        }
        if (path == null && !stands) return null;
        if (next == null) {
            if (path == null) seek(g, Way.here(g), -1);
            else if (!last && g.tickCount - soughtAt >= (i + 8 >= path.size() - 1 ? 5 : 30)) seek(g, path.get(Math.min(path.size() - 1, i + 6)), Math.min(path.size() - 1, i + 6));
        }
        if (next == null || !next.run(path == null || i + 8 >= path.size() - 1 ? 15_000_000 : 2_000_000) || !stands) return null; // (his keys in the air belong to the leap: new steps that led back turned him round over the gap, death 23)
        Way w = next; next = null;
        if (w.end == null || known && w.unseen()) {
            if (since < 0) {
                Way more = foot || known ? null : way(g, Way.here(g), goal, within, ok, 0, 9999); String need = ""; int has = more == null ? 0 : count(g, Walk::builds), falls = more == null ? 0 : count(g, Walk::falls); // (would it do with blocks enough? shortcut: a tick's look, no word of it when that's too short)
                if (more != null && more.run(15_000_000) && more.end != null) need = ". You'd need " + (more.unseen() ? "at least " : "") + (more.end.put + more.end.fell) + " blocks to set for it, there are " + (has + falls) + " on you" + (falls > 0 ? ", " + falls + " of a kind that falls: good straight up, not over a gap" : "");
                return End.cant("no way there " + (foot ? "on foot " : "") + "over what you've seen: " + w.none() + need + by + (hands().isEmpty() ? "" : ". And " + hands()));
            }
            last = true; path = new ArrayList<>(path.subList(0, Math.min(path.size(), Math.max(since, i + 1) + 1))); return null; // (the rest was no way: from the end of this one, or the step he's on, he looks once more)
        }
        if (since >= 0 && i > since) { if (stands) path = null; return stands ? plan(g, stands) : null; } // (he's past where it goes on from)
        List<Way.Step> on = w.steps(); double all = w.time();
        if (w.unseen() && on.size() == 1 && since < 0) Body.of(g).seen.add(w.end.cell().asLong()); // (he stands right by it)
        if (since >= 0) { List<Way.Step> p = new ArrayList<>(path.subList(i, since)); p.addAll(on); on = p; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] way {}: {} steps, {} {} ({} s in all), at {}; {}", since < 0 ? "from here" : "on from " + Job.xyz(on.get(0).cell()), on.size(), w.unseen() ? "to where he can't see yet," : "there,", Job.xyz(w.end.cell()), Math.round(all / 20), g.position(), w.cost());
        bestStep -= i; if (since < 0) { bestStep = -1; bestAt = g.tickCount; } path = on; i = 0; last = !w.unseen(); // (going on, he's no nearer than he was)
        if (told == 0) told = all; else if (all > 2 * told + 200) { told = all; Body.tell(g, "The way to " + Job.xyz(goal) + " is longer than it looked: about " + Math.round(all / 20) + " s from here, by " + Job.xyz(path.get(path.size() - 1).cell()) + ". You go on.", true); }
        if (path.size() < 2 && !last) path = null;
        return null;
    }
    /** Back onto it a few steps on, and the rest of it stands. (He looked for the whole way anew after each blow: a zombie took him from 20 to 0 in 7.5 s, most of them standing.) */
    private boolean rejoin(ClaudeEntity g) {
        int n = Math.max(i, Math.min(stop - 1, i + 3)); Way w = way(g, Way.here(g), path.get(n).cell(), 0.5, null, 0, 0); if (!w.run(5_000_000) || w.end == null || w.unseen()) return false;
        List<Way.Step> p = w.steps(); if (next != null && since > n) since += p.size() - 1 - n; else next = null;
        p.addAll(path.subList(n + 1, path.size())); path = p; i = 0; bestStep = -1; bestAt = g.tickCount; undone(); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] off his way at {}, back onto it at {} (Walk.rejoin)", g.position(), Job.xyz(w.end.cell())); return true;
    }
    private void seek(ClaudeEntity g, Way.Step s, int n) {
        double lost = known ? Double.POSITIVE_INFINITY : Math.max(0, g.tickCount - began - (far - Math.sqrt(goal.distSqr(g.blockPosition()))) * Way.RUN);
        next = way(g, s, goal, within, ok, lost, 0); since = n; soughtAt = g.tickCount;
    }
    private Way way(ClaudeEntity g, Way.Step s, BlockPos to, double within, Predicate<Vec3> ok, double lost, int spare) { Way.Step on = s.put + s.fell == 0 ? s : step(i); /* (what he has set by now has left his pack) */ return new Way(g, s, to, within, ok, bad, new Way.Hands(foot, theirs, foot ? 0 : on.put + spare + count(g, Walk::builds), foot ? 0 : on.fell + count(g, Walk::falls), lost, shy(g))); }
    private List<Way.Shy> shy(ClaudeEntity g) { return full.stream().filter(Entity::isAlive).map(m -> new Way.Shy(m.getBoundingBox(), past ? 0 : m.getBoundingBox().getCenter().distanceTo(g.position()) - 0.5)).toList(); }
    /** What he's getting away from. */
    List<? extends Entity> full = List.of();
    /** There's no way but past it. */
    boolean past;
    private static int count(ClaudeEntity g, Predicate<ItemStack> is) { return g.getInventory().items.stream().filter(is).mapToInt(ItemStack::getCount).sum(); }
    /** A whole block, plain and staying where it's put: what a bridge or a tower is made of. */
    static boolean builds(ItemStack t) { return whole(t) && !falls(t); }
    /** Gravel, sand: straight up it's as good. */
    static boolean falls(ItemStack t) { return whole(t) && ((BlockItem) t.getItem()).getBlock() instanceof Fallable; }
    private static boolean whole(ItemStack t) { return t.getItem() instanceof BlockItem b && !b.getBlock().defaultBlockState().hasBlockEntity() && Block.isShapeFullBlock(b.getBlock().defaultBlockState().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)); }

    /** How far along the way a spot is: the step it's past, blocks on from step i, blocks off the way, and how low the way is there. */
    private record Along(int step, double on, double off, double low) { }
    private Along along(Vec3 p) {
        double done = 0; Along r = null;
        for (int n = i; n < path.size() && n < i + 8 && (n == i || n < stop); n++) {
            Vec3 a = path.get(n).at(), b = path.get(Math.min(n + 1, path.size() - 1)).at(); double x = b.x - a.x, z = b.z - a.z, flat = x * x + z * z, len = flat < 1e-6 ? Math.abs(b.y - a.y) : Math.sqrt(flat);
            double t = flat < 1e-6 ? len < 1e-6 ? 0 : (p.y - a.y) / (b.y - a.y) : ((p.x - a.x) * x + (p.z - a.z) * z) / flat; t = Math.max(0, Math.min(1, t));
            double low = Math.min(a.y, b.y), high = Math.max(a.y, b.y), over = Math.max(0, p.y - high), dy = p.y < low ? low - p.y : flat < 1e-6 ? over : Math.max(0, over - 1.3) + 0.01 * over, off = Math.hypot(a.x + x * t - p.x, a.z + z * t - p.z) + dy;
            if (r == null || off < r.off + 1e-6) r = new Along(n, done + t * len, off, low);
            done += len;
        }
        return r;
    }
    /** The spot that far on along it from step i. */
    private Vec3 spot(double on) {
        for (int n = i; n + 1 < stop; n++) {
            Vec3 a = path.get(n).at(), b = path.get(n + 1).at(); double len = Math.hypot(b.x - a.x, b.z - a.z); if (len < 1e-6) len = Math.abs(b.y - a.y);
            if (on <= len || deep(path.get(n), path.get(n + 1))) return a.lerp(b, len < 1e-6 ? 1 : Math.min(1, on / len)); on -= len; // (no further than where a deep drop lands him)
        }
        return path.get(stop - 1).at();
    }
    /** A drop that's only good into water: he has to come down right on it. */
    private boolean deep(Way.Step a, Way.Step b) { return a.c.floor - b.c.floor > me.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); }
    /** To the middle of it, less what he still glides at that speed (0.91 of it is left each tick in the air, 0.55 on the ground). */
    private static Vec3 onto(Way.Step b, Vec3 at, Vec3 v, boolean ground) { return b.at().subtract(at).subtract(v.scale(ground ? 1.2 : 10)); }
    private Way.Step step(int n) { return path.get(Math.min(n, path.size() - 1)); }

    // ------------------------------------------------------------------ on foot

    private static final int NEVER = 0, NOW = 1, EDGE = 2; // (no jump; one now, and from then on where he has to; only where he has to)
    /** Instead of a spot ahead: against the way he's sliding. */
    private static final double BRAKE = 0;
    /** At a walk, and off an edge right down onto the next step. (At a ledge a block wide, three down, every try flew on past it: he stood there a second and called it no way.) */
    private static final double SLOW = 0.6;
    private boolean fell; private Vec3 way; private boolean press; // (what the last try pressed first)
    private Float held; // (the way he faces and has to, his eyes on a dig: his keys take him eight ways round it and no other)

    private void walk(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Way.Step a = step(at.step), b = step(at.step + 1);
        if (g.onGround()) fell = false; else if (!fell && g.getY() < at.low - 0.7) { fell = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] off his way at {} going {}, step {} of {}: {} (Walk.walk)", g.position(), g.getDeltaMovement(), at.step, stop, path.stream().skip(at.step).limit(5).map(s -> Job.xyz(s.cell()) + " " + s.c.kind + (s.c.dug ? " dug" : "") + (s.c.set ? " set" : "")).toList()); }
        if (work(g, k, at.step)) return;
        if (g.onClimbable() && a.x == b.x && a.z == b.z || g.onClimbable() && b.c.floor > g.getY() + 0.1) { climb(g, k, a, b); return; }
        if (back != null) { // (first the run-up)
            Vec3 d = back.subtract(g.position()); bestAt = g.tickCount; if (d.horizontalDistance() < 0.3 || !g.onGround()) back = null; else { k.walk = new Vec3(d.x, 0, d.z); return; }
        }
        if (stuck(g, at, 20)) { held(g, a, b); return; }

        held = k.exact && k.look != null ? Keys.yaw(g, k.look) : null; boolean runs = Keys.canSprint(g); double most = -1e9; Vec3 dir = null; boolean jump = false, fast = runs;
        for (double ahead : new double[] {4, 2, 1}) { // (no jump for pace while he digs: off the ground a dig takes five times as long)
            for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { if (how == NOW && k.work != null) continue; double s = attempt(g, ahead, how, runs); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = runs; } }
            if (most > at.on + 4) break; // (as fast as he runs)
        }
        if (most < at.on + 0.5) for (double ahead : new double[] {SLOW, BRAKE}) for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { if (how == NOW && k.work != null) continue; double s = attempt(g, ahead, how, false); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = false; } }
        if (most < -1e6) { // nothing he can press takes him on from here
            com.claudemod.ClaudeMod.LOGGER.info("[Claude body] no key takes him on at {} from {} to {} (Walk.walk)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()));
            if (!g.onGround()) { Vec3 to = onto(b, g.position(), g.getDeltaMovement(), false); k.walk = new Vec3(to.x, 0, to.z); return; } // (falling: as near to it as he can still steer)
            k.sneak = true; if (runUp(g, a, b)) return;
            if (g.getDeltaMovement().horizontalDistance() < 0.03 && ++lost > 3) { lost = 0; bad.add(Way.key(a, b)); if (a != b) for (int n = at.step + 1; n < path.size() && n < at.step + 3; n++) bad.add(Way.key(a, step(n))); path = null; next = null; }
            return;
        }
        lost = 0; k.walk = dir == null ? Vec3.ZERO : dir; k.coast = dir == null; k.jump = jump; k.sprint = fast;
    }

    /** The first step his hands aren't done with: that far his feet may go. */
    private int stop;
    private void undone() { stop = path == null ? 0 : path.size(); for (int n = i + 1; n < stop && n < i + 8; n++) if (Way.bare(me, path.get(n)) || !Way.inWay(me, path.get(n - 1), path.get(n)).isEmpty()) stop = n; }
    /** What that step needs of them: digs ahead of him as he comes, sets the block he steps on as his eyes get past the edge. True: his feet go with it. */
    private boolean work(ClaudeEntity g, Keys k, int s) {
        if (stop >= path.size() || stop > s + 5) return false;
        Way.Step a = path.get(stop - 1), b = path.get(stop); List<BlockPos> solid = Way.inWay(g, a, b);
        for (BlockPos p : solid) { BlockHitResult h = Dig.sight(g, g.getEyePosition(), p); if (h == null) h = Dig.through(g, g.getEyePosition(), p, theirs); if (h == null) continue; bestAt = g.tickCount; if (Harm.on(g, h.getBlockPos()) != null) { out(a, b); return false; }
            Dig.hold(g, k, h, Dig.tool(g, g.level().getBlockState(h.getBlockPos()), null), r -> { if (r > 0) { dug++; soughtAt = -100; } else if (r < 0) out(a, b); }); return false; }
        if (!solid.isEmpty() || stop > s + 1 && (stop > s + 2 || a.x - step(s).x != b.x - a.x || a.z - step(s).z != b.z - a.z || a.y != step(s).y)) return false; // (straight on from here a bridge goes at a run)
        BlockPos p = b.under(); boolean up = a.x == b.x && a.z == b.z; var inv = g.getInventory(); // (what falls first, where it does; else of the kind he has most of)
        int slot = inv.items.stream().filter(t -> builds(t) || up && falls(t)).max(java.util.Comparator.comparing(Walk::falls).thenComparing(t -> inv.countItem(t.getItem()))).map(ItemStack::getItem).map(x -> Place.slot(g, t -> t.is(x))).orElse(-1); if (slot < 0) { out(a, b); return true; }
        BlockHitResult h = Place.in(g, p) != null ? null : Place.click(g, g.getEyePosition(), p, inv.getItem(slot), x -> true); Vec3 d = (up ? a : b).at().subtract(g.position());
        if (h != null) Place.set(g, k, h, slot, r -> { if (r > 0) { set.add(p); Body.of(g).set.put(p, g.level().getBlockState(p).getBlock()); soughtAt = -100; } else out(a, b); });
        if (!up && !g.onGround()) return false; // (his feet stay with the leap: with W held toward that block nothing braked him, and he shot past the corner where his bridge began)
        if (up) Place.up(g, k, p);
        else { k.walk = new Vec3(d.x, 0, d.z); k.sprint = Keys.canSprint(g); Ghost z = new Ghost(g); for (int n = 0; n < 2; n++) z.tick(k.walk.normalize(), false, k.sprint && h == null); if (h == null && !z.ground) k.sneak = true; } // (over the edge next tick, and no block there yet: held on it. Two ticks on paper: the one that takes him over it still finds ground)
        if (stuck(g, along(g.position()), 40)) held(g, a, b); return true;
    }
    private void out(Way.Step a, Way.Step b) { bad.add(Way.key(a, b)); path = null; next = null; }

    /** Those keys on paper till he stands again: how far along that gets him, a tick lost counted as the blocks it's worth. No good at all: off the way and down, into lava or a fire's corner, or a fall that hurts. */
    private double attempt(ClaudeEntity g, double ahead, int how, boolean sprint) {
        Ghost z = new Ghost(g); z.slow = g.isUsingItem() ? g.getUseItemRemainingTicks() : 0; double safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); int n = 0, down = 0; Along a = along(z.at);
        for (; n < 40 || !z.ground && !z.water && !z.climbs && n < 120; n++) { // (a fall to its end)
            Way.Step on = step(a.step), then = step(a.step + 1); Vec3 to = ahead == BRAKE && z.v.horizontalDistance() > 0.03 ? z.v.scale(-1) : deep(on, then) || ahead == SLOW && !z.ground && then.c.floor < on.c.floor - 1 ? onto(then, z.at, z.v, z.ground) : spot(a.on + ahead).subtract(z.at); Vec3 dir = to.horizontalDistanceSqr() < 0.0025 ? null : held != null ? Keys.eighth(to, held) : new Vec3(to.x, 0, to.z).normalize();
            if (!z.ground && deep(on, then)) down++; // (the fall itself is no time lost: he wants down)
            boolean jump = z.ground && (how == NOW && n == 0 || how != NEVER && must(z, a, dir, sprint)); if (n == 0) { way = dir; press = jump; }
            z.tick(dir, jump, sprint); a = along(z.at);
            if (z.at.y < a.low - 0.7 && !z.water || z.landed > safe && !z.water || Reflex.burns(g.level(), g.getBoundingBox().move(z.at.subtract(g.position()))) && !Reflex.burns(g.level(), g.getBoundingBox())) return -1e9;
            if (n >= 17 && (z.ground || z.water || z.climbs && z.v.horizontalDistance() < 0.05)) break;
        }
        return a.on - 0.28 * Math.max(0, n - down - 17) - 4 * Math.max(0, a.off - 0.5);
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
    /** His mind hears it at once, one time each walk: he may push there for long. */
    private void inWay(ClaudeEntity g, Entity e, BlockPos at, String how) { named = true; Body.tell(g, "A " + e.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " stands at " + Job.xyz(at) + ", " + how + ".", true); }
    private boolean named; private Vec3 back; private final LongOpenHashSet ran = new LongOpenHashSet();

    private boolean stuck(ClaudeEntity g, Along at, int ticks) {
        if (at.step > bestStep || at.on > best + 0.3 || Body.of(g).reflex.holds() || g.isUsingItem()) { bestStep = at.step; best = at.on; bestAt = g.tickCount; }
        return g.tickCount - bestAt > ticks;
    }
    /** A second on the ground and no nearer: something the way didn't count on. That step is out for this walk. */
    private void held(ClaudeEntity g, Way.Step a, Way.Step b) {
        Entity by = null; this.by = ""; for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(0.6), Entity::isPushable)) by = e;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] held at {} on the way from {} to {}{} (Walk.held)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()), by == null ? "" : " by a " + by.getType().getDescription().getString());
        if (by != null) { String who = by.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); this.by = ". A " + who + " stood in the way at " + Job.xyz(b.cell()); if (!named) inWay(g, by, b.cell(), "in your way, and you look for one past it"); }
        out(a, b); bestAt = g.tickCount;
    }

    private void climb(ClaudeEntity g, Keys k, Way.Step a, Way.Step b) {
        boolean side = a.x != b.x || a.z != b.z, up = b.c.floor > (side ? g.getY() : a.c.floor); k.jump = up;
        Vec3 to = side ? b.at() : a.at(), d = to.subtract(g.position()); if (side ? !up || g.getY() > b.c.floor - 0.3 : d.horizontalDistance() > 0.15) k.walk = new Vec3(d.x, 0, d.z);
    }

    // ------------------------------------------------------------------ in water

    /** At a sprint-swim, his eyes just over the top where there's air; out of it with a jump against the bank. */
    private void swim(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Way.Step a = step(at.step), b = step(at.step + 1); boolean out = b.c.kind != Way.Kind.SWIM;
        Vec3 to = out ? b.at() : spot(at.on + 2), d = to.subtract(g.position()); k.walk = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z); if (a.c.wet && work(g, k, at.step)) return; if (stuck(g, at, 40)) { held(g, a, b); return; }
        if (out) { k.jump = b.c.floor > g.getY() - 0.1; k.sprint = true; if (k.walk != Vec3.ZERO) k.look = g.getEyePosition().add(k.walk.normalize().scale(4)); return; }
        BlockPos in = g.blockPosition(); boolean air = k.top = g.level().getBlockState(b.cell().above()).isAir() && b.c.floor >= in.getY();
        double dy = (k.walk == Vec3.ZERO ? Math.min(b.c.floor, to.y) : b.c.floor) /* (straight down: on past the next step, or he hangs over it) */ + (air ? 0.65 : 0.4) - g.getY() - 3.2 * g.getDeltaMovement().y; // (0.75 of his rise or fall is left each tick: that's how far it still takes him)
        if (g.isSwimming() || g.isUnderWater()) { // he goes where he looks
            k.sprint = true; k.look = g.getEyePosition().add(k.walk.normalize().scale(3).add(0, Math.max(-3, Math.min(3, dy * 4)), 0)); k.jump = dy > 0.1; k.sneak = k.walk == Vec3.ZERO && dy < -0.1; if (k.jump && k.walk == Vec3.ZERO) k.walk = Vec3.directionFromRotation(0, g.getYRot()); // (no swim without W: the jump key alone is half as fast, and nothing against bubbles that pull down)
        } else if (g.level().getFluidState(in.below()).is(net.minecraft.tags.FluidTags.WATER) && Keys.canSprint(g) || !air) { k.sneak = true; k.sprint = true; } // (his eyes under, and the sprint is a swim)
        else k.jump = dy > 0;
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
