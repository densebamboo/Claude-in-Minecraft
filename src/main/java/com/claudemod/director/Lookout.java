package com.claudemod.director;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What he said he's watching for, by name, and his own eyes on the way: one that comes into his sight is told to his mind, once (rr-audit 03:16-03:20 12-22, G26: "call
 * diamonds out if you see em"; his body saw one 22 blocks off and his mind never heard). What to watch for, and what to do about it, is his. Which blocks he has seen and was
 * told of is Mind's memory (kinds, shown), not one of its own.
 */
public final class Lookout {
    private static final int FAR = 24, MANY = 4096, AGAIN = 20 * 60; // (as far as his eyes make out a block, ClaudeLife.canSee; cells of a kind; a mob or person lost from sight this long is news again)
    private record Kind(Set<Block> blocks, Set<EntityType<?>> mobs, Set<Item> items, String person, Map<UUID, Integer> seen, List<BlockPos> far) { }
    private final Map<String, Kind> watched = new LinkedHashMap<>(); // shortcut: gone after a restart, like who he goes along with; save it with him once a watch has to outlive one

    private static String word(String name) { return name.trim().toLowerCase(Locale.ROOT).replace(' ', '_'); }
    /** From now on: every block, mob and item with that word in its name or in a tag of that name ("diamond_ore" is the deepslate one too), or the person called that. Null: nothing is. */
    public String begin(ClaudeEntity g, String name) {
        String w = word(name), one = w.endsWith("s") ? w.substring(0, w.length() - 1) : w; Kind k = null; boolean person = g.getServer().getPlayerList().getPlayers().stream().anyMatch(p -> p != g && p.getGameProfile().getName().equalsIgnoreCase(name.trim()));
        for (String x : List.of(w, one)) if (k == null) { k = new Kind(named(BuiltInRegistries.BLOCK, x), named(BuiltInRegistries.ENTITY_TYPE, x), named(BuiltInRegistries.ITEM, x), person ? name.trim() : "", new HashMap<>(), new ArrayList<>()); if (!person && k.blocks.isEmpty() && k.mobs.isEmpty() && k.items.isEmpty()) k = null; }
        if (k == null) return null; if (cells(g, k) == null) return "You're not watching for " + w + ": there's too much of it all round you to tell one from the next. Give a narrower name.";
        watched.put(w, k); Perception.lookAll(g); if (!k.blocks.isEmpty()) { var b = k.blocks; for (BlockPos q : Hands.seen(g, (ServerLevel) g.level(), s -> b.contains(s.getBlock()), 1)) glimpsed(g.level().getBlockState(q), q); } String now = sighted(g, List.of(k), true);
        return "You're watching for " + w + " from now on" + (now == null ? ", none in sight yet" : "; in sight already: " + now) + ". You're told when " + (now == null ? "one" : "another") + " comes into your sight.";
    }
    /** No longer: that one, or with no name all of them. */
    public String end(String name) { String was = names(), w = word(name); if (w.isEmpty() || w.equals("around")) watched.clear(); else if (watched.remove(w) == null) return "You weren't watching for " + w + (was.isEmpty() ? "." : ", only for " + was + "."); return "You no longer watch for " + (w.isEmpty() || w.equals("around") ? was.isEmpty() ? "anything" : was : w) + "."; }
    public String names() { return String.join(", ", watched.keySet()); }
    /** A block his far sight met (FarSight.scan): one he watches for is news, unless it's more of what he knows of there. */
    public void glimpsed(BlockState s, BlockPos q) { if (!Hands.secondHalf(s)) for (Kind k : watched.values()) if (k.blocks.contains(s.getBlock()) && k.far.stream().noneMatch(p -> p.closerThan(q, 8))) { if (k.far.stream().noneMatch(p -> p.closerThan(q, 32))) met.add(q); k.far.add(q); } }
    private final List<BlockPos> met = new ArrayList<>();
    public boolean wants(Object what) { return watched.values().stream().anyMatch(k -> k.blocks.contains(what) || k.mobs.contains(what)); }
    /** Once a second: what has come into his sight since the last one, or null. */
    public String tick(ClaudeEntity g) { return watched.isEmpty() || g.isSleeping() ? null : sighted(g, watched.values(), false); }

    private static <T> Set<T> named(Registry<T> reg, String w) {
        Set<T> out = new HashSet<>(); if (w.length() < 2) return out;
        if (w.contains(":")) { T one = Knowledge.find(reg, w); if (one != null) out.add(one); return out; }
        for (var e : reg.entrySet()) if (("_" + e.getKey().location().getPath().replace('/', '_') + "_").contains("_" + w + "_")) out.add(e.getValue());
        for (var tag : Knowledge.tags(reg, w)) for (var x : reg.getTagOrEmpty(tag)) out.add(x.value());
        return out;
    }
    /** Whether what the last look found is a find of its own, and no more of a herd he was told of (as with blocks: the same find). A hostile one always is. */
    public boolean fresh;
    private String sighted(ClaudeEntity g, Collection<Kind> kinds, boolean all) {
        Map<String, List<BlockPos>> found = new LinkedHashMap<>(); ServerLevel level = (ServerLevel) g.level(); fresh = false;
        for (Kind k : kinds) { for (BlockPos q : blocks(g, level, k, all)) { fresh = true; found.computeIfAbsent(Knowledge.id(level.getBlockState(q).getBlock()), x -> new ArrayList<>()).add(q); }
            for (Entity e : Perception.known(g, Entity.class, e -> (k.mobs.contains(e.getType()) || e instanceof ItemEntity i && k.items.contains(i.getItem().getItem()) || e instanceof Player p && p.getGameProfile().getName().equalsIgnoreCase(k.person)) && Perception.seesNow(g, e))) {
                Integer last = k.seen.put(e.getUUID(), g.tickCount); if (last != null && g.tickCount - last <= AGAIN) continue;
                fresh |= !(e instanceof net.minecraft.world.entity.Mob) || !e.getType().getCategory().isFriendly() || k.seen.entrySet().stream().noneMatch(s -> !s.getKey().equals(e.getUUID()) && g.tickCount - s.getValue() <= AGAIN && level.getEntity(s.getKey()) instanceof Entity o && o.getType() == e.getType() && o.closerThan(e, 32));
                if (e instanceof net.minecraft.world.entity.Mob) g.mind.catches(e.getType(), Knowledge.id(e.getType()), e.blockPosition(), 64); // (its voice is no news after that)
                found.computeIfAbsent(e instanceof Player p ? p.getGameProfile().getName() : Knowledge.id(e instanceof ItemEntity i ? BuiltInRegistries.ITEM.getKey(i.getItem().getItem()) : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())) + (e instanceof ItemEntity ? " (lying there)" : ""), x -> new ArrayList<>()).add(e.blockPosition()); } }
        met.clear(); if (found.isEmpty()) return null; BlockPos me = g.blockPosition(); List<String> out = new ArrayList<>();
        found.forEach((id, at) -> { at.sort(Comparator.comparingDouble(q -> q.distSqr(me))); out.add(id + " at " + Primitives.xyz(at.get(0)) + " (" + (int) Math.sqrt(at.get(0).distSqr(me)) + " off)" + (at.size() > 1 ? " and " + (at.size() - 1) + " more" : "")); });
        return String.join(", ", out);
    }
    /** The blocks he sees and wasn't told of, none within 3 blocks of one he was (the same find); all: every one in sight. What he sees goes into his mind's memory. */
    private List<BlockPos> blocks(ClaudeEntity g, ServerLevel level, Kind k, boolean all) {
        List<BlockPos> at = cells(g, k); if (at == null) return List.of(); var told = g.mind.shown;
        List<BlockPos> now = at.stream().filter(q -> all || !told.contains(q.asLong())).filter(q -> level.getBlockState(q).getBlock() instanceof LiquidBlock ? Perception.seesFluid(g, level, q) : ClaudeLife.canSee(g, level, q)).sorted(Comparator.comparingDouble(q -> -q.distSqr(g.blockPosition()))).toList();
        List<BlockPos> fresh = now.stream().filter(q -> all || BlockPos.betweenClosedStream(q.offset(-3, -3, -3), q.offset(3, 3, 3)).noneMatch(x -> told.contains(x.asLong()) && k.blocks.contains(level.getBlockState(x).getBlock()))).toList();
        List<BlockPos> off = met.stream().filter(q -> k.blocks.contains(level.getBlockState(q).getBlock()) && !now.contains(q) && (all || !told.contains(q.asLong()))).toList(); List<BlockPos> out = new ArrayList<>(off); out.addAll(fresh);
        for (List<BlockPos> l : List.of(off, now)) for (BlockPos q : l) { g.mind.saw(level.getBlockState(q).getBlock(), q); if (k.far.stream().noneMatch(p -> p.closerThan(q, 8))) k.far.add(q); } return out; // (the nearest last: that's where he last saw one)
    }
    /** Where that kind stands round him, seen or not; null: too much of it (shortcut: once he's in a place full of it he hears no more of it). */
    private static List<BlockPos> cells(ClaudeEntity g, Kind k) {
        List<BlockPos> at = new ArrayList<>(); if (k.blocks.isEmpty()) return at; BlockPos me = g.blockPosition(); ServerLevel level = (ServerLevel) g.level();
        for (int cx = me.getX() - FAR >> 4; cx <= me.getX() + FAR >> 4; cx++) for (int cz = me.getZ() - FAR >> 4; cz <= me.getZ() + FAR >> 4; cz++) { var c = level.getChunkSource().getChunkNow(cx, cz); if (c == null) continue;
            for (int y = Math.max(level.getMinSection(), me.getY() - FAR >> 4); y <= Math.min(level.getMaxSection() - 1, me.getY() + FAR >> 4); y++) { if (!c.getSection(level.getSectionIndexFromSectionY(y)).maybeHas(s -> k.blocks.contains(s.getBlock()))) continue;
                for (BlockPos q : BlockPos.betweenClosed(cx << 4, y << 4, cz << 4, (cx << 4) + 15, (y << 4) + 15, (cz << 4) + 15)) { var s = c.getBlockState(q); if (k.blocks.contains(s.getBlock()) && !Hands.secondHalf(s)) at.add(q.immutable()); }
                if (at.size() > MANY) return null; } }
        return at;
    }
}
