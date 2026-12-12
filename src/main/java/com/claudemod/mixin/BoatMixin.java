package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.vehicle.Boat;

/**
 * His boat, steered like a player's: a rider's keys (Boat.setInput) are turned into the boat's turn and push by
 * vanilla's own Boat.controlBoat, which only a rider's client runs. He has no client, so the server runs it for him, in
 * the client's order (after floatBoat, before the move): vanilla's 8 b/s on water, 40 on ice, its turn and its drift.
 */
@Mixin(Boat.class)
public abstract class BoatMixin {
    @Shadow private void controlBoat() { throw new AssertionError(); }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/Boat;floatBoat()V", shift = At.Shift.AFTER))
    private void claude$riderKeys(CallbackInfo ci) {
        Boat self = (Boat) (Object) this;
        if (!self.level().isClientSide && self.getControllingPassenger() instanceof com.claudemod.entity.ClaudeEntity) controlBoat();
    }
}
