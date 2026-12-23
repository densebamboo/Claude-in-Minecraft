package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Out of his pack: into a hand, or thrown to somebody. */
final class Pack {
    private Pack() {}
    static final Act THROW = new Act("throw", "Throw something out of your pack: to a person or onto a spot, which you walk up to, or just down in front of you.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\"},\"count\":{\"type\":\"integer\",\"description\":\"left out: all of it\"},\"to\":{\"type\":\"string\",\"description\":\"a person's name or x y z; left out: down in front of you\"}},\"required\":[\"what\"]}",
        (m, in) -> {
            int n = in.has("count") ? Math.max(1, in.get("count").getAsInt()) : Integer.MAX_VALUE; String what = Tools.str(in, "what"); if (Tools.str(in, "to").isEmpty()) return new Throw(what, n, null, null);
            Tools.Aim a = Tools.aim(m, in); return a.no() != null ? a.no() : new Throw(what, n, a.who(), a.who() == null ? a::at : () -> a.who().blockPosition());
        });
    static final Act HOLD = new Act("hold", "Take something from your pack in your hand, or in your other one (a shield, a torch, a totem). What was there goes back in your pack.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"\\\"\\\": nothing, an empty hand\"},\"other_hand\":{\"type\":\"boolean\"}},\"required\":[\"what\"]}",
        (m, in) -> new Hold(Tools.str(in, "what"), in.has("other_hand") && in.get("other_hand").getAsBoolean()));

    private static final class Throw implements Move {
        private final String what; private int left; private final Player who; private final Supplier<BlockPos> to; private final List<ItemEntity> out = new ArrayList<>(); private Walk walk; private int since, kept; private boolean stays;
        Throw(String what, int count, Player who, Supplier<BlockPos> to) { this.what = what; left = count; this.who = who; this.to = to; }
        @Override public String now() { return walk != null ? walk.now() + " to throw " + what : "throwing " + what; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            int slot = Place.slot(g, t -> Dig.named(t, what)); if (slot < 0 && out.isEmpty()) return End.cant("there's no " + what + " in your pack");
            if (stays) return End.cant("the game doesn't let you drop your " + what);
            if (slot < 0) left = 0; // (all of it is out: what comes back isn't thrown again)
            if (left <= 0) { // (who's thrown to can take it after two seconds: ItemEntity.pickupDelay)
                out.removeIf(e -> !e.isAlive()); if (who != null && !out.isEmpty() && ++since < 60) { k.look = who.getEyePosition(); return null; }
                int back = has(g) - kept; String lies = out.isEmpty() ? "" : "it lies at " + Job.xyz(out.get(0).blockPosition()); if (who == null) return End.done(lies.isEmpty() ? "it's been picked up" : lies);
                return back > 0 ? End.cant(back + " of it came back to you, they haven't got that") : out.isEmpty() ? End.done("it's been picked up") : new End(out.stream().allMatch(i -> i.distanceTo(who) < 2.5), lies + String.format(java.util.Locale.ROOT, ", %.0f from them, not picked up yet", out.stream().mapToDouble(i -> i.distanceTo(who)).max().orElse(0)));
            }
            if (to != null && (g.position().distanceTo(Vec3.atBottomCenterOf(to.get())) > 3.2 || !free(g, g.position()))) { if (walk == null) walk = new Walk(to, 2.5, v -> free(g, v), false, false); End e = walk.tick(g, k); return e == null || e.ok() ? null : e; }
            walk = null; k.slot = slot; k.exact = true; k.look = who != null ? who.getEyePosition() : to != null ? Vec3.atCenterOf(to.get()) : g.getEyePosition().add(g.getForward().multiply(1, 0, 1).normalize()).add(0, -0.5, 0);
            k.work = () -> { int had = g.getMainHandItem().getCount(); if (!g.drop(left >= had)) { stays = true; return; } left -= had - g.getMainHandItem().getCount(); kept = has(g); g.swing(InteractionHand.MAIN_HAND, true); out.addAll(g.level().getEntitiesOfClass(ItemEntity.class, g.getBoundingBox().inflate(1), e -> e.getAge() == 0 && e.getOwner() == g && !out.contains(e))); }; // (Q, a tick each; with Ctrl the whole stack)
            return null;
        }
        private int has(ClaudeEntity g) { return g.getInventory().items.stream().filter(t -> Dig.named(t, what)).mapToInt(net.minecraft.world.item.ItemStack::getCount).sum(); }
        /** Nothing between his eyes from there and them, or it falls back at his feet. */
        private boolean free(ClaudeEntity g, Vec3 from) {
            BlockPos p = to.get(); var h = g.level().clip(new net.minecraft.world.level.ClipContext(from.add(0, g.getEyeHeight(), 0), who != null ? who.getEyePosition() : Vec3.atCenterOf(p), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
            return h.getType() == net.minecraft.world.phys.HitResult.Type.MISS || who == null && h.getBlockPos().equals(p);
        }
    }

    private static final class Hold implements Move {
        private final String what; private final boolean other; private boolean tried;
        Hold(String what, boolean other) { this.what = what; this.other = other; }
        @Override public String now() { return "taking " + (what.isEmpty() ? "nothing" : what) + " in your " + (other ? "other " : "") + "hand"; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            if (Dig.named(other ? g.getOffhandItem() : g.getMainHandItem(), what)) return End.done("your " + (other ? "other hand" : "hand") + ": " + Stacks.say(other ? g.getOffhandItem() : g.getMainHandItem()));
            if (tried) return End.cant("the game doesn't let you change hands with that");
            int slot = Place.slot(g, t -> Dig.named(t, what)); boolean off = Dig.named(g.getOffhandItem(), what); if (slot < 0 && !off) return End.cant(what.isEmpty() ? "your pack is full: no empty hand" : "there's no " + what + " on you");
            if (slot >= 0) k.slot = slot; if (slot < 0 || other) k.work = () -> { tried = true; g.connection.handlePlayerAction(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN)); }; // (F)
            return null;
        }
    }
}
