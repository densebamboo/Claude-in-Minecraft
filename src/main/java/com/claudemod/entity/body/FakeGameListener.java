package com.claudemod.entity.body;

import javax.annotation.Nullable;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * The server side of Claude's connection. Packets "to Claude" go nowhere (no client), which also skips
 * NeoForge's check that a client registered for modded packets (a fake client never registers any). What a player
 * would see or hear of them is read on the way (Hud.heard).
 */
public final class FakeGameListener extends ServerGamePacketListenerImpl {
    public FakeGameListener(MinecraftServer server, Connection connection, ServerPlayer player, CommonListenerCookie cookie) {
        super(server, connection, player, cookie);
        if (connection instanceof FakeConnection f) f.game = this;
        try { SENDER.set(this, new PlayerChunkSender(true) { @Override public void markChunkPendingToSend(LevelChunk chunk) {} }); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
    /**
     * He reads the land itself, so none is sent to him, and none waits to be. On land that waits, the server tells a player nothing: who takes what, a wither's bar, what mods send to all who see a thing.
     * It sent the first nine chunks and waited for a word of his game that they had come, for good. (Main, 12-23, 23:31:52: two beds picked up beside him.)
     */
    private static final java.lang.reflect.Field SENDER; static { try { SENDER = ServerGamePacketListenerImpl.class.getDeclaredField("chunkSender"); SENDER.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }

    @Override
    public void send(Packet<?> packet, @Nullable PacketSendListener listener) { if (packet instanceof ClientboundPlayerPositionPacket p) { set = p.getId(); var r = p.getRelativeArguments(); Runnable stop = () -> { var v = player.getDeltaMovement(); player.setDeltaMovement(r.contains(RelativeMovement.X) ? v.x : 0, r.contains(RelativeMovement.Y) ? v.y : 0, r.contains(RelativeMovement.Z) ? v.z : 0); }; if (player instanceof com.claudemod.entity.ClaudeEntity c) c.owned(stop); else stop.run(); /* (ClientPacketListener.handleMovePlayer: he comes out of a pearl's jump standing still) */ } com.claudemod.body.Hud.heard(player, packet); } // (dropped, but read for what it shows a player)
    private int set = -1; public boolean sent() { return set >= 0; }
    /** Set down somewhere by the server, a player's game answers that it got that, and where he is now. Till then the server waits for him, and whoever goes by his game's word doesn't know he's gone: a ship he had stood on took him along from 900 blocks off, 34 down into rock in one tick (12-23 20:36). On his first tick there. */
    public void arrived() {
        if (set < 0) return; int id = set; set = -1; var at = player.position(); boolean ground = player.onGround(); handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id)); player.setPos(at); // (moved on by the server since: he stays there)
        handleMovePlayer(new ServerboundMovePlayerPacket.PosRot(at.x, at.y, at.z, player.getYRot(), player.getXRot(), false)); if (player instanceof com.claudemod.entity.ClaudeEntity c) c.deck().off(); player.setOnGround(ground); // (his own game keeps the footing he had for one step more)
    }

    /** Where he is, as his own game puts it (Deck.says). */
    public void says(net.minecraft.world.phys.Vec3 at) {
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] he says he's at {}, from {} (FakeGameListener.says)", at, player.position()); resetPosition(); handleMovePlayer(new ServerboundMovePlayerPacket.PosRot(at.x, at.y, at.z, player.getYRot(), player.getXRot(), player.onGround()));
    }

    private net.minecraft.world.phys.Vec3 sent;
    /** What the server does each tick for whoever is connected, wherever he stands (ClaudeSpawner.onServerTick): the land goes with him as his game reports where he is, on the move each tick, else once a second. A player's idle and spam counts aren't kept: he isn't thrown out for either. */
    @Override public void tick() {
        if (!(player instanceof com.claudemod.entity.ClaudeEntity c)) return;
        resetPosition(); c.settings(); if (!c.position().equals(sent) || server.getTickCount() % 20 == 0) { sent = c.position(); c.serverLevel().getChunkSource().move(c); }
        c.waits();
    }

    /** The bars on top of his screen, since he came on. */
    public final java.util.Map<java.util.UUID, com.claudemod.body.Hud.Bar> bars = new java.util.LinkedHashMap<>();
    private net.minecraft.network.chat.MessageSignature last;
    /** A player's game tells the server it has seen a signed line of chat; past 4096 it hasn't heard back on, he's thrown out. (The same line twice in a row counts once.) */
    @Override
    public void sendPlayerChatMessage(net.minecraft.network.chat.PlayerChatMessage said, net.minecraft.network.chat.ChatType.Bound how) {
        super.sendPlayerChatMessage(said, how); if (said.signature() == null || said.signature().equals(last)) return; last = said.signature(); handleChatAck(new net.minecraft.network.protocol.game.ServerboundChatAckPacket(1));
    }
}
