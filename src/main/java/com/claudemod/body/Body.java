package com.claudemod.body;

import com.claudemod.Config;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import net.minecraft.world.level.Level;

/** His body: one move at a time, by a player's keys. It does what it's told, exactly, and says what came of it. */
public final class Body {
    /** The tools of his hands, each from its own file. */
    static final List<Act> ACTS = java.util.stream.Stream.concat(java.util.stream.Stream.of(Walk.GO, Dig.ACT, Place.ACT, PickUp.ACT, Pack.THROW, Pack.HOLD, Fight.FIGHT, Reflex.STANCE), Hand.ACTS.stream()).toList();

    /** A stage's: this body, whatever the config says. */
    public static boolean test;
    public static boolean on() { return (test || "new".equalsIgnoreCase(Config.BODY.get())) && Mind.leads(); }
    public static Body of(ClaudeEntity g) { if (g.body == null) g.body = new Body(g); return g.body; }

    /** What is somebody's stands till a call of his names it: one word, the same for every tool that breaks or takes. */
    static final String THEIRS = "\"theirs\":{\"type\":\"boolean\",\"description\":\"true: what is somebody's too. Left out, that stays and you hear whose it is\"}";
    static boolean theirs(JsonObject in) { return in.has("theirs") && in.get("theirs").getAsBoolean(); }

    private final ClaudeEntity g;
    private Move move;
    public final Reflex reflex;
    /** What was pressed last. */
    public Keys keys;
    final Dig.Button left = new Dig.Button();
    /** The cells he has seen in this world: all a way of his is made of. shortcut: kept till he changes worlds or the game restarts, 16 bytes a cell; a store by chunk if a long run makes it big. */
    final LongOpenHashSet seen = new LongOpenHashSet();
    private net.minecraft.resources.ResourceKey<Level> world;

    private Body(ClaudeEntity g) { this.g = g; reflex = new Reflex(g); }

    /** Each tick, after his mind and his senses. */
    public void tick() {
        if (world != g.level().dimension()) { world = g.level().dimension(); seen.clear(); }
        Keys k = new Keys();
        if (move != null) {
            End e; try { e = move.tick(g, k); } catch (RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.error("[Claude body] {} broke (Body.tick)", move.now(), x); e = End.cant("something in your own body broke at it: " + x); k = new Keys(); }
            if (e != null) { move = null; Job j = Job.on(g); if (j != null) j.end = e; }
        } else k.look = g.getLookControl().wanted(); // (whoever speaks to him, a sound: Mind.gaze, Perception)
        reflex.tick(k); Window.keys(g, k); keys = k; k.press(g); left.tick(g);
    }

    public void take(Move m) { move = m; }
    public void stop() { move = null; }
    public boolean free() { return move == null; }
    /** What he's at, "" when his hands are free. */
    public String now() { return move == null ? "" : move.now(); }

    /** A fact for his mind. wakes: he hears it now, else with the next thing. */
    public static void tell(ClaudeEntity g, String text, boolean wakes) { Mind.of(g).event("[body] " + text, wakes); }

    public static void schemas(JsonArray to) { for (Act a : ACTS) to.add(a.schema()); }
    /** What a call of his makes: a Move or a String. */
    public static Object make(Mind m, String tool, JsonObject in) {
        for (Act a : ACTS) if (a.name().equals(tool)) return a.make().of(m, in);
        return "failed: there is no tool called " + tool + ".";
    }
}
