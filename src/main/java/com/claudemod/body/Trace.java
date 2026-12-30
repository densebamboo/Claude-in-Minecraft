package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/**
 * What his body did and ran into, each line with its time, for himself (`look` record): his calls and how each ended, what his body notes of itself in the log, and
 * where he wanted on and didn't get on. (12-29, 22:50: asked whether he's bugged he had nothing to go by, and all that said why stood in the server's log.)
 * shortcut: a restart forgets it; the server's log still has it.
 */
public final class Trace {
    private static final int KEEP = 600, LONG = 240, SPAN = 200;
    /** Whose turn it is on this thread: his body's lines in the log don't say whose they are. */
    public static final ThreadLocal<ClaudeEntity> TURN = new ThreadLocal<>();
    private final ClaudeEntity g; private final ArrayDeque<String> lines = new ArrayDeque<>(); private String shape = ""; private int times;
    private Vec3 from, last; private double way; private int ticks, wanted, odd;

    Trace(ClaudeEntity g) { this.g = g; }
    /** The same him, after a death. */
    Trace(ClaudeEntity g, Trace was) { this(g); lines.addAll(was.lines); }

    /** A line of the log written in his turn. (No body of his yet: it's being made right now.) */
    public static void logged(String line) { ClaudeEntity g = TURN.get(); if (g != null && g.body != null && line.startsWith("[Claude body] ")) g.body.trace.add(line.substring(14)); }
    public static void add(ClaudeEntity g, String line) { if (Body.on()) Body.of(g).trace.add(line); }
    public static List<String> of(ClaudeEntity g) { return Body.on() ? List.copyOf(Body.of(g).trace.lines) : List.of(); }

    /** The same again but for its numbers: the first and the latest stay, and how often. */
    private void add(String line) {
        line = line.replace('\n', ' '); if (line.length() > LONG) line = line.substring(0, LONG) + "..."; String k = line.replaceAll("-?\\d+(\\.\\d+)?", "#");
        times = k.equals(shape) ? times + 1 : 1; shape = k; if (times > 2) lines.removeLast();
        lines.add(Hud.clock() + " " + line + (times > 2 ? " (" + times + " times in a row)" : "")); if (lines.size() > KEEP) lines.removeFirst();
    }

    /** Each tick: did ten seconds of wanting on get him anywhere? wants: his feet are what it hangs on, no fight, no work of his hands. */
    void tick(boolean wants, String what) {
        Vec3 p = g.position(); if (from == null) from = last = p; way += p.distanceTo(last); last = p; if (wants) wanted++;
        if (++ticks < SPAN) return;
        String is = wanted < SPAN * 9 / 10 ? null : way < 1 ? "stood still" : p.distanceTo(from) < 2 && way > 8 ? "went to and fro" : null; from = p; way = ticks = wanted = 0;
        if (is == null) { if (odd > 0) ClaudeMod.LOGGER.info("[Claude body] gets on again, after {} s (Trace.tick)", odd * SPAN / 20); odd = 0; return; }
        ClaudeMod.LOGGER.info("[Claude body] odd: {} for {} s at {}, and wanted on: {} (Trace.tick)", is, ++odd * SPAN / 20, Job.xyz(g.blockPosition()), what);
        if (odd == 1) Body.tell(g, "Your body " + is + " for 10 s at " + Job.xyz(g.blockPosition()) + ", and it was to get on: " + what + ". What it ran into is in your record (`look`).", false);
    }
}
