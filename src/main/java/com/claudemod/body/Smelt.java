package com.claudemod.body;

import java.util.stream.Collectors;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** So many of a thing through a furnace in his reach, any kind of one: in with it, the fuel he named under it, and there till all of it is out, or off at once: it cooks by itself. */
final class Smelt implements Move {
    private final String item, fuel; private final boolean leave; private String whose, lay = ""; private int was; private boolean mix, told; private int count, in, out, ready, dark, still; private BlockPos at; private RecipeType<? extends AbstractCookingRecipe> type; private RecipeHolder<? extends AbstractCookingRecipe> recipe; private ItemStack one; private Move sub; private boolean open;
    Smelt(String item, int count, String fuel, boolean leave) { this.item = item; this.count = count; this.fuel = fuel; this.leave = leave; }
    @Override public String now() { return "smelting " + item + (count == 0 ? "" : ", " + got() + " of " + count + " done") + station.now(); }
    /** Of his own: what was in it before him came first. */
    @Override public int got() { return Math.max(0, Math.min(count, out + ready - was)); }
    @Override public End soon(ClaudeEntity g) { return End.done(got() + " of " + count + " done, the rest is in the fire"); }
    @Override public double left(ClaudeEntity g) { return recipe == null || !(g.containerMenu instanceof AbstractFurnaceMenu m) || !m.isLit() ? -1 : (count + was - out - ready - m.getBurnProgress()) * recipe.value().getCookingTime(); }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (how == null) { End e = smelt(g, k); if (e == null) return null; if (station.stands()) Client.of(g).close(); how = e; } if (leave && how.ok()) { Body.of(g).set.remove(at); return how; } return station.back(g, k, how, false);
    }
    private final Station station = new Station(); private End how;
    private End smelt(ClaudeEntity g, Keys k) {
        if (one == null) { for (ItemStack s : Place.has(g)) if (one == null && Stacks.is(s, item)) one = s.copyWithCount(1); if (one == null) return End.cant("there's no " + item + " on you"); int have = have(g); if (count <= 0) count = have; if (have < count) return End.cant("there are only " + have + " " + item + " on you"); }
        if (at == null) { String no = station.sets() ? "" : find(g); if (no != null) { End e = station.down(g, k, s -> s.getBlock() instanceof AbstractFurnaceBlock && recipe(g, type(s), one) != null); return e == null || e.ok() ? null : End.cant(no + e.says()); } sub = new Use(at, null, null, false, 1, 0); }
        if (sub != null) { End e = sub.tick(g, k); if (e == null) return null; sub = null; if (!(g.containerMenu instanceof AbstractFurnaceMenu)) return Client.of(g).shut == Client.KEY ? null : End.cant("the furnace at " + com.claudemod.entity.life.FarSight.shown(g, at).toShortString() + " didn't open: " + e.says()); open = true; }
        if (!(g.containerMenu instanceof AbstractFurnaceMenu m)) { if (!(g.level().getBlockState(at).getBlock() instanceof AbstractFurnaceBlock)) return End.cant("the furnace is gone; " + tally()); sub = new Use(at, null, null, false, 1, 0); return null; } // (his hands or feet were needed elsewhere)
        ItemStack inside = m.getSlot(0).getItem(); if (!inside.isEmpty() && !ItemStack.isSameItem(inside, one)) return end(g, End.cant(Stacks.say(inside) + " is in it already")); ItemStack res = recipe.value().getResultItem(g.registryAccess());
        if (in == 0) { ItemStack old = m.getSlot(2).getItem(); whose = Owners.whose(g, at); String lies = old.isEmpty() ? "" : Stacks.say(old), raw = Stacks.say(inside); // (what's somebody's stays in there, unless his own wouldn't come out for it; the coop world, 12-24 18:48:16)
            boolean along = !old.isEmpty() && (whose == null || !old.is(res.getItem()) || old.getCount() + (count + inside.getCount()) * res.getCount() > old.getMaxStackSize());
            if (along) { Window.click(g, m, 2, 0, ClickType.QUICK_MOVE); if (m.getSlot(2).hasItem()) return end(g, End.cant("your pack is full: " + Stacks.say(m.getSlot(2).getItem()) + " stays in it")); }
            was = inside.getCount() + (along ? 0 : old.getCount() / res.getCount()); mix = whose != null && was > 0;
            lay = (lies.isEmpty() ? "" : "; " + lies + " lay done in it before you came, " + (!along ? "still in there" : whose == null ? "on you now" : "in the way of yours, so on you now")) + (inside.isEmpty() ? "" : "; " + raw + " was in it before you came"); }
        if (leave) return load(g, m, inside);
        if (more(g, inside)) { int was = have(g); Window.into(g, m, item, 0, Math.min(count - in, one.getMaxStackSize() - inside.getCount())); in += was - have(g); if (in == 0) return end(g, End.cant("its input takes no " + item)); }
        ItemStack done = m.getSlot(2).getItem(); still = m.getBurnProgress() > 0 || done.isEmpty() || m.getSlot(0).getItem().isEmpty() || !m.isLit() && m.getSlot(1).getItem().isEmpty() ? 0 : still + 1; // (fire, something in it, and the arrow stands: a mod marks what comes out, so the next one doesn't go onto it)
        if (still > 3 && mix) return end(g, End.cant("the arrow stands still: what comes next doesn't go onto the " + Stacks.say(done) + " done in it, and that's not yours alone; " + Stacks.say(m.getSlot(0).getItem()) + " still in it; " + tally()));
        if (!done.isEmpty() && (still > 3 || !done.is(res.getItem()) || done.getCount() >= done.getMaxStackSize() || !mix && (done.getCount() >= (count + was - out) * res.getCount() || m.getSlot(0).getItem().isEmpty()))) { int n = done.getCount(); boolean own = done.is(res.getItem()); Window.click(g, m, 2, 0, ClickType.QUICK_MOVE); int left = m.getSlot(2).getItem().getCount(); if (left == n) return end(g, End.cant("your pack is full: " + Stacks.say(done) + " stays in it")); if (own) out += (n - left) / res.getCount(); }
        ready = m.getSlot(2).getItem().is(res.getItem()) ? m.getSlot(2).getItem().getCount() / res.getCount() : 0;
        if (mix && in >= count && out + ready >= count + was) return end(g, End.done(tally() + ". They lie in it with what's " + whose + "'s: that slot gives them only together"));
        if (in >= count && m.getSlot(0).getItem().isEmpty() && m.getSlot(2).getItem().isEmpty()) return end(g, End.done(tally()));
        if (!m.isLit() && m.getSlot(1).getItem().isEmpty()) { int need = m.getSlot(0).getItem().getCount() * recipe.value().getCookingTime(); if (fuel != null && !fuel.isBlank()) for (ItemStack s : Place.has(g)) if (Stacks.is(s, fuel)) { int each = s.getBurnTime(type); if (each <= 0) return end(g, End.cant(fuel + " doesn't burn")); if (!told) { told = true; long heat = Place.has(g).stream().filter(t -> Stacks.is(t, fuel)).mapToLong(t -> (long) t.getCount() * t.getBurnTime(type)).sum() / recipe.value().getCookingTime(); int all = count - in + m.getSlot(0).getItem().getCount(); if (heat < all) Body.tell(g, "The " + fuel + " on you is fuel for " + heat + " of the " + all + " " + item + fuels(g) + ". You go on.", true); } Window.into(g, m, fuel, 1, Math.min(s.getMaxStackSize(), (need + each - 1) / each)); break; } }
        dark = m.isLit() || !m.getSlot(1).getItem().isEmpty() ? 0 : dark + 1; return dark < 4 ? null : end(g, End.cant((fuel == null || fuel.isBlank() ? "there's no fire in it and no fuel was named" : "there's no " + fuel + " left for it") + ", " + Stacks.say(m.getSlot(0).getItem()) + " still in it; " + tally() + fuels(g)));
    }
    /** In with it, and fuel for all that's in there, and shut again. (12-23, 09:57 to 10:03: 47 of his 109 calls were this by hand, so as not to stand by till the last piece was out.) */
    private End load(ClaudeEntity g, AbstractFurnaceMenu m, ItemStack inside) {
        int had = have(g), cook = recipe.value().getCookingTime(); String did = !more(g, inside) ? "" : Window.into(g, m, item, 0, Math.min(count - in, one.getMaxStackSize() - inside.getCount())); in += had - have(g); if (did == null) return null; if (in == 0) return end(g, End.cant("its input takes no more " + item)); int all = m.getSlot(0).getItem().getCount();
        if (fuel != null && !fuel.isBlank()) for (ItemStack s : Place.has(g)) if (Stacks.is(s, fuel)) { int each = s.getBurnTime(type); if (each <= 0) return end(g, End.cant(fuel + " doesn't burn, " + Stacks.say(m.getSlot(0).getItem()) + " in it")); int need = (all * cook + each - 1) / each - (Stacks.is(m.getSlot(1).getItem(), fuel) ? m.getSlot(1).getItem().getCount() : 0); if (need > 0 && Window.into(g, m, fuel, 1, Math.min(s.getMaxStackSize(), need)) == null) return null; break; }
        ItemStack f = m.getSlot(1).getItem(); if (f.isEmpty() && !m.isLit()) return end(g, End.cant("there's no fire in it and " + (fuel == null || fuel.isBlank() ? "no fuel was named" : "no " + fuel + " on you") + ", " + Stacks.say(m.getSlot(0).getItem()) + " in it" + fuels(g))); int does = f.getCount() * f.getBurnTime(type) / cook;
        ItemStack done = m.getSlot(2).getItem(); boolean marks = all + done.getCount() > 1 && !(m.getSlot(0).getItem().isComponentsPatchEmpty() && done.isComponentsPatchEmpty()); // (whether what comes out stacks he sees only then)
        return end(g, End.done(in + " " + item + " in " + its() + " at " + com.claudemod.mind.Job.xyz(com.claudemod.entity.life.FarSight.shown(g, at)) + (in >= count ? "" : m.getSlot(0).getItem().getCount() < one.getMaxStackSize() ? " (the rest doesn't stack with it)" : " (it holds no more)") + ", " + (does >= all ? "all " + all + " done in about " + all * cook / 20 + " s" + (marks ? " if what comes out stacks, else the arrow stands till that's taken out" : "") : f.isEmpty() ? "on what still burns in it, no more fuel under it" : "fuel for " + does + " of the " + all) + (station.stands() ? "; it's the one you had on you, and it stays there" : "") + lay));
    }
    /** One goes in now: there's none in there, or he has one that stacks with it. Else the next kind waits till it's empty. */
    private boolean more(ClaudeEntity g, ItemStack inside) { return in < count && (inside.isEmpty() || inside.getCount() < one.getMaxStackSize() && Place.has(g).stream().anyMatch(s -> ItemStack.isSameItemSameComponents(s, inside))); }
    private int have(ClaudeEntity g) { return Place.has(g).stream().filter(s -> Stacks.is(s, item)).mapToInt(ItemStack::getCount).sum(); }
    private String its() { return whose == null ? "the furnace" : whose + "'s furnace"; }
    private String tally() { return got() + " of " + count + " " + item + " smelted" + (whose == null ? "" : " in " + its()) + lay; }
    private End end(ClaudeEntity g, End e) { g.containerMenu.broadcastChanges(); if (open) Client.of(g).close(); ClaudeMod.LOGGER.info("[Claude smelt] {} (Smelt.end)", e.says()); return e; }
    private String fuels(ClaudeEntity g) { String all = Place.has(g).stream().filter(s -> s.getBurnTime(type) > 0).map(s -> Stacks.id(s.getItem()) + " (one does " + String.format("%.1f", s.getBurnTime(type) / (double) recipe.value().getCookingTime()) + ")").distinct().collect(Collectors.joining(", ")); return all.isEmpty() ? "; nothing on you burns" : "; what burns on you: " + all; }

    /** The furnace in his reach that does it, somebody's last, else the quickest first. What's in the way, or null. */
    private String find(ClaudeEntity g) {
        int best = Integer.MAX_VALUE, seen = 0; for (BlockPos p : Use.round(g, s -> s.getBlock() instanceof AbstractFurnaceBlock)) {
            seen++; var t = type(g.level().getBlockState(p));
            var rec = recipe(g, t, one); if (rec != null && rec.value().getCookingTime() + (Owners.whose(g, p) == null ? 0 : 1 << 20) < best) { best = rec.value().getCookingTime() + (Owners.whose(g, p) == null ? 0 : 1 << 20); at = p; type = t; recipe = rec; } }
        return at != null ? null : seen == 0 ? "no furnace is in your reach" : item + " doesn't smelt in the furnace here";
    }
    static RecipeType<? extends AbstractCookingRecipe> type(BlockState s) { return s.getBlock() instanceof BlastFurnaceBlock ? RecipeType.BLASTING : s.getBlock() instanceof SmokerBlock ? RecipeType.SMOKING : RecipeType.SMELTING; } // (a mod's own kind: most go by the furnace's recipes)
    @SuppressWarnings("unchecked") static <T extends AbstractCookingRecipe> RecipeHolder<T> recipe(ClaudeEntity g, RecipeType<?> t, ItemStack of) { return (RecipeHolder<T>) g.getServer().getRecipeManager().getRecipeFor((RecipeType<T>) t, new SingleRecipeInput(of), g.level()).orElse(null); }
}
