package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * How he wants it done, as he said it with the call: the same words for every tool. It stays with the move that call made, and whoever picks a tool, a block or a way for that move asks here (Body.order).
 * So a job has nothing to hand on, and nothing it could forget. What his body does by itself goes by none of his words.
 */
final class Order {
    /** No call of his: a look, going along with someone. */ static final Order NONE = new Order(null, false);
    /** The block that shuts him off from the air: whose it is he asks nobody. */ static final Order BODY = new Order(null, true);
    /** Of the way there: every tool that may dig and bridge on it. */
    static final String WAY = "\"on_foot\":{\"type\":\"boolean\",\"description\":\"true: on your way break nothing and set nothing down\"},"
        + "\"hands_off\":{\"type\":\"array\",\"items\":{\"type\":\"string\"},\"description\":\"things by name or #tag that are neither broken for this, nor used up, nor fetched, like torch or oak_planks; air: what's open stays open\"}";
    static final String SAYS = "\"with\":{\"type\":\"string\",\"description\":\"dig with this only, on the way too; \\\"\\\": your bare hand\"}," + WAY + "," + Body.THEIRS;

    /** What he digs with; null: he hasn't said. */ final String with; final boolean foot, theirs;
    private final List<String> off = new ArrayList<>(); private final List<Predicate<BlockState>> kinds = new ArrayList<>(); private final Map<Object, Boolean> asked = new HashMap<>();
    private Order(String with, boolean theirs) { this.with = with; foot = false; this.theirs = theirs; }
    /** a: with another word of the same name (what to `fight` with) it says nothing here. */
    Order(ClaudeEntity g, Act a, JsonObject in) {
        boolean all = a.input().contains(SAYS), way = a.input().contains(WAY); theirs = Body.theirs(in); with = all && in.has("with") && in.get("with").isJsonPrimitive() ? in.get("with").getAsString() : null; foot = way && in.has("on_foot") && in.get("on_foot").getAsBoolean();
        if (!way || !in.has("hands_off")) return; JsonArray l = new JsonArray(); if (in.get("hands_off").isJsonArray()) l = in.getAsJsonArray("hands_off"); else l.add(in.get("hands_off"));
        for (var e : l) { String n = e.getAsString(); off.add(n); try { kinds.add(Collect.kind(n)); } catch (CommandSyntaxException x) { if (Stacks.called(n).isEmpty() && Place.slot(g, t -> Stacks.is(t, n)) < 0) throw new IllegalArgumentException("`hands_off` takes things by name, and nothing is called " + n + "."); } } // (a pickaxe is no block)
    }
    boolean off(BlockState s) { return !off.isEmpty() && asked.computeIfAbsent(s, x -> kinds.stream().anyMatch(k -> k.test(s)) || off.stream().anyMatch(n -> Stacks.is(new ItemStack(s.getBlock()), n))); }
    boolean off(ItemStack t) { return !off.isEmpty() && !t.isEmpty() && (off.stream().anyMatch(n -> Stacks.is(t, n)) || t.getItem() instanceof BlockItem b && asked.computeIfAbsent(b, x -> kinds.stream().anyMatch(k -> k.test(b.getBlock().defaultBlockState())))); }

    /** What his body took to dig with, each kind once a job, when he hasn't said: he hears it now only if another on him gets that block too and it's more than 5 s of work, else with the next thing. */
    private int busy;
    /** Which block of a ship a cell in it means, by how they lay when he said it; null: nobody named one. */ java.util.function.BiPredicate<BlockPos, BlockPos> meant;
    /** The job's own word on top of his: what it can't do without; null: nothing. It only ever narrows his. */ Predicate<BlockPos> keeps;
    /** What the job sets again by itself when he goes through it: a cell of the design he's building. null: nothing. */ Predicate<BlockPos> sets;
    void digs(ClaudeEntity g, BlockState s) {
        Job j = Job.on(g); if (this == NONE || this == BODY || with != null || j == null) return; ItemStack t = Dig.best(g, s); if (!t.isDamageableItem() || j.dug.contains(t.getItem())) return; double left = Body.of(g).left(); if (left < 0 ? ++busy < 60 : left < 100) return; j.dug.add(t.getItem());
        String also = Place.has(g).stream().filter(o -> o.isDamageableItem() && !o.is(t.getItem()) && o.getDestroySpeed(s) > 1 && Dig.gets(s, o) && !off(o) && !Body.of(g).reflex.spares(o)).map(o -> Job.id(o.getItem())).distinct().collect(Collectors.joining(" and your "));
        Body.tell(g, "You dig " + Way.name(s) + " with your " + uses(t) + (also.isEmpty() ? "" : "; your " + also + " would get it too") + ". You go on.", !also.isEmpty());
    }
    static String uses(ItemStack t) { return Job.id(t.getItem()) + ", " + (t.getMaxDamage() - t.getDamageValue()) + " uses left"; }

    /** What a way of his takes his hands: before he's at it, once a job, if it's more than 5 s of it; less is over before he could say a word. (Main, 12-25 03:27: 46 blocks of rock dug for one spot, and he read of it at the end) */
    private boolean way;
    void way(ClaudeEntity g, BlockPos to, List<Way.Step> path, double more, double all) {
        if (this == NONE || this == BODY || way) return; double hands = more + Way.hands(g, path); if (hands < 100) return; way = true;
        List<BlockPos> dig = IntStream.range(1, path.size()).boxed().flatMap(n -> Way.inWay(g, path.get(n - 1), path.get(n)).stream()).distinct().toList(); long set = path.stream().filter(s -> Way.bare(g, s)).count(); ItemStack t = dig.isEmpty() ? ItemStack.EMPTY : Dig.best(g, g.level().getBlockState(dig.get(0)));
        Body.tell(g, "Your way to " + Job.xyz(to) + " takes your hands for about " + Math.round(hands / 20) + " s: " + (dig.isEmpty() && set > 0 ? "" : more > 0 || dig.isEmpty() ? "through rock" + (dig.isEmpty() ? "" : ", " + dig.size() + " blocks to dig that you see, more behind") : dig.size() + " blocks to dig") + (t.isDamageableItem() ? ", with your " + uses(t) : "") + (set > 0 ? (dig.isEmpty() && more == 0 ? "" : ", ") + set + " to set" : "") + ". You go on.", true);
        if (t.isDamageableItem() && Job.on(g) != null) Job.on(g).dug.add(t.getItem());
    }
}
