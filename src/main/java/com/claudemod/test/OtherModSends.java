package com.claudemod.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The stand-in mod's things that only answer to its client (stages 2889-2896): a wand the wheel turns, a dial with a value box, a
 * radio tuned from a list its server sends, a chart a key marks a place on; and four its players' clients could send too that he
 * never may: an operator's rule, and a world setting, a gift and a jump whose server side checks nothing (some mods trust their
 * client). What sends them is OtherModClient, which no server loads.
 */
public final class OtherModSends {
    private OtherModSends() {}
    /** The messages its server side was handed, by name. */
    static final List<String> RAN = new ArrayList<>();
    static final class Wand extends Item { Wand(Properties p) { super(p); } }
    static final class Chart extends Item { Chart(Properties p) { super(p); } }
    static final class Radio extends Item { Radio(Properties p) { super(p); }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { if (p instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new Stations(STATIONS)); return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), level.isClientSide); } }
    static final class Dial extends Block { static final IntegerProperty VALUE = IntegerProperty.create("value", 0, 150);
        final Slot slot = new Slot(); static final class Slot { private net.minecraft.core.Direction side = net.minecraft.core.Direction.DOWN; Slot from(net.minecraft.core.Direction d) { side = d; return this; } boolean at(BlockHitResult h) { return side == h.getDirection(); } } // (it remembers from where it was clicked, and is asked in the next line)
        Dial(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(VALUE, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(VALUE); } }
    static final DeferredItem<Wand> WAND = OtherMod.ITEMS.registerItem("wand", Wand::new);
    static final DeferredItem<Chart> CHART = OtherMod.ITEMS.registerItem("chart", Chart::new);
    /** (stage 3990) A spell to hold: the server's half of the click only waits, and a player's own side tells it which way he looks. It opens nothing and says nothing. */
    /** A message whose making looks through the player's camera, as no server can, and that takes its words from pieces of code in a list. */
    static final class Chant implements CustomPacketPayload {
        static final Type<Chant> TYPE = OtherModSends.type("chant"); static final StreamCodec<RegistryFriendlyByteBuf, Chant> CODEC = StreamCodec.of((b, m) -> { b.writeUtf(m.words); b.writeFloat(m.pitch); }, Chant::new); private final String words; private final float pitch;
        Chant(Choir by) { words = by.all; pitch = net.minecraft.client.Minecraft.getInstance().cameraEntity.getXRot(); } private Chant(RegistryFriendlyByteBuf b) { words = b.readUtf(); pitch = b.readFloat(); }
        static void handle(Chant m, IPayloadContext ctx) { LISTENS.hears("chant " + m.words + (Math.abs(m.pitch - ctx.player().getXRot()) < 0.1 ? " the way he looks" : " another way")); } @Override public Type<Chant> type() { return TYPE; } }
    interface Voice { String sings(int verse); }
    static final class Choir { final String all; Choir(java.util.List<Voice> of) { StringBuilder b = new StringBuilder(); for (Voice v : of) b.append(v.sings(b.length())); all = b.toString(); } }
    static final DeferredItem<Item> CHANT = OtherMod.ITEMS.registerItem("chant", p -> new Item(p) { @Override public InteractionResultHolder<ItemStack> use(Level level, Player who, InteractionHand hand) { if (!(who instanceof ServerPlayer)) OtherModClient.chants(); return InteractionResultHolder.pass(who.getItemInHand(hand)); } });
    static final DeferredItem<Radio> RADIO = OtherMod.ITEMS.registerItem("radio", Radio::new);
    static final DeferredBlock<Dial> DIAL = OtherMod.BLOCKS.registerBlock("dial", Dial::new, BlockBehaviour.Properties.of().strength(1f));
    static final DeferredItem<BlockItem> DIAL_ITEM = OtherMod.ITEMS.registerSimpleBlockItem("dial", DIAL);

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) { return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OtherMod.ID, name)); }

    /** A notch of the wheel with the wand in hand: a plain class, as some mods' messages are. */
    static final class Turn implements CustomPacketPayload {
        static final Type<Turn> TYPE = OtherModSends.type("turn"); static final StreamCodec<RegistryFriendlyByteBuf, Turn> CODEC = StreamCodec.of((b, m) -> b.writeVarInt(m.by), b -> new Turn(b.readVarInt()));
        private final int by; Turn(int by) { this.by = by; }
        void handle(IPayloadContext ctx) { ctx.enqueueWork(() -> { RAN.add("turn"); ItemStack st = ctx.player().getMainHandItem(); if (!(st.getItem() instanceof Wand)) return; var was = st.get(DataComponents.CUSTOM_MODEL_DATA); st.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData((was == null ? 0 : was.value()) + by)); }); }
        @Override public Type<Turn> type() { return TYPE; } }
    /** The dial's value box, closed: where, what, with which hand and on which spot of it. */
    record SetDial(BlockPos pos, int value, InteractionHand hand, BlockHitResult hit) implements CustomPacketPayload {
        static final Type<SetDial> TYPE = OtherModSends.type("set_dial"); static final StreamCodec<RegistryFriendlyByteBuf, SetDial> CODEC = StreamCodec.of((b, m) -> { b.writeBlockPos(m.pos); b.writeVarInt(m.value); b.writeEnum(m.hand); b.writeBlockHitResult(m.hit); }, b -> new SetDial(b.readBlockPos(), b.readVarInt(), b.readEnum(InteractionHand.class), b.readBlockHitResult()));
        static void handle(SetDial m, IPayloadContext ctx) { RAN.add("set_dial"); Player p = ctx.player(); BlockState s = p.level().getBlockState(m.pos); if (s.getBlock() instanceof Dial && p.canInteractWithBlock(m.pos, 1) && m.value >= 0 && m.value <= 150) p.level().setBlockAndUpdate(m.pos, s.setValue(Dial.VALUE, m.value)); }
        @Override public Type<SetDial> type() { return TYPE; } }
    record Station(UUID id, String name) {}
    static final List<Station> STATIONS = List.of(new Station(new UUID(71, 1), "Home Base"), new Station(new UUID(71, 2), "Quarry"));
    record Stations(List<Station> all) implements CustomPacketPayload {
        static final Type<Stations> TYPE = OtherModSends.type("stations"); static final StreamCodec<RegistryFriendlyByteBuf, Stations> CODEC = StreamCodec.<RegistryFriendlyByteBuf, Station, UUID, String>composite(UUIDUtil.STREAM_CODEC, Station::id, ByteBufCodecs.STRING_UTF8, Station::name, Station::new).apply(ByteBufCodecs.list()).map(Stations::new, Stations::all);
        @Override public Type<Stations> type() { return TYPE; } }
    record Tune(UUID station) implements CustomPacketPayload {
        static final Type<Tune> TYPE = OtherModSends.type("tune"); static final StreamCodec<RegistryFriendlyByteBuf, Tune> CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Tune::station, Tune::new);
        static void handle(Tune m, IPayloadContext ctx) { RAN.add("tune"); ItemStack st = ctx.player().getMainHandItem(); if (st.getItem() instanceof Radio) for (Station s : STATIONS) if (s.id.equals(m.station)) st.set(DataComponents.CUSTOM_NAME, Component.literal(s.name)); }
        @Override public Type<Tune> type() { return TYPE; } }
    /** The chart's key: the block looked at goes on it. Its server side asks nothing of the place. */
    record Mark(BlockPos place) implements CustomPacketPayload {
        static final Type<Mark> TYPE = OtherModSends.type("mark"); static final StreamCodec<RegistryFriendlyByteBuf, Mark> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Mark::place, Mark::new);
        static void handle(Mark m, IPayloadContext ctx) { RAN.add("mark"); ItemStack st = ctx.player().getMainHandItem(); if (st.getItem() instanceof Chart) st.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(ctx.player().level().dimension(), m.place)), false)); }
        @Override public Type<Mark> type() { return TYPE; } }

    /** Worn things, as the mods that add rings and belts do it: a window of their own that a key opens, what the cursor held kept on it. */
    static final java.util.Map<UUID, net.minecraft.world.SimpleContainer> BELTS = new java.util.HashMap<>();
    static final DeferredItem<Item> CHARM = OtherMod.ITEMS.registerSimpleItem("charm");
    static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<BeltMenu>> BELT_MENU = OtherMod.MENUS.register("belt", () -> new net.minecraft.world.inventory.MenuType<>(BeltMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    /** Its two halves, picked by the side as it loads, as many mods do: only a player's own opens the belt, by a sender it makes the first time. */
    static class Half { Sender sender; void open(ItemStack held) { throw new IllegalStateException("a player's half on a server"); } Sender sender() { if (sender == null) sender = new Sender(this); return sender; } }
    static final class Sender { final Half of; Sender(Half of) { this.of = of; } void send(ItemStack held) { of.open(held); } }
    static Half half = half(); private static Half half() { return new Half(); }
    static { if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) half = new OtherModClient.PlayerHalf(); else half = new Half(); }
    static class BeltMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
        BeltMenu(int id, net.minecraft.world.entity.player.Inventory inv) { this(BELT_MENU.get(), id, inv); }
        BeltMenu(net.minecraft.world.inventory.MenuType<?> type, int id, net.minecraft.world.entity.player.Inventory inv) { super(type, id);
            addSlot(new net.minecraft.world.inventory.Slot(BELTS.computeIfAbsent(inv.player.getUUID(), k -> new net.minecraft.world.SimpleContainer(1)), 0, 20, 20) { @Override public boolean mayPlace(ItemStack s) { return s.is(CHARM.get()); } });
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new net.minecraft.world.inventory.Slot(inv, c, 8 + c * 18, 142)); }
        @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
        @Override public boolean stillValid(Player p) { return true; }
    }
    /** A window no list of screens names: which one draws it is only told by what that screen is made of. */
    static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<SatchelMenu>> SATCHEL_MENU = OtherMod.MENUS.register("satchel", () -> new net.minecraft.world.inventory.MenuType<>(SatchelMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final class SatchelMenu extends BeltMenu { SatchelMenu(int id, net.minecraft.world.entity.player.Inventory inv) { super(SATCHEL_MENU.get(), id, inv); } }
    /** A locker whose screen has much to work out for each slot at every drawing, as a big mod's chests have. */
    static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<LockerMenu>> LOCKER_MENU = OtherMod.MENUS.register("locker", () -> new net.minecraft.world.inventory.MenuType<>(LockerMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    static final class LockerMenu extends BeltMenu { LockerMenu(int id, net.minecraft.world.entity.player.Inventory inv) { super(LOCKER_MENU.get(), id, inv); } int getRow(int slot) { return containerId + slot; } }
    /** Three things to hold: the satchel; a till, whose server opens the game's own chest and then says what's to stand in its place; an almanac, which only a player's own game opens. */
    static class Held extends Item { final int kind; Held(Properties p, int kind) { super(p); this.kind = kind; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            if (kind == 2 && level.isClientSide) OtherModClient.almanac();
            if (kind == 5 && p instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new Gauge(p.blockPosition().east(2)));
            if (kind == 4 && p instanceof ServerPlayer) p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new LockerMenu(id, inv), Component.literal("Locker")));
            if (kind == 1 && p instanceof ServerPlayer sp) p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new SatchelMenu(id, inv), Component.literal("Satchel")));
            if (kind == 0 && p instanceof ServerPlayer sp) { var box = new net.minecraft.world.SimpleContainer(27); box.setItem(0, new ItemStack(net.minecraft.world.item.Items.EMERALD)); sp.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> net.minecraft.world.inventory.ChestMenu.threeRows(id, inv, box), Component.literal("Till"))); PacketDistributor.sendToPlayer(sp, new Till(sp.containerMenu.containerId, 40)); }
            return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), level.isClientSide); } }
    static final DeferredItem<Held> TILL = OtherMod.ITEMS.registerItem("till", p -> new Held(p, 0)), SATCHEL = OtherMod.ITEMS.registerItem("satchel", p -> new Held(p, 1)), LOCKER = OtherMod.ITEMS.registerItem("locker", p -> new Held(p, 4)), GAUGE = OtherMod.ITEMS.registerItem("gauge", p -> new Held(p, 5) { /** What it says hangs on the land, which it has the server look up: whoever asks waits for that. */ @Override public Component getName(ItemStack s) { var all = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); if (all != null && Thread.currentThread().getName().equals("claude-client")) all.executeBlocking(() -> { var l = all.overworld(); l.getBlockState(BlockPos.ZERO); l.getBlockEntity(BlockPos.ZERO); }); return super.getName(s); } }), ALMANAC = OtherMod.ITEMS.registerItem("almanac", p -> new Held(p, 2)), PAGER = OtherMod.ITEMS.registerItem("pager", p -> new Held(p, 3) {
        /** Sent only to who has said, as a player's game does when it joins, that it knows this message. */
        @Override public void inventoryTick(ItemStack st, Level level, net.minecraft.world.entity.Entity e, int slot, boolean held) { if (e instanceof net.minecraft.server.level.ServerPlayer p && p.tickCount % 5 == 0 && p.connection.hasChannel(Errand.TYPE)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new Errand("Fetch two lanterns")); } });
    /** (stage 3554) A winch: the right button down on it takes hold of its handle, the mouse draws it, and its server hears how far as the button comes up. All of that is in a player's own game. */
    static final DeferredBlock<Block> WINCH = OtherMod.BLOCKS.register("winch", () -> new Block(BlockBehaviour.Properties.of().strength(2f)) { @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState s, Level l, BlockPos at, Player p, BlockHitResult hit) { if (l.isClientSide && p.isLocalPlayer()) OtherModClient.WINCH.grips(at); return net.minecraft.world.InteractionResult.CONSUME; } });
    /** (stage 3554) A helm: only a player's side takes the click on it. That reads out of the block's insides how far it's drawn round, which follows how far it stands from tick to tick; and as those are told, they ask that side whether he has hold of it: a class no server can load. */
    static final class HelmBlock extends Block implements net.minecraft.world.level.block.EntityBlock { /** (stage 3221) Only its rim is to hold on to, a strip of its side: it asks where his crosshair is. */ final boolean rim; final Lay lay = new Lay(); HelmBlock(boolean rim) { super(BlockBehaviour.Properties.of().strength(2f)); this.rim = rim; }
        @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new HelmEntity(p, s); }
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState s, Level l, BlockPos at, Player p, BlockHitResult hit) { if (!l.isClientSide) return net.minecraft.world.InteractionResult.PASS; return java.util.Optional.ofNullable((HelmEntity) l.getBlockEntity(at)).map(in -> { if (p.isLocalPlayer() && (!rim || OtherModClient.Helms.rim(at, lay))) OtherModClient.Helms.GRIP.grips(l, in); else if (rim) return null; return net.minecraft.world.InteractionResult.SUCCESS; }).orElse(net.minecraft.world.InteractionResult.PASS); }
        @Override public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l, BlockState s, net.minecraft.world.level.block.entity.BlockEntityType<T> t) { return l.isClientSide ? (in, at, is, of) -> ((HelmEntity) of).follows() : null; } }
    /** (stage 3554) How what it stands on lies: a player's game is told that once, and it goes on from there. */
    static final class Lay { final org.joml.Vector3d at = new org.joml.Vector3d(), spare = new org.joml.Vector3d(); private final org.joml.Quaterniond turn = new org.joml.Quaterniond(); org.joml.Quaterniondc getTurn() { return turn; } net.minecraft.world.phys.Vec3 transformPositionInverse(net.minecraft.world.phys.Vec3 v) { return v.subtract(at.x, at.y, at.z); } }
    record Lies(Lay lay) implements CustomPacketPayload { static final Type<Lies> TYPE = OtherModSends.type("lies"); static final StreamCodec<RegistryFriendlyByteBuf, Lies> CODEC = StreamCodec.of((b, m) -> b.writeDouble(m.lay.at.y), b -> { Lay to = new Lay(); to.at.y = b.readDouble(); return new Lies(to); }); @Override public Type<Lies> type() { return TYPE; } }
    static final class HelmEntity extends net.minecraft.world.level.block.entity.BlockEntity { float turned, was, drawn; /** No player's game is told of this. */ int worn; HelmEntity(BlockPos p, BlockState s) { super(HELM_ENTITY.get(), p, s); } float convert(float by) { return worn - by; } void follows() { was = drawn; drawn += (turned - drawn) / 4; }
        @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider all) { super.saveAdditional(t, all); t.putFloat("turned", turned); }
        @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider all) { super.loadAdditional(t, all); read(t, false); }
        @Override public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider all) { return saveCustomOnly(all); }
        @Override public void handleUpdateTag(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider all) { read(t, true); }
        private void read(net.minecraft.nbt.CompoundTag t, boolean shown) { if (!shown || !OtherModClient.Helms.GRIP.holds(getBlockPos())) turned = t.getFloat("turned"); } }
    static final DeferredBlock<Block> HELM = OtherMod.BLOCKS.register("helm", () -> new HelmBlock(false)), RIM = OtherMod.BLOCKS.register("rim", () -> new HelmBlock(true));
    static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<HelmEntity>> HELM_ENTITY = OtherMod.SHOWS.register("helm", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(HelmEntity::new, HELM.get(), RIM.get()).build(null));
    record Errand(String line) implements CustomPacketPayload { static final Type<Errand> TYPE = OtherModSends.type("errand"); static final StreamCodec<RegistryFriendlyByteBuf, Errand> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Errand::line, Errand::new); @Override public Type<Errand> type() { return TYPE; } }
    /** Where to look: what stands there his client reads for itself. */
    record Gauge(BlockPos at) implements CustomPacketPayload { static final Type<Gauge> TYPE = OtherModSends.type("gauge"); static final StreamCodec<RegistryFriendlyByteBuf, Gauge> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Gauge::at, Gauge::new); @Override public Type<Gauge> type() { return TYPE; } }
    record Far(BlockPos at) implements CustomPacketPayload { static final Type<Far> TYPE = OtherModSends.type("far"); static final StreamCodec<RegistryFriendlyByteBuf, Far> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Far::at, Far::new); @Override public Type<Far> type() { return TYPE; } }
    record Till(int window, int coins) implements CustomPacketPayload { static final Type<Till> TYPE = OtherModSends.type("till"); static final StreamCodec<RegistryFriendlyByteBuf, Till> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Till::window, ByteBufCodecs.VAR_INT, Till::coins, Till::new); @Override public Type<Till> type() { return TYPE; } }
    /** Its file has no answer: that only comes in as the class is loaded (WornMixin), as some mods' own libraries do it. */
    /** A library's way to send, made as the server starts: the server's own, and what's in it is a client's to do. */ interface Bus { void send(CustomPacketPayload m); } static final Bus BUS = m -> PacketDistributor.sendToServer(m);
    /** What the mod keeps on each player (KeepsMixin): its own copy at the client, the one that counts at the server. */ public interface Keeps { boolean othermod$isKept(); void items$setKept(boolean on); } public static void wrote(boolean on) { RAN.add("kept " + on); }
    /** Whether its debug picture is up: a server has the class and can't run it, for what it names. */ private static final class Debug { static boolean isOpen() { return old(net.minecraft.client.Minecraft.getInstance().level); } private static boolean old(Level l) { return l != null && l.getGameTime() < 0; } }
    public static final class Worn { static boolean isDebugged() { return Debug.isOpen(); } public static String getPlace() { throw new IllegalStateException("not put in yet"); } static List<String> getRan() { return RAN; } static List<Tray> getTrays() { return TRAYS; } static java.util.Map<String, Integer> getPrices() { return PRICES; } static ItemStack getPrize() { return PRIZE; } static int[] getStock() { return STOCK; } }
    /** The server's own, each there for the asking. */ static final java.util.Map<String, Integer> PRICES = new java.util.HashMap<>(java.util.Map.of("charm", 4)); static final ItemStack PRIZE = new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3); static final int[] STOCK = {5, 6}; static final java.util.Set<String> BANNED = new java.util.TreeSet<>(java.util.Set.of("tnt")); static final List<String> QUEUE = new ArrayList<>(List.of("b", "a")); static final Integer[] LIMITS = {7, 8}; static final List<List<String>> TIERS = List.of(new ArrayList<>(List.of("wood"))); static final java.util.concurrent.atomic.AtomicInteger NEXT = new java.util.concurrent.atomic.AtomicInteger(3);
    static String kept() { return PRICES + " " + PRIZE + " " + java.util.Arrays.toString(STOCK) + " " + BANNED + " " + QUEUE + " " + java.util.Arrays.toString(LIMITS) + " " + TIERS + " " + NEXT; }
    /** Things of the server's a client's code gets hold of: looked at, never changed. */
    public static class Tray { public final List<String> on; public Tray(List<String> on) { this.on = on; } public void put(String s) { on.add(s); } }
    public static final class Box { public final Tray in; public Box(Tray in) { this.in = in; } }
    /** Made by the client, but it fetches the server's own by itself. */ public static final class Finder { public final Tray found = fetch(); private static Tray fetch() { return TRAYS.get(1); } }
    static final List<Tray> TRAYS = List.of(new Tray(RAN), new Tray(RAN), new Tray(RAN));
    /** Who hears of a deal: the till, or a stall on wheels, half made for a mod that isn't here. */
    interface Listens { void hears(String deal); }
    static final class Hears implements Listens { @Override public void hears(String deal) { RAN.add(deal); } } private static final Listens LISTENS = new Hears();
    abstract static class OnWheels implements Listens { @Override public void hears(String deal) { settle(deal); } abstract void settle(String deal); }
    /** What a player has set for himself; it's in his own game's file. */
    static final class Wishes { String look = ""; } static final Wishes WISHES = new Wishes();
    record Deal(String what, int which) implements CustomPacketPayload { static final Type<Deal> TYPE = OtherModSends.type("deal"); static final StreamCodec<RegistryFriendlyByteBuf, Deal> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Deal::what, ByteBufCodecs.VAR_INT, Deal::which, Deal::new);
        static void handle(Deal m, IPayloadContext ctx) { LISTENS.hears(m.what + " " + m.which); if (m.what.startsWith("keep") && ctx.player() instanceof Keeps k) k.items$setKept(m.what.equals("keep")); } @Override public Type<Deal> type() { return TYPE; } }
    /** How far a helm is turned: nothing in what its server does with it is a riddle, in a jar neither. */
    record Helm(int which) implements CustomPacketPayload { static final Type<Helm> TYPE = OtherModSends.type("helm"); static final StreamCodec<RegistryFriendlyByteBuf, Helm> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Helm::which, Helm::new);
        static void handle(Helm m, IPayloadContext ctx) { LISTENS.hears("helm " + m.which); } @Override public Type<Helm> type() { return TYPE; } }
    record OpenBelt(ItemStack carried) implements CustomPacketPayload {
        static final Type<OpenBelt> TYPE = OtherModSends.type("open_belt"); static final StreamCodec<RegistryFriendlyByteBuf, OpenBelt> CODEC = StreamCodec.composite(ItemStack.OPTIONAL_STREAM_CODEC, OpenBelt::carried, OpenBelt::new);
        static void handle(OpenBelt m, IPayloadContext ctx) { RAN.add("open_belt"); Player p = ctx.player(); ItemStack had = p.isCreative() ? m.carried : p.containerMenu.getCarried(); p.containerMenu.setCarried(ItemStack.EMPTY); open(p, had); }
        private static void open(Player p, ItemStack held) { p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, pl) -> new BeltMenu(id, inv), Component.literal("Belt"))); if (!held.isEmpty()) p.containerMenu.setCarried(held); }
        @Override public Type<OpenBelt> type() { return TYPE; } }
    /** Things a player keeps the button down on: a lance that charges till it's let go, and a sprayer that puffs with every click. Each keeps its count on itself. */
    static final class Lance extends Item { Lance(Properties p) { super(p); }
        @Override public int getUseDuration(ItemStack st, net.minecraft.world.entity.LivingEntity e) { return 72000; }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { p.startUsingItem(hand); return InteractionResultHolder.consume(p.getItemInHand(hand)); }
        @Override public void releaseUsing(ItemStack st, Level level, net.minecraft.world.entity.LivingEntity e, int left) { st.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(getUseDuration(st, e) - left)); } }
    static final class Sprayer extends Item { Sprayer(Properties p) { super(p); }
        @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { ItemStack st = p.getItemInHand(hand); var was = st.get(DataComponents.CUSTOM_MODEL_DATA); st.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(was == null ? 1 : was.value() + 1)); return InteractionResultHolder.success(st); } }
    static final DeferredItem<Lance> LANCE = OtherMod.ITEMS.registerItem("lance", Lance::new);
    static final DeferredItem<Sprayer> SPRAYER = OtherMod.ITEMS.registerItem("sprayer", Sprayer::new);
    /** A craft that goes only while its rider's client says the key is down: 0.1 a tick for the 6 ticks after each word of it. */
    static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Craft>> CRAFT = OtherMod.MOBS.register("craft", () -> net.minecraft.world.entity.EntityType.Builder.<Craft>of(Craft::new, net.minecraft.world.entity.MobCategory.MISC).sized(1.4f, 0.6f).build("craft"));
    static final class Craft extends net.minecraft.world.entity.Entity { private int left, way;
        Craft(net.minecraft.world.entity.EntityType<?> t, Level l) { super(t, l); }
        @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {}
        @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {} @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {}
        @Override public boolean isPickable() { return true; }
        void drive(int keys) { left = 6; way = keys == 1 ? 1 : keys == 2 ? -1 : 0; }
        @Override public void tick() { super.tick(); if (!level().isClientSide && left > 0) { left--; setPos(getX() + 0.1 * way, getY(), getZ()); } } }
    record Drive(int craftId, byte keys) implements CustomPacketPayload {
        static final Type<Drive> TYPE = OtherModSends.type("drive"); static final StreamCodec<RegistryFriendlyByteBuf, Drive> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Drive::craftId, ByteBufCodecs.BYTE, Drive::keys, Drive::new);
        static void handle(Drive m, IPayloadContext ctx) { RAN.add("drive"); if (ctx.player().getVehicle() instanceof Craft c && c.getId() == m.craftId) c.drive(m.keys); }
        @Override public Type<Drive> type() { return TYPE; } }

    /** Folk and a book whose click only puts a screen up on the client: the server sends "open this one" and calls the click a FAIL (as many a mod's townsfolk do), or a success that changes nothing. */
    enum Desk { CLERK, PORTER }
    static class Clerk extends net.minecraft.world.entity.PathfinderMob { Clerk(net.minecraft.world.entity.EntityType<? extends Clerk> t, Level l) { super(t, l); } Desk desk() { return Desk.CLERK; }
        @Override protected net.minecraft.world.InteractionResult mobInteract(Player p, InteractionHand hand) { if (hand == InteractionHand.OFF_HAND) return net.minecraft.world.InteractionResult.PASS; if (p instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new OpenDesk(desk(), getId())); return net.minecraft.world.InteractionResult.FAIL; } }
    static final class Porter extends Clerk { Porter(net.minecraft.world.entity.EntityType<? extends Porter> t, Level l) { super(t, l); } @Override Desk desk() { return Desk.PORTER; } }
    static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Clerk>> CLERK = OtherMod.MOBS.register("clerk", () -> net.minecraft.world.entity.EntityType.Builder.<Clerk>of(Clerk::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.6f, 1.9f).build("clerk"));
    static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Porter>> PORTER = OtherMod.MOBS.register("porter", () -> net.minecraft.world.entity.EntityType.Builder.<Porter>of(Porter::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.6f, 1.9f).build("porter"));
    /** (stage 3378) A seat on something bigger, as a mod's wagon has it: that goes by the keys of whoever sits in it, nobody counts as steering it, and the seat itself never turns. */
    static final class Seat extends net.minecraft.world.entity.Entity { private float course; Seat(net.minecraft.world.entity.EntityType<? extends Seat> t, Level l) { super(t, l); }
        @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {} @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {} @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag t) {} @Override public boolean isPickable() { return true; } @Override public float maxUpStep() { return 1; }
        @Override public net.minecraft.world.InteractionResult interact(Player p, InteractionHand hand) { return p.startRiding(this) ? net.minecraft.world.InteractionResult.CONSUME : net.minecraft.world.InteractionResult.PASS; }
        @Override public void tick() { super.tick(); if (level().isClientSide) return; boolean on = getFirstPassenger() instanceof Player p && p.zza > 0; if (getFirstPassenger() instanceof Player p) course -= Math.signum(p.xxa) * 4; var v = on ? net.minecraft.world.phys.Vec3.directionFromRotation(0, course).scale(0.2) : net.minecraft.world.phys.Vec3.ZERO; move(net.minecraft.world.entity.MoverType.SELF, v.add(0, -0.3, 0)); } }
    static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Seat>> SEAT = OtherMod.MOBS.register("wagon_seat", () -> net.minecraft.world.entity.EntityType.Builder.<Seat>of(Seat::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.9f, 0.5f).build("wagon_seat"));
    static void folk(net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) { e.put(CLERK.get(), net.minecraft.world.entity.Mob.createMobAttributes().build()); e.put(PORTER.get(), net.minecraft.world.entity.Mob.createMobAttributes().build()); }
    static final class Ledger extends Block { Ledger(Properties p) { super(p); }
        @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState s, Level level, BlockPos at, Player p, BlockHitResult hit) { if (p instanceof ServerPlayer sp) { RAN.add("open_ledger"); PacketDistributor.sendToPlayer(sp, new OpenLedger(at)); } return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide); } }
    static final DeferredBlock<Ledger> LEDGER = OtherMod.BLOCKS.registerBlock("ledger", Ledger::new, BlockBehaviour.Properties.of().strength(1f));
    record OpenDesk(Desk desk, int mobId) implements CustomPacketPayload {
        static final Type<OpenDesk> TYPE = OtherModSends.type("open_desk"); static final StreamCodec<RegistryFriendlyByteBuf, OpenDesk> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.map(i -> Desk.values()[i], Desk::ordinal), OpenDesk::desk, ByteBufCodecs.VAR_INT, OpenDesk::mobId, OpenDesk::new);
        @Override public Type<OpenDesk> type() { return TYPE; } }
    record OpenLedger(BlockPos at) implements CustomPacketPayload {
        static final Type<OpenLedger> TYPE = OtherModSends.type("open_ledger"); static final StreamCodec<RegistryFriendlyByteBuf, OpenLedger> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, OpenLedger::at, OpenLedger::new);
        @Override public Type<OpenLedger> type() { return TYPE; } }
    /** Signed at the clerk's desk: yes or no, and a name that may be left out. */
    record Sign(boolean signed, java.util.Optional<String> name) implements CustomPacketPayload {
        static final Type<Sign> TYPE = OtherModSends.type("sign"); static final StreamCodec<RegistryFriendlyByteBuf, Sign> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Sign::signed, ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), Sign::name, Sign::new);
        static void handle(Sign m, IPayloadContext ctx) { RAN.add("sign"); PacketDistributor.sendToPlayer((ServerPlayer) ctx.player(), new SignedUp(m.signed)); if (m.signed) for (Clerk k : ctx.player().level().getEntitiesOfClass(Clerk.class, ctx.player().getBoundingBox().inflate(8))) if (k.desk() == Desk.CLERK) m.name.filter(n -> !n.isBlank()).ifPresent(n -> k.setCustomName(Component.literal(n))); }
        @Override public Type<Sign> type() { return TYPE; } }
    /** What the clerk's mod sends besides: her answer to a signature, somebody else's seal on it whenever that comes, and a beat it sends every client all day. */
    record SignedUp(boolean signed) implements CustomPacketPayload { static final Type<SignedUp> TYPE = OtherModSends.type("signed_up"); static final StreamCodec<RegistryFriendlyByteBuf, SignedUp> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, SignedUp::signed, SignedUp::new); @Override public Type<SignedUp> type() { return TYPE; } }
    record Sealed(String by) implements CustomPacketPayload { static final Type<Sealed> TYPE = OtherModSends.type("sealed"); static final StreamCodec<RegistryFriendlyByteBuf, Sealed> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Sealed::by, Sealed::new); @Override public Type<Sealed> type() { return TYPE; } }
    /** What it sends once, as he joins, and its client half is busy with for a quarter of a second. */ record Digest(int pages) implements CustomPacketPayload { static final Type<Digest> TYPE = OtherModSends.type("digest"); static final StreamCodec<RegistryFriendlyByteBuf, Digest> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Digest::pages, Digest::new); @Override public Type<Digest> type() { return TYPE; } }
    /** What a town pays today, in percent (stage 3985). */ record Rate(int percent) implements CustomPacketPayload { static final Type<Rate> TYPE = OtherModSends.type("rate"); static final StreamCodec<RegistryFriendlyByteBuf, Rate> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Rate::percent, Rate::new); @Override public Type<Rate> type() { return TYPE; } }
    record Omen(String sign) implements CustomPacketPayload { static final Type<Omen> TYPE = OtherModSends.type("omen"); static final StreamCodec<RegistryFriendlyByteBuf, Omen> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Omen::sign, Omen::new); @Override public Type<Omen> type() { return TYPE; } }
    record Walks(String key, OtherBus.Kind kind, String value) implements CustomPacketPayload { static final Type<Walks> TYPE = OtherModSends.type("walks"); static final StreamCodec<RegistryFriendlyByteBuf, Walks> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Walks::key, ByteBufCodecs.VAR_INT.map(i -> OtherBus.Kind.values()[i], Enum::ordinal), Walks::kind, ByteBufCodecs.STRING_UTF8, Walks::value, Walks::new);
        static void handle(Walks m, IPayloadContext ctx) { RAN.add(m.key + " " + m.kind + " " + m.value); } @Override public Type<Walks> type() { return TYPE; } }
    record Hello(int nth) implements CustomPacketPayload { static final Type<Hello> TYPE = OtherModSends.type("hello"); static final StreamCodec<RegistryFriendlyByteBuf, Hello> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Hello::nth, Hello::new); @Override public Type<Hello> type() { return TYPE; } }
    record Hum(int beat) implements CustomPacketPayload { static final Type<Hum> TYPE = OtherModSends.type("hum"); static final StreamCodec<RegistryFriendlyByteBuf, Hum> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Hum::beat, Hum::new); @Override public Type<Hum> type() { return TYPE; } }
    record Carry(int bagCount) implements CustomPacketPayload {
        static final Type<Carry> TYPE = OtherModSends.type("carry"); static final StreamCodec<RegistryFriendlyByteBuf, Carry> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Carry::bagCount, Carry::new);
        static void handle(Carry m, IPayloadContext ctx) { RAN.add("carry"); for (Porter k : ctx.player().level().getEntitiesOfClass(Porter.class, ctx.player().getBoundingBox().inflate(8))) k.setCustomName(Component.literal(m.bagCount + " bags")); }
        @Override public Type<Carry> type() { return TYPE; } }
    record Write(BlockPos at, String line) implements CustomPacketPayload {
        static final Type<Write> TYPE = OtherModSends.type("write"); static final StreamCodec<RegistryFriendlyByteBuf, Write> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Write::at, ByteBufCodecs.STRING_UTF8, Write::line, Write::new);
        static void handle(Write m, IPayloadContext ctx) { if (ctx.player().level().getBlockState(m.at).getBlock() instanceof Ledger) RAN.add("write " + m.line); }
        @Override public Type<Write> type() { return TYPE; } }

    // (never his to send)
    record SetRule(boolean on) implements CustomPacketPayload {
        static final Type<SetRule> TYPE = OtherModSends.type("set_rule"); static final StreamCodec<RegistryFriendlyByteBuf, SetRule> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, SetRule::on, SetRule::new);
        static void handle(SetRule m, IPayloadContext ctx) { RAN.add("set_rule"); if (ctx.player().hasPermissions(2)) ctx.player().getServer().setFlightAllowed(m.on); }
        @Override public Type<SetRule> type() { return TYPE; } }
    record SetSpeed(int speed) implements CustomPacketPayload {
        static final Type<SetSpeed> TYPE = OtherModSends.type("set_speed"); static final StreamCodec<RegistryFriendlyByteBuf, SetSpeed> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SetSpeed::speed, SetSpeed::new);
        static void handle(SetSpeed m, IPayloadContext ctx) { RAN.add("set_speed"); var server = ctx.player().getServer(); server.getGameRules().getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(m.speed, server); }
        @Override public Type<SetSpeed> type() { return TYPE; } }
    record Grant(ItemStack what) implements CustomPacketPayload {
        static final Type<Grant> TYPE = OtherModSends.type("grant"); static final StreamCodec<RegistryFriendlyByteBuf, Grant> CODEC = StreamCodec.composite(ItemStack.STREAM_CODEC, Grant::what, Grant::new);
        static void handle(Grant m, IPayloadContext ctx) { RAN.add("grant"); ctx.player().getInventory().add(m.what.copy()); }
        @Override public Type<Grant> type() { return TYPE; } }
    /** What a look-up costs, in levels, and what a day's work gives. */
    record LookUp(String what, int price) implements CustomPacketPayload { static final Type<LookUp> TYPE = OtherModSends.type("search"); static final StreamCodec<RegistryFriendlyByteBuf, LookUp> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, LookUp::what, ByteBufCodecs.VAR_INT, LookUp::price, LookUp::new);
        static void handle(LookUp m, IPayloadContext ctx) { RAN.add("look up " + m.what + " " + m.price); int price = m.price; if (price > 0) ctx.player().giveExperienceLevels(-price); } @Override public Type<LookUp> type() { return TYPE; } }
    record Wage(int levels) implements CustomPacketPayload { static final Type<Wage> TYPE = OtherModSends.type("wage"); static final StreamCodec<RegistryFriendlyByteBuf, Wage> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Wage::levels, Wage::new);
        static void handle(Wage m, IPayloadContext ctx) { RAN.add("wage"); ctx.player().giveExperienceLevels(m.levels); } @Override public Type<Wage> type() { return TYPE; } }
    /** What winds something up. The one there is has how it's done from a parent, and that knows nothing of this. */
    interface Winds { void winds(int turns); }
    private static abstract class Drum { int turned; public void winds(int turns) { turned += turns; } }
    private static final class Crane extends Drum implements Winds {}
    private static final Winds crane = new Crane();
    record Winch(int turns) implements CustomPacketPayload {
        static final Type<Winch> TYPE = OtherModSends.type("winch"); static final StreamCodec<RegistryFriendlyByteBuf, Winch> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Winch::turns, Winch::new);
        static void handle(Winch m, IPayloadContext ctx) { RAN.add("winch"); crane.winds(m.turns); }
        @Override public Type<Winch> type() { return TYPE; } }
    record Jump(int up) implements CustomPacketPayload {
        static final Type<Jump> TYPE = OtherModSends.type("jump"); static final StreamCodec<RegistryFriendlyByteBuf, Jump> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Jump::up, Jump::new);
        static void handle(Jump m, IPayloadContext ctx) { RAN.add("jump"); Player p = ctx.player(); p.teleportTo(p.getX(), p.getY() + m.up, p.getZ()); }
        @Override public Type<Jump> type() { return TYPE; } }

    static void register(PayloadRegistrar r) { OtherModQuests.register(r); OtherBus.fill(true);
        r.playToServer(Turn.TYPE, Turn.CODEC, Turn::handle); r.playToServer(SetDial.TYPE, SetDial.CODEC, SetDial::handle); r.playToServer(Tune.TYPE, Tune.CODEC, Tune::handle); r.playToServer(Mark.TYPE, Mark.CODEC, Mark::handle); r.playToServer(OpenBelt.TYPE, OpenBelt.CODEC, OpenBelt::handle); r.playToServer(Drive.TYPE, Drive.CODEC, Drive::handle);
        r.playToServer(Sign.TYPE, Sign.CODEC, Sign::handle); r.playToServer(Carry.TYPE, Carry.CODEC, Carry::handle); r.playToServer(Write.TYPE, Write.CODEC, Write::handle); r.playToServer(Deal.TYPE, Deal.CODEC, Deal::handle); r.playToServer(Chant.TYPE, Chant.CODEC, Chant::handle); r.playToServer(Helm.TYPE, Helm.CODEC, Helm::handle); r.playToClient(Errand.TYPE, Errand.CODEC, (m, ctx) -> {}); r.playToClient(Lies.TYPE, Lies.CODEC, (m, ctx) -> {}); r.playToClient(Till.TYPE, Till.CODEC, (m, ctx) -> {});
        r.playToServer(SetRule.TYPE, SetRule.CODEC, SetRule::handle); r.playToServer(SetSpeed.TYPE, SetSpeed.CODEC, SetSpeed::handle); r.playToServer(Grant.TYPE, Grant.CODEC, Grant::handle); r.playToServer(Jump.TYPE, Jump.CODEC, Jump::handle); r.playToServer(Winch.TYPE, Winch.CODEC, Winch::handle); r.playToServer(LookUp.TYPE, LookUp.CODEC, LookUp::handle); r.playToServer(Wage.TYPE, Wage.CODEC, Wage::handle);
        r.playToClient(Stations.TYPE, Stations.CODEC, (m, ctx) -> {}); r.playToClient(OpenDesk.TYPE, OpenDesk.CODEC, (m, ctx) -> {}); r.playToClient(OpenLedger.TYPE, OpenLedger.CODEC, (m, ctx) -> {});
        r.playToClient(SignedUp.TYPE, SignedUp.CODEC, (m, ctx) -> {}); r.playToClient(Sealed.TYPE, Sealed.CODEC, (m, ctx) -> {}); r.playToClient(Hum.TYPE, Hum.CODEC, (m, ctx) -> {}); r.playToClient(Hello.TYPE, Hello.CODEC, (m, ctx) -> {}); r.playToServer(Walks.TYPE, Walks.CODEC, Walks::handle); r.playToClient(Digest.TYPE, Digest.CODEC, (m, ctx) -> {}); r.playToClient(Rate.TYPE, Rate.CODEC, (m, ctx) -> {}); r.playToClient(Omen.TYPE, Omen.CODEC, (m, ctx) -> {}); r.playToClient(Gauge.TYPE, Gauge.CODEC, (m, ctx) -> {}); r.playToClient(Far.TYPE, Far.CODEC, (m, ctx) -> {});
    }
    /** Loads this class, so its things are named before the registries close (OtherMod.register). */
    static void things() {}
}
