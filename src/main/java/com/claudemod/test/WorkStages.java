package com.claudemod.test;

import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.MineBlueprint;
import com.claudemod.entity.life.Owners;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Stages 2026, 3044 (the dragon run's rehearsal, 07:40:28-07:40:48 12-22, G45): what somebody built and uses stands in the way of his mine. 3045 (08:21:53-08:23:33, G46): one craft asked for, two made. */
final class WorkStages {
    private WorkStages() {}
    private static final List<String> said = new ArrayList<>(); private static final java.util.Map<BlockPos, BlockState> theirs = new java.util.LinkedHashMap<>(); private static int over;

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        return switch (stage[0]) { case 2026 -> st2026(stage, t, c, h, level, mock); case 3044 -> st3044(stage, t, c, h, level, mock); default -> st3045(stage, t, c, h, level, mock); };
    }
    private static void set(ServerLevel level, BlockPos p, BlockState s) { level.setBlock(p, s, 2 | 16); }
    /** Built there: to be as it is now at the end. */
    private static void built(ServerLevel level, BlockPos p, BlockState s) { set(level, p, s); theirs.put(p.immutable(), s); }
    /** A nether portal standing along r, its inside's bottom cell nearest {@code o} 1 along r from {@code o}: o is its side column's bottom. Cobbled deepslate corners, as he builds them. */
    private static void portal(ServerLevel level, BlockPos o, Direction r, boolean lit) {
        for (int i = 0; i < 4; i++) for (int y = -1; y < 4; y++) { boolean side = i == 0 || i == 3, end = y == -1 || y == 3;
            built(level, o.relative(r, i).above(y), side && end ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : side || end ? Blocks.OBSIDIAN.defaultBlockState() : lit ? Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, r.getAxis()) : Blocks.AIR.defaultBlockState()); }
    }
    private static MineBlueprint.Segment branch(MineBlueprint b, int x, Direction side) { for (var s : b.segments) if (s.kind == MineBlueprint.Kind.BRANCH && s.dir == side && s.start.getX() == x) return s; throw new AssertionError("scene: no branch " + side + " at x " + x + ": " + b); }
    private static void start(ClaudeEntity c, ServerLevel level, MineBlueprint b, BlockPos at) {
        c.blueprint = b; c.prefs.put("mine_model", "blueprint"); c.prefs.put("torches_while_digging", "no"); c.prefs.put("stay_close", "no"); ClaudeLife.bpSync(c);
        c.getInventory().clearContent(); for (ItemStack s : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COOKED_BEEF, 16)}) c.getInventory().add(s);
        c.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5); c.fallDistance = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); level.setDayTime(1000); c.tasks.clear(); c.skillQueue.clear(); c.attempts.clear(); c.dropCurrent = true; said.clear(); over = -1;
    }
    /** What of theirs isn't as it was. */
    private static List<String> harmed(ServerLevel level) { List<String> bad = new ArrayList<>(); theirs.forEach((p, s) -> { BlockState is = level.getBlockState(p); if (!is.is(s.getBlock())) bad.add(p.toShortString() + " " + s.getBlock().getName().getString() + " -> " + is.getBlock().getName().getString()); }); return bad; }

    /**
     * Stage 2026: branches laid, never dug out, that run into his portal's side column (lit, as live), one standing unlit, and a player's wall with a room behind it. "Finishing his branch" dug two obsidian out of the frame and walled its inside up.
     * They stay whole, the way in front of each portal stays open, no branch is finished twice, and the one with rock ahead of it is dug to its end.
     */
    private static boolean st2026(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.lnReset(c); c.nextPlanTick = c.tickCount + 12000; c.commandActive = false; theirs.clear(); }
        if (t[0] == 10) {
            for (int x = -4; x <= 30; x++) for (int z = -6; z <= 26; z++) { for (int y = -3; y <= 12; y++) set(level, h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState()); set(level, h.absolutePos(new BlockPos(x, 13, z)), Blocks.GRASS_BLOCK.defaultBlockState()); }
            var b = new MineBlueprint(h.absolutePos(new BlockPos(2, 12, 8)), Direction.EAST, 2, 3); b.segments.get(0).n = 8; b.invalidate();
            b.segments.add(new MineBlueprint.Segment(MineBlueprint.Kind.FLAT, b.nextStart(true), Direction.EAST, 8, null)); b.invalidate();
            b.branchLength = 4; b.branchEvery = 4; b.branchPair(11, 2); b.branchPair(15, 2);
            int x1 = b.rows().get(11).first().getX(), x2 = b.rows().get(15).first().getX();
            for (var r : b.rows()) for (BlockPos f : r.feet()) for (int y = 0; y < r.height(); y++) set(level, f.above(y), Blocks.AIR.defaultBlockState());
            for (var s : b.segments) if (s.kind == MineBlueprint.Kind.BRANCH) s.n = 6;
            b.invalidate(); var W = Direction.WEST;
            for (Direction side : new Direction[] {Direction.SOUTH, Direction.NORTH}) { var s = branch(b, x1, side); // (one cell dug, the portal's side column next, its inside beside that; the room in front of it opened by hand)
                set(level, s.start.relative(side), Blocks.STONE.defaultBlockState()); set(level, s.start.relative(side).above(), Blocks.STONE.defaultBlockState());
                portal(level, s.start.relative(side), W, side == Direction.SOUTH); for (int i = 1; i <= 2; i++) for (int y = 0; y < 3; y++) built(level, s.start.relative(W, i).above(y), Blocks.AIR.defaultBlockState()); }
            var room = branch(b, x2, Direction.SOUTH);
            for (int i = -1; i <= 1; i++) for (int y = -1; y <= 3; y++) for (int k = 2; k <= 6; k++) { BlockPos q = room.start.relative(room.dir, k).relative(W, i).above(y); boolean in = i == 0 && y >= 0 && y < 3 && k > 2 && k < 6; // (their cellar: planks round a 1 x 3 room, a chest at the far end)
                built(level, q, (in ? k == 5 && y == 0 ? Blocks.CHEST : Blocks.AIR : Blocks.OAK_PLANKS).defaultBlockState()); if (!level.getBlockState(q).isAir()) Owners.put(mock[0], level, q); }
            start(c, level, b, b.rows().get(12).first());
        }
        if (t[0] < 20) return true;
        var b = c.blueprint; int y = h.absolutePos(new BlockPos(0, 4, 0)).getY();
        if (over < 0 && c.tasks.isEmpty() && c.currentTask == null) {
            String line = ClaudeLife.bpAtLevel(c, level, b, y, "iron");
            if (line != null && line.contains("never dug out") && said.size() < 12) said.add(line); else { over = t[0]; c.tasks.clear(); BlockPos by = b.rows().get(10).first(); c.teleportTo(by.getX() + 0.5, by.getY(), by.getZ() + 0.5); } // (his level's own branches seen to: what he'd open next isn't this stage's; back in his tunnel for his upkeep's rounds)
        }
        if (over < 0 && t[0] < 20 * 120 || over > 0 && t[0] < over + 200) return true;
        List<String> bad = harmed(level); if (over < 0) bad.add("not through with his branches in 2 minutes");
        for (String s : new java.util.TreeSet<>(said)) if (java.util.Collections.frequency(said, s) > 1) bad.add("queued " + java.util.Collections.frequency(said, s) + " times: " + s);
        int x2 = b.rows().get(15).first().getX(); BlockPos far = b.rows().get(15).first().relative(Direction.NORTH, 6); if (!level.getBlockState(far).isAir()) bad.add("the branch with rock ahead of it isn't dug to its end at " + far.toShortString());
        c.tasks.clear(); c.blueprint = null; c.prefs.put("mine_model", "legacy"); for (BlockPos p : theirs.keySet()) set(level, p, Blocks.STONE.defaultBlockState());
        ClaudeBodyTest.check(bad.isEmpty(), "his branches and what somebody built: " + bad + "; " + said);
        ClaudeBodyTest.pass(stage, t, "the portals, the way in to them and a player's cellar as they were, his other branch dug to its end: " + said); return true;
    }

    /** Stage 3044: his tunnel's own way on runs into a lit portal's side. It turns there, as at lava: the frame whole, his tunnel dug on. Then the same with a full chest in the wall to either side: it ends there and he says so, nothing dug. */
    private static boolean st3044(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.lnReset(c); c.nextPlanTick = c.tickCount + 12000; c.commandActive = false; theirs.clear(); }
        final int shut = 20 * 60; // (from here the scene with no side to turn to)
        if (t[0] == 10 || t[0] == shut + 1) {
            for (int x = -4; x <= 30; x++) for (int z = -6; z <= 26; z++) { for (int y = -3; y <= 12; y++) set(level, h.absolutePos(new BlockPos(x, y, z)), Blocks.STONE.defaultBlockState()); set(level, h.absolutePos(new BlockPos(x, 13, z)), Blocks.GRASS_BLOCK.defaultBlockState()); }
            var b = new MineBlueprint(h.absolutePos(new BlockPos(2, 12, 8)), Direction.EAST, 2, 3); b.segments.get(0).n = 8; b.invalidate();
            b.segments.add(new MineBlueprint.Segment(MineBlueprint.Kind.FLAT, b.nextStart(true), Direction.EAST, 4, null)); b.targetY = b.nextStart(false).getY(); b.invalidate();
            for (var r : b.rows()) for (BlockPos f : r.feet()) for (int y = 0; y < r.height(); y++) set(level, f.above(y), Blocks.AIR.defaultBlockState());
            BlockPos face = b.rows().get(b.rows().size() - 1).first();
            portal(level, face.east(), Direction.NORTH, true); // (its side column across the face's one half, its inside past the wall beside it)
            if (t[0] > shut) for (BlockPos p : new BlockPos[] {face.north(), face.south(2)}) { built(level, p, Blocks.CHEST.defaultBlockState()); ((net.minecraft.world.Container) level.getBlockEntity(p)).setItem(0, new ItemStack(Items.IRON_INGOT, 8)); }
            start(c, level, b, face.west(2)); c.skillQueue.add(new Skills.Step("strip_mine", "cobblestone", 90, "near_you"));
        }
        if (t[0] > shut && c.lastSkillLine != null && c.lastSkillLine.contains("can't go on from") && said.isEmpty()) said.add(c.lastSkillLine);
        if (t[0] != shut && t[0] < shut + 300) return true;
        List<String> bad = harmed(level); int dug = c.blueprint.dugMainRows(level); String plan = String.valueOf(c.blueprint); if (t[0] == shut && dug < 16) bad.add("his tunnel didn't go on: " + dug + " rows dug (" + c.blueprint.lastTrimWhy + ")");
        if (t[0] > shut && said.isEmpty()) bad.add("no side to turn to, and he didn't say so: " + c.lastSkillLine);
        c.skillQueue.clear(); c.tasks.clear(); c.blueprint = null; c.prefs.put("mine_model", "legacy"); for (BlockPos p : theirs.keySet()) set(level, p, Blocks.STONE.defaultBlockState());
        ClaudeBodyTest.check(bad.isEmpty(), "his tunnel and the portal in its way: " + bad + "; " + plan);
        if (t[0] == shut) { theirs.clear(); com.claudemod.ClaudeMod.LOGGER.info("[Claude test] stage 3044: turned and went on, {} rows: {}", dug, plan); return true; }
        ClaudeBodyTest.pass(stage, t, "his tunnel turned at the portal and went on; with no side to turn to he said so: " + said); return true;
    }

    /**
     * Stage 3045 (G46): 15 diamonds, no wood on him, his only table 100 off, trees by him. His mind's `craft diamond_sword` queued "a table, then the sword again" and, short of sticks too, "logs, planks, sticks, the sword" before it: two made. Its `craft diamond_chestplate` before that, short of the table alone, "failed" with the table's chain queued.
     * One of each, for 10 of the 15.
     */
    private static boolean st3045(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 59850, c, h, level, mock), table = o.offset(100, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(table), 3, table);
        if (t[0] == 10) { c.getInventory().add(new ItemStack(Items.DIAMOND, 15)); c.getInventory().add(new ItemStack(Items.STONE_AXE)); for (int[] at : new int[][] {{6, 5}, {6, -5}, {-7, 6}}) ClaudeBodyTest.baseTree(level, o.offset(at[0], 0, at[1])); set(level, table.below(), Blocks.STONE.defaultBlockState()); set(level, table, Blocks.CRAFTING_TABLE.defaultBlockState()); c.myStations.clear(); c.myStations.add(table.immutable()); }
        if (t[0] == 20) MindStages.lead(said -> said.contains("sword and a chestplate") ? MindStages.call("a1", "skill", "\"name\":\"craft\",\"target\":\"diamond_chestplate\",\"for\":\"me\"") + "," + MindStages.call("a2", "skill", "\"name\":\"craft\",\"target\":\"diamond_sword\",\"for\":\"me\"") : "");
        if (t[0] == 40) com.claudemod.llm.ChatListener.respond(mock[0], "make a sword and a chestplate", false);
        if (t[0] < 60) return true;
        boolean done = c.jobs.size() >= 2 && c.jobs.peekLast().ended >= 0 && c.skillQueue.isEmpty() && c.tasks.isEmpty() && c.currentTask == null; over = done ? over + 1 : 0;
        if (over < 60 && t[0] < 20 * 150) return true;
        int swords = c.getInventory().countItem(Items.DIAMOND_SWORD), plates = c.getInventory().countItem(Items.DIAMOND_CHESTPLATE) /* (worn or not) */, left = c.getInventory().countItem(Items.DIAMOND); String all = MindStages.api.all();
        set(level, table, Blocks.AIR.defaultBlockState()); set(level, table.below(), Blocks.AIR.defaultBlockState()); c.myStations.clear();
        ClaudeBodyTest.check(swords == 1 && plates == 1 && left == 5, "a sword and a chestplate asked for, one of each: " + swords + " sword(s), " + plates + " chestplate(s), " + left + " of 15 diamonds left: " + all);
        MindStages.rules(); MindStages.done(stage, t, c, level, o, "one sword and one chestplate from 15 diamonds, 5 left, no wood or table on him at the start"); return true;
    }
}
