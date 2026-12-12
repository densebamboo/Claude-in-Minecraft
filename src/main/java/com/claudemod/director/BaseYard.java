package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.context.PlayerProfile;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.ChestLedger;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.HouseBlueprint;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Weights;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * His house's grounds kept the way a player keeps them (the user 12-12): saplings planted past where a grown tree's crown could
 * reach his house; trees and his own saplings inside that margin taken down (the logs kept, the saplings out past it); a creeper's
 * crater by his house filled with what was there or the like; and once his storage room stands, the important things in his other
 * chests carried into it, sorted, the junk left where it is, the trip priced against what leaving them out costs him later.
 * One job a round, from the house's upkeep (ClaudeLife.homeUpkeepNow), only with his hands free at home.
 */
public final class BaseYard {
    private BaseYard() {}

    /** How far a grown tree of this kind spreads from its trunk, per axis, from vanilla's tree features: a fancy oak's limbs reach 5 and their leaf blobs 2 more (one oak sapling in ten grows one); cherry's branches 4 and its crown 4; acacia's bent trunk 3 and its crown 3; dark oak and mangrove 5; spruce 3; birch and jungle 2; azalea 3. id: a sapling's, log's or leaves' registry path; another kind (a mod's): the oak's. */
    public static int canopyReach(String id) {
        return id.contains("azalea") ? 3 : id.startsWith("dark_oak") || id.startsWith("mangrove") ? 5 : id.startsWith("birch") || id.startsWith("jungle") ? 2
                : id.startsWith("spruce") ? 3 : id.startsWith("acacia") ? 6 : id.startsWith("cherry") ? 8 : 7;
    }
    public static int canopyReach(Item it) { return canopyReach(BuiltInRegistries.ITEM.getKey(it).getPath()); }
    public static int canopyReach(Block b) { return canopyReach(BuiltInRegistries.BLOCK.getKey(b).getPath()); }
    /** A trunk here, of a kind that spreads this far, would grow onto his house: closer than its reach and a free row (no crown within 2 of it). */
    public static boolean tooNear(ClaudeEntity g, BlockPos trunk, int reach) { return g.house != null && g.house.offBox(trunk) < reach + 2; }
    private static int off(int[] b, BlockPos p) { return Math.max(Math.max(Math.max(b[0] - p.getX(), p.getX() - b[2]), Math.max(b[1] - p.getZ(), p.getZ() - b[3])), 0); }

    /** One round of his grounds' upkeep: a crater, the trees in the margin, the grove, his storage room. Whether he set off. */
    public static boolean round(ClaudeEntity g, ServerPlayer owner, ServerLevel level) {
        var h = g.house;
        if (h == null || level.dimension() != Level.OVERWORLD || !level.isLoaded(h.centre()) || !(h.built || h.shellStands(level)) || g.blockPosition().distSqr(h.centre()) > 24 * 24
                || !g.tasks.isEmpty() || g.currentTask != null || g.isSleeping() || g.holdingCover() || g.commandActive) return false;
        boolean job = g.playerGoal != null && !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done");
        return fillCraters(g, level) || clearYard(g, level, owner) || (ClaudeLife.dayHere(level) && ClaudeLife.plantGroves(g, level, 32) > 0) || tidyStorage(g, level, job);
    }

    // ---- craters (a creeper's, by his house: filled as he'd mend his wall) ----
    private static final Map<UUID, Map<BlockPos, BlockState>> craters = new HashMap<>();
    public static Map<BlockPos, BlockState> craters(ClaudeEntity g) { return craters.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    public static CompoundTag save(ClaudeEntity g) { var t = new CompoundTag(); var m = craters(g); t.putLongArray("at", m.keySet().stream().mapToLong(BlockPos::asLong).toArray()); t.putIntArray("was", m.values().stream().mapToInt(Block::getId).toArray()); return t; }
    public static void load(ClaudeEntity g, CompoundTag t) { var m = craters(g); m.clear(); long[] a = t.getLongArray("at"); int[] w = t.getIntArray("was"); for (int i = 0; i < Math.min(a.length, w.length); i++) m.put(BlockPos.of(a[i]), Block.stateById(w[i])); }

    /** A creeper blew up near his house: the blocks it took, as they were, on his list to fill (his house's own are its upkeep's; their TNT is their business). */
    public static void onExplode(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || !(e.getExplosion().getDirectSourceEntity() instanceof net.minecraft.world.entity.monster.Creeper) || !e.getExplosion().interactsWithBlocks()) return;
        BlockPos at = BlockPos.containing(e.getExplosion().center());
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
            if (!(p instanceof ClaudeEntity g) || g.house == null || g.house.offBox(at) > Weights.w("base.crater_r", 32)) continue;
            var m = craters(g); int n = 0;
            for (BlockPos q : e.getAffectedBlocks()) {
                BlockState s = level.getBlockState(q);
                if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || !s.isCollisionShapeFullBlock(level, q) || g.house.touches(q)) continue; // (grass tufts and flowers need no filling; a tree's wood is no hole)
                if (m.putIfAbsent(q.immutable(), s) == null) n++;
            }
            if (n > 0) ClaudeMod.LOGGER.info("[Claude life] a creeper blew a crater at {}, {} off his house: {} block(s) to fill (BaseYard.onExplode)", at.toShortString(), g.house.offBox(at), n);
        }
    }

    /** What fills a crater's cell: the block that was there if he has it, else its like from what he carries (dirt for the ground, cobble for the stone). Null: nothing of the kind on him. */
    static Item fillFor(ClaudeEntity g, BlockState was) {
        Item own = was.getBlock().asItem();
        if (own != Items.AIR && g.inventory.count(s -> s.is(own)) > 0) return own;
        List<Item> like = was.is(BlockTags.DIRT) || was.is(Blocks.FARMLAND) || was.is(Blocks.DIRT_PATH) ? List.of(Items.DIRT, Items.COARSE_DIRT, Items.ROOTED_DIRT)
                : was.is(BlockTags.SAND) ? List.of(Items.SAND, Items.RED_SAND, Items.DIRT)
                : was.is(Blocks.GRAVEL) ? List.of(Items.GRAVEL, Items.COBBLESTONE)
                : was.is(BlockTags.BASE_STONE_OVERWORLD) || was.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) ? List.of(Items.COBBLESTONE, Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF, Items.COBBLED_DEEPSLATE)
                : List.of();
        for (Item i : like) if (g.inventory.count(s -> s.is(i)) > 0) return i;
        return null;
    }

    private static final Map<UUID, Integer> craterSaid = new HashMap<>();
    /** The craters he can see from here (a line into one of its cells), filled bottom up from what he carries. Whether he set off. */
    static boolean fillCraters(ClaudeEntity g, ServerLevel level) {
        var m = craters(g); if (m.isEmpty()) return false;
        m.entrySet().removeIf(e -> level.isLoaded(e.getKey()) && !level.getBlockState(e.getKey()).canBeReplaced()); // (filled: by him, by them, by anything)
        Vec3 eye = g.getEyePosition(); List<BlockPos> open = new ArrayList<>(); boolean seen = false;
        for (BlockPos p : m.keySet()) {
            if (!level.isLoaded(p) || p.distSqr(g.blockPosition()) > 32 * 32 || g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.PLACE, p, g.tickCount, 20 * 60)) continue;
            open.add(p); if (!seen && com.claudemod.entity.life.Perception.clear(level, eye, Vec3.atCenterOf(p))) seen = true;
        }
        if (open.isEmpty() || !seen) return false; // shortcut: the crater is on his list from the blast wherever he was; he fills it once he sees into it from where he stands
        double cx = open.stream().mapToInt(BlockPos::getX).average().orElse(0), cz = open.stream().mapToInt(BlockPos::getZ).average().orElse(0);
        open.sort(Comparator.comparingInt((BlockPos p) -> p.getY()).thenComparingDouble(p -> -((p.getX() - cx) * (p.getX() - cx) + (p.getZ() - cz) * (p.getZ() - cz)))); // bottom up, each layer from its rim in: every cell set against one already solid
        Map<Item, Integer> left = new HashMap<>(); int n = 0, none = 0;
        for (BlockPos p : open) {
            if (n >= 24) break;
            Item it = fillFor(g, m.get(p));
            if (it == null || left.computeIfAbsent(it, k -> g.inventory.count(s -> s.is(k))) <= 0) { none++; continue; }
            left.merge(it, -1, Integer::sum);
            g.tasks.add(new Task.Place(p, it)); n++;
        }
        if (n == 0) { if (g.tickCount - craterSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600) { craterSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] a crater by his house ({} cell(s) open): nothing on him to fill it with (dirt, cobble or what was there); it waits for him to carry some (BaseYard.fillCraters)", none); } return false; }
        g.noteDoing("filling the creeper hole by my house");
        ClaudeMod.LOGGER.info("[Claude life] the crater by his house: {} block(s) going back in, bottom up{} (BaseYard.fillCraters)", n, none > 0 ? ", " + none + " more with nothing of the kind on him" : "");
        return true;
    }

    // ---- the trees about his house ----
    /** Natural trees too near his house (their trunk inside their kind's margin, or their leaves within 2 of it) and his saplings inside theirs; what they placed stays. */
    public record Yard(List<BlockPos> trunks, List<BlockPos> saplings) {}
    public static Yard yard(ClaudeEntity g, ServerLevel level, ServerPlayer owner) {
        var h = g.house; int[] b = h.box(); int y0 = h.centre().getY();
        Set<BlockPos> theirs = owner == null ? Set.of() : new HashSet<>(PlayerProfile.placedBy(owner));
        Set<BlockPos> trunks = new LinkedHashSet<>(); List<BlockPos> saps = new ArrayList<>();
        for (BlockPos q0 : BlockPos.betweenClosed(b[0] - 10, y0 - 4, b[1] - 10, b[2] + 10, y0 + 20, b[3] + 10)) {
            BlockState s = level.getBlockState(q0);
            if (s.is(BlockTags.SAPLINGS)) { if (off(b, q0) < canopyReach(s.getBlock()) + 2 && !theirs.contains(q0)) saps.add(q0.immutable()); continue; }
            if (s.is(BlockTags.LEAVES) && s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT) && off(b, q0) <= 1) { BlockPos t = trunkOf(level, h, q0); if (t != null && !theirs.contains(t)) trunks.add(t); continue; }
            if (!s.is(BlockTags.LOGS) || h.touches(q0) || !level.getBlockState(q0.below()).is(BlockTags.DIRT) || off(b, q0) >= canopyReach(s.getBlock()) + 2 || theirs.contains(q0)) continue;
            BlockPos q = q0.immutable(); if (natural(level, q)) trunks.add(q);
        }
        List<BlockPos> tl = new ArrayList<>(trunks); BlockPos at = g.blockPosition(); tl.sort(Comparator.comparingDouble(p -> p.distSqr(at)));
        return new Yard(tl, saps);
    }
    /** A tree that grew (leaves on it that no one placed), not a build's log. */
    private static boolean natural(ServerLevel level, BlockPos base) {
        List<BlockPos> logs = new ArrayList<>(ClaudeLife.wholeTree(level, base, List.of(base))); logs.add(base);
        for (BlockPos l : logs) for (var d : net.minecraft.core.Direction.values()) { BlockState n = level.getBlockState(l.relative(d)); if (n.is(BlockTags.LEAVES) && n.hasProperty(LeavesBlock.PERSISTENT) && !n.getValue(LeavesBlock.PERSISTENT)) return true; }
        return false;
    }
    /** The trunk foot of the tree a leaf grew on: the nearest log within 6 (a leaf further from wood decays), down to the ground. */
    private static BlockPos trunkOf(ServerLevel level, HouseBlueprint h, BlockPos leaf) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(leaf.offset(-6, -6, -6), leaf.offset(6, 6, 6))) if (level.getBlockState(q).is(BlockTags.LOGS) && !h.touches(q)) { double d = q.distSqr(leaf); if (d < bd) { bd = d; best = q.immutable(); } }
        if (best == null) return null;
        while (level.getBlockState(best.below()).is(BlockTags.LOGS)) best = best.below();
        return level.getBlockState(best.below()).is(BlockTags.DIRT) && natural(level, best) ? best : null;
    }
    private static final Map<UUID, Integer> yardSaid = new HashMap<>();
    /** The trees growing onto his house come down like any tree he fells (the whole tree, the logs picked up, its sapling into his grove past the margin), two a round; his saplings inside a crown's reach come up. By day, or lit and geared, as for any chop. */
    static boolean clearYard(ClaudeEntity g, ServerLevel level, ServerPlayer owner) {
        Yard y = yard(g, level, owner);
        if (y.trunks().isEmpty() && y.saplings().isEmpty()) return false;
        BlockPos first = !y.trunks().isEmpty() ? y.trunks().get(0) : y.saplings().get(0);
        String no = ClaudeLife.nightJobNo(g, level, first);
        if (no != null) { if (g.tickCount - yardSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600) { yardSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] {} tree(s) and {} sapling(s) too near his house wait: {} (BaseYard.clearYard)", y.trunks().size(), y.saplings().size(), no); } return false; }
        int n = 0;
        for (BlockPos t : y.trunks()) { if (n >= 2) break; g.tasks.add(new Task.GoTo(t, 3)); g.tasks.add(new Task.ChopTree(t, 0)); g.tasks.add(new Task.Pickup(300)); n++; }
        for (BlockPos s : y.saplings()) { g.tasks.add(new Task.GoTo(s, 2)); g.tasks.add(new Task.Break(s)); g.tasks.add(new Task.Pickup(60)); }
        g.noteDoing("clearing the trees growing onto my house");
        ClaudeMod.LOGGER.info("[Claude life] his house's yard: {} tree(s) growing toward it ({}) and {} sapling(s) inside a crown's reach of it: down, the logs kept, the saplings into his grove past the margin (BaseYard.clearYard)", n, y.trunks().subList(0, n).stream().map(BlockPos::toShortString).reduce((a, c) -> a + "; " + c).orElse("-"), y.saplings().size());
        return true;
    }

    // ---- his storage room: the important things from his other chests ----
    /** Worth a place in his storage room: valuables and the odds and ends (string, gunpowder, leather...); the junk, cobble, plain blocks, food and gear stay where they are. shortcut: gear stays (his store keeps tools and armour on him, so carried in they would ride with him); move it once the gear chest takes spares. */
    public static boolean important(ItemStack s) {
        if (s.isEmpty() || ClaudeLife.junkItem(s) || ClaudeLife.cobbleItem(s)) return false;
        var k = HouseBlueprint.sortOf(s);
        return k == HouseBlueprint.Sort.VALUABLES || k == HouseBlueprint.Sort.MISC;
    }
    private static final Map<UUID, Integer> tidySaid = new HashMap<>();
    /** One chest of his outside the room with important things in it (his ledger: what he saw in it last), the nearest by his route: carried in now, or left (priced: the trip now against the walk out there each of those kinds would cost him when he next wants it). */
    static boolean tidyStorage(ClaudeEntity g, ServerLevel level, boolean job) {
        var h = g.house; if (h == null || !h.storeRoom) return false;
        BlockPos home = h.chestFor(HouseBlueprint.Sort.VALUABLES);
        if (home == null || !level.isLoaded(home) || !level.getBlockState(home).is(Blocks.CHEST)) return false; // (the room's chests not in yet)
        Set<BlockPos> room = new HashSet<>(h.chestCells()); String dim = level.dimension().location().toString();
        BlockPos best = null; List<Item> kinds = null; int bd = Integer.MAX_VALUE;
        for (var e : ChestLedger.book(g).entrySet()) {
            BlockPos p = e.getKey();
            if (room.contains(p) || !e.getValue().dim().equals(dim) || ClaudeLife.isJunkChest(g, p) || com.claudemod.entity.life.BaseChoice.shares(g, p) || p.distSqr(h.centre()) > 160 * 160) continue;
            if (!(g.storageChests.contains(p) || g.myStations.contains(p) || ClaudeLife.anyNookChest(g, p))) continue; // (his own chests only)
            List<Item> k0 = new ArrayList<>(); for (var it : e.getValue().items().entrySet()) if (it.getValue() > 0 && important(new ItemStack(it.getKey()))) k0.add(it.getKey());
            if (k0.isEmpty()) continue;
            int d = (int) Math.sqrt(p.distSqr(g.blockPosition())); if (d < bd) { bd = d; best = p; kinds = k0; } // (the nearest in a line; only that one's walk priced by his route: a route per chest every round is the lag of live 11-11)
        }
        if (best == null) return false;
        bd = ClaudeLife.routeDist(g, g.blockPosition(), best);
        if (ClaudeLife.nightOutsideNo(g, level, best) != null) return false; // (the walk out there waits for day like any)
        double sp = Decide.sprint(), carry = ClaudeLife.routeDist(g, best, home);
        double tripS = (bd + carry) / sp + kinds.size() * Weights.w("tidy.per_kind_s", 1);
        var now = Decide.Option.of("carry them in now", tripS * (job ? Weights.w("tidy.job_x", 1.5) : 1), "~" + Math.round(bd + carry) + " blocks there and to the room" + (job ? ", his job waiting meanwhile" : ""));
        var later = Decide.Option.of("leave them there", kinds.size() * Weights.w("tidy.later_fetches", 1) * 2 * carry / sp, kinds.size() + " kind(s), each a walk out there and back when he wants it");
        boolean sayIt = g.tickCount - tidySaid.getOrDefault(g.getUUID(), -100000) > 20 * 600;
        var pick = Decide.choose(g, "base.tidy", "his chest at " + best.toShortString() + " holds " + kinds.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).getPath()).reduce((a, c) -> a + ", " + c).orElse("") + ", " + Math.round(carry) + " from his storage room", sayIt || tripS < later.s(), List.of(now, later));
        if (sayIt) tidySaid.put(g.getUUID(), g.tickCount);
        if (pick != now) return false;
        int free = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) if (g.inventory.items.getItem(i).isEmpty()) free++;
        List<Item> take = kinds.subList(0, Math.min(kinds.size(), Math.max(1, free)));
        g.tasks.add(new Task.GoTo(best, 2));
        for (Item k : take) g.tasks.add(new Task.Chest(best, true, k));
        BlockPos to = h.chestFor(HouseBlueprint.sortOf(new ItemStack(take.get(0)))); if (to == null) to = home;
        g.tasks.add(new Task.GoTo(to, 2)); g.tasks.add(new Task.Deposit(to)); // (his sorted chests pass the other kinds on, each to its own)
        g.noteDoing("bringing the valuables from my chest at " + best.toShortString() + " into my storage room");
        ClaudeMod.LOGGER.info("[Claude life] his storage room: {} kind(s) from his chest at {} carried in, sorted; the junk stays there (BaseYard.tidyStorage)", take.size(), best.toShortString());
        return true;
    }
}
