package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * when <what happens>: <step>; <step>: a standing rule of theirs ("every morning harvest the farm and put the wheat in the
 * kitchen chest", "if it starts raining, fish", "kill any creeper that comes within 10 of me", "tell me if anyone joins").
 * It stays, and each time what it names happens its steps go to the front of his queue, his own work going on after them,
 * till they say stop ("when off"). Only what a player perceives: rain and clear while he sees the sky (the last he saw
 * otherwise), morning and night, a mob of a kind in his sight within so many blocks of him or them, a player joining (the
 * join line every player gets), a raid (its bar). Never their hunger or health: no player sees another's bars.
 * Events fire on the change (a rule made in the rain waits for the next rain); a mob's rule fires on one there already.
 * Saved with his memory of their orders (ClaudeLife.saveStanding): a restart keeps the rules.
 * Every decision logs "[Claude when] ... (When.method)". The request bench's waiting list 12-11, standing orders (scenario 27).
 */
public final class When {
    private When() {}

    static final class Rule { final String cond, text, words; final List<Skills.Step> body; final UUID by; final ServerPlayer who; Boolean last; int fired;
        Rule(String cond, String text, String words, List<Skills.Step> body, ServerPlayer who) { this(cond, text, words, body, who, who == null ? null : who.getUUID()); }
        Rule(String cond, String text, String words, List<Skills.Step> body, ServerPlayer who, UUID by) { this.cond = cond; this.text = text; this.words = words; this.body = body; this.who = who; this.by = by; } }
    private static final Map<UUID, List<Rule>> RULES = new HashMap<>();
    private static final Map<UUID, Boolean> RAIN_SEEN = new HashMap<>();
    private static final Pattern MOB = Pattern.compile("^(?:an? |any )?([a-z_:]+?)s? (?:comes |gets )?(?:within|near)(?: (\\d+))?(?: blocks?)?(?: of (me|you|them|us|-?\\d+ -?\\d+ -?\\d+))?$");
    static final String KNOWN = "rain, clear (the rain stops), morning, night, <mob> within N [of me|you|x y z], joins (a player joins), raid";

    /** Tests: a fresh scene. */
    public static void reset(ClaudeEntity g) { RULES.remove(g.getUUID()); RAIN_SEEN.remove(g.getUUID()); }
    public static net.minecraft.nbt.ListTag save(ClaudeEntity g) {
        var l = new net.minecraft.nbt.ListTag();
        for (Rule r : RULES.getOrDefault(g.getUUID(), List.of())) { var t = new net.minecraft.nbt.CompoundTag(); t.putString("cond", r.cond); t.putString("text", r.text); t.putString("words", r.words); if (r.by != null) t.putUUID("by", r.by);
            t.putBoolean("last", Boolean.TRUE.equals(r.last)); t.putInt("fired", r.fired); t.put("steps", Skills.save(r.body)); l.add(t); } // (last: a morning that came while the game was shut still fires, one he has acted on doesn't twice)
        return l;
    }
    public static void load(ClaudeEntity g, net.minecraft.nbt.ListTag l) {
        if (l.isEmpty()) return; List<Rule> rules = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) { var t = l.getCompound(i); Rule r = new Rule(t.getString("cond"), t.getString("text"), t.getString("words"), Skills.load(t.getList("steps", 10)), null, t.hasUUID("by") ? t.getUUID("by") : null); r.last = t.getBoolean("last"); r.fired = t.getInt("fired"); rules.add(r); }
        RULES.put(g.getUUID(), rules);
        ClaudeMod.LOGGER.info("[Claude when] {} standing rule(s) kept over the restart: {} (When.load)", rules.size(), rules.stream().map(r -> "when " + r.text).toList());
    }
    public static int rules(ClaudeEntity g) { var l = RULES.get(g.getUUID()); return l == null ? 0 : l.size(); }

    /** The step: a rule set, or "when off" (every rule of theirs dropped). */
    public static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        String t = st.target() == null ? "" : st.target().trim();
        if (t.equalsIgnoreCase("off") || t.equalsIgnoreCase("stop") || t.equalsIgnoreCase("none")) {
            List<Rule> had = RULES.remove(g.getUUID());
            ClaudeMod.LOGGER.info("[Claude when] off: {} rule(s) dropped {} (When.step)", had == null ? 0 : had.size(), had == null ? "" : had.stream().map(r -> r.text).toList());
            return had == null ? "no standing rule of yours to stop" : "stopped " + had.size() + " standing rule(s): " + String.join("; ", had.stream().map(r -> "when " + r.text).toList());
        }
        int c = t.indexOf(':');
        if (c <= 0 || c == t.length() - 1) return Hands.refuse("when", "when " + t, "when takes what happens, a colon, then the steps: when morning: harvest x9; use_on 4 64 2; gui put wheat x64; gui close");
        String cond = t.substring(0, c).trim().toLowerCase().replace('_', ' ');
        List<Skills.Step> body = new ArrayList<>();
        for (String part : t.substring(c + 1).split(";")) { String p = part.trim(); if (p.isEmpty()) continue; // (the steps as until reads them)
            int n = 1; Matcher m = Pattern.compile("^(.*?)\\s+x(\\d+)$").matcher(p); if (m.matches()) { p = m.group(1).trim(); n = Integer.parseInt(m.group(2)); }
            int sp = p.indexOf(' '); String skill = (sp < 0 ? p : p.substring(0, sp)).toLowerCase(), target = sp < 0 ? "" : p.substring(sp + 1).trim();
            if (skill.equals("when")) return Hands.refuse("when", "when " + t, "a rule inside a rule: one when at a time");
            if (skill.equals("wait") && target.matches("\\d+")) { n = Integer.parseInt(target); target = ""; }
            body.add(new Skills.Step(skill, target, n, st.where())); }
        if (body.isEmpty()) return Hands.refuse("when", "when " + t, "no steps after the colon");
        if (cond.contains("hunger") || cond.contains("food") || cond.contains("health") || cond.contains("hearts")) return Hands.refuse("when", "when " + t, "I can't see your food or health bars, no player sees another's: tell me when (\"I'm hungry\"), or give me a time (morning, night) to bring it");
        Rule r = new Rule(cond, t, g.playerGoal == null || g.playerGoal.isBlank() ? "when " + t : g.playerGoal, body, player);
        Boolean now = holds(g, (ServerLevel) g.level(), r);
        if (now == null) return Hands.refuse("when", "when " + t, "I can't watch for \"" + cond + "\": I can watch for " + KNOWN);
        boolean recurring = (r.words + " " + t).toLowerCase(java.util.Locale.ROOT).matches("(?s).*\\b(every|each|whenever|always|any ?time|each time)\\b.*");
        r.last = MOB.matcher(cond).matches() || !recurring ? Boolean.FALSE : now; // (a mob's rule takes one there already; "every morning" set in the morning waits for the next; "if it gets dark" set at dusk acts now: request bench 35, the wall finished in the dark with no torch)
        List<Rule> l = RULES.computeIfAbsent(g.getUUID(), k -> new ArrayList<>()); l.removeIf(x -> x.text.equals(r.text)); l.add(r); if (l.size() > 8) l.remove(0);
        ClaudeMod.LOGGER.info("[Claude when] rule set: when {} -> {} ({} now; {} rule(s) standing) (When.step)", cond, body, now ? "true" : "false", l.size());
        return "standing rule till you say stop: when " + cond + ", " + String.join("; ", body.stream().map(s -> s.skill() + (s.target().isBlank() ? "" : " " + s.target()) + (s.count() > 1 ? " x" + s.count() : "")).toList()) + (now && r.last ? " (it's " + cond + " now: from the next time)" : now ? " (it's " + cond + " now: doing it now)" : "");
    }

    /** Once a second (ClaudeLife.tick): each rule's condition read, its steps queued on the change to true. */
    public static void tick(ClaudeEntity g) {
        List<Rule> l = RULES.get(g.getUUID()); if (l == null || l.isEmpty() || !(g.level() instanceof ServerLevel level)) return;
        for (Rule r : l) { Boolean now = holds(g, level, r); if (now == null) continue;
            boolean was = Boolean.TRUE.equals(r.last); r.last = now;
            if (!now || was) continue;
            r.fired++; ServerPlayer p = who(g, r); int had = g.skillQueue.size();
            if (p != null) { // their order, as they gave it: this now, then back to what he was on (their word's standing for its steps: a place_at of theirs is no litter)
                var steps = new com.google.gson.JsonArray(); for (Skills.Step s : r.body) { var o = new com.google.gson.JsonObject(); o.addProperty("skill", s.skill()); o.addProperty("target", s.target()); o.addProperty("count", s.count()); o.addProperty("where", s.where()); steps.add(o); }
                ClaudeLife.command(g, p, steps, r.words, "do_first"); }
            else for (int k = r.body.size() - 1; k >= 0; k--) g.skillQueue.addFirst(r.body.get(k)); // (its giver not online: his own steps, as a player keeps a friend's ask)
            ClaudeMod.LOGGER.info("[Claude when] {}: it happened (time {}, he's at {}): {} step(s) {}, {} of his own after them; fired {} time(s) (When.tick)", r.cond, level.getDayTime() % 24000, g.blockPosition().toShortString(), r.body.size(), p != null ? "as their order (\"" + r.words + "\")" : "in front of his queue (they're not on)", had, r.fired);
        }
    }

    /** What the rule names, as he perceives it now; null: nothing he can watch. */
    static Boolean holds(ClaudeEntity g, ServerLevel level, Rule r) {
        String c = r.cond.replaceFirst("^(if |when |every |each )", "").replaceFirst("^it ", "").replaceFirst("^(starts |stops )", "").trim();
        if (c.matches("(rain|rains|raining|starts raining|storm|thunder)")) return rain(g, level);
        if (c.matches("(clear|rain stops|stops raining|dry|the rain stops)")) { Boolean rn = rain(g, level); return rn == null ? null : !rn; }
        if (c.matches("(morning|sunrise|dawn|day|daybreak)")) return level.isDay();
        if (c.matches("(night|dusk|sunset|dark)")) return !level.isDay();
        if (c.matches("((a|any|anyone|someone|a player|anybody)( else)? joins?|join)")) { int n = level.getServer().getPlayerCount(); Integer had = JOINED.put(g.getUUID(), n); return had != null && n > had; }
        if (c.matches("(a )?raid( starts)?")) return level.getRaidAt(g.blockPosition()) != null;
        Matcher m = MOB.matcher(c);
        if (m.matches()) {
            String kind = m.group(1); var type = BuiltInRegistries.ENTITY_TYPE.stream().filter(e -> { var k = BuiltInRegistries.ENTITY_TYPE.getKey(e); return k.getPath().equals(kind) || k.toString().equals(kind); }).findFirst().orElse(null);
            if (type == null) return null;
            double n = m.group(2) == null ? 10 : Integer.parseInt(m.group(2)); String of = m.group(3) == null ? "me" : m.group(3);
            ServerPlayer p = who(g, r);
            BlockPos at = of.equals("me") ? g.blockPosition() : of.matches("-?\\d+ -?\\d+ -?\\d+") ? BlockPos.of(BlockPos.asLong(Integer.parseInt(of.split(" ")[0]), Integer.parseInt(of.split(" ")[1]), Integer.parseInt(of.split(" ")[2]))) : p == null ? null : p.blockPosition();
            if (at == null) return false;
            for (Entity e : level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(at).inflate(n), e -> e.getType() == type && e.isAlive()))
                if (e.distanceToSqr(at.getX() + 0.5, at.getY(), at.getZ() + 0.5) <= n * n && (e instanceof LivingEntity le ? g.hasLineOfSight(le) : g.hasLineOfSight(e))) return true; // (seen, as a player sees it)
            return false;
        }
        return null;
    }
    private static final Map<UUID, Integer> JOINED = new HashMap<>();

    /** Rain as he sees it: under the open sky, else the last he saw (in a cave he doesn't know it started). */
    private static Boolean rain(ClaudeEntity g, ServerLevel level) {
        if (level.canSeeSky(g.blockPosition().above())) RAIN_SEEN.put(g.getUUID(), level.isRaining());
        return RAIN_SEEN.getOrDefault(g.getUUID(), level.isRaining());
    }

    /** The rule's giver, as online now. */
    static ServerPlayer who(ClaudeEntity g, Rule r) {
        ServerPlayer p = r.by == null ? null : g.getServer().getPlayerList().getPlayer(r.by);
        return p != null ? p : r.who != null && !r.who.isRemoved() ? r.who : null;
    }
}
