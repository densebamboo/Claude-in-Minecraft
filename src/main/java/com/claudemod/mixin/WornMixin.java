package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only for the test mod: a class whose code isn't what its file says (stage 3113). Like the test mod it isn't in the jar that ships (build.gradle). */
@Mixin(targets = "com.claudemod.test.OtherModSends$Worn")
public abstract class WornMixin {
    @Inject(method = "getPlace", at = @At("HEAD"), cancellable = true)
    private static void claude$place(CallbackInfoReturnable<String> cir) { cir.setReturnValue("at the waist"); }
}
