package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.claudemod.mind.Broken;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Every block that changes, with what it was: a mod that takes the rest of a tree or a vein along raises no break event for it. */
@Mixin(ServerLevel.class)
public abstract class AlongMixin {
    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void claude$along(BlockPos p, BlockState was, BlockState now, CallbackInfo c) { Broken.along((ServerLevel) (Object) this, p, was); }
}
