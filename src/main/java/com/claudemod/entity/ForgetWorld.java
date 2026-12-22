package com.claudemod.entity;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import com.claudemod.ClaudeMod;

/**
 * What the world before left in his body's static memory, forgotten as a server starts: nobody is in yet, and all he knows of this
 * world is in its own file. Every static map, set or list that holds a place, a cell, a player's, mob's or his own id, a body or a
 * task, wherever it is, so one added later is forgotten too; and those keyed by a text that names a place or a world, by name.
 * What he has learned of the game itself (foods, mobs, weights, recipes) is keyed by its kind and stays. Audit 2026-12-21, finding 11.
 */
public final class ForgetWorld {
    private ForgetWorld() {}

    private static final Set<String> OF_A_WORLD = Set.of("java.util.UUID", "net.minecraft.core.BlockPos", "net.minecraft.core.GlobalPos", "com.claudemod.entity.life.Consent$Line", "java.lang.Long", "com.claudemod.entity.ClaudeEntity", "com.claudemod.entity.life.Task", "com.claudemod.entity.life.Skills$Step",
            "net.minecraft.world.level.levelgen.structure.BoundingBox", "net.minecraft.world.phys.Vec3");
    /** Class.field, where the type doesn't say it. */
    private static final Set<String> BY_NAME = Set.of("Perception.signsSeen", "Perception.signsHeard", "Structures.chunkPieces", "ClaudeLife.structNoted", "ClaudeLife.relightTries", "ClaudeLife.obsClimbPlan", "ClaudeLife.nookSaid", "ClaudeLife.jobStart",
            "PortalMap.walkedFrom", "PortalMap.walkedTo", "Decide.walks", "TripPlan.seenMemo", "TripPlan.legMemo", "TripPlan.reachMemo", "TripPlan.RISK", "MindLog.lines", "MindLog.seen", "MindLog.pending", "Watchdog.filed", "Refusals.BY", "ClaudeEntity.dropNoted", "WorkGoal.sdSaid", "WorkGoal.pickupSaid");
    /** Stamps of the clock on the wall or caps on what he spends: not a world's. */
    private static final Set<String> KEPT = Set.of("ClaudeApi.thinks", "ClaudeApi.stuckThinks");

    public static void all() {
        int maps = 0, held = 0; long t0 = System.nanoTime();
        var info = net.neoforged.fml.ModList.get().getModFileById(ClaudeMod.MODID); if (info == null) return;
        for (var d : info.getFile().getScanResult().getClasses()) {
            String n = d.clazz().getClassName(); if (!n.matches("com\\.claudemod\\.(director|entity|context|llm)\\..*")) continue;
            Field[] fs; try { fs = Class.forName(n, false, ForgetWorld.class.getClassLoader()).getDeclaredFields(); } catch (Throwable e) { ClaudeMod.LOGGER.warn("[Claude] {} not looked through for the last world's memory: {} (ForgetWorld.all)", n, e.toString()); continue; }
            for (Field f : fs) { if (!Modifier.isStatic(f.getModifiers()) || !Map.class.isAssignableFrom(f.getType()) && !Collection.class.isAssignableFrom(f.getType())) continue;
                String at = n.substring(n.lastIndexOf('.') + 1) + "." + f.getName(); if (KEPT.contains(at) || !BY_NAME.contains(at) && !ofAWorld(f)) continue;
                try { f.setAccessible(true); Object v = f.get(null); int k = v instanceof Map<?, ?> m ? m.size() : v instanceof Collection<?> c ? c.size() : 0; if (k == 0) continue;
                    if (v instanceof Map<?, ?> m) m.clear(); else ((Collection<?>) v).clear(); maps++; held += k; }
                catch (UnsupportedOperationException e) { /* a constant list */ } catch (Throwable e) { ClaudeMod.LOGGER.warn("[Claude] {} not cleared of the last world's memory: {} (ForgetWorld.all)", at, e.toString()); } } }
        if (maps > 0) ClaudeMod.LOGGER.info("[Claude] a new server: {} thing(s) of the world before forgotten, in {} places, {} ms (ForgetWorld.all)", held, maps, (System.nanoTime() - t0) / 1_000_000);
    }
    /** Its keys (a map's first type), or a list's or set's things, are of one world. */
    private static boolean ofAWorld(Field f) { return f.getGenericType() instanceof ParameterizedType p && p.getActualTypeArguments().length > 0 && OF_A_WORLD.contains(p.getActualTypeArguments()[0].getTypeName().replaceAll("\\[\\]$", "")); }
}
