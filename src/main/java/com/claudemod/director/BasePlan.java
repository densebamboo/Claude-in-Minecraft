package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarmBlueprint;
import com.claudemod.entity.life.Weights;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.*;

/**
 * His base as one plan round his mine (the user 12-13: "he should have rules as to where everything should be placed relative to his
 * mine, and have good space and pathing between them in a way that flows and feels intentional rather than random and messy. There
 * should be synergy"). The mine's mouth is the anchor; each build's site chooser adds its rule here as seconds (a price, never a lock),
 * so the site's own shape and his taste still pick among the sites the rules like: bases differ, each reads as planned. Every choice is
 * said in one "[Claude base] plan" line with the rule that made it.
 *
 * A style seam (the user 12-13: "cliff houses, ocean platforms, jungle tree houses ... he can even create his base near a village and
 * connect it to the village"): a style is how this base is laid out (its builds, their siting, its paths and terraform). The list is
 * open; today only "house on the land". shortcut: one style; the village edge is the next to add here, the others after it.
 */
final class BasePlan {
    private BasePlan() {}
    private static double w(String k, double d) { return Weights.w(k, d); }

    /** A way of basing: its name, and why this site suits it (null: it doesn't). */
    interface Style { String name(); String suits(ClaudeEntity g, ServerLevel level, BlockPos anchor); }
    static final List<Style> STYLES = new ArrayList<>(List.of(new Style() {
        public String name() { return "house on the land"; }
        public String suits(ClaudeEntity g, ServerLevel level, BlockPos anchor) { return "a house on the ground by his mine's mouth"; }
    }));
    static Style style(ClaudeEntity g, ServerLevel level) { BlockPos a = anchor(g); for (Style s : STYLES) if (a != null && s.suits(g, level, a) != null) return s; return STYLES.get(0); }

    /** The mine's mouth, where the base is laid out from (null: no mine yet). */
    static BlockPos anchor(ClaudeEntity g) { return g.blueprint != null && !g.blueprint.isEmpty() ? g.blueprint.outside() : g.stairStart; }
    /** The way out of his mine's mouth (null: not known). */
    static Direction mouth(ClaudeEntity g) { return g.blueprint != null && !g.blueprint.isEmpty() ? g.blueprint.segments.get(0).dir.getOpposite() : null; }

    /** The house's place in the plan, in seconds: a yard between its door and his mine's mouth (closer crams the two, farther sprawls), out in front of the mouth rather than behind the mine. why: what it cost for. */
    static double house(ClaudeEntity g, BlockPos door, StringBuilder why) {
        BlockPos a = anchor(g); Direction m = mouth(g); if (a == null) return 0;
        double d = Math.sqrt(door.distSqr(a)), s = 0, lo = w("base.yard_min", 6), hi = w("base.yard_max", 14);
        if (d < lo) { s += (lo - d) * w("base.cram_s", 6); why.append("crammed against the mine's mouth; "); }
        else if (d > hi) { s += (d - hi) * w("base.sprawl_s", 3); why.append("sprawled from the mine; "); }
        else why.append("a yard of ").append(Math.round(d)).append(" to the mine's mouth; ");
        if (m != null && d > 0) { double front = ((door.getX() - a.getX()) * m.getStepX() + (door.getZ() - a.getZ()) * m.getStepZ()) / d; if (front < 0) { s += -front * w("base.behind_s", 20); why.append("behind the mine's mouth; "); } else why.append("out in front of the mouth; "); }
        return s;
    }
    /** The farm's place: at the house's back or side, not in its front yard; toward water (its bucket and the soil's wet); never across a walk between his builds. */
    /** The water sources at the surface round c (a column's top): found once per choice, read by every site it weighs. */
    static List<BlockPos> waters(ServerLevel level, BlockPos c, int r) {
        List<BlockPos> out = new ArrayList<>();
        for (int x = c.getX() - r; x <= c.getX() + r; x += 2) for (int z = c.getZ() - r; z <= c.getZ() + r; z += 2) { BlockPos t = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z); if (level.getFluidState(t).isSource() && level.getFluidState(t).is(net.minecraft.tags.FluidTags.WATER)) out.add(t); }
        return out;
    }
    static double farm(ClaudeEntity g, ServerLevel level, FarmBlueprint f, List<BlockPos> waters, StringBuilder why) {
        double s = 0; BlockPos c = f.centre();
        if (g.house != null) { BlockPos hc = g.house.centre(); double d = Math.sqrt(c.distSqr(hc)); Direction fr = g.house.facing;
            double front = d < 1 ? 0 : ((c.getX() - hc.getX()) * fr.getStepX() + (c.getZ() - hc.getZ()) * fr.getStepZ()) / d;
            if (front > 0.5) { s += w("base.farm_front_s", 30); why.append("in the house's front yard; "); } else why.append(front < -0.5 ? "behind the house; " : "beside the house; "); }
        BlockPos water = null; double wd = Double.MAX_VALUE; for (BlockPos q : waters) { double d = q.distSqr(c); if (d < wd) { wd = d; water = q; } }
        if (water != null) { double d = Math.sqrt(wd); s += d * w("base.farm_water_w", 0.5); why.append("water ").append(Math.round(d)).append(" off; "); } else s += 20 * w("base.farm_water_w", 0.5);
        for (BlockPos q : f.cells().keySet()) if (inWalk(g, level, q, 1)) { s += w("base.walkline_s", 40); why.append("across a walk; "); break; }
        return s;
    }
    /** The portal's place: off the walk between his house and mine (on it, it's in the way; far from it, a trek), its opening toward it. */
    static double portal(ClaudeEntity g, BlockPos front, StringBuilder why) {
        if (g.house == null) return 0;
        double s = 0, dd = Math.sqrt(front.distSqr(g.house.outside())); if (dd < 6) { s += (6 - dd) * w("base.portal_door_s", 20); why.append("by his door; "); } // (clear of his door and his mine's mouth: what comes through it isn't at his door, the user 12-15)
        BlockPos a = anchor(g); if (a == null) return s;
        double dm = Math.sqrt(front.distSqr(a)); if (dm < 6) { s += (6 - dm) * w("base.portal_mine_s", 20); why.append("by his mine's mouth; "); }
        return s + walkLine(g, front, why);
    }
    /** The portal's frame (its bottom row from o along `along`, `width` with the frame) in the walk straight out of his door, 10 out: his way out goes round it and what comes through it stands at his door (the user 12-15: clear of his door). In seconds. */
    static double portalDoorWay(ClaudeEntity g, BlockPos o, Direction along, int width, StringBuilder why) {
        if (g.house == null) return 0; BlockPos d = g.house.outside(), far = d.relative(g.house.facing, 10); double min = Double.MAX_VALUE;
        for (int i = 0; i < width; i++) min = Math.min(min, segDist(o.relative(along, i), d, far));
        if (min >= 3) return 0;
        why.append("in the way out of his door; "); return (3 - min) * w("base.portal_doorway_s", 40);
    }
    /** Off the walk between his house and mine: on it, it's in the way; far from it, a trek. */
    private static double walkLine(ClaudeEntity g, BlockPos front, StringBuilder why) {
        double d = segDist(front, g.house.outside(), anchor(g));
        if (d < 3) { why.append("on the walk between his house and mine; "); return (3 - d) * w("base.portal_onwalk_s", 15); }
        if (d > 12) { why.append("far off the walk; "); return (d - 12) * w("base.portal_far_s", 2); }
        why.append("off the walk by ").append(Math.round(d)).append("; "); return 0;
    }
    /** Within r of a walk between his builds: his house's door to his mine's mouth, and to his portal. Groves and farms keep out of these lines. */
    static boolean inWalk(ClaudeEntity g, ServerLevel level, BlockPos p, double r) {
        if (g.house == null) return false; BlockPos door = g.house.outside(), a = anchor(g);
        BlockPos portal = level.dimension() == net.minecraft.world.level.Level.OVERWORLD ? ClaudeLife.hisPortal.get(g.getUUID()) : null;
        return a != null && segDist(p, door, a) <= r || portal != null && segDist(p, door, portal) <= r;
    }
    /** How far p is off the straight walk a-b, across the ground. */
    static double segDist(BlockPos p, BlockPos a, BlockPos b) {
        double ax = a.getX(), az = a.getZ(), bx = b.getX() - ax, bz = b.getZ() - az, px = p.getX() - ax, pz = p.getZ() - az, l = bx * bx + bz * bz;
        double t = l < 1e-6 ? 0 : Math.max(0, Math.min(1, (px * bx + pz * bz) / l)); double dx = px - t * bx, dz = pz - t * bz; return Math.sqrt(dx * dx + dz * dz);
    }
    /** One line for each choice the plan made: the build, where, which way it faces, and the rules that put it there. */
    static void say(ClaudeEntity g, ServerLevel level, String build, BlockPos at, Direction facing, String why) {
        ClaudeMod.LOGGER.info("[Claude base] plan ({}): {} at {}{}: {} (BasePlan)", style(g, level).name(), build, at.toShortString(), facing == null ? "" : " facing " + facing.getName(), why.isEmpty() ? "-" : why.replaceAll(";\\s*$", ""));
    }
}
