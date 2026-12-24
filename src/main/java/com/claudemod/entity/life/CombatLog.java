package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/**
 * His fights as episodes, both sides counted, and each one reviewed (the user 11-08: "elite at combat in any scenario ... more
 * detailed logging to enemies as well to track his combat performance"; "indirect reinforcement learning ... very obvious where
 * time was wasted, and where something should have been done differently").
 *
 * An episode opens on the first hit either way or the first fight/flee decision, and closes after combat.episode_quiet_s with
 * neither, or at his death. Per enemy: its HP at the start and end, the hits and damage each way (crits too), the shots it
 * loosed at him, its closest approach, killed or not. His side: swings (charged or not, landed or not), shield blocks, the time
 * he stood with a charged hit and a foe in reach, hits taken running, blast damage, every combat decision with the HP and time
 * that followed it (its credit) and the weights it read.
 *
 * The review: an ideal time (sprint in, every hit charged) against the time it took, then each waste as "lost: what; better:
 * what", and the decision that cost the most HP with the weights that priced it and which way they were off. Closed: one
 * "[Claude combat]" line, one "[Claude combat review]" line, and a JSON line in world/claude/combat.jsonl for
 * tools/combat_report.py (the tuning report across fights).
 */
public final class CombatLog {
    private CombatLog() {}

    static final class Foe {
        final String type, full; final UUID id; final double dist0; final float max; float hp0; // (type: the path, as combat.jsonl has always keyed it; full: with its namespace, for the bestiary)
        float hpLast; double minDist; int hitsOnHim, shots, hitsTaken, crits; float dmgOnHim, dmgTaken; boolean killed;
        Foe(LivingEntity m, ClaudeEntity g) { type = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(); full = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString(); id = m.getUUID(); dist0 = m.distanceTo(g); hp0 = hpLast = m.getHealth(); max = m.getMaxHealth(); minDist = dist0; }
    }
    /** One decision (repeats of the same pick folded in) and what followed it till the next. */
    static final class Dec {
        final long t; final String key; final long s; int n = 1; final float taken0, dealt0; final Map<String, Double> weights = new LinkedHashMap<>();
        Dec(long t, String key, long s, float taken0, float dealt0) { this.t = t; this.key = key; this.s = s; this.taken0 = taken0; this.dealt0 = dealt0; }
    }
    static final class Fight {
        final int n; final long start; long last; final float hp0; float hpMin; final int armor; String weapon; final String offhand, dim; final boolean underground, night;
        double dps, speed; // his full-charge damage per second with what he swung (the hand at the start till his first swing)
        final Map<UUID, Foe> foes = new LinkedHashMap<>(); final List<Dec> decs = new ArrayList<>(); final Map<String, Double> pending = new LinkedHashMap<>(); final Map<String, Integer> idleBy = new TreeMap<>(), moves = new TreeMap<>(), missWhy = new TreeMap<>(), foeHurtBy = new TreeMap<>(); final Map<String, Long> moveLast = new HashMap<>();
        int swings, landed, weakSwings, blocked, hitsOnHim, flips, readyIdle, runHits, shotThroughShield, attackTicks, fleeTicks, otherTicks, ticks;
        float dealt, taken, blastHp, runHp, burnHp; String lastPick; Vec3 lastPos; double moved; boolean readyLast;
        Fight(ClaudeEntity g, int n) {
            this.n = n; start = last = g.tickCount; hp0 = hpMin = g.getHealth(); armor = g.getArmorValue();
            weapon = BuiltInRegistries.ITEM.getKey(g.getMainHandItem().getItem()).getPath(); offhand = BuiltInRegistries.ITEM.getKey(g.getOffhandItem().getItem()).getPath();
            dim = g.level().dimension().location().getPath(); underground = g.level() instanceof net.minecraft.server.level.ServerLevel sl && com.claudemod.entity.goals.WorkGoal.underground(sl, g.blockPosition());
            night = !com.claudemod.director.ClaudeLife.dayHere(g.level()); lastPos = g.position();
            speed = g.getAttributeValue(Attributes.ATTACK_SPEED); dps = g.getAttributeValue(Attributes.ATTACK_DAMAGE) / com.claudemod.entity.goals.WorkGoal.hitS(speed);
        }
        Foe foe(LivingEntity m, ClaudeEntity g) { return foes.computeIfAbsent(m.getUUID(), k -> new Foe(m, g)); }
        String state(ClaudeEntity g) { return g.currentTask == null ? "idle" : g.currentTask.getClass().getSimpleName(); }
    }

    private static final Map<UUID, Fight> OPEN = new HashMap<>();
    private static Fight CUR; // the fight of the bot ticking now: the weights read are its decisions' (one server thread)
    private static int counter;
    private static double w(String n, double d) { return Weights.w(n, d); }

    static Fight open(ClaudeEntity g) {
        Fight f = OPEN.get(g.getUUID());
        if (f == null) { f = new Fight(g, ++counter); OPEN.put(g.getUUID(), f); }
        f.last = g.tickCount; return f;
    }
    /** The fight open now, if any (tests, his own state lines): a record, never a "danger now" gate, as it stays open while anything within 16 targets him unseen (ClaudeLife.threatNow, stage 2329). */
    public static boolean inFight(ClaudeEntity g) { return OPEN.containsKey(g.getUUID()); }

    /** A weight read (Weights.w): a combat one, inside a fight, rides on his next decision. */
    static void read(String name, double v) {
        Fight f = CUR; if (f == null || f.pending.size() > 24) return;
        if (name.startsWith("fight.") || name.startsWith("flee.") || name.startsWith("cover.") || name.startsWith("creeper.") || name.startsWith("escape.") || name.startsWith("blaze.") || name.startsWith("enderman."))
            f.pending.put(name, v);
    }

    /** A hit on him (ClaudeEntity.hurt, after vanilla resolved it). */
    public static void hitHim(ClaudeEntity g, DamageSource src, float amount, float lost, boolean blocked) {
        Bestiary.hit(g, src, amount, lost, blocked); // (every hit by a mob, for his record of its kind: before the filters below)
        { Fight fb = OPEN.get(g.getUUID()); if (src.is(DamageTypeTags.IS_FIRE) && !(src.getEntity() instanceof LivingEntity) && fb != null && lost > 0 && g.isAlive()) { fb.burnHp += lost; fb.hpMin = Math.min(fb.hpMin, g.getHealth()); return; } } // (the burn a fireball left him in: his HP as surely as the hit; World 21 live 15:08:37 12-14, "took 1.7 HP in 1 hits" of a fight he died in to the burn; stage 2402)
        if (!(src.getEntity() instanceof LivingEntity m) || !(m instanceof Enemy) || !g.isAlive() || g.getHealth() <= 0) return; // (the lethal hit is counted at his death: died())
        Fight f = open(g); Foe o = f.foe(m, g);
        if (blocked) { f.blocked++; return; }
        if (lost <= 0) return;
        o.hitsOnHim++; o.dmgOnHim += lost; f.hitsOnHim++; f.taken += lost; f.hpMin = Math.min(f.hpMin, g.getHealth());
        if (src.is(DamageTypeTags.IS_EXPLOSION)) f.blastHp += lost;
        if (src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile && g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD)) f.shotThroughShield++;
        if (f.state(g).equals("Flee")) { f.runHits++; f.runHp += lost; }
    }
    /** A shot loosed at him (an arrow or fireball whose shooter is after him, as it enters the world). */
    public static void shotAt(ClaudeEntity g, LivingEntity shooter) {
        if (!(shooter instanceof Enemy)) return;
        open(g).foe(shooter, g).shots++;
    }
    /** His hit on a mob (LivingDamageEvent.Post with him as the source). */
    public static void hitBy(ClaudeEntity g, LivingEntity m, float dmg, boolean crit) {
        if (!(m instanceof Enemy)) return;
        Fight f = open(g); boolean fresh = !f.foes.containsKey(m.getUUID()); Foe o = f.foe(m, g);
        if (fresh) o.hp0 = o.hpLast = Math.min(o.max, m.getHealth() + dmg); // first met by his hit: its HP before it (the event is after)
        float real = Math.min(dmg, o.hpLast); // what it lost, not the overkill
        o.hitsTaken++; o.dmgTaken += real; if (crit) o.crits++; o.hpLast = m.getHealth(); f.landed++; f.dealt += real;
    }
    public static void killed(ClaudeEntity g, LivingEntity m) {
        Fight f = OPEN.get(g.getUUID()); if (f == null) return;
        Foe o = f.foes.get(m.getUUID()); if (o != null) { o.killed = true; o.hpLast = 0; }
    }
    /** A combat move he made (CombatBrain): counted once per use (a use: the move again after combat.move_gap_ticks without it). */
    public static void move(ClaudeEntity g, String name) {
        Fight f = OPEN.get(g.getUUID()); if (f == null) return;
        Long last = f.moveLast.put(name, (long) g.tickCount);
        if (last == null || g.tickCount - last > w("combat.move_gap_ticks", 10)) f.moves.merge(name, 1, Integer::sum);
    }
    /** A swing that took nothing, and why (ClaudeEntity.attack). */
    public static void missed(ClaudeEntity g, String why) { Fight f = OPEN.get(g.getUUID()); if (f != null) f.missWhy.merge(why, 1, Integer::sum); }
    /** A swing of his at a mob (hit or miss), before vanilla resets the charge. */
    public static void swing(ClaudeEntity g) {
        Fight f = OPEN.get(g.getUUID()); if (f == null) return;
        if (f.swings == 0) { f.weapon = BuiltInRegistries.ITEM.getKey(g.getMainHandItem().getItem()).getPath(); f.speed = g.getAttributeValue(Attributes.ATTACK_SPEED); f.dps = g.getAttributeValue(Attributes.ATTACK_DAMAGE) / com.claudemod.entity.goals.WorkGoal.hitS(f.speed); } // what he fought with: the fight opens before equipWeapon, and the summaries read wooden_sword or cobblestone with the iron sword swinging (D2D 11-10)
        f.swings++; if (g.getAttackStrengthScale(0.5f) < w("combat.review.charged", 0.9)) f.weakSwings++;
    }
    /** A fight/flee/cover decision (Decide.choose): the pick, its price, the weights read since the last one; a flip when the pick changes. */
    private static final java.util.Set<java.util.UUID> PROBING = new java.util.HashSet<>();
    /** A decision asked for its prices only, its pick not acted on (WorkGoal.clearOfHunters reads fight.flee's): kept off his record while on. */
    public static void probing(ClaudeEntity g, boolean on) { if (on) PROBING.add(g.getUUID()); else PROBING.remove(g.getUUID()); }
    public static int flipsForTest(ClaudeEntity g) { Fight f = OPEN.get(g.getUUID()); return f == null ? -1 : f.flips; }
    public static void decision(ClaudeEntity g, String area, String pick, double s) {
        if (g == null || g.level().isClientSide || PROBING.contains(g.getUUID())) return;
        boolean opens = area.startsWith("fight") || area.startsWith("flee");
        Fight f = opens ? open(g) : OPEN.get(g.getUUID()); // cover/escape/blaze/... only counted inside a fight (cover.leave runs at night too)
        if (f == null || !(opens || area.startsWith("cover") || area.startsWith("escape") || area.startsWith("blaze") || area.startsWith("enderman") || area.startsWith("walk.mob"))) return;
        if (f.lastPick != null && !f.lastPick.equals(pick)) f.flips++;
        f.lastPick = pick;
        String key = area + ":" + pick; Dec last = f.decs.isEmpty() ? null : f.decs.get(f.decs.size() - 1);
        if (last != null && last.key.equals(key)) { last.n++; last.weights.putAll(f.pending); f.pending.clear(); return; } // the same pick every tick: one entry, counted
        if (f.decs.size() >= w("combat.max_decisions_kept", 40)) return;
        Dec d = new Dec(g.tickCount - f.start, key, Math.round(s), f.taken, f.dealt); d.weights.putAll(f.pending); f.pending.clear(); f.decs.add(d);
    }

    /** Every tick of his: foes' distances, his path, a charged hit unused, the quiet clock. */
    public static void tick(ClaudeEntity g) {
        Fight f = OPEN.get(g.getUUID()); CUR = f; if (f == null) return;
        f.ticks++;
        switch (f.state(g)) { case "Attack" -> f.attackTicks++; case "Flee" -> f.fleeTicks++; default -> f.otherTicks++; }
        f.moved += g.position().distanceTo(f.lastPos); f.lastPos = g.position(); f.hpMin = Math.min(f.hpMin, g.getHealth());
        boolean ready = false;
        if (g.level() instanceof net.minecraft.server.level.ServerLevel sl && g.getAttackStrengthScale(0.5f) >= w("combat.review.charged", 0.9))
            for (Foe o : f.foes.values()) if (sl.getEntity(o.id) instanceof LivingEntity m && m.isAlive() && m.getBoundingBox().distanceToSqr(g.getEyePosition()) <= 9.0 && g.hasLineOfSight(m)) { ready = true; break; }
        if (ready && f.readyLast) { f.readyIdle++; f.idleBy.merge(f.state(g), 1, Integer::sum); } // (charged at two tick starts running, a foe in reach both: no swing between)
        f.readyLast = ready;
        if (f.ticks % 5 == 0 && g.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            for (Foe o : f.foes.values()) if (sl.getEntity(o.id) instanceof LivingEntity m && m.isAlive()) { o.minDist = Math.min(o.minDist, m.distanceTo(g)); o.hpLast = m.getHealth(); }
            boolean hunted = !g.level().getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(w("combat.episode_hunt_r", 16)), m -> m.isAlive() && m instanceof Enemy && m.getTarget() == g).isEmpty();
            if (hunted) f.last = g.tickCount; // (one still after him keeps it open)
        }
        if (g.tickCount - f.last > w("combat.episode_quiet_s", 10) * 20) close(g, f, null);
    }
    /** Closes his open fight now (the combat benchmark's stage end). */
    public static void closeNow(ClaudeEntity g) { Fight f = OPEN.get(g.getUUID()); if (f != null) close(g, f, null); }
    /** His death: the open fight closes as lost. */
    public static void died(ClaudeEntity g, DamageSource src) {
        if (src.getEntity() instanceof LivingEntity m0 && m0 != g) Bestiary.diedTo(g, m0);
        if (src.getEntity() instanceof LivingEntity m && m instanceof Enemy) { Fight f0 = open(g); Foe o = f0.foe(m, g); o.hitsOnHim++; f0.hitsOnHim++; } // the killing blow (hurt's hook runs after the death)
        Fight f = OPEN.get(g.getUUID()); if (f != null) close(g, f, "died to " + src.getMsgId() + (src.getEntity() == null ? "" : " (" + BuiltInRegistries.ENTITY_TYPE.getKey(src.getEntity().getType()).getPath() + ")")); }

    /** The review of a closed fight: the ideal time against his, each waste as lost/better, the costliest decision. */
    static List<String> review(Fight f, String outcome, double secs, List<float[]> credit) {
        List<String> out = new ArrayList<>();
        double charge = f.dps > 0 ? 1 : 0; // (no weapon attributes: no ideal)
        float foeHp = 0; double near = Double.MAX_VALUE; for (Foe o : f.foes.values()) { foeHp += o.hp0; near = Math.min(near, o.dist0); }
        if (charge > 0 && (outcome.equals("won") || outcome.startsWith("lost"))) {
            double ideal = Math.max(0, near - 3) / w("combat.review.sprint_bps", 5.6) + foeHp / f.dps;
            if (secs > ideal + w("combat.review.slack_s", 1.5)) out.add(String.format("%.1f s over the ideal %.1f s (%.0f HP of foes at %.1f HP/s, every hit charged)", secs - ideal, ideal, foeHp, f.dps));
        }
        double idleS = f.readyIdle / 20.0;
        if (idleS >= w("combat.review.ready_idle_min_s", 0.5)) out.add(String.format("lost %.1f s: a charged hit and a foe in reach, no swing (%s); better: swing the tick the charge is full", idleS, String.join(", ", f.idleBy.entrySet().stream().map(e -> e.getKey() + " " + String.format("%.1f", e.getValue() / 20.0) + " s").toList())));
        if (f.weakSwings > 0) out.add(String.format("lost %d swings to half charge (weak hits); better: wait out the charge (%.2f s with this weapon)", f.weakSwings, 1 / Math.max(0.1, f.speed)));
        int miss = Math.max(0, f.swings - f.landed);
        if (miss >= w("combat.review.miss_min", 2)) out.add(String.format("lost %d of %d swings that landed nothing (%s); better: swing in reach, charged, after its hurt flash", miss, f.swings, f.missWhy.isEmpty() ? "?" : String.join(", ", f.missWhy.entrySet().stream().map(e -> e.getKey() + " " + e.getValue()).toList())));
        int crits = 0; for (Foe o : f.foes.values()) crits += o.crits;
        if (f.landed >= w("combat.review.crit_min_landed", 4) && crits * 4 < f.landed) out.add(String.format("%d crits in %d hits; better: jump-hits (falling) do 1.5x", crits, f.landed));
        if (f.shotThroughShield > 0) out.add(String.format("took %d shots with a shield in hand; better: shield up toward the shooter while closing in", f.shotThroughShield));
        if (f.blastHp > 0) out.add(String.format("took %.1f HP from a blast; better: back off at the hiss, or hit it out of its fuse", f.blastHp));
        if (f.runHits > 0) out.add(String.format("took %d hits (%.1f HP) running; better: fight what keeps pace, or run before it's in reach", f.runHits, f.runHp));
        if (f.flips > w("combat.review.flips_max", 2)) out.add(String.format("%d flips between picks; better: one choice held till something changes", f.flips));
        int worst = -1; float worstHp = 0;
        for (int i = 0; i < credit.size(); i++) if (credit.get(i)[0] > worstHp) { worstHp = credit.get(i)[0]; worst = i; }
        if (worst >= 0 && worstHp >= w("combat.review.blame_min_hp", 4)) {
            Dec d = f.decs.get(worst); String pick = d.key.substring(d.key.indexOf(':') + 1);
            out.add(String.format("costliest pick %s at %.1f s: %.1f HP lost after it (%.1f dealt); its price ~%d was too low%s", d.key, d.t / 20.0, worstHp, credit.get(worst)[1], d.s,
                    d.weights.isEmpty() ? "" : ": weights " + String.join(", ", d.weights.keySet().stream().filter(k -> pick.equals("fight") ? k.startsWith("fight.") : !k.startsWith("fight.")).limit(6).toList())));
        }
        return out;
    }

    /** (tests) his own record kept as out of a test, under LearnedStore.rootOverride */
    public static boolean ownRecordForTest;
    public static java.nio.file.Path botLogForTest(ClaudeEntity g) { return botLog(g); }
    /** His fight record kept per bot outside the world (config/claude/learned/<bot>/records/combat.jsonl), as what he learns is, so a new world starts on what his fights have taught him (D2D 12-17: a new world started his creepers back on the 11-05 weights); null under the game-test server, where the run's own world keeps it, so each run starts clean. */
    public static java.nio.file.Path botLog(ClaudeEntity g) { return g.getServer() == null || g.getServer() instanceof net.minecraft.gametest.framework.GameTestServer && !ownRecordForTest ? null : LearnedStore.dir(g.getGameProfile().getName(), LearnedStore.Kind.RECORD).resolve("combat.jsonl"); }
    /** His recorded fights, oldest first: his own record once he has one, else this world's (combat.jsonl). */
    static List<String> recordLines(ClaudeEntity g) throws java.io.IOException {
        for (var p : new java.nio.file.Path[] {botLog(g), g.getServer() == null ? null : g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("combat.jsonl")}) if (p != null && java.nio.file.Files.exists(p)) return java.nio.file.Files.readAllLines(p);
        return List.of();
    }
    private static final Map<UUID, Map<Long, Double>> PACE = new HashMap<>(); // his seconds of attacking per swing, as his fights have gone, by the ticks a hit takes at the attack speed he had (a running mean; seeded from combat.jsonl)
    private static long hitTicks(double speed) { return Math.round(20 * com.claudemod.entity.goals.WorkGoal.hitS(speed)); }
    /** His own seconds per swing in a fight, from his recorded fights: the attack time over the swings (the walk in, the chase, the cover breaks), a running mean over fights of 3+ swings, seeded at the first ask from the last 30 in combat.jsonl, each attack speed on its own (a world or a pack where his swings are full at once says nothing of one where they aren't). NaN: none on record at the speed his best weapon has now. The fight's price runs at this pace (WorkGoal.fleePriced): at the sword's ideal 0.6 s it priced every fight 3-7x too short, and the hits he'd take with it (live World 18 12-06: 13 magma cubes "~6 HP of hits" at 19 health, 17.9 taken, dead; 4 archers "~7 HP", 28.8 taken, dead; a wither skeleton "~5 HP", 17.5 taken, dead). Stage 1935. */
    public static double secsPerSwing(ClaudeEntity g) {
        var m = PACE.computeIfAbsent(g.getUUID(), k -> seedPace(g)); Double v = m.get(hitTicks(com.claudemod.entity.goals.WorkGoal.weaponSpeed(g, com.claudemod.entity.goals.WorkGoal.bestWeapon(g))));
        return v != null ? v : m.getOrDefault(-1L, Double.NaN);
    }
    private static Map<Long, Double> seedPace(ClaudeEntity g) {
        Map<Long, double[]> sum = new TreeMap<>();
        try { var lines = recordLines(g); var pa = java.util.regex.Pattern.compile("\"attackS\":([0-9.]+)"); var ps = java.util.regex.Pattern.compile("\"swings\":([0-9]+)"); var pv = java.util.regex.Pattern.compile("\"speed\":([0-9.]+)"); var pw = java.util.regex.Pattern.compile("\"weapon\":\"([a-z0-9_]+)\".*?\"dps\":([0-9.]+)");
            for (int i = lines.size() - 1; i >= 0; i--) { String l = lines.get(i); var ma = pa.matcher(l); var ms = ps.matcher(l); if (!ma.find() || !ms.find()) continue;
                double a = Double.parseDouble(ma.group(1)), speed; int s = Integer.parseInt(ms.group(1)); if (s < 3 || a <= 0) continue;
                var mv = pv.matcher(l); var mw = pw.matcher(l); if (mv.find()) speed = Double.parseDouble(mv.group(1)); else if (mw.find()) speed = Double.parseDouble(mw.group(2)) / com.claudemod.entity.goals.WorkGoal.weaponDamage(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(mw.group(1))).getDefaultInstance()); else continue; // (from before the speed was written: his damage a second over the weapon's a hit)
                double[] n = sum.computeIfAbsent(hitTicks(speed), k -> new double[2]); if (n[1] < 30) { n[0] += Math.min(8, a / s); n[1]++; } } }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude combat] couldn't read his pace from combat.jsonl: {}", e.toString()); }
        Map<Long, Double> m = new HashMap<>(); StringBuilder said = new StringBuilder(); sum.forEach((k, v) -> { m.put(k, v[0] / v[1]); said.append(String.format("%s%.2f s a swing where a hit takes %d ticks (%d fights)", said.length() == 0 ? "" : ", ", v[0] / v[1], k, (int) v[1])); });
        ClaudeMod.LOGGER.info("[Claude combat] his pace in a fight: {} (fights of 3+ swings on record) (CombatLog.secsPerSwing)", said.length() == 0 ? "none on record" : said);
        return m;
    }
    /** (tests) that pace in his record at that attack speed alone. */
    public static void paceForTest(ClaudeEntity g, double speed, double v) { PACE.put(g.getUUID(), new HashMap<>(Map.of(hitTicks(speed), v))); }
    /** (tests) that pace at any speed. */
    public static void paceForTest(ClaudeEntity g, double v) { PACE.put(g.getUUID(), new HashMap<>(Map.of(-1L, v))); }
    private static final Map<UUID, Map<String, int[]>> HITS = new HashMap<>(); // his record per foe type, shield in hand or not: {its hits on him, his hits on it}
    /** The hits a foe of this type lands on him per hit he lands on it, as his fights have gone, with the shield in his hand or not: over the foes he hit (a run from one is no fight), the last 200 fights in combat.jsonl and each closed since. NaN under fight.record_min_swings of his hits on that type. The fight's price per melee mob (WorkGoal.fleePriced): one hit-rate weight over the fight's length at his pace priced a wither skeleton at full health, armor 17 and the shield in hand at ~13 HP and he ran (live 11:49:22 12-06); his record: wither skeletons with the shield 0.30 hits a hit of his, zombies 0.11, magma cubes 0.53, zombies with no shield 0.32 (World 17: 0.32, 0.12, 0.30, 0.30). Stage 1943. */
    public static double hitsPerSwing(ClaudeEntity g, String type, boolean shield) {
        int[] v = HITS.computeIfAbsent(g.getUUID(), k -> seedHits(g)).get(type + (shield ? "|shield" : "|bare"));
        return v == null || v[1] < w("fight.record_min_swings", 20) ? Double.NaN : (double) v[0] / v[1];
    }
    private static Map<String, int[]> seedHits(ClaudeEntity g) {
        Map<String, int[]> m = new HashMap<>();
        try { var lines = recordLines(g);
            if (!lines.isEmpty()) {
                var off = java.util.regex.Pattern.compile("\"offhand\":\"([a-z0-9_]+)\""); var foe = java.util.regex.Pattern.compile("\"type\":\"([a-z0-9_]+)\"[^{}]*?\"hitsOnHim\":([0-9]+)[^{}]*?\"hitsTaken\":([0-9]+)");
                for (int i = Math.max(0, lines.size() - 200); i < lines.size(); i++) { var mo = off.matcher(lines.get(i)); String sh = mo.find() && mo.group(1).equals("shield") ? "|shield" : "|bare";
                    var mf = foe.matcher(lines.get(i)); while (mf.find()) { addHits(m, mf.group(1) + sh, Integer.parseInt(mf.group(2)), Integer.parseInt(mf.group(3))); addFight(g.getUUID(), mf.group(1) + sh, Integer.parseInt(mf.group(2)), Integer.parseInt(mf.group(3))); } } } }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude combat] couldn't read his hit record from combat.jsonl: {}", e.toString()); }
        ClaudeMod.LOGGER.info("[Claude combat] his hit record (its hits on him / his on it): {} (CombatLog.hitsPerSwing)", m.isEmpty() ? "none" : String.join(", ", m.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> e.getKey() + " " + e.getValue()[0] + "/" + e.getValue()[1]).toList()));
        return m;
    }
    /** (tests) a foe type's record, and the cached records forgotten so the next ask reads the file again. */
    public static void hitsForTest(ClaudeEntity g, String key, int its, int his) { HITS.computeIfAbsent(g.getUUID(), k -> seedHits(g)).put(key, new int[] {its, his}); }
    public static void forgetRecordsForTest(ClaudeEntity g) { FIGHTS.remove(g.getUUID()); HITS.remove(g.getUUID()); PACE.remove(g.getUUID()); BLASTS.remove(g.getUUID()); }
    private static void addHits(Map<String, int[]> m, String key, int its, int his) { if (his > 0) { int[] v = m.computeIfAbsent(key, k -> new int[2]); v[0] += its; v[1] += his; } }
    private static void addFight(UUID id, String key, int its, int his) { if (his > 0) FIGHTS.computeIfAbsent(id, k -> new HashMap<>()).computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(new int[] {its, his}); }
    private static final Map<UUID, Map<String, java.util.List<int[]>>> FIGHTS = new HashMap<>(); // each fight's {its hits on him, his on it} per foe type and shield, as HITS sums them
    /**
     * How wide its fights with him spread, as a gamma-Poisson's shape k: each fight's hits on him against his record's rate times his
     * hits in it, their dispersion D (1 for a steady rate), k = the mean per fight / (D - 1). Infinite (a steady rate) under
     * fight.record_min_fights fights or at D <= 1. His bare fights in Worlds 16-21: zombies D 2.5 over 116, drowned 3.7, wither
     * skeletons 2.0, endermen 1.2-1.8; shielded zombies and spiders ~1.0 (D2D 12-20: the bad case, not the mean, when it can kill him).
     */
    public static double spreadK(ClaudeEntity g, String type, boolean shield) {
        HITS.computeIfAbsent(g.getUUID(), k -> seedHits(g)); var fl = FIGHTS.getOrDefault(g.getUUID(), Map.of()).get(type + (shield ? "|shield" : "|bare"));
        if (fl == null || fl.size() < w("fight.record_min_fights", 15)) return Double.POSITIVE_INFINITY;
        double x = 0, s = 0; for (int[] f : fl) { x += f[0]; s += f[1]; } if (x <= 0) return Double.POSITIVE_INFINITY; double rec = x / s, chi = 0;
        for (int[] f : fl) { double lam = rec * f[1]; chi += (f[0] - lam) * (f[0] - lam) / lam; } double d = chi / (fl.size() - 1);
        return d <= 1.05 ? Double.POSITIVE_INFINITY : Math.max(0.2, x / fl.size() / (d - 1));
    }
    /** (tests) a foe type's fights, each {its hits on him, his on it}: its record (HITS) and its spread (FIGHTS) both. */
    public static void fightsForTest(ClaudeEntity g, String key, int[][] fights) { int its = 0, his = 0; for (int[] f : fights) { its += f[0]; his += f[1]; } hitsForTest(g, key, its, his); var l = new java.util.ArrayList<int[]>(); for (int[] f : fights) l.add(f.clone()); FIGHTS.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).put(key, l); }
    private static final Map<UUID, Map<String, int[]>> BLASTS = new HashMap<>(); // his creeper fights, shield in hand or not: {fights with a creeper in them, ones he took its blast in, the HP those blasts took (a death: the health he had), in hundredths}
    /** The chance a fight with a creeper in it ends in its blast on him, as his fights have gone, the shield in his hand or not (the last 200 fights in combat.jsonl and each closed since; a blast: blast damage taken, or dead to one). NaN under fight.record_min_creeper_fights of them. Its weights (creeper.blast_chance_armed 0.45) are from 11-05..11-09, before his fuse-clock moves (CreeperDefuse, 12-12): Worlds 19-21 since, a sword and the shield 4 blasts in 125 fights and no death, a sword and no shield 10 in 36 and a death; a lone one at 20 HP with a diamond sword and shield read "fight ~814 s" (D2D 12-17). */
    public static double blastChance(ClaudeEntity g, boolean shield) {
        int[] v = BLASTS.computeIfAbsent(g.getUUID(), k -> seedBlasts(g)).get(shield ? "shield" : "bare");
        return v == null || v[0] < w("fight.record_min_creeper_fights", 10) ? Double.NaN : (v[1] + 1.0) / (v[0] + 2.0); // (one more of each: none in 37 is no certainty)
    }
    /** The HP a blast that got him took, on average, the shield in his hand or not; NaN with none on record. With the shield up it takes nearly all: Worlds 19-21, every one 0.3-1.4 HP; with none 0.6-13 HP in armor, and both deaths at armor 0. */
    public static double blastHp(ClaudeEntity g, boolean shield) {
        int[] v = BLASTS.computeIfAbsent(g.getUUID(), k -> seedBlasts(g)).get(shield ? "shield" : "bare");
        return v == null || v[1] == 0 ? Double.NaN : v[2] / 100.0 / v[1];
    }
    /** (tests) his creeper record, shield in hand or not, set as given */
    public static void blastsForTest(ClaudeEntity g, boolean shield, int fights, int blasts, double hp) { BLASTS.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).put(shield ? "shield" : "bare", new int[] {fights, blasts, (int) Math.round(hp * 100)}); }
    private static Map<String, int[]> seedBlasts(ClaudeEntity g) {
        Map<String, int[]> m = new HashMap<>();
        try { var lines = recordLines(g);
            if (!lines.isEmpty()) { java.util.regex.Pattern bl = java.util.regex.Pattern.compile("\"blastHp\":([0-9.]+)"), h0 = java.util.regex.Pattern.compile("\"hp0\":([0-9.]+)");
                for (int i = Math.max(0, lines.size() - 200); i < lines.size(); i++) { String l = lines.get(i); if (!l.contains("\"type\":\"creeper\"")) continue; var mb = bl.matcher(l); var mh = h0.matcher(l); double hp = mb.find() ? Double.parseDouble(mb.group(1)) : 0;
                    if (l.contains("died to explosion") && mh.find()) hp = Math.max(hp, Double.parseDouble(mh.group(1))); addBlast(m, l.contains("\"offhand\":\"shield\"") ? "shield" : "bare", hp); } } }
        catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude combat] couldn't read his creeper record from combat.jsonl: {}", e.toString()); }
        ClaudeMod.LOGGER.info("[Claude combat] his creeper record (fights its blast got him in / fights with one): {} (CombatLog.blastChance)", m.isEmpty() ? "none" : String.join(", ", m.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> e.getKey() + " " + e.getValue()[1] + "/" + e.getValue()[0] + String.format(" (%.1f HP)", e.getValue()[2] / 100.0)).toList()));
        return m;
    }
    private static void addBlast(Map<String, int[]> m, String key, double hp) { int[] v = m.computeIfAbsent(key, k -> new int[3]); v[0]++; if (hp > 0) { v[1]++; v[2] += (int) Math.round(hp * 100); } }
    /** (tests) his hit record read again from combat.jsonl at the next ask */
    public static void forgetHitsForTest(ClaudeEntity g) { FIGHTS.remove(g.getUUID()); HITS.remove(g.getUUID()); BLASTS.remove(g.getUUID()); }
    static void close(ClaudeEntity g, Fight f, String died) {
        OPEN.remove(g.getUUID()); if (CUR == f) CUR = null;
        if (f.swings >= 3 && f.attackTicks > 0) { double one = Math.min(8, f.attackTicks / 20.0 / f.swings); var paces = PACE.computeIfAbsent(g.getUUID(), k -> seedPace(g)); long at = hitTicks(f.speed); Double was = paces.getOrDefault(at, paces.get(-1L)); paces.put(at, was == null || was.isNaN() ? one : was * 0.8 + one * 0.2); } // (this fight's pace into his running mean)
        if (f.foes.isEmpty() && f.decs.isEmpty()) return;
        if (f.swings == 0 && f.landed == 0 && f.hitsOnHim == 0 && f.blocked == 0 && f.decs.isEmpty() && died == null) return; // (opened by a shot that missed and nothing more)
        int killed = 0; for (Foe o : f.foes.values()) if (o.killed) killed++;
        String outcome = died != null ? "lost: " + died : killed == f.foes.size() ? "won" : f.taken == 0 && killed == 0 ? "avoided" : killed > 0 ? "won in part, broke off" : "broke off";
        double secs = (Math.max(f.last, died != null ? g.tickCount : f.last) - f.start) / 20.0; // (the active fight, not the quiet tail)
        List<float[]> credit = new ArrayList<>(); // per decision: HP he lost and dealt till the next one
        for (int i = 0; i < f.decs.size(); i++) { Dec d = f.decs.get(i); float t1 = i + 1 < f.decs.size() ? f.decs.get(i + 1).taken0 : f.taken, d1 = i + 1 < f.decs.size() ? f.decs.get(i + 1).dealt0 : f.dealt; credit.add(new float[] {t1 - d.taken0, d1 - d.dealt0}); }
        List<String> rev = review(f, outcome, secs, credit);
        StringBuilder foes = new StringBuilder();
        for (Foe o : f.foes.values()) foes.append(foes.length() == 0 ? "" : "; ").append(String.format("%s %.0f off at the start, closest %.1f, its HP %.0f->%.0f/%.0f%s, it landed %d (%.1f HP)%s, he landed %d (%.1f HP%s)",
                o.type, o.dist0, o.minDist, o.hp0, o.hpLast, o.max, o.killed ? " KILLED" : "", o.hitsOnHim, o.dmgOnHim, o.shots > 0 ? " of " + o.shots + " shots" : "", o.hitsTaken, o.dmgTaken, o.crits > 0 ? ", " + o.crits + " crits" : ""));
        List<String> decs = new ArrayList<>();
        for (int i = 0; i < f.decs.size(); i++) { Dec d = f.decs.get(i); decs.add(String.format("%.1fs %s~%d%s -> -%.1f/+%.1f HP", d.t / 20.0, d.key, d.s, d.n > 1 ? " x" + d.n : "", credit.get(i)[0], credit.get(i)[1])); }
        String armorSaid = f.armor + (g.getArmorValue() != f.armor ? "->" + g.getArmorValue() : ""), handNow = BuiltInRegistries.ITEM.getKey(g.getMainHandItem().getItem()).getPath(), weaponSaid = f.weapon + (handNow.equals(f.weapon) ? "" : "->" + handNow); // (the start's armor and first swing's hand, and the end's when they changed: "armor 4, diamond_axe" read as the whole fight, live 12:07:16 12-13 World 20, with armor 18 and the diamond sword on him from its 2nd second)
        ClaudeMod.LOGGER.info("[Claude combat] fight #{} over after {} s: {}; him {}->{} HP (lowest {}), armor {}, {} | {}, {}{}{}; dealt {} HP in {} of {} swings ({} half-charged), took {} HP in {} hits{}, {} blocked; time attack {} s / run {} s / other {} s; moved {} blocks; decisions {} ({} flips): {}; foes: {} (CombatLog)",
                f.n, String.format("%.1f", secs), outcome, (int) f.hp0, (int) Math.max(0, g.getHealth()), (int) f.hpMin, armorSaid, weaponSaid, f.offhand, f.dim, f.underground ? ", underground" : "", f.night ? ", night" : "",
                String.format("%.1f", f.dealt), f.landed, Math.max(f.swings, f.landed), f.weakSwings, String.format("%.1f", f.taken), f.hitsOnHim, f.burnHp > 0 ? String.format(" and %.1f HP burning", f.burnHp) : "", f.blocked, f.attackTicks / 20, f.fleeTicks / 20, f.otherTicks / 20,
                Math.round(f.moved), f.decs.size(), f.flips, String.join(", ", decs), foes);
        if (!f.foeHurtBy.isEmpty()) rev.add("its other hurts: " + String.join(", ", f.foeHurtBy.entrySet().stream().map(e -> e.getKey() + " x" + e.getValue()).toList()));
        if (!f.moves.isEmpty()) rev.add(0, "moves: " + String.join(", ", f.moves.entrySet().stream().map(e -> e.getKey() + " x" + e.getValue()).toList()));
        ClaudeMod.LOGGER.info("[Claude combat review] fight #{} ({}): {} (CombatLog.review)", f.n, outcome, rev.isEmpty() ? "nothing an expert would have done better" : String.join(" | ", rev));
        for (Foe o : f.foes.values()) Bestiary.fought(g, o.full, o.killed, o.hitsTaken, secs); Bestiary.closed(g); // (each foe into his record of its kind, kept outside the world)
        Map<String, int[]> hm = HITS.get(g.getUUID()); if (hm != null) for (Foe o : f.foes.values()) { addHits(hm, o.type + (f.offhand.equals("shield") ? "|shield" : "|bare"), o.hitsOnHim, o.hitsTaken); addFight(g.getUUID(), o.type + (f.offhand.equals("shield") ? "|shield" : "|bare"), o.hitsOnHim, o.hitsTaken); } Map<String, int[]> bm = BLASTS.get(g.getUUID()); if (bm != null && f.foes.values().stream().anyMatch(o -> o.type.equals("creeper"))) addBlast(bm, f.offhand.equals("shield") ? "shield" : "bare", died != null && died.contains("explosion") ? Math.max(f.blastHp, f.hp0) : f.blastHp); // (this fight into his hit record, as the line below writes it)
        try {
            var p = g.getServer().getWorldPath(LevelResource.ROOT).resolve("claude").resolve("combat.jsonl");
            java.nio.file.Files.createDirectories(p.getParent());
            StringBuilder j = new StringBuilder("{");
            kv(j, "n", f.n); kv(j, "t", f.start); kv(j, "secs", secs); kv(j, "outcome", outcome); kv(j, "hp0", f.hp0); kv(j, "hp1", Math.max(0, g.getHealth())); kv(j, "hpMin", f.hpMin);
            kv(j, "armor", f.armor); kv(j, "weapon", f.weapon); kv(j, "offhand", f.offhand); kv(j, "dim", f.dim); kv(j, "underground", f.underground); kv(j, "night", f.night); kv(j, "dps", f.dps); kv(j, "speed", f.speed);
            kv(j, "dealt", f.dealt); kv(j, "landed", f.landed); kv(j, "swings", Math.max(f.swings, f.landed)); kv(j, "weakSwings", f.weakSwings); kv(j, "taken", f.taken); kv(j, "hitsOnHim", f.hitsOnHim);
            kv(j, "blocked", f.blocked); kv(j, "readyIdleS", f.readyIdle / 20.0); kv(j, "runHits", f.runHits); kv(j, "runHp", f.runHp); kv(j, "blastHp", f.blastHp); kv(j, "shotThroughShield", f.shotThroughShield);
            kv(j, "attackS", f.attackTicks / 20.0); kv(j, "fleeS", f.fleeTicks / 20.0); kv(j, "otherS", f.otherTicks / 20.0); kv(j, "moved", Math.round(f.moved)); kv(j, "flips", f.flips); j.append("\"moves\":{"); { int k = 0; for (var e : f.moves.entrySet()) j.append(k++ == 0 ? "" : ",").append(q(e.getKey())).append(':').append(e.getValue()); } j.append("},");
            j.append("\"review\":["); for (int i = 0; i < rev.size(); i++) j.append(i == 0 ? "" : ",").append(q(rev.get(i))); j.append("],\"decisions\":[");
            for (int i = 0; i < f.decs.size(); i++) {
                Dec d = f.decs.get(i); StringBuilder o = new StringBuilder("{");
                kv(o, "t", d.t / 20.0); kv(o, "key", d.key); kv(o, "s", d.s); kv(o, "n", d.n); kv(o, "lost", credit.get(i)[0]); kv(o, "dealt", credit.get(i)[1]);
                o.append("\"weights\":{"); int k = 0; for (var e : d.weights.entrySet()) o.append(k++ == 0 ? "" : ",").append(q(e.getKey())).append(':').append(e.getValue()); o.append("}}");
                j.append(i == 0 ? "" : ",").append(o);
            }
            j.append("],\"foes\":[");
            int i = 0; for (Foe o : f.foes.values()) {
                StringBuilder s = new StringBuilder("{");
                kv(s, "type", o.type); kv(s, "dist0", o.dist0); kv(s, "minDist", o.minDist); kv(s, "hp0", o.hp0); kv(s, "hp1", o.hpLast); kv(s, "max", o.max); kv(s, "killed", o.killed);
                kv(s, "hitsOnHim", o.hitsOnHim); kv(s, "dmgOnHim", o.dmgOnHim); kv(s, "shots", o.shots); kv(s, "hitsTaken", o.hitsTaken); kv(s, "dmgTaken", o.dmgTaken); s.append("\"crits\":").append(o.crits).append('}');
                j.append(i++ == 0 ? "" : ",").append(s);
            }
            j.append("]}\n");
            java.nio.file.Files.writeString(p, j, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            var own = botLog(g); if (own != null) { java.nio.file.Files.createDirectories(own.getParent()); if (java.nio.file.Files.exists(own)) java.nio.file.Files.writeString(own, j, java.nio.file.StandardOpenOption.APPEND); else { java.nio.file.Files.copy(p, own); ClaudeMod.LOGGER.info("[Claude combat] his own fight record begun at {} from this world's {} fight(s) (CombatLog.close)", own, java.nio.file.Files.readAllLines(p).size()); } } // (his own record, outside the world: begun from this world's, this fight with it)
        } catch (Exception e) { ClaudeMod.LOGGER.warn("[Claude combat] couldn't write combat.jsonl: {}", e.toString()); }
    }
    private static String q(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "'") + "\""; }
    private static void kv(StringBuilder j, String k, Object v) {
        j.append(q(k)).append(':');
        if (v instanceof String s) j.append(q(s));
        else if (v instanceof Float x) j.append(String.format(Locale.ROOT, "%.2f", x));
        else if (v instanceof Double x) j.append(String.format(Locale.ROOT, "%.2f", x));
        else j.append(v);
        j.append(',');
    }

    /** His hits on mobs, with crits (falling, off the ground: the vanilla crit test). */
    private static final Map<UUID, Integer> hitAt = new HashMap<>(); // mob -> the tick he last hit it
    /** He hit this mob within {@code ticks}: its hurt frames are his own (a same-weapon swing into them takes nothing). */
    public static boolean hitWithin(LivingEntity m, int ticks) { Integer t = hitAt.get(m.getUUID()); return t != null && m.tickCount - t <= ticks; }
    public static void onDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e) {
        if (e.getEntity().level().isClientSide) return; if (e.getEntity() instanceof net.minecraft.world.entity.player.Player hurt) Bestiary.onPerson(hurt, e.getSource());
        if (!(e.getSource().getEntity() instanceof ClaudeEntity) && e.getEntity() instanceof Enemy) // what else is hurting his foes (fire, their own, another mob): the fight review names it
            for (Fight f : OPEN.values()) if (f.foes.containsKey(e.getEntity().getUUID())) f.foeHurtBy.merge(e.getSource().getMsgId(), 1, Integer::sum);
        if (!(e.getSource().getEntity() instanceof ClaudeEntity g) || e.getEntity() == g) return;
        if (!(e.getEntity() instanceof Enemy) && !(g.currentTask instanceof com.claudemod.entity.life.Task.Attack at && at.target().equals(e.getEntity().getUUID()))) // a hit on what he wasn't fighting (live 14:55:55 11-08: a wolf beside the pig he hunted, "last hurt by him 1 ticks ago", then 20 -> 1): what, and the swing's state, to prove a sweep
            com.claudemod.ClaudeMod.LOGGER.info("[Claude fight] his hit landed on a {} {} off he wasn't fighting ({} HP, by {}): doing {}, charge {}, sprinting {}, on ground {}, falling {}, holding {} (CombatLog.onDamage)", e.getEntity().getType().getDescription().getString(), String.format("%.1f", e.getEntity().distanceTo(g)), String.format("%.1f", e.getNewDamage()), e.getSource().getMsgId(), g.currentTask == null ? "-" : g.currentTask.getClass().getSimpleName(), String.format("%.2f", g.getAttackStrengthScale(0f)), g.isSprinting(), g.onGround(), String.format("%.2f", g.fallDistance), net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(g.getMainHandItem().getItem()).getPath());
        hitAt.put(e.getEntity().getUUID(), e.getEntity().tickCount); if (hitAt.size() > 512) hitAt.clear();
        hitBy(g, e.getEntity(), e.getNewDamage(), critTick.getOrDefault(g.getUUID(), -1) == g.tickCount);
    }
    private static final Map<UUID, Integer> critTick = new HashMap<>();
    /** Vanilla's own crit verdict on his swing (fired inside Player.attack, before the damage). */
    public static void onCrit(net.neoforged.neoforge.event.entity.player.CriticalHitEvent e) {
        if (e.getEntity() instanceof ClaudeEntity g && !g.level().isClientSide && e.isCriticalHit()) critTick.put(g.getUUID(), g.tickCount);
    }
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide || !(e.getSource().getEntity() instanceof ClaudeEntity g)) return;
        killed(g, e.getEntity()); com.claudemod.mind.Job.killed(g, e.getEntity());
    }
    /** A shot at him: an arrow/fireball/trident from a mob whose target is him. */
    public static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile p) || e.loadedFromDisk()) return;
        Bestiary.shot(p); // (a shot at anyone, seen: its kind shoots)
        if (p.getOwner() instanceof Mob m && m.getTarget() instanceof ClaudeEntity g) shotAt(g, m);
    }
}
