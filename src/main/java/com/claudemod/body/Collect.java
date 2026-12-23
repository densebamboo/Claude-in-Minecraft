package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Breaking blocks of a kind and fetching what they give, the nearest first, till that many more are on him: only what he has seen, or sees by the time he looks for the next. */
final class Collect implements Move {
    static final Act ACT = new Act("collect", "Break blocks of a kind and pick up what they give, the nearest you've seen first, till that many more are in your pack. When you've seen no more of them it's over.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"the block, or #a tag for any of a kind: iron_ore, #logs, wheat[age=7]\"},\"count\":{\"type\":\"integer\",\"description\":\"how many more of what comes out of them\"},\"item\":{\"type\":\"string\",\"description\":\"fetch and count only this one of the things they give: flint, wheat_seeds\"}," + Body.THEIRS + "},\"required\":[\"what\",\"count\"]}",
        (m, in) -> {
            String what = Tools.str(in, "what"); Collect c; try { c = new Collect(what, kind(what), in.get("count").getAsInt(), Tools.str(in, "item"), Body.theirs(in)); } catch (CommandSyntaxException e) { return "failed: " + e.getMessage(); }
            return c.near(m.g) != null || c.under != null || !c.left.isEmpty() ? c : "failed: you haven't seen any " + what + ".";
        });

    private final String what, item; private final Predicate<BlockState> is; private final int count; private int began; private final boolean theirs;
    private Map<Item, Integer> had; private final Set<Item> gives = new HashSet<>();
    /** What he's at: a dig of `at`, a step off `under`, the one he stands on, or fetching `thing`. */
    private Move now; private BlockPos at, under; private ItemEntity thing; private boolean dug, told;
    /** What came out and lies there still. */
    private final Set<ItemEntity> lie = new HashSet<>();
    /** What stays, and why. */
    private final Map<BlockPos, String> left = new LinkedHashMap<>(); private final Map<ItemEntity, String> lost = new LinkedHashMap<>();
    private Collect(String what, Predicate<BlockState> is, int count, String item, boolean theirs) { this.what = what; this.is = is; this.count = count; this.item = item; this.theirs = theirs; }

    /** As the game's own commands read it. */
    static Predicate<BlockState> kind(String what) throws CommandSyntaxException {
        return BlockStateParser.parseForTesting(BuiltInRegistries.BLOCK.asLookup(), what.toLowerCase(java.util.Locale.ROOT).replace(' ', '_'), false).map(
            b -> s -> s.is(b.blockState().getBlock()) && b.properties().entrySet().stream().allMatch(e -> s.getValue(e.getKey()).equals(e.getValue())),
            t -> s -> s.is(t.tag()) && t.vagueProperties().entrySet().stream().allMatch(e -> { var p = s.getBlock().getStateDefinition().getProperty(e.getKey()); return p != null && p.getValue(e.getValue()).filter(v -> v.equals(s.getValue(p))).isPresent(); }));
    }
    private boolean counts(Item i) { return item.isEmpty() ? gives.contains(i) : Dig.named(new ItemStack(i), item); }
    private int got(ClaudeEntity g) { return had == null ? 0 : Stacks.on(g).entrySet().stream().filter(e -> counts(e.getKey())).mapToInt(e -> e.getValue() - had.getOrDefault(e.getKey(), 0)).sum(); }

    @Override public String now() { return "collecting " + what + (now == null ? "" : ", " + now.now()); }
    @Override public End soon(ClaudeEntity g) {
        var lies = lie.stream().filter(ItemEntity::isAlive).toList(); int got = got(g), n = lies.stream().mapToInt(i -> i.getItem().getCount()).sum(); var far = lies.stream().max(Comparator.comparingDouble(g::distanceToSqr));
        return new End(got + n + (now instanceof Dig ? 1 : 0) >= count, got + " of " + count + " on you" + far.map(i -> ", " + n + " lying at " + Job.xyz(i.blockPosition())).orElse("") + (now instanceof Dig ? ", the next block at " + Job.xyz(at) : "") + (lost.isEmpty() ? "" : "; " + String.join("; ", lost.values())));
    }
    /** The block he's at, the way to what lies there, and for what's missing after that the pace he has had so far. */
    @Override public double left(ClaudeEntity g) {
        var lies = lie.stream().filter(ItemEntity::isAlive).toList(); int out = got(g) + lies.stream().mapToInt(i -> i.getItem().getCount()).sum(), more = count - out - (now instanceof PickUp ? 0 : 1); double n = now == null ? -1 : now instanceof PickUp ? 0 : now.left(g);
        return n < 0 || more > 0 && out == 0 ? -1 : n + lies.stream().mapToDouble(g::distanceTo).max().orElse(0) * Way.RUN + (more > 0 ? more * (g.tickCount - began) / (double) out : 0);
    }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (had == null) { had = Stacks.on(g); began = g.tickCount; }
        while (true) { // (the next thing begins in the tick the last one ended)
            int got = got(g); if (got >= count) return End.done("");
            if (now instanceof PickUp && thing.distanceTo(g) > 48) now = null;
            if (now != null) { End e = now.tick(g, k); if (e == null) return null; over(g, e); now = null; continue; }
            lie.addAll(Perception.known(g, ItemEntity.class, g.getBoundingBox().inflate(48), i -> counts(i.getItem().getItem()))); lie.forEach(i -> { if (i.distanceTo(g) > 48) lost.putIfAbsent(i, i.getItem().getCount() + " " + Job.id(i.getItem().getItem()) + " fell out of your sight"); }); lie.removeIf(i -> !i.isAlive() || lost.containsKey(i));
            boolean enough = got + lie.stream().mapToInt(i -> i.getItem().getCount()).sum() >= count; BlockPos p = near(g); thing = lie.stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
            if (thing != null && (p == null || (enough || Dig.sight(g, g.getEyePosition(), p) == null) && thing.distanceTo(g) * Way.RUN <= Math.sqrt(p.distToCenterSqr(g.position())) * Way.RUN + ticks(g, p))) { now = new PickUp(thing, theirs, false); continue; } // (all in his reach first; then whichever is sooner his, what lies there or the next)
            if (p != null) { if (full(g)) return End.cant("your pack is full, with " + got + " of the " + count); at = p; now = new Dig(p, null, theirs); continue; }
            if (under != null) { BlockPos u = at = under; now = new Walk(() -> u, 3, v -> !on(v, u), false, theirs); continue; }
            if (dug && !left.isEmpty()) { dug = false; left.clear(); continue; } // (what's gone since may have been in the way)
            return End.cant(got + " of " + count + ", and that's all the " + what + " you've seen" + stays(g, left, is) + (lost.isEmpty() ? "" : ". And " + String.join("; ", lost.values())));
        }
    }
    static double ticks(ClaudeEntity g, BlockPos p) { BlockState s = g.level().getBlockState(p); return Dig.ticks(g, s, s.getDestroySpeed(g.level(), p), g.getInventory().getItem(Dig.tool(g, s, null))); }
    /** That's over: what came out, or why it stays. */
    private void over(ClaudeEntity g, End e) {
        if (!e.ok()) ClaudeMod.LOGGER.info("[Claude body] collect {}: {} at {} not done: {} (Collect.over)", what, now.getClass().getSimpleName(), Job.xyz(now instanceof PickUp ? thing.blockPosition() : at), e.says());
        if (now instanceof PickUp) { if (!e.ok()) lost.put(thing, e.says()); return; }
        if (!e.ok()) { left.put(at, e.says()); return; }
        if (now instanceof Walk) return;
        dug = true; List<ItemEntity> out = Dig.drops(g, at); out.forEach(i -> gives.add(i.getItem().getItem())); out.stream().filter(i -> counts(i.getItem().getItem())).forEach(lie::add);
        if (gives.isEmpty() && !told) { told = true; Body.tell(g, "The " + what + " at " + Job.xyz(at) + " gave nothing. You go on.", true); }
    }
    private boolean full(ClaudeEntity g) { var inv = g.getInventory(); return inv.getFreeSlot() < 0 && !gives.isEmpty() && gives.stream().filter(this::counts).noneMatch(i -> inv.getSlotWithRemainingSpace(new ItemStack(i)) >= 0); }
    /** What of that still stands, by the reason. */
    static String stays(ClaudeEntity g, Map<BlockPos, String> left, Predicate<BlockState> is) {
        var why = left.entrySet().stream().filter(e -> is.test(g.level().getBlockState(e.getKey()))).collect(Collectors.groupingBy(Map.Entry::getValue, LinkedHashMap::new, Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
        return why.isEmpty() ? "" : ". Still standing: " + why.entrySet().stream().limit(3).map(e -> (e.getValue().size() > 1 ? e.getValue().size() + ", the nearest" : "one") + " at " + Job.xyz(e.getValue().stream().min(Comparator.comparingDouble(p -> p.distToCenterSqr(g.position()))).orElseThrow()) + ": " + e.getKey()).collect(Collectors.joining("; ")) + (why.size() > 3 ? "; and " + why.values().stream().skip(3).mapToInt(List::size).sum() + " more" : "");
    }

    // ------------------------------------------------------------------ which one next

    private record Part(LevelChunkSection cells, BlockPos at, double off) { }
    /** The nearest he has seen and may break, or null; the one he stands on is kept for last (`under`), and what has to stay goes to `left`. */
    private BlockPos near(ClaudeEntity g) {
        Way w = new Way(g); under = null;
        BlockPos best = nearest(g, is, p -> { if (left.containsKey(p)) return false; String no = no(g, w, p); if (no != null) { left.put(p, no); return false; } if (on(g.position(), p)) { under = p; return false; } return true; });
        ClaudeMod.LOGGER.info("[Claude body] collect {}: next {} (Collect.near)", what, best == null ? "none" : Job.xyz(best)); return best;
    }
    /** The nearest of a kind he has seen, of those that are `ok`; null: none. */
    static BlockPos nearest(ClaudeEntity g, Predicate<BlockState> is, Predicate<BlockPos> ok) {
        long t = System.nanoTime(); ServerLevel l = g.serverLevel(); Way w = new Way(g); Vec3 eye = g.getEyePosition(); ChunkPos me = new ChunkPos(g.blockPosition()); BlockPos best = null; double most = Double.MAX_VALUE; int looked = 0;
        for (int r = 0; r <= Perception.RENDER / 16 && Math.max(0, r - 1) * 16 < Math.sqrt(most); r++) { // (chunks round him, ring by ring, the parts of a ring by distance; only those with one in them are gone through)
            List<Part> parts = new ArrayList<>(); int ring = r;
            ChunkPos.rangeClosed(me, r).filter(q -> q.getChessboardDistance(me) == ring).forEach(q -> { LevelChunk c = l.getChunkSource().getChunkNow(q.x, q.z); if (c == null) return;
                for (int n = 0; n < c.getSectionsCount(); n++) { LevelChunkSection s = c.getSection(n); if (s.hasOnlyAir() || !s.maybeHas(is)) continue; BlockPos o = q.getBlockAt(0, c.getSectionYFromSectionIndex(n) << 4, 0); parts.add(new Part(s, o, new AABB(Vec3.atLowerCornerOf(o), Vec3.atLowerCornerOf(o.offset(16, 16, 16))).distanceToSqr(eye))); } });
            parts.sort(Comparator.comparingDouble(Part::off));
            for (Part s : parts) { if (s.off > most) break;
                for (int n = 0; n < 4096; n++) { BlockState b = s.cells.getBlockState(n & 15, n >> 8, n >> 4 & 15); if (!is.test(b)) continue;
                    BlockPos p = s.at.offset(n & 15, n >> 8, n >> 4 & 15); double off = p.distToCenterSqr(eye); if (off >= most || !open(l, p)) continue;
                    looked++; if (w.seen(p.getX(), p.getY(), p.getZ()) && ok.test(p)) { best = p; most = off; } }
            }
        }
        long ms = (System.nanoTime() - t) / 1000000; if (ms > 5) ClaudeMod.LOGGER.info("[Claude body] the nearest of a kind he has seen: {}, {} looked at, {} ms (Collect.nearest)", best == null ? "none" : Job.xyz(best), looked, ms); return best;
    }
    static boolean on(Vec3 feet, BlockPos p) { return BlockPos.containing(feet.x, feet.y - 0.1, feet.z).equals(p); }
    /** Not walled in on every side: there's a face of it to see. */
    private static boolean open(ServerLevel l, BlockPos p) { for (Direction d : Direction.values()) if (!l.getBlockState(p.relative(d)).canOcclude()) return true; return false; }
    private String no(ClaudeEntity g, Way w, BlockPos p) {
        BlockState s = g.level().getBlockState(p); String no = stands(g, w, p, theirs); return no != null ? no : Dig.gets(s, g.getInventory().getItem(Dig.tool(g, s, null))) ? null : "with what's on you it gives nothing";
    }
    /** Why that block had better stay, or null. */
    static String stands(ClaudeEntity g, Way w, BlockPos p, boolean theirs) {
        ServerLevel l = g.serverLevel(); for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if (l.getFluidState(q).is(FluidTags.LAVA) && w.seen(q.getX(), q.getY(), q.getZ())) return "there's lava against it"; }
        String who = theirs ? null : Owners.whose(g, p); return who == null ? null : who + "'s";
    }
}
