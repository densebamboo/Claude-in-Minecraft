package com.claudemod.director;

import java.util.LinkedHashMap;
import java.util.Map;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;

/**
 * What a careful player carries before going underground: a full set of iron armor, an iron sword, a shield and a stack
 * of food. Says what's still missing; {@link Procure} works out the trip that gets it. The basic kit (any sword, food) is
 * enough for digging a mine, which is where the iron for the rest comes from.
 */
public final class Kit {
    private Kit() {}

    static final Item[] IRON_ARMOR = {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};

    /**
     * Good food on him (nothing raw, rotten or poisonous), in meals by food value: each as he eats it (Food.worth) over a meal (Food.mealPts)
     * (a cooked steak as he eats it, 13.8), the same points the kit's food is priced in. Was a count of items: 8 dried kelp read as 8 meals
     * and "6+ meals down the mine: food waits" let him work on with nothing (audit "the food targets disagree", stage 843).
     */
    public static int food(ClaudeEntity g) {
        return (int) Math.round(carried(g) / com.claudemod.entity.life.Food.mealPts());
    }
    /** The same in food points. */
    public static double carried(ClaudeEntity g) {
        ServerLevel level = (ServerLevel) g.level(); double p = 0;
        for (int k = 0; k < g.inventory.items.getContainerSize(); k++) { ItemStack st = g.inventory.items.getItem(k); if (st.has(DataComponents.FOOD) && !ClaudeLife.rawOrBad(level, st)) p += pts(st.getItem()) * st.getCount(); }
        return p;
    }
    /** Meals in his own furnaces within r here: done in the output, or cooking (the input's smelt result). Storage is inventory: the porkchop cooking beside him is food he has. */
    public static int furnaceFood(ClaudeEntity g, ServerLevel level, double r) {
        double p = 0;
        for (BlockPos sp : g.myStations) {
            if (!sp.closerToCenterThan(g.position(), r) || !(level.getBlockEntity(sp) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity fe)) continue;
            ItemStack out = fe.getItem(2), in = fe.getItem(0);
            if (out.has(DataComponents.FOOD)) p += pts(out.getItem()) * out.getCount();
            if (!in.isEmpty()) { var rec = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, new net.minecraft.world.item.crafting.SingleRecipeInput(in), level);
                if (rec.isPresent()) { ItemStack res = rec.get().value().getResultItem(level.registryAccess()); if (res.has(DataComponents.FOOD)) p += pts(res.getItem()) * in.getCount(); } }
        }
        return (int) Math.round(p / com.claudemod.entity.life.Food.mealPts());
    }

    /** The cave kit is the overworld's (its iron, its cows, his chests): through the portal on his own run with 4+ meals on him, it's behind him till he's home, nothing of it to do where he is. What gear_up, the dragon roadmap and the rules all go by. */
    public static boolean behind(ClaudeEntity g) {
        return g.level().dimension() != net.minecraft.world.level.Level.OVERWORLD && !g.commandActive && food(g) >= 4;
    }

    /** Wearing something at least as good, or carrying the piece itself (it goes on at the next armor check). */
    /** Under a tenth of its uses left (the Watchdog's own "worn" mark): it breaks on the trip, so it is no piece of the kit; a fresh one is. Live 12-04: his diamond helmet broke mid-Nether in the blaze fights (armor 18 -> 15) and his shield at 18:57, the kit having called both good; stage 1863. */
    static boolean spent(ClaudeEntity g, ItemStack st) {
        int wear = st.getItem() instanceof ArmorItem && netherDone(g) ? (int) w("kit.end_armor_wear", 40) : st.getMaxDamage() / 10; // (armor for the End: one short fight, World 18's 13 hits in all at a use or two a piece; 44 uses left was "about to break" by the tenth and sent him 1800 blocks home from the stronghold for 6 diamonds, live 05:46-08:20 12-10, stage 1248. Before it, a Nether trip's hours of hits: the tenth, stage 1863)
        if (!st.isDamageableItem() || st.getMaxDamage() - st.getDamageValue() >= wear) return false;
        if (g.tickCount - spentSaid < 0 || g.tickCount - spentSaid > 600) { spentSaid = g.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude gear] his {} has {} of {} uses left: about to break, no piece of the kit till a fresh one is on him (Kit.spent)", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath(), st.getMaxDamage() - st.getDamageValue(), st.getMaxDamage()); }
        return true;
    }
    private static int spentSaid = -100000;
    public static boolean has(ClaudeEntity g, Item armor) {
        ArmorItem a = (ArmorItem) armor;
        ItemStack worn = g.getItemBySlot(a.getEquipmentSlot());
        if (worn.is(armor) && !spent(g, worn) || g.inventory.count(s -> s.is(armor) && !spent(g, s)) > 0) return true;
        if (java.util.Set.of(Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS).contains(armor)) return false; /* gold is wanted for itself (piglins), no better piece covers it: diamond boots on him and "already wearing something as good as golden_boots" */
        return worn.getItem() instanceof ArmorItem w && w.getDefense() >= a.getDefense() && !spent(g, worn)
            || g.inventory.count(s -> s.getItem() instanceof ArmorItem c && c.getEquipmentSlot() == a.getEquipmentSlot() && c.getDefense() >= a.getDefense() && !spent(g, s)) > 0; // (a better one in his bag too: the diamond chestplate just crafted, not on yet, and obtain iron_chestplate planned 8 iron, live 17:24 11-04)
    }

    /** What gear_up's own kit would add to him (the same list, missing(g, true)): his armor with its pieces on, its food in meals, a shield. "Get ready first" is priced at this, never at an assumed kit (D2D 13:03-13:31 11-10: blaze.ready priced armor 15 and 16 meals; gear_up stopped at its 12-13 meals and made no armor; 3 trips home of ~10 min for nothing, stage 1461). */
    public record Ready(double armor, int meals, boolean shield) { public boolean adds(ClaudeEntity g) { return armor > g.getArmorValue() || meals > 0 || shield; } }
    public static Ready ready(ClaudeEntity g) {
        var m = missing(g, true); double armor = g.getArmorValue();
        for (Item it : m.keySet()) if (it instanceof ArmorItem a) { ItemStack worn = g.getItemBySlot(a.getEquipmentSlot()); armor += Math.max(0, a.getDefense() - (worn.getItem() instanceof ArmorItem w0 ? w0.getDefense() : 0)); }
        FoodAsk fa = foodAsk(g); int meals = fa == null ? 0 : (int) Math.round(fa.count() * pts(fa.item()) / com.claudemod.entity.life.Food.mealPts());
        return new Ready(armor, meals, m.containsKey(Items.SHIELD) && !shield(g));
    }

    /** Past the iron stage: any diamond armor or a diamond pickaxe on him, or the full iron kit (four iron pieces, iron pick, iron sword). */
    public static boolean diamondStage(ClaudeEntity g) {
        for (Item a : new Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) if (g.getItemBySlot(((ArmorItem) a).getEquipmentSlot()).is(a) || g.inventory.count(s -> s.is(a)) > 0) return true;
        if (g.inventory.count(s -> s.is(Items.DIAMOND_PICKAXE)) > 0) return true;
        // the user: the diamond stage starts with the full iron kit (all four iron pieces, an iron pick and an iron sword), not with a pick alone or a deep mine
        if (g.inventory.count(s -> s.is(Items.IRON_PICKAXE)) > 0 && sword(g, true) && has(g, Items.IRON_HELMET) && has(g, Items.IRON_CHESTPLATE) && has(g, Items.IRON_LEGGINGS) && has(g, Items.IRON_BOOTS)) return true;
        return false;
    }

    /** His diamonds (on him and in his chests; a diamond pick's 3 kept back till he has one) cover the diamond form of this iron piece or sword. */
    public static boolean diamondsCover(ClaudeEntity g, Item iron) {
        int cost = iron == Items.IRON_CHESTPLATE ? 8 : iron == Items.IRON_LEGGINGS ? 7 : iron == Items.IRON_HELMET ? 5 : iron == Items.IRON_BOOTS ? 4 : iron == Items.IRON_SWORD ? 2 : Integer.MAX_VALUE;
        int diamonds = g.inventory.count(s -> s.is(Items.DIAMOND)) + (g.level() instanceof ServerLevel sl ? ClaudeLife.stored(g, sl).getOrDefault(Items.DIAMOND, 0) : 0);
        if (g.inventory.count(st -> st.is(Items.DIAMOND_PICKAXE)) == 0) diamonds -= 3;
        return diamonds >= cost;
    }

    static boolean sword(ClaudeEntity g, boolean iron) {
        return g.inventory.count(s -> s.getItem() instanceof SwordItem && (!iron || s.is(Items.IRON_SWORD) || s.is(Items.DIAMOND_SWORD) || s.is(Items.NETHERITE_SWORD))) > 0;
    }

    public static boolean shield(ClaudeEntity g) {
        ItemStack off = g.getItemBySlot(EquipmentSlot.OFFHAND); return off.is(Items.SHIELD) && !spent(g, off) || g.inventory.count(s -> s.is(Items.SHIELD) && !spent(g, s)) > 0;
    }

    /** A short walk for string (by route): his chest that near is on the way; farther, only when the bow is the dragon run's next must. */
    public static final int STRING_WALK = 48;
    /** The bow's string to hand: 3 on him, or with what's in his chests within a short walk (by route). */
    public static boolean bowCheap(ClaudeEntity g) {
        int on = g.inventory.count(s -> s.is(Items.STRING));
        if (on >= 3) return true;
        if (!(g.level() instanceof ServerLevel sl)) return false;
        for (var sp : com.claudemod.entity.life.ChestLedger.where(g, sl, s -> s.is(Items.STRING))) if (sp.dist() <= STRING_WALK) on += sp.count();
        return on >= 3;
    }

    /** The Nether stage is behind him (6 blaze rods or their powder, or an eye of ender): the dragon kit (full diamond) applies; before it, the Nether-trip kit (iron or better, a diamond pick). The user, 2026-10-31: "iron or better is fine ... he needs a diamond pick ... for the dragon he should have full diamond". */
    public static boolean netherDone(ClaudeEntity g) {
        return g.inventory.count(s -> s.is(Items.BLAZE_ROD)) >= 6 || g.inventory.count(s -> s.is(Items.BLAZE_POWDER)) >= 12 || g.inventory.count(s -> s.is(Items.ENDER_EYE)) > 0 || g.level().dimension() == net.minecraft.world.level.Level.END;
    }
    /** missing() is the shortfall; Procure plans to a total held: what he holds goes back on (1 cooked cod short with 4 on him planned nothing, and enter_portal looped on an empty kit-first, live 03:45 11-08, stage 1032). */
    public static Map<Item, Integer> totals(ClaudeEntity g, Map<Item, Integer> shortfall) { Map<Item, Integer> m = new LinkedHashMap<>(); shortfall.forEach((k, v) -> m.put(k, v + g.inventory.count(s -> s.is(k)))); return m; }
    /** The run back to a pile by a fortress (Decide.runKit): a sword, a shield and iron on his bare armor slots, the armor only what his pack and chests make (crafts, smelts, a few logs), the shield and the sword a short dig for their iron at most, never the cave kit (World 21 death 4, live 23:01:48 12-14: his stores made no more and the run asked the whole kit, strip-mining 14 diamonds at night for the diamond kit the pile held; stage 2406); the rest of his kit is in the pile. A player's re-gear after a death, from the iron he banked. Live 02:19:57 12-06, World 18: naked, 47 ingots in his chest, and the run's prep was the whole Nether kit (diamond pieces), hours of mining; stage 1925. */
    public static Map<Item, Integer> runMissing(ClaudeEntity g, ServerLevel level) {
        Map<Item, Integer> want = new LinkedHashMap<>();
        if (!shield(g)) want.put(Items.SHIELD, 1); // (first: a blocked fireball lights nothing)
        boolean realSword = g.inventory.count(s -> s.getItem() instanceof SwordItem sw && sw.getTier() != net.minecraft.world.item.Tiers.WOOD && sw.getTier() != net.minecraft.world.item.Tiers.GOLD) > 0; // (a wooden or gold sword is no sword by a fortress, as Decide.runKit prices it)
        if (!realSword) { want.put(Items.DIAMOND_SWORD, 1); want.put(Items.IRON_SWORD, 1); } // (a diamond sword when his diamonds are to hand: a craft, no dig; World 21 relaunch 12-15: a wooden sword and 5 diamonds on him, the run kit asked no sword; stage 2409)
        for (Item a : new Item[] {Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_HELMET, Items.IRON_BOOTS}) if (!has(g, a)) want.put(a, 1);
        if (!realSword) want.put(Items.STONE_SWORD, 1); // (the sword if no diamond or iron one comes: two cobblestone)
        Map<Item, Integer> keep = new LinkedHashMap<>(); Map<String, Integer> dug = runDigs(Procure.planAll(g, level, totals(g, keep))); StringBuilder skipped = new StringBuilder();
        for (var e : want.entrySet()) { if ((e.getKey() == Items.IRON_SWORD || e.getKey() == Items.STONE_SWORD) && (keep.containsKey(Items.DIAMOND_SWORD) || keep.containsKey(Items.IRON_SWORD))) continue;
            Map<Item, Integer> add = new LinkedHashMap<>(keep); add.put(e.getKey(), e.getValue());
            Procure.Plan p = Procure.planAll(g, level, totals(g, add)); Map<String, Integer> d = runDigs(p);
            boolean digs = e.getKey() == Items.SHIELD || e.getKey() == Items.IRON_SWORD || e.getKey() == Items.STONE_SWORD; // a short dig for the shield's and the sword's iron (and a stone sword's cobble); his armor only from his pack and chests
            String bad = p.problem() != null ? p.problem() : p.steps().stream().filter(s -> !(s.skill().equals("craft") || s.skill().equals("smelt") || s.skill().equals("collect") && (s.target().contains("log") || s.target().equals("cobblestone")) || s.skill().equals("strip_mine") && (s.target().equals("iron_ore") || s.target().equals("coal_ore")))).map(s -> s.skill() + " " + s.target()).findFirst().orElse(!digs && !d.equals(dug) ? "an ore dig (" + d + ")" : null);
            if (bad == null) { keep = add; dug = d; } else skipped.append(skipped.length() == 0 ? "" : "; ").append(Crafting.name(e.getKey())).append(": ").append(bad); }
        runSkipped = skipped.toString();
        return keep;
    }
    /** Why the last run kit left a piece out ("iron_leggings: an ore dig"), for the run's line. */
    public static String runSkipped = "";
    private static Map<String, Integer> runDigs(Procure.Plan p) { Map<String, Integer> m = new java.util.TreeMap<>(); for (var s : p.steps()) if (s.skill().equals("strip_mine") || s.skill().equals("collect") && s.target().equals("cobblestone")) m.merge(s.target(), s.count(), Integer::sum); return m; }
    /** Whether the run kit's plan digs (an ore or stone trip), for its price. */
    public static boolean runKitDigs(ClaudeEntity g, ServerLevel level, Map<Item, Integer> rk) { return !runDigs(Procure.planAll(g, level, totals(g, rk))).isEmpty(); }
    /** What the kit still lacks (item -> count), in the order he'd make it. full: the whole cave kit; else just a sword and food. */
    // (the Nether trip's diamond pick is for a portal's obsidian: with a lit portal on record it isn't in that kit; the user, 14:06 World 15: "he already had the portal so that's not the right reasoning to mine for diamonds")
    public static Map<Item, Integer> missing(ClaudeEntity g, boolean full) {
        // the first-day order every player knows: food (and wool for a bed, off the same animals) while it's light, a stone sword to carry,
        // a bed by nightfall, and only then the iron for the armor, sword and shield
        Map<Item, Integer> m = new LinkedHashMap<>();
        boolean noBed = g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.BEDS)) == 0 && g.getRespawnPosition() == null; // a bed he's slept in (his spawn point) is a bed, in his pocket or not (he left the mine for wool with a bed standing at its foot)
        if (noBed && (woolForBed(g) != null || woolStored(g) != null)) m.put(bedChoice(g), 1); // the wool's already in his pocket or his chest: one craft, done first
        boolean nookBed = !noBed && g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.BEDS)) == 0 && ClaudeLife.nookWantsBed(g) != null; // a nook of his with no bed: one bed per nook (3 wool of a colour + 3 planks), planned like his first
        if (nookBed && (woolForBed(g) != null || woolStored(g) != null)) m.put(bedChoice(g), 1);
        { FoodAsk fa = foodAsk(g); if (fa != null) m.put(fa.item(), fa.count()); } // (the food: how much the trip takes, from where it's cheapest, priced: Kit.foodAsk)
        boolean sheepAbout = !g.level().getEntitiesOfClass(Sheep.class, g.getBoundingBox().inflate(48)).isEmpty();
        if ((noBed || nookBed) && sheepAbout && !m.containsKey(bedChoice(g))) m.put(bedChoice(g), 1); // sleeping keeps the phantoms off (3 wool off sheep, 3 planks); no sheep about: the bed waits for the next flock he passes, never a 350-block trek for wool on day one
        if (!sword(g, false)) m.put(Items.STONE_SWORD, 1); // something to fight with from the first evening
        int string = g.inventory.count(s -> s.is(Items.STRING)), flint = g.inventory.count(s -> s.is(Items.FLINT)), feathers = g.inventory.count(s -> s.is(Items.FEATHER));
        if (g.inventory.count(s -> s.is(Items.BOW)) == 0 && string >= 3) m.put(Items.BOW, 1); // a bow: skeletons and creepers dealt with from where they can't hit back
        if (g.inventory.count(s -> s.is(Items.BOW)) > 0 && g.inventory.count(s -> s.is(Items.ARROW)) < 8 && flint > 0 && feathers > 0) m.put(Items.ARROW, Math.min(16, 4 * Math.min(flint, feathers)));
        int coal = g.inventory.count(s -> s.is(Items.COAL) || s.is(Items.CHARCOAL)), torches = g.inventory.count(s -> s.is(Items.TORCH));
        int logs = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) if (g.inventory.items.getItem(i).is(net.minecraft.tags.ItemTags.LOGS)) logs += g.inventory.items.getItem(i).getCount();
        boolean netherLeg = g.playerGoal != null && g.playerGoal.toLowerCase().contains("dragon") && ClaudeLife.hisPortal.get(g.getUUID()) != null; // the user: "he doesnt really need coal for the nether": once his portal stands, the dragon run's trips are Nether trips, no mining top-up of coal or torches (live 11:03: a 32-coal charcoal grind kept him off his fortress)
        if (coal <= 8 && !netherLeg) { // (the Nether and the End need no torches, the user 11-05: the dragon run's kit has no light in it; a mining trip on the way packs its own torches, packForTrip) // (the dragon run waives the 32-coal top-up, never the light: at y-58 for the diamond helmet he mined 21 torches down to 0 and kept going dark, live 23:19) // the user: half a stack of coal/charcoal (mixed) in the mining kit, topped back up to 32 once he's down to 8 (furnace fuel, torches on the go)
            int want = 32 - coal, spareLogs = logs - 40; // (8 of them kept for the planks the kit itself crafts: a table, a furnace, sticks; spare logs into charcoal left the crafts eating the trip logs, and he went up for wood in a loop) (the kit's own 32 logs stay logs: 28 of 38 went into charcoal and left him 15 short for the trip)
            if (coal == 0 && torches <= 6) { int allLogs = logs + (g.level() instanceof ServerLevel sl ? ClaudeLife.stored(g, sl).entrySet().stream().filter(e -> new ItemStack(e.getKey()).is(net.minecraft.tags.ItemTags.LOGS)).mapToInt(java.util.Map.Entry::getValue).sum() : 0); m.put(Items.CHARCOAL, Math.max(2, Math.min(4, allLogs * 3 / 5))); } // (his chests count: 0 logs on him sent him 353 blocks home for 2 charcoal, 8 torches, live 23:25) // no light at all: four logs into charcoal for 16 torches first, then the coal trip with them (down his dark mine with no torch for coal is how a skeleton got him at 04:47) // no light at all: a few logs into charcoal first, deep or not (the deep branch below caught it first and sent him for coal in the dark)
            else if (spareLogs >= want) m.put(Items.CHARCOAL, want); // his own logs in a furnace
            else if (g.getBlockY() < 0) { if (spareLogs > 0) m.put(Items.CHARCOAL, spareLogs); } // deep down coal is rare (a strip mine for coal at y-58 found nothing): the spare logs into charcoal, never the kit's own 32 (24 of 40 logs went to charcoal and the trip came up short)
            else m.put(Items.COAL, want); // up near coal's level: mine it
        }
        if (netherLeg && !netherDone(g) && g.inventory.count(s -> s.is(Items.FLINT_AND_STEEL) && !spent(g, s) || s.is(Items.FIRE_CHARGE)) == 0) m.put(Items.FLINT_AND_STEEL, 1); // his portal stands and the Nether is ahead: a way to light it again on him, as an expert carries one the whole run (1 iron, 1 flint; a ghast's fireball puts a portal out from the Nether side too). World 21 05:01: "my portal #1 is out", no iron on him, 15 min down his mine for 1 raw iron; stage 2380
        if (!netherLeg && torches <= 6 && (coal > 0 || logs >= 3)) m.put(Items.TORCH, coal == 0 && m.containsKey(Items.CHARCOAL) ? Math.min(64 - torches, 4 * m.get(Items.CHARCOAL)) : 64 - torches); // (with no coal, as many torches as the charcoal he's making covers: 64 of them sent the planner after coal in the dark) // the user: a stack of torches in the mining kit, topped off once he's down to 6 (no coal: logs into charcoal); down a dark mine with 0 torches is how a cave by his stairs stayed a mob den (seven deaths) // a mine on file and coal in his pocket: torches, for the stairs and his bedroom (a dark bed pocket is a mob den)
        if (full) {
            if (g.inventory.count(s -> s.is(Items.BUCKET) || s.is(Items.WATER_BUCKET)) == 0) m.put(Items.BUCKET, 1); // the user: a bucket first at the iron stage (the farm's water, the portal cast, a fall, a lava pocket): 3 ingots before any armor piece
            // armor first, slot by slot: the diamond piece straight away when his diamonds (on him and in his chests) cover it, else the iron one
            // (the user: no iron armor needed when there are diamonds enough for diamond armor); a diamond pickaxe's 3 are kept back first
            int diamonds = g.inventory.count(s -> s.is(Items.DIAMOND)) + (g.level() instanceof ServerLevel sl ? ClaudeLife.stored(g, sl).getOrDefault(Items.DIAMOND, 0) : 0);
            if (g.inventory.count(st -> st.is(Items.IRON_PICKAXE) || st.is(Items.DIAMOND_PICKAXE) || st.is(Items.NETHERITE_PICKAXE)) == 0) m.put(diamonds >= 3 ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE, 1); // (diamond when his diamonds cover it, else iron: either way the pick comes before any armor) // the user: an iron pick before any armor (redstone, gold and the diamonds need it; 4 ingots on him and only stone picks)
            if (g.inventory.count(st -> st.is(Items.DIAMOND_PICKAXE)) == 0) diamonds -= 3;
            Item[] ironBy = {Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_HELMET, Items.IRON_BOOTS}, diaBy = {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS};
            int[] cost = {8, 7, 5, 4};
            if (!g.ironSetMade && has(g, ironBy[0]) && has(g, ironBy[1]) && has(g, ironBy[2]) && has(g, ironBy[3])) g.ironSetMade = true;
            boolean dragonKit = netherDone(g);
            boolean deep = diamondStage(g) && dragonKit; // (iron on a slot waits for its diamond piece only for the dragon kit: the Nether trip goes in iron, the user) // (the diamond stage: a slot with iron on it waits for its diamond piece; a bare slot never does, it gets iron unless the diamonds cover it: a diamond pick and nothing else had him at y -58 with no armor, every slot "waiting for diamonds")
            for (int i = 0; i < 4; i++) {
                if (has(g, diaBy[i])) continue;
                if (diamonds >= cost[i] || deep && has(g, ironBy[i])) { m.put(diaBy[i], 1); diamonds -= cost[i]; }
                else if (!has(g, ironBy[i])) m.put(g.ironSetMade ? diaBy[i] : ironBy[i], 1); // the user 11-15: once he has made an iron set, a bare slot is a diamond piece, no second iron set
            }
            if (!sword(g, true)) m.put(diamonds >= 2 || g.ironSetMade ? Items.DIAMOND_SWORD : Items.IRON_SWORD, 1); // a water bucket: the one thing that undoes a fall, a lava pocket or a burning (3 ingots, after the sword)
            if (!shield(g)) m.put(Items.SHIELD, 1);
            else if (!dragonKit && com.claudemod.entity.life.FortressFight.shieldLife(g) < com.claudemod.entity.life.FortressFight.shieldWear(g) && g.inventory.count(s -> s.is(Items.IRON_INGOT)) + (g.level() instanceof ServerLevel sl1 ? ClaudeLife.stored(g, sl1).getOrDefault(Items.IRON_INGOT, 0) : 0) >= 1) m.put(Items.SHIELD, 1); // a spare when the uses left in his shields are under what the rods' blocks want, an ingot to make it (World 20 live 11:35 12-13: his only shield wore out 3 min into the pocket fight, no iron on him in the Nether; dead at 11:38; stage 2191)
            for (Item t : dragonKit ? java.util.List.<Item>of() /* (nor a diamond pick: it was the obsidian's, and past the Nether nothing on the way to the dragon is mined that the iron pick above doesn't mine. Live 06:24-06:27 12-12, World 19: 13 eyes, 526 blocks short of the stronghold, "missing diamond_pickaxe" and a strip mine for one diamond; stage 2126) (no diamond axe or shovel: full diamond is the dragon's armor, not tools; asking for them sent him 350 blocks from the stronghold's bricks for 4 diamonds, live 00:36) */ : com.claudemod.entity.life.PortalMap.litPortal(g) ? java.util.List.<Item>of() : java.util.List.of(Items.DIAMOND_PICKAXE)) if (g.inventory.count(st -> st.is(t)) == 0) m.put(t, 1); // (the Nether trip: a diamond pick for the obsidian; the axe and shovel for the dragon kit) // then the diamond tools: the same trip as the iron, just deeper (y -58)
            // the bow and its quiver are a want, not this kit's gate (the user: wanted for the Nether, a must only before the End): in the kit when they're cheap, the string on him or in a chest a short walk off, the flint and feathers on him; never a spider hunt for the kit (live 13:05: gear_up's "fight spider 2" with none about, then a daylight explore for spiders while the portal waited)
            // the rods' bow need (a blaze he fought floated over his swing, no bow and arrows: FortressFight.noteBowNeeded): the bow from string anywhere in his chests, and the arrows the rods left want, get_arrows' chest / skeleton / flint and feathers (it says so and moves on when there are none to be had); D2D 11-12, stage 1669
            boolean rodsBow = !netherDone(g) && g.level() instanceof ServerLevel sl0 && com.claudemod.entity.life.FortressFight.bowNeeded(g, sl0);
            int stringAll = rodsBow ? string + com.claudemod.entity.life.ChestLedger.where(g, (ServerLevel) g.level(), s -> s.is(Items.STRING)).stream().mapToInt(com.claudemod.entity.life.ChestLedger.Spot::count).sum() : 0;
            int arrowsOn = g.inventory.count(s -> s.is(Items.ARROW)), arrowsWant = rodsBow ? com.claudemod.entity.life.FortressFight.blazeArrows(g) : 32;
            if ((g.inventory.count(s -> s.is(Items.BOW)) == 0 || rodsBow && com.claudemod.entity.life.FortressFight.bowLife(g) < Math.max(arrowsOn, arrowsWant)) && (bowCheap(g) || stringAll >= 3)) m.put(Items.BOW, 1); // (a spare when the bow on him has fewer shots left than the rods' arrows: World 20 live 11:38:31 it wore out mid-fight with 25 arrows left; stage 2192)
            if ((g.inventory.count(s -> s.is(Items.BOW)) > 0 || m.containsKey(Items.BOW)) && arrowsOn < arrowsWant && (rodsBow || flint > 0 && feathers > 0)) m.put(Items.ARROW, rodsBow ? arrowsWant - arrowsOn : Math.min(32 - arrowsOn, 4 * Math.min(flint, feathers)));
            if (dragonKit) for (Item a : new Item[] {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}) if (!has(g, a)) m.put(a, 1); // and for the End, full diamond armor (never before the Nether: live 12:04 World 15 it held the Nether trip on hours of diamonds)
            if (g.ironSetMade && m.containsKey(Items.IRON_PICKAXE) && m.keySet().stream().anyMatch(i -> i != Items.DIAMOND_PICKAXE && Crafting.name(i).startsWith("diamond_"))) { m.remove(Items.BUCKET); m.remove(Items.SHIELD); } // the user 11-29: past his first iron set with no pick, "craft an iron pick and go straight for diamond gear after": the iron trip is the pick's alone, the bucket and shield wait for the next round (their 4 ingots off the diamond level as he mines; stage 1820); with a pick on him they stay (stage 904)
            m = byValue(g, m);
        }
        if (netherLeg && !netherDone(g)) { int life = pickLife(g), wear = (int) w("kit.nether_pick_uses", 400); // (the uses on his picks against a Nether leg's digging: tunnels, the bore, a bridge's shell, a fortress approach; an estimate, no break count in the log yet)
            if (life < wear) { int ing = g.inventory.count(s -> s.is(Items.IRON_INGOT)) + (g.level() instanceof ServerLevel sl2 ? ClaudeLife.stored(g, sl2).getOrDefault(Items.IRON_INGOT, 0) : 0);
                Item spare = ing >= 3 && m.keySet().stream().noneMatch(i -> ingots(i) > 0) ? Items.IRON_PICKAXE : Items.STONE_PICKAXE; int each = new ItemStack(spare).getMaxDamage(); // (iron when his iron is spare, else stone: 3 cobble and 2 sticks)
                m.merge(spare, Math.min(3, (wear - life + each - 1) / each), Integer::sum); }
            // and a pick's makings past the spares: a table, 2 sticks and 3 planks (3 logs' worth), so the last pick wearing out never strands him where there is no wood: blackstone takes a stone pick from there (World 21 live 12-14: 63 logs at 11:16, 0 by 13:40, 1 plank when his pick wore out in the Nether; stage 2390)
            int pl = g.inventory.count(s -> s.is(net.minecraft.tags.ItemTags.PLANKS)), lg = logs, sticks = g.inventory.count(s -> s.is(Items.STICK)); boolean table = g.inventory.count(s -> s.is(Items.CRAFTING_TABLE)) > 0;
            int woodLeft = pl + 4 * lg - (table ? 0 : 4) - (sticks >= 2 ? 0 : 1); // (planks' worth once the table and the sticks are made of it)
            if (woodLeft < 3) { Item planks = plankOf(g); if (!table) m.put(Items.CRAFTING_TABLE, 1); if (sticks < 2) m.put(Items.STICK, 2 - sticks); m.merge(planks, 3 - Math.max(0, Math.min(3, woodLeft)), Integer::sum); } } // a spare before the Nether when his picks' uses are under the leg's digging, as an expert carries one: World 21 live 13:49:47 12-14 his diamond pick wore out in the Nether with no second, 0 logs and 1 plank, shut in netherrack; stage 2388
        return m;
    }
    /** The planks of the wood he carries (logs or planks), else oak's. */
    static Item plankOf(ClaudeEntity g) { for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack s = g.inventory.items.getItem(i); if (s.is(net.minecraft.tags.ItemTags.PLANKS)) return s.getItem(); if (s.is(net.minecraft.tags.ItemTags.LOGS)) { String n = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().replace("stripped_", "").replace("_log", "").replace("_stem", "").replace("_wood", "").replace("_hyphae", ""); Item p = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(n + "_planks")); if (p != Items.AIR) return p; } } return Items.OAK_PLANKS; }
    /** The uses left on every pick he carries. */
    static int pickLife(ClaudeEntity g) { int n = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack s = g.inventory.items.getItem(i); if (s.getItem() instanceof net.minecraft.world.item.PickaxeItem) n += s.getMaxDamage() - s.getDamageValue(); } return n; }

    private static final java.util.Map<java.util.UUID, String> orderSaid = new java.util.HashMap<>();
    /**
     * The iron-stage pieces (bucket, pick, armor, sword, shield) in the order of their worth per ingot on the next trip, the rest
     * of the kit where it was (the user 11-06: every fixed rule a weighed decision; was bucket, pick, chest, legs, helmet, boots,
     * sword, shield whatever he wore). Worth in seconds: armor and a shield by the HP they keep off the trip's hits (kit.trip_hits
     * through vanilla's armor sum, kit.hp_s an HP), a sword by the fight time it saves, a bucket and a pick by what they open up.
     */
    static Map<Item, Integer> byValue(ClaudeEntity g, Map<Item, Integer> m) {
        java.util.List<Item> ranked = new java.util.ArrayList<>(); for (Item i : m.keySet()) if (ingots(i) > 0) ranked.add(i);
        if (ranked.size() < 2) return m;
        java.util.Map<Item, Double> per = new java.util.HashMap<>(); for (Item i : ranked) per.put(i, worth(g, i) / ingots(i));
        ranked.sort((a, b) -> Double.compare(per.get(b), per.get(a)));
        Map<Item, Integer> out = new LinkedHashMap<>(); boolean put = false;
        for (var e : m.entrySet()) { if (ingots(e.getKey()) > 0) { if (!put) { for (Item i : ranked) out.put(i, m.get(i)); put = true; } } else out.put(e.getKey(), e.getValue()); }
        StringBuilder said = new StringBuilder(); for (Item i : ranked) said.append(said.length() == 0 ? "" : ", ").append(Crafting.name(i)).append(' ').append(Math.round(per.get(i))).append(" s/ingot");
        if (!said.toString().equals(orderSaid.get(g.getUUID()))) { if (orderSaid.size() > 64) orderSaid.clear(); orderSaid.put(g.getUUID(), said.toString()); com.claudemod.ClaudeMod.LOGGER.info("[Claude kit] the iron kit by worth per ingot on the next trip: {} (Kit.byValue)", said); }
        return out;
    }
    /** Ingots (a diamond as kit.diamond_ingots) a piece costs; 0: not an iron-stage piece. */
    static double ingots(Item i) {
        String n = Crafting.name(i); double d = w("kit.diamond_ingots", 3);
        if (i == Items.BUCKET) return 3; if (i == Items.SHIELD) return 1;
        if (n.equals("iron_pickaxe")) return 3; if (n.equals("diamond_pickaxe")) return 3 * d;
        if (n.equals("iron_sword")) return 2; if (n.equals("diamond_sword")) return 2 * d;
        int[] c = {8, 7, 5, 4}; String[] s = {"chestplate", "leggings", "helmet", "boots"};
        for (int k = 0; k < 4; k++) { if (n.equals("iron_" + s[k])) return c[k]; if (n.equals("diamond_" + s[k])) return c[k] * d; }
        return 0;
    }
    private static double red(double a, double t, double dmg) { return Math.min(20, Math.max(a / 5, a - dmg / (2 + t / 4))) / 25; }
    /** Seconds a piece saves on the next trip. */
    static double worth(ClaudeEntity g, Item i) {
        double hits = w("kit.trip_hits", 60), dmg = com.claudemod.entity.life.Decide.hitHp(), hpS = w("kit.hp_s", 6);
        double a = g.getArmorValue(), t = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        if (i == Items.BUCKET) return w("kit.bucket_trip_s", 240); // (falls, lava, a burning, the farm's water, the portal cast: the user, "a bucket first at the iron stage")
        if (i == Items.SHIELD) return hits * w("kit.shield_block", 0.35) * dmg * (1 - red(a, t, dmg)) * hpS;
        if (i instanceof net.minecraft.world.item.PickaxeItem) return w(i == Items.DIAMOND_PICKAXE ? "kit.diamond_pick_s" : "kit.iron_pick_s", 900); // (diamonds and gold need iron, obsidian diamond: the goal waits on it)
        if (i instanceof net.minecraft.world.item.SwordItem sw) {
            double best = 1; for (int k = 0; k < g.inventory.items.getContainerSize(); k++) if (g.inventory.items.getItem(k).getItem() instanceof net.minecraft.world.item.SwordItem o) best = Math.max(best, 4 + o.getTier().getAttackDamageBonus());
            double nw = 4 + sw.getTier().getAttackDamageBonus(), mob = w("kit.mob_hp", 20), swing = com.claudemod.entity.goals.WorkGoal.hitS(com.claudemod.entity.goals.WorkGoal.weaponSpeed(g, new ItemStack(sw))); // (the speed the game gives him with it, as his fights are priced: on rr-audit a hurt mob's half second is all he waits; stage 2947)
            double saved = w("kit.trip_kills", 15) * Math.max(0, (Math.ceil(mob / best) - Math.ceil(mob / nw)) * swing);
            return saved + saved * w("kit.fight_hits_per_s", 0.4) * dmg * (1 - red(a, t, dmg)) * hpS;
        }
        if (i instanceof net.minecraft.world.item.ArmorItem ai) {
            var worn = g.getItemBySlot(ai.getEquipmentSlot()); double wd = worn.getItem() instanceof net.minecraft.world.item.ArmorItem wa ? wa.getDefense() : 0, wt = worn.getItem() instanceof net.minecraft.world.item.ArmorItem wa2 ? wa2.getToughness() : 0;
            double a2 = a - wd + ai.getDefense(), t2 = t - wt + ai.getToughness();
            return Math.max(0, hits * dmg * (red(a2, t2, dmg) - red(a, t, dmg))) * hpS;
        }
        return 0;
    }

    /** What the kit asks for in food: an item and a count, or null (he goes as he is). */
    public record FoodAsk(Item item, int count) {}
    private static final java.util.Map<java.util.UUID, Object[]> foodAskMemo = new java.util.HashMap<>();
    /** (tests: a stage's fresh scene asks afresh; the memo outlived scenarioReset and answered the next stage with the last one's pack, BP 11-10 on 845) */
    public static void forgetFoodAsk(ClaudeEntity g) { foodAskMemo.remove(g.getUUID()); foodPick.remove(g.getUUID()); foodShape.remove(g.getUUID()); }
    private static double w(String name, double def) { return com.claudemod.entity.life.Weights.w(name, def); }
    /** Food points (nutrition + saturation) in one of the item. */
    /** Food got in the Nether after, so many points short there: his cheaper of the two ways the Nether's own food prices are made of (no new figure): hoglins (kit.hoglin_search_s to find them, kit.hoglin_kill_s and kit.hoglin_hp each, a furnace there kit.nether_furnace_s, kit.cook_s a porkchop) or home through his portal for it (nether.home_food_s, the way back and in again, highway.portal_s each side, as nether.food prices it); 0 at 0 short. Decide's run food prices what his kit's short of at its pile in the Nether by it (stage 2613). */
    public static double netherFoodS(ClaudeEntity g, double shortPts, double wayBackS) {
        if (shortPts <= 0) return 0; double hogPts = w("kit.hoglin_pork", 3) * pts(Items.COOKED_PORKCHOP);
        double perPt = (w("kit.hoglin_search_s", 60) + w("kit.hoglin_kill_s", 12) + com.claudemod.entity.life.Decide.hpS(g, w("kit.hoglin_hp", 2)) + w("kit.nether_furnace_s", 45) + w("kit.hoglin_pork", 3) * w("kit.cook_s", 5)) / hogPts, hunt = shortPts * perPt; // (his Nether food is got once for the stay: these points its share of a hoglin's, never a hunt of its own for 3; "~3 food points got in the Nether ~125 s" sent him fishing at dusk, rehearsal s1-34fe 22:53:18; stage 2629)
        double home = 2 * (wayBackS + w("highway.portal_s", 8)) + w("nether.home_food_s", 120);
        return Math.min(hunt, home);
    }
    /** What cooking n more costs before the first goes in, past kit.cook_s a piece (furnace false: its fuel only, the furnace priced by the caller): a furnace of his within kit.cook_furnace_range (its walk), one in his pack set down, one made from his stone, or 8 stone dug for one; and fuel fetched (kit.fuel_fetch_s) when what burns on him won't cook them all. "fish with a rod ~222 s" at 5 s a fish, then "craft furnace 1 ... collect logs 4" on the way, no furnace by him and 2 planks for 6 fish (rehearsal s1-9f30 17:36:15; stage 2692). */
    static double cookSetS(ClaudeEntity g, ServerLevel level, int n, boolean furnace) {
        if (n <= 0) return 0; double s = 0, sprint = com.claudemod.entity.life.Decide.sprint();
        if (furnace) { double fur = Double.MAX_VALUE; for (var q : g.myStations) if (level.isLoaded(q) && level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FURNACE)) fur = Math.min(fur, Math.sqrt(q.distSqr(g.blockPosition())));
            s += fur <= w("kit.cook_furnace_range", 16) ? fur / sprint : g.inventory.count(x -> x.is(Items.FURNACE)) > 0 ? w("kit.furnace_set_s", 5) : g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.STONE_CRAFTING_MATERIALS)) >= 8 ? w("kit.furnace_craft_s", 8) : w("kit.nether_furnace_s", 45); }
        return s + (burnOn(g) >= n * 200 ? 0 : w("kit.fuel_fetch_s", 60));
    }
    /** Ticks of smelting in what he carries that a player burns: coal, charcoal, logs, planks (not his tools, his table or his chests). */
    static int burnOn(ClaudeEntity g) { int b = 0; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var x = g.inventory.items.getItem(i); if (x.is(Items.COAL) || x.is(Items.CHARCOAL) || x.is(Items.COAL_BLOCK) || x.is(Items.BLAZE_ROD) || x.is(net.minecraft.tags.ItemTags.LOGS_THAT_BURN) || x.is(net.minecraft.tags.ItemTags.PLANKS)) b += x.getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING) * x.getCount(); } return b; }
    /** The cooking setup said with the option, when there is one. */
    static String cookSaid(ClaudeEntity g, ServerLevel level, int n) { double s = cookSetS(g, level, n, true); return s < 1 ? "" : ", ~" + Math.round(s) + " s for a furnace" + (burnOn(g) >= n * 200 ? "" : " and fuel") + " to cook them"; }
    public static double pts(Item i) { return com.claudemod.entity.life.Food.worth(i); } // (as he eats it: Food.worth)
    /**
     * The kit's food (the user 11-05: every fixed rule a weighed decision; review 105 / 384: salmon chased 6+ deep as a fixed
     * 16-item target, a furnace of cooked salmon left for more). How much: the trip's food points (Food: a stretch on kit.trip_*,
     * by default about the old 16 meals) and a reserve, less what's in him and on him. From where: each source priced in seconds
     * (one [Claude decide] line when it changes): the raw meat he carries cooked, each kind of animal about (the walk to the
     * nearest, a kill each, the cooking), fish near the surface (the deep ones out), a village's hay, a search for animals;
     * every option pays for what it leaves uncovered at kit.short_meal_s a meal, and going as he is pays it all.
     */
    private static final java.util.Map<java.util.UUID, String> foodSaid = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, String> foodShape = new java.util.HashMap<>(); // (the kit.food line last said, its numbers blanked)
    /** (tests) */
    public static String foodSaidTest(ClaudeEntity g) { return foodSaid.getOrDefault(g.getUUID(), ""); }
    /**
     * The trip's food for the planner, when he's short: the kit's own priced options from where he stands (what's in view, how
     * far, what's out and why) and the means he has for the rest. D2D review 083848 11-07: told only "you see: no creatures",
     * the planner wrote "fight chicken" 75 off, bread with no wheat, cod with no rod or string; each failed and it guessed again.
     */
    public static String foodLine(ClaudeEntity g) {
        if (foodAsk(g) == null) return "";
        int string = g.inventory.count(x -> x.is(Items.STRING)), wheat = g.inventory.count(x -> x.is(Items.WHEAT)) + 9 * g.inventory.count(x -> x.is(Items.HAY_BLOCK));
        boolean rod = g.inventory.count(x -> x.is(Items.FISHING_ROD)) > 0;
        return "FOOD FOR THE TRIP, weighed from here in seconds: " + foodSaid.getOrDefault(g.getUUID(), "?") + ". Plan the pick (obtain it); the rest of your means: "
                + (rod ? "a fishing rod" : string >= 2 ? "no rod, " + string + " string for one" : "no fishing rod and no string for one (fish only by hand in shallow water)")
                + ", " + (wheat >= 3 ? wheat + " wheat (bread)" : "no wheat (bread needs a grown farm first: minutes, not food now)") + (char) 10;
    }
    private static final java.util.Map<java.util.UUID, String> foodPick = new java.util.HashMap<>();
    /** Stages: the pick standing from before, the memo cleared; and the options as last weighed. */
    public static void foodPickTest(ClaudeEntity g, String name) { foodPick.put(g.getUUID(), name); foodAskMemo.remove(g.getUUID()); }
    /** The kit is short and its pick is cooking the raw food he carries (smelt's "cooks at home" gives way only to that). */
    /** The kit's food pick is fishing with a rod (the collect of cod runs the fish skill for it). */
    /** The kit's food pick by name ("cook his raw", "hunt hoglins", "search for animals", ...), null when it's not short. */
    public static String foodPick(ClaudeEntity g) { return foodAsk(g) == null ? null : foodPick.get(g.getUUID()); }
    private static final java.util.Map<java.util.UUID, String> foodWhere = new java.util.HashMap<>(); private static String rodAt = "";
    /** His kit's food pick and where it is (the rod's water and bank): the same again is the same ask, another bank or another source is not (ClaudeLife.runFoodNo). Null: nothing asked. */
    public static String foodSig(ClaudeEntity g) { return foodAsk(g) == null ? null : foodPick.get(g.getUUID()) + foodWhere.getOrDefault(g.getUUID(), ""); }
    /** His tries with nothing caught at that water since his last bite there, by the 16-block square it lies in (WorkGoal.doFish counts them). shortcut: a lake over a square's edge reads as two waters; key it by the lake when one try in two squares shows. */
    public static String rodKey(BlockPos water) { return "rodDry:" + (water.getX() >> 4) + "," + (water.getZ() >> 4); }
    /** Short of food with every way to it out as last weighed (the night holding the search): no ask, and not "as he is" either; the food waits. */
    public static boolean foodHeld(ClaudeEntity g) { return foodAsk(g) == null && foodShortP.getOrDefault(g.getUUID(), 0.0) > 0 && foodPick.get(g.getUUID()) == null; }
    public static boolean rodPick(ClaudeEntity g) { return foodAsk(g) != null && "fish with a rod".equals(foodPick.get(g.getUUID())); }
    /** The raw for the kit's food ask already on him: collect's "done" line (the furnace is the kit's from there), null if not. One place for the hunt with an animal in sight and the search with none: the search walked 6 legs east, 100 s, with "cook his raw -> 4 cooked_cod" weighed at every leg and the 4 raw cod on him (live 05:08:01-05:09:43 12-12 World 19; stage 2123). */
    public static String rawDone(ClaudeEntity g) { FoodAsk fa = foodAsk(g); String raw = fa == null ? null : rawFor(g, fa); return raw == null ? null : "done: the kit's food is the raw " + raw + " on me, cooked, not a hunt (Kit.foodAsk)"; }
    /** The raw meat and fish on him that cover the ask once cooked, by food points: the ask is points, its item one kind of them (a cod ask with salmon on him went on as a cod hunt; rehearsed 12-16 01:19-01:25, stage 2477). Null: not enough. */
    private static String rawFor(ClaudeEntity g, FoodAsk fa) { double p = 0; StringBuilder kinds = new StringBuilder(); for (Item[] rc : RAW_COOKED) { int n = g.inventory.count(x -> x.is(rc[0])); if (n > 0) { p += n * pts(rc[1]); kinds.append(kinds.length() == 0 ? "" : ", ").append(Crafting.name(rc[0])); } } return p >= fa.count() * pts(fa.item()) - 0.01 ? kinds.toString() : null; }
    public static boolean cooksRaw(ClaudeEntity g) { FoodAsk fa = foodAsk(g); if (fa == null) return false; if ("cook his raw".equals(foodPick.get(g.getUUID()))) return true;
        if (rawFor(g, fa) != null) return true; // the raw for the kit's ask already on him: collect stops there ("the raw on me, cooked, not a hunt"), so the furnace is the kit's too (live 04:28-04:31 11-10, D2D reviews 70 and 14: collect and smelt each said the other did it, re-planned every few seconds for 2 min; stage 1404)
        return false; }
    /** What the kit's food pick costs, in seconds (NaN: none): the pearl hunt's "food first" is priced by it. */
    public static final java.util.Map<java.util.UUID, Double> foodPickS = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, String> foodHeldPick = new java.util.HashMap<>();
    /** The kit's food pick it holds till first light (its wait in its price), or null: the run prices food first as that pick at dawn (Decide.runKit, stage 2787). */
    public static String heldForLight(ClaudeEntity g) { foodAsk(g); return foodHeldPick.get(g.getUUID()); }
    private static final java.util.Map<java.util.UUID, Double> foodShortP = new java.util.HashMap<>();
    /** Food points the trip is short as last weighed, whatever the pick ("as he is" asks for none and is still short). */
    public static double foodShort(ClaudeEntity g) { foodAsk(g); return foodShortP.getOrDefault(g.getUUID(), 0.0); }
    static final Object[][] HERDS = {{Cow.class, Items.COOKED_BEEF, 2.0}, {Pig.class, Items.COOKED_PORKCHOP, 2.0}, {Sheep.class, Items.COOKED_MUTTON, 1.5}, {Chicken.class, Items.COOKED_CHICKEN, 1.0}}; // {animal, its meat cooked, how many it drops}
    /** What one of these feeds him, cooked, in the kit's points (0 for an animal the kit has no line for). */
    static double preyPts(net.minecraft.world.entity.Entity e) { for (Object[] hd : HERDS) if (((Class<?>) hd[0]).isInstance(e)) return (double) hd[2] * pts((Item) hd[1]); return 0; }
    /** A fish caught by hand, in seconds: his own record of fish hunts (fishT ticks hunting, fishN fish got: ClaudeLife collect) over a first guess of one fish at kit.fish_s. World 20: ~90 s a cod, 10 of 22 hunts empty, priced 15 (stage 2343). */
    /** Where his trip goes next, for the food's detour: on the dragon run in the overworld, short of 12 eyes on him, his lit portal (every Nether row goes through it); null: no trip ahead the kit knows of (the food priced from where he stands, as before). */
    static BlockPos headedFor(ClaudeEntity g, ServerLevel level) {
        if (g.playerGoal == null || !g.playerGoal.toLowerCase().contains("dragon") || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return null;
        com.claudemod.entity.life.PortalMap.Portal best = null; for (var p : com.claudemod.entity.life.PortalMap.net(g).portals) if (com.claudemod.entity.life.PortalMap.OW.equals(p.dim) && "lit".equals(p.state) && (best == null || p.at.distSqr(g.blockPosition()) < best.at.distSqr(g.blockPosition()))) best = p;
        if (best == null) return null;
        return g.inventory.count(x -> x.is(Items.ENDER_EYE)) >= 12 || com.claudemod.entity.life.PortalMap.endPortal(g) != null ? null : best.at; // (eyes made or the End portal lit: the stronghold is next, not his portal. Not the run card: it asks the kit, which asks this)
    }
    /**
     * The night's hold on a hunt, a fish or a search: held now by the collect's own night rule (nightNo), the wait till first light; begun
     * by day and running past dark ungeared for the night (armor under 10), the night between waited out. A source he can't use till first
     * light, priced with that wait, never left out of the pick and never priced as if the night weren't coming: rehearsal s1-d66390ae-1
     * 08:19:46, "fish with a rod ~1138 s" by day, the night came 4 min into it, "collect cod -> failed: it's night ... the hunt waits for first
     * light", food first asked again cod, salmon, beef for 34 min and he never went (stage 2773).
     */
    static double nightHoldS(ClaudeEntity g, ServerLevel level, double jobS, String nightNo) {
        if (level.dimensionType().hasFixedTime() || ClaudeLife.theirNightWork(g)) return 0;
        long tod = level.getDayTime() % 24000, dark = com.claudemod.entity.life.Decide.darkAt(level, tod);
        if (nightNo != null) return ((23460 - tod) % 24000 + 24000) % 24000 / 20.0;
        boolean day = (tod < 12500 || tod > 23500) && !level.isThundering();
        return day && tod < dark && tod + jobS * 20 > dark && g.getArmorValue() < 10 ? (23460 - dark) / 20.0 : 0;
    }
    /** The hold said by nightHoldSaid is the night rule's own now (not dark falling mid-job): that pick can't be started till first light. */
    static boolean heldNowNight(String detail) { return !detail.contains("dark falls before it's done"); }
    static String nightHoldSaid(ClaudeEntity g, ServerLevel level, double jobS, String nightNo) { double s = nightHoldS(g, level, jobS, nightNo); return s <= 0 ? "" : ", ~" + Math.round(s) + " s of it waiting for first light (" + (nightNo != null ? nightNo : "dark falls before it's done, and the night holds the hunt in armor " + g.getArmorValue()) + ")"; }
    public static double fishS(ClaudeEntity g) { double f = w("kit.fish_s", 15); return Math.max(f, (f + g.attempts.counters.getOrDefault("fishT", 0) / 20.0) / (1 + g.attempts.counters.getOrDefault("fishN", 0))); }
    private static final java.util.Map<java.util.UUID, Integer> foodLineSaid = new java.util.HashMap<>(); // (when the kit.food line was last said)
    public static FoodAsk foodAsk(ClaudeEntity g) {
        Object[] memo = foodAskMemo.get(g.getUUID()); if (memo != null && g.tickCount - (int) memo[0] >= 0 && g.tickCount - (int) memo[0] < 40) return (FoodAsk) memo[1];
        FoodAsk fa = ClaudeLife.bodysOwn(() -> foodAsk0(g)); if (foodAskMemo.size() > 64) foodAskMemo.clear(); foodAskMemo.put(g.getUUID(), new Object[] {g.tickCount, fa}); return fa;
    }
    private static FoodAsk foodAsk0(ClaudeEntity g) {
        foodShortP.remove(g.getUUID());
        ServerLevel level = (ServerLevel) g.level();
        var trip = new com.claudemod.entity.life.Food.Stretch(w("kit.trip_sprint_s", 900), 0, 0, 0, (int) w("kit.trip_digs", 2000), (int) w("kit.trip_hits", 60), w("kit.trip_hp", 60), 0);
        var fd = g.getFoodData(); double inHim = Math.max(0, fd.getFoodLevel() - 18) + fd.getSaturationLevel();
        double carried = 0; int rawN = 0; Item rawCooked = null; java.util.Map<Item, Integer> rawBy = new java.util.LinkedHashMap<>();
        Item[][] rawToCooked = RAW_COOKED;
        for (int k = 0; k < g.inventory.items.getContainerSize(); k++) { ItemStack st = g.inventory.items.getItem(k); if (!st.has(DataComponents.FOOD)) continue;
            if (!ClaudeLife.rawOrBad(level, st)) carried += pts(st.getItem()) * st.getCount();
            else for (Item[] rc : rawToCooked) if (st.is(rc[0])) rawBy.merge(rc[1], st.getCount(), Integer::sum); }
        for (var e : rawBy.entrySet()) if (rawCooked == null || e.getValue() * pts(e.getKey()) > rawN * pts(rawCooked)) { rawCooked = e.getKey(); rawN = e.getValue(); } // the raw kind he has most food in, its own count (1 raw pork and 4 beef asked "4 cooked_porkchop": a pork errand from nothing, D2D live 14:16; stage 912)
        var pileNext = com.claudemod.entity.life.DeathLog.next(g, level.dimension().location().getPath()); // (his things in a pile worth the run: the run back is his next trip, what that run takes (Decide.runTrip), not the whole kit's; World 21 16:11-20:15 12-14 "263 short of the trip's 263" read as the Nether run's need, 22 cod fished for an hour with his diamond kit ~21 s from his portal; stage 2391)
        double need = pileNext != null ? com.claudemod.entity.life.Decide.runTrip(g, level, pileNext).need() - (com.claudemod.entity.life.Decide.runOn(g) - carried(g)) : com.claudemod.entity.life.Food.points(trip) + w("kit.reserve_points", 42) - inHim, shortP = need - carried;
        String tripName = pileNext != null ? "the run to his pile at " + pileNext.at.toShortString() + " in " + pileNext.dim : "the trip";
        foodShortP.put(g.getUUID(), Math.max(0, shortP));
        if (shortP <= 0) return null;
        double meal = com.claudemod.entity.life.Food.mealPts(), shortS = w("kit.short_meal_s", 90), sprint = com.claudemod.entity.life.Decide.sprint(), cook = w("kit.cook_s", 5), kill = w("kit.kill_s", 6);
        boolean nether = level.dimensionType().ultraWarm();
        double home = 0; if (nether) { var pt = com.claudemod.entity.life.PortalMap.net(g).portals.stream().filter(p0 -> com.claudemod.entity.life.PortalMap.NETHER.equals(p0.dim) && "lit".equals(p0.state)).min(java.util.Comparator.comparingDouble(p0 -> p0.at.distSqr(g.blockPosition()))).orElse(null);
            home = pt == null ? w("kit.no_portal_s", 1800) : 2 * (com.claudemod.entity.nav.NetherRoute.priceS(g, g.blockPosition(), pt.at) + w("highway.portal_s", 8)) /* (his way to it as NetherRoute prices it: his highway, or ground with no way of his at offRoad; was 1.6x a sprint, D2D 51964bd7) */; } // (no animals in the Nether: through his portal for them, and back)
        final double homeS = home;
        final double upS = nether ? 0 : ClaudeLife.upAndBackS(g, level);
        final BlockPos headed = nether ? null : headedFor(g, level); // where the trip goes next: food on the way there is one stop, food the other way is a walk back (the user 12-13: "pack the trip's food in one stop on the way"; stage 2349)
        final java.util.function.ToDoubleFunction<BlockPos> off = q -> headed == null ? 0 : (Math.sqrt(q.distSqr(headed)) - Math.sqrt(g.blockPosition().distSqr(headed))) / com.claudemod.entity.life.Decide.sprint(); // (from the food on to where he's going, against going straight there: with the walk to it, the stop's whole detour)
        final java.util.function.Function<BlockPos, String> offSaid = q -> headed == null ? "" : ", " + (off.applyAsDouble(q) < 0 ? "on his way to his portal" : "+" + Math.round(off.applyAsDouble(q)) + " s back to his way to his portal"); // under ground: animals and fishing water are up top, the way there and back down to his work is in their price. Live 00:17:22 12-06: at his lava 126 levels down, 19 obsidian made, one meal short: "as he is ~58 s; search for animals ~15 s", and he left the portal site for two steaks, 90 s up his stairs, 17 min and no portal; stage 1920
        // a search for cows: one kit.search_s a herd it has to find (7 cows is 3 herds, not one look round: live 02:51 World 17 five empty legs east, 4 sheep 2 off passed by; reviews 386/408)
        // a herd costs what his own searching shows: kit.search_s, or the time his search has gone without finding one, whichever is more (live 07:36-08:23 11-10: 47 min of legs and "no cow within 48" and every pick still "~472 s", 0 kills, food 4)
        // his own record of it (ClaudeLife.searched): the ticks he has spent on its legs and the food points that came of them, kept through a find, a wait and a relaunch (a clock since his first empty leg before: wiped by any animal found, at 30 min and at a relaunch. Live 20:12-20:33 12-05: two 350-block searches empty, a chicken and 3 rabbits found, a relaunch, and every next search "~216 s" again, to 0 meals 180 blocks from his lake; stage 1912)
        final int srchT = g.attempts.counters.getOrDefault("searchT", 0), srchP = g.attempts.counters.getOrDefault("searchF", 0);
        final int srchD = g.attempts.counters.getOrDefault("searchD", 0); // the legs since his search last found a herd: land hunted out pays nothing however well it paid once (passive animals don't come back). Live 00:46-01:19 12-12 World 19: 365 points found in his first 736 s of legs, 40 in the next 488, and still "a herd priced at 316 s", the search (or a lone fish with a search for the rest) the pick over his rod 9 times, 33 min at home to 0 meals; stage 2107
        final double perHerdAvg = (w("kit.search_s", 120) + srchT / 20.0) / (1 + srchP / (w("kit.herd_cows", 3) * 2 * pts(Items.COOKED_BEEF)));
        final double perHerd = Math.max(perHerdAvg, w("kit.search_s", 120) + srchD / 20.0); // (kit.search_s the first guess: one herd found in that time, before he has searched at all)
        java.util.function.DoubleUnaryOperator searchS = p -> { if (p <= 0) return 0; double k = p / (2 * pts(Items.COOKED_BEEF)); return homeS + upS + Math.max(1, k / w("kit.herd_cows", 3)) * perHerd + k * (kill + 2 * cook) + cookSetS(g, level, (int) Math.ceil(2 * k), true); }; /* (one herd's search at the least: the first animal is a whole search away however little he needs. A tenth of a cow was a tenth of a third of a search, "search for animals ~6 s (1 cows' worth)" under "cook his raw ~10 s" with 4 raw cod, a furnace and coal on him and no animal about; stage 1032, red since 12-14) */ // (by the food it must find, not whole cows and whole herds: a lone chicken, or one salmon 95 off, that took the need under a herd's line saved a whole herd's search and won; beef -> chicken -> salmon -> pork in 6 min, live 14:43-14:49 11-10, D2D reviews 63/83/84, stage 1432)
        // what an option leaves: a search for the rest after it, or the trip without it, whichever is less (charged as never found, the sheep beside him lost to the search)
        java.util.function.DoubleUnaryOperator rest = p -> p <= 0 ? 0 : Math.min(p / meal * shortS, searchS.applyAsDouble(p));
        java.util.List<com.claudemod.entity.life.Decide.Option> opts = new java.util.ArrayList<>(); java.util.Map<String, FoodAsk> asks = new java.util.HashMap<>();
        // as he is: only with the meals his mine lets him work on (under trip.food_back_meals it sends him straight back up for food: the trip never starts. The user: "the kit never waives food"; live 07:36-08:23 11-10 it won at 0 meals and the collect searched on for 47 min)
        if (carried / meal < w("trip.food_back_meals", 6)) opts.add(com.claudemod.entity.life.Decide.Option.out("as he is", (int) Math.floor(carried / meal) + " meal(s) on me, under the " + (int) w("trip.food_back_meals", 6) + " that send me back up from the mine"));
        else opts.add(com.claudemod.entity.life.Decide.Option.of("as he is", shortP / meal * shortS, (int) Math.ceil(shortP / meal) + " meal(s) short, found on the way"));
        double[] rawWas = null; // "cook his raw" as priced: its place in the options, the furnace's reach, how many, what it leaves
        if (rawN > 0) { // his own raw meat, at a furnace of his close by (the smelt skill's rule: a few raws ride home, never a furnace set down out here; live 03:17 the kit asked and smelt said "cooks at home", every few seconds)
            double fur = Double.MAX_VALUE; for (var q : g.myStations) if (level.isLoaded(q) && level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FURNACE)) fur = Math.min(fur, Math.sqrt(q.distSqr(g.blockPosition())));
            int n = (int) Math.min(rawN, Math.ceil(shortP / pts(rawCooked))); double left = Math.max(0, shortP - n * pts(rawCooked));
            boolean furnaceOn = g.inventory.count(x -> x.is(Items.FURNACE)) > 0; double reachS = fur <= w("kit.cook_furnace_range", 16) ? fur / sprint : w("kit.furnace_set_s", 5); // (one in his pack: set down here and taken back up, D2D review 100708-6 11-07: "no furnace of his within 16" with one on him)
            // none near and none on him: one made here, like the hoglin hunt prices it (live 13:19 11-07: cooking was "out", the hunt "a furnace set down here", 390 blocks for 3 porkchop with 164 cobbled deepslate and 5 raw salmon on him)
            String how = "", stone8 = null; boolean noStone = false; if (fur > w("kit.cook_furnace_range", 16) && !furnaceOn) { boolean stone = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.STONE_CRAFTING_MATERIALS)) >= 8; stone8 = stone ? null : ClaudeLife.furnaceStone(g, level); noStone = !stone && stone8 == null; reachS = stone ? w("kit.furnace_craft_s", 8) : w("kit.nether_furnace_s", 45); how = stone ? ", a furnace made here from his stone" : ", 8 " + stone8 + " dug and a furnace made here"; } // (the stone the smelt step will ask for: in the Nether blackstone in sight, or none, review 17)
            else if (fur > w("kit.cook_furnace_range", 16)) how = ", his furnace set down here";
            if (noStone) opts.add(com.claudemod.entity.life.Decide.Option.out("cook his raw", "no furnace within " + (int) w("kit.cook_furnace_range", 16) + ", none on him, nothing to make one from here (no blackstone in sight)"));
            else { opts.add(com.claudemod.entity.life.Decide.Option.of("cook his raw", reachS + n * cook + cookSetS(g, level, n, false) + rest.applyAsDouble(left), n + " to cook" + how)); asks.put("cook his raw", new FoodAsk(rawCooked, rawN)); rawWas = new double[] {opts.size() - 1, reachS, n, left}; } } // (all of that raw on him in the one batch, not just the shortfall: 2 of 5 salmon cooked with 3 furnaces free, the rest the same wait later, D2D 180655-204; stage 1642)
        { // his stores: cooked food in his chests (as of his last look) and his furnaces' output close by (review 384: 5 cooked salmon left in his furnace for a hunt 70 off)
          Item best = null; int have = 0; for (var e : ClaudeLife.stored(g, level).entrySet()) { ItemStack st = new ItemStack(e.getKey()); if (!st.has(DataComponents.FOOD) || ClaudeLife.rawOrBad(level, st)) continue; if (best == null || pts(e.getKey()) * e.getValue() > pts(best) * have) { best = e.getKey(); have = e.getValue(); } }
          if (best != null) { final Item bi = best; double far = Double.MAX_VALUE;
            for (var sp : com.claudemod.entity.life.ChestLedger.where(g, level, x -> x.is(bi))) far = Math.min(far, Math.sqrt(sp.pos().distSqr(g.blockPosition())));
            for (var sp : com.claudemod.entity.life.ChestLedger.furnacesWith(g, level, x -> x.is(bi))) far = Math.min(far, sp.dist()); // (his furnaces from anywhere, as he last saw them)
            if (far < Double.MAX_VALUE) { int n = (int) Math.min(have, Math.ceil(shortP / pts(bi))); double left = Math.max(0, shortP - n * pts(bi));
              String nm = "his stores (" + Crafting.name(bi) + ")"; opts.add(com.claudemod.entity.life.Decide.Option.of(nm, far / sprint + w("kit.take_s", 3) + rest.applyAsDouble(left), have + " there, " + (int) far + " off")); asks.put(nm, new FoodAsk(bi, n)); } } }
        Object[][] herds = HERDS; String nightNo = nether ? null : ClaudeLife.huntNightNo(g, level); if (nightNo != null) nightNo = nightNo.replace("failed: ", ""); // (what collect would say to it now: priced as to be had, it was asked for, refused, and asked for again, rehearsed 12-15 21:31)
        var box = g.getBoundingBox().inflate(w("kit.prey_range", 48));
        for (Object[] hd : herds) { @SuppressWarnings("unchecked") var cls = (Class<? extends net.minecraft.world.entity.animal.Animal>) hd[0]; Item item = (Item) hd[1]; double yield = (double) hd[2];
            var near = new java.util.ArrayList<>(level.getEntitiesOfClass(cls, box, a -> a.isAlive() && !a.isBaby())); if (near.isEmpty()) continue;
            String name = "hunt " + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(near.get(0).getType()).getPath();
            near.sort(java.util.Comparator.comparingDouble(g::distanceToSqr)); double walk = ClaudeLife.preyWalk(g, level, near.get(0));
            if (walk < 0) { opts.add(com.claudemod.entity.life.Decide.Option.out(name, near.size() + " about, no walk to the nearest")); continue; }
            int raw0 = rawBy.getOrDefault(item, 0); // the same meat raw on him: one furnace round cooks it with the catch (cooked on its own first, then the catch in a second round: live 16:45-17:14 11-10, a furnace set down per fish; stage 1394)
            int k = (int) Math.min(near.size(), Math.ceil(Math.max(0, shortP - raw0 * pts(item)) / (yield * pts(item)))); double got = k * yield * pts(item) + raw0 * pts(item), left = Math.max(0, shortP - got);
            double jobS = walk / sprint + off.applyAsDouble(near.get(0).blockPosition()) + k * (kill + yield * cook) + raw0 * cook + cookSetS(g, level, (int) Math.ceil(k * yield) + raw0, true); // (the job's own time: what of it falls after dark is the night's, ClaudeLife.nightOutS; stage 2677)
            var hr = com.claudemod.entity.life.Decide.walkRisk(g, level, near.get(0).blockPosition(), 2 * walk / sprint, k * kill); double hn = ClaudeLife.nightOutS(g, level, near.get(0).blockPosition(), jobS); // (the walk to the herd and the kills there priced as every walk of his: the known mobs by the way and by them, the dark cave or the night, the dearer; stage 2784)
            opts.add(com.claudemod.entity.life.Decide.Option.of(name, jobS + rest.applyAsDouble(left) + hr.mobs() + Math.max(hn, hr.env()) + nightHoldS(g, level, jobS, nightNo), k + " of " + near.size() + ", nearest " + (int) walk + " walk" + offSaid.apply(near.get(0).blockPosition()) + nightHoldSaid(g, level, jobS, nightNo) + (hr.mobs() > 0 ? ": " + hr.said() : "")));
            asks.put(name, new FoodAsk(item, (int) Math.ceil(Math.min(got, shortP) / pts(item)))); }
        { BlockPos ka = nether ? null : ClaudeLife.knownAnimals(g); double far0 = ka == null ? 0 : Math.sqrt(ka.distSqr(g.blockPosition())); // animals he saw and left, out of sight now: the walk back to them (collect goes there first, within its 128)
          Object[] kind = ka == null ? null : ClaudeLife.knownAnimalsKind(g); Object[] hd0 = null; if (kind != null) for (Object[] hd : HERDS) if (((Class<?>) hd[0]).isInstance(((net.minecraft.world.entity.EntityType<?>) kind[0]).create(level))) hd0 = hd; // (the meat of what he saw, as many as he saw: 2 rabbits read as 3 cooked beef, rehearsal s1-595a 08:54:11; stage 2664)
          final Item kItem = hd0 == null ? null : (Item) hd0[1]; final double kYield = hd0 == null ? 0 : (double) hd0[2]; final int herdN = kind == null ? 0 : (Integer) kind[1];
          if (kind != null && kItem == null) opts.add(com.claudemod.entity.life.Decide.Option.out("the animals I saw at " + ka.toShortString(), herdN + " " + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey((net.minecraft.world.entity.EntityType<?>) kind[0]).getPath() + ": no meat worth the walk"));
          if (ka != null && kItem != null && far0 > w("kit.prey_range", 48) && far0 <= w("kit.known_animals_max", 128)) { int k = (int) Math.max(1, Math.min(Math.min(herdN, w("kit.known_herd", 3)), Math.ceil(shortP / (kYield * pts(kItem))))); double got = k * kYield * pts(kItem), left = Math.max(0, shortP - got);
            String nm = "the animals I saw at " + ka.toShortString(); double kJob = far0 / sprint + off.applyAsDouble(ka) + upS + k * (kill + kYield * cook); var kr = com.claudemod.entity.life.Decide.walkRisk(g, level, ka, 2 * far0 / sprint, k * kill); opts.add(com.claudemod.entity.life.Decide.Option.of(nm, kJob + cookSetS(g, level, (int) Math.ceil(k * kYield), true) + rest.applyAsDouble(left) + kr.mobs() + Math.max(ClaudeLife.nightOutS(g, level, ka, kJob), kr.env()) + nightHoldS(g, level, kJob, nightNo), k + " of the " + herdN + " seen there, " + (int) far0 + " off" + offSaid.apply(ka) + nightHoldSaid(g, level, kJob, nightNo)));
            asks.put(nm, new FoodAsk(kItem, (int) Math.ceil(Math.min(got, shortP) / pts(kItem)))); } }
        double[] fishP = {1}; // the chance the fish he'd go for is still in reach when he gets there (D2D 220312-68)
        { var fishBox = g.getBoundingBox().inflate(w("kit.prey_range", 48)); // (the herds' range, and the collect step's: fish 27 off were out of the kit's 24 but the hunt's pick, so "search" came back and he swapped salmon for beef 11 s after the reverse, D2D review 53, stage 1235)
          var fish = level.getEntitiesOfClass(net.minecraft.world.entity.animal.AbstractFish.class, fishBox, f -> f.isAlive() && (f instanceof net.minecraft.world.entity.animal.Salmon || f instanceof net.minecraft.world.entity.animal.Cod));
          var shallow = fish.stream().filter(f -> ClaudeLife.shallowFish(level, f)).sorted(java.util.Comparator.comparingDouble(g::distanceToSqr)).toList();
          // the ones he can walk to, by collect's own check (preyWalk): priced on sight, the collect then said "no short way to them on foot" and the kit offered them again, 82 times in 70 s (live 18:49-18:50 11-09, review 185243-100; stage 1357)
          double walk1 = -1; int looked = 0; net.minecraft.world.entity.animal.AbstractFish lead = null; int inReach = 0; for (var f : shallow) { if (looked >= (int) w("kit.fish_reach_looks", 4)) break; looked++; double wk = ClaudeLife.preyWalk(g, level, f); if (wk >= 0) { inReach++; if (lead == null) { walk1 = wk; lead = f; } } }
          fishP[0] = looked == 0 ? 1 : (double) inReach / looked; // fish swim: the one in reach now is in reach when he's there about as often as the ones he looked at are now (live 22:02:04-10 11-12: 1 of 8 in reach, 28 walk; 6 s on, 41 across with no way; the search ruled out by it meanwhile)
          int school = lead == null ? 0 : ClaudeLife.school(shallow, lead).size(); // one school a trip, as the hunt takes it: the rest of the lake priced as what it leaves (every fish in 48 at the nearest's walk beat the rod, and he swam 43 after one, D2D 094354-73)
          if (!fish.isEmpty() && shallow.isEmpty()) opts.add(com.claudemod.entity.life.Decide.Option.out("fish", fish.size() + " about, all too deep to reach"));
          else if (!shallow.isEmpty() && walk1 < 0) opts.add(com.claudemod.entity.life.Decide.Option.out("fish", shallow.size() + " near the top, no short way to them on foot (the nearest " + (int) Math.sqrt(g.distanceToSqr(shallow.get(0))) + " across)"));
          else if (!shallow.isEmpty()) { long sal = shallow.stream().filter(f -> f instanceof net.minecraft.world.entity.animal.Salmon).count(); Item item = sal * 2 >= shallow.size() ? Items.COOKED_SALMON : Items.COOKED_COD;
            int raw0 = rawBy.getOrDefault(item, 0); // the same fish raw on him: cooked with this catch in one furnace round, not a round of its own first (stage 1394)
            int k = (int) Math.min(school, Math.ceil(Math.max(0, shortP - raw0 * pts(item)) / pts(item))); double left = Math.max(0, shortP - (k + raw0) * pts(item));
            double perFish = fishS(g), fOff = off.applyAsDouble(lead.blockPosition()), got = walk1 / sprint + fOff + k * perFish + (k + raw0) * cook + cookSetS(g, level, k + raw0, true) + rest.applyAsDouble(left), gone = walk1 / sprint + fOff + rest.applyAsDouble(shortP); // (gone: the walk, then the rest of his means for all of it)
            opts.add(com.claudemod.entity.life.Decide.Option.of("fish", fishP[0] * got + (1 - fishP[0]) * gone + ClaudeLife.nightOutS(g, level, shallow.get(0).blockPosition(), fishP[0] * got + (1 - fishP[0]) * gone) + nightHoldS(g, level, got, nightNo), nightHoldSaid(g, level, got, nightNo).replaceFirst("^, ", "") + (nightHoldS(g, level, got, nightNo) > 0 ? "; " : "") + k + " of the school of " + school + ", ~" + Math.round(perFish) + " s a fish" + (perFish > w("kit.fish_s", 15) ? " by his record" : "") + ", by the nearest (" + shallow.size() + " near the top in all), nearest " + (int) walk1 + " walk" + (fishP[0] < 1 ? ", " + inReach + " of the " + looked + " looked at in reach: ~" + Math.round(100 * fishP[0]) + "% it's still in reach there" : "")));
            asks.put("fish", new FoodAsk(item, k + raw0)); } }
        if (!nether) { // a rod at the water, like a player where the land has no animals (D2D food major, live 07:36-08:23 11-10: 47 min after cows, 0 kills, food 4; the kit had no rod in its options). Vanilla: a bite in 5-30 s (~20 with the reel and recast), twice that with no sky over the water; 85% of catches are fish, 85% of those cod or salmon
            int string = g.inventory.count(x -> x.is(Items.STRING)); boolean rod = g.inventory.count(x -> x.is(Items.FISHING_ROD)) > 0;
            var strSpots = rod || string >= 2 ? java.util.List.<com.claudemod.entity.life.ChestLedger.Spot>of() : com.claudemod.entity.life.ChestLedger.where(g, level, x -> x.is(Items.STRING));
            int chestStr = strSpots.stream().mapToInt(com.claudemod.entity.life.ChestLedger.Spot::count).sum(); double fetch = rod || string >= 2 ? 0 : strSpots.isEmpty() ? -1 : 2.0 * strSpots.get(0).dist() / sprint;
            if (!rod && string + chestStr < 2) opts.add(com.claudemod.entity.life.Decide.Option.out("fish with a rod", "no rod, and " + (string + chestStr) + " string on me and in my chests (a rod takes 2)"));
            else { BlockPos[] spot = ClaudeLife.fishSpot(g, level, (int) w("kit.rod_water_range", 48));
                if (spot == null) opts.add(com.claudemod.entity.life.Decide.Option.out("fish with a rod", "no water to fish in within " + (int) w("kit.rod_water_range", 48) + ClaudeLife.fishNo));
                else { boolean sky = level.canSeeSky(spot[0].above()); double share = w("kit.rod_food_share", 0.72), perPt = (60 * pts(Items.COOKED_COD) + 25 * pts(Items.COOKED_SALMON)) / 85; // (a fish caught, cooked, in the kit's own points, hunger and saturation as the need is counted: cod 11, salmon 15.6, 60:25. Was 5.3, their hunger alone: 24 fish asked where 13 feed him, the rod at twice its time, never the pick. Live 19:21 12-05 "157 food points short ... fish with a rod ~830 s (24 fish"; stage 1908)
                    int dry = g.attempts.counters.getOrDefault(rodKey(spot[0]), 0); double perCatch = w("kit.rod_catch_s", 20) * (sky ? 1 : 2) / share * (1 + dry); // (what came of his tries there prices the next: each one with nothing caught, a bite as far off again; "fish with a rod ~102 s" read the same after two blocked casts, World 21 rehearsal 12-16 05:03:51, stage 2494)
                    int k = (int) Math.min(w("kit.rod_max_fish", 24), Math.ceil(shortP / pts(Items.COOKED_COD))); double left = Math.max(0, shortP - k * perPt); // (asked as cooked cod: enough cod to cover it as he eats them, a salmon among them over; 4 by the catch's mix read 28 of 31, stage 2613)
                    double walk = Math.sqrt(spot[1].distSqr(g.blockPosition())) / sprint;
                    double rodJob = walk + upS + Math.max(0, fetch) + (rod ? 0 : w("kit.rod_craft_s", 5)) + k * (perCatch + cook); String rodNo = nether ? null : ClaudeLife.duskAsideNo(g, level, "fish "); if (rodNo == null) rodNo = nightNo; /* (dusk set the fish step aside till first light: the one night judgement, priced as the step will be held, not as now; s1-c976322f-1 00:29:17, stage 2791) */ opts.add(com.claudemod.entity.life.Decide.Option.of("fish with a rod", rodJob + cookSetS(g, level, k, true) + rest.applyAsDouble(left) + ClaudeLife.nightOutS(g, level, spot[1], rodJob) + nightHoldS(g, level, rodJob, rodNo), nightHoldSaid(g, level, rodJob, rodNo).replaceFirst("^, ", "") + (nightHoldS(g, level, rodJob, rodNo) > 0 ? "; " : "") +
                        k + " fish at " + spot[0].toShortString() + ", " + (int) Math.sqrt(spot[1].distSqr(g.blockPosition())) + " off" + (sky ? "" : " (no sky over it: slower bites)") + cookSaid(g, level, k) + (dry > 0 ? ", " + dry + " try(ies) at that water with nothing caught: its bites priced x" + (1 + dry) : "") + (upS > 0 ? ", up from under ground and back ~" + Math.round(upS) + " s" : "") + (rod ? "" : string >= 2 ? ", a rod made from my string" : ", a rod from the string in my chest " + strSpots.get(0).dist() + " off")));
                    asks.put("fish with a rod", new FoodAsk(Items.COOKED_COD, k)); rodAt = " at " + spot[0].toShortString() + " from " + spot[1].toShortString(); } } }
        if (nether) { // the Nether's own meat: hoglins (crimson forest), 2-4 pork each, fought from 2 up (collect's hoglin tower), cooked at a furnace of his or one set down here (D2D 01:46 World 17: 1 meal, "search for animals" took him back to the portal for cows)
            var hogs = new java.util.ArrayList<>(level.getEntitiesOfClass(net.minecraft.world.entity.monster.hoglin.Hoglin.class, g.getBoundingBox().inflate(w("kit.prey_range", 48)), a -> a.isAlive() && !a.isBaby() && ClaudeLife.preyWalk(g, level, a) >= 0)); // (one he can get at, as collect's herd reads it: the kit priced a hoglin 32 off that collect had written off, and collect walked 340 blocks to the crimson forest for 2 porkchops with 10 meals on him, D2D 140159-550 11-10; stage 1463)
            double fur = Double.MAX_VALUE; for (var q : g.myStations) if (level.isLoaded(q) && level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.FURNACE)) fur = Math.min(fur, Math.sqrt(q.distSqr(g.blockPosition())));
            // the furnace the pork needs, as "cook his raw" reads it: his near, one on him, 8 stone on him, or 8 blackstone in sight; none of those and the pork stays raw (live 16:05-16:10 11-12, reviews 161022-50/53: "a furnace set down here" beside cook "out: nothing to make one from here", the hunt re-planned for 2 min; stage 1635)
            boolean furOnH = g.inventory.count(x -> x.is(Items.FURNACE)) > 0, stoneH = g.inventory.count(x -> x.is(net.minecraft.tags.ItemTags.STONE_CRAFTING_MATERIALS)) >= 8, nearH = fur <= w("kit.cook_furnace_range", 16);
            boolean noFurnaceH = !nearH && !furOnH && !stoneH && ClaudeLife.furnaceStone(g, level) == null;
            double furnaceS = nearH ? fur / sprint : furOnH ? w("kit.furnace_set_s", 5) : stoneH ? w("kit.furnace_craft_s", 8) : w("kit.nether_furnace_s", 45); // (none near: 8 blackstone dug and a furnace set down)
            double per = w("kit.hoglin_pork", 3) * pts(Items.COOKED_PORKCHOP), fightS = w("kit.hoglin_kill_s", 12) + com.claudemod.entity.life.Decide.hpS(g, w("kit.hoglin_hp", 2));
            int k = (int) Math.ceil(shortP / per); double reach; String where;
            if (!hogs.isEmpty()) { hogs.sort(java.util.Comparator.comparingDouble(g::distanceToSqr)); k = Math.min(k, hogs.size()); reach = ClaudeLife.preyWalk(g, level, hogs.get(0)) / sprint; /* (in view: the walk there, as collect and the overworld herds price it; priceS is the off-road rate for ground he can't see, ~5 s a block: 49 off read ~300 s, stage 1643) */ where = k + " of " + hogs.size() + " hoglin(s), nearest " + (int) Math.sqrt(g.distanceToSqr(hogs.get(0))) + " off";
                int want = (int) Math.ceil(shortP / per); net.minecraft.core.BlockPos cf0 = want > k ? com.claudemod.entity.life.Atlas.find(g, level, "crimson_forest") : null;
                if (cf0 != null) { reach += com.claudemod.entity.nav.NetherRoute.priceS(g, g.blockPosition(), cf0) + w("kit.hoglin_search_s", 60); where += ", the other " + (want - k) + " from the crimson forest at " + cf0.toShortString(); k = want; } } // (the ones in view first, the rest from his forest, as priced with none in view: one hoglin 49 off capped the hunt at 1 and priced the rest as if there were no forest, ~194 s -> ~490 s in 4 s, the pick flipped and the porkchop step was stood down, D2D 185601-52; stage 1643)
            else { net.minecraft.core.BlockPos cf = com.claudemod.entity.life.Atlas.find(g, level, "crimson_forest"); reach = cf == null ? Double.MAX_VALUE : com.claudemod.entity.nav.NetherRoute.priceS(g, g.blockPosition(), cf) + w("kit.hoglin_search_s", 60); where = cf == null ? null : "a crimson forest at " + cf.toShortString(); }
            if (reach == Double.MAX_VALUE) opts.add(com.claudemod.entity.life.Decide.Option.out("hunt hoglins", "none in sight and no crimson forest on my map"));
            else if (noFurnaceH) opts.add(com.claudemod.entity.life.Decide.Option.out("hunt hoglins", "its pork would stay raw: no furnace within " + (int) w("kit.cook_furnace_range", 16) + ", none on him, nothing to make one from here (no blackstone in sight)"));
            else { double left = Math.max(0, shortP - k * per); int pork = (int) Math.ceil(Math.min(k * per, shortP) / pts(Items.COOKED_PORKCHOP));
              opts.add(com.claudemod.entity.life.Decide.Option.of("hunt hoglins", reach + k * fightS + furnaceS + pork * cook + rest.applyAsDouble(left), where + (fur <= w("kit.cook_furnace_range", 16) ? ", his furnace " + (int) fur + " off" : ", a furnace set down here")));
              asks.put("hunt hoglins", new FoodAsk(Items.COOKED_PORKCHOP, pork)); }
        }
        { int bales = ClaudeLife.villageHayInSight(g, level); if (bales > 0) { int bread = (int) Math.min(bales * 3, Math.ceil(shortP / pts(Items.BREAD))); double left = Math.max(0, shortP - bread * pts(Items.BREAD));
            opts.add(com.claudemod.entity.life.Decide.Option.of("village bread", w("kit.hay_walk_s", 20) + bread / 3.0 * w("kit.bale_s", 4) + rest.applyAsDouble(left), bales + " bale(s) in sight")); asks.put("village bread", new FoodAsk(Items.BREAD, bread)); }
          else { var vil = ClaudeLife.knownVillage(g, "village_food", level); // a village he saw with hay, out of view now: its bread priced by the walk there and back (the user 11-06: "hay from villages should also be weighted as food"; the village_food skill walks there, Procure counts it the same)
            if (vil != null) { int known = (int) (g.pref("village_mode", "useful").equals("raid") ? w("kit.known_village_bales_raid", 8) : w("kit.known_village_bales", 4)); net.minecraft.core.BlockPos vc = ClaudeLife.villageHayCell(level, vil, g.position()); double far = ClaudeLife.routeDist(g, g.blockPosition(), vc); // (to its hay, as village_food walks: its nearest cell priced 21 off for hay 60 off, live 22:12 11-14; stage 1342)
              int bread = (int) Math.min(known * 3, Math.ceil(shortP / pts(Items.BREAD))); double left = Math.max(0, shortP - bread * pts(Items.BREAD));
              opts.add(com.claudemod.entity.life.Decide.Option.of("village bread", 2 * far / sprint + bread / 3.0 * w("kit.bale_s", 4) + rest.applyAsDouble(left) + ClaudeLife.nightOutS(g, level, vc, 2 * far / sprint + bread / 3.0 * w("kit.bale_s", 4)), "the village at " + vc.toShortString() + ", " + (int) far + " off, hay seen there (" + known + " bale(s) counted)")); asks.put("village bread", new FoodAsk(Items.BREAD, bread)); } } }
        boolean inView = opts.stream().anyMatch(o -> o.no() == null && (o.name().startsWith("hunt ") || o.name().equals("fish") && fishP[0] >= w("kit.fish_in_view_p", 0.5) && fishS(g) <= w("kit.fish_s", 15) * w("kit.fish_view_x", 2))); // (fish only while his own hunts bear the first guess out: at ~90 s a fish, 10 of 22 hunts empty, the search stayed out and 1-2 cod a hunt ran 29 min before World 20's portal, live 19:46-21:44 12-12; past that the search is priced against them, stage 2343) // (fish mostly out of reach rule nothing out: their price holds the chance they've swum off) // food he can walk to in view: a search walks past it, so a search first is never cheaper than that hunt with the search for what it leaves (rest()), which its price already holds (D2D reviews 082343-15, 083848-112: "search ~336 s" over a cow 53 off, then 380 blocks to an old spot; chickens at 41 and pigs at 54 passed for beef)
        if (inView && rawWas != null) { // (his raw cooked on its own leaves the same catch in view to hunt first, the search out: that catch next, in a furnace round of its own. Priced with a search for what it left, "cook his raw ~169 s (1 to cook, his furnace set down here)" beat "fish ~194 s (2 of the school of 2)" with a raw salmon on him, and the fish came next all the same: stage 1394, red since the search's floor of one herd, 670c8228 12-16)
            com.claudemod.entity.life.Decide.Option same = null; for (var o : opts) { FoodAsk a = asks.get(o.name()); if (o.no() == null && a != null && a.item() == rawCooked && a.count() > rawN && (o.name().equals("fish") || o.name().startsWith("hunt ") && !o.name().equals("hunt hoglins")) && (same == null || o.s() < same.s())) same = o; } // (the catches whose ask holds the raw he carries)
            var r = opts.get((int) rawWas[0]); double s2 = same == null ? 0 : Math.min(rawWas[1] + rawWas[2] * cook + rawWas[3] / meal * shortS, same.s() + rawWas[1]); // (the rest gone without, or that catch with the furnace reached once more)
            if (same != null && s2 > r.s()) opts.set((int) rawWas[0], com.claudemod.entity.life.Decide.Option.of(r.name(), s2, r.detail() + ", then the " + same.name() + " in view, a furnace round of its own")); }
        if (inView) opts.add(com.claudemod.entity.life.Decide.Option.out("search for animals", "food in view to hunt first: the search is only for what that leaves, in its price"));
        else { int k = (int) Math.ceil(shortP / (2 * pts(Items.COOKED_BEEF)));
          String srchNo = nightNo != null ? nightNo : nether ? null : ClaudeLife.searchNightNo(g, level); double srchJob = searchS.applyAsDouble(shortP); /* (the search's own night rule holds it till first light: that wait in its price, never left out of the pick (stage 1255's ask-refuse loop stays shut: the hold is in the price the collect's rule keeps)) */
          opts.add(com.claudemod.entity.life.Decide.Option.of("search for animals", srchJob + nightHoldS(g, level, srchJob, srchNo), nightHoldSaid(g, level, srchJob, srchNo).replaceFirst("^, ", "") + (nightHoldS(g, level, srchJob, srchNo) > 0 ? "; " : "") + k + " cows' worth" + (srchT > 0 || srchP > 0 ? ", a herd priced at " + (int) perHerd + " s by his search so far (" + srchT / 20 + " s of legs, " + srchP + " food points found" + (perHerd > perHerdAvg ? "; " + srchD / 20 + " s of them since its last herd" : "") + ")" : "") + (nether ? ", through the portal and back ~" + Math.round(home) + " s" : "") + (upS > 0 ? ", up from under ground and back ~" + Math.round(upS) + " s" : ""))); asks.put("search for animals", new FoodAsk(Items.COOKED_BEEF, 2 * k)); }
        var pick = com.claudemod.entity.life.Decide.choose(g, "kit.food", "", false, opts);
        StringBuilder said = new StringBuilder(); for (var o : opts) said.append(said.length() == 0 ? "" : "; ").append(o.no() != null ? o.name() + " out (" + o.no() + ")" : o.name() + " ~" + Math.round(o.s()) + " s" + (o.detail().isEmpty() ? "" : " (" + o.detail() + ")"));
        FoodAsk fa0 = pick == null ? null : asks.get(pick.name());
        foodHeldPick.remove(g.getUUID()); if (fa0 != null && pick.detail().contains("waiting for first light (") && heldNowNight(pick.detail())) { said.append("; the pick waits for first light: nothing asked till then"); foodHeldPick.put(g.getUUID(), pick.name()); fa0 = null; } final FoodAsk fa = fa0; /* (the night's hold is in its price, so the pick is right; asked now, the collect's night rule would refuse it and it would be asked again each tick (stage 1255): nothing asked till first light, the run goes as he is or the night hold has him) */ foodPick.put(g.getUUID(), pick == null ? null : pick.name()); foodWhere.put(g.getUUID(), pick != null && pick.name().equals("fish with a rod") ? rodAt : ""); foodPickS.put(g.getUUID(), pick == null ? Double.NaN : pick.s());
        foodSaid.put(g.getUUID(), (int) shortP + " food points short (" + (int) carried + " on him): " + said + "; the pick: " + (pick == null ? "none" : pick.name()) + (fa == null ? "" : " -> " + fa.count() + " more " + Crafting.name(fa.item()) + " (obtain " + Crafting.name(fa.item()) + " " + (fa.count() + g.inventory.count(x -> x.is(fa.item()))) + ": a step's count is what he holds, " + g.inventory.count(x -> x.is(fa.item())) + " on him)")); /* (the planner wrote "obtain cooked_salmon x3" off "-> 3", done at once on the 10 he had, the kit still short: fish, beef, smelt in a minute, live 21:23 11-09, review 141, stage 1281) */
        { String line = "[Claude decide] kit.food (" + (int) shortP + " food points short of " + tripName + ": " + (int) need + ", " + (int) carried + " on him): " + said + ": " + (pick == null ? "none" : pick.name()) + (fa == null ? "" : " -> " + fa.count() + " " + Crafting.name(fa.item())) + " (Kit.foodAsk)";
          Integer said0 = foodLineSaid.get(g.getUUID()); if (!line.replaceAll("\\d+", "#").equals(foodShape.put(g.getUUID(), line.replaceAll("\\d+", "#"))) || said0 == null || g.tickCount < said0 || g.tickCount - said0 > 20 * 60) { foodLineSaid.put(g.getUUID(), g.tickCount); com.claudemod.ClaudeMod.LOGGER.info(line); } } /* (and once a minute while it holds, so a loop on it still shows: on the run in the Nether "hunt hoglins" was said 182 times in 8 min and never carried out, rehearsal s1-6dac; stage 2766) */ // said when the choice changes (its pick, what's in and out), not as its prices drift with each step he takes: rr-audit 02:29:37-53 12-20, the same pick every 2 s read as "[Claude conflict] 3 times in 3 s"
        return fa;
    }

    /**
     * The food to go for now, hurt or starving with nothing on him: the kit's priced ask (foodAsk), as the raw meat when he's
     * hurt with nothing to eat (eaten as it drops, no furnace wait first; raw chicken stays cooked: it can sicken him). Null when
     * the pricing says go as he is.
     */
    public static FoodAsk foodNow(ClaudeEntity g) {
        FoodAsk fa = foodAsk(g); if (fa == null || !(g.getHealth() <= 8 && food(g) == 0)) return fa;
        for (Item[] rc : RAW_COOKED) if (rc[1] == fa.item() && rc[0] != Items.CHICKEN) return new FoodAsk(rc[0], fa.count());
        return fa;
    }
    static final Item[][] RAW_COOKED = {{Items.PORKCHOP, Items.COOKED_PORKCHOP}, {Items.BEEF, Items.COOKED_BEEF}, {Items.MUTTON, Items.COOKED_MUTTON}, {Items.CHICKEN, Items.COOKED_CHICKEN}, {Items.RABBIT, Items.COOKED_RABBIT}, {Items.COD, Items.COOKED_COD}, {Items.SALMON, Items.COOKED_SALMON}};

    /** The wool colour he has 3 or more of (enough for a bed), or null. */
    /** Three wool of one colour in a chest of his within 64 by his ledger (the user: his chests count in every plan and craft): where, or null. Live 12-11 World 19: 6 white wool in his chest at 41,16,-2, 'no bed: none on him and not 3 wool of one colour', no sleep for days, phantoms 4 -> 0.5 HP; stage 2105. */
    public static com.claudemod.entity.life.ChestLedger.Spot woolStored(ClaudeEntity g) {
        if (!(g.level() instanceof net.minecraft.server.level.ServerLevel level)) return null;
        for (var sp : com.claudemod.entity.life.ChestLedger.where(g, level, s -> s.is(net.minecraft.tags.ItemTags.WOOL))) if (sp.count() >= 3 && sp.dist() <= 64) return sp;
        return null;
    }
    public static String woolForBed(ClaudeEntity g) {
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values()) {
            Item wool = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(c.getName() + "_wool"));
            if (g.inventory.count(s -> s.is(wool)) >= 3) return c.getName();
        }
        return null;
    }

    /** A bed in the colour of the wool he has (3 of one colour) or of the sheep nearest him: any bed sleeps the same, and no dye chain for it. */
    public static Item bedChoice(ClaudeEntity g) {
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values()) {
            Item wool = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(c.getName() + "_wool"));
            if (g.inventory.count(s -> s.is(wool)) >= 3) return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(c.getName() + "_bed"));
        }
        { var ws = woolStored(g); if (ws != null) { Item bed = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ws.item()).getPath().replace("_wool", "_bed"))); if (bed != Items.AIR) return bed; } } // (the colour his stored wool makes)
        var sheep = g.level().getEntitiesOfClass(Sheep.class, g.getBoundingBox().inflate(48), s -> s.isAlive() && !s.isSheared());
        if (!sheep.isEmpty()) { // the colour there's most of round here (the nearest one was a black sheep: he walked 150 blocks looking for two more)
            int[] n = new int[16]; for (Sheep sh : sheep) n[sh.getColor().getId()]++;
            int best = 0; for (int i = 1; i < 16; i++) if (n[i] > n[best]) best = i;
            return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(net.minecraft.world.item.DyeColor.byId(best).getName() + "_bed"));
        }
        return Items.WHITE_BED;
    }

    /**
     * What a seasoned player carries before walking into each dangerous place, and why: one bar a place, not the dragon kit for all
     * (world 14, 03:36: "missing 7 cooked_chicken, diamond_chestplate ... bow, 32 arrow" for a mineshaft). armor: pieces of that
     * tier or better, worn or carried (diamond: diamond tier, else iron); sword: 0 any, 1 iron or better, 2 diamond or better;
     * meals: good food items; torches; arrows: a bow and that many; blocks: building blocks (a chokepoint wall, cover, a pillar);
     * gold: a piece of gold armor on.
     */
    public record Bar(String place, int armor, boolean diamond, int sword, boolean shield, int meals, int torches, int arrows, int blocks, boolean gold, String why) {}
    private static Map<String, Bar> bars; // by Structures' KNOWN key (static: fields added live start null)
    public static Map<String, Bar> bars() {
        if (bars == null) bars = Map.ofEntries(
                Map.entry("mineshaft", new Bar("a mineshaft", 3, false, 0, false, 6, 16, 0, 0, false, "cave spiders out of the cobweb spawners bite with poison and the corridors are dark: most of an iron set, a sword for the webs and the spiders, a few meals to heal on, torches to light the way back and cap the spawner")),
                Map.entry("stronghold", new Bar("a stronghold", 4, false, 1, true, 10, 32, 0, 0, false, "silverfish in the walls, a mob round every dark corner, the portal room's spawner: full iron, an iron sword and a shield, food to heal on, torches to mark the way out of the maze")),
                Map.entry("trial_chambers", new Bar("a trial chamber", 4, false, 1, true, 12, 0, 16, 32, false, "trial spawners wake as you come near and send wave after wave, breezes knock you about, skeletons shoot: full iron, an iron sword and a shield, a bow for the ranged ones, food for long fights, blocks to wall a corridor into a chokepoint")),
                Map.entry("fortress", new Bar("a nether fortress", 4, false, 1, true, 12, 0, 16, 32, false, "blazes shoot fireballs from range and wither skeletons hit hard and wither you: full iron, an iron sword and a shield, a bow for the blazes, food, blocks for cover")),
                Map.entry("bastion_remnant", new Bar("a bastion", 4, false, 1, true, 12, 0, 0, 32, true, "piglin brutes hit through iron and ignore gold, the other piglins stay calm only with gold armor on, lava and drops everywhere: full iron with a gold piece, an iron sword and a shield, food, blocks to bridge and wall")),
                Map.entry("ancient_city", new Bar("an ancient city", 4, true, 2, true, 16, 0, 0, 32, false, "the warden kills a player in iron in a few hits and the shriekers call it up: only in full diamond with a diamond sword and a shield, lots of food, blocks to pillar away; even then you sneak and leave the warden alone")),
                Map.entry("monument", new Bar("an ocean monument", 4, false, 1, false, 16, 0, 0, 32, false, "guardians' lasers and the elder guardians' mining fatigue, all under water: full iron, an iron sword, a lot of food, blocks to wall the guardians off and make air pockets")),
                Map.entry("mansion", new Bar("a woodland mansion", 4, false, 1, true, 12, 32, 0, 0, false, "vindicators with axes and evokers with vexes and fangs, rooms upon rooms: full iron, an iron sword and a shield, food, torches to light and mark the rooms")),
                Map.entry("pillager_outpost", new Bar("a pillager outpost", 4, false, 1, true, 8, 0, 0, 0, false, "crossbow volleys from the tower: full iron and a shield for the bolts, an iron sword, food")),
                Map.entry("end_city", new Bar("an end city", 4, true, 2, false, 16, 0, 0, 64, false, "shulker bullets float you off the towers and the fall kills: full diamond, a diamond sword, lots of food, blocks to wall the shulkers off and to get down")),
                Map.entry("swamp_hut", new Bar("a witch hut", 0, false, 0, false, 4, 0, 0, 0, false, "one witch, her potions the danger: a sword and some food")),
                Map.entry("ocean_ruin", new Bar("the ocean ruins", 2, false, 0, false, 6, 0, 0, 0, false, "drowned about, some with tridents, all under water: some iron armor, a sword, food"))); // (the temples have no bar: traps, not mobs; the loot skill minds the plate and the tripwires)
        return bars;
    }
    /** The bar for a structure id, or null (no gear bar: nothing there a sword and sense don't cover). */
    public static Bar bar(String id) { String k = Structures.key(id); return k == null ? null : bars().get(k); }

    /** Worn or carried: armor for that piece's slot at least as good as it. */
    static boolean atLeast(ClaudeEntity g, Item piece) {
        ArmorItem a = (ArmorItem) piece;
        if (g.getItemBySlot(a.getEquipmentSlot()).getItem() instanceof ArmorItem w && w.getDefense() >= a.getDefense()) return true;
        return g.inventory.count(s -> s.getItem() instanceof ArmorItem w && w.getEquipmentSlot() == a.getEquipmentSlot() && w.getDefense() >= a.getDefense()) > 0;
    }
    public static int buildingBlocks(ClaudeEntity g) {
        return g.inventory.count(s -> s.is(Items.COBBLESTONE) || s.is(Items.COBBLED_DEEPSLATE) || s.is(Items.DIRT) || s.is(Items.NETHERRACK) || s.is(Items.STONE) || s.is(Items.DEEPSLATE) || s.is(Items.BLACKSTONE) || s.is(Items.END_STONE) || s.is(net.minecraft.tags.ItemTags.PLANKS) || s.is(net.minecraft.tags.ItemTags.WOOL));
    }
    /** What he lacks for that place's bar, as a player says it ("most of an iron set", "a shield", "6 meals", "16 torches"); empty: he's geared for it. */
    public static java.util.List<String> shortOf(ClaudeEntity g, Bar b) {
        java.util.List<String> out = new java.util.ArrayList<>();
        Item[] want = b.diamond() ? new Item[] {Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS} : new Item[] {Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_HELMET, Items.IRON_BOOTS};
        java.util.List<Item> lack = new java.util.ArrayList<>(); for (Item a : want) if (!atLeast(g, a)) lack.add(a);
        int armorShort = b.armor() - (4 - lack.size());
        String tier = b.diamond() ? "diamond" : "iron", aTier = b.diamond() ? "a diamond" : "an iron";
        if (armorShort > 0) {
            if (armorShort == 4) out.add("full " + tier + " armor");
            else if (lack.size() == 4) out.add(armorShort == 3 ? "most of " + aTier + " set" : armorShort == 1 ? "a piece of " + tier + " armor" : armorShort + " pieces of " + tier + " armor");
            else for (int i = 0; i < armorShort; i++) out.add(spoken(lack.get(i), 1));
        }
        if (b.gold()) {
            boolean gold = false;
            for (var sl : EquipmentSlot.values()) if (sl.isArmor() && BuiltInRegistriesPath(g.getItemBySlot(sl).getItem()).startsWith("golden_")) gold = true;
            if (!gold) out.add("a piece of gold armor");
        }
        boolean sw = b.sword() == 0 ? sword(g, false) : b.sword() == 1 ? sword(g, true) : g.inventory.count(s -> s.is(Items.DIAMOND_SWORD) || s.is(Items.NETHERITE_SWORD)) > 0;
        if (!sw) out.add(b.sword() == 0 ? "a sword" : b.sword() == 1 ? "an iron sword" : "a diamond sword");
        if (b.shield() && !shield(g)) out.add("a shield");
        int f = food(g);
        if (f < b.meals()) out.add(f == 0 ? b.meals() + " meals" : (b.meals() - f) + " more meal" + (b.meals() - f == 1 ? "" : "s"));
        int t = g.inventory.count(s -> s.is(Items.TORCH));
        if (t < b.torches()) out.add(t == 0 ? spoken(Items.TORCH, b.torches()) : (b.torches() - t) + " more torch" + (b.torches() - t == 1 ? "" : "es"));
        if (b.arrows() > 0) {
            if (g.inventory.count(s -> s.is(Items.BOW)) == 0) out.add("a bow");
            int ar = g.inventory.count(s -> s.is(Items.ARROW));
            if (ar < b.arrows()) out.add(ar == 0 ? spoken(Items.ARROW, b.arrows()) : (b.arrows() - ar) + " more arrow" + (b.arrows() - ar == 1 ? "" : "s"));
        }
        int bl = buildingBlocks(g);
        if (bl < b.blocks()) out.add(bl == 0 ? b.blocks() + " blocks" : (b.blocks() - bl) + " more blocks");
        return out;
    }
    private static String BuiltInRegistriesPath(Item i) { return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).getPath(); }

    /** An item as a player says it: the game's own English name, lower case ("iron leggings", "an iron chestplate", "32 arrows"); cooked food by its meat ("chicken"). */
    public static String spoken(Item item, int n) {
        String s = item.getDescription().getString().toLowerCase(java.util.Locale.ROOT);
        if (s.isEmpty() || s.contains(".")) s = Crafting.name(item).replace('_', ' '); // (no English name on file: the id, spaced)
        if (s.startsWith("cooked ")) s = s.substring(7);
        boolean pair = s.endsWith("leggings") || s.endsWith("boots") || s.endsWith("shears");
        boolean mass = false;
        for (String m : new String[] {"chicken", "beef", "mutton", "cod", "salmon", "bread", "rabbit", "steak", "coal", "charcoal", "stone", "deepslate", "dirt", "sand", "gravel", "wool", "string", "dust", "netherrack"}) if (s.endsWith(m)) mass = true;
        if (n == 1) return pair || mass ? s : ("aeiou".indexOf(s.charAt(0)) >= 0 ? "an " : "a ") + s;
        String pl = pair || mass || s.endsWith("s") ? s : s.endsWith("ch") || s.endsWith("sh") || s.endsWith("x") ? s + "es" : s + "s";
        return n + " " + pl;
    }
    /** Items as a player lists them ("a bow, 16 torches and chicken"). */
    public static String say(Map<Item, Integer> m) { java.util.List<String> l = new java.util.ArrayList<>(); m.forEach((i, n) -> l.add(spoken(i, n))); return join(l); }
    /** "a", "a and b", "a, b and c". */
    public static String join(java.util.List<String> l) {
        if (l.isEmpty()) return "";
        if (l.size() == 1) return l.get(0);
        return String.join(", ", l.subList(0, l.size() - 1)) + " and " + l.get(l.size() - 1);
    }

    public static String describe(Map<Item, Integer> m) {
        StringBuilder sb = new StringBuilder();
        m.forEach((i, n) -> sb.append(sb.length() == 0 ? "" : ", ").append(n > 1 ? n + " " : "").append(Crafting.name(i)));
        return sb.toString();
    }
}
