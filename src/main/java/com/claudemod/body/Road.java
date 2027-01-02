package com.claudemod.body;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import com.claudemod.entity.ClaudeEntity;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A way for a creature that carries him: as wide and as high as it is, up what it steps or jumps up, down what it falls for nothing. Over what he has seen; what he hasn't is open and level for all he knows, and he looks again as he sees more.
 * shortcut: no ditch is leapt in the middle of a way (Ride does that, straight ahead), and no gate is opened from the saddle: he's told it's in the way.
 */
final class Road {
    /** Where its middle comes to. jumps: up there only by its jump. rim: half over a deep drop or deep water. */
    static final class Spot {
        final double x, y, z; Spot from; double cost, left; boolean jumps, done, blind, murky, rim;
        Spot(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
        Vec3 at() { return new Vec3(x, y, z); }
    }
    /** So far ahead at once: then he looks again from there. */
    private static final double FAR = 48;
    private final Way w; private final Entity v; private final Vec3 to; private final double within, wide, step, leap, safe, mid; /** How high his own head is over its feet, up there. */ private final double head;
    /** The cells it takes across, and up. */ final int across, up;
    private final Long2BooleanOpenHashMap seen = new Long2BooleanOpenHashMap(); private final Long2ObjectOpenHashMap<Spot> all = new Long2ObjectOpenHashMap<>();
    private final PriorityQueue<Spot> open = new PriorityQueue<>((a, b) -> Double.compare(a.cost + 1.2 * a.left, b.cost + 1.2 * b.left)); private double first = 1e9;
    /** Where the way ends once `run` is over; null: there's none, and `near` is as near as it gets. */ Spot end, near; /** And where he comes to what he hasn't seen yet, the handiest for a look round the corner. */ Spot look;
    /** What `stands` met: what was in the way; that it went down too deep, or into something that harms; water over its back. */ BlockPos why; boolean falls, deep, blind; /** Half of it over a deep drop or deep water: a step beside and it's in. hole: no ground there, and how far down he doesn't see yet (along a way he goes up to it at a walk; riding straight there he may leap it). */ private boolean brink, hole; /** And how high it stood at the end of `free`, and whether some of that he hasn't seen. */ double last; boolean dim; /** Half over a drop or deep water somewhere on it: no corner to cut. */ boolean rim;
    /** Corners he has been to for a look: once each. */ private final List<Vec3> looked;
    /** At whatever height: he only said where on the map. */ private final boolean any; /** Columns it can't go down, seen from their edge. */ private final it.unimi.dsi.fastutil.longs.LongSet shut;

    Road(ClaudeEntity g, Entity v, Vec3 to, double within, boolean any, boolean low, it.unimi.dsi.fastutil.longs.LongSet shut, List<Vec3> looked) { this.any = any; this.shut = shut; this.looked = looked;
        w = new Way(g); this.v = v; this.to = to; this.within = within; across = Math.max(1, Mth.ceil(v.getBbWidth() - 0.05)); head = Math.max(v.getBbHeight(), g.getVehicle() == v ? v.getPassengerRidingPosition(g).y - v.getY() - g.getVehicleAttachmentPoint(v).y + g.getEyeHeight() + 0.1 : 0) /* (not where his eyes are now: in a fall he's a tick behind it) */; up = Mth.ceil(head); mid = across % 2 == 0 ? 0 : 0.5; wide = Math.max(v.getBbWidth() - 0.02, Math.min(v.getBbWidth() + 0.3, across - 0.02));
        step = v.maxUpStep(); safe = Ride.safe(v); double h = 0; if (!low && Ride.jumps(v)) for (double y = ((LivingEntity) v).getAttributeValue(Attributes.JUMP_STRENGTH); y > 0; y = (y - 0.08) * 0.98 * 0.98) h += y; leap = h - 0.3;
    }
    private boolean seen(int x, int y, int z) { long k = BlockPos.asLong(x, y, z); if (!seen.containsKey(k)) seen.put(k, w.seen(x, y, z)); return seen.get(k); }

    /** The same spot is asked for from each side of it: once is enough. */
    private record Ask(double x, double z, float y, boolean leap) {} private record Said(double y, boolean falls, boolean deep, boolean blind, boolean brink, boolean hole) {} private final java.util.HashMap<Ask, Said> said = new java.util.HashMap<>();
    private double there(double x, double z, double y, boolean leap) {
        Ask a = new Ask(x, z, (float) y, leap); Said s = said.get(a); if (s == null) { double f = stands(x, z, y, leap ? this.leap : step, wide); said.put(a, s = new Said(f, falls, deep, blind, brink, hole)); } falls = s.falls; deep = s.deep; blind = s.blind; brink = s.brink; hole = s.hole; return s.y;
    }
    /** How high it stands with its middle there, coming from y; NaN: it doesn't fit, or falls. */
    private double stands(double x, double z, double y, double climb, double wide) {
        boolean off = false; double r = wide / 2 - 1e-4, q = Math.min(r, v.getBbWidth() / 2 - 0.01) /* (what it stands on is under itself; the room beside it is only room) */, top = y + climb + 0.01, f = -1e9; boolean wet = false, gap = false; BlockPos on = null, under = null, pool = null; double low = 1e9; why = null; falls = deep = blind = brink = hole = false;
        int x0 = Mth.floor(x - r), x1 = Mth.floor(x + r), z0 = Mth.floor(z - r), z1 = Mth.floor(z + r);
        for (int a = Mth.floor(x - q); a <= Mth.floor(x + q); a++) for (int b = Mth.floor(z - q); b <= Mth.floor(z + q); b++) { int w0 = -9999, un = 0; double in = -1e9; for (int c = Mth.floor(top); c >= Mth.floor(y - safe) - 1; c--) {
            if (!(un < 2 ? seen(a, c, b) : w.body.seen.has(a, c, b))) { if (c < y) { un++; /* (two under one another out of his sight: he looks no deeper there, that's four rays a cell. What he knows he knows) */ blind = true; if (shut.contains(BlockPos.asLong(a, 0, b))) break; } continue; } BlockPos p = new BlockPos(a, c, b); BlockState s = w.state(p); double h = -1e9; if (s.getFluidState().is(FluidTags.WATER) && !carries(s)) { wet = true; if (pool == null) pool = p; if (under == null && v.position().distanceToSqr(x, y, z) < 12 && !seen(a, c - 1, b)) under = p; /* (from the bank he'd see the bottom if it weren't deep) */ if (w0 == -9999) w0 = c; if (w0 + 0.9 - c > head - 0.1) under = p; }
            if (carries(s)) h = c + 0.5; else if (!s.isAir()) for (AABB i : s.getCollisionShape(w.l, p).toAabbs()) if (c + i.maxY <= top && over(i, a, b, x, z, q)) h = Math.max(h, c + i.maxY);
            gap |= h < -1e8 && c == Mth.floor(y - 0.01); if (h > f) { f = h; on = p; } if (h > -1e9) { in = h; deep |= holds(s, p); break; }
        } if (w0 != -9999 && w0 + 0.9 - in > head - 0.1) brink = true; if (!blind) low = Math.min(low, in); off |= un == 0 && in < y - safe - 0.01 && a == Mth.floor(x) && b == Mth.floor(z); }
        if (f - low > Math.min(safe, 4)) brink = true;
        if (blind && f < y - 1 && !(shut.contains(BlockPos.asLong(Mth.floor(x), 0, Mth.floor(z))))) { if (under != null && v.dismountsUnderwater()) { why = under; deep = false; return Double.NaN; } f = y; on = null; deep |= wet; why = pool; hole = gap; /* (a lake, its bottom not seen: no ground to ride on) */ } if (f < y - safe - 0.01) { why = under; falls = under == null; /* (a lake is no ditch: into that it isn't to leap) */ return Double.NaN; }
        if (off) { falls = under == null; why = under; return Double.NaN; } /* (its middle over the drop: there Ride holds it, whatever its feet still stand on. He found that same way again and again, held each time, 26 s on a wall) */
        if (on != null && harms(w.state(on))) { why = on; falls = true; return Double.NaN; }
        double hi = Math.max(f, y); // (down a step under a low branch: it drops only once it's all over the edge, its back in the leaves till then)
        for (int a = x0; a <= x1; a++) for (int b = z0; b <= z1; b++) for (int c = Mth.floor(f + 0.01); c < hi + head - 0.01; c++) {
            if (!seen(a, c, b)) continue; BlockPos p = new BlockPos(a, c, b); BlockState s = w.state(p); if (s.isAir()) continue; if (c < f + head - 0.01 && c + 0.9 > f + head - 0.1 && v.dismountsUnderwater() && s.getFluidState().is(FluidTags.WATER) && !carries(s)) { why = p; deep = false; return Double.NaN; } // (with his eyes under he is off it: its feet are on the bottom, it doesn't swim with him)
            if (c >= hi + v.getBbHeight()) { if (s.isSuffocating(w.l, p) && over(new AABB(0, 0, 0, 1, 1, 1), a, b, x, z, 0.3)) { why = p; return Double.NaN; } continue; } // (up there only his head, and only what chokes him: through leaves he rides)
            if (harms(s)) { why = p; falls = true; return Double.NaN; }
            if (!carries(s)) for (AABB i : s.getCollisionShape(w.l, p).toAabbs()) if (c + i.maxY > f + 0.01 && c + i.minY < hi + v.getBbHeight() - 0.01 && over(i, a, b, x, z, c + i.maxY > f + step + 0.01 ? r : q)) { why = p; return Double.NaN; }
            if (c > f + 0.5 && s.getFluidState().is(FluidTags.WATER)) { deep = true; why = p; }
        }
        deep |= grips(x, f, z, 0.2) != null; return f;
    }
    /** A seat no farther beside it than that, or null: one hoof on it and it sits, and there the ride ends. (No real rail: that has nothing to stand on.) */
    BlockPos grips(double x, double y, double z, double room) {
        double o = v.getBbWidth() / 2 + room; for (BlockPos p : BlockPos.betweenClosed(Mth.floor(x - o), Mth.floor(y - 0.01), Mth.floor(z - o), Mth.floor(x + o), Mth.floor(y + step - 0.01), Mth.floor(z + o))) { BlockState s = w.state(p); if (!s.isAir() && seen(p.getX(), p.getY(), p.getZ()) && s.getBlockPathType(w.l, p, null) == PathType.RAIL && !s.getCollisionShape(w.l, p).isEmpty()) return p.immutable(); } return null;
    }
    private static boolean over(AABB i, int a, int b, double x, double z, double r) { return a + i.maxX > x - r && a + i.minX < x + r && b + i.maxZ > z - r && b + i.minZ < z + r; }
    /** It walks on that: a strider on lava. */
    private boolean carries(BlockState s) { return !s.getFluidState().isEmpty() && v instanceof LivingEntity l && l.canStandOnFluid(s.getFluidState()); }
    /** Its maker tells creatures to keep off it: a seat that takes whatever steps on it, and there the ride ends. */
    private boolean holds(BlockState s, BlockPos p) { var t = s.getBlockPathType(w.l, p, v instanceof Mob m ? m : null); return t != null && !carries(s) && (t == PathType.RAIL || v instanceof Mob m && m.getPathfindingMalus(t) < 0); }
    private boolean harms(BlockState s) { return !carries(s) && w.harms(s); }

    /** Straight from a to b with nothing in its way, nothing it has to jump up and no water it goes under in. */
    boolean free(Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a); int n = Mth.ceil(d.horizontalDistance() / 0.4); double y = last = a.y; falls = dim = rim = false; why = null;
        for (int k = 1; k <= n; k++) { y = stands(a.x + d.x * k / n, a.z + d.z * k / n, y, step, v.getBbWidth() + (k < 3 ? -0.02 : 0.1)); if (Double.isNaN(y) || deep) return false; dim |= blind; rim |= brink; last = y; } // (along a wall it touches it: no room is asked for at once)
        return true;
    }

    /** And it comes out up there where the spot is, not in the gorge under it. (Ground he hadn't seen may be a step off.) */
    boolean leads(Vec3 a, Spot s) { return free(a, s.at()) && Math.abs(last - s.y) < 1.5; }

    /** Spots he had before him and didn't dare ride to: another way first. */ it.unimi.dsi.fastutil.longs.LongSet barred = new it.unimi.dsi.fastutil.longs.LongOpenHashSet(); static long key(double x, double y, double z) { return BlockPos.asLong(Mth.floor(x), Mth.floor(y * 2), Mth.floor(z)); }
    private void add(Spot from, double x, double y, double z, double ticks, boolean jumps) {
        long k = key(x, y, z); double cost = (from == null ? 0 : from.cost) + ticks + (barred.contains(k) ? 60 : 0); Spot s = all.get(k); if (s != null && s.cost <= cost) return;
        s = new Spot(x, y, z); s.blind = from != null && blind; s.rim = brink || hole; s.murky = from != null && blind && deep; s.from = from; s.cost = cost; s.jumps = jumps; s.left = Math.max(level(y) ? 0 : Math.abs(to.y - y) - 2, Math.hypot(to.x - x, to.z - z) - within); all.put(k, s); open.add(s); if (from == null) first = Math.min(first, s.left);
    }
    /** As high as where he wants to: right under it he isn't there. */
    boolean level(double y) { return any || Math.abs(to.y - y) <= 2.5; }
    private void begin() {
        Vec3 p = v.position(); double x = Math.round(p.x - mid) + mid, z = Math.round(p.z - mid) + mid;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (free(p, new Vec3(x + a, p.y, z + b))) { double y = stands(x + a, z + b, p.y, step, wide); if (!Double.isNaN(y)) add(null, x + a, y, z + b, Math.hypot(x + a - p.x, z + b - p.z), false); }
        if (all.isEmpty()) add(null, x, p.y, z, 0, false); // (pressed in somewhere: out of it as well as it goes)
    }
    private void next(Spot s) {
        boolean[] fits = new boolean[4];
        for (int i = 0; i < 8; i++) {
            int dx = Way.DX[i], dz = Way.DZ[i]; if (i > 3 && !(fits[dx > 0 ? 0 : 1] && fits[dz > 0 ? 2 : 3])) continue;
            double x = s.x + dx, z = s.z + dz, y = there(x, z, s.y, false); boolean jumps = false; fits[Math.min(i, 3)] |= i < 4 && !Double.isNaN(y);
            if (Double.isNaN(y) && !falls && i < 4 && leap > step) { y = there(x, z, s.y, true); jumps = !Double.isNaN(y) && y > s.y + step && room(s, y); if (!jumps) continue; } if (Double.isNaN(y)) continue;
            double fell = s.y - y; if (!jumps && (i > 3 || Math.abs(fell) > 0.01)) { boolean d = deep, b = blind, k = brink, h = hole; if (!free(s.at(), new Vec3(x, y, z)) && !deep) continue; deep |= d; /* (over the corner of a seat is on it) */ blind = b; brink = k; hole = h; } // (on a slope also what's between the two: its tail still under the branch while its front is up. Else the way is shut the moment he's on it)
            add(s, x, y, z, Math.hypot(dx, dz) * (blind ? 2 : 1) + (deep ? 60 : 0) + (brink || hole ? 6 : 0) + (jumps ? 12 : Math.abs(fell) > 0.6 ? 0.5 : 0) + Way.FIELD * Way.treads(w.state(BlockPos.containing(x, y - 0.01, z)), jumps ? 1.25 : fell), jumps);
        }
    }
    /** Room over it to jump that high. */
    private boolean room(Spot s, double y) { return w.l.noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(s.x, s.y + 0.02, s.z).expandTowards(0, y - s.y, 0)); }

    /** That long at it. True: over. */
    boolean run(long ns) {
        long t = System.nanoTime(); try { if (all.isEmpty()) begin();
        for (int k = 1; end == null; k++) {
            Spot s = open.poll(); if (s == null) return true; if (s.done) continue; s.done = true; if (near == null || s.left < near.left) near = s; if (s.blind && !s.from.blind && (look == null || looks(s) < looks(look)) && looked.stream().noneMatch(v -> v.distanceToSqr(s.at()) < 9)) look = s;
            if (s.left <= 0 || first - s.left > FAR) end = s; else if (all.size() > 6000) return true; else next(s);
            if (k % 8 == 0 && System.nanoTime() - t > ns) return end != null;
        }
        return true; } finally { took += System.nanoTime() - t; }
    }
    private long took; String cost() { return all.size() + " spots looked at, " + took / 1000000 + " ms"; }
    private double looks(Spot s) { return s.cost + 2 * Math.hypot(to.x - s.x, to.z - s.z); }
    /** As near as it gets is nearer than here. */
    boolean gains() { return near != null && first - near.left > 3; }
    /** As far as water whose bottom he doesn't see: from the bank he looks into it. */
    static List<Spot> way(Spot end) { List<Spot> l = new ArrayList<>(); for (Spot s = end; s != null; s = s.from) if (s.murky) l.clear(); else l.add(0, s); return l; }
    /** What keeps it from there, straight on from as near as it gets. */
    BlockPos wall() { if (near != null) { free(near.at(), new Vec3(to.x, near.y, to.z)); } return why; }
}
