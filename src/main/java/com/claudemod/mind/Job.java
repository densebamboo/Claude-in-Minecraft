package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Watchdog;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * One job of his, from the call to its real end. A skill's own line says how it began ("spotted 3 logs, going to mine 3"); nothing knew when the work was
 * over, that all three digs had failed, or that something else had wiped it, and a wiped job was reported as finished (audit finding 5; live 11-04 01:13:52).
 * Here: what was asked, whose idea it was, what its steps said, which parts did not do what they were for and why, what stopped it, what his pack gained.
 * Facts only: whether that is what was wanted is his head's to say. Kept on him (ClaudeEntity.jobs), the last ones for looking back.
 */
public final class Job {
    public final int id, began; public final String what; public final boolean asked;
    public final List<String> said = new ArrayList<>(); /** What his body has dug with in it, as far as he has heard: each kind once. */ public final java.util.Set<Item> dug = new java.util.HashSet<>();
    public final Map<Item, Integer> pack; private final Map<String, Integer> missed = new LinkedHashMap<>(), unsaid = new LinkedHashMap<>(), feats = new LinkedHashMap<>();
    private final Task before; /** The part in hand: what he had, where he stood and what stood there as it began; what his body says it did. */ private Map<Item, Integer> had; private BlockPos from; private net.minecraft.world.level.block.state.BlockState there; private String done;
    private boolean starting = true, keeps; private int parts;
    public String cut = "", /** How far his body was with it when it was stopped. */ far = ""; public int ended = -1; public String result = ""; /** How it ended by his new body's word (com.claudemod.body); null: he stopped it, or his old body had it. */ public com.claudemod.body.End end;
    /** What it looked like taking when it began, in seconds (0: nobody priced it); the mind's own notes on it. */
    public double price; boolean lateSaid; private boolean fresh; /** A walk's end, and what stands in it when it isn't a spot to stand on. */
    BlockPos to; String beside = ""; double within = 0.8; /** The block his new body is at because the call wants that one gone (Dig). */ public BlockPos after;
    private String twice; /** What its steps said since it last got anywhere, and how often. */ final Map<String, Integer> lines = new java.util.HashMap<>(); private final Map<String, Integer> fails = new java.util.HashMap<>(); private final java.util.Set<String> did = new java.util.HashSet<>();

    /** What of somebody's his body broke in it (Broken). */ final Map<net.minecraft.core.GlobalPos, Broken.Hole> broke = new LinkedHashMap<>(); private ClaudeEntity me;
    /** Those of `world` that were part of a building, his own or nobody's on record, and by whom (Owners.work). */ final Map<net.minecraft.core.GlobalPos, String> built = new java.util.HashMap<>();
    /** Every cell his hand changed while it ran, with what stood there first. */ final Map<net.minecraft.core.GlobalPos, net.minecraft.world.level.block.state.BlockState> world = new LinkedHashMap<>(); /** Those of them where it set something. */ final java.util.Set<net.minecraft.core.GlobalPos> put = new java.util.HashSet<>();
    /** The call itself; what of somebody's stands in its way and stopped it (Question), with whose; and the ones he has said yes to. */ com.google.gson.JsonObject call; final Map<net.minecraft.core.GlobalPos, String> open = new LinkedHashMap<>(); final java.util.Set<net.minecraft.core.GlobalPos> yes = new java.util.HashSet<>(); /** What he has heard his body would have done first (Question.asIs). */ final java.util.Set<String> asIs = new java.util.HashSet<>();
    /** What was asked, to be looked at when it ends (null: no call of his mind's), and whether it was so (null: can't be told). */ Asked.Check ask; private Boolean so;

    /** Whom he has killed in it, by any means (a pocket's window, a reflex, an arrow), and how many there were as the part in hand began. */ private final Map<String, Integer> kills = new LinkedHashMap<>(); private int killsHad;
    public static void killed(ClaudeEntity g, net.minecraft.world.entity.LivingEntity m) { Job j = on(g); if (j != null) j.kills.merge(m.getType().getDescription().getString(), 1, Integer::sum); else if (com.claudemod.body.Body.on()) com.claudemod.body.Body.tell(g, "You killed the " + m.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT) + " at " + xyz(m.blockPosition()) + ".", false); } // (no job's report to say it)
    /** What fell from whom he killed before his eyes, and out of what he dug: with the job's end he hears what of it still lies there, on none at once. */ private final Map<String, List<ItemEntity>> loot = new LinkedHashMap<>();
    public static void left(ClaudeEntity g, String who, java.util.Collection<ItemEntity> drops) { if (g.mind != null) g.mind.lying.addAll(drops); Job j = on(g); if (j != null) j.loot.computeIfAbsent(who, k -> new ArrayList<>()).addAll(drops); else if (!drops.isEmpty() && com.claudemod.body.Body.on()) com.claudemod.body.Body.tell(g, "From " + who + " there lies " + things(g, drops) + ".", false); }
    private int felled() { return kills.values().stream().mapToInt(x -> x).sum(); }

    private static final String SAME = "Your pack is as it was.";

    private Job(ClaudeEntity g, int id, String what, boolean asked) { this.id = id; this.what = what; this.asked = asked; me = g; began = g.tickCount; pack = pack(g); names = names(g); uses = uses(g); before = g.currentTask; }

    /** The job he's on, or null. */
    public static Job on(ClaudeEntity g) { Job j = g.jobs.peekLast(); return j == null || j.ended >= 0 ? null : j; }
    public static Job last(ClaudeEntity g) { return g.jobs.peekLast(); }

    /** A job begins; one still open is over: this took its place. */
    public static Job start(ClaudeEntity g, String what, boolean asked) {
        over(g, "set aside for " + what);
        Job j = new Job(g, g.jobs.isEmpty() ? 1 : g.jobs.peekLast().id + 1, what, asked);
        g.jobs.addLast(j); while (g.jobs.size() > 24) g.jobs.removeFirst();
        return j;
    }
    /** What stays lying for want of room in his pack (8 raw iron and 22 lapis in one flight of stairs, and it was "done: 61 rows": 12-23 16:49). */
    private final java.util.Set<net.minecraft.world.entity.item.ItemEntity> lies = new java.util.LinkedHashSet<>();
    /** The first of a kind he hears at once: there's still something to be done about it then. */
    public static void lies(ClaudeEntity g, net.minecraft.world.entity.item.ItemEntity i, String gone) {
        Job j = on(g); if (j == null) return; String what = Knowledge.id(i.getItem()); boolean first = j.lies.stream().noneMatch(x -> Knowledge.id(x.getItem()).equals(what));
        if (j.lies.add(i) && first) Mind.of(g).event("[body] " + i.getItem().getCount() + " " + what + " stays lying at " + xyz(i.blockPosition()) + ": no room for it in your pack" + Mind.slots(g) + gone + ". You go on.", true);
    }
    private String lying() { String s = things(me, lies); return s.isEmpty() ? "" : " Left lying, no room for it in your pack: " + s + "."; }
    /** What of those still lies there. (The tick it falls from a ship's block it's still where those lie, 20 million off.) */
    static String things(ClaudeEntity g, java.util.Collection<ItemEntity> l) {
        Map<String, Integer> n = new LinkedHashMap<>(); String at = ""; for (var i : l) if (i.getRemovalReason() == null || i.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK) { n.merge(Knowledge.id(i.getItem()), i.getItem().getCount(), Integer::sum); at = Broken.xyz(g, i.blockPosition()); }
        return n.isEmpty() ? "" : String.join(", ", n.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) + ", the last at " + at;
    }
    /** What others took off the ground before his eyes while it ran; and how many of which thing whom he's with took: as good as fetched. */
    private final Map<String, Map<Item, Integer>> took = new LinkedHashMap<>(); private final Map<ItemEntity, Integer> handed = new java.util.WeakHashMap<>();
    /** He hears it with the job's end, or at the next word to him when he's on none. */
    public static void took(ClaudeEntity g, ItemEntity i, String who, boolean with, Item what, int n) {
        ClaudeMod.LOGGER.info("[Claude look] {} took {} {} at {} (Job.took)", who, n, id(what), xyz(i.blockPosition())); Job j = on(g); if (j == null) { Mind.took(g, who, what, n); return; }
        j.took.computeIfAbsent(who, k -> new LinkedHashMap<>()).merge(what, n, Integer::sum); j.handed.merge(i, with ? n : 0, Integer::sum);
    }
    /** He picked it up himself. */
    public static void mine(ClaudeEntity g, ItemEntity i) { Job j = on(g); if (j != null) j.handed.putIfAbsent(i, 0); }
    /** Somebody picked it up before his eyes, or he did: what's gone and wasn't has burned, or he doesn't know. */
    public static boolean taken(ClaudeEntity g, ItemEntity i) { Job j = on(g); return j != null && j.handed.containsKey(i); }
    public static int took(ClaudeEntity g, ItemEntity i) { Job j = on(g); return j == null ? 0 : j.handed.getOrDefault(i, 0); }
    static String others(Map<String, Map<Item, Integer>> took) { return "Picked up by others: " + String.join("; ", took.entrySet().stream().map(e -> e.getKey() + " " + String.join(", ", e.getValue().entrySet().stream().map(x -> x.getValue() + " " + id(x.getKey())).toList())).toList()) + "."; }
    /** A step of it was called and said this. From here a wipe of his queue is a wipe of the job (a step clearing the way for its own work isn't). */
    public static void said(ClaudeEntity g, String line) { Job j = on(g); if (j == null) return; j.starting = false; if (j.said.isEmpty() || !j.said.get(j.said.size() - 1).equals(line)) j.said.add(line); if (j.said.size() > 8) j.said.remove(0);
        if (j.lines.merge(line, 1, Integer::sum) == 3) j.twice = "a step of it has said the same three times over, with nothing gained in between: \"" + line + "\""; }

    /** WorkGoal: a part begins ... */
    public static void partStarted(ClaudeEntity g) { Job j = on(g); if (j == null) return; j.me = g; j.done = null; j.killsHad = j.felled(); j.had = pack(g); j.from = g.blockPosition(); BlockPos p = Watchdog.target(g.currentTask); j.there = p == null ? null : g.level().getBlockState(p); }
    /** ... his body says what it did, where no block shows it (a kill, a run, a pickup; "": done, nothing to add) ... */
    public static void did(ClaudeEntity g, String what) { Job j = on(g); if (j != null) j.done = what; }
    /** ... and ends. One that did what it was for is counted; one that did not is kept with its why. */
    public static void partEnded(ClaudeEntity g, Task t, String why) {
        Job j = on(g); if (j == null || t == j.before || g.coverTasks().stream().anyMatch(x -> x == t)) return; // (what he was at as it began was the last job's. His cover is the body's own)
        String done = j.done; j.done = null;
        if (done == null && !(t instanceof Task.Pickup && why != null) && g.tasks.stream().anyMatch(x -> x.equals(t) || x instanceof Task.Attack a && t instanceof Task.Attack b && a.target().equals(b.target()))) return; // (put back by itself: not its end. A fight comes back with other seconds on it; a pickup reads the same as the next one queued)
        Boolean ok = done != null ? Boolean.TRUE : Watchdog.achieved(g, t); if (ok == null && why == null) { if (looks(t)) return; if (j.shows(g, t)) ok = true; }
        if (why != null) why = words(why);
        if (!Boolean.TRUE.equals(ok) && Broken.missed(g, t, why)) return; // (their block not back: told as that, first, never as "3 of 89 parts missed")
        j.parts++;
        if (!Boolean.TRUE.equals(ok) && (ok != null || why != null)) j.miss(say(g, t), why == null ? "no reason given" : why);
        else if (ok == null) j.unsaid.merge(say(g, t), 1, Integer::sum); // (no word and nothing to show: neither done nor missed, and no headway; stage 2926)
        else {
            if (done != null && !done.isEmpty()) j.feats.merge(words(done), 1, Integer::sum);
            if (!(t instanceof Task.GoTo) && !(t instanceof Task.Pickup) && !(t instanceof Task.Flee) && !(t instanceof Task.Wait) && (j.did.add(say(g, t)) || t instanceof Task.Attack)) j.fresh = true; // (a walk's headway is the ground under him, a pickup's is his pack; each kill is one)
        }
    }
    /** Parts that only look, stand or plan: what comes of them is parts of its own. */
    private static boolean looks(Task t) { return t instanceof Task.Wait || t instanceof Task.Edge || t instanceof Task.CheckForCave || t instanceof Task.MineVisibleOres || t instanceof Task.SealStep || t instanceof Task.ChopTree || t instanceof Task.FinishTree; }
    /** Something shows for the part in hand: his pack, the block it was at, or where he stands is another than when it began. */
    private boolean shows(ClaudeEntity g, Task t) { BlockPos p = Watchdog.target(t); return had == null || felled() > killsHad || !had.equals(pack(g)) || from.distSqr(g.blockPosition()) > 9 || there != null && p != null && there != g.level().getBlockState(p) || t instanceof Task.UseDoor d && there != null && there.getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN).filter(o -> o == d.open()).isPresent(); } // (a door that stood as wanted already is done)

    private static final Map<String, String> KINDS = Map.ofEntries(Map.entry("NO_PATH", "no way there: "), Map.entry("BLOCKED_BLOCK", "in the way: "), Map.entry("BLOCKED_MOB", "in the way: "), Map.entry("BLOCKED_FLUID", "in the way: "), Map.entry("UNBREAKABLE", "in the way, and nothing breaks it: "),
            Map.entry("OUT_OF_REACH", "out of your reach: "), Map.entry("NO_FACE", "nothing to set it against: "), Map.entry("NO_TOOL", "no tool on you for it: "), Map.entry("NO_BLOCKS", "no blocks on you for it: "), Map.entry("CONTAINER", "in the way, with things in it: "), Map.entry("GUARD", "you held back: "), Map.entry("BODY_REFUSED", "your body couldn't take the step: "), Map.entry("UNKNOWN", "no cause found: "));
    /** A reason as his body logs it, in the words he's told everything else in: "you" for "he", x y z as his tools take them, the log's own marks off (stage 2916). */
    public static String words(String why) {
        String w = why.replaceFirst("^NO_PATH (?=no way)", "").replaceFirst("no way with every planner \\((NO|MAY)_DIG, (\\d+) blocks on him\\)", "no way found there on foot, digging: $1, with $2 block(s) on you to put down").replace("digging: NO,", "not digging,").replace("digging: MAY,", "digging allowed,");
        w = java.util.regex.Pattern.compile("\\b([A-Z]+(?:_[A-Z]+)*)\\b ?").matcher(w).replaceAll(m -> java.util.regex.Matcher.quoteReplacement(KINDS.getOrDefault(m.group(1), m.group())));
        w = w.replaceAll(" \\((?:do[A-Z]|WorkGoal|Consent|ClaudeLife|Owners|Watchdog)[^()]*\\)", "").replaceAll("(-?\\d+), (-?\\d+), (-?\\d+)", "$1 $2 $3").replaceAll("[: ]+$", "");
        return w.replaceAll("\\bhe hasn't\\b", "you haven't").replaceAll("\\bhe isn't\\b", "you aren't").replaceAll("\\bhe doesn't\\b", "you don't").replaceAll("\\bhe wasn't\\b", "you weren't").replaceAll("\\bhimself\\b", "yourself").replaceAll("\\bhis\\b", "your").replaceAll("\\bhim\\b", "you").replaceAll("\\bhe's got\\b", "you've got").replaceAll("\\bhe's\\b", "you're").replaceAll("\\bhe (?:is)\\b", "you are").replaceAll("\\bhe was\\b", "you were").replaceAll("\\bhe has\\b", "you have").replaceAll("\\bhe (do|go)es\\b", "you $1").replaceAll("\\bhe ([a-z]+[^s\\W])s\\b", "you $1").replaceAll("\\bhe\\b", "you");
    }
    /** A part got done since the last look that this job had not done before (the same block dug twice is no headway). */
    boolean fresh() { boolean f = fresh; fresh = false; return f; }
    /** A part that has now failed twice (whatever the words: the second is often "failed a moment ago"), told once. */
    String twice() { String t = twice; twice = null; return t; }
    /** What went wrong in it so far, for a job still running. */
    String sofar() { return Broken.of(me, broke, true) + (missed.isEmpty() ? "" : " So far " + missed.values().stream().mapToInt(x -> x).sum() + " of " + parts + " parts missed, the last: " + List.copyOf(missed.keySet()).get(missed.size() - 1) + ".")
            + (kills.isEmpty() ? "" : " Killed in it so far: " + String.join(", ", kills.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList()) + "."); }
    private int held, dry; com.claudemod.entity.life.Skills.Step step; /** The step his call began with. */ private com.claudemod.entity.life.Skills.Step first;
    /** The step of this job his hands are on (null: it has none, or none yet; the one before it was another job's). */
    public static com.claudemod.entity.life.Skills.Step step(ClaudeEntity g) { Job j = on(g); return j == null ? null : j.step; }
    public static void step(ClaudeEntity g, com.claudemod.entity.life.Skills.Step st) { Job j = on(g); if (j == null) return; j.step = st;
        if (!j.cut.isEmpty()) { ClaudeMod.LOGGER.info("[Claude job] {} {}: it goes on ({} begins), so it wasn't stopped: {} (Job.step)", j.id, j.what, st.skill(), j.cut); j.said.add("broken off for a while: " + j.cut); j.cut = ""; } // (told as its end it was a false one: 257 s of fetching his pile that \"can't be told\", dragon run 11:18:52-11:20:57 12-22; stage 3098)
        if (j.first == null) { j.first = st; Integer n = com.claudemod.director.ClaudeLife.along(g, st); j.held = n == null ? 0 : n; } }
    /** The job in hand is his own call of that skill, not one that got to it on its own. */
    public static boolean calls(ClaudeEntity g, String skill) { Job j = on(g); return j != null && j.first != null && j.first.skill().equals(skill); }
    /** A collect digs what is in sight and ends, an obtain cooks the one herd it found, a small step of it comes up short: with less than his call asked for it goes on, like a player asked for a stack, until two goes in a row get it no nearer, or one that ends on a no (18 calls for one stack of netherrack, 21:50 12-21; three for a pair of leggings, 10:13 12-22, stages 3081 and 3082). */
    public static com.claudemod.entity.life.Skills.Step more(ClaudeEntity g) {
        Job j = on(g); Integer now = j == null || j.first == null || !j.cut.isEmpty() || j.said.isEmpty() ? null : com.claudemod.director.ClaudeLife.along(g, j.first); if (now == null || now == Integer.MAX_VALUE) return null;
        j.dry = now > j.held ? 0 : j.dry + 1; j.held = now; return j.dry >= (j.said.get(j.said.size() - 1).startsWith("failed") ? 1 : 2) ? null : j.first;
    }
    private int ranAt = -1000;
    /** His body ran from them: the step he was on begins again once he's clear (it plans from where he is then), and he hears that, with what being back among them is reckoned to cost. Null: the job has no step, or it is over. */
    public static com.claudemod.entity.life.Skills.Step again(ClaudeEntity g, String who, double backHp) {
        Job j = on(g); if (!Mind.on(g) || j == null || j.starting || !j.cut.isEmpty() || j.step == null) return null;
        if (g.tickCount - j.ranAt > 300) { j.ranAt = g.tickCount; Mind.of(g).event("[body] You backed off from " + who + ". Your job goes on once you're clear of them; back among them it's reckoned to cost you about " + Math.max(1, Math.round(backHp)) + " health in 10 s. `stop` if you'd rather not. " + Tools.you(g), true); }
        return j.step;
    }
    /** The walk this job is, while he isn't there yet: his body's run or cover puts its steps down, never the walk (rr-audit 00:39:04 and 00:40:04 12-22: a run from a zombie ended his `go` to the guild twice, 1729 blocks left both times; stage 2945). Null: it is no walk, or he's there. */
    public static Task.GoTo walk(ClaudeEntity g) { Job j = on(g); return j == null || j.to == null || !j.cut.isEmpty() || Math.sqrt(j.to.distSqr(g.blockPosition())) <= j.within ? null : new Task.GoTo(j.to, j.within); }
    /** Something wiped his work (not the job's own first step). It is over once his hands are empty, and the end says this. */
    public static void cut(ClaudeEntity g, String why) { Job j = on(g); if (j != null && !j.starting && j.cut.isEmpty()) j.cut = words(why); }
    /** The part in hand was taken off him. Put back or with other work queued it is a detour; with nothing left behind it, the job was wiped (its last walk is in hand, not in the queue: stage 2976). */
    public static void dropped(ClaudeEntity g, Task t) {
        Job j = on(g); if (j == null) return; boolean own = j.keeps; j.keeps = false;
        if (own || t == null || t == j.before || t instanceof Task.Wait || !g.tasks.isEmpty() || Boolean.TRUE.equals(Watchdog.achieved(g, t)) || g.coverTasks().stream().anyMatch(x -> x == t)) return;
        cut(g, "something of your own dropped " + say(g, t) + " before it was done");
    }
    /** The next drop is the job's own doing (an exact walk held short of a cell someone stepped onto). */
    public static void keeps(ClaudeEntity g) { Job j = on(g); if (j != null) j.keeps = true; }
    private final Map<ItemEntity, BlockPos> wants = new LinkedHashMap<>(); private int graspAt = -1, walks;
    /** `take`: the things he's after, each with where his walk to it goes. The job is over when they're in his pack, or it's plain why not (it was "over after 0.1 s. Your pack is as it was" with the leggings in his pack a moment later, 01:16:28 12-22; stage 2931). */
    static void wants(ClaudeEntity g, Map<ItemEntity, BlockPos> what) { Job j = on(g); if (j != null) { j.wants.clear(); j.wants.putAll(what); } }
    public static boolean wants(ClaudeEntity g) { Job j = on(g); return j != null && !j.wants.isEmpty(); }
    /** What he was after is his already, or gone: the walk to where it lay goes, and with nothing else to fetch all that is left of the way. (The dragon run of 12-22, death 6: the rod in his pack at 10:48:04.7, and ten seconds more of trying to stand on its cell, eleven blazes about; stage 3052.) */
    public static void fetched(ClaudeEntity g) {
        Job j = on(g); if (j == null || j.wants.isEmpty() || !j.cut.isEmpty() || g.currentTask == null && g.tasks.isEmpty()) return;
        var left = new java.util.ArrayList<BlockPos>(); var bare = new java.util.HashSet<BlockPos>(); j.wants.forEach((i, q) -> { if (i.isAlive() || i.getItem().isEmpty() && pack(g).getOrDefault(i.getItem().getItem(), 0) <= j.pack.getOrDefault(i.getItem().getItem(), 0)) left.add(q); else bare.add(q); }); /* (an empty one not in his pack ran together with the one beside it) */ if (bare.isEmpty()) return;
        var cover = g.coverTasks(); java.util.function.Predicate<Task> done = x -> cover.stream().noneMatch(y -> y == x) && (left.isEmpty() ? x instanceof Task.GoTo || x instanceof Task.Break || x instanceof Task.Place || x instanceof Task.Leap || x instanceof Task.Pillar : x instanceof Task.GoTo w && bare.contains(w.pos()) && left.stream().noneMatch(q -> q.distSqr(w.pos()) <= 1));
        int n = g.tasks.size(); g.tasks.removeIf(done); n -= g.tasks.size(); boolean now = g.currentTask != null && done.test(g.currentTask); if (n == 0 && !now) return;
        ClaudeMod.LOGGER.info("[Claude job] {} {}: {} fetched already, {} still to fetch: {} step(s) of the way there go{} (Job.fetched)", j.id, j.what, bare.size(), left.size(), n + (now ? 1 : 0), now ? ", the " + g.currentTask.getClass().getSimpleName() + " in hand too" : "");
        if (now) { j.keeps = true; com.claudemod.director.ClaudeLife.dropCurrent(g); g.getNavigation().stop(); }
    }
    /** His walks to them are done: stands on it till it comes, goes after one that has moved, says why one stays. True: not over yet. */
    public static boolean taking(ClaudeEntity g) {
        Job j = on(g); if (j == null || j.wants.isEmpty()) return false; if (!j.cut.isEmpty()) { j.wants.clear(); return false; }
        if (j.graspAt < 0) j.graspAt = g.tickCount;
        for (var it = j.wants.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next(); ItemEntity i = e.getKey(); String why = null; BlockPos now = i.isAlive() ? Tools.lies(g, i) : null;
            if (!i.isAlive()) { if (!i.getItem().isEmpty() && pack(g).getOrDefault(i.getItem().getItem(), 0) <= j.pack.getOrDefault(i.getItem().getItem(), 0)) why = "gone before you had it"; /* (an empty one ran together with the one beside it) */ else { it.remove(); j.graspAt = -1; continue; } }
            else if (!g.inventory.hasRoomFor(i.getItem())) why = "no room for it in your pack";
            else if (g.getBoundingBox().inflate(1, 0.5, 1).intersects(i.getBoundingBox())) { if (g.tickCount - j.graspAt <= 80) return true; why = "4 s by it and it doesn't come to you" + (i.hasPickUpDelay() ? ": nobody can pick it up yet" : ""); }
            else if (now == null) why = "out of your sight now";
            else if (now.equals(e.getValue()) || ++j.walks > 3) why = "you didn't get to it";
            else { e.setValue(now); g.tasks.add(new Task.GoTo(now, 0.6)); j.graspAt = -1; return true; }
            j.parts++; j.miss("the " + Tools.stack(i.getItem()) + " at " + xyz(now == null ? e.getValue() : now), why); it.remove(); j.graspAt = -1;
        }
        return false;
    }
    private void miss(String part, String why) { missed.merge(part + ": " + why, 1, Integer::sum); if (fails.merge(part, 1, Integer::sum) == 2) twice = part + " has now failed twice, the last time: " + why; }
    /** Stopped or replaced: over now. */
    public static void over(ClaudeEntity g, String why) { Job j = on(g); if (j == null) return; if (j.cut.isEmpty()) j.cut = why; close(g); }

    /** Nothing of it is left to do: its end, written down. Null when he was on none. */
    public static Job close(ClaudeEntity g) {
        Job j = on(g); if (j == null) return null;
        if (!j.open.isEmpty() && j.cut.isEmpty()) j.cut = Question.text(g, j); // (the held dig was all there was to do: his hands were free before it was asked)
        j.ended = g.tickCount; j.result = j.tell(g);
        ClaudeMod.LOGGER.info("[Claude job] {} {}: {}", j.id, j.what, j.result);
        return j;
    }
    /** How the jobs since that tick really ended, oldest first ("" when each of them went through clean). */
    public static String trouble(ClaudeEntity g, int since) {
        List<String> out = new ArrayList<>();
        for (Job j : g.jobs) if (j.began >= since && j.ended >= 0 && j.trouble()) out.add(j.what + ": " + j.result);
        return String.join(" | ", out);
    }
    /** Cut off, or what was asked isn't so; where that can't be told, parts that failed and nothing in his pack to show for it (one walk short of a job that went well is no trouble). */
    public boolean trouble() { return !cut.isEmpty() || end != null && !end.ok() || Boolean.FALSE.equals(so) || so == null && !missed.isEmpty() && result.endsWith(SAME); }

    /** He set it there in a job that's still on, or over for less than a minute. */
    public static boolean just(ClaudeEntity g, net.minecraft.core.GlobalPos at) { return g.jobs.stream().anyMatch(x -> x.put.contains(at) && (x.ended < 0 || g.tickCount - x.ended < 1200)); }
    /** A job of his put the block there, where nothing stood. */
    public static boolean sets(ClaudeEntity g, net.minecraft.core.GlobalPos at) { return g.jobs.stream().anyMatch(x -> x.world.containsKey(at) && x.world.get(at).canBeReplaced()); }
    private String tell(ClaudeEntity g) {
        String why = end != null ? end.says() : cut + (cut.isEmpty() || far.isEmpty() ? "" : ". So far: " + far); StringBuilder b = new StringBuilder(end != null ? end.ok() ? "done after " : "not done, after " : cut.isEmpty() ? "over after " : "stopped before its end, after ").append(secs(ended - began)).append(why.isEmpty() ? "." : ": " + why + (why.endsWith(".") ? "" : ".")).append(Broken.of(g, broke, false));
        if (ask != null) { var a = ask.look(g, this); so = a.so(); String own = said.isEmpty() ? "" : said.get(said.size() - 1); boolean no = so == null && own.startsWith("failed"), other = Boolean.FALSE.equals(so) && own.startsWith("done"); if (no) so = false; // (a step that says it failed is word enough)
            if (other) { so = null; if (a.how() != null) b.append(" What shows: ").append(a.how()).append("."); } // (done another way by its own word: his full bucket when a bucket was asked for. Both are told, his mind judges)
            else if (a.how() != null && !no) b.append(so == null ? " Whether that did what you wanted can't be told from here" : so ? " Done" : " Not done").append(a.how().isEmpty() ? "." : ": " + a.how() + "."); }
        if (to != null) { double d = Math.sqrt(to.distSqr(g.blockPosition())); b.append(d < 1 ? " You're there." : " You're " + (d < 10 ? String.format(java.util.Locale.ROOT, "%.1f", d) : "" + (int) d) + " blocks from it" + (!beside.isEmpty() && d <= 4 ? ", beside the " + beside + " that fills that spot" : "") + "."); }
        if (!missed.isEmpty() && !Boolean.TRUE.equals(so)) { // (what was asked is so: a part that missed on the way there is his body's business)
            int n = missed.values().stream().mapToInt(x -> x).sum(), i = 0; b.append(" ").append(n).append(" of ").append(parts).append(" parts did not do what they were for: ");
            for (var e : missed.entrySet()) { if (i == 4) { b.append("; and ").append(missed.size() - 4).append(" more"); break; } b.append(i++ == 0 ? "" : "; ").append(e.getKey()).append(e.getValue() > 1 ? " (" + e.getValue() + " times)" : ""); }
            b.append(".");
        }
        if (!unsaid.isEmpty() && !Boolean.TRUE.equals(so)) b.append(" ").append(some(unsaid)).append(": over, with nothing to show for it and no word why.");
        kills.forEach((k, n) -> feats.merge("killed the " + k, n, Math::max));
        if (!feats.isEmpty()) b.append(" You ").append(some(feats)).append(".");
        loot.forEach((who, l) -> { String s = things(me, l); if (!s.isEmpty() && !(who.equals("what you dug") && why.contains("; there lies ")) /* (a single `dig` says that itself) */) b.append(" From ").append(who).append(" there lies ").append(s).append("."); });
        String left = Broken.left(g, true); return b.append(Broken.world(g, this)).append(Mind.of(g).outdated()).append(left.isEmpty() ? "" : " " + left).append(lying()).append(took.isEmpty() ? "" : " " + others(took)).append(com.claudemod.body.Body.ore(g)).append(worn(g)).append(" ").append(gained(g)).toString();
    }
    private static String some(Map<String, Integer> m) { return String.join("; ", m.entrySet().stream().limit(4).map(e -> e.getKey() + (e.getValue() > 1 ? " (" + e.getValue() + " times)" : "")).toList()) + (m.size() > 4 ? "; and " + (m.size() - 4) + " more" : ""); }
    /** What's left on each thing in his pack and hands that wears down, by kind, the most worn first. */
    private final Map<Item, List<Integer>> uses;
    private static Map<Item, List<Integer>> uses(ClaudeEntity g) { Map<Item, List<Integer>> m = new LinkedHashMap<>(); java.util.stream.Stream.concat(g.getInventory().items.stream(), g.getInventory().offhand.stream()).filter(ItemStack::isDamageableItem).forEach(t -> m.computeIfAbsent(t.getItem(), k -> new ArrayList<>()).add(t.getMaxDamage() - t.getDamageValue())); m.values().forEach(java.util.Collections::sort); return m; }
    /** What it cost his tools, each by itself. (Main, 12-25: eight tunnels took his iron pickaxe down, and no report said so) shortcut: two of a kind that both wore are told apart by their order; if one wore past the other, what each lost is swapped, what's left is right. */
    private String worn(ClaudeEntity g) {
        List<String> l = new ArrayList<>(); uses(g).forEach((i, now) -> { List<Integer> was = new ArrayList<>(uses.getOrDefault(i, List.of())); if (was.size() != now.size()) return; now.removeIf(n -> was.remove(n)); /* (untouched) */ for (int j = 0; j < now.size(); j++) if (now.get(j) < was.get(j)) l.add(id(i) + " " + (was.get(j) - now.get(j)) + ", " + now.get(j) + " left"); });
        return l.isEmpty() ? "" : " Uses worn off: " + String.join("; ", l) + ".";
    }
    /** What his pack gained and lost since it began. */
    private String gained(ClaudeEntity g) {
        Map<String, Integer> now = names(g); List<String> up = new ArrayList<>(), down = new ArrayList<>(); var all = new java.util.LinkedHashSet<>(now.keySet()); all.addAll(names.keySet());
        for (String i : all) { int d = now.getOrDefault(i, 0) - names.getOrDefault(i, 0); if (d > 0) up.add(d + " " + i); else if (d < 0) down.add(-d + " " + i); }
        return up.isEmpty() && down.isEmpty() ? SAME : (up.isEmpty() ? "" : "Got " + String.join(", ", up) + ".") + (down.isEmpty() ? "" : (up.isEmpty() ? "" : " ") + "Gone from your pack: " + String.join(", ", down) + ".");
    }
    public static Map<Item, Integer> pack(ClaudeEntity g) {
        Map<Item, Integer> m = new LinkedHashMap<>(); var inv = g.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { var s = inv.getItem(i); if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum); }
        return m;
    }
    /** All he has on him, by the name each thing bears. */
    private final Map<String, Integer> names;
    public static Map<String, Integer> names(net.minecraft.world.entity.player.Player p) {
        Map<String, Integer> m = new LinkedHashMap<>(); var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) { var s = inv.getItem(i); if (!s.isEmpty()) m.merge(Knowledge.id(s), s.getCount(), Integer::sum); }
        return m;
    }
    public static String id(Item i) { var k = BuiltInRegistries.ITEM.getKey(i); return k.getNamespace().equals("minecraft") ? k.getPath() : k.toString(); }
    static String secs(int ticks) { return ticks < 200 ? String.format(java.util.Locale.ROOT, "%.1f s", ticks / 20.0) : ticks / 20 + " s"; }
    /** "the nether", "the overworld". */
    public static String the(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> world) { return "the " + world.location().getPath().replaceFirst("^the_", ""); }
    public static String xyz(BlockPos p) { return p.getX() + " " + p.getY() + " " + p.getZ(); }
    /** A part of his work in words. */
    public static String say(ClaudeEntity g, Task t) {
        return switch (t) {
            case null -> "nothing";
            case Task.GoTo x -> "the walk to " + xyz(x.pos());
            case Task.Break x -> "the dig at " + xyz(x.pos());
            case Task.Place x -> "the " + id(x.item()) + " to go down at " + xyz(x.pos());
            case Task.Attack x -> { var e = ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(x.target()); yield "the fight with " + (e == null ? "one that's gone now" : "the " + e.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT)); }
            case Task.Pickup x -> "picking up what lies there";
            case Task.Pocket x -> "the wait in your pocket by the spawner at " + xyz(x.spawner()) + " (what comes to its window is hit, their fireballs go on your shield" + (on(g) == null || g.getLastHurtMobTimestamp() <= on(g).began ? "" : "; your last hit from it " + Math.max(0, g.tickCount - g.getLastHurtMobTimestamp()) / 20 + " s ago") + (g.work.pocketRods().isEmpty() ? "" : "; " + g.work.pocketRods()) + ")";
            default -> { BlockPos p = Watchdog.target(t); yield t.getClass().getSimpleName().replaceAll("(?<=[a-z])(?=[A-Z])", " ").toLowerCase(java.util.Locale.ROOT) + (p == null ? "" : " at " + xyz(p)); }
        };
    }
}
