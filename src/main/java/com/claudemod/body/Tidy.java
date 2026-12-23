package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;

/** The blocks he set only to get somewhere, taken back: from the top down and the far end first, so he never cuts off his own way. */
final class Tidy implements Move {
    static final Act ACT = new Act("tidy", "Take back the blocks you set only to get somewhere, bridges and towers: from the top down, the end far from you first, so you stay on the side you're on.",
        "{\"type\":\"object\",\"properties\":{\"within\":{\"type\":\"integer\",\"description\":\"blocks from you; left out: 32\"}}}",
        (m, in) -> new Tidy(in.has("within") ? in.get("within").getAsInt() : 32));

    private final int within; private List<BlockPos> todo; private Move now; private boolean stays; private int back; private final Map<BlockPos, String> left = new LinkedHashMap<>();
    private Tidy(int within) { this.within = within; }

    @Override public String now() { return "taking back what you set on your way" + (now == null ? "" : ", " + now.now()); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        var set = Body.of(g).set; var l = g.level();
        if (todo == null) {
            set.entrySet().removeIf(e -> l.isLoaded(e.getKey()) && !l.getBlockState(e.getKey()).is(e.getValue()));
            todo = new ArrayList<>(set.keySet().stream().filter(p -> p.closerToCenterThan(g.position(), within)).sorted(Comparator.<BlockPos>comparingInt(p -> -p.getY()).thenComparingDouble(p -> -p.distToCenterSqr(g.position()))).toList());
            if (todo.isEmpty()) return End.done("nothing you set on your way stands within " + within + " blocks");
        }
        while (true) { // (the next one begins in the tick the last one ended)
            if (now != null) {
                End e = now.tick(g, k); if (e == null) return null;
                if (now instanceof Dig) { BlockPos p = todo.remove(0); stays = false; if (e.ok()) { back++; set.remove(p); } else left.put(p, e.says()); } else stays = !e.ok();
                now = null;
            }
            if (todo.isEmpty()) { String no = Collect.stays(g, left, s -> !s.isAir()); return no.isEmpty() ? End.done("you took back " + back) : End.cant("you took back " + back + no); }
            BlockPos at = todo.get(0); // (off it first, where there's a spot to do it from)
            now = Collect.on(g.position(), at) && !stays ? new Walk(() -> at, 4, v -> !Collect.on(v, at) && Dig.sight(g, v.add(0, g.getEyeHeight(), 0), at) != null, true, false) : new Dig(at, null, false);
        }
    }
}
