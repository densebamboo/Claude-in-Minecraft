package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * Piglin bartering, the speedrunner's way to pearls (and fire resistance, obsidian, string): gold handed to adult piglins with a
 * gold piece on, what they throw back picked up and tallied, till the count. The odds are the game's own table (1.21.1
 * gameplay/piglin_bartering, 459 weight: pearls 10 for 2-4, so ~2.2% a trade and ~15 ingots a pearl; obsidian 40, crying
 * obsidian 40, string 20 for 3-9, fire resistance 8 plain and 8 splash, soul sand 40 for 2-8). The piglin rules a player knows
 * (PiglinAi): breaking a gold block, gold ore, gilded blackstone or a chest angers every idle piglin within 16, seen or not;
 * opening a chest or barrel angers the ones within 16 that see him; a brute never calms; a baby keeps the gold it takes.
 * And bastions, read by their pieces: which of the four kinds, what it holds, what it costs.
 */
public final class Barter {
    private Barter() {}
    private static double w(String n, double d) { return Weights.w(n, d); }

    /** Pearls an ingot brings on average: the table's pearl weight over its total, times 3 (2-4 a throw). */
    public static double pearlsPerIngot() { return w("barter.pearl_p", 10.0 / 459) * w("barter.pearl_mean", 3); }

    /** His gold as ingots: ingots, blocks (9), raw gold (smelted 1:1), nuggets (9 an ingot). */
    public static int goldOn(ClaudeEntity g) {
        var inv = g.inventory.items;
        return inv.countItem(Items.GOLD_INGOT) + 9 * inv.countItem(Items.GOLD_BLOCK) + inv.countItem(Items.RAW_GOLD) + 9 * inv.countItem(Items.RAW_GOLD_BLOCK) + inv.countItem(Items.GOLD_NUGGET) / 9;
    }

    /** A piglin that takes gold and barters: an adult (a baby keeps it), not after him, not admiring gold already (its hand is full till it throws). */
    static boolean taker(ClaudeEntity g, Piglin p) { return p.isAlive() && p.isAdult() && p.getTarget() != g && p.getOffhandItem().isEmpty() && !p.isConverting(); }
    /** What gold doesn't calm, known to him within r of a spot: brutes, adult hoglins, ghasts, anything already after him. */
    static List<Mob> threats(ClaudeEntity g, BlockPos at, double r) {
        return Perception.known(g, Mob.class, new AABB(at).inflate(r), m -> m.isAlive() && (m instanceof PiglinBrute || m instanceof Hoglin h && h.isAdult() || m instanceof net.minecraft.world.entity.monster.Ghast || m.getTarget() == g));
    }
    /** The piglins he knows of he can barter with now, nearest first: none with a brute, hoglin or ghast he knows of by it (a player doesn't walk into one for a trade). */
    public static List<Piglin> takers(ClaudeEntity g, double r) {
        List<Piglin> out = new ArrayList<>(Perception.known(g, Piglin.class, g.getBoundingBox().inflate(r, 12, r), p -> taker(g, p)));
        out.removeIf(p -> !threats(g, p.blockPosition(), w("barter.threat_blocks", 8)).isEmpty());
        out.sort(Comparator.comparingDouble(p -> p.distanceToSqr(g)));
        return out;
    }
    private static Map<UUID, Integer> heldSince; // piglin -> the tick he first saw it holding gold (static: fields added live start null)
    /** Adults busy with gold he knows of, and the ticks till the first of their throws (a piglin looks at gold 119 ticks from taking it): {count, ticks}. */
    static int[] busy(ClaudeEntity g, double r) {
        if (heldSince == null) heldSince = new HashMap<>();
        var bs = Perception.known(g, Piglin.class, g.getBoundingBox().inflate(r, 12, r), p -> p.isAlive() && p.isAdult() && p.getTarget() != g && p.getOffhandItem().is(Items.GOLD_INGOT));
        heldSince.keySet().removeIf(u -> bs.stream().noneMatch(p -> p.getUUID().equals(u)) || heldSince.size() > 256);
        int next = Integer.MAX_VALUE, n = 0; for (Piglin p : bs) { int held = g.tickCount - heldSince.computeIfAbsent(p.getUUID(), k -> g.tickCount); if (held > 200) continue; n++; next = Math.min(next, 119 - held); } // (one holding gold 10 s and more is no throw to wait for)
        return new int[] {n, Math.max(0, next)};
    }

    // ---- the guard: what turns the piglins on him ----
    /** Why breaking (open false) or opening (open true) this block now would turn piglins on him, or null: a guarded block broken with a calm piglin he knows of within 16 (the break angers them all, seen or not), a chest or barrel opened with one within 16 that has a line on him. Without gold on they're after him anyway. */
    public static String guardWhy(ClaudeEntity g, ServerLevel level, BlockPos pos, boolean open) {
        var s = level.getBlockState(pos);
        if (open ? !(s.getBlock() instanceof net.minecraft.world.level.block.ChestBlock || s.getBlock() instanceof net.minecraft.world.level.block.BarrelBlock) : !s.is(net.minecraft.tags.BlockTags.GUARDED_BY_PIGLINS)) return null;
        if (!PiglinAi.isWearingGold(g)) return null;
        var ps = Perception.known(g, Piglin.class, g.getBoundingBox().inflate(16), p -> p.isAlive() && p.getTarget() != g && (!open || p.hasLineOfSight(g)));
        if (ps.isEmpty()) return null;
        Piglin p = ps.stream().min(Comparator.comparingDouble(q -> q.distanceToSqr(g))).get();
        return (open ? "opening the " : "breaking the ") + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().replace('_', ' ') + " turns every piglin " + (open ? "that sees me" : "") + " within 16 on me, and " + ps.size() + " " + (open ? "see me" : "are") + " (the nearest " + (int) p.distanceTo(g) + " off)";
    }

    // ---- the barter itself: barter <item> <count> ----
    private static Map<UUID, Map<String, Integer>> start; private static Map<UUID, int[]> startGold; // (static: fields added live start null) what he held at the first hand-over, by name; {gold as ingots then, tick of the last round}
    /** What the step counts: pearls (with the eyes made of them), fire resistance potions, or the item named. */
    static int have(ClaudeEntity g, String t) {
        if (t.contains("pearl")) return g.inventory.count(x -> x.is(Items.ENDER_PEARL) || x.is(Items.ENDER_EYE));
        if (t.contains("fire")) return g.inventory.count(x -> (x.is(Items.POTION) || x.is(Items.SPLASH_POTION)) && x.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.FIRE_RESISTANCE));
        var it = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(t.contains(":") ? t : "minecraft:" + t));
        return it == Items.AIR ? 0 : g.inventory.count(x -> x.is(it));
    }
    static Map<String, Integer> pack(ClaudeEntity g) { Map<String, Integer> m = new HashMap<>(); for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack s = g.inventory.items.getItem(i); if (!s.isEmpty()) m.merge(s.getHoverName().getString(), s.getCount(), Integer::sum); } return m; }
    /** What the piglins have given him since the first hand-over, and the ingots it took: "23 ingots handed; back: 3 Ender Pearl, 1 Obsidian ...". */
    public static String tally(ClaudeEntity g) {
        if (start == null || !start.containsKey(g.getUUID())) return "no gold handed yet";
        Map<String, Integer> s0 = start.get(g.getUUID()), now = pack(g); List<String> got = new ArrayList<>();
        for (var e : now.entrySet()) { int d = e.getValue() - s0.getOrDefault(e.getKey(), 0); if (d > 0 && !e.getKey().toLowerCase().contains("gold")) got.add(d + " " + e.getKey()); }
        int given = Math.max(0, startGold.get(g.getUUID())[0] - goldOn(g));
        return given + " ingot(s) handed; back: " + (got.isEmpty() ? "nothing yet" : String.join(", ", got));
    }
    static String end(ClaudeEntity g, String line) { ClaudeMod.LOGGER.info("[Claude barter] {} (Barter.run)", line); if (start != null) start.remove(g.getUUID()); return line; }

    public static String run(ClaudeEntity g, ServerPlayer player, ServerLevel level, Skills.Step st) {
        String t = st.target() == null || st.target().isBlank() ? "ender_pearl" : st.target().toLowerCase().replace("minecraft:", "").replace(' ', '_');
        if (t.contains("cleric")) return cleric(g, level, st);
        int want = t.contains("pearl") && st.count() <= 1 ? com.claudemod.director.ClaudeLife.pearlsWanted(g) : Math.max(1, st.count()), have = have(g, t);
        if (start == null) { start = new HashMap<>(); startGold = new HashMap<>(); }
        int[] sg = startGold.get(g.getUUID()); if (sg != null && g.tickCount - sg[1] > 20 * 600) start.remove(g.getUUID()); // (a barter set down 10 min ago is a new one)
        if (have >= want) return end(g, "done: " + have + " " + t.replace('_', ' ') + " on me (" + want + " wanted): " + tally(g));
        if (level.dimension() != net.minecraft.world.level.Level.NETHER) return "failed: piglins live in the Nether: enter_portal first (" + have + "/" + want + " " + t.replace('_', ' ') + ")";
        // 1. a gold piece on: without it every piglin attacks on sight
        if (!PiglinAi.isWearingGold(g)) {
            ItemStack piece = null; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { ItemStack s = g.inventory.items.getItem(i); if (s.getItem() instanceof net.minecraft.world.item.ArmorItem a && a.getMaterial().is(net.minecraft.world.item.ArmorMaterials.GOLD)) piece = s; }
            g.skillQueue.addFirst(st);
            if (piece != null) { g.skillQueue.addFirst(new Skills.Step("wear", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(piece.getItem()).getPath(), 1)); return "my " + piece.getHoverName().getString().toLowerCase() + " on first: piglins attack anyone without gold on"; }
            if (g.inventory.items.countItem(Items.GOLD_INGOT) >= 4) { g.skillQueue.addFirst(new Skills.Step("wear", "golden_boots", 1)); g.skillQueue.addFirst(new Skills.Step("craft", "golden_boots", 1)); return "golden boots first (4 of my ingots): piglins attack anyone without gold on"; }
            g.skillQueue.removeFirst();
            return end(g, "failed: no gold piece on me and not 4 ingots for boots: piglins would attack (" + goldOn(g) + " gold)");
        }
        // 2. ingots: blocks, nuggets and raw gold made into them; gold in view mined where no piglin it would turn is about
        if (g.inventory.items.countItem(Items.GOLD_INGOT) == 0) {
            var inv = g.inventory.items; g.skillQueue.addFirst(st);
            if (inv.countItem(Items.GOLD_BLOCK) > 0) { g.skillQueue.addFirst(new Skills.Step("craft", "gold_ingot", 9 * inv.countItem(Items.GOLD_BLOCK))); return "my " + inv.countItem(Items.GOLD_BLOCK) + " gold block(s) into ingots for the piglins"; }
            if (inv.countItem(Items.GOLD_NUGGET) >= 9) { g.skillQueue.addFirst(new Skills.Step("craft", "gold_ingot", inv.countItem(Items.GOLD_NUGGET) / 9)); return "my " + inv.countItem(Items.GOLD_NUGGET) + " gold nuggets into ingots for the piglins"; }
            if (inv.countItem(Items.RAW_GOLD) > 0) { g.skillQueue.addFirst(new Skills.Step("smelt", "gold_ingot", inv.countItem(Items.RAW_GOLD))); return "smelting my " + inv.countItem(Items.RAW_GOLD) + " raw gold for the piglins"; }
            BlockPos ore = goldInView(g, level, true);
            if (ore != null) { g.tasks.add(new Task.Break(ore)); g.tasks.add(new Task.Pickup(40)); return "mining the " + level.getBlockState(ore).getBlock().getName().getString().toLowerCase() + " at " + ore.toShortString() + " for gold to barter (no piglin within 16 of me)"; }
            g.skillQueue.removeFirst();
            BlockPos watched = goldInView(g, level, false);
            return end(g, "failed: out of gold" + (start.containsKey(g.getUUID()) ? ": " + tally(g) : "") + "; " + have + "/" + want + " " + t.replace('_', ' ') + (watched != null ? " (gold at " + watched.toShortString() + ", but piglins within 16 would turn on me for it)" : " (gold: a bastion's blocks and chests, nether gold ore, gold ore at y -16)"));
        }
        // 3. the piglins: hand gold to each free one (a right-click, as a player gives it), toss it where the walk to one isn't safe; the throws picked up
        var ts = takers(g, 24); int[] bz = busy(g, 24);
        if (!start.containsKey(g.getUUID()) && !ts.isEmpty()) { start.put(g.getUUID(), pack(g)); startGold.put(g.getUUID(), new int[] {goldOn(g), g.tickCount}); }
        if (startGold.containsKey(g.getUUID())) startGold.get(g.getUUID())[1] = g.tickCount;
        if (ts.isEmpty()) {
            if (bz[0] > 0) { g.tasks.add(new Task.Wait(Math.max(10, Math.min(bz[1] + 5, 60)), false)); g.tasks.add(new Task.Pickup(30)); g.skillQueue.addFirst(st); return "all " + bz[0] + " piglin(s) by me are looking at their gold: the first throw in ~" + (bz[1] + 19) / 20 + " s, then picking it up (" + have + "/" + want + ")"; } // (a wait to the throw, not a pickup of nothing: 3 rounds in a second, the loop guard stopped it, stage 2220)
            var far = Perception.known(g, Piglin.class, g.getBoundingBox().inflate(64, 16, 64), p -> taker(g, p));
            var far0 = far.stream().filter(p -> threats(g, p.blockPosition(), w("barter.threat_blocks", 8)).isEmpty()).min(Comparator.comparingDouble(p -> p.distanceToSqr(g))).orElse(null);
            if (far0 != null) { g.tasks.add(new Task.GoTo(far0.blockPosition(), 3)); g.skillQueue.addFirst(st); return "to the piglin " + (int) far0.distanceTo(g) + " off to barter"; }
            return end(g, "failed: no piglin I know of to barter with" + (far.isEmpty() ? "" : " (the " + far.size() + " I know of have a brute, hoglin or ghast by them)") + (start.containsKey(g.getUUID()) ? ": " + tally(g) : "") + "; " + have + "/" + want);
        }
        int gave = 0, ingots = g.inventory.items.countItem(Items.GOLD_INGOT); List<String> how = new ArrayList<>();
        for (Piglin p : ts) {
            if (gave >= Math.min(ingots, (int) w("barter.at_once", 3))) break;
            if (p.distanceTo(g) <= 7 && g.hasLineOfSight(p) && !walkSafe(level, g.blockPosition(), p.blockPosition()) && toss(g, p)) { how.add("tossed one to the piglin " + (int) p.distanceTo(g) + " off (no safe walk to it)"); gave++; continue; }
            if (p.distanceTo(g) > 6) g.tasks.add(new Task.GoTo(p.blockPosition(), 2));
            g.tasks.add(new Task.Use(null, p.getUUID(), Items.GOLD_INGOT, 1)); how.add("one to the piglin " + (int) p.distanceTo(g) + " off"); gave++;
        }
        g.tasks.add(new Task.Pickup(20)); g.skillQueue.addFirst(st);
        String line = "bartering: " + String.join(", ", how) + "; " + tally(g) + " (" + have + "/" + want + " " + t.replace('_', ' ') + ", " + ingots + " ingots left)";
        ClaudeMod.LOGGER.info("[Claude barter] {} (Barter.run)", line);
        return line;
    }
    /** The ground on the straight line from a to b walkable: no lava on it or under it, no drop over 3 (a player crosses no lava for a trade). */
    static boolean walkSafe(ServerLevel level, BlockPos a, BlockPos b) {
        int n = (int) Math.ceil(Math.sqrt(a.distSqr(b))); if (n == 0) return true;
        for (int i = 1; i < n; i++) { BlockPos c = BlockPos.containing(a.getX() + (b.getX() - a.getX()) * (double) i / n + 0.5, a.getY(), a.getZ() + (b.getZ() - a.getZ()) * (double) i / n + 0.5);
            int down = 0; for (BlockPos q = c; down <= 4 && level.getBlockState(q).getCollisionShape(level, q).isEmpty(); q = q.below()) { if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) return false; down++; }
            if (down > 4) return false; }
        return true;
    }
    /** One ingot thrown toward the piglin (a Q at it): only with no baby piglin nearer the throw than it (a baby keeps the gold). */
    static boolean toss(ClaudeEntity g, Piglin p) {
        if (!Perception.known(g, Piglin.class, p.getBoundingBox().inflate(4), q -> q.isAlive() && q.isBaby()).isEmpty()) return false;
        int slot = -1; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) if (g.inventory.items.getItem(i).is(Items.GOLD_INGOT)) { slot = i; break; }
        if (slot < 0) return false;
        g.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition().add(0, -1.2, 0));
        g.drop(g.inventory.items.getItem(slot).split(1), false, true); g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        return true;
    }
    /** Gold he sees within 16 to mine for the barter (gold blocks, nether gold ore, gold ore, raw gold blocks), nearest first; free: only where no calm piglin he knows of is within 16 of him at it. */
    static BlockPos goldInView(ClaudeEntity g, ServerLevel level, boolean free) {
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(g.blockPosition().offset(-16, -8, -16), g.blockPosition().offset(16, 8, 16))) {
            var s = level.getBlockState(p); if (!(s.is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK) || s.is(net.minecraft.tags.BlockTags.GOLD_ORES) || s.is(net.minecraft.world.level.block.Blocks.RAW_GOLD_BLOCK))) continue;
            double d = p.distSqr(g.blockPosition()); if (d >= bd || !com.claudemod.director.ClaudeLife.canSee(g, level, p)) continue;
            if (free && !Perception.known(g, Piglin.class, new AABB(p).inflate(17), q -> q.isAlive() && q.getTarget() != g).isEmpty()) continue;
            bd = d; best = p.immutable();
        }
        return best;
    }

    // ---- pearls priced: the barter and a cleric's trade beside the hunt (HuntPatrol.decide) ----
    /** An enderman's pearls on average (0-1, no Looting): the hunt's options are each the next fight, so these are priced for that many pearls. */
    static double perKill() { return w("pearls.per_kill", 0.5); }
    /** The barter as a pearl option, in seconds for an enderman's worth of pearls: the walk to the piglins and the gold made ready spread over the pearls his gold buys (up to what's still wanted), and the hand-overs: a piglin looks at its gold ~6 s, he keeps up to 3 going at once. */
    public static Decide.Option pearlOption(ClaudeEntity g, ServerLevel level, int need) {
        String n = "barter with piglins";
        if (level.dimension() != net.minecraft.world.level.Level.NETHER) return Decide.Option.out(n, "piglins live in the Nether");
        int gold = goldOn(g); BlockPos more = gold > 0 ? null : goldInView(g, level, true);
        double mine = 0; if (gold == 0 && more != null) { boolean block = level.getBlockState(more).is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK); gold = block ? 9 : 1; mine = w(block ? "barter.gold_block_s" : "barter.gold_ore_s", block ? 8 : 6); }
        if (gold == 0) return Decide.Option.out(n, "no gold on me or in view");
        boolean piece = PiglinAi.isWearingGold(g) || com.claudemod.director.ClaudeLife.hasGoldPiece(g);
        if (!piece && g.inventory.items.countItem(Items.GOLD_INGOT) < 5) return Decide.Option.out(n, "no gold piece and not the 4 ingots for boots with gold over");
        var ts = takers(g, 48);
        if (ts.isEmpty()) return Decide.Option.out(n, "no piglin I know of to barter with, away from brutes and hoglins");
        double ppi = pearlsPerIngot(), get = Math.min(Math.max(1, need), (gold - (piece ? 0 : 4)) * ppi);
        double each = Math.max(w("barter.admire_s", 6) / Math.min(ts.size(), w("barter.at_once", 3)), w("barter.hand_s", 1.5)) + w("barter.pickup_s", 0.5);
        double walk = ts.get(0).distanceTo(g) * 1.2 / Decide.sprint(), fixed = walk + mine + (piece ? 0 : w("barter.boots_s", 10));
        double perPearl = each / ppi + fixed / Math.max(get, 0.01), s = perPearl * perKill();
        return Decide.Option.of(n, s, gold + " gold as ingots" + (mine > 0 ? " (to mine in view)" : "") + ", " + ts.size() + " piglin(s), ~" + Math.round(1 / ppi) + " ingots a pearl, ~" + String.format("%.1f", get) + " pearl(s) from it, ~" + Math.round(perPearl) + " s a pearl (priced for an enderman's " + perKill() + ")");
    }
    private static Map<UUID, java.util.Set<UUID>> noPearlTrade; // clerics whose window had no pearl trade
    /** A cleric's pearls (expert and master clerics: 2 of their 3 expert offers, so 2 in 3 of them sell a pearl for 5 emeralds; the level is the badge a player sees): the walk and the trades, for an enderman's worth. */
    public static Decide.Option clericOption(ClaudeEntity g, ServerLevel level, int need) {
        String n = "a cleric's pearls";
        var cl = Perception.known(g, Villager.class, g.getBoundingBox().inflate(96, 32, 96), v -> v.isAlive() && v.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.CLERIC && (noPearlTrade == null || !noPearlTrade.getOrDefault(g.getUUID(), java.util.Set.of()).contains(v.getUUID())));
        if (cl.isEmpty()) return Decide.Option.out(n, "no cleric I know of");
        var ex = cl.stream().filter(v -> v.getVillagerData().getLevel() >= 4).min(Comparator.comparingDouble(v -> v.distanceToSqr(g))).orElse(null);
        if (ex == null) return Decide.Option.out(n, "the cleric's badge says level " + cl.get(0).getVillagerData().getLevel() + ": pearls come at expert (4)");
        int em = g.inventory.items.countItem(Items.EMERALD), cost = (int) w("cleric.pearl_emeralds", 5);
        if (em < cost) return Decide.Option.out(n, em + " emerald(s) on me, " + cost + " a pearl");
        int can = Math.min(Math.max(1, need), em / cost);
        double s = (ex.distanceTo(g) * 1.2 / Decide.sprint() + w("cleric.trade_s", 4)) / (can * w("cleric.offer_p", 2.0 / 3)) * perKill();
        return Decide.Option.of(n, s, "an expert cleric " + (int) ex.distanceTo(g) + " off, " + em + " emeralds: up to " + can + " pearl(s), the pearl trade 2 in 3 of them");
    }
    /** barter cleric: to the nearest expert cleric he knows, open its window, buy its pearls (a window with no pearl trade: that cleric is off the list). */
    static String cleric(ClaudeEntity g, ServerLevel level, Skills.Step st) {
        int want = st.count() <= 1 ? com.claudemod.director.ClaudeLife.pearlsWanted(g) : st.count(), have = have(g, "pearl");
        if (g.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu mm) {
            var offers = mm.getOffers(); int ix = -1; for (int i = 0; i < offers.size(); i++) if (offers.get(i).getResult().is(Items.ENDER_PEARL)) ix = i;
            Villager v = level.getEntitiesOfClass(Villager.class, g.getBoundingBox().inflate(8), x -> x.getTradingPlayer() == g).stream().findFirst().orElse(null);
            if (ix < 0) { if (v != null) { if (noPearlTrade == null) noPearlTrade = new HashMap<>(); noPearlTrade.computeIfAbsent(g.getUUID(), k -> new java.util.HashSet<>()).add(v.getUUID()); } g.closeContainer(); return end(g, "failed: this cleric's offers hold no pearl trade (it drew the other two of its expert three)"); }
            String r = com.claudemod.director.Hands.trade(g, mm, ix + 1, Math.max(1, want - have)); g.closeContainer();
            return end(g, r + " (" + have(g, "pearl") + "/" + want + " pearls)");
        }
        var o = clericOption(g, level, want - have); if (o.no() != null) return end(g, "failed: " + o.no());
        var ex = Perception.known(g, Villager.class, g.getBoundingBox().inflate(96, 32, 96), v -> v.isAlive() && v.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.CLERIC && v.getVillagerData().getLevel() >= 4).stream().min(Comparator.comparingDouble(v -> v.distanceToSqr(g))).get();
        if (ex.distanceTo(g) > 6) g.tasks.add(new Task.GoTo(ex.blockPosition(), 2));
        g.tasks.add(new Task.Use(null, ex.getUUID(), null, 1)); g.skillQueue.addFirst(st);
        return "to the expert cleric " + (int) ex.distanceTo(g) + " off for its pearls (" + have + "/" + want + ")";
    }

    // ---- bastions by their pieces ----
    /** Which of the four bastions a cell he saw belongs to, by its piece (the server's data says only which piece a seen block is in): "treasure", "bridge", "hoglin stables", "housing units", or null. */
    public static String bastionKind(ServerLevel level, BlockPos seen) {
        for (int r : new int[] {1, 8, 24}) for (var p : com.claudemod.director.Structures.piecesNear(level, seen, r)) { if (!p.id().contains("bastion")) continue; String k = p.name();
            if (k.contains("bastion/treasure")) return "treasure"; if (k.contains("bastion/bridge")) return "bridge"; if (k.contains("bastion/hoglin_stable")) return "hoglin stables"; if (k.contains("bastion/units")) return "housing units"; }
        return null;
    }
    /** What a player knows each kind holds and costs. */
    public static String bastionNote(String kind) {
        return switch (kind == null ? "" : kind) {
            case "treasure" -> "the treasure room: a lava pit with the treasure chest on its centre (netherite ingot 15%, debris, diamond gear; ~15 gold a chest), dozens of gold blocks in its walls, brutes on guard, a magma cube spawner";
            case "bridge" -> "the bridge: a bridge over lava to its gate, a chest or two (gold, a crossbow, arrows), gold blocks, a few brutes";
            case "hoglin stables" -> "the hoglin stables: hoglin pens (40 HP, they toss you; gold doesn't calm them), chests with gold blocks and netherite scrap, high ramps";
            case "housing units" -> "the housing units: rooms full of piglins to barter with, brutes among them, chests (debris, gold, a crossbow)";
            default -> "a bastion: piglins, brutes, gold";
        };
    }
    /** Gold (as ingots) a player expects from a kind's chests and walls: its chest tables' gold and the gold blocks it shows. */
    static double bastionGold(String kind) { return switch (kind == null ? "" : kind) { case "treasure" -> w("bastion.gold_treasure", 15 + 9 * 8); case "hoglin stables" -> w("bastion.gold_stables", 3 * 4.4 + 9 * 2); case "bridge" -> w("bastion.gold_bridge", 2 * 2 + 9 * 3); default -> w("bastion.gold_units", 4 * 2.6 + 9 * 2); }; }
    /**
     * Into the bastion he's at for its gold and chests, or left alone (bastion.go): its worth, the gold as pearls bartered while
     * pearls are short (else bastion.ingot_s an ingot), against the walk and every brute and hoglin he knows of in it (a brute: 50 HP,
     * ~10 a hit through iron; HuntPatrol.fightS's sums at those numbers). Null: in; else the line he leaves it with.
     */
    /** The fight with that many brutes (50 HP, ~13 a hit with their axe on Normal) and adult hoglins (40 HP, ~6 a hit and a toss), one after another at his swing, their hits through his armor weighed at his health and food (Decide.hpS, as HuntPatrol.fightS does an enderman's). */
    static double foeFightS(ClaudeEntity g, int brutes, int hoglins) {
        if (brutes + hoglins == 0) return 0;
        double[] m = HuntPatrol.melee(g); double armor = g.getArmorValue(), tough = g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        double len = 0, hp = 0, worst = 0;
        for (int i = 0; i < brutes + hoglins; i++) { boolean b = i < brutes; double l = Math.ceil(w(b ? "bastion.brute_hp" : "bastion.hoglin_hp", b ? 50 : 40) / m[0]) * m[1], dmg = w(b ? "bastion.brute_hit_hp" : "bastion.hoglin_hit_hp", b ? 13 : 6);
            double per = dmg * (1 - Math.min(20, Math.max(armor / 5, armor - dmg / (2 + tough / 4))) / 25); len += l; hp += l * w("bastion.foe_hits_per_s", 0.5) * per; worst = Math.max(worst, per); }
        return len + w("pearls.fight_s", 4) * (brutes + hoglins) + Decide.hpS(g, g.getHealth(), 0, hp, worst, (int) Math.ceil(len) + 1);
    }
    public static String bastionLeave(ClaudeEntity g, ServerLevel level) {
        Perception.Sighting s = null; double bd = Double.MAX_VALUE;
        for (var s0 : Perception.sightings(g)) if (s0.dim() == level.dimension() && s0.id().contains("bastion")) { double d = s0.nearestCell(g.position()).distSqr(g.blockPosition()); if (d < bd) { bd = d; s = s0; } }
        if (s == null) return null;
        String kind = bastionKind(level, s.saw()); BlockPos at = s.nearestCell(g.position());
        int need = Math.max(0, com.claudemod.director.ClaudeLife.pearlsWanted(g) - have(g, "pearl"));
        double gold = bastionGold(kind), worth = need > 0 ? Math.min(gold * pearlsPerIngot(), need) / perKill() * w("pearls.hunt_s_each", 90) : gold * w("bastion.ingot_s", 4);
        var foes = Perception.known(g, Mob.class, new AABB(at).inflate(32, 16, 32), m -> m.isAlive() && (m instanceof PiglinBrute || m instanceof Hoglin h && h.isAdult()));
        int brutes = (int) foes.stream().filter(m -> m instanceof PiglinBrute).count(); double fight = foeFightS(g, brutes, foes.size() - brutes);
        double cost = Math.sqrt(bd) * 1.2 / Decide.sprint() + fight + w("bastion.walk_s", 60);
        var pick = Decide.choose(g, "bastion.go", (kind == null ? "a bastion" : "the " + kind) + " " + (int) Math.sqrt(bd) + " off, " + foes.size() + " brute(s)/hoglin(s) known", true, List.of(
                Decide.Option.of("in for its gold and chests", cost - worth, "~" + Math.round(gold) + " gold as ingots (" + (need > 0 ? need + " pearls short: bartered" : "no pearls wanted") + ") worth ~" + Math.round(worth) + " s, against the way in ~" + Math.round(cost) + " s (" + foes.size() + " to fight ~" + Math.round(fight) + " s)"),
                Decide.Option.of("leave it alone", 0, "nothing gained, nothing spent")));
        return pick == null || pick.name().startsWith("in") ? null : "done: left " + (kind == null ? "the bastion" : "the " + kind + " bastion") + " alone: " + bastionNote(kind) + "; its gold isn't worth the " + foes.size() + " brute(s)/hoglin(s) and the way in now";
    }
}
