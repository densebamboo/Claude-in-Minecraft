package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;

/** One thing he does, a tick at a time: it presses keys and says how it ended. A job is a move with another move in hand. */
public interface Move {
    /** Null: still at it. */
    End tick(ClaudeEntity g, Keys k);
    /** What he's at, in his words. */
    String now();
    /** His feet stay at it, whatever is after him: no backing off from it, no fight on foot, a blow only at what's about to hit him. */
    default boolean stays() { return false; }
    /** How much of it is done, for one that gets on where neither his feet nor his pack show it. */
    default int got() { return 0; }
    /** This one is what it's about: what shows over it (`sign`; none: he's off it) comes with how it ended, and by itself no more. */
    default boolean shown(net.minecraft.world.entity.Entity e, String sign) { return false; }
    /** He sent for this by its name. */
    default boolean fetches(net.minecraft.world.item.ItemStack t) { return false; }
    /** Ticks till it's over, as near as can be told while he's at it; -1: no telling. */
    default double left(ClaudeEntity g) { return -1; }
    /** How it's going, once there's a telling: ok when nothing stands against it any more. */
    default End soon(ClaudeEntity g) { return null; }
    /** A whole tick's time went into this one: the rest of it comes in the next. (The dragon run, 12-24 06:29:51: his tunnel began the same walk over and over in one tick, and the server stood for good.) */
    default boolean late(long since) { return late(since, now()); }
    static boolean late(long since, String at) { long ms = (System.nanoTime() - since) / 1_000_000; if (ms > 50) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}: {} ms in one tick, the rest in the next (Move.late)", at, ms); return ms > 50; }
}
