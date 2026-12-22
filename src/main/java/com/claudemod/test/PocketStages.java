package com.claudemod.test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.claudemod.test.ClaudeBodyTest.check;
import static com.claudemod.test.ClaudeBodyTest.pass;

/** His obsidian pocket as it went live (rr-audit 03:05-03:10 12-22, BUGS G22 and G23): a lava pool two deep in front of him, rock on both sides and overhead, his spot a block above the lava. */
final class PocketStages {
    private PocketStages() {}
    private static final Set<UUID> mined = new HashSet<>();
    private static int on, off, idle, took; private static float grew; private static String offAt;

    static boolean run(int n, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.lwReset(c); ClaudeLife.lavaSeen(c).clear(); ClaudeLife.obsTestReset(c); com.claudemod.entity.life.Watchdog.reset(c); mined.clear(); on = off = idle = took = 0; grew = 0; offAt = ""; }
        return n == 3011 ? hidden(stage, t, c, h, level, mock) : pocket(n, stage, t, c, h, level, mock);
    }

    private static void pool(ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        ClaudeBodyTest.esStart(c, h, level, mock, new BlockPos(7, 2, 5), new BlockPos(7, 2, 15));
        level.getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(7, 1, 9))).inflate(16, 12, 16)).forEach(ItemEntity::discard); // (the stage before's last drop was counted as mined in this one)
        for (int x = 0; x < 16; x++) for (int z = 0; z <= 6; z++) for (int y = 2; y <= 4; y++) if (y == 4 || x != 7 || z < 2) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        for (int x = 3; x <= 12; x++) for (int z = 7; z <= 13; z++) for (int y = 0; y <= 1; y++) { BlockPos p = h.absolutePos(new BlockPos(x, y, z)); level.setBlock(p, Blocks.LAVA.defaultBlockState(), 3); if (y == 1) ClaudeLife.lavaSeen(c).add(p.immutable()); }
        c.getInventory().clearContent(); for (ItemStack s : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.BREAD, 4), new ItemStack(Items.OBSIDIAN, 2)}) c.getInventory().add(s);
    }
    /** What a player's crosshair is on: the first outline along his look, as far as his hand goes. */
    private static BlockPos crosshair(ClaudeEntity c, ServerLevel level) {
        Vec3 eye = c.getEyePosition(); var hit = level.clip(new ClipContext(eye, eye.add(c.getViewVector(1f).scale(c.blockInteractionRange())), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, c));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? hit.getBlockPos() : null;
    }

    /**
     * 3010 (G22): six obsidian from his pocket, the water pushing at him: every tick the crack grows, his crosshair is on that block.
     * 3012 (G23): 2 on him, 6 more asked for: six mined (seven, if the lava takes one), all of them on him, in 85 s, and the end says so.
     * 3013 (G23): the one he makes them for picks up what lies out of his reach: that is theirs already, so he ends at six and says who has them.
     */
    private static boolean pocket(int n, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 8 && t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, c.chunkPosition(), 3, c.blockPosition());
        if (t[0] == 10) pool(c, h, level, mock);
        if (t[0] == 20) ClaudeLife.command(c, mock[0], ClaudeBodyTest.steps1("make_obsidian", "obsidian", 6, "near_you"), "make 6 obsidian", "replace");
        if (t[0] <= 20) return true;
        check(c.getHealth() >= 20 && !c.isOnFire(), "hurt in his pocket (" + c.getHealth() + "): " + c.lastSkillLine);
        BlockPos dig = c.diggingAt(); float g = c.digProgressNow();
        if (dig != null && level.getBlockState(dig).is(Blocks.OBSIDIAN) && g > grew) { BlockPos at = crosshair(c, level); if (dig.equals(at)) on++; else { off++; if (offAt.isEmpty()) offAt = "at " + dig.toShortString() + " with his crosshair on " + (at == null ? "nothing" : level.getBlockState(at).getBlock().getName().getString() + " " + at.toShortString()); } }
        grew = dig == null ? 0 : g;
        for (ItemEntity d : level.getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(7, 1, 9))).inflate(14, 6, 14), e -> e.getItem().is(Items.OBSIDIAN))) {
            mined.add(d.getUUID());
            if (n == 3013 && d.tickCount > 15 && d.distanceTo(c) > 2.2) { int was = mock[0].getInventory().countItem(Items.OBSIDIAN); mock[0].teleportTo(d.getX(), d.getY(), d.getZ()); d.playerTouch(mock[0]); took += mock[0].getInventory().countItem(Items.OBSIDIAN) - was; BlockPos b = h.absolutePos(new BlockPos(7, 2, 15)); mock[0].teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5); }
        }
        int have = c.inventory.count(x -> x.is(Items.OBSIDIAN)), secs = (t[0] - 20) / 20;
        boolean done = !c.commandActive && c.skillQueue.isEmpty() && c.tasks.isEmpty() && c.currentTask == null; idle = done ? idle + 1 : 0;
        String now = mined.size() + " mined, " + have + " on him, " + took + " with them, " + secs + " s: " + c.lastSkillLine;
        if (n == 3010) { if (mined.size() < 5 && secs < 110) return true; ClaudeLife.interrupt(c, "stage over", false); check(mined.size() >= 5, "too few to tell: " + now); check(off * 50 <= on + off, "the crack grew " + off + " of " + (on + off) + " ticks off his crosshair, first " + offAt); pass(stage, t, "his crosshair on the obsidian " + on + " of " + (on + off) + " ticks the crack grew, " + mined.size() + " blocks"); return true; }
        check(secs <= 120, "no end: " + now);
        if (idle < 20) return true;
        String end = c.lastSkillLine; check(end.contains("-> done: "), "not done: " + now);
        check(mined.size() <= 7 && have + took >= 8, "six asked for: " + now); check(secs <= 85, "slow: " + now);
        if (n == 3012) check(have == 8 && end.contains("8 of 8"), "not all on him, or not said: " + now);
        else check(took >= 2 && end.contains(mock[0].getGameProfile().getName()), "who has them isn't said: " + now);
        mock[0].getInventory().clearContent(); pass(stage, t, now); return true;
    }

    /** 3011 (G22): his button held on a block behind another: nothing of it is under his crosshair, so it stays. The front one gone, it breaks. */
    private static boolean hidden(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c.nextPlanTick = c.tickCount + 20 * 600; BlockPos at = h.absolutePos(new BlockPos(5, 3, 8));
        if (t[0] == 10) {
            ClaudeBodyTest.esStart(c, h, level, mock, new BlockPos(3, 2, 8), new BlockPos(1, 2, 14)); c.getInventory().clearContent();
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(at, Blocks.DIRT.defaultBlockState(), 3);
        }
        if (t[0] > 20 && t[0] <= 100) { c.mineTick(at); check(level.getBlockState(at).is(Blocks.DIRT), "dirt behind stone dug out after " + (t[0] - 20) + " ticks, his crosshair on " + crosshair(c, level)); }
        if (t[0] == 101) level.setBlock(at.west(), Blocks.AIR.defaultBlockState(), 3);
        if (t[0] > 101 && c.mineTick(at)) pass(stage, t, "behind stone it stays, in sight it breaks after " + (t[0] - 101) + " ticks");
        else check(t[0] < 200, "in plain sight and still there after 100 ticks");
        return true;
    }
}
