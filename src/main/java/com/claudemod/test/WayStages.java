package com.claudemod.test;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.llm.ChatListener;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Stage 3600 (main, 12-28 06:30: three times on the way of `go`, `pick_up` and `dig` he came down on his own field and the crop popped). He walks over a field and steps into it, and comes down on it from higher up only where there's no other way.
 *  Stage 3601 (main, 12-28 02:20: eight blocks he had just collected went into his next bridge). What he went out for by its name goes last on a way of his, and he hears it when it goes.
 *  Stage 3602 (main, 12-28 02:33: a bridge over lava, one wide and then three, with bends to the north and back). It runs straight where nothing is in the way, and is as wide at one place as at the next. */
final class WayStages {
    /** calls: one after the other, each once the one before is over. */
    private record Case(String name, BlockPos start, String[] calls, int most, Runnable set, BooleanSupplier good) {}
    private static int at, end, sent, lands; private static double top; private static String heard, shape = ""; private static List<String> table; private static List<Case> cases;

    private static void fill(ServerLevel l, BlockPos a, BlockPos b, BlockState of) { for (BlockPos p : BlockPos.betweenClosed(a, b)) l.setBlock(p, of, 2 | 16); }
    private static void fill(ServerLevel l, BlockPos a, BlockPos b, Block of) { fill(l, a, b, of.defaultBlockState()); }
    private static void field(ServerLevel l, BlockPos a, BlockPos b) { fill(l, a, b, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7)); fill(l, a.above(), b.above(), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7)); }
    private static String[] go(BlockPos to, String more) { return new String[] {MindStages.call("a1", "go", "\"to\":\"" + Job.xyz(to) + "\",\"within\":0.7" + more)}; }
    private static boolean near(ClaudeEntity c, BlockPos p, double far) { return c.position().distanceTo(Vec3.atBottomCenterOf(p)) < far; }
    private static void give(ClaudeEntity c, Item i, int n) { c.getInventory().add(new ItemStack(i, n)); }

    private static List<Case> cases(int stage, ClaudeEntity c, ServerLevel l, BlockPos o) {
        var out = new ArrayList<Case>(); String foot = ",\"on_foot\":true";
        if (stage == 3600) {
            Runnable flat = () -> field(l, o.offset(-9, -1, -8), o.offset(9, -1, 8));
            Runnable sunk = () -> { fill(l, o.offset(-14, 0, -8), o.offset(14, 0, 8), Blocks.STONE); fill(l, o.offset(-6, 0, -5), o.offset(6, 0, 5), Blocks.AIR); field(l, o.offset(-6, -1, -5), o.offset(6, -1, 5)); };
            Runnable step = () -> { sunk.run(); l.setBlock(o.offset(-6, 0, 4), Blocks.OAK_SLAB.defaultBlockState(), 2); };
            Runnable ditch = () -> { field(l, o.offset(-9, -1, -16), o.offset(9, -1, 16)); fill(l, o.offset(0, -2, -16), o.offset(0, 0, 16), Blocks.AIR); };
            BlockPos west = o.offset(-12, 0, 0), up = o.offset(-9, 1, 0);
            out.add(new Case("over a field", west, go(o.offset(12, 0, 0), foot), 300, flat, () -> lands == 0 && near(c, o.offset(12, 0, 0), 1.5)));
            out.add(new Case("into the middle of a field", west, go(o, ""), 300, flat, () -> lands == 0 && near(c, o, 1.5)));
            out.add(new Case("down into a field, a slab to the side of it", up, go(o, foot), 400, step, () -> lands == 0 && near(c, o, 1.5)));
            out.add(new Case("over a ditch in it, a plank across to the side", west, go(o.offset(8, 0, 0), foot), 400, () -> { ditch.run(); l.setBlock(o.offset(0, -1, 4), Blocks.OAK_PLANKS.defaultBlockState(), 2); }, () -> lands == 0 && near(c, o.offset(8, 0, 0), 1.5)));
            out.add(new Case("a thing that lies in the field", west, new String[] {MindStages.call("a1", "pick_up", "\"what\":\"diamond\"")}, 300, () -> { flat.run(); ItemEntity e = new ItemEntity(l, o.getX() + 0.5, o.getY() + 0.2, o.getZ() + 0.5, new ItemStack(Items.DIAMOND), 0, 0, 0); l.addFreshEntity(e); }, () -> lands == 0 && c.getInventory().countItem(Items.DIAMOND) == 1));
            out.add(new Case("a crop to break in the field", west, new String[] {MindStages.call("a1", "dig", "\"at\":\"" + Job.xyz(o) + "\"" + foot)}, 300, flat, () -> lands == 0 && l.getBlockState(o).isAir()));
            // no other way: he goes all the same
            out.add(new Case("down into a field, no other way", up, go(o, foot), 300, sunk, () -> lands <= 1 && near(c, o, 1.5)));
            out.add(new Case("over a ditch in it, no other way", west, go(o.offset(8, 0, 0), foot), 300, ditch, () -> lands <= 1 && near(c, o.offset(8, 0, 0), 1.5)));
            out.add(new Case("up onto a field one higher", west, go(o, foot), 300, () -> { field(l, o.offset(-8, 0, -8), o.offset(8, 0, 8)); }, () -> lands == 0 && near(c, o.above(), 1.5)));
        }
        if (stage == 3601) { // (nineteen over lava, in a tube of bedrock: there's no way but on blocks of his)
            Runnable gulf = () -> { fill(l, o.offset(-16, 0, -4), o.offset(16, 10, 4), Blocks.BEDROCK); fill(l, o.offset(-15, 6, -3), o.offset(15, 9, 3), Blocks.AIR); fill(l, o.offset(-8, 3, -3), o.offset(10, 5, 3), Blocks.AIR); fill(l, o.offset(-8, 0, -3), o.offset(10, 2, 3), Blocks.LAVA); };
            BlockPos start = o.offset(-13, 6, 0), over = o.offset(13, 6, 0), chest = o.offset(-15, 6, 0); String cross = go(over, "")[0].replace("\"a1\"", "\"a2\"");
            java.util.function.BiConsumer<Integer, Integer> has = (cobble, black) -> { gulf.run(); give(c, Items.DIAMOND_PICKAXE, 1); if (cobble > 0) give(c, Items.COBBLESTONE, cobble); if (black > 0) give(c, Items.BLACKSTONE, black); };
            Runnable stands = () -> { for (int z : new int[] {-3, 3}) fill(l, o.offset(-15, 6, z), o.offset(-15, 9, z), Blocks.BLACKSTONE); };
            String collect = MindStages.call("a1", "collect", "\"what\":\"blackstone\",\"count\":8"); BooleanSupplier all = () -> near(c, over, 1.5) && c.getInventory().countItem(Items.BLACKSTONE) == 8;
            out.add(new Case("eight collected, cobblestone for the bridge and one row more", start, new String[] {collect, cross}, 900, () -> { has.accept(24, 0); stands.run(); }, all));
            out.add(new Case("eight collected and in his hand", start, new String[] {collect, cross}, 900, () -> { give(c, Items.BLACKSTONE, 1); c.getInventory().selected = 0; has.accept(64, 0); stands.run(); }, () -> near(c, over, 1.5) && c.getInventory().countItem(Items.BLACKSTONE) >= 8));
            out.add(new Case("eight picked up by name", start, new String[] {MindStages.call("a1", "pick_up", "\"what\":\"blackstone\""), cross}, 900, () -> { has.accept(24, 0); l.addFreshEntity(new ItemEntity(l, o.getX() - 14.5, o.getY() + 6.2, o.getZ() + 2.5, new ItemStack(Items.BLACKSTONE, 8), 0, 0, 0)); }, all));
            out.add(new Case("eight taken out of a chest", start, new String[] {MindStages.call("a1", "take", "\"what\":\"blackstone\",\"from\":\"" + Job.xyz(chest) + "\""), cross}, 900, () -> { has.accept(24, 0); l.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3); ((net.minecraft.world.level.block.entity.ChestBlockEntity) l.getBlockEntity(chest)).setItem(0, new ItemStack(Items.BLACKSTONE, 8)); }, all));
            out.add(new Case("eight collected, and it takes them all", start, new String[] {collect, cross}, 900, () -> { has.accept(11, 0); stands.run(); }, () -> near(c, over, 1.5) && heard.matches("(?s).*[6-8] of them your blackstone: of what's easier come by there's only 11 on you.*")));
            out.add(new Case("eight he had on him anyway", start, new String[] {go(over, "")[0]}, 900, () -> has.accept(11, 8), () -> near(c, over, 1.5) && !heard.contains("of them your blackstone")));
        }
        if (stage == 3602) { // (his blocks, by the column across the gap: how often it bends, and how wide it is)
            java.util.function.BiConsumer<Integer, Integer> lake = (cobble, off) -> { fill(l, o.offset(-16, 0, -14), o.offset(16, 10, 14), Blocks.BEDROCK); fill(l, o.offset(-15, 6, -13), o.offset(15, 9, 13), Blocks.AIR); fill(l, o.offset(-8, 3, -13), o.offset(10, 5, 13), Blocks.AIR); fill(l, o.offset(-8, 0, -13), o.offset(10, 2, 13), Blocks.LAVA);
                if (off != 0) { fill(l, o.offset(-15, 6, off > 0 ? -1 : -13), o.offset(-9, 9, 13), Blocks.BEDROCK); fill(l, o.offset(-15, 6, -6), o.offset(-9, 9, -2), Blocks.AIR); fill(l, o.offset(11, 6, -13), o.offset(15, 9, 13), Blocks.BEDROCK); fill(l, o.offset(11, 6, off - 2), o.offset(15, 9, off + 2), Blocks.AIR); } give(c, Items.COBBLESTONE, Math.min(64, cobble)); if (cobble > 64) give(c, Items.COBBLESTONE, cobble - 64); };
            java.util.function.BiPredicate<Integer, Integer> neat = (bends, wide) -> { List<List<Integer>> at = new ArrayList<>(); for (int x = -8; x <= 10; x++) { List<Integer> z = new ArrayList<>(); for (int n = -13; n <= 13; n++) if (l.getBlockState(o.offset(x, 5, n)).is(Blocks.COBBLESTONE)) z.add(n); at.add(z); }
                int bent = 0, odd = 0; for (int x = 1; x < at.size(); x++) if (!at.get(x).equals(at.get(x - 1))) bent++; for (int x = 1; x < at.size() - 1; x++) if (at.get(x).size() != wide) odd++; shape = bent + " bends, " + odd + " places not " + wide + " wide: " + at.stream().map(z -> z.isEmpty() ? "-" : z.get(0) + (z.size() > 1 ? ".." + z.get(z.size() - 1) + (z.size() <= z.get(z.size() - 1) - z.get(0) ? "!" : "") : "")).collect(java.util.stream.Collectors.joining(" ")); return bent <= bends && odd <= bends / 2 * wide; };
            BlockPos start = o.offset(-13, 6, -4), over = o.offset(13, 6, -4);
            for (int[] n : new int[][] {{64, 2}, {30, 1}, {19, 1}}) out.add(new Case("straight over, " + n[0] + " blocks", start, go(over, ""), 900, () -> lake.accept(n[0], 0), () -> neat.test(0, n[1]) && near(c, over, 1.5)));
            for (int[] n : new int[][] {{128, 2}, {40, 1}}) out.add(new Case("to a ledge eight to the side, " + n[0] + " blocks", start, go(over.south(8), ""), 900, () -> lake.accept(n[0], 4), () -> neat.test(2, n[1]) && near(c, over.south(8), 1.5)));
        }
        return out.stream().filter(x -> x.name.matches(".*(" + System.getProperty("claude.leg", "") + ").*")).toList();
    }

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (table == null) { table = new ArrayList<>(); at = 0; cases = null; } Body.test = true; BlockPos o = MindStages.scene(t, 66650, c, h, level, mock); if (t[0] < 14) return true;
        if (cases == null) cases = cases(stage[0], c, level, o); Case s = cases.get(at); var p = mock[0];
        if (t[0] == 14) {
            c.mind = null; c.body = null; c.jobs.clear(); c.getInventory().clearContent(); level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40)).forEach(ItemEntity::discard); s.set.run(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -4, -16), o.offset(16, 8, 16))) Body.saw(c, q.immutable());
            end = -1; sent = lands = 0; heard = ""; MindStages.lead(said -> { heard += said; return sent < s.calls.length && said.contains(sent == 0 ? "now:" : "{a" + sent + "}") ? s.calls[sent++] : ""; });
        }
        if (t[0] < 30) { c.teleportTo(level, s.start.getX() + 0.5, s.start.getY(), s.start.getZ() + 0.5, -90f, 0f); c.setDeltaMovement(Vec3.ZERO); c.setHealth(20); p.moveTo(o.getX() - 13.5, o.getY() + 1, o.getZ() + 13.5, 0, 0); top = c.getY(); return true; }
        if (t[0] == 30) ChatListener.respond(p, "now:", false);
        if (c.onGround()) { BlockPos on = BlockPos.containing(c.getX(), c.getY() - 0.2, c.getZ()); BlockState b = level.getBlockState(on); if (top - c.getY() > 0.6 && (b.getBlock() instanceof FarmBlock || b.is(Blocks.DIRT))) { lands++; ClaudeMod.LOGGER.info("[ways] {}: down on the field at {} from {} up", s.name, Job.xyz(on), Math.round(100 * (top - c.getY())) / 100.0); } top = c.getY(); } else top = Math.max(top, c.getY());
        var j = c.jobs.peekLast(); String result = sent < s.calls.length || j == null || j.result == null ? "" : j.result;
        if (end < 0 && (!result.isEmpty() || t[0] == 30 + s.most)) end = t[0]; if (end < 0 || t[0] < end + 10) return true;
        boolean ok = s.good.getAsBoolean(); String line = (ok ? "ok  " : "BAD ") + s.name + ": " + (stage[0] == 3602 ? shape + "; " : stage[0] == 3600 ? lands + " times down on it, " : c.getInventory().countItem(Items.BLACKSTONE) + " blackstone and " + c.getInventory().countItem(Items.COBBLESTONE) + " cobblestone left, ") + (end - 30) + " ticks, at " + Job.xyz(c.blockPosition()) + "; " + result.lines().findFirst().orElse("never over"); table.add(line); ClaudeMod.LOGGER.info("[ways] {}", line);
        if (++at < cases.size()) { t[0] = 0; return true; }
        List<String> all = table; table = null; for (String x : all) ClaudeMod.LOGGER.info("[ways] | {}", x); ClaudeMod.LOGGER.info("[ways] RESULT {} {}", stage[0], all.stream().anyMatch(x -> x.startsWith("BAD")) ? "RED" : "OK"); if (!Boolean.getBoolean("claude.collect")) ClaudeBodyTest.check(all.stream().noneMatch(x -> x.startsWith("BAD")), all.stream().filter(x -> x.startsWith("BAD")).count() + " of " + all.size() + ": " + String.join(" // ", all));
        MindStages.done(stage, t, c, level, o, all.size() + " ways"); return true;
    }
}
