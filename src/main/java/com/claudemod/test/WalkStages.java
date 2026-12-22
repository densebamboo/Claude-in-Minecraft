package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Whereabouts;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Mind;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/** The new body's walk (BODY-REWRITE.md, B1): one `go` of his mind's a leg, at the game's real speed. Each leg is there or can't, unhurt, within a bound off the exact player's ticks (Course.run); every leg is run, the stage is green when all of them are. */
final class WalkStages {
    private WalkStages() {}
    /** most: ticks it may take. cant: he's to say it can't be done, naming that. */
    private record Leg(String name, BlockPos start, BlockPos to, int most, String cant, Runnable set) { }
    private static List<Leg> legs; private static List<String> table; private static int at, t0, began, bad; private static BlockPos o; private static long nextTick;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; at = bad = 0; t0 = 1; table = new ArrayList<>(); o = new BlockPos(66000, 160, 66000 + 100 * (stage[0] - 3210)); legs = legs(stage[0], c, level); }
        int in = t[0] - t0; Leg leg = legs.get(at);
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (in < 10) return true;
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(70))) m.discard();
        if (in == 10) {
            ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 30); ClaudeBodyTest.hStart(c, h, level, mock, o); if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; c.jobs.clear(); leg.set.run(); began = -1;
            boolean[] sent = {false}; MindStages.lead(said -> { if (sent[0] || !said.contains("says")) return ""; sent[0] = true; return MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(leg.to) + "\"" + (leg.cant == null ? "" : ",\"within\":0.5")); });
        }
        BlockPos s = leg.start; if (in < 30) { c.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(0, 0, 0); c.setHealth(20); c.setAirSupply(300); mock[0].teleportTo(level, s.getX() - 1.5, s.getY(), s.getZ() + 0.5, -90f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); return true; }
        long now = System.nanoTime(); if (in == 30 || now - nextTick > 2_000_000_000L) nextTick = now; nextTick += 50_000_000L; // (his searches take real milliseconds)
        try { while (System.nanoTime() < nextTick) Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (in == 30) { mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 60, o.getZ() + 0.5, 0f, 0f); ChatListener.respond(mock[0], "now", false); return true; }
        if (began < 0) { if (!c.jobs.isEmpty()) began = in; else if (in < 200) return true; }
        if (began >= 0 && in % 5 == 0) ClaudeMod.LOGGER.info("[walk] {} t{} at {} {} {} v {} {} {}{}{}", leg.name, in - began, f(c.getX() - o.getX()), f(c.getY() - o.getY()), f(c.getZ() - o.getZ()), f(c.getDeltaMovement().horizontalDistance()), f(c.getDeltaMovement().y), c.onGround() ? "ground" : "", c.isSprinting() ? " sprint" : "", c.isSwimming() ? " swim" : "");
        boolean over = began >= 0 && c.jobs.peekLast().ended >= 0; if (began >= 0 && !over && in - began < Math.max(100, 4 * leg.most)) return true;
        String told = began < 0 ? "never began" : over ? c.jobs.peekLast().result : "still at it: " + Body.of(c).now(); int took = in - began; double off = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(leg.to));
        boolean good = leg.cant != null ? over && told.startsWith("not done") && told.contains(leg.cant) : over && told.startsWith("done") && off < 1.2 && took <= leg.most && c.getHealth() >= 20;
        if (!good) bad++; table.add(String.format(Locale.ROOT, "%s %s: %d ticks (at most %d), %.1f off, health %.0f: %s", good ? "ok " : "BAD", leg.name, took, leg.most, off, c.getHealth(), told)); ClaudeMod.LOGGER.info("[walk] {}", table.get(table.size() - 1));
        if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; ClaudeBodyTest.hEnd(c, level, o); t0 = t[0] + 1; if (++at < legs.size()) return true;
        for (String r : table) ClaudeMod.LOGGER.info("[walk] | {}", r);
        Body.test = false; Mind.testHead = null; ClaudeBodyTest.check(bad == 0, bad + " of " + table.size() + " legs: " + String.join(" | ", table.stream().filter(r -> r.startsWith("BAD")).toList()));
        ClaudeBodyTest.pass(stage, t, table.size() + " legs walked"); return true;
    }
    private static String f(double d) { return String.format(Locale.ROOT, "%.2f", d); }

    private static List<Leg> legs(int stage, ClaudeEntity c, ServerLevel level) {
        List<Leg> l = new ArrayList<>(); BlockState stone = Blocks.STONE.defaultBlockState();
        if (stage == 3210) { // the ground
            l.add(leg("open", o.offset(-15, 0, 0), o.offset(15, 0, 0), run(30), () -> { }));
            l.add(leg("round a wall", o.offset(-8, 0, 0), o.offset(8, 0, 0), run(26), () -> fill(level, o.offset(0, 0, -6), o.offset(0, 4, 9), stone)));
            l.add(leg("up stairs", o.offset(-4, 0, 0), o.offset(12, 8, 0), run(20), () -> { for (int x = 0; x < 13; x++) { int y = Math.min(x, 8); if (y > 0) fill(level, o.offset(x, 0, -1), o.offset(x, y - 1, 1), stone); if (x < 8) fill(level, o.offset(x, y, -1), o.offset(x, y, 1), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)); } }));
            l.add(leg("up blocks", o.offset(-4, 0, 0), o.offset(8, 5, 0), 90, () -> { for (int x = 1; x < 10; x++) fill(level, o.offset(x, 0, -1), o.offset(x, Math.min(x, 5) - 1, 1), stone); }));
            l.add(leg("down 3 and 2", o.offset(-6, 5, 0), o.offset(8, 0, 0), run(17), () -> { fill(level, o.offset(-10, 0, -3), o.offset(-1, 4, 3), stone); fill(level, o.offset(0, 0, -3), o.offset(3, 1, 3), stone); }));
            l.add(leg("slabs under a low roof", o.offset(-6, 0, 0), o.offset(8, 0, 0), run(17), () -> { fill(level, o.offset(-3, 0, 0), o.offset(5, 0, 0), Blocks.STONE_SLAB.defaultBlockState()); fill(level, o.offset(-4, 0, -1), o.offset(6, 3, -1), stone); fill(level, o.offset(-4, 0, 1), o.offset(6, 3, 1), stone); fill(level, o.offset(-4, 3, 0), o.offset(6, 3, 0), stone); }));
        } else if (stage == 3211) { // gaps, water, ladders, doors
            l.add(leg("gaps of 1, 2 and 3", o.offset(-8, 5, 0), o.offset(14, 5, 0), run(26), () -> { for (int[] x : new int[][] {{-12, -3}, {-1, 2}, {5, 7}, {11, 16}}) fill(level, o.offset(x[0], 4, -1), o.offset(x[1], 4, 1), stone); }));
            l.add(leg("a gap of 3 from its edge", o.offset(-1, 5, 0), o.offset(6, 5, 0), run(7) + 40, () -> { fill(level, o.offset(-6, 4, -1), o.offset(-1, 4, 1), stone); fill(level, o.offset(3, 4, -1), o.offset(8, 4, 1), stone); }));
            l.add(leg("a beam with a corner", o.offset(-8, 5, 0), o.offset(0, 5, 8), run(24), () -> { fill(level, o.offset(-10, 4, 0), o.offset(0, 4, 0), stone); fill(level, o.offset(0, 4, 0), o.offset(0, 4, 9), stone); }));
            l.add(leg("water", o.offset(-10, 0, 0), o.offset(10, 0, 0), run(12) + 80, () -> { fill(level, o.offset(-6, -3, -20), o.offset(6, -1, 20), Blocks.WATER.defaultBlockState()); }));
            l.add(leg("a long swim", o.offset(-20, 0, 0), o.offset(20, 0, 0), run(8) + 30 * 41 / 8 + 60, () -> { fill(level, o.offset(-16, -3, -25), o.offset(16, -1, 25), Blocks.WATER.defaultBlockState()); }));
            l.add(leg("a ladder", o.offset(-4, 0, 0), o.offset(4, 6, 0), run(10) + 70, () -> { fill(level, o.offset(1, 0, -3), o.offset(6, 5, 3), stone); fill(level, o.offset(0, 0, 0), o.offset(0, 5, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST)); }));
            l.add(leg("down that ladder", o.offset(4, 6, 0), o.offset(-4, 0, 0), run(10) + 70, () -> { fill(level, o.offset(1, 0, -3), o.offset(6, 5, 3), stone); fill(level, o.offset(0, 0, 0), o.offset(0, 5, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST)); }));
            l.add(leg("through a door", o.offset(-6, 0, 0), o.offset(3, 0, 0), run(10) + 20, () -> { room(level, o.offset(0, 0, -3), o.offset(6, 4, 3), stone); BlockState d = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST); level.setBlock(o, d, 2 | 16); level.setBlock(o.above(), d.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2 | 16); }));
        } else { // what he hasn't seen, and what can't be
            l.add(leg("a dead end first", o.offset(-10, 0, 0), o.offset(10, 0, 0), 400, () -> { fill(level, o.offset(4, 0, -8), o.offset(4, 4, 8), stone); fill(level, o.offset(-4, 0, -8), o.offset(4, 4, -8), stone); fill(level, o.offset(-4, 0, 8), o.offset(4, 4, 8), stone); }));
            l.add(leg("a cave that bends and climbs", o.offset(-12, 4, 8), o.offset(20, 5, 6), run(64), () -> { fill(level, o.offset(-20, 0, -14), o.offset(26, 12, 14), stone); int[][] p = {{-12, 4, 8}, {-4, 4, 8}, {-4, 2, -8}, {8, 2, -8}, {8, 5, 6}, {20, 5, 6}};
                for (int n = 0; n + 1 < p.length; n++) { int len = Math.abs(p[n + 1][0] - p[n][0]) + Math.abs(p[n + 1][2] - p[n][2]); for (int j = 0; j <= len; j++) { double f = (double) j / len; BlockPos q = o.offset((int) Math.round(p[n][0] + f * (p[n + 1][0] - p[n][0])), (int) Math.round(p[n][1] + f * (p[n + 1][1] - p[n][1])), (int) Math.round(p[n][2] + f * (p[n + 1][2] - p[n][2]))); fill(level, q.offset(-1, 0, -1), q.offset(1, 2, 1), Blocks.AIR.defaultBlockState()); } } }));
            l.add(new Leg("shut in", o.offset(0, 0, 0), o.offset(12, 0, 0), 100, "stone is in the way at", () -> room(level, o.offset(-2, 0, -2), o.offset(2, 3, 2), stone)));
            l.add(new Leg("onto a tower", o.offset(-8, 0, 0), o.offset(6, 6, 0), 400, "The nearest you'd get on foot is", () -> fill(level, o.offset(5, 0, -1), o.offset(7, 5, 1), stone)));
            l.add(new Leg("into a rock", o.offset(-8, 0, 0), o.offset(6, 0, 0), 200, "stone fills that spot", () -> fill(level, o.offset(6, 0, 0), o.offset(6, 2, 0), stone)));
        }
        return l;
    }
    private static Leg leg(String name, BlockPos start, BlockPos to, int most, Runnable set) { return new Leg(name, start, to, most, null, set); }
    /** A quarter over the exact player's, and half a second to set off. */
    private static int run(double blocks) { double x = 0, v = 0, y = 0, vy = 0; int t = 0; while (x < blocks) { t++; boolean ground = y <= 0; if (ground) { vy = 0.42; v += 0.2; } x += v += (ground ? 0.13 : 0.026) * 0.98; y = Math.max(0, y + vy); v *= ground ? 0.546 : 0.91; vy = y > 0 ? (vy - 0.08) * 0.98 : 0; } return t * 5 / 4 + 10; }
    private static void fill(ServerLevel level, BlockPos a, BlockPos b, BlockState s) { for (BlockPos q : BlockPos.betweenClosed(a, b)) level.setBlock(q, s, 2 | 16); }
    private static void room(ServerLevel level, BlockPos a, BlockPos b, BlockState s) { fill(level, a, b, s); fill(level, a.offset(1, 0, 1), b.offset(-1, -1, -1), Blocks.AIR.defaultBlockState()); }
}
