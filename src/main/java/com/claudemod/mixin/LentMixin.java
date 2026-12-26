package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.body.Body;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.server.MinecraftServer;

/** While his client's thread runs and the server's stands still, that one is the server's to all who ask (Client.lend): what would be handed over to a thread that waits for it runs at once. */
@Mixin(MinecraftServer.class)
public abstract class LentMixin {
    @ModifyReturnValue(method = "getRunningThread", at = @At("RETURN"))
    private Thread claude$lent(Thread own) { Thread t = Body.lent; return t != null ? t : own; }
}
