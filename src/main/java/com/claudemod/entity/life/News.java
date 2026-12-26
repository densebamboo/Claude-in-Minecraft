package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What just happened with the person he's with that is his brain's to weigh, never a rule's (the user 12-21, rr-audit 18:33-18:41:
 * junk they threw onto a ledge fetched 74 times over their order; their two deaths beside him heard and nothing said or done).
 * Each is a line his brain reads, plan and chat alike, with what a player would know of it: what lies where, how far, how long it
 * lasts. And it is asked of him once, as it happens. Nothing here starts a thing by itself.
 */
public final class News {
    private News() {}

    private record Fell(BlockPos at, ResourceKey<Level> dim, long time, String how) {}
    private record Hit(int tick, float dmg) {}
    private record Ask(String what, int at) {}
    private static final Map<UUID, Fell> FELL = new HashMap<>();
    private static final Map<UUID, ArrayDeque<Hit>> HITS = new HashMap<>();
    private static final Map<UUID, Fight> FIGHTS = new HashMap<>(); private static final String UNSEEN = "something you didn't see";
    private static final Map<UUID, Ask> ASKS = new HashMap<>(); // one waiting at a time: the newest is the one that matters
    private static final Map<UUID, Set<UUID>> THROWN = new HashMap<>(); // drops he's been asked about: once each, whatever he chose
    private static final Map<UUID, Set<UUID>> SAW = new HashMap<>(); // throws he has seen, in the air or lying: out of sight on a ledge since, he still knows they're there
    private static final int LASTS = 6000; // a dropped thing's five minutes

    public static void reset(ClaudeEntity g) { UUID id = g.getUUID(); FELL.remove(id); HITS.remove(id); FIGHTS.remove(id); ASKS.remove(id); THROWN.remove(id); SAW.remove(id); }

    /** They died: the game tells everyone; where, only as he knows it (seen or heard there, else the last he knew of them). */
    public static void died(ServerPlayer p, DamageSource src) {
        ClaudeEntity g = Whereabouts.claudeOf(p); if (g == null) return;
        var last = Whereabouts.believed(g, p); BlockPos at = Whereabouts.aware(g, p) ? p.blockPosition() : last == null ? null : BlockPos.containing(last);
        String how = p.getCombatTracker().getDeathMessage().getString(); boolean mind = com.claudemod.mind.Mind.on(g); if (mind) com.claudemod.mind.Mind.of(g).knows(how); // (the chat's own words, which come right after this)
        FELL.put(g.getUUID(), new Fell(at, p.level().dimension(), p.level().getGameTime(), how)); HITS.remove(g.getUUID()); FIGHTS.remove(g.getUUID());
        String where = at == null ? ", you don't know where" : (Whereabouts.aware(g, p) ? " at " : ", you didn't see where: the last you knew of them was ") + com.claudemod.mind.Job.xyz(at) + ", " + (int) Math.sqrt(at.distToCenterSqr(g.position())) + " off";
        ASKS.put(g.getUUID(), new Ask("they just died" + where + ": \"" + how + "\"", g.tickCount + (mind ? 0 : 20))); // (a second: what they had is on the ground by then)
        ClaudeMod.LOGGER.info("[Claude news] they died ({}), {}: his brain hears it (News.died)", how, at == null ? "he doesn't know where" : "at " + at.toShortString() + " as he knows it");
    }

    /** The HP he has seen or heard them lose these 10 s. */
    public static double taken(ClaudeEntity g) { double s = 0; var hits = HITS.get(g.getUUID()); if (hits != null) for (Hit h : hits) if (Math.abs(g.tickCount - h.tick) <= 200) s += h.dmg; return s; }
    /**
     * A blow on them or of theirs, as one beside them has it: he sees them, or hears it within 16, a hurt's own reach (whose blow it is on another, he hears only if he knows they're about there). What he's told of it: Fight.
     * (Till 12-24 only what they took, from five hearts in ten seconds on, once a minute, within 32: the user's server, 16:46 to 17:07, three fights beside him, two deaths of theirs, and he stood there. Stages 3492, 3493.)
     */
    public static void blow(LivingEntity hit, float dmg, DamageSource src) {
        boolean on = hit instanceof ServerPlayer q && Whereabouts.claudeOf(q) != null; if (!((on ? hit : src.getEntity()) instanceof ServerPlayer p)) return;
        ClaudeEntity g = Whereabouts.claudeOf(p); Entity foe = on ? src.getEntity() == p ? null : src.getEntity() : hit; if (g == null || foe == g || p.level() != g.level()) return;
        boolean knows = Whereabouts.aware(g, p); if (!Whereabouts.seesNow(g, p) && (hit.distanceTo(g) > 16 || !on && !knows)) return;
        int t = g.tickCount; Fight f = FIGHTS.computeIfAbsent(g.getUUID(), k -> new Fight(p, t)); f.last = t; if (on) { f.hits++; f.cost += dmg; var l = HITS.computeIfAbsent(g.getUUID(), k -> new ArrayDeque<>()); l.add(new Hit(t, dmg)); l.removeIf(h -> Math.abs(t - h.tick) > 200); } else f.theirs++;
        boolean kind = foe != null && f.with.keySet().stream().noneMatch(k -> k instanceof Entity e && e.getType() == foe.getType()), more = f.with.putIfAbsent(foe != null ? foe : knows ? src.getMsgId() : UNSEEN, false) == null; int n = f.foes();
        boolean real = foe != null && (on || foe instanceof Player || !foe.getType().getCategory().isFriendly()); if (real) f.real = true;
        String say = taken(g) >= 10 && f.cost >= 2 * f.toldCost ? "they're being hurt badly" : foe == null ? f.told == 0 ? "they were hurt" : null : f.told < (f.real ? 2 : 1) ? f.real ? "they're in a fight" : "they're striking what hasn't struck back" : real && more && (kind || n >= 2 * f.toldWith) ? "there's more in their fight" : null;
        if (say == null) return; f.say = say; f.toldCost = f.cost; f.toldWith = n; f.told = foe == null ? Math.max(1, f.told) : f.real ? 2 : 1;
    }
    /**
     * Their fight as he has it, from the first blow to the last. He hears of it as it begins, when another kind is in it or twice as many as he knew of, when five hearts went in ten seconds and what it has cost them has doubled since he last heard, and after ten seconds without a blow: a minute of it is a handful of words, not one a blow.
     * What strikes nobody (a cow of theirs) is no fight: it rides along. A fall or a fire is none either: its first hurt rides along, from those five hearts on it wakes him (stage 3387).
     */
    private static final class Fight {
        final ServerPlayer who; final int from; int last, hits, theirs, told /* (1: along with other news, 2: it woke him) */, toldWith; float cost, toldCost; boolean real; String say; final Map<Object, Boolean> with = new LinkedHashMap<>(); // (each they're at it with, a creature or the name of what has none behind it; true: he knows it's dead)
        Fight(ServerPlayer who, int from) { this.who = who; this.from = from; }
        int foes() { return (int) with.keySet().stream().filter(k -> k instanceof Entity).count(); }
        String says(ClaudeEntity g) {
            var l = new ArrayList<String>(); var dead = new LinkedHashMap<String, Integer>();
            with.forEach((k, gone) -> { String s = !(k instanceof Entity e) ? (String) k : Perception.lastAt(g, e) == null ? UNSEEN : e instanceof Player ? e.getName().getString() : com.claudemod.director.Knowledge.id(e.getType()); if (gone) dead.merge(s, 1, Integer::sum); else l.add(s + (k instanceof Entity e ? place(g, e) : "")); });
            if (l.size() > 6) { int n = l.size() - 5; l.subList(5, l.size()).clear(); l.add(n + " more"); } dead.forEach((s, n) -> l.add(n + " " + s + " dead"));
            return say + place(g, who) + ": " + hits + " hit(s) on them" + (cost > 0 ? ", about " + Math.max(1, Math.round(cost / 2)) + " hearts' worth" : "") + ", " + theirs + " by them, in " + Math.max(1, (last - from) / 20) + " s; with " + String.join(", ", l);
        }
        private static String place(ClaudeEntity g, Entity e) { var at = Perception.believedAt(g, e); return at == null ? "" : " at " + com.claudemod.mind.Job.xyz(BlockPos.containing(at)) + ", " + Math.round(at.distanceTo(g.position())) + " blocks from you"; }
        /** Each tick: which of them he knows dead, and whether it's over. False: it is. */
        boolean tick(ClaudeEntity g, ServerPlayer player) {
            int quiet = g.tickCount - last; if (who != player || quiet < 0) return false; // (another one he's with now, or another body of his)
            if (quiet % 10 == 1) with.replaceAll((k, gone) -> gone || k instanceof LivingEntity e && e.isDeadOrDying() && Perception.aware(g, e));
            boolean on = quiet <= 200; if (!on && told == 2) say = "no blow in their fight for 10 s that you saw or heard. They're"; /* (that it's over he'd only guess: he may have looked away) */ if (say == null) return on;
            com.claudemod.llm.ChatListener.happened(player, says(g), real || toldCost >= 10 /* (a fall, a fire) */); say = null; return on;
        }
    }

    /** What they threw his way, seen by him in the air or lying, and there still ("1 rotten flesh, 7 up, 3 off"). */
    private static List<ItemEntity> thrown(ClaudeEntity g, ServerPlayer player) {
        if (player == g || !(g.level() instanceof ServerLevel level)) return List.of();
        Set<UUID> saw = SAW.computeIfAbsent(g.getUUID(), k -> new LinkedHashSet<>()); if (saw.size() > 200) saw.clear();
        return level.getEntitiesOfClass(ItemEntity.class, g.getBoundingBox().inflate(12, 8, 12), i -> i.isAlive() && !g.isGift(i) && i.getOwner() == player && (saw.contains(i.getUUID()) || Perception.aware(g, i) && saw.add(i.getUUID())));
    }
    private static String names(ClaudeEntity g, List<ItemEntity> items) {
        Map<String, Integer> n = new LinkedHashMap<>();
        for (ItemEntity i : items) {
            int up = (int) Math.round(i.getY() - g.getY()), off = (int) Math.round(Math.hypot(i.getX() - g.getX(), i.getZ() - g.getZ()));
            n.merge(i.getItem().getHoverName().getString() + " (" + (up >= 2 ? up + " up, " : up <= -2 ? -up + " down, " : "") + off + " off)", i.getItem().getCount(), Integer::sum);
        }
        List<String> out = new ArrayList<>(); n.forEach((k, v) -> { if (out.size() < 8) out.add(v + " " + k); });
        return String.join(", ", out) + (n.size() > 8 ? " and " + (n.size() - 8) + " more kinds" : "");
    }

    /** The lines, for his next step and his replies; "" when there's nothing. */
    public static String describe(ClaudeEntity g, ServerPlayer player) {
        StringBuilder sb = new StringBuilder();
        var tossed = thrown(g, player);
        if (!tossed.isEmpty()) sb.append("THEY THREW YOU, still lying there: ").append(names(g, tossed)).append(". pick_up gets it if you want it; junk can lie.\n");
        Fell f = FELL.get(g.getUUID()); long ago = f == null ? 0 : g.level().getGameTime() - f.time;
        if (f != null && ago >= 0 && ago < LASTS && g.level() instanceof ServerLevel level) {
            sb.append("THEIR THINGS: they died ").append(ago / 20).append(" s ago (\"").append(f.how).append("\")");
            if (f.at == null) sb.append(", where you don't know: ask them");
            else {
                sb.append(" at ").append(f.at.toShortString()).append(f.dim.equals(level.dimension()) ? ", " + (int) Math.sqrt(f.at.distToCenterSqr(g.position())) + " blocks from you" : " in " + f.dim.location());
                List<ItemEntity> there = !f.dim.equals(level.dimension()) || !level.isLoaded(f.at) ? List.of()
                        : level.getEntitiesOfClass(ItemEntity.class, new AABB(f.at).inflate(6), i -> i.isAlive() && !g.isGift(i) && Perception.aware(g, i));
                sb.append(there.isEmpty() ? "; you see nothing of theirs on the ground from here" : "; on the ground there: " + names(g, there));
            }
            sb.append(". What they dropped is gone about ").append((LASTS - ago) / 20).append(" s from now, and anyone or anything can take it till then; return_drops gathers it and brings it to them. They come back at their bed or the world's spawn.\n");
        }
        return sb.toString();
    }

    /** Each tick: what's waiting is put to his brain; a new throw of theirs once it has lain there 2 s with no job of theirs in hand. */
    public static void tick(ClaudeEntity g, ServerPlayer player) {
        if (g.tickCount % 20 == 1) thrown(g, player); // (what they threw and he saw, kept past his senses' 10 s)
        Fight f0 = FIGHTS.get(g.getUUID()); if (f0 != null && !f0.tick(g, player)) FIGHTS.remove(g.getUUID());
        Ask a = ASKS.get(g.getUUID());
        if (a != null && g.tickCount >= a.at) {
            Fell f = FELL.get(g.getUUID()); // (they fell near him: he turns to look before he says anything, their things on the ground there)
            if (!com.claudemod.body.Body.on() && f != null && f.at != null && f.dim.equals(g.level().dimension()) && g.level().getGameTime() - f.time <= 60 && f.at.closerThan(g.blockPosition(), 32)) { g.getLookControl().faceNow(net.minecraft.world.phys.Vec3.atCenterOf(f.at)); Perception.lookNow(g); }
            ASKS.remove(g.getUUID()); com.claudemod.llm.ChatListener.happened(player, a.what, true); return; }
        if (a != null || g.tickCount % 20 != 11 || !ClaudeLife.brain() || g.isSleeping() || g.holdingCover() || g.tickCount < g.answeringUntil || ClaudeLife.theirJob(g, player)
                || g.currentTask instanceof Task.Attack || g.currentTask instanceof Task.Flee) return;
        var asked = THROWN.computeIfAbsent(g.getUUID(), k -> new LinkedHashSet<>());
        var fresh = new ArrayList<>(thrown(g, player)); fresh.removeIf(i -> i.getAge() < 40 || asked.contains(i.getUUID())); if (fresh.isEmpty()) return;
        if (asked.size() > 200) asked.clear();
        for (ItemEntity i : fresh) asked.add(i.getUUID());
        com.claudemod.llm.ChatListener.happened(player, (com.claudemod.mind.Mind.on(g) ? "they threw down " : "they threw you ") + names(g, fresh) + "; it's lying there", true); // (who it's for is his mind's to judge)
    }
}
