package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;

/** Fetching what lies on the ground, till none he has seen is left: what fell from him when he died first, then the nearest. */
final class PickUp implements Move {
    static final Act ACT = new Act("pick_up", "Fetch what lies on the ground in your sight.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"an item; left out: everything lying there, what isn't your own from your death only where you get on foot\"},\"count\":{\"type\":\"integer\",\"description\":\"enough of it; left out: all\"}," + Body.THEIRS + "}}",
        (m, in) -> { PickUp p = new PickUp(Tools.str(in, "what"), in.has("count") ? in.get("count").getAsInt() : Integer.MAX_VALUE, Body.theirs(in), false); p.look(m.g); return p; });

    private final String what; private final int count; private final boolean theirs, foot; private final Set<ItemEntity> want = new LinkedHashSet<>(), own = new java.util.HashSet<>(); private final List<String> left = new ArrayList<>(); private final Set<ItemEntity> no = new LinkedHashSet<>();
    /** What came out of a block he broke, and when: on his way to a thing that's no thing to fetch, or each one takes him to the next. (Death 58, 12-23: 14 nether bricks of his own digging in 56 s with 2 health, his armor beside him.) */
    private static final java.util.Map<ItemEntity, Integer> DUG = new java.util.WeakHashMap<>();
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockDropsEvent e) -> { if (e.getBreaker() instanceof ClaudeEntity g) e.getDrops().forEach(i -> DUG.put(i, g.tickCount)); });
        // (what falls from one he strikes down before his eyes he has seen, though he turns away the same tick)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> { if (e.getSource().getEntity() instanceof ClaudeEntity g && Perception.seesNow(g, e.getEntity())) e.getDrops().forEach(i -> Perception.shown(g, i)); }); }
    private int began = -1;
    private boolean one, got, failed; private ItemEntity now; private Walk walk; private int had = -1, by, air; /** Picked up by whom he's with: fetched too. */ private int handed;
    /** That one and no other. foot: nothing broken and nothing set down for it. */
    PickUp(ItemEntity i, boolean theirs, boolean foot) { this(Job.id(i.getItem().getItem()), Integer.MAX_VALUE, theirs, foot); one = true; want.add(i); }
    private PickUp(String what, int count, boolean theirs, boolean foot) { this.foot = foot; this.what = what; this.count = count; this.theirs = theirs; }

    @Override public String now() { return "picking up " + (now == null ? what.isEmpty() ? "what lies there" : what : say(now)); }
    @Override public End soon(ClaudeEntity g) { return want.stream().max(Comparator.comparingDouble(g::distanceToSqr)).map(i -> new End(!failed, "the last is " + say(i) + (left.isEmpty() ? "" : "; left lying: " + String.join("; ", left)))).orElse(null); }
    @Override public double left(ClaudeEntity g) { return want.stream().mapToDouble(g::distanceTo).max().orElse(0) * Way.RUN; }

    @Override public End tick(ClaudeEntity g, Keys k) {
        want.removeIf(i -> { if (i.isAlive()) return false; handed += Job.took(g, i); return true; }); if (now != null && !now.isAlive()) now = null;
        if (began < 0) began = g.tickCount; if (g.tickCount % 5 == 0 || now == null) look(g); if (had < 0) had = has(g);
        if (has(g) - had + handed >= count) return End.done("");
        if (now == null) { now = want.stream().min(Comparator.<ItemEntity, Boolean>comparing(i -> !own.contains(i)).thenComparingDouble(g::distanceToSqr)).orElse(null); walk = null; by = air = 0; got |= now != null; }
        if (now == null) return left.isEmpty() ? End.done(got ? "" : "you see no " + (what.isEmpty() ? "things" : what) + " lying about") : new End(!failed, "left lying: " + String.join("; ", left));
        String who = theirs ? null : Owners.whose(g, now); if (who != null) return leave(g, who + "'s");
        var inv = g.getInventory(); if (inv.getFreeSlot() < 0 && inv.getSlotWithRemainingSpace(now.getItem()) < 0) { if (one && !Tunnel.rubble(now.getItem())) Job.lies(g, now); return leave(g, "no room for it in your pack"); }
        ItemEntity i = now; if (g.getBoundingBox().inflate(1, 0.5, 1).intersects(i.getBoundingBox())) return ++by > 100 ? leave(g, "you stand by it and it doesn't come to you") : null; // (one just thrown takes two seconds: ItemEntity.pickupDelay)
        if (!i.onGround() && !i.isInWater() && !i.isInLava() && !i.isNoGravity() && ++air < 40) { walk = null; return null; } // (still in the air: he lets it come down, if it does: in a web, or at the edge of a block set on it, it hangs there)
        by = 0; if (walk == null) (walk = new Walk(i::blockPosition, 3, v -> g.getDimensions(Pose.STANDING).makeBoundingBox(v).inflate(0.9, 0.4, 0.9).intersects(i.getBoundingBox()), foot || loose(now), theirs).known(foot)).piece = one;
        End e = walk.tick(g, k); if (e == null) return null; walk = null; return e.ok() ? null : leave(g, e.says());
    }
    /** Neither named by him nor his own: not worth a block set or dug, and no failure if it stays there. (Death 58: bridges for a brick.) */
    private boolean loose(ItemEntity i) { return !one && what.isEmpty() && !own.contains(i); }
    private End leave(ClaudeEntity g, String why) { Body.why(g, say(now) + ", " + why, "left lying: {}, {} (PickUp.leave)", say(now), why); failed |= !loose(now); left.add(say(now) + ", " + why); no.add(now); want.remove(now); now = null; return null; }
    private void look(ClaudeEntity g) { if (!one) for (ItemEntity i : Perception.known(g, ItemEntity.class, i -> (what.isEmpty() || Dig.named(i.getItem(), what)) && !no.contains(i) && (began < 0 || DUG.getOrDefault(i, 0) < began))) { want.add(i); if (com.claudemod.director.ClaudeLife.ownDrop(g, i)) own.add(i); } }
    private int has(ClaudeEntity g) { int n = 0; for (int i = 0; i < g.getInventory().getContainerSize(); i++) { var t = g.getInventory().getItem(i); if (what.isEmpty() ? !t.isEmpty() : Dig.named(t, what)) n += t.getCount(); } return n; }
    private static String say(Entity e) { var t = ((ItemEntity) e).getItem(); return t.getCount() + " " + com.claudemod.director.Knowledge.id(t) + " at " + Job.xyz(e.blockPosition()); }
}
