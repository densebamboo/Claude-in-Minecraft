package com.claudemod.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Whether somebody else still finds a seat on it: the game's own word, which it keeps to itself. */
@Mixin(Entity.class)
public interface RoomMixin {
    @Invoker("canAddPassenger") boolean claude$room(Entity who);
}
