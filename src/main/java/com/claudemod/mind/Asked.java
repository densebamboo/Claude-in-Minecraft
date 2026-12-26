package com.claudemod.mind;

import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Hands;
import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills.Step;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Watchdog;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a call of his asked for, as something to look at in the world: is it so? Asked once, at the job's end (Job.tell), and the answer is the job's: done, not
 * done, or nothing here can tell. The body's own word for a part ("no reason given", 563 ends of WorkGoal's without one) says at most why not.
 */
final class Asked {
    private Asked() {}
    /** so: null when it can't be told. how: what shows it; "" nothing to add, null: said already in the job's other words. */
    record Said(Boolean so, String how) {}
    interface Check { Said look(ClaudeEntity g, Job j); }
    private static final Said CANT = new Said(null, "");

    static Check there(BlockPos at, double within) { return (g, j) -> new Said(Watchdog.achieved(g, new Task.GoTo(at, within)), null); } // (Job.to says where he is)
    static Check dead(Entity e, String name) {
        return (g, j) -> { var kind = com.claudemod.entity.life.Perception.kind(g, e); String who = "the " + (kind == null ? name : Knowledge.id(kind)); return e instanceof LivingEntity l && l.isDeadOrDying() || e.getRemovalReason() == Entity.RemovalReason.KILLED ? new Said(true, who + " is dead") : e.isRemoved() ? new Said(null, who + " is gone, dead or not")
                : new Said(false, who + (g.sees(e) ? " lives, " + (int) g.distanceTo(e) + " blocks off" : " was alive when you last saw it")); };
    }
    static Check got(Predicate<Item> what, int n, String name) { return (g, j) -> amount(gained(g, j, what), n, name, "came into your pack"); }
    static Check gone(Item what, int n) { return (g, j) -> amount(-gained(g, j, i -> i == what), n, Knowledge.id(what), "left your pack"); }

    /** What these steps are for, read off their names; a skill whose end shows nowhere can't be told. */
    static Check of(ClaudeEntity g, Step... st) {
        String k = st[0].skill(), to = st[0].target() == null ? "" : st[0].target(), word = to.split(" ")[0]; int n = Math.max(1, st[0].count()); var named = Knowledge.itemsNamed(word);
        switch (k) {
            case "dig_at": { List<BlockPos> cells = new ArrayList<>(); for (Step s : st) { BlockPos p = Tools.xyz(s.target()); if (p != null) cells.add(p); }
                return (x, j) -> { if (cells.stream().anyMatch(p -> !com.claudemod.entity.life.FarSight.there(x.level(), p))) return CANT; List<String> left = new ArrayList<>(); for (BlockPos p : cells) { BlockState s = x.level().getBlockState(p); if (!s.isAir() && !s.canBeReplaced()) left.add(Knowledge.id(s.getBlock()) + " at " + Job.xyz(p)); }
                    return left.isEmpty() ? new Said(true, "") : new Said(false, (cells.size() > 1 ? left.size() + " of " + cells.size() + " still stand: " : "it still stands: ") + String.join(", ", left.subList(0, Math.min(6, left.size())))); }; }
            case "place_at": { BlockPos p = Tools.xyz(to); String what = to.replaceFirst("^\\S+ \\S+ \\S+ ?", "").split(" ")[0].replaceFirst("^(water|lava)_bucket$", "$1"); var items = Knowledge.itemsNamed(what); if (p == null) break;
                return (x, j) -> { if (!com.claudemod.entity.life.FarSight.there(x.level(), p)) return CANT; BlockState s = x.level().getBlockState(p); return items.contains(s.getBlock().asItem()) && !s.isAir() || Knowledge.id(s.getBlock()).equals(what) ? new Said(true, "") : new Said(false, "at " + Job.xyz(p) + " there's " + (s.isAir() ? "nothing" : Knowledge.id(s.getBlock()))); }; }
            case "collect": { Item it = ClaudeLife.collectItem(to); if ("looked_at".equals(st[0].where())) { Item d = Knowledge.insteadOf((ServerLevel) g.level(), to); return it == null ? (x, j) -> CANT : got(i -> i == it || i == d, n, to); } // (that one there, on top of what he has)
                return (x, j) -> { int has = ClaudeLife.collectGot(x, to); return has >= 0 ? amount(has, n, to, "on you") : to.matches("(\\w+_)?(logs?|wood)") ? amount(gained(x, j, i -> new ItemStack(i).is(ItemTags.LOGS)), n, to, "came into your pack") : CANT; }; }
            case "make_obsidian": return got(i -> i == net.minecraft.world.item.Items.OBSIDIAN, n, "obsidian");
            case "obtain", "blaze_rods", "ender_pearls": { var items = k.equals("obtain") ? named : Knowledge.itemsNamed(k.replaceAll("s$", "")); if (items.isEmpty()) break;
                return (x, j) -> amount(onHim(Job.pack(x), items::contains), n, Knowledge.id(items.get(0)), "on you"); }
            case "craft", "take_from_chest", "barter": if (named.isEmpty()) break; return got(named::contains, n, word);
            case "give", "toss": if (named.isEmpty()) break; return (x, j) -> amount(-gained(x, j, named::contains), n, word, "left your pack");
            case "hold": if (named.isEmpty()) break; return (x, j) -> named.contains((to.endsWith(" offhand") ? x.getOffhandItem() : x.getMainHandItem()).getItem()) ? new Said(true, "") : new Said(false, "it isn't in your hand");
            case "wear": if (named.isEmpty()) break; return (x, j) -> { for (EquipmentSlot s : EquipmentSlot.values()) if (s != EquipmentSlot.MAINHAND && named.contains(x.getItemBySlot(s).getItem())) return new Said(true, ""); return new Said(false, "you aren't wearing it"); };
            case "sleep": return (x, j) -> x.isSleeping() ? new Said(true, "you're in bed") : ClaudeLife.dayHere(x.level()) ? new Said(true, "it's day") : new Said(false, "you're not in bed, and it's night");
            case "shelter": return (x, j) -> x.holdingCover() || x.shutPocket() ? new Said(true, "you're shut in") : new Said(false, "you're in no cover");
            case "eat": { int food = g.getFoodData().getFoodLevel(); return (x, j) -> x.getFoodData().getFoodLevel() > food ? new Said(true, "") : gained(x, j, i -> i.components().has(net.minecraft.core.component.DataComponents.FOOD)) < 0 ? new Said(true, "you ate, and what it gave is used up again: your food is " + x.getFoodData().getFoodLevel()) : new Said(false, "your food is " + x.getFoodData().getFoodLevel() + ", as before"); } /* (in a fight: stage 3053) */
            case "smelt": return (x, j) -> new Said(null, null); // (it cooks by itself: he hears when it's done)
            case "use_on": { BlockPos p = Tools.xyz(to); if (p == null) break; BlockState was = g.level().getBlockState(p);
                return (x, j) -> Hands.windowOpen(x) ? new Said(true, "its window is open") : com.claudemod.entity.life.FarSight.there(x.level(), p) && x.level().getBlockState(p) != was ? new Said(true, "it changed") : new Said(null, "the " + Knowledge.id(was.getBlock()) + " looks as it did"); }
            default: break;
        }
        return (x, j) -> CANT;
    }
    private static Said amount(int has, int n, String what, String how) { return has >= n ? new Said(true, "") : new Said(false, Math.max(0, has) + " of " + n + " " + what + " " + how); }
    private static int gained(ClaudeEntity g, Job j, Predicate<Item> what) { return onHim(Job.pack(g), what) - onHim(j.pack, what); }
    /** Worn and in his other hand too: his body puts a new shield or boots on by itself (stage 3032). */
    private static int onHim(java.util.Map<Item, Integer> pack, Predicate<Item> what) { return pack.entrySet().stream().filter(e -> what.test(e.getKey())).mapToInt(e -> e.getValue()).sum(); }
}
