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
    // (stages 2062, 1749) a dust, a plate, a hammer that stays in the grid as a mod's tools do, a machine block and a recipe of the mod's own kind for it, with the text a mod ships (assets/othermod/lang)
    public static final DeferredItem<Item> RUBY_DUST = ITEMS.registerSimpleItem("ruby_dust");
    public static final DeferredItem<Item> RUBY_PLATE = ITEMS.registerSimpleItem("ruby_plate");
    public static final DeferredItem<Item> RUBY_HAMMER = ITEMS.register("ruby_hammer", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override public boolean hasCraftingRemainingItem(net.minecraft.world.item.ItemStack s) { return true; }
        @Override public net.minecraft.world.item.ItemStack getCraftingRemainingItem(net.minecraft.world.item.ItemStack s) { return s.copy(); } });
    public static final DeferredBlock<Block> GRINDER = BLOCKS.registerSimpleBlock("grinder", BlockBehaviour.Properties.of().strength(2f));
    public static final DeferredItem<BlockItem> GRINDER_ITEM = ITEMS.registerSimpleBlockItem("grinder", GRINDER);

    /** A machine's recipe as mods write them: no grid, so the game's getIngredients() says nothing of it; what it takes and wants stands only in its own data. */
    public record Grinding(net.minecraft.world.item.crafting.Ingredient ingredient, int count, String heat, net.minecraft.world.item.ItemStack result) implements net.minecraft.world.item.crafting.Recipe<net.minecraft.world.item.crafting.SingleRecipeInput> {
        @Override public boolean matches(net.minecraft.world.item.crafting.SingleRecipeInput in, net.minecraft.world.level.Level level) { return ingredient.test(in.item()) && in.item().getCount() >= count; }
        @Override public net.minecraft.world.item.ItemStack assemble(net.minecraft.world.item.crafting.SingleRecipeInput in, net.minecraft.core.HolderLookup.Provider r) { return result.copy(); }
        @Override public boolean canCraftInDimensions(int w, int h) { return true; }
        @Override public net.minecraft.world.item.ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider r) { return result; }
        @Override public net.minecraft.world.item.ItemStack getToastSymbol() { return new net.minecraft.world.item.ItemStack(GRINDER_ITEM.get()); }
        @Override public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() { return GRINDING_SERIALIZER.get(); }
        @Override public net.minecraft.world.item.crafting.RecipeType<?> getType() { return GRINDING.get(); }
    }
    static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> TYPES = DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_TYPE, ID);
    static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, ID);
    public static final java.util.function.Supplier<net.minecraft.world.item.crafting.RecipeType<Grinding>> GRINDING = TYPES.register("grinding", () -> net.minecraft.world.item.crafting.RecipeType.simple(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "grinding")));
    public static final java.util.function.Supplier<net.minecraft.world.item.crafting.RecipeSerializer<Grinding>> GRINDING_SERIALIZER = SERIALIZERS.register("grinding", () -> new net.minecraft.world.item.crafting.RecipeSerializer<>() {
        final com.mojang.serialization.MapCodec<Grinding> codec = com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i -> i.group(
            net.minecraft.world.item.crafting.Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Grinding::ingredient), com.mojang.serialization.Codec.INT.fieldOf("count").forGetter(Grinding::count),
            com.mojang.serialization.Codec.STRING.fieldOf("heat").forGetter(Grinding::heat), net.minecraft.world.item.ItemStack.STRICT_CODEC.fieldOf("result").forGetter(Grinding::result)).apply(i, Grinding::new));
        final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Grinding> stream = net.minecraft.network.codec.StreamCodec.composite(
            net.minecraft.world.item.crafting.Ingredient.CONTENTS_STREAM_CODEC, Grinding::ingredient, net.minecraft.network.codec.ByteBufCodecs.VAR_INT, Grinding::count,
            net.minecraft.network.codec.ByteBufCodecs.STRING_UTF8, Grinding::heat, net.minecraft.world.item.ItemStack.STREAM_CODEC, Grinding::result, Grinding::new);
        @Override public com.mojang.serialization.MapCodec<Grinding> codec() { return codec; }
        @Override public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Grinding> streamCodec() { return stream; }
    });
    static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> MOBS = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ID);
    /** A mob of the mod's own that drops the plate (data/othermod/loot_table/entities): none ever stands in a stage, so its drop is a search where the ore in sight is a walk. */
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<net.minecraft.world.entity.monster.Zombie>> RUBY_CRAWLER = MOBS.register("ruby_crawler", () -> net.minecraft.world.entity.EntityType.Builder.<net.minecraft.world.entity.monster.Zombie>of(net.minecraft.world.entity.monster.Zombie::new, net.minecraft.world.entity.MobCategory.MONSTER).build("ruby_crawler"));
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); TYPES.register(bus); SERIALIZERS.register(bus); MOBS.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> e.put(RUBY_CRAWLER.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build()));
        // The grinder keeps a "setting slot" on its top and the upper part of each side, as some mods' blocks do on a face: an empty hand's click there is taken before the block gets it and nothing comes of it; lower down the grinder hands out a dust (stage 2060).
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (e.getLevel().isClientSide || !e.getItemStack().isEmpty() || !e.getLevel().getBlockState(e.getPos()).is(GRINDER.get())) return;
            if (e.getHitVec().getLocation().y - e.getPos().getY() < 0.4) e.getEntity().getInventory().add(new net.minecraft.world.item.ItemStack(RUBY_DUST.get()));
            e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }); }
}
