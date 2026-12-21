package com.claudemod.entity.nav;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.CaveMap;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.FortressScout;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.TempLedger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import static com.claudemod.entity.life.Weights.w;

/**
 * Out of the ground, from wherever he stands in it: his own trail, a shaft straight up, a tunnel to where he's going, each priced in
 * seconds whole, the way over the land and down to the other end with it. World 21 12-15: 170 from his portal in a cave at night,
 * Route priced a way from his mine's row and one from the grass over the portal, none from where he stood: "no legs", and his walker
 * went at it ten blocks at a time through the mobs, with his own staircase to his base 15 off and his own trail down to the portal.
 */
public final class WaysOut {
    private WaysOut() {}

    // ---- his trail, read as ways ----
    /** The way over the cells of his trail from one that is {@code start} to one that is {@code end}, as he can walk it (a drop only down), the fewest cells; null: none. Never by lava that runs there now. */
    static int overSeen; // (how many of his trail's cells the last search over it reached before it found no way: said with the way it could not offer)
    static List<BlockPos> over(ClaudeEntity g, ServerLevel level, List<BlockPos> trail, Predicate<BlockPos> start, Predicate<BlockPos> end) {
        List<BlockPos> w = Route.overTrail(g, level, trail, start, end, n -> loaded(level, n) && Route.nearLava(level, n)); overSeen = Route.overSeen; return w; // (the one reading of his trail, the walker's way out's too: stage 2835)
    }
    private static boolean loaded(ServerLevel level, BlockPos p) { return level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) != null; }
    /** The land at that column: its own top, or the lowest beside it where his own shaft or the sand come down has opened this one ("out at 371, 57, -250" at the foot of a hole 6 deep, rehearsed 12-15 14:34:52; stage 2424; a hole of his down from the grass, its foot is no open land: stage 2432). */
    public static int land(ServerLevel level, BlockPos me) { var type = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; int low = Integer.MAX_VALUE; for (Direction d : Direction.Plane.HORIZONTAL) low = Math.min(low, level.getHeight(type, me.getX() + d.getStepX(), me.getZ() + d.getStepZ())); return Math.max(low, level.getHeight(type, me.getX(), me.getZ())); }
    private static boolean open(ServerLevel level, BlockPos p) { return loaded(level, p) ? p.getY() >= land(level, p) - 1 : p.getY() >= level.getSeaLevel(); } // (not loaded: the land he remembers is at sea level or over it)
    /** Seconds over a way of his: a cell at his pace on broken ground, a long drop and its landing. */
    public static double wayS(List<BlockPos> way) { return wayS(null, way); }
    /** A way over his trail in seconds, as Route.overTrail prices it: its cells, its long drops, the blocks put back to climb where it can't be walked up. */
    public static double wayS(net.minecraft.world.level.Level lv, List<BlockPos> way) { double s = 0; for (int i = 1; i < way.size(); i++) s += (way.get(i - 1).getY() - way.get(i).getY() > 3 ? w("ways.drop_s", 3) : Math.sqrt(way.get(i - 1).distSqr(way.get(i))) * w("ways.trail_cell_s", 0.25)) + Route.climbPuts(lv, way.get(i - 1), way.get(i)) * w("ways.pillar_s", 0.5); return s; }
    /** The blocks that way puts back to climb (Route.climbPuts). */
    public static int wayPuts(net.minecraft.world.level.Level lv, List<BlockPos> way) { int n = 0; for (int i = 1; i < way.size(); i++) n += Route.climbPuts(lv, way.get(i - 1), way.get(i)); return n; }
    /** His own way down to that spot under the ground, from a cell of it under the open sky; null: he knows none. */
    public static List<BlockPos> downTo(ClaudeEntity g, ServerLevel level, BlockPos to) {
        List<BlockPos> t = Route.trailIn(g, level.dimension().location().toString()); BlockPos by = nearest(t, to, w("ways.trail_near", 4)); if (by == null) return null;
        return over(g, level, t, p -> open(level, p), p -> p.equals(by));
    }
    private static BlockPos nearest(List<BlockPos> t, BlockPos at, double within) { BlockPos b = null; double d = within * within; for (BlockPos p : t) if (p.distSqr(at) <= d) { d = p.distSqr(at); b = p; } return b; }
    /** Legs of a way: every 5 cells, and both sides of each drop. */
    static void legs(List<BlockPos> way, List<BlockPos> legs, List<Double> slack) {
        for (int i = 0; i < way.size(); i++) { boolean lip = i + 1 < way.size() && way.get(i).getY() - way.get(i + 1).getY() > 3, landed = i > 0 && way.get(i - 1).getY() - way.get(i).getY() > 3;
            if (i % 5 == 4 || lip || landed || i == way.size() - 1) { legs.add(way.get(i)); slack.add(lip || i == way.size() - 1 ? 0.6 : 1.2); } }
    }

    /** From a spot under the open sky (or the top of a shaft) on to that one: over the land, the night's price with it, and down his own way where he has one, else dug down from the ground over it: {the price, 1 with a way of his down, the time alone}. */
    static double[] fromTop(ClaudeEntity g, ServerLevel level, BlockPos top, BlockPos to) {
        double sprint = Decide.sprint(); if (!Route.under(g, level, to) && to.getY() > level.getSeaLevel() - 8) { double land = Math.sqrt(top.distSqr(to)) / sprint; return new double[] {land + com.claudemod.director.ClaudeLife.nightOutS(g, level, top, land), 0, land}; }
        List<BlockPos> down = downTo(g, level, to); BlockPos mouth = down == null ? to.atY(landY(g, level, to)) : down.get(0);
        double land = Math.hypot(mouth.getX() - top.getX(), mouth.getZ() - top.getZ()) / sprint, dig = digDownS(g, level, to);
        double[] pr = downPrices(g, level, down, dig); boolean own = down != null && pr[0] < pr[1]; double under = own ? wayS(level, down) : dig; return new double[] {land + com.claudemod.director.ClaudeLife.nightOutS(g, level, top, land) + (own ? pr[0] : pr[1]), own ? 1 : 0, land + under};
    }
    /** Seconds of rock over him on the way to that spot: from where he stands when he's under there with it, else from the land over it. 0: it's up in the open. */
    public static double underS(ClaudeEntity g, ServerLevel level, BlockPos to) {
        if (to.getY() >= landY(g, level, to) - 8) return 0; List<BlockPos> down = downTo(g, level, to); double s = Math.min(digDownS(g, level, to), down == null ? Double.POSITIVE_INFINITY : wayS(level, down));
        return Route.under(g, level, g.blockPosition()) ? Math.min(s, tunnel(g, g.blockPosition(), to)[3]) : s;
    }
    /** The cells of the way down to that spot underS takes (its quickest: a shaft down from the land over it, his own way down, a tunnel from under here): a dark way's hits go by its cells, not by the time its digging takes. */
    static double underCells(ClaudeEntity g, ServerLevel level, BlockPos to) {
        int land = landY(g, level, to); if (to.getY() >= land - 8) return 0; List<BlockPos> down = downTo(g, level, to);
        double sd = digDownS(g, level, to), sw = down == null ? Double.POSITIVE_INFINITY : wayS(level, down), best = Math.min(sd, sw), cells = sd <= sw ? land - to.getY() : sw / w("ways.trail_cell_s", 0.25);
        if (Route.under(g, level, g.blockPosition()) && tunnel(g, g.blockPosition(), to)[3] < best) { BlockPos me = g.blockPosition(); cells = Math.max(Math.abs(to.getY() - me.getY()), Math.abs(to.getX() - me.getX()) + Math.abs(to.getZ() - me.getZ())); }
        return cells;
    }
    /** Seconds up on the land from under the ground where he is, his trail up or a shaft, and down here again; 0: no way up he knows of. */
    public static double upAndBackS(ClaudeEntity g, ServerLevel level) {
        BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); List<BlockPos> t = Route.trailIn(g, level.dimension().location().toString()); BlockPos at = nearest(t, me, w("ways.trail_join", 6));
        List<BlockPos> up = at == null ? null : over(g, level, t, p -> p.equals(at), p -> open(level, p)); Shaft sh = shaft(g, level); double s = up == null ? Double.POSITIVE_INFINITY : wayS(level, up) + fromTop(g, level, up.get(up.size() - 1), me)[2];
        if (sh != null) s = Math.min(s, sh.time() + fromTop(g, level, sh.foot().atY(sh.top()), me)[2]); return Double.isInfinite(s) ? 0 : s;
    }
    public static double fromTopS(ClaudeEntity g, ServerLevel level, BlockPos top, BlockPos to) { return fromTop(g, level, top, to)[0]; }
    /** The land's height over it, or the sea's where it isn't loaded. */
    private static int landY(ClaudeEntity g, ServerLevel level, BlockPos p) { int y = Route.landY(g, level, p); return y == Integer.MIN_VALUE ? level.getSeaLevel() : y + 1; }
    /** Cut steps down to it from the ground over it: three blocks dug for each block down (the step's two and its headroom: a 1x2 stair can't be walked down on two), what he can't see with it. */
    static double digDownS(ClaudeEntity g, ServerLevel level, BlockPos to) { double s = 0; int n = 0; for (int y = to.getY(), land = landY(g, level, to); y < land; y++) { s += 3 * rockS(g, y) + w("ways.trail_cell_s", 0.25) + w("ways.unseen_s", 0.2); n += 3; } return s + wearS(g, n); }
    /**
     * HP he can expect to lose in the caves over those seconds, as seconds: the dark's own, and those he knows of, passed with their hits or fought
     * (fight.flee's price: one after another, with his sword and shield), the cheaper. Five of them on him for all 13 s of it, none ever falling,
     * read ~2646 s with a diamond sword in hand; stage 2452.
     */
    public static double caveS(ClaudeEntity g, ServerLevel level, double s) { return caveS(g, level, s, true); }
    /** {@code fight} false: up a shaft's pole or past its bare side there's no fighting them, only their hits. Priced as the fight with the one skeleton he knew of, the way up through the cave over his lid read "~153 s" against hold's 300: the lid opened, shot off the pole (stage 2439 in a batch, 12-15 23:53:15; stage 2459). */
    private static double caveS(ClaudeEntity g, ServerLevel level, double s, boolean fight) { return caveS(g, level, s, fight, null); }
    /** cells: the way's own; the ones he knows are counted on it only within ways.cave_mob_near of one of them (five in the cave 12 behind him read as on him the whole 27 s of his trail on, "his own way there ~3938 s" against a shaft's 198: rehearsal s1-2248 07:51:06, stage 2728). */
    private static double caveS(ClaudeEntity g, ServerLevel level, double s, boolean fight, List<BlockPos> cells) { return caveS(g, level, s, fight, cells, false); }
    /** trailS: s is his own way's priced seconds (wayS, 0.25 s a cell), read at the rate his portal walks measured (Decide.caveHitRate, 12-19); else the shaft's, the bore's, a crossing's own seconds, at ways.cave_hits_per_s till each is measured. */
    private static double caveS(ClaudeEntity g, ServerLevel level, double s, boolean fight, List<BlockPos> cells, boolean trailS) {
        double per = Decide.throughArmor(g, Decide.hitHp()), span = Math.min(60, s), cave = trailS ? Decide.caveHitRate(g) : w("ways.cave_hits_per_s", 0.05), dark = Decide.hpS(g, 0, per * cave * span, per); /* (a dark cave's own spawns at a steady rate: it was the open night's, a midnight stretch, and that is his night-sky record now, NightSky.rate) */ List<net.minecraft.world.entity.Mob> them = new ArrayList<>(Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive()));
        if (cells != null && !cells.isEmpty()) { double near = w("ways.cave_mob_near", 8); them.removeIf(m -> { for (int i = 0; i < cells.size(); i += 4) if (cells.get(i).distToCenterSqr(m.position()) <= near * near) return false; return cells.get(cells.size() - 1).distToCenterSqr(m.position()) > near * near; }); }
        if (them.isEmpty()) return dark; double pass = Decide.hpS(g, 0, per * (w("danger.hits_per_s_per_hostile", 0.15) * them.size() + cave) * span, per);
        return fight ? Math.min(pass, dark + g.fightAloneS(them)) : pass;
    }

    /**
     * The whole way to a spot far off from under the ground, away from his mine, each way out priced to its end: his own way there, his
     * trail up and over the land, a shaft up and over the land, a tunnel straight there. Null: on as his walker goes (the tunnel's line,
     * the caves on it taken as they come), or no way of these.
     */
    public static List<Task> plan(ClaudeEntity g, ServerLevel level, BlockPos to, double within) {
        Ways ws = ways(g, level, to); Decide.Option pick = Decide.choose(g, "ways.out", "to " + to.toShortString() + ", " + (int) Math.sqrt(g.blockPosition().distSqr(to)) + " off, health " + (int) g.getHealth() + ", food " + g.getFoodData().getFoodLevel(), true, ws.opts());
        if (pick == null) return null;
        if (pick.name().startsWith("on down")) return null; // (his walker's own: the step cutter, on down from where he stands)
        if (pick.name().startsWith("on toward")) { if (!canGoUnder(g, level, to)) return null; // (his walker's way: no ground here to go down into)
            int n = Math.min(16, Math.abs(to.getX() - g.getBlockX()) + Math.abs(to.getZ() - g.getBlockZ())); BlockPos me16 = g.blockPosition(); int ddx = to.getX() - me16.getX(), ddz = to.getZ() - me16.getZ(); boolean xm = Math.abs(ddx) >= Math.abs(ddz); int la = Math.min(n, Math.abs(xm ? ddx : ddz)), lb = n - la;
            double[] line16 = tunnel(g, me16, new BlockPos(me16.getX() + Integer.signum(ddx) * (xm ? la : lb), me16.getY() + Integer.signum(to.getY() - me16.getY()) * Math.min(n, Math.abs(to.getY() - me16.getY())), me16.getZ() + Integer.signum(ddz) * (xm ? lb : la))); // (the next 16 of the line as the bore lays it: the cave cells he knows by it, walled or crossed)
            double cell = 3 * rockS(g, g.getBlockY()) + w("ways.trail_cell_s", 0.25), caves = n * w("ways.cave_cell_s", 0.8); // (a walk through what's open, its digs between: 44 cells in 36 s, stage 2450's on 0e987a76)
            var how = Decide.choose(g, "ways.through", "the next " + n + " of it, health " + (int) g.getHealth() + ", food " + g.getFoodData().getFoodLevel() + ", " + Decide.hostilesKnown(g) + " hostile(s) he knows of", true, List.of(
                Decide.Option.of("dug under the floor", (n + 3) * cell + line16[6], line16[5] > 0 ? "crosses " + (int) line16[4] + " cell(s) of open cave he knows: the cave's mobs on it" : line16[4] > 0 ? (int) line16[4] + " cave cell(s) by it walled off as he goes" : "shut behind him, nothing at him in there"), Decide.Option.of("the caves as they come", caves + caveS(g, level, caves), "~" + Math.round(caves) + " s among what's in them")));
            if (how == null || !how.name().startsWith("dug")) return null;
            List<Task> dig = boreOn(g, level, to, false); if (dig != null) dig.add(new Task.GoTo(to, within)); return dig; }
        List<BlockPos> legs = new ArrayList<>(); List<Double> slack = new ArrayList<>();
        if (pick.name().startsWith("his own way")) { legs(ws.known(), legs, slack); return Route.finish(g, to, within, legs, slack, false, "his own way there along his trail"); }
        if (pick.name().startsWith("his trail")) { legs(ws.up(), legs, slack); return Route.finish(g, to, within, legs, slack, true, "up his trail to the open, then over the land"); }
        List<Task> out = intoShaft(g, ws.shaft()); out.add(new Task.GoTo(to, within)); return out;
    }
    /**
     * "On toward it through the rock", dug as it's priced: 3 down under the floor he stands on, a block over his head after him (shut: his
     * cover's walls are that), then the next 16 of the line to it. In a tunnel already: the line alone. His walker took the open cave on the
     * same line: 20 -> 12 HP in 26 s among its skeletons, rehearsed 12-15 21:29:30; stage 2450. Null: no ground to go down into here that he
     * knows of as dry rock, or a go begun from this cell in the last minute that came to nothing.
     */
    public static List<Task> boreOn(ClaudeEntity g, ServerLevel level, BlockPos to, boolean shut) {
        BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); int dx = to.getX() - me.getX(), dz = to.getZ() - me.getZ(), n = Math.min(16, Math.abs(dx) + Math.abs(dz) - 2); boolean stairs = steep(me, to); if (n < 4 && !stairs || !level.getFluidState(me).isEmpty()) return null;
        Integer last = g.attempts.counters.get("boreOnT"); if (last != null && g.attempts.counters.getOrDefault("boreOnAt", 0) == me.hashCode() && g.tickCount - last < 20 * 60 && g.tickCount >= last) { ClaudeMod.LOGGER.info("[Claude route] the dug way to {} begun here {} s ago and he's still at {}: his walker's (WaysOut.boreOn)", to.toShortString(), (g.tickCount - last) / 20, me.toShortString()); return null; }
        boolean x = Math.abs(dx) >= Math.abs(dz); Direction d = x ? (dx > 0 ? Direction.EAST : Direction.WEST) : dz > 0 ? Direction.SOUTH : Direction.NORTH, c = d.getClockWise(); List<Task> out = new ArrayList<>(); BlockPos base = me;
        boolean in = !shut && solid(level, me.above(2)); for (BlockPos q : new BlockPos[] {me.relative(d), me.relative(c), me.relative(c.getOpposite())}) in &= solid(level, q) && solid(level, q.above()) && !TempLedger.built(g, q);
        BlockPos[] wb = in || shut ? null : wetBy(g, level, me); BlockPos wet = wb == null ? null : wb[0]; // water he knows by the ground under him (seen, there still or under a plug of his, within 2 of the three cells down): no hole dug straight down there, the way begun from where he stands and off from it (a breach at his level plugged, then "3 down under the floor" beside it onto the lake that ran under him: afloat in his own hole 124 s, World 21's copy 12-16 14:01:21; stage 2519)
        if (wet != null) in = true;
        if (!in) {
            if (!rockUnder(g, level, me)) { ClaudeMod.LOGGER.info("[Claude route] the dug way to {}: {} under him at {} is no rock to go down into (WaysOut.boreOn)", to.toShortString(), level.getBlockState(me.below()).getBlock().getName().getString(), me.toShortString()); return null; }
            base = me.below(3); for (int k = 1; k <= 3; k++) { out.add(new Task.Break(me.below(k).immutable())); if (!shut) out.add(new Task.GoTo(me.below(k).immutable(), 0.3)); } // (into the hole each time: on the edge of it he stayed up, the block went back on top and the bore ran along the cave's floor)
            var lid = shut ? net.minecraft.world.item.ItemStack.EMPTY : g.inventory.find(com.claudemod.entity.life.ClaudeInventory::isBuildingBlock); if (!lid.isEmpty()) { TempLedger.planBuild(g, me.below(), "Highway.skill"); out.add(new Task.Place(me.below().immutable(), lid.getItem())); } // (down there it stays: nobody sees it, and the cave is over it)
        }
        g.attempts.counters.keySet().removeIf(k0 -> k0.startsWith("boreOn:")); g.attempts.counters.put("boreOnStairs", stairs ? 1 : 0);
        if (stairs) { // more under him than off to the side: the line to it is too short to step down along, so the steps go there and back on the one line, 8 at most a leg, a block down each. The bore stops a cell short of its end: each leg's end lies a cell past where its steps do (the L's 5 cells ended 28 over portal #7 and no search of his walker's digs that deep, stage 2495)
            Direction across = x ? (dz >= 0 ? Direction.SOUTH : Direction.NORTH) : dx >= 0 ? Direction.EAST : Direction.WEST, sd = d; // the way they set off: toward it, else across, else away, the first where he knows of no cave and no water or lava by its first cells (none: toward it, and what a dig opens is plugged)
            List<Direction> alts = new ArrayList<>(List.of(d, across, d.getOpposite(), across.getOpposite())); if (wb != null) alts.sort(java.util.Comparator.comparingInt(a -> wb[1].getX() * a.getStepX() + wb[1].getZ() * a.getStepZ())); // (water he knows beside him: the way that leads off from the most of it first)
            for (Direction alt : alts) { boolean clear = true;
                for (int i = 1; i <= 4 && clear; i++) for (int yy = 0; yy <= 2 && clear; yy++) { BlockPos q = base.relative(alt, i).below(i).above(yy); for (BlockPos q1 : new BlockPos[] {q, q.relative(alt.getClockWise()), q.relative(alt.getCounterClockWise())}) if (!unseenRock(g, q1) && !(wet != null && (Route.walked(g, q1) || Route.walked(g, q1.below()))) || wetKnown(g, level, q1)) clear = false; } // (from where he stands: the open cells he came by, feet and head, are his own way in, no cave)
                if (clear) { sd = alt; break; } }
            int H = base.getY() - to.getY(), run = dx * sd.getStepX() + dz * sd.getStepZ(), F = (H + run) / 2, B = H - F, k = (Math.max(F, B) + 7) / 8, s = 0, y = base.getY(), legs = 0;
            for (int i = 0; i < k; i++) for (int dir = 1; dir >= -1; dir -= 2) { int len = dir > 0 ? F / k + (i < F % k ? 1 : 0) : B / k + (i < B % k ? 1 : 0); if (len < 2) continue;
                s += dir * len; y -= len; BlockPos end = new BlockPos(base.getX() + sd.getStepX() * (s + dir), y, base.getZ() + sd.getStepZ() * (s + dir)); out.add(new Task.Bore(end, y)); g.attempts.counters.put("boreOn:" + end.asLong(), base.getY() + (in ? 1 : 0)); legs++; }
            g.attempts.counters.put("boreOnT", g.tickCount); g.attempts.counters.put("boreOnAt", me.hashCode());
            ClaudeMod.LOGGER.info("[Claude route] down to {} through the rock from {}: {}steps cut {} and back along the one line, {} leg(s), {} down in all (WaysOut.boreOn)", to.toShortString(), me.toShortString(), wet != null ? "no hole down by the water he knows at " + wet.toShortString() + ", from where he stands " : in ? "" : "3 down under the floor" + (out.stream().anyMatch(q -> q instanceof Task.Place) ? ", a block over him" : "") + ", ", sd.getName(), legs, base.getY() - y); return out; }
        int ty = in ? to.getY() : Math.min(to.getY(), base.getY()), a = Math.min(n, Math.abs(x ? dx : dz)), b = n - a, sx = Integer.signum(dx), sz = Integer.signum(dz); // (the L as the bore walks it, the longer way first; never back up into the cave he went under)
        BlockPos end = new BlockPos(base.getX() + sx * (x ? a : b), base.getY() + Integer.signum(ty - base.getY()) * Math.min(n, Math.abs(ty - base.getY())), base.getZ() + sz * (x ? b : a));
        out.add(new Task.Bore(end, end.getY())); g.attempts.counters.put("boreOnT", g.tickCount); g.attempts.counters.put("boreOnAt", me.hashCode()); g.attempts.counters.put("boreOn:" + end.asLong(), Math.max(base.getY(), end.getY()) + (in ? 1 : 0));
        ClaudeMod.LOGGER.info("[Claude route] on toward {} through the rock from {}: {}{} of the line dug, to {} (WaysOut.boreOn)", to.toShortString(), me.toShortString(), wet != null ? "no hole down by the water he knows at " + wet.toShortString() + ", from where he stands " : in ? "" : "3 down under the floor" + (out.stream().anyMatch(q -> q instanceof Task.Place) ? ", a block over him" : "") + ", ", n, end.toShortString()); return out;
    }
    /** More under him than off to the side, 6 and more under the 3 he goes down first: steps cut down to it (boreOn), no line along to it. */
    public static boolean steep(BlockPos me, BlockPos to) { int drop = me.getY() - 3 - to.getY(); return drop >= 6 && drop > Math.abs(to.getX() - me.getX()) + Math.abs(to.getZ() - me.getZ()); }
    /** A cell of a line under his floor: no fluid, nothing unbreakable, no block with a store in it; with a floor under each, as WorkGoal.leaveCover's tunnels under his floor are checked. Over a drop the dig down was refused ("a 6-block drop under it"), the line's digs had "no way to it", and the shaft went up from one down in his own cell (stage 2439 in a batch on the change of 2535, 12-16 22:40:34). */
    private static boolean digsThrough(ServerLevel level, BlockPos c) { BlockState s = level.getBlockState(c); return level.getFluidState(c).isEmpty() && !s.is(net.minecraft.world.level.block.Blocks.BEDROCK) && !s.hasBlockEntity(); }
    private static boolean rockUnder(ClaudeEntity g, ServerLevel level, BlockPos me) { return rock(g, level, me.below()) && unseenRock(g, me.below(2)) && unseenRock(g, me.below(3)) && java.util.stream.IntStream.rangeClosed(1, 3).allMatch(k -> com.claudemod.entity.goals.WorkGoal.dropUnder(g, level, me.below(k)) == 0); } // (each of its 3 digs is one under his feet: none his dig refuses for the drop under it, D2D stage 2611)
    /** Shut in here, the dug way on to there is one he can begin: rock under him, and the spot under the ground itself. */
    /** caveS for s seconds stood at one spot: the dark, and the ones he knows within ways.cave_mob_near of it. */
    public static double caveAtS(ClaudeEntity g, ServerLevel level, double s, BlockPos at) { return caveS(g, level, s, true, List.of(at)); }
    public static String optsForTest(ClaudeEntity g, BlockPos to) { return g.level() instanceof ServerLevel level ? ways(g, level, to).opts().stream().map(o -> o.name() + " " + (o.no() == null ? Math.round(o.s()) + " s" : "out")).collect(java.util.stream.Collectors.joining("; ")) : "?"; } // (tests: the ways out and their prices)
    public static boolean canGoUnder(ClaudeEntity g, ServerLevel level, BlockPos to) { return whyNotUnder(g, level, to) == null; }
    /** Why the dug way to it can't begin here, in his words; null: it can. Water he knows by him is no bar: that way begins from where he stands (boreOn). */
    public static String whyNotUnder(ClaudeEntity g, ServerLevel level, BlockPos to) { BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        return level.dimensionType().hasCeiling() ? "no ground to go under in a roofed world" : g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.PickaxeItem) == 0 ? "no pick on him" : !level.getFluidState(me).isEmpty() ? "he's in " + level.getBlockState(me).getBlock().getName().getString() + " at " + me.toShortString()
            : !rockUnder(g, level, me) && wetBy(g, level, me) == null ? level.getBlockState(me.below()).getBlock().getName().getString() + " under him at " + me.toShortString() + " is no rock he knows as dry ground to go down into" : !Route.under(g, level, to) ? "the spot isn't under the ground" : Math.abs(to.getX() - me.getX()) + Math.abs(to.getZ() - me.getZ()) >= 6 || steep(me, to) ? null : "it's under 6 off to the side and not steep under him"; }
    /** Water he has seen within 2 of the three cells under him, there still or under a plug of his: {the nearest, the sum of their offsets from him (x, 0, z)}; null: none. */
    static BlockPos[] wetBy(ClaudeEntity g, ServerLevel level, BlockPos me) { BlockPos wet = null; int wx = 0, wz = 0;
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-2, -3, -2), me.offset(2, 1, 2))) if (Perception.knowsWater(g, q) && (level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER) || TempLedger.built(g, q))) { wx += q.getX() - me.getX(); wz += q.getZ() - me.getZ(); if (wet == null || q.distSqr(me) < wet.distSqr(me)) wet = q.immutable(); }
        return wet == null ? null : new BlockPos[] {wet, new BlockPos(wx, 0, wz)}; }
    /** A way out as Route would pick it, and the time it takes (its price has the wear, the night and the mobs in it too). */
    public record Way(Decide.Option opt, double timeS) {}
    /** The one he'd take: the one estimate of a trip from under the ground (TripPlan's first leg is this one). Null where Route doesn't ask for the ways out (not under cover, a short way, the Nether). */
    public static Way quickest(ClaudeEntity g, BlockPos to) {
        if (!(g.level() instanceof ServerLevel level) || level.dimensionType().hasCeiling() || !Route.under(g, level, g.blockPosition()) || g.blueprint != null && (g.blueprint.isWalk(g.blockPosition()) || g.blueprint.isWalk(g.blockPosition().above())) || Math.hypot(to.getX() - g.getX(), to.getZ() - g.getZ()) <= Route.FAR) return null;
        Ways ws = ways(g, level, to); return ws.opts().stream().filter(o -> o.no() == null).min(java.util.Comparator.comparingDouble(Decide.Option::s)).filter(o -> !o.name().startsWith("on toward") || FortressScout.pickWear(g)[1] > 0 /* (the rock by hand is no way he goes: no estimate from here; stage 1801, 165000 s to a pile) */).map(o -> new Way(o, ws.time().get(o.name()))).orElse(null);
    }
    private record Ways(List<Decide.Option> opts, Map<String, Double> time, List<BlockPos> known, List<BlockPos> up, Shaft shaft) {}
    private static Ways ways(ClaudeEntity g, ServerLevel level, BlockPos to) {
        BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); List<BlockPos> t = Route.trailIn(g, level.dimension().location().toString());
        BlockPos at = nearest(t, me, w("ways.trail_join", 6)), by = nearest(t, to, w("ways.trail_near", 4));
        List<BlockPos> known = at == null || by == null ? null : over(g, level, t, p -> p.equals(at), p -> p.equals(by)); int seenK = overSeen;
        List<BlockPos> up = at == null ? null : over(g, level, t, p -> p.equals(at), p -> open(level, p)); int seenU = overSeen;
        Shaft shaft = shaft(g, level); double[] bore = tunnel(g, me, to); List<Decide.Option> opts = new ArrayList<>(); Map<String, Double> time = new HashMap<>();
        if (known != null) { double s = wayS(level, known); time.put("his own way there", s); int puts = wayPuts(level, known); opts.add(Decide.Option.of("his own way there", s + caveS(g, level, s, true, known, true), known.size() + " cells of his trail" + (puts > 0 ? ", " + puts + " block(s) put back to climb where it can't be walked up" : "") + ", ~" + Math.round(s) + " s of it in the caves")); }
        if (up != null) { BlockPos top = up.get(up.size() - 1); double s = wayS(level, up); double[] r = fromTop(g, level, top, to); time.put("his trail up, then over the land", s + r[2]); int puts = wayPuts(level, up); opts.add(Decide.Option.of("his trail up, then over the land", s + caveS(g, level, s, true, up, true) + r[0], up.size() + " cells up to " + top.toShortString() + (puts > 0 ? ", " + puts + " block(s) put back to climb where it can't be walked up" : "") + " ~" + Math.round(s) + " s, then ~" + Math.round(r[0]) + " s over the land and " + (r[1] > 0 ? "down his own way" : "down"))); }
        if (known == null) opts.add(Decide.Option.out("his own way there", at == null ? "no cell of his trail within " + (int) w("ways.trail_join", 6) + " of him" : by == null ? "no cell of his trail within " + (int) w("ways.trail_near", 4) + " of it" : "no way over his trail from " + at.toShortString() + " to " + by.toShortString() + " as he walked it, " + seenK + " of its cells reached")); // (what his trail gave, said: past a 23-block drop he had planned and taken, 45 of its cells reached and none by the portal, the choice read as if he had no trail at all; World 21's copy 12-17 04:03:14)
        if (up == null && at != null) opts.add(Decide.Option.out("his trail up, then over the land", "no way up over his trail from " + at.toShortString() + " as he walked it, " + seenU + " of its cells reached"));
        if (shaft != null) { double[] r = fromTop(g, level, shaft.foot().atY(shaft.top()), to); time.put("a shaft straight up, then over the land", shaft.time() + r[2]); double[] wet = wetOver(shaft.foot(), shaft.top()); opts.add(Decide.Option.of("a shaft straight up, then over the land", shaft.s() + r[0], (shaft.top() - shaft.foot().getY()) + " up from " + shaft.foot().toShortString() + " ~" + Math.round(shaft.s()) + " s (" + shaft.digs() + " digs" + (shaft.theirs() > 0 ? ", " + shaft.theirs() + " of its dug cell(s) in their sight" : "") + (wet[0] > 0 ? ", water he met " + (int) wet[1] + " across from it at y " + (int) wet[3] + " ~" + Math.round(wet[0]) + " s" : "") + "), then ~" + Math.round(r[0]) + " s over the land and " + (r[1] > 0 ? "down his own way" : "down"))); }
        else opts.add(Decide.Option.out("a shaft straight up, then over the land", shaftNo(g, level)));
        double cave = bore[2] > 0 ? caveS(g, level, bore[2] * w("ways.trail_cell_s", 0.25), true, null, true) : 0, start = boreStartS(g, level, me, to);
        if (to.getY() <= me.getY() - 2 && Route.under(g, level, me) && level.getFluidState(me).isEmpty() && solid(level, me.below())) { time.put("on down his own stairs", bore[3]); double among = bore[2] == 0 && Decide.hostilesKnown(g) == 0 ? 0 : caveS(g, level, Math.min(16, Math.abs(to.getX() - me.getX()) + Math.abs(to.getZ() - me.getZ())) * w("ways.cave_cell_s", 0.8)); opts.add(Decide.Option.of("on down his own stairs", bore[0] + cave + among, (me.getY() - to.getY()) + " steps down from here toward it, cut as he goes (his step cutter), " + (int) bore[1] + " digs" + (among > 0 ? ", the caves on it as they come (" + (int) bore[2] + " cells of them he has seen, " + Decide.hostilesKnown(g) + " hostile(s) he knows of) ~" + Math.round(among) + " s" : ""))); } // (his walker's way takes the open caves on it as they come, as ways.through prices them: priced on the dig alone it won by 3 s and walked him into the open cave on his line, its skeletons met there, stage 2450) // (his walker's own way: no shut start, the steps from where he stands. Only up and over the land and down a new stair from it was there, "a shaft straight up, then over the land ~114 s" over the rock's "~120 s", and he went up out of his own stairs at a cave's roof; stage 2411)
        else opts.add(Decide.Option.out("on down his own stairs", to.getY() > me.getY() - 2 ? "it's not below him" : !Route.under(g, level, me) ? "not under the ground" : "no dry ground under him to cut down from"));
        String noBore = whyNotUnder(g, level, to); if (noBore != null) opts.add(Decide.Option.out("on toward it through the rock", noBore)); /* (what plan() would refuse it for: picked anyway, plan() gave null and the walker had it, the same pick 890 times in 2.3 min, rehearsal s1-d732 00:47:26-00:49:39; stage 2641) */
        else { time.put("on toward it through the rock", bore[3] + start); opts.add(Decide.Option.of("on toward it through the rock", bore[0] + cave + start, (int) bore[1] + " digs, " + (int) bore[2] + " cells of caves he has seen, picks " + (int) FortressScout.pickWear(g)[1] + " uses")); }
        return new Ways(opts, time, known, up, shaft);
    }
    /** The dug way's own start (boreOn): 3 down under the floor he stands on and a block over his head after him, unless he's in a tunnel of rock on its line already. */
    static double boreStartS(ClaudeEntity g, ServerLevel level, BlockPos me, BlockPos to) {
        int dx = to.getX() - me.getX(), dz = to.getZ() - me.getZ(); Direction d = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : dz > 0 ? Direction.SOUTH : Direction.NORTH, c = d.getClockWise();
        boolean in = solid(level, me.above(2)); for (BlockPos q : new BlockPos[] {me.relative(d), me.relative(c), me.relative(c.getOpposite())}) in &= solid(level, q) && solid(level, q.above()) && !TempLedger.built(g, q);
        return in ? 0 : 3 * (rockS(g, me.getY() - 2) + w("ways.trail_cell_s", 0.25)) + w("ways.plug_s", 0.6);
    }
    /** Into the rock at the foot of it, the mouth plugged behind him, and up. */
    public static List<Task> intoShaft(ClaudeEntity g, Shaft s) {
        List<Task> out = new ArrayList<>(); BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        if (s.stand().getX() == me.getX() && s.stand().getZ() == me.getZ()) for (int y = me.getY() - 1; y >= s.stand().getY(); y--) out.add(new Task.Break(me.atY(y))); // (a column reached under his floor: down in his own cell first, each dig dropping him)
        if (!s.stand().equals(s.foot()) && g.level().getFluidState(s.foot()).isEmpty()) { out.add(new Task.GoTo(s.stand(), 0.4)); /* (up through a lake: the step to its foot is the shaft's own first move, WorkGoal.doShaft) */ int n = s.foot().distManhattan(s.stand()); Direction d = Direction.getNearest(s.foot().getX() - s.stand().getX(), 0, s.foot().getZ() - s.stand().getZ());
            for (int k = 1; k <= n; k++) { BlockPos r = s.stand().relative(d, k).immutable(); out.add(new Task.Break(r.above())); out.add(new Task.Break(r)); out.add(new Task.GoTo(r, 0.3)); } }
        out.add(new Task.Shaft(s.foot(), s.top())); return out;
    }

    /** His own way down to it from a mouth under the sky, when it beats the ground over it dug down; null: none, or it doesn't. */
    public static List<BlockPos> downPays(ClaudeEntity g, ServerLevel level, BlockPos me, BlockPos to) {
        List<BlockPos> down = downTo(g, level, to); if (down == null) return null; BlockPos m = down.get(0); double sprint = Decide.sprint(); double[] pr = downPrices(g, level, down, digDownS(g, level, to)), ho = hitsUnder(g, level, down), hd = hitsUnder(g, level, null);
        double own = Math.hypot(m.getX() - me.getX(), m.getZ() - me.getZ()) / sprint + pr[0], dig = Math.hypot(to.getX() - me.getX(), to.getZ() - me.getZ()) / sprint + pr[1];
        ClaudeMod.LOGGER.info("[Claude route] to {} under the ground: his own way down from {} ~{} s ({} cells, ~{} s in its caves; ~{} HP of hits there, the dark's and {} hostile(s) he knows of by it, ~{} s of his time as he is: health {}, hunger {}, {} food points on him), down through the rock from the ground over it ~{} s (~{} HP for what the rock hides, ~{} s): {} (WaysOut.downPays)", to.toShortString(), m.toShortString(), Math.round(own), down.size(), Math.round(wayS(level, down)), String.format("%.1f", ho[1]), (int) ho[3], Math.round(ho[2]), (int) g.getHealth(), g.getFoodData().getFoodLevel(), Math.round(com.claudemod.director.Kit.carried(g)), Math.round(dig), String.format("%.1f", hd[1]), Math.round(hd[2]), own < dig ? "his own way" : "the rock");
        return own < dig ? down : null;
    }
    /** {his own way down priced, the rock dug down priced}: each its time and its hits as his time (hitsUnder); no way of his own: infinite. His own way's hits are the run's food's too (underHits, Decide.runTrip). */
    private static double[] downPrices(ClaudeEntity g, ServerLevel level, List<BlockPos> down, double dig) { return new double[] {down == null ? Double.POSITIVE_INFINITY : wayS(level, down) + hitsUnder(g, level, down)[2], dig + hitsUnder(g, level, null)[2]}; }
    /**
     * The hits a way under the ground costs him: {hits, their HP, that HP as seconds of his time, hostiles he knows of by it}. A way of his own through the caves: the dark's rate
     * (danger.hits_per_s_dark_cave) over all its seconds, no cap, and each hostile he knows of within ways.hostile_near of it at danger.hits_per_s_per_hostile for the seconds he is that near.
     * Rock of his own digging ({@code way} null): what the rock hides (cover.tunnel_unseen_hits, the tunnel's own number in cover.leave). The seconds by Decide.hpS: each HP at what it takes to
     * win back as he is (60 s with nothing to eat under hunger 18) and the chance they put him low. By time alone the 77 cells to portal #7 won at hunger 13, 17 HP of arrows on them
     * (World 21 rehearsal 12-16 05:04:19-05:05:34; stage 2493). shortcut: no record of the fights he had there on other runs (his combat log keeps no place); add them when it does.
     */
    public static double[] hitsUnder(ClaudeEntity g, ServerLevel level, List<BlockPos> way) {
        double per = Decide.throughArmor(g, Decide.hitHp());
        if (way == null) { double h = w("cover.tunnel_unseen_hits", 0.5); return new double[] {h, h * per, Decide.hpS(g, 0, h * per, per), 0}; }
        double cell = w("ways.trail_cell_s", 0.25), near = w("ways.hostile_near", 16), hits = wayS(level, way) * Decide.caveHitRate(g), hp = hits * per; int known = 0;
        net.minecraft.world.phys.AABB box = null; for (BlockPos p : way) box = box == null ? new net.minecraft.world.phys.AABB(p) : box.minmax(new net.minecraft.world.phys.AABB(p));
        if (box != null) for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, box.inflate(near), x -> x.isAlive())) { int n = 0; for (BlockPos p : way) if (p.distSqr(m.blockPosition()) <= near * near) n++; if (n == 0) continue;
            double h = n * cell * w("danger.hits_per_s_per_hostile", 0.15); hits += h; hp += h * Decide.throughArmor(g, Decide.rawHit(m)); known++; }
        return new double[] {hits, hp, hits <= 0 ? 0 : Decide.hpS(g, 0, hp, hp / hits), known};
    }
    /** The hits on his way to that spot under the ground as the run's food counts them, {hits, their HP}: his own way down where he has one, the whole of it with the hostiles he knows of by it (hitsUnder); none of his own, or the rock between them the quicker from under here: its time at the dark's rate, 60 s of it at most, as it was. Zeros: it is up in the open. shortcut: with nothing to eat he may dig down instead (downPays) and take fewer; exact when recovery.run_food's options each carry their own way down. */
    public static double[] underHits(ClaudeEntity g, ServerLevel level, BlockPos to) {
        if (to.getY() >= landY(g, level, to) - 8) return new double[] {0, 0}; List<BlockPos> down = downTo(g, level, to);
        if (down != null && !(Route.under(g, level, g.blockPosition()) && tunnel(g, g.blockPosition(), to)[3] <= wayS(level, down))) return hitsUnder(g, level, down);
        double n = underCells(g, level, to) * w("ways.trail_cell_s", 0.25) * Decide.caveHitRate(g); return new double[] {n, n * Decide.throughArmor(g, Decide.hitHp())}; // (the way's own cells at the way's rate, no cap: 60 s of it read 3.0 hits at the mouth of #7's cave, 4.3 landed a walk; 12-19)
    }

    // ---- rock ----
    /** Seconds for a dig of the rock at that height with the pick he digs rock with (a stone one before a better: equipBestTool), his aim with it. He can't see it: stone, deepslate under 0. */
    public static double rockS(ClaudeEntity g, int y) {
        boolean stone = g.inventory.count(x -> x.is(Items.STONE_PICKAXE)) > 0; double speed = 1;
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.getItem() instanceof net.minecraft.world.item.PickaxeItem && (!stone || it.is(Items.STONE_PICKAXE))) speed = Math.max(speed, it.getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState())); }
        return Math.ceil((y < 0 ? 3.0 : 1.5) * (speed > 1 ? 30 : 100) / speed) / 20.0 + w("ways.dig_aim_s", 0.15);
    }
    /** What digging that many blocks wears off his picks, in seconds: his stone ones first (rock's: equipBestTool), then each use of his best one, and the digs past the last of them all by hand. */
    static double wearS(ClaudeEntity g, int digs) { double[] wear = FortressScout.pickWear(g); int stone = 0;
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i); if (it.is(Items.STONE_PICKAXE)) stone += it.getMaxDamage() - it.getDamageValue(); }
        int st = Math.min(digs, stone); return st * w("travel.pick_replace_s.stone", 30) / 131 + (digs - st) * wear[0] + Math.max(0, digs - wear[1]) * w("travel.no_pick_dig_s", 4); }
    /** A tunnel from here to there, 1 x 2, as he'd reckon it: {the price, digs, cells he has seen open, the time alone, cave cells by it to wall, 1 if a cave crossing, what the cave adds}. Rock wherever he hasn't seen a cave, and a share of it for what he can't see coming (lava, water, a cave with its mobs). The cave cells he has seen (CaveMap) by the cells it digs are walled off as the bore goes (along a passage open already it's a walk, as before), a block and a moment each; more than he can wall (his blocks, bore.wall_max), it's a cave crossing, priced with the cave's mobs. Rehearsal s1-e84d 15:12:18: "dug under the floor ... shut behind him, nothing at him in there" broke into the passage the 11 came down; stage 2747. */
    public static double[] tunnel(ClaudeEntity g, BlockPos a, BlockPos b) {
        int dx = b.getX() - a.getX(), dz = b.getZ() - a.getZ(), dy = b.getY() - a.getY(), n = Math.max(1, Math.max(Math.abs(dy), Math.abs(dx) + Math.abs(dz))), digs = 0, seen = 0, x = a.getX(), z = a.getZ(), py = a.getY(); double s = 0; java.util.Set<BlockPos> line = new java.util.HashSet<>(), dug = new java.util.HashSet<>();
        for (int k = 1; k <= n; k++) { if (Math.abs(dx) >= Math.abs(dz) ? x != b.getX() : z == b.getZ()) x += Integer.signum(dx); else z += Integer.signum(dz);
            BlockPos c = new BlockPos(x, a.getY() + dy * k / n, z); s += w("ways.trail_cell_s", 0.25); int cut = c.getY() != py ? 3 : 2; line.add(c); line.add(c.above()); if (cut == 3) line.add(c.above(2)); py = c.getY(); boolean open0 = CaveMap.seenOpen(g, c) && CaveMap.seenOpen(g, c.above()); if (!open0) { dug.add(c); dug.add(c.above()); if (cut == 3) dug.add(c.above(2)); } // (a step up or down: its headroom a third block, as the step cutter cuts it; 2411)
            if (CaveMap.seenOpen(g, c) && CaveMap.seenOpen(g, c.above())) { seen++; continue; }
            digs += cut; s += cut * rockS(g, c.getY()) + w("ways.unseen_s", 0.2); }
        List<BlockPos> open = new ArrayList<>(); for (BlockPos c : dug) for (Direction d : Direction.values()) { BlockPos q = c.relative(d); if (!line.contains(q) && !open.contains(q) && CaveMap.seenOpen(g, q) && !his(g, q) && !TempLedger.built(g, q) && !Route.walked(g, q)) open.add(q.immutable()); }
        int have = 0; for (var it : FortressScout.BORE_FILL) have += g.inventory.count(x0 -> x0.is(it)); double cave = 0; boolean crossing = false;
        if (!open.isEmpty()) { if (open.size() <= Math.min(have, w("bore.wall_max", 24))) cave = open.size() * w("bore.wall_s", 0.5); else { crossing = true; cave = caveS(g, (ServerLevel) g.level(), (seen + open.size()) * w("ways.cave_cell_s", 0.8), true, open); } }
        return new double[] {s + wearS(g, digs) + cave, digs, seen, s, open.size(), crossing ? 1 : 0, cave};
    }

    // ---- the shaft ----
    /** Straight up from {@code foot} (rock round it, dug into from {@code stand}, on its line; the same cell: he's in it) to the land at {@code top}; {@code seen}: cells of the column he has seen open, a cave it comes up through; {@code s} its price, {@code time} the time alone; {@code theirs}: cells of its dig, the way in and its first cells up, that open onto air a mob he knows of sees or gets to while he's at it. */
    public record Shaft(BlockPos foot, BlockPos stand, int top, int digs, int seen, double s, double time, int theirs) {}
    /** A cell dug after that many seconds that opens by a side or its top onto air one of them sees (from where it stands or a step or two round it: a camper moves) or can have walked to by then: where it sees him and gets in. {@code own}: his own cells and his dig's, no opening. His tunnels out of cover count theirs by it (WorkGoal.opensToThem), a shaft its way in. */
    public static boolean opensTo(ClaudeEntity g, ServerLevel lv, BlockPos c, Predicate<BlockPos> own, List<? extends net.minecraft.world.entity.Mob> near, double after) {
        for (Direction dd : Direction.values()) {
            BlockPos n = c.relative(dd);
            if (dd == Direction.DOWN || own.test(n) || !lv.getBlockState(n).getCollisionShape(lv, n).isEmpty()) continue; // (his own, or rock: closed)
            net.minecraft.world.phys.Vec3 nc = net.minecraft.world.phys.Vec3.atCenterOf(n); for (var m : near) if (Decide.reachS(g, lv, m, n) <= after) return true;
            for (var m : near) for (net.minecraft.world.phys.Vec3 off : new net.minecraft.world.phys.Vec3[] {net.minecraft.world.phys.Vec3.ZERO, new net.minecraft.world.phys.Vec3(2, 0, 0), new net.minecraft.world.phys.Vec3(-2, 0, 0), new net.minecraft.world.phys.Vec3(0, 0, 2), new net.minecraft.world.phys.Vec3(0, 0, -2)}) {
                net.minecraft.world.phys.Vec3 eye = m.getEyePosition().add(off); BlockPos eb = BlockPos.containing(eye); if (!lv.getBlockState(eb).getCollisionShape(lv, eb).isEmpty()) continue;
                if (eb.equals(n) || lv.clip(new net.minecraft.world.level.ClipContext(eye, nc, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, m)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) return true;
            }
        }
        return false;
    }
    private static List<net.minecraft.world.entity.monster.Monster> THEM = List.of(); // the last shaft(): the mobs he knows of about him, by sight or sound (caveS's own list)
    private static List<BlockPos> WET = List.of(); // the last shaft(): the water he knows of round him over his level
    /**
     * The water he knows of over a column (from 2 over its foot to its top), the nearest across within ways.wet_reach: what one more shaft
     * stopped by it costs (ways.wet_stop_s: met, capped, aside and down, his way out thought again) by how near it is. A wet stop's own
     * column was the only one refused, its neighbours priced ~7 s, and three shafts in a row went up under the same aquifer at y 47-57 a
     * few blocks apart (run s1-d20bed26-1 08:27:37-08:31:33, 4 min; stage 2836). {cost s, how far, the cell}; cost 0: none near.
     */
    static double[] wetOver(BlockPos foot, int top) { double best = 0, far = -1; BlockPos at = null; double r = w("ways.wet_reach", 12);
        for (BlockPos k : WET) { if (k.getY() < foot.getY() + 2 || k.getY() > top) continue; int d = Math.max(Math.abs(k.getX() - foot.getX()), Math.abs(k.getZ() - foot.getZ())); if (d >= r) continue; double c = (1 - d / r) * w("ways.wet_stop_s", 60); if (c > best) { best = c; far = d; at = k; } }
        return at == null ? new double[] {0, -1, 0, 0, 0} : new double[] {best, far, at.getX(), at.getY(), at.getZ()}; }
    /** A shaft from where he stands or a cell or two into the rock by him: the block over his head dug, a jump, a block under his feet, up to the land. The column picked: not under his house, his mine or anything built, not under water he knows of. Null: no pick, or no such cell within his sight's 24 steps (past 8 of them only over cells he has seen open). */
    public static Shaft shaft(ClaudeEntity g, ServerLevel level) {
        java.util.Arrays.fill(NO, 0); if (level.dimensionType().hasCeiling()) return null;
        THEM = Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive());
        { List<BlockPos> wet = new ArrayList<>(); int r = (int) w("ways.shaft_reach", 24) + 16 + (int) w("ways.wet_reach", 12); for (BlockPos k : Perception.knownWater(g)) if (Math.abs(k.getX() - g.getBlockX()) <= r && Math.abs(k.getZ() - g.getBlockZ()) <= r && k.getY() > g.getBlockY()) wet.add(k); WET = wet; } // (the water he knows of over his level round him, once a pick: its columns read against it)
        BlockPos me = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); Shaft best = swum(g, level, me); List<BlockPos> dry = dryCells(g, level);
        if (best != null || g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.PickaxeItem) == 0) return best;
        if (walled(level, me)) { best = priced(g, level, me, me, 0, java.util.Set.of(me), dry);
            if (rockUnder(g, level, me) && digsThrough(level, me.below(2)) && digsThrough(level, me.below(3)) && solid(level, me.below(4))) { BlockPos base = me.below(3); // (shut in his box: the columns reached under his floor too, 3 down and a line through the rock, his walls never opened. The one column priced in his box was the cave's over it, "up to the surface ~3804 s (61 up from in here ~3490 s, 13 cell(s) of it open cave)", so the dug way on went at ~991 s, and 16 down that line "a shaft straight up ~278 s": 79 up for the 61, World 21's copy 12-16 20:45:05-20:47:53; stage 2535)
                for (Direction dir : Direction.Plane.HORIZONTAL) for (int k = 1; k <= 16; k++) { BlockPos r = base.relative(dir, k); boolean shut = unseenRock(g, r) && unseenRock(g, r.above()) && !wetKnown(g, level, r) && !wetKnown(g, level, r.above()) && digsThrough(level, r) && digsThrough(level, r.above()) && solid(level, r.below()); for (Direction e : new Direction[] {dir.getClockWise(), dir.getCounterClockWise()}) for (int h = 0; h <= 1; h++) shut &= !CaveMap.seenOpen(g, r.relative(e).above(h)); if (!shut) break; if (k == 1) continue; // (one along is the column of his own wall: where that side is the rock's own, the search from his cell has it)
                    Shaft s = priced(g, level, r, base, 3 * rockS(g, base.getY()) + k * (2 * rockS(g, r.getY()) + w("ways.trail_cell_s", 0.25)), java.util.Set.of(me), dry); if (s != null && (best == null || s.s() < best.s())) best = s; } } }
        if (best == null && !level.getFluidState(me).isEmpty()) { double wetX = g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) ? w("ways.wet_dig_x", 5) : 1; // (afloat in water under the ground: no floor to stand a shaft on, so the rock beside him, a line dug into it out of the water, the shaft up from its dry end, as a player cuts into the wall. Rehearsal s1-dd23 21:51:49-21:55:20: in a pocket 44 under the land, "in the water: no rock to dig up from here", every way out, 203 s, till a walk's cut stepped him into the wall)
            for (Direction dir : Direction.Plane.HORIZONTAL) for (int k = 1; k <= 4; k++) { BlockPos r = me.relative(dir, k); if (!rock(g, level, r, me) || !rock(g, level, r.above(), me)) break; if (!solid(level, r.below())) continue;
                Shaft s = priced(g, level, r, me, k * (2 * rockS(g, r.getY()) * wetX + w("ways.trail_cell_s", 0.25)) + w("ways.plug_s", 0.6), java.util.Set.of(me), dry); if (s != null && (best == null || s.s() < best.s())) best = s; } }
        Map<BlockPos, Integer> dist = new HashMap<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); dist.put(me, 0); q.add(me); int reach = (int) w("ways.shaft_reach", 24); double[] among = new double[reach + 1]; java.util.Arrays.fill(among, Double.NaN);
        while (!q.isEmpty() && dist.size() < w("ways.shaft_cells", 2500)) { BlockPos c = q.poll(); int d = dist.get(c);
            if (stands(level, c)) for (Direction dir : Direction.Plane.HORIZONTAL) for (int k = 1; k <= (c.equals(me) ? 16 : 4); k++) { BlockPos r = c.relative(dir, k); if (k == 1 ? !rock(g, level, r) || !rock(g, level, r.above()) || TempLedger.has(g, r) || TempLedger.has(g, r.above()) /* (his own wall, the cave behind it) */ : !unseenRock(g, r) || !unseenRock(g, r.above())) break; // (up to 4 in: past where the cave's roof runs over him; from where he stands, on through the rock to a better column. The face he sees is read; what's behind it is rock as far as he knows)
                boolean shut = true; for (Direction e : new Direction[] {dir, dir.getClockWise(), dir.getCounterClockWise()}) for (int h = 0; h <= 1; h++) { BlockPos b = r.relative(e).above(h); if (CaveMap.seenOpen(g, b) || dist.containsKey(b) || dist.containsKey(b.below())) shut = false; } if (!shut) break;
                Shaft s = priced(g, level, r, c, d * w("ways.trail_cell_s", 0.25) + k * (2 * rockS(g, r.getY()) + w("ways.trail_cell_s", 0.25)) + w("ways.plug_s", 0.6), dist.keySet(), dry);
                if (s != null && d > 8) { if (Double.isNaN(among[d])) among[d] = caveS(g, level, (d - 8) * w("ways.trail_cell_s", 0.25)); s = new Shaft(s.foot(), s.stand(), s.top(), s.digs(), s.seen(), s.s() + among[d], s.time(), s.theirs()); } // (the walk past the cells by him is time in the cave, priced as the caves are)
                if (s != null && (best == null || s.s() < best.s())) best = s; }
            if (d >= reach) continue; // (as far as he sees, CaveMap.REACH: at 8 steps the middle of a wide cave had no column, its trip's first leg the rock at three times the shaft's time, the plan turning over as he moved; rehearsed 12-16 01:11-01:18, stage 2479)
            for (Direction dd : Direction.Plane.HORIZONTAL) for (int dy = -1; dy <= 1; dy++) { BlockPos n = c.relative(dd).above(dy); if (!dist.containsKey(n) && stands(level, n) && (d < 8 || CaveMap.seenOpen(g, n))) { dist.put(n, d + 1); q.add(n); } } }
        return best;
    }
    /** Where he has stood on dry ground under the open sky, off his trail. Ice is a lake's lid, no land to come up under (rehearsed 12-15 20:13:36: "to under the land he walked at 366, 63, -250", 10 of water under it, five goes in 95 s; stage 2441). */
    private static List<BlockPos> dryCells(ClaudeEntity g, ServerLevel level) { List<BlockPos> out = new ArrayList<>(); for (BlockPos p : Route.trailIn(g, level.dimension().location().toString())) if (p.getY() >= level.getSeaLevel() && open(level, p) && !(loaded(level, p) && level.getBlockState(p.below()).is(net.minecraft.tags.BlockTags.ICE))) out.add(p); return out; }
    private static boolean known(ClaudeEntity g, ServerLevel level, int x, int z, List<BlockPos> dry) { for (BlockPos p : dry) if (Math.abs(p.getX() - x) <= 1 && Math.abs(p.getZ() - z) <= 1) return true; return false; }
    /** The nearest of them, across; null: none within that. */
    public static BlockPos dryLand(ClaudeEntity g, ServerLevel level, BlockPos at, double within) {
        BlockPos b = null; double d = within; List<BlockPos> dry = dryCells(g, level); for (int go = 0; go < 2 && b == null; go++) for (BlockPos p : dry) { double q = Math.hypot(p.getX() - at.getX(), p.getZ() - at.getZ()); if (q <= d && (go == 1 || !inYard(g, p)) && !overStops(g, p)) { d = q; b = p; } } return b; // (his yard's only when there's no other)
    }
    /** Land he walked with a shaft of his stopped under it (water or what he shut out, within ways.stop_span across): dry on top, the same water under it. Rehearsal s1-9f30 17:42:22-17:44:22: "to under the land he walked at 600, 72, -245", water over his head again 1-2 cells from the last time, six times. */
    private static boolean overStops(ClaudeEntity g, BlockPos land) { for (BlockPos b : blocked(g)) if (b.getY() < land.getY() && Math.max(Math.abs(b.getX() - land.getX()), Math.abs(b.getZ() - land.getZ())) <= w("ways.stop_span", 4)) return true; return false; }
    public static int stopsForTest(ClaudeEntity g) { return blocked(g).size(); }
    public static void forgetStopsForTest(ClaudeEntity g) { blocked(g).clear(); }
    private static final int[] NO = new int[4]; // the last shaft(): columns priced; those turned down under water he has stood by, where a shaft of his stopped, under his house, his mine or a build
    /** Why the last shaft() gave none ("no pick, or no column of rock by him clear of his house and mine" was said with an iron pickaxe on him, on a lake's floor: rehearsed 12-16 10:42:32). */
    private static String shaftNo(ClaudeEntity g, ServerLevel level) {
        if (level.dimensionType().hasCeiling()) return "a roof over this whole land";
        if (g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.PickaxeItem) == 0) return "no pickaxe on him";
        if (!level.getFluidState(BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ())).isEmpty()) return "in the water: no rock to dig up from here, and no ice over it that his air does from under";
        return NO[0] == 0 ? "no rock face by him to dig into, of what he has seen" : NO[0] + " column(s) by him, none clear: " + NO[1] + " under water he has stood by, " + NO[2] + " where a shaft of his stopped, " + NO[3] + " under his house, his mine or a build";
    }
    /** In a lake under its ice: up through the water from his cell or the one beside it, the ice dug from under it, when his air does both. Never up a magma column's cells: they drag him down, a breath at their foot is all they are. From a frozen lake's floor the rock was the one way out priced ("through the rock ~1383 s") and his walk swam on under the ice, 5 min: rehearsed 12-16 10:42:32-10:47:35, stage 2513. Open water is no way of this kind: his walk swims up it. */
    private static Shaft swum(ClaudeEntity g, ServerLevel level, BlockPos me) {
        if (level.getFluidState(me).isEmpty()) return null; Shaft best = null; double air = g.getAirSupply() / 20.0 - w("swim.air_kept_s", 4);
        for (BlockPos c : new BlockPos[] {me, me.north(), me.south(), me.east(), me.west()}) {
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.getX(), c.getZ()), n = 0; BlockPos q = c;
            while (n < 14 && q.getY() < top - 1 && level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER) && level.getBlockState(q).getCollisionShape(level, q).isEmpty() && !com.claudemod.entity.goals.WorkGoal.dragDown(level, q)) { q = q.above(); n++; } // (as far up as the shaft's own look at it, WorkGoal.swimsUp)
            if (n == 0 || q.getY() != top - 1 || !level.getBlockState(q).is(BlockTags.ICE)) continue;
            double s = (n + (c.equals(me) ? 0 : 1)) / w("swim.up_blocks_per_s", 3) + com.claudemod.entity.goals.WorkGoal.roofDigS(g, q, true, false);
            if (s < air && (best == null || s < best.s())) best = new Shaft(c.immutable(), me.immutable(), top, 1, n, s, s, 0);
        }
        return best;
    }
    private static Shaft priced(ClaudeEntity g, ServerLevel level, BlockPos foot, BlockPos stand, double in, java.util.Set<BlockPos> cave, List<BlockPos> dry) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, foot.getX(), foot.getZ()); if (top - foot.getY() < 3) return null; NO[0]++;
        if (Route.stoodBy(g, foot.getX(), top, foot.getZ())) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) { BlockPos t = new BlockPos(foot.getX() + x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, foot.getX() + x, foot.getZ() + z) - 1, foot.getZ() + z); if (!level.getFluidState(t).isEmpty() || level.getBlockState(t).is(BlockTags.ICE) && !level.getFluidState(t.below()).isEmpty()) { NO[1]++; return null; } } // (a lake or a river he has stood by, or its bank; frozen over it is a lake still, its top block ice and no fluid: stage 2515)
        double near = known(g, level, foot.getX(), foot.getZ(), dry) ? 0 : w("ways.unknown_top_s", 25); // (a top he has never been at may be a lake's bed: rehearsed 12-15, two shafts of three came up under the one by his house, his walked ground 14 blocks east of the cave; one drowned him)
        if (inYard(g, foot)) near += w("ways.yard_s", 120); // (a hole by his house to fill back, the column under it his litter: out past his yard when that's no more than two minutes' way)
        for (BlockPos b : blocked(g)) if (b.getY() > foot.getY()) { int d = Math.max(Math.abs(b.getX() - foot.getX()), Math.abs(b.getZ() - foot.getZ())); if (d == 0) { NO[2]++; return null; } if (d < 6) near += w("ways.blocked_near_s", 20) * (6 - d) / 6; }
        near += wetOver(foot, top)[0]; // (the water he knows of over it: one more wet stop by how near; stage 2836) // (each stop by it its own: six under one water read as one, 20 s, and the shaft went again; rehearsal s1-9f30 17:44:36) // (what stopped one shaft likely lies over the next cell too; rehearsed 12-15 13:30:46-13:32:32: ten shafts a cell apart under the same water, 2 min)
        int theirs = 0, sx = Integer.signum(foot.getX() - stand.getX()), sz = Integer.signum(foot.getZ() - stand.getZ()), k = foot.distManhattan(stand); // the cells of his dig that open onto the mobs he knows of, by sight or sound: his way in from where he stands (the wall of his own cover the first of it) and the column's first cells up, as his tunnels out of cover count theirs. Shut in beside a rock pillar with two skeletons behind it, "up to the surface ~42 s (8 up from 2 into the rock ~42 s, 0 cell(s) of it open cave)" beat "hold ~300 s": the pillar dug into, the next arrow in his own cell (2412 alone red 16 of 28, two deaths; stage 2584)
        Predicate<BlockPos> own = n -> { int ax = n.getX() - stand.getX(), az = n.getZ() - stand.getZ(), along = ax * sx + az * sz; return n.getX() == foot.getX() && n.getZ() == foot.getZ() && n.getY() >= foot.getY() || (n.getY() == stand.getY() || n.getY() == stand.getY() + 1) && ax == sx * along && az == sz * along && along >= 0 && along <= k; };
        if (!THEM.isEmpty()) for (int i = 1; i <= k; i++) for (int up = 0; up <= 1; up++) if (opensTo(g, level, stand.offset(sx * i, up, sz * i), own, THEM, in * i / k)) theirs++;
        int digs = 0, seen = 0; double s = in; boolean lid = TempLedger.has(g, foot.above(2)); List<BlockPos> open = new ArrayList<>(); // (a lid he put there himself, in the open: the cave over it he saw up to its roof as he did; "0 cell(s) of it open cave", up through it and shot off it, stage 2439)
        for (int y = foot.getY() + 2; y <= top; y++) { BlockPos c = new BlockPos(foot.getX(), y, foot.getZ()); boolean air = level.getBlockState(c).getCollisionShape(level, c).isEmpty(); if (y > foot.getY() + 2) lid &= air || TempLedger.has(g, c); // (his own blocks stacked on his lid are his lid too: a second one over it read the cave above as rock, "9 up from in here ~157 s", up a pole in two skeletons' lines, 2412 on 7732392e; stage 2589)
            if (his(g, c) || TempLedger.built(g, c)) { NO[3]++; return null; }
            if (CaveMap.seenOpen(g, c) || lid && air && y > foot.getY() + 2) { seen++; open.add(c); continue; }
            if (!THEM.isEmpty() && y <= foot.getY() + 8 && opensTo(g, level, c, own, THEM, s)) theirs++; // (its first cells up, as far as 'bare' below looks)
            digs++; s += y >= top - 4 ? w("ways.soil_dig_s", 0.4) : rockS(g, y); }
        s += (top - foot.getY()) * w("ways.pillar_s", 0.5);
        int bare = 0; for (int y = foot.getY() + 1; y <= Math.min(top, foot.getY() + 8); y++) for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos b = new BlockPos(foot.getX(), y, foot.getZ()).relative(d); if (CaveMap.seenOpen(g, b) || cave.contains(b) || cave.contains(b.below())) { bare++; break; } } // (right behind the cave's wall his first blocks up are open to it: shot and bitten there, stage 2422; a cell farther in is 1.5 s)
        double per = 0; if (theirs > 0) for (var m : THEM) per = Math.max(per, Decide.throughArmor(g, Decide.rawHit(m))); double hit = theirs == 0 ? 0 : Decide.hpS(g, g.getHealth(), 0, theirs * w("cover.seen_cell_hits", 0.5) * per, per, Integer.MAX_VALUE); // (half a hit a cell of their hardest, at the health he has: the tunnels' own price for theirs)
        return new Shaft(foot.immutable(), stand.immutable(), top, digs, seen, hit + s + near + (bare == 0 ? 0 : caveS(g, level, bare * w("ways.bare_s", 1.0), false)) + wearS(g, digs) + (seen == 0 ? 0 : caveS(g, level, Math.max(w("ways.open_s", 15), seen * w("ways.pillar_s", 0.5)), false)) + poleOffS(g, level, foot, open), s, theirs); // (up through a cave he has seen: no digs, and out among them on a pole)
    }
    /** His pole's open cells (of his column, the ones he knows are open) in a shooter's line: an arrow landing there knocks him off it among them (the hit's 0.4 out and up: off a 1-wide pole every time, stage 2585 5 of 5), the arrow's and the fall's damage and then among them as cover.leave's "out to them" prices meeting them (by how many, not by his sword: stage 2459), by the chance one lands while he climbs them. 2412 on 7732392e: "up to the surface ~235 s (9 up from in here ...)" over "stay up ~494 s", up the cave's open air with two skeletons in it, shot off at 62, 3 arrows (stage 2589). */
    private static double poleOffS(ClaudeEntity g, ServerLevel level, BlockPos foot, List<BlockPos> open) {
        List<net.minecraft.world.entity.monster.Monster> sh = THEM.stream().filter(m -> com.claudemod.entity.goals.WorkGoal.shoots(m)).toList(); if (sh.isEmpty() || open.isEmpty()) return 0;
        double landed = 0, up = 0; // (arrows to land, and their height over his foot)
        for (BlockPos c : open) { int y = c.getY();
            net.minecraft.world.phys.Vec3 eye = net.minecraft.world.phys.Vec3.atBottomCenterOf(c).add(0, 1.6, 0); int n = 0;
            for (var m : sh) if (m.getEyePosition().distanceToSqr(eye) <= 16 * 16 && Perception.clear(level, m.getEyePosition(), eye)) n++;
            double l = n * w("ways.pillar_s", 0.5) * w("flee.shots_per_s", 0.5) * w("flee.shot_hit_chance", 0.7); landed += l; up += l * (y - foot.getY() + 1.2); } // (as a shut-in's arrows are priced, WorkGoal.timed; knocked up 1.2 off the cell)
        if (landed <= 0) return 0;
        double per = 0; for (var m : sh) per = Math.max(per, Decide.throughArmor(g, Decide.rawHit(m)));
        double fall = Leaps.damage(g, level, (float) (up / landed), level.getBlockState(foot.below())); // shortcut: his shaft's foot for the floor he lands on; a cave's floor beside the pole may be a block or two off it, an open stretch high up its column far off it
        double among = Decide.danger(g, level, 6000, w("cover.look_ahead_s", 10), THEM.size()); // (WorkGoal.backAmongS's measure: them alone, at noon's rate; the open night's spawns are no part of a cave's air, and they priced a pole past one skeleton by his sword, stage 2459)
        return (1 - Math.exp(-landed)) * Decide.hpS(g, g.getHealth(), per + fall, among, Decide.throughArmor(g, Decide.hitHp()), Integer.MAX_VALUE);
    }
    private static final Map<java.util.UUID, List<BlockPos>> BLOCKED = new HashMap<>();
    /** The cells a shaft of his stopped under, the last 64: no shaft up through them again. */
    private static List<BlockPos> blocked(ClaudeEntity g) { return BLOCKED.computeIfAbsent(g.getUUID(), k -> new ArrayList<>()); }
    public static boolean isBlocked(ClaudeEntity g, BlockPos p) { return blocked(g).contains(p); }
    /** How far (the larger of the two axes) that column is from the nearest that stopped him; 99: none did. */
    public static int fromBlocked(ClaudeEntity g, BlockPos p) { int d = 99; for (BlockPos b : blocked(g)) if (b.getY() >= p.getY()) d = Math.min(d, Math.max(Math.abs(b.getX() - p.getX()), Math.abs(b.getZ() - p.getZ()))); return d; }
    public static void blockedAt(ClaudeEntity g, BlockPos p) { var l = blocked(g); l.add(p.immutable()); while (l.size() > 64) l.remove(0); }
    /** A cell of his house or his mine: never dug by a way out. */
    public static boolean his(ClaudeEntity g, BlockPos p) { return g.house != null && g.house.touches(p) || g.blueprint != null && g.blueprint.touches(p); }
    private static boolean inYard(ClaudeEntity g, BlockPos p) { return g.house != null && g.house.offBox(p) <= w("ways.yard", 12); }
    private static boolean solid(ServerLevel level, BlockPos p) { return level.getBlockState(p).isCollisionShapeFullBlock(level, p); }
    private static boolean stands(ServerLevel level, BlockPos p) { return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getFluidState(p).isEmpty() && solid(level, p.below()); }
    /** Rock on all four sides of him, feet and head: in a hole of his own, his walls round him. */
    public static boolean walled(ServerLevel level, BlockPos p) { for (Direction d : Direction.Plane.HORIZONTAL) if (!solid(level, p.relative(d)) || !solid(level, p.relative(d).above())) return false; return true; }
    /** Water or lava there that he has seen, or seen drip: never read through the rock. */
    public static boolean wetKnown(ClaudeEntity g, ServerLevel level, BlockPos p) { return !level.getFluidState(p).isEmpty() && (com.claudemod.entity.life.Perception.knowsWater(g, p) || com.claudemod.entity.life.Perception.knowsLava(g, p)); }
    /** Behind the face he sees: rock as far as he knows, and nothing of his. */
    public static boolean unseenRock(ClaudeEntity g, BlockPos p) { return !CaveMap.seenOpen(g, p) && !TempLedger.built(g, p) && !his(g, p); }
    /** A face he sees, the ground's own, his to dig, no water or lava he knows of on it. */
    public static boolean rock(ClaudeEntity g, ServerLevel level, BlockPos p) { return rock(g, level, p, null); }
    /** The same from the column he's in: the water in his own cells is none of that block's. */
    public static boolean rock(ClaudeEntity g, ServerLevel level, BlockPos p, BlockPos me) {
        BlockState s = level.getBlockState(p); if (!solid(level, p) || s.getBlock() instanceof FallingBlock || TempLedger.built(g, p) || his(g, p)) return false;
        if (!(s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.DIRT) || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES))) return false;
        for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if (!(me != null && q.getX() == me.getX() && q.getZ() == me.getZ()) && wetKnown(g, level, q)) return false; }
        return true;
    }
}
