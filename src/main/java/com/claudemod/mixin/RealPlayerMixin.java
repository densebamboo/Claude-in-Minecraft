package com.claudemod.mixin;

import com.claudemod.entity.ClaudeEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A library many mods ask whether a player is a machine's: it says so of whoever isn't of the game's own class, to the letter, and he isn't. What he had, killed or reached then counted for nothing with them.
 * The one library named in this mod: there is no sign of his it would go by.
 */
@Pseudo @Mixin(targets = "dev.architectury.hooks.level.entity.forge.PlayerHooksImpl", remap = false)
public class RealPlayerMixin {
    @Inject(method = "isFake", at = @At("HEAD"), cancellable = true, remap = false)
    private static void claude$real(Player p, CallbackInfoReturnable<Boolean> says) { if (p instanceof ClaudeEntity) says.setReturnValue(false); }
}
