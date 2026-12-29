package com.claudemod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.authlib.GameProfile;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;

/** Claude wears his own orange skin, and any other of his kind the one named after them, if there is one (the game would otherwise give a player with no skin server Steve or Alex). */
@Mixin(value = PlayerInfo.class, priority = 900) // (before a pack's own mod that has a skin for him)
public abstract class ClaudeSkinMixin {
    @Unique private PlayerSkin claude$his; @Unique private boolean claude$looked;

    @Shadow public abstract GameProfile getProfile();

    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void claude$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        if (!claude$looked) {
            claude$looked = true; String name = getProfile().getName();
            if (name.matches("\\w+") && UUIDUtil.createOfflinePlayerUUID(name).equals(getProfile().getId())) { // (no account's id: nobody else can come by that name with it)
                ResourceLocation at = ResourceLocation.fromNamespaceAndPath("claude", "textures/entity/" + name.toLowerCase(Locale.ROOT) + ".png");
                if (Minecraft.getInstance().getResourceManager().getResource(at).isPresent()) claude$his = new PlayerSkin(at, null, null, null, PlayerSkin.Model.WIDE, false);
            }
        }
        if (claude$his != null) cir.setReturnValue(claude$his);
    }
}
