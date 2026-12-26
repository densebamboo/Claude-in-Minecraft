package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.claudemod.entity.body.Guard;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** A throw while he's hurt, or while something he hits (by hand, by a shot, by a fire he lit) is hurt or dies: logged, the hit stands, and whatever's tick it came in goes on. */
@Mixin(LivingEntity.class)
public abstract class HisHurtMixin {
    @WrapMethod(method = "hurt", require = 0)
    private boolean claude$his(DamageSource source, float amount, Operation<Boolean> game) {
        try { return game.call(source, amount); }
        catch (RuntimeException | LinkageError e) {
            LivingEntity self = (LivingEntity) (Object) this;
            if (self.level().isClientSide || !Guard.his(self, source.getEntity())) throw e;
            Guard.caught(self instanceof com.claudemod.entity.ClaudeEntity ? "a hit on him" : "his hit on a " + self.getType().toShortString(), e); return true;
        }
    }
    /** And a creature he steers: a player's own game moves it, and there it loses this much of its pace each tick, on a server it doesn't (a horse was 2 in 100 too fast under him). */
    @Inject(method = "aiStep", require = 0, at = @At("HEAD"))
    private void claude$steered(CallbackInfo ci) { LivingEntity self = (LivingEntity) (Object) this; if (!self.level().isClientSide && self.getControllingPassenger() instanceof com.claudemod.entity.ClaudeEntity) self.setDeltaMovement(self.getDeltaMovement().scale(0.98)); }
}
