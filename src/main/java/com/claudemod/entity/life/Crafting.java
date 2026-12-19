package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * Real crafting from Minecraft's recipe book, against Claude's inventory. Crafts missing
 * intermediates (planks, sticks...) on the way, a few levels deep, like a player would.
 */
public final class Crafting {
    private Crafting() {}

    /** Outcome of one attempt: how many were made, or what was missing. */
    public record Result(int made, String missing, boolean needsTable) {}
    /** The lack when the pack has no free slot for what a craft (or its planks or sticks) would make. */
    public static final String ROOM = "room in my pack (it's full)";

    public static Result craft(Level level, ClaudeInventory inv, Item target, int count, boolean hasTable) {
        String had = count == 1 ? Watchdog.dupHeld(inv, target) : null; // (a tool or station he already carries in good shape: DUP_CRAFT once made)
        int made = 0;
        String missing = null;
        boolean needsTable = false;
        while (made < count) {
            Result r = craftOnce(level, inv, target, hasTable, 0, java.util.Set.of(target));
            if (r.made() == 0) { missing = r.missing(); needsTable = r.needsTable(); break; }
            made += r.made();
        }
        if (made > 0 && had != null && inv.player() instanceof com.claudemod.entity.ClaudeEntity g) Watchdog.dupCraft(g, target, had);
        return new Result(made, missing, needsTable);
    }

    /** True if every recipe for this item needs a 3x3 grid. */
    public static boolean needsTable(Level level, Item target) {
        List<RecipeHolder<CraftingRecipe>> rs = recipesFor(level, target);
        if (rs.isEmpty()) return false;
        boolean fresh = false; for (RecipeHolder<CraftingRecipe> h : rs) { if (redye(h.value(), target)) continue; fresh = true; if (!isBig(h.value())) return false; } // (a re-dye makes none fresh: a white bed from its 3 wool needs the 3x3, its dye recipe fits 2x2, and "no table" left the craft failing at the flock; stage 2334)
        if (fresh) return true;
        for (RecipeHolder<CraftingRecipe> h : rs) if (!isBig(h.value())) return false;
        return true;
    }
    /** A recipe that dyes one of the thing he has already (a bed and a dye, wool and a dye): it makes none fresh. */
    static boolean redye(CraftingRecipe r, Item target) {
        boolean dye = false, same = false;
        for (var ing : r.getIngredients()) for (var s : ing.getItems()) { if (s.getItem() instanceof net.minecraft.world.item.DyeItem) dye = true; else if (s.getItem().getClass() == target.getClass()) same = true; }
        return dye && same;
    }

    /** path: items being crafted further up; never used as an ingredient source (ingot -> nuggets -> ingot froze the server). */
    private static Result craftOnce(Level level, ClaudeInventory inv, Item target, boolean hasTable, int depth, java.util.Set<Item> path) {
        List<RecipeHolder<CraftingRecipe>> recipes = recipesFor(level, target);
        if (recipes.isEmpty()) return new Result(0, "there is no crafting recipe for " + name(target), false);
        java.util.LinkedHashSet<String> lacks = new java.util.LinkedHashSet<>(); // every recipe's lack, not the first one's: "missing gold_block" hid the 27 nuggets in his chest (live 22:19 11-07)
        boolean tableProblem = false;
        for (RecipeHolder<CraftingRecipe> h : recipes) {
            CraftingRecipe recipe = h.value();
            List<Ingredient> needed = new ArrayList<>();
            for (Ingredient ing : recipe.getIngredients()) if (!ing.isEmpty()) needed.add(ing);
            if (isBig(recipe) && !hasTable) { // no 3x3 here: only a table short if he has the rest, else name what it lacks too
                String lack = null;
                for (Ingredient ing : needed) if (inv.count(ing::test) < needed.stream().filter(o -> o == ing || sameAs(o, ing)).count()) { lack = describe(ing); break; }
                if (lack == null) tableProblem = true; else lacks.add(lack);
                continue;
            }
            // Make missing intermediates first (one level at a time).
            boolean ok = true;
            for (Ingredient ing : needed) {
                int have = inv.count(ing::test);
                int want = (int) needed.stream().filter(o -> o == ing || sameAs(o, ing)).count();
                if (have >= want) continue;
                boolean madeOne = false, roomShort = false; // (roomShort: an intermediate he had everything for but a slot; live 17:10 12-13 World 20: 32 logs, 0 free slots, "missing stick" and "missing oak_planks (or similar)"; stage 2358)
                if (depth < 3) {
                    for (ItemStack option : ing.getItems()) {
                        Item sub = option.getItem();
                        if (path.contains(sub)) continue;
                        var subPath = new java.util.HashSet<>(path);
                        subPath.add(sub);
                        while (inv.count(ing::test) < want) {
                            int before = inv.count(ing::test);
                            Result sr = craftOnce(level, inv, sub, hasTable, depth + 1, subPath);
                            if (sr.made() == 0) { if (ROOM.equals(sr.missing())) roomShort = true; break; }
                            madeOne = true;
                            if (inv.count(ing::test) <= before) break; // no net gain: a conversion loop, stop
                        }
                        if (inv.count(ing::test) >= want) break;
                    }
                }
                if (inv.count(ing::test) < want) {
                    ok = false;
                    lacks.add(roomShort ? ROOM : describe(ing) + (madeOne ? " (made some, not enough)" : ""));
                    break;
                }
            }
            if (!ok) continue;
            ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
            // the ingredients out first (a craft frees the slot it empties: 4 planks in one slot of a full pack make a table, review 363),
            // then the result in; no room for all of it and the pack goes back as it was (a full pack once ate 12 planks for three tables that never existed)
            List<ItemStack> was = inv.snapshot();
            List<ItemStack> stays = new ArrayList<>(); // what a craft leaves in the grid goes back in his pack (the bucket of a milk bucket, another mod's hammer whole): it was eaten, so one hammer made one plate
            for (Ingredient ing : needed) {
                for (int i = 0; i < inv.items.getContainerSize(); i++) { ItemStack s = inv.items.getItem(i); if (!s.isEmpty() && ing.test(s)) { if (s.hasCraftingRemainingItem()) stays.add(s.getCraftingRemainingItem()); break; } }
                inv.remove(ing::test, 1);
            }
            ItemStack rest = inv.add(out);
            for (ItemStack s : stays) if (rest.isEmpty()) rest = inv.add(s);
            if (!rest.isEmpty()) { inv.restore(was); return new Result(0, ROOM, false); }
            com.claudemod.entity.life.Watchdog.noteMade(inv.player());
            return new Result(out.getCount(), null, false);
        }
        if (tableProblem) return new Result(0, "a crafting table nearby", true); // a recipe he has everything for but the 3x3: the table is the lack
        return new Result(0, lacks.isEmpty() ? "ingredients" : lacks.contains(ROOM) ? ROOM : String.join(" or ", lacks), false); // (a slot is the lack when one way had all but room: the stick's bamboo way read "room or bamboo")
    }

    private static boolean sameAs(Ingredient a, Ingredient b) {
        ItemStack[] x = a.getItems(), y = b.getItems();
        return x.length > 0 && y.length > 0 && x[0].getItem() == y[0].getItem() && x.length == y.length;
    }

    private static Object byResultFor; private static java.util.Map<Item, List<RecipeHolder<CraftingRecipe>>> byResult = java.util.Map.of();
    /** The crafting recipes by what they make, read once per data load (every ask walked them all: 1,300 in vanilla, tens of thousands with other mods in, and a plan asks hundreds of times: the pack benchmark, request 107). */
    private static List<RecipeHolder<CraftingRecipe>> making(Level level, Item target) {
        var rm = level.getRecipeManager();
        if (byResultFor != rm) { java.util.Map<Item, List<RecipeHolder<CraftingRecipe>>> m = new java.util.HashMap<>();
            for (RecipeHolder<CraftingRecipe> h : rm.getAllRecipesFor(RecipeType.CRAFTING)) m.computeIfAbsent(h.value().getResultItem(level.registryAccess()).getItem(), k -> new ArrayList<>()).add(h);
            byResult = m; byResultFor = rm; }
        return byResult.getOrDefault(target, List.of());
    }

    public static List<RecipeHolder<CraftingRecipe>> recipesFor(Level level, Item target) {
        List<RecipeHolder<CraftingRecipe>> out = new ArrayList<>(), recolour = new ArrayList<>();
        String outName = name(target), family = outName.contains("_") ? outName.substring(outName.lastIndexOf('_')) : null;
        recipes: for (RecipeHolder<CraftingRecipe> h : making(level, target)) {
            CraftingRecipe r = h.value();
            if (r.getIngredients().isEmpty()) continue; // special recipes (map cloning, dyes on armor...)
            if (family != null) for (Ingredient ing : r.getIngredients()) for (ItemStack st : ing.getItems()) { // a dye on a bed, wool or carpet: the thing itself in another colour, a way that comes after the wool way (stage 1247: left out, "no crafting recipe for black_wool" with brown wool and black dye on him, live 14:50 12-10)
                String nm = name(st.getItem());
                if (nm.endsWith(family) && !nm.equals(outName)) { recolour.add(h); continue recipes; }
            }
            out.add(h);
        }
        out.addAll(recolour);
        return out;
    }

    public static boolean isBig(CraftingRecipe r) {
        if (r instanceof ShapedRecipe s) return s.getWidth() > 2 || s.getHeight() > 2;
        return r.getIngredients().stream().filter(i -> !i.isEmpty()).count() > 4;
    }

    private static String describe(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        return items.length == 0 ? "something" : name(items[0].getItem()) + (items.length > 1 ? " (or similar)" : "");
    }

    public static String name(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }
}
