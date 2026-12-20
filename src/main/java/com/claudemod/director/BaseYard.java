package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.context.PlayerProfile;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.ChestLedger;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.HouseBlueprint;
import com.claudemod.entity.life.PortalMap;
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
        if (!free(g, level)) return false;
        boolean job = g.playerGoal != null && !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done");
        Walk w = walk(g, level, owner); w.say(g);
        if (tidy(g, level, w)) return true; // his yard put right on any goal, a timed dragon run's too (the user 12-15: "the area around his house should be solid ground"): priced, never ahead of a pile
        if (portalAtBase(g, level) || portalLight(g, level) || litter(g, level)) return true; // his portal part of his base, lit (the user 12-15: "yeah it should be part of his base"): priced, a timed run's too
        if (ClaudeLife.safehouseRun(g)) return false; // (a timed dragon run: the grounds' extras, trees, grove, storage room and paths, wait for after the dragon, the user 12-14)
        return clearYard(g, level, owner) || (ClaudeLife.dayHere(level) && ClaudeLife.plantGroves(g, level, 32) > 0) || tidyStorage(g, level, job) || (ClaudeLife.dayHere(level) && basePaths(g, level));
    }

    /** Home with his hands free: his house standing for its grounds' upkeep, him within 24 of it, nothing queued or in hand, awake, out of cover, no command on. */
    private static boolean free(ClaudeEntity g, ServerLevel level) {
        var h = g.house;
        return !(h == null || level.dimension() != Level.OVERWORLD || !level.isLoaded(h.centre()) || !stands(g, level, h) || g.blockPosition().distSqr(h.centre()) > 24 * 24
                || !g.tasks.isEmpty() || g.currentTask != null || g.isSleeping() || g.holdingCover() || g.commandActive);
    }
    /** His yard put right alone, none of the grounds' extras: his house's work waits on his piles (ClaudeLife.baseChoice), but its yard is still his walk's way in and out (rehearsal s1-d779 17:06:37-41: holes by his door, his walker leapt and bridged them and dug his table to cross to his chest; a cobblestone left there failed the run). Whether he set off. */
    public static boolean yardOnly(ClaudeEntity g, ServerPlayer owner, ServerLevel level) { return free(g, level) && tidy(g, level, walk(g, level, owner)); }
    private static final Map<UUID, Integer> tidyYardSaid = new HashMap<>(), tidyWaitSaid = new HashMap<>(); private static final Map<UUID, String> tidyYardPick = new HashMap<>();
    /**
     * His yard put right (the user 12-15, World 21: "the area around his house should be solid ground"; holes, a dirt pillar, a table in
     * his doorway, a chest and furnace out by his walls): the craters and the ground he dug filled back, the holes his walk finds filled,
     * his temporary blocks in it taken up, strays out of his house, his stations out in it brought in. A job for a calm moment at home on
     * any goal, a timed dragon run's too, priced; never ahead of his things in a pile, at night out, or with mobs about. Whether he set off.
     */
    static boolean tidy(ClaudeEntity g, ServerLevel level, Walk w) {
        var h = g.house; int scars = 0; List<BlockPos> toFill = new ArrayList<>(w.holes()); toFill.removeIf(ClaudeLife::isCastBlock); /* (a cast's pit, mould and pillar are the cast's while it runs: the yard's fill took his water pit mid-cast, "the water pit is dry", stage 2304) */ for (var e : craters(g).entrySet()) { BlockPos p = e.getKey(); if (level.isLoaded(p) && !ClaudeLife.isCastBlock(p) && h.offBox(p) <= Weights.w("base.crater_r", 32) && (level.getBlockState(p).canBeReplaced() || wrongFace(level, p, e.getValue()))) { scars++; toFill.add(p); } } // (as far out as a blast goes on his list: one 15 off his house counted only its cells inside 12, the rest left for good once those were in; rehearsal s1-904b 12-17)
        int fill = scars + w.holes().size(), take = w.strays().size() + w.litter().size(), st = w.stations().size(), n = fill + take + st;
        if (n == 0) return false;
        var pile = com.claudemod.entity.life.DeathLog.ticking(g, level); // (a pile whose clock runs here: one in the other world is frozen while he's here, and the yard's minute costs it nothing; s1-d779's in the Nether held his yard all morning)
        String no = pile != null ? "his things at " + pile.at.toShortString() + " wait for him first, their clock running" : ClaudeLife.nightJobNo(g, level, h.centre());
        boolean say = g.tickCount - tidyYardSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600 || g.tickCount < tidyYardSaid.getOrDefault(g.getUUID(), 0);
        if (no != null) { if (g.tickCount - tidyWaitSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600 || g.tickCount < tidyWaitSaid.getOrDefault(g.getUUID(), 0)) { tidyWaitSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] his yard: {} thing(s) to put right wait: {} (BaseYard.tidy)", n, no); } return false; }
        boolean run = ClaudeLife.safehouseRun(g); int doorSt = 0; for (BlockPos p : w.stations()) if (doorWalk(g, p)) doorSt++;
        var tf = fill == 0 ? null : fetch(g, level, fill); double fillS = fill == 0 ? 0 : fillS(fill) + (tf == null ? 0 : tf.s()); // (his walk from cell to cell, a put each, the dirt fetched: as his leaving fill prices it, not 1 s a cell with no fetch; Day to Day 12-17)
        double now = (fillS + take * Weights.w("yard.take_s", 1.5) + st * Weights.w("yard.station_s", 15)) * (run ? Weights.w("yard.run_time_x", 2) : 1); // (a timed run's seconds count double)
        double leave = fill * Weights.w("yard.hole_cell_s", 20) + take * Weights.w("tidy.litter_s", 15) + (st - doorSt) * Weights.w("yard.station_out_s", 60) + doorSt * Weights.w("yard.station_door_s", 300); // (a hole cell by his door: falls and walks round it; a station out by his walls: walks round it; one in his door's way: every way in and out bent through a wall or his roof, World 21 12-14/15)
        var fix = Decide.Option.of("put his yard right", now, fill + " hole cell(s) to fill" + (tf == null ? "" : " (" + tf.detail() + ")") + ", " + take + " block(s) to take up, " + st + " station(s) to bring in" + (run ? ", on a timed run" : ""));
        var later = Decide.Option.of("leave it as it is", leave, "holes by his door he falls in, his litter, his stations out by his walls" + (doorSt > 0 ? ", " + doorSt + " in his door's way" : ""));
        var opts = List.of(fix, later); var pick = Decide.choose(g, "yard.tidy", n + " thing(s) round his house", false, opts);
        if (!say && !pick.name().equals(tidyYardPick.put(g.getUUID(), pick.name()))) say = true; // (said when the choice turns, else every 10 min)
        if (say) { tidyYardSaid.put(g.getUUID(), g.tickCount); tidyYardPick.put(g.getUUID(), pick.name()); Decide.choose(g, "yard.tidy", n + " thing(s) round his house", true, opts); }
        if (pick != fix) return false;
        List<Task> dirt = dirtFromChest(g, level, fill, run); if (!dirt.isEmpty()) { g.tasks.addAll(dirt); return true; }
        return takeLitter(g, level, w.litter()) || fillCraters(g, level) || takeUp(g, level, w.strays()) || fillHoles(g, level, w.holes()) || moveStation(g, level, w.stations()); // (his blocks up first, then the ground filled: the pit filled over his steps made the walk dig his own fill back out to them, round and round, stage 2210)
    }
    /** His temporary blocks left in his yard (a pillar, a bridge, a step he climbed by), a dozen a round, top down: a way back over a gap or out of a hollow means nothing at his own door. */
    static boolean takeLitter(ClaudeEntity g, ServerLevel level, List<BlockPos> litter) {
        if (litter.isEmpty()) return false;
        int n = com.claudemod.entity.life.TempLedger.takeDown(g, level, litter, 12);
        if (n == 0) return false;
        g.noteDoing("taking up the blocks i left in my yard");
        ClaudeMod.LOGGER.info("[Claude life] his yard: {} temporary block(s) of his still standing in it ({} the first): taken up, top down (BaseYard.takeLitter)", n, litter.get(0).toShortString());
        return true;
    }
    /** His house going up or being mended right now: build_my_place queued, a build of his on, its last round not done, or its shell not standing. Its scaffold and the ground it digs are the build's till then (2157: the walk took his roof tower down under him). */
    public static boolean building(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null) return false;
        if (g.skillQueue.stream().anyMatch(s -> s.skill().equals("build_my_place")) || com.claudemod.entity.life.WatchBuild.anyBuild(g)) return true;
        String l = g.lastSkillLine; if (g.lastStep != null && g.lastStep.skill().equals("build_my_place") && (l == null || !l.startsWith("build_my_place") || !(l.contains("-> done") || l.contains("-> failed")))) return true; // (its last round said done: built; it was "the last step was the build", and a house waiting on its bed held his litter round it for good)
        return level.isLoaded(h.centre()) && !h.shellStands(level) && com.claudemod.entity.life.DeathLog.next(g, level.dimension().location().getPath()) == null; // (his house work on hold for his piles, ClaudeLife.baseChoice: nothing goes up meanwhile, his house as it stands; rehearsal 091b9554 12-16, World 21's design grown on load, its shell short of it all run)
    }
    /** His house standing for its grounds' upkeep: built, its shell up, or up but for a few blocks with no build of his on (World 21's chimney carried up its roof on load, his house work on hold for his piles). */
    static boolean stands(ClaudeEntity g, ServerLevel level, HouseBlueprint h) {
        return h.built || h.shellStands(level) || h.shellMostly(level) && !building(g, level);
    }
    /** A cell in the way to a door of his house, in front of it or behind it, two deep: a station never goes there (the user 12-15, World 21: "a crafting table blocking his door"). */
    public static boolean doorWalk(ClaudeEntity g, BlockPos p) {
        var h = g.house; if (h == null || h.offBox(p) > 3) return false;
        for (var e : h.cells().entrySet()) { BlockPos d = e.getKey(); if (e.getValue() != HouseBlueprint.Role.DOOR || h.roleAt(d.below()) == HouseBlueprint.Role.DOOR || Math.abs(p.getY() - d.getY()) > 1) continue;
            for (net.minecraft.core.Direction s : net.minecraft.core.Direction.Plane.HORIZONTAL) { var r = h.roleAt(d.relative(s)); if (r != null && r != HouseBlueprint.Role.INTERIOR && r != HouseBlueprint.Role.FLOOR && r != HouseBlueprint.Role.STEP) continue; // (its wall either side; out and in is the walk)
                for (int k = 1; k <= 2; k++) { BlockPos q = d.relative(s, k); if (q.getX() == p.getX() && q.getZ() == p.getZ()) return true; } } }
        return false;
    }
    /** The cells in the way to his house's doors at their floor, in front and behind, two deep (doorWalk's, as a set for the route planner). */
    public static Set<BlockPos> doorWalkCells(ClaudeEntity g) {
        Set<BlockPos> out = new HashSet<>(); var h = g.house; if (h == null) return out;
        for (var e : h.cells().entrySet()) { BlockPos d = e.getKey(); if (e.getValue() != HouseBlueprint.Role.DOOR || h.roleAt(d.below()) == HouseBlueprint.Role.DOOR) continue;
            for (net.minecraft.core.Direction s : net.minecraft.core.Direction.Plane.HORIZONTAL) { var r = h.roleAt(d.relative(s)); if (r != null && r != HouseBlueprint.Role.INTERIOR && r != HouseBlueprint.Role.FLOOR && r != HouseBlueprint.Role.STEP) continue;
                for (int k = 1; k <= 2; k++) out.add(d.relative(s, k).immutable()); } }
        return out;
    }
    /** His house has its own of this station (a table, a furnace) standing in its cell. */
    public static boolean houseHas(ClaudeEntity g, ServerLevel level, Block b) {
        var h = g.house; if (h == null) return false;
        for (var e : h.cells().entrySet()) if ((e.getValue() == HouseBlueprint.Role.TABLE || e.getValue() == HouseBlueprint.Role.FURNACE) && level.isLoaded(e.getKey()) && level.getBlockState(e.getKey()).is(b)) return true;
        return false;
    }

    private static final Map<UUID, Integer> portalBaseSaid = new HashMap<>();
    public static volatile String lastTable = ""; // (tests: portal.base's last options and its pick)
    /**
     * His overworld portal far from his base (World 21's at 537,-18,-213, down a cave 175 off his house: the walk down to it took 39 min
     * one afternoon; the user 12-15: "yeah it should be part of his base"): one at his base, priced: the obsidian (on him or in his chests,
     * else made at lava) and the build, against every trip still to come between his house and the far one, there and back with the
     * climb. A calm moment at home after his piles, with a diamond pick and flint and steel. Whether he set off.
     */
    static boolean portalAtBase(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null || level.dimension() != Level.OVERWORLD) return false;
        BlockPos home = h.outside(); PortalMap.Portal far = null; double fd = Double.MAX_VALUE;
        for (var p : PortalMap.net(g).portals) { if (!PortalMap.OW.equals(p.dim) || p.at == null || !"lit".equals(p.state) || !("him".equals(p.by) || p.linkWalked)) continue; double d = p.at.distSqr(home); if (d < fd) { fd = d; far = p; } }
        return far != null && portalFirst(g, level, far, null) != null;
    }
    /**
     * His lit portal far from his base, his way to it priced against one built at his base (World 21: #7 at 537,-18,-213, 150 over the land and
     * 80 down a cave of skeletons, creepers and water; every rehearsal that failed after the start failed on that walk; the user 12-16: "This is
     * all because his portal is underground lol"). At any moment, a calm one at home or the moment his run sends him to it (enter_portal): his
     * piles in the Nether wait for him with their clocks stopped, so a portal first costs him time, never what lies in them. Its price: the
     * obsidian (to hand, or made at the nearest lava he knows from where he is, his diamond pick (made from 3 diamonds), his water bucket), the
     * means to light it, the build; against every trip his run still has (ClaudeLife.portalTripsLeft) from his house to the far one and back by
     * its way (WaysOut.fromTopS: over the land, the night, down his own way or dug down, the cave's hits as his time). Null: not now; else the
     * line he's on, its steps queued ahead of {@code then}.
     */
    /**
     * His way from his house to that portal, each way, from his own record first: the walks into it he's timed from near his house (PortalMap.timedIn: the
     * time, his time in cover in it, the HP lost as time); a way on his trail never timed, its leg as his run's plans price it (TripPlan, calibrated by his
     * own legs); only a way he's never walked gets the estimate (WaysOut.fromTopS). World 21 12-16: #7 down its cave read ~74 s a way by the estimate over
     * his own way down; walked from his house in 857 s (14 HP to 8 on the land, 223 s in cover) and in 170 s. {s, 2 timed / 1 trail / 0 estimate, walks timed}.
     */
    static double[] portalWayS(ClaudeEntity g, ServerLevel level, PortalMap.Portal far, BlockPos home) {
        double sum = 0; int n = 0; for (double[] t : far.trips) if (Math.hypot(t[3] - home.getX(), t[5] - home.getZ()) <= Weights.w("portal.timed_from_r", 48)) { sum += t[0] + Decide.hpS(g, 20, t[1], 0, 1, Integer.MAX_VALUE); n++; }
        if (n > 0) return new double[] {sum / n, 2, n};
        for (double[] t : far.trips) { BlockPos from = BlockPos.containing(t[3], t[4], t[5]); sum += t[0] + Decide.hpS(g, 20, t[1], 0, 1, Integer.MAX_VALUE) + com.claudemod.entity.life.TripPlan.leg(g, PortalMap.OW, home, PortalMap.OW, from).s(); n++; } // (walks into it timed from farther out: each with his way from his house to where it set off; s1-fdc4's 206 s from 553, 79, -243)
        if (n > 0) return new double[] {sum / n, 3, n};
        return wayS(g, level, home, far.at);
    }
    /** His way from his house to a spot he's never timed a walk to, each way: his trail there as his run's plans price it, else over the land and down to it, its hits as his time (WaysOut.fromTopS). {s, 1 trail / 0 estimate, 0}. */
    public static double[] wayS(ClaudeEntity g, ServerLevel level, BlockPos home, BlockPos at) {
        var leg = com.claudemod.entity.life.TripPlan.leg(g, PortalMap.OW, home, PortalMap.OW, at); if (leg.trailRaw() > 0 && leg.trailRaw() >= leg.groundRaw()) return new double[] {leg.s(), 1, 0}; // shortcut: an untimed trail's leg has no hits in it, the first timed walk adds them
        return new double[] {com.claudemod.entity.nav.WaysOut.fromTopS(g, level, home, at), 0, 0};
    }
    public static String portalFirst(ClaudeEntity g, ServerLevel level, PortalMap.Portal far, com.claudemod.entity.life.Skills.Step then) {
        var h = g.house; if (h == null || far == null || far.at == null || level.dimension() != Level.OVERWORLD || !PortalMap.OW.equals(far.dim)) return null;
        if (g.skillQueue.stream().anyMatch(s -> s.skill().equals("build_portal") || s.skill().equals("make_obsidian"))) return null;
        BlockPos home = h.outside(); double baseR = Weights.w("portal.base_r", 32), fd = Math.sqrt(far.at.distSqr(home));
        if (fd <= baseR) return null;
        for (var p : PortalMap.net(g).portals) if (PortalMap.OW.equals(p.dim) && p.at != null && !"gone".equals(p.state) && Math.sqrt(p.at.distSqr(home)) <= baseR) return null; // (one at his base already)
        java.util.function.ToIntFunction<Item> have = it -> g.inventory.count(s -> s.is(it)) + ChestLedger.count(g, level, it);
        int obs = have.applyAsInt(Items.OBSIDIAN); boolean dpick = g.inventory.count(s -> s.is(Items.DIAMOND_PICKAXE) || s.is(Items.NETHERITE_PICKAXE)) > 0, pick = dpick || have.applyAsInt(Items.DIAMOND) >= 3;
        boolean water = g.inventory.count(s -> s.is(Items.WATER_BUCKET) || s.is(Items.BUCKET)) > 0, fs = have.applyAsInt(Items.FLINT_AND_STEEL) > 0, flint = have.applyAsInt(Items.FLINT) > 0, iron = have.applyAsInt(Items.IRON_INGOT) > 0;
        BlockPos me = g.blockPosition(), lava = null; boolean byFar = false; double reachS = -1; StringBuilder refused = new StringBuilder(); // the nearest lava his hands can work: near him, by the way they plan to it (ClaudeLife.obsReachS, as obsApproachQ plans it), none refused lately; lava by his far portal is that portal's own way (r6f-1 12-16 13:50:37: 397, 11, -245 priced, his hands refused it 2 s later)
        List<BlockPos> ls = new ArrayList<>(); for (BlockPos q : ClaudeLife.lavaSeen(g)) if ((Math.sqrt(q.distSqr(me)) <= Weights.w("portal.lava_known_r", 128) || Math.sqrt(q.distSqr(far.at)) <= Weights.w("portal.lava_by_far_r", 24)) && !g.attempts.within(com.claudemod.entity.life.Attempts.Kind.REACH, q, g.tickCount, 20 * 600)) ls.add(q);
        ls.sort(Comparator.comparingDouble(q -> q.distSqr(me)));
        int need = Math.max(0, 10 - obs), got = 0; List<BlockPos> pools = new ArrayList<>(); List<Double> rs = new ArrayList<>(); StringBuilder srcs = new StringBuilder(); // the frame's obsidian from the sources he saw at each pool, nearest first, pool after pool till it's covered (rehearsal r2e-1 12-16 16:33:26: "10 obsidian made at his lava at 397, 11, -245", one source: 17 down a cave for 1, then #7)
        java.util.Set<PortalMap.Portal> standUsed = new java.util.HashSet<>(); int farGot = 0; List<BlockPos> farPools = new ArrayList<>(); StringBuilder farSrcs = new StringBuilder(); // (the lava by #N priced as his way to #N, never out: a pile run's choice between #N's cave and a portal at home first, user 12-19 "Yes, price it in"; stage 2760)
        for (BlockPos q : ls) if (Math.sqrt(q.distSqr(far.at)) <= Weights.w("portal.lava_by_far_r", 24)) { int n = ClaudeLife.lavaSources(g, level, q), st = standingObs(g, far, q, standUsed); farPools.add(q); farGot += n + st; farSrcs.append(farSrcs.length() == 0 ? "" : ", ").append(q.toShortString()).append(" (").append(n).append(n == 1 ? " source" : " sources").append(" seen").append(st > 0 ? ", " + st + " obsidian he saw standing by it" : "").append(")"); }
        standUsed.clear();
        for (BlockPos q : ls) {
            if (got >= need) break;
            if (Math.sqrt(q.distSqr(far.at)) <= Weights.w("portal.lava_by_far_r", 24)) { byFar = true; if (!pools.contains(q)) { int n = ClaudeLife.lavaSources(g, level, q), st = standingObs(g, far, q, standUsed); pools.add(q); rs.add(-2.0); got += n + st; srcs.append(srcs.length() == 0 ? "" : ", ").append(q.toShortString()).append(" (").append(n).append(n == 1 ? " source" : " sources").append(" seen").append(st > 0 ? ", " + st + " obsidian he saw standing by it" : "").append(", by #").append(far.id).append(")"); } continue; }
            double s = -1; if (Math.sqrt(q.distSqr(me)) <= Weights.w("portal.lava_planned_r", 32)) { s = reachS(g, level, q); if (s < 0) { refused.append(refused.length() == 0 ? "" : "; ").append(q.toShortString()).append(": no way his hands plan to a spot one above its top"); continue; } }
            int n = ClaudeLife.lavaSources(g, level, q), st = standingObs(g, far, q, standUsed); pools.add(q); rs.add(s); got += n + st; srcs.append(srcs.length() == 0 ? "" : ", ").append(q.toShortString()).append(" (").append(n).append(n == 1 ? " source" : " sources").append(" seen").append(st > 0 ? ", " + st + " obsidian he saw standing by it" : "").append(")");
        }
        if (farGot >= need && (got < need || rs.contains(-2.0) && rs.stream().anyMatch(x -> x != -2.0))) { boolean onlyFar = rs.stream().allMatch(x -> x == -2.0); if (!onlyFar) { pools.clear(); rs.clear(); for (BlockPos q : farPools) { pools.add(q); rs.add(-2.0); } got = farGot; srcs = farSrcs; byFar = true; } } // (the lava by #N alone covers it: one trip there, not a pool near home for 1 and #N's for the rest)
        if (!pools.isEmpty()) { lava = pools.get(0); reachS = rs.get(0) >= 0 ? rs.get(0) : -1; }
        int saidAt = portalBaseSaid.getOrDefault(g.getUUID(), -100000); boolean say = g.tickCount < saidAt || g.tickCount - saidAt > 20 * (then != null ? 60 : 600); // (his run's step asks it again as it re-runs: once a minute, the conflict watch read 3 in 9 s as a loop, 12-16 12:05:23)
        String lightNo = !fs && !flint ? "nothing to light it with (no flint and steel, no flint)" : null;
        String no = obs >= 10 ? lightNo : !pick ? "no diamond pick for its obsidian, nor 3 diamonds for one" : !water ? "no water bucket for its obsidian" : lava == null ? "no lava he knows of for its obsidian" + (refused.length() > 0 ? " that his hands can work (" + refused + ")" : "") : got < need ? "too little lava he's seen for its " + need + " obsidian: " + got + " source(s) at " + srcs + (refused.length() > 0 ? "; his hands can't work " + refused : "") : lightNo;
        /* #N's own frame, taken as he comes back out of it with his diamond pick (the user 12-15: "break the one down there and build a new one up top"; World 21's #7 down its cave, 297-358 s from his house each walk in the rehearsals of 12-18, "by #7 now, its obsidian on a trip through it" said and never done): obsidian with no walk of its own. His pick in a pile of his counts, the pile his trip's own. Only where his base links to #N's Nether side (vanilla's 16 a portal looks in): without #N his way to it would be gone. */
        PortalMap.Portal side = null; for (var p : PortalMap.net(g).portals) if (p.id == far.link) side = p;
        String pileAt = null; if (!dpick) for (var d0 : com.claudemod.entity.life.DeathLog.of(g)) if (d0.pending() && d0.what != null && (d0.what.contains("diamond_pickaxe") || d0.what.contains("netherite_pickaxe"))) pileAt = d0.at.toShortString() + (PortalMap.NETHER.equals(d0.dim) ? " in the Nether" : "");
        double off8 = side == null || side.at == null ? 0 : Math.max(Math.abs(home.getX() / 8.0 - side.at.getX()), Math.abs(home.getZ() / 8.0 - side.at.getZ()));
        String frameNo = obs >= 10 ? "" : side == null || side.at == null || !far.linkWalked ? "no way out of #" + far.id + " walked: where he comes back out is unknown" : !PortalMap.NETHER.equals(side.dim) ? "#" + far.id + " leads to no Nether portal" : off8 > Weights.w("portal.link_r", 16) ? "his base lands " + Math.round(off8) + " off #" + side.id + " in the Nether, past the 16 a portal links in: without #" + far.id + " his way to #" + side.id + " would be gone" : !(dpick || have.applyAsInt(Items.DIAMOND) >= 3 || pileAt != null) ? "no diamond pick for its obsidian, none in a pile of his, nor 3 diamonds for one" : lightNo;
        if (no != null && frameNo != null) { if (say) { portalBaseSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] his portal #{} at {} is {} off his house; one at his base can't be had yet: {}{} (BaseYard.portalFirst)", far.id, far.at.toShortString(), Math.round(fd), no, frameNo.isEmpty() ? "" : "; nor from #" + far.id + "'s frame on his way back: " + frameNo); } return null; }
        double sprint = Decide.sprint(), trips = Math.max(1, ClaudeLife.portalTripsLeft(g, level)); double[] wy = portalWayS(g, level, far, home); double way = wy[0];
        double wayHits = wy[1] == 1 ? trailHitsS(g, level, far.at) : 0; way += wayHits; // (his trail's leg is time alone: the dark's hits on its cave part at the cave rate his walks measured, every trip there priced with them; base's note 12-19)
        // his way in the Nether to his nearest pile from where each lands: #N's own side, or from his base its side too when it lies inside the 16 a portal looks in (vanilla's square), else a new portal where his base scales to, its leg an estimate from there (TripPlan's leg, his Nether pace)
        BlockPos pileN = null; { BlockPos from0 = side != null && side.at != null ? side.at : new BlockPos(Math.floorDiv(home.getX(), 8), 64, Math.floorDiv(home.getZ(), 8)); double pd = Double.MAX_VALUE; for (var d0 : com.claudemod.entity.life.DeathLog.of(g)) if (d0.pending() && PortalMap.NETHER.equals(d0.dim) && d0.at.distSqr(from0) < pd) { pd = d0.at.distSqr(from0); pileN = d0.at; } }
        boolean links = side != null && side.at != null && PortalMap.NETHER.equals(side.dim) && off8 <= Weights.w("portal.link_r", 16); BlockPos land = links ? side.at : new BlockPos(Math.floorDiv(home.getX(), 8), side != null && side.at != null ? side.at.getY() : 64, Math.floorDiv(home.getZ(), 8));
        double leg8 = pileN == null || side == null || side.at == null ? 0 : com.claudemod.entity.life.TripPlan.leg(g, PortalMap.NETHER, side.at, PortalMap.NETHER, pileN).s(), legHome = pileN == null ? 0 : links ? leg8 : com.claudemod.entity.life.TripPlan.leg(g, PortalMap.NETHER, land, PortalMap.NETHER, pileN).s();
        String legSaid = pileN == null ? "" : "; then his pile at " + pileN.toShortString() + " in the Nether ~" + Math.round(leg8) + " s from #" + (side == null ? "?" : side.id), homeLegSaid = pileN == null ? "" : links ? "; it lands at #" + side.id + " (" + Math.round(off8) + " off his base's own spot, inside vanilla's 16): his pile at " + pileN.toShortString() + " ~" + Math.round(legHome) + " s from there" : "; it makes a new portal near " + land.getX() + ", " + land.getZ() + " in the Nether (" + Math.round(off8) + " off #" + (side == null ? "?" : side.id) + ", past vanilla's 16): his pile at " + pileN.toShortString() + " ~" + Math.round(legHome) + " s from there, an estimate from where his base scales to";
        double make = 0; String makeSaid = obs + " obsidian to hand";
        if (obs < 10 && no == null) { boolean under = com.claudemod.entity.nav.Route.under(g, level, me); double d = Math.sqrt(lava.distSqr(me)), det = 0;
            boolean farTrip = false; for (int i = 0; i < pools.size(); i++) { BlockPos q = pools.get(i); double s = rs.get(i); if (s == -2.0) { farTrip = true; continue; } det += s >= 0 ? 2 * s : under ? 2 * Math.sqrt(q.distSqr(me)) / sprint : 2 * com.claudemod.entity.nav.WaysOut.fromTopS(g, level, me, q); } // shortcut: each pool its own trip there and back from here (he'd go pool to pool; dear when they lie apart), till trips are chained
            if (under) det += com.claudemod.entity.nav.WaysOut.caveS(g, level, det);
            if (farTrip) det += 2 * way; // (the lava by #N: his way to #N there and back, as timed or planned, its cave in it)
            make = (10 - obs) * Weights.w("portal.obsidian_s", 15) + det + (dpick ? 0 : Weights.w("portal.pick_make_s", 10)); makeSaid = (10 - obs) + " obsidian made at his lava at " + srcs + " (" + Math.round(d) + " off, ~" + Math.round(det) + " s there and back" + (reachS >= 0 ? " by the way his hands plan" : "") + (dpick ? "" : ", a diamond pick made first from 3 of his " + have.applyAsInt(Items.DIAMOND) + " diamonds (" + g.inventory.count(s0 -> s0.is(Items.DIAMOND)) + " on him, " + ChestLedger.count(g, level, Items.DIAMOND) + " in his chests)") + ")"; }
        double light = fs ? 0 : iron ? Weights.w("portal.fs_make_s", 5) : Weights.w("portal.iron_s", 90), build = Weights.w("portal.build_s", 30) + light;
        var base = no != null ? Decide.Option.out("a portal at his base", no) : Decide.Option.of("a portal at his base", make + build + legHome, makeSaid + ", the frame" + (fs ? "" : iron ? ", flint and steel made" : ", an iron ingot for flint and steel") + " and its light; every trip after it from his house" + homeLegSaid);
        var keep = Decide.Option.of("go by #" + far.id, trips * 2 * way + leg8, "~" + Math.round(trips) + " trip(s) his run still has from his house to #" + far.id + " and back, ~" + Math.round(way) + " s each way (" + (wy[1] == 2 ? "as his " + (int) wy[2] + " timed walk(s) of it took him, time in cover and the HP they cost him in it" : wy[1] == 3 ? "as his " + (int) wy[2] + " walk(s) into it timed from farther out took him, the HP they cost him and his way from his house to where they set off" : wy[1] == 1 ? "his trail there, as his run's plans price it, calibrated by his own legs; never timed" : "never walked: over the land and down to it, its hits as his time") + ")" + (wayHits > 0 ? ", with the dark's hits on its cave part ~" + Math.round(wayHits) + " s a way" : "") + legSaid);
        double take = 10 * Weights.w("portal.frame_take_s", 9.4) + (dpick || pileAt != null ? 0 : Weights.w("portal.pick_make_s", 10)); String fLabel = "a portal at his base from #" + far.id + "'s frame, on his way back"; // (obsidian under a diamond pick: hardness 50, 9.4 s a block)
        var frame = frameNo == null ? Decide.Option.of(fLabel, take + build + 2 * way + leg8, "its 10 obsidian taken as he comes back out of it, ~" + Math.round(take) + " s with " + (dpick ? "his diamond pick" : pileAt != null ? "his diamond pick from his pile at " + pileAt : "a diamond pick made from 3 diamonds") + ", the frame at his base " + Math.round(off8) + " off #" + side.id + " in the Nether, and its light; this trip in and out by #" + far.id + " all the same, ~" + Math.round(2 * way) + " s" + legSaid) : frameNo.isEmpty() ? null : Decide.Option.out(fLabel, frameNo);
        List<Decide.Option> opts = frame == null ? List.of(base, keep) : List.of(base, frame, keep); String ctx = "his portal #" + far.id + " at " + far.at.toShortString() + ", " + Math.round(fd) + " off his house" + (then != null ? ", his run sending him to it" : "");
        var choice = Decide.choose(g, "portal.base", ctx, false, opts);
        { StringBuilder tb = new StringBuilder(); for (var o : opts) tb.append(o.name()).append(o.no() != null ? " out (" + o.no() + ")" : " ~" + Math.round(o.s()) + " s").append("; "); lastTable = tb + "-> " + (choice == null ? "none" : choice.name()); }
        if (say) { portalBaseSaid.put(g.getUUID(), g.tickCount); Decide.choose(g, "portal.base", ctx, true, opts); }
        if (frame != null && choice == frame) { framePlans.put(g.getUUID(), far.id); if (say) ClaudeMod.LOGGER.info("[Claude life] his portal #{} at {} is {} off his house: one at his base from #{}'s frame, taken as he comes back out of it{} (BaseYard.portalFirst)", far.id, far.at.toShortString(), Math.round(fd), far.id, pileAt != null ? " with his diamond pick from his pile at " + pileAt : ""); return null; }
        if (choice != base) { framePlans.remove(g.getUUID()); return null; }
        if (obs < 10 && lava != null) basePlans.put(g.getUUID(), new BasePlan(lava.immutable(), far.id)); else basePlans.remove(g.getUUID());
        if (then != null) g.skillQueue.addFirst(then);
        g.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("build_portal", "a new portal at my base", 1, "home"));
        if (obs < 10 && !dpick) g.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("obtain", "diamond_pickaxe", 1));
        g.noteDoing("building my nether portal at my base");
        ClaudeMod.LOGGER.info("[Claude life] his portal #{} at {} is {} off his house: a new one at his base first, {} (BaseYard.portalFirst)", far.id, far.at.toShortString(), Math.round(fd), makeSaid);
        return "a portal at my base first (" + makeSaid + "), not the walk to #" + far.id + " " + Math.round(fd) + " off its way, every trip";
    }
    /** The hits on his own way down to that spot under the ground (WaysOut.downTo: his trail from where it leaves the open sky; WaysOut.hitsUnder: the dark's rate and the hostiles he knows by it), as seconds of his time. 0 with no way down of his own. */
    static double trailHitsS(ClaudeEntity g, ServerLevel level, BlockPos to) {
        var down = com.claudemod.entity.nav.WaysOut.downTo(g, level, to);
        return down == null || down.isEmpty() ? 0 : com.claudemod.entity.nav.WaysOut.hitsUnder(g, level, down)[2];
    }
    /** Obsidian he saw standing by that lava: PortalMap's unlit or broken frames there that aren't a portal of his nor a ruin (a structure stays whole), each counted once, as the 8 he saw round an unlit one or 3 of a broken one; one within 6 of another he counted is the same sheet. make_obsidian at that lava mines what's in sight there first. */
    static int standingObs(ClaudeEntity g, PortalMap.Portal far, BlockPos q, java.util.Set<PortalMap.Portal> used) {
        int n = 0; for (var p : PortalMap.net(g).portals) { if (p == far || used.contains(p) || !PortalMap.OW.equals(p.dim) || p.at == null || "ruined".equals(p.by) || "him".equals(p.by) || !("unlit".equals(p.state) || "broken".equals(p.state)) || p.at.distSqr(q) > 8 * 8) continue;
            boolean same = false; for (var u : used) if (u.at.distSqr(p.at) <= 6 * 6) same = true; used.add(p); if (!same) n += "unlit".equals(p.state) ? 8 : 3; }
        return n;
    }
    record BasePlan(BlockPos lava, int farId) {}
    private static final Map<UUID, Integer> framePlans = new HashMap<>(); // the far portal his base portal is to be made from, its frame taken as he comes back out of it
    /**
     * Out of his far portal on his way back, his base portal priced from its frame (portalFirst; the user 12-15: "break the one down there and build a
     * new one up top"): with his diamond pick and its light on him, the frame's obsidian taken top down and picked up, then build_portal at his base
     * (ClaudeLife.portalHome prices carrying it home). Stage 2258.
     */
    public static void cameOut(ClaudeEntity g, ServerLevel level, PortalMap.Portal at) {
        Integer farId = framePlans.get(g.getUUID()); if (farId == null || at == null || at.id != farId || !PortalMap.OW.equals(at.dim)) return;
        var h = g.house; if (h == null) { framePlans.remove(g.getUUID()); return; }
        BlockPos home = h.outside(); for (var p : PortalMap.net(g).portals) if (PortalMap.OW.equals(p.dim) && p.at != null && p.id != at.id && !"gone".equals(p.state) && Math.sqrt(p.at.distSqr(home)) <= Weights.w("portal.base_r", 32)) { framePlans.remove(g.getUUID()); return; }
        boolean dpick = g.inventory.count(s -> s.is(Items.DIAMOND_PICKAXE) || s.is(Items.NETHERITE_PICKAXE)) > 0, light = g.inventory.count(s -> s.is(Items.FLINT_AND_STEEL)) > 0 || g.inventory.count(s -> s.is(Items.FLINT)) > 0 && g.inventory.count(s -> s.is(Items.IRON_INGOT)) > 0;
        if (!dpick || !light) { ClaudeMod.LOGGER.info("[Claude life] out of #{} at {}: its frame stays, {}: his portal at his base from it waits (BaseYard.cameOut)", at.id, at.at.toShortString(), !dpick ? "no diamond pick on him" : "nothing on him to light the new one with"); return; }
        Set<BlockPos> cells = new HashSet<>(); ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(at.at));
        while (!todo.isEmpty() && cells.size() < 64) { BlockPos q = todo.poll(); if (!level.getBlockState(q).is(Blocks.NETHER_PORTAL) || !cells.add(q)) continue; for (var d : net.minecraft.core.Direction.values()) todo.add(q.relative(d)); }
        List<BlockPos> frame = new ArrayList<>(); for (BlockPos q0 : cells) for (var d : net.minecraft.core.Direction.values()) { BlockPos q = q0.relative(d); if (!cells.contains(q) && !frame.contains(q) && (level.getBlockState(q).is(Blocks.OBSIDIAN) || level.getBlockState(q).is(Blocks.CRYING_OBSIDIAN))) frame.add(q.immutable()); }
        if (frame.size() < 10) { ClaudeMod.LOGGER.info("[Claude life] out of #{} at {}: {} obsidian round its {} portal cell(s), not a frame's 10: it stays (BaseYard.cameOut)", at.id, at.at.toShortString(), frame.size(), cells.size()); framePlans.remove(g.getUUID()); return; }
        { BlockPos any = cells.iterator().next(); boolean onX = level.getBlockState(any).getValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS) == net.minecraft.core.Direction.Axis.X; // its corners: priced, the obsidian there worth its making again (Day to Day 12-18: "4 more obsidian for later, and nothing of his left standing in the cave"); his own corner block of another kind comes too, stage 2296
          int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, yl = Integer.MAX_VALUE, yh = Integer.MIN_VALUE; for (BlockPos q : cells) { int a0 = onX ? q.getX() : q.getZ(); lo = Math.min(lo, a0); hi = Math.max(hi, a0); yl = Math.min(yl, q.getY()); yh = Math.max(yh, q.getY()); }
          List<BlockPos> corners = new ArrayList<>(); int obsC = 0; for (int a0 : new int[] {lo - 1, hi + 1}) for (int y : new int[] {yl - 1, yh + 1}) { BlockPos q = onX ? new BlockPos(a0, y, any.getZ()) : new BlockPos(any.getX(), y, a0); BlockState s = level.getBlockState(q); boolean obs = s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN); if (obs) { obsC++; corners.add(q.immutable()); } else if (!s.canBeReplaced() && com.claudemod.entity.life.TempLedger.builtCells(g).containsKey(q)) corners.add(q.immutable()); }
          boolean take = true; if (obsC > 0) { var tk = Decide.Option.of("its corners taken too", obsC * Weights.w("portal.frame_take_s", 9.4), obsC + " obsidian at its corners, with his diamond pick, nothing of his left standing there"); var lv = Decide.Option.of("its corners left", obsC * Weights.w("portal.obsidian_s", 15), obsC + " obsidian made again at lava when he wants it, and his blocks left standing there"); take = Decide.choose(g, "portal.corners", "#" + at.id + "'s frame taken for his base portal", true, List.of(tk, lv)) == tk; }
          if (take) for (BlockPos q : corners) if (!frame.contains(q)) frame.add(q); }
        frame.sort(Comparator.comparingInt((BlockPos q) -> -q.getY())); PortalMap.crossed(g, level);
        g.tasks.addFirst(new Task.Pickup(200)); for (int i = frame.size() - 1; i >= 0; i--) g.tasks.addFirst(new Task.Break(frame.get(i))); /* (every block of it picked up: 60 ticks left 2 of 10 lying and build_portal cast a frame at its lava with 8, stage 2258) */
        g.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("build_portal", "a new portal at my base", 1, "home"));
        framePlans.remove(g.getUUID()); basePending.put(g.getUUID(), new int[] {at.id, g.tickCount, g.getBlockX(), g.getBlockY(), g.getBlockZ()}); g.noteDoing("taking portal #" + at.id + " down for my portal at my base");
        ClaudeMod.LOGGER.info("[Claude life] out of #{} at {} with his diamond pick: its frame taken top down ({} obsidian), then home with it, his portal up at his base (BaseYard.cameOut)", at.id, at.at.toShortString(), frame.size());
    }
    private static final Map<UUID, int[]> basePending = new HashMap<>(); // his base portal from a far frame he took, not up yet: {that portal's id, tick of its last try, x, y, z it set off from}
    /**
     * His base portal planned from a far portal's frame he took (cameOut) and none lit at his base yet: at a step's start in the Overworld,
     * build_portal back in front when none is queued and the frame's obsidian is his (on him or in his chests): at once when he's home, else
     * his way home planned afresh from where he stands, 2 min on from its last try and 8+ from where that one set off. Rehearsal s1-dd23
     * 21:52:23: its walk home refused at his own water plug, the step dropped for gear_up; home at 22:02 with the 10 obsidian on him and no
     * portal built. Stage 2293. shortcut: the plan is kept in memory only, a restart drops it; persist with framePlans if a relaunch needs it.
     */
    public static boolean portalPending(ClaudeEntity g, ServerLevel level) {
        int[] pp = basePending.get(g.getUUID()); var h = g.house; if (pp == null || h == null || level.dimension() != Level.OVERWORLD) return false;
        BlockPos home = h.outside(), me = g.blockPosition(); double r = Weights.w("portal.base_r", 32);
        for (var p : PortalMap.net(g).portals) if (PortalMap.OW.equals(p.dim) && p.at != null && "lit".equals(p.state) && Math.sqrt(p.at.distSqr(home)) <= r) { basePending.remove(g.getUUID()); ClaudeMod.LOGGER.info("[Claude life] his portal at his base stands, #{} at {}: the one from #{}'s frame done (BaseYard.portalPending)", p.id, p.at.toShortString(), pp[0]); return false; }
        if (g.skillQueue.stream().anyMatch(s -> s.skill().equals("build_portal"))) return false;
        int obs = g.inventory.count(s -> s.is(Items.OBSIDIAN)) + ChestLedger.count(g, level, Items.OBSIDIAN); if (obs < 10) return false;
        boolean atHome = Math.sqrt(me.distSqr(home)) <= r; BlockPos last = new BlockPos(pp[2], pp[3], pp[4]);
        if (g.tickCount - pp[1] < 20 * 120 && g.tickCount >= pp[1] || !atHome && me.distSqr(last) < 8 * 8) return false;
        ClaudeMod.LOGGER.info("[Claude life] his portal at his base from #{}'s frame still to build ({} obsidian his): {} (BaseYard.portalPending)", pp[0], obs, atHome ? "home, it goes up now" : "his way home planned afresh from " + me.toShortString() + ", " + Math.round(Math.sqrt(me.distSqr(home))) + " off, his last try from " + last.toShortString());
        pp[1] = g.tickCount; pp[2] = me.getX(); pp[3] = me.getY(); pp[4] = me.getZ();
        g.skillQueue.addFirst(new com.claudemod.entity.life.Skills.Step("build_portal", "a new portal at my base", 1, "home"));
        return true;
    }
    private static final Map<UUID, BasePlan> basePlans = new HashMap<>(); // the lava his base portal was priced on, and the far portal it was priced against
    private record Reach(double s, int tick, BlockPos from) {}
    private static final Map<BlockPos, Reach> reaches = new HashMap<>();
    /** ClaudeLife.obsReachS, kept 30 s for where he stands (a plan takes up to 500 ms; his run's step asks the price again as it re-runs). */
    static double reachS(ClaudeEntity g, ServerLevel level, BlockPos q) {
        Reach r = reaches.get(q); BlockPos me = g.blockPosition();
        if (r != null && g.tickCount >= r.tick() && g.tickCount - r.tick() < 20 * 30 && r.from().distSqr(me) <= 4 * 4) return r.s();
        double s = ClaudeLife.obsReachS(g, level, q); if (reaches.size() > 64) reaches.clear(); reaches.put(q.immutable(), new Reach(s, g.tickCount, me.immutable())); return s;
    }
    /**
     * His base portal's lava gone from under his hands (refused, on his attempts, or off his lava list): the choice made again with the lava he has
     * left, against the far portal it was priced against; null while it stands. r6f-1 12-16: 397, 11, -245 priced at 13:50:37 and refused at 13:50:39
     * and 13:55:10, then 144 blocks overland for the lava by #7 itself and 87 cut down: 20 min, no portal reached.
     */
    public static String lavaGone(ClaudeEntity g, ServerLevel level) {
        BasePlan bp = basePlans.get(g.getUUID()); if (bp == null) return null;
        boolean refused = g.attempts.within(com.claudemod.entity.life.Attempts.Kind.REACH, bp.lava(), g.tickCount, 20 * 600), listed = ClaudeLife.lavaSeen(g).stream().anyMatch(q -> q.distSqr(bp.lava()) <= 2 * 2);
        if (!refused && listed) return null;
        basePlans.remove(g.getUUID());
        g.skillQueue.removeIf(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where()));
        PortalMap.Portal far = null; for (var p : PortalMap.net(g).portals) if (p.id == bp.farId()) far = p;
        String why = "the lava I planned it from at " + bp.lava().toShortString() + (refused ? " can't be worked from here" : " is gone");
        ClaudeMod.LOGGER.info("[Claude life] the portal at his base: {}: the choice again, against #{} (BaseYard.lavaGone)", why, bp.farId());
        if (far == null || !"lit".equals(far.state)) return why + ": the portal at my base left for now";
        portalBaseSaid.remove(g.getUUID());
        String r = portalFirst(g, level, far, null);
        return r != null ? why + ": " + r : why + ": by #" + far.id + " instead";
    }
    /** His temporary blocks about his base or out in the world, at a calm moment at home (a standing order never brings "his next stop": Day to Day 12-15, 220 of them waiting in World 21's save): the ledger's own priced tidy, after his piles, by day or lit. Whether he set off. */
    static boolean litter(ClaudeEntity g, ServerLevel level) {
        if (com.claudemod.entity.life.DeathLog.next(g, PortalMap.NETHER) != null || com.claudemod.entity.life.DeathLog.next(g, PortalMap.OW) != null || ClaudeLife.nightJobNo(g, level, g.blockPosition()) != null) return false;
        return com.claudemod.entity.life.TempLedger.homeTidy(g, level) > 0;
    }
    /** His lit portal at his base with dark ground beside it: a torch on the ground at each end of its frame (what comes through it, and what spawns round it, by his house; the user 12-15: safe to live beside). */
    static boolean portalLight(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null || g.inventory.count(s -> s.is(Items.TORCH)) == 0) return false;
        for (var p : PortalMap.net(g).portals) { if (!PortalMap.OW.equals(p.dim) || p.at == null || !"lit".equals(p.state) || Math.sqrt(p.at.distSqr(h.outside())) > Weights.w("portal.base_r", 32) || !level.isLoaded(p.at)) continue;
            BlockState s = level.getBlockState(p.at); if (!s.is(Blocks.NETHER_PORTAL)) continue;
            net.minecraft.core.Direction along = s.getValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS) == net.minecraft.core.Direction.Axis.X ? net.minecraft.core.Direction.EAST : net.minecraft.core.Direction.SOUTH;
            BlockPos lo = p.at; while (level.getBlockState(lo.relative(along.getOpposite())).is(Blocks.NETHER_PORTAL)) lo = lo.relative(along.getOpposite()); while (level.getBlockState(lo.below()).is(Blocks.NETHER_PORTAL)) lo = lo.below();
            BlockPos hi = lo; while (level.getBlockState(hi.relative(along)).is(Blocks.NETHER_PORTAL)) hi = hi.relative(along);
            int n = 0;
            for (BlockPos t : new BlockPos[] {lo.relative(along.getOpposite(), 2), hi.relative(along, 2)}) {
                if (!level.getBlockState(t).isAir() || !level.getBlockState(t.below()).isFaceSturdy(level, t.below(), net.minecraft.core.Direction.UP) || level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, t) >= 8 || h.touches(t) || doorWalk(g, t) || ClaudeLife.isMineCell(g, t)) continue;
                if (g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.PLACE, t, g.tickCount, 20 * 120)) continue;
                g.tasks.add(new Task.Place(t, Items.TORCH)); n++; }
            if (n == 0) continue;
            g.noteDoing("lighting round my portal");
            ClaudeMod.LOGGER.info("[Claude life] his portal at {} by his house: {} torch(es) on the ground at its frame's ends (BaseYard.portalLight)", p.at.toShortString(), n);
            return true;
        }
        return false;
    }

    // ---- his way to his portal lit as he walks it (Day to Day 12-18: "the portal is part of his base"; a player lights the way he walks again and again) ----
    private record LitWalk(long since, boolean light, BlockPos last, BlockPos looked) {}
    private static final Map<UUID, LitWalk> litWalks = new HashMap<>();
    /**
     * His walk to a portal of his (enter_portal's clock on), under the ground and heading for it: its dark lit as he passes. A torch where
     * the block light at his feet is under 8 and his last one 7 back (they spawn at block light 0, 1.18 on), and one within his reach toward
     * the dark ground he sees beside his way (12 round). Priced once a walk: the torches and their time against what its dark costs him on
     * the walks of it ahead (his timed walks' HP lost, or the dark's rate over his way down). Rehearsals s1-fc34, s1-9b6d, s1-1ede, s1-595a
     * 12-18: crowds fought in the dark cave on his way down to #7 (519-580, -24..13, -213..-253) every run, 10+ HP more than once; stage 2249.
     */
    public static void lightOnTheWay(ClaudeEntity g) {
        if (!(g.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        PortalMap.Portal p = PortalMap.walkingTo(g); if (p == null || !PortalMap.OW.equals(p.dim) || p.at == null) { litWalks.remove(g.getUUID()); lightSkipSaid.remove(g.getUUID()); return; }
        if (!(g.currentTask instanceof Task.GoTo go)) { String k = g.currentTask == null ? "no task" : "his " + g.currentTask.getClass().getSimpleName(); lightSkip(g, p, "task " + k, k + " in hand, no walk (a torch goes down on a walk)"); return; }
        if (!g.onGround() && !g.isInWater()) { lightSkip(g, p, "air", "off the ground (a jump or a drop)"); return; } // (in the water no torch goes at his feet, but the dry dark ground in his reach takes one, as a player lights a cave pool's side from the water: rehearsal s1-e84d, the drop into the cave's pool and the swim, none put down; stage 2335)
        BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ());
        if (!com.claudemod.entity.nav.Route.under(g, level, feet)) { lightSkip(g, p, "sky", "out under the sky at " + feet.toShortString()); return; }
        if (ClaudeLife.isMineCell(g, feet)) { lightSkip(g, p, "mine", "in his mine at " + feet.toShortString() + " (its own lights)"); return; }
        if (g.house != null && g.house.offBox(feet) <= 12) { lightSkip(g, p, "house", "by his house"); return; }
        if (go.pos().distSqr(p.at) >= feet.distSqr(p.at)) { lightSkip(g, p, "away", "his walk now, to " + go.pos().toShortString() + ", leads off from it"); return; }
        long since = PortalMap.walkSetOff(g); LitWalk lw = litWalks.get(g.getUUID());
        if (lw == null || lw.since() != since) { lw = new LitWalk(since, priceLight(g, level, p, feet), null, null); litWalks.put(g.getUUID(), lw); }
        if (!lw.light()) { lightSkip(g, p, "dark", "his way priced to walk dark at the set-off"); return; }
        int on = g.inventory.count(s -> s.is(Items.TORCH));
        if (on == 0) { int make = torchMakings(g); // (the price counted what his coal and sticks make: made here, 2x2, as a player crafts more mid-walk)
            int made = make <= 0 ? 0 : com.claudemod.entity.life.Crafting.craft(level, g.inventory, Items.TORCH, Math.min(make, 32), false).made();
            if (made > 0) ClaudeMod.LOGGER.info("[Claude life] out of torches on his way to his portal #{}: made {} from the coal on him (BaseYard.lightOnTheWay)", p.id, made);
            on = g.inventory.count(s -> s.is(Items.TORCH)); if (on == 0) { lightSkip(g, p, "none", "no torches left on him, nothing on him to make more: the rest of it dark"); return; } }
        BlockPos t = null; String why = null, besideWhy = null; int lightAt = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, feet);
        boolean due = lightAt < 8 && (lw.last() == null || lw.last().distSqr(feet) >= 7 * 7);
        if (due && torchSpot(g, level, feet)) { t = feet; why = "block light " + lightAt + " at his feet, his last torch " + (lw.last() == null ? "none yet" : (int) Math.sqrt(lw.last().distSqr(feet)) + " back"); }
        else if (lw.looked() == null || lw.looked().distSqr(feet) >= 7 * 7) {
            lw = new LitWalk(lw.since(), true, lw.last(), feet.immutable()); litWalks.put(g.getUUID(), lw);
            int r = (int) Weights.w("light.beside_r", 12); Vec3 eye = g.getEyePosition(); List<BlockPos> dark = new ArrayList<>(); double cx = 0, cy = 0, cz = 0;
            for (BlockPos q : BlockPos.betweenClosed(feet.offset(-r, -3, -r), feet.offset(r, 3, r))) { if (q.distSqr(feet) > r * r || !spawnable(level, q) || level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, q) > 0 || !com.claudemod.entity.life.Perception.clear(level, eye, Vec3.atCenterOf(q))) continue; dark.add(q.immutable()); cx += q.getX(); cy += q.getY(); cz += q.getZ(); } // (the dark ground he sees: what spawns there walks onto his way)
            if (dark.size() >= 3) { int lr = (int) Weights.w("light.torch_reach", 12), most = 2; // (the spot in his reach whose torch lights the most of the dark he sees, within its reach along the ground; was the spot nearer the dark's middle than he is, and dark spread evenly round him had its middle on him: none, D2D 12-19, stage 2338)
                for (BlockPos q : BlockPos.betweenClosed(feet.offset(-3, -1, -3), feet.offset(3, 2, 3))) { /* (2 up: a pocket's floor beside the water is in his reach from it, stage 2335) */ if (q.distSqr(feet) > 9 || !torchSpot(g, level, q)) continue;
                    int n = 0; for (BlockPos d : dark) if (Math.abs(d.getX() - q.getX()) + Math.abs(d.getY() - q.getY()) + Math.abs(d.getZ() - q.getZ()) <= lr) n++;
                    if (n > most) { most = n; t = q.immutable(); } }
                if (t != null) why = most + " of the " + dark.size() + " dark cell(s) he sees beside his way in its light, about " + BlockPos.containing(cx / dark.size(), cy / dark.size(), cz / dark.size()).toShortString(); else besideWhy = "no spot of the floor in his reach lights 3 of the " + dark.size() + " dark cell(s) he sees"; }
            else besideWhy = dark.size() + " dark cell(s) he sees beside his way";
        }
        if (t == null) { if (due) lightSkip(g, p, "spot", "a torch due (block light " + lightAt + " at his feet), his feet's cell takes none (" + (g.isInWater() ? "in the water" : "no full floor under it, or taken") + "), beside: " + (besideWhy != null ? besideWhy : "looked at " + (int) Math.sqrt(lw.looked().distSqr(feet)) + " back")); return; }
        BlockPos tt = t; if (inFront(g, () -> { int n0 = g.tasks.size(); g.tasks.add(new Task.Place(tt, Items.TORCH)); return g.tasks.size() - n0; }) == 0) { lightSkip(g, p, "queue", "the torch at " + tt.toShortString() + " didn't go in his queue"); return; }
        litWalks.put(g.getUUID(), new LitWalk(lw.since(), true, t, lw.looked()));
        ClaudeMod.LOGGER.info("[Claude life] a torch at {} on his way to his portal #{} at {}: {} ({} on him) (BaseYard.lightOnTheWay)", t.toShortString(), p.id, p.at.toShortString(), why, g.inventory.count(s -> s.is(Items.TORCH)));
    }
    private static final Map<UUID, Map<String, Integer>> lightSkipSaid = new HashMap<>();
    /** A light step on his walk that put nothing down, and why: each why said once a walk and again each 31 s it comes back (no portal spot in it: a why that holds is news, not a conflict; rehearsal s1-e84d 12-19: none went down in the dark cave and no line said why). */
    private static void lightSkip(ClaudeEntity g, PortalMap.Portal p, String key, String why) {
        Map<String, Integer> said = lightSkipSaid.computeIfAbsent(g.getUUID(), u -> new HashMap<>()); Integer at = said.get(key); if (at != null && g.tickCount - at < 20 * 31) return;
        said.put(key, g.tickCount);
        ClaudeMod.LOGGER.info("[Claude life] no torch on his way to his portal #{} now: {} (BaseYard.lightOnTheWay)", p.id, why);
    }
    /** Torches his pack makes on the spot: a coal or charcoal and a stick make four, the sticks from his planks or logs (2x2, no table). */
    static int torchMakings(ClaudeEntity g) {
        int coal = g.inventory.count(s -> s.is(Items.COAL) || s.is(Items.CHARCOAL)); if (coal == 0) return 0;
        int sticks = g.inventory.count(s -> s.is(Items.STICK)) + 2 * g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)) + 8 * g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.LOGS));
        return 4 * Math.min(coal, sticks);
    }
    /** Ground a mob spawns on: open feet and head, a full top under them, no fluid. */
    private static boolean spawnable(ServerLevel level, BlockPos q) { return level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getFluidState(q).isEmpty() && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty() && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP); }
    /** A cell a floor torch of his goes in: open, dry, a full top under it, not one his hands gave up on lately. */
    private static boolean torchSpot(ClaudeEntity g, ServerLevel level, BlockPos q) { return level.getBlockState(q).canBeReplaced() && level.getFluidState(q).isEmpty() && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP) && !g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.PLACE, q, g.tickCount, 20 * 60); }
    /** Light his way to p as he walks it, or walk it dark: the torches he can put down (on him and what the coal on him makes, none kept back: past his portal is the Nether, where torches do nothing, and back out his way is this one, lit; rehearsal s1-bdbf 17:45:24: a fixed 8 kept, "~6 of the ~28") and their time against its dark's hits on the walks of it ahead, the rest of it priced as dark. */
    private static boolean priceLight(ClaudeEntity g, ServerLevel level, PortalMap.Portal p, BlockPos feet) {
        Dark d = darkOf(g, level, p); int on = g.inventory.count(s -> s.is(Items.TORCH)), make = torchMakings(g), torches = wayTorches(g, level, p, feet), lit = Math.min(torches, on + make); double leftDark = 1 - lit / (double) torches;
        var light = lit <= 0 ? Decide.Option.out("light it as he passes", "no torches on him, no coal and sticks for any") : Decide.Option.of("light it as he passes", lit * Weights.w("light.torch_s", 2) + darkS(g, d, leftDark),
            "~" + lit + (lit < torches ? " of the ~" + torches : "") + " torch(es), one every 7 of its dark and toward the dark beside it" + (make > 0 ? ", up to " + make + " of them made from the coal on him" : "") + (lit < torches ? ", the last ~" + Math.round(leftDark * 100) + "% of it left dark (no more on him)" : ", " + (on + make - lit) + " to spare"));
        var dark = Decide.Option.of("walk it dark", darkS(g, d, 1), d.say());
        return Decide.choose(g, "route.light", "his way to his portal #" + p.id + " at " + p.at.toShortString(), true, List.of(light, dark)) == light;
    }
    /** The dark on his way down to a portal of his: hits a walk, and where the figure comes from (his timed walks of it, or the dark's rate over his way down). */
    private record Dark(double hits, String from) { String say() { return "~" + String.format("%.1f", hits) + " hit(s) a walk in its dark (" + from + "), each a mob met and fought, " + Math.round(Weights.w("light.walks_ahead", 2)) + " walk(s) of it ahead"; } }
    private static Dark darkOf(ClaudeEntity g, ServerLevel level, PortalMap.Portal p) {
        double per = Math.max(0.5, Decide.throughArmor(g, Decide.hitHp())), hits = com.claudemod.entity.nav.WaysOut.underHits(g, level, p.at)[0]; String from = "the dark's rate over his way down, as his portal walks have met it"; // (WaysOut reads the way at Decide.caveHitRate: what 25 rehearsal portal walks measured, 12-19)
        if (!p.trips.isEmpty()) { double hp = 0; for (double[] tr : p.trips) hp += tr[1]; hp /= p.trips.size(); if (hp / per > hits) { hits = hp / per; from = "his " + p.trips.size() + " timed walk(s) of it, ~" + Math.round(hp) + " HP lost a walk"; } }
        return new Dark(hits, from);
    }
    /** A share f of that dark left unlit over the walks of it ahead, in seconds: each walk's hits at his health now (he heals between walks), their HP through his armor and the chance they put him low or kill him, and a fight with each (rehearsal s1-fc34's fights in that cave, 72 s and 50 s). Was the walks' hits all at once, the count read as HP (Decide.hpS takes HP): ~2.3x low on the HP, 12-19. */
    private static double darkS(ClaudeEntity g, Dark d, double f) { double h = d.hits() * f, per = Math.max(0.5, Decide.throughArmor(g, Decide.hitHp())); return h <= 0 ? 0 : Weights.w("light.walks_ahead", 2) * (Decide.hpS(g, 0, h * per, per) + h * Weights.w("light.fight_s_per_hit", 8)); }
    /** The torches his way down to p takes, one every 7 of it and half again toward the dark beside it: his own way down where he knows one (a drop in it lights nothing), else the straight line from `from` with its wind. */
    static int wayTorches(ClaudeEntity g, ServerLevel level, PortalMap.Portal p, BlockPos from) {
        List<BlockPos> down = com.claudemod.entity.nav.WaysOut.downTo(g, level, p.at); double len = 0;
        if (down != null && down.size() > 1) for (int i = 1; i < down.size(); i++) { BlockPos a = down.get(i - 1), b = down.get(i); len += a.getY() - b.getY() > 3 ? 1 : Math.sqrt(a.distSqr(b)); }
        else len = Math.sqrt(from.distSqr(p.at)) * Weights.w("light.wind", 1.3);
        return Math.max(1, (int) Math.ceil(len / 7 * 1.5));
    }
    private static final Map<UUID, long[]> lightKits = new HashMap<>(); // (the portal and the server tick of his last set-off weighed)
    /**
     * Setting off for a far portal of his with a dark way down to it, short of the torches it takes: made here first (logs from his chests into charcoal, sticks, as
     * Procure plans it: crafts and smelts only), or lit as far as what he has goes, or walked dark, priced as the light step prices them. Rehearsal s1-bdbf 17:44:34:
     * off from his house with 14 torches for ~28, the 23 logs he had put in his chest three minutes before; charcoal was in no price, and at the cave it was "~6 of the ~28".
     */
    public static String lightKit(ClaudeEntity g, ServerLevel level, PortalMap.Portal p, com.claudemod.entity.life.Skills.Step then) {
        if (level.dimension() != Level.OVERWORLD || p == null || p.at == null || !PortalMap.OW.equals(p.dim) || g.getServer() == null) return null;
        long now = g.getServer().getTickCount(); long[] was = lightKits.get(g.getUUID()); if (was != null && was[0] == p.id && now - was[1] < 20 * 600) return null; // (once a set-off: what it chose stands for the walk)
        Dark d = darkOf(g, level, p); if (d.hits() <= 0) return null; lightKits.put(g.getUUID(), new long[] {p.id, now});
        BlockPos over = new BlockPos(p.at.getX(), level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.at.getX(), p.at.getZ()), p.at.getZ());
        int need = wayTorches(g, level, p, over), on = g.inventory.count(s -> s.is(Items.TORCH)), have = on + torchMakings(g);
        if (have >= need) return null;
        Procure.Plan plan = Procure.plan(g, level, Items.TORCH, need); String no = plan.problem(); double makeS = 0; int smelts = 0;
        if (no == null) for (var s : plan.steps()) { if (s.skill().equals("smelt")) { makeS += s.count() * Weights.w("procure.smelt_s", 10); smelts += s.count(); } else if (s.skill().equals("craft")) makeS += Weights.w("light.craft_s", 2); else { no = "it takes " + s.skill() + " " + s.target() + " out in the world"; break; } }
        if (no == null && plan.steps().isEmpty()) no = "nothing his pack or chests make them from";
        double fetch = 0; if (no == null && plan.fromChests() != null) for (var e : plan.fromChests().entrySet()) for (var sp : ChestLedger.where(g, level, s -> s.is(e.getKey()))) fetch = Math.max(fetch, 2 * sp.dist() / Decide.sprint() + Weights.w("light.chest_s", 3));
        double ts = Weights.w("light.torch_s", 2);
        var make = no != null ? Decide.Option.out("make them first", no) : Decide.Option.of("make them first", makeS + fetch + need * ts, "~" + (need - have) + " more (" + (smelts > 0 ? smelts + " charcoal smelted, " : "") + "the crafts" + (fetch > 0 ? ", " + Math.round(fetch) + " s to his chests and back" : "") + "), then all ~" + need + " put down on his way");
        var asIs = have <= 0 ? Decide.Option.out("light what he has", "no torches on him") : Decide.Option.of("light what he has", have * ts + darkS(g, d, 1 - have / (double) need), "~" + have + " of the ~" + need + ", the last ~" + Math.round(100 - 100.0 * have / need) + "% of it left dark");
        var dark = Decide.Option.of("walk it dark", darkS(g, d, 1), d.say());
        var pick = Decide.choose(g, "route.light_kit", "setting off for his portal #" + p.id + " at " + p.at.toShortString() + " with " + on + " torch(es), its dark way down ~" + need, true, List.of(make, asIs, dark));
        if (pick != make) return null;
        if (then != null) g.skillQueue.addFirst(then);
        List<com.claudemod.entity.life.Skills.Step> q = new ArrayList<>(plan.steps());
        if (plan.fromChests() != null) for (var e : plan.fromChests().entrySet()) if (e.getValue() > 0) q.add(0, new com.claudemod.entity.life.Skills.Step("take_from_chest", BuiltInRegistries.ITEM.getKey(e.getKey()).getPath(), e.getValue())); // (his logs out of his chest first, as gear_up takes its wholes)
        for (int i = q.size() - 1; i >= 0; i--) g.skillQueue.addFirst(q.get(i));
        g.noteDoing("making torches for the dark way to my portal");
        ClaudeMod.LOGGER.info("[Claude life] setting off for his portal #{} at {}: its dark way down takes ~{} torches, {} on him: the rest made here first: {} (BaseYard.lightKit)", p.id, p.at.toShortString(), need, on, Procure.describe(q));
        return "first ~" + (need - have) + " more torches for the dark way down to my portal #" + p.id + ", made here, then the walk";
    }

    // ---- paths between his house, mine and portal (the user 12-13: "Not every build should have a path ... but it's something he should know how to do") ----
    /** Whether his base gets paths, priced once for the places it has (the laying against his taste for paths at this base, from its site, so some get them and some don't); then laid a stretch a round. Their "make paths between ..." lays them whatever this said. */
    static boolean basePaths(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null || !h.built) return false;
        List<PathBuild.End> ends = new ArrayList<>(); PathBuild.End he = PathBuild.house(g, level); if (he == null) return false; ends.add(he);
        PathBuild.End me = PathBuild.mine(g, level); if (me != null) ends.add(me); PathBuild.End pe = PathBuild.portal(g, level, ends); if (pe != null) ends.add(pe);
        if (ends.size() < 2) return false;
        String key = ends.stream().map(PathBuild.End::name).reduce((a, c) -> a + "," + c).orElse(""), was = g.pref("base_paths", "");
        if (was.equals("no:" + key) || was.equals("done:" + key)) return false;
        if (!was.equals("yes:" + key)) {
            int cells = 0; for (int i = 1; i < ends.size(); i++) cells += (int) Math.sqrt(ends.get(0).row().get(0).distSqr(ends.get(i).row().get(0))) * Math.max(ends.get(0).row().size(), ends.get(i).row().size());
            double taste = 0.3 + (Math.floorMod(h.centre().asLong() * 0x9E3779B97F4A7C15L >>> 13, 15)) / 10.0; // 0.3-1.7: how much paths are this base's look
            var lay = Decide.Option.of("lay paths", cells * Weights.w("path.lay_cell_s", 1), "~" + cells + " cell(s) between his " + key);
            var none = Decide.Option.of("leave the ground", (ends.size() - 1) * Weights.w("path.no_path_s", 60) * taste, "the walks between them on the bare ground, his taste for paths here x" + String.format("%.1f", taste));
            var pick = Decide.choose(g, "base.paths", "his " + key, true, List.of(lay, none));
            g.prefs.put("base_paths", (pick == lay ? "yes:" : "no:") + key); if (pick != lay) return false;
        }
        int n = PathBuild.network(g, level, ends, 24);
        if (n == 0) { g.prefs.put("base_paths", "done:" + key); ClaudeMod.LOGGER.info("[Claude life] his base's paths between his {} are laid (BaseYard.basePaths)", key); return false; }
        if (n < 0) return false;
        g.noteDoing("laying the paths between my " + key.replace(",", ", ")); return true;
    }

    // ---- the walk round his base (the user 12-13: "everything he does should be clean and polished"): what an expert puts right before he calls his base done ----
    /** What his walk round his house finds: blocks in its box that are no part of it, holes in his yard, stations of his outside his builds with things in them, his temporary blocks still standing by it. */
    public record Walk(List<BlockPos> strays, List<BlockPos> holes, List<BlockPos> stations, List<BlockPos> litter) {
        void say(ClaudeEntity g) {
            int n = strays.size() + holes.size() + stations.size() + litter.size(); if (n == 0) return;
            Integer last = walkSaid.get(g.getUUID()); if (last != null && g.tickCount - last < 20 * 600) return; walkSaid.put(g.getUUID(), g.tickCount);
            ClaudeMod.LOGGER.info("[Claude life] his base walked round: {} stray block(s) in his house{}, {} hole cell(s) in his yard{}, {} station(s) of his out in his yard{}, {} temporary block(s) of his still standing in it{} (BaseYard.walk)",
                strays.size(), strays.isEmpty() ? "" : " (" + strays.get(0).toShortString() + ")", holes.size(), holes.isEmpty() ? "" : " (" + holes.get(0).toShortString() + ")", stations.size(), stations.isEmpty() ? "" : " (" + stations.get(0).toShortString() + ")", litter.size(), litter.isEmpty() ? "" : " (" + litter.get(0).toShortString() + ")");
        }
    }
    private static final Map<UUID, Integer> walkSaid = new HashMap<>();
    /** Ground a yard is made of (never a stray: the land itself). */
    private static boolean ground(BlockState s) { return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || s.is(Blocks.FARMLAND) || s.is(Blocks.DIRT_PATH) || s.is(BlockTags.SNOW) || s.is(Blocks.CLAY); }
    /** The top of the ground at x, z as his yard's hole finder reads it: his house's own wall and floor are ground level there, his temporary blocks no ground; MIN_VALUE: water. Nothing solid down to 6 under: a shaft's mouth or a deep pit, capped 3 deep from the top, the cells under it past his reach from the rim. */
    static int groundTop(ClaudeEntity g, ServerLevel level, HouseBlueprint h, int y0, int x, int z) { for (int y = y0 + 4; y >= y0 - 6; y--) { BlockPos p = new BlockPos(x, y, z); if (h.touches(p) && y <= y0) return y0 - 1; /* (his house's wall and floor: ground level there, so a hole hugging his wall reads as one; r2e-1 12-16, his shaft beside his door) */ if (h.touches(p) || com.claudemod.entity.life.TempLedger.has(g, p)) continue; BlockState s = level.getBlockState(p); if (!s.getFluidState().isEmpty()) return Integer.MIN_VALUE; if (!s.getCollisionShape(level, p).isEmpty() && (ground(s) || !s.is(BlockTags.LEAVES))) { if (fillerAtFace(g, level, p, s)) continue; return y; } } return y0 - 1 - (int) Weights.w("yard.shaft_cap", 3); }
    private static final Set<Block> FILLER = Set.of(Blocks.COBBLESTONE, Blocks.COBBLED_DEEPSLATE, Blocks.NETHERRACK);
    /** A block of the kind his walks and stand-ins put down (cobblestone, its like) at his grass yard's face, open over it, put there by no player: no ground, the hole under it still open (rehearsal s1-2142 12-17, 389, 68, -258: his walk's cobblestone bridge kept at the face by the referee, his fill counting the hole filled). */
    static boolean fillerAtFace(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState s) {
        if (!FILLER.contains(s.getBlock()) || !dirtFace(g, level, p)) return false;
        for (ServerPlayer pl : level.players()) if (!(pl instanceof ClaudeEntity) && PlayerProfile.placedBy(pl).contains(p)) return false; // (theirs: never his yard's to dig out)
        return true;
    }
    /** The column x, z a hole of his yard: lower than most of the ground round it, by 8 at most, no higher than his floor. {its top, the ground's height round it}, the cells between a hole; null: none. */
    static int[] holeSpan(ClaudeEntity g, ServerLevel level, HouseBlueprint h, int y0, int x, int z) {
        int t = groundTop(g, level, h, y0, x, z); if (t == Integer.MIN_VALUE || t > y0) return null;
        int[] ring = new int[8]; int k = 0, n = 0; for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { if (dx == 0 && dz == 0) continue; int rt = groundTop(g, level, h, y0, x + dx, z + dz); ring[k++] = rt; if (rt != Integer.MIN_VALUE) n++; }
        if (n < 6) return null; java.util.Arrays.sort(ring); int med = ring[4]; // (the ground round it, most of it: its middle height)
        if (med <= t || med - t > (int) Weights.w("yard.hole_depth", 8) || med > y0) return null; // (level with it, or past 8 deep: no yard hole)
        return new int[] {t, med};
    }
    /** p in a hole of his yard (12 round his house, no build's column): {the hole's top, its face height}; null: none. */
    static int[] yardHoleAt(ClaudeEntity g, ServerLevel level, BlockPos p) {
        var h = g.house; if (h == null || level == null || level.dimension() != Level.OVERWORLD || h.offBox(p) > 12 || h.touches(p)) return null;
        int y0 = h.design != null ? h.corner.getY() : h.origin.getY(); if (h.touches(new BlockPos(p.getX(), y0 - 1, p.getZ())) || h.touches(new BlockPos(p.getX(), y0, p.getZ()))) return null;
        for (BlockPos k : ClaudeLife.layoutKeep(g, level, h.centre(), "house")) if (k.getX() == p.getX() && k.getZ() == p.getZ()) return null; // (a column of another build of his)
        int[] sp = holeSpan(g, level, h, y0, p.getX(), p.getZ()); return sp == null || p.getY() <= sp[0] || p.getY() > sp[1] ? null : sp;
    }
    private static final Map<UUID, Map<BlockPos, Integer>> wayFilled = new HashMap<>();
    /** Put down by his walk as his yard's ground (BaseYard.wayFills), the last minute: no temporary block of his ledger's. */
    public static boolean wayFilled(ClaudeEntity g, BlockPos p) { var m = wayFilled.get(g.getUUID()); Integer at = m == null ? null : m.get(p); return at != null && g.tickCount - at <= 20 * 60 && g.tickCount >= at; }
    /**
     * A walk's puts into a hole of his yard: the hole's column filled as his yard's fill would, bottom up, dirt at his grass yard's face, in
     * place of a temporary bridge to take back up (rehearsal s1-2142 12-17, 389, 68, -258: his walk's cobblestone over the hole under his
     * old table, taken up as he set off, put down again by the walk back, the take-up refused and the cobblestone left at the face). Short
     * of the block a cell takes (dirt at the face): that put as it was. The tasks, his yard's puts in place.
     */
    public static List<Task> wayFills(ClaudeEntity g, List<Task> tasks) {
        if (g.house == null || !(g.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || tasks.stream().noneMatch(k -> k instanceof Task.Place)) return tasks;
        List<Task> out = new ArrayList<>(); Map<Item, Integer> left = new HashMap<>(); Set<BlockPos> done = new HashSet<>(); int n = 0;
        for (Task k : tasks) {
            int[] sp = k instanceof Task.Place pl && pl.want() == null && level.getBlockState(pl.pos()).canBeReplaced() ? yardHoleAt(g, level, pl.pos()) : null; if (sp == null) { out.add(k); continue; }
            BlockPos p = ((Task.Place) k).pos(); List<Task> col = new ArrayList<>(); Map<Item, Integer> use = new HashMap<>(left);
            for (int y = sp[0] + 1; y <= p.getY(); y++) { BlockPos q = new BlockPos(p.getX(), y, p.getZ()); if (done.contains(q) || !level.getBlockState(q).canBeReplaced()) continue;
                BlockState like = Blocks.DIRT.defaultBlockState(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockState n0 = level.getBlockState(q.relative(d)); if (ground(n0)) { like = n0; break; } }
                Item it = use.computeIfAbsent(Items.DIRT, i -> g.inventory.count(s -> s.is(i))) > 0 ? Items.DIRT : y == sp[1] && dirtFace(g, level, q) ? null : fillFor(g, like, false);
                if (it == null || use.computeIfAbsent(it, i -> g.inventory.count(s -> s.is(i))) <= 0) { col = null; break; }
                use.merge(it, -1, Integer::sum); col.add(new Task.Place(q, it)); }
            if (col == null || col.isEmpty()) { out.add(k); continue; }
            left = use; var m = wayFilled.computeIfAbsent(g.getUUID(), u -> new HashMap<>()); if (m.size() > 256) m.clear();
            for (Task c0 : col) { BlockPos q = ((Task.Place) c0).pos(); done.add(q); m.put(q.immutable(), g.tickCount); }
            ClaudeLife.bridgeBlocks().remove(p); out.addAll(col); n += col.size();
        }
        if (n > 0) ClaudeMod.LOGGER.info("[Claude life] his walk crosses {} cell(s) of a hole in his yard: filled as his yard's fill would, the ground made good, no bridge to take back up (BaseYard.wayFills)", n);
        return out;
    }
    /** For the referee: a cell in a hole of his yard, what his yard's fill wants of it now. True: solid as it stands (the ground made good); false: open (a block not of the ground's kind at his grass yard's face: out, its own in after); null: no hole of his yard. */
    public static Boolean refereeWants(ClaudeEntity g, ServerLevel level, BlockPos p) {
        int[] sp = yardHoleAt(g, level, p); if (sp == null) return null;
        BlockState s = level.getBlockState(p); if (s.canBeReplaced()) return true;
        return !(p.getY() == sp[1] && dirtFace(g, level, p) && !s.is(BlockTags.DIRT));
    }
    public static Walk walk(ClaudeEntity g, ServerLevel level, ServerPlayer owner) {
        var h = g.house; int[] b = h.box(); var cells = h.cells(); var planned = h.design != null ? h.plan().keySet() : null;
        Set<BlockPos> theirs = owner == null ? Set.of() : new HashSet<>(PlayerProfile.placedBy(owner));
        int y0 = h.design != null ? h.corner.getY() : h.origin.getY(), top = y0; for (BlockPos p : cells.keySet()) top = Math.max(top, p.getY());
        List<BlockPos> strays = new ArrayList<>(), holes = new ArrayList<>(), stations = new ArrayList<>();
        boolean building = building(g, level); // (his house going up or being mended: its scaffold and the dirt it digs are the build's, the walk waits for it to finish: 2157 had the walk take his roof tower down under him)
        for (BlockPos q0 : BlockPos.betweenClosed(b[0], y0, b[1], b[2], top + 2, b[3])) {
            BlockState s = level.getBlockState(q0); if (s.isAir() || s.getCollisionShape(level, q0).isEmpty() || s.hasBlockEntity() || ground(s) || s.is(BlockTags.LEAVES)) continue;
            var r = cells.get(q0); if (r != null && (planned == null ? r != HouseBlueprint.Role.INTERIOR : planned.contains(q0) || r != HouseBlueprint.Role.INTERIOR)) continue; // a cell of the house's own: its upkeep's
            if (h.skip.contains(q0) || theirs.contains(q0) || s.is(BlockTags.LOGS) && natural(level, q0) || building && com.claudemod.entity.life.TempLedger.has(g, q0)) continue; // (his mine's own cells; theirs; a growing tree is the yard's; his scaffold while he builds)
            strays.add(q0.immutable());
        }
        // the yard: columns round his house (12 out) not under any build of his; a column lower than most of the ground round it is a hole he (or a creeper, a fall) left
        Set<Long> built = new HashSet<>(); for (BlockPos k : ClaudeLife.layoutKeep(g, level, h.centre(), "house")) /* (his other builds; his house's own cells are touches() above: its eaves blanked the ring against his walls, r2e-1's shaft by his door never read) */ built.add(BlockPos.asLong(k.getX(), 0, k.getZ()));
        if (!building) for (int x = b[0] - 12; x <= b[2] + 12; x++) for (int z = b[1] - 12; z <= b[3] + 12; z++) {
            if (h.touches(new BlockPos(x, y0 - 1, z)) || h.touches(new BlockPos(x, y0, z)) || built.contains(BlockPos.asLong(x, 0, z))) continue; // (his house's own floor and walls; under its eaves is yard: World 21's holes 2 out of his door were in the ring this used to skip)
            int[] sp = holeSpan(g, level, h, y0, x, z); if (sp == null) continue;
            for (int y = sp[0] + 1; y <= sp[1]; y++) holes.add(new BlockPos(x, y, z));
        }
        Set<BlockPos> his = new LinkedHashSet<>(g.myStations); his.addAll(g.storageChests); his.addAll(ClaudeLife.junkChests(g));
        for (BlockPos p : his) { // his stations out in his yard, outside his builds: a table, a furnace, a chest (his junk chest too), empty or not (the user 12-15: "a chest and furnace on the outside of his house"; World 21's from before the house went up)
            if (!level.isLoaded(p) || off(b, p) > 12 || h.chestCells().contains(p) || cells.containsKey(p) || theirs.contains(p) || ClaudeLife.anyNookChest(g, p) || com.claudemod.entity.life.BaseChoice.shares(g, p) || com.claudemod.entity.life.TempLedger.has(g, p)
                    || ClaudeLife.isMineCell(g, p) || ClaudeLife.touchesMine(g, p) || g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(p) || g.farm != null && g.farm.touches(p)) continue; // (his house's own, his nook's, his mine's, his farm's: in their builds; one on his ledger is for now, taken back when its job is done)
            BlockState s = level.getBlockState(p);
            if (!(s.is(Blocks.CRAFTING_TABLE) || s.getBlock() instanceof net.minecraft.world.level.block.AbstractFurnaceBlock || s.getBlock() instanceof net.minecraft.world.level.block.ChestBlock)) continue;
            if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f && !f.getItem(0).isEmpty()) continue; // (cooking: its smelt's own, brought in once it's done)
            stations.add(p.immutable());
        }
        List<BlockPos> litter = building ? List.of() : com.claudemod.entity.life.TempLedger.standing(g, level, p -> off(b, p) <= 12 && !h.touches(p) && !com.claudemod.entity.life.TempLedger.underHouse(g, p)); // (his temporary blocks in his yard: a pillar, a bridge, a step; World 21's dirt pillar stood 15 h by his door)
        return new Walk(strays, holes, stations, litter);
    }
    private static final Map<UUID, Integer> leftYardAt = new HashMap<>(); private static final Map<UUID, Task> leftYardGo = new HashMap<>(); // (the walk his last look was for: a new walk off gets its own look)
    /**
     * Setting off from his yard (a walk that ends 24+ out, from within 12 of his house): the holes by his house (3 out of it) filled first, priced
     * as his yard's tidy prices a hole cell; the rest of his yard waits for a calm moment and his piles. A pile whose clock runs here comes first;
     * one in the other world is frozen while he's here. Rehearsal r2e-1 12-16 16:37:48: off for #7 with the shaft he came up by beside his door
     * and the pit he fell in after his table open (his cobblestone out of it taken up by his ledger: a third hole). Whether he set it going.
     */
    public static boolean leavingYard(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null || level.dimension() != Level.OVERWORLD || !g.onGround() || g.planning || g.holdingNight() || g.holdingCover() || g.commandActive) return false;
        Task.GoTo go = g.currentTask instanceof Task.GoTo c0 ? c0 : g.currentTask == null && g.tasks.peek() instanceof Task.GoTo n ? n : null; if (go == null) return false; // (a take-up or a put of his own first, his ledger's or his yard's, stands at the head of his queue: no walk to go by yet)
        int next = leftYardAt.getOrDefault(g.getUUID(), -100000); if (leftYardGo.get(g.getUUID()) == go && g.tickCount < next && next - g.tickCount <= 20 * 30) return false; // (asked a moment ago, for this walk: stage 2214 after 2213, his walk off 7 s after one with nothing to fill got no look)
        leftYardGo.put(g.getUUID(), go);
        if (h.offBox(g.blockPosition()) > (g.tickCount < wantDirt.getOrDefault(g.getUUID(), -1) ? 16 : 12) || !stands(g, level, h)) return false; // (out at the dirt he dug past his yard: his fill still his, rehearsal s2-ea95 12-17, stage 2236)
        BlockPos dest = go.pos(); for (Task q : g.tasks) { if (q instanceof Task.GoTo gq) dest = gq.pos(); else if (!(q instanceof Task.Pillar) && !(q instanceof Task.Leap)) break; }
        if (h.offBox(dest) <= 24) return false; // (not leaving)
        if (com.claudemod.entity.life.DeathLog.ticking(g, level) != null || ClaudeLife.nightJobNo(g, level, h.centre()) != null || !com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty()) return false;
        int y0 = h.design != null ? h.corner.getY() : h.origin.getY();
        List<BlockPos> by = new ArrayList<>(); for (BlockPos p : walk(g, level, null).holes()) if (h.offBox(p) <= 3 && p.getY() >= y0 - 2) by.add(p);
        for (BlockPos p : craters(g).keySet()) if (level.isLoaded(p) && !ClaudeLife.isCastBlock(p) && h.offBox(p) <= 12 && p.getY() >= y0 - 2 && !h.touches(p) && level.getBlockState(p).canBeReplaced() && level.getFluidState(p).isEmpty() && openAbove(level, p, y0 + 2) && !by.contains(p)) by.add(p.immutable()); // (open up to above the ground: one shut in under his face is no hole, its face would be dug to fill it, rehearsal s1-fdc4 11:57, 389, 68, -258; stage 2253) (a creeper's crater in his yard, on his list from the blast: the ground round his house solid (the user), on his way out too; his yard's tidy at a calm moment never came on a run with his pile waiting, rehearsal s1-ffd4 12-18, 398, 70, -258 5 off his house, 47 blocks, left open when he set off for #7; stage 2251) // (what his hands fill from the rim on his way out, a block of his in it made ground; a pit to climb into waits for a calm moment home: World 21's eave pit, 5 deep, dived into and dug back out of, stage 2210)
        for (BlockPos p : com.claudemod.entity.life.TempLedger.standing(g, level, p -> h.offBox(p) <= 3 && p.getY() <= y0 - 1 && p.getY() >= y0 - 2 && !h.touches(p))) if (!by.contains(p)) by.add(p); // his own blocks in the ground by his house made ground with it, never his ledger's take-up first and a hole after (Day to Day 12-17: his step over the pit came up, the cell under it gave up NO_FACE from a step out of his door)
        int freshT = 20 * (int) Weights.w("yard.fresh_s", 300); List<BlockPos> fresh = new ArrayList<>();
        for (var e : dugAt(g).entrySet()) { BlockPos p = e.getKey(); if (g.tickCount - e.getValue() <= freshT && h.offBox(p) <= 3 && level.isLoaded(p) && !ClaudeLife.isCastBlock(p) && level.getBlockState(p).canBeReplaced()) { fresh.add(p); if (!by.contains(p)) by.add(p); } } // a cell of his yard his own hands opened in the last minutes: left open, it costs his run's clean bar (rehearsal s2-ea95 12-17 19:46:48: his fill's way down into a pit dug 393, 68, -249, and he set off with it open)
        if (by.isEmpty()) { leftYardAt.put(g.getUUID(), g.tickCount + 20 * 30); return false; }
        var held = leftYardHold.get(g.getUUID()); boolean hold = held != null && held.getKey().equals(dest) && g.tickCount < held.getValue(); if (hold && fresh.isEmpty()) return false; // (left for when he's back, on this walk: not asked again at each new leg of it, only a fresh hole of his own; rehearsal s1-5c1c 13:31-13:34, 5 looks and fills in 3 min of his food trip)
        List<BlockPos> ask = hold ? fresh : by;
        // priced against what it puts off: his walk waits on it; a timed run's seconds count double, out of food his way to it waits too, at night it's longer out in the dark (rehearsal s1-5c1c 12-17: each round "~14-32 s" alone, ~3 min in all of a food trip at night, hunger 18 to 6)
        boolean run = ClaudeLife.safehouseRun(g); int food = g.getFoodData().getFoodLevel(); boolean unfed = food < 20 && Kit.carried(g) < com.claudemod.entity.life.Food.mealPts(); long tod = level.getDayTime() % 24000; boolean night = tod >= 12500 && tod < 23460 || level.isThundering();
        com.claudemod.entity.life.Skills.Step waiting = g.skillQueue.peekFirst(); // (a step of his plan waits behind the fill: put off as long as it runs; rehearsal s1-fdc4 11:56:56-12:06, "step: -" through 10 min of fill, his run's food never fished; stage 2254)
        double x = (run ? Weights.w("yard.run_time_x", 2) : 1) + (unfed ? Weights.w("yard.unfed_x", 2) : 0) + (night ? Weights.w("yard.night_x", 1) : 0) + (waiting != null ? Weights.w("yard.step_wait_x", 1) : 0);
        int dirtOn = g.inventory.count(s -> s.is(Items.DIRT)), most = (int) Weights.w("yard.leave_fill_max", 48); java.util.function.ToIntFunction<List<BlockPos>> shortOf = l -> { int[] sh = new int[1]; fillHoles(g, level, l, true, most, sh); return sh[0]; }; // (dirt fetched only for what he carries can't fill: his grass yard's face takes dirt, under it the ground's kind does; stage 2218, sand and cobblestone on him for a pit in sand, was sent past his yard for dirt)
        java.util.function.ToDoubleFunction<List<BlockPos>> workOf = l -> { int sh = shortOf.applyAsInt(l); var fl = sh == 0 ? null : fetch(g, level, dirtOn + sh); return fillS(l.size()) + (fl == null ? 0 : fl.s()); }; // what it takes: his fill at its measured rate, and the dirt fetched first
        int short0 = shortOf.applyAsInt(ask); var f = short0 == 0 ? null : fetch(g, level, dirtOn + short0); double work = workOf.applyAsDouble(ask), bar = fresh.isEmpty() ? 0 : Weights.w("tidy.open_litter_s", 900);
        java.util.function.Predicate<BlockPos> doorWay = p -> doorWalk(g, p.atY(y0)); // (a hole in his door's way: his ways in and out cross it)
        double doorLeft = Weights.w("yard.door_passes", 2.2) * Weights.w("yard.door_way_s", 11) + Weights.w("yard.door_cover_p", 0.25) * Weights.w("yard.door_cover_s", 60); // (his door's way holed while it stands: his way in made each time he goes in or out, ~9-13 s real (the blaze session's, stage 2660), ~2.2 passes of his door a run; and his house no cover at night, cover.house in 5 of 20 runs, ~60 s round his yard and up a pillar instead (s1-2a37 06:34-06:36); the rehearsals 12-16..12-18, Day to Day 12-18)
        java.util.function.ToDoubleFunction<List<BlockPos>> waitOf = l -> { double s0 = 0; boolean door = false; for (BlockPos p : l) if (doorWay.test(p)) door = true; else s0 += Weights.w("yard.hole_wait_s", 1.5); return s0 + (door ? doorLeft : 0); }; // (the rest of his yard: its wait for a calm moment home, 1.5 s a cell) // (a hole by his house his own hands opened just now, left open: what it costs his run's clean bar, the user's "nothing of his showing"; Day to Day 12-17)
        var fix = Decide.Option.of("fill them now", work * x, ask.size() + " hole cell(s) by his house" + (f == null ? "" : ", " + f.detail()) + (run ? ", on a timed run" : "") + (unfed ? ", his way to food put off (" + food + "/20, no meal on him)" : "") + (night ? ", longer out at night" : "") + (waiting != null ? ", his next step (" + waiting.skill() + (waiting.target().isBlank() ? "" : " " + waiting.target()) + ") put off" : ""));
        var later = Decide.Option.of("fill them when he's back", work + waitOf.applyAsDouble(ask) + bar, "the same fill at a calm moment home, the holes by his house meanwhile" + (bar > 0 ? "; " + fresh.size() + " of them his own just now, left open: his run's clean bar" : ""));
        List<Decide.Option> opts = new ArrayList<>(List.of(fix, later));
        List<BlockPos> now0 = new ArrayList<>(), rest0 = new ArrayList<>(); int doors = 0, mine = 0; for (BlockPos p : ask) { boolean d0 = doorWay.test(p); if (d0) doors++; else if (fresh.contains(p)) mine++; (d0 || fresh.contains(p) ? now0 : rest0).add(p); } Decide.Option part = null; // (what can't wait: his door's way and his own just now; the rest, his old craters out in his yard among it, waits for home)
        if (!now0.isEmpty() && !rest0.isEmpty()) { part = Decide.Option.of(doors > 0 && mine > 0 ? "his door's way and his own now, the rest when he's back" : doors > 0 ? "his door's way now, the rest when he's back" : "his own now, the rest when he's back", workOf.applyAsDouble(now0) * x + workOf.applyAsDouble(rest0) + waitOf.applyAsDouble(rest0), (doors > 0 ? doors + " in his door's way" + (mine > 0 ? ", " : "") : "") + (mine > 0 ? mine + " he opened himself just now (" + fresh.get(0).toShortString() + ")" : "") + ", " + rest0.size() + " at a calm moment home"); opts.add(part); }
        var pick = Decide.choose(g, "yard.leaving", "setting off for " + dest.toShortString() + " from his yard", true, opts);
        if (pick != fix && pick != part) { if (!hold) leftYardHold.put(g.getUUID(), Map.entry(dest.immutable(), g.tickCount + 20 * (int) Weights.w("yard.leave_hold_s", 120))); leftYardAt.put(g.getUUID(), g.tickCount + 20 * 30); return false; }
        List<BlockPos> fill = pick == fix ? ask : now0; leaveWork.put(g.getUUID(), workOf.applyAsDouble(fill));
        List<Task> dirt = dirtFromChest(g, level, dirtOn + shortOf.applyAsInt(fill), run);
        if (!dirt.isEmpty()) { inFront(g, () -> { for (Task k : dirt) g.tasks.add(k); return dirt.size(); }); leftYardAt.put(g.getUUID(), g.tickCount + 20); return true; } // (his chest's dirt in his pack first, then this look again with it on him)
        int can = fillHoles(g, level, fill, true, (int) Weights.w("yard.leave_fill_max", 48)); if (can == 0) { leftYardAt.put(g.getUUID(), g.tickCount + 20 * 30); return false; } // (nothing on him fills them: they wait)
        g.tasks.removeIf(k -> k instanceof Task.Break b0 && fill.contains(b0.pos()) || k instanceof Task.GoTo go0 && fill.contains(go0.pos())); // (the fill has those cells now: a take-up of his queued behind his walk would dig the ground back out, and a leg of his walk planned through a hole would stand in his fill, dug out to walk on: rehearsal s1-2812 15:33:40, 393, 68, -258; stage 2233)
        Task stale = g.currentTask instanceof Task.GoTo c0 && fill.contains(c0.pos()) ? g.currentTask : null;
        boolean set = inFront(g, () -> fillHoles(g, level, fill, false, (int) Weights.w("yard.leave_fill_max", 48))) > 0; // (all of it in one go: 16 a round had him off and back for the rest, his walk dropped and its route expanded again each time)
        if (stale != null) g.tasks.removeIf(k -> k == stale);
        if (set) ClaudeMod.LOGGER.info("[Claude life] setting off for {} from his yard: {} of the {} hole cell(s) by his house filled first ({}) (BaseYard.leavingYard)", dest.toShortString(), can, fill.size(), fill.get(0).toShortString());
        leftYardAt.put(g.getUUID(), g.tickCount + (set ? 20 : 20 * 30)); // (a fill set going: its own puts at the head of his queue hold the next look till it's done)
        return set;
    }
    private static final Map<UUID, Integer> calmAt = new HashMap<>();
    /**
     * At his plan's next step, home with his run's piles settled and his hands free: his yard's own priced turn (tidy), before the step.
     * The "when he's back" his fill on leaving counts on: in the rehearsals 12-16..12-18 his yard's tidy never once ran, its one look
     * every 30 s finding his queue full each time (Day to Day 12-18). Once in 30 s at most (his walk round reads his whole yard).
     */
    public static boolean calmYard(ClaudeEntity g, ServerPlayer owner, ServerLevel level) {
        if (g.house == null || level.dimension() != Level.OVERWORLD || com.claudemod.entity.life.DeathLog.next(g, PortalMap.NETHER) != null || com.claudemod.entity.life.DeathLog.next(g, PortalMap.OW) != null || building(g, level)) return false;
        if (g.tickCount - calmAt.getOrDefault(g.getUUID(), -100000) < 20 * 30 && g.tickCount >= calmAt.getOrDefault(g.getUUID(), 0)) return false; calmAt.put(g.getUUID(), g.tickCount);
        return yardOnly(g, owner, level);
    }
    private static final Map<UUID, Map.Entry<BlockPos, Integer>> leftYardHold = new HashMap<>(); private static final Map<UUID, Double> leaveWork = new HashMap<>();
    /** The seconds of work his last leaving fill was priced at (his walk, his puts, the dirt fetched; for the stages). */
    public static Double leaveWork(ClaudeEntity g) { return leaveWork.get(g.getUUID()); }
    /** His yard's fill of n cells, in seconds: at the rate it ran in the rehearsals (51 fills of 5 cells or more, 12-16..12-18: 3.5 s + 1.75 s a cell; the sprint tour and 0.5 s a put it was priced at came to ~0.67 s a cell, a third of it; rehearsal s1-fdc4 12-18, "~248 s" for 137 cells, 10 min). */
    static double fillS(int n) { return n <= 0 ? 0 : Weights.w("yard.fill_start_s", 3.5) + n * Weights.w("yard.fill_cell_s", 1.75); }
    /** Open from p up to top (air, a flower, snow): a hole open to his yard, not a void shut in under its ground. */
    static boolean openAbove(ServerLevel level, BlockPos p, int top) { for (BlockPos q = p.above(); q.getY() <= top; q = q.above()) if (!level.getBlockState(q).canBeReplaced() || !level.getFluidState(q).isEmpty()) return false; return true; }
    /** A cell of his yard's fill, put there some other way (doPlace's column up from the floor under one of its puts): the ground made good, no temporary block of his ledger's. */
    public static void markFill(ClaudeEntity g, BlockPos p) { var m = wayFilled.computeIfAbsent(g.getUUID(), u -> new HashMap<>()); if (m.size() > 256) m.clear(); m.put(p.immutable(), g.tickCount); }
    /** What queue queues (at his queue's end) put in front of it instead, his walk in hand next after them: nothing off his queue (a clear and re-add read as his queue dropped and his walk lost: rehearsal s1-5c1c 12-17). What queue returned. */
    static int inFront(ClaudeEntity g, java.util.function.IntSupplier queue) {
        Task cur = g.currentTask instanceof Task.GoTo ? g.currentTask : null; int before = g.tasks.size(), r = queue.getAsInt();
        List<Task> added = new ArrayList<>(); while (g.tasks.size() > before) added.add(0, g.tasks.pollLast());
        if (added.isEmpty()) return r;
        if (cur != null) { ClaudeLife.dropCurrent(g); g.tasks.addFirst(cur); }
        for (int i = added.size() - 1; i >= 0; i--) g.tasks.addFirst(added.get(i));
        return r;
    }
    /** The stray blocks in his house up, a dozen a round, from the bottom (what stands on them first is above). */
    static boolean takeUp(ClaudeEntity g, ServerLevel level, List<BlockPos> strays) {
        if (strays.isEmpty()) return false;
        List<BlockPos> l = new ArrayList<>(strays); l.sort(Comparator.comparingInt((BlockPos p) -> -p.getY())); int n = 0;
        for (BlockPos p : l) { if (n >= 12 || g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.BREAK, p, g.tickCount, 20 * 60) || com.claudemod.entity.life.Watchdog.off(g, new Task.Break(p))) continue; com.claudemod.entity.life.TempLedger.builtCells(g).remove(p); g.tasks.add(new Task.Break(p)); n++; } // (no part of his house now: off his builds, a design's old cell too) // (one his hands wrote off waits: the rest of the walk goes on)
        if (n == 0) return false;
        g.tasks.add(new Task.Pickup(60));
        g.noteDoing("taking the stray blocks out of my house");
        ClaudeMod.LOGGER.info("[Claude life] his house: {} block(s) in it that are no part of it ({}, {}): taken up, top down (BaseYard.takeUp)", n, l.get(0).toShortString(), level.getBlockState(l.get(0)).getBlock().getName().getString());
        return true;
    }
    /** The holes in his yard filled, bottom up, with what the ground round them is (dirt for a grass yard), from what he carries; a torch or flower in one comes out first. */
    static boolean fillHoles(ClaudeEntity g, ServerLevel level, List<BlockPos> holes) { return fillHoles(g, level, holes, false) > 0; }
    static int fillHoles(ClaudeEntity g, ServerLevel level, List<BlockPos> holes, boolean dry) { return fillHoles(g, level, holes, dry, 16); }
    /** dry: nothing queued, only how many cells he'd fill now with what's on him (his price on leaving). Else what it set going. */
    static int fillHoles(ClaudeEntity g, ServerLevel level, List<BlockPos> holes, boolean dry, int most) { return fillHoles(g, level, holes, dry, most, null); }
    /** shortOut[0]: the cells nothing on him fills now (his grass yard's face short of dirt, no block of the ground's kind), and the ones over them in their columns. */
    static int fillHoles(ClaudeEntity g, ServerLevel level, List<BlockPos> holes, boolean dry, int most, int[] shortOut) {
        if (holes.isEmpty()) return 0;
        List<BlockPos> l = new ArrayList<>(holes); BlockPos me = g.blockPosition(); Set<BlockPos> inL = new HashSet<>(l); java.util.function.Predicate<BlockPos> overHollow = p -> !inL.contains(p.below()) && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty();
        l.sort(Comparator.comparingInt((BlockPos p) -> overHollow.test(p) ? 0 : 1).thenComparingDouble((BlockPos p) -> (overHollow.test(p) ? -1 : 1) * ((double) (p.getX() - me.getX()) * (p.getX() - me.getX()) + (double) (p.getZ() - me.getZ()) * (p.getZ() - me.getZ()))).thenComparingLong(p -> BlockPos.asLong(p.getX(), 0, p.getZ())).thenComparingInt(BlockPos::getY)); // column by column, each bottom up: a cell that doesn't go in drops the ones over it with it (WorkGoal.dropStepsOn), never a block over a hole left under it (2158, 2171); a cover over a hollow first, all of it, from its far end toward him: it has no floor to go on, only a side face, the one his last put made on the far side, seen from his side (nearest first, the cell by his door went in with its neighbours still open, every face turned from him: Day to Day 12-17, stage 2213) (the last of a trench by his wall, its neighbours full, was a 1x1 over air with no face in sight from the rim: stage 2211)
        Map<Item, Integer> left = new HashMap<>(); int n = 0, none = 0; List<String> skip = new ArrayList<>(); Set<Long> capped = new HashSet<>();
        left.put(Items.DIRT, g.inventory.count(s -> s.is(Items.DIRT))); int faces = 0; for (BlockPos p : l) if (!inL.contains(p.above()) && dirtFace(g, level, p)) faces++; // (dirt kept for the faces: under them any block is ground; spent on the cells under them first, a face went short and its hole stayed open, stage 2250)
        List<BlockPos> brk = new ArrayList<>(); for (BlockPos p : l) { BlockState now = level.getBlockState(p); if (!now.isAir() && !now.canBeReplaced() && !p.equals(me.below()) && inL.contains(p.below())) brk.add(p); } // a block standing over a cell to fill comes out first, top down, then the fill bottom up (a block of his over a pit: the cell under it was filled first, its face out of sight under it, the block over air for good; rehearsal 091b9554 12-16, 389, 68, -258)
        brk.sort(Comparator.comparingInt((BlockPos p) -> -p.getY())); if (!dry) { for (BlockPos p : brk) g.tasks.add(new Task.Break(p)); if (!brk.isEmpty()) g.tasks.add(new Task.Pickup(20)); }
        for (BlockPos p : l) {
            if (n >= most) break;
            String why = p.equals(me) || p.equals(me.above()) ? "he stands there" : g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.PLACE, p, g.tickCount, 20 * 60) ? "its place failed under a minute ago" : com.claudemod.entity.life.Watchdog.off(g, new Task.Place(p, Items.DIRT)) ? "written off" : !level.getBlockState(p).canBeReplaced() && com.claudemod.entity.life.Gate.ruledSolid(g, p) != null ? "the referee keeps what stands in it" : null; // (a block in it the referee won't let out: no fill of it to count, it stays open on his list; rehearsal s1-2142 21:18:03, "34 of the 34 ... filled" with his cobblestone kept at the face)
            if (why != null) { skip.add(p.toShortString() + " (" + why + ")"); capped.add(BlockPos.asLong(p.getX(), 0, p.getZ())); continue; }
            BlockState like = Blocks.DIRT.defaultBlockState(); for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockState n0 = level.getBlockState(p.relative(d)); if (ground(n0)) { like = n0; break; } } // (as the ground beside it: dirt in a grass yard, never the stone at a pit's floor)
            boolean face = !inL.contains(p.above()) && dirtFace(g, level, p); // (his grass yard's face: dirt only, a face short of it waits for dirt; under it any block is ground)
            int dl = left.get(Items.DIRT); Item it; if (face) { faces--; it = dl > 0 ? Items.DIRT : null; } else { it = dl > faces ? Items.DIRT : fillFor(g, like, overHollow.test(p)); if (it == Items.DIRT && dl <= faces) it = null; if (it == null) for (Item f0 : FILL_UNDER) if (left.computeIfAbsent(f0, k -> g.inventory.count(s -> s.is(k))) > 0) { it = f0; break; } } long col = BlockPos.asLong(p.getX(), 0, p.getZ()); // (open under it: never sand or gravel, they fall)
            if (it == null || capped.contains(col) || left.computeIfAbsent(it, k -> g.inventory.count(s -> s.is(k))) <= 0) { none++; capped.add(col); continue; } // (a cell he can't fill now: none over it in its column either, a block on top hides the hole under it for good: 2158)
            left.merge(it, -1, Integer::sum);
            BlockState now = level.getBlockState(p); if (!now.isAir() && !now.canBeReplaced() && !brk.contains(p)) { if (inL.contains(p.below()) || p.equals(me.below())) { skip.add(p.toShortString() + " (he stands on it)"); capped.add(col); left.merge(it, 1, Integer::sum); continue; } if (!dry) { g.tasks.add(new Task.Break(p)); g.tasks.add(new Task.Pickup(20)); } }
            if (dry) { n++; continue; } // (one over a cell to fill went out first, above; never one under his feet)
            int q0 = g.tasks.size(); g.tasks.add(new Task.Place(p, it)); if (g.tasks.size() > q0) n++; else { left.merge(it, 1, Integer::sum); capped.add(col); } // (one the queue's gate turned away is no work set going)
        }
        if (shortOut != null) shortOut[0] = none;
        if (dry) return n;
        if (n == 0 && brk.isEmpty()) { if (none > 0 && g.tickCount - holeSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600) { holeSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] {} hole cell(s) in his yard: nothing on him to fill them with (dirt, or what the ground is); they wait for him to carry some (BaseYard.fillHoles)", none); } return 0; }
        g.noteDoing("filling the holes in my yard");
        ClaudeMod.LOGGER.info("[Claude life] his yard: {} hole cell(s) filled, bottom up ({}){} (BaseYard.fillHoles)", n, l.get(0).toShortString(), skip.isEmpty() ? "" : "; left for now: " + String.join(", ", skip));
        return n + brk.size();
    }
    private static final Map<UUID, Integer> holeSaid = new HashMap<>();
    private static final List<Item> FILL_UNDER = List.of(Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF, Items.DEEPSLATE); // (under his yard's face any of these is ground, the user's "cobble below the face (fine)")
    /** Ground by his mine's door (PitGuard's span round it, none of his mine's own cells): his base's ground, as his yard is (the user). */
    public static boolean byMineDoor(ClaudeEntity g, BlockPos p) { BlockPos d = com.claudemod.entity.life.PitGuard.door(g); return d != null && Math.max(Math.abs(p.getX() - d.getX()), Math.abs(p.getZ() - d.getZ())) <= 12 && Math.abs(p.getY() - d.getY()) <= 9 && !ClaudeLife.isMineCell(g, p) && !(g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(p)); }
    /**
     * A hole by his mine's door filled as his yard fills one (PitGuard.close; the user: by his mine's door is his base's ground), the
     * ground's own block at its face, never a cobble cap. Down in a small one (6 cells across at most), as a player fills a hole he's in:
     * the cells round him at his feet, a step up his own column (its block his fill too), and again, the faces last, dirt kept for them.
     * From its rim: what his hands fill from there, 2 down, bottom up (fillHoles), the hollow under it shut in, as his fill on leaving his
     * yard. None of it his ledger's to take up or a cap of PitGuard's to judge. Rehearsal s1-d195 12-18, 390, 66, -294: a cobble cap,
     * "his build", its first block over his own head before his tower up, then "a cap the rule wouldn't make" to his litter. The puts.
     */
    public static int fillByDoor(ClaudeEntity g, ServerLevel level, Collection<BlockPos> mouth, int faceY) {
        BlockPos f = BlockPos.containing(g.getX(), g.getY() + 0.2, g.getZ()); var m = wayFilled.computeIfAbsent(g.getUUID(), u -> new HashMap<>()); if (m.size() > 256) m.clear();
        boolean in = f.getY() < faceY && mouth.size() <= 6 && mouth.stream().anyMatch(c -> c.getX() == f.getX() && c.getZ() == f.getZ());
        if (!in) { List<BlockPos> cells = new ArrayList<>(); for (BlockPos c : mouth) for (BlockPos q = c.atY(faceY); faceY - q.getY() <= 2 && level.getBlockState(q).canBeReplaced() && level.getFluidState(q).isEmpty(); q = q.below()) cells.add(q.immutable());
            return cells.isEmpty() ? 0 : inFront(g, () -> fillHoles(g, level, cells, false, 64)); }
        int dirt = g.inventory.count(s -> s.is(Items.DIRT)), up = faceY - f.getY() + 1, faces = 0; for (BlockPos c : mouth) if (!(c.getX() == f.getX() && c.getZ() == f.getZ()) && dirtFace(g, level, c.atY(faceY))) faces++;
        Map<Item, Integer> left = new HashMap<>(); left.put(Items.DIRT, Math.max(0, dirt - up)); List<Task> out = new ArrayList<>(); // (his own column's steps take dirt first, out under the sky: WorkGoal.scaffoldBlock)
        for (int y = f.getY(); y <= faceY; y++) {
            for (BlockPos c : mouth) { BlockPos q = new BlockPos(c.getX(), y, c.getZ()); if (q.getX() == f.getX() && q.getZ() == f.getZ() || !level.getBlockState(q).canBeReplaced() || !level.getFluidState(q).isEmpty()) continue;
                boolean face = y == faceY && dirtFace(g, level, q); int dl = left.get(Items.DIRT); Item it = null;
                if (face) { faces--; if (dl > 0) it = Items.DIRT; } else if (dl > faces) it = Items.DIRT; else for (Item f0 : FILL_UNDER) if (left.computeIfAbsent(f0, k -> g.inventory.count(s -> s.is(k))) > 0) { it = f0; break; }
                if (it == null) continue; left.merge(it, -1, Integer::sum); out.add(new Task.Place(q.immutable(), it)); m.put(q.immutable(), g.tickCount); }
            if (y == faceY && dirt < up && dirtFace(g, level, new BlockPos(f.getX(), faceY, f.getZ()))) break; // (his own column's face short of dirt: left open for dirt, a step up out of it; never a filler at his base's face)
            out.add(new Task.Pillar(1)); m.put(new BlockPos(f.getX(), y, f.getZ()), g.tickCount); }
        inFront(g, () -> fillQueue(g, out)); return out.size();
    }
    /** His fill's puts on his queue, from his yard's fill (TempLedger reads them as the ground made good, not his build or his ledger's). */
    static int fillQueue(ClaudeEntity g, List<Task> out) { int n0 = g.tasks.size(); for (Task k : out) g.tasks.add(k); return g.tasks.size() - n0; }
    /**
     * Dirt out of his chest by his house when his yard's fill wants more than he carries (storage is inventory: rehearsal s1-904b 12-17, 57 dirt
     * in his chest 5 off, the holes by his house filled with cobblestone, a patch in his grass yard, and the creeper's craters waiting for dirt
     * on him). Priced: the walk to it and back against each cell short of dirt, a patch of the wrong block or a hole left. The fetch, or none.
     */
    static List<Task> dirtFromChest(ClaudeEntity g, ServerLevel level, int want, boolean run) {
        Fetch f = fetch(g, level, want); if (f == null) return List.of();
        int shortBy = Math.max(0, want - g.inventory.count(s -> s.is(Items.DIRT)));
        var fetch = Decide.Option.of(f.dig().isEmpty() ? "dirt from his chest" : f.chest() == null ? "dirt dug past his yard" : "dirt from his chest and dug past his yard", f.s() * (run ? Weights.w("yard.run_time_x", 2) : 1), f.detail() + ", there and back" + (run ? ", on a timed run" : ""));
        var without = Decide.Option.of("with what he carries", shortBy * Weights.w("yard.no_dirt_cell_s", 10), shortBy + " cell(s) short of dirt: left open (his grass yard's face takes dirt only)");
        if (Decide.choose(g, "yard.dirt", shortBy + " cell(s) by his house short of dirt, " + (want - shortBy) + " dirt on him", false, List.of(fetch, without)) != fetch) return List.of();
        Decide.choose(g, "yard.dirt", shortBy + " cell(s) by his house short of dirt, " + (want - shortBy) + " dirt on him", true, List.of(fetch, without));
        g.noteDoing("getting dirt for the holes by my house"); wantDirt.put(g.getUUID(), g.tickCount + 20 * 120);
        List<Task> l = new ArrayList<>(); if (f.chest() != null) { l.add(new Task.GoTo(f.chest(), 2)); l.add(new Task.Chest(f.chest(), true, Items.DIRT, f.fromChest())); }
        int k = 0; for (BlockPos p : f.dig()) { l.add(new Task.Break(p)); if (++k % 6 == 0) l.add(new Task.Pickup(40)); } if (!f.dig().isEmpty() && k % 6 != 0) l.add(new Task.Pickup(60));
        return l;
    }
    /** Where his yard's dirt comes from: his chest by his house, all its dirt up to a stack (the cells that show as he fills and the dirt his way in and out puts down come out of it too, never a second trip: rehearsal s2-ea95 12-17, 34 taken for 34 cells and two more trips), and what that lacks dug from the ground just past his yard. Null: he carries enough, or none is to be had. */
    record Fetch(BlockPos chest, int fromChest, List<BlockPos> dig, double s, String detail) {}
    static Fetch fetch(ClaudeEntity g, ServerLevel level, int want) {
        var h = g.house; int have = g.inventory.count(s -> s.is(Items.DIRT)); if (h == null || want <= have) return null;
        com.claudemod.entity.life.ChestLedger.Spot sp = null;
        for (var s : com.claudemod.entity.life.ChestLedger.where(g, level, st -> st.is(Items.DIRT))) if (h.offBox(s.pos()) <= 12 && !g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.WALK, s.pos(), g.tickCount, 20 * 120)) { sp = s; break; }
        int need = want - have, take = sp == null ? 0 : Math.min(sp.count(), 64), rest = Math.max(0, need - take);
        double s = sp == null ? 0 : 2 * Math.sqrt(sp.pos().distSqr(g.blockPosition())) / Decide.sprint() + Weights.w("tidy.per_kind_s", 1);
        List<BlockPos> dig = rest == 0 ? List.of() : dirtOutside(g, level, rest + (int) Math.ceil(rest * Weights.w("yard.dirt_spare", 0.25)));
        if (!dig.isEmpty()) s += 2 * Math.sqrt(dig.get(0).distSqr(sp != null ? sp.pos() : g.blockPosition())) / Decide.sprint() + dig.size() * Weights.w("yard.dig_dirt_s", 1.0);
        if (take == 0 && dig.isEmpty()) return null;
        return new Fetch(sp == null ? null : sp.pos(), take, dig, s, (take > 0 ? take + " dirt at " + sp.pos().toShortString() : "") + (take > 0 && !dig.isEmpty() ? " and " : "") + (dig.isEmpty() ? "" : dig.size() + " dug past his yard at " + dig.get(0).toShortString()));
    }
    /** Up to n cells of grass or dirt at the top of the ground just past his yard (13 to 16 off his house), nearest him first, each dug for its dirt: his yard's own ground never, nor any build of his. */
    static List<BlockPos> dirtOutside(ClaudeEntity g, ServerLevel level, int n) {
        var h = g.house; int[] b = h.box(); int y0 = h.design != null ? h.corner.getY() : h.origin.getY(); BlockPos me = g.blockPosition(); List<BlockPos> l = new ArrayList<>();
        Set<Long> built = new HashSet<>(); for (BlockPos k : ClaudeLife.layoutKeep(g, level, h.centre(), "house")) built.add(BlockPos.asLong(k.getX(), 0, k.getZ()));
        for (int x = b[0] - 16; x <= b[2] + 16; x++) for (int z = b[1] - 16; z <= b[3] + 16; z++) {
            int off = h.offBox(new BlockPos(x, y0, z)); if (off < 13 || off > 16 || built.contains(BlockPos.asLong(x, 0, z)) || !level.isLoaded(new BlockPos(x, y0, z))) continue;
            for (int y = y0 + 3; y >= y0 - 4; y--) { BlockPos p = new BlockPos(x, y, z); BlockState s = level.getBlockState(p); if (s.getCollisionShape(level, p).isEmpty()) continue;
                if ((s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT)) && level.getBlockState(p.above()).getFluidState().isEmpty() && !com.claudemod.entity.life.TempLedger.has(g, p) && !com.claudemod.entity.life.TempLedger.built(g, p) && !ClaudeLife.isMineCell(g, p) && !ClaudeLife.touchesMine(g, p)
                        && !(g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(p)) && !(g.farm != null && g.farm.touches(p)) && !ClaudeLife.anyNookTouches(g, p)) l.add(p.immutable());
                break; }
        }
        l.sort(Comparator.comparingDouble(p -> p.distSqr(me)));
        return l.size() > n ? new ArrayList<>(l.subList(0, n)) : l;
    }
    private static final Map<UUID, Integer> wantDirt = new HashMap<>();
    /** His yard's fill is after dirt (a fetch of it set going, or a put of it queued): dirt on the ground is no junk to him now (rehearsal s2-ea95 12-17: his bridge's dirt left lying as junk while he went to his chest for more). */
    public static boolean wantsDirt(ClaudeEntity g) { return g.tickCount < wantDirt.getOrDefault(g.getUUID(), -1) || g.tasks.stream().anyMatch(k -> k instanceof Task.Place p && p.item() == Items.DIRT); }
    /** p is at his grass yard's face (open over it, 12 round his house), the ground by it of the dirt kind (grass, dirt, snowy grass): it takes dirt, never a filler (rehearsal s2-ea95 12-17, 396, 67, -249: cobblestone at the face of his grass yard, his last dirt gone into his way's steps). */
    /** p is his grass yard's face at the yard's own level: dirtFace, and the yard's ground within 2 of it at this level open to the sky (a hole's lower cells, their dirt walls covered, take his filler: stage 2250). */
    public static boolean yardFace(ClaudeEntity g, Level level, BlockPos p) {
        if (!dirtFace(g, level, p)) return false;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { if (dx == 0 && dz == 0) continue; BlockPos q = p.offset(dx, 0, dz); if (level.getBlockState(q).is(BlockTags.DIRT) && level.canSeeSky(q.above())) return true; }
        return false;
    }
    public static boolean dirtFace(ClaudeEntity g, Level level, BlockPos p) {
        var h = g.house; boolean yard = h != null && h.offBox(p) <= 12 && !h.touches(p); // (or his base's ground by his mine's door: stage 2250)
        if (level.dimension() != Level.OVERWORLD || !(yard || byMineDoor(g, p)) || !level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) return false;
        if (level.getBlockState(p.below()).is(BlockTags.DIRT)) return true;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { if (dx == 0 && dz == 0) continue; BlockPos q = p.offset(dx, 0, dz); BlockState s = level.getBlockState(q); if ((s.is(BlockTags.DIRT) || s.is(Blocks.SNOW) && level.getBlockState(q.below()).is(BlockTags.DIRT)) && (Math.abs(dx) + Math.abs(dz) == 1 || level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty() || level.getBlockState(q.above()).is(Blocks.SNOW))) return true; } // (his yard's own ground within 2 at its level: the middle of a hole 3 wide is his yard's face too; stage 2294)
        return false;
    }
    /** A station of his standing out in his yard (a table, a furnace, a chest, his junk chest too): emptied into his house's chests if it holds anything, and taken up (his house has its own). One a round. */
    static boolean moveStation(ClaudeEntity g, ServerLevel level, List<BlockPos> stations) {
        var h = g.house; if (stations.isEmpty() || h == null) return false;
        BlockPos home = null; for (var s : HouseBlueprint.Sort.values()) { BlockPos c = h.chestFor(s); if (c != null && level.getBlockState(c).is(Blocks.CHEST)) { home = c; break; } }
        if (home == null) for (BlockPos c : h.chestCells()) if (level.getBlockState(c).is(Blocks.CHEST)) { home = c; break; }
        BlockPos at = null; boolean full = false;
        for (BlockPos p : stations) { if (g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.WALK, p, g.tickCount, 20 * 120) || g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.REACH, p, g.tickCount, 20 * 120) || com.claudemod.entity.life.Watchdog.off(g, new Task.Break(p)) || com.claudemod.entity.life.Watchdog.off(g, new Task.GoTo(p, 2))) continue;
            full = level.getBlockEntity(p) instanceof net.minecraft.world.Container box && !box.isEmpty(); if (full && home == null) continue; // (no chest of the house's in yet to put its things in)
            at = p; break; }
        if (at == null) return false;
        BlockState s = level.getBlockState(at); boolean chest = s.getBlock() instanceof net.minecraft.world.level.block.ChestBlock; String name = s.getBlock().getName().getString().toLowerCase();
        g.tasks.add(new Task.GoTo(at, 2));
        if (full) { if (chest) g.tasks.add(new Task.Chest(at, true, Items.STRUCTURE_VOID)); else g.tasks.add(new Task.FurnaceTake(at)); }
        g.myStations.remove(at); g.storageChests.remove(at); unJunk(g, at); g.tempStations.add(at.immutable()); // (his station no more: one he takes up, as his upkeep takes up a table he set in his tunnel)
        g.tasks.add(new Task.Break(at)); g.tasks.add(new Task.Pickup(60));
        if (full) { g.tasks.add(new Task.GoTo(home, 2)); g.tasks.add(new Task.Deposit(home)); }
        g.noteDoing("bringing my " + name + " in out of the yard");
        ClaudeMod.LOGGER.info("[Claude life] his {} at {} stands out in his yard{}: {}taken up, his house has its own (BaseYard.moveStation)", name, at.toShortString(), doorWalk(g, at) ? ", in the way to his door" : "", full ? "emptied into his house's chests, sorted, and " : "");
        return true;
    }
    /** Off his junk chests, that cell. */
    public static void unJunk(ClaudeEntity g, BlockPos p) {
        List<BlockPos> l = ClaudeLife.junkChests(g); if (!l.remove(p)) return;
        StringBuilder sb = new StringBuilder(); for (BlockPos q : l) sb.append(sb.length() == 0 ? "" : ";").append(q.getX()).append(' ').append(q.getY()).append(' ').append(q.getZ());
        g.prefs.put("junk_chests", sb.toString());
    }

    // ---- craters (a creeper's, by his house: filled as he'd mend his wall) ----
    private static final Map<UUID, Map<BlockPos, BlockState>> craters = new HashMap<>();
    public static Map<BlockPos, BlockState> craters(ClaudeEntity g) { return craters.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }
    public static CompoundTag save(ClaudeEntity g) { var t = new CompoundTag(); var m = craters(g); t.putLongArray("at", m.keySet().stream().mapToLong(BlockPos::asLong).toArray()); t.putIntArray("was", m.values().stream().mapToInt(Block::getId).toArray());
        Integer fp = framePlans.get(g.getUUID()); if (fp != null) t.putInt("portalFrom", fp); int[] pp = basePending.get(g.getUUID()); if (pp != null) t.putIntArray("portalPending", pp); return t; } // (his base portal's plan with his base: a restart never drops it, World 21 restarts mid-run; stage 2295)
    public static void load(ClaudeEntity g, CompoundTag t) { var m = craters(g); m.clear(); long[] a = t.getLongArray("at"); int[] w = t.getIntArray("was"); for (int i = 0; i < Math.min(a.length, w.length); i++) m.put(BlockPos.of(a[i]), Block.stateById(w[i]));
        framePlans.remove(g.getUUID()); basePending.remove(g.getUUID()); if (t.contains("portalFrom")) framePlans.put(g.getUUID(), t.getInt("portalFrom")); int[] pp = t.getIntArray("portalPending"); if (pp.length == 5) { pp[1] = -100000; basePending.put(g.getUUID(), pp); ClaudeMod.LOGGER.info("[Claude life] his portal at his base from #{}'s frame, still to build, back from his saved state (BaseYard.load)", pp[0]); } }

    /** A creeper blew up near his house: the blocks it took, as they were, on his list to fill (his house's own are its upkeep's; their TNT is their business). */
    public static void onExplode(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || !(e.getExplosion().getDirectSourceEntity() instanceof net.minecraft.world.entity.monster.Creeper) || !e.getExplosion().interactsWithBlocks()) return;
        BlockPos at = BlockPos.containing(e.getExplosion().center());
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
            if (!(p instanceof ClaudeEntity g)) continue;
            String by = g.house != null && g.house.offBox(at) <= Weights.w("base.crater_r", 32) ? g.house.offBox(at) + " off his house" : byBasePoint(g, at); if (by == null) continue; // (his house's ground, or his mine's way in, or a portal of his: the user 12-15, his portal is part of his base; rehearsal s1-5c1c's by his way down to #7 on no list)
            var m = craters(g); int n = 0;
            for (BlockPos q : e.getAffectedBlocks()) {
                BlockState s = level.getBlockState(q);
                if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || !s.isCollisionShapeFullBlock(level, q) || g.house != null && g.house.touches(q) || g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(q)) continue; // (grass tufts and flowers need no filling; a tree's wood is no hole)
                if (m.putIfAbsent(q.immutable(), s) == null) n++;
            }
            if (n > 0) ClaudeMod.LOGGER.info("[Claude life] a creeper blew a crater at {}, {}: {} block(s) to fill (BaseYard.onExplode)", at.toShortString(), by, n);
        }
    }

    /** He broke a block of his yard's ground (12 round his house, from 6 under its floor to just over it), no build's cell and no temporary block of his: on his list to fill back as it was, like a crater's (the user 12-15: what he digs there goes back; World 21's holes by his door were his walks' digs and his shafts up out of the ground). */
    public static void dug(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState was) {
        if (!yardGround(g, level, p, was)) return;
        dugAt(g).put(p.immutable(), g.tickCount); // (when: a cell he opened just now goes back before he's off, BaseYard.leavingYard)
        if (craters(g).putIfAbsent(p.immutable(), was) == null && g.tickCount - dugSaid.getOrDefault(g.getUUID(), -100000) > 20 * 30) { dugSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] he dug {} at {} in his yard (by {}): on his list to fill back (BaseYard.dug)", was.getBlock().getName().getString(), p.toShortString(), g.currentTask == null ? "-" : ClaudeEntity.originOf(g.currentTask)); }
    }
    private static final Map<UUID, Integer> dugSaid = new HashMap<>(); private static final Map<UUID, Map<BlockPos, Integer>> dugAt = new HashMap<>();
    /** The cells of his yard he dug, and when (the last 10 minutes). */
    static Map<BlockPos, Integer> dugAt(ClaudeEntity g) { var m = dugAt.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); m.values().removeIf(v -> g.tickCount - v > 20 * 600 || v > g.tickCount); return m; }
    /** p, as was, is his yard's ground: 12 round his house, from 6 under its floor to just over it, natural ground (sandstone too: rehearsal s1-5c1c's 3 cut off his list), no build's cell and no temporary block of his. */
    public static boolean yardGround(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState was) {
        var h = g.house; if (h == null || level.dimension() != Level.OVERWORLD || !(ground(was) || was.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES)) || was.hasBlockEntity() || was.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock) return false; // (a snow layer is no ground: its cell needs no filling)
        int y0 = h.design != null ? h.corner.getY() : h.origin.getY();
        return !(h.offBox(p) > 12 || p.getY() < y0 - 6 || p.getY() > y0 + 1 || h.touches(p) || com.claudemod.entity.life.TempLedger.has(g, p) || com.claudemod.entity.life.TempLedger.built(g, p) || ClaudeLife.isMineCell(g, p) || ClaudeLife.touchesMine(g, p)
                || g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(p) || g.farm != null && g.farm.touches(p) || ClaudeLife.anyNookTouches(g, p));
    }
    /** What fills a crater's cell: the block that was there if he has it, else its like from what he carries (dirt for the ground, cobble for the stone). Null: nothing of the kind on him. */
    public static Item fillFor(ClaudeEntity g, BlockState was) { return fillFor(g, was, false); }
    /** overAir: open under the cell, so nothing that falls (sand, gravel), dirt or stone in its place (rehearsal s1-f155 12-17: sand queued over his pit's hollow by his house, refused again and again, PLACE_REPEAT). */
    public static Item fillFor(ClaudeEntity g, BlockState was, boolean overAir) {
        Item own = was.getBlock().asItem();
        if (own != Items.AIR && !(overAir && falls(own)) && g.inventory.count(s -> s.is(own)) > 0) return own;
        List<Item> like = was.is(BlockTags.DIRT) || was.is(Blocks.FARMLAND) || was.is(Blocks.DIRT_PATH) ? List.of(Items.DIRT, Items.COARSE_DIRT, Items.ROOTED_DIRT)
                : was.is(BlockTags.SAND) || was.is(Blocks.SANDSTONE) || was.is(Blocks.RED_SANDSTONE) ? List.of(Items.SAND, Items.RED_SAND, Items.DIRT)
                : was.is(Blocks.GRAVEL) ? List.of(Items.GRAVEL, Items.COBBLESTONE)
                : was.is(BlockTags.BASE_STONE_OVERWORLD) || was.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) ? List.of(Items.COBBLESTONE, Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF, Items.COBBLED_DEEPSLATE, Items.DIRT) // (dirt last: a hole in his yard filled is better than one left for want of cobble)
                : List.of();
        if (overAir && like.stream().anyMatch(BaseYard::falls)) { like = new ArrayList<>(like); like.removeIf(BaseYard::falls); like.addAll(List.of(Items.DIRT, Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.STONE, Items.TUFF)); }
        for (Item i : like) if (g.inventory.count(s -> s.is(i)) > 0) return i;
        return null;
    }
    /** p was ground of the dirt kind (grass, dirt) and shows another block at the face now, open over it: the climb out of his cover set cobblestone there (rehearsal s1-2812 15:28:40, 399, 68-70, -261, cobble in his grass yard). Its own kind goes back at the face; under it, any block is ground. */
    static boolean wrongFace(ServerLevel level, BlockPos p, BlockState was) {
        if (!was.is(BlockTags.DIRT) || !level.isLoaded(p)) return false;
        BlockState now = level.getBlockState(p); if (now.canBeReplaced() || now.is(BlockTags.DIRT) || now.hasBlockEntity()) return false;
        return level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
    }
    private static boolean falls(Item i) { return i instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof net.minecraft.world.level.block.FallingBlock; }

    /** By one of his base's other points, and which (null: none): his mine's way in, or a portal of his in this world (his own, or one he has walked through), within base.point_r across: an underground portal's way down comes up over it (rehearsal s1-5c1c: #7 at -18, its shaft 3 off its column). shortcut: across only, its way down taken as near its column; a way down that comes up far off it needs its mouth on record. */
    static String byBasePoint(ClaudeEntity g, BlockPos q) {
        double r = Weights.w("base.point_r", 16), r2 = r * r;
        BlockPos in = g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.entrance != null ? g.blueprint.entrance : !g.mineSpine.isEmpty() ? g.mineSpine.get(0) : null;
        if (in != null && across2(in, q) <= r2) return "by his mine's way in at " + in.toShortString();
        for (var p : PortalMap.net(g).portals) if (PortalMap.OW.equals(p.dim) && p.at != null && !"gone".equals(p.state) && ("him".equals(p.by) || p.linkWalked) && across2(p.at, q) <= r2) return "by his portal #" + p.id + " at " + p.at.toShortString();
        return null;
    }
    private static double across2(BlockPos a, BlockPos b) { double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ(); return dx * dx + dz * dz; }
    private static final Map<UUID, Integer> passingAt = new HashMap<>();
    /**
     * Passing a crater on his list by his base's other points (his mine's way in, his portal's way down: the user 12-15, his portal is part of his
     * base): filled while it's calm, priced as his yard prices a hole cell, a cell short of its own kind (dirt) filled with stone at a patch's price;
     * his house's are his yard tidy's. Never a trip for it: only one within 16 of him, his walk on after. Rehearsal s1-5c1c 12-17: 539-543, 68-69,
     * -211..-214 by his way down to portal #7, on no list, left. Whether he set it going.
     */
    public static boolean passingCraters(ClaudeEntity g, ServerLevel level) {
        if (g.tickCount % 20 != 7 || level.dimension() != Level.OVERWORLD || craters(g).isEmpty() || g.tickCount < passingAt.getOrDefault(g.getUUID(), 0) || !g.onGround() || g.planning || g.holdingNight() || g.holdingCover() || g.commandActive) return false;
        Task cur = g.currentTask; if (cur != null && !(cur instanceof Task.GoTo)) return false; // (a walk or nothing in hand: never mid-job)
        BlockPos me = g.blockPosition(); int n = 0, shortOf = 0;
        for (var e : craters(g).entrySet()) { BlockPos p = e.getKey(); if (!level.isLoaded(p) || ClaudeLife.isCastBlock(p) || p.distSqr(me) > 16 * 16 || !level.getBlockState(p).canBeReplaced() || g.house != null && g.house.offBox(p) <= Weights.w("base.crater_r", 32)) continue; n++; if (fillFor(g, e.getValue()) == null) shortOf++; }
        if (n == 0) return false;
        passingAt.put(g.getUUID(), g.tickCount + 20 * 30);
        if (com.claudemod.entity.life.DeathLog.ticking(g, level) != null || ClaudeLife.nightJobNo(g, level, me) != null || !com.claudemod.entity.life.Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(12), x -> x.isAlive()).isEmpty()) return false; // (calm: no pile's clock running, no night job, nothing hostile about)
        boolean run = ClaudeLife.safehouseRun(g);
        var fix = Decide.Option.of("fill it now", (n * Weights.w("yard.fill_s", 1.0) + shortOf * Weights.w("yard.no_dirt_cell_s", 10)) * (run ? Weights.w("yard.run_time_x", 2) : 1), n + " cell(s)" + (shortOf > 0 ? ", " + shortOf + " with stone for want of their own kind" : "") + (run ? ", on a timed run" : ""));
        var later = Decide.Option.of("leave it", n * Weights.w("yard.hole_cell_s", 20), "a hole by his base he falls in passing");
        if (Decide.choose(g, "base.crater", "a creeper's crater by his base, " + n + " cell(s) open within 16", true, List.of(fix, later)) != fix) return false;
        List<Task> rest = new ArrayList<>(g.tasks); g.tasks.clear(); if (cur != null) ClaudeLife.dropCurrent(g);
        boolean set = fillCraters(g, level, true);
        if (cur != null) g.tasks.add(cur); g.tasks.addAll(rest);
        if (set) passingAt.put(g.getUUID(), g.tickCount + 20); // (its puts at the head of his queue hold the next look till they're done)
        return set;
    }
    private static final Map<UUID, Integer> craterSaid = new HashMap<>();
    /** The craters he can see from here (a line into one of its cells), filled bottom up from what he carries. Whether he set off. */
    static boolean fillCraters(ClaudeEntity g, ServerLevel level) { return fillCraters(g, level, false); }
    /** orStone: a cell short of its own kind (dirt in a grass crater) takes the stone he carries: away from his house, a patch over a hole. */
    static boolean fillCraters(ClaudeEntity g, ServerLevel level, boolean orStone) {
        var m = craters(g); if (m.isEmpty()) return false;
        m.entrySet().removeIf(e -> level.isLoaded(e.getKey()) && !level.getBlockState(e.getKey()).canBeReplaced() && !wrongFace(level, e.getKey(), e.getValue())); // (filled: by him, by them, by anything; a face of his grass yard showing another block stays, its own put back: rehearsal s1-2812)
        Vec3 eye = g.getEyePosition(); List<BlockPos> open = new ArrayList<>(); boolean seen = false;
        for (BlockPos p : m.keySet()) {
            if (!level.isLoaded(p) || ClaudeLife.isCastBlock(p) || p.distSqr(g.blockPosition()) > 32 * 32 || g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.PLACE, p, g.tickCount, 20 * 60)) continue;
            open.add(p); if (!seen && com.claudemod.entity.life.Perception.clear(level, eye, Vec3.atCenterOf(p))) seen = true;
        }
        if (open.isEmpty() || !seen && open.stream().noneMatch(p -> g.house != null && g.house.offBox(p) <= 12)) return false; // shortcut: the crater is on his list from the blast wherever he was; past his yard he fills it once he sees into it from where he stands (his yard's he knows from his walk round it)
        double cx = open.stream().mapToInt(BlockPos::getX).average().orElse(0), cz = open.stream().mapToInt(BlockPos::getZ).average().orElse(0);
        open.sort(Comparator.comparingInt((BlockPos p) -> p.getY()).thenComparingDouble(p -> -((p.getX() - cx) * (p.getX() - cx) + (p.getZ() - cz) * (p.getZ() - cz)))); // bottom up, each layer from its rim in: every cell set against one already solid (column by column walked him down into it onto the cells he was filling)
        Map<Item, Integer> left = new HashMap<>(); int n = 0, none = 0;
        Set<Long> capped = new HashSet<>();
        for (BlockPos p : open) {
            if (n >= 24) break;
            long col = BlockPos.asLong(p.getX(), 0, p.getZ());
            if (capped.contains(col) || level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && !open.contains(p.below())) { capped.add(col); continue; } // (open under it and none of the crater's: dug deeper since, the yard's hole finder fills it from the bottom; set now, or anything over it, it hides the hole)
            Item it = fillFor(g, m.get(p)); if (it == null && orStone) for (Item s0 : List.of(Items.COBBLESTONE, Items.COBBLED_DEEPSLATE, Items.STONE, Items.ANDESITE, Items.DIORITE, Items.GRANITE, Items.TUFF)) if (it == null && left.computeIfAbsent(s0, k -> g.inventory.count(s -> s.is(k))) > 0) it = s0;
            if (it == null || left.computeIfAbsent(it, k -> g.inventory.count(s -> s.is(k))) <= 0) { none++; capped.add(col); continue; }
            left.merge(it, -1, Integer::sum);
            if (!level.getBlockState(p).canBeReplaced()) { if (it == level.getBlockState(p).getBlock().asItem() || BaseYard.falls(it)) { capped.add(col); continue; } g.tasks.add(new Task.Break(p)); g.tasks.add(new Task.Pickup(20)); } // (the wrong block at its face: out, its own in)
            int q0 = g.tasks.size(); g.tasks.add(new Task.Place(p, it)); if (g.tasks.size() > q0) n++; else capped.add(col); // (one the queue's gate turned away is no work set going: else his round stuck on it, "going back in" with nothing queued)
        }
        if (n == 0) { if (g.tickCount - craterSaid.getOrDefault(g.getUUID(), -100000) > 20 * 600) { craterSaid.put(g.getUUID(), g.tickCount); ClaudeMod.LOGGER.info("[Claude life] a crater by his {} ({} cell(s) open): nothing on him to fill it with (dirt, cobble or what was there); it waits for him to carry some (BaseYard.fillCraters)", orStone ? "base" : "house", none); } return false; }
        g.noteDoing("filling the creeper hole by my " + (orStone ? "base" : "house")); // (orStone: the passing fill, away from his house)
        ClaudeMod.LOGGER.info("[Claude life] the crater by his {}: {} block(s) going back in, bottom up{} (BaseYard.fillCraters)", orStone ? "base" : "house", n, none > 0 ? ", " + none + " more with nothing of the kind on him" : "");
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
            if (g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.WALK, p, g.tickCount, 20 * 120) || g.attempts.skipped(com.claudemod.entity.life.Attempts.Kind.REACH, p, g.tickCount, 20 * 120)) continue; // (a walk to it that just failed, its cause still holding: not decided again every round, live 00:07-00:17 12-13 sealed in at 255,65,-192)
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
