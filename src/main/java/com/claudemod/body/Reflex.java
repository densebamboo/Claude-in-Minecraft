package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;

/**
 * What his body does by itself, faster than a mind can answer: each tick it changes the keys his move has pressed, and nothing else. It never ends a move, starts one, or picks what he does. It holds his feet only while
 * he burns, chokes or drowns, a creeper is about to go off with no shield up for it (one he's fighting: as long as there's time, it goes out at 7 blocks), or he'd stand in the sight of one that shoots, no shield up for that either; a dig of his waits while he hits back.
 */
public final class Reflex {
    static final Act STANCE = new Act("stance", "Say beforehand how your body acts by itself while your hands and feet are at something. It holds till you say otherwise; what you leave out stays as it is. Your answer is how it stands now.",
        "{\"type\":\"object\",\"properties\":{\"hit_back\":{\"type\":\"boolean\",\"description\":\"strike what's hostile and after you, or after the one you're with, once it's in your reach (what only fights back, a guard, a golem, a wolf: your body strikes that only on your `fight`). Your feet stay with your order. With none running, go up to it and fight it off, one that shoots at you with no shield up too\"},\"shield\":{\"type\":\"string\",\"enum\":[\"shots\",\"always\",\"off\"],\"description\":\"shots: up for what's about to land. always: up as long as something is on you within reach\"},\"eat\":{\"type\":\"boolean\",\"description\":\"eat when you're hungry and it's quiet; what's better cooked only at 6 food or less, or hurt with nothing else that lets you heal\"},\"back_off_below\":{\"type\":\"number\",\"description\":\"under that much health (of 20) your feet take you away from what's after you; 0: never; as long as you've said nothing: when the next blows could kill you\"},\"spare\":{\"type\":\"array\",\"items\":{\"type\":\"string\"},\"description\":\"things you don't dig with, nor set for a step or a bridge on your way, whatever you're at, as long as something else on you does it too (`hands_off` on an order: not even then); []: none. `with` on `dig` goes before it\"}}}",
        (m, in) -> says(m.g, in));
    private static String says(ClaudeEntity g, com.google.gson.JsonObject in) { Reflex r = Body.of(g).reflex; if (in.has("hit_back")) r.hitBack = in.get("hit_back").getAsBoolean(); if (in.has("eat")) r.eats = in.get("eat").getAsBoolean(); if (in.has("back_off_below")) r.below = in.get("back_off_below").getAsFloat(); if (in.has("shield")) { String s = in.get("shield").getAsString(); r.blocks = !s.equals("off"); r.guarded = s.equals("always"); } if (in.has("spare")) r.spare = in.getAsJsonArray("spare");
            return "You hit back: " + (r.hitBack ? "yes" : "no") + ". Shield: " + (r.guarded ? "always" : r.blocks ? "shots" : "off") + ". Eating by yourself: " + (r.eats ? "yes" : "no") + ". Spared when you dig, and for steps on your way: " + (r.spare.isEmpty() ? "nothing" : r.spare.asList().stream().map(e -> e.getAsString() + (g.getInventory().hasAnyMatching(t -> Dig.named(t, e.getAsString())) ? "" : " (none on you)")).collect(java.util.stream.Collectors.joining(", "))) + ". Backing off: " + (r.below > 0 ? "under " + Math.round(r.below) + " health" : r.below == 0 ? "never" : "when the next blows could kill you (you've said nothing on it)") + "." + r.foes().stream().filter(m -> !(m instanceof Creeper)).max(java.util.Comparator.comparingDouble(r::hurts)).filter(m -> r.late(m)).map(m -> " You know of a " + m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + r.takes(m) + ".").orElse(""); }
    /** Seconds till all that are after him are dead by his hand. */
    private double killing() { return onHim(16).stream().mapToDouble(m -> m.getMaxHealth() / dps(p, p.getInventory().getItem(weapon(p, m)), m)).sum(); }
    /** He'd back off only when one hit more of its kills him. (Death 58: `back_off_below` 8 against a wither skeleton, nothing on.) */
    private boolean late(Mob m) { return below > 0 && hurts(m) >= below; }
    private String takes(Mob m) { return m instanceof Creeper ? "" : ", one hit of its takes " + Math.round(hurts(m) + (shield() ? burns(m) : 0)) + (burns(m) > 0 ? " with its fire" : "") + (late(m) ? ": backing off under " + Math.round(below) + " is too late for that" : ""); }
    /** His word as it's saved with him, in the tool's own terms: it holds over a death and a new start. */
    public static String word(ClaudeEntity g) { Reflex r = Body.of(g).reflex; return "{\"hit_back\":" + r.hitBack + ",\"eat\":" + r.eats + ",\"back_off_below\":" + r.below + ",\"shield\":\"" + (r.guarded ? "always" : r.blocks ? "shots" : "off") + "\",\"spare\":" + r.spare + "}"; }
    public static void word(ClaudeEntity g, String was) { says(g, com.google.gson.JsonParser.parseString(was).getAsJsonObject()); }

    /** A shield blocks from its fifth tick up (vanilla); one more for the tick it's asked for. */
    private static final int WARM = 6;
    /** That long with nothing on him, and what comes next is news again. */
    private static final int QUIET = 100;

    /** His word in advance (`stance`). Without one: he hits back what comes in his reach, blocks what's about to land, eats when it's quiet, and never backs off. guarded: the shield up as long as something is in his reach. */
    boolean hitBack = true, eats = true, blocks = true, guarded; float below = -1;
    /** What he digs with only where nothing else on him gets the block, by name. */
    com.google.gson.JsonArray spare = new com.google.gson.JsonArray(); boolean spares(ItemStack t) { return spare.asList().stream().anyMatch(e -> Dig.named(t, e.getAsString())); }
    /** The one he has drawn for before it was in his reach, and till when it may take: once for each, or one that paces behind a fence would keep him from his dig for good. (Drawn as it was in reach, his sword was charged a tick after its bite; stage 3528) */
    private Mob comer; private int ready;
    /** At the pace it comes it's in his reach before what he strikes it with is charged. */
    private boolean soon(Mob m) { Vec3 eye = p.getEyePosition(); AABB b = m.getBoundingBox(); double off = Math.sqrt(b.distanceToSqr(eye)), was = Math.sqrt(b.move(m.xo - m.getX(), m.yo - m.getY(), m.zo - m.getZ()).distanceToSqr(eye)); return was > off && off - p.entityInteractionRange() < (was - off) * Keys.charge(p, weapon(p, m)); }
    /** Under that much health he backs off: what he said, or without a word of his all that can land on him in one round: a bow's twice (one more while he leaves), with his shield up all but the hardest. Once off, one blow more, or he'd turn round at the first heart. */
    float low() {
        if (below >= 0) return below; double all = 0, most = 0; for (Mob m : onHim(dies ? 20 : 16)) { if (m instanceof Creeper) continue; /* (from that one he runs once it's lit) */ double d = hurts(m); if (shoots(m) && !shield()) d *= 2; most = Math.max(most, d); if (m.distanceTo(p) < 4 || shoots(m)) all += d; }
        return (float) Math.min(p.getMaxHealth(), Math.max(most, shield() ? all - most : all) + (dies ? most : 0));
    }

    private final java.util.Set<UUID> torches = new java.util.HashSet<>();
    /** What its shot takes after the hit, whatever he wears, if it comes burning: 5 s alight, one a second, the first of them within the hit's own cooldown. (Death 4 at the spawner: he heard 2, and it was 6.) */
    private double burns(Mob m) { return shoots(m) && torches.contains(m.getUUID()) && !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) ? 4 : 0; }
    /** What one hit of its costs him, through what he wears; the fire too, unless his shield is there for it. */
    public double hurts(Mob m) { double d = m instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon ? 10 /* (her head; it's in no attribute of hers) */ : m instanceof Creeper c ? c.isPowered() ? 56 : 17 /* (its blast three blocks off, where it lights. By its attribute it was 2, and his way led him right past it, three times: speedrun 12-25, death 9, stage 3526) */ : shoots(m) ? 5 : m.getAttribute(Attributes.ATTACK_DAMAGE) == null || m.getAttributeValue(Attributes.ATTACK_DAMAGE) <= 0 ? com.claudemod.entity.life.Bestiary.blowHp(p, m.getType()) /* (one that rams has no number for it: "one hit of its takes 0", after twelve of 6 each; main, 12-29 22:36, a boss, stage 3341) */ : m.getAttributeValue(Attributes.ATTACK_DAMAGE); return net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(p, (float) d, p.damageSources().mobAttack(m), p.getArmorValue(), (float) p.getAttributeValue(Attributes.ARMOR_TOUGHNESS)) + (shield() ? 0 : burns(m)); }

    /** Whom his way leads him near: hostiles he knows of, each by what a hit of its costs him: the ticks to heal it (80 a point: FoodData), by how much of his health that is. */
    java.util.List<Way.Shy> shy(Vec3 to) { var all = new java.util.ArrayList<>(foes().stream().limit(8) /* shortcut: the nearest eight; at night on open ground he knows of thirty, and each step he looks at adds them up */.map(m -> { double d = hurts(m); Vec3 at = at(m), by = m instanceof EnderDragon e && e.getPhaseManager().getCurrentPhase().isSitting() ? neck(e) : null; return new Way.Shy(net.minecraft.world.phys.AABB.ofSize(by == null ? at : by, 0, 0, 0), shoots(m) ? 16 : m instanceof Creeper ? 3 /* (lights within that) */ : by != null ? 2.8 : 2, 80 * d * d / has()); }).toList()); all.addAll(rings(to)); return all; }
    /** A dragon sits by his way: round her, not through where her head comes round to him, or, if it ends by her, round her neck. (Priced as a foe's reach is, it cost next to nothing more from right beside her neck, and he stopped short of it for good; stage 3541.) None: he doesn't know of her, his way ends right under her neck, or he has heard of it and orders it all the same. (Her boxes as they lie, a block more, as they hurt: a ring round her neck's middle left its corner out, and that had him.) */
    java.util.List<Way.Shy> rings(Vec3 to) {
        var she = to == null || knew(nears) ? null : sits(); if (she == null || Perception.known(p, EnderDragon.class, e -> e == she).isEmpty()) return java.util.List.of();
        if (flat(she, to) > 9.5) return java.util.List.of(new Way.Shy(AABB.ofSize(new Vec3(she.getX(), Math.clamp(p.getY(), she.getY() - 4, she.getY() + 6), she.getZ()), 0, 0, 0), 9, Double.POSITIVE_INFINITY));
        double r = hers(she, to, 0.5) ? 1.4 : 1.8; return hers(she, to, 0.1) ? java.util.List.of() : java.util.stream.Stream.of(she.getSubEntities()[0], she.getSubEntities()[1]).map(q -> new Way.Shy(q.getBoundingBox().inflate(r, 1, r).expandTowards(0, -p.getBbHeight(), 0), -1, Double.POSITIVE_INFINITY)).toList(); // (1.8: that block, half his width, and half a block for a corner taken at a run; where his way ends that near to her, a hand)
    }
    /** Where a dragon that sits hurts whoever stands there, at the height of his feet: 2.8 round the middle of her neck, her head lies within that. Her own middle, over the fountain, is 5 off and harmless. (Speedrun 12-26, death 14: his way led right by her, stage 3541) */
    private Vec3 neck(EnderDragon e) { AABB b = e.getSubEntities()[1].getBoundingBox(); return new Vec3(b.getCenter().x, Math.clamp(p.getY(), b.minY - 1 - p.getBbHeight(), b.maxY + 1), b.getCenter().z); }
    private java.util.List<Mob> foes() { return Perception.known(p, Mob.class, m -> m.getTarget() == p || com.claudemod.director.MobCard.threat(m, p)); }
    float has() { return p.getHealth() + p.getAbsorptionAmount(); }
    /** Those on that way, when a hit of each together kills him, or one's throws him down there. on: where he goes on from the end of it, as far as he knows. One that'd throw him down: not once he was told of it and ordered it all the same. */
    java.util.List<Mob> kill(java.util.List<Way.Step> way, Vec3 on) {
        var by = foes().stream().filter(m -> {
            if (on != null) { Vec3 end = way.get(way.size() - 1).at(), go = on.subtract(end).normalize(); for (int n = 1; n <= Math.min(8, on.distanceTo(end)); n++) if (near(m, end.add(go.scale(n)))) return true; }
            return way.stream().anyMatch(s -> hits(m, s.at())); }).toList();
        if (by.stream().mapToDouble(this::hurts).sum() >= has()) return by; return by.stream().filter(m -> !braves(m) && way.stream().anyMatch(s -> downs(m, s.at()))).toList();
    }
    /** A hit of its would throw him down there. (Could it where he stands as it is, a step along that edge is no worse, and he set no block at a deck's end any more; a shot reaches all of that edge.) */
    boolean downs(Mob m, Vec3 v) { return hits(m, v) && tosses(m, v) && v.distanceTo(at(m)) < at(m).distanceTo(p.position()) - (!shoots(m) && tosses(m, p.position()) ? 2 : 0); }
    /** He was told of that one, and has given his word since: what he says then counts, for as long as he's at it, and five seconds more for the next. */
    private boolean braves(Mob m) { Body b = Body.of(p); int[] on = known.get(m); return dared(m) || word() && on != null && b.read > on[0] && b.read - on[1] < 100; }
    private boolean word() { Body b = Body.of(p); return b.move != null || p.tickCount - b.word <= 100; }
    /** He was told that a hit of that one throws him down, or kills him on his way, and has given his word since. (That it's on him isn't that: he said `place` six ticks after he heard of a hoglin, and stood at the end of his deck till it threw him off; stage 3297) */
    private boolean dared(Mob m) { Body b = Body.of(p); Integer told = deadly.get(m); return word() && told != null && b.read > told && b.read - told < 1200; }
    /** What his body does about that one he has been told: from when, and till when it was at it. */
    private final Map<Mob, int[]> known = new java.util.WeakHashMap<>();
    /** Nearer than he is now, and as near as it shoots, or as it comes up while he sees it, stops and turns. */
    private boolean near(Mob m, Vec3 v) { return v.distanceTo(at(m)) < Math.min(at(m).distanceTo(p.position()), shoots(m) ? 16 : 2 + 30 * Math.pow(m.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16); }
    private boolean hits(Mob m, Vec3 v) { return near(m, v) && sees(m, v); }
    boolean sees(Mob m, Vec3 v) { return Keys.open(p, eye(m), v.add(0, 1.62, 0)); }
    /** He's told of them now; false: he was already, of all of them. */
    boolean news(java.util.List<Mob> by) { boolean is = by.stream().anyMatch(m -> !deadly.containsKey(m) || p.tickCount - deadly.get(m) > 1200); for (Mob m : by) if (is) deadly.put(m, p.tickCount); return is; }
    /** When he last heard it of one of them. */
    int told(java.util.List<Mob> by) { return by.stream().mapToInt(deadly::get).max().orElseThrow(); }
    private final Map<Mob, Integer> deadly = new java.util.WeakHashMap<>();
    /** Where it stands, as far as he knows. */
    Vec3 at(Mob m) { return eye(m).subtract(0, m.getEyeHeight(), 0); }

    /** How many arrows of its reach him within that many ticks: the one it draws now, else one 60 after its last (on hard 40), else as soon as it can, and one more each round (RangedBowAttackGoal). What's in the air already lands whatever he does. */
    int arrows(Mob m, double ticks) {
        int each = p.level().getDifficulty() == net.minecraft.world.Difficulty.HARD ? 40 : 60, n = m.isUsingItem() || m instanceof Blaze ? next(m) : Math.max(20 + (int) (m.distanceTo(p) / 1.6), fired.getOrDefault(m.getUUID(), -999) + each - p.tickCount); return ticks < n ? 0 : 1 + (int) ((ticks - n) / each);
    }

    /** The next hit that can be seen coming: in how many ticks, from where (a shield has to face that), by whom, and the shot if it's in the air already. */
    record Blow(int in, Vec3 from, Mob by, Projectile shot) {}
    /** What he expects of that one, for a log: in how many ticks; -: nothing. */
    public String due(Mob m) { return all.stream().filter(b -> b.by == m).map(b -> "" + b.in).findFirst().orElse("-"); }

    private final ClaudeEntity p;
    private final java.util.List<Blow> all = new java.util.ArrayList<>(); // (what lands within a shield's lead)
    private final Map<UUID, Integer> lit = new HashMap<>(), struck = new HashMap<>(), near = new HashMap<>();
    private int last = -QUIET, stuck; private Object piece; private BlockPos poured; private int wet;
    private final java.util.Set<String> told = new java.util.HashSet<>(); // (what's on him and what he does about it, since it was last quiet)
    private final java.util.Set<Integer> shots = new java.util.HashSet<>(); // (seen once: he knows where it goes when it's out of his view)
    private Entity foe;
    /** Where he'll be from here in that many ticks, the way his move takes him. */
    private final Vec3[] path = new Vec3[WARM + 3], laden = new Vec3[WARM + 3]; { java.util.Arrays.fill(path, Vec3.ZERO); java.util.Arrays.fill(laden, Vec3.ZERO); } // (laden: the same keys, his shield up from now on)
    Blow coming;
    /** A step out of a shot's way, and till when. */
    private final java.util.List<Projectile> flying = new java.util.ArrayList<>(); /** The lit creeper or the roar he has to be away from: the soonest of those, whoever else strikes before it. (A zombie's blow was due first, and he stopped running from the creeper, five off it; stage 3542) */ private Blow fuse;
    /** With a bow drawn on him, near enough that a step once the arrow's in the air comes late. */
    private final java.util.List<Mob> drawn = new java.util.ArrayList<>();
    /** What his body does by itself this tick, and why; null: nothing. Whoever takes a key says it here: that's all his mind gets to hear of it (Body.own). */
    public String does;
    void because(String why) { if (does == null) does = why; else if (!does.contains(why)) does += "; " + why; }
    /** He has been told that already, as it began; his shield up and a swing beside it are no news. */
    boolean heard() { return does != null && told.stream().anyMatch(s -> s.contains(does.split(", your shield up|, a swing at")[0])); }

    Reflex(ClaudeEntity p) { this.p = p; }

    public void tick(Keys k) {
        bolts = keeps = false; acts(k); if (!bolts) floor(k); if (!keeps) run = null; else lost();
        if (k.use == InteractionHand.OFF_HAND && shield() && p.onGround() && !k.jump && !k.sneak && !bare(p.position().add(k.walk.multiply(1, 0, 1).normalize().scale(0.6))) /* (over it by his own key: his to do) */ && !lands(k.walk, false, false, 1, 99)) { k.sneak = true; because("you hold on to the edge: behind your shield your step is too slow to get you off it"); } // (what's left of a blow took him over it: his step off the rim was reckoned with his whole pace, with the shield up he had a fifth of it, and he slid into the lava; stage 3524)
        if (k.hit != null && !p.onGround() && p.isSprinting() && Keys.slows(Keys.part(p.getEyePosition(), k.hit)) && lands(k.walk, false, k.sprint) && !lands(k.walk, false, false, 0.6, 0)) k.hit = null; // (a blow at a sprint takes four tenths of his pace, Player.attack: in the middle of a leap he fell short by it)
        if (p.tickCount % 5 == 0 && !(Body.of(p).move instanceof Fight)) { warns(); crowd(); }
        if (p.isInWater() && (p.isUnderWater() || !p.onGround()) && k.walk.lengthSqr() < 1e-6 && !k.jump && !k.sneak && k.work == null && !k.rest && !Window.up(p)) { if (here == null) here = p.blockPosition(); if (p.isUnderWater()) Walk.hold(p, k, Vec3.atBottomCenterOf(here)); /* (where he let go, not where he glides to: up through a hole one wide, instead of against the ice beside it) */ k.jump = true; k.sneak = false; BlockPos lid = BlockPos.containing(p.getEyePosition()).above(); because(p.isUnderWater() && solid(lid) ? "you tread water, and the " + Way.name(p.level().getBlockState(lid)) + " over you keeps your head under" : "you tread water, your head over it"); } else here = null; // (nothing to do, or he's still finding the way: his head stays over the water)
    }
    /** What his order has lost to that: ticks without a turn, and where he was at the first of them. He hears it after 8 s, and each time it has doubled (death 28, the dragon run of 12-23: 95 s and 110 blocks away from the hole he was digging, and no word of it; stage 3120). */
    private Move order; private int lost; private Vec3 left; /** The cell he treads water in. */ private BlockPos here;
    private void lost() {
        Move his = Body.of(p).move; if (his != order) { order = his; lost = 0; } if (his == null) return; if (lost++ == 0) left = p.position();
        var j = com.claudemod.mind.Job.on(p); if (j == null || lost % 160 != 0 || Integer.bitCount(lost / 160) != 1) return;
        String on = onHim(20).stream().sorted(java.util.Comparator.comparingDouble(p::distanceToSqr)).limit(4).map(m -> Perception.about(p, m)).collect(java.util.stream.Collectors.joining(" and "));
        Body.tell(p, "Job " + j.id + " (" + j.what + ") got no turn for " + lost / 20 + " of its " + (p.tickCount - j.began) / 20 + " s: " + does + ". You're " + Math.round(p.position().distanceTo(left)) + " blocks from where that began, " + Fight.at(left) + "." + (on.isEmpty() ? "" : " On you: " + on + ".") + " It goes on when that's over, unless you stop it." + (dies || flees ? " Ordered again, it goes on at once." : ""), true);
    }
    /** He ordered that under his mark and with one on him already (a fight: under his mark): the later word counts, and the more exact one. What was in line before counts for nothing here. */
    /** What he has ordered since he heard of it goes ahead of his body, in lava, in fire and out of breath as with what's after him. */
    private boolean knew(int heard) { return heard > 0 && Body.of(p).move != null && Body.of(p).asked > heard && Body.of(p).read >= heard /* (said while the word on it was still on its way to him, it's no answer to it) */; }
    /** Since when he has heard of what he's in (0: nothing), and when he last was in it. */
    private int heard, calm;
    private boolean peril(Keys k) { BlockPos at = p.blockPosition(); return p.isInLava() || p.isInPowderSnow || p.isInWall() || burns(p.level(), p.getBoundingBox()) || comes(at) != null || comes(at.above()) != null || k.walk != null && comes(BlockPos.containing(p.position().add(k.walk.multiply(1, 0, 1).normalize()))) != null || Cloud.bad(p).stream().anyMatch(c -> Cloud.has(c, p.position(), 0.2)); }
    boolean dares(Move m) { return m != null && Body.of(p).asked > (m instanceof Fight ? well : clear); }
    private int well, clear;
    /** His feet are this one's now, not his move's: what doesn't get on meanwhile isn't blocked. */
    boolean holds() { return up || stuck > 0 || keeps || waits; }
    /** In a leap of his move's, and nothing has thrown him out of it. */
    private boolean leaps() { return flung == null && Body.of(p).leaps(); }
    /** Something is on him and his feet are at that: what he was doing waits. */
    public boolean fights() { return duel != null || backs || p.tickCount < held; }
    private boolean bolts, keeps, backs; private int held; // (held: what he was doing leads out of his cover, so it gets no turn till then)
    private Walk run; private Entity from; private double far; private int shut; // (bolts: from a blast, a burn a step is the cheaper one)
    /** Going at one that shoots; when it couldn't get to it, not again before that tick. */
    private Fight duel; private Mob rival; private int tired, idle; private boolean flees, dies; private final Map<UUID, Integer> fired = new HashMap<>();
    /** What can be seen of it: a bow, a crossbow, a trident in its hand, or it shot at him in the last ten seconds. */
    private static boolean lights(Mob m) { return m instanceof net.minecraft.world.entity.monster.Guardian b && b.hasActiveAttackTarget(); }
    boolean shoots(Mob m) { return bow(m) || m instanceof net.minecraft.world.entity.monster.RangedAttackMob && m.getMainHandItem().getItem() instanceof TridentItem || p.tickCount - fired.getOrDefault(m.getUUID(), -999) < 200; }
    /** This tick his body is at what would kill him before he can think: a fall, fire, no air. His own reflexes give way to that. */
    boolean saves;
    private void acts(Keys k) {
        saves = true; looks(); jolted(); coming = null; does = null; backs = false; eyes.clear();
        String feet = fall(k); if (peril(k)) calm = p.tickCount; else if (p.tickCount - calm > 20) heard = 0; if (feet == null && (p.isInLava() /* (no key of his way's takes him on in there: he burned 4 s, and it ended. Out first, then it goes on) */ || !knew(heard))) { feet = out(k); if (feet != null && heard == 0) heard = calm = p.tickCount; } if (feet == null) feet = clear(k); if (feet == null) feet = breath(k); /* (the fall first: a cloud under him took the bucket out of his hand 1.5 above the ground, 14 health) */ if (feet != null) { does = feet; if (!up) note(null, k); /* (a breath is no news) */ if (++stuck % 100 == 0) Body.tell(p, "Still at it after " + stuck / 20 + " s: " + feet + ". You're at " + Fight.at(p.position()) + ", " + Math.round(p.getHealth()) + " health.", true);
            if (k.use == null && shield() && blow(Vec3.ZERO) != null && fuse != null && fuse.by instanceof Creeper && fuse.in <= WARM) { guard(k, fuse.from); does += ", your shield goes up as a blow lands"; } // (death 7, 12-24: he came up for air into a lit creeper, and nobody looked at its fuse till his head was out; stage 3412)
            return; } stuck = 0;
        if (k.jump && p.onGround() && firm == null && flung == null /* (off his way by this very reflex, it's no leap of his: it went back up onto the rim, three times, till the hoglin was there; stage 3516) */ && bare(p.position())) return; // (his step is over the edge already: whatever is coming, now he has to leap; death 71's scene: he stepped aside from the shot, and down he went)
        Move his = Body.of(p).move; boolean walks = his instanceof Walk; if (p.getHealth() >= low()) well = p.tickCount; if (well == p.tickCount || nearest(20, m -> true) == null) clear = p.tickCount;
        Mob on = onHimInReach(); boolean dares = dares(his), closes = his != null && (his.stays() || (dares || on != null && braves(on)) && !walks && his.left(p) >= 0 && his.left(p) / 20 < killing()), stays = closes || dares && !walks && !(his instanceof Fight); /* (his feet: an order under his mark keeps those. His hands only when it's done before the ones on him are dead: a way out dug with bare hands, not six deepslate with a sword on him) */ dies = p.getHealth() < low() && (below >= 0 || !walks) && !dares && !stays; Mob hits = hitBack ? nearest(5, m -> Keys.hostile(m) && !vain(m) && Keys.reaches(p, m)) : null, dud = his == null ? nearest(20, m -> vain(m) && !braves(m)) : null, archer = nearest(flees ? 20 : 16, m -> shoots(m) && !braves(m)), close = hitBack && his == null && !p.isPassenger() ? nearest(4.5, m -> Keys.hostile(m) && !vain(m) && !(m instanceof Creeper) && !braves(m) && m.getAttribute(Attributes.ATTACK_DAMAGE) != null && p.sees(m) && (Keys.reaches(p, m) || Math.abs(m.getY() - p.getY()) < 1.5)) : null;
        boolean digs = k.work != null && k.on != null && k.on.equals(piece), clicks = k.work != null && !digs, bites = p.isUsingItem() && p.getUseItem().getFoodProperties(p) != null && p.getUseItemRemainingTicks() < 10; piece = k.on;
        if (closes && digs && k.on instanceof BlockPos dug && k.walk.lengthSqr() < 1e-6 && p.onGround()) { Vec3 to = Vec3.atBottomCenterOf(dug).subtract(p.position()).multiply(1, 0, 1); if (to.length() > 2.5 && Fight.floor(p, p.position().add(to.normalize().scale(0.5)))) k.walk = to.normalize(); } // (each blow throws him back: he steps up to it again, or it's out of his reach before it breaks; stage 3402)
        boolean fire = his == null && archer != null && !shield() && p.sees(archer); // (he'd stand there and be shot at)
        flees = his == null && archer != null && !shield() && (flees || p.tickCount < tired || archer.distanceTo(p) / 5.6 + killing() > 6); // (it shoots every 3 s, four or so each: with nothing to do he's better out of its sight after two)
        boolean leaves = dies || flees || dud != null; tight &= leaves; boolean hid = leaves && safe(p.position(), after(), 20, tight); if (!hid) held = 0;
        boolean off = leaves && !hid && p.tickCount >= shut; if (off || his == null || his != bides) bides = null; if (off) firm = null; else if (brink(k, his)) return; // (one at a time: backing off has his feet as long as there's a way off, then firm ground, then his order. At 8 health on the end of a bridge the two took them from each other for a second and a half, and he got two blocks: speedrun 12-25, death 3, stage 3540)
        if ((dies || flees) && p.tickCount < shut && archer != null && !shield() && p.sees(archer) && shuts(k, archer)) { duel = null; note(archer, k); return; } // (no way out of its sight: a block between them, and what's behind it goes on)
        if (duel != null) idle = Keys.reaches(p, rival) ? 0 : idle + 1;
        if (duel != null && (!hitBack || !rival.isAlive() || vain(rival) || braves(rival) || stays || his != null /* (an order of his has his feet) */ || !p.sees(rival) /* (his own `fight` goes and looks for it; his body's, never asked for, kept his order waiting 10 s for one he neither saw nor reached: speedrun 12-25, death 3, stage 3525) */ || rival.distanceTo(p) > 6 && (shield() || !shoots(rival)) || idle > 60 && !shoots(rival))) { duel = null; if (idle > 60) tired = p.tickCount + 100; }
        if (duel == null && his == null /* (going after somebody is his `fight`. His feet went from `pick_up`, `build` and `dig` 38 times in an evening, 125 s, so he switched hitting back off, and stood before the next ones without a blow: speedrun 12-25, deaths 3 and 7, stage 3528) */ && hitBack && !off && !bites) { Mob one = close != null ? close : fire && !flees && Keys.hostile(archer) ? archer : null; if (one != null && (p.tickCount >= tired || on == one)) { rival = one; idle = 0; duel = new Fight(p, "one", m -> m == rival, 1, null); } }
        if (bides != null && flung == null && !leaps() && !p.isInWater()) { Mob there = nearest(16, x -> !shoots(x) && x.distanceToSqr(brim) < 64 && !dared(x) && p.sees(x) && tosses(x, brim)); if (there == null) bides = null; else { keeps = true; k.walk = Vec3.ZERO; k.jump = false; does = "you stand on the firmer ground: back where you were a hit of its would throw you down. You go on once it can't get at you there"; if (on == null) note(there, k); } } // (he goes after nobody. He hears it once, then as for all that keeps his order waiting after 8 s, and his next word ends it; stage 3525)
        boolean fights = duel != null; if (fights) { does = shoots(rival) && !shield() ? "you go at it, it shoots and you have no shield up" : "you fight it off"; note(rival, k); Vec3 way = k.walk; boolean run = k.sprint; go(k, null); k.walk = Vec3.ZERO; k.jump = false; keeps = true; End e = duel.tick(p, k); if (leaps()) { k.walk = way; k.sprint = run; k.jump = false; } if (e != null) { duel = null; if (!e.ok()) tired = p.tickCount + 100; } }
        if (thrown(k)) { does = doomed && toss(k) ? "you throw a pearl at ground you can still reach" : "you steer for the ground, or you'd go over the edge"; return; }
        saves = false;
        foe = k.foe; Ghost z = new Ghost(p); z.face = k.look == null ? null : Keys.yaw(p, k.look); if (k.sneak) z.sneak(); Vec3 way = k.walk.horizontalDistanceSqr() < 1e-6 ? null : k.walk.multiply(1, 0, 1).normalize(); boolean rim = false; for (int t = 1; t < path.length; t++) { z.tick(way, k.jump && t == 1, k.sprint); path[t] = z.at.subtract(p.position()); rim |= z.ground && bare(z.at); }
        if (shield()) { Float face = z.face; z = new Ghost(p); z.face = face; if (k.sneak) z.sneak(); z.slow = 99; for (int t = 1; t < laden.length; t++) { z.tick(way, k.jump && t == 1, k.sprint); laden[t] = z.at.subtract(p.position()); } }
        Blow stay = blow(path[path.length - 1].multiply(1, 0, 1).scale(1.0 / (path.length - 1))); // (where his keys take him now, not where the last ones did: standing, he set off right into a shot that would have gone past him)
        Blow up = null; if (walks && p.onGround() && (stay == null ? rim && nearest(6, m -> true) != null : k.jump && falls(k, stay))) { var foot = path.clone(); var slow = laden.clone(); up = stay;
            if (up == null) { z = new Ghost(p); z.face = k.look == null ? null : Keys.yaw(p, k.look); for (int t = 1; t < path.length; t++) { z.tick(way, z.ground && bare(z.at), k.sprint); path[t] = z.at.subtract(p.position()); } up = blow(Vec3.ZERO); }
            if (up != null && (up.in > WARM || up.shot != null || !(up.by instanceof Mob m) || m instanceof Creeper || shoots(m))) up = null;
            if (up != null) { java.util.Arrays.fill(path, Vec3.ZERO); java.util.Arrays.fill(laden, Vec3.ZERO); stay = blow(Vec3.ZERO); if (stay != null) up = null; }
            if (up == null) { System.arraycopy(foot, 0, path, 0, path.length); System.arraycopy(slow, 0, laden, 0, laden.length); stay = blow(path[path.length - 1].multiply(1, 0, 1).scale(1.0 / (path.length - 1))); }
        } // (his leap takes him up to one that can't get at him down here: a hoglin two higher had him in mid-air. Only the leap waits, not his sword behind a shield; stage 3547)
        Blow blow = coming = stay;
        boolean home = false, roars = fuse != null && fuse.in <= 12 && roars(fuse.by); if (roars || fuse != null && fuse.by instanceof Creeper && (!shield() || fuse.in > WARM && (fuse.by == k.foe || (home = homes(fuse.by))))) if (!roars && !home && p.tickCount < shut && shuts(k, fuse.by)) { note(fuse.by, k); return; } else if (away(k, fuse.by, 7)) { bolts = true; if (!roars && fuse.by == k.foe) Fight.strike(p, k, k.foe); /* (it throws it back, or it's dead: he ran from one with 2 health, his sword charged and it in reach) */ does = "you run from it, it's about to " + (roars ? "roar" : home ? "go off, and what's built here would go with it" : "go off"); note(fuse.by, k); return; }
        if (hits != null) comer = null; else if (hitBack && his != null && !(his instanceof Fight)) { Mob m = nearest(8, x -> x != comer && Keys.hostile(x) && !vain(x) && !braves(x) /* (his word was for the dig: at the rim of his reach one had him change hands each tick; stage 3402) */ && soon(x) && p.sees(x)); if (m != null) { comer = m; ready = p.tickCount + (int) Math.ceil(Keys.charge(p, weapon(p, m))); } } Mob next = hits == null && p.tickCount < ready ? comer : null;
        boolean waits = k.work != null && (digs || clicks && !walks && !(his instanceof Fight)) && (hits != null || next != null) && !closes; if (waits) k.work = null; // (a click takes a tick; a dig has to wait: each swing throws the block half dug away. So does a wall he's building: a block a tick, and his sword was never charged; stage 3528)
        boolean shot = blow != null && blow.in <= WARM + 1, click = clicks && !waits && !fights;
        Mob after = hid ? null : dies ? nearest(20, m -> true) : flees ? archer : dud; if (after == null && far == 20) { if (p.onGround() || p.isInWater()) run = null; else if (run != null) after = (Mob) from; } /* (it gave up while he's in a jump: he ends that, or he comes down on an edge and slides over) */ backs = after != null && away(k, after, 20); if (backs) duel = null; /* (not before: each second he looked for a way off again, and for that tick his dig had the pickaxe in his hand, his sword's charge at nothing) */ if (backs) does = !dies && !flees ? "you get away from it: your blows do nothing to it" : !dies ? "you get out of its sight: it shoots, you have no shield up, and it would take you long to kill" : below >= 0 ? "you back off from it, as you said for under " + Math.round(below) + " health" : "you back off from it, or its next blows could kill you"; // (a skeleton follows and shoots over 16 to 18: at 16 he stood at the end of its range and was shot on)
        if (hid && !leaps() && (p.tickCount < held || way != null && !safe(p.position().add(path[path.length - 1]), after(), 20, tight))) { if (p.tickCount >= held) held = p.tickCount + 20; keeps = true; k.walk = Vec3.ZERO; k.jump = false; does = "you stay where it can't see you: what you were doing leads out of there"; note(dies ? nearest(24, m -> true) : flees ? archer : dud, k); }
        boolean stands = p.tickCount < shut; Projectile back = sentBack(); Vec3 send = back == null ? null : sendTo(back);
        if (send != null) { k.hit = back; k.look = send; k.exact = true; k.use = null; k.work = null; does = "you hit its shot back"; note(back.getOwner() instanceof Mob m ? m : null, k); return; }
        if (!drawn.isEmpty() && k.jump && !shield() && !stays && level(k)) k.jump = false; // (no leap for pace then: there's no step aside in the air, and each first arrow hit him in one)
        Vec3 down = p.position().add(laden[laden.length - 1]); boolean gap = (leaps() || !p.onGround()) /* (thrown a moment ago, it's no leap of his, and the next jump over the lava went with his shield up: death 67) */ && !Fight.ground(p, down) && !wet(down) && !wet(down.add(0, -1, 0)) /* (into water he can't come down short: two deep, and his shield never went up in it; death 7 of 12-24) */; // (where he comes down behind it: a step down beside an enderman counted as a gap, and he had it up a tick too late)
        Blow air = blow != null ? blow : up; boolean leap = air != null && p.onGround() && p.getDeltaMovement().y < 0.1 /* (thrown up already, his keys are all that brings him back: standing still for that tick, he came down a block short; stage 3518) */ && (air == up || falls(k, blow)); if (leap && level(k)) k.jump = leap = false; if (leap) { if (p.tickCount - edged > 20) edge = p.tickCount; edged = p.tickCount; if (p.tickCount - edge > 40 && hits == null /* (as long as his sword gets at it he has a use for the wait; stage 3547) */) { if (p.tickCount - edge == 41) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] two seconds at the edge with that leap and the {} never struck: he goes (Reflex.acts)", air.by == null ? "shot" : air.by.getType().toShortString()); leap = false; } } /* (longer than any of them takes between two blows. One that paces below the edge is about to strike each time it turns: he stood there for good, stage 3350) */ /* (a jump in a fight: only that goes, his feet stay at it; standing still for it on a deck, he was thrown off) */ if (leap) { keeps = true; k.walk = Vec3.ZERO; k.jump = false; k.sneak = air != up || p.getDeltaMovement().horizontalDistance() > 0.03 /* (crouched, his eyes are under the edge of its ledge, and his sword doesn't get at it) */; does = "you wait at the edge with that leap: what's coming would hit you in the air and throw you down"; }
        if (blow != null && !(flying.isEmpty() && drawn.isEmpty()) && (!shield() || p.getTicksUsingItem() + blow.in < 5 /* (up too late) */) && !stays) dodge(k, blow.in);
        if (!stays && !rams.isEmpty() && flying.isEmpty() && drawn.isEmpty() && !p.isPassenger() && aside(k, stands || his == null && k.walk.horizontalDistanceSqr() < 1e-6)) { keeps = true; does = "it hurts by running into you, and your body steps out of its way" + (line(rams.keySet().iterator().next()) ? ". So far it has only ever come along x or along z, never across" : ""); note(rams.keySet().iterator().next(), k); if (!backs && on == null) return; }
        if (backs && (!shot || !shield())) { if (hits != null && !(hits instanceof Creeper) && k.work == null) { k.slot = weapon(p, hits); if (Keys.left(p, hits, k.slot) <= 0) { k.look = Keys.aim(p, hits); k.exact = true; k.hit = hits; } } note(dies || !flees || archer == null ? after : archer, k); return; } // (a blow throws it back: that's getting off too) // (his shield is for what lands on his way too)
        if (on == null && !shot) {
            if (leap) note(air.by, k);
            Mob to = next != null ? next : stands && hitBack && after != null && Keys.hostile(after) ? after : null; if (to != null && (waits || k.slot < 0 && k.work == null) && !p.isUsingItem()) { k.slot = weapon(p, to); because("one is on its way to you, so you hold what you hit with"); } // (no way off: what he takes up has to charge, so it's in his hand before that one is in his reach)
            if (hid || p.tickCount - last > QUIET) meal(k); return; }
        Mob fused = hitBack ? nearest(5, m -> m instanceof Creeper && m != k.foe && Keys.reaches(p, m)) : null; /* (whoever is nearer: beside a zombie he let it come up to him, and it lit; stage 3542) */
        if (fused != null) { // (three blocks light it, and his sword reaches a little further: it comes to him, he doesn't walk into that)
            Vec3 to = fused.position().subtract(p.position()).multiply(1, 0, 1); if (to.length() < 3.3) away(k, fused, 3.5); else if (k.walk.dot(to) > 0) { keeps = true; k.walk = Vec3.ZERO; k.jump = false; }
        }
        does = (does != null ? does : keeps ? "you keep out of the three blocks that light it" : stands ? "there's no way off from it on foot, so you stand" : waits ? "your " + (digs ? "dig" : "building") + " waits till that's over" : stays ? "you stay at what you're doing" : "you go on") + (shield() ? ", your shield goes up as a blow lands" : !blocks && p.getOffhandItem().canPerformAction(ItemAbilities.SHIELD_BLOCK) ? ", your shield stays down: you have it off" : "") + (hitBack && on != null && vain(on) ? ", no blow at it: yours do nothing to it" : hitBack && on != null && hits == null ? ", no blow at it: it's no hostile kind, your body strikes it only on your `fight`" : hitBack && !(closes && digs) /* (each tick of a dig takes the charge of what's in his hand) */ ? ", a swing at what's in your reach" : !hitBack && on != null ? ", no blow at it: you have hitting back off" : "");
        note(fights ? rival : on != null ? on : blow.by, k); if (click && !(shot && shield() && (!(blow.by instanceof Mob m) || m.isWithinMeleeAttackRange(p) || m.distanceToSqr(m.xo, m.yo, m.zo) > 1e-4 || rim(m)))) return; // (a block set down waits for a blow, not the other way round; one that only stands near is no reason to)
        if (bites) return; // (the last ones)
        Mob b = blow == null || blow.in > WARM + 2 ? null : blow.by; boolean using = p.isUsingItem();
        if (b != null && (hitBack && Keys.hostile(b) && !vain(b) || b == k.foe) && swings(b) && !under(b) && (b.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) < 0.5 || !using && blow.in < 5) && Keys.left(p, b) <= 0 && Keys.reaches(p, b) && all.stream().allMatch(x -> x.by == b || likely(x) > WARM /* (his shield is up again by then) */) && (!using || (all.size() > 1 ? likely(blow) : blow.in) > (b == k.foe && !shoots(b) && !b.isWithinMeleeAttackRange(p) ? 1 : 3))) { k.use = null; if (!closes) k.slot = weapon(p, b); k.look = Keys.aim(p, b); k.exact = true; k.hit = blow.in > 1 && Keys.left(p, b, k.slot) > 0 ? null /* (the better sword now, the blow with it the next tick; stages 3514, 3515) */ : b; k.work = null; return; } // (his own hit is there first and throws it back: before a shield, and before one that would be up too late; behind his shield he has to let go of that first, a tick, and one that's at him, or that he walks on into, takes one or two more to fly out of its reach)
        if (blow != null && shield() && !k.lowers && !gap /* (over a gap it leaves him a fifth of his steering, and he comes down short) */ && (blow.in <= WARM || using && p.getUsedItemHand() == InteractionHand.OFF_HAND && blow.in <= WARM + 2)) { Vec3 eye = p.getEyePosition(), mid = Vec3.ZERO; java.util.List<Vec3> now = all.stream().filter(x -> x.in <= blow.in + 1).map(x -> x.from.subtract(eye).multiply(1, 0, 1).normalize()).toList(); for (Vec3 x : now) mid = mid.add(x); Vec3 half = mid; guard(k, now.stream().anyMatch(x -> x.dot(half) < 1e-3) ? blow.from : eye.add(mid.normalize().scale(4))); return; } // (it takes what comes from the half in front of him: between two that land together, both)
        if (k.use == InteractionHand.OFF_HAND) k.use = null;
        if (k.hit == null && k.use == null && hits != null && hits != k.foe && !under(hits) && !(closes && k.slot >= 0)) { k.slot = weapon(p, hits); k.work = null; /* (or his sword clicks where his block was to go, and he hears the game wouldn't let him; stage 3297) */ k.look = Keys.aim(p, hits); k.exact = true; if (Keys.left(p, hits, k.slot) <= 0) k.hit = hits; }
        if (k.hit == null && k.use == null && guarded && !k.lowers && on != null && shield()) guard(k, on.getEyePosition());
    }
    /** How open it is round there: two for each of eight ways with a drop right beside it, one for a drop a block on; 0: no blow throws him down. */
    int open(BlockPos c) { int all = 0; for (int dx = -1; dx < 2; dx++) for (int dz = -1; dz < 2; dz++) for (int n = 1; n < 3; n++) { BlockPos q = c.offset(dx * n, 0, dz * n); if (solid(q.above())) break; if (!solid(q) && !Fight.ground(p, Vec3.atBottomCenterOf(q))) { all += 3 - n; break; } } return all; }
    /** Blows of his that landed and did nothing to it: how many, the first and the last one, and whether he knows. It doesn't go red and wasn't just hit, any player sees that. After the third his body strikes it no more by itself (each blow takes his shield down), and with no order running it gets away from it; ten seconds on it may try once more, and one that hurts it ends it. (A mod holds its hand over the monsters of a place still shut to him: 400 blows, 15 bites, 20 to 3 health; main, 12-26, stage 3543) */
    private final Map<Mob, int[]> duds = new java.util.WeakHashMap<>();
    boolean vain(Mob m) { int[] d = duds.get(m); return d != null && d[3] > 0 && p.tickCount - d[2] < 200; }
    void did(Mob m, boolean open, boolean hurt) {
        if (hurt) duds.remove(m); if (hurt || !open) return; int[] d = duds.computeIfAbsent(m, x -> new int[] {0, p.tickCount, 0, 0}); d[0]++; d[2] = p.tickCount;
        if (d[0] >= 3 && d[2] - d[1] >= 10 && d[3]++ == 0) { Move his = Body.of(p).move; Body.tell(p, "Your blows do nothing to the " + m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " at " + Fight.at(m.position()) + ": " + d[0] + " landed, and it doesn't even flinch. " + (his instanceof Fight ? "Your `fight` goes on." : "Your body strikes it no more by itself" + (his == null ? " and gets away from it." : ". What you ordered goes on.")), true); }
    }
    private Walk firm; private int sought; /** The one he got off a rim for. */ private Mob over; /** Where on that rim, and the order that led there: it waits as long as somebody could throw him down there. */ private Vec3 brim; private Move bides;
    /** A hit of that one would throw him down from there, and it's his death: that hit, the fall, and what it lands on him down there before he's up again (fresh world, death 3: 17 health, 11 down among them, and he'd have lived through the fall). (A shield takes what it throws him with, a hoglin's not.) */
    boolean tosses(Mob m, Vec3 from) { return tosses(m, from, deep(m)); }
    /** How far down he'd live through, after that hit and one more. */
    private int deep(Mob m) { return (int) Math.clamp(3 + has() - hurts(m) * (shoots(m) && !shield() ? 3 : 2), 3, 20); }
    /** With his shield down a hit of that one is the fall: where he stands the ground ends within its throw. */
    private boolean rim(Mob m) { return !(m instanceof Creeper) && Fight.over(p, p.position(), m, deep(m)) <= 2; }
    private boolean tosses(Mob m, Vec3 from, int deep) { return !(m instanceof Creeper) && (!shield() || m instanceof net.minecraft.world.entity.monster.hoglin.HoglinBase) && Fight.over(p, from, m, deep) <= 2; }
    /** One is near whose hit would throw him down from where he stands (deaths 55, 60, 62, 63, 67, 68 and 71): on his way he gets to where it's half as open, or sets a block between them; at some work of his the block comes first. False: nothing like that, or neither can be had, or he was told and ordered it all the same. */
    private boolean brink(Keys k, Move his) {
        boolean goes = his instanceof Walk || k.work == null && k.walk.horizontalDistanceSqr() > 1e-6;
        Mob m = his instanceof Fight || duel != null /* (each step of a fight reckons with the edge already; taken out of it he had his shield down) */ || his != null && his.stays() || leaps() || flung != null /* (thrown he steers, and nothing else) */ || p.isInWater() || p.isPassenger() ? null : firm != null && over.isAlive() && over.distanceTo(p) < 12 && !dared(over) ? over /* (till he's there: a step on, it couldn't throw him down for a tick, and his way took him back) */ : nearest(16, x -> (shoots(x) || x.distanceTo(p) < 8) && !dared(x) && p.sees(x) && (lean > 0 || (goes || !shoots(x) ? tosses(x, p.position()) : tosses(x, p.position(), 3) /* (standing there, no fall is worth it) */)));
        if (m == null) { firm = null; lean = 0; return false; } BlockPos at = p.blockPosition(); int half = open(at) / 2;
        if (!goes && covers(k, m, true)) return true;
        if (firm == null && k.walk.horizontalDistanceSqr() > 1e-6) { Vec3 way = k.walk.multiply(1, 0, 1).normalize(); int n = 1; while (n < 5 && Fight.floor(p, p.position().add(way.scale(n)))) n++; if (n == 5 && !tosses(m, p.position().add(way.scale(4)))) return false; } // (his own way has him on firm ground in four steps: from the last block of his row he went seven along the rim and back, since the ground before him was nearer to the archer; stage 3527)
        if (firm == null && p.onGround() && p.tickCount >= sought) { sought = p.tickCount + 10; AABB its = m.getBoundingBox(); double near = Math.max(2, its.getCenter().distanceTo(p.position()) - 0.5); /* (no step nearer to it, as Walk.shy measures it: with a spot picked without that, three steps inland were forty round it along the rim; stage 3525) */ Predicate<BlockPos> by = c -> !solid(c) && !solid(c.above()) && Fight.ground(p, Vec3.atBottomCenterOf(c)) && its.distanceToSqr(Vec3.atBottomCenterOf(c)) > near * near, on = c -> stands(c) && m.distanceToSqr(Vec3.atBottomCenterOf(c)) > 6; if (way(at, 8, by, c -> on.test(c) && !tosses(m, Vec3.atBottomCenterOf(c))) != null || way(at, 8, by, c -> on.test(c) && open(c) <= half) != null) { BlockPos to = end; brim = p.position(); firm = new Walk(() -> to, 0.5); firm.full = java.util.List.of(over = m); } }
        if (firm != null) { Keys to = new Keys(); End e = firm.tick(p, to); if (e == null) { by(k, to); if (hitBack && Keys.hostile(m) && k.work == null) { k.slot = weapon(p, m); Fight.strike(p, k, m); } rim(m, k, ": you get to firmer ground first"); return true; } firm = null;
            if (e.ok() && !tosses(m, p.position())) { bides = his; return false; } } // (his way leads back over the rim)
        return goes && covers(k, m, false);
    }
    /** The slot of the block he sets before him by himself; -1: none, or only such as take him half a minute to dig away (obsidian with an iron pickaxe: 42 s in his own cover, stage 3403). */
    private int cover() { int s = Walk.block(p, Walk::builds); if (s < 0) return s; var b = ((net.minecraft.world.item.BlockItem) p.getInventory().getItem(s).getItem()).getBlock().defaultBlockState(); return Dig.ticks(p, b, b.getDestroySpeed(p.level(), p.blockPosition()), Dig.best(p, b)) > 600 ? -1 : s; }
    private void rim(Mob m, Keys k, String so) { does = "a hit of its would throw you down from here" + so; note(m, k); news(java.util.List.of(m)); }
    private boolean covers(Keys k, Mob m, boolean leans) {
        if (!p.onGround()) return false; boolean none = cover() < 0; if (none || !shuts(k, m) && !(leans && leans(k, m))) { if (none) { rim(m, k, ", and you have no block to set between you that you'd get away again"); does = null; } return false; }
        keeps = true; rim(m, k, ": you set a block between it and you"); return true;
    }
    /** Something is on him: a fact for his mind, each kind of it once; not what he's fighting because he said so. */
    /** He leaves the ground now, that lands before he's down again, and there's a drop on his way or where it throws him: deaths 45, 47 and 51, never the damage, always the fall. He takes it standing, his shield up, and goes right after it. */
    private int edge, edged;
    private boolean falls(Keys k, Blow blow) {
        if (blow.by instanceof Creeper || blow.shot == null && !Fight.gets(p, p.position(), blow.by) && p.isBlocking()) return false; // (from that one he's better off anywhere else, and one under the edge never strikes him up here: with his shield up there's nothing to wait for, stage 3421. Without one it's no worse to let it come to him, stage 3420)
        Vec3 way = k.walk.horizontalDistanceSqr() < 1e-6 ? null : k.walk.multiply(1, 0, 1).normalize(); Ghost z = new Ghost(p); boolean drop = false, up = false; Vec3 hit = z.at; int t = 0;
        do { z.tick(way, t == 0 ? k.jump : z.ground && bare(z.at), k.sprint); up |= !z.ground; if (t++ == 0 && !up && !bare(z.at)) return false; if (t <= blow.in) hit = z.at; drop |= !Fight.ground(p, z.at); } while (!(up && z.ground) && t < 22);
        return blow.in <= t + WARM + 1 && (drop || blow.by != null && Fight.over(p, hit, blow.by) <= 4); // (down again, and his shield up; nothing brakes him in the air: a blow there throws him twice as far, and one that's due may well land a few ticks later, when he's up)
    }
    /** Nothing under his feet there. */
    private boolean bare(Vec3 at) { return p.level().noCollision(p, p.getBoundingBox().move(at.subtract(p.position())).move(0, -0.1, 0)); }
    /** Whom it's after: him, or the one he's with. */
    private String whom(Mob m) { return m.getTarget() == null || m.getTarget() == p ? "you" : m.getTarget().getName().getString(); }
    private void note(Mob who, Keys k) {
        boolean first = quiet(); if (who != null) { int[] on = known.computeIfAbsent(who, m -> new int[] {p.tickCount, p.tickCount}); if (p.tickCount - on[1] > 100) on[0] = p.tickCount; on[1] = p.tickCount; }
        if ((who == null || who != k.foe) && told.add((who == null ? "" : who.getType() + whom(who)) + does)) Body.tell(p, (who == null ? coming == null ? "Your body acts by itself" : "A shot is coming at you" : "A " + who.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + ", " + Math.round(who.distanceTo(p)) + " off at " + Fight.at(who.position()) + ", is on " + whom(who)) + ": " + does + ". " + Math.round(p.getHealth()) + " of " + Math.round(p.getMaxHealth()) + " health" + (who == null ? "" : takes(who)) + "." + (blocks && !p.getOffhandItem().canPerformAction(ItemAbilities.SHIELD_BLOCK) && find(s -> s.canPerformAction(ItemAbilities.SHIELD_BLOCK)) >= 0 ? " Your shield is in your pack, not in your left hand." : ""), first);
    }
    /** One he sees coming at him, there within five seconds, or with its bow on him: a fact for his mind while there's time left, once for each (on him at three blocks was the first he heard of it). */
    private void warns() {
        Mob m = Perception.known(p, Mob.class, p.getBoundingBox().inflate(24), x -> x.isAlive() && x.getTarget() != null && (x.getTarget() == p || x.getTarget() == p.owner())).stream().filter(x -> !warned.contains(x.getUUID()) && x.distanceTo(x.getTarget()) > 5 && p.sees(x) && there(x) <= 5).min(java.util.Comparator.comparingDouble(this::there)).orElse(null);
        if (m == null && p.tickCount - dived > 600) for (var e : p.serverLevel().getDragons()) if (e.isAlive() && e.distanceTo(p) > 12 && there(e) <= 5 && Perception.aware(p, e) && p.sees(e)) { m = e; dived = p.tickCount; } // (each dive of hers, for that's news again)
        if (m == null) return; if (m.getTarget() != null) { if (warned.size() > 200) warned.clear(); warned.add(m.getUUID()); }
        boolean first = quiet(), bow = shoots(m); told.add("comes"); Body.tell(p, "A " + m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + ", " + Math.round(m.distanceTo(p)) + " off at " + Fight.at(m.position()) + ", " + (bow ? "has " + whom(m) + " in its sight, and it shoots" : "is coming at " + whom(m) + ": there in about " + Math.max(1, Math.round(there(m))) + " s") + "." + (m.getTarget() != null && m.getTarget() != p ? "" : " " + Math.round(p.getHealth()) + " of " + Math.round(p.getMaxHealth()) + " health" + takes(m) + "."), first);
    }
    /** Nothing was on him till now: what he hears first wakes him. */
    private boolean quiet() { if (p.tickCount - last > QUIET) { told.clear(); many = 1; } last = p.tickCount; return told.isEmpty(); }
    private int many = 1;
    /** Several on him at once: that wakes him, and again when they're twice as many. (Death 69: eight lines about creepers and skeletons rode along while he sat in `wait`.) */
    private void crowd() {
        var on = onHim(24); if (on.size() < 2) return; quiet(); if (on.size() < 2 * many) return; many = on.size(); told.add("many"); on.sort(java.util.Comparator.comparingDouble(p::distanceToSqr));
        Body.tell(p, many + " on you at once: " + on.stream().limit(6).map(m -> Perception.about(p, m)).collect(java.util.stream.Collectors.joining(" and ")) + (many > 6 ? " ..." : "") + ". " + Math.round(p.getHealth()) + " of " + Math.round(p.getMaxHealth()) + " health, one hit of each takes " + Math.round(on.stream().filter(m -> !(m instanceof Creeper)).mapToDouble(this::hurts).sum()) + "; what's on you kills them all in " + Math.round(on.stream().mapToDouble(m -> m.getMaxHealth() / dps(p, p.getInventory().getItem(weapon(p, m)), m)).sum()) + " s if every blow lands.", true);
    }
    private int dived = -999; private final java.util.Set<UUID> warned = new java.util.HashSet<>();
    /** In how many seconds it's at the one it's after, by its steady pace; 99: it isn't on its way there. */
    private double there(Mob m) {
        if (m instanceof EnderDragon) { Vec3 v = new Vec3(m.getX() - m.xo, m.getY() - m.yo, m.getZ() - m.zo), to = p.position().subtract(m.position()); double t = v.lengthSqr() < 0.01 ? 0 : to.dot(v) / v.lengthSqr(); return t > 0 && to.distanceTo(v.scale(t)) < 10 ? t / 20 : 99; } // (she has no target: by her flight alone, right at him; said 71 times in 25 fights she was within 10 of him 56 times, 2 to 3 s later)
        var at = m.getTarget(); if (shoots(m)) return m.distanceTo(at) < 16 ? 0 : 99; Vec3 to = at.position().subtract(m.position()); double pace = Math.pow(m.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16;
        return new Vec3(m.getX() - m.xo, 0, m.getZ() - m.zo).dot(to.normalize()) < pace / 2 ? 99 : (to.length() - 2) / pace / 20;
    }
    /** He has it before his eyes now (his screen's half width, about 53 degrees; nothing solid between). */
    private boolean seen(Entity e) { if (shots.contains(e.getId())) return true; boolean s = inView(e); if (s && e instanceof Projectile) shots.add(e.getId()); return s; }
    private boolean inView(Entity e) { Vec3 at = e.getBoundingBox().getCenter(), eye = p.getEyePosition(); return p.getViewVector(1).dot(at.subtract(eye).normalize()) > 0.6 && Keys.open(p, eye, at); }

    /** In his reach and after him or the one he's with: the nearest. */
    Mob onHimInReach() { return nearest(5, m -> Keys.reaches(p, m)); }
    java.util.List<Mob> onHim(double r) { return Perception.known(p, Mob.class, p.getBoundingBox().inflate(r), m -> m.isAlive() && m.getTarget() == p); }
    private Mob nearest(double r, Predicate<Mob> which) {
        Mob best = null; for (Mob m : Perception.known(p, Mob.class, p.getBoundingBox().inflate(r), m -> m.isAlive() && m.getTarget() != null && (m.getTarget() == p || m.getTarget() == p.owner()) && !(m instanceof OwnableEntity o && o.getOwnerUUID() != null) && which.test(m)))
            if (best == null || m.distanceToSqr(p) < best.distanceToSqr(p)) best = m;
        return best;
    }

    // ---- what's about to land ----
    /** A shield in his left hand, ready to go up, and he hasn't said not to. */
    boolean shield() { ItemStack s = p.getOffhandItem(); return blocks && s.canPerformAction(ItemAbilities.SHIELD_BLOCK) && !p.getCooldowns().isOnCooldown(s.getItem()); }
    private boolean wet(Vec3 at) { return p.level().getFluidState(BlockPos.containing(at)).is(net.minecraft.tags.FluidTags.WATER); }
    private void guard(Keys k, Vec3 from) {
        k.use = InteractionHand.OFF_HAND; k.hit = null; k.work = null; k.look = from; k.exact = false; var inv = p.getInventory(); int w = -1; double most = 0; for (int i = 0; i < 9; i++) if (passes(inv.getItem(i))) { double d = dps(p, inv.getItem(i), null) + (i == inv.selected ? 0.01 : 0); if (d > most) { most = d; w = i; } } if (w >= 0) k.slot = w; // (the button asks his right hand first: a meal, a pearl or a trident there would go off instead)
    }
    /** All he can see coming: shots in the air, a bow drawn, a blaze lit, a creeper's fuse, a swing due from one beside him. The first to land. */
    Blow blow(Vec3 mine) {
        Vec3 eye = p.getEyePosition(); AABB box = p.getBoundingBox(); Blow b = null; fuse = null; all.clear(); flying.clear(); drawn.clear(); if (shots.size() > 200) shots.clear();
        for (Projectile s : p.level().getEntitiesOfClass(Projectile.class, box.inflate(32), s -> s.isAlive() && s.getOwner() != p && (seen(s) || s.getOwner() instanceof Mob m && Perception.heardSince(p, m, s.tickCount + 2)) /* (or heard it go: as far as a bow or a blaze is heard) */ && (s instanceof AbstractArrow a ? a.getPierceLevel() == 0 : s instanceof AbstractHurtingProjectile ? !(s instanceof net.minecraft.world.entity.projectile.DragonFireball) /* (that hurts nobody, it leaves its cloud: a shield is no help, and behind it he's slow out of there) */ : s instanceof net.minecraft.world.entity.projectile.ShulkerBullet || !(s instanceof net.minecraft.world.entity.projectile.ThrownPotion) /* (a shield doesn't stop what's in it) */ && s.getOwner() instanceof Mob m && Keys.foe(p, m) /* (whatever else a foe throws, a mod's too: 12-23, sixteen of seventeen got through; stage 3459) */) && s.position().distanceToSqr(s.xo, s.yo, s.zo) > 1e-4 /* (one stuck in a block keeps its speed and stays where it is) */))
            { if (s.getOwner() instanceof Mob m) { fired.put(m.getUUID(), p.tickCount); if (s.isOnFire()) torches.add(m.getUUID()); else torches.remove(m.getUUID()); } if (!s.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && !(s instanceof net.minecraft.world.entity.projectile.ShulkerBullet)) flying.add(s); Blow go = lands(s, box, mine), stay = lands(s, box, Vec3.ZERO); b = first(b, stay.in < go.in ? stay : go); } // (behind a shield he all but stands)
        Entity his = duel != null ? duel.foe : Body.of(p).move instanceof Fight f ? f.foe : null;
        for (Mob m : Perception.known(p, Mob.class, box.inflate(24), m -> m.isAlive() && (m.getTarget() == p || m == his && m.getTarget() == null && (Keys.foe(p, m) || m instanceof NeutralMob n && n.isAngryAt(p)) /* (out of its sight for three seconds it lets go of him, and is at him again with the first look: he came down to it with his shield down; stage 3421) */ || m instanceof EnderDragon || lights(m) && lit.containsKey(m.getUUID())) && (sees(m) || m == his /* (an edge between him and the one he fights is gone in a step of either) */ || m.distanceTo(p) < 5 && Keys.open(p, p.getEyePosition().add(path[path.length - 1]), m.getEyePosition()) /* (his next steps bring him round the corner to it) */ || m instanceof Creeper c && c.getSwelling(1) > 0))) { if (m.isUsingItem() && m.getUseItem().getItem() instanceof BowItem && m.distanceTo(p) > 4 && p.sees(m)) { if (m.getTicksUsingItem() >= 5) drawn.add(m); } Blow its = new Blow(next(m), m.getEyePosition().subtract(path[1]), m, null); b = first(b, its); if ((m instanceof Creeper || roars(m)) && its.in < (fuse == null ? 99 : fuse.in)) fuse = its; } // (as he'll have it after this tick's step: dropping past one, front and back change in a tick)
        return b;
    }
    /** When it most likely lands: one that has just struck does so again after 20 ticks, two times in three. With several at him there's no moment when nothing can come: three zombies, and he didn't strike for 25 s. */
    private int likely(Blow b) { return b.shot != null ? b.in : Math.max(b.in, 20 - p.tickCount + struck.getOrDefault(b.by.getUUID(), -999)); }
    private Blow first(Blow a, Blow b) { if (b.in <= WARM + 2) all.add(b); return b.in >= 99 ? a : a == null || b.in < a.in ? b : a; }
    /** Nothing between its eyes and his, now or a moment ago: a pillar it walks past doesn't take it away. (Death 60: gone for a tick, his shield came down for that tick and was cold for its blow.) */
    boolean sees(Entity m) { if (sight.size() > 200) sight.clear(); if (p.sees(m)) sight.put(m.getUUID(), p.tickCount); return p.tickCount - sight.getOrDefault(m.getUUID(), -99) <= 8; }
    private final java.util.Map<UUID, Integer> sight = new java.util.HashMap<>();
    /** It can't see him, so it can't strike; his next steps bring him before its eyes, and then it does at once: his shield has to be up before that. (Down to an enderman under his ledge without it, and thrown into the deep; stage 3421) */
    private boolean meets(Mob m) { return !p.sees(m) && Keys.open(p, p.getEyePosition().add(path[path.length - 1]), m.getEyePosition()); }
    /** No shot of its lands for a second (it burns for three before the first), and none is under way. */
    boolean calm(Blaze m) { return next(m) > 20 && (coming == null || coming.in > 20); }
    /** In how many ticks that one's next hit lands on him, by what can be seen of it; 99: nothing to be seen. */
    int next(Mob m) {
        double d = m.distanceTo(p); if (roars(m)) { Ravager r = (Ravager) m; return d > 6.5 ? 99 : r.getStunnedTick() > 0 ? r.getStunnedTick() + 10 : r.getRoarTick() - 10; } // (a shield dazes it for 40 ticks; then it roars, 4 blocks round it)
        if (m instanceof EnderDragon e) { if (!e.getPhaseManager().getCurrentPhase().isSitting()) for (int t = Math.max(1, e.hurtTime); t <= WARM + 2; t++) if (Fight.touches(e, p.getBoundingBox().move(path[t]), t) > 0) return t; return 99; } // (she has no target the game would name: in flight her wings, neck and head hurt whoever they touch, and a shield stops that. As she sits he steps out of it: behind a shield he stood in it for good, 65 a fight)
        int loose = 99, fly = (int) (d / 1.6);
        if (m instanceof Creeper c) { if (c.getSwellDir() <= 0 && c.getSwelling(1) <= 0 || d > 7) return 99; return 30 - Math.round(c.getSwelling(1) * 28); } // (it goes at 30, a tick each; out of its sight it runs back as slowly, and burns on from there)
        if (m instanceof Blaze) { if (!m.isOnFire()) lit.remove(m.getUUID()); else { int t = p.tickCount - lit.computeIfAbsent(m.getUUID(), u -> p.tickCount); for (int s = 60; s <= 72 && loose == 99; s += 6) if (t <= s) loose = s - t; fly = flight(d, 0.1); } } // (lit, then a shot at 60, 66 and 72)
        else if (m.isUsingItem() && m.getUseItem().getItem() instanceof BowItem) loose = Math.max(0, 20 - m.getTicksUsingItem());
        else if (m.isUsingItem() && m.getUseItem().getItem() instanceof TridentItem) loose = 40 - m.getTicksUsingItem() % 40; // (RangedAttackGoal: a throw each 40)
        else if (d < 9 && loaded(m)) loose = Math.max(0, 20 - (p.tickCount - lit.computeIfAbsent(m.getUUID(), u -> p.tickCount))); // (RangedCrossbowAttackGoal: loaded, it aims for 20 to 40 more)
        else if (lights(m)) { loose = Math.max(0, ((net.minecraft.world.entity.monster.Guardian) m).getAttackDuration() - (p.tickCount - lit.computeIfAbsent(m.getUUID(), u -> p.tickCount))); fly = 0; } // (its beam is on him that long before it hurts; a shield stops six of the seven. It stays up till the beam is out: the guardian has let go of him by then, and now and then takes him again and hits in the next tick)
        else if (m.getPose() == net.minecraft.world.entity.Pose.SHOOTING) loose = 0; // (the game's own stance for it, a breeze's and a mod's: thrown from four off it lands before a shield that waits for the throw is up)
        else if (!(m instanceof Blaze)) lit.remove(m.getUUID());
        if (loose < 99) return loose + fly;
        UUID id = m.getUUID(); if (m.swinging && m.swingTime >= 0 && m.swingTime <= 1) struck.put(id, p.tickCount - 1 - m.swingTime); else if (p.getLastHurtByMob() == m && p.tickCount - p.getLastHurtByMobTimestamp() <= 1) struck.put(id, p.getLastHurtByMobTimestamp()); // (a hoglin's swing never ends, nor any animal's: the game stops at -1 for them; a blow he blocked counts too)
        if (m.getAttribute(Attributes.ATTACK_DAMAGE) == null || bow(m)) return 99;
        boolean blaze = m instanceof Blaze, at = blaze ? d < 2 : m.isWithinMeleeAttackRange(p); int t = at ? 0 : soonest(m, blaze ? 1.4 : 0.83);
        if (m instanceof Slime) return t > WARM + 2 ? 99 : Math.max(t, p.spared()); // (by touch, each tick it's at him)
        int since = p.tickCount - struck.getOrDefault(id, -999), each = m instanceof net.minecraft.world.entity.monster.hoglin.HoglinBase ? m.isBaby() ? 15 : 40 : shield() && !cools(m) ? 10 : m instanceof net.minecraft.world.entity.monster.EnderMan ? 5 : 20; // (20 is only sure for a piglin. A zombie's way ends when it's at him, and MeleeAttackGoal begins anew with no wait: a third of their second blows, 6 to 17 ticks after the first, just as his sword is charged again and the shield came down for it; an enderman's swing starts anew each time it's looked at)
        if ((at || m.getTarget() != p) && !p.sees(m) && !meets(m) && m.distanceToSqr(m.xo, m.yo, m.zo) < 1e-4) { near.remove(id); return 99; } // (it can't strike one it can't see, and neither of them is changing that, where it's in reach already or has let go of him: time for a dig, a block, a blow of his own at what shows of it. That it doesn't strike says nothing then)
        if (t > WARM + 2 || since < each || !Fight.gets(p, p.position(), m) /* (from where it can't, that it doesn't says nothing: he came down to it with no shield up, stage 3421) */ || !m.onGround() || !at && p.position().subtract(m.position()).dot(new Vec3(m.getX() - m.xo, 0, m.getZ() - m.zo)) > 0.02 /* (on its way) */) near.remove(id); if (t > WARM + 2) return 99; if (each == 10 && since < 5) return Math.max(t, 1); /* (begun anew right after a blow, it strikes again 1 to 4 ticks later, 5 in 100: just as he let go of the shield to answer the first) */ if (since < each) return Math.max(t, each - since);
        return p.tickCount - near.computeIfAbsent(id, u -> p.tickCount) < Math.max(24, each) ? t : 99; // (a swing each 20 ticks, a hoglin's each 40, the first the moment it's there, or up to 21 after that: MeleeAttackGoal looks again each 20 when its way has ended. One that stands there for that long and didn't isn't about to, unless something throws it up at him, his own swing from a ledge too)
    }
    /** His hit throws it up by 1.25: from under him, where it can't reach him, to where it can. (Not when he's coming down to it anyway: then his hit has to be the first.) */
    private boolean under(Mob m) { double top = m.getBoundingBox().maxY, low = p.getY() + Math.min(0, path[5].y); return top <= low && top + 1.25 > low; }
    /** In how many ticks it can have him in its reach at the earliest: through the air as it flies, on the ground at its steady pace right at him, whatever it's doing now, if its kind strikes; else as it goes. (Its speed squared times 2.16. By its last step he learned of it 1 to 4 ticks too late for his shield: a dozen blows a day, deaths 60 and 61.) */
    private int soonest(Mob m, double arm) { int t = soonest(m, arm, path); return t < 99 && shield() ? Math.min(t, soonest(m, arm, laden)) : t; } // (raising it slows him to a fifth: one that catches up with him in 8 ticks is there in 4 then. One that doesn't, he just walks off from: a ravager)
    private int soonest(Mob m, double arm, Vec3[] path) {
        AABB b = m.getBoundingBox().inflate(arm, 0, arm); Vec3 at = Vec3.ZERO, v = new Vec3(m.getX() - m.xo, m.getY() - m.yo, m.getZ() - m.zo); double pace = strikes(m) ? Math.pow(m.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16 : 0; boolean air = !m.onGround();
        for (int t = 1; t <= WARM + 2; t++) {
            if (air) { at = at.add(v); v = new Vec3(v.x * 0.91, (v.y - 0.08) * 0.98, v.z * 0.91); air = p.level().noCollision(m, m.getBoundingBox().move(at).expandTowards(0, -0.1, 0)); } else { Vec3 s = pace == 0 ? v.multiply(1, 0, 1) : p.position().add(path[t]).subtract(m.position().add(at)).multiply(1, 0, 1).normalize().scale(pace); at = at.add(s); if (m.getY() > p.getY() + 1 && p.level().noCollision(m, m.getBoundingBox().move(at).expandTowards(0, -0.1, 0))) { air = true; v = s; } } // (one over him comes off its edge; one under his feet can't have him: its hands reach what's level with it)
            if (b.move(at).intersects(p.getBoundingBox().move(path[t]))) return t;
        }
        return 99;
    }
    /** Dazed or drawing breath: its roar throws whoever is near, shield or not. */
    private static boolean roars(Mob m) { return m instanceof Ravager r && (r.getStunnedTick() > 0 || r.getRoarTick() > 10); }
    private static boolean cools(Mob m) { return m.getBrain().checkMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_COOLING_DOWN, net.minecraft.world.entity.ai.memory.MemoryStatus.REGISTERED); }
    /** Its kind runs up to him and strikes. Not an evoker, a witch, a breeze: he kept his shield up for a blow of theirs that never comes, and the fight took twice as long. */
    private static boolean strikes(Mob m) { return cools(m) || m.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal); }
    /** A bow or a crossbow in its hand, and it only shoots; a zombie that picked one up strikes with it. */
    static boolean bow(Mob m) { return m instanceof net.minecraft.world.entity.monster.RangedAttackMob && m.getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem; }
    /** It hurts with a swing, and a hit in time stops that; not a shot, nor a fuse. */
    private static boolean swings(Mob m) { return !(m instanceof Creeper || m instanceof Blaze && m.isOnFire() || m.isUsingItem() || loaded(m)); }
    /** Its crossbow could go off now. Not while it's drawing it anew, whatever still lies in it: a mod's bandit shoots by itself and never empties it, so by what lay in it a shot was due each tick, and he stood behind his shield a block before it for three minutes; nor with one that only picked it up and strikes with it. (Main, 12-26, stage 3544) shortcut: one that shoots with no drawing to be seen and never empties it still counts as about to, when one turns up */
    private static boolean loaded(Mob m) { return bow(m) && !m.isUsingItem() && CrossbowItem.isCharged(m.getMainHandItem()); }
    /** In how many ticks it's in his box, he going on as he goes, a jump of his counted in; 99: not in the next second. */
    private static Blow lands(Projectile s, AABB box, Vec3 mine) {
        Mob by = s.getOwner() instanceof Mob m ? m : null; Vec3 at = s.position().add(0, s.getBbHeight() / 2, 0), v = s.getDeltaMovement();
        for (int t = 1; t <= 20; t++) { Vec3 to = at.add(v); AABB b = box.move(mine.scale(t)).expandTowards(0, 1.25, 0).inflate(0.4); if (b.contains(at) || b.clip(at, to).isPresent()) return new Blow(t, at.subtract(mine.scale(t)), by, s); at = to; v = slows(s, v); }
        return new Blow(99, at, by, s);
    }
    // ---- one that rams ----
    /** What he has seen of the way one goes: at, a tick's way, how much faster each tick, and its ticks along x or z and across them. */
    private static final class Ram { Vec3 at, v = Vec3.ZERO, more = Vec3.ZERO; int straight, across; }
    /** Those after him that hurt whom they run into and have no arm to strike with, by what the game says of them: no number for a hit. (A boss rammed him ten times and he died twice, both times standing: next() is for arms. Main, 12-29 22:36; stages 3995, 3996) */
    private final Map<Mob, Ram> rams = new java.util.LinkedHashMap<>();
    static boolean rams(Mob m) { return (m.getAttribute(Attributes.ATTACK_DAMAGE) == null || m.getAttributeValue(Attributes.ATTACK_DAMAGE) <= 0) && !(m instanceof Creeper || m instanceof EnderDragon || m instanceof Slime || m instanceof net.minecraft.world.entity.monster.RangedAttackMob || m instanceof net.minecraft.world.entity.monster.Ghast || m instanceof net.minecraft.world.entity.monster.Shulker); }
    private void looks() {
        Entity his = Body.of(p).move instanceof Fight f ? f.foe : null; var now = Perception.known(p, Mob.class, p.getBoundingBox().inflate(24), m -> m.isAlive() && rams(m) && !shoots(m) && (m.getTarget() == p || m == his && Keys.foe(p, m)) && sees(m)); rams.keySet().retainAll(now);
        for (Mob m : now) { Ram r = rams.computeIfAbsent(m, x -> new Ram()); Vec3 was = r.v; r.v = r.at == null ? Vec3.ZERO : m.position().subtract(r.at); r.at = m.position(); double x = Math.abs(r.v.x), z = Math.abs(r.v.z); boolean goes = Math.max(x, z) > 0.02;
            if (goes) if (Math.min(x, z) < 0.01) r.straight++; else r.across++; r.more = goes && r.v.dot(was) >= 0 && r.v.length() > was.length() ? r.v.subtract(was) : Vec3.ZERO; if (r.more.length() > 0.15) r.more = r.more.normalize().scale(0.15); }
    }
    boolean runs(Entity m) { return m instanceof Mob && rams.containsKey(m); }
    /** It has only ever gone along x or z. */
    private boolean line(Mob m) { Ram r = rams.get(m); return r != null && r.straight > 4 && r.across == 0; }
    /** Its box from one tick to the next, that many ticks on, if it goes on as it does. */
    private AABB sweep(Mob m, Ram r, int t) { return m.getBoundingBox().move(r.v.scale(t - 1).add(r.more.scale(t * (t - 1) / 2.0))).minmax(m.getBoundingBox().move(r.v.scale(t).add(r.more.scale(t * (t + 1) / 2.0)))); }
    /** Out of the way of what runs at him, and with nothing else to do with his feet far enough off it for a step aside from the next one. False: he goes on as he was. */
    private boolean aside(Keys k, boolean free) {
        boolean goes = k.walk.horizontalDistanceSqr() > 1e-6; Vec3 his = goes ? k.walk.multiply(1, 0, 1).normalize() : null; if (!misses(his, k.jump, k.sprint, SPREAD)) { dodge(k, 0); return true; }
        if (!free && corner(p.position()) < 1) return false; if (k.look == null) k.look = rams.keySet().iterator().next().getEyePosition(); /* (his eyes on it: turned away he saw none of the next one) */ Vec3 best = null; double least = 1e9; Vec3 me = p.position();
        for (int i = -1; i < 8; i++) { Vec3 way = i < 0 ? null : new Vec3(1, 0, 0).yRot((float) (i * Math.PI / 4)); Ghost z = new Ghost(p); for (int t = 0; t < 5; t++) z.tick(way, false, false); if (i >= 0 && (!Fight.floor(p, z.at) || !misses(way, false, false, SPREAD))) continue; double cost = i < 0 ? 0 : 0.05; for (Mob m : rams.keySet()) cost += Math.max(0, 6 + m.getBbWidth() / 2 - z.at.subtract(m.position()).horizontalDistance()); cost += 2 * corner(z.at); if (cost < least) { least = cost; best = way; } }
        if (best == null) return false; k.walk = best; k.jump = k.sprint = false; return true;
    }

    /** How deep in a corner that is: by how much he's nearer than three to a wall both along x and along z. (Backing off after each blow he fought himself into one, pressed on into the wall, and no step aside was left: stage 3995, one run in three) */
    private double corner(Vec3 at) { AABB b = p.getBoundingBox().move(at.subtract(p.position())); b = b.setMinY(b.minY + 0.6); return 3 - Math.max(Math.min(room(b, 1, 0), room(b, -1, 0)), Math.min(room(b, 0, 1), room(b, 0, -1))); }
    private double room(AABB b, int x, int z) { double n = 0; while (n < 3 && p.level().noBlockCollision(p, b.move(x * (n + 0.5), 0, z * (n + 0.5)))) n += 0.5; return n; }

    /** No shield for what's in the air: the way nearest his own on which all of it misses him (his own if that does, or if none does). */
    private void dodge(Keys k, int in) {
        Vec3 his = k.walk.multiply(1, 0, 1); boolean goes = his.lengthSqr() > 1e-6; if (misses(goes ? his.normalize() : null, k.jump, k.sprint, SPREAD)) return;
        boolean draws = k.use == InteractionHand.MAIN_HAND && p.getUseItem().getItem() instanceof BowItem; if (draws && in > 7) return;
        boolean ram = flying.isEmpty() && drawn.isEmpty(); if (!goes) his = (ram ? rams.values().iterator().next().v.add(1e-3, 0, 0) : flying.isEmpty() ? p.position().subtract(drawn.getFirst().position()) : flying.getFirst().getDeltaMovement()).multiply(1, 0, 1).yRot((float) Math.PI / 2); boolean may = k.use == null && k.hit == null && Keys.canSprint(p);
        if (ram && !may && k.use != null && !draws) { k.use = null; may = Keys.canSprint(p); } /* (a meal: at a fifth of his pace nothing gets him out of its way) */ for (boolean runs : k.work == null && !ram || !may ? new boolean[]{may} : new boolean[]{false, true} /* (with a hand at work he only walks, and at five ticks no step at a walk gets him out of an arrow's way: then he lets go of it and runs; stage 3528) */) for (double by : new double[]{SPREAD, HITS}) for (int turn : new int[]{0, 45, -45, 90, -90, 135, -135, 180}) { Vec3 way = his.normalize().yRot((float) Math.toRadians(turn)); if (by == HITS && turn == 0 && misses(goes ? way : null, k.jump, k.sprint, by)) return; if (!misses(way, false, runs, by) || !Fight.floor(p, p.position().add(way)) || !Fight.floor(p, p.position().add(way.scale(0.5)))) continue;
            steps(k, way, runs); /* (his eyes off the one he fights for it: sideways he only walks, too slow for an arrow from five off) */ if (draws) { int w = weapon(p, null); k.use = null; k.exact = false; k.slot = w == p.getInventory().selected ? (w + 1) % 9 : w; } return; } // (behind a drawn bow he's a fifth as fast: he drops the draw for it, by a hotbar key, so no arrow goes)
        if (ram) { Vec3 out = null; boolean run = false; int least = under(goes ? his.normalize() : null, k.sprint); for (boolean runs : may ? new boolean[]{false, true} : new boolean[]{false}) for (int i = 0; i < 8; i++) { Vec3 way = his.normalize().yRot((float) (i * Math.PI / 4)); if (!Fight.floor(p, p.position().add(way)) || !Fight.floor(p, p.position().add(way.scale(0.5)))) continue; int n = under(way, runs); if (n < least) { least = n; out = way; run = runs; } }
            if (out != null) { steps(k, out, run); return; } } // (it was on him already, so no step was clear of it from the first tick on: he pressed on into the wall under it, hit after hit till he was dead; stage 3995)
        if (p.tickCount - helpless > 20) { helpless = p.tickCount; com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {} and no step gets him clear of it: he goes on as he was (Reflex.dodge)", ram ? "it runs at him" : "a shot lands in " + in + " ticks"); }
    }
    private int helpless;
    private void steps(Keys k, Vec3 way, boolean runs) { k.walk = way; k.jump = k.sneak = false; k.sprint = runs; if (runs) { k.work = null; k.look = p.getEyePosition().add(way.scale(4)); k.exact = false; } }
    /** For how many of the next 24 ticks what rams is on him, going that way. */
    private int under(Vec3 way, boolean sprint) {
        Ghost z = new Ghost(p); int n = 0; for (int t = 1; t <= 24; t++) { z.tick(way, false, sprint); AABB me = p.getBoundingBox().move(z.at.subtract(p.position())); for (var e : rams.entrySet()) if (sweep(e.getKey(), e.getValue(), t).inflate(0.12).intersects(me)) { n++; break; } } return n;
    }
    /** That way on without the jump: nothing he bumps into, no gap. */
    private boolean level(Keys k) { if (!p.onGround() || k.walk.horizontalDistanceSqr() < 1e-6) return false; Ghost z = new Ghost(p); for (int t = 0; t < 6; t++) { z.tick(k.walk.multiply(1, 0, 1).normalize(), false, k.sprint); if (z.bumped || !z.ground || Math.abs(z.at.y - p.getY()) > 0.6) return false; } return true; }
    /** A shot hits what comes this near his box (ProjectileUtil), and one still on the string scatters besides. */
    private static final double HITS = 0.31, SPREAD = 0.6;
    private boolean misses(Vec3 way, boolean jump, boolean sprint, double by) {
        Ghost z = new Ghost(p); AABB[] me = new AABB[16]; me[0] = p.getBoundingBox(); for (int t = 1; t < me.length; t++) { z.tick(way, jump && t == 1, sprint); me[t] = p.getBoundingBox().move(z.at.subtract(p.position())); }
        for (var e : rams.entrySet()) for (int t = 1; t < me.length; t++) if (sweep(e.getKey(), e.getValue(), t).inflate(by == HITS ? 0.12 : 0.3).intersects(me[t])) return false;
        for (Projectile s : flying) if (hits(me, s, s.position(), s.getDeltaMovement(), 1, HITS)) return false;
        for (Mob m : drawn) if (m.getTicksUsingItem() >= 14) { int t = Math.max(0, 20 - m.getTicksUsingItem()); Vec3 at = m.getEyePosition().subtract(0, 0.1, 0), to = me[t].getBottomCenter().add(0, me[t].getYsize() / 3, 0).subtract(at); if (hits(me, null, at, to.add(0, to.horizontalDistance() * 0.2, 0).normalize().scale(1.6), t + 1, by)) return false; } // (AbstractSkeleton.performRangedAttack: at where he is as it lets go, no lead)
        return true;
    }
    private static boolean hits(AABB[] me, Projectile s, Vec3 at, Vec3 v, int from, double by) {
        for (int t = from; t < me.length; t++) { Vec3 to = at.add(v); for (int i = t - 1; i <= t; i++) { AABB b = me[i].inflate(by); if (b.contains(at) || b.clip(at, to).isPresent()) return true; } at = to; v = slows(s, v); }
        return false;
    }
    private static Vec3 slows(Projectile s, Vec3 v) { return s instanceof AbstractHurtingProjectile || s instanceof net.minecraft.world.entity.projectile.ShulkerBullet ? v.add(v.normalize().scale(0.1)).scale(0.95) : v.scale(0.99).add(0, s == null ? -0.05 : -s.getGravity(), 0); }
    /** A fireball over that many blocks, in ticks (from that pace, 0.1 a tick more, 0.95 of it kept). */
    private static int flight(double d, double v) { double at = 0; int t = 0; while (at < d && t < 60) { at += v; v = (v + 0.1) * 0.95; t++; } return t; }
    /** A shot that a hit sends back (a ghast's), in his reach and coming at him. */
    private Projectile sentBack() { for (Projectile s : p.level().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(4), s -> s.getOwner() != p && seen(s) && s.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && s.getDeltaMovement().dot(p.getEyePosition().subtract(s.position())) > 0 && Keys.reaches(p, s))) return s; return null; }

    /** His look for it: a shot he hits flies the way he looks (ProjectileDeflection.AIM_DEFLECT). So from the shot to where the one who fired it will be, as long as his crosshair is on the shot that way. Not where it would go off by somebody he's with: past them, then, by another point of it. null: each way does, his shield is for that one. */
    private Vec3 sendTo(Projectile s) {
        Vec3 eye = p.getEyePosition(), at = s.getBoundingBox().getCenter(), to = home(s); AABB b = s.getBoundingBox(); if (com.claudemod.entity.life.Harm.batted(p, at, to.subtract(eye).normalize()) == null) return to;
        for (int i = 0; i < 27; i++) { to = b.getMinPosition().add(b.getXsize() * (i / 9) / 2 * 0.96 + 0.02, b.getYsize() * (2 - i / 3 % 3) / 2 * 0.96 + 0.02, b.getZsize() * (i % 3) / 2 * 0.96 + 0.02); if (com.claudemod.entity.life.Harm.batted(p, at, to.subtract(eye).normalize()) == null) return to; }
        return null;
    }
    private Vec3 home(Projectile s) {
        if (s.getOwner() instanceof LivingEntity m && m.isAlive()) { Vec3 eye = p.getEyePosition(), from = s.getBoundingBox().getCenter(), to = m.getBoundingBox().getCenter(); int t = flight(to.distanceTo(from), 1); Vec3 way = to.add((m.getX() - m.xo) * t, (m.getY() - m.yo) * t, (m.getZ() - m.zo) * t).subtract(from).normalize(); AABB b = s.getBoundingBox().inflate(s.getPickRadius());
            if (b.contains(eye) || b.clip(eye, eye.add(way.scale(p.entityInteractionRange()))).isPresent()) return eye.add(way.scale(8)); }
        return Keys.aim(p, s);
    }

    // ---- his feet ----
    /** Blocks he has been burnt by for stepping on them: true, crouching keeps it off; false, he was crouching. */
    private final Map<net.minecraft.world.level.block.Block, Boolean> burnt = new HashMap<>(); private boolean crept;
    /** A floor he only stands on crouched. */
    boolean creeps(net.minecraft.world.level.block.state.BlockState s) { return burnt.getOrDefault(s.getBlock(), net.minecraft.world.level.pathfinder.WalkNodeEvaluator.isBurningBlock(s) && !s.is(net.minecraft.tags.BlockTags.CAMPFIRES)) && !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) && !p.isInvulnerableTo(p.damageSources().hotFloor()); }
    /** The game burns him this moment for stepping on what he stands on (ClaudeEntity.hurt): a tick later he may be on the block beside it, and that one was blamed (netherrack beside magma, crept over for half an hour, stage 3611). */
    public void burns() { burnt.put(p.level().getBlockState(p.getOnPosLegacy()).getBlock(), !(p.isShiftKeyDown() && crept)); } // (the server goes by the key of the tick before: burnt as he pressed it he took crouching for no use; stage 3231)
    /** A floor that burns who steps on it lets one who crouches be: he crouches each tick that ends with him on one, whatever else he's at. Not the tick he leaves it: a jump costs nothing, a step off its edge one burn (crouching, he'd never get over that). */
    private void floor(Keys k) {
        crept = p.isShiftKeyDown();
        if (p.isPassenger()) return;
        Ghost z = new Ghost(p); z.tick(k.walk == null || k.walk.horizontalDistanceSqr() < 1e-6 ? null : k.walk.multiply(1, 0, 1).normalize(), k.jump, k.sprint && p.isSprinting()); if (!z.ground) z.tick(null, false, false); /* (the server has him fall on for a tick before it hears of his next step, and crouched only if he is by now; stage 3234) */ if (!z.ground) return;
        AABB b = p.getBoundingBox().move(z.at.subtract(p.position())); BlockPos on = p.level().findSupportingBlock(p, new AABB(b.minX, b.minY - 1e-6, b.minZ, b.maxX, b.minY, b.maxZ)).map(c -> c.atY(net.minecraft.util.Mth.floor(z.at.y - 0.2))).orElse(null); if (on == null) return; // (Entity.getOnPosLegacy)
        var s = p.level().getBlockState(on); if (!creeps(s)) return;
        k.sneak = true; because("you're on " + Way.name(s) + ", and it burns whoever steps on it, not whoever crouches");
    }
    /** Which way something threw him: a hit (behind a shield too), or a jolt his legs can't give (a sprint-jump: 0.33 in a tick); null: nothing did, or he's got his feet back. And his pace the tick before. */
    private Vec3 flung, pace = Vec3.ZERO; private int hurtBefore;
    /** Thrown, or off the ground in a fight, or with nobody steering (a new way begun in mid-leap; a job that let go of W in the two ticks a run takes over a corner, 30 down into lava; the step out to leap from an edge, his shield up in the same tick and no leap after it, death 2 of 12-24), and on paper he goes over an edge as he is: on the ground he crouches, so he can't slide off it; in the air he steers for ground and does nothing else (behind a shield he hardly moves): true. */
    private boolean thrown(Keys k) {
        Vec3 v = p.getDeltaMovement(); if (p.isFallFlying() || p.getAbilities().flying || k.walk.lengthSqr() < 1e-6 && !k.jump && Body.hangs(p) /* (he holds on: at `stop` he let go of the vines he hung on, as they ended high over the ground) */ || flung == null && (k.his && !p.onGround() /* (jets lift him, by his own key) */ || (k.coast || k.walk.lengthSqr() > 1e-6 ? p.onGround() || k.foe == null : p.onGround() && v.horizontalDistanceSqr() < 1e-4 && !bare(p.position()))) || lands(k.walk, k.jump, k.sprint)) return false;
        k.jump = false; if (p.onGround() && v.y < 0.1 /* (thrown up, crouching holds him nowhere) */ && !bare(p.position()) /* (else there is nothing under him to hold on to: he goes on) */) { k.sneak = true; because("you hold on to the edge, or you'd go over it"); return false; }
        Vec3 back = v.horizontalDistanceSqr() < 1e-4 ? new Vec3(1, 0, 0) : v.multiply(-1, 0, -1).normalize(), to = back; double least = 1e9; for (int hold : new int[] {99, 12, 7, 4, 2, 0}) if (least == 1e9) for (int i = 0; i < (hold == 0 ? 1 : 16) && least > 0; i++) { Vec3 d = back.yRot((i + 1) / 2 * (i % 2 == 0 ? 1 : -1) * (float) Math.PI / 8); double takes = takes(d, hold); if (takes < least) { least = takes; to = hold == 0 ? Vec3.ZERO : d; } } doomed = least == 1e9; // (W for so long, then none: with it down all the way he flew past what lay nearer; stage 3518)
        k.walk = to; k.sprint = true; k.sneak = false; k.use = null; if (!k.exact) k.look = null; return true;
    }
    /** What coming down costs him, with W that way for so many ticks and nothing after; 1e9: all he has, or it's lava, fire, the void. */
    private double takes(Vec3 way, int hold) {
        Ghost z = new Ghost(p); double most = 0; for (int n = 0; n < 99; n++) { z.tick(n >= hold || n > 0 && z.ground ? null : way, false, true); most = Math.max(most, z.landed - p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE)); if (z.water || z.climbs) return most; if (most > has() - 2 || burns(p.level(), p.getBoundingBox().move(z.at.subtract(p.position()))) && !p.isInLava()) return 1e9; if (z.ground && z.v.horizontalDistance() < 0.05) return most; } return 1e9;
    }
    /** Once a tick, whatever has his feet: has something thrown him? */
    private void jolted() {
        Vec3 v = p.getDeltaMovement().multiply(1, 0, 1); boolean wings = p.isFallFlying() || p.getAbilities().flying; /* (they carry him: he falls nowhere, and steers by where he looks) */ double jolt = wings || p.isPassenger() ? 0 : v.distanceTo(pace);
        if (jolt > 0.35 && v.length() > 0.45 || jolt > 0.1 && p.hurtTime > hurtBefore) flung = v; else if (flung != null) { flung = flung.scale(p.onGround() ? 0.91 * p.level().getBlockState(BlockPos.containing(p.position().add(0, -0.5, 0))).getBlock().getFriction() : 0.91); if (wings || p.isInWater() || p.onGround() && Math.min(v.length(), flung.length()) < 0.1) flung = null; } /* (what's left of the throw, not how fast he is: he landed, ran on, and his own leap over a gap was braked as if he were still flying from the blow; speedrun 12-25, death 3, stage 3540) */ pace = v; hurtBefore = p.hurtTime;
    }
    private boolean doomed;
    /** Where he has one to throw now: none is on its way. */
    private int pearl() { return p.getCooldowns().isOnCooldown(Items.ENDER_PEARL) || !p.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.ThrownEnderpearl.class, p.getBoundingBox().inflate(96), x -> x.getOwner() == p).isEmpty() ? -1 : find(s -> s.is(Items.ENDER_PEARL)); }
    /** No way he steers ends on ground he'd live on: a pearl then, to the ground he sees that it gets to soonest, four blocks in from any edge (her wings threw him 39 out over the void with two in his pack, death 13 of 12-24); even where its 5 kill him: his things lie on land then. It flies on with his own speed, 1.5 more where he looks, a hundredth slower and 0.03 lower each tick (ThrowableProjectile.tick). shortcut: ground is the topmost block, so under a roof, in the Nether, he finds none. */
    private boolean toss(Keys k) {
        int e = pearl(); if (e < 0) return false; var l = p.level(); Ghost z = new Ghost(p); for (int n = 0; n < 100 && !z.ground && !z.water; n++) z.tick(k.walk, false, true);
        if (z.water || z.ground && !burns(l, p.getBoundingBox().move(z.at.subtract(p.position()))) && z.landed - p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) < p.getHealth() - 4) return false;
        Vec3 from = p.getEyePosition().subtract(0, 0.1, 0), best = null; int soon = 60, ground = 0, near = 0, seen = 0;
        for (int r = 4; r <= 60; r += 4) for (int a = 0; a < 32; a++) {
            BlockPos c = top(from.x + r * Math.cos(a * Math.PI / 16), from.z + r * Math.sin(a * Math.PI / 16)); if (!solid(c.below()) || java.util.stream.Stream.of(c.offset(4, 0, 0), c.offset(-4, 0, 0), c.offset(0, 0, 4), c.offset(0, 0, -4)).anyMatch(q -> Math.abs(top(q.getX(), q.getZ()).getY() - c.getY()) > 3)) continue; ground++;
            Vec3 to = Vec3.atBottomCenterOf(c);
            Vec3 need = flight(from, to, soon); if (need != null) { near++; if (Keys.open(p, p.getEyePosition(), to.add(0, 0.5, 0)) && seen++ >= 0 && flies(from, Keys.along(p).add(need.normalize().scale(1.5)), to)) { soon = (int) Math.round(need.length()); best = need.normalize(); } }
        }
        if (p.tickCount % 10 == 0 || best != null) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] falling at {}, {} a tick, a pearl on him: of {} spots of ground its flight gets to {}, {} of them in his sight, the soonest in {} ticks (Reflex.toss)", p.position(), p.getDeltaMovement(), ground, near, seen, best == null ? "-" : soon);
        if (best == null) return false; k.slot = e; /* (not before: in his hand for nothing it takes his sword's charge) */ k.look = p.getEyePosition().add(best.scale(8)); k.exact = true; k.hit = null; k.work = null; k.use = p.getInventory().selected == e ? InteractionHand.MAIN_HAND : null; return true;
    }
    /** Where he has to look for a pearl to get from there to that spot soonest, as long as it's ticks on its way; null: not within that many. */
    private Vec3 flight(Vec3 from, Vec3 to, int soon) { Vec3 at = from, v = Keys.along(p); double far = 0; for (int t = 1; t < soon; t++) { at = at.add(v); far += Math.pow(0.99, t - 1); v = v.scale(0.99).subtract(0, 0.03, 0); Vec3 need = to.subtract(at).scale(1 / far); if (need.length() <= 1.5) return need.normalize().scale(t); } return null; }
    private BlockPos top(double x, double z) { return p.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, 0, z)); }
    /** It comes down within three blocks of there. */
    private boolean flies(Vec3 at, Vec3 v, Vec3 to) { for (int t = 0; t < 70; t++) { Vec3 on = at.add(v); var h = p.level().clip(new net.minecraft.world.level.ClipContext(at, on, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)); if (h.getType() != net.minecraft.world.phys.HitResult.Type.MISS) return h.getLocation().distanceTo(to) < 3; at = on; v = v.scale(0.99).subtract(0, 0.03, 0); } return false; }
    /** On paper: that way till he stands again, then nothing pressed, and he hasn't gone four blocks down (into water: any depth). */
    boolean lands(Vec3 way, boolean jump, boolean sprint) { return lands(way, jump, sprint, 1, 0); }
    private boolean lands(Vec3 way, boolean jump, boolean sprint, double pace, int slow) {
        Ghost z = new Ghost(p); z.slow = Math.max(z.slow, slow); z.v = z.v.multiply(pace, 1, pace); Vec3 dir = way == null || way.horizontalDistanceSqr() < 1e-6 ? null : way.multiply(1, 0, 1).normalize();
        for (int n = 0; n < 30; n++) { z.tick(n > 0 && z.ground ? null : dir, jump && n == 0, sprint); if (z.water || z.climbs) return true; if (z.at.y <= p.getY() - 4 || p.level().getFluidState(BlockPos.containing(z.at)).is(FluidTags.LAVA) && !p.isInLava()) return false; } return true;
    }
    /** Ticks his head has been in a block, riding. */ private int choked;
    /** A block has come down on him: to an open cell by him; his head free, up on top of what's round his feet; neither, and he breaks the one his eyes are in, all his crosshair gets to from in there. */
    private String free(Keys k, BlockPos at) {
        if (p.isPassenger()) { go(k, null); k.walk = Vec3.ZERO; k.sprint = false; k.off = true; return "you get off the " + Ride.name(p.getVehicle()) + ": your head is in a block up there"; } // (his feet take him nowhere from a saddle: he choked to death on his horse, its head under a birch, pressing W for ten seconds)
        Predicate<BlockPos> open = c -> !solid(c) && !solid(c.above()) && !p.level().getFluidState(c).is(FluidTags.LAVA); BlockPos eye = BlockPos.containing(p.getEyePosition()); Vec3 to = open.test(at) ? Vec3.atBottomCenterOf(at) : way(at, 10, open, open); go(k, to); k.jump = !solid(eye);
        if (to == null) { k.walk = Vec3.ZERO; var h = k.jump ? null : Dig.sight(p, p.getEyePosition(), eye); if (h != null) { Dig.hold(p, k, h, Dig.tool(p, p.level().getBlockState(eye)), n -> { }); return "you dig your head free"; } }
        return "you get out of the block you're in";
    }
    /** The breath: since when he knows it's running out (0: he doesn't), till when his job has its turn all the same; how near the air he was at best, and when. */
    private int since, free, best, nearer, late;
    private boolean buried, fume;
    private Walk aside; private int noWay, noAir; private Dig back; private BlockPos shuts;
    /** A dragon that sits; null: none. Till 9.5 from her middle her head comes round to him. */
    private EnderDragon sits() { for (var q : p.serverLevel().getPartEntities()) if (q.getParent() instanceof EnderDragon e && e.isAlive() && e.getPhaseManager().getCurrentPhase().isSitting()) return e; return null; }
    /** With his feet there, and that much more round him, her head or neck touches him now or as she turns: that hurts twice a second. */
    private boolean hers(EnderDragon she, Vec3 feet, double more) { return she != null && Fight.touches(she, p.getDimensions(p.getPose()).makeBoundingBox(feet).inflate(more, 0, more), 4, 0, 1) > 0; }
    private static double flat(EnderDragon she, Vec3 at) { return at.subtract(she.position()).horizontalDistance(); }
    /** Since when he knows that she can get at him where he is (0: he doesn't). */
    private int nears; private boolean leaves;
    /** Out from under them, as out of her breath, and no step into them; a `fight` of his keeps clear by itself, and what he orders once he has heard goes ahead. A `go` that ends within her reach is him stepping up to her: round her neck and there, no stop. (Speedrun 12-26, death 13: no order, and her head came round to him; death 14: he dug a step beside it; death 16: out of her breath, right under it; stage 3541) */
    private String clear(Keys k) {
        var she = sits(); double off = she == null ? 99 : flat(she, p.position()); if (off > 11) nears = 0; Move his = Body.of(p).move; leaves = she != null && his == null && (leaves || nears == 0 && off < 9.5); /* (no order of his brought him there: she comes round to him in five ticks, and out of there he needs ten; stage 3541) */ if (she == null || his instanceof Fight || knew(nears)) return null;
        Vec3 end = his instanceof Walk w ? w.end() : null; boolean there = end != null && flat(she, end) < 9.5;
        if (there && off < 9.5 && nears == 0) { nears = p.tickCount; Body.tell(p, "Where your `go` ends the dragon's head and neck can get at you: a touch of them hurts. You go on.", false); }
        if (there && (((Walk) his).through || hers(she, end, 0.1))) return null;
        if (!(leaves && off < 9.5) && !hers(she, p.position(), 0.1)) { if (there) { along(k, she, end); return null; } if (k.walk.horizontalDistanceSqr() < 1e-6 || !hers(she, p.position().add(k.walk.multiply(1, 0, 1).normalize().scale(0.6)), 0.1)) return null; k.walk = Vec3.ZERO; k.jump = false; if (nears == 0) { nears = p.tickCount; if (his instanceof Walk w) w.anew("the dragon's neck is over it"); /* (she wasn't there when he looked for it) */ } return "you stop short of the dragon's head and neck: a touch of them hurts"; }
        var clouds = Cloud.bad(p); Vec3 to = way(p.blockPosition(), 14, c -> !solid(c) && !solid(c.above()) && (solid(c.below()) || solid(c.below(2))), c -> stands(c) && (there ? !hers(she, Vec3.atBottomCenterOf(c), 0.3) : flat(she, Vec3.atBottomCenterOf(c)) > 9.5) && clouds.stream().noneMatch(x -> Cloud.has(x, Vec3.atBottomCenterOf(c), 0.8)));
        if (to == null) return null; if (there && stuck == 0) ((Walk) his).anew("the dragon's neck is over him"); /* (or his way leads him right back under it, two ticks each, for good) */ go(k, to); k.jump = to.y > p.getY() + p.maxUpStep(); if (nears == 0) nears = p.tickCount; return "you get clear of the dragon's head and neck: a touch of them hurts";
    }
    /** His way goes round her neck, and at a run he's up to half a block beside it: before that takes him in, his keys turn along her, by as little as keeps him out for the next five ticks. (He ran right by the spot he was going to and in under her; stage 3541) */
    private void along(Keys k, EnderDragon she, Vec3 end) {
        double left = p.position().subtract(end).horizontalDistance(); if (k.walk.horizontalDistanceSqr() < 1e-6) return;
        for (int a = 0; a <= 180; a = a > 0 ? -a : 15 - a) { Vec3 v = k.walk.yRot((float) Math.toRadians(a)), d = v.multiply(1, 0, 1).normalize(); if (java.util.stream.DoubleStream.of(0.5, 1, 1.5).noneMatch(t -> hers(she, p.position().add(d.scale(Math.min(t, left))), 0.1))) { k.walk = v; return; } }
    }
    /** Lava, fire, powder snow, a block he's in: the way out, till he's out. Null: none of it. */
    private String out(Keys k) {
        BlockPos at = p.blockPosition(); var she = sits(); var clouds = Cloud.bad(p); var in = clouds.stream().filter(c -> Cloud.has(c, p.position().subtract(0, p.onGround() ? 0 : Math.clamp(p.getY() - c.getY(), 0, 0.8 /* (a jump off its own floor, no more: on a rim one higher he's over it, and hops there hitting her) */), 0), fume ? 0.6 : 0.2)).findFirst().orElse(null); fume = in != null; /* (once he goes, clear of its rim: it widens, and every ten ticks it had him again, his bow half drawn) */ if (in != null && !p.isInLava()) { /* (in a jump out of it too: over it he let go of the keys, and hopped at a step one high for 8 s) */ Predicate<BlockPos> by = c -> !solid(c) && !solid(c.above()) && (solid(c.below()) || solid(c.below(2))); Vec3 to = way(at, 14, by, c -> stands(c) && !hers(she, Vec3.atBottomCenterOf(c), 0.5) && clouds.stream().noneMatch(x -> Cloud.has(x, Vec3.atBottomCenterOf(c), 0.8))); String of = "the " + Cloud.name(p, in); if (to != null) { Vec3 off = p.position().subtract(in.position()).multiply(1, 0, 1), rim = p.position().add(off.normalize().scale(in.getRadius() + 0.8 - off.length())); if (stands(BlockPos.containing(rim)) && !hers(she, rim, 0.5) && clouds.stream().noneMatch(x -> Cloud.has(x, rim, 0.7)) && straight(rim, by)) to = rim; /* (straight away from its middle: from cell to cell, middle to middle, he zigzags, up to a block less in ten ticks, and the rim was no further than that when it bit; stage 3407) */ go(k, to); k.jump = to.y > p.getY() + p.maxUpStep(); return "you get out of " + of; }
            if (p.tickCount >= noWay) { if (aside == null) aside = new Walk(in::blockPosition, in.getRadius() + 6, v -> clouds.stream().noneMatch(x -> Cloud.has(x, v, 0.8)), false).known(true); go(k, null); End e = aside.tick(p, k); if (e == null) return "you get out of " + of + ", over blocks of yours or through some"; /* (no ground out of it in reach: up on his own tower he stood in it till he was dead, 24 hits) */
            aside = null; if (!e.ok()) { noWay = p.tickCount + 40; Body.why(p, "you're in " + of + " and know no way out of it: " + e.says(), "in {}: {} (Reflex.out)", of, e.says()); } } } else aside = null;
        bath = p.isInLava() || bath && !p.onGround() && !p.isInWater() && !p.onClimbable() && !p.isPassenger(); boolean hot = bath || burns(p.level(), p.getBoundingBox()), cold = p.isInPowderSnow, comes; BlockPos hole = hot ? null : comes(at.above()), next = k.walk == null || k.walk.horizontalDistanceSqr() < 1e-6 ? at : BlockPos.containing(p.position().add(k.walk.multiply(1, 0, 1).normalize())); if (solid(next)) next = next.above(); /* (up a step) */ if (hole == null && !hot) hole = comes(at); comes = hole != null; // (bath: till he stands. In the air over it, the edge 0.3 off, his job took the keys and turned him round, three times: death 54)
        if (!hot && !comes && !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) && comes(next) != null) { go(k, Vec3.atBottomCenterOf(at)); k.sprint = k.jump = false; return "you keep off till the lava there has stopped running"; } // (a cell back from it, and his job walked him right into it as it came)
        buried = p.isInWall() || buried && !p.isPassenger() /* (what he rides stands in leaves: that's its own affair) */ && p.level().getBlockCollisions(p, p.getBoundingBox().deflate(0.01)).iterator().hasNext(); if (!buried) choked = 0; if (buried && !hot && !comes && (!p.isPassenger() || choked++ > 7 /* (a log he rides by under is past before it hurts twice) */)) return free(k, at); // (till no block is in him any more: his eyes bobbing in and out of it, this pulled him one way and his job the other, each tick; death 40)
        if ((hot || comes) && !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) || cold) { Vec3 to = way(at, 10, c -> !solid(c) && !solid(c.above()), c -> stands(c) && comes(c) == null); if (hot && stands(at)) to = Vec3.atBottomCenterOf(at); if (comes && scoop(k, hole)) { k.walk = Vec3.ZERO; k.jump = false; return "you scoop the lava at " + com.claudemod.mind.Job.xyz(hole) + " up into your bucket before it runs over you"; } if (comes && stops(k, hole)) return "you close the hole that the lava comes through"; if (to == null && !hot) return null; if (p.isInLava() && step(k, at, to == null ? null : end)) return "you set a block in the lava to climb out by"; go(k, to); if (comes) { bolts = true; k.sprint = false; k.jump = to.y > p.getY() + p.maxUpStep(); return "you get out of the way of the lava"; } k.sprint = k.jump = bath || cold; /* (beside a fire: a step, no leap) */ return hot ? "you get out of the " + (bath ? "lava" : "fire") : "you get out of the powder snow"; }
        if (!hot && falls(p, at)) { // (a column of sand over the shaft he went up in: head in it with each one he dug away, 5 health to 0.3)
            Vec3 to = way(at, 10, c -> !solid(c) && !solid(c.above()), c -> stands(c) && !falls(p, c)); if (to != null) { go(k, to); k.sprint = k.jump = false; return "you get out from under what's coming down"; }
            if (stops(k, at.above(2))) return "you hold up with a block what would come down on you";
        }
        waits = !next.equals(at) && falls(p, next); if (waits) { k.walk = Vec3.ZERO; k.jump = false; because("you let what's falling there come down first"); } // (nor in under it from beside: he lets it come down first)
        return null;
    }
    /** With less he doesn't leave the surface to dive, with that he's clear of what he has heard about his breath. Over what `breath` tells him at with the air right over him. */
    static final int HALF = 150;
    /** No air: the way to it, when it's just enough. What he orders once he knows how it stands with this breath goes, and after a `stop` he has 5 s to say what instead. (Death 6, 12-23 23:02: the way out, the ice over him, a column up to it, all three right, and this took him off each) */
    private String breath(Keys k) {
        Job j = Job.on(p), was = Job.last(p); boolean bides = !k.gasp /* (his way asks for the breath itself) */ && since > 0 && j == null && was != null && was.end == null && was.ended >= since && p.tickCount - was.ended < 100, obeys = !k.gasp && (p.tickCount < free || knew(since));
        if (k.top && p.getAirSupply() > 60) up = false; // (he gets the rest of it on his way)
        if (!p.isUnderWater() || p.hasEffect(net.minecraft.world.effect.MobEffects.WATER_BREATHING)) { trail.clear(); trail.add(BlockPos.containing(p.getEyePosition())); said = Integer.MAX_VALUE;
            if (p.getAirSupply() >= (up ? p.getMaxAirSupply() : HALF)) since = 0; /* (what he ordered knowing of that breath was for that dive: run 7, 12-24 15:24, he fetched salmon with the next one, and nothing turned him round) */ if (obeys || bides || !up || since == 0 || p.onGround()) { up = false; return null; }
            k.jump = true; k.sneak = false; if (k.look != null && k.look.y < p.getEyeY()) k.look = null; because("you stay at the top till your breath is full"); return null; // (his way goes on, along the top, till his breath is full; a tick out of the water as he bobs isn't the end of it)
        }
        BlockPos eye = BlockPos.containing(p.getEyePosition()); int been = trail.indexOf(eye); if (been >= 0) trail.subList(been + 1, trail.size()).clear(); else if (!trail.isEmpty()) trail.add(eye);
        if (!k.gasp && k.airs > 0 && p.getAirSupply() > (up ? k.airs + 30 : 1.1 * k.airs)) { up = false; return null; } // (up: once it has him it keeps him, or it and his way swap from tick to tick. A tenth over, no fixed 1.5 s: 50 blocks under ice take 13 of his 15 s, and with half a second lost he was turned round at the 21st, at each dive anew. His way ahead gets him to air in time. By the air behind him alone he was turned round half a breath out, three times: the river's bank 6 s ahead, 8 s of breath, and back down into the flooded shaft)
        boolean flat = Keys.fit(p); int each = flat ? 6 : 10; // (ticks for a block: lying flat at a sprint, or upright)
        if (air == null || p.tickCount - looked > 4 || airS > 1 && air.subtract(p.position()).horizontalDistance() < 0.4 && !Vec3.atBottomCenterOf(airAt).multiply(1, 0, 1).equals(air.multiply(1, 0, 1)) /* (over the next cell and not there yet: with no key held for a tick he came upright, and it took him ten to be as fast again) */) { looked = p.tickCount; // (straight up first: he sees that far through water, and nothing is surer; death 41: the nearest air was a cave under the lake's bed)
            BlockPos top = eye; while (!solid(top) && top.getY() - eye.getY() < 64 && !p.level().getFluidState(top).isEmpty()) top = top.above(); boolean clear = !solid(top) && p.level().getFluidState(top).isEmpty(); air = clear ? Vec3.atBottomCenterOf(top) : null; airS = top.getY() - eye.getY(); airAt = top;
            if (!clear || airS * each > p.getAirSupply()) { Vec3 by = way(eye, 40, c -> !solid(c) && (flat || !solid(c.below())), c -> !solid(c) && p.level().getFluidState(c).isEmpty()); if (by != null && (!clear || steps < airS)) { air = by; airS = steps; airAt = end; } }
        }
        BlockPos last = trail.isEmpty() ? null : trail.get(0); if (air == null && last != null && !solid(last) && p.level().getFluidState(last).getHeight(p.level(), last) < 0.9 /* (its top, or thin water: his head was out of that) */ && trail.stream().noneMatch(this::solid)) { air = Vec3.atBottomCenterOf(trail.get(Math.max(0, trail.size() - 3))); airS = trail.size(); airAt = last; } // (the way he came, however far: in a wide lake the look round him ends after 6000 cells, some 12 blocks)
        if (air == null) {
            if (p.getAirSupply() <= said) { said = p.getAirSupply() > 100 ? 100 : -100; Body.tell(p, "You're under water, and there's no air you could get to that you know of. Your breath lasts " + Math.max(0, p.getAirSupply() / 20) + " s more." + (last == null ? "" : " The last you had was at " + Fight.at(Vec3.atLowerCornerOf(last)) + ", " + Math.round(Math.sqrt(last.distSqr(eye))) + " off: the way back to it is shut."), true); }
            // a block stands where his eyes came through: he breaks it, the one nearest to him first
            if (obeys || bides && p.getAirSupply() > 100) return null; BlockPos shut = null; for (BlockPos c : trail) if (solid(c)) shut = c; if (shut == null || p.tickCount < noAir) return null; if (back == null || !shut.equals(shuts)) { back = new Dig(shuts = shut).way(); }
            String it = "the " + Way.name(p.level().getBlockState(shut)) + " at " + Fight.at(Vec3.atLowerCornerOf(shut)); go(k, null); End e = Body.of(p).by(Order.BODY, () -> back.tick(p, k)); if (e == null || e.ok()) return "you break " + it + ", which shuts you off from the air";
            back = null; noAir = p.tickCount + 40; Body.why(p, it + " shuts you off from the air, and you can't get it out of the way: " + e.says(), "{} shuts him off from the air: {} (Reflex.out)", it, e.says()); return null;
        }
        back = null; String lid = solid(eye.above()) ? " Right over your head is " + Way.name(p.level().getBlockState(eye.above())) + "." : ""; int has = p.getAirSupply(), need = airS * each + 30; BlockPos feet = airAt.below(); String there = solid(feet) ? "at " + Fight.at(Vec3.atLowerCornerOf(airAt)) : "over " + Fight.at(Vec3.atLowerCornerOf(feet)); /* (where he can `go` for it: that spot is for his head) */ if (!up && has > need && j != null && p.tickCount - j.began < 10) return null; // (his way is still being looked for)
        if (!k.gasp && k.airs > 0 && k.airs <= airS * each) { up = false; return null; } // (the air ahead of him is the nearer one: with 8.6 s of breath he turned round 7 s before the end of the ice, and swam 7 s back)
        if (since == 0 && (k.gasp || has <= need + 100)) { // (5 s before it's just enough: he takes 3 to 5 to answer)
            since = p.tickCount; double left = Body.of(p).left(); if (!k.gasp) Body.tell(p, "You're under water with breath for " + has / 20 + " s. The nearest air you know of is " + there + ", about " + Math.max(1, airS * each / 20) + " s from here." + lid + (j == null ? "" : " Job " + j.id + " (" + j.what + ") doesn't get you to any in time, as far as your body can tell" + (left < 0 ? "" : ", and takes about " + Math.round(left / 20) + " s more") + ".") + (has > need ? " Once it's just enough your body swims there by itself" : " Your body swims there now, by itself") + ". What you order from here on goes first.", true);
        }
        if (knew(since) && k.airs == 0 && has <= need && late != since) { late = since; Body.tell(p, "Your breath only just lasts back to the nearest air you know of, " + there + ": about " + Math.max(1, airS * each / 20) + " s from here, breath for " + has / 20 + " s." + lid + " Your order goes first, so your body doesn't turn back by itself.", true); } // (where it would have turned, had he said nothing)
        if (obeys || (bides || !up && !k.gasp) && has > need) { up = false; return null; } // (he bides his next word only as long as his breath lasts for it: stopped with 2 s left, he hung under the sand over him for 3 s and 10 health, the air a second away; main, 12-26 21:46)
        if (!up) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] for air: {} ticks of breath, {} to the air on his way (0: none he knows), {} back, at {} (Reflex.breath)", has, k.airs, airS * each, p.position());
        if (!up || airS < best) { up = true; best = airS; nearer = p.tickCount; }
        if (p.tickCount - nearer > 40) { nearer = p.tickCount; if (j != null) free = p.tickCount + 40; Body.tell(p, "Your body swims for the air " + there + " and has got no nearer to it for 2 s, " + airS + " blocks off. Breath for " + Math.max(0, has / 20) + " s." + (j == null ? "" : " Job " + j.id + " has its turn for 2 s.") + " What you order goes first.", true); } // (death 6: 17 s against a ledge, and nothing noticed)
        if (p.tickCount < free) return null; go(k, air); if (k.walk.length() < 0.1) k.walk = Vec3.ZERO; Walk.dive(p, k, air.y + (p.getEyeHeight() < 1 ? 0.2 : -0.92) /* (that cell is for his eyes: upright his feet are one lower. Death 65: his head against the ice, 13 s. Straight down he presses no W and comes upright, however fit) */ - p.getY() - 3.2 * p.getDeltaMovement().y); k.sneak &= !p.onGround(); /* (or it keeps him from stepping off the rim of the hole he's to go down) */ return "you swim for air, " + there + (airAt.getY() > eye.getY() ? ", " + (airAt.getY() - eye.getY()) + " up" : "");
    }
    /** That source into an empty bucket of his. False: it's none, he has no such bucket, or it's out of his hand's reach. */
    private boolean scoop(Keys k, BlockPos at) {
        int e = find(s -> s.is(Items.BUCKET)); Vec3 it = Vec3.atCenterOf(at); if (e < 0 || !p.level().getFluidState(at).isSource() || it.distanceTo(p.getEyePosition()) > p.blockInteractionRange() - 0.1 || !Keys.open(p, p.getEyePosition(), it)) return false;
        k.work = null; k.hit = null; k.slot = e; k.look = it; k.exact = true; k.use = p.getInventory().selected == e ? InteractionHand.MAIN_HAND : null; return true;
    }
    /** A block of his in there, where lava or sand would come in on him. False: none on him, or he can't click it. */
    private boolean stops(Keys k, BlockPos hole) {
        int slot = Walk.block(p, Walk::builds); var h = slot < 0 || Place.in(p, hole) != null ? null : Place.click(p, p.getEyePosition(), hole, p.getInventory().getItem(slot), s -> true); if (h == null) return false;
        go(k, null); k.walk = Vec3.ZERO; k.jump = false; Place.set(p, k, h, slot, u -> { }); return true;
    }
    /** In lava with its edge more than one over the surface: no swim lifts him that far, so a block of his goes in beside him where he gets up from it. With no way out near the block alone will do: he stands on it, out of the lava. False: he can swim out, no block, or no such spot here. */
    private boolean step(Keys k, BlockPos at, BlockPos dry) {
        BlockPos top = at; while (p.level().getFluidState(top.above()).is(FluidTags.LAVA)) top = top.above(); int slot = Walk.block(p, Walk::builds); boolean near = dry != null && Math.abs(dry.getX() - at.getX()) + Math.abs(dry.getZ() - at.getZ()) <= 2 /* (0.8 a second in there: with the shore 5 off he burned to death on it) */, mine = false; if (slot < 0 || near && dry.getY() <= top.getY() + 1) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos up = top.relative(d), c = held(up) ? up : up.below(); /* (two deep it goes on the bed first: at the top there was nothing to click it on, he heard he was setting one and burned; stage 3517) */ if (!held(c) || solid(up) || solid(up.above()) || solid(up.above(2)) || near && Direction.Plane.HORIZONTAL.stream().noneMatch(h -> stands(up.above(2).relative(h)))) continue;
            if (Place.in(p, c) != null) { if (!mine) { mine = true; go(k, null); k.walk = p.position().subtract(Vec3.atCenterOf(c)).multiply(1, 0, 1); k.jump = true; } continue; } // (he's in it himself: off it first)
            var h = Place.click(p, p.getEyePosition(), c, p.getInventory().getItem(slot), s -> true); if (h == null) continue; go(k, null); k.walk = Vec3.ZERO; k.jump = true; Place.set(p, k, h, slot, n -> { }); return true; }
        return mine;
    }
    private boolean held(BlockPos c) { for (Direction d : Direction.values()) if (solid(c.relative(d))) return true; return false; }
    /** Fire, a lit campfire or lava in there: his box has to touch it, not his middle, and as exactly as the game has it: half a centimetre in it burns him. */
    static boolean burns(net.minecraft.world.level.Level l, AABB b) { return l.getBlockStates(b.deflate(1e-5)).anyMatch(s -> s.is(net.minecraft.tags.BlockTags.FIRE) || net.minecraft.world.level.block.CampfireBlock.isLitCampfire(s) || s.getFluidState().is(FluidTags.LAVA)); }
    /** Sand, gravel, an anvil on its way down to that cell, or about to be: there's nothing under it any more. */
    static boolean falls(ClaudeEntity p, BlockPos c) {
        var l = p.serverLevel(); BlockPos q = c; while (q.getY() - c.getY() < 64 && l.getBlockState(q).getCollisionShape(l, q).isEmpty()) q = q.above(); var b = l.getBlockState(q).getBlock();
        return q.getY() > c.getY() && b instanceof net.minecraft.world.level.block.Fallable && l.getBlockTicks().hasScheduledTick(q, b) || !l.getEntitiesOfClass(net.minecraft.world.entity.item.FallingBlockEntity.class, new AABB(c).expandTowards(0, Math.max(0, q.getY() - c.getY() - 1), 0)).isEmpty();
    }
    /** Where lava comes from into that cell: beside or over it, enough of it to go on, and still running (settled, it has no tick waiting). null: from nowhere. */
    private BlockPos comes(BlockPos c) {
        if (solid(c)) return null; var l = p.serverLevel(); int less = l.dimensionType().ultraWarm() ? 1 : 2; for (Direction d : Direction.values()) { BlockPos n = c.relative(d); var f = l.getFluidState(n); if (d != Direction.DOWN && f.is(FluidTags.LAVA) && (d == Direction.UP || f.getAmount() > less) && l.getFluidTicks().hasScheduledTick(n, f.getType())) return n; } return null;
    }
    /** There is air for him: he has his head in it, or knows a way to some. */
    boolean breathes() { return !p.isUnderWater() || air != null; }
    /** The cells his eyes have come through since his last breath, that one first. */
    private final java.util.List<BlockPos> trail = new java.util.ArrayList<>();
    private boolean waits; private int said = Integer.MAX_VALUE; private boolean up, bath; private Vec3 air; private int airS, steps, looked; private BlockPos end, airAt;
    /** By the keys of a way of his own. */
    private void by(Keys k, Keys to) { keeps = true; go(k, null); k.walk = to.walk; k.jump = to.jump; k.sprint = to.sprint; k.sneak = to.sneak; k.look = to.look; k.work = to.work; k.floor = to.floor; k.on = to.on; }
    private void go(Keys k, Vec3 to) { k.work = k.floor = null; k.use = null; k.hit = null; k.look = null; k.sprint = true; k.sneak = false; if (to != null) k.walk = to.subtract(p.position()).multiply(1, 0, 1); }
    private boolean solid(BlockPos c) { return !p.level().getBlockState(c).getCollisionShape(p.level(), c).isEmpty(); }
    private boolean stands(BlockPos c) { var s = p.level().getBlockState(c); return !solid(c) && !solid(c.above()) && solid(c.below()) && p.level().getFluidState(c).isEmpty() && !s.is(net.minecraft.tags.BlockTags.FIRE) && !s.is(Blocks.POWDER_SNOW) && !p.level().getBlockState(c.below()).is(Blocks.MAGMA_BLOCK); }
    /** What fills part of the cell he's in keeps him from leaving it on that side: a slab over his eyes, a door beside him. */
    private boolean shut(BlockPos in, Direction d) { Vec3 at = in.equals(BlockPos.containing(p.getEyePosition())) ? p.getEyePosition() : p.position().add(0, 0.01, 0); var hit = p.level().getBlockState(in).getCollisionShape(p.level(), in, net.minecraft.world.phys.shapes.CollisionContext.of(p)).clip(at, at.relative(d, 1), in); return hit != null && !hit.isInside(); } // (one he's in the middle of doesn't hold him)
    /** The next step of the shortest way from there to such a cell, the way through such cells, all of them seen; null: none that near. `steps`: how many. */
    private Vec3 way(BlockPos a, int max, Predicate<BlockPos> through, Predicate<BlockPos> goal) {
        Way known = new Way(p); Map<BlockPos, BlockPos> back = new HashMap<>(); java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); back.put(a, a); q.add(a);
        while (!q.isEmpty() && back.size() < 6000) { BlockPos c = q.poll();
            if (!c.equals(a) && goal.test(c)) { end = c; steps = 0; BlockPos s = c, side = null; for (BlockPos u = c; !u.equals(a); u = back.get(u)) { s = u; steps++; if (u.getX() != a.getX() || u.getZ() != a.getZ()) side = u; } if (side != null && !through.test(new BlockPos(side.getX(), s.getY(), side.getZ()))) side = null; /* (still rock there: he lay on its edge and pushed, over a shaft one wide, till he drowned. Death 6) */ return new Vec3((side == null ? s : side).getX() + 0.5, s.getY(), (side == null ? s : side).getZ() + 0.5); } // (up and across at once: both are slow in there)
            for (Direction d : Direction.values()) { BlockPos n = c.relative(d); if (back.containsKey(n) || n.distManhattan(a) > max || c.equals(a) && shut(a, d) || !through.test(n) && !goal.test(n) || known.cell(n.getX(), n.getY(), n.getZ()).kind == Way.Kind.UNSEEN || !Body.of(p).seen.knows(n) && !known.sees(n.getX(), n.getY(), n.getZ()) /* (another now than he saw it, and he doesn't know) */) continue; back.put(n, c); q.add(n); } }
        return null;
    }
    /** Straight there through such cells, as wide as he is. */
    private boolean straight(Vec3 to, Predicate<BlockPos> by) { for (double t = 0; t <= 1; t += 0.05) for (int i = 0; i < 4; i++) if (!by.test(BlockPos.containing(p.position().lerp(to, t).add((i & 1) * 0.58 - 0.29, 0, (i >> 1) * 0.58 - 0.29)))) return false; return true; }
    private static final double[] FEET = {0, -0.25, 0.25};
    private int grab;
    /** Slipped or thrown off, a fall under him that hurts, and a ladder or a vine in reach of his keys: onto it, by the quickest. (12-27 11:51: 13.7 down past the vine he had come from, a tenth of a block beside it.) */
    private boolean grabs(Keys k) {
        if (k.drops || k.his || p.onGround() || p.isInWater() || p.onClimbable() || p.isPassenger() || p.isFallFlying() || p.getAbilities().flying || p.getDeltaMovement().y >= 0 || p.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING)) return false;
        Ghost z = new Ghost(p); Vec3 way = k.walk.horizontalDistanceSqr() < 1e-6 ? null : k.walk.multiply(1, 0, 1).normalize(), to = null; for (int t = 0; t < 100 && !z.ground && !z.water && !z.climbs; t++) z.tick(way, false, k.sprint);
        if (z.climbs || z.water || z.ground && z.landed <= p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE)) return false; int best = 40; boolean fast = false;
        for (int i = 0; i < 8; i++) for (boolean run : new boolean[] {false, Keys.canSprint(p)}) { Vec3 dir = new Vec3(Way.DX[i], 0, Way.DZ[i]).normalize(); z = new Ghost(p); for (int t = 1; t < best && !z.ground && !z.water; t++) { z.tick(dir, false, run); if (z.climbs) { best = t; to = dir; fast = run; } } }
        if (to == null) return false; if (p.tickCount > grab + 20) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] falling at {} going {}, he can catch hold in {} ticks (Reflex.grabs)", p.position(), p.getDeltaMovement(), best); grab = p.tickCount;
        k.walk = to; k.sprint = fast; k.jump = k.sneak = k.exact = false; k.hit = null; k.work = null; k.use = null; return true;
    }
    /** Falling farther than his legs take, a bucket of water on him: poured where he comes down as that is in reach, scooped up again. */
    private String fall(Keys k) {
        if (poured != null) { if (find(s -> s.is(Items.BUCKET)) < 0 || !p.level().getFluidState(poured).isSource()) { poured = null; return null; } if (!p.isInWater() && !p.onGround()) return null; // (beside it too: he came down on the edge, let it lie, and it was the only water in the End; stage 3409)
            if (p.tickCount > wet + 60 || !scoop(k, poured)) { Body.tell(p, "The water you poured under your fall is still at " + com.claudemod.mind.Job.xyz(poured) + ", and your bucket is empty.", true); poured = null; return null; } return "you take your water up again"; }
        if (grabs(k)) return "you catch hold beside you as you fall";
        if (p.onGround() || p.isInWater() || p.getDeltaMovement().y > -0.6 && p.fallDistance < 3 /* (thrown again in mid-fall he's slow, and what he fell before counts) */ || p.onClimbable()) return null;
        Vec3 way = k.walk.horizontalDistanceSqr() < 1e-6 ? null : k.walk.multiply(1, 0, 1).normalize(), under = null; Ghost z = new Ghost(p); int left = 0; boolean lava = false; // (all three go where he comes down, not where he is: thrown by her wings he poured it under himself and came down a block and a half farther on, death 5 of 12-24, stage 3422)
        while (left < 100 && !z.ground && !z.water && !lava) { z.tick(way, false, k.sprint); left++; if (under == null && z.at.y < p.getBlockY()) under = z.at; lava = p.level().getFluidState(BlockPos.containing(z.at)).is(FluidTags.LAVA); }
        int w = p.level().dimensionType().ultraWarm() ? -1 : find(s -> s.is(Items.WATER_BUCKET)); double takes = z.landed - p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE); boolean kills = lava ? !p.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) : w < 0 && z.ground && takes >= Math.max(6, p.getHealth() - 4);
        if (kills && under != null && stops(k, BlockPos.containing(under.x, p.getBlockY() - 1, under.z))) return "you set a block under your feet as you fall"; // (against the wall he falls along: in the lava it's too late, he sinks 3 and comes up at 0.8 a second, and then he burns for 15 more; 12-24, 08:10:48)
        if (takes <= 1 || lava || !z.ground) return null;
        if (w < 0) { // (a pearl is down there before him and takes 5, whatever the fall would: thrown off his tower in the End, 23 down, he died with 20 health and two of them in his pack, death 11 of 12-24)
            w = pearl(); Vec3 to = w < 0 || p.getY() - z.at.y > 12 || !kills ? null : flight(p.getEyePosition().subtract(0, 0.1, 0), z.at, left); if (to == null) return null;
            k.slot = w; k.look = p.getEyePosition().add(to); k.exact = true; k.hit = null; k.work = null; k.use = p.getInventory().selected == w ? InteractionHand.MAIN_HAND : null; return "you throw a pearl under your fall: that takes 5, the fall " + Math.round(takes);
        }
        k.slot = w; k.look = z.at; k.exact = true; k.hit = null; k.work = null; k.use = null;
        AABB lies = p.getBoundingBox().move(z.at.subtract(p.position())); if (p.getInventory().selected == w && left <= 2 /* (a blow till then would take him elsewhere) */) for (double dx : FEET) for (double dz : FEET) {
            Vec3 to = z.at.add(dx, -0.01, dz); var h = Dig.clip(p, p.getEyePosition(), to); BlockPos at = h.getBlockPos().relative(h.getDirection());
            if (poured == null && h.getType() != net.minecraft.world.phys.HitResult.Type.MISS && h.getLocation().distanceTo(p.getEyePosition()) < p.blockInteractionRange() - 0.1 && new AABB(at).intersects(lies)) { k.look = h.getLocation(); k.use = InteractionHand.MAIN_HAND; poured = at; wet = p.tickCount; } }
        return "you pour water under your fall";
    }
    /** The shortest way on foot that gets him that far from it (a direction chosen anew each tick had him dither before a hillside while the fuse burned). False: there is none, he's down a hole or it leads past what he's backing off from, and he has to stand (pressed to its wall, back off, he let a zombie beat him to death). */
    private boolean away(Keys k, Entity e, double r) {
        if (leaps()) return keeps = true;
        if (p.tickCount < shut) return false; if (r > 7 && breaks(k)) { keeps = true; return true; } if (run == null || far != r || (r > 7 ? how < 2 && !run.full.containsAll(after()) : !run.full.contains(e))) { round = false; run = off(e, r, e instanceof Creeper ? 2 : r > 7 ? 0 : 1); } from = e; far = r; // (one way off, kept till he's there, another one joins them or it's shut: made anew each time another one was the nearest, he swam on the spot between two guardians, death 36)
        Keys to = new Keys(); End end = run.tick(p, to); if (end == null && !round && ahead(to, r)) { round = true; run = off(e, r, 0); end = run.tick(p, to = new Keys()); } while (end != null && !end.ok() && how < 2) { run = off(e, r, how + 1); end = run.tick(p, to); } if (end != null) run = null; if (r > 7) tight = how > 0; // (only off from it first: the shortest way to 20 off led him back into an archer's sight, death 27)
        if (end != null && !end.ok() || ahead(to, r)) { shut = p.tickCount + 20; run = null; return false; } // (past a lit creeper is right: it stands still, and burns on whether he goes or not)
        if (duel != null && to.walk.lengthSqr() < 1e-6 && !to.jump && to.work == null) return false; // (still looking for it: he fights on)
        by(k, to); return true;
    }

    /** To where all that are after him now are that far off. 0: ten farther, or they've come after him by the time he's there, and he stands and looks for the next bit; 1: just that; 2: no such way, so past them, and off from that one and all that can go off (from one creeper he ran right up to the next, it lit, and back: death 46). */
    private Walk off(Entity e, double r, int how) { this.how = how; double clear = how == 0 ? r + 10 : r; java.util.List<Entity> all = new java.util.ArrayList<>(how == 2 || r <= 7 ? onHim(24).stream().filter(m -> m instanceof Creeper).toList() : after()); if (!all.contains(e)) all.add(e); Walk w = new Walk(e::blockPosition, clear + 5, v -> r > 7 ? safe(v, all, clear, how > 0) : all.stream().allMatch(m -> !m.isAlive() || v.distanceTo(m.position()) > clear), true); w.full = all; w.past = how == 2; w.wide = round; /* (looked for once more just the same, it was the same way, and he stood; main, 12-26) */ return w; }
    private int how; private boolean round;
    /** What somebody built stands where its blast gets at it: five off, nine for a charged one. Behind his shield he'd be fine and the wall gone; more than seven off, or out of its sight, it goes out and comes after him. (Looked at once for each place it lights at; stage 3542) */
    private boolean homes(Entity m) { if (!m.blockPosition().equals(lights)) { lights = m.blockPosition(); int r = m instanceof Creeper c && c.isPowered() ? 9 : 5; homes = BlockPos.betweenClosedStream(lights.offset(-r, -r, -r), lights.offset(r, r, r)).anyMatch(q -> com.claudemod.entity.life.Owners.made(p, q)); } return homes && Perception.known(p, net.minecraft.world.entity.player.Player.class, m.getBoundingBox().inflate(16), x -> x != p && x.canBeSeenAsEnemy()).isEmpty() /* (out of his sight it goes for whoever else is there) */; }
    private BlockPos lights; private boolean homes;
    /** Whom he backs off from: all that are after him, or only those that shoot, when it's only their shots he can't stand up to. */
    private java.util.List<Mob> after() { var all = onHim(24); if (!dies) all.removeIf(m -> !shoots(m) && !vain(m)); return all; }
    /** Standing there none of them gets at him: that far off, or it can't see him there (out of sight for 3 s the game's mobs give up), and one that has to come up to him would take those 3 s. In water he's no faster than it: that's a way, no hiding place (husks came to him under a bank, stage 3512). */
    boolean safe(Vec3 v, java.util.List<? extends Entity> all, double clear, boolean tight) { return all.stream().allMatch(e -> { double d = v.distanceTo(e.position()); return !e.isAlive() || d > clear || e instanceof Mob m && (shoots(m) ? tight || d > 8 : d > 8 && !wet(v)) && !Keys.open(p, eye(m), v.add(0, 1.62, 0)); }); }
    /** Its eyes, where he sees it or last had it. */
    Vec3 eye(Mob m) { return eyes.computeIfAbsent(m, x -> { Vec3 at = p.sees(m) ? null : Perception.believedAt(p, m); return (at == null ? m.position() : at).add(0, m.getEyeHeight(), 0); }); }
    private final Map<Mob, Vec3> eyes = new HashMap<>(); private boolean tight; // (tight: no better cover than one it soon comes round)
    /** One of them stands where he's going. (One more look for a way round it, then it's no way off.) */
    private boolean ahead(Keys to, double r) { return r > 7 && onHim(4).stream().anyMatch(m -> to.walk.dot(m.position().subtract(p.position())) > 0); }

    /** No way off from one that's lit: a block of his into the line between them. It goes out when it can't see him, and what lies behind a block isn't hurt. False: no block on him, or no spot for one. */
    private boolean shuts(Keys k, Mob m) {
        int slot = cover(); boolean seen = false; for (Vec3 to : new Vec3[] {m.position().add(0, 0.1, 0), m.getEyePosition()}) for (double y : new double[] {p.getEyeHeight(), 0.9, 0.1}) {
            Object at = net.minecraft.world.level.BlockGetter.traverseBlocks(p.position().add(0, y, 0), to, p, (g, q) -> { BlockPos c = q.immutable(); return solid(c) ? "" : slot < 0 || Place.in(p, c) != null ? null : Place.click(p, p.getEyePosition(), c, p.getInventory().getItem(slot), s -> true); }, g -> true);
            if (at instanceof net.minecraft.world.phys.BlockHitResult h) { go(k, null); k.walk = Vec3.ZERO; k.jump = false; Place.set(p, k, h, slot, n -> { if (n > 0) Body.of(p).cover.put(h.getBlockPos().relative(h.getDirection()), p.tickCount); }); does = "there's no way off from it: you set a block between it and you"; return true; } seen |= at != ""; }
        if (seen) return false; go(k, null); k.walk = Vec3.ZERO; k.jump = false; does = "you wait behind your block till it's out"; return true;
    }

    /** No spot he can click for that block: out over the edge to that side, crouched, till he sees the face it goes on; that one set, back off it, and the next goes on top. False: no block on him, or it's no use. */
    private boolean leans(Keys k, Mob m) {
        if (cover() < 0 || lean > 40) return false; if (lean++ == 0) stood = p.blockPosition();
        Vec3 to = m.position().subtract(Vec3.atBottomCenterOf(stood)).multiply(1, 0, 1), back = Vec3.atBottomCenterOf(stood).subtract(p.position()).multiply(1, 0, 1); boolean set = solid(stood.relative(Direction.getNearest(to.x, 0, to.z)).below()); if (set && back.length() < 0.1) { lean = 0; return false; }
        go(k, null); k.walk = (set ? back : to).normalize(); k.sprint = k.jump = false; k.sneak = true; return true;
    }
    private int lean; private BlockPos stood;
    /** Two or more at him: out between them at a run, the one of sixteen ways on which they're at him for the fewest ticks and he ends up furthest from them, each of them coming at him meanwhile. False: no crowd, or no way that gets him on and out of their reach (in a nook the furthest from them was its corner, and he pressed into that; death 31), or they'd only get at him by it. */
    private boolean breaks(Keys k) {
        var crowd = onHim(4); if (crowd.size() < 2 || p.isInWater()) return false;
        boolean touched = crowd.stream().anyMatch(m -> m.isWithinMeleeAttackRange(p)); Vec3 best = null; double least = 1e9; for (int i = 0; i < 16; i++) { Vec3 way = Vec3.directionFromRotation(0, i * 22.5f); Ghost z = new Ghost(p); Vec3[] at = crowd.stream().map(Mob::position).toArray(Vec3[]::new); double cost = 0, near = 99; boolean floor = true, free = true;
            for (int t = 1; t <= 16 && floor; t++) { z.tick(way, false, Keys.canSprint(p)); if (t % 4 == 0) floor = Fight.floor(p, z.at); near = 99; free = true;
                for (int n = 0; n < at.length; n++) { Mob m = crowd.get(n); Vec3 to = z.at.subtract(at[n]).multiply(1, 0, 1); double d = to.length(); at[n] = at[n].add(to.normalize().scale(Math.min(d, Math.pow(m.getAttributeValue(Attributes.MOVEMENT_SPEED), 2) * 2.16))); near = Math.min(near, d); if (d < m.getBbWidth() / 2 + 1.13) { cost++; free = false; } } }
            if (floor && free && (touched || cost == 0) && z.at.distanceTo(p.position()) > 2 && cost - near * 2 < least) { least = cost - near * 2; best = way; } }
        if (best == null) return false; go(k, null); run = null; k.walk = best; k.sprint = Keys.canSprint(p); k.jump = k.sneak = false; k.look = p.getEyePosition().add(best.scale(4)); return true;
    }

    // ---- his pack ----
    private int find(Predicate<ItemStack> which) { return Place.slot(p, which); }
    /** The slot of what hits that one hardest a second (null: anyone); what's in his hand if nothing beats it. */
    /** With that in his right hand the button goes on to what's in his left: it does nothing of its own in the air (Minecraft.startUseItem). */
    private static boolean passes(ItemStack s) { try { return s.isEmpty() || s.getFoodProperties(null) == null && s.getItem().getClass().getMethod("use", net.minecraft.world.level.Level.class, net.minecraft.world.entity.player.Player.class, InteractionHand.class).getDeclaringClass() == net.minecraft.world.item.Item.class; } catch (NoSuchMethodException e) { throw new IllegalStateException(e); } }
    static int weapon(ServerPlayer p, Entity at) {
        int mace = at == null ? -1 : Keys.smash(p, at); if (mace >= 0) return mace;
        int best = p.getInventory().selected; double most = dps(p, p.getMainHandItem(), at) + 0.01; for (int i : Place.SLOTS) { double d = dps(p, p.getInventory().getItem(i), at); if (d > most) { most = d; best = i; } }
        return best;
    }
    private static double dps(ServerPlayer p, ItemStack s, Entity at) {
        double[] v = {1, 4}; s.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (a, m) -> { if (m.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) { if (a.is(Attributes.ATTACK_DAMAGE)) v[0] += m.amount(); else if (a.is(Attributes.ATTACK_SPEED)) v[1] += m.amount(); } });
        return net.minecraft.world.item.enchantment.EnchantmentHelper.modifyDamage(p.serverLevel(), s, at == null ? p : at, p.damageSources().playerAttack(p), (float) v[0]) * Math.min(v[1], 2);
    }
    /** His body's own meal: his mind didn't order it, so it's told, with the next thing he hears; the last one at once: without food he doesn't heal. */
    private Keys meal; private int fed;
    static { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) -> {
        if (!(e.getEntity() instanceof ClaudeEntity g) || g.body == null || g.body.keys == null || g.body.keys != g.body.reflex.meal) return; var item = e.getItem().getItem();
        String food = Stacks.id(item) + ": food " + g.body.reflex.fed + " -> " + g.getFoodData().getFoodLevel(); var rest = Place.has(g).stream().filter(s -> s.getFoodProperties(g) != null).toList();
        if (rest.stream().anyMatch(s -> feeds(s, g))) Body.tell(g, "You ate a " + food + ", " + g.getInventory().countItem(item) + " left.", false);
        else Body.tell(g, "You ate your last meal, a " + food + ". Nothing to eat left on you" + (rest.isEmpty() ? "" : " but " + rest.stream().map(Stacks::say).collect(java.util.stream.Collectors.joining(", "))) + ".", true);
    }); }
    /** It fills him and does nothing else, by the item's own data: no effect goes with it, nor is it there for one who isn't hungry either (a golden apple, chorus fruit, a stew nobody knows). By the data of its kind too: a mod may write other data on the one he holds, and gives the poison by its code (a pufferfish he had caught, 19 of his 20 health). The omen's bottle says so only by what it carries. shortcut: an effect that's in no data can't be told from a meal; his own record (FoodLog) has it, once that no longer puts it down to the food when he burned by chance. */
    public static boolean feeds(ItemStack s, LivingEntity who) { var f = s.getFoodProperties(who); var kind = s.getItem().components().get(net.minecraft.core.component.DataComponents.FOOD); return f != null && f.effects().isEmpty() && (kind == null || kind.effects().isEmpty()) && !f.canAlwaysEat() && !s.has(net.minecraft.core.component.DataComponents.OMINOUS_BOTTLE_AMPLIFIER); }
    /** Down to six, nothing on him, and something there his body eats by itself: what his own hands are at waits that long. */
    boolean hungers() { return eats && (!p.isUsingItem() || meal != null && meal == Body.of(p).keys) /* (a bow he draws would go off) */ && p.getFoodData().getFoodLevel() <= 6 && p.tickCount - last > QUIET && !Window.up(p) && meal(false) >= 0; }
    /** Better cooked than as it is, by the game's own recipes. shortcut: asked once for each item, a /reload that changes its recipe isn't noticed. */
    private boolean cooks(net.minecraft.world.item.Item raw) { var done = com.claudemod.director.ClaudeLife.cookedFood((net.minecraft.server.level.ServerLevel) p.level(), raw); return done != null && new ItemStack(done).getFoodProperties(p).nutrition() > new ItemStack(raw).getFoodProperties(p).nutrition(); }
    private final java.util.Map<net.minecraft.world.item.Item, Boolean> raw = new java.util.HashMap<>();
    /** Hungry and nothing on him: a bite of what fits best and does nothing else. */
    private void meal(Keys k) {
        boolean bites = meal != null && meal == Body.of(p).keys && p.isUsingItem(), wet = p.isInWater(), drop = false; // (what he has begun to eat he finishes, before his next leap, block or dig: each let go of it, and he began anew in mid-air, where no leap reaches at a fifth of his pace: 57 s in a hole, one carrot. Stage 3982)
        if (!bites && !p.onGround() && !wet && !p.isPassenger() && !p.onClimbable()) return;
        if (k.walk.lengthSqr() > 1e-6 || k.jump) for (int i = 0; i < 8; i++) drop |= !Fight.ground(p, p.position().add(Vec3.directionFromRotation(0, i * 45).scale(1.5))); if (drop && !bites) return; // (on his way past a drop or lava: he eats before it or after)
        var she = sits(); if (she != null && flat(she, p.position()) < 9.5) return; // (her head comes round to him in a second: he ate under it, "nothing is on you"; speedrun 12-26, death 16, stage 3541)
        if (!eats || Window.up(p) || k.use != null || k.hit != null || !bites && (k.exact || p.getFoodData().getFoodLevel() >= (p.fishing == null ? 20 : 7)) /* (his line is gone once his rod leaves his hand: down to six before that) */) return; int in = p.getInventory().selected, best = bites ? in : meal(false);
        if (best < 0) return; if (returns < 0 && best != in) returns = best > 8 ? best : in; if (p.onGround() && !wet && (k.jump || bites && (drop || k.exact))) { k.walk = Vec3.ZERO; k.jump = false; } if (k.exact) { k.exact = false; k.look = null; }
        k.slot = best; k.use = InteractionHand.MAIN_HAND; k.work = null; meal = k; fed = p.getFoodData().getFoodLevel(); because("you're hungry and nothing is on you, so you eat"); told.add(does); // (what he ate he's told as it's down)
    }
    /** The key that puts into his hand again what his body's own meal took out of it; -1: nothing to put back. */ int returns = -1;
    /** That meal is down, or something came of his own: his hand is as he left it. (He called for a click with what he held, and it went out with a steak: his body had begun to eat a moment before.) */
    void returns(Keys k) {
        if (returns < 0 || meal == k) return; if (k.slot < 0 && !Window.up(p)) { if (returns > 8 && Body.goes(k) && (k.jump || !p.onGround())) return; /* (his pack open takes the tick: not in a leap) */ k.slot = returns; } returns = -1;
    }
    /** The slot of his next meal; -1: none for now. late: what would be better cooked, too, but only when he's down to 6, or hurt and there's nothing else on him that lets him heal. (12-23: about 100 pieces of fish eaten raw, 57 cooked, and six orders to cook found none left.) */
    private int meal(boolean late) {
        int miss = 20 - p.getFoodData().getFoodLevel(), heal = p.getHealth() < p.getMaxHealth() && miss > 2 ? miss - 2 : 99, best = -1, fits = -1; // (from 18 on he heals: hurt, the smallest that gets him there, else the biggest that fits whole)
        for (int i : Place.SLOTS) { var s = p.getInventory().getItem(i); var f = s.getFoodProperties(p); if (!feeds(s, p) || raw.computeIfAbsent(s.getItem(), this::cooks) != late) continue; int worth = f.nutrition() >= heal ? 99 - f.nutrition() : f.nutrition() <= miss ? f.nutrition() : -1; if (worth > fits) { best = i; fits = worth; } }
        return best < 0 && !late && (miss >= 14 || heal < 99) ? meal(true) : best;
    }
}
