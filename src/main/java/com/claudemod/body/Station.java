package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Job;
import com.claudemod.entity.life.FarSight;
import java.util.Comparator;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A table or a furnace for one job, when none is in his reach. Out of his pack: set down where he stands, and along again when the job is over, however it ended. None on him: the nearest he has seen, and he goes there. */
final class Station {
    private BlockPos at; private ItemStack it; private Dig hole; private Place sets; private Tidy back; private boolean stands;
    boolean stands() { return stands; }
    /** On its way down: it may be in his sight already, a tick before his hands are done with it. */
    boolean sets() { return sets != null && !stands; }

    private Collect.Look look; private Walk way; private BlockPos far; private int there;
    /** The nearest of that kind he has seen: he goes there, on foot: what he'd set on his way may be what goes into the grid. More than 32 blocks off he only hears where it is: that's a trip of its own. */
    private End go(ClaudeEntity g, Keys k, Predicate<BlockState> kind) {
        if (there > 0) return there++ < 10 ? null : End.cant("; you went to the one at " + Job.xyz(far) + ", and it's out of your reach from there"); // (whoever asked finds it in his reach by now)
        if (way == null) {
            if (look == null) look = new Collect.Look(kind, p -> true); if (!look.run(g, 5_000_000)) return null; if (look.best == null) return End.cant(", and there's none for it on you"); far = look.best;
            double off = Math.sqrt(far.distToCenterSqr(g.position())); if (off > 32) return End.cant(", and there's none for it on you; the nearest you've seen is at " + Job.xyz(far) + ", " + Math.round(off) + " blocks off");
            way = new Walk(() -> far, 6, v -> Use.sight(g, Dig.eye(g, v), far) != null, true).known(true);
        }
        End e = way.tick(g, k); if (e == null) return null; if (!e.ok()) return End.cant("; you didn't get to the one at " + Job.xyz(far) + ": " + e.says()); there = 1; Body.of(g).stood = g.position(); return null; // (from here on he looks for it round this spot, not round where he was told)
    }
    /** What he's at, for whoever asks meanwhile. */
    String now() { return way == null || there > 0 ? "" : ", on your way to the one at " + Job.xyz(far); }

    /** One of that kind for him; null: he's at it. */
    End down(ClaudeEntity g, Keys k, Predicate<BlockState> kind) {
        if (stands) return End.cant("; the one you set down at " + Job.xyz(FarSight.shown(g, at)) + " is out of your reach");
        if (sets == null) {
            if (hole == null) { int slot = Place.slot(g, s -> s.getItem() instanceof BlockItem b && kind.test(b.getBlock().defaultBlockState())); if (slot < 0 || way != null) return go(g, k, kind); it = g.getInventory().getItem(slot).copy(); at = room(g, it);
            if (at == null) { at = wall(g); if (at == null) return End.cant("; there's one on you, and no room for it round you"); hole = new Dig(at, true).way(); } }
            if (hole != null) { End e = hole.tick(g, k); if (e == null) return null; if (!e.ok()) return End.cant("; there's one on you, and no room for it round you: " + e.says()); }
            sets = new Place(at, (BlockItem) it.getItem(), s -> true, Job.id(it.getItem()), true).said();
        }
        End e = sets.tick(g, k); if (e == null) return null; if (!e.ok()) return End.cant("; the one on you won't go down: " + e.says());
        stands = true; at = sets.at(); Body.of(g).set.put(at, g.level().getBlockState(at).getBlock()); return e;
    }
    /** The nearest free spot round him he can set that down on; null: none. */
    static BlockPos room(ClaudeEntity g, ItemStack it) {
        BlockPos feet = g.blockPosition(); var ship = FarSight.ship(g, g.serverLevel(), feet.below()); return BlockPos.betweenClosedStream(feet.offset(-2, -1, -2), feet.offset(2, 1, 2)).filter(p -> g.level().getBlockState(p).canBeReplaced() && g.level().getFluidState(p).isEmpty() && Place.in(g, p) == null && (Place.click(g, g.getEyePosition(), p, it, s -> true) != null || ship != null && Place.aboard(g, ship, p, it))).map(BlockPos::immutable).min(Comparator.comparingDouble(p -> p.distSqr(feet))).orElse(null);
    }
    /** A block of the wall round him that it can stand in, so he stays shut in: out of his reach none, none that's somebody's or that lets sand down, none he knows to be open behind. (Death 61, 12-23: he dug two of his own wall away for the room, and nine seconds later a zombie stood in it.) */
    private static BlockPos wall(ClaudeEntity g) {
        BlockPos feet = g.blockPosition(); return BlockPos.betweenClosedStream(feet.offset(-1, 0, -1), feet.offset(1, 1, 1)).map(BlockPos::immutable).filter(p -> { BlockState s = g.level().getBlockState(p); return s.isCollisionShapeFullBlock(g.level(), p) && s.getDestroySpeed(g.level(), p) >= 0 && !s.hasBlockEntity() && !(g.level().getBlockState(p.above()).getBlock() instanceof net.minecraft.world.level.block.Fallable) && Dig.sight(g, g.getEyePosition(), p) != null
            && Direction.stream().filter(d -> Way.seen(g, p.relative(d)) && open(g, p.relative(d))).count() < 2 && Body.stays(g, p) == null; }).min(Comparator.comparingDouble(p -> { BlockState s = g.level().getBlockState(p); return Dig.ticks(g, s, s.getDestroySpeed(g.level(), p), Dig.best(g, s)); })).orElse(null);
    }
    private static boolean open(ClaudeEntity g, BlockPos p) { return g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty(); }
    /** The one the `craft` before this left standing for it, if he can still click it from here; else none yet. */
    static Station next(ClaudeEntity g) {
        Body b = Body.of(g); Station s = b.table; b.table = null; return s != null && g.level().getBlockState(s.at).is(b.set.get(s.at)) && Use.round(g, x -> x.is(b.set.get(s.at))).contains(s.at) ? s : new Station();
    }
    private boolean kept;
    /** The job is over: what he set down he takes along again, and what he did for it he says behind how it ended. more: his next call is a `craft` too, and that one does it. */
    End back(ClaudeEntity g, Keys k, End how, boolean more) {
        if (!stands) return there == 0 ? how : new End(how.ok(), how.says() + ". For that you went to the " + Job.id(g.level().getBlockState(far).getBlock().asItem()) + " at " + Job.xyz(far));
        String says = how.says() + (kept ? ". You had the " + Job.id(it.getItem()) + " standing from before at " : ". For that you set the " + Job.id(it.getItem()) + " on you down at ") + Job.xyz(FarSight.shown(g, at)) + (hole == null ? "" : ", in the wall"); BlockState s = g.level().getBlockState(at);
        if (back == null && more) { kept = true; Body.of(g).table = this; return new End(how.ok(), says + ", and there it stands for your next `craft`"); }
        if (back == null && g.getInventory().getFreeSlot() < 0 && g.getInventory().getSlotWithRemainingSpace(it) < 0) { Body.of(g).set.remove(at); return new End(how.ok(), says + ", and there it stays: no room for it in your pack" + com.claudemod.mind.Mind.slots(g)); } // (broken out it only lay there, and five minutes later it's gone)
        if (back == null && !Dig.gets(s, Dig.best(g, s))) { Body.of(g).set.remove(at); return new End(how.ok(), says + ", and there it stays: with nothing on you would it drop"); }
        if (back == null && hole != null && Direction.stream().filter(d -> open(g, at.relative(d))).count() > 1) { Body.of(g).set.remove(at); return new End(how.ok(), says + ", and there it stays: it's open behind it, and it keeps you shut in"); }
        if (back == null) back = new Tidy(at::equals); End e = back.tick(g, k); return e == null ? null : new End(how.ok(), says + (e.ok() ? " and took it along again" : ", but " + e.says()));
    }
}
