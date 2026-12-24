package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;

import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;

/** A slime block on a piston throws every player on their own client, so the server leaves them out. He has none. (require 0: a server where another mod changed this method still starts) */
@Mixin(PistonMovingBlockEntity.class)
public abstract class HisLaunchMixin {
    @WrapOperation(method = "moveCollidedEntities", require = 0, constant = @Constant(classValue = ServerPlayer.class))
    private static boolean claude$throw(Object who, Operation<Boolean> elsewhere) { return !(who instanceof ClaudeEntity) && elsewhere.call(who); }
}
