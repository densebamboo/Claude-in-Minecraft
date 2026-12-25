package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.LearnedStore;
import com.claudemod.mind.Job;
import com.claudemod.mind.Mind;
import com.claudemod.mind.Tools;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Calls of his own in a row, kept under a name outside every world, their spots told from a start and a direction. Put in, each goes to the tool it always goes to, so none can do what he couldn't. He writes them, nobody else. */
public final class Routine implements Move {
    private static final LearnedStore.Kind KIND = LearnedStore.Kind.ROUTINE;
    static final Act ACT = new Act("routine", "A row of calls of your own making, under a name. It stays yours in every world, and goes the same way each time, from the start and in the direction you give it. It's one job: a call in it that fails, or ends by its `until`, stops it there, and you hear which and why. With only the name you get how it goes, with nothing the names of all.",
        "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\"},"
        + "\"calls\":{\"type\":\"array\",\"items\":{\"type\":\"object\"},\"description\":\"to keep it: calls for your hands, in order, each {\\\"tool\\\": {what it takes}}. In them ^left ^up ^forward is a spot as seen from the start, in whole blocks (^0 ^1 ^-4), ^forward, ^back, ^left or ^right alone a direction, and ^ before a name out of `with` what that says; sums go too: ^size-1. An empty list drops it\"},"
        + "\"with\":{\"type\":\"object\",\"description\":\"by name, what may differ from one time to the next: a number, a word, or a direction like ^left. Given with `calls` it holds wherever a later call leaves it out\"},"
        + "\"at\":{\"type\":\"string\",\"description\":\"to do it: where it starts, x y z\"},\"facing\":{\"type\":\"string\",\"enum\":[\"north\",\"east\",\"south\",\"west\"],\"description\":\"to do it: which way forward is\"},\"step\":{\"type\":\"integer\",\"description\":\"begin with that call of it; left out: the first\"}," + Body.THEIRS + "}}", Routine::of);

    private record Step(String tool, JsonObject in) { @Override public String toString() { return "`" + tool + "` " + Tools.brief(in); } }
    private final Mind m; private final String name, from; private final List<Step> steps; private int at; private final List<String> said = new ArrayList<>();
    private Routine(Mind m, String name, String from, List<Step> steps, int at) { this.m = m; this.name = name; this.from = from; this.steps = steps; this.at = at; }

    private static Object of(Mind m, JsonObject in) {
        String name = Tools.str(in, "name"), bot = m.g.getGameProfile().getName(); if (name.isBlank()) return names(m.g).isEmpty() ? "You have none." : names(m.g).strip();
        JsonObject kept = LearnedStore.load(bot, KIND, name), with = in.has("with") ? in.getAsJsonObject("with") : new JsonObject(); boolean does = in.has("at"); String said = ""; if (with.entrySet().stream().anyMatch(e -> !e.getValue().isJsonPrimitive())) return "failed: each of `with` is one number or word.";
        if (in.has("calls")) {
            JsonArray calls = in.getAsJsonArray("calls"); if (calls.isEmpty()) return kept != null && LearnedStore.delete(bot, KIND, name) ? "\"" + name + "\" is gone." : none(m.g, name);
            try { steps(calls, with, BlockPos.ZERO, Direction.NORTH); } catch (IllegalArgumentException e) { return "failed: nothing kept. " + e.getMessage(); }
            said = "Kept" + (kept == null ? "" : ", in place of " + title(m.g, kept)) + ": "; if (kept == null) kept = new JsonObject(); kept.addProperty("name", name); kept.add("with", with); kept.add("calls", calls); if (!LearnedStore.save(bot, KIND, name, kept)) return "failed: it couldn't be written down.";
        } else if (kept == null) return none(m.g, name);
        JsonObject has = kept.getAsJsonObject("with"); if (!does) return said.isEmpty() ? title(m.g, kept) + ": " + kept.get("calls") : said + title(m.g, kept) + "; " + kept.getAsJsonArray("calls").size() + " calls.";
        BlockPos at = Hand.xyz(Tools.str(in, "at")); if (at == null) return "failed: `at` takes x y z, whole numbers."; Direction to = Direction.byName(Tools.str(in, "facing").toLowerCase(java.util.Locale.ROOT)); if (to == null || to.getAxis().isVertical()) return "failed: `facing` takes north, east, south or west.";
        for (String k : with.keySet()) if (!has.has(k)) return "failed: there's no " + k + " in it: " + title(m.g, kept) + "."; JsonObject all = has.deepCopy(); with.entrySet().forEach(e -> all.add(e.getKey(), e.getValue()));
        try {
            List<Step> steps = steps(kept.getAsJsonArray("calls"), all, at, to); if (Body.theirs(in)) steps.forEach(s -> s.in.addProperty("theirs", true)); int from = in.has("step") ? in.get("step").getAsInt() : 1;
            return from < 1 || from > steps.size() ? "failed: it has the steps 1 to " + steps.size() + "." : new Routine(m, name, Job.xyz(at), steps, from - 1);
        } catch (IllegalArgumentException e) { return "failed: " + e.getMessage(); }
    }
    private static String none(ClaudeEntity g, String name) { return "failed: you have no routine called " + name + "." + names(g); }
    private static String title(ClaudeEntity g, JsonObject kept) { JsonObject with = kept.getAsJsonObject("with"); return kept.get("name").getAsString() + (with.isEmpty() ? "" : " (" + with.entrySet().stream().map(e -> e.getKey() + " " + e.getValue().getAsString()).collect(Collectors.joining(", ")) + ")") + (here(g, kept) ? ", " + times(kept.get("done").getAsInt()) + ", " + (kept.has("step") ? "one more at step " + kept.get("step").getAsInt() + " of " + kept.getAsJsonArray("calls").size() + ", begun at " : "the last at ") + kept.get("last").getAsString() : ""); }
    /** His own, by name, with what holds in them; "" for none. */
    public static String names(ClaudeEntity g) { return !Body.on() ? "" : LearnedStore.all(g.getGameProfile().getName(), KIND).stream().map(o -> title(g, o)).collect(Collectors.collectingAndThen(Collectors.joining("; "), s -> s.isEmpty() ? "" : "\nRoutines of yours: " + s + ".")); }

    private static List<Step> steps(JsonArray calls, JsonObject with, BlockPos at, Direction to) {
        List<Step> out = new ArrayList<>();
        for (JsonElement c : calls) try {
            if (!(c instanceof JsonObject o) || o.size() != 1 || !(o.entrySet().iterator().next().getValue() instanceof JsonObject in)) throw new IllegalArgumentException("a call is one tool with what it takes, like {\"go\": {\"to\": \"^0 ^0 ^1\"}}");
            String tool = o.keySet().iterator().next(); if (tool.equals("routine") || Body.ACTS.stream().noneMatch(a -> a.name().equals(tool))) throw new IllegalArgumentException("only a tool of your hands can be in it, and no other routine");
            if (in.has("theirs")) throw new IllegalArgumentException("`theirs` isn't kept: give it each time, with `at`"); out.add(new Step(tool, put(in, with, at, to).getAsJsonObject()));
        } catch (IllegalArgumentException e) { throw new IllegalArgumentException("Call " + (out.size() + 1) + ", " + c + ": " + e.getMessage() + "."); }
        return out;
    }
    private static JsonElement put(JsonElement e, JsonObject with, BlockPos at, Direction to) {
        if (e instanceof JsonObject o) { JsonObject n = new JsonObject(); o.entrySet().forEach(x -> n.add(x.getKey(), put(x.getValue(), with, at, to))); return n; }
        if (e instanceof JsonArray a) { JsonArray n = new JsonArray(); a.forEach(x -> n.add(put(x, with, at, to))); return n; }
        return e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() ? new JsonPrimitive(put(e.getAsString(), with, at, to)) : e;
    }
    private static final String ONE = "\\^([-+*/\\w]*)"; private static final Pattern SPOT = Pattern.compile(ONE + "[ ,]+" + ONE + "[ ,]+" + ONE), WAY = Pattern.compile("(axis=)?\\^(forward|back|left|right)\\b"), VALUE = Pattern.compile(ONE), TERM = Pattern.compile("([-+]?)(\\w+(?:[*/]\\w+)*)");
    private static String put(String s, JsonObject with, BlockPos at, Direction to) {
        Direction left = to.getCounterClockWise();
        s = SPOT.matcher(s).replaceAll(r -> Job.xyz(at.relative(left, sum(r.group(1), with)).above(sum(r.group(2), with)).relative(to, sum(r.group(3), with))));
        s = VALUE.matcher(s).replaceAll(r -> { String e = r.group(1); if (e.matches("[-+*/\\d]*")) throw new IllegalArgumentException("a spot takes three of them, ^left ^up ^forward, in whole blocks"); return Matcher.quoteReplacement(with.has(e) ? with.get(e).getAsString() : e.matches("forward|back|left|right") ? r.group() : "" + sum(e, with)); });
        return WAY.matcher(s).replaceAll(r -> { Direction d = switch (r.group(2)) { case "back" -> to.getOpposite(); case "left" -> left; case "right" -> left.getOpposite(); default -> to; }; return r.group(1) == null ? d.getName() : "axis=" + d.getAxis().getName(); });
    }
    /** Whole numbers and names of them, + - * /. Nothing at all is 0, as in the game's own commands. */
    private static int sum(String e, JsonObject with) {
        int n = 0, end = 0; Matcher t = TERM.matcher(e);
        for (; end < e.length() && t.find() && t.start() == end; end = t.end()) {
            int one = 0; char op = 0; for (String p : t.group(2).splitWithDelimiters("[*/]", 0)) { if (p.length() == 1 && "*/".contains(p)) { op = p.charAt(0); continue; }
                String v = with.has(p) ? with.get(p).getAsString() : p; if (!v.matches("-?\\d{1,7}")) throw new IllegalArgumentException(with.has(p) ? p + " is " + v + ", and there it takes a whole number" : "`with` says nothing of " + p); int i = Integer.parseInt(v); if (op == '/' && i == 0) throw new IllegalArgumentException("^" + e + " divides by 0"); one = op == 0 ? i : op == '*' ? one * i : one / i; }
            n += t.group(1).equals("-") ? -one : one;
        }
        if (end < e.length()) throw new IllegalArgumentException("^" + e + " is no sum of whole numbers and names"); return n;
    }

    @Override public String now() { return name + ", step " + (at + 1) + " of " + steps.size(); }
    boolean more() { return at < steps.size() - 1; }
    String then() { return steps.get(at + 1).tool; }
    @Override public End tick(ClaudeEntity g, Keys k) { return begin(g); }

    /** The step in hand ended like that: the next one is, or how the whole row ended. */
    End next(ClaudeEntity g, End e, Move was) {
        com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}, {}: {}{} (Routine.next)", now(), steps.get(at), e.ok() ? "" : "not done, ", e.says());
        if (!e.ok() || was instanceof Until u && u.met()) return stops(e.says()); done(e.says()); return begin(g);
    }
    /** Each is the move in his hands in its turn, like any order of his: what looks at that (his reflexes, what he hears on the way) finds the step, not a row of them. */
    private End begin(ClaudeEntity g) {
        for (; at < steps.size(); ) {
            count(g, false); Step s = steps.get(at); Object o; try { o = Body.make(m, s.tool, s.in); } catch (RuntimeException x) { com.claudemod.ClaudeMod.LOGGER.warn("[Claude body] {}, {} threw (Routine.begin)", now(), s, x); o = "failed: the tool couldn't take that (" + x.getClass().getSimpleName() + ")"; } Body b = Body.of(g); if (o instanceof Move v) { b.take(v); b.row = this; Job j = Job.on(g); if (j != null) { j.said.clear(); Job.said(g, b.now()); } return null; }
            String says = o.toString(); com.claudemod.ClaudeMod.LOGGER.info("[Claude body] {}, {}: {} (Routine.begin)", now(), s, says); if (says.startsWith("failed")) return stops(says.replaceFirst("^failed: ?", "")); done(says);
        }
        return End.done("all " + at + " steps done; " + times(count(g, true)) + (said.isEmpty() ? "" : ". " + String.join("; ", said)));
    }
    /** How often it's done in this world, where last, and how far it is: nothing else counts for him, and what he last said of it is hours old. */
    private int count(ClaudeEntity g, boolean over) {
        String bot = g.getGameProfile().getName(); JsonObject o = LearnedStore.load(bot, KIND, name); if (o == null) return 1; /* (dropped meanwhile) */ int done = (here(g, o) ? o.get("done").getAsInt() : 0) + (over ? 1 : 0);
        o.addProperty("done", done); o.addProperty("world", g.serverLevel().getSeed()); if (over) o.remove("step"); else o.addProperty("step", at + 1); o.addProperty("last", from + ", day " + (g.serverLevel().getDayTime() / 24000 + 1)); LearnedStore.save(bot, KIND, name, o); return done;
    }
    private static boolean here(ClaudeEntity g, JsonObject kept) { return kept.has("world") && kept.get("world").getAsLong() == g.serverLevel().getSeed(); }
    private static String times(int n) { return "done " + (n == 1 ? "once" : n + " times") + " in this world"; }
    private void done(String says) { if (!says.isEmpty()) said.add(steps.get(at).tool + ": " + says); at++; }
    private End stops(String why) { return End.cant("it stopped at step " + (at + 1) + ", " + steps.get(at) + ": " + why); }
}
