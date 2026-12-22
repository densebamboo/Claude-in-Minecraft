package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * On a conflict he decides (the user 11-05: a conflict between his systems is resolved by his own decision-making, not just
 * detected). His options right then, each priced in seconds by the system that would carry it out; the cheapest feasible one is
 * taken and every price is said. An option he took for this goal stays open while it gains him ground, and is out once it didn't
 * (no counters: the measure is headway). When nothing of his own fits, the old skip stands (the planner gets a true conflict, the 3rd refusal, named).
 */
public final class Decide {
    private record Took(String option, double fromDist) {}
    private static final java.util.Map<java.util.UUID, java.util.Map<BlockPos, Took>> took = new java.util.HashMap<>();

    /**
     * Dusk out in the open (the user 11-05: "in most cases you can just flee to a safe area like his mine or a bed ... you don't need
     * to dig into a hole for 10 minutes just because the sun is going down"): where the night goes, priced in seconds. A bed or his
     * lit mine: the walk on his route, and the seconds he'd still be out once the game's first spawns can come (light 0 in the open:
     * tick 13188, 12969 in rain, now in thunder) weighted by what can hurt him (his armor, the hostiles he knows of, low HP). The hole:
     * its dig and the rest of the night lost in it. The cheapest is taken; every price is said. A free village bed at bed time is the
     * sleep rule's, before this. shortcut: walk time is the route's length at a sprint, not a mob-aware route; take Big Picture's
     * mob-aware ActionPath price once it lands.
     */
    /** The night in a hole dug here, in seconds of his time: its dig and the rest of the night lost in it. */
    private static double w(String name, double def) { return Weights.w(name, def); } // (every number in a weighing is tunable: config/claude/weights.json)
    // ---- the common piece: every weighed choice is options priced in seconds of his time, fed to choose() ----
    /** One option: its name, its price in seconds, null or why it can't be taken (out), and what the price is made of. */
    public record Option(String name, double s, String no, String detail) {
        public static Option of(String name, double s, String detail) { return new Option(name, s, null, detail == null ? "" : detail); }
        public static Option out(String name, String no) { return new Option(name, Double.MAX_VALUE, no, ""); }
    }
    /** The cheapest option he can take (null: none), and, when say, one [Claude decide] line with every price: "area (context): a ~N s (..); b out (..): a". */
    public static Option choose(ClaudeEntity g, String area, String context, boolean say, java.util.List<Option> options) {
        Option best = null; for (Option o : options) if (o.no() == null && (best == null || o.s() < best.s())) best = o;
        if (say) { java.util.List<String> said = new java.util.ArrayList<>(); for (Option o : options) said.add(o.no() != null ? o.name() + " out (" + o.no() + ")" : o.name() + " ~" + Math.round(o.s()) + " s" + (o.detail().isEmpty() ? "" : " (" + o.detail() + ")"));
            ClaudeMod.LOGGER.info("[Claude decide] {}{}: {}: {} (Decide.choose)", area, context == null || context.isEmpty() ? "" : " (" + context + ")", String.join("; ", said), best == null ? "none he can take" : best.name()); }
        CombatLog.decision(g, area, best == null ? "none" : best.name(), best == null ? 0 : best.s());
        return best;
    }
    /** The tick the game's first spawns can come in the open (light 0): 13188, 12969 in rain, now in thunder. */
    public static long darkAt(ServerLevel level, long tod) { return level.isThundering() ? tod : level.isRaining() ? 12969 : 13188; }
    /**
     * The HP he can expect to lose over the next s seconds out in the open from tick tod: each hostile he knows of ~a hit every
     * 1/danger.hits_per_s_per_hostile s while he passes; the night's spawns (from darkAt to dawn, 23460) at danger.hits_per_s_open_night;
     * the Nether's own at danger.hits_per_s_nether; his armor takes its share. The one danger estimate every price calls.
     * shortcut: a player's rough odds, not a mob-aware route; take a route's own exposure once ActionPath/NetherRoute price it.
     */
    public static double danger(ClaudeEntity g, ServerLevel level, long tod, double s, int hostiles) {
        double rate = w("danger.hits_per_s_per_hostile", 0.15) * hostiles * s;
        if (level.dimension() == net.minecraft.world.level.Level.NETHER) rate += w("danger.hits_per_s_nether", 0.02) * s;
        double night = 0; // (the open night from his night-sky record: encounters over his time out, each a burst of an encounter's HP, NightSky.rate; was a steady danger.hits_per_s_open_night of 0.05 whatever he had met, D2D 12-17)
        if (level.dimension() != net.minecraft.world.level.Level.NETHER && !level.dimensionType().hasFixedTime()) { double toDark = Math.max(0, darkAt(level, tod) - tod) / 20.0, toDawn = tod > 23460 ? 0 : (23460 - tod) / 20.0; double[] k = NightSky.rate(g); night = Math.max(0, Math.min(s, toDawn) - toDark) * k[0] * throughArmor(g, NightSky.rawNow(g)); }
        return throughArmor(g, hitHp()) * rate + night;
    }
    /** One encounter of the open night through his armor now (NightSky.rate): the size of a night's hit in a risk, a skeleton's arrows or a zombie's bites together. */
    public static double nightBurst(ClaudeEntity g) { return Math.max(throughArmor(g, hitHp()), throughArmor(g, NightSky.rawNow(g))); }
    /**
     * HP lost, as seconds of his time. Sure damage (fire left, a fall) comes off his health first; the hits are a chance, each
     * perHit HP (through his armor), expected hits/perHit of them. Every HP costs what Food.sPerHp says it takes to win back
     * (vanilla's regen at his food and saturation, eating what he carries; food.no_food_hp_s an HP with nothing to eat); on top, the chance enough hits land to put him under
     * danger.min_hp_left costs danger.under_floor_s, and the chance they kill him danger.death_s. A steep price, never a refusal:
     * at 2 HP one zombie hit is death, so even a short walk in the dark prices high; at full health the same walk is cheap.
     */
    public static double hpS(ClaudeEntity g, double sure, double hits, double perHit) { return hpS(g, g.getHealth(), sure, hits, perHit, Integer.MAX_VALUE); }
    /** The same at the given health, with at most `most` hits able to land (a mob's swing has its cooldown: a 2 s fight with one zombie is 2-3 hits, never 6). */
    public static double hpS(ClaudeEntity g, double health, double sure, double hits, double perHit, int most) { var fd = g.getFoodData(); return hpS(g, health, sure, hits, perHit, most, fd.getFoodLevel(), fd.getSaturationLevel()); }
    /** The same at the given food and saturation (a what-if: "ready" after gear_up, fed). */
    public static double hpS(ClaudeEntity g, double health, double sure, double hits, double perHit, int most, double food, double sat) {
        double per = Food.sPerHp(g, Math.max(0, sure) + Math.max(0, hits), food, sat), h0 = health - Math.max(0, sure); // (vanilla regen at his food and saturation, eating what he carries: Big Picture's Food)
        double s = (Math.max(0, sure) + Math.max(0, hits)) * per;
        if (h0 <= 0) return s + deathS(g);
        return s + riskS(g, h0, hits, perHit, most);
    }
    /** The same, the hits' count spread as a gamma-Poisson of shape k (his record of the fight's kinds: CombatLog.spreadK; infinite is the steady rate's Poisson): the bad case priced as wide as his fights have gone. */
    public static double hpS(ClaudeEntity g, double health, double sure, double hits, double perHit, int most, double k) { if (!Double.isFinite(k)) return hpS(g, health, sure, hits, perHit, most); var fd = g.getFoodData();
        double per = Food.sPerHp(g, Math.max(0, sure) + Math.max(0, hits), fd.getFoodLevel(), fd.getSaturationLevel()), h0 = health - Math.max(0, sure), s = (Math.max(0, sure) + Math.max(0, hits)) * per;
        if (h0 <= 0) return s + deathS(g);
        double floor = w("danger.min_hp_left", 4), ph = Math.max(0.5, perHit), m = Math.max(0, hits) / ph; int kDie = (int) Math.ceil(h0 / ph), kFloor = (int) Math.ceil((h0 - floor) / ph);
        return s + (kDie > most ? 0 : atLeastNb(m, k, kDie)) * deathS(g) + (kFloor > most ? 0 : atLeastNb(m, k, kFloor)) * w("danger.under_floor_s", 300); }
    /** hpS's chance part alone: hits HP of perHit each landing from health, the chance they put him under danger.min_hp_left or kill him, priced (the HP's regen is the caller's). */
    public static double riskS(ClaudeEntity g, double health, double hits, double perHit, int most) {
        if (health <= 0) return deathS(g);
        double floor = w("danger.min_hp_left", 4), ph = Math.max(0.5, perHit), lam = Math.max(0, hits) / ph;
        int kDie = (int) Math.ceil(health / ph), kFloor = (int) Math.ceil((health - floor) / ph);
        return dieP(health, hits, perHit, most) * deathS(g) + (kFloor > most ? 0 : atLeast(lam, kFloor)) * w("danger.under_floor_s", 300);
    }
    /**
     * riskS for the open night: its hits come as encounters (perHit each, NightSky.rate's burst) at a rate that differs night to night
     * and is known from a thin record, so their count is a gamma-Poisson (negative binomial) of NightSky.spread's shape, not a Poisson:
     * the chance of a bad night (s1-362d met 3x the record's rate, 43 HP in 644 s) in the death and floor tails.
     */
    public static double nightRiskS(ClaudeEntity g, double health, double hits, double perHit) {
        if (health <= 0) return deathS(g);
        double floor = w("danger.min_hp_left", 4), ph = Math.max(0.5, perHit), m = Math.max(0, hits) / ph, k = NightSky.spread(g);
        int kDie = (int) Math.ceil(health / ph), kFloor = (int) Math.ceil((health - floor) / ph);
        return atLeastNb(m, k, kDie) * deathS(g) + atLeastNb(m, k, kFloor) * w("danger.under_floor_s", 300);
    }
    /** P(N >= n), N negative binomial of mean m and shape k (a Poisson whose rate is gamma of that shape). */
    public static double atLeastNb(double m, double k, int n) {
        if (n <= 0) return 1; if (m <= 0) return 0;
        double q = m / (k + m), p = Math.pow(k / (k + m), k), below = 0; // (p: P(N = 0); each next: p * (k + i) / (i + 1) * q)
        for (int i = 0; i < n; i++) { below += p; p *= (k + i) / (i + 1) * q; }
        return Math.max(0, 1 - below);
    }
    /** riskS's chance of dying: hits HP expected at perHit each, at most `most` of them. */
    public static double dieP(double health, double hits, double perHit, int most) { double ph = Math.max(0.5, perHit); int kDie = (int) Math.ceil(health / ph); return kDie > most ? 0 : atLeast(Math.max(0, hits) / ph, kDie); }
    /**
     * What a death costs him: danger.death_s, plus the dragon-path items on him he'd lose (they drop where he dies, into lava or
     * fire as often as not in the Nether): each blaze rod danger.rod_s, pearl danger.pearl_s, eye both. He held rods three times
     * 11-07..09 (1, 2, 4) and lost them on death each time, none ever banked: the price never knew they were on him.
     * carriedWhatIf: a what-if with nothing carried (the bank-them-first option), null otherwise.
     */
    public static Double carriedWhatIf;
    public static double deathS(ClaudeEntity g) { return w("danger.death_s", 1800) + (carriedWhatIf != null ? carriedWhatIf : carriedS(g)) + pileLossS(g); }
    /** A death with lava by him loses the pile, not just the walk back: his gear's worth (DeathLog.worthS's points) times death.pile_lava_loss. Live 01:57:12 11-12: dead 3 off flowing lava at the fortress, the pile in it in 15-21 ticks, diamond tools and an iron set gone (D2D review 015814; stage 1591). */
    public static double pileLossS(ClaudeEntity g) {
        if (g == null || g.inventory == null || !(g.level() instanceof net.minecraft.server.level.ServerLevel l)) return 0;
        if (pileG == g && pileT == g.tickCount) return pileS;
        int r = (int) w("death.pile_lava_blocks", 4); net.minecraft.core.BlockPos f = g.blockPosition(); boolean lava = false;
        for (var q : net.minecraft.core.BlockPos.betweenClosed(f.offset(-r, -3, -r), f.offset(r, 1, r))) if (l.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA)) { lava = true; break; }
        double pts = lava ? gearPts(g) : 0;
        pileG = g; pileT = g.tickCount; pileS = pts * w("recovery.trip_s_per_point", 3) * w("death.pile_lava_loss", 0.8);
        return pileS;
    }
    /** What he has on him and wears, in DeathLog's worth points. */
    static double gearPts(ClaudeEntity g) { double pts = 0;
        for (int i = 0; i < g.inventory.items.getContainerSize(); i++) { var s = g.inventory.items.getItem(i); if (!s.isEmpty()) pts += com.claudemod.director.ClaudeLife.worthEach(s) * s.getCount(); }
        for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (sl.isArmor() || sl == net.minecraft.world.entity.EquipmentSlot.OFFHAND) { var s = g.getItemBySlot(sl); if (!s.isEmpty()) pts += com.claudemod.director.ClaudeLife.worthEach(s) * s.getCount(); }
        return pts; }
    /** A death in lava: the death, and all he carries and wears gone with it (death.pile_lava_loss of its worth), wherever he stands now. */
    public static double lavaDeathS(ClaudeEntity g) { return w("danger.death_s", 1800) + carriedS(g) + gearPts(g) * w("recovery.trip_s_per_point", 3) * w("death.pile_lava_loss", 0.8); }
    private static ClaudeEntity pileG; private static int pileT; private static double pileS; // (one look a tick: riskS asks it many times)
    public static double carriedS(ClaudeEntity g) {
        if (g == null || g.inventory == null) return 0;
        int rods = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.BLAZE_ROD)), powder = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.BLAZE_POWDER)), pearls = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.ENDER_PEARL)), eyes = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.ENDER_EYE));
        return (rods + powder / 2.0 + eyes / 2.0) * w("danger.rod_s", 300) + (pearls + eyes) * w("danger.pearl_s", 200);
    }
    /** Hits at hitHp() each (a zombie's, Normal) through his armor. */
    public static double hpS(ClaudeEntity g, double hits) { return hpS(g, 0, hits, throughArmor(g, hitHp())); }
    /**
     * The creeper in a night out's hits: hpS prices every hit as a zombie's (hitHp), but a share of them (night.creeper_share: 69 of
     * 1107 overworld night-mob hits on him at y 55+ since 11-05) is a blast of creeper.blast_hp through his armor, death at armor 0
     * from 17-20 HP (14 creeper deaths since 11-05). Priced as the chance of one such blast times what it does: death, or under his floor.
     */
    public static double creeperTailS(ClaudeEntity g, double hp) {
        double per = throughArmor(g, hitHp()); if (hp <= 0 || per <= 0) return 0;
        return blastS(g, hp / per * w("night.creeper_share", 0.07));
    }
    /** lamC creeper blasts expected (creeper.blast_hp through his armor), as his time: the chance of one, times death or a fall under his floor. */
    /**
     * A dark cave's price for walkS seconds in it, wayOutS of them the way back out: the chance something finds him there (danger.hits_per_s_dark_cave
     * a second) times what that meeting costs him. Armed (fight.armed_hit) or with blocks to wall himself in (cover.wall_blocks): a fight he can end,
     * danger.cave_fight_hits hits. Neither: it stays on him the whole way out, danger.hits_per_s_on_him a second, nothing he can do to end it; priced by
     * hpS (the death odds at his health). Live 22:48-22:50 11-12 (D2D 2250death): unarmed, armor 0, 0 blocks, a skeleton in the cave, 20 HP to dead in 100 s.
     */
    /**
     * Landed hits on a dark way of his a priced trail-second (WaysOut.wayS: 0.25 s a cell, 3 a long drop): the cave's attacks a priced second
     * (danger.cave_attacks_per_trail_s) and the share of them that lands, danger.cave_shield_landed with a shield on him, all without. The 25 rehearsal
     * portal walks with ways.out's price inside them (12-19, dark-cave-calibration-2026-12-19.md): 29 priced cave seconds each against 313 underground,
     * 14.5 attacks, 4.3 landed (0.30 with his shield), 10.8 HP; priced at 0.05 a second they read 1.43 hits. The rate is right a real second; the priced
     * seconds are a tenth of the real ones, the fights and the flights and the bores all inside them.
     */
    public static double caveHitRate(ClaudeEntity g) { return w("danger.cave_hits_per_trail_s", 0.15); } // shortcut: the landed rate as measured, on walks with his shield nearly every time; split by the shield (0.50 attacks a priced second, 0.30 of them landing with one) once walks without one are on record
    public static double caveS(ClaudeEntity g, net.minecraft.core.BlockPos at, double walkS, double wayOutS) { return caveS(g, at, walkS, wayOutS, canEndFight(g)); }
    /** caveS with the kit he'll have there (canEnd: armed, or blocks or a pick to wall himself in), not as he stands now. */
    public static double caveS(ClaudeEntity g, net.minecraft.core.BlockPos at, double walkS, double wayOutS, boolean canEnd) {
        double meet = 1 - Math.exp(-w("danger.cave_meet_per_s", 0.05) * Math.max(0, walkS)), /* (a meeting's chance a second of its walk: its callers not yet paired with what came of them, 12-19; a way's hits are caveHitRate) */ raw = DeathLog.hitAt(g, at, false), perHit = throughArmor(g, raw > 0 ? raw : hitHp()); // (the mobs he knows round the spot, their own hit: a skeleton's arrow, a zombie's swing; none known, a zombie's)
        double hits = canEnd ? w("danger.cave_fight_hits", 2) : Math.max(1, wayOutS * w("danger.hits_per_s_on_him", 0.5));
        return meet * hpS(g, 0, hits * perHit, perHit);
    }
    /**
     * What coming down at that spot `lost` HP lower costs him, in seconds, past the healing itself: the chance something finds him there before it's healed back
     * (the mobs he knows of by it: they have him; none known, a dark cave's danger.cave_meet_per_s or the open night's own rate; lit or by day nothing), times what that
     * meeting costs at the health he has then over what it costs at the health he has now (riskS: his armor, a fight he can end or not). Dragon run 04:40:53 12-22: 13 HP down a hole for three iron, 7 health with a spider 9 off, priced as the
     * healing alone; stage 2011.
     */
    public static double lowS(ClaudeEntity g, ServerLevel level, net.minecraft.core.BlockPos at, double health, double lost) {
        if (lost <= 0) return 0; var them = DeathLog.knownAt(g, at, false).stream().filter(m -> m.getY() - at.getY() <= 4).toList(); /* (not what stands well above it, at the lip he comes off) */ double raw = DeathLog.hitAt(g, at, false), perHit = throughArmor(g, raw > 0 ? raw : hitHp()), heal = Food.regenS(g, lost);
        double rate = DeathLog.darkCave(level, at) ? w("danger.cave_meet_per_s", 0.05) : level.canSeeSky(at) && !com.claudemod.director.ClaudeLife.dayHere(level) ? NightSky.rate(g)[0] : 0, meet = !them.isEmpty() ? 1 : 1 - Math.exp(-rate * heal); if (meet <= 0) return 0;
        double each = (canEndFight(g) ? w("danger.cave_fight_hits", 2) : Math.max(1, heal * w("danger.hits_per_s_on_him", 0.5))) * perHit, hits = each * Math.max(1, them.size());
        return Math.max(0, meet * (riskS(g, health - lost, hits, perHit, Integer.MAX_VALUE) - riskS(g, health, hits, perHit, Integer.MAX_VALUE)));
    }
    /** A fight he can end: a weapon that hits like a wooden sword or better, or blocks enough to wall himself in. */
    public static boolean canEndFight(ClaudeEntity g) { return com.claudemod.entity.goals.WorkGoal.weaponDamage(com.claudemod.entity.goals.WorkGoal.bestWeapon(g)) >= w("fight.armed_hit", 4) || com.claudemod.director.Kit.buildingBlocks(g) >= w("cover.wall_blocks", 6); }
    /** caveS said: "~N s" and what decided it. */
    public static String caveSaid(ClaudeEntity g, double s) { return "~" + Math.round(s) + " s (armor " + g.getArmorValue() + (canEndFight(g) ? ", a fight he can end" : ", unarmed and no blocks: nothing ends a fight there") + ")"; }
    public static double blastS(ClaudeEntity g, double lamC) { return blastS(g, lamC, throughArmor(g, w("creeper.blast_hp", 22))); }
    /** The same with the blast's HP on him given (his shield up takes most of it: CombatLog.blastHp). */
    public static double blastS(ClaudeEntity g, double lamC, double blast) {
        double h = g.getHealth();
        double cost = blast >= h ? deathS(g) : h - blast < w("danger.min_hp_left", 4) ? w("danger.under_floor_s", 300) : 0;
        return atLeast(lamC, 1) * cost;
    }
    /** The chance of k or more hits when lam are expected (Poisson). */
    static double atLeast(double lam, int k) { if (k <= 0) return 1; double term = Math.exp(-lam), cum = term; for (int i = 1; i < k; i++) { term *= lam / i; cum += term; } return Math.max(0, 1 - cum); }
    /**
     * Mining Fatigue on a dig at p, as the dig rate's multiplier (1: none): an ocean monument he has seen within 50 of p (its elder guardians give III
     * to anyone within 50, again every minute), or the effect on him now for a dig beside him. Vanilla: 0.3, 0.09, 0.0027, 0.00081 by level.
     * (live 22:20-23:35 11-28: 48 off the monument at -158,51,-789, every dig ~2-8 min, an iron vein in there picked at "~7 s"; stage 1810)
     */
    public static double fatigueAt(ClaudeEntity g, ServerLevel level, BlockPos p) {
        for (var s : Perception.sightings(g)) if (s.id().equals("monument") && s.dim() == level.dimension()) {
            double dx = Math.max(0, Math.max(s.minX - p.getX(), p.getX() - s.maxX)), dy = Math.max(0, Math.max(s.minY - p.getY(), p.getY() - s.maxY)), dz = Math.max(0, Math.max(s.minZ - p.getZ(), p.getZ() - s.maxZ));
            if (dx * dx + dy * dy + dz * dz <= 50 * 50) return FATIGUE[2]; }
        var e = g.getEffect(net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN);
        return e != null && p.distSqr(g.blockPosition()) <= 8 * 8 ? FATIGUE[Math.min(3, e.getAmplifier())] : 1;
    }
    private static final double[] FATIGUE = {0.3, 0.09, 0.0027, 0.00081};
    /** Seconds a block at a sprint, the walk prices' speed. */
    public static double sprint() { return w("move.sprint_blocks_per_s", 5.6); }
    public static double holeS(long tod) { return w("night.hole_dig_s", 10) + Math.max(0, 23460 - Math.max(tod, 12542)) / 20.0; }
    /**
     * A walk of walkS seconds through the open from now (tick tod), priced in seconds of his time: the walk plus the hits he can
     * expect on it (each known hostile ~0.15 a second while he passes; one every 20 s once the game's first spawns can come: light 0
     * in the open, tick 13188, 12969 in rain, now in thunder; his armor takes its share), 3 HP a hit (Normal), 10 s an HP to win back.
     * The hits are priced by hpS (their chance to put him under his floor or kill him): a price, not a refusal.
     * shortcut: rates are a player's rough odds, not a mob-aware route; take Big Picture's ActionPath/NetherRoute hit estimate once it lands.
     */
    public static double walkS(ClaudeEntity g, ServerLevel level, long tod, double walkS, int hostiles) {
        return walkS + hpS(g, danger(g, level, tod, walkS, hostiles)); // (the hits priced by their chances, hpS: a price, not a refusal) // (no walk that may take half his health or leave him under 2 hearts: a hard limit at 10 HP kept a 3-heart player from an 11 s walk with nothing about)
    }
    /** The share of a hit his armor lets through (armor points over danger.armor_full: vanilla's own curve, roughly). */
    /** A hit of dmg as it lands through his armor: vanilla's own rule (CombatRules), a big hit losing less of itself to the same armor than a small one (8 through armor 15: 4.5, not the flat armor/25's 3.2; D2D death 22:46:06 11-12, stage 1699). */
    public static double throughArmor(ClaudeEntity g, double dmg) { return dmg <= 0 ? 0 : net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(g, (float) dmg, g.damageSources().generic(), g.getArmorValue(), (float) g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS)); }
    public static double hitHp() { return w("danger.hit_hp", 3); }
    /** One hit from this mob before his armor: a blaze's fireball, a ghast's, a bowman's arrow, else its own attack (a wither skeleton's sword 8, a zombie's 3); a creeper's blast is priced apart (blastS). */
    public static double rawHit(net.minecraft.world.entity.LivingEntity m) { return atDifficulty(m.level(), rawHit0(m)); } // (as it lands at this world's difficulty: vanilla scales a mob's hit on a player, Player.hurt; rr-audit is on Easy, a Glacon's 7 took 4.5)
    /** A mob's hit as vanilla's Player.hurt scales it for the world's difficulty (every hit a mob deals scales so): Peaceful none, Easy min(d/2+1, d), Normal d, Hard 1.5 d. The game-test server is Normal, so stages price as before. */
    public static double atDifficulty(net.minecraft.world.level.Level level, double d) { return switch (level.getDifficulty()) { case PEACEFUL -> 0; case EASY -> Math.min(d / 2 + 1, d); case HARD -> d * 1.5; default -> d; }; }
    private static double rawHit0(net.minecraft.world.entity.LivingEntity m) {
        if (m instanceof net.minecraft.world.entity.monster.Blaze) return w("fight.fireball_hit_hp", 5);
        if (m instanceof net.minecraft.world.entity.monster.Ghast) return w("fight.ghast_hit_hp", 6);
        if (m instanceof net.minecraft.world.entity.monster.Creeper) return hitHp();
        if (m instanceof net.minecraft.world.entity.monster.AbstractSkeleton && !(m instanceof net.minecraft.world.entity.monster.WitherSkeleton)) return w("fight.arrow_hit_hp", 4);
        if (com.claudemod.director.MobCard.modded(m) && com.claudemod.entity.goals.WorkGoal.shoots(m)) return Math.max(w("fight.arrow_hit_hp", 4), m.getAttributes().hasAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) ? m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) : 0); // (a shooter of another kind: a mod mob that fires its own shot, its card or his sight says so; its shot as an arrow at least, WorkGoal.mobHit has his record of its shots)
        return m.getAttributes().hasAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) ? m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) : hitHp();
    }
    /** Known hostiles that could meet him on the walk from a to b: within danger.walk_side of the line and danger.walk_dy of its height (live 06:17 World 17: 9 known, creepers in the caves under him, priced a 4 s walk to his lit mine at ~650 s; he dug a hole). */
    public static int hostilesAlong(ClaudeEntity g, BlockPos a, BlockPos b) { return hostilesAlong(g, a, b, java.util.Set.of()); }
    /** The same, those in skip left out (walkRisk's ones on him, priced at their own reach and rate). */
    static int hostilesAlong(ClaudeEntity g, BlockPos a, BlockPos b, java.util.Set<? extends net.minecraft.world.entity.Entity> skip) {
        net.minecraft.world.phys.Vec3 A = net.minecraft.world.phys.Vec3.atBottomCenterOf(a), AB = net.minecraft.world.phys.Vec3.atBottomCenterOf(b).subtract(A);
        double l2 = Math.max(1e-6, AB.x * AB.x + AB.z * AB.z), side = w("danger.walk_side", 8), dy = w("danger.walk_dy", 4); int n = 0;
        for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive() && !skip.contains(x))) {
            double t = Math.max(0, Math.min(1, ((m.getX() - A.x) * AB.x + (m.getZ() - A.z) * AB.z) / l2));
            double ex = m.getX() - (A.x + AB.x * t), ez = m.getZ() - (A.z + AB.z * t);
            if (ex * ex + ez * ez <= side * side && Math.abs(m.getY() - (A.y + AB.y * t)) <= dy) n++;
        }
        return n;
    }
    /** One walk's danger, said. s: seconds of his time on top of the walk's own; mobs: the known hostiles' share of it, env: the dark cave's or the open night's (for a caller with its own night price: mobs + the dearer of the two). */
    public record WalkRisk(double s, double mobs, double env, String said) {}
    /**
     * The one price of where a choice sends him, for every chooser that sends him somewhere: the known hostiles along the way (hostilesAlong)
     * for its seconds, and those round the goal (danger.goal_r) for the seconds there too, at their own hit through his armor; a dark cave's
     * meetings there (caveS) or the open night (nightOutS), the dearer; all of it at the health he'd go at (hpS: dear hurt, cheap healed).
     * walkS: his seconds on the way (there and back when he comes back); atS: his seconds at the goal. The family of 12-20, each a walk priced
     * by its distance into known mobs in the dark at low HP: TempLedger's cleanup (s1-d8eb6565-1, dead), pileArm's stale axe errand and
     * oreInView's ore 7 off three zombies and a skeleton (s1-71d160c0-1 and s1-8548809a-1, 20 -> 6 and 12 -> 6); stage 2783.
     */
    public static WalkRisk walkRisk(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, double walkS, double atS, double health) { return walkRisk(g, level, from, to, null, walkS, atS, health, 0, true); }
    /**
     * The same over the cells of the walk he'd take (way: a made way's, his house's way in; null, the straight line from-to). The ones on him are
     * priced at their own reach and rate, not the meeting odds: a shooter with a line on him its shots while he's in its sight (danger.sight_s at
     * most), a hitter after him its swings from when it closes to his reach till he's done standing (atS: his work there, a made way's digs and
     * puts), and a hit as the way passes it; a creeper after him its blast, lit while he stands in its reach or walks past it (blastS). Rehearsal
     * s1-a0834df2-1 20:31:49: "into his house ~9 s" by its seconds alone, a dig, a put and his table taken up by his door with a creeper 6 off
     * after him between, it blew by his door; 20:32:08 the same way his run, a skeleton's line on him all of it, 17 -> 0; stages 2794, 2795.
     * holdS: seconds he holds at the goal behind cover (his house): only a shooter with a line on the goal cell gets him there (its front wall blown open by the first blast, a skeleton shot him in it).
     * sealed false (a hide out of the shooters' sight, an open spot): the hitters after him walk in on it too, each on him from when it gets there till the hold's done, its hits knocked back as a fight's are when he's armed; a creeper's blast at the fight's odds (rehearsal s1-a61e7f46-1 22:05:30: a hide 2 off with three zombies 14-18 off after him, 7 hits in 13 s; stage 2796).
     */
    public static WalkRisk walkRisk(ClaudeEntity g, ServerLevel level, BlockPos from, BlockPos to, java.util.List<BlockPos> way, double walkS, double atS, double health, double holdS, boolean sealed) {
        double onHp = 0, onHits = 0, lamB = 0; java.util.Set<net.minecraft.world.entity.Entity> on = new java.util.HashSet<>(); StringBuilder onSaid = new StringBuilder();
        for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive())) {
            boolean shoots = com.claudemod.entity.goals.WorkGoal.shoots(m); if (shoots ? !g.hasLineOfSight(m) : m.getTarget() != g) continue; on.add(m); String nm = m.getType().getDescription().getString() + " " + (int) m.distanceTo(g);
            if (shoots) { double t = Math.min(Math.max(0, walkS) * seenShare(level, m, way) + Math.max(0, atS), w("danger.sight_s", 10)), h = t * w("fight.arrow_shots_per_s", 0.33) * w("fight.arrow_landed_per_shot", 0.59); onHits += h; onHp += h * throughArmor(g, rawHit(m)); onSaid.append(onSaid.length() == 0 ? "" : ", ").append(nm).append(String.format(java.util.Locale.ROOT, " (its line on him ~%.0f s)", t)); continue; } // shortcut: a shooter's line held for the whole of a short way, danger.sight_s at most; read the way's cells against its eyes when a long walk hangs on it
            double reach = w("fight.mob_reach_blocks", 2.0), arrive = Math.max(0, m.distanceTo(g) - reach) / Math.max(0.5, com.claudemod.entity.goals.WorkGoal.mobPace(m, 1.0)), stand = Math.max(0, atS - arrive);
            boolean past = passes(g, from, to, way, m, m instanceof net.minecraft.world.entity.monster.Creeper ? w("flee.creeper_clear", 5) : reach + 0.5);
            if (m instanceof net.minecraft.world.entity.monster.Creeper) { lamB += stand / w("creeper.fuse_s", 1.5) + (past ? w("danger.creeper_pass_lam", 0.5) : 0); onSaid.append(onSaid.length() == 0 ? "" : ", ").append(nm).append(stand > 0 ? String.format(java.util.Locale.ROOT, " (on him %.1f s of his %.1f standing)", stand, atS) : "").append(past ? " (the way past it)" : ""); continue; }
            double h = stand * w("fight.mob_hits_per_s", 0.8) + (past ? w("danger.pass_hits", 1) : 0); onHits += h; onHp += h * throughArmor(g, rawHit(m)); if (h > 0) onSaid.append(onSaid.length() == 0 ? "" : ", ").append(nm).append(String.format(java.util.Locale.ROOT, " (~%.1f of its hits%s)", h, past ? ", the way past it" : ""));
        }
        if (holdS > 0) { net.minecraft.world.phys.Vec3 eye = net.minecraft.world.phys.Vec3.atBottomCenterOf(to).add(0, g.getEyeHeight(), 0); for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive() && com.claudemod.entity.goals.WorkGoal.shoots(x))) if (shotLine(level, m, eye)) { double h = holdS * w("fight.arrow_shots_per_s", 0.33) * w("fight.arrow_landed_per_shot", 0.59); onHits += h; onHp += h * throughArmor(g, rawHit(m)); on.add(m); onSaid.append(onSaid.length() == 0 ? "" : ", ").append(m.getType().getDescription().getString()).append(" ").append((int) m.distanceTo(g)).append(String.format(java.util.Locale.ROOT, " (a line on him there, ~%.0f s held)", holdS)); } } // shortcut: the hold a flat cover.house_hold_s; take it from the night left or their leaving when a hold's length decides
        if (holdS > 0 && !sealed) { boolean armed = canEndFight(g); double rate = w("fight.mob_hits_per_s", 0.8) * (armed ? w("fight.knockback_hits_factor", 0.35) : 1), reach = w("fight.mob_reach_blocks", 2.0); net.minecraft.world.phys.Vec3 goal = net.minecraft.world.phys.Vec3.atBottomCenterOf(to);
            for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive() && x.getTarget() == g && !com.claudemod.entity.goals.WorkGoal.shoots(x))) { double arrive = Math.max(0, m.position().distanceTo(goal) - reach) / Math.max(0.5, com.claudemod.entity.goals.WorkGoal.mobPace(m, 1.0)), onS = Math.max(0, holdS - Math.max(0, arrive - Math.max(0, walkS))); if (onS <= 0) continue; on.add(m); String nm = m.getType().getDescription().getString() + " " + (int) m.distanceTo(g);
                if (m instanceof net.minecraft.world.entity.monster.Creeper) { double p = armed ? w("creeper.blast_chance_armed", 0.35) : w("creeper.blast_chance_unarmed", 0.8); lamB += -Math.log(1 - Math.min(0.99, p)); onSaid.append(onSaid.length() == 0 ? "" : ", ").append(nm).append(" (walks in on him there)"); continue; }
                double h = onS * rate; onHits += h; onHp += h * throughArmor(g, rawHit(m)); onSaid.append(onSaid.length() == 0 ? "" : ", ").append(nm).append(String.format(java.util.Locale.ROOT, " (on him there %.0f s of the hold, ~%.1f of its hits)", onS, h)); } }
        int along = hostilesAlong(g, from, to, on), at = 0; double raw = 0, r = w("danger.goal_r", 8);
        for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, new net.minecraft.world.phys.AABB(to).inflate(r), x -> x.isAlive() && !on.contains(x))) { at++; raw = Math.max(raw, rawHit(m)); }
        if (raw == 0 && along > 0) for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive() && !on.contains(x))) raw = Math.max(raw, rawHit(m));
        double perHit = throughArmor(g, raw > 0 ? raw : hitHp()), meetHits = w("danger.hits_per_s_per_hostile", 0.15) * (along * Math.max(0, walkS) + at * Math.max(0, atS)), hp = perHit * meetHits;
        double mobs = hp + onHp > 0 ? hpS(g, health, 0, hp + onHp, (hp + onHp) / (meetHits + onHits), Integer.MAX_VALUE) : 0; if (lamB > 0) mobs += blastS(g, lamB);
        int light = level.getMaxLocalRawBrightness(to); for (var d : net.minecraft.core.Direction.values()) if (level.getBlockState(to.relative(d)).isAir()) light = Math.max(light, level.getMaxLocalRawBrightness(to.relative(d))); // (an ore's cell is rock: the light of the air he stands in to dig it)
        boolean dark = !level.canSeeSky(to.above()) && light < 8;
        double cave = 0; if (dark) { double meet = 1 - Math.exp(-w("danger.cave_meet_per_s", 0.05) * Math.max(0, walkS + atS)), hits = canEndFight(g) ? w("danger.cave_fight_hits", 2) : Math.max(1, walkS / 2 * w("danger.hits_per_s_on_him", 0.5)), raw0 = DeathLog.hitAt(g, to, false), ph = throughArmor(g, raw0 > 0 ? raw0 : hitHp()); cave = meet * hpS(g, health, 0, hits * ph, ph, Integer.MAX_VALUE); } // (caveS at the health he'd go at)
        double night = dark ? 0 : com.claudemod.director.ClaudeLife.nightOutS(g, level, to, walkS); // (under rock in the dark the cave's meetings are its price, never the open night's: a roofed corridor read "the open night" ~2400 s for 14 off by nothing over ~2200 s for 10 off by three mobs, stage 2784) shortcut: the open night at his health now, healed or not; give nightOutS a health when a heal-first choice hangs on the night
        double env = Math.max(cave, night);
        String said = (along + at == 0 ? "none known by the way or there" : along + " known along the way, " + at + " within " + (int) r + " of it (~" + String.format("%.1f", hp) + " HP of hits)") + (env <= 0 ? "" : cave >= night ? ", a dark cave" : ", the open night") + ", at " + (int) Math.ceil(health) + " HP" + (on.isEmpty() ? "" : String.format(java.util.Locale.ROOT, "; on him: %s (~%.1f HP%s)", onSaid, onHp, lamB > 0 ? String.format(java.util.Locale.ROOT, ", a blast at %.0f%%", 100 * atLeast(lamB, 1)) : ""));
        return new WalkRisk(mobs + env, mobs, env, said);
    }
    /** walkRisk from where he stands, at his health now. */
    public static WalkRisk walkRisk(ClaudeEntity g, ServerLevel level, BlockPos to, double walkS, double atS) { return walkRisk(g, level, g.blockPosition(), to, walkS, atS, g.getHealth()); }
    /** A shot's line from m's eyes to the point: blocks that stop an arrow stop it (Mob.hasLineOfSight's own clip, COLLIDER: glass and a shut door are walls to a shot, unlike his eyes' Perception.clear). */
    static boolean shotLine(ServerLevel level, net.minecraft.world.entity.Entity m, net.minecraft.world.phys.Vec3 to) { return level.clip(new net.minecraft.world.level.ClipContext(m.getEyePosition(), to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, m)).getType() == net.minecraft.world.phys.HitResult.Type.MISS; }
    /** The share of the way's cells a shooter has a shot's line to (his eyes over each); no cells, all of it (the straight walk read as in its sight). */
    static double seenShare(ServerLevel level, net.minecraft.world.entity.Entity m, java.util.List<BlockPos> way) { if (way == null || way.isEmpty()) return 1; int n = 0; for (BlockPos q : way) if (shotLine(level, m, net.minecraft.world.phys.Vec3.atBottomCenterOf(q).add(0, 1.62, 0))) n++; return n / (double) way.size(); }
    /** The walk (way's cells, else the straight line from-to) comes within r of m, and nearer it than he is now (or he's in its reach already): walks past it (WorkGoal.walksPast's reading). */
    static boolean passes(ClaudeEntity g, BlockPos from, BlockPos to, java.util.List<BlockPos> way, net.minecraft.world.entity.Entity m, double r) {
        double now = m.position().distanceTo(g.position()), best = Double.MAX_VALUE;
        if (way != null && !way.isEmpty()) for (BlockPos q : way) best = Math.min(best, net.minecraft.world.phys.Vec3.atBottomCenterOf(q).distanceTo(m.position()));
        else { net.minecraft.world.phys.Vec3 A = net.minecraft.world.phys.Vec3.atBottomCenterOf(from), AB = net.minecraft.world.phys.Vec3.atBottomCenterOf(to).subtract(A); double l2 = Math.max(1e-6, AB.lengthSqr()), t = Math.max(0, Math.min(1, m.position().subtract(A).dot(AB) / l2)); best = A.add(AB.scale(t)).distanceTo(m.position()); }
        return best < r && (best < now - 1 || now < r);
    }
    public static int hostilesKnown(ClaudeEntity g) { int n = 0; for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive())) n++; return n; }
    /**
     * Who can be on him at that spot of his way, and when: the seconds that mob needs to it from where he last saw or heard it, at its own pace.
     * Never where one of the two is under the ground and the other on the land: it doesn't come through the rock with him. A tunnel's open side
     * (84 s of digging: "2 cell(s) in their sight" by where the two stood that moment, dug, shot: stage 2439) and a trip over the land (the two by
     * his box 67 under the grass on him all the way, "~3731 s" for 34 s of it: stage 2429) both ask it.
     */
    public static double reachS(ClaudeEntity g, ServerLevel level, net.minecraft.world.entity.Mob m, BlockPos at) {
        var last = Perception.lastAt(g, m); if (last == null) last = m.position();
        if (com.claudemod.entity.nav.Route.under(g, level, BlockPos.containing(last)) != com.claudemod.entity.nav.Route.under(g, level, at)) return Double.POSITIVE_INFINITY;
        return Math.max(0, last.distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(at)) - w("fight.mob_reach_blocks", 2.0)) / Math.max(0.5, com.claudemod.entity.goals.WorkGoal.mobPace(m, 1.0));
    }
    /** The hostiles he knows of that can be on him there within that time. */
    public static int hostilesOn(ClaudeEntity g, ServerLevel level, BlockPos at, double s) { return Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32), x -> x.isAlive() && reachS(g, level, x, at) <= s).size(); }

    public static void dusk(ClaudeEntity g, ServerLevel level, long tod) {
        BlockPos me = g.blockPosition(); java.util.List<String> said = new java.util.ArrayList<>();
        DeathLog.Death pile = g.lastStep != null && g.lastStep.skill().equals("recover_drops") ? DeathLog.next(g, level.dimension().location().getPath()) : null; // the run's pile with its 5-min clock running (its chunk loaded): the night waits on the dash to it (live 15:26 11-28: set aside 53 off for a hole, his 12 eyes and diamond set despawned at 15:30 with him in it; stage 1808)
        if (pile != null && level.isPositionEntityTicking(pile.at)) { double dash = Math.sqrt(me.distSqr(pile.at)) / sprint(), left = (6000 - pile.loadedTicks) / 20.0, price = walkS(g, level, tod, dash, hostilesAlong(g, me, pile.at)), worth = DeathLog.worthS(pile.what);
            if (dash < left && price < worth) { ClaudeMod.LOGGER.info("[Claude decide] dusk (tick {}): the run to his pile at {} goes on first, its despawn clock running (~{} s left): the dash ~{} s, priced ~{} s, against ~{} s to get it again; the night after (Decide.dusk)", tod, pile.at.toShortString(), (int) left, (int) dash, (int) price, (int) worth); return; } }
        Object[] pick = nightSpot(g, level, tod, said, false); String best = (String) pick[0]; BlockPos to = (BlockPos) pick[1];
        String key = best;
        final BlockPos night0 = to != null ? to : me; boolean walkOut = g.tasks.stream().anyMatch(t -> t instanceof Task.GoTo go && go.pos().distSqr(night0) > w("night.out_walk_far", 24) * w("night.out_walk_far", 24) && level.isLoaded(go.pos()) && level.canSeeSky(go.pos().above())); // (a walk queued far out under open sky, whatever step queued it: a smelt step's log hunt walked him out of his mine's door into the dark three times, live 13:20 11-09, review 64, stage 1272)
        if (("his lit mine".equals(best) && to != null && g.lastStep != null && (ROAM.contains(g.lastStep.skill()) || walkOut) || "hole".equals(best) && to == null && g.lastStep != null && walkOut) && !g.tasks.isEmpty() && g.skillQueue.stream().noneMatch(s0 -> s0.skill().equals("shelter"))) { // (the hole here: its shelter step waited behind recover_drops' 30 waypoints, walked on into the dark, death 69 live 11:02 11-28, stage 1800) // his mine for the night: the roaming step's walks set aside till morning, the shelter step takes him down its rows (live 02:38 11-09, review 120: walked to its mouth, then the explore's route walked him off again every 10 s, a hole 60 off in the dark)
            Skills.Step was = g.lastStep; boolean rod = g.currentTask instanceof Task.Fish; com.claudemod.director.ClaudeLife.clearTasks(g); if (g.currentTask instanceof Task.GoTo || rod) g.dropCurrent = true; if (rod) g.tasks.addFirst(new Task.Pickup(60)); /* (the rod in and the catch off the bank first: live 17:37 11-17 it fished on 3 min into the dark and left 8 on the bank, stage 1768) */ g.skillQueue.addFirst(was); if (to != null) g.skillQueue.addFirst(new Skills.Step("shelter", "", 1)); // (the hole's shelter step goes in below, with its line)
            said.add(was.skill() + " " + was.target() + " set aside till morning"); g.attempts.counters.put("duskAside:" + was.skill() + " " + was.target(), g.tickCount); // (the step's own night check reads this, never prices it again: ClaudeLife.nightOutsideNo)
        }
        if (to != null) { final BlockPos to0 = to; if (me.distSqr(to0) > 3 * 3 && g.tasks.stream().noneMatch(t -> t instanceof Task.GoTo go && go.pos().distSqr(to0) <= 4) && !(g.currentTask instanceof Task.GoTo cg && cg.pos().distSqr(to0) <= 4)) g.tasks.addFirst(new Task.GoTo(to0, 2.0)); else key = null; }
        else if (best.equals("hole") && g.skillQueue.stream().noneMatch(s0 -> s0.skill().equals("shelter"))) g.skillQueue.addFirst(new Skills.Step("shelter", "", 1)); else if (best.equals("hole")) key = null;
        if (key != null) ClaudeMod.LOGGER.info("[Claude decide] dusk (tick {}, the first spawns in {} s, {} hostile(s) known, armor {}): {}: {} (Decide.dusk)", tod, (int) Math.max(0, (level.isThundering() ? tod : level.isRaining() ? 12969 : 13188) - tod) / 20, hostilesKnown(g), g.getArmorValue(), String.join("; ", said), best);
    }

    /** His next step takes him out over open ground (explore, a hunt, a walk somewhere): the night out there is the one to judge, not the spot he stands on. */
    /** Roaming with no end of its own (a search, a hunt that runs till it finds): out till dawn when it's queued. */
    static final java.util.Set<String> OPEN_ROAM = java.util.Set.of("explore", "find_fortress", "ender_pearls");
    static final java.util.Set<String> ROAM = java.util.Set.of("explore", "go_to", "obtain", "collect", "fight", "ender_pearls", "village_food", "plant_saplings", "fish", "find_fortress", "blaze_rods");
    public static boolean roamsOut(ClaudeEntity g) { Skills.Step st = !g.skillQueue.isEmpty() ? g.skillQueue.peekFirst() : g.lastStep; return st != null && ROAM.contains(st.skill()); }
    /** A walk off this spot is queued: the light he stands in now won't be where he is tonight (live 00:45 11-12, D2D 28: by his lit furnace "carry on out here", the walk to his mine 80 off went after dark at armor 2; stage 1541). */
    static boolean walksOff(ClaudeEntity g) { BlockPos me = g.blockPosition(); java.util.function.Predicate<Task> off = t -> t instanceof Task.GoTo go && go.pos().distSqr(me) > 16 * 16; return off.test(g.currentTask) || g.tasks.stream().anyMatch(off); }
    /**
     * The night's spots priced against a hole here (dusk, and the shelter step all night): {name, where} of the best, where null
     * for the hole or carrying on. far: the shelter step's extra spots, free beds he has seen and a village he knows (a player
     * knows a village has beds); a spot picked in the last minute is out (the walk or the bed there didn't take: no picking it again in a loop).
     */
    public static Object[] nightSpot(ClaudeEntity g, ServerLevel level, long tod, java.util.List<String> said, boolean far) {
        BlockPos me = g.blockPosition();
        long dark = level.isThundering() ? tod : level.isRaining() ? 12969 : 13188;
        double toDark = Math.max(0, dark - tod) / 20.0;
        int hostiles = hostilesKnown(g);
        String best = "hole"; BlockPos to = null; double bestS = holeS(tod);
        if (com.claudemod.director.ClaudeLife.nightGearNo(g, level, me, !roamsOut(g) && !walksOff(g)) == null) { if (fitForNight(g)) { double[] out = nightOut(g, level, tod); if (out[0] < bestS) { best = "carry on out here"; bestS = out[0]; } said.add("carry on out here ~" + (int) out[0] + " s (" + (out[1] <= 0 ? (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, me) < 4 ? "under the ground, nothing taking him out: the night's not on him" : "his walk off done before the dark: the night's not on him out here") : (int) out[1] + " s of the night out under the sky, armor " + g.getArmorValue() + ", " + com.claudemod.director.Kit.food(g) + " meal(s) on him, " + hostilesKnown(g) + " hostile(s) known") + ")"); } else said.add("carry on out here out (health " + (int) g.getHealth() + ", nothing to heal on: one hit from the end)"); }
        java.util.List<Object[]> spots = new java.util.ArrayList<>();
        for (BlockPos b : g.myStations) if (level.isLoaded(b) && level.getBlockState(b).is(net.minecraft.tags.BlockTags.BEDS)) spots.add(new Object[] {"his bed", b, 0.0});
        if (g.house != null && g.house.shellStands(level) && level.getBlockState(g.house.bedHead()).is(net.minecraft.tags.BlockTags.BEDS)) spots.add(new Object[] {"his house's bed", g.house.bedHead(), 0.0});
        if (g.blueprint != null && !g.blueprint.isEmpty()) spots.add(new Object[] {"his lit mine", g.blueprint.entrance, 0.0});
        for (BlockPos b : com.claudemod.director.ClaudeLife.bedsSeen(g)) if (level.isLoaded(b) && level.getBlockState(b).is(net.minecraft.tags.BlockTags.BEDS)) spots.add(new Object[] {"a free bed", b, 0.0}); // (at dusk too: live 20:14 11-07 the village bed 34 off was left out, he walked 154 for his mine, the night out ended in a death; stage 1060)
        if (far) {
            var vil = com.claudemod.director.ClaudeLife.knownVillage(g, (int) w("night.spot_max_route", 400), s0 -> true);
            if (vil != null) spots.add(new Object[] {"the village's beds", vil.nearestCell(g.position()), w("night.village_bed_find_s", 20)}); // (beds he hasn't seen yet: a look round for one)
        }
        boolean mineHere = g.blueprint != null && !g.blueprint.isEmpty() && (g.blueprint.touches(me) || com.claudemod.director.ClaudeLife.inHisMine(g, me));
        if (!mineHere && g.inventory.count(s0 -> s0.is(net.minecraft.tags.ItemTags.BEDS)) > 0) spots.add(new Object[] {"his bed down here", me, w("night.bed_here_s", 60)}); // (the bed he carries, down where he stands: his respawn point out in the open and the bed to take up again; a short walk to his own safety beats it, the user 11-06: "he could have easily gone to his mine or the village")
        for (Object[] sp : spots) {
            BlockPos at = (BlockPos) sp[1];
            String no = ((String) sp[0]).contains("bed") && !((String) sp[0]).contains("village") ? com.claudemod.director.ClaudeLife.bedNoGo(g, level, at) : null; // (the sleep skill's own judgement of the bed: one it won't sleep in is no night's end; World 17 21:12, incident 17: an obstructed bed picked every 20 s, four 87-block legs)
            if (no != null) { said.add(sp[0] + " at " + at.toShortString() + " out (" + no + ")"); continue; }
            Integer picked = g.attempts.counters.get("nightSpot:" + at.asLong());
            if (far && picked != null && g.tickCount - picked < 20 * 60) { said.add(sp[0] + " at " + at.toShortString() + " out (picked " + (g.tickCount - picked) / 20 + " s ago and it didn't give him the night)"); continue; }
            if (!mineHere && g.blueprint != null && !g.blueprint.isEmpty() && (g.blueprint.touches(at) || com.claudemod.director.ClaudeLife.inHisMine(g, at))) { sp[1] = at = g.blueprint.entrance; } // in his mine: safe at its mouth, his own lit tunnels from there (the user 11-06: distance to safety from the entrance, never to the bed at its far end)
            int dist = com.claudemod.director.ClaudeLife.routeDist(g, me, at);
            if (dist > w("night.spot_max_route", 400)) continue; // (out of any night's reach: not an option)
            double walk = dist / sprint(), out = Math.max(0, walk - toDark), s = walkS(g, level, tod, walk, hostilesAlong(g, me, at)) + (double) sp[2];
            said.add(sp[0] + " " + dist + " off " + (s == Double.MAX_VALUE ? "out (the hits on the way would take over half his health)" : "~" + (int) s + " s") + " (" + (int) walk + " s walk" + (out > 0 ? ", " + (int) out + " s of it after the spawns" : ", there before the spawns") + ((double) sp[2] > 0 ? ", " + (int) (double) sp[2] + " s to find one" : "") + ")");
            if (s < bestS) { bestS = s; best = (String) sp[0]; to = at; }
        }
        said.add("a hole here ~" + (int) holeS(tod) + " s (the night in it)");
        return new Object[] {best, to};
    }

    /** Carrying on through the night where his work takes him: {its price, the seconds of it out under the sky after dark}. Under the ground with nothing taking him out (no roaming step, no walk off): none. Else the night out there from dark to dawn, the night's spawns through his armor: the whole night's HP healed on the food he carries (Food: past his meals an HP is food.no_food_hp_s), the chance of a bad stretch a look-ahead at a time (cover.look_ahead_s: never the whole night's hits as one blow), and the hostiles he knows of once. It was a flat "carry on out here ~0 s (the night's no danger to him as he is)" past the early game whatever he wore or carried: armor 8 and 1 meal at dusk, his fishing and smelting on into the dark, three fights by his way down, 20 -> 7 (rehearsal s1-5c1c 13:37:20-13:40:50, D2D 12-17; stage 2604). */
    static double[] nightOut(ClaudeEntity g, ServerLevel level, long tod) {
        BlockPos me = g.blockPosition();
        if (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, me) < 4 && !roamsOut(g) && !walksOff(g)) return new double[] {0, 0};
        double outS = Math.max(0, (23460 - Math.max(tod, darkAt(level, tod))) / 20.0);
        if (roamsOut(g) && !OPEN_ROAM.contains((!g.skillQueue.isEmpty() ? g.skillQueue.peekFirst() : g.lastStep).skill())) { double jobs = 0, far = 0; java.util.List<Skills.Step> q = new java.util.ArrayList<>(g.skillQueue); if (g.lastStep != null && !q.contains(g.lastStep)) q.add(0, g.lastStep); for (Skills.Step st : q) { if (OPEN_ROAM.contains(st.skill())) { jobs = Double.MAX_VALUE / 4; break; } if (ROAM.contains(st.skill())) jobs += w("night.job_s", 30) * Math.max(1, st.count()); } for (Task t : g.tasks) if (t instanceof Task.GoTo go) far = Math.max(far, Math.sqrt(go.pos().distSqr(me))); outS = Math.min(outS, Math.max(0, jobs + far / sprint() - Math.max(0, darkAt(level, tod) - tod) / 20.0)); } /* (the roaming work still queued, its jobs as the step's own night check prices one, night.job_s an item, and the walk: out past dark only for what of it runs past dark. One price with the step's check: dusk priced "fish x2" as the whole night, 513 s, set it aside, and the fish step's own check priced one job and ran it, four rounds, rehearsal s1-34fe 22:53:16; a chain of jobs into the dark still adds up, stage 2604; stage 2634) */
        if (!roamsOut(g) && walksOff(g)) { double far = 0; for (Task t : g.tasks) if (t instanceof Task.GoTo go) far = Math.max(far, Math.sqrt(go.pos().distSqr(me))); if (g.currentTask instanceof Task.GoTo cg) far = Math.max(far, Math.sqrt(cg.pos().distSqr(me))); outS = Math.min(outS, Math.max(0, far / sprint() - Math.max(0, darkAt(level, tod) - tod) / 20.0)); } /* (a walk off with no roaming step: out under the sky only while the walk runs past dark; the place it ends at prices its own night. Rehearsal s1-34fe 22:52:49: his way down ~90 off priced as the 513 s of the night, "carry on out here ~2404 s" against his lit mine 106 back ~18 s, and he walked back; stage 2632) */
        if (outS <= 0) return new double[] {0, 0};
        double look = w("cover.look_ahead_s", 10), per = nightBurst(g); int n = hostilesKnown(g); // (the night's hits come as an encounter's burst: its chance of a bad stretch at that size)
        double healHp = (com.claudemod.director.Kit.carried(g) + Math.max(0, g.getFoodData().getFoodLevel() + g.getFoodData().getSaturationLevel() - 18)) / Math.max(0.1, Food.points(Food.Stretch.of(0, 0, 0, 1))); // (the HP his food on him and over 18 in him heals over the night)
        double stretch = danger(g, level, 18000, look, 0), night = stretch * outS / look, known = n == 0 ? 0 : hpS(g, 0, danger(g, level, 6000, look, n), per); // (a stretch at midnight: the night's own spawns; the known ones at noon's rate: them alone)
        return new double[] {Food.sPerHp(g, night) * night + nightRiskS(g, g.getHealth() + healHp, night, per) + known, outS}; // (the whole night's tail on the night's gamma-Poisson, as night.out's: his health and what his food heals of it against all of the night's hits. Look-ahead by look-ahead, each from full health, a bad night never counted: "carry on out here ~6 s" for 464 s out at armor 8 with 1 meal, his bed 60 off, stage 2604) // (priced stretch by stretch, his food read afresh each time, the night out at armor 8 and 1 meal came to ~28 s: ~60 HP of healing his one meal never had)
    }
    /** Fit to be out in the night past the early game: health shelter.fit_hp (10) or more, or something to heal on (fed to 18, or food on him). Hurt with nothing to heal on, the night is no time for the work whatever he wears: his bed, his mine, a village's beds, and with none of those a hole. Live 23:10-23:14 12-11 World 19: health 4, no meals, armor 15, his lit mine 27 off: 'carry on out here ~0 s (the night's no danger to him as he is)', fishing in the open, phantoms 4 -> half a heart; stage 2104. */
    public static boolean fitForNight(ClaudeEntity g) { return g.getHealth() >= w("shelter.fit_hp", 10) || g.getFoodData().getFoodLevel() >= 18 || com.claudemod.director.ClaudeLife.foodToEat(g, true) != null; }
    /** The shelter step's night walk: his mine, a bed or a village when one beats the cover here (null: the cover here). */
    public static String nightWalk(ClaudeEntity g, ServerLevel level, Skills.Step st) {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD || com.claudemod.director.ClaudeLife.dayHere(level) && !level.isThundering()) return null;
        long tod = level.getDayTime() % 24000; java.util.List<String> said = new java.util.ArrayList<>();
        Object[] pick = nightSpot(g, level, tod, said, true); String best = (String) pick[0]; BlockPos to = (BlockPos) pick[1];
        ClaudeMod.LOGGER.info("[Claude decide] night cover (tick {}, {} hostile(s) known, armor {}, health {}): {}: {} (Decide.nightWalk)", tod, hostilesKnown(g), g.getArmorValue(), (int) g.getHealth(), String.join("; ", said), best);
        if (to == null && best.equals("carry on out here") && !com.claudemod.director.ClaudeLife.hisStep() /* (his mind called for cover: it's made, stage 2010) */ && Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(8), m -> m.isAlive() && m.getTarget() == g).isEmpty())
            return "done: the night's no danger to me as I am: no cover, on with the work"; // (the pick was to carry on: the shelter step walled him in anyway against nothing, D2D review 051604-9, live 05:10:52 11-12; stage 1600)
        if (to == null) return null;
        g.attempts.counters.put("nightSpot:" + to.asLong(), g.tickCount);
        int off = (int) Math.sqrt(g.blockPosition().distSqr(to));
        if (best.equals("his lit mine")) { g.tasks.add(new Task.GoTo(to, 2.0)); g.skillQueue.addFirst(st); return "night: to my mine for cover, " + off + " blocks off (better than a hole out here)"; } // (at its mouth the shelter step takes him down its rows)
        if (best.equals("the village's beds")) { g.tasks.add(new Task.GoTo(to, 4.0)); g.skillQueue.addFirst(new Skills.Step("sleep", "", 1)); return "night: to the village, " + off + " blocks off, to sleep in one of its beds"; }
        g.skillQueue.addFirst(new Skills.Step("sleep", "", 1)); return "night: " + best + " at " + to.toShortString() + ", " + off + " blocks off: going to sleep in it";
    }

    /** Ground over a spot (a cave, a mine, the Nether): the no-leaves height over it, so a tree's leaves are no roof (ClaudeLife recover_drops, stage 1851). */
    public static boolean underGround(ServerLevel level, BlockPos p) {
        if (level.dimensionType().hasCeiling()) return true;
        var hm = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; if (level.getHeightmapPos(hm, p).getY() <= p.getY() + 1) return false;
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { BlockPos n = p.relative(d); // a side open to the sky: walked into, nothing dug (live 09:18 12-09, World 18: the dirt he put over his hole on a hillside read "in the rock", 3 min after an iron pick, the pile lost in the rehearsal; stage 1963)
            if (level.getBlockState(n).getCollisionShape(level, n).isEmpty() && level.getBlockState(n.above()).getCollisionShape(level, n.above()).isEmpty() && level.getHeightmapPos(hm, n).getY() <= n.getY() + 1) return false; }
        return true;
    }
    /** A walk from where he stands to p with nothing dug (his walker's NO_DIG plan): a spot under the ground at the end of his own open tunnel needs no pick (live 01:57:49 12-14, World 21: "in the rock and he has no pickaxe: stone_pickaxe first" for his pile at the foot of the stairs he had walked down, the pick never made at night, the pile lost; stage 2362). Kept per spot while he stays within 32 of where it was asked, 10 s (a way found) or 30 s (none: a failed search spends its whole budget on the server's thread, ~0.1 ms a node live). */
    public static boolean walksTo(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (walks == null || walks.size() > 64) walks = new java.util.HashMap<>();
        String key = g.getUUID() + "|" + p.asLong(); Object[] k = walks.get(key); int now = g.tickCount; // (one per pile: DeathLog.next prices each pending pile in turn)
        if (k != null && now >= (int) k[1] && now - (int) k[1] < ((boolean) k[2] ? 200 : 600) && g.blockPosition().distSqr((BlockPos) k[0]) <= 32 * 32) return (boolean) k[2];
        long t0 = System.nanoTime(); var plan = com.claudemod.entity.nav.ActionPath.plan(g, level, g.blockPosition(), p, 1.5, false, (int) w("recovery.walk_nodes", 3000), com.claudemod.entity.nav.ActionPath.Mode.NO_DIG, g.attempts.of(Attempts.Kind.WALK), now); boolean ok = plan != null;
        com.claudemod.ClaudeMod.LOGGER.info("[Claude route] a walk from {} to {} ({} off) with nothing dug: {} ({} ms) (Decide.walksTo)", g.blockPosition().toShortString(), p.toShortString(), (int) Math.sqrt(g.blockPosition().distSqr(p)), ok ? plan.walks() + " walks" : "none found", (System.nanoTime() - t0) / 1_000_000);
        walks.put(key, new Object[] {g.blockPosition(), now, ok});
        return ok;
    }
    private static java.util.Map<String, Object[]> walks; // his id|spot -> {his feet, tick, walk?} (static: fields added live start null)

    /** What a run back to a pile in an unloaded chunk needs first (empty: go now), and the reasons, priced. */
    /** The steps the run wants first, why, and the run's price as he is now, without them. */
    public record RunKit(java.util.List<Skills.Step> first, String why, double goS) {}
    /** His lit portal in that world nearest that spot; null: none he knows of. */
    private static PortalMap.Portal portalBy(ClaudeEntity g, String dim, BlockPos at) { PortalMap.Portal b = null; for (var p : PortalMap.net(g).portals) if (dim.equals(p.dim) && "lit".equals(p.state) && (b == null || p.at.distSqr(at) < b.at.distSqr(at))) b = p; return b; }
    private static boolean goldOn(ClaudeEntity g) { java.util.function.Predicate<net.minecraft.world.item.ItemStack> gold = x -> x.getItem() instanceof net.minecraft.world.item.ArmorItem a && a.getMaterial().equals(net.minecraft.world.item.ArmorMaterials.GOLD); for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) if (gold.test(g.getItemBySlot(sl))) return true; return g.inventory.count(gold) > 0; } // (in his pack too: his wear puts it on)
    /** The fortress by a Nether pile, and what its mobs do to him there and back as he stands: so many hits, HP each. */
    private record Fort(BlockPos at, double hits, double per, boolean sword, boolean shield) {}
    private static Fort fortBy(ClaudeEntity g, ServerLevel level, DeathLog.Death dn) {
        ServerLevel nl = !dn.dim.contains("nether") || level.getServer() == null ? null : level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos fort = nl == null ? null : Atlas.find(g, nl, "fortress"); // shortcut: the fortress nearest him, fine with one or two on record; a per-pile lookup if he knows many
        double fr = w("recovery.fortress_r", 192); // (a fortress runs ~200 across and his atlas holds one sighting of it: both live piles were ~120 off it, on its own bridges)
        if (fort == null || fort.distSqr(dn.at) > fr * fr) return null;
        boolean sword = g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.SwordItem sw && sw.getTier() != net.minecraft.world.item.Tiers.WOOD && sw.getTier() != net.minecraft.world.item.Tiers.GOLD) > 0, shield = g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) || g.inventory.count(x -> x.is(net.minecraft.world.item.Items.SHIELD)) > 0;
        return new Fort(fort, w("recovery.fortress_hits", 4) * (sword ? 1 : w("recovery.fortress_no_sword_x", 1.5)), throughArmor(g, w("recovery.fortress_hit_hp", 6)) + (g.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) || shield ? 0 : w("recovery.fortress_burn_hp", 3)), sword, shield); /* (and the fire a fireball lights, through any armor, when he has no shield to block it (a blocked fireball lights nothing: the game puts his fire ticks back): World 21 death 3, live 21:19 12-14, armor 20 and no sword, "~6 HP of its mobs' hits ... he can take it"; the fight there took 7.5 HP in 6 hits and 17.0 HP burning; stage 2404) */ // (fireballs and wither swords round a fortress pile: a few hits there and back, more with nothing to kill them fast)
    }
    /** A hit in the armor that lies in that pile (or what he wears, where that's better), as a share of the same hit in what he wears now: the way back from it. */
    private static double pileArmorX(ClaudeEntity g, DeathLog.Death dn, double hit) {
        double def = 0, tough = 0; for (var sl : net.minecraft.world.entity.EquipmentSlot.values()) { if (!sl.isArmor()) continue; var best = g.getItemBySlot(sl).getItem() instanceof net.minecraft.world.item.ArmorItem a ? a : null;
            for (String n : dn.what.split(", ")) { var id = net.minecraft.resources.ResourceLocation.tryParse(n.trim().split(" ")[0]); if (id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id) instanceof net.minecraft.world.item.ArmorItem a && a.getEquipmentSlot() == sl && (best == null || a.getDefense() > best.getDefense())) best = a; }
            if (best != null) { def += best.getDefense(); tough += best.getToughness(); } }
        double now = throughArmor(g, hit); return now <= 0 ? 1 : Math.min(1, net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(g, (float) hit, g.damageSources().generic(), (float) def, (float) tough) / now);
    }
    /**
     * The run back to a pile from where he stands to the end of it: the food points its walking burns, the HP of hits he can expect on it
     * and one of them, its seconds on foot. The way to his portal and the caves down there, then that world there (in what he wears)
     * and back (in what lies in the pile). World 21 rehearsed 12-15 21:18-21:31: his food weighed where he stood, up on the land, "on as
     * he is"; spent by the portal's level, 60 back up for it; stages 2446, 2447.
     */
    public record RunTrip(double pts, double hp, double per, double walkS, String said) {
        /** The food points he wants at its start: what it burns and every hit healed, over the hunger of 18 where health comes back. */
        public double need() { return 18 + pts + healPts(hp); }
    }
    /** His food toward a run: the 18 he heals over, his pack's food, and what he's under 18 taken off it (eaten first); what's in him over 18 isn't counted, it's eaten straight back under the rule to eat the moment he's under full. */
    public static double runOn(ClaudeEntity g) { var fd = g.getFoodData(); return 18 + com.claudemod.director.Kit.carried(g) + Math.min(0, fd.getFoodLevel() + fd.getSaturationLevel() - 18); }
    private static double healPts(double hp) { return Food.points(Food.Stretch.of(0, 0, 0, hp)); }
    public static RunTrip runTrip(ClaudeEntity g, ServerLevel level, DeathLog.Death dn) {
        String here = PortalMap.dim(level); boolean same = dn.dim.equals(here), nether = dn.dim.contains("nether"); BlockPos me = g.blockPosition(); var p = same ? null : portalBy(g, here, me); var in = portalBy(g, dn.dim, dn.at); BlockPos to = same ? dn.at : p == null ? me : p.at;
        double x = w("food.way_x", 1.3) / sprint(), way = Math.sqrt(me.distSqr(to)) * x, leg = !nether && same ? 0 : in == null ? w("recovery.nether_run_s_unknown", 60) : Math.sqrt(in.at.distSqr(dn.at)) * x, walkS = way + leg * (same ? 1 : 2);
        double[] uh = level.dimensionType().hasCeiling() ? new double[] {0, 0} : com.claudemod.entity.nav.WaysOut.underHits(g, level, to); double nc = uh[0], hc = uh[1];
        String byRec = ""; if (p != null) { double rec = PortalMap.walkHpFrom(p, me); if (rec > hc) { nc = rec / Math.max(0.5, throughArmor(g, hitHp())); hc = rec; byRec = " (his record of that walk for what's left of it: " + p.trips.size() + " of his own, ~" + Math.round(PortalMap.walkHp(p)) + " HP lost a whole walk)"; } } // (the walk into his portal as his walks of it went, falls and creepers and the night in it: the dark's rate over it read "~4 HP" for the walk to #7 that took an 8 HP fall and a 6.5 creeper blast and both his meals, rehearsal s1-c12f 09:00:28; stage 2734) // (his own way down, the whole of it: 60 s of the dark at most read "~4 HP" for the way he lost 17 on, and the way's own pick read none; the same hits in both, stage 2493)
        Fort f = fortBy(g, level, dn); double np = !nether || goldOn(g) ? 0 : leg * 2 * w("recovery.piglin_hits_per_s_no_gold", 0.05), nf = f == null ? 0 : f.hits() * (f.shield() ? w("recovery.fortress_shield_x", 0.5) : 1), raw = np * throughArmor(g, w("recovery.piglin_hit_hp", 7)) + (f == null ? 0 : nf * f.per()), hn = raw / 2, hb = raw / 2 * pileArmorX(g, dn, w("recovery.fortress_hit_hp", 6));
        double n = nc + np + nf, hp = hc + hn + hb, pts = Food.points(Food.Stretch.of(walkS, 0, 0, 0));
        return new RunTrip(pts, hp, n <= 0 ? throughArmor(g, hitHp()) : hp / n, walkS, String.format("~%.0f s on foot; ~%.0f HP of hits: ~%.0f on the way to %s%s, ~%.0f there as he is, ~%.0f back in what's in the pile", walkS, hp, hc, to.toShortString(), byRec, hn, hb));
    }
    /** That run on so many food points (hunger, saturation and what he carries), as seconds of his time: the chance its hits put him low or kill him, with the health those points give back on the way; no sprint, then starving, where they run out. sit: shut in first till they've healed him; not: only what comes back while he walks. */
    static double runS(ClaudeEntity g, RunTrip r, double on, boolean sit) {
        double left = on - r.pts(), heals = Math.max(0, left - 18) / healPts(1), hurt = g.getMaxHealth() - g.getHealth(), first = Math.min(heals, sit ? hurt : Math.min(hurt, r.walkS() / 8)), then = Math.min(heals - first, r.hp()), hp = g.getHealth() + first + then, b = Math.max(0.1, r.pts()); // (it comes back an HP each 4 s; on the way he has had half of it when a hit lands)
        double wait = sit ? w("recovery.shut_in_s", 8) + first * 4 + Math.max(0, then * 4 - r.walkS()) : Math.max(0, (first + then) * 4 - r.walkS()); // (what the run is too short for is sat out)
        hp -= Math.min(Math.max(0, hp - 1), Math.min(1, Math.max(0, -left) / b) * r.walkS() / 4); // (an HP each 4 s at hunger 0, the last one left him)
        return wait + Math.min(1, Math.max(0, 6 - left) / b) * r.walkS() * 0.3 + Math.max(riskS(g, hp, r.hp(), r.per(), Integer.MAX_VALUE), riskS(g, g.getHealth() + (sit ? first : 0), r.hp() * w("recovery.one_fight_share", 0.5), r.per(), Integer.MAX_VALUE)); // (or half its hits in one fight, before any of it comes back: at 5 HP two of them, whatever he carries to eat; stage 2453)
    }
    /** The seconds his run kit's asks took and didn't get it (ClaudeLife.runAsked adds each up), while the last ask is within recover_drops' 10 min: what the tries showed prices the next one, so the kit is asked again from another source only while that still beats going as he is. */
    public static double kitLostS(ClaudeEntity g) { Integer a = g.attempts.counters.get("runAsk:gear_up run"); int now = g.getServer() == null ? g.tickCount : g.getServer().getTickCount();
        return a == null || now < a || now - a > 20 * 600 ? 0 : (g.attempts.counters.getOrDefault("runKitLost", 0) + Math.max(now - a, (int) (20 * w("recovery.run_dig_s", 180)))) / 20.0; } // (a try counts its time and never less than the dig's flat price: one that failed at once still makes the next dearer, so the asks end)
    /** What the run needs asked for and not got: on without it, or the pile waits (nobody near it, its clock stopped) while the plan's other work goes first: priced again, never the same ask in a circle and never the run given up for it. */
    public static boolean runWithout(ClaudeEntity g, RunKit kit, boolean say) {
        var o = choose(g, "recovery.without", "health " + (int) g.getHealth() + ", " + String.join(" and ", com.claudemod.director.ClaudeLife.stepNames(kit.first())) + " asked for and not got", say, java.util.List.of(Option.of("on without", kit.goS(), "as he is"), Option.of("the pile keeps", w("recovery.keeps_s", 150), "other work first")));
        return o != null && o.name().equals("on without");
    }
    /**
     * The run back to his pile, its needs from the run itself (the user 11-05: "all you need to run to get your stuff back is a pick
     * and some blocks, and maybe some food, sometimes not even any of those. It all depends on the context"; "most times I'll run
     * in there without gearing up again"). A pick, any pick, only if the way digs (the Nether, or a pile under the ground): the rock
     * gives the blocks for a bridge or cover. Food priced for the whole run (runTrip) against going as he is. No sword,
     * armor or full kit: what fell is what he's going for (a pile with his iron kit in it is the kit). Was: a sword, a non-wooden
     * pick, 4 meals and 32 blocks in the Nether, else gear_up's full iron kit first (World 17 20:41: all his iron was in the pile).
     */
    public static RunKit runKit(ClaudeEntity g, ServerLevel level, DeathLog.Death dn) {
        boolean nether = dn.dim.contains("nether"), digs = nether || dn.at.getY() < w("recovery.digs_below_y", 50);
        boolean pick = g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.PickaxeItem) > 0;
        int meals = com.claudemod.director.Kit.food(g), food = g.getFoodData().getFoodLevel(), cobble = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.COBBLESTONE) || x.is(net.minecraft.world.item.Items.COBBLED_DEEPSLATE) || x.is(net.minecraft.world.item.Items.BLACKSTONE));
        BlockPos from = g.blockPosition(); String fromName = "here";
        if (!dn.dim.equals(level.dimension().location().getPath())) { var p = portalBy(g, dn.dim, dn.at); if (p != null) { from = p.at; fromName = "his portal at " + p.where(); } }
        int runS = fromName.equals("here") && !dn.dim.equals(level.dimension().location().getPath()) ? -1 : (int) (Math.sqrt(from.distSqr(dn.at)) / sprint());
        java.util.List<Skills.Step> first = new java.util.ArrayList<>(); java.util.List<String> said = new java.util.ArrayList<>();
        String pk = com.claudemod.director.ClaudeLife.pilePick(g, level); boolean stock = !pk.equals("stone_pickaxe") || com.claudemod.director.ClaudeLife.haveFor(g, level, net.minecraft.world.item.Items.STONE_PICKAXE) > 0; // (the pick his stock makes, as the running clock's branch picks it: 9 diamonds in his chest and "a pick first" was a wooden one for a 33-block dig, stage 1872)
        if (digs && !pick) { first.add(stock ? new Skills.Step("obtain", pk, 1) : new Skills.Step("craft", cobble >= 3 ? "stone_pickaxe" : "wooden_pickaxe", 1)); said.add("a pick first" + (stock ? ", the " + pk.replace('_', ' ') + " his stock makes" : "") + " (the way digs: " + (nether ? "the Nether" : "under the ground") + "; the rock gives the blocks)"); }
        else said.add(digs ? "his pick does" : "no pick needed (an open way)");
        if (digs) { int blocks = g.inventory.count(com.claudemod.entity.nav.ActionPath::moveBlock), want = (int) w("recovery.run_blocks", 64), n = Math.max(0, want - blocks); /* (any block he puts down on the way, as his walker counts them: rehearsal s1-d7fd7f1d-1 07:01:39 counted only cobblestone-kinds, 52 of his 57; stage 2772) */ // ("a pick and some blocks", the user 11-05: the way's gaps floored and its fights walled from his pack, or from the rock where he meets them)
          if (n > 0) { double each = w("recovery.rock_block_s", 1.0), sp = sprint(), mineHere = n * each + caveS(g, g.blockPosition(), level.canSeeSky(g.blockPosition()) || level.getMaxLocalRawBrightness(g.blockPosition()) >= 8 ? 0 : n * each, 0), fetch = Double.MAX_VALUE; int inChests = 0; BlockPos ch = null;
            if (level.dimension() != net.minecraft.world.level.Level.NETHER) { for (var sp0 : ChestLedger.where(g, level, com.claudemod.entity.nav.ActionPath::moveBlock)) { inChests += sp0.count(); if (ch == null) { ch = sp0.pos(); fetch = 2 * sp0.dist() / sp + w("stash.store_s", 8); } } if (inChests < n) fetch = Double.MAX_VALUE; }
            double firstS = Math.min(fetch, mineHere), wayS = n * each + w("recovery.rock_walk_s", 10) + caveS(g, dn.at, n * each, 0); // (on the way: dug where the gap is, the way back to the rock and the stand in a dark cave among what's there; s1-2248 07:37:21, "64 across ahead takes 66, 0 on him: back to the rock 16 off for 37 first", five on him in it)
            var bk = choose(g, "recovery.run_blocks", n + " blocks short of " + want + " for the way's gaps and walls (" + blocks + " on him)", true, java.util.List.of(
                Option.of("blocks first", firstS, fetch <= mineHere ? "from his chests at " + ch.toShortString() + " (" + inChests + " there) ~" + Math.round(fetch) + " s" : "dug before he sets off ~" + Math.round(mineHere) + " s"),
                Option.of("the rock where he needs them", wayS, "dug at the gap, in the dark ~" + Math.round(wayS) + " s")));
            if (bk == null || bk.name().equals("blocks first")) { String[] st = com.claudemod.director.Procure.blocksStep(g, level, n).split(" "); if (st.length == 3) { first.add(new Skills.Step(st[0], st[1], Integer.parseInt(st[2]))); said.add(n + " blocks first (" + blocks + " on him; the way's gaps and walls, the rock in a dark cave dearer)"); } }
            else said.add("the rock gives the blocks (" + blocks + " on him)"); } }
        if (nether) { // piglins: a gold piece or the hits (the gold-piece rule: going without is a cost priced by the job; World 17 20:51, no gold, no armor, dead to piglins 20 -> 4 in 2 s on the run back)
            boolean gold = goldOn(g);
            if (!gold) {
                double there = (runS < 0 ? w("recovery.nether_run_s_unknown", 60) : runS) * 2, dmg = there * w("recovery.piglin_hits_per_s_no_gold", 0.05) * throughArmor(g, w("recovery.piglin_hit_hp", 7)); // (~a piglin hit every 20 s in the open Nether without gold, 7 HP: a player's rough odds; shortcut: the route's own biomes and the piglins Perception knows of, once travel() prices them)
                int goldHere = com.claudemod.director.ClaudeLife.haveFor(g, level, net.minecraft.world.item.Items.GOLD_INGOT); // (his pack and his chests)
                var gp = goldHere < 4 ? null : choose(g, "recovery.gold_piece", "", false, java.util.List.of(Option.of("golden boots first", w("recovery.gold_boots_craft_s", 15), ""), Option.of("straight there", hpS(g, 0, dmg, throughArmor(g, w("recovery.piglin_hit_hp", 7))), ""))); // (the boots' craft against the piglin hits priced as his time, hpS)
                if (gp != null && gp.name().equals("golden boots first")) { first.add(new Skills.Step("craft", "golden_boots", 1)); said.add("golden boots first (" + goldHere + " gold to hand: a craft): no gold piece, ~" + (int) dmg + " HP of piglin hits on the ~" + (int) there + " s there and back, ~" + (int) hpS(g, 0, dmg, throughArmor(g, w("recovery.piglin_hit_hp", 7))) + " s of his time at " + (int) g.getHealth() + " health (armor " + g.getArmorValue() + "), against the boots' ~" + (int) w("recovery.gold_boots_craft_s", 15) + " s"); }
                else said.add("no gold piece" + (goldHere >= 4 ? "" : " and none to hand") + ": ~" + (int) dmg + " HP of piglin hits on the ~" + (int) there + " s if he fights; straight there, no fights till he's in what fell (the user 11-05: \"avoiding combat altogether until you get suited with your pickups\")");
            } else said.add("a gold piece on him: the piglins let him be");
        }
        { // the fortress that killed him: its blazes and wither skeletons round the pile are priced too, never the piglins alone (live 00:39 11-08: in gold boots and a wooden sword, fireballed dead 85 short of it)
            Fort f = fortBy(g, level, dn);
            if (f != null) {
                BlockPos fort = f.at(); boolean sword = f.sword(); double hits = f.hits(), perHit = f.per();
                double expect = hits * perHit, keep = w("recovery.fortress_hp_keep", 6); // (what he'd take against what he has, keeping a margin to get out: 36 HP at 20 health read "he can take it" priced in seconds)
                if (expect > g.getHealth() - keep) { var rk = com.claudemod.director.Kit.runMissing(g, level); // (a run kit from his stores: a sword, a shield, iron on the bare slots; the whole Nether kit only when his stores make none of it and he has no armor at all. Live 02:19:57 12-06: "gear_up" was diamond pieces, hours, his kit in the pile; stage 1925)
                    if (!rk.isEmpty()) { // the run kit (a shield, a sword, the armor his chests make), priced against going as he is; never the whole cave kit, which is in the pile (World 21 death 4, live 23:01:48 12-14: "gear up first (his cave kit: his stores make no run kit ...)", gear_up strip-mined for 14 diamonds at night and he died in a cave at 23:45:55; stage 2406)
                        boolean kDigs = com.claudemod.director.Kit.runKitDigs(g, level, rk), kShield = rk.containsKey(net.minecraft.world.item.Items.SHIELD) || g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) || g.inventory.count(x -> x.is(net.minecraft.world.item.Items.SHIELD)) > 0, kSword = sword || rk.containsKey(net.minecraft.world.item.Items.DIAMOND_SWORD) || rk.containsKey(net.minecraft.world.item.Items.IRON_SWORD) || rk.containsKey(net.minecraft.world.item.Items.STONE_SWORD);
                        double perK = throughArmor(g, w("recovery.fortress_hit_hp", 6)) + (kShield || g.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) ? 0 : w("recovery.fortress_burn_hp", 3)), hitsK = w("recovery.fortress_hits", 4) * (kSword ? 1 : w("recovery.fortress_no_sword_x", 1.5)); // shortcut: the kit's armor pieces not in its hits, only its shield and sword; count them if a run kit of armor alone is turned down
                        double lostS = kitLostS(g), kitS = w("recovery.run_kit_s", 30) + (kDigs ? w("recovery.run_dig_s", 180) : 0) + lostS; /* (asked before and not got: what those tries took on top, the next one is no quicker; stage 2506) */ boolean shNow = g.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) || g.inventory.count(x -> x.is(net.minecraft.world.item.Items.SHIELD)) > 0; double shX = w("recovery.fortress_shield_x", 0.5); /* (the share of hits a shield lets through, by his own hit record: zombies 0.29, spiders 0.5, phantoms 0.47, skeletons' arrows 0.91 of the bare rate, live World 21 12-14; with no shield priced, a kit of a shield alone read as dear as going naked, both deaths: stage 1066) */ String kd = com.claudemod.director.Kit.describe(rk) + (kDigs ? ", a short dig for it" : ", from his stores") + (lostS > 0 ? " (" + (int) lostS + " s on it already and not got: that on top)" : "");
                        var rc = choose(g, "recovery.run_kit", "his pile by the fortress at " + fort.toShortString() + ", " + (int) g.getHealth() + " health, armor " + g.getArmorValue(), false, java.util.List.of(
                            Option.of("the run kit first", kitS + hpS(g, 0, hitsK * perK * (kShield ? shX : 1), perK), kd + ", then ~" + (int) (hitsK * perK * (kShield ? shX : 1)) + " HP there"),
                            Option.of("straight there", hpS(g, 0, expect * (shNow ? shX : 1), perHit), "~" + (int) (expect * (shNow ? shX : 1)) + " HP there as he is")));
                        if (rc == null || rc.name().equals("the run kit first")) { first.add(new Skills.Step("gear_up", "run", 1)); said.add("a run kit first (" + kd + "): the pile is by the fortress at " + fort.toShortString() + " (blazes and wither skeletons): ~" + (int) (hits * perHit) + " HP of their hits and fire in armor " + g.getArmorValue() + (sword ? "" : " with no real sword") + ", " + (int) g.getHealth() + " health"); }
                        else said.add("the fortress at " + fort.toShortString() + " by the pile: ~" + (int) (hits * perHit) + " HP of its mobs' hits and their fire in armor " + g.getArmorValue() + ", the run kit (" + kd + ") dearer than that: on with what he has"); }
                    else said.add("the fortress at " + fort.toShortString() + " by the pile: ~" + (int) (hits * perHit) + " HP of its mobs' hits and their fire in armor " + g.getArmorValue() + ", nothing more a run kit makes for it (" + com.claudemod.director.Kit.runSkipped + "), and the cave kit is in the pile: on with what he has"); }
                else said.add("the fortress at " + fort.toShortString() + " by the pile: ~" + (int) (hits * perHit) + " HP of its mobs' hits and their fire in armor " + g.getArmorValue() + ", he can take it");
            }
        }
        RunTrip trip = runTrip(g, level, dn); double carried = com.claudemod.director.Kit.carried(g), onAll = food + g.getFoodData().getSaturationLevel() + carried, on = runOn(g); boolean inN = dn.dim.equals("the_nether"); double nfGo = inN ? com.claudemod.director.Kit.netherFoodS(g, trip.need() - on, trip.walkS()) : 0, goS = runS(g, trip, on, false) + nfGo, sitS = runS(g, trip, onAll, true); // (nfGo: a pile in the Nether, what his kit's short of the run is food got there after, at the Nether food's own price (Kit.netherFoodS): the trip isn't done till the kit's on him, or that's priced; the coordinator 12-17) // (on: his kit toward the run, what's in him over 18 not counted: he eats the moment he's under full, so what the run burns comes off his pack; 3 fish got and eaten on the way, "44 on him" against 47 read "on as he is" with 1 meal, rehearsal s1-2812 15:33:18; stage 2600. Shut in, what's in him heals too: onAll) // what the whole run takes out of him, against what's in him and on him: got here, where he's asked, or gone without
        String needs = String.format("%.0f food points toward it (%.0f on him, hunger %d, %d meal(s)), the run takes %.0f (%s)", on, carried, food, meals, trip.need(), trip.said());
        { boolean enough = on >= trip.need(), heals = onAll - trip.pts() > 18 + healPts(1) && g.getHealth() <= g.getMaxHealth() - 1; long tod = level.getDayTime() % 24000; String no = null; Skills.Step get = null; double fs = Double.NaN, getS = 0, lostS = 0, triedS = 0;
            if (!enough) {
                BlockPos up = level.dimensionType().hasCeiling() ? g.blockPosition() : level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, g.blockPosition());
                String noRun = com.claudemod.director.ClaudeLife.runFoodNo(g, level); no = noRun != null ? noRun : com.claudemod.director.ClaudeLife.bodysOwn(() -> com.claudemod.director.ClaudeLife.nightOutsideNo(g, level, up, w("recovery.food_out_s", 60))); // (the night is no "nothing to get it from": the kit's pick prices its wait for first light (Kit.nightHoldS), and food first rides on that price; "food first out (nothing to get it from now)" at night sent him in with 2 meals, then 0, s1-9d0a716c-1 16:55:01, dead to a hoglin with no regen at 17:13:27; stage 2786)
                var rf = noRun != null ? null : com.claudemod.director.Kit.foodAsk(g); Double f0 = rf == null ? null : com.claudemod.director.Kit.foodPickS.get(g.getUUID());
                if (f0 != null && !f0.isNaN()) { fs = f0; lostS = com.claudemod.director.ClaudeLife.runFoodLostS(g); triedS = com.claudemod.director.ClaudeLife.runFoodTriedS(g); double fed = on + rf.count() * com.claudemod.director.Kit.pts(rf.item()); getS = fs + lostS + triedS + Math.min(runS(g, trip, fed, false), runS(g, trip, fed, true)) + (inN ? com.claudemod.director.Kit.netherFoodS(g, trip.need() - fed, trip.walkS()) : 0); get = new Skills.Step("obtain", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(rf.item()).getPath(), rf.count()); } }
            String held = !enough && get == null && com.claudemod.director.ClaudeLife.runFoodNo(g, level) == null ? com.claudemod.director.Kit.heldForLight(g) : null; double heldS = held == null ? Double.NaN : com.claudemod.director.Kit.foodPickS.getOrDefault(g.getUUID(), Double.NaN), getHeldS = Double.isNaN(heldS) ? Double.NaN : heldS + Math.min(runS(g, trip, trip.need(), false), runS(g, trip, trip.need(), true)); // (the kit's pick held till first light, its wait in its price: food first is that pick at first light, never "nothing to get it from"; s1-9d0a716c-1 16:55:01, stage 2787)
            boolean light = !enough && get == null && !com.claudemod.director.ClaudeLife.dayHere(level) && tod < 23460 && !fitForNight(g); // (hurt, nothing on him and none to be had in the dark: he's shut in till it is; fit, the shelter step itself turns him away)
            var fp = choose(g, "recovery.run_food", needs + ", health " + (int) g.getHealth(), !enough || sitS < goS, java.util.List.of(
                get == null && !Double.isNaN(getHeldS) ? Option.of("food first", getHeldS, held + " at first light ~" + Math.round(heldS) + " s, its wait in it, then the run fed") : get != null ? Option.of("food first", getS, get.count() + " " + get.target() + " ~" + Math.round(fs) + " s" + (lostS > 0 ? ", ~" + Math.round(lostS) + " s on top for the stall that threw the last try at it out" : "") + (triedS > 0 ? ", ~" + Math.round(triedS) + " s on top: what his last tries at it took and came to nothing" : "") + ", then the hits heal") : Option.out("food first", enough ? "what's on him does" : no != null ? no : "nothing to get it from now"), Option.of("on as he is", goS, "what heals on that" + (nfGo > 0 ? ", then ~" + Math.round(trip.need() - on) + " food points got in the Nether ~" + Math.round(nfGo) + " s" : "")),
                heals ? Option.of("shut in and heal first", sitS, "health back on what's in him and on him, then the run") : Option.out("shut in and heal first", g.getHealth() > g.getMaxHealth() - 1 ? "nothing to heal" : "nothing to heal on"),
                light ? Option.of("shut in till first light", (23460 - tod) / 20.0 + w("recovery.food_light_s", 120) + runS(g, trip, trip.need(), true), "then food, then the run") : Option.out("shut in till first light", enough || get != null ? "food's no matter of the light" : fitForNight(g) ? "fit enough for the dark" : "it's day")));
            String pick1 = fp == null ? "on as he is" : fp.name();
            if (pick1.equals("food first") && get == null) { first.add(new Skills.Step("shelter", "light", 1)); said.add("food first at first light (" + needs + "; the kit's " + held + " ~" + Math.round(heldS) + " s with its wait): under cover till then, the food asked at dawn"); }
            else if (pick1.equals("food first")) { final String raw = get.target(); first.add(new Skills.Step("obtain", raw, get.count() + g.inventory.count(x -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(x.getItem()).getPath().equals(raw)))); said.add("food first (" + needs + "; ~" + Math.round(fs) + " s to get " + get.count() + " more" + (triedS > 0 ? ", ~" + Math.round(triedS) + " s on top for his last tries at it that came to nothing" : "") + ")"); }
            else if (pick1.startsWith("shut in")) { first.add(new Skills.Step("shelter", pick1.endsWith("heal first") ? "heal" : "light", 1)); said.add(pick1 + " (health " + (int) g.getHealth() + ", " + needs + (no != null ? "; no food now: " + no : "") + ")"); }
            else said.add(enough ? "food does: " + needs : "on without more food (" + needs + (get == null ? "; none to be had now: " + (no != null ? no : "nothing to get it from") : "; ~" + Math.round(fs) + " s for more is dearer than what it heals") + ")");
        }
        said.add("no sword, armor or kit: they're in what fell (" + (dn.what.length() > 80 ? dn.what.substring(0, 80) + "..." : dn.what) + ")");
        return new RunKit(first, "the run to his pile in " + dn.dim + " at " + dn.at.toShortString() + (runS >= 0 ? " (~" + runS + " s straight from " + fromName + "; the way itself is priced there)" : "") + ": " + String.join("; ", said), goS + (digs && !pick ? w("recovery.no_pick_s", 120) : 0));
    }

    /** His drops to fetch and, when he grabs and runs, where to run to (null: a plain pickup, then he carries on). */
    public record Grab(java.util.List<net.minecraft.world.entity.item.ItemEntity> fetch, BlockPos runTo, String why) {}
    /**
     * At his pile (the user 11-05: "if it's safe he can just pick it up, if he senses danger or his health is low he should grab
     * and run ... It should be weighed"): the valuables first always (DeathLog.worthTrip); the rest priced. The seconds the junk
     * would keep him there (~1.5 a stack) cost the hits he'd expect in them (the hostiles he knows of, the open night, his armor,
     * as walkS) at 10 s an HP he can win back by eating, 30 s one he can't; against the junk's worth (dropsWorth, ~1 s a point).
     * Staying dearer, or past half his health: grab the valuables and run for the nearest safety (his portal in the Nether; his
     * bed, his house's bed or his lit mine at home). The pickup itself resets their clock; a death on the way out leaves a fresh
     * pile nearer safety, so the run is worth taking more often than the fight.
     */
    public static Grab grabAndRun(ClaudeEntity g, ServerLevel level, BlockPos spot, java.util.List<net.minecraft.world.entity.item.ItemEntity> drops) {
        java.util.List<net.minecraft.world.entity.item.ItemEntity> val = new java.util.ArrayList<>(), junk = new java.util.ArrayList<>();
        for (var d : drops) { String id0 = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(d.getItem().getItem()).getPath(); (DeathLog.worthTrip(id0) || id0.equals("bucket") || id0.endsWith("_bucket") && !id0.endsWith("fish_bucket") || id0.equals("flint_and_steel") ? val : junk).add(d); } // (his buckets and his flint and steel with the gear: a portal's lighting and a bucket's water are the run's, World 21 12-15; stage 2408)
        java.util.List<net.minecraft.world.entity.item.ItemEntity> all = new java.util.ArrayList<>(val); all.addAll(junk);
        if (val.isEmpty() || junk.isEmpty()) return new Grab(all, null, "");
        int hostiles = 0; for (var m : Perception.known(g, net.minecraft.world.entity.monster.Monster.class, g.getBoundingBox().inflate(32).minmax(new net.minecraft.world.phys.AABB(spot).inflate(16)), x -> x.isAlive())) hostiles++;
        long tod = level.getDayTime() % 24000; boolean night = !level.dimensionType().hasFixedTime() && (level.isThundering() || tod >= (level.isRaining() ? 12969 : 13188) && tod <= 23460) && level.canSeeSky(spot.above());
        double tJunk = w("recovery.s_per_junk_stack", 1.5) * junk.size();
        double dmg = throughArmor(g, hitHp()) * (w("danger.hits_per_s_per_hostile", 0.15) * hostiles + (night ? w("danger.hits_per_s_open_night", 0.05) : 0)) * tJunk;
        double stay = hpS(g, dmg), worth = com.claudemod.director.ClaudeLife.dropsWorth(junk) * w("recovery.s_per_worth_point", 1);
        if (stay <= worth) return new Grab(all, null, "a plain pickup: the " + junk.size() + " other stack(s) worth ~" + (int) worth + " s, the ~" + (int) tJunk + " s on them ~" + (int) stay + " s of hits (" + hostiles + " hostile(s) known" + (night ? ", the open night" : "") + ")");
        BlockPos to = null; String toName = null; double bd = Double.MAX_VALUE;
        var nx = TripPlan.nextAfter(g, PortalMap.dim(level), spot); /* (his trip plan has another pile after this one: the run off it is that stop's, recover_drops for it next (nextPileNext), never a second walk to his portal queued ahead of it. Rehearsal s1-d7fd7f1d-1 07:11:02: "the 8 valuable stack(s), then straight for his portal at 58, 35, -34" with C next on the plan; out of B at 07:12:04 he walked north-east for the portal, blazes, and C's pick and bow despawned at 07:15; stage 2771) */
        if (nx != null) toName = "on to his next pile at " + nx.at().toShortString() + ", the trip plan's next stop";
        else if (level.dimension() == net.minecraft.world.level.Level.NETHER) { for (var p : PortalMap.net(g).portals) if (PortalMap.NETHER.equals(p.dim) && "lit".equals(p.state) && p.at.distSqr(spot) < bd) { bd = p.at.distSqr(spot); to = p.at; toName = "his portal at " + p.where(); } }
        else {
            for (BlockPos b : g.myStations) if (level.isLoaded(b) && level.getBlockState(b).is(net.minecraft.tags.BlockTags.BEDS) && b.distSqr(spot) < bd && com.claudemod.director.ClaudeLife.bedNoGo(g, level, b) == null) { bd = b.distSqr(spot); to = b; toName = "his bed at " + b.toShortString(); }
            if (g.house != null && g.house.shellStands(level) && g.house.bedHead().distSqr(spot) < bd) { bd = g.house.bedHead().distSqr(spot); to = g.house.bedHead(); toName = "his house"; }
            if (g.blueprint != null && !g.blueprint.isEmpty() && g.blueprint.entrance.distSqr(spot) < bd) { bd = g.blueprint.entrance.distSqr(spot); to = g.blueprint.entrance; toName = "his mine's door"; }
        }
        String why = "grab and run: the " + junk.size() + " other stack(s) worth ~" + (int) worth + " s against ~" + (int) stay + " s of hits in the ~" + (int) tJunk + " s on them (" + hostiles + " hostile(s) known" + (night ? ", the open night" : "") + ", health " + (int) g.getHealth() + ", armor " + g.getArmorValue() + "): the " + val.size() + " valuable stack(s), then " + (nx != null ? toName : to == null ? "away (no safe spot of his known)" : "straight for " + toName);
        return new Grab(val, to, why);
    }

    /** A walk to goal was refused by every way his walker has (why). True if he took one of his other ways (queued); false: the caller's skip stands. */
    public static boolean walkRefused(ClaudeEntity g, ServerLevel level, BlockPos goal, double within, String why) {
        var mine = took.computeIfAbsent(g.getUUID(), k -> new java.util.HashMap<>());
        if (mine.size() > 64) mine.clear();
        double d = Math.sqrt(g.blockPosition().distSqr(goal));
        Took before = mine.get(goal);
        boolean gained = before != null && d < before.fromDist() - w("decide.headway_blocks", 4); // (the last pick for this goal got him 4+ nearer: still a good pick)
        java.util.List<String> said = new java.util.ArrayList<>();
        String best = null; double bestS = Double.MAX_VALUE;
        boolean bores = FortressScout.bores(g, level);
        boolean beside = Math.abs(goal.getX() - g.getBlockX()) <= 1 && Math.abs(goal.getZ() - g.getBlockZ()) <= 1; // (a bore goes across, and is there once within 1 across: it climbs nothing in place. Live 02:08 11-11, review 020925-47: 2 under his highway's end, "bore ~1 s", ran from his cell back to it, 3 times; stage 1482)
        if (bores && beside) said.add("bore: out (he's beside it already: a bore goes across, never up in place)");
        else if (bores) {
            int n = Math.abs(goal.getX() - g.getBlockX()) + Math.abs(goal.getZ() - g.getBlockZ()) + Math.abs(goal.getY() - g.getBlockY());
            double s = FortressScout.BORE_S * n;
            boolean out = before != null && before.option().equals("bore") && !gained;
            said.add("bore straight there ~" + (int) s + " s (" + n + " blocks of line" + (out ? "; out: the last bore here got him no nearer" : "") + ")");
            if (!out && s < bestS) { best = "bore"; bestS = s; }
        } else { boolean pick = g.inventory.count(x -> x.getItem() instanceof net.minecraft.world.item.PickaxeItem) > 0; // the reason that holds, not both (D2D review 111514-93: "no pick or under 16" with a diamond pick on him)
            int fl = FortressScout.boreBlocks(g);
            said.add("bore: out (" + (level.dimension() != net.minecraft.world.level.Level.NETHER ? "only in the Nether" : !pick ? "no pick" : fl + " blocks to floor with, under 16") + ")"); }
        int up = goal.getY() - g.getBlockY(), mb = com.claudemod.entity.nav.ActionPath.moveBlocks(g); BlockPos[] towerAt = null; // a ledge above him: a tower beside it, as a player does (review 439, 16:02 11-08: 45 logs on him, a spot 6 up skipped "0 blocks to floor with", the tower never priced)
        if (up >= 2) { BlockPos[] sg = up + 2 <= mb ? com.claudemod.entity.goals.WorkGoal.towerSpot(g, level, goal, g.blockPosition()) : null;
            if (sg == null) said.add("tower: out (" + (up + 2 > mb ? mb + " blocks to put down, " + (up + 2) + " wanted" : "no open cell beside it to tower in") + ")");
            else { int hgt = sg[0].getY() - sg[1].getY(); double s = Math.sqrt(sg[1].distSqr(g.blockPosition())) / sprint() + hgt * w("move.tower_s", 0.6) + 1; boolean out = before != null && before.option().equals("tower") && !gained;
                said.add("tower " + hgt + " up beside it from " + sg[1].toShortString() + " ~" + (int) Math.ceil(s) + " s (" + mb + " blocks to put down" + (out ? "; out: the last tower here got him no nearer" : "") + ")");
                if (!out && s < bestS) { best = "tower"; bestS = s; towerAt = sg; } } }
        if (best == null) { best = "skip"; said.add("none of his own fits: the spot skipped as before"); } // (not priced against his own ways: a think still needs a way there after it)
        ClaudeMod.LOGGER.info("[Claude decide] the walk to {} ({} off) was refused ({}): {}: {} (Decide.walkRefused)", goal.toShortString(), (int) d, why, String.join("; ", said), best);
        mine.put(goal.immutable(), new Took(best, d));
        if (best.equals("tower")) {
            g.tasks.addFirst(new Task.GoTo(goal, within));
            g.tasks.addFirst(new Task.Pillar(towerAt[0].getY() - towerAt[1].getY()));
            g.tasks.addFirst(new Task.GoTo(towerAt[1], 0.7));
            return true;
        }
        if (best.equals("bore")) {
            g.tasks.addFirst(new Task.GoTo(goal, within));
            g.tasks.addFirst(new Task.Bore(goal, goal.getY()));
            return true;
        }
        return false; // (none of his own: the skip stands; the planner gets it named on a conflict, the 3rd refusal: Watchdog.conflict)
    }
}
