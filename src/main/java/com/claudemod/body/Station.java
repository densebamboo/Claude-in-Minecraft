package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.Comparator;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A table or a furnace out of his pack, for one job at it: set down where he stands, and along again when the job is over, however it ended. */
final class Station {
    private BlockPos at; private ItemStack it; private Place sets; private Tidy back; private boolean stands;
    boolean stands() { return stands; }
    /** On its way down: it may be in his sight already, a tick before his hands are done with it. */
    boolean sets() { return sets != null && !stands; }

    /** One of that kind goes down; null: he's at it. */
    End down(ClaudeEntity g, Keys k, Predicate<BlockState> kind) {
        if (stands) return End.cant("; the one you set down at " + Job.xyz(at) + " is out of your reach");
        if (sets == null) {
            int slot = Place.slot(g, s -> s.getItem() instanceof BlockItem b && kind.test(b.getBlock().defaultBlockState())); if (slot < 0) return End.cant(", and there's none for it on you"); it = g.getInventory().getItem(slot).copy(); BlockPos feet = g.blockPosition();
            at = BlockPos.betweenClosedStream(feet.offset(-2, -1, -2), feet.offset(2, 1, 2)).filter(p -> g.level().getBlockState(p).canBeReplaced() && g.level().getFluidState(p).isEmpty() && Place.in(g, p) == null && Place.click(g, g.getEyePosition(), p, it, s -> true) != null).map(BlockPos::immutable).min(Comparator.comparingDouble(p -> p.distSqr(feet))).orElse(null);
            if (at == null) return End.cant("; there's one on you, and no room for it round you"); sets = new Place(at, (BlockItem) it.getItem(), s -> true, Job.id(it.getItem()), true);
        }
        End e = sets.tick(g, k); if (e == null) return null; if (!e.ok()) return End.cant("; the one on you won't go down: " + e.says());
        stands = true; Body.of(g).set.put(at, g.level().getBlockState(at).getBlock()); return e;
    }
    /** Takes it along again, and says so behind how the job ended. */
    End back(ClaudeEntity g, Keys k, End how) {
        String says = how.says() + ". For that you set the " + Job.id(it.getItem()) + " on you down at " + Job.xyz(at); BlockState s = g.level().getBlockState(at);
        if (back == null && !Dig.gets(s, g.getInventory().getItem(Math.max(0, Dig.tool(g, s, null))))) { Body.of(g).set.remove(at); return new End(how.ok(), says + ", and there it stays: with nothing on you would it drop"); }
        if (back == null) back = new Tidy(at::equals); End e = back.tick(g, k); return e == null ? null : new End(how.ok(), says + (e.ok() ? " and took it along again" : ", but " + e.says()));
    }
}
