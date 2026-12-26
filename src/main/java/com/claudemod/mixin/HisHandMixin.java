package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.body.Keys;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.InteractionResult;

/** The same as HisClickMixin, of a click on a creature: that answer comes about in a class of its own there. */
@Mixin(targets = "net.minecraft.server.network.ServerGamePacketListenerImpl$1")
public abstract class HisHandMixin {
    @ModifyExpressionValue(method = "performInteraction", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl$EntityInteraction;run(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult claude$took(InteractionResult r) { return Keys.took = r; }
}
