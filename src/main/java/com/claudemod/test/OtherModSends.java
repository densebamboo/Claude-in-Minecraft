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
        Dial(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(VALUE, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(VALUE); } }
    static final DeferredItem<Wand> WAND = OtherMod.ITEMS.registerItem("wand", Wand::new);
    static final DeferredItem<Chart> CHART = OtherMod.ITEMS.registerItem("chart", Chart::new);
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
    record Jump(int up) implements CustomPacketPayload {
        static final Type<Jump> TYPE = OtherModSends.type("jump"); static final StreamCodec<RegistryFriendlyByteBuf, Jump> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Jump::up, Jump::new);
        static void handle(Jump m, IPayloadContext ctx) { RAN.add("jump"); Player p = ctx.player(); p.teleportTo(p.getX(), p.getY() + m.up, p.getZ()); }
        @Override public Type<Jump> type() { return TYPE; } }

    static void register(PayloadRegistrar r) {
        r.playToServer(Turn.TYPE, Turn.CODEC, Turn::handle); r.playToServer(SetDial.TYPE, SetDial.CODEC, SetDial::handle); r.playToServer(Tune.TYPE, Tune.CODEC, Tune::handle); r.playToServer(Mark.TYPE, Mark.CODEC, Mark::handle);
        r.playToServer(SetRule.TYPE, SetRule.CODEC, SetRule::handle); r.playToServer(SetSpeed.TYPE, SetSpeed.CODEC, SetSpeed::handle); r.playToServer(Grant.TYPE, Grant.CODEC, Grant::handle); r.playToServer(Jump.TYPE, Jump.CODEC, Jump::handle);
        r.playToClient(Stations.TYPE, Stations.CODEC, (m, ctx) -> {});
    }
    /** Loads this class, so its things are named before the registries close (OtherMod.register). */
    static void things() {}
}
