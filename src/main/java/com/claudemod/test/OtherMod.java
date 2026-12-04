package com.claudemod.test;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A stand-in for another mod, registered in test runs only (ClaudeMod, -Dclaude.startStage set: never in the live game): an ore,
 * the gem it drops and a thing crafted from the gem, under their own namespace, with the data a real mod ships (a loot table, the
 * pickaxe tags, a recipe: data/othermod and data/minecraft/tags, each guarded so the live game skips them). Nothing in the bot
 * names any of it, so what stage 1830 shows of it holds for any mod's things.
 */
public final class OtherMod {
    private OtherMod() {}
    public static final String ID = "othermod";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredBlock<Block> RUBY_ORE = BLOCKS.registerSimpleBlock("ruby_ore", BlockBehaviour.Properties.of().strength(3f, 3f).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> RUBY_ORE_ITEM = ITEMS.registerSimpleBlockItem("ruby_ore", RUBY_ORE);
    public static final DeferredItem<Item> RUBY = ITEMS.registerSimpleItem("ruby");
    public static final DeferredItem<Item> RUBY_GEAR = ITEMS.registerSimpleItem("ruby_gear");
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }
}
