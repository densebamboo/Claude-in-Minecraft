package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;

/** A rocket pushes who flies with it in their own game as on the server's copy. (require 0: a server where another mod changed this method still starts) */
@Mixin(FireworkRocketEntity.class)
public abstract class HisRocketMixin {
    @WrapOperation(method = "tick", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void claude$both(LivingEntity him, Vec3 v, Operation<Void> set) { set.call(him, v); if (him instanceof ClaudeEntity c) c.owned(() -> set.call(c, c.getDeltaMovement().scale(0.5).add(c.getLookAngle().scale(0.85)))); }
}
