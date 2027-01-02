package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * How he came off his footing: noted the tick he leaves it, told when he comes down where he hadn't meant to. One place for all of it: a blow, his own feet, the block under him.
 * (Death 62, 12-23: he slid off his own bridge into lava with nobody touching him, heard only that he was in it, and blamed the hoglins.)
 * shortcut: a piston, a current, a creature's shove count as "no key of yours was pressed"; to be told apart by his speed if one of them ever takes him down.
 */
final class Fall {
    private final ClaudeEntity g;
    Fall(ClaudeEntity g) { this.g = g; }

    /** Where he last stood, and on what. */
    private Vec3 at; private BlockPos on; private BlockState under; private boolean hung;
    /** The last blow that pushes: whose, and when. It has him till he walks again or stands still. */
    private String blow; private int struck = -9999, hurt; private boolean pushed;
    /** Off his footing: how that came. Kept till he stands somewhere that doesn't burn him. */
    private String why; private boolean air, own, told;
    /** The highest he was in this fall, and his health before it was over. */
    private double top; private float had;
    /** The walk his feet were on last, and when: where that leads down he meant to go down. */
    Walk way; int walked;

    /** Since that blow: from where, and whether he has heard how far. */
    private Vec3 from; private boolean heard;
    /** Last tick: where, and how fast. */
    private Vec3 was, fast = Vec3.ZERO;
    /** All the way he was ever moved with no doing of his: thrown, or carried with no key pressed (a current, a piston). No job led him there (Mind.headway). */
    Vec3 carried = Vec3.ZERO;

    /** By how much the ground itself moved him last tick, and how many ticks running alike. */
    private Vec3 drag = Vec3.ZERO; private int drags;
    /** What he did himself is in his speed still, less the ground's friction; what he moved beyond that the ground did. (01-02: he ran 12 s against a belt as fast as he is, a free floor beside it.) */
    private void drags(Vec3 d, boolean free) {
        net.minecraft.world.level.block.Block b = g.level().getBlockState(g.getOnPos()).getBlock(); Vec3 v = g.getDeltaMovement(), by = !free || b.getSpeedFactor() != 1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z).subtract(new Vec3(v.x, 0, v.z).scale(1 / (b.getFriction() * 0.91)));
        drags = by.length() > 0.04 && by.distanceTo(drag) < 0.02 ? drags + 1 : 0; drag = by; if (drags < 3 || g.deck().near() || net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("minecraft") /* (none of the game's own does: that's a fan, or a cow that pushes him) */) return;
        Body w = Body.of(g); w.drags.values().removeIf(t -> g.tickCount - t > 12000); if (w.drags.put(b, g.tickCount) == null) { w.dragged = g.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] the {} under him carries him {} a tick, at {} (Fall.drags)", Way.name(b.defaultBlockState()), by, g.position()); }
    }

    /** What he died of, for whoever comes back: "" when no fall led to it. */
    String word = "";
    Fall(ClaudeEntity g, Fall was) { this(g); word = was.why == null || !was.told && was.at.y - was.g.getY() <= 1.01 ? "" : "How you came to fall: " + was.why + (was.told ? "" : was.far(was.g.getY(), was.g.getLastDamageSource() != null && was.g.getLastDamageSource().is(DamageTypeTags.IS_FALL) ? was.had : 0)) + ". "; }
    /** ", up to 82 first, 23 down from there, and that took 20 health": what no one falling can see for himself. */
    private String far(double y, float took) { return (top - at.y > 1.5 ? ", up to " + Math.round(top) + " first, " + Math.round(top - y) + " down from there" : "") + (took >= 1 ? ", and that took " + Math.round(took) + " health" : ""); }

    /** Before his keys: what the last tick made of him. last: the keys of that tick. */
    void tick(Keys last, boolean elsewhere) {
        Vec3 p = g.position(); boolean lava = g.isInLava(), burns = lava || Reflex.burns(g.level(), g.getBoundingBox()), stands = g.onGround() || g.isInWater() || g.onClimbable() || g.isPassenger() || g.getAbilities().flying || g.isFallFlying();
        Vec3 d = was == null || elsewhere ? Vec3.ZERO : p.subtract(was); boolean set = elsewhere || d.length() > 4 + 2 * Math.max(fast.length(), g.getDeltaMovement().length()), rides = g.isPassenger() || g.getAbilities().flying || g.isFallFlying() || g.isAutoSpinAttack(); // (further than he flew: through a portal, or set somewhere, no step of his. Her wings threw him at 4.2 a tick, that passed for it, and nothing was left of how he came to fall)
        drags(d, !set && !pushed && !rides && !air && g.onGround() && at != null && !g.isInWater() && !g.isShiftKeyDown());
        if (set) { at = null; why = null; air = pushed = false; }
        boolean go = last != null && Body.goes(last); hit(); if (!set && !pushed && !rides && d.horizontalDistance() > 1) thrown(g.tickCount - struck < 20 ? blow : "something that didn't hurt you", was); // (faster than any feet)
        if (set && !elsewhere || pushed) carried = carried.add(d); else if (!go && !rides && (last == null || !last.jump && !last.coast)) carried = carried.add(d.x, 0, d.z); was = p; fast = g.getDeltaMovement();
        if (pushed && !air && g.tickCount > struck + 1 && stands && (go || g.getDeltaMovement().horizontalDistance() < 0.05)) { pushed = false; if (!heard && !told && p.subtract(from).horizontalDistance() > 4) moved(" threw you ", p, ", to " + Job.xyz(BlockPos.containing(p)) + ".", false); }
        if (pushed && air && !heard && p.distanceTo(from) > 6) moved(" has thrown you ", p, " so far, and you're still in the air.", true);
        if (!air && !stands && at != null) leaves(p, last, go);
        if (air) top = Math.max(top, p.y); if (air && (stands || lava)) { air = false; down(p, lava, burns); at = p; } if (g.getHealth() > 0) had = g.getHealth();
        if (g.isPassenger() || g.getAbilities().flying || g.isFallFlying()) { at = null; why = null; } else if (stands) { at = p; hung = !g.onGround() && g.onClimbable(); BlockPos q = g.onGround() ? g.getOnPos() : g.blockPosition(); BlockState s = g.level().getBlockState(q); if (!g.onGround() || !q.equals(on) || !s.getCollisionShape(g.level(), q).isEmpty()) { on = q; under = s; } /* (the block just gone from under him: he counts as standing for a tick more) */ if (!burns && !g.isOnFire()) why = null; }
    }

    /** A new blow of somebody's that throws him. */
    private void hit() {
        int was = hurt; hurt = g.hurtTime; var s = g.getLastDamageSource(); if (hurt <= was || s == null || s.getEntity() == null || s.getEntity() == g || s.is(DamageTypeTags.NO_KNOCKBACK)) return;
        blow = "the " + s.getEntity().getName().getString().toLowerCase(Locale.ROOT) + "'s " + (s.is(DamageTypeTags.IS_EXPLOSION) ? "blast" : s.is(DamageTypeTags.IS_PROJECTILE) ? "shot" : "blow"); struck = g.tickCount; thrown(blow, g.position());
        if (air && why != null && !why.contains(blow)) why += ", and " + blow + " caught you in the air";
    }

    private void thrown(String by, Vec3 there) { if (!pushed) { from = there; heard = false; } blow = by; pushed = true; }
    /** Whose doing that way was, and how long it is. (39 blocks out over the void, and he heard that his job had led him there: he learned from it to dig elsewhere.) */
    private void moved(String how, Vec3 p, String on, boolean wakes) { heard = true; String s = blow + how + Math.round(p.distanceTo(from)) + " blocks from " + Job.xyz(BlockPos.containing(from)) + on; ClaudeMod.LOGGER.info("[Claude body] {} (Fall.moved)", s); Body.tell(g, Character.toUpperCase(s.charAt(0)) + s.substring(1), wakes); }

    private void leaves(Vec3 p, Keys last, boolean go) {
        air = true; top = this.at.y; if (why != null) return; /* (burning still from the one before) */ told = own = false; Body b = Body.of(g); String off = (b.set.containsKey(on) ? "your own " : "the ") + Way.name(under) + " at " + Job.xyz(on), does = b.reflex.does, now = b.now(); boolean jumps = last != null && last.jump;
        String at = (b.reflex.holds() || b.reflex.fights()) && does != null ? " (your body acted by itself just then: " + does + ")" : now.isEmpty() ? "" : " while " + now, none = blow == null || g.tickCount - struck > 200 ? ", and nobody had hit you" : ", not thrown: " + blow + " was " + String.format(Locale.ROOT, "%.1f", (g.tickCount - struck) / 20.0) + " s before";
        BlockState is = g.level().getBlockState(on);
        if (pushed && (!go || p.y > this.at.y + 1e-3 && !jumps)) why = blow + " threw you off " + off;
        else if (!jumps && is.getBlock() != under.getBlock() && is.getCollisionShape(g.level(), on).isEmpty()) why = last != null && on.equals(last.on) ? "you dug " + off + " away under yourself" + at : off + " under you " + (under.getBlock() instanceof Fallable ? "came down" : "was gone, and you hadn't dug it") + at;
        else { // (down a vine and off its end: whatever key was down in that tick, it took no key)
            boolean slid = !jumps && !go || hung && p.y < this.at.y && on.equals(BlockPos.containing(p.x, on.getY(), p.z)), byBody = !slid && (jumps ? !b.his.jump : Body.strays(b.his, last)); own = slid ? last != null && (last.coast || Body.goes(b.his)) : !byBody;
            why = (byBody ? "your body " + (jumps ? "jumped" : "stepped") + " off " + off + " by itself" + (does == null ? "" : ": " + does) : slid ? "you slid off " + off + (b.his.jump || Body.goes(b.his) ? "" : ", no key of yours was pressed") + at : (jumps ? "you jumped off " : "you stepped off ") + off + " yourself" + at) + none; }
    }

    /** He's down. Where his walk led him, or no more than a block lower, there's nothing to say. */
    private void down(Vec3 p, boolean lava, boolean burns) {
        double deep = at.y - p.y; boolean water = !lava && g.isInWater(), meant = own && !burns && way != null && g.tickCount - walked < 3 && way.leads(p); if (told || why == null || deep <= 1.01 && !burns && !(water && !own && !under.getCollisionShape(g.level(), on).isEmpty() /* (up from the water and back in as he treads it: 97 times on 12-23 he "fell 0 down") */)) return;
        String where = Math.max(0, Math.round(deep)) + " down " + (lava ? "into lava " : burns ? "into fire " : water ? "into water " : "") + "at " + Job.xyz(BlockPos.containing(p)); ClaudeMod.LOGGER.info("[Claude body] off his footing, {}: {}{} (Fall.down)", where, why, meant ? "; his way led there" : "");
        if (meant) return; told = true; why += far(p.y, had - g.getHealth()); Body.tell(g, "You fell " + where + ": " + why + ".", burns || deep > 3.5);
    }
}
