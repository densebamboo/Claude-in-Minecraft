package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The fussy jobs a player asks of an assistant where they stand (request bench 12-13, batch 2 by chat: "fill this hole back in with
 * dirt" was "which hole?" and then a walk for food; "make a 3-wide stone brick staircase down 4 blocks here" was "on it ... (no
 * stone on me)" with 48 stone brick stairs on him and a design that failed; "build a bridge over this river" was "i can't see a
 * river from here yet so i'll go find it" with a 5-wide river beside him; "plant some trees around my house" was "on it" and none
 * planted, his groves knowing only his own base): each its own builder, the place read off them.
 */
final class GroundBuild {
    private GroundBuild() {}
    static final Pattern FILL = Pattern.compile("\\bfill\\b.*\\b(hole|holes|pit|gap|crater|trench|ditch|it)\\b");
    static final Pattern STAIR = Pattern.compile("\\b(stair|stairs|staircase|steps)\\b.*\\bdown\\b");
    static final Pattern BRIDGE = Pattern.compile("\\bbridge\\b");
    static final Pattern WIDE = Pattern.compile("\\b(\\d+)\\s*[- ]?(?:blocks?\\s+)?wide\\b"), DOWN = Pattern.compile("\\bdown\\s+(\\d+)\\b"), TO_Y = Pattern.compile("\\bdown\\s+to\\s+y\\s*=?\\s*(-?\\d+)\\b");

    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        String w = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (FILL.matcher(w).find()) return fill(g, player, level, w, st);
        if (STAIR.matcher(w).find()) return stairs(g, player, level, w, st);
        if (BRIDGE.matcher(w).find() && w.matches("(?s).*\\b(river|water|stream|lake|creek|over|across)\\b.*")) return bridge(g, player, level, w, st);
        return null;
    }

    /** Which way they mean: the way they face (their order), else his. */
    private static Direction facing(ClaudeEntity g, ServerPlayer player, Skills.Step st) { return player != null && !"near_you".equals(st.where()) ? player.getDirection() : g.getDirection(); }
    private static BlockPos at(ClaudeEntity g, ServerPlayer player, Skills.Step st) { return player != null && !"near_you".equals(st.where()) ? player.blockPosition() : g.blockPosition(); }
    private static Item block(ClaudeEntity g, String w, Item dflt) {
        for (String[] k : new String[][] {{"cobble", "cobblestone"}, {"stone brick", "stone_bricks"}, {"dirt", "dirt"}, {"sand", "sand"}, {"gravel", "gravel"}, {"stone", "stone"}, {"plank", "oak_planks"}, {"deepslate", "cobbled_deepslate"}})
            if (w.contains(k[0])) { Item it = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(k[1])); if (it != Items.AIR) return it; }
        return dflt;
    }

    // ---- fill: the hole they look at (else the one by them), its air below the ground line filled bottom-up ----
    static String fill(ClaudeEntity g, ServerPlayer player, ServerLevel level, String w, Skills.Step st) {
        Item mat = block(g, w, g.inventory.count(x -> x.is(Items.DIRT)) > 0 ? Items.DIRT : Items.COBBLESTONE);
        BlockPos seed = null;
        if (player != null) { BlockPos lk = com.claudemod.entity.life.WatchBuild.lookedAt(g, player); if (lk != null) seed = level.getBlockState(lk).getCollisionShape(level, lk).isEmpty() ? lk : lk.above(); }
        BlockPos near = at(g, player, st);
        int rim = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near.getX(), near.getZ()) - 1; // the ground line where they stand
        if (seed == null || seed.getY() > rim) { BlockPos best = null; for (BlockPos q : BlockPos.betweenClosed(near.offset(-6, -4, -6), near.offset(6, 0, 6))) if (q.getY() <= rim && level.getBlockState(q).isAir() && (best == null || q.distSqr(near) < best.distSqr(near))) best = q.immutable(); seed = best; }
        if (seed == null || seed.getY() > rim) return "failed: no hole by them below the ground line to fill (point at it)";
        Set<BlockPos> cells = new HashSet<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(seed.immutable()); cells.add(seed.immutable());
        while (!q.isEmpty() && cells.size() < 400) { BlockPos p = q.poll(); for (Direction d : Direction.values()) { BlockPos n = p.relative(d); if (cells.contains(n) || n.getY() > rim || Math.abs(n.getX() - seed.getX()) > 8 || Math.abs(n.getZ() - seed.getZ()) > 8 || seed.getY() - n.getY() > 8) continue; if (!level.getBlockState(n).canBeReplaced() || !level.getFluidState(n).isEmpty() && !level.getFluidState(n).isSource()) continue; cells.add(n.immutable()); q.add(n.immutable()); } }
        List<BlockPos> order = new ArrayList<>(cells); order.sort(Comparator.comparingInt(BlockPos::getY));
        int have = g.inventory.count(x -> x.is(mat)), n = 0; for (BlockPos p : order) { if (n >= have) break; g.tasks.add(new Task.Place(p, mat)); n++; }
        ClaudeMod.LOGGER.info("[Claude ground] fill: the hole at {} ({} cell(s) below the ground line at y {}), {} {} on him: {} to place (GroundBuild.fill)", seed.toShortString(), cells.size(), rim, have, id(mat), n);
        if (n == 0) return "failed: the hole takes " + cells.size() + " blocks and I have no " + id(mat).replace('_', ' ');
        return "filling the hole at " + seed.toShortString() + ": " + n + " of its " + cells.size() + " cell(s) with " + id(mat).replace('_', ' ') + (n < cells.size() ? " (short " + (cells.size() - n) + ")" : "");
    }

    // ---- stairs: W wide, N down along their facing, stair blocks facing back up ----
    static String stairs(ClaudeEntity g, ServerPlayer player, ServerLevel level, String w, Skills.Step st) {
        Matcher wm = WIDE.matcher(w); int width = wm.find() ? Math.max(1, Math.min(5, Integer.parseInt(wm.group(1)))) : 1;
        BlockPos base = at(g, player, st); Direction dir = facing(g, player, st), across = dir.getClockWise();
        int feet = base.getY(); Matcher dm = DOWN.matcher(w), ym = TO_Y.matcher(w);
        int n = ym.find() ? feet - Integer.parseInt(ym.group(1)) : dm.find() ? Integer.parseInt(dm.group(1)) : 0;
        if (n < 1) return "failed: how far down? (\"down 10\", or \"down to y 12\")";
        if (n > 64) return "failed: " + n + " steps is past what I'd dig in one go (64 at most): a shorter one, or down to a level?";
        Item stair = w.contains("stone brick") ? Items.STONE_BRICK_STAIRS : w.contains("cobble") ? Items.COBBLESTONE_STAIRS : w.contains("deepslate") ? Items.COBBLED_DEEPSLATE_STAIRS : w.contains("stone") ? Items.STONE_STAIRS : null;
        if (stair == null) { var on = g.inventory.find(x -> x.is(ItemTags.STAIRS)); stair = on.isEmpty() ? Items.COBBLESTONE_STAIRS : on.getItem(); }
        Item st0 = stair; int have = g.inventory.count(x -> x.is(st0)), need = width * n;
        if (have < need) return "failed: a " + width + " wide staircase " + n + " down takes " + need + " " + id(stair).replace('_', ' ') + " and I have " + have + " (I'd craft the rest from " + (need - have) * 6 / 4 + " blocks)";
        BlockState want = ((net.minecraft.world.item.BlockItem) stair).getBlock().defaultBlockState().setValue(StairBlock.FACING, dir.getOpposite());
        BlockPos start = base.relative(dir, 1).relative(across, -(width - 1) / 2);
        List<Task> digs = new ArrayList<>(), puts = new ArrayList<>();
        for (int k = 1; k <= n; k++) for (int a = 0; a < width; a++) {
            BlockPos col = start.relative(dir, k - 1).relative(across, a), stepAt = new BlockPos(col.getX(), feet - k, col.getZ());
            for (int y = Math.min(feet + 1, feet - k + 3); y >= feet - k + 1; y--) { BlockPos c = new BlockPos(col.getX(), y, col.getZ()); if (!level.getBlockState(c).canBeReplaced()) digs.add(new Task.Break(c)); }
            if (!level.getBlockState(stepAt).is(want.getBlock())) { if (!level.getBlockState(stepAt).canBeReplaced()) digs.add(new Task.Break(stepAt)); puts.add(new Task.Place(stepAt, stair, null, want)); }
        }
        List<BlockPos> fills = new ArrayList<>(); for (Task t0 : puts) if (t0 instanceof Task.Place pl) fills.add(pl.pos()); com.claudemod.entity.life.Consent.willFill(g, fills);
        g.tasks.addAll(digs); g.tasks.addAll(puts); g.tasks.add(new Task.Pickup(60));
        ClaudeMod.LOGGER.info("[Claude ground] stairs: {} wide, {} down along {} from {}: {} dig(s), {} {} (GroundBuild.stairs)", width, n, dir.getName(), start.toShortString(), digs.size(), puts.size(), id(stair));
        return "a " + width + " wide staircase of " + id(stair).replace('_', ' ') + " " + n + " down, heading " + dir.getName() + " from " + start.toShortString() + ": digging and setting it now";
    }

    // ---- bridge: across the water in front of them, its deck flush with the banks ----
    static String bridge(ClaudeEntity g, ServerPlayer player, ServerLevel level, String w, Skills.Step st) {
        Matcher wm = WIDE.matcher(w); int width = wm.find() ? Math.max(1, Math.min(5, Integer.parseInt(wm.group(1)))) : 2; // (2 by default: a horse or a cart fits)
        BlockPos from = at(g, player, st); Object[] cross = crossing(level, from, facing(g, player, st));
        if (cross == null) for (Direction d : Direction.Plane.HORIZONTAL) { cross = crossing(level, from, d); if (cross != null) break; }
        if (cross == null) return "failed: no water within 24 of them to bridge (point the way)";
        BlockPos first = (BlockPos) cross[0]; Direction dir = (Direction) cross[1]; int len = (int) cross[2]; Direction across = dir.getClockWise();
        Item mat = g.inventory.count(x -> x.is(ItemTags.PLANKS)) > 0 ? g.inventory.find(x -> x.is(ItemTags.PLANKS)).getItem() : block(g, w, Items.COBBLESTONE);
        int have = g.inventory.count(x -> x.is(mat)), need = len * width;
        if (have < need) return "failed: a " + width + " wide deck " + len + " across takes " + need + " " + id(mat).replace('_', ' ') + " and I have " + have;
        for (int k = 0; k < len; k++) for (int a = 0; a < width; a++) g.tasks.add(new Task.Place(first.relative(dir, k).relative(across, a - (width - 1) / 2), mat));
        ClaudeMod.LOGGER.info("[Claude ground] bridge: {} wide over {} cell(s) of water heading {} from {}, {} (GroundBuild.bridge)", width, len, dir.getName(), first.toShortString(), id(mat));
        return "a " + width + " wide " + id(mat).replace('_', ' ') + " bridge across " + len + " of water, heading " + dir.getName() + " from " + first.toShortString() + ": laying it now, flush with the banks";
    }

    /** From where they stand along d: the first water at the ground line within 24, the way across and its length to the far bank; null: none, or no far bank. */
    static Object[] crossing(ServerLevel level, BlockPos from, Direction d) {
        int y = from.getY() - 1; BlockPos first = null; int len = 0;
        for (int k = 1; k <= 24; k++) { BlockPos q = new BlockPos(from.getX() + d.getStepX() * k, y, from.getZ() + d.getStepZ() * k);
            boolean water = level.getFluidState(q).is(net.minecraft.tags.FluidTags.WATER);
            if (water) { if (first == null) first = q.immutable(); len++; }
            else if (first != null) return level.getBlockState(q).getCollisionShape(level, q).isEmpty() ? null : new Object[] {first, d, len};
            else if (k > 3 && level.getBlockState(q).getCollisionShape(level, q).isEmpty()) return null; }
        return null;
    }

    /** For his facts: the water by them they'd call "this river" (request bench 21 by chat: he couldn't see it). */
    static String waterLine(ClaudeEntity g, ServerPlayer player) {
        if (!(g.level() instanceof ServerLevel level) || player == null) return "";
        for (Direction d : Direction.Plane.HORIZONTAL) { Object[] c = crossing(level, player.blockPosition(), d); if (c == null) continue; BlockPos f = (BlockPos) c[0];
            return "WATER BY THEM: water " + c[2] + " across to their " + d.getName() + ", from " + f.getX() + " " + f.getY() + " " + f.getZ() + " to the far bank (\"this river\": design_build \"bridge over this river\" crosses it).\n"; }
        return "";
    }

    // ---- torches along a tunnel: every N on the wall they name, mouth to end ----
    static final Pattern EVERY = Pattern.compile("\\bevery\\s+(\\d+)\\b");
    /** "put torches every 6 blocks along this tunnel on the left wall" (request bench 63 by chat: torches at 2 and 7, 5 apart, the far end dark): the tunnel in front of them read cell by cell, a wall torch on that wall every N from its mouth to its end. Null: no spacing or wall named, or no tunnel in front of them. */
    static String tunnelLights(ClaudeEntity g, ServerPlayer player, ServerLevel level, Skills.Step st) {
        String w = ((st.target() == null ? "" : st.target()) + " " + (g.playerGoal == null ? "" : g.playerGoal)).toLowerCase(Locale.ROOT);
        Matcher em = EVERY.matcher(w); boolean left = w.contains("left"), right = w.contains("right");
        if (!em.find() && !left && !right) return null;
        int every = em.find(0) ? Math.max(2, Math.min(16, Integer.parseInt(em.group(1)))) : 6;
        List<BlockPos> cells = new ArrayList<>(); Direction dir = null, side = null;
        for (int who = 0; who < 2 && cells.size() < 2; who++) { // ("this tunnel": the one they face, else the one he faces; the step's where was his spot in a plan, request bench 63 scripted)
            if (who == 0 && player == null) continue;
            BlockPos from = who == 0 ? player.blockPosition() : g.blockPosition(); dir = who == 0 ? player.getDirection() : g.getDirection(); side = right ? dir.getClockWise() : dir.getCounterClockWise();
            int y = from.getY() + 1; cells = new ArrayList<>();
            for (int k = 1; k <= 48; k++) { BlockPos c = new BlockPos(from.getX() + dir.getStepX() * k, y, from.getZ() + dir.getStepZ() * k);
                boolean open = level.getBlockState(c).getCollisionShape(level, c).isEmpty() && level.getBlockState(c.below()).getCollisionShape(level, c.below()).isEmpty();
                boolean walled = !level.getBlockState(c.relative(side)).getCollisionShape(level, c.relative(side)).isEmpty();
                if (!open) break; if (walled) cells.add(c.immutable()); else if (!cells.isEmpty()) break; } }
        if (cells.size() < 2) return null;
        int have = g.inventory.count(x -> x.is(Items.TORCH)), n = 0;
        for (int i = 0; i < cells.size(); i += every) { if (n >= have) break; BlockPos c = cells.get(i); if (level.getBlockState(c).is(Blocks.WALL_TORCH) || level.getBlockState(c).is(Blocks.TORCH)) continue; g.tasks.add(new Task.WallTorch(c, side)); n++; }
        ClaudeMod.LOGGER.info("[Claude ground] tunnel lights: {} cell(s) of tunnel heading {}, the {} wall, every {}: {} torch(es) (GroundBuild.tunnelLights)", cells.size(), dir.getName(), right ? "right" : "left", every, n);
        if (n == 0) return have == 0 ? "failed: no torches on me" : "done: the tunnel's lit every " + every + " already";
        return "torches every " + every + " on the " + (right ? "right" : "left") + " wall of the tunnel, " + n + " of them, mouth to end (" + cells.size() + " long)";
    }

    // ---- trees round their house ----
    static String plantRound(ClaudeEntity g, ServerPlayer player, ServerLevel level, Skills.Step st) {
        var sap = g.inventory.find(x -> x.is(ItemTags.SAPLINGS)); if (sap.isEmpty()) return null;
        BlockPos near = player != null ? player.blockPosition() : g.blockPosition();
        int x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = Integer.MAX_VALUE, z1 = Integer.MIN_VALUE, y0 = near.getY(); BlockPos door = null;
        for (BlockPos q : BlockPos.betweenClosed(near.offset(-10, -2, -10), near.offset(10, 6, 10))) { BlockState s = level.getBlockState(q); if (!com.claudemod.entity.nav.ActionPath.madeBlock(s)) continue;
            if (g.house != null && g.house.cells().containsKey(q)) continue; if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) door = q.immutable();
            x0 = Math.min(x0, q.getX()); x1 = Math.max(x1, q.getX()); z0 = Math.min(z0, q.getZ()); z1 = Math.max(z1, q.getZ()); }
        if (x0 == Integer.MAX_VALUE) { x0 = x1 = near.getX(); z0 = z1 = near.getZ(); }
        List<BlockPos> spots = new ArrayList<>(); int want = Math.max(1, Math.min(st.count() > 1 ? st.count() : 8, g.inventory.count(x -> x.is(sap.getItem()))));
        for (int r = 3; r <= 5 && spots.size() < want; r++) for (int x = x0 - r; x <= x1 + r && spots.size() < want; x++) for (int z = z0 - r; z <= z1 + r && spots.size() < want; z++) {
            if (x > x0 - r && x < x1 + r && z > z0 - r && z < z1 + r) continue; // (the ring r out)
            BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z); BlockState under = level.getBlockState(top.below());
            if (!(under.is(Blocks.GRASS_BLOCK) || under.is(BlockTags.DIRT)) || !level.getBlockState(top).isAir() || !level.canSeeSky(top) || Math.abs(top.getY() - y0) > 3) continue;
            if (door != null && Math.abs(x - door.getX()) <= 1 && Math.abs(z - door.getZ()) <= 3) continue; // (never on the way out of their door)
            boolean tooClose = false; for (BlockPos s0 : spots) if (Math.max(Math.abs(s0.getX() - x), Math.abs(s0.getZ() - z)) < 3) tooClose = true; if (tooClose) continue;
            spots.add(top); }
        if (spots.isEmpty()) return "failed: no open grass round their house to plant on";
        for (BlockPos p : spots) g.tasks.add(new Task.Place(p, sap.getItem()));
        ClaudeMod.LOGGER.info("[Claude ground] trees round their house (x {}..{}, z {}..{}): {} {} at {} (GroundBuild.plantRound)", x0, x1, z0, z1, spots.size(), id(sap.getItem()), spots);
        return "planting " + spots.size() + " " + id(sap.getItem()).replace('_', ' ') + "s round their house, 3 apart, clear of the door";
    }

    private static String id(Item it) { return BuiltInRegistries.ITEM.getKey(it).getPath(); }
}
