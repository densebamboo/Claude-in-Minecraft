package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.body.Keys;
import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** What a blow at a sprint takes of his pace: as on a player's own client (Keys.slows). (require 0: a server where another mod changed this method still starts) */
@Mixin(Player.class)
public abstract class HisBlowMixin {
    @WrapWithCondition(method = "attack", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private boolean claude$pace(Player him, Vec3 slower, Entity target) { return !(him instanceof ClaudeEntity) || Keys.slows(target); }
}
