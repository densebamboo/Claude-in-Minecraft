package com.claudemod.mixin;

import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.claudemod.body.Body;
import com.claudemod.entity.body.Guard;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Only where the server has to wait for a chunk in its own tick, so it costs nothing else: was it a line of ours? (require 0: a server where another mod changed this method still starts) */
@Mixin(ServerChunkCache.class)
public abstract class WaitsMixin {
    @ModifyExpressionValue(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;getChunkFutureMainThread(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<?> claude$waits(CompletableFuture<?> chunk, int x, int z, ChunkStatus status, boolean need) { if (!chunk.isDone()) Guard.waits(x, z); return chunk; }

    @Shadow @Final ServerLevel level;
    @Shadow public abstract LevelChunk getChunkNow(int x, int z);
    @Unique private LevelChunk claude$none;
    /** A player's game never makes land: where it has none it holds an empty piece, air and nothing in it (ClientChunkCache.getChunk). So does his, whoever asks and by whatever method, as long as it's the one that runs. (Main's pack, 12-27: a mod's message about a spot of the world he had left, 2.6 s; stage 3587) */
    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", at = @At("HEAD"), cancellable = true)
    private void claude$none(int x, int z, ChunkStatus status, boolean need, CallbackInfoReturnable<ChunkAccess> r) {
        if (Body.lent != Thread.currentThread()) return; LevelChunk there = getChunkNow(x, z);
        if (there == null && (need || status == ChunkStatus.BIOMES /* (asked for the biome alone: there the server would work out the real one) */)) { if (claude$none == null) claude$none = new EmptyLevelChunk(level, ChunkPos.ZERO, level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS)); there = claude$none; }
        r.setReturnValue(there);
    }
}
