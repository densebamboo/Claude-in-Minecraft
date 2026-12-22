package com.claudemod.director;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * "undo what you just did" (request bench 25; the user, 12-11: any request, done accurately): the blocks he set and dug on
 * their last order, back as they were. One record a job, fed by the place and break events themselves while an order of
 * theirs runs (commandActive), under their words: each cell with what it held before he first touched it. The undo step
 * turns the latest job into his own primitives, newest cell first: dig_at what stands where nothing stood, place_at what he
 * dug out where he still holds that block, the bucket on what he poured or took up (Primitives' pours and scoops, which fire
 * no block event, note themselves). What he can't put back as it was is said in the step's result with the reason,
 * never passed over. Blocks only: what he handed over, crafted or moved between chests is not his to take back, and the
 * result says so when the job set and dug nothing. A second undo takes the job before it.
 * Saved with his memory of their orders (ClaudeLife.saveStanding): an undo after a restart still finds the job.
 * shortcut: two orders in a row with the same words are one job; count the orders in ClaudeLife.command when that matters.
 * Every decision logs "[Claude undo] ... (Undo.method)".
 */
public final class Undo {
    private Undo() {}

    static final class Job { final String goal; final LinkedHashMap<BlockPos, BlockState> was = new LinkedHashMap<>(); Job(String goal) { this.goal = goal; } }
    static final class S { final ArrayDeque<Job> jobs = new ArrayDeque<>(); String undoing = ""; final Set<BlockPos> cells = new HashSet<>(); }
    private static final Map<UUID, S> ALL = new HashMap<>();
    private static S s(ClaudeEntity g) { return ALL.computeIfAbsent(g.getUUID(), k -> new S()); }
    /** Tests: a fresh scene. */
    public static void reset(ClaudeEntity g) { ALL.remove(g.getUUID()); }
    /** Cells and their states to disk and back, in their order (each state once, the cells pointing at it). */
    public static net.minecraft.nbt.CompoundTag cells(Map<BlockPos, BlockState> m) {
        var t = new net.minecraft.nbt.CompoundTag(); var pal = new java.util.ArrayList<>(new java.util.LinkedHashSet<>(m.values())); var states = new net.minecraft.nbt.ListTag(); for (BlockState b : pal) states.add(net.minecraft.nbt.NbtUtils.writeBlockState(b));
        t.put("states", states); t.putLongArray("at", m.keySet().stream().mapToLong(BlockPos::asLong).toArray()); t.putIntArray("is", m.values().stream().mapToInt(pal::indexOf).toArray()); return t;
    }
    public static LinkedHashMap<BlockPos, BlockState> cells(net.minecraft.nbt.CompoundTag t) {
        var m = new LinkedHashMap<BlockPos, BlockState>(); var states = t.getList("states", 10); long[] at = t.getLongArray("at"); int[] is = t.getIntArray("is");
        for (int i = 0; i < Math.min(at.length, is.length); i++) if (is[i] >= 0 && is[i] < states.size()) m.put(BlockPos.of(at[i]), net.minecraft.nbt.NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), states.getCompound(is[i])));
        return m;
    }
    public static net.minecraft.nbt.ListTag save(ClaudeEntity g) {
        var l = new net.minecraft.nbt.ListTag(); S s = ALL.get(g.getUUID()); if (s != null) for (Job j : s.jobs) { var t = cells(j.was); t.putString("goal", j.goal); l.add(t); }
        return l;
    }
    public static void load(ClaudeEntity g, net.minecraft.nbt.ListTag l) {
        if (l.isEmpty()) return; S s = new S();
        for (int i = 0; i < l.size(); i++) { Job j = new Job(l.getCompound(i).getString("goal")); j.was.putAll(cells(l.getCompound(i))); s.jobs.addLast(j); }
        ALL.put(g.getUUID(), s);
    }

    /** A cell he changed (the place and break events): what it held before, the first time on this job. */
    public static void note(ClaudeEntity g, BlockPos pos, BlockState before) {
        com.claudemod.mind.Broken.changed(g, pos, before);
        if (!g.commandActive || g.playerGoal == null || g.playerGoal.isBlank()) return; // (his own work is no job of theirs)
        S s = s(g); if (g.playerGoal.equals(s.undoing)) return; // (the undo's own digs and places)
        s.undoing = ""; s.cells.clear();
        Job j = s.jobs.peekLast(); if (j == null || !j.goal.equals(g.playerGoal)) { j = new Job(g.playerGoal); s.jobs.addLast(j); if (s.jobs.size() > 4) s.jobs.pollFirst(); }
        j.was.putIfAbsent(pos.immutable(), before);
    }

    /** Blocks he set into the world on this order that stand now, his walk's own temporary ones aside (ClaudeLife.reportBack: a thing built is not owed by hand). */
    public static int setOn(ClaudeEntity g, String goal) {
        S s = ALL.get(g.getUUID()); Job j = s == null ? null : s.jobs.peekLast(); if (j == null || !j.goal.equals(goal)) return 0;
        int n = 0; for (var e : j.was.entrySet()) { BlockState now = g.level().getBlockState(e.getKey()); if (!now.isAir() && !now.canBeReplaced() && now.getBlock() != e.getValue().getBlock() && !com.claudemod.entity.life.TempLedger.has(g, e.getKey())) n++; }
        return n;
    }

    /** A block he set on one of their last two orders, still standing there (WatchBuild.siteCheck: in the way of their corrected build, it is his to take out, never "a hill"). */
    public static boolean oursLately(ClaudeEntity g, BlockPos p) {
        S s = ALL.get(g.getUUID()); if (s == null) return false; int k = 0;
        for (var it = s.jobs.descendingIterator(); it.hasNext() && k < 2; k++) { Job j = it.next(); BlockState was = j.was.get(p); if (was != null && g.level().getBlockState(p).getBlock() != was.getBlock() && !g.level().getBlockState(p).isAir()) return true; }
        return false;
    }

    /** A cell of the job he is undoing: his own work, a spot he knows (Primitives.knownHow). */
    static boolean mine(ClaudeEntity g, BlockPos p) { S s = ALL.get(g.getUUID()); return s != null && s.cells.contains(p); }

    /** The undo step: the latest job's cells back as they were, as dig_at / place_at steps in front of his queue. */
    public static String run(ClaudeEntity g) {
        ServerLevel level = (ServerLevel) g.level(); S s = s(g); Job j = s.jobs.pollLast();
        if (j == null) { ClaudeMod.LOGGER.info("[Claude undo] nothing on record: no block set or dug on an order of theirs (Undo.run)");
            return "failed: nothing on my book to undo: I set or dug no block on a job of theirs since I started up (what I handed over, crafted or moved between chests I can't take back)"; }
        s.undoing = g.playerGoal == null ? "" : g.playerGoal; s.cells.clear();
        List<Skills.Step> steps = new ArrayList<>(); Map<String, List<String>> cant = new LinkedHashMap<>(); Map<Item, Integer> used = new HashMap<>(); Set<Item> fetch = new HashSet<>(); int up = 0, back = 0;
        List<BlockPos> cells = new ArrayList<>(j.was.keySet()); Collections.reverse(cells);
        for (BlockPos p : cells) { BlockState was = j.was.get(p), now = level.getBlockState(p);
            String xyz = p.getX() + " " + p.getY() + " " + p.getZ();
            BlockState liquid = now.getBlock() instanceof LiquidBlock ? now : was.getBlock() instanceof LiquidBlock ? was : null;
            if (liquid != null && now.getFluidState().isSource() != was.getFluidState().isSource()) { // a pour or a scoop of the job's: the bucket takes it back
                boolean lava = liquid.getFluidState().is(FluidTags.LAVA), scoop = now.getFluidState().isSource(); String fl = lava ? "lava" : "water";
                Item full = lava ? Items.LAVA_BUCKET : Items.WATER_BUCKET, need = scoop ? Items.BUCKET : full, gain = scoop ? full : Items.BUCKET;
                if (g.inventory.count(x -> x.is(need)) <= used.getOrDefault(need, 0)) { cant.computeIfAbsent(fl + (scoop ? " (no empty bucket on me to take it up)" : " (no " + fl + " bucket on me to pour it back)"), k -> new ArrayList<>()).add(p.toShortString()); continue; }
                used.merge(need, 1, Integer::sum); used.merge(gain, -1, Integer::sum); s.cells.add(p);
                if (scoop) { steps.add(new Skills.Step("scoop_at", xyz, 1, "exact")); up++; } else { steps.add(new Skills.Step("place_at", xyz + " " + fl, 1, "exact")); back++; }
                continue; }
            if (now.getBlock() == was.getBlock()) continue; // (as it was: a step of his put down and taken up again on the job)
            s.cells.add(p);
            if (!now.isAir() && !now.canBeReplaced()) { steps.add(new Skills.Step("dig_at", xyz, 1, "exact")); up++; used.merge(now.getBlock().asItem(), -1, Integer::sum); } // (the block he set comes back to his pack as he takes it up: it may be the very one a cell further on wants back)
            if (was.isAir() || was.canBeReplaced()) continue; // (nothing stood there, or grass and water he built over: the open cell is as near as a player gets)
            Item it = was.getBlock().asItem(); int have = g.inventory.count(x -> x.is(it)), lying = 0;
            if (it != Items.AIR) for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(p).inflate(8), x -> x.isAlive() && x.getItem().is(it))) lying += e.getItem().getCount(); // (its drop still on the ground by the hole: picked up first, as a player would; an undo asked the moment the dig ended found "none on me", stage 2081)
            if (it == Items.AIR || have + lying <= used.getOrDefault(it, 0)) { cant.computeIfAbsent(Primitives.name(was) + (it == Items.AIR ? " (no block of it to hold)" : " (none of it on me or lying by it)"), k -> new ArrayList<>()).add(p.toShortString()); continue; }
            if (have <= used.getOrDefault(it, 0) && fetch.add(it)) steps.add(0, new Skills.Step("pick_up", BuiltInRegistries.ITEM.getKey(it).getPath(), 1, "near_you"));
            used.merge(it, 1, Integer::sum);
            steps.add(new Skills.Step("place_at", xyz + " " + BuiltInRegistries.ITEM.getKey(it).getPath(), 1, "exact")); back++;
        }
        for (int k = steps.size() - 1; k >= 0; k--) g.skillQueue.addFirst(steps.get(k));
        ClaudeMod.LOGGER.info("[Claude undo] \"{}\": {} cell(s) on its record, {} to take up, {} to put back, can't put back {}; steps {} (Undo.run)", j.goal, j.was.size(), up, back, cant, steps.stream().map(x -> x.skill() + " " + x.target()).toList());
        List<String> cants = new ArrayList<>(); // (by kind: one cell with its spot, more as a count; a strip mine's undo is no 300-cell line)
        for (var e : cant.entrySet()) { int cut = e.getKey().indexOf(" ("); cants.add(e.getValue().size() == 1 ? e.getKey().substring(0, cut) + " at " + e.getValue().get(0) + e.getKey().substring(cut) : e.getValue().size() + " " + e.getKey()); }
        String no = cants.isEmpty() ? "" : "; I can't put back as it was: " + String.join(", ", cants);
        if (steps.isEmpty()) return (cant.isEmpty() ? "nothing left to undo of \"" + j.goal + "\": every block I set or dug on it is as it was" : "failed: nothing I can undo of \"" + j.goal + "\"" + no);
        return "undoing \"" + j.goal + "\": " + up + " I set or poured to take up, " + back + " I dug out or took up to put back" + no;
    }
}
