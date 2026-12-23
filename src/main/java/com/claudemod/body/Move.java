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
    /** Ticks till it's over, as near as can be told while he's at it; -1: no telling. */
    default double left(ClaudeEntity g) { return -1; }
    /** How it's going, once there's a telling: ok when nothing stands against it any more. */
    default End soon(ClaudeEntity g) { return null; }
}
