package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.claudemod.entity.life.Owners;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** A building set down whole while the world runs (a mod's, /place, a structure block): no place event tells of it and no generated piece knows it, so its box goes on record. */
@Mixin(StructureTemplate.class)
public abstract class SetDownMixin {
    @Inject(method = "placeInWorld", at = @At("RETURN"))
    private void claude$down(ServerLevelAccessor level, BlockPos at, BlockPos pivot, StructurePlaceSettings how, RandomSource random, int flags, CallbackInfoReturnable<Boolean> done) {
        if (done.getReturnValueZ() && level instanceof ServerLevel running) Owners.down(running, ((StructureTemplate) (Object) this).getBoundingBox(how, at));
    }
}
