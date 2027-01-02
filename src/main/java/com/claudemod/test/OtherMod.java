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
    /** Called as one of the game's own things is, as many mods' chests are. */
    public static final DeferredItem<Item> COMPOSTER = ITEMS.registerSimpleItem("composter");
    /** Two mods' ruby rods, both with that on their label: nothing here makes the first any more, and the second goes by another id (stage 2919). */ public static final DeferredItem<Item> OLD_ROD = ITEMS.registerSimpleItem("ruby_rod"), ROD = ITEMS.registerSimpleItem("rod_ruby");
    public static final DeferredItem<Item> RUBY_GEAR = ITEMS.registerSimpleItem("ruby_gear");
    // (stages 2062, 1749) a dust, a plate, a hammer that stays in the grid as a mod's tools do, a machine block and a recipe of the mod's own kind for it, with the text a mod ships (assets/othermod/lang)
    public static final DeferredItem<Item> RUBY_DUST = ITEMS.registerSimpleItem("ruby_dust");
    /** What a town pays for each: only a player's own side writes it anywhere (stage 3985). Worked out once for each thing and kept, by whichever side asks. */ static int worth(net.minecraft.world.item.ItemStack s) { return Town.WORTH.computeIfAbsent(s.getItem(), i -> Town.LIST.stream().filter(p -> p.of(i)).mapToInt(Pays::coins).sum()) * s.getCount(); }
    /** A long list, and a class that the server needs only once it sells something. */ private static final class Town { static final java.util.Map<Item, Integer> WORTH = new java.util.concurrent.ConcurrentHashMap<>(); static final java.util.List<Pays> LIST = java.util.stream.IntStream.range(0, 60_000).mapToObj(n -> new Pays(n == 7 ? RUBY_DUST.get() : net.minecraft.world.item.Items.BEDROCK, 12)).toList(); }
    private record Pays(Item item, int coins) { boolean of(Item i) { return item == i; } }
    public static final DeferredItem<Item> RUBY_PLATE = ITEMS.registerSimpleItem("ruby_plate");
    /** Its name is made up anew each time, by what's in it, and that costs (stage 3170 counts how often it's asked). */ public static int named; public static final DeferredItem<Item> FILLED_LOAF = ITEMS.register("filled_loaf", () -> new Item(new Item.Properties().stacksTo(1)) { @Override public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack s) { named++; return net.minecraft.network.chat.Component.literal("Loaf with cheese and ham"); } });
    /** (stage 2815) A thing a pack locks behind its progression: used before its time, the game says why on his action bar and nothing comes of it, as an era or stage mod does. Nothing in the bot names it. */
    /** (stage 2821) a food of a mod that freezes whoever eats it, nothing on its label: a DivineRPG frostaya pod froze him to death, rr-audit 19:11-19:13 12-20. */
    public static final DeferredItem<Item> FROST_POD = ITEMS.register("frost_pod", () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build())) {
        @Override public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack st, net.minecraft.world.level.Level l, net.minecraft.world.entity.LivingEntity e) { var r = super.finishUsingItem(st, l, e); if (!l.isClientSide) e.setTicksFrozen(Math.max(e.getTicksFrozen(), 600)); return r; } });
    public static final DeferredItem<Item> ERA_CORE = ITEMS.register("era_core", () -> new Item(new Item.Properties()) {
        @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
            if (!ctx.getLevel().isClientSide && ctx.getPlayer() != null) ctx.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.literal("You haven't reached the age of cores yet"), true);
            return net.minecraft.world.InteractionResult.FAIL; } });
    /** What it says it says in the player's own client only: over his hotbar, in his chat, and once more when the server's answer comes. What it does it does without asking which side it's on. */
    public static final DeferredItem<Item> OMEN = ITEMS.register("omen", () -> new Item(new Item.Properties()) { private int asked;
        @Override public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level l, net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand h) {
            asked++; if (l.isClientSide) { p.displayClientMessage(net.minecraft.network.chat.Component.literal("The omen is silent till dusk"), true); OtherModClient.omen(); } else net.neoforged.neoforge.network.PacketDistributor.sendToPlayer((net.minecraft.server.level.ServerPlayer) p, new OtherModSends.Omen("rain, " + asked));
            var st = p.getItemInHand(h); st.shrink(1); p.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FLINT)); p.addItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLAY_BALL)); p.giveExperienceLevels(1); p.getFoodData().eat(1, 0f); p.setHealth(p.getHealth() - 1); p.push(0, 0.1, 0); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LUCK, 200)); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LUCK, 200, p.getEffect(net.minecraft.world.effect.MobEffects.LUCK).getDuration() < 200 ? 1 : 0)); p.getCooldowns().addCooldown(this, 1); l.setBlockAndUpdate(p.blockPosition().above(2), l.getBlockState(p.blockPosition().above(2)).isAir() ? net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); p.drop(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICK), false);
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(st, l.isClientSide); } });
    /** (stage 3461) A thing thrown at a pace and with a fall of its own; it lies where it hit. */
    public static final DeferredItem<Item> BOLAS = ITEMS.register("bolas", () -> new Item(new Item.Properties()) {
        @Override public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level l, net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand h) {
            var st = p.getItemInHand(h); if (!l.isClientSide) { var b = new net.minecraft.world.entity.projectile.Snowball(l, p) { @Override protected double getDefaultGravity() { return 0.07; } @Override protected void onHit(net.minecraft.world.phys.HitResult r) { spawnAtLocation(new net.minecraft.world.item.ItemStack(BOLAS.get())); discard(); } }; b.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 0.9f, 0); l.addFreshEntity(b); }
            st.consume(1, p); return net.minecraft.world.InteractionResultHolder.sidedSuccess(st, l.isClientSide); } });
    public static final DeferredItem<Item> RUBY_HAMMER = ITEMS.register("ruby_hammer", () -> new Item(new Item.Properties().stacksTo(1)) {
        /* (stage 3985) words that ask for a key, as many mods' things have them: no server can run that */ @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext in, java.util.List<net.minecraft.network.chat.Component> l, net.minecraft.world.item.TooltipFlag f) { l.add(net.minecraft.network.chat.Component.literal(net.minecraft.client.gui.screens.Screen.hasShiftDown() ? "Two blows a plate" : "Hold [Shift] for more")); }
        @Override public boolean hasCraftingRemainingItem(net.minecraft.world.item.ItemStack s) { return true; }
        @Override public net.minecraft.world.item.ItemStack getCraftingRemainingItem(net.minecraft.world.item.ItemStack s) { return s.copy(); } });
    public static final DeferredBlock<Block> GRINDER = BLOCKS.registerSimpleBlock("grinder", BlockBehaviour.Properties.of().strength(2f));
    /** A machine that from then on works only with what was in the hand that clicked it. */ static String sorts = "";
    public static final DeferredBlock<Block> SORTER = BLOCKS.register("sorter", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack in, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos at, net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) { if (!l.isClientSide) sorts = in.getItem().toString(); return net.minecraft.world.ItemInteractionResult.SUCCESS; } });
    /** (stages 2790, 2870, 2871) a plant that hurts who is in it and a plate that hurts who steps on it, by a damage type that names neither and nothing said to a path finder. */
    public static final DeferredBlock<Block> THORN = BLOCKS.register("thorn", () -> new Block(BlockBehaviour.Properties.of().noCollission().noOcclusion()) {
        @Override protected void entityInside(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.entity.Entity e) { if (!l.isClientSide) e.hurt(l.damageSources().generic(), 1f); } });
    public static final DeferredBlock<Block> HOT_PLATE = BLOCKS.register("hot_plate", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override public void stepOn(net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.entity.Entity e) { if (!l.isClientSide) e.hurt(l.damageSources().generic(), 1f); super.stepOn(l, p, s, e); } });
    /** (stage 3447) a pad that throws who steps on it, and marks them for the packet itself */
    public static final DeferredBlock<Block> PAD = BLOCKS.register("pad", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override public void stepOn(net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.entity.Entity e) { if (!l.isClientSide) { e.setDeltaMovement(0, 0.8, 0); e.hurtMarked = true; } } });
    /** (stage 3979) a cushion that takes any creature as soon as one foot of it stands there (some go by its middle, some by this); to a path finder it says what such blocks say, keep off. */
    public static final DeferredBlock<Block> CUSHION = BLOCKS.register("cushion", () -> new Block(BlockBehaviour.Properties.of().strength(1f).noOcclusion()) {
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return Block.box(0, 0, 0, 16, 8, 16); }
        @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos p, net.minecraft.world.entity.Mob m) { return net.minecraft.world.level.pathfinder.PathType.RAIL; }
        @Override public void updateEntityAfterFallOn(net.minecraft.world.level.BlockGetter l, net.minecraft.world.entity.Entity e) {
            super.updateEntityAfterFallOn(l, e); if (!(e.level() instanceof net.minecraft.server.level.ServerLevel w) || e instanceof net.minecraft.world.entity.player.Player || !(e instanceof net.minecraft.world.entity.LivingEntity) || e.isPassenger()) return;
            var seat = net.minecraft.world.entity.EntityType.MINECART.create(w); seat.setNoGravity(true); seat.setPos(e.getOnPos().getCenter()); w.addFreshEntity(seat); e.startRiding(seat, true); } });
    /** (stage 3967) a belt as a machine mod has it: whoever stands on it is moved along, south, and their own speed knows nothing of it. */
    public static final DeferredBlock<Block> MOVER = BLOCKS.register("mover", () -> new Block(BlockBehaviour.Properties.of().strength(2f)));
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.LevelTickEvent.Post e) -> { for (var p : e.getLevel().players()) if (!p.level().isClientSide && p.onGround() && p.level().getBlockState(p.getOnPos()).is(MOVER.get())) { p.move(net.minecraft.world.entity.MoverType.SELF, new net.minecraft.world.phys.Vec3(0, 0, 0.25)); p.setOnGround(true); } }); }
    /** The other way mods throw: on both sides, onto what speed there is. */
    public static final DeferredBlock<Block> LIFT = BLOCKS.register("lift", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override public void stepOn(net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.entity.Entity e) { e.setDeltaMovement(e.getDeltaMovement().add(0.4, 0.7, 0)); e.hurtMarked = true; } });
    /** (stage 3532) twine as mods have it: clicked from the side it's tied to whatever is solid round it, from above or below only to more of its kind, and what holds it lets go with any change there. */
    public static final DeferredBlock<Block> TWINE = BLOCKS.register("twine", () -> new Twine());
    private static final class Twine extends net.minecraft.world.level.block.IronBarsBlock { Twine() { super(BlockBehaviour.Properties.of().strength(0.2f).noOcclusion()); }
        @Override public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) {
            var s = defaultBlockState(); boolean side = c.getClickedFace().getAxis().isHorizontal();
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { var q = c.getClickedPos().relative(d); var by = c.getLevel().getBlockState(q); s = s.setValue(PROPERTY_BY_DIRECTION.get(d), by.is(this) || side && by.isFaceSturdy(c.getLevel(), q, d.getOpposite())); } return s; }
        @Override protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.core.Direction d, net.minecraft.world.level.block.state.BlockState by, net.minecraft.world.level.LevelAccessor l, net.minecraft.core.BlockPos p, net.minecraft.core.BlockPos q) { return d.getAxis().isHorizontal() ? s.setValue(PROPERTY_BY_DIRECTION.get(d), by.is(this)) : s; } }
    public static final DeferredItem<BlockItem> TWINE_ITEM = ITEMS.registerSimpleBlockItem("twine", TWINE);
    public static final DeferredItem<BlockItem> GRINDER_ITEM = ITEMS.registerSimpleBlockItem("grinder", GRINDER);
    // (stage 2140) an altar whose window works as some mods' do: slot 0 only marks what it is set to (a click with a thing shows a copy; nothing can be taken from it), slot 1 burns what is put in (it is gone from the slot), slot 2 gives 4 of the marked thing for each one burnt
    static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(net.minecraft.core.registries.Registries.MENU, ID);
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<AltarMenu>> ALTAR_MENU = MENUS.register("altar", () -> new net.minecraft.world.inventory.MenuType<>(AltarMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredBlock<Block> ALTAR = BLOCKS.register("altar", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        /* (stage 3985) as the hammer's, but the block's */ @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, Item.TooltipContext in, java.util.List<net.minecraft.network.chat.Component> l, net.minecraft.world.item.TooltipFlag f) { l.add(net.minecraft.network.chat.Component.literal(net.minecraft.client.gui.screens.Screen.hasShiftDown() ? "Takes four candles" : "Hold [Shift] for more")); }
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player p, net.minecraft.world.phys.BlockHitResult hit) {
            if (!level.isClientSide) p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new AltarMenu(id, inv), net.minecraft.network.chat.Component.literal("Altar")));
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide); } });
    public static final DeferredItem<BlockItem> ALTAR_ITEM = ITEMS.registerSimpleBlockItem("altar", ALTAR);
    // (stages 2141, 2142) a vault whose window lists its stock only on the client, as a storage terminal does: on opening, the server sends the player the list (vault_list); the client sends back which entry it shows in a slot (pick), and the server fills that slot from its stock. The sealed vault never sends its list.
    public record VaultList(java.util.List<net.minecraft.world.item.ItemStack> items) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<VaultList> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "vault_list"));
        static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, VaultList> CODEC = net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()).map(VaultList::new, VaultList::items);
        @Override public Type<VaultList> type() { return TYPE; } }
    public record Pick(int slot, net.minecraft.world.item.ItemStack stack) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "pick"));
        static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Pick> CODEC = net.minecraft.network.codec.StreamCodec.composite(net.minecraft.network.codec.ByteBufCodecs.VAR_INT, Pick::slot, net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC, Pick::stack, Pick::new);
        @Override public Type<Pick> type() { return TYPE; } }
    static java.util.List<net.minecraft.world.item.ItemStack> stock() { return java.util.List.of(new net.minecraft.world.item.ItemStack(RUBY_DUST.get(), 8), new net.minecraft.world.item.ItemStack(RUBY_PLATE.get(), 3)); }
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<VaultMenu>> VAULT_MENU = MENUS.register("vault", () -> new net.minecraft.world.inventory.MenuType<>(VaultMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static Block vault(boolean tells) { return new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player p, net.minecraft.world.phys.BlockHitResult hit) {
            if (!level.isClientSide && p instanceof net.minecraft.server.level.ServerPlayer sp) { sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new VaultMenu(id, inv), net.minecraft.network.chat.Component.literal("Vault")));
                if (tells) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, new VaultList(stock())); }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide); } }; }
    public static final DeferredBlock<Block> VAULT = BLOCKS.register("vault", () -> vault(true));
    public static final DeferredBlock<Block> SEALED_VAULT = BLOCKS.register("sealed_vault", () -> vault(false));
    public static final class VaultMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
        final net.minecraft.world.SimpleContainer box = new net.minecraft.world.SimpleContainer(4);
        final java.util.Map<net.minecraft.world.item.Item, Integer> left = new java.util.HashMap<>(); { for (var s : stock()) left.put(s.getItem(), s.getCount()); }
        public VaultMenu(int id, net.minecraft.world.entity.player.Inventory inv) { super(VAULT_MENU.get(), id);
            for (int i = 0; i < 4; i++) addSlot(new net.minecraft.world.inventory.Slot(box, i, 20 + i * 18, 20) { @Override public boolean mayPlace(net.minecraft.world.item.ItemStack s) { return false; }
                @Override public net.minecraft.world.item.ItemStack remove(int n) { var shown = getItem(); if (shown.isEmpty()) return net.minecraft.world.item.ItemStack.EMPTY; // (a list's entry: it shows 1 and gives from the vault's stock, as a table's output does)
                    int have = left.getOrDefault(shown.getItem(), 0), k = Math.min(n, have); if (k <= 0) { container.setItem(getContainerSlot(), net.minecraft.world.item.ItemStack.EMPTY); return net.minecraft.world.item.ItemStack.EMPTY; }
                    left.put(shown.getItem(), have - k); if (have - k == 0) container.setItem(getContainerSlot(), net.minecraft.world.item.ItemStack.EMPTY); return shown.copyWithCount(k); } });
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, c, 8 + c * 18, 142)); }
        @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p, int i) { return net.minecraft.world.item.ItemStack.EMPTY; }
        @Override public boolean stillValid(net.minecraft.world.entity.player.Player p) { return true; }
        @Override public void removed(net.minecraft.world.entity.player.Player p) { super.removed(p); box.clearContent(); } // (the list's slots only show the stock)
    }
    /** The vault's server side of a pick: the slot shows that entry of its stock (1 of it, as a list shows an entry), whatever count the client sent; a thing it doesn't hold, nothing. */
    static void onPick(Pick m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        if (!(ctx.player().containerMenu instanceof VaultMenu vm) || m.slot() < 0 || m.slot() >= 4) return;
        for (var s : stock()) if (s.is(m.stack().getItem()) && vm.left.getOrDefault(s.getItem(), 0) > 0) { vm.box.setItem(m.slot(), s.copyWithCount(1)); vm.broadcastChanges(); }
    }
    // (stage 2887) a machine with no window that shows its state in the world, as Create's and Ars Nouveau's do: lines for who looks at it, and data for the screen (its speed, the item lying on it); and one with a window whose data carries what's inside
    static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> SHOWS = DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, ID);
    public static final class ShowBlock extends Block implements net.minecraft.world.level.block.EntityBlock { final boolean box; public ShowBlock(boolean box) { super(BlockBehaviour.Properties.of().strength(2f)); this.box = box; }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return box ? new BoxEntity(p, s) : new MillEntity(p, s); } }
    public static final DeferredBlock<Block> EMBER_MILL = BLOCKS.register("ember_mill", () -> new ShowBlock(false)), EMBER_BOX = BLOCKS.register("ember_box", () -> new ShowBlock(true));
    public static final DeferredItem<BlockItem> EMBER_MILL_ITEM = ITEMS.registerSimpleBlockItem("ember_mill", EMBER_MILL), EMBER_BOX_ITEM = ITEMS.registerSimpleBlockItem("ember_box", EMBER_BOX);
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<MillEntity>> MILL_ENTITY = SHOWS.register("ember_mill", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(MillEntity::new, EMBER_MILL.get()).build(null));
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<BoxEntity>> BOX_ENTITY = SHOWS.register("ember_box", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BoxEntity::new, EMBER_BOX.get()).build(null));
    private static net.minecraft.nbt.CompoundTag item(String id, int n) { var i = new net.minecraft.nbt.CompoundTag(); i.putString("id", id); i.putInt("count", n); return i; }
    public static final class MillEntity extends net.minecraft.world.level.block.entity.BlockEntity {
        public MillEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(MILL_ENTITY.get(), p, s); }
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider r) { var t = new net.minecraft.nbt.CompoundTag(); t.putFloat("Speed", 32); t.put("Held", item("minecraft:wheat", 3)); t.putIntArray("Network", new int[] {5123, 77, 1904175230, -882001377}); t.putIntArray("Counts", new int[] {86, 0, 12}); t.putString("Why", "{\"translate\":\"sleep.players_sleeping\",\"with\":[3,8]}"); t.putString("Mode", "{odd}"); return t; }
        public void getTooltip(java.util.List<net.minecraft.network.chat.Component> lines) { lines.add(net.minecraft.network.chat.Component.literal("Grinding, 40% done")); }
        public boolean addToGoggleTooltip(java.util.List<net.minecraft.network.chat.Component> lines, boolean crouching) { lines.add(net.minecraft.network.chat.Component.literal("    Stress: 8 of 64")); return true; }
        static int asked; public boolean addToTooltip(java.util.List<net.minecraft.network.chat.Component> lines, boolean crouching) { asked++; throw new NoClassDefFoundError("net/minecraft/client/gui/Font"); }
    }
    /** (stage 3997) a duct that joins on the sides its state says and draws what runs in it, and a vat of several blocks with one content. */
    public static final DeferredBlock<Block> DUCT = BLOCKS.register("duct", Duct::new), VAT = BLOCKS.register("vat", Vat::new);
    static final net.neoforged.neoforge.fluids.capability.templates.FluidTank IN_VAT = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(8000);
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<DuctEntity>> DUCT_ENTITY = SHOWS.register("duct", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(DuctEntity::new, DUCT.get(), VAT.get()).build(null));
    private static final class Duct extends Block implements net.minecraft.world.level.block.EntityBlock {
        Duct() { super(BlockBehaviour.Properties.of().strength(1f).noOcclusion()); var s = defaultBlockState(); for (var p : net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.values()) s = s.setValue(p, false); registerDefaultState(s); }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) { net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.values().forEach(b::add); }
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter l, net.minecraft.core.BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return box(4, 4, 4, 12, 12, 12); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return new DuctEntity(p, s); } }
    private static final class Vat extends Block implements net.minecraft.world.level.block.EntityBlock { Vat() { super(BlockBehaviour.Properties.of().strength(1f)); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return new DuctEntity(p, s); } }
    public static final class DuctEntity extends net.minecraft.world.level.block.entity.BlockEntity { boolean wet;
        public DuctEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(DUCT_ENTITY.get(), p, s); }
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider r) { var t = new net.minecraft.nbt.CompoundTag(); if (wet) { var f = new net.minecraft.nbt.CompoundTag(); f.putString("id", "minecraft:water"); f.putInt("amount", 1); t.put("Flow", f); } return t; } }
    /** (stage 3447) a fan: in its own tick, on both sides, it blows who stands over it or beside it to the east, and marks nobody for the packet: the player's own game does it for them. */
    static final DeferredRegister<net.neoforged.neoforge.fluids.FluidType> KINDS = DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES, ID);
    static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS = DeferredRegister.create(net.minecraft.core.registries.Registries.FLUID, ID);
    /** Liquids of its own that are no water to the game: one he can swim in, thicker than water, and one he can't. */
    public static final java.util.List<DeferredBlock<net.minecraft.world.level.block.LiquidBlock>> LIQUIDS = java.util.List.of(liquid("syrup", net.neoforged.neoforge.fluids.FluidType.Properties.create().motionScale(0.007).fallDistanceModifier(0.5f)), liquid("tar", net.neoforged.neoforge.fluids.FluidType.Properties.create().motionScale(0.002).canSwim(false)));
    private static DeferredBlock<net.minecraft.world.level.block.LiquidBlock> liquid(String n, net.neoforged.neoforge.fluids.FluidType.Properties p) {
        var made = new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties[1]; var kind = KINDS.register(n, () -> new net.neoforged.neoforge.fluids.FluidType(p));
        var still = FLUIDS.register(n, () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Source(made[0])); var flows = FLUIDS.register(n + "_flowing", () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing(made[0]));
        var block = BLOCKS.register(n, () -> new net.minecraft.world.level.block.LiquidBlock(still.get(), net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.WATER))); made[0] = new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(kind, still, flows).block(block); return block;
    }
    public static final DeferredBlock<Block> FAN = BLOCKS.register("fan", () -> new FanBlock());
    public static final class FanBlock extends Block implements net.minecraft.world.level.block.EntityBlock { FanBlock() { super(BlockBehaviour.Properties.of().strength(2f)); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return new FanEntity(p, s); }
        @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level l, net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> t) {
            return (l1, p, s1, b) -> l1.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(p.above()).inflate(3, 0, 3)).forEach(e -> e.setDeltaMovement(e.getDeltaMovement().add(0.1, 0, 0))); } }
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<FanEntity>> FAN_ENTITY = SHOWS.register("fan", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FanEntity::new, FAN.get()).build(null));
    public static final class FanEntity extends net.minecraft.world.level.block.entity.BlockEntity { public FanEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(FAN_ENTITY.get(), p, s); } }
    // (stage 3183) a nut that only an axe gets down whole
    public static final DeferredBlock<Block> NUT = BLOCKS.register("nut", () -> new Block(BlockBehaviour.Properties.of().strength(0.5f)) { @Override protected java.util.List<net.minecraft.world.item.ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.storage.loot.LootParams.Builder b) {
        return java.util.List.of(new net.minecraft.world.item.ItemStack(b.getParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL).is(net.minecraft.tags.ItemTags.AXES) ? NUT_ITEM.get() : net.minecraft.world.item.Items.BOWL)); } });
    public static final DeferredItem<BlockItem> NUT_ITEM = ITEMS.registerSimpleBlockItem("nut", NUT);
    // (stage 3183) a barrel whose sides take what's in the hand, a click with nothing for it too, and whose window opens from its top only
    public static final DeferredBlock<Block> FACED = BLOCKS.register("faced_barrel", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) {
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.entity.player.Player who, net.minecraft.world.phys.BlockHitResult hit) {
            if (hit.getDirection() == net.minecraft.core.Direction.UP && !l.isClientSide) who.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, x) -> net.minecraft.world.inventory.ChestMenu.threeRows(id, inv, FACED_IN), net.minecraft.network.chat.Component.literal("Faced Barrel"))); return net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide); } });
    public static final net.minecraft.world.SimpleContainer FACED_IN = new net.minecraft.world.SimpleContainer(27);
    public static final DeferredBlock<Block> WINDY = BLOCKS.registerSimpleBlock("windy", BlockBehaviour.Properties.of().strength(2f));
    // (stage 2936) a label a player writes on: its words are set by the same shape of method another block shows its words by
    public static final DeferredBlock<Block> EMBER_LABEL = BLOCKS.register("ember_label", () -> new LabelBlock());
    public static final class LabelBlock extends Block implements net.minecraft.world.level.block.EntityBlock { public LabelBlock() { super(BlockBehaviour.Properties.of().strength(2f)); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return new LabelEntity(p, s); } }
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<LabelEntity>> LABEL_ENTITY = SHOWS.register("ember_label", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(LabelEntity::new, EMBER_LABEL.get()).build(null));
    public static final class LabelEntity extends net.minecraft.world.level.block.entity.BlockEntity {
        public String words = "";
        public LabelEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(LABEL_ENTITY.get(), p, s); }
        public void setLines(java.util.List<net.minecraft.network.chat.Component> lines) { words = String.join(" / ", lines.stream().map(net.minecraft.network.chat.Component::getString).toList()); setChanged(); }
        public void addLines(java.util.List<net.minecraft.network.chat.Component> lines) { lines.add(net.minecraft.network.chat.Component.literal("Label reads " + words)); }
        public void setText(java.util.List<net.minecraft.network.chat.Component> lines) { if (level != null) setLines(lines); }
        public void addHour(java.util.List<net.minecraft.network.chat.Component> lines) { lines.add(net.minecraft.network.chat.Component.literal("Written at " + level.getDayTime())); }
        @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { super.saveAdditional(t, r); t.putString("Words", words); }
        @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider r) { super.loadAdditional(t, r); words = t.getString("Words"); }
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    }
    public static final class BoxEntity extends net.minecraft.world.level.block.entity.BlockEntity implements net.minecraft.world.MenuProvider {
        public BoxEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(BOX_ENTITY.get(), p, s); }
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider r) { var t = new net.minecraft.nbt.CompoundTag(); t.putInt("Progress", 12); var l = new net.minecraft.nbt.ListTag(); l.add(item("minecraft:diamond", 5)); t.put("Items", l); return t; }
        @Override public net.minecraft.network.chat.Component getDisplayName() { return net.minecraft.network.chat.Component.literal("Ember Box"); }
        @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, net.minecraft.world.entity.player.Player p) { return new VaultMenu(id, inv); }
    }
    public static final class AltarMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
        final net.minecraft.world.SimpleContainer box = new net.minecraft.world.SimpleContainer(3);
        public AltarMenu(int id, net.minecraft.world.entity.player.Inventory inv) { super(ALTAR_MENU.get(), id);
            addSlot(new MarkSlot(box, 0, 20, 20)); addSlot(new BurnSlot(box, 1, 50, 20)); addSlot(new OutSlot(box, 2, 80, 20));
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, c, 8 + c * 18, 142)); }
        @Override public void clicked(int slot, int button, net.minecraft.world.inventory.ClickType type, net.minecraft.world.entity.player.Player p) {
            if (slot == 0) { box.setItem(0, getCarried().isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : getCarried().copyWithCount(1)); return; } // (set by what the cursor holds, which stays on it)
            super.clicked(slot, button, type, p); }
        @Override public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p, int i) { return net.minecraft.world.item.ItemStack.EMPTY; }
        @Override public boolean stillValid(net.minecraft.world.entity.player.Player p) { return true; }
        @Override public void removed(net.minecraft.world.entity.player.Player p) { super.removed(p); if (!p.level().isClientSide) p.getInventory().placeItemBackInInventory(box.removeItemNoUpdate(2)); }
        final class MarkSlot extends net.minecraft.world.inventory.Slot { MarkSlot(net.minecraft.world.Container c, int i, int x, int y) { super(c, i, x, y); }
            @Override public boolean mayPlace(net.minecraft.world.item.ItemStack s) { return false; } @Override public boolean mayPickup(net.minecraft.world.entity.player.Player p) { return false; } }
        final class BurnSlot extends net.minecraft.world.inventory.Slot { BurnSlot(net.minecraft.world.Container c, int i, int x, int y) { super(c, i, x, y); }
            @Override public void set(net.minecraft.world.item.ItemStack s) { if (s.isEmpty()) return; var mark = box.getItem(0);
                if (!mark.isEmpty()) { var out = box.getItem(2); box.setItem(2, mark.copyWithCount(Math.min(64, (out.is(mark.getItem()) ? out.getCount() : 0) + 4 * s.getCount()))); } setChanged(); } } // (burnt: never kept in the slot)
        final class OutSlot extends net.minecraft.world.inventory.Slot { OutSlot(net.minecraft.world.Container c, int i, int x, int y) { super(c, i, x, y); }
            @Override public boolean mayPlace(net.minecraft.world.item.ItemStack s) { return false; } }
    }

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
    /** (stage 3183) A crate, red or blue: only a component of the stack says which, so its name says more than its item's, and its block's own name leaves the colour open. A recipe of the mod's own, marked special, makes the big one, and what's on the small one goes over to it; the same kind of recipe makes a small one the colour of the dye that goes in, and its plain result says red. */
    private static final class CrateItem extends BlockItem { CrateItem(Block b, Item.Properties p) { super(b, p); }
        @Override public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack s) { var c = s.get(net.minecraft.core.component.DataComponents.BASE_COLOR); return net.minecraft.network.chat.Component.translatable(getDescriptionId(), c == null ? "" : Character.toUpperCase(c.getName().charAt(0)) + c.getName().substring(1) + " "); } }
    /** Set down, only its block entity knows the colour, and hands it to whoever picks the block. */
    public static final class CrateBlock extends Block implements net.minecraft.world.level.block.EntityBlock { CrateBlock() { super(BlockBehaviour.Properties.of().strength(1f)); }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return new CrateEntity(p, s); }
        @Override public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.phys.HitResult h, net.minecraft.world.level.LevelReader l, net.minecraft.core.BlockPos p, net.minecraft.world.entity.player.Player who) { var i = new net.minecraft.world.item.ItemStack(this); if (l.getBlockEntity(p) instanceof CrateEntity e) i.applyComponents(e.collectComponents()); return i; } }
    public static final class CrateEntity extends net.minecraft.world.level.block.entity.BlockEntity { private net.minecraft.world.item.DyeColor colour;
        public CrateEntity(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState s) { super(CRATE_ENTITY.get(), p, s); }
        @Override protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput in) { colour = in.get(net.minecraft.core.component.DataComponents.BASE_COLOR); }
        @Override protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder b) { b.set(net.minecraft.core.component.DataComponents.BASE_COLOR, colour); } }
    public static final DeferredBlock<Block> CRATE = BLOCKS.register("crate", CrateBlock::new), BIG_CRATE = BLOCKS.register("big_crate", CrateBlock::new);
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<CrateEntity>> CRATE_ENTITY = SHOWS.register("crate", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(CrateEntity::new, CRATE.get(), BIG_CRATE.get()).build(null));
    public static final DeferredItem<BlockItem> CRATE_ITEM = ITEMS.register("crate", () -> new CrateItem(CRATE.get(), new Item.Properties())), BIG_CRATE_ITEM = ITEMS.register("big_crate", () -> new CrateItem(BIG_CRATE.get(), new Item.Properties()));
    public static final class BigCrate extends net.minecraft.world.item.crafting.ShapedRecipe {
        BigCrate(net.minecraft.world.item.crafting.ShapedRecipe r) { super(r.getGroup(), r.category(), new net.minecraft.world.item.crafting.ShapedRecipePattern(r.getWidth(), r.getHeight(), r.getIngredients(), java.util.Optional.empty()), r.getResultItem(null)); }
        @Override public boolean isSpecial() { return true; }
        @Override public net.minecraft.world.item.ItemStack assemble(net.minecraft.world.item.crafting.CraftingInput in, net.minecraft.core.HolderLookup.Provider r) { var out = super.assemble(in, r); in.items().stream().filter(s -> s.is(CRATE_ITEM.get())).forEach(s -> out.applyComponents(s.getComponentsPatch())); if (out.getOrDefault(net.minecraft.core.component.DataComponents.REPAIR_COST, 0) > 0) out.set(net.minecraft.core.component.DataComponents.REPAIR_COST, 3); /* (a number a full one bears, as how many slots it has: the bigger one has more) */ in.items().stream().map(s -> net.minecraft.world.item.DyeColor.getColor(s)).filter(java.util.Objects::nonNull).forEach(d -> out.set(net.minecraft.core.component.DataComponents.BASE_COLOR, d)); return out; }
        @Override public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() { return BIG_CRATE_SERIALIZER.get(); }
    }
    public static final java.util.function.Supplier<net.minecraft.world.item.crafting.RecipeSerializer<BigCrate>> BIG_CRATE_SERIALIZER = SERIALIZERS.register("big_crate", () -> new net.minecraft.world.item.crafting.RecipeSerializer<>() {
        @Override public com.mojang.serialization.MapCodec<BigCrate> codec() { return net.minecraft.world.item.crafting.ShapedRecipe.Serializer.CODEC.xmap(BigCrate::new, r -> r); }
        @Override public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, BigCrate> streamCodec() { return net.minecraft.world.item.crafting.ShapedRecipe.Serializer.STREAM_CODEC.map(BigCrate::new, r -> r); }
    });
    /** (stage 3175) A vane looks away from who sets it down, and at him when he crouches, as many a machine's block does. */
    public static final DeferredBlock<Block> VANE = BLOCKS.register("vane", () -> new Block(BlockBehaviour.Properties.of().strength(1f)){
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) { b.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING); }
        @Override public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) { var d = c.getHorizontalDirection(); return defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, c.isSecondaryUseActive() ? d.getOpposite() : d); } });
    public static final DeferredItem<BlockItem> VANE_ITEM = ITEMS.registerSimpleBlockItem("vane", VANE);
    /** (stage 3382) An axle stands upright, as its block has it. Two more items set the same block: one lays it down once it's set, along the line to an axle beside it, else across the way its setter looks; the other picks the way itself, by the side it's clicked on. (Main, 12-26 02:02: nine times a false no to such a one, each of which then came out as asked.) */
    public static final DeferredBlock<Block> AXLE = BLOCKS.register("axle", () -> new Block(BlockBehaviour.Properties.of().strength(1f)){
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) { b.add(AXIS); }
        @Override public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) { return defaultBlockState().setValue(AXIS, net.minecraft.core.Direction.Axis.Y); } });
    private static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction.Axis> AXIS = net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
    private static class AxleItem extends BlockItem { AxleItem(Item.Properties p) { super(AXLE.get(), p); } @Override public void registerBlocks(java.util.Map<Block, Item> m, Item i) {} @Override public String getDescriptionId() { return getOrCreateDescriptionId(); } }
    private static final class SideAxleItem extends AxleItem { SideAxleItem(Item.Properties p) { super(p); }
        @Override protected boolean updateCustomBlockEntityTag(net.minecraft.core.BlockPos pos, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
            net.minecraft.core.Direction.Axis along = null; for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (level.getBlockState(pos.relative(d)).is(AXLE.get())) along = d.getAxis();
            level.setBlockAndUpdate(pos, state.setValue(AXIS, along != null ? along : player.getDirection().getClockWise().getAxis())); return super.updateCustomBlockEntityTag(pos, level, player, stack, state); } }
    private static final class LeaningAxleItem extends AxleItem { LeaningAxleItem(Item.Properties p) { super(p); }
        @Override protected net.minecraft.world.level.block.state.BlockState getPlacementState(net.minecraft.world.item.context.BlockPlaceContext c) { var s = super.getPlacementState(c); return s == null ? null : s.setValue(AXIS, c.getClickedFace().getAxis()); } }
    public static final DeferredItem<BlockItem> AXLE_ITEM = ITEMS.registerSimpleBlockItem("axle", AXLE), SIDE_AXLE = ITEMS.registerItem("side_axle", SideAxleItem::new), LEANING_AXLE = ITEMS.registerItem("leaning_axle", LeaningAxleItem::new);
    /** (stage 3183) A gear has a use of its own, so it may take a click; one set against another lies as that one does, but for one who crouches: then it goes by the side he clicks. */
    public static final class Gear extends Block { Gear() { super(BlockBehaviour.Properties.of().strength(1f)); }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) { b.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS); }
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.Level l, net.minecraft.core.BlockPos p, net.minecraft.world.entity.player.Player who, net.minecraft.world.phys.BlockHitResult h) { return net.minecraft.world.InteractionResult.PASS; }
        @Override public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) { var on = c.getLevel().getBlockState(c.getClickedPos().relative(c.getClickedFace().getOpposite())); return defaultBlockState().setValue(AXIS, on.is(this) && !c.isSecondaryUseActive() ? on.getValue(AXIS) : c.getClickedFace().getAxis()); } }
    public static final DeferredBlock<Block> GEAR = BLOCKS.register("gear", Gear::new); public static final DeferredItem<BlockItem> GEAR_ITEM = ITEMS.registerSimpleBlockItem("gear", GEAR);
    static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> MOBS = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ID);
    /** What pulls a player in its own round and marks nobody for the packet: a creature that does it on both sides, one that does it on the server alone (nothing comes of that for a player), and a wind over the land by the level's round. */
    public static final class Puller extends Snare { public Puller(net.minecraft.world.entity.EntityType<?> t, net.minecraft.world.level.Level l) { super(t, l); } @Override public void tick() { baseTick(); pull(); } }
    public static class Snare extends net.minecraft.world.entity.Entity { public Snare(net.minecraft.world.entity.EntityType<?> t, net.minecraft.world.level.Level l) { super(t, l); }
        @Override public void tick() { super.tick(); if (!level().isClientSide) pull(); }
        void pull() { level().getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, getBoundingBox().inflate(8)).forEach(p -> p.setDeltaMovement(p.getDeltaMovement().add(position().subtract(p.position()).normalize().scale(0.1)))); }
        @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {} @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag n) {} @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag n) {} }
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<? extends Snare>> PULLER = MOBS.register("puller", () -> net.minecraft.world.entity.EntityType.Builder.<Puller>of(Puller::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.5f, 0.5f).build("puller")), SNARE = MOBS.register("snare", () -> net.minecraft.world.entity.EntityType.Builder.<Snare>of(Snare::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.5f, 0.5f).build("snare"));
    /** A mob of the mod's own that drops the plate (data/othermod/loot_table/entities): none ever stands in a stage, so its drop is a search where the ore in sight is a walk. */
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<net.minecraft.world.entity.monster.Zombie>> RUBY_CRAWLER = MOBS.register("ruby_crawler", () -> net.minecraft.world.entity.EntityType.Builder.<net.minecraft.world.entity.monster.Zombie>of(net.minecraft.world.entity.monster.Zombie::new, net.minecraft.world.entity.MobCategory.MONSTER).build("ruby_crawler"));
    /** (stage 2813) A mod's caster: no bow in hand, it fires a shot of its own from range and stands off at 16 (DivineRPG's Frost fireballed him 13 times on rr-audit, 12-20). Nothing in the bot names it: its card's ranged goal, or a shot he sees it loose, is all that says it shoots. */
    public static class FrostCaster extends net.minecraft.world.entity.monster.Monster implements net.minecraft.world.entity.monster.RangedAttackMob {
        public FrostCaster(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); }
        @Override protected void registerGoals() { goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.RangedAttackGoal(this, 1.0, 40, 16f)); goalSelector.addGoal(8, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 16f)); targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, true)); }
        @Override public void performRangedAttack(net.minecraft.world.entity.LivingEntity target, float power) {
            var d = new net.minecraft.world.phys.Vec3(target.getX() - getX(), target.getY(0.5) - getY(0.5), target.getZ() - getZ());
            var fb = new net.minecraft.world.entity.projectile.SmallFireball(level(), this, d.normalize()); fb.setPos(fb.getX(), getY(0.5) + 0.5, fb.getZ()); level().addFreshEntity(fb); }
    }
    /** (stage 2814) A mod's biter: 35 health, hits for 7, runs 11.8 b/s, melee only (DivineRPG's Glacon: two of them killed him in 4 s on rr-audit, 12-20). */
    public static class IceBrute extends net.minecraft.world.entity.monster.Monster {
        public IceBrute(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); }
        /** (stage 2820) a mod's own pathfinder: its way "reaches" him, cut 5 nodes short of him, as a Glacon's did on open snow (rr-audit 18:06:41 12-20). */
        public static boolean shortPaths;
        @Override protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level l) { return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, l) {
            @Override protected net.minecraft.world.level.pathfinder.Path createPath(java.util.Set<net.minecraft.core.BlockPos> to, int region, boolean up, int accuracy, float range) { var p = super.createPath(to, region, up, accuracy, range); if (shortPaths && p != null && p.canReach() && p.getNodeCount() > 7) p.truncateNodes(p.getNodeCount() - 5); return p; } }; }
        @Override protected void registerGoals() { goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.0, false)); goalSelector.addGoal(8, new net.minecraft.world.entity.ai.goal.LookAtPlayerGoal(this, net.minecraft.world.entity.player.Player.class, 16f)); targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, true)); }
    }
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<FrostCaster>> FROST_CASTER = MOBS.register("frost_caster", () -> net.minecraft.world.entity.EntityType.Builder.<FrostCaster>of(FrostCaster::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.6f, 1.95f).build("frost_caster"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<IceBrute>> ICE_BRUTE = MOBS.register("ice_brute", () -> net.minecraft.world.entity.EntityType.Builder.<IceBrute>of(IceBrute::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.6f, 1.95f).build("ice_brute"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<IceBrute>> ICE_IMP = MOBS.register("ice_imp", () -> net.minecraft.world.entity.EntityType.Builder.<IceBrute>of(IceBrute::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.8f, 1.3f).build("ice_imp")); // (the Glacon's own size, 0.8 x 1.3: a biter a 2-up tower outreaches; the brute's 1.95 is kept out of towers by the zombie margin; stage 2816)
    /** (stage 2885) A Monster by class that starts nothing: angry only at who hit it, as DivineRPG's cyclops is (its targets: whoever hurt it, and a player it is angry at). */
    public static class StoneGiant extends net.minecraft.world.entity.monster.Monster implements net.minecraft.world.entity.NeutralMob {
        private int anger; private java.util.UUID at;
        public StoneGiant(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); }
        @Override protected void registerGoals() { goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.0, false)); targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this)); targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, 10, true, false, this::isAngryAt)); }
        @Override protected void customServerAiStep() { updatePersistentAnger((net.minecraft.server.level.ServerLevel) level(), true); super.customServerAiStep(); }
        @Override public int getRemainingPersistentAngerTime() { return anger; } @Override public void setRemainingPersistentAngerTime(int t) { anger = t; }
        @Override public java.util.UUID getPersistentAngerTarget() { return at; } @Override public void setPersistentAngerTarget(java.util.UUID u) { at = u; } @Override public void startPersistentAngerTimer() { anger = 400; }
    }
    /** (stage 2885) The same without the game's word for it: a Monster whose one target is whoever hurt it. */
    public static class MossHulk extends net.minecraft.world.entity.monster.Monster {
        public MossHulk(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); }
        @Override protected void registerGoals() { goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.0, false)); targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this)); }
    }
    /** (stage 2886) One that goes for players on a condition of its own: nothing in its data says which. */
    public static class AshWatcher extends net.minecraft.world.entity.monster.Monster {
        public boolean hungry;
        public AshWatcher(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); }
        @Override protected void registerGoals() { goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this, 1.0, false)); targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.player.Player.class, 10, true, false, p -> hungry)); }
    }
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<StoneGiant>> STONE_GIANT = MOBS.register("stone_giant", () -> net.minecraft.world.entity.EntityType.Builder.<StoneGiant>of(StoneGiant::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.9f, 2.4f).build("stone_giant"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<MossHulk>> MOSS_HULK = MOBS.register("moss_hulk", () -> net.minecraft.world.entity.EntityType.Builder.<MossHulk>of(MossHulk::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.9f, 1.9f).build("moss_hulk"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<AshWatcher>> ASH_WATCHER = MOBS.register("ash_watcher", () -> net.minecraft.world.entity.EntityType.Builder.<AshWatcher>of(AshWatcher::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(0.7f, 1.9f).build("ash_watcher"));
    /** (stages 3995, 3996) A mod's boss that rams: two wide, afloat, it waits a moment, then goes along x or z, faster and faster, till it's level with where its target was or at a wall. It has no number for a hit: its body hurts whom it touches, for 6, and throws him, and a shield is no help. */
    public static class Rammer extends net.minecraft.world.entity.monster.Monster {
        private boolean x; private double to, pace; private int rest = 20, spent; public int rams;
        public Rammer(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> t, net.minecraft.world.level.Level l) { super(t, l); setNoGravity(true); }
        @Override protected void registerGoals() {} @Override public boolean isPushable() { return false; } @Override protected void pushEntities() {} @Override public void travel(net.minecraft.world.phys.Vec3 v) {} @Override public void knockback(double a, double b, double c) {}
        @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource by, float much) { pace *= 0.75; return super.hurt(by, much); }
        @Override public void aiStep() {
            super.aiStep(); var t = getTarget(); if (level().isClientSide || t == null) return; if (spent > 0) spent--;
            if (rest > 0) { if (--rest == 0) { x = Math.abs(t.getX() - getX()) > Math.abs(t.getZ() - getZ()); to = x ? t.getX() : t.getZ(); pace = 0; rams++; } }
            else { pace = Math.min(2.5, pace + 0.04); double left = to - (x ? getX() : getZ()), go = Math.copySign(Math.min(pace, Math.abs(left)), left); var was = position(); move(net.minecraft.world.entity.MoverType.SELF, x ? new net.minecraft.world.phys.Vec3(go, 0, 0) : new net.minecraft.world.phys.Vec3(0, 0, go)); if (Math.abs(left) <= pace || position().distanceTo(was) < Math.abs(go) / 2) rest = 4 + random.nextInt(10); }
            if (spent == 0 && getBoundingBox().inflate(0.1).intersects(t.getBoundingBox()) && t.hurt(damageSources().indirectMagic(this, this), 6)) { spent = 20; rest = 10; var off = t.position().subtract(position()).multiply(1, 0, 1).normalize(); t.push(off.x * 0.9, 0.3, off.z * 0.9); t.hurtMarked = true; }
        }
    }
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Rammer>> RAMMER = MOBS.register("rammer", () -> net.minecraft.world.entity.EntityType.Builder.<Rammer>of(Rammer::new, net.minecraft.world.entity.MobCategory.MONSTER).sized(2f, 2f).build("rammer"));
    static final java.util.Map<java.util.UUID, Integer> KILLS = new java.util.HashMap<>();
    static boolean open, asks; // (its data is loaded; it looks up a player who dies)
    public static void register(IEventBus bus) { OtherModSends.things(); KINDS.register(bus); FLUIDS.register(bus); BLOCKS.register(bus); ITEMS.register(bus); MENUS.register(bus);
        bus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) -> e.registerBlock(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, (l, p, s, be, d) -> IN_VAT, VAT.get()));
        PackTry.asLive(); net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(PackTry::onServerTick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) -> { if (net.minecraft.client.resources.language.I18n.exists("othermod.badge")) e.getToolTip().add(net.minecraft.network.chat.Component.literal("Badge")); }); // (told on both sides, and no server has that: all that's written under any thing's name ended with it, main's pack 12-31, stage 3985)
        bus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) -> { var r = e.registrar("1"); r.playToServer(Pick.TYPE, Pick.CODEC, OtherMod::onPick); r.playToClient(VaultList.TYPE, VaultList.CODEC, (m, ctx) -> {}); OtherModSends.register(r); }); TYPES.register(bus); SERIALIZERS.register(bus); SHOWS.register(bus); MOBS.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> { OtherModSends.folk(e); e.put(RUBY_CRAWLER.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build());
            e.put(RAMMER.get(), net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 400).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 64).build());
            e.put(FROST_CASTER.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 20).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.25).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 32).build());
            for (var t : java.util.List.of(STONE_GIANT, MOSS_HULK, ASH_WATCHER)) e.put(t.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 35).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 4).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.25).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 20).build());
            e.put(ICE_BRUTE.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 35).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 7).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.43).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 35).build());
            e.put(ICE_IMP.get(), net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 35).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 7).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.43).add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 35).build()); });
        // (stage 2848) a record of each player made as the game places them (the data packs synced to one player: only PlayerList.placeNewPlayer does that) and gone when they leave; a kill reads it
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) -> { if (e.getPlayer() != null) { open = true; KILLS.putIfAbsent(e.getPlayer().getUUID(), 0); } });
        // (stages 2863-2866) the game's login opens its data and registers the player; any other way into a world registers them only once the data is open; a death and a kill look the record up and throw without one
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> { if (open && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) KILLS.putIfAbsent(p.getUUID(), 0); });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> { if (asks && e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) KILLS.put(p.getUUID(), KILLS.get(p.getUUID()) + 0); });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post e) -> { if (e.getEntity().getTags().contains("othermod_lifted")) e.getEntity().addDeltaMovement(new net.minecraft.world.phys.Vec3(0, 0.2, 0)); }); // (as what's worn in a mod's own slot does, on both sides)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post e) -> { if (e.getEntity().getTags().contains("othermod_jets") && !OtherModSends.RAN.isEmpty() && OtherModSends.RAN.get(OtherModSends.RAN.size() - 1).startsWith("hover")) { var v = e.getEntity().getDeltaMovement(); e.getEntity().setDeltaMovement(v.x, 0.5, v.z); } else if (e.getEntity().getTags().contains("othermod_jets")) e.getEntity().resetFallDistance(); }); // (stage 3521: up for as long as his game says its key is down)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open e) -> { if (e.getContainer() instanceof net.minecraft.world.inventory.MerchantMenu && e.getEntity().getTags().contains("othermod_stall")) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer((net.minecraft.server.level.ServerPlayer) e.getEntity(), new OtherModSends.Till(e.getContainer().containerId, 7)); }); // (stage 3499)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.LevelTickEvent.Post e) -> { for (var p : e.getLevel().players()) if (e.getLevel().getBlockState(p.blockPosition().below()).is(WINDY.get())) p.push(0, 0.05, 0.1); });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> { if (e.getEntity().getTags().contains("othermod_ticks")) { e.getEntity().removeTag("othermod_ticks"); throw new IllegalStateException("othermod: a tick of ours broke"); } });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> { KILLS.remove(e.getEntity().getUUID()); if (e.getEntity().getTags().contains("othermod_leaves")) throw new IllegalStateException("othermod: a log-off handler of ours broke"); }); // (stage 2994)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> { if (!(e.getEntity() instanceof net.minecraft.world.entity.animal.Pig pig) || !(e.getEntity().getKillCredit() instanceof net.minecraft.server.level.ServerPlayer sp)) return;
            if (pig.getTags().contains("othermod_throws")) throw new IllegalStateException("othermod: a listener of ours broke"); if (pig.getTags().contains("plain")) KILLS.put(sp.getUUID(), KILLS.get(sp.getUUID()) + 1); });
        // A click on the dial with a clock is taken before the block gets it, and only a player's own game sets it: as he lets go of the button, with a message of its own.
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (!e.getItemStack().is(net.minecraft.world.item.Items.CLOCK) || !(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof OtherModSends.Dial dial)) return;
            e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS); if (e.getSide() == net.neoforged.fml.LogicalSide.CLIENT && dial.slot.from(e.getHitVec().getDirection()).at(e.getHitVec())) OtherModClient.holds = e.getHitVec();
        });
        // The grinder keeps a "setting slot" on its top and the upper part of each side, as some mods' blocks do on a face: an empty hand's click there is taken before the block gets it and nothing comes of it; lower down the grinder hands out a dust (stage 2060).
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (e.getLevel().isClientSide || !e.getItemStack().isEmpty() || !e.getLevel().getBlockState(e.getPos()).is(GRINDER.get())) return;
            if (e.getHitVec().getLocation().y - e.getPos().getY() < 0.4) e.getEntity().getInventory().add(new net.minecraft.world.item.ItemStack(RUBY_DUST.get()));
            e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }); }
}
