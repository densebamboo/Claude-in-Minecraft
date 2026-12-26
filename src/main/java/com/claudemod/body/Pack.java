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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Out of his pack: into a hand, or thrown to somebody. */
final class Pack {
    private Pack() {}
    static final Act THROW = new Act("throw", "Throw something out of your pack: to a person or onto a spot, which you walk up to, or just in front of you (to another side, with a wall there): two seconds later it goes back into your pack when you're within a block of it. Several things go in one call. What you wear, or have in your other hand, goes when there's none of it in your pack.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"one thing, or several: bone, string, stone_sword\"},\"count\":{\"type\":\"integer\",\"description\":\"of each; left out: all of it\"},\"to\":{\"type\":\"string\",\"description\":\"a person's name or x y z; left out: in front of you\"}," + Order.WAY + "},\"required\":[\"what\"]}",
        (m, in) -> {
            int n = in.has("count") ? Math.max(1, in.get("count").getAsInt()) : Integer.MAX_VALUE; String what = Tools.str(in, "what"); if (Tools.str(in, "to").isEmpty()) return new Throw(what, n, null, null);
            Tools.Aim a = Tools.aim(m, in); return a.no() != null ? a.no() : new Throw(what, n, a.who(), a.who() == null ? a::at : () -> a.who().blockPosition());
        });
    static final Act HOLD = new Act("hold", "Take something from your pack in your hand, or in your other one (a shield, a torch, a totem). What was there goes back in your pack. Of several that differ only in their wear you get the least worn.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"\\\"\\\": nothing, an empty hand\"},\"other_hand\":{\"type\":\"boolean\"}},\"required\":[\"what\"]}",
        (m, in) -> new Hold(Tools.str(in, "what"), in.has("other_hand") && in.get("other_hand").getAsBoolean()));

    private static final class Throw implements Move {
        private final String what; private final String[] kinds; private final int count; private int at, left; private boolean any; private final List<String> none = new ArrayList<>(); private final Player who; private final Supplier<BlockPos> to; private final List<ItemEntity> out = new ArrayList<>(); private Walk walk; private int since, kept; private String lost; private boolean stays; /** How far down he looks to throw it in there; whether it falls in whichever way the game's dice fall; how he got there: two off, on open floor, else beside it, else anywhere it can be done from, and the last bit up to it. */ private Float down; private boolean sure, open; private int went, closer; /** No place named: to which side. */ private Vec3 side;
        Throw(String what, int count, Player who, Supplier<BlockPos> to) { this.what = what; kinds = what.strip().split("\\s*,\\s*"); left = this.count = count; this.who = who; this.to = to; }
        @Override public String now() { return walk != null ? walk.now() + " to throw " + what : "throwing " + what; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            String kind = kinds[at]; int slot = Place.slot(g, t -> Dig.named(t, kind)), on = slot == Place.OTHER ? 45 : slot >= 0 || any ? -1 : worn(g, kind);
            if (stays) return End.cant("the game doesn't let you drop your " + kind + (out.isEmpty() ? "" : "; what you named before it is out"));
            if (slot < 0 && on < 0) { if (!any) none.add(kind); left = 0; } // (all of it is out: what comes back isn't thrown again)
            if (left <= 0 && at + 1 < kinds.length) { at++; left = count; any = false; return null; } if (left <= 0 && out.isEmpty()) return End.cant("there's no " + String.join(", no ", none) + " on you");
            if (left <= 0) { // (who's thrown to can take it after two seconds: ItemEntity.pickupDelay)
                for (ItemEntity e : List.copyOf(out)) if (!e.isAlive()) { out.remove(e); String no = PickUp.lost(g, e); if (no != null) lost = no + ", at " + Job.xyz(e.blockPosition()); else if (e.getItem().isEmpty() && !Job.taken(g, e)) out.addAll(g.level().getEntitiesOfClass(ItemEntity.class, e.getBoundingBox().inflate(0.6, 0.1, 0.6), i -> !out.contains(i) && java.util.Arrays.stream(kinds).anyMatch(n -> Dig.named(i.getItem(), n)))); } // (into one of its kind that lay there: that's where it is)
                if (who != null && !out.isEmpty() && ++since < 60) { k.look = who.getEyePosition(); return null; } if (who == null && ++since < 60 && out.stream().anyMatch(e -> !e.onGround())) return null; // (where it lies he knows once it's down)
                int back = has(g) - kept; String lies = out.isEmpty() ? "" : "it lies at " + Job.xyz(out.get(0).blockPosition()); if (lost != null) lies += (lies.isEmpty() ? "" : "; ") + lost; if (!none.isEmpty()) lies += (lies.isEmpty() ? "" : "; ") + "there was no " + String.join(", no ", none) + " on you"; if (who == null && out.stream().anyMatch(e -> back(g, g.position(), e.position()))) lies += "; that's in your reach: if you stay it's back in your pack in two seconds"; if (who == null) { var past = to == null ? null : out.stream().filter(e -> !in(e.position(), to.get())).findFirst().orElse(null); return past == null || open ? End.done(lies.isEmpty() ? "it's been picked up" : lies) : End.cant(lies.replaceFirst("^it lies at \\S+ \\S+ [-\\d]+", "it lies at " + Job.xyz(past.blockPosition()) + ", not at " + Job.xyz(to.get()))); }
                return back > 0 ? End.cant(back + " of it came back to you, they haven't got that") : lost != null ? End.cant(lies + "; they haven't got that") : out.isEmpty() ? End.done("it's been picked up" + (lies.isEmpty() ? "" : "; " + lies)) : new End(out.stream().allMatch(i -> i.distanceTo(who) < 2.5), lies + String.format(java.util.Locale.ROOT, ", %.0f from them, not picked up yet", out.stream().mapToDouble(i -> i.distanceTo(who)).max().orElse(0)));
            }
            if (to != null && who == null) { if (walk == null && went == 0 && !Direction.Plane.HORIZONTAL.stream().flatMap(d -> java.util.stream.Stream.of(to.get().relative(d, 2), to.get().relative(d, 2).above())).anyMatch(p -> clear(g, Vec3.atBottomCenterOf(p)))) went = 1; if (walk == null && went < 2) walk = went == 0 ? new Walk(to, 3, v -> clear(g, v), true).known(true) : new Walk(to, 3, v -> Vec3.atBottomCenterOf(to.get()).subtract(v).horizontalDistance() < 1.1 && aims(g, v), true); if (walk != null) { End e = walk.tick(g, k); if (e == null) return null; walk = null; if (went++ == 0) { if (!e.ok()) return null; went = 2; } if (!e.ok() && !aims(g, g.position())) { if (went > 2) return End.cant("you know no spot from which it falls in there: " + e.says()); walk = new Walk(to, 3, v -> aims(g, v), true); return null; } }
                open = clear(g, g.position()); if (down == null) return End.cant("from where you stand it doesn't fall in there"); if (!open && !sure && !g.horizontalCollision && closer++ < 12) { k.walk = Vec3.atBottomCenterOf(to.get()).subtract(g.position()).multiply(1, 0, 1); k.sneak = true; return null; } if (g.isShiftKeyDown()) return null; /* (upright again first: his hand is lower crouched) */ } // (right up to it, as a player does at a machine: from there all go in, from a block off 96 of 100, from three 70. But from there it's back in his pack two seconds later when nothing takes it: on open floor from two off, 98 of 100, the rest right beside it)
            else if (to != null && (g.position().distanceTo(Vec3.atBottomCenterOf(to.get())) > 3.2 || !free(g, g.position()))) { if (walk == null) walk = new Walk(to, 2.5, v -> free(g, v), false); End e = walk.tick(g, k); return e == null || e.ok() ? null : e; }
            walk = null; if (to == null && side == null) { Vec3 f = Vec3.directionFromRotation(0, g.getYRot()); side = java.util.stream.Stream.of(f, f.reverse(), f.yRot((float) Math.PI / 2), f.yRot((float) -Math.PI / 2)).filter(s -> { Vec3 at = rests(g, Dig.eye(g, g.position()).add(0, -0.3, 0), s.scale(0.3).add(0, 0.1, 0)); return at == null || !back(g, g.position(), at) && g.level().getFluidState(BlockPos.containing(at)).isEmpty(); }).findFirst().orElse(f); } // (at a tunnel's end it fell back to his feet, and he had it all again)
            if (on < 0) k.slot = slot; k.exact = true; k.look = who != null ? who.getEyePosition() : to != null ? g.getEyePosition().add(Vec3.directionFromRotation(down, Keys.yaw(Vec3.atCenterOf(to.get()).subtract(g.position())))) : g.getEyePosition().add(side); // (level it lies 3.3 off, and past a furnace he sets down two off: that would push it back to him)
            k.work = () -> { any = true; if (on >= 0) { var s = g.inventoryMenu.getSlot(on); int was = s.getItem().getCount(); Window.click(g, g.inventoryMenu, on, left >= was ? 1 : 0, net.minecraft.world.inventory.ClickType.THROW); int gone = was - s.getItem().getCount(); stays = gone == 0; left -= gone; kept = has(g); mine(g); return; } int had = g.getMainHandItem().getCount(); if (!g.drop(left >= had)) { stays = true; return; } left -= had - g.getMainHandItem().getCount(); kept = has(g); g.swing(InteractionHand.MAIN_HAND); mine(g); }; // (Q, a tick each; with Ctrl the whole stack)
            return null;
        }
        /** What he has just thrown is out there. */
        private void mine(ClaudeEntity g) { out.addAll(g.level().getEntitiesOfClass(ItemEntity.class, g.getBoundingBox().inflate(1), e -> e.getAge() == 0 && e.getOwner() == g && !out.contains(e))); }
        /** The slot of his own window where he wears that; -1: he doesn't. */
        private static int worn(ClaudeEntity g, String kind) { for (int i : new int[] {5, 6, 7, 8}) if (Dig.named(g.inventoryMenu.getSlot(i).getItem(), kind)) return i; return -1; }
        private int has(ClaudeEntity g) { return Place.has(g).stream().filter(t -> java.util.Arrays.stream(kinds).anyMatch(n -> Dig.named(t, n))).mapToInt(net.minecraft.world.item.ItemStack::getCount).sum(); }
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
        /** From there it doesn't come back to him, whichever way the dice fall, and what misses that cell lies on the same floor beside it. */
        private boolean clear(ClaudeEntity g, Vec3 from) {
            if (!aims(g, from) || !g.level().getFluidState(to.get()).isEmpty()) return false;
            Vec3 v = Vec3.directionFromRotation(down, Keys.yaw(Vec3.atBottomCenterOf(to.get()).subtract(from))).scale(0.3).add(0, 0.1, 0), eye = Dig.eye(g, from).add(0, -0.3, 0), mid = rests(g, eye, v);
            return DICE.stream().map(d -> rests(g, eye, v.add(d))).allMatch(at -> at != null && Math.abs(at.y - mid.y) < 0.1 && !back(g, from, at));
        }
        /** Lying there it's in his reach from there, and goes back into his pack (Player.aiStep). */
        private static boolean back(ClaudeEntity g, Vec3 from, Vec3 at) { return g.getBoundingBox().move(from.subtract(g.position())).inflate(1, 0.5, 1).intersects(net.minecraft.world.entity.EntityType.ITEM.getDimensions().makeBoundingBox(at)); }
        private boolean in(Vec3 at, BlockPos p) { return at.x >= p.getX() && at.x < p.getX() + 1 && at.z >= p.getZ() && at.z < p.getZ() + 1 && at.y > p.getY() - 0.1 && at.y < p.getY() + 1.6; }
        private boolean falls(ClaudeEntity g, Vec3 at, Vec3 v) { Vec3 there = rests(g, at, v); return there != null && in(there, to.get()); }
        /** Where it comes to rest, thrown like that, or gets into the water or lava of that place; null: not in three seconds (ItemEntity.tick, by the game's own collisions). */
        private Vec3 rests(ClaudeEntity g, Vec3 at, Vec3 v) {
            BlockPos p = to == null ? null : to.get(); var box = net.minecraft.world.entity.EntityType.ITEM.getDimensions().makeBoundingBox(at); boolean wet = p != null && !g.level().getFluidState(p).isEmpty();
            for (int n = 0; n < 60; n++) {
                v = v.add(0, -0.04, 0); Vec3 go = net.minecraft.world.entity.Entity.collideBoundingBox(null, v, box, g.level(), List.of()); box = box.move(go); at = at.add(go); boolean down = v.y < 0 && go.y != v.y; if (wet && BlockPos.containing(at).equals(p)) return at;
                double f = down ? g.level().getBlockState(BlockPos.containing(at.x, at.y - 0.5, at.z)).getBlock().getFriction() * 0.98 : 0.98; v = new Vec3(go.x != v.x ? 0 : v.x * f, go.y != v.y ? 0 : v.y * 0.98, go.z != v.z ? 0 : v.z * f); if (down && v.horizontalDistanceSqr() < 1e-4) return at;
            }
            return null;
        }
    }

    /** The same thing but for its wear: no word of his tells the two apart. */
    private static boolean like(ItemStack a, ItemStack b) { a = a.copy(); a.setDamageValue(b.getDamageValue()); return ItemStack.isSameItemSameComponents(a, b); }

    private static final class Hold implements Move {
        private final String what; private final boolean other; private boolean tried;
        Hold(String what, boolean other) { this.what = what; this.other = other; }
        @Override public String now() { return "taking " + (what.isEmpty() ? "nothing" : what) + " in your " + (other ? "other " : "") + "hand"; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            var inv = g.getInventory(); ItemStack in = other ? g.getOffhandItem() : g.getMainHandItem(); boolean has = Dig.named(in, what); int slot = Place.slot(g, t -> Dig.named(t, what)), fresh = -1; ItemStack first = has ? in : slot < 0 ? ItemStack.EMPTY : inv.getItem(slot);
            int worn = first.getDamageValue(); for (int i : Place.SLOTS) if (inv.getItem(i).getDamageValue() < worn && like(first, inv.getItem(i))) { fresh = i; worn = inv.getItem(i).getDamageValue(); }
            if (has && (fresh < 0 || tried)) { var more = java.util.stream.Stream.concat(inv.items.stream(), inv.offhand.stream()).filter(t -> t != in && t.isDamageableItem() && Dig.named(t, what)).map(Stacks::say).toList(); return End.done("your " + (other ? "other hand" : "hand") + ": " + Stacks.say(in) + (more.isEmpty() ? "" : (in.isDamaged() ? "" : ", " + in.getMaxDamage() + " uses left") + "; also on you: " + String.join(", ", more))); }
            if (tried) return End.cant("the game doesn't let you change hands with that");
            int from = fresh >= 0 ? fresh : slot; if (from < 0) return End.cant(what.isEmpty() ? "your pack is full: no empty hand" : "there's no " + what + " on you");
            if (other) k.work = () -> { tried = true; var m = g.containerMenu; m.findSlot(inv, from).ifPresent(i -> Window.click(g, m, i, Place.OTHER, net.minecraft.world.inventory.ClickType.SWAP)); }; // (F over it in his open pack: his hand stays as it is. Through his hand it left him with the shield in it instead of the hammer he was about to use, main 12-25 23:53)
            else if (from != Place.OTHER) k.slot = from; else k.work = () -> { tried = true; g.connection.handlePlayerAction(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN)); }; // (F)
            return null;
        }
    }
}
