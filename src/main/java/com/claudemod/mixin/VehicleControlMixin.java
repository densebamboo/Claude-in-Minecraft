package com.claudemod.mixin;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What he steers moves on the server as a rider's client moves it: a boat (Boat.tick), a saddled horse, a pig or a strider
 * (LivingEntity.travelRidden), anything that asks Entity.isControlledByLocalInstance (only Entity declares it). The question is
 * put to the vehicle, so he is never "the local player" himself: other mods ask isLocalPlayer() of a player to find the client's
 * own and run client code for it (rr-audit 10:29 12-20: Create Aeronautics' simulated loaded a client sound class when he ate in a
 * boat, and the server crashed).
 */
@Mixin(Entity.class)
public abstract class VehicleControlMixin {
    @Inject(method = "isControlledByLocalInstance", at = @At("HEAD"), cancellable = true)
    private void claude$hisSteering(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!self.level().isClientSide && self.getControllingPassenger() instanceof com.claudemod.entity.ClaudeEntity) cir.setReturnValue(true);
    }
}
