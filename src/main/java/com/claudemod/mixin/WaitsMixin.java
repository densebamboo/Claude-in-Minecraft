package com.claudemod.mixin;

import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.entity.body.Guard;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Only where the server has to wait for a chunk in its own tick, so it costs nothing else: was it a line of ours? (require 0: a server where another mod changed this method still starts) */
@Mixin(ServerChunkCache.class)
public abstract class WaitsMixin {
    @ModifyExpressionValue(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;getChunkFutureMainThread(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<?> claude$waits(CompletableFuture<?> chunk, int x, int z, ChunkStatus status, boolean need) { if (!chunk.isDone()) Guard.waits(x, z); return chunk; }
}
