package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only for the test mod: a hook that names what no server has, so a server fails at loading that class (stage 3113). Not in the jar that ships, as WornMixin. */
@Mixin(targets = "com.claudemod.test.OtherModClient$Stick")
public abstract class StickMixin {
    @Inject(method = "draw", at = @At("HEAD"))
    private void claude$draw(com.mojang.blaze3d.vertex.PoseStack p, CallbackInfo ci) { p.pushPose(); }
}
