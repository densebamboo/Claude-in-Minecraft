package com.claudemod.entity.life;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * What each kind of mob has done to him, kept per bot outside the world (config/claude/learned/<bot>/records/bestiary.json, as his
 * fight record is: CombatLog.botLog), so the next world or pack starts knowing it: every hit he takes (what dealt it, its damage
 * before difficulty and armor, how far off, by a shot or not), every shot he sees one of them loose (at him or anyone), and every
 * fight's end for each foe in it (killed or not, his hits on it, its hits on him, how long, a death to it). The fight code reads
 * it for what a card can't say: that a kind shoots when no goal of it is named so, and how hard its shots land (MobCard.shoots,
 * WorkGoal.mobHit). The user 12-20: "he needs some type of way to gain an understanding of mods ... divinerpg can fuck you up".
 * Under the game-test server it is kept in memory only (each run starts clean), as his fight record is.
 */
public final class Bestiary {
    private Bestiary() {}

    /** One kind's record. Damage is raw (the mob's own number, before the difficulty and his armor), as its attack_damage is. */
    static final class Kind {
        int hits, shotHits, shotsSeen, fights, kills, deaths, his; double dmg, shotDmg, farHit, killS; String proj, effects; // (effects: what its hits leave on him, comma-joined: sets you alight, freezes, a status effect by name)
        int shotsAt, gaps; double gapS; // (shots he saw it loose at him; the times between one shooter's shots at him under 10 s, their count and sum)
        int left, started; transient java.util.Map<java.util.UUID, Integer> by; // (ones he saw stand by a person and leave them alone; ones that hit a person nobody had hit them for; each one's seconds by a person so far, -1 counted as leaving them, -2 as starting)
        transient java.util.Map<java.util.UUID, Integer> lastAt; // (each shooter's last shot at him, by the tick)
        transient java.util.UUID lastShot; // (the last shot of its kind that hurt him: a second hurt from the same one is that shot's blast or burn, the same shot)
    }
    private static final Map<String, Map<String, Kind>> BOTS = new HashMap<>(); // bot -> type id -> record
    private static final Map<String, Long> savedAt = new HashMap<>();
    private static final Gson GSON = new Gson();

    static String id(EntityType<?> t) { return BuiltInRegistries.ENTITY_TYPE.getKey(t).toString(); }
    private static String bot(ClaudeEntity g) { return g.getGameProfile().getName(); }
    private static boolean kept(ClaudeEntity g) { return CombatLog.botLog(g) != null; }

    private static Map<String, Kind> of(ClaudeEntity g) {
        return BOTS.computeIfAbsent(bot(g), b -> {
            Map<String, Kind> m = new LinkedHashMap<>();
            if (kept(g)) { JsonObject o = LearnedStore.load(b, LearnedStore.Kind.RECORD, "bestiary");
                if (o != null && o.has("types")) for (var e : o.getAsJsonObject("types").entrySet()) try { m.put(e.getKey(), GSON.fromJson(e.getValue(), Kind.class)); } catch (RuntimeException ex) { ClaudeMod.LOGGER.warn("[Claude bestiary] {}'s record of {} unreadable, left out: {} (Bestiary.of)", b, e.getKey(), ex.toString()); } }
            ClaudeMod.LOGGER.info("[Claude bestiary] {} starts knowing {} kind(s) of mob{} (Bestiary.of)", b, m.size(), m.isEmpty() ? "" : ": " + String.join(", ", m.keySet()));
            return m;
        });
    }
    private static Kind kind(ClaudeEntity g, String type) { return of(g).computeIfAbsent(type, k -> new Kind()); }
    private static void save(ClaudeEntity g, boolean now) {
        if (!kept(g)) return; String b = bot(g); long t = System.currentTimeMillis();
        if (!now && t - savedAt.getOrDefault(b, 0L) < 30_000) return; savedAt.put(b, t);
        JsonObject body = new JsonObject(); body.add("types", GSON.toJsonTree(of(g)));
        LearnedStore.save(b, LearnedStore.Kind.RECORD, "bestiary", body);
    }

    /** A hit on him (CombatLog.hitHim, every hit, before its Enemy filter): what dealt it, how hard, from how far, by a shot or not. */
    static void hit(ClaudeEntity g, DamageSource src, float amount, float lost, boolean blocked) {
        if (!(src.getEntity() instanceof Mob m) || amount <= 0 || lost <= 0 && !blocked) return; // (a hurt the game didn't take (its hurt cooldown, no more than the last hit) did nothing to him: a Frost's blast 1.43 on its own 6, rr-audit 17:34:28 12-20, kept as a shot; stage 2817) shortcut: absorption hearts read as not taken, fine till golden apples matter here
        String type = id(m.getType()); Kind k = kind(g, type); boolean shot = src.getDirectEntity() instanceof Projectile, again = shot && src.getDirectEntity().getUUID().equals(k.lastShot); if (shot) k.lastShot = src.getDirectEntity().getUUID(); // (one shot, its hit and its blast: each counted as a shot, a Frost's 6 and its blast's ~1.6 read as two shots of ~3.8, priced 2.9 on Easy against a real 4.0, rr-audit 17:34 12-20)
        if (!again) k.hits++; k.dmg += amount; if (src.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) effect(g, k, type, "sets you alight"); if (src.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING) || g.getTicksFrozen() > 0) effect(g, k, type, "freezes");
        if (shot) { boolean first = k.shotHits == 0 && k.shotsSeen == 0; if (!again) k.shotHits++; k.shotDmg += amount; k.farHit = Math.max(k.farHit, m.distanceTo(g)); if (!again) k.proj = id(src.getDirectEntity().getType());
            if (first) { ClaudeMod.LOGGER.info("[Claude bestiary] a {} shot him from {} off ({}, {} damage): its kind shoots, in every fight with one from now on (Bestiary.hit)", type, String.format("%.1f", m.distanceTo(g)), k.proj, String.format("%.1f", amount)); save(g, true); } }
    }
    private static void effect(ClaudeEntity g, Kind k, String type, String what) { if (k.effects != null && java.util.Arrays.asList(k.effects.split(", ")).contains(what)) return; k.effects = k.effects == null ? what : k.effects + ", " + what; ClaudeMod.LOGGER.info("[Claude bestiary] a {} {}: on its card from now on (Bestiary.effect)", type, what); save(g, true); }
    /** A status effect put on him (MobEffectEvent.Added): one a mob gave him, by its hit or its shot, goes on its kind's record (a mod mob's freeze or poison as well as a cave spider's). */
    public static void onEffect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added e) {
        if (!(e.getEntity() instanceof ClaudeEntity g) || g.level().isClientSide) return; var src = e.getEffectSource();
        Mob m = src instanceof Mob mm ? mm : src instanceof Projectile p && p.getOwner() instanceof Mob mo ? mo : null; if (m == null) return;
        String type = id(m.getType()); effect(g, kind(g, type), type, e.getEffectInstance().getEffect().unwrapKey().map(k0 -> k0.location().getPath()).orElse("an effect"));
    }
    /** A shot loosed by a mob (CombatLog.onJoin, any target): each of him who sees the shooter learns its kind shoots. */
    static void shot(Projectile p) {
        if (!(p.getOwner() instanceof Mob m) || !(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        for (var pl : sl.players()) if (pl instanceof ClaudeEntity g && g.isAlive() && g.distanceTo(m) < 64 && Perception.seesNow(g, m)) {
            String type = id(m.getType()); Kind k = kind(g, type); boolean first = k.shotHits == 0 && k.shotsSeen == 0; k.shotsSeen++; k.proj = id(p.getType());
            if (m.getTarget() == g) { k.shotsAt++; if (k.lastAt == null) k.lastAt = new java.util.HashMap<>(); Integer was = k.lastAt.put(m.getUUID(), g.tickCount); if (was != null && g.tickCount - was > 0 && g.tickCount - was < 200) { k.gaps++; k.gapS += (g.tickCount - was) / 20.0; } } // (its rate at him as he saw it: a Frost's two fireballs in 2 s priced at a skeleton's 0.33 a second, rr-audit 17:55 12-20; stage 2819)
            if (first) { ClaudeMod.LOGGER.info("[Claude bestiary] saw a {} {} off fire a {} at {}: its kind shoots, in every fight with one from now on (Bestiary.shot)", type, (int) g.distanceTo(m), k.proj, m.getTarget() == g ? "him" : m.getTarget() == null ? "nothing" : m.getTarget().getType().getDescription().getString()); save(g, true); }
        }
    }
    /** Once a second (Perception.tick): a mob in his sight whose data can't say if it goes for players (MobCard.unsure), by a person it can see, not going at them: 8 s of that and its kind leaves people alone, as far as he has seen (the user 12-21: "one that walks past people isn't after them"; stage 2886). */
    static void watch(ClaudeEntity g, Mob m) {
        if (!com.claudemod.director.MobCard.unsure(m)) return; Kind k = kind(g, id(m.getType())); if (k.by == null) k.by = new HashMap<>(); int s = k.by.getOrDefault(m.getUUID(), 0); if (s < 0) return;
        boolean by = !m.isAggressive() && m.level().players().stream().anyMatch(p -> p.canBeSeenAsEnemy() && m.distanceTo(p) < 8 && m.hasLineOfSight(p) && (p == g || Perception.aware(g, p)));
        if (!by) { k.by.remove(m.getUUID()); return; } if (s < 7) { k.by.put(m.getUUID(), s + 1); return; }
        k.by.put(m.getUUID(), -1); k.left++; ClaudeMod.LOGGER.info("[Claude bestiary] a {} was by people 8 s and left them alone: {} so far, {} started on one (Bestiary.watch)", id(m.getType()), k.left, k.started); save(g, true);
    }
    /** A mob hurt a person (CombatLog.onDamage): one nobody had hit started it, and each of him who sees it knows. */
    static void onPerson(net.minecraft.world.entity.player.Player p, DamageSource src) {
        if (!(src.getEntity() instanceof Mob m) || m.getLastHurtByMob() != null || !com.claudemod.director.MobCard.unsure(m)) return;
        for (var pl : p.level().players()) if (pl instanceof ClaudeEntity g && (g == p || Perception.aware(g, m))) started(g, m, p);
    }
    /** He saw one go for a person nobody had hit it for, its blow landed or not (stage 2886: he cut it down on its way in, and his record said its kind leaves people alone). Each one once. */
    public static void started(ClaudeEntity g, Mob m, net.minecraft.world.entity.player.Player p) {
        if (m.getLastHurtByMob() != null || !com.claudemod.director.MobCard.unsure(m)) return; Kind k = kind(g, id(m.getType())); if (k.by == null) k.by = new HashMap<>(); Integer was = k.by.put(m.getUUID(), -2); if (was != null && was == -2) return;
        if (k.started++ == 0) ClaudeMod.LOGGER.info("[Claude bestiary] a {} started on {}: its kind goes for people, from now on (Bestiary.started)", id(m.getType()), p == g ? "him" : p.getGameProfile().getName()); save(g, true);
    }
    /** Any of him has seen this kind leave people alone, and none start on one. */
    public static boolean leaves(EntityType<?> t) { String type = id(t); boolean left = false; for (var m : BOTS.values()) { Kind k = m.get(type); if (k == null) continue; if (k.started > 0) return false; left |= k.left > 0; } return left; }
    /** A foe's part in a fight that just closed (CombatLog.close): killed or not, his hits on it, the fight's seconds. */
    static void fought(ClaudeEntity g, String type, boolean killed, int his, double secs) {
        Kind k = kind(g, type); k.fights++; k.his += his; if (killed) { k.kills++; k.killS += secs; }
    }
    /** He died to one (CombatLog.died). */
    static void diedTo(ClaudeEntity g, LivingEntity m) { kind(g, id(m.getType())).deaths++; }
    /** After a fight's foes are in (CombatLog.close). */
    static void closed(ClaudeEntity g) { save(g, false); }

    /** Any of him has seen one of this kind loose a shot, or been hit by one's shot. */
    public static boolean seenShoot(EntityType<?> t) { String type = id(t); for (var m : BOTS.values()) { Kind k = m.get(type); if (k != null && (k.shotHits > 0 || k.shotsSeen > 0)) return true; } return false; }
    /** Its shots a second at him as he has seen them (two or more gaps between one shooter's shots), else dflt (its card's goal interval, or a skeleton's). */
    public static double shotsPerS(ClaudeEntity g, EntityType<?> t, double dflt) { Kind k = of(g).get(id(t)); return k == null || k.gaps < 2 || k.gapS <= 0 ? dflt : k.gaps / k.gapS; }
    /** The share of its shots at him that hit him (four or more seen), else dflt. */
    public static double landed(ClaudeEntity g, EntityType<?> t, double dflt) { Kind k = of(g).get(id(t)); return k == null || k.shotsAt < 4 ? dflt : Math.min(1, (double) k.shotHits / k.shotsAt); }
    /** The mean raw damage of this kind's blows that hit him, its shots left out; 0 with none on record. */
    public static double blowHp(ClaudeEntity g, EntityType<?> t) { Kind k = of(g).get(id(t)); return k == null || k.hits <= k.shotHits ? 0 : (k.dmg - k.shotDmg) / (k.hits - k.shotHits); }
    /** The mean raw damage of this kind's shots that hit him; dflt with none on record. */
    public static double shotHp(ClaudeEntity g, EntityType<?> t, double dflt) { Kind k = of(g).get(id(t)); return k == null || k.shotHits == 0 ? dflt : k.shotDmg / k.shotHits; }
    /** What he has seen of this kind, for its card ("" when nothing). */
    public static String line(ClaudeEntity g, EntityType<?> t) {
        Kind k = of(g).get(id(t)); if (k == null || k.hits + k.shotsSeen + k.fights + k.deaths + k.left + k.started == 0) return "";
        StringBuilder sb = new StringBuilder("your record of it:");
        if (k.started > 0) sb.append(" started on people unprovoked ").append(k.started).append(k.started == 1 ? " time," : " times,"); else if (k.left > 0) sb.append(" ").append(k.left).append(" seen by people, left people alone,");
        if (k.fights > 0) sb.append(" ").append(k.fights).append(" fought, ").append(k.kills).append(" killed").append(k.kills > 0 ? String.format(Locale.ROOT, " (~%.0f s a fight won)", k.killS / k.kills) : "").append(",");
        if (k.deaths > 0) sb.append(" killed you ").append(k.deaths).append(k.deaths == 1 ? " time," : " times,");
        if (k.hits > 0) sb.append(String.format(Locale.ROOT, " %d hit(s) on you, %.1f each before armor,", k.hits, k.dmg / k.hits));
        if (k.effects != null) sb.append(" its hits: ").append(k.effects).append(",");
        if (k.shotHits + k.shotsSeen > 0) sb.append(" it shoots (").append(k.proj).append(k.shotHits > 0 ? String.format(Locale.ROOT, ", %.1f a shot, hit you from up to %.0f off", k.shotDmg / k.shotHits, k.farHit) : "").append("),");
        return sb.substring(0, sb.length() - 1);
    }
    /** Loaded at his join, so what his kind-records say holds from his first tick (seenShoot asks no bot). */
    public static void load(ClaudeEntity g) { of(g); }
    /** (tests) forget every bot's record in memory. */
    public static void forgetForTest() { BOTS.clear(); savedAt.clear(); }
}
