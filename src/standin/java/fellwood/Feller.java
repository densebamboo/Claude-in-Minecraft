package fellwood;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;

final class Feller {
    private Feller() {}
    private static int rested;

    static void rest(int tick) { rested = tick; }
    /** (The tag keeps it out of every other scene.) */
    static boolean wanted(Player p) { return p.getTags().contains("fellwood") && (Fellwood.withoutCrouching || p.isCrouching()) && p.getMainHandItem().is(ItemTags.AXES); }
    static void fell(LevelAccessor level, BlockPos p) { for (BlockPos q = p.above(); level.getBlockState(q).is(BlockTags.LOGS); q = q.above()) level.destroyBlock(q, true); }
}
