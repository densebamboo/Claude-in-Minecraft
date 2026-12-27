package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Broken;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;

/** From the moment a block of his breaks till the game is through with it: what goes along with it goes by his hand (AlongMixin). */
@Mixin(ServerPlayerGameMode.class)
public abstract class BreaksMixin {
    @Shadow @Final protected ServerPlayer player;
    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void claude$begins(BlockPos p, CallbackInfoReturnable<Boolean> c) { if (player instanceof ClaudeEntity g) Broken.breaks(g, p, true); }
    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void claude$ends(BlockPos p, CallbackInfoReturnable<Boolean> c) { if (player instanceof ClaudeEntity g) Broken.breaks(g, p, false); }
}
