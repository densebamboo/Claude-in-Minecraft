package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.context.PlayerProfile;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Kit;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where his base is (the user 12-11: "he should also be able to intelligently decide if he needs his own base ... playing solo
 * survival he needs one ... if he's assuming the role of my assistant we can base together ... and he should be able to
 * intelligently figure out what someone else's base is, who owns the storage etc").
 *
 * Two things live here. WHOSE IS IT: a book of the chests and stations that are someone else's, with how he knows: they placed it
 * (the activity ledger), it stands by their bed, or he watched them use it. What is on his own files (his storage, his nooks, his
 * house, anything he put down) is his and never goes on it. A player's base is their chests with a bed or a station by them.
 * WHERE HE BASES: one priced choice among his own house, sharing the base of the player he is with, and his nook a while longer:
 * every option in seconds of his time, the cheapest taken, every price said ([Claude decide] base) and kept for the planner, so he
 * can say why in chat. Their word (standing key base_role: auto | own | shared) is a weight on the scale, never a lock.
 */
public final class BaseChoice {
    private BaseChoice() {}

    public enum Pick { OWN, SHARED, WAIT }
    /** Whose a chest or station is, and how he knows it. */
    public record Owner(String name, UUID id, String how, String dim, boolean chest) {}
    /** A player's base as he knows it: their bed, their chests, their stations, its middle. */
    public record Theirs(String owner, UUID id, BlockPos bed, List<BlockPos> chests, List<BlockPos> stations, BlockPos centre) {}

    private static final Map<UUID, Map<BlockPos, Owner>> owners = new HashMap<>();
    private static final Map<UUID, Pick> picks = new HashMap<>();
    private static final Map<UUID, String> lines = new HashMap<>(), saidKey = new HashMap<>();
    private static final Map<UUID, Integer> saidTick = new HashMap<>(), noSite = new HashMap<>();
    private static final Map<UUID, UUID> hosts = new HashMap<>(); // whose base he shares
    private static final Map<UUID, java.util.Set<BlockPos>> lookedAt = new HashMap<>(); // their chests he has queued a first look into

    public static Map<BlockPos, Owner> book(ClaudeEntity g) { return owners.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    public static void reset(ClaudeEntity g) { UUID u = g.getUUID(); owners.remove(u); picks.remove(u); lines.remove(u); saidKey.remove(u); saidTick.remove(u); noSite.remove(u); hosts.remove(u); lookedAt.remove(u); }
    public static Pick pick(ClaudeEntity g) { return picks.getOrDefault(g.getUUID(), Pick.WAIT); }
    /** The last choice with its prices, as he'd say it (for the planner and their "why no house?"). */
    public static String line(ClaudeEntity g) { return lines.getOrDefault(g.getUUID(), ""); }
    /** His site search came up empty: the own-house option waits a while before another look. */
    public static void noSite(ClaudeEntity g) { noSite.put(g.getUUID(), g.tickCount); }
    private static double w(String name, double def) { return Weights.w(name, def); }
    static String dim(Level level) { return level.dimension().location().toString(); }

    public static boolean storage(BlockState s) { return s.getBlock() instanceof ChestBlock || s.is(Blocks.BARREL); }
    static boolean station(BlockState s) { return s.getBlock() instanceof AbstractFurnaceBlock || s.is(Blocks.CRAFTING_TABLE) || s.is(BlockTags.BEDS); }

    // ---------------------------------------------------------------- whose is it

    /** His own by his files: his storage, his junk chests, his nooks, his house, anything he put down himself. */
    public static boolean mine(ClaudeEntity g, BlockPos p) {
        return g.storageChests.contains(p) || ClaudeLife.junkChests(g).contains(p) || ClaudeLife.anyNookChest(g, p) || g.house != null && g.house.touches(p)
                || TempLedger.built(g, p) || TempLedger.has(g, p);
    }
    /** Whose the chest or station at p is, as far as he knows: null for his own and for one nobody has claimed (a dungeon's, a village's). */
    public static Owner ownerOf(ClaudeEntity g, BlockPos p) { return mine(g, p) ? null : book(g).get(p); }

    private static void note(ClaudeEntity g, ServerLevel level, BlockPos p, ServerPlayer who, String how) {
        if (mine(g, p)) return;
        Owner before = book(g).get(p);
        if (before != null && (before.id().equals(who.getUUID()) || !how.equals("placed it"))) return; // (who placed it settles it; the softer signs never move one already claimed)
        book(g).put(p.immutable(), new Owner(who.getName().getString(), who.getUUID(), how, dim(level), storage(level.getBlockState(p))));
        ClaudeMod.LOGGER.info("[Claude base] the {} at {} is {}'s: {} (BaseChoice.note)", TempLedger.name(level.getBlockState(p)), p.toShortString(), who.getName().getString(), how);
    }

    /** What he knows of who owns what, brought up to date: what each real player placed, what stands by their bed, what he sees them open; an entry whose block he sees gone comes off. */
    public static void read(ClaudeEntity g, ServerLevel level, ServerPlayer with) {
        for (var it = book(g).entrySet().iterator(); it.hasNext(); ) { var e = it.next(); BlockPos p = e.getKey();
            if (!e.getValue().dim().equals(dim(level)) || !level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            boolean village = e.getValue().how().equals(BY_BED) && inVillage(g, level, p); // (noted while he took the houses for a player's: a night in a village bed makes nothing round it theirs; rr-audit 18:14:05 12-21, chest, furnace, table and two more beds; stage 2869)
            if (mine(g, p) || village || !storage(s) && !station(s)) { it.remove(); ClaudeMod.LOGGER.info("[Claude base] {}'s {} at {} is off his book: {} (BaseChoice.read)", e.getValue().name(), e.getValue().chest() ? "chest" : "station", p.toShortString(), mine(g, p) ? "it's his own now" : village ? "the village's, they only slept there" : "gone"); } }
        List<ServerPlayer> people = new ArrayList<>(level.players()); if (with != null && !people.contains(with) && with.level() == level) people.add(with);
        for (ServerPlayer who : people) {
            if (ClaudeEntity.isClaude(who)) continue;
            for (BlockPos p : PlayerProfile.placedBy(who)) { if (!level.isLoaded(p)) continue; BlockState s = level.getBlockState(p); if (storage(s) || station(s)) note(g, level, p, who, "placed it"); }
            BlockPos bed = who.getRespawnDimension() == level.dimension() ? who.getRespawnPosition() : null;
            if (bed != null && level.isLoaded(bed) && bed.distSqr(g.blockPosition()) <= 64 * 64 && !inVillage(g, level, bed)) { int r = (int) w("base.by_bed_blocks", 8); // their home: what stands in the room round their bed (a bed of a village's house is a night's stay there: its chests stay the village's, rr-audit 02:29:02 12-20 "sharing Fat_Herobrine's base" in a village house)
                for (BlockPos q : BlockPos.betweenClosed(bed.offset(-r, -2, -r), bed.offset(r, 3, r))) { BlockState s = level.getBlockState(q); if (storage(s) || station(s)) note(g, level, q, who, BY_BED); } }
            if (who.containerMenu != who.inventoryMenu && who.distanceToSqr(g) <= 16 * 16) // a chest open in their hands, in his sight: theirs to use
                for (BlockPos q : BlockPos.betweenClosed(who.blockPosition().offset(-5, -3, -5), who.blockPosition().offset(5, 3, 5)))
                    if (level.getBlockEntity(q) instanceof ChestBlockEntity && ChestBlockEntity.getOpenCount(level, q) > 0 && Perception.seesBlock(g, level, q)) note(g, level, q, who, "saw them use it");
        }
    }

    private static final String BY_BED = "by their bed";
    private static Map<UUID, long[]> spawnBeds; // each player's spawn bed as he last knew it -> {bed, the night he first knew of it} (static: fields added live start null)
    /** The bed that's theirs by sleeping in it: their spawn point here. One of a village's houses is theirs for the night they took it and no longer. */
    public static BlockPos theirBed(ClaudeEntity g, ServerLevel level, ServerPlayer who) {
        BlockPos bed = who.getRespawnDimension() == level.dimension() ? who.getRespawnPosition() : null; if (bed == null) return null;
        if (spawnBeds == null) spawnBeds = new HashMap<>(); long now = level.getDayTime(), night = ClaudeLife.nightOf(now); long[] was = spawnBeds.get(who.getUUID());
        if (was == null || was[0] != bed.asLong()) spawnBeds.put(who.getUUID(), was = new long[] {bed.asLong(), night});
        if (who.isSleeping() || was[1] == night || !inVillage(g, level, bed)) return bed;
        long rested = who.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)); // (slept in it again since: the game's own count of the ticks since they last lay down)
        return ClaudeLife.nightOf(now - rested) == night ? bed : null;
    }
    /** A village he has seen by its own signs (a bell, a job block, its hay: not only a building's planks, a player's house is that too) within base.village_blocks (32) of p: its houses' beds and chests are the village's. */
    static boolean inVillage(ClaudeEntity g, ServerLevel level, BlockPos p) { int r = (int) w("base.village_blocks", 32); for (var s : Perception.sightings(g)) if (s.dim() == level.dimension() && s.id().contains("village") && FarSight.weight(g, s) > 0 && s.near(p, r)) return true; return false; }
    /** That player's base as he knows it, or null: a chest of theirs with their bed or a station of theirs within 24 of it (a lone chest out in the wild is no base). */
    public static Theirs theirs(ClaudeEntity g, ServerLevel level, ServerPlayer who) {
        if (who == null) return null;
        List<BlockPos> chests = new ArrayList<>(), stations = new ArrayList<>();
        for (var e : book(g).entrySet()) { if (!e.getValue().id().equals(who.getUUID()) || !e.getValue().dim().equals(dim(level))) continue; BlockPos p = e.getKey();
            if (e.getValue().chest()) chests.add(p); else if (!level.isLoaded(p) || !com.claudemod.director.Hands.secondHalf(level.getBlockState(p))) stations.add(p); } // (a bed is one, not its two halves)
        BlockPos bed = who.getRespawnDimension() == level.dimension() ? who.getRespawnPosition() : null;
        if (chests.isEmpty()) return null;
        BlockPos c0 = chests.get(0); boolean lived = bed != null && bed.distSqr(c0) <= 24 * 24;
        for (BlockPos s : stations) if (s.distSqr(c0) <= 24 * 24) lived = true;
        if (!lived) return null;
        long x = 0, y = 0, z = 0; for (BlockPos c : chests) { x += c.getX(); y += c.getY(); z += c.getZ(); }
        return new Theirs(who.getName().getString(), who.getUUID(), bed, chests, stations, new BlockPos((int) (x / chests.size()), (int) (y / chests.size()), (int) (z / chests.size())));
    }

    // ---------------------------------------------------------------- sharing a base: its storage as his, with a guest's manners

    /** The chests of the base he shares (empty when he doesn't share one). */
    public static List<BlockPos> sharedChests(ClaudeEntity g, ServerLevel level) {
        UUID host = hosts.get(g.getUUID()); List<BlockPos> out = new ArrayList<>();
        if (pick(g) != Pick.SHARED || host == null) return out;
        for (var e : book(g).entrySet()) if (e.getValue().id().equals(host) && e.getValue().dim().equals(dim(level)) && e.getValue().chest()) out.add(e.getKey());
        return out;
    }
    /** A chest of the base he shares: read and used like his own storage. */
    public static boolean shares(ClaudeEntity g, BlockPos p) { UUID host = hosts.get(g.getUUID()); Owner o = book(g).get(p); return pick(g) == Pick.SHARED && host != null && o != null && o.chest() && o.id().equals(host) && !mine(g, p); }
    /**
     * May he take this out of that chest for his own plan? His own: always. A shared chest: the everyday things, yes (wood, stone,
     * food, coal, iron: what a base's storage is there for); the dear things (worth base.their_dear_worth and up: diamonds, pearls,
     * rods, enchanted books, golden apples) only on their order or for the job they gave him. Anyone else's chest: never.
     */
    public static boolean mayTake(ClaudeEntity g, BlockPos p, Item it) {
        Owner o = ownerOf(g, p); if (o == null) return true;
        if (!shares(g, p)) return false;
        boolean dear = ClaudeLife.lootValue(new ItemStack(it)) >= w("base.their_dear_worth", 8);
        return !dear || g.commandActive || !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done");
    }
    /**
     * Where a deposit goes in the base he shares, like with like, the way a guest keeps the owner's sorting: the chest that already
     * holds the most kinds of what he's putting away (by his look into each), else the one with the most room; null when he shares none.
     */
    public static BlockPos sharedChestFor(ClaudeEntity g, ServerLevel level, java.util.Collection<Item> kinds, BlockPos not) {
        BlockPos best = null; int bestScore = -1;
        for (BlockPos c : sharedChests(g, level)) {
            if (c.equals(not) || !level.isLoaded(c) || !(level.getBlockEntity(c) instanceof Container box)) continue;
            ChestLedger.Entry e = ChestLedger.entry(g, c); int same = 0, free = 0;
            if (e != null) for (Item k : kinds) if (e.items().containsKey(k)) same++;
            for (int i = 0; i < box.getContainerSize(); i++) if (box.getItem(i).isEmpty()) free++;
            if (free == 0 && same == 0) continue;
            int score = same * 100 + free;
            if (score > bestScore) { bestScore = score; best = c; }
        }
        return best;
    }

    /** Sharing begins (or goes on): their chests looked into once each, the way anyone shown a storage room looks through it, so his plans know what is there. */
    private static void settle(ClaudeEntity g, ServerPlayer host, ServerLevel level, Theirs t) {
        UUID was = hosts.put(g.getUUID(), host.getUUID());
        if (!host.getUUID().equals(was)) { ClaudeMod.LOGGER.info("[Claude base] sharing {}'s base at {}: {} chest(s), {} station(s), {}; no house of his own (BaseChoice.settle)", t.owner(), t.centre().toShortString(), t.chests().size(), t.stations().size(), t.bed() == null ? "no bed of theirs known" : "their bed at " + t.bed().toShortString());
            g.noteDoing("basing with " + t.owner() + " at their place: using their storage and stations, no house of my own"); }
        if (!g.tasks.isEmpty() || !g.skillQueue.isEmpty() || g.commandActive) return;
        java.util.Set<BlockPos> seen = lookedAt.computeIfAbsent(g.getUUID(), k -> new java.util.HashSet<>());
        for (BlockPos c : t.chests()) { if (ChestLedger.knows(g, c) || !seen.add(c) || c.distSqr(g.blockPosition()) > 32 * 32) continue;
            g.tasks.add(new Task.GoTo(c, 2)); g.tasks.add(new Task.Chest(c, false, null));
            ClaudeMod.LOGGER.info("[Claude base] a first look into {}'s chest at {} (BaseChoice.settle)", t.owner(), c.toShortString()); }
    }

    // ---------------------------------------------------------------- where he bases: the priced choice

    /** What a run's safehouse takes, in seconds: its blocks to set, its main block (the one he has most of: stone or wood) and its stations' stuff he is short of, his pack and chests counted. */
    static double safeS(ClaudeEntity g, ServerLevel level, BuildSpec.Plan plan, StringBuilder why) {
        int main = 0, fur = 0, chest = 0, table = 0, door = 0;
        for (var c : plan.cells()) { var s = c.state(); if (s.isAir()) continue; if (s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) main++; else if (s.is(net.minecraft.world.level.block.Blocks.FURNACE)) fur++; else if (s.is(net.minecraft.world.level.block.Blocks.CHEST)) chest++; else if (s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) table++; else if (s.is(net.minecraft.tags.BlockTags.DOORS)) door++; }
        java.util.function.ToIntFunction<java.util.function.Predicate<ItemStack>> have = want -> { int n = g.inventory.count(want); for (var sp : ChestLedger.where(g, level, want)) n += sp.count(); return n; };
        int cob = have.applyAsInt(s -> s.is(Items.COBBLESTONE) || s.is(Items.COBBLED_DEEPSLATE)), wood = have.applyAsInt(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)) + 4 * have.applyAsInt(s -> s.is(net.minecraft.tags.ItemTags.LOGS));
        int plankNeed = 8 * Math.max(0, chest - have.applyAsInt(s -> s.is(Items.CHEST))) + 4 * Math.max(0, table - have.applyAsInt(s -> s.is(Items.CRAFTING_TABLE))) + door, cobNeed = 8 * Math.max(0, fur - have.applyAsInt(s -> s.is(Items.FURNACE)));
        if (cob >= wood) cobNeed += main; else plankNeed += main; // (its walls, floor and roof of the one he has most of, as the build picks it)
        int cobShort = Math.max(0, cobNeed - cob), logsShort = (Math.max(0, plankNeed - wood) + 3) / 4, cells = plan.blocks();
        why.append("my safehouse: ").append(logsShort).append(" logs to chop, ").append(cobShort > 0 ? cobShort + " cobble to dig, " : "").append(cells).append(" blocks to set");
        return logsShort * w("base.s_per_log", 5) + cobShort * w("base.s_per_cobble", 2) + cells * w("base.s_per_block", 0.8);
    }

    /** What his house still takes, in seconds: the wood and stone he is short of (his pack and chests counted), and every block still to set. */
    static double buildS(ClaudeEntity g, ServerLevel level, HouseBlueprint h, boolean fresh, StringBuilder why) {
        int planks = 0, logs = 0, cobble = 0, cells = 0;
        boolean loaded = !fresh && level.isLoaded(h.centre());
        for (var e : h.cells().entrySet()) { HouseBlueprint.Role r = e.getValue();
            if (r == HouseBlueprint.Role.FOUNDATION || r == HouseBlueprint.Role.STEP || r == HouseBlueprint.Role.INTERIOR || r == HouseBlueprint.Role.WINDOW || h.spareFurnace(e.getKey())) continue;
            if (loaded && h.rightBlock(level, e.getKey(), r)) continue;
            if (r == HouseBlueprint.Role.DOOR && !e.getKey().equals(h.doorCell()) || r == HouseBlueprint.Role.BED && (!e.getKey().equals(h.bedFoot()) || com.claudemod.director.ClaudeLife.bedToHand(g, level) == null)) continue; // (a bed with none to hand waits for a flock he passes: not a block to set, live 17:28 12-14 "1 blocks to set" sent him back to his house for it)
            cells++;
            switch (r) { case POST -> logs++; case WALL, ROOF -> planks++; case DOOR -> planks += 2; case CHEST -> planks += 8; case TABLE -> planks += 4; case BED -> planks += 3; case FURNACE -> cobble += 8; default -> {} }
        }
        java.util.function.ToIntFunction<java.util.function.Predicate<ItemStack>> have = want -> { int n = g.inventory.count(want); for (var sp : ChestLedger.where(g, level, want)) n += sp.count(); return n; };
        int haveLogs = have.applyAsInt(s -> s.is(net.minecraft.tags.ItemTags.LOGS)), havePlanks = have.applyAsInt(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)) + 8 * have.applyAsInt(s -> s.is(Items.CHEST)) + 4 * have.applyAsInt(s -> s.is(Items.CRAFTING_TABLE));
        int haveCobble = have.applyAsInt(s -> s.is(Items.COBBLESTONE) || s.is(Items.COBBLED_DEEPSLATE)) + 8 * have.applyAsInt(s -> s.is(Items.FURNACE));
        int logsShort = Math.max(0, logs + (Math.max(0, planks - havePlanks) + 3) / 4 - haveLogs), cobbleShort = Math.max(0, cobble - haveCobble);
        double s = logsShort * w("base.s_per_log", 5) + cobbleShort * w("base.s_per_cobble", 2) + cells * w("base.s_per_block", 0.8);
        why.append(logsShort).append(" logs to chop, ").append(cobbleShort > 0 ? cobbleShort + " cobble to dig, " : "").append(cells).append(" blocks to set");
        return s;
    }

    /**
     * The choice, made now: his own house (what it still takes to build, the walk to it, the dark it would run into), the base of
     * the player he's with (the walks between it and his work), or his nook a while longer (base.wait_s: a stretch more without
     * sorted storage, a roof and a bed by his chests). Their word (base_role own/shared) puts base.their_word_s on the other side.
     */
    public static Pick decide(ClaudeEntity g, ServerPlayer player, ServerLevel level) {
        read(g, level, player);
        String role = g.pref("base_role", "auto");
        List<Decide.Option> opts = new ArrayList<>();
        boolean overworld = level.dimension() == Level.OVERWORLD;
        BlockPos work = g.blueprint != null && !g.blueprint.isEmpty() ? g.blueprint.entrance : g.stairStart != null ? g.stairStart : g.blockPosition();
        double word = w("base.their_word_s", 7200);
        // his own house
        boolean stoneAge = g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.SwordItem && !x.is(Items.WOODEN_SWORD)) > 0 && Kit.food(g) >= 2;
        Integer failed = noSite.get(g.getUUID());
        HouseBlueprint h = g.house;
        if (h != null && level.isLoaded(h.centre()) && (h.complete(level) || h.coverStands(level))) opts.add(Decide.Option.of("my own house", "shared".equals(role) ? word : 0, "it stands at " + h.centre().toShortString() + (h.complete(level) ? "" : ", walls, roof and door, short of its design: its upkeep mends the rest") + ("shared".equals(role) ? "; they said we base together" : ""))); // (a house that shuts him in is his house: World 21's, its chimney grown on load, was "my own house out (no stone sword ...)" all run, rehearsal s1-2a37 12-18; stage 2248)
        else if (!overworld) opts.add(Decide.Option.out("my own house", "not in the overworld"));
        else if (!stoneAge) opts.add(Decide.Option.out("my own house", "no stone sword and two meals yet: wood, food and stone tools come first"));
        else if (h == null && failed != null && g.tickCount - failed < 20 * w("base.no_site_wait_s", 1200)) opts.add(Decide.Option.out("my own house", "no flat spot for it near my mine at my last look, " + (g.tickCount - failed) / 20 + " s ago"));
        else {
            HouseBlueprint plan = h; if (plan == null) { plan = new HouseBlueprint(work, net.minecraft.core.Direction.NORTH); plan.storeRoom = true; } // (not sited yet: the whole bill, by his work)
            StringBuilder why = new StringBuilder(); double build = h == null && com.claudemod.director.ClaudeLife.safehouseRun(g) ? safeS(g, level, com.claudemod.director.ClaudeLife.safehousePlan(g, level), why) : buildS(g, level, plan, h == null, why); // (a timed run's house is the safehouse: priced as it, not the full house's 250 blocks and 40-70 logs that flipped to "no base yet" at every dusk, World 21)
            double walk = 2 * Math.sqrt((h != null ? h.centre() : work).distSqr(g.blockPosition())) / Decide.sprint(); // there, and back to what he was at
            long tod = level.getDayTime() % 24000; boolean darkNow = !level.dimensionType().hasFixedTime() && tod >= Decide.darkAt(level, tod) && tod < 23460;
            double out = Math.min(build + walk, darkNow ? (23460 - tod) / 20.0 : w("base.stretch_s", 120)); // by day the next stretch of it (he chooses again every half minute, and stops when the dark comes); in the dark already, all of it till dawn
            double dark = Decide.hpS(g, 0, Decide.danger(g, level, tod, out, 0), Decide.throughArmor(g, Decide.hitHp()));
            double order = g.commandActive ? w("base.mid_order_s", 3600) : 0;
            opts.add(Decide.Option.of("my own house", build + walk + dark + order + ("shared".equals(role) ? word : 0),
                    why + (walk >= 1 ? ", " + Math.round(walk) + " s there and back" : "") + (dark >= 1 ? ", ~" + Math.round(dark) + " s of risk in the dark" : "") + (order > 0 ? ", their order running" : "") + ("shared".equals(role) ? "; they said we base together" : "")));
        }
        // the base of the player he's with
        Theirs t = overworld ? theirs(g, level, player) : null; String theirName = player == null ? "their" : player.getName().getString() + "'s";
        if (t == null) opts.add(Decide.Option.out("share " + theirName + " base", player == null ? "nobody I'm with" : !overworld ? "not in the overworld" : player.isSpectator() && book(g).isEmpty() ? "they're spectating: no chest, bed or station of theirs known" : "no base of theirs known (no chest of theirs with a bed or a station by it)"));
        else { double trips = w("base.share_trips", 6), each = 2 * Math.sqrt(t.centre().distSqr(work)) / Decide.sprint();
            opts.add(Decide.Option.of("share " + theirName + " base", trips * each + ("own".equals(role) ? word : 0), t.chests().size() + " chest(s) and " + t.stations().size() + " station(s) of theirs at " + t.centre().toShortString() + ", " + (int) Math.sqrt(t.centre().distSqr(work)) + " blocks from my work: ~" + Math.round(trips) + " round trips" + ("own".equals(role) ? "; they said to keep my own" : ""))); }
        // his nook (or nothing) a while longer
        boolean nook = g.nook != null || !g.nooks.isEmpty();
        opts.add(Decide.Option.of(nook ? "my mine nook for now" : "no base yet", w("base.wait_s", 1200), "a stretch more without sorted storage, a roof and a bed by my chests"));

        Decide.Option best = null; for (Decide.Option o : opts) if (o.no() == null && (best == null || o.s() < best.s())) best = o;
        Pick pick = best == null || best == opts.get(2) ? Pick.WAIT : best == opts.get(0) ? Pick.OWN : Pick.SHARED;
        List<String> said = new ArrayList<>(); for (Decide.Option o : opts) said.add(o.no() != null ? o.name() + ": no (" + o.no() + ")" : o.name() + " ~" + Math.round(o.s()) + " s (" + o.detail() + ")");
        String key = pick + "|" + role + "|" + opts.get(0).no() + "|" + opts.get(1).no();
        boolean say = !key.equals(saidKey.get(g.getUUID())) || g.tickCount - saidTick.getOrDefault(g.getUUID(), -100000) > 20 * 600;
        if (say) { saidKey.put(g.getUUID(), key); saidTick.put(g.getUUID(), g.tickCount); Decide.choose(g, "base", "role " + role, true, opts); }
        Pick before = picks.put(g.getUUID(), pick);
        lines.put(g.getUUID(), "base (role " + role + "): chose " + (best == null ? "nothing" : best.name()) + ". " + String.join("; ", said));
        if (pick == Pick.SHARED) settle(g, player, level, t); else if (before == Pick.SHARED) { hosts.remove(g.getUUID()); ClaudeMod.LOGGER.info("[Claude base] no longer sharing a base: {} (BaseChoice.decide)", best == null ? "nothing chosen" : best.name()); }
        return pick;
    }

    // ---------------------------------------------------------------- his save

    public static CompoundTag save(ClaudeEntity g) {
        CompoundTag t = new CompoundTag(); ListTag l = new ListTag();
        for (var e : book(g).entrySet()) { CompoundTag c = new CompoundTag(); c.putLong("p", e.getKey().asLong()); c.putString("n", e.getValue().name()); c.putUUID("u", e.getValue().id()); c.putString("h", e.getValue().how()); c.putString("d", e.getValue().dim()); c.putBoolean("c", e.getValue().chest()); l.add(c); }
        t.put("owners", l);
        UUID host = hosts.get(g.getUUID()); if (host != null && pick(g) == Pick.SHARED) t.putUUID("host", host);
        return t;
    }
    public static void load(ClaudeEntity g, CompoundTag t) {
        Map<BlockPos, Owner> b = book(g); b.clear();
        for (Tag x : t.getList("owners", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; b.put(BlockPos.of(c.getLong("p")), new Owner(c.getString("n"), c.getUUID("u"), c.getString("h"), c.getString("d"), c.getBoolean("c"))); }
        if (t.hasUUID("host")) { hosts.put(g.getUUID(), t.getUUID("host")); picks.put(g.getUUID(), Pick.SHARED); }
    }
}
