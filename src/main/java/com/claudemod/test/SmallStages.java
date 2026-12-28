package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Blocks;

/** Small finds of 12-28, as legs of WalkStages. 3611: a hot floor and the plain one beside it. */
final class SmallStages {
    static List<WalkStages.Leg> legs(int stage, ClaudeEntity c, ServerLevel level, BlockPos o) {
        List<WalkStages.Leg> l = new ArrayList<>(); Inventory pack = c.getInventory();
        if (stage == 3611) { // (main, 12-28 03:17: the step off magma was charged to the netherrack beside it, and he crept over netherrack for half an hour)
            // (low, so he can't hop off it: in no. 1 the game burns him on the last tick of a step off magma, and he has netherrack under him by the time he looks)
            for (int n = 0; n < 4; n++) { int seed = n; Runnable field = () -> { var r = new java.util.Random(seed); for (BlockPos p : BlockPos.betweenClosed(o.offset(-3, -1, -12), o.offset(31, -1, 12))) level.setBlock(p, (p.getX() - o.getX() > 0 && p.getX() - o.getX() < 14 && r.nextInt(4) == 0 ? Blocks.MAGMA_BLOCK : Blocks.NETHERRACK).defaultBlockState(), 2 | 16); WalkStages.fill(level, o.offset(-3, 1, -12), o.offset(31, 1, 12), Blocks.CRIMSON_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP)); };
                l.add(new WalkStages.Leg("a low room, magma in its floor, no. " + n, o, o.offset(28, 0, n % 2 * 9), 110, null, field, null, () -> !c.isShiftKeyDown())); }
        }
        return l;
    }
}
