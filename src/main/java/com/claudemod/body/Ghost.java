package com.claudemod.body;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** His own physics on paper, or those of the creature he rides: where these keys would take him, tick by tick, by the game's numbers (LivingEntity.aiStep and travel, Entity.move). Nothing in the world is touched. */
final class Ghost {
    private final LivingEntity p; private final Level l; private final double pace, air, loss, jump, step; private EntityDimensions size; private final double low; private boolean low0, crouched;
    Vec3 at, v; boolean ground, water, climbs, bumped, web;
    /** How far he has come down since he last stood, swam or climbed; and how far that was, the tick he lands. */
    double fell, landed;
    /** That many ticks more he goes at a fifth of his pace and no sprint of his begins: a meal, a bow, a shield in use. */
    int slow;
    /** At a sprint: that one goes on through all of it, crouched too, till W is let go of or a wall stops him (Keys.feet). */
    private boolean runs;
    /** Where his eyes are held, whichever way his keys take him; null: he looks where he goes. */
    Float face;
    /** He stands, but only just: nothing is under his feet any more, his pace alone takes him on; or he has come down on less than 0.15 of an edge. */
    boolean hair() { double in = landed > 0 ? 0.15 : 0; return ground && deck == null && Entity.collideBoundingBox(p, new Vec3(0, -0.1, 0), size.makeBoundingBox(at).deflate(in, 0, in), l, List.of()).y == -0.1; }
    /** Creatures round him: what he runs into pushes him off (Entity.push). A leap for pace into a hoglin on a ledge ended beside the ledge, in lava (death 67). shortcut: they stay where they stand now; one that comes at him is the reflex's. */
    List<? extends Entity> near = List.of();
    /** A ship is by him. shortcut: on paper it stands still. */
    private final Deck deck;

    Ghost(LivingEntity p) {
        boolean he = p instanceof Player; this.p = p; l = p.level(); at = p.position(); v = p.getDeltaMovement(); ground = p.onGround(); fell = p.fallDistance; runs = p.isSprinting(); low = he ? p.getAttributeValue(Attributes.SNEAKING_SPEED) : 1; low0 = p.isShiftKeyDown(); bumped = p.horizontalCollision && !p.minorHorizontalCollision;
        pace = he ? p.getAttributeValue(Attributes.MOVEMENT_SPEED) / (p.isSprinting() ? 1.3 : 1) : p.getSpeed(); air = he ? 0.02 : pace * 0.1; loss = he ? 1 : 0.98; /* (LivingEntity.getFlyingSpeed; HisHurtMixin) */ jump = p.getAttributeValue(Attributes.JUMP_STRENGTH) + p.getJumpBoostPower(); step = p.maxUpStep(); size = p.getDimensions(Pose.STANDING); deck = p instanceof com.claudemod.entity.ClaudeEntity g && g.deck().near() ? new Deck(g) : null; look();
    }
    Ghost(Ghost o) { p = o.p; l = o.l; deck = o.deck; pace = o.pace; air = o.air; loss = o.loss; jump = o.jump; step = o.step; size = o.size; low = o.low; low0 = o.low0; crouched = o.crouched; at = o.at; v = o.v; ground = o.ground; water = o.water; climbs = o.climbs; bumped = o.bumped; web = o.web; fell = o.fell; slow = o.slow; near = o.near; holds = o.holds; runs = o.runs; face = o.face; }

    /** Crouched from here on. */
    void crouch() { size = p.getDimensions(Pose.CROUCHING); crouched = true; }
    /** With the crouch key held: over no edge deeper than a step (Player.maybeBackOffFromEdge). shortcut: he stops up to a tick's pace short of it, the game lets him on to the last 0.05. */
    void sneak() { crouch(); holds = true; }
    private boolean holds;
    private BlockState below(double d) { return l.getBlockState(BlockPos.containing(at.x, at.y - d, at.z)); }
    private void look() { BlockState s = below(0); water = s.getFluidState().is(FluidTags.WATER); climbs = s.is(BlockTags.CLIMBABLE); web = webbed(l, size.makeBoundingBox(at)); if (water || climbs || web) fell = 0; }
    /** A cobweb touches him, be it by a corner: he hangs in it. shortcut: a berry bush and powder snow hold him less, and aren't in it. */
    static boolean webbed(Level l, AABB box) { for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX + 0.001, box.minY + 0.001, box.minZ + 0.001), BlockPos.containing(box.maxX - 0.001, box.maxY - 0.001, box.maxZ - 0.001))) if (l.getBlockState(p).is(Blocks.COBWEB)) return true; return false; }

    /** One tick with W held toward `dir` (a unit vector; null: no key), him looking that way. */
    void tick(Vec3 dir, boolean press, boolean sprint) {
        if (!com.claudemod.entity.life.FarSight.there(l, at, v)) return; v = v.scale(loss); // (first of all, as HisHurtMixin does: at the tick's end it had a horse on a ledge that it missed by 0.004, three deeper)
        double x = Math.abs(v.x) < 0.003 ? 0 : v.x, y = Math.abs(v.y) < 0.003 ? 0 : v.y, z = Math.abs(v.z) < 0.003 ? 0 : v.z;
        double keys = low0 ? low : 1; low0 = crouched; boolean drags = slow-- > 0; /* (the crouch key slows him from the tick after, and one longer: Keys.feet) */ if (runs && !sprint && dir != null) dir = Keys.freed(dir, face); runs = sprint &= dir != null && !water && !bumped && (runs || !drags && keys >= 0.8);
        if (press && water) y += 0.04;
        else if (press && ground) { y = jump * factor(true); if (sprint) { x += dir.x * 0.2; z += dir.z * 0.2; } }
        double slip = water ? 0 : below(0.500001).getBlock().getFriction(), keep = water ? 0.8 : ground ? slip * 0.91 : 0.91;
        double push = keys * (drags ? 0.196 : 0.98) / loss /* (what he rides has the whole of his key) */ * (water ? 0.02 : ground ? pace * (sprint ? 1.3 : 1) * 0.21600002 / (slip * slip * slip) : sprint ? 0.026 : air);
        if (dir != null) { x += dir.x * push; z += dir.z * push; }
        if (climbs) { x = Mth.clamp(x, -0.15, 0.15); z = Mth.clamp(z, -0.15, 0.15); y = Math.max(y, -0.15); }

        if (web) { x *= 0.25; y *= 0.05; z *= 0.25; }
        Vec3 want = new Vec3(x, y, z), got = move(want);
        at = at.add(got); boolean bx = Math.abs(got.x - x) > 1e-7, bz = Math.abs(got.z - z) > 1e-7;
        ground = y < 0 && got.y != y; bumped = (bx || bz) && !minor(got, dir);
        double hold = factor(false);
        x = bx ? 0 : x * hold; z = bz ? 0 : z * hold; if (got.y != y) y = 0; if (web) x = y = z = 0; // (Entity.move: what a web lets through is all, nothing is left of his speed)
        if ((bx || bz || press) && below(0).is(BlockTags.CLIMBABLE)) y = 0.2; // (by where he is now, not where he was: out of a vine's side it lifted him one tick more on paper than in the world, a tenth of a block, and he fell for it)
        landed = ground ? fell : 0; fell = ground || got.y > 0 ? 0 : fell - got.y;
        v = water ? new Vec3(x * keep, bx || bz ? 0.3 : y * 0.8 - 0.005, z * keep) : new Vec3(x * keep, (y - 0.08) * 0.98, z * keep);
        for (Entity e : near) if (e.getBoundingBox().intersects(size.makeBoundingBox(at))) { double dx = at.x - e.getX(), dz = at.z - e.getZ(), far = Mth.absMax(dx, dz); if (far >= 0.01) v = v.add(new Vec3(dx, 0, dz).scale(0.05 * Math.min(1, 1 / Math.sqrt(far)) / Math.sqrt(far))); }
        look();
    }
    private double factor(boolean up) { BlockState in = below(0), on = below(0.500001); float a = up ? in.getBlock().getJumpFactor() : in.getBlock().getSpeedFactor(); return a != 1 ? a : up ? on.getBlock().getJumpFactor() : on.getBlock().getSpeedFactor(); }
    /** A wall only brushed keeps him sprinting (LocalPlayer.isHorizontalCollisionMinor). */
    private static boolean minor(Vec3 got, Vec3 dir) { double a = got.horizontalDistance(); return dir != null && a > 1e-5 && (got.x * dir.x + got.z * dir.z) / a > Math.cos(0.13962634); }

    private Vec3 move(Vec3 want) { Vec3 got = land(want), to = deck == null ? null : deck.step(at, v, want, ground, size).subtract(at); return to == null || to.distanceToSqr(got) < 1e-8 ? got : to; }
    private Vec3 land(Vec3 want) {
        AABB box = size.makeBoundingBox(at); if (holds && ground && want.y <= 0 && l.noCollision(p, box.move(want.x, -step, want.z))) want = new Vec3(0, want.y, 0); Vec3 got = Entity.collideBoundingBox(p, want, box, l, List.of());
        if ((got.x != want.x || got.z != want.z) && (ground || want.y < 0 && got.y != want.y)) { // (up a step he can walk up)
            AABB low = want.y < 0 ? box.move(0, got.y, 0) : box; Vec3 up = Entity.collideBoundingBox(p, new Vec3(0, step, 0), low, l, List.of()), over = Entity.collideBoundingBox(p, new Vec3(want.x, 0, want.z), low.move(up), l, List.of());
            if (over.horizontalDistanceSqr() > got.horizontalDistanceSqr()) { Vec3 down = Entity.collideBoundingBox(p, new Vec3(0, -up.y, 0), low.move(up).move(over), l, List.of()); return new Vec3(over.x, low.minY - box.minY + up.y + down.y, over.z); }
        }
        return got;
    }
}
