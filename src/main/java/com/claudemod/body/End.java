package com.claudemod.body;

/** How a move ended: done, or it can't be done, with the thing in the world and its place. (That he stopped it needs no word from it.) */
public record End(boolean ok, String says) {
    public static End done(String what) { return new End(true, what); }
    public static End cant(String what) { return new End(false, what); }
}
