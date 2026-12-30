package com.claudemod.mind;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;

import net.minecraft.server.level.ServerPlayer;

/**
 * Whom a person's line of chat is for, where several of them play: by the name it begins with, else by the names in it, where whoever wrote it looks and who they were just talking with, else their own companion.
 * Only those hear it at once; the others have overheard it. Without a name it's a guess, told as one and with its reasons: what the words mean is for each of them to work out.
 * (The user, 12-28: talking to several of them "without ... saying claude this claude that", "figuring out who messages are directed to")
 */
final class Meant {
    /** Each it's for, and why; nobody: whoever hears it. */ private final Map<ClaudeEntity, String> to = new LinkedHashMap<>(); private final boolean sure, all; /** Another person it's for, none of them. */ private String person;
    private Meant(boolean sure, boolean all) { this.sure = sure; this.all = all; }

    /** Who a person was last talking with. open: whoever of them answers first has the talk. */
    private record Talk(Set<UUID> with, boolean open, int at) { }
    private static final Map<UUID, Talk> TALKS = new HashMap<>(); private static UUID spoke; private static int spokeAt;
    private static final int TALK = 1200, LAST = 300;
    /** What a line may begin with before the name. */
    private static final Set<String> FILL = Set.of("hey", "hi", "hello", "yo", "ok", "okay", "and", "so", "no", "yes", "yeah", "nah", "nope", "thanks", "thx", "ty", "lol", "lmao", "wait", "sorry", "please", "pls", "oh", "well", "good", "nice", "job", "morning", "bro", "dude", "alright");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}_]+('s)?"), END = Pattern.compile(",\\s*([\\p{L}\\p{N}_]+)\\W*$"),
        ALL = Pattern.compile("\\b(everyone|everybody|anyone|anybody|guys|yall|y'all|(you|u) (all|two|three|four)|(all|both|two|three|four) of (you|u))\\b");

    /** Null: there's only him, and it isn't for another person. */
    static Meant of(ServerPlayer from, String words, List<ClaudeEntity> bots) {
        int now = from.server.getTickCount(); String s = plain(words); List<String> said = WORD.matcher(s).results().map(r -> r.group()).toList(); Talk t = TALKS.get(from.getUUID()); if (t != null && (t.at > now || now - t.at > TALK)) t = null;
        String other = said.stream().anyMatch(w -> called(w.replaceFirst("'s$", ""), bots) != null) ? null : person(from, s, said); if (other != null) { Meant m = new Meant(false, false); m.person = other; return m; } // (whom they were talking with stays as it was)
        if (bots.size() < 2) return null;
        Meant m = new Meant(true, false); for (String w : said) { ClaudeEntity c = called(w, bots); if (c != null) m.to.put(c, ""); else if (!FILL.contains(w)) break; }
        var end = END.matcher(s); if (end.find() && called(end.group(1), bots) instanceof ClaudeEntity c) m.to.put(c, "");
        if (m.to.isEmpty() && ALL.matcher(s).find()) m = new Meant(true, true);
        else if (m.to.isEmpty()) {
            m = new Meant(false, false); for (String w : said) if (called(w.replaceFirst("'s$", ""), bots) instanceof ClaudeEntity c) m.to.put(c, "named in it");
            if (looksAt(from, bots) instanceof ClaudeEntity c) m.to.merge(c, "whom they look at", (a, b) -> a + ", " + b);
            boolean own = bots.stream().anyMatch(c -> ClaudeSpawner.companion(c, from));
            for (ClaudeEntity c : bots) if (t != null && t.with.contains(c.getUUID())) m.to.merge(c, "whom they were just talking with", (a, b) -> a + ", " + b); else if (!own && c.getUUID().equals(spoke) && spokeAt <= now && now - spokeAt <= LAST) m.to.putIfAbsent(c, "who wrote the last line");
            if (m.to.isEmpty()) for (ClaudeEntity c : bots) if (ClaudeSpawner.companion(c, from)) m.to.put(c, "their own companion");
        }
        TALKS.put(from.getUUID(), new Talk(m.to.keySet().stream().map(ClaudeEntity::getUUID).collect(Collectors.toCollection(HashSet::new)), m.to.isEmpty() || !m.sure && m.to.size() > 1, now));
        return m;
    }
    /** One of them has written that: with it a talk they were in goes on, and an open one is theirs. Not if it's for another of them. */
    static boolean answers(ClaudeEntity by, String words, List<ClaudeEntity> bots) {
        if (WORD.matcher(plain(words)).results().anyMatch(r -> called(r.group(), bots) != null)) return false;
        int now = by.server.getTickCount(); UUID id = by.getUUID(); spoke = id; spokeAt = now;
        TALKS.replaceAll((who, t) -> t.at > now || now - t.at > TALK || !t.with.contains(id) && !(t.open && t.with.isEmpty()) ? t : new Talk(t.open ? new HashSet<>(Set.of(id)) : t.with, false, now)); return true;
    }
    /** He hears it at once. */
    boolean wakes(ClaudeEntity c) { return person == null && (to.isEmpty() || to.containsKey(c)); }
    /** He's one of several it may be for. */
    boolean shared(ClaudeEntity c) { return person == null && to.isEmpty() || to.size() > 1 && to.containsKey(c); }
    /** Behind "says", as he's told it. */
    String says(ClaudeEntity me) {
        if (person != null) return ", to " + person + " it seems";
        if (to.isEmpty()) return all ? " to all of you" : " to whoever hears it";
        String who = to.entrySet().stream().sorted(java.util.Comparator.comparing(e -> e.getKey() != me)).map(e -> (e.getKey() == me ? "you" : e.getKey().getGameProfile().getName()) + (sure ? "" : " (" + e.getValue() + ")")).collect(Collectors.joining(sure ? " and " : " or "));
        return sure ? " to " + who : ", to " + who + " it seems";
    }

    private static String plain(String words) { return words.toLowerCase(Locale.ROOT).replace('\u2019', '\'').replaceAll("\\b(chat )?gpt\\b", "chatgpt"); }
    /** Another person whose name the line begins with: all of it, its letters alone, or with a comma behind it a part of it ("dave," for TheDave_99). Null: nobody's. */
    private static String person(ServerPlayer from, String s, List<String> said) {
        String first = said.stream().filter(w -> !FILL.contains(w)).findFirst().orElse(""); if (first.length() < 3) return null; String rest = s.substring(s.indexOf(first) + first.length()).stripLeading(); boolean comma = rest.startsWith(",") || rest.startsWith(":");
        for (ServerPlayer p : from.server.getPlayerList().getPlayers()) { String n = plain(p.getGameProfile().getName()); if (p != from && !(p instanceof ClaudeEntity) && (n.equals(first) || n.replaceAll("[^a-z]", "").equals(first) || comma && n.contains(first))) return p.getGameProfile().getName(); }
        return null;
    }
    /** Whose name that word is. One letter wrong is still theirs, in a name long enough not to be another word then. */
    private static ClaudeEntity called(String word, List<ClaudeEntity> bots) {
        for (ClaudeEntity c : bots) { String n = c.getGameProfile().getName().toLowerCase(Locale.ROOT); if (n.equals(word) || n.length() > 5 && Math.abs(n.length() - word.length()) < 2 && org.apache.commons.lang3.StringUtils.getLevenshteinDistance(n, word, 1) >= 0) return c; }
        return null;
    }
    /** Whom they have in the middle of their screen, or whose eyes they look through. */
    private static ClaudeEntity looksAt(ServerPlayer p, List<ClaudeEntity> bots) {
        if (p.getCamera() instanceof ClaudeEntity c && bots.contains(c)) return c; ClaudeEntity best = null; double least = 9; var eye = p.getEyePosition(); var look = p.getLookAngle();
        for (ClaudeEntity c : bots) { if (c.level() != p.level() || c.isInvisibleTo(p)) continue; var way = c.getBoundingBox().getCenter().subtract(eye); double off = Math.acos(Math.clamp(way.normalize().dot(look), -1, 1)); if (off < least && off < 0.1 + Math.atan(0.9 / Math.max(0.5, way.length())) && p.hasLineOfSight(c)) { best = c; least = off; } }
        return best;
    }
}
