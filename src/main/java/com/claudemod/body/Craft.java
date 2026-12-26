package com.claudemod.body;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.claudemod.ClaudeMod;
import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A thing made in a crafting grid out of what's on him, and all that goes into it made first: any mod's, by the game's own recipes. What's missing it says, and gets nothing. */
public final class Craft implements Move {
    private final String name, fuel; private final int count;
    private List<Go> plan; private Item what; private int at, wait, out; private final Map<String, Integer> came = new LinkedHashMap<>(); private Move sub; private boolean opened;
    /** One filling of the grid, done that many times: the thing in each cell (null: none), row by row, that wide; 0: no grid, its one thing goes through the furnace. */
    private record Go(Item makes, int per, int wide, Item[] cells, int times) { boolean big() { return wide > 2 || cells.length > wide * 2; } }
    Craft(String name, int count, String fuel) { this.name = name; this.count = Math.max(1, count); this.fuel = fuel == null ? "" : fuel; }
    @Override public String now() { return "crafting " + count + " " + name + (sub instanceof Smelt ? ", " + sub.now() : station == null ? "" : station.now()); }

    @Override public int got() { return out + (sub == null ? 0 : sub.got()); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        if (station == null) station = Station.next(g); if (how == null) { End e = craft(g, k); if (e == null) return null; if (station.stands()) Client.of(g).close(); how = e; } return station.back(g, k, how, Body.of(g).then().equals("craft"));
    }
    private Station station; private End how; private boolean own;
    private End craft(ClaudeEntity g, Keys k) {
        if (plan == null) { Object p = plan(g); if (p instanceof String no) return End.cant(no); }
        if (at >= plan.size()) { if (opened) Client.of(g).close(); String out = "made " + came.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(", ")) + (plan.stream().anyMatch(x -> x.makes != what) ? ", by way of " + plan.stream().filter(x -> x.makes != what).map(x -> x.times * x.per + " " + Stacks.id(x.makes)).collect(Collectors.joining(", then ")) : ""); String on = com.claudemod.entity.life.OwnEvents.wear(g, new ItemStack(what)); if (on != null) out += ", and it's " + on; out += others; ClaudeMod.LOGGER.info("[Claude craft] {} (Craft.tick)", out); return End.done(out); }
        Go go = plan.get(at); AbstractContainerMenu m = g.containerMenu;
        if (go.wide == 0) { if (sub == null) { if (m != g.inventoryMenu) Client.of(g).close(); sub = new Smelt(Stacks.id(go.cells[0]), go.times, fuel, false); } End e = sub.tick(g, k); if (e == null) return null; out += sub.got(); sub = null; at++; return e.ok() ? null : End.cant("the " + Stacks.id(go.makes) + " for it: " + e.says()); }
        int[] grid = grid(m, go);
        if (sub != null && grid != null) { sub = null; opened = true; } // (at once: whatever comes at him in between would have his hands, and the window be shut)
        if (sub != null) { End e = sub.tick(g, k); if (e == null) return null; sub = null; return Client.of(g).shut == Client.KEY ? null : End.cant("the crafting table opened no 3x3 grid: " + e.says()); }
        if (grid == null && m != g.inventoryMenu) { Client.of(g).close(); return null; }
        if (grid == null) { BlockPos t = station.sets() ? null : table(g); if (t == null) { End e = station.down(g, k, Craft::table); return e == null || e.ok() || own(g) ? null : End.cant(Stacks.id(go.makes) + " takes a 3x3 grid, and no crafting table is in your reach" + e.says()); } sub = new Use(t, null, null, false, 1, 0).anywhere(); return null; }
        String no = fill(g, m, grid, go); if (no != null && no.isEmpty()) return null; if (no != null) { if (opened) Client.of(g).close(); return End.cant(no); } at++; return null;
    }
    private static boolean table(BlockState s) { return s.getBlock() instanceof CraftingTableBlock || s.is(net.neoforged.neoforge.common.Tags.Blocks.PLAYER_WORKSTATIONS_CRAFTING_TABLES); }
    private static BlockPos table(ClaudeEntity g) {
        net.minecraft.world.phys.Vec3 at = Body.of(g).stood; BlockPos from = BlockPos.containing(at); int r = (int) Math.ceil(g.blockInteractionRange()); return BlockPos.betweenClosedStream(from.offset(-r, -r, -r), from.offset(r, r + 1, r)).filter(p -> table(g.level().getBlockState(p))).map(BlockPos::immutable).filter(p -> Use.sight(g, Dig.eye(g, at), p) != null).min(Comparator.comparingDouble(p -> p.distSqr(from))).orElse(null);
    }

    /** The window's slots for that filling's cells, the result's slot last; null: it has no such grid. */
    private static int[] grid(AbstractContainerMenu m, Go go) {
        int out = -1; Map<Integer, Integer> cell = new java.util.HashMap<>(); int wide = 0, high = 0; for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s instanceof ResultSlot) out = i; else if (s.container instanceof CraftingContainer c) { cell.put(s.getContainerSlot(), i); wide = c.getWidth(); high = c.getHeight(); } }
        int rows = (go.cells.length + go.wide - 1) / go.wide; if (out < 0 || wide < go.wide || high < rows) return null; int[] r = new int[go.cells.length + 1]; for (int i = 0; i < go.cells.length; i++) { Integer s = cell.get(i / go.wide * wide + i % go.wide); if (s == null) return null; r[i] = s; } r[go.cells.length] = out; return r;
    }
    /** Fills it by hand, on from what lies in it, and takes what comes out; what went wrong, or null. "": that was a tick's work, and there's more of it. */
    private String fill(ClaudeEntity g, AbstractContainerMenu m, int[] grid, Go go) {
        long since = System.nanoTime(); java.util.function.Predicate<ItemStack> good = s -> go.makes == what ? fits(s) : plain(s); List<Integer> cells = Arrays.stream(grid, 0, go.cells.length).boxed().toList();
        for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); int n = cells.indexOf(i); if (s.container instanceof CraftingContainer && s.hasItem() && (n < 0 || !s.getItem().is(go.cells[n]) || !good.test(s.getItem()) || s.getItem().getCount() > go.times)) Window.click(g, m, i, 0, ClickType.QUICK_MOVE); }
        for (int i = 0; i < go.cells.length; i++) for (int left = go.cells[i] == null ? 0 : go.times - m.getSlot(grid[i]).getItem().getCount(); left > 0; ) { int src = -1; for (int j = 0; j < m.slots.size() && src < 0; j++) { Slot s = m.getSlot(j); if (s.container == g.getInventory() && s.getItem().is(go.cells[i]) && good.test(s.getItem())) src = j; } if (src < 0) return "ran out of " + Stacks.id(go.cells[i]) + " with the grid half filled";
                int lay = m.getSlot(grid[i]).getItem().getCount(); Window.move(g, m, src, grid[i], left); lay = m.getSlot(grid[i]).getItem().getCount() - lay; if (lay <= 0) break; left -= lay; if (m != g.inventoryMenu /* (cheap clicks, and what's left lying in his own grid he'd lose sight of) */ && late(since)) return ""; }
        int before = Stacks.on(g).getOrDefault(go.makes, 0), out = grid[go.cells.length]; ItemStack shows = m.getSlot(out).getItem(); String is = Knowledge.id(shows), no = shows.is(go.makes) ? null : "the grid makes " + (shows.isEmpty() ? "nothing" : Stacks.say(shows)) + " out of that, not " + Stacks.id(go.makes); if (no == null) Window.click(g, m, out, 0, ClickType.QUICK_MOVE);
        for (int i = 0; i < go.cells.length; i++) if (m.getSlot(grid[i]).hasItem()) Window.click(g, m, grid[i], 0, ClickType.QUICK_MOVE); m.broadcastChanges(); int made = Stacks.on(g).getOrDefault(go.makes, 0) - before; if (no == null && go.makes == what) came.merge(is, made, Integer::sum); return no != null ? no : made < go.times * go.per ? "only " + made + " of " + go.times * go.per + " " + Stacks.id(go.makes) + " came out" + (g.getInventory().getFreeSlot() < 0 ? ": your pack is full" : "") : null;
    }

    // ------------------------------------------------------------------ the plan

    /** Nothing done to it since it was made: what's enchanted, named or filled isn't used up for a craft. */
    private static boolean plain(ItemStack s) { return s.getComponentsPatch().isEmpty(); }
    /** Plain, or a recipe of what he ordered hands all that's on it over to what comes out: a chest's wood, and what's in it, to the bigger one. With one such chosen, that and no other. */
    private boolean fits(ItemStack s) { return use != null && s.is(use.getItem()) ? ItemStack.isSameItemSameComponents(s, use) : plain(s) || only == null && kinds.stream().anyMatch(r -> r.use != null && ItemStack.isSameItemSameComponents(r.use, s)); }
    /** All that's on it comes along. A number may come out another: the bigger chest has more slots, and with that a packed one, things and all, was no way to it. */
    private static boolean keeps(ItemStack out, ItemStack in) { return in.getComponentsPatch().entrySet().stream().allMatch(e -> { Object is = out.get(e.getKey()), was = e.getValue().orElse(null); return was instanceof Number ? is instanceof Number : java.util.Objects.equals(is, was); }); }
    private static ItemStack lay(ClaudeEntity g, R r) { return lay(g.serverLevel(), r.by, r.wide, r.cells.stream().map(c -> c == null ? ItemStack.EMPTY : r.use != null && c.contains(r.use.getItem()) ? r.use : new ItemStack(c.iterator().next())).toList()); }
    /** A way to make something, apart by what comes out of it: one for each stack of his that hands on what's on it, and one for each thing it comes out otherwise with (a chest by its planks). */
    private static List<R> kinds(ClaudeEntity g, R r) {
        if (r.by == null || r.by.getClass() == ShapedRecipe.class || r.by.getClass() == ShapelessRecipe.class) return List.of(r); List<R> out = new ArrayList<>(); // (the game's own two make the same out of anything)
        for (ItemStack s : g.getInventory().items) { if (s.isEmpty() || plain(s) || out.stream().anyMatch(x -> ItemStack.isSameItemSameComponents(x.use, s))) continue; R n = r; for (Set<Item> c : r.cells) if (c != null && c.contains(s.getItem())) n = n.with(c, Set.of(s.getItem()), s.copyWithCount(1));
            if (n != r && keeps(lay(g, n), s)) out.addAll(split(g, n)); }
        out.addAll(split(g, r)); return out;
    }
    private static List<R> split(ClaudeEntity g, R r) {
        for (Set<Item> c : new java.util.LinkedHashSet<>(r.cells)) { if (c == null || c.size() < 2) continue; Map<String, Set<Item>> by = new LinkedHashMap<>();
            for (Item i : c) { ItemStack m = lay(g, r.with(c, Set.of(i), r.use)); if (!m.isEmpty()) by.computeIfAbsent(Knowledge.id(m), k -> new java.util.LinkedHashSet<>()).add(i); }
            if (by.size() > 1) return by.values().stream().flatMap(s -> split(g, r.with(c, s, r.use)).stream()).toList(); }
        ItemStack m = lay(g, r); return List.of(m.is(r.makes.getItem()) ? new R(m, r.wide, r.cells, r.ticks, r.by, r.use) : r);
    }
    /** What the game makes of that in a grid that wide; EMPTY: nothing. */
    private static ItemStack lay(ServerLevel g, CraftingRecipe r, int wide, List<ItemStack> in) {
        List<ItemStack> all = new ArrayList<>(in); while (all.size() % wide != 0) all.add(ItemStack.EMPTY); var laid = CraftingInput.of(wide, all.size() / wide, all);
        try { return r.matches(laid, g) ? r.assemble(laid, g.registryAccess()) : ItemStack.EMPTY; } catch (RuntimeException e) { return ItemStack.EMPTY; } // (a mod's own rule that trips over it: as good as none)
    }
    /** ticks: how long the furnace has one of it, 0 for the grid's. by: the grid's own recipe, null for the furnace's. use: that one of his goes in, for what's on it; null: plain ones. */
    private record R(ItemStack makes, int wide, List<Set<Item>> cells, int ticks, CraftingRecipe by, ItemStack use) {
        R with(Set<Item> cell, Set<Item> of, ItemStack use) { return new R(makes, wide, cells.stream().map(c -> cell.equals(c) ? of : c).toList(), ticks, by, use); }
        /** "8 oak_planks + 1 lever". */
        String of() { Map<String, Integer> n = new LinkedHashMap<>(); for (Set<Item> c : cells) if (c != null) n.merge(use != null && c.contains(use.getItem()) ? Knowledge.id(use) : any(c), 1, Integer::sum); return n.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(" + ")); }
    }
    private static String any(Set<Item> o) { return o.stream().limit(3).map(Stacks::id).collect(Collectors.joining(" or ")) + (o.size() > 3 ? " (or " + (o.size() - 3) + " more)" : ""); }
    private static Object of; private static Map<Item, List<R>> made, hot; private static final Map<Ingredient, Set<Item>> OPTIONS = new IdentityHashMap<>();
    /** What a craft looks things up in, read off the server's thread (Lore.ahead): with a big pack the first craft stood it still for a second. */
    public static void load(ServerLevel g) { recipes(g, false); Stacks.names(); }
    /** What makes what: in the grid, or, `heat`, in the furnace too. */
    private static synchronized Map<Item, List<R>> recipes(ServerLevel g, boolean heat) {
        var rm = g.getServer().getRecipeManager(); if (of == rm.getRecipes() && made != null) return heat ? hot : made; long t0 = System.nanoTime(); Map<Item, List<R>> all = new LinkedHashMap<>(); OPTIONS.clear();
        for (RecipeHolder<CraftingRecipe> h : rm.getAllRecipesFor(RecipeType.CRAFTING)) { CraftingRecipe r = h.value(); ItemStack out = r.getResultItem(g.registryAccess()); var in = r.getIngredients(); if (out.isEmpty() || in.isEmpty() || in.size() > 9) continue; int wide = r instanceof ShapedRecipe s ? s.getWidth() : in.size() <= 4 ? 2 : 3;
            if (r.isSpecial() && !lay(g, r, wide, in.stream().map(i -> i.getItems().length == 0 ? ItemStack.EMPTY : i.getItems()[0]).toList()).is(out.getItem())) continue; // (special is only: not in the recipe book. A mod's chest out of a smaller one is; the game's larger map too, which out of a fresh one makes none)
            List<Set<Item>> cells = in.stream().map(i -> i.isEmpty() ? null : OPTIONS.computeIfAbsent(i, x -> Arrays.stream(x.getItems()).map(ItemStack::getItem).collect(Collectors.toCollection(java.util.LinkedHashSet::new)))).toList(); if (cells.stream().anyMatch(c -> c != null && c.isEmpty())) continue; all.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(new R(out, wide, cells, 0, r, null)); } // (one with an empty tag in it can't be made)
        Map<Item, List<R>> more = new LinkedHashMap<>(); all.forEach((i, l) -> more.put(i, new ArrayList<>(l)));
        for (var h : rm.getAllRecipesFor(RecipeType.SMELTING)) { var r = h.value(); ItemStack out = r.getResultItem(g.registryAccess()); Set<Item> in = r.getIngredients().stream().flatMap(i -> Arrays.stream(i.getItems())).map(ItemStack::getItem).collect(Collectors.toCollection(java.util.LinkedHashSet::new)); if (!out.isEmpty() && !in.isEmpty()) more.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(new R(out, 0, List.of(in), Math.max(1, r.getCookingTime()), null, null)); }
        of = rm.getRecipes(); made = all; hot = more; com.claudemod.ClaudeMod.LOGGER.info("[Claude craft] what makes what, {} things, read in {} ms (Craft.recipes)", more.size(), (System.nanoTime() - t0) / 1_000_000); return heat ? hot : made;
    }

    /** No table for him anywhere, and enough on him for one: that first, the rest out of what's left. (12-23: at the start of every life "no table", with three logs on him, and 17 calls behind it fell away.) */
    private boolean own(ClaudeEntity g) {
        if (own || Place.slot(g, s -> tables(s.getItem())) >= 0) return false; own = true; near.clear(); var all = all(g, !fuel.isBlank()); var near = near(g, !fuel.isBlank());
        for (Item i : all.keySet().stream().filter(Craft::tables).sorted(Comparator.comparing(i -> i != net.minecraft.world.item.Items.CRAFTING_TABLE)).toList()) {
            var stock = stock(g); List<Go> first = steps(all, near, i, 1, stock); if (first == null || first.stream().anyMatch(Go::big)) continue; stock.merge(i, -1, (a, b) -> a + b == 0 ? null : a + b); List<Go> then = steps(all, near, what, count, stock); if (then == null) continue;
            first.addAll(then); plan = first; at = 0; station = new Station(); return true; }
        return false;
    }
    private static boolean tables(Item i) { return i instanceof net.minecraft.world.item.BlockItem b && table(b.getBlock().defaultBlockState()); }
    /** The ways to it he goes by, and which one of his goes in for what's on it; null: any. */
    private List<R> only; private ItemStack use;
    /** All the ways to what he ordered, apart by what comes out. */
    private List<R> kinds = List.of(); /** What other things would have made another kind of it. */ private String others = "";
    /** Steps by these ways alone, out of plain things first; they stay chosen, the last of them when none does it (null). */
    private List<Go> among(ClaudeEntity g, List<R> ways) {
        List<List<R>> tries = new ArrayList<>(); ways.stream().filter(r -> r.use != null).map(List::of).forEach(tries::add); List<R> plain = ways.stream().filter(r -> r.use == null).toList(); if (!plain.isEmpty()) tries.add(0, plain);
        for (List<R> t : tries) { only = t; use = t.get(0).use; List<Go> s = steps(all(g, !fuel.isBlank()), near(g, !fuel.isBlank()), what, count, stock(g)); if (s != null) return s; } return null;
    }
    private boolean alike(ItemStack s) { String n = s.getHoverName().getString().toLowerCase(java.util.Locale.ROOT); return Arrays.stream(name.toLowerCase(java.util.Locale.ROOT).split("[^\\p{L}\\d]+")).anyMatch(w -> !w.isEmpty() && n.contains(w)); }
    private Map<Item, List<R>> all(ClaudeEntity g, boolean heat) { var all = recipes(g.serverLevel(), heat); if (only == null) return all; all = new LinkedHashMap<>(all); for (R r : only) all.put(r.makes.getItem(), only.stream().filter(x -> x.makes.is(r.makes.getItem())).toList()); return all; }
    /** Fills in the plan; or a String: why there's none. */
    private Object plan(ClaudeEntity g) {
        near.clear(); var all = recipes(g.serverLevel(), !fuel.isBlank()); List<Item> named = Stacks.called(name); boolean kind = named.isEmpty(); // (what no item is called may be the name of what comes out: one wood's chest of a mod's. A word of it is in the others' name too, or it's hundreds of recipes laid out for nothing)
        if (kind) { kinds = recipes(g.serverLevel(), false).values().stream().flatMap(List::stream).filter(r -> alike(r.makes)).flatMap(r -> kinds(g, r).stream()).filter(r -> Stacks.is(r.makes, name)).toList(); named = kinds.stream().map(r -> r.makes.getItem()).distinct().toList(); } if (named.isEmpty()) return "nothing in this game is called " + name + ", nor what a grid makes with what's on you";
        List<Item> can = named.stream().filter(all::containsKey).toList();
        if (can.isEmpty()) return "no written recipe makes " + Stacks.id(named.get(0)) + " in a crafting grid" + ways(g, named.get(0)) + unwritten(g, named.get(0)); if (can.size() > 1) return "more than one is called " + name + ": " + can.stream().map(Stacks::id).collect(Collectors.joining(", "));
        what = can.get(0); if (!kind) kinds = recipes(g.serverLevel(), false).getOrDefault(what, List.of()).stream().flatMap(r -> kinds(g, r).stream()).toList(); burns = Stacks.on(g).keySet().stream().filter(i -> Stacks.is(new ItemStack(i), fuel)).findFirst().orElse(null);
        Map<String, List<R>> by = kind ? Map.of() : kinds.stream().collect(Collectors.groupingBy(r -> Knowledge.id(r.makes), LinkedHashMap::new, Collectors.toList())); Map<String, R> could = new LinkedHashMap<>();
        if (by.size() > 1) { var near = near(g, !fuel.isBlank()); by.forEach((k, ways) -> { for (R r : ways) if (!could.containsKey(k) && r.cells.stream().allMatch(c -> c == null || c.stream().anyMatch(near::contains)) && among(g, List.of(r)) != null) could.put(k, r); }); only = null; use = null; }
        String it = could.containsKey(Stacks.id(what)) ? Stacks.id(what) : could.size() == 1 ? could.keySet().iterator().next() : null; // (one with nothing of its own is called just that)
        if (it == null && could.size() > 1) return "what's on you makes more than one kind of " + Stacks.id(what) + ": " + could.entrySet().stream().limit(12).map(e -> e.getKey() + " of " + e.getValue().of()).collect(Collectors.joining("; ")) + (could.size() > 12 ? "; and " + (could.size() - 12) + " more" : "") + ". Name the one you want";
        if (it != null) others = ". It comes in other kinds too: " + by.keySet().stream().filter(k -> !k.equals(it)).limit(20).map(k -> k.equals(Stacks.id(what)) ? k : k.substring(Stacks.id(what).length() + 1)).collect(Collectors.joining(", ")) + (by.size() > 21 ? " and " + (by.size() - 21) + " more" : "");
        List<Go> steps = kind ? among(g, kinds) : it != null ? among(g, by.get(it)) : steps(all, near(g, !fuel.isBlank()), what, count, stock(g)); if (steps == null) { String lacks = "for " + count + " " + Stacks.id(what) + " you're short of " + short_.stream().sorted(Comparator.comparingInt(Craft::sum)).limit(3).map(l -> l.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).collect(Collectors.joining(" + "))).distinct().collect(Collectors.joining(", or ")); var names = List.of(lacks.split("[ ,]+"));
            lacks += g.getInventory().items.stream().filter(s -> !s.isEmpty() && !s.is(what) && use == null && names.contains(Stacks.id(s.getItem())) && !fits(s)).map(Stacks::say).collect(Collectors.collectingAndThen(Collectors.joining(", "), s -> s.isEmpty() ? s : "; not used for it, as what's on it would be lost: " + s)) + ways(g, what);
            List<Go> heat = fuel.isBlank() ? steps(all(g, true), near(g, true), what, count, stock(g)) : null; return lacks + (heat == null ? "" : ". With `fuel` named it can be done: " + heat.stream().filter(x -> x.wide == 0).map(x -> x.times + " " + Stacks.id(x.cells[0])).collect(Collectors.joining(", ")) + " would go through a furnace first"); }
        plan = steps; return null;
    }
    /** The first of these he could make in a grid, table and all steps between, out of what's on him; null: none. */
    public static Item could(ClaudeEntity g, List<Item> of) {
        var all = recipes(g.serverLevel(), false); var stock = new Craft("", 1, null).stock(g); var reach = reach(all, stock);
        return of.stream().filter(reach::contains).filter(i -> new Craft("", 1, null).steps(all, reach, i, 1, stock) != null).findFirst().orElse(null);
    }
    private Map<Item, Integer> stock(ClaudeEntity g) { mixed = false; Map<Item, Integer> stock = new LinkedHashMap<>(); for (ItemStack s : g.getInventory().items) if (!s.isEmpty() && fits(s)) { mixed |= use == null && !plain(s); stock.merge(s.getItem(), s.getCount(), Integer::sum); } return stock; }
    /** Some of it isn't plain: one goes into the grid at a time, two kinds don't lie on one another. */ private boolean mixed;
    /** What can be made at all out of that, whatever the number. */
    private static Set<Item> reach(Map<Item, List<R>> all, Map<Item, Integer> stock) {
        Set<Item> reach = new HashSet<>(stock.keySet()); for (boolean more = true; more; ) { more = false; for (var e : all.entrySet()) if (!reach.contains(e.getKey()) && e.getValue().stream().anyMatch(r -> r.cells.stream().allMatch(c -> c == null || c.stream().anyMatch(reach::contains)))) more |= reach.add(e.getKey()); }
        return reach;
    }
    /** The same out of all that's on him, gone through once for a plan and not once for every way tried: it goes over every recipe there is, several times. */
    private final Map<Boolean, Set<Item>> near = new java.util.HashMap<>(); private Set<Item> near(ClaudeEntity g, boolean heat) { return near.computeIfAbsent(heat, h -> reach(recipes(g.serverLevel(), h), Stacks.on(g))); }
    /** What makes that many of it out of stock, which is left with the rest; null: something's missing. reach: what could be made at all, or more. */
    private List<Go> steps(Map<Item, List<R>> all, Set<Item> reach, Item it, int n, Map<Item, Integer> stock) {
        left = 20_000; short_.clear(); List<Go> steps = new ArrayList<>(); return make(all, reach, it, n, stock, new HashSet<>(), steps).isEmpty() ? steps : null;
    }
    /** What he burns, of what's on him. */ private Item burns;
    private int left; /** What each of its own recipes lacks. */ private final List<Map<String, Integer>> short_ = new ArrayList<>();
    /** Adds to steps what makes n more of it, taking from stock; what's missing for that, by the recipe that lacks the least. */
    private Map<String, Integer> make(Map<Item, List<R>> all, Set<Item> reach, Item it, int n, Map<Item, Integer> stock, Set<Item> path, List<Go> steps) {
        Map<String, Integer> best = null; Map<Item, Integer> bestStock = null; List<Go> bestSteps = null; if (!path.add(it)) return Map.of(Stacks.id(it), n);
        for (R r : all.getOrDefault(it, List.of())) { if (--left < 0 && best != null) break; int per = r.makes.getCount(), times = (n + per - 1) / per; Map<Item, Integer> st = new LinkedHashMap<>(stock); List<Go> go = new ArrayList<>(); Map<String, Integer> lack = new LinkedHashMap<>(); Map<Set<Item>, List<Integer>> cells = new LinkedHashMap<>(); for (int i = 0; i < r.cells.size(); i++) if (r.cells.get(i) != null) cells.computeIfAbsent(r.cells.get(i), k -> new ArrayList<>()).add(i);
            Item[][] lay = new Item[times][r.cells.size()];
            for (var e : cells.entrySet().stream().sorted(Comparator.comparingInt(e -> e.getKey().size())).toList()) { int want = times * e.getValue().size(); List<Item> got = new ArrayList<>(); takes(e.getKey(), st, got, want);
                if (got.size() < want) for (Item o : e.getKey()) { if (!reach.contains(o) || !all.containsKey(o) || path.contains(o)) continue; Map<Item, Integer> st2 = new LinkedHashMap<>(st); List<Go> go2 = new ArrayList<>(); int more = want - got.size(); if (!make(all, reach, o, more, st2, path, go2).isEmpty()) continue; st = st2; go.addAll(go2); takes(Set.of(o), st, got, want); break; }
                if (got.size() < want) { Set<Item> o = e.getKey(); lack.merge(any(o), want - got.size(), Integer::sum); continue; }
                for (int i = 0; i < want; i++) lay[i % times][e.getValue().get(i / times)] = got.get(i); }
            if (r.wide == 0 && burns != null) { int one = new ItemStack(burns).getBurnTime(RecipeType.SMELTING), want = one <= 0 ? 0 : (times * r.ticks + one - 1) / one, has = st.getOrDefault(burns, 0); if (has < want) lack.merge(Stacks.id(burns), want - has, Integer::sum); else if (want > 0) st.merge(burns, -want, (a, b) -> a + b == 0 ? null : a + b); } // (what it burns can't go into the piece as well)
            if (lack.isEmpty()) { int max = mixed && it == what ? 1 : Arrays.stream(lay).flatMap(Arrays::stream).filter(java.util.Objects::nonNull).mapToInt(i -> new ItemStack(i).getMaxStackSize()).min().orElse(64); for (int i = 0; i < times; ) { int j = i; while (j < times && j - i < max && Arrays.equals(lay[j], lay[i])) j++; go.add(new Go(it, per, r.wide, lay[i], j - i)); i = j; } st.merge(it, times * per, Integer::sum); }
            if (path.size() == 1) short_.add(lack); if (best == null || sum(lack) < sum(best) || lack.isEmpty() && best.isEmpty() && go.size() < bestSteps.size()) { best = lack; bestStock = st; bestSteps = go; } }
        path.remove(it); if (best == null) return Map.of(Stacks.id(it), n); if (best.isEmpty()) { stock.clear(); stock.putAll(bestStock); steps.addAll(bestSteps); } return best;
    }
    private static int sum(Map<String, Integer> m) { return m.values().stream().mapToInt(Integer::intValue).sum(); }
    /** Out of stock into got, till there are that many: what he has the most of first. */
    private static void takes(Set<Item> of, Map<Item, Integer> stock, List<Item> got, int want) { for (Item i : of.stream().filter(stock::containsKey).sorted(Comparator.comparing((Item x) -> -stock.get(x))).toList()) { int n = Math.min(want - got.size(), stock.get(i)); for (int j = 0; j < n; j++) got.add(i); stock.merge(i, -n, (a, b) -> a + b == 0 ? null : a + b); if (got.size() >= want) return; } }

    /** The grid's recipes that say nothing of what goes in or what comes out, as the game works that out itself from what lies there (a tipped arrow, a dyed boot): those that share a word with it. */
    private static String unwritten(ClaudeEntity g, Item it) {
        var words = List.of(BuiltInRegistries.ITEM.getKey(it).getPath().split("_")); String all = g.getServer().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream().filter(h -> h.value().getResultItem(g.registryAccess()).isEmpty() || h.value().getIngredients().isEmpty()).map(h -> h.id().getPath()).filter(n -> Arrays.stream(n.split("[_/]")).anyMatch(words::contains)).distinct().limit(8).collect(Collectors.joining(", "));
        return all.isEmpty() ? "" : ". But the game works out " + all + " itself from what lies in the grid, so that can't be read: with the things laid in a crafting table's window by hand, `put` by `put`, its slot 0 shows what they make";
    }
    /** What else makes it: the other kinds of recipe the game and its mods have, with what goes in. */
    static String ways(ClaudeEntity g, Item it) {
        List<String> out = new ArrayList<>(); for (RecipeHolder<?> h : g.getServer().getRecipeManager().getRecipes()) { var r = h.value(); if (r instanceof CraftingRecipe) continue; ItemStack res; try { res = r.getResultItem(g.registryAccess()); } catch (RuntimeException e) { continue; } if (res == null || !res.is(it)) continue; // (a mod's that has no plain result)
            String in = r.getIngredients().stream().filter(i -> !i.isEmpty()).map(i -> i.getItems().length == 0 ? "?" : Stacks.id(i.getItems()[0].getItem())).distinct().collect(Collectors.joining(" + ")); var type = BuiltInRegistries.RECIPE_TYPE.getKey(r.getType()); String s = (type == null ? "another way" : type.getNamespace().equals("minecraft") ? type.getPath() : type.toString()) + (in.isEmpty() ? "" : " of " + in); if (!out.contains(s)) out.add(s); }
        return out.isEmpty() ? "" : ". Other ways to it: " + String.join("; ", out.subList(0, Math.min(8, out.size()))) + (out.size() > 8 ? " and " + (out.size() - 8) + " more" : "");
    }
}
