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
 * <li>send ("gui send &lt;message&gt; &lt;values&gt;"): one of the window's mod's own registered messages (NeoForge's registry, the
 *     mod's own record), filled field by field only from what his client knows: a thing it was told of, a count it was shown
 *     or 1, a number it was sent or a small one (a slot, a page), a word typed. Anything else is refused and said, never made
 *     up. The mod's own server handler then decides, as it does for any client. Each one sent is logged.</li>
 * </ul>
 * Nothing here names a mod: the window's own namespace picks the messages (the user 12-12: "the project e ones should be
 * handled"; Day to Day's limits: only what that mod's client would send, from data a real client has, logged, refused when he
 * has nothing to fill it with; stages 2141, 2142).
 */
public final class ClientEcho {
    private ClientEcho() {}

    /** What his client was told, per mod (namespace): things (with the most of each it was shown) and numbers. */
    static final class Heard { final Map<Item, Integer> things = new HashMap<>(); final Set<Long> numbers = new HashSet<>(); }
    private static final Map<UUID, Map<String, Heard>> heard = new HashMap<>();
    private static final Map<String, Long> saidHeard = new HashMap<>();
    /** The last message his client sent, as its log line says it. */
    public static String lastSent = "";

    /** A test's clean slate (a client that was never told anything). */
    public static void reset(ClaudeEntity g) { heard.remove(g.getUUID()); lastSent = ""; }

    /** A mod's message the server sent him: what it tells his client (FakeGameListener.send). */
    public static void heard(ServerPlayer p, CustomPacketPayload payload) {
        if (!(p instanceof ClaudeEntity g)) return;
        ResourceLocation id = payload.type().id(); if (id.getNamespace().equals("minecraft") || id.getNamespace().equals("neoforge")) return;
        Heard h = heard.computeIfAbsent(g.getUUID(), k -> new HashMap<>()).computeIfAbsent(id.getNamespace(), k -> new Heard());
        int[] budget = {100_000}; int before = h.things.size();
        try { read(payload, h, 0, budget, new IdentityHashMap<>()); } catch (RuntimeException e) { ClaudeMod.LOGGER.info("[Claude hands] his client couldn't read {}: {} (ClientEcho.heard)", id, e.toString()); return; }
        long now = System.currentTimeMillis(); Long last = saidHeard.get(g.getUUID() + " " + id);
        if (last == null || now - last > 60_000) { saidHeard.put(g.getUUID() + " " + id, now);
            ClaudeMod.LOGGER.info("[Claude hands] his client heard {}: {} thing(s) of that mod known now ({} new) (ClientEcho.heard)", id, h.things.size(), h.things.size() - before); }
    }

    /** The things and numbers in a message, through its records, lists, maps and holders (a few levels down). */
    private static void read(Object o, Heard h, int depth, int[] budget, IdentityHashMap<Object, Boolean> seen) {
        if (o == null || budget[0]-- <= 0 || depth > 5) return;
        if (o instanceof ItemStack st) { if (!st.isEmpty()) h.things.merge(st.getItem(), st.getCount(), Math::max); return; }
        if (o instanceof Item i) { h.things.putIfAbsent(i, 1); return; }
        if (o instanceof ItemLike il && il.asItem() != net.minecraft.world.item.Items.AIR) { h.things.putIfAbsent(il.asItem(), 1); return; }
        if (o instanceof Holder<?> hd) { if (hd.isBound()) read(hd.value(), h, depth + 1, budget, seen); return; }
        if (o instanceof Integer || o instanceof Long || o instanceof Short) { if (h.numbers.size() < 200_000) h.numbers.add(((Number) o).longValue()); return; }
        if (o instanceof ResourceLocation rl) { if (BuiltInRegistries.ITEM.containsKey(rl)) h.things.putIfAbsent(BuiltInRegistries.ITEM.get(rl), 1); return; }
        if (o instanceof CharSequence || o instanceof Number || o instanceof Boolean || o instanceof Enum<?>) return;
        if (seen.put(o, Boolean.TRUE) != null) return;
        if (o instanceof Iterable<?> it) { for (Object e : it) { if (budget[0] <= 0) return; read(e, h, depth + 1, budget, seen); } return; }
        if (o instanceof Map<?, ?> m) { for (var e : m.entrySet()) { if (budget[0] <= 0) return; read(e.getKey(), h, depth + 1, budget, seen); read(e.getValue(), h, depth + 1, budget, seen); } return; }
        if (o instanceof java.util.Optional<?> op) { op.ifPresent(v -> read(v, h, depth + 1, budget, seen)); return; }
        if (o.getClass().isArray()) { int n = java.lang.reflect.Array.getLength(o); for (int i = 0; i < n && budget[0] > 0; i++) read(java.lang.reflect.Array.get(o, i), h, depth + 1, budget, seen); return; }
        if (o instanceof net.minecraft.world.level.Level || o instanceof net.minecraft.world.entity.Entity || o instanceof net.minecraft.server.MinecraftServer || o instanceof net.minecraft.core.Registry<?>) return; // (the world itself: no list a window shows)
        if (o.getClass().isRecord()) { for (RecordComponent rc : o.getClass().getRecordComponents()) {
            try { read(rc.getAccessor().invoke(o), h, depth + 1, budget, seen); } catch (ReflectiveOperationException | RuntimeException ignored) {} } return; } // (an accessor that won't answer: that field reads as nothing)
        for (Class<?> c = o.getClass(); c != null && !c.getName().startsWith("java.") && !c.getName().startsWith("jdk."); c = c.getSuperclass()) // a plain class's own fields (a mod's item info: the thing it names, held in a private field)
            for (var fl : c.getDeclaredFields()) { if (java.lang.reflect.Modifier.isStatic(fl.getModifiers()) || fl.getType().isPrimitive()) continue; // (its things only: a plain class's own numbers are often caches, never sent)
                try { fl.setAccessible(true); read(fl.get(o), h, depth + 1, budget, seen); } catch (ReflectiveOperationException | RuntimeException ignored) {} }
    }

    /** A mod's registered message his client could send: its id, its record and its fields. */
    record Message(ResourceLocation id, Class<?> type, RecordComponent[] fields) {
        String show() { List<String> f = new ArrayList<>(); for (RecordComponent rc : fields) f.add(rc.getName() + " " + kind(rc.getType())); return id + "(" + String.join(", ", f) + ")"; }
    }
    private static final Map<String, List<Message>> byMod = new HashMap<>();

    /** The window's own mod (its menu type's namespace); null for vanilla's windows. */
    static String modOf(AbstractContainerMenu menu) {
        try { ResourceLocation k = BuiltInRegistries.MENU.getKey(menu.getType()); return k == null || k.getNamespace().equals("minecraft") ? null : k.getNamespace(); }
        catch (UnsupportedOperationException e) { return null; } // (a menu with no type: none of a mod's)
    }

    /** The messages that mod registered for a client to send in play, whose record his client can fill: from NeoForge's own registry and the mod's own classes. */
    @SuppressWarnings("unchecked")
    static List<Message> messages(String mod) {
        return byMod.computeIfAbsent(mod, m -> {
            List<Message> out = new ArrayList<>();
            try {
                var f = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS"); f.setAccessible(true);
                Map<ResourceLocation, PayloadRegistration<?>> play = ((Map<ConnectionProtocol, Map<ResourceLocation, PayloadRegistration<?>>>) f.get(null)).getOrDefault(ConnectionProtocol.PLAY, Map.of());
                Map<ResourceLocation, Class<?>> classes = payloadClasses(m);
                for (var e : play.entrySet()) {
                    if (!e.getKey().getNamespace().equals(m) || !e.getValue().matchesFlow(PacketFlow.SERVERBOUND)) continue;
                    Class<?> c = classes.get(e.getKey()); if (c == null || !c.isRecord()) continue;
                    out.add(new Message(e.getKey(), c, c.getRecordComponents()));
                }
            } catch (ReflectiveOperationException | RuntimeException ex) { ClaudeMod.LOGGER.info("[Claude hands] the messages of {} couldn't be read: {} (ClientEcho.messages)", m, ex.toString()); }
            out.sort(java.util.Comparator.comparing(x -> x.id().toString()));
            ClaudeMod.LOGGER.info("[Claude hands] {} message(s) a client can send {}: {} (ClientEcho.messages)", out.size(), m, out.stream().map(Message::show).toList());
            return out;
        });
    }

    /** The mod's own message classes by their type's id: its classes that are messages (from the scan the loader keeps of every mod file), each with its static type. A namespace with no mod file of that id (messages registered under another name): every mod file's. */
    private static Map<ResourceLocation, Class<?>> payloadClasses(String mod) {
        var file = net.neoforged.fml.ModList.get().getModFileById(mod);
        Map<ResourceLocation, Class<?>> out = file == null ? new HashMap<>() : payloadClasses(List.of(file.getFile().getScanResult()));
        if (out.keySet().stream().noneMatch(id -> id.getNamespace().equals(mod))) out = payloadClasses(net.neoforged.fml.ModList.get().getAllScanData());
        return out;
    }
    private static Map<ResourceLocation, Class<?>> payloadClasses(List<net.neoforged.neoforgespi.language.ModFileScanData> scans) {
        Map<ResourceLocation, Class<?>> out = new HashMap<>();
        org.objectweb.asm.Type want = org.objectweb.asm.Type.getType(CustomPacketPayload.class);
        Set<org.objectweb.asm.Type> msgs = new HashSet<>(Set.of(want)); boolean grew = true; // a message type and whatever extends it (a mod's own message interface, a base record), followed through the scan without loading anything
        while (grew) { grew = false; for (var scan : scans) for (var cd : scan.getClasses()) if (!msgs.contains(cd.clazz()) && (msgs.contains(cd.parent()) || cd.interfaces().stream().anyMatch(msgs::contains))) grew |= msgs.add(cd.clazz()); }
        for (var scan : scans) for (var cd : scan.getClasses()) {
            if (!msgs.contains(cd.clazz())) continue;
            try { Class<?> c = Class.forName(cd.clazz().getClassName(), true, ClaudeMod.class.getClassLoader());
                for (var fl : c.getDeclaredFields()) if (java.lang.reflect.Modifier.isStatic(fl.getModifiers()) && CustomPacketPayload.Type.class.isAssignableFrom(fl.getType())) { fl.setAccessible(true); var t = (CustomPacketPayload.Type<?>) fl.get(null); if (t != null) out.put(t.id(), c); }
            } catch (ReflectiveOperationException | LinkageError ignored) {} // (a class that won't load here: not one his client sends)
        }
        return out;
    }

    /** For the window's description: the messages his client can send for it, when its mod registered any. */
    public static String line(ClaudeEntity g, AbstractContainerMenu menu) {
        String mod = modOf(menu); if (mod == null) return "";
        List<Message> ms = messages(mod); if (ms.isEmpty()) return "";
        List<String> shown = new ArrayList<>(); for (int i = 0; i < ms.size() && i < 8; i++) shown.add(ms.get(i).show());
        return ". Messages your client can send for it (the mod's own; gui send <message> <values in order>, filled only from what your client was told): " + String.join("; ", shown) + (ms.size() > 8 ? "; and " + (ms.size() - 8) + " more" : "");
    }

    private static String kind(Class<?> t) {
        if (t == int.class || t == Integer.class || t == short.class || t == Short.class || t == byte.class || t == Byte.class) return "int";
        if (t == long.class || t == Long.class) return "long"; if (t == boolean.class || t == Boolean.class) return "true/false";
        if (t == String.class) return "text"; if (ItemStack.class.isAssignableFrom(t)) return "[count] item"; if (Item.class.isAssignableFrom(t)) return "item";
        if (t.isEnum()) { List<String> v = new ArrayList<>(); for (Object e : t.getEnumConstants()) v.add(((Enum<?>) e).name().toLowerCase()); return String.join("|", v); }
        return t.getSimpleName() + " (not one his client fills)";
    }

    /** gui send &lt;message&gt; &lt;values&gt;: the window's mod's message, filled from what his client knows, handed to the mod's own server handler. */
    static String send(ClaudeEntity g, AbstractContainerMenu menu, String[] w) {
        String mod = modOf(menu);
        if (mod == null) return "failed: this window is the game's own; its client sends nothing of a mod's";
        if (w.length < 2) return "failed: gui send <message> <values>: " + line(g, menu);
        String name = w[1].contains(":") ? w[1] : mod + ":" + w[1];
        Message msg = null; for (Message m : messages(mod)) if (m.id().toString().equals(name)) msg = m;
        if (msg == null) { ClaudeMod.LOGGER.info("[Claude hands] his client won't send {}: {} registered no such message a client sends (ClientEcho.send)", name, mod); return "failed: " + mod + " registered no message " + name + " a client sends (the window lists the ones it did)"; }
        Heard h = heard.getOrDefault(g.getUUID(), Map.of()).getOrDefault(mod, new Heard());
        Map<Item, Integer> shown = new HashMap<>(h.things); // what his client was told: the mod's messages, the window's slots, his own pack
        for (var sl : menu.slots) if (!sl.getItem().isEmpty()) shown.merge(sl.getItem().getItem(), sl.getItem().getCount(), Math::max);
        Object[] args = new Object[msg.fields().length]; List<String> said = new ArrayList<>(); int k = 2;
        for (int i = 0; i < msg.fields().length; i++) {
            RecordComponent rc = msg.fields()[i]; Class<?> t = rc.getType(); String field = rc.getName();
            if (k >= w.length) return refuse(g, msg, "no value given for its " + field + " (" + kind(t) + ")");
            String v = w[k++];
            try {
                if (ItemStack.class.isAssignableFrom(t) || Item.class.isAssignableFrom(t)) {
                    int count = 1; if (v.matches("\\d+") && ItemStack.class.isAssignableFrom(t)) { count = Integer.parseInt(v); if (k >= w.length) return refuse(g, msg, "a count and no thing for its " + field); v = w[k++]; }
                    Item item = Knowledge.item(v); if (item == null) return refuse(g, msg, "no item called '" + v + "' in this game");
                    Integer most = shown.get(item);
                    if (most == null) return refuse(g, msg, "my client was never told of " + Knowledge.id(item) + " (not in anything " + mod + " sent it, not in this window, not in my pack): a client couldn't show it, so it can't send it");
                    if (count != 1 && count > most) return refuse(g, msg, "a count of " + count + " " + Knowledge.id(item) + ": my client was shown " + most + " at most (1, or what it was shown, is what a client sends)");
                    args[i] = Item.class.isAssignableFrom(t) ? item : new ItemStack(item, count); said.add(field + "=" + (Item.class.isAssignableFrom(t) ? "" : count + " ") + Knowledge.id(item));
                } else if (t == int.class || t == Integer.class || t == short.class || t == Short.class || t == byte.class || t == Byte.class) {
                    long n = Long.parseLong(v); int small = Math.max(menu.slots.size(), 64);
                    if ((n < 0 || n >= small) && !h.numbers.contains(n)) return refuse(g, msg, "its " + field + " " + n + ": not a slot or count of this window (0-" + (small - 1) + ") nor a number " + mod + " sent my client");
                    args[i] = t == short.class || t == Short.class ? (Object) (short) n : t == byte.class || t == Byte.class ? (Object) (byte) n : (Object) (int) n; said.add(field + "=" + n);
                } else if (t == long.class || t == Long.class) {
                    long n = Long.parseLong(v); if ((n < 0 || n >= 64) && !h.numbers.contains(n)) return refuse(g, msg, "its " + field + " " + n + ": no number " + mod + " sent my client (an amount or id a client didn't get is made up)");
                    args[i] = n; said.add(field + "=" + n);
                } else if (t == boolean.class || t == Boolean.class) { if (!v.equals("true") && !v.equals("false")) return refuse(g, msg, "its " + field + " takes true or false, not " + v); args[i] = Boolean.parseBoolean(v); said.add(field + "=" + v);
                } else if (t == String.class) { if (v.length() > 64) return refuse(g, msg, "its " + field + ": typed text up to 64 letters"); args[i] = v.replace('_', ' '); said.add(field + "=\"" + args[i] + "\"");
                } else if (t.isEnum()) { Object pick = null; for (Object e : t.getEnumConstants()) if (((Enum<?>) e).name().equalsIgnoreCase(v)) pick = e; if (pick == null) return refuse(g, msg, "its " + field + " is one of " + kind(t) + ", not " + v); args[i] = pick; said.add(field + "=" + v);
                } else return refuse(g, msg, "its " + field + " is a " + t.getSimpleName() + ", which my client has nothing to fill from");
            } catch (NumberFormatException e) { return refuse(g, msg, "its " + field + " takes a number, not " + v); }
        }
        if (k < w.length) return refuse(g, msg, "more values than its " + msg.fields().length + " field(s)");
        CustomPacketPayload payload;
        try { Constructor<?> c = msg.type().getDeclaredConstructor(java.util.Arrays.stream(msg.fields()).map(RecordComponent::getType).toArray(Class[]::new)); c.setAccessible(true); payload = (CustomPacketPayload) c.newInstance(args); }
        catch (ReflectiveOperationException | RuntimeException e) { return refuse(g, msg, "its record wouldn't take those values: " + e); }
        var conn = g.connection.getConnection();
        if (net.neoforged.neoforge.network.registration.ChannelAttributes.getPayloadSetup(conn) == null) NetworkRegistry.configureMockConnection(conn); // (his client's channels: every mod's, as a client with those mods has)
        lastSent = msg.id() + " (" + String.join(", ", said) + ") for the " + Hands.menuName(menu) + " window"; // (what the log line says, for a stage to read)
        ClaudeMod.LOGGER.info("[Claude hands] his client sends {} (ClientEcho.send)", lastSent);
        List<String> before = new ArrayList<>(); for (var sl : menu.slots) if (sl.container != g.getInventory()) before.add(Hands.stack(sl.getItem()));
        NetworkRegistry.handleModdedPayload(g.connection, new ServerboundCustomPayloadPacket(payload));
        List<String> after = new ArrayList<>(); for (var sl : menu.slots) if (sl.container != g.getInventory()) after.add(Hands.stack(sl.getItem()));
        if (before.equals(after)) { // (the mod's server took it and showed nothing: said, with what such a list shows, or his planner asks again and again: request 114 by chat, 12-12)
            ClaudeMod.LOGGER.info("[Claude hands] his client's {} changed nothing in the {} window (ClientEcho.send)", msg.id(), Hands.menuName(menu));
            return "my client sent " + msg.id() + " (" + String.join(", ", said) + "), and the window shows nothing new from it: the mod's server didn't list it. A list a client fills shows only what the mod lets you have there: what you have taught it (a slot of kind learn, lock or consume teaches it a thing: put one in first), what it holds, what you can pay for";
        }
        return "my client sent " + msg.id() + " (" + String.join(", ", said) + ")";
    }

    private static String refuse(ClaudeEntity g, Message m, String why) {
        ClaudeMod.LOGGER.info("[Claude hands] his client won't send {}: {} (ClientEcho.send)", m.id(), why);
        return "failed: my client can't send " + m.id() + ": " + why;
    }
}
