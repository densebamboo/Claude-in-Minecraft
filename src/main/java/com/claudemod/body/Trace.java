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

    private final java.util.Map<String, int[]> hits = new java.util.HashMap<>();
    /** The same one hurt him three times in ten seconds: whatever his body does about it isn't enough, and he hears it, with what that was. Once a minute for each. (A boss rammed him four times where he stood, and all he was told were the four hits: 12-29 22:41, stage 3341) */
    void hurt(net.minecraft.world.damagesource.DamageSource by) {
        if (by == null || by.getEntity() == null || by.getEntity() == g) return; String who = by.getEntity().getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); int t = g.tickCount; int[] h = hits.computeIfAbsent(who, w -> new int[] {-9999, -9999, -9999, -9999}); // (its last three, and when he was told)
        h[0] = h[1]; h[1] = h[2]; h[2] = t; if (t - h[0] > SPAN || t - h[3] < 1200) return; h[3] = t; String did = Body.of(g).reflex.does, own = Body.of(g).mine.feet().isEmpty() ? "none" : Body.of(g).mine.feet(); did = did == null ? "nothing by itself" : did;
        ClaudeMod.LOGGER.info("[Claude body] odd: hurt three times in {} s by a {}, at {}, his body did: {}; a reflex of his own had his feet: {} (Trace.hurt)", (t - h[0]) / 20.0, who, Job.xyz(g.blockPosition()), did, own);
        Body.tell(g, "The " + who + " has hurt you 3 times in " + Math.max(1, (t - h[0]) / 20) + " s. What your body did about it wasn't enough: " + did + ". " + (own.isEmpty() ? "What you see of how it does it, a `reflex` of yours can answer." : "Your own reflex " + own + " had your feet as it hit: call `reflex` with its name to see or change it, with an empty `when` to drop it."), true);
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
