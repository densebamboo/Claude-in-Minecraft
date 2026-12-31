package com.claudemod.body;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.claudemod.director.Knowledge;
import com.claudemod.mind.Job;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Items in words, both ways. */
final class Stacks {
    private Stacks() {}
    static String id(Item i) { ResourceLocation k = BuiltInRegistries.ITEM.getKey(i); return k.getNamespace().equals("minecraft") ? k.getPath() : k.toString(); }
    /** As a player reads it off its name and tooltip. */
    static String say(ItemStack s) {
        if (s.isEmpty()) return "empty"; List<String> more = new ArrayList<>();
        var pot = s.get(DataComponents.POTION_CONTENTS); if (pot != null) pot.potion().flatMap(p -> p.unwrapKey()).ifPresent(k -> more.add(k.location().getPath()));
        for (var kind : List.of(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS)) { var all = s.get(kind); if (all != null) for (var e : all.entrySet()) more.add(e.getKey().unwrapKey().map(k -> k.location().getPath()).orElse("an enchantment") + " " + e.getIntValue()); }
        if (s.isDamaged()) more.add((s.getMaxDamage() - s.getDamageValue()) + " uses left"); return s.getCount() + " " + Knowledge.id(s) + (more.isEmpty() ? "" : " (" + String.join(", ", more) + ")");
    }
    /** What a player reads with the mouse on it, but for what's told of it already: the one in his window or on him, else a plain one, as in a player's list of all things. "" for nothing. */
    static String under(ServerPlayer p, Item i, String told) {
        ItemStack s = p.containerMenu.slots.stream().map(k -> k.getItem()).filter(x -> x.is(i)).findFirst().orElseGet(() -> p.getInventory().items.stream().filter(x -> x.is(i)).findFirst().orElse(new ItemStack(i)));
        String has = told.toLowerCase(), all = String.join(" | ", Client.of(p).under(s).stream().filter(x -> !has.contains(x.toLowerCase())).toList()); return all.isEmpty() ? "" : " Under its name with the mouse on it: " + (all.length() > 900 ? all.substring(0, 900) + "..." : all) + ".";
    }
    private static String flat(String s) { return s.toLowerCase().replaceAll("[ _'-]+", ""); }
    /** Called that: its id, with or without its mod, or the name on it, or both as he reads them. */
    static boolean is(ItemStack s, String name) { if (s.isEmpty()) return false; ResourceLocation k = BuiltInRegistries.ITEM.getKey(s.getItem()); String n = flat(name); return n.equals(flat(k.toString())) || n.equals(flat(k.getPath())) || n.equals(flat(s.getHoverName().getString())) || name.indexOf('"') > 0 && n.equals(flat(Knowledge.id(s))); }
    /** Every item by each name a plain one goes by (as `is` has it), made once: a big pack has tens of thousands, and every craft asked each of them for its name. */
    private static Map<String, List<Item>> names;
    static synchronized Map<String, List<Item>> names() {
        if (names != null) return names; Map<String, List<Item>> all = new java.util.HashMap<>();
        for (Item i : BuiltInRegistries.ITEM) { ItemStack s = new ItemStack(i); if (s.isEmpty()) continue; ResourceLocation k = BuiltInRegistries.ITEM.getKey(i); for (String n : new java.util.HashSet<>(List.of(flat(k.toString()), flat(k.getPath()), flat(s.getHoverName().getString())))) all.computeIfAbsent(n, x -> new ArrayList<>()).add(i); }
        return names = all;
    }
    /** The things of that name. One whose name he's told is just that is meant, not another mod's that's called alike. */
    static List<Item> called(String name) { List<Item> all = names().getOrDefault(flat(name), List.of()), just = all.stream().filter(i -> flat(id(i)).equals(flat(name))).toList(); return just.isEmpty() ? all : just; }
    /** All he has on him, by item. */
    static Map<Item, Integer> on(Player p) { Map<Item, Integer> m = new LinkedHashMap<>(); for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (!s.isEmpty()) m.merge(s.getItem(), s.getCount(), Integer::sum); } return m; }
    /** What came and went since, by name (Job.names); "" for nothing. */
    static String since(Map<String, Integer> before, Player p) { return since(before, Job.names(p), i -> i); }
    static <T> String since(Map<T, Integer> before, Map<T, Integer> now, java.util.function.Function<T, String> name) { List<String> out = new ArrayList<>(); var all = new java.util.LinkedHashSet<>(before.keySet()); all.addAll(now.keySet()); for (T i : all) { int d = now.getOrDefault(i, 0) - before.getOrDefault(i, 0); if (d != 0) out.add((d > 0 ? "+" : "") + d + " " + name.apply(i)); } return String.join(", ", out); }
}
