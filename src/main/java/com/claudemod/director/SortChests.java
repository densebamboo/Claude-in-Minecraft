package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.ChestBlock;

import java.util.*;

/**
 * "sort all my chests by type": their chests by them, a kind to each, the player's way (request bench 23 by chat 12-13: "sure, which
 * chests are yours?" with their three chests beside them, nothing sorted). The kinds (blocks, metals and gems, food, tools and gear,
 * the rest) go to the chests already holding most of each; he opens each in reach, takes out what isn't its kind, then puts each
 * kind into its chest, a click's pause a stack. Their chests (his own when they say "your").
 */
final class SortChests {
    private SortChests() {}
    private static final Map<UUID, Run> RUNS = new HashMap<>();
    private static final class Run { List<BlockPos> chests = new ArrayList<>(); Map<BlockPos, String> kind = new HashMap<>(); Map<Item, Integer> moved = new LinkedHashMap<>(); int phase, ix; }

    static String kind(ItemStack s) {
        Item it = s.getItem(); String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it).getPath();
        if (s.has(net.minecraft.core.component.DataComponents.FOOD)) return "food";
        if (s.isDamageableItem() || it instanceof TieredItem || it instanceof ArmorItem || it instanceof BowItem || it instanceof ShieldItem) return "tools and gear";
        if (id.endsWith("_ingot") || id.endsWith("_nugget") || id.startsWith("raw_") || Set.of("diamond", "emerald", "lapis_lazuli", "redstone", "coal", "charcoal", "quartz", "amethyst_shard").contains(id)) return "metals and gems";
        if (it instanceof BlockItem bi && bi.getBlock().defaultBlockState().isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) return "blocks";
        return "the rest";
    }

    static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!(g.level() instanceof ServerLevel level)) return null;
        Run r = RUNS.get(g.getUUID());
        if (r == null || !st.target().startsWith("@")) {
            r = new Run(); boolean his = st.target() != null && st.target().toLowerCase(Locale.ROOT).matches("(?s).*\\b(your|yours|his)\\b.*");
            BlockPos near = player != null && !"near_you".equals(st.where()) ? player.blockPosition() : g.blockPosition();
            for (BlockPos q : BlockPos.betweenClosed(near.offset(-10, -3, -10), near.offset(10, 3, 10))) { if (!(level.getBlockState(q).getBlock() instanceof ChestBlock) || !(level.getBlockEntity(q) instanceof Container)) continue;
                boolean mine = g.storageChests.contains(q) || g.myStations.contains(q); if (mine != his) continue; r.chests.add(q.immutable()); }
            if (r.chests.size() < 2) return "failed: " + (r.chests.isEmpty() ? "no chest of theirs by them" : "only one chest of theirs by them: nothing to sort between") + " (stand by them, or say where)";
            r.chests.sort(Comparator.comparingInt((BlockPos q) -> q.getX()).thenComparingInt(BlockPos::getZ).thenComparingInt(BlockPos::getY));
            Map<BlockPos, Map<String, Integer>> held = new HashMap<>(); Map<String, Integer> all = new HashMap<>();
            for (BlockPos c : r.chests) { Container box = (Container) level.getBlockEntity(c); Map<String, Integer> m = new HashMap<>(); for (int i = 0; i < box.getContainerSize(); i++) { ItemStack s = box.getItem(i); if (s.isEmpty()) continue; m.merge(kind(s), s.getCount(), Integer::sum); all.merge(kind(s), s.getCount(), Integer::sum); } held.put(c, m); }
            List<String> kinds = new ArrayList<>(all.keySet()); kinds.sort(Comparator.comparingInt((String k) -> -all.get(k)));
            Set<BlockPos> free = new LinkedHashSet<>(r.chests);
            for (String k : kinds) { if (free.isEmpty()) break; BlockPos best = null; int bn = -1; for (BlockPos c : free) { int n = held.get(c).getOrDefault(k, 0); if (n > bn) { bn = n; best = c; } } if (free.size() == 1 && kinds.indexOf(k) < kinds.size() - 1) { r.kind.put(best, "the rest"); free.remove(best); break; } r.kind.put(best, k); free.remove(best); }
            for (BlockPos c : free) r.kind.put(c, "the rest");
            RUNS.put(g.getUUID(), r);
            ClaudeMod.LOGGER.info("[Claude sort] their {} chest(s) by kind: {} (SortChests)", r.chests.size(), r.kind);
        }
        while (r.ix < r.chests.size()) {
            BlockPos c = r.chests.get(r.ix);
            if (!(level.getBlockEntity(c) instanceof Container box)) { r.ix++; continue; }
            if (g.getEyePosition().distanceToSqr(c.getCenter()) > 4.5 * 4.5) { BlockPos to = ClaudeLife.standNear(level, c.getCenter(), 2); g.tasks.add(new Task.GoTo(to != null ? to : c, to != null ? 0.8 : 2.5)); again(g, st); return "over to the chest at " + c.toShortString(); } // (to a spot beside it: a GoTo at the chest block itself ended at once 4.3 off and looped, request bench 23 scripted)
            String k = r.kind.get(c); int clicks = 0; g.getLookControl().setLookAt(c.getCenter()); g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (r.phase == 0) { // what isn't its kind, out
                for (int i = 0; i < box.getContainerSize(); i++) { ItemStack s = box.getItem(i); if (s.isEmpty() || kind(s).equals(k) || k.equals("the rest") && !r.kind.containsValue(kind(s))) continue;
                    Item it = s.getItem(); ItemStack copy = s.copy(); int before = copy.getCount(); g.getInventory().add(copy); int took = before - copy.getCount(); if (took <= 0) break; // (the item read before the move: an emptied stack reads as air)
                    s.shrink(took); if (s.isEmpty()) box.setItem(i, ItemStack.EMPTY); r.moved.merge(it, took, Integer::sum); clicks++; }
            } else { // its kind, in
                for (var e : new ArrayList<>(r.moved.entrySet())) { ItemStack probe = new ItemStack(e.getKey()); String pk = kind(probe); boolean here = pk.equals(k) || k.equals("the rest") && !r.kind.containsValue(pk); if (!here || e.getValue() <= 0) continue;
                    int left = e.getValue();
                    for (int i = 0; i < g.getInventory().getContainerSize() && left > 0; i++) { ItemStack s = g.getInventory().getItem(i); if (!s.is(e.getKey())) continue;
                        int put = putIn(box, s, Math.min(left, s.getCount())); left -= put; if (put > 0) clicks++; if (put == 0) break; }
                    r.moved.put(e.getKey(), left); }
            }
            box.setChanged(); g.tasks.add(new Task.Wait(4 + 3 * clicks, false)); r.ix++;
            ClaudeMod.LOGGER.info("[Claude sort] {} the chest at {} ({}): {} stack(s) (SortChests)", r.phase == 0 ? "took out of" : "put into", c.toShortString(), k, clicks);
            again(g, st); return (r.phase == 0 ? "taking out what isn't " : "putting in the ") + k + " at the chest at " + c.toShortString();
        }
        if (r.phase == 0) { r.phase = 1; r.ix = 0; again(g, st); return "everything out that was in the wrong chest: now each kind into its own"; }
        RUNS.remove(g.getUUID());
        List<String> where = new ArrayList<>(); for (BlockPos c : r.chests) where.add(r.kind.get(c) + " in the one at " + c.getX() + " " + c.getY() + " " + c.getZ());
        int stuck = 0; for (int v : r.moved.values()) stuck += v;
        String line = "sorted your " + r.chests.size() + " chests: " + String.join(", ", where) + (stuck > 0 ? " (" + stuck + " wouldn't fit: still on me)" : "");
        if (player != null) ClaudeChat.say(player, line, "sort_chests: done");
        return "done: " + line;
    }

    private static void again(ClaudeEntity g, Skills.Step st) { g.skillQueue.addFirst(new Skills.Step(st.skill(), "@sort", st.count(), st.where())); }

    /** Up to n of s into the box: onto stacks of it first, then empty slots; how many went in. */
    private static int putIn(Container box, ItemStack s, int n) {
        int put = 0;
        for (int i = 0; i < box.getContainerSize() && put < n; i++) { ItemStack b = box.getItem(i); if (b.isEmpty() || !ItemStack.isSameItemSameComponents(b, s)) continue; int room = Math.min(b.getMaxStackSize() - b.getCount(), n - put); if (room <= 0) continue; b.grow(room); s.shrink(room); put += room; }
        for (int i = 0; i < box.getContainerSize() && put < n; i++) { if (!box.getItem(i).isEmpty()) continue; int m = Math.min(s.getMaxStackSize(), n - put); box.setItem(i, s.split(m)); put += m; }
        return put;
    }
}
