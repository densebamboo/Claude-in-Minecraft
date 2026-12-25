package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Another move, till a block or a creature of a kind comes in sight that he hadn't seen there when it began. */
final class Until implements Move {
    static final String SAYS = "\"until\":{\"type\":\"string\",\"description\":\"a block, #a tag for any of a kind, or a creature: stop when one comes in sight that you hadn't seen there before (diamond_ore, #logs, lava, blaze). One you only hear, or see drip, doesn't stop it: you're told, and it goes on\"}";

    private final Move move; private final Predicate<BlockState> is; /** What came to his eyes since it began (Body.took). */ final LongOpenHashSet fresh = new LongOpenHashSet(); private Collect.Look look; private boolean began; private BlockPos found;
    private String who; private boolean came;
    /** who: a creature, by its kind. */
    Until(Move move, String who) { this(move, (Predicate<BlockState>) null); this.who = who; }
    Until(Move move, Predicate<BlockState> is) { this.move = move; this.is = is; }

    /** what: a block or a kind of creature. */
    boolean after(Object what) { return what instanceof net.minecraft.world.level.block.Block b ? is != null && is.test(b.defaultBlockState()) : who != null && what instanceof net.minecraft.world.entity.EntityType<?> k && who.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(k).toString()); }
    /** It ended because that came in sight. */
    boolean met() { return came || found != null; }
    @Override public String now() { return move.now(); }
    @Override public double left(ClaudeEntity g) { return move.left(g); }
    @Override public int got() { return move.got(); }
    @Override public boolean stays() { return move.stays(); }
    @Override public End soon(ClaudeEntity g) { End e = move.soon(g); return e == null || !e.ok() ? e : End.done(e.says() + ". Nothing new in sight of what you look out for"); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (who != null) {
            var met = Body.of(g).met; if (!began) for (var e : g.serverLevel().getAllEntities()) { var at = com.claudemod.entity.life.Perception.lastSeen(g, e); if (at != null && Hand.named(e, who)) met.put(e.getUUID(), at); }
            if (!began || g.tickCount % 5 == 0) for (var e : Hand.all(g, who)) { var at = met.put(e.getUUID(), e.position()); if (began && (at == null || at.distanceTo(e.position()) > 16 /* (it walks about where it is; farther off is another place) */)) { came = true; return End.done(e.getName().getString().toLowerCase(java.util.Locale.ROOT) + " at " + Job.xyz(e.blockPosition()) + " is in sight, so you stopped " + move.now()); } }
            began = true; return move.tick(g, k);
        }
        if (!began) { if (look == null) look = new Collect.Look(is, p -> false); if (!look.run(g, 10_000_000)) return null; began = true; look = null; fresh.clear(); } // (first all he sees from here)
        // (not all he knows less what he knew at first: a chunk that came in later had its ores for new, 315 blocks off and seen days before. Main, 12-25 02:51)
        Predicate<BlockPos> news = p -> fresh.contains(p.asLong()); if (found == null && g.tickCount % 10 == 0) { var near = new Collect.Look(is, news); near.most = 16 * 16; near.run(g, 2_000_000); found = near.best; } // (the whole look takes 30 s among 30,000 ores: one beside him doesn't wait for it)
        if (look == null) look = new Collect.Look(is, news); if (found == null && look.run(g, 2_000_000)) { found = look.best; look = null; }
        if (found != null && (g.onGround() || g.isInWater() || g.onClimbable())) return End.done(Way.name(g.level().getBlockState(found)) + " at " + Job.xyz(found) + " is in sight, so you stopped " + move.now());
        return move.tick(g, k);
    }
}
