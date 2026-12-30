package com.claudemod.entity.life;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * Where he has seen others walk. A way people take shows by their taking it, whatever it's paved with.
 * (Main, 12-28 14:18 and 12-29 19:22, "you did the same thing here again": twice a building of his stood on the way they walk to theirs, and nothing had told him; stage 3991)
 */
public final class Trod {
    private Trod() {}
    /** Twice through a cell within two minutes is once (somebody at work there goes to and fro); from three times on it's a way. */
    static final int GAP = 2400, WAY = 3, MOST = 8000;
    private static final class Step { String who; int n; long last; Step(String who, int n, long last) { this.who = who; this.n = n; this.last = last; } }
    private static final Map<UUID, LinkedHashMap<GlobalPos, Step>> ALL = new HashMap<>(); private static final Map<UUID, Map<UUID, GlobalPos>> LAST = new HashMap<>();
    private static LinkedHashMap<GlobalPos, Step> of(ClaudeEntity g) { return ALL.computeIfAbsent(g.getUUID(), k -> new LinkedHashMap<>()); }

    static void looks(ClaudeEntity g) {
        for (Player p : g.level().players()) { if (p == g || !p.onGround() || p.isPassenger()) continue; GlobalPos at = GlobalPos.of(g.level().dimension(), p.blockPosition()); var last = LAST.computeIfAbsent(g.getUUID(), k -> new HashMap<>());
            if (!at.equals(last.get(p.getUUID())) && Whereabouts.seesNow(g, p)) { last.put(p.getUUID(), at); steps(g, p.getGameProfile().getName(), at, Whereabouts.now(g)); } }
    }
    public static void steps(ClaudeEntity g, String who, GlobalPos at, long now) {
        var all = of(g); Step s = all.remove(at); if (s == null) s = new Step(who, 1, now); else if (now - s.last >= GAP) { s.n++; s.last = now; s.who = who; } all.put(at, s); // (the last walked stand at the end)
        if (all.size() > MOST) all.remove(all.keySet().iterator().next());
    }
    /** What of that, set down solid, would stand where they walk; "": none of it. */
    public static String blocks(ClaudeEntity g, Set<BlockPos> solid) {
        var all = of(g); List<BlockPos> on = new ArrayList<>(); Set<String> who = new LinkedHashSet<>(); int most = 0; long last = 0;
        for (BlockPos p : solid) for (BlockPos feet : List.of(p, p.below())) { Step s = all.get(GlobalPos.of(g.level().dimension(), feet)); if (s == null || s.n < WAY) continue; on.add(p); who.add(s.who); most = Math.max(most, s.n); last = Math.max(last, s.last); break; }
        if (on.isEmpty()) return ""; on.sort(Comparator.<BlockPos>comparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ).thenComparingInt(BlockPos::getY));
        return on.size() + " of its cells close a way " + String.join(" and ", who) + " walk" + (who.size() == 1 ? "s" : "") + ", between " + Job.xyz(on.getFirst()) + " and " + Job.xyz(on.getLast()) + ": up to " + most + " times that you saw, the last " + Whereabouts.ago(Whereabouts.now(g) - last) + ".";
    }

    static CompoundTag save(ClaudeEntity g) {
        Map<String, List<Map.Entry<GlobalPos, Step>>> by = new LinkedHashMap<>(); of(g).entrySet().stream().filter(e -> e.getValue().n > 1).forEach(e -> by.computeIfAbsent(e.getKey().dimension().location() + " " + e.getValue().who, k -> new ArrayList<>()).add(e));
        CompoundTag t = new CompoundTag(); by.forEach((k, l) -> { CompoundTag o = new CompoundTag(); o.putLongArray("at", l.stream().mapToLong(e -> e.getKey().pos().asLong()).toArray()); o.putIntArray("n", l.stream().mapToInt(e -> e.getValue().n).toArray()); o.putLongArray("last", l.stream().mapToLong(e -> e.getValue().last).toArray()); t.put(k, o); }); return t;
    }
    static void load(ClaudeEntity g, CompoundTag t) {
        var all = of(g); all.clear(); for (String k : t.getAllKeys()) { CompoundTag o = t.getCompound(k); int cut = k.indexOf(' '); var in = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(k.substring(0, cut))); long[] at = o.getLongArray("at"), last = o.getLongArray("last"); int[] n = o.getIntArray("n");
            for (int i = 0; i < at.length; i++) all.put(GlobalPos.of(in, BlockPos.of(at[i])), new Step(k.substring(cut + 1), n[i], last[i])); }
    }
}
