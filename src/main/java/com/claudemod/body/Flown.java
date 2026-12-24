package com.claudemod.body;

import java.util.Locale;

import com.claudemod.entity.ClaudeEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/** What his own click sent flying, whatever it is: his crosshair stays on it as long as he sees it, and he's told what a player reads off his screen meanwhile. */
final class Flown {
    private Vec3 from; private Entity it; private Vec3 start, last, at; private int ticks, still, hidden; private String end = "";
    Flown(ClaudeEntity g) { from = g.position(); }

    /** Still at it. */
    boolean goes(ClaudeEntity g, Keys k) {
        if (it == null && from != null) for (Entity e : g.level().getEntities(g, g.getBoundingBox().inflate(10), e -> e.tickCount <= 2 && !(e instanceof LivingEntity || e instanceof ItemEntity || e instanceof ExperienceOrb) && (e instanceof Projectile p ? p.getOwner() == g : e.position().closerThan(from, 3)))) { it = e; start = last = at = e.position(); break; }
        if (it == null || !end.isEmpty()) return false;
        if (it.isRemoved()) { var left = g.level().getEntitiesOfClass(ItemEntity.class, it.getBoundingBox().inflate(1), i -> i.tickCount <= 3); end = hidden > 0 || !it.getRemovalReason().shouldDestroy() ? "there you lost sight of it" : left.isEmpty() ? "there it broke or was gone" : "there it dropped as " + Stacks.say(left.get(0).getItem()); return false; }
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
