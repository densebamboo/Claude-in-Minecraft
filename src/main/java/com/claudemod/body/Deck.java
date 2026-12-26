package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A ship (what a mod draws over the land while its blocks lie elsewhere: FarSight.ships) is solid for a player in his own game only, the server leaves that to him, and he has none: a minute in the air through a wagon's floor (12-24 07:11).
 * So one of his size that is no player, and not in the world, takes each step near one along with him; where the ship makes a difference he's where that one got to, on its deck and carried along by it.
 */
public final class Deck extends Entity {
    private final ClaudeEntity g; private EntityDimensions size; private List<BlockPos> ship = List.of(); private int looked = -1;
    public Deck(ClaudeEntity g) { super(EntityType.PLAYER, g.level()); this.g = g; setSilent(true); }

    /** There's a ship by him that he has seen. */
    public boolean near() { if (looked != g.tickCount) { looked = g.tickCount; ship = FarSight.decks(g); } return !ship.isEmpty(); }
    /** From there he'd go by that much: where he gets to. */
    public Vec3 step(Vec3 at, Vec3 v, Vec3 by, boolean ground, EntityDimensions size) { this.size = size; setPos(at); setDeltaMovement(v); setOnGround(ground); fallDistance = 0; move(MoverType.SELF, by); return position(); }

    /** What of it he stands on; null: nothing. */ public BlockState on; /** It made a difference to his last step. */ public boolean bears; private BlockPos told;
    /** The server has his word that he's on one: from then on it takes its copy of him along by itself. */
    public boolean told() { return told != null; }
    /** He was set down somewhere, and has said where that is. */
    public void off() { told = null; }
    /**
     * What his own game has to say of where he is, if that's news (else null): stepped onto a ship, his place on it, as its blocks lie; off it again, his place in the world. Whoever else is there is sent just that, and their game draws him on it wherever it has got to since:
     * sent where in the world he was a moment ago, he was in its floor to them as it rose (main, 12-26 14:04).
     */
    public Vec3 says() {
        Vec3 at = g.position(); boolean by = near() && bears; BlockHitResult h = by && g.onGround() ? FarSight.elsewhere(g, g.serverLevel(), at.add(0, 0.3, 0), new Vec3(0, -1, 0), 0.6, ClipContext.Block.COLLIDER) : null; on = h == null ? null : g.level().getBlockState(h.getBlockPos());
        if (h != null) { boolean same = told != null && told.closerThan(h.getBlockPos(), 128); told = h.getBlockPos(); return same ? null : h.getLocation(); } // (as far as its blocks lie from each other: FarSight.Stood)
        if (told == null || by || !g.onGround() && ship.stream().anyMatch(p -> p.closerToCenterThan(at, 8)) /* (a jump on it) */) return null; told = null; return at;
    }

    /** That cell of the land with the ship in it: its deck is floor, its walls are walls. shortcut: by one line down and one up the middle; what sticks in at the side he finds out on paper (Ghost). */
    void over(Way.Cell c, int x, int y, int z) {
        if (!near() || c.kind == Way.Kind.SHUT || c.kind == Way.Kind.UNSEEN || ship.stream().noneMatch(p -> Math.abs(p.getX() - x) < 5 && Math.abs(p.getY() - y) < 5 && Math.abs(p.getZ() - z) < 5)) return;
        double f = y + 1 - free(x, y + 1, z, -1, 1.01), low = Math.max(y, f); if (f > y - 0.003) { c.deck = true; if (c.kind != Way.Kind.STAND || f > c.floor) { c.kind = Way.Kind.STAND; c.floor = f; c.wet = false; } }
        if (f > y + 0.999 /* (a wagon floats, its tops lie at .985: they were no floor to him) */ || free(x, low + 0.01, z, 1, 1.78) < 1.78) { c.deck = true; c.kind = Way.Kind.SHUT; c.why = met; c.at = new BlockPos(x, y, z); }
    }
    private BlockState met;
    private double free(int x, double y, int z, int way, double far) {
        Vec3 from = new Vec3(x + 0.5, y, z + 0.5), d = new Vec3(0, way, 0); var h = FarSight.elsewhere(g, g.serverLevel(), from, d, far, ClipContext.Block.COLLIDER); if (h == null) return far;
        met = g.level().getBlockState(h.getBlockPos()); double lo = 0; while (far - lo > 0.001) { double mid = (lo + far) / 2; if (FarSight.elsewhere(g, g.serverLevel(), from, d, mid, ClipContext.Block.COLLIDER) == null) lo = mid; else far = mid; } return lo;
    }

    @Override protected AABB makeBoundingBox() { return size == null ? super.makeBoundingBox() : size.makeBoundingBox(position()); }
    @Override public float maxUpStep() { return g.maxUpStep(); }
    @Override public boolean isSteppingCarefully() { return true; } // (what lies under him feels his own step, not this one's too)
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    @Override protected void checkInsideBlocks() { }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { }
    @Override protected void readAdditionalSaveData(CompoundTag t) { }
    @Override protected void addAdditionalSaveData(CompoundTag t) { }
}
