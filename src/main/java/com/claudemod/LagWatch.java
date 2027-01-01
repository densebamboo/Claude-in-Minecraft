package com.claudemod;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A server tick that runs long, or what comes between two of them (packets, chunks, his calls): the server thread's stack logged while it is stuck, so a stall names its own cause (D2D 10:24-10:30 11-10: 32-49 s stalls with nothing in the log). */
public final class LagWatch {
    /** What the server thread is at, and since when. */
    private record At(String what, long since, Thread on, MinecraftServer of) {}
    private static volatile At at; private static Thread watcher;
    private LagWatch() {}

    public static void onTickPre(ServerTickEvent.Pre e) {
        at = new At("tick " + e.getServer().getTickCount(), System.nanoTime(), Thread.currentThread(), e.getServer()); if (watcher == null) start(); // (a world reopened runs a new server thread)
    }
    /** The last whole tick's length (stage 2469 reads it). */
    public static volatile long lastTickMs;
    private static long lastSlowLog;
    public static void onTickPost(ServerTickEvent.Post e) {
        At was = at; if (was == null) return; long now = System.nanoTime(), ms = (now - was.since) / 1_000_000; lastTickMs = ms; at = new At("what comes between " + was.what + " and the next", now, was.on, was.of);
        if (ms >= 1000 && System.currentTimeMillis() - lastSlowLog > 10_000) { lastSlowLog = System.currentTimeMillis(); ClaudeMod.LOGGER.warn("[Claude lag] {} took {} ms", was.what, ms); } // (the stack comes from the watcher)
    }

    private static synchronized void start() {
        if (watcher != null) return;
        watcher = new Thread(() -> {
            At logged = null; int samples = 0;
            while (true) {
                long slept = System.nanoTime(), cleaned = cleaned(); try { Thread.sleep(250); } catch (InterruptedException ie) { return; } slept = (System.nanoTime() - slept) / 1_000_000 - 250;
                long gc = cleaned() - cleaned; if (slept > 500 || slept > 100 && gc > 200) { ClaudeMod.LOGGER.warn("[Claude lag] the whole program stood still for {} ms, not a tick alone; cleaning its memory took {} ms in that time", slept, gc); continue; } // (it sleeps into a freeze, so up to 250 ms of one don't show here: two of 603 and 740 ms went without a word)
                At now = at; if (now == null || !now.of.isRunning() || now.of.isPaused()) continue;
                long ms = (System.nanoTime() - now.since) / 1_000_000;
                if (now != logged) { logged = now; samples = 0; }
                if (samples >= 4 || ms < 1000L << samples) continue; // a sample at 1, 2, 4 and 8 s into one tick (at 3 s the 2.2 s ticks went unsampled, live 14:15:24 11-10; at 1.5 one of 1.05 s, 12-26 11:53:30)
                samples++;
                StringBuilder sb = new StringBuilder(); int n = 0; StackTraceElement[] all = now.on.getStackTrace();
                for (StackTraceElement el : all) if (el == all[0] || ours(el)) { if (n++ >= 40) break; sb.append("\n    at ").append(el); } // (where it is, then only the game's and the mods' own: five stalls of 12-26 were forty lines of one library, and who had called it stood below them)
                ClaudeMod.LOGGER.warn("[Claude lag] {} has run {} ms on the server thread; it is at:{}", now.what, ms, sb);
            }
        }, "claude-lagwatch");
        watcher.setDaemon(true); watcher.start();
    }
    /** The game's or a mod's: that loader is theirs, Java and the libraries have others. */
    private static boolean ours(StackTraceElement el) { return "TRANSFORMER".equals(el.getClassLoaderName()); }
    private static Thread sampler;
    /** What fills his ticks: for that many seconds, where the server thread is in the game's and the mods' code, looked at some 20 times a second. Never on a beat of 50 ms: that's a tick's own, and each look would fall into the same part of it. false: one is at it already. */
    public static synchronized boolean sample(int seconds) {
        At now = at; if (now == null || sampler != null && sampler.isAlive()) return false;
        sampler = new Thread(() -> {
            Map<String, Integer> top = new HashMap<>(), whose = new HashMap<>(); int n = 0; long end = System.nanoTime() + seconds * 1_000_000_000L;
            while (System.nanoTime() < end && now.on.isAlive()) {
                try { Thread.sleep(ThreadLocalRandom.current().nextInt(20, 81)); } catch (InterruptedException e) { return; }
                String in = null, mod = null; for (StackTraceElement el : now.on.getStackTrace()) if (ours(el)) {
                    if (in == null) in = el.getClassName() + "." + el.getMethodName(); if (!el.getClassName().startsWith("net.minecraft.") && !el.getClassName().startsWith("net.neoforged.")) { mod = el.getModuleName(); break; } }
                n++; top.merge(in == null ? "neither the game nor a mod" : in, 1, Integer::sum); whose.merge(mod == null ? "the game" : mod, 1, Integer::sum);
            }
            ClaudeMod.LOGGER.info("[Claude lag] {} s of the server thread, looked at {} times. Where it was:{}\n  Whose code had it there:{}", seconds, n, most(top, n), most(whose, n));
        }, "claude-lagsample");
        sampler.setDaemon(true); sampler.start(); return true;
    }
    private static String most(Map<String, Integer> of, int n) { return of.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(15).map(e -> String.format("\n    %5.1f %%  %s", 100.0 * e.getValue() / n, e.getKey())).collect(java.util.stream.Collectors.joining()); }
    /** ms the program has spent on cleaning its memory so far. */
    private static long cleaned() { return java.lang.management.ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(java.lang.management.GarbageCollectorMXBean::getCollectionTime).sum(); }
}
