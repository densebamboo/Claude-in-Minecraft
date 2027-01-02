package com.claudemod.entity.life;

import java.util.AbstractSet;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Structures;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.nav.ActionPath;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Whose a block, a creature or a thing on the ground is: one answer for his walks, his digs and his head's tools (audit
 * 2026-12-21, finding 8). It was three: the last 500 blocks a player put down since the start, his book of chests and beds, and a
 * box round his own house's middle; after a restart a player's house was nobody's.
 *
 * What a player puts down is kept with each dimension's own saved data, no limit, till someone breaks it or he puts a block of his
 * there. A fact, never a permission: it reads no chat, no goal and no step. Who may touch what is the asker's to settle, on words
 * the owner said (Consent on the old head, mind.Tools on the new).
 */
public final class Owners {
    private Owners() {}

    public record Who(UUID id, String name) {}
    private static final String FILE = "claude_owners", TAG = "claude:owner";

    // ---------------------------------------------------------------- what players put down, saved with the dimension

    static final class Put { String name; final LongOpenHashSet at = new LongOpenHashSet(); Put(String name) { this.name = name; } }
    static final class Ledger extends SavedData {
        static final SavedData.Factory<Ledger> FACTORY = new SavedData.Factory<>(Ledger::new, Ledger::load);
        final Map<UUID, Put> by = new LinkedHashMap<>(); final Set<BoundingBox> down = new HashSet<>(); final LongOpenHashSet his = new LongOpenHashSet(); // (what he put down himself: no player's, so in none of `by`)
        it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap near; int counted; // (how many of them in each part of the world, for `lived`; not saved)
        static Ledger load(CompoundTag t, HolderLookup.Provider r) {
            Ledger l = new Ledger();
            for (Tag x : t.getList("players", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; Put p = new Put(c.getString("name")); for (long q : c.getLongArray("at")) p.at.add(q); l.by.put(c.getUUID("id"), p); }
            for (Tag x : t.getList("down", Tag.TAG_INT_ARRAY)) { int[] c = ((IntArrayTag) x).getAsIntArray(); l.down.add(new BoundingBox(c[0], c[1], c[2], c[3], c[4], c[5])); }
            for (long q : t.getLongArray("his")) l.his.add(q); return l;
        }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
            ListTag l = new ListTag();
            for (var e : by.entrySet()) { CompoundTag c = new CompoundTag(); c.putUUID("id", e.getKey()); c.putString("name", e.getValue().name); c.putLongArray("at", e.getValue().at.toLongArray()); l.add(c); }
            ListTag d = new ListTag(); for (BoundingBox b : down) d.add(new IntArrayTag(new int[] {b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()}));
            t.put("players", l); t.put("down", d); t.putLongArray("his", his.toLongArray()); return t;
        }
        void drop(BlockPos p) { long k = p.asLong(); for (Put x : by.values()) if (x.at.remove(k)) setDirty(); if (his.remove(k)) setDirty(); }
    }
    /** Nobody has put anything down or said a word yet: the arena the last stage's players built in is laid afresh (tests). */
    public static void resetForTest(MinecraftServer server) { for (ServerLevel l : server.getAllLevels()) { ledger(l).by.clear(); ledger(l).down.clear(); ledger(l).his.clear(); } FELLED.clear(); OUT.clear(); Consent.forgetLines(); }
    /** The record as a restart leaves it: written out, read back (tests). */
    public static void restartForTest(ServerLevel level) { Ledger l = ledger(level); level.getDataStorage().set(FILE, Ledger.load(l.save(new CompoundTag(), level.registryAccess()), level.registryAccess())); OUT.clear(); }
    private static Ledger ledger(ServerLevel level) { return level.getDataStorage().computeIfAbsent(Ledger.FACTORY, FILE); }

    /** A building was set down whole in that box, by a mod's code or a command (mixin.SetDownMixin). */
    public static void down(ServerLevel level, BoundingBox box) { Ledger l = ledger(level); if (l.down.add(box)) l.setDirty(); }
    /** That player put a block down there: theirs from now on, whoever's it was. */
    public static void put(ServerPlayer who, ServerLevel level, BlockPos p) { put(new Who(who.getUUID(), name(who)), level, p); }
    private static void put(Who who, ServerLevel level, BlockPos p) {
        Ledger l = ledger(level); l.drop(p); Put x = l.by.computeIfAbsent(who.id(), k -> new Put(who.name())); x.name = who.name(); x.at.add(p.asLong()); l.setDirty();
    }
    private record Out(Who who, Block block) {}
    /** Blocks of theirs he has taken out: the same block put back there is theirs again (a wall cut for his way and closed behind him). */
    private static final Map<GlobalPos, Out> OUT = new HashMap<>(); // shortcut: not saved, a restart between the cut and the put-back leaves the block nobody's; save it with the ledger if a log ever shows one
    /** The player whose block stands there by the record alone; null: none. */
    public static Who at(Level level, BlockPos p) {
        if (!(level instanceof ServerLevel sl)) return null; long k = p.asLong();
        for (var e : ledger(sl).by.entrySet()) if (e.getValue().at.contains(k)) return new Who(e.getKey(), e.getValue().name);
        return null;
    }
    /** What that player put down in this dimension: the record itself, read-only, not a copy. */
    public static Set<BlockPos> placed(ServerPlayer who, Level level) { Put x = level instanceof ServerLevel sl ? ledger(sl).by.get(who.getUUID()) : null; return x == null ? Set.of() : view(List.of(x)); }
    /** What any player put down here. */
    public static Set<BlockPos> placed(Level level) { return level instanceof ServerLevel sl ? view(ledger(sl).by.values()) : Set.of(); }
    private static Set<BlockPos> view(Collection<Put> of) {
        return new AbstractSet<>() {
            @Override public boolean contains(Object o) { return o instanceof BlockPos p && of.stream().anyMatch(x -> x.at.contains(p.asLong())); }
            @Override public int size() { return of.stream().mapToInt(x -> x.at.size()).sum(); }
            @Override public Iterator<BlockPos> iterator() { return of.stream().flatMapToLong(x -> x.at.longStream()).mapToObj(BlockPos::of).iterator(); }
        };
    }

    /** People live or work there: a dozen blocks at least that players or he put down to stay, in that part of the world (16 to a side) and the ones round it. */
    public static boolean lived(ClaudeEntity g, BlockPos p) {
        Ledger l = ledger(g.serverLevel()); int all = l.his.size() + l.by.values().stream().mapToInt(x -> x.at.size()).sum(), n = 0;
        if (l.near == null || Math.abs(all - l.counted) >= 8) { l.near = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap(); l.counted = all; l.by.values().forEach(x -> x.at.forEach((long k) -> l.near.addTo(SectionPos.blockToSection(k), 1))); l.his.forEach((long k) -> { if (!com.claudemod.body.Body.sets(g, BlockPos.of(k))) l.near.addTo(SectionPos.blockToSection(k), 1); }); }
        for (SectionPos s : SectionPos.cube(SectionPos.of(p), 1).toList()) n += l.near.get(s.asLong());
        return n >= 12;
    }

    /** He put the block there down himself, whenever that was. */
    public static boolean hisOwn(ServerLevel level, BlockPos p) { return ledger(level).his.contains(p.asLong()); }

    /** Whose work a block is that he may take but had better go round: "you built", or "looks built" (neither ground nor growth, no part of what the game generated, and nobody is on record for it: all he built before 12-24 is that). null: none, or down only for now. */
    public static String work(ClaudeEntity g, BlockPos p) {
        ServerLevel l = g.serverLevel(); if (com.claudemod.body.Body.sets(g, p)) return null; if (hisOwn(l, p)) return "you built"; BlockState s = l.getBlockState(p);
        return !s.getCollisionShape(l, p).isEmpty() && (s.is(BlockTags.LOGS_THAT_BURN) ? !grew(l, p) : !com.claudemod.director.PlaceCard.land(l, p, s)) && Structures.piecesNear(l, p, 0).stream().noneMatch(x -> x.box().isInside(p)) ? "looks built" : null;
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof ServerPlayer who) || who instanceof FakePlayer) return; // (a machine's hand: nobody's by it)
        Set<BlockPos> at = new HashSet<>(Set.of(e.getPos())); if (e instanceof BlockEvent.EntityMultiPlaceEvent m) for (var s : m.getReplacedBlockSnapshots()) at.add(s.getPos()); // (a bed or a door: both halves)
        for (BlockPos p : at) {
            Out o = OUT.remove(GlobalPos.of(level.dimension(), p));
            if (!ClaudeEntity.isClaude(who)) put(who, level, p); else if (o != null && level.getBlockState(p).is(o.block())) put(o.who(), level, p); else { Ledger l = ledger(level); l.drop(p); l.his.add(p.asLong()); l.setDirty(); }
        }
    }
    /** A blast tells nobody of each block it takes. */
    public static void onBlast(ExplosionEvent.Detonate e) { if (e.getLevel() instanceof ServerLevel level && e.getExplosion().interactsWithBlocks()) for (BlockPos p : e.getAffectedBlocks()) ledger(level).drop(p); }
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        Who w = ClaudeEntity.isClaude(e.getPlayer()) ? at(level, e.getPos()) : null; if (w != null && !(e.getPlayer() instanceof ClaudeEntity g && com.claudemod.mind.Broken.ordered(g, e.getPos(), e.getState())) /* (what he sets there later is his: 12-25 02:20) */) OUT.put(GlobalPos.of(level.dimension(), e.getPos()), new Out(w, e.getState().getBlock()));
        if (e.getState().is(BlockTags.LOGS) && grew(level, e.getPos())) for (BlockPos q : BlockPos.betweenClosed(e.getPos().offset(-1, -1, -1), e.getPos().offset(1, 1, 1))) if (level.getBlockState(q).is(e.getState().getBlock())) FELLED.add(GlobalPos.of(level.dimension(), q.immutable()));
        FELLED.remove(GlobalPos.of(level.dimension(), e.getPos())); ledger(level).drop(e.getPos());
    }
    /** A sapling somebody planted grows: the tree is a tree, chopped and replanted like any. */
    public static void onGrow(BlockGrowFeatureEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return; ledger(level).drop(e.getPos());
        for (BlockPos q : BlockPos.betweenClosed(e.getPos().offset(-1, 0, -1), e.getPos().offset(1, 0, 1))) if (level.getBlockState(q).is(BlockTags.SAPLINGS)) ledger(level).drop(q);
    }

    // ---------------------------------------------------------------- things on the ground

    /** Thrown down: still theirs, wherever they go; thrown at him from close by, it's his. */
    public static void onToss(ItemTossEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || ClaudeEntity.isClaude(p) || p instanceof FakePlayer) return;
        double near = Weights.w("owners.given_blocks", 6);
        for (ClaudeEntity c : p.level().getEntitiesOfClass(ClaudeEntity.class, p.getBoundingBox().inflate(near))) { var to = c.getBoundingBox().getCenter().subtract(p.getEyePosition()); if (to.length() <= near && to.normalize().dot(p.getLookAngle()) >= 0.7) return; }
        e.getEntity().getPersistentData().putUUID(TAG, p.getUUID());
    }
    /** What a player's death scatters stays theirs. */
    public static void onDeathDrops(LivingDropsEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !ClaudeEntity.isClaude(p)) for (ItemEntity i : e.getDrops()) i.getPersistentData().putUUID(TAG, p.getUUID());
    }

    // ---------------------------------------------------------------- whose is it

    /** Whose block that is: a player's name, or null for nobody's and his own. */
    public static String whose(ClaudeEntity g, BlockPos p) { Who w = who(g, p); return w == null ? null : w.name(); }

    public static Who who(ClaudeEntity g, BlockPos p) {
        ServerLevel level = (ServerLevel) g.level(); if (!FarSight.there(level, p)) return at(level, p);
        BlockState s = level.getBlockState(p); if (s.isAir() || !s.getFluidState().isEmpty() && s.getCollisionShape(level, p).isEmpty()) return null;
        if (g.storageChests.contains(p) || ClaudeLife.junkChests(g).contains(p) || ClaudeLife.anyNookChest(g, p)) return null; // (his to use, whoever set it down for him)
        boolean station = s.hasBlockEntity() || BaseChoice.station(s);
        if (!station && ClaudeLife.isMineCell(g, p)) return null; // (a block somebody dropped in his tunnel is his to clear)
        Who w = at(level, p); if (w != null) return w;
        if (BaseChoice.mine(g, p) || g.myStations.contains(p)) return null;
        if (s.is(BlockTags.BEDS)) for (ServerPlayer x : level.players()) if (!ClaudeEntity.isClaude(x)) { BlockPos b = BaseChoice.theirBed(g, level, x); if (b != null && (b.equals(p) || b.equals(p.relative(BedBlock.getConnectedDirection(s))))) return new Who(x.getUUID(), name(x)); } // (theirs by sleeping in it)
        var o = BaseChoice.book(g).get(p); if (o != null && o.dim().equals(BaseChoice.dim(level))) return new Who(o.id(), o.name());
        return ActionPath.madeBlock(s) ? home(g, level, p) : null;
    }
    /** Why that block had better stay, in words, or null: a person's, part of a building, or a log no tree grew. The one question before the new body breaks anything; `theirs` in his call goes past it. */
    public static String stays(ClaudeEntity g, BlockPos p) {
        String who = whose(g, p); if (who != null) return who + "'s"; ServerLevel l = (ServerLevel) g.level(); BlockState s = l.getBlockState(p);
        if (built(g, l, p, s)) return "part of a building that isn't yours";
        BlockPos up = p.above(); if (light(l, up, l.getBlockState(up))) { String on = stays(g, up); if (on != null) return on; } // (what grows on it goes with it)
        return s.is(BlockTags.LOGS_THAT_BURN) /* (a huge fungus has no leaves) */ && !grew(l, p) && !his(g, l, p) ? "no tree's, so maybe somebody's (`theirs` takes it all the same)" : null;
    }
    /** Gone at a touch, and nothing to bump into: a plant, a torch. */
    public static boolean light(net.minecraft.world.level.BlockGetter l, BlockPos p, BlockState s) { return !s.isAir() && s.getDestroySpeed(l, p) == 0 && s.getCollisionShape(l, p).isEmpty(); }
    /** Logs of trees somebody began to fell: the last of one has no leaves near it any more. */
    private static final Set<GlobalPos> FELLED = new HashSet<>(); // shortcut: not saved, after a restart such a last log is "no tree's"; save it with the ledger if a log ever shows one
    /** A tree's: leaves that grew touch it, or a log it hangs together with. */
    private static boolean grew(ServerLevel level, BlockPos p) {
        if (FELLED.contains(GlobalPos.of(level.dimension(), p))) return true; Set<BlockPos> logs = new HashSet<>(Set.of(p)); ArrayDeque<BlockPos> next = new ArrayDeque<>(logs);
        while (!next.isEmpty() && logs.size() < 300) { BlockPos c = next.pop(); for (BlockPos q : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
            BlockState s = level.getBlockState(q); if (s.getBlock() instanceof LeavesBlock && !s.getValue(LeavesBlock.PERSISTENT)) return true; if (s.is(BlockTags.LOGS) && !logs.contains(q)) { logs.add(q.immutable()); next.push(q.immutable()); } } }
        return false;
    }
    /** Part of a building nobody is on record for. The Nether's and the End's own structures are nobody's; so is a mineshaft (Structures knows it, and doesn't count it as kept). */
    public static boolean built(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState s) {
        if (level.dimension() == Level.NETHER || level.dimension() == Level.END || s.is(BlockTags.CROPS) || s.is(BlockTags.LOGS) && ActionPath.naturalTree(level, p)) return false;
        return (ActionPath.structureDigOk(level, p) || ActionPath.structureBlock(level, p) || (ActionPath.madeBlock(s) || !com.claudemod.director.PlaceCard.land(level, p, s) && !s.getCollisionShape(level, p).isEmpty()) && (ledger(level).down.stream().anyMatch(x -> x.isInside(p)) || Structures.piecesNear(level, p, 0).stream().anyMatch(x -> x.box().isInside(p) && Structures.key(x.id()) == null))) && !his(g, level, p); // (any mod's building: a piece the game generated there, and a block that is neither ground nor growth by the game's own tags)
    }
    /** Somebody made that, whoever, he too: what blows up there takes it from them. */
    public static boolean made(ClaudeEntity g, BlockPos p) { ServerLevel l = (ServerLevel) g.level(); BlockState s = l.getBlockState(p); return !s.isAir() && (ActionPath.madeBlock(s) || s.hasBlockEntity() || whose(g, p) != null || his(g, l, p)); }
    /** He put it there himself. */
    private static boolean his(ClaudeEntity g, ServerLevel level, BlockPos p) {
        return BaseChoice.mine(g, p) || com.claudemod.director.Primitives.ownBuild(g, p) != null || com.claudemod.body.Body.sets(g, p) || com.claudemod.mind.Job.sets(g, GlobalPos.of(level.dimension(), p));
    }
    /** A made block by a bed, chest or station somebody set up, none of a generated building's: their house, though nobody recorded them building it. */
    private static Who home(ClaudeEntity g, ServerLevel level, BlockPos p) {
        int r = (int) Weights.w("base.by_bed_blocks", 8);
        for (var e : BaseChoice.book(g).entrySet()) { BlockPos q = e.getKey(); var o = e.getValue();
            if (o.how().equals("saw them use it") || !o.dim().equals(BaseChoice.dim(level)) || Math.abs(q.getX() - p.getX()) > r || Math.abs(q.getY() - p.getY()) > r || Math.abs(q.getZ() - p.getZ()) > r) continue; // (a chest they only opened says nothing of the walls round it)
            for (var pc : Structures.piecesNear(level, p, 0)) if (pc.box().isInside(p)) return null;
            return new Who(o.id(), o.name()); }
        return null;
    }

    /** Whose creature or thing that is: a player's name (a player is their own), or null for nobody's and his own. */
    public static String whose(ClaudeEntity g, Entity e) {
        if (e == g) return null;
        if (e instanceof ServerPlayer p) return name(p);
        UUID id = null;
        if (e instanceof ItemEntity i) {
            if (g.getUUID().equals(i.getTarget())) return null; // (given to him by the game itself)
            if (i.getPersistentData().hasUUID(TAG)) id = i.getPersistentData().getUUID(TAG);
        } else if (e instanceof OwnableEntity o && o.getOwnerUUID() != null) id = o.getOwnerUUID();
        else if (e instanceof Leashable l && l.getLeashHolder() instanceof ServerPlayer p) id = p.getUUID();
        else if (e instanceof Leashable l && l.getLeashHolder() instanceof LeashFenceKnotEntity k) return whose(g, k.getPos());
        else if (e instanceof Animal) return pennedBy(g, e);
        return id == null || id.equals(g.getUUID()) ? null : name(g.getServer(), id);
    }
    /** Who shut that animal in: the ground it can walk is closed off within owners.pen_cells, and at least half of what closes it (owners.pen_share) is one player's. Null: it can get out, or nobody's. */
    private static String pennedBy(ClaudeEntity g, Entity a) {
        ServerLevel level = (ServerLevel) g.level(); int most = (int) Weights.w("owners.pen_cells", 256); Set<BlockPos> shut = new HashSet<>();
        ArrayDeque<BlockPos> left = new ArrayDeque<>(); Set<BlockPos> seen = new HashSet<>(); left.add(a.blockPosition()); seen.add(a.blockPosition());
        while (!left.isEmpty()) { BlockPos c = left.poll(); if (seen.size() > most) return null;
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = c.relative(d); if (!FarSight.there(level, n)) return null;
                var sh = level.getBlockState(n).getCollisionShape(level, n);
                if (!sh.isEmpty()) { if (sh.max(Direction.Axis.Y) > 1 || !level.getBlockState(n.above()).getCollisionShape(level, n.above()).isEmpty()) { shut.add(n); continue; } n = n.above(); } // (a fence, or two high; one high is a step up)
                else if (level.getBlockState(n.below()).getCollisionShape(level, n.below()).isEmpty()) n = n.below(); // (a step down)
                if (seen.add(n)) left.add(n); } }
        Map<String, Integer> by = new HashMap<>(); for (BlockPos q : shut) { String w = whose(g, q); if (w != null) by.merge(w, 1, Integer::sum); }
        return by.entrySet().stream().filter(e -> e.getValue() >= Weights.w("owners.pen_share", 0.5) * shut.size()).max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    private static String name(ServerPlayer p) { return p.getGameProfile().getName(); }
    /** A player's name, on or off; "someone" when the server never knew it. */
    private static String name(MinecraftServer server, UUID id) {
        ServerPlayer on = server.getPlayerList().getPlayer(id); if (on != null) return name(on);
        for (ServerLevel l : server.getAllLevels()) { Put x = ledger(l).by.get(id); if (x != null) return x.name; }
        var c = server.getProfileCache(); return c == null ? "someone" : c.get(id).map(com.mojang.authlib.GameProfile::getName).orElse("someone");
    }
}
