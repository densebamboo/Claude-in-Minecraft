package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * His build language (the user 12-11: "fully capable of building, not just from a template, but building as a real minecraft
 * player can ... anything a user requests down to the T"). A design is a short spec: a palette (role -> block) and a list of
 * operations on volumes in the build's own frame, written by his planner for a request or by Designer for a need of his own. This
 * class compiles a spec to a block-state plan: every cell with its exact state (a stair's facing, a door's hang, a bed's parts) and
 * what it is for (wall, roof, door, chest:valuables ...), in build order; LearnedBlueprint turns it, fit() sits it on the ground it
 * is given (foundation under it, the hill inside it cleared), and WatchBuild's hands gather for it, place it by real clicks, and
 * check it block by block.
 *
 * The frame: x runs left to right seen from outside the front, z from the front (0) to the back, y up; y 0 is the level his feet
 * stand at inside, so the floor's blocks are y -1. Directions are front, back, left, right (north, south, west, east mean the same).
 */
public final class BuildSpec {
    private BuildSpec() {}

    /** One planned cell: where (the build's frame), its state, what it is for. */
    public record Cell(BlockPos at, BlockState state, String role) {}
    /** A compiled design: its name, the cells in build order, what didn't read. */
    public record Plan(String name, List<Cell> cells, List<String> errors, JsonObject spec) {
        /** Its extent: across, up, deep (the roof's overhang and the floor's course counted). */
        public int[] size() { int x0 = 0, x1 = 0, y0 = 0, y1 = 0, z0 = 0, z1 = 0; for (Cell c : cells) { x0 = Math.min(x0, c.at().getX()); x1 = Math.max(x1, c.at().getX()); y0 = Math.min(y0, c.at().getY()); y1 = Math.max(y1, c.at().getY()); z0 = Math.min(z0, c.at().getZ()); z1 = Math.max(z1, c.at().getZ()); } return new int[] {x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1}; }
        public int blocks() { int n = 0; for (Cell c : cells) if (!c.state().isAir()) n++; return n; }
        /** As a learned build, front to the north, so it turns and builds like one. The spec's x runs left to right seen from outside the front: in the world that is east to west with the front to the north, so every cell and state is mirrored across x on the way. */
        public LearnedBlueprint blueprint() { List<LearnedBlueprint.Cell> out = new ArrayList<>(); int i = 0; for (Cell c : cells) out.add(new LearnedBlueprint.Cell(new BlockPos(-c.at().getX(), c.at().getY(), c.at().getZ()), c.state().mirror(net.minecraft.world.level.block.Mirror.FRONT_BACK), i++, c.role())); return new LearnedBlueprint(name, "designed", Direction.NORTH, out); }
    }

    /** The language, as his planner is told it (one design call a build). */
    public static final String DOC = """
            A build spec is JSON: {"name": "...", "palette": [{"role": "wall", "block": "spruce_planks"}, ...], "ops": [...]}.
            Frame: x left->right seen from outside the front, z from the front wall (0) to the back, y up; y 0 is where feet stand inside (floor blocks are y -1). Directions: front, back, left, right.
            Every op is {"op", "from": [x,y,z], "to": [x,y,z], "block", "type", "facing"} (unused fields: "" or the same point). "block" is a palette role or a block id, with [props] if needed.
            ops, applied in order (later ones overwrite):
            - fill: a solid box from..to of block. floors, foundations, platforms, chimneys (a 1x1 column), pillars.
            - walls: the four vertical sides of the box from..to. frame: only its four corner columns (log posts).
            - clear: air in the box (a doorway, a window gap, the inside of a filled box).
            - roof: over the wall rectangle from [x0,y,z0] to [x1,y,z1], y = the first level above the walls. type: flat | gable | hip | shed (add ":0" for no overhang, default 1). block: a stairs block for gable/hip/shed (the ridge and gable ends are filled from the palette roles roof_block and wall), any block or slab for flat. facing: for gable the ridge's run, "x" or "z" (default: the longer side); for shed the low side.
            - door: from = its lower cell (in a wall), facing = the way it looks out. window: from..to cells in a wall, block = a pane, glass or fence.
            - stairs: a flight starting at from, climbing toward facing, up to to's y; block = a stairs block. Headroom is cleared.
            - bed: from = the foot cell, facing = where the head lies from it. chest: from..to a row of cells (each pair joins into a double), facing = its front, type = what it stores (gear, valuables, blocks, food, misc) or "".
            - set: one exact block at from (block with [props]; a wall torch is wall_torch[facing=back] on a front wall's inside). table, furnace: a crafting table / furnace at from (furnace: facing = its front).
            A house needs: a floor, walls with a door and windows, a roof that closes it, light inside, a bed, a crafting table, a furnace, and a storage room with chests by kind. Keep it buildable: every block touches one placed before it, nothing floats.
            """;

    static Direction dir(String s, Direction dflt) {
        if (s == null) return dflt;
        return switch (s.trim().toLowerCase()) { case "front", "north" -> Direction.NORTH; case "back", "south" -> Direction.SOUTH; case "left", "west" -> Direction.WEST; case "right", "east" -> Direction.EAST; case "up" -> Direction.UP; case "down" -> Direction.DOWN; default -> dflt; };
    }
    static BlockPos pos(JsonObject o, String key, BlockPos dflt) {
        if (!o.has(key) || !o.get(key).isJsonArray()) return dflt;
        JsonArray a = o.getAsJsonArray(key); if (a.size() < 3) return dflt;
        return new BlockPos(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt());
    }
    static String str(JsonObject o, String key) { return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString().trim() : ""; }

    /** A palette role or a block id (with [props]) as a state; null and an error when it doesn't read. */
    static BlockState block(Map<String, String> palette, String name, List<String> errors) {
        if (name == null || name.isBlank()) return null;
        String id = palette.getOrDefault(name.toLowerCase(), name).toLowerCase();
        if (id.equals("air")) return Blocks.AIR.defaultBlockState();
        try { return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), id.contains(":") ? id : "minecraft:" + id, false).blockState(); }
        catch (Exception e) { errors.add("no block \"" + id + "\"" + (id.equals(name.toLowerCase()) ? "" : " (role " + name + ")")); return null; }
    }
    /** The design's foundation block: its palette's base, else cobblestone. */
    public static BlockState baseOf(JsonObject spec) {
        if (spec != null && spec.has("palette") && spec.get("palette").isJsonArray()) for (JsonElement e : spec.getAsJsonArray("palette")) { JsonObject p = e.getAsJsonObject(); if (str(p, "role").equalsIgnoreCase("base")) { BlockState s = block(new LinkedHashMap<>(), str(p, "block"), new ArrayList<>()); if (s != null && !s.isAir()) return s; } }
        return Blocks.COBBLESTONE.defaultBlockState();
    }
    /** The full block that goes with a stairs or slab block (oak_stairs -> oak_planks, cobblestone_stairs -> cobblestone, stone_brick_slab -> stone_bricks). */
    static BlockState fullOf(BlockState shaped) {
        String id = BuiltInRegistries.BLOCK.getKey(shaped.getBlock()).getPath().replaceAll("_(stairs|slab)$", "");
        for (String tryId : new String[] {id + "_planks", id, id + "s", id.replace("brick", "bricks"), id.replace("tile", "tiles")}) {
            var b = BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(BuiltInRegistries.BLOCK.getKey(shaped.getBlock()).getNamespace(), tryId));
            if (b.isPresent() && b.get().defaultBlockState().isSolid()) return b.get().defaultBlockState();
        }
        return shaped;
    }

    /** The spec as a plan; what doesn't read is left out and said in errors (a plan with errors still builds what did). */
    public static Plan compile(JsonObject spec) {
        List<String> errors = new ArrayList<>(); LinkedHashMap<BlockPos, Cell> m = new LinkedHashMap<>();
        Map<String, String> palette = new LinkedHashMap<>();
        if (spec.has("palette") && spec.get("palette").isJsonArray()) for (JsonElement e : spec.getAsJsonArray("palette")) { JsonObject p = e.getAsJsonObject(); palette.put(str(p, "role").toLowerCase(), str(p, "block")); }
        else if (spec.has("palette") && spec.get("palette").isJsonObject()) for (var e : spec.getAsJsonObject("palette").entrySet()) palette.put(e.getKey().toLowerCase(), e.getValue().getAsString());
        java.util.function.BiConsumer<BlockPos, Cell> put = (p, c) -> { m.remove(p); m.put(p, c); }; // (the later op's order too: a window set into a wall goes in after it)
        int n = 0;
        if (spec.has("ops") && spec.get("ops").isJsonArray()) for (JsonElement e : spec.getAsJsonArray("ops")) {
            n++;
            try {
                JsonObject o = e.getAsJsonObject(); String op = str(o, "op").toLowerCase(), type = str(o, "type").toLowerCase(), blockName = str(o, "block");
                BlockPos a = pos(o, "from", null), b0 = pos(o, "to", a); if (a == null) { errors.add("op " + n + " (" + op + "): no \"from\""); continue; }
                BlockPos lo = new BlockPos(Math.min(a.getX(), b0.getX()), Math.min(a.getY(), b0.getY()), Math.min(a.getZ(), b0.getZ())), hi = new BlockPos(Math.max(a.getX(), b0.getX()), Math.max(a.getY(), b0.getY()), Math.max(a.getZ(), b0.getZ()));
                switch (op) {
                    case "fill", "walls", "frame" -> { BlockState s = block(palette, blockName, errors); if (s == null) continue; String role = op.equals("frame") ? "frame" : lo.getY() < 0 && hi.getY() < 0 ? (blockName.equalsIgnoreCase("floor") ? "floor" : "foundation") : blockName.equalsIgnoreCase("floor") ? "floor" : "wall";
                        for (BlockPos p : BlockPos.betweenClosed(lo, hi)) { boolean xe = p.getX() == lo.getX() || p.getX() == hi.getX(), ze = p.getZ() == lo.getZ() || p.getZ() == hi.getZ();
                            if (op.equals("walls") && !xe && !ze || op.equals("frame") && !(xe && ze)) continue;
                            put.accept(p.immutable(), new Cell(p.immutable(), s, role)); } }
                    case "clear" -> { for (BlockPos p : BlockPos.betweenClosed(lo, hi)) m.remove(p); }
                    case "window" -> { BlockState s = block(palette, blockName.isEmpty() ? "window" : blockName, errors); if (s == null) continue; for (BlockPos p : BlockPos.betweenClosed(lo, hi)) put.accept(p.immutable(), new Cell(p.immutable(), s, "window")); }
                    case "door" -> { BlockState s = block(palette, blockName.isEmpty() ? "door" : blockName, errors); if (s == null) continue;
                        if (s.getBlock() instanceof DoorBlock) s = s.setValue(DoorBlock.FACING, dir(str(o, "facing"), Direction.NORTH).getOpposite()); // (hung the way a player hangs it from outside: facing in)
                        if (s.getBlock() instanceof DoorBlock && (type.equals("left") || type.equals("right"))) s = s.setValue(DoorBlock.HINGE, type.equals("left") ? net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT : net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT); // (one of a pair: its hinge on the pair's outer side, so the two open as one)
                        m.remove(a.above()); put.accept(a, new Cell(a, s, "door")); }
                    case "bed" -> { BlockState s = block(palette, blockName.isEmpty() ? (palette.containsKey("bed") ? "bed" : "white_bed") : blockName, errors); if (s == null || !(s.getBlock() instanceof BedBlock)) { errors.add("op " + n + ": no bed block"); continue; }
                        Direction d = dir(str(o, "facing"), Direction.SOUTH); m.remove(a.relative(d)); put.accept(a, new Cell(a, s.setValue(BedBlock.FACING, d).setValue(BedBlock.PART, BedPart.FOOT), "bed")); }
                    case "chest" -> { BlockState s = block(palette, blockName.isEmpty() ? "chest" : blockName, errors); if (s == null) continue; Direction d = dir(str(o, "facing"), Direction.NORTH);
                        if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, d);
                        int i = 0; for (BlockPos p : BlockPos.betweenClosed(lo, hi)) put.accept(p.immutable(), new Cell(p.immutable(), s, "chest:" + (type.isEmpty() ? "misc" : type) + ":" + (i++ / 2))); }
                    case "table" -> put.accept(a, new Cell(a, Blocks.CRAFTING_TABLE.defaultBlockState(), "table"));
                    case "furnace" -> { BlockState s = block(palette, blockName.isEmpty() ? "furnace" : blockName, errors); if (s == null) continue; if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) s = s.setValue(BlockStateProperties.HORIZONTAL_FACING, dir(str(o, "facing"), Direction.NORTH)); put.accept(a, new Cell(a, s, "furnace")); }
                    case "set" -> { BlockState s = block(palette, blockName, errors); if (s == null) continue; put.accept(a, new Cell(a, s, type.isEmpty() ? "detail" : type)); }
                    case "stairs" -> { BlockState s = block(palette, blockName.isEmpty() ? "stairs" : blockName, errors); if (s == null) continue; Direction d = dir(str(o, "facing"), Direction.SOUTH);
                        if (s.getBlock() instanceof StairBlock) s = s.setValue(StairBlock.FACING, d);
                        for (int k = 0; k <= b0.getY() - a.getY(); k++) { BlockPos p = a.relative(d, k).above(k); for (int up = 1; up <= 3; up++) m.remove(p.above(up)); put.accept(p, new Cell(p, s, "stairs")); } }
                    case "roof" -> roof(m, put, palette, blockName, type, str(o, "facing"), lo, hi, errors);
                    case "chimney" -> { BlockState s = block(palette, blockName.isEmpty() ? "base" : blockName, errors); if (s == null) continue; chimney(m, put, s, a); }
                    default -> errors.add("op " + n + ": no op \"" + op + "\"");
                }
            } catch (RuntimeException ex) { errors.add("op " + n + ": " + ex); }
        }
        List<Cell> cells = new ArrayList<>(m.values()); List<Cell> order = new ArrayList<>(cells);
        order.sort(java.util.Comparator.comparingInt((Cell c) -> c.at().getY()).thenComparingInt(c -> c.role().equals("door") || c.role().equals("window") ? 1 : 0).thenComparingInt(cells::indexOf)); // bottom up, each course in the order it was written; a course's door and panes after its walls
        return new Plan(str(spec, "name").isEmpty() ? "build" : str(spec, "name"), order, errors, spec);
    }

    /** A chimney through the roof laid so far: from (x, z) up the slope to the course under the ridge (a stack at the eave reads as a pillar stuck on the roof's edge, the user 12-15), a column of its block from the roof there to one over the ridge; on a flat roof two over it; with no roof at (x, z), 3 up from y. */
    static void chimney(LinkedHashMap<BlockPos, Cell> m, java.util.function.BiConsumer<BlockPos, Cell> put, BlockState s, BlockPos a) {
        Map<Long, Integer> roofAt = new java.util.HashMap<>(); int top = Integer.MIN_VALUE;
        for (Cell c : m.values()) if (c.role().equals("roof")) { roofAt.merge(BlockPos.asLong(c.at().getX(), 0, c.at().getZ()), c.at().getY(), Math::max); top = Math.max(top, c.at().getY()); }
        int x = a.getX(), z = a.getZ(); Integer here = roofAt.get(BlockPos.asLong(x, 0, z));
        if (here == null) { for (int y = a.getY(); y < a.getY() + 3; y++) { BlockPos p = new BlockPos(x, y, z); put.accept(p, new Cell(p, s, "wall")); } return; }
        for (boolean up = true; up; ) { up = false; for (Direction d : Direction.Plane.HORIZONTAL) { Integer n = roofAt.get(BlockPos.asLong(x + d.getStepX(), 0, z + d.getStepZ())); if (n != null && n > here && n < top) { x += d.getStepX(); z += d.getStepZ(); here = n; up = true; break; } } } // (up the slope while the next course is still under the ridge)
        for (int y = here; y <= top + (here == top ? 2 : 1); y++) { BlockPos p = new BlockPos(x, y, z); put.accept(p, new Cell(p, s, "wall")); }
    }

    /** A roof over the wall rectangle lo..hi (y: the first level above the walls): flat, gable (stairs up to a ridge, the gable ends walled), hip (stairs up all four sides) or shed (one slope). */
    static void roof(LinkedHashMap<BlockPos, Cell> m, java.util.function.BiConsumer<BlockPos, Cell> put, Map<String, String> palette, String blockName, String type, String facing, BlockPos lo, BlockPos hi, List<String> errors) {
        int ov = type.endsWith(":0") ? 0 : 1; type = type.replace(":0", "").replace(":1", ""); if (type.isEmpty()) type = "gable";
        BlockState s = block(palette, blockName.isEmpty() ? "roof" : blockName, errors); if (s == null) return;
        BlockState full = palette.containsKey("roof_block") ? block(palette, "roof_block", errors) : fullOf(s), wall = palette.containsKey("wall") ? block(palette, "wall", errors) : full;
        if (full == null) full = s; if (wall == null) wall = full;
        int x0 = lo.getX() - ov, x1 = hi.getX() + ov, z0 = lo.getZ() - ov, z1 = hi.getZ() + ov, y = lo.getY() - ov;
        boolean stair = s.getBlock() instanceof StairBlock;
        java.util.function.BiFunction<BlockState, Direction, BlockState> turned = (st, d) -> st.getBlock() instanceof StairBlock ? st.setValue(StairBlock.FACING, d) : st;
        if (type.equals("flat") || !stair && !type.equals("flat")) { if (!type.equals("flat")) errors.add("roof: \"" + blockName + "\" is no stairs block: laid flat");
            BlockState flat = s.getBlock() instanceof SlabBlock ? s : stair ? full : s; for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { BlockPos p = new BlockPos(x, lo.getY(), z); put.accept(p, new Cell(p, flat, "roof")); } return; }
        if (type.equals("hip")) {
            for (int k = 0; ; k++) { int ax = x0 + k, bx = x1 - k, az = z0 + k, bz = z1 - k; if (ax > bx || az > bz) break;
                if (bx - ax < 1 || bz - az < 1) { for (int x = ax; x <= bx; x++) for (int z = az; z <= bz; z++) { BlockPos u = new BlockPos(x, y + k - 1, z), p = new BlockPos(x, y + k, z); if (k > ov && !m.containsKey(u)) put.accept(u, new Cell(u, full, "roof")); put.accept(p, new Cell(p, full, "roof")); } break; } // the ridge: what's left is a line (on a course of its own blocks, beside the last ring)
                if (k > ov) for (int x = ax; x <= bx; x++) for (int z = az; z <= bz; z++) if (x == ax || x == bx || z == az || z == bz) { BlockPos u = new BlockPos(x, y + k - 1, z); if (!m.containsKey(u)) put.accept(u, new Cell(u, full, "roof")); } // under each course past the wall line, a ring of full blocks beside the course below: a ring of stairs alone touches the one under it only at its edges, nothing a hand can set it against
                for (int x = ax; x <= bx; x++) { BlockPos f = new BlockPos(x, y + k, az), b = new BlockPos(x, y + k, bz); put.accept(f, new Cell(f, turned.apply(s, Direction.SOUTH), "roof")); put.accept(b, new Cell(b, turned.apply(s, Direction.NORTH), "roof")); }
                for (int z = az + 1; z < bz; z++) { BlockPos l = new BlockPos(ax, y + k, z), r = new BlockPos(bx, y + k, z); put.accept(l, new Cell(l, turned.apply(s, Direction.EAST), "roof")); put.accept(r, new Cell(r, turned.apply(s, Direction.WEST), "roof")); } }
            return; }
        boolean alongX = facing.equalsIgnoreCase("x") || !facing.equalsIgnoreCase("z") && (x1 - x0) >= (z1 - z0); // the ridge's run: the longer side unless said
        if (type.equals("shed")) { Direction low = dir(facing, Direction.NORTH); boolean overZ = low.getAxis() == Direction.Axis.Z; int span = overZ ? z1 - z0 : x1 - x0;
            for (int k = 0; k <= span; k++) for (int t = overZ ? x0 : z0; t <= (overZ ? x1 : z1); t++) {
                BlockPos p = overZ ? new BlockPos(t, y + k, low == Direction.NORTH ? z0 + k : z1 - k) : new BlockPos(low == Direction.WEST ? x0 + k : x1 - k, y + k, t);
                put.accept(p, new Cell(p, turned.apply(s, low.getOpposite()), "roof")); }
            for (int k = ov + 1; k <= span; k++) for (int e : overZ ? new int[] {lo.getX(), hi.getX()} : new int[] {lo.getZ(), hi.getZ()}) for (int yy = lo.getY(); yy < y + k; yy++) { // the end walls carried up under the slope: each course stands on them
                BlockPos p = overZ ? new BlockPos(e, yy, low == Direction.NORTH ? z0 + k : z1 - k) : new BlockPos(low == Direction.WEST ? x0 + k : x1 - k, yy, e); if (!m.containsKey(p)) put.accept(p, new Cell(p, wall, "wall")); }
            return; }
        int span = alongX ? z1 - z0 + 1 : x1 - x0 + 1, half = span / 2;
        for (int k = 0; k < half; k++) for (int t = alongX ? x0 : z0; t <= (alongX ? x1 : z1); t++) { // the two slopes, course by course from the eaves
            BlockPos f = alongX ? new BlockPos(t, y + k, z0 + k) : new BlockPos(x0 + k, y + k, t), b = alongX ? new BlockPos(t, y + k, z1 - k) : new BlockPos(x1 - k, y + k, t);
            put.accept(f, new Cell(f, turned.apply(s, alongX ? Direction.SOUTH : Direction.EAST), "roof")); put.accept(b, new Cell(b, turned.apply(s, alongX ? Direction.NORTH : Direction.WEST), "roof")); }
        if (span % 2 == 1) for (int t = alongX ? x0 : z0; t <= (alongX ? x1 : z1); t++) { BlockPos p = alongX ? new BlockPos(t, y + half, z0 + half) : new BlockPos(x0 + half, y + half, t); put.accept(p, new Cell(p, full, "roof")); } // an odd span: the ridge is a row of its own
        for (int end = 0; end < 2; end++) { int e = alongX ? (end == 0 ? lo.getX() : hi.getX()) : (end == 0 ? lo.getZ() : hi.getZ()); // the gable ends: the wall carried up under the slopes
            for (int t = (alongX ? lo.getZ() : lo.getX()); t <= (alongX ? hi.getZ() : hi.getX()); t++) { int rise = Math.min(t - (alongX ? z0 : x0), (alongX ? z1 : x1) - t);
                for (int yy = lo.getY(); yy < y + rise; yy++) { BlockPos p = alongX ? new BlockPos(e, yy, t) : new BlockPos(t, yy, e); if (!m.containsKey(p)) put.accept(p, new Cell(p, wall, "wall")); } } }
    }

    /**
     * The plan set on real ground: every cell at its world spot (already turned), and what the ground needs for it: where the land
     * falls away under the lowest course, a foundation of {@code base} down to it (four deep at most; deeper, only under the outline:
     * stilts); where the land stands inside it, that block cleared first. The clearing first, the foundation next, then the plan.
     */
    public static LinkedHashMap<BlockPos, BlockState> fit(ServerLevel level, LinkedHashMap<BlockPos, BlockState> world, BlockState base, List<String> notes) {
        LinkedHashMap<BlockPos, BlockState> clear = new LinkedHashMap<>(), found = new LinkedHashMap<>();
        int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE, yLow = Integer.MAX_VALUE, yHigh = Integer.MIN_VALUE;
        Map<Long, Integer> lowest = new LinkedHashMap<>(), highest = new LinkedHashMap<>();
        for (var e : world.entrySet()) { BlockPos p = e.getKey(); if (e.getValue().isAir()) continue; long k = ((long) p.getX() << 32) ^ (p.getZ() & 0xffffffffL);
            lowest.merge(k, p.getY(), Math::min); highest.merge(k, p.getY(), Math::max);
            x0 = Math.min(x0, p.getX()); x1 = Math.max(x1, p.getX()); z0 = Math.min(z0, p.getZ()); z1 = Math.max(z1, p.getZ()); yLow = Math.min(yLow, p.getY()); yHigh = Math.max(yHigh, p.getY()); }
        int filled = 0, stilts = 0, cut = 0;
        for (var e : lowest.entrySet()) { int x = (int) (e.getKey() >> 32), z = (int) (long) e.getKey(), y = e.getValue();
            if (y > yLow + 1) continue; // (only under what stands on the ground: an overhanging roof needs no legs)
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1 || !lowest.containsKey(((long) (x - 1) << 32) ^ (z & 0xffffffffL)) || !lowest.containsKey(((long) (x + 1) << 32) ^ (z & 0xffffffffL)) || !lowest.containsKey(((long) x << 32) ^ ((z - 1) & 0xffffffffL)) || !lowest.containsKey(((long) x << 32) ^ ((z + 1) & 0xffffffffL));
            int drop = 0; while (drop < 12 && !solid(level, new BlockPos(x, y - 1 - drop, z))) drop++;
            if (drop == 0 || drop >= 12) continue;
            if (drop > 4 && !edge) continue; // deep under the middle: left open (it stands on its outline's legs)
            if (drop > 4 && (x + z) % 2 != 0 && !(x == x0 || x == x1) && !(z == z0 || z == z1)) continue;
            for (int k = drop; k >= 1; k--) found.put(new BlockPos(x, y - k, z), base);
            if (drop > 4) stilts++; else filled += drop; }
        for (var e : highest.entrySet()) { int x = (int) (e.getKey() >> 32), z = (int) (long) e.getKey(); long k = e.getKey();
            for (int y = lowest.get(k); y <= e.getValue() + 1; y++) { BlockPos p = new BlockPos(x, y, z); if (world.containsKey(p)) continue;
                boolean inside = y <= e.getValue(); // between a column's lowest and highest block: the room itself; above a roofless column, the headroom over its floor
                if (!inside && y > yLow + 3) continue;
                BlockState now = level.getBlockState(p);
                if (!now.getCollisionShape(level, p).isEmpty() && !now.hasBlockEntity()) { clear.put(p, Blocks.AIR.defaultBlockState()); cut++; } } } // (the land, a trunk, leaves: whatever stands in its rooms)
        if (notes != null && (filled + stilts + cut) > 0) notes.add((filled > 0 ? filled + " foundation block(s) under it where the ground falls away" : "") + (stilts > 0 ? (filled > 0 ? ", " : "") + stilts + " leg(s) down to the ground" : "") + (cut > 0 ? (filled + stilts > 0 ? ", " : "") + cut + " block(s) of the land inside it cleared" : ""));
        LinkedHashMap<BlockPos, BlockState> out = new LinkedHashMap<>(clear); out.putAll(found);
        for (var e : world.entrySet()) { out.remove(e.getKey()); out.put(e.getKey(), e.getValue()); }
        return out;
    }
    static boolean solid(ServerLevel level, BlockPos p) { BlockState s = level.getBlockState(p); return !s.getCollisionShape(level, p).isEmpty() && s.getFluidState().isEmpty() && !s.is(net.minecraft.tags.BlockTags.LEAVES) && !s.is(net.minecraft.tags.BlockTags.LOGS); }
}
