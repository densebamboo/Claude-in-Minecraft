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
