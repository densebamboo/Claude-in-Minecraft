package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Crafting;
import com.claudemod.entity.life.Skills;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;

/**
 * How to get a thing from nothing, the way a player works it out in his head: have it? craft it (ingredients first), smelt it
 * (input, fuel and a furnace first), or go get it (the right pickaxe first, then mine, chop or hunt). Turns one wish ("an iron
 * pickaxe") into the ordered skill steps that get there, against what he's carrying right now. The steps are the ordinary
 * skills, so a mine is still dug in its pattern and a tree still comes down whole: this only decides what to do, never how.
 * Anything beyond him for now (the nether) comes back as a plain reason instead of a plan.
 */
public final class Procure {
    private Procure() {}

    /** The steps, in order; or why there is no way (steps empty). */
    public record Plan(List<Skills.Step> steps, String problem, Map<Item, Integer> fromChests) { // fromChests: what it counts on from his chests (his ledger), for the fetch line
        public Plan(List<Skills.Step> steps, String problem) { this(steps, problem, Map.of()); }
    }

    /** Where a raw thing comes from: a skill and its target, the pickaxe tier it takes (-1 none), or a reason he can't yet. */
    private record Source(String skill, String target, int tier, String notYet) {}

    private static final Map<Item, Source> SOURCES = new HashMap<>();
    // ponytail: two world sources ride in the plan's item counts under items he never carries, so a plan that backs out restores them
    private static final Item HAY_IN_SIGHT = Items.STRUCTURE_VOID, GOLEM_READY = Items.IRON_GOLEM_SPAWN_EGG, VILLAGE_BEDS = Items.BARRIER; // (in sight, or in a village he saw within a walk: the village skills walk there)
    private static final Item[] PICKS = {Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE}; // by tier

    private static void gather(String target, int tier, Item... items) { for (Item i : items) SOURCES.put(i, new Source("collect", target, tier, null)); }
    private static void ore(String target, int tier, Item... items) { for (Item i : items) SOURCES.put(i, new Source("strip_mine", target, tier, null)); }
    private static void hunt(String drop, Item... items) { for (Item i : items) SOURCES.put(i, new Source("collect", drop, -1, null)); }
    private static void fight(String mob, Item... items) { for (Item i : items) SOURCES.put(i, new Source("fight", mob, -1, null)); }
    private static void notYet(String why, Item... items) { for (Item i : items) SOURCES.put(i, new Source(null, null, -1, why)); }

    static {
        gather("logs", -1, Items.OAK_LOG, Items.SPRUCE_LOG, Items.BIRCH_LOG, Items.JUNGLE_LOG, Items.ACACIA_LOG, Items.DARK_OAK_LOG, Items.MANGROVE_LOG, Items.CHERRY_LOG);
        gather("cobblestone", 0, Items.COBBLESTONE, Items.COBBLED_DEEPSLATE);
        gather("dirt", -1, Items.DIRT);
        gather("sand", -1, Items.SAND);
        gather("gravel", -1, Items.GRAVEL, Items.FLINT);
        SOURCES.put(Items.OBSIDIAN, new Source("make_obsidian", "obsidian", 3, null)); // made at lava (water over it, a diamond pick): never a portal's frame (04:55)
        ore("coal_ore", 0, Items.COAL);
        ore("iron_ore", 1, Items.RAW_IRON);
        ore("copper_ore", 1, Items.RAW_COPPER);
        ore("lapis_ore", 1, Items.LAPIS_LAZULI);
        ore("gold_ore", 2, Items.RAW_GOLD);
        ore("redstone_ore", 2, Items.REDSTONE);
        ore("diamond_ore", 2, Items.DIAMOND);
        ore("emerald_ore", 2, Items.EMERALD);
        hunt("cod", Items.COD); hunt("salmon", Items.SALMON); hunt("chicken", Items.CHICKEN); hunt("feather", Items.FEATHER); /* (feathers are a feather hunt: asked as "collect chicken" it was a food hunt and took salmon for them, live 01:31 12-05, stage 1883) */ // fish and chickens are food sources too: "no way to get cod" with 22 raw cod in his pack never got cooked
        hunt("beef", Items.BEEF); hunt("leather", Items.LEATHER); hunt("porkchop", Items.PORKCHOP); hunt("mutton", Items.MUTTON); hunt("rabbit", Items.RABBIT); /* (the hunt knows rabbits, the kit cooks them: "obtain cooked_rabbit" was "no way to get rabbit" with rabbits round him and no cow for 350 blocks, live 20:16:57 and 20:21:33 12-05, stage 1911) */
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values()) hunt(c.getName() + "_wool", net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(c.getName() + "_wool"))); // any colour of wool comes off a sheep of that colour, never through a dye hunt("chicken", Items.CHICKEN); hunt("feather", Items.FEATHER);
        fight("spider", Items.SPIDER_EYE); fight("skeleton", Items.BONE); fight("zombie", Items.ROTTEN_FLESH);
        SOURCES.put(Items.STRING, new Source("get_string", "string", -1, null));
        SOURCES.put(Items.ARROW, new Source("get_arrows", "arrow", -1, null)); // the same shape: his chest, a skeleton he senses and is fit for, flint and feathers crafted, else it waits (never "fight skeleton 24" by day) // what's to hand (a cobweb in sight, a spider he senses and is fit for, his chest a short walk off), else it waits: never a fight queued with no spider about, never a daylight hunt (live 13:05)
        fight("creeper", Items.GUNPOWDER); fight("slime", Items.SLIME_BALL);
        SOURCES.put(Items.ENDER_PEARL, new Source("ender_pearls", "ender_pearl", -1, null)); // the pearl hunt (gear check, dusk wait, search): "fight enderman" only looked 24 blocks round, 01:55
        SOURCES.put(Items.BLAZE_ROD, new Source("blaze_rods", "blaze_rod", -1, null)); // a fortress's blazes, fought from cover (FortressFight.blazeRods)
        SOURCES.put(Items.NETHER_WART, new Source("loot", "fortress", -1, null)); // a fortress's ripe wart, with its chests
        notYet("the nether (build_portal, then enter_portal: past the portal there's no nether work yet)", Items.NETHERRACK, Items.QUARTZ, Items.GLOWSTONE_DUST,
                Items.ANCIENT_DEBRIS, Items.SOUL_SAND, Items.GHAST_TEAR, Items.MAGMA_CREAM);
        notYet("the end, and there's no way there yet", Items.END_STONE, Items.CHORUS_FRUIT, Items.SHULKER_SHELL, Items.DRAGON_BREATH);
    }

    public static Plan plan(ClaudeEntity g, ServerLevel level, Item target, int count) { return planAll(g, level, Map.of(target, count)); }

    /** Several wants in one trip (a whole kit): the pickaxe, table and furnace are shared, the trips merged. */
    public static Plan planAll(ClaudeEntity g, ServerLevel level, Map<Item, Integer> wants) {
        if (!SOURCES.containsKey(Items.COD)) { hunt("cod", Items.COD); hunt("salmon", Items.SALMON); } // (live: the static block above doesn't re-run on a hot push)
        if (!SOURCES.containsKey(Items.CHICKEN)) hunt("chicken", Items.CHICKEN); hunt("feather", Items.FEATHER); /* (feathers are a feather hunt: asked as "collect chicken" it was a food hunt and took salmon for them, live 01:31 12-05, stage 1883) */
        if (SOURCES.get(Items.STRING) == null || !"get_string".equals(SOURCES.get(Items.STRING).skill())) SOURCES.put(Items.STRING, new Source("get_string", "string", -1, null)); // (live: the static block doesn't re-run on a hot push)
        if (SOURCES.get(Items.ARROW) == null || !"get_arrows".equals(SOURCES.get(Items.ARROW).skill())) SOURCES.put(Items.ARROW, new Source("get_arrows", "arrow", -1, null));
        if (SOURCES.get(Items.BLAZE_ROD) == null || !"blaze_rods".equals(SOURCES.get(Items.BLAZE_ROD).skill())) { SOURCES.put(Items.BLAZE_ROD, new Source("blaze_rods", "blaze_rod", -1, null)); SOURCES.put(Items.NETHER_WART, new Source("loot", "fortress", -1, null)); } if (SOURCES.get(Items.ENDER_PEARL) == null || !"ender_pearls".equals(SOURCES.get(Items.ENDER_PEARL).skill())) SOURCES.put(Items.ENDER_PEARL, new Source("ender_pearls", "ender_pearl", -1, null)); // (live: the static block doesn't re-run on a hot push)
        Solver s = new Solver(g, level);
        if (s.golemMaybeD >= 0) { Solver dry = new Solver(g, level); dry.golemTrip = false; for (Map.Entry<Item, Integer> e : wants.entrySet()) if (dry.need(e.getKey(), e.getValue(), Set.of(), 0) != null) break; // the iron the whole plan wants, the golem left out: its trip is priced against that, not the first piece's share (D2D review 152442-23, live 15:23:59 11-11: "1 iron" priced, 23 wanted; stage 1562)
          s.ironTotal = dry.steps.stream().filter(st -> st.skill().equals("smelt") && st.target().equals("iron_ingot")).mapToInt(Skills.Step::count).sum(); }
        for (Map.Entry<Item, Integer> e : wants.entrySet()) {
            String problem = s.need(e.getKey(), e.getValue(), Set.of(), 0);
            if (problem != null) return new Plan(List.of(), problem);
            if (e.getKey() instanceof PickaxeItem) s.have.merge(e.getKey(), e.getValue(), Integer::sum); // a pick he's to hold is the plan's tool too: the kit's iron pick mines its diamonds (live 13:25 11-29: two iron picks planned; stage 1820)
        }
        List<Skills.Step> out = merge(s.steps);
        // strip_mine reads its count as the total held (bag + chests), the solver gives the shortfall: "strip_mine diamond_ore 1" with 4 held said "done" and the helmet craft failed (live 23:14)
        out.replaceAll(st -> !st.skill().equals("strip_mine") ? st : new Skills.Step(st.skill(), st.target(), st.count() + SOURCES.entrySet().stream()
                .filter(e -> "strip_mine".equals(e.getValue().skill()) && st.target().equals(e.getValue().target())).mapToInt(e -> s.start.getOrDefault(e.getKey(), 0)).sum()));
        return new Plan(out, null, s.fromChests(g));
    }

    /** "collect logs 3, craft stick 2, craft wooden_pickaxe 1" */
    public static String describe(List<Skills.Step> steps) {
        StringBuilder sb = new StringBuilder();
        for (Skills.Step st : steps) sb.append(sb.length() == 0 ? "" : ", ").append(st.skill()).append(' ').append(st.target()).append(' ').append(st.count());
        return sb.toString();
    }

    /** The same skill for the same thing twice (sticks for two tools) is one trip: summed into the first time it comes up. */
    static List<Skills.Step> merge(List<Skills.Step> raw) {
        // ponytail: merging a craft forward is safe as long as its inputs' first trip is earlier too (true for how need() walks);
        // where it isn't, the craft skill re-plans the shortfall on the spot, so nothing is lost
        List<Skills.Step> out = new ArrayList<>();
        for (Skills.Step st : raw) {
            int at = -1;
            for (int i = 0; i < out.size(); i++) if (out.get(i).skill().equals(st.skill()) && out.get(i).target().equals(st.target())) { at = i; break; }
            if (at < 0) out.add(st);
            else out.set(at, new Skills.Step(st.skill(), st.target(), out.get(at).count() + st.count()));
        }
        return out;
    }

    private static final class Solver {
        private final ServerLevel level;
        private final ClaudeEntity g;
        private Map<Item, Integer> have = new HashMap<>(); // what's in his pockets, used up as the plan spends it
        private boolean table, furnace;
        final List<Skills.Step> steps = new ArrayList<>();

        Solver(ClaudeEntity g, ServerLevel level) {
            this.level = level; this.g = g;
            for (int i = 0; i < g.inventory.items.getContainerSize(); i++) {
                ItemStack s = g.inventory.items.getItem(i);
                if (!s.isEmpty()) have.merge(s.getItem(), s.getCount(), Integer::sum);
            }
            pocket.putAll(have);
            ClaudeLife.stored(g, level).forEach((k, v) -> have.merge(k, v, Integer::sum));
            have.put(Items.STRING, pocket.getOrDefault(Items.STRING, 0)); have.put(Items.ARROW, pocket.getOrDefault(Items.ARROW, 0)); // (arrows too: get_arrows fetches) // string in his chests is get_string's to fetch (a short walk, or any once the bow's a must): 1 string 313 blocks off was counted, and the craft walked there for it
            start.putAll(have); // his chests and furnaces count too (the craft/smelt skills fetch from them): no "mine 1 more ore" with 15 ingots in the chest
            // his own stations a walk off count too (the craft walks back to them): he climbed out of his mine at y -58 for a log to make a table, his mine's table 20 blocks down the tunnel
            boolean ownTable = false, ownFurnace = false;
            // priced by what he carries, no distance cutoff: with the stuff for one on him a new one is made on the spot; without it, his own stations count wherever they are (the trip home is needed for the stuff anyway).
            // (live 14:12 11-05: 6 furnaces and 17 ingots at his nook 86 off, past the old 64: "craft furnace 1", no cobble on him, a pit dug by his house)
            int stoneOn = 0, planksOn = 0; for (var e0 : pocket.entrySet()) { if (new ItemStack(e0.getKey()).is(net.minecraft.tags.ItemTags.STONE_CRAFTING_MATERIALS)) stoneOn += e0.getValue(); if (new ItemStack(e0.getKey()).is(net.minecraft.tags.ItemTags.PLANKS)) planksOn += e0.getValue(); }
            for (net.minecraft.core.BlockPos p : g.myStations) { if (!level.isLoaded(p)) continue;
                if (level.getBlockState(p).is(Blocks.CRAFTING_TABLE) && planksOn < 4) ownTable = true; if (level.getBlockState(p).is(Blocks.FURNACE) && (stoneOn < 8 || p.distSqr(g.blockPosition()) <= Math.pow(com.claudemod.entity.life.Weights.w("procure.own_furnace_walk", 32), 2))) ownFurnace = true; } // (a short walk to his own beats a new one even with the stone on him: 19 off, "craft furnace 1" walked him to his table 10 from it, "done: there's already a furnace", D2D 161338-14)
            String mode = g.pref("village_mode", "useful"); // a village he saw, out of sight: its hay, golem and beds count too, the nearest worthwhile one (the user 11-04)
            var vil = ClaudeLife.knownVillage(g, "village_iron", level);
            int bales0 = ClaudeLife.villageHayInSight(g, level); if (bales0 == 0 && ClaudeLife.knownVillage(g, "village_food", level) != null) bales0 = mode.equals("raid") ? 8 : 4;
            if (bales0 > 0) have.put(HAY_IN_SIGHT, bales0); // a village's bales and golem, counted like items so a plan that backs out puts them back
            if (ClaudeLife.golemReady(g, level) != null) have.put(GOLEM_READY, 1);
            else if (vil != null && ClaudeLife.golemFit(g)) { have.put(GOLEM_READY, 1); golemMaybeD = Math.sqrt(vil.nearestCell(g.position()).distToCenterSqr(g.position())); } // a village he saw, no golem seen: its golem priced with the odds there is one (need)
            if (vil != null && (mode.equals("useful") || mode.equals("raid"))) have.put(VILLAGE_BEDS, 6); // (beds are his to take, the user; a guest leaves them)
            table = ownTable || ClaudeLife.findNear(level, g.blockPosition(), 16, b -> b.is(Blocks.CRAFTING_TABLE)) != null || have.getOrDefault(Items.CRAFTING_TABLE, 0) > 0;
            furnace = ownFurnace || ClaudeLife.findNear(level, g.blockPosition(), 16, b -> b.is(Blocks.FURNACE)) != null || have.getOrDefault(Items.FURNACE, 0) > 0;
        }

        private int ironTotal; // the iron to smelt for the whole plan, no golem (planAll's dry run)
        private double golemMaybeD = -1; private Boolean golemTrip; // a remembered village's golem, none seen: how far the village is (-1: none, or a golem in sight)
        private final Map<Item, Integer> pocket = new HashMap<>(), start = new HashMap<>();
        /** What the plan used past his pockets that his chests hold (by his ledger). */
        Map<Item, Integer> fromChests(ClaudeEntity g) {
            Map<Item, Integer> out = new java.util.LinkedHashMap<>();
            for (var e : ClaudeLife.stored(g, level).entrySet()) { // (his furnaces' done output too, as 'have' counts it: 5 cooked salmon in his furnace were planned on and never fetched, review 77, stage 1173)
                int used = start.getOrDefault(e.getKey(), 0) - have.getOrDefault(e.getKey(), 0) - pocket.getOrDefault(e.getKey(), 0), d = Math.min(e.getValue(), used);
                if (d > 0) out.put(e.getKey(), d);
            }
            return out;
        }

        /** Gets n of item into the plan. Null when it worked, else why not. */
        String need(Item item, int n, Set<Item> path, int depth) {
            int h = have.getOrDefault(item, 0);
            int take = Math.min(h, n);
            if (take > 0) have.put(item, h - take);
            n -= take;
            if (n == 0) return null;
            if (item == Items.BREAD && have.getOrDefault(HAY_IN_SIGHT, 0) > 0) { // a village's hay bales in sight: one village_food (the bales, the wheat, the bread), 3 a bale
                int bales = have.remove(HAY_IN_SIGHT);
                steps.add(new Skills.Step("village_food", "", bales));
                n -= Math.min(n, bales * 3);
                if (n == 0) return null;
            }
            if (item == Items.IRON_INGOT && have.getOrDefault(GOLEM_READY, 0) > 0 && golemMaybeD >= 0 && golemTrip == null) { // no golem seen there: the trip against the mine, by the iron it's likely to give (D2D review 67, live 11:31:54 11-11: 98 blocks to a village for a golem never seen, none there; stages 629, 630)
                double odds = com.claudemod.entity.life.Weights.w("village.golem_odds", 0.8), e = odds * com.claudemod.entity.life.Weights.w("golem.iron", 4), perIron = com.claudemod.entity.life.Weights.w("procure.item_s", 3) + com.claudemod.entity.life.Weights.w("procure.smelt_s", 10);
                int nAll = Math.max(n, ironTotal); // (the whole plan's: the mine trip comes anyway once it wants more than the golem gives)
                var bp = g.blueprint; net.minecraft.core.BlockPos door = bp != null && !bp.isEmpty() ? bp.entrance : g.stairStart, face = bp != null && !bp.isEmpty() ? bp.face() : null;
                double mineWay = door == null ? 0 : Math.sqrt(door.distSqr(g.blockPosition())) + (face == null ? 0 : Math.sqrt(face.distSqr(door))); // to its door, then in to its face, as seenOreFirst prices it (D2D review 152940-38, live 15:25:11 11-11: "mine it ~119 s" by the stairs, the iron 471 off down it; stage 1562)
                double mineTrip = com.claudemod.entity.life.Weights.w("procure.mine_s", 60) + 2 * mineWay / com.claudemod.entity.life.Decide.sprint();
                double villageS = 2 * golemMaybeD / com.claudemod.entity.life.Decide.sprint() + com.claudemod.entity.life.Weights.w("golem.fight_s", 40) + Math.max(0, nAll - e) * perIron + (nAll > e ? mineTrip : 0), mineS = nAll * perIron + mineTrip;
                var pick = com.claudemod.entity.life.Decide.choose(g, "village.golem", nAll + " iron, a village " + (int) golemMaybeD + " off, no golem seen there", true, List.of(
                    com.claudemod.entity.life.Decide.Option.of("its golem", villageS, "there and back, ~" + String.format("%.1f", e) + " iron at " + Math.round(odds * 100) + "% odds of a golem" + (nAll > e ? ", the rest mined" : "")),
                    com.claudemod.entity.life.Decide.Option.of("mine it", mineS, nAll + " ore mined and smelted, " + (int) mineWay + " to its face")));
                golemTrip = pick != null && pick.name().equals("its golem"); // (asked once a plan: a back-out restores what he has, never the question)
            }
            if (item == Items.IRON_INGOT && have.getOrDefault(GOLEM_READY, 0) > 0 && !Boolean.FALSE.equals(golemTrip)) { // a golem in sight he's fit to fight: 3-5 iron from the 3-high tower beside it, quicker than any strip mine
                have.remove(GOLEM_READY);
                steps.add(new Skills.Step("village_iron", "", 1));
                n -= Math.min(n, 3);
                if (n == 0) return null;
            }
            if (have.getOrDefault(VILLAGE_BEDS, 0) > 0 && new ItemStack(item).is(ItemTags.BEDS)) { // a village's beds, unless he has the wool for one already
                int wool = 0; for (var e : have.entrySet()) if (new ItemStack(e.getKey()).is(ItemTags.WOOL)) wool += e.getValue();
                if (wool < 3 * n) { int b = Math.min(n, have.remove(VILLAGE_BEDS)); steps.add(new Skills.Step("village_beds", "", b)); n -= b; if (n == 0) return null; }
            }
            if (depth > 8 || path.contains(item)) return "no way to get " + Crafting.name(item);
            Set<Item> deeper = new HashSet<>(path);
            deeper.add(item);
            if (item == Items.COAL && !coalEither && !path.contains(Items.CHARCOAL)) { coalEither = true; try { return needAny(Ingredient.of(Items.COAL, Items.CHARCOAL), n, path, depth); } finally { coalEither = false; } } // (coal for his kit, a torch or a furnace: charcoal does the same job, so the cheaper of the two in his time. The kit's "32 coal" went straight to a mine trip, charcoal never weighed: live 22:49 12-05, stage 1917)
            Source src = SOURCES.get(item);
            if (src != null) {
                if (src.notYet() != null) return Crafting.name(item) + " comes from " + src.notYet();
                if ("strip_mine".equals(src.skill()) && level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return Crafting.name(item) + " comes from his mine in the overworld (strip_mine " + src.target() + "): through the portal first"; // (D2D review 23 11-07: obtain flint_and_steel in the Nether planned "strip_mine iron_ore 1" and failed at once, his mine a world away)
                if (src.tier() >= 0) { String r = needPickaxe(src.tier(), deeper, depth + 1); if (r != null) return r; }
                steps.add(new Skills.Step(src.skill(), src.target(), n)); // (the skill brings in at least n; nothing counted on beyond that)
                return null;
            }
            String why = null;
            for (RecipeHolder<CraftingRecipe> holder : Crafting.recipesFor(level, item)) { // (a recolour, a dye on another colour's wool, bed or carpet, comes after the wool way: Crafting.recipesFor's order, stage 1247)
                CraftingRecipe r = holder.value();
                int out = Math.max(1, r.getResultItem(level.registryAccess()).getCount());
                int crafts = (n + out - 1) / out;
                Map<Item, Integer> snap = new HashMap<>(have); boolean table1 = table, furnace1 = furnace; // a table or furnace planned in a way that fails is not planned (the nugget way planned the furnace, failed, and the smelt then had none: live plans smelted with no furnace)
                int mark = steps.size();
                String rr = Crafting.isBig(r) ? needTable(deeper, depth + 1) : null;
                if (rr == null) for (Ingredient ing : r.getIngredients()) {
                    if (ing.isEmpty()) continue;
                    rr = needAny(ing, crafts, deeper, depth + 1);
                    if (rr != null) break;
                }
                if (rr == null) {
                    steps.add(new Skills.Step("craft", Crafting.name(item), crafts * out)); // what the crafts make (the skill's count is items), so merged trips add up right
                    if (crafts * out > n) have.merge(item, crafts * out - n, Integer::sum); // the extra sticks stay in his pocket
                    return null;
                }
                have = snap; table = table1; furnace = furnace1;
                steps.subList(mark, steps.size()).clear();
                if (why == null) why = rr;
            }
            for (var holder : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
                var r = holder.value();
                if (!r.getResultItem(level.registryAccess()).is(item) || r.getIngredients().isEmpty()) continue;
                ItemStack[] notGear = java.util.Arrays.stream(r.getIngredients().get(0).getItems()).filter(st -> !st.isDamageableItem()).toArray(ItemStack[]::new);
                if (notGear.length == 0) continue; // (never his gear into the furnace: live 13:17 World 15 his iron swords smelted into nuggets for a shield; per item, since the nugget recipe also takes horse armour: live 07:00 11-11 his spare armour planned into nuggets for a sword, stage 857)
                Map<Item, Integer> snap = new HashMap<>(have); boolean table1 = table, furnace1 = furnace; // a table or furnace planned in a way that fails is not planned (the nugget way planned the furnace, failed, and the smelt then had none: live plans smelted with no furnace)
                int mark = steps.size();
                String rr = needFurnace(deeper, depth + 1);
                if (rr == null) rr = needAny(Ingredient.of(notGear), n, deeper, depth + 1);
                if (rr == null) rr = needFuel(n, deeper, depth + 1);
                if (rr == null) {
                    steps.add(new Skills.Step("smelt", Crafting.name(item), n));
                    return null;
                }
                have = snap; table = table1; furnace = furnace1;
                steps.subList(mark, steps.size()).clear();
                if (why == null || rr.contains("through the portal")) why = rr; // (the ore's in his overworld mine: that says more than a craft way that failed)
            }
            if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft")) /* (vanilla's raw things have their own ways above, each with its why: only another mod's go by the loot tables) */ { Knowledge.Raw raw = Knowledge.source(level, item); // no recipe gets it: what the game's own loot tables say gives it (a block dug up with the pick its tags ask, a mob that drops it), so another mod's ore or drop is a source like any other (the user 12-04: universal mod support; stage 1830)
              if (raw != null) {
                  if (raw.tier() >= 0) { String r = needPickaxe(raw.tier(), deeper, depth + 1); if (r != null) return r; }
                  boolean mine = raw.block() != null && Knowledge.oreY(level, raw.block()) != null && Hands.seen(g, level, raw.block(), 24, 1).isEmpty(); // (an ore: what shows is dug where it shows; with none showing, his mine at the level its ore features put it)
                  steps.add(new Skills.Step(mine ? "strip_mine" : raw.skill(), raw.target(), n));
                  com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] {} has no recipe that works{}: from the loot tables, {} -> {} {} (Procure.need)", Crafting.name(item), why == null ? "" : " (" + why + ")", raw.how(), raw.skill(), raw.target());
                  return null; } }
            return why != null ? why : "no way to get " + Crafting.name(item);
        }

        /** One of the things a recipe slot accepts (any plank, any log): what he has first, then whatever can be got. */
        private String needAny(Ingredient ing, int n, Set<Item> path, int depth) {
            List<Item> options = new ArrayList<>();
            for (ItemStack s : ing.getItems()) if (have.getOrDefault(s.getItem(), 0) > 0) options.add(s.getItem());
            for (ItemStack s : ing.getItems()) if (!options.contains(s.getItem())) options.add(s.getItem());
            String why = null;
            Map<Item, Integer> snap0 = new HashMap<>(have), okHave = null; List<Skills.Step> okSteps = null; Item okOpt = null; double okS = 0; List<com.claudemod.entity.life.Decide.Option> priced = new ArrayList<>();
            boolean table0 = table, furnace0 = furnace, okTable = false, okFurnace = false; // (a table planned in an option that's dropped isn't planned)
            int mark = steps.size();
            for (Item opt : options) {
                have = new HashMap<>(snap0); table = table0; furnace = furnace0;
                steps.subList(mark, steps.size()).clear();
                String r = need(opt, n, path, depth);
                if (r == null) {
                    double fetchS = chestDrawS(snap0); // (his chest's stock needs no step, but it is a walk: live 00:57 12-10 "craft oak_planks 8 (fetching 3 oak_log 516 blocks off)" with 64 spruce logs on him; stage 1995)
                    int chestPart = snap0.getOrDefault(opt, 0) - Math.max(0, pocket.getOrDefault(opt, 0) - (start.getOrDefault(opt, 0) - snap0.getOrDefault(opt, 0))); // (what of it is left in his chests, his pockets taken first)
                    if (fetchS > 0 && chestPart > 0) { // his chests' stock of it is a walk: made from what he carries may be shorter (live World 18, every phase: 197-, 294- and 359-block walks for one iron ingot for a shield, raw iron and a furnace by him; stage 1282)
                        Map<Item, Integer> haveC = have; List<Skills.Step> stepsC = new ArrayList<>(steps.subList(mark, steps.size())); boolean tC = table, fC = furnace;
                        double secC = tripS(stepsC, steps.subList(0, mark)) + fetchS;
                        have = new HashMap<>(snap0); have.merge(opt, -chestPart, Integer::sum); table = table0; furnace = furnace0; steps.subList(mark, steps.size()).clear();
                        String r2 = need(opt, n, path, depth);
                        double sec2 = Double.MAX_VALUE, fetch2 = 0;
                        if (r2 == null) { have.merge(opt, chestPart, Integer::sum); fetch2 = chestDrawS(snap0); sec2 = tripS(steps.subList(mark, steps.size()), steps.subList(0, mark)) + fetch2; }
                        if (sec2 < secC) { com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] {} made here (~{} s: {}), not fetched from his chest (~{} s) (Procure.needAny)", Crafting.name(opt), (int) sec2, describe(steps.subList(mark, steps.size())), (int) secC); fetchS = fetch2; }
                        else { have = haveC; table = tC; furnace = fC; steps.subList(mark, steps.size()).clear(); steps.addAll(stepsC); }
                    }
                    boolean trip = fetchS > 0 || steps.subList(mark, steps.size()).stream().anyMatch(s -> !s.skill().equals("craft") && !s.skill().equals("smelt"));
                    if (!trip) { // made from what he carries: this one (the tag's first, oak planks, sent him 217 blocks up for a log with 46 birch logs on him)
                        if (okOpt != null) com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] {} for it from what he carries, not {} ({}) (Procure.needAny)", Crafting.name(opt), Crafting.name(okOpt), describe(okSteps));
                        return null;
                    }
                    List<Skills.Step> mine = steps.subList(mark, steps.size()); double sec = tripS(mine, steps.subList(0, mark)) + fetchS;
                    priced.add(com.claudemod.entity.life.Decide.Option.of(Crafting.name(opt), sec, describe(mine)));
                    if (okOpt == null || sec < okS) { okHave = new HashMap<>(have); okSteps = new ArrayList<>(mine); okOpt = opt; okTable = table; okFurnace = furnace; okS = sec; }
                    continue;
                }
                if (why == null) why = r;
            }
            have = snap0; table = table0; furnace = furnace0;
            steps.subList(mark, steps.size()).clear();
            if (okOpt != null) { // every way needs a trip: the cheapest in his time (D2D review 080206 11-07: the torch coal went to a 322-block walk to his coal tunnel, charcoal off the log trip already planned never weighed)
                if (priced.size() > 1 && !priced.get(0).name().equals(Crafting.name(okOpt))) com.claudemod.entity.life.Decide.choose(g, "procure.trip", n + " " + Crafting.name(options.get(0)) + " or the like", true, priced);
                have = okHave; table = okTable; furnace = okFurnace; steps.addAll(okSteps); return null; }
            return why != null ? why : "nothing fits";
        }

        /** Seconds of walk to his chests for what this option took past his pockets since before (the nearest chest with it, by his ledger); 0: all from his pockets. */
        private double chestDrawS(Map<Item, Integer> before) {
            double s = 0;
            for (Map.Entry<Item, Integer> e : start.entrySet()) {
                Item k = e.getKey(); int chestOnly = e.getValue() - pocket.getOrDefault(k, 0), now = have.getOrDefault(k, 0);
                if (chestOnly <= 0 || now >= before.getOrDefault(k, 0) || now >= chestOnly) continue; // (none stored, untouched, or still within what he carries)
                var at = com.claudemod.entity.life.ChestLedger.where(g, level, x -> x.is(k));
                s = Math.max(s, 1 + (at.isEmpty() ? 0 : at.get(0).dist()) / com.claudemod.entity.life.Weights.w("supply.walk_blocks_per_s", 4.5));
            }
            return s;
        }
        /** Seconds a way's steps cost him: a trip the plan has already (same skill, same thing) only its extra items, a fresh one its walk too; a mine trip the walk to his mine and back. */
        private double tripS(List<Skills.Step> way, List<Skills.Step> before) {
            double sec = 0; List<Skills.Step> seen = new ArrayList<>(before);
            for (Skills.Step st : way) {
                boolean again = seen.stream().anyMatch(b -> b.skill().equals(st.skill()) && b.target().equals(st.target())); seen.add(st);
                if (st.skill().equals("craft")) continue;
                if (st.skill().equals("smelt")) { sec += st.count() * com.claudemod.entity.life.Weights.w("procure.smelt_s", 10); continue; }
                sec += st.count() * (st.skill().equals("strip_mine") ? mineItemS(st.target()) : com.claudemod.entity.life.Weights.w("procure.item_s", 3));
                if (again) continue;
                sec += st.skill().equals("strip_mine") ? com.claudemod.entity.life.Weights.w("procure.mine_s", 60) + (g.stairStart == null ? 0 : 2 * Math.sqrt(g.stairStart.distSqr(g.blockPosition())) / com.claudemod.entity.life.Decide.sprint())
                        : com.claudemod.entity.life.Weights.w("procure.trip_s", 30);
            }
            return sec;
        }

        /** A pickaxe good enough for the block (the cheapest that is), kept for the rest of the plan. */
        private String needPickaxe(int tier, Set<Item> path, int depth) {
            for (Map.Entry<Item, Integer> e : have.entrySet())
                if (e.getValue() > 0 && e.getKey() instanceof PickaxeItem && tierOf(e.getKey()) >= tier) return null;
            Item pick = PICKS[Math.min(tier, PICKS.length - 1)];
            String r = need(pick, 1, path, depth);
            if (r == null) have.merge(pick, 1, Integer::sum); // a tool is kept, not spent
            return r;
        }

        private static int tierOf(Item pick) {
            for (int i = 0; i < PICKS.length; i++) if (PICKS[i] == pick) return i;
            return pick == Items.NETHERITE_PICKAXE || pick == Items.GOLDEN_PICKAXE ? (pick == Items.GOLDEN_PICKAXE ? 0 : 3) : 0;
        }

        private String needTable(Set<Item> path, int depth) {
            if (table) return null;
            String r = need(Items.CRAFTING_TABLE, 1, path, depth); // the craft skill puts it down when it gets there
            if (r == null) table = true;
            return r;
        }

        private String needFurnace(Set<Item> path, int depth) {
            if (furnace) return null;
            String r = need(Items.FURNACE, 1, path, depth); // the smelt skill puts it down when it gets there
            if (r == null) furnace = true;
            return r;
        }

        private boolean coalEither;
        /** Seconds one of an ore costs him by strip mining at the level his mine works it: a block of branch (procure.branch_block_s) against the ore it shows him there, by how thick the game's own ore features lay it (Knowledge.orePerLayer: ore blocks a chunk holds per layer; procure.mine_shown cells of rock a block of branch shows him, a vein's reach in it). Never under procure.item_s; rock that is no ore is that. (Every ore was 3 s an item whatever it is and wherever it lies: 32 coal at y 16 "~156 s" against charcoal's ~446; live 22:49-23:12 12-05, 23 min of branches and no coal. Stage 1917) */
        private double mineItemS(String target) {
            double base = com.claudemod.entity.life.Weights.w("procure.item_s", 3);
            var rl = net.minecraft.resources.ResourceLocation.tryParse(target);
            net.minecraft.world.level.block.Block ore = rl == null ? Blocks.AIR : net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(rl);
            if (ore == Blocks.AIR) ore = Knowledge.modBlock(target);
            if (ore == null || ore == Blocks.AIR) return base;
            double shown = Knowledge.orePerLayer(level, ore, ClaudeLife.oreLevel(level, target)) / 256.0 * com.claudemod.entity.life.Weights.w("procure.mine_shown", 42);
            return shown <= 0 ? base : Math.max(base, com.claudemod.entity.life.Weights.w("procure.branch_block_s", 4) / shown);
        }
        /** Coal from his pocket first (8 a piece); a small batch burns logs (1.5 each); a big one is worth mining coal for. */
        private String needFuel(int items, Set<Item> path, int depth) {
            int coal = have.getOrDefault(Items.COAL, 0) + have.getOrDefault(Items.CHARCOAL, 0);
            int wantCoal = (items + 7) / 8;
            if (coal >= wantCoal) {
                int fromCoal = Math.min(wantCoal, have.getOrDefault(Items.COAL, 0));
                have.merge(Items.COAL, -fromCoal, Integer::sum);
                have.merge(Items.CHARCOAL, -(wantCoal - fromCoal), Integer::sum);
                return null;
            }
            if (path.contains(Items.CHARCOAL)) return needAny(Ingredient.of(ItemTags.LOGS), (int) Math.ceil(items / 1.5), path, depth); // (the batch is charcoal itself: its fuel is the wood it is made of, never a coal trip to make charcoal)
            if (items > 16) return needAny(Ingredient.of(Items.COAL, Items.CHARCOAL), wantCoal, path, depth); // coal or charcoal, priced (never straight to a mine trip)
            return needAny(Ingredient.of(ItemTags.LOGS), (int) Math.ceil(items / 1.5), path, depth);
        }
    }
}
