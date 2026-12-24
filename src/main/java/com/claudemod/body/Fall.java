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
    /** The walk his feet were on last, and when: where that leads down he meant to go down. */
    Walk way; int walked;

    /** What he died of, for whoever comes back: "" when no fall led to it. */
    String word = "";
    Fall(ClaudeEntity g, Fall was) { this(g); word = was.why == null || !was.told && was.at.y - was.g.getY() <= 1.01 ? "" : "How you came to fall: " + was.why + ". "; }

    /** Before his keys: what the last tick made of him. last: the keys of that tick. */
    void tick(Keys last, boolean elsewhere) {
        Vec3 p = g.position(); boolean lava = g.isInLava(), burns = lava || Reflex.burns(g.level(), g.getBoundingBox()), stands = g.onGround() || g.isInWater() || g.onClimbable() || g.isPassenger() || g.getAbilities().flying || g.isFallFlying();
        if (elsewhere || at != null && !air && p.distanceTo(at) > 4) { at = null; why = null; air = false; } // (through a portal, or set somewhere: no step of his)
        boolean go = last != null && Body.goes(last); hit(); if (pushed && !air && g.tickCount > struck + 1 && stands && (go || g.getDeltaMovement().horizontalDistance() < 0.05)) pushed = false;
        if (!air && !stands && at != null) leaves(p, last, go);
        if (air && (stands || lava)) { air = false; down(p, lava, burns); at = p; }
        if (g.isPassenger() || g.getAbilities().flying || g.isFallFlying()) { at = null; why = null; } else if (stands) { at = p; hung = !g.onGround() && g.onClimbable(); BlockPos q = g.onGround() ? g.getOnPos() : g.blockPosition(); BlockState s = g.level().getBlockState(q); if (!g.onGround() || !q.equals(on) || !s.getCollisionShape(g.level(), q).isEmpty()) { on = q; under = s; } /* (the block just gone from under him: he counts as standing for a tick more) */ if (!burns && !g.isOnFire()) why = null; }
    }

    /** A new blow of somebody's that throws him. */
    private void hit() {
        int was = hurt; hurt = g.hurtTime; var s = g.getLastDamageSource(); if (hurt <= was || s == null || s.getEntity() == null || s.getEntity() == g || s.is(DamageTypeTags.NO_KNOCKBACK)) return;
        blow = "the " + s.getEntity().getName().getString().toLowerCase(Locale.ROOT) + "'s " + (s.is(DamageTypeTags.IS_EXPLOSION) ? "blast" : s.is(DamageTypeTags.IS_PROJECTILE) ? "shot" : "blow"); struck = g.tickCount; pushed = true;
        if (air && why != null && !why.contains(blow)) why += ", and " + blow + " caught you in the air";
    }

    private void leaves(Vec3 p, Keys last, boolean go) {
        air = true; if (why != null) return; /* (burning still from the one before) */ told = own = false; Body b = Body.of(g); String off = (b.set.containsKey(on) ? "your own " : "the ") + Way.name(under) + " at " + Job.xyz(on), does = b.reflex.does, now = b.now(); boolean jumps = last != null && last.jump;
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
        if (meant) return; told = true; Body.tell(g, "You fell " + where + ": " + why + ".", burns || deep > 3.5);
    }
}
