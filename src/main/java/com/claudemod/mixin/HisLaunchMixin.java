package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;

import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.phys.Vec3;

/** A slime block on a piston throws every player on their own client, so the server leaves them out. He has none. (require 0: a server where another mod changed this method still starts) */
@Mixin(PistonMovingBlockEntity.class)
public abstract class HisLaunchMixin {
    @WrapOperation(method = "moveCollidedEntities", require = 0, constant = @Constant(classValue = ServerPlayer.class))
    private static boolean claude$throw(Object who, Operation<Boolean> elsewhere) { return !(who instanceof ClaudeEntity) && elsewhere.call(who); }
    /** Thrown as on their client: his own speed, not the copy's. */
    @WrapOperation(method = "moveCollidedEntities", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 claude$own(Entity who, Operation<Vec3> get) { Vec3[] v = {null}; if (who instanceof ClaudeEntity c) c.owned(() -> v[0] = get.call(who)); else v[0] = get.call(who); return v[0]; }
    @WrapOperation(method = "moveCollidedEntities", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(DDD)V"))
    private static void claude$thrown(Entity who, double x, double y, double z, Operation<Void> set) { if (who instanceof ClaudeEntity c) c.owned(() -> set.call(who, x, y, z)); else set.call(who, x, y, z); }
}
