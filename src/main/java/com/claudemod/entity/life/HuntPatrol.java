package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * The pearl hunt's patrol (the user, 2026-11-01: "explore it while patroling, then intelligently patrol the most optimal area for
 * hunting"). Live 15:23 each re-decision queued a bare explore, its targets flipping (-121,76,-916 then -87,64,-919). His memory, per
 * dimension, on a 16-block grid: when he last walked each cell, and where endermen were seen or fought (a weight that halves every 10
 * minutes). The next patrol point is the best of the seen ground he can stand on 16-32 out in 12 directions, scored by: endermen
 * there or near (the pull), ground walked in the last 2 minutes (the push), the user's biome rules (in the Nether a warped forest; in
 * the overworld open ground over forest and jungle, where the trees block the view), and his heading held (no flip-flopping).
 */
public final class HuntPatrol {
    private HuntPatrol() {}

    static final int CELL = 16;
    /** Endermen seen a minute per 1000 square blocks of warped forest (shortcut: a rough figure, tune it from the pearls lines once hunts log sightings). */
    static final double RATE = 1.0, TYPICAL = 3000, SEARCH_S = 120;
    static final class Book { final Map<Long, Long> walked = new HashMap<>(); final Map<Long, double[]> hunt = new HashMap<>(); Double heading; } // hunt: {weight, server tick it was last added to}
    private static Map<UUID, Map<String, Book>> books; // (static: fields added live start null)
    static Book book(ClaudeEntity g, ServerLevel level) { if (books == null) books = new HashMap<>(); return books.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(PortalMap.dim(level), k -> new Book()); }
    public static void reset(ClaudeEntity g) { if (books != null) books.remove(g.getUUID()); if (picks != null) picks.remove(g.getUUID()); }

    /**
     * The endermen he's gone after and not killed (Day to Day, live 19:29-19:37: an angry one 4 down a pit, in sight; 15 s of swings at
     * air, the watchdog broke the fight off, and the hunt picked the same one again, 8 times in 7 minutes). Picked 3 times in 2 minutes
     * and still alive: let be for 2 minutes, as a player gives up on one he can't get at and looks for another.
     */
    private static Map<UUID, Map<UUID, java.util.ArrayDeque<Long>>> picks;
    private static java.util.ArrayDeque<Long> picksOf(ClaudeEntity g, UUID em) { if (picks == null) picks = new HashMap<>(); return picks.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(em, k -> new java.util.ArrayDeque<>()); }
    static final long PICK_WINDOW = 20L * 120, LET_BE = 20L * 120;
    /** He goes after this one now. */
    public static void picked(ClaudeEntity g, UUID em) { var q = picksOf(g, em); q.addLast(now(g)); while (q.size() > 8) q.pollFirst(); }
    /** Let be: picked 3+ times within 2 minutes, the last of them under 2 minutes ago. */
    public static boolean letBe(ClaudeEntity g, UUID em) {
        if (picks == null || !picks.containsKey(g.getUUID())) return false;
        var q = picks.get(g.getUUID()).get(em); if (q == null || q.size() < 3) return false;
        long now = now(g), last = q.peekLast(); int recent = 0; for (long t : q) if (last - t <= PICK_WINDOW) recent++;
        return recent >= 3 && now - last < LET_BE && now >= last;
    }
    static long cell(int x, int z) { return ((long) Math.floorDiv(x, CELL) << 32) ^ (Math.floorDiv(z, CELL) & 0xffffffffL); }
    static long now(ClaudeEntity g) { return g.getServer() == null ? g.tickCount : g.getServer().getTickCount(); } // (server ticks: his own restart after a portal)

    /** An enderman seen or fought at {@code p}: that ground scores for the hunt. */
    public static void saw(ClaudeEntity g, ServerLevel level, BlockPos p, double w) {
        Book b = book(g, level); long k = cell(p.getX(), p.getZ()); double[] h = b.hunt.computeIfAbsent(k, kk -> new double[] {0, now(g)});
        h[0] = weight(h, now(g)) + w; h[1] = now(g);
    }
    static double weight(double[] h, long now) { double age = Math.max(0, now - h[1]) / (20.0 * 60 * 10); return h[0] * Math.pow(0.5, age); }
    /** Each call: the ground he's on is walked now. */
    private static Map<UUID, BlockPos> legFrom;
    /** A Nether explore leg starts here: the last leg's start goes on record as walked ground (alongRay passes over it 2 min), so this leg's ground isn't that spot again (live 09:37-09:38 12-11: -6, 79, 90 <-> -17, 79, 101 every 2 s, a dead end whose only ground in sight was the way back; stage 1743). */
    public static void legStart(ClaudeEntity g, ServerLevel level) { if (legFrom == null) legFrom = new HashMap<>(); BlockPos was = legFrom.put(g.getUUID(), g.blockPosition().immutable()); if (was != null && !was.equals(g.blockPosition())) book(g, level).walked.put(cell(was.getX(), was.getZ()), now(g)); }
    public static void walked(ClaudeEntity g, ServerLevel level) { Book b = book(g, level); long t = now(g); b.walked.put(cell(g.getBlockX(), g.getBlockZ()), t);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { double[] h = b.hunt.get(cell(g.getBlockX() + dx * CELL, g.getBlockZ() + dz * CELL)); if (h != null) { h[0] = weight(h, t) * 0.5; h[1] = t; } } } // ponytail: called only with no enderman in sight: ground seen empty pulls less (the user 20:2x "pacing back and forth in the same area": the kills at -49..-75,-880 kept pulling him back, east-west 8 times in 30 s)

    static int biomeScore(ServerLevel level, BlockPos p) {
        String b = level.getBiome(p).unwrapKey().map(k -> k.location().getPath()).orElse("");
        if (level.dimension() == net.minecraft.world.level.Level.NETHER) return b.equals("warped_forest") ? 3 : -5;
        if (b.contains("plains") || b.contains("desert") || b.contains("savanna") || b.contains("badlands") || b.contains("meadow") || b.contains("snowy_slopes")) return 2;
        if (b.contains("forest") || b.contains("jungle") || b.contains("taiga") || b.contains("swamp")) return -2;
        return 0;
    }

    /** Warped forest he has in view round him, in square blocks: standing ground on a 4-block grid within 40: seen, or within 16 (the ground round him he knows, stems or not). */
    static int forestArea(ClaudeEntity g, ServerLevel level) {
        int n = 0;
        for (int x = -40; x <= 40; x += 4) for (int z = -40; z <= 40; z += 4) {
            if (x * x + z * z > 1600) continue;
            BlockPos p = FortressScout.standAt(level, g.getBlockX() + x, g.getBlockZ() + z, g.getBlockY());
            if (p != null && level.getBiome(p).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST) && (x * x + z * z <= 256 || FortressScout.seen(g, level, p))) n++;
        }
        return n * 16;
    }
    /** The next patrol point and why, or null (no seen ground to stand on round him). */
    public static BlockPos next(ClaudeEntity g, ServerLevel level, String[] why) {
        walked(g, level);
        Book b = book(g, level); long now = now(g);
        BlockPos best = null; double bs = -1e9, bestA = 0; String bwhy = "";
        boolean inForest = false; // in a warped forest or by its edge (live 11:01:22: 2 out of it, his feet read the wastes and he left for a leg 26 off)
        if (level.dimension() == net.minecraft.world.level.Level.NETHER) for (int k = 0; k <= 16 && !inForest; k++) { BlockPos q = k == 0 ? g.blockPosition() : g.blockPosition().offset((int) Math.round(Math.cos(k * Math.PI / 4) * (k <= 8 ? 3 : 6)), 0, (int) Math.round(Math.sin(k * Math.PI / 4) * (k <= 8 ? 3 : 6))); inForest = level.getBiome(q).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST); }
        if (inForest && Atlas.quietAt(g, level, g.blockPosition())) inForest = false; // (found quiet: no more patrolling it)
        boolean anyHunt = false; for (double[] h : b.hunt.values()) if (weight(h, now) > 0.05) anyHunt = true;
        if (inForest && !anyHunt) { // the user 11-05: he knows the forest's size and its odds, and goes elsewhere only when that's the better bet
            int area = forestArea(g, level); double here = 60 * 1000 / (RATE * Math.max(16, area));
            BlockPos other = Atlas.findAway(g, level, "warped_forest", 64);
            double there = (other == null ? SEARCH_S : FortressScout.BORE_S * (Math.abs(other.getX() - g.getBlockX()) + Math.abs(other.getZ() - g.getBlockZ()))) + 60 * 1000 / (RATE * TYPICAL);
            String odds = String.format("this warped forest is about %d square blocks (seen), an enderman every ~%.0f s here; %s ~%.0f s", area, here, other == null ? "finding another and one there:" : "the one at " + other.toShortString() + " and one there:", there);
            if (here > there) { Atlas.quiet(g, level, g.blockPosition()); why[0] = odds + ": on to another"; ClaudeMod.LOGGER.info("[Claude skill] ender_pearls patrol: {} (HuntPatrol.next)", why[0]); return null; }
            if (g.tickCount % 200 < 40) ClaudeMod.LOGGER.info("[Claude skill] ender_pearls patrol: {}: staying (HuntPatrol.next)", odds);
        }
        int[] ds = inForest ? new int[] {12, 8, 16, 24} : new int[] {24, 16, 32, 48}; // (in a warped forest, where they spawn: short hops inside it; its stems hide all past 12, and the far legs it saw were the wastes beyond, live 08:14:52, review-111)
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            for (int d : ds) {
                BlockPos p = FortressScout.alongRay(g, level, a, d); if (p == null) continue;
                double score = 0; StringBuilder w = new StringBuilder();
                double hunt = 0; for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { double[] h = b.hunt.get(cell(p.getX() + dx * CELL, p.getZ() + dz * CELL)); if (h != null) hunt += weight(h, now) * (dx == 0 && dz == 0 ? 1.0 : 0.4); }
                Long last = b.walked.get(cell(p.getX(), p.getZ())); boolean fresh = last != null && now - last < 20 * 120 && now >= last;
                if (hunt > 0.05 && !fresh) { score += 4 * hunt; w.append(String.format("endermen there %.1f; ", hunt)); } // ponytail: ground he walked in the last 2 min was seen empty, so old sightings there don't pull him back (the -44/-70 pacing)
                if (fresh) { score -= 4; w.append("walked ").append((now - last) / 20).append(" s ago; "); }
                int foes = hostilesAt(g, p, 12); if (foes > 0) { score -= foes * w("pearls.spot_hostile", 3); w.append(foes).append(" hostile(s) known by it; "); } // (a patrol leg among the mobs he knows of: live 10:32:51 11-09 "heading east to 297, 64, 508" back to where he'd fled 4 of them)
                int lv = lavaNear(level, p); if (lv > 0) { score -= lv * w("pearls.spot_lava", 0.5); w.append(lv).append(" lava by it; "); } // (footing: a spot by lava is a poor place to fight an enderman, D2D 01:0x "right next to the lava")
                int bio = biomeScore(level, p); score += bio; if (bio != 0) w.append(level.getBiome(p).unwrapKey().map(k -> k.location().getPath()).orElse("?")).append(' ').append(bio > 0 ? "+" : "").append(bio).append("; ");
                if (b.heading != null) { double turn = Math.cos(a - b.heading); score += 1.5 * turn; if (turn > 0.7) w.append("on his heading; "); }
                score -= Math.abs(d - ds[0]) * 0.02;
                if (score > bs) { bs = score; best = p; bestA = a; bwhy = w + String.format("score %.1f", score); }
                if (!fresh) break; // (the first standable spot along this way; ponytail: a just-walked one looks further out instead, live 20:5x a N-S corridor, both nearest ends walked, he flipped between them)
            }
        }
        if (inForest && !bwhy.contains("endermen there") && (best == null || !level.getBiome(best).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST))) { // all of the forest walked in the last 2 min: back through it, the oldest ground first; they keep spawning here, the wastes round it have none (live 09:12-09:18, out to the wastes and sent back, round and round)
            BlockPos f = null; double fs = -1e9, fa = 0;
            for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6;
                for (int d : new int[] {8, 12, 16}) {
                    BlockPos p = FortressScout.standAt(level, g.getBlockX() + (int) Math.round(Math.cos(a) * d), g.getBlockZ() + (int) Math.round(Math.sin(a) * d), g.getBlockY());
                    if (p == null || !level.getBiome(p).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST) || !FortressScout.seen(g, level, p)) continue;
                    Long last = b.walked.get(cell(p.getX(), p.getZ())); double sc = (last == null ? 20 * 120 : Math.min(20 * 120, now - last)) / 20.0 + (b.heading == null ? 0 : 10 * Math.cos(a - b.heading));
                    if (sc > fs) { fs = sc; f = p; fa = a; }
                }
            }
            if (f != null) { best = f; bestA = fa; bwhy = "warped_forest, all of it walked in the last 2 min: back through it, its oldest ground first (the wastes round it have no endermen)"; }
        }
        if (best == null) { why[0] = "no ground in sight to walk to"; return null; }
        if (level.dimension() == net.minecraft.world.level.Level.NETHER && bs < 0 && !level.getBiome(best).is(net.minecraft.world.level.biome.Biomes.WARPED_FOREST)) { // (review-185/191: walked to wastes it scored -3.7 and -4.3, found nothing, turned back)
            why[0] = "nothing worth walking to round here (best " + best.toShortString() + ": " + bwhy + ")";
            ClaudeMod.LOGGER.info("[Claude skill] ender_pearls patrol: {} (HuntPatrol.next)", why[0]); return null;
        }
        b.heading = bestA;
        why[0] = "heading " + Perception.compassOf(new net.minecraft.world.phys.Vec3(Math.cos(bestA), 0, Math.sin(bestA))) + " to " + best.toShortString() + ": " + bwhy;
        ClaudeMod.LOGGER.info("[Claude skill] ender_pearls patrol: {} ({} cells walked, {} with endermen on record) (HuntPatrol.next)", why[0], b.walked.size(), b.hunt.size());
        return best;
    }

    // ---- the pearl hunt's next move, one priced choice (the user 01:19 11-06: "the pearl step should have engage enderman weighted higher than explore, and if there are no endermen nearby then patrol known forests and explore for new forests should be next respectively. a good forest should be expansive though") ----
    private static double w(String n, double d) { return Weights.w(n, d); }
    /** What the round does: "engage" (em, its believed spot), "patrol" (the forest he's in), "go" (to another forest he knows), "explore" (find a new one). */
    public record Next(String kind, net.minecraft.world.entity.monster.EnderMan em, BlockPos to, String why) {}
    private static Map<UUID, Object[]> trips; // his last "go": {spot, server tick, start distance}; a go that didn't get him there counts against that forest
    private static Map<UUID, Map<Long, Integer>> tripFails;
    static Map<Long, Integer> fails(ClaudeEntity g) { if (tripFails == null) tripFails = new HashMap<>(); return tripFails.computeIfAbsent(g.getUUID(), k -> new HashMap<>()); }
    /** Seconds till an enderman turns up in a warped forest of that area (square blocks). */
    static double waitS(double area) { return 60 * 1000 / (RATE * Math.max(16, area)); }
    /** A warped forest he knows of, sized by the spots of it on his atlas round it (they're 48 apart: more of them, the bigger it is). */
    static double knownArea(java.util.List<BlockPos> spots, BlockPos at) { int n = 0; for (BlockPos q : spots) if (q.distSqr(at) <= 96 * 96) n++; return Math.max(TYPICAL, n * w("pearls.area_per_spot", 2000)); }
    /** Lava within 2 of a spot (cells): a fight or a stand there risks a knock into it. */
    static int lavaNear(ServerLevel level, BlockPos p) { int n = 0; for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -2, -2), p.offset(2, 1, 2))) if (level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) n++; return n; }

    /** The hostiles he knows of (seen or heard, Perception) within r of a spot: enemies, neutrals only when angry, piglins not with gold on him (Leaps.threats' test, round the spot). */
    static int hostilesAt(ClaudeEntity g, BlockPos at, double r) {
        boolean gold = false; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() && (g.getItemBySlot(sl).is(net.minecraft.world.item.Items.GOLDEN_HELMET) || g.getItemBySlot(sl).is(net.minecraft.world.item.Items.GOLDEN_CHESTPLATE) || g.getItemBySlot(sl).is(net.minecraft.world.item.Items.GOLDEN_LEGGINGS) || g.getItemBySlot(sl).is(net.minecraft.world.item.Items.GOLDEN_BOOTS))) gold = true; final boolean gold0 = gold;
        int n = 0; for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(r + 16), x -> x.isAlive() && com.claudemod.director.MobCard.threat(x, g) && !(gold0 && x instanceof net.minecraft.world.entity.monster.piglin.Piglin))) {
            var b = Perception.believedAt(g, m); if ((b == null ? m.position() : b).distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(at)) <= r * r) n++; }
        return n;
    }
    /** Seconds of his time the hostiles he knows of round a spot cost over a stay of s there (Decide.danger: each one's hits while he's among them, up to pearls.hostile_exposure_s, the time to deal with them or get out; hpS at his health and food), and the words for it. */
    static double hostileS(ClaudeEntity g, ServerLevel level, int n, double s) { if (n <= 0) return 0; double perHit = com.claudemod.entity.life.Decide.throughArmor(g, Decide.hitHp()); return Decide.hpS(g, 0, Decide.danger(g, level, level.getDayTime() % 24000, Math.min(s, w("pearls.hostile_exposure_s", 20)), n), perHit); }

    /** His melee: {damage a swing, seconds a swing} with the best sword on him (a fist: 1 a swing). */
    public static double[] melee(ClaudeEntity g) {
        double dmg = 1; for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var it = g.inventory.items.getItem(i);
            double d = it.is(net.minecraft.world.item.Items.NETHERITE_SWORD) ? 8 : it.is(net.minecraft.world.item.Items.DIAMOND_SWORD) ? 7 : it.is(net.minecraft.world.item.Items.IRON_SWORD) ? 6 : it.is(net.minecraft.world.item.Items.STONE_SWORD) ? 5 : it.is(net.minecraft.world.item.Items.WOODEN_SWORD) || it.is(net.minecraft.world.item.Items.GOLDEN_SWORD) ? 4 : 1; dmg = Math.max(dmg, d); }
        return new double[] {dmg, dmg > 1 ? 0.625 : 0.25};
    }
    /**
     * An enderman fight, in seconds of his time (D2D 01:57 World 17: unarmored, 19 HP, no food, an iron sword: 7 swings, ~4 of its
     * 7-HP hits, 17 -> 9 in 10 s; it was priced as 1.5 HP). Its 40 HP at his swing's damage is the fight's length; it lands about 0.4 hits a
     * second on a swordsman (knockback keeps it off him half the time), 7 a hit (Normal) through his armor; hpS weighs that HP at his health and food.
     * At the given health and armor factor (a "ready" what-if), or his own.
     */
    public static double fightS(ClaudeEntity g, double health, double armor, double tough, boolean fed) {
        double[] m = melee(g); double swings = Math.ceil(w("pearls.enderman_hp", 40) / m[0]), len = swings * m[1];
        double dmg = w("pearls.enderman_hit_hp", 7), perHit = dmg * (1 - Math.min(20, Math.max(armor / 5, armor - dmg / (2 + tough / 4))) / 25); // (vanilla's armor sum: armor 14 takes a 7 to ~4)
        double hits = len * w("pearls.enderman_hits_per_s", 0.4), hp = hits * perHit;
        int was = Food.mealsWhatIf; if (fed) Food.mealsWhatIf = (int) w("pearls.ready_meals", 8); // (fed: meals on him to win the HP back with)
        try { return len + w("pearls.fight_s", 4) + Decide.hpS(g, health, 0, hp, perHit, (int) Math.ceil(len) + 1, fed ? 20 : g.getFoodData().getFoodLevel(), fed ? w("food.fed_saturation", 5) : g.getFoodData().getSaturationLevel()); }
        finally { Food.mealsWhatIf = was; }
    }
    /** At his own health, armor and food. */
    public static double fightS(ClaudeEntity g) { return fightS(g, g.getHealth(), g.getArmorValue(), g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), false); }

    private static Map<UUID, Integer> huntMealsSaid;
    /** On the pearl hunt in the Nether with meals for the way home and one over (a meal per nether.meal_blocks, 320, of the walk to his nearest portal there; never under pearls.min_meals, 3): the trip packing rule's 6-meal line doesn't send him home, pearls.next weighs the hunt against the trip as it already does ("get ready first" there is that trip and the kit). Live 00:39 12-12 World 19: in the warped forest it took him 20 h to find, 6 endermen within 48, 1 pearl, health and hunger full, 5 meals: "home through his portal for food", 502 blocks; the hunt had just priced the enderman 33 off at ~86 s against ~980 s for home. Stage 2106. */
    public static boolean huntOnMeals(ClaudeEntity g, ServerLevel level, int meals) {
        if (level.dimension() != net.minecraft.world.level.Level.NETHER || g.lastStep == null || !g.lastStep.skill().equals("ender_pearls")) return false;
        var portal = PortalMap.net(g).portals.stream().filter(p0 -> PortalMap.NETHER.equals(p0.dim)).min(java.util.Comparator.comparingDouble(p0 -> p0.at.distSqr(g.blockPosition()))).orElse(null);
        double home = portal == null ? 0 : Math.sqrt(portal.at.distSqr(g.blockPosition()));
        int keep = Math.max((int) w("pearls.min_meals", 3), (int) Math.ceil(home / w("nether.meal_blocks", 320)) + (int) w("nether.home_margin_meals", 1));
        if (meals < keep) return false;
        if (huntMealsSaid == null) huntMealsSaid = new HashMap<>();
        Integer said = huntMealsSaid.get(g.getUUID()); if (said == null || g.tickCount - said > 20 * 60 || g.tickCount < said) { huntMealsSaid.put(g.getUUID(), g.tickCount);
            ClaudeMod.LOGGER.info("[Claude life] {} meal(s) left in the_nether on the pearl hunt: on with it, home at under {} (the way to his portal {} blocks is ~{} meal(s), one over; the hunt's own pricing weighs the trip) (HuntPatrol.huntOnMeals)", meals, keep, (int) home, (int) Math.ceil(home / w("nether.meal_blocks", 320))); }
        return true;
    }
    public static Next decide(ClaudeEntity g, ServerLevel level, boolean nether) {
        java.util.List<Decide.Option> opts = new ArrayList<>(); Map<String, Next> acts = new HashMap<>();
        double sprint = Decide.sprint(), road = nether ? com.claudemod.entity.nav.NetherRoute.offRoad(g) : 1.2;
        // a go last round that didn't get him there: against that forest from now on (D2D: the 'there' leg priced ~50 s failed across a lava lake again and again)
        if (trips != null && trips.get(g.getUUID()) instanceof Object[] tr) { BlockPos to = (BlockPos) tr[0]; double d0 = (double) tr[2];
            if (g.blockPosition().distSqr(to) > 24 * 24 && Math.sqrt(g.blockPosition().distSqr(to)) > d0 - 16) { int f = fails(g).merge(to.asLong(), 1, Integer::sum); ClaudeMod.LOGGER.info("[Claude skill] ender_pearls: the trip to the forest at {} got nowhere ({} off, was {}): {} failed trip(s) there on record (HuntPatrol.decide)", to.toShortString(), (int) Math.sqrt(g.blockPosition().distSqr(to)), (int) d0, f); }
            trips.remove(g.getUUID()); }
        double fight = fightS(g); // (every way to a pearl ends in this fight: priced on each option, the same at his gear)
        boolean sword = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.IRON_SWORD) || x.is(net.minecraft.world.item.Items.DIAMOND_SWORD) || x.is(net.minecraft.world.item.Items.NETHERITE_SWORD)) > 0;
        // 1. engage: each enderman he sees or heard within 48, not one he's let be (his armor and health in hpS, his sword in the fight's length)
        for (var m : Perception.known(g, net.minecraft.world.entity.monster.EnderMan.class, g.getBoundingBox().inflate(48, 16, 48), x -> x.isAlive())) {
            if (letBe(g, m.getUUID())) continue;
            var at = Perception.believedAt(g, m); if (at == null) continue;
            boolean sees = Perception.seesNow(g, m); BlockPos ap = BlockPos.containing(at); double d = at.distanceTo(g.position());
            int lava = lavaNear(level, ap); double dy = Math.abs(ap.getY() - g.getBlockY());
            int foes = hostilesAt(g, ap, 16); double walk = d * road / sprint, foeS = hostileS(g, level, foes, walk + fight); // (hostiles he knows of by it: the fight is among them; live 10:32 11-09 none of this was priced)
            double s = walk + fight + lava * w("pearls.lava_near_s", 8) + dy * w("pearls.climb_s", 3) + (sees ? 0 : w("pearls.heard_s", 15)) + foeS;
            String n = "enderman " + (int) d + " off" + (sees ? "" : " (heard)") + " #" + acts.size();
            opts.add(Decide.Option.of(n, s, (sees ? "in sight" : "heard about " + ap.toShortString()) + (lava > 0 ? ", " + lava + " lava by it" : "") + (dy > 2 ? ", " + (int) dy + " up/down" : "") + (sword ? "" : ", no iron+ sword") + (foes > 0 ? ", " + foes + " hostile(s) known by it ~" + Math.round(foeS) + " s" : "") + ", fight ~" + Math.round(fight) + " s at " + (int) g.getHealth() + " HP, armor " + g.getArmorValue() + ", food " + g.getFoodData().getFoodLevel()));
            acts.put(n, new Next("engage", m, ap, n));
        }
        // 2. patrol: the forest he's in, then each one on his atlas, by size (bigger: an enderman sooner), the trip, its failed trips
        String here = level.getBiome(g.blockPosition()).unwrapKey().map(k -> k.location().getPath()).orElse("");
        if (here.equals("warped_forest")) { boolean quiet = Atlas.quietAt(g, level, g.blockPosition()); double area = forestArea(g, level), s = waitS(area) * (quiet ? w("pearls.quiet_factor", 3) : 1) + fight;
            int foes = hostilesAt(g, g.blockPosition(), 24); double foeS = hostileS(g, level, foes, s); s += foeS; // (the hostiles he knows of round him are in the forest he'd walk: live 10:32:51 11-09 "patrol this forest ~136 s" with 6 within 24, back into the wither skeletons he'd fled at 6 HP)
            opts.add(Decide.Option.of("patrol this forest", s, "about " + (int) area + " square blocks seen" + (quiet ? ", judged quiet" : "") + (foes > 0 ? ", " + foes + " hostile(s) known within 24 ~" + Math.round(foeS) + " s" : "")));
            acts.put("patrol this forest", new Next("patrol", null, null, "this forest, ~" + (int) area + " square blocks")); }
        var spots = Atlas.spots(g, level, "warped_forest");
        java.util.List<BlockPos> far = new ArrayList<>(); for (BlockPos q : spots) if (q.distSqr(g.blockPosition()) > 48 * 48) { boolean dup = false; for (BlockPos f0 : far) if (f0.distSqr(q) <= 96 * 96) dup = true; if (!dup) far.add(q); }
        for (BlockPos q : far) { double d = Math.sqrt(q.distSqr(g.blockPosition())), area = knownArea(spots, q); int f = fails(g).getOrDefault(q.asLong(), 0); boolean quiet = Atlas.quietAt(g, level, q);
            double s = d * road / sprint + f * w("pearls.trip_fail_s", 120) + waitS(area) * (quiet ? w("pearls.quiet_factor", 3) : 1) + fight;
            String n = "the forest at " + q.toShortString();
            opts.add(Decide.Option.of(n, s, (int) d + " off, ~" + (int) area + " square blocks" + (f > 0 ? ", " + f + " failed trip(s)" : "") + (quiet ? ", judged quiet" : "")));
            acts.put(n, new Next("go", null, q, n)); }
        // 3. explore for a new one, last
        opts.add(Decide.Option.of("explore for a new forest", w("pearls.search_s", SEARCH_S) + waitS(TYPICAL) + fight, "a search, then a typical forest"));
        // 4. get ready first: full health, fed, a chestplate's worth of armor (gear_up's kit), then the same fight at that (the user's rule: priced, never a gate)
        { boolean noArmorToHave = readiedInVain(g);
          double readyArmor = noArmorToHave ? g.getArmorValue() : com.claudemod.director.Kit.ready(g).armor(), /* (gear_up's own kit, not an assumed 14: Kit.ready, stage 1461) */ readyFight = fightS(g, 20, readyArmor, g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), true);
          var portal = nether ? PortalMap.net(g).portals.stream().filter(p0 -> PortalMap.NETHER.equals(p0.dim)).min(java.util.Comparator.comparingDouble(p0 -> p0.at.distSqr(g.blockPosition()))).orElse(null) : null;
          double trip = nether ? (portal == null ? w("pearls.no_portal_s", 1800) : 2 * (Math.sqrt(portal.at.distSqr(g.blockPosition())) * road / sprint + w("highway.portal_s", 8))) : 0, cost = w("pearls.ready_s", 240) + trip;
          opts.add(Decide.Option.of("get ready first", cost + readyFight, (nether ? "through the portal and back (~" + Math.round(trip) + " s), " : "") + "gear_up's kit (~" + Math.round(w("pearls.ready_s", 240)) + " s: food, armor), then the fight ~" + Math.round(readyFight) + " s at 20 HP, armor " + (int) readyArmor + (noArmorToHave ? " (no armor came of the last go)" : "")));
          acts.put("get ready first", new Next("ready", null, null, "the kit first")); }
        // 5. food first, here (its own time isn't counted: the kit is short of it either way, before the fight or after; the difference is the fight fed, and finding them again): the kit's own pick for it (hoglins, fish, his furnace's raw), then the fight fed; "get ready" above goes home for armor too (D2D review 87, 23:31 11-09: 0 meals, the fight in the open at 19 HP, 20 -> 10 with nothing to win it back; "get ready" priced a portal trip he didn't need, armor 14 already)
        final double[] foodHere = {0}; // (the kit's food where he is, in seconds: counted on every way that stays out, once he's too short of meals to search)
        { var fa = com.claudemod.director.Kit.foodAsk(g); Double fs = fa == null ? null : com.claudemod.director.Kit.foodPickS.get(g.getUUID());
          if (fa != null && fs != null && !fs.isNaN()) { int was = Food.mealsWhatIf; double heal; Food.mealsWhatIf = (int) w("pearls.ready_meals", 8); try { heal = Food.regenS(g, Math.max(0, g.getMaxHealth() - g.getHealth()), 20, w("food.fed_saturation", 5)); } finally { Food.mealsWhatIf = was; }
            double fedFight = fightS(g, g.getMaxHealth(), g.getArmorValue(), g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS), true);
            double round = Double.MAX_VALUE; String after = ""; for (var o0 : opts) if (!"get ready first".equals(o0.name()) && o0.s() - fight < round) { round = o0.s() - fight; after = o0.name(); } // (the round after the food: the same search or walk to an enderman, fed; live 08:46 12-11 "food first ~39 s" had none, over "explore ~149 s" at 20 HP and 11 meals, three nights spent on food, stage 1741)
            boolean unfed = com.claudemod.director.Kit.food(g) < w("pearls.min_meals", 3); foodHere[0] = fs; // under that no search goes on (below): the food here is then a cost of its own, against the trip home
            opts.add(Decide.Option.of("food first", heal + round + fedFight + w("pearls.food_first_s", 30) + (unfed ? fs : 0), "the kit's food here ~" + Math.round(fs) + " s, " + (unfed ? "counted (nothing on him to search on)" : "wanted either way, so not counted") + " (" + fa.count() + " " + Crafting.name(fa.item()) + "), then " + after + " ~" + Math.round(round) + " s and the fight ~" + Math.round(fedFight) + " s fed"));
            acts.put("food first", new Next("food", null, null, fa.count() + " " + Crafting.name(fa.item()))); } }
        acts.put("explore for a new forest", new Next("explore", null, null, "a new forest"));
        { int need = Math.max(1, com.claudemod.director.ClaudeLife.pearlsWanted(g) - g.inventory.count(x -> x.is(net.minecraft.world.item.Items.ENDER_PEARL) || x.is(net.minecraft.world.item.Items.ENDER_EYE))); // (the speedrunner's pearls: gold to piglins; a cleric's trade where one is known: each priced for the same enderman's worth as the fights above)
          var bo = Barter.pearlOption(g, level, need); opts.add(bo); acts.put(bo.name(), new Next("barter", null, null, bo.name()));
          var co = Barter.clericOption(g, level, need); opts.add(co); acts.put(co.name(), new Next("cleric", null, null, co.name())); }
        java.util.List<Decide.Option> hunt = new ArrayList<>(opts); // (the ways of the hunt itself, for a hunt his mind called for)
        { int meals = com.claudemod.director.Kit.food(g), min = (int) w("pearls.min_meals", 3); // a search, a patrol or a walk to a forest doesn't start on under 3 meals (the user: "the kit never waives food"): food here or home first. Live 21:13 12-11 World 19: 0 meals, no pick, 35 off his portal, "explore for a new forest ~156 s" beat "get ready first ~604 s"; back out, health 4 and hunger 3 half an hour on (stage 2100)
          if (meals < min) for (int i = 0; i < opts.size(); i++) { var o0 = opts.get(i); var n0 = acts.get(o0.name()); if (n0 != null && ("go".equals(n0.kind()) || "patrol".equals(n0.kind()) || "explore".equals(n0.kind()))) opts.set(i, Decide.Option.out(o0.name(), meals + " meal(s) on him, under the " + min + " a search goes on: food or home first"));
              else if (n0 != null && "engage".equals(n0.kind()) && foodHere[0] > 0) opts.set(i, Decide.Option.of(o0.name(), o0.s() + foodHere[0], o0.detail() + ", unfed: the food here ~" + Math.round(foodHere[0]) + " s counted")); } } // (the fight unfed needs that food too, after it: only the trip home brings its own; stage 1328's food before the fight at 0 meals holds)
        var pick = Decide.choose(g, "pearls.next", (here.isEmpty() ? "" : here + ", ") + g.blockPosition().toShortString(), true, opts);
        if (com.claudemod.mind.Mind.on(g) && (pick.name().equals("get ready first") || pick.name().equals("food first"))) { // his mind called for the hunt: what would come first by these prices is told, and the hunt goes on with what's on him
            com.claudemod.mind.Question.asIs(g, "ender_pearls", pick.name(), "By your body's sums, " + (int) g.getHealth() + " health, armor " + g.getArmorValue() + " and " + com.claudemod.director.Kit.food(g) + " meals make an enderman dear, and this would come first: " + pick.name() + ", " + pick.detail() + ".");
            hunt.removeIf(o0 -> o0.name().equals("get ready first") || o0.name().equals("food first")); pick = Decide.choose(g, "pearls.next", "as his mind called for it", true, hunt); }
        Next nx = acts.get(pick.name());
        if ("go".equals(nx.kind()) && acts.containsKey("patrol this forest")) Atlas.quiet(g, level, g.blockPosition()); // (the one he's in judged the poorer bet: priced as such from now on)
        return nx;
    }

    private static Map<UUID, Object[]> readied; // his last "get ready first": {server tick, armor then}
    /** (tests: a stage's own readying read as the next stage's "no armor came of the last go", 1458 -> 844) */
    public static void forgetReadied(ClaudeEntity g) { if (readied != null) readied.remove(g.getUUID()); }
    /** He got ready a while ago (pearls or blazes) and his armor's no better: the kit can't give armor now, only health and food. */
    public static boolean readiedInVain(ClaudeEntity g) { Object[] lr = readied == null ? null : readied.get(g.getUUID()); return lr != null && now(g) - (long) lr[0] < 20 * w("pearls.ready_again_s", 1200) && g.getArmorValue() <= (int) lr[1]; }
    /** He goes to get ready: noted, so a kit that gave no armor isn't promised again. */
    public static void readying(ClaudeEntity g) { if (readied == null) readied = new HashMap<>(); readied.put(g.getUUID(), new Object[] {now(g), g.getArmorValue()}); }
    /** He sets off for that forest: next round, not there and no nearer is a failed trip against it. */
    public static void going(ClaudeEntity g, BlockPos to) { if (trips == null) trips = new HashMap<>(); trips.put(g.getUUID(), new Object[] {to.immutable(), now(g), Math.sqrt(to.distSqr(g.blockPosition()))}); }
    /** Each tick: on a hunt (ender_pearls in his plan), a walk with an enderman coming into view stops, so the hunt weighs it (the user: "engage enderman weighted higher than explore"; live 00:57-01:18 explore walked him off with 5 within 48). */
    public static void tick(ClaudeEntity g) {
        if (g.tickCount % 10 != 0 || g.tasks.isEmpty() && g.currentTask == null || !(g.level() instanceof ServerLevel level)) return; // (the walk running is current, off the list)
        boolean hunting = false; for (var s0 : g.skillQueue) { if ("ender_pearls".equals(s0.skill())) { hunting = true; break; } if (!"explore".equals(s0.skill())) return; } if (!hunting) return; // (a plan step before the hunt: its walk isn't the hunt's to stop, nor its steps to drop; one in sight on the way is the life tick's (ClaudeLife "on the way"). Live 10:32:47 11-09: the walk out for food stopped, the food and blaze steps dropped, the hunt patrolled him back to the wither skeletons he'd fled; dead 10:33:18)
        for (var t : g.tasks) if (!(t instanceof Task.GoTo) && !(t instanceof Task.Bore)) return; // (only walks: a fight, a pickup or a dig runs on)
        if (g.currentTask != null && !(g.currentTask instanceof Task.GoTo) && !(g.currentTask instanceof Task.Bore)) return;
        for (var m : Perception.known(g, net.minecraft.world.entity.monster.EnderMan.class, g.getBoundingBox().inflate(32, 12, 32), x -> x.isAlive()))
            if (Perception.seesNow(g, m) && !letBe(g, m.getUUID())) {
                ClaudeMod.LOGGER.info("[Claude skill] ender_pearls: an enderman {} off came into view on the walk: the walk stops, the hunt weighs it (HuntPatrol.tick)", (int) m.distanceTo(g));
                com.claudemod.mind.Job.cut(g, "an enderman came into view " + (int) m.distanceTo(g) + " off: the walk stopped there"); g.tasks.clear(); g.dropCurrent = true;
                while (!g.skillQueue.isEmpty() && !"ender_pearls".equals(g.skillQueue.peekFirst().skill())) ClaudeMod.LOGGER.info("[Claude skill] ender_pearls: {} dropped for the enderman in view (HuntPatrol.tick)", g.skillQueue.pollFirst()); // (explore re-queues its next leg ahead of the hunt: it would walk him off again)
                return; }
    }
}
