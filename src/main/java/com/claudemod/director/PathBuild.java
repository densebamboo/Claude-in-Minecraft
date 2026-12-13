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
    static final Pattern NET = Pattern.compile("\\b(paths?|roads?|walkways?|trails?)\\b.*?\\b(between|connecting|linking|joining)\\b(.+)$");

    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        String w = st.target() == null ? "" : st.target().toLowerCase(Locale.ROOT).replace('_', ' ').trim();
        Matcher nm = NET.matcher(w);
        if (nm.find() && nm.group(3).matches("(?s).*\\b(house|home|base|mine|portal)\\b.*")) { // their base's paths: his house, mine and portal as one network (the user 12-13)
            List<End> ends = new ArrayList<>(); String what = nm.group(3);
            if (what.matches("(?s).*\\b(house|home|base)\\b.*")) { End e = house(g, level); if (e != null) ends.add(e); }
            if (what.matches("(?s).*\\b(mine|stairs)\\b.*")) { End e = mine(g, level); if (e != null) ends.add(e); }
            if (what.matches("(?s).*\\bportal\\b.*")) { End e = portal(g, level, ends); if (e != null) ends.add(e); }
            if (ends.size() < 2) return Hands.refuse("design_build", "design_build " + st.target(), "I know of " + ends.size() + " of those places of mine: a path needs two ends");
            int n = network(g, level, ends, Integer.MAX_VALUE);
            return n < 0 ? "failed: no walkable way over the ground between them for a path (a wall, water or a drop between)" : n == 0 ? "done: the paths between my " + ends.stream().map(End::name).reduce((a, b) -> a + ", " + b).orElse("") + " are laid already" : "laying the paths between my " + ends.stream().map(End::name).reduce((a, b) -> a + ", " + b).orElse("") + ": " + n + " block(s) to lay";
        }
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

    // ---- his base's paths as a network (the user 12-13: "carve a path between his house, his mine, and his portal ... if he uses double doors ... 2 wide from his house, if it's a single door it would be 3 wide. and the path from his mine and portal should match the width of the mine entrance and portal (not frame)") ----
    /** One end of a base path: the ground cells across its way out, left to right as he walks out; the way out; what it is. */
    record End(List<BlockPos> row, Direction out, String name) {}
    /** His house's front: a pair of doors, the path 2 wide on them; one door, 3 wide centred on it. */
    static End house(ClaudeEntity g, ServerLevel level) {
        var h = g.house; if (h == null) return null; List<BlockPos> doors = h.frontDoors(); if (doors.isEmpty()) return null;
        Direction out = h.facing, right = out.getClockWise(); List<BlockPos> row = new ArrayList<>();
        if (doors.size() >= 2) for (BlockPos d : doors) row.add(ground(level, d.relative(out).below()));
        else { BlockPos d = doors.get(0).relative(out); for (int k = -1; k <= 1; k++) row.add(ground(level, d.relative(right, k).below())); }
        return new End(row, out, "house");
    }
    /** His mine's mouth: as wide as its walk, the row out past its arch. */
    static End mine(ClaudeEntity g, ServerLevel level) {
        var b = g.blueprint; if (b == null || b.isEmpty() || b.rows().isEmpty()) return null;
        Direction out = b.segments.get(0).dir.getOpposite(), right = out.getClockWise(); BlockPos[] feet = b.rows().get(0).feet(); if (feet.length == 0) return null;
        List<BlockPos> row = new ArrayList<>(); for (BlockPos f : feet) row.add(ground(level, f.relative(out, 3)));
        row.sort(Comparator.comparingInt((BlockPos p) -> p.getX() * right.getStepX() + p.getZ() * right.getStepZ()));
        return new End(row, out, "mine");
    }
    /** His portal's opening (the lit cells' bottom row, not the frame), out of the side that faces the rest of his base. */
    static End portal(ClaudeEntity g, ServerLevel level, List<End> others) {
        BlockPos hp = ClaudeLife.hisPortal.get(g.getUUID()); if (hp == null || !level.isLoaded(hp) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return null;
        BlockPos in = null; for (BlockPos q : BlockPos.betweenClosed(hp.offset(-2, -2, -2), hp.offset(2, 2, 2))) if (level.getBlockState(q).is(Blocks.NETHER_PORTAL)) { if (in == null || q.getY() < in.getY()) in = q.immutable(); }
        if (in == null) return null;
        Direction along = level.getBlockState(in).getValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS) == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockPos a = in; while (level.getBlockState(a.relative(along.getOpposite())).is(Blocks.NETHER_PORTAL)) a = a.relative(along.getOpposite());
        List<BlockPos> cells = new ArrayList<>(); for (BlockPos q = a; level.getBlockState(q).is(Blocks.NETHER_PORTAL) && cells.size() < 23; q = q.relative(along)) cells.add(q);
        BlockPos c = cells.get(cells.size() / 2); Direction out = along.getClockWise();
        if (!others.isEmpty()) { BlockPos to = others.get(0).row().get(0); if ((to.getX() - c.getX()) * out.getStepX() + (to.getZ() - c.getZ()) * out.getStepZ() < 0) out = out.getOpposite(); } // (the face toward his house)
        Direction right = out.getClockWise(); List<BlockPos> row = new ArrayList<>(); for (BlockPos q : cells) row.add(ground(level, q.relative(out).below()));
        row.sort(Comparator.comparingInt((BlockPos p) -> p.getX() * right.getStepX() + p.getZ() * right.getStepZ()));
        return new End(row, out, "portal");
    }
    /** A path's material: what lies under foot, its slab for a step up where it has one. */
    record Stuff(String name, Item item, Item slab) {}
    static final List<Stuff> STUFFS = List.of(new Stuff("grass path", null, null), new Stuff("gravel", Items.GRAVEL, null), new Stuff("cobblestone", Items.COBBLESTONE, Items.COBBLESTONE_SLAB), new Stuff("mossy cobblestone", Items.MOSSY_COBBLESTONE, Items.MOSSY_COBBLESTONE_SLAB), new Stuff("stone bricks", Items.STONE_BRICKS, Items.STONE_BRICK_SLAB));
    /** The material, priced: the blocks he's short of and what getting them takes, a shovel for a grass path; his taste for this base's look (from its site, so bases differ). */
    static Stuff stuff(ClaudeEntity g, ServerLevel level, int cells) {
        long seed = g.house != null ? g.house.centre().asLong() * 31 : g.blockPosition().asLong(); int fav = (int) Math.floorMod(seed >>> 9, STUFFS.size());
        List<com.claudemod.entity.life.Decide.Option> opts = new ArrayList<>(); Stuff[] by = new Stuff[STUFFS.size()];
        for (int i = 0; i < STUFFS.size(); i++) { Stuff s = STUFFS.get(i); double cost; String d;
            if (s.item() == null) { boolean shovel = !g.inventory.find(x -> x.getItem() instanceof ShovelItem).isEmpty(); cost = cells * com.claudemod.entity.life.Weights.w("path.grass_cell_s", 0.4) + (shovel ? 0 : com.claudemod.entity.life.Weights.w("path.shovel_s", 10)); d = shovel ? "his shovel on the grass" : "a shovel made first"; }
            else { int have = g.inventory.count(x -> x.is(s.item())) + com.claudemod.entity.life.ChestLedger.count(g, level, s.item()), short0 = Math.max(0, cells - have);
                double get = com.claudemod.entity.life.Weights.w("path.get_" + s.item().toString().replace("minecraft:", "") + "_s", s.item() == Items.MOSSY_COBBLESTONE ? 12 : s.item() == Items.STONE_BRICKS ? 3 : 1.5);
                cost = cells * com.claudemod.entity.life.Weights.w("path.lay_cell_s", 1) + short0 * get; d = have + " on him and in his chests, " + short0 + " to get"; }
            if (i == fav) { cost -= com.claudemod.entity.life.Weights.w("path.taste_s", 40); d += ", his taste for this base"; }
            opts.add(com.claudemod.entity.life.Decide.Option.of(s.name(), cost, d)); by[i] = s; }
        var pick = com.claudemod.entity.life.Decide.choose(g, "path.material", cells + " cell(s) of path", true, opts);
        for (int i = 0; i < opts.size(); i++) if (opts.get(i) == pick) return by[i];
        return STUFFS.get(0);
    }
    private static final Map<UUID, Stuff> chosen = new HashMap<>();
    /** The paths between these ends (from the first to each other one, or along them with no house): each end's width on its own half, a square where the widths meet, the width kept level across, steps where it climbs. Lays (queues) at most max cells; how many it queued, -1 when no way over the ground was found, 0 when all are laid. */
    static int network(ClaudeEntity g, ServerLevel level, List<End> ends, int max) {
        Set<Long> rows = new HashSet<>(); for (End e : ends) for (BlockPos p : e.row()) rows.add(BlockPos.asLong(p.getX(), 0, p.getZ()));
        java.util.function.Predicate<BlockPos> off = p -> !rows.contains(BlockPos.asLong(p.getX(), 0, p.getZ())) && built(g, level, p);
        LinkedHashMap<BlockPos, Boolean> cells = new LinkedHashMap<>(); // ground cell -> a step up out of it
        boolean any = false;
        for (int i = 1; i < ends.size(); i++) { End a = ends.get(ends.get(0).name().equals("house") ? 0 : i - 1), b = ends.get(i);
            List<BlockPos> sa = stub(level, a.row().get(0), a.out(), 3), sb = stub(level, b.row().get(b.row().size() - 1), b.out(), 3); // (out of each end straight for 3, so its width lies square across its door or mouth)
            List<BlockPos> mid = sa == null || sb == null ? null : line(level, sa.get(sa.size() - 1), sb.get(sb.size() - 1), off); if (mid == null && sa != null && sb != null) mid = route(level, sa.get(sa.size() - 1), sb.get(sb.size() - 1));
            List<BlockPos> lead = null; if (mid != null) { lead = new ArrayList<>(sa); lead.addAll(mid.subList(1, mid.size())); List<BlockPos> rb = new ArrayList<>(sb); Collections.reverse(rb); lead.addAll(rb.subList(1, rb.size())); }
            if (lead == null) { ClaudeMod.LOGGER.info("[Claude path] no way over the ground from his {} at {} to his {} at {} (PathBuild.network)", a.name(), a.row().get(0).toShortString(), b.name(), b.row().get(0).toShortString()); continue; }
            any = true; int half = lead.size() / 2;
            for (int k = 0; k < lead.size(); k++) { BlockPos p = lead.get(k); BlockPos nx = k + 1 < lead.size() ? lead.get(k + 1) : null, pv = k > 0 ? lead.get(k - 1) : null;
                Direction dir = nx != null ? Direction.getNearest(nx.getX() - p.getX(), 0, nx.getZ() - p.getZ()) : Direction.getNearest(p.getX() - pv.getX(), 0, p.getZ() - pv.getZ());
                boolean nearA = k < half; int w = (nearA ? a : b).row().size(); boolean up = nx != null && nx.getY() > p.getY();
                Direction side = dir.getClockWise(); // (the lead is the path's left edge all the way: a's row from its left as he walks out, b's from its left as he walks in; the lanes to its right)
                for (int l = 0; l < w; l++) cells.putIfAbsent(level(level, p.relative(side, l), p.getY()), up);
                if (k == half && a.row().size() != b.row().size()) { int m = Math.max(a.row().size(), b.row().size()); for (int u = 0; u < m; u++) for (int v = 0; v < m; v++) cells.putIfAbsent(level(level, p.relative(dir, u).relative(side, v), p.getY()), false); } // (where the widths meet: a square of the wider way's width)
            }
            for (BlockPos p : a.row()) cells.putIfAbsent(p, false); for (BlockPos p : b.row()) cells.putIfAbsent(p, false);
        }
        if (!any) return -1;
        cells.keySet().removeIf(p -> p == null || off.test(p));
        Stuff s0 = chosen.get(g.getUUID()); if (s0 == null) { s0 = stuff(g, level, cells.size()); chosen.put(g.getUUID(), s0); } final Stuff s = s0;
        var sh = g.inventory.find(x -> x.getItem() instanceof ShovelItem); Item shovel = sh.isEmpty() ? null : sh.getItem();
        int n = 0, short0 = 0;
        for (var e : cells.entrySet()) { if (n >= max) break; BlockPos q = e.getKey(); var st = level.getBlockState(q);
            if (s.item() == null ? st.is(Blocks.DIRT_PATH) : st.is(s.item() instanceof net.minecraft.world.item.BlockItem bi ? bi.getBlock() : Blocks.AIR)) { if (e.getValue() && s.slab() != null && level.getBlockState(q.above()).isAir() && g.inventory.count(x -> x.is(s.slab())) > 0) { g.tasks.add(new Task.Place(q.above(), s.slab())); n++; } continue; } // (laid: a step's slab on it if it climbs)
            if (level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty()) { g.tasks.add(new Task.Place(q.below(), Items.DIRT)); n++; } // (the ground under it made solid)
            if (!level.getBlockState(q.above()).isAir() && !level.getBlockState(q.above()).canBeReplaced()) { g.tasks.add(new Task.Break(q.above())); n++; }
            if (s.item() == null) { if (shovel == null) { short0++; continue; } if (!(st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.DIRT) || st.is(Blocks.COARSE_DIRT) || st.is(Blocks.PODZOL) || st.is(Blocks.MYCELIUM) || st.is(Blocks.ROOTED_DIRT))) { g.tasks.add(new Task.Break(q)); g.tasks.add(new Task.Place(q, Items.DIRT)); }
                g.tasks.add(new Task.Use(q, null, shovel, 1, false)); n++; }
            else { if (g.inventory.count(x -> x.is(s.item())) <= 0) { short0++; continue; } if (!st.isAir()) g.tasks.add(new Task.Break(q)); g.tasks.add(new Task.Place(q, s.item())); n++; }
        }
        if (n > 0) { g.tasks.add(new Task.Pickup(40)); ClaudeMod.LOGGER.info("[Claude path] his base's paths ({}), {}: {} cell(s) in all, {} queued now{} (PathBuild.network)", ends.stream().map(e -> e.name() + " " + e.row().size() + " wide").reduce((x, y) -> x + ", " + y).orElse(""), s.name(), cells.size(), n, short0 > 0 ? ", " + short0 + " waiting on " + (s.item() == null ? "a shovel" : s.name()) : ""); }
        return n == 0 && short0 > 0 ? -2 : n;
    }
    /** The ground cell in that column level with y (a bump of 1 cut, a dip of 1 filled), or null past that. */
    private static BlockPos level(ServerLevel level, BlockPos p, int y) { return groundNear(level, p.getX(), p.getZ(), y) == null ? null : new BlockPos(p.getX(), y, p.getZ()); }
    /** The ground in that column within a step of y: solid, two open cells over it (a roof or bough higher up is no ground). Null: none. */
    static BlockPos groundNear(ServerLevel level, int x, int z, int y) {
        for (int dy : new int[] {0, 1, -1}) { BlockPos q = new BlockPos(x, y + dy, z); if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getFluidState(q).isEmpty() && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty() && level.getBlockState(q.above(2)).getCollisionShape(level, q.above(2)).isEmpty()) return q; }
        return null;
    }
    /** n ground cells straight out of p along out (p first). Null: the ground breaks off. */
    private static List<BlockPos> stub(ServerLevel level, BlockPos p, Direction out, int n) { List<BlockPos> s = new ArrayList<>(); s.add(p); BlockPos c = p; for (int i = 0; i < n; i++) { BlockPos q = groundNear(level, c.getX() + out.getStepX(), c.getZ() + out.getStepZ(), c.getY()); if (q == null) return null; s.add(q); c = q; } return s; }
    /** A straight line, or one turn, over the ground from a to b: each cell a step up or down at most, its headroom open, never across a build's column. Null: neither way is clear. */
    /** A column of one of his builds: his house's footprint, his mine's shell or walk below ground, his portal's frame, his farm. */
    static boolean built(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (g.house != null && g.house.offBox(p) == 0) return true;
        if (g.farm != null && (g.farm.touches(p) || g.farm.touches(p.above()))) return true;
        for (int dy = -1; dy <= 2; dy++) { BlockPos q = p.above(dy); var s = level.getBlockState(q); if (s.is(Blocks.OBSIDIAN) || s.is(Blocks.NETHER_PORTAL) || g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.touches(q)) return true; }
        return false;
    }
    static List<BlockPos> line(ServerLevel level, BlockPos a, BlockPos b, java.util.function.Predicate<BlockPos> off) {
        for (int turn = 0; turn < 2; turn++) { List<BlockPos> out = new ArrayList<>(); out.add(a); BlockPos p = a; boolean ok = true; int guard = 0;
            while (ok && (p.getX() != b.getX() || p.getZ() != b.getZ()) && guard++ < 256) {
                int dx = Integer.signum(b.getX() - p.getX()), dz = Integer.signum(b.getZ() - p.getZ()); boolean xFirst = turn == 0;
                int nx = p.getX() + (xFirst ? (dx != 0 ? dx : 0) : (dz != 0 ? 0 : dx)), nz = p.getZ() + (xFirst ? (dx != 0 ? 0 : dz) : (dz != 0 ? dz : 0));
                BlockPos n = groundNear(level, nx, nz, p.getY());
                if (n == null || off.test(n) && !(nx == b.getX() && nz == b.getZ())) { ok = false; n = new BlockPos(nx, p.getY(), nz); }
                out.add(n); p = n; }
            if (ok && p.getX() == b.getX() && p.getZ() == b.getZ()) return out; }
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
