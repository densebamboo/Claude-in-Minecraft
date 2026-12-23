package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;

/**
 * His atlas: the biomes he has seen and where, and the ground he has covered, per dimension. A player remembers "the warped
 * forest was past the lava lake, north of the portal" and doesn't walk the same ground twice looking for something; the
 * explore skill reads both. What counts as seen is what's in view round him (within 48, at about his height), never the
 * game's map of biomes beyond it.
 */
public final class Atlas {
    private Atlas() {}

    public static final int CELL = 32;   // the coverage grid
    static final int SEEN = 48;          // how far round him a biome counts as seen
    static final int PER_BIOME = 8;      // spots kept per biome (48+ apart)

    static final class Book {
        final Map<String, Map<String, List<BlockPos>>> places = new HashMap<>(); // dim -> biome -> spots
        final Map<String, Set<Long>> covered = new HashMap<>();                  // dim -> grid cells walked
        final Set<Long> looked = new HashSet<>();                                // nether chunks seen over from a leg's end, for a fortress
    }
    private static Map<UUID, Book> books;
    private static Map<UUID, Map<String, List<BlockPos>>> quiet; // dim -> spots of warped forest he judged a poorer bet (shortcut: not saved, a restart forgets them; save with the Book once it matters)
    /** A warped forest he judged a poorer bet than another (its size against the trip): off his list of places to hunt. */
    public static void quiet(ClaudeEntity g, ServerLevel l, BlockPos p) {
        if (quiet == null) quiet = new HashMap<>();
        quiet.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(dim(l), k -> new ArrayList<>()).add(p.immutable());
        ClaudeMod.LOGGER.info("[Claude atlas] the warped forest at {} is a poorer bet than going elsewhere: off the hunt's list (Atlas.quiet)", p.toShortString());
    }
    /** Within 64 of a forest he found quiet. */
    public static boolean quietAt(ClaudeEntity g, ServerLevel l, BlockPos p) {
        if (quiet == null || !quiet.containsKey(g.getUUID())) return false;
        List<BlockPos> q = quiet.get(g.getUUID()).get(dim(l)); if (q == null) return false;
        boolean in = false; for (BlockPos x : q) if (x.distSqr(p) <= 64 * 64) in = true;
        if (!in) return false;
        for (net.minecraft.world.entity.monster.EnderMan e : l.getEntitiesOfClass(net.minecraft.world.entity.monster.EnderMan.class, g.getBoundingBox().inflate(48))) if (Perception.seesNow(g, e)) { // (the verdict was odds; an enderman in sight is the thing itself: live 00:57 11-06, two in view and he set off over a lava lake for "another" forest)
            q.removeIf(x -> x.distSqr(p) <= 64 * 64);
            ClaudeMod.LOGGER.info("[Claude atlas] an enderman in sight at {} ({} off): the warped forest at {} isn't quiet after all, back on the hunt's list (Atlas.quietAt)", e.blockPosition().toShortString(), (int) e.distanceTo(g), p.toShortString());
            return false; }
        return true;
    }
    static Book book(ClaudeEntity g) { if (books == null) books = new HashMap<>(); return books.computeIfAbsent(g.getUUID(), k -> new Book()); }
    public static void reset(ClaudeEntity g) { if (books != null) books.remove(g.getUUID()); }
    public static void coverTest(ClaudeEntity g, ServerLevel l, int x, int z) { book(g).covered.computeIfAbsent(dim(l), k -> new HashSet<>()).add(cell(x, z)); }

    static String dim(ServerLevel l) { return l.dimension().location().getPath(); }
    static long cell(int x, int z) { return ((long) Math.floorDiv(x, CELL) << 32) | (Math.floorDiv(z, CELL) & 0xffffffffL); }

    /** "warped forest", "minecraft:warped_forest", "the warped forest" -> "warped_forest". */
    public static String biomeName(String words) {
        if (words == null) return "";
        String w = words.toLowerCase(java.util.Locale.ROOT).trim().replaceFirst("^(the|a|an)\\s+", "").replace("minecraft:", "").replaceAll("[\\s-]+", "_");
        return w.replaceAll("s$", "").equals("warped_forest") ? "warped_forest" : w;
    }

    /** He has turned all the way round here: the nether chunks he saw over at the height a fortress stands (y 44 to 86 with its towers), from his eyes to the first thing in the way, 96 off at most (the Nether's haze). In the rock, with nothing open but the tunnel behind him, none. */
    static void lookOver(ClaudeEntity g, ServerLevel l) {
        if (l.dimension() != net.minecraft.world.level.Level.NETHER) return;
        var eye = g.getEyePosition(); Set<Long> now = new HashSet<>(); int open = 0;
        for (int k = 0; k < 32; k++) {
            double a = k * Math.PI / 16; var to = new net.minecraft.world.phys.Vec3(eye.x + 96 * Math.cos(a), 60, eye.z + 96 * Math.sin(a));
            var hit = l.clip(new net.minecraft.world.level.ClipContext(eye, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getLocation();
            double n = hit.distanceTo(eye); if (n > 24) open++;
            for (double d = 0; d <= n; d += 8) { var p = eye.add(hit.subtract(eye).scale(d / Math.max(n, 1))); if (p.y >= 44 && p.y <= 86) now.add(net.minecraft.world.level.ChunkPos.asLong(BlockPos.containing(p))); }
        }
        if (open >= 6) book(g).looked.addAll(now);
    }
    static Set<Long> looked(ClaudeEntity g) { return book(g).looked; }
    /** The cells of his grid he has been through in this world ({x, z} in cells). */
    static List<int[]> walked(ClaudeEntity g, ServerLevel l) { return book(g).covered.getOrDefault(dim(l), Set.of()).stream().map(c -> new int[] {(int) (c >> 32), (int) (long) c}).toList(); }

    /** Every 2 s from the hazard layer: his cell is covered; the biomes in view are noted. */
    public static void tick(ClaudeEntity g) {
        if (g.tickCount % 40 != 7 || !(g.level() instanceof ServerLevel l)) return;
        FortressScout.noteDeck(g);
        com.claudemod.director.ClaudeLife.noteAnimals(g, l); // (the herds in his sight: where animals are)
        if (g.tickCount % 200 == 7) for (Perception.Sighting s0 : Perception.landmarks(g)) if ((s0.id().contains("nether_brick") || s0.id().contains("fortress")) && s0.dim() == l.dimension()) note(g, l, "fortress", s0.nearestCell(g.getEyePosition())); // (a fortress seen far off: on his atlas; World 15 23:47 he saw one 94 off and scouted on for another)
        Book b = book(g); String d = dim(l);
        Set<Long> cov = b.covered.computeIfAbsent(d, k -> new HashSet<>());
        if (cov.size() < 20000) cov.add(cell(g.getBlockX(), g.getBlockZ()));
        BlockPos me = g.blockPosition();
        for (int r : new int[] {0, 8, 16, 32, SEEN}) for (int k = 0; k < (r == 0 ? 1 : 8); k++) {
            double a = k * Math.PI / 4;
            BlockPos p = me.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
            if (!l.isLoaded(p)) continue;
            if (r > 0 && !inView(g, l, p)) continue;
            BlockPos st = r == 0 ? me : ground(l, p); if (st == null) continue; // (a spot he can stand on: a biome seen over a lava sea or in the rock is no place to walk to)
            var bk = l.getBiome(st).unwrapKey(); // ponytail: live 13:48, a 1-block warped sliver at an edge put on record, he stood 2 off it in another biome and looped: a patch only, the same biome 4 out all round
            if (!bk.equals(l.getBiome(st.east(4)).unwrapKey()) || !bk.equals(l.getBiome(st.west(4)).unwrapKey()) || !bk.equals(l.getBiome(st.north(4)).unwrapKey()) || !bk.equals(l.getBiome(st.south(4)).unwrapKey())) continue;
            note(g, l, l.getBiome(st).unwrapKey().map(x -> x.location().getPath()).orElse(""), st);
        }
        lookFar(g, l);
    }

    /** The Nether by sight: a look round every 2 s, 48 rays on fresh bearings from his eyes out to the fog line a player sees to there (atlas.nether_sight, 96), each stopped by the first block or the edge of loaded land; standing ground by a hit 12+ off in one biome 4 round is that biome seen there, on his atlas (Atlas.note). He found a forest only by walking into it: 430 out and back in 15 min with one 200 off unseen (live 12-11 World 19); stage 1428. */
    static void lookFar(ClaudeEntity g, ServerLevel l) {
        if (!l.dimensionType().hasCeiling()) return;
        net.minecraft.world.phys.Vec3 eye = g.getEyePosition(); int reach = (int) Weights.w("atlas.nether_sight", 96);
        var rnd = g.getRandom(); for (int k = 0; k < 48; k++) { double pitch = -0.35 + rnd.nextDouble() * 0.8; // a look round: fresh bearings each look, a little down to well up (dy is sin(pitch))
            double a = rnd.nextDouble() * Math.PI * 2, cp = Math.cos(pitch); double dx = Math.cos(a) * cp, dy = Math.sin(pitch), dz = Math.sin(a) * cp; BlockPos hit = null;
            for (int r = 4; r <= reach; r++) { BlockPos q = BlockPos.containing(eye.x + dx * r, eye.y + dy * r, eye.z + dz * r); if (!l.hasChunkAt(q)) break; var qs = l.getBlockState(q); if (!qs.getCollisionShape(l, q).isEmpty() || !l.getFluidState(q).isEmpty()) { hit = q; break; } }
            if (hit == null || hit.distSqr(g.blockPosition()) < 12 * 12 || !l.getFluidState(hit).isEmpty()) continue;
            BlockPos st = ground(l, hit.above()); if (st == null) continue;
            var bk = l.getBiome(st).unwrapKey();
            if (!bk.equals(l.getBiome(st.east(4)).unwrapKey()) || !bk.equals(l.getBiome(st.west(4)).unwrapKey()) || !bk.equals(l.getBiome(st.north(4)).unwrapKey()) || !bk.equals(l.getBiome(st.south(4)).unwrapKey())) continue;
            note(g, l, bk.map(x -> x.location().getPath()).orElse(""), st);
        }
    }
    /** Standing room in that column near its height (8 up to 16 down): a sturdy top, two clear cells, no fluid. */
    static BlockPos ground(ServerLevel l, BlockPos p) {
        for (int dy = 8; dy >= -16; dy--) { BlockPos f = p.above(dy);
            if (!l.getBlockState(f).getCollisionShape(l, f).isEmpty() || !l.getBlockState(f.above()).getCollisionShape(l, f.above()).isEmpty() || !l.getFluidState(f).isEmpty()) continue;
            if (l.getBlockState(f.below()).isFaceSturdy(l, f.below(), net.minecraft.core.Direction.UP) && l.getFluidState(f.below()).isEmpty()) return f.immutable(); }
        return null;
    }

    /** Open air on the line from his eyes to that spot (a wall or the rock between: not seen). */
    static boolean inView(ClaudeEntity g, ServerLevel l, BlockPos p) {
        var eye = g.getEyePosition(); var to = net.minecraft.world.phys.Vec3.atCenterOf(p.above());
        if (!FarSight.there(l, g.blockPosition(), p)) return false;
        var hit = l.clip(new net.minecraft.world.level.ClipContext(eye, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS || hit.getLocation().distanceTo(to) < 6;
    }

    public static void note(ClaudeEntity g, ServerLevel l, String biome, BlockPos p) {
        if (biome.isEmpty()) return;
        List<BlockPos> spots = book(g).places.computeIfAbsent(dim(l), k -> new HashMap<>()).computeIfAbsent(biome, k -> new ArrayList<>());
        for (BlockPos q : spots) if (q.distSqr(p) < SEEN * SEEN) return;
        if (spots.size() >= PER_BIOME) return;
        spots.add(p.immutable());
        ClaudeMod.LOGGER.info("[Claude atlas] {} seen at {} in {} ({} spot(s) of it on record) (Atlas.note)", biome, p.toShortString(), dim(l), spots.size());
    }

    /** Every spot of that biome on his atlas here (not the quiet check: callers price that). */
    public static List<BlockPos> spots(ClaudeEntity g, ServerLevel l, String biome) { var m = book(g).places.get(dim(l)); List<BlockPos> s = m == null ? null : m.get(biome); return s == null ? List.of() : new ArrayList<>(s); }
    /** The nearest spot of that biome he has seen in this world, or null. */
    public static BlockPos find(ClaudeEntity g, ServerLevel l, String biome) {
        var m = book(g).places.get(dim(l)); if (m == null) return null;
        List<BlockPos> spots = m.get(biome); if (spots == null) return null;
        BlockPos best = null; double bd = Double.MAX_VALUE;
        var hk = l.getBiome(g.blockPosition()).unwrapKey(); String here = hk.isPresent() ? hk.get().location().getPath() : ""; // (no lambda: live hotswap)
        boolean isBiome = l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).containsKey(net.minecraft.resources.ResourceLocation.withDefaultNamespace(biome)); // (a fortress is a structure, no biome: underfoot it's always something else, D2D 11-08: 5 of 7 drops were fortresses)
        for (var it = spots.iterator(); isBiome && it.hasNext(); ) { BlockPos q = it.next(); if (!here.equals(biome) && q.distSqr(g.blockPosition()) <= 16) { it.remove(); ClaudeMod.LOGGER.info("[Claude atlas] {} at {}: stood by it and it's {} here, only a sliver: off the record (Atlas.find)", biome, q.toShortString(), here); } }
        for (BlockPos q : spots) { double dd = q.distSqr(g.blockPosition()); if (dd < bd && !quietAt(g, l, q)) { bd = dd; best = q; } }
        return best;
    }

    /** The nearest spot of that biome at least min away, not a quiet one, or null. */
    public static BlockPos findAway(ClaudeEntity g, ServerLevel l, String biome, int min) {
        var m = book(g).places.get(dim(l)); if (m == null || m.get(biome) == null) return null;
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos q : m.get(biome)) { double dd = q.distSqr(g.blockPosition()); if (dd >= min * min && dd < bd && !quietAt(g, l, q)) { bd = dd; best = q; } }
        return best;
    }
    /** "the fortress at -65, 68, 135 (94 off, south-west); ..." nearest first, for his chat and plans. */
    public static String known(ClaudeEntity g, ServerLevel l, String kind) {
        var m = book(g).places.get(dim(l)); if (m == null || !m.containsKey(kind)) return "";
        List<BlockPos> spots = new ArrayList<>(m.get(kind)); spots.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(g.blockPosition())));
        StringBuilder sb = new StringBuilder();
        for (BlockPos q : spots) sb.append(sb.length() == 0 ? "" : "; ").append(q.toShortString()).append(" (").append((int) Math.sqrt(q.distSqr(g.blockPosition()))).append(" off, ").append(Perception.compassOf(net.minecraft.world.phys.Vec3.atCenterOf(q).subtract(g.position()))).append(")");
        return sb.toString();
    }
    /** Ground he has covered in this world (a cell of his grid walked) with its middle within r of p: kept across a relaunch, in his save. */
    public static boolean coveredNear(ClaudeEntity g, ServerLevel l, BlockPos p, int r) {
        Set<Long> c = book(g).covered.get(dim(l)); if (c == null || c.isEmpty()) return false;
        if (r <= 0) return c.contains(cell(p.getX(), p.getZ())); // (the cell p is in)
        for (int cx = Math.floorDiv(p.getX() - r, CELL); cx <= Math.floorDiv(p.getX() + r, CELL); cx++) for (int cz = Math.floorDiv(p.getZ() - r, CELL); cz <= Math.floorDiv(p.getZ() + r, CELL); cz++) {
            if (!c.contains(((long) cx << 32) | (cz & 0xffffffffL))) continue;
            double dx = cx * CELL + CELL / 2.0 - p.getX(), dz = cz * CELL + CELL / 2.0 - p.getZ(); if (dx * dx + dz * dz <= (double) (r + CELL / 2) * (r + CELL / 2)) return true; }
        return false;
    }
    public static int covered(ClaudeEntity g, ServerLevel l) { Set<Long> c = book(g).covered.get(dim(l)); return c == null ? 0 : c.size(); }

    /** The heading with the least ground he's covered along it (48-160 out), sixteen ways round; ties: the one nearest {@code now}. */
    private static final Map<UUID, Object[]> sweep = new HashMap<>(); // {heading, server tick it was set, his x and z at the last ask, asks in a row with no headway}
    /** A search's heading, held like a player's straight line: kept till the way ahead is mostly ground he's covered (4+ of its 8 samples 48-160 out) or atlas.sweep_s (240) has gone by, then the freshest way. Re-picked every leg it turned on the noise of 32-block cells and the fallback sides: 0 <-> 225 deg and back, 12-block legs (live 12-11 World 19). */
    public static double sweepHeading(ClaudeEntity g, ServerLevel l, double now) {
        Object[] sw = sweep.get(g.getUUID()); long tick = l.getGameTime();
        if (sw != null && tick - (long) sw[1] < 20 * Weights.w("atlas.sweep_s", 240)) { double h = (double) sw[0]; Set<Long> cov = book(g).covered.getOrDefault(dim(l), Set.of()); int n = 0;
            for (int r = 48; r <= 160; r += 16) if (cov.contains(cell(g.getBlockX() + (int) (Math.cos(h) * r), g.getBlockZ() + (int) (Math.sin(h) * r)))) n++;
            int stalls = Math.hypot(g.getX() - (double) sw[2], g.getZ() - (double) sw[3]) >= 6 ? 0 : (int) sw[4] + 1; sw[2] = g.getX(); sw[3] = g.getZ(); sw[4] = stalls;
            if (stalls >= 3) { double h2 = freshHeading(g, l, h + 2 * Math.PI / 3); // three legs asked from one spot: that way is shut to him (a drop he won't take, lava, out of blocks on his bridge), so another, a third of a turn round, as a player gives a dead end up (bench 1842 12-11: the held heading asked the same dead bridge end 444 times)
                ClaudeMod.LOGGER.info("[Claude skill] search: no headway {} deg from {} in 3 legs: that way is shut, on {} deg (Atlas.sweepHeading)", (int) Math.toDegrees(h), g.blockPosition().toShortString(), (int) Math.toDegrees(h2));
                sweep.put(g.getUUID(), new Object[] {h2, tick, g.getX(), g.getZ(), 0}); return h2; }
            if (n < 4) return h; }
        double h = freshHeading(g, l, now); sweep.put(g.getUUID(), new Object[] {h, tick, g.getX(), g.getZ(), 0}); return h;
    }
    public static double freshHeading(ClaudeEntity g, ServerLevel l, double now) {
        Set<Long> cov = book(g).covered.getOrDefault(dim(l), Set.of());
        double best = now, bc = Double.MAX_VALUE; double bTurn = Double.MAX_VALUE;
        boolean sweep = l.dimensionType().hasCeiling() && l.getBiome(g.blockPosition()).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST) && !quietAt(g, l, g.blockPosition()); // ponytail: the user 14:15, "mapping out the warped biome and covering as much ground as possible" on the pearl hunt; a flag here, not a new method, for the live hotswap
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8; int n = 0;
            if (sweep) { // a warped forest hunt: near ground, and only ways that stay in the forest
                BlockPos at = FortressScout.alongRay(g, l, a, 20);
                if (at == null || !l.getBiome(at).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST)) n += 100;
                for (int r = 16; r <= 64; r += 8) if (cov.contains(cell(g.getBlockX() + (int) (Math.cos(a) * r), g.getBlockZ() + (int) (Math.sin(a) * r)))) n++;
            } else
            for (int r = 48; r <= 160; r += 16) if (cov.contains(cell(g.getBlockX() + (int) (Math.cos(a) * r), g.getBlockZ() + (int) (Math.sin(a) * r)))) n++;
            double turn = Math.abs(Math.atan2(Math.sin(a - now), Math.cos(a - now)));
            double sc = n + 3 * turn / Math.PI; // (a turn costs: about-face = 3 cells; a cell less on the far side flipped him east-west over the same ground, live 09:49-09:50 review-198)
            if (sc < bc || sc == bc && turn < bTurn) { bc = sc; best = a; bTurn = turn; }
        }
        return best;
    }

    public static CompoundTag save(ClaudeEntity g) {
        Book b = book(g); CompoundTag t = new CompoundTag(); ListTag ps = new ListTag();
        b.places.forEach((d, m) -> m.forEach((bi, spots) -> { CompoundTag c = new CompoundTag(); c.putString("dim", d); c.putString("biome", bi); c.putLongArray("at", spots.stream().mapToLong(BlockPos::asLong).toArray()); ps.add(c); }));
        t.put("places", ps);
        CompoundTag cv = new CompoundTag(); b.covered.forEach((d, s) -> cv.put(d, new LongArrayTag(s.stream().mapToLong(Long::longValue).toArray()))); t.put("covered", cv);
        t.put("looked", new LongArrayTag(b.looked.stream().mapToLong(Long::longValue).toArray()));
        return t;
    }
    public static void load(ClaudeEntity g, CompoundTag t) {
        Book b = book(g); b.places.clear(); b.covered.clear(); b.looked.clear(); for (long l0 : t.getLongArray("looked")) b.looked.add(l0); int n = 0;
        for (Tag x : t.getList("places", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; List<BlockPos> spots = new ArrayList<>(); for (long l0 : c.getLongArray("at")) spots.add(BlockPos.of(l0)); b.places.computeIfAbsent(c.getString("dim"), k -> new HashMap<>()).put(c.getString("biome"), spots); n++; }
        CompoundTag cv = t.getCompound("covered"); for (String d : cv.getAllKeys()) { Set<Long> s = new HashSet<>(); for (long l0 : cv.getLongArray(d)) s.add(l0); b.covered.put(d, s); }
        ClaudeMod.LOGGER.info("[Claude atlas] {} biome record(s) from his saved state (Atlas.load)", n);
    }
}
