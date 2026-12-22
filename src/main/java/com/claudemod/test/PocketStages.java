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
        return n == 3014 || n == 3015 ? edge(n, stage, t, c, h, level, mock) : n == 3016 || n == 3017 ? cameFor(n, stage, t, c, h, level, mock) : n == 3011 ? hidden(stage, t, c, h, level, mock) : pocket(n, stage, t, c, h, level, mock);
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
     * 3012 (G23): 2 on him, 6 more asked for: six mined (one more for each the lava takes), all eight on him, none left lying, in 80 s and 10 a lost one, and the end says so.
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
        // a drop touches the lava beside its hole before the water's there (5 ticks) about once in ten per open lava side: chance, one more block each. What's his to get right: he stops at the eighth, none left lying
        int lost = mined.size() - 6, lying = level.getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(new BlockPos(7, 1, 9))).inflate(14, 6, 14), e -> e.getItem().is(Items.OBSIDIAN)).size(); now += " (" + lying + " left lying)";
        check(have + took >= 8 && have + took <= (n == 3012 ? 8 : 9) && lying == 0 && lost <= 4, "six asked for: " + now); check(secs <= 80 + 10 * Math.max(0, lost), "slow: " + now);
        if (n == 3012) check(have == 8 && end.contains("8 of 8"), "not all on him, or not said: " + now);
        else check(took >= 2 && end.contains(mock[0].getGameProfile().getName()), "who has them isn't said: " + now);
        mock[0].getInventory().clearContent(); pass(stage, t, now); return true;
    }

    /**
     * 3014: rock over the edge of his pocket, at his head's height as he steps down into it (dragon run 05:40:27 12-22: 40 steps against it, 22 s): out first, in within 4 s of the pour.
     * 3015: the same rock there only once the water's in.
     */
    private static boolean edge(int n, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c.nextPlanTick = c.tickCount + 20 * 600; BlockPos pocket = h.absolutePos(new BlockPos(7, 1, 6)), rock = pocket.above(2);
        if (t[0] == 10) { pool(c, h, level, mock); if (n == 3014) level.setBlock(rock, Blocks.STONE.defaultBlockState(), 3); }
        if (t[0] == 20) ClaudeLife.command(c, mock[0], ClaudeBodyTest.steps1("make_obsidian", "obsidian", 6, "near_you"), "make 6 obsidian", "replace");
        if (t[0] <= 20) return true;
        if (idle == 0) { check(t[0] < 20 * 20, "no water in his pocket after 20 s: " + c.lastSkillLine); if (level.getFluidState(pocket).isSource() && level.getFluidState(pocket).is(net.minecraft.tags.FluidTags.WATER)) { idle = t[0]; if (n == 3015) { check(!c.blockPosition().equals(pocket), "in it already: nothing to tell"); level.setBlock(rock, Blocks.STONE.defaultBlockState(), 3); } } return true; }
        int took = t[0] - idle;
        if (!c.blockPosition().equals(pocket)) { check(took <= 80, "not in his pocket " + took + " ticks after the pour, at " + c.blockPosition().toShortString() + ": " + c.lastSkillLine); return true; }
        ClaudeLife.interrupt(c, "stage over", false); pass(stage, t, "in his pocket " + took + " ticks after the pour, the rock over its edge " + (level.getBlockState(rock).isAir() ? "out" : "still there")); return true;
    }

    /** 3016: on his way to the lava his branch hit, a block out and two sources of that pool behind it (dragon run 05:30:19 12-22: both filled with cobblestone, "used up", 0 made). They stay lava till his water is on them, and he makes his two from that pool. 3017: five, so he goes on from pocket to pocket: between two of them lava ran at him, his bucket went on it, and that water read as theirs: "no water in sight", his only bucket of it 1 off (3016 run, 08:14:08). */
    private static final java.util.Set<BlockPos> wasLava = new java.util.HashSet<>(), filledUp = new java.util.HashSet<>();
    private static boolean cameFor(int n, int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            pool(c, h, level, mock);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = 0; y <= 9; y++) h.setBlock(new BlockPos(x, y, z), x == 7 && z >= 1 && z <= 11 && (y == 2 || y == 3) ? Blocks.AIR : Blocks.STONE);
            com.claudemod.entity.life.Perception.reset(c); com.claudemod.entity.life.LessonWords.reset(c); ClaudeLife.obsTestReset(c); c.attempts.clear(); ClaudeLife.lavaSeen(c).clear(); ClaudeLife.lavaSeen(c).add(h.absolutePos(new BlockPos(7, 2, 12)).immutable()); // (the pool of the stage before is stone now: not in his memory, nor his pocket by it)
            for (int x = 5; x <= 9; x++) for (int z = 13; z <= 14; z++) h.setBlock(new BlockPos(x, 4, z), Blocks.LAVA); h.setBlock(new BlockPos(6, 4, 12), Blocks.LAVA); // (as his lay: 527 -56 -258 and 526 -56 -259 over the end of his branch)
            c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32));
            BlockPos me = h.absolutePos(new BlockPos(7, 2, 2)), you = h.absolutePos(new BlockPos(7, 2, 1)); /* (over 8 off: he plans a way up to the pool, nearer he opens the wall from where he stands) */ c.teleportTo(me.getX() + 0.5, me.getY(), me.getZ() + 0.5); mock[0].teleportTo(you.getX() + 0.5, you.getY(), you.getZ() + 0.5);
        }
        if (t[0] == 20) ClaudeLife.command(c, mock[0], ClaudeBodyTest.steps1("make_obsidian", "obsidian", n == 3017 ? 5 : 2, "near_you"), "make " + (n == 3017 ? 5 : 2) + " obsidian", "replace");
        if (t[0] <= 20) return true;
        if (t[0] == 21) { wasLava.clear(); filledUp.clear(); }
        for (int x = 5; x <= 9; x++) for (int z = 12; z <= 14; z++) { BlockPos q = h.absolutePos(new BlockPos(x, 4, z)).immutable(); if (level.getFluidState(q).isSource() && level.getBlockState(q).is(Blocks.LAVA)) wasLava.add(q); else if (wasLava.remove(q) && level.getBlockState(q).is(Blocks.COBBLESTONE)) filledUp.add(q); } // (from a source straight to cobblestone; a hole he's mined out he may close, lava running into it or not)
        int filled = filledUp.size(), have = c.inventory.count(x -> x.is(Items.OBSIDIAN));
        String now = have + " on him, " + filled + " of the pool filled, " + (t[0] - 20) / 20 + " s, at " + h.relativePos(c.blockPosition()).toShortString() + ": " + c.lastSkillLine;
        check(c.isAlive() && c.getHealth() >= 16, "hurt (" + c.getHealth() + "): " + now); check(filled == 0, "he filled the lava he came for: " + now); check(!String.valueOf(c.lastSkillLine).contains("no water in sight"), "his own water not taken back: " + now); check(t[0] < 20 * (n == 3017 ? 240 : 180), "no end: " + now);
        if (have < (n == 3017 ? 7 : 4)) return true;
        ClaudeLife.interrupt(c, "stage over", false); pass(stage, t, now); return true;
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
