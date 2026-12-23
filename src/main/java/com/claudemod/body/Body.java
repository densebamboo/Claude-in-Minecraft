package com.claudemod.body;

import com.claudemod.Config;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** His body: one move at a time, by a player's keys. It does what it's told, exactly, and says what came of it. */
public final class Body {
    /** The tools of his hands, each from its own file. */
    static final List<Act> ACTS = java.util.stream.Stream.concat(java.util.stream.Stream.of(Walk.GO, Dig.ACT, Tunnel.ACT, Tidy.ACT, Place.ACT, Shut.ACT, Build.ACT, PickUp.ACT, Collect.ACT, Pack.THROW, Pack.HOLD, Box.STORE, Fight.FIGHT, Reflex.STANCE), Hand.ACTS.stream()).toList();

    /** A stage's: this body, whatever the config says. */
    public static boolean test;
    public static boolean on() { return (test || "new".equalsIgnoreCase(Config.BODY.get())) && Mind.leads(); }
    public static Body of(ClaudeEntity g) { if (g.body == null) g.body = new Body(g); return g.body; }

    /** What is somebody's stands till a call of his names it: one word, the same for every tool that breaks or takes. */
    static final String THEIRS = "\"theirs\":{\"type\":\"boolean\",\"description\":\"true: also what is somebody's, a building's, or a log no tree grew. Left out, that stays and you hear why\"}";
    static boolean theirs(JsonObject in) { return in.has("theirs") && in.get("theirs").getAsBoolean(); }

    private final ClaudeEntity g;
    Move move;
    public final Reflex reflex; Fall fall; /** What led to his last death, for the one who came back. */ public String fell() { return fall.word; }
    /** What was pressed last. */
    public Keys keys;
    final Dig.Button left = new Dig.Button();
    /** What he has seen, in the world he's in and in each. */
    public Seen seen; private final Map<String, Seen> worlds;
    /** What he set only to get somewhere, and what it was. shortcut: kept till he changes worlds, dies or the game restarts; `save` can take it along like `seen`. */
    public final java.util.Map<BlockPos, net.minecraft.world.level.block.Block> set = new java.util.LinkedHashMap<>();
    private ResourceKey<Level> world;

    private Body(ClaudeEntity g) { this(g, new HashMap<>()); }
    private Body(ClaudeEntity g, Map<String, Seen> worlds) { this.g = g; this.worlds = worlds; reflex = new Reflex(g); fall = new Fall(g); in(g.level().dimension()); Mods.ready(); }
    /** The same him, after a death. */
    public Body(ClaudeEntity g, Body was) { this(g, was.worlds); fall = new Fall(g, was.fall); }
    /** What of him stays over a restart: all he has seen, in a file beside the game's own of him. (Megabytes after a long run: packed and written off the server's thread. How he stands: Reflex.word.) */
    public static void keep(PlayerEvent.SaveToFile e) {
        if (!(e.getEntity() instanceof ClaudeEntity g) || g.body == null) return; long t = System.nanoTime(); var f = e.getPlayerFile("seen").toPath();
        CompoundTag all = new CompoundTag(); int n = 0; for (var w : g.body.worlds.entrySet()) { long[] a = w.getValue().save(); all.putLongArray(w.getKey(), a); n += a.length / 65; }
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] what he has seen, kept: {} sections, {} KB, {} ms of the server's (Body.keep)", n, n / 2, (System.nanoTime() - t) / 100000 / 10.0);
        kept = kept.thenRunAsync(() -> { try { var next = f.resolveSibling(f.getFileName() + "_new"); NbtIo.writeCompressed(all, next); Util.safeReplaceFile(f, next, f.resolveSibling(f.getFileName() + "_old")); } catch (IOException | RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] what he has seen couldn't be written: {} (Body.keep)", x.toString()); } }, Util.ioPool());
    }
    private static CompletableFuture<Void> kept = CompletableFuture.completedFuture(null); // (one after the other)
    public static void back(PlayerEvent.LoadFromFile e) {
        if (!(e.getEntity() instanceof ClaudeEntity g)) return; kept.join(); var f = e.getPlayerFile("seen"); if (!f.exists()) return;
        try { CompoundTag all = NbtIo.readCompressed(f.toPath(), NbtAccounter.unlimitedHeap()); Map<String, Seen> worlds = new HashMap<>(); for (String w : all.getAllKeys()) worlds.put(w, new Seen(all.getLongArray(w))); g.body = new Body(g, worlds); }
        catch (IOException | RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] what he has seen couldn't be read: {} (Body.back)", x.toString()); }
    }
    private void in(ResourceKey<Level> world) { seen = worlds.computeIfAbsent(world.location().toString(), w -> new Seen(new long[0])); }

    /** Each tick, after his mind and his senses. */
    public void tick() {
        Keys k = new Keys(); var was = world; world = g.level().dimension(); if (was != world) { in(world); set.clear(); jump = null; }
        fall.tick(keys, was != world); boolean stands = g.onGround() || g.isInWater() || g.onClimbable(); if (stands) jump = null;
        Move on = jump != null ? jump : move; boolean feet = jump != null && (jump != move || reflex.fights());
        if (on != null && (feet || was != world || !reflex.fights())) { // (what waits gets no turn: a hoglin that fell past the spot ended a `place`)
            End e; if (was != null && was != world) e = End.cant("you're in the " + world.location().getPath() + " now, and that was for the " + was.location().getPath()); else try { e = on.tick(g, k); } catch (RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.error("[Claude body] {} broke (Body.tick)", on.now(), x); e = End.cant("something in your own body broke at it: " + x); k = new Keys(); }
            if (feet) { Keys all = k; k = new Keys(); k.walk = all.walk; k.sprint = all.sprint; k.look = all.look; if (jump != move) stood = g.position(); }
            else if (e != null) { move = null; Job j = Job.on(g); if (j != null) j.end = e.ok() ? e : because(e); }
        } else k.look = g.getLookControl().wanted(); // (whoever speaks to him, a sound: Mind.gaze, Perception)
        reflex.tick(k); if (stands && !reflex.holds()) jump = move; if (k.walk.lengthSqr() < 1e-6 && !k.jump && !k.coast) k.sneak |= slides(); Window.keys(g, k); keys = k; k.press(g); left.tick(g);
    }

    /** With no key held he'd slide over an edge, more than a block down (done, stopped, or his way not found yet). */
    private boolean slides() {
        if (!g.onGround()) return false;
        Ghost z = new Ghost(g); for (int n = 0; n < 20 && (z.v.horizontalDistance() > 1e-3 || !z.ground); n++) z.tick(null, false, false); return z.at.y < g.getY() - 1.01;
    }

    /** He set that block only to get somewhere, and it stands. */
    public static boolean sets(ClaudeEntity g, BlockPos p) { return on() && of(g).set.containsKey(p); }
    /** A look of his named that block: he has seen it. */
    public static void saw(ClaudeEntity g, BlockPos p) { if (on()) of(g).seen.add(p); }

    /** By itself (going along with someone): no new word of his. */
    public void take(Move m) { take(m, asked); }
    /** at: the tick he said so; it may have waited in line. */
    public void take(Move m, int at) { move = m; asked = at; stood = g.position(); whys.clear(); }
    int asked;
    /** Where he was when he was told, and what he had in his reach there: a fight may have taken him off before his hands got to it. */
    net.minecraft.world.phys.Vec3 stood;
    /** Whose his feet were when he last stood: in the air they stay with that one, or he comes down short of where he leapt to. Stopped, sent elsewhere or set upon, he does the next thing from there; his hands, his eyes and his shield don't wait. */
    private Move jump;
    boolean leaps() { return jump != null; }
    public void stop() { move = null; }
    public boolean free() { return move == null; }
    /** What he's at, "" when his hands are free. */
    public String now() { return move == null ? "" : move.now(); }
    public int got() { return move == null ? 0 : move.got(); }
    /** Where it takes him is what he called for: a walk, a tunnel. */
    public boolean goes() { return move instanceof Walk || move instanceof Tunnel || move instanceof Until; }
    public double left() { return move == null ? -1 : move.left(g); }
    public End soon() { return move == null ? null : move.soon(g); }

    /** A fact for his mind. wakes: he hears it now, else with the next thing. */
    public static void tell(ClaudeEntity g, String text, boolean wakes) { Mind.of(g).event("[body] " + text, wakes); }

    /** What stands in his way, since he last got anywhere. The same reason with other numbers (the next block, the next step) is the same. */
    private final Map<String, Why> whys = new java.util.LinkedHashMap<>();
    private static final class Why { final int since; int last = -99, times; String text; boolean told; Why(int since) { this.since = since; } }
    /** Something of his doesn't work: into the log each time, and kept. His mind hears it once it keeps coming back and he gets nowhere (Mind.headway), or with the end of a job that failed. text: in his own words, no step or line of sight in numbers. What works needs none. */
    public static void why(ClaudeEntity g, String text, String log, Object... args) {
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] " + log, args); int t = g.tickCount;
        Why w = of(g).whys.computeIfAbsent(bare(text), k -> new Why(t)); w.text = text; if (t - w.last >= 10) { w.times++; w.last = t; } // (one that's logged each tick is one time, not ten)
    }
    /** Why he gets nowhere: what has come up three times and more, the last not five seconds ago; "": nothing his body knows of. news: only what he hasn't heard, and now he has. */
    public String why(boolean news) {
        List<Why> l = whys.values().stream().filter(w -> w.times > 2 && g.tickCount - w.last <= 100 && !(news && w.told)).toList(); if (news) l.forEach(w -> w.told = true);
        return l.stream().map(w -> w.text + ", " + w.times + " times in " + Math.max(1, (w.last - w.since) / 20) + " s").collect(java.util.stream.Collectors.joining("; "));
    }
    /** He got somewhere: what was in his way isn't any more. */
    public void gets() { whys.clear(); }
    private static String bare(String text) { return text.replaceAll("-?\\d+", ""); }
    private End because(End e) { Why w = whys.values().stream().filter(x -> g.tickCount - x.last <= 100).max(java.util.Comparator.comparingInt(x -> x.last)).orElse(null); return w == null || bare(e.says()).contains(bare(w.text)) ? e : End.cant(e.says() + ". Before that: " + w.text); }

    public static void schemas(JsonArray to) { for (Act a : ACTS) to.add(a.schema()); }
    /** What a call of his makes: a Move or a String. */
    public static Object make(Mind m, String tool, JsonObject in) {
        for (Act a : ACTS) if (a.name().equals(tool)) {
            Object o = a.make().of(m, in); if (!in.has("until") || !(o instanceof Move v)) return o;
            String kind = in.get("until").getAsString().strip(); try { return new Until(v, Collect.kind(kind)); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { var id = net.minecraft.resources.ResourceLocation.tryParse(kind.toLowerCase(java.util.Locale.ROOT).replace(' ', '_')); return id != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? new Until(v, id.toString()) : "failed: `until` takes a block or a creature, and none is called " + kind + "."; }
        }
        return "failed: there is no tool called " + tool + ".";
    }
}
