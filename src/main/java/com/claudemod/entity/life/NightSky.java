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
 * lost and what took it. night.out and Decide.danger price the open night from them (rate: his record, seeded with the s1 runs'
 * stretches); they were a steady danger.hits_per_s_open_night before, and these lines are what it is measured from (D2D 12-17: s1-171a's walk was priced ~0.12 HP/s and took 7 HP in its first 27 s; the 22
 * night fights on the land over the s1 rehearsals came as bursts, 5.4 HP each, and how long he was out was never logged).
 * Out: the Overworld, from dark (Decide.darkAt) to dawn, sky light 4+ where he stands (Decide.nightOut's own test). A stretch
 * closes after night_sky.gap_s out of it, at dawn, or at his death.
 */
public final class NightSky {
    private NightSky() {}
    private static final class Stretch { int start, last; long todStart, todLast; BlockPos from, to; float hpStart, hpLow; double lost, raw; final java.util.Map<String, double[]> by = new java.util.TreeMap<>(); final java.util.Set<java.util.UUID> foes = new java.util.HashSet<>(); }
    /** His night-sky record, summed: seconds out, encounters (each mob that hurt him on a stretch), raw HP (his armor taken back out). */
    private static final class Rec { double s, enc, raw, ws, wb; }
    private static final java.util.Map<java.util.UUID, Rec> REC = new java.util.HashMap<>();
    /** Tests: his record set by hand (null: read again from his file). */
    public static void recordForTest(ClaudeEntity g, double s, double enc, double raw) { Rec r = new Rec(); r.s = s; r.enc = enc; r.raw = raw; REC.put(g.getUUID(), r); }
    private static java.nio.file.Path recFile(ClaudeEntity g) { var p = CombatLog.botLog(g); return p == null ? null : p.resolveSibling("nightsky.jsonl"); }
    private static Rec rec(ClaudeEntity g) {
        Rec r = REC.get(g.getUUID()); if (r != null) return r; r = new Rec(); var f = recFile(g);
        if (f != null && java.nio.file.Files.exists(f)) try { for (String l : java.nio.file.Files.readAllLines(f)) { var m = java.util.regex.Pattern.compile("\"(s|enc|raw|ws|wb)\":([0-9.]+)").matcher(l); while (m.find()) { double v = Double.parseDouble(m.group(2)); switch (m.group(1)) { case "s" -> r.s += v; case "enc" -> r.enc += v; case "ws" -> r.ws += v; case "wb" -> r.wb += v; default -> r.raw += v; } } } } catch (java.io.IOException e) { ClaudeMod.LOGGER.warn("[Claude night sky] his record unread: {}", e.toString()); }
        REC.put(g.getUUID(), r); said(g, "read"); return r;
    }
    /**
     * The open night as he has met it: {encounters a second out under the night sky, raw HP an encounter}. Seeded with every
     * stretch the s1 rehearsals logged by 12-18 (D2D 12-18, wip/nightsky-fit.py over reh-s*.log): 36 stretches, 3311 s out, 14
     * encounters (each kind of mob that hurt him on a stretch), 88.6 raw HP: one each ~236 s, ~6.3 raw (~5.6 HP at armor 6); his own
     * stretches add to both. Each encounter is a burst (a skeleton's 2-3 arrows, a zombie's bites), never a steady drip.
     */
    public static double[] rate(ClaudeEntity g) { Rec r = rec(g); double e0 = Weights.w("night_sky.seed_encounters", 14); return new double[] {(r.enc + e0) / (r.s + Weights.w("night_sky.seed_s", 3311)), (r.raw + Weights.w("night_sky.seed_raw_hp", 88.6)) / (r.enc + e0)}; }
    /**
     * His pace on a trip under the night sky, blocks a second from where he set out to where he got under cover: the fights, holds,
     * dodges and detours of a night walk in it, which a sprint over the straight line never has (rehearsal s1-362d 13:45:54: 206 off
     * priced ~37 s out, the stretch it led to 182 s, 10 HP). Seeded with the s1 runs' stretches to 12-18 that ended under cover 20+
     * blocks on: 8 of them, 611 blocks in 730 s, 0.84 a second; his own such stretches add.
     */
    public static double pace(ClaudeEntity g) { Rec r = rec(g); return Math.max(0.1, (r.wb + Weights.w("night_sky.seed_walk_blocks", 611)) / (r.ws + Weights.w("night_sky.seed_walk_s", 730))); }
    /**
     * The spread of a night's rate, a gamma's shape: nights differ (the s1 runs' rate went from 0 in 698 s to 8 in 644 s, a shape of
     * ~1 between runs, night_sky.spread_k) and his record of them is thin (its encounters, seed's with his: the mean's own shape).
     * Small: a bad night likely, the chance of one priced (Decide.nightRiskS); it tightens as his record grows.
     */
    public static double spread(ClaudeEntity g) { Rec r = rec(g); return 1 / (1 / Weights.w("night_sky.spread_k", 1.0) + 1 / Math.max(1, r.enc + Weights.w("night_sky.seed_encounters", 14))); }
    /** An encounter's raw HP as he is armed now: the record's (rate) were fought with a diamond sword, 3 swings to a kill (night_sky.ref_kill_s), and its hits run as long as the fight; his own kill of a 20-HP mob, i-frames 0.5 s, over that. Bare hands, ~20 swings: ~5x. Stage 2363, naked on the grass at night with no pile on: the record's 5.6 HP an encounter priced the night as go. */
    public static double rawNow(ClaudeEntity g) { double[] m = HuntPatrol.melee(g); double kill = Math.ceil(20 / m[0]) * Math.max(m[1], 0.5); return rate(g)[1] * Math.max(1, kill / Weights.w("night_sky.ref_kill_s", 1.875)); }
    private static void said(ClaudeEntity g, String why) { Rec r = REC.get(g.getUUID()); double[] k = rate(g); ClaudeMod.LOGGER.info("[Claude night sky] his night record ({}): {} encounter(s) in {} s out, with the seed 14 in 3311 s: one each ~{} s, ~{} HP raw each (~{} through his armor {} now) (NightSky.rate)", why, (int) r.enc, (int) r.s, Math.round(1 / k[0]), String.format("%.1f", k[1]), String.format("%.1f", Decide.throughArmor(g, k[1])), g.getArmorValue()); }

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
        if (lost > 0 && src.getEntity() instanceof net.minecraft.world.entity.Mob mob) { s.foes.add(mob.getUUID()); s.raw += lost / Math.max(0.05, Decide.throughArmor(g, 1)); }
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
        int secs = Math.max(1, (s.last - s.start) / 20); Rec r = rec(g); var f = recFile(g); if (f == null) return; // (no record of his: a test's stretches stay off it, the seed alone prices)
        r.s += secs; r.enc += s.foes.size(); r.raw += s.raw;
        double went = Math.sqrt(Math.pow(s.to.getX() - s.from.getX(), 2) + Math.pow(s.to.getZ() - s.from.getZ(), 2)); boolean trip = "under cover".equals(why) && went >= Weights.w("night_sky.walk_min_blocks", 20); if (trip) { r.ws += secs; r.wb += went; } // (a trip: out, on 20+ blocks, under cover at its end: his night pace, NightSky.pace)
        if (f != null) try { java.nio.file.Files.createDirectories(f.getParent()); java.nio.file.Files.writeString(f, String.format(java.util.Locale.ROOT, "{\"s\":%d,\"enc\":%d,\"raw\":%.2f,\"armor\":%d%s}%n", secs, s.foes.size(), s.raw, g.getArmorValue(), trip ? String.format(java.util.Locale.ROOT, ",\"ws\":%d,\"wb\":%.1f", secs, went) : ""), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND); } catch (java.io.IOException e) { ClaudeMod.LOGGER.warn("[Claude night sky] his record not written: {}", e.toString()); }
        said(g, "a stretch added");
    }
}
