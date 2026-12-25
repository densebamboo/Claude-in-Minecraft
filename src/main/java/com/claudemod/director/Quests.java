package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Mind;

import net.minecraft.Util;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The pack's quest book as his own: how far he is in it, asked of its server as a player's game asks and read from the answer; a click in it, which ticks off,
 * hands in and claims by the book's own messages; and the word that a quest is done, which a player sees come up in the corner of his screen.
 * Which mod's book it is, its folder in the config says (Pages); the server judges every click as it does any player's.
 */
public final class Quests {
    private Quests() {}
    /** A reward that's one of several: a plain claim would use it up and bring nothing, so none is sent (a player's book asks which, first). */
    static final String PICK = "one thing of your choice";
    /** A quest's own numbers: its book's mod, what it comes after and how many of those are enough, and its tasks and rewards, each in words. */
    record Quest(String mod, long id, Set<Long> after, int need, Map<Long, String> tasks, Map<Long, String> gives) {}
    /** How far he is. far: how much of a task is there. */
    record State(Set<Long> done, Set<Long> begun, Map<Long, Long> far, Set<Long> claimed) {
        List<Long> waits(Quest q) { return done.contains(q.id) ? q.gives.keySet().stream().filter(r -> !claimed.contains(r)).toList() : List.of(); }
        /** What it comes after is done. shortcut: a book that lets a quest begin once the one before has begun says "open" too late here, its server lets him all the same. */
        boolean open(Quest q) { return q.after.stream().filter(done::contains).count() >= q.need; }
        /** Where he stands with one, in a word; "": it isn't his turn yet. */
        String mark(Quest q) { return done.contains(q.id) ? waits(q).isEmpty() ? " (done)" : " (done, to claim)" : begun.contains(q.id) ? " (under way)" : open(q) ? " (open)" : ""; }
        String yours(Quest q) { return " Yours: " + (!waits(q).isEmpty() ? "done, not claimed yet." : done.contains(q.id) ? "done." : begun.contains(q.id) ? "under way" + left(q) + "." : "not begun."); }
        /** What's left to do of it, each with how much of that is there. */
        private String left(Quest q) { var l = q.tasks.entrySet().stream().filter(t -> !done.contains(t.getKey())).map(t -> t.getValue() + (far.getOrDefault(t.getKey(), 0L) > 0 ? " (so far " + far.get(t.getKey()) + ")" : "")).toList(); return l.isEmpty() ? "" : ", left: " + String.join(", ", l); }
    }

    /** His own state, as the server of the book these pages are in tells it him now; null when it doesn't, or none of them is a quest. */
    static State state(ClaudeEntity g, List<Pages.Page> of) {
        String mod = of.stream().filter(p -> p.quest() != null).map(p -> p.quest().mod()).findFirst().orElse(null); if (mod == null) return null;
        for (CustomPacketPayload p : ClientEcho.tell(g, mod, "request.*data.*")) for (Object o : ClientEcho.holds(g, p)) { if (o == null) continue;
            var v = ClientEcho.values(o); if (!(v.get("completed") instanceof Map<?, ?> done && v.get("started") instanceof Map<?, ?> begun && v.get("taskProgress") instanceof Map<?, ?> far && v.get("claimedRewards") instanceof Map<?, ?> claimed)) continue;
            Set<Long> his = new HashSet<>(); for (Object k : claimed.keySet()) { var who = ClientEcho.values(k).values(); if (who.contains(g.getUUID()) || who.contains(Util.NIL_UUID)) for (Object id : who) if (id instanceof Long l) his.add(l); } // (nobody's own: the whole team's)
            return new State(ids(done), ids(begun), far(far), his); }
        return null;
    }
    /** Is there a quest book in this game? */
    public static boolean book() { return !Pages.quests().isEmpty(); }
    /** How far he is in the whole of it. */
    static String all(ClaudeEntity g) {
        List<Pages.Page> all = Pages.quests(); State s = state(g, all); if (s == null) return ""; List<String> waits = all.stream().filter(p -> !s.waits(p.quest()).isEmpty()).map(p -> "\"" + p.title() + "\"").toList(); long done = all.stream().filter(p -> s.done.contains(p.quest().id())).count();
        return " Of yours: " + (done == 0 ? "none" : done) + " done." + (waits.isEmpty() ? "" : " Not claimed yet: " + String.join(", ", waits.subList(0, Math.min(20, waits.size()))) + (waits.size() > 20 ? " and " + (waits.size() - 20) + " more" : "") + ".");
    }
    private static Set<Long> ids(Map<?, ?> m) { Set<Long> s = new HashSet<>(); for (Object k : m.keySet()) s.add((Long) k); return s; }
    private static Map<Long, Long> far(Map<?, ?> m) { Map<Long, Long> s = new HashMap<>(); m.forEach((k, v) -> s.put((Long) k, (Long) v)); return s; }

    /** `quest`: what a click on it in the book does, or with no title a click on everything that's there to be claimed. */
    public static String click(ClaudeEntity g, String title) {
        List<Pages.Page> all = Pages.quests(); if (all.isEmpty()) return "failed: there's no quest book in this game.";
        State s = state(g, all); if (s == null) return "failed: the book's server hasn't told how far you are in it. Try again in a few seconds.";
        List<Pages.Page> of = all.stream().filter(p -> title.isEmpty() ? !s.waits(p.quest()).isEmpty() : p.title().equalsIgnoreCase(title.strip())).toList();
        if (of.isEmpty()) return title.isEmpty() ? "nothing in the book waits to be claimed." : "failed: no quest is called \"" + title + "\". `know` finds one by its words.";
        if (!title.isEmpty()) of = List.of(of.stream().filter(p -> !s.mark(p.quest()).equals(" (done)") && !s.mark(p.quest()).isEmpty()).findFirst().orElse(of.get(0))); // (several of one title: the one it's his turn for)
        return String.join(" ", of.stream().map(p -> one(g, p, s)).toList());
    }
    private static String one(ClaudeEntity g, Pages.Page p, State s) {
        Quest q = p.quest(); String name = "\"" + p.title() + "\"";
        if (!s.done.contains(q.id)) { for (long t : q.tasks.keySet()) if (!s.done.contains(t)) ClientEcho.tell(g, q.mod, "submit_task.*", t); State now = state(g, List.of(p)); if (now != null) s = now; if (!s.done.contains(q.id)) { Set<Long> done = s.done; return name + " isn't done" + s.left(q) + (s.open(q) ? "." : ". First comes " + String.join(q.need < q.after.size() ? " or " : " and ", Pages.quests().stream().filter(x -> q.after.contains(x.quest().id()) && !done.contains(x.quest().id())).map(x -> "\"" + x.title() + "\"").toList()) + "."); } }
        List<Long> waits = s.waits(q); if (waits.isEmpty()) return name + (q.gives.isEmpty() ? " is done. It gives nothing." : " was done and claimed before.");
        for (long r : waits) if (!q.gives.get(r).equals(PICK)) ClientEcho.tell(g, q.mod, "claim_reward.*", r, true);
        State now = state(g, List.of(p)); List<Long> still = now == null ? waits : now.waits(q); List<String> got = new ArrayList<>(), not = new ArrayList<>(); for (long r : waits) (still.contains(r) ? not : got).add(q.gives.get(r));
        return name + " is done" + (got.isEmpty() ? "" : ", and what it gives is yours: " + String.join(", ", got)) + (not.isEmpty() ? "" : ". You didn't get: " + String.join(", ", not) + (not.contains(PICK) ? " (that's picked on the book's own screen, and you have none)" : "")) + ".";
    }

    /** One of his is done: only his own team's games are told so with nothing but its number. */
    static void heard(ClaudeEntity g, CustomPacketPayload m) {
        if (!m.type().id().getPath().contains("complet") || !Mind.on(g)) return; var v = List.copyOf(ClientEcho.values(m).values()); if (v.size() != 1) return;
        for (Pages.Page p : Pages.quests()) if (v.get(0).equals(p.quest().id()) && p.quest().mod().equals(m.type().id().getNamespace())) Mind.of(g).event("[game] Your quest \"" + p.title().replace("<", "&lt;").replace(">", "&gt;") + "\" is done" + (p.quest().gives().isEmpty() ? "." : ", to claim: " + String.join(", ", p.quest().gives().values()) + "."), false);
    }
}
