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
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"an item; left out: everything lying there, what isn't your own from your death only where you get on foot, or within 6 blocks of you\"},\"count\":{\"type\":\"integer\",\"description\":\"enough of it; left out: all\"},\"within\":{\"type\":\"number\",\"description\":\"blocks from you; left out: as far as you see\"}," + Order.SAYS + "}}",
        (m, in) -> { PickUp p = new PickUp(Tools.str(in, "what"), in.has("count") ? in.get("count").getAsInt() : Integer.MAX_VALUE, false); if (in.has("within")) p.within = in.get("within").getAsDouble(); p.from = p.within > 0 ? m.g.position() : p.what.isEmpty() ? m.g.getEyePosition() : null; p.look(m.g); return p; });

    private final String what; private final int count; private final boolean foot; private final Set<ItemEntity> want = new LinkedHashSet<>(), own = new java.util.HashSet<>(); private final List<String> left = new ArrayList<>(); private final Set<ItemEntity> no = new LinkedHashSet<>();
    /** What came out of a block he broke, and when: on his way to a thing that's no thing to fetch, or each one takes him to the next. (Death 58, 12-23: 14 nether bricks of his own digging in 56 s with 2 health, his armor beside him.) */
    private static final java.util.Map<ItemEntity, Integer> DUG = new java.util.WeakHashMap<>();
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockDropsEvent e) -> { if (e.getBreaker() instanceof ClaudeEntity g) { e.getDrops().forEach(i -> DUG.put(i, g.tickCount)); var l = e.getDrops().stream().filter(i -> !Tunnel.rubble(i.getItem())).toList(); if (!l.isEmpty()) Job.left(g, "what you dug", l); } });
        // (what falls from one he strikes down before his eyes he has seen, though he turns away the same tick)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> { if (e.getSource().getEntity() instanceof ClaudeEntity g && Perception.seesNow(g, e.getEntity())) { e.getDrops().forEach(i -> Perception.shown(g, i)); Job.left(g, "the " + e.getEntity().getType().getDescription().getString(), e.getDrops()); } }); }
    /** Where he called it, and how far he said; 0: he didn't. */ private net.minecraft.world.phys.Vec3 from; private double within;
    /** As far as he said. With no name and no number: what he sees from there, whichever way he turns, what lies by him and what's his own from his death. (main, 12-26 09:38: 100 blocks for one cobblestone he knew of; stage 3503) */
    private boolean near(ClaudeEntity g, ItemEntity i) { return from == null || i.position().closerThan(from, within > 0 ? within : 6) || within <= 0 && (com.claudemod.director.ClaudeLife.ownDrop(g, i) || Perception.sees(g, g.serverLevel(), i, from, null, null, null)); }
    /** What of it lies beyond that: it stays. */
    private String far(ClaudeEntity g) {
        if (from == null) return ""; var l = Perception.known(g, ItemEntity.class, i -> named(g, i) && !near(g, i));
        return l.isEmpty() ? "" : l.size() + (l.size() == 1 ? " lies" : " lie") + (within > 0 ? " farther off" : " out of sight from where you began") + ", the nearest " + say(l.getFirst());
    }
    private boolean named(ClaudeEntity g, ItemEntity i) { return what.isEmpty() ? !Body.order(g).off(i.getItem()) : Dig.named(i.getItem(), what); }
    private int began = -1;
    private boolean one, got, failed; private ItemEntity now; private Walk walk; private int had = -1, by, air; /** Picked up by whom he's with: fetched too. */ private int handed;
    /** That one and no other. foot: nothing broken and nothing set down for it. */
    PickUp(ItemEntity i, boolean foot) { this(Job.id(i.getItem().getItem()), Integer.MAX_VALUE, foot); one = true; want.add(i); }
    private PickUp(String what, int count, boolean foot) { this.foot = foot; this.what = what; this.count = count; }

    @Override public boolean fetches(net.minecraft.world.item.ItemStack t) { return !what.isEmpty() && Dig.named(t, what); }
    @Override public String now() { return "picking up " + (now == null ? what.isEmpty() ? "what lies there" : what : say(now)); }
    @Override public End soon(ClaudeEntity g) { return want.stream().max(Comparator.comparingDouble(g::distanceToSqr)).map(i -> new End(!failed, want.size() + " still lying, the last is " + say(i) + (left.isEmpty() ? "" : "; left lying: " + String.join("; ", left)))).orElse(null); }
    @Override public double left(ClaudeEntity g) { return want.stream().mapToDouble(g::distanceTo).max().orElse(0) * Way.RUN; }

    @Override public End tick(ClaudeEntity g, Keys k) {
        touched(g); want.removeIf(i -> { if (i.isAlive()) return within > 0 && !near(g, i); handed += Job.took(g, i); String no = lost(g, i); if (no != null) { left.add(say(i) + ", " + no); failed |= !loose(i); } return true; }); if (now != null && !want.contains(now)) now = null;
        if (began < 0) began = g.tickCount; if (g.tickCount % 5 == 0 || now == null) look(g); if (had < 0) had = has(g);
        if (has(g) - had + handed >= count) return End.done(elsewhere());
        if (now == null) { now = want.stream().min(Comparator.<ItemEntity, Boolean>comparing(i -> !own.contains(i)).thenComparingDouble(g::distanceToSqr)).orElse(null); walk = null; by = air = 0; got |= now != null; }
        if (now == null) { String far = far(g); if (!got && left.isEmpty()) return End.done("you see no " + (what.isEmpty() ? "things" : what) + " lying about" + (far.isEmpty() ? others(g) : (within > 0 ? " that near: " : ": ") + far)); return new End(!failed, String.join("; ", java.util.stream.Stream.of(elsewhere(), left.isEmpty() ? "" : "left lying: " + String.join("; ", left), far).filter(s -> !s.isEmpty()).toList())); }
        String who = Body.order(g).theirs ? null : Owners.whose(g, now); if (who != null) return leave(g, who + "'s");
        var inv = g.getInventory(); if (inv.getFreeSlot() < 0 && inv.getSlotWithRemainingSpace(now.getItem()) < 0) { if (one && !Tunnel.rubble(now.getItem())) Job.lies(g, now, goes(now)); return leave(g, "no room for it in your pack" + goes(now) + again()); }
        ItemEntity i = now; if (g.getBoundingBox().inflate(1, 0.5, 1).intersects(i.getBoundingBox())) return ++by > 100 ? leave(g, "you stand by it and it doesn't come to you") : null; // (one just thrown takes two seconds: ItemEntity.pickupDelay)
        if (!i.onGround() && !i.isInWater() && !i.isInLava() && !i.isNoGravity() && ++air < 40) { walk = null; return null; } // (still in the air: he lets it come down, if it does: in a web, or at the edge of a block set on it, it hangs there)
        by = 0; if (walk == null) (walk = new Walk(i::blockPosition, 3, v -> g.getDimensions(Pose.STANDING).makeBoundingBox(v).inflate(0.9, 0.4, 0.9).intersects(i.getBoundingBox()), foot || loose(now) && g.distanceTo(now) > 6 /* (what he has just broken lies within reach of his hands) */).known(foot)).piece = one;
        if (within > 0) walk.most = 200 + 4 * within * Way.RUN; End e = walk.tick(g, k); if (e == null) return null; walk = null; return e.ok() ? null : leave(g, e.says());
    }
    /** What became of one that lay there and is gone; null: somebody has it, or it went in with the one beside it (an empty stack). */
    static String lost(ClaudeEntity g, ItemEntity i) { return Job.taken(g, i) || i.getItem().isEmpty() ? null : (i.isInLava() || i.isOnFire()) && Perception.seesNow(g, i) ? "it burned up" : "it's gone, and you saw nobody pick it up"; }
    /** Neither named by him nor his own: some way off not worth a block set or dug, and no failure if it stays there. (Death 58: bridges for a brick.) */
    private boolean loose(ItemEntity i) { return !one && what.isEmpty() && !own.contains(i); }
    /** What lies near him that he threw there himself, as he saw it first. */ private final java.util.Map<ItemEntity, net.minecraft.world.item.ItemStack> mine = new java.util.LinkedHashMap<>();
    /** What of it is in his pack again. */
    private String again() {
        var n = new java.util.TreeMap<String, Integer>(); mine.forEach((i, was) -> n.merge(com.claudemod.director.Knowledge.id(was), was.getCount() - (i.isAlive() ? i.getItem().getCount() : 0), Integer::sum)); n.values().removeIf(x -> x <= 0);
        return n.isEmpty() ? "" : ": the " + String.join(", ", n.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) + " you threw lay by it and went back into your pack on your way there";
    }
    /** What lay in his reach a tick ago, and what was in his pack then. */ private final java.util.Map<ItemEntity, net.minecraft.world.item.ItemStack> close = new java.util.HashMap<>(); private java.util.Map<net.minecraft.world.item.Item, Integer> held = java.util.Map.of();
    /** What went as he touched it and didn't come into his pack: a mod's purse, a bag that takes things in. */ private final java.util.Map<String, Integer> off = new java.util.TreeMap<>();
    private void touched(ClaudeEntity g) {
        var in = Job.pack(g); var went = new java.util.HashMap<net.minecraft.world.item.Item, Integer>(); close.forEach((i, was) -> went.merge(was.getItem(), was.getCount() - (i.isAlive() ? i.getItem().getCount() : 0), Integer::sum));
        went.forEach((t, n) -> { int not = n - Math.max(0, in.getOrDefault(t, 0) - held.getOrDefault(t, 0)); if (not <= 0) return; off.merge(Job.id(t), not, Integer::sum); if (what.isEmpty() || Dig.named(new net.minecraft.world.item.ItemStack(t), what)) handed += not; });
        held = in; close.clear(); for (ItemEntity i : g.level().getEntitiesOfClass(ItemEntity.class, g.getBoundingBox().inflate(2, 1, 2), i -> !i.isInLava() && !i.isOnFire() && g.level().players().stream().noneMatch(p -> p != g && p.getBoundingBox().inflate(2, 1, 2).intersects(i.getBoundingBox())))) { close.put(i, i.getItem().copy()); if (!what.isEmpty() && i != now && i.getOwner() == g) mine.putIfAbsent(i, i.getItem().copy()); }
    }
    private String elsewhere() { return off.isEmpty() ? "" : "picked up " + String.join(", ", off.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) + "; it isn't in your pack, something else took it in"; }
    /** How long it still lies there, of what he dug out himself: he saw it drop. */
    private static String goes(ItemEntity i) { int s = (i.lifespan - i.getAge()) / 20; return !DUG.containsKey(i) || i.getAge() < 0 ? "" : ", gone in " + (s < 60 ? "" : s / 60 + " min ") + s % 60 + " s"; }
    private End leave(ClaudeEntity g, String why) { Body.why(g, say(now) + ", " + why, "left lying: {}, {} (PickUp.leave)", say(now), why); failed |= !loose(now); left.add(say(now) + ", " + why); no.add(now); want.remove(now); now = null; return null; }
    private void look(ClaudeEntity g) { if (!one) for (ItemEntity i : Perception.known(g, ItemEntity.class, i -> named(g, i) && near(g, i) && !no.contains(i) && (began < 0 || DUG.getOrDefault(i, 0) < began))) { want.add(i); if (com.claudemod.director.ClaudeLife.ownDrop(g, i)) own.add(i); } }
    /** What does lie there, the nearest of each kind. (Main, 12-25 03:04: this pack's uranium ore gives another mod's raw uranium; he asked by the name he knew, saw "no" and took it for broken for nothing) */
    private static String others(ClaudeEntity g) { var ids = new java.util.HashSet<String>(); String s = String.join(", ", Perception.known(g, ItemEntity.class, i -> true).stream().sorted(Comparator.comparingDouble(g::distanceToSqr)).filter(i -> ids.add(com.claudemod.director.Knowledge.id(i.getItem()))).limit(4).map(PickUp::say).toList()); return s.isEmpty() ? "" : ", but " + s; }
    private int has(ClaudeEntity g) { int n = 0; for (int i = 0; i < g.getInventory().getContainerSize(); i++) { var t = g.getInventory().getItem(i); if (what.isEmpty() ? !t.isEmpty() : Dig.named(t, what)) n += t.getCount(); } return n; }
    private static String say(Entity e) { var t = ((ItemEntity) e).getItem(); return t.getCount() + " " + com.claudemod.director.Knowledge.id(t) + " at " + Job.xyz(e.blockPosition()); }
}
