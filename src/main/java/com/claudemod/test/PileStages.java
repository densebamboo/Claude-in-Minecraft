package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Stage 2530 (his pile and a full pack, rehearsal s1-2370 12-16): its own class, ClaudeBodyTest's constant pool is full. */
final class PileStages {
    private PileStages() {}
    static boolean run(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        switch (stage[0]) {
            case 2530: return st2530(stage, t, c, h, level, mock);
            default: return false;
        }
    }
    static void check(boolean ok, String what) { ClaudeBodyTest.check(ok, what); }
    static void pass(int[] stage, int[] t, String what) { ClaudeBodyTest.pass(stage, t, what); }

    private static int s2530Start; private static java.util.Set<java.util.UUID> s2530Pile; private static final java.util.Set<Item> s2530Kinds = new java.util.HashSet<>();
    /** Stage 2530 (rehearsal s1-2370 12-16 19:09:19-26, World 21's copy on 2370ff02: on his Nether pile at 110, 37, 73 with a full pack, each slot he made for a piece went that tick to the pile's coal, roots and fungus lying with it ("dropping the 1 wooden_axe to make room", then "got 11 coal"); then "left Shield at 110, 37, 73 behind: no way to it (he's at 110, 37, 73, ... 0.2 off)", the gold boots and the diamond helmet the same, standing on them; they despawned): his pack as it was at 19:09:20 (4 slots free), his diamond chestplate on, no helmet, leggings, boots or shield; the pile as the log has it, spread over 7 cells, him walking onto it from 102, 36, 70, in its death-drop order (pack, then armor, then offhand). A 4-wide gap before it, bridged on his way (his pickup's tries at 12 when he got there, live). The shield, the diamond helmet and the gold boots are his within 20 s, nothing he throws for them lands back in the pile's reach, and none is booked "no way to it". */
    static boolean st2530(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16400, 64, 9400), pile = o.offset(2, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.DeathLog.reset(c); s2530Pile = null; s2530Kinds.clear(); }
        if (t[0] > 1 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -16; x <= 8; x++) for (int z = -8; z <= 8; z++) { for (int y = -6; y <= -2; y++) nl.setBlock(o.offset(x, y, z), Blocks.NETHERRACK.defaultBlockState(), 2); nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(28), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (t[0] == 22) {
            var inv = c.getInventory(); inv.clearContent();
            Object[][] pack = {{Items.DIAMOND_PICKAXE, 1}, {Items.DIAMOND_SWORD, 1}, {Items.ANDESITE, 11}, {Items.ARROW, 1}, {Items.BOW, 1}, {Items.COBBLED_DEEPSLATE, 64}, {Items.COBBLED_DEEPSLATE, 61}, {Items.COBBLESTONE, 32}, {Items.COBBLESTONE, 29}, {Items.CRAFTING_TABLE, 1}, {Items.DIRT, 27}, {Items.FLINT, 2}, {Items.GRANITE, 13}, {Items.GRAVEL, 7}, {Items.IRON_CHESTPLATE, 1}, {Items.IRON_INGOT, 2}, {Items.IRON_PICKAXE, 1}, {Items.NETHER_WART_BLOCK, 2}, {Items.NETHERRACK, 8}, {Items.PUFFERFISH, 1}, {Items.RAW_IRON, 5}, {Items.ROTTEN_FLESH, 11}, {Items.SPRUCE_LOG, 18}, {Items.SPRUCE_PLANKS, 3}, {Items.STONE_AXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.TORCH, 14}, {Items.WATER_BUCKET, 1}, {Items.WOODEN_PICKAXE, 1}, {Items.WOODEN_SWORD, 1}}; // (the 19:09:20 pack: 4 slots free)
            for (int i = 0; i < pack.length && i < inv.items.size(); i++) inv.items.set(i, new ItemStack((Item) pack[i][0], (Integer) pack[i][1]));
            ItemStack worn = new ItemStack(Items.DIAMOND_CHESTPLATE); worn.setDamageValue(worn.getMaxDamage() / 3); c.setItemSlot(EquipmentSlot.CHEST, worn); // (the kit's ask at 19:08: a shield, the diamond leggings, boots and helmet; his chest piece on)
            Object[][] onIt = { // the pile as the log has it, each cell off the shield's (110, 37, 73), in its death drop's order (the pack, then the armor, then the offhand)
                {-5, 0, Items.SPRUCE_STAIRS, 64}, {-3, 0, Items.DIAMOND_SWORD, 1}, {-2, 0, Items.WOODEN_PICKAXE, 1}, {-2, 0, Items.TORCH, 17}, {-1, 0, Items.NETHERRACK, 1}, {-1, 0, Items.OBSIDIAN, 1}, {-1, 0, Items.WEEPING_VINES, 2}, {-2, -1, Items.WARPED_NYLIUM, 1}, {-4, 2, Items.CRIMSON_STEM, 38}, {-6, 2, Items.MAGMA_BLOCK, 2},
                {0, 0, Items.WOODEN_AXE, 1}, {0, 0, Items.STICK, 2}, {0, 0, Items.COAL, 11}, {0, 0, Items.QUARTZ, 19}, {0, 0, Items.CRIMSON_ROOTS, 8}, {0, 0, Items.CRIMSON_FUNGUS, 3}, {0, 0, Items.SHROOMLIGHT, 3}, {0, 0, Items.TWISTING_VINES, 2}, {0, 0, Items.WARPED_ROOTS, 1}, {0, 0, Items.WARPED_FUNGUS, 1}, {0, 0, Items.GOLD_INGOT, 1}, {0, 0, Items.FLINT, 4}, {0, 0, Items.FLINT_AND_STEEL, 1}, {0, 0, Items.BUCKET, 1}, {0, 0, Items.ARROW, 32}, {0, 0, Items.FISHING_ROD, 1}, {0, 0, Items.SPRUCE_STAIRS, 3}, {0, 0, Items.NETHERRACK, 20}, {0, 0, Items.NETHER_WART_BLOCK, 8},
                {-3, 0, Items.DIAMOND_CHESTPLATE, 1}, {-1, 0, Items.DIAMOND_LEGGINGS, 1}, {-5, 0, Items.DIAMOND_BOOTS, 1}, {0, 0, Items.GOLDEN_BOOTS, 1}, {0, 0, Items.DIAMOND_HELMET, 1},
                {0, 0, Items.SHIELD, 1}};
            s2530Pile = new java.util.HashSet<>(); java.util.Random r = new java.util.Random(2530);
            for (Object[] e : onIt) { BlockPos q = pile.offset((Integer) e[0], 0, (Integer) e[1]); s2530Kinds.add((Item) e[2]); var it = new ItemEntity(nl, q.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.5, q.getY(), q.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.5, new ItemStack((Item) e[2], (Integer) e[3]), 0, 0, 0); it.setNoPickUpDelay(); nl.addFreshEntity(it); s2530Pile.add(it.getUUID()); }
            for (int x = -11; x <= -8; x++) for (int z = -8; z <= 8; z++) for (int y = -4; y <= -1; y++) nl.setBlock(pile.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); // (the gap he bridged onto it, his pickup's tries counted up on the way: "effort 12" by 19:09:24)
            c.teleportTo(nl, pile.getX() - 12.5, pile.getY(), pile.getZ() - 2.5, -90f, 0f); c.tasks.clear(); c.tasks.add(new Task.Pickup(400)); s2530Start = t[0]; // (from 102, 36, 70, as he came onto it)
        }
        if (s2530Pile == null || t[0] <= 22) return true;
        int shields = c.inventory.count(x -> x.is(Items.SHIELD)) + (c.getOffhandItem().is(Items.SHIELD) ? 1 : 0), helmets = c.inventory.count(x -> x.is(Items.DIAMOND_HELMET)) + (c.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET) ? 1 : 0), gold = c.inventory.count(x -> x.is(Items.GOLDEN_BOOTS)) + (c.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS) ? 1 : 0);
        boolean all = shields >= 1 && helmets >= 1 && gold >= 1;
        if (!all && t[0] - s2530Start < 20 * 20) return true;
        java.util.List<String> back = new java.util.ArrayList<>(); var pc = net.minecraft.world.phys.Vec3.atBottomCenterOf(pile);
        for (var e : nl.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(pile).inflate(3))) if (!s2530Kinds.contains(e.getItem().getItem()) && Math.hypot(e.getX() - pc.x, e.getZ() - pc.z) < 1.3) back.add(e.getItem().getCount() + " " + e.getItem().getItem() + String.format(" at %.1f, %.1f (him %.1f, %.1f)", e.getX(), e.getZ(), c.getX(), c.getZ())); // (by kind, not by entity: a throw of his merges with the pile's own)
        java.util.List<String> noWay = new java.util.ArrayList<>(); for (var l : com.claudemod.entity.life.OwnEvents.leftNow(c, "")) if (l.what.equals("shield") || l.what.equals("diamond_helmet") || l.what.equals("golden_boots")) noWay.add(l.what);
        String got = "shield " + shields + ", diamond helmet " + helmets + (c.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET) ? " (on)" : "") + ", gold boots " + gold + " in " + (t[0] - s2530Start) + " ticks";
        for (var e : nl.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(20))) e.discard();
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.currentTask = null;
        check(all, "on his pile with a full pack, the pieces his: " + got);
        check(back.isEmpty(), "what he threw for them lies in the shield's cell's reach: " + back);
        check(noWay.isEmpty(), "booked left behind: " + noWay);
        pass(stage, t, got);
        return true;
    }
}
