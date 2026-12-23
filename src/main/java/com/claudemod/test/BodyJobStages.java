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

/** The new body's jobs. Stage 3171: collect; 3172: digging out a box, and until. */
final class BodyJobStages {
    private BodyJobStages() {}

    /** The jobs his mind calls, each a leg of WalkStages'. */
    static List<WalkStages.Leg> legs(int stage, ClaudeEntity c, ServerLevel level, BlockPos o) {
        List<WalkStages.Leg> l = new ArrayList<>(); BlockState stone = Blocks.STONE.defaultBlockState(); BlockPos p = o.offset(5, 0, 0); int[] n = {0}; var pack = c.getInventory();
        Runnable kit = () -> { for (var i : List.of(Items.IRON_AXE, Items.IRON_PICKAXE)) pack.add(new ItemStack(i)); pack.add(new ItemStack(Items.DIRT, 16)); };
        java.util.function.ToIntFunction<Predicate<BlockState>> stand = is -> (int) BlockPos.betweenClosedStream(o.offset(-14, -3, -14), o.offset(14, 20, 14)).filter(q -> is.test(level.getBlockState(q))).count(); Predicate<BlockState> log = s -> s.is(BlockTags.LOGS);
        java.util.function.BiConsumer<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>>, Integer> tree = (k, seed) -> { level.setBlock(p.below(), Blocks.DIRT.defaultBlockState(), 3); ClaudeBodyTest.check(level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(k).place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), p), "no tree grew"); n[0] = stand.applyAsInt(log); com.claudemod.ClaudeMod.LOGGER.info("[walk] a tree of {} logs", n[0]); };
        if (stage == 3172) return boxes(l, c, level, o);
        if (stage == 3173) return mines(l, c, level, o);
        if (stage == 3174) return hands(l, c, level, o);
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
    private static List<WalkStages.Leg> boxes(List<WalkStages.Leg> l, ClaudeEntity c, ServerLevel level, BlockPos o) {
        BlockState stone = Blocks.STONE.defaultBlockState(), air = Blocks.AIR.defaultBlockState(); BlockPos p = o.offset(5, 0, 0), top = o.offset(0, 16, 0); var pack = c.getInventory(); int[] n = {0};
        java.util.function.IntSupplier rock = () -> (int) BlockPos.betweenClosedStream(o.offset(-8, 0, -8), o.offset(24, 20, 8)).filter(q -> level.getBlockState(q).is(Blocks.STONE)).count();
        java.util.function.BiPredicate<BlockPos, BlockPos> out = (a, b) -> BlockPos.betweenClosedStream(a, b).allMatch(q -> level.getBlockState(q).isAir());
        Runnable kit = () -> { pack.add(new ItemStack(Items.IRON_PICKAXE)); pack.add(new ItemStack(Items.DIRT, 16)); n[0] = rock.getAsInt(); }; Runnable hill = () -> WalkStages.fill(level, p.offset(0, 0, -5), p.offset(16, 6, 5), stone), high = () -> WalkStages.fill(level, o.offset(-6, 0, -6), o.offset(20, 15, 6), stone);
        BlockPos a = p, b = p.offset(11, 1, 0);
        l.add(new WalkStages.Leg("a tunnel", o, b, 24 * 14 + 80, null, () -> { hill.run(); kit.run(); }, box(a, b, ""), () -> out.test(a, b) && n[0] - rock.getAsInt() == 24));
        l.add(new WalkStages.Leg("a tunnel till diamonds show", o, b, 16 * 14 + 80, null, () -> { hill.run(); level.setBlock(p.offset(6, 1, 1), Blocks.DIAMOND_ORE.defaultBlockState(), 3); level.setBlock(p.offset(3, 1, 3), Blocks.DIAMOND_ORE.defaultBlockState(), 3); kit.run(); }, box(a, b, ",\"until\":\"#diamond_ores\""), () -> c.jobs.peekLast().result.contains("at " + MindStages.xyz(p.offset(6, 1, 1)) + " is in sight") && level.getBlockState(p.offset(10, 1, 0)).is(Blocks.STONE)));
        l.add(new WalkStages.Leg("a room", o, p, 100 * 14 + 200, null, () -> { hill.run(); kit.run(); }, box(p.offset(0, 0, -2), p.offset(4, 3, 2), ""), () -> out.test(p.offset(0, 0, -2), p.offset(4, 3, 2)) && n[0] - rock.getAsInt() == 100));
        l.add(new WalkStages.Leg("a pit four deep", top, o, 36 * 14 + 100, null, () -> { high.run(); kit.run(); }, box(o.offset(-1, 12, -1), o.offset(1, 15, 1), ""), () -> out.test(o.offset(-1, 12, -1), o.offset(1, 15, 1)) && n[0] - rock.getAsInt() == 36));
        l.add(new WalkStages.Leg("a tunnel under gravel", o, b, 24 * 14 + 9 * (12 + 10) + 100, null, () -> { hill.run(); WalkStages.fill(level, p.offset(4, 2, 0), p.offset(6, 4, 0), Blocks.GRAVEL.defaultBlockState()); kit.run(); }, box(a, b, ""), () -> out.test(a, b)));
        l.add(new WalkStages.Leg("somebody's block in it", o, b, 500, "one at " + MindStages.xyz(p.offset(3, 1, 0)) + ": test-mock-player's", () -> { hill.run(); com.claudemod.entity.life.Owners.put(WalkStages.owner(level), level, p.offset(3, 1, 0)); kit.run(); }, box(a, b, ""), () -> { int in = (int) BlockPos.betweenClosedStream(a, b).filter(q -> level.getBlockState(q).isAir()).count(); com.claudemod.entity.life.Owners.resetForTest(level.getServer()); return in >= 9 && n[0] - rock.getAsInt() == in; })); // (what he sees under it goes too; nothing beside the tunnel does)
        l.add(new WalkStages.Leg("lava beside the tunnel", o, b, 500, "", () -> { hill.run(); level.setBlock(p.offset(6, 0, 1), Blocks.LAVA.defaultBlockState(), 3); kit.run(); }, box(a, b, ""), () -> c.getHealth() >= 20));
        l.add(new WalkStages.Leg("a walk till iron shows", o.offset(-6, 0, 0), o, 90, null, () -> { WalkStages.fill(level, o.offset(2, 0, 2), o.offset(2, 4, 8), stone); level.setBlock(o.offset(4, 1, 5), Blocks.IRON_ORE.defaultBlockState(), 3); kit.run(); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(18, 0, 0)) + "\",\"until\":\"iron_ore\""), () -> c.jobs.peekLast().result.contains("iron ore at " + MindStages.xyz(o.offset(4, 1, 5)) + " is in sight") && c.getX() < o.getX() + 9));
        return l;
    }
    /** What his hands could do to somebody beside it, and the same with nobody there: that he does. */
    private static List<WalkStages.Leg> hands(List<WalkStages.Leg> l, ClaudeEntity c, ServerLevel level, BlockPos o) {
        BlockPos p = o.offset(3, 0, 0), her = o.offset(4, 0, 0), under = her.below(); var pack = c.getInventory(); String at = "\"on\":\"" + MindStages.xyz(p.below()) + "\",\"with\":";
        java.util.function.Predicate<net.minecraft.world.level.block.Block> there = b -> BlockPos.betweenClosedStream(o.offset(-2, 0, -4), o.offset(8, 1, 4)).anyMatch(q -> level.getBlockState(q).is(b));
        Runnable kit = () -> { c.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400, 4)); /* (the bottle splashes him too) */ pack.add(new ItemStack(Items.LAVA_BUCKET)); pack.add(new ItemStack(Items.FLINT_AND_STEEL)); pack.add(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.HARMING)); pack.add(new ItemStack(Items.IRON_SHOVEL)); WalkStages.fill(level, o.offset(3, -8, -2), o.offset(6, -2, 2), Blocks.AIR.defaultBlockState()); WalkStages.fill(level, o.offset(3, -1, -2), o.offset(6, -1, 2), Blocks.DIRT.defaultBlockState()); };
        String lava = MindStages.call("a1", "use", at + "\"lava_bucket\""), fire = MindStages.call("a1", "use", at + "\"flint_and_steel\""), bottle = MindStages.call("a1", "use", at + "\"splash_potion\""), dig = MindStages.call("a1", "dig", "\"at\":\"" + MindStages.xyz(under) + "\"");
        for (boolean by : new boolean[] {true, false}) { String who = by ? " next to a person" : ", nobody there", no = by ? "test-mock-player" : null;
            l.add(new WalkStages.Leg("lava" + who, o, her, 100, no, kit, lava, () -> there.test(Blocks.LAVA) != by));
            l.add(new WalkStages.Leg("a fire" + who, o, her, 100, no, kit, fire, () -> there.test(Blocks.FIRE) != by));
            l.add(new WalkStages.Leg("a harming bottle" + who, o, her, 100, no, kit, bottle, () -> pack.countItem(Items.SPLASH_POTION) == (by ? 1 : 0)));
            l.add(new WalkStages.Leg("the ground" + who, o, her, 100, no, kit, dig, () -> level.getBlockState(under).isAir() != by));
            l.add(new WalkStages.Leg("a pit" + who, o, her, 200, no, kit, box(under, under.east(), ""), () -> level.getBlockState(under).isAir() != by && level.getBlockState(under.east()).isAir()));
        }
        return l;
    }
    /** Stairs and level tunnels, two wide to the east, and what they leave behind them. */
    private static List<WalkStages.Leg> mines(List<WalkStages.Leg> l, ClaudeEntity c, ServerLevel level, BlockPos o) {
        BlockState stone = Blocks.STONE.defaultBlockState(), air = Blocks.AIR.defaultBlockState(); BlockPos p = o.offset(5, 0, 0), top = o.offset(0, 16, 0); var pack = c.getInventory();
        Runnable kit = () -> { pack.add(new ItemStack(Items.IRON_PICKAXE)); pack.add(new ItemStack(Items.COBBLESTONE, 32)); pack.add(new ItemStack(Items.TORCH, 16)); };
        Runnable high = () -> { WalkStages.fill(level, o.offset(-6, 0, -6), o.offset(28, 15, 8), stone); kit.run(); }, hill = () -> { WalkStages.fill(level, p.offset(0, -4, -6), p.offset(22, 9, 8), stone); kit.run(); };
        // from x a to x b: open that high and two wide on a floor, with walls and a roof, no step over one; torches on the right-hand wall only, no two closer than six rows, none further than that
        java.util.function.ToIntFunction<int[]> flaws = r -> {
            int bad = 0, was = c.getBlockY(), lit = r[1] + 1; // (back from where he stands)
            for (int x = c.getBlockX() - o.getX(); x >= r[0]; x--) {
                int y = was; for (int d : new int[] {0, 1, -1}) if (level.getBlockState(new BlockPos(o.getX() + x, was + d, o.getZ())).isAir() && !level.getBlockState(new BlockPos(o.getX() + x, was + d - 1, o.getZ())).isAir()) { y = was + d; break; }
                was = y; if (x > r[1]) continue; List<String> no = new ArrayList<>();
                for (int z = 0; z < 2; z++) { BlockPos f = new BlockPos(o.getX() + x, y, o.getZ() + z); if (!level.getBlockState(f.below()).isSolid()) no.add("no floor at " + z); if (!level.getBlockState(f.above(r[2])).isSolid()) no.add("no roof at " + z); for (int up = 0; up < r[2]; up++) { BlockState s = level.getBlockState(f.above(up)); if (s.is(Blocks.WALL_TORCH) && z == 1 && up == 1) { if (lit - x > 6 || lit - x < 6 && lit <= r[1]) no.add("a torch " + (lit - x) + " off the next"); lit = x; } else if (!s.isAir()) no.add(s.getBlock() + " at " + up + " " + z); } }
                for (int up = 0; up < r[2]; up++) for (int z : new int[] {-1, 2}) { BlockState s = level.getBlockState(new BlockPos(o.getX() + x, y + up, o.getZ() + z)); if (!s.isSolid() || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) no.add(s.getBlock() + " in the wall at " + up + " " + z); }
                if (!no.isEmpty()) { bad += no.size(); com.claudemod.ClaudeMod.LOGGER.info("[walk] flaws at x {} y {}: {}", x, y - o.getY(), no); }
            }
            if (lit - r[0] > 6) { bad++; com.claudemod.ClaudeMod.LOGGER.info("[walk] flaws: dark to x {}", lit); } return bad;
        };
        java.util.function.IntSupplier litter = () -> level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(40)).size();
        l.add(new WalkStages.Leg("stairs twelve down", top, o.offset(13, 4, 0), 12 * 8 * 14 + 300, null, high, tunnel("east", "\"to_y\":" + (o.getY() + 4)), () -> flaws.applyAsInt(new int[] {6, 13, 4}) == 0 && litter.getAsInt() < 4));
        l.add(new WalkStages.Leg("stairs four down and back up them on foot", top, top, 4 * 8 * 14 + 300, null, high, tunnel("east", "\"to_y\":" + (o.getY() + 11)) + "," + MindStages.call("a2", "go", "\"to\":\"" + MindStages.xyz(top) + "\",\"within\":1,\"on_foot\":true"), () -> c.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(top)) < 2));
        l.add(new WalkStages.Leg("stairs over a cave", top, o.offset(22, 3, 0), 22 * 8 * 14 + 900, null, () -> { high.run(); WalkStages.fill(level, o.offset(9, 2, -3), o.offset(15, 10, 5), air); }, tunnel("east", "\"to_y\":" + (o.getY() + 3)), () -> flaws.applyAsInt(new int[] {6, c.blockPosition().getX() - o.getX(), 4}) == 0));
        l.add(new WalkStages.Leg("stairs up and out", o, o.offset(17, 12, 0), 12 * 8 * 14 + 300, null, () -> { WalkStages.fill(level, o.offset(-6, 15, -6), o.offset(28, 15, 8), air); WalkStages.fill(level, p.offset(0, 0, -6), p.offset(20, 9, 8), stone); kit.run(); }, tunnel("east", "\"to_y\":" + (o.getY() + 10) + ",\"from\":\"" + MindStages.xyz(p) + "\""), () -> c.getY() == o.getY() + 10 && flaws.applyAsInt(new int[] {5, 10, 4}) == 0 && !c.jobs.peekLast().result.contains("closed")));
        l.add(new WalkStages.Leg("stairs down, stopped, and on from there", top, o.offset(13, 4, 0), 12 * 8 * 14 + 400, null, high, tunnel("east", "\"to_y\":" + (o.getY() + 10)) + "," + MindStages.call("a2", "tunnel", "\"way\":\"east\",\"to_y\":" + (o.getY() + 4) + ",\"from\":\"" + MindStages.xyz(o.offset(7, 10, 0)) + "\""), () -> flaws.applyAsInt(new int[] {6, 13, 4}) == 0));
        l.add(new WalkStages.Leg("a level tunnel past ore", o, p.offset(15, 0, 0), 16 * 6 * 14 + 700, null, () -> { hill.run(); for (int[] q : new int[][] {{3, 1, -1}, {3, 1, -2}, {3, 2, -2}, {7, 3, 0}, {7, 4, 0}, {10, -1, 1}, {12, 1, 0}}) level.setBlock(p.offset(q[0], q[1], q[2]), Blocks.COAL_ORE.defaultBlockState(), 3); }, tunnel("east", "\"length\":16,\"from\":\"" + MindStages.xyz(p) + "\""), () -> pack.countItem(Items.COAL) == 7 && flaws.applyAsInt(new int[] {5, 20, 3}) == 0 && litter.getAsInt() < 4));
        l.add(new WalkStages.Leg("a diamond in the way, a stone pickaxe", o, p, 6 * 6 * 14 + 200, "diamond ore is in the way at " + MindStages.xyz(p.offset(4, 1, 1)), () -> { hill.run(); pack.setItem(0, new ItemStack(Items.STONE_PICKAXE)); level.setBlock(p.offset(4, 1, 1), Blocks.DIAMOND_ORE.defaultBlockState(), 3); }, tunnel("east", "\"length\":16,\"from\":\"" + MindStages.xyz(p) + "\""), () -> level.getBlockState(p.offset(4, 1, 1)).is(Blocks.DIAMOND_ORE)));
        l.add(new WalkStages.Leg("a level tunnel through a cave", o, p.offset(15, 0, 0), 16 * 6 * 14 + 900, null, () -> { hill.run(); WalkStages.fill(level, p.offset(5, -3, -3), p.offset(9, 5, 4), air); }, tunnel("east", "\"length\":16,\"from\":\"" + MindStages.xyz(p) + "\""), () -> flaws.applyAsInt(new int[] {5, 20, 3}) == 0));
        for (var k : Map.of("lava", Blocks.LAVA, "water", Blocks.WATER).entrySet())
            l.add(new WalkStages.Leg("a level tunnel into " + k.getKey(), o, p.offset(15, 0, 0), 16 * 6 * 14 + 900, null, () -> { hill.run(); for (int[] q : new int[][] {{5, 1, 0}, {5, 1, -1}, {8, 0, 2}, {11, 3, 1}}) level.setBlock(p.offset(q[0], q[1], q[2]), k.getValue().defaultBlockState(), 3); }, tunnel("east", "\"length\":16,\"from\":\"" + MindStages.xyz(p) + "\""), () -> c.getHealth() >= 20 && flaws.applyAsInt(new int[] {5, 20, 3}) == 0));
        java.util.function.IntSupplier his = () -> (int) BlockPos.betweenClosedStream(o.offset(-20, 0, -20), o.offset(28, 24, 20)).filter(q -> level.getBlockState(q).is(Blocks.COBBLESTONE)).count(); BlockPos over = o.offset(14, 15, 0), roof = p.offset(1, 7, 0);
        Runnable canyon = () -> { WalkStages.fill(level, o.offset(-6, 0, -20), o.offset(28, 14, 20), stone); WalkStages.fill(level, o.offset(-6, 15, -20), o.offset(28, 15, 20), air); WalkStages.fill(level, o.offset(4, 0, -20), o.offset(10, 14, 20), air); kit.run(); };
        l.add(new WalkStages.Leg("a bridge, taken back from the far side", o.offset(0, 15, 0), over, 700, null, canyon, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(over) + "\"") + "," + MindStages.call("a2", "tidy", ""), () -> his.getAsInt() == 0 && c.getX() > o.getX() + 10.7 && c.getY() == o.getY() + 15 && c.jobs.peekLast().result.contains("you took back 7")));
        l.add(new WalkStages.Leg("a tower, taken back from the top", o, roof, 700, null, () -> { WalkStages.fill(level, p, p.offset(2, 6, 0), Blocks.OBSIDIAN.defaultBlockState()); kit.run(); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(roof) + "\"") + "," + MindStages.call("a2", "tidy", ""), () -> his.getAsInt() == 0 && c.getHealth() >= 20));
        return l;
    }
    private static String tunnel(String way, String more) { return MindStages.call("a1", "tunnel", "\"way\":\"" + way + "\"," + more); }
    private static String box(BlockPos a, BlockPos b, String more) { return MindStages.call("a1", "dig", "\"at\":\"" + MindStages.xyz(a) + "\",\"to\":\"" + MindStages.xyz(b) + "\"" + more); }
    private static String collect(String what, int n) { return MindStages.call("a1", "collect", "\"what\":\"" + what + "\",\"count\":" + n); }
}
