package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Kit;
import com.claudemod.director.Procure;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Clocks;
import com.claudemod.entity.life.Consent;
import com.claudemod.entity.life.DeathLog;
import com.claudemod.entity.life.Decide;
import com.claudemod.entity.life.Food;
import com.claudemod.entity.life.PortalMap;
import com.claudemod.entity.life.Stuck;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.TripPlan;
import com.claudemod.entity.life.Weights;
import com.claudemod.entity.nav.ActionPath;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a job of his mind's comes upon that the call didn't name goes back to his mind before his body does it (audit 12-22, 2: he called for a walk to a bed, his
 * body added a dig through somebody's roof). Asked in one place, where work enters his queue (Gate.admits). The first case: breaking what is somebody's, or part of
 * a building. The job stops with nothing of it broken, and its end says what is in the way, whose it is and what each way costs. The same call again is his yes, to
 * the blocks he was told of and for that call alone; a person's blocks take their own word. A reflex never asks (Broken tells him of it after).
 */
public final class Question {
    private Question() {}

    /** A dig his body is about to queue. True: not this one, the job stops to ask. */
    public static boolean holds(ClaudeEntity g, Task t) {
        Job j = t instanceof Task.Break && Mind.on(g) ? Job.on(g) : null; if (j == null || !j.cut.isEmpty() || t.equals(g.currentTask) || reflex(g, j)) return false; // (in his hands already: put back in the queue for a step nearer)
        ServerLevel level = (ServerLevel) g.level(); BlockPos p = ((Task.Break) t).pos(); if (!com.claudemod.entity.life.FarSight.there(level, p)) return false;
        BlockState s = level.getBlockState(p); GlobalPos at = GlobalPos.of(level.dimension(), p.immutable()); String whose = s.canBeReplaced() ? null : Broken.theirs(g, j, level, at, s); if (whose == null) return false;
        if (!ActionPath.structureDigOk(level, p) && (!whose.isEmpty() || ActionPath.structureBlock(level, p))) return false; // (no way of his was let through there: his body turns that dig down by itself, WorkGoal.doBreak)
        if (whose.isEmpty() ? j.yes.contains(at) : word(g, j, whose)) { if (!whose.isEmpty()) Consent.given(g, p, words(j)); return false; }
        if (j.open.put(at, whose) == null) ClaudeMod.LOGGER.info("[Claude job] {} {}: {} at {} is in the way, {}: not broken, his mind is asked; queued by {} (Question.holds)", j.id, j.what, Job.id(s.getBlock().asItem()), Job.xyz(p), whose.isEmpty() ? "a building's" : whose + "'s", ClaudeEntity.originOf(t));
        return true;
    }
    /** Air, fire, lava, rock he's stuck in, a mob on him: his body's to act on, now. The cover he called for himself is a reflex only with something after him. */
    private static boolean reflex(ClaudeEntity g, Job j) {
        boolean asked = j.step != null && j.step.skill().equals("shelter");
        return g.isOnFire() || g.isInLava() || g.isInWall() || g.getAirSupply() < g.getMaxAirSupply() || g.currentTask instanceof Task.Flee || (g.buildingCover() || g.holdingCover()) && (!asked || !Tools.after(g).isEmpty());
    }
    private static String words(Job j) { return j.call == null || !j.call.has("permission") ? "" : j.call.get("permission").getAsString(); }
    private static boolean word(ClaudeEntity g, Job j, String owner) { return !words(j).isEmpty() && Mind.of(g).said(owner, words(j)); }

    /** A new call: the same one again, whose last job stopped to ask within ten minutes, is a yes to what he was told of (other calls between them change nothing: he may have asked for two things at once). */
    static void again(ClaudeEntity g, Job j) { Job was = null; for (Job o : g.jobs) if (o != j && same(o, j)) was = o; if (was != null && !was.open.isEmpty() && g.tickCount - was.ended < 20 * 600) { j.yes.addAll(was.yes); j.yes.addAll(was.open.keySet()); } }
    private static boolean same(Job a, Job b) { return a.call != null && b.call != null && a.what.split(" ")[0].equals(b.what.split(" ")[0]) && asked(a.call).equals(asked(b.call)); }
    private static JsonObject asked(JsonObject in) { JsonObject o = in.deepCopy(); o.remove("why"); o.remove("permission"); return o; }

    /** Before his hands are judged free (ClaudeLife.mindTick): what the queue held back stops the job, and the question is its end. The whole way was queued by now, so it is asked about once, all of it. */
    public static void tick(ClaudeEntity g) { Job j = Job.on(g); if (j == null || j.open.isEmpty() || !j.cut.isEmpty()) return; j.cut = text(g, j); ClaudeLife.interrupt(g, "his mind is asked", false); }

    /**
     * A trip his mind called for starts with what's on him: what his body would have fetched first is told as it starts, once a job, and not again for the same shortfall within
     * two minutes (he went on knowing it). BUGS G5, 02:27:26 12-22: "wanna continue that", strip_mine, and 101 s at a tree for 29 coal. Asked where the errand is thought up,
     * not at the queue: there it looks like any of a job's own steps (the pickaxe an ore takes is one).
     */
    public static void asIs(ClaudeEntity g, String skill, String fact) { asIs(g, skill, "the kit", fact); }
    /** ... and what else his body would do first (heal, arm himself, eat, go home for armor), each told once a job: {@code about} says which. */
    public static void asIs(ClaudeEntity g, String skill, String about, String fact) {
        Job j = Job.on(g); if (j == null || !j.asIs.add(about) || Mind.of(g).warned("as is " + (fact = Job.words(fact)))) return;
        if (j.asIs.size() > 1) { Mind.of(g).event("[body] On " + skill + " still: " + fact + " That isn't done first unless you call for it.", true); return; }
        int torches = g.inventory.count(x -> x.is(Items.TORCH)), coal = g.inventory.count(x -> x.is(Items.COAL) || x.is(Items.CHARCOAL)), logs = g.inventory.count(x -> x.is(ItemTags.LOGS));
        Mind.of(g).event("[body] You start on " + skill + " with what's on you: " + torches + " torches, " + coal + " coal or charcoal, " + logs + " logs, " + Kit.food(g) + " meals. " + fact + " That isn't done first unless you call for it: go on, or `stop` and see to it.", true);
    }

    /**
     * He sets out for the Nether: what a player looks over before stepping in, and what each thing he's without costs from here, by the plan `obtain` would run. Told once a job as the walk
     * to the portal begins, and again within two minutes only when he's short of something else (Day to Day 12-22: "for the Nether that one line decides whether he lives").
     */
    public static void nether(ClaudeEntity g, ServerLevel level) {
        Job j = Mind.on(g) ? Job.on(g) : null; if (j == null || !j.asIs.add("the Nether")) return; // (his old head has jobs too)
        List<String> worn = new ArrayList<>(), bare = new ArrayList<>(), cost = new ArrayList<>(); Map<Item, Integer> iron = new LinkedHashMap<>(), all = new LinkedHashMap<>(); boolean goldOn = false, gold = ClaudeLife.hasGoldPiece(g);
        for (Item i : new Item[] {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS}) { var slot = ((ArmorItem) i).getEquipmentSlot(); ItemStack on = g.getItemBySlot(slot); if (on.isEmpty()) bare.add(slot.getName()); else worn.add(Job.id(on.getItem()));
            goldOn |= on.getItem() instanceof ArmorItem a && a.getMaterial().is(ArmorMaterials.GOLD); if (!Kit.has(g, i) && (gold || i != Items.IRON_BOOTS)) iron.put(i, 1); } // (with no gold piece his feet are where one goes)
        ItemStack sword = g.getInventory().items.stream().filter(x -> x.getItem() instanceof SwordItem).max(java.util.Comparator.comparingDouble(x -> ((SwordItem) x.getItem()).getTier().getAttackDamageBonus())).orElse(ItemStack.EMPTY);
        boolean shield = Kit.shield(g); double hit = Weights.w("recovery.piglin_hit_hp", 7); int blocks = g.inventory.count(ActionPath::moveBlock), want = (int) Weights.w("recovery.run_blocks", 64), meals = (int) Math.ceil(Kit.foodShort(g) / Food.mealPts());
        var food = Kit.foodAsk(g); String dark = Kit.heldForLight(g);
        if (food != null) cost.add(Job.id(food.item()) + " " + (food.count() + g.inventory.count(x -> x.is(food.item()))) + " ~" + Math.round(Kit.foodPickS.getOrDefault(g.getUUID(), Double.NaN)) + " s"); else if (meals > 0) cost.add("food: " + (dark != null ? dark + ", once it's light" : "none nearer than what you'd find on the way"));
        price(g, level, iron, cost, all); if (sword.isEmpty()) price(g, level, Map.of(Items.IRON_SWORD, 1), cost, all); if (!shield) price(g, level, Map.of(Items.SHIELD, 1), cost, all);
        if (blocks < want) price(g, level, Map.of(Items.COBBLESTONE, g.inventory.count(x -> x.is(Items.COBBLESTONE)) + want - blocks), cost, all); if (!gold) price(g, level, Map.of(Items.GOLDEN_BOOTS, 1), cost, all);
        if (all.size() > 1) { var p = Procure.planAll(g, level, all); if (p.problem() == null) cost.add("all of these" + (meals > 0 ? " but the food" : "") + " in one go ~" + Math.round(p.seconds()) + " s"); }
        if (Mind.of(g).warned("the Nether without " + all.keySet() + (meals > 0))) return;
        Mind.of(g).event("[body] You set out for the Nether. " + Tools.you(g) + " On you for it: " + Kit.food(g) + " meals" + (meals > 0 ? " (" + meals + " short of a long trip)" : "") + "; armor " + g.getArmorValue() + " (" + (worn.isEmpty() ? "nothing on" : String.join(", ", worn) + (bare.isEmpty() ? "" : "; bare: " + String.join(", ", bare))) + "), so a piglin's hit of " + Math.round(hit) + " takes "
                + String.format(java.util.Locale.ROOT, "%.1f", Decide.throughArmor(g, hit)) + "; " + (sword.isEmpty() ? "no sword" : Job.id(sword.getItem())) + "; " + (shield ? "a shield" : "no shield") + "; " + blocks + " blocks to bridge and wall with; " + (goldOn ? "gold on, so piglins leave you be till you hit one, dig gold or open a chest by them" : (gold ? "gold in your pack, not on" : "no gold on") + ": piglins that see you attack") + "."
                + (cost.isEmpty() ? "" : " What more costs from here, by your body's sums: " + String.join("; ", cost) + ". None of it is done first unless you call for it (`obtain`): go on, or `stop` and see to it."), !cost.isEmpty());
    }
    /** He sets out for a portal, or stands in one, that leads out of the world he lives in: how he is and what he has on him, while he can still turn back (what a player looks over first; the prices in `nether` are his old body's). "": he's heard it within two minutes, or it's no such portal. */
    public static String leaving(ClaudeEntity g, net.minecraft.world.level.block.Block b) {
        if (!(b instanceof net.minecraft.world.level.block.Portal) || g.level().dimension() != net.minecraft.world.level.Level.OVERWORLD || Mind.of(g).warned("out through a portal")) return "";
        return " " + Tools.you(g) + Tools.has(g);
    }
    /**
     * What lies where he died, as a player weighs going back: what it is, how long it still lies there, the way, what he knows to be about, and what all of it would cost to get again. His
     * call, never his body's (it dropped the job he was on and ran back by itself; stage 2013). Told with the death, and once more when its clock starts to run (Mind.pile).
     */
    static String pile(ClaudeEntity g, DeathLog.Death d) {
        ServerLevel level = (ServerLevel) g.level(); String dim = PortalMap.dim(level); boolean here = d.dim.equals(dim); d.told = g.getServer().getTickCount(); d.toldRuns = here && level.isPositionEntityTicking(d.at);
        d.toldThreat = d.threat;
        int left = DeathLog.left(g, level, d);
        List<String> what = new ArrayList<>(List.of(d.what.split(", "))); what.sort(java.util.Comparator.comparingDouble(w -> -DeathLog.worthS(w)));
        String lie = "Your things lie where you died, at " + Job.xyz(d.at) + (here ? "" : " in the " + d.dim.replace("the_", "")) + ": " + Broken.some(what, ", ", 16) + ". " + (d.burnt.isEmpty() ? "" : "Burned there already: " + Broken.some(List.of(d.burnt.split(", ")), ", ", 16) + "; what lies near it may yet. ") + Math.max(0, left / 20) + " s left on them" + (d.toldRuns ? ", and running" : "; it runs only while somebody is near them") + "."; for (var o : DeathLog.beside(g, d.dim, d.at)) if (o != d && o.told != d.told) lie += " In the same place, " + Math.round(Math.sqrt(o.at.distSqr(d.at))) + " blocks off at " + Job.xyz(o.at) + ", lies what fell when you died there " + (o.time < d.time ? "before" : "after that") + ": " + DeathLog.left(g, level, o) / 20 + " s left on it."; String what0 = DeathLog.threatNote(g, d.dim, d.at) + ". " + arms(g);
        if (com.claudemod.body.Body.on()) return lie + " " + org.apache.commons.lang3.StringUtils.capitalize(what0); // (no seconds for the way: the old body's sum digs through every block of Nether that isn't loaded. The speedrun of 12-25, 22:19:37: "~1236 s there", and he was through the portal in 208 s)
        double run = DeathLog.tripS(g, d.dim, d.at), there = TripPlan.leg(g, dim, g.blockPosition(), d.dim, d.at).s(); String sum = Job.words(DeathLog.lastTripSaid);
        return lie + " The way: ~" + Math.round(there) + " s there; there and back "
                + (run < 1e6 ? "~" + Math.round(run) + " s" : "more than you have") + " by your body's sums, the hits it expects counted in (" + sum + "); " + what0 + " Getting it all again: ~" + Math.round(DeathLog.worthS(d.what)) + " s. Going back is your call, and one call: `skill` recover_drops, target " + Job.xyz(d.at) + (here ? "" : " " + d.dim) + "."
                + (d.toldRuns && DeathLog.next(g, dim) == d ? " Your body leaves you at what you're on; only with your hands free and not a word or a call from you it goes by itself." : "");
    }
    /** What of his still lies where he died, near him, and for how long: behind what he has just picked up. (The dragon run of 12-24, 01:53: he fetched cobblestone 70 blocks downstream while his diamond boots ran out of time 8 blocks below him) */
    static String still(ClaudeEntity g) {
        ServerLevel level = (ServerLevel) g.level(); StringBuilder s = new StringBuilder();
        for (var d : DeathLog.beside(g, PortalMap.dim(level), g.blockPosition())) { List<String> what = new ArrayList<>(List.of(d.what.split(", "))); what.sort(java.util.Comparator.comparingDouble(w -> -DeathLog.worthS(w))); s.append(" Still lying where you died, at ").append(Job.xyz(d.at)).append(": ").append(Broken.some(what, ", ", 8)).append("; ").append(DeathLog.left(g, level, d) / 20).append(" s left on them."); }
        return s.toString();
    }
    /** What he has on him for a fight. */
    static String arms(ClaudeEntity g) { return "On you for a fight: " + (com.claudemod.entity.goals.WorkGoal.properWeapon(g) ? "your " + Job.id(com.claudemod.entity.goals.WorkGoal.bestWeapon(g).getItem()) : "no proper weapon") + ", armor " + g.getArmorValue() + "."; }
    /** Once it's getting dark: what the open has cost him at night so far, and what of his own is near. Where to be is his call. */
    static String night(ClaudeEntity g) {
        long t = g.level().getDayTime() % 24000; if (g.level().dimensionType().hasFixedTime() || t < 10742 || t > 23460) return "";
        double[] k = com.claudemod.entity.life.NightSky.rate(g); var own = Tools.night(g, (ServerLevel) g.level());
        return " Out in the open at night something has got at you about every " + Math.round(1 / k[0]) + " s so far, for about " + Math.round(k[1]) + " health each time." + (own.isEmpty() ? "" : " You know of " + String.join("; ", own) + ".");
    }
    /** Is it time to go, if he wants to be at the nearest bed he knows that's nobody else's before the night's first monsters can come? One on him takes no way; none: yes. */
    static boolean leave(ClaudeEntity g, long day) {
        ServerLevel level = (ServerLevel) g.level(); if (g.getInventory().contains(net.minecraft.tags.ItemTags.BEDS)) return false; var beds = Tools.beds(g, level).stream().filter(q -> Tools.whose(g, q) == null).toList(); // shortcut: a straight line at a run, too short from deep in a mine; the walk's own way once that's to be had cheaply
        return beds.isEmpty() || day + Clocks.eta(g.blockPosition(), beds.get(0)) * 20 * Tools.pace(level) >= com.claudemod.entity.life.Decide.darkAt(level, day);
    }
    /** ... with the death itself: what he had on him, or that nothing is left of it. "": nothing fell. */
    static String lost(ClaudeEntity g) {
        var l = DeathLog.of(g); var d = l.isEmpty() ? null : l.get(l.size() - 1); if (d == null || d.told >= 0 || d.what.isEmpty() || Math.abs(g.level().getGameTime() - d.time) > 20 * 120) return "";
        return " " + (d.pending() ? pile(g, d) : "What you had on you: " + Job.words(d.status) + ".");
    }
    /** What came up on a job that he should know, once a job. It goes on. */
    public static void fact(ClaudeEntity g, String about, String line) { Job j = Job.on(g); if (j != null && j.asIs.add(about)) Mind.of(g).event("[body] " + line, true); }
    /** On the way back to his things: more about them than he was told of. */
    public static void guards(ClaudeEntity g, BlockPos spot) {
        var ms = DeathLog.knownAt(g, spot, false); int was = 0; for (var d : DeathLog.of(g)) if (d.at.equals(spot)) was = d.toldThreat; if (ms.size() <= was) return;
        Map<String, Integer> kinds = new java.util.TreeMap<>(); ms.forEach(m -> kinds.merge(m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT), 1, Integer::sum));
        fact(g, "the pile's guards", "By your things at " + Job.xyz(spot) + " now: " + String.join(", ", kinds.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) + ". " + arms(g) + " You go in as you called: `stop` if you'd rather not. " + Tools.you(g));
    }
    /** These, from here: how long, and the trips in it. */
    private static void price(ClaudeEntity g, ServerLevel level, Map<Item, Integer> what, List<String> cost, Map<Item, Integer> all) {
        if (what.isEmpty()) return; var p = Procure.planAll(g, level, what); all.putAll(what);
        String how = p.problem() != null ? p.problem() : String.join(", ", p.steps().stream().filter(s -> !s.skill().equals("craft")).map(s -> s.skill() + " " + s.target() + " " + s.count()).toList());
        cost.add(String.join(", ", what.entrySet().stream().map(e -> Job.id(e.getKey()) + (e.getValue() > 1 ? " " + e.getValue() : "")).toList()) + (p.problem() != null ? ": no way from here (" + Job.words(how) + ")" : " ~" + Math.max(1, Math.round(p.seconds())) + " s (" + (how.isEmpty() ? p.fromChests().isEmpty() ? "a craft" : "out of your chests" : how) + ")"));
    }

    static String text(ClaudeEntity g, Job j) {
        ServerLevel level = (ServerLevel) g.level(); Map<String, List<String>> by = new LinkedHashMap<>(); List<String> stays = new ArrayList<>(); double dig = 0; boolean way = true;
        for (var e : j.open.entrySet()) { BlockPos p = e.getKey().pos(); BlockState s = level.getBlockState(p); ItemStack one = new ItemStack(s.getBlock()); String block = Job.id(one.getItem()) + " at " + Job.xyz(p); boolean back = ActionPath.structureDigOk(level, p);
            by.computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(block); dig += Stuck.digS(g, level, p); way &= back;
            String no = !back ? "your body wouldn't see to it" : g.inventory.count(x -> x.is(one.getItem())) > 0 ? null : !g.inventory.hasRoomFor(one) ? "no room in your pack for the piece" : Block.getDrops(s, level, p, null, g, ItemStack.EMPTY).stream().noneMatch(x -> x.is(one.getItem())) ? "it breaks to nothing you could put back" : null;
            if (no != null) stays.add(block + " (" + no + ")"); }
        List<String> people = by.keySet().stream().filter(w -> !w.isEmpty()).toList();
        return "something is in the way that isn't yours and that this call didn't name: " + String.join("; ", by.entrySet().stream().map(e -> Broken.some(e.getValue(), ", ", 12) + (e.getKey().isEmpty() ? " (part of a building)" : " (" + e.getKey() + "'s)")).toList()) + ". Nothing of it is broken. Through it: " + Job.secs((int) Math.ceil(dig * 20)) + " of digging"
                + (j.to == null ? "" : ", then about " + Math.round(Clocks.eta(g.blockPosition(), j.to)) + " s on") + "; " + (stays.isEmpty() ? "each goes back in behind you" : "staying open behind you: " + Broken.some(stays, ", ", 6)) + "." + (way ? " Round it: you didn't find another way, which doesn't mean there is none." : "")
                + (people.isEmpty() ? "" : " Through what is " + String.join(" and ", people) + "'s only on their word: the same call with that whole line of theirs from chat in `permission`, or ask them.") + (by.containsKey("") ? " The same call again goes through the building's blocks named here, and only those" : "");
    }
}
