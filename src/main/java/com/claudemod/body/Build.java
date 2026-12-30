package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.PlaceAim;
import com.claudemod.mind.Job;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A given design, cell by cell, from the lowest course up. What to build, of what and where is all in the call. */
final class Build implements Move {
    static final Act ACT = new Act("build", "Build a design of yours, every cell of it given. What stands in its cells goes first, then it's set from the lowest course up; towers and planks you only set to reach it come down again. What's right already stays, so the same call goes on with one that's half done.",
        "{\"type\":\"object\",\"properties\":{\"blocks\":{\"type\":\"array\",\"items\":{\"type\":\"string\"},\"description\":\"lines as for /setblock and /fill: \\\"x y z block\\\" or \\\"x y z x y z block\\\", like \\\"10 64 5 14 64 9 oak_planks\\\" or \\\"12 65 5 oak_door[facing=south]\\\". A later line goes over an earlier one, air keeps a cell empty\"}," + Order.SAYS + "},\"required\":[\"blocks\"]}",
        (m, in) -> { List<String> lines = new ArrayList<>(); if (in.has("blocks") && in.get("blocks").isJsonArray()) in.getAsJsonArray("blocks").forEach(l -> lines.add(l.getAsString())); if (lines.isEmpty()) return "failed: `blocks` is a list of lines, like \"10 64 5 14 64 9 oak_planks\".";
            try { return new Build(m.g, read(m.g.serverLevel(), lines)); } catch (IllegalArgumentException e) { return "failed: " + e.getMessage(); } });

    private final ClaudeEntity me; private final Map<BlockPos, BlockInput> cells; private Move now; private BlockPos at;
    /** On foot first; what he can't get to that way, with his hands: what he sets for it is none of the design's. */
    private Walk any; private boolean foot = true, did, tidied; /** What of his own he couldn't take back, and why. */ private String stands = ""; private final Set<BlockPos> before; private final Map<BlockPos, String> left = new HashMap<>(); private final Map<BlockPos, Integer> times = new HashMap<>();
    private Build(ClaudeEntity g, Map<BlockPos, BlockInput> cells) { me = g; this.cells = cells; Predicate<BlockPos> stands = p -> cells.containsKey(p) && !cells.get(p).getState().isAir() && right(g, p, cells.get(p)); Body.order(g).keeps = p -> stands.test(p) && !again(g, p); Body.order(g).sets = p -> stands.test(p) && again(g, p) && times.getOrDefault(p, 0) < 2; /* (once through it; a cell that goes each time he passes never gets done) */ before = Set.copyOf(Body.of(g).set.keySet()); Way w = new Way(g); cells.keySet().forEach(p -> w.seen(p.getX(), p.getY(), p.getZ())); tunnels = Lane.through(g, cells.keySet().stream().filter(p -> !cells.get(p).getState().isAir()).collect(Collectors.toSet())); way = com.claudemod.entity.life.Trod.blocks(g, off().stream().filter(p -> !cells.get(p).getState().getCollisionShape(g.level(), p).isEmpty() && FarSight.is(g, p).getCollisionShape(g.level(), p).isEmpty()).collect(Collectors.toSet())); } // (a look over it all, before the walls hide what's inside)

    /** Dug away on his way he could set it once more: there's one on him, or it comes out of it. (A diamond ore in the rock, as drawn: he went through it) */
    private final Map<BlockState, Boolean> back = new HashMap<>();
    private boolean again(ClaudeEntity g, BlockPos p) { BlockState s = FarSight.is(g, p); Item it = PlaceAim.sets(g, p, s); return g.getInventory().contains(t -> t.is(it)) || back.computeIfAbsent(s, x -> net.minecraft.world.level.block.Block.getDrops(s, g.serverLevel(), p, null, g, Dig.best(g, s)).stream().anyMatch(t -> t.is(it))); }

    /** Left for now, and why: into the log, or nobody can say later why a cell came last. (Main, 12-29 18:23) */ private void leave(BlockPos p, String why) { left.put(p, why); ClaudeMod.LOGGER.info("[Claude body] building: {} left for now, {} of {} as drawn: {} (Build.leave)", Job.xyz(p), cells.size() - off().size(), cells.size(), why); }
    private List<BlockPos> off() { return cells.keySet().stream().filter(p -> !right(me, p, cells.get(p))).toList(); }
    /** Before he begins, without the count: that line heads every word about the job, and "0 of 17" stood over 13 set ones. */
    @Override public String now() { return "building" + (begun ? ", " + (cells.size() - off().size()) + " of" : "") + " " + cells.size() + " cells" + (begun ? " as drawn" : "") + lacks() + (now == null ? "" : ", " + now.now()); }
    private boolean begun; /** What of it would stand where others walk. */ private String way;
    @Override public End soon(ClaudeEntity g) { var off = off(); return off.isEmpty() ? End.done("all " + cells.size() + " cells as drawn") : End.cant(cells.size() - off.size() + " of " + cells.size() + " cells as drawn. Not yet: " + off.stream().limit(8).map(Job::xyz).collect(Collectors.joining(", ")) + (off.size() > 8 ? " and " + (off.size() - 8) + " more" : "")); }
    /** What it takes that isn't on him. */
    private String lacks() {
        String n = takes(me, cells).entrySet().stream().map(e -> Map.entry(Job.id(e.getKey()), e.getValue() - me.getInventory().countItem(e.getKey()))).filter(e -> e.getValue() > 0).sorted(Map.Entry.comparingByKey()).map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(", "));
        return n.isEmpty() ? "" : ", " + n + " short";
    }

    @Override public End tick(ClaudeEntity g, Keys k) {
        begun = true; ServerLevel l = g.serverLevel(); if (!way.isEmpty()) { Body.tell(g, "Of what you're beginning to build, " + way, true); way = ""; } Body.of(g).set.keySet().removeAll(cells.keySet()); // (a bridge that's part of it stays)
        for (long since = System.nanoTime(); ; ) { if (late(since)) return null; // (the next one begins in the tick the last one ended)
            if (dark && Way.seen(g, at)) { did = true; dark = false; now = null; }
            if (now != null) {
                End e = now.tick(g, k); if (e == null) return null; if (dark && now instanceof Walk) { if (Dig.sight(g, g.getEyePosition(), at) != null) Body.saw(g, at); /* (a corner of it past another block is enough: "seen" by itself asks for the middle of a side, and he dug his portal's own floor out to look) */ else now = new Dig(at, foot); continue; } // (not to be seen from beside it either: under snow, or in rock)
                if (now == any) { if (!e.ok()) { cells.keySet().stream().filter(p -> inTheWay(g, p, cells.get(p))).forEach(p -> left.putIfAbsent(p, e.says())); any = null; } }
                else if (now instanceof Tidy) { tidied = true; if (!e.ok()) stands = ". Then " + e.says(); } else if (now instanceof Walk) { if (!e.ok()) ClaudeMod.LOGGER.info("[Claude body] building: not up onto it, he goes on from beside it: {} (Build.tick)", e.says()); } else if (e.ok()) { did = true; if (prop != null) Body.of(g).set.put(FarSight.real(g, prop), FarSight.is(g, prop).getBlock()); else if (now instanceof Place || cells.get(at).getState().isAir()) { times.merge(at, 1, Integer::sum); if (now instanceof Place) { Way.seen(g, at.above()); Way.seen(g, at.above(2)); } /* (what's over it he sees as he sets it: `also`) */ } } else if (foot && now instanceof Place && prop == null && deep.containsKey(at) && hands.add(at)) { now = place(false); continue; /* (with his hands right away: what's next would shut it off) */ } else { leave(at, e.says()); if (dark && foot) cells.keySet().stream().filter(p -> !Way.seen(g, p)).forEach(p -> left.putIfAbsent(p, e.says())); /* (on foot the others neither: a look for a way each, that's the server standing still) */ } dark = false; prop = null; now = null;
            }
            if (at != null && Reflex.falls(g, at)) return null; // (gravel on its way down into it)
            var out = cells.keySet().stream().filter(p -> !left.containsKey(p) && inTheWay(g, p, cells.get(p))).toList(); at = DigOut.next(g, out, left, true);
            if (at != null && foot && any == null && Dig.sight(g, g.getEyePosition(), at) == null) { BlockPos to = at; now = any = new Walk(() -> to, 6 + Math.sqrt(out.stream().mapToDouble(to::distSqr).max().orElse(0)), v -> { Vec3 eye = Dig.eye(g, v); return out.stream().anyMatch(p -> Dig.sight(g, eye, p) != null); }, true).known(true); continue; } // (one way for all of them, to where he gets at the first: by the top layer first, each cell with a look for a way of its own, he stood 33 s before the first of 364)
            if (at != null) { any = null; if (times.containsKey(at) && !(FarSight.is(g, at).getBlock() instanceof net.minecraft.world.level.block.Fallable) && PlaceAim.same(FarSight.is(g, at), cells.get(at).getState())) leave(at, Way.name(FarSight.is(g, at)) + " came back into it after you cleared it"); else { BlockState old = FarSight.is(g, at), to = cells.get(at).getState(); if (!to.isAir() && !old.is(to.getBlock()) && Owners.work(g, at) != null) was.put(at, old.getBlock()); now = new Dig(at, foot); } continue; } // (snow falls again, a vine grows on: once is enough, or he never gets done)
            if (deep == null) deep = deep(l); BlockPos hid = deep.keySet().stream().filter(p -> !left.containsKey(p) && !Way.seen(g, p)).findFirst().orElse(null); if (hid != null) { if (look(hid)) return null; continue; } // (before he shuts it off)
            at = next(g, left.keySet());
            if (at != null && !deep.containsKey(at) && up != at.getY() && climbs(g, at.getY())) { up = at.getY(); now = new Walk(() -> new BlockPos(at.getX(), up, at.getZ()), 6, v -> v.y > up - 0.1 && cells.containsKey(BlockPos.containing(v)), true).known(true); continue; }
            if (at != null) {
                if (times.getOrDefault(at, 0) > 2) { leave(at, "it's your only way to another of its cells, and went each time"); continue; }
                now = place(foot); continue;
            }
            if (!left.isEmpty() && (did || foot)) { if (!did) foot = false; did = false; left.clear(); continue; } // (what's there now may be what it lacked; and when nothing on foot is left, with his hands)
            BlockPos unseen = cells.keySet().stream().filter(p -> !left.containsKey(p) && !Way.seen(g, p)).min(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparingDouble(p -> p.distToCenterSqr(g.getEyePosition()))).orElse(null);
            if (unseen != null) { if (look(unseen)) return null; continue; }
            var hang = course(g, left.keySet(), true);
            if (!hang.isEmpty()) { // (nothing's beside them that a click sets them against: blocks of his first, and `tidy` takes those back)
                Step to = prop(g, hang); var need = takes(g, cells); var inv = g.getInventory(); java.util.function.ToIntFunction<Item> spare = i -> Math.max(0, inv.countItem(i) - need.getOrDefault(i, 0)); int slot = Walk.block(g, t -> Tunnel.rubble(t) && spare.applyAsInt(t.getItem()) > 0), has = slot < 0 ? 0 : inv.items.stream().filter(Tunnel::rubble).map(ItemStack::getItem).distinct().mapToInt(spare).sum();
                if (to == null || has < to.n) { String says = "there's nothing beside it to set it against as it's drawn" + (to == null ? "" : "; that takes " + to.n + (to.n == 1 ? " block" : " blocks") + " of stone or dirt there first, and you have " + (has == 0 ? "none" : "only " + has) + " to spare"); hang.forEach(p -> leave(p, says)); continue; } // (known before the first one goes down)
                at = to.of; prop = to.to; Item with = inv.getItem(slot).getItem();
                ClaudeMod.LOGGER.info("[Claude body] building: {} hangs free, {} at {} to set it against (Build.tick)", Job.xyz(at), Job.id(with), Job.xyz(prop)); now = new Place(prop, (BlockItem) with, s -> true, Job.id(with), foot).said(); continue;
            }
            if (!tidied) { now = new Tidy(p -> !before.contains(p), true); continue; }
            var off = cells.keySet().stream().filter(p -> !right(g, p, cells.get(p))).toList(); String also = also(g) + rest(g, was, cells::containsKey) + stands; if (off.isEmpty()) return End.done("all " + cells.size() + " cells as drawn" + also);
            var seen = off.stream().filter(p -> Way.seen(g, p)).toList(); String says = cells.size() - off.size() + " of " + cells.size() + " cells as drawn" + lacks() + (seen.size() < off.size() ? ", " + (off.size() - seen.size()) + " you haven't seen" : ""); BlockPos p = Stream.concat(seen.stream(), off.stream()).filter(left::containsKey).findFirst().orElse(seen.isEmpty() ? null : seen.get(0)); if (p == null) return End.cant(says + also);
            return End.cant(says + ". Not at " + Job.xyz(p) + ": " + left.getOrDefault(p, !cells.get(p).getState().isAir() && PlaceAim.same(FarSight.is(g, p), cells.get(p).getState()) && Way.seen(g, p) ? "the " + Way.name(FarSight.is(g, p)) + " stands, but with " + cells.get(p).getDefinedProperties().stream().filter(x -> !FarSight.is(g, p).getValue(x).equals(cells.get(p).getState().getValue(x))).map(x -> Layers.says(FarSight.is(g, p), x)).collect(Collectors.joining(", ")) : cells.get(p).getState().isAir() || g.getInventory().contains(t -> t.is(PlaceAim.sets(g, p, cells.get(p).getState()))) ? "there's " + Way.name(FarSight.is(g, p)) : "there's no " + Job.id(PlaceAim.sets(g, p, cells.get(p).getState())) + " left on you for it") + also);
        }
    }
    private final List<List<BlockPos>> tunnels;
    /** What the drawing doesn't say and whoever stands before it sees: steps with something over them that isn't of the design, and a tunnel it shut. (12-26 01:41: 28 steps in a row with rock right on top, "all 72 cells as drawn") */
    private String also(ClaudeEntity g) {
        ServerLevel l = g.serverLevel(); StringBuilder says = new StringBuilder(); Map<BlockPos, BlockPos> over = new HashMap<>();
        for (BlockPos p : cells.keySet()) { BlockState s = l.getBlockState(p); if (!s.hasProperty(BlockStateProperties.STAIRS_SHAPE) || !is(s, BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM)) continue; Direction up = s.getValue(BlockStateProperties.HORIZONTAL_FACING);
            if (1 + flight(l, p, up, 1) + flight(l, p, up, -1) >= 3) Stream.of(p.above(), p.above(2)).filter(q -> Way.seen(g, q) && !l.getBlockState(q).getCollisionShape(l, q).isEmpty()).findFirst().filter(q -> !cells.containsKey(q)).ifPresent(q -> over.put(p, q)); }
        if (!over.isEmpty()) { List<BlockPos> steps = over.keySet().stream().sorted(Comparator.comparingInt(BlockPos::getY)).toList(); BlockPos a = steps.getFirst(), b = steps.getLast(); says.append(". Of its steps ").append(steps.size()).append(steps.size() > 1 ? " have" : " has").append(" less than two free cells over ").append(steps.size() > 1 ? "them, from " + Job.xyz(a) + " to " + Job.xyz(b) : "it, " + Job.xyz(a)).append(": ").append(Way.name(l.getBlockState(over.get(a)))).append(" at ").append(Job.xyz(over.get(a))); }
        Map<BlockPos, Integer> hang = new LinkedHashMap<>(); cells.keySet().stream().filter(p -> l.getBlockState(p).is(BlockTags.DIRT)).sorted(Comparator.comparingInt(BlockPos::getY)).forEach(p -> { int n = gap(g, p); if (n > 0) hang.put(p, n); });
        if (!hang.isEmpty()) { int a = Collections.min(hang.values()), b = Collections.max(hang.values()); says.append(". ").append(hang.size()).append(hang.size() > 1 ? " blocks of its earth have nothing under them" : " block of its earth has nothing under it").append(", and the ground is ").append(a == b ? "" + a : a + " to " + b).append(" lower: ").append(hang.keySet().stream().limit(4).map(Job::xyz).collect(Collectors.joining(", "))).append(hang.size() > 4 ? " and " + (hang.size() - 4) + " more" : ""); }
        List<BlockPos> told = new ArrayList<>();
        for (var t : tunnels) if (!Lane.joined(g, t.get(0), t.get(1)) && told.stream().noneMatch(o -> Lane.joined(g, o, t.get(0)))) { told.addAll(t); says.append(". The tunnel you could walk through from ").append(Job.xyz(t.get(0))).append(" to ").append(Job.xyz(t.get(1))).append(" is shut by it now, and you know of no way round close by"); }
        return says.toString();
    }
    /** Free cells, as far as he has seen them, between that one and the ground under it; 0: it lies on something, over water, or he can't say. (12-28 01:14: a bank of earth against a wall, one end of it a block over the grass, and "all 241 cells as drawn". Of earth alone: planks and stone hang over a floor on purpose, in 66 of his 521 designs, and earth did in five, none of them meant) */
    private static int gap(ClaudeEntity g, BlockPos p) { ServerLevel l = g.serverLevel(); for (int n = 0; n < 16; n++) { BlockPos q = p.below(n + 1); BlockState s = l.getBlockState(q); if (!s.getCollisionShape(l, q).isEmpty()) return n; if (!s.getFluidState().isEmpty() || !Way.seen(g, q)) return 0; } return 0; }
    /** How many steps of the same flight stand on from that one, up or down it. */
    private int flight(ServerLevel l, BlockPos p, Direction up, int by) { int n = 0; for (BlockPos q = p; n < 3 && cells.containsKey(q = q.relative(up, by).above(by)); n++) { BlockState s = l.getBlockState(q); if (!s.hasProperty(BlockStateProperties.STAIRS_SHAPE) || !is(s, BlockStateProperties.HORIZONTAL_FACING, up) || !is(s, BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.BOTTOM)) break; } return n; }

    /** Somebody's work that he took away to set something else there. */
    private final Map<BlockPos, Block> was = new HashMap<>();
    /** Of the kinds he took away, what still stands within 8 blocks of where they were, as far as he sees it or has seen it there: when that's less than he took (a window leaves more of the wall than it takes). own: what he had in his drawing. */
    static String rest(ClaudeEntity g, Map<BlockPos, Block> was, Predicate<BlockPos> own) {
        ServerLevel l = g.serverLevel(); Way w = new Way(g); List<String> says = new ArrayList<>();
        for (Block b : Set.copyOf(was.values())) {
            var took = was.keySet().stream().filter(p -> was.get(p) == b && !l.getBlockState(p).is(b)).toList(); int most = Math.min(took.size(), 200);
            var more = took.stream().flatMap(p -> SectionPos.betweenClosedStream(p.getX() - 8 >> 4, p.getY() - 8 >> 4, p.getZ() - 8 >> 4, p.getX() + 8 >> 4, p.getY() + 8 >> 4, p.getZ() + 8 >> 4)).distinct().filter(s -> FarSight.there(l, s.origin()) && l.getChunk(s.x(), s.z()).getSection(l.getSectionIndexFromSectionY(s.y())).maybeHas(x -> x.is(b)))
                .flatMap(SectionPos::blocksInside).filter(n -> { BlockState s = l.getBlockState(n); return s.is(b) && !otherHalf(s) && !own.test(n) && took.stream().anyMatch(p -> p.closerThan(n, 8.5)) && w.seen(n.getX(), n.getY(), n.getZ()); }).limit(most).map(BlockPos::immutable).toList();
            if (!more.isEmpty() && more.size() < most) says.add(more.size() + " " + com.claudemod.director.Knowledge.id(b) + " (" + more.stream().sorted(Comparator.comparingDouble(p -> p.distToCenterSqr(g.getEyePosition()))).limit(3).map(Job::xyz).collect(Collectors.joining(", ")) + (more.size() > 3 ? " and more" : "") + ")");
        }
        return says.isEmpty() ? "" : ". Still standing within 8 blocks, of what you took away there: " + String.join(", ", says);
    }

    private Place place(boolean foot) {
        BlockState want = cells.get(at).getState(); boolean alone = cells.get(at).getDefinedProperties().contains(BlockStateProperties.CHEST_TYPE) && is(want, BlockStateProperties.CHEST_TYPE, ChestType.SINGLE); // (drawn so)
        Item sets = PlaceAim.sets(me, at, want); boolean named = gives(at); return new Place(at, (BlockItem) sets, s -> (named ? named(s, cells.get(at)) : PlaceAim.same(s, want) || PlaceAim.growsInto(s, want)) && !(alone && !is(s, BlockStateProperties.CHEST_TYPE, ChestType.SINGLE)), Job.id(sets), foot).said();
    }
    private static boolean named(BlockState s, BlockInput want) { return PlaceAim.same(s, want.getState()) && want.getDefinedProperties().stream().allMatch(x -> s.getValue(x).equals(want.getState().getValue(x))); }
    /** Its line names more than a click has to give, and the click on one of its sides gives all of it as things stand: a rope is tied to its post by the side it's clicked from. (Main, 12-26: seventeen ropes and posts as drawn, five of them loose) */
    private boolean gives(BlockPos p) {
        BlockInput want = cells.get(p); if (want.getDefinedProperties().stream().allMatch(PlaceAim.CLICK::contains)) return false; ItemStack t = new ItemStack(PlaceAim.sets(me, p, want.getState())); ServerLevel l = me.serverLevel(); BlockPos in = FarSight.real(me, p);
        return Direction.stream().anyMatch(d -> { BlockPos on = in.relative(d); if (l.getBlockState(on).canBeReplaced()) return false; BlockState s = PlaceAim.predict(me, l, Vec3.atCenterOf(in), in, t, on, d.getOpposite(), Vec3.atCenterOf(in).relative(d, 0.5)); return s != null && named(s, want); });
    }
    /** He goes and looks what's there; false: it lies under what he's to leave alone. (His portal, 12-23 17:19 and 17:37: "2 you haven't seen", over in 0.1 s, five times) */
    private boolean look(BlockPos p) { String no = Dig.covered(me, p); if (no != null) { leave(p, no); return false; } ClaudeMod.LOGGER.info("[Claude body] building: {} he hasn't seen, he goes and looks, {} (Build.look)", Job.xyz(p), foot ? "on foot" : "with his hands"); at = p; dark = true; now = foot ? new Walk(() -> p, 6, v -> Perception.clear(me.serverLevel(), Dig.eye(me, v), Vec3.atCenterOf(p)) || Dig.sight(me, Dig.eye(me, v), p) != null, true).known(true) /* (from where he sees it: beside it, up in a ceiling, he dug a block out to look) */ : new Walk(() -> p, 2, null, false); return true; }
    /** What's to be filled under rock (a hole, a lane, stairs), as it was when he began to set: how many cells in from the open each lies. Those go first, the deepest before all: so he backs out of it, and none ends up behind another. (Main, 12-25: his own stairs, the mouth first, he inside; a hole four deep, the front first, and four cells stayed hollow behind it)
     *  shortcut: open at two ends, he begins in the middle and has to go round for the other end; when one like that shows up. */
    private Map<BlockPos, Integer> deep; private final Set<BlockPos> hands = new java.util.HashSet<>();
    private Map<BlockPos, Integer> deep(ServerLevel l) {
        Map<BlockPos, Integer> in = new HashMap<>(); var todo = new java.util.ArrayDeque<BlockPos>(); java.util.function.Predicate<BlockPos> set = p -> cells.containsKey(p) && !cells.get(p).getState().isAir(), open = p -> FarSight.is(me, p).getCollisionShape(l, p).isEmpty();
        for (BlockPos p : cells.keySet()) if (set.test(p) && open.test(p) && Direction.stream().map(p::relative).anyMatch(n -> !set.test(n) && open.test(n) && Way.seen(me, n))) { in.put(p, 1); todo.add(p); }
        for (BlockPos p; (p = todo.poll()) != null; ) for (Direction d : Direction.values()) { BlockPos n = p.relative(d); if (set.test(n) && (open.test(n) || !Way.seen(me, n)) && in.putIfAbsent(n, in.get(p) + 1) == null) todo.add(n); }
        in.keySet().removeIf(p -> { BlockPos q = p; while (cells.containsKey(q)) q = q.above(); return open.test(q) && Way.seen(me, q); }); return in;
    }
    /** The course he has gone up for, or tried to. */ private int up = Integer.MIN_VALUE;
    /** He's still beside it, it goes on over that course, and what's inside it he won't get at from there: a click needs a top his eyes are over. So he goes up on what stands of it and grows with it. (A solid cube of 4, from beside it: two courses from the ground, then four towers of dirt, 440 ticks for 129; from six of nine places round it.) */
    private boolean climbs(ClaudeEntity g, int y) {
        ServerLevel l = g.serverLevel(); java.util.function.Predicate<BlockPos> set = p -> cells.containsKey(p) && !cells.get(p).getState().isAir();
        return g.getY() < y - 0.5 && cells.keySet().stream().anyMatch(p -> p.getY() > y && set.test(p) && !right(g, p, cells.get(p))) && cells.keySet().stream().anyMatch(p -> p.getY() == y && set.test(p) && Direction.Plane.HORIZONTAL.stream().allMatch(d -> set.test(p.relative(d))) && set.test(p.below()) && FarSight.is(g, p.below()).isFaceSturdy(l, p.below(), Direction.UP));
    }
    /** dark: he's on his way to look at a cell he hasn't seen. prop: the block he sets to hold another. */
    private boolean dark; private BlockPos prop;
    /** A block of his at `to`, the first of n up to a side of `of` that sets that one as drawn. */ private record Step(BlockPos to, BlockPos of, int n) {}
    /** The free cell with something beside it that's nearest to one of those, by way of others; none of the design's. */
    private Step prop(ClaudeEntity g, List<BlockPos> hang) {
        Set<BlockPos> been = new java.util.HashSet<>(); var todo = new java.util.ArrayDeque<Step>(); for (BlockPos p : hang.reversed()) { boolean any = any(p); for (Direction d : Direction.values()) if (any || gives(p, d, null)) todo.add(new Step(p.relative(d), p, 1)); }
        for (Step s; (s = todo.poll()) != null && been.size() < 2000; ) { if (cells.containsKey(s.to) || !been.add(s.to) || !FarSight.is(g, s.to).canBeReplaced() || !Way.seen(g, s.to)) continue; if (beside(s.to)) return s; for (Direction d : Direction.values()) todo.add(new Step(s.to.relative(d), s.of, s.n + 1)); }
        return null;
    }
    private final Map<List<Object>, Boolean> gives = new HashMap<>();
    /** A click on that side of it sets it as drawn: a slab comes out lower on a top, a log upright. on: what stands there; null: a whole block he'd set there first. (Kept, it's the same for all that are drawn so: a hundred questions to the game's rule) */
    private boolean gives(BlockPos p, Direction d, BlockState on) { BlockState want = cells.get(p).getState(); return gives.computeIfAbsent(java.util.Arrays.asList(want, d, on), k -> Place.gives(me, p, new ItemStack(PlaceAim.sets(me, p, want)), d, on == null).stream().anyMatch(s -> PlaceAim.same(s, want) || PlaceAim.growsInto(s, want))); }
    /** From no side at all, as far as that shows (a sign turned aside, a torch whose wall isn't there yet): then any will do here, and `place` finds out. */
    private boolean any(BlockPos p) { return Direction.stream().noneMatch(d -> gives(p, d, null)); }
    private boolean holds(ServerLevel l, BlockPos p) { return beside(p) && (any(p) || Direction.stream().anyMatch(d -> { BlockState on = FarSight.is(me, p.relative(d)); return !on.canBeReplaced() && gives(p, d, on); })); }
    private boolean beside(BlockPos p) { return Direction.stream().anyMatch(d -> !FarSight.is(me, p.relative(d)).canBeReplaced()); }

    // ------------------------------------------------------------------ the design

    private static final Pattern LINE = Pattern.compile("(-?\\d+) (-?\\d+) (-?\\d+)(?: (-?\\d+) (-?\\d+) (-?\\d+))? (\\S.*)");

    /** Lines as for /setblock and /fill ("x y z block", "x y z x y z block"), a later one over an earlier; what a line doesn't say of a block is the game's default. A door's top and a bed's head come with their other half.
     *  shortcut: an unnamed hinge is left, though the game picks it from the blocks beside it; when `place` minds only what is named, this does too. */
    static Map<BlockPos, BlockInput> read(ServerLevel level, List<String> lines) {
        Map<BlockPos, BlockInput> cells = new LinkedHashMap<>(); int most = level.getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT); double n = 0;
        for (String line : lines) {
            Matcher m = LINE.matcher(line.trim()); if (!m.matches()) throw new IllegalArgumentException("\"" + line + "\" isn't \"x y z block\" or \"x y z x y z block\"");
            BlockStateParser.BlockResult r; StringReader text = new StringReader(m.group(7));
            try { r = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), text, false); } catch (CommandSyntaxException e) { throw new IllegalArgumentException("\"" + line + "\": " + e.getMessage()); }
            if (text.canRead()) throw new IllegalArgumentException("\"" + line + "\": \"" + text.getRemaining().trim() + "\" means nothing here, only a block and its [properties]");
            BlockState s = r.blockState(); if (!s.isAir() && !(s.getBlock().asItem() instanceof BlockItem)) throw new IllegalArgumentException("\"" + line + "\": no block item sets that down");
            BlockPos a = at(m, 1), b = m.group(4) == null ? a : at(m, 4);
            n += (1 + Math.abs((double) a.getX() - b.getX())) * (1 + Math.abs((double) a.getY() - b.getY())) * (1 + Math.abs((double) a.getZ() - b.getZ()));
            if (n > most) throw new IllegalArgumentException("more than " + most + " cells, the game's own limit for /fill");
            if (!com.claudemod.entity.life.FarSight.there(level, a) || !com.claudemod.entity.life.FarSight.there(level, b)) throw new IllegalArgumentException("\"" + line + "\" is out of the world's height or too far from anyone to be loaded");
            for (BlockPos q : BlockPos.betweenClosed(a, b)) { BlockPos p = q.immutable(); var named = r.properties().keySet(); cells.put(p, new BlockInput(s, named, null));
                if (is(s, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)) cells.put(p.above(), new BlockInput(s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), named, null));
                if (is(s, BlockStateProperties.BED_PART, BedPart.FOOT)) cells.put(p.relative(s.getValue(BlockStateProperties.HORIZONTAL_FACING)), new BlockInput(s.setValue(BlockStateProperties.BED_PART, BedPart.HEAD), named, null)); }
        }
        return cells;
    }
    private static BlockPos at(Matcher m, int k) { return new BlockPos(Integer.parseInt(m.group(k)), Integer.parseInt(m.group(k + 1)), Integer.parseInt(m.group(k + 2))); }
    private static <T extends Comparable<T>> boolean is(BlockState s, Property<T> p, T v) { return s.hasProperty(p) && s.getValue(p) == v; }
    private static boolean otherHalf(BlockState s) { return is(s, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER) || is(s, BlockStateProperties.BED_PART, BedPart.HEAD); }

    /** As drawn, that he has seen: the block, the way a click sets it, and whatever else its line names (a repeater's delay, how many candles). */
    private static boolean right(ClaudeEntity g, BlockPos p, BlockInput want) { BlockState now = FarSight.is(g, p); return same(g, p, now, want.getState()) && (want.getState().isAir() || want.getDefinedProperties().stream().allMatch(x -> PlaceAim.CLICK.contains(x) /* (`same` has looked at those: a gate drawn the other way round is right, whoever opens it turns it) */ || now.getValue(x).equals(want.getState().getValue(x)))) && Way.seen(g, p); }

    /** An empty cell is one with nothing in it to be seen: grass, a vine or a layer of snow is something. (The old body's house plans let those pass.) */
    private static boolean same(ClaudeEntity g, BlockPos p, BlockState now, BlockState want) { return PlaceAim.same(now, want) && (!want.isAir() || now.getShape(g.level(), p).isEmpty()); }

    /** Something else stands in that cell, as he has seen, and has to go first, grass too: his crosshair would be on it. */
    private static boolean inTheWay(ClaudeEntity g, BlockPos p, BlockInput want) { BlockState now = FarSight.is(g, p); return !now.getShape(g.level(), p).isEmpty() && !same(g, p, now, want.getState()) && !PlaceAim.growsInto(now, want.getState()) && Way.seen(g, p); }

    /** The items it still takes. shortcut: several candles, layers or pickles in a cell count as one and one is set, the rest shows in the check; when a design needs them, `place` has to click again. */
    private static Map<Item, Integer> takes(ClaudeEntity g, Map<BlockPos, BlockInput> cells) {
        Map<Item, Integer> n = new HashMap<>();
        cells.forEach((p, w) -> { BlockState s = w.getState(), now = FarSight.is(g, p); if (!s.isAir() && !otherHalf(s) && !(PlaceAim.same(now, s) && Way.seen(g, p))) n.merge(PlaceAim.sets(g, p, s), is(s, BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE) && !PlaceAim.growsInto(now, s) ? 2 : 1, Integer::sum); });
        return n;
    }

    /** The cell to set next: the deepest under rock (`deep`), else the lowest course with one he has the block for and something to set it against; in it the furthest a click reaches from here, so none ends up behind another, else the nearest. Null: none. */
    private BlockPos next(ClaudeEntity g, Set<BlockPos> not) {
        var course = course(g, not, false); var ready = course.stream().filter(p -> cells.get(p).getDefinedProperties().stream().allMatch(PlaceAim.CLICK::contains) || gives(p)).toList(); if (!ready.isEmpty()) course = ready; // (what it's tied to first)
        for (BlockPos p : course) { BlockState s = cells.get(p).getState(); if (!g.getBoundingBox().intersects(new AABB(p)) && PlaceAim.from(g, g.serverLevel(), g.getEyePosition(), p, new ItemStack(PlaceAim.sets(g, p, s)), s) != null) return p; }
        return course.isEmpty() ? null : course.getLast();
    }
    /** That course, the furthest first. free: of those with nothing beside them that sets them as drawn. */
    private List<BlockPos> course(ClaudeEntity g, Set<BlockPos> not, boolean free) {
        ServerLevel level = g.serverLevel(); Vec3 eye = g.getEyePosition();
        List<BlockPos> can = cells.keySet().stream().filter(p -> { BlockState s = cells.get(p).getState(), now = FarSight.is(g, p); Item it = PlaceAim.sets(g, p, s);
            return !not.contains(p) && !s.isAir() && !otherHalf(s) && !PlaceAim.same(now, s) && !inTheWay(g, p, cells.get(p)) && g.getInventory().contains(i -> i.is(it))
                    && (PlaceAim.growsInto(now, s) || holds(level, p)) != free && Way.seen(g, p); }).toList();
        int in = can.stream().mapToInt(p -> deep.getOrDefault(p, 0)).max().orElse(0), y = can.stream().filter(p -> deep.getOrDefault(p, 0) == in).mapToInt(BlockPos::getY).min().orElse(0);
        return can.stream().filter(p -> p.getY() == y && deep.getOrDefault(p, 0) == in).sorted(Comparator.comparingDouble((BlockPos p) -> p.distToCenterSqr(eye)).reversed()).toList();
    }
}
