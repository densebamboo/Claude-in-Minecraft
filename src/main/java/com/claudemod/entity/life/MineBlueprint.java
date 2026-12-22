package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * His mine as one blueprint: the plan and the record in the same object. A list of segments (stairs down, flat runs, width-wide
 * landings that turn, and side branches) from an entrance; from it every cell has a role: WALK (air inside the shape) or shell
 * (FLOOR, WALL, CEILING: solid). The user's rule, verbatim: "Follow the width of the path you started, if you're exposed wall
 * it off, if the ceiling is missing build it, if the floor is missing build it. If you can't continue the staircase down build
 * a straight tunnel until you can." Floor, ceiling and walls get patched; air within the shape doesn't; ore in the shell is mined
 * and refilled; the cave beside it gets a wall, never a seal. The face is the last row: nothing is traced from the world.
 */
public final class MineBlueprint {
    public enum Kind { STAIRS, FLAT, TURN, BRANCH, RUN } // RUN: a second tunnel at an ore's level off the first (tunnel-sized, its own pairs), off the main line like a branch: never the face
    public enum Role { WALK, FLOOR, WALL, CEILING }

    public static final class Segment {
        public Kind kind; public BlockPos start; public Direction dir; public int n; public Direction turnTo; // start: feet of the first row, column 0
        public Segment(Kind kind, BlockPos start, Direction dir, int n, Direction turnTo) { this.kind = kind; this.start = start.immutable(); this.dir = dir; this.n = n; this.turnTo = turnTo; }
    }

    /** One row of the mine: its feet cells (column 0 first), how tall it is, and which segment it belongs to. */
    public record Row(BlockPos[] feet, int height, int segment, int index, Direction dir) {
        public BlockPos first() { return feet[0]; }
    }

    public BlockPos entrance;
    public int width = 2, height = 3, torchEvery = 6, targetY = Integer.MIN_VALUE, branchEvery = 4, branchLength = 16;
    public String torchSide = "right";
    public final List<Segment> segments = new ArrayList<>();
    public final List<BlockPos> dangers = new ArrayList<>(); // where his mine stood open to a cave he died by, or a spawner near it (ClaudeLife.noteMineDeath): no new branch runs at one
    private List<Row> rows; private Map<BlockPos, Role> roles; private Map<BlockPos, Integer> rowOf; // derived from the segments
    private Set<BlockPos> kept; private Map<Integer, List<BlockPos>> bends; // ore his pick can't take, left in the wall for later; the cells the row bends round it by (the user: "go round it")
    public java.util.function.Predicate<BlockPos> inUse; // what somebody built and uses (ClaudeLife.inUse, set by the caller as pastPick is): no rock to a row, no hole to its walls; null: none
    private boolean inUse(BlockPos p) { return inUse != null && inUse.test(p); }
    public java.util.function.Predicate<BlockPos> pastPick; // ore there needs a better pick than he carries (set by the caller, as keepOut; null: none)
    public Set<BlockPos> kept() { if (kept == null) kept = new HashSet<>(); return kept; } // (lazy: a field added live starts null)

    public MineBlueprint() {}
    public MineBlueprint(BlockPos entrance, Direction dir, int width, int height) { this.entrance = entrance.immutable(); this.width = Math.max(1, Math.min(5, width)); this.height = Math.max(2, Math.min(4, height)); segments.add(new Segment(Kind.STAIRS, entrance, dir, 0, null)); }

    public boolean isEmpty() { return segments.isEmpty() || rows().isEmpty(); }
    public void invalidate() { rows = null; roles = null; rowOf = null; slotCells = null; slotWalls = null; bends = null; }

    // ---- geometry -----------------------------------------------------------------------------------------------
    static Direction right(Direction dir) { return dir.getClockWise(); }

    /** The main line's last segment (branches are side segments: they never move the cursor). */
    public Segment lastMain() { for (int i = segments.size() - 1; i >= 0; i--) if (segments.get(i).kind != Kind.BRANCH && segments.get(i).kind != Kind.RUN) return segments.get(i); return null; }

    /** Where the main line ends: the feet cell (column 0) of its last row, and the direction it points; null for an empty blueprint. */
    public BlockPos exit() {
        Segment s = lastMain(); if (s == null) return null;
        return switch (s.kind) {
            case STAIRS -> s.n == 0 ? s.start.relative(s.dir, -1).above() : s.start.relative(s.dir, s.n - 1).below(s.n - 1); // (a fresh, undug stairs segment: the cursor is one step before its start)
            case FLAT -> s.n == 0 ? s.start.relative(s.dir, -1) : s.start.relative(s.dir, s.n - 1);
            case TURN -> s.turnTo == right(s.dir) ? s.start.relative(s.dir, width - 1).relative(right(s.dir), width - 1) : s.start.relative(s.dir, width - 1);
            default -> null;
        };
    }
    public Direction exitDir() { Segment s = lastMain(); if (s == null) return null; return s.kind == Kind.TURN ? s.turnTo : s.dir; }
    /** The feet cell the next row would start at (column 0) for a flat or a stairs continuation. */
    public BlockPos nextStart(boolean down) {
        Segment s = lastMain(); BlockPos e = exit(); Direction d = exitDir();
        if (s.kind == Kind.TURN) { // the landing's outer column, shifted one cell in the new direction, so the new rows are contiguous and never offset
            BlockPos st = s.turnTo == right(s.dir) ? s.start.relative(s.dir, width - 1).relative(right(s.dir), width) : s.start.relative(s.turnTo);
            return down ? st.below() : st;
        }
        return down ? e.relative(d).below() : e.relative(d);
    }
    public BlockPos face() { BlockPos e = exit(); return e == null ? null : e.immutable(); }

    /** All rows in walking order (branches after the main row they leave from). */
    public List<Row> rows() {
        if (rows != null) return rows;
        List<Row> out = new ArrayList<>();
        for (int si = 0; si < segments.size(); si++) {
            Segment s = segments.get(si);
            int h = s.kind == Kind.BRANCH ? Math.min(height, 2) : s.kind == Kind.FLAT || s.kind == Kind.RUN ? Math.min(height, 3) : height, w = s.kind == Kind.BRANCH ? 1 : width; // the user: branches 2 high, the tunnel they come off 3; the stairs and the landing keep their height (headroom stepping down)
            Direction r = right(s.dir);
            if (s.kind == Kind.TURN) {
                for (int i = 0; i < width; i++) { BlockPos[] feet = new BlockPos[width]; for (int j = 0; j < width; j++) feet[j] = s.start.relative(s.dir, i).relative(r, j).immutable(); out.add(new Row(feet, h, si, i, s.dir)); }
                continue;
            }
            for (int k = 0; k < s.n; k++) {
                BlockPos f0 = s.kind == Kind.STAIRS ? s.start.relative(s.dir, k).below(k) : s.start.relative(s.dir, k);
                BlockPos[] feet = new BlockPos[w]; for (int j = 0; j < w; j++) feet[j] = f0.relative(r, j).immutable();
                out.add(new Row(feet, h, si, k, s.dir));
            }
        }
        rows = out; return out;
    }

    /** The step risers of his main line: the floor block a stairs row stands on where the next row is a step down straight on (a stair block there walks up with no jump), with the way up. */
    public Map<BlockPos, Direction> risers() {
        Map<BlockPos, Direction> out = new java.util.LinkedHashMap<>(); List<Row> rs = rows();
        for (int i = 0; i + 1 < rs.size(); i++) { Row a = rs.get(i), b = rs.get(i + 1);
            if (segments.get(a.segment()).kind != Kind.STAIRS || !b.first().equals(a.first().relative(a.dir()).below())) continue;
            for (BlockPos f : a.feet()) out.put(f.below().immutable(), a.dir().getOpposite()); }
        return out;
    }

    /** Every cell's role; cells outside the shape and its shell are absent. */
    public Map<BlockPos, Role> roles() {
        if (roles != null) return roles;
        Map<BlockPos, Role> m = new HashMap<>(); Map<BlockPos, Integer> ro = new HashMap<>();
        List<Row> rs = rows();
        for (int i = 0; i < rs.size(); i++) for (BlockPos f : rs.get(i).feet()) for (int y = 0; y < rs.get(i).height(); y++) { m.put(f.above(y), Role.WALK); ro.putIfAbsent(f.above(y), i); }
        Map<Integer, List<BlockPos>> bd = new HashMap<>();
        if (!kept().isEmpty()) { // ore he can't take stays wall; a row with no 2-high way past it bends round it, 3 cells to one side (the row before, its own, the row after)
            for (BlockPos k : kept) if (m.get(k) == Role.WALK) m.remove(k);
            for (int i = 0; i < rs.size(); i++) { Row row = rs.get(i); boolean blocked = true;
                for (BlockPos f : row.feet()) if (!kept.contains(f) && !kept.contains(f.above())) blocked = false;
                if (!blocked) continue;
                for (Direction side : new Direction[] {right(row.dir()), right(row.dir()).getOpposite()}) {
                    BlockPos edge = side == right(row.dir()) ? row.feet()[row.feet().length - 1] : row.feet()[0]; List<BlockPos> cells = new ArrayList<>(); boolean ok = true;
                    for (int d = -1; d <= 1 && ok; d++) for (int y = 0; y < Math.min(row.height(), 2); y++) { BlockPos c = edge.relative(row.dir(), d).relative(side).above(y); if (kept.contains(c)) ok = false; else cells.add(c.immutable()); }
                    if (!ok) continue;
                    for (BlockPos c : cells) if (m.get(c) != Role.WALK) { m.put(c, Role.WALK); ro.putIfAbsent(c, i); bd.computeIfAbsent(i, k0 -> new ArrayList<>()).add(c); }
                    break;
                }
            }
        }
        for (BlockPos p : m.keySet().toArray(new BlockPos[0])) { if (m.get(p) != Role.WALK) continue;
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (m.get(q) == Role.WALK) continue;
                Role want = d == Direction.DOWN ? Role.FLOOR : d == Direction.UP ? Role.CEILING : Role.WALL;
                Role have = m.get(q);
                if (have == null || (want == Role.FLOOR) || (want == Role.CEILING && have == Role.WALL)) m.put(q, want); // floor beats ceiling beats wall (a riser is a floor first)
            }
        }
        if (!rs.isEmpty() && !segments.isEmpty()) { // the doorway: the cells just outside the top step are the way in, never shell (the user broke them out and he kept walling his own entrance shut)
            Row top = rs.get(0); Direction back = segments.get(0).dir.getOpposite();
            for (BlockPos f : top.feet()) for (int y = 0; y < top.height(); y++) m.remove(f.relative(back).above(y));
        }
        roles = m; rowOf = ro; bends = bd; return m;
    }
    public Role roleAt(BlockPos p) { return roles().get(p); }
    public boolean isWalk(BlockPos p) { return roleAt(p) == Role.WALK; }
    public boolean isShell(BlockPos p) { Role r = roleAt(p); return r != null && r != Role.WALK; }
    public boolean touches(BlockPos p) { return roleAt(p) != null; }
    /** The row a walk cell belongs to, or -1. */
    public int rowOf(BlockPos p) { roles(); Integer i = rowOf.get(p); return i == null ? -1 : i; }
    // ---- torches: the blueprint's own slots ---------------------------------------------------------------------------
    private Map<Integer, BlockPos> slotCells; private Map<BlockPos, Direction> slotWalls; private String slotKey; // derived from the segments (and the spacing and side), like the rows
    /**
     * The torch slots, row index -> the cell its torch goes in (the user, world 14: "his torch placement going down the stairs could be more uniform"). Every torchEvery rows of
     * the main line, counted along the whole line (stairs, landing and flat are one count, so the spacing carries on across a landing; the count per segment restarted at each one);
     * a branch or a second tunnel counts its own rows. One above the row's floor on the torch side (a branch: its right); a landing row whose torch side is the way on gets its end
     * wall. The tunnel his branches come off has none: its torches are the ones over the mouths. Fixed by the plan, never by the world: a slot's missing wall is patched, then its torch.
     */
    public Map<Integer, BlockPos> torchSlots() {
        String key = torchEvery + torchSide;
        if (slotCells != null && key.equals(slotKey)) return slotCells;
        Map<Integer, BlockPos> cells = new HashMap<>(); Map<BlockPos, Direction> walls = new HashMap<>();
        List<Row> rs = rows(); roles();
        Set<Integer> mouthSegs = new java.util.HashSet<>();
        for (Segment s2 : segments) if (s2.kind == Kind.BRANCH) { int ri = rowOf(s2.start.relative(s2.dir.getOpposite())); if (ri >= 0) mouthSegs.add(rs.get(ri).segment()); }
        int mainOrd = 0;
        for (int i = 0; i < rs.size(); i++) {
            Row row = rs.get(i); Segment seg = segments.get(row.segment());
            boolean own = seg.kind == Kind.BRANCH || seg.kind == Kind.RUN;
            int ord = own ? row.index() : mainOrd++;
            if (torchEvery <= 0 || row.height() < 2 || ord % torchEvery != torchEvery / 2) continue;
            if (seg.kind != Kind.BRANCH && mouthSegs.contains(row.segment())) continue; // (only the tunnel the branches come off lights by its mouths)
            boolean rightSide = !"left".equals(torchSide) || seg.kind == Kind.BRANCH;
            BlockPos cell = (rightSide ? row.feet()[row.feet().length - 1] : row.feet()[0]).above(1).immutable();
            Direction wallDir = rightSide ? right(row.dir()) : right(row.dir()).getOpposite();
            if (!isShell(cell.relative(wallDir))) wallDir = row.dir(); // (the landing row a turn to the torch side leaves from: its end wall)
            if (!isWalk(cell) || !isShell(cell.relative(wallDir))) continue;
            cells.put(i, cell); walls.put(cell, wallDir);
        }
        slotCells = cells; slotWalls = walls; slotKey = key; return cells;
    }
    public boolean isTorchSlot(BlockPos cell) { torchSlots(); return slotWalls.containsKey(cell); }
    /** The wall a slot's torch hangs on (null: no slot there). */
    public Direction slotWall(BlockPos cell) { torchSlots(); return slotWalls.get(cell); }
    /** The wall block a slot's torch hangs on. */
    public boolean isSlotWall(BlockPos p) { torchSlots(); for (Map.Entry<BlockPos, Direction> e : slotWalls.entrySet()) if (e.getKey().relative(e.getValue()).equals(p)) return true; return false; }
    /** A torch already in this slot: in its cell, or a block above or below it (where the old eye-level guess put them). Extra torches anywhere else are left as they are. */
    public static boolean slotLit(ServerLevel level, BlockPos cell) { for (int dy = -1; dy <= 1; dy++) { BlockState s = level.getBlockState(cell.above(dy)); if (s.is(Blocks.WALL_TORCH) || s.is(Blocks.TORCH)) return true; } return false; }
    /** The cell on the surface two out from the doorway: where "out of the mine" ends. */
    public BlockPos outside() { return entrance.relative(segments.get(0).dir, -2); }
    /** His mine's way in: the doorway and the cell before it (the outside), a column either side of the door too, from the floor to the
     *  roof's height. Kept clear: no station goes down there, and one of his own standing there is taken up when he goes in. */
    public boolean isWayIn(BlockPos p) {
        if (entrance == null || segments.isEmpty()) return false;
        Direction d = segments.get(0).dir, r = right(d); int ox = p.getX() - entrance.getX(), oz = p.getZ() - entrance.getZ(), dy = p.getY() - entrance.getY();
        int along = ox * d.getStepX() + oz * d.getStepZ(), side = ox * r.getStepX() + oz * r.getStepZ();
        return (along == -1 || along == -2) && side >= -1 && side <= width && dy >= -1 && dy < height && roleAt(p) == null;
    }
    /** The way in's cells (with its floor or without). */
    public List<BlockPos> wayInCells(boolean floor) {
        List<BlockPos> out = new ArrayList<>(); if (entrance == null || segments.isEmpty()) return out;
        Direction d = segments.get(0).dir, r = right(d);
        for (int a = 1; a <= 2; a++) for (int s = -1; s <= width; s++) for (int y = floor ? -1 : 0; y < height; y++) { BlockPos q = entrance.relative(d, -a).relative(r, s).above(y); if (roleAt(q) == null) out.add(q.immutable()); }
        return out;
    }
    public BlockPos rowCell(int i) { List<Row> rs = rows(); return i < 0 || i >= rs.size() ? null : rs.get(i).first(); }
    public int nearestRow(BlockPos feet) {
        int r = rowOf(feet); if (r >= 0) return r;
        List<Row> rs = rows(); if (rs.isEmpty()) return -1;
        double bd = Double.MAX_VALUE; int bi = -1;
        for (int i = 0; i < rs.size(); i++) { if (segments.get(rs.get(i).segment()).kind == Kind.BRANCH) continue; double d = rs.get(i).first().distSqr(feet); if (d < bd) { bd = d; bi = i; } }
        return bi;
    }

    // ---- building ----------------------------------------------------------------------------------------------------
    /** A block he put there (a patch, a station), not rock the mine never cut. */
    static boolean placed(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE) || s.is(net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE) || s.is(net.minecraft.tags.BlockTags.PLANKS) || s.hasBlockEntity() || s.is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) || s.getBlock() instanceof net.minecraft.world.level.block.FallingBlock; // (gravel or sand that fell into a dug row is not rock the mine never cut)
    }
    static boolean passable(ServerLevel level, BlockPos p) { return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty(); }
    public static boolean solid(ServerLevel level, BlockPos p) { return !level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty(); }
    public static boolean ore(BlockState s) { return s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES); }
    /** A structure's fixture that is no wall, floor or roof of his: a rail, a fence, a cobweb (a mineshaft's, where his mine runs through one). */
    static boolean fixture(BlockState s) { return s.getBlock() instanceof net.minecraft.world.level.block.BaseRailBlock || s.getBlock() instanceof net.minecraft.world.level.block.FenceBlock || s.is(net.minecraft.world.level.block.Blocks.COBWEB); }
    static Item filler(BlockPos p) { return p.getY() < 0 ? Items.COBBLED_DEEPSLATE : Items.COBBLESTONE; }
    /** The arch (his mine's shell above the ground at the entrance) is built of one block only (the user): cobblestone, then deepslate once the mine reaches the diamond level, for what goes in new; his cobblestone or cobbled deepslate already in it stays (reconcile). */
    public boolean isArch(BlockPos q) { return entrance != null && q.getY() >= entrance.getY() && roleAt(q) != null && roleAt(q) != Role.WALK; }
    public Item archBlock() { for (Row r : rows()) if (r.first().getY() <= -50) return Items.COBBLED_DEEPSLATE; return Items.COBBLESTONE; }

    /** The lowest feet y his mine works at: the world's floor + 6, y -58 in the overworld (the user: "he should stop at -58"; the bedrock lies from the floor to 4 up, -64 to -60). Rows under it are off his plan (dugMainRows), no step goes under it and no row goes on from under it. */
    public static int floorY(ServerLevel level) { return floorForTest != null ? floorForTest : level.getMinBuildHeight() + 6; }
    /** (tests) the floor where a stage's own mine lies: the test arena's ground is the world's bottom, so a mine dug from it has every row under -58 (stage 1229 and the others on nightMine, red since this floor came in, bc9a0263 12-12); cleared by each stage's reset. */
    public static Integer floorForTest;

    /** Can the stairs go on down from the cursor? The next step needs rock under it (a drop or a cave below means a flat run first). */
    public boolean canStepDown(ServerLevel level) {
        BlockPos s = nextStart(true);
        if (s == null) return false;
        if (s.getY() < floorY(level)) return false; // his mine's floor: no step under -58, a flat run at this level (live 15:31 12-12 World 20: stairs to -60 where no bedrock lay in their walkway, then a flat on at -60 in the specks; stage 2308)
        { Direction side = exitDir().getClockWise(); for (int w = 0; w < width; w++) if (level.getBlockState(s.relative(side, w).below()).is(net.minecraft.world.level.block.Blocks.BEDROCK)) return false; } // bedrock in the next step's floor: no step down onto it, a flat run at this level (its floor only: the bedrock zone is floorY's, and a look 2 down kept him at -57 over bedrock at -60, a third of the steps to the diamond level -58) (live 13:52 12-12 World 20: the stairs went on to -62 and his upkeep looped on the bedrock in their cells; stage 2303)
        if (solid(level, s.below()) && level.getBlockState(s.below()).isSolid()) return true;
        if (!level.getFluidState(s.below()).isEmpty() || !level.getFluidState(s.below(2)).isEmpty()) return false; // water or lava under the step: level across it
        return solid(level, s.below(2)); // one missing block under the step (a pocket, a loose block): down anyway, the floor patch fills it; a cave two or more deep is what a flat run is for (he went straight at four spots of his stairs to diamonds with rock a block further down)
    }

    /** One more row on the main line: a step down when the rock allows it and the level isn't reached, else a flat cell. Returns the new row's feet. */
    public BlockPos extend(ServerLevel level) {
        Segment s = lastMain();
        { BlockPos e0 = exit(); if (e0 != null && e0.getY() < floorY(level)) { com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: no new row from {}: under his mine's floor y {}; its face comes up to the last row at or above it when it's trimmed (MineBlueprint.extend)", e0.toShortString(), floorY(level)); return null; } } // (never on at a level under the floor: the face at -60 went on flat at -60, live 15:37 12-12 World 20; stage 2308)
        boolean atLevel = targetY != Integer.MIN_VALUE && exit() != null && exit().getY() <= targetY;
        boolean down = !atLevel && canStepDown(level);
        BlockPos st = nextStart(down);
        Kind want = down ? Kind.STAIRS : Kind.FLAT;
        if (s.kind == want && s.kind != Kind.TURN) s.n++; // the same kind goes on: one row longer
        else segments.add(new Segment(want, st, exitDir(), 1, null));
        invalidate();
        return st;
    }

    /** A turn: a width x width flat landing at the cursor, then the new direction. */
    public void turn(Direction turnTo) {
        Segment last = lastMain();
        if (last != null && last.kind == Kind.STAIRS && last.n >= 2) { // the landing starts on the last step, level with it (the user: his turn at z 65/64 was a block too far, it should have been 66/65): that step's row becomes the landing's first row
            int k = last.n - 1; BlockPos f0 = last.start.relative(last.dir, k).below(k);
            last.n = k;
            segments.add(new Segment(Kind.TURN, f0, last.dir, width, turnTo));
            invalidate();
            return;
        }
        BlockPos st = nextStart(false);
        segments.add(new Segment(Kind.TURN, st, exitDir(), width, turnTo));
        invalidate();
    }

    /** Side branches off the main row {@code rowIndex}: 1 wide, 2 high, {@code length} long, to each side. */
    public java.util.function.Predicate<BlockPos> keepOut; // cells no branch runs through or along (his base nook's: ClaudeLife.branchPairFor sets it); null: none
    public void branchPair(int rowIndex, int length) {
        Row row = rows().get(rowIndex); Direction d = row.dir(), r = right(d);
        java.util.Set<BlockPos> own = new java.util.HashSet<>(java.util.Arrays.asList(row.feet()));
        for (Direction side : new Direction[] {r, r.getOpposite()}) {
            BlockPos mouth = side == r ? row.feet()[row.feet().length - 1].relative(r) : row.feet()[0].relative(side);
            boolean corner = false; // the user: at a pivot the corner stays solid; no branch whose first cells run beside the turn or another stretch of the tunnel
            for (int k = 0; k < 3 && !corner; k++) { BlockPos q = mouth.relative(side, k);
                if (roleAt(q) == Role.WALK) { corner = true; break; }
                for (Direction h : new Direction[] {d, d.getOpposite()}) { BlockPos w = q.relative(h); if (roleAt(w) == Role.WALK && !own.contains(w) && segments.get(rows().get(Math.max(0, rowOf(w))).segment()).kind != Kind.BRANCH) corner = true; } }
            if (!corner && towardDanger(mouth, side, length)) { corner = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: no branch {} off row {}: it would run at the cave he died by", side.getName(), rowIndex); }
            if (!corner && keepOut != null) { // never through his base nook, nor along its wall (the user's nook: a branch off row 3 ran through its table and bed niche)
                search: for (int k = 0; k < Math.max(1, length); k++) for (int y = -1; y <= 2; y++) { BlockPos q = mouth.relative(side, k).above(y);
                    for (BlockPos w : new BlockPos[] {q, q.relative(d), q.relative(d.getOpposite())}) if (keepOut.test(w)) { corner = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: no branch {} off row {}: it would run through his base nook at {} (MineBlueprint.branchPair)", side.getName(), rowIndex, w.toShortString()); break search; } }
            }
            if (!corner) segments.add(new Segment(Kind.BRANCH, mouth, side, length, null));
        }
        invalidate();
    }

    /** A branch from mouth that way, length long, passes within 3 of a cell he died by (a cave opening, a spawner). */
    boolean towardDanger(BlockPos mouth, Direction side, int length) {
        if (dangers.isEmpty()) return false;
        for (int k = 0; k < Math.max(1, length); k++) { BlockPos q = mouth.relative(side, k); for (BlockPos d : dangers) if (d.distSqr(q) <= 3 * 3) return true; }
        return false;
    }

    /** How many branch pairs the main line has, and whether the main tunnel is a branching one (its own torches then sit only over the right-hand mouths). */
    public int branchPairs() { int n = 0; for (Segment s : segments) if (s.kind == Kind.BRANCH) n++; return n / 2; }

    /**
     * The one pass: for the rows in [from, to], the tasks that make the world match the blueprint, in a buildable order:
     * dig every WALK cell that isn't air (water or lava in one: a block into it first, then dug); mine ore in the shell;
     * then place what's missing: floor, walls, ceiling; then the torches on the torch side every {@code torchEvery} rows.
     */
    public BlockPos lavaHit;
    public boolean keepLava; // his goal wants lava (the portal's obsidian): a branch that hits it ends one short, the source left behind the plug (ClaudeLife.objectiveSync) // where a branch last ran into lava (the plug takes that cell; the pool behind it stays, and he knows it's there)
    /** Row i's walk cells in dig order (a step down: its ahead cell, then up, the bottom last), then the cells it bends round kept ore by. */
    List<BlockPos> rowCells(int i) {
        Row row = rows().get(i); Segment seg = segments.get(row.segment()); List<BlockPos> out = new ArrayList<>();
        for (BlockPos f : row.feet()) for (int yy = 0; yy < row.height(); yy++) { int y = seg.kind == Kind.STAIRS && row.height() > 1 ? (yy + 1) % row.height() : yy; out.add(f.above(y)); } // a step down is dug from his feet level ahead, then up, then the bottom cell last: the bottom first put the floor he stands on "in the way" of his aim and the body dug it out
        roles(); if (bends != null && bends.containsKey(i)) out.addAll(bends.get(i));
        return out;
    }

    public List<Task> reconcile(ServerLevel level, int from, int to) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return new ArrayList<>(); // (his mine is in the overworld: another world's blocks at its x y z are nothing of his)
        boolean cut = false; // Nov 4: lava still ends a branch; water is crossed by sealing each newly exposed row.
        for (Segment s : segments) {
            if (s.kind != Kind.BRANCH) continue;
            for (int k = 0; k < s.n; k++) { BlockPos f = s.start.relative(s.dir, k); if (level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) || level.getFluidState(f.above()).is(net.minecraft.tags.FluidTags.LAVA) || level.getFluidState(f.above(2)).is(net.minecraft.tags.FluidTags.LAVA)) { /* (lava over the head-high cell too: opening it drops the lava in; live 03:13 the hold refused 102,-57,245 while the plan dug on past it) */ if (level.getFluidState(f.above(2)).is(net.minecraft.tags.FluidTags.LAVA) && !level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) && !level.getFluidState(f.above()).is(net.minecraft.tags.FluidTags.LAVA)) f = f.above();  com.claudemod.ClaudeMod.LOGGER.info("[Claude life] branch at {} hit {} at {}: plugging it, the branch ends there", s.start.toShortString(), level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) ? level.getFluidState(f).getType() : level.getFluidState(f.above()).getType(), f.toShortString()); boolean lavaIt = level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) || level.getFluidState(f.above()).is(net.minecraft.tags.FluidTags.LAVA); boolean keep = keepLava && lavaIt && k > 0; boolean shut = lavaIt && k > 0 && solid(level, s.start.relative(s.dir, k - 1)) && solid(level, s.start.relative(s.dir, k - 1).above()); s.n = keep || shut ? k - 1 : k; cut = true; /* (the row before the lava still rock: it is the end wall; ended at the lava, that rock was to be dug, refused with lava behind it, and the plug had no face, by turns, review 124, stage 1221) */ if (lavaIt) lavaHit = keep || shut ? s.start.relative(s.dir, k - 1).immutable() : (level.getFluidState(f).is(net.minecraft.tags.FluidTags.LAVA) ? f : f.above()).immutable(); if (keep) com.claudemod.ClaudeMod.LOGGER.info("[Claude life] the goal wants lava: the branch ends one short at {}, the source left behind the plug", s.start.relative(s.dir, k - 1).toShortString()); break; } }
        }
        for (Segment s : segments) if (s.kind == Kind.BRANCH) for (int k = 0; k < s.n; k++) { // dug up to something somebody built and uses: the branch ends in front of it (dragon run 07:40:28 12-22: "never dug out past 523, -58, -298", his portal's side column: two obsidian dug out, the inside walled up; stage 2026)
            BlockPos f = s.start.relative(s.dir, k); if (k > 0 && !passable(level, f.relative(s.dir.getOpposite())) || !inUse(f) && !inUse(f.above())) continue;
            com.claudemod.ClaudeMod.LOGGER.info("[Claude life] branch at {} runs into {} somebody uses at {}: the branch ends there (MineBlueprint.reconcile)", s.start.toShortString(), level.getBlockState(inUse(f) ? f : f.above()).getBlock().getName().getString(), f.toShortString()); s.n = k; cut = true; }
        if (cut) invalidate();
        { // a branch of his dug off a tunnel row but missing from the plan (a lost record): taken back in as a branch, never walled (the user: he walled off his iron branches after the record lost them). Only his branch's shape counts: straight, 1 wide, 2+ high, rock walls and a ceiling, 3+ long; a cave mouth doesn't look like that and still gets walled
            List<Row> rs0 = rows(); roles(); boolean adopted = false;
            for (int i = Math.max(0, from); i <= Math.min(rs0.size() - 1, to); i++) {
                Row row = rs0.get(i); if (segments.get(row.segment()).kind != Kind.FLAT) continue;
                Direction r = right(row.dir());
                for (Direction side : new Direction[] {r, r.getOpposite()}) {
                    BlockPos c = (side == r ? row.feet()[row.feet().length - 1] : row.feet()[0]).relative(side);
                    if (roleAt(c) == Role.WALK) continue; // already a branch on the plan
                    int len = 0;
                    for (; len < 32; len++) {
                        BlockPos q = c.relative(side, len);
                        boolean open = (passable(level, q) || placed(level.getBlockState(q))) && (passable(level, q.above()) || placed(level.getBlockState(q.above()))) && solid(level, q.below()) && solid(level, q.above(2)) // (a patch he already put in its mouth counts as open: it comes back out)
                                && solid(level, q.relative(row.dir())) && solid(level, q.relative(row.dir().getOpposite()));
                        if (!open) break;
                    }
                    if (len >= 3) { segments.add(new Segment(Kind.BRANCH, c, side, len, null)); adopted = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: his branch at {} ({} long) back on the plan", c.toShortString(), len); }
                }
            }
            if (adopted) invalidate();
        }
        for (int pass = 0; pass < 2; pass++) { // ore his pick can't take in a walk cell: kept in the wall, the row bent round it; back on the plan once he can take it (or it's gone). Twice: a bend cell can be such ore too
            List<Row> rs0 = rows(); roles(); boolean ch = false;
            for (BlockPos k : new ArrayList<>(kept())) if (pastPick == null || !pastPick.test(k)) { kept.remove(k); ch = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude mine] {} back on the plan: {} (MineBlueprint.reconcile)", k.toShortString(), ore(level.getBlockState(k)) ? "his pick takes it now" : "it's gone"); }
            if (pastPick != null) for (int i = Math.max(0, from); i <= Math.min(rs0.size() - 1, to); i++) for (BlockPos c : rowCells(i))
                if (!kept().contains(c) && pastPick.test(c)) { kept.add(c.immutable()); ch = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude mine] {} at {} in his row: past his pick, left in the wall for later, the row goes round it (MineBlueprint.reconcile)", level.getBlockState(c).getBlock().getName().getString(), c.toShortString()); }
            if (!ch) break; invalidate();
        }
        List<Row> rs = rows(); roles();
        List<Task> out = new ArrayList<>();
        Set<BlockPos> seen = new LinkedHashSet<>();
        Segment ended = null; // (a tunnel with somebody's thing in a row of it: the rock past it waits till he's there and it ends or turns)
        for (int i = Math.max(0, from); i <= Math.min(rs.size() - 1, to); i++) { // row by row: its floor, its digs, then walls and ceiling, so no row is left open behind him and none is stepped onto before it has a floor
            Row row = rs.get(i);
            Segment seg = segments.get(row.segment());
            if (inUse != null && rowCells(i).stream().anyMatch(inUse)) ended = seg; else if (seg == ended && solid(level, row.first())) continue;
            List<Task> dig = new ArrayList<>(), floor = new ArrayList<>(), wall = new ArrayList<>(), ceil = new ArrayList<>();
            for (BlockPos p : rowCells(i)) {
                if (kept().contains(p) || inUse(p)) continue;
                if (!passable(level, p) && !com.claudemod.director.ClaudeLife.obsWorking(p)) {
                    if (!level.getFluidState(p).isEmpty()) dig.add(new Task.Place(p, filler(p))); // water or lava where the walk is: a block into it, then that block out
                    dig.add(new Task.Break(p));
                }
                for (Direction d : Direction.values()) {
                    BlockPos q = p.relative(d);
                    Role r = roleAt(q);
                    if (r == null || r == Role.WALK || !seen.add(q) || inUse(q) || inUse != null && PortalMap.before(level, q)) continue;
                    BlockState qs = level.getBlockState(q);
                    if (fixture(qs) && !level.canSeeSky(q)) { dig.add(new Task.Break(q)); dig.add(new Task.Place(q, isArch(q) ? archBlock() : filler(q))); continue; } // a mineshaft's rail, fence or cobweb in his shell: out, then his patch, as a pair (a rail cell's fill was refused "rail there" every few seconds and the fence under his walk read as floor, ~20 s shuffles on it: live 11-10 at -86..-85,15..18,-366..-371, stage 1434)
                    if (solid(level, q)) { if (ore(qs) && !kept().contains(q)) { dig.add(new Task.Break(q)); dig.add(new Task.MineVisibleOres(3)); dig.add(new Task.Pickup(100)); } /* (the ore path: the vein behind it and the drops before the patch; 05:01 a bare break, the rest of the lapis left in the wall and the drop with it) */ else if (isArch(q) && (qs.is(net.minecraft.world.level.block.Blocks.ANDESITE) || qs.is(net.minecraft.world.level.block.Blocks.DIORITE) || qs.is(net.minecraft.world.level.block.Blocks.GRANITE) || qs.is(net.minecraft.world.level.block.Blocks.TUFF) || qs.is(net.minecraft.world.level.block.Blocks.DIRT))) { /* (his own fill only: the hill the arch runs into stays) */ dig.add(new Task.Break(q)); dig.add(new Task.Place(q, archBlock())); } /* one block at a time, out and straight back in, like a player: all the row's Breaks first left him on air outside his arch (04:03) */ continue; } // (an arch block of dirt, andesite and the like: swapped for the arch block; his own fill, cobblestone or cobbled deepslate, is the arch's wall as it stands, whichever the arch block is now: re-skinned for cobbled deepslate once his mine reached -50, every pass by his door queued a Break+Place on each cobblestone cell, the Break refused as his own patch and the Place into the full cell, ~160 lines in 7 min, live 15:29-15:36 12-12 World 20; stage 2309) // ore in the shell: mined now, refilled on the next pass
                    if (com.claudemod.director.ClaudeLife.obsWorking(q)) continue; // (an obsidian run here: the cells he opens on purpose stay open till it's done)
                    Task place = new Task.Place(q, isArch(q) ? archBlock() : filler(q)); // the arch: the rows above ground get the same walls and roof as below (the user: "an extension of his mine on the surface"), floor first, walls bottom-up, the roof on the wall tops; the opening at the top is a walkway's face, never a shell cell, so it stays open
                    (r == Role.FLOOR ? floor : r == Role.CEILING ? ceil : wall).add(place);
                }
            }
            if (i == 0 && row.segment() == 0 && row.index() == 0 && segments.get(0).kind == Kind.STAIRS) for (BlockPos f : row.feet()) for (int yy = 0; yy < row.height(); yy++) { BlockPos q = f.relative(segments.get(0).dir.getOpposite()).above(yy); if (solid(level, q) && placed(level.getBlockState(q))) dig.add(new Task.Break(q)); } // the doorway stays open: a block he put there (an old patch walled it) comes out; the ground's own rock is left
            out.addAll(floor); out.addAll(dig); out.addAll(wall); out.addAll(ceil); // the floor first: a flat run across a cave gets its floor placed from the row before, never walked onto open air
            // torches: in the blueprint's slots, exactly there (torchSlots). On this same pass as the row's dig (the slot cell open, or dug above in this list), its wall patched first where it's missing (a cave beside it, ore mined out of it), never moved a row on; bright there or not (the user wants them even: the light check skipped slots by what lit them); a torch already in it, or a block off it, is its torch
            BlockPos slot = torchSlots().get(i);
            if (slot != null && !inUse(slot) && !inUse(slot.relative(slotWalls.get(slot)))) {
                Direction wallDir = slotWalls.get(slot); BlockPos w = slot.relative(wallDir);
                boolean open = level.getBlockState(slot).isAir() || dig.contains(new Task.Break(slot));
                if (open && level.getFluidState(slot).isEmpty() && !slotLit(level, slot) && !com.claudemod.director.ClaudeLife.obsWorking(w)) {
                    boolean patch = !solid(level, w) || ore(level.getBlockState(w));
                    if (patch) { Task pw = new Task.Place(w, isArch(w) ? archBlock() : filler(w)); if (!out.contains(pw)) out.add(pw); } // (ore: its Break is above in this list, the refill straight after it, then the torch)
                    if (patch || level.getBlockState(w).isFaceSturdy(level, w, wallDir.getOpposite())) out.add(new Task.WallTorch(slot, wallDir)); // (a fence or slab in the wall, a mineshaft's: no face a torch holds on; queued anyway, the torch skipped it every few seconds, D2D 163854-58)
                }
            }
        }
        return out;
    }

    /** The torch over every right-hand branch mouth (the user 11-07: "missing a lot of torches on top of the right hand side tunnel entrances"; it was every other pair): the main tunnel's cell above the opening, on the wall block over the branch. */
    /** A torch within 2 of the cell (the torch job skips a wall torch there: one already lights it). */
    static boolean torchNear(ServerLevel level, BlockPos cell) { for (BlockPos q : BlockPos.betweenClosed(cell.offset(-2, -2, -2), cell.offset(2, 2, 2))) { BlockState qs = level.getBlockState(q); if (qs.is(Blocks.WALL_TORCH) || qs.is(Blocks.TORCH)) return true; } return false; }
    public List<Task> branchMouthTorches(ServerLevel level) {
        List<Task> out = new ArrayList<>();
        for (Segment s : segments) {
            if (s.kind != Kind.BRANCH) continue;
            boolean rightHand = false; // the right-hand branch of its row: its dir is the row's right
            int ri = rowOf(s.start.relative(s.dir.getOpposite()));
            if (ri >= 0) rightHand = right(rows().get(ri).dir()) == s.dir;
            if (!rightHand) continue;
            BlockPos cell = s.start.relative(s.dir.getOpposite()).above(2); // the main tunnel cell beside the opening, at head+1, on the wall block over the mouth (a 2-high mouth)
            if (torchNear(level, cell)) continue; // (lit already: a torch within 2, the torch job's own rule; queued anyway, it was skipped every 3 s, live 12:48 11-08, stage 1045)
            if (level.getBlockState(cell).isAir() && solid(level, s.start.above(2))) { out.add(new Task.WallTorch(cell, s.dir)); continue; }
            Direction along = ri >= 0 ? rows().get(ri).dir() : null; // a 3-high mouth in a 3-high tunnel has no wall over it: the torch goes on the main wall just past the mouth, at head height
            if (along != null) { BlockPos beside = s.start.relative(s.dir.getOpposite()).relative(along).above(1); if (level.getBlockState(beside).isAir() && solid(level, s.start.relative(along).above(1))) out.add(new Task.WallTorch(beside, s.dir)); }
        }
        return out;
    }

    /** Rows actually dug: the leading MAIN rows whose WALK cells are all open (a torch is open). The record never runs ahead of the world. */
    /** The last trim's reading of the main line, for the log: the rows it counted dug, where it stopped and why, any regrow. */
    public String lastTrimWhy = "";
    private boolean rockRow(ServerLevel level, Row r) { for (BlockPos f : r.feet()) if (passable(level, f) || !level.getFluidState(f).isEmpty() || placed(level.getBlockState(f))) return false; return true; }
    private static String cells(ServerLevel level, Row r) { StringBuilder sb = new StringBuilder(); for (BlockPos f : r.feet()) sb.append(sb.length() == 0 ? "" : ", ").append(f.toShortString()).append(' ').append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(f).getBlock()).getPath()); return sb.toString(); }
    public int dugMainRows(ServerLevel level) {
        int n = 0; lastTrimWhy = "";
        List<Row> main = new ArrayList<>(); for (Row r : rows()) if (segments.get(r.segment()).kind != Kind.BRANCH && segments.get(r.segment()).kind != Kind.RUN) main.add(r);
        for (int mi = 0; mi < main.size(); mi++) {
            Row r = main.get(mi);
            if (r.first().getY() < floorY(level)) { lastTrimWhy += "stopped at row " + mi + " of " + main.size() + ": feet y " + r.first().getY() + ", under his mine's floor y " + floorY(level); return n; } // (rows under -58 are off his plan, dug or not: his face at -60 kept him in the bedrock specks, the plan trimmed again and again, live 15:31 12-12 World 20; stage 2308)
            boolean rock = rockRow(level, r);
            if (rock) { lastTrimWhy += "stopped at row " + mi + " of " + main.size() + ": rock (" + cells(level, r) + ")"; return n; } // (a flight joined onto rock: the record stops there, stage 81)
            // (rock: undug = natural rock at his feet across the row (a flight joined onto rock); a block he put in a dug row (a patch, a chest) or gravel that fell in leaves it his (one stray block in the stairs at 109, -22, 64 cut every row and branch past it off the record, and the branch mouths got walled))
            for (BlockPos f : r.feet()) for (BlockPos c : new BlockPos[] {f, f.above()}) { // lava in the row or against it: the mine ends before it (a flow into his tunnel kept the face out past it: walked to, dug beside, two deaths at 220, -58, 64; the "lava ahead" turn takes it on from the last clean row)
                if (level.getFluidState(c).is(net.minecraft.tags.FluidTags.LAVA)) { lastTrimWhy += "stopped at row " + mi + ": lava in it"; return n; }
                for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (level.getFluidState(c.relative(d)).is(net.minecraft.tags.FluidTags.LAVA)) { lastTrimWhy += "stopped at row " + mi + ": lava against it"; return n; }
            }
            for (BlockPos f : r.feet()) for (BlockPos c : new BlockPos[] {f, f.above()}) if (level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.BEDROCK)) { lastTrimWhy += "stopped at row " + mi + ": bedrock in it"; return n; } // (a row dug down into the bedrock: its walkway can never be cleared, the mine ends above it; live 12-12 World 20, rows 134-138 at -58 to -62, stage 2307)
            n++;
        }
        lastTrimWhy += "all " + main.size() + " main rows dug";
        return n;
    }

    /**
     * Drops every main row past the last dug one, and every branch cell past its last dug one: a face projected into rock, a flight
     * joined onto rock, a landing never cut, none of it is his mine. Run on load and before any use of the face. True if something went.
     */
    public boolean trimToDug(ServerLevel level) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) { lastTrimWhy = "not trimmed: read against " + level.dimension().location() + ", his mine is in the overworld"; com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: {} (MineBlueprint.trimToDug)", lastTrimWhy); return false; } // (live 01:42 a strip_mine run in the Nether trimmed his overworld stairs against the netherrack at the same x y z: cut to none, saved, and his mine round sealed his own tunnel two hours on)
        boolean changed = false;
        // branches stay as planned: a branch partway dug is work in hand, finished by the upkeep when he's by it (trimming it to its dug length every new strip-mine round cut his diamond branch short and the patching walled its end); water or lava ends a branch in reconcile instead
        segments.removeIf(s -> (s.kind == Kind.BRANCH || s.kind == Kind.RUN) && s.n == 0);
        invalidate();
        int dug = dugMainRows(level);
        { int floor = floorY(level), n0 = segments.size(); segments.removeIf(x -> (x.kind == Kind.BRANCH || x.kind == Kind.RUN) && x.start.getY() < floor); if (segments.size() < n0) { lastTrimWhy += "; " + (n0 - segments.size()) + " branch(es) or run(s) under y " + floor + " off the plan"; changed = true; invalidate(); } } // (a branch or run under his floor is no more his than the rows it hangs from)
        List<Row> rs = rows(); int mainCount = 0; Row first = null;
        for (Row r : rs) { if (segments.get(r.segment()).kind == Kind.BRANCH || segments.get(r.segment()).kind == Kind.RUN) continue; if (mainCount == dug) { first = r; break; } mainCount++; }
        if (first != null) { // the first undug main row: its segment is cut there and everything after it goes
            int si = first.segment(); Segment s = segments.get(si);
            // (branches recorded after the cut stay: they're dug and his; dropping them turned a dug branch into "air to patch" and he looped placing filler he didn't have)
            if (s.kind == Kind.TURN) { segments.subList(si, segments.size()).removeIf(x -> x.kind != Kind.BRANCH && x.kind != Kind.RUN); } // a half-cut landing is no landing
            else { s.n = first.index(); segments.subList(si + 1, segments.size()).removeIf(x -> x.kind != Kind.BRANCH && x.kind != Kind.RUN); if (s.n == 0 && si > 0) segments.remove(si); }
            changed = true;
            invalidate();
            // a kept branch must still hang off a kept main row: one off a cut row is an orphan out past the face (his face pointed at it, unreachable: a loop)
            java.util.Set<BlockPos> mainFeet = new java.util.HashSet<>();
            for (Row r : rows()) if (segments.get(r.segment()).kind != Kind.BRANCH) mainFeet.addAll(java.util.Arrays.asList(r.feet()));
            segments.removeIf(x -> x.kind == Kind.BRANCH && !mainFeet.contains(x.start.relative(x.dir.getOpposite())));
        }
        invalidate();
        if (regrowMain(level)) changed = true;
        return changed;
    }

    /** A run or branch off no main row: the record lost the rows it hangs from (live 01:42: his stairs cut to none while his run 40 east and four branches at y 16 stayed, so the stairs' foot read as shell to patch and the face as the entrance). */
    boolean orphaned() {
        java.util.Set<BlockPos> mainFeet = new java.util.HashSet<>();
        for (Row r : rows()) { Kind k = segments.get(r.segment()).kind; if (k != Kind.BRANCH && k != Kind.RUN) mainFeet.addAll(java.util.Arrays.asList(r.feet())); }
        for (Segment x : segments) {
            if ((x.kind != Kind.RUN && x.kind != Kind.BRANCH) || x.n == 0) continue;
            boolean joined = mainFeet.contains(x.start.relative(x.dir.getOpposite())); // (as trimToDug joins a branch: the cell behind its first row is a main row's foot)
            if (!joined && x.kind == Kind.BRANCH) { for (Segment y : segments) if (y != x && y.kind == Kind.RUN && y.n > 0) for (int k = 0; k < y.n && !joined; k++) { BlockPos c = y.start.relative(y.dir, k); if (Math.abs(c.getY() - x.start.getY()) <= 1 && Math.abs(c.getX() - x.start.getX()) + Math.abs(c.getZ() - x.start.getZ()) <= width + 1) joined = true; } } // (a branch off his run hangs from the run)
            if (!joined) return true;
        }
        return false;
    }
    /** With a run or branch orphaned: the main line's last flight or flat taken on, row by row, as far as the rock shows it dug (never into rock or lava), until what hung off it joins again. True if it grew. */
    public boolean regrowMain(ServerLevel level) {
        Segment s = lastMain(); if (s == null || (s.kind != Kind.STAIRS && s.kind != Kind.FLAT) || !orphaned()) return false;
        int si = segments.indexOf(s), n0 = s.n;
        for (int k = 0; k < 320 && orphaned(); k++) {
            s.n++; invalidate();
            Row last = null; for (Row r : rows()) if (r.segment() == si && r.index() == s.n - 1) last = r;
            boolean lava = false; if (last != null) for (BlockPos f : last.feet()) for (BlockPos c : new BlockPos[] {f, f.above()}) if (level.getFluidState(c).is(net.minecraft.tags.FluidTags.LAVA)) lava = true;
            if (last == null || last.first().getY() < floorY(level) || lava || rockRow(level, last) || !passable(level, last.first()) || !passable(level, last.first().above())) { s.n--; invalidate(); break; }
        }
        if (s.n == n0) return false;
        lastTrimWhy += (lastTrimWhy.isEmpty() ? "" : "; ") + "his " + s.kind.name().toLowerCase() + " " + s.dir.getName() + " regrown " + n0 + " -> " + s.n + " rows from the rock (a run or branch hung off nothing" + (orphaned() ? ", still does" : ", joined again") + ")";
        com.claudemod.ClaudeMod.LOGGER.info("[Claude life] blueprint: {} (MineBlueprint.regrowMain)", lastTrimWhy);
        return true;
    }

    /** The feet cells to walk, from row a to row b inclusive (either way), every third row and the last: a walk to the next cell ends where he stands. */
    public List<BlockPos> walkCells(int a, int b) {
        List<Row> rs = rows(); List<BlockPos> out = new ArrayList<>();
        if (rs.isEmpty()) return out;
        a = Math.max(0, Math.min(rs.size() - 1, a)); b = Math.max(0, Math.min(rs.size() - 1, b));
        List<Integer> route = rowRoute(a, b);
        if (route.isEmpty()) { out.add(rs.get(b).first()); return out; } // (a record that doesn't join up: straight to it, the walker finds the way)
        for (int k = 0; k < route.size(); k++) { // a stop only where the way bends or its slope changes (and every 12 rows): a leg end every 3 rows was a hitch at every branch mouth (the user)
            Row rk = rs.get(route.get(k));
            boolean change = k + 1 < route.size() && (rs.get(route.get(k + 1)).segment() != rk.segment() || rs.get(route.get(k + 1)).dir() != rk.dir()
                    || k > 0 && rs.get(route.get(k + 1)).first().getY() - rk.first().getY() != rk.first().getY() - rs.get(route.get(k - 1)).first().getY()); // (a stop at every step down made each step its own one-block walk: never a sprint, 1.9 blocks/s up his stairs, live 15:29 11-06, stage 864)
            if (k == 0 || k == route.size() - 1 || change || k % 12 == 0) out.add(rk.first());
        }
        return out;
    }

    /** Every row's feet cell from row a to row b along the mine (walkCells keeps only the stops). */
    public List<BlockPos> routeFeet(int a, int b) {
        List<Row> rs = rows(); List<BlockPos> out = new ArrayList<>();
        if (rs.isEmpty()) return out;
        for (int i : rowRoute(Math.max(0, Math.min(rs.size() - 1, a)), Math.max(0, Math.min(rs.size() - 1, b)))) out.add(rs.get(i).first());
        return out;
    }

    /**
     * The rows from {@code a} to {@code b} along the mine as it joins in the rock: a row whose feet are beside another row's feet
     * (four ways, one up or down) is one step; breadth first, so the fewest rows. Row numbers say nothing about this: rows added
     * later (a new level's tunnel, a pushed branch) are numbered after everything else. Empty if they don't join.
     */
    public List<Integer> rowRoute(int a, int b) {
        List<Row> rs = rows(); List<Integer> out = new ArrayList<>();
        if (a < 0 || b < 0 || a >= rs.size() || b >= rs.size()) return out;
        Map<BlockPos, Integer> at = new HashMap<>();
        for (int i = 0; i < rs.size(); i++) for (BlockPos f : rs.get(i).feet()) at.putIfAbsent(f, i);
        int[] from = new int[rs.size()]; java.util.Arrays.fill(from, -2); from[a] = -1;
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>(); q.add(a);
        while (!q.isEmpty() && from[b] == -2) {
            int r = q.poll();
            for (BlockPos f : rs.get(r).feet()) for (Direction d : Direction.Plane.HORIZONTAL) for (int dy = -1; dy <= 1; dy++) {
                Integer n = at.get(f.relative(d).above(dy));
                if (n == null || n == r || from[n] != -2) continue;
                from[n] = r; q.add(n);
            }
        }
        if (from[b] == -2) return out;
        for (int r = b; r != -1; r = from[r]) out.add(0, r);
        return out;
    }

    // ---- persistence -------------------------------------------------------------------------------------------------
    public CompoundTag toNbt() {
        CompoundTag t = new CompoundTag();
        if (entrance != null) t.putLong("entrance", entrance.asLong());
        t.putInt("width", width); t.putInt("height", height); t.putInt("torchEvery", torchEvery); t.putString("torchSide", torchSide);
        t.putInt("targetY", targetY); t.putInt("branchEvery", branchEvery); t.putInt("branchLength", branchLength);
        ListTag list = new ListTag();
        for (Segment s : segments) {
            CompoundTag c = new CompoundTag();
            c.putString("kind", s.kind.name()); c.putLong("start", s.start.asLong()); c.putString("dir", s.dir.getName()); c.putInt("n", s.n);
            if (s.turnTo != null) c.putString("turnTo", s.turnTo.getName());
            list.add(c);
        }
        t.put("segments", list);
        t.putLongArray("dangers", dangers.stream().mapToLong(BlockPos::asLong).toArray());
        t.putLongArray("kept", kept().stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }

    public static MineBlueprint fromNbt(CompoundTag t) {
        MineBlueprint b = new MineBlueprint();
        if (t.contains("entrance")) b.entrance = BlockPos.of(t.getLong("entrance"));
        b.width = t.getInt("width"); b.height = t.getInt("height"); b.torchEvery = t.getInt("torchEvery"); b.torchSide = t.getString("torchSide");
        b.targetY = t.getInt("targetY"); b.branchEvery = t.getInt("branchEvery"); b.branchLength = t.getInt("branchLength");
        for (Tag e : t.getList("segments", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            Direction turnTo = c.contains("turnTo") ? Direction.byName(c.getString("turnTo")) : null;
            b.segments.add(new Segment(Kind.valueOf(c.getString("kind")), BlockPos.of(c.getLong("start")), Direction.byName(c.getString("dir")), c.getInt("n"), turnTo));
        }
        for (long l : t.getLongArray("dangers")) b.dangers.add(BlockPos.of(l));
        for (long l : t.getLongArray("kept")) b.kept().add(BlockPos.of(l));
        return b;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("mine ").append(width).append("x").append(height).append(" from ").append(entrance == null ? "?" : entrance.toShortString());
        for (Segment s : segments) sb.append(" | ").append(s.kind.name().toLowerCase()).append(' ').append(s.n > 0 ? s.n + " " : "").append(s.dir.getName()).append(s.turnTo != null ? " turn " + s.turnTo.getName() : "");
        return sb.toString();
    }
}
