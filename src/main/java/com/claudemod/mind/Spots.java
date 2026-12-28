package com.claudemod.mind;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.claudemod.director.Knowledge;
import com.claudemod.director.Shown;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;

/** The spots he has asked a look for. Whoever comes round the corner has before his eyes what he couldn't see from where he asked, and as he turns to go, that it still stands. (Main, 12-28 00:35: the end of a line of machines was out of his sight as he asked for it. Later he stood two blocks from it, emptied two boxes beside it, said that it ran and was home; it was stuffed, and nothing on the line moved) */
final class Spots {
    /** on: what lies on it, and how ("": nothing; null: he couldn't see it). still: the ticks of his sight of it since that changed. worked: his hand was at something beside it since he looked. */
    private static final class Spot { String on; int still; boolean worked; final int at; Spot(String on, int at) { this.on = on; this.at = at; } }
    private static final int MOST = 32, OLD = 20 * 600, STILL = 20 * 15, EVERY = 7; // (every: no part of a second, or what goes round once in one looks as if it stood)
    private final Map<GlobalPos, Spot> all = new LinkedHashMap<>();

    void looked(ClaudeEntity g, BlockPos q, boolean sees) {
        GlobalPos p = GlobalPos.of(g.level().dimension(), q); Spot s = all.get(p); if (s != null && (s.on != null || !sees)) return;
        String on = sees ? Shown.on(g.serverLevel(), q) : null; all.remove(p); if ("".equals(on)) return; all.put(p, new Spot(on, g.tickCount)); if (all.size() > MOST) all.remove(all.keySet().iterator().next());
    }
    /** A right-click of his there. */
    void worked(ClaudeEntity g, BlockPos at) { all.forEach((p, s) -> { if (p.dimension() == g.level().dimension() && p.pos().closerThan(at, 8)) s.worked = true; }); }

    void tick(Mind m) {
        ClaudeEntity g = m.g; if (g.tickCount % EVERY != 0 || all.isEmpty()) return; ServerLevel l = g.serverLevel(); List<BlockPos> come = new ArrayList<>();
        for (var i = all.entrySet().iterator(); i.hasNext(); ) {
            var e = i.next(); BlockPos q = e.getKey().pos(); Spot s = e.getValue(); boolean old = g.tickCount - s.at > OLD;
            if (e.getKey().dimension() != l.dimension() || !FarSight.there(l, q)) { if (old) i.remove(); continue; }
            if (s.on != null && !q.closerThan(g.blockPosition(), 16)) {
                if (s.worked || old) i.remove(); if (s.worked && s.still >= STILL && !s.on.isEmpty()) m.event("[body] As you go: on the " + Knowledge.id(l.getBlockState(q).getBlock()) + " at " + Job.xyz(q) + " nothing has moved in the last " + s.still / 20 + " s you had it in sight: " + String.join(", ", Shown.things(s.on)) + ".", false); continue;
            }
            if (!Perception.sees(l, g.getEyePosition(), q)) { if (s.on == null && old) i.remove(); continue; }
            if (s.on == null) { i.remove(); if (!Shown.of(g, l, q).isEmpty()) come.add(q); continue; } // (a plain block says nothing more than that he sees it)
            String on = Shown.on(l, q); if (on.equals(s.on)) s.still += EVERY; else { s.on = on; s.still = 0; }
        }
        for (BlockPos q : come) m.event("[body] In your sight now, what you asked for and couldn't see: " + Tools.look(m, Job.xyz(q)), false);
    }
}
