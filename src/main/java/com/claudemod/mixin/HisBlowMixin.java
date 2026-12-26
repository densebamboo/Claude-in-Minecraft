package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.claudemod.body.Keys;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** What a blow at a sprint takes of his pace: the server's copy loses it always, he as on a player's own client (Keys.slows), which knows of his sprint and nothing of a Knockback on his sword. (require 0: a server where another mod changed this method still starts) */
@Mixin(Player.class)
public abstract class HisBlowMixin {
    @Inject(method = "attack", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void claude$pace(Entity target, CallbackInfo ci) { if ((Object) this instanceof ClaudeEntity c && Keys.slows(target) && c.isSprinting() && c.getAttackStrengthScale(0.5f) > 0.9f) c.owned(() -> c.setDeltaMovement(c.getDeltaMovement().multiply(0.6, 1, 0.6))); }
}
