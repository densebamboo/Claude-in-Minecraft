package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * Stairs or a level tunnel, a row at a time, and whole when he leaves it. As wide as it began, walls, roof and floor closed where one is
 * missing; where the stairs can't go down it goes level till they can; ore in reach is taken and its hole closed. The torches hang even, on the right.
 */
final class Tunnel implements Move {
    static final Act ACT = new Act("tunnel", "Dig stairs, or a level tunnel, and leave it whole: floor, walls and roof closed where a cave or water opens them, the ore that shows in them taken and its hole filled, torches along it if you have any. Stairs go level over a cave till there's rock to go down in again.",
        "{\"type\":\"object\",\"properties\":{\"way\":{\"type\":\"string\",\"enum\":[\"north\",\"east\",\"south\",\"west\"]},\"to_y\":{\"type\":\"integer\",\"description\":\"stairs, down or up, till your feet are at that height\"},\"length\":{\"type\":\"integer\",\"description\":\"a level tunnel that long\"},\"from\":{\"type\":\"string\",\"description\":\"x y z: where your feet go in the first row, the left one of its cells. A stopped one goes on from the row it names. Left out: right in front of you\"},\"width\":{\"type\":\"integer\",\"description\":\"left out: 2\"},\"height\":{\"type\":\"integer\",\"description\":\"left out: 4 for stairs, 3 level; stairs take 3 at least\"},\"torches\":{\"type\":\"integer\",\"description\":\"rows from one torch to the next; left out: 6, 0: none\"},\"open\":{\"type\":\"boolean\",\"description\":\"true: also out of where you're shut in, into the open. Left out, you hear first what that way opens to\"}," + Until.SAYS + "," + Order.SAYS + "},\"required\":[\"way\"]}",
        (m, in) -> {
            Direction way = Direction.byName(Tools.str(in, "way")); if (way == null || way.getAxis().isVertical()) return "failed: `way` is north, east, south or west."; if (in.has("to_y") == in.has("length")) return "failed: give `to_y` for stairs, or `length` for a level tunnel.";
            BlockPos from = in.has("from") ? Tools.xyz(Tools.str(in, "from")) : m.g.blockPosition().relative(way); if (from == null) return "failed: `from` is a spot, like 12 64 -30.";
            if (!in.has("from") && in.has("to_y")) { int y = in.get("to_y").getAsInt() - from.getY(); if (y < 0 && !solid(m.g, from.below())) from = from.below(); else if (y > 0 && solid(m.g, from) && !solid(m.g, from.above())) from = from.above(); } // (stairs that are there already: down or up the first step)
            BlockPos back = from.relative(way.getOpposite()); Tunnel was = Body.of(m.g).tunnel; boolean on = was != null && Stream.of(from, back, back.above()).anyMatch(was.path::contains);
            String side = on ? "" : Lane.side(m.g, from, way); if (!side.isEmpty()) Body.tell(m.g, side, true);
            Tunnel t = new Tunnel(m.g, from, way, in.has("to_y") ? in.get("to_y").getAsInt() : null, in.has("length") ? in.get("length").getAsInt() : 0, in.has("width") ? in.get("width").getAsInt() : 2, in.has("height") ? in.get("height").getAsInt() : in.has("to_y") ? 4 : 3, in.has("torches") ? in.get("torches").getAsInt() : 6, on, on && in.has("from"), in.has("open") && in.get("open").getAsBoolean()); if (on) t.goes.addAll(was.goes); return t;
        });

    private final Direction way; private final Integer toY; private final int length, width, height, every; private boolean open;
    /** His feet in each row, its left cell; the last is the one he's at. */
    private final List<BlockPos> rows = new ArrayList<>(); private final Set<BlockPos> path = new HashSet<>();
    /** What he's at, and the block it's about. */
    private Move now; private BlockPos at; private ItemEntity thing; private int closed, lit, dark; private End stops;
    /** The first row he makes whole: the one he was told when it goes on with his last one, else the first with something to dig in it (up to there it's open ground, or a tunnel that's there). */
    private int digs;
    /** The open he begins in, a cave or a lane of his mine: cells of his rows he found open before the first that was all rock. What's open beside and over those stays open. (12-25 00:50: he walled off the lane he had been told to begin in) */
    private final Set<BlockPos> air = new HashSet<>(); private int looked; private boolean rock;
    /** Sides of those holes he has gone to look at. */
    private final Set<BlockPos> into = new HashSet<>(); private Move peek;
    /** Where ore was that he took. */
    private final Set<BlockPos> holes = new HashSet<>(); private final Map<BlockPos, String> left = new LinkedHashMap<>(); private final Set<ItemEntity> had = new HashSet<>();
    private Tunnel(ClaudeEntity g, BlockPos from, Direction way, Integer toY, int length, int width, int height, int every, boolean on, boolean told, boolean open) { this.open = open; this.every = every; rock = on; digs = told ? 0 : -1; this.way = way; this.toY = toY; this.length = length; this.width = Math.max(1, width); this.height = Math.max(toY == null ? 2 : 3 /* (his head has to get over the edge of each step) */, height);
        int up = toY == null ? 0 : Integer.signum(toY - from.getY()), n = 0; for (int x = 0; x < this.width; x++) { int y = 0; while (y < this.height && !solid(g, from.relative(right(), x).above(y))) y++; n = Math.max(n, y); } first = n > (up > 0 ? 2 : 1) && solid(g, from.relative(way).above(up)) ? n : this.height; row(from); }
    /** How high its first row is: where that's the end of a tunnel, as high as that one. (12-25 02:33:56: stairs four high out of one of three, and it lost the last of its roof) */
    private final int first;

    /** When he began each row. */
    private final List<Integer> times = new ArrayList<>();
    /** By the pace of the last rows he dug, once there are two. (shortcut: stairs that go level over a cave take longer than it says) */
    @Override public double left(ClaudeEntity g) {
        int n = times.size() - 1, k = Math.max(digs, n - 6); if (digs < 0 || n - k < 2) return -1; double each = (times.get(n) - times.get(k)) / (double) (n - k);
        return each * (toY == null ? length - rows.size() : Math.abs(toY - last().getY())) + Math.max(0, each - (g.tickCount - times.get(n)));
    }
    @Override public End soon(ClaudeEntity g) { return End.done(says(g)); }
    @Override public String now() { return "digging " + (toY == null ? "a tunnel " : "stairs ") + way.getName() + ", row " + rows.size() + " at " + Job.xyz(last()) + (now == null ? "" : ", " + now.now()); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (home == null) { home = g.blockPosition(); Body.of(g).tunnel = this; } while (times.size() < rows.size()) times.add(g.tickCount);
        if (!open) { var in = Shut.closed(g); String no = in == null ? null : out(g, in); open = in == null; if (no != null) return stops = End.cant(no); } // (till it is open: the skeleton behind it he heard 0.3 s after he had begun, death 1 of 12-23 16:01)
        for (long since = System.nanoTime(); stops == null; ) { if (late(since)) return null; // (the next piece begins in the tick the last one ended)
            if (!back && (now instanceof DigOut || now instanceof Walk) && runs(g)) continue; // (what a block he broke let in, before the next one, and before he steps in there)
            if (now != null) { End e = now.tick(g, k); if (e == null) return null; over(g, e); now = null; back = false; continue; }
            if (next(g)) { if (now == null) return null; continue; }
            boolean there = toY == null ? rows.size() >= length : last().getY() == toY; if (there && !g.blockPosition().equals(last())) { BlockPos p = last(); now = new Walk(() -> p, 0); continue; }
            if (there) stops = End.done(says(g)); else { rows.subList(Math.max(0, rows.size() - 2), rows.size()).forEach(r -> shell(r).forEach(left::remove)); row(on(g)); } // (what he couldn't close from this row he tries once more from the next: a step lower he sees up under what hangs over it)
        }
        return stops;
    }
    /** He's shut in there, and the next three rows go out into open space he has seen, or to one that's after him: what and who is there, and to which sides he has seen no opening; null: no such thing. */
    private String out(ClaudeEntity g, Set<BlockPos> in) {
        int up = toY == null ? 0 : Integer.signum(toY - last().getY()); Predicate<BlockPos> cave = p -> !in.contains(p) && gone(g, p);
        var rows = java.util.stream.IntStream.range(0, 3).boxed().flatMap(n -> cells(last().relative(way, n).above(n * up))).toList(); BlockPos at = rows.stream().filter(cave).findFirst().orElse(null); String who = Tools.after(g);
        if (at == null && Perception.known(g, net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(8), m -> m instanceof net.minecraft.world.entity.monster.Enemy && rows.stream().anyMatch(p -> p.closerToCenterThan(java.util.Objects.requireNonNullElse(Perception.believedAt(g, m), m.position()), 2))).isEmpty()) return null;
        String rock = Stream.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.DOWN).filter(d -> d != way && java.util.stream.IntStream.range(1, 5).noneMatch(n -> { BlockPos p = g.blockPosition().relative(d, n); return cave.test(p) || d != Direction.DOWN && cave.test(p.above()); })).map(Direction::getName).collect(java.util.stream.Collectors.joining(", "));
        return "you're shut in, and that way you'd open it: " + (at == null ? "one of them is right behind that wall" : "at " + Job.xyz(at) + " is open cave") + (who.isEmpty() ? "" : ". Outside: " + who.substring(6)) + ". It isn't open yet. " + (rock.isEmpty() ? "To no side is it all rock" : "No opening that you've seen: " + rock) + ". With `open` it goes out there all the same";
    }
    private void over(ClaudeEntity g, End e) {
        if (now instanceof DigOut) cells(last()).filter(wet::contains).forEach(p -> { for (Direction d : Direction.values()) left.remove(p.relative(d)); }); // (what stood in his way to the walls beside it was his own block)
        if (now instanceof PickUp) had.add(thing);
        else if (now instanceof Place) { if (!e.ok()) left.put(at, e.says()); else if (g.level().getBlockState(at).is(Blocks.WALL_TORCH)) lit++; else { closed++; left.remove(at.above()); if (path.contains(at)) wet.add(at); } }
        else if (now instanceof Dig) { if (e.ok()) holes.add(at); else left.put(at, e.says()); }
        else if (!e.ok() && now instanceof DigOut && !poor.isEmpty() && clear(g)) { poorer = e.says(); Body.tell(g, "Row " + rows.size() + " of your tunnel: " + poorer + ". You go on where there's room.", true); }
        else if (!e.ok() && now != peek /* (what he can't look at stays unseen, the tunnel goes on) */ && (back || !(now instanceof Walk && !clear(g)))) /* (come down again since: he digs that out too) */ stops = End.cant("row " + rows.size() + " at " + Job.xyz(last()) + ": " + (now instanceof Walk && cells(last()).anyMatch(poor::contains) ? poorer : e.says()));
        if (!e.ok()) Body.why(g, e.says(), "tunnel row {}: {} not done: {} (Tunnel.over)", rows.size(), now.now(), e.says());
    }
    private String says(ClaudeEntity g) {
        var open = left.entrySet().stream().filter(e -> !solid(g, e.getKey()) && (holes.contains(e.getKey()) || rows.stream().anyMatch(r -> shell(r).contains(e.getKey())))).toList();
        return rows.size() + " rows; the last is at " + Job.xyz(last()) + (closed > 0 ? ". You closed it with " + closed + " blocks" : "") + (lit > 0 ? ". Torches: " + lit : "") + (open.isEmpty() ? "" : ". Still open: " + open.size() + ", like " + Job.xyz(open.get(0).getKey()) + ": " + open.get(0).getValue()) + (dark > 0 ? ". Dark: you have no torch" : "");
    }

    // ------------------------------------------------------------------ its rows

    private BlockPos last() { return rows.get(rows.size() - 1); }
    private Direction right() { return way.getClockWise(); }
    private void row(BlockPos feet) { rows.add(feet.immutable()); cells(feet).forEach(p -> path.add(p.immutable())); }
    private Stream<BlockPos> cells(BlockPos feet) { return BlockPos.betweenClosedStream(feet, feet.relative(right(), width - 1).above((rows.isEmpty() || feet.equals(rows.get(0)) ? first : height) - 1)).map(BlockPos::immutable); }
    /** Where the next row goes: a step on, up or down when it's stairs; level over a hole, but for one block deep that he sees the bottom of: that gets filled. */
    private BlockPos on(ClaudeEntity g) {
        BlockPos p = last().relative(way); if (toY == null || toY == p.getY()) return p; if (toY > p.getY()) return p.above();
        for (int x = 0; x < width; x++) { BlockPos f = p.relative(right(), x).below(2); if (gone(g, f) && (!Way.seen(g, f.below()) || !solid(g, f.below()) || !g.level().getFluidState(f).isEmpty())) return p; }
        return p.below();
    }
    /** (Through an open cell over it too: from just past the last edge his own floor hid the hole ahead of him, and he planned a step down into the air.) */
    private boolean gone(ClaudeEntity g, BlockPos p) { return !solid(g, p) && (Way.seen(g, p) || !solid(g, p.above()) && Way.seen(g, p.above())); }
    /** The floor of a cell he has dug out too: he looks down over the edge before he steps in. */
    /** Ore in his way that gives him nothing: it stays, he hears of it and goes round it if there's room. (Broken with a pick that doesn't mine it, it's gone.) */
    private final Set<BlockPos> poor = new HashSet<>(); private String poorer = "";
    /** Kinds of it he has sent himself on through: that holds for the tunnel, wherever the next call goes on in it. (Dragon run 12-25, 23:57:36) */
    private final Set<net.minecraft.world.level.block.Block> goes = new HashSet<>();
    private boolean clear(ClaudeEntity g) { return cells(last()).noneMatch(p -> solid(g, p) && !poor.contains(p)); }
    private boolean sees(ClaudeEntity g, BlockPos p) { return Way.seen(g, p) || path.contains(p.above()); }
    private static boolean solid(ClaudeEntity g, BlockPos p) { return !g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); }

    // ------------------------------------------------------------------ what this row lacks

    /** What's to do in the row he's at and the two behind it, into `now`; false: nothing, on to the next. */
    private boolean next(ClaudeEntity g) {
        ServerLevel l = g.serverLevel(); Order mind = Body.order(g); BlockPos feet = last(); Vec3 eye = g.getEyePosition(); List<BlockPos> near = rows.subList(Math.max(0, rows.size() - 3), rows.size()), cells = near.stream().flatMap(this::cells).toList();
        if (!rock && looked < rows.size()) { looked = rows.size(); List<BlockPos> free = cells(feet).filter(p -> !solid(g, p)).toList(); air.addAll(free); rock = free.isEmpty(); }
        if (runs(g)) return true; if (lake != null) { stops = End.cant(lake + ". " + says(g)); return true; }
        for (BlockPos r : near) { var box = BoundingBox.encapsulatingPositions(cells(r).filter(p -> solid(g, p) && !poor.contains(p)).toList()).orElse(null); if (box == null) continue; /* (no more than that: a torch in the open part of it stays) */ if (digs < 0) digs = rows.size() - 1; now = new DigOut(new BlockPos(box.minX(), box.minY(), box.minZ()), new BlockPos(box.maxX(), box.maxY(), box.maxZ()), rows.size() > 1).way().leaves(poor, goes); return true; }
        if (digs < 0) return walk(g); // (nothing dug yet: it's open ground he goes over)
        boolean airy = false; for (int x = 0; x < width; x++) { BlockPos f = feet.relative(right(), x).below(); if (open(g, f)) { if (holes.contains(f) && (ore(g, eye) || peek(g) || shut(g, p -> cells(feet).noneMatch(p.above()::equals))) /* (that hole he made himself: first what else shows in it) */ || fill(g, f, true) || fill(g, f.below(), true)) return true; airy = true; } } // (out in the open a step up hangs on the block under it)
        if (airy && level()) return next(g);
        if (ore(g, eye) || walk(g)) return true;
        var lies = Perception.known(g, ItemEntity.class, g.getBoundingBox().inflate(6), i -> !had.contains(i) && !mind.off(i.getItem()) && (holes.contains(i.blockPosition()) || path.contains(i.blockPosition()) && cells(feet).noneMatch(i.blockPosition()::equals)));
        if (!lies.isEmpty()) { thing = lies.stream().min(Comparator.comparingDouble(g::distanceToSqr)).get(); now = new PickUp(thing, false); return true; }
        if (peek(g) || shut(g, p -> true)) return true;
        // then what's open in the shell, unless he said to keep his hands off that
        if (mind.off(Blocks.AIR.defaultBlockState())) return torch(g, near);
        for (BlockPos r : near) if (rows.indexOf(r) >= digs) for (BlockPos p : shell(r)) if (open(g, p) && Stream.of(Direction.DOWN, right(), right().getOpposite()).noneMatch(d -> air.contains(p.relative(d))) && (p.getY() == r.getY() && Stream.of(Direction.values()).noneMatch(d -> d != Direction.UP && solid(g, p.relative(d))) && fill(g, p.below(), false) /* (down a stair the lowest hangs on nothing: one beside the floor first, while he can still lean out there, and up from it) */ || fill(g, p, false))) return true;
        if (torch(g, near)) return true;
        return cells.stream().anyMatch(p -> !l.getFluidState(p).isEmpty() && l.getFluidTicks().hasScheduledTick(p, l.getFluidState(p).getType())); // (all closed, and it's still running off: he waits for that)
    }
    /** All the ore he sees from here and can reach; out of his row, in the hole some left, only what that one goes on with. */
    private boolean ore(ClaudeEntity g, Vec3 eye) {
        if (!g.onGround() && !g.isInWater() && !g.onClimbable()) return true; boolean in = cells(last()).anyMatch(g.blockPosition()::equals); // (up in a jump for a drop he sees ore that he doesn't from the ground, and falling into the hole under him he hasn't seen yet what's in it)
        into.forEach(p -> Way.seen(g, p));
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(eye).offset(-5, -5, -5), BlockPos.containing(eye).offset(5, 5, 5))) {
            BlockState s = g.level().getBlockState(p); if (!s.is(Tags.Blocks.ORES) || left.containsKey(p) || path.contains(p) || ahead(p) || !in && Stream.of(Direction.values()).noneMatch(d -> holes.contains(p.relative(d))) || Dig.sight(g, eye, p) == null || !Dig.gets(s, Dig.best(g, s)) || Body.stays(g, p.immutable()) != null) continue;
            at = p.immutable(); now = new Dig(at, Body.order(g).foot); return true;
        }
        return false;
    }
    /** Before he closes one of the holes that left: a side of it he hasn't seen he goes and looks at. (12-25 02:36:46: the last of a vein, walled in) */
    private boolean peek(ClaudeEntity g) {
        for (BlockPos h : holes) if (!solid(g, h)) for (Direction d : Direction.values()) { BlockPos q = h.relative(d); if (solid(g, q) && !path.contains(q) && !Way.seen(g, q) && into.add(q)) { now = peek = new Walk(() -> q, 6, v -> Dig.sight(g, v.add(0, g.getEyeHeight(), 0), q) != null, false).known(Body.order(g).foot); return true; } }
        return false;
    }
    /** Those holes, the deepest first, unless he said to keep his hands off that. */
    private boolean shut(ClaudeEntity g, Predicate<BlockPos> which) {
        return !Body.order(g).off(Blocks.AIR.defaultBlockState()) && holes.stream().filter(which).sorted(Comparator.comparingDouble((BlockPos p) -> p.distToCenterSqr(g.getEyePosition())).reversed()).toList().stream().anyMatch(p -> fill(g, p, false));
    }
    /** Cells of his own he has filled once to get water out of them. */
    private final Set<BlockPos> wet = new HashSet<>();
    /** Filled and dug free again it would be as wet as before: two sources beside it make a new one (FlowingFluid.getNewLiquid). (18:01:24 on 12-24: 55 times in 45 s; stage 3187) */
    private boolean anew(ClaudeEntity g, BlockPos p) { return wet.contains(p) && Direction.Plane.HORIZONTAL.stream().map(d -> g.level().getFluidState(p.relative(d))).filter(f -> f.is(FluidTags.WATER) && f.isSource()).count() > 1; }
    /** Lava and water: the cell it stands in is filled, in his way or beside it. */
    private boolean runs(ClaudeEntity g) {
        for (BlockPos r : rows.subList(Math.max(0, rows.size() - 3), rows.size())) for (BlockPos p : cells(r).toList()) {
            if (g.level().getFluidState(p).isSource() && !anew(g, p) && fill(g, p, true)) return true;
            for (Direction d : Direction.values()) { BlockPos q = p.relative(d); var f = g.level().getFluidState(q); if (!path.contains(q) && (f.is(FluidTags.LAVA) || !f.isEmpty() && !solid(g, p)) && fill(g, q, true)) return true; }
        }
        return false;
    }
    /** The step down he has just dug goes through a cave's roof, and beside its floor there's nothing a block would hold to: that row goes level, its floor on the one before. (Dragon run 12-24, 08:01:55, stage 3173) */
    private boolean level() {
        int n = rows.size(); BlockPos p = last(); if (p.getY() >= (n > 1 ? rows.get(n - 2) : home).getY()) return false;
        ClaudeMod.LOGGER.info("[Claude body] tunnel row {} at {}: no floor to be had there, it goes level (Tunnel.level)", n, Job.xyz(p)); for (int x = 0; x < width; x++) path.remove(p.relative(right(), x)); rows.remove(n - 1); row(p.above()); return true;
    }
    private boolean walk(ClaudeEntity g) {
        BlockPos f = last(); for (int x = 0; x < width; x++) if (g.blockPosition().equals(f.relative(right(), x))) return false;
        BlockPos p = java.util.stream.IntStream.range(0, width).mapToObj(x -> f.relative(right(), x)).min(Comparator.<BlockPos, Boolean>comparing(q -> poor.contains(q) || poor.contains(q.above())) /* (beside the ore that stays) */.thenComparingDouble(q -> q.distToCenterSqr(g.position()))).get(); boolean in = digs >= 0 && rows.size() > 1 && path.contains(g.blockPosition()) /* (out of it, up on blocks of his to fetch what fell, he comes back as he can) */; now = new Walk(() -> p, 0, null, in).known(in); return true;
    }
    /** In one of the next rows, if it goes on as it does: his pick gets there anyway. */
    private boolean ahead(BlockPos p) {
        int n = (p.getX() - last().getX()) * way.getStepX() + (p.getZ() - last().getZ()) * way.getStepZ(), side = (p.getX() - last().getX()) * right().getStepX() + (p.getZ() - last().getZ()) * right().getStepZ(), y = p.getY() - last().getY() - (toY == null ? 0 : n * Integer.signum(toY - last().getY()));
        return n > 0 && side >= 0 && side < width && y >= 0 && y < height;
    }
    /** Floor, walls from below, roof. */
    private List<BlockPos> shell(BlockPos feet) {
        List<BlockPos> out = new ArrayList<>(); for (int x = 0; x < width; x++) out.add(feet.relative(right(), x).below());
        for (int y = 0; y < height; y++) { out.add(feet.above(y).relative(right(), -1)); out.add(feet.above(y).relative(right(), width)); }
        for (int x = 0; x < width; x++) out.add(feet.relative(right(), x).above(height)); return out;
    }
    /** A hole in it: he sees it's open, and there's no open sky over it (a floor is made there too). */
    private boolean open(ClaudeEntity g, BlockPos p) {
        return !path.contains(p) && !solid(g, p) && sees(g, p) && (path.contains(p.above()) || p.getY() < g.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()));
    }
    /** Rubble into that cell, else what else is soon dug again and doesn't burn; false: nothing it would hold to, or it has been tried. must: he can't go on without. What else is open stays so when there's no more on him than the steps up ahead may take. */
    private boolean fill(ClaudeEntity g, BlockPos p, boolean must) {
        boolean hot = g.level().getFluidState(p).is(FluidTags.LAVA); if (solid(g, p) /* (it is already: 349,104 times over in the dragon run of 12-26 01:11:01) */ || left.containsKey(p) || !sees(g, p) || !hot && Stream.of(Direction.values()).noneMatch(d -> solid(g, p.relative(d)))) return false;
        var in = inside(g); if (in.isEmpty()) { BlockPos b = rows.size() > 1 ? rows.get(rows.size() - 2) : home; now = new Walk(() -> b, 0, null, false); return back = true; } // (washed out of it: back in first)
        if (!in.contains(p) && Stream.of(Direction.values()).noneMatch(d -> in.contains(p.relative(d)) || !solid(g, p.above()) && in.contains(p.above().relative(d)) /* (what a step hangs on lies one deeper) */)) return false; // (shut off from him already)
        String who = must || hot ? null : beyond(g, p); if (who != null) { left.put(p, who + " stands behind it"); return false; }
        var inv = g.getInventory(); int has = Walk.count(g, Tunnel::fills), rest = toY == null ? 0 : 2 * width * Math.max(0, toY - last().getY());
        if (!must && has <= rest) { left.put(p, has == 0 ? none(g) : "you keep your last " + has + " blocks for the steps ahead"); return false; }
        int slot = Walk.block(g, Tunnel::fills); var item = slot < 0 ? null : inv.getItem(slot).getItem();
        if (item == null) { stops = End.cant("row " + rows.size() + ": " + Job.xyz(p) + " has to be closed, and " + none(g)); return true; }
        at = p.immutable(); if (hot) { // (no click on it from here: the cell it comes in by, rather than a step in under it)
            var t = new ItemStack(item); Predicate<BlockPos> clicks = q -> Place.in(g, q) == null && Place.click(g, g.getEyePosition(), q, t, s -> true) != null; if (!clicks.test(p)) at = in.stream().filter(q -> q.distManhattan(p) == 1 && q.getY() <= p.getY() /* (up it doesn't come) */ && clicks.test(q)).findFirst().orElse(at);
            BlockPos more = Stream.of(p.above(), p.relative(way), p.relative(way.getOpposite())).filter(lava::contains).findFirst().orElse(null); lava.add(p.immutable());
            if (!at.equals(p) || more != null && path.contains(p)) lake = "row " + rows.size() + " at " + Job.xyz(last()) + " leads into lava: it's at " + Job.xyz(p) + (more == null ? "" : " and was at " + Job.xyz(more) + " too");
        }
        ClaudeMod.LOGGER.info("[Claude body] tunnel row {} at {}: {} at {} gets {}{} (Tunnel.fill)", rows.size(), Job.xyz(last()), Way.name(g.level().getBlockState(p)), Job.xyz(p), Job.id(item), at.equals(p) ? "" : " at " + Job.xyz(at) + ", where it comes in");
        now = new Place(at, (BlockItem) item, s -> true, Job.id(item), !path.contains(at.above()) && !path.contains(at.above(2))).only(v -> BlockPos.betweenClosedStream(g.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(v.add(0, 0.2, 0)).deflate(0.01)).anyMatch(in::contains)) /* (a floor he sets from its edge, as a bridge: leaning out he's still in there with a part of him) */; return true; // (from in here: for one block of the wall he went out over the hill and in by the cave, 106 steps)
    }
    /** Who that hole leads to, of those he knows are near and who aren't in here with him; null: nobody. It may be their only way out. (12-28 22:50:35: he walled one in who had no pickaxe) shortcut: eight blocks round it, more once somebody farther off is shut in */
    private String beyond(ClaudeEntity g, BlockPos p) {
        var near = new AABB(p).inflate(8); var them = g.level().getEntitiesOfClass(Player.class, near, w -> w != g && !w.isSpectator() && com.claudemod.entity.life.Whereabouts.aware(g, w) && !path.contains(w.blockPosition())); /* (their name tag shows through the rock) */ if (them.isEmpty()) return null;
        Set<BlockPos> in = new HashSet<>(Set.of(p)); var todo = new ArrayDeque<>(in);
        for (BlockPos q; (q = todo.poll()) != null; ) { for (Player w : them) if (w.blockPosition().equals(q)) return w.getGameProfile().getName(); for (Direction d : Direction.values()) { BlockPos n = q.relative(d); if (near.contains(Vec3.atCenterOf(n)) && !path.contains(n) && !solid(g, n) && in.add(n)) todo.add(n); } }
        return null;
    }
    /** Where he found lava; and that his way leads on into it, more than a pocket or none he could close where it lies: whether to go on is his to say. (Dragon run 12-24, 09:14, death 3) */
    private final Set<BlockPos> lava = new HashSet<>(); private String lake;
    private static String none(ClaudeEntity g) { return "there's no block on you" + Walk.but(g, Tunnel::fills) + " to do it with (what burns, falls or takes long to dig again doesn't count)"; }
    /** Rock and dirt, and what else is soon dug again (nether bricks, not his obsidian or iron). */
    private static boolean fills(ItemStack t) { return rubble(t) || Walk.builds(t) && !Walk.burns(t) && ((BlockItem) t.getItem()).getBlock().defaultDestroyTime() < 3; }
    /** The open cells of his tunnel that hang together with the one he's in: he closes it from in there. (Death 5 of 12-23 20:58: to a hole his own stone had shut off already he went out through it, into a flooded shaft, and set the next one between himself and his stairs.) */
    private Set<BlockPos> inside(ClaudeEntity g) {
        Set<BlockPos> in = new HashSet<>(); var todo = new ArrayDeque<BlockPos>(); for (BlockPos p : List.of(g.blockPosition(), g.blockPosition().above())) if ((path.contains(p) || holes.contains(p) || p.equals(home)) && in.add(p)) todo.add(p);
        for (BlockPos p; (p = todo.poll()) != null; ) for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if ((path.contains(q) || holes.contains(q) || q.equals(home)) && !solid(g, q) && in.add(q)) todo.add(q); }
        return in;
    }
    /** Where he stood as he began. back: he's on his way back in there, and closes nothing before that. */
    private BlockPos home; private boolean back;
    static boolean rubble(ItemStack t) {
        if (!(t.getItem() instanceof BlockItem i) || i.getBlock() instanceof FallingBlock) return false; BlockState s = i.getBlock().defaultBlockState();
        return s.is(Tags.Blocks.COBBLESTONES) || s.is(Tags.Blocks.STONES) || s.is(Tags.Blocks.NETHERRACKS) || s.is(Tags.Blocks.END_STONES) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BASE_STONE_NETHER) || s.is(BlockTags.DIRT);
    }
    private boolean torch(ClaudeEntity g, List<BlockPos> near) { return near.stream().anyMatch(r -> rows.indexOf(r) >= digs && torch(g, r)); }
    /** On the right, one up, where none nearer than that many rows shines on it, whoever hung the last. */
    private boolean torch(ClaudeEntity g, BlockPos feet) {
        int r = every - 1, a = Math.min(r, 5), x = way.getAxis() == Direction.Axis.X ? r : a, z = way.getAxis() == Direction.Axis.X ? a : r; if (r < 0 || Body.order(g).off(new ItemStack(Items.TORCH))) return false;
        BlockPos p = feet.relative(right(), width - 1).above(); if (left.containsKey(p) || !g.level().getBlockState(p).isAir() || !solid(g, p.relative(right())) || p.getY() >= g.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ())) return false;
        if (BlockPos.betweenClosedStream(p.offset(-x, -a, -z), p.offset(x, a, z)).anyMatch(q -> (g.level().getBlockState(q).is(Blocks.WALL_TORCH) || g.level().getBlockState(q).is(Blocks.TORCH)) && g.level().clip(new ClipContext(Vec3.atCenterOf(p), Vec3.atCenterOf(q), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, g)).getType() == HitResult.Type.MISS)) return false;
        if (Place.slot(g, t -> t.is(Items.TORCH)) < 0) { if ((rows.size() - 1 - digs) % every == 0 && feet.equals(last())) dark++; return false; }
        at = p; now = new Place(p, (BlockItem) Items.TORCH, s -> s.is(Blocks.WALL_TORCH) && s.getValue(WallTorchBlock.FACING) == right().getOpposite(), "torch", true); return true;
    }
}
