package com.claudemod.entity.life;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.goals.CombatBrain;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Would this hurt a player, a pet, a villager or anything calm? Asked where every one of his clicks and shots leaves his hand
 * (ClaudeEntity.releaseUsingItem, useHeld, useOnAt), whoever had the idea: a hand held back, a reflex like the sword's sweep (CombatBrain.sweepBystander), never a price.
 * The step that wanted it hears who is in the way (ClaudeEntity.heldBack) and can go again once they aren't.
 */
public final class Harm {
    private Harm() {}

    /** Someone he never hurts: a player the game lets be hurt, a pet of anyone's, a villager. */
    static boolean person(ClaudeEntity g, LivingEntity e) { return e instanceof Player p ? !p.getAbilities().invulnerable : e instanceof OwnableEntity o && o.getOwnerUUID() != null || e instanceof net.minecraft.world.entity.npc.AbstractVillager; }
    /** Nothing of his to fight: no foe (CombatBrain.foe). */
    static boolean calm(ClaudeEntity g, LivingEntity e) { return !CombatBrain.foe(g, e) && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand); }
    /** Those there he can know of: seen, heard, or with nothing between. Players off the list of who's in this world too: on land that has only just been ordered (a portal, a teleport) the game's search for creatures finds nobody yet, though the blocks are there (12-23, 14:03:33: lava at somebody's feet). */
    private static java.util.List<LivingEntity> near(ClaudeEntity g, AABB box, java.util.function.Predicate<LivingEntity> which) {
        java.util.function.Predicate<LivingEntity> knows = e -> e != g && e.isAlive() && which.test(e) && knows(g, e);
        var out = g.level().getEntitiesOfClass(LivingEntity.class, box, knows); for (Player p : g.level().players()) if (p.getBoundingBox().intersects(box) && !out.contains(p) && knows.test(p)) out.add(p);
        return out;
    }

    /** Who letting go of what he has drawn would hit, or null. */
    public static LivingEntity release(ClaudeEntity g) {
        ItemStack s = g.getUseItem(); int drawn = g.getTicksUsingItem();
        if (s.getItem() instanceof BowItem) { double f = BowItem.getPowerForTime(drawn); return f < 0.1 ? null : along(g, 3 * f, 0.05, 0.99, 0).hit(); }
        return s.getItem() instanceof TridentItem && drawn >= 10 ? along(g, 2.5, 0.05, 0.99, 0).hit() : null;
    }
    /** Beside whom a shot he hits back that way would go off: at them, or against the ground within its blast of them. Or null. (A ghast's, sent down a slope past the one he was with: main, 12-28 03:21; stage 3987) */
    public static LivingEntity batted(ClaudeEntity g, Vec3 from, Vec3 way) {
        Vec3 to = g.level().clip(new net.minecraft.world.level.ClipContext(from, from.add(way.scale(64)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g)).getLocation();
        return near(g, new AABB(from, to).inflate(4), e -> person(g, e)).stream().filter(e -> e.getBoundingBox().inflate(0.8).clip(from, to).isPresent() || e.position().distanceTo(to) < 4).findFirst().orElse(null);
    }
    /** Who a click with what he holds would hurt (at that cell's face, or null: along his look), or null. */
    public static LivingEntity click(ClaudeEntity g, net.minecraft.world.phys.BlockHitResult at) { return click(g, g.getMainHandItem(), at); }
    public static LivingEntity click(ClaudeEntity g, ItemStack s, net.minecraft.world.phys.BlockHitResult at) {
        if (at == null && s.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(s)) return along(g, 3.15, 0.05, 0.99, 0).hit();
        if (at == null && s.getItem() instanceof net.minecraft.world.item.BucketItem b && b.content.is(net.minecraft.tags.FluidTags.LAVA)) return lava(g);
        if (at != null && (s.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.FIRESTARTER_LIGHT) || s.getItem() instanceof net.minecraft.world.item.FireChargeItem)) return fire(g, at);
        if (at == null && s.getItem() instanceof net.minecraft.world.item.ThrowablePotionItem) return splash(g, s);
        return null;
    }
    /**
     * The player that block may not go from under, or null. Known to him or not: it's their life, no sense of his. Whoever stands on it; and over a fall that hurts whoever is above it in a hop, crouched over its edge, or on it within a step or two and half a second of their way.
     * (main, 12-28 02:24: he took his bridge over lava back from below, they were on it, and died. Stage 3588)
     */
    public static Player on(ClaudeEntity g, BlockPos p) { return on(g, p, FarSight.shown(g, p)); }
    /** cell: where he sees it. (A ship's block lies elsewhere, and who stands on it stands there.) */
    public static Player on(ClaudeEntity g, BlockPos p, BlockPos cell) {
        for (Player e : g.level().players()) if (falls(g, e) && (e.isSupportedBy(p) || !p.equals(cell) && new AABB(cell).inflate(0.3, 0.6, 0.3).contains(e.position()) || over(e, cell, 2) && deep(g.level(), cell))) return e;
        return null;
    }
    /** Somebody a fall would hurt. */
    public static boolean falls(ClaudeEntity g, Player e) { return e != g && e.isAlive() && person(g, e); }
    /** Their feet are over that block, as high as a hop from a step up, or that far beside it, and he could get onto it (sand on it goes down with it). */
    public static boolean over(Player e, BlockPos p, double beside) {
        var l = e.level(); if (!p.closerToCenterThan(e.position(), 16)) return false; while (l.getBlockState(p.above()).getBlock() instanceof net.minecraft.world.level.block.Fallable) p = p.above(); if (l.getBlockState(p.above()).isCollisionShapeFullBlock(l, p.above())) return false;
        AABB feet = e.getBoundingBox().setMaxY(e.getY()); if (beside > 0) feet = feet.expandTowards(e.getKnownMovement().multiply(10, 0, 10)); return new AABB(p).inflate(beside, 0, beside).setMinY(p.getY() + (beside > 0 ? -0.01 : 0.99)).setMaxY(p.getY() + 3.3).intersects(feet);
    }
    /** What a fall from on top of that block with it gone comes to: more than three down, lava, or nothing to land on. */
    public static boolean deep(net.minecraft.world.level.Level l, BlockPos p) {
        for (int n = 1; p.getY() - n >= l.getMinBuildHeight(); n++) { var s = l.getBlockState(p.below(n)); if (!s.getFluidState().isEmpty()) return s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA); if (!s.getCollisionShape(l, p.below(n)).isEmpty()) return n > 3; }
        return true;
    }
    /** He can know of them: seen, heard, or with nothing between. */
    public static boolean knows(ClaudeEntity g, LivingEntity e) { return g.sees(e) || Perception.aware(g, e); }
    /** Why that block stays, in words for him; of somebody he can't know of not that there is anybody. */
    public static String stays(ClaudeEntity g, Player e, BlockPos p, String it) { return !knows(g, e) ? it + " can't go just now" : e.getName().getString() + (e.isSupportedBy(p) ? " stands on " + it : " is right by " + it + ", and with it gone they could fall"); }
    /** Asked once more as the game breaks it, whoever of him is at it. */
    public static void onBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) {
        if (!(e.getPlayer() instanceof ClaudeEntity g)) return; Player on = on(g, e.getPos()); if (on == null) return;
        e.setCanceled(true); com.claudemod.ClaudeMod.LOGGER.info("[Claude harm] {} at {} stays: it would go from under {}, at {} (Harm.onBreak)", com.claudemod.director.Knowledge.id(e.getState().getBlock()), e.getPos().toShortString(), on.getName().getString(), on.position());
    }
    /** Who a harmful bottle thrown down his look would splash: within 4 of where it breaks (a lingering one's cloud: 3), as the game shares it out. One with nothing harmful in it is anyone's. */
    private static LivingEntity splash(ClaudeEntity g, ItemStack s) {
        var in = s.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS); if (in == null) return null; boolean harms = false; for (var e : in.getAllEffects()) harms |= e.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL; if (!harms) return null;
        Flight f = along(g, 0.5, 0.05, 0.99, -20); if (f.hit() != null) return f.hit(); Vec3 at = f.end(); // (ThrowablePotionItem: 20 degrees up, half a block a tick)
        return near(g, new AABB(at, at).inflate(4.5, 2.5, 4.5), e -> e.isAffectedByPotions() && (person(g, e) || calm(g, e)) && e.distanceToSqr(at) < 20).stream().findFirst().orElse(null);
    }
    /** Who a fire lit at that face would burn: whoever stands in its cell or touches it. A campfire or a candle lit, or a portal's frame, is no fire; TNT is lit with nobody inside its blast. */
    private static LivingEntity fire(ClaudeEntity g, net.minecraft.world.phys.BlockHitResult at) {
        var l = g.level(); var on = l.getBlockState(at.getBlockPos()); BlockPos p = at.getBlockPos().relative(at.getDirection());
        if (net.minecraft.world.level.block.CampfireBlock.canLight(on) || net.minecraft.world.level.block.CandleBlock.canLight(on) || net.minecraft.world.level.block.CandleCakeBlock.canLight(on)) return null;
        boolean tnt = on.getBlock() instanceof net.minecraft.world.level.block.TntBlock;
        if (!tnt && (!net.minecraft.world.level.block.BaseFireBlock.canBePlacedAt(l, p, at.getDirection()) || net.minecraft.world.level.portal.PortalShape.findEmptyPortalShape(l, p, net.minecraft.core.Direction.Axis.X).isPresent())) return null;
        AABB box = new AABB(tnt ? at.getBlockPos() : p).inflate(tnt ? 8 : 0.7);
        return near(g, box, e -> (tnt || !e.fireImmune()) && (person(g, e) || !tnt && calm(g, e) && e.getBoundingBox().intersects(new AABB(p)))).stream().findFirst().orElse(null);
    }
    /** Who the lava he'd pour where he looks would run onto: the cells it gets to (down first, else out: 3 cells, 7 in the Nether), and the one beside them for a person. */
    private static LivingEntity lava(ClaudeEntity g) {
        var l = g.level(); Vec3 eye = g.getEyePosition(); var hit = l.clip(new ClipContext(eye, eye.add(g.getLookAngle().scale(g.blockInteractionRange())), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, g)); if (hit.getType() != HitResult.Type.BLOCK) return null;
        BlockPos src = hit.getBlockPos().relative(hit.getDirection()); int far = l.dimensionType().ultraWarm() ? 7 : 3; var dist = new java.util.HashMap<BlockPos, Integer>(); var q = new java.util.ArrayDeque<BlockPos>(); dist.put(src, 0); q.add(src);
        while (!q.isEmpty() && dist.size() < 400) { BlockPos c = q.poll(), d = c.below(); int n = dist.get(c); if (runs(l, d)) { if (dist.putIfAbsent(d, 0) == null) q.add(d); continue; } if (n < far) for (var way : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos o = c.relative(way); if (runs(l, o) && dist.putIfAbsent(o, n + 1) == null) q.add(o); } }
        AABB box = new AABB(src); for (BlockPos c : dist.keySet()) box = box.minmax(new AABB(c));
        for (LivingEntity e : near(g, box.inflate(1), x -> person(g, x) || calm(g, x))) if (!e.fireImmune() && dist.keySet().stream().anyMatch(c -> person(g, e) ? new AABB(c).inflate(0.7).intersects(e.getBoundingBox()) : c.closerThan(src, 1.5) && new AABB(c).intersects(e.getBoundingBox()))) return e; // (an animal: only one it's poured onto; those walk off from the rest)
        return null;
    }
    private static boolean runs(net.minecraft.world.level.Level l, BlockPos p) { var s = l.getBlockState(p); return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced() || !s.blocksMotion()); }

    record Flight(LivingEntity hit, Vec3 end) {}
    /**
     * What he looses down his look, flown as the game flies it: the first one it would strike that's calm, or a person behind the foe it's meant for (a foe steps aside, or it goes past), and where it ends.
     * A wild animal is no bystander to it: it's what a player hunts with a bow (shootAt has its own look at what stands before a mob).
     */
    private static Flight along(ClaudeEntity g, double speed, double fall, double drag, float up) {
        float x = g.getXRot() + up, y = g.getYRot(); Vec3 p = g.getEyePosition().add(0, -0.1, 0), from = p, v = Vec3.directionFromRotation(x, y).scale(speed).add(speed == 3.15 ? Vec3.ZERO : com.claudemod.body.Keys.along(g)); boolean foe = false;
        for (int k = 0; k < 120 && p.y > g.level().getMinBuildHeight(); k++) {
            Vec3 n = p.add(v); if (!FarSight.there(g.level(), BlockPos.containing(p), BlockPos.containing(n))) break; var wall = g.level().clip(new ClipContext(p, n, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, g)); if (wall.getType() != HitResult.Type.MISS) n = wall.getLocation();
            double wide = 0.4 + 0.01 * p.distanceTo(from); final Vec3 a = p, b = n; // (an arrow strays about a hundredth of its way, and they walk)
            var struck = near(g, new AABB(a, b).inflate(wide + 0.1), e -> !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && (e.getBoundingBox().inflate(wide).contains(a) || e.getBoundingBox().inflate(wide).clip(a, b).isPresent())); struck.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(a)));
            for (LivingEntity e : struck) { if (person(g, e)) return new Flight(e, b); if (foe) continue; if (!calm(g, e)) foe = true; else if (!(e instanceof net.minecraft.world.entity.animal.Animal) || e instanceof net.minecraft.world.entity.NeutralMob) return new Flight(e, b); }
            if (wall.getType() != HitResult.Type.MISS) return new Flight(null, n);
            p = n; v = v.scale(drag).add(0, -fall, 0);
        }
        return new Flight(null, p);
    }
}
