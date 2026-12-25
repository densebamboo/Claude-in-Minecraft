package com.claudemod.test;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** The stand-in mod's quest book (stage 3381): the pages are the pack's files, in the folder of the mod's name; how far somebody is only the server knows, and tells a player's game that asks. Its book screen (OtherModClient.QuestScreen) hands in, claims, and for an operator deletes. */
final class OtherModQuests {
    private OtherModQuests() {}
    private static final String CHAPTER = """
        {
        	filename: "first_steps"
        	id: "01"
        	quests: [
        		{
        			id: "10"
        			rewards: [{
        				count: 3
        				id: "11"
        				item: {
        					count: 1
        					id: "minecraft:bread"
        				}
        				type: "item"
        			}]
        			tasks: [{
        				id: "12"
        				type: "checkmark"
        			}]
        		}
        		{
        			dependencies: ["10"]
        			id: "20"
        			rewards: [
        				{
        					id: "21"
        					type: "xp_levels"
        					xp_levels: 2
        				}
        				{
        					command: "/tag {p} add age_two"
        					id: "23"
        					permission_level: 2
        					type: "command"
        				}
        			]
        			tasks: [{
        				count: 4L
        				id: "22"
        				item: {
        					count: 1
        					id: "minecraft:oak_log"
        				}
        				type: "item"
        			}]
        		}
        		{
        			id: "40"
        			rewards: [{
        				id: "41"
        				type: "xp_levels"
        				xp_levels: 1
        			}
        			{
        				id: "43"
        				table_id: 96L
        				type: "choice"
        			}]
        			tasks: [{
        				dimension: "minecraft:the_nether"
        				id: "42"
        				type: "dimension"
        			}]
        		}
        	]
        }
        """, SAID = """
        {
        	chapter.01.title: "First Steps"
        	quest.10.title: "Welcome"
        	quest.10.quest_desc: ["Read this and tick it off."]
        	quest.20.title: "Timber"
        	quest.20.quest_desc: ["Fell a tree."]
        	quest.40.title: "Below"
        	quest.40.quest_desc: ["Go where it burns."]
        }
        """;
    /** The book laid out, nobody far in it yet; or away again. */
    static void book(boolean out) {
        LOGS.clear(); var root = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve(OtherMod.ID); var q = root.resolve("quests");
        try { if (Files.exists(root)) try (var s = Files.walk(root)) { for (var p : s.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(p); }
            if (out) { Files.createDirectories(q.resolve("lang")); Files.createDirectories(q.resolve("chapters")); Files.writeString(q.resolve("lang/en_us.snbt"), SAID.indent(-8)); Files.writeString(q.resolve("chapters/first_steps.snbt"), CHAPTER.indent(-8)); }
        } catch (java.io.IOException e) { throw new IllegalStateException(e); } com.claudemod.director.Pages.load();
    }

    /** One player's place in it; the whole book hangs on it, as in the mods that do this. */
    static final class Log { static Log get(net.minecraft.world.entity.player.Player p) { return LOGS.computeIfAbsent(p.getUUID(), k -> new Log()); } final Object file = LOGS; final Long2LongMap started = new Long2LongOpenHashMap(), completed = new Long2LongOpenHashMap(), taskProgress = new Long2LongOpenHashMap(); final Object2LongMap<Key> claimedRewards = new Object2LongOpenHashMap<>(); }
    record Key(UUID who, long id) {}
    private static final Map<UUID, Log> LOGS = new HashMap<>();
    private static Log of(net.minecraft.world.entity.player.Player p) { return Log.get(p); }
    /** That quest is done for him, by what he did in the world or handed in. */
    static void done(ServerPlayer p, long quest) { of(p).completed.put(quest, 1L); PacketDistributor.sendToPlayer(p, Packed.of(p, new QuestCompleted(quest), QuestCompleted.CODEC)); }
    /** A library that sends every message as nothing but its bytes. */
    record Packed(Type<Packed> kind, byte[] payload) implements CustomPacketPayload {
        static StreamCodec<io.netty.buffer.ByteBuf, Packed> codec(Type<Packed> t) { return ByteBufCodecs.BYTE_ARRAY.map(b -> new Packed(t, b), Packed::payload); }
        static <T extends CustomPacketPayload> Packed of(ServerPlayer p, T m, StreamCodec<RegistryFriendlyByteBuf, T> codec) { var b = new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), p.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE); codec.encode(b, m); return new Packed(new Type<>(m.type().id()), io.netty.buffer.ByteBufUtil.getBytes(b)); }
        static <T extends CustomPacketPayload> void toServer(PayloadRegistrar r, Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, java.util.function.BiConsumer<T, IPayloadContext> does) { Type<Packed> t = new Type<>(type.id()); r.playToServer(t, codec(t), (m, c) -> does.accept(codec.decode(new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.wrappedBuffer(m.payload), c.player().registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE)), c)); }
        static void toClient(PayloadRegistrar r, Type<?> type) { Type<Packed> t = new Type<>(type.id()); r.playToClient(t, codec(t), (m, c) -> {}); }
        @Override public Type<Packed> type() { return kind; } }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) { return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(OtherMod.ID, name)); }
    record AskLog() implements CustomPacketPayload { static final AskLog ONE = new AskLog(); static final Type<AskLog> TYPE = OtherModQuests.type("request_log_data_message"); static final StreamCodec<RegistryFriendlyByteBuf, AskLog> CODEC = StreamCodec.unit(ONE);
        static void handle(AskLog m, IPayloadContext c) { PacketDistributor.sendToPlayer((ServerPlayer) c.player(), Packed.of((ServerPlayer) c.player(), new LogData(of(c.player())), LogData.CODEC)); } @Override public Type<AskLog> type() { return TYPE; } }
    record LogData(Log log) implements CustomPacketPayload { static final Type<LogData> TYPE = OtherModQuests.type("log_data"); static final StreamCodec<RegistryFriendlyByteBuf, LogData> CODEC = StreamCodec.of((b, m) -> {}, b -> { throw new NoClassDefFoundError("it reads itself with what only a player's game has"); }); @Override public Type<LogData> type() { return TYPE; } }
    record QuestCompleted(long id) implements CustomPacketPayload { static final Type<QuestCompleted> TYPE = OtherModQuests.type("quest_completed"); static final StreamCodec<RegistryFriendlyByteBuf, QuestCompleted> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, QuestCompleted::id, QuestCompleted::new); @Override public Type<QuestCompleted> type() { return TYPE; } }
    record Submit(long taskId) implements CustomPacketPayload { static final Type<Submit> TYPE = OtherModQuests.type("submit_task_message"); static final StreamCodec<RegistryFriendlyByteBuf, Submit> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Submit::taskId, Submit::new);
        static void handle(Submit m, IPayloadContext c) { ServerPlayer p = (ServerPlayer) c.player(); Log l = of(p); OtherModSends.RAN.add("submit " + Long.toHexString(m.taskId));
            if (m.taskId == 0x12 && !l.completed.containsKey(0x10L)) done(p, 0x10); if (m.taskId != 0x22 || !l.completed.containsKey(0x10L) || l.completed.containsKey(0x20L)) return;
            for (ItemStack st : p.getInventory().items) if (st.is(Items.OAK_LOG)) { int n = (int) Math.min(st.getCount(), 4 - l.taskProgress.get(0x22L)); st.shrink(n); l.taskProgress.put(0x22L, l.taskProgress.get(0x22L) + n); l.started.put(0x20L, 1L); }
            if (l.taskProgress.get(0x22L) == 4) done(p, 0x20); }
        @Override public Type<Submit> type() { return TYPE; } }
    record Claim(long id, boolean tell) implements CustomPacketPayload { static final Type<Claim> TYPE = OtherModQuests.type("claim_reward_message"); static final StreamCodec<RegistryFriendlyByteBuf, Claim> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Claim::id, ByteBufCodecs.BOOL, Claim::tell, Claim::new);
        static void handle(Claim m, IPayloadContext c) { ServerPlayer p = (ServerPlayer) c.player(); Log l = of(p); OtherModSends.RAN.add("claim " + Long.toHexString(m.id) + " " + m.tell);
            if (!l.completed.containsKey(m.id & ~0xFL) || l.claimedRewards.putIfAbsent(new Key(p.getUUID(), m.id), 1L) != 0) return; if (m.id == 0x11) p.getInventory().add(new ItemStack(Items.BREAD, 3)); else if (m.id == 0x23) p.addTag("age_two"); else p.giveExperienceLevels(m.id == 0x21 ? 2 : 1); }
        @Override public Type<Claim> type() { return TYPE; } }
    /** Which of several things it's to be: that takes a choice, not a yes. */
    record Choose(long id, int which) implements CustomPacketPayload { static final Type<Choose> TYPE = OtherModQuests.type("claim_choice_reward"); static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Choose::id, ByteBufCodecs.VAR_INT, Choose::which, Choose::new);
        static void handle(Choose m, IPayloadContext c) { OtherModSends.RAN.add("choose"); } @Override public Type<Choose> type() { return TYPE; } }
    record Delete(long id) implements CustomPacketPayload { static final Type<Delete> TYPE = OtherModQuests.type("delete_task"); static final StreamCodec<RegistryFriendlyByteBuf, Delete> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Delete::id, Delete::new);
        static void handle(Delete m, IPayloadContext c) { OtherModSends.RAN.add("delete"); } @Override public Type<Delete> type() { return TYPE; } }
    static void register(PayloadRegistrar r) {
        Packed.toServer(r, AskLog.TYPE, AskLog.CODEC, AskLog::handle); r.playToServer(Submit.TYPE, Submit.CODEC, Submit::handle); Packed.toServer(r, Claim.TYPE, Claim.CODEC, Claim::handle); r.playToServer(Choose.TYPE, Choose.CODEC, Choose::handle); r.playToServer(Delete.TYPE, Delete.CODEC, Delete::handle);
        Packed.toClient(r, LogData.TYPE); Packed.toClient(r, QuestCompleted.TYPE);
    }
}
