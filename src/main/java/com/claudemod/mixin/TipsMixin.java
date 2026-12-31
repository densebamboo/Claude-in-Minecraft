package com.claudemod.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.claudemod.body.Body;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** What the mods write under a thing's name they write in a player's game: here one of them asks for what no server has, and all the words were gone with it (main's pack, 12-31). He has them run on his own side (Client.under). Stage 3985. */
@Mixin(value = EventHooks.class, remap = false)
public abstract class TipsMixin {
    @Inject(method = "onItemTooltip", at = @At("HEAD"), cancellable = true)
    private static void claude$tip(ItemStack s, Player p, List<Component> l, TooltipFlag flag, Item.TooltipContext in, CallbackInfoReturnable<ItemTooltipEvent> c) { if (flag instanceof Body.Under) c.setReturnValue(new ItemTooltipEvent(s, p, l, flag, in)); }
}
