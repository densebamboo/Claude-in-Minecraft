package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A fight he called for, played to the tick: at the end of his own reach, past theirs; each hit charged and falling on it (a critical one); back out while the next one charges; a bow led to where it will be.
 * It asks nothing about whether the fight pays. His shield, and what else lands on him, is the reflexes' (they run after it and change its keys).
 */
public final class Fight implements Move {
    static final Act FIGHT = new Act("fight", "Fight a kind of creature that you see, or strike a thing that can be struck (an end crystal, a boat): your body goes up to the nearest, hits it from the end of your reach with your best weapon in charged falling blows, keeps out of its own reach in between, your shield up for what lands; your bow for what your hand can't get to. Then the next one, till that many are dead or none is in sight.",
        "{\"type\":\"object\",\"properties\":{\"who\":{\"type\":\"string\",\"description\":\"the creature or thing by its name (zombie, cow), or `monsters`: every hostile one and whatever is after you\"},\"count\":{\"type\":\"integer\",\"description\":\"how many; left out, all in sight\"},\"with\":{\"type\":\"string\",\"enum\":[\"hand\",\"bow\"],\"description\":\"left out: by hand, the bow where your hand can't get or where it blows up when struck\"},\"within\":{\"type\":\"number\",\"description\":\"blocks from you; left out: as far as you see\"}," + Order.WAY + "},\"required\":[\"who\"]}",
        (m, in) -> {
            String who = in.has("who") ? in.get("who").getAsString().trim() : "", id = who.toLowerCase(java.util.Locale.ROOT).replace(' ', '_'), with = in.has("with") ? in.get("with").getAsString() : ""; boolean any = id.matches("(all_)?(monsters?|mobs?|hostiles?)"); var type = any ? null : com.claudemod.director.Knowledge.entity(id); if (type == null && id.endsWith("s")) type = com.claudemod.director.Knowledge.entity(id.substring(0, id.length() - 1));
            if (!any && type == null) return "failed: you know of no creature called \"" + who + "\"."; var kind = type; ClaudeEntity g = m.g;
            Fight f = new Fight(g, any ? "monster" : kind.getDescription().getString().toLowerCase(java.util.Locale.ROOT), e -> any ? e instanceof LivingEntity l && Keys.foe(g, l) : e.getType() == kind, in.has("count") ? Math.max(1, in.get("count").getAsInt()) : Integer.MAX_VALUE, with.isEmpty() ? null : with.equals("bow")); if (in.has("within")) { f.far = in.get("within").getAsDouble(); f.here = g.position(); } return f;
        });

    /** Where he called it, and how far he said (null: he didn't). */ private Vec3 here; private double far;
    private final ClaudeEntity p; private final Predicate<Entity> who; private final String what; private final int count; private final Boolean bow;
    Entity foe; /** What of it he strikes. */ private Entity it; private Vec3 seen, flew = Vec3.ZERO; private int killed, from = -1, gone, waited, apart, idle, stares; private Walk back; private double nearest = 99, was; private float health, lost; private boolean shoots, /** No way off for it to jump over to him. */ tied; private Walk walk; private BlockPos goal; private double within;

    /** @param bow true: from afar only; false: by hand only; null: by hand, and with the bow at what his hand can't get to */
    public Fight(ClaudeEntity p, String what, Predicate<Entity> who, int count, Boolean bow) { this.p = p; this.what = what; this.who = who; this.count = count; this.bow = bow; }

    @Override public String now() { return "fighting " + (foe == null ? what : "the " + name() + " " + Math.round(seen.distanceTo(p.position())) + " off" + (under(seen, up()) == null ? ", in the air" : "")) + (killed > 0 ? ", killed " + tally() : "") + blows(); }
    @Override public End soon(ClaudeEntity g) { return blows().isEmpty() ? null : End.cant(blows().substring(2)); }
    @Override public End tick(ClaudeEntity g, Keys k) {
        if (from < 0) { from = p.tickCount; health = p.getHealth(); } lost += Math.max(0, health - p.getHealth()); health = p.getHealth(); count();
        Reflex r = Body.of(p).reflex; if (Body.of(p).move == this && !r.dares(this) && health < r.low()) return End.cant("your health is " + Math.round(health) + ", " + (r.below >= 0 ? "under the " + Math.round(r.below) + " you said to back off at" : "the next blows could kill you") + so());
        if (foe != null && !foe.isAlive()) { if (foe instanceof LivingEntity l ? l.isDeadOrDying() : foe.getRemovalReason() == Entity.RemovalReason.KILLED) killed++; foe = null; if (killed >= count) return End.done("killed " + tally()); }
        if (foe != null && !near(foe)) foe = null;
        if (foe == null) { var all = those(); foe = all.stream().filter(p::sees).findFirst().orElse(killed > 0 || all.isEmpty() ? null : all.getFirst()); // (none in sight: the nearest he knows of, he goes and looks)
            if (foe == null && killed == 0 && looked++ < 24) { k.look = p.getEyePosition().add(Vec3.directionFromRotation(-20, p.getYRot() + 40)); return null; } // (a look all round and up first: a dragon over him isn't in his view)
            if (foe == null) return killed > 0 ? End.done("killed " + tally() + (beyond().isEmpty() ? "; no other " + what + " in sight" : beyond()) + shut()) : End.cant(shut.isEmpty() && beyond().isEmpty() ? "you neither see nor hear a " + what : (beyond() + shut()).substring(2)); take(foe); }
        it = Keys.part(p.getEyePosition(), foe);
        boolean sees = foe.level() == p.level() && r.sees(it) && Perception.aware(p, foe); Vec3 now = sees ? it.position() : Perception.believedAt(p, foe); if (now != null) { if (now.distanceTo(seen) > 1) gone = 0; seen = now; } // (or where he hears it)
        if (!sees && !(shoots && bursts())) { for (Mob m : after()) if (m != foe && who.test(m) && near(m) && !shut.containsKey(m) && m.distanceToSqr(p) < seen.distanceToSqr(p.position()) && r.sees(m)) { take(m); return tick(g, k); } /* (one of them is at him, nearer than the one he's lost: death 4 of 12-24, up his own blocks after that one between two others) */ return search(k); } /* (one that stays put he needs no sight of for a shot, or on his way to where he has one: looking for it instead took his feet elsewhere, round the whole island) */ gone = 0; blind = false; k.foe = foe;
        if (bursts() && beside() != null) { shut.put(foe, beside()); foe = null; return null; }
        double off = p.getEyePosition().distanceTo(Keys.near(p, foe)); boolean reaches = Keys.reaches(p, foe); if (!reaches && !shoots && !bursts()) for (Mob m : after()) if (m != foe && who.test(m) && near(m) && !shut.containsKey(m) && Keys.reaches(p, m) && r.sees(m)) { take(m); return tick(g, k); } /* (another of them is at him already: that one first. He climbed after one in the vines, and spiders at his heels took twelve of his twenty) */ if (off > 12 && !shoots && !bursts() && p.tickCount % 10 == 0) for (Entity m : those()) if (m.distanceToSqr(p) * 4 > off * off) break; else if (m != foe && p.sees(m)) { take(m); return tick(g, k); } /* (still a way off, and here's one less than half as far) */ idle = shoots || off < nearest - 0.5 || reaches ? 0 : idle + 1; if (idle > 0 && idle % 20 == 0) Body.why(p, noBlow(), "no blow at the {} at {} from {}, {} off (Fight.tick)", name(), foe.position(), p.position(), off); if (idle == 40 && !told && shuts() != null) { told = true; Body.tell(p, "Y" + noBlow().substring(1) + ".", true); } if (off < nearest - 0.5) { nearest = off; apart = 0; } else apart = reaches ? 0 : apart + 1; // (by whether he can hit it, not by how far it is: 2.8 off with his own edge in between, he stood there for good, stage 3350)
        if (leapt(k)) return null;
        boolean hand = it.getY() - p.getEyeY() - 1.25 < reach() - 0.1, sits = foe instanceof EnderDragon d && d.getPhaseManager().getCurrentPhase().isSitting(); if (sits && !sat) { apart = 0; nearest = 99; } sat = sits; if (shoots && bow == null && !bursts() && hand && (off <= reach() + 0.5 || sits /* (no arrow does anything to her there) */)) by(false, sits ? "she sits" : "it's come to his hand"); // (it has come to his sword; 1.25: a jump)
        if (shoots) return shoot(k);
        k.slot = Reflex.weapon(p, foe); double up = up(); int wait = 400; // (what a jump and his arm get to from the ground; a phantom comes down every 5 to 15 s)
        if (under(it.position(), up) == null && it.position().distanceTo(flew) > 8) { flew = it.position(); apart = idle = 0; } // (one that flies about comes down again: his order stands, and nothing's in his way. After 20 s of her in the air it was over, and she sat 14 off with nobody hitting her, 12-24, 14:00:32. One that hangs in one place over a drop doesn't)
        if (bow == null && arrows()) { wait = sits ? 400 : 40; if (!sits && (it.getY() - p.getY() > up || !hand && under(it.position(), up) == null)) { by(true, "over all his hand gets to"); return shoot(k); } } // (over all his hand gets to from here, and he has a bow: that, at once)
        if (foe instanceof EnderMan e && off > reach() + 1 && !(e.isCreepy() && e.getTarget() != p)) { // (one that's after somebody else doesn't come to him, he goes to it. He calls it to him: met in the eyes for five ticks it's after him; from then on he looks at its feet, or it stands still)
            k.look = e.isCreepy() ? e.position() : e.getEyePosition(); k.exact = true; if (!e.isCreepy() && stares++ < 40) return null;
            if (e.isCreepy() && back == null && !tied && apart < 40) { stares = 0; feet(k, 0); return null; }
            if (e.isCreepy() && back == null && !tied) (back = new Walk(() -> BlockPos.containing(seen), 24, v -> v.distanceTo(seen) > 17 && r.open(BlockPos.containing(v)) == 0, true)).bold = true; // (no way for it: it only jumps over to one who's more than 16 off)
            if (back != null) { End b = unhurt(back, k); if (b != null) { tied = !b.ok(); back = b.ok() ? back : null; k.look = e.position(); k.exact = true; } if (b == null || b.ok() && apart <= wait) return null; }
        } else { back = null; tied = false; }
        if (foe.isInWater() && p.isInWater() && !p.onGround()) { // (swimming: at it, up and down too)
            End no = toward(foe.position(), 4, null, k); if (no != null && !no.ok() || apart > wait) return cant(no);
            if (no != null) { k.walk = foe.position().subtract(p.position()).multiply(1, 0, 1); k.look = foe.getBoundingBox().getCenter(); k.sprint = true; k.sneak = !p.isSwimming() && foe.getY() < p.getY(); }
            if (reaches) { k.look = Keys.aim(p, foe); k.exact = true; if (Keys.left(p, foe, k.slot) <= 0) k.hit = foe; } return null;
        }
        if (!reaches && off < 6 && cuts(k)) return null;
        boolean above = foe instanceof Mob m && m.getTarget() == p && apart < 60 && !gets(p, p.position(), m); // (it's after him and can't get at him up here: he lets it come under his hand, he doesn't go down to it)
        if (off > (sits ? 9 : 6) || !hand || waited > (sits ? 80 : 10) && !reaches && !above) { // (or half a second and his feet found no way in: fire, a fence. She sits: from 9 off on his feet, they know what of hers hurts, his walk doesn't)
            Vec3 to = under(sits ? flank() : foe instanceof EnderDragon e ? beside(e) : it.position(), up);
            if (to == null) { feet(k, 0); k.look = foe.getEyePosition(); return apart > wait ? cant(null) : null; } // (up in the air, over his hand's reach from the ground there)
            End no = toward(to, 2.5, null, k); if (no != null) { k.look = foe.getEyePosition(); if (no.ok()) feet(k, 0); } return no != null && !no.ok() || apart > wait ? cant(no) : null;
        }
        walk = null; if (apart > wait) return cant(null);
        k.look = Keys.aim(p, foe); k.exact = true; double closing = Math.max(0, Math.min(0.5, was - off)); was = off; int left = Keys.left(p, foe, k.slot);
        boolean falling = !p.onGround() && p.getDeltaMovement().y < 0 && p.fallDistance > 0, rising = !p.onGround() && !falling && !p.isInWater() && !p.onClimbable();
        if (reaches && left <= 0 && (!rising || foe instanceof Mob m && m.isWithinMeleeAttackRange(p))) { // (no waiting for a critical one where it can hit him)
            if (bursts() && bow == null && blast() >= r.has()) return End.cant("struck by hand it blows up under you: " + Math.round(blast()) + " health, and you have " + Math.round(r.has()) + ". With `with`: hand you strike it all the same");
            k.hit = foe; }
        waited = left <= 0 && !reaches ? waited + 1 : 0;
        feet(k, left);
        if (!archer() && !r.runs(foe) /* (in the air there's no step aside) */ && (!(foe instanceof EnderDragon) || sat && flank().subtract(p.position()).horizontalDistance() < 0.6 /* (at a run he leapt on into her neck) */) && p.onGround() && !p.isPassenger() && !p.isInWater() && left <= 6 && (off - 6 * closing <= reach() - 0.1 || p.getEyePosition().add(0, 1.2, 0).distanceTo(Keys.near(p, foe)) <= reach() - 0.1) && p.level().noCollision(p, p.getBoundingBox().move(0, 1.1, 0)) && !(foe instanceof Creeper c && c.getSwellDir() > 0) && !(foe instanceof EnderMan) && !(reaches ? foe.getY() > p.getY() + 1 : foe.getY() < p.getY() - 1) && Body.of(p).reflex.lands(k.walk, true, false) && after().stream().allMatch(m -> over(p, p.position(), m) > 2)) { k.jump = true; k.hit = null; } // (in a jump his eyes are level with an enderman's, and it's gone, to one that stands higher he only comes nearer, and off one lower that he can't reach yet only farther; else up now, charged and falling when it's there: half as much again)
        k.sprint = off > reach() + (archer() ? 0 : 0.8); // (up to it at a run; let go of before the hit, or it isn't a critical one)
        return null;
    }

    /** A web in between, or at his own eyes: his click meets that and nothing behind it. His sword has it down in eight ticks. (A mineshaft: 40 s without a blow, stage 3545) */
    private boolean cuts(Keys k) {
        if (!(Held.aimed(p, p.getEyePosition(), Keys.aim(p, foe)) instanceof net.minecraft.world.phys.BlockHitResult h) || !p.level().getBlockState(h.getBlockPos()).is(net.minecraft.world.level.block.Blocks.COBWEB)) return false;
        Dig.hold(p, k, h, Dig.tool(p, p.level().getBlockState(h.getBlockPos())), n -> { }); k.walk = Vec3.ZERO; k.sprint = false; return true;
    }
    /** That way, but not by a fall that hurts. */
    private End unhurt(Walk w, Keys k) { End e = on(w, k); if (e != null || w.harms() <= 0) return e; k.walk = Vec3.ZERO; k.jump = false; return End.cant("only by a fall that hurts"); }
    /** Whom he may go for, the nearest first. */
    private java.util.List<Entity> those() { return those(true); }
    private java.util.List<Entity> those(boolean near) { return Perception.known(p, Entity.class, m -> !(m instanceof Player || m instanceof net.neoforged.neoforge.entity.PartEntity /* (of the dragon: they go by her name too) */ || m instanceof OwnableEntity o && o.getOwnerUUID() != null) && (m.isPickable() || m.isMultipartEntity()) && m.isAttackable() && !shut.containsKey(m) && who.test(m) && near(m) == near); }
    private boolean near(Entity e) { Vec3 at = here == null ? null : Perception.believedAt(p, e); return at == null || at.closerThan(here, far); }
    /** Who of them is farther off than he said: they stay. */
    private String beyond() { var l = those(false); return l.isEmpty() ? "" : "; " + l.size() + " farther off, the nearest " + l.getFirst().getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " at " + at(Perception.believedAt(p, l.getFirst())); }
    /** A blow at it, charged and in reach. */
    static void strike(ClaudeEntity p, Keys k, Entity foe) { if (foe == null || Keys.left(p, foe, k.slot) > 0 || !Keys.reaches(p, foe)) return; k.look = Keys.aim(p, foe); k.exact = true; k.hit = foe; }
    private void take(Entity e) { if (e != whose) { whose = e; landed.clear(); red = 0; low = 1; } foe = e; nearest = was = 99; apart = waited = closed = 0; told = tied = false; line = back = null; by(Boolean.TRUE.equals(bow) || bow == null && bursts() && arrows(), "to begin with"); seen = Perception.believedAt(p, foe); }
    /** That spot itself in water, he swims there; else the ground under it, no more than that far down (his eyes 1.62 up, 1.25 more in a jump, and his reach); else null. */
    private Vec3 under(Vec3 at, double most) { BlockPos b = BlockPos.containing(at); if (p.level().getFluidState(b).is(FluidTags.WATER)) return at; int deep = 0; while (deep < most && deep < 64 && p.level().getBlockState(b.below(deep + 1)).getCollisionShape(p.level(), b.below(deep + 1)).isEmpty()) deep++; return at.y - b.getY() + deep > most ? null : new Vec3(at.x, b.getY() - deep, at.z); }
    /** Out of his sight: to where he sees the spot he last knew it at (right under the rim he stands on, that's a step), then to that spot, and a look all round from there. */
    private End search(Keys k) {
        k.slot = shoots ? bowSlot() : Reflex.weapon(p, foe); // (in his hand on the way already: a weapon taken up has to charge first)
        if (++idle % 20 == 0) Body.why(p, "the " + name() + " is out of your sight, last seen at " + at(seen), "no sight of the {} at {} from {} (Fight.search)", name(), seen, p.position());
        if (leapt(k)) return null;
        if (back != null) { End b = unhurt(back, k); if (b == null || b.ok() && ++apart <= 140) return null; tied = !b.ok(); back = null; } // (off to where it jumps over to him, and a moment there: out of sight is part of it. Stage 3442, a minute of to and fro between that way and the edge)
        if (gone == 0 && walk != null && within < 3) { if (on(walk, k) == null) return null; walk = null; } // (the way he's on first: turning round each time a rim hides it, he went to and fro)
        if (gone == 0 && !blind && !spots(p.position())) { End e = toward(seen, shoots ? 64 : 16, this::spots, k); blind = e != null && !e.ok(); return null; }
        End no = gone > 0 ? End.done("") : toward(under(seen, 99), 1, null, k); if (no == null) return null;
        if (no.ok() && gone++ < 24) { k.look = p.getEyePosition().add(Vec3.directionFromRotation(0, p.getYRot() + 40)); return null; }
        return End.cant("the " + name() + " is out of sight, last seen at " + at(seen) + (no.ok() ? "" : "; on the way: " + no.says()) + so());
    }
    /** To the ground there, the core's walk; it follows as the mob moves. As he said to fight it he sets blocks and digs on the way, as in `go`; on foot only in a fight his body picks itself, and while his bow could do it. Null: on his way. */
    private End toward(Vec3 to, double near, Predicate<Vec3> ok, Keys k) { goal = BlockPos.containing(to); if (walk == null || within != near) { within = near; walk = new Walk(() -> goal, near, ok, Body.of(p).move != this || k.foe != null && bow == null && !shoots && arrows()); walk.bold = true; } End e = Body.of(p).move != this ? unhurt(walk, k) : on(walk, k); if (e != null) walk = null; return e; } // (his body's own fight: down from his pillar at an archer, and what he was doing up there was over, stage 3336)
    /** The way that has his feet this tick. */
    private End on(Walk w, Keys k) { went = w; walked = p.tickCount; return w.tick(p, k); }
    /** Leapt, he comes down where that way meant to, whichever of his ways it is: his feet's next idea halfway over took him into the lava, and off after one out of his sight he let go of the leap as it came near, and fell ten (death 5 of 12-25, stage 3519). His hand is free: down beside a creeper with his sword charged he only lit it, and ran again, 18 s long, stage 3428. (Under all he reckons and looks for each tick: hopping along he's hardly ever on the ground, and he ran by a nearer cow, stage 3441) */
    private boolean leapt(Keys k) {
        if (went == null || walked != p.tickCount - 1 || p.onGround() || p.isInWater()) return false; if (on(went, k) == null) { if (k.foe != null && !shoots && !bursts()) strike(p, k, foe); return true; }
        if (walk == went) walk = null; if (back == went) back = null; went = null; return false;
    }
    private Walk went; private int walked; private boolean blind, sat; private boolean spots(Vec3 v) { return Keys.open(p, v.add(0, 1.62, 0), seen.add(0, 0.5, 0)); }
    private double reach() { return p.entityInteractionRange(); }
    private double up() { return 1.62 + 1.25 + reach() - 0.3; }
    private String name() { return foe.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT); }
    /** Of his blows at this one: how many landed (it goes red), on what of it, and how low its bar has been. (He hit the dragon 21 times, her crystals gave it all back, her bar was full when he looked: he took his blows for nothing and stopped; speedrun 12-26, death 13, stage 3541) */
    private Entity whose; private final java.util.Map<String, Integer> landed = new java.util.TreeMap<>(); private int red; private float low = 1;
    private void count() {
        if (!(foe instanceof LivingEntity l)) return; if (l.hurtTime > red && l.getLastDamageSource() != null && l.getLastDamageSource().getDirectEntity() == p) landed.merge(Body.of(p).struck instanceof net.minecraft.world.entity.boss.EnderDragonPart q ? q.name : "", 1, Integer::sum); red = l.hurtTime;
        float bar = Hud.bar(p, foe); if (bar >= 0) low = Math.min(low, bar);
    }
    private String blows() {
        if (landed.isEmpty() || foe == null) return ""; float bar = Hud.bar(p, foe); var on = landed.entrySet().stream().filter(e -> !e.getKey().isEmpty()).map(e -> e.getValue() + " on the " + e.getKey()).toList();
        return "; blows of yours that landed on the " + name() + ": " + landed.values().stream().mapToInt(i -> i).sum() + (on.isEmpty() ? "" : ", " + String.join(", ", on)) + (bar < 0 ? "" : "; its bar is " + Math.round(bar * 100) + "% full, " + Math.round(low * 100) + "% at its lowest");
    }
    private String so() { return (killed > 0 ? "; killed " + tally() : "") + blows(); }
    private String tally() { return killed + " " + what + " in " + (p.tickCount - from) / 20 + " s, " + Math.round(lost) + " health lost"; }
    static String at(Vec3 v) { return BlockPos.containing(v).toShortString().replace(",", ""); }
    /** Not with his hands: the bow if he left that open and has one, else what is where. */
    private End cant(End no) {
        if (bow == null && bowSlot() >= 0 && arrows()) { by(true, no == null ? "no way in for his hand" : no.says()); apart = 0; return null; } BlockPos b = foe.blockPosition(); int high = 0; while (!foe.isInWater() && high < 32 && p.level().getBlockState(b.below(high + 1)).getCollisionShape(p.level(), b.below(high + 1)).isEmpty()) high++;
        String why = "doesn't come nearer" + (no == null || no.ok() ? "" : "; on the way: " + no.says()) + "; " + (bow != null ? "by hand only, as you said" : bowSlot() < 0 ? "you have no bow" : "you have no arrows"); Perception.glance(p); /* (20 s his eyes were on this one: who stood behind him he had forgotten) */ if (those().stream().anyMatch(m -> m != foe)) { shut.put(foe, why); foe = null; return null; } // (the others first: for one up on a post he gave up on all of them, and the next was at his back)
        return End.cant("the " + name() + " is at " + at(foe.position()) + ", " + (high > 0 ? high + " over the ground there, " : "") + String.format("%.0f", foe.distanceTo(p)) + " from you, and " + why + so());
    }

    /** Why his hand doesn't get to it: what's a step nearer to it. */
    private boolean told;
    /** The block between his eyes and it; null: none. */
    private BlockPos shuts() { var h = between(p.getEyePosition(), Keys.near(p, foe)); return h.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? null : h.getBlockPos(); }
    private String noBlow() {
        BlockPos shut = shuts();
        Vec3 way = foe.position().subtract(p.position()).multiply(1, 0, 1), step = p.position().add(way.normalize()); long up = Math.round(foe.getY() - p.getY());
        return "you don't get a blow at the " + name() + ", " + Math.round(foe.distanceTo(p)) + " off" + (up == 0 ? "" : " and " + Math.abs(up) + (up > 0 ? " over you" : " under you")) + ": " + (shut != null ? "the " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(shut).getBlock()).getPath() + " at " + com.claudemod.mind.Job.xyz(shut) + " is between you" : !p.isInWater() && !floor(p, step) ? "a step nearer there's nothing to stand on, or it burns" : foe instanceof Mob m && !p.isInWater() && over(p, step, m) <= 2 ? "a step nearer, and a blow of its throws you down" : "it keeps out of your reach");
    }

    // ---- his feet ----
    /** How deep he'd be, to the side, in what of hers hurts by touch in that many ticks: a block round her head and neck, and four round her wings (on her perch these don't hurt, they blow him off, 4 by his distance each tick); not for ten ticks after a hit on her (EnderDragon.aiStep). */
    static double touches(EnderDragon e, AABB me, int in) { return touches(e, me, in, 0, 1, 6, 7); }
    /** Only by those parts: 0 her head, 1 her neck, 6 and 7 her wings. */
    static double touches(EnderDragon e, AABB me, int in, int... by) {
        double deep = 0; for (int i : by) {
            Entity q = e.getSubEntities()[i]; AABB b = (i < 2 ? q.getBoundingBox().inflate(1) : q.getBoundingBox().inflate(4, 2, 4).move(0, -2, 0)).move(new Vec3(q.getX() - q.xo, q.getY() - q.yo, q.getZ() - q.zo).scale(in));
            if (b.intersects(me)) deep = Math.max(deep, 0.3 + Math.min(Math.min(b.maxX - me.minX, me.maxX - b.minX), Math.min(b.maxZ - me.minZ, me.maxZ - b.minZ)));
        } return deep;
    }
    /** One of eight ways round the way he faces, or none: to the end of his own reach as his weapon is charged, out of theirs till then. */
    /** Where he stands while she sits: her neck and her head don't touch him there, her wings don't blow him off, and his sword gets to her head; of those the nearest to him, searched each tick, for she turns, and her boxes lie along the world's axes: at 45 degrees her neck's corner reaches 4. As she breathes (5 round a spot 2.5 before her head) there's none, and he waits at the edge of it all. (He went in by the shortest way, through her neck, and stood in the breath: 10 and 10 and 3 a second, most of the fights he lost.) */
    private Vec3 flank() {
        EnderDragon d = (EnderDragon) foe; Vec3 h = d.head.position(), c = h.add(h.subtract(d.position()).multiply(1, 0, 1).normalize().scale(2.5)), me = p.position(), best = h; AABB b = p.getBoundingBox().inflate(0.05); double least = 1e9;
        boolean breath = d.getPhaseManager().getCurrentPhase().getPhase() == net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_FLAMING;
        for (double x = -4; x <= 4; x += 0.2) for (double z = -4; z <= 4; z += 0.2) {
            Vec3 at = new Vec3(h.x + x, me.y, h.z + z), eye = at.add(0, p.getEyeHeight(), 0); double cost = 10 * touches(d, b.move(at.subtract(me)), 0) + 4 * Math.max(0, Keys.near(eye, d.head).distanceTo(eye) - reach() + 0.15) + (breath ? 4 * Math.max(0, 5.25 - at.subtract(c).horizontalDistance()) : 0) + 4 * Math.max(0, 8.4 - at.subtract(d.position()).horizontalDistance()) /* (her head goes round at 6.5 as she turns to him) */ + 0.3 * at.subtract(me).horizontalDistance();
            if (cost < least) { least = cost; best = at; } }
        return best;
    }
    /** Where he waits while she flies: she always comes down on the fountain, and eleven off its middle her wings hardly reach him, and he's at her head two seconds after she sits (nine off cost him 7 health a fight, eleven 4). (He went to where she was overhead, stood in the fountain as she came down on it, and her wings throw by 4 through the distance from her middle: 7 to 15 blocks a tick.) */
    private Vec3 beside(EnderDragon e) { Vec3 mid = Vec3.atBottomCenterOf(e.getFightOrigin()), d = p.position().subtract(mid).multiply(1, 0, 1); return new Vec3(mid.x, p.getY() + 1, mid.z).add((d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize()).scale(11)); }
    private void feet(Keys k, int left) {
        Vec3 me = p.position(), face = it.position().subtract(me).multiply(1, 0, 1), best = Vec3.ZERO; face = face.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : face.normalize(); double least = 1e9; int ahead = 5; Vec3 spot = sat ? flank() : foe instanceof EnderDragon e ? beside(e) : null;
        double dy = Math.max(0, Math.max(it.getY() - p.getEyeY(), p.getEyeY() - it.getY() - it.getBbHeight())), mine = Math.sqrt(Math.max(1, reach() * reach() - dy * dy)) + it.getBbWidth() / 2; // (how far his hand gets, from his middle to its)
        var all = after(); int[] due = all.stream().mapToInt(Body.of(p).reflex::next).toArray();
        for (int i = -1; i < 8; i++) {
            Vec3 dir = i < 0 ? Vec3.ZERO : face.yRot((float) (i * Math.PI / 4)); Ghost z = new Ghost(p); z.face = Keys.yaw(face); boolean hot = false; for (int n = 0; n < ahead; n++) { z.tick(i < 0 || sat && n > 0 /* (to a hand's breadth: a tap, looked at anew each tick) */ ? null : dir, false, false); hot |= Reflex.burns(p.level(), p.getBoundingBox().move(z.at.subtract(me))); } Vec3 to = z.at; double cost = i < 0 ? 0.05 : 0; if (hot || !floor(p, to)) { if (i >= 0) continue; cost = 20; }
            for (Mob m : all) { int n = over(p, to, m); cost += n == 1 ? 12 : n < 99 ? 6.0 / n : 0; }
            if (dy > 0) { Vec3 eye = to.add(0, p.getEyeHeight(), 0); if (!Keys.open(p, eye, Keys.near(eye, foe))) cost += 2; } // (one lower or higher than he is: the edge he stands on hides it)
            for (int n = 0; n < due.length; n++) { Mob m = all.get(n); Entity at = m == foe ? it : m; Vec3 v = new Vec3(at.getX() - at.xo, 0, at.getZ() - at.zo); double d = at.position().add(v.scale(ahead)).subtract(to).horizontalDistance(), its = gets(p, to, m) ? theirs(at) : 0; int next = due[n];
                if (d < its + 0.2 && !(m == foe && archer())) cost += (its + 0.2 - d) * (next <= ahead + 3 || next == 99 && !(m instanceof Creeper) ? 8 : m instanceof Creeper ? 30 : 1) * Math.max(0, 1 - waited / 40.0); // (one whose reach is longer than his: he goes in when standing out here gets him nothing)
                if (m instanceof EnderDragon e) { if (sat) cost += 8 * touches(e, p.getBoundingBox().move(to.subtract(me)), ahead); else for (int t = Math.max(1, e.hurtTime); t <= 20; t++) if (touches(e, p.getBoundingBox().move(to.subtract(me).scale(t / (double) ahead)), t) > 0) cost++; } // (she flies: how long that way leaves him in what hurts, over the next second. By the five ticks alone he went after her, turned round too late, and her wings had him as she came down and as she left)
                if (m == foe) cost += spot != null ? (sat ? 3 : 0.5) * spot.subtract(to).horizontalDistance() : Math.abs(d - (archer() ? 1.2 : left <= ahead ? mine - 0.25 : mine + 0.35)); }
            if (cost < least) { least = cost; best = dir; } }
        if (best == Vec3.ZERO && waited > 10 && dy > 0 && p.getY() > it.getY() && all.stream().noneMatch(m -> gets(p, me, m)) && !Reflex.burns(p.level(), p.getBoundingBox().move(face.scale(0.3)))) { k.sneak = true; best = face; } // (one below, a few hundredths out of his reach, and a whole step is over the edge: crouched he leans out that far and doesn't fall, stage 3350)
        k.walk = best;
    }
    /** With a bow it does nothing by hand: right up to it, a blow with every charge and no wait for a falling one, or its next arrow is there before it's dead. */
    private boolean archer() { return foe instanceof Mob m && Reflex.bow(m); }
    /** The one he fights and whoever else is after him, near enough to matter. */
    private java.util.List<Mob> after() { return Perception.known(p, Mob.class, p.getBoundingBox().inflate(10), m -> m.isAlive() && (m == foe || m.getTarget() == p)); }
    /** How many blocks a blow or a shot of that one throws him from there before he's over a drop; 99: not in six. (1.2 is the least: blocked, and steering against it.) */
    static int over(ClaudeEntity p, Vec3 from, Mob m) { return over(p, from, m, 3); }
    /** deep: how far down he may fall. */
    static int over(ClaudeEntity p, Vec3 from, Mob m, int deep) {
        if (!gets(p, from, m) || m instanceof net.minecraft.world.entity.monster.Blaze b && Body.of(p).reflex.calm(b)) return 99; // (between its bursts he can step up to the edge)
        Vec3 away = from.subtract(m.position()).multiply(1, 0, 1).normalize(); int least = 99; for (int i = 0; i < (m instanceof net.minecraft.world.entity.monster.hoglin.HoglinBase ? 8 : 1); i++) for (int n : new int[] {1, 2, 4, 6}) { Vec3 there = from.add(away.yRot(i * (float) Math.PI / 4).scale(n)); if (!p.level().noCollision(p, p.getBoundingBox().move(there.subtract(p.position())))) break; if (!ground(p, there, deep)) { least = Math.min(least, n); break; } } return least; // (a hoglin throws any way at all, through a shield too: throwTarget turns it by up to 10 radians)
    }
    /** Its blow or shot can get to him there: its hands reach what's level with its body, so nothing right over it. (Death 62: two hoglins two under his ledge, 62 s, and he kept back from the edge he could have struck them from.) */
    static boolean gets(ClaudeEntity p, Vec3 there, Mob m) { return m.getBoundingBox().maxY > there.y || !m.onGround() || Body.of(p).reflex.shoots(m); }
    /** How near his middle may come to its middle before it can hit him: a mob's hands reach 0.83 past its box; a creeper lights at 3, and lit it has to be 7 off. */
    private double theirs(Entity m) { return m instanceof Creeper c ? c.getSwellDir() > 0 ? 7 : 3 : m instanceof net.minecraft.world.entity.monster.Blaze ? 2 : m.getBbWidth() / 2 + (m instanceof net.neoforged.neoforge.entity.PartEntity ? 1 : 0.83) + p.getBbWidth() / 2; }
    /** He can stand there or step up to it, and nothing burns, bites or drops away under him. */
    static boolean floor(ClaudeEntity p, Vec3 to) {
        AABB b = p.getBoundingBox().move(to.subtract(p.position())); var l = p.level(); if (!l.noCollision(p, b)) return false;
        return !Reflex.burns(l, b) && ground(p, to) && Body.of(p).clouds.stream().noneMatch(c -> c.isAlive() && Cloud.has(c, to.subtract(0, p.onGround() ? 0 : Math.clamp(to.y - c.getY(), 0, 0.8), 0), 0.2) && !Cloud.has(c, p.position(), 0.2));
    }
    /** Something to stand on there, three blocks down at most, and it doesn't burn him. */
    static boolean ground(ClaudeEntity p, Vec3 to) { return ground(p, to, 3); }
    static boolean ground(ClaudeEntity p, Vec3 to, int deep) {
        BlockPos c = BlockPos.containing(to.x, to.y + 0.1, to.z); var l = p.level();
        for (int d = 1; d <= deep; d++) { BlockPos u = c.below(d); if (l.getFluidState(u).is(FluidTags.LAVA) || l.getBlockState(u).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)) return false; if (!l.getBlockState(u).getCollisionShape(l, u).isEmpty()) return true; }
        return false;
    }
    /** What drops away right beside him and would hurt him, how deep and onto what; "": nothing. (It's open down there: a look over the rim shows it, unless it's dark.) */
    public static String drops(ClaudeEntity p) {
        java.util.Map<String, java.util.List<String>> all = new java.util.LinkedHashMap<>(); if (!p.onGround()) return "";
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            String s = drop(p, p.position().add(d.getStepX(), 0, d.getStepZ())); if (!s.isEmpty()) all.computeIfAbsent(s, k -> new java.util.ArrayList<>()).add(d.getName());
        }
        return String.join("; ", all.entrySet().stream().map(e -> String.join(" and ", e.getValue()) + " " + e.getKey()).toList());
    }
    /** The same of one spot. */
    static String drop(ClaudeEntity p, Vec3 to) {
        var l = p.level(); if (!l.noCollision(p, p.getBoundingBox().move(to.subtract(p.position()))) || ground(p, to)) return "";
        BlockPos u = BlockPos.containing(to.x, to.y - 0.9, to.z); int top = u.getY(); while (u.getY() >= l.getMinBuildHeight() && l.getBlockState(u).getCollisionShape(l, u).isEmpty() && l.getFluidState(u).isEmpty() && !l.getBlockState(u).is(net.minecraft.tags.BlockTags.FIRE)) u = u.below();
        var s = l.getBlockState(u); int deep = top - u.getY(); boolean none = u.getY() < l.getMinBuildHeight(), hot = l.getFluidState(u).is(FluidTags.LAVA) || s.is(net.minecraft.tags.BlockTags.FIRE);
        return !none && !hot && (deep <= 3 || !l.getFluidState(u).isEmpty()) ? "" : none ? "into the void" : deep == 0 ? Way.name(s) : !hot && l.getMaxLocalRawBrightness(u.above()) == 0 ? "down into the dark" : deep + " down to " + Way.name(s);
    }

    // ---- what blows up, and what he can't get a shot at ----
    private final java.util.Map<Entity, String> shut = new java.util.HashMap<>(); private int closed; private Entity near; /* (that one he shoots at from where its blast gets him: he said so) */ private Vec3 stood; private Walk line;
    private String shut() { return shut.entrySet().stream().map(e -> "; the " + e.getKey().getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " at " + at(e.getKey().position()) + ": " + e.getValue()).collect(java.util.stream.Collectors.joining()); }
    /** Struck, it goes up with him beside it. */
    private boolean bursts() { return foe instanceof EndCrystal; }
    /** Who stands where its blast gets to them, a person or what's somebody's: then he leaves it. */
    private String beside() { return p.level().getEntitiesOfClass(LivingEntity.class, foe.getBoundingBox().inflate(14), m -> m != p && m.distanceTo(foe) < 14 && net.minecraft.world.level.Explosion.getSeenPercent(foe.position(), m) > 0 && (m instanceof Player x ? !x.getAbilities().invulnerable : m instanceof OwnableEntity o && o.getOwnerUUID() != null)).stream().findFirst().map(m -> m.getName().getString() + " is " + Math.round(m.distanceTo(foe)) + " off it, and its blast would hit them").orElse(null); }
    /** What that takes of him from where he stands: the game's own sum, 6 strong (shortcut: on Normal). */
    private double blast() {
        double off = Math.sqrt(p.distanceToSqr(foe)) / 12, hit = off > 1 ? 0 : (1 - off) * net.minecraft.world.level.Explosion.getSeenPercent(foe.position(), p);
        return hit <= 0 ? 0 : net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(p, (float) ((hit * hit + hit) / 2 * 84 + 1), p.damageSources().explosion(null, null), p.getArmorValue(), (float) p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS));
    }
    private net.minecraft.world.phys.BlockHitResult between(Vec3 a, Vec3 b) { return p.level().clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)); }
    /** From there an arrow of his gets to it, and its blast not to him. */
    private boolean line(Vec3 v) { Vec3 eye = v.add(0, 1.62, 0); return bursts() ? v.distanceTo(foe.position()) >= 12 && shot(eye) != null : Keys.open(p, eye, it.getBoundingBox().getCenter()) && shot(eye) != null; }

    // ---- his bow ----
    private int looked; private void by(boolean arrow, String why) { if (shoots != arrow) com.claudemod.ClaudeMod.LOGGER.info("[Claude body] the {} at {}, he at {}: by {} now, {} (Fight.by)", name(), Keys.part(p.getEyePosition(), foe).position(), p.position(), arrow ? "bow" : "hand", why); shoots = arrow; }
    private int bowSlot() { return Place.slot(p, t -> t.getItem() instanceof BowItem); }
    private boolean arrows() { int s = bowSlot(); return s >= 0 && !p.getProjectile(p.getInventory().getItem(s)).isEmpty(); }
    private End shoot(Keys k) {
        if (!arrows()) { if (bow == null) { by(false, "no arrows"); apart = 0; return null; } return End.cant((bowSlot() < 0 ? "you have no bow" : "you're out of arrows") + "; the " + name() + " is at " + at(foe.position()) + so()); }
        k.slot = bowSlot(); Vec3 v = shot(p.getEyePosition()); boolean gets = v != null; if (!gets) v = lead(p.getEyePosition(), false); boolean open = gets && (near == foe || !bursts() || blast() <= 0); closed = open ? 0 : closed + 1; if (closed <= 1 || v != null && it.position().distanceTo(stood) > 3) { stood = it.position(); closed = Math.min(closed, 1); } // (one that moves on comes out from behind it by itself: his bow stays on it)
        if (closed > 30) { // (a second and a half with something in between, or too far: to where neither is)
            if (line == null) { line = new Walk(() -> BlockPos.containing(seen), 64, this::line, true).known(true); line.bold = true; } k.slot = Reflex.weapon(p, foe); End e = line.tick(p, k); if (e == null) return null; line = null; closed = 0; if (e.ok() || it.position().distanceTo(stood) > 3) return null;
            if (gets) { if (bow != null) near = foe; else { shut.put(foe, "you have a line to it from where you are, " + Math.round(p.distanceTo(foe)) + " off, and there its blast takes " + Math.round(blast()) + " of your " + Math.round(p.getHealth()) + " health; from farther off none that you know of. With `with`: bow you shoot all the same"); foe = null; } return null; }
            Vec3 c = it.getBoundingBox().getCenter(), eye = p.getEyePosition(); var hit = between(c, new Vec3(eye.x, c.y, eye.z)); if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) hit = between(c, eye); /* (from it to him, at its own height first: its cage, and not the rim under it) */ shut.put(foe, "no arrow of yours gets to it from anywhere you know of: " + (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? e.says() : Way.name(p.level().getBlockState(hit.getBlockPos())) + " at " + at(Vec3.atLowerCornerOf(hit.getBlockPos())) + " in between")); foe = null; return null;
        }
        line = null; if (v == null) return null;
        k.look = p.getEyePosition().add(v.scale(8)); k.exact = true; boolean drawn = p.isUsingItem() && p.getUseItem().getItem() instanceof BowItem && p.getTicksUsingItem() >= 20;
        k.use = drawn && open ? null : InteractionHand.MAIN_HAND; // (let go: the shot, with this tick's aim)
        return null;
    }
    /** The way to look from there for a shot that gets to it; at one that stays put also high up and down on it, over the rim of a tower or a wall. Null: none. */
    private Vec3 shot(Vec3 eye) { Vec3 v = lead(eye, false); if (v != null && free(eye, v)) return v; v = bursts() ? lead(eye, true) : null; return v != null && free(eye, v) ? v : null; }
    /** The way to look so that a full draw's arrow meets it where it will be: 3 a tick, 0.99 of it kept, 0.05 down; his own pace goes with it. high: the steeper one of the two. Null: too far. */
    private Vec3 meets; private Vec3 lead(Vec3 eye, boolean high) {
        Vec3 o = eye.add(0, -0.1, 0), move = new Vec3(it.getX() - it.xo, it.onGround() ? 0 : it.getY() - it.yo, it.getZ() - it.zo); double t = 0; Vec3 aim = null;
        for (int n = 0; n < 4; n++) { Vec3 to = it.getBoundingBox().getCenter().add(move.scale(t)).subtract(o); meets = o.add(to); to = to.subtract(Keys.along(p, t)); double flat = to.horizontalDistance(), lo = -1.5, hi = Math.min(1.5, Math.PI / 4 + Math.atan2(Math.max(0, to.y), flat) / 2); /* (the angle that carries farthest, that high up) */ double[] at = fly(3, 0.05, hi, flat); if (at == null || at[0] < to.y) return null;
            if (high) lo = Math.PI / 2; for (int i = 0; i < 24; i++) { double a = (lo + hi) / 2; at = fly(3, 0.05, a, flat); if (at == null || at[0] < to.y) lo = a; else hi = a; } at = fly(3, 0.05, hi, flat); if (at == null) return null; t = at[1];
            aim = flat < 1e-4 ? new Vec3(0, Math.signum(to.y), 0) : new Vec3(to.x / flat * Math.cos(hi), Math.sin(hi), to.z / flat * Math.cos(hi)); }
        return aim;
    }
    /** How high an arrow, or what else flies at that pace and falls by that much a tick, is that far off, sent up by that angle, and after how many ticks; null: it never gets there. */
    static double[] fly(double pace, double fall, double up, double flat) {
        double x = 0, y = 0, vx = pace * Math.cos(up), vy = pace * Math.sin(up); for (int t = 1; t <= 100; t++) { if (x + vx >= flat) { double part = vx < 1e-9 ? 1 : (flat - x) / vx; return new double[] {y + vy * part, t - 1 + part}; } x += vx; y += vy; vx *= 0.99; vy = vy * 0.99 - fall; }
        return null;
    }
    /** Nobody it mustn't hit and no block on the arrow's way, a person or a pet behind it counted too. */
    private boolean free(Vec3 eye, Vec3 v) {
        Vec3 at = eye.add(0, -0.1, 0), go = v.scale(3).add(Keys.along(p)); boolean there = false; AABB box = it.getBoundingBox().move(meets.subtract(it.getBoundingBox().getCenter())).inflate(0.5); // (where it will be then: by where it is now, no shot at a fast one was ever a free one)
        for (int t = 0; t < 100; t++) { Vec3 a = at, next = at.add(go); boolean on = Keys.open(p, a, next); Vec3 to = on ? next : between(a, next).getLocation(); /* (three blocks a tick: the bars and what's behind them are in one piece of its way) */ AABB cell = new AABB(a, to).inflate(1.5); there |= box.contains(a) || box.clip(a, to).isPresent();
            for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, cell, m -> m != p && (m instanceof Player || m instanceof OwnableEntity o && o.getOwnerUUID() != null))) if (m.getBoundingBox().inflate(0.8).clip(a, to).isPresent() || m.getBoundingBox().inflate(0.8).contains(a)) return false;
            if (!on) return there; at = next; go = go.scale(0.99).add(0, -0.05, 0); }
        return there;
    }
}
