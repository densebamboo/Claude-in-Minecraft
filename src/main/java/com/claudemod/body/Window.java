package com.claudemod.body;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.mind.Job;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;

/** Any window or screen, the game's or a mod's: what stands in it, and a hand on whatever can be pressed, typed in, taken out or put in. */
public final class Window {
    private Window() {}
    static boolean up(ClaudeEntity g) { Client c = Client.of(g); c.gone(); return menu(g) != null || c.screen != null || !Hud.sign(g).isEmpty(); } // (with that screen left up he no longer ate: stage 3180 after 3370)
    /** The window with slots that's open, his own pack too once he has opened it; null: none. */
    private static AbstractContainerMenu menu(ClaudeEntity g) { return g.containerMenu != g.inventoryMenu || Client.of(g).pack ? g.containerMenu : null; }
    /** Nobody walks, hits or turns his head with a screen up: any key is Esc first, his eyes stay where they are. */
    static void keys(ClaudeEntity g, Keys k) {
        if (!up(g)) return; if (g.portalProcess != null && g.portalProcess.isInsidePortalThisTick() && g.portalProcess.getPortalLocalTransition() == net.minecraft.world.level.block.Portal.Transition.CONFUSION) { Client.of(g).close(); Client.of(g).shut = "the portal you stand in closes every window"; return; } // (LocalPlayer.handleConfusionTransitionEffect)
        if (k.sneak && Body.hangs(g) && !deep(g, g.getBoundingBox())) k.sneak = false; // (ground close under him: he lets go and slides down to it, as a player reading a window on a ladder does)
        if (k.walk.lengthSqr() > 1e-6 || k.jump || k.sneak || k.hit != null || k.use != null || k.work != null || k.slot >= 0) { Client.of(g).close(); Client.of(g).shut = k.sneak && Body.hangs(g) ? Client.HANGS /* (and it would again: no use trying once more) */ : Client.KEY; } else k.look = null;
    }
    /** No ground close under him there, or fire: hanging there he has to hold on, and that shuts any window. */
    static boolean deep(ClaudeEntity g, net.minecraft.world.phys.AABB at) { var under = at.expandTowards(0, -3, 0); return g.level().noCollision(g, under) || Reflex.burns(g.level(), under); }
    /** What stands in it now. */
    public static Move look() { return new Step("looking", 1, c -> { c.looks = c.screen == null && c.p.containerMenu == c.p.inventoryMenu; return End.done("looked"); }); }

    /** One thing done in it, and what came of that. */
    static final class Step implements Move {
        private final String now; private final Function<Client, End> does; private int times, wait = -1; private Map<String, Integer> had; private int levels, done, waits; private String did = ""; private End no;
        /** does: null when it's not ready yet. */
        Step(String now, int times, Function<Client, End> does) { this.now = now; this.times = Math.max(1, times); this.does = does; }
        private boolean brief; /** Nobody asks what the window looks like after it. */ Step brief() { brief = true; return this; }
        @Override public String now() { return now; }
        @Override public End tick(ClaudeEntity g, Keys k) {
            Client c = Client.of(g); if (had == null) { had = Job.names(g); levels = g.experienceLevel; c.fresh(); } if (!c.sync()) return null;
            if (wait < 0 && no == null) { End e = does.apply(c); if (e == null) { if (!(does instanceof Each)) c.reading(++waits); /* (that one is at its clicks still) */ return null; } if (e.ok()) { did = e.says(); done++; times--; wait = 0; return null; } no = e; }
            if (no == null) { if (++wait < (times > 0 ? 1 : 4)) return null; if (times > 0) { wait = -1; return null; } } // (what the server answers comes in the next ticks)
            String up = see(g, this, brief); if (up == null) return null; if (no != null && done == 0) return End.cant(no.says() + missed(c).stream().map(s -> "; " + s).collect(java.util.stream.Collectors.joining()) + ". " + up);
            return over(g, c, up, no != null ? " " + done + " time(s), then: " + no.says() : done > 1 ? ", " + done + " times" : "");
        }
        private End over(ClaudeEntity g, Client c, String up, String how) {
            List<String> all = came(g, c, had, levels); all.addAll(missed(c));
            String out = did + how + (all.isEmpty() ? "" : " (" + String.join("; ", all) + ")") + ". " + (up.isEmpty() ? "No window is open" : up); ClaudeMod.LOGGER.info("[Claude window] {}: {} (Window.over)", now, out); return End.done(out);
        }
    }

    /** What has changed on him since, and what he was told. */
    static List<String> came(ClaudeEntity g, Client c, Map<String, Integer> had, int levels) {
        g.containerMenu.broadcastChanges(); List<String> all = new ArrayList<>(); String pack = Stacks.since(had, g); if (!pack.isEmpty()) all.add("your pack: " + pack); if (g.experienceLevel != levels) all.add("levels " + levels + " -> " + g.experienceLevel);
        for (String s : new LinkedHashSet<>(c.told)) all.add("the game says: " + s); return all;
    }
    /** What a player would have got there and he didn't. */
    static List<String> missed(Client c) { return c.sent.stream().distinct().filter(s -> s.startsWith("not sent") || s.startsWith("the mod's own")).toList(); }

    // ------------------------------------------------------------------ what stands in it

    /** What's up, as a player reads it; "" when nothing is; null: he isn't through with it yet. After Client.sync. */
    static String see(ClaudeEntity g, Object by) { return !up(g) && !Client.of(g).looks ? "" /* (nothing to read: no wait for what his client is at) */ : Client.of(g).read(by, () -> see(g)); }
    /** brief: of a chest only that it's open. To read a mod's takes half of each tick for half a second. */
    static String see(ClaudeEntity g, Object by, boolean brief) { return brief && !few(g) && !Client.of(g).over() ? "OPEN" : see(g, by); }
    /** A furnace's or a machine's, not a chest's. */
    static boolean few(ClaudeEntity g) { return g.containerMenu.slots.stream().filter(s -> s.container != g.getInventory()).count() < 9; }
    private static String see(ClaudeEntity g) {
        Client c = Client.of(g); AbstractContainerMenu m = menu(g); String edge = c.edge(); if (m == null && c.screen == null) return !Hud.sign(g).isEmpty() ? "OPEN: " + Hud.sign(g) : c.looks && !edge.isEmpty() ? "No window is open. At the edge of your screen: " + edge : "";
        StringBuilder b = new StringBuilder("OPEN: "); if (c.screen != null) { List<Client.Spot> spots = new ArrayList<>(); List<String> words = c.draw(spots); if (m instanceof MerchantMenu) com.claudemod.mind.Mind.of(g).stall(m, c.screen, name(c, m), words); b.append(words.isEmpty() ? "a screen with nothing written on it (what's only drawn there can't be shown to you)" : String.join(" | ", words).replace(Client.DARK, "?"));
            Set<String> can = new LinkedHashSet<>(), grey = new LinkedHashSet<>(), box = new LinkedHashSet<>(); for (Client.Spot s : spots) (s.box() ? box : s.grey() ? grey : can).add(row(s, spots) + (s.box() ? ": \"" + (s.it().has.get("value") instanceof String v ? v : "") + "\"" : ""));
            if (!can.isEmpty()) b.append(". TO PRESS: ").append(String.join(" | ", can)); if (c.clicks()) b.append(". What's written there can be pressed too"); if (!grey.isEmpty()) b.append(". Greyed out: ").append(String.join(" | ", grey)); if (!box.isEmpty()) b.append(". TO TYPE IN: ").append(String.join(" | ", box)); }
        else { b.append(name(c, m)); if (m instanceof MerchantMenu) com.claudemod.mind.Mind.of(g).stall(m, null, name(c, m), List.of(more(g, m).split(" \\| |: "))); }
        if (c.over()) return b.append(". That lies over another window that's open too, ").append(name(c, m)).append(": what's in that one can't be seen or used from here, and closing closes both").toString();
        if (m != null) { b.append(slots(g, m)).append(more(g, m)); laid(g, c, m); } if (m != null && !m.getCarried().isEmpty()) b.append(". On your cursor: ").append(Stacks.say(m.getCarried())); return b.append(". You have ").append(g.experienceLevel).append(" level(s)").toString();
    }
    private static String name(Client c, AbstractContainerMenu m) { return m instanceof InventoryMenu ? "your own pack (0 is what the grid 1-4 makes, 5-8 is what you wear, 36-44 is what your hand can hold, 45 is your other hand)" : c.title == null || c.title.getString().isBlank() ? kind(m) : c.title.getString(); }
    /** He has that block's window open. */
    public static boolean at(ClaudeEntity g, net.minecraft.core.BlockPos p) { Client c = Client.of(g); return g.containerMenu != g.inventoryMenu && c.boxed == g.containerMenu && p.equals(c.box); }
    /** It's closed: what he has seen lying in that block goes into his book, any mod's. What only lay there while it was open he has back by now. */
    public static void shut(ClaudeEntity g, AbstractContainerMenu m) {
        Client c = Client.of(g); if (m != c.boxed) return; c.boxed = null; var in = in(g, m);
        com.claudemod.entity.life.ChestLedger.saw(g, (net.minecraft.server.level.ServerLevel) g.level(), c.box, in); com.claudemod.entity.life.ChestLedger.gave(g, c.box, in, c.had, Stacks.on(g)); com.claudemod.mind.Mind.left(g, c.box);
    }
    /** What lies in it. */
    static Map<net.minecraft.world.item.Item, Integer> in(ClaudeEntity g, AbstractContainerMenu m) {
        Map<net.minecraft.world.item.Item, Integer> in = new java.util.LinkedHashMap<>(); for (Slot s : m.slots) if (s.container != g.getInventory() && !(s instanceof net.minecraft.world.inventory.ResultSlot) && s.hasItem()) in.merge(s.getItem().getItem(), s.getItem().getCount(), Integer::sum); return in;
    }
    /** He knows what lies in it now: what comes or goes from here on does so by itself. */
    private static void laid(ClaudeEntity g, Client c, AbstractContainerMenu m) { if (m != c.laid) c.moves.clear(); c.laid = m; c.lay = c.last = lies(g, m); }
    private static List<ItemStack> lies(ClaudeEntity g, AbstractContainerMenu m) { return m.slots.stream().map(s -> s.container == g.getInventory() || s instanceof net.minecraft.world.inventory.ResultSlot ? ItemStack.EMPTY : s.getItem().copy()).toList(); }
    /** Once a second, his hands free: what came into the window he has open or went out of it by itself, as anyone who looks at it sees. He hears of it at once; of the next one of the same (a furnace's ingot after ingot) with his next news, till a minute has passed without one. What only wears or fills up in its slot is none. */
    public static void watch(ClaudeEntity g) {
        Client c = Client.of(g); AbstractContainerMenu m = g.containerMenu; if (m == g.inventoryMenu) return; if (m != c.laid || c.last == null || c.last.size() != m.slots.size() || c.over()) { laid(g, c, m); return; }
        List<ItemStack> now = lies(g, m); var fresh = moved(c.last, now); if (fresh.isEmpty()) return; var mind = com.claudemod.mind.Mind.of(g); String was = c.moved; if (!mind.unheard(was)) c.lay = c.last; c.last = now; var all = moved(c.lay, now); boolean first = false;
        for (String k : fresh.keySet()) { Integer t = c.moves.put(k, g.tickCount); first |= t == null || g.tickCount - t > 1200; }
        c.moved = all.isEmpty() ? "" : Mods.icons("[world] In the window you have open, not by your hand: " + String.join(", ", all.entrySet().stream().map(e -> e.getKey().charAt(0) + "" + e.getValue().values().stream().mapToInt(n -> n).sum() + " " + e.getKey().substring(1) + (e.getValue().size() > 1 ? " in slots " : " in slot ") + runs(e.getValue().keySet().stream().map(i -> "" + i).toList())).toList()) + "."); mind.grows(was, c.moved, first && !all.isEmpty());
    }
    /** What came (+) and went (-), by its name, how many in which slot. */
    private static Map<String, Map<Integer, Integer>> moved(List<ItemStack> was, List<ItemStack> now) {
        Map<String, Map<Integer, Integer>> out = new java.util.LinkedHashMap<>(); for (int i = 0; i < now.size(); i++) { ItemStack a = was.get(i), b = now.get(i); if (ItemStack.matches(a, b)) continue; String x = called(a), y = called(b); int d = b.getCount() - a.getCount(); boolean same = x.equals(y);
            if (same ? d < 0 : !a.isEmpty()) out.computeIfAbsent("-" + x, k -> new java.util.TreeMap<>()).put(i, same ? -d : a.getCount()); if (same ? d > 0 : !b.isEmpty()) out.computeIfAbsent("+" + y, k -> new java.util.TreeMap<>()).put(i, same ? d : b.getCount()); } return out;
    }
    private static String called(ItemStack s) { ItemStack one = s.copyWithCount(1); one.remove(net.minecraft.core.component.DataComponents.DAMAGE); return s.isEmpty() ? "" : Stacks.say(one).substring(2); }
    private static String kind(AbstractContainerMenu m) { var t = Client.type(m); return t == null ? "a window" : net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(t).getPath().replace('_', ' '); }
    /** Two of a name are told apart by their place in the row. */
    private static String name(Client.Spot s, List<Client.Spot> all) { String n = s.says().replace(Client.DARK, "?"); List<Client.Spot> same = all.stream().filter(x -> x.says().equals(s.says()) && x.box() == s.box()).toList(); return (n.isBlank() ? "(no name)" : n) + (same.size() > 1 ? " #" + (same.indexOf(s) + 1) : ""); }

    /** A whole row of one name is said once. */
    private static String row(Client.Spot s, List<Client.Spot> all) { long n = all.stream().filter(x -> x.says().equals(s.says()) && x.box() == s.box()).count(); return n > 4 && !s.box() ? name(s, all).replaceAll("#\\d+$", "#1-#" + n) : name(s, all); }

    private static String slots(ClaudeEntity g, AbstractContainerMenu m) {
        List<String> full = new ArrayList<>(); Map<String, List<String>> free = new java.util.LinkedHashMap<>(); Map<Class<?>, Integer> mute = new java.util.HashMap<>(); int a = -1, z = -1;
        for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s.container == g.getInventory() && !(m instanceof InventoryMenu)) { if (a < 0) a = i; z = i; } else if (s.hasItem()) full.add(i + ": " + Stacks.say(s.getItem()) + (s.mayPickup(g) ? "" : " (can't be taken)")); else { String tip = mute.getOrDefault(s.getClass(), 0) > 2 ? "" : Client.of(g).tip(s).replace(Client.DARK, "?"); mute.merge(s.getClass(), tip.isEmpty() ? 1 : -9, Integer::sum); free.computeIfAbsent(tip, k -> new ArrayList<>()).add("" + i); } } // (a kind of slot that says nothing three times has nothing to say)
        String kinds = kinds(g, m); return (full.isEmpty() ? "" : ". SLOTS: " + String.join(" | ", full)) + (free.isEmpty() ? "" : ". Empty slots: " + String.join(", ", free.entrySet().stream().map(e -> runs(e.getValue()) + (e.getKey().isEmpty() ? "" : " (" + e.getKey() + ")")).toList())) + (kinds.isEmpty() ? "" : ". By the window's own code they are: " + kinds) + (a < 0 ? "" : ". Your pack is " + a + "-" + z);
    }
    private static String runs(List<String> n) { List<String> out = new ArrayList<>(); for (int i = 0; i < n.size(); ) { int j = i; while (j + 1 < n.size() && Integer.parseInt(n.get(j + 1)) == Integer.parseInt(n.get(j)) + 1) j++; out.add(i == j ? n.get(i) : n.get(i) + "-" + n.get(j)); i = j + 1; } return String.join(", ", out); }
    /** What each slot is for, where its class says it: a fuel, an output; "" when they're all one kind. */
    private static String kinds(ClaudeEntity g, AbstractContainerMenu m) {
        Map<String, List<String>> by = new java.util.LinkedHashMap<>(); for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s.container == g.getInventory()) continue; Class<?> k = s.getClass(); while (k.getSimpleName().isEmpty()) k = k.getSuperclass(); by.computeIfAbsent(k.getSimpleName().replaceAll("^Slot|Slot$", "").replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(), x -> new ArrayList<>()).add("" + i); }
        return by.size() < 2 ? "" : String.join(", ", by.entrySet().stream().filter(e -> !e.getKey().isEmpty()).map(e -> runs(e.getValue()) + " " + e.getKey()).toList());
    }
    /** What the game's own screens draw from the window: its trades, its costs, how far it is. */
    private static String more(ClaudeEntity g, AbstractContainerMenu m) {
        StringBuilder b = new StringBuilder();
        if (m instanceof MerchantMenu t && Client.of(g).screen == null) { b.append(". TRADES: "); int i = 1; for (var o : t.getOffers()) b.append(i > 1 ? " | " : "").append("trade ").append(i++).append(": ").append(Stacks.say(o.getCostA())).append(o.getCostB().isEmpty() ? "" : " + " + Stacks.say(o.getCostB())).append(" -> ").append(Stacks.say(o.getResult())).append(o.isOutOfStock() ? " (sold out)" : " (" + (o.getMaxUses() - o.getUses()) + " left)"); }
        else if (m instanceof EnchantmentMenu e) { for (int i = 0; i < 3; i++) if (e.costs[i] <= 0) b.append(". button ").append(i).append(": empty"); else b.append(". button ").append(i).append(": needs level ").append(e.costs[i]).append(", costs ").append(i + 1).append(" level(s) and lapis").append(e.enchantClue[i] < 0 ? "" : ", gives " + g.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getHolder(e.enchantClue[i]).map(h -> h.unwrapKey().get().location().getPath()).orElse("?") + " " + e.levelClue[i] + " and maybe more"); }
        else if (m instanceof StonecutterMenu s) for (int i = 0; i < s.getNumRecipes(); i++) b.append(i == 0 ? ". CUTS: " : " | ").append("button ").append(i).append(": ").append(Stacks.say(s.getRecipes().get(i).value().getResultItem(g.registryAccess())));
        else if (m instanceof LoomMenu l) for (int i = 0; i < l.getSelectablePatterns().size(); i++) b.append(i == 0 ? ". PATTERNS: " : " | ").append("button ").append(i).append(": ").append(l.getSelectablePatterns().get(i).unwrapKey().map(k -> k.location().getPath().replace('_', ' ')).orElse("?"));
        else if (m instanceof CrafterMenu c) { String shut = java.util.stream.IntStream.range(0, 9).filter(c::isSlotDisabled).mapToObj(i -> "" + i).collect(java.util.stream.Collectors.joining(", ")); b.append(shut.isEmpty() ? "" : ". Closed off: slot " + shut).append(". A press on an empty one of slots 0-8 closes it off, or opens it"); }
        else if (m instanceof BeaconMenu c) b.append(powers(c).isEmpty() ? ". Nothing to choose: there's no whole pyramid under it, or no open sky over it" : ". TO PRESS, with an ingot or a gem in slot 0 to pay: " + String.join(" | ", powers(c).keySet())).append(c.getPrimaryEffect() == null ? "" : ". It gives " + power(c.getPrimaryEffect()) + (c.getSecondaryEffect() == null ? "" : " and " + power(c.getSecondaryEffect())));
        else if (m instanceof AnvilMenu a) { if (a.getCost() > 0) b.append(". It costs ").append(a.getCost()).append(" level(s)"); b.append(". TO TYPE IN: name"); }
        else if (m instanceof LecternMenu l) b.append(". On it lies ").append(Hud.book(l.getBook())).append(". button 3: take the book");
        else if (m instanceof BrewingStandMenu s) b.append(". Fuel for ").append(s.getFuel()).append(" brew(s), ").append(s.getBrewingTicks() > 0 ? "brewing, " + (s.getBrewingTicks() + 19) / 20 + " s to go" : "not brewing");
        else if (m instanceof AbstractFurnaceMenu f) b.append(f.isLit() ? ". Fire lit" : ". No fire").append(", the item in it ").append(Math.round(f.getBurnProgress() * 100)).append("% done");
        return b.toString();
    }

    /** What a beacon of that height lets a player choose; the second only with the highest. */
    private static Map<String, List<Holder<MobEffect>>> powers(BeaconMenu m) {
        Map<String, List<Holder<MobEffect>>> all = new java.util.LinkedHashMap<>(); var by = net.minecraft.world.level.block.entity.BeaconBlockEntity.BEACON_EFFECTS;
        for (int i = 0; i < Math.min(3, m.getLevels()); i++) for (var one : by.get(i)) { all.put(power(one), List.of(one)); if (m.getLevels() > 3) { all.put(power(one) + " 2", List.of(one, one)); for (var two : by.get(3)) all.put(power(one) + " and " + power(two), List.of(one, two)); } } return all;
    }
    private static String power(Holder<MobEffect> e) { return e.value().getDisplayName().getString().toLowerCase(java.util.Locale.ROOT); }

    // ------------------------------------------------------------------ a hand on it

    static String flat(String s) { String f = Mods.icons(s).toLowerCase().replaceAll("[^\\p{L}\\p{N}#]+", " ").strip(); return f.isEmpty() ? s.strip() : f; } // ("+" and "-" are names too)
    /** The one he means: by the words on it, else the only one those words are a part of. */
    private static Object pick(Client c, String what, boolean box) {
        List<Client.Spot> all = new ArrayList<>(); c.draw(all); List<Client.Spot> of = all.stream().filter(s -> s.box() == box).toList(); String w = flat(what);
        List<Client.Spot> hit = of.stream().filter(s -> flat(name(s, all)).equals(w) || flat(s.says()).equals(w) || flat(s.it().name).equals(w)).toList(); if (hit.isEmpty()) hit = of.stream().filter(s -> s.in().stream().anyMatch(x -> flat(x.says()).equals(w))).toList(); if (hit.isEmpty()) hit = of.stream().filter(s -> flat(s.says()).contains(w)).toList();
        if (hit.size() > 1) { var can = hit.stream().filter(s -> !s.grey()).toList(); if (can.size() == 1) hit = can; } // (a tab he's on already, and the button below it)
        if (hit.size() > 1) return "there are " + hit.size() + " called that: " + String.join(", ", hit.stream().map(s -> name(s, all)).toList()); return hit.isEmpty() ? null : hit.get(0);
    }
    private static String none(AbstractContainerMenu m, String slot) { return "no slot " + slot + (m.slots.isEmpty() ? ": this window has none" : ": it has 0-" + (m.slots.size() - 1)); }
    /** A press on whatever he names in the window that's open: a button, a trade, a word the screen wrote. */
    public static Move press(String what, boolean shift, boolean right, int times) {
        String w = what.strip(), f = flat(w), did = right ? "right-clicked on " : "clicked on "; int button = right ? 1 : 0; Function<Client, End> does = c -> {
            var g = (ClaudeEntity) c.p; AbstractContainerMenu m = menu(g); End said; if (m == null && c.screen == null && Hud.sign(g).isEmpty()) return w.equalsIgnoreCase("close") ? End.done("no window is open") : (said = Hud.click(g, f)) != null ? said : End.cant("no window is open" + (c.shut.isEmpty() ? "" : ": " + c.shut)); if (w.equalsIgnoreCase("close")) { if (!c.back()) c.close(); return End.done("closed it"); }
            if (w.equalsIgnoreCase("enter") && c.screen != null && c.enter()) return End.done("pressed Enter");
            if (m instanceof MerchantMenu t && c.screen == null && w.matches("(?i)trade \\d+")) return trade(g, t, Integer.parseInt(w.substring(6).strip()), shift);
            var power = m instanceof BeaconMenu b ? powers(b).get(w.toLowerCase(java.util.Locale.ROOT)) : null; if (power != null) { if (m.getSlot(0).getItem().isEmpty()) return End.cant("nothing in slot 0 to pay with"); g.connection.handleSetBeaconPacket(new net.minecraft.network.protocol.game.ServerboundSetBeaconPacket(java.util.Optional.of(power.get(0)), power.stream().skip(1).findFirst())); c.close(); return End.done("pressed " + w + ", and with that it closes"); }
            if (m != null && w.matches("(?i)slot \\d+")) { int i = Integer.parseInt(w.substring(5).strip()); if (i >= m.slots.size()) return End.cant(none(m, "" + i)); if (m instanceof CrafterMenu grid && i < 9 && !m.getSlot(i).hasItem() && (grid.isSlotDisabled(i) || m.getCarried().isEmpty())) { boolean open = grid.isSlotDisabled(i); g.connection.handleContainerSlotStateChanged(new net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket(i, m.containerId, open)); return End.done((open ? "opened" : "closed off") + " slot " + i); } click(g, m, i, button, shift ? ClickType.QUICK_MOVE : ClickType.PICKUP); return End.done(did + "slot " + i); }
            if (c.screen != null && w.matches("(?i)scroll (up|down)")) return c.scroll(w.toLowerCase().endsWith("up") ? 1 : -1) ? End.done(w.toLowerCase() + ", one notch") : End.cant("nothing here scrolls");
            if (m != null && Mods.game(m.getClass().getName().replace('.', '/')) && w.matches("(?i)button \\d+")) return m.clickMenuButton(g, Integer.parseInt(w.substring(7).strip())) ? End.done("pressed " + w) : End.cant(w + " does nothing: " + no(g, m, Integer.parseInt(w.substring(7).strip())));
            if (c.screen != null) { Object hit = pick(c, w, false); if (hit instanceof String s) return End.cant(s); if (hit instanceof Client.Spot s) { if (s.grey()) return End.cant("\"" + s.says() + "\" is greyed out"); return c.press(s, w, shift, button) ? End.done((right ? "right-clicked \"" : "pressed \"") + s.says() + "\"") : End.cant("\"" + s.says() + "\" takes no right click"); }
                Client.Word word = c.places.stream().filter(x -> flat(x.says()).equals(f)).findFirst().or(() -> c.places.stream().filter(x -> !f.isEmpty() && flat(x.says()).contains(f)).findFirst()).orElse(null); if (word != null && c.click(word, shift, button)) return End.done(did + "\"" + word.says() + "\""); }
            if (m != null) for (Slot s : m.slots) if (s.container == g.getInventory() && Stacks.is(s.getItem(), w)) { String is = Stacks.say(s.getItem()); click(g, m, s.index, button, shift ? ClickType.QUICK_MOVE : ClickType.PICKUP); return End.done(did + "slot " + s.index + " of your pack: " + is); }
            var line = c.places.stream().filter(x -> flat(x.says()).length() > 2 && f.contains(flat(x.says()))).max(java.util.Comparator.comparingInt(x -> x.says().length())); if (line.isPresent() && c.click(line.get(), shift, button)) return End.done(did + "\"" + line.get().says() + "\""); // (he said the whole line)
            if ((said = Hud.click(g, f)) != null) return said;
            return End.cant("nothing here is called \"" + w + "\"" + (m == null ? "" : more(g, m)));
        };
        return new Step("pressing " + w, times, c -> { c.idle = ""; End e = does.apply(c); return e == null || !e.ok() || c.idle.isEmpty() || !c.same() ? e : End.cant("nothing came of it: " + c.idle); });
    }
    /** Why the game doesn't take that button. */
    private static String no(ClaudeEntity g, AbstractContainerMenu m, int n) {
        if (!(m instanceof EnchantmentMenu e) || n > 2) return "there's no such button here" + more(g, m); int lapis = m.getSlot(1).getItem().getCount();
        return e.costs[n] <= 0 ? "that line is empty" : lapis <= n ? "it costs " + (n + 1) + " lapis_lazuli, and " + (lapis == 0 ? "none lies" : lapis + " lie") + " in slot 1" : "it needs level " + e.costs[n] + ", and you have " + g.experienceLevel;
    }
    /** Text into a box of it; into: which one, where there are more. */
    public static Move type(String text, String into) {
        return new Step("typing \"" + text + "\"", 1, c -> {
            if (c.p.containerMenu instanceof AnvilMenu a) return a.setItemName(text) ? End.done("named it \"" + text + "\"") : End.cant("the anvil doesn't take that name: is something in its slot 0?"); if (c.screen == null) return Hud.sign(c.p).isEmpty() ? Hud.write(c.p, text, into) : Hud.write(c.p, text);
            List<Client.Spot> all = new ArrayList<>(); c.draw(all); List<Client.Spot> box = all.stream().filter(Client.Spot::box).toList(); Object hit = into == null || into.isBlank() ? box.size() == 1 ? box.get(0) : box.isEmpty() ? null : "there are " + box.size() + " boxes, say `into` which: " + String.join(" | ", box.stream().map(x -> name(x, all)).toList()) : pick(c, into, true);
            if (hit instanceof String s) return End.cant(s); if (hit instanceof Client.Spot s) { if (s.grey()) return End.cant("that box is greyed out"); c.type(s, text); return End.done("typed \"" + text + "\""); }
            return c.letters(text) ? End.done("typed \"" + text + "\"") : End.cant("there's no box to type in"); });
    }
    /** A key, by the name the list of controls gives it. "": says what there is. */
    public static Move key(String what) { return new Held(what, null, null, null, 1); }

    /** shift: on and on, as the game does, till the stack he has laid in for it no longer pays or it's sold out. */
    private static End trade(ClaudeEntity g, MerchantMenu m, int n, boolean shift) {
        var all = m.getOffers(); if (n < 1 || n > all.size()) return End.cant("no trade " + n + ": there are " + all.size()); var o = all.get(n - 1); if (o.isOutOfStock()) return End.cant("trade " + n + " is sold out");
        m.setSelectionHint(n - 1); m.tryMoveItems(n - 1); boolean paid = m.getSlot(2).hasItem(); int had = o.getUses(); if (paid) { click(g, m, 2, 0, shift ? ClickType.QUICK_MOVE : ClickType.PICKUP); stow(g, m, 2); } for (int i = 0; i < 2; i++) if (m.getSlot(i).hasItem()) click(g, m, i, 0, ClickType.QUICK_MOVE);
        return paid ? End.done("made trade " + n + (o.getUses() - had > 1 ? ", " + (o.getUses() - had) + " times" : "")) : End.cant("not enough on you for trade " + n + ": " + Stacks.say(o.getCostA()) + (o.getCostB().isEmpty() ? "" : " + " + Stacks.say(o.getCostB())));
    }

    public static Move craft(String item, int count, String fuel) { return new Craft(item, count, fuel); }
    public static Move smelt(String item, int count, String fuel) { return new Smelt(item, count, fuel, false); }
    /** A right-click: Use. */
    public static Move use(net.minecraft.core.BlockPos block, net.minecraft.world.entity.Entity who, String with, boolean crouch, int times, int hold) { return new Use(block, who, with, crouch, times, hold); }

    // ------------------------------------------------------------------ in and out of its slots

    /** One click on a slot, through the mod's own screen where that has a say in it. */
    static void click(ClaudeEntity g, AbstractContainerMenu m, int i, int button, ClickType how) {
        g.resetLastActionTime(); Client c = Client.of(g); boolean chest = m == g.containerMenu && !few(g) && com.claudemod.mind.Mind.on(g); if (chest) watch(g); // (what somebody did in there since his last click; a machine that goes to work on what he gave it is no news)
        if (!c.slot(m, i, button, how)) m.clicked(i, button, how, g); c.last = chest && m == c.laid && c.through() ? lies(g, m) : null;
    }
    /** What's on his cursor, back among his own; no room: back where it came from; that takes nothing: dropped, as closing a window does. */
    private static void stow(ClaudeEntity g, AbstractContainerMenu m, int from) {
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < m.slots.size() && !m.getCarried().isEmpty(); i++) { Slot s = m.getSlot(i); if (s.container == g.getInventory() && open(s, m.getCarried()) && s.hasItem() == (pass == 0)) click(g, m, i, 0, ClickType.PICKUP); }
        if (!m.getCarried().isEmpty() && m.getSlot(from).mayPlace(m.getCarried())) click(g, m, from, 0, ClickType.PICKUP);
        if (!m.getCarried().isEmpty()) click(g, m, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, 0, ClickType.PICKUP);
    }
    /** It takes some of this: it's empty, or has the same in it and room for more. */
    private static boolean open(Slot s, ItemStack of) { return s.mayPlace(of) && (!s.hasItem() || ItemStack.isSameItemSameComponents(s.getItem(), of) && s.getItem().getCount() < s.getMaxStackSize(of)); }
    /** n of what's in that slot onto another one, in few clicks: the whole stack on the cursor or half of it (then the same again with the rest), and the difference one by one, there or back, whichever is less. */
    static void move(ClaudeEntity g, AbstractContainerMenu m, int from, int to, int n) {
        Slot s = m.getSlot(from); ItemStack was = s.getItem().copy(); for (int left = n; left > 0 && ItemStack.isSameItemSameComponents(s.getItem(), was); ) { int had = s.getItem().getCount(), k = Math.min(had, was.getMaxStackSize());
            click(g, m, from, clicks(k, left, true) < clicks(k, left, false) ? 1 : 0, ClickType.PICKUP); int on = m.getCarried().getCount(), over = on - left; if (on == 0) return;
            for (int i = Math.min(left, over); i > 0; i--) click(g, m, left <= over ? to : from, 1, ClickType.PICKUP); if (left > over) click(g, m, to, 0, ClickType.PICKUP);
            if (!m.getCarried().isEmpty()) click(g, m, from, 0, ClickType.PICKUP); if (s.getItem().getCount() >= had) return; left -= had - s.getItem().getCount(); }
    }
    /** What n out of k cost, begun with half of them or with all. */
    private static int clicks(int k, int n, boolean half) { int on = half ? (k + 1) / 2 : k, rest = n - on; return 2 + (rest <= 0 ? Math.min(n, -rest) : on == k ? 0 : Math.min(clicks(k - on, rest, true), clicks(k - on, rest, false))); }
    /** Is there room in his pack for all of this? */
    private static boolean fits(ClaudeEntity g, ItemStack s) { return g.getInventory().getFreeSlot() >= 0 || g.getInventory().items.stream().filter(i -> ItemStack.isSameItemSameComponents(i, s)).mapToInt(i -> i.getMaxStackSize() - i.getCount()).sum() >= s.getCount(); }
    private static int count(ClaudeEntity g, String item) { int n = 0; for (int i = 0; i < g.getInventory().getContainerSize(); i++) { ItemStack s = g.getInventory().getItem(i); if (Stacks.is(s, item)) n += s.getCount(); } return n; }
    /** The window's slots he names ("4", "0-2"), or null: no number. */
    static int[] range(String s) { var x = java.util.regex.Pattern.compile("(?i)(?:slots? )?(\\d+)(?:-(\\d+))?").matcher(s.strip()); return x.matches() ? new int[] {Integer.parseInt(x.group(1)), Integer.parseInt(x.group(2) == null ? x.group(1) : x.group(2))} : null; }

    /** One thing or several, "iron_ingot, bread": one after the other, a tick each at least. (He named four of what lay before him, and heard that there's no such thing in it) */
    private static final class Each implements Function<Client, End> {
        private final List<Function<Client, End>> all; private final List<String> did = new ArrayList<>(), no = new ArrayList<>(); private int at;
        Each(String what, Function<String, Function<Client, End>> one) { all = java.util.Arrays.stream(what.strip().split("\\s*,\\s*")).map(one).toList(); }
        @Override public End apply(Client c) { End e = all.get(at).apply(c); if (e == null) return null; (e.ok() ? did : no).add(e.says()); if (++at < all.size()) return null; return new End(!did.isEmpty(), String.join("; ", did) + (did.isEmpty() || no.isEmpty() ? "" : "; but ") + String.join("; ", no)); }
    }

    /** Out of it into his pack: a slot, a row of them, or an item by its name; with no window open, what he wears. count 0: all that's there (of what it makes: one go). */
    public static Step take(String what, int count) { return new Step("taking " + what, 1, new Each(what, k -> new Take(k, count))); }
    /** In as many ticks as his clicks take. */
    private static final class Take implements Function<Client, End> {
        private final String what; private final int count; private final int[] r; private int left; private AbstractContainerMenu m; private Map<String, Integer> before; /** The slots he's through with. */ private final Set<Integer> tried = new java.util.HashSet<>(); private String stuck; private boolean full;
        Take(String what, int count) { this.what = what; this.count = count; r = range(what); left = count == 0 ? Integer.MAX_VALUE : count; }
        @Override public End apply(Client c) { var g = (ClaudeEntity) c.p; if (m == null) m = g.containerMenu;
            if (m == g.inventoryMenu) { for (int i = InventoryMenu.ARMOR_SLOT_START; i < InventoryMenu.ARMOR_SLOT_END; i++) { Slot s = m.getSlot(i); if (!Stacks.is(s.getItem(), what)) continue; if (!s.mayPickup(g)) return End.cant("the " + what + " you wear doesn't come off"); click(g, m, i, 0, ClickType.QUICK_MOVE); return s.hasItem() ? End.cant("your pack is full") : End.done("took your " + what + " off"); } return End.cant("no window with slots is open, and you wear no " + what); }
            List<Integer> of = new ArrayList<>(); for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s.hasItem() && (r != null ? i >= r[0] && i <= r[1] : s.container != g.getInventory() && Stacks.is(s.getItem(), what))) of.add(i); }
            if (before == null) { if (of.isEmpty()) return End.cant(r != null ? "nothing is in slot " + what : m.slots.stream().noneMatch(s -> s.container != g.getInventory() && s.hasItem()) ? "it's empty" : "there's no " + what + " in it"); before = Job.names(g); }
            of.sort(java.util.Comparator.comparing((Integer i) -> !m.getSlot(i).mayPickup(g)).thenComparing(i -> m.getSlot(i).mayPlace(m.getSlot(i).getItem()))); // (what it made before what was put in)
            long since = System.nanoTime(); if (m != g.containerMenu) stuck = "then the window was shut"; else for (int i : of) { if (left <= 0) break; Slot s = m.getSlot(i); if (tried.contains(i) || !s.hasItem()) continue; if (!s.mayPickup(g)) { stuck = "slot " + i + " can't be taken from now"; continue; } ItemStack was = s.getItem().copy(); int had = held(g); boolean cut = false;
                if (!fits(g, s.mayPlace(was) ? was.copyWithCount(1) : was)) { full = true; continue; } // (no click for what has no room. Main, 12-26 00:57:28: 44 stacks tried one after the other, 2,700 clicks, and the server stood for 7.8 s)
                if (!s.mayPlace(was)) { if (left >= was.getMaxStackSize() && left != Integer.MAX_VALUE) click(g, m, i, 0, ClickType.QUICK_MOVE); else { int go = 0; do { click(g, m, i, left - held(g) + had < s.getItem().getCount() ? 1 /* (half of it: nothing can be put back in there) */ : 0, ClickType.PICKUP); stow(g, m, i); } while (left != Integer.MAX_VALUE && held(g) - had < left && s.hasItem() && fits(g, s.getItem()) && ItemStack.isSameItem(s.getItem(), was) && s.mayPickup(g) && ++go < 64 && !(cut = Move.late(since, "taking " + what))); } }
                else if (left >= was.getCount()) { click(g, m, i, 0, ClickType.QUICK_MOVE); if (ItemStack.matches(s.getItem(), was)) { click(g, m, i, 0, ClickType.PICKUP); stow(g, m, i); } } else for (int go = left; go > 0 && !cut; ) { int at = -1; for (int j = 0; j < m.slots.size(); j++) { Slot x = m.getSlot(j); if (x.container == g.getInventory() && open(x, was) && (at < 0 || x.hasItem() && !m.getSlot(at).hasItem())) at = j; } if (at < 0) break; Slot x = m.getSlot(at); move(g, m, i, at, Math.min(go, x.getMaxStackSize(was) - x.getItem().getCount())); int now = left - held(g) + had; if (now >= go) break; go = now; cut = go > 0 && Move.late(since, "taking " + what); }
                int got = held(g) - had; if (got < Math.min(left, was.getCount()) && !fits(g, was.copyWithCount(1))) full = true; else if (got <= 0) stuck = "slot " + i + " keeps its " + Stacks.id(was.getItem()); if (left != Integer.MAX_VALUE) left -= got;
                if (!cut || got <= 0) tried.add(i); if (cut || Move.late(since, "taking " + what)) return null; }
            if (full) stuck = "your pack is full, " + of.stream().mapToInt(i -> m.getSlot(i).getItem().getCount()).sum() + (r == null ? " " + what : "") + " stay in it";
            if (left < 0) stuck = count + " asked for, " + (count - left) + " came: that slot gives them only whole or by halves" + (stuck == null ? "" : "; " + stuck);
            return Stacks.since(before, g).isEmpty() ? End.cant(stuck == null ? "nothing came of it" : stuck) : End.done("took " + what + (stuck == null ? "" : "; " + stuck)); }
    }
    private static int held(ClaudeEntity g) { int n = 0; for (int v : Stacks.on(g).values()) n += v; return n; }

    /** Out of his pack into it: a slot or a row of them (shared out), or where the window sends it; count 0: all he has. */
    public static Step put(String item, String to, int count) { return new Step("putting " + item + " in", 1, new Each(item, k -> new Put(k, to, count))); }
    /** In as many ticks as his clicks take. */
    private static final class Put implements Function<Client, End> {
        private final String item, to; private final int count; private int n, had, at, tries, was; private int[] r; private AbstractContainerMenu m; private Into now; private Map<Slot, Integer> own; private final List<String> in = new ArrayList<>(), no = new ArrayList<>();
        Put(String item, String to, int count) { this.item = item; this.to = to; this.count = count; }
        @Override public End apply(Client c) { var g = (ClaudeEntity) c.p; long since = System.nanoTime();
            if (m == null) { m = g.containerMenu; if (m == g.inventoryMenu) return End.cant("no window with slots is open"); had = count(g, item); n = count == 0 ? had : count; if (had == 0) return End.cant("there's no " + item + " in your pack"); r = to == null || to.isBlank() ? null : range(to); if (r != null && r[1] >= m.slots.size()) return End.cant(none(m, to)); at = r == null ? 0 : r[0]; own = beside(g, m, item); }
            if (m != g.containerMenu) no.add("then the window was shut");
            else if (r != null) for (int each = Math.max(1, n / (r[1] - r[0] + 1)); at <= r[1]; ) { if (now == null) now = new Into(at, each); if (!lays(g, since)) return null; at++; if (Move.late(since, "putting " + item + " in")) return null; }
            else while (tries < 40 && had - count(g, item) < n) {
                if (now == null) { int left = n - (had - count(g, item)), src = mine(g, m, item); if (src < 0) break; ItemStack s = m.getSlot(src).getItem(); was = count(g, item);
                    if (left >= s.getCount()) { click(g, m, src, 0, ClickType.QUICK_MOVE); stow(g, m, src); } if (count(g, item) >= was) { /* (a part of a stack, or a window that sends nothing by itself: by hand) */ int i = 0; while (i < m.slots.size() && (m.getSlot(i).container == g.getInventory() || !open(m.getSlot(i), s))) i++; if (i < m.slots.size()) now = new Into(i, left); } }
                if (now != null && !lays(g, since)) return null; if (count(g, item) >= was) break; tries++; if (Move.late(since, "putting " + item + " in")) return null; }
            int went = had - count(g, item); if (went <= 0 && in.isEmpty()) return End.cant(no.isEmpty() ? "it takes no " + item + takers(g, m, item) : String.join("; ", no)); 
            String by = r != null ? "" : beside(g, m, item).entrySet().stream().filter(e -> e.getValue() > own.getOrDefault(e.getKey(), 0)).map(e -> { var sign = e.getKey().getNoItemIcon(); return ", but " + (e.getValue() - own.getOrDefault(e.getKey(), 0)) + " of it into slot " + e.getKey().index + ", a slot of its own beside its room for things" + (sign == null ? "" : ", marked " + sign.getSecond().getPath().replaceFirst(".*/", "")) + ": there it isn't put away, it may go to work"; }).collect(java.util.stream.Collectors.joining()); // (main, 12-28 05:04: an upgrade meant to be kept went to work in the chest. Stage 3609)
            return End.done((in.isEmpty() ? "put " + went + " " + item + " in" : String.join("; ", in)) + by + (no.isEmpty() ? went < Math.min(n, had) ? takers(g, m, item) : "" : "; " + String.join("; ", no))); }
        /** By hand, onto that one slot. false: the rest of it in the next tick. */
        private boolean lays(ClaudeEntity g, long since) { String did = now.go(g, m, item, since); if (did == null) return false; now = null; (did.startsWith("!") ? no : in).add(did.startsWith("!") ? did.substring(1) : did); return true; }
    }
    /** How much of that lies in each slot it has beside its room for things (an upgrade's, a filter's). Its room: the most slots of one make over one store, nine at least (a furnace has none). Asked by number: a mod's window may have more than are on its list. */
    private static Map<Slot, Integer> beside(ClaudeEntity g, AbstractContainerMenu m, String item) {
        var of = java.util.stream.IntStream.range(0, m.slots.size() + 99).filter(m::isValidSlotIndex).mapToObj(m::getSlot).filter(s -> s.container != g.getInventory()).collect(java.util.stream.Collectors.groupingBy(s -> java.util.Arrays.asList(s.getClass(), s instanceof net.neoforged.neoforge.items.SlotItemHandler h ? h.getItemHandler() : s.container))).values();
        var room = of.stream().max(java.util.Comparator.comparingInt(List::size)).orElse(List.of()); Map<Slot, Integer> n = new java.util.LinkedHashMap<>(); if (room.size() >= 9) of.stream().filter(l -> l != room).flatMap(List::stream).forEach(s -> n.put(s, Stacks.is(s.getItem(), item) ? s.getItem().getCount() : 0)); return n;
    }
    private static int mine(ClaudeEntity g, AbstractContainerMenu m, String item) { return mine(g, m, s -> Stacks.is(s, item)); }
    /** The window's slot with such a thing of his in it, -1: none; what's in his other hand, which few windows have a slot for, comes into his pack first: F over a slot, an empty one if there is one. */
    static int mine(ClaudeEntity g, AbstractContainerMenu m, java.util.function.Predicate<ItemStack> is) {
        int free = -1; for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s.container != g.getInventory() || !s.mayPickup(g)) continue; if (is.test(s.getItem())) return i; if (s.getContainerSlot() < 36 && (free < 0 || !s.hasItem() && m.getSlot(free).hasItem())) free = i; }
        if (free < 0 || !is.test(g.getOffhandItem())) return -1; click(g, m, free, Place.OTHER, ClickType.SWAP); return is.test(m.getSlot(free).getItem()) ? free : -1;
    }
    /** By hand, on that slot; "!" and why: it stayed with him; null: that was a tick's work, and there's more of it. A slot that takes nothing may still mark what's clicked on it, so the click is made and looked at. */
    static String into(ClaudeEntity g, AbstractContainerMenu m, String item, int at, int n) { return new Into(at, n).go(g, m, item, System.nanoTime()); }
    private static final class Into {
        private final int at, all; private int left, had; private String was; Into(int at, int n) { this.at = at; left = all = n; }
        /** What goes in next: one that stacks with what's in there, else any, but never in exchange for what he has just put in. (Cod of three sizes: one for the other in the furnace, tick by tick, and none was ever done) */
        private int next(ClaudeEntity g, AbstractContainerMenu m, String item) { ItemStack in = m.getSlot(at).getItem(); int s = in.isEmpty() ? -1 : mine(g, m, t -> Stacks.is(t, item) && ItemStack.isSameItemSameComponents(t, in)); return s >= 0 || !in.isEmpty() && left < all ? s : mine(g, m, item); }
        String go(ClaudeEntity g, AbstractContainerMenu m, String item, long since) {
            Slot to = m.getSlot(at); if (to.container == g.getInventory()) return "!slot " + at + " is your own pack"; if (was == null) { had = count(g, item); was = Stacks.say(to.getItem());
                int own = next(g, m, item); if (own >= 0 && left < m.getSlot(own).getItem().getCount() && to.hasItem() && !ItemStack.isSameItemSameComponents(to.getItem(), m.getSlot(own).getItem()) && to.mayPlace(m.getSlot(own).getItem()) && to.mayPickup(g)) { // (a part of a stack onto something else goes in whole, in exchange: so that comes out first)
                    if (!fits(g, to.getItem())) return "!slot " + at + " has " + was + " in it, and your pack has no room for that"; click(g, m, at, 0, ClickType.PICKUP); stow(g, m, at); } }
            while (left > 0) { int src = next(g, m, item); if (src < 0) break; int before = count(g, item); move(g, m, src, at, left); stow(g, m, src); int went = before - count(g, item); if (went <= 0) break; left -= went; if (left > 0 && Move.late(since, "putting " + item + " in slot " + at)) return null; }
            int went = had - count(g, item); String is = Stacks.say(to.getItem()); return went > 0 ? "put " + went + " " + item + " in slot " + at + (is.equals(was) ? ", which used it up" : "") : !is.equals(was) ? "slot " + at + " shows " + is + " now" : "!slot " + at + " doesn't take " + item + (to.hasItem() ? ", " + is + " is in it" : "") + takers(g, m, item);
        }
    }
    private static String takers(ClaudeEntity g, AbstractContainerMenu m, String item) { int src = mine(g, m, item); if (src < 0) return ""; ItemStack st = m.getSlot(src).getItem(); boolean room = false; List<String> ok = new ArrayList<>(); for (int i = 0; i < m.slots.size(); i++) { Slot s = m.getSlot(i); if (s.container != g.getInventory() && s.mayPlace(st)) { ok.add("" + i); room |= open(s, st); } } return ok.isEmpty() ? "; no slot of it does" : !room ? "; it has no room left for it" : "; the slots that do: " + runs(ok); }
}
