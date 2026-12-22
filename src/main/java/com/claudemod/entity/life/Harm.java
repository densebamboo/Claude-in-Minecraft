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
    /** Those there he can know of: seen, heard, or with nothing between. */
    private static java.util.List<LivingEntity> near(ClaudeEntity g, AABB box, java.util.function.Predicate<LivingEntity> which) {
        return g.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != g && e.isAlive() && which.test(e) && (g.hasLineOfSight(e) || Perception.aware(g, e)));
    }

    /** Who letting go of what he has drawn would hit, or null. */
    public static LivingEntity release(ClaudeEntity g) {
        ItemStack s = g.getUseItem(); int drawn = g.getTicksUsingItem();
        if (s.getItem() instanceof BowItem) { double f = BowItem.getPowerForTime(drawn); return f < 0.1 ? null : along(g, 3 * f, 0.05, 0.99, 0).hit(); }
        return s.getItem() instanceof TridentItem && drawn >= 10 ? along(g, 2.5, 0.05, 0.99, 0).hit() : null;
    }
    /** Who a click with what he holds would hurt (at that cell's face, or null: along his look), or null. */
    public static LivingEntity click(ClaudeEntity g, net.minecraft.world.phys.BlockHitResult at) {
        ItemStack s = g.getMainHandItem();
        if (at == null && s.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(s)) return along(g, 3.15, 0.05, 0.99, 0).hit();
        return null;
    }

    record Flight(LivingEntity hit, Vec3 end) {}
    /**
     * What he looses down his look, flown as the game flies it: the first one it would strike that's calm, or a person behind the foe it's meant for (a foe steps aside, or it goes past), and where it ends.
     * A wild animal is no bystander to it: it's what a player hunts with a bow (shootAt has its own look at what stands before a mob).
     */
    private static Flight along(ClaudeEntity g, double speed, double fall, double drag, float up) {
        float x = g.getXRot() + up, y = g.getYRot(); Vec3 p = g.getEyePosition().add(0, -0.1, 0), from = p, v = Vec3.directionFromRotation(x, y).scale(speed); boolean foe = false;
        for (int k = 0; k < 120 && p.y > g.level().getMinBuildHeight(); k++) {
            Vec3 n = p.add(v); var wall = g.level().clip(new ClipContext(p, n, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, g)); if (wall.getType() != HitResult.Type.MISS) n = wall.getLocation();
            double wide = 0.4 + 0.01 * p.distanceTo(from); final Vec3 a = p, b = n; // (an arrow strays about a hundredth of its way, and they walk)
            var struck = near(g, new AABB(a, b).inflate(wide + 0.1), e -> !(e instanceof net.minecraft.world.entity.decoration.ArmorStand) && (e.getBoundingBox().inflate(wide).contains(a) || e.getBoundingBox().inflate(wide).clip(a, b).isPresent())); struck.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(a)));
            for (LivingEntity e : struck) { if (person(g, e)) return new Flight(e, b); if (foe) continue; if (!calm(g, e)) foe = true; else if (!(e instanceof net.minecraft.world.entity.animal.Animal) || e instanceof net.minecraft.world.entity.NeutralMob) return new Flight(e, b); }
            if (wall.getType() != HitResult.Type.MISS) return new Flight(null, n);
            p = n; v = v.scale(drag).add(0, -fall, 0);
        }
        return new Flight(null, p);
    }
}
