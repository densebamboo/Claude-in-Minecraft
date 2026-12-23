package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Shut in right where he is: what's open round him filled, or a hole with a lid on it, whichever is sooner with what he has. */
final class Shut implements Move {
    static final Act ACT = new Act("shut_in", "Close yourself in right where you are, at once, whatever your hands are on: blocks round you, or a hole with a lid, from what's on you and what you dig up. If something would be at you before it's closed, your body gets away from it first. You stay in there till you do something else.",
        "{\"type\":\"object\",\"properties\":{}}", (m, in) -> new Shut());

    private BlockPos in, at; private Move now; private Walk off; private int ran, waits, began = -1; private double takes; private String no; private boolean dug;

    @Override public boolean stays() { return true; }
    @Override public String now() { return off != null ? "getting away from what's after you, to shut yourself in" : "shutting yourself in" + (now == null ? "" : ", " + now.now()); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (began < 0) began = g.tickCount; Reflex r = Body.of(g).reflex;
        if (in != null && off == null) { Vec3 d = Vec3.atBottomCenterOf(in).subtract(g.position()).subtract(g.getDeltaMovement().scale(1.2)); if (d.horizontalDistance() > 0.1) k.walk = new Vec3(d.x, 0, d.z); } // (at the edge of his cell he hung on the next block over the hole he had dug, or slid on and began again)
        if (now != null) { End e = now.tick(g, k); if (e == null) return null; dug |= e.ok() && now instanceof Dig; if (!e.ok()) no = e.says(); else if (now instanceof Place) Body.of(g).set.put(at, g.level().getBlockState(at).getBlock()); now = null; }
        if (!g.onGround()) return off != null ? away(g, k) : null;
        BlockPos feet = g.blockPosition(); boolean here = in != null && Vec3.atBottomCenterOf(in).subtract(g.position()).horizontalDistance() < 1; if (here) feet = in.atY(feet.getY()); List<Mob> all = r.onHim(24), on = all.stream().filter(m -> !r.shoots(m)).sorted(Comparator.comparingDouble(g::distanceToSqr)).toList(); Mob near = on.isEmpty() ? null : on.get(0), first = near == null && !all.isEmpty() ? all.get(0) : near; boolean fresh = !here || in.getY() > feet.getY();
        if (fresh) { in = plan(g, feet); dug = false; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] shut in from {}: feet at {}, {} ticks, the nearest {} (Shut.tick)", Job.xyz(feet), in == null ? "nowhere" : Job.xyz(in), Math.round(takes), near == null ? "none" : near.getType().toShortString() + " " + Math.round(near.distanceTo(g))); }
        // on him before it's closed: off from it first, till there's time for it
        double need = near == null || in == null ? 0 : 2 + takes * Math.pow(near.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16;
        if (near != null && ran < 300 && (in == null || (fresh || off != null) && near.distanceTo(g) < need)) { if (off == null) { double clear = Math.max(8, need + 1); off = new Walk(near::blockPosition, clear + 5, v -> on.stream().allMatch(m -> !m.isAlive() || v.distanceTo(m.position()) > clear), true, false); off.full = on; } in = null; return away(g, k); }
        off = null; if (in == null || g.tickCount - began > 900) return End.cant("you're not shut in: " + (no != null ? no : "it takes more blocks than you have, and there's nothing to dig into here"));
        List<BlockPos> sides = new ArrayList<>(); for (Direction d : ways(g, first)) for (int y = 0; y < 2; y++) sides.add(in.relative(d).above(y)); BlockPos lid = in.above(2);
        if (open(g, lid) && !hangs(g, lid)) for (int y = feet.getY(); y <= lid.getY(); y++) sides.add(in.relative(ways(g, first).get(0)).atY(y));
        boolean waiting = false; for (BlockPos p : sides) if (p.getY() >= feet.getY() && open(g, p)) { if (set(g, p)) return null; waiting = dug || Place.slot(g, Walk::builds) >= 0; } // (nothing on him, and nothing dug that could be on its way to him: no wait)
        if (feet.getY() > in.getY() && (!waiting || waits++ > 20)) { at = feet.below(); now = new Dig(at, null, false); waits = 0; return null; }
        sides.add(lid); for (BlockPos p : sides) if (open(g, p)) { if (set(g, p)) return null; waiting = true; }
        if (waiting) return waits++ < 100 ? null : End.cant("you're not shut in, " + Job.xyz(sides.stream().filter(p -> open(g, p)).findFirst().orElse(lid)) + " is still open: " + no);
        String dry = g.mind == null ? null : g.mind.dry(), out = Tools.after(g);
        return End.done("you're shut in at " + Job.xyz(feet) + ", " + sides.stream().map(p -> Way.name(g.level().getBlockState(p))).distinct().collect(Collectors.joining(" and ")) + " round you" + (g.getHealth() >= g.getMaxHealth() ? "" : dry == null ? "; you heal in there" : "; you don't heal in there: " + dry) + (out.isEmpty() ? "" : ". Outside: " + out.substring(6)));
    }
    private End away(ClaudeEntity g, Keys k) { ran++; End e = off.tick(g, k); if (e != null) { off = null; if (!e.ok()) ran = 300; } return null; }

    /** Where his feet are to be: here, or up to three down. By the ticks it takes, of those he has the blocks for; null: none. */
    private BlockPos plan(ClaudeEntity g, BlockPos feet) {
        int have = g.getInventory().items.stream().filter(Walk::builds).mapToInt(ItemStack::getCount).sum(); double dig = 0; BlockPos best = null; takes = 60; double least = 1e9; BlockState top = g.level().getBlockState(feet.below());
        for (int d = 0; d < 4; d++) {
            BlockPos f = feet.below(d), lid = f.above(2); if (d > 0) { BlockState s = Way.seen(g, f) ? g.level().getBlockState(f) : top; float hard = s.getDestroySpeed(g.level(), f); if (hard < 0 || open(g, f) || Owners.stays(g, f) != null) break; ItemStack t = g.getInventory().getItem(Math.max(0, Dig.tool(g, s, null))); dig += Dig.ticks(g, s, hard, t); if (Dig.gets(s, t) && !(s.getBlock() instanceof net.minecraft.world.level.block.Fallable)) have++; }
            if (open(g, f.below())) continue; int n = d > 2 /* (he digs through it) */ || open(g, lid) ? hangs(g, lid) ? 1 : 2 : 0; if (n == 2 && d == 0) continue; // (over his head with nothing beside it: there's no click for that)
            boolean wet = !g.level().getFluidState(lid).isEmpty(); for (Direction w : Direction.Plane.HORIZONTAL) for (int y = 0; y < 2; y++) { BlockPos p = f.relative(w).above(y); if (open(g, p)) n++; wet |= d > 0 && !g.level().getFluidState(p).isEmpty(); }
            if (n <= have && !wet && dig + 6 * n < least) { least = takes = dig + 6 * n; best = f; }
        }
        return best;
    }
    /** The four sides, the one they come from first. */
    private static List<Direction> ways(ClaudeEntity g, Mob near) { Vec3 to = near == null ? g.getLookAngle() : near.position().subtract(g.position()); return Direction.Plane.HORIZONTAL.stream().sorted(Comparator.comparingDouble(d -> -to.dot(Vec3.atLowerCornerOf(d.getNormal())))).toList(); }
    /** What goes through there gets at him. In rock he hasn't seen into, he takes it that nothing does. */
    private static boolean open(ClaudeEntity g, BlockPos p) { return (p.closerToCenterThan(g.position(), 3) && !g.level().getBlockState(p).isSuffocating(g.level(), p) || Way.seen(g, p)) && g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); }
    private static boolean hangs(ClaudeEntity g, BlockPos lid) { return Direction.stream().anyMatch(d -> d != Direction.DOWN && !open(g, lid.relative(d))); }
    /** A block into that cell, the cheapest on him; false: not now, and why. */
    private boolean set(ClaudeEntity g, BlockPos p) {
        int slot = Place.slot(g, Tunnel::rubble); if (slot < 0) slot = Place.slot(g, Walk::builds); if (slot < 0) { no = "there's no block on you for it"; return false; }
        var by = Place.in(g, p); if (by != null) { no = "the " + by.getName().getString() + " is standing in it"; return false; }
        ItemStack t = g.getInventory().getItem(slot); if (Place.click(g, g.getEyePosition(), p, t, s -> true) == null) { no = "there's nothing in your reach to set a block against there"; return false; }
        at = p; now = new Place(p, (BlockItem) t.getItem(), s -> true, Job.id(t.getItem()), true); return true;
    }
}
