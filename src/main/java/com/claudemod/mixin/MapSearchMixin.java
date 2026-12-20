package com.claudemod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * While he reads the villager trade tables (Knowledge.trades, on this thread only), a map seller's draw searches nothing: drawing an
 * offer to read what it sells must never search the world (rr-audit 05:11 12-20: a villager pack's explorer map trade searched for an
 * ocean monument, 100 chunks round, and the server thread hung 18 min). Every other search (cartographers, loot maps) is the game's own.
 */
@Mixin(ServerLevel.class)
public abstract class MapSearchMixin {
    @Inject(method = "findNearestMapStructure", at = @At("HEAD"), cancellable = true)
    private void claude$noSearchWhileReading(TagKey<Structure> tag, BlockPos pos, int radius, boolean skipKnown, CallbackInfoReturnable<BlockPos> cir) {
        if (com.claudemod.director.Knowledge.readingTrades()) { com.claudemod.director.Knowledge.mapSearchesKept++; cir.setReturnValue(null); }
    }
}
