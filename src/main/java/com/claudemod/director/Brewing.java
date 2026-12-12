package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Brewing as an expert uses it (the user 12-12): a brewing stand (a blaze rod and three cobblestone), water bottles filled at
 * water, nether wart to awkward, then the potion's own ingredient, its modifiers after (redstone longer, glowstone stronger,
 * gunpowder to splash), blaze powder for fuel; every step read off the game's own mixes, so another mod's brew is brewed the
 * same way. The potions are used when the work calls for them, above all fire resistance before blaze and bastion work, and a
 * healing potion when a fight has him low; brewing is priced on the dragon path (side), never a forced row.
 */
public final class Brewing {
    private Brewing() {}

    static double w(String n, double d) { return com.claudemod.entity.life.Weights.w(n, d); }

    /** A potion name as he's asked it ("fire_resistance", "splash_potion_of_healing"): the name the game's names go by. */
    static String norm(String t) { String n = t == null ? "" : t.trim().toLowerCase().replace(' ', '_'); return n.contains("potion") ? n : n + "_potion"; }
    static String pname(Holder<Potion> p) { return p.unwrapKey().map(k -> k.location().getPath()).orElse("a potion"); }
    static Predicate<ItemStack> holds(Item bottle, Holder<Potion> p) { return s -> s.is(bottle) && s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(p); }
    static int count(ClaudeEntity g, Item bottle, Holder<Potion> p) { return g.inventory.count(holds(bottle, p)); }

    /** The brew: the bottles at each stage (water first, the asked one last) and the ingredient taking each to the next, shortest by the game's mixes. Null: the game has none. */
    record Chain(List<ItemStack> states, List<Item> ings) { int stage(ItemStack s) { for (int i = states.size() - 1; i >= 0; i--) if (ItemStack.isSameItemSameComponents(states.get(i), s)) return i; return -1; } }
    static Chain chain(ServerLevel level, Item bottle, Holder<Potion> want) {
        var pb = level.potionBrewing(); List<Item> ings = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) if (pb.isIngredient(new ItemStack(i))) ings.add(i);
        ItemStack start = PotionContents.createItemStack(Items.POTION, Potions.WATER), goal = PotionContents.createItemStack(bottle, want);
        Map<String, Object[]> from = new HashMap<>(); List<ItemStack> edge = List.of(start); from.put(key(start), null);
        for (int d = 0; d < 6 && !from.containsKey(key(goal)); d++) { List<ItemStack> next = new ArrayList<>();
            for (ItemStack b : edge) for (Item i : ings) { ItemStack ing = new ItemStack(i); if (!pb.hasMix(b, ing)) continue; ItemStack to = pb.mix(ing, b);
                if (to.isEmpty() || from.containsKey(key(to))) continue; from.put(key(to), new Object[] {b, i}); next.add(to); }
            edge = next; }
        if (!from.containsKey(key(goal))) return null;
        List<ItemStack> states = new ArrayList<>(); List<Item> used = new ArrayList<>();
        for (ItemStack at = goal; at != null; ) { states.add(0, at); Object[] f = from.get(key(at)); if (f == null) break; used.add(0, (Item) f[1]); at = (ItemStack) f[0]; }
        return new Chain(states, used);
    }
    private static String key(ItemStack s) { var pc = s.get(DataComponents.POTION_CONTENTS); return Knowledge.id(s.getItem()) + "|" + (pc == null ? "" : pc.potion().map(Brewing::pname).orElse("")); }

    /** His brewing stand: one of his stations, else one he sees within 24. */
    static BlockPos stand(ClaudeEntity g, ServerLevel level) {
        for (BlockPos p : g.myStations) if (level.isLoaded(p) && level.getBlockState(p).is(Blocks.BREWING_STAND) && p.distSqr(g.blockPosition()) <= 96 * 96) return p;
        var seen = Hands.seen(g, level, Blocks.BREWING_STAND, 24, 1); return seen.isEmpty() ? null : seen.get(0);
    }
    /** Water he sees within r: a source block, nearest first. */
    static BlockPos water(ClaudeEntity g, ServerLevel level, int r) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos q : BlockPos.betweenClosed(g.blockPosition().offset(-r, -4, -r), g.blockPosition().offset(r, 3, r))) { var f = level.getFluidState(q);
            if (!f.isSource() || !f.is(FluidTags.WATER) || !level.getBlockState(q.above()).getFluidState().isEmpty()) continue; double d = q.distSqr(g.blockPosition());
            if (d >= bd) continue; var hit = level.clip(new net.minecraft.world.level.ClipContext(g.getEyePosition(), Vec3.atCenterOf(q).add(0, 0.35, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY, g)); // (as a bottle's aim sees it: the ray stops at source water)
            if (hit instanceof net.minecraft.world.phys.BlockHitResult bh && bh.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && bh.getBlockPos().equals(q)) { bd = d; best = q.immutable(); } }
        return best;
    }

    /**
     * brew <potion> [count]: at his brewing stand (made and set down when he has none), three bottles a batch. Each round does
     * the next thing the world shows is missing and comes back: the stand, water bottles (glass bottles filled at water), the
     * ingredients and a powder for fuel, the walk and the window, the next ingredient in, the wait for the brew, the bottles out.
     */
    public static String brew(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level(); String name = norm(st.target());
        Holder<Potion> want = Knowledge.potion(name); Item bottle = Knowledge.potionItem(name);
        if (want == null) return Hands.refuse("brew", "brew " + st.target(), "no potion called that in this game");
        Chain ch = chain(level, bottle, want);
        if (ch == null) return Hands.refuse("brew", "brew " + name, "the game has no brew that ends in it (it comes another way: a witch, a trade, loot)");
        int wantN = Math.max(1, st.count()), have = count(g, bottle, want);
        if (g.containerMenu instanceof BrewingStandMenu m) return atStand(g, m, ch, name, wantN, st);
        if (have >= wantN) return "done: " + have + " " + name + " on me";
        BlockPos stand = stand(g, level);
        if (stand == null) {
            if (g.inventory.count(s -> s.is(Items.BREWING_STAND)) == 0) { g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("obtain", "brewing_stand", 1, st.where())); return "a brewing stand first (a blaze rod and 3 cobblestone)"; }
            BlockPos spot = null; for (int r = 1; r <= 3 && spot == null; r++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos q = g.blockPosition().relative(d, r); if (spot == null && Enchanting.open(level, q) && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP) && !com.claudemod.entity.life.TempLedger.hisBuild(g, level, q)) spot = q.immutable(); }
            if (spot == null) return Hands.refuse("brew", "brew " + name, "no floor beside me to set my brewing stand on");
            com.claudemod.entity.life.TempLedger.planBuild(g, spot, "Brewing.brew"); g.tasks.add(new Task.Place(spot, Items.BREWING_STAND)); g.myStations.add(spot); g.skillQueue.addFirst(st);
            ClaudeMod.LOGGER.info("[Claude brew] his brewing stand set down at {} (Brewing.brew)", spot.toShortString());
            return "setting my brewing stand down at " + spot.toShortString();
        }
        g.myStations.add(stand.immutable());
        int n = Math.min(3, wantN - have), onChain = 0; for (ItemStack s : g.getInventory().items) if (!s.isEmpty() && ch.stage(s) >= 0 && ch.stage(s) < ch.states().size() - 1) onChain += s.getCount();
        int inStand = 0; if (level.getBlockEntity(stand) instanceof net.minecraft.world.level.block.entity.BrewingStandBlockEntity be) for (int i = 0; i < 3; i++) if (ch.stage(be.getItem(i)) >= 0) inStand++;
        if (onChain + inStand < n) { // the bottles: glass filled at water
            int glass = g.inventory.count(s -> s.is(Items.GLASS_BOTTLE)), need = n - onChain - inStand;
            if (glass == 0) { g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("obtain", "glass_bottle", need, st.where())); return "glass bottles first (" + need + "): glass from sand in a furnace"; }
            BlockPos wq = water(g, level, 24);
            if (wq == null) return Hands.refuse("brew", "brew " + name, "no water in sight to fill my bottles at" + (level.dimensionType().ultraWarm() ? " (water boils away here: bottles are filled in the overworld)" : ""));
            Vec3 at = Vec3.atCenterOf(wq).add(0, 0.35, 0); // (the surface: a source's top is at 0.89 of the cell, aimed just under it, as a player clicks the water he sees)
            if (at.distanceTo(g.getEyePosition()) > 4.0) { g.skillQueue.addFirst(st); g.tasks.add(new Task.GoTo(wq, 2.5)); return "over to the water at " + wq.toShortString() + " to fill " + Math.min(glass, need) + " bottle(s)"; }
            int filled = 0; for (int k = 0; k < Math.min(glass, need); k++) { if (!g.hold(s -> s.is(Items.GLASS_BOTTLE))) break; g.getLookControl().faceNow(at); if (g.useHeld()) filled++; }
            g.skillQueue.addFirst(st);
            ClaudeMod.LOGGER.info("[Claude brew] {} water bottle(s) filled at {} (Brewing.brew)", filled, wq.toShortString());
            return filled > 0 ? "filled " + filled + " water bottle(s) at " + wq.toShortString() : Hands.refuse("brew", "brew " + name, "the bottle took no water from " + wq.toShortString());
        }
        List<String> get = new ArrayList<>(); // the ingredients each step wants, and a powder for fuel
        for (Item i : ch.ings()) if (g.inventory.count(s -> s.is(i)) == 0 && !get.contains(Knowledge.id(i))) get.add(Knowledge.id(i));
        int fuel = level.getBlockEntity(stand) instanceof net.minecraft.world.level.block.entity.BrewingStandBlockEntity be2 ? be2.getItem(4).getCount() : 0;
        boolean fueled = false; try { var f = net.minecraft.world.level.block.entity.BrewingStandBlockEntity.class.getDeclaredField("fuel"); f.setAccessible(true); fueled = f.getInt(level.getBlockEntity(stand)) > 0; } catch (ReflectiveOperationException | RuntimeException e) { } // (the stand's fuel gauge: what the window shows)
        if (!fueled && fuel == 0 && g.inventory.count(s -> s.is(Items.BLAZE_POWDER)) == 0 && !get.contains("blaze_powder")) get.add("blaze_powder");
        if (!get.isEmpty()) { g.skillQueue.addFirst(st); for (int k = get.size() - 1; k >= 0; k--) g.skillQueue.addFirst(new Skills.Step("obtain", get.get(k), 1, st.where()));
            ClaudeMod.LOGGER.info("[Claude brew] {}: {} first (the brew: {}) (Brewing.brew)", name, get, ch.ings());
            return "for " + name + " I need " + String.join(", ", get) + " first"; }
        g.skillQueue.addFirst(st); Hands.fresh(g); g.tasks.add(new Task.Use(stand.immutable(), null, null, 1));
        return "to my brewing stand at " + stand.toShortString() + " for " + name + " (" + n + " bottle(s): " + said(ch) + ")";
    }
    static String said(Chain ch) { StringBuilder sb = new StringBuilder("water"); for (int i = 0; i < ch.ings().size(); i++) sb.append(" + ").append(Knowledge.id(ch.ings().get(i))).append(" -> ").append(key(ch.states().get(i + 1)).replace("|", " ").replace("potion ", "")); return sb.toString(); }

    /** At the open stand: the bottles brought to one stage, fuel and the next ingredient in; a brew going is waited out at the stand; done bottles taken out. */
    static String atStand(ClaudeEntity g, BrewingStandMenu m, Chain ch, String name, int wantN, Skills.Step st) {
        int last = ch.states().size() - 1;
        if (m.getBrewingTicks() > 0) { g.skillQueue.addFirst(st); g.tasks.add(new Task.Wait(m.getBrewingTicks() + 5, false)); Hands.s(g).guiTick = g.tickCount; return "brewing, " + (m.getBrewingTicks() + 19) / 20 + " s to go: waiting at the stand"; }
        for (int i = 0; i < 3; i++) { ItemStack b = m.getSlot(i).getItem(); if (!b.isEmpty() && (ch.stage(b) < 0 || ch.stage(b) == last)) m.clicked(i, 0, ClickType.QUICK_MOVE, g); } // (done ones and strangers out)
        int have = count(g, (Item) ch.states().get(last).getItem(), ch.states().get(last).get(DataComponents.POTION_CONTENTS).potion().get());
        if (have >= wantN) { m.broadcastChanges(); g.closeContainer(); ClaudeMod.LOGGER.info("[Claude brew] {} x{} brewed (Brewing.atStand)", name, have); return "brewed: " + have + " " + name + " on me"; }
        int lo = Integer.MAX_VALUE; for (int i = 0; i < 3; i++) { int s = ch.stage(m.getSlot(i).getItem()); if (s >= 0) lo = Math.min(lo, s); }
        if (lo == Integer.MAX_VALUE) for (ItemStack s : g.getInventory().items) { int k = ch.stage(s); if (k >= 0 && k < last) lo = Math.min(lo, k); }
        if (lo == Integer.MAX_VALUE) { m.broadcastChanges(); g.closeContainer(); g.skillQueue.addFirst(st); return "no bottles to brew on me: more water bottles first"; }
        for (int i = 0; i < 3; i++) { int s = ch.stage(m.getSlot(i).getItem()); if (s > lo) m.clicked(i, 0, ClickType.QUICK_MOVE, g); } // (one stage at a time: an ingredient works on all three)
        final int stage = lo; int n = Math.min(3, wantN - have);
        for (int i = 0, inN = 0; i < 3; i++) { if (!m.getSlot(i).getItem().isEmpty()) { inN++; continue; } if (inN >= n) break;
            int src = -1; for (int k = 0; k < m.slots.size(); k++) if (m.getSlot(k).container == g.getInventory() && ch.stage(m.getSlot(k).getItem()) == stage) { src = k; break; }
            if (src < 0) break; m.clicked(src, 0, ClickType.PICKUP, g); m.clicked(i, 1, ClickType.PICKUP, g); Hands.stow(g, m); inN++; }
        if (m.getFuel() == 0 && m.getSlot(4).getItem().isEmpty()) Hands.put(g, m, Items.BLAZE_POWDER, 4, 1);
        Item ing = ch.ings().get(stage); String put = m.getSlot(3).getItem().isEmpty() ? Hands.put(g, m, ing, 3, 1) : "";
        m.broadcastChanges(); Hands.s(g).guiTick = g.tickCount;
        if (put.startsWith("failed")) { g.closeContainer(); return Hands.refuse("brew", "brew " + name, put.substring(8)); }
        g.skillQueue.addFirst(st); g.tasks.add(new Task.Wait(20 * 20 + 10, false));
        String line = "brewing " + Knowledge.id(ing) + " into " + key(ch.states().get(stage)).replace("|", " ") + " (step " + (stage + 1) + " of " + ch.ings().size() + "; fuel " + m.getFuel() + ")";
        ClaudeMod.LOGGER.info("[Claude brew] {} (Brewing.atStand)", line);
        return line;
    }

    // ------------------------------------------------------------------ drinking
    static boolean fireRes(ItemStack s) { var pc = s.get(DataComponents.POTION_CONTENTS); return pc != null && (pc.is(Potions.FIRE_RESISTANCE) || pc.is(Potions.LONG_FIRE_RESISTANCE)); }
    static boolean healing(ItemStack s) { var pc = s.get(DataComponents.POTION_CONTENTS); return pc != null && (pc.is(Potions.HEALING) || pc.is(Potions.STRONG_HEALING) || pc.is(Potions.REGENERATION) || pc.is(Potions.STRONG_REGENERATION) || pc.is(Potions.LONG_REGENERATION)); }
    /** The bottle drunk (a splash one thrown down at his feet: on him at once). A line of what was done, or null with none of it on him. */
    static String take(ClaudeEntity g, Predicate<ItemStack> which, String why) {
        ItemStack s = g.inventory.find(x -> (x.is(Items.POTION) || x.is(Items.SPLASH_POTION) || x.is(Items.LINGERING_POTION)) && which.test(x)); if (s.isEmpty()) return null;
        String what = s.getHoverName().getString();
        if (s.is(Items.POTION)) { if (g.isUsingItem() || g.tasks.peekFirst() instanceof Task.Eat) return "drinking already";
            if (g.currentTask != null && !(g.currentTask instanceof Task.Eat)) { g.tasks.addFirst(g.currentTask); g.dropCurrent = true; } // (what he was doing waits the 1.6 s the bottle takes, then goes on)
            g.tasks.addFirst(new Task.Eat(Items.POTION, x -> x.is(Items.POTION) && which.test(x))); }
        else { if (!g.hold(x -> x == s)) return null; g.getLookControl().faceNow(g.position().add(0, -1, 0)); g.useHeld(); }
        ClaudeMod.LOGGER.info("[Claude brew] {} {}: {} (Brewing.take)", s.is(Items.POTION) ? "drinks" : "throws down", what, why);
        return (s.is(Items.POTION) ? "drinking " : "splashing myself with ") + what + ": " + why;
    }
    /** drink <potion>: that bottle, now. */
    public static String drink(ClaudeEntity g, Skills.Step st) {
        Holder<Potion> p = Knowledge.potion(norm(st.target()));
        if (p == null) return Hands.refuse("drink", "drink " + st.target(), "no potion called that");
        String r = take(g, s -> s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(p), "asked");
        return r == null ? Hands.refuse("drink", "drink " + pname(p), "no bottle of it on me") : r;
    }
    /**
     * Before blaze or bastion work (FortressFight.blazeRods, loot of a fortress or a bastion): fire resistance on, when he
     * carries it and it isn't running long enough for the work: a blaze's fireballs and the lava about do nothing then.
     * Priced: the work's burns against keeping the bottle for later. Null: nothing to drink, or keeping it pays.
     */
    public static String fireResFor(ClaudeEntity g, String work) {
        var on = g.getEffect(MobEffects.FIRE_RESISTANCE);
        if (on != null && on.getDuration() >= 20 * w("potion.fire_res_left_s", 60) || g.inventory.count(Brewing::fireRes) == 0) return null;
        double burns = w("potion.fire_work_hp", 16) * w("kit.hp_s", 6), keep = w("potion.fire_res_keep_s", 30);
        var pick = Decide.choose(g, "potion.fire_res", work + ", " + g.inventory.count(Brewing::fireRes) + " fire resistance on me", true, List.of(
            Decide.Option.of("drink it now", 2 - burns, "~" + Math.round(burns) + " s of burns the work would cost"), Decide.Option.of("keep it", -keep, "for worse fire later")));
        return pick == null || !pick.name().equals("drink it now") ? null : take(g, Brewing::fireRes, "fire resistance before " + work);
    }
    /** Before work that calls for it (the dragon: Slow Falling for its throws, Strength for the perch): a potion he carries with that effect, when it isn't on him already. Null: none carried, or it's running. */
    public static String before(ClaudeEntity g, String work, Holder<net.minecraft.world.effect.MobEffect> effect) {
        if (g.hasEffect(effect)) return null;
        Predicate<ItemStack> gives = s -> { for (var e : s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) if (e.is(effect)) return true; return false; };
        return g.inventory.count(gives) == 0 ? null : take(g, gives, effect.unwrapKey().map(k -> k.location().getPath().replace('_', ' ')).orElse("it") + " for " + work);
    }
    private static Map<java.util.UUID, Integer> lastReflex; // (static: fields added live start null)
    /** Each life tick: low in a fight with a healing potion on him, it goes down before the next hit; burning in lava, fire resistance. */
    public static void reflex(ClaudeEntity g) {
        if (g.tickCount % 5 != 0 || g.isUsingItem() || !g.isAlive()) return;
        if (lastReflex == null) lastReflex = new HashMap<>(); Integer t0 = lastReflex.get(g.getUUID()); if (t0 != null && g.tickCount - t0 < 40 && g.tickCount >= t0) return;
        String r = null;
        if (g.isInLava() && !g.hasEffect(MobEffects.FIRE_RESISTANCE)) r = take(g, Brewing::fireRes, "in lava");
        else if (g.getHealth() <= w("potion.heal_hp", 8) && g.getLastHurtByMob() != null && g.tickCount - g.getLastHurtByMobTimestamp() < 60) r = take(g, Brewing::healing, "health " + (int) g.getHealth() + " in a fight");
        if (r != null) lastReflex.put(g.getUUID(), g.tickCount);
    }

    // ------------------------------------------------------------------ priced on the dragon path
    /**
     * Fire resistance brewed before the run's blaze work, a priced side step (never a row): only when a fortress trip is still
     * ahead (rods short), he has none on him, and everything for it is his to hand (wart, magma cream or slime and powder, a rod
     * for powder, bottles or glass, his stand or a rod for one); the brew's time against the burns it saves. Null: carrying on pays.
     */
    public static Skills.Step side(ClaudeEntity g, ServerLevel level, boolean say) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD || !Enchanting.dragon(g)) return null;
        var st = ClaudeLife.stored(g, level); java.util.function.ToIntFunction<Item> have = i -> g.inventory.count(s -> s.is(i)) + st.getOrDefault(i, 0);
        int eyes = have.applyAsInt(Items.ENDER_EYE), rods = have.applyAsInt(Items.BLAZE_ROD) + have.applyAsInt(Items.BLAZE_POWDER) / 2, rodsNeed = eyes <= 0 ? 7 : Math.max(0, (13 - eyes) / 2);
        int kit = (int) w("potion.fire_res_kit", 2), on = g.inventory.count(Brewing::fireRes);
        if (rods >= rodsNeed || on >= kit) return null;
        boolean cream = have.applyAsInt(Items.MAGMA_CREAM) > 0 || have.applyAsInt(Items.SLIME_BALL) > 0;
        boolean fuel = have.applyAsInt(Items.BLAZE_ROD) + have.applyAsInt(Items.BLAZE_POWDER) >= (stand(g, level) == null && have.applyAsInt(Items.BREWING_STAND) == 0 ? 2 : 1);
        boolean bottles = have.applyAsInt(Items.GLASS_BOTTLE) + g.inventory.count(holds(Items.POTION, Potions.WATER)) > 0 || have.applyAsInt(Items.GLASS) > 0 || have.applyAsInt(Items.SAND) >= 3;
        String no = have.applyAsInt(Items.NETHER_WART) == 0 ? "no nether wart (a fortress's)" : !cream ? "no magma cream, no slime ball for it" : !fuel ? "no blaze rod to spare for the stand and its fuel" : !bottles ? "no bottles, glass or sand" : water(g, level, 24) == null ? "no water in sight to fill bottles at" : null;
        double brewS = w("potion.brew_s", 70) + (stand(g, level) == null ? w("potion.stand_s", 15) : 0), gain = w("potion.fire_work_hp", 16) * w("kit.hp_s", 6) * Math.min(3, kit - on) / 2.0;
        var pick = Decide.choose(g, "potion.brew", "the fortress's blazes still ahead (rods " + rods + " of " + rodsNeed + "), " + on + " fire resistance on me", say, List.of(
            no != null ? Decide.Option.out("brew fire resistance", no) : Decide.Option.of("brew fire resistance", brewS - gain, "~" + Math.round(gain) + " s of burns saved for ~" + Math.round(brewS) + " s at the stand"),
            Decide.Option.of("carry on", 0, "the blazes without it")));
        return pick == null || !pick.name().startsWith("brew") ? null : new Skills.Step("brew", "fire_resistance", Math.min(3, kit - on));
    }
}
