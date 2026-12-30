package com.claudemod.director;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * A pipe, cable or shaft followed from one spot to all its ends, as a player does who walks along it: what's at each end, what's in it and
 * where that stops. (12-30: six burners stood dry, he looked 120 times round them and their pipes, and never at the tank they drink from.)
 * How it joins is read off its block state, the same for every mod; only what he sees or has seen, and the insides only of what he sees now.
 */
public final class Line {
    private Line() {}

    private static final int MOST = 512, THINGS = 24, LONG = 300; // (a big factory's pipes; as much as an answer can carry)

    /** Whether it joins what's on that side, by its own state: 1 it does, -1 it doesn't, 0 it doesn't say (a tank, a pump, a machine). */
    // shortcut: pipes that keep it out of their state join nothing here; the one named and its like side by side do. Take it up when he meets a mod whose cables don't follow
    private static int joins(BlockState s, Direction d) {
        for (Property<?> p : s.getProperties()) {
            if (p.getName().equals(d.getName())) return List.of("false", "none").contains(value(s, p)) ? -1 : 1;
            if (p.getName().equals("axis")) return value(s, p).equals(d.getAxis().getName()) ? 1 : -1;
        }
        return 0;
    }
    private static <T extends Comparable<T>> String value(BlockState s, Property<T> p) { return p.getName(s.getValue(p)); }
    private static boolean says(BlockState s) { for (Direction d : Direction.values()) if (joins(s, d) != 0) return true; return false; }
    private static boolean faces(BlockState s, Direction d) { for (Property<?> p : s.getProperties()) if (s.getValue(p) instanceof Direction to) return to.getAxis() == d.getAxis(); return false; }

    /** What stands there as he sees it (then it's put into now) or last saw it; null: he never did. */
    private static BlockState known(ClaudeEntity g, ServerLevel level, BlockPos p, Set<BlockPos> now) {
        if (now.contains(p) || FarSight.there(level, p) && Perception.sees(level, g.getEyePosition(), p)) { now.add(p); return level.getBlockState(p); }
        return com.claudemod.body.Body.of(g).seen.kept(level, p, p)[0];
    }

    private record Step(BlockPos at, Direction came) {}

    public static String of(ClaudeEntity g, ServerLevel level, BlockPos start) {
        long from = System.nanoTime(); Set<BlockPos> sees = new HashSet<>(); BlockState first = known(g, level, start, sees);
        if (first == null) return "You haven't seen " + Primitives.xyz(start) + ": something is in the way, or it's too far.";
        if (first.isAir()) return Primitives.xyz(start) + ": nothing there to follow, open air.";
        Map<BlockPos, BlockState> line = new LinkedHashMap<>(); List<BlockPos> open = new ArrayList<>(), dark = new ArrayList<>(); Deque<Step> next = new ArrayDeque<>(); line.put(start, first); next.add(new Step(start, null)); boolean more = false;
        while (!next.isEmpty()) {
            Step at = next.poll(); BlockState s = line.get(at.at); boolean alike = at.came == null || s.is(first.getBlock());
            for (Direction d : Direction.values()) {
                int out = joins(s, d); BlockPos q = at.at.relative(d); if (out < 0 || line.containsKey(q) || out == 0 && !alike && d != at.came) continue; // (into a pump or a valve and out at its other side; a machine is an end)
                BlockState t = known(g, level, q, sees); if (t == null) { if (out > 0 && !dark.contains(q)) dark.add(q); continue; }
                if (t.canBeReplaced()) { if (out > 0 && !open.contains(q)) open.add(q); continue; }
                int in = joins(t, d.getOpposite()); BlockState past; boolean same = s.is(first.getBlock()) && t.is(first.getBlock());
                if (out == 0 && in <= 0 && !(in == 0 && t.hasBlockEntity() && (same || !t.is(s.getBlock()) && (faces(s, d) || (past = known(g, level, q.relative(d), sees)) != null && joins(past, d.getOpposite()) > 0)))) continue;
                if (line.size() >= MOST) { more = true; continue; }
                line.put(q, t); if (in >= 0) next.add(new Step(q, d));
            }
        }
        Map<String, List<BlockPos>> inside = new LinkedHashMap<>(), things = new LinkedHashMap<>(); Map<String, String> tells = new LinkedHashMap<>(); List<BlockPos> unseen = new ArrayList<>(); TreeSet<String> kinds = new TreeSet<>(); int pipes = 0;
        for (var e : line.entrySet()) {
            BlockPos p = e.getKey(); BlockState s = e.getValue(); boolean now = sees.contains(p), pipe = says(s); if (!now) unseen.add(p);
            if (pipe) { pipes++; kinds.add(Knowledge.id(s.getBlock())); if (now) { String in = Shown.inside(level, p); inside.computeIfAbsent(in.isEmpty() ? "nothing to be seen in them" : in, k -> new ArrayList<>()).add(p); } continue; }
            String is = s.toString().replaceFirst("^Block\\{(.*?)}", "$1"), holds = now ? Shown.holds(level, p) : "", key = holds.contains(" mB") ? Knowledge.id(s.getBlock()) + "|" + holds : is + "|" + holds + "|" + now + "|" + (now ? Shown.inside(level, p) : ""); // (a tank of 20 blocks is one thing, told by the first of them)
            things.computeIfAbsent(key, k -> new ArrayList<>()).add(p); if (tells.size() < THINGS && !tells.containsKey(key)) { String says = now ? Shown.of(g, level, p) : " As you last saw it."; tells.put(key, is + "%s" + (says.length() > LONG ? says.substring(0, LONG) + "..." : says)); }
        }
        StringBuilder b = new StringBuilder("The line at " + Primitives.xyz(start) + ", " + line.size() + " blocks" + (more ? " and more than you can follow in one look" : "") + ", nearest to it first.");
        if (pipes > 0) b.append(" ").append(pipes).append(" of ").append(String.join(", ", kinds)).append(inside.isEmpty() ? "." : ": " + String.join("; ", inside.entrySet().stream().map(e -> e.getKey() + " (" + e.getValue().size() + ", from " + Primitives.xyz(e.getValue().get(0)) + ")").toList()) + ".");
        tells.forEach((k, v) -> b.append("\n- ").append(v.replaceFirst("%s", " at " + some(things.get(k)))));
        if (things.size() > tells.size()) b.append("\n- ").append(things.size() - tells.size()).append(" more things on it: name a spot farther along.");
        if (!open.isEmpty()) b.append("\nIt ends open, on nothing, at ").append(some(open)).append(".");
        if (!dark.isEmpty()) b.append("\nIt goes on where you haven't seen yet, at ").append(some(dark)).append(".");
        if (!unseen.isEmpty()) b.append("\nOut of your sight from here, so you can't tell what's in them now: ").append(some(unseen)).append(".");
        ClaudeMod.LOGGER.info("[Claude look] line at {}: {} blocks, {} things, {} open, {} unseen before, {} out of sight, {} ms (Line.of)", Primitives.xyz(start), line.size(), things.size(), open.size(), dark.size(), unseen.size(), (System.nanoTime() - from) / 1_000_000);
        return b.toString();
    }
    /** "1 2 3, 4 5 6 and 7 more" */
    private static String some(List<BlockPos> at) { return String.join(", ", at.stream().limit(6).map(Primitives::xyz).toList()) + (at.size() > 6 ? " and " + (at.size() - 6) + " more" : ""); }
}
