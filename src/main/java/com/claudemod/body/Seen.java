package com.claudemod.body;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.BitSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;

/** The cells he has seen in one world, a bit each: all a way of his is made of. */
public final class Seen {
    private final Long2ObjectOpenHashMap<BitSet> sections = new Long2ObjectOpenHashMap<>();
    Seen(CompoundTag was) { for (String k : was.getAllKeys()) sections.put(Long.parseLong(k), BitSet.valueOf(was.getLongArray(k))); }
    CompoundTag save() { CompoundTag out = new CompoundTag(); sections.forEach((k, b) -> out.putLongArray(Long.toString(k), b.toLongArray())); return out; }

    public boolean has(BlockPos p) { return has(p.getX(), p.getY(), p.getZ()); }
    public void add(BlockPos p) { add(p.getX(), p.getY(), p.getZ()); }
    boolean has(int x, int y, int z) { BitSet b = sections.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4)); return b != null && b.get(in(x, y, z)); }
    void add(int x, int y, int z) { sections.computeIfAbsent(SectionPos.asLong(x >> 4, y >> 4, z >> 4), k -> new BitSet(4096)).set(in(x, y, z)); }
    private static int in(int x, int y, int z) { return (y & 15) << 8 | (z & 15) << 4 | x & 15; }
}
