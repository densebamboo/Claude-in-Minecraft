package com.claudemod.entity.body;

import java.lang.reflect.Field;

import javax.annotation.Nullable;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

/**
 * Claude's "network connection": there is no client on the other end, so everything the server sends him is
 * dropped. An embedded channel makes it look open (so the server treats him as connected) and lets a normal
 * disconnect close it, which runs the usual leave-the-game cleanup.
 */
public final class FakeConnection extends Connection {
    public FakeConnection() {
        super(PacketFlow.SERVERBOUND);
        try {
            Field channel = Connection.class.getDeclaredField("channel");
            channel.setAccessible(true);
            channel.set(this, new EmbeddedChannel());
            net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(this); // (it knows every mod's messages, as a player's does: many mods ask first and send nothing to one that doesn't)
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Claude: couldn't set up his fake connection", e);
        }
    }

    @Override
    public void send(Packet<?> packet, @Nullable PacketSendListener listener, boolean flush) { if (listener != null) listener.onSuccess(); } // (dropped, and what waits on it goes on: a disconnect closes the connection once its packet is out)

    FakeGameListener game; // who hears that the connection closed (the game keeps it in a private field its own setup fills)
    @Override
    public PacketListener getPacketListener() { return game; }

    /** The game's own login (PlayerList.placeNewPlayer) gives him a listener for a real client, and a mod's message through that throws ("may not be sent to the client"): his own goes back in its place. */
    @Override
    public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> protocolInfo, T listener) {
        if (listener instanceof net.minecraft.server.network.ServerGamePacketListenerImpl l && !(l instanceof FakeGameListener))
            new FakeGameListener(l.player.server, this, l.player, net.minecraft.server.network.CommonListenerCookie.createInitial(l.player.getGameProfile(), false));
    }

    @Override
    public void setupOutboundProtocol(ProtocolInfo<?> protocolInfo) {}

    @Override
    public void setReadOnly() {}
}
