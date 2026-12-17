package com.claudemod.test;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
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
            case 748: return st748(stage, t, c, h, level, mock);
            case 2530: return st2530(stage, t, c, h, level, mock);
            case 2543: return st2543(stage, t, c, h, level, mock);
            case 2544: return st2544(stage, t, c, h, level, mock);
            case 2545: return st2545(stage, t, c, h, level, mock);
            case 2546: return st2546(stage, t, c, h, level, mock);
            case 2550: return st2550(stage, t, c, h, level, mock);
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
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.DeathLog.reset(c); s2530Pile = null; s2530Kinds.clear(); s2530Start = -1; }
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, pile, pile.offset(-12, 0, 0)}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q); // (every chunk of the scene from the start: in a batch a pile spawned into one not yet ticking was never there, 2530 after 2544)
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -16; x <= 8; x++) for (int z = -8; z <= 8; z++) { for (int y = -6; y <= -2; y++) nl.setBlock(o.offset(x, y, z), Blocks.NETHERRACK.defaultBlockState(), 2); nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(28), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (s2530Start < 0 && t[0] >= 22 && c.level() == nl && (nl.isPositionEntityTicking(o) && nl.isPositionEntityTicking(pile) && nl.isPositionEntityTicking(pile.offset(-12, 0, 0)) || t[0] >= 240)) {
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
        if (s2530Pile == null || t[0] <= s2530Start) return true;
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

    private static int s2543Start = -1;
    /** Stage 2543 (rehearsal s1-429a 12-16 20:55:37, World 21's copy on 091b9554: on his Nether pile with 0 meals on him, the room made for it threw out "10 rotten_flesh" and "1 pufferfish", his only food). His pack as it was then, full, nothing else to eat; the shield's cell of the pile. The pieces his, and the rotten flesh and the pufferfish still on him. */
    static boolean st2543(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16500, 64, 9500), pile = o.offset(2, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.DeathLog.reset(c); s2543Start = -1; }
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, pile}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q); // (the scene's chunks from the start: in a batch a pile spawned before its chunk ticked was never there)
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.setHealth(20); c.getFoodData().setFoodLevel(20);
        }
        if (s2543Start < 0 && t[0] >= 22 && c.level() == nl && (nl.isPositionEntityTicking(pile) || t[0] >= 240)) {
            var inv = c.getInventory(); inv.clearContent();
            Object[][] pack = {{Items.DIAMOND_PICKAXE, 1}, {Items.DIAMOND_SWORD, 1}, {Items.BONE_MEAL, 1}, {Items.BOW, 1}, {Items.COAL, 2}, {Items.COBBLED_DEEPSLATE, 63}, {Items.COBBLESTONE, 50}, {Items.CRAFTING_TABLE, 1}, {Items.FLINT, 2}, {Items.GRAVEL, 16}, {Items.IRON_CHESTPLATE, 1}, {Items.IRON_INGOT, 3}, {Items.IRON_PICKAXE, 1}, {Items.NETHER_WART_BLOCK, 2}, {Items.NETHERRACK, 8}, {Items.PUFFERFISH, 1}, {Items.RAW_GOLD, 1}, {Items.ROTTEN_FLESH, 10}, {Items.SPRUCE_LOG, 17}, {Items.SPRUCE_SAPLING, 1}, {Items.STICK, 2}, {Items.STONE_AXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.STONE_PICKAXE, 1}, {Items.STRING, 2}, {Items.TORCH, 14}, {Items.WATER_BUCKET, 1}, {Items.WOODEN_PICKAXE, 1},
                    {Items.SPRUCE_STAIRS, 64}, {Items.DIAMOND_CHESTPLATE, 1}, {Items.WOODEN_PICKAXE, 1}, {Items.OBSIDIAN, 1}, {Items.TORCH, 17}, {Items.WARPED_NYLIUM, 1}, {Items.DIAMOND_SWORD, 1}}; // (the 20:55:31 pack, then what he took off the pile by 20:55:37: full; no meal)
            for (int i = 0; i < pack.length && i < inv.items.size(); i++) inv.items.set(i, new ItemStack((Item) pack[i][0], (Integer) pack[i][1]));
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            Object[][] onIt = {{Items.WOODEN_AXE, 1}, {Items.STICK, 2}, {Items.COAL, 11}, {Items.QUARTZ, 19}, {Items.CRIMSON_ROOTS, 8}, {Items.CRIMSON_FUNGUS, 3}, {Items.SHROOMLIGHT, 3}, {Items.TWISTING_VINES, 2}, {Items.WARPED_ROOTS, 1}, {Items.WARPED_FUNGUS, 1}, {Items.GOLD_INGOT, 1}, {Items.FLINT, 4}, {Items.FLINT_AND_STEEL, 1}, {Items.BUCKET, 1}, {Items.ARROW, 32}, {Items.FISHING_ROD, 1}, {Items.SPRUCE_STAIRS, 3}, {Items.NETHERRACK, 20}, {Items.NETHER_WART_BLOCK, 8},
                    {Items.GOLDEN_BOOTS, 1}, {Items.DIAMOND_HELMET, 1}, {Items.SHIELD, 1}};
            java.util.Random r = new java.util.Random(2543);
            for (Object[] e : onIt) { var it = new ItemEntity(nl, pile.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.5, pile.getY(), pile.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.5, new ItemStack((Item) e[0], (Integer) e[1]), 0, 0, 0); it.setNoPickUpDelay(); nl.addFreshEntity(it); }
            c.tasks.clear(); c.tasks.add(new Task.Pickup(400)); s2543Start = t[0];
        }
        if (s2543Start < 0 || t[0] <= s2543Start) return true;
        int flesh = c.inventory.count(x -> x.is(Items.ROTTEN_FLESH)), puffer = c.inventory.count(x -> x.is(Items.PUFFERFISH));
        boolean all = c.inventory.count(x -> x.is(Items.SHIELD)) + (c.getOffhandItem().is(Items.SHIELD) ? 1 : 0) >= 1 && c.inventory.count(x -> x.is(Items.DIAMOND_HELMET)) + (c.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET) ? 1 : 0) >= 1;
        if ((flesh == 10 && puffer == 1) && !all && t[0] - s2543Start < 20 * 15) return true;
        int secs = (t[0] - s2543Start) / 20;
        for (var e : nl.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(20))) e.discard();
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.currentTask = null;
        check(flesh == 10 && puffer == 1, "0 meals on him, his only food thrown for room on the pile: rotten flesh " + flesh + " of 10, pufferfish " + puffer + " of 1 (" + secs + " s)");
        check(all, "the shield and the diamond helmet not his in " + secs + " s");
        pass(stage, t, "the pieces his in " + secs + " s, his rotten flesh and pufferfish kept");
        return true;
    }

    /** Stage 2544 (rehearsal s1-429a 12-16, World 21's copy on 091b9554: in the Nether he kept the golden chestplate on over his diamond one, armor 17, with golden boots in his pack). One gold piece for the piglins, in the slot where gold gives up the least: the diamond chestplate on, the golden boots on, armor 18; again the same. */
    static boolean st2544(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16300, 64, 9300);
        if (t[0] == 1) ClaudeBodyTest.scenarioReset(c);
        if (t[0] > 1 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 3; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
        }
        if (t[0] != 22) return true;
        c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE)); c.getInventory().add(new ItemStack(Items.DIAMOND_CHESTPLATE)); c.getInventory().add(new ItemStack(Items.GOLDEN_BOOTS)); c.getInventory().add(new ItemStack(Items.NETHERRACK, 64));
        java.util.function.IntSupplier def = () -> { int d = 0; for (var sl : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) if (c.getItemBySlot(sl).getItem() instanceof net.minecraft.world.item.ArmorItem a) d += a.getDefense(); return d; }; int before = def.getAsInt(); // (the pieces' own points: his armor value follows a tick late)
        com.claudemod.director.ClaudeLife.equipArmor(c);
        String once = c.getItemBySlot(EquipmentSlot.HEAD).getItem() + "/" + c.getItemBySlot(EquipmentSlot.CHEST).getItem() + "/" + c.getItemBySlot(EquipmentSlot.LEGS).getItem() + "/" + c.getItemBySlot(EquipmentSlot.FEET).getItem(); int armor = def.getAsInt();
        com.claudemod.director.ClaudeLife.equipArmor(c);
        String twice = c.getItemBySlot(EquipmentSlot.HEAD).getItem() + "/" + c.getItemBySlot(EquipmentSlot.CHEST).getItem() + "/" + c.getItemBySlot(EquipmentSlot.LEGS).getItem() + "/" + c.getItemBySlot(EquipmentSlot.FEET).getItem();
        c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
        check(c.level() == nl, "setup: not in the Nether");
        check(once.equals("minecraft:diamond_helmet/minecraft:diamond_chestplate/minecraft:diamond_leggings/minecraft:golden_boots"), "in the Nether, golden chestplate on (armor " + before + "), diamond chestplate and golden boots in his pack: now " + once + " (armor " + armor + "), want the gold in the boots");
        check(once.equals(twice), "his armor changed again on a second look: " + once + " -> " + twice);
        pass(stage, t, once + ", armor " + before + " -> " + armor);
        return true;
    }

    private static net.minecraft.world.entity.monster.hoglin.Hoglin s2545H;
    /** Stage 2545 (rehearsal s1-429a 12-16 20:55:58, World 21's copy on 091b9554: on the way to his second pile, its clock running, "cover.dig_in (nothing to eat, 2 hostile(s), health 19, armor 17): cover ~63 s ...; fight ~218 s (Hoglin: fight ~218 s (kill in 6, ~5 HP of hits ...)): cover", while his kit's own pick the same second was "hunt hoglins -> 1 cooked_porkchop"; 3 min by one hoglin, the pile got at 295 s of 300). One hoglin 6 off in his sight, him at armor 17, a diamond sword in hand and a shield, health 19, food 15, nothing to eat: the fight, not the cover. Red on 091b9554 and out of the gate: crediting the kill's meat to the fight alone (or to both sides) put the ground fight under the cover's 60 s wait in 826 too, where at 6 HP and no armor the cover is his 2-up tower to fight from; the cover against a camper that can't reach 2 up is to be priced as that fight from above, not a wait. */
    static boolean st2545(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16100, 64, 9100);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); s2545H = null; }
        if (t[0] > 1 && t[0] % 10 == 0) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.CRIMSON_NYLIUM.defaultBlockState(), 2); for (int y = 0; y <= 4; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(24), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY);
            c.teleportTo(nl, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, -90f, 0f); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
        }
        if (t[0] == 20) {
            var inv = c.getInventory(); inv.items.set(0, new ItemStack(Items.DIAMOND_SWORD)); inv.selected = 0; inv.add(new ItemStack(Items.DIAMOND_PICKAXE)); inv.add(new ItemStack(Items.NETHERRACK, 64)); inv.add(new ItemStack(Items.COBBLESTONE, 40)); inv.add(new ItemStack(Items.SPRUCE_LOG, 17));
            c.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET)); c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS)); c.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (armor 17, as live)
            c.setHealth(19); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0);
            s2545H = EntityType.HOGLIN.create(nl); s2545H.moveTo(o.getX() + 6.5, o.getY(), o.getZ() + 0.5, 90, 0); s2545H.setNoAi(true); s2545H.setPersistenceRequired(); s2545H.setImmuneToZombification(true); nl.addFreshEntity(s2545H); s2545H.setTarget(c); com.claudemod.entity.life.Perception.noteSeenTest(c, s2545H);
        }
        if (t[0] != 24) return true;
        c.setHealth(19); c.getFoodData().setFoodLevel(15); c.getFoodData().setSaturation(0); com.claudemod.entity.life.Perception.noteSeenTest(c, s2545H);
        String r = c.work.coverPaysForTest("nothing to eat", 1); int armor = c.getArmorValue(); boolean sees = c.hasLineOfSight(s2545H);
        s2545H.discard(); c.tasks.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.setHealth(20); c.getFoodData().setFoodLevel(20);
        check(armor == 17 && sees, "setup: armor " + armor + " (want 17), the hoglin in his sight " + sees);
        check(r.startsWith("no cover"), "one hoglin 6 off, armor 17, a diamond sword and a shield, nothing to eat: " + r);
        pass(stage, t, r);
        return true;
    }

    private static net.minecraft.world.entity.monster.MagmaCube s2546M; private static int s2546At = -1;
    /** Stage 2546 (counted run 1 on 091b9554 12-16 21:36:15-21:37:07: out of portal #8 with his diamond set on his pile 21 off, 62 s on its clock, a large magma cube between: "fight.flee (Magma Cube 7, health 20, armor 5): fight ~1534 s (15 swings, ~15 HP of hits) ...; run ~200 s: run", two skytowers, the whole pile despawned with him 12-17 off). The pile marked his as it lands, its clock at 62 s, him 21 off, the cube between, armor 5, a sword and a shield, recover_drops his step: the run's price carries the pile it costs, and the fight wins. */
    static boolean st2546(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        var nl = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos o = new BlockPos(16700, 64, 9700), pile = o.offset(30, 0, 0);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); com.claudemod.entity.life.DeathLog.reset(c); s2546M = null; s2546At = -1; }
        if (t[0] == 1 || t[0] % 10 == 0) for (BlockPos q : new BlockPos[] {o, pile}) nl.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(q), 3, q);
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 16) {
            for (int x = -5; x <= 40; x++) for (int z = -6; z <= 6; z++) { nl.setBlock(o.offset(x, -1, z), Blocks.NETHERRACK.defaultBlockState(), 2); for (int y = 0; y <= 5; y++) nl.setBlock(o.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2); }
            for (var e : nl.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(o).inflate(50), e -> !(e instanceof ServerPlayer))) e.discard();
            c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null;
            c.teleportTo(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, 0f, 0f); // (where he died: what lands here is his, once he's in the Nether)
        }
        if (s2546At < 0 && t[0] >= 18 && c.level() == nl && (nl.isPositionEntityTicking(pile) || t[0] >= 240)) { s2546At = t[0]; // (his pile drops once its cell ticks, as 1875's: a pile in a chunk not yet ticking read no clock in a batch)
            java.util.List<ItemEntity> fell = new java.util.ArrayList<>();
            for (var it : new ItemStack[] {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.SHIELD), new ItemStack(Items.NETHERRACK, 67)}) { var e = new ItemEntity(nl, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, it, 0, 0, 0); e.setPickUpDelay(40); nl.addFreshEntity(e); fell.add(e); }
            com.claudemod.director.ClaudeLife.markOwnDrops(c);
            for (var e : fell) e.lifespan = e.getAge() + 20 * 62; // (62 s on it, as he came out of #8)
            c.teleportTo(nl, o.getX() + 9.5, o.getY(), o.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c);
            c.getInventory().items.set(0, new ItemStack(Items.IRON_SWORD)); c.getInventory().selected = 0; c.getInventory().add(new ItemStack(Items.COBBLESTONE, 32)); c.getInventory().add(new ItemStack(Items.DIAMOND_PICKAXE));
            c.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE)); c.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD)); // (armor 5, as live)
            c.setHealth(20); c.getFoodData().setFoodLevel(19);
            c.skillQueue.add(new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1));
            s2546M = EntityType.MAGMA_CUBE.create(nl); s2546M.setSize(4, true); s2546M.moveTo(o.getX() + 16.5, o.getY(), o.getZ() + 0.5, 90, 0); s2546M.setNoAi(true); s2546M.setPersistenceRequired(); nl.addFreshEntity(s2546M); com.claudemod.entity.life.Perception.noteSeenTest(c, s2546M);
        }
        if (s2546At < 0 || t[0] != s2546At + 6) return true;
        c.nextPlanTick = c.tickCount + 20 * 600; com.claudemod.entity.life.Perception.noteSeenTest(c, s2546M);
        var p = com.claudemod.entity.life.Clocks.pile(c, nl); String clock = p == null ? "none" : p.stacks() + " stacks, " + p.left() / 20 + " s left, ticking " + p.ticking();
        String r = c.work.fleeOddsForTest(s2546M);
        s2546M.discard(); for (var e : nl.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(50))) e.discard();
        c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.getInventory().clearContent(); for (var sl : EquipmentSlot.values()) c.setItemSlot(sl, ItemStack.EMPTY); com.claudemod.entity.life.DeathLog.reset(c);
        check(p != null && p.stacks() > 0 && p.ticking(), "setup: his pile's clock " + clock);
        check(r.startsWith("fight"), "his diamond set 21 off with ~62 s on it, a large magma cube between, armor 5: " + r + " (pile " + clock + ")");
        pass(stage, t, r + " (pile " + clock + ")");
        return true;
    }

    private static int s2550Stone;
    /** Stage 2550 (rehearsal s1-2b63 on 2b637f69 12-17 00:40-00:41, mining: "pack 1 slot free of the 2 he keeps for a craft: threw out 5 stacks of junk: 51 cobblestone 22 cobbled_deepslate 2 gravel 2 granite 29 diorite", then 6 more with 64 + 3 cobblestone and 26 cobbled deepslate: 115 cobblestone and 48 cobbled deepslate gone for one slot, the blocks of every bridge and cover ahead). His pack one slot short, three stone stacks past the two he keeps, granite and diorite in it: the junk goes, his stone stays. */
    static boolean st2550(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos o = new BlockPos(52800, 80, 44800);
        if (t[0] == 1 || t[0] % 10 == 0) level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(o), 3, o);
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.blueprint = null; mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, o.getX() + 0.5, o.getY() + 40, o.getZ() + 0.5, 0f, 0f); }
        c.nextPlanTick = c.tickCount + 20 * 600;
        if (t[0] == 20) {
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, -2, -8), o.offset(8, -1, 8))) level.setBlock(q, Blocks.STONE.defaultBlockState(), 2 | 16);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-8, 0, -8), o.offset(8, 6, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(24))) e.discard();
            c.teleportTo(level, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true; c.setHealth(20); c.getFoodData().setFoodLevel(20);
            var inv = c.getInventory(); inv.clearContent();
            for (ItemStack it : new ItemStack[] {new ItemStack(Items.DIAMOND_PICKAXE), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BREAD, 8), new ItemStack(Items.TORCH, 32),
                    new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.COBBLESTONE, 51), new ItemStack(Items.COBBLED_DEEPSLATE, 64), new ItemStack(Items.COBBLED_DEEPSLATE, 22),
                    new ItemStack(Items.GRAVEL, 2), new ItemStack(Items.GRANITE, 2), new ItemStack(Items.DIORITE, 29)}) inv.add(it);
            while (freeSlots(c) > 1) inv.add(new ItemStack(Items.COAL, 64)); // (the rest of his pack: kept, not junk)
            s2550Stone = inv.countItem(Items.COBBLESTONE) + inv.countItem(Items.COBBLED_DEEPSLATE);
        }
        if (t[0] == 22) com.claudemod.director.ClaudeLife.makeRoom(c);
        if (t[0] < 40) return true;
        var inv = c.getInventory(); int stone = inv.countItem(Items.COBBLESTONE) + inv.countItem(Items.COBBLED_DEEPSLATE), free = freeSlots(c), junkLeft = inv.countItem(Items.GRANITE) + inv.countItem(Items.DIORITE);
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(o).inflate(24))) e.discard();
        c.getInventory().clearContent(); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        check(free >= 2, "his pack one slot short of the 2 he keeps for a craft: " + free + " free after his toss");
        check(junkLeft == 0, "granite and diorite still on him: " + junkLeft);
        check(stone == s2550Stone, "stone thrown with the junk for one slot: " + (s2550Stone - stone) + " of his " + s2550Stone + " cobblestone and cobbled deepslate gone, the granite and diorite enough for it");
        pass(stage, t, "the junk thrown for the slot, his " + stone + " stone kept, " + free + " free");
        return true;
    }
    private static int freeSlots(ClaudeEntity c) { int n = 0; for (var st : c.getInventory().items) if (st.isEmpty()) n++; return n; }
    private static int s748Hit = -1, s748Phase; private static net.minecraft.world.entity.monster.Zombie s748Z;
    /** Stage 748: hit on the run back to his pile out of his armor (World 17 20:51: "fighting back: Piglin" ungeared, the pile 80 off, dead; the user: "avoiding combat altogether until you get suited with your pickups"): away, no fight; in armor, the fight as ever. Out of the test arena under open sky, the pile 80 off on the ground as World 17's: in the arena he read as under the ground, his trip to the pile priced as the way out of the ground (WaysOut, ~235 s each way for 80 blocks; 300 off and 128 up in the air before that, ~5812 s), the pile passed over in every run against ~240 s of iron, and the run-or-fight check passed only by when it looked (D2D 12-17). */
    static boolean st748(int[] stage, int[] t, ClaudeEntity c, GameTestHelper h, ServerLevel level, ServerPlayer[] mock) {
        BlockPos me = new BlockPos(53400, 80, 45400), pile = me.offset(80, 0, 0);
        if (t[0] == 1 || t[0] % 10 == 0) { level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(me), 2, me); level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(pile), 2, pile); }
        if (t[0] == 1) { ClaudeBodyTest.scenarioReset(c); c.nextPlanTick = c.tickCount + 20 * 600; com.claudemod.entity.life.DeathLog.reset(c); s748Phase = 0; s748Hit = -1; if (s748Z != null) s748Z.discard(); s748Z = null; mock[0].setGameMode(net.minecraft.world.level.GameType.SPECTATOR); mock[0].teleportTo(level, me.getX() + 0.5, me.getY() + 40, me.getZ() + 0.5, 0f, 0f); }
        if (t[0] == 10 || t[0] == 200) {
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-16, -1, -8), me.offset(96, -1, 8))) level.setBlock(q, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            for (BlockPos q : BlockPos.betweenClosed(me.offset(-16, 0, -8), me.offset(96, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(me).inflate(120))) m.discard();
            if (t[0] == 10) { var fell = new java.util.ArrayList<ItemEntity>(); fell.add(new ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(Items.IRON_CHESTPLATE))); fell.add(new ItemEntity(level, pile.getX() + 0.5, pile.getY(), pile.getZ() + 0.5, new ItemStack(Items.IRON_SWORD))); com.claudemod.entity.life.DeathLog.died(c, level, pile, fell); for (var it : fell) { it.setPickUpDelay(40); level.addFreshEntity(it); } } /* (the pile on the ground, as his death leaves it: recorded only, its loaded spot read "gone (nothing left there)" 5 s in) */
            c.getInventory().clearContent(); c.getInventory().add(new ItemStack(Items.STONE_SWORD)); c.getInventory().add(new ItemStack(Items.STONE_PICKAXE)); c.getInventory().add(new ItemStack(Items.BREAD, 8));
            c.setItemSlot(EquipmentSlot.CHEST, t[0] == 200 ? new ItemStack(Items.IRON_CHESTPLATE) : ItemStack.EMPTY);
            c.teleportTo(level, me.getX() + 0.5, me.getY(), me.getZ() + 0.5, -90f, 0f); com.claudemod.entity.life.Watchdog.teleported(c); c.fallDistance = 0; c.setHealth(20); c.getFoodData().setFoodLevel(20); c.tasks.clear(); c.skillQueue.clear(); c.currentTask = null; c.dropCurrent = true;
            c.lastStep = new com.claudemod.entity.life.Skills.Step("recover_drops", "", 1); level.setDayTime(6000); // (on his way back to the pile 80 off)
            s748Z = EntityType.ZOMBIE.create(level); s748Z.moveTo(me.getX() + 2.5, me.getY(), me.getZ() + 0.5, 90, 0); s748Z.setPersistenceRequired(); level.addFreshEntity(s748Z); s748Z.setTarget(c); s748Hit = -1; s748Phase = t[0] == 10 ? 1 : 2;
        }
        if (t[0] > 10 && s748Phase > 0) {
            level.setDayTime(6000); if (s748Z.isAlive() && s748Z.getTarget() != c) s748Z.setTarget(c);
            if (s748Hit < 0 && c.getHealth() < 20) s748Hit = t[0];
            if (s748Phase == 2 && s748Hit < 0 && !s748Z.isAlive()) s748Hit = t[0] - 10; // (in his chestplate he met it and it died before it hit him: the fight as ever)
            if (s748Hit > 0 && t[0] == s748Hit + 10) {
                boolean fled = c.currentTask instanceof Task.Flee, fought = c.currentTask instanceof Task.Attack;
                if (s748Phase == 1) { check(fled && !fought, "hit on the run back to his pile out of his armor: " + (fought ? "fighting back" : "doing " + c.currentTask) + ", not away from it (" + com.claudemod.entity.life.MindLog.lastAbout("[Claude deaths] next") + ")"); s748Z.discard(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; s748Phase = 0; }
                else { check(fought || !s748Z.isAlive(), "hit in his iron chestplate on the run back: not the fight as ever (doing " + c.currentTask + ")"); /* (killed inside the 10 ticks is the fight too) */ s748Z.discard(); c.tasks.clear(); c.currentTask = null; c.dropCurrent = true; c.lastStep = null; com.claudemod.entity.life.DeathLog.reset(c); c.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                    for (BlockPos q : BlockPos.betweenClosed(me.offset(-16, -1, -8), me.offset(96, 4, 8))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2); mock[0].setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                    pass(stage, t, "hit on the run back to his pile: out of his armor, away from it; in his chestplate, the fight"); }
            }
            check(t[0] < 600, "the zombie never hit him (phase " + s748Phase + ")");
        }
        return true;
    }
}
