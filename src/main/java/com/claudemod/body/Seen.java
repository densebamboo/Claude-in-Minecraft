package com.claudemod.body;

import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.mind.Broken;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** What he has seen in one world: the cells, a bit each (all a way of his is made of). What stands in them the world itself says; only where that changed behind his back, what he saw there is kept. */
public final class Seen {
    /** All he has seen and all he set on his way, world by world. */
    record Kept(Map<ResourceLocation, Seen> worlds, Map<String, Map<BlockPos, Block>> sets) { }
    /** Each of his kind, as long as the server runs, in the game or not (12-24: a crater at home, and he came in 17 s after the one he's with). */
    static final Map<UUID, Kept> ALL = new HashMap<>();

    private final Long2ObjectOpenHashMap<long[]> sections = new Long2ObjectOpenHashMap<>();
    /** was: each section's place and its 64 words, one after the other. */
    Seen(long[] was) { for (int i = 0; i < was.length; i += 65) sections.put(was[i], Arrays.copyOfRange(was, i + 1, i + 65)); }
    long[] save() { long[] out = new long[65 * sections.size()]; int i = 0; for (var s : sections.long2ObjectEntrySet()) { out[i] = s.getLongKey(); System.arraycopy(s.getValue(), 0, out, i + 1, 64); i += 65; } return out; }

    public boolean has(BlockPos p) { return has(p.getX(), p.getY(), p.getZ()); }
    boolean knows(BlockPos p) { return !gone.containsKey(p); }
    public void add(BlockPos p) { add(p.getX(), p.getY(), p.getZ()); }
    boolean has(int x, int y, int z) { long[] b = sections.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4)); int i = in(x, y, z); return b != null && (b[i >> 6] >>> i & 1) != 0; }
    void add(int x, int y, int z) { int i = in(x, y, z); sections.computeIfAbsent(SectionPos.asLong(x >> 4, y >> 4, z >> 4), k -> new long[64])[i >> 6] |= 1L << i; }
    private static int in(int x, int y, int z) { return (y & 15) << 8 | (z & 15) << 4 | x & 15; }

    // ------------------------------------------------------------------ what's another now than he saw it

    /** What he saw in a cell, when he was last about there before it changed (by the clock on the wall; 0: never, he saw it from afar; -1: the land did it by itself, that's no news), and the tick it changed. */
    private record Was(BlockState state, long about, int at) { }
    /** gone: he doesn't know yet. was: he has seen that it's another now, and this stood there before (the last that did: a wall put on the sand and blown up again is a wall). */
    private final Map<BlockPos, Was> gone = new LinkedHashMap<>(), was = new LinkedHashMap<>();
    /** What stood there before his own hand first changed it (nothing counts too: a table he sets and takes back was never there), till it stands there again. (12-24: he took away a thing he had built, and the channel he had dug for it stayed) */
    private final LinkedHashMap<BlockPos, Was> own = new LinkedHashMap<>();
    /** What of `gone` has come to his eyes and he hasn't been told, and the last tick some did. */
    private final Set<BlockPos> news = new LinkedHashSet<>(); private int newsAt;
    /** When he last stood in each chunk. */
    private final Long2LongOpenHashMap about = new Long2LongOpenHashMap();
    /** What the land does by itself right now: grow, wither, melt (AlongMixin). */
    public static boolean grows;

    /** Another block, and not only air for water, grass or snow, or one soil for another (a sheep eats grass). */
    static boolean same(BlockState a, BlockState b) { return a.is(b.getBlock()) || a.canBeReplaced() && b.canBeReplaced() || a.is(BlockTags.DIRT) && b.is(BlockTags.DIRT); }
    /** Every block that changes comes by here, once it has. */
    public static void changed(ServerLevel l, BlockPos p, BlockState old, BlockState now) {
        if (same(old, now) || !l.getServer().isSameThread()) return;
        ALL.forEach((id, all) -> { Seen s = all.worlds.get(l.dimension().location()); if (s != null && s.has(p)) s.changed(p.immutable(), old, now, Broken.his(l, id, p), l.getServer().getTickCount()); });
    }
    private void changed(BlockPos p, BlockState old, BlockState now, boolean known, int tick) {
        Was g = gone.get(p);
        if (known || g != null && same(g.state, now)) gone.remove(p); else if (g == null || g.about < 0 && !grows) gone.put(p, new Was(g == null ? old : g.state, grows ? -1 : last(p), tick));
    }
    private long last(BlockPos p) { long t = 0; for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) t = Math.max(t, about.get(ChunkPos.asLong((p.getX() >> 4) + x, (p.getZ() >> 4) + z))); return t; }

    /** So many of them, then the oldest goes: 5 ms at each save, 390 KB in the file, 21 MB (measured 12-25), some 150 h of digging. */
    private static final int MOST = 200_000;
    /** His own hand did that (Broken.changed). */
    public void own(BlockPos p, BlockState before, BlockState now) { Was first = own.putIfAbsent(p.immutable(), new Was(before, 0, 0)); if (first != null && same(first.state, now)) own.remove(p); if (own.size() > MOST) own.pollFirstEntry(); }

    /** He put it there himself, where nothing stood. */
    boolean mine(BlockPos p) { Was first = own.get(p); return first != null && first.state.canBeReplaced(); }

    /** Twice a second: what of it he sees now. What changed within the last 2 s he saw changing; of the rest he's told, once no more of it has come to his eyes for 2 s. */
    void look(ClaudeEntity g) {
        int t = g.getServer().getTickCount(); if (t % 10 != 0) return; about.put(g.chunkPosition().toLong(), System.currentTimeMillis()); if (gone.isEmpty()) return;
        Way w = new Way(g); int part = 1 + gone.size() / 64, looks = 2000; // (so many a look at most: what's changing right now first of all, the rest in turns)
        for (var i = gone.entrySet().iterator(); i.hasNext(); ) { var e = i.next(); BlockPos p = e.getKey(); boolean fresh = t - e.getValue().at <= 40, grew = e.getValue().about < 0;
            if ((fresh ? looks-- <= 0 : Math.floorMod(p.hashCode(), part) != t / 10 % part) || news.contains(p) || !w.sees(p.getX(), p.getY(), p.getZ())) continue; Body.of(g).took(p.getX(), p.getY(), p.getZ()); if (fresh || grew) { i.remove(); if (!grew) knows(p, e.getValue(), g.level().getBlockState(p)); } else { news.add(p); newsAt = t; } }
        if (!news.isEmpty() && t - newsAt >= 40) tell(g);
    }
    private void knows(BlockPos p, Was w, BlockState now) { if (!w.state.canBeReplaced()) was.put(p, w); if (was.containsKey(p) && same(was.get(p).state, now)) was.remove(p); }
    /** A line for each place, with its box. */
    private void tell(ClaudeEntity g) {
        List<BlockPos> left = new ArrayList<>(news); news.clear();
        while (!left.isEmpty()) {
            BoundingBox box = new BoundingBox(left.getFirst()); List<BlockPos> here = new ArrayList<>(); for (int n = -1; n < here.size(); ) { n = here.size(); left.removeIf(p -> { if (!box.inflatedBy(4).isInside(p)) return false; box.encapsulate(p); here.add(p); return true; }); }
            Map<String, Integer> off = new LinkedHashMap<>(), on = new LinkedHashMap<>(); long since = Long.MAX_VALUE;
            for (BlockPos p : here) { Was w = gone.get(p); if (w == null || !FarSight.there(g.serverLevel(), p.getX() >> 4, p.getZ() >> 4)) continue; BlockState now = g.level().getBlockState(p); gone.remove(p); knows(p, w, now); since = Math.min(since, w.about); count(off, w.state); count(on, now); }
            if (off.isEmpty() && on.isEmpty()) continue; long m = (System.currentTimeMillis() - since) / 60000; BlockPos a = new BlockPos(box.minX(), box.minY(), box.minZ()), b = new BlockPos(box.maxX(), box.maxY(), box.maxZ());
            Body.tell(g, "At " + Job.xyz(a) + (a.equals(b) ? "" : " to " + Job.xyz(b)) + " it's not as you last saw it: " + (since == 0 ? "" : "in the last " + (m < 1 ? "minute" : m < 120 ? m + " min" : m / 60 + " h") + " ") + says("gone ", off) + (off.isEmpty() || on.isEmpty() ? "" : "; ") + says("new ", on) + "." + (off.isEmpty() ? "" : " `look` at that box tells what stood where."), true);
        }
    }
    private static void count(Map<String, Integer> n, BlockState s) { if (!s.canBeReplaced() && s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) != DoubleBlockHalf.UPPER && s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) != BedPart.HEAD) n.merge(Knowledge.id(s.getBlock()), 1, Integer::sum); }
    static String says(String how, Map<String, Integer> n) { return n.isEmpty() ? "" : how + n.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(8).map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(", ")) + (n.size() > 8 ? " and " + (n.size() - 8) + " more kinds" : ""); }

    /** What stood in the cells of that box (as Picture.cells has them) that are another now: those he knows of, those he doesn't, and those his own hand changed. */
    List<BlockState[]> before(BlockPos a, BlockPos b) {
        int w = b.getX() - a.getX() + 1, d = b.getZ() - a.getZ() + 1; BoundingBox box = BoundingBox.fromCorners(a, b);
        return java.util.stream.Stream.of(was, gone, own).map(m -> { BlockState[] out = new BlockState[w * d * (b.getY() - a.getY() + 1)];
            m.forEach((p, s) -> { if (box.isInside(p) && !s.state.canBeReplaced()) out[((p.getY() - a.getY()) * d + p.getZ() - a.getZ()) * w + p.getX() - a.getX()] = s.state; }); return out; }).toList();
    }

    /** What he last saw in each cell of that box (as Picture.cells has them), in sight now or not; null: he never did, or it's too far off to tell. */
    public BlockState[] kept(ServerLevel l, BlockPos a, BlockPos b) {
        int w = b.getX() - a.getX() + 1, d = b.getZ() - a.getZ() + 1; BlockState[] out = new BlockState[w * d * (b.getY() - a.getY() + 1)];
        for (int i = 0; i < out.length; i++) { BlockPos p = a.offset(i % w, i / (w * d), i / w % d); Was old = gone.get(p); if (has(p)) out[i] = old != null ? old.state : FarSight.there(l, p) ? l.getBlockState(p) : null; } return out;
    }

    /** All but the bits. */
    CompoundTag more() { CompoundTag t = new CompoundTag(); t.put("gone", list(gone)); t.put("was", list(was)); t.put("own", list(own)); t.putLongArray("about", about.long2LongEntrySet().stream().flatMapToLong(e -> java.util.stream.LongStream.of(e.getLongKey(), e.getLongValue())).toArray()); return t; }
    void more(CompoundTag t) { list(t.getList("gone", Tag.TAG_COMPOUND), gone); list(t.getList("was", Tag.TAG_COMPOUND), was); list(t.getList("own", Tag.TAG_COMPOUND), own); long[] a = t.getLongArray("about"); for (int i = 0; i < a.length; i += 2) about.put(a[i], a[i + 1]); }
    private static ListTag list(Map<BlockPos, Was> m) {
        Map<BlockState, List<Long>> by = new LinkedHashMap<>(); m.forEach((p, w) -> { var l = by.computeIfAbsent(w.state, s -> new ArrayList<>()); l.add(p.asLong()); l.add(w.about); });
        ListTag out = new ListTag(); by.forEach((s, at) -> { CompoundTag c = new CompoundTag(); c.put("state", NbtUtils.writeBlockState(s)); c.putLongArray("at", at); out.add(c); }); return out;
    }
    private static void list(ListTag l, Map<BlockPos, Was> to) { for (Tag e : l) { CompoundTag c = (CompoundTag) e; BlockState s = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), c.getCompound("state")); long[] at = c.getLongArray("at"); for (int i = 0; i < at.length; i += 2) to.put(BlockPos.of(at[i]), new Was(s, at[i + 1], -99)); } }
}
