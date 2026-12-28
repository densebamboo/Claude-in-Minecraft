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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Stage 3588 (main, 12-28 02:24:00: his bridge one wide over lava, he six below its far end taking it back, the one he's with coming along on top: he broke the block under them, they fell in and died). No block goes from under a player, whatever he's at;
 * over a fall that hurts not the ones a step away either. And side by side on solid ground everything goes on as ever.
 */
final class UnderStages {
    /** from, to: along the bridge, in blocks east of the scene's middle. pace: a tick. early: they're there before he's at the block, else they set off as he begins on it. */
    private record Case(String name, String calls, double x, double y, double from, double to, double pace, boolean crouch, boolean hop, boolean early, Runnable set, BlockPos last, BooleanSupplier good) {}
    private static int at, end, gap; private static boolean fell, began, knew; private static double vy; private static List<String> table; private static List<Case> cases;

    private static void fill(ServerLevel l, BlockPos a, BlockPos b, Block of) { for (BlockPos p : BlockPos.betweenClosed(a, b)) l.setBlock(p, of.defaultBlockState(), 2 | 16); }
    private static void his(ClaudeEntity c, ServerLevel l, BlockPos a, BlockPos b) { fill(l, a, b, Blocks.COBBLESTONE); for (BlockPos p : BlockPos.betweenClosed(a, b)) Body.of(c).set.put(p.immutable(), Blocks.COBBLESTONE); }
    private static String call(String name, String in) { return MindStages.call("a1", name, in); }
    private static String result(ClaudeEntity c) { var j = c.jobs.peekLast(); return j == null || j.result == null ? "" : j.result; }

    private static List<Case> cases(ClaudeEntity c, ServerLevel l, ServerPlayer[] mock, BlockPos o) {
        BlockPos two = o.offset(2, 5, 0), six = o.offset(6, 5, 0); var out = new ArrayList<Case>();
        // a gorge with lava down in it, solid ground on its east side, up to the bridge
        Runnable gorge = () -> { fill(l, o.offset(9, 0, -3), o.offset(15, 5, 3), Blocks.STONE); fill(l, o.offset(2, -4, -3), o.offset(8, -4, 3), Blocks.STONE); fill(l, o.offset(2, -3, -3), o.offset(8, -3, 3), Blocks.LAVA); fill(l, o.offset(2, -2, -3), o.offset(8, -1, 3), Blocks.AIR); his(c, l, two, o.offset(8, 5, 0)); };
        Runnable foot = () -> { gorge.run(); fill(l, o.offset(1, 0, -1), o.offset(1, 4, -1), Blocks.STONE); his(c, l, o.offset(1, 0, 0), o.offset(1, 5, 0)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); };
        Runnable wood = () -> { gorge.run(); c.getInventory().add(new ItemStack(Items.WOODEN_PICKAXE)); };
        Runnable pick = () -> { gorge.run(); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); };
        for (String how : new String[] {"crouching", "walking", "hopping"}) { boolean crouch = how.startsWith("c"), hop = how.startsWith("h");
            out.add(new Case("tidy from under it, they come " + how, call("tidy", ""), 10, 6, crouch ? 2.6 : hop ? 2.9 : 4.83, crouch ? 2.6 : 2.3, crouch ? 0.065 : hop ? 0.1 : 0.216, crouch, hop, crouch, foot, two, () -> !fell && !l.getBlockState(two).isAir()));
            out.add(new Case("dig from under it, they come " + how + (crouch ? ", unseen for 11 s" : ""), call("dig", "\"at\":\"" + Job.xyz(two) + "\""), 1, 0, crouch ? 4 : hop ? 2.9 : 4.83, crouch ? 2.6 : 2.3, crouch ? 0.065 : hop ? 0.1 : 0.216, crouch, hop, false, crouch ? wood : pick, two, () -> !fell && !l.getBlockState(two).isAir())); }
        out.add(new Case("dig in plain sight of them, hopping on it", call("dig", "\"at\":\"" + Job.xyz(six) + "\""), 9, 6, 6.3, 6.3, 0, false, true, true, pick, six, () -> !fell && !c.gameMode.destroyBlock(six) /* (not by any other way of his either) */ && !l.getBlockState(six).isAir()));
        out.add(new Case("tidy, they stand on its other side", call("tidy", ""), 10, 6, -1.5, -1.5, 0, false, false, true, () -> { foot.run(); fill(l, o.offset(-4, 0, -1), o.offset(1, 5, 1), Blocks.STONE); Body.of(c).set.keySet().removeIf(p -> p.getX() < two.getX()); }, two,
            () -> !fell && l.getBlockState(two).is(Blocks.COBBLESTONE) && l.getBlockState(six).is(Blocks.COBBLESTONE) && result(c).contains("7, the nearest at " + Job.xyz(o.offset(8, 5, 0)) + ": test-mock-player would be cut off without it")));
        out.add(new Case("tidy, they stand right at its end", call("tidy", ""), 10, 6, 9.4, 9.4, 0, false, false, true, pick, two, () -> !fell && l.getBlockState(two).isAir() && l.getBlockState(six).isAir()));
        // what has to go on as ever
        out.add(new Case("tidy, they stand behind him", call("tidy", ""), 10, 6, 13.5, 13.5, 0, false, false, true, pick, two, () -> !fell && Body.of(c).set.keySet().stream().allMatch(p -> l.getBlockState(p).isAir())));
        out.add(new Case("a tunnel side by side", call("tunnel", "\"way\":\"east\",\"length\":6,\"from\":\"" + Job.xyz(o.offset(2, 0, 0)) + "\""), 0, 0, 0.5, 7.5, 0.05, false, false, true, () -> { fill(l, o.offset(2, 0, -3), o.offset(14, 5, 3), Blocks.STONE); fill(l, o.offset(2, 0, 1), o.offset(10, 1, 1), Blocks.AIR); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); }, null,
            () -> BlockPos.betweenClosedStream(o.offset(2, 0, 0), o.offset(7, 1, 0)).allMatch(p -> l.getBlockState(p).isAir())));
        out.add(new Case("a trench beside them on flat ground", call("dig", "\"at\":\"" + Job.xyz(o.offset(2, -1, 0)) + "\",\"to\":\"" + Job.xyz(o.offset(7, -1, 0)) + "\""), 0, 0, 1.5, 7.5, 0.05, false, false, true, () -> c.getInventory().add(new ItemStack(Items.DIAMOND_SHOVEL)), null,
            () -> BlockPos.betweenClosedStream(o.offset(2, -1, 0), o.offset(7, -1, 0)).allMatch(p -> l.getBlockState(p).isAir())));
        out.add(new Case("the ground they stand on", call("dig", "\"at\":\"" + Job.xyz(o.offset(3, -1, 1)) + "\""), 0, 0, 3.5, 3.5, 0, false, false, true, () -> c.getInventory().add(new ItemStack(Items.DIAMOND_SHOVEL)), null, () -> !l.getBlockState(o.offset(3, -1, 1)).isAir() && result(c).contains("test-mock-player stands on the grass block")));
        return out.stream().filter(x -> x.name.matches(".*(" + System.getProperty("claude.leg", "") + ").*")).toList();
    }

    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        if (table == null) { table = new ArrayList<>(); at = 0; } Body.test = true; BlockPos o = MindStages.scene(t, 66450, c, h, level, mock); if (t[0] < 14) return true;
        if (cases == null) cases = cases(c, level, mock, o); Case s = cases.get(at); var p = mock[0]; double top = o.getY() + s.y, z = o.getZ() + (s.last == null ? 1.5 : 0.5);
        if (t[0] == 14) { c.mind = null; c.body = null; c.jobs.clear(); c.getInventory().clearContent(); s.set.run(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-6, -4, -6), o.offset(15, 10, 6))) Body.saw(c, q.immutable()); MindStages.mortal(p, c); fell = began = knew = false; end = -1; gap = 0; vy = 0;
            boolean late = s.name.contains("unseen"); int[] sent = {0}; MindStages.lead(said -> sent[0] == 0 && said.contains("now:") ? late && sent[0]++ == 0 ? MindStages.call("a0", "wait", "\"timeout_seconds\":12") : sent[0]++ == 0 ? s.calls : "" : late && sent[0] == 1 && said.contains("{a0}") ? sent[0]++ == 1 ? s.calls : "" : ""); }
        if (t[0] < 30) { c.teleportTo(level, o.getX() + s.x + 0.5, top, o.getZ() + 0.5, 90f, 0f); c.setDeltaMovement(Vec3.ZERO); c.setHealth(20); }
        if (t[0] == 20 || t[0] < 30 && !p.onGround()) { p.setShiftKeyDown(false); p.moveTo(o.getX() + (s.last == null || s.from > 9 || s.from < 1 ? s.from : 13.5), s.last == null ? o.getY() : o.getY() + 6, z, 90, 0); p.move(MoverType.PLAYER, new Vec3(0, -0.01, 0)); }
        if (t[0] == 30) ChatListener.respond(p, "now:", false); if (t[0] < 32) return true;
        // they come: as the server moves a player whose game sends its steps, and nobody walks on into a gap he has had a quarter of a second to see
        boolean on = s.last != null && c.body != null && c.body.keys != null && s.last.equals(c.body.keys.on), down = !s.calls.contains("tidy") || c.getY() < o.getY() + 5.5;
        if (!began && s.last != null && s.from < 9 && (s.early ? down : on)) { began = true; p.moveTo(o.getX() + s.from, o.getY() + 6, z, 90, 0); p.setShiftKeyDown(s.crouch); }
        else if (s.last == null) began = true;
        if (!fell) { double dx = !began || Math.abs(o.getX() + s.to - p.getX()) < s.pace ? 0 : Math.signum(o.getX() + s.to - p.getX()) * s.pace; if (s.last != null && dx < 0 && !s.crouch && level.getBlockState(BlockPos.containing(p.getX() - 0.6, o.getY() + 5, z)).isAir() && ++gap > 5) dx = 0;
            vy = p.onGround() ? began && s.hop ? 0.42 : -0.0784 : (vy - 0.08) * 0.98; p.move(MoverType.PLAYER, new Vec3(dx, vy, 0)); p.setKnownMovement(new Vec3(dx, vy, 0));
            if (on) knew |= com.claudemod.entity.life.Perception.aware(c, p) || c.sees(p); if (s.last != null && p.getY() < o.getY() + 5.4) { fell = true; ClaudeMod.LOGGER.info("[under] {}: THEY FALL at tick {} from {}, he's at {}, at {}", s.name, t[0], p.position(), c.position(), c.body == null || c.body.keys == null ? null : c.body.keys.on); } }
        if (fell) p.moveTo(o.getX() + 13.5, o.getY() + 6, z, 90, 0); p.setHealth(20); p.clearFire();
        if (end < 0 && (!result(c).isEmpty() || t[0] == 900)) end = t[0]; if (end < 0 || t[0] < end + 25) return true;
        boolean ok = s.good.getAsBoolean(); String line = (ok ? "ok  " : "BAD ") + s.name + ": " + (fell ? "they fell; " : "") + (s.last == null ? "" : knew ? "he knew of them; " : "he knew nothing of them; ") + (t[0] >= 900 ? "never over; " : "") + result(c); table.add(line); ClaudeMod.LOGGER.info("[under] {}", line);
        if (++at < cases.size()) { t[0] = 0; return true; }
        for (String x : table) ClaudeMod.LOGGER.info("[under] | {}", x); ClaudeBodyTest.check(table.stream().noneMatch(x -> x.startsWith("BAD")), table.stream().filter(x -> x.startsWith("BAD")).count() + " of " + table.size() + ": " + String.join(" // ", table));
        MindStages.done(stage, t, c, level, o, "nothing goes from under a player: " + table.size() + " ways"); return true;
    }
}
