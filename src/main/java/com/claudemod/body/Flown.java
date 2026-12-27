package com.claudemod.body;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** What his own click sent flying, whatever it is: his crosshair stays on it as long as he sees it, and he's told what a player reads off his screen meanwhile. */
final class Flown {
    private Vec3 from; private Entity it; private Vec3 start, last, at; private int ticks, still, hidden; private String end = ""; private final Item with; private final float pitch;
    /** bit: that click pulls in what bit. */
    Flown(ClaudeEntity g, boolean bit) { from = g.position(); with = g.getMainHandItem().getItem(); pitch = g.getXRot(); lies = !bit && g.fishing != null && g.fishing.getHookedIn() == null; }

    /** How a thing left his hand when he last saw it fly: its pace, what it falls a tick, and by how many degrees over his crosshair (Held.flies). shortcut: known till the game stops, then he sees it once more. */
    static final Map<Item, double[]> SEEN = new ConcurrentHashMap<>();
    private void see(ClaudeEntity g) {
        if (!(it instanceof Projectile) || Keys.along(g).lengthSqr() > 1e-4) return; Vec3 v = it.getDeltaMovement(); for (int n = 0; n < it.tickCount; n++) v = v.add(0, it.getGravity(), 0).scale(1 / 0.99);
        if (v.length() > 0.1) SEEN.put(with, new double[] {v.length(), it.getGravity(), -pitch - Math.toDegrees(Math.asin(v.y / v.length()))});
    }

    /** His line is in the water, or in whatever it's for; out from before: wherever it is. */ private boolean lies; private int waits;
    private static final java.lang.reflect.Field BITES; static { try { BITES = FishingHook.class.getDeclaredField("biting"); BITES.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }
    /** The float is pulled under: every client is told that. */
    boolean bites(ClaudeEntity g) { try { return lies && it != null && g.fishing == it && BITES.getBoolean(it); } catch (IllegalAccessException e) { throw new IllegalStateException(e); } }
    /** That click cast his line: it's on its way, or it lies. */ boolean casts() { return lies || it instanceof FishingHook; }
    /** The line came back with no bite: a reflex had his hand, it broke, or that click pulled in the one still out from before. */ boolean lost(ClaudeEntity g) { return casts() && g.fishing == null; }
    int waits() { return waits; }
    /** Still waiting for a bite. */
    boolean line(ClaudeEntity g, Keys k) {
        if (it == null || it != g.fishing || g.fishing.getHookedIn() != null || !(lies |= !g.level().getFluidState(it.blockPosition()).isEmpty()) || bites(g)) return false;
        waits++; k.look = it.position(); return true;
    }

    /** Still at it. */
    boolean goes(ClaudeEntity g, Keys k) {
        if (it == null && from != null) for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(10), e -> e.tickCount <= 2 && !(e instanceof LivingEntity || e instanceof ItemEntity || e instanceof ExperienceOrb) && (e instanceof Projectile p ? p.getOwner() == g : e.position().closerThan(from, 3)))) { it = e; start = last = at = e.position(); see(g); break; }
        if (it == null || !end.isEmpty()) return false;
        if (it.isRemoved()) { var left = g.level().getEntitiesOfClass(ItemEntity.class, it.getBoundingBox().inflate(1), i -> i.tickCount <= 3); left.forEach(i -> com.claudemod.entity.life.Perception.shown(g, i)); /* (he watched it to there, and his next order goes by that) */ end = hidden > 0 || !it.getRemovalReason().shouldDestroy() ? "there you lost sight of it" : left.isEmpty() ? "there it broke or was gone" : "there it dropped as " + Stacks.say(left.get(0).getItem()); return false; }
        Vec3 now = it.position(); still = now.closerThan(at, it.isInWater() ? 0.1 : 0.01) ? still + 1 : 0; /* (a float bobs) */ at = now; if (Keys.open(g, g.getEyePosition(), now)) { last = now; hidden = 0; } else hidden++;
        if ((still > 5 || ++ticks == 20) && now.closerThan(start, 1.5)) { it = null; from = null; return false; } // (a boat he set down, a crystal: that's no flight)
        if (still > 5 || hidden > 20 || ticks > 200) { end = hidden > 0 ? "there you lost sight of it" : still > 5 ? "there it stays" : "it still flies"; return false; }
        k.look = last; k.exact = true; return true;
    }
    boolean up() { return it != null && end.isEmpty(); }
    /** "": nothing flew. The heading as F3 has it, with the crosshair on where he saw it last. */
    String says() {
        if (it == null) return ""; Vec3 way = last.subtract(from); double up = last.y - start.y;
        return String.format(Locale.ROOT, "%s flew from %.2f %.2f, where you stood, %sto %.1f %.1f %.1f, %.1f %s than it started; %s", it.getName().getString(), from.x, from.z, way.horizontalDistance() < 1 ? "" : String.format(Locale.ROOT, "heading %.1f as F3 has it, ", Ride.yaw(way)), last.x, last.y, last.z, Math.abs(up), up < 0 ? "lower" : "higher", end);
    }
}
