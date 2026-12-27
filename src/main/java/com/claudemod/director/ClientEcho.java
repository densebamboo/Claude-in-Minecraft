package com.claudemod.director;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import com.claudemod.entity.life.Skills;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistration;

/**
 * His client, the part of a player's body that some mods' windows need: a list only the client fills (a transmutation table's
 * outputs, a storage terminal's items) reaches the server as the mod's own message, sent before a click. He has no client, so
 * this keeps what one would have, and sends what one would send:
 * <ul>
 * <li>heard: every mod message the server sends him (his connection drops them: FakeGameListener), read for the things and
 *     numbers in it, per mod. That, the open window's slots and his own pack are all his client knows.</li>
 * <li>send ("gui send &lt;message&gt; &lt;values&gt;", a window open or none): one of a mod's own registered messages, what a key, the
 *     wheel, a value box or a screen of that mod's sends. Which of them a player's client sends at all, and from where, the
 *     mod's own code says (ClientCode): a window's only with that window open, the rest only with a thing of that mod in his
 *     hand, on him or in his reach. Filled value by value only from what his client knows: a thing, an id or a place it was told
 *     of, a block or mob he sees and reaches, a number it was sent, was told by somebody or a small one, a word typed. Anything
 *     else is refused and said, never made up. One whose server's side asks for an operator, writes a setting, moves somebody
 *     or hands out things is never sent, nor one whose server's side can't be read: some mods trust their client. Each one sent
 *     is logged, and each refused with why.</li>
 * <li>offer: what he can do that way with a thing he looks at or asks about, as a player's choices.</li>
 * </ul>
 * Nothing here names a mod: the window's own namespace picks the messages (the user 12-12: "the project e ones should be
 * handled"; Day to Day's limits: only what that mod's client would send, from data a real client has, logged, refused when he
 * has nothing to fill it with; stages 2141, 2142).
 */
public final class ClientEcho {
    private ClientEcho() {}

    /** What his client was told, per mod (namespace): things (with the most of each it was shown), numbers, ids, places; and what stood beside a name in it (a list's entry: its name, and the id or place that goes with it). */
    static final class Heard { final Map<Item, Integer> things = new HashMap<>(); final Set<Long> numbers = new HashSet<>(); final Set<Double> decimals = new HashSet<>(); final Set<Object> ids = new HashSet<>(); final Map<String, Set<Object>> named = new java.util.LinkedHashMap<>(); }
    private static final Map<UUID, Map<String, Heard>> heard = new HashMap<>();
    /** A mod's message that came, by its class, and where he stood: a screen it put up is up for him while he stays there. what: null for a list too long to keep. */
    private record Shown(CustomPacketPayload what, net.minecraft.core.GlobalPos at) {}
    private static final Map<UUID, Map<String, Shown>> shown = new HashMap<>();
    /** What came to his client during his own last click or message: the server's answer to it. */
    private static final Map<UUID, List<CustomPacketPayload>> back = new HashMap<>(); private static UUID listening;
    /** The mod whose message his last click or send brought, or went to, and where: while he stays there its screen is up, and what else it sends is news. screen: a player could answer it (ClientCode found the screen), so it's worth his ear at once. */
    private record Up(String mod, net.minecraft.core.GlobalPos at, boolean screen) {}
    private static final Map<UUID, Up> up = new HashMap<>(); private static final Map<UUID, Set<String>> toldLate = new HashMap<>(); private static final Map<String, Long> chatter = new HashMap<>();
    private static final Map<String, Long> saidHeard = new HashMap<>();
    /** The last message his client sent, as its log line says it. */
    public static String lastSent = "";

    /** A test's clean slate (a client that was never told anything). */
    public static void reset(ClaudeEntity g) { heard.remove(g.getUUID()); shown.remove(g.getUUID()); back.remove(g.getUUID()); up.remove(g.getUUID()); readFor.remove(g.getUUID()); lastSent = ""; }

    /** A mod's message the server sent him: what it tells his client (FakeGameListener.send). */
    public static void heard(ServerPlayer p, CustomPacketPayload payload) {
        if (!(p instanceof ClaudeEntity g)) return;
        ResourceLocation id = payload.type().id(); if (id.getNamespace().equals("minecraft") || id.getNamespace().equals("neoforge")) return; payload = open(g, payload);
        Heard h = heard.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(id.getNamespace(), k -> new Heard());
        int[] budget = {100_000}; int before = h.things.size();
        try { read(payload, h, 0, budget, new IdentityHashMap<>()); } catch (RuntimeException e) { ClaudeMod.LOGGER.info("[Claude hands] his client couldn't read {}: {} (ClientEcho.heard)", id, e.toString()); return; }
        if (g.getUUID().equals(listening)) back.get(listening).add(payload); else { late(g, payload); Quests.heard(g, payload); }
        shown.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).put(payload.getClass().getName().replace('.', '/'), new Shown(budget[0] > 98_000 ? payload : null, spot(g)));
        long now = System.currentTimeMillis(); Long last = saidHeard.get(g.getUUID() + " " + id);
        if (last == null || now - last > 60_000) { saidHeard.put(g.getUUID() + " " + id, now);
            ClaudeMod.LOGGER.info("[Claude hands] his client heard {}: {} thing(s) of that mod known now ({} new) (ClientEcho.heard)", id, h.things.size(), h.things.size() - before); }
    }

    private static net.minecraft.core.GlobalPos spot(ClaudeEntity g) { return net.minecraft.core.GlobalPos.of(g.level().dimension(), g.blockPosition()); }
    /** He's still where he stood then: a player with a screen up doesn't walk. */
    private static boolean still(ClaudeEntity g, net.minecraft.core.GlobalPos at) { return at.dimension().equals(g.level().dimension()) && at.pos().distSqr(g.blockPosition()) <= 6 * 6; }
    /**
     * A message that came on its own while a mod's screen is up for him (somebody else signed, the answer took a while): told him as news, once for each kind of message till he does the next thing,
     * four at most, and never one the mod was sending him anyway in the minute before (a clock, a sync). It wakes him only when a player could see something in it: a screen up, and a value that reads.
     */
    private static void late(ClaudeEntity g, CustomPacketPayload p) {
        String mod = p.type().id().getNamespace(), kind = g.getUUID() + " " + p.type().id(); Up u = up.get(g.getUUID()); long now = g.level().getGameTime(), last = chatter.getOrDefault(kind, -9999L);
        if (u == null || !u.mod().equals(mod) || !still(g, u.at())) { chatter.put(kind, now); return; }
        Set<String> told = toldLate.computeIfAbsent(g.getUUID(), k -> new HashSet<>()); if (now >= last && now - last < 1200 || told.size() >= 4 || !told.add(kind)) return;
        var v = values(p); boolean reads = v.isEmpty() || v.entrySet().stream().anyMatch(e -> !word(g, e.getKey(), e.getValue(), 0).startsWith("a ")); String say = "after what you did there, the server told your game " + words(g, p);
        if (com.claudemod.mind.Mind.on(g)) com.claudemod.mind.Mind.of(g).event("[game] " + say.replace("<", "&lt;").replace(">", "&gt;").replace('\n', ' '), u.screen() && reads); else if (reads) g.heard(net.minecraft.network.chat.Component.literal(say), false);
    }

    /** His click goes out: what his client is sent till heardBack is the server's answer to it (it comes within the click itself; shortcut: one a mod holds back to a later tick isn't told as its answer, only kept, till some mod needs it). */
    public static void listen(ClaudeEntity g) { listening = g.getUUID(); back.put(listening, new ArrayList<>()); toldLate.remove(listening); }
    /** The answer in words, each message with its values; "" when none came. A player sees a screen come up here; he has only the message that put it up. */
    public static String heardBack(ClaudeEntity g) { listening = null; List<CustomPacketPayload> came = back.getOrDefault(g.getUUID(), List.of()); if (!came.isEmpty()) { String mod = came.get(0).type().id().getNamespace(); Up u = up.get(g.getUUID()); up.put(g.getUUID(), new Up(mod, spot(g), u != null && u.screen() && u.mod().equals(mod) && still(g, u.at()))); } return String.join(" and ", came.stream().limit(4).map(p -> words(g, p)).toList()); }
    /** What he can send back to it, as a player on the screen that came up; "" for nothing, null while the mod's code is still being read. */
    public static String answers(ClaudeEntity g) {
        List<CustomPacketPayload> came = back.getOrDefault(g.getUUID(), List.of()); if (came.isEmpty()) return ""; AbstractContainerMenu menu = g.containerMenu == g.inventoryMenu ? null : g.containerMenu; Near near = null; List<String> can = new ArrayList<>(), not = new ArrayList<>(); boolean reading = false;
        for (CustomPacketPayload p : came) { String c = p.getClass().getName().replace('.', '/'); List<Message> ms = messages(p.type().id().getNamespace()); if (ms == null) { reading = true; continue; }
            for (Message m : ms) { if (m.told() == null || !m.told().after().contains(c) || closed(g, m) != null) continue; if (near == null) near = near(g, menu); String no = m.shapes().stream().anyMatch(Shape::known) ? cant(g, menu, near, m) : "I can't fill it"; List<String> to = no == null ? can : not; String say = no == null ? said(m) : m.id().getPath() + ", " + no; if (!to.contains(say)) to.add(say); } }
        if (!can.isEmpty() || !not.isEmpty()) up.computeIfPresent(g.getUUID(), (k, u) -> new Up(u.mod(), u.at(), true));
        if (reading) return null; if (can.isEmpty() && !not.isEmpty()) return ". What a player could do there I can't: " + String.join("; ", not); if (can.isEmpty()) return "";
        ClaudeMod.LOGGER.info("[Claude hands] to {} he can answer: {}; not: {} (ClientEcho.answers)", came.stream().map(p -> p.type().id()).toList(), can, not);
        return ". I can answer it from here: " + String.join("; ", can) + ". " + how(g) + (not.isEmpty() ? "" : " Not mine to send: " + String.join("; ", not) + ".");
    }
    /** A message's own values, by name: a record's, or a plain class's fields. */
    static Map<String, Object> values(Object o) {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        try { if (o.getClass().isRecord()) for (RecordComponent rc : o.getClass().getRecordComponents()) { rc.getAccessor().setAccessible(true); out.put(rc.getName(), rc.getAccessor().invoke(o)); }
            else for (Class<?> c = o.getClass(); c != null && !ClientCode.game(c.getName().replace('.', '/')); c = c.getSuperclass()) for (var f : c.getDeclaredFields()) if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) { f.setAccessible(true); out.put(f.getName(), f.get(o)); } }
        catch (ReflectiveOperationException | RuntimeException e) { ClaudeMod.LOGGER.info("[Claude hands] the values of {} couldn't be read: {} (ClientEcho.values)", o.getClass().getName(), e.toString()); } // (what was read so far stands)
        return out;
    }
    private static String words(ClaudeEntity g, CustomPacketPayload p) { List<String> v = new ArrayList<>(); for (var e : values(p).entrySet()) v.add(e.getKey() + ": " + word(g, e.getKey(), e.getValue(), 0)); return p.type().id() + (v.isEmpty() ? "" : " (" + String.join(", ", v.subList(0, Math.min(8, v.size()))) + (v.size() > 8 ? ", ..." : "") + ")"); }
    private static String word(ClaudeEntity g, String field, Object o, int deep) {
        var e = who(g, field, o); if (e != null) return e == g ? "me" : "the " + (e instanceof ServerPlayer p ? p.getGameProfile().getName() : Knowledge.id(e.getType())) + " " + (int) Math.sqrt(e.distanceToSqr(g)) + " off";
        if (o instanceof java.util.Optional<?> op) return op.isEmpty() ? "none" : word(g, field, op.get(), deep);
        if (o instanceof Iterable<?> it) { List<String> in = new ArrayList<>(); int n = 0; for (Object x : it) if (n++ < 5) in.add(word(g, "", x, deep + 1)); return n + " of them" + (n == 0 ? "" : " [" + String.join("; ", in) + (n > 5 ? "; ..." : "") + "]"); }
        if (o != null && o.getClass().isRecord() && !(o instanceof net.minecraft.core.GlobalPos) && deep < 2) { List<String> in = new ArrayList<>(); for (var x : values(o).entrySet()) in.add(x.getKey() + " " + word(g, x.getKey(), x.getValue(), deep + 1)); return String.join(" ", in); }
        String s = o == null ? "nothing" : o instanceof Enum<?> x ? x.name().toLowerCase() : o instanceof Boolean b ? b ? "yes" : "no" : o instanceof net.minecraft.network.chat.Component c ? "\"" + c.getString() + "\"" : o instanceof ItemStack st ? st.isEmpty() ? "no item" : Hands.stack(st) : o instanceof BlockPos p ? Primitives.xyz(p) : o instanceof net.minecraft.resources.ResourceKey<?> k ? k.location().toString() : o instanceof CharSequence c ? "\"" + c + "\"" : o instanceof Number || o instanceof UUID || o instanceof ResourceLocation ? o.toString() : "a " + o.getClass().getSimpleName();
        return s.length() > 120 ? s.substring(0, 120) + "..." : s;
    }
    /** The mob or player a value names, when it stands near him: the thing itself, or its number under a name that says so. */
    private static net.minecraft.world.entity.Entity who(ClaudeEntity g, String field, Object o) {
        var e = o instanceof net.minecraft.world.entity.Entity x ? x : o instanceof UUID u ? ((ServerLevel) g.level()).getEntity(u) : o instanceof Integer i && field.matches(ONE) ? g.level().getEntity(i) : null; return e != null && e.distanceToSqr(g) < 16 * 16 ? e : null;
    }

    /** Why the screen that sends that one isn't up for him; null when it is: the server's message that puts it up came, he's still where he was, and it named this screen when it opens one of several. */
    private static String closed(ClaudeEntity g, Message m) {
        Map<String, Shown> had = shown.getOrDefault(g.getUUID(), Map.of()); List<Message> its = messages(m.id().getNamespace()); String why = "the server hasn't put it up for me";
        for (String c : m.told().after()) { Shown s = had.get(c); if (s == null) continue;
            if (!still(g, s.at())) { why = "I've walked away from it since"; continue; }
            if (its == null || names(g, m, s) || its.stream().noneMatch(o -> o.told() != null && o.told().after().contains(c) && names(g, o, s))) return null; why = "the one that's up now is another"; }
        return "only a screen the server puts up sends it (on " + m.told().after().stream().map(c -> c.substring(Math.max(c.lastIndexOf('/'), c.lastIndexOf('$')) + 1)).collect(java.util.stream.Collectors.joining(" or ")) + "), and " + why + ": right-click what opens it";
    }
    /** Does what the server sent name that message's own screen: by the mob or block the screen is made with, or by the screen's name? */
    private static boolean names(ClaudeEntity g, Message m, Shown s) {
        if (s.what() == null) return false; Set<String> via = m.told().via(); ServerLevel level = (ServerLevel) g.level();
        for (var v : values(s.what()).entrySet()) { Object o = v.getValue(); var e = who(g, v.getKey(), o); if (e != null && kinds(e.getClass()).stream().anyMatch(via::contains) || o instanceof BlockPos p && level.isLoaded(p) && kinds(of(level, p)).stream().anyMatch(via::contains)) return true;
            String n = (o instanceof Enum<?> x ? x.name() : o instanceof ResourceLocation r ? r.getPath() : o instanceof String t ? t : "").toLowerCase().replaceAll("[^a-z0-9]", ""); if (n.length() > 3 && via.stream().anyMatch(c -> c.substring(c.lastIndexOf('/') + 1).toLowerCase().contains(n))) return true; }
        return false;
    }

    /** What stands beside a name in one entry: the name's. */
    private static void entry(Heard h, Iterable<Object> parts) {
        List<String> names = new ArrayList<>(); List<Object> keys = new ArrayList<>();
        for (Object o : parts) { String s = o instanceof net.minecraft.network.chat.Component c ? c.getString() : o instanceof String t ? t : null; if (s != null) { if (!s.isBlank() && s.length() <= 64) names.add(s.trim().toLowerCase()); }
            else if (o instanceof UUID || o instanceof ResourceLocation || o instanceof BlockPos || o instanceof Integer || o instanceof Long) keys.add(o instanceof BlockPos p ? p.immutable() : o); else if (o instanceof net.minecraft.resources.ResourceKey<?> k) keys.add(k.location()); }
        if (!keys.isEmpty()) for (String n : names) if (h.named.size() < 4000 || h.named.containsKey(n)) h.named.computeIfAbsent(n, k -> new java.util.LinkedHashSet<>()).addAll(keys);
    }

    /** The things, numbers, ids and places in a message, through its records, lists, maps and holders (a few levels down). */
    private static void read(Object o, Heard h, int depth, int[] budget, IdentityHashMap<Object, Boolean> seen) {
        if (o == null || budget[0]-- <= 0 || depth > 5) return;
        if (o instanceof ItemStack st) { if (!st.isEmpty()) h.things.merge(st.getItem(), st.getCount(), Math::max); return; }
        if (o instanceof Item i) { h.things.putIfAbsent(i, 1); return; }
        if (o instanceof ItemLike il && il.asItem() != net.minecraft.world.item.Items.AIR) { h.things.putIfAbsent(il.asItem(), 1); return; }
        if (o instanceof Holder<?> hd) { if (hd.isBound()) read(hd.value(), h, depth + 1, budget, seen); return; }
        if (o instanceof Integer || o instanceof Long || o instanceof Short) { if (h.numbers.size() < 200_000) h.numbers.add(((Number) o).longValue()); return; }
        if (o instanceof Float || o instanceof Double) { if (h.decimals.size() < 200_000) h.decimals.add(((Number) o).doubleValue()); return; }
        if (o instanceof UUID || o instanceof BlockPos) { if (h.ids.size() < 200_000) h.ids.add(o instanceof BlockPos p ? p.immutable() : o); return; }
        if (o instanceof net.minecraft.resources.ResourceKey<?> k) { h.ids.add(k.location()); return; }
        if (o instanceof ResourceLocation rl) { if (h.ids.size() < 200_000) h.ids.add(rl); if (BuiltInRegistries.ITEM.containsKey(rl)) h.things.putIfAbsent(BuiltInRegistries.ITEM.get(rl), 1); return; }
        if (o instanceof CharSequence || o instanceof net.minecraft.network.chat.Component || o instanceof Number || o instanceof Boolean || o instanceof Enum<?>) return;
        if (seen.put(o, Boolean.TRUE) != null) return;
        if (o instanceof Iterable<?> it) { for (Object e : it) { if (budget[0] <= 0) return; read(e, h, depth + 1, budget, seen); } return; }
        if (o instanceof Map<?, ?> m) { for (var e : m.entrySet()) { if (budget[0] <= 0) return; entry(h, java.util.Arrays.asList(e.getKey(), e.getValue())); read(e.getKey(), h, depth + 1, budget, seen); read(e.getValue(), h, depth + 1, budget, seen); } return; }
        if (o instanceof java.util.Optional<?> op) { op.ifPresent(v -> read(v, h, depth + 1, budget, seen)); return; }
        if (o.getClass().isArray()) { int n = java.lang.reflect.Array.getLength(o); for (int i = 0; i < n && budget[0] > 0; i++) read(java.lang.reflect.Array.get(o, i), h, depth + 1, budget, seen); return; }
        if (o instanceof net.minecraft.world.level.Level || o instanceof net.minecraft.world.entity.Entity || o instanceof net.minecraft.server.MinecraftServer || o instanceof net.minecraft.core.Registry<?>) return; // (the world itself: no list a window shows)
        List<Object> parts = new ArrayList<>();
        if (o.getClass().isRecord()) { for (RecordComponent rc : o.getClass().getRecordComponents()) {
            try { rc.getAccessor().setAccessible(true); Object v = rc.getAccessor().invoke(o); parts.add(v); read(v, h, depth + 1, budget, seen); } catch (ReflectiveOperationException | RuntimeException ignored) {} } entry(h, parts); return; } // (an accessor that won't answer: that field reads as nothing)
        for (Class<?> c = o.getClass(); c != null && !c.getName().startsWith("java.") && !c.getName().startsWith("jdk."); c = c.getSuperclass()) // a plain class's own fields (a mod's item info: the thing it names, held in a private field)
            for (var fl : c.getDeclaredFields()) { if (java.lang.reflect.Modifier.isStatic(fl.getModifiers()) || fl.getType().isPrimitive()) continue; // (its things only: a plain class's own numbers are often caches, never sent)
                try { fl.setAccessible(true); Object v = fl.get(o); parts.add(v); read(v, h, depth + 1, budget, seen); } catch (ReflectiveOperationException | RuntimeException ignored) {} }
        entry(h, parts);
    }

    // ------------------------------------------------------------------ what his client can send

    /** One way to make a message: the constructor its client calls, its values' kinds and names. */
    record Shape(Constructor<?> make, java.lang.reflect.Type[] types, String[] names) {
        /** The values he gives, in order: not the ones there is no choice in (the window's menu, himself). */
        List<Integer> asked() { List<Integer> out = new ArrayList<>(); for (int i = 0; i < types.length; i++) if (!given(raw(types[i]))) out.add(i); return out; }
        String show(boolean plain) { List<String> f = new ArrayList<>(); for (int i : asked()) f.add(plain ? names[i] + ": " + plain(types[i]) : names[i] + " " + kind(types[i])); return String.join(", ", f); }
        boolean known() { for (int i : asked()) if (kind(types[i]).endsWith(NOT)) return false; return true; }
    }
    /** A mod's registered message his client could send: its registration, how it is made and what the mod's own code says of it. */
    record Message(PayloadRegistration<?> reg, List<Shape> shapes, ClientCode.Told told) {
        ResourceLocation id() { return reg.id(); }
        String show() { return id() + "(" + (shapes.isEmpty() ? "" : shapes.get(0).show(false)) + ")"; }
        /** Made inside a window (it takes the menu itself). */
        boolean inWindow() { for (Shape s : shapes) for (var t : s.types()) if (AbstractContainerMenu.class.isAssignableFrom(raw(t))) return true; return false; }
        /** Nothing in it for him to choose: a bare key (what the cursor holds is no choice). */
        boolean bare() { for (Shape s : shapes) if (s.asked().stream().allMatch(i -> ItemStack.class.isAssignableFrom(raw(s.types()[i])))) return true; return false; }
        boolean carries() { for (Shape s : shapes) for (var t : s.types()) for (Class<?> c = raw(t); c != null; c = null) if (ItemStack.class.isAssignableFrom(c) || Item.class.isAssignableFrom(c)) return true; return false; }
    }
    private static final String NOT = " (not one his client fills)";
    private static final Map<String, List<Message>> byMod = new java.util.concurrent.ConcurrentHashMap<>();
    /** The mods' own message classes, as far as they've been read. */
    private static final Map<ResourceLocation, Class<?>> kinds = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Set<String> asked = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** The mods' class files are read here, one mod at a time and only when a thing of its comes up: seconds for a big one, never the server's own. */
    private static final java.util.concurrent.ExecutorService READER = java.util.concurrent.Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "claude-client-reader"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); return t; });

    /** The window's own mod (its menu type's namespace); null for vanilla's windows. */
    static String modOf(AbstractContainerMenu menu) {
        if (menu == null) return null;
        try { ResourceLocation k = BuiltInRegistries.MENU.getKey(menu.getType()); return k == null || k.getNamespace().equals("minecraft") ? null : k.getNamespace(); }
        catch (UnsupportedOperationException e) { return null; } // (a menu with no type: none of a mod's)
    }

    @SuppressWarnings("unchecked")
    private static Map<ResourceLocation, PayloadRegistration<?>> play() throws ReflectiveOperationException {
        var f = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS"); f.setAccessible(true);
        return ((Map<ConnectionProtocol, Map<ResourceLocation, PayloadRegistration<?>>>) f.get(null)).getOrDefault(ConnectionProtocol.PLAY, Map.of());
    }

    private static boolean sends(String mod) { try { for (var e : play().entrySet()) if (e.getKey().getNamespace().equals(mod) && e.getValue().matchesFlow(PacketFlow.SERVERBOUND)) return true; } catch (ReflectiveOperationException e) { ClaudeMod.LOGGER.info("[Claude hands] the registered messages couldn't be read: {} (ClientEcho.sends)", e.toString()); } return false; }

    /** The messages that mod registered for a client to send in play, a window open or none: from NeoForge's own registry and the mod's own classes. null: still being read, ask again in a moment. */
    public static List<Message> messages(String mod) {
        List<Message> have = byMod.get(mod); if (have != null || !asked.add(mod)) return have;
        READER.execute(() -> {
            List<Message> out = new ArrayList<>(); long from = System.nanoTime();
            try { read(mod, out); } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude hands] the messages of {} couldn't be read: {} (ClientEcho.messages)", mod, e.toString()); }
            finally { out.sort(java.util.Comparator.comparing(x -> x.id().toString())); byMod.put(mod, List.copyOf(out)); }
            ClaudeMod.LOGGER.info("[Claude hands] {} message(s) a client can send {}, read in {} ms: {} (ClientEcho.messages)", out.size(), mod, (System.nanoTime() - from) / 1_000_000, out.stream().map(Message::show).toList());
        });
        return null;
    }

    /** Every mod's classes: which file each is in, and which extend or implement it (from the scan the loader keeps of every mod file). Made on the reader's thread, once. */
    private static Map<String, net.neoforged.neoforgespi.locating.IModFile> home; private static Map<String, List<String>> kids, /** The same in the libraries packed inside mods, which the loader lists with no mod. */ lent;
    static synchronized void index() {
        if (home != null) return; Map<String, net.neoforged.neoforgespi.locating.IModFile> in = new HashMap<>(); kids = new HashMap<>();
        for (var f : net.neoforged.fml.ModList.get().getModFiles()) for (var cd : f.getFile().getScanResult().getClasses()) { String n = cd.clazz().getInternalName(); if (in.putIfAbsent(n, f.getFile()) != null || ClientCode.game(n)) continue;
            if (cd.parent() != null) kids.computeIfAbsent(cd.parent().getInternalName(), k -> new ArrayList<>()).add(n); for (var i : cd.interfaces()) kids.computeIfAbsent(i.getInternalName(), k -> new ArrayList<>()).add(n); }
        long from = System.nanoTime(); int[] n = {0}; Map<String, List<String>> libs = new HashMap<>(); Set<String> mods = new HashSet<>(); for (var f : net.neoforged.fml.ModList.get().getModFiles()) mods.add(f.moduleName());
        for (var m : net.neoforged.fml.loading.FMLLoader.getGameLayer().configuration().modules()) if (!mods.contains(m.name()) && m.reference().location().isPresent() /* (what the loader makes up as it runs lies nowhere) */) try (var files = java.nio.file.Files.walk(java.nio.file.Path.of(m.reference().location().get()))) {
            for (var p : (Iterable<java.nio.file.Path>) files.filter(x -> x.toString().endsWith(".class"))::iterator) try { var c = new org.objectweb.asm.ClassReader(java.nio.file.Files.readAllBytes(p)); String k = c.getClassName(); if (ClientCode.game(k) || in.containsKey(k)) continue; n[0]++; if (c.getSuperName() != null) libs.computeIfAbsent(c.getSuperName(), x -> new ArrayList<>()).add(k); for (String i : c.getInterfaces()) libs.computeIfAbsent(i, x -> new ArrayList<>()).add(k); } catch (IllegalArgumentException e) { /* (a class file newer than the reader: nothing known of it) */ }
        } catch (java.io.IOException | RuntimeException e) { ClaudeMod.LOGGER.info("[Claude hands] the library {} couldn't be listed: {} (ClientEcho.index)", m.name(), e.toString()); }
        ClaudeMod.LOGGER.info("[Claude hands] {} classes in the libraries the mods brought along, listed in {} ms (ClientEcho.index)", n[0], (System.nanoTime() - from) / 1_000_000); lent = libs; home = in;
    }
    static boolean home(String cls) { return home.containsKey(cls); }
    /** The mods whose file that class is in. */
    static java.util.List<String> mods(String cls) { var f = home.get(cls); return f == null ? java.util.List.of() : f.getModInfos().stream().map(m -> m.getModId()).toList(); }
    /** What extends or implements that class: the mods' own, and where none does, a library's they brought along. */
    public static List<String> kids(String cls) { return kids.getOrDefault(cls, lent.getOrDefault(cls, List.of())); }
    static java.util.stream.Stream<String> homes() { return home.keySet().stream(); }
    static byte[] bytes(String cls) {
        if (cls.indexOf(':') >= 0) return null; var f = home.get(cls); String file = cls + ".class"; ClassLoader mods = ClaudeMod.class.getClassLoader();
        try { var p = f == null ? null : f.findResource(file); if (p != null && java.nio.file.Files.exists(p)) return java.nio.file.Files.readAllBytes(p);
            try (var in = mods.getResourceAsStream(file)) { if (in != null) return in.readAllBytes(); }
            if (f != null || ClientCode.game(cls)) return null; try (var in = Class.forName(cls.replace('/', '.'), false, mods).getResourceAsStream("/" + file)) { return in == null ? null : in.readAllBytes(); } // (a plain library a mod brought along)
        } catch (java.io.IOException | ClassNotFoundException | LinkageError | RuntimeException e) { return null; } // (a file that won't read: nothing known of that class, and what rests on it is refused as unread)
    }

    private static void read(String mod, List<Message> out) throws ReflectiveOperationException {
        var play = play(); var file = net.neoforged.fml.ModList.get().getModFileById(mod);
        if (file == null && play.keySet().stream().noneMatch(id -> id.getNamespace().equals(mod))) return;
        index(); Set<String> msgs = new HashSet<>(); java.util.ArrayDeque<String> grow = new java.util.ArrayDeque<>(List.of(CustomPacketPayload.class.getName().replace('.', '/')));
        while (!grow.isEmpty()) for (String k : kids.getOrDefault(grow.poll(), List.of())) if (msgs.add(k)) grow.add(k);
        Map<net.neoforged.neoforgespi.locating.IModFile, Map<String, PayloadRegistration<?>>> mine = new HashMap<>(); Map<String, Class<?>> types = new HashMap<>();
        for (String n : msgs) { var in = home.get(n); if (file != null && in != file.getFile()) continue; // (a namespace with no mod file of its name: messages registered under another name, any file's)
            try { Class<?> c = Class.forName(n.replace('/', '.'), true, ClaudeMod.class.getClassLoader()); if (c.isInterface() || java.lang.reflect.Modifier.isAbstract(c.getModifiers())) continue;
                ResourceLocation id = idOf(c); var reg = id == null ? null : play.get(id); if (id != null) kinds.put(id, c);
                if (reg == null || !reg.matchesFlow(PacketFlow.SERVERBOUND) || file == null && !id.getNamespace().equals(mod)) continue;
                mine.computeIfAbsent(in, k -> new HashMap<>()).put(n, reg); types.put(n, c);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {} } // (a class that won't load here: not one his client sends)
        for (var e : mine.entrySet()) { Set<String> own = new HashSet<>(); for (var h : home.entrySet()) if (h.getValue() == e.getKey()) own.add(h.getKey());
            var told = ClientCode.read(own, ClientEcho::bytes, ClientEcho::kids, e.getValue().keySet());
            for (var m : e.getValue().entrySet()) { ClientCode.Told t = told.get(m.getKey()); out.add(new Message(m.getValue(), t == null ? List.of() : shapes(types.get(m.getKey()), t), t)); } }
    }
    /** A message class's own id: the type it keeps, or the one it answers with (kept in a list of the mod's, which its type() looks up). */
    private static ResourceLocation idOf(Class<?> c) throws ReflectiveOperationException {
        for (var fl : c.getDeclaredFields()) if (java.lang.reflect.Modifier.isStatic(fl.getModifiers()) && CustomPacketPayload.Type.class.isAssignableFrom(fl.getType())) { fl.setAccessible(true); var t = (CustomPacketPayload.Type<?>) fl.get(null); if (t != null) return t.id(); }
        var u = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true); // (one with nothing in it, only to ask its type)
        var t = ((CustomPacketPayload) ((sun.misc.Unsafe) u.get(null)).allocateInstance(c)).type(); return t == null ? null : t.id();
    }
    private static List<Shape> shapes(Class<?> c, ClientCode.Told told) {
        List<Shape> out = new ArrayList<>(); RecordComponent[] rec = c.isRecord() ? c.getRecordComponents() : null;
        try { for (var make : told.makes()) for (Constructor<?> k : c.getDeclaredConstructors()) { if (!org.objectweb.asm.Type.getConstructorDescriptor(k).equals(make.desc())) continue;
            int n = k.getParameterCount(); boolean whole = rec != null && rec.length == n; for (int i = 0; whole && i < n; i++) whole = rec[i].getType() == k.getParameterTypes()[i];
            var types = k.getGenericParameterTypes().length == n ? k.getGenericParameterTypes() : k.getParameterTypes(); String[] names = new String[n];
            for (int i = 0; i < n; i++) names[i] = whole ? rec[i].getName() : i < make.names().size() && !make.names().get(i).isEmpty() ? make.names().get(i) : "value" + (i + 1);
            k.setAccessible(true); out.add(new Shape(k, types, names)); } }
        catch (LinkageError | RuntimeException e) { ClaudeMod.LOGGER.info("[Claude hands] how {} is made couldn't be read: {} (ClientEcho.shapes)", c.getName(), e.toString()); } // (one that names a class only a game window has)
        out.sort(java.util.Comparator.comparing(s -> !s.known())); return out;
    }

    // ------------------------------------------------------------------ from where he stands

    /** The things of mods at hand (in his hands, on him, under him, what he sees and reaches) and where each is: by their mod's name, and by their own classes' names. The window he has open counts for its mod. */
    private static final class Near { final Map<String, String> mods = new java.util.LinkedHashMap<>(), kinds = new HashMap<>();
        void add(ResourceLocation id, String where, Class<?>... of) { if (id.getNamespace().equals("minecraft")) return; mods.putIfAbsent(id.getNamespace(), id + where); for (String k : kinds(of)) kinds.putIfAbsent(k, id + where); } }
    /** The mod's own classes a thing is made of, up to the game's: what a message's code names when it is about that thing. */
    private static Set<String> kinds(Class<?>... of) { Set<String> out = new HashSet<>(); for (Class<?> c : of) for (; c != null && !ClientCode.game(c.getName().replace('.', '/')); c = c.getSuperclass()) out.add(c.getName().replace('.', '/')); return out; }
    private static Class<?>[] of(ServerLevel level, Object thing) {
        if (thing instanceof Item i) return i instanceof net.minecraft.world.item.BlockItem bi ? new Class<?>[] {i.getClass(), bi.getBlock().getClass()} : new Class<?>[] {i.getClass()};
        if (thing instanceof BlockPos p) { var be = level.getBlockEntity(p); Class<?> b = level.getBlockState(p).getBlock().getClass(); return be == null ? new Class<?>[] {b} : new Class<?>[] {b, be.getClass()}; }
        return new Class<?>[] {thing.getClass()};
    }
    private static Near near(ClaudeEntity g, AbstractContainerMenu menu) {
        Near out = new Near(); String w = modOf(menu); if (w != null) out.mods.put(w, "its window open"); ServerLevel level = (ServerLevel) g.level();
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) { ItemStack st = g.getItemBySlot(slot); if (!st.isEmpty()) out.add(BuiltInRegistries.ITEM.getKey(st.getItem()), slot.isArmor() ? " on me" : " in my hand", of(level, st.getItem())); }
        if (g.getVehicle() != null) out.add(BuiltInRegistries.ENTITY_TYPE.getKey(g.getVehicle().getType()), " under me", of(level, g.getVehicle()));
        Map<net.minecraft.world.level.block.Block, Integer> tried = new HashMap<>(); // (each kind of block once, when he sees one of them; 40 hidden ones and that kind is given up: a hill of a mod's own stone)
        for (BlockPos p : BlockPos.betweenClosed(g.blockPosition().offset(-5, -4, -5), g.blockPosition().offset(5, 6, 5))) { if (!level.isLoaded(p)) continue; var b = level.getBlockState(p).getBlock(); ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
            if (id.getNamespace().equals("minecraft") || tried.getOrDefault(b, 0) >= 40 || !g.canInteractWithBlock(p, 0)) continue; if (unseen(g, level, p) != null) { tried.merge(b, 1, Integer::sum); continue; } tried.put(b, 40); out.add(id, " in my reach", of(level, p)); }
        for (var e : level.getEntities(g, g.getBoundingBox().inflate(5))) if (reaches(g, e)) out.add(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()), " in my reach", of(level, e));
        return out;
    }
    private static boolean reaches(ClaudeEntity g, net.minecraft.world.entity.Entity e) { return e == g.getVehicle() || e == g || g.canInteractWithEntity(e, 0) && g.sees(e); }
    /** Why he can't point at that block from where he stands; null when he sees it and reaches it. */
    private static String unseen(ClaudeEntity g, ServerLevel level, BlockPos p) {
        if (!level.isLoaded(p) || !ClaudeLife.canSee(g, level, p)) return "I don't see a block there from here (something is in the way, it's too far, or there's none)";
        return g.canInteractWithBlock(p, 0) ? null : "I see it, but it's out of my reach: go up to it first";
    }
    private static boolean windowOf(AbstractContainerMenu menu, Message m) {
        if (menu == null) return false; String mod = modOf(menu); List<Message> its = mod == null ? null : messages(mod);
        for (Class<?> c = menu.getClass(); c != null; c = c.getSuperclass()) { String n = c.getName().replace('.', '/'); if (m.told().windows().contains(n)) return !n.startsWith("net/minecraft/") || its != null && its.contains(m); }
        return false;
    }

    private static final Object NONE = new Object(); /** What came in a library's envelope, by its class: what its server does with it; NONE: still being read, "": nothing found. */ private static final Map<String, Object> letters = new java.util.concurrent.ConcurrentHashMap<>();
    /** For the new body, whose client made that message by the mod's own code and conditions: why it isn't sent all the same (an operator's, or it can't be told); "" when it may be, null while it's still being read. asked: the server put up the screen it comes from. his: by a key, a button or a letter of his own, as any player at that spot sends it; then its server may move him or whoever, or take levels for it ("-" before what it gives), as it does for them. */
    public static String barred(CustomPacketPayload p, boolean asked, boolean his) { ResourceLocation id = p.type().id();
        List<Message> all = messages(id.getNamespace()); if (all == null) return null; ClientCode.Told t = all.stream().filter(m -> m.id().equals(id)).map(Message::told).findFirst().orElse(null);
        if ((t == null || !t.handled()) && p.getClass().isRecord()) for (RecordComponent r : p.getClass().getRecordComponents()) try { // (a library's envelope: what's in it is the message)
            r.getAccessor().setAccessible(true); Object in = r.getAccessor().invoke(p); String n = in == null ? "" : in.getClass().getName().replace('.', '/'); if (!(in instanceof Record) || ClientCode.game(n)) continue; if (letters.get(n) instanceof ClientCode.Told l) { t = l; break; }
            if (letters.putIfAbsent(n, NONE) == null) READER.execute(() -> { try { index(); var f = home.get(n); Set<String> own = new HashSet<>(); home.forEach((k, v) -> { if (v == f) own.add(k); }); var l = ClientCode.read(own, ClientEcho::bytes, ClientEcho::kids, List.of(n)).get(n); letters.put(n, l == null ? "" : l); } catch (RuntimeException | LinkageError e) { letters.put(n, ""); ClaudeMod.LOGGER.info("[Claude hands] {} couldn't be read: {} (ClientEcho.barred)", n, e.toString()); } });
            if (letters.get(n) == NONE) return null; } catch (ReflectiveOperationException | RuntimeException e) { /* (one that can't be opened: refused below) */ }
        if (t == null || !t.handled()) return "I can't find what its server does with it, so I can't tell that it's a player's to send";
        if (!t.operator().isEmpty()) return "its server does it only for an operator (" + t.operator() + ")"; if (!t.sets().isEmpty()) return "it runs a command or changes a setting of the server's (" + t.sets() + ")";
        if (!his && !t.moves().isEmpty()) return "its server puts somebody somewhere else by it, and nothing you did asked for it (" + t.moves() + ")"; if (!t.lost().isEmpty()) return "I can't read all of what its server does with it (" + t.lost() + ")";
        return !asked && !t.gives().isEmpty() && !(his && t.gives().startsWith("-")) ? "its server hands out things by it, and no window or message of the server's put this screen up (" + t.gives() + ")" : "";
    }
    /** Why his client doesn't send that one from where he stands; null when a player's would. What can't be told is a no. */
    private static String cant(ClaudeEntity g, AbstractContainerMenu menu, Near near, Message m) {
        ClientCode.Told t = m.told(); String mod = m.id().getNamespace();
        if (t == null || t.makes().isEmpty() || m.shapes().isEmpty()) return "nothing I can read in " + mod + "'s own client sends it, so I can't tell that a player's would";
        if (!t.operator().isEmpty()) return "its server does it only for an operator (" + t.operator() + ")";
        if (!t.sets().isEmpty()) return "it runs a command or changes a setting of the server's, which only an operator may (" + t.sets() + ")";
        if (!t.moves().isEmpty()) return "its server puts somebody somewhere else by it, and that I never send (" + t.moves() + ")";
        if (!t.handled()) return "I can't find what its server does with it, so I can't tell that it's a player's to send";
        if (!t.lost().isEmpty() || !t.far().isEmpty()) return "I can't read all of what its server does with it, so I can't tell that it's a player's to send (" + (t.lost().isEmpty() ? t.far() : t.lost()) + ")";
        String shut = t.after().isEmpty() ? "" : closed(g, m); // (null: the screen that sends it is up)
        boolean own = windowOf(menu, m), open = modOf(menu) != null && messages(modOf(menu)) != null && messages(modOf(menu)).contains(m);
        if (!t.hand() && !own && shut != null && !shut.isEmpty()) return shut;
        if (!t.hand() && !own && shut != null) return "only its " + t.windows().stream().map(w -> w.substring(w.lastIndexOf('/') + 1)).collect(java.util.stream.Collectors.joining(" or ")) + " window sends it, and that isn't open";
        if (!own && !open && !t.gives().isEmpty()) return "its server hands out things by it with no window open, and I can't tell that from a gift (" + t.gives() + ")";
        if (!t.gives().isEmpty() && m.carries()) return "its server hands out things by it, and the message itself names the item: that would be taking what I like (" + t.gives() + ")";
        if (!own && shut != null && !(open && m.inWindow()) && t.about().stream().noneMatch(near.kinds::containsKey) && !(t.key() && (m.bare() || near.mods.keySet().stream().anyMatch(n -> messages(n) != null && messages(n).contains(m)))))
            return "it goes with a thing of " + mod + "'s that isn't in my hand, on me or in my reach (or I can't tell which it goes with), so a player's client standing here wouldn't send it";
        return null;
    }

    // ------------------------------------------------------------------ offered

    /** For the window's description: the messages his client can send for it, when its mod registered any. */
    public static String line(ClaudeEntity g, AbstractContainerMenu menu) {
        if (com.claudemod.body.Body.on()) return ""; // (the new body has no `send`: from a click, a key or a window his game works out itself what it sends. So in offer and mod)
        String mod = modOf(menu); if (mod == null) return "";
        List<Message> ms = messages(mod); if (ms == null) return ". What else your client can send for it is still being read: look again in a few seconds";
        var near = near(g, menu); List<String> own = new ArrayList<>(), rest = new ArrayList<>();
        for (Message m : ms) if (m.shapes().stream().anyMatch(Shape::known) && cant(g, menu, near, m) == null) (windowOf(menu, m) ? own : rest).add(m.show());
        own.addAll(rest); if (own.isEmpty()) return "";
        return ". Messages your client can send for it (the mod's own; gui send <message> <values in order>, filled only from what your client was told): " + String.join("; ", own.subList(0, Math.min(8, own.size()))) + (own.size() > 8 ? "; and " + (own.size() - 8) + " more" : "");
    }

    /** What he can do with a thing beyond a click, as a player's key, wheel or value box would: for a look at it or a question about it. thing: an item, a block's place, a mob. "" when there's nothing, or not from here. */
    public static String offer(ClaudeEntity g, Object thing) {
        if (com.claudemod.body.Body.on()) return "";
        ServerLevel level = (ServerLevel) g.level(); ResourceLocation id = thing instanceof Item i ? BuiltInRegistries.ITEM.getKey(i) : thing instanceof BlockPos p ? BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()) : BuiltInRegistries.ENTITY_TYPE.getKey(((net.minecraft.world.entity.Entity) thing).getType());
        Set<String> tagged = new java.util.TreeSet<>(); if (thing instanceof Item i) i.builtInRegistryHolder().tags().forEach(t -> { String n = t.location().getNamespace(); if (!n.equals("minecraft") && !n.equals("c") && !n.equals("neoforge") && sends(n)) tagged.add(n); }); // (a mod's own tag on it: a ring tagged for a mod's worn slots, whose key opens them)
        if (id.getNamespace().equals("minecraft") && tagged.isEmpty()) return "";
        List<Message> ms = id.getNamespace().equals("minecraft") ? List.of() : messages(id.getNamespace()); boolean reading = ms == null; Set<String> names = kinds(of(level, thing));
        AbstractContainerMenu menu = g.containerMenu == g.inventoryMenu ? null : g.containerMenu; var near = near(g, menu); List<String> say = new ArrayList<>(); int others = 0;
        if (ms != null) for (Message m : ms) { if (m.told() == null || !m.told().hand() && m.told().after().isEmpty() || m.shapes().stream().noneMatch(Shape::known) || cant(g, menu, near, m) != null) continue; if (m.told().about().stream().anyMatch(names::contains)) say.add(said(m)); else others++; }
        for (String n : tagged) { List<Message> its = messages(n); reading |= its == null; if (its != null) for (Message m : its) if (m.told() != null && m.told().hand() && m.told().key() && m.bare() && !say.contains(said(m)) && cant(g, menu, near, m) == null) say.add(n + ":" + said(m)); }
        if (reading) return " (What else its mod lets you do with it is still being read: look again in a few seconds.)";
        if (say.isEmpty()) return others == 0 ? "" : " Its mod has " + others + " more thing(s) a player does by key or value box: know \"" + id.getNamespace() + "\" lists them.";
        ClaudeMod.LOGGER.info("[Claude hands] with {} he can also: {} (ClientEcho.offer)", id, say);
        return " With it you can also: " + String.join("; ", say.subList(0, Math.min(8, say.size()))) + (say.size() > 8 ? "; and " + (say.size() - 8) + " more" : "") + ". " + how(g);
    }
    /** The same for a thing by its name: the one of it he sees and reaches, else the item. */
    public static String offer(ClaudeEntity g, String name) {
        ServerLevel level = (ServerLevel) g.level(); var b = Knowledge.block(name); BlockPos at = null; var type = Knowledge.entity(name);
        if (b != null && !BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals("minecraft")) for (BlockPos q : BlockPos.betweenClosed(g.blockPosition().offset(-5, -4, -5), g.blockPosition().offset(5, 6, 5))) if (level.isLoaded(q) && level.getBlockState(q).is(b) && (at == null || q.distSqr(g.blockPosition()) < at.distSqr(g.blockPosition())) && unseen(g, level, q) == null) at = q.immutable();
        if (at != null) return offer(g, at);
        if (type != null) for (var e : level.getEntities(g, g.getBoundingBox().inflate(6))) if (e.getType() == type && reaches(g, e)) return offer(g, e);
        Item i = Knowledge.item(name); return i == null ? "" : offer(g, i);
    }
    /** One of them as a choice: its name and its values. */
    private static String said(Message m) { String v = m.shapes().get(0).show(true); return m.id().getPath() + (v.isEmpty() ? "" : " (" + v + ")"); }
    private static String how(ClaudeEntity g) { return "To do one, " + (com.claudemod.mind.Mind.on(g) ? "use on" : "gui") + " \"send\", its name and its values in order (a place is x y z or the name of a block you see and reach); " + (com.claudemod.mind.Mind.on(g) ? "times" : "count") + " 4 is a key held for a second."; }
    /** A mod asked about by its name: all he can do that way with what is at hand; null when it's no mod that has any. */
    public static String mod(ClaudeEntity g, String mod) {
        if (com.claudemod.body.Body.on() || mod.equals("minecraft") || mod.equals("neoforge") || !sends(mod)) return null;
        List<Message> ms = messages(mod); if (ms == null) return "What " + mod + " lets a player do by key, wheel or value box is still being read: ask again in a few seconds."; if (ms.isEmpty()) return null;
        AbstractContainerMenu menu = g.containerMenu == g.inventoryMenu ? null : g.containerMenu; var near = near(g, menu); List<String> say = new ArrayList<>(); int not = 0;
        for (Message m : ms) if (m.shapes().stream().anyMatch(Shape::known) && cant(g, menu, near, m) == null) say.add(said(m)); else not++;
        return "By " + mod + "'s keys, wheel, value boxes and screens, from where you stand: " + (say.isEmpty() ? "nothing" : String.join("; ", say)) + (not == 0 ? "" : ". " + not + " more need its window open, a thing of its in your hand or reach, or aren't a player's to send") + ". " + (say.isEmpty() ? "" : how(g));
    }

    // ------------------------------------------------------------------ the kinds of value

    private static Class<?> raw(java.lang.reflect.Type t) { return t instanceof Class<?> c ? c : t instanceof java.lang.reflect.ParameterizedType p ? raw(p.getRawType()) : t instanceof java.lang.reflect.WildcardType w ? raw(w.getUpperBounds()[0]) : t instanceof java.lang.reflect.TypeVariable<?> v ? raw(v.getBounds()[0]) : Object.class; }
    private static java.lang.reflect.Type part(java.lang.reflect.Type t) { return t instanceof java.lang.reflect.ParameterizedType p && p.getActualTypeArguments().length == 1 ? p.getActualTypeArguments()[0] : Object.class; }
    private static boolean given(Class<?> t) { return AbstractContainerMenu.class.isAssignableFrom(t) || net.minecraft.world.entity.player.Player.class.isAssignableFrom(t); }
    private static boolean list(Class<?> t) { return Iterable.class.isAssignableFrom(t) && (t.isAssignableFrom(ArrayList.class) || t.isAssignableFrom(java.util.LinkedHashSet.class)); }
    private static boolean whole(Class<?> t) { return t == int.class || t == Integer.class || t == short.class || t == Short.class || t == byte.class || t == Byte.class; }
    private static boolean decimal(Class<?> t) { return t == double.class || t == Double.class || t == float.class || t == Float.class; }

    private static String kind(java.lang.reflect.Type gt) {
        Class<?> t = raw(gt);
        if (whole(t)) return "int"; if (t == long.class || t == Long.class) return "long"; if (decimal(t)) return "decimal"; if (t == boolean.class || t == Boolean.class) return "true/false";
        if (t == String.class || t == net.minecraft.network.chat.Component.class) return "text"; if (ItemStack.class.isAssignableFrom(t)) return "[count] item"; if (Item.class.isAssignableFrom(t)) return "item";
        if (t.isEnum()) { List<String> v = new ArrayList<>(); for (Object e : t.getEnumConstants()) v.add(((Enum<?>) e).name().toLowerCase()); return String.join("|", v.subList(0, Math.min(12, v.size()))) + (v.size() > 12 ? "|..." : ""); }
        if (t == BlockPos.class || t == net.minecraft.core.GlobalPos.class || net.minecraft.world.level.block.entity.BlockEntity.class.isAssignableFrom(t)) return "place";
        if (t == net.minecraft.world.phys.BlockHitResult.class) return "place [side]"; if (t == net.minecraft.world.phys.Vec3.class) return "spot on a block";
        if (t == UUID.class || t == com.mojang.authlib.GameProfile.class) return "who or which"; if (net.minecraft.world.entity.Entity.class.isAssignableFrom(t)) return "mob"; if (t == ResourceLocation.class) return "id";
        if (t == java.util.Optional.class) { String k = kind(part(gt)); return k.endsWith(NOT) ? k : k + " or none"; } if (list(t)) { String k = kind(part(gt)); return k.endsWith(NOT) ? k : "[" + k + " ...]"; }
        if (t.isRecord() && !t.getName().startsWith("java.")) try { List<String> in = new ArrayList<>(); for (RecordComponent rc : t.getRecordComponents()) { String k = rc.getType() == t ? NOT : kind(rc.getGenericType()); if (k.endsWith(NOT)) return t.getSimpleName() + NOT; in.add(rc.getName() + " " + k); } return String.join(" ", in); } catch (LinkageError | RuntimeException e) { return t.getSimpleName() + NOT; } // (one holding what no server has)
        return t.getSimpleName() + NOT;
    }
    /** The same, for a choice he reads. */
    private static String plain(java.lang.reflect.Type gt) { String k = kind(gt); return k.equals("int") || k.equals("long") ? "a number" : k.equals("decimal") ? "a number, with a point or not" : k.equals("place") ? "a place" : k.equals("mob") ? "a mob or somebody you reach" : k.equals("[count] item") ? "none, or an item with its window open" : k.equals("item") ? "an item" : k.startsWith("true/false") ? "yes or no" + k.substring(10) : k; }

    /** A value that names whoever sends the message. */
    private static final String SENDER = "(?i)(player|sender|requester)_?(uu)?id";
    /** A value that names some one thing by its number. */
    private static final String ONE = "(?i:id|.*(entity|mob|player|contraption|vehicle))|.*[a-z0-9](Id|ID|_id)";
    /** A field that is an amount of something. A screen gives none below nothing, and a server that only checks "has he that much" pays out for one: a deposit of -5 is 5 coins made of nothing. */
    private static final String AMOUNT = "(?i).*(coin|count|amount|money|price|cost|qty|quantity|credit|balance).*";
    private static final class No extends Exception { No(String why) { super(why); } }

    /** The values of one message, taken from the words he gave and held to what his client knows. */
    private static final class Fill {
        final ClaudeEntity g; final ServerLevel level; final AbstractContainerMenu menu; final String mod; final Heard h; final Map<Item, Integer> shown; final List<String> words, said = new ArrayList<>(); final boolean open; int k; BlockPos at;
        Fill(ClaudeEntity g, AbstractContainerMenu menu, boolean open, String mod, List<String> words) { this.g = g; this.open = open; this.level = (ServerLevel) g.level(); this.menu = menu; this.mod = mod; this.words = words; h = heard.getOrDefault(g.getUUID(), Map.of()).getOrDefault(mod, new Heard());
            shown = new HashMap<>(h.things); // what his client was told: the mod's messages, the window's slots, his own pack
            for (var sl : (menu == null ? g.inventoryMenu : menu).slots) if (!sl.getItem().isEmpty()) shown.merge(sl.getItem().getItem(), sl.getItem().getCount(), Math::max); }

        Object[] all(Shape s) throws No {
            Object[] args = new Object[s.types().length];
            for (int i = 0; i < args.length; i++) { Class<?> t = raw(s.types()[i]);
                if (given(t)) { args[i] = AbstractContainerMenu.class.isAssignableFrom(t) ? menu : g; if (!t.isInstance(args[i])) throw new No("its " + s.names()[i] + " is a " + t.getSimpleName() + ", which I don't have here"); continue; }
                int from = said.size(); args[i] = one(s.types()[i], s.names()[i], 0); String v = String.join(" ", said.subList(from, said.size())); said.subList(from, said.size()).clear(); said.add(s.names()[i] + "=" + v); }
            if (k < words.size()) throw new No("more values than its " + s.asked().size() + " field(s)");
            return args;
        }
        private boolean next(String w) { return k < words.size() && words.get(k).equalsIgnoreCase(w); }

        Object one(java.lang.reflect.Type gt, String field, int deep) throws No {
            Class<?> t = raw(gt);
            if (ItemStack.class.isAssignableFrom(t) && (!open || next("none"))) { if (next("none")) k++; else if (k < words.size() && Knowledge.item(words.get(k).toLowerCase()) != null) throw new No("its " + field + " is what's on my cursor, and with no window of its mod open that's nothing (none)"); said.add("none"); return ItemStack.EMPTY; }
            if (k >= words.size()) throw new No("no value given for its " + field + " (" + kind(gt) + ")");
            if (t == java.util.Optional.class) { if (next("none")) { k++; said.add("none"); return java.util.Optional.empty(); } return java.util.Optional.of(one(part(gt), field, deep + 1)); }
            if (list(t)) { java.util.Collection<Object> out = t.isAssignableFrom(ArrayList.class) ? new ArrayList<>() : new java.util.LinkedHashSet<>(); said.add("[");
                if (!next("[")) out.add(one(part(gt), field, deep + 1)); else { k++; while (!next("]")) { if (k >= words.size()) throw new No("its " + field + " is a list with no ] to end it"); out.add(one(part(gt), field, deep + 1)); } k++; }
                said.add("]"); return out; }
            if (t.isRecord() && t != net.minecraft.core.GlobalPos.class && !t.getName().startsWith("java.") && deep < 3) { RecordComponent[] rc = t.getRecordComponents(); Object[] in = new Object[rc.length]; Class<?>[] ts = new Class<?>[rc.length];
                for (int i = 0; i < rc.length; i++) { ts[i] = rc[i].getType(); in[i] = one(rc[i].getGenericType(), rc[i].getName(), deep + 1); }
                try { var c = t.getDeclaredConstructor(ts); c.setAccessible(true); return c.newInstance(in); } catch (ReflectiveOperationException | RuntimeException e) { throw new No("its " + field + " wouldn't take those values: " + e); } }
            String v = words.get(k++), low = v.toLowerCase();
            if (ItemStack.class.isAssignableFrom(t) || Item.class.isAssignableFrom(t)) {
                int count = 1; if (v.matches("\\d{1,6}") && ItemStack.class.isAssignableFrom(t)) { count = Integer.parseInt(v); if (k >= words.size()) throw new No("a count and no thing for its " + field); low = words.get(k++).toLowerCase(); }
                Item item = Knowledge.item(low); if (item == null) throw new No("no item called '" + low + "' in this game");
                Integer most = shown.get(item);
                if (most == null) throw new No("my client was never told of " + Knowledge.id(item) + " (not in anything " + mod + " sent it, not in this window, not in my pack): a client couldn't show it, so it can't send it");
                if (count != 1 && count > most) throw new No("a count of " + count + " " + Knowledge.id(item) + ": my client was shown " + most + " at most (1, or what it was shown, is what a client sends)");
                said.add((Item.class.isAssignableFrom(t) ? "" : count + " ") + Knowledge.id(item)); return Item.class.isAssignableFrom(t) ? item : new ItemStack(item, count); }
            if (whole(t) || t == long.class || t == Long.class) { long n = number(low, field); said.add("" + n);
                if (t == long.class || t == Long.class) return n; if (n != (int) n || t == short.class && n != (short) n || (t == byte.class || t == Byte.class) && n != (byte) n) throw new No("its " + field + " " + n + " is more than it can hold");
                return t == short.class || t == Short.class ? (Object) (short) n : t == byte.class || t == Byte.class ? (Object) (byte) n : (Object) (int) n; }
            if (decimal(t)) { double d; try { d = Double.parseDouble(low); } catch (NumberFormatException e) { throw new No("its " + field + " takes a number, not " + v); }
                boolean known = d >= 0 && d <= 1 || d == Math.rint(d) && d >= -1 && d < 64 || h.numbers.contains((long) d) && d == Math.rint(d) || h.decimals.stream().anyMatch(x -> Math.abs(x - d) < 1e-6) || told(v);
                if (!known) throw new No("its " + field + " " + v + ": not a slider's 0 to 1, a small whole number, one " + mod + " sent my client or one somebody told me"); said.add("" + d); return t == float.class || t == Float.class ? (Object) (float) d : (Object) d; }
            if (t == boolean.class || t == Boolean.class) { if (!low.matches("true|false|yes|no")) throw new No("its " + field + " takes yes or no, not " + v); boolean yes = low.equals("true") || low.equals("yes"); said.add("" + yes); return yes; }
            if (t == String.class || t == net.minecraft.network.chat.Component.class) { if (v.length() > 64) throw new No("its " + field + ": typed text up to 64 letters"); String s = v.startsWith("\"") ? v.substring(1, v.length() - 1) : v.replace('_', ' '); said.add("\"" + s + "\""); return t == String.class ? s : net.minecraft.network.chat.Component.literal(s); }
            if (t.isEnum()) { for (Object e : t.getEnumConstants()) if (((Enum<?>) e).name().equalsIgnoreCase(v)) { said.add(low); return e; } throw new No("its " + field + " is one of " + kind(t) + ", not " + v); }
            if (t == BlockPos.class) { BlockPos p = place(low, field, true); return p; }
            if (t == net.minecraft.core.GlobalPos.class) return net.minecraft.core.GlobalPos.of(level.dimension(), place(low, field, true));
            if (net.minecraft.world.level.block.entity.BlockEntity.class.isAssignableFrom(t)) { var be = level.getBlockEntity(place(low, field, false)); if (!t.isInstance(be)) throw new No("its " + field + " is a " + t.getSimpleName() + ", and that block has none"); return be; }
            if (t == net.minecraft.world.phys.BlockHitResult.class || t == net.minecraft.world.phys.Vec3.class) { BlockPos p = place(low, field, false); net.minecraft.core.Direction side = k < words.size() && t != net.minecraft.world.phys.Vec3.class ? net.minecraft.core.Direction.byName(words.get(k).toLowerCase()) : null; if (side != null) { k++; said.add(side.getName()); }
                var c = side == null ? net.minecraft.world.phys.Vec3.atCenterOf(p) : net.minecraft.world.phys.Vec3.atCenterOf(p).add(side.getStepX() * 0.5, side.getStepY() * 0.5, side.getStepZ() * 0.5); var eye = g.getEyePosition();
                var r = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(c.subtract(eye).scale(1.01)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
                if (r.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !r.getBlockPos().equals(p) || side != null && r.getDirection() != side) throw new No("its " + field + ": my look at " + (side == null ? "that block" : "its " + side.getName() + " side") + " from here doesn't land on it");
                return t == net.minecraft.world.phys.Vec3.class ? r.getLocation() : r; }
            if (net.minecraft.world.entity.Entity.class.isAssignableFrom(t)) { var e = mob(low); if (!t.isInstance(e)) throw new No("its " + field + ": no " + v + " that I see and reach"); said.add(Knowledge.id(e.getType())); return e; }
            if (t == UUID.class || t == com.mojang.authlib.GameProfile.class) { ServerPlayer p = low.equals("me") ? g : g.getServer().getPlayerList().getPlayerByName(v); // (who is on: every client has that list)
                if (field.matches(SENDER) && p != g) throw new No("its " + field + " is who sends it, and that's only ever me");
                if (p != null) { said.add(p.getGameProfile().getName()); return t == UUID.class ? p.getUUID() : p.getGameProfile(); } if (t != UUID.class) throw new No("its " + field + ": nobody called " + v + " is on");
                Object named = named(v, UUID.class, field); if (named != null) { said.add(v); return named; } var e = mob(low); if (e != null) { said.add(Knowledge.id(e.getType())); return e.getUUID(); }
                UUID id = null; try { id = UUID.fromString(low); } catch (IllegalArgumentException x) { /* a name nobody told him: refused below */ }
                if (id == null || !h.ids.contains(id)) throw new No("its " + field + ": my client was never told of " + v + " by " + mod + names(UUID.class)); said.add(low); return id; }
            if (t == ResourceLocation.class) { ResourceLocation id = (ResourceLocation) named(v, ResourceLocation.class, field); if (id == null && low.contains(":")) id = ResourceLocation.tryParse(low);
                if (id == null) for (Object o : h.ids) if (o instanceof ResourceLocation r && r.getPath().equals(low)) id = r; if (id == null && Knowledge.item(low) != null) id = BuiltInRegistries.ITEM.getKey(Knowledge.item(low));
                if (id == null || !h.ids.contains(id) && !(BuiltInRegistries.ITEM.containsKey(id) && shown.containsKey(BuiltInRegistries.ITEM.get(id))) && !level.dimension().location().equals(id)) throw new No("its " + field + ": my client was never told of " + v + " by " + mod + names(ResourceLocation.class)); said.add(id.toString()); return id; }
            throw new No("its " + field + " is a " + t.getSimpleName() + ", which my client has nothing to fill from");
        }

        /** A number of his: small (a slot, a page, one notch of a wheel), sent by the mod, the open window's own, or said to him; for one that names somebody, only somebody he sees and reaches. */
        private long number(String v, String field) throws No {
            if (menu != null && (v.equals("window") || v.equals("" + menu.containerId) && field.matches("(?i).*(window|container|menu)_?id"))) return menu.containerId;
            if (field.matches(ONE) && !field.matches("(?i).*slot.*")) { // (it names some one thing: a mob he sees and reaches, or a number the mod sent him for it; never a small number of his own)
                var e = v.matches("\\d{1,9}") ? level.getEntity(Integer.parseInt(v)) : mob(v); if (field.matches(SENDER) && e != g) throw new No("its " + field + " is who sends it, and that's only ever me"); if (e != null && reaches(g, e)) return e.getId();
                Object o = v.matches("\\d{1,18}") ? h.numbers.contains(Long.parseLong(v)) ? Long.valueOf(v) : null : named(v, Number.class, field); if (o != null && (e == null || !v.matches("\\d{1,9}"))) return ((Number) o).longValue();
                throw new No("its " + field + " is some one thing's number: no " + v + " that I see and reach, and none " + mod + " told my client of"); }
            long n; try { n = Long.parseLong(v); } catch (NumberFormatException x) { Object o = named(v, Number.class, field); if (o != null) return ((Number) o).longValue(); throw new No("its " + field + " takes a number, not " + v); }
            if (n < 0 && field.matches(AMOUNT)) throw new No("its " + field + " is an amount, never below nothing: not " + n);
            int small = Math.max(menu == null ? 0 : menu.slots.size(), 64);
            if (n >= -1 && n < small || h.numbers.contains(n) || menu != null && n == menu.containerId || told(v)) return n;
            throw new No("its " + field + " " + n + ": not a slot or a small count (0-" + (small - 1) + "), a number " + mod + " sent my client or one somebody told me");
        }
        /** A number said to him, in the very words typed (his own lines and his planner's goal are no one's word). */
        private boolean told(String v) {
            java.util.function.Predicate<String> in = s -> java.util.Arrays.asList(s.replaceAll("(?<=\\d),(?=\\d{3})", "").replaceAll("[^0-9.\\-]+|\\.(?!\\d)", " ").trim().split(" +")).contains(v);
            if (g.mind != null && g.mind.heardOne(in)) return true;
            for (ServerPlayer p : g.getServer().getPlayerList().getPlayers()) if (!(p instanceof ClaudeEntity) && com.claudemod.llm.ClaudeApi.toldYou(p, in)) return true;
            return false;
        }
        private net.minecraft.world.entity.Entity mob(String v) {
            if (v.equals("me")) return g; net.minecraft.world.entity.Entity best = null; var type = Knowledge.entity(v);
            for (var e : level.getEntities(g, g.getBoundingBox().inflate(8))) if ((e.getType() == type || e instanceof ServerPlayer p && p.getGameProfile().getName().equalsIgnoreCase(v)) && reaches(g, e) && (best == null || g.distanceToSqr(e) < g.distanceToSqr(best))) best = e;
            return best;
        }
        /** What stood beside that name in something the mod sent him (a list's entry). */
        private Object named(String v, Class<?> t, String field) throws No {
            Set<Object> of = h.named.get(v.replace("\"", "").toLowerCase()); if (of == null) of = h.named.get(v.replace("\"", "").toLowerCase().replace('_', ' ')); if (of == null) return null;
            List<Object> fit = of.stream().filter(t::isInstance).toList(); if (fit.size() > 1) throw new No("its " + field + ": " + v + " goes with several (" + fit.subList(0, Math.min(6, fit.size())) + "): give the one you mean");
            return fit.isEmpty() ? null : fit.get(0);
        }
        private String names(Class<?> t) { List<String> n = h.named.entrySet().stream().filter(e -> e.getValue().stream().anyMatch(t::isInstance)).map(Map.Entry::getKey).limit(12).toList(); return n.isEmpty() ? " (it sent me none)" : " (it told me of: " + String.join(", ", n) + ")"; }
        /** A place: one that mod showed him (when the value is only a place), else a block he sees and reaches. */
        private BlockPos place(String v, String field, boolean shownDoes) throws No {
            BlockPos p = null;
            if (v.matches("-?\\d{1,9}")) { if (k + 1 >= words.size() || !words.get(k).matches("-?\\d{1,9}") || !words.get(k + 1).matches("-?\\d{1,9}")) throw new No("its " + field + " is a place: x y z, or the name of a block I see and reach"); p = new BlockPos(Integer.parseInt(v), Integer.parseInt(words.get(k++)), Integer.parseInt(words.get(k++))); }
            else { if (shownDoes) p = (BlockPos) named(v, BlockPos.class, field); var b = p == null ? Knowledge.block(v) : null;
                if (p == null && b == null) throw new No("its " + field + " is a place: x y z, or the name of a block I see and reach, not " + v);
                if (p == null) for (BlockPos q : BlockPos.betweenClosed(g.blockPosition().offset(-5, -4, -5), g.blockPosition().offset(5, 6, 5))) if (level.isLoaded(q) && level.getBlockState(q).is(b) && (p == null || q.distSqr(g.blockPosition()) < p.distSqr(g.blockPosition())) && unseen(g, level, q) == null) p = q.immutable();
                if (p == null) throw new No("its " + field + ": no " + v + " that I see and reach"); }
            said.add(Primitives.xyz(p)); if (shownDoes && h.ids.contains(p)) return p;
            String why = unseen(g, level, p); if (why != null) throw new No("its " + field + " " + Primitives.xyz(p) + ": " + why + ", and " + mod + " never showed it to my client"); at = p; return p;
        }
    }

    // ------------------------------------------------------------------ sent

    /** The wait of a message that can't go before those mods' code is read. It ends as they are: asked again each second it was "round in circles" after six, and the message never went (stage 2914). */
    private record Reading(com.claudemod.entity.life.Task.Wait task, Set<String> mods) {}
    private static final Map<UUID, Reading> readFor = new HashMap<>();
    public static boolean read(ClaudeEntity g, com.claudemod.entity.life.Task.Wait t) { Reading r = readFor.get(g.getUUID()); return r != null && r.task() == t && byMod.keySet().containsAll(r.mods()) && readFor.remove(g.getUUID(), r); }

    /** gui send &lt;message&gt; &lt;values&gt;: a mod's message, filled from what his client knows, handed to the mod's own server handler. menu: the window he has open, null for none. */
    static String send(ClaudeEntity g, AbstractContainerMenu menu, Skills.Step st) {
        List<String> w = new ArrayList<>(); var tok = java.util.regex.Pattern.compile("\"[^\"]*\"|\\[|]|[^\\s,\\[\\]]+").matcher(st.target() == null ? "" : st.target()); while (tok.find()) w.add(tok.group());
        if (w.size() < 2) return "failed: gui send <message> <values>" + (menu == null ? ": look at the thing or ask about it to hear what you can do with it" : line(g, menu));
        String name = w.get(1).toLowerCase(); int colon = name.indexOf(':'); var near = near(g, menu); Set<String> mods = new java.util.LinkedHashSet<>(near.mods.keySet()); if (colon > 0) mods.add(name.substring(0, colon));
        Message msg = null; boolean reading = false;
        for (String mod : mods) { List<Message> ms = messages(mod); reading |= ms == null; if (ms != null) for (Message m : ms) if (msg == null && (colon > 0 ? m.id().toString() : m.id().getPath()).equals(name)) msg = m; }
        if (msg == null && reading) { g.skillQueue.addFirst(st); var wait = new com.claudemod.entity.life.Task.Wait(20 * 60, false); readFor.put(g.getUUID(), new Reading(wait, Set.copyOf(mods))); g.tasks.add(wait); return "my client is still reading what " + String.join(", ", mods) + " lets a player send: a moment, then this again"; }
        if (msg == null) { ClaudeMod.LOGGER.info("[Claude hands] his client won't send {}: no such message of {} (ClientEcho.send)", name, mods); return "failed: " + (mods.isEmpty() ? "nothing of any mod is in my hand, on me or in my reach" : String.join(", ", mods) + " registered no message " + name + " a client sends (the window, or a look at the thing, lists the ones it did)"); }
        String no = cant(g, menu, near, msg); if (no != null) return refuse(msg, no); boolean open = windowOf(menu, msg) || modOf(menu) != null && messages(modOf(menu)) != null && messages(modOf(menu)).contains(msg);
        CustomPacketPayload payload = null; Fill f = null; String why = null;
        for (Shape s : msg.shapes()) { Fill x = new Fill(g, menu, open, msg.id().getNamespace(), w.subList(2, w.size()));
            try { payload = (CustomPacketPayload) s.make().newInstance(x.all(s)); f = x; break; }
            catch (No e) { if (why == null) why = e.getMessage(); } catch (ReflectiveOperationException | RuntimeException e) { if (why == null) why = "it wouldn't take those values: " + (e.getCause() == null ? e : e.getCause()); } }
        if (payload == null) return refuse(msg, why);
        try { payload = wire(msg.reg(), payload, (ServerLevel) g.level()); } catch (RuntimeException | LinkageError e) { return refuse(msg, "it can't be written down as a client sends it: " + e); }
        String sent = msg.id() + " (" + String.join(", ", f.said) + ")"; lastSent = sent + (menu == null ? " with " + msg.told().about().stream().map(near.kinds::get).filter(java.util.Objects::nonNull).findFirst().orElse("no window open") : " for the " + Hands.menuName(menu) + " window"); // (what the log line says, for a stage to read)
        ClaudeMod.LOGGER.info("[Claude hands] his client sends {} (ClientEcho.send)", lastSent);
        ServerLevel level = (ServerLevel) g.level(); List<String> before = slots(g, menu); var state = f.at == null ? null : level.getBlockState(f.at); var data = data(level, f.at); ItemStack hand = g.getMainHandItem().copy(); String heardBefore = bar(g);
        listen(g); up.put(g.getUUID(), new Up(msg.id().getNamespace(), spot(g), !msg.told().after().isEmpty()));
        try { NetworkRegistry.handleModdedPayload(g.connection, new ServerboundCustomPayloadPacket(payload)); }
        catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.warn("[Claude hands] the server's side of {} threw (ClientEcho.send)", msg.id(), e); return "failed: my client sent " + sent + " and the mod's own server code broke on it (" + e + "): not my values, don't send it again"; }
        finally { listening = null; }
        if (st.count() > 1) { g.skillQueue.addFirst(new Skills.Step(st.skill(), st.target(), Math.min(st.count(), 240) - 1, st.where())); g.tasks.add(new com.claudemod.entity.life.Task.Wait(5, false)); } // (a key held down: its client sends it over and over; four a second, a minute at most)
        if (menu == null) { List<String> now = new ArrayList<>();
            if (state != null && level.getBlockState(f.at) != state) now.add("the block at " + Primitives.xyz(f.at) + " is " + net.minecraft.commands.arguments.blocks.BlockStateParser.serialize(level.getBlockState(f.at)) + " now"); else if (data != null && !data.equals(data(level, f.at))) now.add("the block at " + Primitives.xyz(f.at) + " keeps something new");
            if (!ItemStack.matches(hand, g.getMainHandItem())) now.add(ItemStack.isSameItem(hand, g.getMainHandItem()) ? "what's in my hand is set differently" : "my hand holds " + Hands.stack(g.getMainHandItem()));
            if (g.containerMenu != g.inventoryMenu) now.add("a window opened: " + Hands.describe(g)); if (!bar(g).equals(heardBefore)) now.add("the game said \"" + bar(g) + "\""); String told = heardBack(g); if (!told.isEmpty()) { String more = answers(g); now.add("the server answered my game with " + told + (more == null ? "" : more)); }
            if (now.isEmpty()) ClaudeMod.LOGGER.info("[Claude hands] his client's {} changed nothing he can see (ClientEcho.send)", msg.id());
            return "my client sent " + sent + (now.isEmpty() ? "; nothing I can see changed by it" : ": " + String.join("; ", now)); }
        if (before.equals(slots(g, menu))) { // (the mod's server took it and showed nothing: said, with what such a list shows, or his planner asks again and again: request 114 by chat, 12-12)
            ClaudeMod.LOGGER.info("[Claude hands] his client's {} changed nothing in the {} window (ClientEcho.send)", msg.id(), Hands.menuName(menu));
            return "my client sent " + sent + ", and the window shows nothing new from it: the mod's server didn't list it. A list a client fills shows only what the mod lets you have there: what you have taught it (a slot of kind learn, lock or consume teaches it a thing: put one in first), what it holds, what you can pay for";
        }
        return "my client sent " + sent;
    }
    /** A click in the pack's quest book (Quests): that mod's message of that name with those values, and what came back at once. It may hand out what the pack sets for a quest, by a command of the pack's too: whether it's his yet, its server judges. Never one its server does only for an operator. */
    static List<CustomPacketPayload> tell(ClaudeEntity g, String mod, String name, Object... values) {
        List<Message> all = messages(mod); String why = all == null ? "its mod is still being read" : "its mod has none"; if (all != null) for (Message m : all) for (Shape s : m.shapes()) if (m.id().getPath().matches(name) && s.types().length == values.length) try {
            if (!m.told().handled() || !m.told().operator().isEmpty()) { why = "it isn't a player's to send"; continue; } var p = wire(m.reg(), (CustomPacketPayload) s.make().newInstance(values), (ServerLevel) g.level());
            ClaudeMod.LOGGER.info("[Claude hands] in the quest book his client sends {} {} (ClientEcho.tell)", m.id(), List.of(values)); listen(g); NetworkRegistry.handleModdedPayload(g.connection, new ServerboundCustomPayloadPacket(p)); return back.get(g.getUUID());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { why = "" + e; ClaudeMod.LOGGER.warn("[Claude hands] {} broke (ClientEcho.tell)", m.id(), e); } finally { listening = null; }
        ClaudeMod.LOGGER.info("[Claude hands] his client can't send {} of {}: {} (ClientEcho.tell)", name, mod, why); return List.of();
    }
    /** The game's line over his hotbar, when it came this very tick. */
    private static String bar(ClaudeEntity g) { return g.overlayTick == g.tickCount && g.overlayLine != null ? g.overlayLine : ""; }
    private static List<String> slots(ClaudeEntity g, AbstractContainerMenu menu) { List<String> out = new ArrayList<>(); if (menu != null) for (var sl : menu.slots) if (sl.container != g.getInventory()) out.add(Hands.stack(sl.getItem())); return out; }
    private static net.minecraft.nbt.CompoundTag data(ServerLevel level, BlockPos p) { var be = p == null ? null : level.getBlockEntity(p); return be == null ? null : be.saveWithoutMetadata(level.registryAccess()); }
    /** Written down and read back as on its way to a server: what its own code won't write he doesn't send, and the server gets things of its own, never the ones in his window. */
    @SuppressWarnings("unchecked")
    private static CustomPacketPayload wire(PayloadRegistration<?> reg, CustomPacketPayload m, ServerLevel level) {
        var codec = (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CustomPacketPayload>) (Object) reg.codec();
        var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
        try { try { codec.encode(buf, m); } catch (ClassCastException e) { buf.clear(); var own = bytes(level.registryAccess(), null); codec(m.getClass()).encode(own, m); buf.writeByteArray(io.netty.buffer.ByteBufUtil.getBytes(own)); } return codec.decode(buf); } finally { buf.release(); } // (a library that sends every message as nothing but its bytes)
    }
    private static net.minecraft.network.RegistryFriendlyByteBuf bytes(net.minecraft.core.RegistryAccess all, byte[] b) { return new net.minecraft.network.RegistryFriendlyByteBuf(b == null ? io.netty.buffer.Unpooled.buffer() : io.netty.buffer.Unpooled.wrappedBuffer(b), all, net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE); }
    /** How a message of that class writes itself, kept in it. */
    @SuppressWarnings("unchecked")
    private static net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CustomPacketPayload> codec(Class<?> c) {
        for (var f : c.getDeclaredFields()) if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getGenericType() instanceof java.lang.reflect.ParameterizedType t && t.getRawType() == net.minecraft.network.codec.StreamCodec.class && t.getActualTypeArguments()[1] == c) try { f.setAccessible(true); return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CustomPacketPayload>) f.get(null); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        throw new IllegalStateException(c.getName() + " doesn't say how it's written");
    }
    /** One that came as nothing but its bytes: the message itself again, if it holds only plain things. (A mod's own thing in it may read itself with its client's code, and that no server can load.) */
    private static CustomPacketPayload open(ClaudeEntity g, CustomPacketPayload m) {
        Class<?> c = kinds.get(m.type().id()); if (c == null || c.isInstance(m) || !c.isRecord()) return m;
        for (RecordComponent r : c.getRecordComponents()) if (!r.getType().isPrimitive() && !ClientCode.game(r.getType().getName().replace('.', '/'))) return m;
        for (Object o : values(m).values()) if (o instanceof byte[] b) try { return codec(c).decode(bytes(g.registryAccess(), b)); } catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude hands] {} couldn't be unpacked: {} (ClientEcho.open)", m.type().id(), e.toString()); }
        return m;
    }
    /** What a message brought him. Still packed: what the server wrote it from, looked up by player as its own class does it. Only to be read. */
    static java.util.Collection<Object> holds(ClaudeEntity g, CustomPacketPayload m) {
        Class<?> c = kinds.get(m.type().id()); if (c == null || c.isInstance(m) || !c.isRecord()) return values(m).values(); List<Object> out = new ArrayList<>();
        for (RecordComponent r : c.getRecordComponents()) { Class<?> k = r.getType(); byte[] file = bytes(k.getName().replace('.', '/')); if (file == null) continue; var in = new org.objectweb.asm.tree.ClassNode(); new org.objectweb.asm.ClassReader(file).accept(in, org.objectweb.asm.ClassReader.SKIP_CODE);
            for (var f : in.methods) if ((f.access & org.objectweb.asm.Opcodes.ACC_STATIC) != 0 && f.desc.equals("(Lnet/minecraft/world/entity/player/Player;)L" + in.name + ";")) try { out.add(java.lang.invoke.MethodHandles.privateLookupIn(k, java.lang.invoke.MethodHandles.lookup()).findStatic(k, f.name, java.lang.invoke.MethodType.methodType(k, net.minecraft.world.entity.player.Player.class)).invoke(g)); } catch (Throwable e) { ClaudeMod.LOGGER.info("[Claude hands] what {} was written from couldn't be read: {} (ClientEcho.holds)", m.type().id(), e.toString()); } }
        return out;
    }

    private static String refuse(Message m, String why) {
        ClaudeMod.LOGGER.info("[Claude hands] his client won't send {}: {} (ClientEcho.send)", m.id(), why);
        return "failed: my client can't send " + m.id() + ": " + why;
    }
}
