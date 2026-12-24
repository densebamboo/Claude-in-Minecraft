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
import net.minecraft.world.phys.AABB;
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

    /** That cell of the land with the ship in it: its deck is floor, its walls are walls. shortcut: by one line down and one up the middle; what sticks in at the side he finds out on paper (Ghost). */
    void over(Way.Cell c, int x, int y, int z) {
        if (!near() || c.kind == Way.Kind.SHUT || c.kind == Way.Kind.UNSEEN || ship.stream().noneMatch(p -> Math.abs(p.getX() - x) < 5 && Math.abs(p.getY() - y) < 5 && Math.abs(p.getZ() - z) < 5)) return;
        double f = y + 1 - free(x, y + 1, z, -1, 1.01), low = Math.max(y, f); if (f > y - 0.003) { c.deck = true; if (c.kind != Way.Kind.STAND || f > c.floor) { c.kind = Way.Kind.STAND; c.floor = f; c.wet = false; } }
        if (f > y + 0.999 /* (a wagon floats, its tops lie at .985: they were no floor to him) */ || free(x, low + 0.01, z, 1, 1.78) < 1.78) { c.deck = true; c.kind = Way.Kind.SHUT; c.why = met; c.at = new BlockPos(x, y, z); }
    }
    private net.minecraft.world.level.block.state.BlockState met;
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
