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
    static final Act THROW = new Act("throw", "Throw something out of your pack: to a person or onto a spot, which you walk up to, or just down in front of you, where it goes back into your pack as you walk over it. Several things go in one call. What you wear, or have in your other hand, goes when there's none of it in your pack.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"one thing, or several: bone, string, stone_sword\"},\"count\":{\"type\":\"integer\",\"description\":\"of each; left out: all of it\"},\"to\":{\"type\":\"string\",\"description\":\"a person's name or x y z; left out: down in front of you\"}," + Order.WAY + "},\"required\":[\"what\"]}",
        (m, in) -> {
            int n = in.has("count") ? Math.max(1, in.get("count").getAsInt()) : Integer.MAX_VALUE; String what = Tools.str(in, "what"); if (Tools.str(in, "to").isEmpty()) return new Throw(what, n, null, null);
            Tools.Aim a = Tools.aim(m, in); return a.no() != null ? a.no() : new Throw(what, n, a.who(), a.who() == null ? a::at : () -> a.who().blockPosition());
        });
    static final Act HOLD = new Act("hold", "Take something from your pack in your hand, or in your other one (a shield, a torch, a totem). What was there goes back in your pack.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"\\\"\\\": nothing, an empty hand\"},\"other_hand\":{\"type\":\"boolean\"}},\"required\":[\"what\"]}",
        (m, in) -> new Hold(Tools.str(in, "what"), in.has("other_hand") && in.get("other_hand").getAsBoolean()));

    private static final class Throw implements Move {
        private final String what; private final String[] kinds; private final int count; private int at, left; private boolean any; private final List<String> none = new ArrayList<>(); private final Player who; private final Supplier<BlockPos> to; private final List<ItemEntity> out = new ArrayList<>(); private Walk walk; private int since, kept; private boolean stays; /** How far down he looks to throw it in there; whether it falls in whichever way the game's dice fall; how he got there: beside it, else anywhere it can be done from, and the last bit up to it. */ private Float down; private boolean sure; private int went, closer;
        Throw(String what, int count, Player who, Supplier<BlockPos> to) { this.what = what; kinds = what.strip().split("\\s*,\\s*"); left = this.count = count; this.who = who; this.to = to; }
        @Override public String now() { return walk != null ? walk.now() + " to throw " + what : "throwing " + what; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            String kind = kinds[at]; int slot = Place.slot(g, t -> Dig.named(t, kind)), on = slot >= 0 || any ? -1 : worn(g, kind);
            if (stays) return End.cant("the game doesn't let you drop your " + kind + (out.isEmpty() ? "" : "; what you named before it is out"));
            if (slot < 0 && on < 0) { if (!any) none.add(kind); left = 0; } // (all of it is out: what comes back isn't thrown again)
            if (left <= 0 && at + 1 < kinds.length) { at++; left = count; any = false; return null; } if (left <= 0 && out.isEmpty()) return End.cant("there's no " + String.join(", no ", none) + " on you");
            if (left <= 0) { // (who's thrown to can take it after two seconds: ItemEntity.pickupDelay)
                out.removeIf(e -> !e.isAlive()); if (who != null && !out.isEmpty() && ++since < 60) { k.look = who.getEyePosition(); return null; } if (who == null && ++since < 60 && out.stream().anyMatch(e -> !e.onGround())) return null; // (where it lies he knows once it's down)
                int back = has(g) - kept; String lies = out.isEmpty() ? "" : "it lies at " + Job.xyz(out.get(0).blockPosition()); if (!none.isEmpty()) lies += (lies.isEmpty() ? "" : "; ") + "there was no " + String.join(", no ", none) + " on you"; if (who == null) { var past = to == null ? null : out.stream().filter(e -> !in(e.position(), to.get())).findFirst().orElse(null); return past == null ? End.done(lies.isEmpty() ? "it's been picked up" : lies) : End.cant(lies.replaceFirst("^it lies at \\S+ \\S+ \\S+", "it lies at " + Job.xyz(past.blockPosition()) + ", not at " + Job.xyz(to.get()))); }
                return back > 0 ? End.cant(back + " of it came back to you, they haven't got that") : out.isEmpty() ? End.done("it's been picked up" + (lies.isEmpty() ? "" : "; " + lies)) : new End(out.stream().allMatch(i -> i.distanceTo(who) < 2.5), lies + String.format(java.util.Locale.ROOT, ", %.0f from them, not picked up yet", out.stream().mapToDouble(i -> i.distanceTo(who)).max().orElse(0)));
            }
            if (to != null && who == null) { if (walk == null && went == 0) walk = new Walk(to, 3, v -> Vec3.atBottomCenterOf(to.get()).subtract(v).horizontalDistance() < 1.1 && aims(g, v), true); if (walk != null) { End e = walk.tick(g, k); if (e == null) return null; walk = null; went++; if (!e.ok() && !aims(g, g.position())) { if (went > 1) return End.cant("you know no spot from which it falls in there: " + e.says()); walk = new Walk(to, 3, v -> aims(g, v), true); return null; } }
                if (!aims(g, g.position())) return End.cant("from where you stand it doesn't fall in there"); if (!sure && !g.horizontalCollision && closer++ < 12) { k.walk = Vec3.atBottomCenterOf(to.get()).subtract(g.position()).multiply(1, 0, 1); k.sneak = true; return null; } if (g.isShiftKeyDown()) return null; /* (upright again first: his hand is lower crouched) */ } // (right up to it, as a player does: from there all go in, from a block off 96 of 100, from three 70)
            else if (to != null && (g.position().distanceTo(Vec3.atBottomCenterOf(to.get())) > 3.2 || !free(g, g.position()))) { if (walk == null) walk = new Walk(to, 2.5, v -> free(g, v), false); End e = walk.tick(g, k); return e == null || e.ok() ? null : e; }
            walk = null; if (on < 0) k.slot = slot; k.exact = true; k.look = who != null ? who.getEyePosition() : to != null ? g.getEyePosition().add(Vec3.directionFromRotation(down, Keys.yaw(Vec3.atCenterOf(to.get()).subtract(g.position())))) : g.getEyePosition().add(g.getForward().multiply(1, 0, 1).normalize()).add(0, -0.5, 0);
            k.work = () -> { any = true; if (on >= 0) { Window.click(g, g.inventoryMenu, on, 1, net.minecraft.world.inventory.ClickType.THROW); stays = g.inventoryMenu.getSlot(on).hasItem(); left = 0; mine(g); return; } int had = g.getMainHandItem().getCount(); if (!g.drop(left >= had)) { stays = true; return; } left -= had - g.getMainHandItem().getCount(); kept = has(g); g.swing(InteractionHand.MAIN_HAND); mine(g); }; // (Q, a tick each; with Ctrl the whole stack)
            return null;
        }
        /** What he has just thrown is out there. */
        private void mine(ClaudeEntity g) { out.addAll(g.level().getEntitiesOfClass(ItemEntity.class, g.getBoundingBox().inflate(1), e -> e.getAge() == 0 && e.getOwner() == g && !out.contains(e))); }
        /** The slot of his own window where he wears that or has it in his other hand; -1: he doesn't. */
        private static int worn(ClaudeEntity g, String kind) { for (int i : new int[] {45, 5, 6, 7, 8}) if (Dig.named(g.inventoryMenu.getSlot(i).getItem(), kind)) return i; return -1; }
        private int has(ClaudeEntity g) { return g.getInventory().items.stream().filter(t -> java.util.Arrays.stream(kinds).anyMatch(n -> Dig.named(t, n))).mapToInt(net.minecraft.world.item.ItemStack::getCount).sum(); }
        /** Nothing between his eyes from there and them, or it falls back at his feet. */
        private boolean free(ClaudeEntity g, Vec3 from) {
            var h = g.level().clip(new net.minecraft.world.level.ClipContext(Dig.eye(g, from), who.getEyePosition(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)); return h.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
        }
        /** Whether it can come down in that cell or on it from there, and how he looks for that: the way most of the game's dice go in. (At a machine's basin he aimed at its middle from three off, and it lay before it: main, 12-25 00:03) */
        private boolean aims(ClaudeEntity g, Vec3 from) {
            Vec3 way = Vec3.atBottomCenterOf(to.get()).subtract(from); down = null; int most = 0; if (way.horizontalDistance() > 3.2 || Math.abs(way.y) > 4) return false;
            for (float a = -30; a <= 85; a += 5) { Vec3 v = Vec3.directionFromRotation(a, Keys.yaw(way)).scale(0.3).add(0, 0.1, 0), eye = Dig.eye(g, from).add(0, -0.3, 0); if (!falls(g, eye, v)) continue; int n = 1 + (int) DICE.stream().filter(d -> falls(g, eye, v.add(d))).count(); if (n > most) { most = n; down = a; } }
            sure = most > DICE.size(); return down != null;
        }
        /** The furthest off it goes from where he looks (Player.drop): a tenth up or down, a fiftieth to any side. */ private static final List<Vec3> DICE = java.util.stream.Stream.of(-0.1, 0.1).flatMap(y -> Direction.Plane.HORIZONTAL.stream().map(d -> new Vec3(d.getStepX() * 0.02, y, d.getStepZ() * 0.02))).toList();
        private boolean in(Vec3 at, BlockPos p) { return at.x >= p.getX() && at.x < p.getX() + 1 && at.z >= p.getZ() && at.z < p.getZ() + 1 && at.y > p.getY() - 0.1 && at.y < p.getY() + 1.6; }
        /** Thrown like that it comes to rest there, or gets into the water or lava there (ItemEntity.tick, by the game's own collisions). */
        private boolean falls(ClaudeEntity g, Vec3 at, Vec3 v) {
            BlockPos p = to.get(); var box = net.minecraft.world.entity.EntityType.ITEM.getDimensions().makeBoundingBox(at); boolean wet = !g.level().getFluidState(p).isEmpty();
            for (int n = 0; n < 60; n++) {
                v = v.add(0, -0.04, 0); Vec3 go = net.minecraft.world.entity.Entity.collideBoundingBox(null, v, box, g.level(), List.of()); box = box.move(go); at = at.add(go); boolean down = v.y < 0 && go.y != v.y; if (wet && BlockPos.containing(at).equals(p)) return true;
                double f = down ? g.level().getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z)).getBlock().getFriction() * 0.98 : 0.98; v = new Vec3(go.x != v.x ? 0 : v.x * f, go.y != v.y ? 0 : v.y * 0.98, go.z != v.z ? 0 : v.z * f); if (down && v.horizontalDistanceSqr() < 1e-4) return in(at, p);
            }
            return false;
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
