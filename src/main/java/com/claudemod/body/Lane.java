package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A tunnel as whoever stands in it sees it: which way it runs, how wide and high it is, where it ends and at what. Out of the cells he has seen.
 * (12-25 00:50: sent on from the tunnel he stood in he dug out through its side 27 before its end. `look` at himself had his health, his pack and his places, and not a word of the tunnel)
 */
public record Lane(int length, int wide, int high, String ends) {
    /** Higher than that over his feet there's no roof to speak of. */
    private static final int TALL = 7;

    /** The one that runs along that axis through that spot; null: none. */
    private static Lane of(Way g, BlockPos at, Direction.Axis along) {
        if (!stands(g, at) || high(g, at) >= TALL) return null; List<BlockPos> cells = new ArrayList<>(List.of(at)); List<String> ends = new ArrayList<>();
        for (var to : Direction.AxisDirection.values()) {
            Direction d = Direction.fromAxisAndDirection(along, to); BlockPos p = at, q; int n = 0; boolean out = false;
            while (n < 256 && (q = on(g, p, d)) != null && !(out = high(g, q) >= TALL)) { cells.add(p = q); n++; }
            BlockPos w = p.relative(d); BlockState feet = known(g, w), head = known(g, w.above()); String what = out ? "it comes out into the open there" : feet == null || head == null ? "further on you haven't seen" : open(g, w) && open(g, w.above()) ? "a drop behind it" : Way.name(open(g, w) ? head : feet) + " behind it";
            ends.add(d.getName() + " it goes to " + Job.xyz(p) + ", " + n + " off (" + what + ")");
        }
        Direction side = Direction.fromAxisAndDirection(along, Direction.AxisDirection.POSITIVE).getClockWise();
        int wide = middle(cells, p -> 1 + run(g, p, side, TALL) + run(g, p, side.getOpposite(), TALL)); return wide > 5 || cells.size() < 3 * wide ? null : new Lane(cells.size(), wide, middle(cells, p -> high(g, p)), String.join(", ", ends)); // (else it's a room, a cave)
    }
    /** What he's in, for a look at himself. */
    public static String here(ClaudeEntity g) {
        Way w = new Way(g); List<Lane> all = Stream.of(Direction.Axis.X, Direction.Axis.Z).map(a -> of(w, g.blockPosition(), a)).filter(Objects::nonNull).sorted(Comparator.comparingInt(Lane::length).reversed()).toList();
        return all.isEmpty() ? "" : "\nYou're in a tunnel, " + all.stream().map(Lane::says).collect(Collectors.joining(". Another crosses it here, ")) + ".";
    }
    /** What a new one that way begins in, when that's the side of one; "": it isn't. */
    static String side(ClaudeEntity who, BlockPos from, Direction way) {
        Way g = new Way(who); BlockPos back = from.relative(way.getOpposite()), in = Stream.of(from, back, from.above(), back.above()).filter(p -> stands(g, p)).findFirst().orElse(null); if (in == null || of(g, in, way.getAxis()) != null) return "";
        Lane l = of(g, in, way.getClockWise().getAxis()); return l == null ? "" : "This one leaves a tunnel by its side, " + way.getName() + " at " + Job.xyz(in) + ". That tunnel is " + l.says() + ". You go on.";
    }
    private String says() { return wide + " wide and " + high + " high: " + ends; }

    /** The next cell of it that way: level, a step down or up, and past a chest in the way of one row in the next. */
    private static BlockPos on(Way g, BlockPos p, Direction d) {
        BlockPos q = p.relative(d); return Stream.of(q, q.relative(d.getClockWise()), q.relative(d.getCounterClockWise())).flatMap(c -> Stream.of(c, c.below(), c.above())).filter(c -> stands(g, c)).findFirst().orElse(null);
    }
    private static boolean stands(Way g, BlockPos p) { return open(g, p) && open(g, p.above()) && !open(g, p.below()); }
    private static int high(Way g, BlockPos p) { return 1 + run(g, p, Direction.UP, TALL - 1); }
    private static int run(Way g, BlockPos p, Direction d, int most) { int n = 0; while (n < most && open(g, p.relative(d, n + 1))) n++; return n; }
    private static int middle(List<BlockPos> cells, ToIntFunction<BlockPos> of) { int[] n = cells.stream().mapToInt(of).sorted().toArray(); return n[n.length / 2]; }
    private static boolean open(Way g, BlockPos p) { BlockState s = known(g, p); return s != null && s.getCollisionShape(g.l, p).isEmpty(); }
    private static BlockState known(Way g, BlockPos p) { return g.seen(p.getX(), p.getY(), p.getZ()) ? g.body.seen.kept(g.l, p, p)[0] : null; }
}
