package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

/**
 * What's in each of his chests, as of his last look inside. The user: "he should know exactly what's in all his chests (or at
 * least exactly what was in there when he last looked, if someone put something in there or took something out he wouldnt know,
 * or like if it broke and he didnt see it etc)". He asked "does he know he have 7 diamonds": he didn't, the count only read chests
 * loaded and within 48, and he planned a diamond trip by his house with 7 in his nook's chest 190 off.
 *
 * An entry changes only on what he does or sees: he opens the chest (a deposit, a take: it becomes what's in it then, both halves
 * of a double), it's opened in front of him close enough to see in, or he sees the spot with the chest gone. Anything he didn't
 * witness stays as he last saw it. It's read from anywhere: his stored items, the plans that fetch from it, his answers.
 */
public final class ChestLedger {
    private ChestLedger() {}

    /** How far he'll walk to his own chest for something (his nook 190 off for 7 diamonds beats a strip mine). */
    public static final int REACH = 512;
    /** One chest half: its world, what was in it (item, count) and the game time he last looked. */
    public record Entry(String dim, Map<Item, Integer> items, long seen) {}
    /** A chest that holds what he wants: where, the item, how many, how far. */
    public record Spot(BlockPos pos, Item item, int count, int dist) {}

    private static final Map<UUID, Map<BlockPos, Entry>> books = new HashMap<>();
    private static final Map<UUID, Set<BlockPos>> openNow = new HashMap<>(), pending = new HashMap<>();

    public static Map<BlockPos, Entry> book(ClaudeEntity g) { return books.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    public static void reset(ClaudeEntity g) { books.remove(g.getUUID()); furnaces.remove(g.getUUID()); gave.remove(g.getUUID()); openNow.remove(g.getUUID()); pending.remove(g.getUUID()); }
    public static boolean knows(ClaudeEntity g, BlockPos p) { return book(g).containsKey(p); }
    public static Entry entry(ClaudeEntity g, BlockPos p) { return book(g).get(p); }
    /** What lay in it when he last saw into it; null: he never has. */
    public static Map<Item, Integer> last(ClaudeEntity g, BlockPos p) { ServerLevel level = (ServerLevel) g.level(); Entry e = entry(g, p); if (e == null) e = entry(g, half(level, p)); return e == null || !e.dim().equals(dim(level)) ? null : e.items(); }
    static String dim(ServerLevel level) { return level.dimension().location().toString(); }

    /** One of his chests: his stations, his storage, his junk chests, his nook's, or one already on his ledger. */
    public static boolean his(ClaudeEntity g, BlockPos p) {
        return g.myStations.contains(p) || g.storageChests.contains(p) || com.claudemod.director.ClaudeLife.junkChests(g).contains(p)
                || com.claudemod.director.ClaudeLife.anyNookChest(g, p) || knows(g, p) || BaseChoice.shares(g, p); // (the chests of a base he shares: read like his own)
    }

    /** He has it open (or watched it open close by): the entry is what's in it now, both halves of a double chest. Gone: off the ledger. */
    public static void look(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!(level.getBlockEntity(p) instanceof Container box) || box instanceof AbstractFurnaceBlockEntity) { forget(g, p, "is gone"); return; }
        put(g, level, p, box);
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof ChestBlock && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos q = p.relative(ChestBlock.getConnectedDirection(s));
            if (level.getBlockEntity(q) instanceof Container c2) put(g, level, q, c2);
        }
    }

    /** He opened this chest himself: his own goes on the ledger as it is now; anyone else's is none of its business. */
    public static void opened(ClaudeEntity g, ServerLevel level, BlockPos p) { if (his(g, p)) look(g, level, p); }

    /** What lay in it as he closed it (the new body, Window.shut): the block of any window that keeps things. A double chest is one. */
    public static void saw(ClaudeEntity g, ServerLevel level, BlockPos p, Map<Item, Integer> in) {
        if (level.getBlockEntity(p) == null) return; BlockState s = level.getBlockState(p); if (knows(g, half(level, p))) p = half(level, p);
        book(g).put(p.immutable(), new Entry(dim(level), in, level.getGameTime())); ClaudeMod.LOGGER.info("[Claude ledger] in the {} at {}: {} (ChestLedger.saw)", BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(), p.toShortString(), in.isEmpty() ? "nothing" : names(in, 99));
    }

    /** What he put into somebody's chest himself and hasn't taken out again, as far as it still lies there. A double chest is one. */
    private static final Map<UUID, Map<BlockPos, Map<Item, Integer>>> gave = new HashMap<>();
    private static BlockPos one(ClaudeEntity g, BlockPos p) { BlockPos h = half((ServerLevel) g.level(), p); return p.compareTo(h) < 0 ? p : h; }
    public static int gave(ClaudeEntity g, BlockPos p, Predicate<Item> of) { return gave.getOrDefault(g.getUUID(), Map.of()).getOrDefault(one(g, p), Map.of()).entrySet().stream().filter(e -> of.test(e.getKey())).mapToInt(Map.Entry::getValue).sum(); }
    /** He shut it: in: what lies in it now, had and has: what he had on him as it opened, and has now. */
    public static void gave(ClaudeEntity g, BlockPos p, Map<Item, Integer> in, Map<Item, Integer> had, Map<Item, Integer> has) {
        var all = gave.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); var was = all.remove(one(g, p)); if (Owners.whose(g, p) == null) return; Map<Item, Integer> m = new HashMap<>();
        in.forEach((i, n) -> { int k = Math.clamp((was == null ? 0 : was.getOrDefault(i, 0)) + had.getOrDefault(i, 0) - has.getOrDefault(i, 0), 0, n); if (k > 0) m.put(i, k); }); if (!m.isEmpty()) all.put(one(g, p).immutable(), m);
    }

    /** " (looked inside 4m ago: 22 sand)", or that he doesn't remember it (an empty one wasn't in his book before 12-25); a double chest is one. "": it keeps nothing, or has no window. */
    public static String inside(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!onBooksIn(g, p, level)) p = half(level, p);
        return onBooksIn(g, p, level) ? " (looked inside " + ago(level.getGameTime() - entry(g, p).seen()) + ": " + (entry(g, p).items().isEmpty() ? "empty" : names(entry(g, p).items(), 3)) + ")" : box(level, p) ? " (you don't remember looking inside)" : "";
    }
    /** By the block's own: it keeps things, and opens a window or counts as a chest or a barrel by the game's lists (a mod's chest opens by its own click and says nothing of a window), any mod's. */
    private static boolean box(ServerLevel level, BlockPos p) {
        var be = level.getBlockEntity(p); return be != null && (be instanceof net.minecraft.world.MenuProvider || be.getBlockState().is(net.neoforged.neoforge.common.Tags.Blocks.CHESTS) || be.getBlockState().is(net.neoforged.neoforge.common.Tags.Blocks.BARRELS) || be.getBlockState().getMenuProvider(level, p) != null) && (be instanceof Container || level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, p, null) != null);
    }
    /** Those within three chunks that he has seen and doesn't remember looking into, the nearest first (12-25: he took it for all put away, and one he had never opened stood there full). */
    public static String shut(ClaudeEntity g, ServerLevel level) {
        List<BlockPos> all = new ArrayList<>(); net.minecraft.world.level.ChunkPos.rangeClosed(g.chunkPosition(), 3).forEach(q -> { var c = level.getChunkSource().getChunkNow(q.x, q.z);
            if (c != null) for (BlockPos p : c.getBlockEntities().keySet()) if (box(level, p) && java.util.stream.Stream.of(p, half(level, p)).noneMatch(x -> onBooksIn(g, x, level) || all.contains(x)) && com.claudemod.body.Body.knows(g, p)) all.add(p); });
        all.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(g.blockPosition()))); return all.isEmpty() ? "" : all.size() + ": " + String.join(", ", all.stream().limit(8).map(p -> com.claudemod.director.Knowledge.id(level.getBlockState(p).getBlock()) + " " + com.claudemod.mind.Job.xyz(p)).toList()) + (all.size() > 8 ? " and " + (all.size() - 8) + " more" : "");
    }
    /** The other half of a double chest, any mod's that has the game's own halves; else itself. */
    private static BlockPos half(ServerLevel level, BlockPos p) { BlockState s = level.getBlockState(p); return s.hasProperty(ChestBlock.FACING) && s.getOptionalValue(ChestBlock.TYPE).orElse(ChestType.SINGLE) != ChestType.SINGLE ? p.relative(ChestBlock.getConnectedDirection(s)) : p; }

    private static void put(ClaudeEntity g, ServerLevel level, BlockPos p, Container box) {
        Map<Item, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < box.getContainerSize(); i++) { ItemStack s = box.getItem(i); if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum); }
        Entry before = book(g).put(p.immutable(), new Entry(dim(level), m, level.getGameTime()));
        if (before == null || !before.items().equals(m)) ClaudeMod.LOGGER.info("[Claude ledger] his chest at {}: {}", p.toShortString(), m.isEmpty() ? "empty" : names(m, 99));
    }

    /** A chest or furnace of his on his books at p, in another dimension than d. */
    /** A chest of his on his books at p in this level's dimension (out of loaded range, as he last saw it). */
    public static boolean onBooksIn(ClaudeEntity g, BlockPos p, ServerLevel level) { Entry e = book(g).get(p); return e != null && e.dim().equals(dim(level)); }
    static boolean elsewhere(ClaudeEntity g, BlockPos p, String d) { Entry e = book(g).get(p); if (e == null) e = furnaceBook(g).get(p); return e != null && !e.dim().equals(d); }
    public static void forget(ClaudeEntity g, BlockPos p, String why) {
        if (book(g).remove(p) != null) ClaudeMod.LOGGER.info("[Claude ledger] his chest at {} {}: off his ledger", p.toShortString(), why);
    }

    // ---------------------------------------------------------------- reading it

    private static boolean here(ClaudeEntity g, ServerLevel level, BlockPos p, Entry e, int reach) {
        return e.dim().equals(dim(level)) && p.distSqr(g.blockPosition()) <= (double) reach * reach;
    }

    /** Everything in his chests by his last look in each, in this world within reach. */
    public static Map<Item, Integer> totals(ClaudeEntity g, ServerLevel level) { return totals(g, level, REACH); }
    public static Map<Item, Integer> totals(ClaudeEntity g, ServerLevel level, int reach) {
        Map<Item, Integer> m = new HashMap<>();
        for (var e : book(g).entrySet()) if (here(g, level, e.getKey(), e.getValue(), reach)) e.getValue().items().forEach((k, v) -> m.merge(k, v, Integer::sum));
        return m;
    }
    /** What his chests in the other dimensions hold, by his last look in each, of the items picked. */
    public static Map<Item, Integer> otherDims(ClaudeEntity g, ServerLevel level, Predicate<Item> which) {
        Map<Item, Integer> m = new HashMap<>();
        for (var e : book(g).entrySet()) if (!e.getValue().dim().equals(dim(level))) e.getValue().items().forEach((k, v) -> { if (which.test(k)) m.merge(k, v, Integer::sum); });
        return m;
    }
    public static int count(ClaudeEntity g, ServerLevel level, Item item) { return totals(g, level).getOrDefault(item, 0); }

    /** The chests that hold what he wants, nearest first (one spot per chest and item). */
    public static List<Spot> where(ClaudeEntity g, ServerLevel level, Predicate<ItemStack> want) {
        List<Spot> out = new ArrayList<>();
        for (var e : book(g).entrySet()) {
            if (!here(g, level, e.getKey(), e.getValue(), REACH)) continue;
            int d = com.claudemod.director.ClaudeLife.routeDist(g, g.blockPosition(), e.getKey()); // by his tunnels: a nook through the rock is not near
            for (var it : e.getValue().items().entrySet()) if (it.getValue() > 0 && want.test(new ItemStack(it.getKey()))) out.add(new Spot(e.getKey(), it.getKey(), it.getValue(), d));
        }
        out.sort(java.util.Comparator.comparingInt(Spot::dist));
        return out;
    }

    // ---- his furnaces: what each holds done (output, and what its input cooks into), as he last saw it, from anywhere (live 03:27 11-08: food 6, meals 0, 4 porkchop done 2899 s in one 317 off, 5 steak in another 598 off, and he fished: an unloaded furnace was no food at all)
    private static final Map<UUID, Map<BlockPos, Entry>> furnaces = new HashMap<>();
    public static Map<BlockPos, Entry> furnaceBook(ClaudeEntity g) { return furnaces.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    /** A furnace of his, loaded: its output, and its input as what it cooks into (it finishes once he's near enough for its chunk to run), on the book; nothing in it, off. */
    public static void furnaceSaw(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!(level.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity fe)) { furnaceBook(g).remove(p); return; }
        Map<Item, Integer> m = new LinkedHashMap<>(); ItemStack out = fe.getItem(2), in = fe.getItem(0);
        if (!out.isEmpty()) m.merge(out.getItem(), out.getCount(), Integer::sum);
        if (!in.isEmpty()) { var rec = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(in), level); if (rec.isPresent()) m.merge(rec.get().value().getResultItem(level.registryAccess()).getItem(), in.getCount(), Integer::sum); }
        if (m.isEmpty()) furnaceBook(g).remove(p); else furnaceBook(g).put(p.immutable(), new Entry(level.dimension().location().toString(), m, level.getGameTime()));
    }
    /** His furnaces in this dimension holding what he wants, nearest first: loaded ones read now, the rest as he last saw them. */
    public static List<Spot> furnacesWith(ClaudeEntity g, ServerLevel level, Predicate<ItemStack> want) {
        List<Spot> out = new ArrayList<>(); String d = level.dimension().location().toString();
        for (BlockPos p : g.myStations) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity) furnaceSaw(g, level, p);
        for (var it = furnaceBook(g).entrySet().iterator(); it.hasNext(); ) { var e = it.next(); if (!g.myStations.contains(e.getKey())) { it.remove(); continue; } if (!e.getValue().dim().equals(d)) continue;
            int dist = (int) Math.sqrt(e.getKey().distSqr(g.blockPosition()));
            for (var i : e.getValue().items().entrySet()) if (i.getValue() > 0 && want.test(new ItemStack(i.getKey()))) out.add(new Spot(e.getKey(), i.getKey(), i.getValue(), dist)); }
        out.sort(java.util.Comparator.comparingInt(Spot::dist));
        return out;
    }

    /** "x, y, z (190 blocks from you, looked inside 4m ago): 7 diamond, 12 iron_ingot; ..." nearest first, empty ones left out. */
    public static String describe(ClaudeEntity g, ServerLevel level, int max) {
        List<Map.Entry<BlockPos, Entry>> es = new ArrayList<>();
        for (var e : book(g).entrySet()) if (e.getValue().dim().equals(dim(level)) && !e.getValue().items().isEmpty()) es.add(e);
        es.sort(java.util.Comparator.comparingDouble(e -> e.getKey().distSqr(g.blockPosition())));
        StringBuilder sb = new StringBuilder(); int n = 0;
        for (var e : es) {
            if (n++ >= max) { sb.append("; and ").append(es.size() - max).append(" more"); break; }
            String who = Owners.whose(g, e.getKey()); sb.append(sb.length() == 0 ? "" : "; ").append(e.getKey().toShortString()).append(" (").append(who == null ? "" : who + "'s, ").append((int) Math.sqrt(e.getKey().distSqr(g.blockPosition()))).append(" blocks from you, looked inside ")
              .append(ago(level.getGameTime() - e.getValue().seen())).append("): ").append(names(e.getValue().items(), 8));
        }
        return sb.toString();
    }

    /** " In boxes you've opened: 3902 sand at 1 2 3 (4h ago)." of what he asks for, by his last look in each, the most first, three at most; "": none, or no item of that name (coop world, 12-26: he dug 71 sand out of the beach, with 3,902 in a chest he had opened). */
    public static String holds(ClaudeEntity g, String name) {
        ServerLevel level = (ServerLevel) g.level(); Predicate<ItemStack> want = com.claudemod.director.Knowledge.items(name.trim().replace(' ', '_')); List<Spot> all = want == null ? List.of() : where(g, level, want); if (all.isEmpty()) return "";
        return " In boxes you've opened: " + String.join(", ", all.stream().sorted(java.util.Comparator.comparingInt(Spot::count).reversed()).limit(3).map(s -> { String who = Owners.whose(g, s.pos()); return s.count() + " " + name(s.item()) + " at " + com.claudemod.mind.Job.xyz(s.pos()) + " (" + (who == null ? "" : who + "'s, ") + ago(level.getGameTime() - entry(g, s.pos()).seen()) + ")"; }).toList()) + (all.size() > 3 ? " and in " + (all.size() - 3) + " more" : "") + ".";
    }

    /** What a plan takes from his chests, said with where and how far: " (from my chests: 3 diamond at x, y, z, 160 blocks off)". */
    public static String fetchNote(ClaudeEntity g, ServerLevel level, Map<Item, Integer> draw) {
        if (draw == null || draw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (var d : draw.entrySet()) {
            int left = d.getValue();
            for (Spot sp : where(g, level, s -> s.is(d.getKey()))) {
                if (left <= 0) break;
                int take = Math.min(left, sp.count()); left -= take;
                sb.append(sb.length() == 0 ? "" : ", ").append(take).append(' ').append(name(d.getKey())).append(" at ").append(sp.pos().toShortString()).append(", ").append(sp.dist()).append(" blocks off");
            }
        }
        return sb.length() == 0 ? "" : " (fetching from my chests: " + sb + ")";
    }

    static String name(Item i) { return BuiltInRegistries.ITEM.getKey(i).getPath(); }
    static String names(Map<Item, Integer> m, int max) {
        StringBuilder sb = new StringBuilder(); int k = 0;
        for (var e : m.entrySet()) { if (k++ >= max) { sb.append(", ..."); break; } sb.append(k > 1 ? ", " : "").append(e.getValue()).append(' ').append(name(e.getKey())); }
        return sb.toString();
    }
    public static String ago(long ticks) {
        long s = Math.max(0, ticks) / 20;
        return s < 60 ? "just now" : s < 3600 ? (s / 60) + "m ago" : s < 86400 ? (s / 3600) + "h ago" : (s / 86400) + "d ago";
    }

    // ---------------------------------------------------------------- what he sees

    /**
     * Every half second: his chests in sight. The spot in view with no chest: gone, off the ledger. One opened in front of him (by
     * them) close enough to see in: read while it's open, and once more as it shuts. Out of sight, nothing changes.
     */
    public static void tick(ClaudeEntity g) {
        if (g.tickCount % 10 != 7 || !(g.level() instanceof ServerLevel level)) return;
        boolean on = com.claudemod.body.Body.on(); Set<BlockPos> pend = pending.get(g.getUUID());
        if (!on && pend != null && level.dimension() == net.minecraft.world.level.Level.OVERWORLD) for (Iterator<BlockPos> it = pend.iterator(); it.hasNext();) { // a save from before the ledger: what he'd put in them
            BlockPos p = it.next();
            if (!level.isLoaded(p)) continue;
            if (!knows(g, p) && level.getBlockEntity(p) instanceof ChestBlockEntity) look(g, level, p);
            it.remove();
        }
        Map<BlockPos, Entry> b = book(g); BlockPos me = g.blockPosition(); String d = dim(level);
        Map<BlockPos, String> his = on && g.mind != null ? g.mind.his() : Map.of(); Set<BlockPos> cand = new HashSet<>(his.keySet());
        for (var e : b.entrySet()) if (e.getValue().dim().equals(d) && (on || e.getKey().distSqr(me) <= 24 * 24)) cand.add(e.getKey());
        for (var e : furnaceBook(g).entrySet()) if (e.getValue().dim().equals(d) && e.getKey().distSqr(me) <= 24 * 24) cand.add(e.getKey()); // (a furnace on his book: gone from its spot is seen like a chest's)
        for (BlockPos p : g.myStations) if (p.distSqr(me) <= 24 * 24 && !elsewhere(g, p, d)) cand.add(p);
        for (BlockPos p : g.storageChests) if (p.distSqr(me) <= 24 * 24 && !elsewhere(g, p, d)) cand.add(p); /* (his spots carry no dimension: a chest of his on his books in another world isn't this spot's. Live 20:37:01 12-07: in the Nether 18 off the x/y/z of his overworld chest, "is gone (he sees the spot)", 5 blaze rods off his count; stage 1949) */
        Set<BlockPos> open = openNow.computeIfAbsent(g.getUUID(), k -> new HashSet<>());
        for (BlockPos p : cand) {
            if (!FarSight.there(level, p, p)) continue;
            String own = his.get(p); boolean chest = own != null ? com.claudemod.director.Knowledge.id(level.getBlockState(p).getBlock()).equals(own) : on ? level.getBlockEntity(p) != null : level.getBlockEntity(p) instanceof Container c0 && !(c0 instanceof AbstractFurnaceBlockEntity);
            boolean known = own != null || b.containsKey(p) || furnaceBook(g).containsKey(p);
            if (!chest && level.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity && g.myStations.contains(p)) { furnaceSaw(g, level, p); continue; } // a furnace of his: what's done in it, on his furnace book
            if (!chest && !known) continue; // a table of his
            if (on && chest) continue; // (it stands; what's in it he knows from his own window)
            if (!Perception.seesBlock(g, level, p)) continue; // out of sight: as he last saw it
            if (!chest) { Entry was = b.get(p); forget(g, p, "is gone (he sees the spot)"); if (own != null) g.mind.set(p, null); if (was != null && was.items().isEmpty()) was = null; if (on && (own != null || was != null)) com.claudemod.mind.Mind.of(g).event("[world] " + (own != null ? "Your " + own : "What you'd opened") + " at " + com.claudemod.mind.Job.xyz(p) + ", " + (int) Math.sqrt(p.distSqr(me)) + " off, isn't there any more." + (was == null ? "" : " In it when you last looked: " + names(was.items(), 99) + "."), true); Entry fe = furnaceBook(g).remove(p); if (fe != null) ClaudeMod.LOGGER.info("[Claude ledger] his furnace at {} is gone (he sees the spot): {} off his furnace book", p.toShortString(), names(fe.items(), 99)); open.remove(p); continue; } // (live 12:36 11-08: 5 cooked salmon read off a furnace gone from its spot, a 194-block trip each time, round in circles at it)
            boolean openHere = level.getBlockEntity(p) instanceof ChestBlockEntity && ChestBlockEntity.getOpenCount(level, p) > 0 && Vec3.atCenterOf(p).distanceTo(g.getEyePosition()) <= 8;
            if (openHere) { look(g, level, p); open.add(p.immutable()); }
            else if (open.remove(p)) look(g, level, p);
        }
    }

    // ---------------------------------------------------------------- his save

    public static CompoundTag save(ClaudeEntity g) {
        CompoundTag t = new CompoundTag(); ListTag l = new ListTag();
        for (var e : book(g).entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putLong("p", e.getKey().asLong());
            if (!"minecraft:overworld".equals(e.getValue().dim())) c.putString("d", e.getValue().dim());
            c.putLong("t", e.getValue().seen());
            CompoundTag it = new CompoundTag();
            e.getValue().items().forEach((k, v) -> it.putInt(BuiltInRegistries.ITEM.getKey(k).toString(), v));
            c.put("i", it);
            l.add(c);
        }
        t.put("chests", l);
        ListTag fl = new ListTag(); // his furnaces as he last saw them
        for (var e : furnaceBook(g).entrySet()) { CompoundTag c = new CompoundTag(); c.putLong("p", e.getKey().asLong()); c.putString("d", e.getValue().dim()); c.putLong("t", e.getValue().seen()); CompoundTag it = new CompoundTag(); e.getValue().items().forEach((k, v) -> it.putInt(BuiltInRegistries.ITEM.getKey(k).toString(), v)); c.put("i", it); fl.add(c); }
        t.put("furnaces", fl);
        CompoundTag own = new CompoundTag(); gave.getOrDefault(g.getUUID(), Map.of()).forEach((p, m) -> { CompoundTag it = new CompoundTag(); m.forEach((k, v) -> it.putInt(BuiltInRegistries.ITEM.getKey(k).toString(), v)); own.put(Long.toString(p.asLong()), it); }); t.put("gave", own);
        Set<BlockPos> pend = pending.get(g.getUUID());
        if (pend != null && !pend.isEmpty()) t.putLongArray("pending", pend.stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }

    public static void load(ClaudeEntity g, CompoundTag t) {
        Map<BlockPos, Entry> b = book(g); b.clear();
        for (Tag x : t.getList("chests", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; CompoundTag it = c.getCompound("i");
            Map<Item, Integer> m = new LinkedHashMap<>();
            for (String k : it.getAllKeys()) { ResourceLocation id = ResourceLocation.tryParse(k); Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id); if (item != Items.AIR) m.put(item, it.getInt(k)); }
            b.put(BlockPos.of(c.getLong("p")), new Entry(c.contains("d") ? c.getString("d") : "minecraft:overworld", m, c.getLong("t")));
        }
        Map<BlockPos, Entry> fb = furnaceBook(g); fb.clear();
        for (Tag x : t.getList("furnaces", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; CompoundTag it = c.getCompound("i"); Map<Item, Integer> m = new LinkedHashMap<>();
            for (String k : it.getAllKeys()) { ResourceLocation id = ResourceLocation.tryParse(k); Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id); if (item != Items.AIR) m.put(item, it.getInt(k)); }
            fb.put(BlockPos.of(c.getLong("p")), new Entry(c.getString("d"), m, c.getLong("t"))); }
        var own = gave.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); own.clear(); CompoundTag og = t.getCompound("gave");
        for (String p : og.getAllKeys()) { CompoundTag it = og.getCompound(p); Map<Item, Integer> m = new HashMap<>(); for (String k : it.getAllKeys()) { Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(k)); if (item != Items.AIR) m.put(item, it.getInt(k)); } own.put(BlockPos.of(Long.parseLong(p)), m); }
        if (t.contains("pending")) { Set<BlockPos> pend = new HashSet<>(); for (long p : t.getLongArray("pending")) pend.add(BlockPos.of(p)); pending.put(g.getUUID(), pend); }
    }

    /** A save from before the ledger: the chests on his record are read once, the first time each loads (what he put in them, he knew). */
    public static void seedFrom(ClaudeEntity g, Collection<BlockPos> chests) {
        if (chests.isEmpty()) return;
        pending.computeIfAbsent(g.getUUID(), k -> new HashSet<>()).addAll(chests);
    }
}
