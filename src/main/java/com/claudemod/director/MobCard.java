package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.claudemod.ClaudeMod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * A mob as a wiki page, read off the game itself: a throwaway instance of its type (made, never added to the world) gives its
 * attributes, size, how it moves and the goals it runs, and the biomes' own spawn lists (after every mod's biome modifiers) say
 * where it spawns. Nothing here names a mob: a mod's mob reads the same way as vanilla's (the user 12-20, after DivineRPG's Glacon
 * and Frost killed him 15 times on rr-audit: "he needs some type of way to gain an understanding of mods"). One card a type, made
 * the first time he meets it or is asked about it and kept for the server's life (a type's goals and attributes don't change in a
 * run; making every mod's mob at start would run constructors that some mods only expect in a world).
 */
public record MobCard(String id, boolean vanilla, MobCategory cat, double health, double attack, double knock, double armor, double pace, double follow, double kbRes,
                      boolean fireImmune, float width, float height, boolean flies, boolean climbs, boolean swims, boolean teleports, boolean ranged, String rangedBy, double shotEvery,
                      List<String> goals, List<String> biomes, List<String> dims, Start start, boolean hitsBack, String startWhy) {

    private static final Map<EntityType<?>, MobCard> CARDS = new HashMap<>(); private static Object cardsFor;
    /** Whether its kind goes for players it sees, or only for who hit it; UNSURE when its data can't settle it (his record of what he saw one do by people then: Bestiary.leaves). */
    public enum Start { ON_SIGHT, STRUCK, UNSURE }
    /**
     * Read off its own target goals, never its class: DivineRPG's cyclops is a Monster, category monster, and starts nothing (rr-audit
     * 21:43:11, 21:51:10 12-21, "protecting them from a cyclops" that had walked past the user; stage 2885). A goal that takes players,
     * with no condition or one a player just standing by meets: on sight. Only "whoever hurt it" (or the game's own word for that,
     * NeutralMob): it starts nothing. A condition of its own that isn't met, target code of its own, a brain: can't be told.
     */
    private static Start starts(ServerLevel level, Mob m, boolean[] back, String[] why) {
        boolean neutral = m instanceof net.minecraft.world.entity.NeutralMob, own = false; back[0] = neutral;
        var players = level.getServer().getPlayerList().getPlayers(); var p = players.stream().filter(x -> x.canBeSeenAsEnemy()).findFirst().orElse(players.isEmpty() ? null : players.get(0));
        if (p != null) m.setPos(p.getX() + 5, p.getY(), p.getZ()); // (a condition of place, a slime's "about level with me" or a guardian's "over 3 off", is met there)
        for (var w : m.targetSelector.getAvailableGoals()) { var goal = w.getGoal();
            if (goal instanceof net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal) { back[0] = true; continue; }
            if (!(goal instanceof net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<?>)) { if (!goal.getClass().getName().startsWith("net.minecraft.")) { own = true; why[0] = "it picks its targets by code of its own"; } continue; }
            try { var type = net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal.class.getDeclaredField("targetType"); type.setAccessible(true); if (!((Class<?>) type.get(goal)).isAssignableFrom(net.minecraft.server.level.ServerPlayer.class)) continue;
                var cond = net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal.class.getDeclaredField("targetConditions"); cond.setAccessible(true); var sel = net.minecraft.world.entity.ai.targeting.TargetingConditions.class.getDeclaredField("selector"); sel.setAccessible(true);
                @SuppressWarnings("unchecked") var is = (java.util.function.Predicate<net.minecraft.world.entity.LivingEntity>) sel.get(cond.get(goal));
                if (is == null ? !(neutral && goal.getClass() != net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal.class) : p != null && is.test(p)) return Start.ON_SIGHT; // (a neutral one's own kind of goal is its anger: an enderman's stare)
                if (!neutral) { own = true; why[0] = "it goes for them on a condition of its own"; }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { own = true; why[0] = "its targets couldn't be read"; ClaudeMod.LOGGER.info("[Claude card] {}'s target goal {} couldn't be read: {} (MobCard.starts)", BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()), goal.getClass().getName(), e.toString()); } }
        if (neutral) return Start.STRUCK; if (own) return Start.UNSURE;
        if (m.getBrain().checkMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET, net.minecraft.world.entity.ai.memory.MemoryStatus.REGISTERED)) { why[0] = "a brain of its own picks its targets"; return Start.UNSURE; }
        if (m instanceof net.minecraft.world.entity.monster.Enemy && !back[0]) { why[0] = "nothing it runs says whom it goes for"; return Start.UNSURE; }
        return Start.STRUCK;
    }

    /**
     * It isn't after them and won't start on them as things stand: the one answer his guard, his count of what's about, his ears and his
     * card share. After them (its target, or angry at them): no. Vanilla's by its own rules (neutral ones, a spider in the light, a
     * piglin with gold in sight); a mod's by its card, or for a kind whose data can't settle it by what he saw one do by people.
     */
    public static boolean calm(Mob m, net.minecraft.world.entity.LivingEntity who) {
        boolean neutral = m instanceof net.minecraft.world.entity.NeutralMob;
        if (m.getTarget() == who || neutral && ((net.minecraft.world.entity.NeutralMob) m).isAngryAt(who)) return false;
        if (m instanceof net.minecraft.world.entity.monster.Spider && m.getLightLevelDependentMagicValue() >= 0.5f || m instanceof net.minecraft.world.entity.monster.piglin.Piglin && net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingGold(who)) return true;
        MobCard c = modded(m) ? of(m) : null; if (c == null) return neutral;
        return c.start == Start.STRUCK || c.start == Start.UNSURE && com.claudemod.entity.life.Bestiary.leaves(m.getType());
    }
    /** One to reckon with: a hostile by class, or a mod's that goes for players on sight whatever its class, and not calm toward him (or after some player, whoever). */
    public static boolean threat(Entity e, net.minecraft.world.entity.LivingEntity who) {
        if (!(e instanceof Mob m)) return false;
        if (!(m instanceof net.minecraft.world.entity.monster.Enemy)) { MobCard c = modded(m) ? of(m) : null; if (c == null || c.start != Start.ON_SIGHT) return false; }
        return m.getTarget() instanceof net.minecraft.world.entity.player.Player || !calm(m, who);
    }
    /** A mod's kind whose data can't say if it goes for players: what one is seen doing decides (his guard waits till it's at them; Bestiary.watch). */
    public static boolean unsure(Entity e) { MobCard c = modded(e) ? of(e) : null; return c != null && c.start == Start.UNSURE; }

    /** A goal class name that shoots, throws or breathes something at its target (a mod's own goal for it as well as vanilla's). */
    private static final java.util.regex.Pattern RANGED = java.util.regex.Pattern.compile("(?i)(ranged|shoot|fireball|projectile|spit|throw|arrow|missile|breath|bolt|laser|cast|snowball|potion|beam)");
    private static final java.util.regex.Pattern TELEPORT = java.util.regex.Pattern.compile("(?i)(teleport|blink|warp)");

    /** Another mod's mob (vanilla's keep their own exact rules in the fight code: a pillager shoots only with its crossbow in hand). */
    public static boolean modded(Entity e) { return e != null && !BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("minecraft"); }
    /** It can hurt him from range: its card says it shoots, or he has seen one of its kind fire (Bestiary). Asked of modded mobs. */
    public static boolean shoots(Entity e) { MobCard c = of(e); return c != null && c.ranged || com.claudemod.entity.life.Bestiary.seenShoot(e.getType()); }
    /** The card of what this entity is; null: not a mob (an item, an arrow, a boat). */
    public static MobCard of(Entity e) { return e == null || !(e.level() instanceof ServerLevel sl) ? null : of(sl, e.getType()); }
    /** The card of a type; null when no mob of it can be made off the world. */
    public static MobCard of(ServerLevel level, EntityType<?> t) {
        if (cardsFor != level.getServer()) { CARDS.clear(); cardsFor = level.getServer(); } // (a new server is a new pack: its own mods, its own biome lists)
        if (CARDS.containsKey(t)) return CARDS.get(t);
        MobCard c = null; Entity e = null;
        try { e = t.create(level); if (e instanceof Mob m) c = read(level, t, m); }
        catch (RuntimeException ex) { ClaudeMod.LOGGER.info("[Claude card] no card for {}: a throwaway one couldn't be made ({}) (MobCard.of)", BuiltInRegistries.ENTITY_TYPE.getKey(t), ex.toString()); }
        finally { if (e != null) e.discard(); }
        CARDS.put(t, c);
        if (c != null) ClaudeMod.LOGGER.info("[Claude card] read {}: {} (MobCard.of)", c.id, c.line(level));
        return c;
    }

    private static MobCard read(ServerLevel level, EntityType<?> t, Mob m) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(t);
        List<String> goals = new ArrayList<>(); String by = null; double every = Double.NaN;
        for (var sel : List.of(m.goalSelector, m.targetSelector)) for (var w : sel.getAvailableGoals()) {
            var goal = w.getGoal(); String n = goal.getClass().getName(); n = n.substring(n.lastIndexOf('.') + 1);
            if (!goals.contains(n)) goals.add(n);
            if (sel == m.goalSelector && by == null && (goal instanceof net.minecraft.world.entity.ai.goal.RangedAttackGoal || goal instanceof net.minecraft.world.entity.ai.goal.RangedBowAttackGoal<?>
                    || goal instanceof net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal<?> || RANGED.matcher(n).find())) by = "its " + n;
            if (sel == m.goalSelector && Double.isNaN(every)) every = shotEvery(goal);
        }
        if (by == null && m instanceof net.minecraft.world.entity.monster.RangedAttackMob) by = "a ranged attacker by kind";
        var nav = m.getNavigation();
        boolean flies = m instanceof net.minecraft.world.entity.FlyingMob || nav instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation || m.getMoveControl() instanceof net.minecraft.world.entity.ai.control.FlyingMoveControl || m.isNoGravity();
        boolean climbs = nav instanceof net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
        boolean swims = nav instanceof net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation || nav instanceof net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
        boolean tele = m instanceof net.minecraft.world.entity.monster.EnderMan || goals.stream().anyMatch(g -> TELEPORT.matcher(g).find());
        List<String> biomes = new ArrayList<>(), dims = new ArrayList<>();
        var reg = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (var en : reg.entrySet()) if (en.getValue().getMobSettings().getMobs(t.getCategory()).unwrap().stream().anyMatch(sd -> sd.type == t)) {
            biomes.add(Knowledge.id(en.getKey().location()));
            for (ServerLevel l : level.getServer().getAllLevels()) { String d = l.dimension().location().getPath(); if (!dims.contains(d) && l.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream().anyMatch(h -> h.is(en.getKey()))) dims.add(d); }
        }
        boolean[] back = {false}; String[] why = {null}; var was = m.position(); Start start = starts(level, m, back, why); m.setPos(was);
        return new MobCard(Knowledge.id(key), key.getNamespace().equals("minecraft"), t.getCategory(), attr(m, Attributes.MAX_HEALTH), attr(m, Attributes.ATTACK_DAMAGE), attr(m, Attributes.ATTACK_KNOCKBACK), attr(m, Attributes.ARMOR),
                com.claudemod.entity.goals.WorkGoal.mobPace(m, 1.2), attr(m, Attributes.FOLLOW_RANGE), attr(m, Attributes.KNOCKBACK_RESISTANCE), t.fireImmune(), t.getWidth(), t.getHeight(),
                flies, climbs, swims, tele, by != null, by, every, goals, biomes, dims, start, back[0], why[0]);
    }
    /** Seconds between its shots as its ranged goal is set (vanilla's goals and a mod's built on them): RangedAttackGoal fires each attackIntervalMin..Max ticks it sees its target, RangedBowAttackGoal draws 20 ticks then waits attackIntervalMin; NaN for a goal of a mod's own (his record of its shots at him then: Bestiary.shotsPerS). A Frost priced at a skeleton's 0.33 a second put two fireballs in him in 2 s, rr-audit 17:55 12-20. */
    static double shotEvery(net.minecraft.world.entity.ai.goal.Goal goal) {
        try { if (goal instanceof net.minecraft.world.entity.ai.goal.RangedAttackGoal) { var a = net.minecraft.world.entity.ai.goal.RangedAttackGoal.class.getDeclaredField("attackIntervalMin"); var b = net.minecraft.world.entity.ai.goal.RangedAttackGoal.class.getDeclaredField("attackIntervalMax"); a.setAccessible(true); b.setAccessible(true); return (a.getInt(goal) + b.getInt(goal)) / 2.0 / 20.0; }
            if (goal instanceof net.minecraft.world.entity.ai.goal.RangedBowAttackGoal<?>) { var a = net.minecraft.world.entity.ai.goal.RangedBowAttackGoal.class.getDeclaredField("attackIntervalMin"); a.setAccessible(true); return (a.getInt(goal) + 20) / 20.0; } }
        catch (ReflectiveOperationException | RuntimeException e) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude card] couldn't read the shot interval of {}: {} (MobCard.shotEvery)", goal.getClass().getName(), e.toString()); }
        return Double.NaN;
    }
    private static double attr(Mob m, net.minecraft.core.Holder<Attribute> a) { return m.getAttributes().hasAttribute(a) ? m.getAttributeValue(a) : 0; }

    /** A mob his tower is safe from: walks and bites only (no shot, no flight, no wall climb, no teleport), and no taller than the tower's 2 under his feet. */
    public boolean biterOnly() { return !ranged && !flies && !climbs && !teleports && !swims && height + 0.05 <= 2; }

    /** One hit of its own (its attack_damage) as it lands on a player at this world's difficulty, before armor. */
    public double hitHere(ServerLevel level) { return com.claudemod.entity.life.Decide.atDifficulty(level, attack); }

    /** The wiki line: what it is, how hard it hits here, how fast it runs, what it does, where it spawns. */
    public String line(ServerLevel level) {
        StringBuilder sb = new StringBuilder(id).append(" (").append(Knowledge.mod(net.minecraft.resources.ResourceLocation.parse(id.contains(":") ? id : "minecraft:" + id))).append("): ");
        String near = " within " + Math.round(follow);
        sb.append(vanilla ? start == Start.STRUCK && hitsBack && cat == MobCategory.MONSTER ? "neutral" : cat == MobCategory.MONSTER ? "hostile" : cat.getName() // (vanilla's he knows)
                : start == Start.ON_SIGHT ? "hostile: goes for players on sight" + near : start == Start.STRUCK ? hitsBack ? "neutral: leaves players alone till one hits it, then it's after them" + near : cat.getName() + ": leaves players alone"
                : "whether it goes for players can't be told from its data (" + startWhy + "; notices them" + near + "): what one does by people says").append(", ").append(Math.round(health)).append(" health");
        if (attack > 0) { double here = hitHere(level); sb.append(", hits for ").append(fmt(attack)); if (Math.abs(here - attack) > 0.01) sb.append(" (").append(fmt(here)).append(" on ").append(level.getDifficulty().getKey()).append(")"); }
        if (armor > 0) sb.append(", armor ").append(fmt(armor));
        sb.append(String.format(Locale.ROOT, ", runs %.1f b/s (a sprint is %.1f)", pace, com.claudemod.entity.life.Decide.sprint()));
        if (vanilla) sb.append(", notices you within ").append(Math.round(follow));
        sb.append("; attacks: ").append(ranged ? "shoots from range (" + rangedBy + (shotEvery > 0 ? String.format(Locale.ROOT, ", a shot every ~%.1f s while it sees you", shotEvery) : "") + ")" + (attack > 0 ? ", and melee" : "") : attack > 0 ? "melee only" : "none of its own"); if (knock > 0) sb.append(String.format(Locale.ROOT, ", its hits knock you back (%.1f)", knock));
        if (flies) sb.append(", flies"); if (climbs) sb.append(", climbs walls"); if (teleports) sb.append(", teleports"); if (swims) sb.append(", a swimmer"); if (fireImmune) sb.append(", fire can't hurt it");
        if (kbRes > 0) sb.append(String.format(Locale.ROOT, ", shrugs off %d%% of knockback", Math.round(kbRes * 100)));
        sb.append(String.format(Locale.ROOT, ", %.1f wide %.1f tall", width, height));
        if (!biomes.isEmpty()) sb.append("; spawns in ").append(String.join(", ", biomes.subList(0, Math.min(6, biomes.size())))).append(biomes.size() > 6 ? " and " + (biomes.size() - 6) + " more" : "").append(dims.isEmpty() ? "" : " (" + String.join(", ", dims) + ")");
        else sb.append("; no natural spawn in this world's biomes (a spawner, a structure or a summon)");
        return sb.toString();
    }
    private static String fmt(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.1f", v); }
}
