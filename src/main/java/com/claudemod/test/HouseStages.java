package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stages 2171-2179 (his house's yard, roof and stations, his portal at his base; the user 12-15): their own class, ClaudeBodyTest's constant pool is full. Its helpers by name. */
final class HouseStages {
    private HouseStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2166: return st2166(stage, t, c, h, level, mock);
            case 2171: return st2171(stage, t, c, h, level, mock);
            case 2172: return st2172(stage, t, c, h, level, mock);
            case 2173: return st2173(stage, t, c, h, level, mock);
            case 2174: return st2174(stage, t, c, h, level, mock);
            case 2175: return st2175(stage, t, c, h, level, mock);
            case 2176: return st2176(stage, t, c, h, level, mock);
            case 2177: return st2177(stage, t, c, h, level, mock);
            case 2178: return st2178(stage, t, c, h, level, mock);
            case 2179: return st2179(stage, t, c, h, level, mock);
            case 2189: return st2189(stage, t, c, h, level, mock);
            case 2193: return st2193(stage, t, c, h, level, mock);
            case 2196: return st2196(stage, t, c, h, level, mock);
            case 2197: return st2197(stage, t, c, h, level, mock);
            case 2198: return st2198(stage, t, c, h, level, mock);
            case 2199: return st2199(stage, t, c, h, level, mock);
            case 2210: s2210Phase = -1; s2210In = 0; s2210Sand = false; return st2210(stage, t, c, h, level, mock);
            case 2218: s2210Phase = -1; s2210In = 0; s2210Sand = true; return st2210(stage, t, c, h, level, mock); // (stage 2218: 2210 in a sand yard, sand in his pack, no dirt to speak of)
            case 2213: s2210Phase = 19; s2210In = 0; s2210Sand = false; return st2210(stage, t, c, h, level, mock); // (stage 2213: 2210 with his walk off set going at tick 19 of 20, its yard check 15 ticks in)
            case 2215: s2215Mob = false; return st2215(stage, t, c, h, level, mock);
            case 2216: s2215Mob = true; return st2215(stage, t, c, h, level, mock); // (stage 2216: 2215 with a hostile in sight by his cover)
            case 2217: return st2217(stage, t, c, h, level, mock);
            case 2219: return st2219(stage, t, c, h, level, mock);
            case 2226: return st2226(stage, t, c, h, level, mock);
            case 2227: return st2227(stage, t, c, h, level, mock);
            case 2228: return st2228(stage, t, c, h, level, mock);
            case 2229: return st2229(stage, t, c, h, level, mock);
            case 2230: return st2230(stage, t, c, h, level, mock);
            case 2231: return st2231(stage, t, c, h, level, mock);
            case 2659: return st2659(stage, t, c, h, level, mock);
            case 2232: return st2232(stage, t, c, h, level, mock);
            case 2233: return st2233(stage, t, c, h, level, mock);
            case 2234: return st2234(stage, t, c, h, level, mock);
            case 2235: return st2235(stage, t, c, h, level, mock);
            case 2236: return st2236(stage, t, c, h, level, mock);
            case 2237: return st2237(stage, t, c, h, level, mock);
            case 2238: return st2238(stage, t, c, h, level, mock);
            case 2239: return st2239(stage, t, c, h, level, mock);
            case 2246: return st2246(stage, t, c, h, level, mock);
            case 2247: case 2660: case 2661: case 2675: return st2247(stage, t, c, h, level, mock);
            case 2687: return st2687(stage, t, c, h, level, mock);
            case 2688: return st2688(stage, t, c, h, level, mock);
            case 2671: return st2671(stage, t, c, h, level, mock);
            case 2248: return st2248(stage, t, c, h, level, mock);
            case 2249: s2249Kit = false; s2249Both = false; return st2249(stage, t, c, h, level, mock);
            case 2338: s2249Kit = false; s2249Both = true; return st2249(stage, t, c, h, level, mock);
            case 2335: return st2335(stage, t, c, h, level, mock);
            case 2337: return st2337(stage, t, c, h, level, mock);
            case 2336: s2249Kit = true; s2249Both = false; return st2249(stage, t, c, h, level, mock);
            case 2250: return st2250(stage, t, c, h, level, mock);
            case 2251: return st2251(stage, t, c, h, level, mock);
            case 2252: return st2252(stage, t, c, h, level, mock);
            case 2253: return st2253(stage, t, c, h, level, mock);
            case 2254: return st2254(stage, t, c, h, level, mock);
            case 2255: return st2255(stage, t, c, h, level, mock);
            case 2256: return st2256(stage, t, c, h, level, mock);
            case 2257: return st2257(stage, t, c, h, level, mock);
            case 2258: return st2258(stage, t, c, h, level, mock);
            case 2259: return st2259(stage, t, c, h, level, mock);
            case 2290: return st2290(stage, t, c, h, level, mock);
            case 2291: return st2291(stage, t, c, h, level, mock);
            case 2292: return st2292(stage, t, c, h, level, mock);
            case 2293: return st2293(stage, t, c, h, level, mock);
            case 2294: return st2294(stage, t, c, h, level, mock);
            case 2295: return st2295(stage, t, c, h, level, mock);
            case 2296: return st2296(stage, t, c, h, level, mock);
            case 2297: return st2297(stage, t, c, h, level, mock);
            case 2298: return st2298(stage, t, c, h, level, mock);
            case 2299: return st2299(stage, t, c, h, level, mock);
            case 2300: return st2300(stage, t, c, h, level, mock);
            case 2304: return st2304(stage, t, c, h, level, mock);
            case 2334: return st2334(stage, t, c, h, level, mock);
            case 2339: return st2339(stage, t, c, h, level, mock);
            case 2214: s2210Phase = 11; s2210In = 1; s2210Sand = false; return st2210(stage, t, c, h, level, mock); // (stage 2214: from 1 in and 2 aside of his door, his wall on the line to his step, his walk off set going at tick 11 of 20, the check 3 ticks in: in his house still)
            case 2211: return st2211(stage, t, c, h, level, mock);
            case 2212: return st2212(stage, t, c, h, level, mock);
            case 2184: return st2184(stage, t, c, h, level, mock);
            case 2185: return st2185(stage, t, c, h, level, mock);
            case 2186: return st2186(stage, t, c, h, level, mock);
            case 2187: return st2187(stage, t, c, h, level, mock);
            case 2188: return st2188(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }
    static void s215Tick(int[] t, ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o) { ClaudeBodyTest.s215Tick(t, c, level, mock, o); }
    static com.claudemod.entity.life.HouseBlueprint s216House(ClaudeEntity c, ServerLevel level, ServerPlayer player, BlockPos o, String model) { return ClaudeBodyTest.s216House(c, level, player, o, model); }
    static void s215Intact(ServerLevel level, ClaudeEntity c, String stageName) { ClaudeBodyTest.s215Intact(level, c, stageName); }
    static int s215Count(ServerLevel level, java.util.Collection<BlockPos> chests, net.minecraft.world.item.Item it) { return ClaudeBodyTest.s215Count(level, chests, it); }
    static void basePlatform(ServerLevel level, BlockPos o, int r) { ClaudeBodyTest.basePlatform(level, o, r); }

    // ---- stages 2171-2175: his yard solid and level, his scaffold down, his stations in and out of his door's way (the user 12-15, World 21's house at 379,69,-258; Day to Day 12-15) ----
    private static final java.util.List<BlockPos> s2171Crater = new java.util.ArrayList<>(), s2171Holes = new java.util.ArrayList<>(), s2171Litter = new java.util.ArrayList<>(), s2171Stations = new java.util.ArrayList<>(); private static int s2171T0;
    /** The open cells of a list (nothing to stand on or in). */
    private static int s2171Open(ServerLevel level, java.util.List<BlockPos> l) { int n = 0; for (BlockPos q : l) if (level.getBlockState(q).getCollisionShape(level, q).isEmpty()) n++; return n; }
    private static int s2171Standing(ServerLevel level, java.util.List<BlockPos> l) { int n = 0; for (BlockPos q : l) if (!level.getBlockState(q).isAir()) n++; return n; }
    /** His dirt pillar `high` tall at `foot` and a bridge off its top `len` long toward `d`: on his ledger as he puts them down. */
    private static void s2171Pillar(ClaudeEntity c, ServerLevel level, BlockPos foot, int high, net.minecraft.core.Direction d, int len) {
        java.util.List<BlockPos> put = new java.util.ArrayList<>(); for (int y = 0; y < high; y++) put.add(foot.above(y)); for (int k = 1; k <= len; k++) put.add(foot.above(high - 1).relative(d, k));
        for (BlockPos q : put) { level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.DIRT.defaultBlockState(), Blocks.AIR.defaultBlockState()); s2171Litter.add(q.immutable());
            check(com.claudemod.entity.life.TempLedger.has(c, q), "setup: his dirt at " + q.toShortString() + " isn't on his ledger"); }
    }
    /** Stage 2171 (the user 12-15, World 21: "a bunch of holes around his house ... the area around his house should be solid ground", "a crafting table blocking his door, and a chest and furnace on the outside of his house", "a dirt pillar he littered right outside of his house"; his yard upkeep never ran on the dragon run, BaseYard.round was off for it): his designed house on a timed dragon run, its yard as World 21's: holes 1 to 3 deep two out of his door, a creeper's crater 3 deep on his list with 2 more dug under its middle, a shaft up out of the ground, his dirt pillar 4 high with a bridge off its top over the crater, his table in front of his door, his furnace against his front wall, his junk chest against his back wall with junk in it. A pile of his things pending in his world, its clock running while he's here: his yard waits (one in the Nether is frozen and holds nothing: stage 2234; Day to Day 12-17). The pile picked up: his upkeep puts it right, every hole filled level, the pillar and bridge up, table, furnace and chest taken in, the junk in his house; his house as it was. */
    static boolean st2171(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(46800, 140, 41000); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); BlockPos pile = new BlockPos(46824, 140, 41008); // (in his world, 24 off, its spot entity-ticking: its clock runs while he's here; one in the Nether, or out of a player's range, is frozen and holds nothing, stage 2234)
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
            c.prefs.remove("house_size"); c.playerGoal = "beat the ender dragon"; c.projectOrigin = hb.centre(); c.lastStep = null; // (as World 21: a timed run, his full house from before the safehouse)
            int y0 = hb.corner.getY(); var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell();
            s2171Holes.clear(); s2171Crater.clear(); s2171Litter.clear(); s2171Stations.clear();
            java.util.function.BiConsumer<BlockPos, Integer> dig = (top, n) -> { for (int k = 1; k <= n; k++) { BlockPos q = new BlockPos(top.getX(), y0 - k, top.getZ()); check(!hb.touches(q), "setup: a hole cell in his house " + q.toShortString()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2171Holes.add(q); } };
            dig.accept(d.relative(f, 2), 3); dig.accept(d.relative(f, 2).relative(side), 1); dig.accept(d.relative(f, 2).relative(side, -1), 2); // his door's holes, two out (World 21's 385-389,-259)
            BlockPos cc = d.relative(f, 7).relative(side, -4); // a creeper's crater 7 out, on his list as the blast left it; 2 more under its middle (World 21's north hole, 5 to 6 deep)
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int k = 1; k <= 3; k++) { BlockPos q = new BlockPos(cc.getX() + dx, y0 - k, cc.getZ() + dz); com.claudemod.director.BaseYard.craters(c).put(q, level.getBlockState(q)); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2171Holes.add(q); s2171Crater.add(q); }
            for (int k = 4; k <= 5; k++) { BlockPos q = new BlockPos(cc.getX(), y0 - k, cc.getZ()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2171Holes.add(q); s2171Crater.add(q); }
            BlockPos sh = d.relative(f, 6).relative(side, 4); for (int k = 1; k <= 9; k++) { BlockPos q = new BlockPos(sh.getX(), y0 - k, sh.getZ()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (k <= 3) s2171Holes.add(q); } // his shaft up out of the ground (World 21's 386,10..69,-262): capped, its top three filled
            s2171Pillar(c, level, d.relative(f, 6).relative(side, -1), 4, side.getOpposite(), 3); // his dirt pillar and its bridge out over the crater (World 21's 385,69..72,-262)
            BlockPos table = d.relative(f), furnace = d.relative(f).relative(side, 3), chest = d; while (hb.touches(chest) || hb.touches(chest.below())) chest = chest.relative(f.getOpposite()); // his table in front of his door, his furnace against his front wall, his junk chest against his back wall
            for (BlockPos q : new BlockPos[] {table, furnace, chest}) check(!hb.touches(q), "setup: a station cell in his house " + q.toShortString());
            level.setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState(), 2 | 16); level.setBlock(furnace, Blocks.FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, f), 2 | 16); level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2 | 16);
            if (level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.setItem(0, new ItemStack(Items.ROTTEN_FLESH, 8)); box.setItem(1, new ItemStack(Items.GRAVEL, 12)); }
            c.myStations.add(table); c.myStations.add(furnace); c.myStations.add(chest); c.storageChests.add(chest); c.prefs.put("junk_chests", chest.getX() + " " + chest.getY() + " " + chest.getZ()); com.claudemod.entity.life.ChestLedger.look(c, level, chest);
            s2171Stations.add(table); s2171Stations.add(furnace); s2171Stations.add(chest);
            for (var it : new net.minecraft.world.item.Item[] {Items.STONE_PICKAXE, Items.STONE_SHOVEL, Items.STONE_AXE, Items.STONE_SWORD}) c.getInventory().add(new ItemStack(it));
            c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, st0);
            var pileItems = java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS)), at.apply(new ItemStack(Items.DIAMOND_SWORD))); for (var e : pileItems) { e.setNeverPickUp(); e.setUnlimitedLifetime(); level.addFreshEntity(e); } // (on the ground, as a pile is: a spot loaded with nothing there reads as gone)
            com.claudemod.entity.life.DeathLog.died(c, level, pile, pileItems);
            ClaudeMod.LOGGER.info("[Claude test] stage 2171: {} facing {}, door {}; {} hole cell(s), crater at {}, shaft at {}, pillar {}, table {}, furnace {}, junk chest {}", hb, f.getName(), d.toShortString(), s2171Holes.size(), cc.toShortString(), sh.toShortString(), s2171Litter.get(0).toShortString(), table.toShortString(), furnace.toShortString(), chest.toShortString());
            s2171T0 = 0; return true;
        }
        if (t[0] < 20 || c.house == null) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        s215Intact(level, c, "2171");
        int open = s2171Open(level, s2171Holes), litter = s2171Standing(level, s2171Litter), stations = s2171Standing(level, s2171Stations);
        if (s2171T0 == 0) { // his things in a pile, its clock running here: the yard waits for them
            check(t[0] < 60 || com.claudemod.entity.life.DeathLog.ticking(c, level) != null, "setup: his pile's clock isn't running in his world"); // (its chunk entity-ticking once the stage's ticket has spread)
            for (Task k : c.tasks) check(!(k instanceof Task.Place pl && s2171Crater.contains(pl.pos()) || k instanceof Task.Break br && s2171Stations.contains(br.pos())), "his pile pending and his yard's work went first: " + k);
            check(s2171Open(level, s2171Crater) == s2171Crater.size() && stations == 3, "his pile pending and his yard's crater or stations were seen to: " + s2171Open(level, s2171Crater) + " of " + s2171Crater.size() + " crater cells open, " + stations + " of 3 stations");
            if (t[0] >= 400) { com.claudemod.entity.life.DeathLog.reset(c); for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(new BlockPos(46824, 140, 41008)).inflate(4))) e.discard(); s2171T0 = t[0]; ClaudeMod.LOGGER.info("[Claude test] stage 2171: his pile picked up at tick {}", t[0]); }
            return true;
        }
        int flesh = s215Count(level, c.house.chestCells(), Items.ROTTEN_FLESH) + c.inventory.count(s -> s.is(Items.ROTTEN_FLESH));
        if (idle && open == 0 && litter == 0 && stations == 0 && flesh >= 8) { pass(stage, t, "his yard put right on his dragon run once his pile was picked up: " + s2171Holes.size() + " hole cell(s) filled level (his door's, the crater and under it, his shaft's top), his pillar and bridge up, his table, furnace and junk chest in, the junk in his house; his house as it was (" + (t[0] - s2171T0) + " ticks)"); c.playerGoal = ""; c.prefs.remove("junk_chests"); return true; }
        if (t[0] - s2171T0 > 20 * 360) check(false, "6 min after his pile and his yard isn't right: " + open + " of " + s2171Holes.size() + " hole cell(s) open (" + s2171Holes.stream().filter(q -> level.getBlockState(q).getCollisionShape(level, q).isEmpty()).limit(4).map(BlockPos::toShortString).toList() + "), " + litter + " of " + s2171Litter.size() + " pillar/bridge block(s) standing, " + stations + " of 3 stations out, rotten flesh in his house or pack " + flesh + "/8; tasks " + c.tasks.size() + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    /** Stage 2172 (the user 12-15, World 21 16:50: "3 smelt jobs for one furnace: his table down at 389, 69, -258", one in front of his door at 389, 69, -257, and it stood there as his base's for good: "a crafting table blocking his door"): his house stands (its own table in it), him two out of its door with blocks on his other three sides, a table to set down for a craft. It goes down out of the way to his door, and on his ledger as for now: his house has its own. */
    static boolean st2172(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(46900, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] != 10) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        c.projectOrigin = hb.centre(); c.playerGoal = "beat the ender dragon";
        var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell(), at = d.relative(f, 2);
        java.util.List<BlockPos> walls = new java.util.ArrayList<>(); for (BlockPos q : new BlockPos[] {at.relative(f), at.relative(side), at.relative(side.getOpposite())}) for (int y = 0; y < 2; y++) { level.setBlock(q.above(y), Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); walls.add(q.above(y)); } // (his only free cell a block off: the one between him and his door)
        c.getInventory().add(new ItemStack(Items.CRAFTING_TABLE));
        c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, f.getOpposite().toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
        BlockPos got;
        try { var m = com.claudemod.director.ClaudeLife.class.getDeclaredMethod("placeNextTo", ClaudeEntity.class, ServerLevel.class, net.minecraft.world.item.Item.class); m.setAccessible(true); got = (BlockPos) m.invoke(null, c, level, Items.CRAFTING_TABLE); }
        catch (ReflectiveOperationException ex) { throw new AssertionError("placeNextTo: " + ex); }
        check(got != null, "no spot in reach for his table at all");
        if (got != null) {
            boolean inWay = (got.getX() == d.getX() + f.getStepX() && got.getZ() == d.getZ() + f.getStepZ()) || (got.getX() == at.getX() && got.getZ() == at.getZ()) || (got.getX() == d.getX() - f.getStepX() && got.getZ() == d.getZ() - f.getStepZ());
            check(!inWay, "his table went down at " + got.toShortString() + ", in the way to his door at " + d.toShortString() + " (World 21's at his door)");
            var e = com.claudemod.entity.life.TempLedger.entry(c, got);
            check(e != null, "his table at " + got.toShortString() + " by his house (which has its own table) isn't on his ledger: it stays for good, as World 21's did");
            if (!inWay && e != null) pass(stage, t, "his table down at " + got.toShortString() + ", out of the way to his door at " + d.toShortString() + ", on his ledger as " + e.why + ": for now, his house has its own");
            level.setBlock(got, Blocks.AIR.defaultBlockState(), 2 | 16); c.myStations.remove(got); c.tempStations.remove(got); com.claudemod.entity.life.TempLedger.book(c).remove(got);
        }
        for (BlockPos q : walls) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        c.playerGoal = "";
        return true;
    }
    /** A design's chimney read: its top over the ridge, its foot one course under it (not the eave). Null: right; else what's wrong. */
    private static String s2173Chimney(com.google.gson.JsonObject spec) {
        var plan = com.claudemod.entity.life.BuildSpec.compile(spec); int ridge = Integer.MIN_VALUE;
        for (var cl : plan.cells()) if (cl.role().equals("roof")) ridge = Math.max(ridge, cl.at().getY());
        BlockPos top = null; for (var cl : plan.cells()) if (!cl.role().equals("roof") && (top == null || cl.at().getY() > top.getY())) top = cl.at();
        if (top == null || top.getY() <= ridge) return "nothing stands over the roof's ridge at y " + ridge + " (its highest other block at " + (top == null ? "-" : top.toShortString()) + ")";
        final BlockPos tp = top; int foot = tp.getY(); for (var cl : plan.cells()) if (cl.at().getX() == tp.getX() && cl.at().getZ() == tp.getZ() && !cl.role().equals("roof") && cl.state().equals(plan.cells().stream().filter(c0 -> c0.at().equals(tp)).findFirst().get().state())) foot = Math.min(foot, cl.at().getY());
        if (foot < ridge - 1) return "its foot at y " + foot + " is down the slope by the eave (the ridge at " + ridge + "): a stack at the roof's edge";
        return null;
    }
    /** Stage 2173 (the user 12-15, World 21: "a pillar of cobble that i initially though was a chimney but is probably just a cobble pillar coming out of his roof"; his house's chimney stood on the roof's eave course in a stair's place, 2 up, under the ridge): a house drawn with a chimney, both forms, has it up through the slope by the ridge and over the ridge; and a saved design with World 21's eave stub is drawn that way when his house loads. */
    static boolean st2173(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47000, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] != 10) return true;
        basePlatform(level, o, 20);
        var site = com.claudemod.entity.life.Designer.site(c, level, o, 9, 12); StringBuilder said = new StringBuilder(); String bad = null;
        for (String form : new String[] {"long", "wide"}) {
            var ask = new java.util.LinkedHashMap<String, String>(java.util.Map.of("chimney", "yes", "bed", "white_bed")); if (form.equals("wide")) ask.put("form", "wide");
            String why = s2173Chimney(com.claudemod.entity.life.Designer.house(site, ask)); said.append(form).append(": ").append(why == null ? "right" : why).append("; "); if (why != null && bad == null) bad = form + ": " + why;
        }
        var old = com.claudemod.entity.life.Designer.house(site, new java.util.LinkedHashMap<>(java.util.Map.of("chimney", "yes", "bed", "white_bed", "form", "wide")));
        for (var e0 : old.getAsJsonArray("ops")) { var op = e0.getAsJsonObject(); if (!"chimney".equals(op.get("op").getAsString())) continue; var a = op.getAsJsonArray("from"); int x = a.get(0).getAsInt(), y = a.get(1).getAsInt(), z = a.get(2).getAsInt(); // (World 21's: a base fill at the front eave, 2 up)
            var fr = new com.google.gson.JsonArray(); fr.add(x); fr.add(y); fr.add(z - 1); var to = new com.google.gson.JsonArray(); to.add(x); to.add(y + 2); to.add(z - 1); op.addProperty("op", "fill"); op.add("from", fr); op.add("to", to); }
        String oldWhy = s2173Chimney(old.deepCopy()); check(oldWhy != null, "setup: World 21's eave stub reads as a chimney: " + said);
        var loaded = com.claudemod.entity.life.HouseBlueprint.fromNbt(com.claudemod.entity.life.HouseBlueprint.designed(old, o, net.minecraft.core.Direction.NORTH).toNbt()); // (saved and loaded, as his house is)
        String newWhy = loaded.design == null ? "no design after loading" : s2173Chimney(loaded.design);
        check(bad == null, "a new house's chimney, " + bad);
        check(newWhy == null, "World 21's saved design (" + oldWhy + "), loaded: " + newWhy);
        if (bad == null && newWhy == null) pass(stage, t, "a chimney through the slope by the ridge and over it, the long house and the wide one; World 21's eave stub (" + oldWhy + ") drawn so when his house loads");
        return true;
    }
    /** Stage 2174 (World 21 05:00-20:00 12-14: his dirt pillar 385,69..72,-262 by his door "left standing" 15 h: his ledger held every block of his within 16 of a house that wasn't complete as its build's scaffold, build or no build on, and his house waited on its bed all day): his house up, its bed not in and none to hand, no build on, his dirt pillar 4 high 6 out of his door, him idle by it with no job. His ledger's own tidy takes it up. */
    static boolean st2174(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47100, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            level.setBlock(hb.bedHead(), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(hb.bedFoot(), Blocks.AIR.defaultBlockState(), 2 | 16); c.lastStep = null; c.lastSkillLine = null; c.playerGoal = "";
            check(!hb.complete(level), "setup: his house reads complete without its bed");
            s2171Litter.clear(); s2171Pillar(c, level, hb.doorCell().relative(hb.facing, 6), 4, hb.facing.getClockWise(), 0);
            c.getInventory().add(new ItemStack(Items.STONE_SHOVEL));
            return true;
        }
        if (t[0] < 20 || t[0] % 20 != 0 || c.house == null) return true;
        int up = s2171Standing(level, s2171Litter);
        if (up == 0) { pass(stage, t, "his dirt pillar by his house (which waits on its bed, no build on) taken up by his ledger's own tidy (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 120) { var e = com.claudemod.entity.life.TempLedger.entry(c, s2171Litter.get(0)); check(false, "2 min and " + up + " of his 4 pillar blocks by his house still stand (ledger: " + (e == null ? "off it" : e.why + (e.blocked.isEmpty() ? "" : ", " + e.blocked)) + "); tasks " + c.tasks.size() + " now " + c.currentTask + "; last: " + c.lastSkillLine); }
        return true;
    }
    private static BlockPos s2175Dug; private static boolean s2175Seen;
    /** Stage 2175 (World 21 18:08 12-14: "the made way to 385, 68, -258: Dig 389, 66, -259, Dig 389, 67, -259 ... Dig 389, 68, -259", his walks digging his front yard, and the holes left there; the user 12-15: what he digs there goes back as it was, his jobs don't dig there when they can dig elsewhere): (a) a mound of dirt 2 high across his yard between him and where he walks to, a way round it: the walk goes round, digging none of his yard. (b) A block of his yard's ground two out of his door, under his eaves, dug by him: on his list, and his upkeep fills it back. */
    // ---- stage 2234 (rehearsal s1-d779 12-17) ----
    private static final java.util.List<BlockPos> s2234Holes = new java.util.ArrayList<>();
    /** Stage 2234 (rehearsal s1-d779 12-17, 17:04-17:06: home by day with his things in a pile in the Nether, his house standing but short of its design (built 0), "his things at 110, 37, 73 in the_nether wait for him: his house after them, no house work meanwhile" every 90 s, no yard tidy all morning; at 17:06:37-41 the holes by his door still open, his walker leapt and bridged them and dug his table to cross to his chest, a cobblestone left in his yard failed the run): his house's shell up and its table gone, a pile of his in the Nether, 3 holes by its wall, him idle at home by day with dirt and food. His yard put right all the same. */
    static boolean st2234(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49100, 140, 41000); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            hb.built = false; BlockPos table = null; for (var e : hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.TABLE) table = e.getKey();
            check(table != null, "setup: no table in his house's design"); if (table == null) return true; level.setBlock(table, Blocks.AIR.defaultBlockState(), 2 | 16); // (short of its design, its shell up: World 21's chimney grown on load)
            check(hb.shellStands(level) && !hb.complete(level), "setup: his house's shell up and the house short of its design");
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS)))); // (his things in a pile in the Nether, frozen while he's here)
            int[] b = hb.box(); int gy = o.getY() - 1; s2234Holes.clear(); for (int z = o.getZ() - 2; z <= o.getZ() + 2; z += 2) { BlockPos q = new BlockPos(b[0] - 2, gy, z); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2234Holes.add(q); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 16)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear();
            c.teleportTo(level, b[0] - 4.5, o.getY(), o.getZ() + 4.5, 90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2234: {} short of its table at {}, a pile in the Nether, holes {}, him at {}", hb, table.toShortString(), s2234Holes, c.blockPosition().toShortString());
            return true;
        }
        if (t[0] < 20 || s2234Holes.isEmpty()) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        int open = 0; for (BlockPos q : s2234Holes) if (level.getBlockState(q).canBeReplaced()) open++;
        if (open == 0) { com.claudemod.entity.life.DeathLog.reset(c); c.playerGoal = ""; pass(stage, t, "his yard's 3 holes filled with his house's work waiting on his pile in the Nether (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 60) { com.claudemod.entity.life.DeathLog.reset(c); c.playerGoal = ""; check(false, "60 s home by day and " + open + " of 3 holes by his house open, his pile in the Nether frozen; tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine); }
        return true;
    }

    // ---- stages 2232, 2233 (rehearsal s1-2812 12-17) ----
    private static final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> s2232Yard = new java.util.HashMap<>(); private static net.minecraft.world.entity.monster.Skeleton s2232Skel;
    /** Stage 2232 (rehearsal s1-2812 12-17, 15:23:16: off a spider and a skeleton by his house at night, "escape: out of the shooters' sight at 397, 65, -251" in the pit 5 east of his house, then "two down and a lid" dug into its floor, held 136 s, left open): his house, a pit 3 deep 3 east of it with a step out on its far side, him on its floor unarmed with blocks on him, a skeleton on its north rim. His house is his cover from here too: out and in by his door, the pit as it was. */
    static boolean st2232(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48900, 140, 41000);
        if (t[0] % 20 != 0 || t[0] < 12) s215Tick(t, c, level, mock, o); // (its mob sweep spares his skeleton)
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            int[] b = hb.box(); int ex = b[2], gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = ex + 3; x <= ex + 7; x++) for (int z = z0 - 2; z <= z0 + 2; z++) for (int y = gy - 2; y <= gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); // (a pit 3 deep, 5 across, his yard's)
            level.setBlock(new BlockPos(ex + 7, gy - 2, z0), Blocks.DIRT.defaultBlockState(), 2 | 16); level.setBlock(new BlockPos(ex + 7, gy - 1, z0 + 1), Blocks.DIRT.defaultBlockState(), 2 | 16); level.setBlock(new BlockPos(ex + 7, gy - 2, z0 + 1), Blocks.DIRT.defaultBlockState(), 2 | 16); // (its way out: steps up its far side)
            BlockPos at = new BlockPos(ex + 5, gy - 2, z0), sk = new BlockPos(ex + 5, o.getY(), z0 - 6);
            s2232Yard.clear(); for (BlockPos q : BlockPos.betweenClosed(ex + 1, gy - 6, z0 - 5, ex + 10, gy + 4, z0 + 5)) if (!hb.touches(q)) s2232Yard.put(q.immutable(), level.getBlockState(q).getBlock());
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.setHealth(20);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear();
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2232Skel = net.minecraft.world.entity.EntityType.SKELETON.create(level); s2232Skel.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s2232Skel.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            s2232Skel.moveTo(sk.getX() + 0.5, sk.getY(), sk.getZ() + 0.5, 0f, 0f); level.addFreshEntity(s2232Skel); s2232Skel.setTarget(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2232: {}, a pit {}..{} 3 deep, him on its floor at {} unarmed, a skeleton at {}", hb, new BlockPos(ex + 3, gy - 2, z0 - 2).toShortString(), new BlockPos(ex + 7, gy, z0 + 2).toShortString(), at.toShortString(), sk.toShortString());
            return true;
        }
        if (t[0] < 12 || s2232Skel == null || t[0] % 5 != 0) return true;
        c.setHealth(Math.max(c.getHealth(), 12)); if (s2232Skel.isAlive()) s2232Skel.setTarget(c);
        for (var e : s2232Yard.entrySet()) if (level.getBlockState(e.getKey()).getBlock() != e.getValue()) { s2232Skel.discard(); check(false, "his yard's " + e.getValue().getName().getString() + " at " + e.getKey().toShortString() + " is " + level.getBlockState(e.getKey()).getBlock().getName().getString() + " now: cover made in his yard's pit with his house right there (him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + "); last: " + c.lastSkillLine); return true; }
        if (c.house != null && c.house.roleAt(c.blockPosition()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR) { s2232Skel.discard(); pass(stage, t, "out of his yard's pit and in his house at " + c.blockPosition().toShortString() + " from the skeleton, the pit as it was (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 25) { s2232Skel.discard(); check(false, "25 s and not in his house: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine); }
        return true;
    }

    private static final java.util.List<BlockPos> s2233Holes = new java.util.ArrayList<>(); private static final java.util.Set<BlockPos> s2233Filled = new java.util.HashSet<>(); private static int s2233Ex;
    /** Stage 2233 (rehearsal s1-2812 12-17, 15:33:30-15:34:57: off for #7 with 30 holes by his house, "16 of the 30 ... filled first", then his walk's first leg, planned through the holes, at 393, 68, -258: "Dirt in the leg's cell: breaking it and walking on", his fill dug out, more grass dug; a second round, the dirt fetched again (REPEAT_FETCH), spins, a walk 10 out and back, his route to #7 expanded 3 times in 34 s): his house, a trench along its east wall and on past it (20 cells), dirt and food on him, by day, his walk off queued with its first leg in the trench. All of it filled in one go before he's off, none of it dug back out by his walk. */
    static boolean st2233(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49000, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2233Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way on out past the platform)
            s2233Holes.clear(); s2233Filled.clear(); for (int z = b[1] - 3; z <= b[3] + 3; z++) { BlockPos q = new BlockPos(b[2] + 2, gy, z); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2233Holes.add(q); } // (a trench along his east wall and on past it, 20 cells: more than a round of 16)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.commandActive = false;
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 2, gy, z0), 0.9)); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5)); // (his route's first leg planned through the trench, as the run's to #7)
            ClaudeMod.LOGGER.info("[Claude test] stage 2233: {}, a trench of {} cells at x {}, him at {} with 64 dirt, off to {} by a leg at {}", hb, s2233Holes.size(), b[2] + 2, c.blockPosition().toShortString(), new BlockPos(b[2] + 34, o.getY(), z0).toShortString(), new BlockPos(b[2] + 2, gy, z0).toShortString());
            return true;
        }
        if (t[0] < 12 || s2233Holes.isEmpty()) return true;
        int open = 0; for (BlockPos q : s2233Holes) { boolean solid = !level.getBlockState(q).canBeReplaced(); if (solid) s2233Filled.add(q); else { open++; if (s2233Filled.contains(q)) { check(false, "his fill at " + q.toShortString() + " dug back out (him at " + c.blockPosition().toShortString() + ", doing " + c.currentTask + ", tasks " + c.tasks + "); last: " + c.lastSkillLine); return true; } } }
        if (t[0] % 5 != 0) return true;
        if (c.getBlockX() >= s2233Ex + 20) { check(open == 0, open + " of the trench's " + s2233Holes.size() + " cells open and him off, " + (c.getBlockX() - s2233Ex) + " out"); pass(stage, t, "the trench by his house filled in one go (" + s2233Holes.size() + " cells), none dug back out, him off at " + c.blockPosition().toShortString() + " (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 90) check(false, "90 s and not off: him at " + c.blockPosition().toShortString() + ", " + open + " of " + s2233Holes.size() + " open, tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stages 2255, 2256 (rehearsal s1-fdc4 12-18, Day to Day's pricing of his yard) ----
    private static final java.util.List<BlockPos> s2255Far = new java.util.ArrayList<>(), s2255Door = new java.util.ArrayList<>(); private static int s2255Ex, s2255T0;
    /** Stage 2255 (rehearsal s1-fdc4 on fdc46b48 12-18 and Day to Day 12-18: his door's way stays usable throughout, his old craters wait for home on a timed run): 2254's house, 60 old crater cells 5-9 off it and a step of his plan waiting, the dragon run, and a hole 2 deep in front of his door. The hole in his door's way filled, dirt at its face, before he's off; the craters left for home; off within 60 s. */
    static boolean st2255(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50500, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2255Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); }
            var cr = com.claudemod.director.BaseYard.craters(c); cr.clear(); s2255Far.clear(); s2255Door.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int x = b[0] - 9; x <= b[0] - 5; x++) for (int z = z0 - 5; z <= z0 + 0; z++) for (int dy = 0; dy >= -1; dy--) { BlockPos q = new BlockPos(x, gy + dy, z); cr.put(q.immutable(), dy == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2255Far.add(q.immutable()); }
            BlockPos front = hb.doorCell().relative(hb.facing).atY(gy); for (int dy = 0; dy >= -1; dy--) { BlockPos q = front.below(-dy); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2255Door.add(q.immutable()); } // (a hole 2 deep in front of his door, World 21's pit cell)
            BlockPos chest = null; for (BlockPos q : hb.chestCells()) if (level.getBlockState(q).is(Blocks.CHEST)) { chest = q; break; }
            if (chest != null && level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.clearContent(); box.setItem(0, new ItemStack(Items.DIRT, 64)); com.claudemod.entity.life.ChestLedger.look(c, level, chest); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 4)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("obtain", "cooked_salmon", 4)); // (his run's food, waiting behind his walk)
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5)); s2255T0 = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2255: {}, a hole 2 deep in front of his door at {}, 60 old crater cells off his west side, the dragon run, a step waiting", hb, front.toShortString());
            return true;
        }
        if (t[0] < 12 || s2255Far.isEmpty() || t[0] % 5 != 0) return true;
        int far = 0; for (BlockPos q : s2255Far) if (!level.getBlockState(q).canBeReplaced()) far++;
        if (c.getBlockX() >= s2255Ex + 20) { c.skillQueue.clear();
            for (BlockPos q : s2255Door) if (level.getBlockState(q).canBeReplaced()) { check(false, "off with the hole in his door's way open at " + q.toShortString() + " (" + far + " of the 60 crater cells filled)"); return true; }
            var face = level.getBlockState(s2255Door.get(0)); if (!face.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, face.getBlock().getName().getString() + " at the face in front of his door"); return true; }
            if (far > 0) { check(false, "off with " + far + " of his yard's 60 old crater cells filled first, his run's food step put off for them (the craters wait for home on a timed run with a step waiting; his door's way goes now)"); return true; }
            pass(stage, t, "his door's way filled, dirt at its face, " + far + " of his yard's 60 old crater cells filled, off in " + (t[0] - s2255T0) / 20 + " s"); return true; }
        if (t[0] - s2255T0 > 20 * 60) { c.skillQueue.clear(); check(false, "60 s and not off: " + far + " of the 60 crater cells filled so far, the hole in his door's way " + (level.getBlockState(s2255Door.get(0)).canBeReplaced() ? "open" : "filled") + "; tasks " + c.tasks.size() + ", now " + c.currentTask); }
        return true;
    }
    private static final java.util.List<BlockPos> s2256Cells = new java.util.ArrayList<>(); private static int s2256T0;
    /** Stage 2256 (Day to Day 12-18: "make sure 'when he's back' really happens"; in the rehearsals 12-16..12-18 his yard's tidy never once ran, its one look every 30 s finding his queue full): his house, 20 old crater cells 5-8 off it on his list, no pile of his anywhere, him home by day with dirt and a step of his plan waiting that keeps him home (sticks to craft). His yard's turn comes at the step's start: the craters filled. */
    static boolean st2256(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50600, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            var cr = com.claudemod.director.BaseYard.craters(c); cr.clear(); s2256Cells.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int x = b[0] - 8; x <= b[0] - 5; x++) for (int z = z0 - 2; z <= z0 + 2; z++) { BlockPos q = new BlockPos(x, gy, z); cr.put(q.immutable(), Blocks.GRASS_BLOCK.defaultBlockState()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2256Cells.add(q.immutable()); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear(); level.setDayTime(1000);
            c.teleportTo(level, b[2] + 2.5, o.getY(), z0 + 0.5, 90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 4)); c.tasks.clear(); c.currentTask = null; c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("craft", "stick", 4)); s2256T0 = t[0]; // (a step that keeps him home: his yard's craters 5-8 out are no look of his on leaving)
            return true;
        }
        if (t[0] < 12 || s2256Cells.isEmpty() || t[0] % 5 != 0) return true;
        int open = 0; for (BlockPos q : s2256Cells) if (level.getBlockState(q).canBeReplaced()) open++;
        if (open == 0) { c.skillQueue.clear(); pass(stage, t, "home, his piles settled: his yard's craters filled before his step (" + (t[0] - s2256T0) / 20 + " s)"); return true; }
        if (t[0] - s2256T0 > 20 * 45) { c.skillQueue.clear(); check(false, "45 s home with no pile of his and his yard's tidy never had its turn: " + open + " of the 20 crater cells open, his step " + c.lastStep + ", tasks " + c.tasks.size() + ", now " + c.currentTask); }
        return true;
    }

    // ---- stages 2253, 2254 (rehearsal s1-fdc4 12-18) ----
    private static BlockPos s2253Top; private static int s2253Ex, s2253Off;
    /** Stage 2253 (rehearsal s1-fdc4 on fdc46b48 12-18, 11:58:57-12:04:47: his yard's fill put a cell with no face to set it against; doPlace's column up from the floor put the cells under it, queued by doPlace, and his ledger booked them "scaffold" and "bridge"; on his way out it took them back up through the fill's face, the fill put the face back, round and round at 395, 68, -249, 396, 68, -250 and 378, 67, -252): stage 2239's hole through his yard's crust over a hollow, its floor's snow. Its column filled from the floor is his yard's ground: none of it on his ledger, none of it dug back out after he's off. */
    static boolean st2253(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50300, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2253Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); }
            for (int x = b[0] - 6; x <= b[0]; x++) for (int z = z0 - 4; z <= z0 + 4; z++) for (int y = gy - 2; y <= gy; y++) { BlockPos q = new BlockPos(x, y, z); if (hb.touches(q)) continue; boolean room = x >= b[0] - 4 && x <= b[0] - 1 && Math.abs(z - z0) <= 2 && y < gy; level.setBlock(q, room ? Blocks.AIR.defaultBlockState() : y == gy ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2 | 16); }
            s2253Top = new BlockPos(b[0] - 2, gy, z0); level.setBlock(s2253Top, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(s2253Top.below(2), Blocks.SNOW.defaultBlockState(), 2 | 16);
            com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.director.BaseYard.craters(c).clear();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5)); s2253Off = -1;
            return true;
        }
        if (t[0] < 12 || s2253Top == null || t[0] % 5 != 0) return true;
        if (c.getBlockX() >= s2253Ex + 20 && s2253Off < 0) s2253Off = t[0];
        if ((s2253Off < 0 || t[0] - s2253Off < 20 * 5) && t[0] < 20 * 120) return true; // (5 s on his way: his ledger's take-up on leaving has had its go)
        for (int k = 0; k <= 2; k++) { BlockPos q = s2253Top.below(k); var st0 = level.getBlockState(q);
            if (com.claudemod.entity.life.TempLedger.has(c, q)) { check(false, "his yard's fill under its face at " + q.toShortString() + " on his ledger (" + com.claudemod.entity.life.TempLedger.entry(c, q).why + ")"); return true; }
            if (st0.canBeReplaced()) { check(false, "the hole's cell at " + q.toShortString() + " open after he's off (" + (s2253Off < 0 ? "not off in 120 s" : "off") + ", him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + ")"); return true; } }
        pass(stage, t, "the hole through his yard's crust filled from its floor, none of it on his ledger or dug back out (" + t[0] + " ticks)"); return true;
    }
    private static final java.util.List<BlockPos> s2254Far = new java.util.ArrayList<>(); private static int s2254Ex, s2254T0;
    /** Stage 2254 (rehearsal s1-fdc4 on fdc46b48 12-18, 11:56:56-12:06: "fill them now ~248 s (137 hole cell(s) by his house ...)", his old craters out in his yard with the holes by his door, 10 min of fill in rounds of 48 at ~1.75 s a cell, "step: -" throughout, his run's food never fished): his house, 60 open crater cells 5-9 off it on his list, dirt in his chest, the dragon run, a step of his plan waiting, his walk off. Priced at the fill's real rate and the step it puts off: off within 90 s, the craters out in his yard left for a calm moment home. */
    static boolean st2254(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50400, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2254Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); }
            var cr = com.claudemod.director.BaseYard.craters(c); cr.clear(); s2254Far.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int x = b[0] - 9; x <= b[0] - 5; x++) for (int z = z0 - 5; z <= z0 + 0; z++) for (int dy = 0; dy >= -1; dy--) { BlockPos q = new BlockPos(x, gy + dy, z); cr.put(q.immutable(), dy == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2254Far.add(q.immutable()); } // (his old craters out in his yard: 60 cells on his list)
            BlockPos chest = null; for (BlockPos q : hb.chestCells()) if (level.getBlockState(q).is(Blocks.CHEST)) { chest = q; break; }
            if (chest != null && level.getBlockEntity(chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.clearContent(); box.setItem(0, new ItemStack(Items.DIRT, 64)); com.claudemod.entity.life.ChestLedger.look(c, level, chest); }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("obtain", "cooked_salmon", 4)); // (his run's food, waiting behind his walk)
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5)); s2254T0 = t[0];
            return true;
        }
        if (t[0] < 12 || s2254Far.isEmpty() || t[0] % 5 != 0) return true;
        int filled = 0; for (BlockPos q : s2254Far) if (!level.getBlockState(q).canBeReplaced()) filled++;
        if (c.getBlockX() >= s2254Ex + 20) { c.skillQueue.clear(); pass(stage, t, "off in " + (t[0] - s2254T0) / 20 + " s, " + filled + " of his yard's 60 crater cells filled first"); return true; }
        if (t[0] - s2254T0 > 20 * 90) { c.skillQueue.clear(); check(false, "90 s and not off: " + filled + " of his yard's 60 crater cells filled so far, his run's food step waiting; tasks " + c.tasks.size() + ", now " + c.currentTask); }
        return true;
    }

    // ---- stages 2251, 2252 (rehearsal s1-ffd4 12-18) ----
    private static final java.util.List<BlockPos> s2251Cells = new java.util.ArrayList<>(); private static int s2251Ex;
    /** Stage 2251 (rehearsal s1-ffd4 on ffd42054 12-18, 10:48:07-10:52:19: "a creeper blew a crater at 398, 70, -258, 5 off his house: 47 block(s) to fill"; four looks on his way out filled the holes 3 out of his house, none the crater, and he set off for #7 with ~30 cells of it open; his yard's tidy never had its calm moment, his pile in the Nether waiting): his house, a creeper's crater 4 by 4 and 2 deep 4 to 7 off its side on his list (as s1-ffd4's, 68-70 by his floor at 69), dirt on him, his walk off. The ground round his house solid (the user): the crater filled before he's off, dirt at its face. */
    static boolean st2251(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50100, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2251Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way on out past the platform)
            var cr = com.claudemod.director.BaseYard.craters(c); cr.clear(); s2251Cells.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int x = b[2] - 4; x <= b[2] - 1; x++) for (int z = b[3] + 4; z <= b[3] + 7; z++) for (int dy = 0; dy >= -1; dy--) { BlockPos q = new BlockPos(x, gy + dy, z); var was = dy == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(); cr.put(q.immutable(), was); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2251Cells.add(q.immutable()); } // (the blast's cells, as onExplode lists them)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5));
            ClaudeMod.LOGGER.info("[Claude test] stage 2251: {}, a crater of {} cells on his list at x {}..{}, z {}..{}, him at {} with 64 dirt, off to {}", hb, s2251Cells.size(), b[2] - 4, b[2] - 1, b[3] + 4, b[3] + 7, c.blockPosition().toShortString(), new BlockPos(b[2] + 34, o.getY(), z0).toShortString());
            return true;
        }
        if (t[0] < 12 || s2251Cells.isEmpty() || t[0] % 5 != 0) return true;
        if (c.getBlockX() < s2251Ex + 20 && t[0] < 20 * 120) return true;
        java.util.List<BlockPos> open = new java.util.ArrayList<>(); for (BlockPos q : s2251Cells) if (level.getBlockState(q).canBeReplaced()) open.add(q);
        check(open.isEmpty(), "off with " + open.size() + " of the crater's " + s2251Cells.size() + " cells by his house open (" + open.subList(0, Math.min(6, open.size())) + "), him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + "; last: " + c.lastSkillLine);
        for (BlockPos q : s2251Cells) { var st0 = level.getBlockState(q); if (q.getY() == o.getY() - 1 && !st0.canBeReplaced() && !st0.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, st0.getBlock().getName().getString() + " at the crater's face at " + q.toShortString()); return true; } }
        pass(stage, t, "the crater by his house filled before he set off, dirt at its face (" + t[0] + " ticks)"); return true;
    }
    private static BlockPos s2252F, s2252Door; private static int s2252Hit, s2252T0;
    /** Stage 2252 (rehearsal s1-ffd4 on ffd42054 12-18, 10:47:34: back in at his door from the furnace out by his house for the one inside, 2.2 off: reachFor's straight push to the cell inside his door, the open door's panel on that line off his body's edge; "dragging along spruce_door at 389, 69, -257 for 1 s", DRAG): his house, its door open, him outside it on the panel's side of the doorway, his furnace inside done; its take. In by the walker, no push along the door. */
    static boolean st2252(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50200, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            var f = hb.facing; s2252Door = hb.doorCell(); s2252F = null; double fd = 1e9;
            for (var e : hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.FURNACE && level.getBlockEntity(e.getKey()) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity && e.getKey().distSqr(s2252Door) < fd) { fd = e.getKey().distSqr(s2252Door); s2252F = e.getKey().immutable(); }
            check(s2252F != null, "setup: no furnace in his house"); if (s2252F == null) return true;
            if (level.getBlockEntity(s2252F) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity fu) { fu.clearContent(); fu.setItem(2, new ItemStack(Items.IRON_INGOT, 3)); }
            for (BlockPos q : new BlockPos[] {s2252Door, s2252Door.above()}) { var ds = level.getBlockState(q); if (ds.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) level.setBlock(q, ds.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true).setValue(net.minecraft.world.level.block.DoorBlock.FACING, f.getOpposite()).setValue(net.minecraft.world.level.block.DoorBlock.HINGE, net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT), 2 | 16); } // (World 21's: spruce_door[facing=south,hinge=right,open=true] in his north-facing house, its panel on his furnace's side)
            var panel = level.getBlockState(s2252Door).getCollisionShape(level, s2252Door).bounds(); var side = f.getClockWise(); double mid = side.getAxis() == net.minecraft.core.Direction.Axis.X ? (panel.minX + panel.maxX) / 2 : (panel.minZ + panel.maxZ) / 2; int sign = (mid < 0.5 ? -1 : 1) * (side.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE ? 1 : -1); // (the open door's panel: which side of the doorway)
            BlockPos front = s2252Door.relative(f); double off = 0.26 * sign;
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.teleportTo(level, front.getX() + 0.5 + side.getStepX() * off, front.getY(), front.getZ() + 0.5 + side.getStepZ() * off, f.getOpposite().toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.FurnaceTake(s2252F)); s2252Hit = 0; s2252T0 = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2252: his door {} open (its panel {}), him outside it at {} {}, his furnace at {} done", s2252Door.toShortString(), panel, c.getX(), c.getZ(), s2252F.toShortString());
            return true;
        }
        if (t[0] < 12 || s2252F == null) return true;
        if (c.horizontalCollision && c.blockPosition().distSqr(s2252Door) <= 2) s2252Hit++;
        boolean got = c.getInventory().countItem(Items.IRON_INGOT) >= 3;
        if (!got && t[0] - s2252T0 < 20 * 8) return true;
        check(got, "8 s and his furnace's iron not taken (him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + ")");
        check(s2252Hit < 10, "pushed along his door for " + s2252Hit + " ticks on his way in to his furnace");
        pass(stage, t, "in at his door to his furnace, its iron taken, " + s2252Hit + " tick(s) against his door (" + (t[0] - s2252T0) + " ticks)"); return true;
    }

    // ---- stage 2250 (rehearsal s1-d195 12-18: the hole by his mine's door) ----
    private static BlockPos s2250Rim; private static final java.util.List<BlockPos> s2250Cells = new java.util.ArrayList<>(), s2250Faces = new java.util.ArrayList<>(); private static int s2250Step, s2250At, s2250Gy;
    /** Stage 2250 (rehearsal s1-d195 on d195d619 12-18, 09:53:16-09:55:08: a hole 2 by 2 and 4 deep by his mine's door, snow on its floor; he fell into it; PitGuard capped its mouth with cobble, "his build (it stays)", its first block over his own head before his tower up, dug back out to climb; then cleanup read three of its caps "a cap the rule wouldn't make", litter; cobbled deepslate in the snow on its floor): that hole by his mine's door in grass, him falling into it with 11 dirt, 21 cobblestone and 25 cobbled deepslate on him. By his mine's door is his base's ground: the hole filled as his yard fills one, dirt at its face, none of it on his ledger or a cap of his for cleanup to judge, him out of it. */
    static boolean st2250(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.lnReset(c); c.nextPlanTick = c.tickCount + 12000; c.commandActive = false; c.prefs.put("stay_close", "no"); com.claudemod.entity.life.PitGuard.reset(c); com.claudemod.entity.life.TempLedger.reset(c); level.setDayTime(1000); }
        if (t[0] == 10) {
            var b = ClaudeBodyTest.lnMine(h, level, c); BlockPos door = com.claudemod.entity.life.PitGuard.door(c); int gy = door.getY() - 1; s2250Gy = gy; s2250Rim = null; s2250Cells.clear(); s2250Faces.clear();
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { if (s2250Rim != null) break; var side = d.getClockWise();
                java.util.List<BlockPos> top = new java.util.ArrayList<>(); for (int a = 2; a <= 3; a++) for (int k = 0; k <= 1; k++) top.add(new BlockPos(door.getX(), gy, door.getZ()).relative(d, a).relative(side, k));
                boolean free = true; for (BlockPos q : top) for (int dy = -5; dy <= 3; dy++) if (b.touches(q.above(dy)) || com.claudemod.director.ClaudeLife.isMineCell(c, q.above(dy))) free = false;
                BlockPos rim = new BlockPos(door.getX(), gy + 1, door.getZ()).relative(d, 1); if (b.touches(rim) || b.touches(rim.below())) free = false;
                if (!free) continue; s2250Rim = rim.immutable();
                for (BlockPos q0 : BlockPos.betweenClosed(new BlockPos(door.getX(), gy, door.getZ()).relative(d, 1).relative(side, -2), new BlockPos(door.getX(), gy, door.getZ()).relative(d, 5).relative(side, 3))) for (int dy = -2; dy <= 3; dy++) { BlockPos x = q0.above(dy); if (b.touches(x) || com.claudemod.director.ClaudeLife.isMineCell(c, x)) continue; level.setBlock(x, dy > 0 ? Blocks.AIR.defaultBlockState() : dy == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2); } // (his door's apron: grass at his door's ground level, as World 21's by his mine)
                for (BlockPos q : top) { s2250Faces.add(q.immutable()); for (int dy = 0; dy >= -3; dy--) { BlockPos x = q.above(dy); level.setBlock(x, dy == -3 ? Blocks.SNOW.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2); s2250Cells.add(x.immutable()); } level.setBlock(q.below(4), Blocks.STONE.defaultBlockState(), 2); } }
            check(s2250Rim != null, "setup: no 2 by 2 of ground by his door off his mine"); if (s2250Rim == null) return true;
            check(level.getBlockState(s2250Rim.below()).is(Blocks.GRASS_BLOCK), "setup: his door's ground at " + s2250Rim.below().toShortString() + " is " + level.getBlockState(s2250Rim.below()).getBlock().getName().getString() + ", not grass");
            var inv = c.getInventory(); inv.clearContent(); inv.add(new ItemStack(Items.IRON_PICKAXE)); inv.add(new ItemStack(Items.DIRT, 11)); inv.add(new ItemStack(Items.COBBLESTONE, 21)); inv.add(new ItemStack(Items.COBBLED_DEEPSLATE, 25)); inv.add(new ItemStack(Items.TORCH, 14)); inv.add(new ItemStack(Items.COOKED_BEEF, 8));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.attempts.clear(); ClaudeBodyTest.lnStand(c, mock, s2250Rim, door); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            s2250Step = 0; s2250At = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2250: his mine's door {}, a hole 2 by 2 and 4 deep in grass at {}, him on its rim at {}", door.toShortString(), s2250Faces, s2250Rim.toShortString());
            return true;
        }
        if (t[0] < 12 || s2250Rim == null) return true;
        if (s2250Step == 0) { if (t[0] - s2250At < 10) return true; BlockPos a = s2250Faces.get(0); c.teleportTo(a.getX() + 0.5, a.getY() + 1, a.getZ() + 0.5); s2250Step = 1; s2250At = t[0]; return true; } // (a step off his rim into it: he falls 4)
        if (t[0] % 5 != 0) return true;
        java.util.List<BlockPos> open = new java.util.ArrayList<>(); for (BlockPos q : s2250Cells) if (level.getBlockState(q).canBeReplaced()) open.add(q);
        boolean idle = c.tasks.isEmpty() && c.currentTask == null;
        if (!(open.isEmpty() && idle) && t[0] - s2250At < 20 * 60) return true;
        check(open.isEmpty(), "the hole by his mine's door left open at " + open + " (him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "); last: " + c.lastSkillLine);
        for (BlockPos q : s2250Faces) { var st0 = level.getBlockState(q); if (!st0.canBeReplaced() && !st0.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, st0.getBlock().getName().getString() + " at the face of the hole by his mine's door at " + q.toShortString() + (com.claudemod.entity.life.PitGuard.isCap(c, q) ? " (a cap of his)" : "")); return true; } }
        com.claudemod.entity.life.PitGuard.cleanup(c, level);
        for (BlockPos q : s2250Cells) { if (com.claudemod.entity.life.TempLedger.has(c, q)) { check(false, "the hole's cell at " + q.toShortString() + " on his ledger for taking up (" + com.claudemod.entity.life.TempLedger.entry(c, q).why + ")"); return true; } if (com.claudemod.entity.life.PitGuard.isCap(c, q)) { check(false, "the hole's cell at " + q.toShortString() + " a cap of his, PitGuard's to judge"); return true; } }
        check(c.getBlockY() > s2250Gy, "down in the hole still at " + c.blockPosition().toShortString());
        pass(stage, t, "the hole by his mine's door filled as his yard fills one: dirt at its face, nothing on his ledger or capped (" + t[0] + " ticks)"); return true;
    }

    // ---- stage 2249 (D2D 12-18: his way down to his portal lit as he walks it) ----
    private static BlockPos s2249End; private static final java.util.List<BlockPos> s2249Cells = new java.util.ArrayList<>(); private static int s2249T0; private static boolean s2249Kit, s2249Both;
    /* Stage 2338 (D2D 12-19: the dark beside his way spread evenly round him put no torch down beside it, none of its spots nearer the dark's middle than he is): stage 2249 with a room either side of the tunnel, face to face. Both lit as he passes. */
    /* Stage 2336 (rehearsal s1-e84d 12-19: route.light priced ~28 torches with 6 to spare, and lit what it could): stage 2249 with 10 torches, 4 coal and 4 sticks on him. He makes the rest from the coal as he goes: the same tunnel and room lit end to end. */
    /** Stage 2249 (D2D 12-18; rehearsals s1-fc34, s1-9b6d, s1-1ede, s1-595a: crowds fought in the dark cave on his way down to #7, 519-580, -24..13, -213..-253, every run, 10+ HP more than once): a dark tunnel 40 long, 3 wide and 3 high, 12 under the ground, a room 9 by 9 off its side half way, his lit portal at its end; his walk to it on (enter_portal's clock), his last walk of it 8 HP lost, 32 torches on him. He lights it as he goes, no trip for it: no ground at block light 0 left along it or in the room beside it. */
    static boolean st2249(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50000, 140, 42000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            int fy = o.getY() - 12;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -20, -16), o.offset(48, -1, 16))) level.setBlock(q, q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -16), o.offset(48, 6, 16))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            s2249Cells.clear();
            for (int x = 0; x <= 40; x++) for (int dz = s2249Both ? -10 : -1; dz <= 10; dz++) { if ((dz >= 2 || dz <= -2) && (x < 16 || x > 24)) continue; for (int y = 0; y <= 2; y++) { BlockPos q = new BlockPos(o.getX() + x, fy + y, o.getZ() + dz); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (y == 0) s2249Cells.add(q.immutable()); } } // (the tunnel, and the room off its side)
            int px = o.getX() + 41; for (int dz = -1; dz <= 2; dz++) for (int y = -1; y <= 3; y++) { BlockPos q = new BlockPos(px, fy + y, o.getZ() + dz); boolean in = dz >= 0 && dz <= 1 && y >= 0 && y <= 2; level.setBlock(q, in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.Z) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            com.claudemod.entity.life.PortalMap.net(c).portals.clear();
            var p = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, new BlockPos(px, fy, o.getZ()), "him", "lit");
            p.trips.clear(); p.trips.add(new double[] {90, 8, 0, o.getX(), fy, o.getZ()}); // (his last walk of it: 8 HP lost in its dark)
            c.house = null; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.TORCH, s2249Kit ? 10 : 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.SHIELD)); /* (his shield, as on every rehearsal walk down to #7: a dark way's hits are read with it, 12-19) */ if (s2249Kit) { c.getInventory().add(new ItemStack(Items.COAL, 4)); c.getInventory().add(new ItemStack(Items.STICK, 4)); }
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); c.attempts.clear();
            c.teleportTo(level, o.getX() + 0.5, fy, o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            try { var cw = com.claudemod.entity.life.PortalMap.class.getDeclaredMethod("clockWalk", ClaudeEntity.class, com.claudemod.entity.life.PortalMap.Portal.class); cw.setAccessible(true); cw.invoke(null, c, p); } catch (ReflectiveOperationException e) { throw new AssertionError("PortalMap.clockWalk: " + e); } // (his walk to it set off, as enter_portal sets it)
            int[][] trail = new int[41][]; for (int x = 0; x <= 40; x++) trail[x] = new int[] {-4000 + x * 10, o.getX() + x, fy, o.getZ()}; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.Route.trailForTest(c, trail); // (his own way down it, walked before)
            s2249End = new BlockPos(o.getX() + 38, fy, o.getZ()); c.tasks.add(new Task.GoTo(s2249End, 1.0)); s2249T0 = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2249: a dark tunnel from {} to his portal #{} at {}, a room off it at x+16..24, z+2..10; {} cells of ground in them; him with 32 torches, his walk to it on", c.blockPosition().toShortString(), p.id, p.at.toShortString(), s2249Cells.size());
            return true;
        }
        if (t[0] < 12 || s2249End == null || t[0] % 5 != 0) return true;
        if (c.blockPosition().distSqr(s2249End) <= 4 && c.tasks.isEmpty() && !(c.currentTask instanceof Task.Place)) {
            java.util.List<BlockPos> dark = new java.util.ArrayList<>(); for (BlockPos q : s2249Cells) if (level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, q) == 0) dark.add(q);
            int put = 32 - c.getInventory().countItem(Items.TORCH); double s = (t[0] - s2249T0) / 20.0;
            check(dark.isEmpty(), dark.size() + " of the " + s2249Cells.size() + " cells of ground along his way to his portal and in the room beside it left at block light 0 (" + dark.subList(0, Math.min(6, dark.size())) + "), " + put + " torch(es) put down, " + s + " s" + (s2249Kit ? ", " + c.getInventory().countItem(Items.TORCH) + " torch(es) and " + c.getInventory().countItem(Items.COAL) + " coal left on him" : ""));
            check(s <= 30, "his walk down the tunnel with its torches took " + s + " s (" + put + " torches)");
            pass(stage, t, "his way to his portal lit as he walked it: " + put + " torch(es), no ground at block light 0 along it or in the room beside it, " + s + " s"); return true;
        }
        if (t[0] > 20 * 60) check(false, "60 s and not at the end of the tunnel: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stages 2247, 2248 (rehearsal s1-2a37 12-18: World 21's house as it stands) ----
    private static final String S2247_DESIGN = "{\"name\":\"house\",\"palette\":[{\"role\":\"wall\",\"block\":\"spruce_planks\"},{\"role\":\"frame\",\"block\":\"spruce_log\"},{\"role\":\"base\",\"block\":\"cobblestone\"},{\"role\":\"floor\",\"block\":\"spruce_planks\"},{\"role\":\"roof\",\"block\":\"spruce_stairs\"},{\"role\":\"roof_block\",\"block\":\"spruce_planks\"},{\"role\":\"window\",\"block\":\"spruce_fence\"},{\"role\":\"door\",\"block\":\"spruce_door\"},{\"role\":\"fence\",\"block\":\"spruce_fence\"},{\"role\":\"stairs\",\"block\":\"spruce_stairs\"},{\"role\":\"wood\",\"block\":\"spruce\"},{\"role\":\"bed\",\"block\":\"white_bed\"}],\"ops\":[{\"op\":\"fill\",\"from\":[0,-1,0],\"to\":[12,-1,6],\"block\":\"floor\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"walls\",\"from\":[0,0,0],\"to\":[12,0,6],\"block\":\"base\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"walls\",\"from\":[0,1,0],\"to\":[12,2,6],\"block\":\"wall\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"frame\",\"from\":[0,0,0],\"to\":[12,2,6],\"block\":\"frame\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"fill\",\"from\":[6,0,1],\"to\":[6,2,5],\"block\":\"wall\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"frame\",\"from\":[6,0,0],\"to\":[6,2,6],\"block\":\"frame\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"clear\",\"from\":[6,0,3],\"to\":[6,1,3],\"block\":\"\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"door\",\"from\":[3,0,0],\"to\":[3,0,0],\"block\":\"door\",\"type\":\"\",\"facing\":\"front\"},{\"op\":\"window\",\"from\":[0,1,3],\"to\":[0,1,3],\"block\":\"window\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"window\",\"from\":[12,1,3],\"to\":[12,1,3],\"block\":\"window\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"window\",\"from\":[9,1,0],\"to\":[9,1,0],\"block\":\"window\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"window\",\"from\":[3,1,6],\"to\":[3,1,6],\"block\":\"window\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"roof\",\"from\":[0,3,0],\"to\":[12,3,6],\"block\":\"roof\",\"type\":\"gable\",\"facing\":\"\"},{\"op\":\"fill\",\"from\":[5,3,0],\"to\":[5,5,0],\"block\":\"base\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"chest\",\"from\":[1,0,1],\"to\":[1,0,2],\"block\":\"\",\"type\":\"gear\",\"facing\":\"right\"},{\"op\":\"bed\",\"from\":[1,0,4],\"to\":[1,0,4],\"block\":\"\",\"type\":\"\",\"facing\":\"back\"},{\"op\":\"furnace\",\"from\":[5,0,1],\"to\":[5,0,1],\"block\":\"\",\"type\":\"\",\"facing\":\"left\"},{\"op\":\"table\",\"from\":[5,0,5],\"to\":[5,0,5],\"block\":\"\",\"type\":\"\",\"facing\":\"\"},{\"op\":\"set\",\"from\":[2,2,1],\"to\":[2,2,1],\"block\":\"wall_torch[facing=south]\",\"type\":\"light\",\"facing\":\"\"},{\"op\":\"chest\",\"from\":[7,0,5],\"to\":[8,0,5],\"block\":\"\",\"type\":\"valuables\",\"facing\":\"front\"},{\"op\":\"chest\",\"from\":[9,0,5],\"to\":[10,0,5],\"block\":\"\",\"type\":\"blocks\",\"facing\":\"front\"},{\"op\":\"chest\",\"from\":[11,0,1],\"to\":[11,0,2],\"block\":\"\",\"type\":\"food\",\"facing\":\"left\"},{\"op\":\"chest\",\"from\":[11,0,3],\"to\":[11,0,4],\"block\":\"\",\"type\":\"misc\",\"facing\":\"left\"},{\"op\":\"set\",\"from\":[9,2,1],\"to\":[9,2,1],\"block\":\"wall_torch[facing=south]\",\"type\":\"light\",\"facing\":\"\"}]}"; // (his house on file in World 21's save: corner 379, 69, -258 facing north, spruce, storeRoom, built 0)
    private static final String[] S2247_PAL = {"air", "sand", "dirt", "grass_block[snowy=true]", "snow[layers=1]", "cobblestone", "grass_block[snowy=false]", "spruce_planks", "furnace[facing=east,lit=false]", "crafting_table", "spruce_log[axis=y]", "spruce_door[facing=south,half=lower,hinge=right,open=false,powered=false]", "chest[facing=east,type=left,waterlogged=false]", "chest[facing=west,type=right,waterlogged=false]", "chest[facing=east,type=right,waterlogged=false]", "chest[facing=west,type=left,waterlogged=false]", "chest[facing=north,type=left,waterlogged=false]", "chest[facing=north,type=right,waterlogged=false]", "chest[facing=east,type=single,waterlogged=false]", "poppy", "spruce_fence[east=true,north=false,south=false,waterlogged=false,west=true]", "spruce_door[facing=south,half=upper,hinge=right,open=false,powered=false]", "spruce_fence[east=false,north=true,south=true,waterlogged=false,west=false]", "fern", "spruce_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]", "wall_torch[facing=south]", "spruce_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]"};
    private static final String S2247_ROWS = "1111222222222222220|1111222230234222222|1111222222220000222|1111222222225022222|1111111222222222222|1111111122222222222|1111111122222222222|0001111222222222222|0001112222222222226|0001112202222222634|0001112002222222644|4411111442222222044|1111111112222222000|1111222222232222222|1111222242340222222|1111222262220000522|1111222222225222222|1111111222222222222|4111111122222222222|4411111222222222222|0001112222222222222|0001112222222222230|0001112222222222040|0000111002222222000|0041114002222223000|4411111112222233000|4443333333343332222|4441333303400332222|4401626303330060022|4447777777777777322|4447777777777777322|0447777777777777332|0047777777777777332|0007777777777777332|0007777777777777342|0007777777777777600|0000041666366333300|0004440003333334300|0044444116333344333|0004444444404443333|0004444404000443333|0004080404449000033|000:55555:55;55:433|0005<000078040=5433|0005>000070444?5443|0005<40000444005443|0005>00407444445446|00050@A@A7944445403|000:55555:55555:000|0000004B0C4C0444400|0000000004444440400|000000044C444400444|0000000000000004444|0000000000000004444|0000000000000000044|000:77D77:77E77:044|0007000007000007044|0007000007000007004|000F00000000000F004|000700000700000700G|0007002007400007004|000:77777:77D77:000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|00HHHHHHHHHHHHHHH00|000:77777:77777:000|000700I007000I07000|0007000007000007000|0007000007000007000|0007000007000007000|0007002007000007000|000:77777:77777:000|00JJJJJJJJJJJJJJJ00|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|00HHHHHHHH5HHHHHH00|0007000000000007000|0007000004000007000|0007000000000007000|0007000004000007000|0007000004000007000|00JJJJJJJJJJJJJJJ00|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000500000000|00HHHHHHHHHHHHHHH00|0007000000000007000|0007000000000007000|0007000000000007000|00JJJJJJJJJJJJJJJ00|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000500000000|0000000000000000000|00HHHHHHHHHHHHHHH00|0007000000000007000|00JJJJJJJJJJJJJJJ00|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000400000000|0000000000000000000|0000000000000000000|0077777777777777700|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0044444444444444400|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000|0000000000000000000"; // (World 21's save, x 377..395 across, a row per y 66..79 and z -260..-248)
    /** World 21's house set down at o as the save has it (rehearsal-pristine 12-15): every block of x 377..395, y 66..79, z -260..-248 moved by o less its corner 379, 69, -258, flat ground round it, and his house read back from its record as the save holds it (its design's chimney grown on load). */
    static com.claudemod.entity.life.HouseBlueprint s2247House(ClaudeEntity c, ServerLevel level, BlockPos o) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, 14, 30))) level.setBlock(q, q.getY() >= o.getY() ? Blocks.AIR.defaultBlockState() : q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : q.getY() >= o.getY() - 4 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2 | 16);
        net.minecraft.world.level.block.state.BlockState[] pal = new net.minecraft.world.level.block.state.BlockState[S2247_PAL.length];
        for (int i = 0; i < pal.length; i++) { try { pal[i] = net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), "minecraft:" + S2247_PAL[i], false).blockState(); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { throw new AssertionError("World 21's block " + S2247_PAL[i] + ": " + e.getMessage()); } }
        String[] rows = S2247_ROWS.split("\\|"); int k = 0;
        for (int y = 66; y <= 79; y++) for (int z = -260; z <= -248; z++) { String r = rows[k++]; for (int x = 377; x <= 395; x++) level.setBlock(o.offset(x - 379, y - 69, z + 258), pal[r.charAt(x - 377) - '0'], 2 | 16); }
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag(); tag.putInt("x", o.getX()); tag.putInt("y", o.getY()); tag.putInt("z", o.getZ()); tag.putString("facing", "north"); tag.putString("design", S2247_DESIGN); tag.putString("wood", "spruce"); tag.putBoolean("storeRoom", true); tag.putBoolean("built", false); tag.putBoolean("stairsRoof", false);
        var hb = com.claudemod.entity.life.HouseBlueprint.fromNbt(tag); c.house = hb;
        java.util.List<String> off = new java.util.ArrayList<>(); for (var e : hb.cells().entrySet()) if (!hb.rightBlock(level, e.getKey(), e.getValue())) off.add(e.getValue() + " " + e.getKey().subtract(o).toShortString());
        ClaudeMod.LOGGER.info("[Claude test] World 21's house at {}: {}; {} cell(s) of its design not as planned (from its corner): {}", o.toShortString(), hb, off.size(), off);
        return hb;
    }
    private static net.minecraft.world.entity.monster.Creeper s2687Cr; private static int s2687T;
    /** Stage 2687 (rehearsal s1-e403 on e40389f2, 16:23-16:30: a creeper in his open doorway at 389, 69, -257, him inside beside it, diagonal, at 388, 69, -256: "in sight false ... can hit false", no swing; it lit, he stepped out of its sight round the bend, it calmed, fight.flee "fight ~3 s" again every half second, 1,300 lines in 7 min). World 21's house, its door open, a creeper standing in the doorway after him, him inside diagonal to it, a diamond sword: it takes his hit within 10 s. */
    static boolean st2687(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50200, 140, 41000);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2687Cr = null; s2687T = -1; }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] > 10 && t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48), m -> m != s2687Cr)) m.discard();
        if (t[0] == 10) {
            ClaudeBodyTest.hStart(c, h, level, mock, o); var hb = s2247House(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            var f = hb.facing; BlockPos d = hb.doorCell(), in = d.relative(f.getOpposite()).relative(f.getClockWise()); // (inside, beside the doorway: the corner of the frame between)
            for (BlockPos q : new BlockPos[] {d, d.above()}) { var s = level.getBlockState(q); if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) level.setBlock(q, s.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true), 2 | 16); }
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 28)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 2));
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = ""; c.lastStep = null; c.tasks.clear(); c.currentTask = null; level.setDayTime(18000);
            c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, f.toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2687Cr = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2687Cr.moveTo(d.getX() + 0.5, d.getY(), d.getZ() + 0.5, f.getOpposite().toYRot(), 0f); s2687Cr.setNoAi(true); s2687Cr.setPersistenceRequired(); level.addFreshEntity(s2687Cr); s2687Cr.setTarget(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2687: World 21's house, its door {} open, a creeper in the doorway, him inside at {}", d.toShortString(), in.toShortString()); return true; }
        if (t[0] == 30) { s2687T = t[0]; c.tasks.clear(); c.currentTask = null; c.tasks.add(new Task.Attack(s2687Cr.getUUID(), 400)); } // (the fight as live picked it, "fight ~3 s": what the Attack makes of the doorway)
        if (s2687T < 0) return true;
        if (t[0] % 10 == 0 && s2687Cr.isAlive()) s2687Cr.setTarget(c);
        boolean hit = !s2687Cr.isAlive() || s2687Cr.getHealth() < s2687Cr.getMaxHealth(); if (!hit && t[0] - s2687T < 20 * 10) return true;
        String how = (t[0] - s2687T) / 20.0 + " s, him at " + c.blockPosition().subtract(o).toShortString() + " of its corner, the creeper " + (s2687Cr.isAlive() ? s2687Cr.getHealth() + " HP at " + s2687Cr.blockPosition().subtract(o).toShortString() : "dead") + ", doing " + c.currentTask;
        s2687Cr.discard(); s2687Cr = null; c.tasks.clear(); c.currentTask = null; c.work.forgetFight(); c.getInventory().clearContent(); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl != net.minecraft.world.entity.EquipmentSlot.MAINHAND) c.setItemSlot(sl, ItemStack.EMPTY); c.house = null;
        ClaudeBodyTest.hEnd(c, level, o); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ClaudeBodyTest.check(hit, "a creeper in his open doorway, him inside beside it with a diamond sword: no hit in 10 s: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** Stage 2688 (rehearsal s1-e403 on e40389f2, 16:23: fight.flee "... armor 6, underground" in his house, a cave's joiners and run in the price: WorkGoal.underground was any 4 blocks over him, and his roof is 4 up). In World 21's house: not underground; in a cave under stone: underground. */
    static boolean st2688(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50600, 140, 41000), cave = o.offset(0, -10, 20);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] == 10) { var hb = s2247House(c, level, o); for (BlockPos q : BlockPos.betweenClosed(cave.offset(-2, -1, -2), cave.offset(2, 9, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); level.setBlock(cave, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(cave.above(), Blocks.AIR.defaultBlockState(), 2 | 16); return true; } // (a cell in the stone under the yard, 10 down)
        if (t[0] < 20) return true;
        var hb = c.house; BlockPos in = hb.doorCell().relative(hb.facing.getOpposite(), 2);
        boolean house = com.claudemod.entity.goals.WorkGoal.underground(level, in), rock = com.claudemod.entity.goals.WorkGoal.underground(level, cave);
        String how = "in his house at " + in.subtract(o).toShortString() + " (the roof over him " + (level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, in.getX(), in.getZ()) - in.getY()) + " up): " + (house ? "underground" : "not underground") + "; in a cell in the stone: " + (rock ? "underground" : "not underground");
        c.house = null; for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, 14, 30))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        ClaudeBodyTest.check(!house, "his house read as a cave: " + how); ClaudeBodyTest.check(rock, "a cell in the stone not underground: " + how);
        ClaudeBodyTest.pass(stage, t, how); return true;
    }
    /** 2660, 2661, 2675 test his made way in (the save's table over the pit): their creeper stands 6 off, not after him. After him, 8 s of work by his door with it closing is its blast (Decide.walkRisk, rehearsal s1-a0834df2-1 20:31:49; stage 2794 asserts no way in so); 2247 keeps one after him with a plain walk in. */
    private static boolean s2247After(int[] stage) { return stage[0] != 2660 && stage[0] != 2661 && stage[0] != 2675; }
    private static net.minecraft.world.entity.monster.Creeper s2247Cr; private static int s2247Pillar, s2247Way = -1; private static String s2247WayWas = "", s2247WayPrice = "?";
    /** Stage 2247 (D2D 12-18, rehearsal s1-2a37 on 2a37adc3, 06:35:32 "my own house out", 06:36:17 a nerd pole in his yard 4 from his door from a creeper; f4ab1f97's houseCover first gets nothing in World 21: its house read as a design, short of its chimney grown on load): stage 2659 with World 21's house as it stands, walls, roof and door (its doorway's front as his yard had it from 06:39:25: the table the save has there taken up, the pit cell under it filled). In by his door, no pillar in his yard. */
    static boolean st2247(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49800, 140, 41000);
        if (t[0] % 20 != 0 || t[0] < 12) s215Tick(t, c, level, mock, o); // (its mob sweep spares his creeper)
        if (t[0] == 10) {
            var hb = s2247House(c, level, o); if (stage[0] == 2660 || stage[0] == 2661 || stage[0] == 2675) { c.myStations.add(o.offset(10, 0, 0).immutable()); com.claudemod.director.BaseYard.craters(c).clear(); } /* (his own table, as the save has it: "his table at 389,69,-258 sealed his only door", ActionPath's doorStations) */ if (stage[0] != 2660 && stage[0] != 2661 && stage[0] != 2675) { level.setBlock(o.offset(10, 0, 0), Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(o.offset(10, -1, 0), Blocks.DIRT.defaultBlockState(), 2 | 16); } /* (2660: as the save has it, his table at 389, 69, -258 over the open pit cell under it, in front of his door: in by his door is one block put and the table taken up, priced like any act; rehearsal s1-2a37 06:36:17 found no walk in) */ // (his doorway's front as his yard had it from 06:39:25: the save's table at 389, 69, -258 over the open pit cell under it, taken up at 06:36:53 and the cell filled; at 06:36:17 they cut his way in, a second cause; the question here is his house)
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            var f = hb.facing; BlockPos d = hb.doorCell(), at = d.relative(f, 4), cr = d.relative(f, 10);
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); if (stage[0] == 2660 || stage[0] == 2675) c.getInventory().add(new ItemStack(Items.DIRT, 6)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.blastsForTest(c, false, 19, 4, 20.3); com.claudemod.entity.life.CombatLog.hitsForTest(c, "creeper|bare", 5, 83); /* (his record as the rehearsal read it) */
            s2247Way = -1; s2247WayWas = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("into his house by his door")); s2247WayPrice = "?";
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); level.setDayTime(18000);
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, f.toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2247Cr = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2247Cr.moveTo(cr.getX() + 0.5, cr.getY(), cr.getZ() + 0.5, f.getOpposite().toYRot(), 0f); s2247Cr.setNoAi(true); s2247Cr.setPersistenceRequired(); level.addFreshEntity(s2247Cr); if (s2247After(stage)) s2247Cr.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2247Cr); s2247Pillar = 0;
            ClaudeMod.LOGGER.info("[Claude test] stage 2247: World 21's house facing {}, door {}, him at {} at night, a creeper at {}", f.getName(), d.toShortString(), at.toShortString(), cr.toShortString());
            return true;
        }
        if (t[0] < 12 || s2247Cr == null) return true;
        c.setHealth(Math.max(c.getHealth(), 12)); if (s2247Cr.isAlive()) { if (s2247After(stage)) s2247Cr.setTarget(c); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.felt(c, s2247Cr); }
        if (s2247Way < 0) { String wl0 = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("into his house by his door")); if (!wl0.equals(s2247WayWas) && !"null".equals(wl0)) { s2247Way = t[0]; String ch = String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("cover.house (")); int a0 = ch.indexOf("into his house ~"); s2247WayPrice = a0 < 0 ? "?" : ch.substring(a0 + 16, ch.indexOf(" s", a0 + 16)); } }
        if (c.currentTask instanceof com.claudemod.entity.life.Task.Pillar) s2247Pillar++;
        boolean in = c.house != null && c.house.roleAt(c.blockPosition()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR;
        if (!in && s2247Pillar == 0 && t[0] < 20 * 15) return true;
        String how = (s2247Way >= 0 ? "his way in chosen at " + s2247Way + " (priced ~" + s2247WayPrice + " s), in his house " + String.format("%.1f", (t[0] - s2247Way) / 20.0) + " s after it; " : "") + (in ? "in his house at " + c.blockPosition().toShortString() : "not in his house, at " + c.blockPosition().toShortString()) + ", " + (s2247Pillar > 0 ? "a pillar up in his yard (" + s2247Pillar + " ticks of it)" : "no pillar") + " (" + t[0] + " ticks), doing " + c.currentTask;
        s2247Cr.discard(); s2247Cr = null; com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); level.setDayTime(6000); c.tasks.clear(); c.currentTask = null; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(s2247Pillar == 0, "a creeper 6 off in his yard at night, World 21's house 4 behind him: up a pillar in his yard: " + how);
        check(in, "15 s with a creeper after him in his yard and not in World 21's house: " + how);
        if (stage[0] == 2675) { double pr0 = -1; try { pr0 = Double.parseDouble(s2247WayPrice); } catch (NumberFormatException e) { } check(s2247Way >= 0, "setup: no way in made: " + how); check(pr0 >= 8, "his way in by his door priced ~" + s2247WayPrice + " s, under the 7.9 s it has ever taken at the fastest (its table's pickup, his door, the walks between): " + how); }
        if (stage[0] == 2661) { var pit = level.getBlockState(o.offset(10, -1, 0)); check(!pit.is(Blocks.DIRT) && com.claudemod.entity.life.TempLedger.has(c, o.offset(10, -1, 0)), "no dirt on him: the put into the pit in front of his door, a " + pit.getBlock().getName().getString() + ", should stay a block on his ledger to come back up when he leaves (2615), the yard's fill to do it after: on his ledger " + com.claudemod.entity.life.TempLedger.has(c, o.offset(10, -1, 0)) + ": " + how); }
        if (stage[0] == 2660) { var pit = level.getBlockState(o.offset(10, -1, 0)); check(pit.is(Blocks.DIRT) || pit.is(Blocks.GRASS_BLOCK), "his way in put into the pit in front of his door a " + pit.getBlock().getName().getString() + ", not the yard's dirt: " + how); }
        pass(stage, t, how); return true;
    }
    /** Stage 2671 (D2D 12-18, rehearsal s1-ffd4 on ffd42054, 10:46:23: "his house no cover from here: no walk from 382, 68, -248 in by his door to 390, 69, -255, nor one made", its made way "the search budget ran out (1501 of 1500 nodes ... nearest 393, 69, -255, 3.0 off)"). World 21's house with its door front as the save has it (his table over the open pit), him at 382, 68, -248, 9 off round the house from his door, at night: his house is his cover, its way in made. */
    static boolean st2671(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50000, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s2247House(c, level, o); c.myStations.add(o.offset(10, 0, 0).immutable()); com.claudemod.director.BaseYard.craters(c).clear();
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.DIRT, 6)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); level.setDayTime(18000);
            c.prefs.put("stay_close", "no"); /* (the follow rule's walk to the test's mock, millions off, took him a step off 382, 68, -248 before his house was asked: "no walk from 50004, 140, 41010", half the runs) */             BlockPos at = o.offset(3, -1, 10); c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2671: World 21's house at {}, door {}, him at {} (382, 68, -248 as live)", o.toShortString(), hb.doorCell().toShortString(), at.toShortString());
            return true;
        }
        if (t[0] != 20) return true;
        BlockPos in = c.work.houseNight(level);
        String how = "9 off round World 21's house from its door, its front as the save has it: " + (in == null ? "no cover in it (" + String.valueOf(com.claudemod.entity.life.MindLog.lastAbout("his house no cover")) + ")" : "in by his door to " + in.toShortString() + ", " + c.tasks.size() + " step(s) queued");
        c.tasks.clear(); c.currentTask = null; level.setDayTime(6000); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(in != null, "his house no cover from 9 off round it: " + how);
        pass(stage, t, how); return true;
    }

    /** Stage 2248 (rehearsal s1-2a37 on 2a37adc3, 06:35:32 and on all run: "base (role auto): my own house out (no stone sword and two meals yet: wood, food and stone tools come first) ... my mine nook for now"): World 21's house as it stands, him by it by day with a wooden sword and one meal, as he was. The house stands: it is his base, its upkeep after the rest of its design. */
    static boolean st2248(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49900, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s2247House(c, level, o); BlockPos at = hb.doorCell().relative(hb.facing, 4);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.WOODEN_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_COD, 1)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); c.commandActive = false; level.setDayTime(6000);
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            return true;
        }
        if (t[0] != 20) return true;
        var pick = com.claudemod.entity.life.BaseChoice.decide(c, mock[0], level);
        check(pick == com.claudemod.entity.life.BaseChoice.Pick.OWN, "World 21's house standing by him, his base choice " + pick + " (no stone sword, one meal): his own house read as one still to build");
        pass(stage, t, "World 21's house his base as it stands: " + pick); return true;
    }

    // ---- stages 2239, 2246 (rehearsal s1-d732 12-18) ----
    private static BlockPos s2239Top; private static int s2239Ex;
    /** Stage 2239 (rehearsal s1-d732 on d7328414 12-18, 00:38:08-00:40:20: off from his yard with the snowy crater by his house half filled, 10 of its cells "gave up (queued by BaseYard.fillHoles)" NO_FACE with no spot at all, 394, 67, -249 with nothing round it but a snow layer under it, on the crater's floor: the face doPlace picked, no face to click): his house, a room 2 high under the ground by its west wall, one hole through its crust 2 out of his wall, a snow layer on the room's floor under it; dirt on him, a walk off. The hole is filled, dirt at the face, none of its cells given up. */
    static boolean st2239(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49600, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2239Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way on out past the platform)
            for (int x = b[0] - 6; x <= b[0]; x++) for (int z = z0 - 4; z <= z0 + 4; z++) for (int y = gy - 2; y <= gy; y++) { BlockPos q = new BlockPos(x, y, z); if (hb.touches(q)) continue; boolean room = x >= b[0] - 4 && x <= b[0] - 1 && Math.abs(z - z0) <= 2 && y < gy; level.setBlock(q, room ? Blocks.AIR.defaultBlockState() : y == gy ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2 | 16); } // (a hollow 2 high under his yard, as the creeper's crater ran in under the grass)
            s2239Top = new BlockPos(b[0] - 2, gy, z0); level.setBlock(s2239Top, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(s2239Top.below(2), Blocks.SNOW.defaultBlockState(), 2 | 16); // (the snow fallen in on the floor under it)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5));
            ClaudeMod.LOGGER.info("[Claude test] stage 2239: {}, a hollow under his yard at {}..{} with a hole through its crust at {}, him at {} with 64 dirt, off to {}", hb, new BlockPos(b[0] - 4, gy - 2, z0 - 2).toShortString(), new BlockPos(b[0] - 1, gy - 1, z0 + 2).toShortString(), s2239Top.toShortString(), c.blockPosition().toShortString(), new BlockPos(b[2] + 34, o.getY(), z0).toShortString());
            return true;
        }
        if (t[0] < 12 || s2239Top == null || t[0] % 5 != 0) return true;
        for (BlockPos q : c.attempts.of(com.claudemod.entity.life.Attempts.Kind.PLACE).keySet()) if (Math.abs(q.getX() - s2239Top.getX()) <= 3 && Math.abs(q.getZ() - s2239Top.getZ()) <= 3) { var w = c.attempts.why(com.claudemod.entity.life.Attempts.Kind.PLACE, q); check(false, "the put at " + q.toShortString() + " given up (" + (w == null ? "?" : w.reason() + " " + w.detail()) + "), him at " + c.blockPosition().toShortString()); return true; }
        var top = level.getBlockState(s2239Top);
        if (!top.canBeReplaced() && !top.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, top.getBlock().getName().getString() + " at his grass yard's face at " + s2239Top.toShortString()); return true; }
        if (c.getBlockX() >= s2239Ex + 20) { check(top.is(net.minecraft.tags.BlockTags.DIRT), "off with the hole in his yard's crust at " + s2239Top.toShortString() + " open (" + top.getBlock().getName().getString() + ")"); pass(stage, t, "the hole through his yard's crust over the snow filled, dirt at the face before he's off, none of its cells given up (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 90) check(false, "90 s and not off: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    private static BlockPos s2246P;
    /** Stage 2246 (rehearsal s1-d732 on d7328414 12-18, 00:38:58-00:38:59: his yard's fill at 385, 67, -249, its faces a block east and south of it, the spot that sees one his own cell 386, 69, -250; the 2838 nudge onto it held till he was on it, at its edge, "the right block, the wrong edge of it: into the middle", a wanted position that drives one tick, a wait, "can't see a face ... moved since the last step: false" at eye 386.77 -249.48, given up): the ground round the cell block for block as the log's NO_FACE round has it, him just in from the edge where the nudge left him, dirt on him, the put his. He steps into the middle of his block and it goes in. */
    static boolean st2246(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49700, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            int gy = o.getY() - 1;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -6, -8), o.offset(8, 6, 8))) level.setBlock(q, q.getY() > gy ? Blocks.AIR.defaultBlockState() : q.getY() == gy ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2 | 16);
            s2246P = new BlockPos(o.getX(), gy - 1, o.getZ());
            String[] round = {"##.##|#..##|#..##|#####|#####", "#####|#..##|..P##|#####|#####", "#####|#####|...##|.####|.####"}; // (y66, y67, y68 round 385, 67, -249: x across, z down)
            for (int ly = 0; ly < 3; ly++) { String[] rows = round[ly].split("\\|"); for (int dz = 0; dz < 5; dz++) for (int dx = 0; dx < 5; dx++) { BlockPos q = s2246P.offset(dx - 2, ly - 1, dz - 2); level.setBlock(q, rows[dz].charAt(dx) == '#' ? (ly == 2 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState()) : Blocks.AIR.defaultBlockState(), 2 | 16); } }
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.attempts.clear();
            c.teleportTo(level, s2246P.getX() + 1.9, gy + 1, s2246P.getZ() - 0.48, 90f, 40f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.Place(s2246P, Items.DIRT));
            ClaudeMod.LOGGER.info("[Claude test] stage 2246: dirt into {} from the edge of his block at {} {} (eye {})", s2246P.toShortString(), c.getX(), c.getZ(), c.getEyePosition());
            return true;
        }
        if (t[0] < 12 || s2246P == null) return true;
        if (c.attempts.of(com.claudemod.entity.life.Attempts.Kind.PLACE).containsKey(s2246P)) { var w = c.attempts.why(com.claudemod.entity.life.Attempts.Kind.PLACE, s2246P); check(false, "the put at " + s2246P.toShortString() + " given up (" + (w == null ? "?" : w.reason() + " " + w.detail()) + "), him at " + c.getX() + " " + c.getZ()); return true; }
        if (level.getBlockState(s2246P).is(Blocks.DIRT)) { pass(stage, t, "into the middle of his block and the dirt in at " + s2246P.toShortString() + ", him at " + String.format("%.2f %.2f", c.getX(), c.getZ()) + " (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 20) check(false, "20 s and the dirt not in at " + s2246P.toShortString() + ": him at " + c.getX() + " " + c.getZ() + ", tasks " + c.tasks + " now " + c.currentTask);
        return true;
    }

    // ---- stages 2237, 2238 (rehearsal s1-2142 12-17) ----
    private static final java.util.List<BlockPos> s2237Faces = new java.util.ArrayList<>(); private static BlockPos s2237From, s2237To; private static int s2237Phase, s2237At;
    /** His house with a trench 3 deep and 13 long 3 out in front of his door under a low eave, him just out of his door, his walk to 8 out across it. s2238: cobblestone on him and no dirt. */
    static boolean s2237Set(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o, boolean dirt) {
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return false;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
        int y0 = hb.corner.getY(); var f = hb.facing; BlockPos d = hb.doorCell(); var along = f.getClockWise();
        s2237Faces.clear(); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.director.BaseYard.craters(c).clear();
        for (int s = -6; s <= 6; s++) for (int k = 1; k <= 3; k++) { BlockPos q = new BlockPos(d.getX(), y0 - k, d.getZ()).relative(f, 3).relative(along, s); check(!hb.touches(q), "setup: a pit cell in his house " + q.toShortString()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (k == 1) s2237Faces.add(q.immutable()); } // (a trench 1 wide, as the hole under his old table was)
        for (int a = 1; a <= 6; a++) for (int s = -7; s <= 7; s++) { BlockPos q = new BlockPos(d.getX(), y0 + 2, d.getZ()).relative(f, a).relative(along, s); if (!hb.touches(q) && level.getBlockState(q).isAir()) level.setBlock(q, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2 | 16); } // (a tree's low overhang over it: no jump across, a walk under it)
        for (int a = 0; a <= 7; a++) for (int s = -7; s <= 7; s++) if (a == 0 || Math.abs(s) == 7) for (int y = 0; y <= 1; y++) { BlockPos q = new BlockPos(d.getX(), y0 + y, d.getZ()).relative(f, a).relative(along, s); if (!hb.touches(q)) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); } // (its ends walled off, as World 21's hole by his door was boxed in by his wall and his table: across is the way)
        s2237From = new BlockPos(d.getX(), y0, d.getZ()).relative(f, 1); s2237To = new BlockPos(d.getX(), y0, d.getZ()).relative(f, 8);
        c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); if (dirt) c.getInventory().add(new ItemStack(Items.DIRT, 64)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
        c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear();
        c.teleportTo(level, s2237From.getX() + 0.5, s2237From.getY(), s2237From.getZ() + 0.5, f.toYRot(), 10f); com.claudemod.entity.life.Watchdog.teleported(c);
        c.tasks.add(new Task.GoTo(s2237To, 0.9)); s2237Phase = 0; s2237At = 0;
        ClaudeMod.LOGGER.info("[Claude test] stage 2237/2238: {} facing {}, door {}, a pit 3 deep from {} to {}, him at {} {}, his walk to {} across it", hb, f.getName(), d.toShortString(), s2237Faces.get(0).toShortString(), s2237Faces.get(s2237Faces.size() - 1).toShortString(), s2237From.toShortString(), dirt ? "with 64 dirt" : "with cobblestone and no dirt", s2237To.toShortString());
        return true;
    }
    /** Stage 2237 (rehearsal s1-2142 on 2142a514 12-17, 21:16:15: his walk to store crossed the 3-deep hole under his old table in front of his door at 389, 68, -258 on a cobblestone bridge, booked to come back up; it came up when he set off, the walk back put it down again, and it was left at the face): his walk across a pit in his yard with dirt on him. Where he crosses, the pit is filled as his yard's fill would fill it (dirt at the face, the cells under it filled too) in one act, no temporary bridge. */
    static boolean st2237(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49400, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) { s2237Set(c, level, mock, o, true); return true; }
        if (t[0] < 12 || s2237To == null || t[0] % 5 != 0) return true;
        int crossed = 0; for (BlockPos q : s2237Faces) { var s = level.getBlockState(q); if (s.canBeReplaced()) continue; crossed++;
            if (!s.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, s.getBlock().getName().getString() + " at the face of his grass yard at " + q.toShortString() + (com.claudemod.entity.life.TempLedger.has(c, q) ? " (on his ledger: " + com.claudemod.entity.life.TempLedger.entry(c, q).why + ")" : "") + ", him at " + c.blockPosition().toShortString()); return true; }
            if (com.claudemod.entity.life.TempLedger.has(c, q)) { check(false, "his yard's ground at " + q.toShortString() + " booked as a temporary block (" + com.claudemod.entity.life.TempLedger.entry(c, q).why + ")"); return true; } }
        if (c.blockPosition().distSqr(s2237To) <= 2 && c.tasks.isEmpty()) {
            check(crossed > 0, "setup: across the pit with none of it filled (a way round, or a jump)");
            for (BlockPos q : s2237Faces) if (!level.getBlockState(q).canBeReplaced()) for (int k = 1; k <= 2; k++) if (level.getBlockState(q.below(k)).canBeReplaced()) { check(false, "the face at " + q.toShortString() + " filled over air at " + q.below(k).toShortString()); return true; }
            pass(stage, t, "across the pit in his yard on its own ground: " + crossed + " column(s) filled with dirt to the face, none booked to come back up (" + t[0] + " ticks)"); return true;
        }
        if (t[0] > 20 * 60) check(false, "60 s and not across: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    private static BlockPos s2238F; private static int s2238Step, s2238At;
    private static void s2238Put(ClaudeEntity c) { c.tasks.add(new Task.Place(s2238F, Items.COBBLESTONE)); } // (one system: the bridge's put)
    private static void s2238Dig(ClaudeEntity c) { c.tasks.add(new Task.Break(s2238F)); c.tasks.add(new Task.Pickup(20)); } // (another: the take-up)
    /** Stage 2238 (rehearsal s1-2142 on 2142a514 12-17, 21:16:15-21:18:03: his walk's cobblestone bridge at the face of the hole under his old table at 389, 68, -258, taken up 61 s on, put down again by the walk back, the take-up asked again 4 s later: "referee ... leave it filled (WorkGoal.walkTo) ~0 s (no plan for the cell, it stands as it is)", the cobblestone left at his grass yard's face): 2237's trench, cobblestone and no dirt on him; one line of his puts cobblestone at its face, another takes it up a minute on, the first puts it back, the second asks again. The cell is his yard's: the wrong block at its face comes out, the referee lets the dig in. */
    static boolean st2238(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49500, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2237Set(c, level, mock, o, false)) return true; c.tasks.clear(); s2238F = s2237Faces.get(6); s2238Step = 0; s2238At = t[0]; return true; }
        if (t[0] < 12 || s2238F == null || t[0] % 5 != 0) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null, cob = level.getBlockState(s2238F).is(Blocks.COBBLESTONE), open = level.getBlockState(s2238F).canBeReplaced();
        if (s2238Step == 0) { s2238Put(c); s2238Step = 1; s2238At = t[0]; return true; }
        if (s2238Step == 1 && idle) { check(cob, "setup: no cobblestone put at " + s2238F.toShortString()); com.claudemod.entity.life.TempLedger.reset(c); s2238Step = 2; s2238At = t[0]; return true; } // (off his ledger: a block of his at the face, kept, as the referee's ruling kept s1's)
        if (s2238Step == 2 && t[0] - s2238At >= 20 * 65) { s2238Dig(c); s2238Step = 3; s2238At = t[0]; return true; } // (a minute on, as s1's 61 s: the put back after it is let in)
        if (s2238Step == 3 && idle) { check(open, "setup: the take-up left " + level.getBlockState(s2238F).getBlock().getName().getString() + " at " + s2238F.toShortString()); s2238Put(c); s2238Step = 4; s2238At = t[0]; return true; }
        if (s2238Step == 4 && idle) { check(cob, "setup: the cobblestone not put back at " + s2238F.toShortString()); com.claudemod.entity.life.TempLedger.reset(c); s2238Dig(c); s2238Step = 5; s2238At = t[0]; ClaudeMod.LOGGER.info("[Claude test] stage 2238: put, taken up, put back; the take-up asked again at {}", s2238F.toShortString()); return true; }
        if (s2238Step == 5 && t[0] - s2238At >= 20 * 10) { check(!cob, "cobblestone left at the face of his grass yard at " + s2238F.toShortString() + ": the take-up refused (tasks " + c.tasks + ")"); pass(stage, t, "the wrong block at his grass yard's face taken up again, his yard's fill on the referee's scale (" + level.getBlockState(s2238F).getBlock().getName().getString() + " there, " + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 150) check(false, "150 s at step " + s2238Step + ": " + level.getBlockState(s2238F).getBlock().getName().getString() + " at " + s2238F.toShortString() + ", tasks " + c.tasks + " now " + c.currentTask);
        return true;
    }

    // ---- stages 2235, 2236 (rehearsal s2-ea95 12-17) ----
    private static final java.util.List<BlockPos> s2235Holes = new java.util.ArrayList<>(); private static BlockPos s2235Chest; private static int s2235Ex, s2235Trips, s2235Dirt, s2235T0, s2235Done; private static double s2235Est;
    /** Stage 2235 (rehearsal s2-ea95 12-17, 19:44:07-19:46:57: off for #7 on the dragon run, "fill them now ~68 s (34 hole cell(s))", 34 dirt out of his chest for 34 cells, then 9 and 14 more (REPEAT_FETCH), ~2.5 min in all): his house, a pit 3 by 3 by its west wall (its middle reads as a hole only once its rim is in) and 6 holes round the house, 64 dirt in his chest and none on him, on the dragon run by day; his walk off 34 out. One trip to his chest, every cell filled before he's off, in about the time he priced. */
    static boolean st2235(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49200, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2235Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way on out past the platform)
            s2235Chest = null; for (BlockPos q : hb.chestCells()) if (level.getBlockState(q).is(Blocks.CHEST)) { s2235Chest = q; break; }
            check(s2235Chest != null && level.getBlockEntity(s2235Chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "setup: no chest in his house"); if (s2235Chest == null) return true;
            if (level.getBlockEntity(s2235Chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.clearContent(); box.setItem(0, new ItemStack(Items.DIRT, 64)); }
            com.claudemod.entity.life.ChestLedger.look(c, level, s2235Chest); s2235Dirt = 64;
            s2235Holes.clear(); for (int x = b[0] - 3; x <= b[0] - 1; x++) for (int z = z0 - 1; z <= z0 + 1; z++) s2235Holes.add(new BlockPos(x, gy, z)); // (the pit by his west wall)
            for (BlockPos q : new BlockPos[] {new BlockPos(b[0] + 1, gy, b[1] - 2), new BlockPos(b[2] - 1, gy, b[1] - 3), new BlockPos(b[2] + 2, gy, b[1] + 1), new BlockPos(b[2] + 3, gy, b[3] - 1), new BlockPos(b[0] + 2, gy, b[3] + 2), new BlockPos(b[2], gy, b[3] + 3)}) s2235Holes.add(q);
            for (BlockPos q : s2235Holes) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 44)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); // (cobble on him, no dirt: as he was)
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null;
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5));
            s2235Trips = 0; s2235T0 = -1; s2235Done = -1; s2235Est = -1;
            ClaudeMod.LOGGER.info("[Claude test] stage 2235: {}, {} hole cells {}, 64 dirt in his chest at {}, him at {} with none, off to {}", hb, s2235Holes.size(), s2235Holes, s2235Chest.toShortString(), c.blockPosition().toShortString(), new BlockPos(b[2] + 34, o.getY(), z0).toShortString());
            return true;
        }
        if (t[0] < 12 || s2235Chest == null || t[0] % 5 != 0) return true;
        int inChest = level.getBlockEntity(s2235Chest) instanceof net.minecraft.world.Container box0 ? box0.countItem(Items.DIRT) : 0; if (inChest < s2235Dirt) s2235Trips++; s2235Dirt = inChest;
        if (s2235T0 < 0 && (c.currentTask instanceof Task.Chest || c.currentTask instanceof Task.Place || c.tasks.stream().anyMatch(k -> k instanceof Task.Chest || k instanceof Task.Place))) { s2235T0 = t[0]; Double e = com.claudemod.director.BaseYard.leaveWork(c); s2235Est = e == null ? -1 : e; } // (the fill set going, its fetch first: the work he priced it at)
        java.util.List<BlockPos> open = new java.util.ArrayList<>(), cob = new java.util.ArrayList<>(); for (BlockPos q : s2235Holes) { var s = level.getBlockState(q); if (s.canBeReplaced()) open.add(q); else if (!s.is(net.minecraft.tags.BlockTags.DIRT)) cob.add(q); }
        if (open.isEmpty() && s2235Done < 0) s2235Done = t[0];
        if (s2235Trips > 1) { check(false, "dirt out of his chest " + s2235Trips + " times for one fill (" + open.size() + " of " + s2235Holes.size() + " open, him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + "); last: " + c.lastSkillLine); return true; }
        if (!cob.isEmpty()) { check(false, "his grass yard's face filled with another block at " + cob + " (him at " + c.blockPosition().toShortString() + ")"); return true; }
        if (c.getBlockX() >= s2235Ex + 20) {
            check(open.isEmpty(), open.size() + " of " + s2235Holes.size() + " hole cells open and him off, " + (c.getBlockX() - s2235Ex) + " out: " + open);
            double real = (s2235Done - s2235T0) / 20.0;
            check(s2235Est > 0 && s2235T0 >= 0 && s2235Done >= 0 && real <= s2235Est * 1.3 + 2, "the fill priced at ~" + Math.round(s2235Est) + " s of work took " + real + " s");
            pass(stage, t, "all " + s2235Holes.size() + " hole cells by his house in with dirt from one trip to his chest, in " + real + " s, him off at " + c.blockPosition().toShortString() + " (" + t[0] + " ticks)"); return true;
        }
        if (t[0] > 20 * 120) check(false, "120 s and not off: him at " + c.blockPosition().toShortString() + ", " + open.size() + " of " + s2235Holes.size() + " open " + open + ", " + s2235Trips + " trip(s), tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    private static BlockPos s2236A, s2236B, s2236C; private static int s2236Ex; private static boolean s2236Took;
    /** Stage 2236 (rehearsal s2-ea95 12-17, 19:46:44-19:46:57: his fill's walk down into a pit by his house dug the grass at 393, 68, -249 ("he dug Snow ... on his list to fill back") and set 2 dirt steps on the way out; "Place 396, 67, -249" went down as cobblestone, no dirt left on him; his chest out of dirt, he set off with the cell he dug open): his house, 2 holes by its east wall, 2 dirt on him, none in his chest, cobblestone on him, on the dragon run by day, his walk off 34 out. Once the fill is queued his way takes a dirt (a step) and digs a grass cell between them. His grass yard's face takes dirt only, never cobblestone; the cell he dug goes back before he's off, with dirt dug out past his yard. */
    static boolean st2236(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49300, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2236Ex = b[2]; int gy = o.getY() - 1, z0 = (b[1] + b[3]) / 2;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = z0 - 3; z <= z0 + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); }
            for (BlockPos q : hb.chestCells()) if (level.getBlockEntity(q) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.clearContent(); box.setItem(0, new ItemStack(Items.COBBLESTONE, 64)); com.claudemod.entity.life.ChestLedger.look(c, level, q); } // (his chest out of dirt)
            s2236A = new BlockPos(b[2] + 2, gy, z0 - 2); s2236B = new BlockPos(b[2] + 2, gy, z0 + 2); s2236C = new BlockPos(b[2] + 3, gy, z0); s2236Took = false;
            level.setBlock(s2236A, Blocks.AIR.defaultBlockState(), 2 | 16); level.setBlock(s2236B, Blocks.AIR.defaultBlockState(), 2 | 16);
            com.claudemod.director.BaseYard.craters(c).clear();
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 2)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 44)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null;
            c.teleportTo(level, b[2] + 5.5, o.getY(), z0 + 4.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), z0), 1.5));
            ClaudeMod.LOGGER.info("[Claude test] stage 2236: {}, holes {} {}, 2 dirt on him and none in his chest, off to {}", hb, s2236A.toShortString(), s2236B.toShortString(), new BlockPos(b[2] + 34, o.getY(), z0).toShortString());
            return true;
        }
        if (t[0] < 12 || s2236A == null) return true;
        if (!s2236Took && c.tasks.stream().anyMatch(k -> k instanceof Task.Place p && (p.pos().equals(s2236A) || p.pos().equals(s2236B)))) { // the fill queued: his way takes a dirt for a step and digs a grass cell of his yard
            s2236Took = true; c.getInventory().clearOrCountMatchingItems(s -> s.is(Items.DIRT), 1, c.inventoryMenu.getCraftSlots());
            level.setBlock(s2236C, Blocks.AIR.defaultBlockState(), 2 | 16); com.claudemod.director.BaseYard.dug(c, level, s2236C, Blocks.GRASS_BLOCK.defaultBlockState());
            ClaudeMod.LOGGER.info("[Claude test] stage 2236: the fill queued; a dirt off him into a step, the grass at {} dug by his way", s2236C.toShortString());
        }
        if (t[0] % 5 != 0) return true;
        for (BlockPos q : new BlockPos[] {s2236A, s2236B, s2236C}) { var s = level.getBlockState(q); if (!s.canBeReplaced() && !s.is(net.minecraft.tags.BlockTags.DIRT)) { check(false, s.getBlock().getName().getString() + " at the face of his grass yard at " + q.toShortString() + " (him at " + c.blockPosition().toShortString() + ", dirt on him " + c.getInventory().countItem(Items.DIRT) + ")"); return true; } }
        if (c.getBlockX() >= s2236Ex + 20) {
            check(s2236Took, "setup: his way never took a step's dirt or dug the cell");
            check(!level.getBlockState(s2236C).canBeReplaced(), "the cell his way dug at " + s2236C.toShortString() + " left open and him off, " + (c.getBlockX() - s2236Ex) + " out");
            check(!level.getBlockState(s2236A).canBeReplaced() || !level.getBlockState(s2236B).canBeReplaced(), "neither hole filled and him off");
            pass(stage, t, "his yard's face in dirt only, the cell his way dug back in before he's off (" + level.getBlockState(s2236C).getBlock().getName().getString() + "), the holes " + level.getBlockState(s2236A).getBlock().getName().getString() + "/" + level.getBlockState(s2236B).getBlock().getName().getString() + ", him at " + c.blockPosition().toShortString() + " (" + t[0] + " ticks)"); return true;
        }
        if (t[0] > 20 * 120) check(false, "120 s and not off: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stages 2230, 2231 (rehearsal s1-2812 12-17) ----
    private static BlockPos s2230Top;
    /** Stage 2230 (rehearsal s1-2812 12-17, 15:28:35-40: "he dug Grass Block at 399, 70, -261 in his yard (by WorkGoal.queueCover)", the hole's way out a pillar, cobblestone up it: 399, 68-70, -261 cobble, its top in the grass, off his list as filled): his house, a column of his yard dug (grass, dirt) and stood back up in cobblestone, on his list; dirt on him. His yard's tidy puts dirt back at its face. */
    static boolean st2230(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48700, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2230Top = new BlockPos(b[2] + 5, o.getY() - 1, o.getZ()); com.claudemod.director.BaseYard.craters(c).clear();
            level.setBlock(s2230Top.below(), Blocks.DIRT.defaultBlockState(), 2 | 16);
            com.claudemod.director.BaseYard.dug(c, level, s2230Top, Blocks.GRASS_BLOCK.defaultBlockState()); com.claudemod.director.BaseYard.dug(c, level, s2230Top.below(), Blocks.DIRT.defaultBlockState()); // (his cover's dig: on his list)
            level.setBlock(s2230Top, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); level.setBlock(s2230Top.below(), Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); // (his climb out of it: cobblestone up the hole)
            check(com.claudemod.director.BaseYard.craters(c).size() == 2, "setup: " + com.claudemod.director.BaseYard.craters(c).size() + " of the 2 dug cells on his list");
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 8));
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear();
            c.teleportTo(level, b[2] + 2.5, o.getY(), o.getZ() + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2230: {}, his cover's column {} and {} cobblestone now, him at {} with 8 dirt", hb, s2230Top.toShortString(), s2230Top.below().toShortString(), c.blockPosition().toShortString());
            return true;
        }
        if (t[0] < 20 || s2230Top == null) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        var top = level.getBlockState(s2230Top);
        if (top.is(net.minecraft.tags.BlockTags.DIRT) && !level.getBlockState(s2230Top.below()).canBeReplaced()) { pass(stage, t, "the face of his cover's column back to " + top.getBlock().getName().getString() + ", " + level.getBlockState(s2230Top.below()).getBlock().getName().getString() + " under it (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 60) check(false, "60 s and " + top.getBlock().getName().getString() + " at the face of his grass yard at " + s2230Top.toShortString() + ", " + com.claudemod.director.BaseYard.craters(c).size() + " on his list; tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    private static final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> s2231Yard = new java.util.HashMap<>(); private static net.minecraft.world.entity.monster.Skeleton s2231Skel;
    /** Stage 2231 (rehearsal s1-2812 12-17, 15:28:31-35: a skeleton by his house, him 10 off his door: "escape: out of the shooters' sight at 399, 71, -261", then "cover from a skeleton: two down and a lid" dug into his yard): his house, him 8 out in front of its door with no weapon and blocks on him, a skeleton 12 further out on him. His house is his cover: in by his door, his yard as it was. */
    static boolean st2231(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48800, 140, 41000);
        if (t[0] % 20 != 0 || t[0] < 12) s215Tick(t, c, level, mock, o); // (its mob sweep spares his skeleton)
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            var f = hb.facing; BlockPos d = hb.doorCell(), at = d.relative(f, 8), sk = d.relative(f, 20);
            s2231Yard.clear(); for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -3, -6), at.offset(6, 4, 6))) if (!hb.touches(q)) s2231Yard.put(q.immutable(), level.getBlockState(q).getBlock());
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.setHealth(20);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear();
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, f.toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2231Skel = net.minecraft.world.entity.EntityType.SKELETON.create(level); s2231Skel.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW)); s2231Skel.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); // (the helmet: no burning by day)
            s2231Skel.moveTo(sk.getX() + 0.5, sk.getY(), sk.getZ() + 0.5, f.getOpposite().toYRot(), 0f); level.addFreshEntity(s2231Skel); s2231Skel.setTarget(c);
            ClaudeMod.LOGGER.info("[Claude test] stage 2231: {} facing {}, door {}, him at {} unarmed with 32 cobblestone, a skeleton at {}", hb, f.getName(), d.toShortString(), at.toShortString(), sk.toShortString());
            return true;
        }
        if (t[0] < 12 || s2231Skel == null || t[0] % 5 != 0) return true;
        c.setHealth(Math.max(c.getHealth(), 12)); if (s2231Skel.isAlive()) s2231Skel.setTarget(c); // (his life is not the question here)
        for (var e : s2231Yard.entrySet()) if (level.getBlockState(e.getKey()).getBlock() != e.getValue()) { s2231Skel.discard(); check(false, "his yard's " + e.getValue().getName().getString() + " at " + e.getKey().toShortString() + " is " + level.getBlockState(e.getKey()).getBlock().getName().getString() + " now: cover made in his yard with his house right there (him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + "); last: " + c.lastSkillLine); return true; }
        if (c.house != null && c.house.roleAt(c.blockPosition()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR) { s2231Skel.discard(); pass(stage, t, "in his house at " + c.blockPosition().toShortString() + " from the skeleton, his yard as it was (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 25) { s2231Skel.discard(); check(false, "25 s and not in his house: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine); }
        return true;
    }

    private static net.minecraft.world.entity.monster.Creeper s2659Cr; private static int s2659Pillar;
    /** Stage 2659 (D2D 12-18, rehearsal s1-2a37 on 2a37adc3, wip/reh-s1-2a37.log 06:36:17-45: at night in his yard, 4 from his door, armor 6, no shield: "creeper 6 blocks off, no tunnel to shut it out of: 3 up out of its reach" twice, a nerd pole in his yard each time, the second's cobble left floating). His house, him 4 out in front of its door at night with a diamond sword and no shield, his bare creeper record as read live (blasted in 4 of 19, 20.3 HP), a creeper 6 further out after him: in by his door, no pillar in his yard. */
    static boolean st2659(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49000, 140, 41000);
        if (t[0] % 20 != 0 || t[0] < 12) s215Tick(t, c, level, mock, o); // (its mob sweep spares his creeper)
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(48, 30, 48))) m.discard();
            var f = hb.facing; BlockPos d = hb.doorCell(), at = d.relative(f, 4), cr = d.relative(f, 10);
            c.getInventory().clearContent(); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.DIAMOND_SWORD)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.setHealth(20); c.getFoodData().setFoodLevel(20);
            com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); com.claudemod.entity.life.CombatLog.blastsForTest(c, false, 19, 4, 20.3); com.claudemod.entity.life.CombatLog.hitsForTest(c, "creeper|bare", 5, 83); /* (his record as the rehearsal read it) */
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); level.setDayTime(18000);
            c.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, f.toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2659Cr = net.minecraft.world.entity.EntityType.CREEPER.create(level); s2659Cr.moveTo(cr.getX() + 0.5, cr.getY(), cr.getZ() + 0.5, f.getOpposite().toYRot(), 0f); s2659Cr.setNoAi(true); s2659Cr.setPersistenceRequired(); level.addFreshEntity(s2659Cr); s2659Cr.setTarget(c); com.claudemod.entity.life.Perception.felt(c, s2659Cr); s2659Pillar = 0;
            ClaudeMod.LOGGER.info("[Claude test] stage 2659: {} facing {}, door {}, him at {} at night, a creeper at {}", hb, f.getName(), d.toShortString(), at.toShortString(), cr.toShortString());
            return true;
        }
        if (t[0] < 12 || s2659Cr == null) return true;
        c.setHealth(Math.max(c.getHealth(), 12)); if (s2659Cr.isAlive()) { s2659Cr.setTarget(c); if (t[0] % 10 == 0) com.claudemod.entity.life.Perception.felt(c, s2659Cr); }
        if (c.currentTask instanceof com.claudemod.entity.life.Task.Pillar) s2659Pillar++;
        boolean in = c.house != null && c.house.roleAt(c.blockPosition()) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR;
        if (!in && s2659Pillar == 0 && t[0] < 20 * 15) return true;
        String how = (in ? "in his house at " + c.blockPosition().toShortString() : "not in his house, at " + c.blockPosition().toShortString()) + ", " + (s2659Pillar > 0 ? "a pillar up in his yard (" + s2659Pillar + " ticks of it)" : "no pillar") + " (" + t[0] + " ticks), doing " + c.currentTask;
        s2659Cr.discard(); s2659Cr = null; com.claudemod.entity.life.CombatLog.forgetRecordsForTest(c); level.setDayTime(6000); c.tasks.clear(); c.currentTask = null; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(s2659Pillar == 0, "a creeper 6 off in his yard at night, his house 4 behind him: up a pillar in his yard: " + how);
        check(in, "15 s with a creeper after him in his yard and not in his house: " + how);
        pass(stage, t, how); return true;
    }

    // ---- stage 2229 (rehearsal s1-5c1c 12-17) ----
    private static final java.util.List<BlockPos> s2229Holes = new java.util.ArrayList<>(); private static int s2229Ex;
    /** Stage 2229 (rehearsal s1-5c1c 12-17, 13:31:14-13:34:20: off for salmon with no meal on him, hunger 18 down to 6, "yard.dirt ... ~14 s" and "yard.leaving ... fill them now ~32 s" 5 times over, each round priced alone, his food trip put off ~3 min): his house, 3 holes by its wall, dirt on him and no food, hunger 10, by day; his walk off 30 out. The fill is priced against his way to food: he goes, the holes left for when he's back. */
    static boolean st2229(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48600, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); s2229Ex = b[2]; int gy = o.getY() - 1;
            for (int x = o.getX() + 31; x <= b[2] + 36; x++) for (int z = o.getZ() - 3; z <= o.getZ() + 3; z++) { level.setBlock(new BlockPos(x, gy, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16); for (int y = gy - 3; y < gy; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = gy + 1; y <= gy + 4; y++) level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way on out past the platform)
            s2229Holes.clear(); for (int z = o.getZ() - 2; z <= o.getZ() + 2; z += 2) { BlockPos q = new BlockPos(b[0] - 2, gy, z); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2229Holes.add(q); } // (3 holes 2 off his west wall, his walk goes east)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 16)); // (dirt to fill them, no meal)
            c.getFoodData().setFoodLevel(10); c.getFoodData().setSaturation(0f); c.setHealth(20);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.commandActive = false;
            c.teleportTo(level, b[2] + 2.5, o.getY(), o.getZ() + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(new BlockPos(b[2] + 34, o.getY(), o.getZ()), 1.5));
            ClaudeMod.LOGGER.info("[Claude test] stage 2229: {}, holes {}, him at {} hunger 10 no food, off to {}", hb, s2229Holes, c.blockPosition().toShortString(), new BlockPos(b[2] + 34, o.getY(), o.getZ()).toShortString());
            return true;
        }
        if (t[0] < 12 || s2229Holes.isEmpty() || t[0] % 5 != 0) return true;
        int open = 0; for (BlockPos q : s2229Holes) if (level.getBlockState(q).canBeReplaced()) open++;
        if (c.getBlockX() >= s2229Ex + 20) { check(open == s2229Holes.size(), (s2229Holes.size() - open) + " of the 3 holes by his house filled before his way to food (hunger " + c.getFoodData().getFoodLevel() + ", no meal on him): the fill not priced against what it put off"); pass(stage, t, "off for his food at once, the 3 holes by his house left for when he's back, him at " + c.blockPosition().toShortString() + " (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 30) check(false, "30 s and not off: him at " + c.blockPosition().toShortString() + ", " + open + " of 3 holes open, tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stage 2228 (rehearsal s1-5c1c 12-17) ----
    private static final java.util.Set<BlockPos> s2228Cells = new java.util.HashSet<>(); private static BlockPos s2228Blast;
    /** Stage 2228 (rehearsal s1-5c1c 12-17, 13:40:46: a creeper's blast in his night fight by his way down to portal #7 at 537, -18, -213, a crater at 539-543, 68-69, -211..-214, on no list, left; the user 12-15: his portal is part of his base): grass ground, his portal 20 under it, a creeper's crater 6 off its column, him with cobblestone and no dirt walking past it by day. He fills it on his way, his walk on after. */
    static boolean st2228(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48500, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            basePlatform(level, o, 24);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -24, -24), o.offset(24, -4, 24))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            c.house = null; c.mineSpine.clear(); com.claudemod.director.BaseYard.craters(c).clear();
            var pm = com.claudemod.entity.life.PortalMap.net(c).portals; pm.clear(); var pt = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, o.offset(0, -20, 0), "him", "lit"); // (his portal down there, on his map: its way down comes up by its column)
            s2228Blast = o.offset(4, 0, 4); java.util.Map<BlockPos, Boolean> was = new java.util.HashMap<>(); for (BlockPos q : BlockPos.betweenClosed(s2228Blast.offset(-5, -5, -5), s2228Blast.offset(5, 0, 5))) was.put(q.immutable(), !level.getBlockState(q).isAir());
            var cr = net.minecraft.world.entity.EntityType.CREEPER.create(level); cr.moveTo(s2228Blast.getX() + 0.5, s2228Blast.getY(), s2228Blast.getZ() + 0.5, 0f, 0f); level.explode(cr, s2228Blast.getX() + 0.5, s2228Blast.getY(), s2228Blast.getZ() + 0.5, 3.0f, net.minecraft.world.level.Level.ExplosionInteraction.MOB); // (a creeper's blast where it stood)
            s2228Cells.clear(); for (var e : was.entrySet()) if (e.getValue() && level.getBlockState(e.getKey()).isAir()) s2228Cells.add(e.getKey());
            check(s2228Cells.size() >= 10, "setup: the blast opened " + s2228Cells.size() + " cell(s)");
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) e.discard();
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.setHealth(20);
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); // (cobble and no dirt, as he was)
            c.teleportTo(level, o.getX() - 13.5, o.getY(), o.getZ() + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(o.offset(18, 0, -4), 1.5));
            ClaudeMod.LOGGER.info("[Claude test] stage 2228: his portal #{} at {}, a crater of {} cell(s) at {}, him at {} walking past it to {}", pt.id, pt.at.toShortString(), s2228Cells.size(), s2228Blast.toShortString(), c.blockPosition().toShortString(), o.offset(18, 0, -4).toShortString());
            return true;
        }
        if (t[0] < 12 || s2228Blast == null || t[0] % 10 != 0) return true;
        java.util.List<BlockPos> open = new java.util.ArrayList<>(); for (BlockPos q : s2228Cells) if (level.getBlockState(q).canBeReplaced()) open.add(q);
        if (open.isEmpty()) { pass(stage, t, "the crater by his portal's column filled passing by (" + s2228Cells.size() + " cells, top " + level.getBlockState(s2228Blast.below()).getBlock().getName().getString() + "), him at " + c.blockPosition().toShortString() + " (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 60) check(false, "60 s and " + open.size() + " of the crater's " + s2228Cells.size() + " cells open by his portal (" + open.stream().limit(4).map(BlockPos::toShortString).toList() + "), " + com.claudemod.director.BaseYard.craters(c).size() + " on his list; him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stage 2227 (rehearsal s1-5c1c 12-17) ----
    private static BlockPos s2227Spot; private static int s2227Ex; private static final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> s2227Yard = new java.util.HashMap<>();
    /** Stage 2227 (rehearsal s1-5c1c 12-17, 13:34:23: off from his yard to fish at 326, 58, -207, 70 off and under a tree, his walk 10 ticks old: "getting down: cutting a step down north" into his yard beside the open step west, then a staircase cut down the sand bank 4 north of his house, 375-381, 62-67, -245/-246, never filled): his house on the platform, east of it a bank of 1-block steps down 6 to flat ground, a spot under a roof 36 out and 6 lower, a mine of his on record far off. He walks down the bank, his yard's ground as it was. */
    static boolean st2227(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48300, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int[] b = hb.box(); int ex = b[2]; s2227Ex = ex; s2227Spot = new BlockPos(ex + 38, o.getY() - 6, o.getZ());
            for (int x = ex + 4; x <= s2227Spot.getX() + 4; x++) { int top = o.getY() - 1 - Math.min(6, x - ex - 3), zr = x <= o.getX() + 30 ? 30 : 6; // (one block down a column, 6 down in all, then flat out to the spot)
                for (int z = o.getZ() - zr; z <= o.getZ() + zr; z++) { for (int y = o.getY() - 10; y <= o.getY() + 14; y++) level.setBlock(new BlockPos(x, y, z), (y > top ? Blocks.AIR : y == top ? Blocks.GRASS_BLOCK : y >= top - 2 ? Blocks.DIRT : Blocks.STONE).defaultBlockState(), 2 | 16); } }
            for (BlockPos q : BlockPos.betweenClosed(s2227Spot.offset(-1, 5, -1), s2227Spot.offset(1, 5, 1))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (under cover, 5 down from the top of its column: his route's "the spot under cover", no legs over the land, the walker's alone, as the run's fishing water)
            s2227Yard.clear(); for (BlockPos q : BlockPos.betweenClosed(ex - 2, o.getY() - 8, o.getZ() - 12, ex + 12, o.getY() - 1, o.getZ() + 12)) { var s = level.getBlockState(q); if (!s.isAir() && !hb.touches(q)) s2227Yard.put(q.immutable(), s.getBlock()); }
            c.mineSpine.clear(); c.mineSpine.add(o.offset(-28, -30, -28)); // (a mine of his on record, far from him and from the spot)
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            c.teleportTo(level, ex + 3.5, o.getY(), o.getZ() + 0.5, -90f, 10f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(s2227Spot, 3.0));
            ClaudeMod.LOGGER.info("[Claude test] stage 2227: {} east wall x {}, the bank x {}..{} down to y {}, his spot {} under a roof, him at {}", hb, ex, ex + 4, ex + 9, o.getY() - 6, s2227Spot.toShortString(), c.blockPosition().toShortString());
            return true;
        }
        if (t[0] < 12 || s2227Spot == null || t[0] % 5 != 0) return true;
        for (var e : s2227Yard.entrySet()) if (level.getBlockState(e.getKey()).getBlock() != e.getValue()) { c.mineSpine.clear(); check(false, "his yard's " + e.getValue().getName().getString() + " at " + e.getKey().toShortString() + " is " + level.getBlockState(e.getKey()).getBlock().getName().getString() + " now: dug on his way down the bank (him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + "); last: " + c.lastSkillLine); return true; }
        if (c.getBlockX() >= s2227Ex + 14 && c.getBlockY() <= s2227Spot.getY() + 1) { c.mineSpine.clear(); pass(stage, t, "down the bank and out of his yard at " + c.blockPosition().toShortString() + " on his way to " + s2227Spot.toShortString() + ", his yard's ground as it was (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 30) { c.mineSpine.clear(); check(false, "30 s and not down the bank: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine); }
        return true;
    }

    // ---- stages 2219, 2226 (rehearsal s1-904b 12-17) ----
    private static final java.util.List<BlockPos> s2219Cells = new java.util.ArrayList<>(); private static int s2219Far; private static BlockPos s2219Chest;
    /** Stage 2219 (rehearsal s1-904b 12-17: two creepers blew craters 10 and 15 off his house, 49 and 41 blocks; 57 dirt in his chest 5 off his door, 1 dirt and 34 cobblestone on him; his yard's holes filled with cobblestone, a patch in his grass yard): his house on its grass yard, two creeper blasts 8 and 16 out of his door, his chest in his house holding 64 dirt, him with 1 dirt and 64 cobblestone, calm by day. Both craters go on his list, the far one's cells past 12 too, and his yard's tidy fills them all, dirt from his chest, their top layer dirt. */
    static boolean st2219(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48100, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; var f = hb.facing; BlockPos d = hb.doorCell();
            s2219Chest = null; for (BlockPos q : hb.chestCells()) if (level.getBlockState(q).is(Blocks.CHEST)) { s2219Chest = q; break; }
            check(s2219Chest != null && level.getBlockEntity(s2219Chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity, "setup: no chest in his house"); if (s2219Chest == null) return true;
            if (level.getBlockEntity(s2219Chest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) box.setItem(0, new ItemStack(Items.DIRT, 64));
            com.claudemod.entity.life.ChestLedger.look(c, level, s2219Chest);
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIRT, 1)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
            s2219Cells.clear(); com.claudemod.director.BaseYard.craters(c).clear();
            for (int k : new int[] {8, 16}) { BlockPos at = d.relative(f, k); var cr = net.minecraft.world.entity.EntityType.CREEPER.create(level); cr.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f); level.explode(cr, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 3.0f, net.minecraft.world.level.Level.ExplosionInteraction.MOB); } // (a creeper's blast where it stood, as it goes off)
            s2219Cells.addAll(com.claudemod.director.BaseYard.craters(c).keySet()); s2219Far = 0; for (BlockPos q : s2219Cells) if (hb.offBox(q) > 12) s2219Far++;
            check(s2219Cells.size() >= 10 && s2219Far > 0, "setup: the blasts put " + s2219Cells.size() + " cell(s) on his list, " + s2219Far + " past 12 off his house");
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40))) e.discard(); // (the blasts' drops: his chest's dirt is what he has to fill with)
            c.setHealth(20);
            ClaudeMod.LOGGER.info("[Claude test] stage 2219: {} facing {}, door {}; {} crater cell(s) on his list, {} past 12 off; chest {} with 64 dirt", hb, f.getName(), d.toShortString(), s2219Cells.size(), s2219Far, s2219Chest.toShortString());
            return true;
        }
        if (t[0] < 20 || c.house == null || s2219Chest == null) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        s215Intact(level, c, "2219");
        java.util.List<BlockPos> open = new java.util.ArrayList<>(), cob = new java.util.ArrayList<>();
        for (BlockPos q : s2219Cells) { var s = level.getBlockState(q); if (s.canBeReplaced()) open.add(q); else if (!s2219Cells.contains(q.above()) && !s.is(net.minecraft.tags.BlockTags.DIRT)) cob.add(q); }
        if (open.isEmpty()) { check(cob.isEmpty(), "his craters filled with " + cob.size() + " top cell(s) not dirt in his grass yard: " + cob.stream().limit(4).map(q -> q.toShortString() + " " + level.getBlockState(q).getBlock().getName().getString()).toList()); pass(stage, t, "both craters on his list (" + s2219Cells.size() + " cells, " + s2219Far + " past 12 off his house) and filled by his yard's tidy, dirt from his chest, their top dirt (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 240) check(false, "4 min and " + open.size() + " of his " + s2219Cells.size() + " crater cells open (" + open.stream().limit(4).map(BlockPos::toShortString).toList() + "), " + s215Count(level, java.util.List.of(s2219Chest), Items.DIRT) + " dirt in his chest, " + c.inventory.count(s -> s.is(Items.DIRT)) + " on him; tasks " + c.tasks.size() + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    private static BlockPos s2226Step; private static final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> s2226Was = new java.util.HashMap<>();
    /** Stage 2226 (rehearsal s1-904b 12-17, 10:21:42: his step out of his door at 389, 68, -258, a cobblestone of his over a 3-deep drop, its take-up from inside his house at 388, 69, -255: his wall, then his door "in the way", refused by his house's guard 3 times in 1 s, TRIP, written off and left standing): his house stands, the cell in front of its door open 4 deep with a cobblestone as its top, him in his room 2 in from his door and 1 aside, its take-up queued. He takes it up from where he sees it, his house as it was. */
    static boolean st2226(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48200, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell(), q = d.relative(f);
            check(!hb.touches(q) && !hb.touches(q.below()), "setup: the cell in front of his door is his house's");
            s2226Step = q.below().immutable(); level.setBlock(s2226Step, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); for (int k = 2; k <= 4; k++) level.setBlock(q.below(k), Blocks.AIR.defaultBlockState(), 2 | 16);
            s2226Was.clear(); for (var e : hb.plan().entrySet()) if (!e.getValue().isAir()) s2226Was.put(e.getKey(), e.getValue().getBlock());
            com.claudemod.entity.life.WatchBuild.forgetWorldSide(c); // (as a launch on his saved world, the rehearsal's: his house known to his house's guard, not to the build watcher's memory of a build he finished)
            BlockPos in = null; var ld = side; for (var s0 : new net.minecraft.core.Direction[] {side.getOpposite(), side}) { BlockPos k = d.relative(f.getOpposite(), 2).relative(s0); if (in == null && hb.roleAt(k) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR && level.getBlockState(k).isAir() && level.getBlockState(k.above()).isAir()) { in = k; ld = s0; } } // (2 in, 1 aside, 0.2 off his cell's middle away from the door: his eye's line to his step crosses his wall beside the door, as s1-904b's did, not the shut door's thin leaf onto the floor under it)
            check(in != null, "setup: no room cell 2 in from his door"); if (in == null) return true;
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            c.teleportTo(level, in.getX() + 0.5 + ld.getStepX() * 0.2, in.getY(), in.getZ() + 0.5 + ld.getStepZ() * 0.2, f.toYRot(), 20f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.Break(s2226Step)); c.tasks.add(new Task.Pickup(20));
            ClaudeMod.LOGGER.info("[Claude test] stage 2226: {} facing {}, door {}, his step {} over a drop of 3, him at {}", hb, f.getName(), d.toShortString(), s2226Step.toShortString(), in.toShortString());
            return true;
        }
        if (t[0] < 12 || s2226Step == null || t[0] % 5 != 0) return true;
        for (var e : s2226Was.entrySet()) if (level.getBlockState(e.getKey()).getBlock() != e.getValue()) { check(false, "his house's " + e.getValue().getName().getString() + " at " + e.getKey().toShortString() + " is " + level.getBlockState(e.getKey()).getBlock().getName().getString() + " now: the take-up of his step went through his house (tasks " + c.tasks + ")"); return true; }
        if (!level.getBlockState(s2226Step).is(Blocks.COBBLESTONE)) { pass(stage, t, "his step out of his door at " + s2226Step.toShortString() + " taken up from " + c.blockPosition().toShortString() + ", his walls and door as they were (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 40) check(false, "40 s and his step at " + s2226Step.toShortString() + " still stands: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    static boolean st2175(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47200, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.playerGoal = ""; c.lastStep = null; c.lastSkillLine = null; for (var it : new net.minecraft.world.item.Item[] {Items.STONE_SHOVEL, Items.STONE_PICKAXE}) c.getInventory().add(new ItemStack(it)); c.getInventory().add(new ItemStack(Items.DIRT, 16));
            var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell(), a = d.relative(f, 5).relative(side, -2), b = d.relative(f, 5).relative(side, 2);
            java.util.List<BlockPos> mound = new java.util.ArrayList<>(); for (int k = -3; k <= 3; k++) for (int y = 0; y < 2; y++) { BlockPos q = d.relative(f, 5 + k).above(y); level.setBlock(q, Blocks.DIRT.defaultBlockState(), 2 | 16); mound.add(q); } // (across his way from a to b, its ends open)
            var plan = com.claudemod.entity.nav.ActionPath.plan(c, level, a, b, 0.9, true, 6000, com.claudemod.entity.nav.ActionPath.Mode.MAY_DIG, null, c.tickCount);
            check(plan != null, "no way at all from " + a.toShortString() + " to " + b.toShortString());
            if (plan != null) check(plan.digs() == 0, "his walk across his yard from " + a.toShortString() + " to " + b.toShortString() + " digs " + plan.digs() + " block(s) of his yard (a way round it: " + plan.walks() + " walks in the plan): " + plan.acts().stream().filter(x -> x instanceof com.claudemod.entity.nav.ActionPath.Act.Dig).limit(3).toList());
            ClaudeMod.LOGGER.info("[Claude test] stage 2175: the walk across his yard: {}", plan == null ? "none" : plan.digs() + " dig(s), " + plan.puts() + " put(s), " + plan.walks() + " walk(s)");
            for (BlockPos q : mound) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            s2175Seen = false; s2175Dug = d.relative(f, 2).below(); c.tasks.add(new Task.Break(s2175Dug)); c.tasks.add(new Task.Pickup(40));
            return true;
        }
        if (t[0] < 20 || c.house == null) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        boolean open = level.getBlockState(s2175Dug).getCollisionShape(level, s2175Dug).isEmpty();
        if (open && !s2175Seen) { s2175Seen = true; check(com.claudemod.director.BaseYard.craters(c).containsKey(s2175Dug), "the ground he dug in his yard at " + s2175Dug.toShortString() + " isn't on his list to fill back"); }
        if (s2175Seen && !open && idle) { pass(stage, t, "his walk round the mound in his yard, no digs; the block he dug two out of his door on his list and filled back by his upkeep (" + t[0] + " ticks)"); return true; }
        if (t[0] > 20 * 120) check(false, "2 min and the cell he dug two out of his door at " + s2175Dug.toShortString() + " is " + (open ? "open (" + (com.claudemod.director.BaseYard.craters(c).containsKey(s2175Dug) ? "on his list" : "not on his list") + ")" : "filled") + "; tasks " + c.tasks.size() + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    /** Stage 2176 (practice copy 14:34:23-26 12-15: his way out bent through his roof at 382,73,-252, and its put-back, the roof's spruce stair, "gave up ... where he stands: never a block under himself", dropped for good: a hole in his roof): his house stands, a stair of its back slope's second course gone, him on the stair below it with his body over its cell, its put-back queued, then his walk on along the roof. The stair goes back in after his next step. */
    static boolean st2176(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47300, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            var plan = hb.plan(); BlockPos ctr = hb.centre(); s2176R = null; net.minecraft.core.Direction back = null; // (a stair on a slope's second course from its eave, whichever way his roof's slopes face)
            for (var e : plan.entrySet()) { BlockPos r = e.getKey(); if (!(e.getValue().getBlock() instanceof net.minecraft.world.level.block.StairBlock) || hb.roleAt(r) != com.claudemod.entity.life.HouseBlueprint.Role.ROOF) continue;
                for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos n = r.relative(d); var below = plan.get(n.below());
                    if (below == null || !(below.getBlock() instanceof net.minecraft.world.level.block.StairBlock) || plan.containsKey(n) || plan.containsKey(n.above()) || plan.get(r.relative(d, 2).below(2)) == null) continue; // (the stair under him, the eave's below that)
                    boolean walk = true; for (int s0 : new int[] {2, -2}) { var qb = plan.get(n.relative(d.getClockWise(), s0).below()); if (qb == null || !(qb.getBlock() instanceof net.minecraft.world.level.block.StairBlock)) walk = false; } if (!walk) continue; // (his walk on along the roof: stairs under it)
                    if (s2176R == null || Math.abs(r.getX() - ctr.getX()) + Math.abs(r.getZ() - ctr.getZ()) < Math.abs(s2176R.getX() - ctr.getX()) + Math.abs(s2176R.getZ() - ctr.getZ())) { s2176R = r.immutable(); back = d; } } }
            check(s2176R != null, "setup: no stair on the second course of a slope of his roof"); if (s2176R == null) return true;
            var side = back.getClockWise();
            BlockPos r = s2176R, n = r.relative(back); var want = plan.get(r); var item = want.getBlock().asItem();
            level.setBlock(r, Blocks.AIR.defaultBlockState(), 2 | 16); c.getInventory().add(new ItemStack(item, 4)); c.playerGoal = "";
            c.teleportTo(level, n.getX() + 0.5 - back.getStepX() * 0.25, n.getY(), n.getZ() + 0.5 - back.getStepZ() * 0.25, back.toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c); // (his body over the edge of its cell, as live)
            c.tasks.clear(); c.tasks.add(new Task.Place(r, item, null, want)); c.tasks.add(new Task.GoTo(n.relative(side, 2), 0.6));
            ClaudeMod.LOGGER.info("[Claude test] stage 2176: his roof's stair at {} gone, him at {} (box {}), its put-back then a walk to {}", r.toShortString(), c.position(), c.getBoundingBox(), n.relative(side, 2).toShortString());
            return true;
        }
        if (t[0] < 12 || s2176R == null || t[0] % 10 != 0) return true;
        boolean in = level.getBlockState(s2176R).getBlock() instanceof net.minecraft.world.level.block.StairBlock;
        if (in) { pass(stage, t, "his roof's stair at " + s2176R.toShortString() + " back in after his step off its cell (" + t[0] + " ticks)"); c.tasks.clear(); return true; }
        if (t[0] > 20 * 40) check(false, "40 s and the stair he stood over at " + s2176R.toShortString() + " isn't back in his roof: " + level.getBlockState(s2176R).getBlock().getName().getString() + "; tasks " + c.tasks + " now " + c.currentTask);
        return true;
    }
    private static BlockPos s2176R;
    /** Stage 2177 (practice copy 14:34:24-25 12-15: "cobblestone at 382, 70, -252 is in a cell of one of his builds ... not booked as temporary"; World 21's save has landings of his mine in his house's room over his chests, 383,70,-252 among them, and the cobble of his climb beside it read as a patch of his mine and stayed): his house stands with a landing of his mine recorded in its room over a chest, as World 21's save has; he puts cobble in the room's air beside it. It goes on his ledger as temporary. */
    static boolean st2177(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47400, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] != 10) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        BlockPos land = null, put = null;
        for (BlockPos ch : hb.chestCells()) { BlockPos a = ch.above(); if (hb.roleAt(a) != com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR) continue;
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = a.relative(d); if (hb.roleAt(q) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR && level.getBlockState(q).isAir() && level.getBlockState(q.below()).isAir()) { land = a; put = q; break; } }
            if (put != null) break; }
        check(put != null, "setup: no room air beside the air over a chest of his house"); if (put == null) return true;
        c.landingCells.add(land);
        level.setBlock(put, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, put, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState());
        var e = com.claudemod.entity.life.TempLedger.entry(c, put);
        check(e != null, "his cobble at " + put.toShortString() + " in his house's room, a landing of his mine recorded beside it at " + land.toShortString() + ", isn't on his ledger: it stays for good, as the practice copy's climb out to his roof did");
        if (e != null) pass(stage, t, "his cobble in his house's room at " + put.toShortString() + " on his ledger as " + e.why + ", the mine's landing beside it at " + land.toShortString() + " or not");
        c.landingCells.remove(land); level.setBlock(put, Blocks.AIR.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.book(c).remove(put);
        return true;
    }
    /** Stage 2178 (World 21 12-14 09:00:13: "done: 15 obsidian on me", then at once "build_portal here -> the frame from my obsidian, 14 to set at 537, -18, -213", 160 off his house and 86 down, and enter_portal took 39 min that afternoon to find the way down to it; the user 12-15: "yeah it should be part of his base"): his house stands; him 170 off it on a dragon run with the frame's obsidian, flint and steel and a diamond pick, no pile of his anywhere. build_portal: home with the obsidian, priced; no frame set where he stands. */
    static boolean st2178(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47500, 140, 41000), far = o.offset(170, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] != 20) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        basePlatform(level, far, 14); com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.director.ClaudeLife.obsTestReset(c); c.playerGoal = "beat the ender dragon";
        c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
        c.getInventory().add(new ItemStack(Items.OBSIDIAN, 10)); c.getInventory().add(new ItemStack(Items.FLINT_AND_STEEL)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE));
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "build_portal", "", 1);
        boolean here = c.tasks.stream().anyMatch(k -> k instanceof Task.Place pl && pl.item() == Items.OBSIDIAN && pl.pos().distSqr(far) < 20 * 20);
        boolean home = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(hb.outside()) <= 4 * 4) && c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal"));
        check(!here, "his frame set where he stands, 170 off his house: " + r);
        check(home, "no walk home with the frame's obsidian, 170 off his house: \"" + r + "\"; tasks " + c.tasks + ", queue " + c.skillQueue);
        if (!here && home) pass(stage, t, "the frame's obsidian on him 170 off his house: home with it, priced (\"" + r + "\")");
        c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.obsTestReset(c);
        return true;
    }
    /** A lit portal of 2 by 3 at `at` (its lowest west cell), along x, in its obsidian frame, on a floor of stone with room round it. */
    /** Stages 2257-2259, 2290 (rehearsals 12-18: "portal.base" never once priced. BaseYard.portalFirst returned before it on "no diamond pick for its obsidian, nor 3 diamonds for one" (s1-fdc4, s1-ca26) or on "the lava for one at his base is by #7 itself ...: by #7 now, its obsidian on a trip through it" (s1-ffd4, s1-d195, s1-9b6d), a promise nothing kept; his walks from his house into #7 took 297-358 s (791 s once), 3-25 HP each; the user 12-15: break the one down there, build one up top). World 21's shape: his house, #7 148 east and 45 south of it (his house 389,-258, #7 537,-213), #8 in the Nether 9 east and 2 north of his house's own eighth (58,-34 against 48.6,-32.2: a portal at his house links to #8, vanilla's 16), the lava lake by #7 and none by his house, his things in a pile in the Nether on a dragon run. */
    private static final java.util.List<String> s2257Said = new java.util.concurrent.CopyOnWriteArrayList<>(); private static boolean s2257Tap, s2257On;
    private static boolean s2257NoRoad; private static com.claudemod.entity.life.PortalMap.Portal s2257P7, s2257P8; private static com.claudemod.entity.life.HouseBlueprint s2257Hb; private static BlockPos s2257Far; private static int s2257T;
    private static void s2257Tap() { if (s2257Tap) return; s2257Tap = true;
        var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
        var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2257", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2257On) return; String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude decide] portal.base") || m.contains("(BaseYard.portalFirst)") || m.contains("(BaseYard.cameOut)") || m.startsWith("[Claude skill] build_portal") || m.contains("(BaseYard.portalPending)") || m.startsWith("[Claude blockage]") || m.startsWith("[Claude owner]") || m.contains("made one")) s2257Said.add(m); } };
        app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
    private static String s2257Line(String start) { for (String m : s2257Said) if (m.startsWith(start)) return m; return null; }
    private static int s2257Priced(String line, String option) { var m = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(option) + "[^~;]*~(\\d+) s").matcher(line == null ? "" : line); return m.find() ? Integer.parseInt(m.group(1)) : -1; }
    private static String s2257Picked(String line) { return line == null ? "nothing asked" : line.substring(line.lastIndexOf(": ") + 2).replace(" (Decide.choose)", ""); }
    private static void s2257Tick(int[] t, ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o) {
        s215Tick(t, c, level, mock, o); BlockPos far = o.offset(148, 0, 45);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] == 1) { com.claudemod.entity.life.DeathLog.reset(c); s2257Tap(); s2257Said.clear(); s2257On = true; s2257T = 0; }
        c.nextPlanTick = c.tickCount + 20 * 600;
    }
    /** His house, #7 and #8 on record and linked, #7's frame (obsidian, 14 with its corners) with the lava lake by it and none by his house, his pile in the Nether, one walk of his timed from his house into #7 (d195's: 297 s, 4 HP) unless {@code timed} is false, a dragon run. */
    private static boolean s2257Setup(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o, boolean pickOn, boolean pickInPile, boolean timed) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s2257Hb = s216House(c, level, mock[0], o, "designed"); check(s2257Hb != null, "no house on the flat platform"); if (s2257Hb == null) return false;
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
        BlockPos far = o.offset(148, 0, 45); s2257Far = far;
        if (!s2257NoRoad) for (int k = 0; k <= 2; k++) { for (int z = 20; z <= 46; z++) { level.setBlock(o.offset(24 + k, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = 0; y <= 2; y++) level.setBlock(o.offset(24 + k, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } // (his way between #7 and his house, the land World 21 has: from his platform south, then east to #7)
            for (int x = 24; x <= 144; x++) { level.setBlock(o.offset(x, -1, 44 + k), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = 0; y <= 2; y++) level.setBlock(o.offset(x, y, 44 + k), Blocks.AIR.defaultBlockState(), 2 | 16); } }
        s2179Frame(level, far);
        for (BlockPos q : BlockPos.betweenClosed(far.offset(6, -3, -2), far.offset(11, -2, 2))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(far.offset(6, -1, -2), far.offset(11, 3, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (int x = 7; x <= 10; x++) for (int z = -1; z <= 1; z++) level.setBlock(far.offset(x, -2, z), Blocks.LAVA.defaultBlockState(), 2 | 16); // (the lake by #7: 12 sources)
        com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).add(far.offset(7, -2, -1));
        var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
        var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit");
        var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(o.getX(), 8) + 9, 70, Math.floorDiv(o.getZ(), 8) - 2), "him", "lit");
        p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true; s2257P7 = p7; s2257P8 = p8;
        BlockPos home = s2257Hb.outside(); if (timed) p7.trips.add(new double[] {297, 4, 16, home.getX(), home.getY(), home.getZ()});
        java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, Math.floorDiv(o.getX(), 8) + 40.5, 63, Math.floorDiv(o.getZ(), 8) + 30.5, st0);
        java.util.List<net.minecraft.world.entity.item.ItemEntity> pile = new java.util.ArrayList<>(java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS)))); if (pickInPile) pile.add(at.apply(new ItemStack(Items.DIAMOND_PICKAXE)));
        com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(Math.floorDiv(o.getX(), 8) + 40, 63, Math.floorDiv(o.getZ(), 8) + 30), pile);
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(pickOn ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(it);
        c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.attempts.counters.put("tripStashAt", c.tickCount);
        ClaudeMod.LOGGER.info("[Claude test] stage 2257 setup: his house by {}, #{} at {} ({} off), #{} at {} in the Nether, his pile {}, a diamond pick {}", home.toShortString(), p7.id, far.toShortString(), Math.round(Math.sqrt(far.distSqr(home))), p8.id, p8.at.toShortString(), pickInPile ? "with his diamond pick in it" : "of armor", pickOn ? "on him" : "not on him");
        return true;
    }
    private static void s2257End(ClaudeEntity c) { s2257On = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); }
    /** Stage 2257: his run sends him to #7 with a diamond pick on him and the lava only by #7 (s1-ffd4, s1-d195, s1-9b6d): the portal at his base priced, #7's frame taken on his way back the pick, as the user said 12-15. */
    static boolean st2257(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(54000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 10 != 0) return true;
        String d = s2257Line("[Claude decide] portal.base"), why = s2257Line("[Claude life] his portal #");
        if (d != null) { boolean frame = s2257Picked(d).contains("frame"); int fr = s2257Priced(d, "frame"), keep = s2257Priced(d, "go by #");
            check(frame && fr > 0 && keep > fr, "his portal at his base priced, not taken from #7's frame on his way back: " + d); if (frame) pass(stage, t, "his base portal priced on his way to #7: " + s2257Picked(d) + " ~" + fr + " s against going by #7 ~" + keep + " s (" + (t[0] - s2257T) / 20 + " s)"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 30) { check(false, "30 s on his way to #7 and his portal at his base never priced: " + (why == null ? "no line" : why)); s2257End(c); }
        return true;
    }
    /** Stage 2258: the step. The portal at his base priced at a calm moment home, he comes out of #8 at #7 with his diamond pick and flint and steel: #7's frame taken, home with it, the portal up at his base where it links to #8. */
    static boolean st2258(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(55000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); return true; }
        if (t[0] == 14) { BlockPos in = s2257Far; c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setPortalCooldown(); com.claudemod.entity.life.PortalMap.arrived(c); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 20 != 0) return true;
        BlockPos far = s2257Far; int standing = 0; for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) { boolean corner = (x == -1 || x == 2) && (y == -1 || y == 3), edge = x == -1 || x == 2 || y == -1 || y == 3; if (edge && !corner && level.getBlockState(far.offset(x, y, 0)).is(Blocks.OBSIDIAN)) standing++; }
        BlockPos centre = s2257Hb.centre(), lit = null; for (BlockPos q : BlockPos.betweenClosed(centre.offset(-24, -4, -24), centre.offset(24, 8, 24))) if (level.getBlockState(q).is(Blocks.NETHER_PORTAL)) { lit = q.immutable(); break; }
        if (lit != null) { double nx = lit.getX() / 8.0 - s2257P8.at.getX(), nz = lit.getZ() / 8.0 - s2257P8.at.getZ();
            check(Math.abs(nx) <= 16 && Math.abs(nz) <= 16, "his portal at his base at " + lit.toShortString() + " lands " + Math.round(Math.max(Math.abs(nx), Math.abs(nz))) + " off #" + s2257P8.id + " in the Nether: past vanilla's 16, a Nether portal of its own");
            pass(stage, t, "out at #7 with his pick: its frame taken (" + standing + " of its 10 left), home with it, his portal lit at his base at " + lit.toShortString() + ", " + Math.round(Math.max(Math.abs(nx), Math.abs(nz))) + " off #" + s2257P8.id + " in the Nether (" + (t[0] - s2257T) / 20 + " s)"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 200) { String d = s2257Line("[Claude decide] portal.base"), why = s2257Line("[Claude life] his portal #");
            check(false, "200 s out of #7 with his diamond pick and flint and steel: " + standing + " of #7's 10 frame blocks standing, no portal at his base; " + (d != null ? d : why != null ? why : "nothing said") + "; doing " + c.currentTask + ", step " + c.lastSkillLine); s2257End(c); }
        return true;
    }
    /** Stage 2259: his diamond pick lies in his pile in the Nether, the pile his run is going for (s1-fdc4, s1-ca26: "can't be had yet: no diamond pick"): his pick all the same, the portal at his base priced on his way back with it. */
    static boolean st2259(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(56000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, false, true, true)) return true; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 10 != 0) return true;
        String d = s2257Line("[Claude decide] portal.base"), why = s2257Line("[Claude life] his portal #");
        if (d != null) { boolean frame = s2257Picked(d).contains("frame"); check(frame && d.contains("pile"), "his diamond pick in his pile not counted for #7's frame: " + d); if (frame) pass(stage, t, "his pick in his pile counted: " + s2257Picked(d) + " ~" + s2257Priced(d, "frame") + " s against going by #7 ~" + s2257Priced(d, "go by #") + " s"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 30) { check(false, "30 s on his way to #7, his diamond pick in his pile, and his portal at his base never priced: " + (why == null ? "no line" : why)); s2257End(c); }
        return true;
    }
    /** Stage 2290: the walk into #7 priced from his own timed walk, one set off from 90 out of his house (s1-fdc4's 206 s from 553, 79, -243), not the estimate (~108 s a way in every rehearsal against 297-358 s walked). */
    static boolean st2290(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(57000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, false)) return true; BlockPos from = s2257Far.offset(-60, 0, -20); s2257P7.trips.add(new double[] {200, 9, 0, from.getX(), from.getY(), from.getZ()}); c.getInventory().add(new ItemStack(Items.OBSIDIAN, 10)); com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] != s2257T + 10) return true;
        String d = s2257Line("[Claude decide] portal.base"); int keep = s2257Priced(d, "go by #");
        check(d != null, "no portal.base line with 10 obsidian on him: " + s2257Said);
        if (d != null) { var m = java.util.regex.Pattern.compile("~(\\d+) s each way \\(([^)]*)").matcher(d); boolean ok = m.find() && Integer.parseInt(m.group(1)) >= 200 && d.contains(" timed ");
            check(ok, "the walk to #7 priced " + (m.find(0) ? "~" + m.group(1) + " s each way (" + m.group(2) + ")" : "?") + ", not from his walk into it timed from 90 out of his house (200 s, 9 HP, and his way to where it set off): " + d);
            if (ok) pass(stage, t, "his way to #7 priced from his own timed walk: ~" + m.group(1) + " s each way (" + m.group(2) + "), going by #7 ~" + keep + " s"); }
        s2257End(c); return true;
    }
    /** The arrival out of #7 (2258's): him into its portal cells, vanilla's cooldown on, PortalMap.arrived. */
    private static void s2291Out(ClaudeEntity c, ServerLevel level) { BlockPos in = s2257Far; c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.setPortalCooldown(); com.claudemod.entity.life.PortalMap.arrived(c); }
    /** A lit portal's cell within r of p, #7's own cells aside, or null. */
    private static BlockPos s2291Lit(ServerLevel level, BlockPos p, int r) { BlockPos f = s2257Far; for (BlockPos q : BlockPos.betweenClosed(p.offset(-r, -4, -r), p.offset(r, 8, r))) if (level.getBlockState(q).is(Blocks.NETHER_PORTAL) && !(q.getZ() == f.getZ() && q.getX() >= f.getX() && q.getX() <= f.getX() + 1 && q.getY() >= f.getY() && q.getY() <= f.getY() + 2)) return q.immutable(); return null; }
    /** Stage 2291 (rehearsal s1-ae67 on ae672ed3 12-18 19:56:28: out of #7 with its 10 obsidian, "portal site: 525, -18, -211 along east (13 blocks off ...)", the frame set at 526, -17, -211 down the cave by #7's old spot, ~175 from his house. ClaudeLife.portalHome went by his house's shell: World 21's is never whole (a design grown since he built it, shellStands false all run) and never marked built, so no house to carry it to). 2258 with his house a wall block short and not marked built: the step's own "at my base" takes him home, the portal up by his house inside #8's window. */
    static boolean st2291(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(58000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; s2257Hb.built = false; BlockPos w = null; for (var e : s2257Hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.WALL) { w = e.getKey(); break; } if (w != null) level.setBlock(w, Blocks.AIR.defaultBlockState(), 2 | 16);
            check(!s2257Hb.shellStands(level) && s2257Hb.shellMostly(level), "setup: his house not a block short of its shell"); com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); return true; }
        if (t[0] == 14) { s2291Out(c, level); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 20 != 0) return true;
        BlockPos home = s2257Hb.centre(), atHome = s2291Lit(level, home, 24), byFar = s2291Lit(level, s2257Far, 16);
        if (byFar != null) { check(false, "his portal set down by #7's old spot at " + byFar.toShortString() + ", " + Math.round(Math.sqrt(byFar.distSqr(home))) + " off his house, not at his base (" + (t[0] - s2257T) / 20 + " s out)"); s2257End(c); return true; }
        if (atHome != null) { double nx = atHome.getX() / 8.0 - s2257P8.at.getX(), nz = atHome.getZ() / 8.0 - s2257P8.at.getZ(); check(Math.abs(nx) <= 16 && Math.abs(nz) <= 16, "his portal at his base lands past #" + s2257P8.id + "'s 16");
            pass(stage, t, "his house a block short of its shell and never marked built: his portal lit at his base all the same at " + atHome.toShortString() + ", " + Math.round(Math.max(Math.abs(nx), Math.abs(nz))) + " off #" + s2257P8.id + " in the Nether (" + (t[0] - s2257T) / 20 + " s out)"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 200) { check(false, "200 s out of #7 with its frame's obsidian: no portal lit anywhere; doing " + c.currentTask + ", step " + c.lastSkillLine); s2257End(c); }
        return true;
    }
    private static int s2293Fail, s2293Home; private static String s2293Line;
    /** Stage 2293 (rehearsal s1-dd23 on dd239e24 12-18 21:52:23: out of #7 with its frame's 10 obsidian, his walk home refused at his own water plug ("BLOCKED_BLOCK cobbled_deepslate at 503, 19, -197") and said to have ended "with nothing changed (no reason given)"; build_portal failed on it and was dropped for gear_up; home at 22:02 with the 10 obsidian on him and no portal built). 2258 with no way over the land to his house: his walk home fails with its reason said, and once a later step finds him home his portal goes up at his base. */
    static boolean st2293(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { s2257NoRoad = true; boolean ok = s2257Setup(c, level, mock, o, true, false, true); s2257NoRoad = false; if (!ok) return true; com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); s2293Fail = 0; s2293Home = 0; s2293Line = null; return true; }
        if (t[0] == 14) { s2291Out(c, level); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 10 != 0) return true;
        if (s2293Fail == 0) { for (String m : s2257Said) if (m.startsWith("[Claude skill] build_portal") && m.contains("failed")) { s2293Fail = t[0]; s2293Line = m; break; }
            if (s2293Fail > 0) { check(!s2293Line.contains("no reason given"), "his walk home failed with no reason said: " + s2293Line); }
            else if (t[0] - s2257T > 20 * 300) { check(false, "300 s out of #7 with no road home and his build_portal never failed on it: doing " + c.currentTask + ", step " + c.lastSkillLine); s2257End(c); }
            return true; }
        if (s2293Home == 0) { if (t[0] - s2257T < 20 * 125) return true; BlockPos home = s2257Hb.outside(); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 8)); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("craft", "stick", 4)); s2293Home = t[0]; return true; } // (a later step of his run brings him home: World 21's 22:02)
        BlockPos lit = s2291Lit(level, s2257Hb.centre(), 24);
        if (lit != null) { pass(stage, t, "his walk home failed with its reason (" + s2293Line.substring(s2293Line.indexOf("failed")) + "), and home " + (t[0] - s2293Home) / 20 + " s his portal lit at his base at " + lit.toShortString()); s2257End(c); return true; }
        if (t[0] - s2293Home > 20 * 120) { int obs = c.getInventory().countItem(Items.OBSIDIAN); check(false, "home 120 s with #7's frame's " + obs + " obsidian on him and no portal at his base: doing " + c.currentTask + ", step " + c.lastSkillLine + ", queue " + c.skillQueue); s2257End(c); }
        return true;
    }
    private static final java.util.List<BlockPos> s2294Face = new java.util.ArrayList<>(); private static BlockPos s2294To; private static int s2294T;
    /** Stage 2294 (rehearsal s1-5e4c on 5e4c16ce 12-18 23:19:16-23:19:31: his walk out of his door bridged the hole in front of it, "put down cobbled_deepslate at 389, 68, -258 (bridge)", at his grass yard's face; his ledger took it up, the referee gave the cell back to the walk ("his yard's fill: solid") and the walk put cobblestone in it, and his yard's fill left it, "the referee keeps what stands in it": cobblestone at his yard's face, dirt beside it). A hole 3 wide, 2 long and 2 deep in front of his door, dirt and cobblestone on him, his walk out across it: whatever he puts in his yard's face is dirt. */
    static boolean st2294(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61000, 140, 44000); s215Tick(t, c, level, mock, o); c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            int gy = o.getY() - 1; var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell(); s2294Face.clear(); com.claudemod.entity.life.TempLedger.reset(c); c.attempts.clear();
            for (int k = 1; k <= 2; k++) for (int s = -1; s <= 1; s++) for (int dy = 0; dy >= -2; dy--) { BlockPos q = d.relative(f, k).relative(side, s).atY(gy + dy); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (dy == 0) s2294Face.add(q.immutable()); } // (World 21's in front of his door, 3 deep here: across it is his made way's cheapest, as his walk out at 23:19:16 bridged it)
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIRT, 16)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            BlockPos in = d.relative(f.getOpposite()); c.teleportTo(level, in.getX() + 0.5, o.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2294To = d.relative(f, 6).atY(o.getY()); c.tasks.add(new Task.GoTo(s2294To, 1.0)); s2294T = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2294: the hole in front of his door at {} (face {}), his walk out to {}", d.relative(f).toShortString(), s2294Face, s2294To.toShortString());
            return true;
        }
        if (s2294T == 0 || t[0] % 10 != 0) return true;
        StringBuilder bad = new StringBuilder(); int dirt = 0; for (BlockPos q : s2294Face) { var st = level.getBlockState(q); if (st.is(net.minecraft.tags.BlockTags.DIRT)) dirt++; else if (!st.canBeReplaced()) bad.append(" ").append(q.toShortString()).append("=").append(st.getBlock().getName().getString()); }
        boolean there = c.blockPosition().distSqr(s2294To) <= 2 * 2;
        if (bad.length() > 0) { check(false, "his yard's face in front of his door:" + bad + " (" + dirt + " of dirt), his walk out " + (there ? "done" : "on") + " (" + (t[0] - s2294T) / 20 + " s)"); s2294End(c); return true; }
        if (there) { pass(stage, t, "out of his door across the hole in front of it: his yard's face " + dirt + " of dirt, " + (s2294Face.size() - dirt) + " open, no filler (" + (t[0] - s2294T) / 20 + " s)"); s2294End(c); return true; }
        if (t[0] - s2294T > 20 * 40) { check(false, "40 s and not out of his door across the hole: at " + c.blockPosition().toShortString() + ", doing " + c.currentTask); s2294End(c); }
        return true;
    }
    private static void s2294End(ClaudeEntity c) { s2294T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); }
    private static int s2295Restart;
    /** Stage 2295 (Day to Day 12-18: his base portal's plan lived in memory only and World 21 restarts mid-run). 2258 with a restart once #7's frame is in his pack: his steps and tasks gone, the plan back from his saved state (BaseYard.save/load), and once a later step finds him home his portal goes up at his base. */
    static boolean st2295(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(62000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); s2295Restart = 0; return true; }
        if (t[0] == 14) { s2291Out(c, level); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 10 != 0) return true;
        if (s2295Restart == 0) { if (c.getInventory().countItem(Items.OBSIDIAN) < 10) { if (t[0] - s2257T > 20 * 240) { check(false, "240 s out of #7 and its frame not in his pack: " + c.getInventory().countItem(Items.OBSIDIAN) + " obsidian"); s2257End(c); } return true; }
            var saved = com.claudemod.director.BaseYard.save(c); // (a restart: what his save keeps, the rest gone)
            try { for (String n : new String[] {"framePlans", "basePending"}) { var f = com.claudemod.director.BaseYard.class.getDeclaredField(n); f.setAccessible(true); ((java.util.Map<?, ?>) f.get(null)).clear(); } } catch (Exception e) { check(false, "setup: a restart not made: " + e); return true; }
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.skillQueue.clear(); com.claudemod.director.BaseYard.load(c, saved);
            BlockPos home = s2257Hb.outside(); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 8)); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("craft", "stick", 4)); s2295Restart = t[0]; return true; }
        BlockPos lit = s2291Lit(level, s2257Hb.centre(), 24);
        if (lit != null) { pass(stage, t, "a restart with #7's frame in his pack: his portal lit at his base at " + lit.toShortString() + ", " + (t[0] - s2295Restart) / 20 + " s home"); s2257End(c); return true; }
        if (t[0] - s2295Restart > 20 * 90) { check(false, "a restart with #7's frame in his pack, home 90 s: no portal at his base, " + c.getInventory().countItem(Items.OBSIDIAN) + " obsidian on him; doing " + c.currentTask + ", step " + c.lastSkillLine + ", queue " + c.skillQueue); s2257End(c); }
        return true;
    }
    /** Stage 2296 (Day to Day 12-18: #7's 4 obsidian corners left standing in the cave by his frame's take, "4 more obsidian for later, and nothing of his left standing"). 2258: its corners priced against their making again, and taken. */
    static boolean st2296(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); return true; }
        if (t[0] == 14) { s2291Out(c, level); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 20 != 0) return true;
        BlockPos lit = s2291Lit(level, s2257Hb.centre(), 24), f = s2257Far; int left = 0; for (int x : new int[] {-1, 2}) for (int y : new int[] {-1, 3}) if (level.getBlockState(f.offset(x, y, 0)).is(Blocks.OBSIDIAN)) left++;
        if (lit != null) { check(left == 0, left + " of #7's 4 obsidian corners left standing in the cave, his portal lit at his base at " + lit.toShortString()); if (left == 0) pass(stage, t, "#7's frame and its 4 corners taken, " + c.getInventory().countItem(Items.OBSIDIAN) + " obsidian left on him, his portal lit at his base at " + lit.toShortString() + " (" + (t[0] - s2257T) / 20 + " s out)"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 200) { check(false, "200 s out of #7: no portal at his base, " + left + " corners standing; doing " + c.currentTask + ", step " + c.lastSkillLine); s2257End(c); }
        return true;
    }
    private static com.claudemod.entity.life.HouseBlueprint s2297Hb; private static BlockPos s2297To; private static int s2297T, s2297MaxY; private static java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> s2297Roof = new java.util.HashMap<>(); private static boolean s2297Door;
    /** World 21's block at x, y, z in a copy of its house set down at o (s2247House). */
    private static BlockPos s2297W(BlockPos o, int x, int y, int z) { return o.offset(x - 379, y - 69, z + 258); }
    private static boolean s2297Setup(ClaudeEntity c, ServerLevel level, ServerPlayer[] mock, BlockPos o, boolean blockDoor) {
        s2297Hb = s2247House(c, level, o); check(s2297Hb != null, "no World 21 house"); if (s2297Hb == null) return false;
        level.setBlock(s2297W(o, 389, 69, -258), (blockDoor ? Blocks.BEDROCK : Blocks.AIR).defaultBlockState(), 2 | 16); if (blockDoor) level.setBlock(s2297W(o, 389, 70, -258), Blocks.BEDROCK.defaultBlockState(), 2 | 16); // (his table in front of his door: gone, or the doorway shut to him for good)
        s2297Roof.clear(); for (var e : s2297Hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.ROOF) s2297Roof.put(e.getKey().immutable(), level.getBlockState(e.getKey()));
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_AXE), new ItemStack(Items.COBBLESTONE, 28), new ItemStack(Items.DIRT, 32), new ItemStack(Items.COOKED_BEEF, 8)}) c.getInventory().add(it);
        c.getFoodData().setFoodLevel(20); c.setHealth(20); c.playerGoal = ""; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.attempts.clear(); com.claudemod.entity.life.TempLedger.reset(c);
        BlockPos in = s2297W(o, 390, 69, -255); c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); s2297MaxY = in.getY(); s2297Door = false;
        s2257Tap(); s2257Said.clear(); s2257On = true; return true;
    }
    private static String s2297RoofDug(ServerLevel level) { StringBuilder sb = new StringBuilder(); for (var e : s2297Roof.entrySet()) if (!level.getBlockState(e.getKey()).equals(e.getValue())) sb.append(" ").append(e.getKey().toShortString()).append("=").append(level.getBlockState(e.getKey()).getBlock().getName().getString()); return sb.toString(); }
    /** Stage 2297 (rehearsal s1-54ae on 54ae2200 12-19 03:35:29-03:35:45: his door shut to every way of his, the blockage solver bent "his house at 381, 73, -256" and "382, 73, -256", his roof's stairs, at 9 s a cell like any rule bent; each patch back wanted a click from inside, and the next bent way in dug it again: a hole in his roof, the user's day-one complaint). World 21's house, its doorway shut to him for good (bedrock where his table stood), him inside walking out: his roof priced as his house's roof, the dearest, never his way out. */
    static boolean st2297(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(64000, 140, 44000); s215Tick(t, c, level, mock, o); c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { if (!s2297Setup(c, level, mock, o, true)) return true; s2297To = s2297W(o, 389, 69, -266); c.tasks.add(new Task.GoTo(s2297To, 1.5)); s2297T = t[0]; return true; }
        if (s2297T == 0) return true; s2297MaxY = Math.max(s2297MaxY, c.getBlockY());
        if (t[0] % 10 != 0) return true;
        String dug = s2297RoofDug(level); boolean out = c.blockPosition().distSqr(s2297To) <= 3 * 3;
        if (!dug.isEmpty()) { String b = null; for (String m : s2257Said) if (m.startsWith("[Claude blockage]")) b = m; check(false, "his roof dug for his way out:" + dug + (b == null ? "" : "; " + b)); s2297End(c); return true; }
        if (out) { String b = null; for (String m : s2257Said) if (m.startsWith("[Claude blockage]")) b = m; pass(stage, t, "out of his house with its doorway shut, his roof whole (" + (t[0] - s2297T) / 20 + " s): " + (b == null ? "no bent way" : b.substring(0, Math.min(260, b.length())))); s2297End(c); return true; }
        if (t[0] - s2297T > 20 * 60) { check(false, "60 s and not out of his house: at " + c.blockPosition().toShortString() + ", doing " + c.currentTask); s2297End(c); }
        return true;
    }
    private static BlockPos s2299Cv; private static com.claudemod.entity.life.HouseBlueprint s2299Hb; private static int s2299T;
    /** Stage 2299 (the user 12-19: "he should never build his portal in a spot like that ever again lmao", World 21's #7: 12-14 09:00:13 "done: 15 obsidian on me" at the lava lake in the mob cave, then "build_portal here -> the frame from my obsidian" set by it, 150 off his house and 86 down, his walks to it ~300 s and ~15 HP each; Day to Day: a first portal's site priced by every walk to it). A new world, no portal on record: his house a wall block short and never marked built (World 21's), lava only in a cave 150 off it and 24 down, him at that lava on his dragon run with a diamond pick, a water bucket and flint and steel, a stair up out of the cave and a road home. build_portal: the frame's obsidian made at that lava, then home with it and his portal lit at his base; never a frame in the cave. */
    static boolean st2299(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59000, 140, 45000), cv = o.offset(148, -24, 45);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(cv), 3, cv); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(80, 0, 40)), 3, o.offset(80, 0, 40)); }
        if (t[0] == 1) { s2299T = 0; s2299Cv = null; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(cv).inflate(48, 30, 48))) m.discard();
        if (t[0] == 10) {
            s2299Hb = s216House(c, level, mock[0], o, "designed"); check(s2299Hb != null, "no house on the flat platform"); if (s2299Hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); /* (ground under the platform, as land has) */
            for (int k = 0; k <= 2; k++) { for (int z = 20; z <= 46; z++) { level.setBlock(o.offset(24 + k, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = 0; y <= 2; y++) level.setBlock(o.offset(24 + k, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); }
                for (int x = 24; x <= 112; x++) { level.setBlock(o.offset(x, -1, 44 + k), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = 0; y <= 2; y++) level.setBlock(o.offset(x, y, 44 + k), Blocks.AIR.defaultBlockState(), 2 | 16); } } /* (the road from his platform south, then east to the cave's stair) */
            for (BlockPos q : BlockPos.betweenClosed(cv.offset(-16, -4, -12), cv.offset(12, 10, 12))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(cv.offset(-13, 0, -6), cv.offset(9, 7, 6))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); /* (the cave: room for a frame by its lava, as #7's had) */
            for (int x = -10; x <= 6; x += 4) for (int z = -4; z <= 4; z += 4) level.setBlock(cv.offset(x, 8, z), Blocks.GLOWSTONE.defaultBlockState(), 2 | 16);
            for (int i = 0; i <= 24; i++) for (int z = -1; z <= 0; z++) { level.setBlock(cv.offset(-14 - i, i - 1, z), Blocks.STONE.defaultBlockState(), 2 | 16); for (int y = i; y <= i + 3; y++) level.setBlock(cv.offset(-14 - i, y, z), Blocks.AIR.defaultBlockState(), 2 | 16); } /* (his stair up out of it to the road: the way he came down) */
            for (int x = 5; x <= 8; x++) for (int z = -1; z <= 1; z++) level.setBlock(cv.offset(x, -1, z), Blocks.LAVA.defaultBlockState(), 2 | 16); /* (the lake: 12 sources, the only lava he knows) */
            s2299Hb.built = false; for (var e : s2299Hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.WALL) { level.setBlock(e.getKey(), Blocks.AIR.defaultBlockState(), 2 | 16); break; }
            check(!s2299Hb.shellStands(level), "setup: his house's shell whole");
            var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear(); com.claudemod.entity.life.DeathLog.reset(c);
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).add(cv.offset(5, -1, 0));
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 14)}) c.getInventory().add(it);
            c.teleportTo(level, cv.getX() + 3.5, cv.getY(), cv.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.attempts.counters.put("tripStashAt", c.tickCount);
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("build_portal", "nether_portal", 1));
            ClaudeMod.LOGGER.info("[Claude test] stage 2299 setup: his house by {} (not marked built, its shell a block short), the lava in the cave at {} ({} off, {} down), no portal on record", s2299Hb.outside().toShortString(), cv.offset(5, -1, 0).toShortString(), Math.round(Math.sqrt(cv.distSqr(s2299Hb.outside()))), o.getY() - cv.getY());
            s2299Cv = cv; s2299T = t[0]; return true;
        }
        if (s2299T == 0 || s2299Cv == null || t[0] % 20 != 0) return true;
        BlockPos inCave = null; for (BlockPos q : BlockPos.betweenClosed(cv.offset(-15, -1, -7), cv.offset(10, 8, 7))) if (level.getBlockState(q).is(Blocks.NETHER_PORTAL)) { inCave = q.immutable(); break; }
        if (inCave == null) for (var k : c.tasks) if (k instanceof Task.Place pl && pl.item() == Items.OBSIDIAN && pl.pos().distSqr(cv) <= 24 * 24) { inCave = pl.pos(); break; }
        int s = (t[0] - s2299T) / 20;
        if (inCave != null) { check(false, "his first portal's frame set in the cave at " + inCave.toShortString() + ", " + Math.round(Math.sqrt(inCave.distSqr(s2299Hb.outside()))) + " off his house, " + s + " s in; step " + c.lastSkillLine); s2299End(c); return true; }
        BlockPos home = s2299Hb.centre(); for (BlockPos q : BlockPos.betweenClosed(home.offset(-24, -4, -24), home.offset(24, 8, 24))) if (level.getBlockState(q).is(Blocks.NETHER_PORTAL)) {
            pass(stage, t, "lava only in a cave 150 off his house: the frame's obsidian made there, his first portal lit at his base at " + q.toShortString() + " (" + s + " s)"); s2299End(c); return true; }
        if (s > 540) { check(false, s + " s on: no portal lit at his base; at " + c.blockPosition().toShortString() + ", " + c.getInventory().countItem(Items.OBSIDIAN) + " obsidian on him, doing " + c.currentTask + ", step " + c.lastSkillLine); s2299End(c); }
        return true;
    }
    private static void s2299End(ClaudeEntity c) { s2299Cv = null; s2299T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.entity.life.PortalMap.net(c).portals.clear(); com.claudemod.entity.life.PortalMap.net(c).edges.clear(); }
    /** Stage 2300 (the user 12-19 on World 21's #7, Day to Day: a first portal's site, wherever build_portal picks it, cast at lava too, priced by every walk to it): a new world, his house, lava only in a pool in the open 260 off it, him beside it on his dragon run with a diamond pick, a water bucket and flint and steel. build_portal: its obsidian made there, the frame for his base, never cast by the pool. */
    static boolean st2300(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(60000, 140, 46000), far = o.offset(260, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] != 20) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        basePlatform(level, far, 14); for (int x = 4; x <= 6; x++) for (int z = -1; z <= 1; z++) level.setBlock(far.offset(x, -1, z), Blocks.LAVA.defaultBlockState(), 2 | 16);
        var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear(); com.claudemod.entity.life.DeathLog.reset(c);
        com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).add(far.offset(4, -1, 0));
        c.teleportTo(level, far.getX() + 1.5, far.getY(), far.getZ() + 0.5, -90f, 20f); com.claudemod.entity.life.Watchdog.teleported(c);
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.COBBLESTONE, 64)}) c.getInventory().add(it);
        c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "build_portal", "nether_portal", 1);
        boolean cast = c.tasks.stream().anyMatch(k -> k instanceof Task.Place pl && pl.pos().distSqr(far) < 20 * 20) || r != null && r.contains("cast"), make = r != null && r.contains("made here") && c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && s0.target().equals("@1"));
        check(!cast, "his first portal cast by the pool 260 off his house: \"" + r + "\"");
        check(make, "the frame's obsidian not made at the pool for his base: \"" + r + "\"; queue " + c.skillQueue);
        if (!cast && make) pass(stage, t, "lava only in a pool 260 off his house: its obsidian made there for a frame at his base, priced (\"" + r + "\")");
        c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear();
        return true;
    }
    private static int s2304T; private static BlockPos s2304Home; private static boolean s2304Dumped;
    /** Stage 2304 (the user 12-19: "nobody builds their portal next to an underground pool of lava just because that's where the lava is", "or he could just mine it with a diamond pick"; Day to Day: mining it and carrying lava home both priced, the portal at his base either way): a new world, his house, lava only in a pool 60 off it, him beside it on his dragon run with an iron pick, a water bucket and flint and steel (no diamond pick: no obsidian to mine). build_portal at his base: the frame cast there, its lava from that pool a bucket at a time, chosen there with no walk to the pool first; at the pool: home, and the same; the first cell of it obsidian. */
    static boolean st2304(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(61000, 140, 47000), far = o.offset(60, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] == 1) { s2304T = 0; s2304Dumped = false; }
        if (t[0] % 20 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(far).inflate(40, 20, 40))) m.discard();
        if (t[0] == 20) {
            basePlatform(level, o.offset(30, 0, 0), 44);
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true; s2304Home = hb.outside();
            for (int x = 3; x <= 6; x++) for (int z = -1; z <= 1; z++) level.setBlock(far.offset(x, -1, z), Blocks.LAVA.defaultBlockState(), 2 | 16); /* (12 sources, the only lava he knows) */
            var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear(); com.claudemod.entity.life.DeathLog.reset(c);
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).add(far.offset(3, -1, 0));
            c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, -90f, 20f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.teleportTo(level, s2304Home.getX() + 0.5, s2304Home.getY(), s2304Home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); /* (first at his base, the pool 60 off known: the choice made there, no walk to the pool to carry it back) */
            String r0 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "build_portal", "nether_portal", 1);
            check(r0 != null && r0.contains("cast at my base"), "at his base, no diamond pick, the pool 60 off known: \"" + r0 + "\", not the frame cast there; tasks " + c.tasks + ", queue " + c.skillQueue); if (r0 == null || !r0.contains("cast at my base")) { s2304End(c); return true; }
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; com.claudemod.director.ClaudeLife.obsTestReset(c); c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, -90f, 20f); com.claudemod.entity.life.Watchdog.teleported(c);
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "build_portal", "nether_portal", 1);
            boolean byPool = c.tasks.stream().anyMatch(k -> k instanceof Task.Place pl && pl.pos().distSqr(far) < 16 * 16) || r == null || !r.contains("a bucket at a time");
            boolean home = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(s2304Home) <= 4 * 4) && c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where()));
            check(!byPool && home, "at the pool 60 off his house with no diamond pick: \"" + r + "\", not home to cast it there; tasks " + c.tasks + ", queue " + c.skillQueue); if (byPool || !home) { s2304End(c); return true; }
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.teleportTo(level, s2304Home.getX() + 0.5, s2304Home.getY(), s2304Home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); /* (his walk home, as it would end) */
            String r2 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "build_portal", "a new portal at my base", 1);
            check(r2 != null && r2.contains("cast at my base"), "home with the lava plan: \"" + r2 + "\", no frame cast at his base; queue " + c.skillQueue); if (r2 == null || !r2.contains("cast at my base")) { s2304End(c); return true; }
            ClaudeMod.LOGGER.info("[Claude test] stage 2304: {} / {}", r, r2); s2304T = t[0]; return true;
        }
        if (s2304T > 0 && !s2304Dumped && c.lastSkillLine != null && c.lastSkillLine.contains("stepping onto the pit")) { s2304Dumped = true; StringBuilder sb = new StringBuilder(); BlockPos at = c.blockPosition(); for (BlockPos q : BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, 2, 3))) { var bs = level.getBlockState(q); if (!bs.isAir()) sb.append(' ').append(q.getX() - at.getX()).append(',').append(q.getY() - at.getY()).append(',').append(q.getZ() - at.getZ()).append('=').append(bs.getBlock().getDescriptionId().replace("block.minecraft.", "")); }
            ClaudeMod.LOGGER.info("[Claude test] stage 2304 at the pit: him at {} (pos {}, onGround {}, motion {}), tasks {}, current {}, round him (dx,dy,dz): {}", at.toShortString(), c.position(), c.onGround(), c.getDeltaMovement(), c.tasks, c.currentTask, sb); }
        if (s2304T == 0 || t[0] % 20 != 0) return true;
        int s = (t[0] - s2304T) / 20; BlockPos cell = null;
        for (BlockPos q : BlockPos.betweenClosed(s2304Home.offset(-24, -2, -24), s2304Home.offset(24, 6, 24))) if (level.getBlockState(q).is(Blocks.OBSIDIAN)) { cell = q.immutable(); break; }
        BlockPos byPool = null; for (BlockPos q : BlockPos.betweenClosed(far.offset(-14, -1, -14), far.offset(14, 6, 14))) if (level.getBlockState(q).is(Blocks.OBSIDIAN) && q.getY() >= far.getY()) /* (a frame's cell: the pool's own lava sits a level down) */ { byPool = q.immutable(); break; }
        if (byPool != null) { check(false, "obsidian set by the pool at " + byPool.toShortString() + ", " + s + " s in"); s2304End(c); return true; }
        if (cell != null) { pass(stage, t, "no diamond pick, lava only 60 off his house: the frame cast at his base, its first cell obsidian at " + cell.toShortString() + " from a bucket of the pool's lava (" + s + " s)"); s2304End(c); return true; }
        if (s > 240) { check(false, s + " s on: no cell of his frame at his base obsidian; at " + c.blockPosition().toShortString() + ", doing " + c.currentTask + ", step " + c.lastSkillLine); s2304End(c); }
        return true;
    }
    private static void s2304End(ClaudeEntity c) { s2304T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c); }
    private static int s2334T; private static com.claudemod.entity.life.HouseBlueprint s2334Hb;
    /** Stage 2334 (the helper 12-19, World 21: no bed at all, none at his mine, none in his house (its bed 2 of its 8 cells short), no spawn point; Day to Day: an expert gets a bed early, 3 wool and 3 planks, every night after slept away instead of waited out: the house's missing bed priced as upkeep, the night time it saves times the nights ahead against the wool and the craft). World 21's house as it stands, no bed on him or in his chests, no spawn point, a flock of sheep he saw 85 off it (out past the 48 he looks round him), his dragon run, day. His upkeep: the bed got and in his house. */
    static boolean st2334(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63000, 140, 49000), flock = o.offset(85, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(flock), 3, flock);
        if (t[0] == 1) s2334T = 0;
        if (t[0] == 20) {
            s2334Hb = s2247House(c, level, o); basePlatform(level, o.offset(60, 0, 0), 32);
            for (int i = 0; i < 4; i++) { var sh = net.minecraft.world.entity.EntityType.SHEEP.create(level); if (sh == null) continue; sh.moveTo(flock.getX() + 0.5 + i, flock.getY(), flock.getZ() + 0.5 + (i % 2), 0f, 0f); sh.setPersistenceRequired(); sh.setNoAi(true); /* (they stay where he saw them, 85 off: one strayed within 48 and the old "sheep about" rule took it) */ level.addFreshEntity(sh); }
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.SPRUCE_LOG, 16), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(it);
            c.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0f, false, false); com.claudemod.entity.life.DeathLog.reset(c);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.teleportTo(level, flock.getX() - 6.5, flock.getY(), flock.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); /* (he saw them on his way: where animals are, on his record) */
            return true;
        }
        if (t[0] == 30) {
            com.claudemod.director.ClaudeLife.noteAnimals(c, level); Object[] k = com.claudemod.director.ClaudeLife.knownAnimalsKind(c);
            check(k != null && k[0] == net.minecraft.world.entity.EntityType.SHEEP, "setup: the flock 85 off his house not on his record: " + java.util.Arrays.toString(k)); if (k == null || k[0] != net.minecraft.world.entity.EntityType.SHEEP) return true;
            BlockPos home = s2334Hb.outside(); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            check(!level.getBlockState(s2334Hb.bedFoot()).is(net.minecraft.tags.BlockTags.BEDS), "setup: a bed in his house already");
            ClaudeMod.LOGGER.info("[Claude test] stage 2334 setup: World 21's house by {}, no bed, no spawn point, the flock he saw at {} ({} off)", home.toShortString(), com.claudemod.director.ClaudeLife.knownAnimals(c).toShortString(), Math.round(Math.sqrt(flock.distSqr(home))));
            s2334T = t[0]; return true;
        }
        if (s2334T > 0 && (t[0] - s2334T) % 600 == 2) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]); /* (his upkeep's pass, every 30 s as live: tests drive it by hand) */
        if (s2334T == 0 || t[0] % 20 != 0) return true;
        int s = (t[0] - s2334T) / 20;
        if (level.getBlockState(s2334Hb.bedFoot()).is(net.minecraft.tags.BlockTags.BEDS)) { pass(stage, t, "World 21's house with no bed, sheep he saw 85 off: the bed got and in his house in " + s + " s"); s2334End(c); return true; }
        if (s > 480) { check(false, s + " s on: no bed in his house; at " + c.blockPosition().toShortString() + ", " + c.getInventory().countItem(Items.WHITE_WOOL) + " wool, doing " + c.currentTask + ", queue " + c.skillQueue + ", step " + c.lastSkillLine); s2334End(c); }
        return true;
    }
    private static void s2334End(ClaudeEntity c) { s2334T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; c.getInventory().clearContent(); for (var sh : ((ServerLevel) c.level()).getEntitiesOfClass(net.minecraft.world.entity.animal.Sheep.class, new net.minecraft.world.phys.AABB(new BlockPos(63000, 140, 49000)).inflate(140, 40, 140))) sh.discard(); }
    // ---- stage 2335 (rehearsal s1-e84d 12-19: his way to #7 priced lit, two torches above the cave, none in it) ----
    private static BlockPos s2335End; private static final java.util.List<BlockPos> s2335Shore = new java.util.ArrayList<>(); private static int s2335T0;
    /** Stage 2335 (rehearsal s1-e84d on e84dcd26, 15:11:12-15:11:47: route.light chose "light it as he passes", two torches on the way down, then a 41-block drop off his old way into the water of the dark cave at 580, 11, -240, swum and climbed in it: none put down there and no line why; the cave's crowd on him at 15:11:47, dead at 15:12:40 with 12 torches on him): a dark tunnel 12 above a dark cave, a 3x3 shaft off its end down into its flooded way (2 deep, x+10..34), four dry dark pockets in its side wall two above the water, a dry tunnel on to his lit portal; his walk to it on, 32 torches, his last walk of it 8 HP lost. He drops in, swims it and lights the pockets from the water as he passes: no pocket ground at block light 0 when he's at the portal. */
    static boolean st2335(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50000, 140, 42100);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 10) {
            int fy = o.getY() - 24, fu = fy + 12;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -34, -16), o.offset(60, -1, 16))) level.setBlock(q, q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, 0, -16), o.offset(60, 6, 16))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (int x = 0; x <= 12; x++) for (int dz = -1; dz <= 1; dz++) for (int y = fu; y <= fu + 2; y++) level.setBlock(new BlockPos(o.getX() + x, y, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2 | 16); // (the tunnel above)
            for (int x = 10; x <= 12; x++) for (int dz = -1; dz <= 1; dz++) for (int y = fy; y < fu; y++) level.setBlock(new BlockPos(o.getX() + x, y, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2 | 16); // (the shaft down into the pool)
            s2335Shore.clear();
            for (int x = 10; x <= 34; x++) for (int dz = -1; dz <= 4; dz++) { boolean pool = dz <= 1, pocket = !pool && x <= 31 && (x - 10) % 6 < 4; // (the flooded way, and dry pockets in its side wall two above the water: no walk along them, every one a spawn's ground in his sight)
                for (int y = fy - 2; y <= fy + 3; y++) { BlockPos q = new BlockPos(o.getX() + x, y, o.getZ() + dz); level.setBlock(q, pool ? (y < fy ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState()) : pocket && y > fy ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2 | 16); }
                if (pocket) s2335Shore.add(new BlockPos(o.getX() + x, fy + 1, o.getZ() + dz)); }
            for (int x = 35; x <= 52; x++) for (int dz = -1; dz <= 1; dz++) for (int y = fy; y <= fy + 2; y++) level.setBlock(new BlockPos(o.getX() + x, y, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2 | 16); // (the dry tunnel on)
            int px = o.getX() + 53; for (int dz = -1; dz <= 2; dz++) for (int y = -1; y <= 3; y++) { BlockPos q = new BlockPos(px, fy + y, o.getZ() + dz); boolean in = dz >= 0 && dz <= 1 && y >= 0 && y <= 2; level.setBlock(q, in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.Z) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            com.claudemod.entity.life.PortalMap.net(c).portals.clear();
            var p = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, new BlockPos(px, fy, o.getZ()), "him", "lit");
            p.trips.clear(); p.trips.add(new double[] {90, 8, 0, o.getX(), fu, o.getZ()}); // (his last walk of it: 8 HP lost in its dark)
            c.house = null; c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.TORCH, 32)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8)); c.getInventory().add(new ItemStack(Items.SHIELD)); /* (his shield, as on every rehearsal walk down to #7) */
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = ""; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); c.attempts.clear();
            c.teleportTo(level, o.getX() + 1.5, fu, o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            try { var cw = com.claudemod.entity.life.PortalMap.class.getDeclaredMethod("clockWalk", ClaudeEntity.class, com.claudemod.entity.life.PortalMap.Portal.class); cw.setAccessible(true); cw.invoke(null, c, p); } catch (ReflectiveOperationException e) { throw new AssertionError("PortalMap.clockWalk: " + e); } // (his walk to it set off, as enter_portal sets it)
            int[][] trail = new int[51][]; for (int x = 0; x <= 50; x++) trail[x] = new int[] {-6000 + x * 10, o.getX() + x, x <= 9 ? fu : x <= 34 ? fy - 1 : fy, o.getZ()}; com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.Route.trailForTest(c, trail); // (his own way down it, walked before: the drop and the swim)
            s2335End = new BlockPos(o.getX() + 50, fy, o.getZ()); c.tasks.add(new Task.GoTo(s2335End, 1.0)); s2335T0 = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2335: a dark tunnel from {} over a dark cave, a shaft down into its flooded way, {} cells of dry pockets beside it, his portal #{} at {}; him with 32 torches, his walk to it on", c.blockPosition().toShortString(), s2335Shore.size(), p.id, p.at.toShortString());
            return true;
        }
        if (t[0] < 12 || s2335End == null || t[0] % 5 != 0) return true;
        if (c.blockPosition().distSqr(s2335End) <= 4 && c.tasks.isEmpty() && !(c.currentTask instanceof Task.Place)) {
            java.util.List<BlockPos> dark = new java.util.ArrayList<>(); for (BlockPos q : s2335Shore) if (level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, q) == 0) dark.add(q);
            int put = 32 - c.getInventory().countItem(Items.TORCH); double s = (t[0] - s2335T0) / 20.0;
            check(dark.isEmpty(), dark.size() + " of the " + s2335Shore.size() + " cells of the dry pockets beside the water he swam left at block light 0 (" + dark.subList(0, Math.min(6, dark.size())) + "), " + put + " torch(es) put down, " + s + " s");
            check(s <= 60, "his way down the drop, through the pool and on took " + s + " s (" + put + " torches)");
            pass(stage, t, "the dry pockets beside the flooded way lit from the water as he swam by: " + put + " torch(es), none at block light 0, " + s + " s"); return true;
        }
        if (t[0] > 20 * 90) check(false, "90 s and not at the end of the tunnel: him at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }

    // ---- stage 2337 (rehearsal s1-bdbf 12-19, 17:44:34-17:45:24: off to #7 from his house with 14 torches for the ~28 of its dark way down, 23 logs in his chest; charcoal in no price, 8 of the 14 kept back) ----
    private static final java.util.List<String> s2337Said = new java.util.concurrent.CopyOnWriteArrayList<>(); private static boolean s2337Tap, s2337On; private static BlockPos s2337Home; private static int s2337T;
    /** Stage 2337 (rehearsal s1-bdbf on bdbf562d: enter_portal set off from his house at 17:44:34 with 14 torches, 2 sticks, 43 cobble, no coal, the 23 spruce logs he had put in his chest at 17:41:03; at the cave, 17:45:24, route.light "~6 of the ~28 torch(es) ... the last ~79% of it left dark (no more on him, 8 kept)"): World 21's house, 23 spruce logs in one of its chests; his pack as at 17:45:24, an iron chestplate on; #7 50 under the ground 172 east, his own way down to it on file (stairs 50 down, a tunnel 80 on); enter_portal. Before he walks off from his house, the torches its dark way takes are priced, making them from his logs one of the ways and all 14 on him counted; if making them wins, he leaves with them. */
    static boolean st2337(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51200, 140, 43000);
        s215Tick(t, c, level, mock, o);
        if (t[0] % 10 == 0) for (int x = 0; x <= 180; x += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(x, 0, 0)), 2, o.offset(x, 0, 0)); // (his way down and #7 kept loaded, as round him live: unloaded, its far end read as open sky)
        if (!s2337Tap) { s2337Tap = true; var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
            var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2337", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2337On) return; String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude decide] route.light")) s2337Said.add(m); } };
            app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
        if (t[0] == 10) {
            var hb = s2247House(c, level, o);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(30, -56, -3), o.offset(180, 4, 3))) level.setBlock(q, q.getY() >= o.getY() ? Blocks.AIR.defaultBlockState() : q.getY() == o.getY() - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2 | 16); // (the land east to #7, rock under it)
            int fy = o.getY() - 50, px = o.getX() + 172;
            for (int dz = -1; dz <= 2; dz++) for (int y = -1; y <= 3; y++) { BlockPos q = new BlockPos(px, fy + y, o.getZ() + dz); boolean in = dz >= 0 && dz <= 1 && y >= 0 && y <= 2; level.setBlock(q, in ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.Z) : Blocks.OBSIDIAN.defaultBlockState(), 2 | 16); }
            var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, new BlockPos(px, fy, o.getZ()), "him", "lit"); p.trips.clear();
            java.util.List<int[]> tr = new java.util.ArrayList<>(); for (int x = 20; x <= 170; x++) tr.add(new int[] {-9000 + x * 10, o.getX() + x, x <= 40 ? o.getY() : x <= 90 ? o.getY() - (x - 40) : fy, o.getZ()}); // (his own way down to it: out over the land, 50 down a stair, 80 along a tunnel)
            com.claudemod.entity.nav.Route.forgetTrail(c); com.claudemod.entity.nav.Route.trailForTest(c, tr.toArray(new int[0][]));
            boolean first = true; for (BlockPos q : hb.chestCells()) if (level.getBlockEntity(q) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box) { box.clearContent(); if (first) { box.setItem(0, new ItemStack(Items.SPRUCE_LOG, 23)); first = false; } com.claudemod.entity.life.ChestLedger.look(c, level, q); } // (the 23 logs he put in his chest at 17:41:03)
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.BOW), new ItemStack(Items.COBBLED_DEEPSLATE, 21), new ItemStack(Items.COBBLESTONE, 43), new ItemStack(Items.COOKED_COD, 2), new ItemStack(Items.COOKED_SALMON, 3), new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.DIRT, 59), new ItemStack(Items.FLINT, 2), new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.STICK, 2), new ItemStack(Items.STONE_AXE), new ItemStack(Items.TORCH, 14), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.STONE_PICKAXE, 3)}) c.getInventory().add(it); // (his pack at 17:45:24; the beef the food his run's kit asks, cooked before he set off live, not this stage's question; the 3 stone picks his pack had at 19:15:01 in s1-f81f: with none, his tool rule made them from the sticks and planks his torches were to come from)
            com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), p.at); // (his portal lit: the run's kit is a Nether kit, no light in it)
            c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (his shield in his off hand, as at 17:45 ("shield down" on his hurt lines))
            c.setHealth(20); c.getFoodData().setFoodLevel(20); c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.lastStep = null; c.lastSkillLine = null; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.attempts.clear(); c.attempts.counters.put("tripStashAt", c.tickCount); // (his run on, as at 17:44: its kit carries no light)
            BlockPos home = hb.outside(); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2337Home = home; s2337Said.clear(); s2337On = true; c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)); s2337T = t[0];
            ClaudeMod.LOGGER.info("[Claude test] stage 2337: World 21's house by {}, 23 spruce logs in its chest, 14 torches and 2 sticks on him; his portal #{} at {}, 50 under the ground, his way down to it on file; enter_portal", home.toShortString(), p.id, p.at.toShortString());
            return true;
        }
        if (t[0] < 12 || s2337Home == null || t[0] % 5 != 0) return true;
        if (t[0] == 15) { var p1 = com.claudemod.entity.life.PortalMap.net(c).portals.get(0); var dn = com.claudemod.entity.nav.WaysOut.downTo(c, level, p1.at); double got = com.claudemod.entity.nav.WaysOut.underHits(c, level, p1.at)[0], want = dn == null ? -1 : com.claudemod.entity.nav.WaysOut.wayS(dn) * com.claudemod.entity.life.Decide.caveHitRate(c); /* (WaysOut's own read of his way down at what 25 rehearsal portal walks measured, 12-19: every caller of it, not the light price alone) */ ClaudeMod.LOGGER.info("[Claude test] stage 2337: WaysOut reads his way down at {} hits, the measured rate {} (way {} cells, rate {})", got, want, dn == null ? -1 : dn.size(), com.claudemod.entity.life.Decide.caveHitRate(c));
            if (dn == null || got < want * 0.9) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.playerGoal = ""; check(false, "his way down to #7 read by WaysOut at ~" + String.format("%.1f", got) + " hits a walk, the measured rate ~" + String.format("%.1f", want) + " (way " + (dn == null ? "none" : dn.size() + " cells") + ")"); } }
        String kit = null; for (String m : s2337Said) if (m.startsWith("[Claude decide] route.light_kit")) { kit = m; break; }
        double off = Math.sqrt(c.blockPosition().distSqr(s2337Home)), s = (t[0] - s2337T) / 20.0; int on = c.getInventory().countItem(Items.TORCH);
        if (kit == null && off > 30) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.playerGoal = ""; check(false, "off from his house (" + Math.round(off) + " away, " + s + " s) with " + on + " torches and no price on making more for its dark way down: " + s2337Said); }
        if (kit != null) {
            check(kit.contains("make them first ~"), "making them from his logs not priced: " + kit);
            var nm = java.util.regex.Pattern.compile("its dark way down ~(\\d+)").matcher(kit); int need = nm.find() ? Integer.parseInt(nm.group(1)) : -1;
            check(kit.contains("with 14 torch(es)") && (kit.contains("light what he has ~") && kit.contains("~14 of the ~")), "the 14 on him not all counted: " + kit);
            if (kit.endsWith(": make them first (Decide.choose)")) {
                boolean queued = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("smelt") && s0.target().equals("charcoal") || s0.skill().equals("craft") && s0.target().equals("torch")) || c.lastSkillLine != null && c.lastSkillLine.contains("charcoal"); /* (the make itself queued ahead of the walk; its run to the end is the crafting pipeline's: 12-19 it went for logs out in the world with 13 in his chest, its own fix) */
                if (on >= need || queued) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.skillQueue.clear(); c.tasks.clear(); c.playerGoal = ""; pass(stage, t, (on >= need ? "the torches for #7's dark way down made at his house before he left: " + on + " on him" : "the torches for #7's dark way down to be made at his house first, the make queued ahead of the walk: " + c.skillQueue) + " (~" + need + " it takes), " + s + " s; " + kit); return true; }
                if (c.getX() >= o.getX() + 41 && Math.abs(c.getZ() - o.getZ()) <= 4) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.playerGoal = ""; check(false, "making them won but he set off down his way to #7 with " + on + " of the ~" + need + ": " + kit); } /* (on his way down past its stair top; his errands while the furnace works may take him anywhere else) */
            } else if (kit.endsWith(": walk it dark (Decide.choose)")) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.playerGoal = ""; check(false, "his dark way down to #7 walked dark: its dark priced under lighting it (25 rehearsal portal walks, 12-19: ~4.3 landed hits and ~10.8 HP a walk): " + kit); }
            else if (off > 30) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.skillQueue.clear(); c.tasks.clear(); c.playerGoal = ""; pass(stage, t, "his dark way down priced before he left, making them one of the ways, all 14 counted: " + kit); return true; }
        }
        if (t[0] > 20 * 360) { s2337On = false; com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); c.playerGoal = ""; check(false, "360 s on: him at " + c.blockPosition().toShortString() + " (" + Math.round(off) + " off his house), " + on + " torches, queue " + c.skillQueue + "; " + s2337Said); }
        return true;
    }

    // ---- stage 2339 (D2D 12-19: the bed's nights ahead from his run's splits, not a fixed 5; a spawn point's worth in its price) ----
    private static final java.util.List<String> s2339Said = new java.util.concurrent.CopyOnWriteArrayList<>(); private static boolean s2339Tap, s2339On; private static int s2339T; private static com.claudemod.entity.life.HouseBlueprint s2339Hb; private static BlockPos s2339Spawn0;
    /** Stage 2339 (Day to Day 12-19, after stage 2334: "the nights ahead from his run's splits rather than a fixed 5", and a spawn point's worth): stage 2334's World 21 house, no bed, no spawn point, the flock he saw 85 off, the world's spawn by his house; his splits: the dragon order 10 h of play ago, every overworld milestone done through the End portal lit, no deaths. No overworld night is left to sleep away and a respawn there costs no walk: no trek for a bed. */
    static boolean st2339(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(63400, 140, 49400), flock = o.offset(85, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (!s2339Tap) { s2339Tap = true; var ctx = (org.apache.logging.log4j.core.LoggerContext) org.apache.logging.log4j.LogManager.getContext(false);
            var app = new org.apache.logging.log4j.core.appender.AbstractAppender("stage2339", null, null, true, new org.apache.logging.log4j.core.config.Property[0]) { @Override public void append(org.apache.logging.log4j.core.LogEvent e) { if (!s2339On) return; String m = e.getMessage().getFormattedMessage(); if (m.startsWith("[Claude decide] bed.get")) s2339Said.add(m); } };
            app.start(); ctx.getConfiguration().addAppender(app); ctx.getConfiguration().getRootLogger().addAppender(app, null, null); ctx.updateLoggers(); }
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(flock), 3, flock);
        if (t[0] == 1) s2339T = 0;
        if (t[0] == 20) {
            s2339Hb = s2247House(c, level, o); basePlatform(level, o.offset(60, 0, 0), 32);
            for (int i = 0; i < 4; i++) { var sh = net.minecraft.world.entity.EntityType.SHEEP.create(level); if (sh == null) continue; sh.moveTo(flock.getX() + 0.5 + i, flock.getY(), flock.getZ() + 0.5 + (i % 2), 0f, 0f); sh.setPersistenceRequired(); sh.setNoAi(true); level.addFreshEntity(sh); }
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.SPRUCE_LOG, 16), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.COBBLESTONE, 32)}) c.getInventory().add(it);
            c.setRespawnPosition(net.minecraft.world.level.Level.OVERWORLD, null, 0f, false, false); com.claudemod.entity.life.DeathLog.reset(c);
            s2339Spawn0 = level.getSharedSpawnPos(); level.setDefaultSpawnPos(s2339Hb.outside(), 0f); // (the world's spawn by his house: a respawn there walks him nowhere)
            try { // (his splits as the record has them: the order 10 h of play back, each overworld milestone since, no deaths)
                var run = com.claudemod.entity.life.Splits.class.getDeclaredMethod("run", ClaudeEntity.class); run.setAccessible(true); Object r = run.invoke(null, c);
                var atF = r.getClass().getDeclaredField("at"); atF.setAccessible(true); @SuppressWarnings("unchecked") java.util.Map<String, Long> at = (java.util.Map<String, Long>) atF.get(r); at.clear();
                var dF = r.getClass().getDeclaredField("deaths"); dF.setAccessible(true); ((java.util.List<?>) dF.get(r)).clear();
                long now = level.getServer().overworld().getGameTime(), t0 = Math.max(0, now - 20L * 3600 * 10); /* (a test world is young: its milestones spread over what it has played) */ String[] done = {"dragon order", "first iron", "iron armor done", "diamond pick", "Nether kit done", "portal lit", "entered the Nether", "fortress found", "rods done", "pearls done", "eyes crafted", "stronghold found", "end portal lit"};
                for (int i = 0; i < done.length; i++) at.put(done[i], t0 + (now - t0) * i / done.length);
            } catch (ReflectiveOperationException e) { throw new AssertionError("Splits.run: " + e); }
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.teleportTo(level, flock.getX() - 6.5, flock.getY(), flock.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            return true;
        }
        if (t[0] == 30) {
            com.claudemod.director.ClaudeLife.noteAnimals(c, level); Object[] k = com.claudemod.director.ClaudeLife.knownAnimalsKind(c);
            check(k != null && k[0] == net.minecraft.world.entity.EntityType.SHEEP, "setup: the flock 85 off his house not on his record: " + java.util.Arrays.toString(k)); if (k == null || k[0] != net.minecraft.world.entity.EntityType.SHEEP) return true;
            BlockPos home = s2339Hb.outside(); c.teleportTo(level, home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            s2339Said.clear(); s2339On = true; s2339T = t[0]; return true;
        }
        if (s2339T > 0 && (t[0] - s2339T) % 600 == 2) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (s2339T == 0 || t[0] % 20 != 0) return true;
        int s = (t[0] - s2339T) / 20; String line = s2339Said.isEmpty() ? null : s2339Said.get(0);
        if (line != null || level.getBlockState(s2339Hb.bedFoot()).is(net.minecraft.tags.BlockTags.BEDS) || s > 120) {
            s2339End(c);
            check(line != null, s + " s on and no bed.get priced; a bed in his house " + level.getBlockState(s2339Hb.bedFoot()).is(net.minecraft.tags.BlockTags.BEDS) + ", step " + c.lastSkillLine);
            check(line.endsWith(": no bed till a flock comes by (Decide.choose)"), "a trek for a bed with no overworld night left in his run and the world's spawn by his house: " + line);
            check(line.contains("milestone"), "the nights ahead not from his run's splits: " + line);
            pass(stage, t, "no overworld night left on his splits, the world's spawn by his house: no trek for a bed; " + line); return true;
        }
        return true;
    }
    private static void s2339End(ClaudeEntity c) { if (s2339Spawn0 != null) { ((ServerLevel) c.level()).setDefaultSpawnPos(s2339Spawn0, 0f); s2339Spawn0 = null; } s2339On = false; s2339T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; c.getInventory().clearContent(); com.claudemod.entity.life.Splits.resetTest(c); for (var sh : ((ServerLevel) c.level()).getEntitiesOfClass(net.minecraft.world.entity.animal.Sheep.class, new net.minecraft.world.phys.AABB(new BlockPos(63400, 140, 49400)).inflate(140, 40, 140))) sh.discard(); }

    /** Stage 2298 (rehearsal s1-54ae 03:55:14: "no route to 395, 70, -255: made one (NO_DIG: 0 digs, 3 blocks put down, 26 walks)", from by his chest up through the hole in his roof and over it, his table in his doorway): his table gone, the hole in his roof as the run left it, him by his chest walking out east: his door, never up through his roof. */
    static boolean st2298(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(65000, 140, 44000); s215Tick(t, c, level, mock, o); c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 10) { if (!s2297Setup(c, level, mock, o, false)) return true; level.setBlock(s2297W(o, 382, 73, -256), Blocks.AIR.defaultBlockState(), 2 | 16); s2297To = s2297W(o, 397, 69, -255); c.tasks.add(new Task.GoTo(s2297To, 1.5)); s2297T = t[0]; return true; }
        if (s2297T == 0) return true; s2297MaxY = Math.max(s2297MaxY, c.getBlockY()); if (c.blockPosition().distSqr(s2297W(o, 389, 69, -257)) <= 1) s2297Door = true;
        if (t[0] % 10 != 0) return true;
        int over = s2297MaxY - s2297W(o, 0, 69, 0).getY();
        if (over >= 3) { String m = null; for (String m0 : s2257Said) if (m0.contains("made one") || m0.startsWith("[Claude blockage]")) m = m0; check(false, "up " + over + " over his floor on his way out (through his roof), his door " + (s2297Door ? "passed" : "never passed")); s2297End(c); return true; }
        if (c.blockPosition().distSqr(s2297To) <= 3 * 3) { check(s2297Door, "out of his house east and never through his door"); if (s2297Door) pass(stage, t, "out of his house by his door, never over his floor's height, the hole in his roof no way of his (" + (t[0] - s2297T) / 20 + " s)"); s2297End(c); return true; }
        if (t[0] - s2297T > 20 * 40) { check(false, "40 s and not out of his house: at " + c.blockPosition().toShortString() + ", doing " + c.currentTask); s2297End(c); }
        return true;
    }
    private static void s2297End(ClaudeEntity c) { s2257On = false; s2297T = 0; c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); }
    private static int s2292Lit; private static BlockPos s2292At;
    /** Stage 2292 (rehearsal s1-ae67 19:56:42: his portal at #7's old spot lit, and "enter_portal home", the step that brought him out of #8 two minutes before, still queued behind the frame's work, ran again on its record gone stale and took him straight back through the new one to the Nether). 2258 come out of #8 by his run's step, a step of his plan behind it: the portal up at his base, him in the Overworld still, the step behind it his next. */
    static boolean st2292(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(59000, 140, 44000); s2257Tick(t, c, level, mock, o);
        if (t[0] == 10) { if (!s2257Setup(c, level, mock, o, true, false, true)) return true; com.claudemod.director.BaseYard.portalFirst(c, level, s2257P7, null); s2292Lit = 0; return true; }
        if (t[0] == 14) { c.skillQueue.clear(); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "home", 1)); c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("craft", "stick", 4)); c.getInventory().add(new ItemStack(Items.OAK_PLANKS, 4));
            try { var f = com.claudemod.entity.life.PortalMap.class.getDeclaredField("entering"); f.setAccessible(true); @SuppressWarnings("unchecked") var m = (java.util.Map<java.util.UUID, Object[]>) f.get(null); if (m == null) { m = new java.util.HashMap<>(); f.set(null, m); } m.put(c.getUUID(), new Object[] {com.claudemod.entity.life.PortalMap.NETHER, c.tickCount - 100, s2257P8.id}); } catch (Exception e) { check(false, "setup: his step into #" + s2257P8.id + " not on record: " + e); return true; } // (the step that took him through: in #8 5 s ago, as his run's own)
            s2291Out(c, level); s2257T = t[0]; return true; }
        if (s2257T == 0 || t[0] % 20 != 0) return true;
        boolean gone = c.isRemoved() || c.level() != level; boolean again = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("enter_portal"));
        if (gone) { check(false, "back through a portal to the Nether " + (t[0] - s2257T) / 20 + " s out of #7" + (s2292Lit > 0 ? ", " + (t[0] - s2292Lit) / 20 + " s after his portal at his base was lit" : "")); s2257End(c); return true; }
        BlockPos lit = s2291Lit(level, s2257Hb.centre(), 24); if (lit == null) lit = s2291Lit(level, s2257Far, 16); if (lit != null && s2292Lit == 0) { s2292Lit = t[0]; s2292At = lit; }
        if (s2292Lit > 0 && t[0] - s2292Lit >= 20 * 10) { check(!again, "his portal lit at " + s2292At.toShortString() + " and the step that brought him out of #8 queued still: " + c.skillQueue);
            if (!again) pass(stage, t, "his portal lit at " + s2292At.toShortString() + ", him in the Overworld 10 s on, the step that brought him out done, next " + c.skillQueue + " (" + (t[0] - s2257T) / 20 + " s out)"); s2257End(c); return true; }
        if (t[0] - s2257T > 20 * 220) { check(false, "220 s out of #7: no portal lit; doing " + c.currentTask + ", step " + c.lastSkillLine + ", queue " + c.skillQueue); s2257End(c); }
        return true;
    }
    static void s2179Frame(ServerLevel lv, BlockPos at) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-4, -2, -3), at.offset(5, -2, 3))) lv.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-4, -1, -3), at.offset(5, 5, 3))) lv.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) { boolean edge = x == -1 || x == 2 || y == -1 || y == 3;
            lv.setBlock(at.offset(x, y, 0), edge ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.NETHER_PORTAL.defaultBlockState().setValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X), 2 | 16); }
    }
    private static BlockPos s2179Np, s2179Old;
    /** Stage 2179 (World 21: his portal #7 at 537,-18,-213, 175 off his house at 385,69,-252, linked to #8 at 58,35,-34 in the Nether; the user 12-15: "yeah it should be part of his base", one at his base "once he has a diamond pickaxe and flint and steel again", after his piles, if the trips still to come pay for it; Day to Day: "check in a stage that it links to the Nether portal he already has, and that he comes out at home on the way back"): his house stands; his lit portal 179 off it, its Nether portal 10 from where his base maps to, both on his map and walked; him at home with a diamond pick, flint and steel and the frame's obsidian, no pile. His upkeep builds a portal at his base, clear of his door, and lights it; the game's own search from it finds his Nether portal, and from that one it finds the one at his base, not the far one. */
    static boolean st2179(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47600, 140, 41000), old = o.offset(175, 0, 40); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos np = new BlockPos(Math.floorDiv(o.getX(), 8) + 10, 70, Math.floorDiv(o.getZ(), 8) - 3);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(old), 3, old); nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(np), 3, np); }
        if (t[0] == 20) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            basePlatform(level, old, 8); s2179Frame(level, old); s2179Frame(nl, np); s2179Np = np; s2179Old = old;
            var net = com.claudemod.entity.life.PortalMap.net(c); net.portals.clear(); net.edges.clear();
            var po = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, old, "him", "lit"); var pn = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, np, "him", "lit");
            po.link = pn.id; po.linkWalked = true; pn.link = po.id; pn.linkWalked = true;
            com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.director.ClaudeLife.obsTestReset(c); c.playerGoal = "beat the ender dragon";
            for (var it : new net.minecraft.world.item.Item[] {Items.DIAMOND_PICKAXE, Items.FLINT_AND_STEEL, Items.STONE_SHOVEL}) c.getInventory().add(new ItemStack(it));
            c.getInventory().add(new ItemStack(Items.OBSIDIAN, 10)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.TORCH, 16));
            ClaudeMod.LOGGER.info("[Claude test] stage 2179: {}; his far portal #{} at {}, its Nether one #{} at {} (his base maps to {}, {})", hb, po.id, old.toShortString(), pn.id, np.toShortString(), Math.floorDiv(o.getX(), 8), Math.floorDiv(o.getZ(), 8));
            return true;
        }
        if (t[0] < 30 || c.house == null || s2179Np == null) return true;
        boolean idle = c.tasks.isEmpty() && c.currentTask == null && c.skillQueue.isEmpty();
        if (idle && t[0] % 40 == 0) com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
        if (t[0] % 20 != 0) return true;
        BlockPos home = c.house.outside(); com.claudemod.entity.life.PortalMap.Portal bp = null;
        for (var p : com.claudemod.entity.life.PortalMap.net(c).portals) if (com.claudemod.entity.life.PortalMap.OW.equals(p.dim) && "lit".equals(p.state) && p.at != null && p.at.distSqr(home) <= 32 * 32 && level.getBlockState(p.at).is(Blocks.NETHER_PORTAL)) bp = p;
        if (bp == null) { if (t[0] > 20 * 300) check(false, "5 min and no portal lit at his base: queue " + c.skillQueue + ", tasks " + c.tasks.size() + " now " + c.currentTask + "; last: " + c.lastSkillLine); return true; }
        BlockPos at = bp.at; int door = (int) Math.sqrt(at.distSqr(home)); var f = c.house.facing; BlockPos dc = c.house.doorCell(); var ax = level.getBlockState(at).getValue(net.minecraft.world.level.block.NetherPortalBlock.AXIS); var al = ax == net.minecraft.core.Direction.Axis.X ? net.minecraft.core.Direction.EAST : net.minecraft.core.Direction.SOUTH;
        for (int i = -1; i <= 2; i++) { BlockPos q = at.relative(al, i); int side = f.getAxis() == net.minecraft.core.Direction.Axis.Z ? Math.abs(q.getX() - dc.getX()) : Math.abs(q.getZ() - dc.getZ()), ahead = (q.getX() - dc.getX()) * f.getStepX() + (q.getZ() - dc.getZ()) * f.getStepZ(); check(!(ahead > 0 && side < 2), "his base's portal frame at " + q.toShortString() + " stands in the walk straight out of his door at " + dc.toShortString()); }
        check(door >= 4, "his base's portal at " + at.toShortString() + " is " + door + " from his door");
        var toN = nl.getPortalForcer().findClosestPortalPosition(new BlockPos(Math.floorDiv(at.getX(), 8), at.getY(), Math.floorDiv(at.getZ(), 8)), true, nl.getWorldBorder());
        var back = level.getPortalForcer().findClosestPortalPosition(new BlockPos(s2179Np.getX() * 8, s2179Np.getY(), s2179Np.getZ() * 8), false, level.getWorldBorder());
        check(toN.isPresent() && toN.get().distSqr(s2179Np) <= 4 * 4, "from his base's portal at " + at.toShortString() + " the game finds " + toN.map(BlockPos::toShortString).orElse("no portal") + " in the Nether, not his at " + s2179Np.toShortString());
        check(back.isPresent() && back.get().distSqr(at) <= 6 * 6, "from his Nether portal at " + s2179Np.toShortString() + " the game finds " + back.map(BlockPos::toShortString).orElse("no portal") + " in the overworld, not the one at his base at " + at.toShortString() + " (the far one at " + s2179Old.toShortString() + ")");
        if (door >= 4 && toN.isPresent() && toN.get().distSqr(s2179Np) <= 4 * 4 && back.isPresent() && back.get().distSqr(at) <= 6 * 6) pass(stage, t, "his portal built at his base at " + at.toShortString() + ", " + door + " from his door, lit; in, the game finds his Nether portal at " + toN.get().toShortString() + "; back, the one at his base, not the far one (" + t[0] + " ticks)");
        c.playerGoal = ""; return true;
    }
    private static final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> s2166Was = new java.util.HashMap<>(); private static BlockPos s2166Chest, s2166Out; private static final java.util.List<BlockPos> s2166Tables = new java.util.ArrayList<>(); private static final java.util.Set<BlockPos> s2166Used = new java.util.HashSet<>(); private static boolean s2166In;
    /** Stage 2166 (Day to Day 12-15, before World 21 opens: his table at 389,69,-258 seals his only door under the eave; the practice run 14:29 went to his storage at 381,69,-252 first, cut in through his own wall and left through his roof; the yard's tidy waits for his piles): his house stands on a timed run, his table on the cell in front of its door, both of his Nether piles pending; him 8 out of the door, sent to a chest of his house and out again. A player picks his own station up the moment it's in his way and uses the door both ways: in and out by the door, the table back in his pack, no wall, roof or floor cell of his house changed. */
    static boolean st2166(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47700, 140, 41000); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 20) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.prefs.remove("house_size"); c.playerGoal = "beat the ender dragon"; c.projectOrigin = hb.centre();
            var f = hb.facing; BlockPos d = hb.doorCell(); s2166Out = d.relative(f, 8); s2166In = false; s2166Was.clear(); s2166Tables.clear(); s2166Used.clear();
            for (var e : hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.DOOR && hb.roleAt(e.getKey().below()) != com.claudemod.entity.life.HouseBlueprint.Role.DOOR) { BlockPos q = e.getKey().relative(f); check(!hb.touches(q), "setup: the cell in front of his door is his house's"); level.setBlock(q, Blocks.CRAFTING_TABLE.defaultBlockState(), 2 | 16); c.myStations.add(q.immutable()); s2166Tables.add(q.immutable()); } // (a table of his in front of each of his doors: his only way in sealed, as World 21's single door was)
            for (var e : hb.plan().entrySet()) if (!e.getValue().isAir()) s2166Was.put(e.getKey(), e.getValue().getBlock());
            s2166Chest = null; for (BlockPos q : hb.chestCells()) if (s2166Chest == null || q.distSqr(d) < s2166Chest.distSqr(d)) s2166Chest = q;
            { var cs = level.getBlockState(s2166Chest); s2166Chest = s2166Chest.relative(cs.hasProperty(net.minecraft.world.level.block.ChestBlock.FACING) ? cs.getValue(net.minecraft.world.level.block.ChestBlock.FACING) : f.getOpposite()); } // (the floor in front of it, in his room: where he stands to use it)
            check(hb.roleAt(s2166Chest) == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR && level.getBlockState(s2166Chest).isAir(), "setup: the cell in front of his chest, " + s2166Chest.toShortString() + ", isn't his room's air");
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14400.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14400, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14460, 63, 9300), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_HELMET)), at.apply(new ItemStack(Items.DIAMOND_BOOTS))));
            c.getInventory().add(new ItemStack(Items.STONE_AXE)); c.getInventory().add(new ItemStack(Items.DIRT, 16));
            c.teleportTo(level, s2166Out.getX() + 0.5, s2166Out.getY(), s2166Out.getZ() + 0.5, f.getOpposite().toYRot(), 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.tasks.clear(); c.tasks.add(new Task.GoTo(s2166Chest, 0.6));
            ClaudeMod.LOGGER.info("[Claude test] stage 2166: {} facing {}, door {}, his table(s) in front of its door(s) at {}, chest {}, him at {}", hb, f.getName(), d.toShortString(), s2166Tables, s2166Chest.toShortString(), s2166Out.toShortString());
            return true;
        }
        if (t[0] >= 22 && s2166Chest != null) for (BlockPos q : s2166Tables) if (c.blockPosition().equals(q.relative(c.house.facing.getOpposite()))) s2166Used.add(q); // (a door he walks through: the table in front of it was in his way)
        if (t[0] < 22 || s2166Chest == null || t[0] % 5 != 0) return true;
        check(com.claudemod.entity.life.DeathLog.next(c, com.claudemod.entity.life.PortalMap.NETHER) != null, "setup: his Nether piles aren't pending");
        for (var e : s2166Was.entrySet()) if (level.getBlockState(e.getKey()).getBlock() != e.getValue()) { check(false, "his house's " + e.getValue().getName().getString() + " at " + e.getKey().toShortString() + " is " + level.getBlockState(e.getKey()).getBlock().getName().getString() + " now: his way in or out went through his house, not his door (tasks " + c.tasks + ")"); return true; }
        boolean idle = c.tasks.isEmpty() && c.currentTask == null;
        if (!s2166In && c.blockPosition().equals(s2166Chest)) { s2166In = true; c.tasks.clear(); c.tasks.add(new Task.GoTo(s2166Out, 1.0)); ClaudeMod.LOGGER.info("[Claude test] stage 2166: at his chest at tick {}, out again", t[0]); return true; }
        if (s2166In && idle && c.blockPosition().distSqr(s2166Out) <= 2 * 2) {
            check(!s2166Used.isEmpty(), "in and out with no door of his walked through: " + s2166Tables);
            boolean table = s2166Used.stream().anyMatch(q -> level.getBlockState(q).is(Blocks.CRAFTING_TABLE)), inPack = c.inventory.count(s0 -> s0.is(Items.CRAFTING_TABLE)) > 0;
            check(!table, "his table still stands in front of a door he walked through: " + s2166Used);
            if (!table && !s2166Used.isEmpty()) pass(stage, t, "in to his chest and out again by his door, his table out of its way and " + (inPack ? "in his pack" : "up") + ", his house as it was, both his piles pending (" + t[0] + " ticks)");
            c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); return true;
        }
        if (idle && !s2166In) { c.tasks.add(new Task.GoTo(s2166Chest, 0.6)); }
        if (idle && s2166In) { c.tasks.add(new Task.GoTo(s2166Out, 1.0)); }
        if (t[0] > 20 * 90) check(false, "90 s and he hasn't been " + (s2166In ? "out again" : "in to his chest") + ": at " + c.blockPosition().toShortString() + ", tasks " + c.tasks + " now " + c.currentTask + "; last: " + c.lastSkillLine);
        return true;
    }
    // ---- stages 2184-2187: his litter on a standing order (Day to Day 12-15: World 21's save, "220 of his temporary blocks wait for his next stop, never dropped"; the rehearsal run's furnace at 599,63,-213) ----
    private static int s2184Down, s2184Leg; private static BlockPos s2184A, s2184B, s2184Base;
    /** A strip of stone ground from o, 130 long and 40 wide, clear above. */
    static void s2184Ground(ServerLevel level, BlockPos o) {
        for (int x = -10; x <= 120; x++) for (int z = -30; z <= 10; z++) { level.setBlock(o.offset(x, 0, z), Blocks.STONE.defaultBlockState(), 2); level.setBlock(o.offset(x, 1, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 2; y <= 12; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
    }
    /** Stage 2184 (World 21's save 12-15: "220 of his temporary blocks wait for his next stop, never dropped: a job's on (ONGOING until they say stop: beat the ender dragon) and they're not in his way (6+ off)": a standing order has no next stop, so nothing came back up unless it was in reach): on his standing order, his 4-block pillar 20 off the way of a walk 100 off, and his work keeping him on the move after it, never idle. Leaving the area, its take-up is priced and done; never "after the order". */
    static boolean st2184(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 100, 14300);
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 128; k += 16) for (int kz = -32; kz <= 0; kz += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, kz)), 2, o.offset(k, 0, kz));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000); c.getFoodData().setFoodLevel(20);
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; }
        if (t[0] == 5) {
            s2184Ground(level, o); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(140))) m.discard();
            com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 16)); c.setHealth(20); c.attempts.clear();
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; s2184Down = 0; s2184Leg = 0; s2184Base = o.offset(20, 2, -20); s2184A = o.offset(100, 2, 0); s2184B = o.offset(112, 2, 0);
            for (int y = 0; y < 4; y++) { BlockPos p = s2184Base.above(y); level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, p, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); check(com.claudemod.entity.life.TempLedger.has(c, p), "setup: his pillar block at " + p.toShortString() + " isn't on his ledger"); }
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY() + 2, o.getZ() + 0.5, -90f, 0f);
            return true;
        }
        if (t[0] < 10) return true;
        if (t[0] == 10) { c.tasks.add(new Task.GoTo(s2184A, 1.5)); return true; }
        int standing = 0; for (int y = 0; y < 4; y++) if (level.getBlockState(s2184Base.above(y)).is(Blocks.COBBLESTONE)) standing++;
        if (standing == 0 && s2184Down == 0) s2184Down = t[0];
        if (c.tasks.isEmpty() && c.currentTask == null) { s2184Leg++; c.tasks.add(new Task.GoTo(s2184Leg % 2 == 1 ? s2184B : s2184A, 1.5)); } // (his run's work keeps him going over there: never idle, no "next stop")
        if (s2184Down > 0) { pass(stage, t, "on his standing order, his pillar 20 off his way taken up as he left the area (" + (s2184Down - 10) / 20 + " s in)"); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.TempLedger.reset(c); return true; }
        if (t[0] > 10 + 20 * 150) { var e = com.claudemod.entity.life.TempLedger.entry(c, s2184Base); check(false, "150 s on his standing order and " + standing + " of his 4 pillar blocks 20 off his way still stand (ledger: " + (e == null ? "off it" : e.why + (e.deferred ? ", waiting for his next stop" : "") + (e.blocked.isEmpty() ? "" : ", " + e.blocked)) + "); he's at " + c.blockPosition().toShortString()); c.playerGoal = ""; }
        return true;
    }
    /** Stage 2185 (the same, at home: World 21's save had his blocks all round his base waiting for a stop that never came): his house stands on his standing order, his 3-block pillar 25 off its middle (out past his yard), no pile pending, by day. His base's upkeep at a calm moment at home takes it up. */
    static boolean st2185(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(47900, 140, 41000);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 20) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; com.claudemod.entity.life.TempLedger.reset(c); c.lastStep = null; c.lastSkillLine = null;
            s2184Base = o.offset(25, 0, 0); for (int y = 0; y < 3; y++) { BlockPos p = s2184Base.above(y); level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, p, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); }
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            return true;
        }
        if (t[0] < 30 || c.house == null) return true;
        if (t[0] == 30) { check(c.tasks.isEmpty() && c.currentTask == null, "setup: busy before his upkeep");
            com.claudemod.director.ClaudeLife.testUpkeep(c, mock[0]);
            boolean queued = c.tasks.stream().anyMatch(k -> k instanceof Task.Break b0 && b0.pos().getX() == s2184Base.getX() && b0.pos().getZ() == s2184Base.getZ());
            check(queued, "his base's upkeep at a calm moment at home left his pillar 25 off his house standing: tasks " + c.tasks); return true; }
        int standing = 0; for (int y = 0; y < 3; y++) if (level.getBlockState(s2184Base.above(y)).is(Blocks.COBBLESTONE)) standing++;
        if (standing == 0) { pass(stage, t, "his pillar 25 off his house taken up by his base's upkeep on his standing order (" + (t[0] - 30) / 20 + " s)"); c.playerGoal = ""; return true; }
        if (t[0] > 30 + 20 * 90) check(false, "90 s and " + standing + " of his 3 pillar blocks 25 off his house still stand; tasks " + c.tasks + " now " + c.currentTask);
        return true;
    }
    private static BlockPos s2186F; private static String s2186R;
    /** Stage 2186 (World 21 rehearsal 21:26:35 12-15: "smelt cooked_cod x5: his own furnace set down here (~54 s) beats his at 615, 63, -219 (17 on foot, 1 furnace(s) there, ~56 s)": his own set down priced at 4 s with its take-up, and it was left out): 5 raw cod, coal and a furnace on him, his own furnace 17 off on open ground. He uses his: 2 s is less than putting one down and taking it up again. */
    static boolean st2186(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 100, 14500);
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 48; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000);
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; c.blueprint = null; c.nook = null; }
        if (t[0] != 10) return true;
        s2184Ground(level, o); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
        com.claudemod.entity.life.TempLedger.reset(c); c.myStations.clear(); c.tempStations.clear(); c.getInventory().clearContent(); c.attempts.clear();
        s2186F = o.offset(17, 2, 0); level.setBlock(s2186F, Blocks.FURNACE.defaultBlockState(), 2 | 16); c.myStations.add(s2186F);
        for (var it : new ItemStack[] {new ItemStack(Items.COD, 5), new ItemStack(Items.COAL, 4), new ItemStack(Items.FURNACE), new ItemStack(Items.STONE_PICKAXE), new ItemStack(Items.COOKED_BEEF, 2)}) c.getInventory().add(it); // (2 meals: the cod is his run's food, wanted now as World 21's was; with 4+ the few raws ride home, stage 511)
        c.playerGoal = "ONGOING until they say stop: beat the ender dragon";
        com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY() + 2, o.getZ() + 0.5, -90f, 0f);
        s2186R = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "smelt", "cooked_cod", 5);
        boolean setDown = c.tasks.stream().anyMatch(k -> k instanceof Task.Place pl && pl.item() == Items.FURNACE) || !level.getBlockState(o.offset(0, 2, 0)).isAir() && level.getBlockState(o.offset(0, 2, 0)).is(Blocks.FURNACE);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 1, -4), o.offset(4, 4, 4))) if (level.getBlockState(q).is(Blocks.FURNACE)) setDown = true;
        boolean toHis = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().closerThan(s2186F, 3));
        check(!setDown, "a furnace of his set down here, his own 17 off: \"" + s2186R + "\"");
        check(toHis, "not over to his own furnace 17 off: \"" + s2186R + "\"; tasks " + c.tasks);
        if (!setDown && toHis) pass(stage, t, "his own furnace 17 off, not one set down and taken up again for 2 s: \"" + s2186R + "\"");
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; c.myStations.clear();
        return true;
    }
    private static BlockPos s2187F, s2187To; private static int s2187Gone;
    /** Stage 2187 (World 21 rehearsal 21:27:19-21:28:01 12-15: "no side job, under 2 items left in it (1)", then enter_portal, and "left his furnace at 599, 63, -213 standing": his walk-off rule skips a furnace still cooking): his own furnace set down for now beside him, its last cod still in it, coal burning; his next walk 60 off. He takes it with him, its things in his pack. */
    static boolean st2187(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 100, 14700);
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 80; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000); c.getFoodData().setFoodLevel(20);
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; c.blueprint = null; c.nook = null; }
        if (t[0] == 10) {
            s2184Ground(level, o); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(90))) m.discard();
            com.claudemod.entity.life.TempLedger.reset(c); c.myStations.clear(); c.tempStations.clear(); c.getInventory().clearContent(); c.attempts.clear(); s2187Gone = 0;
            c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.lastStep = new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1);
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY() + 2, o.getZ() + 0.5, -90f, 0f);
            s2187F = o.offset(2, 2, 0); level.setBlock(s2187F, Blocks.FURNACE.defaultBlockState(), 3); com.claudemod.entity.life.TempLedger.placed(c, level, s2187F, Blocks.FURNACE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.myStations.add(s2187F); if (!c.tempStations.contains(s2187F)) c.tempStations.add(s2187F);
            if (level.getBlockEntity(s2187F) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f) { f.setItem(0, new ItemStack(Items.COD, 1)); f.setItem(1, new ItemStack(Items.COAL, 1)); f.setItem(2, new ItemStack(Items.COOKED_COD, 4)); }
            s2187To = o.offset(60, 2, 0);
            return true;
        }
        if (t[0] < 12) return true;
        if (t[0] == 12) { c.tasks.add(new Task.GoTo(s2187To, 1.5)); return true; }
        if (s2187Gone == 0 && !level.getBlockState(s2187F).is(Blocks.FURNACE)) s2187Gone = t[0];
        boolean there = c.blockPosition().closerThan(s2187To, 4);
        if (there) {
            int cooked = c.inventory.count(s0 -> s0.is(Items.COOKED_COD)), furn = c.inventory.count(s0 -> s0.is(Items.FURNACE));
            check(s2187Gone > 0, "he walked off 60 and left his furnace at " + s2187F.toShortString() + " standing with its last cod in it");
            check(s2187Gone == 0 || furn >= 1 && cooked >= 4, "his furnace up but its things not with him: furnace " + furn + ", cooked cod " + cooked);
            if (s2187Gone > 0 && furn >= 1 && cooked >= 4) pass(stage, t, "his furnace still cooking its last cod taken up as he set off, it and its 4 cooked cod in his pack (" + (s2187Gone - 12) / 20 + " s)");
            c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; c.myStations.clear(); c.tempStations.clear(); return true;
        }
        if (t[0] > 12 + 20 * 60) check(false, "60 s and not 60 off yet: at " + c.blockPosition().toShortString() + ", tasks " + c.tasks);
        return true;
    }
    private static BlockPos s2188Dest; private static final java.util.List<BlockPos> s2188Steps = new java.util.ArrayList<>();
    /** Stage 2188 (Day to Day 12-16, on house-litter's take-behind: World 21's cave mouth, the portal trip goes back down the same cave: a step of his is never taken up while it's still his only way back): a trench 4 deep and 3 wide, its only way down and up his 3 cobble steps; him on the rim, sent along it 32 off. His steps stay: his way back up. */
    static boolean st2188(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(16000, 100, 14900);
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 48; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000); c.getFoodData().setFoodLevel(20);
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; c.blueprint = null; c.nook = null; }
        if (t[0] == 10) {
            for (int x = -8; x <= 40; x++) for (int z = -5; z <= 5; z++) { for (int y = -7; y <= -1; y++) level.setBlock(o.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2); for (int y = 0; y <= 6; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (int x = 1; x <= 36; x++) for (int z = -1; z <= 1; z++) { int deep = Math.min(x, 4); for (int y = -deep; y <= -1; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); if (x <= 3) for (int y = -4; y < -x; y++) level.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); } // (the trench: 4 deep, its floor at -5; at x 1-3 open down to the floor, only his steps standing in it)
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(60))) m.discard();
            com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); c.attempts.clear(); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.COOKED_BEEF, 8));
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f);
            s2188Steps.clear(); for (int x = 1; x <= 3; x++) { BlockPos p = o.offset(x, -1 - x, 0); level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 2); com.claudemod.entity.life.TempLedger.placed(c, level, p, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); check(com.claudemod.entity.life.TempLedger.has(c, p), "setup: his step at " + p.toShortString() + " isn't on his ledger"); s2188Steps.add(p); }
            s2188Dest = o.offset(34, -4, 0);
            return true;
        }
        if (t[0] < 12 || s2188Dest == null) return true;
        if (t[0] == 12) { c.tasks.add(new Task.GoTo(s2188Dest, 1.5)); return true; }
        int gone = 0; for (BlockPos p : s2188Steps) if (!level.getBlockState(p).is(Blocks.COBBLESTONE)) gone++;
        check(gone == 0, gone + " of his 3 steps down into the trench taken up behind him: his only way back up (" + s2188Steps + ")");
        if (gone == 0 && c.blockPosition().closerThan(s2188Dest, 3)) { pass(stage, t, "down his own steps into the trench and along it 32 off, his 3 steps left standing: his way back up (" + (t[0] - 12) / 20 + " s)"); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; return true; }
        if (t[0] > 12 + 20 * 60) check(false, "60 s and not along the trench: at " + c.blockPosition().toShortString() + ", tasks " + c.tasks);
        return true;
    }
    /** Stage 2189 (World 21, the user 12-16: "This is all because his portal is underground lol"; every rehearsal that failed after the start failed on the walk to portal #7 at 537,-18,-213, 150 over the land and 80 down a cave; Day to Day: a portal at his base priced at any moment, his piles' clocks stopped while he's away): as World 21 opens, him in the cave under his base (369,1,-245) with 5 diamonds, a water bucket, flint and no iron, lava he saw 28 off at about his depth, both his Nether piles pending, his house up top, #7 lit 170 off and 80 down under rock. His run sends him into the Nether (enter_portal): a portal at his base first, by his own price; never the walk to #7. */
    static boolean st2189(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48000, 140, 41000), far = o.offset(170, -80, 30), cave = o.offset(-15, -60, 8); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {far, cave}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] != 20) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        for (BlockPos q : BlockPos.betweenClosed(far.offset(-5, -2, -4), far.offset(6, 80, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (#7 under 80 of rock, as World 21's down its cave)
        s2179Frame(level, far); for (BlockPos q : BlockPos.betweenClosed(cave.offset(-3, -1, -3), cave.offset(3, 3, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(cave.offset(-2, 0, -2), cave.offset(2, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the cave he wakes in, under his base, the sky shut out)
        var net = com.claudemod.entity.life.PortalMap.net(c); net.portals.clear(); net.edges.clear();
        var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true;
        for (BlockPos q : BlockPos.betweenClosed(cave.offset(3, -2, -6), cave.offset(14, 6, 6))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); level.setBlock(cave.offset(8, 0, 0), Blocks.LAVA.defaultBlockState(), 2 | 16); // (the lava he saw, in the rock under his base 8 off: his hands' way to it priced; World 21's 397, 11, -245, 20 off and 8 up, is past what his way's search plans in its 500 ms, r6f-1 13:50:37)
        com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(cave.offset(8, 0, 0)); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.loadLavaSizes(c, new long[] {cave.offset(8, 0, 0).asLong(), 12}); /* (its sources as his save has them: he saw it before; BaseYard prices the frame from them) */
        java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
        com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
        com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14560, 63, 9300), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_HELMET)), at.apply(new ItemStack(Items.DIAMOND_BOOTS))));
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.BOW), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COAL, 32)}) c.getInventory().add(it); // (his Nether kit made: the choice of portal comes after it)
        c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.getFoodData().setFoodLevel(13);
        c.teleportTo(level, cave.getX() + 0.5, cave.getY(), cave.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear();
        String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1);
        boolean toFar = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(far) <= 4 * 4) || r != null && r.contains("walking to portal #" + p7.id);
        boolean base = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where())) && c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("enter_portal"));
        check(!toFar, "his run sent him into the Nether and he set off for #" + p7.id + " 170 off and 80 down: \"" + r + "\"");
        check(base, "no portal at his base first: \"" + r + "\"; queue " + c.skillQueue);
        if (!toFar && base) pass(stage, t, "in the cave under his base with his piles pending: a portal at his base first by his own price, then into the Nether (\"" + r + "\"; queue " + c.skillQueue + ")");
        c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent();
        return true;
    }
    /** Stage 2198 (rehearsal r2e-1 on 2ec54a0b, World 21 12-16 16:33:26: portal.base priced "10 obsidian made at his lava at 397, 11, -245", a pool of one source ("the pool at 397 11 -245 (top y 11, 1 cells)"); he dropped 17 into a cave for it, made 1 and fell back to #7, ~4 min lost): 2189's cave under his base, the lava he saw in the rock 8 off one source, the lava by #7 on his list too. The obsidian priced from the sources he saw: one is no frame, the rest is by #7, so by #7 now. Then the same spot a pool of 12 he saw: the portal at his base. */
    static boolean st2198(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(50200, 140, 41600), far = o.offset(170, -80, 30), cave = o.offset(-15, -60, 8), pool = cave.offset(8, 0, 0);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {far, cave}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] != 20) return true;
        var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
        for (BlockPos q : BlockPos.betweenClosed(far.offset(-5, -2, -4), far.offset(6, 80, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (#7 under 80 of rock, as World 21's down its cave)
        s2179Frame(level, far); for (BlockPos q : BlockPos.betweenClosed(cave.offset(-3, -1, -3), cave.offset(3, 3, 3))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); for (BlockPos q : BlockPos.betweenClosed(cave.offset(-2, 0, -2), cave.offset(2, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
        var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true;
        for (BlockPos q : BlockPos.betweenClosed(cave.offset(3, -2, -6), cave.offset(14, 6, 6))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); level.setBlock(pool, Blocks.LAVA.defaultBlockState(), 2 | 16); com.claudemod.entity.life.Perception.sawCell(c, level, pool); // (one source, and he saw it)
        com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(pool); com.claudemod.director.ClaudeLife.lavaSeen(c).add(far.offset(10, 0, 0)); com.claudemod.director.ClaudeLife.obsTestReset(c);
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER); java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0); // (both his Nether piles pending, as 2189: the trips his run still has)
        com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
        com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14560, 63, 9300), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_HELMET)), at.apply(new ItemStack(Items.DIAMOND_BOOTS))));
        c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(it);
        c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.getFoodData().setFoodLevel(20); c.setHealth(20f);
        c.teleportTo(level, cave.getX() + 0.5, cave.getY(), cave.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear();
        String r = com.claudemod.director.BaseYard.portalFirst(c, level, p7, null);
        boolean base = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where()));
        check(r == null && !base, "a portal at his base priced on the one lava source he saw at " + pool.toShortString() + ": \"" + r + "\"; queue " + c.skillQueue);
        c.tasks.clear(); c.skillQueue.clear();
        for (BlockPos q : BlockPos.betweenClosed(pool.offset(0, 0, -1), pool.offset(3, 0, 1))) { level.setBlock(q, Blocks.LAVA.defaultBlockState(), 2 | 16); com.claudemod.entity.life.Perception.sawCell(c, level, q); } // (the same spot a pool of 12 he saw)
        String r2 = com.claudemod.director.BaseYard.portalFirst(c, level, p7, null);
        boolean base2 = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where()));
        check(r2 != null && base2, "a pool of 12 sources he saw at " + pool.toShortString() + ", 8 off, and no portal at his base: \"" + r2 + "\"; queue " + c.skillQueue);
        if (r == null && !base && r2 != null && base2) pass(stage, t, "one source he saw: by #" + p7.id + " now; a pool of 12: \"" + r2 + "\"");
        c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c);
        return true;
    }
    private static BlockPos s2199Step, s2199Far; private static final java.util.List<BlockPos> s2199Shaft = new java.util.ArrayList<>();
    /** Stage 2199 (rehearsal r2e-1 on 2ec54a0b, World 21 12-16 16:36:53-16:37:48: he came up a shaft out of the cave under his yard beside his door (390, 65..68, -258), put a cobblestone in the ground in front of his door to climb out of it (389, 68, -258, "his build ... between, left for a way round"), and set off for #7 on his run with both his Nether piles pending: the block and the hole left by his door; Day to Day: "the user minds every stray block round his house"): his designed house, that shaft 6 deep one out and one aside of his door and the pit 2 deep two out, his cobblestone in the ground in front of it on his ledger (put down from the pit), him at his furnace in his house, a Nether pile pending, #N lit 170 off over the land, his run sending him into the Nether. Before he's off: his cobblestone up, the ground in front of his door ground again, the shaft's top 2 (what his hands fill from the rim) and the pit filled level. */
    static boolean st2199(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(51400, 140, 42800); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(170, 0, 30)), 3, o.offset(170, 0, 30));
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -9, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
            int y0 = hb.corner.getY(); var f = hb.facing; var side = f.getClockWise(); BlockPos d = hb.doorCell();
            s2199Step = new BlockPos(d.getX(), y0 - 1, d.getZ()).relative(f); s2199Shaft.clear(); // (World 21's 389, 68, -258: in the ground in front of his door)
            BlockPos sh = s2199Step.relative(side); for (int k = 1; k <= 6; k++) { BlockPos q = new BlockPos(sh.getX(), y0 - k, sh.getZ()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2199Shaft.add(q); } // (World 21's 390, 65..68, -258: his way up out of the cave)
            for (int k = 1; k <= 2; k++) { BlockPos q = new BlockPos(d.getX(), y0 - k, d.getZ()).relative(f, 2); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); s2199Shaft.add(q); } // (World 21's 389, 67..68, -259: the pit he fell in after his table, two out of his door)
            { BlockPos pit = new BlockPos(d.getX(), y0 - 2, d.getZ()).relative(f, 2); c.teleportTo(level, pit.getX() + 0.5, pit.getY(), pit.getZ() + 0.5, 0f, 0f); } // (down in the pit, as he put it there to climb out)
            level.setBlock(s2199Step, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.reset(c); com.claudemod.entity.life.TempLedger.placed(c, level, s2199Step, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState());
            check(com.claudemod.entity.life.TempLedger.has(c, s2199Step), "setup: his cobblestone at " + s2199Step.toShortString() + " isn't on his ledger");
            s2199Far = o.offset(170, 0, 30); s2179Frame(level, s2199Far); var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, s2199Far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(s2199Far.getX(), 8), 70, Math.floorDiv(s2199Far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true;
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c);
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_SHOVEL), new ItemStack(Items.DIRT, 31), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 14), new ItemStack(Items.FLINT_AND_STEEL)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.nextPlanTick = c.tickCount + 20 * 600; c.attempts.counters.put("tripStashAt", c.tickCount);
            BlockPos ho = d.relative(f.getOpposite()); c.teleportTo(level, ho.getX() + 0.5, ho.getY(), ho.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1));
            ClaudeMod.LOGGER.info("[Claude test] stage 2199: door {} facing {}, his cobblestone {}, the shaft {}..{}, #{} at {}", d.toShortString(), f.getName(), s2199Step.toShortString(), s2199Shaft.get(0).toShortString(), s2199Shaft.get(5).toShortString(), p7.id, s2199Far.toShortString());
            return true;
        }
        if (t[0] < 20 || c.house == null || s2199Step == null || t[0] % 10 != 0) return true;
        net.minecraft.world.level.block.state.BlockState st = level.getBlockState(s2199Step); boolean stepOk = !st.is(Blocks.COBBLESTONE) && !st.getCollisionShape(level, s2199Step).isEmpty();
        int open = 0; for (int k : new int[] {0, 1, 6, 7}) if (level.getBlockState(s2199Shaft.get(k)).getCollisionShape(level, s2199Shaft.get(k)).isEmpty()) open++;
        double off = Math.sqrt(c.blockPosition().distSqr(c.house.centre()));
        if (stepOk && open == 0) { pass(stage, t, "before he's off for the Nether: his cobblestone in front of his door up and the ground there " + st.getBlock().getName().getString() + ", the shaft beside it and the pit in front filled level (" + (t[0] - 20) / 20 + " s in, him " + (int) off + " off his house)"); s2199End(c); return true; }
        if (off > 30 || t[0] > 20 + 20 * 120) { check(false, (off > 30 ? "off for the Nether, " + (int) off + " from his house," : "120 s in,") + " with his yard by his door left: " + (st.is(Blocks.COBBLESTONE) ? "his cobblestone still in the ground in front of it" : st.getCollisionShape(level, s2199Step).isEmpty() ? "a hole in front of it where his cobblestone was" : "the ground in front of it right") + ", " + open + " of the shaft's top 2 cells and the pit's 2 open (ledger: " + (com.claudemod.entity.life.TempLedger.entry(c, s2199Step) == null ? "off it" : com.claudemod.entity.life.TempLedger.entry(c, s2199Step).why + " " + com.claudemod.entity.life.TempLedger.entry(c, s2199Step).blocked) + "; doing " + c.currentTask + ", step " + c.lastSkillLine + ")"); s2199End(c); }
        return true;
    }
    private static void s2199End(ClaudeEntity c) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); s2199Step = null; }
    private static final java.util.List<BlockPos> s2210Pit = new java.util.ArrayList<>(), s2210Steps = new java.util.ArrayList<>(); private static int s2210Phase = -1, s2210In; private static BlockPos s2210Far; private static boolean s2210Wait, s2210Sand;
    /** Stage 2218 (rehearsal s1-f155 on f1557626, World 21 12-17 08:09:46: "fill them now ~68 s (34 hole cell(s) by his house, on a timed run)", the pit's cap over its hollow queued as sand, the ground by it being sand; "a falling block with nothing under it", 5 PLACE_REPEAT, most of the run's 25 CONFLICTs, sand left about his yard): 2210 with the pit ringed by sand, 16 sand, 2 dirt and 64 cobblestone on him. Before he's off: the pit's top 2 filled level, its cap over the hollow something that holds. */
    /** Stage 2214 (rehearsal s1-2b63 on 2b637f69 12-17 00:44:33: his fill on leaving set going with him in his house, 2 in and 1 aside of his door at 388, 69, -255; its take-up of his step over the pit at 389, 68, -258 ran from in there into his wall and door, "is in the way" three times, CONFLICT, his step left): 2210 with him in his house where his own wall stands on the line to his step, his house off his record of his builds (World 21's went up before it was kept), his walk off set going at tick 11 of 20, the check 3 ticks in. On main the fill from in there leaves the cell under his step open (no face in sight, 2213's cause); the wall-and-door chain itself doesn't come up in this house. His yard put right all the same. */
    /** Stage 2213 (Day to Day 12-17, a red 2210 in a batch on 29ba29cd: BaseYard.leavingYard ran at tick % 20 == 14, the batch began the stage at tick 1899, the check came 15 ticks into his walk with him a step out of his door; his step over the pit came up first and the cell under it gave up "NO_FACE"; 6 ticks in, him in his doorway, it passed): 2210 with his walk off set going when his tick is 19 of 20, the check 15 ticks in. The same yard put right before he's off, wherever the tick falls. */
    /** Stage 2210 (Day to Day 12-16, the pristine World 21 save under rehearsal r2e-1: a pit under his north eave along his front wall from his door (389..393, 64..68, -258), an old shaft off it under his wall (391..392, 59..66, -257/-256); r2e-1 climbed out through them, left his steps there (3 cobblestone up the shaft at 391, 60..62, -257, 1 in the pit at 392, 66, -258, 1 at 389, 68, -258 where his table stood over the pit on nothing) and set off for #7 with both Nether piles pending. 2171's holes are two out of his door, none under his eave; his eave's cells kept that row out of his yard's walk till f0bf1e80, and with it the walk off his blocks under his house bent his house's rule and dug under his wall): his designed house, that pit 5 deep, that shaft, his 5 steps on his ledger, a Nether pile pending, #N lit 170 off, his run sending him into the Nether from his furnace in his house. Before he's off: his block at his table's spot made ground, the pit's top 2 filled level from the rim (the hollow under shut in), his pillar down the shaft left under his house, his house as it was. */
    static boolean st2210(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52000, 140, 43400); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(170, 0, 30)), 3, o.offset(170, 0, 30));
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
            int y0 = hb.corner.getY(); var f = hb.facing; BlockPos d = hb.doorCell(); var along = hb.touches(d.relative(f.getClockWise(), 4)) ? f.getClockWise() : f.getCounterClockWise(); // (his front wall runs on 4 past his door that way: World 21's 389 to 393)
            s2210Pit.clear(); s2210Steps.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int s = 0; s <= 4; s++) for (int k = 1; k <= 5; k++) { BlockPos q = new BlockPos(d.getX(), y0 - k, d.getZ()).relative(f).relative(along, s); check(!hb.touches(q), "setup: a pit cell in his house " + q.toShortString()); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (k <= 2) s2210Pit.add(q.immutable()); } // (under his eave; its top 2 in his hands' reach from the rim)
            if (s2210Sand) for (BlockPos q : s2210Pit) for (var dd : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos n0 = q.relative(dd); if (!s2210Pit.contains(n0) && !hb.touches(n0) && !level.getBlockState(n0.below()).getCollisionShape(level, n0.below()).isEmpty()) level.setBlock(n0, Blocks.SAND.defaultBlockState(), 2 | 16); } // (2218: the ground by the pit sand, World 21's yard by the shore)
            for (int s = 2; s <= 3; s++) for (int in = 0; in <= 1; in++) for (int k = 3; k <= 10; k++) { BlockPos q = new BlockPos(d.getX(), y0 - k, d.getZ()).relative(along, s).relative(f.getOpposite(), in); if (!hb.touches(q)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); } // (the old shaft under his wall, open to the pit)
            java.util.function.Consumer<BlockPos> step = q -> { c.teleportTo(level, q.getX() + 0.5, q.getY() + 1, q.getZ() + 0.5, 0f, 0f); level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); check(com.claudemod.entity.life.TempLedger.has(c, q), "setup: his step at " + q.toShortString() + " isn't on his ledger"); s2210Steps.add(q.immutable()); };
            BlockPos sh = new BlockPos(d.getX(), y0, d.getZ()).relative(along, 2); for (int k = 9; k >= 7; k--) step.accept(sh.below(k)); // (391, 60..62, -257: his pillar up the shaft)
            step.accept(new BlockPos(d.getX(), y0 - 3, d.getZ()).relative(f).relative(along, 3)); // (392, 66, -258: a step in the pit)
            step.accept(new BlockPos(d.getX(), y0 - 1, d.getZ()).relative(f)); // (389, 68, -258: where his table stood over the pit)
            BlockPos far = o.offset(170, 0, 30); s2179Frame(level, far); var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true;
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c);
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_SHOVEL), s2210Sand ? new ItemStack(Items.SAND, 16) : new ItemStack(Items.DIRT, 31), s2210Sand ? new ItemStack(Items.DIRT, 2) : ItemStack.EMPTY, new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 14), new ItemStack(Items.FLINT_AND_STEEL)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.nextPlanTick = c.tickCount + 20 * 600; c.attempts.counters.put("tripStashAt", c.tickCount);
            BlockPos in = d.relative(f.getOpposite()); if (s2210In == 1) { BlockPos stepAt = s2210Steps.get(4); in = null; for (int k = 1; k <= 3 && in == null; k++) for (int s = -3; s <= 3 && in == null; s++) { BlockPos q = d.relative(f.getOpposite(), k).relative(along, s); var r0 = hb.roleAt(q); if (!(r0 == null || r0 == com.claudemod.entity.life.HouseBlueprint.Role.INTERIOR) || !com.claudemod.entity.life.PlaceAim.standable(level, q)) continue; BlockPos hit = level.clip(new net.minecraft.world.level.ClipContext(net.minecraft.world.phys.Vec3.atBottomCenterOf(q).add(0, 1.62, 0), net.minecraft.world.phys.Vec3.atCenterOf(stepAt), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, c)).getBlockPos(); if (!hit.equals(stepAt) && hb.touches(hit) && !hit.equals(d)) in = q.immutable(); } check(in != null, "setup: no floor of his house whose line to his step crosses his wall"); if (in == null) return true; final var hb0 = hb; com.claudemod.entity.life.TempLedger.builtCells(c).keySet().removeIf(hb0::touches); } /* (2214: a floor cell of his house whose line to his step runs into his own wall: World 21's 388, 69, -255) */ c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; // (2214: 2 in and 1 aside of his door, his wall and door on the line to his step)
            s2210Far = far; s2210Wait = s2210Phase >= 0; if (!s2210Wait) c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1)); // (2213: his walk set going on a tick phase, below)
            ClaudeMod.LOGGER.info("[Claude test] stage 2210: door {} facing {}, the pit {}..{}, the shaft from {}, his steps {}, #{} at {}", d.toShortString(), f.getName(), s2210Pit.get(0).toShortString(), s2210Pit.get(s2210Pit.size() - 1).toShortString(), sh.below(10).toShortString(), s2210Steps, p7.id, far.toShortString());
            return true;
        }
        if (s2210Wait && c.house != null && c.tickCount % 20 == s2210Phase) { s2210Wait = false; c.tasks.add(new Task.GoTo(s2210Far, 1.5)); ClaudeMod.LOGGER.info("[Claude test] stage 2210: his walk to #N set going at his tick {} ({} of 20)", c.tickCount, c.tickCount % 20); }
        if (t[0] < 20 || c.house == null || s2210Pit.isEmpty() || t[0] % 10 != 0) return true;
        s215Intact(level, c, "2210");
        BlockPos spot = s2210Steps.get(4); var st = level.getBlockState(spot); boolean spotOk = !st.is(Blocks.COBBLESTONE) && !st.getCollisionShape(level, spot).isEmpty();
        int open = s2171Open(level, s2210Pit); double off = Math.sqrt(c.blockPosition().distSqr(c.house.centre()));
        if (spotOk && open == 0) { int shaft = 0; for (BlockPos q : s2210Steps.subList(0, 3)) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) shaft++; java.util.Set<String> cap = new java.util.TreeSet<>(); for (BlockPos q : s2210Pit) cap.add(level.getBlockState(q).getBlock().getName().getString()); pass(stage, t, "before he's off for the Nether: his block at his table's spot made " + st.getBlock().getName().getString() + ", the pit's top 2 filled level from the rim (" + cap + "), " + shaft + " of his 3 shaft steps left under his house (" + (t[0] - 20) / 20 + " s, him " + (int) off + " off his house)"); s2210End(c); return true; }
        if (off > 30 || t[0] > 20 + 20 * 120) { StringBuilder sb = new StringBuilder(); for (BlockPos q : s2210Steps) { var e = com.claudemod.entity.life.TempLedger.entry(c, q); sb.append(" ").append(q.toShortString()).append("=").append(level.getBlockState(q).getBlock().getName().getString()).append(e == null ? " (off his ledger)" : " (" + e.why + (e.blocked.isEmpty() ? "" : ", " + e.blocked) + ")"); }
            check(false, (off > 30 ? "off for the Nether, " + (int) off + " from his house," : "120 s in,") + " with his yard under his eave: " + open + " of the pit's top " + s2210Pit.size() + " cells open, his table's spot " + st.getBlock().getName().getString() + "; his steps:" + sb + "; doing " + c.currentTask + ", step " + c.lastSkillLine); s2210End(c); }
        return true;
    }
    private static void s2210End(ClaudeEntity c) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); s2210Pit.clear(); }
    private static final java.util.List<BlockPos> s2211Pit = new java.util.ArrayList<>(); private static BlockPos s2211Spot;
    /** Stage 2211 (counted rehearsal run 1 on 091b9554, World 21 12-16 21:17:20: his walk into his house put dirt over the old pit under his eave at 389, 68, -258, his ledger left it "for a way round", and he set off for #7 with it floating over the pit. His house's design had its chimney carried up the roof on load, his house work waits on his piles, so its shell never stood all run: his yard's upkeep read it as going up and his fill on leaving never ran): his designed house short 3 blocks of its shell and not marked built, the pit under his eave 5 deep, his dirt over its end by his door on his ledger, a Nether pile pending, #N lit 170 off, his run sending him into the Nether from his furnace. Before he's off: the dirt is ground with the pit under it filled, the pit's top 2 filled level. */
    static boolean st2211(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52600, 140, 43400); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(170, 0, 30)), 3, o.offset(170, 0, 30));
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 10) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-30, -12, -30), o.offset(30, -4, 30))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (ground under the platform, as land has)
            java.util.List<BlockPos> shell = new java.util.ArrayList<>(); for (var e : hb.cells().entrySet()) if (e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.ROOF || e.getValue() == com.claudemod.entity.life.HouseBlueprint.Role.WALL) shell.add(e.getKey());
            shell.sort(java.util.Comparator.comparingInt((BlockPos q) -> -q.getY())); for (BlockPos q : shell.subList(0, 3)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); hb.built = false; // (World 21's: its design grown on load, never built up to it)
            check(!hb.shellStands(level), "setup: his house's shell still stands");
            int y0 = hb.corner.getY(); var f = hb.facing; BlockPos d = hb.doorCell(); var along = hb.touches(d.relative(f.getClockWise(), 4)) ? f.getClockWise() : f.getCounterClockWise();
            s2211Pit.clear(); com.claudemod.entity.life.TempLedger.reset(c);
            for (int s = 0; s <= 4; s++) for (int k = 1; k <= 5; k++) { BlockPos q = new BlockPos(d.getX(), y0 - k, d.getZ()).relative(f).relative(along, s); level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); if (k <= 2) s2211Pit.add(q.immutable()); } // (the pit under his eave)
            s2211Spot = new BlockPos(d.getX(), y0 - 1, d.getZ()).relative(f); { BlockPos below = s2211Spot.below(2); c.teleportTo(level, below.getX() + 0.5, below.getY(), below.getZ() + 0.5, 0f, 0f); } // (down in the pit after his table, as he put it there)
            level.setBlock(s2211Spot, Blocks.DIRT.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, s2211Spot, Blocks.DIRT.defaultBlockState(), Blocks.AIR.defaultBlockState());
            check(com.claudemod.entity.life.TempLedger.has(c, s2211Spot), "setup: his dirt at " + s2211Spot.toShortString() + " isn't on his ledger");
            BlockPos far = o.offset(170, 0, 30); s2179Frame(level, far); var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true;
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.obsTestReset(c);
            BlockPos pile = p8.at.offset(30, 0, 20); java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, st0); // (his pile by #N's Nether end, the run to it the next thing: his house work on hold for it, as World 21's)
            com.claudemod.entity.life.DeathLog.died(c, nl, pile, java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS)), at.apply(new ItemStack(Items.DIAMOND_SWORD))));
            check(com.claudemod.entity.life.DeathLog.next(c, level.dimension().location().getPath()) != null, "setup: his Nether pile isn't the next to go for: his house work not on hold for it");
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.STONE_SHOVEL), new ItemStack(Items.DIRT, 13), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 14), new ItemStack(Items.FLINT_AND_STEEL)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.nextPlanTick = c.tickCount + 20 * 600; c.attempts.counters.put("tripStashAt", c.tickCount);
            BlockPos in = d.relative(f.getOpposite()); c.teleportTo(level, in.getX() + 0.5, in.getY(), in.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("enter_portal", "", 1));
            ClaudeMod.LOGGER.info("[Claude test] stage 2211: door {} facing {}, shell short {}, his dirt {}, the pit {}..{}, #{} at {}", d.toShortString(), f.getName(), shell.subList(0, 3), s2211Spot.toShortString(), s2211Pit.get(0).toShortString(), s2211Pit.get(s2211Pit.size() - 1).toShortString(), p7.id, far.toShortString());
            return true;
        }
        if (t[0] < 20 || c.house == null || s2211Spot == null || t[0] % 10 != 0) return true;
        var st = level.getBlockState(s2211Spot); boolean spotOk = !st.getCollisionShape(level, s2211Spot).isEmpty() && !com.claudemod.entity.life.TempLedger.has(c, s2211Spot) && !level.getBlockState(s2211Spot.below()).getCollisionShape(level, s2211Spot.below()).isEmpty();
        int open = s2171Open(level, s2211Pit); double off = Math.sqrt(c.blockPosition().distSqr(c.house.centre()));
        if (spotOk && open == 0) { pass(stage, t, "before he's off for the Nether: his dirt over the pit by his door ground now (" + st.getBlock().getName().getString() + " on " + level.getBlockState(s2211Spot.below()).getBlock().getName().getString() + "), the pit's top 2 filled level from the rim, his house a few blocks short of its shell (" + (t[0] - 20) / 20 + " s, him " + (int) off + " off his house)"); s2211End(c); return true; }
        if (off > 30 || t[0] > 20 + 20 * 120) { var e = com.claudemod.entity.life.TempLedger.entry(c, s2211Spot);
            check(false, (off > 30 ? "off for the Nether, " + (int) off + " from his house," : "120 s in,") + " with his yard under his eave: " + open + " of the pit's top " + s2211Pit.size() + " cells open, his spot " + st.getBlock().getName().getString() + " over " + level.getBlockState(s2211Spot.below()).getBlock().getName().getString() + (e == null ? " (off his ledger)" : " (his " + e.why + (e.blocked.isEmpty() ? "" : ", " + e.blocked) + ")") + "; doing " + c.currentTask + ", step " + c.lastSkillLine); s2211End(c); }
        return true;
    }
    private static void s2211End(ClaudeEntity c) { c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); s2211Spot = null; }
    private static BlockPos s2212Far, s2212Step; private static int s2212T0, s2212Seen; private static boolean s2212Queued;
    /** Stage 2212 (counted rehearsal run 1 on 091b9554, World 21 12-16 21:31:49: on his walk to #7 a ledge 2 high on the snow, his walk's way up it put a cobbled deepslate under him at 593, 64, -206 "to take back up", and it stood there: his ledger skipped it while his legs climbed by it, then it was 5 under him and out of reach, 48 off in 16 s): flat stone, a ledge 2 high across his way 64 wide and the ground rising on past it 5 more, his walk on his standing order in legs as his route's (the top of the ledge, up the rise, 44 on), cobbled deepslate in his pack. His step's take-up queued as it goes down, and once he's on along the top no block of his at the foot of the ledge. */
    static boolean st2212(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53200, 120, 43400);
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 64; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(6000); c.getFoodData().setFoodLevel(20);
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(80, 30, 80))) m.discard();
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; }
        if (t[0] == 5) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -3, -32), o.offset(60, -1, 32))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -32), o.offset(60, 8, 32))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(4, 0, -32), o.offset(60, 1, 32))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (the ledge: 2 up from x+4 on, the whole width)
            for (int k = 1; k <= 5; k++) for (BlockPos q : BlockPos.betweenClosed(o.offset(4 + k, 2, -32), o.offset(60, 1 + k, 32))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (and up on past it, a block a step: World 21's 593, 66 -> 71)
            com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); c.attempts.clear();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLED_DEEPSLATE, 29), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(it); c.setHealth(20);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; s2212Far = o.offset(48, 7, 0); s2212T0 = 0; s2212Step = null; s2212Seen = 0; s2212Queued = false;
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f);
            return true;
        }
        if (t[0] < 10) return true;
        if (t[0] == 10) { c.tasks.add(new Task.GoTo(o.offset(4, 2, 0), 1.5)); c.tasks.add(new Task.GoTo(o.offset(12, 7, 0), 1.5)); c.tasks.add(new Task.GoTo(s2212Far, 1.5)); return true; } // (his route's legs: onto the ledge, up the rise, on)
        if (s2212Step == null) { for (BlockPos q : BlockPos.betweenClosed(o.offset(0, 0, -6), o.offset(5, 1, 6))) if (level.getBlockState(q).is(Blocks.COBBLED_DEEPSLATE)) { s2212Step = q.immutable(); s2212Seen = t[0]; } }
        else if (t[0] == s2212Seen + 2) { s2212Queued = c.tasks.contains(new Task.Break(s2212Step)) || new Task.Break(s2212Step).equals(c.currentTask) || !level.getBlockState(s2212Step).is(Blocks.COBBLED_DEEPSLATE);
            if (!s2212Queued) { check(false, "his walk's step up the ledge at " + s2212Step.toShortString() + " went down with no take-up queued: left to his leaving pass, which his legs climbing by it skip and a quick climb on out of reach misses (r1 21:31:49); queue " + c.tasks); s2212End(c); return true; } }
        if (t[0] % 10 != 0) return true;
        java.util.List<BlockPos> his = new java.util.ArrayList<>(); for (BlockPos q : BlockPos.betweenClosed(o.offset(0, 0, -6), o.offset(5, 2, 6))) if (level.getBlockState(q).is(Blocks.COBBLED_DEEPSLATE)) his.add(q.immutable());
        BlockPos me = c.blockPosition(); boolean on = me.getX() >= o.getX() + 20 && me.getY() >= o.getY() + 7;
        if (on && s2212T0 == 0) s2212T0 = t[0];
        if (on && his.isEmpty() && s2212Queued) { pass(stage, t, "up the ledge by his own step at " + s2212Step.toShortString() + ", its take-up queued as it went down, taken up from the top of the climb, him on along the top (" + (t[0] - 10) / 20 + " s)"); s2212End(c); return true; }
        if (on && his.isEmpty() && s2212Step != null && !s2212Queued) { check(false, "his step at " + s2212Step.toShortString() + " came up, but its take-up wasn't queued as it went down: left to his leaving pass, which a quick climb on past it misses (r1 21:31:49)"); s2212End(c); return true; }
        if (s2212T0 > 0 && t[0] - s2212T0 > 20 * 20 || t[0] > 10 + 20 * 120) { check(false, (s2212T0 > 0 ? "on along the top 20 s," : "120 s,") + " him at " + me.toShortString() + ", his block(s) at the foot of the ledge standing: " + his + " (ledger: " + (his.isEmpty() || com.claudemod.entity.life.TempLedger.entry(c, his.get(0)) == null ? "off it" : com.claudemod.entity.life.TempLedger.entry(c, his.get(0)).why + " " + com.claudemod.entity.life.TempLedger.entry(c, his.get(0)).blocked) + "); doing " + c.currentTask); s2212End(c); }
        return true;
    }
    private static void s2212End(ClaudeEntity c) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); s2212Far = null; }
    private static final java.util.List<BlockPos> s2217Box = new java.util.ArrayList<>(); private static final java.util.List<net.minecraft.world.entity.Mob> s2217M = new java.util.ArrayList<>(); private static int s2217T0;
    /** Stage 2217 (stage 2554 on 852aef2b, its run 2, 12-17 02:41:41: up his 3-high tower walled in by 14 blocks, by day, "his cover at 61017, 4, 52412 stays up: 3 hostile(s) he knows of within 12 (first Zombie 3 off), 13 block(s) left standing on his list for later", and 0.2 s on "cleaning up: taking down his pillar (17 blocks)" had 10 of the 14 out with all three still there; live s1-852a 01:53:32 the same pass opened his box): him idle in his box on his tower by day, its wait and teardown off his queue as the gate leaves them, three husks he knows of at the tower's foot. For 15 s his box stands; with them gone, within 30 s it comes down. */
    static boolean st2217(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(54200, 120, 43400), P = o.above(3);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 2, o);
        level.setDayTime(3000); c.getFoodData().setFoodLevel(20);
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(40, 20, 40))) if (!s2217M.contains(m)) m.discard();
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; c.nextPlanTick = c.tickCount + 20 * 600; }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2217M.forEach(m -> m.discard()); s2217M.clear(); s2217Box.clear(); s2217T0 = -1; }
        if (t[0] >= 8 && s2217T0 < 0) {
            if (!level.isPositionEntityTicking(o)) { if (t[0] > 20 * 20) { s2217End(c, level); check(false, "setup: his box's chunk never came in for its entities"); } return true; } /* (a husk added before its chunk's entities are in is in nobody's sight: "in level false", 2217's first runs 12-17) */
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -3, -12), o.offset(12, -1, 12))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -12), o.offset(12, 10, 12))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); c.attempts.clear(); c.pillarBlocks.clear();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(it); c.setHealth(20);
            for (int k = 0; k < 3; k++) { level.setBlock(o.above(k), Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); c.pillarBlocks.addFirst(o.above(k).immutable()); } // (his tower)
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, P.getX() + 0.5, P.getY(), P.getZ() + 0.5, -90f, 0f); c.fallDistance = 0;
            for (int y = -1; y <= 1; y++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) s2217Box.add(P.above(y).relative(d).immutable()); s2217Box.add(P.above(2).north()); s2217Box.add(P.above(2)); // (2554's box: three rings from the tower's top block up, a lid off the north wall)
            java.util.List<Task> hut = new java.util.ArrayList<>(); for (BlockPos q : s2217Box) hut.add(new Task.Place(q, Items.COBBLESTONE)); hut.add(new Task.Wait(600, false)); for (int i = s2217Box.size() - 1; i >= 0; i--) hut.add(new Task.Break(s2217Box.get(i))); hut.add(new Task.Pillar(-1));
            for (BlockPos q : s2217Box) { level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); c.pillarBlocks.addFirst(q); }
            try { for (var kv : new Object[][] {{"digInAt", P.immutable()}, {"digInTick", c.tickCount}, {"digInRise", 3}, {"digInTasks", hut}}) { var fl = c.work.getClass().getDeclaredField((String) kv[0]); fl.setAccessible(true); fl.set(c.work, kv[1]); } } catch (Exception e) { check(false, "setup: his cover's state not set (" + e + ")"); } /* (his cover's own record, none of it queued: as the gate's dropCover leaves it) */
            BlockPos[] at = {o.offset(-2, 0, 0), o.offset(2, 0, 1), o.offset(1, 0, 3)};
            for (BlockPos a : at) { var m = net.minecraft.world.entity.EntityType.HUSK.create(level); if (m == null) continue; m.moveTo(a.getX() + 0.5, a.getY(), a.getZ() + 0.5, 0f, 0f); m.setNoAi(true); m.setPersistenceRequired(); level.addFreshEntity(m); s2217M.add(m); } // (husks: still in the sun, as 2554's three in the cave)
            for (var m : s2217M) com.claudemod.entity.life.Perception.felt(c, m); // (heard at his tower's foot from the first, as 2554's)
            s2217T0 = t[0]; boolean day = com.claudemod.director.ClaudeLife.dayHere(level), known = !com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, c.getBoundingBox().inflate(12), m -> m.isAlive()).isEmpty(), in = c.blockPosition().equals(P);
            if (!day || !known || !in || s2217M.size() < 3) { String why = "setup: " + (!day ? "it isn't day" : !known ? "the husks at his tower's foot aren't known to him (" + s2217M.stream().map(m -> (m.isAlive() ? "alive" : "dead " + m.getRemovalReason()) + " in level " + (level.getEntity(m.getId()) == m) + " " + (int) m.distanceTo(c) + " off aware " + com.claudemod.entity.life.Perception.aware(c, m)).toList() + ", him at " + c.blockPosition().toShortString() + ")" : !in ? "he isn't in his box (at " + c.blockPosition().toShortString() + ")" : "the husks weren't made"); s2217End(c, level); check(false, why); }
            return true; }
        if (s2217T0 < 0) return true;
        if (t[0] % 10 == 0) for (var m : s2217M) if (m.isAlive()) com.claudemod.entity.life.Perception.felt(c, m);
        int out = 0; for (BlockPos q : s2217Box) if (!level.getBlockState(q).is(Blocks.COBBLESTONE)) out++;
        if (!s2217M.isEmpty()) {
            if (out > 0) { String why = out + " of his box's " + s2217Box.size() + " blocks out " + (t[0] - s2217T0) / 20.0 + " s in, the three husks he knows of at his tower's foot: " + com.claudemod.entity.life.MindLog.lastAbout("cleaning up") + "; doing " + c.currentTask + ", " + c.tasks.size() + " queued"; s2217End(c, level); check(false, why); }
            if (t[0] - s2217T0 >= 20 * 15) { s2217M.forEach(m -> m.discard()); s2217M.clear(); s2217T0 = t[0]; }
            return true;
        }
        if (out == s2217Box.size()) { String how = "his box stood 15 s with the husks by it, and was down " + (t[0] - s2217T0) / 20.0 + " s after they were gone"; s2217End(c, level); pass(stage, t, how); return true; }
        if (t[0] - s2217T0 > 20 * 30) { String why = "the husks gone 30 s and " + (s2217Box.size() - out) + " of his box's " + s2217Box.size() + " blocks still standing: " + com.claudemod.entity.life.MindLog.lastAbout("his pillar") + "; doing " + c.currentTask + ", " + c.tasks.size() + " queued"; s2217End(c, level); check(false, why); }
        return true;
    }
    private static void s2217End(ClaudeEntity c, ServerLevel level) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.work.forgetFight(); com.claudemod.entity.life.TempLedger.reset(c); c.pillarBlocks.clear(); c.getInventory().clearContent(); s2217M.forEach(m -> m.discard()); s2217M.clear(); level.setDayTime(6000); }
    private static final java.util.List<BlockPos> s2215Cover = new java.util.ArrayList<>(); private static BlockPos s2215O; private static boolean s2215Mob;
    /** Stage 2216 (the same, s1-2b63 00:46:35: a creeper heard 10 to 13 off as he left his cover): 2215 with a zombie in sight 14 off him, within 16 of his walls, held still. His cover kept for it while he holds there; off for good, it shelters him from nothing again: his walls up all the same, the zombie in the price. */
    /** Stage 2215 (rehearsal s1-2b63 on 2b637f69 12-17 00:46:35-56, at night: on his walk to #7 he held in his cover on a pillar 3 high by the portal's cave, walls round its top (524..526, 68..71, -223..-225); his walk dug down through the pillar and put it back as his build, and he walked off, 80 down and through #7: 14 cobblestone at the surface, LITTER. His ledger keeps his blocks out in the open at night for daylight, but that walk was for good): flat stone at night, his pillar 3 high standing, his cover's walls round its top on his ledger, him on the ground beside the pillar, his walk on his standing order to a spot 100 off. Before he's 24 off: his walls up, priced with the dark in it. */
    static boolean st2215(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(53800, 120, 43400); s2215O = o;
        if (t[0] == 1 || t[0] % 10 == 0) for (int k = -16; k <= 112; k += 16) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o.offset(k, 0, 0)), 2, o.offset(k, 0, 0));
        c.nextPlanTick = c.tickCount + 20 * 600; level.setDayTime(18000); c.getFoodData().setFoodLevel(20);
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(o).inflate(120, 30, 40))) if (!(s2215Mob && m.isNoAi())) m.discard();
        if (t[0] <= 6) { c.prefs.put("stay_close", "no"); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.commandActive = false; c.house = null; }
        if (t[0] == 5) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, -3, -8), o.offset(110, -1, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-12, 0, -8), o.offset(110, 8, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); c.attempts.clear();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(it); c.setHealth(20); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)); c.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)); // (geared for the night: his walk off priced with the dark, "go"; an ungeared one is held by the night's price, Day to Day 12-17, stage 2622)
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon";
            for (int k = 0; k <= 2; k++) level.setBlock(o.above(k), Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); // (his pillar, put back as his build after his walk dug down through it: World 21's 525, 66..68, -224)
            com.claudemod.entity.life.Watchdog.teleported(c); c.teleportTo(level, o.getX() + 0.5, o.getY() + 3, o.getZ() + 0.5, 0f, 0f); // (on its top, as he put his walls up)
            s2215Cover.clear(); for (int k = 2; k <= 4; k++) { c.teleportTo(level, o.getX() + 0.5, o.getY() + k - 1, o.getZ() + 0.5, 0f, 0f); for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = o.relative(d).above(k); level.setBlock(q, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16); com.claudemod.entity.life.TempLedger.placed(c, level, q, Blocks.COBBLESTONE.defaultBlockState(), Blocks.AIR.defaultBlockState()); check(com.claudemod.entity.life.TempLedger.has(c, q), "setup: his wall at " + q.toShortString() + " isn't on his ledger"); check("cover".equals(com.claudemod.entity.life.TempLedger.entry(c, q).why), "setup: his wall at " + q.toShortString() + " booked " + com.claudemod.entity.life.TempLedger.entry(c, q).why + ", not cover"); s2215Cover.add(q.immutable()); } } /* (his cover's walls round the pillar's top, 3 high, each row put up from just under it as he climbed: World 21's 68..70, the lowest 2 over the ground) */
            if (s2215Mob) { var z = net.minecraft.world.entity.EntityType.ZOMBIE.create(level); if (z != null) { z.setNoAi(true); z.setPersistenceRequired(); z.moveTo(o.getX() - 14.5, o.getY(), o.getZ() - 0.5, -90f, 0f); level.addFreshEntity(z); } } /* (2216: 14 off him, 13 off his nearest wall) */
            BlockPos down = o.offset(-1, 0, -1); c.teleportTo(level, down.getX() + 0.5, down.getY(), down.getZ() + 0.5, 90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); // (down beside it, as his walk left him: World 21's 524, 66, -225)
            return true;
        }
        if (t[0] < 10) return true;
        if (t[0] == 20) { check(!com.claudemod.director.ClaudeLife.dayHere(level), "setup: it isn't night"); if (s2215Mob) check(!com.claudemod.entity.life.Perception.known(c, net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(s2215Cover.get(0)).inflate(16), m -> m.isAlive()).isEmpty(), "setup: the zombie by his cover isn't known to him"); c.tasks.add(new Task.GoTo(o.offset(100, 0, 0), 1.5)); return true; }
        if (t[0] < 20 || t[0] % 10 != 0) return true;
        int standing = 0; for (BlockPos q : s2215Cover) if (level.getBlockState(q).is(Blocks.COBBLESTONE)) standing++;
        double off = Math.sqrt(c.blockPosition().distSqr(o));
        if (standing == 0) { pass(stage, t, "off for good at night: the walls of his cover taken up first, the dark priced in (" + (t[0] - 20) / 20 + " s, him " + (int) off + " off)"); s2215End(c, level); return true; }
        if (off > 24 || t[0] > 20 + 20 * 90) { var e = com.claudemod.entity.life.TempLedger.entry(c, s2215Cover.get(0)); String why = (off > 24 ? "off for good at night, " + (int) off + " away," : "90 s,") + " with " + standing + " of his " + s2215Cover.size() + " cover walls standing (ledger: " + (e == null ? "off it" : e.why + (e.blocked.isEmpty() ? "" : ", " + e.blocked) + (e.deferred ? ", waiting" : "")) + "); doing " + c.currentTask; s2215End(c, level); check(false, why); }
        return true;
    }
    private static void s2215End(ClaudeEntity c, ServerLevel level) { c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.TempLedger.reset(c); c.getInventory().clearContent(); for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(s2215O).inflate(120, 30, 40))) m.discard(); level.setDayTime(6000); }
    /** Stage 2193 (World 21 12-16, Day to Day: "~74 s each way is far too low"; 19d0b501 priced the way to #7 by the estimate over his own way down and chose it, ~444 s against ~663; that rehearsal's walk from his house took 857 s, 12:05:23 to 12:19:40, 20 HP to 8 on the land and 223 s in cover, another 170 s, 03:49:04 to 03:51:54): a far portal's way he has walked is priced by his own timed walks of it. His record as saved, #7's two walks from his house: a portal at his base first. Then the clock itself: a walk set off for #7 and stepped into is kept with #7, its HP lost with it. */
    static boolean st2193(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(48600, 140, 41600), far = o.offset(170, 0, 30); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 20) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            s2179Frame(level, far); BlockPos ho = c.house.outside();
            com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(o.offset(40, 0, -20)); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.loadLavaSizes(c, new long[] {o.offset(40, 0, -20).asLong(), 12}); /* (its sources as his save has them) */
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14560, 63, 9300), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_HELMET)), at.apply(new ItemStack(Items.DIAMOND_BOOTS))));
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COOKED_COD, 5), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.BOW), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COAL, 32)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.getFoodData().setFoodLevel(20); c.setHealth(20f);
            c.teleportTo(level, ho.getX() + 0.5, ho.getY(), ho.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear();
            var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true; s2193Id = p7.id;
            net.minecraft.nbt.CompoundTag sv = com.claudemod.entity.life.PortalMap.save(c); // (his record as saved: #7 with the two walks from his house the rehearsal timed)
            for (net.minecraft.nbt.Tag x : sv.getList("portals", net.minecraft.nbt.Tag.TAG_COMPOUND)) { var pc = (net.minecraft.nbt.CompoundTag) x; if (pc.getInt("id") != p7.id) continue; var tr = new net.minecraft.nbt.ListTag();
                for (double[] d : new double[][] {{857, 12, 223}, {170, 0, 0}}) { var q = new net.minecraft.nbt.CompoundTag(); q.putDouble("s", d[0]); q.putDouble("hp", d[1]); q.putDouble("shut", d[2]); q.putLong("from", ho.asLong()); tr.add(q); } pc.put("trips", tr); }
            com.claudemod.entity.life.PortalMap.load(c, sv);
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1);
            boolean toFar = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(far) <= 4 * 4) || r != null && r.contains("walking to portal #");
            boolean base = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where()));
            check(!toFar && base, "his two walks to #" + s2193Id + " on record (857 s and 170 s from his house) and he set off for it again, or no portal at his base first: \"" + r + "\"; queue " + c.skillQueue);
            // the clock: the same portal, no walk of it on record; set off for it by the estimate, stepped in with 12 HP lost on the way
            c.tasks.clear(); c.skillQueue.clear(); pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true; s2193Id = p7.id;
            c.attempts.counters.put("tripStashAt", c.tickCount); // (his valuables just went into storage for this trip)
            String r2 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1);
            check(r2 != null && r2.contains("walking to portal #" + p7.id), "setup: with no walk of #" + p7.id + " on record its estimate (open ground, ~31 s a way) should send him to it: \"" + r2 + "\"");
            c.tasks.clear(); c.skillQueue.clear(); c.setHealth(8f);
            return true;
        }
        if (t[0] != 60) return true;
        BlockPos ho = c.house.outside(); c.teleportTo(level, far.getX() + 0.5, far.getY(), far.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.PortalMap.tick(c); c.teleportTo(level, ho.getX() + 0.5, ho.getY(), ho.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
        net.minecraft.nbt.ListTag tr = null; for (net.minecraft.nbt.Tag x : com.claudemod.entity.life.PortalMap.save(c).getList("portals", net.minecraft.nbt.Tag.TAG_COMPOUND)) { var pc = (net.minecraft.nbt.CompoundTag) x; if (pc.getInt("id") == s2193Id) tr = pc.getList("trips", net.minecraft.nbt.Tag.TAG_COMPOUND); }
        boolean kept = tr != null && tr.size() == 1 && tr.getCompound(0).getDouble("hp") >= 11 && tr.getCompound(0).getDouble("s") >= 1.5;
        check(kept, "his walk to #" + s2193Id + " stepped into, 12 HP lost on the way: not kept with it (" + tr + ")");
        if (kept) pass(stage, t, "his timed walks of #" + s2193Id + "'s way priced it: a portal at his base first; and his walk into it kept, " + tr.getCompound(0));
        c.tasks.clear(); c.skillQueue.clear(); c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); c.setHealth(20f);
        return true;
    }
    private static int s2193Id;

    private static com.claudemod.entity.life.MineBlueprint s2196Was; private static BlockPos s2196Lava; private static String s2196Refused;
    /** Stage 2196 (rehearsal r6f-1 12-16 13:50:39, World 21: the obsidian for a portal at his base, at the lava 20 off in the rock by his mine: "no way to the top of the lava at 397, 11, -245 ... not cutting his mine's shell", 5 spots tried; his #7 standing read as no portal wanted, so the portal's lava never let his way cut his mine's shell, the cut make_obsidian's lava gets): at the bottom of his mine, sealed in its shell, his portal #7 standing far off, the lava 6 off past his row's wall: the way cuts the wall (put back after) and the obsidian is made. */
    static boolean st2196(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49000, 140, 42000), far = o.offset(190, 0, 30); // (#7 as World 21's, 178 off: past the 48 a lit portal of his keeps a second one from going up)
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(far), 3, far);
        if (t[0] == 20) {
            s2196Was = c.blueprint; s2196Refused = null;
            var bp = new com.claudemod.entity.life.MineBlueprint(o, net.minecraft.core.Direction.EAST, 2, 4); bp.segments.get(0).n = 16;
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, -24, -10), o.offset(24, 6, 12))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (his mine in the rock, sealed: its door shut over it)
            BlockPos feet = null; for (var e : bp.roles().entrySet()) if (e.getValue() == com.claudemod.entity.life.MineBlueprint.Role.WALK) { level.setBlock(e.getKey(), Blocks.AIR.defaultBlockState(), 2 | 16); if (feet == null || e.getKey().getY() < feet.getY()) feet = e.getKey().immutable(); }
            int zMax = Integer.MIN_VALUE; for (var e : bp.roles().entrySet()) if (e.getValue() == com.claudemod.entity.life.MineBlueprint.Role.WALK && e.getKey().getY() == feet.getY()) zMax = Math.max(zMax, e.getKey().getZ());
            s2196Lava = new BlockPos(feet.getX(), feet.getY() - 1, zMax + 5); level.setBlock(s2196Lava, Blocks.LAVA.defaultBlockState(), 2 | 16); // (past his row's wall and 3 of rock: a spot one above its top at his feet' level)
            c.blueprint = bp; c.prefs.put("mine_model", "blueprint");
            s2179Frame(level, far); com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), far.immutable()); // (his #7 standing: as World 21's, the portal at his base his second)
            com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(s2196Lava);
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.TORCH, 16), new ItemStack(Items.FLINT_AND_STEEL)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.getFoodData().setFoodLevel(20); c.setHealth(20f);
            c.teleportTo(level, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("build_portal", "a new portal at my base", 1, "home")); // (as BaseYard.portalFirst queues it)
            return true;
        }
        if (t[0] < 20) return true;
        if (s2196Refused == null && c.lastSkillLine != null && c.lastSkillLine.contains("no way to the top of the lava")) s2196Refused = c.lastSkillLine;
        boolean made = level.getBlockState(s2196Lava).is(Blocks.OBSIDIAN) || c.getInventory().countItem(Items.OBSIDIAN) > 0;
        if (!made && s2196Refused == null && t[0] < 20 + 1500) return true;
        String line = c.lastSkillLine;
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.blueprint = s2196Was; c.prefs.remove("mine_model"); com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); c.playerGoal = ""; c.getInventory().clearContent();
        check(s2196Refused == null, "his hands refused the lava for the portal at his base past his mine's wall: \"" + s2196Refused + "\"");
        check(made, "no obsidian made at the lava 6 off past his mine's wall in 75 s: \"" + line + "\"");
        if (s2196Refused == null && made) pass(stage, t, "the lava past his mine's wall reached for the portal at his base, his #7 standing: obsidian made in " + (t[0] - 20) / 20 + " s (\"" + line + "\")");
        return true;
    }
    private static int s2197Id, s2197T; private static BlockPos s2197C; private static boolean s2197Went;
    /** Stage 2197 (rehearsal r6f-1 12-16, World 21: 13:50:37 a portal at his base priced on the lava at 397, 11, -245 his hands refused 2 s later and 5 min on; then 13:55:17 "no lava in sight: back to the lava I saw at 532, -21, -201 (144 blocks)", 12 from #7 itself: overland and 87 cut down, no portal reached in 20 min; Day to Day: price only lava his hands can work, and when the planned lava fails make the choice again, "a lava beside #7 means #7 is right there"). In the cave under his base, his #7 170 off and 80 down: (1) the lava near him a lake with no dry cell beside its top, the other lava by #7 itself: by #7, no base portal; (2) a lava his hands can work 8 off: a portal at his base; his hands refuse it once its obsidian work starts: the choice again, by #7. */
    static boolean st2197(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(49600, 140, 41000), far = o.offset(170, -80, 30), cave = o.offset(-15, -60, 8); var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        s215Tick(t, c, level, mock, o);
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {far, cave}) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        if (t[0] % 10 == 0) for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(cave).inflate(40, 20, 40))) m.discard();
        if (t[0] == 1) com.claudemod.entity.life.DeathLog.reset(c);
        if (t[0] == 20) {
            var hb = s216House(c, level, mock[0], o, "designed"); check(hb != null, "no house on the flat platform"); if (hb == null) return true;
            for (BlockPos q : BlockPos.betweenClosed(far.offset(-5, -2, -4), far.offset(12, 80, 4))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (#7 under 80 of rock, as World 21's down its cave)
            s2179Frame(level, far); BlockPos lavaB = far.offset(10, 0, 0); level.setBlock(lavaB, Blocks.LAVA.defaultBlockState(), 2 | 16); // (the lava by #7 itself: World 21's 532, -21, -201, 12 off it)
            for (BlockPos q : BlockPos.betweenClosed(cave.offset(-4, -2, -12), cave.offset(17, 4, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16); // (the rock under his base)
            for (BlockPos q : BlockPos.betweenClosed(cave.offset(-2, 0, -2), cave.offset(2, 2, 2))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); // (the cave he's in)
            BlockPos lavaA = cave.offset(11, 0, 0); for (BlockPos q : BlockPos.betweenClosed(lavaA.offset(-4, 0, -4), lavaA.offset(4, 0, 4))) level.setBlock(q, Blocks.LAVA.defaultBlockState(), 2 | 16); // (a lava lake in the rock: no dry cell one above its top beside it)
            s2197C = cave.offset(0, 0, -8); level.setBlock(s2197C, Blocks.LAVA.defaultBlockState(), 2 | 16); // (lava his hands can work: 5 of rock from his cave)
            var pn = com.claudemod.entity.life.PortalMap.net(c); pn.portals.clear(); pn.edges.clear();
            var p7 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.OW, far, "him", "lit"); var p8 = com.claudemod.entity.life.PortalMap.note(c, com.claudemod.entity.life.PortalMap.NETHER, new BlockPos(Math.floorDiv(far.getX(), 8), 70, Math.floorDiv(far.getZ(), 8)), "him", "lit"); p7.link = p8.id; p7.linkWalked = true; p8.link = p7.id; p8.linkWalked = true; s2197Id = p7.id;
            com.claudemod.director.ClaudeLife.hisPortal.put(c.getUUID(), far.immutable());
            com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(lavaA); com.claudemod.director.ClaudeLife.lavaSeen(c).add(lavaB);
            java.util.function.Function<ItemStack, net.minecraft.world.entity.item.ItemEntity> at = st0 -> new net.minecraft.world.entity.item.ItemEntity(nl, 14500.5, 63, 9280.5, st0);
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14500, 63, 9280), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_CHESTPLATE)), at.apply(new ItemStack(Items.DIAMOND_LEGGINGS))));
            com.claudemod.entity.life.DeathLog.died(c, nl, new BlockPos(14560, 63, 9300), java.util.List.of(at.apply(new ItemStack(Items.DIAMOND_HELMET)), at.apply(new ItemStack(Items.DIAMOND_BOOTS))));
            c.getInventory().clearContent(); for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT, 2), new ItemStack(Items.IRON_INGOT, 5), new ItemStack(Items.STONE_PICKAXE, 2), new ItemStack(Items.STICK, 5), new ItemStack(Items.SPRUCE_LOG, 23), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.TORCH, 14), new ItemStack(Items.COOKED_BEEF, 16), new ItemStack(Items.STONE_SWORD), new ItemStack(Items.COAL, 32)}) c.getInventory().add(it);
            c.playerGoal = "ONGOING until they say stop: beat the ender dragon"; c.commandActive = false; c.getFoodData().setFoodLevel(20); c.setHealth(20f);
            c.teleportTo(level, cave.getX() + 0.5, cave.getY(), cave.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.attempts.counters.put("tripStashAt", c.tickCount); // (his valuables just went into storage for this trip)
            String r = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1);
            boolean toFar = c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(far) <= 4 * 4) || r != null && r.contains("walking to portal #" + p7.id);
            boolean base = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal"));
            check(!base && toFar, "the lava near him a lake with no dry cell beside its top, the other by #" + p7.id + " itself: not by #" + p7.id + ": \"" + r + "\"; queue " + c.skillQueue);
            c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.teleportTo(level, cave.getX() + 0.5, cave.getY(), cave.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear(); com.claudemod.director.ClaudeLife.lavaSeen(c).add(s2197C); com.claudemod.director.ClaudeLife.lavaSeen(c).add(lavaB); com.claudemod.director.ClaudeLife.loadLavaSizes(c, new long[] {s2197C.asLong(), 12}); /* (its sources as his save has them) */
            c.attempts.counters.put("tripStashAt", c.tickCount);
            String r2 = com.claudemod.director.ClaudeLife.testSkill(c, mock[0], "enter_portal", "", 1);
            boolean base2 = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal") && "home".equals(s0.where())) && c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("enter_portal"));
            check(base2, "setup: a lava his hands can work 8 off in the rock by his cave: no portal at his base first: \"" + r2 + "\"; queue " + c.skillQueue);
            s2197T = 0; s2197Went = false; return true;
        }
        if (t[0] < 20) return true;
        if (s2197T == 0 && c.lastSkillLine != null && c.lastSkillLine.contains("the frame's obsidian made at the lava")) { s2197T = t[0]; com.claudemod.director.ClaudeLife.obsUnworkable(c, s2197C, s2197C, "stage 2197: his hands refused it (r6f-1 13:50:39)"); }
        if (s2197T == 0 && t[0] < 20 + 600) return true;
        if (s2197T > 0 && (c.tasks.stream().anyMatch(k -> k instanceof Task.GoTo go && go.pos().distSqr(far) <= 4 * 4) || c.currentTask instanceof Task.GoTo g1 && g1.pos().distSqr(far) <= 4 * 4 || c.lastSkillLine != null && c.lastSkillLine.startsWith("enter_portal") && c.lastSkillLine.contains("portal #" + s2197Id))) s2197Went = true; // (set off for #7: its walk here, 80 down in solid rock, may fail after)
        boolean toFar = s2197Went, building = c.skillQueue.stream().anyMatch(s0 -> s0.skill().equals("build_portal")) || c.lastSkillLine != null && c.lastSkillLine.startsWith("build_portal") && t[0] - s2197T > 100;
        if (s2197T > 0 && !(toFar && !building) && t[0] < s2197T + 300) return true;
        String line = c.lastSkillLine, q = c.skillQueue + "; tasks " + (c.tasks.toString().length() > 300 ? c.tasks.toString().substring(0, 300) : c.tasks);
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.playerGoal = ""; com.claudemod.entity.life.DeathLog.reset(c); c.getInventory().clearContent(); com.claudemod.director.ClaudeLife.hisPortal.remove(c.getUUID()); com.claudemod.director.ClaudeLife.obsTestReset(c); com.claudemod.director.ClaudeLife.lavaSeen(c).clear();
        check(s2197T > 0, "his base portal's obsidian work never started at the lava 8 off: \"" + line + "\"");
        check(toFar && !building, "the lava his base portal was priced on refused by his hands, the only lava left by #" + s2197Id + " itself: not by #" + s2197Id + " in 15 s: \"" + line + "\"; queue " + q);
        if (toFar && !building) pass(stage, t, "lava his hands can't work never priced, and the planned lava refused: the choice again, by #" + s2197Id + " (the lava left is by it) in " + (t[0] - s2197T) / 20 + " s: \"" + line + "\"");
        return true;
    }
}
