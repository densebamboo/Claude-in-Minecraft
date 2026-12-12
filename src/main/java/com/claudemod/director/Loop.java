package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * until <what shows>: <step>; <step>; ...: his plan's loop. The steps run in order, round after round, and it stops the moment the
 * words show in a step's result or in the window open in front of him (count = the most minutes it may run: a plan's count stops at 64, and a re-roll for one book is hundreds of rounds). What shows may be one of several
 * ("mending | sharpness 5"). A step that fails ends it like any failed step of a plan. For the things a player does again and again
 * till the game gives what he's after: a villager's trades re-rolled, a fishing rod cast for one catch, an enchanting table's
 * options. Before this each try cost a planner round (the user 12-11: a trading room with named trades; request bench 10, 15).
 */
public final class Loop {
    private Loop() {}
    private static final class St { String text; List<String> any = new ArrayList<>(); List<Skills.Step> body = new ArrayList<>(); int i, round = 1, mins, mark, t0; }
    private static final java.util.WeakHashMap<ClaudeEntity, St> STATES = new java.util.WeakHashMap<>();
    public static boolean running(ClaudeEntity g) { return STATES.containsKey(g); }

    public static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        String t = st.target() == null ? "" : st.target().trim();
        St s = STATES.get(g);
        if (t.startsWith("@")) { // back after one of its steps
            if (s == null) return Hands.refuse("until", "until", "no loop of mine is running (plan it again: until <what shows>: <step>; <step>)");
            String got = shows(g, s, true);
            if (got != null) return end(g, s, got);
            if (++s.i >= s.body.size()) { s.i = 0;
                s.round++;
                if (g.tickCount - s.t0 > 20 * 60 * s.mins) { STATES.remove(g); ClaudeMod.LOGGER.info("[Claude loop] until {}: {} rounds in {} min and it never showed: ended (Loop.step)", s.text, s.round - 1, s.mins); return "failed: until " + s.text + ": " + (s.round - 1) + " rounds in " + s.mins + " min and it never showed (the last: " + g.lastSkillLine + "); the same step again goes on with it"; }
                while (g.commandResults.size() > s.mark) g.commandResults.remove(g.commandResults.size() - 1); // (their order's results keep the round in hand, not every round before it)
                if (s.round % 10 == 0) ClaudeMod.LOGGER.info("[Claude loop] until {}: round {}, {} s in of up to {} min (Loop.step)", s.text, s.round, (g.tickCount - s.t0) / 20, s.mins); }
        } else {
            int c = t.indexOf(':');
            if (c <= 0 || c == t.length() - 1) return Hands.refuse("until", "until " + t, "until takes what must show, a colon, then the steps: until mending: use_on 4 64 2 lectern; wait 4; use_entity villager; gui close; dig_at 4 65 2");
            s = new St(); s.text = t.substring(0, c).trim(); s.mins = st.count() <= 1 ? 10 : st.count(); s.t0 = g.tickCount; s.mark = g.commandResults.size();
            for (String a : s.text.toLowerCase().split("\\s*(\\||\\bor\\b)\\s*")) if (!a.isBlank()) s.any.add(a.replace('_', ' ').trim());
            for (String part : t.substring(c + 1).split(";")) { String p = part.trim(); if (p.isEmpty()) continue;
                int n = 1; var m = java.util.regex.Pattern.compile("^(.*?)\\s+x(\\d+)$").matcher(p); if (m.matches()) { p = m.group(1).trim(); n = Integer.parseInt(m.group(2)); }
                int sp = p.indexOf(' '); String skill = (sp < 0 ? p : p.substring(0, sp)).toLowerCase(), target = sp < 0 ? "" : p.substring(sp + 1).trim();
                if (skill.equals("until")) return Hands.refuse("until", "until " + t, "a loop inside a loop: one until at a time");
                if (skill.equals("wait") && target.matches("\\d+")) { n = Integer.parseInt(target); target = ""; } // ("wait 4": its seconds are its count)
                s.body.add(new Skills.Step(skill, target, n, st.where())); }
            if (s.any.isEmpty() || s.body.isEmpty()) return Hands.refuse("until", "until " + t, "nothing to look for, or no steps after the colon");
            String got = shows(g, s, false);
            if (got != null) { ClaudeMod.LOGGER.info("[Claude loop] until {}: it shows already, no step run: {} (Loop.step)", s.text, got); return "\"" + s.text + "\" shows already, nothing to do: " + got; }
            STATES.put(g, s);
            ClaudeMod.LOGGER.info("[Claude loop] until {}: {} step(s) a round, for up to {} min: {} (Loop.step)", s.text, s.body.size(), s.mins, s.body);
        }
        Skills.Step next = s.body.get(s.i);
        g.skillQueue.addFirst(new Skills.Step("until", "@" + s.text, st.count(), st.where())); g.skillQueue.addFirst(next);
        return "round " + s.round + " (" + (g.tickCount - s.t0) / 1200 + " of up to " + s.mins + " min), step " + (s.i + 1) + " of " + s.body.size() + ": " + next.skill() + (next.target().isBlank() ? "" : " " + next.target());
    }

    /** What he looks for, where it shows: the step just run (its result line) or the window open now; null while it doesn't. */
    private static String shows(ClaudeEntity g, St s, boolean line) {
        String win = Hands.windowOpen(g) ? Hands.describe(g) : "", last = line && g.lastSkillLine != null && g.lastSkillLine.contains(" -> ") ? g.lastSkillLine.substring(g.lastSkillLine.indexOf(" -> ") + 4) : ""; // (the result, not the step's own words: "place_at 4 64 2 lectern" shows no lectern)
        for (String src : new String[] {win, last}) { String low = src.toLowerCase().replace('_', ' ');
            for (String a : s.any) { int at = low.indexOf(a);
                var plus = java.util.regex.Pattern.compile("^(\\d+)\\+ (.+)$").matcher(a); // ("20+ cow": that many or more of it counted; "20 cow" never showed in "21 cow about", bench 20)
                if (plus.matches()) { at = -1; var num = java.util.regex.Pattern.compile("(\\d+) " + java.util.regex.Pattern.quote(plus.group(2))).matcher(low);
                    while (num.find()) if (Long.parseLong(num.group(1)) >= Long.parseLong(plus.group(1))) { at = num.start(); a = num.group(); break; } }
                if (at < 0) continue;
                return "\"" + a + "\" in " + (src == win ? "the window: " : "the step's result: ") + "..." + src.substring(Math.max(0, at - 60), Math.min(src.length(), at + a.length() + 40)) + "..."; } }
        return null;
    }

    private static String end(ClaudeEntity g, St s, String got) {
        STATES.remove(g);
        ClaudeMod.LOGGER.info("[Claude loop] until {}: it shows in round {} ({} s): {}; stopped there, {} step(s) of the round not run (Loop.step)", s.text, s.round, (g.tickCount - s.t0) / 20, got, s.body.size() - 1 - s.i);
        return "it shows, in round " + s.round + " (" + (g.tickCount - s.t0) / 20 + " s): " + got + "; stopped right there (the rest of the round not run" + (Hands.windowOpen(g) ? ", the window still open" : "") + ")";
    }
}
