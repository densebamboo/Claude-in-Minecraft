package com.claudemod.body;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

/** The cells he has seen in one world, a bit each: all a way of his is made of. */
public final class Seen {
    private final Long2ObjectOpenHashMap<long[]> sections = new Long2ObjectOpenHashMap<>();
    /** was: each section's place and its 64 words, one after the other. */
    Seen(long[] was) { for (int i = 0; i < was.length; i += 65) sections.put(was[i], Arrays.copyOfRange(was, i + 1, i + 65)); }
    long[] save() { long[] out = new long[65 * sections.size()]; int i = 0; for (var s : sections.long2ObjectEntrySet()) { out[i] = s.getLongKey(); System.arraycopy(s.getValue(), 0, out, i + 1, 64); i += 65; } return out; }

    public boolean has(BlockPos p) { return has(p.getX(), p.getY(), p.getZ()); }
    public void add(BlockPos p) { add(p.getX(), p.getY(), p.getZ()); }
    boolean has(int x, int y, int z) { long[] b = sections.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4)); int i = in(x, y, z); return b != null && (b[i >> 6] >>> i & 1) != 0; }
    void add(int x, int y, int z) { int i = in(x, y, z); sections.computeIfAbsent(SectionPos.asLong(x >> 4, y >> 4, z >> 4), k -> new long[64])[i >> 6] |= 1L << i; }
    private static int in(int x, int y, int z) { return (y & 15) << 8 | (z & 15) << 4 | x & 15; }
}
