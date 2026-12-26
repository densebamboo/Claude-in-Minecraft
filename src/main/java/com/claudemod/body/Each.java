package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.Entity;

/** The same click on so many different ones of a kind, the nearest he hasn't tried yet first. One that doesn't take it (in love already, shorn already) is passed by and doesn't count; where none does and they only answer (a mod's cat that likes a pat), the answers count. */
final class Each implements Move {
    private final String kind, with; private final int want, times, hold; private final boolean crouch;
    private final Set<Entity> tried = new HashSet<>(); private int took, answered; private final Map<String, Integer> over = new java.util.TreeMap<>(); private Use use; private String last = ""; private Map<String, Integer> had;
    Each(String kind, int want, String with, boolean crouch, int times, int hold) { this.kind = kind; this.want = want; this.with = with; this.crouch = crouch; this.times = times; this.hold = hold; }

    @Override public String now() { return "going from one " + kind + " to the next, " + took + " of " + want + " took it so far" + (use == null ? "" : "; " + use.now()); }
    @Override public int got() { return took; }
    @Override public boolean shown(Entity e, String sign) { return use != null && use.shown(e, sign); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        if (had == null) had = Job.names(g);
        if (use == null) { boolean out = !tried.isEmpty() && with != null && !with.isEmpty() && Place.has(g).stream().noneMatch(s -> Stacks.is(s, with)); Entity e = enough() || out ? null : Hand.all(g, kind).stream().filter(x -> !tried.contains(x)).findFirst().orElse(null); if (e == null) return over(g, out); tried.add(e); use = new Use(null, e, with, crouch, times, hold); }
        End e = use.tick(g, k); if (e == null) return null; if (use.took()) took++; else { last = e.says(); if (use.answered()) answered++; } if (!use.drawn().isEmpty()) over.merge(use.drawn(), 1, Integer::sum); use = null; return null;
    }
    private boolean enough() { return (took > 0 ? took : answered) >= want; }
    private End over(ClaudeEntity g, boolean out) {
        String pack = Stacks.since(had, g); int no = tried.size() - took; if (took + answered == 0) return End.cant("none of the " + no + " " + kind + " you see took it: " + last);
        return End.done("right-clicked " + kind + ": " + (took == 0 ? answered + " different ones answered your click and none took it (" + last + ")" : took + " different ones took it" + (no > 0 ? ", " + no + " didn't (" + last + ")" : "")) + over.entrySet().stream().map(s -> "; " + s.getKey() + " over " + s.getValue()).collect(java.util.stream.Collectors.joining()) + (enough() ? "" : out ? "; you have no more " + with : "; you see no more of them you haven't tried") + (pack.isEmpty() ? "" : "; your pack: " + pack));
    }
}
