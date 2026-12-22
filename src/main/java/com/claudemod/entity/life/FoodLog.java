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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * His record of what each food did to him after he ate it, per bot and outside the world (LearnedStore RECORD "foods"), as the
 * bestiary is for mobs: a food's label (its FOOD component's effects) says some of it, the rest only shows by eating it. A harm is
 * the food's when it began after he ate it, within food.after_s: freeze or fire damage he wasn't taking when he ate, an effect put
 * on him then, or damage from an effect it brought. A food with harm on record is last-resort food (ClaudeLife.foodToEat), and never
 * eaten while its harm is on him. rr-audit 19:11:56-19:13:18 12-20: a DivineRPG frostaya pod at 11 HP, freezing 9 s later and every
 * 2 s after; four more pods eaten while freezing ("hungry: eating now"), each ~2 HP the freeze took back, frozen to death.
 */
public final class FoodLog {
    private FoodLog() {}

    static final class Kind {
        int eaten, harmed; double harmHp; boolean freezes, burns; String effects; // (effects: the ones it put on him, comma-joined)
    }
    private static final class Watch { String id; int tick; boolean frozen0, fire0, foreign; java.util.Set<String> effects0 = new java.util.HashSet<>(), gained = new java.util.HashSet<>(); }
    private static final Map<String, Map<String, Kind>> BOTS = new HashMap<>(); // bot -> item id -> record
    private static final Map<java.util.UUID, Watch> WATCH = new HashMap<>(); // the food he ate last, watched for food.after_s
    private static final Map<java.util.UUID, Watch> PRE = new HashMap<>(); // how he was when he started eating: the game runs the food's own doing (finishUsingItem) before its Finish event, so the state at ate() already has it

    private static final Map<String, Long> savedAt = new HashMap<>();
    private static final Gson GSON = new Gson();

    static String id(Item i) { return BuiltInRegistries.ITEM.getKey(i).toString(); }
    private static String bot(ClaudeEntity g) { return g.getGameProfile().getName(); }
    private static boolean kept(ClaudeEntity g) { return CombatLog.botLog(g) != null; }
    private static Map<String, Kind> of(ClaudeEntity g) {
        return BOTS.computeIfAbsent(bot(g), b -> {
            Map<String, Kind> m = new LinkedHashMap<>();
            if (kept(g)) { JsonObject o = LearnedStore.load(b, LearnedStore.Kind.RECORD, "foods");
                if (o != null && o.has("items")) for (var e : o.getAsJsonObject("items").entrySet()) try { m.put(e.getKey(), GSON.fromJson(e.getValue(), Kind.class)); } catch (RuntimeException ex) { ClaudeMod.LOGGER.warn("[Claude food] {}'s record of {} unreadable, left out: {} (FoodLog.of)", b, e.getKey(), ex.toString()); } }
            return m;
        });
    }
    private static void save(ClaudeEntity g, boolean now) {
        if (!kept(g)) return; String b = bot(g); long t = System.currentTimeMillis();
        if (!now && t - savedAt.getOrDefault(b, 0L) < 30_000) return; savedAt.put(b, t);
        JsonObject body = new JsonObject(); body.add("items", GSON.toJsonTree(of(g))); LearnedStore.save(b, LearnedStore.Kind.RECORD, "foods", body);
    }
    private static java.util.Set<String> effectsOn(ClaudeEntity g) { java.util.Set<String> s = new java.util.HashSet<>(); for (var e : g.getActiveEffects()) s.add(e.getEffect().getRegisteredName()); return s; }

    /** He starts eating one (LivingEntityUseItemEvent.Start): how he is before it, for ate(). */
    public static void onUseStart(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e) {
        if (!(e.getEntity() instanceof ClaudeEntity g) || g.level().isClientSide || !e.getItem().has(net.minecraft.core.component.DataComponents.FOOD)) return;
        Watch p = new Watch(); p.id = id(e.getItem().getItem()); p.tick = g.tickCount; p.frozen0 = g.getTicksFrozen() > 0; p.fire0 = g.isOnFire(); p.effects0 = effectsOn(g); PRE.put(g.getUUID(), p);
    }
    /** He ate one (ClaudeLife.ate, the Finish event): counted, what it put on him as it went down taken from how he was when he started, and watched for what follows. */
    public static void ate(ClaudeEntity g, net.minecraft.world.item.ItemStack st) {
        Watch w = new Watch(), p = PRE.remove(g.getUUID()); w.id = id(st.getItem()); w.tick = g.tickCount; boolean pre = p != null && p.id.equals(w.id) && g.tickCount - p.tick < 200;
        w.frozen0 = pre ? p.frozen0 : g.getTicksFrozen() > 0; w.fire0 = pre ? p.fire0 : g.isOnFire(); w.effects0 = pre ? p.effects0 : effectsOn(g);
        WATCH.put(g.getUUID(), w); Kind k = of(g).computeIfAbsent(w.id, x -> new Kind()); k.eaten++;
        if (pre) for (var e : g.getActiveEffects()) { String name = e.getEffect().getRegisteredName(); if (!w.effects0.contains(name) && w.gained.add(name)) gained(g, w, k, name, e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL); } // (put on him by the food itself, before this event)
        save(g, false);
    }
    private static void gained(ClaudeEntity g, Watch w, Kind k, String name, boolean harm) {
        if (k.effects == null || !java.util.Arrays.asList(k.effects.split(", ")).contains(name)) { k.effects = k.effects == null ? name : k.effects + ", " + name;
            ClaudeMod.LOGGER.info("[Claude food] eating {} put {} on him ({}): on its record from now on (FoodLog)", w.id, name, harm ? "harmful" : "not harmful"); }
        if (harm && k.harmed == 0) k.harmed++; save(g, true);
    }
    private static Watch watching(ClaudeEntity g) { Watch w = WATCH.get(g.getUUID()); return w == null || g.tickCount - w.tick > 20 * Weights.w("food.after_s", 30) || g.tickCount < w.tick ? null : w; }
    /** A hurt he took with no one dealing it (ClaudeEntity.hurt): the last food's, if it began after he ate it. */
    public static void hurt(ClaudeEntity g, DamageSource src, float lost) {
        Watch w = watching(g); if (w == null) return;
        if (src.getEntity() != null || src.getDirectEntity() != null || src.is(net.minecraft.world.damagesource.DamageTypes.IN_FIRE) || src.is(net.minecraft.world.damagesource.DamageTypes.LAVA) || src.is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR) || g.isInPowderSnow) w.foreign = true; // (a mob's hit, a fire block, lava, powder snow since the meal: a freeze or a burn after it may be theirs, a Glacon's hit freezes, a fireball lights him; never pinned on the bread)
        if (lost <= 0 || src.getEntity() != null || w.foreign) return;
        boolean freeze = src.is(DamageTypeTags.IS_FREEZING), fire = src.is(DamageTypeTags.IS_FIRE), effect = !w.gained.isEmpty() && (src.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) || src.is(net.minecraft.world.damagesource.DamageTypes.WITHER) || src.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC));
        if (!(freeze && !w.frozen0 || fire && !w.fire0 || effect)) return; // (one he had when he ate, or a fall or a cactus, isn't the food's)
        if (fire && g.isInLava()) return;
        Kind k = of(g).computeIfAbsent(w.id, x -> new Kind()); boolean first = k.harmHp <= 0; k.harmHp += lost; if (freeze) k.freezes = true; if (fire) k.burns = true;
        if (first) { k.harmed++; ClaudeMod.LOGGER.info("[Claude food] {} s after eating {}: {} damage, {} HP: its kind harms him, last-resort food from now on, never while it's on him (FoodLog.hurt)", (g.tickCount - w.tick) / 20, w.id, src.getMsgId(), String.format(Locale.ROOT, "%.1f", lost)); save(g, true); }
    }
    /** Once a second (ClaudeLife.eatIfHungry): freezing or alight within food.effect_s of a meal, out of powder snow and fire, when he wasn't as he started it: the food's, at once, not at its first damage (he started a second pod before the first one's freeze hurt him; stage 2821). */
    public static void watchTick(ClaudeEntity g) {
        Watch w = watching(g); if (w == null || w.foreign || g.tickCount - w.tick > 20 * Weights.w("food.effect_s", 5)) return;
        boolean frz = !w.frozen0 && g.getTicksFrozen() > 0 && !g.isInPowderSnow, fire = !w.fire0 && g.isOnFire() && !g.isInLava() && g.level().getBlockStatesIfLoaded(g.getBoundingBox()).noneMatch(s -> s.is(net.minecraft.tags.BlockTags.FIRE));
        Kind k = of(g).computeIfAbsent(w.id, x -> new Kind()); if (!(frz && !k.freezes || fire && !k.burns)) return;
        if (frz) k.freezes = true; if (fire) k.burns = true; if (k.harmed == 0) k.harmed++;
        ClaudeMod.LOGGER.info("[Claude food] {} s after eating {} he is {}: its kind harms him, last-resort food from now on, never while it's on him (FoodLog.watchTick)", (g.tickCount - w.tick) / 20, w.id, frz ? "freezing" : "alight"); save(g, true);
    }
    /** An effect put on him (MobEffectEvent.Added) by no mob, within a few seconds of eating: the food's. */
    public static void onEffect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added e) {
        if (!(e.getEntity() instanceof ClaudeEntity g) || g.level().isClientSide) return; if (e.getEffectSource() instanceof net.minecraft.world.entity.Mob || e.getEffectSource() instanceof net.minecraft.world.entity.projectile.Projectile) return;
        if (g.isUsingItem() && g.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD)) return; // (one the food he is finishing puts on him: ate() takes it, not the food before)
        Watch w = watching(g); if (w == null || g.tickCount - w.tick > 20 * Weights.w("food.effect_s", 5)) return;
        String name = e.getEffectInstance().getEffect().getRegisteredName(); if (w.effects0.contains(name) || !w.gained.add(name)) return;
        gained(g, w, of(g).computeIfAbsent(w.id, x -> new Kind()), name, e.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
    }

    /** Its label says it can do harm: a harmful effect among its FOOD component's (rotten flesh's hunger, a spider eye's poison, any mod's alike). */
    public static boolean labelHarm(FoodProperties food) { for (var pe : food.effects()) { var ef = pe.effect(); if (ef != null && ef.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return true; } return false; }
    /** His record says this food harmed him. */
    public static boolean harms(ClaudeEntity g, Item i) { Kind k = of(g).get(id(i)); return k != null && k.harmed > 0; }
    /** The harm his record has from it is on him now, and more of it is worse for him: frozen, alight, or an effect it gave him. Not the Hunger effect: 30 s of it take back under 1 food point of the 4 a rotten flesh gives, and another bite only starts it again (stage 2418: one eaten, the other 13 refused, "heals nothing (food 17, none on him)", out of his cover at health 4). */
    public static boolean harmOnNow(ClaudeEntity g, Item i) { return harmOn(g, i, false); }
    private static boolean harmOn(ClaudeEntity g, Item i, boolean hunger) {
        Kind k = of(g).get(id(i)); if (k == null || k.harmed == 0) return false;
        if (k.freezes && g.getTicksFrozen() > 0 || k.burns && g.isOnFire()) return true;
        if (k.effects != null) { var on = effectsOn(g); for (String n : k.effects.split(", ")) if (on.contains(n) && (hunger || !n.equals("minecraft:hunger"))) return true; }
        return false;
    }
    /** An effect his record has from this food is on him now (milk clears it). */
    public static boolean effectOn(ClaudeEntity g, Item i) { Kind k = of(g).get(id(i)); if (k == null || k.effects == null) return false; var on = effectsOn(g); for (String n : k.effects.split(", ")) if (on.contains(n)) return true; return false; }
    /** The food he ate last, while its harm on record is on him: the one to cure (milk for an effect) and never eat more of. */
    public static Item harmingNow(ClaudeEntity g) { Watch w = WATCH.get(g.getUUID()); if (w == null) return null; Item i = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(w.id)); return harmOn(g, i, true) ? i : null; }
    /** For look_up: what eating it has done to him. */
    public static String line(ClaudeEntity g, Item i) {
        Kind k = of(g).get(id(i)); if (k == null || k.eaten == 0) return "";
        StringBuilder sb = new StringBuilder("Your record of eating it: ").append(k.eaten).append(" eaten");
        if (k.harmed > 0) sb.append("; after it: ").append(k.freezes ? "you froze, " : "").append(k.burns ? "you burned, " : "").append(k.effects != null ? "it gave you " + k.effects + ", " : "").append(String.format(Locale.ROOT, "%.0f HP lost to it", k.harmHp)).append(": eat it last, and never while that's on you");
        else if (k.effects != null) sb.append("; it gave you ").append(k.effects);
        return sb.append(".").toString();
    }
    public static void forgetForTest() { BOTS.clear(); WATCH.clear(); PRE.clear(); savedAt.clear(); }
}
