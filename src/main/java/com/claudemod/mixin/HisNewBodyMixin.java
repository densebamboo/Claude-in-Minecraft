package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

/** The game brings him back from a death or the End as it does any player; only the body it makes for that is one of his kind. */
@Mixin(PlayerList.class)
public abstract class HisNewBodyMixin {
    @WrapOperation(method = "respawn", at = @At(value = "NEW", target = "(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerLevel;Lcom/mojang/authlib/GameProfile;Lnet/minecraft/server/level/ClientInformation;)Lnet/minecraft/server/level/ServerPlayer;"))
    private ServerPlayer claude$his(MinecraftServer server, ServerLevel level, GameProfile profile, ClientInformation settings, Operation<ServerPlayer> game, @Local(argsOnly = true) ServerPlayer old) {
        return old instanceof ClaudeEntity ? new ClaudeEntity(server, level, profile) : game.call(server, level, profile, settings);
    }
}
