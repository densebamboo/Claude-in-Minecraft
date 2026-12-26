package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.StreamSupport;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;

/** A cloud that lies there and does him harm: the dragon's breath, what's left of a lingering bottle. A second after it's there it has whoever's middle is inside its ring and whose feet are in its lowest half block, and again each second; it widens (hers from 3 to 7 blocks in half a minute) or shrinks. */
final class Cloud {
    private static final Field IN; static { try { IN = AreaEffectCloud.class.getDeclaredField("potionContents"); IN.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }

    /** Those he knows of that would do him harm, and one he stands in, seen or not: it's all about him. (What's in one its colour tells a player; the game sends him no more than that.) He remembers it: looking elsewhere for a few seconds, his way led him back through it, and in the middle of the jump out he no longer knew what he was getting out of, six bites on one spot (stage 3406). */
    static List<AreaEffectCloud> bad(ClaudeEntity g) { return g.level().getEntitiesOfClass(AreaEffectCloud.class, g.getBoundingBox().inflate(Perception.RENDER), c -> harm(g, c) != null && (Body.of(g).clouds.contains(c) || (has(c, g.position(), 0) || Perception.aware(g, c)) && Body.of(g).clouds.add(c))); }
    private static MobEffectInstance harm(ClaudeEntity g, AreaEffectCloud c) {
        try { return StreamSupport.stream(((PotionContents) IN.get(c)).getAllEffects().spliterator(), false).filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && g.canBeAffected(e)).findFirst().orElse(null); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
    }
    static String name(ClaudeEntity g, AreaEffectCloud c) { var e = harm(g, c); return c.getParticle().getType() == ParticleTypes.DRAGON_BREATH ? "dragon's breath" : "cloud of " + (e == null ? "something" : e.getEffect().value().getDisplayName().getString().toLowerCase(java.util.Locale.ROOT)); }

    private static double off(AreaEffectCloud c, Vec3 at) { return at.subtract(c.position()).horizontalDistance(); }
    /** Standing there he's in it, or would be with that much more of it. */
    static boolean has(AreaEffectCloud c, Vec3 feet, double more) { return feet.y < c.getY() + 0.5 && feet.y + 1.8 > c.getY() && off(c, feet) < c.getRadius() + more; }
    /** How far his ways keep off: he cuts his corners, and it grows. */
    static final double BY = 1;
    /** The one a step from there to there leads into, or further into, or falls or climbs through; null: none. (Out of it he goes. From over it into a hole under it both ends are free, and he falls right through: speedrun 12-26, death 18, stage 3541) */
    static AreaEffectCloud shuts(List<AreaEffectCloud> all, Vec3 from, Vec3 to) {
        double low = Math.min(from.y, to.y), high = Math.max(from.y, to.y); Vec3 by = from.y > to.y ? to : from;
        for (var c : all) if ((has(c, to, BY) || high - low > 0.6 && low < c.getY() + 0.5 && high + 1.8 > c.getY() && off(c, by) < c.getRadius() + BY) && !(has(c, from, BY) && off(c, to) > off(c, from))) return c; return null;
    }
}
