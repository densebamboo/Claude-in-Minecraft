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
    record Leg(String name, BlockPos start, BlockPos to, int most, String cant, Runnable set, String calls, java.util.function.BooleanSupplier did) { }
    private static List<Leg> legs; private static List<String> table; private static int at, t0, began, bad; private static BlockPos o; private static long nextTick; private static int heard, ended, still, worst; private static net.minecraft.world.phys.Vec3 stood = net.minecraft.world.phys.Vec3.ZERO;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { Body.test = true; at = bad = 0; t0 = 1; table = new ArrayList<>(); o = new BlockPos(66000, 160, 66000 + 100 * (stage[0] - 3210)); legs = legs(stage[0], c, level).stream().filter(l -> l.name.contains(System.getProperty("claude.leg", ""))).toList(); }
        int in = t[0] - t0; Leg leg = legs.get(at);
        if (in % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 5, o);
        if (in < 10) return true;
        for (var m : level.getEntitiesOfClass(Mob.class, new AABB(o).inflate(70))) m.discard();
        ServerLevel land = stage[0] == 3215 ? level.getServer().getLevel(net.minecraft.world.level.Level.NETHER) : level;
        if (stage[0] == 3215) { if (in % 10 == 0) land.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, c.chunkPosition(), 5, c.blockPosition()); for (var m : land.getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(40))) m.discard(); }
        if (began < 0) worst = still = 0; else if (c.position().distanceTo(stood) > 0.3 || c.body != null && c.body.keys != null && c.body.keys.work != null) { stood = c.position(); still = 0; } else if (ended < 0) worst = Math.max(worst, ++still);
        if (in == 10) {
            ClaudeBodyTest.scenarioReset(c); ClaudeBodyTest.basePlatform(level, o, 30); ClaudeBodyTest.hStart(c, h, level, mock, o); if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; c.jobs.clear(); leg.set.run(); began = ended = -1;
            boolean[] sent = {false}; heard = -1; MindStages.lead(said -> { if (heard < 0 && said.contains("Shield: always")) heard = c.tickCount; if (sent[0] && said.contains("says")) return leg.name.startsWith("his stance") ? MindStages.call("a2", "stance", "\"shield\":\"always\"") : MindStages.call("a2", "stop", ""); if (sent[0] || !said.contains("says")) return ""; sent[0] = true; return leg.calls != null ? leg.calls : MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(leg.to) + "\"" + (leg.cant == null ? "" : ",\"within\":0.5,\"on_foot\":true")); });
        }
        BlockPos s = leg.start; if (in < 30) { c.teleportTo(land, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(0, 0, 0); c.setHealth(20); c.setAirSupply(300); mock[0].teleportTo(level, s.getX() - 1.5, s.getY(), s.getZ() + 0.5, -90f, 0f); Whereabouts.toldQuiet(c, mock[0], mock[0].position()); return true; }
        long now = System.nanoTime(); if (in == 30 || now - nextTick > 2_000_000_000L) nextTick = now; nextTick += 50_000_000L; // (his searches take real milliseconds)
        try { while (System.nanoTime() < nextTick) Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        if (in == 30) { boolean by = leg.name.endsWith("to a person"); mock[0].teleportTo(level, (by ? leg.to : o).getX() + 0.5, o.getY() + (by ? 0 : 60), o.getZ() + 0.5, 0f, 0f); ChatListener.respond(mock[0], "now", false); return true; }
        if (in == 31 && leg.name.startsWith("deep under a hill")) { for (BlockPos p : BlockPos.betweenClosed(o.offset(-30, 59, -30), o.offset(30, 90, 30))) Body.of(c).seen.add(p.asLong()); Body.of(c).seen.add(o.offset(24, 20, 18).asLong()); } // (he knows the hill, and a bit of the rock over the spot, from a cave)
        if (began < 0) { if (!c.jobs.isEmpty()) began = in; else if (in < 200) return true; }
        if (began >= 0 && in == began + 20 && leg.name.startsWith("his stance")) ChatListener.respond(mock[0], "shield up", false);
        if (began >= 0 && "you stopped it".equals(leg.cant) && ended == -1 && (leg.name.startsWith("stopped in a jump") ? !c.onGround() && c.getDeltaMovement().y > 0.2 && c.getX() > o.getX() + 2.5 : in == began + leg.most - 20)) { ended = -2; ChatListener.respond(mock[0], "enough", false); }
        if (began >= 0 && leg.name.startsWith("the far bank changes") && !c.onGround() && c.getX() > o.getX() + 2.5) level.setBlock(o.offset(7, 5, 0), Blocks.WHITE_CARPET.defaultBlockState(), 3);
        if (began >= 0 && in == began + 12 && leg.name.startsWith("through a portal")) { ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos q = new BlockPos(9000, 70, 9000); nl.getChunkAt(q); for (BlockPos b : BlockPos.betweenClosed(q.offset(-20, -1, -4), q.offset(20, 3, 4))) nl.setBlock(b, b.getY() < 70 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16); c.teleportTo(nl, q.getX() + 0.5, 70, q.getZ() + 0.5, 0f, 0f); }
        if (began >= 0 && in % 5 == 0) ClaudeMod.LOGGER.info("[walk] {} t{} at {} {} {} v {} {} {}{}{}", leg.name, in - began, f(c.getX() - o.getX()), f(c.getY() - o.getY()), f(c.getZ() - o.getZ()), f(c.getDeltaMovement().horizontalDistance()), f(c.getDeltaMovement().y), c.onGround() ? "ground" : "", c.isSprinting() ? " sprint" : "", c.isSwimming() ? " swim" : "");
        boolean over = began >= 0 && c.jobs.peekLast().ended >= 0 && c.jobs.size() >= (leg.calls == null ? 1 : leg.calls.split("tool_use", -1).length - 1); if (began >= 0 && !over && in - began < Math.max(100, 4 * leg.most) || over && in - (ended = ended < 0 ? in : ended) < 20) return true; // (and stands there a second later)
        String told = began < 0 ? "never began" : over ? c.jobs.peekLast().result : "still at it: " + Body.of(c).now(); int took = (over ? ended : in) - began; double off = c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(leg.to));
        boolean good = leg.cant != null ? over && !told.startsWith("done") && told.contains(leg.cant) : over && told.startsWith("done") && (leg.did != null || off < 1.2) && took <= leg.most && c.getHealth() >= 20; good &= leg.did == null || leg.did.getAsBoolean(); if (stage[0] == 3215) { if (over && told.startsWith("done") && worst < 20 && c.getHealth() >= 20) good = true; told = "longest without a step or a blow " + worst + " ticks; " + told; }
        if (!good) bad++; table.add(String.format(Locale.ROOT, "%s %s: %d ticks (at most %d), %.1f off, health %.0f: %s", good ? "ok " : "BAD", leg.name, took, leg.most, off, c.getHealth(), told)); ClaudeMod.LOGGER.info("[walk] {}", table.get(table.size() - 1));
        if (c.mind != null) c.mind.close(); c.mind = null; c.body = null; ClaudeBodyTest.hEnd(c, level, o); t0 = t[0] + 1; if (++at < legs.size()) return true;
        for (String r : table) ClaudeMod.LOGGER.info("[walk] | {}", r);
        Body.test = false; Mind.testHead = null; ClaudeBodyTest.check(bad == 0, bad + " of " + table.size() + " legs: " + String.join(" | ", table.stream().filter(r -> r.startsWith("BAD")).toList()));
        ClaudeBodyTest.pass(stage, t, table.size() + " legs walked"); return true;
    }
    private static String f(double d) { return String.format(Locale.ROOT, "%.2f", d); }

    private static List<Leg> legs(int stage, ClaudeEntity c, ServerLevel level) {
        if (stage < 3210) return BodyJobStages.legs(stage, c, level, o);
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
            for (boolean foot : new boolean[] {true, false}) l.add(new Leg("off magma, up a flooded shaft" + (foot ? " on foot" : ""), o.offset(0, 1, 0), o.offset(8, 13, 0), 400, null, () -> { kit(c); fill(level, o.offset(-3, 0, -3), o.offset(12, 12, 3), stone); fill(level, o.offset(0, 1, 0), o.offset(0, 12, 0), Blocks.WATER.defaultBlockState()); level.setBlock(o, Blocks.MAGMA_BLOCK.defaultBlockState(), 3); for (int y = 1; y <= 12; y++) level.setBlock(o.above(y), Blocks.BUBBLE_COLUMN.defaultBlockState(), 3); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 13, 0)) + "\",\"within\":0.5,\"on_foot\":" + foot), () -> c.getY() > o.getY() + 12));
        } else if (stage == 3214) { // edges (the dragon run's deaths 11 and 12), a portal, a goal far off and deep below
            for (int x : new int[] {0, -6}) l.add(leg("nineteen down into a pool of one block" + (x == 0 ? "" : ", from the side"), o.offset(x, 19, x == 0 ? 5 : 0), o.offset(5, 1, -5), run(24) + 60, () -> { fill(level, o.offset(-10, 0, 0), o.offset(10, 18, 8), stone); fill(level, o.offset(-10, 0, -9), o.offset(10, 0, -1), stone); level.setBlock(o.offset(0, 0, -1), Blocks.WATER.defaultBlockState(), 3); }));
            l.add(new Leg("through a portal on the way", o.offset(-15, 0, 0), o.offset(15, 0, 0), 60, "nether", () -> { }, null, () -> c.level() != level));
            l.add(new Leg("near enough, over the end of his bridge", o.offset(-14, 6, 0), o.offset(8, 6, 0), 300, null, () -> { c.getInventory().add(new ItemStack(Items.GRANITE, 40)); fill(level, o.offset(-18, 5, -2), o.offset(-8, 5, 2), stone); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 6, 0)) + "\",\"within\":10"), () -> c.getY() > o.getY() + 5));
            for (int back = 0; back < 6; back++) { int late = 105 + 3 * back; l.add(new Leg("a run of " + (6 + back) + ", his bridge, a stop on it", o.offset(-14 - back, 6, 0), o.offset(26, 6, 0), late, "you stopped it", () -> { c.getInventory().add(new ItemStack(Items.GRANITE, 60)); fill(level, o.offset(-21, -1, -3), o.offset(29, 10, 3), stone); fill(level, o.offset(-20, 6, -2), o.offset(28, 9, 2), Blocks.AIR.defaultBlockState()); fill(level, o.offset(-7, 0, -2), o.offset(24, 5, 2), Blocks.AIR.defaultBlockState()); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(26, 6, 0)) + "\",\"within\":1"), () -> c.getY() > o.getY() + 5 && c.getX() > o.getX() - 6)); }
            l.add(new Leg("the far bank changes in his leap", o.offset(-8, 5, 0), o.offset(14, 5, 0), 120, null, () -> { for (int[] x : new int[][] {{-12, -3}, {-1, 2}, {5, 7}, {11, 16}}) fill(level, o.offset(x[0], 4, -1), o.offset(x[1], 4, 1), stone); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(14, 5, 0)) + "\",\"within\":1,\"on_foot\":true"), () -> c.getY() > o.getY() + 4));
            l.add(new Leg("stopped in a jump", o.offset(-8, 5, 0), o.offset(14, 5, 0), 120, "you stopped it", () -> { for (int[] x : new int[][] {{-12, -3}, {-1, 2}, {5, 7}, {11, 16}}) fill(level, o.offset(x[0], 4, -1), o.offset(x[1], 4, 1), stone); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(14, 5, 0)) + "\",\"within\":1,\"on_foot\":true"), () -> c.getY() > o.getY() + 4));
            l.add(new Leg("far off and deep below", o.offset(0, 24, 0), o.offset(146, -98, 0), 140, "you stopped it", () -> { kit(c); fill(level, o.offset(-25, 0, -25), o.offset(25, 23, 25), stone); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(146, -98, 0)) + "\",\"within\":2"), () -> c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(o.offset(0, 24, 0))) > 8));
        } else if (stage == 3216) { // fifty-six down and thirty across, in rock with a cave through it (the dragon run, 18:26:56: 831 s and 103 stone)
            BlockPos to = o.offset(24, 6, 18); l.add(new Leg("deep under a hill, a cave on the way", o.offset(0, 60, 0), to, 2500, null, () -> { kit(c); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); fill(level, o.offset(-30, 0, -30), o.offset(30, 59, 30), stone); fill(level, o.offset(-10, 30, -12), o.offset(20, 34, -4), Blocks.AIR.defaultBlockState()); for (int n = 0; n < 26; n++) fill(level, o.offset(-10 - n % 2, 35 + n, -10 + n / 2), o.offset(-7, 38 + n, -8 + n / 2), Blocks.AIR.defaultBlockState()); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"within\":1"), () -> worst < 20));
        } else if (stage == 3215) { // a hundred and fifty over natural land in the Nether (the dragon run, 17:00:53: 33 s without a step)
            ServerLevel nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
            for (int n = 0; n < 2; n++) { BlockPos s = floor(nl, 9000 + 900 * n, 12000), to = floor(nl, 9150 + 900 * n, 12000);
                l.add(new Leg("natural land " + (n + 1), s, to, 1220, "you stopped it", () -> { for (var i : List.of(new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.IRON_PICKAXE))) c.getInventory().add(i); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\",\"within\":4"), () -> worst < 20));
            }
        } else if (stage == 3213) { // his hands
            BlockPos p = o.offset(4, 0, 0); String at = "\"at\":\"" + MindStages.xyz(p) + "\""; Runnable kit = () -> kit(c);
            l.add(new Leg("dig stone", o.offset(-4, 0, 0), p, run(5) + 9, null, () -> { kit.run(); level.setBlock(p, stone, 3); }, MindStages.call("a1", "dig", at), () -> level.getBlockState(p).isAir() && c.jobs.peekLast().result.contains("cobblestone")));
            l.add(new Leg("pick up what he just dug", o, o.offset(4, 0, 0), 60, null, () -> { kit.run(); level.setBlock(p, stone, 3); level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, o.getX() - 2.5, o.getY(), o.getZ() + 0.5, new ItemStack(Items.COAL), 0, 0, 0)); }, MindStages.call("a1", "dig", at) + "," + MindStages.call("a2", "pick_up", ""), () -> c.getInventory().countItem(Items.COBBLESTONE) == 1));
            l.add(new Leg("down his own stairs, blocks on him", o.offset(0, 9, 0), o.offset(9, 0, 0), 90, null, () -> { kit.run(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); for (int n = 0; n < 10; n++) { fill(level, o.offset(n, 0, -1), o.offset(n, 11, 1), stone); fill(level, o.offset(n, 9 - n, 0), o.offset(n, 12 - n, 0), Blocks.AIR.defaultBlockState()); } }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(9, 0, 0)) + "\""), () -> c.getInventory().countItem(Items.COBBLESTONE) == 64));
            BlockPos ore = o.offset(5, 2, 0); l.add(new Leg("an ore under another, in the rock", o, ore, 230, null, () -> { kit.run(); fill(level, o.offset(2, 0, -3), o.offset(8, 4, 3), stone); fill(level, ore, ore.above(), Blocks.IRON_ORE.defaultBlockState()); }, MindStages.call("a1", "dig", "\"at\":\"" + MindStages.xyz(ore) + "\""), () -> level.getBlockState(ore).isAir()));
            l.add(new Leg("an ore he sees through a crack, a shaft up beside him", o.offset(0, 2, 0), o.offset(0, 3, -7), 260, null, () -> { kit.run(); fill(level, o.offset(-14, 0, -14), o.offset(12, 14, 12), stone); fill(level, o.offset(-1, 2, 0), o.offset(0, 3, 0), Blocks.AIR.defaultBlockState()); fill(level, o.offset(0, 3, -6), o.offset(0, 3, -1), Blocks.AIR.defaultBlockState()); level.setBlock(o.offset(0, 3, -7), Blocks.IRON_ORE.defaultBlockState(), 3); for (int n = 0; n < 12; n++) fill(level, o.offset(-1 - n, 3 + n, 0), o.offset(-1 - n, Math.min(14, 6 + n), 0), Blocks.AIR.defaultBlockState()); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(0, 3, -7)) + "\",\"within\":1"), () -> c.getY() < o.getY() + 5));
            l.add(new Leg("dig with a bare hand", o, p, run(1) + 160, null, () -> { kit.run(); level.setBlock(p, stone, 3); }, MindStages.call("a1", "dig", at + ",\"with\":\"\""), () -> level.getBlockState(p).isAir() && c.jobs.peekLast().result.contains("another tool")));
            l.add(new Leg("leave what's somebody's", o, p, 40, "'s and stands as it was", () -> { kit.run(); level.setBlock(p, stone, 3); com.claudemod.entity.life.Owners.put(owner(level), level, p); }, MindStages.call("a1", "dig", at), () -> level.getBlockState(p).is(Blocks.STONE)));
            l.add(new Leg("dig it when told so", o, p, run(1) + 9, null, () -> { kit.run(); level.setBlock(p, stone, 3); com.claudemod.entity.life.Owners.put(owner(level), level, p); }, MindStages.call("a1", "dig", at + ",\"theirs\":true"), () -> level.getBlockState(p).isAir()));
            l.add(new Leg("a stair as told", o.offset(-3, 0, 0), p, 60, null, () -> { kit.run(); fill(level, p.offset(1, 0, -1), p.offset(1, 2, 1), stone); }, MindStages.call("a1", "place", "\"item\":\"oak_stairs[facing=east,half=top]\"," + at), () -> level.getBlockState(p).is(Blocks.OAK_STAIRS) && level.getBlockState(p).getValue(StairBlock.FACING) == Direction.EAST && level.getBlockState(p).getValue(StairBlock.HALF) == net.minecraft.world.level.block.state.properties.Half.TOP));
            l.add(new Leg("a stair no click makes", o.offset(-3, 0, 0), p, 300, "no spot round", () -> { kit.run(); fill(level, p.offset(1, 0, -1), p.offset(1, 2, 1), stone); }, MindStages.call("a1", "place", "\"item\":\"oak_stairs[facing=west,half=top]\"," + at), () -> level.getBlockState(p).isAir()));
            l.add(new Leg("against a workbench", o, p.above(), 40, null, () -> { kit.run(); level.setBlock(p, Blocks.CRAFTING_TABLE.defaultBlockState(), 3); }, MindStages.call("a1", "place", "\"item\":\"dirt\",\"at\":\"" + MindStages.xyz(p.above()) + "\""), () -> level.getBlockState(p.above()).is(Blocks.DIRT) && c.containerMenu == c.inventoryMenu));
            l.add(new Leg("into the grass there", o, p, 40, null, () -> { kit.run(); level.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2 | 16); }, MindStages.call("a1", "place", "\"item\":\"dirt\"," + at), () -> level.getBlockState(p).is(Blocks.DIRT)));
            l.add(new Leg("onto nothing", o, p, 40, "nothing beside", kit, MindStages.call("a1", "place", "\"item\":\"dirt\",\"at\":\"" + MindStages.xyz(p.above(3)) + "\""), () -> true));
            l.add(new Leg("pick up three", o, p, 90, null, () -> { for (int[] q : new int[][] {{4, 0}, {6, 3}, {5, -4}}) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, o.getX() + q[0] + 0.5, o.getY(), o.getZ() + q[1] + 0.5, new ItemStack(Items.COAL), 0, 0, 0)); }, MindStages.call("a1", "pick_up", "\"what\":\"coal\""), () -> c.getInventory().countItem(Items.COAL) == 3));
            l.add(new Leg("five dirt to a person", o.offset(-6, 0, 0), p, run(8) + 80, null, kit, MindStages.call("a1", "throw", "\"what\":\"dirt\",\"count\":5,\"to\":\"test-mock-player\""), () -> c.getInventory().countItem(Items.DIRT) == 15 && level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(p).inflate(2)).stream().mapToInt(i -> i.getItem().getCount()).sum() == 5));
            l.add(new Leg("the sword in his other hand", o, o, 10, null, kit, MindStages.call("a1", "hold", "\"what\":\"iron_sword\",\"other_hand\":true"), () -> c.getOffhandItem().is(Items.IRON_SWORD)));
            l.add(new Leg("his stance told on the way", o.offset(-15, 0, 0), o.offset(15, 0, 0), run(30), null, kit, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(15, 0, 0)) + "\",\"within\":0.5"), () -> heard > 0 && heard < c.tickCount - 40 && c.jobs.size() == 1));
            l.add(new Leg("over a gap, on what he has most of", o.offset(-6, 6, 0), o.offset(6, 6, 0), 120, null, () -> { c.getInventory().add(new ItemStack(Items.IRON_BLOCK, 9)); kit.run(); fill(level, o.offset(-10, 5, -1), o.offset(-4, 5, 1), stone); fill(level, o.offset(4, 5, -1), o.offset(10, 5, 1), stone); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(6, 6, 0)) + "\",\"within\":1"), () -> c.getInventory().countItem(Items.IRON_BLOCK) == 9 && c.getY() > o.getY() + 5));
            l.add(new Leg("twenty down into the rock", o.offset(-10, 21, 0), o.offset(8, 1, 0), 900, null, () -> { kit(c); fill(level, o.offset(-12, 0, -8), o.offset(20, 20, 8), stone); fill(level, o.offset(7, 1, -1), o.offset(9, 3, 1), Blocks.AIR.defaultBlockState()); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 1, 0)) + "\",\"within\":1"), () -> true));
            l.add(new Leg("down into the rock", o.offset(-6, 6, 0), o.offset(4, 1, 0), 330, null, () -> { kit.run(); fill(level, o.offset(-10, 0, -6), o.offset(12, 5, 6), stone); fill(level, o.offset(3, 1, -1), o.offset(5, 3, 1), Blocks.AIR.defaultBlockState()); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(4, 1, 0)) + "\",\"within\":1"), () -> c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(o.offset(4, 1, 0))) < 1.6));
            l.add(new Leg("somebody's house, shut", o.offset(-8, 0, 0), p, 300, "is in the way at", () -> { kit.run(); fill(level, o.offset(2, 0, -2), o.offset(6, 3, 2), stone); fill(level, o.offset(3, 0, -1), o.offset(5, 2, 1), Blocks.AIR.defaultBlockState()); ServerPlayer w = owner(level); for (BlockPos q : BlockPos.betweenClosed(o.offset(2, -1, -2), o.offset(6, 3, 2))) if (!level.getBlockState(q).isAir()) com.claudemod.entity.life.Owners.put(w, level, q); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(p) + "\",\"within\":0.5"), () -> level.getBlockState(o.offset(2, 0, 0)).is(Blocks.STONE)));
        } else { // what he hasn't seen, and what can't be
            l.add(leg("a dead end first", o.offset(-10, 0, 0), o.offset(10, 0, 0), 400, () -> { fill(level, o.offset(4, 0, -8), o.offset(4, 4, 8), stone); fill(level, o.offset(-4, 0, -8), o.offset(4, 4, -8), stone); fill(level, o.offset(-4, 0, 8), o.offset(4, 4, 8), stone); }));
            l.add(leg("a cave that bends and climbs", o.offset(-12, 4, 8), o.offset(20, 5, 6), run(64), () -> { fill(level, o.offset(-20, 0, -14), o.offset(26, 12, 14), stone); int[][] p = {{-12, 4, 8}, {-4, 4, 8}, {-4, 2, -8}, {8, 2, -8}, {8, 5, 6}, {20, 5, 6}};
                for (int n = 0; n + 1 < p.length; n++) { int len = Math.abs(p[n + 1][0] - p[n][0]) + Math.abs(p[n + 1][2] - p[n][2]); for (int j = 0; j <= len; j++) { double f = (double) j / len; BlockPos q = o.offset((int) Math.round(p[n][0] + f * (p[n + 1][0] - p[n][0])), (int) Math.round(p[n][1] + f * (p[n + 1][1] - p[n][1])), (int) Math.round(p[n][2] + f * (p[n + 1][2] - p[n][2]))); fill(level, q.offset(-1, 0, -1), q.offset(1, 2, 1), Blocks.AIR.defaultBlockState()); } } }));
            l.add(new Leg("shut in", o.offset(0, 0, 0), o.offset(12, 0, 0), 100, "stone is in the way at", () -> room(level, o.offset(-2, 0, -2), o.offset(2, 3, 2), stone), null, null));
            l.add(new Leg("onto a tower", o.offset(-8, 0, 0), o.offset(6, 6, 0), 400, "The nearest you'd get is", () -> fill(level, o.offset(5, 0, -1), o.offset(7, 5, 1), stone), null, null));
            l.add(new Leg("into a rock", o.offset(-8, 0, 0), o.offset(6, 0, 0), 200, "stone fills that spot", () -> fill(level, o.offset(6, 0, 0), o.offset(6, 2, 0), stone), null, null));
        }
        return l;
    }
    /** The first spot from there on with a floor and room over it. */
    private static BlockPos floor(ServerLevel l, int x, int z) { for (;; x++) for (int y = 40; y < 100; y++) { BlockPos p = new BlockPos(x, y, z); l.getChunkAt(p); if (l.getBlockState(p.below()).isSolidRender(l, p.below()) && l.getBlockState(p).isAir() && l.getBlockState(p.above()).isAir()) return p; } }
    private static void kit(ClaudeEntity c) { for (var i : List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.DIRT, 20), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.OAK_STAIRS, 4))) c.getInventory().add(i); }
    static ServerPlayer owner(ServerLevel level) { return level.getServer().getPlayerList().getPlayers().stream().filter(p -> !ClaudeEntity.isClaude(p)).findFirst().orElseThrow(); }
    private static Leg leg(String name, BlockPos start, BlockPos to, int most, Runnable set) { return new Leg(name, start, to, most, null, set, null, null); }
    /** A quarter over the exact player's, and half a second to set off. */
    static int run(double blocks) { double x = 0, v = 0, y = 0, vy = 0; int t = 0; while (x < blocks) { t++; boolean ground = y <= 0; if (ground) { vy = 0.42; v += 0.2; } x += v += (ground ? 0.13 : 0.026) * 0.98; y = Math.max(0, y + vy); v *= ground ? 0.546 : 0.91; vy = y > 0 ? (vy - 0.08) * 0.98 : 0; } return t * 5 / 4 + 10; }
    static void fill(ServerLevel level, BlockPos a, BlockPos b, BlockState s) { for (BlockPos q : BlockPos.betweenClosed(a, b)) level.setBlock(q, s, 2 | 16); }
    private static void room(ServerLevel level, BlockPos a, BlockPos b, BlockState s) { fill(level, a, b, s); fill(level, a.offset(1, 0, 1), b.offset(-1, -1, -1), Blocks.AIR.defaultBlockState()); }
}
