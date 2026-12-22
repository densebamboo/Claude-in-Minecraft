package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Every block he puts down for now (2026-10-30, world 14 day one, the user: "he's left quite a bit of litter lol", "mostly
 * crafting tables", "it should log everything he places 'temporarily'", "and when, and where, and what he was thinking before
 * during and after"). One record, fed by the place event itself, so nothing he puts down is missed whichever code path put it:
 * a table, a furnace, a step, a pillar, a bridge, a scaffold block, a cover block, a nerd-pole, a torch out in the world. What
 * belongs to one of his builds (his mine's blueprint and cells, his house, farm, nook, notches, junk chests, a station at his
 * base) is no temporary block and never goes on it; nor a plug (a block into water or lava) or a fill (a hole in the ground).
 *
 * Each entry: where, what, why, when (game time), BEFORE (the step and task that put it, the goal), DURING (his skill line
 * then, and the latest one when it's checked), AFTER (when and how it came back up, or why it's still standing). It comes back up
 * when the job that needed it is done: at the start of his next step (a table the moment the crafting is over), when he's idle
 * near it, or when he walks off past it (the old take-down rules, fed from here). One he can't get to stays on, with the reason,
 * and gets another go when he's been away and comes back by it; never a give-up count. One he left behind is litter: in the log,
 * the trace and his situation text, with its place. Dirt put down as a step into a hill may stay (the user's rule); a dirt pillar
 * or a line of dirt over flat ground may not. Saved with his mine record ("temps"), so a restart forgets nothing.
 *
 * Also here: trees he started and couldn't finish (logs still standing): owed, with the reason, back for them when he's by it.
 */
public final class TempLedger {
    private TempLedger() {}

    public static final class Entry {
        public final BlockPos pos; public final String item, why; public final long at; // game time put down
        public String before, during, now = "", after = "", blocked = ""; public boolean reported; public int triedAt = -1; public boolean awayAfterTry;
        boolean told; // (his mind has heard of it: left. Not saved: after a relaunch he hears of it once more)
        public boolean nearSeen; // (he stood by it this session: his walk off from it, with it still up, said once; not saved)
        public boolean deferred; // (waits for his next stop: a job was on and it wasn't in his way; the idle tidy takes it from anywhere, priced)
        public int fetchS, leaveS, costS; public BlockPos fetchFrom, costFrom; // a go at it under way: what the go and leaving it were priced at (s), and where he set off. costS, costFrom: what his last go from there cost with it still up (shortcut: kept in memory, a relaunch prices it by its way again; save it with the entry when a run shows a relaunch between two goes)
        public BlockPos footFor; // the dig this block was set under his feet for, in water: no plug, and its drop floats (shortcut: not saved, after a relaunch it reads as a pillar's block with water by it and stays; save it with the entry if that ever leaves one standing)
        Entry(BlockPos pos, String item, String why, long at, String before, String during) { this.pos = pos; this.item = item; this.why = why; this.at = at; this.before = before; this.during = during; }
        public String toString() { return item + " (" + why + ") at " + pos.toShortString(); }
    }
    /** A tree he started on with logs still up: the base, how many, why, when. */
    public static final class Owed {
        public final BlockPos base; public int logs; public String why; public long at; public int triedAt = -1; public boolean awayAfterTry = true;
        Owed(BlockPos base, int logs, String why, long at) { this.base = base; this.logs = logs; this.why = why; this.at = at; }
    }

    // per dimension: a Nether block read against the overworld's cell at the same numbers was "gone" or "not his now" and dropped, or
    // reported as litter while he was home (live 11-10: 1868 Nether blocks, "now: collect beef"); never taken back when he was next by it
    private static final Map<UUID, Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, LinkedHashMap<BlockPos, Entry>>> books = new HashMap<>();
    private static final Map<UUID, List<Entry>> unsorted = new HashMap<>(); // from a save before the dimension was kept: claimed by the first dimension where his block stands in the cell
    private static final Map<UUID, LinkedHashMap<BlockPos, Owed>> trees = new HashMap<>();

    public static LinkedHashMap<BlockPos, Entry> book(ClaudeEntity g) { return book(g, g.level().dimension()); }
    public static LinkedHashMap<BlockPos, Entry> book(ClaudeEntity g, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) { return books.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(dim, k -> new LinkedHashMap<>()); }
    public static LinkedHashMap<BlockPos, Owed> owedTrees(ClaudeEntity g) { return trees.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    public static void reset(ClaudeEntity g) { books.remove(g.getUUID()); unsorted.remove(g.getUUID()); trees.remove(g.getUUID()); lastSkill.remove(g.getUUID()); if (builds != null) builds.remove(g.getUUID()); }

    // ---- his builds: a block one of his build systems put down (his bedroom's walls, his nook, house, farm, his mine's patches) is his build: it stays, never on the ledger, never dug through by a walk (ActionPath) ----
    private static Map<UUID, LinkedHashMap<BlockPos, String>> builds; // cell -> who put it there, "ClaudeLife.secureBedroom:5707" (static: fields added live start null)
    public static LinkedHashMap<BlockPos, String> builtCells(ClaudeEntity g) { if (builds == null) builds = new HashMap<>(); return builds.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    /** A cell one of his build systems put a block in (his bedroom wall, a nook fill, a patch). */
    public static boolean built(ClaudeEntity g, BlockPos p) { if (builds == null) return false; var m = builds.get(g.getUUID()); return m != null && m.containsKey(p); }
    /** The systems whose blocks are builds: they stay (the placed-blocks rule: builds stay, movement blocks come back up). By the method that queued the Place (ClaudeEntity.originOf). */
    static final java.util.Set<String> BUILD_SYSTEMS = java.util.Set.of(
            "ClaudeLife.secureBedroom", "ClaudeLife.nookBuild", "ClaudeLife.nookCutsBack", "ClaudeLife.nookMove", "ClaudeLife.baseStations", "ClaudeLife.hbBuild", "ClaudeLife.hbUpkeep", "ClaudeLife.furnishHome", "ClaudeLife.buildShack",
            "ClaudeLife.farmBuild", "ClaudeLife.bpReconcile", "ClaudeLife.bpIntegrity", "ClaudeLife.mineIntegrity", "ClaudeLife.mineDeathRepair", "ClaudeLife.patchOpenings", "ClaudeLife.checkMineAroundHimRaw",
            "ClaudeLife.refillNotch", "ClaudeLife.furnaceWallUpkeep", "ClaudeLife.smoothStairs", "ClaudeLife.turnLanding", "ClaudeLife.frameEntrance",
            "BaseNook.reconcile", "MineBlueprint.reconcile", "HouseBlueprint.reconcile", "FarmBlueprint.reconcile", "PitGuard.close", "PitGuard.resume",
            "WorkGoal.doMineVisibleOres", "WorkGoal.doBreak", "WorkGoal.doSealStep", "WorkGoal.blockWaterInflow",
            "WorkGoal.doBore", "WorkGoal.doShaft", "MineStairs.skill"); // (his travel way through the Nether: its floor, rails and walls over gaps and lava are a path, and stay: the user 11-05, "bridges stay")
    private static Map<UUID, Map<BlockPos, String>> plannedBuild; // cells a plan of his lays out as a build before the walker queues their Places (a lava crossing: a piece of highway) (static: fields added live start null)
    /** A cell a plan of his lays out as his build (the highway spec's crossing): the block he puts there stays. */
    public static void planBuild(ClaudeEntity g, BlockPos p, String by) { if (plannedBuild == null) plannedBuild = new HashMap<>(); var m = plannedBuild.computeIfAbsent(g.getUUID(), k -> new java.util.LinkedHashMap<>()); m.put(p.immutable(), by); while (m.size() > 4096) m.remove(m.keySet().iterator().next()); }
    /** The build system whose Place put this block down (his job right now is that Place, its origin on record), or null. */
    static String buildOrigin(ClaudeEntity g, BlockPos pos) {
        if (plannedBuild != null) { var m = plannedBuild.get(g.getUUID()); String by = m == null ? null : m.remove(pos); if (by != null) return by; }
        if (!(g.currentTask instanceof Task.Place pl) || !pl.pos().equals(pos)) return null;
        String o = ClaudeEntity.originOf(pl);
        return BUILD_SYSTEMS.contains(o.replaceAll(":\\d+$", "")) ? o : null;
    }
    public static Entry entry(ClaudeEntity g, BlockPos p) { return book(g).get(p); }
    public static boolean has(ClaudeEntity g, BlockPos p) { return book(g).containsKey(p); }
    public static void bookForTest(ClaudeEntity g, BlockPos p, String item, String why) { book(g).put(p.immutable(), new Entry(p.immutable(), item, why, g.level().getGameTime(), "", "")); } // (tests: a block of his on the book as the live one was)
    public static boolean isFooting(ClaudeEntity g, BlockPos p) { Entry e = book(g).get(p); return e != null && e.footFor != null; }
    /** His own temporary block of a tower he went up on (pillar, nerd-pole, his cover's, scaffold): what a player digs back down through, the block under him, to get down (NetherRoute's Reader.downHis, ActionPath's straight-down move). */
    public static boolean towerBlock(ClaudeEntity g, BlockPos p) { Entry e = book(g).get(p); return e != null && ("pillar".equals(e.why) || "nerd-pole".equals(e.why) || "cover".equals(e.why) || "scaffold".equals(e.why)); }

    /** His temporary blocks standing where {@code where} says (his block still in the cell, none of the cover he's in), stations aside (their jobs take them back). */
    public static List<BlockPos> standing(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<BlockPos> where) {
        List<BlockPos> out = new ArrayList<>();
        for (Entry e : book(g).values()) if (where.test(e.pos) && level.isLoaded(e.pos) && !e.why.equals("craft table") && !e.why.equals("furnace") && !level.getBlockState(e.pos).canBeReplaced() && his(level, e) && !g.coverCell(e.pos)) out.add(e.pos);
        return out;
    }
    /** What stands on this list with no job of his needing it now, stations too: for his mind to hear of (mind.Broken.left). Under it nobody's clock runs the list (tick is the old head's): what isn't there any more goes off it here. untold: only what he hasn't heard of yet, and now he has. */
    public static List<Entry> left(ClaudeEntity g, ServerLevel level, boolean untold) {
        book(g).values().removeIf(e -> level.isLoaded(e.pos) && !his(level, e));
        List<Entry> out = new ArrayList<>(); for (Entry e : book(g).values()) if (level.isLoaded(e.pos) && !(untold && e.told) && doneWith(g, level, e, false, true)) out.add(e);
        if (untold) out.forEach(e -> e.told = true); return out;
    }
    /** Those of them that hold back no water or lava, top down, at most max: their breaks queued, a pickup after. How many. */
    public static int takeDown(ClaudeEntity g, ServerLevel level, List<BlockPos> cells, int max) {
        List<BlockPos> l = new ArrayList<>(cells); l.sort(Comparator.comparingInt((BlockPos p) -> -p.getY())); int n = 0;
        for (BlockPos p : l) { if (n >= max) break; Entry e = book(g).get(p);
            boolean fluid = false; for (Direction d : Direction.values()) if (d != Direction.DOWN && !level.getFluidState(p.relative(d)).isEmpty()) fluid = true;
            if (fluid || Watchdog.off(g, new Task.Break(p)) || g.attempts.skipped(Attempts.Kind.BREAK, p, g.tickCount, 20 * 60) || g.tasks.contains(new Task.Break(p))) continue;
            int q0 = g.tasks.size(); g.tasks.add(new Task.Break(p)); if (g.tasks.size() == q0) continue; if (e != null) { e.triedAt = g.tickCount; e.awayAfterTry = false; e.now = line(g); } n++; } // (one the queue's gate turned away isn't counted)
        if (n > 0) g.tasks.add(new Task.Pickup(80));
        return n;
    }

    static String cap(String s) { if (s == null) return ""; s = s.replace('\n', ' '); return s.length() > 120 ? s.substring(0, 117) + "..." : s; }
    static String task(Object t) { if (t == null) return "none"; String s = t.toString(); return s.replace("BlockPos{x=", "").replace(", y=", ",").replace(", z=", ",").replace("}", ""); }
    static String stepOf(ClaudeEntity g) { var s = g.lastStep; return s == null ? "none" : s.skill() + (s.target() == null || s.target().isBlank() ? "" : " " + s.target()) + (s.count() > 1 ? " x" + s.count() : ""); }
    static String before(ClaudeEntity g) { return cap("step " + stepOf(g) + "; task " + task(g.currentTask) + "; goal " + (g.playerGoal == null || g.playerGoal.isBlank() ? "none" : g.playerGoal)); }
    static String line(ClaudeEntity g) { return cap(g.lastSkillLine == null ? "" : g.lastSkillLine); }
    static String name(BlockState s) { return BuiltInRegistries.ITEM.getKey(s.getBlock().asItem()).getPath(); }
    static String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "'"); }
    static String ago(ServerLevel level, long at) { long s = Math.max(0, (level.getGameTime() - at) / 20); return s >= 120 ? (s / 60) + " min" : s + " s"; }

    static void trace(ClaudeEntity g, String kind, Entry e, String extra) {
        try { com.claudemod.context.PlayerTrace.temp(g, kind, String.format(Locale.ROOT, "\"block\":\"%s\",\"at\":[%d,%d,%d],\"why\":\"%s\",\"put\":%d,\"before\":\"%s\",\"during\":\"%s\",\"now\":\"%s\",\"after\":\"%s\"%s",
                e.item, e.pos.getX(), e.pos.getY(), e.pos.getZ(), e.why, e.at, esc(e.before), esc(e.during), esc(e.now), esc(e.after), extra == null ? "" : extra)); }
        catch (NoClassDefFoundError ignored) {}
    }

    /** The block standing in the entry's cell is the one he put down (his dirt gone to grass counts): only then is it his to take up. */
    static boolean his(ServerLevel level, Entry e) {
        BlockState s = level.getBlockState(e.pos);
        return name(s).equals(e.item) || (java.util.Set.of("dirt", "grass_block", "coarse_dirt", "rooted_dirt", "podzol", "mycelium", "dirt_path", "farmland").contains(e.item) && dirtLike(s));
    }
    static boolean dirtLike(BlockState s) { return s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT_PATH); }
    static boolean solid(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty(); }

    /** Part of one of his builds (or a station at his base): never temporary. */
    public static boolean hisBuild(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (g.house != null && g.house.roleAt(p) == HouseBlueprint.Role.INTERIOR && (g.house.design == null || g.house.plan().get(p) == null || g.house.plan().get(p).isAir())) return false; // his house's room air: a block he puts there is for now (his climb inside it), whatever else claims the cell (World 21's save had his mine's landings over his chests: the cobble of his climb out to his roof read as a mine patch and stayed, practice copy 14:34:24 12-15)
        if (WatchBuild.ownsCell(g, p)) return true; // a learned build going up (or done): its blocks stay
        boolean walkway = g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.isWalk(p) || g.mineCells.contains(p) || g.landingCells.contains(p); // the mine's walkway is kept open: a block put in it (a pillar to a drop, live 03:18 11-10, D2D review 36) blocks his own tunnel, never a patch
        if (g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(p) && !walkway) return true;
        if (g.house != null && g.house.touches(p) && !(g.house.roleAt(p) == HouseBlueprint.Role.INTERIOR && (g.house.design == null || g.house.plan().get(p) == null || g.house.plan().get(p).isAir()))) return true; // (a block in his room's air is no part of the house: his pillar up to its roof is temporary, taken down from on top: 2163, his safehouse's never finished, "under his feet: from a side cell first" again and again)
        if (g.farm != null && g.farm.touches(p)) return true;
        if (com.claudemod.director.ClaudeLife.anyNookTouches(g, p)) return true;
        if (ClaudeLife.inHisNook(g, p)) return true; // the old nook's pocket too, while it's moved: its swaps and its fill are the wall going back (live: the walling's cobble booked as "cover", broken straight back out by the step start)
        if (g.notches.contains(p) || g.storageChests.contains(p) || ClaudeLife.isJunkChest(g, p)) return true;
        if (PitGuard.isCap(g, p)) return true; // the mouth of a hole by his door he closed: it stays
        if (ClaudeLife.portalFrameOf(g, p) != null || ClaudeLife.portalFrameKnown(g, p) != null) return true; // his portal's frame and corners (or the corners they had him fill): they stay
        if (built(g, p)) return true; // a block a build system of his put there (his bedroom's wall)
        return !walkway && (ClaudeLife.inHisMine(g, p) || ClaudeLife.touchesMine(g, p)); // in the mine, placing is a patch (but not in the walkway itself)
    }

    /** Natural ground on 3+ sides and solid under it: the block fills a hole, the ground made good. */
    public static boolean holeFilled(ClaudeEntity g, ServerLevel level, BlockPos p) {
        int natural = 0; for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = p.relative(d); if (solid(level, n) && !has(g, n)) natural++; }
        return natural >= 3 && solid(level, p.below());
    }

    /** What a block he just put down is for, or null if it's no temporary block of his. */
    static String classify(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState placed, BlockState replaced) {
        if (!replaced.getFluidState().isEmpty()) return null; // a plug (into water or lava): it stays
        if (g.currentTask instanceof Task.Place pf && pf.pos().equals(p) && (ClaudeEntity.originOf(pf).startsWith("BaseYard.fill") || ClaudeEntity.originOf(pf).startsWith("ClaudeLife.refillNotch")) || com.claudemod.director.BaseYard.wayFilled(g, p)) return null; // his yard's hole filled: the ground made good, no temporary block (it was booked "step" and "bridge", for his ledger to dig back out)
        if (hisBuild(g, level, p)) { ClaudeMod.LOGGER.info("[Claude temp] {} at {} is in a cell of one of his builds (mine, house, nook, farm, a build's record): not booked as temporary (TempLedger.classify)", name(placed), p.toShortString()); return null; } // (said: this skip was silent, and a stale build record hid two blocks of litter)
        { String by0 = Consent.theirStepNames(g, p); if (by0 != null) { Consent.placedByWord(g, p, by0); return null; } } // their step named this cell (place_at x y z): theirs to keep, never temporary
        if (g.commandActive && g.lastStep != null && g.lastStep.skill().equals("place")) return null; // they asked for it there ("put a table here"): theirs to keep, no temporary block
        Block b = placed.getBlock();
        if (b instanceof CraftingTableBlock || b instanceof AbstractFurnaceBlock) {
            if ("no".equals(g.pref("pick_up_stations", "yes"))) return null;
            boolean another = g.myStations.stream().anyMatch(q -> !q.equals(p) && q.distSqr(p) <= 24 * 24 && level.isLoaded(q) && level.getBlockState(q).is(b));
            if (ClaudeLife.baseArea(g, p) && !another && !(g.house != null && g.house.offBox(p) <= 12 && g.house.roleAt(p) == null && com.claudemod.director.BaseYard.houseHas(g, level, b))) return null; // his base's station (one set down by his house, which has its own of the kind, is for now: the user 12-15, World 21's table left in front of his door)
            return b instanceof CraftingTableBlock ? "craft table" : "furnace";
        }
        if (b instanceof TorchBlock || b == Blocks.LANTERN) return ClaudeLife.baseArea(g, p) || !level.canSeeSky(p) ? null : "light"; // (a torch down a cave is a way-mark: it stays)
        if (fullCell(level, p, placed) && !placed.hasBlockEntity() && holeFilled(g, level, p)) return null; // a hole filled level with the ground, his cover's too (his dug-in hole pillared full on the way out was booked "cover" and dug back out 2 s on, live 12:07 11-09: stage 1262)
        if (g.coverCell(p)) return "cover"; // a block of the cover he's making (by its shape the box's walls read as "step", "bridge", "scaffold", booked to the hunt that was running, live 04:42)
        if (placed.hasBlockEntity() || !fullCell(level, p, placed) || b == Blocks.OBSIDIAN) return null; // chests, beds, crops, saplings, fences, the portal's frame: none of it temporary
        BlockPos feet = g.blockPosition();
        if (holeFilled(g, level, p)) return null; // a hole filled (the ground made good again)
        boolean hostile = !Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty();
        if (p.getX() == feet.getX() && p.getZ() == feet.getZ() && p.getY() < feet.getY()) return hostile || g.currentTask instanceof Task.Flee ? "nerd-pole" : "pillar";
        if (p.getY() <= feet.getY() - 1 && !solid(level, p.below())) return "bridge";
        if (p.getY() > feet.getY() && Math.abs(p.getX() - feet.getX()) <= 1 && Math.abs(p.getZ() - feet.getZ()) <= 1) return hostile || g.holdingNight() || !com.claudemod.director.ClaudeLife.dayHere(level) ? "cover" : "scaffold";
        if (p.getY() >= feet.getY() - 1 && p.getY() <= feet.getY()) return "step";
        return "scaffold";
    }

    /** A block that fills its cell: by its shape, not its collision (soul sand and mud collide 2 px short, and his soul sand bridge went unbooked: live 02:32 11-10, stage 1362). */
    private static boolean fullCell(ServerLevel level, BlockPos p, BlockState s) { return Block.isShapeFullBlock(s.getShape(level, p)); }

    /** The place event: he put a block down. */
    private static Map<UUID, java.util.Set<BlockPos>> plugs; // blocks he put down into water or lava: he knows what's behind them (static: fields added live start null)
    /** A block he put down into water or lava (or his water-inflow plug): what it holds back is his own knowledge, so no way is ever dug through it. */
    public static boolean isPlug(ClaudeEntity g, BlockPos p) {
        if (plugs != null) { var s = plugs.get(g.getUUID()); if (s != null && s.contains(p)) return true; }
        String by = builtCells(g).get(p); return by != null && by.startsWith("WorkGoal.blockWaterInflow");
    }
    /** The block he set under his feet in the water to dig from standing (WorkGoal.doBreak). Put into water it read as a plug and was on none of his lists (World 21's copy 12-17 08:07:59, the cobblestone at 373, 61, -247). It is his for now like a pillar's block: up again from on top of it once his work in reach of it is done. Only over an open cell does it hold the water back, and there it stays a plug (the top of his shaft under a lake). Stage 2582. */
    public static void footing(ClaudeEntity g, ServerLevel level, BlockPos pos, BlockPos dig) {
        boolean holds = !solid(level, pos.below()) && !level.getFluidState(pos.below()).isSource();
        if (holds) { ClaudeMod.LOGGER.info("[Claude temp] his {} at {}, set under his feet for the dig at {}, holds the water out of the open cell under it: a plug, it stays (TempLedger.footing)", name(level.getBlockState(pos)), pos.toShortString(), dig.toShortString()); return; }
        if (hisBuild(g, level, pos) || book(g, level.dimension()).containsKey(pos)) return;
        if (plugs != null) { var s = plugs.get(g.getUUID()); if (s != null) s.remove(pos); }
        Entry e = new Entry(pos.immutable(), name(level.getBlockState(pos)), "pillar", level.getGameTime(), before(g), line(g)); e.footFor = dig.immutable(); book(g, level.dimension()).put(e.pos, e);
        List<Task> head = new ArrayList<>(); // behind his work in reach of it (a table into the notch he is cutting, its take-up): one footing for all of it, as a player's
        while (g.tasks.peekFirst() instanceof Task t0 && (t0 instanceof Task.Pickup || t0 instanceof Task.Break b0 && b0.pos().distSqr(pos) <= 5 * 5 || t0 instanceof Task.Place p0 && p0.pos().distSqr(pos) <= 5 * 5)) head.add(g.tasks.pollFirst());
        g.tasks.addFirst(new Task.Pickup(20)); g.tasks.addFirst(new Task.Break(e.pos));
        for (int j = head.size() - 1; j >= 0; j--) g.tasks.addFirst(head.get(j));
        ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is his footing for the dig at {}: on his list, up again from on top of it when that work is done (TempLedger.footing)", e.item, pos.toShortString(), dig.toShortString());
    }
    public static void placed(ClaudeEntity g, ServerLevel level, BlockPos pos, BlockState placed, BlockState replaced) {
        Consent.putDown(g, pos, placed); // (his own work of the job he is on: his plan's to move, Consent.ownWork)
        if (!replaced.getFluidState().isEmpty()) { if (plugs == null) plugs = new HashMap<>(); var s = plugs.computeIfAbsent(g.getUUID(), k -> new java.util.LinkedHashSet<>()); s.add(pos.immutable()); while (s.size() > 4096) s.remove(s.iterator().next()); } // (before the End's and the builds' returns: a plug is a plug whoever put it there)
        { BlockPos eye = BlockPos.containing(g.getEyePosition()); if (g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && pos.getX() == eye.getX() && pos.getZ() == eye.getZ() && pos.getY() > eye.getY() && pos.getY() <= eye.getY() + 3) /* a block over his head while he is under water: does it seal his way up? (D2D death 10:39:46 11-12, proof for the next one) */
            ClaudeMod.LOGGER.info("[Claude plug] {} put down at {} over his head under water (eye {}, air {}, the nearest air now {}, by {}, task {}) (TempLedger.placed)", name(placed), pos.toShortString(), eye.toShortString(), g.getAirSupply(), java.util.Objects.toString(Watchdog.airNear(g, level), "none within 6"), java.util.Objects.toString(buildOrigin(g, pos), "-"), task(g.currentTask)); }
        if (DragonFight.active(g)) return; // (in the End fight nothing he puts down is litter)
        { String by = buildOrigin(g, pos); if (by != null) { // a build system of his put it there: his build (live: secureBedroom's walls booked "cover"/"step", tidied back out, walled again, round and round)
            var bc = builtCells(g); bc.remove(pos); bc.put(pos.immutable(), by); while (bc.size() > 65536) bc.remove(bc.keySet().iterator().next()); /* shortcut: oldest-first eviction past 65k standing builds (4096 dropped his early builds within a day of patching); broken cells already leave it, so only a huge base gets here */
            if (book(g, level.dimension()).remove(pos) != null) trace(g, "temp_left", new Entry(pos.immutable(), name(placed), "build", level.getGameTime(), before(g), line(g)), null);
            ClaudeMod.LOGGER.info("[Claude temp] {} at {} put down by {}: his build, it stays (never temporary, never dug through by a walk) (TempLedger.placed)", name(placed), pos.toShortString(), by);
            return; } }
        if (built(g, pos)) { // no build system of his put this one down, and the cell was open for it: the build's block that stood here is gone (blown up, burnt, the ground made over), so the record is stale; kept, every block he puts here for now read as "his build" and nothing took it back (stage 86: stage 84's house cells, a bridge and a step under the oak left standing)
            String was = builtCells(g).remove(pos);
            ClaudeMod.LOGGER.info("[Claude temp] {} at {} put down by {}: the cell was his build's ({}) but that block is gone, so it's no build cell now; booked on its own merits (TempLedger.placed)", name(placed), pos.toShortString(), task(g.currentTask), was);
        }
        String why = classify(g, level, pos, placed, replaced);
        if (why == null) return;
        BlockPos p = pos.immutable();
        Entry e = new Entry(p, name(placed), why, level.getGameTime(), before(g), line(g));
        if ((why.equals("step") || why.equals("pillar")) && dirtLike(placed) && hillStep(g, level, p)) { // the user: dirt may stay (a hill); a one-block tower step up a ledge is one too (review 454, stage 1286)
            e.after = "kept: a dirt step into the hill (may stay)"; trace(g, "temp_left", e, null);
            ClaudeMod.LOGGER.info("[Claude temp] dirt step at {} into the hill: it may stay", p.toShortString());
            return;
        }
        book(g, level.dimension()).put(p, e);
        if ((why.equals("pillar") || why.equals("step")) && !(g.currentTask instanceof Task.Flee) && takeable(g, level, e) && takeBehind(g, p)) { e.triedAt = g.tickCount; ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is his walk's step up: taken up behind him from the top of the climb (TempLedger.placed)", e.item, p.toShortString()); } // (counted rehearsal run 1 12-16 21:31:49: a cobbled deepslate step up a ledge on the snow, his ledger skipped it while his legs climbed by it, then it was 5 under him and out of reach: left; stage 2212)
        // a station also goes on the old station queue (the walk-off rule turns him back for a table or furnace he's leaving); his
        // blocks don't (the walk-off rule for towers sent him back down a ledge for the steps that got him up it, then up it again
        // on new ones): the ledger's own rules take those, and the climb itself takes its steps back from the top
        if ((why.equals("craft table") || why.equals("furnace")) && !g.tempStations.contains(p)) g.tempStations.add(p);
        trace(g, "temp", e, null);
        ClaudeMod.LOGGER.info("[Claude temp] put down {} at {} ({}): {} | {}", e.item, p.toShortString(), why, e.before, e.during);
    }

    /** Taking p back up would leave a hollow he can't walk out of: natural ground under it, and no neighbour he could walk to
     *  level, a step up (with headroom) or a step down (World 17 20:52-20:54, incident 214: a pillar out of a hollow by his mine
     *  taken up at each step's start and put back by the walk out, 6 times in 60 s). A tower's upper blocks (his own under them) aren't. */
    static boolean stepOut(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!solid(level, p.below()) || has(g, p.below())) return false;
        java.util.function.Predicate<BlockPos> so = q -> !q.equals(p) && solid(level, q), walk = q -> !so.test(q) && !so.test(q.above()) && so.test(q.below());
        java.util.ArrayDeque<BlockPos> open = new java.util.ArrayDeque<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>(); open.add(p); seen.add(p);
        while (!open.isEmpty() && seen.size() < 16) { BlockPos q = open.poll(); // (where he could walk from there without it: a hollow is a few cells, all below the rim)
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = q.relative(d);
                if (Math.abs(n.getX() - p.getX()) > 5 || Math.abs(n.getZ() - p.getZ()) > 5) continue;
                for (BlockPos m : new BlockPos[] {n, n.above(), n.below()}) {
                    if (seen.contains(m) || !walk.test(m)) continue;
                    if (m.getY() > q.getY() && so.test(q.above(2))) continue; // (no headroom for the step up)
                    if (m.getY() < q.getY() && so.test(n.above())) continue;
                    if (m.getY() > p.getY()) return false; // (up out of it on foot)
                    seen.add(m.immutable()); open.add(m.immutable()); } } }
        return seen.size() < 16;
    }
    /** From {@code from} with the cells {@code gone} taken up, the cells he can walk (up a block with headroom, down 3, through doors), 256 at most: does it come to {@code to} (a block off)? 256 or more is open ground: yes. */
    static boolean walksBackTo(ServerLevel level, BlockPos from, BlockPos to, java.util.Set<BlockPos> gone) { return walksBackTo(level, from, to, gone, false); }
    /** shut: in the ground (a cave), a walk back is one that reaches him, never "out past 16" or 256 cells: a cave's floor is wide and its way up was the climb itself. 08:24:40 run s1-d20bed26-1: his old pillar up a cave's chimney, 10 under him, "take them up now ~3 s", then the next lot under it, the cave's floor: the climb back out, 4 min with the walk after it (stage 2837). */
    static boolean walksBackTo(ServerLevel level, BlockPos from, BlockPos to, java.util.Set<BlockPos> gone, boolean shut) {
        java.util.function.Predicate<BlockPos> so = q -> !gone.contains(q) && solid(level, q) && !(level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.DoorBlock), stand = q -> !so.test(q) && !so.test(q.above()) && so.test(q.below());
        java.util.ArrayDeque<BlockPos> open = new java.util.ArrayDeque<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>(); open.add(from); seen.add(from);
        while (!open.isEmpty() && seen.size() < 256) { BlockPos q = open.poll(); if (q.distManhattan(to) <= 1) return true;
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = q.relative(d); if (Math.abs(n.getX() - from.getX()) > 16 || Math.abs(n.getZ() - from.getZ()) > 16) { if (shut) continue; return true; } /* (out past 16: no closed place, his way on from there unread: yes) */
                for (int dy = 1; dy >= -3; dy--) { BlockPos m = n.above(dy); if (seen.contains(m) || !stand.test(m)) continue; if (dy == 1 && so.test(q.above(2))) continue; boolean clear = true; for (int k = 0; k > dy; k--) if (so.test(n.above(k)) || so.test(n.above(k + 1))) clear = false; if (!clear) continue; seen.add(m.immutable()); open.add(m.immutable()); break; } } }
        return !shut && seen.size() >= 256;
    }
    /** He stands below his block p (down a trench, pit or cave he came into by his own steps) and every way up from where he is runs over it: taken up, he's shut in down there. A flood of the cells he can walk from his feet (up a block with headroom, down 3), p gone, 256 cells at most; standing on p reaches ground (level or a block up) that flood never does. */
    static boolean wayBackUp(ClaudeEntity g, ServerLevel level, BlockPos p) {
        BlockPos me = g.blockPosition(); if (me.getY() > p.getY() || me.distManhattan(p) > 24) return false;
        java.util.function.Predicate<BlockPos> so = q -> !q.equals(p) && solid(level, q), stand = q -> !so.test(q) && !so.test(q.above()) && so.test(q.below());
        java.util.ArrayDeque<BlockPos> open = new java.util.ArrayDeque<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>(); open.add(me); seen.add(me);
        while (!open.isEmpty() && seen.size() < 256) { BlockPos q = open.poll();
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = q.relative(d); if (Math.abs(n.getX() - me.getX()) > 16 || Math.abs(n.getZ() - me.getZ()) > 16) continue;
                for (int dy = 1; dy >= -3; dy--) { BlockPos m = n.above(dy); if (seen.contains(m) || !stand.test(m)) continue; if (dy == 1 && so.test(q.above(2))) continue; boolean clear = true; for (int k = 0; k > dy; k--) if (so.test(n.above(k)) || so.test(n.above(k + 1))) clear = false; if (!clear) continue; seen.add(m.immutable()); open.add(m.immutable()); break; } } }
        if (seen.size() >= 256) return false; // (open ground round him: another way up there)
        BlockPos on = p.above(); for (Direction d : Direction.Plane.HORIZONTAL) for (BlockPos m : new BlockPos[] {on.relative(d), on.relative(d).above()}) if (stand.test(m) && !seen.contains(m) && !(m.getY() > on.getY() && so.test(on.above(2)))) return true; // (from on it, ground he can't reach without it)
        return false;
    }
    /** Dirt into a hill: his own ground under it, and beside it natural ground that rises past it (the slope it steps up). A lone
     *  pillar has nothing beside it; a raised line over flat ground has nothing higher beside it. */
    /** His dirt at p is a step into the hill, which may stay (the rule read off the block really there: his way may have planned another block). */
    public static boolean dirtHillStep(ClaudeEntity g, ServerLevel level, BlockPos p) { return dirtLike(level.getBlockState(p)) && hillStep(g, level, p); }
    static boolean hillStep(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!solid(level, p.below()) || has(g, p.below()) || WatchBuild.ownsCell(g, p.below())) return false; // (on the floor of a build of his: no hill there)
        for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos n = p.relative(d); if (solid(level, n) && solid(level, n.above()) && !has(g, n) && !has(g, n.above()) && !WatchBuild.ownsCell(g, n) && !(g.house != null && g.house.touches(n))) return true; } // (a wall of his own build is no hillside: his step up inside the cabin "into the hill: it may stay", stage 2055)
        return false;
    }

    /** Someone broke a block: if it's on a Claude's ledger, off it. */
    public static void brokenBy(ServerPlayer by, ServerLevel level, BlockPos pos) {
        for (ServerPlayer sp : new ArrayList<>(level.getServer().getPlayerList().getPlayers())) if (sp instanceof ClaudeEntity g && has(g, pos)) broken(by, g, level, pos);
        for (ServerPlayer sp : new ArrayList<>(level.getServer().getPlayerList().getPlayers())) if (sp instanceof ClaudeEntity g && built(g, pos)) { String was = builtCells(g).remove(pos); ClaudeMod.LOGGER.info("[Claude temp] his build at {} (put down by {}) broken by {}: off his builds (TempLedger.brokenBy)", pos.toShortString(), was, by.getGameProfile().getName()); }
    }

    /** He (or someone) broke a block: off the ledger, the after-record written. */
    public static void broken(ServerPlayer by, ClaudeEntity g, ServerLevel level, BlockPos pos) {
        Entry e = book(g, level.dimension()).remove(pos);
        if (e == null) return;
        e.now = line(g);
        e.after = cap((by == g ? "back up after " + ago(level, e.at) + " (task " + task(g.currentTask) + ")" : "taken up by " + by.getGameProfile().getName() + " after " + ago(level, e.at)));
        trace(g, "temp_up", e, null);
        ClaudeMod.LOGGER.info("[Claude temp] {} at {} ({}) {}", e.item, pos.toShortString(), e.why, e.after);
    }

    /** A step still in his plan that works at a table or a furnace: the station stays through the steps before it (every step change took them up, the next smelt found none and the kit asked again: audit 2, stage 1136). Walking off from it is pickUpTempStations' to judge. */
    static boolean stationAhead(ClaudeEntity g) { return g.skillQueue.stream().anyMatch(st -> java.util.Set.of("craft", "smelt", "obtain", "gear_up").contains(st.skill())); }

    /** No job of his needs it now. */
    static boolean doneWith(ClaudeEntity g, ServerLevel level, Entry e, boolean stepStart) { return doneWith(g, level, e, stepStart, false); }
    static boolean doneWith(ClaudeEntity g, ServerLevel level, Entry e, boolean stepStart, boolean feetOk) {
        BlockPos p = e.pos;
        if (g.coverCell(p)) return false; // a block of the cover he's in: the cover's own steps take it down once the threat's gone, nothing else
        if (new Task.Break(p).equals(g.currentTask) || g.tasks.contains(new Task.Break(p))) return false; // on it already
        switch (e.why) {
            case "craft table": return stepStart ? !stationAhead(g) : g.lastStep == null || !java.util.Set.of("craft", "smelt", "obtain").contains(g.lastStep.skill()) || g.skillQueue.isEmpty() && g.tasks.isEmpty() && g.currentTask == null;
            case "furnace": return !(level.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity f) || f.getItem(0).isEmpty() && f.getItem(2).isEmpty() && !(stepStart && stationAhead(g)); // nothing cooking, nothing to take out, and no smelt of his plan coming back to it
            case "light": return com.claudemod.director.ClaudeLife.dayHere(level) && !g.holdingNight();
            case "cover": case "nerd-pole":
                if (g.holdingNight()) return false;
                if (!Perception.known(g, net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(p).inflate(16), m -> m.isAlive()).isEmpty() && !forGood(g)) return false; // (off for good, 64+ on: his cover shelters him from nothing again; the hostiles by it are in the tidy's price, s1-2b63's creeper heard 10 off)
                break;
            case "pillar": case "step":
                if (stepStart && g.getBlockY() >= p.getY() + 1 && solid(level, p.below())) return false; // his way up onto where he stands: kept while he works up here, taken when he leaves (put down, taken at the next job 1 s later, put down again 13 s on, review 308, stage 1223)
                break;
            default: break;
        }
        if (g.house != null && g.house.centre().distSqr(p) <= 16 * 16 && level.isLoaded(g.house.centre()) && com.claudemod.director.BaseYard.building(g, level)) return false; // his house going up: its scaffold is the build's while the build is on (it was "while the house isn't complete": a house waiting on its bed held every block of his round it, World 21's dirt pillar by his door 15 h; Day to Day 12-15)
        if (g.currentTask instanceof Task.Pillar || g.currentTask instanceof Task.ChopTree || g.currentTask instanceof Task.FinishTree || g.tasks.stream().anyMatch(t -> t instanceof Task.ChopTree || t instanceof Task.FinishTree || t instanceof Task.Pillar)) return false; // the chop's tower is the chop's
        BlockPos f = g.blockPosition();
        if (!feetOk && p.getX() == f.getX() && p.getZ() == f.getZ() && p.getY() < f.getY()) return false; // under his feet: down it first (the tick's own rule), not a break from up there
        return true;
    }

    /** The open cells beside it are a small closed pocket: no sky, none of his mine's walkway, all of it found within 64 cells. Reached only by cutting his mine's shell or the rock. */
    static boolean shutOff(ClaudeEntity g, ServerLevel level, BlockPos pos) {
        if (g.blueprint == null || g.blueprint.isEmpty()) return false;
        java.util.Set<BlockPos> seen = new java.util.HashSet<>(); java.util.ArrayDeque<BlockPos> todo = new java.util.ArrayDeque<>();
        for (Direction d : Direction.values()) { BlockPos n = pos.relative(d); if (level.getBlockState(n).getCollisionShape(level, n).isEmpty() && !g.blueprint.isShell(n) && seen.add(n.immutable())) todo.add(n.immutable()); } // (an open cell of his mine's shell is shut: his patch closes it; through a hole in his floor the pocket read as open, every walk to it cut his wall and his mine filled it back, live 14:29-14:37 11-10, stage 1431)
        while (!todo.isEmpty()) { BlockPos p = todo.poll();
            if (seen.size() > 64 || g.blueprint.isWalk(p) || level.canSeeSky(p) || !level.isLoaded(p)) return false;
            for (Direction d : Direction.values()) { BlockPos n = p.relative(d); if (!n.equals(pos) && level.getBlockState(n).getCollisionShape(level, n).isEmpty() && !g.blueprint.isShell(n) && seen.add(n.immutable())) todo.add(n.immutable()); } }
        return !seen.isEmpty();
    }
    /** An open cell beside it (at its level or one up, where he'd stand to take it) over a fall that kills him: lava, no bottom in sight, or more HP than he has. Null: none. */
    static String deadlyEdge(ClaudeEntity g, ServerLevel level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) for (int dy = 0; dy <= 1; dy++) { BlockPos c = pos.relative(d).above(dy);
            if (!level.getBlockState(c).getCollisionShape(level, c).isEmpty() || !level.getBlockState(c.below()).getCollisionShape(level, c.below()).isEmpty() || !level.getFluidState(c).isEmpty()) continue;
            var f = com.claudemod.entity.nav.Leaps.fall(g, level, c, c.getY(), 0);
            if (!f.ok() || f.hp() >= g.getHealth()) return "the drop at " + c.toShortString() + " is " + f.down() + " down onto " + f.onto() + (f.ok() ? ", " + Math.round(f.hp()) + " HP" : ""); }
        return null;
    }
    /** Under his own house: below its floor in a column of its floor or walls (an old shaft under his wall; under his eaves is yard): reached only by digging under his house, so a player leaves it there. Day to Day 12-16, World 21's 391, 60..62, -257, stage 2210. */
    public static boolean underHouse(ClaudeEntity g, BlockPos p) { var h = g.house; if (h == null) return false; int y0 = (h.design != null ? h.corner : h.origin).getY(); return p.getY() < y0 - 1 && (h.touches(new BlockPos(p.getX(), y0 - 1, p.getZ())) || h.touches(new BlockPos(p.getX(), y0, p.getZ()))); }
    static boolean takeable(ClaudeEntity g, ServerLevel level, Entry e) {
        BlockState s = level.getBlockState(e.pos);
        if (underHouse(g, e.pos)) { if (!"under his house".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is under his house's floor: dug to only under his house, it stays (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "under his house"; return false; } // (stage 2210: the walk to them bent his house's rule and dug under his wall)
        { var m = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(e.pos).inflate(8), x -> x.isAlive() && x.getTarget() == g); if (!m.isEmpty()) { ClaudeMod.LOGGER.info("[Claude temp] his {} at {} stays up for now: a {} after him {} off (TempLedger.takeable)", e.item, e.pos.toShortString(), m.get(0).getType().getDescription().getString(), (int) Math.sqrt(m.get(0).blockPosition().distSqr(e.pos))); return false; } } // ponytail: live 2026-11-01, off to explore he took his cover and gap plug down with 4 hoglins after him 7 off; a player keeps the wall till they're gone
        { boolean station = e.why.equals("craft table") || e.why.equals("furnace") || e.footFor != null; // (a station is taken from beside it and its drop floats where it falls: water under one is no drop to go down after. His furnace on the lake's ice, the ice thawed under it: "a drop of 2+ under it: it stays", World 21's copy 12-17 01:41:18; stage 2551)
          int air = 0; while (air < 4 && level.getBlockState(e.pos.below(air + 1)).getCollisionShape(level, e.pos.below(air + 1)).isEmpty() && !(station && level.getFluidState(e.pos.below(air + 1)).is(net.minecraft.tags.FluidTags.WATER))) air++;
          boolean junkUp = "bridge".equals(e.why) && !com.claudemod.entity.nav.Route.under(g, level, e.pos) && ClaudeInventory.isBuildingBlock(new net.minecraft.world.item.ItemStack(s.getBlock().asItem())); // (at the surface a bridge of junk comes up all the same (his steps down into a trench are his way back up, they stay: stage 2188): its drop falls in the hole and is left, junk, as his pickup leaves it; his bridge over the hole by his door stood as litter, rehearsal s1-d779 17:08:50; stage 2615)
          if (air >= 2 && !"cover".equals(e.why) && !junkUp) { e.blocked = "a drop of 2+ under it: it stays, the way back over the gap (dug, its drop falls where the way back out is 2+ up: down after it, out east and the gap jumped again, live 15:06:50 11-12, D2D 151014-59/61, stage 1629)"; return false; }
          for (int d = 1; d <= 3; d++) if (level.getFluidState(e.pos.below(d)).is(net.minecraft.tags.FluidTags.LAVA)) { e.blocked = "over lava: a bridge, it stays (the user 11-05: bridges stay)"; return false; } } /* live 00:05: the tidy at a new step queued his bridge over a 6 drop, the drop guard held it, and the hold asked the user "say 'yes, break it'" for a break nobody ordered */
        if (wayBackUp(g, level, e.pos)) { if (!"way back up".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is his way back up out of where he is (every way up runs over it): it stays (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "way back up"; return false; } // (World 21's cave mouth: the portal trip goes back down the same cave; Day to Day 12-16, stage 2188)
        if ("way back up".equals(e.blocked)) e.blocked = ""; // (up out of there now, or another way up: litter again)
        if (stepOut(g, level, e.pos)) { if (!"step out".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is his step out of a hollow: taken up, every way out of it is 2+ up, so the next walk out puts it back (a block's worth against a pit trip and a re-place each time by): it stays (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "step out"; return false; }
        if ("step out".equals(e.blocked)) e.blocked = ""; // (the hollow opened up since: litter again)
        { boolean open = false; for (Direction d : Direction.values()) { BlockPos n = e.pos.relative(d); if (level.getBlockState(n).getCollisionShape(level, n).isEmpty()) { open = true; break; } }
          if (!open) { if (!"buried".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} is buried (solid on all six sides): part of the rock now, not litter; left (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "buried"; return false; } } // live 01:19: a pillar block in his mine, built over since, re-queued and refused every 10 ticks
        if (shutOff(g, level, e.pos)) { if (!"shut off".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} faces only a pocket shut off from his mine and the sky: part of the rock now, not litter; left (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "shut off"; return false; } // (an old dig-in's cover over his tunnel, its hole sealed by his ceiling's patch: the walks to it cut his ceiling, his mine filled it back, 2.5 min, review 19, stage 1416)
        if ("shut off".equals(e.blocked)) e.blocked = "";
        if (e.footFor == null || !solid(level, e.pos.below()) && !level.getFluidState(e.pos.below()).isSource()) // (his footing in the water he floated in holds nothing back unless the cell under it is open)
        for (Direction d : Direction.values()) { BlockPos n = e.pos.relative(d); if (d != Direction.DOWN && !level.getFluidState(n).isEmpty()) { if (!"holds fluid".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} holds back the {} at {} now: a plug, not litter; it stays (TempLedger.takeable)", e.item, e.pos.toShortString(), level.getFluidState(n).getType().builtInRegistryHolder().key().location().getPath(), n.toShortString()); e.blocked = "holds fluid"; return false; } } // live 02:01 11-05: his 23-min-old scaffold at -91,14,-46 came up and let the water into his tunnel
        if ("holds fluid".equals(e.blocked)) e.blocked = ""; // (the water gone: litter again)
        if (s.requiresCorrectToolForDrops() && g.inventory.find(t -> t.isCorrectToolForDrops(s)).isEmpty() && (boolean) noToolWay(g, level, e.pos)[1] && g.work != null) g.work.punchByHand(e.pos); // (no tool for it: by hand or a pick first, whichever costs less; a pick first is doBreak's own re-tool. Was a flat hold: Day to Day 12-14, two cobble steps stood while the ask went for logs, none within 100; stage 2373)
        if (e.blocked.equals("no tool that drops it")) { e.blocked = ""; ClaudeMod.LOGGER.info("[Claude temp] the no-tool hold on his {} at {} is lifted: its take-down is priced now, by hand or a tool first (TempLedger.takeable)", e.item, e.pos.toShortString()); } // (a hold from before, in his save) // Live Nov 4 00:19: a previous bare-handed refusal survived a new stone pick forever.
        if (!e.blocked.isEmpty()) return false; // couldn't get it last time: again once he's been away and is back by it (tick clears the hold within 16; a try made from 32+ off read as "been away" at once and the tidy re-queued it every 5 s: live 05:06 11-08, review 109, stage 1030)
        if (Watchdog.off(g, new Task.Break(e.pos))) { if (!"written off".equals(e.blocked)) ClaudeMod.LOGGER.info("[Claude temp] his {} at {}: its take-up is written off by the watchdog (no way to it): left, not queued again (TempLedger.takeable)", e.item, e.pos.toShortString()); e.blocked = "written off"; return false; } // (World 15 13:50: a stray table re-queued every few seconds after the write-off, 32+ lines)
        { String edge = deadlyEdge(g, level, e.pos); // the take-up priced: beside a drop that kills him a slip is his death and his kit, and the block is worth the litter it leaves (live 17:45:59 11-13 in the Nether, death 234: back for his pillar at 321,55,442 over the lava lake by the fortress, the way along its perches, 20 down into the lava, his iron kit lost; stage 1340)
          if (edge != null) { double risk = Weights.w("temp.deadly_edge_slip_p", 0.02) * Decide.deathS(g), worth = Weights.w("tidy.litter_s", 15);
            if (risk > worth) { e.blocked = "beside a deadly drop"; ClaudeMod.LOGGER.info("[Claude temp] his {} at {}: beside it {}; a slip there ~{} s (his death and kit) against ~{} s of litter left: left standing (TempLedger.takeable)", e.item, e.pos.toShortString(), edge, Math.round(risk), Math.round(worth)); return false; } } }
        return true;
    }

    /**
     * His blocks by `at` that want a tool he hasn't got (cobble without a pick): by hand, vanilla's time with no tool (5 s a point of
     * hardness, ~10 s a cobble) and each block's drop lost, or a pick first: made from what's on him (a stone one with 3 stone and 2
     * planks for sticks, a wooden one from 5 planks; a table's 4 more with none within 6), or its wood from the nearest tree he can
     * walk to (collect's search), or a search for one with none within 100. {seconds of the cheaper, by hand, said}; said once a spot.
     */
    static Object[] noToolWay(ClaudeEntity g, ServerLevel level, BlockPos at) {
        double hand = 0; int n = 0;
        for (Entry e : book(g).values()) { if (!e.pos.closerThan(at, 6.5) || !level.isLoaded(e.pos)) continue; BlockState s = level.getBlockState(e.pos); if (!s.requiresCorrectToolForDrops() || !g.inventory.find(t -> t.isCorrectToolForDrops(s)).isEmpty()) continue;
            n++; hand += 5 * Math.max(0, s.getDestroySpeed(level, e.pos)) + ClaudeLife.worthEach(new net.minecraft.world.item.ItemStack(s.getBlock().asItem())) * Weights.w("recovery.trip_s_per_point", 3); }
        int stone = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.STONE_TOOL_MATERIALS)), wood = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.PLANKS)) + 4 * g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.LOGS)) + g.inventory.count(x -> x.is(net.minecraft.world.item.Items.STICK)) / 2;
        boolean table = false; for (BlockPos q : BlockPos.betweenClosed(g.blockPosition().offset(-6, -3, -6), g.blockPosition().offset(6, 3, 6))) if (level.getBlockState(q).is(Blocks.CRAFTING_TABLE)) { table = true; break; }
        double craft = Weights.w("temp.tool_craft_s", 8), trip; String how;
        if (wood >= (stone >= 3 ? 2 : 5) + (table ? 0 : 4)) { trip = craft; how = "a " + (stone >= 3 ? "stone" : "wooden") + " pick made from what's on him"; }
        else { BlockPos tree = treeNear(g, level);
            if (tree == null) { trip = Weights.w("temp.no_trees_s", 300) + craft; how = "a pick, with no tree he can walk to within 100 (a search for one)"; }
            else { double d = Math.sqrt(tree.distSqr(g.blockPosition())); trip = 2 * d / Decide.sprint() + 2 * Weights.w("temp.log_s", 4) + craft; how = "a pick, its wood from the tree " + (int) d + " off"; } }
        boolean byHand = hand < trip;
        String said = n + " block(s) of his by " + at.toShortString() + " want a pick he hasn't got: by hand ~" + Math.round(hand) + " s (their drops lost) against " + how + " ~" + Math.round(trip) + " s: " + (byHand ? "by hand" : "the pick first");
        if (saidNoTool == null) saidNoTool = new java.util.HashSet<>(); if (saidNoTool.size() > 512) saidNoTool.clear();
        if (saidNoTool.add(at.asLong() * 2 + (byHand ? 1 : 0))) ClaudeMod.LOGGER.info("[Claude temp] {} (TempLedger.noToolWay)", said);
        return new Object[] {Math.min(hand, trip), byHand, said};
    }
    private static java.util.Set<Long> saidNoTool; private static Map<UUID, Object[]> treeSeen; // (static: fields added live start null)
    /** The nearest tree he can walk to within 100, kept 30 s (collect's search reads the ground round him). */
    static BlockPos treeNear(ClaudeEntity g, ServerLevel level) {
        if (treeSeen == null) treeSeen = new HashMap<>(); Object[] k = treeSeen.get(g.getUUID());
        if (k != null && g.tickCount - (int) k[0] < 20 * 30 && g.tickCount >= (int) k[0] && ((BlockPos) k[2]).closerThan(g.blockPosition(), 16)) return (BlockPos) k[1];
        BlockPos t = ClaudeLife.treesWithin(g, level, 100); treeSeen.put(g.getUUID(), new Object[] {g.tickCount, t, g.blockPosition()}); return t;
    }

    /** At the start of a step that isn't crafting or smelting: what he put down round him for the last one comes back up first. */
    private static final Map<UUID, String> lastSkill = new HashMap<>();
    private static boolean cleanupWaits(ClaudeEntity g) {
        boolean wait = g.isSleeping() || g.holdingNight() || g.getHealth() <= 6 || g.getFoodData().getFoodLevel() <= 6;
        if (!wait) g.attempts.counters.remove("tempUrgentHold");
        else if (g.attempts.counters.putIfAbsent("tempUrgentHold", g.tickCount) == null) ClaudeMod.LOGGER.info("[Claude temp] cleanup waits: sleeping {}, night hold {}, health {}, hunger {} (TempLedger.cleanupWaits)", g.isSleeping(), g.holdingNight(), g.getHealth(), g.getFoodData().getFoodLevel());
        return wait;
    }
    public static int stepStart(ClaudeEntity g, ServerLevel level, String skill) {
        if (DragonFight.active(g)) return 0;
        if (cleanupWaits(g)) return 0; // Live Nov 4 01:13: a 53-walk tidy and the urgent bed trip kept cancelling one another.
        String was = lastSkill.put(g.getUUID(), skill);
        if ("enter_portal".equals(skill) && !skill.equals(was) && level.dimension() == net.minecraft.world.level.Level.OVERWORLD) { int n = offThroughPortal(g, level); if (n > 0) return n; } // (his portal out: what he left round here comes back up first, each lot priced with no later)
        if (java.util.Set.of("craft", "smelt", "obtain", "gear_up").contains(skill)) return 0; // (gear_up only plans the crafts and smelts that use them: live 14:18 World 17, his furnace taken up for gear_up and put down a block over for its smelt; walking off still takes them, TempLedger.leaving)
        if (skill.equals(was) && !"craft".equals(was)) return 0; // the same job going on (its next step): what it put down may still be its own
        List<Entry> near = new ArrayList<>(); BlockPos me = g.blockPosition(); net.minecraft.world.phys.Vec3 eye = g.getEyePosition();
        boolean foes = !Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty(); // (leaving's rules here too: live 03:29 11-07 a 202-min-old bridge block 4 down beside lava, a magma cube heard on it: a 1 HP drop, a fight, a 14-leg climb back for one block; review 531)
        if (!foes) for (Entry e : book(g).values()) if (e.pos.distSqr(me) <= 6 * 6 && level.isLoaded(e.pos) && handy(g, level, e, me, eye) && !level.getBlockState(e.pos).canBeReplaced() && his(level, e) && doneWith(g, level, e, true) && takeable(g, level, e)) near.add(e); // (his block only: another's in the cell comes off the ledger on the tick)
        { int n0 = near.size(); near.removeIf(e -> { BlockPos up = e.pos.above(); while (book(g).containsKey(up)) { final BlockPos u0 = up; if (near.stream().noneMatch(x -> x.pos.equals(u0))) return true; up = up.above(); } return false; }); // (never one taken from under a block of his he can't take with it: his nerd-pole's 390, 70 and 69, -262 taken, its top left floating by his house, rehearsal s1-2a37 06:38:21; stage 2657)
          if (near.size() < n0) ClaudeMod.LOGGER.info("[Claude temp] off to {}: {} of his blocks left standing with the one over them he can't reach from here, its column whole for later (TempLedger.stepStart)", skill, n0 - near.size()); }
        int cover = 0; for (Entry e : book(g).values()) if (e.pos.distSqr(g.blockPosition()) <= 6 * 6 && g.coverCell(e.pos)) cover++;
        if (cover > 0) ClaudeMod.LOGGER.info("[Claude temp] off to {}: {} block(s) of the cover he's in left standing, the cover's own steps take them down (TempLedger.stepStart)", skill, cover);
        if (near.isEmpty()) return 0;
        if (orderFirst(g, near.size(), near.get(0).pos, near.get(0).pos)) return 0;
        if (pileFirst(g, level, near, "off to " + skill, "stepStart")) return 0; // (as leaving has it: the step is the run to his pile, 4 blocks 3 off him taken up first in stage 2485)
        near.sort(Comparator.comparingInt((Entry e) -> -e.pos.getY()));
        { var pk = new Task.Pickup(60); g.tempPickup = pk; g.tempPickupY = g.getBlockY(); g.tasks.addFirst(pk); }
        for (int i = near.size() - 1; i >= 0; i--) { Entry e = near.get(i); g.tasks.addFirst(new Task.Break(e.pos)); e.triedAt = g.tickCount; e.awayAfterTry = false; e.now = line(g); }
        g.tablePlacedTick = -100000;
        ClaudeMod.LOGGER.info("[Claude temp] off to {}: {} of his temporary blocks round him back up first: {}", skill, near.size(), near);
        return near.size();
    }

    /**
     * Off through his portal, a long trip: his temporary blocks round here (96), every lot priced as tidy prices one with no later here, the
     * ones worth it taken up before the walk to the portal. The on-the-way tidy keeps to his way (24, 6 with a job on) and the idle one waits
     * on a job's next stop and on daylight: rehearsal s1-f51ef256-1, his skytower cover from strays at 435, 66, -223 and 421, 64, -216 (07:23,
     * knocked off it, fled) read LITTER at 07:31 and 07:35 and stood under the sky when he went through at 07:41; the run's surface bar failed.
     */
    static int offThroughPortal(ClaudeEntity g, ServerLevel level) {
        int before = g.tasks.size();
        for (int i = 0; i < 8; i++) { int n0 = g.tasks.size(); tidy(g, level, false, true); if (g.tasks.size() == n0) break; }
        int n = g.tasks.size() - before; if (n > 0) ClaudeMod.LOGGER.info("[Claude temp] off through his portal, a long trip: {} task(s) to take up what he left round here first (TempLedger.offThroughPortal)", n);
        return n;
    }
    /** Every second: what's gone, what he can't get to, the idle tidy, the litter report. */
    public static void tick(ClaudeEntity g, ServerLevel level) {
        if (DragonFight.active(g)) return; // (the End fight: his pillars stay up, the user: they needn't be cleaned up; their take-down queued 159 breaks on him)
        var old = unsorted.get(g.getUUID());
        if (old != null && g.tickCount % 100 == 0) for (var it = old.iterator(); it.hasNext(); ) { Entry e = it.next(); if (level.isLoaded(e.pos) && name(level.getBlockState(e.pos)).equals(e.item)) { it.remove(); book(g, level.dimension()).putIfAbsent(e.pos, e); } }
        var book = book(g); if (book.isEmpty() && owedTrees(g).isEmpty()) return;
        BlockPos me = g.blockPosition();
        for (var it = book.values().iterator(); it.hasNext(); ) {
            Entry e = it.next();
            if (!level.isLoaded(e.pos)) continue;
            if (hisBuild(g, level, e.pos)) { e.after = "a cell of his build now: stays"; trace(g, "temp_left", e, null); it.remove(); ClaudeMod.LOGGER.info("[Claude temp] {} at {} ({}) is in a cell one of his builds owns (his nook, his mine, his house): not temporary, off the ledger (TempLedger.tick)", e.item, e.pos.toShortString(), e.why); continue; }
            double d2 = e.pos.distSqr(me);
            BlockState s = level.getBlockState(e.pos);
            if (!name(s).equals(e.item) && d2 <= 24 * 24 && (s.canBeReplaced() || s.isAir())) { // gone (he sees the spot empty)
                e.now = line(g); e.after = "gone: no longer there (seen " + ago(level, e.at) + " after)"; trace(g, "temp_up", e, null); it.remove();
                ClaudeMod.LOGGER.info("[Claude temp] {} at {} ({}) is gone", e.item, e.pos.toShortString(), e.why); continue;
            }
            if (d2 <= 48 * 48 && !s.canBeReplaced() && !s.isAir() && !his(level, e)) { // someone else's block stands there now (the ground made over): not his to take up (stage 31: stage 30's dirt cells were the test's stone, the tidy dug them and opened the lake)
                e.now = line(g); e.after = cap("not his now: " + name(s) + " stands there (seen " + ago(level, e.at) + " after)"); trace(g, "temp_up", e, null); it.remove();
                ClaudeMod.LOGGER.info("[Claude temp] his {} at {} ({}) isn't there any more: {} stands in the cell now, not his to take up: off the ledger (TempLedger.tick)", e.item, e.pos.toShortString(), e.why, name(s)); continue;
            }
            if (e.triedAt >= 0 && d2 > 32 * 32) e.awayAfterTry = true;
            if (e.triedAt >= 0 && e.blocked.isEmpty() && g.tickCount - e.triedAt > 40 && !new Task.Break(e.pos).equals(g.currentTask) && !g.tasks.contains(new Task.Break(e.pos)) && name(s).equals(e.item)) {
                int span = g.tickCount - e.triedAt + 1;
                boolean failed = g.attempts.within(Attempts.Kind.REACH, e.pos, g.tickCount, span) || g.attempts.within(Attempts.Kind.BREAK, e.pos, g.tickCount, span) || g.attempts.within(Attempts.Kind.WALK, e.pos, g.tickCount, span);
                if (failed) { // the go at it failed (no way in reach, the break refused): on the ledger with the reason, again when he's been away and is back
                    e.blocked = cap("couldn't take it up from " + me.toShortString() + " (" + line(g) + ")"); e.now = line(g);
                    if (e.fetchFrom != null) { e.costS = Math.max(e.costS, (g.tickCount - e.triedAt) / 20); e.costFrom = e.fetchFrom; } e.fetchS = 0; // (what that go cost: his next price from there)
                    ClaudeMod.LOGGER.info("[Claude temp] couldn't take up his {} at {}: {} (again when he's next by it)", e.item, e.pos.toShortString(), e.blocked);
                } else { e.triedAt = -1; e.fetchS = 0; } // the go was dropped (something came first): it's due again
            }
            if (e.awayAfterTry && d2 <= 16 * 16) { e.blocked = ""; e.triedAt = -1; e.awayAfterTry = false; } // back by it: another go
            if (!e.reported && d2 > 48 * 48) { // he left it behind: litter
                e.reported = true; e.now = line(g); e.after = cap("left standing" + (e.blocked.isEmpty() ? "" : ": " + e.blocked)); trace(g, "temp_left", e, ",\"off\":" + (int) Math.sqrt(d2));
                ClaudeMod.LOGGER.info("[Claude litter] left his {} at {} standing ({}, put down {} ago; before: {}; during: {}; now: {}{}) {} blocks off", e.item, e.pos.toShortString(), e.why, ago(level, e.at), e.before, e.during, e.now, e.blocked.isEmpty() ? "" : "; " + e.blocked, (int) Math.sqrt(d2));
            }
            if (e.reported && d2 <= 16 * 16) e.reported = false; // back in the area: it's his to tidy again (reported again if he leaves it)
        }
        { List<Entry> on = new ArrayList<>(); for (Entry e : book.values()) if (e.fetchS > 0 && e.triedAt >= 0 && e.triedAt <= g.tickCount && (new Task.Break(e.pos).equals(g.currentTask) || g.tasks.contains(new Task.Break(e.pos)))) on.add(e); // a priced go at a pile under way
          int spent = on.isEmpty() ? 0 : (g.tickCount - on.get(0).triedAt) / 20;
          if (!on.isEmpty() && spent > Math.max(on.get(0).leaveS, 2 * on.get(0).fetchS) && (g.currentTask == null || g.currentTask instanceof Task.GoTo || g.currentTask instanceof Task.Break || g.currentTask instanceof Task.Place || g.currentTask instanceof Task.Pillar || g.currentTask instanceof Task.Leap)) { // it has cost what leaving them was priced at: the choice is made again on what it costs, not what it was priced (a fetch priced ~7 s ran 3 min 50 s; stage 2577). Only with a step of the go itself on: his meal, his fight and his flight end first
            Entry f = on.get(0); int last = -1, i = 0; for (Task q : g.tasks) { if (q instanceof Task.Break b && on.stream().anyMatch(e -> e.pos.equals(b.pos()))) last = i; i++; }
            for (int k = 0; k <= last; k++) g.tasks.pollFirst(); if (g.tasks.peekFirst() instanceof Task.Pickup) g.tasks.pollFirst(); // (its way's steps, its digs, its pickup: what was queued behind them is his again)
            ClaudeLife.dropCurrent(g); g.getNavigation().stop();
            ClaudeMod.LOGGER.info("[Claude temp] his go at {} of his temporary blocks at {} was priced ~{} s and has taken {} s with them still up: left for now, as leaving them was priced (~{} s). {} s on record for a go from {}: his next price from there starts at that (TempLedger.tick)", on.size(), f.pos.toShortString(), f.fetchS, spent, f.leaveS, spent, f.fetchFrom == null ? "here" : f.fetchFrom.toShortString());
            for (Entry e : on) { e.costS = spent; e.costFrom = e.fetchFrom; e.fetchS = 0; e.triedAt = g.tickCount + 20 * 60; }
            return; } }
        { BlockPos me0 = g.blockPosition(); for (Entry e : book(g).values()) { double d = Math.sqrt(e.pos.distSqr(me0)); if (d <= 4) e.nearSeen = true; else if (e.nearSeen && d > 8) { e.nearSeen = false; if (level.isLoaded(e.pos) && !level.getBlockState(e.pos).canBeReplaced() && his(level, e)) ClaudeMod.LOGGER.info("[Claude temp] walked off from his {} ({}) at {}, {} off now, still up: doing {}, step {}{} (TempLedger.tick)", e.item, e.why, e.pos.toShortString(), Math.round(d), g.currentTask, g.lastSkillLine, e.blocked.isEmpty() ? "" : ", held: " + e.blocked); } } } // (silent path: a block of his he walked off from without it coming up, said as he went with what he was doing; s1-dd23's 503, 20, -197 scaffold, put down on his walk home, said nothing until the litter watch 4 min on, as he climbed out of the water pocket)
        if (cleanupWaits(g)) return; // preserve the ledger above; optional recovery waits for his own urgent needs
        if (leaving(g, level)) return; // setting off past blocks of his he's done with: back up first ("clear before he leaves")
        if (onFarWalk(g, level)) { int before = g.tasks.size(); tidy(g, level, true); if (g.tasks.size() != before) return; } // on a walk that takes him away, blocks of his within 24 he can't reach from here: the same priced choice as idle, now (below)
        if ((g.tickCount / 20) % 5 == 0 && idle(g, level)) { // every 5 s, idle: a batch of his blocks back up, or a tree he owes
            BlockPos under = g.blockPosition().below(); Entry ue = book(g).get(under);
            BlockPos spawnerBy = ue != null && ("cover".equals(ue.why) || "nerd-pole".equals(ue.why)) ? Perception.seenSpawner(g, level, under, 16) : null; // a cover by a spawner he has seen: its mobs come back whether he knows of one yet or not (a relaunch empties what he knows; live 07:12:14 11-12, down his cover by the blaze spawner 13 off on the first tick, shot 11 s on; stage 1610)
            if (spawnerBy != null && (g.tickCount / 20) % 60 == 0) ClaudeMod.LOGGER.info("[Claude temp] his {} at {} stays up: the spawner he saw at {} is {} off, its mobs come back (TempLedger.tick)", ue.why, under.toShortString(), spawnerBy.toShortString(), (int) Math.sqrt(spawnerBy.distSqr(under)));
            if (ue != null && spawnerBy == null && g.onGround() && his(level, ue) && doneWith(g, level, ue, false, true) && (com.claudemod.director.ClaudeLife.dayHere(level) || !level.canSeeSky(under))) { // up on a tower of his with nothing left to do up here: down it, the blocks back
                g.tasks.add(new Task.Pillar(-1)); g.tasks.add(new Task.Pickup(60)); ue.triedAt = g.tickCount; ue.awayAfterTry = false; ue.now = line(g);
                ClaudeMod.LOGGER.info("[Claude temp] up on his {} at {} with nothing to do up here: down it, the blocks back", ue.why, under.toShortString());
                return;
            }
            int before = g.tasks.size(); tidy(g, level);
            if (g.tasks.size() == before && com.claudemod.director.ClaudeLife.dayHere(level)) { BlockPos due = treeDue(g); if (due != null) {
                g.tasks.add(new Task.GoTo(due, 3)); g.tasks.add(new Task.ChopTree(due, 0)); g.tasks.add(new Task.Pickup(300));
                ClaudeMod.LOGGER.info("[Claude temp] back by the tree he left at {}: finishing it", due.toShortString()); } }
        }
    }

    /** On his level (a cell up or down), or in reach and in sight: one he'd climb back down to is the climb's (taking it would undo the climb, the old loop). */
    static boolean handy(ClaudeEntity g, ServerLevel level, Entry e, BlockPos me, net.minecraft.world.phys.Vec3 eye) {
        BlockPos first = level.clip(new net.minecraft.world.level.ClipContext(eye, net.minecraft.world.phys.Vec3.atCenterOf(e.pos), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getBlockPos();
        if (Math.abs(e.pos.getY() - me.getY()) <= 1) { // on his level: a walk over to it, unless his own build stands between under the ground (at the surface the walk goes round his house or chest, nothing dug: a bridge block in his yard was "left for a way round" and stood as litter when he set off, rehearsal s1-d779 17:07:44; stage 2615) (live 08:09 11-07: a block behind his mine wall, the break's way round dug the wall and put it back, again and again; stage 761)
            if (!first.equals(e.pos) && hisBuild(g, level, first) && com.claudemod.entity.nav.Route.under(g, level, e.pos)) { if (g.tickCount - handySaid > 200) { handySaid = g.tickCount; ClaudeMod.LOGGER.info("[Claude temp] his block at {}: his build at {} between, left for a way round (TempLedger.handy)", e.pos.toShortString(), first.toShortString()); } return false; }
            return true; }
        return eye.distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(e.pos)) <= com.claudemod.entity.goals.WorkGoal.BREAK_REACH && e.pos.equals(first);
    }
    private static int handySaid = -100000, underSaid = -100000;

    /**
     * He's setting off (a walk under way, or next in his queue) for somewhere 24+ past blocks of his he's done with, within 16 of
     * him: they come back up first, the way a player takes up his step before he goes (05:26 a step 6.7 off was out of the step
     * start's 6, and it was litter 49 off). Only ones on his level (a cell up or down) or in reach: one he'd climb back down to is
     * the climb's (taking it would undo the climb, the old loop). Stations have their own walk-off rule.
     */
    static boolean leaving(ClaudeEntity g, ServerLevel level) {
        if (!g.onGround() || g.getHealth() < 10 || g.planning || g.holdingNight() || g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Flee || g.currentTask instanceof Task.Pillar) return false;
        // (in the air his feet's cell is not over the block he stands on: 08:54 the pillar's jump still rising (y 81.9), its fresh step
        // at -10,80,7 read as left behind, broken, put back by the route: a loop)
        boolean walkingNow = g.currentTask instanceof Task.GoTo;
        Task.GoTo go = walkingNow ? (Task.GoTo) g.currentTask : g.tasks.peek() instanceof Task.GoTo n ? n : null;
        if (go == null || book(g).isEmpty()) return false;
        BlockPos dest = go.pos(); List<BlockPos> legs = new ArrayList<>(); legs.add(go.pos()); for (Task q : g.tasks) { if (q instanceof Task.GoTo gq) { dest = gq.pos(); legs.add(gq.pos()); } else if (!(q instanceof Task.Pillar) && !(q instanceof Task.Leap)) break; } // (a route's legs: where the last of them ends; its pillar/leap moves are part of it)
        if (!Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty()) return false;
        BlockPos me = g.blockPosition(); net.minecraft.world.phys.Vec3 eye = g.getEyePosition(); final BlockPos to = dest;
        java.util.function.Predicate<Entry> due = e -> level.isLoaded(e.pos) && e.pos.distSqr(me) <= 16 * 16 && e.pos.distSqr(to) > 24 * 24 && !e.why.equals("craft table") && !e.why.equals("furnace")
                && !level.getBlockState(e.pos).canBeReplaced() && his(level, e)
                && handy(g, level, e, me, eye) // (in reach AND in sight: 02:2x a block 2 below behind the floor he stood on was queued, the walker refused every stand spot, a 3x CONFLICT)
                && !(e.triedAt >= 0 && g.tickCount - e.triedAt < 40) && !g.attempts.within(Attempts.Kind.BREAK, e.pos, g.tickCount, 20 * 60) && !Watchdog.off(g, new Task.Break(e.pos)) /* its break failed (a structure block in the way, live 01:30): not re-queued every 2 s */ && !(!com.claudemod.director.ClaudeLife.dayHere(level) && level.canSeeSky(e.pos) && !"light".equals(e.why))
                && doneWith(g, level, e, false) && takeable(g, level, e)
                && !e.pos.equals(me.below()) && !e.pos.equals(me) && legs.stream().noneMatch(l -> l.distSqr(e.pos) <= 2 * 2 || Math.abs(l.getX() - e.pos.getX()) <= 1 && Math.abs(l.getZ() - e.pos.getZ()) <= 1 && l.getY() > e.pos.getY() && l.getY() - e.pos.getY() <= 3); // (a leg a cell across and up to 3 above it climbs by it: 2.2 off his next leg, his pillar's block went, he fell back, a minute of it, D2D 173810-56) // still on the way: the route's legs climb over it (01:40 he pillared up for the route, took the pillar down "leaving", fell, pillared again: a loop)
        Entry first = null;
        for (Entry e : book(g).values()) if (due.test(e) && (first == null || e.pos.distSqr(me) < first.pos.distSqr(me))) first = e;
        if (first == null) return false;
        { int n = 0; for (Entry e : book(g).values()) if (due.test(e)) n++; if (orderFirst(g, n, first.pos, to)) return false; }
        { double d = Math.sqrt(first.pos.distSqr(me)), back = 2 * d * Weights.w("ways.cave_cell_s", 0.8); // back through a cave for it and here again, priced: 16 back among the zombies for one cobblestone of his box, 19 -> 14 HP on the way to the portal (rehearsed 12-15 21:29:23; stage 2455)
          if (com.claudemod.entity.nav.Route.under(g, level, first.pos) && !ClaudeLife.inHisMine(g, first.pos) && back + com.claudemod.entity.nav.WaysOut.caveS(g, level, back) > Weights.w("temp.back_under_s", 12)) {
              if (g.tickCount - underSaid > 200 || g.tickCount < underSaid) { underSaid = g.tickCount; ClaudeMod.LOGGER.info("[Claude temp] setting off for {}: {} {} back through the caves, ~{} s there and here again: left (TempLedger.leaving)", to.toShortString(), first, (int) d, Math.round(back)); } return false; } }
        final BlockPos at = first.pos; List<Entry> batch = new ArrayList<>();
        for (Entry e : book(g).values()) if (e.pos.distSqr(at) <= 6 * 6 && due.test(e)) batch.add(e);
        batch.sort(Comparator.comparingInt((Entry e) -> -e.pos.getY())); // top down
        { java.util.Set<BlockPos> in = new java.util.HashSet<>(); for (Entry e : batch) in.add(e.pos); keepUnder(g, level, batch, in); // a stack of his comes down from its top: a block with one of his over it that isn't coming down now stays for the walk-time tidy (the two lowest of a 4-pillar taken from 12 off, then its top: the third hung in the air and 'a drop of 2+ under it' kept it for good, stage 2103's 1 in 3 runs)
          if (batch.isEmpty()) return false; }
        { var wp = com.claudemod.entity.nav.ActionPath.plan(g, level, me, go.pos(), 1.5, false, 3000, com.claudemod.entity.nav.ActionPath.Mode.NO_DIG, null, 0); // the walk's own way out from here, over what stands now: a block of his it stands on or jumps from is the walk's, it stays (taken, the walk climbed back by it and put it back, live 15:56:17 11-12 D2D 155908-89; stage 1634)
          if (wp != null) { java.util.Set<BlockPos> uses = new java.util.HashSet<>(); for (var act : wp.acts()) { if (act instanceof com.claudemod.entity.nav.ActionPath.Act.Walk w) uses.add(w.feet().below()); else if (act instanceof com.claudemod.entity.nav.ActionPath.Act.Leap l) { uses.add(l.from().below()); uses.add(l.land().below()); } }
            List<Entry> walks = new ArrayList<>(); for (Entry e : batch) if (uses.contains(e.pos)) walks.add(e);
            if (!walks.isEmpty()) { batch.removeAll(walks); List<Entry> behind = new ArrayList<>(); for (Entry e : walks) { e.triedAt = g.tickCount; if (takeBehind(g, e.pos)) behind.add(e); } ClaudeMod.LOGGER.info("[Claude temp] setting off for {}: {} of his temporary blocks the walk out stands on, left for it{}: {} (TempLedger.leaving)", to.toShortString(), walks.size(), behind.isEmpty() ? "" : " (" + behind.size() + " taken up behind him once he's past)", walks); }
            if (batch.isEmpty()) return false; } }
        { List<Entry> refused = new ArrayList<>(); // a dig the gate won't let in (ended with nothing changed, nothing since): no reason to set the walk aside; on record a minute (live 18:35 11-11, D2D 183600-98: the walk to his chest 409 off dropped every 2 s for 2 pillar blocks 13 off with no way to them; stage 1530)
          for (Entry e : batch) { var br = new Task.Break(e.pos); g.tasks.addFirst(br); if (g.tasks.remove(br)) continue; refused.add(e); g.attempts.fail(Attempts.Kind.BREAK, e.pos, g.tickCount, me, Attempts.Reason.NO_PATH, "the gate refused it again: " + Gate.LAST_WHY.getOrDefault(g.getUUID(), "-")); }
          if (!refused.isEmpty()) { batch.removeAll(refused); ClaudeMod.LOGGER.info("[Claude temp] setting off for {}: {} of his temporary blocks left standing, their digs refused again by the gate (no way to them): {} (TempLedger.leaving)", to.toShortString(), refused.size(), refused); }
          if (batch.isEmpty()) return false; }
        if (pileFirst(g, level, batch, "setting off for " + to.toShortString(), "leaving")) return false; // (his pile on its clock: these seconds are its seconds; stage 2485)
        if (walkingNow) { g.tasks.addFirst(go); ClaudeLife.dropCurrent(g); g.getNavigation().stop(); } // (turned back for them, then on; the walk's path stopped too: the dropped walk's path kept him running east 12 more blocks while the break was "on")
        { var pk = new Task.Pickup(60); g.tempPickup = pk; g.tempPickupY = g.getBlockY(); g.tasks.addFirst(pk); }
        for (int i = batch.size() - 1; i >= 0; i--) { Entry e = batch.get(i); g.tasks.addFirst(new Task.Break(e.pos)); e.triedAt = g.tickCount; e.awayAfterTry = false; e.now = line(g); }
        ClaudeMod.LOGGER.info("[Claude temp] setting off for {} ({} off) with {} of his temporary blocks standing here: back up first: {} (TempLedger.leaving)", to.toShortString(), (int) Math.sqrt(to.distSqr(me)), batch.size(), batch);
        return true;
    }
    /** A stack of his comes down from its top: out of {@code batch}, a block under one of his that isn't coming down ({@code down}) stays, and so do the ones under it (its dig goes through the one over it, or leaves it hanging). */
    static void keepUnder(ClaudeEntity g, ServerLevel level, List<Entry> batch, java.util.Set<BlockPos> down) {
        for (boolean cut = true; cut;) { cut = false; for (var it = batch.iterator(); it.hasNext();) { Entry e = it.next(); BlockPos up = e.pos.above(); if (has(g, up) && !down.contains(up) && !level.getBlockState(up).canBeReplaced()) { it.remove(); down.remove(e.pos); cut = true; } } }
    }

    /** A standing order ("ONGOING until they say stop"): it never ends, so "his next stop" never comes. */
    static boolean standing(ClaudeEntity g) { return !g.commandActive && g.playerGoal != null && g.playerGoal.startsWith("ONGOING"); }
    /** His base's upkeep at a calm moment at home: his temporary blocks about here or anywhere, priced as the idle tidy prices them (the trip there and back against what they're worth and the litter). How many queued. */
    public static int homeTidy(ClaudeEntity g, ServerLevel level) { if (DragonFight.active(g) || cleanupWaits(g)) return 0; int before = g.tasks.size(); tidy(g, level); return g.tasks.size() - before; }
    /** His block the walk out stands on: its take-up queued behind the leg past it, so it comes up once he's off it (World 21 21:27:56, the cave mouth's pillar block "left for it", and left for good). Whether it went in. */
    static boolean takeBehind(ClaudeEntity g, BlockPos pos) {
        if (g.tasks.contains(new Task.Break(pos))) return false;
        java.util.function.Predicate<BlockPos> column = l -> l.getX() == pos.getX() && l.getZ() == pos.getZ() && l.getY() >= pos.getY() + 2; // (his walk climbs on straight up over it: a block of his tower, under the next; the tower takes its steps back from the top, never from under him: stage 538, 81 times dug down through his own pillar)
        if (g.currentTask instanceof Task.GoTo cg && column.test(cg.pos()) || g.tasks.stream().anyMatch(k -> k instanceof Task.GoTo gq && column.test(gq.pos()))) return false;
        java.util.function.Predicate<BlockPos> by = l -> l.equals(pos.above()) || Math.abs(l.getX() - pos.getX()) <= 1 && Math.abs(l.getZ() - pos.getZ()) <= 1 && l.getY() > pos.getY() && l.getY() - pos.getY() <= 3; // (a leg on it, or a cell across and up to 3 over it: the climb by it)
        int last = -2, idx = 0, after = -1; BlockPos top = null; if (g.currentTask instanceof Task.GoTo c0 && by.test(c0.pos())) { last = -1; top = c0.pos(); } else if (g.blockPosition().below().equals(pos)) last = -1;
        for (Task k : g.tasks) { if (k instanceof Task.GoTo go0) { if (by.test(go0.pos())) { last = idx; top = go0.pos(); } else if (last > -2) { after = idx; break; } } idx++; } // the last leg of the climb by it (its top), and the leg past it
        if (last == -2 || after < 0) return false;
        { BlockPos from = top; if (from == null) { int k0 = 0; for (Task k : g.tasks) { if (k0 == after && k instanceof Task.GoTo gk) from = gk.pos(); k0++; } } // (where he takes it from: the top of the climb, or the leg past it)
          if (from != null && net.minecraft.world.phys.Vec3.atBottomCenterOf(from).add(0, 1.62, 0).distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > Weights.w("reach.block", 4.45)) return false; } // (past his reach from there his way back down to it is the climb itself: a pillar up a cave's chimney taken back from its top dug him down it block by block and he put it up again, 2835 on its fix 12-21; it stays on his book, the tidy prices it with the climb it undoes)
        if (top == null) last = after; // (only stood on it: up once he's walked the leg past it, b321d11a's take-behind)
        { int k = 0; for (Task t0 : g.tasks) { if (k > after && t0 instanceof Task.GoTo go1 && go1.pos().equals(pos.above())) return false; if (k == after && t0 instanceof Task.GoTo go2 && go2.pos().getY() < pos.getY() + 1) return false; k++; } } // (his walk goes down past it, or comes back over it: his way back up, it stays; Day to Day 12-16)
        List<Task> head = new ArrayList<>(); for (int j = 0; j <= last; j++) head.add(g.tasks.pollFirst());
        g.tasks.addFirst(new Task.Pickup(20)); g.tasks.addFirst(new Task.Break(pos)); if (top != null) g.tasks.addFirst(new Task.GoTo(top, 0.6)); // (stood on the top of the climb first: a leg ends within 1.5, and the take-up ran with him mid-jump over it, he fell back and put it down again, stage 2212)
        for (int j = head.size() - 1; j >= 0; j--) g.tasks.addFirst(head.get(j));
        return true;
    }
    static boolean idle(ClaudeEntity g, ServerLevel level) {
        return g.tasks.isEmpty() && g.currentTask == null && g.skillQueue.isEmpty() && !g.planning && !g.busy && !g.holdingCover() && g.getHealth() >= 10
                && !level.getBlockState(g.blockPosition()).is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL) // (never out of a portal he's waiting in: 16:22 a dirt bridge 106 min old pulled him out of it twice; held where they put him: tidy() keeps to blocks in reach)
                && Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty();
    }

    /** What {@code takeS} seconds now cost of his piles: each pending pile of his here with its clock running and a chance left, its worth by the share of its spare time (what's on the clock less the run to it as his trip plan times it) those seconds are; no spare, all of it. 0: none on its clock. His blocks wait for the way back when they cost more than they're worth (rehearsed 12-16 03:52:12: "take them up now ~21 s" against "leave them for now ~60 s" with 96 s on his diamond set 110 off, the pillar he had just climbed taken down and built again, ~19 s; stage 2485). */
    public static double pileClockS(ClaudeEntity g, ServerLevel level, double takeS, StringBuilder said) { return pileClockS(g, level, takeS, said, false); }
    /** exact: {@code takeS} is what they really take (the digs, the walk to them and back): those seconds cost the pile only the chance they make him late, his run's range (TripPlan's lo-hi) taken as even odds across it. A share of the spare per second priced ~2 s with 170 s to spare at ~37 s of pile C, his pillar's block by pile B left as litter (rehearsal s1-ffd4 10:57:02; stage 2668). Not exact (a step's guessed length): the share, as before. */
    public static double pileClockS(ClaudeEntity g, ServerLevel level, double takeS, StringBuilder said, boolean exact) {
        double cost = 0; String dim = level.dimension().location().getPath();
        for (DeathLog.Death d : DeathLog.of(g)) { if (!d.pending() || !d.dim.equals(dim) || d.loadedTicks >= 6000 || !level.isPositionEntityTicking(d.at)) continue;
            if (level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(d.at).inflate(8), i -> i.isAlive() && !g.isGift(i)).isEmpty()) continue; // (nothing lying there now, DeathLog.tick's own read: taken or gone, its next pass says which, up to 5 s on. No clock of it to put a step behind: stage 2465, his second pile just taken, "blaze_rods waits, his things at 3840, 100, 3800 with 290 s on their clock, ~0 s off", the run again, "abandoned: looked: nothing left there", and his plan cleared with that answer)
            var lg = TripPlan.leg(g, dim, g.blockPosition(), dim, d.at); double left = (6000 - d.loadedTicks) / 20.0; if (lg == null || left <= lg.lo()) continue; // (no chance of it either way: his run's plan has left it out)
            double c = DeathLog.worthS(d.what) * (exact ? late(lg, left - takeS) - late(lg, left) : Math.min(1, takeS / Math.max(1, left - lg.s()))); cost += c;
            said.append(", his things at ").append(d.at.toShortString()).append(" with ").append(Math.round(left)).append(" s on their clock, ~").append(Math.round(lg.s())).append(" s off: ~").append(Math.round(c)).append(" s of them for these ~").append(Math.round(takeS)).append(" s"); }
        return cost;
    }
    /** The chance his run takes longer than {@code clockS}: even odds across its lo-hi. */
    static double late(TripPlan.Leg lg, double clockS) { return lg.hi() <= lg.lo() ? (clockS < lg.hi() ? 1 : 0) : Math.max(0, Math.min(1, (lg.hi() - clockS) / (lg.hi() - lg.lo()))); }
    /** What leaving them costs: each block's litter, and one standing up in the open (nothing over it, open on 2+ sides: no hole it fills) what it costs his run's clean bar, the user's "nothing of his showing" (rehearsal s1-ea5a 12:22:17: a 2-block fight tower's stub left by night at ~30 s against ~112 s to take it up; stage 2594). Dear to fetch, it stays on his ledger: again when he passes, or the leave-the-area take-up. */
    static double litterS(ServerLevel level, java.util.Collection<Entry> batch) { return Weights.w("tidy.litter_s", 15) * batch.size() + (batch.stream().anyMatch(e -> inOpen(level, e.pos)) ? Weights.w("tidy.open_litter_s", 900) : 0); }
    static boolean inOpen(ServerLevel level, BlockPos p) { if (!level.canSeeSky(p.above())) return false; int open = 0; for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.relative(d)).getCollisionShape(level, p.relative(d)).isEmpty()) open++; return open >= 2; }
    /** His blocks wait while a pile of his is on its clock and the seconds they'd take cost more of it than they are litter till the way back: left for a minute, one line. */
    static boolean pileFirst(ClaudeEntity g, ServerLevel level, java.util.Collection<Entry> batch, String when, String where) {
        StringBuilder cs = new StringBuilder(); double clock = pileClockS(g, level, 1 + batch.size() * Weights.w("tidy.way_dig_s", 0.75), cs, true), litter = litterS(level, batch);
        if (clock <= litter) return false;
        for (Entry e : batch) e.triedAt = g.tickCount + 20 * 60;
        ClaudeMod.LOGGER.info("[Claude temp] {}: {} of his temporary blocks left standing for now{}, against ~{} s of litter; weighed again in a minute (TempLedger.{})", when, batch.size(), cs, Math.round(litter), where);
        return true;
    }
    /** An order of theirs has him on his way and these blocks would hold it up: they wait too, so each second counts tidy.their_wait times; left on his list where a walk back for them later is cheaper. rr-audit 18:17:33 12-21: "heading to you", then 13 blocks of his night cover taken up first, 18:17:58-18:18:49, them standing there (stage 2875). */
    public static boolean orderFirst(ClaudeEntity g, int blocks, BlockPos at, BlockPos to) {
        if (!g.commandActive || ClaudeLife.onLeg(g)) return false;
        double doS = blocks * Weights.w("tidy.cover_block_s", 4), now = doS * Weights.w("tidy.their_wait", 3), later = doS + Math.max(Weights.w("tidy.later_back_s", 20), 2 * Math.sqrt(at.distSqr(to)) / Decide.sprint());
        if (now <= later) return false;
        if (g.tickCount - orderSaid > 20 * 30 || g.tickCount < orderSaid) { orderSaid = g.tickCount; ClaudeMod.LOGGER.info("[Claude temp] their order first: {} block(s) of his by {} stay up for now, ~{} s with them waiting against ~{} s to come back for them after (TempLedger.orderFirst)", blocks, at.toShortString(), Math.round(now), Math.round(later)); }
        return true;
    }
    private static int orderSaid = -100000;
    /** On a walk whose end is 48+ off (he's leaving here), fit for a detour, nothing hostile he knows of within 12: the walk-time tidy may ask. The user 12-11: "he's littering a bit": a 13-block cover tower at 29,71,-63 left when gear_up sent him 293 off (a zombie 3 off when he came down, and his idle tidy never got a turn after); leaving() takes only what's in reach. Stage 2103. */
    static boolean onFarWalk(ClaudeEntity g, ServerLevel level) {
        if (!g.onGround() || g.getHealth() < 14 || g.getFoodData().getFoodLevel() < 10 || g.planning || g.holdingNight() || g.holdingCover() || g.staying || book(g).isEmpty()) return false;
        Task.GoTo go = g.currentTask instanceof Task.GoTo c0 ? c0 : g.currentTask == null && g.tasks.peek() instanceof Task.GoTo n ? n : null; if (go == null) return false;
        BlockPos dest = go.pos(); for (Task q : g.tasks) { if (q instanceof Task.GoTo gq) dest = gq.pos(); else if (!(q instanceof Task.Pillar) && !(q instanceof Task.Leap)) break; }
        return dest.distSqr(g.blockPosition()) > 48 * 48 && (dest.distSqr(g.blockPosition()) > 64 * 64 || Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty()); // (for good, 64+ on: the hostiles by them are in the tidy's price, never a reason to leave them for ever)
    }
    /** His walk off goes 64+ on (a trip down to his portal, a run): he isn't back by here, so "later" is never. Rehearsal s1-2b63 12-17 00:46:35: his cover by the portal's cave left at night with a creeper heard 7 off, 80 down and through #7: 14 cobblestone at the surface. */
    static boolean forGood(ClaudeEntity g) {
        Task.GoTo go = g.currentTask instanceof Task.GoTo c0 ? c0 : g.currentTask == null && g.tasks.peek() instanceof Task.GoTo n ? n : null; if (go == null) return false;
        BlockPos dest = go.pos(); for (Task q : g.tasks) { if (q instanceof Task.GoTo gq) dest = gq.pos(); else if (!(q instanceof Task.Pillar) && !(q instanceof Task.Leap)) break; }
        return dest.distSqr(g.blockPosition()) > 64 * 64;
    }
    /** A made way one way, by what each of its moves asks: {its moves in s, its puts and digs in s, cells swum, cells up through water}. A step on the ground at his sprint, a cell of water at his swim (path.swim_cell_s), a cell up through water at his rise in it (tidy.swim_up_cell_s: 0.48 s a cell up a fall, stage 2578), a drop or a jump at its own cost, a block put down (tidy.way_put_s) or dug (tidy.way_dig_s). */
    static double[] wayS(ServerLevel level, BlockPos from, com.claudemod.entity.nav.ActionPath.Plan pl) {
        double moves = 0, works = 0; int swum = 0, up = 0; BlockPos at = from;
        for (var a : pl.acts()) {
            if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Walk w) { boolean wet = level.getFluidState(w.feet()).is(net.minecraft.tags.FluidTags.WATER);
                if (!wet) moves += 1 / Decide.sprint(); else if (w.feet().getY() > at.getY()) { moves += Weights.w("tidy.swim_up_cell_s", 0.5); up++; } else { moves += Weights.w("path.swim_cell_s", 0.5); swum++; }
                at = w.feet(); }
            else if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Leap l) { moves += l.cost() / Decide.sprint(); at = l.land(); } // (the search's own cost, in walk-steps)
            else if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Put) works += Weights.w("tidy.way_put_s", 0.5);
            else if (a instanceof com.claudemod.entity.nav.ActionPath.Act.Dig) works += Weights.w("tidy.way_dig_s", 0.75);
        }
        return new double[] {moves, works, swum, up};
    }
    /** Idle: the nearest batch of his temporary blocks within 48 (top down), and back in his pack. */
    static void tidy(ClaudeEntity g, ServerLevel level) { tidy(g, level, false, false); }
    static void tidy(ClaudeEntity g, ServerLevel level, boolean onWalk) { tidy(g, level, onWalk, false); }
    /** onWalk: asked on a far walk (onFarWalk): within 24, and the walk waits behind the blocks' digs. leaving: off on a long trip (his portal out of here, TempLedger.offThroughPortal): every batch of his round here priced with no later, his next stop being somewhere else. */
    static void tidy(ClaudeEntity g, ServerLevel level, boolean onWalk, boolean leaving) {
        Entry best = null; double bd = g.staying || g.lessonOpen != null && !g.lessonOpen.isEmpty() ? 3 * 3 : leaving ? 96 * 96 : onWalk ? 24 * 24 : 48 * 48; // (held where they put him: only what's in reach, his own pillar under him; no walk off for an old bridge)
        boolean jobOn = onWalk && !leaving && (g.commandActive || g.playerGoal != null && !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done")) && !standing(g); double inWay = Weights.w("tidy.in_way_blocks", 6); // (a standing order has no "next stop": leaving here, its blocks are priced now; Day to Day 12-15, 220 of them waiting in World 21's save, one 1118 min)
        final boolean forGood = leaving || onWalk && forGood(g); // (his walk off goes 64+ on, or his portal out: no later here)
        Entry bestDef = null; double bdDef = Double.MAX_VALUE; List<Entry> waits = new ArrayList<>(); boolean anywhere = leaving || !onWalk && !(g.staying || g.lessonOpen != null && !g.lessonOpen.isEmpty());
        List<Entry> ok = new ArrayList<>();
        for (Entry e : book(g).values()) {
            if (!level.isLoaded(e.pos) || level.getBlockState(e.pos).canBeReplaced() || !his(level, e) || !doneWith(g, level, e, false) || !takeable(g, level, e)) continue;
            ok.add(e);
            if (e.triedAt >= 0 && g.tickCount - e.triedAt < 40) continue; // just queued
            if (!com.claudemod.director.ClaudeLife.dayHere(level) && level.canSeeSky(e.pos) && !"light".equals(e.why) && !forGood) continue; // out in the open at night: it waits for daylight (leaving for good: no daylight here for him, the dark is in the price)
            double d = e.pos.distSqr(g.blockPosition());
            if (jobOn && d > inWay * inWay) { if (!e.deferred) { e.deferred = true; waits.add(e); } continue; } // (a job's on and it isn't in his way: it waits for his next stop, never dropped; Day to Day 12-14, World 21 05:02: a 21-block pole taken down mid-walk for his iron, ~70 s; stage 2383)
            if (d < bd) { bd = d; best = e; }
            else if (anywhere && e.deferred && d < bdDef) { bdDef = d; bestDef = e; } // (one that waited: from anywhere at his stop, the trip priced below)
        }
        if (!waits.isEmpty()) ClaudeMod.LOGGER.info("[Claude temp] {} of his temporary blocks wait for his next stop, never dropped: a job's on ({}) and they're not in his way ({}+ off): {} (TempLedger.tidy)", waits.size(), g.commandActive ? "their order" : g.playerGoal, (int) inWay, waits);
        if (best == null) best = bestDef;
        if (best == null) return;
        final BlockPos at = best.pos;
        List<Entry> batch = new ArrayList<>(); java.util.Set<BlockPos> down = new java.util.HashSet<>();
        for (Entry e : ok) { down.add(e.pos); if (e.pos.distSqr(at) <= 6 * 6) batch.add(e); }
        batch.sort(Comparator.comparingInt((Entry e) -> -e.pos.getY())); // top down, like taking a tower apart
        { List<Entry> kept = new ArrayList<>(batch); keepUnder(g, level, batch, down); kept.removeAll(batch); // (stage 538: the lower half of his pillar fetched, its upper half "left standing" beside a deadly drop and dug through to get there)
          if (!kept.isEmpty()) { for (Entry e : kept) e.triedAt = g.tickCount + 20 * 60; ClaudeMod.LOGGER.info("[Claude temp] {} of his temporary blocks at {} stay up: under one of his that stays (TempLedger.tidy): {}", kept.size(), at.toShortString(), kept); }
          if (batch.isEmpty()) return; }
        String lost = "";
        { // the trip priced against what the blocks are worth: the way there and back (down is walked, not fallen), the hostiles he knows on it or by them, a dark cave's hits through his armor (live 22:48:42 11-12, D2D 2250death: fresh from a respawn, armor 0, unarmed, a crafting table 35 below in a dark cave; shot dead there)
          BlockPos me = g.blockPosition(); double way = Math.sqrt(Math.pow(at.getX() - me.getX(), 2) + Math.pow(at.getZ() - me.getZ(), 2)) + Math.abs(at.getY() - me.getY()), walk = 2 * way / Decide.sprint();
          int foes = Math.max(Decide.hostilesAlong(g, me, at), Perception.known(g, net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(16), x -> x.isAlive() && x instanceof net.minecraft.world.entity.monster.Enemy).size());
          double take = Decide.walkS(g, level, level.getDayTime() % 24000, walk, foes); String risk = foes > 0 ? ", " + foes + " hostile(s) he knows on the way or by them" : "";
          int light = 0; for (Direction d : Direction.values()) { BlockPos n = at.relative(d); if (level.getBlockState(n).isAir()) light = Math.max(light, level.getMaxLocalRawBrightness(n)); }
          if (light < 8) { double cave = Decide.caveS(g, at, walk, walk / 2); take += cave; risk += ", dark there (light " + light + ") " + Decide.caveSaid(g, cave); }
          double pts = 0; for (Entry e : batch) pts += com.claudemod.director.ClaudeLife.worthEach(new net.minecraft.world.item.ItemStack(level.getBlockState(e.pos).getBlock().asItem()));
          boolean open = batch.stream().anyMatch(e -> inOpen(level, e.pos)); double leave = pts * Weights.w("recovery.trip_s_per_point", 3) + litterS(level, batch);
          String dug = "";
          { var nav0 = g.getNavigation().createPath(at, 1); // no plain walk to them: the way he would make, priced as made, its new holes litter of their own (live 13:40:30 11-13 at -147,16,-629: "~5 s, 14 blocks" for 2 cobbles, the way made 18 digs through rock and his mine's wall, and its cuts looped ~40 min; stage 1339)
            if (nav0 == null || !nav0.canReach()) {
              var pl = com.claudemod.entity.nav.ActionPath.plan(g, level, me, at, 4.0, true, 3000); // (none in this short search: the walker plans with more room, the straight price stands; stage 1605)
              if (pl != null) { int holes = 0; for (var a0 : pl.acts()) if (a0 instanceof com.claudemod.entity.nav.ActionPath.Act.Dig d0 && !has(g, d0.pos()) && (g.blueprint == null || g.blueprint.roleAt(d0.pos()) == null)) holes++;
                double[] ws = wayS(level, me, pl); double made = 2 * ws[0] + ws[1]; // each move at its own pace, there and back, its puts and digs once (shortcut: the way back at the way there's pace, down a fall is faster; price it by its own moves when a run shows a fetch left for it). It was the straight line unless the way dug: "~7 s (~6 s there and back, 16 blocks)" for 14 moves up a waterfall, 3 min 50 s (World 21's copy 12-17 05:24:49; stage 2574)
                take += made - walk + holes * Weights.w("tidy.litter_s", 15); walk = made; way = pl.walks();
                dug = ", no plain walk: the way he makes" + (ws[2] > 0 ? ", " + (int) ws[2] + " cell(s) swum" : "") + (ws[3] > 0 ? ", " + (int) ws[3] + " up through water" : "") + (pl.puts() > 0 ? ", " + pl.puts() + " put down" : "") + (pl.digs() > 0 ? ", " + pl.digs() + " dig(s), " + holes + " of them new holes in the rock (litter of their own)" : ""); } } }
          for (Entry e : batch) { BlockState s0 = level.getBlockState(e.pos); if (s0.requiresCorrectToolForDrops() && g.inventory.find(t -> t.isCorrectToolForDrops(s0)).isEmpty()) { Object[] nt = noToolWay(g, level, at); take += (double) nt[0]; risk += ", " + nt[2]; if ((boolean) nt[1]) lost = " (by hand, no pick: their drops lost)"; break; } } // (no tool for them: by hand or a pick first)
          { StringBuilder cs = new StringBuilder(); take += pileClockS(g, level, walk + batch.size() * Weights.w("tidy.way_dig_s", 0.75), cs, true); risk += cs; } // (his pile on its clock: the time they take is its time)
          { int cost = 0; for (Entry e : batch) if (e.costS > cost && e.costFrom != null && e.costFrom.distSqr(me) <= 8 * 8) cost = e.costS; // his last go at them from here, over with them still up: what it cost is their price from here (shortcut: however long ago; age it when a run shows a stale record keeping a pile up)
            if (cost > take) { take = cost; risk += ", his last go at them from here took " + cost + " s and left them up: priced at that"; } }
          { BlockPos low = batch.get(batch.size() - 1).pos; // where it leaves him: his blocks below him past his reach are taken from their foot, the cells above them his way down; from there his way back up to where he is, without them
            BlockPos on = null; for (Task k : g.tasks) if (k instanceof Task.GoTo gk && !gk.pos().closerThan(at, 6)) { on = gk.pos(); break; } if (on == null && g.currentTask instanceof Task.GoTo gc) on = gc.pos(); // (his next stop past them: a walk on down past their foot needs no climb back)
            if (me.getY() - low.getY() >= Weights.w("tidy.reach_down", 4) && !(on != null && on.getY() < low.getY() && on.closerThan(low, 24)) && batch.stream().allMatch(e -> java.util.Set.of("pillar", "scaffold", "step").contains(e.why))) { /* (a climb of his: a station down a cave is reached by the way he went down; stage 1605) */ java.util.Set<BlockPos> gone = new java.util.HashSet<>(); for (Entry e : batch) gone.add(e.pos);
              if (!walksBackTo(level, low, me, gone, com.claudemod.entity.nav.Route.under(g, level, low))) { int puts = me.getY() - low.getY() - 1; double each = pts / batch.size(), climb = puts * (Weights.w("tidy.way_put_s", 0.5) + 1 / Decide.sprint()), again = puts * each * Weights.w("recovery.trip_s_per_point", 3) + Weights.w("tidy.litter_s", 15) * puts + (open ? Weights.w("tidy.open_litter_s", 900) : 0);
                take += climb + again; risk += ", and from their foot at " + low.toShortString() + " no walk back up to him: up again by a pillar of " + puts + ", the same litter where they stood"; } } } // (s1-54ae 03:43-03:59: shut in his house, out by a pillar through his roof; from the roof its lower two "take them up now ~1-3 s", down the gap to them, shut in again, the same pillar again, 4 times; stage 2719)
          var fetch = Decide.Option.of("take them up now", take, "~" + Math.round(walk) + " s there and back, " + Math.round(way) + " blocks" + dug + risk);
          var later = Decide.Option.of(leaving ? "leave them" : "leave them for now", leave, "their worth and the litter" + (open ? ", one of them up in the open: what it costs his run's clean bar" : "") + (leaving ? "; no later here: he's off on a long trip" : "; weighed again in a minute"));
          if (Decide.choose(g, "tidy.fetch", batch.size() + " of his temporary blocks at " + at.toShortString() + ": " + batch, true, List.of(fetch, later)) != fetch) { for (Entry e : batch) e.triedAt = g.tickCount + 20 * 60; return; }
          for (Entry e : batch) { e.fetchS = (int) Math.ceil(take); e.leaveS = (int) Math.ceil(leave); e.fetchFrom = me.immutable(); } } // (what this go and leaving them were priced at: the go's clock, tick)
        if (onWalk) { if (g.currentTask instanceof Task.GoTo go) { g.tasks.addFirst(go); ClaudeLife.dropCurrent(g); g.getNavigation().stop(); } // (the walk again once they're up)
            g.tasks.addFirst(new Task.Pickup(80)); for (int i = batch.size() - 1; i >= 0; i--) { Entry e = batch.get(i); g.tasks.addFirst(new Task.Break(e.pos)); e.triedAt = g.tickCount; e.awayAfterTry = false; e.now = line(g); }
            ClaudeMod.LOGGER.info("[Claude temp] on his way off, {} of his temporary blocks at {} ({} off): back up first{}, then the walk again: {} (TempLedger.tidy)", batch.size(), at.toShortString(), (int) Math.sqrt(at.distSqr(g.blockPosition())), lost, batch); return; }
        if (!at.closerThan(g.blockPosition(), 6)) g.tasks.add(new Task.GoTo(at, 3)); // (over to them first: the top block's break tried from 80 off dropped at once and its hold kept it up with him beside it; stage 2383)
        for (Entry e : batch) { g.tasks.add(new Task.Break(e.pos)); e.triedAt = g.tickCount; e.awayAfterTry = false; e.now = line(g); }
        g.tasks.add(new Task.Pickup(80));
        g.noteDoing("taking up the blocks i put down at " + at.toShortString());
        ClaudeMod.LOGGER.info("[Claude temp] tidying up: {} of his temporary blocks at {} {}: {}", batch.size(), at.toShortString(), lost.isEmpty() ? "back in his pack" : "taken down" + lost, batch);
    }

    // ---- trees he couldn't finish
    public static void treeOwed(ClaudeEntity g, ServerLevel level, BlockPos base, int logs, String why) {
        Owed o = owedTrees(g).computeIfAbsent(base.immutable(), k -> new Owed(k, logs, why, level.getGameTime()));
        o.logs = logs; o.why = cap(why); o.triedAt = g.tickCount; o.awayAfterTry = false;
        try { com.claudemod.context.PlayerTrace.temp(g, "tree_left", String.format(Locale.ROOT, "\"at\":[%d,%d,%d],\"logs\":%d,\"why\":\"%s\",\"step\":\"%s\",\"line\":\"%s\"", base.getX(), base.getY(), base.getZ(), logs, esc(o.why), esc(stepOf(g)), esc(line(g)))); } catch (NoClassDefFoundError ignored) {}
        ClaudeMod.LOGGER.info("[Claude litter] the tree at {} isn't finished: {} logs still up ({}); back for them when he's by it", base.toShortString(), logs, o.why);
    }
    public static void treeDone(ClaudeEntity g, BlockPos base) { owedTrees(g).remove(base); }
    /** A tree he owes, now that he's been away and is back by it (idle): its chop again. */
    public static BlockPos treeDue(ClaudeEntity g) {
        for (Owed o : owedTrees(g).values()) {
            double d2 = o.base.distSqr(g.blockPosition());
            if (d2 > 32 * 32) o.awayAfterTry = true;
            if (o.awayAfterTry && d2 <= 16 * 16) { o.awayAfterTry = false; o.triedAt = g.tickCount; return o.base; }
        }
        return null;
    }

    /** For his situation text: what of his he left standing out there. */
    public static String describe(ClaudeEntity g, ServerLevel level) {
        List<String> out = new ArrayList<>(); BlockPos me = g.blockPosition();
        List<Entry> es = new ArrayList<>(book(g).values()); es.sort(Comparator.comparingDouble(e -> e.pos.distSqr(me)));
        Map<String, Integer> nearKinds = new LinkedHashMap<>();
        for (Entry e : es) { if (e.pos.distSqr(me) <= 48 * 48) nearKinds.merge(e.item + " " + e.why, 1, Integer::sum); else if (out.size() < 8) out.add(e.item + " (" + e.why + ") at " + e.pos.toShortString() + " " + (int) Math.sqrt(e.pos.distSqr(me)) + " off" + (e.blocked.isEmpty() ? "" : ", " + e.blocked)); }
        for (Owed o : owedTrees(g).values()) if (out.size() < 10) out.add("a half-chopped tree at " + o.base.toShortString() + " (" + o.logs + " logs up: " + o.why + ")");
        if (out.isEmpty() && nearKinds.isEmpty()) return "";
        return "YOUR LITTER (blocks you put down for a job and haven't taken back up; a player picks them up before moving on): " + (nearKinds.isEmpty() ? "" : "round you " + nearKinds + "; ") + (out.isEmpty() ? "" : "left behind: " + String.join("; ", out)) + ".\n";
    }

    // ---- save / load (his mine record, "temps")
    public static CompoundTag save(ClaudeEntity g) {
        CompoundTag t = new CompoundTag(); ListTag l = new ListTag();
        for (var de : books.getOrDefault(g.getUUID(), Map.of()).entrySet()) for (Entry e : de.getValue().values()) {
            CompoundTag c = new CompoundTag(); c.putString("dim", de.getKey().location().toString()); c.putLong("p", e.pos.asLong()); c.putString("i", e.item); c.putString("w", e.why); c.putLong("t", e.at);
            c.putString("b", e.before); c.putString("d", e.during); c.putString("n", e.now); c.putString("x", e.blocked); c.putBoolean("r", e.reported); l.add(c);
        }
        for (Entry e : unsorted.getOrDefault(g.getUUID(), List.of())) { CompoundTag c = new CompoundTag(); c.putLong("p", e.pos.asLong()); c.putString("i", e.item); c.putString("w", e.why); c.putLong("t", e.at); c.putString("b", e.before); c.putString("d", e.during); c.putString("n", e.now); c.putString("x", e.blocked); c.putBoolean("r", e.reported); l.add(c); }
        t.put("e", l); ListTag tr = new ListTag();
        for (Owed o : owedTrees(g).values()) { CompoundTag c = new CompoundTag(); c.putLong("p", o.base.asLong()); c.putInt("n", o.logs); c.putString("w", o.why); c.putLong("t", o.at); tr.add(c); }
        t.put("trees", tr);
        ListTag bl = new ListTag(); for (var e : builtCells(g).entrySet()) { CompoundTag c = new CompoundTag(); c.putLong("p", e.getKey().asLong()); c.putString("w", e.getValue()); bl.add(c); } t.put("built", bl); // his builds by who put them
        return t;
    }
    public static void load(ClaudeEntity g, CompoundTag t) {
        books.remove(g.getUUID()); List<Entry> old = new ArrayList<>(); unsorted.put(g.getUUID(), old); int n = 0;
        for (Tag x : t.getList("e", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Entry e = new Entry(BlockPos.of(c.getLong("p")), c.getString("i"), c.getString("w"), c.getLong("t"), c.getString("b"), c.getString("d"));
            e.now = c.getString("n"); e.blocked = c.getString("x"); e.reported = c.getBoolean("r"); if (!e.blocked.isEmpty()) { e.triedAt = 0; e.awayAfterTry = false; }
            if (c.contains("dim")) book(g, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(c.getString("dim")))).put(e.pos, e); else old.add(e);
            n++;
        }
        { var bc = builtCells(g); bc.clear(); for (Tag x : t.getList("built", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; bc.put(BlockPos.of(c.getLong("p")), c.getString("w")); } }
        var tr = owedTrees(g); tr.clear();
        for (Tag x : t.getList("trees", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; Owed o = new Owed(BlockPos.of(c.getLong("p")), c.getInt("n"), c.getString("w"), c.getLong("t")); tr.put(o.base, o); }
        if (n > 0 || !tr.isEmpty()) ClaudeMod.LOGGER.info("[Claude temp] {} temporary block(s) ({} from before dimensions were kept: claimed where his block stands) and {} unfinished tree(s) back from his saved state", n, old.size(), tr.size());
    }
    /** A save from before the ledger: his old take-down lists, so nothing on them is forgotten. */
    public static void seedFrom(ClaudeEntity g, ServerLevel level) {
        long now = level == null ? 0 : level.getGameTime();
        for (BlockPos p : g.tempStations) book(g).putIfAbsent(p, new Entry(p, level != null && level.isLoaded(p) ? name(level.getBlockState(p)) : "crafting_table", "craft table", now, "from his old list", ""));
        for (BlockPos p : g.pillarBlocks) book(g).putIfAbsent(p, new Entry(p, level != null && level.isLoaded(p) ? name(level.getBlockState(p)) : "dirt", "pillar", now, "from his old list", ""));
        for (BlockPos p : ClaudeLife.bridgeBlocks()) book(g).putIfAbsent(p, new Entry(p, level != null && level.isLoaded(p) ? name(level.getBlockState(p)) : "cobblestone", "bridge", now, "from his old list", ""));
    }
}
