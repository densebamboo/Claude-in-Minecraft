package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.LearnedStore;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Mind;
import com.claudemod.mind.Tools;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Reflexes he writes himself: when, by what he senses, and what every key of his does that tick, over whatever his body is at. (12-29, a boss that rams: "stay diagonal", he understood it, and no tool of his could do it. User, 12-30: full control of his body,
 * worked out as he does it.) An answer of his takes seconds; this is how his own idea acts within a tick. They're kept outside every world, as his routines are.
 * shortcut: the keys of mods and digging aren't in it, `key` and `dig` have those.
 */
public final class Mine {
    private static final LearnedStore.Kind KIND = LearnedStore.Kind.REFLEX;
    static final Act ACT = new Act("reflex", "A reflex of your own: what your body does the very tick something is so, over whatever it's at, a fight or a walk too. An answer of yours takes seconds, this doesn't. For all that your other tools don't do your way: where you keep to in a fight, when you step aside, jump, strike, duck or hold still, what you let nothing do by itself, an alarm of your own. Write one, hear how it went, change it while it goes on. It stays with you, in every world, till you take it off. It goes before what your body does by itself; only a fall, fire or no air goes before it. With only the name you hear how it goes and how it went, with nothing all of them.",
        "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"},"
        + "\"when\":{\"type\":\"string\",\"description\":\"it goes as long as this is true, as `it.dist < 5 and charge == 1`. In it: numbers, + - * / %, < > <= >= == !=, and, or, not, a ? b : c, abs min max sign sqrt hypot. You: x y z, vx vy vz (blocks a tick), health food air, charge (1: your next blow is a full one), hurt (ticks since something hurt you), ground, water, use (ticks your right button is held), t (ticks since it began), pack.bread (how many on you). `it`: it.x it.y it.z, it.vx it.vy it.vz, it.dx it.dy it.dz (from you to it), it.dist (from your eyes to its near side), it.wide it.high, it.going, it.still (for how many ticks it has gone or stood), it.bar (0 to 1; -1: it shows none). Round you: solid(x, y, z), safe(x, z) (you can step there and it doesn't burn or drop). x is east, z is south. Empty: the reflex is dropped\"},"
        + "\"it\":{\"type\":\"string\",\"description\":\"who `it` is: the nearest you see of that name, a creature or a person, or `monsters`. With none in sight the reflex rests\"},"
        + "\"walk\":{\"type\":\"string\",\"description\":\"where to, two sums: east, south. `-it.dx, -it.dz` is away from it, `0, 0` stands still\"},"
        + "\"look\":{\"type\":\"string\",\"description\":\"`it`, or a spot, three sums\"},"
        + "\"keys\":{\"type\":\"string\",\"description\":\"what else is pressed: jump, sneak, sprint, attack (a blow at `it`), use (what's in your hand), shield (your other hand); with a - before it, let go of: -jump, -attack\"},"
        + "\"hold\":{\"type\":\"string\",\"description\":\"what of your pack you have in your hand for it\"},"
        + "\"seconds\":{\"type\":\"number\",\"description\":\"it goes on that long after `when` was last true\"},"
        + "\"tell\":{\"type\":\"string\",\"description\":\"what you're told as it begins: that wakes you\"},"
        + "\"on\":{\"type\":\"boolean\",\"description\":\"false: off for now, but kept\"}}}", (m, in) -> Body.of(m.g).mine.of(m, in));
    private static final List<String> KEYS = List.of("jump", "sneak", "sprint", "attack", "use", "shield");
    private static final Set<String> NAMES = Set.of("x", "y", "z", "vx", "vy", "vz", "health", "food", "air", "charge", "hurt", "ground", "water", "use", "t", "it.x", "it.y", "it.z", "it.vx", "it.vy", "it.vz", "it.dx", "it.dy", "it.dz", "it.dist", "it.wide", "it.high", "it.going", "it.still", "it.bar",
        "abs/1", "sign/1", "sqrt/1", "min/2", "max/2", "hypot/2", "solid/3", "safe/2");
    private static boolean known(String n) { return NAMES.contains(n) || n.startsWith("pack.") && !n.contains("/"); }

    /** One of them, read. */
    private final class One implements Sum.Names {
        final JsonObject said; final String name, who, hold, tell; final Sum when; final List<Sum> walk, look; final Set<String> down, up; final int after;
        Entity it; int began = -1, last = -9999, times, ticks, going, still, told = -9999; float lost;
        One(JsonObject o) {
            said = o; name = Tools.str(o, "name"); who = Tools.str(o, "it").strip(); hold = Tools.str(o, "hold").strip(); tell = Tools.str(o, "tell").strip(); after = o.has("seconds") ? (int) Math.round(o.get("seconds").getAsDouble() * 20) : 0;
            String s = Tools.str(o, "when"); when = part("when", () -> Sum.read(s, Mine::known)); walk = row("walk", 2); look = Tools.str(o, "look").strip().equals("it") ? List.of() : row("look", 3);
            down = new java.util.LinkedHashSet<>(); up = new java.util.LinkedHashSet<>(); for (String k : Tools.str(o, "keys").split("[,+]")) if (!k.isBlank()) { String w = k.strip().toLowerCase(Locale.ROOT); boolean off = w.startsWith("-"); if (off) w = w.substring(1).strip(); if (!KEYS.contains(w)) throw new IllegalArgumentException("`keys`: there's no " + w + " in it, only " + String.join(", ", KEYS) + "; other keys go by `key`"); (off ? up : down).add(w); }
            if (who.isEmpty() && (o.toString().contains("it.") || look != null && look.isEmpty() || down.contains("attack"))) throw new IllegalArgumentException("it speaks of `it`, and you haven't said who that is");
            if (walk == null && look == null && down.isEmpty() && up.isEmpty() && hold.isEmpty() && tell.isEmpty()) throw new IllegalArgumentException("it does nothing: give it `walk`, `look`, `keys`, `hold` or `tell`");
        }
        private <T> T part(String what, java.util.function.Supplier<T> read) { try { return read.get(); } catch (IllegalArgumentException e) { throw new IllegalArgumentException("`" + what + "`: " + e.getMessage()); } }
        private List<Sum> row(String what, int many) { String s = Tools.str(said, what); return s.isBlank() ? null : part(what, () -> { var all = Sum.row(s, Mine::known); if (all.size() != many) throw new IllegalArgumentException("it takes " + many + " sums with commas between, not " + all.size()); return all; }); }
        boolean on() { return !said.has("on") || said.get("on").getAsBoolean(); }

        @Override public double of(String n) {
            Vec3 v = g.getDeltaMovement(); if (n.startsWith("pack.")) { int sum = 0; for (var s : g.getInventory().items) if (Dig.named(s, n.substring(5))) sum += s.getCount(); return sum + (Dig.named(g.getOffhandItem(), n.substring(5)) ? g.getOffhandItem().getCount() : 0); }
            return switch (n) { case "x" -> g.getX(); case "y" -> g.getY(); case "z" -> g.getZ(); case "vx" -> v.x; case "vy" -> v.y; case "vz" -> v.z; case "health" -> g.getHealth(); case "food" -> g.getFoodData().getFoodLevel(); case "air" -> g.getAirSupply() / 20.0; case "charge" -> g.getAttackStrengthScale(0.5f); case "hurt" -> g.tickCount - hurt; case "ground" -> g.onGround() ? 1 : 0; case "water" -> g.isInWater() ? 1 : 0; case "use" -> g.isUsingItem() ? g.getTicksUsingItem() : 0; case "t" -> began < 0 ? 0 : g.tickCount - began;
                case "it.x" -> it.getX(); case "it.y" -> it.getY(); case "it.z" -> it.getZ(); case "it.vx" -> it.getX() - it.xo; case "it.vy" -> it.getY() - it.yo; case "it.vz" -> it.getZ() - it.zo; case "it.dx" -> it.getX() - g.getX(); case "it.dy" -> it.getY() - g.getY(); case "it.dz" -> it.getZ() - g.getZ(); case "it.dist" -> g.getEyePosition().distanceTo(Keys.near(g, it)); case "it.wide" -> it.getBbWidth(); case "it.high" -> it.getBbHeight(); case "it.going" -> going; case "it.still" -> still; default -> Hud.bar(g, it); };
        }
        @Override public double of(String f, double[] in) {
            return switch (f) { case "abs" -> Math.abs(in[0]); case "sign" -> Math.signum(in[0]); case "sqrt" -> Math.sqrt(Math.max(0, in[0])); case "min" -> Math.min(in[0], in[1]); case "max" -> Math.max(in[0], in[1]); case "hypot" -> Math.hypot(in[0], in[1]);
                case "solid" -> { BlockPos p = BlockPos.containing(in[0], in[1], in[2]); yield p.closerThan(g.blockPosition(), 32) && Body.knows(g, p) && !g.level().getBlockState(p).getCollisionShape(g.level(), p).isEmpty() ? 1 : 0; } // (what he hasn't seen he doesn't know)
                default -> { Vec3 to = new Vec3(in[0], g.getY(), in[1]); yield to.closerThan(g.position(), 8) && Fight.floor(g, to) ? 1 : 0; } };
        }
        /** This tick, by what he senses: does it go? */
        boolean goes() {
            if (!who.isEmpty()) { Entity was = it; it = Perception.known(g, Entity.class, e -> e != g && e.isAlive() && e.distanceTo(g) < 64 && (who.matches("(all_)?monsters?") ? e instanceof LivingEntity l && Keys.foe(g, l) : Hand.named(e, who)) && Body.of(g).reflex.sees(e)).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(g))).orElse(null); if (it == null) return false;
                boolean moves = it.position().distanceToSqr(it.xo, it.yo, it.zo) > 4e-4; if (it != was) going = still = 0; going = moves ? going + 1 : 0; still = moves ? 0 : still + 1; }
            if (when.at(this) != 0) last = g.tickCount; return g.tickCount - last <= after;
        }
        String went() { return times == 0 ? "it hasn't gone off yet" : "it went off " + times + (times == 1 ? " time" : " times") + ", " + String.format(Locale.ROOT, "%.1f s in all", ticks / 20.0) + (began >= 0 ? ", and it's at it now" : ", the last " + (g.tickCount - last) / 20 + " s ago") + (lost > 0 ? "; meanwhile you lost " + Math.round(lost) + " health" : "; you lost no health meanwhile"); }
    }

    private final ClaudeEntity g; private final List<One> all = new ArrayList<>(); private int hurt = -9999; private float health;
    /** What his own ones press this tick; empty: nothing. */ private final List<One> now = new ArrayList<>();
    Mine(ClaudeEntity g) { this.g = g; for (JsonObject o : LearnedStore.all(g.getGameProfile().getName(), KIND)) try { all.add(new One(o)); } catch (IllegalArgumentException e) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] a reflex of his can't be read any more: {}: {} (Mine)", o, e.getMessage()); } }

    private String of(Mind m, JsonObject in) {
        String name = Tools.str(in, "name").strip(), bot = g.getGameProfile().getName(); One was = all.stream().filter(o -> o.name.equalsIgnoreCase(name)).findFirst().orElse(null);
        if (name.isEmpty()) return all.isEmpty() ? "You have none." : all.stream().map(this::says).collect(Collectors.joining("\n"));
        if (in.keySet().stream().allMatch(k -> k.equals("name") || k.equals("why"))) return was == null ? none(name) : says(was);
        if (in.has("when") && Tools.str(in, "when").isBlank()) { if (was == null) return none(name); all.remove(was); LearnedStore.delete(bot, KIND, was.name); return "\"" + was.name + "\" is gone: " + was.went() + "."; }
        JsonObject o = was == null ? new JsonObject() : was.said.deepCopy(); o.addProperty("name", was == null ? name : was.name); in.entrySet().forEach(e -> { if (!e.getKey().equals("why") && !e.getKey().equals("name")) o.add(e.getKey(), e.getValue()); }); if (was == null && !in.has("when")) return none(name) + " A new one needs a `when`.";
        One one; try { one = new One(o); } catch (IllegalArgumentException e) { return "failed: nothing changed. " + e.getMessage() + "."; }
        if (was == null) all.add(one); else all.set(all.indexOf(was), one); if (!LearnedStore.save(bot, KIND, one.name, o)) return "failed: it couldn't be written down, it only holds till a restart.";
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] a reflex of his own: {} (Mine.of)", o); return (was == null ? "" : "As it was, " + was.went() + ". ") + "\"" + one.name + "\" is " + (one.on() ? "on" : "off") + ". You hear of it as it first goes off.";
    }
    private String none(String name) { return "failed: you have no reflex called " + name + "." + names(g); }
    private String says(One o) { JsonObject s = o.said.deepCopy(); for (String k : List.of("name", "on", "bot", "kind", "version", "saved")) s.remove(k); return o.name + (o.on() ? "" : " (off)") + ": " + s + ". So far " + o.went() + "."; }
    /** His own, by name; "" for none. */
    public static String names(ClaudeEntity g) { var l = Body.of(g).mine.all; return l.isEmpty() ? "" : "\nReflexes of yours: " + l.stream().map(o -> o.name + (o.on() ? "" : " (off)")).collect(Collectors.joining(", ")) + "."; }

    /** Each tick, as his move has filled in its keys: which of his own go, and their keys over those. */
    void tick(Keys k) {
        if (g.getHealth() < health) { hurt = g.tickCount; Body.of(g).trace.hurt(g.getLastDamageSource()); for (One o : all) if (o.began >= 0) o.lost += health - g.getHealth(); } health = g.getHealth(); now.clear(); if (all.isEmpty() || g.isSleeping()) return;
        for (One o : all) {
            boolean goes = o.on() && o.goes(); if (!goes) { if (o.began >= 0) Trace.add(g, "your reflex " + o.name + " is over after " + (g.tickCount - o.began) / 20.0 + " s"); o.began = -1; continue; }
            if (o.began < 0) { o.began = g.tickCount; o.times++; Trace.add(g, "your reflex " + o.name + " goes off" + (o.it == null ? "" : ", the " + o.it.getName().getString() + " at " + Fight.at(o.it.position()))); if (o.times == 1 || !o.tell.isEmpty() && g.tickCount - o.told > 100) { o.told = g.tickCount; Body.tell(g, (o.tell.isEmpty() ? "" : o.tell + " (") + "your reflex " + o.name + (o.it == null ? "" : ": the " + o.it.getName().getString().toLowerCase(Locale.ROOT) + " at " + Fight.at(o.it.position())) + (o.tell.isEmpty() ? " went off for the first time." : ")"), !o.tell.isEmpty()); } }
            o.ticks++; now.add(o);
        }
        press(k);
    }
    /** Their keys, the first of them that has a say in one goes before the others. Again after what his body does by itself: his word goes before that. */
    void press(Keys k) {
        boolean walks = false, looks = false, holds = false; Set<String> said = new java.util.HashSet<>();
        for (One o : now) {
            if (o.walk != null && !walks) { walks = true; Vec3 to = new Vec3(o.walk.get(0).at(o), 0, o.walk.get(1).at(o)); k.walk = to.lengthSqr() < 1e-6 ? Vec3.ZERO : to.normalize(); k.sprint = false; k.his = true; }
            if (o.look != null && !looks) { looks = true; k.look = o.look.isEmpty() ? Keys.aim(g, o.it) : new Vec3(o.look.get(0).at(o), o.look.get(1).at(o), o.look.get(2).at(o)); k.exact = true; }
            if (!o.hold.isEmpty() && !holds) { int s = Place.slot(g, t -> Dig.named(t, o.hold)); if (s >= 0) { holds = true; k.slot = s; } }
            for (String w : KEYS) { boolean down = o.down.contains(w); if (!down && !o.up.contains(w) || !said.add(w)) continue;
                switch (w) { case "jump" -> k.jump = down; case "sneak" -> k.sneak = down; case "sprint" -> k.sprint = down; case "use" -> k.use = down ? InteractionHand.MAIN_HAND : k.use == InteractionHand.MAIN_HAND ? null : k.use; case "shield" -> k.use = down ? InteractionHand.OFF_HAND : k.use == InteractionHand.OFF_HAND ? null : k.use;
                    default -> { if (!down) k.hit = null; else if (may(o.it) && Keys.reaches(g, o.it)) { k.look = Keys.aim(g, o.it); k.exact = true; k.hit = o.it; k.use = null; } } } }
        }
    }
    /** A blow of his may go there: never at a person, nor at what's somebody's. */
    private boolean may(Entity e) { return !(e instanceof Player) && com.claudemod.entity.life.Owners.whose(g, e) == null; }
    boolean goes() { return !now.isEmpty(); }
    /** The one of his that says where he walks this moment; "": none. */
    String feet() { return now.stream().filter(o -> o.walk != null).map(o -> o.name).findFirst().orElse(""); }
}
