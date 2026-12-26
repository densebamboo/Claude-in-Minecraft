package com.claudemod.entity.body;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Another mod's code that throws on something of his (his death, his kill, his arrow's hit) is caught here and logged with the mod's
 * name; what he was doing goes on. A client's own clicks and moves are caught by the server's packet handling; he has no client, so
 * the same throw came up inside an entity's tick, and the game stops the server for one there ("Ticking entity", rr-audit 12-21).
 * Only what is his is caught: anyone else's entity still ends the way the game has it. See HisTickMixin and HisHurtMixin.
 */
public final class Guard {
    private Guard() {}
    private static final Pattern MIXED_IN = Pattern.compile("\\$[a-z]{3}\\d{3}\\$([a-z0-9_]+)\\$"); // (a mod's code mixed into the game's own class: the method's name carries the mod's id)
    private static final Map<String, long[]> SAID = new HashMap<>(); // what threw where -> {when it was last logged, times since}
    /** The last one's line (tests). */
    public static String last = "";

    /** Runs a step of his; false if it threw. */
    public static boolean run(String what, Runnable step) {
        try { step.run(); return true; }
        catch (RuntimeException | LinkageError e) { caught(what, e); return false; } // (LinkageError: a mod built against another version of the game or of a mod)
    }

    public static void caught(String what, Throwable e) {
        String at = thrower(e); long now = System.currentTimeMillis(); long[] was = SAID.computeIfAbsent(what + "|" + at, k -> new long[] {0, 0});
        last = at + " on " + what;
        if (now - was[0] < 60_000) { was[1]++; return; } // (every tick or every hit: once a minute, with the count)
        ClaudeMod.LOGGER.error("[Claude guard] {} threw on {}{}: caught, the server and he go on (Guard.caught)", at, what, was[1] == 0 ? "" : " (" + was[1] + " more in the last minute)", e);
        was[0] = now; was[1] = 0;
    }

    /** Whose code threw: the topmost frame that isn't the game's, the loader's or Java's, as "mod (Class.method:line)". */
    static String thrower(Throwable e) {
        Throwable t = e; while (t.getCause() != null) t = t.getCause();
        for (StackTraceElement f : t.getStackTrace()) {
            Matcher m = MIXED_IN.matcher(f.getMethodName());
            String cls = f.getClassName(); boolean game = cls.startsWith("net.minecraft.") || cls.startsWith("net.neoforged.") || cls.startsWith("com.mojang.") || cls.startsWith("java.") || cls.startsWith("jdk.") || cls.startsWith("com.llamalad7.");
            if (!m.find()) { if (game) continue; return (f.getModuleName() == null ? "a mod" : f.getModuleName()) + " (" + cls.substring(cls.lastIndexOf('.') + 1) + "." + f.getMethodName() + ":" + f.getLineNumber() + ")"; }
            return m.group(1) + " (" + cls.substring(cls.lastIndexOf('.') + 1) + "." + f.getMethodName() + ":" + f.getLineNumber() + ")";
        }
        return "the game";
    }

    /** The places in our code that had the server wait for land, each said once. (tests) */
    public static final java.util.Set<String> WAITS = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** The server is about to stand still till that land is there: whose line of ours asked, and what of the game's it called. What isn't loaded nobody sees: that line has to ask first (FarSight.there). (11.4 s for everybody, main 12-23, 13:20:55) */
    public static void waits(int cx, int cz) {
        String asked = "?"; for (var f : Thread.currentThread().getStackTrace()) { String cls = f.getClassName(), at = cls.substring(cls.lastIndexOf('.') + 1) + "." + f.getMethodName();
            if (cls.startsWith("com.claudemod.") && !cls.startsWith("com.claudemod.entity.body.Guard")) { at += ":" + f.getLineNumber(); if (!cls.startsWith("com.claudemod.test.") && WAITS.add(at)) ClaudeMod.LOGGER.warn("[Claude guard] the server waits for land at chunk {} {}: {} called {} there (Guard.waits)", cx, cz, at, asked); return; }
            if (at.equals("ServerPlayer.doTick")) return; /* (what the game does in any player's tick: the land round a map in his pack) */ if (cls.startsWith("net.minecraft.") && !cls.endsWith(".ServerChunkCache")) asked = at; }
    }

    /** An entity whose tick is his doing: himself, what he rides, or a shot, a cloud or lit TNT of his. */
    public static boolean his(Entity e) { return e instanceof ClaudeEntity || shot(e) || e.hasPassenger(p -> p instanceof ClaudeEntity); }
    /** (a thing he dropped is no shot: it stays, whatever threw) */
    public static boolean shot(Entity e) { return !(e instanceof ItemEntity) && e instanceof TraceableEntity t && t.getOwner() instanceof ClaudeEntity; }
    /** A hurt that is his: on him, by him or by something of his, or on one whose death would be his kill. */
    public static boolean his(LivingEntity hurt, Entity by) { return hurt instanceof ClaudeEntity || by instanceof ClaudeEntity || hurt.getKillCredit() instanceof ClaudeEntity; }
}
