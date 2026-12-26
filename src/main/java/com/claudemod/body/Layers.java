package com.claudemod.body;

import com.claudemod.director.Knowledge;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.PlaceAim;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.Tags;

/**
 * What lies in a box of cells as he sees it from where he is (Picture's lines), layer by layer: what a layer mostly is and where it isn't, a really mixed one as a map. Names and places only: what's wrong with it is his to say.
 */
public final class Layers {
    /** How many cells a box may hold: as a map that's about a token each. */
    public static final int MOST = 4096;
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ", UNSEEN = "not seen", AIR = "air";

    /** From its lowest corner to its highest, and what stood there before where he knows it's another now. Called on the server's thread; the words come later. */
    public static CompletableFuture<String> box(ClaudeEntity g, BlockPos a, BlockPos b) {
        List<Seen.Old> old = Body.of(g).seen.before(g.serverLevel(), a, b); BlockState[] kept = Body.of(g).seen.kept(g.serverLevel(), a, b); return Picture.cells(g, a, b).thenApplyAsync(s -> {
            int far = 0; for (int i = 0; i < s.length; i++) if (s[i] == null && kept[i] != null) { s[i] = kept[i]; far++; }
            int w = b.getX() - a.getX() + 1, area = w * (b.getZ() - a.getZ() + 1); Map<String, Character> letters = new LinkedHashMap<>(); List<String> out = new ArrayList<>(); String was = null; int from = 0;
            for (int y = b.getY(); y >= a.getY() - 1; y--) { // (from the top down, as a wall stands; layers all of one thing together)
                String[] n = y < a.getY() ? new String[0] : names(s, (y - a.getY()) * area, area); String one = n.length > 0 && List.of(n).stream().allMatch(n[0]::equals) ? n[0] : null;
                if (was != null && !was.equals(one)) { out.add("y " + (from == y + 1 ? "" : from + " to ") + (y + 1) + ": " + was); was = null; }
                if (one != null) { if (was == null) from = y; was = one; } else if (n.length > 0) out.add("y " + y + layer(n, a, w, letters)); }
            return String.join("\n", out) + (letters.isEmpty() ? "" : "\n" + letters.entrySet().stream().map(e -> e.getValue() + " = " + e.getKey()).collect(Collectors.joining(", "))) + (far == 0 ? "" : "\n" + (far == s.length ? "All" : far) + " of these cells you don't see from here: they're as you last saw them.") + went(old.stream().filter(o -> !o.own() && o.when() != Seen.STANDS && (s[o.i()] == null ? o.sure() : !Seen.same(o.state(), s[o.i()]))).toList(), a, w, area, s.length)
                + before("What stood there before you dug or built there yourself", old.stream().filter(o -> o.own() && (s[o.i()] == null || !Seen.same(o.state(), s[o.i()]))).toList(), a, w, area, s.length) + other(old.stream().filter(o -> !o.other().isEmpty() && s[o.i()] != null).toList());
        }, Picture.HAND);
    }

    /** What went together stands together, the last of it first. (Main, 12-26: one list for a blast of a minute ago and what had gone two hours before) */
    private static String went(List<Seen.Old> old, BlockPos a, int w, int area, int size) {
        var l = old.stream().sorted(Comparator.comparingLong(Seen.Old::when).reversed()).toList(); StringBuilder out = new StringBuilder(); long now = System.currentTimeMillis();
        for (int i = 0, n; i < l.size(); i = n) { for (n = i + 1; n < l.size() && l.get(n - 1).when() - l.get(n).when() < 60000; ) n++; long m = (now - l.get(i).when()) / 60000; out.append(before(l.get(i).when() <= 0 ? "Some time ago" : m < 1 ? "In the last minute" : m < 120 ? m + " min ago" : m < 2880 ? m / 60 + " h ago" : m / 1440 + " days ago", l.subList(i, n), a, w, area, size)); }
        return out.isEmpty() ? "" : "\nWhat you saw standing there before, where it has changed since, not by your hand, by when you noticed:" + out;
    }
    private static String other(List<Seen.Old> old) { Map<String, java.util.Set<String>> by = new LinkedHashMap<>(); old.forEach(o -> by.computeIfAbsent(o.other(), k -> new java.util.LinkedHashSet<>()).add(com.claudemod.mind.Job.xyz(o.at()))); return by.isEmpty() ? "" : "\nThe same block as before, but not as it was:\n" + by.entrySet().stream().map(e -> e.getKey() + ": at " + String.join(", ", e.getValue())).collect(Collectors.joining("\n")); }

    /** Rock of more than one kind goes by one name there, its kinds in a line of their own: each vein cuts the rest in pieces (12-25: 1,900 letters for a hall of 40 x 4 x 3). A smaller box tells each by its kind. */
    private static String before(String what, List<Seen.Old> old, BlockPos a, int w, int area, int size) {
        String[] all = new String[size]; Arrays.fill(all, ""); Map<String, Integer> rock = new LinkedHashMap<>(); List<String> out = new ArrayList<>();
        for (var o : old) { BlockState was = o.state(); all[o.i()] = o.name(); if (was.is(Tags.Blocks.STONES) || was.is(Tags.Blocks.ORES) || was.is(BlockTags.BASE_STONE_OVERWORLD) || was.is(BlockTags.BASE_STONE_NETHER)) rock.merge(o.name(), 1, Integer::sum); }
        if (rock.size() > 1) for (int i = 0; i < all.length; i++) if (rock.containsKey(all[i])) all[i] = "rock";
        for (int i = all.length - area; i >= 0; i -= area) { String[] n = Arrays.copyOfRange(all, i, i + area); Map<String, Integer> c = count(n); c.remove(""); if (!c.isEmpty()) out.add("y " + (a.getY() + i / area) + ": " + c.keySet().stream().map(k -> k + " at " + String.join(", ", where(n, a, w, k))).collect(Collectors.joining("; "))); }
        return out.isEmpty() ? "" : "\n" + what + ":\n" + String.join("\n", out) + (rock.size() > 1 ? "\n" + Seen.says("rock = ", rock) : "");
    }

    /** The layer he stands on, 16 each way: what he sees of it. */
    public static CompletableFuture<String> ground(ClaudeEntity g) {
        BlockPos on = g.getOnPos(), a = on.offset(-16, 0, -16); int w = 33;
        return Picture.cells(g, a, on.offset(16, 0, 16)).thenApplyAsync(s -> {
            String[] n = names(s, 0, w * w); Map<String, Integer> count = count(n); Integer no = count.remove(UNSEEN); if (count.isEmpty()) return ""; String most = most(count); count.remove(most);
            return "The layer you stand on, y " + on.getY() + ", as far as you see it, 16 each way: " + (count.isEmpty() ? "" : "mostly ") + most + count.keySet().stream().map(k -> { List<String> at = where(n, a, w, k);
                return (at.size() < 5 ? k + " at " + String.join(", ", at) : k + " in " + count.get(k) + " cells, the nearest " + java.util.stream.IntStream.range(0, n.length).filter(i -> n[i].equals(k)).boxed().min(Comparator.comparingDouble(i -> Mth.square(i % w - 16) + Mth.square(i / w - 16))).map(i -> spot(a, w, i)).get()); }).collect(Collectors.joining("; ", count.isEmpty() ? "" : ", but ", "")) + (no == null ? "" : ". Not seen: " + no + " of its " + w * w + " cells") + ".";
        }, Picture.HAND);
    }

    /** Whichever is shorter: what it mostly is, with where it isn't, or a map, a row per z. */
    private static String layer(String[] n, BlockPos a, int w, Map<String, Character> letters) {
        Map<String, Integer> count = count(n); String most = most(count); count.remove(most);
        String list = ": " + most + ", but " + count.keySet().stream().sorted(Comparator.comparing(UNSEEN::equals)).map(k -> k + " at " + String.join(", ", where(n, a, w, k))).collect(Collectors.joining("; "));
        if (list.length() <= n.length * 2 + (n.length / w + 1) * 8 || count.size() + letters.size() >= LETTERS.length()) return list;
        StringBuilder b = new StringBuilder(", x " + a.getX() + " to " + (a.getX() + w - 1) + ", a row for each z, over them the last digit of x:\n" + " ".repeat(("" + a.getZ()).length())); for (int i = 0; i < w; i++) b.append(' ').append(Math.abs(a.getX() + i) % 10);
        for (int i = 0; i < n.length; i++) b.append(i % w == 0 ? "\n" + (a.getZ() + i / w) : "").append(' ').append(n[i] == UNSEEN ? '?' : n[i] == AIR ? '.' : letters.computeIfAbsent(n[i], k -> LETTERS.charAt(letters.size())));
        letters.putIfAbsent(AIR, '.'); letters.putIfAbsent(UNSEEN, '?'); return b.toString();
    }
    private static Map<String, Integer> count(String[] n) { Map<String, Integer> out = new LinkedHashMap<>(); for (String k : n) out.merge(k, 1, Integer::sum); return out; }
    private static String most(Map<String, Integer> count) { return count.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey(); }
    private static String spot(BlockPos a, int w, int i) { return a.getX() + i % w + " " + (a.getZ() + i / w); }
    /** Where that is in the layer, as patches, the largest first: up to four cells one by one, more as "x z to x z (n cells)". A field is one piece, and its ragged edge comes after it. (Main, 12-25 and 12-26: "x z to x z" for a square of four, and he set three, twice) */
    private static List<String> where(String[] n, BlockPos a, int w, String k) {
        List<String> out = new ArrayList<>(); boolean[] left = new boolean[n.length]; int[] run = new int[n.length]; int todo = 0; for (int i = 0; i < n.length; i++) if (left[i] = n[i].equals(k)) todo++;
        for (int best; todo > 0; todo -= best) {
            for (int i = n.length - 1; i >= 0; i--) run[i] = !left[i] ? 0 : i % w == w - 1 ? 1 : run[i + 1] + 1; // (how far it goes on along x)
            int at = 0, wide = 0; best = 0; for (int i = 0; i < n.length; i++) for (int j = i, m = w; j < n.length && (m = Math.min(m, run[j])) > 0; j += w) { int size = m * ((j - i) / w + 1); if (size > best) { best = size; at = i; wide = m; } }
            for (int j = 0; j < best; j++) left[at + j / wide * w + j % wide] = false; if (best > 4) out.add(spot(a, w, at) + " to " + spot(a, w, at + (best / wide - 1) * w + wide - 1) + " (" + best + " cells)"); else { var one = new java.util.StringJoiner(", "); for (int j = 0; j < best; j++) one.add(spot(a, w, at + j / wide * w + j % wide)); out.add(one.toString()); }
        }
        return out;
    }

    private static String[] names(BlockState[] s, int from, int many) { String[] out = new String[many]; for (int i = 0; i < many; i++) out[i] = looks(s[from + i]); return out; }
    /** What's there now, with how it looks: ripe, wet, lit. Not for what stood there before (a plant that has grown is no news), nor for the server's thread. */
    private static String looks(BlockState s) { String n = name(s), more = s == null || s.isAir() ? "" : Picture.shows(s).collect(Collectors.joining(",")); return more.isEmpty() ? n : n.endsWith("]") ? n.substring(0, n.length() - 1) + "," + more + "]" : n + "[" + more + "]"; }
    /** As a line of a design has it: what isn't said is the block's default. Which way it faces is always said: north is the default of most, and nobody knows that by looking. */
    private static String name(BlockState s) { return name(s, p -> false); }
    /** What of it a hand decides on the thing it has set, and no click: with PlaceAim.CLICK all that a look tells of a block's state. */
    private static final java.util.Set<String> HAND = java.util.Set.of("delay", "mode", "inverted", "note", "hanging", "attachment", "candles", "pickles", "flower_amount");
    static boolean set(Property<?> p) { return PlaceAim.CLICK.contains(p) || HAND.contains(p.getName()); }
    /** tied: which of its arms are said too. */
    static String name(BlockState s, java.util.function.Predicate<Property<?>> tied) {
        if (s == null) return UNSEEN; if (s.isAir()) return AIR;
        String set = s.getProperties().stream().filter(p -> tied.test(p) || set(p) && (List.of("facing", "rotation").contains(p.getName()) || !s.getValue(p).equals(s.getBlock().defaultBlockState().getValue(p)))).map(p -> says(s, p)).collect(Collectors.joining(",")); return Knowledge.id(s) + (set.isEmpty() ? "" : "[" + set + "]");
    }
    static <T extends Comparable<T>> String says(BlockState s, Property<T> p) { return p.getName() + "=" + p.getName(s.getValue(p)); }
}
