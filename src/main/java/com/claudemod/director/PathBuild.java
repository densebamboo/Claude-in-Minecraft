package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "make a path from my house to the mine": a path between two places he knows, the player's way (request bench 56 by chat 12-13: he
 * asked "want that?", then "which door is your house?", and built nothing): the ends read from their words (their house's door, his
 * mine's top, his farm, his house, where they stand), a walkable line over the ground between them (a step up or down at most, under
 * nothing built), laid as a dirt path with a shovel, else gravel or cobble from his pack.
 */
final class PathBuild {
    private PathBuild() {}
    static final Pattern PATH = Pattern.compile("\\b(path|road|walkway|trail)\\b.*?\\bfrom\\s+(.+?)\\s+to\\s+(.+)$");

    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        String w = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT).replace('_', ' ').trim();
        Matcher m = PATH.matcher(w); if (!m.find()) return null;
        BlockPos a = end(g, level, player, m.group(2)), b = end(g, level, player, m.group(3));
        if (a == null || b == null) return Hands.refuse("design_build", "design_build " + st.target(), "I don't know where " + (a == null ? m.group(2) : m.group(3)) + " is: point at it, or stand there and say \"here\"");
        List<BlockPos> route = route(level, a, b);
        if (route == null) return "failed: no walkable way over the ground from " + a.toShortString() + " to " + b.toShortString() + " for a path (a wall or a drop between them)";
        var sh = g.inventory.find(s -> s.getItem() instanceof ShovelItem); Item shovel = sh.isEmpty() ? null : sh.getItem();
        Item fill = g.inventory.count(x -> x.is(Items.GRAVEL)) > 0 ? Items.GRAVEL : g.inventory.count(x -> x.is(Items.COBBLESTONE)) > 0 ? Items.COBBLESTONE : null;
        int laid = 0, left = fill == null ? 0 : g.inventory.count(x -> x.is(fill)), skipped = 0;
        for (BlockPos q : route) { var s = level.getBlockState(q);
            if (s.is(Blocks.DIRT_PATH) || s.is(Blocks.GRAVEL) || s.is(Blocks.COBBLESTONE)) continue;
            if (shovel != null && (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM)) && level.getBlockState(q.above()).isAir()) { g.tasks.add(new Task.Use(q, null, shovel, 1, false)); laid++; continue; }
            if (fill != null && left > 0) { g.tasks.add(new Task.Break(q)); g.tasks.add(new Task.Place(q, fill)); left--; laid++; continue; }
            skipped++; }
        if (laid == 0 && skipped > 0) return "failed: nothing to lay a path with: a shovel (for a dirt path) or gravel or cobble";
        g.tasks.add(new Task.Pickup(40));
        ClaudeMod.LOGGER.info("[Claude path] \"{}\": {} cell(s) from {} to {}, {} to lay ({}), {} left for want of blocks (PathBuild)", st.target(), route.size(), a.toShortString(), b.toShortString(), laid, shovel != null ? "a dirt path with the shovel" : fill, skipped);
        return "a path of " + route.size() + " block(s) from " + a.toShortString() + " to " + b.toShortString() + (shovel != null ? ", a dirt path" : ", of " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(fill).getPath()) + ": laying it now" + (skipped > 0 ? " (" + skipped + " short of blocks)" : "");
    }

    /** One end of the path, as ground under it: their house's door (their base, else the door nearest them), his house, his mine's top, his farm, where they stand. */
    static BlockPos end(ClaudeEntity g, ServerLevel level, ServerPlayer player, String what) {
        what = what.replaceAll("[.!?]", "").trim();
        if (what.matches("(?s).*\\b(here|me|where i am|where i'?m standing)\\b.*") && player != null) return ground(level, player.blockPosition());
        if (what.matches("(?s).*\\b(mine|stairs)\\b.*")) { BlockPos e = g.blueprint != null && !g.blueprint.isEmpty() ? g.blueprint.entrance : g.stairStart; return e == null ? null : ground(level, e); }
        if (what.matches("(?s).*\\bfarm\\b.*") && g.farm != null) return ground(level, g.farm.centre());
        if (what.matches("(?s).*\\b(your|his) (house|home|base)\\b.*") && g.house != null) return ground(level, g.house.centre());
        if (what.matches("(?s).*\\b(house|home|base|door)\\b.*")) {
            BlockPos near = player != null ? player.blockPosition() : g.blockPosition();
            var tb = player != null ? com.claudemod.entity.life.BaseChoice.theirs(g, level, player) : null; if (tb != null && tb.centre() != null) near = tb.centre();
            BlockPos door = null; for (BlockPos q : BlockPos.betweenClosed(near.offset(-12, -3, -12), near.offset(12, 3, 12))) { var s = level.getBlockState(q); if (s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER && (door == null || q.distSqr(near) < door.distSqr(near))) door = q.immutable(); }
            if (door != null) { Direction out = level.getBlockState(door).getValue(DoorBlock.FACING); BlockPos o = door.relative(out); if (!level.getBlockState(o).isAir()) o = door.relative(out.getOpposite()); return ground(level, o); }
            return tb != null && tb.centre() != null ? ground(level, tb.centre()) : null;
        }
        return null;
    }

    private static BlockPos ground(ServerLevel level, BlockPos p) { BlockPos q = p; for (int k = 0; k < 6 && level.getBlockState(q).getCollisionShape(level, q).isEmpty(); k++) q = q.below(); return q.immutable(); }

    /** A walkable line of ground cells from a to within 1 of b: 4-way steps, at most 1 up or down, the 2 cells over each open. Null: none within the box round them. */
    static List<BlockPos> route(ServerLevel level, BlockPos a, BlockPos b) {
        int x0 = Math.min(a.getX(), b.getX()) - 8, x1 = Math.max(a.getX(), b.getX()) + 8, z0 = Math.min(a.getZ(), b.getZ()) - 8, z1 = Math.max(a.getZ(), b.getZ()) + 8;
        Map<BlockPos, BlockPos> from = new HashMap<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(a); from.put(a, a); BlockPos hit = null;
        while (!q.isEmpty() && from.size() < 20000) { BlockPos p = q.poll();
            if (Math.abs(p.getX() - b.getX()) <= 1 && Math.abs(p.getZ() - b.getZ()) <= 1 && Math.abs(p.getY() - b.getY()) <= 1) { hit = p; break; }
            for (Direction d : Direction.Plane.HORIZONTAL) { int nx = p.getX() + d.getStepX(), nz = p.getZ() + d.getStepZ(); if (nx < x0 || nx > x1 || nz < z0 || nz > z1) continue;
                BlockPos n = new BlockPos(nx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1, nz);
                if (Math.abs(n.getY() - p.getY()) > 1 || from.containsKey(n) || level.getBlockState(n).getCollisionShape(level, n).isEmpty() || !level.getFluidState(n).isEmpty()) continue;
                if (!level.getBlockState(n.above()).getCollisionShape(level, n.above()).isEmpty() || !level.getBlockState(n.above(2)).getCollisionShape(level, n.above(2)).isEmpty()) continue;
                from.put(n, p); q.add(n); } }
        if (hit == null) return null;
        List<BlockPos> out = new ArrayList<>(); for (BlockPos p = hit; !p.equals(a); p = from.get(p)) out.add(p); out.add(a); Collections.reverse(out); return out;
    }
}
