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
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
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

    /** What he saw in a cell, and what was written on it (a sign), and the tick it changed. about, by the clock on the wall: in `gone` when he was last about there before that (0: never, he saw it from afar; -1: the land did it by itself, that's no news), in `was` when he saw it was another. */
    private record Was(BlockState state, long about, int at, String says) { }
    /** `about` of one that stands there, but no longer as he knew it: come untied, or set up again another way behind his back. */
    static final long STANDS = -2;
    /** Whose click is changing things right now (Keys.click): the block itself or a mod can turn one into another with it, and no event says so. (Main, 12-26: a log he had set and made a casing of was "not by your hand", two hours on) */
    public static ClaudeEntity clicks;
    /** What a sign said that goes right now: its words go before the change comes by here (SignGoesMixin). */
    private static final Map<BlockPos, String> SAID = new HashMap<>();
    public static void goes(BlockPos p, SignBlockEntity s) { SAID.put(p.immutable(), words(s)); }
    private static String words(SignBlockEntity s) { String f = words(s.getFrontText()), b = words(s.getBackText()); return f + (b.isEmpty() ? "" : (f.isEmpty() ? "" : ", ") + "on its back " + b); }
    private static String words(SignText t) { String s = Arrays.stream(t.getMessages(false)).map(Component::getString).filter(x -> !x.isBlank()).collect(Collectors.joining(" / ")); return s.isEmpty() ? "" : "\"" + s + "\""; }
    public static String says(ServerLevel l, BlockPos p) { return l.getBlockEntity(p) instanceof SignBlockEntity b ? words(b) : ""; }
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
    /** The tick something last blew up. */
    private static int blast = -1; static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e) -> { if (e.getLevel() instanceof ServerLevel l) blast = l.getServer().getTickCount(); }); }
    /** What goes under him as he comes down on it: farmland and what grew there, an egg. */
    private static Map<BlockPos, BlockState> trod;
    public static void lands(ClaudeEntity g, Runnable down) {
        clicks = g; trod = new LinkedHashMap<>(); Map<BlockPos, BlockState> t = trod; try { down.run(); } finally { clicks = null; trod = null; } if (t.isEmpty()) return;
        Map<String, Integer> off = new LinkedHashMap<>(), on = new LinkedHashMap<>(); t.forEach((p, s) -> { count(off, s); count(on, g.level().getBlockState(p)); }); Body.tell(g, "Trodden down as you landed, at " + Job.xyz(t.keySet().iterator().next()) + ": " + says("gone ", off) + (on.isEmpty() ? "" : "; " + says("new ", on)) + ".", false);
    }
    /** Every block that changes comes by here, once it has. */
    public static void changed(ServerLevel l, BlockPos p, BlockState old, BlockState now) {
        if (!l.getServer().isSameThread()) return; String gone = SAID.remove(p), says = gone == null ? "" : gone; boolean loose = loose(l, p, old, now); if (same(old, now) && !loose) return;
        if (trod != null) trod.putIfAbsent(p.immutable(), old);
        if (clicks != null && !loose) Body.own(clicks, p, old, now, says); int t = l.getServer().getTickCount(), tick = t == blast ? t - SAW - 1 : t; // (what a blast takes all at once nobody counts as it goes: he's told, as of what went behind his back. Main, 12-26 19:24: 25 of 26 blocks of a tree and the sand under it unsaid, one leaf told, and he called it mended with a log)
        ALL.forEach((id, all) -> { Seen s = all.worlds.get(l.dimension().location()); if (s == null || !s.has(p)) return; if (loose) s.stands(p.immutable(), new Was(old, STANDS, tick, "")); else s.changed(p.immutable(), new Was(old, 0, tick, says), now, clicks != null && clicks.getUUID().equals(id) || Broken.his(l, id, p)); });
    }
    private void changed(BlockPos p, Was old, BlockState now, boolean known) {
        Was g = gone.get(p), s = was.get(p); int tick = old.at; if (s != null && s.about == STANDS) old = was.remove(p); if (g != null) old = g;
        if (known) { gone.remove(p); again(p, now); } else if (g != null && same(g.state, now)) { gone.remove(p); if (!back(g, now)) stands(p, g); } else if (g == null || g.about < 0 && !grows) gone.put(p, new Was(old.state, grows ? -1 : last(p), tick, old.says));
    }
    /** (a blast takes a post and then the rope on it, which has come untied by then: how it was before the first of that is what he saw) */
    private void stands(BlockPos p, Was w) { Was s = was.get(p); if (s == null || s.about != STANDS) was.put(p, new Was(w.state, STANDS, w.at, w.says)); }
    /** It stands, and has lost an arm it doesn't get again by itself. */
    private static boolean loose(ServerLevel l, BlockPos p, BlockState old, BlockState now) { if (!old.is(now.getBlock()) || old.canBeReplaced()) return false; for (Direction d : Direction.Plane.HORIZONTAL) { var arm = PipeBlock.PROPERTY_BY_DIRECTION.get(d); if (old.hasProperty(arm) && old.getValue(arm) && !now.getValue(arm) && tied(l, p, old, arm)) return true; } return false; }
    /** An arm tied on by the side it was clicked from: beside a block of stone a fence has one by itself, this one hasn't. */
    private static boolean tied(ServerLevel l, BlockPos p, BlockState s, Property<?> arm) { return tied(l, p, s, arm, Blocks.STONE.defaultBlockState()); }
    private static boolean tied(ServerLevel l, BlockPos p, BlockState s, Property<?> arm, BlockState by) {
        for (Direction d : Direction.Plane.HORIZONTAL) { var a = PipeBlock.PROPERTY_BY_DIRECTION.get(d); if (!a.equals(arm)) continue; if (!s.getValue(a) || s.getBlock().defaultBlockState().getValue(a)) return false; if (by == null && (by = l.getBlockState(p.relative(d))).canBeReplaced()) return false; BlockState n = s.setValue(a, false).updateShape(d, by, l, p, p.relative(d)); return !n.hasProperty(a) || !n.getValue(a); } return false;
    }
    /** All of it as it was. */
    private static boolean back(Was w, BlockState now) { return w.state.is(now.getBlock()) ? w.state == now && w.says.isEmpty() : same(w.state, now); }
    /** The same block stands there, and not as it was: "id, before .., now ..". Only what a hand decides (Layers.set, a tie, a sign's words); what grows, runs, opens or goes with its neighbours is no change. */
    static String other(ServerLevel l, BlockPos p, BlockState was, String said) {
        BlockState now = l.getBlockState(p); if (!now.is(was.getBlock())) return ""; List<String> then = new ArrayList<>(), is = new ArrayList<>();
        for (Property<?> x : now.getProperties()) if (!now.getValue(x).equals(was.getValue(x)) && (Layers.set(x) || tied(l, p, was, x, null) || tied(l, p, now, x, null) /* (with what's beside it now: if that is gone, that is the news) */)) { then.add(Layers.says(was, x)); is.add(Layers.says(now, x)); }
        String says = says(l, p); if (!said.isEmpty() && !said.equals(says)) { then.add("it said " + said); is.add(says.isEmpty() ? "nothing is written on it" : "it says " + says); }
        return then.isEmpty() ? "" : Knowledge.id(now.getBlock()) + ", before " + String.join(", ", then) + ", now " + String.join(", ", is);
    }
    /** As `other`, for a block his hand broke (Broken). */
    public static String other(ServerLevel l, BlockPos p, BlockState was) { return other(l, p, was, ""); }
    private long last(BlockPos p) { long t = 0; for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) t = Math.max(t, about.get(ChunkPos.asLong((p.getX() >> 4) + x, (p.getZ() >> 4) + z))); return t; }

    private static final int SAW = 40;
    /** So many of them, then the oldest goes: 5 ms at each save, 390 KB in the file, 21 MB (measured 12-25), some 150 h of digging. */
    private static final int MOST = 200_000;
    /** His own hand did that (Broken.changed). */
    void own(BlockPos p, BlockState before, BlockState now, String says) { Was s = was.get(p), first = own.putIfAbsent(p.immutable(), s != null && s.about == STANDS ? was.remove(p) : new Was(before, 0, 0, says)); if (first != null && back(first, now)) own.remove(p); if (own.size() > MOST) own.pollFirstEntry(); }

    /** He put it there himself, where nothing stood. */
    boolean mine(BlockPos p) { Was first = own.get(p); return first != null && first.state.canBeReplaced(); }

    /** Twice a second: what of it he sees now. What changed within the last 2 s (SAW) he saw changing; of the rest he's told, once no more of it has come to his eyes for 2 s. */
    void look(ClaudeEntity g) {
        int t = g.getServer().getTickCount(); if (t % 10 != 0) return; about.put(g.chunkPosition().toLong(), System.currentTimeMillis()); if (gone.isEmpty()) return;
        Way w = new Way(g); int part = 1 + gone.size() / 64, looks = 2000; // (so many a look at most: what's changing right now first of all, the rest in turns)
        for (var i = gone.entrySet().iterator(); i.hasNext(); ) { var e = i.next(); BlockPos p = e.getKey(); boolean fresh = t - e.getValue().at <= SAW, grew = e.getValue().about < 0;
            if ((fresh ? looks-- <= 0 : Math.floorMod(p.hashCode(), part) != t / 10 % part) || news.contains(p) || !w.sees(p.getX(), p.getY(), p.getZ())) continue; Body.of(g).took(p.getX(), p.getY(), p.getZ()); if (fresh || grew) { i.remove(); if (!grew) knows(p, e.getValue(), g.level().getBlockState(p)); } else { news.add(p); newsAt = t; } }
        if (!news.isEmpty() && t - newsAt >= 40) tell(g);
    }
    private void knows(BlockPos p, Was w, BlockState now) { if (!w.state.canBeReplaced()) was.put(p, new Was(w.state, System.currentTimeMillis(), w.at, w.says)); again(p, now); }
    /** The same stands there again, whoever set it: the loss is over. Not all of it as it was: that stays. */
    private void again(BlockPos p, BlockState now) { Was w = was.get(p); if (w == null || !same(w.state, now)) return; was.remove(p); if (!back(w, now)) stands(p, w); }
    /** A line for each place, with its box. */
    private void tell(ClaudeEntity g) {
        List<BlockPos> left = new ArrayList<>(news); news.clear();
        while (!left.isEmpty()) {
            BoundingBox box = new BoundingBox(left.getFirst()); List<BlockPos> here = new ArrayList<>(); for (int n = -1; n < here.size(); ) { n = here.size(); left.removeIf(p -> { if (!box.inflatedBy(4).isInside(p)) return false; box.encapsulate(p); here.add(p); return true; }); }
            Map<String, Integer> off = new LinkedHashMap<>(), on = new LinkedHashMap<>(); long since = Long.MAX_VALUE; boolean his = false; // (a reason to think now only where his own work was; else he reads it with the next thing. The bots' server, 12-28: 489 of 2,439 times one of four was woken it was for this, a cobblestone somebody set in the mine they all dug)
            for (BlockPos p : here) { Was w = gone.get(p); if (w == null || !FarSight.there(g.serverLevel(), p.getX() >> 4, p.getZ() >> 4)) continue; BlockState now = g.level().getBlockState(p); gone.remove(p); knows(p, w, now); since = Math.min(since, w.about); count(off, w.state); count(on, now); his |= mine(p); }
            if (off.isEmpty() && on.isEmpty()) continue; long m = (System.currentTimeMillis() - since) / 60000; BlockPos a = new BlockPos(box.minX(), box.minY(), box.minZ()), b = new BlockPos(box.maxX(), box.maxY(), box.maxZ());
            Body.tell(g, "At " + Job.xyz(a) + (a.equals(b) ? "" : " to " + Job.xyz(b)) + " it's not as you last saw it: " + (since == 0 ? "" : "in the last " + (m < 1 ? "minute" : m < 120 ? m + " min" : m / 60 + " h") + " ") + says("gone ", off) + (off.isEmpty() || on.isEmpty() ? "" : "; ") + says("new ", on) + "." + (off.isEmpty() ? "" : " `look` at that box tells what stood where."), his);
        }
    }
    private static void count(Map<String, Integer> n, BlockState s) { if (!s.canBeReplaced() && s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) != DoubleBlockHalf.UPPER && s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) != BedPart.HEAD) n.merge(Knowledge.id(s.getBlock()), 1, Integer::sum); }
    static String says(String how, Map<String, Integer> n) { return n.isEmpty() ? "" : how + n.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(8).map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(", ")) + (n.size() > 8 ? " and " + (n.size() - 8) + " more kinds" : ""); }

    /** What stood in a cell of a box (the i-th, as Picture.cells has them), by its name; other: the same block stands there now, but not as it was. when: he saw it was another by then. own: his own hand changed it. sure: he knows of it already. */
    record Old(int i, BlockPos at, BlockState state, String name, String other, long when, boolean own, boolean sure) { }
    List<Old> before(ServerLevel l, BlockPos a, BlockPos b) {
        int w = b.getX() - a.getX() + 1, d = b.getZ() - a.getZ() + 1; BoundingBox box = BoundingBox.fromCorners(a, b); List<Old> out = new ArrayList<>();
        for (var m : List.of(was, gone, own)) m.forEach((p, s) -> { if (box.isInside(p) && !s.state.canBeReplaced() && !(m == gone && was.containsKey(p))) out.add(new Old(((p.getY() - a.getY()) * d + p.getZ() - a.getZ()) * w + p.getX() - a.getX(), p, s.state,
                Layers.name(s.state, x -> tied(l, p, s.state, x)) + (s.says.isEmpty() ? "" : " saying " + s.says), gone.containsKey(p) || !FarSight.there(l, p) ? "" : other(l, p, s.state, s.says), m == was ? s.about : System.currentTimeMillis(), m == own, m != gone)); });
        return out;
    }

    /** What he last saw in each cell of that box (as Picture.cells has them), in sight now or not; null: he never did, or it's too far off to tell. */
    public BlockState[] kept(ServerLevel l, BlockPos a, BlockPos b) { return kept(l.getChunkSource()::getChunkNow, a, b); }
    BlockState[] kept(BiFunction<Integer, Integer, LevelChunk> land, BlockPos a, BlockPos b) {
        int w = b.getX() - a.getX() + 1, d = b.getZ() - a.getZ() + 1; BlockState[] out = new BlockState[w * d * (b.getY() - a.getY() + 1)]; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(); LevelChunk c = null;
        for (int i = 0; i < out.length; i++) { p.setWithOffset(a, i % w, i / (w * d), i / w % d); if (i % w == 0 || (p.getX() & 15) == 0) c = land.apply(p.getX() >> 4, p.getZ() >> 4); if (!has(p)) continue; Was old = gone.get(p); out[i] = old != null ? old.state : c != null ? c.getBlockState(p) : null; } return out;
    }

    /** What he knows of that box as of now, for another thread to ask. */
    Seen part(BlockPos a, BlockPos b) {
        Seen s = new Seen(new long[0]); BoundingBox box = BoundingBox.fromCorners(a, b); gone.forEach((p, w) -> { if (box.isInside(p)) s.gone.put(p, w); });
        SectionPos.betweenClosedStream(a.getX() >> 4, a.getY() >> 4, a.getZ() >> 4, b.getX() >> 4, b.getY() >> 4, b.getZ() >> 4).mapToLong(SectionPos::asLong).forEach(q -> { long[] v = sections.get(q); if (v != null) s.sections.put(q, v); }); return s;
    }

    /** All but the bits. */
    CompoundTag more() { CompoundTag t = new CompoundTag(); t.put("gone", list(gone)); t.put("was", list(was)); t.put("own", list(own)); t.putLongArray("about", about.long2LongEntrySet().stream().flatMapToLong(e -> java.util.stream.LongStream.of(e.getLongKey(), e.getLongValue())).toArray()); return t; }
    void more(CompoundTag t) { list(t.getList("gone", Tag.TAG_COMPOUND), gone); list(t.getList("was", Tag.TAG_COMPOUND), was); list(t.getList("own", Tag.TAG_COMPOUND), own); long[] a = t.getLongArray("about"); for (int i = 0; i < a.length; i += 2) about.put(a[i], a[i + 1]); }
    private static ListTag list(Map<BlockPos, Was> m) {
        Map<Map.Entry<BlockState, String>, List<Long>> by = new LinkedHashMap<>(); m.forEach((p, w) -> { var l = by.computeIfAbsent(Map.entry(w.state, w.says), s -> new ArrayList<>()); l.add(p.asLong()); l.add(w.about); });
        ListTag out = new ListTag(); by.forEach((s, at) -> { CompoundTag c = new CompoundTag(); c.put("state", NbtUtils.writeBlockState(s.getKey())); if (!s.getValue().isEmpty()) c.putString("says", s.getValue()); c.putLongArray("at", at); out.add(c); }); return out;
    }
    private static void list(ListTag l, Map<BlockPos, Was> to) { for (Tag e : l) { CompoundTag c = (CompoundTag) e; BlockState s = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), c.getCompound("state")); long[] at = c.getLongArray("at"); for (int i = 0; i < at.length; i += 2) to.put(BlockPos.of(at[i]), new Was(s, at[i + 1], -99, c.getString("says"))); } }
}
