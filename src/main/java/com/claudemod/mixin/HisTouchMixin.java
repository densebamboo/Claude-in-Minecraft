package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.body.Sides;
import com.claudemod.entity.ClaudeEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What a mod's block does to who touches it on the server alone it does in the server's steps of him, not in his own as well: a pad threw him twice, 0.7 blocks too high. (require 0: a server where another mod changed this method still starts) */
@Mixin(Entity.class)
public abstract class HisTouchMixin {
    @WrapOperation(method = "move", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;stepOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"))
    private void claude$steps(Block b, Level l, BlockPos at, BlockState s, Entity e, Operation<Void> game) { if (!(e instanceof ClaudeEntity c && c.own && (b instanceof TurtleEggBlock /* (a chance each step) */ || Sides.nothing(b.getClass(), "stepOn")))) game.call(b, l, at, s, e); }
    @WrapOperation(method = "checkInsideBlocks", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;entityInside(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V"))
    private void claude$inside(BlockState s, Level l, BlockPos at, Entity e, Operation<Void> game) { if (!(e instanceof ClaudeEntity c && c.own && Sides.nothing(s.getBlock().getClass(), "entityInside"))) game.call(s, l, at, e); }
}
