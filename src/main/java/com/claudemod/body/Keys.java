package com.claudemod.body;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * What a player's keyboard and mouse do in one tick. A move fills it in, the reflexes change what they need, then press() does it, once a tick: one owner of his feet, his eyes and his hands.
 * It allows what the game's own client allows and nothing more: eight directions round the way he faces, a fifth of his pace behind a shield, no hit while an item is in use.
 */
public final class Keys {
    /** Where to, in the world and not in W/A/S/D: a look turned elsewhere doesn't turn his way. */
    public Vec3 walk = Vec3.ZERO;
    /** The point his eyes are on; null: the way he goes. */
    public Vec3 look;
    /** His eyes have to be on it exactly (a hit, a shot): his way gives, up to 22.5 degrees. Else his eyes do. */
    public boolean exact;
    public boolean jump, sprint, sneak;
    /** He's to rest right there in the water: he doesn't tread it. */
    boolean rest;
    /** Off what carries him. That's the crouch key too: a reflex that crouches would throw him off his horse. */
    public boolean off;
    /** No key to walk with, and on purpose: his way needs the slide. */
    boolean coast;
    /** He's in the air as his way has it: a leap, a drop it has reckoned with. */
    boolean drops;
    /** He holds a key down himself, whichever: where that takes him through the air is his own doing. */
    boolean his;
    /** His way is along the top of the water: he breathes on it. */
    boolean top;
    /** There is no way on for what breath he has: up for more first. */
    boolean gasp;
    /** In how many ticks his way takes his head out of the water; 0: not as far as he has it. */
    int airs;
    /** The left button on that one. */
    public Entity hit;
    /** The one his move is fighting: when to hit that one is the move's, no reflex hits it before. */
    public Entity foe;
    /** The right button held, with that hand; null: let go. */
    public InteractionHand use;
    /** What the right button was at was cut short this tick: let go of, or another thing taken in that hand. */
    boolean dropped;
    /** A blow by his own key is due: the shield his body holds up comes down for it, or the click is lost (stage 3544). */
    boolean lowers;
    /** The slot of his inventory to have in his hand; over 8: fetched from his pack, which takes the tick. -1: as it is. */
    public int slot = -1;
    /** His hands' own work this tick (a dig's tick, a click), and what it is on: the same object while it's the same piece. */
    public Runnable work; public Object on;
    /** The click his next step stands on. Something else took it, or his hand is at something (a shield up, a meal): he crouches, or his feet go on over the edge (death 45). */
    Runnable floor;

    /** What of it Body.own holds against what's pressed in the end. */
    /** Why his blow didn't go out, if it didn't. */
    String kept; static final String SWEEPS = "your sword would have swept somebody beside it";
    Keys copy() { Keys k = new Keys(); k.walk = walk; k.jump = jump; k.sneak = sneak; k.use = use; k.hit = hit; k.slot = slot; k.work = work; return k; }

    public void press(ServerPlayer p) {
        if (walk == null) walk = Vec3.ZERO;
        if (p.getControlledVehicle() instanceof net.minecraft.world.entity.vehicle.Boat && (p.xxa != 0 || p.zza != 0) && (hit != null || work != null || use != null && !p.isUsingItem())) { walk = Vec3.ZERO; hit = null; work = null; use = null; } // (LocalPlayer.rideTick: with an oar out neither button does anything; he lets go of those first)
        var inv = p.getInventory(); boolean swapped = slot >= 0 && slot != inv.selected, using = p.isUsingItem();
        if (swapped && using && p.getUsedItemHand() == InteractionHand.MAIN_HAND) { p.stopUsingItem(); using = false; dropped = true; } // (a hotbar key drops what the right button was at)
        if (swapped && slot < 9) p.connection.handleSetCarriedItem(new ServerboundSetCarriedItemPacket(slot));
        else if (swapped && slot == Place.OTHER) { left(p, Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN); using = p.isUsingItem(); hit = null; work = null; use = null; } // (F: he walks on, his buttons have it the tick after. shortcut: a mod that forbids F leaves him pressing it; give up after a few when one does)
        else if (swapped) { feet(p, Vec3.ZERO, p.getYRot(), using); p.resetLastActionTime(); p.inventoryMenu.clicked(slot, inv.selected, ClickType.SWAP, p); return; } // (his pack open: no key walks or hits)
        float yaw = p.getYRot(), pitch = p.getXRot(); boolean go = walk.horizontalDistanceSqr() > 1e-6; float way = go ? yaw(walk) : yaw;
        if (look != null) { Vec3 d = look.subtract(p.getEyePosition()); yaw = yaw(p, look); pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())); }
        else if (go) { yaw = way; pitch = 0; }
        if (go && !exact) { float rel = Mth.wrapDegrees(way - yaw); yaw += rel - Math.round(rel / 45) * 45; }
        if (Client.of(p).turns(Mth.wrapDegrees(yaw - p.getYRot()), pitch - p.getXRot())) { yaw = p.getYRot(); pitch = p.getXRot(); }
        p.setYRot(yaw); p.setYHeadRot(yaw); p.setXRot(Mth.clamp(pitch, -90, 90)); if (p.getVehicle() != null) p.getVehicle().onPassengerTurned(p); /* (Entity.turn: in a boat no eyes go farther round than 105 degrees) */ if (look == null || !exact) offEndermen(p);
        if (hit != null && !using) { // (vanilla: a click while the right button is down is lost, so a hit comes the tick after it's let go. A hotbar key and a click go in one tick: with the old item's damage and charge, and what the new one does; stage 3510)
            if (hit instanceof Player) hit = null; else if (sweeps(p, hit) != null) { jump = true; hit = null; kept = SWEEPS; } // (off the ground no sword sweeps)
            Vec3 eye = p.getEyePosition(), at = eye.add(p.getLookAngle()); Entity on = hit == null ? null : on(p, eye, at, hit); var plant = hit == null || on != null ? null : plant(p, eye, at);
            if (hit != null && (on != null || plant != null) && !Client.of(p).asks(0, InteractionHand.MAIN_HAND)) { hit = null; kept = Client.of(p).taken; }
            else if (on != null) { Mob whole = on instanceof Mob m ? m : on instanceof net.neoforged.neoforge.entity.PartEntity<?> q && q.getParent() instanceof Mob m ? m : null; int red = whole == null ? 0 : whole.hurtTime; float had = whole == null ? 0 : whole.getHealth(); boolean open = whole != null && whole.invulnerableTime <= 10; p.connection.handleInteract(ServerboundInteractPacket.createAttackPacket(on, p.isShiftKeyDown())); if (whole != null && p instanceof com.claudemod.entity.ClaudeEntity g) Body.of(g).reflex.did(whole, open, whole.hurtTime > red || whole.getHealth() < had || !whole.isAlive()); Client.of(p).tells(new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(p, on), true); p.swing(InteractionHand.MAIN_HAND); if (p instanceof com.claudemod.entity.ClaudeEntity g) Body.of(g).struck = on; } // (what his crosshair is on he hits, and nothing else: death 8, the crystal through a gap in its cage, stage 3449; a pig through a cow and through tall grass, 3450)
            else if (plant != null) { String what = Way.name(p.level().getBlockState(plant.getBlockPos())); left(p, Action.START_DESTROY_BLOCK, plant.getBlockPos(), plant.getDirection()); p.swing(InteractionHand.MAIN_HAND); hit = null; kept = "your click went into the " + what + " in between, and that's gone now"; }
            else if (hit != null) { kept = reaches(p, hit) ? "your eyes were on something else just then" : "something is in between, or it's farther than your arm"; hit = null; } }
        if (using && use != p.getUsedItemHand() && (someone(p) == null || foe == null)) { if (someone(p) == null) left(p, Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN); else p.stopUsingItem(); dropped = true; } // (a shot let go at a person: never. In a fight he holds it till the line is clear; else he lets the string down, or it went off later, wherever he looked)
        else if (use != null && !using && !(p instanceof com.claudemod.entity.ClaudeEntity g && Body.of(g).left.digs())) for (InteractionHand h : InteractionHand.values()) { if (h == InteractionHand.OFF_HAND && use != h || !Client.of(p).asks(1, h)) break; var g = p instanceof com.claudemod.entity.ClaudeEntity c ? c : null; var pour = g == null ? null : com.claudemod.mind.Broken.aim(g); var r = click(p, h); if (g != null) com.claudemod.mind.Broken.poured(g, pour); swung(p, h, r); if (r.consumesAction()) break; } // (Minecraft.startUseItem: what's in his right hand first, his left gets what that leaves; and not in the tick he lets go of a dig)
        if (work != null && !p.isUsingItem()) work.run();
        if (floor != null && (work != floor || p.isUsingItem())) sneak = true;
        feet(p, go ? walk : Vec3.ZERO, yaw, p.isUsingItem());
    }

    /** What his last right click came to: the game keeps that to itself (HisClickMixin). */
    public static InteractionResult took;
    /** The right button on a block, in the air, on a creature (that very spot of it, then it as a whole), the left one and the drop and swap keys, taken by the server as it takes them from any player's game: its own checks (the spawn's protection, the world's border and top) and whatever other mods hang on a click are in it. */
    static InteractionResult click(ServerPlayer p, InteractionHand hand, BlockHitResult at) { took = InteractionResult.PASS; var his = Client.of(p).right(new PlayerInteractEvent.RightClickBlock(p, hand, at.getBlockPos(), at)); Seen.clicks = p instanceof com.claudemod.entity.ClaudeEntity g ? g : null; if (Seen.clicks != null) com.claudemod.mind.Mind.clicked(Seen.clicks, at.getBlockPos()); try { p.connection.handleUseItemOn(new ServerboundUseItemOnPacket(hand, at, 0)); } finally { Seen.clicks = null; } return his == null ? took : his; }
    static InteractionResult click(ServerPlayer p, InteractionHand hand) { took = InteractionResult.PASS; var his = Client.of(p).right(new PlayerInteractEvent.RightClickItem(p, hand)); p.connection.handleUseItem(new ServerboundUseItemPacket(hand, 0, p.getYRot(), p.getXRot())); return his == null ? took : his; }
    static InteractionResult click(ServerPlayer p, InteractionHand hand, Entity on, Vec3 spot) { took = InteractionResult.PASS; Client c = Client.of(p); var his = c.right(new PlayerInteractEvent.EntityInteractSpecific(p, hand, on, spot)); p.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(on, p.isShiftKeyDown(), hand, spot)); if (his == null) his = took; if (his.consumesAction()) return his; took = InteractionResult.PASS; his = c.right(new PlayerInteractEvent.EntityInteract(p, hand, on)); p.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(on, p.isShiftKeyDown(), hand)); return his == null ? took : his; }
    /** false: a mod on his side keeps that block from being dug. */
    static boolean left(ServerPlayer p, Action what, BlockPos at, Direction side) { boolean digs = what != Action.START_DESTROY_BLOCK || Client.of(p).digs(at, side, true); p.connection.handlePlayerAction(new ServerboundPlayerActionPacket(what, at, side)); return digs; }

    /** His arm goes with a click that did something, and his next blow's charge with it (ServerPlayer.swing). A client tells such a click by SUCCESS, the server by CONSUME, and that one is also for what's held down from there on (InteractionResult.sidedSuccess). shortcut: a bed and a loaded crossbow move no arm on a client either. */
    static void swung(ServerPlayer p, InteractionHand hand, net.minecraft.world.InteractionResult r) { if (r.shouldSwing() || r.consumesAction() && !p.isUsingItem()) p.swing(hand); }

    /** A blow at a sprint takes four tenths of his pace only where a player's own game sees the hit go through (Player.attack): a mob's copy there says it isn't hurt, the dragon's parts, a crystal and what one rides say it is. */
    public static boolean slows(Entity e) { return !(e instanceof LivingEntity) || e instanceof Player; }

    /** Crouched with no key held, or flat: the game does that where there's no room to stand. */
    static boolean low(ServerPlayer p) { return p.isVisuallyCrawling() || p.isCrouching() && !p.level().noCollision(p, p.getDimensions(Pose.STANDING).makeBoundingBox(p.position())); }
    /** Out of a block that came down in his side, towards the nearest free one beside it (LocalPlayer.moveTowardsClosestSpace). shortcut: not on paper (Ghost). */
    private static void out(ServerPlayer p, double x, double z) {
        var at = net.minecraft.core.BlockPos.containing(x, p.getY(), z); if (!chokes(p, at)) return; net.minecraft.core.Direction to = null; double least = 9;
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { double in = d.getAxis().choose(x - at.getX(), 0, z - at.getZ()), far = d.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE ? 1 - in : in; if (far < least && !chokes(p, at.relative(d))) { least = far; to = d; } }
        if (to != null) p.setDeltaMovement(p.getDeltaMovement().with(to.getAxis(), 0.1 * to.getAxisDirection().getStep()));
    }
    private static boolean chokes(ServerPlayer p, net.minecraft.core.BlockPos at) { var b = p.getBoundingBox(); return p.level().collidesWithSuffocatingBlock(p, new net.minecraft.world.phys.AABB(at.getX(), b.minY, at.getZ(), at.getX() + 1, b.maxY, at.getZ() + 1).deflate(1e-7)); }
    private void feet(ServerPlayer p, Vec3 dir, float yaw, boolean using) {
        double r = p.getBbWidth() * 0.35; out(p, p.getX() - r, p.getZ() + r); out(p, p.getX() - r, p.getZ() - r); out(p, p.getX() + r, p.getZ() - r); out(p, p.getX() + r, p.getZ() + r);
        boolean go = dir != Vec3.ZERO; int turn = go ? Math.round(Mth.wrapDegrees(yaw(dir) - yaw) / 45) : 0; // (eighths of a turn from the way he faces)
        float ahead = !go ? 0 : Math.signum(Math.round(Mth.cos(turn * Mth.PI / 4) * 10)), left = !go ? 0 : -Math.signum(Math.round(Mth.sin(turn * Mth.PI / 4) * 10)), slow = (p.isShiftKeyDown() /* (the key of the tick before: LocalPlayer.aiStep looks at how he stands before it reads the keys) */ || low(p)) && !p.isSwimming() && !p.getAbilities().flying ? (float) p.getAttributeValue(Attributes.SNEAKING_SPEED) : 1, pace = (using && !p.isPassenger() ? 0.2f : 1) * slow;
        if (p.isSprinting() && !sprint && ahead > 0) ahead = 0; // (a sprint that's on ends with W, not with its own key: a tick without. S ends it as it's pressed)
        boolean jump = this.jump, low = p.isPassenger() ? off : sneak; float[] mods = Client.of(p).steps(left * slow, ahead * slow, jump, low); if (mods != null) { left = mods[0] / slow; ahead = mods[1] / slow; jump = mods[2] != 0; low = mods[3] != 0; } // (what his mods made of his keys)
        p.zza = ahead * pace; p.xxa = left * pace; if (low != p.isShiftKeyDown()) p.resetLastActionTime(); p.setShiftKeyDown(low); if (p instanceof com.claudemod.entity.ClaudeEntity g) { g.flies(jump, low); g.winds(jump); } p.setJumping(jump); if (p.getControlledVehicle() instanceof net.minecraft.world.entity.vehicle.Boat b) b.setInput(left > 0, left < 0, ahead > 0, ahead < 0); // (LocalPlayer.rideTick)
        boolean wet = p.isInWater() || p.isInFluidType((f, high) -> p.canSwimInFluidType(f)), under = p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) || dives(p); /* (what a player's game reads as under water: his own isUnderWater is a tick older here) */
        boolean run = p.isSprinting() && p.isSwimming() ? wet && (ahead > 0 && fed(p) || p.onGround() || low) /* (flat on the bottom he stays so without W) */ : ahead > 0 && canSprint(p) && (p.isSprinting() || sprint && (ahead * pace >= 0.8f || under) && !p.isFallFlying() && (!p.isPassenger() || p.getVehicle().canSprint())) && !(p.horizontalCollision && !p.minorHorizontalCollision) && (!wet || under); if (run != p.isSprinting()) { p.resetLastActionTime(); p.setSprinting(run); } // (LocalPlayer.aiStep)
        var in = p.isInWater() ? net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value() : p.getMaxHeightFluidType(); if (low && !in.isAir() && p.canSwimInFluidType(in) && p.isAffectedByFluids()) p.sinkInFluid(in); // (the client sinks him)
    }
    /** What's left of that way in the tick W is let go of to end a sprint: sideways and back he goes on. */
    static Vec3 freed(Vec3 way, Float yaw) { int turn = yaw == null ? 0 : Math.round(Mth.wrapDegrees(yaw(way) - yaw) / 45); return turn == 0 ? null : Math.abs(turn) > 1 ? way : Vec3.directionFromRotation(0, yaw + 90 * turn); }
    /** The nearest to that way of the eight his keys take him, his eyes on the other. */
    static Vec3 eighth(Vec3 way, float yaw) { return Vec3.directionFromRotation(0, yaw + Math.round((yaw(way) - yaw) / 45) * 45); }
    /** The way he faces with his eyes on that point; straight up or down: as he does now. */
    static float yaw(ServerPlayer p, Vec3 look) { Vec3 d = look.subtract(p.getEyePosition()); return d.horizontalDistanceSqr() > 1e-8 ? yaw(d) : p.getYRot(); }
    static float yaw(Vec3 way) { return (float) Math.toDegrees(Math.atan2(-way.x, way.z)); }
    /** His eyes are under something one can swim in, from where they are now: a player's game asks that before their keys count in the same tick, his own a tick later (IEntityExtension.canStartSwimming, Entity.updateFluidOnEyes). */
    private static boolean dives(ServerPlayer p) { BlockPos at = BlockPos.containing(p.getEyePosition()); var in = p.level().getFluidState(at); return at.getY() + in.getHeight(p.level(), at) > p.getEyeY() && p.canSwimInFluidType(in.getFluidType()) && p.canSwimInFluidType(p.level().getFluidState(p.blockPosition()).getFluidType()); }
    /** He'd sprint with that key: what's in use and blindness keep one from starting, and end none that's on (LocalPlayer.aiStep). */
    static boolean canSprint(ServerPlayer p) { return p.isSprinting() ? fed(p) : fit(p) && !p.isUsingItem(); }
    /** How high what he sits on leaps, of a hundred, once the jump key has been down for that many ticks more (LocalPlayer.aiStep). */
    public static int up(int t) { return (int) ((t < 10 ? t * 0.1f : 0.8f + 0.2f / (t - 9)) * 100); }
    /** Hunger keeps nobody from it on a mount, or who may fly (LocalPlayer.hasEnoughFoodToStartSprinting). */
    private static boolean fed(ServerPlayer p) { return p.isPassenger() || p.getFoodData().getFoodLevel() > 6 || p.mayFly(); }
    /** The same but for what's in his hand this moment: a way is for longer than a meal, or a shield put up. */
    static boolean fit(ServerPlayer p) { return fed(p) && !p.hasEffect(MobEffects.BLINDNESS); }

    /** What of it a click or an arrow lands on: what's made of parts is struck on one of those, the dragon best on her head (all of a blow; a quarter anywhere else). */
    static Entity part(Vec3 eye, Entity e) { var all = e.getParts(); return all == null || all.length == 0 ? e : e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon d ? d.head : java.util.Arrays.stream(all).min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(eye))).get(); }
    /** The point of its box nearest his eyes: how far his hand has to get. */
    static Vec3 near(ServerPlayer p, Entity e) { return near(p.getEyePosition(), e); }
    static Vec3 near(Vec3 eye, Entity e) { var b = part(eye, e).getBoundingBox().inflate(e.getPickRadius() - 0.02); return new Vec3(Mth.clamp(eye.x, b.minX, b.maxX), Mth.clamp(eye.y, b.minY, b.maxY), Mth.clamp(eye.z, b.minZ, b.maxZ)); }
    /** Where his crosshair goes for a click: that point; on an enderman its legs, as low as his hand gets: one looked in the eyes from under 4 blocks is gone (EndermanLookForPlayerGoal). With something else before it: the nearest other point of it that's free, over a block or past a cow. */
    public static Vec3 aim(ServerPlayer p, Entity e) { return aim(p, p.getEyePosition(), e); }
    /** So near its eyes that an enderman takes it for a stare (EnderMan.isLookingAtMe). Its chest and the top of its head aren't: with its legs behind a block of his he stood before it for ten seconds and found nothing to hit; stage 3421. */
    private static boolean stares(Vec3 eye, Vec3 at, Entity e) { Vec3 to = e.getEyePosition().subtract(eye); return at.subtract(eye).normalize().dot(to.normalize()) > 1 - 0.025 / to.length(); }
    static Vec3 aim(ServerPlayer p, Vec3 eye, Entity e) {
        Entity part = part(eye, e); var b = part.getBoundingBox(); Vec3 at = near(eye, e); boolean legs = e instanceof net.minecraft.world.entity.monster.EnderMan; if (at.distanceToSqr(eye) < 1e-6) return b.getCenter(); // (he stands in it)
        double r = p.entityInteractionRange() - 0.05, flat = at.subtract(eye).horizontalDistance(), least = r * r; boolean far = at.distanceToSqr(eye) > least; if (legs) at = new Vec3(at.x, flat >= r ? e.getY() : Mth.clamp(eye.y - Math.sqrt(r * r - flat * flat), e.getY(), at.y), at.z);
        if (far /* (all of it. Its legs at just his arm's length were too far by a rounding, and with them behind a block he hit nothing) */ || on(p, eye, at, e) == part) return at; if (part != e && eye.y < b.minY) { Vec3 low = new Vec3(at.x, b.minY + 1e-4, at.z); if (on(p, eye, low, e) == part) return low; } /* (perched, the dragon's head lies inside her neck but for its underside: two hundredths over that a click goes in through the neck, for a quarter. Whether it gets the head even so goes by the order the game has her parts in; speedrun 12-26, death 13, stage 3541) */ Vec3 c = b.getCenter(), side = new Vec3(eye.z - c.z, 0, c.x - eye.x).normalize().scale(b.getXsize() * 0.45), best = at;
        for (int up = 0; up < 5; up++) for (int s = -1; s < 2; s++) { Vec3 q = new Vec3(c.x + side.x * s, b.minY + 0.05 + (b.getYsize() - 0.1) * up / 4, c.z + side.z * s); double d = q.distanceToSqr(eye); if ((best == at || d < least) && !(legs && stares(eye, q, e)) && on(p, eye, q, e) == part) { best = q; least = d; } }
        return best;
    }
    /** That one, or the part of it, that a click on that point lands on; null: on something else, or on nothing. */
    static Entity on(ServerPlayer p, Vec3 eye, Vec3 at, Entity e) { return com.claudemod.entity.life.FarSight.there(p.level(), net.minecraft.core.BlockPos.containing(eye), net.minecraft.core.BlockPos.containing(at)) && Held.aimed(p, eye, at) instanceof net.minecraft.world.phys.EntityHitResult h && (h.getEntity() == e || h.getEntity() instanceof net.neoforged.neoforge.entity.PartEntity<?> q && q.getParent() == e) ? h.getEntity() : null; }
    /** A creature stands before that point and takes the click (GameRenderer.pick); null: none. shortcut: with his eyes elsewhere, by where they all stand now. */
    static Entity before(ServerPlayer p, Vec3 eye, Vec3 at) { var h = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p, eye, at, new net.minecraft.world.phys.AABB(eye, at).inflate(1), x -> !x.isSpectator() && x.isPickable(), eye.distanceToSqr(at)); return h == null ? null : h.getEntity(); }
    /** Grass and the like in the way of that click, gone at a touch and nobody's: the click before the blow takes it. */
    private static net.minecraft.world.phys.BlockHitResult plant(ServerPlayer p, Vec3 eye, Vec3 at) { return Held.aimed(p, eye, at) instanceof net.minecraft.world.phys.BlockHitResult b && b.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && p.level().getBlockState(b.getBlockPos()) instanceof net.minecraft.world.level.block.state.BlockState s && s.canBeReplaced() && s.getDestroySpeed(p.level(), b.getBlockPos()) == 0 && !(p instanceof com.claudemod.entity.ClaudeEntity g && com.claudemod.entity.life.Owners.stays(g, b.getBlockPos()) != null) ? b : null; }
    /** What of his own movement goes along with what he throws or shoots (Projectile.shootFromRotation; a crossbow's bolt takes none). */
    public static Vec3 along(ServerPlayer p) { return p.getKnownMovement().multiply(1, p.onGround() ? 0 : 1, 1); }
    /** How far that has carried it after so many ticks. */
    static Vec3 along(ServerPlayer p, double ticks) { return along(p).scale(100 * (1 - Math.pow(0.99, ticks))); }
    /** The ticks what's in that slot takes to charge, once it's in his hand. */
    static double charge(ServerPlayer p, int slot) { double[] speed = {p.getAttributeBaseValue(Attributes.ATTACK_SPEED)}; if (slot >= 0) p.getInventory().getItem(slot).forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (a, m) -> { if (a.is(Attributes.ATTACK_SPEED) && m.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) speed[0] += m.amount(); }); return 20 / speed[0]; }
    /** In how many ticks a blow of his at it counts: what's in his hand is charged (a sword's 12.5 ticks come out as 0.99999994 on the twelfth), and it isn't red from the last one any more: for those ten it takes no other. (12-25: a mod had taken the cooldown away, he swung each tick, and his shield stayed down for it; stage 3458) */
    static int left(ServerPlayer p, Entity e, int slot) {
        if (slot < 0 || slot > 8 /* (out of his pack: that takes the tick, no blow goes along) */ || slot == p.getInventory().selected || smash(p, e) >= 0) return left(p, e);
        return charge(p, slot) < 10 ? 1 : left(p, e); // (the old item's blow goes along with the swap for nothing where the new one has to charge anyway; where it's ready the next tick, a mod's doing, that blow would only make it red for ten; stage 3514)
    }
    static int left(ServerPlayer p, Entity e) { if (smash(p, e) >= 0) return 0; float c = p.getAttackStrengthScale(0.5f); return Math.max(c > 0.999f ? 0 : (int) Math.ceil((1 - c) * p.getCurrentItemAttackStrengthDelay()), e instanceof LivingEntity l && l.getLastDamageSource() instanceof net.minecraft.world.damagesource.DamageSource d && d.getEntity() instanceof Player ? l.hurtTime : 0); }
    /** His eyes get round to it: in a boat not behind him (Boat.onPassengerTurned). shortcut: a mod's seat with a limit of its own is known by no number, a blow from it finds nothing and says so. */
    static boolean faces(Entity p, Vec3 at) { return !(p.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat b) || Math.abs(Mth.wrapDegrees(yaw(at.subtract(p.getEyePosition())) - b.getYRot())) <= 105; }
    /** A click gets to it, the client's own rule; or gets the grass out of the way first. */
    public static boolean reaches(ServerPlayer p, Entity e) { Vec3 eye = p.getEyePosition(), at = aim(p, eye, e); return faces(p, at) && eye.closerThan(near(eye, e), p.entityInteractionRange()) && (on(p, eye, at, e) != null || open(p, eye, at) && plant(p, eye, at) != null); }
    static boolean open(Entity p, Vec3 from, Vec3 to) { return com.claudemod.entity.life.FarSight.there(p.level(), net.minecraft.core.BlockPos.containing(from), net.minecraft.core.BlockPos.containing(to)) && p.level().clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS; }

    /** The slot of what makes a blow of his fall (a mace, by the game's own question to each item), or -1. It asks for no charge, so he swaps to it in the tick of the blow. It throws whoever stands within 3.5 of the one it hits: not beside a person. (Stage 3511) */
    static int smash(ServerPlayer p, Entity at) {
        int slot = -1; float most = 0; if (p.onGround() || p.fallDistance <= 0 || !p.level().getEntitiesOfClass(Player.class, at.getBoundingBox().inflate(3.5), o -> o != p).isEmpty()) return slot;
        for (int i = 0; i < 9; i++) { float b = p.getInventory().getItem(i).getItem().getAttackDamageBonus(at, 1, p.damageSources().playerAttack(p)); if (b > most) { most = b; slot = i; } } return slot < 0 || !reaches(p, at) ? -1 : slot;
    }

    /** Whom a hit on that one would sweep that he isn't fighting (a person, a pet, a villager, a calm enderman); null: nobody. The game's own conditions for a sweep (Player.attack). */
    static LivingEntity sweeps(ServerPlayer p, Entity target) {
        if (!p.getMainHandItem().canPerformAction(ItemAbilities.SWORD_SWEEP) || !p.onGround() || p.isSprinting() || p.getAttackStrengthScale(0.5f) <= 0.9f || p.walkDist - p.walkDistO >= p.getSpeed()) return null;
        for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, p.getMainHandItem().getSweepHitBox(p, target), m -> m != target && m != p && m.isAlive())) if (!(foe(p, m) && (hostile(m) || m.getType() == target.getType())) && p.distanceToSqr(m) < Mth.square(p.entityInteractionRange())) return m;
        return null;
    }
    /** What the game itself calls hostile. All else that's after him (a town's guard, a golem, a wolf) his body strikes only at his word, `fight`: it may be somebody's, and he may have a better way out of it. */
    static boolean hostile(Entity m) { return m instanceof Enemy || m.getType().getCategory() == net.minecraft.world.entity.MobCategory.MONSTER; }
    /** After him now, or a monster by nature: never a person, a pet, or a mob that only fights back and is calm. */
    static boolean foe(LivingEntity p, LivingEntity m) { return !(m instanceof Player) && !(m instanceof OwnableEntity o && o.getOwnerUUID() != null) && (m instanceof Mob a && a.getTarget() == p || m instanceof Enemy && !(m instanceof NeutralMob)); }

    /** With a shot drawn (a crossbow only loads): a person where he looks, within a block and a half of that line; or null. */
    static Player someone(ServerPlayer p) { var i = p.getUseItem().getItem(); if (!(i instanceof net.minecraft.world.item.ProjectileWeaponItem || i instanceof net.minecraft.world.item.TridentItem) || i instanceof net.minecraft.world.item.CrossbowItem) return null; Vec3 a = p.getEyePosition(), b = a.add(p.getViewVector(1).scale(3).add(along(p)).normalize().scale(64)); for (Player o : p.serverLevel().players()) if (o != p && !o.isSpectator() && o.getBoundingBox().inflate(1.5).clip(a, b).isPresent()) return o; return null; }
    /** Meeting an enderman's eyes sets it on him (vanilla: within 0.025 / distance of them, in sight): his eyes go under it. */
    private void offEndermen(ServerPlayer p) {
        for (var e : p.level().getEntitiesOfClass(net.minecraft.world.entity.monster.EnderMan.class, p.getBoundingBox().inflate(64), Entity::isAlive)) {
            Vec3 to = e.getEyePosition().subtract(p.getEyePosition()); double d = to.length(); if (p.getViewVector(1).dot(to.normalize()) > 1 - 0.0375 / d && p.hasLineOfSight(e)) p.setXRot(Math.min(90, p.getXRot() + 25)); }
    }
}
