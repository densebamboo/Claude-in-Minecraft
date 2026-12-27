package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Owners;
import com.claudemod.mind.Job;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Everything between two corners broken: a tunnel, a room, a pit. The nearest first; what's under his feet from the top down, the block he stands on last of its layer. */
final class DigOut implements Move {
    /** As much as the game's own /fill takes. */
    static final int MOST = 32768;

    private final BlockPos a, b; private boolean foot; private Move now; private BlockPos at, cut; private boolean dug, hot; private final java.util.Set<BlockPos> closed = new java.util.HashSet<>();
    /** What stays, and why. */
    private final Map<BlockPos, String> left = new LinkedHashMap<>();
    /** foot: he has begun on it, and the rest he gets to on foot: no hole beside it to come round to the other end. */
    DigOut(BlockPos a, BlockPos b, boolean foot) { this.a = a; this.b = b; this.foot = only = foot; }
    private final boolean only;
    /** A means to something else (Dig.way). */
    DigOut way() { way = true; return this; } private boolean way;
    /** Somebody's work that he took out of there. */
    private final Map<BlockPos, net.minecraft.world.level.block.Block> was = new java.util.HashMap<>();
    private Dig dig(ClaudeEntity g) { if (!way && Owners.work(g, at) != null) was.put(at, FarSight.is(g, at).getBlock()); Dig d = new Dig(at, foot).careful().low(low).leaves(poor, goes); return way ? d.way() : d; }

    /** Ore his tool gets nothing from: it stays, till he says it twice (Dig.no). */
    private java.util.Set<BlockPos> poor = new java.util.HashSet<>(); private java.util.Set<net.minecraft.world.level.block.Block> goes = new java.util.HashSet<>();
    DigOut leaves(java.util.Set<BlockPos> poor, java.util.Set<net.minecraft.world.level.block.Block> goes) { this.poor = poor; this.goes = goes; return this; }
    private boolean low;
    /** Each of them crouched (Dig.low). */
    DigOut low(boolean low) { this.low = low; return this; }

    @Override public String now() { return "digging out " + Job.xyz(a) + " to " + Job.xyz(b) + (now == null ? "" : ", " + now.now()); }
    @Override public End soon(ClaudeEntity g) { long all = BlockPos.betweenClosedStream(a, b).count(), open = BlockPos.betweenClosedStream(a, b).filter(p -> FarSight.is(g, p).getShape(g.level(), p).isEmpty()).count(); String stays = Collect.stays(g, left, s -> !s.isAir()); return new End(stays.isEmpty(), open + " of " + all + " are clear" + stays); }
    /** What the last block of it took that still stood. (Just broken it's air, a tick: "About 6 s left", 105 blocks to go, and it was 60) */
    private double one;
    /** The rest of it as if it were all like the block he's at (no more than 200 counted: that many are far from done). */
    @Override public double left(ClaudeEntity g) { double n = now == null ? -1 : now.left(g); if (at != null && !FarSight.is(g, at).getShape(g.level(), at).isEmpty()) one = Dig.wets(g, Collect.ticks(g, at)); return n < 0 ? -1 : n + (BlockPos.betweenClosedStream(a, b).filter(p -> !left.containsKey(p) && !FarSight.is(g, p).getShape(g.level(), p).isEmpty()).limit(200).count() - 1) * one; }

    /** Till then he has time to say something else: in there is what he set down himself, a bed, a chest. (Run 7, 12-24 20:06:32: his tunnel took the bed he had just slept in, and he read of it 106 s later) */
    private int wait = -1;

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (wait < 0) {
            boolean just = BlockPos.betweenClosedStream(a, b).allMatch(p -> FarSight.is(g, p).getShape(g.level(), p).isEmpty() || Job.just(g, GlobalPos.of(g.level().dimension(), p.immutable()))); // (nothing in it but what he set a moment ago: that's what he means. A bed in a tunnel's way he may have forgotten)
            List<BlockPos> own = just ? List.of() : BlockPos.betweenClosedStream(a, b).filter(p -> { BlockState s = FarSight.is(g, p); return "you built".equals(Owners.work(g, p)) && !Owners.light(g.level(), p, s) && !Tunnel.rubble(new ItemStack(s.getBlock())); }).map(BlockPos::immutable).toList(); wait = own.isEmpty() ? 0 : g.tickCount + 80;
            if (!own.isEmpty()) Body.tell(g, "Where you dig now stands what you built: " + Way.names(g, own) + ". You begin on it in 4 s, in case you say something else.", true);
        }
        if (g.tickCount < wait) return null;
        for (long since = System.nanoTime(); ; ) { if (late(since)) return null; // (the next one begins in the tick the last one ended)
            if (now instanceof Dig && g.tickCount % 5 == 0 && Dig.sight(g, g.getEyePosition(), at) == null) { BlockPos p = next(g); if (p != null && !p.equals(at) && Dig.sight(g, g.getEyePosition(), p) != null) { at = p; now = dig(g); } } // (gravel that came down in front of the next one)
            if (now != null) { End e = now.tick(g, k); if (e == null) return null; if (now instanceof Place) { now = null; continue; } if (e.ok()) { dug = foot = true; cut = at; if (Walk.block(g, Tunnel::rubble) >= 0) closed.clear(); /* (through the hole he gets at what he couldn't before) */ } else if (!FarSight.is(g, at).isAir()) { left.put(at, e.says()); Body.why(g, Job.xyz(at) + ": " + e.says(), "digging out {} to {}: {} not done: {} (DigOut.tick)", Job.xyz(a), Job.xyz(b), Job.xyz(at), e.says()); } now = null; }
            if (at != null && Reflex.falls(g, at) || !g.level().getEntitiesOfClass(FallingBlockEntity.class, AABB.encapsulatingFullBlocks(a, b)).isEmpty()) return null; // (gravel on its way down into it)
            if (cut != null) { now = Dig.dam(g, cut, closed); if (now != null) continue; cut = null; } // (what he let in there he closes before it runs)
            at = next(g); if (at != null) { now = Dig.dam(g, at, closed); if (now == null) now = dig(g); continue; }
            if (!hot && left.values().removeIf(Collect.LAVA::equals)) { hot = true; continue; } // (now those too)
            if (dug && !left.isEmpty()) { dug = false; left.clear(); continue; } // (what's gone since may have been in the way)
            if (foot && !only && !left.isEmpty()) { foot = false; left.clear(); continue; } // (through with what he gets to on foot: now up to the rest on blocks of his, or in to it. The top log of a palm, 7 over the ground, he left hanging)
            String stays = Collect.stays(g, left, s -> !s.isAir()); return stays.isEmpty() ? End.done(Build.rest(g, was, p -> false).replaceFirst("^\\. ", "")) : End.cant("it's dug out but for what you couldn't" + stays);
        }
    }
    private BlockPos next(ClaudeEntity g) { return next(g, BlockPos.betweenClosed(a, b), left, hot); }
    /** Of those the one to break now: in reach and in sight first, then the nearest; what's under his feet last. */
    static BlockPos next(ClaudeEntity g, Iterable<BlockPos> of, Map<BlockPos, String> left, boolean hot) {
        ServerLevel l = g.serverLevel(); Vec3 eye = g.getEyePosition(); int feet = g.blockPosition().getY(); BlockPos best = null; double most = Double.MAX_VALUE;
        for (BlockPos p : of) {
            if (left.containsKey(p) || FarSight.there(l, p) && FarSight.is(g, p).getShape(l, p).isEmpty()) continue;
            double off = Math.sqrt(p.distToCenterSqr(eye)) + 1000 * Math.max(0, feet - p.getY()) + (Collect.on(g, p) ? 500 : 0) + (FarSight.is(g, p.above()).getBlock() instanceof net.minecraft.world.level.block.Fallable ? 50 : 0) /* (from its top down: at the foot of a heap of gravel he waits for the rest of it each time) */; if (off >= most || Dig.sight(g, eye, p) == null && (off += 100) >= most) continue;
            String no = Collect.stands(g, p, hot); if (no != null) { left.put(p.immutable(), no); continue; }
            best = p.immutable(); most = off;
        }
        return best;
    }
}
