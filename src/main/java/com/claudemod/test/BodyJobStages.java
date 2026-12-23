package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The new body's jobs. Stage 3171: collect. */
final class BodyJobStages {
    private BodyJobStages() {}

    /** The jobs his mind calls, each a leg of WalkStages'. */
    static List<WalkStages.Leg> legs(int stage, ClaudeEntity c, ServerLevel level, BlockPos o) {
        List<WalkStages.Leg> l = new ArrayList<>(); BlockState stone = Blocks.STONE.defaultBlockState(); BlockPos p = o.offset(5, 0, 0); int[] n = {0}; var pack = c.getInventory();
        Runnable kit = () -> { for (var i : List.of(Items.IRON_AXE, Items.IRON_PICKAXE)) pack.add(new ItemStack(i)); pack.add(new ItemStack(Items.DIRT, 16)); };
        java.util.function.ToIntFunction<Predicate<BlockState>> stand = is -> (int) BlockPos.betweenClosedStream(o.offset(-14, -3, -14), o.offset(14, 20, 14)).filter(q -> is.test(level.getBlockState(q))).count(); Predicate<BlockState> log = s -> s.is(BlockTags.LOGS);
        java.util.function.BiConsumer<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>>, Integer> tree = (k, seed) -> { level.setBlock(p.below(), Blocks.DIRT.defaultBlockState(), 3); ClaudeBodyTest.check(level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(k).place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), p), "no tree grew"); n[0] = stand.applyAsInt(log); com.claudemod.ClaudeMod.LOGGER.info("[walk] a tree of {} logs", n[0]); };
        l.add(new WalkStages.Leg("three logs", o.offset(-3, 0, 0), p, WalkStages.run(8) + 3 * 16 + 40, null, () -> { kit.run(); tree.accept(TreeFeatures.OAK, 2); }, collect("#logs", 3), () -> pack.countItem(Items.OAK_LOG) == 3));
        for (var k : Map.of("a whole oak", TreeFeatures.OAK, "a whole birch", TreeFeatures.BIRCH, "a whole spruce", TreeFeatures.SPRUCE, "a big oak", TreeFeatures.FANCY_OAK).entrySet())
            l.add(new WalkStages.Leg(k.getKey(), o.offset(-3, 0, 0), p, 1200, "that's all the #logs you've seen", () -> { kit.run(); tree.accept(k.getValue(), 2); }, collect("#logs", 64), () -> stand.applyAsInt(log) == 0 && pack.items.stream().filter(i -> i.is(ItemTags.LOGS)).mapToInt(ItemStack::getCount).sum() == n[0]));
        l.add(new WalkStages.Leg("coal in a wall, one of it behind a stone", o, p, 200, "3 of 4, and that's all the coal_ore you've seen", () -> { kit.run(); WalkStages.fill(level, p.offset(0, 0, -4), p.offset(4, 5, 4), stone); for (int[] q : new int[][] {{0, 1, -2}, {0, 1, -1}, {0, 2, 2}, {1, 1, 1}}) level.setBlock(p.offset(q[0], q[1], q[2]), Blocks.COAL_ORE.defaultBlockState(), 3); level.setBlock(p.offset(2, 1, 1), Blocks.AIR.defaultBlockState(), 3); /* (in a hollow he can't see) */ }, collect("coal_ore", 4), () -> pack.countItem(Items.COAL) == 3 && level.getBlockState(p.offset(1, 1, 1)).is(Blocks.COAL_ORE)));
        l.add(new WalkStages.Leg("a vein into the wall", o, p, 260, "5 of 9, and that's all the coal_ore you've seen", () -> { kit.run(); WalkStages.fill(level, p.offset(0, 0, -4), p.offset(6, 5, 4), stone); for (int[] q : new int[][] {{0, 1, 0}, {1, 1, 0}, {2, 1, 0}, {2, 1, 1}, {3, 1, 0}}) level.setBlock(p.offset(q[0], q[1], q[2]), Blocks.COAL_ORE.defaultBlockState(), 3); }, collect("coal_ore", 9), () -> pack.countItem(Items.COAL) == 5));
        l.add(new WalkStages.Leg("stone he stands on, a drop under it", o, p, 20 * 14 + 160, null, () -> { kit.run(); WalkStages.fill(level, o.offset(-6, -3, -6), o.offset(6, -3, 6), Blocks.AIR.defaultBlockState()); WalkStages.fill(level, o.offset(-6, -2, -6), o.offset(6, -1, 6), stone); }, collect("stone", 20), () -> pack.countItem(Items.COBBLESTONE) >= 20 && c.getY() > o.getY() - 2.1));
        l.add(new WalkStages.Leg("a diamond he stands on, a hollow under it", o, p, 120, null, () -> { kit.run(); WalkStages.fill(level, o.offset(-3, -8, -3), o.offset(3, -4, 3), stone); WalkStages.fill(level, o.offset(0, -5, 0), o.offset(0, -4, 0), Blocks.AIR.defaultBlockState()); WalkStages.fill(level, o.offset(0, -3, 0), o.offset(0, -2, 0), Blocks.AIR.defaultBlockState()); level.setBlock(o.below(), Blocks.DIAMOND_ORE.defaultBlockState(), 3); }, collect("diamond_ore", 1), () -> pack.countItem(Items.DIAMOND) == 1));
        l.add(new WalkStages.Leg("diamonds, the nearer with lava behind glass beside it", o.offset(-2, 0, 0), p, WalkStages.run(12) + 80, null, () -> { kit.run(); WalkStages.fill(level, p.offset(0, 0, -5), p.offset(3, 3, 9), stone); level.setBlock(p.offset(0, 1, 1), Blocks.GLASS.defaultBlockState(), 3); level.setBlock(p.offset(1, 1, 1), Blocks.LAVA.defaultBlockState(), 3); level.setBlock(p.offset(0, 2, 1), Blocks.GLASS.defaultBlockState(), 3); level.setBlock(p.offset(1, 2, 1), Blocks.DIAMOND_ORE.defaultBlockState(), 3); level.setBlock(p.offset(0, 1, 8), Blocks.DIAMOND_ORE.defaultBlockState(), 3); }, collect("diamond_ore", 1), () -> pack.countItem(Items.DIAMOND) == 1 && level.getBlockState(p.offset(1, 2, 1)).is(Blocks.DIAMOND_ORE)));
        l.add(new WalkStages.Leg("iron with a wooden pickaxe", o, p, 60, "with what's on you it gives nothing", () -> { pack.add(new ItemStack(Items.WOODEN_PICKAXE)); level.setBlock(p, Blocks.IRON_ORE.defaultBlockState(), 3); }, collect("iron_ore", 1), () -> level.getBlockState(p).is(Blocks.IRON_ORE)));
        l.add(new WalkStages.Leg("somebody's logs", o, p, 60, "'s", () -> { kit.run(); for (int y = 0; y < 3; y++) { level.setBlock(p.offset(0, y, 5), Blocks.OAK_LOG.defaultBlockState(), 3); com.claudemod.entity.life.Owners.put(WalkStages.owner(level), level, p.offset(0, y, 5)); } }, collect("oak_log", 2), () -> stand.applyAsInt(log) == 3));
        l.add(new WalkStages.Leg("a full pack", o, p, 200, "your pack is full", () -> { for (int i = 0; i < 36; i++) pack.setItem(i, new ItemStack(Items.DIRT, 64)); for (int y = 0; y < 3; y++) level.setBlock(p.above(y), Blocks.OAK_LOG.defaultBlockState(), 3); }, collect("oak_log", 2), () -> stand.applyAsInt(log) == 2));
        l.add(new WalkStages.Leg("ripe wheat, for the wheat", o, p, 160, null, () -> { for (int z = -2; z <= 2; z++) { level.setBlock(p.offset(0, -1, z), Blocks.FARMLAND.defaultBlockState(), 2); level.setBlock(p.offset(0, 0, z), ((CropBlock) Blocks.WHEAT).getStateForAge(z % 2 == 0 ? 7 : 3), 2); } }, MindStages.call("a1", "collect", "\"what\":\"wheat[age=7]\",\"count\":3,\"item\":\"wheat\""), () -> pack.countItem(Items.WHEAT) == 3 && stand.applyAsInt(s -> s.is(Blocks.WHEAT)) == 2));
        return l;
    }
    private static String collect(String what, int n) { return MindStages.call("a1", "collect", "\"what\":\"" + what + "\",\"count\":" + n); }
}
