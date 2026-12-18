package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

/**
 * His stretches out under the night sky, one "[Claude night sky]" line each: how long, when, where, his health over it, the HP
 * lost and what took it. night.out and Decide.danger price the open night as a steady danger.hits_per_s_open_night; these lines
 * are what that rate is measured from (D2D 12-17: s1-171a's walk was priced ~0.12 HP/s and took 7 HP in its first 27 s; the 22
 * night fights on the land over the s1 rehearsals came as bursts, 5.4 HP each, and how long he was out was never logged).
 * Out: the Overworld, from dark (Decide.darkAt) to dawn, sky light 4+ where he stands (Decide.nightOut's own test). A stretch
 * closes after night_sky.gap_s out of it, at dawn, or at his death.
 */
public final class NightSky {
    private NightSky() {}
    private static final class Stretch { int start, last; long todStart, todLast; BlockPos from, to; float hpStart, hpLow; double lost; final java.util.Map<String, double[]> by = new java.util.TreeMap<>(); }
    private static final java.util.Map<java.util.UUID, Stretch> open = new java.util.HashMap<>();
    /** The last line written (tests). */
    public static String lastSaid = "";

    /** Out under the night sky where he stands now. */
    public static boolean out(ClaudeEntity g) {
        if (!(g.level() instanceof ServerLevel lv) || lv.dimension() != Level.OVERWORLD) return false;
        long tod = lv.getDayTime() % 24000;
        return tod >= Decide.darkAt(lv, tod) && tod < 23460 && lv.getBrightness(LightLayer.SKY, g.blockPosition()) >= 4;
    }

    /** Each second: a stretch opened, carried on or closed. */
    public static void tick(ClaudeEntity g) {
        if (g.tickCount % 20 != 0 || !(g.level() instanceof ServerLevel lv)) return;
        Stretch s = open.get(g.getUUID()); long tod = lv.getDayTime() % 24000;
        if (out(g)) {
            if (s == null) { s = new Stretch(); s.start = g.tickCount; s.todStart = tod; s.from = g.blockPosition(); s.hpStart = s.hpLow = g.getHealth(); open.put(g.getUUID(), s); }
            s.last = g.tickCount; s.todLast = tod; s.to = g.blockPosition(); s.hpLow = Math.min(s.hpLow, g.getHealth());
        } else if (s != null && (g.tickCount - s.last >= 20 * Weights.w("night_sky.gap_s", 5) || g.tickCount < s.last)) close(g, out0(g, tod)); // (a few seconds under a tree or a ledge is the same stretch)
    }
    private static String out0(ClaudeEntity g, long tod) { return g.level().dimension() != Level.OVERWORLD ? "out of the Overworld" : tod >= 23460 || tod < 12000 ? "dawn" : "under cover"; }

    /** A hit taken: on the stretch he's out in, closed if it killed him. */
    public static void hit(ClaudeEntity g, DamageSource src, float lost) {
        Stretch s = open.get(g.getUUID()); if (s == null) return;
        if (lost > 0) { String k = src.getEntity() != null ? src.getEntity().getType().getDescription().getString() + (src.getMsgId().equals("arrow") ? " (arrow)" : "") : src.getMsgId();
            double[] v = s.by.computeIfAbsent(k, x -> new double[2]); v[0]++; v[1] += lost; s.lost += lost; s.hpLow = Math.min(s.hpLow, g.getHealth()); }
        if (g.getHealth() <= 0) close(g, "his death");
    }

    private static void close(ClaudeEntity g, String why) {
        Stretch s = open.remove(g.getUUID()); if (s == null) return;
        StringBuilder by = new StringBuilder(); for (var e : s.by.entrySet()) by.append(by.length() == 0 ? ": " : ", ").append(e.getKey()).append(' ').append((int) e.getValue()[0]).append(" hit(s) ").append(String.format("%.1f", e.getValue()[1]));
        lastSaid = String.format("out under the night sky %d s (day time %d-%d), %s to %s, health %.0f -> %.0f (lowest %.0f), %.1f HP lost%s; armor %d; ended by %s (NightSky)",
                Math.max(1, (s.last - s.start) / 20), s.todStart, s.todLast, s.from.toShortString(), s.to.toShortString(), s.hpStart, g.getHealth(), s.hpLow, s.lost, by, g.getArmorValue(), why);
        ClaudeMod.LOGGER.info("[Claude night sky] {}", lastSaid);
    }
}
