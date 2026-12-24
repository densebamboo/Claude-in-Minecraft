package com.claudemod.entity.body;

import javax.annotation.Nullable;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/**
 * The server side of Claude's connection. Packets "to Claude" go nowhere (no client), which also skips
 * NeoForge's check that a client registered for modded packets (a fake client never registers any). A mod's own
 * messages are read on the way for what they tell his client (ClientEcho.heard), as a client keeps what it is sent.
 */
public final class FakeGameListener extends ServerGamePacketListenerImpl {
    public FakeGameListener(MinecraftServer server, Connection connection, ServerPlayer player, CommonListenerCookie cookie) {
        super(server, connection, player, cookie);
        if (connection instanceof FakeConnection f) f.game = this;
    }

    @Override
    public void send(Packet<?> packet, @Nullable PacketSendListener listener) { // (dropped, but a mod's message is read for what it tells his client: ClientEcho)
        com.claudemod.body.Window.heard(player, packet);
        if (packet instanceof net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket m && m.getId() == player.getId() && player.hurtMarked && player instanceof com.claudemod.entity.ClaudeEntity c) c.pushed = player.getDeltaMovement(); // (a player's blow on a player: Player.attack leaves the push to his client and puts his old speed back; a mob's stays on the server, its packet comes later)
        if (packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket cp) com.claudemod.director.ClientEcho.heard(player, cp.payload());
        else if (packet instanceof net.minecraft.network.protocol.game.ClientboundBundlePacket bp) { for (var sub : bp.subPackets()) if (sub instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket cp) com.claudemod.director.ClientEcho.heard(player, cp.payload()); }
        else if (packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket sc && player instanceof com.claudemod.entity.ClaudeEntity c) c.heard(sc.content(), sc.overlay()); // (what a player reads: chat, and the action bar's line; rr-audit 12-20: the guild's spot from a mod, a bed's refusal, both dropped)
        else if (packet instanceof net.minecraft.network.protocol.game.ClientboundLevelEventPacket le && player instanceof com.claudemod.entity.ClaudeEntity c) com.claudemod.entity.life.Perception.heardEvent(c, le.getType(), le.getPos());
        else if (packet instanceof net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket ab && player instanceof com.claudemod.entity.ClaudeEntity c) c.heard(ab.text(), true);
    }
}
