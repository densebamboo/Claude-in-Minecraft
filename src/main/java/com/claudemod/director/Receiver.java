package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.Whereabouts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A hand-over to a player other than the one who asked ("give half the diamonds to Alex", bench 18): the give step's
 * target carries the name, "<item> to <name>". Who is online he reads off the tab list, as any player does; where they
 * are is only what his own eyes and ears have of them (Whereabouts), as for the player he is with. He walks up and
 * tosses it at their feet (Task.Toss with its receiver).
 */
public final class Receiver {
    private Receiver() {}
    private static final Pattern TO = Pattern.compile("^(.+?)\\s+to\\s+(\\S+)$", Pattern.CASE_INSENSITIVE);
    private static final Set<String> ASKER = Set.of("me", "them", "him", "her", "you", "us");
    private static Map<UUID, Map<Item, UUID>> lastTo; // per bot: who his last toss of each item went to (static: fields added live start null)

    /** The other player's name in a give target ("diamond to Alex"), or null: the ordinary give, to the one who asked. */
    public static String name(ServerPlayer asker, String target) {
        Matcher m = target == null ? null : TO.matcher(target.trim());
        if (m == null || !m.matches()) return null;
        String n = m.group(2);
        return ASKER.contains(n.toLowerCase(Locale.ROOT)) || asker != null && n.equalsIgnoreCase(asker.getGameProfile().getName()) ? null : n;
    }

    /** A give step with its item alone when its target names the asker ("diamond to me"); any other step as it is. */
    public static Skills.Step plain(ServerPlayer asker, Skills.Step st) {
        if (!st.skill().equals("give")) return st;
        Matcher m = TO.matcher(st.target().trim());
        return m.matches() && name(asker, st.target()) == null ? new Skills.Step("give", m.group(1).trim(), st.count(), st.where()) : st;
    }

    static List<ServerPlayer> others(ClaudeEntity g, ServerPlayer asker) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : g.server.getPlayerList().getPlayers()) if (!(p instanceof ClaudeEntity) && p != asker) out.add(p);
        return out;
    }

    /** The truth's line on the other players online (the tab list, each with what he knows of where they are); empty: none. */
    public static String truthLine(ClaudeEntity g, ServerPlayer asker) {
        StringBuilder sb = new StringBuilder();
        for (ServerPlayer p : others(g, asker)) sb.append(sb.length() == 0 ? "" : "; ").append(p.getGameProfile().getName()).append(": ").append(Whereabouts.describe(g, p));
        return sb.toString();
    }

    /** His toss went to them (WorkGoal.doToss). */
    public static void gave(ClaudeEntity g, Item item, UUID to) {
        if (lastTo == null) lastTo = new HashMap<>();
        lastTo.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).put(item, to);
    }
    private static boolean lastWentTo(ClaudeEntity g, Item item, UUID to) {
        return lastTo != null && to.equals(lastTo.getOrDefault(g.getUUID(), Map.of()).get(item));
    }

    /** Before the ordinary give: his last toss of this item went to somebody else, so its "already gave them" doesn't hold. */
    public static void before(ClaudeEntity g, ServerPlayer asker, Skills.Step st) {
        if (!st.skill().equals("give") || asker == null || name(asker, st.target()) != null) return;
        Item item = ClaudeLife.giveItem(st.target());
        if (item != null && g.lastGiven.containsKey(item) && lastTo != null && lastTo.getOrDefault(g.getUUID(), Map.of()).get(item) != null && !lastWentTo(g, item, asker.getUUID())) g.lastGiven.remove(item);
    }

    /** A give step for another player: walked over and tossed to them. Null: not one (the ordinary give). */
    public static String give(ClaudeEntity g, ServerPlayer asker, Skills.Step st) {
        String name = st.skill().equals("give") ? name(asker, st.target()) : null;
        if (name == null) return null;
        Matcher m = TO.matcher(st.target().trim()); m.matches();
        String what = m.group(1).trim();
        ServerPlayer to = null; List<String> on = new ArrayList<>();
        for (ServerPlayer p : others(g, asker)) { on.add(p.getGameProfile().getName()); if (p.getGameProfile().getName().equalsIgnoreCase(name)) to = p; }
        if (to == null) return "failed: give " + st.target() + ": nobody called " + name + " is online (the tab list besides them and you: " + (on.isEmpty() ? "nobody" : String.join(", ", on)) + ")";
        String who = to.getGameProfile().getName();
        if (!g.commandActive && (g.playerGoal == null || !g.playerGoal.toLowerCase(Locale.ROOT).contains(who.toLowerCase(Locale.ROOT)))) return "done: nobody asked me to give " + who + " my " + what + ": keeping it (a give is only for when they ask for it)";
        Item item = ClaudeLife.giveItem(what);
        int want = Math.max(1, st.count());
        if (item != null && g.inventory.count(t -> t.is(item)) < want) { String fetch = ClaudeLife.fromMyChests(g, (ServerLevel) g.level(), t -> t.is(item), st); if (fetch != null) return fetch; } // (his chests are his inventory, as for the ordinary give)
        int have = item == null ? 0 : g.inventory.count(t -> t.is(item));
        if (have == 0) return "failed: you don't have " + what + " on you or in your chests";
        Integer last = g.lastGiven.get(item);
        if (last != null && g.tickCount - last < 20 * 180 && lastWentTo(g, item, to.getUUID())) return "done: you already gave " + who + " " + what + " a moment ago (it may be on the ground near them). Do something else";
        Whereabouts.lookFor(g, to); // (a look round for them first)
        BlockPos at = ClaudeLife.groundUnder(g, to);
        if (at == null) return "failed: " + who + " is online but you haven't seen or heard them, so you don't know where they are: ask where " + who + " is";
        int n = Math.min(want, have);
        g.approaching = true;
        g.tasks.add(new Task.GoTo(at, 3));
        g.tasks.add(new Task.Toss(item, n, null, to.getUUID()));
        ClaudeMod.LOGGER.info("[Claude give] {} {} for {} (another player, on their word): {} on him, {} at {} as he knows it; walking over to toss it at their feet (Receiver.give)", n, what, who, have, who, at.toShortString());
        return "walking over to give " + who + " " + n + " " + what;
    }
}
