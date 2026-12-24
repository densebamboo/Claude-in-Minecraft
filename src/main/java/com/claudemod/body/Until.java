package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Another move, till a block or a creature of a kind comes in sight that he hadn't seen when it began. */
final class Until implements Move {
    static final String SAYS = "\"until\":{\"type\":\"string\",\"description\":\"a block, #a tag for any of a kind, or a creature: stop when one comes in sight that you hadn't seen before (diamond_ore, #logs, lava, blaze). One you only hear, or see drip, doesn't stop it: you're told, and it goes on\"}";

    private final Move move; private final Predicate<BlockState> is; private final LongOpenHashSet had = new LongOpenHashSet(); private Collect.Look look; private boolean began; private BlockPos found;
    private String who; private final java.util.Set<java.util.UUID> met = new java.util.HashSet<>();
    /** who: a creature, by its kind. */
    Until(Move move, String who) { this(move, (Predicate<BlockState>) null); this.who = who; }
    Until(Move move, Predicate<BlockState> is) { this.move = move; this.is = is; }

    /** what: a block or a kind of creature. */
    boolean after(Object what) { return what instanceof net.minecraft.world.level.block.Block b ? is != null && is.test(b.defaultBlockState()) : who != null && what instanceof net.minecraft.world.entity.EntityType<?> k && who.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(k).toString()); }
    @Override public String now() { return move.now(); }
    @Override public double left(ClaudeEntity g) { return move.left(g); }
    @Override public int got() { return move.got(); }
    @Override public boolean stays() { return move.stays(); }
    @Override public End soon(ClaudeEntity g) { End e = move.soon(g); return e == null || !e.ok() ? e : End.done(e.says() + ". Nothing new in sight of what you look out for"); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (who != null) {
            if (!began || g.tickCount % 5 == 0) for (var e : Hand.all(g, who)) if (met.add(e.getUUID()) && began) return End.done(e.getName().getString().toLowerCase(java.util.Locale.ROOT) + " at " + Job.xyz(e.blockPosition()) + " is in sight, so you stopped " + move.now());
            began = true; return move.tick(g, k);
        }
        if (!began) { if (look == null) look = new Collect.Look(is, p -> { had.add(p.asLong()); return false; }); if (!look.run(g, 10_000_000)) return null; began = true; look = null; } // (first all he sees from here)
        if (look == null) look = new Collect.Look(is, p -> !had.contains(p.asLong())); if (found == null && look.run(g, 2_000_000)) { found = look.best; look = null; }
        if (found != null && (g.onGround() || g.isInWater() || g.onClimbable())) return End.done(Way.name(g.level().getBlockState(found)) + " at " + Job.xyz(found) + " is in sight, so you stopped " + move.now());
        return move.tick(g, k);
    }
}
