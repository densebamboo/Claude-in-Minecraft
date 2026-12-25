package com.claudemod.mixin;

import com.claudemod.test.OtherModSends;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Only for the test mod: what a mod keeps on each player, by methods it adds to the game's own class (stage 3434). Not in the jar that ships, as WornMixin. */
@Mixin(Player.class)
public abstract class KeepsMixin implements OtherModSends.Keeps {
    @Unique private boolean othermod$kept;
    @Override public boolean othermod$isKept() { return othermod$kept; }
    @Override public void items$setKept(boolean on) { othermod$kept = on; OtherModSends.wrote(on); }
}
