package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Everything between two corners broken: a tunnel, a room, a pit. The nearest first; what's under his feet from the top down, the block he stands on last of its layer. */
final class DigOut implements Move {
    /** As much as the game's own /fill takes. */
    static final int MOST = 32768;

    private final BlockPos a, b; private final String with; private final boolean theirs; private boolean foot; private Dig now; private BlockPos at; private boolean dug;
    /** What stays, and why. */
    private final Map<BlockPos, String> left = new LinkedHashMap<>();
    /** foot: he has begun on it, and the rest he gets to on foot: no hole beside it to come round to the other end. */
    DigOut(BlockPos a, BlockPos b, String with, boolean theirs, boolean foot) { this.a = a; this.b = b; this.with = with; this.theirs = theirs; this.foot = foot; }
    /** A means to something else (Dig.way). */
    DigOut way() { way = true; return this; } private boolean way;
    private Dig dig() { Dig d = new Dig(at, with, theirs, foot).careful().low(low); return way ? d.way() : d; }

    private boolean low;
    /** Each of them crouched (Dig.low). */
    DigOut low(boolean low) { this.low = low; return this; }

    @Override public String now() { return "digging out " + Job.xyz(a) + " to " + Job.xyz(b) + (now == null ? "" : ", " + now.now()); }
    @Override public End soon(ClaudeEntity g) { long all = BlockPos.betweenClosedStream(a, b).count(), open = BlockPos.betweenClosedStream(a, b).filter(p -> g.level().getBlockState(p).getShape(g.level(), p).isEmpty()).count(); String stays = Collect.stays(g, left, s -> !s.isAir()); return new End(stays.isEmpty(), open + " of " + all + " are clear" + stays); }
    /** What the last block of it took that still stood. (Just broken it's air, a tick: "About 6 s left", 105 blocks to go, and it was 60) */
    private double one;
    /** The rest of it as if it were all like the block he's at (no more than 200 counted: that many are far from done). */
    @Override public double left(ClaudeEntity g) { double n = now == null ? -1 : now.left(g); if (at != null && !g.level().getBlockState(at).getShape(g.level(), at).isEmpty()) one = Dig.wets(g, Collect.ticks(g, at)); return n < 0 ? -1 : n + (BlockPos.betweenClosedStream(a, b).filter(p -> !left.containsKey(p) && !g.level().getBlockState(p).getShape(g.level(), p).isEmpty()).limit(200).count() - 1) * one; }

    @Override public End tick(ClaudeEntity g, Keys k) {
        while (true) { // (the next one begins in the tick the last one ended)
            if (now != null && g.tickCount % 5 == 0 && Dig.sight(g, g.getEyePosition(), at) == null) { BlockPos p = next(g); if (p != null && !p.equals(at) && Dig.sight(g, g.getEyePosition(), p) != null) { at = p; now = dig(); } } // (gravel that came down in front of the next one)
            if (now != null) { End e = now.tick(g, k); if (e == null) return null; if (e.ok()) dug = foot = true; else if (!g.level().getBlockState(at).isAir()) { left.put(at, e.says()); Body.why(g, Job.xyz(at) + ": " + e.says(), "digging out {} to {}: {} not done: {} (DigOut.tick)", Job.xyz(a), Job.xyz(b), Job.xyz(at), e.says()); } now = null; }
            if (at != null && Reflex.falls(g, at) || !g.level().getEntitiesOfClass(FallingBlockEntity.class, AABB.encapsulatingFullBlocks(a, b)).isEmpty()) return null; // (gravel on its way down into it)
            at = next(g); if (at != null) { now = dig(); continue; }
            if (dug && !left.isEmpty()) { dug = false; left.clear(); continue; } // (what's gone since may have been in the way)
            String stays = Collect.stays(g, left, s -> !s.isAir()); return stays.isEmpty() ? End.done("") : End.cant("it's dug out but for what you couldn't" + stays);
        }
    }
    private BlockPos next(ClaudeEntity g) {
        ServerLevel l = g.serverLevel(); Way w = new Way(g); Vec3 eye = g.getEyePosition(); int feet = g.blockPosition().getY(); BlockPos best = null; double most = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(a, b)) {
            if (left.containsKey(p) || l.isLoaded(p) && l.getBlockState(p).getShape(l, p).isEmpty()) continue;
            double off = Math.sqrt(p.distToCenterSqr(eye)) + 1000 * Math.max(0, feet - p.getY()) + (Collect.on(g.position(), p) ? 500 : 0); if (off >= most || Dig.sight(g, eye, p) == null && (off += 100) >= most) continue;
            String no = Collect.stands(g, w, p, theirs); if (no != null) { left.put(p.immutable(), no); continue; }
            best = p.immutable(); most = off;
        }
        return best;
    }
}
