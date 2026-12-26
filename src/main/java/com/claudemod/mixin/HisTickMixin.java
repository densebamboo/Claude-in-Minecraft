package com.claudemod.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.claudemod.entity.body.Guard;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** A throw in his own tick, or a shot's of his, is logged and that tick is over (a shot goes with it); the game stops the server for one. (require 0: a server where another mod changed this method still starts) */
@Mixin(Level.class)
public abstract class HisTickMixin {
    @WrapOperation(method = "guardEntityTick", require = 0, at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private void claude$his(Consumer<Object> tick, Object entity, Operation<Void> game) {
        if (((Level) (Object) this).isClientSide || !Guard.his((Entity) entity)) { game.call(tick, entity); return; }
        if (!Guard.run("the tick of " + (entity instanceof com.claudemod.entity.ClaudeEntity ? "his own body" : "his " + ((Entity) entity).getType().toShortString()), () -> { if (entity instanceof com.claudemod.entity.ClaudeEntity c) c.round(() -> game.call(tick, entity)); /* (what mods do around his tick, as in a player's own game: worn in a slot of theirs, a jetpack) */ else game.call(tick, entity); }) && Guard.shot((Entity) entity)) ((Entity) entity).discard();
    }
    /** What a block does in its own tick to who is by it (a fan's wind) a player's own game does there too: it's his own speed, no doing of the server's alone (stage 3447). */
    @WrapMethod(method = "tickBlockEntities", require = 0)
    private void claude$blocks(Operation<Void> game) {
        Level l = (Level) (Object) this; Runnable all = () -> game.call(); if (!l.isClientSide) for (var p : l.players()) if (p instanceof com.claudemod.entity.ClaudeEntity c) { Runnable in = all; all = () -> c.round(in); } all.run();
    }
}
