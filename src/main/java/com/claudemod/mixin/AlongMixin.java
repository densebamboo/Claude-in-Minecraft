package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.claudemod.body.Seen;
import com.claudemod.mind.Broken;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Every block that changes, with what it was: a mod that takes the rest of a tree or a vein along raises no break event for it, and what changes behind his back he sees when he's there again. */
@Mixin(ServerLevel.class)
public abstract class AlongMixin {
    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void claude$along(BlockPos p, BlockState was, BlockState now, CallbackInfo c) { if (!now.is(was.getBlock())) /* (a double chest's other half, the fence beside it: another shape, not gone) */ Broken.along((ServerLevel) (Object) this, p, was); Seen.changed((ServerLevel) (Object) this, p, was, now); }
    @Inject(method = "tickChunk", at = @At("HEAD")) private void claude$grows(LevelChunk k, int n, CallbackInfo c) { Seen.grows = true; }
    @Inject(method = "tickChunk", at = @At("RETURN")) private void claude$grown(LevelChunk k, int n, CallbackInfo c) { Seen.grows = false; }
}
