package com.claudemod.test;

import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Small finds of 12-28, as legs of WalkStages. 3611: a hot floor and the plain one beside it. 3609: what goes into a slot of a chest's own. 3607: `collect`, and the next one is far. */
final class SmallStages {
    private static BlockPos special; private static boolean listed; private static SimpleContainer room, own;

    /** A chest with one slot more, for a hopper that works on it: on the window's list of slots, or only where the window answers for its number, as some mods have theirs. What he sends in goes there first. */
    private static final class Kept extends ChestMenu {
        private final Slot up = new Slot(own, 0, 0, 0) { @Override public boolean mayPlace(ItemStack s) { return s.is(Items.HOPPER); } @Override public com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> getNoItemIcon() { return com.mojang.datafixers.util.Pair.of(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS, net.minecraft.resources.ResourceLocation.withDefaultNamespace("item/empty_upgrade_slot")); } };
        Kept(int id, Inventory inv) { super(MenuType.GENERIC_9x3, id, inv, room, 3); if (listed) addSlot(up); else up.index = slots.size(); }
        @Override public boolean isValidSlotIndex(int i) { return super.isValidSlotIndex(i) || i == slots.size() && !listed; }
        @Override public Slot getSlot(int i) { return i == slots.size() && !listed ? up : super.getSlot(i); }
        @Override public ItemStack quickMoveStack(Player p, int i) { Slot s = getSlot(i); if (i < 27 || i > 62 || !up.mayPlace(s.getItem()) || up.hasItem()) return super.quickMoveStack(p, i); up.set(s.getItem().split(1)); s.setChanged(); return ItemStack.EMPTY; }
    }

    static List<WalkStages.Leg> legs(int stage, ClaudeEntity c, ServerLevel level, BlockPos o) {
        List<WalkStages.Leg> l = new ArrayList<>(); Inventory pack = c.getInventory();
        if (stage == 3982) { // (main, 12-31 02:42 and 02:52: in his tunnel with a pipe for its floor he hopped under the way out, 57 s and 39, each hop with a carrot begun and let go; and about twenty times that day "held" at the same step, a block under himself)
            var table = Blocks.ENCHANTING_TABLE.defaultBlockState(); var snow = Blocks.SNOW.defaultBlockState();
            for (String of : new String[] {"a leap up", "a leap up, hungry in it", "a block over it, hungry from the start", "a block under him", "a block under him, hungry in it", "a block under him, hungry from the start", "a block under him, off a table", "a block under him, off a table, hungry in it", "through its side, off too low a floor", "through its side, off too low a floor, hungry in it"}) {
                boolean under = of.contains("under him"), side = of.contains("side"), deep = under || side; BlockPos out = o.offset(9, -2, 0), to = o.offset(9, deep ? 1 : 0, 5);
                var floor = of.contains("table") ? table : snow.setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, side ? 6 : 7); // (three quarters of a block high, and five eighths: a block under himself needs 1.25 and 1.375 of a leap, and his is 1.252)
                l.add(new WalkStages.Leg("out of a tunnel, " + of, o.offset(4, -1, 0), to, side ? 120 : of.contains("hungry") ? 110 : 70, null, () -> { c.getInventory().add(new ItemStack(Items.CARROT, 8)); if (deep) c.getInventory().add(new ItemStack(Items.COBBLESTONE, 8));
                    WalkStages.fill(level, o.offset(1, -4, -3), o.offset(14, deep ? 0 : -1, 6), Blocks.BEDROCK.defaultBlockState()); WalkStages.fill(level, o.offset(3, 0, -1), o.offset(8, 1, 1), Blocks.BEDROCK.defaultBlockState()); WalkStages.fill(level, o.offset(4, -1, 0), o.offset(9, 0, 0), Blocks.AIR.defaultBlockState()); // (the roof: the way out is at its end)
                    WalkStages.fill(level, o.offset(4, -2, 0), out, floor); if (of.contains("over")) level.setBlock(out.above(3), Blocks.DIRT.defaultBlockState(), 2); if (side) WalkStages.fill(level, out.offset(0, 1, 1), out.offset(0, 2, 1), Blocks.DIRT.defaultBlockState()); },
                    MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(to) + "\""), () -> of.contains("hungry") == c.getInventory().countItem(Items.CARROT) < 8)); }
            return l;
        }
        if (stage == 3620) { // (the bots' server, 12-28: a mod's metal in two packs and ore after ore told of by its name only, all of them short of iron, till a player said a word)
            var rm = level.getServer().getRecipeManager(); var whole = List.copyOf(rm.getRecipes()); var dust = net.minecraft.world.item.crafting.Ingredient.of(com.claudemod.test.OtherMod.RUBY_DUST.get()); var stick = net.minecraft.world.item.crafting.Ingredient.of(Items.STICK);
            java.util.function.BiFunction<net.minecraft.world.item.Item, String[], net.minecraft.world.item.crafting.RecipeHolder<?>> made = (i, rows) -> new net.minecraft.world.item.crafting.RecipeHolder<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "test_" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath()), new net.minecraft.world.item.crafting.ShapedRecipe("", net.minecraft.world.item.crafting.CraftingBookCategory.EQUIPMENT, net.minecraft.world.item.crafting.ShapedRecipePattern.of(String.join("", rows).contains("|") ? java.util.Map.of('#', dust, '|', stick) : java.util.Map.of('#', dust), rows), new ItemStack(i)));
            String worth = "armor 3 toughness 2 in 1 piece, 5 of it; diamond_sword hits for 7.0, 2 of it; diamond_pickaxe digs what a diamond one does, speed 8, 3 of it"; BlockPos ore = o.offset(10, 1, 6);
            l.add(new WalkStages.Leg("a mod's ore comes into sight, what it gives is on him, and he hears what it's worth", o, o.offset(24, 0, 0), 500, null, () -> { var all = new ArrayList<net.minecraft.world.item.crafting.RecipeHolder<?>>(whole); all.add(made.apply(Items.DIAMOND_HELMET, new String[] {"###", "# #"})); all.add(made.apply(Items.DIAMOND_SWORD, new String[] {"#", "#", "|"})); all.add(made.apply(Items.DIAMOND_PICKAXE, new String[] {"###", " | ", " | "}));
                for (var of : java.util.Map.of(Items.COPPER_INGOT, Items.IRON_SWORD, Items.IRON_INGOT, Items.STONE_SWORD).entrySet()) { var club = new ItemStack(com.claudemod.test.OtherMod.RUBY_HAMMER.get()); club.set(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, new ItemStack(of.getValue()).get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS)); // (a mod's club of copper, as good as an iron sword, and one of iron, worse than that)
                    all.add(new net.minecraft.world.item.crafting.RecipeHolder<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "test_club_" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(of.getKey()).getPath()), new net.minecraft.world.item.crafting.ShapedRecipe("", net.minecraft.world.item.crafting.CraftingBookCategory.EQUIPMENT, net.minecraft.world.item.crafting.ShapedRecipePattern.of(java.util.Map.of('#', net.minecraft.world.item.crafting.Ingredient.of(of.getKey()), '|', stick), "#", "#", "|"), club))); } rm.replaceRecipes(all);
                WalkStages.fill(level, o.offset(4, 0, -2), o.offset(4, 5, 16), Blocks.STONE.defaultBlockState()); level.setBlock(ore, com.claudemod.test.OtherMod.RUBY_ORE.get().defaultBlockState(), 3); MindStages.foes.add(ClientStages.stand(OtherModSends.CLERK.get().create(level), level, o.offset(12, 0, 4))); for (var i : List.of(com.claudemod.test.OtherMod.RUBY_DUST.get(), com.claudemod.test.OtherMod.RUBY_GEAR.get(), Items.STICK, Items.DIAMOND, Items.RAW_COPPER, Items.IRON_INGOT)) pack.add(new ItemStack(i)); },
                MindStages.call("a0", "know", "\"about\":\"othermod:dust_ruby\"") + "," + MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(24, 0, 0)) + "\",\"on_foot\":true") + "," + MindStages.call("a2", "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 0, 0)) + "\",\"on_foot\":true"), () -> { rm.replaceRecipes(whole); c.mind.place("othermod:old_mill", o); String said = WalkStages.words(), odd = c.mind.strange(); com.claudemod.ClaudeMod.LOGGER.info("[small]{}", odd); if (!odd.equals(" From mods, met and never looked into: on you othermod:ruby_gear; blocks othermod:ruby_ore; creatures and people othermod:clerk; places othermod:old_mill. Mods whose page you've never read: 1, next othermod.")) return false;
                return WalkStages.heard("othermod:ruby_dust: an item", "In your pack: othermod:ruby_dust, gear of it: " + worth + ".", "othermod:ruby_ore at " + MindStages.xyz(ore), "(gives othermod:", worth + ")", "raw_copper smelts to copper_ingot, gear of it: othermod:ruby_hammer hits for 6.0, 2 of it") && !said.contains("iron_ingot, gear of it") && !said.contains(" stick, gear of it") && !said.contains(" diamond, gear of it"); }));
        }
        if (stage == 3619) { // (the bots' server, 12-28 22:22:59 and 22:50:35: one dug past the hollow another stood in, closed his walls as he does, and the other had no way out)
            BlockState rock = Blocks.STONE.defaultBlockState(), air = Blocks.AIR.defaultBlockState(); var hollow = List.of(o.offset(6, 0, -2), o.offset(7, 0, -2), o.offset(8, 0, -2), o.offset(6, 1, -2), o.offset(7, 1, -2), o.offset(8, 1, -2)); // (they stand in his row, z 0: the tunnel runs three beside it)
            java.util.function.Consumer<Boolean> hill = wide -> { c.getInventory().add(new ItemStack(Items.IRON_PICKAXE)); c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); WalkStages.fill(level, o.offset(3, 0, -6), o.offset(16, 5, 8), rock); WalkStages.fill(level, o.offset(6, 0, -2), o.offset(8, 1, wide ? -1 : -2), air); WalkStages.fill(level, o.offset(7, 0, 0), o.offset(7, 1, 0), air); };
            String dig = MindStages.call("a1", "tunnel", "\"way\":\"east\",\"length\":9,\"width\":1,\"height\":2,\"torches\":0,\"from\":\"" + MindStages.xyz(o.offset(3, 0, -3)) + "\""); java.util.function.ToLongFunction<Boolean> shut = b -> hollow.stream().filter(p -> level.getBlockState(p).isAir() != b).count();
            l.add(new WalkStages.Leg("a tunnel past the hollow somebody stands in, open to a person", o, o.offset(7, 0, 0), 700, null, () -> hill.accept(true), dig, () -> shut.applyAsLong(true) == 0 && WalkStages.heard("Still open: 6, like ", "test-mock-player stands behind it")));
            l.add(new WalkStages.Leg("rock between that hollow and them, closed to a person", o, o.offset(7, 0, 0), 700, null, () -> hill.accept(false), dig, () -> shut.applyAsLong(false) == 0));
            var ghost = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Onlooker"), net.minecraft.server.level.ClientInformation.createDefault()); // (the mock never is a spectator, whatever its game mode)
            l.add(new WalkStages.Leg("a block set where a spectator floats", o, o.offset(3, 0, 0), 100, null, () -> { c.getInventory().add(new ItemStack(Items.COBBLESTONE)); new com.claudemod.entity.body.FakeGameListener(level.getServer(), new com.claudemod.entity.body.FakeConnection(), ghost, net.minecraft.server.network.CommonListenerCookie.createInitial(ghost.getGameProfile(), false)); ghost.setPos(o.getX() + 3.5, o.getY(), o.getZ() + 0.5); level.addNewPlayer(ghost); ghost.setGameMode(net.minecraft.world.level.GameType.SPECTATOR); }, MindStages.call("a1", "place", "\"item\":\"cobblestone\",\"at\":\"" + MindStages.xyz(o.offset(3, 0, 0)) + "\""), () -> ghost.isSpectator() && level.getBlockState(o.offset(3, 0, 0)).is(Blocks.COBBLESTONE)));
            l.add(new WalkStages.Leg("on foot in a cell of stone: he hears that he asked for it", o, o.offset(8, 0, 0), 100, "Without it you may dig", () -> { ghost.discard(); WalkStages.fill(level, o.offset(-2, 0, -2), o.offset(2, 3, 2), rock); WalkStages.fill(level, o.offset(-1, 0, -1), o.offset(1, 2, 1), air); }, MindStages.call("a1", "go", "\"to\":\"" + MindStages.xyz(o.offset(8, 0, 0)) + "\",\"on_foot\":true"), null));
            l.add(new WalkStages.Leg("nobody there: closed, and where he stands he sees that he does", o, o, 700, null, () -> hill.accept(true), MindStages.call("a0", "look", "\"at\":\"" + MindStages.xyz(o) + "\"") + "," + dig, () -> shut.applyAsLong(false) == 0 && WalkStages.heard(MindStages.xyz(o) + ": nothing, open air; that's where you are")));
        }
        if (stage == 3611) { // (main, 12-28 03:17: the step off magma was charged to the netherrack beside it, and he crept over netherrack for half an hour)
            // (low, so he can't hop off it: in no. 1 the game burns him on the last tick of a step off magma, and he has netherrack under him by the time he looks)
            for (int n = 0; n < 4; n++) { int seed = n; Runnable field = () -> { var r = new java.util.Random(seed); for (BlockPos p : BlockPos.betweenClosed(o.offset(-3, -1, -12), o.offset(31, -1, 12))) level.setBlock(p, (p.getX() - o.getX() > 0 && p.getX() - o.getX() < 14 && r.nextInt(4) == 0 ? Blocks.MAGMA_BLOCK : Blocks.NETHERRACK).defaultBlockState(), 2 | 16); WalkStages.fill(level, o.offset(-3, 1, -12), o.offset(31, 1, 12), Blocks.CRIMSON_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP)); };
                l.add(new WalkStages.Leg("a low room, magma in its floor, no. " + n, o, o.offset(28, 0, n % 2 * 9), 110, null, field, null, () -> !c.isShiftKeyDown())); }
        }
        if (stage == 3609) { // (main, 12-28 05:04: an upgrade meant to be kept went to work in the chest, and he heard "put 1 in")
            if (special == null) NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> { if (!e.getPos().equals(special) || !(e.getEntity() instanceof ClaudeEntity g) || g.level().isClientSide) return; e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS); g.openMenu(new SimpleMenuProvider((id, inv, p) -> new Kept(id, inv), Component.literal("Chest"))); });
            BlockPos at = special = o.offset(3, 0, 0), plain = o.offset(3, 0, 3);
            for (boolean on : new boolean[] {true, false}) l.add(new WalkStages.Leg("put away, a hopper goes to work in the chest" + (on ? "" : ", its slot not on the list"), o, at, 120, null, () -> { listed = on; room = new SimpleContainer(27); own = new SimpleContainer(1); level.setBlock(at, Blocks.CHEST.defaultBlockState(), 3); pack.add(new ItemStack(Items.HOPPER, 1)); pack.add(new ItemStack(Items.BREAD, 4)); },
                MindStages.call("a1", "store", "\"what\":\"hopper, bread\",\"in\":\"" + MindStages.xyz(at) + "\""), () -> own.countItem(Items.HOPPER) == 1 && room.countItem(Items.BREAD) == 4 && WalkStages.heard("put 1 hopper in, but 1 of it into slot 63, a slot of its own", "marked empty_upgrade_slot", "put 4 bread in (") && WalkStages.words().split("a slot of its own", -1).length == 2));
            l.add(new WalkStages.Leg("put away, a hopper in a plain chest", o, plain, 120, null, () -> { level.setBlock(plain, Blocks.CHEST.defaultBlockState(), 3); pack.add(new ItemStack(Items.HOPPER, 1)); },
                MindStages.call("a1", "store", "\"what\":\"hopper\",\"in\":\"" + MindStages.xyz(plain) + "\""), () -> ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(plain)).countItem(Items.HOPPER) == 1 && WalkStages.heard("put 1 hopper in") && !WalkStages.words().contains("a slot of its own")));
        }
        if (stage == 3607) { // (main, 12-28 05:36: his patch was empty, the next 84 off, and he heard only that the job had led him 32 off)
            java.util.function.BiFunction<int[], Integer, Runnable> row = (xs, n) -> () -> { WalkStages.fill(level, o.offset(-3, -1, -3), o.offset(52, -1, 3), Blocks.STONE.defaultBlockState()); for (int x : xs) { level.setBlock(o.offset(x, 0, 0), Blocks.PUMPKIN.defaultBlockState(), 2); Body.saw(c, o.offset(x, 0, 0)); } pack.add(new ItemStack(Items.DIAMOND_AXE)); };
            java.util.function.IntFunction<String> call = n -> MindStages.call("a1", "collect", "\"what\":\"pumpkin\",\"count\":" + n); java.util.function.IntPredicate told = n -> MindStages.api.heard.getLast().split("No pumpkin left near here", -1).length == n + 1 /* (each request has all of before in it) */ && WalkStages.words().contains("No pumpkin left near here") == n > 0;
            l.add(new WalkStages.Leg("collect, two here and the third 45 off", o, o.offset(45, 0, 0), WalkStages.run(45) + 160, null, row.apply(new int[] {3, 5, 45}, 3), call.apply(3), () -> pack.countItem(Items.PUMPKIN) == 3 && told.test(1) && WalkStages.heard("blocks east, at " + MindStages.xyz(o.offset(45, 0, 0)))));
            l.add(new WalkStages.Leg("collect, none here and two 40 off and more", o, o.offset(45, 0, 0), WalkStages.run(45) + 160, null, row.apply(new int[] {40, 45}, 2), call.apply(2), () -> pack.countItem(Items.PUMPKIN) == 2 && told.test(1)));
            l.add(new WalkStages.Leg("collect, one every 15", o, o.offset(45, 0, 0), WalkStages.run(45) + 200, null, row.apply(new int[] {3, 18, 33, 45}, 4), call.apply(4), () -> pack.countItem(Items.PUMPKIN) == 4 && told.test(0)));
        }
        return l;
    }

    /** Stage 3613 (main, 12-28 16:36, "a bit laggy" by who played: scans of up to 97 ms, 80 a minute, in a hall of planks and glass). He stands in such a hall with a long record of villages elsewhere: a look about costs the server what it may. */
    @SuppressWarnings("unchecked") static boolean st3613(int[] stage, int[] t, ClaudeEntity c, net.minecraft.gametest.framework.GameTestHelper h, ServerLevel level, net.minecraft.server.level.ServerPlayer[] mock) {
        BlockPos o = MindStages.scene(t, 54870, c, h, level, mock), bell = o.offset(-28, 0, 0); var seen = (java.util.Collection<Object>) (java.util.Collection<?>) com.claudemod.entity.life.Perception.sightings(c);
        if (t[0] == 12) { seen.clear(); level.setBlock(bell.below(), Blocks.STONE.defaultBlockState(), 3); level.setBlock(bell, Blocks.BELL.defaultBlockState(), 3); WalkStages.fill(level, o.offset(-8, 0, -8), o.offset(8, 8, 8), Blocks.JUNGLE_PLANKS.defaultBlockState()); WalkStages.fill(level, o.offset(-7, 0, -7), o.offset(7, 7, 7), Blocks.AIR.defaultBlockState()); c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); }
        if (t[0] == 30) { var far = com.claudemod.entity.life.FarSight.testSaw(c, level, bell); ClaudeBodyTest.check(far != null, "the bell made no village on his record"); for (int i = seen.size(); i < 300; i++) seen.add(far); }
        if (t[0] != 40) return t[0] < 40;
        long[] ns = new long[21]; for (int i = 0; i < ns.length; i++) { long at = System.nanoTime(); com.claudemod.entity.life.FarSight.scan(c, level, false); ns[i] = System.nanoTime() - at; } java.util.Arrays.sort(ns); seen.clear();
        com.claudemod.ClaudeMod.LOGGER.info("[small] a look about in the hall: {} ms the middle one of 21, {} the longest", ns[10] / 1e6, ns[20] / 1e6);
        ClaudeBodyTest.check(ns[10] < 10_000_000, "a look about in a hall of planks, 300 villages on his record: " + ns[10] / 1e6 + " ms, at most 10"); ClaudeBodyTest.pass(stage, t, "a look about in a hall of planks: " + ns[10] / 1e6 + " ms"); return true;
    }

    /** Stage 3614 (main, 12-28 16:52, "a bit laggy" by who played: every ten seconds the server stood still for 0.8 s, his own record was on its way to the disk). A long life's record is saved: the server goes on at once, what's in the file is what he knew at that moment, the last save counts and the one before it lies beside. */
    static boolean st3614(int[] stage, int[] t, ClaudeEntity c, net.minecraft.server.level.ServerPlayer[] mock) {
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); return true; } if (t[0] < 10) return true;
        var P = mock[0]; var was = com.claudemod.context.PlayerProfile.mine(P); var r = new java.util.Random(1); var long1 = new net.minecraft.nbt.ListTag(); for (int i = 0; i < 9000; i++) { var e = new net.minecraft.nbt.CompoundTag(); e.putLong("p", r.nextLong()); e.putLong("t", r.nextLong()); e.putString("w", "scaffold, a way back over a drop, number " + i); long1.add(e); }
        var f = P.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("claude").resolve(com.claudemod.entity.ClaudeSpawner.profile().getId() + "-claude.dat"); long most = 0; String said;
        try {
            for (int n = 1; n <= 2; n++) { var m = new net.minecraft.nbt.CompoundTag(); m.put("temps", long1); m.putInt("n", n); com.claudemod.context.PlayerProfile.setMine(P, m); long at = System.nanoTime(); com.claudemod.context.PlayerProfile.setInventory(P, null); most = Math.max(most, System.nanoTime() - at); for (int i = 0; i < 2000; i++) m.putLong("animals" + i, i); }
            com.claudemod.context.PlayerProfile.written(); var now = net.minecraft.nbt.NbtIo.readCompressed(f, net.minecraft.nbt.NbtAccounter.unlimitedHeap()).getCompound("mine"); var old = net.minecraft.nbt.NbtIo.readCompressed(f.resolveSibling(f.getFileName() + ".old"), net.minecraft.nbt.NbtAccounter.unlimitedHeap()).getCompound("mine");
            said = "the file has no. " + now.getInt("n") + " with " + now.getList("temps", 10).size() + " in it and " + now.size() + " keys, the one before it no. " + old.getInt("n");
        } catch (java.io.IOException x) { said = x.toString(); }
        com.claudemod.context.PlayerProfile.setMine(P, was); com.claudemod.context.PlayerProfile.setInventory(P, null);
        com.claudemod.ClaudeMod.LOGGER.info("[small] his record saved: {} ms of the server's, {} KB; {}", most / 1e6, f.toFile().length() / 1024, said);
        ClaudeBodyTest.check(said.equals("the file has no. 2 with 9000 in it and 2 keys, the one before it no. 1"), said); ClaudeBodyTest.check(most < 10_000_000, "the server stood still " + most / 1e6 + " ms for his record, at most 10"); ClaudeBodyTest.pass(stage, t, said); return true;
    }
}
