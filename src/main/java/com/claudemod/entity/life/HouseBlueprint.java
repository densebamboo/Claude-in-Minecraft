package com.claudemod.entity.life;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;

import java.util.*;
import java.util.function.ToIntFunction;

/**
 * His house as one blueprint (2026-10-29): a plains-village starter house, 7x7 outside (5x5 inside), three high inside, a
 * cobblestone foundation, log posts, plank walls of ONE wood with window gaps, a wooden door with a step, a flat plank roof
 * with a one-block overhang (a stairs gable later), and inside: the bed in the back-left corner, a double chest and the
 * crafting table along the right wall, the furnace on the left, torches where it's dark, nothing in the middle.
 *
 * Coordinates: {@code origin} is the front-left corner cell of the outer ring at floor level (feet), seen from outside
 * looking at the door; {@code facing} is the way the door looks out. {@code across} runs left to right (0..6),
 * {@code inward} front to back (0..6); y is relative to the floor: -1 the foundation, 0..2 the three courses, 3 the roof.
 *
 * One {@link #reconcile} pass returns the tasks for what is wrong, in build order (foundation, posts, walls, door, roof,
 * the inside cleared, furnishing, lanterns), so a partial build reads as a house going up and a damaged one is repaired the
 * same way. Materials are named per role and never substituted: a Place is only emitted for a block he has; what he lacks
 * comes back in {@link #missing} so the skill gathers it. The user: "block choice is important".
 */
public class HouseBlueprint {
    public enum Role { FOUNDATION, FLOOR, POST, WALL, WINDOW, DOOR, STEP, ROOF, INTERIOR, BED, CHEST, TABLE, FURNACE }

    public BlockPos origin; public Direction facing;
    public String wood; // "oak", "spruce"...: fixed when the first post goes in; null until then
    public boolean stairsRoof; // the gable of stairs instead of the flat roof (later)
    public boolean built; // he has seen it finished once (bed, chests, stations in): from then on damage is the upkeep's to mend, never a new build to weigh
    public boolean storeRoom; // a storage room behind the living room, through a doorway in the back wall: four double chests, one kind of thing each (the user 12-11: "an organized dedicated storage room"); the 7x7 starter house without it
    public static final int W = 7, D = 7, H = 3, RD = 5; // outer footprint and the inside height; RD: how much deeper the storage room makes the house
    /** What each of his house's chests is for: the living room's by the door his gear, the storage room's four one kind each. */
    public enum Sort { GEAR, VALUABLES, BLOCKS, FOOD, MISC }
    public int depth() { return storeRoom ? D + RD : D; }

    private Map<BlockPos, Role> cells; // derived, cached
    private final List<BlockPos> order = new ArrayList<>(); // every structure cell in build order
    public final Map<Item, Integer> missing = new LinkedHashMap<>(); // after a reconcile: what he lacks for the cells it skipped

    public HouseBlueprint(BlockPos origin, Direction facing) { this.origin = origin.immutable(); this.facing = facing; }

    // ---- a designed house (2026-12-11, the user: "not just from a template"): its cells come from a BuildSpec made for its site (Designer), behind the same contract: roles, the furniture's cells, reconcile, complete, the sorted chests. design null: the fixed plan below.
    public com.google.gson.JsonObject design; // the spec
    public BlockPos corner; // the turned plan's low corner in the world (y: the level his feet stand at inside)
    private LinkedHashMap<BlockPos, BlockState> want; private Map<BlockPos, String> wantRole; // world cell -> its state and what it is for, in build order
    public BlockPos sideDoor; public Direction sideFacing; // a second door the plan took on in a side wall (its lower cell, the way it opens out): its line out meets his mine's door (ClaudeLife.hbSideDoor)
    /** A designed house's material for a role changed (its roof re-done in its walls' wood): the plan follows, the house's upkeep and build swap the blocks. */
    public void setPalette(String role, String block) { if (design == null) return; boolean had = false; for (var e : design.getAsJsonArray("palette")) { var o = e.getAsJsonObject(); if (o.get("role").getAsString().equals(role)) { o.addProperty("block", block); had = true; } } if (!had) { var o = new com.google.gson.JsonObject(); o.addProperty("role", role); o.addProperty("block", block); design.getAsJsonArray("palette").add(o); } want = null; wantRole = null; invalidate(); }
    /** A designed house's material for a role (null: none named). */
    public String palette(String role) { if (design == null) return null; for (var e : design.getAsJsonArray("palette")) { var o = e.getAsJsonObject(); if (o.get("role").getAsString().equals(role)) return o.get("block").getAsString(); } return null; }
    public void addSideDoor(BlockPos p, Direction out) { sideDoor = p.immutable(); sideFacing = out; want = null; wantRole = null; invalidate(); com.claudemod.ClaudeMod.LOGGER.info("[Claude design] his house at {}: a second door at {} in its {} wall, straight out to his mine (HouseBlueprint.addSideDoor)", corner == null ? origin.toShortString() : corner.toShortString(), p.toShortString(), out.getName()); }
    public final Set<BlockPos> skip = new HashSet<>(); // cells of its plan that are something else of his (his mine's arch and walk, where the house takes in the mine's door): never the house's to set or mend
    /** Those cells are another build's: out of this plan for good. */
    public void leave(Collection<BlockPos> cells) { if (skip.addAll(cells)) { want = null; wantRole = null; invalidate(); } }
    public static HouseBlueprint designed(com.google.gson.JsonObject spec, BlockPos corner, Direction facing) {
        HouseBlueprint h = new HouseBlueprint(corner, facing); h.design = spec; h.corner = corner.immutable(); h.storeRoom = !(spec.has("name") && spec.get("name").getAsString().equals("safehouse")); // (a safehouse's chests are one store, unsorted)
        for (var e : spec.getAsJsonArray("palette")) { var o = e.getAsJsonObject(); if (o.get("role").getAsString().equals("wood")) h.wood = o.get("block").getAsString(); }
        return h;
    }
    /** A designed house's plan in the world: cell -> state, in build order (the builder's input). */
    public LinkedHashMap<BlockPos, BlockState> plan() {
        if (want != null) return want;
        LinkedHashMap<BlockPos, BlockState> w = new LinkedHashMap<>(); Map<BlockPos, String> r = new HashMap<>();
        LearnedBlueprint bp = BuildSpec.compile(design).blueprint();
        for (LearnedBlueprint.Cell c : bp.turned(bp.turnTo(facing))) { BlockPos p = corner.offset(c.at()); if (skip.contains(p)) continue; w.put(p, c.state()); r.put(p, c.how()); }
        if (sideDoor != null) { BlockState fd = null; for (var e : w.entrySet()) if ("door".equals(r.get(e.getKey())) && e.getValue().getBlock() instanceof DoorBlock) { fd = e.getValue(); break; }
            if (fd != null) { BlockPos up = sideDoor.above(); w.remove(sideDoor); r.remove(sideDoor); w.remove(up); r.remove(up);
                w.put(up, Blocks.AIR.defaultBlockState()); r.put(up, "clear"); // (cleared first, then the door: its top half's cell)
                w.put(sideDoor, fd.setValue(DoorBlock.FACING, fd.getValue(DoorBlock.FACING) == facing ? sideFacing : sideFacing.getOpposite())); r.put(sideDoor, "door"); } }
        want = w; wantRole = r; return w;
    }
    /** The footprint: x0, z0, x1, z1 (a designed house's whole plan, the fixed one's roof print). */
    public int[] box() {
        int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
        for (BlockPos p : design != null ? plan().keySet() : List.of(cell(-1, -1, 0), cell(W, depth(), 0))) { x0 = Math.min(x0, p.getX()); z0 = Math.min(z0, p.getZ()); x1 = Math.max(x1, p.getX()); z1 = Math.max(z1, p.getZ()); }
        return new int[] {x0, z0, x1, z1};
    }
    private List<BlockPos> marked(String role) { List<BlockPos> out = new ArrayList<>(); plan(); for (var e : want.entrySet()) if (wantRole.get(e.getKey()).startsWith(role)) out.add(e.getKey()); return out; }
    private static Role roleOf(String r) {
        return r.startsWith("chest") ? Role.CHEST : switch (r) { case "foundation" -> Role.FOUNDATION; case "floor" -> Role.FLOOR; case "frame" -> Role.POST; case "window" -> Role.WINDOW; case "door" -> Role.DOOR; case "roof" -> Role.ROOF; case "bed" -> Role.BED; case "table" -> Role.TABLE; case "furnace" -> Role.FURNACE; case "light", "ladder" -> Role.INTERIOR; default -> Role.WALL; };
    }
    private Map<BlockPos, Role> designedCells() {
        Map<BlockPos, Role> m = new LinkedHashMap<>(); plan();
        for (var e : want.entrySet()) { Role r = roleOf(wantRole.get(e.getKey())); m.put(e.getKey(), r);
            if (r == Role.DOOR) m.put(e.getKey().above(), Role.DOOR);
            if (r == Role.BED && e.getValue().getBlock() instanceof BedBlock) m.put(e.getKey().relative(e.getValue().getValue(BedBlock.FACING)), Role.BED); }
        for (var e : want.entrySet()) if (wantRole.get(e.getKey()).equals("floor")) for (int up = 1; up <= 6; up++) { BlockPos q = e.getKey().above(up); if (want.containsKey(q) && roleOf(wantRole.get(q)) != Role.INTERIOR) { if (roleOf(wantRole.get(q)) == Role.ROOF || roleOf(wantRole.get(q)) == Role.WALL) break; continue; } m.putIfAbsent(q, Role.INTERIOR); } // the rooms: over the floor, up to the roof
        return m;
    }

    public Direction across() { return facing.getCounterClockWise(); } // the viewer's left to right, facing the door from outside
    public Direction inward() { return facing.getOpposite(); }
    public BlockPos cell(int a, int d, int y) { return origin.relative(across(), a).relative(inward(), d).above(y); }
    public BlockPos centre() { if (design != null) { int[] b = box(); return new BlockPos((b[0] + b[2]) / 2, corner.getY(), (b[1] + b[3]) / 2); } return cell(3, 3, 0); }
    /** His front door's lower cells, left to right as he walks out (two for a pair): the side door not among them. */
    public List<BlockPos> frontDoors() {
        if (design == null) return List.of(cell(3, 0, 0));
        List<BlockPos> out = new ArrayList<>(); for (BlockPos p : marked("door")) if (!p.equals(sideDoor)) out.add(p);
        Direction left = facing.getCounterClockWise(); out.sort(Comparator.comparingInt((BlockPos p) -> -(p.getX() * left.getStepX() + p.getZ() * left.getStepZ()))); return out;
    }
    public BlockPos doorCell() { if (design != null) { List<BlockPos> d = marked("door"); return d.isEmpty() ? centre() : d.get(0); } return cell(3, 0, 0); }
    public BlockPos outside() { return design != null ? doorCell().relative(facing, 2) : cell(3, -2, 0); } // two out from the door: where "home" walks end
    public BlockPos inside() { return design != null ? doorCell().relative(facing.getOpposite()) : cell(3, 1, 0); }
    public BlockPos bedHead() { if (design != null) { BlockPos f = bedFoot(); BlockState s = plan().get(f); return s != null && s.getBlock() instanceof BedBlock ? f.relative(s.getValue(BedBlock.FACING)) : f; } return cell(1, 5, 0); }
    public BlockPos bedFoot() { if (design != null) { List<BlockPos> b = marked("bed"); return b.isEmpty() ? centre() : b.get(0); } return cell(2, 5, 0); }
    /** His chests, pair by pair in the order they go in (each pair joins into a double): the living room's by the door, then the storage room's along its side walls. */
    public List<BlockPos> chestCells() {
        if (design != null) { List<BlockPos> out = new ArrayList<>(); for (Sort s : Sort.values()) out.addAll(marked("chest:" + s.name().toLowerCase())); out.addAll(marked("chest:all")); return out; } // (gear first, then valuables, blocks, food, the rest: each kind's cells together)
        if (!storeRoom) return List.of(cell(5, 1, 0), cell(5, 2, 0));
        return List.of(cell(5, 1, 0), cell(5, 2, 0), cell(1, D, 0), cell(1, D + 1, 0), cell(1, D + 2, 0), cell(1, D + 3, 0), cell(5, D, 0), cell(5, D + 1, 0), cell(5, D + 2, 0), cell(5, D + 3, 0));
    }
    /** What the chest at p is for (null: no chest cell of a sorted house): pair 0 gear, then valuables, blocks, food, the rest. */
    public Sort sortAt(BlockPos p) {
        if (design != null) { plan(); String r = wantRole.get(p); if (r == null || !r.startsWith("chest:") || r.startsWith("chest:all")) return null; for (Sort s : Sort.values()) if (r.startsWith("chest:" + s.name().toLowerCase())) return s; return Sort.MISC; }
        if (!storeRoom) return null; int i = chestCells().indexOf(p); return i < 0 ? null : Sort.values()[i / 2]; }
    /** The first cell of the pair that takes this kind (the double chest opens from either half). */
    public BlockPos chestFor(Sort s) { if (design != null) { List<BlockPos> c = marked("chest:" + s.name().toLowerCase()); return c.isEmpty() ? null : c.get(0); } return storeRoom ? chestCells().get(s.ordinal() * 2) : null; }
    /** Every cell of the chests that take this kind. */
    public List<BlockPos> chestsFor(Sort s) { if (design != null) return marked("chest:" + s.name().toLowerCase()); BlockPos c = chestFor(s); if (c == null) return List.of(); int at = chestCells().indexOf(c); return chestCells().subList(at, at + 2); }
    /** What kind of thing a stack is, for his sorted chests. */
    public static Sort sortOf(net.minecraft.world.item.ItemStack s) {
        Item it = s.getItem(); String id = BuiltInRegistries.ITEM.getKey(it).getPath();
        if (s.isDamageableItem() || it instanceof net.minecraft.world.item.ArmorItem || it instanceof net.minecraft.world.item.BucketItem || it instanceof net.minecraft.world.item.ArrowItem || it == Items.TORCH || it == Items.SHIELD) return Sort.GEAR;
        if (id.startsWith("raw_") || id.endsWith("_ore") || id.endsWith("_ingot") || id.endsWith("_nugget") || id.contains("diamond") || id.contains("emerald") || id.contains("lapis") || id.contains("redstone") || id.contains("coal") || id.contains("quartz") || id.contains("netherite") || id.contains("ancient_debris") || id.contains("amethyst")
                || it == Items.ENDER_PEARL || it == Items.ENDER_EYE || it == Items.BLAZE_ROD || it == Items.BLAZE_POWDER || it == Items.OBSIDIAN || it == Items.GOLDEN_APPLE || it == Items.ENCHANTED_GOLDEN_APPLE || it == Items.ENCHANTED_BOOK) return Sort.VALUABLES;
        if (s.has(net.minecraft.core.component.DataComponents.FOOD) || id.endsWith("_seeds") || it == Items.WHEAT || it == Items.HAY_BLOCK || it == Items.SUGAR_CANE || it == Items.BONE_MEAL || it == Items.EGG || it == Items.SUGAR || it == Items.COCOA_BEANS) return Sort.FOOD;
        if (it instanceof net.minecraft.world.item.BlockItem bi && (bi.getBlock().defaultBlockState().isSolid() || bi.getBlock().defaultBlockState().is(BlockTags.SAPLINGS)) || id.equals("stick")) return Sort.BLOCKS;
        return Sort.MISC;
    }
    public BlockPos tableCell() { if (design != null) { List<BlockPos> t = marked("table"); return t.isEmpty() ? centre() : t.get(0); } return cell(5, 4, 0); }
    public BlockPos furnaceCell() { if (design != null) { List<BlockPos> f = marked("furnace"); return f.isEmpty() ? centre() : f.get(0); } return cell(1, 3, 0); }
    public BlockPos furnace2Cell() { if (design != null) { List<BlockPos> f = marked("furnace"); return f.size() > 1 ? f.get(1) : furnaceCell(); } return cell(1, 2, 0); }
    /** A furnace cell he fills only from a spare (every one but the first; a designed house's are all planned). */
    public boolean spareFurnace(BlockPos p) { return design == null && roleAt(p) == Role.FURNACE && !p.equals(furnaceCell()); }
    /** How far along the front (left to right) a cell is: which side wall its furniture backs onto. */
    private int aOf(BlockPos p) { return (p.getX() - origin.getX()) * across().getStepX() + (p.getZ() - origin.getZ()) * across().getStepZ(); }
    /** How far a grove spot stands off his house: a grown oak's reach (7: a fancy oak's limbs and leaves) and a free row, so no crown reaches it (the user 12-12: "planting trees a bit too close to his base"; BaseYard.canopyReach). */
    public static final int GROVE_OUT = 9;
    /** How far p is off his house's footprint, by the farther axis (0: over it). */
    public int offBox(BlockPos p) { int[] b = box(); return Math.max(Math.max(Math.max(b[0] - p.getX(), p.getX() - b[2]), Math.max(b[1] - p.getZ(), p.getZ() - b[3])), 0); }
    /** The grove: sapling spots GROVE_OUT off the side and back walls, two a side, never before the door (wood on tap by the house); y: his floor's (the planting finds the ground there). */
    public List<BlockPos> grove() {
        int[] b = box(); int y = (design != null ? corner : origin).getY(), mx = (b[0] + b[2]) / 2, mz = (b[1] + b[3]) / 2, o = GROVE_OUT; List<BlockPos> out = new ArrayList<>();
        for (Direction d : Direction.Plane.HORIZONTAL) { if (d == facing) continue;
            for (int s : new int[] {-2, 2}) out.add(switch (d) { case WEST -> new BlockPos(b[0] - o, y, mz + s); case EAST -> new BlockPos(b[2] + o, y, mz + s); case NORTH -> new BlockPos(mx + s, y, b[1] - o); default -> new BlockPos(mx + s, y, b[3] + o); }); }
        return out;
    }

    /** Every cell's role; cells outside the house are absent. Order of insertion = build order. */
    public Map<BlockPos, Role> cells() {
        if (cells != null) return cells;
        if (design != null) { cells = designedCells(); return cells; }
        Map<BlockPos, Role> m = new LinkedHashMap<>();
        final int DD = depth(); // (with the storage room: the old back wall at D-1 is the wall between the rooms, a doorway in it at a 4)
        for (int a = 0; a < W; a++) for (int d = 0; d < DD; d++) m.put(cell(a, d, -1), Role.FOUNDATION);
        m.put(cell(3, -1, -1), Role.STEP);
        for (int y = 0; y < H; y++) for (int[] c : new int[][] {{0, 0}, {W - 1, 0}, {0, D - 1}, {W - 1, D - 1}, {0, DD - 1}, {W - 1, DD - 1}}) m.put(cell(c[0], c[1], y), Role.POST);
        for (int y = 0; y < H; y++) for (int a = 0; a < W; a++) for (int d = 0; d < DD; d++) {
            boolean ring = a == 0 || a == W - 1 || d == 0 || d == DD - 1 || d == D - 1;
            if (!ring || m.containsKey(cell(a, d, y))) continue;
            boolean door = d == 0 && a == 3 && y < 2;
            boolean window = y == 1 && ((d == 3 && (a == 0 || a == W - 1)) || (a == 3 && d == DD - 1));
            boolean through = storeRoom && d == D - 1 && a == 4 && y < 2; // the doorway into the storage room: open, no door
            m.put(cell(a, d, y), door ? Role.DOOR : through ? Role.INTERIOR : window ? Role.WINDOW : Role.WALL);
        }
        for (int a = -1; a <= W; a++) for (int d = -1; d <= DD; d++) m.put(cell(a, d, H), Role.ROOF);
        for (int a = 1; a < W - 1; a++) for (int d = 1; d < DD - 1; d++) {
            if (d == D - 1) continue; // the wall between the rooms
            m.put(cell(a, d, 0), Role.INTERIOR); m.put(cell(a, d, 1), Role.INTERIOR); m.put(cell(a, d, 2), Role.INTERIOR);
        }
        m.put(bedHead(), Role.BED); m.put(bedFoot(), Role.BED);
        for (BlockPos c : chestCells()) m.put(c, Role.CHEST);
        m.put(tableCell(), Role.TABLE); m.put(furnaceCell(), Role.FURNACE); m.put(furnace2Cell(), Role.FURNACE);
        cells = m; return m;
    }
    public Role roleAt(BlockPos p) { return cells().get(p); }
    public boolean isStructure(BlockPos p) { Role r = roleAt(p); return r != null && r != Role.INTERIOR && r != Role.BED && r != Role.CHEST && r != Role.TABLE && r != Role.FURNACE; }
    public boolean touches(BlockPos p) { return roleAt(p) != null; }
    public void invalidate() { cells = null; }

    // ---- materials: named per role, one wood ---------------------------------------------------------------------------
    public Item planks() { return item(wood + "_planks", Items.OAK_PLANKS); }
    public Item log() { return item(wood + "_log", Items.OAK_LOG); }
    public Item door() { return item(wood + "_door", Items.OAK_DOOR); }
    /** The door as the front wants it: facing in, the way a player hangs it from outside. */
    BlockState hung(Block door) { return door.defaultBlockState().setValue(DoorBlock.FACING, inward()); }
    public Item fence() { return item(wood + "_fence", Items.OAK_FENCE); }
    static Item item(String id, Item dflt) { var r = BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(id)); return r.isPresent() ? r.get() : dflt; }
    /** The block a role takes, or null for roles that are air or furniture (handled by name). */
    public Item filler(Role r) {
        return switch (r) {
            case FOUNDATION, STEP -> Items.COBBLESTONE;
            case POST -> log();
            case WALL, ROOF -> planks();
            case DOOR -> door();
            case WINDOW -> fence();
            case BED -> null; case CHEST -> Items.CHEST; case TABLE -> Items.CRAFTING_TABLE; case FURNACE -> Items.FURNACE;
            default -> null;
        };
    }
    static boolean solid(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty(); }
    public boolean rightBlock(ServerLevel level, BlockPos p, Role r) {
        BlockState s = level.getBlockState(p);
        if (design != null && r != Role.FOUNDATION && r != Role.BED && r != Role.DOOR && r != Role.WINDOW && r != Role.INTERIOR) { BlockState w = plan().get(p); return w == null || PlaceAim.same(s, w); } // a designed house: the planned state (its footing, bed, door, windows and rooms by the rules below)
        if (design != null && r == Role.INTERIOR && plan().get(p) != null && s.getBlock() == plan().get(p).getBlock()) return true; // (its ladder, its lights)
        return switch (r) {
            case FOUNDATION -> solid(level, p) && !s.is(BlockTags.LOGS) && !s.is(BlockTags.LEAVES); // the ground itself counts (a villager's house sits on it); cobble fills holes
            case STEP -> true; // optional
            case POST -> s.is(BlockTags.LOGS);
            case WALL, ROOF -> s.is(BlockTags.PLANKS);
            case DOOR -> s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.FACING).getAxis() == (sideDoor != null && (p.equals(sideDoor) || p.equals(sideDoor.above())) ? sideFacing : facing).getAxis(); // hung across the front: one hung sideways opens across the doorway (live 10:01 12-10, stage 1186)
            case WINDOW -> s.isAir() || s.is(BlockTags.FENCES) || s.getBlock() instanceof StainedGlassPaneBlock || s.is(Blocks.GLASS_PANE) || s.is(Blocks.GLASS);
            case INTERIOR -> s.getCollisionShape(level, p).isEmpty() || s.is(Blocks.WALL_TORCH) || s.is(Blocks.TORCH) || s.is(BlockTags.BEDS) || s.is(Blocks.CHEST) || s.is(Blocks.CRAFTING_TABLE) || s.is(Blocks.FURNACE);
            case BED -> s.is(BlockTags.BEDS);
            case CHEST -> s.is(Blocks.CHEST);
            case TABLE -> s.is(Blocks.CRAFTING_TABLE);
            case FURNACE -> s.is(Blocks.FURNACE) || s.is(Blocks.BLAST_FURNACE);
            case FLOOR -> true;
        };
    }

    /** Is the house finished (every structure cell right, the furniture in, the door hung)? */
    public boolean complete(ServerLevel level) {
        for (var e : cells().entrySet()) { if (spareFurnace(e.getKey())) continue; if (!rightBlock(level, e.getKey(), e.getValue())) return false; }
        return true;
    }
    /** Everything the house takes, built from nothing: for pricing it (the door, bed and stations as themselves, the rest as blocks). */
    public Map<Item, Integer> bill() {
        Map<Item, Integer> m = new LinkedHashMap<>();
        if (design != null) { for (BlockState w : plan().values()) if (!w.isAir() && w.getBlock().asItem() != Items.AIR) m.merge(w.getBlock().asItem(), 1, Integer::sum); return m; }
        for (var e : cells().entrySet()) { Role r = e.getValue(); if (r == Role.FOUNDATION || r == Role.STEP || r == Role.INTERIOR || r == Role.WINDOW || r == Role.BED || spareFurnace(e.getKey())) continue;
            if (r == Role.DOOR) { if (e.getKey().equals(doorCell())) m.merge(door(), 1, Integer::sum); continue; }
            m.merge(filler(r), 1, Integer::sum); }
        m.merge(Items.WHITE_BED, 1, Integer::sum);
        return m;
    }
    /** Its shell up but for a few blocks (a design grown since he built it: World 21's chimney carried up its roof on every load, its house work waiting on his piles; a creeper's bite): his house to its yard, its own upkeep mends the rest. Rehearsal 091b9554 12-16: shellStands false all run, his yard's upkeep and his fill on leaving off. */
    public boolean shellMostly(ServerLevel level) { int n = 0, wrong = 0; for (var e : cells().entrySet()) { Role r = e.getValue(); if (r == Role.POST || r == Role.WALL || r == Role.ROOF || r == Role.DOOR) { n++; if (!rightBlock(level, e.getKey(), r)) wrong++; } } return n > 0 && wrong <= Math.max(4, n / 10); }
    private long coverAt = -1000; private String coverWhy; // (its last reading, a second old at most)
    /**
     * It shuts him in as it stands, short of its design or not: a door in its doorway, no way out of its rooms at their own heights
     * but through a door (its walls round, its floor under: nothing that walks gets in), and a block over every room column (its
     * roof over). His cover and his house; its upkeep mends the rest (a stair gone at its eave, over a wall, lets nothing in: World
     * 21's front eave). Rehearsal s1-2a37 12-18: World 21's house, walls, roof and door up, read as a design all run (its
     * chimney grown on load, short of it), "my own house out" at 06:35:32 and a nerd pole in his yard 4 from his door at 06:36:17.
     */
    public boolean coverStands(ServerLevel level) { return coverGap(level) == null; }
    /** What keeps it from shutting him in as it stands (the door gone, the cell open to past its walls, under its floor or to the sky over a room), or null: it does. */
    public String coverGap(ServerLevel level) {
        if (level.getGameTime() - coverAt < 20) return coverWhy;
        coverAt = level.getGameTime(); coverWhy = coverRead(level); return coverWhy;
    }
    private String coverRead(ServerLevel level) {
        if (!(level.getBlockState(doorCell()).getBlock() instanceof DoorBlock)) return "no door in its doorway at " + doorCell().toShortString();
        int[] b = box(); int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, top = Integer.MIN_VALUE; Deque<BlockPos> q = new ArrayDeque<>(); Set<BlockPos> seen = new HashSet<>(); Map<Long, Integer> cols = new HashMap<>();
        for (var e : cells().entrySet()) { BlockPos p = e.getKey(); lo = Math.min(lo, p.getY()); hi = Math.max(hi, p.getY()); if (e.getValue() != Role.INTERIOR) continue; top = Math.max(top, p.getY()); cols.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p.getY(), Math::max); if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() && seen.add(p)) q.add(p); }
        if (q.isEmpty()) return "no open cell in its rooms";
        while (!q.isEmpty()) { BlockPos p = q.poll();
            for (Direction d : Direction.values()) { BlockPos n = p.relative(d); if (seen.contains(n) || n.getY() > top) continue; BlockState s = level.getBlockState(n); // (over its rooms: the roof's, below)
                if (s.getBlock() instanceof DoorBlock || !s.getCollisionShape(level, n).isEmpty()) continue;
                if (n.getX() < b[0] || n.getX() > b[2] || n.getZ() < b[1] || n.getZ() > b[3] || n.getY() < lo) return "open at " + p.toShortString() + " to " + n.toShortString() + ", past its walls or under its floor";
                seen.add(n); q.add(n); } }
        for (var c : cols.entrySet()) { int x = BlockPos.getX(c.getKey()), z = BlockPos.getZ(c.getKey()), y0 = c.getValue(); boolean over = false; for (int y = y0 + 1; y <= hi && !over; y++) { BlockPos r = new BlockPos(x, y, z); over = !level.getBlockState(r).getCollisionShape(level, r).isEmpty(); } if (!over) return "open to the sky over its room at " + x + ", " + y0 + ", " + z; } // (over each column of its rooms from that column's own top: World 21's ridge under its grown chimney's cells, stage 2247)
        return null;
    }
    public boolean shellStands(ServerLevel level) {
        for (var e : cells().entrySet()) { Role r = e.getValue(); if ((r == Role.POST || r == Role.WALL || r == Role.ROOF || r == Role.DOOR) && !rightBlock(level, e.getKey(), r)) return false; }
        return true;
    }

    /**
     * The tasks for what is wrong, in build order. {@code have} gives the count of an item he carries (chests included);
     * a Place goes out only when he has the block, the rest is counted into {@link #missing}. {@code protectedCell} says
     * which cells are theirs (never touched). At most {@code max} tasks.
     */
    public List<Task> reconcile(ServerLevel level, ToIntFunction<Item> have, java.util.function.Predicate<BlockPos> protectedCell, int max) {
        List<Task> out = new ArrayList<>(); missing.clear();
        Map<Item, Integer> budget = new HashMap<>();
        if (design != null) { // a designed house: every cell that isn't as planned, in plan order: the wrong block out, the planned state in (by a real click: PlaceAim), from what he has; what he lacks counted
            for (var e : plan().entrySet()) { if (out.size() >= max) break; BlockPos p = e.getKey(); Role r = cells().get(p); if (r == null || protectedCell.test(p) || rightBlock(level, p, r)) continue;
                BlockState w = e.getValue(), now = level.getBlockState(p); Item it = w.getBlock().asItem();
                if (r == Role.BED) { it = null; for (Item b : BuiltInRegistries.ITEM) if (b instanceof BedItem && have.applyAsInt(b) > 0) { it = b; break; } if (it == null) { missing.merge(Items.WHITE_BED, 1, Integer::sum); continue; } w = ((net.minecraft.world.item.BlockItem) it).getBlock().defaultBlockState().setValue(BedBlock.FACING, w.getValue(BedBlock.FACING)).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT); }
                if (it == Items.AIR) continue;
                int left = budget.computeIfAbsent(it, have::applyAsInt); if (left <= 0) { missing.merge(it, 1, Integer::sum); continue; } budget.put(it, left - 1);
                if (!now.isAir() && !now.canBeReplaced()) out.add(new Task.Break(p));
                if (r == Role.DOOR && !(level.getBlockState(p.above()).getBlock() instanceof DoorBlock) && !level.getBlockState(p.above()).canBeReplaced()) out.add(new Task.Break(p.above())); // (a door cut into a standing wall: its top half's block out too)
                out.add(new Task.Place(p, it, null, w)); }
            for (var e : cells().entrySet()) { if (out.size() >= max) break; if (e.getValue() == Role.INTERIOR && !protectedCell.test(e.getKey()) && !rightBlock(level, e.getKey(), Role.INTERIOR)) out.add(new Task.Break(e.getKey())); }
            return out; }
        java.util.function.BiFunction<BlockPos, Item, Boolean> place = (p, it) -> {
            int left = budget.computeIfAbsent(it, have::applyAsInt);
            if (left <= 0) { missing.merge(it, 1, Integer::sum); return false; }
            budget.put(it, left - 1);
            if (!level.getBlockState(p).isAir() && !level.getBlockState(p).canBeReplaced()) out.add(new Task.Break(p)); // the wrong block out first (dirt in a wall, a stray cobble, a peony: no collision, still no place there, live 22:59 11-04)
            out.add(new Task.Place(p, it));
            return true;
        };
        Role[] stages = {Role.FOUNDATION, Role.POST, Role.WALL, Role.DOOR, Role.STEP, Role.ROOF, Role.WINDOW, Role.INTERIOR, Role.BED, Role.CHEST, Role.TABLE, Role.FURNACE};
        for (Role stage : stages) {
            for (var e : cells().entrySet()) {
                if (out.size() >= max) return out;
                BlockPos p = e.getKey(); Role r = e.getValue();
                if (r != stage || protectedCell.test(p) || rightBlock(level, p, r)) continue;
                switch (r) {
                    case FOUNDATION -> { // a hole under the ring or the floor: cobble, stacked up from the first solid block (a slope), at most two deep
                        int depth = 0; while (depth < 2 && !solid(level, p.below(depth + 1))) depth++;
                        for (int k = depth; k >= 0 && out.size() < max; k--) if (!solid(level, p.below(k))) { if (!place.apply(p.below(k), Items.COBBLESTONE)) break; }
                    }
                    case STEP -> { if (!solid(level, p) && solid(level, p.below()) && level.getBlockState(p).canBeReplaced()) {} } // optional: only when the ground outside is a block lower (left out of v1)
                    case POST, WALL, ROOF -> place.apply(p, filler(r));
                    case DOOR -> { if (p.equals(cell(3, 0, 0)) && level.getBlockState(p).getBlock() instanceof DoorBlock wrong) { out.add(new Task.Break(p)); out.add(new Task.Pickup(60)); out.add(new Task.Place(p, wrong.asItem(), null, hung(wrong))); } /* hung the wrong way: that same door down and up again, the way a player rehangs one (no spare needed) */
                        else if (p.equals(cell(3, 0, 0))) { BlockState s = level.getBlockState(p); if (!s.isAir() && !(s.getBlock() instanceof DoorBlock)) out.add(new Task.Break(p)); BlockState s1 = level.getBlockState(p.above()); if (!s1.isAir() && !(s1.getBlock() instanceof DoorBlock)) out.add(new Task.Break(p.above())); if (place.apply(p, door())) out.set(out.size() - 1, new Task.Place(p, door(), null, hung(((net.minecraft.world.item.BlockItem) door()).getBlock()))); } } // (the lower half: the game sets both; hung facing in, so it swings clear of the doorway: placed the way he happened to look it came out sideways, live 10:01 12-10)
                    case WINDOW -> { BlockState s = level.getBlockState(p); if (!s.isAir() && !rightBlock(level, p, r)) out.add(new Task.Break(p)); else if (s.isAir() && have.applyAsInt(fence()) > 0) place.apply(p, fence()); } // an open gap until he has fences or panes
                    case INTERIOR -> { if (!rightBlock(level, p, r)) out.add(new Task.Break(p)); } // nothing in the middle of the room
                    case BED -> { if (p.equals(bedFoot())) { Item bed = null; for (Item it : BuiltInRegistries.ITEM) if (it instanceof BedItem && have.applyAsInt(it) > 0) { bed = it; break; } if (bed == null) missing.merge(Items.WHITE_BED, 1, Integer::sum); else { if (solid(level, p) || solid(level, bedHead())) { out.add(new Task.Break(p)); out.add(new Task.Break(bedHead())); } if (place.apply(p, bed)) out.set(out.size() - 1, new Task.Place(p, bed, across().getOpposite())); } } /* the head the blueprint's way, into the corner (with no facing doPlace ran it to the first free cell: the wrong way in a house facing south, and the head's cell never read right) */
                        else if (p.equals(bedHead()) && level.getBlockState(bedFoot()).is(BlockTags.BEDS)) out.add(new Task.Break(bedFoot())); } // a bed on the foot's cell with its head the wrong way: up, and down again the right way
                    case CHEST, TABLE, FURNACE -> { if (spareFurnace(p) && (!rightBlock(level, furnaceCell(), Role.FURNACE) || budget.getOrDefault(Items.FURNACE, have.applyAsInt(Items.FURNACE)) < 1)) continue; /* a second furnace only from a spare, and only once the first is in its own cell; never waited for (the spare's cell comes first in the plan's order: his one furnace went into it, the first's cell then wanted another, and "obtain furnace" answered "there's already a furnace": round in circles, stage 2050) */ if (solid(level, p) && !rightBlock(level, p, r)) out.add(new Task.Break(p)); if (place.apply(p, filler(r)) && r != Role.TABLE) out.set(out.size() - 1, new Task.Place(p, filler(r), aOf(p) > 3 ? across().getOpposite() : across())); /* a chest's or furnace's front toward the room: off the wall it backs onto (the living room's chests on the right wall, its furnace on the left; the storage room's chests down both) */ }
                    default -> {}
                }
            }
            if (!out.isEmpty() && (stage == Role.FOUNDATION || stage == Role.POST || stage == Role.WALL || stage == Role.ROOF)) return out; // one stage at a time: a partial build reads as a house going up, and each course has something to stand on
        }
        // lanterns: inside on the back wall over the bed and beside the door, outside either side of the door, only where it's dark
        if (out.size() < max) for (BlockPos[] t : new BlockPos[][] {{cell(3, 5, 1), cell(3, 6, 1)}, {cell(2, 1, 1), cell(2, 0, 1)}, {cell(2, -1, 1), cell(2, 0, 1)}, {cell(4, -1, 1), cell(4, 0, 1)}, {cell(2, D + 3, 1), cell(2, D + 4, 1)}}) {
            BlockPos at = t[0], wall = t[1];
            if (!storeRoom && at.equals(cell(2, D + 3, 1))) continue; // (the storage room's lantern, on its back wall: only a house with the room)
            if (!level.getBlockState(at).isAir() || !solid(level, wall) || level.getBrightness(LightLayer.BLOCK, at) >= 8) continue;
            if (have.applyAsInt(Items.TORCH) <= 0) { missing.merge(Items.TORCH, 1, Integer::sum); break; }
            Direction toWall = Direction.getNearest(wall.getX() - at.getX(), 0, wall.getZ() - at.getZ());
            out.add(new Task.WallTorch(at, toWall));
        }
        return out;
    }

    /** The stage the house is at, for the log and the planner: foundation, frame, walls, door, roof, inside, done. */
    public String stage(ServerLevel level) {
        if (design != null) { for (Role r : new Role[] {Role.FLOOR, Role.POST, Role.WALL, Role.DOOR, Role.ROOF, Role.WINDOW, Role.BED, Role.CHEST, Role.TABLE, Role.FURNACE}) { int n = 0; for (var e : cells().entrySet()) if (e.getValue() == r && !rightBlock(level, e.getKey(), r)) n++; if (n > 0) return (r == Role.BED || r == Role.CHEST || r == Role.TABLE || r == Role.FURNACE ? "furnishing (" + r.name().toLowerCase() + ")" : r.name().toLowerCase() + "s (" + n + " to go)"); } return "done"; }
        int holes = 0; for (var e : cells().entrySet()) if (e.getValue() == Role.FOUNDATION && !rightBlock(level, e.getKey(), Role.FOUNDATION)) holes++;
        if (holes > 0) return "foundation (" + holes + " to fill)";
        for (Role r : new Role[] {Role.POST, Role.WALL, Role.DOOR, Role.ROOF}) { int n = 0; for (var e : cells().entrySet()) if (e.getValue() == r && !rightBlock(level, e.getKey(), r)) n++; if (n > 0) return r.name().toLowerCase() + "s (" + n + " to go)"; }
        for (Role r : new Role[] {Role.BED, Role.CHEST, Role.TABLE, Role.FURNACE}) for (var e : cells().entrySet()) if (e.getValue() == r && !spareFurnace(e.getKey()) && !rightBlock(level, e.getKey(), r)) return "furnishing (" + r.name().toLowerCase() + ")";
        return "done";
    }

    // ---- the site ------------------------------------------------------------------------------------------------------
    /** Does this origin and facing fit: level ground under the 9x9 roof print (within -2..0 of the floor), no water or lava near, no trunk in the walls' way. */
    public static boolean fits(ServerLevel level, BlockPos origin, Direction facing) { return fits(level, origin, facing, false); }
    public static boolean fits(ServerLevel level, BlockPos origin, Direction facing, boolean storeRoom) {
        HouseBlueprint h = new HouseBlueprint(origin, facing); h.storeRoom = storeRoom;
        int y0 = origin.getY();
        for (int a = -1; a <= W; a++) for (int d = -1; d <= h.depth(); d++) {
            BlockPos c = h.cell(a, d, 0);
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, c.getX(), c.getZ()); // the first air above the ground
            if (top > y0 || top < y0 - 2) return false; // a hill inside the print, or a drop deeper than a two-block foundation
            for (int y = -3; y <= H + 1; y++) if (!level.getFluidState(c.above(y)).isEmpty()) return false;
            for (int y = 0; y <= H + 1; y++) { BlockState s = level.getBlockState(c.above(y)); if (s.is(BlockTags.LOGS) && a >= 0 && a < W && d >= 0 && d < h.depth()) return false; }
        }
        for (BlockPos mid : storeRoom ? List.of(h.centre(), h.cell(3, D + 2, 0)) : List.of(h.centre()))
            for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) { BlockPos c = mid.offset(dx, 0, dz); for (int y = -2; y <= 1; y++) if (!level.getFluidState(c.above(y)).isEmpty()) return false; }
        return true;
    }

    // ---- NBT -----------------------------------------------------------------------------------------------------------
    public CompoundTag toNbt() {
        CompoundTag t = new CompoundTag();
        t.putInt("x", origin.getX()); t.putInt("y", origin.getY()); t.putInt("z", origin.getZ()); t.putString("facing", facing.getName());
        if (wood != null) t.putString("wood", wood); t.putBoolean("stairsRoof", stairsRoof); t.putBoolean("storeRoom", storeRoom); t.putBoolean("built", built);
        if (design != null) t.putString("design", design.toString());
        if (!skip.isEmpty()) t.putLongArray("skip", skip.stream().mapToLong(BlockPos::asLong).toArray());
        if (sideDoor != null) { t.putLong("sideDoor", sideDoor.asLong()); t.putString("sideFacing", sideFacing.getName()); }
        return t;
    }
    public static HouseBlueprint fromNbt(CompoundTag t) {
        Direction f = Direction.byName(t.getString("facing")); if (f == null || f.getAxis().isVertical()) f = Direction.NORTH;
        HouseBlueprint h = new HouseBlueprint(new BlockPos(t.getInt("x"), t.getInt("y"), t.getInt("z")), f);
        if (t.contains("design")) { try { h.design = com.google.gson.JsonParser.parseString(t.getString("design")).getAsJsonObject(); h.corner = h.origin; if (Designer.upgrade(h.design)) com.claudemod.ClaudeMod.LOGGER.info("[Claude life] his house's design at {}: its chimney carried up the roof to clear the ridge, no stub at the eave (Designer.upgrade)", h.origin.toShortString()); } catch (RuntimeException e) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude life] his house's design doesn't read back ({}): the fixed plan at its spot", e.toString()); } }
        for (long l : t.getLongArray("skip")) h.skip.add(BlockPos.of(l));
        if (t.contains("sideDoor")) { Direction sf = Direction.byName(t.getString("sideFacing")); if (sf != null && sf.getAxis().isHorizontal()) { h.sideDoor = BlockPos.of(t.getLong("sideDoor")); h.sideFacing = sf; } }
        if (t.contains("wood")) h.wood = t.getString("wood"); h.stairsRoof = t.getBoolean("stairsRoof"); h.storeRoom = t.getBoolean("storeRoom"); h.built = t.getBoolean("built"); // (a house saved before the room: the starter house it was)
        return h;
    }
    @Override public String toString() { if (design != null) { int[] b = box(); return "house (designed: " + (design.has("name") ? design.get("name").getAsString() : "house") + ", " + (b[2] - b[0] + 1) + "x" + (b[3] - b[1] + 1) + ") at " + corner.toShortString() + " facing " + facing.getName() + (wood == null ? "" : ", " + wood); }
        return "house at " + origin.toShortString() + " facing " + facing.getName() + (wood == null ? "" : ", " + wood) + (storeRoom ? ", with a storage room" : ""); }
}
