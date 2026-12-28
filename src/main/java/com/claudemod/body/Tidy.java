package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Harm;
import com.claudemod.mind.Job;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;

/** The blocks he set only to get somewhere, taken back: from ground that's none of them, and what's furthest along them first, so he never cuts off his own way. */
final class Tidy implements Move {
    static final Act ACT = new Act("tidy", "Take back the blocks you set only to get somewhere, bridges and towers: one after the other, each from the end far from you, so you stay on the side you're on; from a bridge you go to its nearest solid side first.",
        "{\"type\":\"object\",\"properties\":{\"within\":{\"type\":\"integer\",\"description\":\"blocks from you; left out: 32\"}," + Order.SAYS + "}}",
        (m, in) -> { double r = in.has("within") ? in.get("within").getAsDouble() : 32; return new Tidy(p -> p.closerToCenterThan(m.g.position(), r)); });

    private final Predicate<BlockPos> which; private List<BlockPos> todo; private Move now, off; private boolean sorted; private int back; private final Map<BlockPos, String> left = new LinkedHashMap<>(); private final List<ItemEntity> fell = new ArrayList<>();
    /** down: from up on what he built he comes down with them, by the last tower he set: taken from up there, its foot was out of his reach and he had cut off his own way down (stage 3175). */
    private boolean down;
    /** 0: on foot. 1: what he doesn't get to so, with his hands, if he hasn't said on foot. 2: what he set for that, down with it. (12-26: three times "no way there on foot", and `dig` at the same spots did it, with 3 to 5 new blocks of his left standing each time) */
    private int round;
    Tidy(Predicate<BlockPos> which) { this(which, false); }
    Tidy(Predicate<BlockPos> which, boolean down) { this.which = which; this.down = down; }

    @Override public String now() { return "taking back what you set on your way" + (now == null ? "" : ", " + now.now()); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        var set = Body.of(g).set; var l = g.serverLevel();
        if (todo == null) {
            set.entrySet().removeIf(e -> FarSight.there(l, e.getKey().getX() >> 4, e.getKey().getZ() >> 4) && !l.getBlockState(e.getKey()).is(e.getValue()));
            todo = new ArrayList<>(set.keySet().stream().filter(p -> which.test(p) && !left.containsKey(p)).toList());
            if (todo.isEmpty()) return end(g);
            down &= g.getY() - todo.stream().mapToInt(BlockPos::getY).min().orElse(0) > 2 && todo.stream().anyMatch(p -> shallow(g, p)); var by = todo.stream().filter(p -> !down || shallow(g, p)).toList(); /* (down: only one with ground or his own next right under it; out on the free end of a plank he'd dig the tower away behind him) */
            BlockPos at = down ? by.stream().max(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparingDouble(p -> -p.distToCenterSqr(g.position()))).orElseThrow() : g.blockPosition();
            if (by.stream().anyMatch(p -> Collect.on(g, p)) != down) off = new Walk(() -> at, 64, v -> by.stream().anyMatch(p -> Collect.on(v, p)) == down, true).known(true); // (death 39: at the open end of his bridge he took it from the solid side to his own feet, 12 down)
        }
        if (off != null) { if (off.tick(g, k) == null) return null; off = null; }
        if (!sorted) { sorted = true; todo = along(g, todo, down); }
        for (long since = System.nanoTime(); ; ) { if (late(since)) return null; // (the next one begins in the tick the last one ended)
            if (now != null) {
                End e = now.tick(g, k); if (e == null) return null;
                if (now instanceof Dig d) { BlockPos p = todo.remove(0); if (e.ok()) { back++; set.remove(p); fell.addAll(d.drops(g)); } else left.put(p, e.says()); }
                now = null;
            }
            if (!todo.isEmpty()) { var way = way(set.keySet(), todo.get(0)); String theirs = theirs(g, way); if (theirs != null) { todo.removeIf(p -> way.contains(p) && left.put(p, theirs) == null); continue; } }
            if (!todo.isEmpty()) { now = new Dig(todo.get(0), round != 1).careful(); continue; }
            fell.removeIf(i -> !i.isAlive() || i.distanceTo(g) > 8); // (what fell into a gorge stays there)
            if (fell.stream().anyMatch(i -> !i.onGround() && !i.isInWater())) return null; // (still falling)
            if (!fell.isEmpty()) { now = new PickUp(fell.remove(0), true); continue; }
            if (round == 0 && !left.isEmpty() && !Body.order(g).foot) { round = 1; todo.addAll(left.keySet().stream().filter(p -> net.minecraft.core.Direction.stream().anyMatch(d -> !l.getBlockState(p.relative(d)).isCollisionShapeFullBlock(l, p.relative(d)))).toList()); left.keySet().removeAll(todo); continue; } // (shut in all round it's ground by now: he dug up the grass beside his frame for the one dirt under its corner, and left two holes)
            if (round == 1) { round = 2; todo = null; down = true; sorted = false; return null; }
            return end(g);
        }
    }
    /** All of his that hangs together with that block. */
    private static java.util.Set<BlockPos> way(java.util.Set<BlockPos> set, BlockPos from) {
        var way = new LinkedHashSet<>(List.of(from)); for (var next = new java.util.ArrayDeque<>(way); !next.isEmpty(); ) { BlockPos p = next.poll(); for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) if (set.contains(q) && way.add(q.immutable())) next.add(q.immutable()); }
        return way;
    }
    /** Why a way of his over a fall that hurts stays whole: somebody is on it, or gets to where he is only by it. Else null. shortcut: another way round isn't looked for; look for one when he leaves bridges standing that nobody needs. */
    private String theirs(ClaudeEntity g, java.util.Set<BlockPos> way) {
        var l = g.level(); int low = way.stream().mapToInt(BlockPos::getY).min().orElse(0); BlockPos his = null; Boolean deep = null;
        for (var e : l.players()) {
            if (!Harm.falls(g, e) || !e.closerThan(g, 64)) continue; BlockPos near = near(way, e); if (!near.closerToCenterThan(e.position(), 32)) continue; if (his == null) his = near(way, g);
            boolean on = way.stream().anyMatch(p -> Harm.over(e, p, 0)), far = near.distManhattan(his) > 3 || down && near.getY() - low > 3; if (!on && !far) continue;
            if (deep == null) deep = far && Math.abs(near.getY() - his.getY()) > 3 || way.stream().anyMatch(p -> Harm.deep(l, p)); if (deep) return !Harm.knows(g, e) ? "it can't go just now" : e.getName().getString() + (on ? " is on it" : " would be cut off without it");
        }
        return null;
    }
    private static BlockPos near(java.util.Set<BlockPos> way, net.minecraft.world.entity.Entity e) { return way.stream().min(Comparator.comparingDouble(p -> p.distToCenterSqr(e.position()))).orElseThrow(); }
    private End end(ClaudeEntity g) { String no = Collect.stays(g, left, s -> !s.isAir()); return !no.isEmpty() ? End.cant("you took back " + back + no) : End.done(back == 0 ? "nothing you set on your way stands there" : "you took back " + back); }
    /** One bridge or tower after the other, the far ones first (down: the one he's on), and in each the column that's most steps along it from him, from its top down; on it still, with no way off, all of it from the top down. (By the crow a bend was further off than the open end: he took it first, out on that end, and stood on one block 39 over the ground; dragon run 12-24, 03:13:55, stage 3213) */
    private static List<BlockPos> along(ClaudeEntity g, List<BlockPos> all, boolean down) {
        var rest = new LinkedHashSet<>(all.stream().sorted(Comparator.comparingDouble(p -> p.distToCenterSqr(g.position()))).toList()); var out = new ArrayList<BlockPos>();
        while (!rest.isEmpty()) {
            var one = new ArrayList<>(List.of(rest.iterator().next())); rest.remove(one.get(0));
            for (int i = 0; i < one.size(); i++) for (BlockPos q : BlockPos.betweenClosed(one.get(i).offset(-1, -1, -1), one.get(i).offset(1, 1, 1))) if (rest.remove(q)) one.add(q.immutable());
            var steps = new HashMap<BlockPos, Integer>(); for (BlockPos p : one) steps.putIfAbsent(p.atY(0), steps.size());
            var end = Comparator.<BlockPos>comparingInt(p -> -steps.get(p.atY(0))); var top = Comparator.<BlockPos>comparingInt(p -> -p.getY());
            one.sort(one.stream().anyMatch(p -> Collect.on(g, p)) ? top.thenComparing(end) : end.thenComparing(top)); out.addAll(down ? out.size() : 0, one);
        }
        return out;
    }
    /** What lies under it, for all he has seen. */
    static String deep(ClaudeEntity g, BlockPos at) { int n = 1; while (Way.seen(g, at.below(n)) && g.level().getBlockState(at.below(n)).isAir()) n++; return Way.seen(g, at.below(n)) ? n + " deep, onto " + Way.name(g.level().getBlockState(at.below(n))) : "farther than you've seen"; }
    /** With it gone he goes down deep, for all he knows: he has seen what's under it, or he set it there himself, over something he never looked at. (Under rock he hasn't looked under lies more rock.) */
    static boolean drops(ClaudeEntity g, BlockPos at) { return !shallow(g, at) && (Way.seen(g, at.below()) || Body.sets(g, at) || Body.of(g).seen.mine(at)); }
    /** Ground right under that block, or water, and he has seen it: down with it he comes to no harm. (A tower: the next of its own.) */
    static boolean shallow(ClaudeEntity g, BlockPos at) {
        for (int n = 1; n <= g.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); n++) { if (!Way.seen(g, at.below(n))) return false; var s = g.level().getBlockState(at.below(n)); if (!s.getFluidState().isEmpty()) return s.getFluidState().is(FluidTags.WATER); if (!s.getCollisionShape(g.level(), at.below(n)).isEmpty()) return true; }
        return false;
    }
}
