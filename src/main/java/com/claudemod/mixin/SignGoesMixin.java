package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.claudemod.body.Seen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

/** A sign that goes loses its words before the change itself is told (AlongMixin): here they still are. */
@Mixin(LevelChunk.class)
public abstract class SignGoesMixin {
    @Inject(method = "removeBlockEntity", at = @At("HEAD"))
    private void claude$goes(BlockPos p, CallbackInfo c) { var k = (LevelChunk) (Object) this; if (k.getLevel() instanceof ServerLevel l && l.getServer().isSameThread() && k.getBlockEntities().get(p) instanceof SignBlockEntity s) Seen.goes(p, s); }
}
