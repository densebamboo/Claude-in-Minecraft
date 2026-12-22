package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;

/** One thing he does, a tick at a time: it presses keys and says how it ended. A job is a move with another move in hand. */
public interface Move {
    /** Null: still at it. */
    End tick(ClaudeEntity g, Keys k);
    /** What he's at, in his words. */
    String now();
}
