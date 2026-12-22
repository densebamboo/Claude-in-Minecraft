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
    public record Plan(List<Skills.Step> steps, String problem, Map<Item, Integer> fromChests, double seconds) { // fromChests: what it counts on from his chests (his ledger), for the fetch line; seconds: what it costs him from here, as the ways are weighed (NaN: not priced)
        public Plan(List<Skills.Step> steps, String problem) { this(steps, problem, Map.of()); }
        public Plan(List<Skills.Step> steps, String problem, Map<Item, Integer> fromChests) { this(steps, problem, fromChests, Double.NaN); }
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
        gather("andesite", 0, Items.ANDESITE); gather("diorite", 0, Items.DIORITE); gather("granite", 0, Items.GRANITE); gather("tuff", 0, Items.TUFF); // (nature's own; by its recipe diorite was "quartz comes from the nether" with twenty of it in sight, 00:31:50 12-22)
        gather("dirt", -1, Items.DIRT);
        gather("sand", -1, Items.SAND);
        gather("gravel", -1, Items.GRAVEL, Items.FLINT);
        gather("sugar_cane", -1, Items.SUGAR_CANE); // (paper for a book: an enchanting table, bookshelves)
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
                Items.ANCIENT_DEBRIS, Items.SOUL_SAND, Items.GHAST_TEAR, Items.MAGMA_CREAM, Items.BLACKSTONE, Items.BASALT);
        notYet("the end, and there's no way there yet", Items.END_STONE, Items.CHORUS_FRUIT, Items.SHULKER_SHELL, Items.DRAGON_BREATH);
    }

    public static Plan plan(ClaudeEntity g, ServerLevel level, Item target, int count) { return planAll(g, level, Map.of(target, count)); }
    /**
     * The step for {@code n} more building blocks where he is (the dragon run's "64 blocks to bridge and wall with"), as obtain reads it: the
     * total on him after. Cobblestone in the Overworld; in the Nether its own stone (netherrack anywhere, blackstone or basalt where seen)
     * priced against home through his portal for cobblestone. Rehearsal s1-5e4c 23:32:28 on 5e4c16ce: "obtain cobblestone x18" in the
     * Nether, "it comes from my mine in the Overworld", round in circles, then 7 min of the rules' fallbacks; stage 2707.
     */
    public static String blocksStep(ClaudeEntity g, ServerLevel level, int n) {
        if (level.dimension() != net.minecraft.world.level.Level.NETHER) return "obtain cobblestone " + (g.inventory.count(s -> s.is(Items.COBBLESTONE)) + n);
        boolean pick = g.inventory.count(s -> s.getItem() instanceof PickaxeItem) > 0; double sprint = com.claudemod.entity.life.Decide.sprint(), each = com.claudemod.entity.life.Weights.w("procure.nether_block_s", 1.0);
        List<com.claudemod.entity.life.Decide.Option> opts = new ArrayList<>();
        opts.add(pick ? com.claudemod.entity.life.Decide.Option.of("netherrack", n * each, "the Nether's own rock, round him anywhere") : com.claudemod.entity.life.Decide.Option.out("netherrack", "no pickaxe on him"));
        for (var b : new net.minecraft.world.level.block.Block[] {Blocks.BLACKSTONE, Blocks.BASALT}) { var at = net.minecraft.core.BlockPos.findClosestMatch(g.blockPosition(), 16, 8, q -> level.getBlockState(q).is(b) && com.claudemod.entity.life.Perception.seesBlock(g, level, q)).orElse(null); String nm = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath();
            opts.add(!pick ? com.claudemod.entity.life.Decide.Option.out(nm, "no pickaxe on him") : at == null ? com.claudemod.entity.life.Decide.Option.out(nm, "none seen within 16") : com.claudemod.entity.life.Decide.Option.of(nm, Math.sqrt(at.distSqr(g.blockPosition())) / sprint + n * each * b.defaultDestroyTime() / Blocks.NETHERRACK.defaultDestroyTime() / 2.5, "seen at " + at.toShortString() + ", harder to dig, ghast-proof")); } // (dearer than netherrack by its hardness, damped: his pick takes both fast)
        var pt = com.claudemod.entity.life.PortalMap.net(g).portals.stream().filter(p0 -> com.claudemod.entity.life.PortalMap.NETHER.equals(p0.dim) && "lit".equals(p0.state)).min(java.util.Comparator.comparingDouble(p0 -> p0.at.distSqr(g.blockPosition()))).orElse(null);
        opts.add(pt == null ? com.claudemod.entity.life.Decide.Option.out("home for cobblestone", "no lit portal of his in the Nether") : com.claudemod.entity.life.Decide.Option.of("home for cobblestone", 2 * (com.claudemod.entity.nav.NetherRoute.priceS(g, g.blockPosition(), pt.at) + com.claudemod.entity.life.Weights.w("highway.portal_s", 8)) + n * com.claudemod.entity.life.Weights.w("procure.item_s", 3), "through his portal at " + pt.at.toShortString() + ", his mine's stone, and back"));
        var pick0 = com.claudemod.entity.life.Decide.choose(g, "nether.blocks", n + " blocks short of " + (g.inventory.count(com.claudemod.entity.life.ClaudeInventory::isBuildingBlock) + n) + " to bridge and wall with", true, opts);
        if (pick0 == null || pick0.name().equals("home for cobblestone")) return pick0 == null ? "" : "enter_portal home 1";
        Item it = pick0.name().equals("blackstone") ? Items.BLACKSTONE : pick0.name().equals("basalt") ? Items.BASALT : Items.NETHERRACK;
        return "obtain " + pick0.name() + " " + (g.inventory.count(s -> s.is(it)) + n);
    }

    /** Several wants in one trip (a whole kit): the pickaxe, table and furnace are shared, the trips merged. */
    public static Plan planAll(ClaudeEntity g, ServerLevel level, Map<Item, Integer> wants) {
        if (!SOURCES.containsKey(Items.COD)) { hunt("cod", Items.COD); hunt("salmon", Items.SALMON); } // (live: the static block above doesn't re-run on a hot push)
        if (!SOURCES.containsKey(Items.CHICKEN)) hunt("chicken", Items.CHICKEN); hunt("feather", Items.FEATHER); /* (feathers are a feather hunt: asked as "collect chicken" it was a food hunt and took salmon for them, live 01:31 12-05, stage 1883) */
        if (SOURCES.get(Items.STRING) == null || !"get_string".equals(SOURCES.get(Items.STRING).skill())) SOURCES.put(Items.STRING, new Source("get_string", "string", -1, null)); // (live: the static block doesn't re-run on a hot push)
        if (SOURCES.get(Items.ARROW) == null || !"get_arrows".equals(SOURCES.get(Items.ARROW).skill())) SOURCES.put(Items.ARROW, new Source("get_arrows", "arrow", -1, null));
        if (SOURCES.get(Items.BLAZE_ROD) == null || !"blaze_rods".equals(SOURCES.get(Items.BLAZE_ROD).skill())) { SOURCES.put(Items.BLAZE_ROD, new Source("blaze_rods", "blaze_rod", -1, null)); SOURCES.put(Items.NETHER_WART, new Source("loot", "fortress", -1, null)); } if (SOURCES.get(Items.ENDER_PEARL) == null || !"ender_pearls".equals(SOURCES.get(Items.ENDER_PEARL).skill())) SOURCES.put(Items.ENDER_PEARL, new Source("ender_pearls", "ender_pearl", -1, null)); // (live: the static block doesn't re-run on a hot push)
        Solver s = new Solver(g, level); long t0 = System.nanoTime(); s.deadline = t0 + (long) (com.claudemod.entity.life.Weights.w("procure.plan_ms", 1000) * 1e6); // (the whole plan runs in one server tick: past this no new way is weighed, the quickest of those weighed taken. Live 09:44:55 12-12: a white bed weighed 1,780,297 needs over 474 s and froze the game; stage 2133)
        if (s.golemMaybeD >= 0) { Solver dry = new Solver(g, level); dry.golemTrip = false; dry.deadline = s.deadline; for (Map.Entry<Item, Integer> e : wants.entrySet()) if (dry.need(e.getKey(), e.getValue(), Set.of(), 0) != null) break; // the iron the whole plan wants, the golem left out: its trip is priced against that, not the first piece's share (D2D review 152442-23, live 15:23:59 11-11: "1 iron" priced, 23 wanted; stage 1562)
          s.ironTotal = dry.steps.stream().filter(st -> st.skill().equals("smelt") && st.target().equals("iron_ingot")).mapToInt(Skills.Step::count).sum(); }
        for (Map.Entry<Item, Integer> e : wants.entrySet()) {
            String problem = s.need(e.getKey(), e.getValue(), Set.of(), 0);
            if (System.nanoTime() - t0 > 250_000_000L) com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] a slow plan: {} x{} took {} ms over {} needs weighed ({} of them known already){} (Procure.planAll)", Crafting.name(e.getKey()), e.getValue(), (System.nanoTime() - t0) / 1_000_000, s.needs, s.hits, problem == null ? "" : ", no way: " + problem);
            if (problem != null) return new Plan(List.of(), problem);
            if (e.getKey() instanceof PickaxeItem) s.have.merge(e.getKey(), e.getValue(), Integer::sum); // a pick he's to hold is the plan's tool too: the kit's iron pick mines its diamonds (live 13:25 11-29: two iron picks planned; stage 1820)
        }
        List<Skills.Step> out = merge(s.steps); final double seconds = s.tripS(out, List.of()) + s.chestDrawS(s.start);
        // strip_mine reads its count as the total held (bag + chests), the solver gives the shortfall: "strip_mine diamond_ore 1" with 4 held said "done" and the helmet craft failed (live 23:14)
        out.replaceAll(st -> !st.skill().equals("strip_mine") ? st : new Skills.Step(st.skill(), st.target(), st.count() + SOURCES.entrySet().stream()
                .filter(e -> "strip_mine".equals(e.getValue().skill()) && st.target().equals(e.getValue().target())).mapToInt(e -> s.start.getOrDefault(e.getKey(), 0)).sum()));
        // collect reads its count as the total he wants on him (ClaudeLife.collectItem), the solver gives the shortfall: what he carries of it and what the plan takes of it from his chests go on top, the chests' fetched first and only the rest dug. Live 13:48-15:37 12-12 World 20: "collect cobblestone 16" with 41 on him said "done: already have 156" (his cobbled deepslate counted too), the craft ran short, round after round ("craft cobblestone_stairs keeps failing"; stage 2310)
        final Map<Item, Integer> fc = s.fromChests(g); out.replaceAll(st -> { Item it = st.skill().equals("collect") ? ClaudeLife.collectItem(st.target()) : null; return it == null ? st : new Skills.Step(st.skill(), st.target(), st.count() + s.pocket.getOrDefault(it, 0) + fc.getOrDefault(it, 0)); });
        return new Plan(out, null, fc, seconds);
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

    private static Object smeltingFor; private static Map<Item, List<RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe>>> smeltingBy = Map.of();
    /** The furnace recipes by what they make, read once per data load (each need walked them all; with other mods in that is thousands, hundreds of times a plan: the pack benchmark, request 107). */
    private static List<RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe>> smelting(ServerLevel level, Item item) {
        var rm = level.getRecipeManager();
        if (smeltingFor != rm) { Map<Item, List<RecipeHolder<net.minecraft.world.item.crafting.SmeltingRecipe>>> m = new HashMap<>();
            for (var h : rm.getAllRecipesFor(RecipeType.SMELTING)) m.computeIfAbsent(h.value().getResultItem(level.registryAccess()).getItem(), k -> new ArrayList<>()).add(h);
            smeltingBy = m; smeltingFor = rm; }
        return smeltingBy.getOrDefault(item, List.of());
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
                if (level.getBlockState(p).is(Blocks.CRAFTING_TABLE) && planksOn < 4) ownTable = true; if (level.getBlockState(p).is(Blocks.FURNACE) && (stoneOn < 8 || 2 * Math.sqrt(p.distSqr(g.blockPosition())) / 5.6 <= ClaudeLife.ownFurnaceS(g))) ownFurnace = true; } // (the walk to his own and back priced against making one, as goToStation prices them, never a cutoff: 50 off his two, a table and a furnace made in the field for 2 salmon, rehearsal s1-5c1c 13:36:04; stage 2601) // (a short walk to his own beats a new one even with the stone on him: 19 off, "craft furnace 1" walked him to his table 10 from it, "done: there's already a furnace", D2D 161338-14)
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

        long deadline = Long.MAX_VALUE; private boolean late; // (past the plan's time: the ways weighed so far are all it weighs)
        int needs; private static final Set<String> SAID = java.util.concurrent.ConcurrentHashMap.newKeySet(); // (a way or a raw source is logged once a session, and again when it comes out otherwise: with 160 mods in, a plan logged a line for each of dozens of logs and ores, every plan)
        // how many needs this plan weighed; the raw sources it has logged (once each)
        /** One way to a thing as tried: what it left him, its steps, his time for it, and whether it takes a trip (anything past crafting and smelting what he carries). */
        private record Way(Map<Item, Integer> have, boolean table, boolean furnace, List<Skills.Step> steps, double sec, boolean trip) {}
        private Way wayNow(int mark, Map<Item, Integer> snap) {
            double fetch = chestDrawS(snap); List<Skills.Step> mine = new ArrayList<>(steps.subList(mark, steps.size()));
            return new Way(new HashMap<>(have), table, furnace, mine, tripS(mine, steps.subList(0, mark)) + fetch, fetch > 0 || mine.stream().anyMatch(s -> !s.skill().equals("craft") && !s.skill().equals("smelt")));
        }
        /** A thing that stays in the grid when a craft is done with it (a mod's hammer, a stone that transmutes: the game's own crafting remainder): one does for any number of crafts, and he keeps it. */
        private static boolean stays(Item i) { ItemStack s = new ItemStack(i); return s.hasCraftingRemainingItem() && s.getCraftingRemainingItem().is(i); }
        private boolean noTrip; private final Map<String, Boolean> showsNow = new HashMap<>(); // (noTrip: inside a raw thing's crafts, where only a way with no trip counts: a branch that comes to one stops there)
        /** One of what the step is after shows round him now (the block within 24, the mob alive in his sight): no search for it, the walk over. */
        private boolean shows(Skills.Step st) {
            Boolean k = showsNow.get(st.skill() + " " + st.target()); if (k != null) return k;
            boolean y = false;
            if (st.skill().equals("collect")) { var bl = Knowledge.block(st.target()); if (bl != null) { Boolean sn = seenNow.get(bl); if (sn == null) { sn = Hands.anySeen(g, level, bl, 24); seenNow.put(bl, sn); } y = sn; } }
            else if (st.skill().equals("fight")) { var et = Knowledge.entity(st.target()); y = et != null && !level.getEntities(et, g.getBoundingBox().inflate(24, 8, 24), x -> x.isAlive() && g.hasLineOfSight(x)).isEmpty(); }
            showsNow.put(st.skill() + " " + st.target(), y); return y;
        }
        /** His pack holds something for every slot of the recipe (how many is the way's own count). */
        private boolean onHand(CraftingRecipe r, Map<Item, Integer> hv) {
            for (Ingredient ing : r.getIngredients()) { if (ing.isEmpty()) continue; boolean any = false; for (ItemStack o : ing.getItems()) if (hv.getOrDefault(o.getItem(), 0) > 0) { any = true; break; } if (!any) return false; }
            return true;
        }
        private final Map<net.minecraft.world.level.block.Block, Boolean> seenNow = new HashMap<>(); // (what shows of a block round him, looked up once a plan)

        // The same need from the same state comes up over and over (a pickaxe for each of ten kinds of stone a furnace takes, a table for each plank): worked out once a plan.
        // An answer holds wherever the state is the same (what he has, the steps so far), the things it asked the path of stand on the path as they did, and the depth limit cuts it no differently.
        private record Key(Item item, int n, Map<Item, Integer> have, boolean table, boolean furnace, List<Skills.Step> steps, Boolean golemTrip, boolean coalEither, int ironTotal, boolean noTrip) {}
        private record Memo(int depth, int reach, Set<Item> asked, Set<Item> onPath, String result, Map<Item, Integer> have, boolean table, boolean furnace, List<Skills.Step> added, Boolean golemTrip) {}
        private final Map<Key, List<Memo>> memo = new HashMap<>(); private Set<Item> asked; private int reach; int hits;
        /** Gets n of item into the plan. Null when it worked, else why not. */
        String need(Item item, int n, Set<Item> path, int depth) {
            needs++;
            if (!late && (needs & 255) == 0 && System.nanoTime() > deadline) { late = true; com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] the plan ran past its {} ms at {} needs weighed ({} at depth {}): no more ways weighed, the quickest of those weighed taken (Procure.need)", (int) com.claudemod.entity.life.Weights.w("procure.plan_ms", 1000), needs, Crafting.name(item), depth); }
            Key key = new Key(item, n, Map.copyOf(have), table, furnace, List.copyOf(steps), golemTrip, coalEither, ironTotal, noTrip);
            Set<Item> outer = asked; int outerReach = reach;
            known: for (Memo m : memo.getOrDefault(key, List.of())) {
                if (m.depth() != depth && Math.max(m.depth(), depth) + m.reach() > 8) continue;
                for (Item p : path) if (m.asked().contains(p) != m.onPath().contains(p)) continue known;
                for (Item p : m.onPath()) if (!path.contains(p)) continue known;
                hits++; have = new HashMap<>(m.have()); table = m.table(); furnace = m.furnace(); steps.addAll(m.added()); golemTrip = m.golemTrip();
                if (outer != null) { outer.addAll(m.asked()); reach = Math.max(outerReach, depth + m.reach()); }
                return m.result();
            }
            asked = new HashSet<>(); asked.add(item); if (item == Items.COAL) asked.add(Items.CHARCOAL); reach = depth; int mark0 = steps.size();
            String r = need0(item, n, path, depth);
            Set<Item> mine = asked, on = new HashSet<>(); int deepest = reach; for (Item p : path) if (mine.contains(p)) on.add(p);
            if (memo.size() < 20000) memo.computeIfAbsent(key, k -> new ArrayList<>()).add(new Memo(depth, deepest - depth, mine, on, r, Map.copyOf(have), table, furnace, List.copyOf(steps.subList(mark0, steps.size())), golemTrip));
            asked = outer; reach = outerReach; if (outer != null) { outer.addAll(mine); reach = Math.max(outerReach, deepest); }
            return r;
        }
        private String need0(Item item, int n, Set<Item> path, int depth) {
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
            if (late) return "no time left in the plan to weigh a way to " + Crafting.name(item);
            Set<Item> deeper = new HashSet<>(path);
            deeper.add(item);
            if (item == Items.COAL && !coalEither && !path.contains(Items.CHARCOAL)) { coalEither = true; try { return needAny(Ingredient.of(Items.COAL, Items.CHARCOAL), n, path, depth); } finally { coalEither = false; } } // (coal for his kit, a torch or a furnace: charcoal does the same job, so the cheaper of the two in his time. The kit's "32 coal" went straight to a mine trip, charcoal never weighed: live 22:49 12-05, stage 1917)
            Source src = SOURCES.get(item);
            Map<Item, Integer> snapW = new HashMap<>(have); boolean tableW = table, furnaceW = furnace; int markW = steps.size(), weighed = 0; // every way starts from here; the ways that need a trip are weighed, the quickest taken (the first that worked was taken, whatever it cost: with other mods in, "3 osmium ingots" by its ore, a furnace and coal beside him planned a diamond pickaxe for a storage block nobody ever placed, and "a realmite pickaxe" 54 mimics for iron nuggets: the pack benchmark, tools/request_bench.md, requests 107 and 122; stage 1749)
            Way best = null; String why = null;
            List<RecipeHolder<CraftingRecipe>> waysC = Crafting.recipesFor(level, item);
            if (waysC.size() > 1) { waysC = new ArrayList<>(waysC); waysC.sort(java.util.Comparator.comparingInt(hd -> onHand(hd.value(), snapW) ? 0 : 1)); } // (what his pack makes outright is tried first and taken, the rest never weighed; the sort keeps the recipes' own order otherwise. With other mods in "2 diamonds from these 8 gold ingots and the stone" weighed 1,147,877 needs in 3 s of one tick before it came to the recipe he held everything for: the pack benchmark, request 112)
            boolean ntW = noTrip; if (src != null) noTrip = true; // (a raw thing's crafts only count with no trip: "a diamond" with nothing on him weighed 975,290 needs down every conversion a mod adds, each to a mine trip of its own, for the strip mine it took anyway)
            try { for (RecipeHolder<CraftingRecipe> holder : waysC) { // (a recolour, a dye on another colour's wool, bed or carpet, comes after the wool way: Crafting.recipesFor's order, stage 1247)
                CraftingRecipe r = holder.value();
                int out = Math.max(1, r.getResultItem(level.registryAccess()).getCount());
                int crafts = (n + out - 1) / out;
                have = new HashMap<>(snapW); table = tableW; furnace = furnaceW; steps.subList(markW, steps.size()).clear(); // a table or furnace planned in a way that fails is not planned (the nugget way planned the furnace, failed, and the smelt then had none: live plans smelted with no furnace)
                String rr = Crafting.isBig(r) ? needTable(deeper, depth + 1) : null;
                if (rr == null) for (Ingredient ing : r.getIngredients()) {
                    if (ing.isEmpty()) continue;
                    rr = needAny(ing, crafts, deeper, depth + 1, true);
                    if (rr != null) break;
                }
                if (rr != null) { if (why == null) why = rr; continue; }
                steps.add(new Skills.Step("craft", Crafting.name(item), crafts * out)); // what the crafts make (the skill's count is items), so merged trips add up right
                if (crafts * out > n) have.merge(item, crafts * out - n, Integer::sum); // the extra sticks stay in his pocket
                Way w = wayNow(markW, snapW); if (!w.trip()) return null; // made from what he carries: this way, no other weighed
                if (src == null) { weighed++; if (best == null || w.sec() < best.sec()) best = w; } // (a raw thing with a source of its own: only a way with no trip beats the trip for it)
            } } finally { noTrip = ntW; }
            have = new HashMap<>(snapW); table = tableW; furnace = furnaceW; steps.subList(markW, steps.size()).clear();
            if (src != null) {
                if (noTrip) return Crafting.name(item) + " takes a trip";
                if (src.notYet() != null && level.dimension() == net.minecraft.world.level.Level.NETHER && (item == Items.NETHERRACK || item == Items.BLACKSTONE || item == Items.BASALT || item == Items.SOUL_SAND)) { // (in the Nether its rock is dug where he is: "obtain netherrack" there read "comes from the nether", stage 2707)
                    if (item != Items.SOUL_SAND) { String r = needPickaxe(0, deeper, depth + 1); if (r != null) return r; }
                    steps.add(new Skills.Step("collect", Crafting.name(item), n)); return null; }
                if (src.notYet() != null) return Crafting.name(item) + " comes from " + src.notYet();
                if ("strip_mine".equals(src.skill()) && level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return Crafting.name(item) + " comes from his mine in the overworld (strip_mine " + src.target() + "): through the portal first"; // (D2D review 23 11-07: obtain flint_and_steel in the Nether planned "strip_mine iron_ore 1" and failed at once, his mine a world away)
                if (src.tier() >= 0) { String r = needPickaxe(src.tier(), deeper, depth + 1); if (r != null) return r; }
                steps.add(new Skills.Step(src.skill(), src.target(), n)); // (the skill brings in at least n; nothing counted on beyond that)
                return null;
            }
            for (var holder : smelting(level, item)) {
                var r = holder.value();
                if (r.getIngredients().isEmpty()) continue;
                ItemStack[] notGear = java.util.Arrays.stream(r.getIngredients().get(0).getItems()).filter(st -> !st.isDamageableItem()).toArray(ItemStack[]::new);
                if (notGear.length == 0) continue; // (never his gear into the furnace: live 13:17 World 15 his iron swords smelted into nuggets for a shield; per item, since the nugget recipe also takes horse armour: live 07:00 11-11 his spare armour planned into nuggets for a sword, stage 857)
                have = new HashMap<>(snapW); table = tableW; furnace = furnaceW; steps.subList(markW, steps.size()).clear();
                String rr = needFurnace(deeper, depth + 1);
                if (rr == null) rr = needAny(Ingredient.of(notGear), n, deeper, depth + 1);
                if (rr == null) rr = needFuel(n, deeper, depth + 1);
                if (rr != null) { if (why == null || rr.contains("through the portal")) why = rr; continue; } // (the ore's in his overworld mine: that says more than a craft way that failed)
                steps.add(new Skills.Step("smelt", Crafting.name(item), n));
                Way w = wayNow(markW, snapW); if (!w.trip()) return null;
                weighed++; if (best == null || w.sec() < best.sec()) best = w;
            }
            have = new HashMap<>(snapW); table = tableW; furnace = furnaceW; steps.subList(markW, steps.size()).clear();
            if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft")) /* (vanilla's raw things have their own ways above, each with its why: only another mod's go by the loot tables) */ { Knowledge.Raw raw = Knowledge.source(level, item); // no recipe gets it: what the game's own loot tables say gives it (a block dug up with the pick its tags ask, a mob that drops it), so another mod's ore or drop is a source like any other (the user 12-04: universal mod support; stage 1830)
              if (raw != null && !noTrip) {
                  String r = raw.tier() >= 0 ? needPickaxe(raw.tier(), deeper, depth + 1) : null;
                  if (r != null) { if (why == null) why = r; } else {
                  boolean mine = raw.block() != null && Knowledge.oreY(level, raw.block()) != null && !seenNow.computeIfAbsent(raw.block(), b -> Hands.anySeen(g, level, b, 24)); // (an ore: what shows is dug where it shows; with none showing, his mine at the level its ore features put it)
                  steps.add(new Skills.Step(mine ? "strip_mine" : raw.skill(), raw.target(), n));
                  if (SAID.add("raw " + Crafting.name(item) + " " + raw.skill() + " " + raw.target())) com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] {} has no recipe that works{}: from the loot tables, {} -> {} {} (Procure.need)", Crafting.name(item), why == null ? "" : " (" + why + ")", raw.how(), raw.skill(), raw.target());
                  Way w = wayNow(markW, snapW); weighed++; if (best == null || w.sec() < best.sec()) best = w; } } }
            if (best != null) { have = new HashMap<>(best.have()); table = best.table(); furnace = best.furnace(); steps.subList(markW, steps.size()).clear(); steps.addAll(best.steps());
                if (weighed > 1 && SAID.add("way " + Crafting.name(item) + " " + describe(best.steps()))) com.claudemod.ClaudeMod.LOGGER.info("[Claude procure] {}: {} ways that need a trip weighed, the quickest ~{} s: {} (Procure.need)", Crafting.name(item), weighed, (int) best.sec(), describe(best.steps()));
                return null; }
            have = new HashMap<>(snapW); table = tableW; furnace = furnaceW; steps.subList(markW, steps.size()).clear();
            return why != null ? why : "no way to get " + Crafting.name(item);
        }

        /** One of the things a recipe slot accepts (any plank, any log): what he has first, then whatever can be got. */
        private String needAny(Ingredient ing, int n, Set<Item> path, int depth) { return needAny(ing, n, path, depth, false); }
        /** grid: a slot of a crafting grid, where a thing that stays in it (stays) is needed once and kept. */
        private String needAny(Ingredient ing, int n0, Set<Item> path, int depth, boolean grid) {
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
                boolean stays = grid && stays(opt); int n = stays ? 1 : n0;
                Set<Item> sib = path; if (options.size() > 1) { sib = new HashSet<>(path); for (Item o : options) if (o != opt) sib.add(o); } // the slot's other options stand on the path while this one is worked out: one made from another (a white bed from a blue one and a dye, a wool from another colour's) is never quicker than that other in the slot itself, and every colour down every recolour to depth 8 froze the game for 474 s (live 09:44:55 12-12, stage 2133). What he has of them is still taken. shortcut: a conversion that gains count (one of them into several of another) is cut too, none in vanilla's multi-option slots; weigh it if a mod's tag has one
                String r = need(opt, n, sib, depth);
                if (r == null) {
                    if (stays) have.merge(opt, 1, Integer::sum);
                    double fetchS = chestDrawS(snap0); // (his chest's stock needs no step, but it is a walk: live 00:57 12-10 "craft oak_planks 8 (fetching 3 oak_log 516 blocks off)" with 64 spruce logs on him; stage 1995)
                    int chestPart = snap0.getOrDefault(opt, 0) - Math.max(0, pocket.getOrDefault(opt, 0) - (start.getOrDefault(opt, 0) - snap0.getOrDefault(opt, 0))); // (what of it is left in his chests, his pockets taken first)
                    if (fetchS > 0 && chestPart > 0) { // his chests' stock of it is a walk: made from what he carries may be shorter (live World 18, every phase: 197-, 294- and 359-block walks for one iron ingot for a shield, raw iron and a furnace by him; stage 1282)
                        Map<Item, Integer> haveC = have; List<Skills.Step> stepsC = new ArrayList<>(steps.subList(mark, steps.size())); boolean tC = table, fC = furnace;
                        double secC = tripS(stepsC, steps.subList(0, mark)) + fetchS;
                        have = new HashMap<>(snap0); have.merge(opt, -chestPart, Integer::sum); table = table0; furnace = furnace0; steps.subList(mark, steps.size()).clear();
                        String r2 = need(opt, n, sib, depth);
                        double sec2 = Double.MAX_VALUE, fetch2 = 0;
                        if (r2 == null) { have.merge(opt, chestPart + (stays ? 1 : 0), Integer::sum); fetch2 = chestDrawS(snap0); sec2 = tripS(steps.subList(mark, steps.size()), steps.subList(0, mark)) + fetch2; }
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
                if (priced.size() > 1 && !priced.get(0).name().equals(Crafting.name(okOpt))) com.claudemod.entity.life.Decide.choose(g, "procure.trip", n0 + " " + Crafting.name(options.get(0)) + " or the like", true, priced);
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
                sec += st.count() * (st.skill().equals("strip_mine") ? mineItemS(st.target()) : st.skill().equals("fight") ? com.claudemod.entity.life.Weights.w("procure.kill_s", 12) : com.claudemod.entity.life.Weights.w("procure.item_s", 3)); // (a kill is no pick-up: the chase and the swings)
                if (again) continue;
                sec += st.skill().equals("strip_mine") ? com.claudemod.entity.life.Weights.w("procure.mine_s", 60) + (g.stairStart == null ? 0 : 2 * Math.sqrt(g.stairStart.distSqr(g.blockPosition())) / com.claudemod.entity.life.Decide.sprint())
                        : shows(st) ? com.claudemod.entity.life.Weights.w("procure.seen_s", 5) : com.claudemod.entity.life.Weights.w("procure.trip_s", 30); // (what shows round him is the walk over, the rest a search: "a realmite pickaxe from that ore", the ore 8 off, went for 3 of a mob nowhere about that drops the ingot: the pack benchmark, request 107; stage 1749)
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
            if (asked != null) asked.add(Items.CHARCOAL);
            if (path.contains(Items.CHARCOAL)) return needAny(Ingredient.of(ItemTags.LOGS), (int) Math.ceil(items / 1.5), path, depth); // (the batch is charcoal itself: its fuel is the wood it is made of, never a coal trip to make charcoal)
            if (items > 16) return needAny(Ingredient.of(Items.COAL, Items.CHARCOAL), wantCoal, path, depth); // coal or charcoal, priced (never straight to a mine trip)
            return needAny(Ingredient.of(ItemTags.LOGS), (int) Math.ceil(items / 1.5), path, depth);
        }
    }
}
