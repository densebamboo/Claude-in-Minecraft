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
    static final Act ACT = new Act("shut_in", "Close yourself in right where you are, at once, whatever your hands are on: blocks round you, or a hole with a lid, from what's on you and what you dig up. If something would be at you, or shoot you dead, before it's closed, your body gets away from it first. By hand in stone it takes 8 s a block: when it's long, you hear at once how long. You stay in there till you do something else.",
        "{\"type\":\"object\",\"properties\":{}}", (m, in) -> new Shut());

    private BlockPos in, at; private Move now; private Walk off, shore; private int ran, waits, swam, since = -1; private double takes, said; private String no, why, none; private Mob first, near, bow; private boolean dug, hides, tight, told, dares;

    @Override public boolean stays() { return true; }
    @Override public String now() { return off != null ? "getting away from what's after you, to shut yourself in" : "shutting yourself in" + (now == null ? "" : ", " + now.now()); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (since < 0) since = g.tickCount; Reflex r = Body.of(g).reflex;
        if (g.tickCount - since > (in == null ? 400 : takes * 1.5 + 200)) { since = g.tickCount; Body.tell(g, "You're not shut in yet, it takes longer than it looked: " + (no != null ? no : g.onGround() ? now() : "you have no ground under you") + ". You go on.", true); } // (first of all: afloat he got no further than the ground he hadn't, 55 s without a word, 12-23 09:06)
        if (in != null && off == null) { Vec3 d = Vec3.atBottomCenterOf(in).subtract(g.position()).subtract(g.getDeltaMovement().scale(1.2)); if (d.horizontalDistance() > 0.1) k.walk = new Vec3(d.x, 0, d.z); } // (at the edge of his cell he hung on the next block over the hole he had dug, or slid on and began again)
        List<Mob> bows = in == null ? List.of() : bows(g); if (!bows.isEmpty() && !dares && now instanceof Dig) now = null; // (not only between two blocks: one of stone is 8 s by hand)
        if (now != null) { End e = now.tick(g, k); if (e == null) return null; dug |= e.ok() && now instanceof Dig; if (!e.ok()) no = e.says(); else if (now instanceof Place) Body.of(g).set.put(at, g.level().getBlockState(at).getBlock()); now = null; }
        if (shore != null || !g.onGround() && off == null && (g.isInWater() || g.onClimbable())) return afloat(g, k);
        if (!g.onGround()) return off != null ? away(g, k) : null;
        BlockPos feet = g.blockPosition(); if (open(g, feet.below())) feet = g.getOnPos().above(); /* (at the rim: over the drop, and what bears him is the block beside) */ boolean here = in != null && Vec3.atBottomCenterOf(in).subtract(g.position()).horizontalDistance() < 1; if (here) feet = in.atY(feet.getY()); List<Mob> all = r.onHim(24), on = all.stream().filter(m -> !r.shoots(m)).sorted(Comparator.comparingDouble(g::distanceToSqr)).toList(); near = on.isEmpty() ? null : on.get(0); first = near == null && !all.isEmpty() ? all.get(0) : near; bow = all.stream().filter(r::shoots).min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null); boolean fresh = !here || in.getY() > feet.getY();
        if (fresh) { in = plan(g, feet); dug = false; since = g.tickCount; bows = in == null ? List.of() : bows(g); if (off == null) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] shut in from {}: feet at {}, {} ticks, the nearest {} (Shut.tick)", Job.xyz(feet), in == null ? "nowhere" : Job.xyz(in), Math.round(takes), near == null ? "none" : near.getType().toShortString() + " " + Math.round(near.distanceTo(g))); }
        // on him before it's closed: off from it first, till there's time for it
        double need = near == null || in == null ? 0 : 2 + left(g, near) * Math.pow(near.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16;
        String cost = "about " + Math.round(takes / 20) + " s here: " + why, eyes = bows.stream().map(m -> m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " " + Math.round(m.distanceTo(g)) + " off").collect(Collectors.joining(", "));
        if (ran < 300 && (!bows.isEmpty() || off != null && hides || near != null && (in == null || (fresh || off != null) && near.distanceTo(g) < need))) {
            if (!bows.isEmpty() && !told) { told = true; Body.tell(g, "Shutting yourself in takes " + cost + ". You'd be shot dead before that (" + eyes + "), so you get out of their sight first.", true); }
            if (off == null || !bows.isEmpty() && !hides) { hides = !bows.isEmpty(); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] shut in, first away from here: {} ({}), {} health, {} of {} ticks left (Shut.tick)", hides ? eyes : near == null ? "none" : near.getType().toShortString() + " " + Math.round(near.distanceTo(g)), bows.stream().map(m -> r.arrows(m, left(g, m)) + " x " + r.hurts(m)).collect(Collectors.joining(", ")), g.getHealth(), Math.round(takes - (g.tickCount - since)), Math.round(takes)); boolean close = tight; List<Mob> shoot = hides ? all.stream().filter(r::shoots).toList() : List.of(); double clear = Math.max(8, need + 1); off = new Walk(first::blockPosition, (hides ? 24 : clear) + 5, v -> on.stream().allMatch(m -> !m.isAlive() || v.distanceTo(m.position()) > clear) && r.safe(v, shoot, 24, true) && (close || shoot.stream().allMatch(m -> v.distanceTo(m.position()) > 13)), true, false); off.full = hides ? all : on; }
            in = null; return away(g, k); }
        if (fresh && in != null && bows.isEmpty()) slow(g); off = null; if (bows.stream().anyMatch(m -> left(g, m) > 60) /* (closed within one round of theirs: nothing else is quicker, then) */ && !dares) { dares = true; Body.tell(g, "You found no way out of their sight (" + eyes + "). You're shutting yourself in all the same: " + cost + ", and at the rate they hit you'd be dead before that.", true); }
        if (in == null) return End.cant("you're not shut in: " + none);
        List<BlockPos> sides = new ArrayList<>(); for (Direction d : ways(g)) { BlockPos p = in.relative(d); if (bare(g, p)) sides.add(p.below()); sides.add(p); sides.add(p.above()); } BlockPos lid = in.above(2);
        if (open(g, lid) && !hangs(g, lid)) for (int y = feet.getY(); y <= lid.getY(); y++) sides.add(in.relative(ways(g).get(0)).atY(y));
        boolean waiting = false; for (BlockPos p : sides) if (p.getY() >= feet.getY() && open(g, p)) { if (set(g, p)) return null; waiting = dug || Place.slot(g, Walk::builds) >= 0; } // (nothing on him, and nothing dug that could be on its way to him: no wait)
        if (feet.getY() > in.getY() && (!waiting || waits++ > 20)) { at = feet.below(); now = new Dig(at, null, false).way(); waits = 0; BlockState s = g.level().getBlockState(at); ItemStack t = g.getInventory().getItem(Math.max(0, Dig.tool(g, s, null))); int d = feet.getY() - in.getY(); double one = Dig.ticks(g, s, s.getDestroySpeed(g.level(), at), t); takes = one * d + 12; since = g.tickCount; why = d + " deep, " + each(s, t, one) + blocks(g); slow(g); return null; } // (what's under the first he hadn't seen: stone under dirt)
        sides.add(lid); for (BlockPos p : sides) if (open(g, p)) { if (set(g, p)) return null; waiting = true; }
        if (waiting) return waits++ < 100 ? null : End.cant("you're not shut in, " + Job.xyz(sides.stream().filter(p -> open(g, p)).findFirst().orElse(lid)) + " is still open: " + no);
        String dry = g.mind == null ? null : g.mind.dry(), out = Tools.after(g);
        return End.done("you're shut in at " + Job.xyz(feet) + ", " + sides.stream().map(p -> Way.name(g.level().getBlockState(p))).distinct().collect(Collectors.joining(" and ")) + " round you" + (g.getHealth() >= g.getMaxHealth() ? "" : dry == null ? "; you heal in there" : "; you don't heal in there: " + dry) + (out.isEmpty() ? "" : ". Outside: " + out.substring(6)));
    }
    /** It takes long: he hears it before he's at it, and why. */
    private void slow(ClaudeEntity g) { if (takes > 160 && takes > said + 40) { said = takes; Body.tell(g, "Shutting yourself in takes about " + Math.round(takes / 20) + " s here: " + why + ". You're at it.", true); } }
    private static String each(BlockState s, ItemStack t, double one) { return Way.name(s) + (t.isDamageableItem() ? " with your " + Job.id(t.getItem()) : " by hand") + " takes " + Math.max(1, Math.round(one / 20)) + " s a block, "; }
    private static String blocks(ClaudeEntity g) { int n = g.getInventory().items.stream().filter(Walk::builds).mapToInt(ItemStack::getCount).sum(); return n + " block" + (n == 1 ? "" : "s") + " on you"; }
    /** In water or on a ladder: first to the nearest spot he knows where he can stand, best with dry ground round it for a hole.
     *  shortcut: no niche dug into the wall of a shaft from the water, no way of his digs from there; when he is found dead in one. */
    private End afloat(ClaudeEntity g, Keys k) {
        if (shore == null) {
            if (swam > 1) return End.cant("you're not shut in: you're " + (g.isInWater() ? "afloat" : "on a ladder") + " at " + Job.xyz(g.blockPosition()) + ", and within 12 blocks there's no ground you know of"); if (swam == 0) since = g.tickCount; in = null; now = null;
            BlockPos from = g.blockPosition(); int wide = swam++ == 0 ? 1 : 0; shore = new Walk(() -> from, 12, v -> { BlockPos p = BlockPos.containing(v.x, v.y + 0.1, v.z); return BlockPos.betweenClosedStream(p.offset(-wide, -wide, -wide), p.offset(wide, 1, wide)).allMatch(q -> g.level().getFluidState(q).isEmpty()) && !g.level().getBlockState(p.below()).getCollisionShape(g.level(), p.below()).isEmpty(); }, true, false).known(true);
        }
        End e = shore.tick(g, k); if (e != null) shore = null; return null;
    }
    private End away(ClaudeEntity g, Keys k) { ran++; since = g.tickCount; End e = off.tick(g, k); if (e != null || ran >= 300) { off = null; if (e == null || !e.ok()) { if (tight || !hides) ran = 300; tight = true; } } return null; } // (13: they come 2.7 a second, also while he runs there, and give up when they haven't seen him for 3, or beyond 16. tight: with no such cover, one they soon come round)
    /** Those that see him and shoot, if they'd have him dead in that many ticks. Closed in 30: nobody, no cover is nearer. (Three skeletons, stone by hand, 24 s in their sight: death 52, 12-23. One, 83 ticks, reckoned at an average of 1.4 arrows, and two landed: death 55.) */
    private List<Mob> bows(ClaudeEntity g) {
        Reflex r = Body.of(g).reflex; List<Mob> l = r.shield() ? List.of() : r.onHim(24).stream().filter(m -> r.shoots(m) && m.hasLineOfSight(g) && left(g, m) > 30).toList();
        return l.stream().mapToDouble(m -> r.hurts(m) * r.arrows(m, left(g, m))).sum() < g.getHealth() + g.getAbsorptionAmount() ? List.of() : l;
    }

    /** The ticks till he's closed off from that one: on his feet where he is, till the sides are up that it shoots or walks in by; with a hole to dig, till all of it is done. */
    private double left(ClaudeEntity g, Mob m) {
        if (in == null || g.blockPosition().getY() > in.getY() || m.getY() > g.getY() + 3) return takes - (g.tickCount - since); double t = 0, last = 0; boolean bow = Body.of(g).reflex.shoots(m); Vec3 to = m.position().subtract(Vec3.atBottomCenterOf(in)).multiply(1, 0, 1).normalize();
        for (Direction d : ways(g)) { BlockPos p = in.relative(d); boolean bare = bare(g, p); double c = (bare ? 10 : 0) + (open(g, p) ? 6 : 0) + (open(g, p.above()) ? 6 : 0); t += c; if (c > 0 && (bow ? to.dot(Vec3.atLowerCornerOf(d.getNormal())) > 0.38 : !bare)) last = t; }
        return last;
    }
    /** A side over a drop: nothing to set its block against but one under it, and that he sets from the edge. */
    private static boolean bare(ClaudeEntity g, BlockPos p) { return open(g, p) && Direction.stream().allMatch(d -> d == Direction.UP || open(g, p.relative(d))); }

    /** Where his feet are to be: here, or up to three down. By the ticks it takes, of those he has the blocks for; null: none. */
    private BlockPos plan(ClaudeEntity g, BlockPos feet) {
        int have = g.getInventory().items.stream().filter(Walk::builds).mapToInt(ItemStack::getCount).sum(); double dig = 0, slow = 0; String what = "", deep = ""; BlockPos best = null; int few = 99; takes = 60; double least = 1e9; BlockState top = g.level().getBlockState(feet.below());
        for (int d = 0; d < 4; d++) {
            BlockPos f = feet.below(d), lid = f.above(2); if (d > 0) { BlockState s = Way.seen(g, f) ? g.level().getBlockState(f) : top; float hard = s.getDestroySpeed(g.level(), f); String stays = Owners.stays(g, f); if (hard < 0 || open(g, f) || stays != null) { deep = open(g, f) ? d == 1 ? "you have nothing under you" : "the ground under you is " + (d == 2 ? "one block" : "two blocks") + " thick" : "the " + Way.name(s) + " under you " + (stays == null ? "can't be dug" : "is " + stays); break; } ItemStack t = g.getInventory().getItem(Math.max(0, Dig.tool(g, s, null))); double one = Dig.ticks(g, s, hard, t); dig += one; if (one > slow) { slow = one; what = each(s, t, one); } if (Dig.gets(s, t) && !(s.getBlock() instanceof net.minecraft.world.level.block.Fallable)) have++; }
            if (open(g, f.below())) continue; int n = d > 2 /* (he digs through it) */ || open(g, lid) ? hangs(g, lid) ? 1 : 2 : 0; double more = n == 2 && d == 0 ? 6 : 0; // (over his head with nothing beside it: one more on a side, set in a jump)
            boolean wet = !g.level().getFluidState(lid).isEmpty(); for (Direction w : Direction.Plane.HORIZONTAL) for (int y = 0; y < 2; y++) { BlockPos p = f.relative(w).above(y); if (open(g, p)) n++; if (y == 0 && bare(g, p)) { n++; more += 4; } wet |= d > 0 && !g.level().getFluidState(p).isEmpty(); }
            if (wet) deep = "water or lava would run in"; else few = Math.min(few, n);
            if (n <= have && !wet && dig + 6 * n + more < least) { least = takes = dig + 6 * n + more; best = f; why = (d == 0 ? n + " to set, " : d + " deep, " + what) + blocks(g); }
        }
        none = few == 99 ? deep.isEmpty() ? "there's no ground to stand on here" : deep : "it takes " + few + " block" + (few == 1 ? "" : "s") + " here and you have " + (have == 0 ? "none" : have) + (deep.isEmpty() ? "" : ", and " + deep);
        return best;
    }
    /** The four sides, the one they come from first; while one walks at him, those over a drop last, the one shot at before the others. */
    private List<Direction> ways(ClaudeEntity g) { return Direction.Plane.HORIZONTAL.stream().sorted(Comparator.comparing((Direction d) -> near != null && bare(g, in.relative(d))).thenComparingDouble(d -> { Mob m = near != null && bow != null && bare(g, in.relative(d)) ? bow : first; return -(m == null ? g.getLookAngle() : m.position().subtract(g.position())).dot(Vec3.atLowerCornerOf(d.getNormal())); })).toList(); }
    /** The cells he's closed in with; null: he isn't. */
    static java.util.Set<BlockPos> closed(ClaudeEntity g) {
        var in = new java.util.HashSet<BlockPos>(); var next = new java.util.ArrayDeque<>(List.of(g.blockPosition()));
        while (!next.isEmpty()) { BlockPos p = next.poll(); if (!g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty() || !in.add(p)) continue; if (in.size() > 24) return null; for (Direction d : Direction.values()) next.add(p.relative(d)); }
        return in;
    }
    /** What goes through there gets at him. In rock he hasn't seen into, he takes it that nothing does. */
    private static boolean open(ClaudeEntity g, BlockPos p) { return (p.closerToCenterThan(g.position(), 3) && !g.level().getBlockState(p).isSuffocating(g.level(), p) || Way.seen(g, p)) && g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); }
    private static boolean hangs(ClaudeEntity g, BlockPos lid) { return Direction.stream().anyMatch(d -> d != Direction.DOWN && !open(g, lid.relative(d))); }
    /** A block into that cell, the cheapest on him; false: not now, and why. */
    private boolean set(ClaudeEntity g, BlockPos p) {
        int slot = Walk.block(g); if (slot < 0) { no = "there's no block on you for it"; return false; }
        var by = Place.in(g, p); if (by != null) { no = "the " + by.getName().getString() + " is standing in it"; return false; }
        ItemStack t = g.getInventory().getItem(slot); BlockPos cell = in.atY(g.blockPosition().getY()); if (Place.click(g, g.getEyePosition(), p, t, s -> true) == null && Place.stretch(g, cell, p, t, s -> true) == null) { no = "there's nothing in your reach to set a block against there"; return false; }
        at = p; now = new Place(p, (BlockItem) t.getItem(), s -> true, Job.id(t.getItem()), true).from(cell); return true;
    }
}
