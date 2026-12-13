package com.claudemod.entity.life;

import com.claudemod.entity.ClaudeEntity;

import java.util.*;

/** Their word on how a kind of job is done (a size, a width, a height, a spacing ...), kept with him as standing specs under "job.param" keys
 *  in his prefs ("highway.width" = "3"), read by that job's builder every time it runs, shown back in his facts, changed or cleared ("none") by their word.
 *  One registry of what a builder of his reads and what it can build: a spec outside it, or a value it can't build, is refused out loud, never a
 *  "will do" and then the default (Day to Day 12-13, the user: "he can be prompted virtually anything ... accurate"; "make the highway 3 wide" and
 *  "your nether portals should be 3 wide" were agreed to and built 2 wide). The older standing keys with numbers keep their names and get their limits here. */
public final class JobSpec {
    /** key: "job.param" (or an older standing key); what it sets; the legal range; the default; the limits in his words. */
    public record Param(String key, String what, int min, int max, int dflt, String limits) {}
    static final Map<String, Param> PARAMS = new LinkedHashMap<>();
    /** A spec that's a choice of words (house.wood: spruce ...), not a number. */
    static final Map<String, List<String>> CHOICES = new LinkedHashMap<>();
    private static void add(String key, String what, int min, int max, int dflt, String limits) { PARAMS.put(key, new Param(key, what, min, max, dflt, limits)); }
    static {
        add("highway.width", "the Nether highway's floor, blocks across", 1, 9, 2, "a highway floor is 1 to 9 wide");
        add("highway.torch_every", "torches along the Nether highway, one every so many rows on its floor's edge (0: none)", 0, 64, 0, "torches go every 1 to 64 rows (0 for none)");
        add("portal.width", "a nether portal he builds: its opening, blocks across (the frame is 2 more)", 2, 21, 2, "a nether portal's opening goes 2 to 21 wide (the game's limit)"); // (any legal frame, from scaffold towers: stages 2280-2282)
        add("portal.height", "a nether portal he builds: its opening, blocks high (the frame is 2 more)", 3, 21, 3, "a nether portal's opening goes 3 to 21 high (the game's limit)");
        add("farm.plots", "his farm, laid out when he first plans it: how many 9 by 9 plots side by side (one water block in each wets all 80 round it)", 1, 4, 0, "my farms are rows of 9 by 9 plots, 1 to 4 of them");
        add("house.width", "his own house: blocks across its front, walls included (even: a two-block ridge)", 5, 9, 7, "my houses go 5 to 9 wide (past 9 my roof's span is out of my reach)");
        add("grove.count", "the sapling groves round his mine and house: how many spots, in rings of 8 (5, 10, 15 ... out)", 8, 40, 0, "my groves go 8 to 40 saplings round the base");
        add("nook.width", "his mine's base nook (chests across its back, bed and table in its side wall): its opening, blocks across; laid out when he first digs one", 2, 4, 2, "my base nook goes 2 to 4 wide");
        add("house.depth", "his own house: blocks front to back, walls included", 5, 15, 0, "my houses go 5 to 15 deep");
        CHOICES.put("house.wood", List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry"));
        add("tunnel_width", "his mine's tunnels, blocks across", 1, 5, 2, "my tunnels go 1 to 5 wide");
        add("tunnel_height", "his mine's tunnels, blocks high", 2, 4, 4, "my tunnels go 2 to 4 high");
        add("torch_every", "torches along his tunnels, every so many blocks", 3, 64, 6, "torches go every 3 to 64 blocks");
        add("branch_every", "side branches off his main tunnel, every so many blocks (0: none)", 0, 32, 4, "branches go every 0 to 32 blocks");
        add("branch_length", "his side branches' length", 2, 32, 16, "branches run 2 to 32 long");
    }

    /** Their word as the builder reads it ("spruce planks" -> spruce). */
    public static String norm(String key, String v) { return CHOICES.containsKey(key) ? v.replace("_planks", "").replace(" planks", "").replace(" wood", "").trim().replace(' ', '_') : v; }
    public static String choice(ClaudeEntity g, String key) { String v = g.prefs.get(key); return v != null && CHOICES.containsKey(key) && CHOICES.get(key).contains(v) ? v : null; }

    /** The new "job.param" keys, for the reply schema's standing key list. */
    public static List<String> specKeys() { List<String> k = new ArrayList<>(PARAMS.keySet().stream().filter(x -> x.contains(".")).toList()); k.addAll(CHOICES.keySet()); return k; }

    /** For the chat guide: the specs he keeps and their limits, and the rule for what he can't. */
    public static String prompt() {
        StringBuilder sb = new StringBuilder("\nSTANDING SPECS: their word on how a kind of job is done goes in \"standing\" as a key below, kept for every time that job runs until they change it (\"none\" clears it): ");
        for (Param p : PARAMS.values()) if (p.key().contains(".")) sb.append(p.key()).append(" (").append(p.what()).append("; ").append(p.min()).append("-").append(p.max()).append(p.dflt() > 0 ? ", default " + p.dflt() : ", default: his own choice").append("), ");
        for (var e : CHOICES.entrySet()) sb.append(e.getKey()).append(" (one of ").append(String.join(", ", e.getValue())).append("), ");
        sb.append("e.g. \"make the highway 3 wide\" -> highway.width 3; \"your nether portals should be 3 wide\" -> portal.width 3; \"build the house out of spruce, 9 by 7\" -> house.wood spruce, house.width 9, house.depth 7 and the step build_my_place (your house is designed from them when it's first built). ");
        sb.append("A size for one build goes in its step's target, not standing: \"build a 10 by 10 portal here\" -> build_portal \"10 by 10\" (where exact_them or near_them); \"a giant nether portal\" -> build_portal \"giant\" (21 by 21, the game's biggest); the code counts the obsidian and says what's short and how long. ");
        sb.append("A parameter with no key here or among the standing keys, or a value outside its limits: your text says plainly you can't do that (yet) and why; never \"will do\" and then the default. ");
        sb.append("A spec kept or refused is no job: new_goal stays \"\" and steps stay empty unless they also ask for work now (\"make the highway 3 wide\" alone sets highway.width; \"build the highway, 3 wide\" sets it and builds).\n");
        return sb.toString();
    }

    /** Null when the value can be kept; else why not, in his words. A key no builder of his reads is refused too. */
    public static String check(String key, String value) {
        if (CHOICES.containsKey(key)) { String v = norm(key, value); return value.isEmpty() || value.equals("none") || CHOICES.get(key).contains(v) ? null : "can't build it out of " + value + ": " + key.replace('.', ' ').replace("house wood", "my house's wood") + " is one of " + String.join(", ", CHOICES.get(key)); }
        Param p = PARAMS.get(key);
        if (p == null) return key.contains(".") ? "I can't do that yet: my builds have no " + key.replace('.', ' ').replace('_', ' ') + " setting" : null; // (an older standing key with no number: the code that reads it decides)
        if (value.isEmpty() || value.equals("none") || value.equals("off")) return null;
        Integer n = number(value);
        if (n == null) return "\"" + value + "\" isn't a number of blocks for " + p.what();
        if (n < p.min() || n > p.max()) return "can't do " + n + ": " + p.limits();
        return null;
    }

    /** The spec's value (their word, else the default). */
    public static int get(ClaudeEntity g, String key) { Param p = PARAMS.get(key); Integer n = number(g.prefs.getOrDefault(key, "")); return n != null && n >= p.min() && n <= p.max() ? n : p.dflt(); }
    public static int get(ClaudeEntity g, String key, int dflt) { Integer n = number(g.prefs.getOrDefault(key, "")); Param p = PARAMS.get(key); return n != null && (p == null || n >= p.min() && n <= p.max()) ? n : dflt; }
    public static boolean set(ClaudeEntity g, String key) { return g.prefs.containsKey(key); }

    private static Integer number(String v) { var m = java.util.regex.Pattern.compile("-?\\d+").matcher(v); return m.find() ? Integer.valueOf(m.group()) : null; }

    /** What he can't do of their last word, said once with his reply. */
    static final Map<UUID, List<String>> REFUSED = new HashMap<>();
    public static int refusedCount(ClaudeEntity g) { var r = REFUSED.get(g.getUUID()); return r == null ? 0 : r.size(); }
    public static void refused(ClaudeEntity g, String why) { REFUSED.computeIfAbsent(g.getUUID(), k -> new ArrayList<>()).add(why); com.claudemod.ClaudeMod.LOGGER.info("[Claude command] their spec refused: {} (JobSpec)", why); }

    /** His reply line, honest about what he can't: with nothing else to do it says only that; else that follows what he will do. */
    public static String truth(ClaudeEntity g, String line, boolean doing) {
        List<String> r = REFUSED.remove(g.getUUID());
        if (r == null || r.isEmpty()) return line;
        String why = String.join("; ", r);
        return doing && line != null && !line.isBlank() ? line + " (but " + why + ")" : why;
    }
}
