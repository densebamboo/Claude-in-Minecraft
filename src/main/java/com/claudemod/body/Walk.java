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
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Getting somewhere on foot. Way finds the steps; each tick a few ways of taking the next ones are tried on paper (Ghost) and the one that gets him farthest along is pressed: that is when to jump, how to cut a corner and
 * where to take off, all in one. The next stretch is found while he walks this one. What the way needs of his hands (a block gone, one set down) they do as he comes up to it.
 */
public final class Walk implements Move {
    static final Act GO = new Act("go", "Go somewhere. Your body takes the quickest way over what you've seen, and goes by what it sees on the way: it runs, climbs, swims, jumps gaps and opens doors, and digs through, bridges or towers up on blocks of yours where that's quicker. On a horse or another creature you ride there, round what's in between where it fits through; in a boat or any other seat you drive straight, as far as it goes. `on_foot` you get off it.",
        "{\"type\":\"object\",\"properties\":{\"to\":{\"type\":\"string\",\"description\":\"x y z, or only x z for the ground there, a person's name, a thing you see by its name, or a place of yours: home, farm, chests, mine, portal\"},\"within\":{\"type\":\"number\",\"description\":\"how close, in blocks; left out, close enough to use what is there\"},\"follow\":{\"type\":\"boolean\",\"description\":\"a person: go along with them from now on, whenever your hands are free\"},\"fly\":{\"type\":\"boolean\",\"description\":\"true: glide there on the elytra you wear, off a height, or up from the ground with firework rockets; where something lets you fly as in creative, that way\"}," + Until.SAYS + "," + Order.SAYS + "},\"required\":[\"to\"]}",
        (m, in) -> {
            var xz = java.util.regex.Pattern.compile("\\s*(-?\\d+)[ ,]+(-?\\d+)\\s*").matcher(in.get("to").getAsString()); boolean open = xz.matches(); if (open) { in = in.deepCopy(); in.addProperty("to", xz.group(1) + " " + Math.max(m.g.getBlockY(), m.g.level().dimensionType().hasCeiling() ? 0 : m.g.level().getSeaLevel()) + " " + xz.group(2)); if (!in.has("within")) in.addProperty("within", 2.5); }
            Tools.Aim a = Tools.aim(m, in); if (a.no() != null) return a.no(); Supplier<BlockPos> at = open ? ground(m.g, a.at()) : a::at; String out = com.claudemod.entity.life.FarSight.there(m.g.level(), a.at(), a.at()) ? com.claudemod.mind.Question.leaving(m.g, m.g.level().getBlockState(a.at()).getBlock()) : ""; if (!out.isEmpty()) m.event("[body] That's a portal, out of this world." + out, true);
            if (m.g.isPassenger() && !Body.order(m.g).foot) return new Ride(a.who() == null ? at : () -> a.who().blockPosition(), a.within(), open);
            if (in.has("fly") && in.get("fly").getAsBoolean()) return new Fly(a.who() == null ? at : () -> a.who().blockPosition(), a.within());
            Walk w = new Walk(a.who() == null ? at : () -> { BlockPos q = ClaudeLife.groundUnder(m.g, a.who()); return q == null ? a.at() : q; }, a.within(), null, false); w.lands = true; return w;
        });

    /** The ground there; till he has seen it, as high as the nearest to it that he has. (Exploring he had to name a height he couldn't know, said 70, and built himself up there, 5 to 7 logs three times in two minutes: 12-24 07:12.) Under a roof as high as he was. */
    private static Supplier<BlockPos> ground(ClaudeEntity g, BlockPos to) {
        BlockPos[] at = {to}; int[] next = {0}; return () -> {
            if (g.tickCount < next[0] || g.level().dimensionType().hasCeiling()) return at[0]; next[0] = g.tickCount + 20; double x = g.getX() - to.getX(), z = g.getZ() - to.getZ(), far = Math.hypot(x, z);
            for (int d = 0; d <= far; d++) {
                BlockPos c = to.offset((int) Math.round(x * d / Math.max(1, far)), 0, (int) Math.round(z * d / Math.max(1, far))); if (!com.claudemod.entity.life.FarSight.there(g.level(), c, c)) continue;
                BlockPos p = g.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c).below(); while (g.level().getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS)) p = p.below();
                if (!Way.seen(g, p) && !Way.seen(g, p.above())) continue; at[0] = to.atY(g.level().getFluidState(p).isEmpty() ? p.getY() + 1 : p.getY()); if (d == 0) next[0] = Integer.MAX_VALUE; break;
            } return at[0]; };
    }

    private final Supplier<BlockPos> to; private final double within; private final Predicate<Vec3> ok; private boolean foot;
    private ClaudeEntity me; private BlockPos goal; private List<Way.Step> path; private int i; private boolean last;
    /** The stretch being looked for while he walks, and the step of `path` it goes on from (-1: from where he stands). */
    private Way next; private int since; private int soughtAt; private Way.Step aim;
    /** Steps his body can't take from where it stood, by its own physics, or where something held him. */
    private final LongOpenHashSet bad = new LongOpenHashSet();
    private double best; private int bestStep, bestAt, lost;
    /** Ticks the whole way looked like when he was last told. */
    private double told;

    /** It's a portal he goes to: in another world he's there. */
    boolean out;
    /** When it began, and how far off it was then. */
    private int began = -1; private double far; private String by = "";

    /** On foot: nothing broken, nothing set down. */
    public Walk(Supplier<BlockPos> to, double within) { this(to, within, null, true); }
    /** Spots he has been at, and it wasn't so from there after all: the way tries a cell's middle, he comes to rest a few hundredths off it. */
    private final java.util.Set<BlockPos> blind = new java.util.HashSet<>();
    /** ok: what else has to hold where he stands at the end of it. foot: with nothing broken and nothing set down, whatever he said of it. */
    Walk(Supplier<BlockPos> to, double within, Predicate<Vec3> ok, boolean foot) { this.to = to; this.within = within; this.ok = ok == null ? null : v -> !blind.contains(BlockPos.containing(v)) && ok.test(v); this.foot = foot; }
    /** A height is a guess, mostly: where there's nothing to stand on and no way up to it he goes to the spot straight under it, so far down. */
    private boolean lands; private int under;
    /** For work beside him: only over what he has seen, and down nothing that hurts. (On foot, with no spot to do it from, he ran round all he hadn't seen yet for one: 53 s for a coal.) */
    private boolean known; Walk known(boolean only) { known = only; return this; }
    /** What keeps his hand from it, seen from a spot (Way.none). */ private java.util.function.Function<Vec3, String> why; Walk why(java.util.function.Function<Vec3, String> why) { this.why = why; return this; }

    @Override public String now() { return "walking to " + Job.xyz(goal == null ? to.get() : goal) + (me == null || goal == null ? "" : " (" + Math.round(Math.sqrt(goal.distSqr(me.blockPosition()))) + " off)") + (under > 0 ? ", straight under " + Job.xyz(to.get()) : "") + (path == null ? ", finding the way" : "") + (by.isEmpty() ? "" : " (" + by.substring(2) + ")"); }
    @Override public End soon(ClaudeEntity g) { return path == null || !last ? null : End.done("your way ends at " + Job.xyz(path.get(path.size() - 1).cell())); }
    /** At the pace he has had: a way is reckoned at a sprint, and over open ground he jumps along, a fifth quicker. */
    /** What the falls still ahead on this way take from him. */
    double harms() { return path == null ? 0 : path.get(path.size() - 1).hurt - step(i).hurt; }
    @Override public double left(ClaudeEntity g) { if (path == null || !last) return -1; double n = Way.time(g, path, i); return n * Math.max(0.8, Math.min(1, (g.tickCount - began) / Math.max(1, told - n))); }

    /** It goes by there. */
    boolean leads(Vec3 p) { return path != null && along(p).off <= 1.3; }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (g.isPassenger()) { String on = Ride.name(g.getVehicle()); if (sat++ == 0) Body.tell(g, "You get off the " + on + " to walk.", false); k.off = true; return sat > 40 ? End.cant("you can't get off the " + on) : null; }
        Fall f = Body.of(g).fall; f.way = this; f.walked = g.tickCount; BlockPos was = goal; goal = to.get().below(under); boolean there = lands && com.claudemod.entity.life.FarSight.there(g.level(), goal, goal); if (there && !out) out = g.level().getBlockState(goal).getBlock() instanceof net.minecraft.world.level.block.Portal; /* (once its land is there: asked at the order, the server fetched it first, 1.3 s for 280 blocks) */ if (there && under == 0 && within < 1 && Way.over(g, goal)) goal = goal.below(under = 1); me = g; if (from == null) from = g.blockPosition(); double d = Math.sqrt(goal.distSqr(g.blockPosition())); if (!goal.equals(was)) blind.clear(); if (was == null || was.distSqr(goal) > 2) { last = false; due = 0; began = g.tickCount; far = near = d; nearAt = g.tickCount; } // (they've moved on)
        if (d < near - 1) { near = d; nearAt = g.tickCount; } else if (g.tickCount - nearAt >= 1200) { nearAt = g.tickCount; Body.tell(g, "A minute on the way to " + Job.xyz(goal) + ", and no nearer to it: you're " + Math.round(d) + " blocks off, " + Math.round(near) + " at best. You go on.", true); } // (death 38: four minutes about the surface, over his things in the cave, and not a word)
        if (trod != null) went += Math.min(5, trod.distanceTo(g.position())); trod = g.position(); if (top == null || g.getBlockY() > top.getY()) top = g.blockPosition(); // (5: no step is, a pearl or a portal)
        if (path == null && !foot && Body.order(g).foot) { foot = true; known |= piece; } // (what fell from his work he gets to over what he sees, or not at all: he ran 53 s about the hill for a coal)
        boolean stands = g.onGround() || g.isInWater() || g.onClimbable() || Ghost.webbed(g.level(), g.getBoundingBox()); // (hanging in a web he can go on as well: he waited till it let him down, 12 s a block)
        if (out && d <= within && g.portalProcess != null && !g.isOnPortalCooldown()) { hold(g, k, Vec3.atBottomCenterOf(goal)); return null; } // (it takes 4 s, and he's there once he's through: at "done" in it his next order walked him out again)
        if (stands && d <= within && (ok == null ? !(g.isUnderWater() && new Way(g).dry(goal)) : ok.test(g.position()) && (!g.onGround() || ok.test(g.position().add(g.getDeltaMovement().multiply(2.2, 0, 2.2)))))) /* (and from where he comes to rest: 0.546 of his pace is left each tick) */ { mute(g, "he's there, and is asked to go on"); return End.done(java.util.stream.Stream.of(led(g), below(g)).filter(x -> !x.isEmpty()).collect(java.util.stream.Collectors.joining("; "))); }
        if (shut != null) { if (shut.tick(g, k) == null) return null; shut = null; bestAt = g.tickCount; }
        undone(); End e = plan(g, stands); if (e != null) return e;
        if (path != null) { int to = g.isUnderWater() ? airs(g) : 0; long at = Way.key(step(i), step(i + 1)); airs = at == airAt ? Math.max(0, Math.min(airs - 1, to)) /* (longer at it than he had reckoned: that air is none he can count on. He dug on at the ice till he drowned, 9 up to the top all the while) */ : to; airAt = at; mute = 0; } k.airs = airs; if (path == null) { mute(g, !stands ? "no footing" : g.tickCount < again ? "a cloud lies on it" : gasp ? "up for air first" : next == null ? "none begun" : next.cost()); k.gasp = gasp; return null; }
        gasp = false; undone(); Way.Step air = breathes(g); if (air != null) { hold(g, k, air.at()); return null; } if (g.isInWater()) swim(g, k); else walk(g, k);
        if (k.work == null) doors(g, k);
        return null;
    }
    /** For the log: five seconds without a step, and then each half minute, what it waits for. (He hung on a ladder for 62 s, "finding the way", and not one line said why) */
    private void mute(ClaudeEntity g, String why) { if (++mute % 600 == 100) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] no step to {} for {} s, he's at {}: {} (Walk.mute)", Job.xyz(goal), mute / 20, g.position(), why); }
    private int mute;
    private int sat; private double went; private Vec3 trod; private BlockPos top;
    /** A way that went far round, or up and over: he was there, so he knows where it led. (12-23: over a roof, and asked about it he knew nothing of it.) */
    private String led(ClaudeEntity g) {
        double line = Math.sqrt(from.distSqr(g.blockPosition())); int up = top.getY() - Math.max(from.getY(), g.getBlockY()); boolean over = up > 6; return !over && (went < 2 * line || went - line < 16) ? "" : "the way led " + (over ? "over " + Job.xyz(top) + ", " + up + " up and down again, " : "") + Math.round(went) + " blocks for " + Math.round(line);
    }
    /** On foot he can go down where he can't come up again: said when it's so. (He went down into the pit the one he's with was stuck in, and heard only "done".) */
    private String below(ClaudeEntity g) {
        if (!foot || from.getY() - g.getBlockY() < 2) return ""; Way back = way(g, Way.here(g), from, 1, null, Double.POSITIVE_INFINITY, 0); // shortcut: a tick's look, no word of it when that's too short
        return back.run(15_000_000) && (back.end == null || back.unseen()) ? "you're " + (from.getY() - g.getBlockY()) + " lower than where you set out, and over what you've seen there's no way back up on foot" : "";
    }
    /** The way he has leads only to where he can look on. */
    boolean looks() { return path != null && !last; }
    /** And that's no nearer to there than so far, from his eyes, as he measures it where he stands. (From his feet a ladder up to it, right beside him, began too far off.) */
    boolean strays(BlockPos p, double far) { return looks() && !p.closerToCenterThan(Dig.eye(me, path.get(path.size() - 1).at()), far); }
    /** Where the way he has ends; null: he has none that leads there. */
    Vec3 end() { return path == null || !last ? null : path.get(path.size() - 1).at(); }
    private int airs; private long airAt;
    private int airs(ClaudeEntity g) { for (int n = i + 1; n < path.size(); n++) if (path.get(n).air >= 300) return 1 + (int) Way.time(g, path.subList(0, n + 1), i); return 0; }
    private Way.Step gulp;
    /** That cell, with air over it, where he waits till he has the breath for what comes next under water: on to the next air, or all he can hold. (To `Way` such a cell is a full breath. He only touched it with none left, and was under the ice again: drowned, run 7, 12-24 15:24:35) */
    private Way.Step breathes(ClaudeEntity g) {
        for (int n = i; n < Math.min(i + 3, path.size() - 1); n++) { Way.Step s = path.get(n); if (s.air < 300 || path.get(n + 1).air >= 300) continue; if (s == gulp || !Body.of(g).reflex.breathes()) return null;
            int m = n + 1; while (m < path.size() - 1 && path.get(m).air < 300) m++; double need = path.get(m).air < 300 ? g.getMaxAirSupply() /* (no air at the end of it: all he can hold. With there and back and 1.5 s he was turned round three short of a fish, 8 s for nothing to save 1.5) */ : Way.time(g, path.subList(0, m + 1), n) + 30;
            if (g.getAirSupply() < Math.min(g.getMaxAirSupply(), Math.max(Reflex.HALF, need))) return s; gulp = s; }
        return null;
    }
    private boolean gasp, high, falls; private double drops; private BlockPos from, digs; private double near; private int nearAt;

    // ------------------------------------------------------------------ the way

    /** No look for a way before then. */
    private int again;
    /** How long he looks for a way in one tick, in ns. (A scene makes him slow: in a wide cave a look takes ten ticks and more.) */
    public static long slice = 15_000_000;
    private End plan(ClaudeEntity g, boolean stands) {
        if (path != null) {
            Along at = along(g.position()); if ((i = at.step) > 0) came = path.get(i - 1); sunk = step(i).sunk; Vec3 left = path.get(path.size() - 1).at().subtract(g.position());
            if (stands && at.off > 1.3) { if (g.isInWater() || !rejoin(g)) anew(Math.round(10 * at.off) / 10.0 + " off it"); } // (knocked off it. A swim drifts: from where it has taken him)
            else if (stands && i >= path.size() - 2 && (ok != null && last && g.isInWater() ? left.length() < 0.1 /* (what he sees from there he doesn't 0.3 over it: there and at once off again, 200 s) */ : left.horizontalDistance() < 0.4 && Math.abs(left.y) < 0.6)) { if (ok != null && last && left.length() < 0.1 && !ok.test(g.position())) blind.add(BlockPos.containing(path.get(path.size() - 1).at())); bestAt = g.tickCount; if (next == null && (g.tickCount >= wait || Body.of(g).reflex.onHim(24).stream().anyMatch(m -> Body.of(g).reflex.shoots(m) && Body.of(g).reflex.sees(m, g.position())) /* (one he hadn't seen till it shot; stage 3527) */)) path = null; } // (at the end of it: on from here, or as soon as he's found the rest)
            if (path != null && stands && path.get(path.size() - 1).hurt > step(i).hurt && path.get(path.size() - 1).hurt - step(i).hurt >= Way.spare(g)) anew("he can't spare that fall now"); // (hit since he worked it out: that fall is more than he can spare now)
            if (path != null && stands && step(i + 1).c.poured && !Way.bucket(g)) anew("no water left to come down into"); // (no water left to come down into)
            if (path != null && stands && g.tickCount - Body.of(g).dragged < 2) anew("what's under him carries him");
            if (path != null && stands && g.tickCount % 4 == 0 && leads(g)) anew("somebody new on it"); // (he hadn't known of it, or it has come nearer)
            if (path != null && stands && g.tickCount % 4 == 0) for (int n = i + 1; n < path.size() && n <= stop && n < i + 7; n++) if (Way.pressed(g, shy(g), path.get(n - 1), path.get(n)) || Way.hollow(g, path.get(n - 1), path.get(n)) || (n < stop ? !path.get(n).c.door && !Way.now(g, path.get(n)).same(path.get(n).c) : !path.get(n).c.dug && !Way.inWay(g, path.get(n - 1), path.get(n)).isEmpty())) { anew("it isn't as it was at " + Job.xyz(path.get(n).cell())); break; } // (it isn't as it was. In a leap he steers by it all the same: without one he pressed nothing, and fell short)
        }
        if (path != null && stands && g.tickCount % 4 == 0) { var all = Cloud.bad(g); for (int n = i + 1; !all.isEmpty() && n < path.size() && n < i + 7; n++) if (Cloud.shuts(all, path.get(n - 1).at(), path.get(n).at()) != null) { anew("a cloud on it"); break; } }
        if (path == null && (!stands || g.tickCount < again)) return null;
        if (next == null) {
            if (path == null) { Way.Step s = Way.here(g); s.sunk = sunk; seek(g, s, -1, came = null); }
            else if (!last && g.tickCount - soughtAt >= (i + 8 >= path.size() - 1 ? 5 : 30)) { boolean vain = aim != null && !aim.c.dug && Way.nothing(g, aim); int n = soughtAt < 0 && step(i + 1).c.dug ? i : Math.min(path.size() - 1, i + (vain ? 1 : 6)); if (vain) path = new ArrayList<>(path.subList(0, n + 1)); seek(g, path.get(n), n, vain ? null : n > 0 ? path.get(n - 1) : came); } // (i: he has just dug something out of the next step's way, and sees from here what's under it. Looking on from that step, the way down led back under his feet: 60 ticks for each step of a stair, not 45. vain: by now he sees that there's nothing for him where he's going to look, so from here, and back too if need be. From the end of it he laid six blocks out over the drop, and a second row on top of them to come back. And no further than that step: at a run he was past it before he knew his way, and went the whole length to look at nothing)
        }
        if (next == null || !next.run(path == null || i + 8 >= path.size() - 1 || path.get(Math.max(0, since)).cell().equals(edge) ? Body.share(g, slice) : 2_000_000) || !stands) return null; // (his keys in the air belong to the leap: new steps that led back turned him round over the gap, death 23)
        Way w = next; next = null;
        if (w.end == null || known && w.unseen() || w.unseen() && w.cloud != null && Cloud.has(w.cloud, Vec3.atBottomCenterOf(goal), Cloud.BY - within)) { // (or right where he's to go: 94 blocks about the island, looking for another way there)
            if (since < 0) {
                if (!through && !Body.of(g).reflex.rings(Vec3.atBottomCenterOf(goal)).isEmpty()) { through = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] no way round the dragon to {}: past her (Walk.plan)", Job.xyz(goal)); return null; }
                if (w.cloud != null) { String on = Cloud.name(g, w.cloud) + " lies on your way, at " + Job.xyz(w.cloud.blockPosition()); Body.why(g, on + ": you wait till it's gone", "{}: he waits (Walk.plan)", on); again = g.tickCount + 20; return null; } // (half a minute at most)
                boolean had = gasp; if (gasp = g.getAirSupply() < g.getMaxAirSupply() && Body.of(g).reflex.breathes()) { if (!had) Body.why(g, "short of breath down there you find no way to " + Job.xyz(goal) + ": you come up first and look again", "short of breath, no way to {} from {}: up first (Walk.plan)", Job.xyz(goal), g.position()); return null; } // (short of breath nothing is in his reach: he comes up first and looks again. "No way there", 47 under it with a pickaxe in his hand)
                if (lands && under == 0 && (under = w.under()) > 0) { Body.tell(g, "There's nothing to stand on at " + Job.xyz(goal) + ", and no way up to it: you go to " + Job.xyz(goal.below(under)) + ", straight under it.", false); return null; }
                Way more = foot || known ? null : way(g, Way.here(g), goal, within, ok, 0, 9999); String need = ""; int has = more == null ? 0 : count(g, Walk::builds), falls = more == null ? 0 : count(g, Walk::falls); // (would it do with blocks enough? shortcut: a tick's look, no word of it when that's too short)
                if (more != null && more.run(15_000_000) && more.end != null && more.end.put + more.end.fell > 0) need = ". You'd need " + (more.unseen() ? "at least " : "") + (more.end.put + more.end.fell) + " blocks to set for it, there are " + (has + falls) + " on you" + (falls > 0 ? ", " + falls + " of a kind that falls: good straight up, not over a gap" : "");
                all = w.all(); return End.cant(w.none(foot, why) + (foot && Body.order(g).foot ? ". That's with `on_foot`, as you asked: nothing broken, nothing set down. Without it you may dig and build your way there" : "") /* (12-28, 17 of one's 47 walks: he asked for it each time, and took the stone in the way for his prison) */ + need + by);
            }
            last = true; path = new ArrayList<>(path.subList(0, Math.min(path.size(), Math.max(since, i + 1) + 1))); return null; // (the rest was no way: from the end of this one, or the step he's on, he looks once more)
        }
        if (since >= 0 && i > since) { if (i < path.size() - 1) return null; path = null; return plan(g, stands); } // (he's past where it goes on from: what he has of it still stands)
        List<Way.Step> on = w.steps(); double all = w.time(); if (born < 0) born = g.tickCount; if (most > 0 && g.tickCount - born + all > most) return End.cant("the way to it is a long one: " + Math.round(all / 20) + " s from here" + (w.unseen() ? " and more" : "") + ", by " + Job.xyz(w.end.cell()));
        if (w.unseen() && on.size() == 1 && since < 0) Body.of(g).seen.add(w.end.cell()); // (he stands right by it)
        if (since >= 0) { List<Way.Step> p = new ArrayList<>(path.subList(i, since)); p.addAll(on); on = p; }
        if (!w.unseen()) due = 0; else if (!w.enough()) due = g.tickCount + 1.1 * (Way.time(g, on.subList(0, Math.max(0, since - i) + 1), 0) + all) + 20;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] way {}: {} steps, {} {} ({} s in all), at {}; {}", since < 0 ? "from here" : "on from " + Job.xyz(on.get(0).cell()), on.size(), w.unseen() ? "to where he can't see yet," : "there,", Job.xyz(w.end.cell()), Math.round(all / 20), g.position(), w.cost());
        bestStep -= i; if (since < 0) { bestStep = -1; bestAt = g.tickCount; } path = on; i = 0; last = !w.unseen(); aim = last ? null : w.end; /* (going on, he's no nearer than he was) */ leads(g);
        boolean first = told == 0; double looked = !first ? told : lands ? far * Way.RUN : 1e9; if (first) { told = all; ahead(g, all); } // (as he says it, it looks as far as it's off)
        if (all > 2 * looked + 100 && !(first && com.claudemod.mind.Mind.of(g).warned("the long way to " + Job.xyz(goal)))) {
            told = all; Body.tell(g, "The way to " + Job.xyz(goal) + " is longer than it look" + (first ? "s" : "ed") + ": about " + Math.round(all / 20) + " s from here" + (w.unseen() ? ", by " + Job.xyz(w.end.cell()) + "." + w.nearest(" by what you've seen") : "") + ". You go on.", true); } // (12-25 02:32:37: 51 s round over the land for forty on in his tunnel, and he was up its stairs before he saw it himself)
        double hurt = path.get(path.size() - 1).hurt - path.get(0).hurt, health = Body.of(g).reflex.has(); if (hurt > drops + 0.5) { drops = hurt; int n = java.util.stream.IntStream.range(1, path.size()).boxed().max(java.util.Comparator.comparingDouble(m -> path.get(m).hurt - path.get(m - 1).hurt)).get(); Body.tell(g, "On your way to " + Job.xyz(goal) + " you drop " + Math.round(path.get(n - 1).at().y - path.get(n).at().y) + " down to " + Job.xyz(path.get(n).cell()) + ", and that takes " + Math.round(hurt) + " of your " + Math.round(health) + " health. You go on.", hurt >= 4); } // (12-24 06:06: 10 down through a floor, 7 health, and all he heard was "done")
        if (!falls && w.unseen() && !w.falls().isEmpty()) { falls = true; Body.tell(g, "You know no whole way to " + Job.xyz(goal) + ": you go by " + Job.xyz(w.end.cell()) + ", and what's behind that you haven't seen" + w.falls() + ". You go on.", true); } // (death 9, 12-24 03:22: from his own shaft up and west into a cave, 93 s, and not a word of the drop that kept him from it)
        int air; if (!high && w.unseen() && !foot && (air = w.under() - (int) within) > count(g, Walk::builds) + count(g, Walk::falls)) { high = true; Body.tell(g, "There's nothing to stand on at " + Job.xyz(goal) + ": straight up from the ground under it that's at least " + air + " blocks to set, and there are " + (count(g, Walk::builds) + count(g, Walk::falls)) + " on you. You go on and look for another way up.", true); } // (the End, 12-23: 42 up beside a tower with a few blocks left. 410 s from one corner of the rock to the next, not a word of it, till he had dug up enough by chance: then 19 s)
        if (!over) { long n = path.stream().filter(s -> s.c.set && w.deadly(s.under())).count(); if (over = n > 2) { Mob foe = foe(g); Body.tell(g, "Your way to " + Job.xyz(goal) + " goes " + n + " blocks on a bridge of yours over what would kill you" + (foe == null ? "." : "; the nearest you know of: " + com.claudemod.entity.life.Perception.about(g, foe) + ".") + (w.sure() ? " Round it or through the rock it's at least " + Math.round(n * w.fall() / 20) + " s longer, for all you've seen." : "") + (g.getInventory().hasAnyMatching(t -> builds(t) && !burns(t)) ? "" : " All you have to build it of burns."), true); } }
        if (!spent && !foot) { Way.Step a = path.get(0), z = path.get(path.size() - 1); int n = z.put + z.fell - a.put - a.fell, has = count(g, Walk::whole), easy = easy(g, Walk::whole); if (n > 0) { long row = path.stream().filter(s -> s.c.set && w.deadly(s.under())).count(); if (easy - n >= row) n += (int) row; } /* (the row beside: wide) */ List<ItemStack> dear = Place.has(g).stream().filter(t -> whole(t) && !Body.order(g).off(t)).flatMap(t -> java.util.stream.IntStream.range(0, t.getCount()).mapToObj(m -> t)).collect(java.util.stream.Collectors.groupingBy(ItemStack::getItem)).values().stream().flatMap(l -> l.stream().limit(worth(l.get(0)) > 0 ? Body.of(g).fetched(l.get(0).getItem()) : l.size())).sorted(java.util.Comparator.<ItemStack>comparingInt(t -> Math.min(worth(g, t), worth(t) > 0 ? -1 : 0)).reversed()).limit(Math.max(0, n - easy)).toList(); int of = dear.size(); boolean wakes = n > 2 && n >= has /* (five of eight times it was a single one that woke him) */ || of > 2 || dear.stream().anyMatch(t -> worth(t) < -1); if (spent = n > 0 && (wakes || dear.stream().anyMatch(t -> Body.of(g).fetched(t.getItem()) > 0))) Body.tell(g, "Your way to " + Job.xyz(goal) + " takes " + (n >= has ? "your last " + has : n) + " blocks to set" + (of > 0 ? ", " + of + " of them your " + dear.stream().map(t -> Job.id(t.getItem())).distinct().collect(java.util.stream.Collectors.joining(" and ")) + ": of what's easier come by there's " + (easy == 0 ? "nothing" : "only " + easy) + " on you" : "") + ". You go on.", wakes); } // (the last 18 went on a bridge, and not a word)
        if (!breaks) { List<BlockPos> own = java.util.stream.IntStream.range(1, path.size()).filter(n -> path.get(n).c.dug).boxed().flatMap(n -> Way.inWay(g, path.get(n - 1), path.get(n)).stream()).filter(p -> Way.kept(g, p)).distinct().toList(); if (breaks = !own.isEmpty()) Body.tell(g, "Your way to " + Job.xyz(goal) + " goes through what " + com.claudemod.entity.life.Owners.work(g, own.get(0)) + ": " + Way.names(g, own) + ". You go on.", true); }
        Body.order(g).way(g, goal, path, busy + w.dark(), all); if (path.size() < 2 && !last) path = null;
        return null;
    }
    /** Ticks he has dug on it so far. */ private int busy;
    /** Where it leads, as he sets out: only when that's out of the light into the dark, by where he died, or something on his own list. No more than that, whether he goes is his own call. (Death 69: `go` said nothing, and 83 min before he had died 14 off from there, by a skeleton too.) */
    private void ahead(ClaudeEntity g, double all) {
        if (Body.of(g).move != this) return; List<BlockPos> by = new ArrayList<>(path.stream().map(Way.Step::cell).toList()); long dark = Math.round(all / 20 * by.stream().filter(p -> Tools.dark(g, p)).count() / by.size()); by.add(goal); String own = com.claudemod.entity.life.DeathLog.by(g, by) + com.claudemod.mind.Mind.of(g).noted(by);
        if ((!own.isEmpty() || dark >= 10 && !Tools.dark(g, g.blockPosition())) && !com.claudemod.mind.Mind.of(g).warned("the way to " + Job.xyz(goal))) Body.tell(g, "Your way to " + Job.xyz(goal) + " takes about " + Math.round(all / 20) + " s" + (dark > 0 ? ", " + dark + " of them in pitch dark" : "") + "." + own + " You go on.", true);
    }
    /** Back onto it a few steps on, and the rest of it stands. (He looked for the whole way anew after each blow: a zombie took him from 20 to 0 in 7.5 s, most of them standing.) */
    private boolean rejoin(ClaudeEntity g) {
        int n = Math.max(i, Math.min(stop - 1, i + 3)); Way w = way(g, Way.here(g), path.get(n).cell(), 0.5, null, 0, 0); if (!w.run(5_000_000) || w.end == null || w.unseen()) return false;
        List<Way.Step> p = w.steps(); if (next != null && since > n) since += p.size() - 1 - n; else next = null;
        p.addAll(path.subList(n + 1, path.size())); path = p; i = 0; came = null; bestStep = -1; bestAt = g.tickCount; undone(); Body.why(g, "something moves you off your way to " + Job.xyz(goal), "off his way at {}, back onto it at {} (Walk.rejoin)", g.position(), Job.xyz(w.end.cell())); return true;
    }
    /** The step he came by to the one he's on. */
    private Way.Step came; private int sunk;
    /** Where he last looked down before he set the first block out from there. */
    private BlockPos edge;
    private Way.Back rear;
    /** When he'd be there by his last whole look for a way, and a tenth: one after it that keeps to that is over at once. */
    private double due;
    private void seek(ClaudeEntity g, Way.Step s, int n, Way.Step by) {
        double lost = known ? Double.POSITIVE_INFINITY : Math.max(0, g.tickCount - began - (far - Math.sqrt(goal.distSqr(g.blockPosition()))) * Way.RUN);
        next = way(g, s, goal, within, ok, lost, 0); if (!known) { if (rear == null || !rear.goal.equals(goal) || g.tickCount - rear.since > 600) rear = new Way.Back(goal, g.tickCount); next.back = rear; } if (by != null) next.behind(by); since = n; soughtAt = g.tickCount;
        if (path == null || !last) next.hope = due - g.tickCount - (n > 0 ? Way.time(g, path.subList(0, n + 1), i) : 0);
    }
    private Way way(ClaudeEntity g, Way.Step s, BlockPos to, double within, Predicate<Vec3> ok, double lost, int spare) { boolean foot = this.foot || kept > 1; Way.Step on = s.put + s.fell == 0 ? s : step(i); /* (what he has set by now has left his pack) */ Way w = new Way(g, s, to, within, ok, bad, new Way.Hands(foot, foot ? 0 : on.put + spare + count(g, Walk::builds), foot ? 0 : on.fell + count(g, Walk::falls), lost, lost < 1e9 ? lost / (Way.RUN * Math.max(1, far)) : 0, g.tickCount - nearAt, bold || !full.isEmpty() ? shy(g) : Body.of(g).reflex.shy(through ? null : Vec3.atBottomCenterOf(to)))); w.minds = minds(); if (known) w.spare = 0; /* (off his bridge he went 12 down for one block of it) */ else if (piece) w.spare = Math.min(2, Way.spare(g)); return w; }
    private boolean minds() { return !bold && full.isEmpty(); }
    /** It's for one piece of what he dug, no more: worth half a heart of a fall at most. (For one netherrack 15 down, 12 health, stage 3172.) */
    boolean piece;
    /** No longer a way than that, in ticks; 0: as long as it takes. (Things within 8 blocks, he said, and he ran 29 s out of the house and round for one of them.) */ double most; private int born = -1;
    /** He has said so himself (a fight): what a hit would cost doesn't count. */
    boolean bold; /** Till then he has time to say something else. */ private int wait; /** There's no way round a dragon that sits: past her then. */ boolean through;
    private boolean any(List<Mob> by, java.util.function.BiPredicate<Mob, Vec3> does, int n) { return by.stream().anyMatch(m -> does.test(m, path.get(n).at())); }
    /** The way leads by some that kill him with a hit each: he hears it at once, and his feet go on (what it costs him to go round them is in its price: Reflex.shy). Where a hit would throw him down he has four seconds from that word on, short of there and out of its sight, and goes past if he says nothing else. (At once, he was over the edge 2 s after he heard it; and "no" was for a thing he may do.) True: it was news to him, and he looks for a way once more. (They stopped there: 13 orders of the dragon run ended with it, 12 times of 18 in their sight, five times he was dead within half a minute.) */
    private boolean leads(ClaudeEntity g) {
        if (bold || !full.isEmpty()) return false; Reflex r = Body.of(g).reflex; List<Mob> by = r.kill(path.subList(i, path.size()), last ? null : Vec3.atBottomCenterOf(goal)); if (by.isEmpty()) return false; double all = by.stream().mapToDouble(r::hurts).sum(); boolean down = all < r.has(), news = r.news(by); if (down) wait = r.told(by) + 80; /* (his reflex may have told him first: then he went straight on past it) */
        String what = " leads past a " + by.get(0).getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " at " + Job.xyz(BlockPos.containing(r.at(by.get(0)))) + (by.size() > 1 ? " and " + (by.size() - 1) + " more" : "") + ": " + (down ? "a hit of its there would throw you down over the edge" : "one hit of " + (by.size() > 1 ? "each" : "its") + " takes " + Math.round(all) + ", you have " + Math.round(r.has()));
        boolean stops = g.tickCount < wait; if (stops) { List<Mob> on = r.onHim(24); java.util.function.BiPredicate<Mob, Vec3> gets = (m, v) -> r.shoots(m) ? r.sees(m, v) : r.tosses(m, v); int n = i; while (n + 1 < path.size() && !any(by, r::downs, n + 1)) n++; while (n > i && (any(by, r::sees, n) || any(on, gets, n))) n--; if (stops = !any(on, gets, n)) { path = new ArrayList<>(path.subList(0, n + 1)); next = null; last = true; } } // (no waiting where one gets at him: four seconds on a rim, till the hoglin came and threw him over it, stage 3518; for a skeleton 24 off he stood those four seconds on his row before four blazes; speedrun 12-25, death 2, stage 3527)
        if (news) Body.tell(g, "Your way to " + Job.xyz(goal) + what + (down && stops ? ". You stop short of there for 4 s, in case you say something else, and then you go on past it." : ". You go on."), true); return news;
    }
    private List<Way.Shy> shy(ClaudeEntity g) { return full.stream().filter(Entity::isAlive).map(m -> new Way.Shy(m.getBoundingBox(), past ? m instanceof net.minecraft.world.entity.monster.Creeper c && c.getSwellDir() <= 0 ? 3.5 : 0 /* (three blocks light it) */ : m.getBoundingBox().getCenter().distanceTo(g.position()) + (wide ? 1 : -0.5), Double.POSITIVE_INFINITY)).toList(); }
    /** What he's getting away from. */
    List<? extends Entity> full = List.of();
    /** There's no way but past it. */
    boolean past;
    /** The first way led by it: only steps that lead off from it, till he's a block farther. */
    boolean wide;
    /** Behind "no block on you": that there is one, and he said to keep his hands off it. */
    static String but(ClaudeEntity g, Predicate<ItemStack> is) { return Place.has(g).stream().anyMatch(t -> is.test(t) && Body.order(g).off(t)) ? " but what you keep your hands off" : ""; }
    /** How many such blocks on him he may use up. */
    static int count(ClaudeEntity g, Predicate<ItemStack> is) { Order o = Body.order(g); return Place.has(g).stream().filter(t -> is.test(t) && !o.off(t)).mapToInt(ItemStack::getCount).sum(); }
    /** A whole block, plain and staying where it's put, no table to work at: what a bridge or a tower is made of. */
    static boolean builds(ItemStack t) { return whole(t) && !falls(t); }
    /** The slot of what his body sets by itself, of what would do there: what he spares last, what falls first; then rubble, then anything but wood, and wood when there's nothing else (six logs went into cover, and none were left for his shield: death 1 of the fresh world, 12-23); what's in his hand before what he has to fetch, of the kind he has most of; -1: none on him that he may use up. */
    static int block(ClaudeEntity g, Predicate<ItemStack> fit) {
        var inv = g.getInventory(); Order o = Body.order(g); ItemStack t = Place.has(g).stream().filter(x -> fit.test(x) && !o.off(x)).max(java.util.Comparator.<ItemStack, Boolean>comparing(x -> !Body.of(g).reflex.spares(x)).thenComparing(x -> worth(g, x) != -1).thenComparing(Walk::falls).thenComparing(x -> worth(g, x)).thenComparing(x -> !burns(x))
            .thenComparing(x -> Tunnel.rubble(x) && x == inv.getSelected()).thenComparing(x -> inv.countItem(x.getItem())).thenComparing(x -> x == inv.getSelected())).orElse(null); return t == null ? -1 : Place.slot(g, x -> x == t);
    }
    private static int worth(ItemStack t) { return Tunnel.rubble(t) ? 2 : t.is(net.minecraft.tags.ItemTags.LOGS) || t.is(net.minecraft.tags.ItemTags.PLANKS) || hot(t) ? 0 : ((BlockItem) t.getItem()).getBlock().defaultDestroyTime() >= 3 ? -2 /* (obsidian, a block of iron: hard come by. Three on him, one went as a step) */ : 1; }
    /** What he went out for himself goes after all that lies about, down to the last he had of it before. (Main, 12-28 02:20: the eight he had just collected went into a bridge.) */
    private static int worth(ClaudeEntity g, ItemStack t) { int w = worth(t); return w > -1 && g.getInventory().countItem(t.getItem()) <= Body.of(g).fetched(t.getItem()) ? -1 : w; }
    /** How many such blocks on him lie about anywhere, and he didn't go out for them. */
    private static int easy(ClaudeEntity g, Predicate<ItemStack> is) { Predicate<ItemStack> e = t -> is.test(t) && worth(t) > 0; return count(g, e) - Place.has(g).stream().filter(t -> e.test(t) && !Body.order(g).off(t)).map(ItemStack::getItem).distinct().mapToInt(Body.of(g)::fetched).sum(); }
    /** Magma: whoever steps on it burns, not whoever crouches. */
    private static boolean hot(ItemStack t) { return net.minecraft.world.level.pathfinder.WalkNodeEvaluator.isBurningBlock(((BlockItem) t.getItem()).getBlock().defaultBlockState()); }
    static boolean burns(ItemStack t) { return ((BlockItem) t.getItem()).getBlock().defaultBlockState().ignitedByLava(); }
    /** Gravel, sand: straight up it's as good. */
    static boolean falls(ItemStack t) { return whole(t) && ((BlockItem) t.getItem()).getBlock() instanceof Fallable; }
    private static boolean whole(ItemStack t) { return t.getItem() instanceof BlockItem b && !(b.getBlock() instanceof net.minecraft.world.level.block.CraftingTableBlock) && !b.getBlock().defaultBlockState().hasBlockEntity() && Block.isShapeFullBlock(b.getBlock().defaultBlockState().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)); }

    /** How far along the way a spot is: the step it's past, blocks on from step i, blocks off the way, and how low the way is there. */
    private record Along(int step, double on, double off, double low) { }
    private Along along(Vec3 p) {
        double done = 0; Along r = null;
        for (int n = i; n < path.size() && n < i + 8 && (n == i || n < stop); n++) {
            Vec3 a = path.get(n).at(), b = path.get(Math.min(n + 1, path.size() - 1)).at(); double x = b.x - a.x, z = b.z - a.z, flat = x * x + z * z, len = flat < 1e-6 ? Math.abs(b.y - a.y) : Math.sqrt(flat);
            double t = flat < 1e-6 ? len < 1e-6 ? 0 : (p.y - a.y) / (b.y - a.y) : ((p.x - a.x) * x + (p.z - a.z) * z) / flat; t = Math.max(0, Math.min(1, t));
            double low = Math.min(a.y, b.y), high = Math.max(a.y, b.y), over = Math.max(0, p.y - high), dy = p.y < low ? low - p.y : flat < 1e-6 ? over : Math.max(0, over - 1.3) + 0.01 * over, off = Math.hypot(a.x + x * t - p.x, a.z + z * t - p.z) + dy;
            if (r == null || off < r.off + 1e-6 || off < 0.1 && p.y < a.y + 0.1 && deep(path.get(n - 1), path.get(n)) /* (down it already: right on the middle of where he landed he was there, by every key he tried, and stood for good) */) r = new Along(n, done + t * len, off, low);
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
    /** A drop that's only good into water, or right where he has reckoned what it takes from him. */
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
    /** As SLOW, and to the next step's middle already while he stands on the edge: where his way goes back in under it, any spot further on lies under his own feet, and he stood there. */
    private static final double OFF = 0.61;
    private boolean fell, low; private Vec3 way; private boolean press; // (low: a roof he only fits under crouched, here or at the next step; way, press: what the last try pressed first)
    private List<net.minecraft.world.entity.LivingEntity> bodies = List.of(); private Way sees; // (whom he might run into; what he has seen, for this tick)
    private Float held; // (the way he faces and has to, his eyes on a dig: his keys take him eight ways round it and no other)

    private void walk(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Way.Step a = step(at.step), b = step(at.step + 1);
        if (g.onGround()) fell = false; else if (!fell && g.getY() < at.low - 0.7) { fell = true; if (g.hurtTime == 0) bad.add(Way.key(a, b)); /* (nobody knocked him off it: it doesn't hold him) */ Body.why(g, "you come down off your way to " + Job.xyz(goal), "off his way at {} going {}, step {} of {}: {} (Walk.walk)", g.position(), g.getDeltaMovement(), at.step, stop, path.stream().skip(at.step).limit(5).map(s -> Job.xyz(s.cell()) + " " + s.c.kind + (s.c.dug ? " dug" : "") + (s.c.set ? " set" : "")).toList()); }
        low = a.c.low || b.c.low || a.y == b.y && a.c.floor > a.y + 0.2 && new Way(g).roof(b.x, a.y, b.z) < a.c.floor + 1.8; k.sneak = low; if (work(g, k, at.step)) return; if (k.work != null && a.c.kind == Way.Kind.CLIMB) return; // (no key: against the wall he'd climb, and off the ground each block takes five times as long; hanging he holds on by himself)
        Way.Step off = step(at.step + 2); if (g.onClimbable() && a.x == b.x && a.z == b.z && b.y < a.y && b.c.kind == Way.Kind.CLIMB && g.getY() < b.c.floor + 0.4 && (off.x != b.x || off.z != b.z)) { a = b; b = off; } // (that's where he goes off it to the side: at the foot of it he may be out of the vine already)
        else if (g.onClimbable() && b != off && b.c.kind == Way.Kind.CLIMB && (a.x != b.x || a.z != b.z) && g.getBlockX() == b.x && g.getBlockZ() == b.z && g.getBlockY() >= b.y) { a = b; b = off; } // (over in the next vine: from here on it's the step after. At full pace to its middle he was too fast to stop before its far side)
        if (g.onClimbable() && a.x == b.x && a.z == b.z || g.onClimbable() && (b.c.floor > g.getY() - 0.6 || b.c.kind == Way.Kind.CLIMB || a.c.kind == Way.Kind.CLIMB && !room(g, b))) { if (stuck(g, at, 20)) held(g, a, b); else climb(g, k, a, b); return; }
        if (back != null) { // (first the run-up)
            Vec3 d = back.subtract(g.position()); bestAt = g.tickCount; if (d.horizontalDistance() < 0.3 || !g.onGround()) back = null; else { k.walk = new Vec3(d.x, 0, d.z); k.sneak |= d.dot(g.getDeltaMovement().multiply(1, 0, 1)) < 0; return; } // (what's left of his speed takes him the other way still, over the edge behind his shield: 3331)
        }
        if (stuck(g, at, 20)) { held(g, a, b); return; }

        sees = new Way(g); bodies = Perception.known(g, net.minecraft.world.entity.LivingEntity.class, g.getBoundingBox().inflate(5), e -> e != g && e.isPushable());
        held = k.exact && k.look != null ? Keys.yaw(g, k.look) : null; boolean runs = !low && Keys.canSprint(g); double most = -1e9; Vec3 dir = null; boolean jump = false, fast = runs;
        for (double ahead : new double[] {4, 2, 1}) { // (no jump for pace while he digs: off the ground a dig takes five times as long)
            for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { if (how == NOW && (low || k.work != null)) continue; double s = attempt(g, ahead, how, runs); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = runs; } }
            if (most > at.on + 4) break; // (as fast as he runs)
        }
        if (most < at.on + 0.5) for (double ahead : new double[] {SLOW, OFF, BRAKE}) for (int how = g.onGround() ? NEVER : EDGE; how <= EDGE; how++) { if (how == NOW && (low || k.work != null)) continue; double s = attempt(g, ahead, how, false); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = false; } }
        if (most < at.on + 0.1) for (boolean run : new boolean[] {runs, false}) for (double ahead : new double[] {-4, -2, -1}) for (int how = g.onGround() ? NOW : EDGE; how <= EDGE; how++) { if (how == NOW && (low || k.work != null)) continue; double s = attempt(g, ahead, how, run); if (s > most + 0.1) { most = s; dir = way; jump = press; fast = run; } }
        if (most < -1e6) { // nothing he can press takes him on from here
            Body.why(g, "no step or jump of yours takes you on from there towards " + Job.xyz(goal), "no key takes him on at {} from {} to {} (Walk.walk)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()));
            if (!g.onGround()) { Vec3 to = onto(b, g.position(), g.getDeltaMovement(), false); k.walk = new Vec3(to.x, 0, to.z); return; } // (falling: as near to it as he can still steer)
            k.sneak = true; if (!bodies.isEmpty()) { bodies = List.of(); if (attempt(g, 1, NEVER, false) > -1e6) { if (g.getDeltaMovement().horizontalDistance() < 0.03) held(g, a, b); return; } } // (only who stands there keeps him from it)
            if (runUp(g, a, b)) return;
            if (g.getDeltaMovement().horizontalDistance() < 0.03 && !Body.of(g).reflex.holds() && !g.isUsingItem() /* (behind his shield no leap carries: that's the shield, not the leap. Given up at the last of eight for one arrow, 12-24) */ && ++lost > 3) { lost = 0; bad.add(Way.key(a, b)); if (a != b) for (int n = at.step + 1; n < path.size() && n < at.step + 3; n++) bad.add(Way.key(a, step(n))); anew("no key takes him on"); }
            return;
        }
        lost = 0; k.walk = dir == null ? Vec3.ZERO : dir; k.coast = dir == null; k.drops = !g.onGround(); k.jump = jump; k.sprint = fast;
    }

    /** Way.all of the search that found none. */
    List<BlockPos> all;
    /** The first step his hands aren't done with: that far his feet may go. */
    private int stop;
    private void undone() { stop = path == null ? 0 : path.size(); for (int n = i + 1; n < stop && n < i + 8; n++) if (Way.bare(me, path.get(n)) || path.get(n).c.dug && Reflex.falls(me, path.get(n).cell()) || !Way.inWay(me, path.get(n - 1), path.get(n)).isEmpty() || Way.hollow(me, path.get(n - 1), path.get(n))) stop = n; }
    /** What that step needs of them: digs ahead of him as he comes, sets the block he steps on as his eyes get past the edge. True: his feet go with it. */
    private boolean work(ClaudeEntity g, Keys k, int s) {
        if (stop >= path.size() || stop > s + 5) return false;
        Way.Step a = path.get(stop - 1), b = path.get(stop); List<BlockPos> solid = Way.inWay(g, a, b);
        Vec3 by = solid.stream().noneMatch(p -> p.getX() == a.x && p.getZ() == a.z && p.getY() > a.y + 1 && Way.seen(g, p.above()) && g.level().getBlockState(p.above()).getBlock() instanceof net.minecraft.world.level.block.Fallable) ? null : new Way(g).beside(a), off = g.position().subtract(a.at()); // (sand over the block over his head: that one he takes out from beside it)
        if (by != null && Math.max(Math.abs(off.x), Math.abs(off.z)) < 0.85) { k.walk = by.subtract(g.position()).multiply(1, 0, 1); k.sprint = false; return true; }
        for (BlockPos p : solid) { BlockHitResult h = Dig.sight(g, g.getEyePosition(), p); if (h == null) h = Dig.through(g, g.getEyePosition(), p); if (h == null) continue; var harm = Harm.on(g, h.getBlockPos()); if (harm != null) { out(a, b, "dug out at " + Job.xyz(h.getBlockPos()) + " it'd harm him: " + harm); return true; } if (Way.stays(g, h.getBlockPos())) { out(a, b, "not for his hands: " + Way.name(g.level().getBlockState(h.getBlockPos())) + " at " + Job.xyz(h.getBlockPos())); return true; }
            BlockPos on = h.getBlockPos(); if (!on.equals(a.under()) && Body.of(g).left.breaks(g, on) && (on.equals(BlockPos.containing(g.getX(), g.getY() - 0.5, g.getZ())) || path.subList(Math.min(s + 1, stop - 1), stop - 1).stream().anyMatch(q -> q.under().equals(on)))) continue; // (he's on it yet, or has to cross it first: all but its last tick. With a good pickaxe it was gone before he was off it, 28 down)
            bestAt = g.tickCount; if (!on.equals(digs)) { digs = on; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] in his way: the {} at {}, he digs it (Walk.work)", Way.name(g.level().getBlockState(on)), Job.xyz(on)); } busy++; Dig.hold(g, k, h, Dig.tool(g, g.level().getBlockState(h.getBlockPos())), r -> { if (r > 0) { kept = 0; soughtAt = -100; shuts(g, a, b, on); } else if (r < 0) { kept(g, "The " + Way.name(g.level().getBlockState(on)) + " at " + Job.xyz(on) + " is still there after you dug right through it"); out(a, b, "it's still there"); } }); if (by != null) k.walk = Vec3.ZERO; return by != null; }
        if (!solid.isEmpty() || !Way.bare(g, b) || stop > s + 1 && (stop > s + 2 || a.x - step(s).x != b.x - a.x || a.z - step(s).z != b.z - a.z || a.y != step(s).y)) return false; // (straight on from here a bridge goes at a run)
        BlockPos p = b.under(); boolean up = a.x == b.x && a.z == b.z; var inv = g.getInventory();
        int slot = block(g, t -> builds(t) || up && falls(t)); if (slot < 0) { out(a, b, "no block on him to set there"); return true; }
        BlockHitResult h = Place.in(g, p) != null ? null : Place.click(g, g.getEyePosition(), p, inv.getItem(slot), x -> true); Vec3 d = (up ? a : b).at().subtract(g.position());
        if (h != null && b.c.blind && !a.c.set) { if (!a.cell().equals(edge)) { edge = a.cell(); seek(g, a, stop - 1, null); } if (next != null && since == stop - 1) { if (last && !next.sure()) next = null; else { h = null; bestAt = g.tickCount; } } } // (he couldn't see down there when he planned it, and now he does: first he looks again. Down a hill with steps he had laid five logs out level, and came back over them. With a way that leads there he has, only as long as that look can find a shorter one for sure: it took him 5 s, "held" was 2, and he gave the bridge up, a cow over a gap, 12-24)
        if (h != null && !up && a.y == b.y && wide(g, k, a, b, slot)) h = null; // (this tick's click isn't his floor)
        String what = Job.id(inv.getItem(slot).getItem()); if (h != null) Place.set(g, k, h, slot, r -> { if (r > 0 && !g.level().getBlockState(p).canBeReplaced()) { kept = 0; Body.of(g).set.put(p, g.level().getBlockState(p).getBlock()); soughtAt = -100; } else { kept(g, "The " + what + " you set at " + Job.xyz(p) + " didn't stay"); out(a, b, "his block didn't stay"); } }); k.floor = k.work; k.sneak |= hot(inv.getItem(slot)); // (it's there only once his feet are on it: his reflex would see it a tick too late)
        if (up ? g.getDeltaMovement().horizontalDistance() >= 0.1 : !g.onGround()) return false; // (his feet stay with the leap: with W held toward that block nothing braked him, and he shot past the corner where his bridge began. With his run too: two down onto that middle, he slid on into the lava beside it, 12-24 23:47)
        if (up) { Place.up(g, k, p); k.sneak |= com.claudemod.entity.ClaudeEntity.usableBlock(g.level(), p.below()); } // (what opens under a click he clicks on crouched, and off three quarters of a block his feet are past that cell for one tick: he crouches as he leaves the ground)
        else { k.walk = new Vec3(d.x, 0, d.z); k.sprint = Keys.canSprint(g); Ghost z = new Ghost(g); for (int n = 0; n < 2; n++) z.tick(k.walk.normalize(), false, k.sprint && h == null); if (h == null && !z.ground) k.sneak = true; } // (over the edge next tick, and no block there yet: held on it. Two ticks on paper: the one that takes him over it still finds ground)
        if (stuck(g, along(g.position()), 40)) held(g, a, b); return true;
    }
    /** What he has just broken on his way lets lava in: a block back into it at once, and another way. (Dragon run 12-24, 09:14, death 3: two faces of it open before him, and he dug on for 1.4 s till it was on him) */
    private void shuts(ClaudeEntity g, Way.Step a, Way.Step b, BlockPos on) {
        BlockPos q = Dig.lava(g, on, java.util.Set.of(on.below())); if (q == null) return; int slot = block(g, Walk::builds); out(a, b, "lava at " + Job.xyz(q) + " behind what he dug out at " + Job.xyz(on) + (slot < 0 ? ", and no block on him to shut it with" : ", he shuts it again"));
        if (slot >= 0) { BlockItem i = (BlockItem) g.getInventory().getItem(slot).getItem(); shut = new Place(on, i, s -> true, Job.id(i), true); }
    }
    private Place shut;
    /** Where this bridge of his began, and whether there's enough on him for two rows all the way. (Main, 12-28 02:33: one wide and then three; with 30 blocks for 19 he laid 13 rows of two and went on on one.) */
    private BlockPos bank; private boolean two;
    /** Over what would kill him, one beside it first when there's enough on him for that all the way, on the side away from the nearest that's after him: a knock from there lands him on it. (Death 37: a fireball, on a bridge one wide over lava.) */
    private boolean wide(ClaudeEntity g, Keys k, Way.Step a, Way.Step b, int slot) {
        BlockPos p = b.under(); Way w = new Way(g); int easy = easy(g, Walk::builds); if (!w.deadly(p)) return false; List<Way.Step> bare = path.stream().skip(stop).filter(n -> Way.bare(g, n)).toList(); BlockPos end = path.get(path.size() - 1).cell();
        if (!p.equals(bank) && (bank == null || !Body.of(g).set.containsKey(a.under()))) { bank = p; two = easy >= bare.size() + bare.stream().filter(n -> w.deadly(n.under())).count() + (!last && step(path.size() - 2).c.set ? 2 * end.atY(goal.getY()).distManhattan(goal) : 0); } // (as far as he knows it: all of it two wide, or none)
        if (!two || easy <= bare.size()) return false;
        Mob foe = foe(g);
        Direction on = Direction.getNearest(b.x - a.x, 0, b.z - a.z), side = on.getClockWise(); if (foe != null && foe.position().subtract(g.position()).dot(Vec3.atLowerCornerOf(side.getNormal())) > 0) side = side.getOpposite();
        for (Direction to : new Direction[] {side, side.getOpposite()}) { // (at the bank's corner there's nothing out there to click against, and he went without a second row all the way)
            BlockPos q = p.relative(to); if (!g.level().getBlockState(q).canBeReplaced() || !g.level().getBlockState(p.relative(to.getOpposite())).canBeReplaced() || beside.contains(q.asLong()) || Place.in(g, q) != null) continue;
            BlockHitResult h = Place.click(g, g.getEyePosition(), q, g.getInventory().getItem(slot), x -> true); if (h == null) continue;
            beside.add(q.asLong()); Place.set(g, k, h, slot, r -> { if (r > 0) Body.of(g).set.put(q, g.level().getBlockState(q).getBlock()); }); return true;
        }
        return false;
    }
    private final LongOpenHashSet beside = new LongOpenHashSet(); private boolean over, spent, breaks;
    private static Mob foe(ClaudeEntity g) { return Perception.known(g, Mob.class, m -> m instanceof Enemy).stream().findFirst().orElse(null); }
    /** The world didn't take what his hands did, though the game's own rules let them: said once, and after two on end his feet go alone. */
    private void kept(ClaudeEntity g, String how) { kept++; if (!warned) Body.tell(g, how + ": something here keeps its blocks as they are.", true); warned = true; }
    private int kept; private boolean warned;
    private void out(Way.Step a, Way.Step b, String why) { bad.add(Way.key(a, b)); anew("no step from " + Job.xyz(a.cell()) + " to " + Job.xyz(b.cell()) + ": " + why); }
    void anew(String why) { path = null; next = null; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] he looks for his way anew at {}: {} (Walk.anew)", me.position(), why); }

    /** Ahead below zero: that far ahead till a leap comes down, and then against the way he slides. (12-26 17:46: over a gap onto the top of a bamboo, a fifth of a block wide. At a run nothing held him there, so he braked in the air, right on course till then, and fell nine deep 0.03 short of it.)
     *  Or till he's on a ladder, a vine: there he holds on (climb).
     *  Those keys on paper till he stands again: how far along that gets him, a tick lost counted as the blocks it's worth, and how far off it he comes down from a leap. No good at all: off the way and down, into lava or a fire's corner, or a fall that hurts more than his way has reckoned with. */
    private double attempt(ClaudeEntity g, double ahead, int how, boolean sprint) {
        Ghost z = new Ghost(g); z.near = bodies; z.face = held; if (low) z.crouch(); z.slow = g.isUsingItem() ? g.getUseItemRemainingTicks() : 0; double safe = g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); int n = 0, down = 0; Along a = along(z.at); double corner = 0, trod = 0; int from = Math.max(0, a.step - 1); Way.Step grip = null;
        for (; n < 40 || !z.ground && !z.water && !z.climbs && n < 120; n++) { // (a fall to its end)
            Way.Step on = step(a.step), then = step(a.step + 1); if (ahead < 0 && z.landed > 0) { ahead = BRAKE; sprint = false; } if (hangs(on, then)) grip = then; if (then.c.kind == Way.Kind.STAND && !then.c.wet) safe = Math.max(safe, on.c.floor - then.c.floor + 0.1); /* (into water it is the water or nothing) */ Vec3 to = ahead == BRAKE && z.v.horizontalDistance() > 0.03 ? z.v.scale(-1) : grip != null ? onto(grip, z.at, z.v, z.ground) : deep(on, then) || (ahead == OFF || ahead == SLOW && !z.ground) && then.c.floor < on.c.floor - 1 ? onto(then, z.at, z.v, z.ground) : spot(a.on + Math.abs(ahead)).subtract(z.at); Vec3 dir = to.horizontalDistanceSqr() < 0.0025 ? null : held != null ? Keys.eighth(to, held) : new Vec3(to.x, 0, to.z).normalize();
            if (!z.ground && deep(on, then)) down++; // (the fall itself is no time lost: he wants down)
            boolean jump = z.ground && (how == NOW && n == 0 || how != NEVER && must(z, a, dir, sprint)) || grip != null && z.climbs && z.at.y < grip.c.floor + 0.3 /* (there he holds on, as in climb) */; if (n == 0) { way = dir; press = jump; }
            if (n > 0 && g.onGround() && (!jump || z.landed > 0) && !deep(on, then) && sees.deadly(BlockPos.containing(z.at).below()) && z.hair()) return -1e9; // (over what would kill him no pace carries him: past a block of his with 0.05 to spare, 12-24 06:06; across the corner of a hole he had dug, 14:01, on paper just enough and a tick later not)
            z.tick(dir, jump, sprint); a = along(z.at); if (ahead < 0 && z.climbs) break; if (z.landed > 0) corner = Math.max(corner, a.off); if (z.landed > 0.5 && minds()) { BlockPos pos = BlockPos.containing(z.at.x, z.at.y - 0.2, z.at.z); int by = a.step + (step(a.step + 1).cell().equals(pos) ? 1 : 0); double at = Way.treads(g.level().getBlockState(pos), z.landed); if (at > trod) trod = Math.max(trod, at - java.util.stream.IntStream.range(from, by).mapToDouble(m -> sees.treads(step(m), step(m + 1))).max().orElse(0)) /* (what his way has reckoned with) */; } // (on a block's last 0.02 he came down and back to its middle, on paper; in the world he slid off, 30 over lava)
            if (path.get(path.size() - 1).c.out && g.level().getBlockState(BlockPos.containing(z.at)).getBlock() instanceof net.minecraft.world.level.block.Portal) break; // (it has him: what's under it he never gets to)
            if (z.at.y < a.low - 0.7 && !z.water || z.landed > safe && !z.water || Reflex.burns(g.level(), g.getBoundingBox().move(z.at.subtract(g.position()))) && !Reflex.burns(g.level(), g.getBoundingBox())) return -1e9;
            if (grip != null && z.climbs && z.v.horizontalDistance() < 0.05) break;
            if (n >= 17 && (z.ground || z.water || z.climbs && z.v.horizontalDistance() < 0.05)) break;
        }
        return a.on + (grip != null && z.climbs ? 1 : 0) /* (in it, and he stays in it. Leapt at with an eye to the step after he slid out of its far side, and right under it a jump was worth no more to him than to stand, 12-27 15:50) */ - 0.28 * Math.max(0, n - down - 17) - 4 * Math.max(0, Math.max(corner, a.off) - 0.5) - 0.28 * Way.FIELD * trod /* (jumping along over his field) */ - (how == NOW && a.step >= stop - 1 ? 0.1 : 0); // (where he's to stop, a leap that's no better than his feet is none: on ice it came out even, and he was up in the air over it)
    }
    /** A tick later and he's off the edge he has to leap from, or against what he has to jump up. */
    private boolean must(Ghost z, Along a, Vec3 dir, boolean sprint) {
        Vec3 p = step(a.step).at(), q = step(a.step + 1).at(); boolean gap = Math.hypot(q.x - p.x, q.z - p.z) > 1.5; if (!gap && q.y - p.y <= 0.6) return false;
        Ghost t = new Ghost(z); t.tick(dir, false, sprint); return gap ? !t.ground : t.bumped || hangs(step(a.step), step(a.step + 1)) && net.minecraft.util.Mth.floor(t.at.x) == step(a.step + 1).x && net.minecraft.util.Mth.floor(t.at.z) == step(a.step + 1).z;
    }
    /** A vine, a ladder that begins over his head: up into it he has to jump, with nothing there to bump against. */
    private static boolean hangs(Way.Step a, Way.Step b) { return b.c.kind == Way.Kind.CLIMB && a.c.kind == Way.Kind.STAND && b.c.floor > a.c.floor + 0.6 && Math.hypot(b.x - a.x, b.z - a.z) < 1.5 /* (over a gap it is a leap) */; }
    /** Too slow for that leap from here: as far back as there's ground to run up on, two blocks at most. Once for each leap. */
    private boolean runUp(ClaudeEntity g, Way.Step a, Way.Step b) {
        double far = Math.hypot(b.x - a.x, b.z - a.z); if (far <= 1.5 || !ran.add(Way.key(a, b))) return false;
        int dx = Integer.signum(b.x - a.x), dz = Integer.signum(b.z - a.z), n = Way.behind(g, a, dx, dz); if (n > 0) back = a.at().subtract(dx * n, 0, dz * n);
        return n > 0;
    }
    /** His mind hears it at once, one time each walk: he may push there for long. */
    private boolean named; private Vec3 back; private final LongOpenHashSet ran = new LongOpenHashSet();

    private boolean stuck(ClaudeEntity g, Along at, int ticks) {
        double on = at.on - at.off; /* (coming up to where it begins counts too: against a current he does 0.02 a tick, and gave up half a block before it) */ if (at.step > bestStep || on > best + 0.3 || Body.of(g).reflex.holds() || g.isUsingItem() || g.fallDistance > 3 /* (16 down his way took two seconds, and "held" was in mid-air) */) { bestStep = at.step; best = on; bestAt = g.tickCount; }
        return g.tickCount - bestAt > ticks;
    }
    /** A second on the ground and no nearer: something the way didn't count on. That step is out for this walk. */
    private void held(ClaudeEntity g, Way.Step a, Way.Step b) {
        Entity by = null; String what = "something"; this.by = ""; for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(0.6).expandTowards(b.at().subtract(a.at()).multiply(2, 0, 2)), Entity::isPushable)) if (by == null || e.distanceToSqr(g) < by.distanceToSqr(g)) by = e;
        if (by != null) { String who = by.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); what = "a " + who; this.by = ". A " + who + " stood in the way at " + Job.xyz(b.cell()); if (!named) { named = true; Body.tell(g, "A " + who + " stands at " + Job.xyz(b.cell()) + ", " + (b.cell().equals(goal) ? "right where you want to stand" : "in your way, and you look for one past it") + ".", true); } } // (only once it does hold him: on his way he read that a cat stood on his spot, and gave up; as he came it stepped aside)
        else for (var v : g.level().getBlockCollisions(g, g.getBoundingBox().move(b.at().subtract(g.position()).normalize().scale(0.1)).deflate(0.01))) { BlockPos p = BlockPos.containing(v.bounds().getCenter()); what = "the " + Way.name(g.level().getBlockState(p)) + " at " + Job.xyz(p); this.by = ". T" + what.substring(1) + " stopped you on the way to " + Job.xyz(b.cell()); }
        Body.why(g, what + " holds you up on your way to " + Job.xyz(goal) + ", and you look for another", "held at {} on the way from {} to {}{} (Walk.held)", g.position(), Job.xyz(a.cell()), Job.xyz(b.cell()), this.by);
        out(a, b, "held"); bestAt = g.tickCount;
    }

    /** Room for him over that step, as high as he is now. (Against the rock over a ledge he climbed the vine again, up and down, till he was out of its foot) */
    private static boolean room(ClaudeEntity g, Way.Step b) { return g.level().noCollision(g, g.getDimensions(g.getPose()).makeBoundingBox(b.at().x, g.getY(), b.at().z)); }
    /** Off now, and he's in the next vine before he falls. (Where that one begins his own may end: over its top he has four ticks, and from a stand he was two tenths short.) */
    private static boolean over(ClaudeEntity g, Way.Step b) { Ghost z = new Ghost(g); boolean in = false; for (int n = 0; n < 13; n++) { z.tick(b.at().subtract(z.at).multiply(1, 0, 1).normalize(), z.climbs /* (out between the two he doesn't hold the key) */, false); boolean was = in; in = z.climbs && b.cell().equals(BlockPos.containing(z.at)); if (was && in) return true; /* (in it for a tick only, he sank back out under its end) */ } return false; }
    private void climb(ClaudeEntity g, Keys k, Way.Step a, Way.Step b) {
        boolean side = a.x != b.x || a.z != b.z, tight = side && !g.level().noCollision(g, g.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(b.at().add(0, 0.7, 0))), up = b.c.floor + (side && !tight && a.c.floor <= b.c.floor ? 0.5 : 0) /* (across it or off it half a block high: he sinks as he goes, and beside it there may be nothing. Onto it from above he only sinks) */ > (side ? g.getY() : a.c.floor); k.jump = up;
        if (tight && !up) k.sneak = g.getY() <= b.c.floor + 0.4; // (no room for that: crouched he fits, and doesn't sink)
        boolean stays = !side || !up && !room(g, b) || g.getY() < b.c.floor - 0.05 && !(b.c.kind == Way.Kind.CLIMB && over(g, b)); Vec3 to = !stays ? b.at() : !side || !up && !room(g, b) ? a.at() : a.at().lerp(b.at(), 0.3) /* (up to it first, close by the edge: out of the vine any sooner, he falls) */, d = to.subtract(g.position()).subtract(stays ? g.getDeltaMovement().scale(10) : Vec3.ZERO) /* (less what he still glides: four tenths to each side he swung round that spot, and out over 13 blocks of air) */; if (d.horizontalDistance() > (side ? 0.05 : 0.15)) k.walk = new Vec3(d.x, 0, d.z); k.coast = !up; // (down it he lets go)
        if (!up && !last && b.c.kind == Way.Kind.CLIMB && b == step(path.size()) && g.getY() < b.c.floor + 0.5) k.sneak = true; // (that's as far as he knows his way, the rest is still looked for: he holds on. He slid on down, out of the vine's end, and fell 25)
    }

    // ------------------------------------------------------------------ in water

    /** At a sprint-swim, his eyes just over the top where there's air; out of it with a jump against the bank. */
    private void swim(ClaudeEntity g, Keys k) {
        Along at = along(g.position()); Vec3 mid = step(at.step + 1).at().subtract(g.position()); if (at.step + 2 < path.size() && at.step + 1 < stop && Math.max(Math.abs(mid.x), Math.abs(mid.z)) < 0.19 && Math.abs(mid.y) < 0.6 && cuts(g, at.step, spot(at.on + 2))) at = new Along(at.step + 1, at.on, at.off, at.low); /* (all of him is in that cell: from here it goes round the corner, or up) */
        Way.Step a = step(at.step), b = step(at.step + 1); boolean out = b.c.kind != Way.Kind.SWIM;
        Vec3 to = out && g.level().getFluidState(b.cell()).isEmpty() && !cuts(g, at.step, b.at()) /* (as it is now: the water he let out of a shaft came after his look, and he hung before that middle) */ ? b.at() : ahead(g, at) /* (never to the middle of a wet cell and no further: there he let go, and the current held him in front of it) */, d = to.subtract(g.position());
        if (!g.level().noCollision(g, g.getBoundingBox().expandTowards(Math.clamp(d.x, -0.3, 0.3), 0.6, Math.clamp(d.z, -0.3, 0.3)))) for (int n = at.step; n < at.step + 3; n++) if (step(n).y > g.getY() && step(n + 1).y > step(n).y && !cuts(g, at.step, step(n).at())) { d = (to = step(n).at()).subtract(g.position()); break; } // (something's over him there: under where he goes up through it first. Beside the hole he hung under the ice, 6 s, down to 2 s of breath, 12-24 12:14:07)
        k.walk = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z); boolean digs = stop == at.step + 1; if ((a.c.kind != Way.Kind.SWIM || digs) && work(g, k, at.step)) return; if (stuck(g, at, 40)) { held(g, a, b); return; }
        if (ok != null && last && at.step + 2 >= path.size() && b.c.kind == Way.Kind.SWIM && b.at().distanceTo(g.position()) < 1.2) { hold(g, k, b.at()); return; } // (what he sees from that spot he sees from there, not a head higher)
        if (digs && k.work != null && !(a.c.wet && Way.inWay(g, a, b).isEmpty())) { boolean on = !g.level().getBlockState(a.under()).getCollisionShape(g.level(), a.under()).isEmpty(); d = a.at().subtract(g.position()); boolean up = on && g.isSwimming() && !g.onGround(); /* (no key held ends the swim: lying, each look up at the block took him off the ground again) */ k.walk = up || d.horizontalDistance() < 0.2 ? Vec3.ZERO : new Vec3(d.x, 0, d.z); k.jump = d.y + 0.5 > (on ? 0.6 : 0); k.sneak = on && !g.onGround() && !up; return; } // (he stays there till it's out of his way, his feet on the ground if there's any: off it each block takes five times as long. In a cave's water he hopped at the bank he dug on, 90 s and not one block done)
        if (out) { int water = g.level().getFluidState(g.blockPosition()).getAmount(); k.jump = b.c.floor > g.getY() - 0.1 && (g.onGround() || water == 0 || water > 3) /* (so shallow he jumps off the ground, and with the key held he floated over it, 2 s before each bank) */; k.sprint = true; if (k.walk != Vec3.ZERO) k.look = g.getEyePosition().add(k.walk.normalize().scale(4)); return; }
        BlockPos in = g.blockPosition(); boolean air = k.top = g.level().getBlockState(b.cell().above()).isAir() && b.c.floor >= in.getY();
        double dy = (k.walk == Vec3.ZERO ? Math.min(b.c.floor, to.y) : b.c.floor) /* (straight down: on past the next step, or he hangs over it) */ + (air ? 0.65 : !Keys.fit(g) ? 0.1 /* (upright: 1.8 of two) */ : 0.2 /* (he's 0.6 high lying flat: the middle of a gap one block high. At 0.4 its top edge held him, for two minutes under an iceberg) */) - g.getY() - 3.2 * g.getDeltaMovement().y; // (0.75 of his rise or fall is left each tick: that's how far it still takes him)
        if (g.isSwimming() || g.isUnderWater()) { dive(g, k, dy);
        } else if (g.level().getFluidState(in.below()).is(net.minecraft.tags.FluidTags.WATER) && Keys.canSprint(g) && g.level().noCollision(g, g.getBoundingBox().inflate(0.09, 0, 0.09).move(0, -0.5, 0)) /* (off the rim with all of him first: crouched he makes a third of the way, and the current had him back on it) */ || !air) { k.sneak = !g.onGround() /* (on the ground there is no lower: crouched in water to his waist he made a third of his way, and the current had him back each time) */; k.sprint = true; } // (his eyes under, and the sprint is a swim)
        else k.jump = dy > 0;
    }

    /** Two on along his way, or as far as he gets straight to: past a corner he pushed against the rock beside it, off the ground, each stone 37 s and not 8. */
    private Vec3 ahead(ClaudeEntity g, Along at) { for (Vec3 to : List.of(spot(at.on + 2), spot(at.on + 1.5), spot(at.on + 1), step(at.step + 1).at())) if (!cuts(g, at.step, to)) return to; return spot(at.on + 2); }
    /** Some of him comes on the way there to where his way doesn't go, and it's shut at the height he's at. */
    private boolean cuts(ClaudeEntity g, int n, Vec3 to) {
        AABB me = g.getBoundingBox().deflate(0.001); Vec3 d = to.subtract(g.position()); int all = Math.max(1, (int) Math.ceil(d.horizontalDistance() / 0.04));
        for (int t = 1; t <= all; t++) for (int c = 0; c < 4; c++) {
            double x = (c & 1) == 0 ? me.minX : me.maxX, z = (c & 2) == 0 ? me.minZ : me.maxZ; x += d.x * t / all; z += d.z * t / all; int bx = (int) Math.floor(x), bz = (int) Math.floor(z); boolean on = false; for (int s = n; s < n + 4 && !on; s++) on = step(s).x == bx && step(s).z == bz && (s < n + 2 || step(s).y < g.getY() + 0.1 /* (else it's the wall under a step he isn't up on yet) */);
            if (!on && !g.level().noCollision(g, new AABB(x, me.minY, z, x, me.maxY, z).inflate(0.001, 0, 0.001))) return true; }
        return false;
    }
    /** In the water upright and still at that spot, against a current too, as a player does with jump and sneak: his work goes on from there. */
    static void hold(ClaudeEntity g, Keys k, Vec3 at) { Vec3 v = g.getDeltaMovement(), d = at.subtract(g.position()).subtract(g.onGround() ? v.multiply(4, 0, 4) /* (what pulls him down moves him nowhere there: in a portal no block deep he took it for sinking, and hopped on it for 40 s) */ : v.scale(4)); k.rest = true; k.walk = d.horizontalDistance() < 0.06 ? Vec3.ZERO : d.multiply(1, 0, 1); k.jump = d.y > 0.05; k.sneak = d.y < -0.3; k.sprint = false; }
    /** Under water he goes where he looks: that much higher or lower, and where he walks to. */
    static void dive(ClaudeEntity g, Keys k, double dy) {
        if (!Keys.fit(g)) { k.jump = dy > 0.05; k.sneak = dy < -0.3; return; } // (no sprint, no lying flat: where he looks takes him nowhere)
        k.sprint = true; k.look = g.getEyePosition().add(k.walk.normalize().scale(3).add(0, Math.max(-3, Math.min(3, dy * 4)), 0)); k.jump = dy > 0.1; k.sneak = k.walk == Vec3.ZERO && dy < -0.1; if (k.jump && k.walk == Vec3.ZERO) k.walk = Vec3.directionFromRotation(0, g.getYRot()); // (no swim without W: the jump key alone is half as fast, and nothing against bubbles that pull down)
    }

    // ------------------------------------------------------------------ doors

    private void doors(ClaudeEntity g, Keys k) {
        if (path == null) return; // (lost it this tick)
        for (int n = i; n < path.size() && n < i + 3; n++) {
            BlockPos q = path.get(n).cell(); BlockState door = g.level().getBlockState(q); if (!path.get(n).c.door || !Way.closed(door)) continue;
            BlockPos on = Way.opens(door) ? q : new Way(g).key(q, g.getEyePosition()); BlockHitResult aim = on == null ? null : Use.sight(g, on); if (aim == null) return;
            k.look = aim.getLocation(); k.exact = true; k.jump = false; k.on = on;
            k.work = () -> { if (g.pick(g.blockInteractionRange(), 1, false) instanceof BlockHitResult h && h.getBlockPos().equals(on) && Client.of(g).asks(1, InteractionHand.MAIN_HAND) && Keys.click(g, InteractionHand.MAIN_HAND, h).consumesAction()) g.swing(InteractionHand.MAIN_HAND); }; return;
        }
    }
}
