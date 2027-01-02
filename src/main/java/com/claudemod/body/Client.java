package com.claudemod.body;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.function.BooleanSupplier;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Paper.Fn;
import com.claudemod.body.Paper.Thing;
import com.claudemod.body.Paper.Unknown;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/**
 * His game's client, as far as he needs one: the screens. It keeps what the server sent him, runs the mods' own client code on it (Paper) and so has the screen a player would see, with everything on it; a press runs what the button
 * runs, and what that sends goes to the server as his. Nothing names a mod. What the code changes is his client's own: the server's things are read here, never written.
 */
final class Client implements Paper.World {
    private static final Map<UUID, Client> ALL = new HashMap<>();
    static Client of(ServerPlayer p) { Client c = ALL.computeIfAbsent(p.getUUID(), k -> new Client()); if (c.p != p) { c.p = p; c.screen = null; c.menu = null; } return c; }
    /** Stands in a text for what nobody here knows. */
    static final String DARK = "\uE0FF";

    ServerPlayer p; /** The sign that's open for him to write on, and which side of it. */ BlockPos sign; boolean face; Paper paper = new Paper(this); private Object home; private final Map<Object, Paper> papers = new HashMap<>(); Thing screen; AbstractContainerMenu menu; private BlockPos at; /** His window from a click on a block, and that block. */ AbstractContainerMenu boxed; BlockPos box; /** What he had on him as it opened. */ Map<net.minecraft.world.item.Item, Integer> had = Map.of(); /** The window he looks into, what lay in each slot when he last heard or read of it, and a second ago (Window.watch); the line on it, and when each thing last came or went. */ AbstractContainerMenu laid; List<ItemStack> lay, last; String moved = ""; final Map<String, Integer> moves = new HashMap<>();
    private final Thing mc = new Thing("net/minecraft/client/Minecraft"), link = new Thing("net/minecraft/client/multiplayer/ClientPacketListener"), hands = new Thing("net/minecraft/client/multiplayer/MultiPlayerGameMode"), font = new Thing("net/minecraft/client/gui/Font");
    /** Held or pressed while the code runs. */
    private boolean shift, took; private String key; private int phase; /** His own pack is open before him. */ boolean pack; private final Set<Thing> clicked = Collections.newSetFromMap(new IdentityHashMap<>());
    /** What the code did that reaches the server, in its order: done when it's through, as a message is. */
    /** What can be clicked in his chat, the newest first. */
    final java.util.ArrayDeque<Hud.Link> links = new java.util.ArrayDeque<>();
    private final java.util.ArrayDeque<BooleanSupplier> out = new java.util.ArrayDeque<>(); private boolean byServer; final List<String> sent = some(), told = some(); /** The game wrote him something with that very click, not only around then. */ boolean answered; /** Why the last window he had open is gone without his word; "": it isn't. */ String shut = ""; static final String KEY = "your body shut the window that was open: it needed your hands or feet", HANGS = "your body shut the window that was open: it takes a key to hang on where you are";
    private final Map<Object, Object> copies = new IdentityHashMap<>(); private final Set<Object> aged = Collections.newSetFromMap(new IdentityHashMap<>()), his = Collections.newSetFromMap(new com.google.common.collect.MapMaker().weakKeys().makeMap()); private final Set<Object> lent = Collections.newSetFromMap(new com.google.common.collect.MapMaker().weakKeys().makeMap());
    final Map<MenuType<?>, Fn> windows = new HashMap<>(); private final Set<Object> asked = new HashSet<>(); private final Set<String> dull = new HashSet<>(); private List<Word> texts = new ArrayList<>(); private final java.util.ArrayDeque<int[]> frames = new java.util.ArrayDeque<>(); /** What the screen last drew itself, and where: a click goes there. */ List<Word> places = List.of();

    // ------------------------------------------------------------------ what the server sends him

    /** A mod's message that came: the newest of each kind, till a screen needs it. */
    private static final class Heard { final CustomPacketPayload what; final AbstractContainerMenu in; final int nth; boolean run; Heard(CustomPacketPayload what, AbstractContainerMenu in, int nth) { this.what = what; this.in = in; this.nth = nth; } }
    private final Map<String, Heard> heard = new LinkedHashMap<>(); /** How many of them came. */ int came; Component title;
    static void heard(ServerPlayer p, CustomPacketPayload m) {
        if (m instanceof net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload o) of(p).title = o.name(); String cls = Type.getInternalName(m.getClass()); if (Mods.game(cls)) return; Client c = of(p); c.heard.remove(cls); c.heard.put(cls, new Heard(m, p.containerMenu, ++c.came)); if (Body.on()) Mods.of(cls); // (its code is read from now on, not at his first click)
    }
    /** Runs what his client does with the messages that came since. false: a mod's code is still being read. What came once a window was open waits till that is on his screen too. */
    boolean listen() {
        AbstractContainerMenu not = p.containerMenu == p.inventoryMenu || p.containerMenu == menu ? null : p.containerMenu; long end = end(); if (!turn(end)) return false; List<Runnable> all = new ArrayList<>(); boolean read = true;
        for (var e : heard.entrySet()) { Heard h = e.getValue(); if (h.run || not != null && h.in == not) continue; var code = Mods.of(e.getKey()); if (code == null) { read = false; break; } all.add(() -> hear(e.getKey(), h, code)); }
        return (all.isEmpty() || slice(end, () -> all.forEach(Runnable::run))) && read;
    }
    /** For an answer, till he clicks again. What nobody asks for doesn't pile up: the log has it all. */
    private static List<String> some() { return new ArrayList<>() { @Override public boolean add(String s) { return size() < 300 && super.add(s); } }; }
    /** From here on it's for the answer to his next click or window. */
    void fresh() { sent.clear(); told.clear(); drew = ""; before = came; looks = false; to = screen == null ? null : Mods.file(screen.cls); } /** A mod's own code set his speed since: a thing to hold on to answers the click with that alone. */ String drew = ""; /** How many messages had come by then. */ private int before;
    /** His own click sets it off. What his game does by itself (starting up, at a step, with what came before he clicked) is the log's alone. */
    private boolean clicked() { return !aloof.get() && !paper.starting; }
    /** What runs now isn't of his click's making. By the thread: one may be half way through that while the other runs his click. */ private final ThreadLocal<Boolean> aloof = ThreadLocal.withInitial(() -> false);
    private void aloof(boolean on, Runnable r) { boolean was = aloof.get(); aloof.set(on); try { r.run(); } finally { aloof.set(was); } }
    private void hear(String cls, Heard h, Mods.Code code) { aloof(h.nth <= before && h.in == p.inventoryMenu, () -> hears(cls, h, code)); }
    private void hears(String cls, Heard h, Mods.Code code) {
        h.run = true; CustomPacketPayload m = copy(h.what); at(cls); start(code); boolean opens = code.opens().contains(cls);
        for (String[] by : code.hears().getOrDefault(cls, List.of())) { Paper.M f = paper.find(by[0], by[1], by[2]); if (f == null) continue; Object self = f.is(Opcodes.ACC_STATIC) ? null : by[0].equals(cls) ? m : self(by[0]);
            hearing = true; String why = run(cls + " came", 1000, () -> paper.run(f, self, given(f.m().desc, m))); hearing = false; if (opens) cant(why); } if (opens && screen == null) ClaudeMod.LOGGER.info("[Claude client] {} came, which can put a screen up: none came (window open: {}) (Client.hear)", cls, menu != null);
    }

    // ------------------------------------------------------------------ a slice at a time

    /** Half a tick of the server's: as much as he takes of one while he waits for it; and what he takes for what nobody waits for yet. */ private static final long HALF = 25_000_000, /** Of each tick after the first, for a page he's still reading. */ PAGE = 10_000_000, BIT = 5_000_000;
    /** What may be long has a thread of its own, and the server's stands still while it runs: never both at once. At its time it pauses, and goes on from there with the next turn. */
    private Thread aside; private final Semaphore go = new Semaphore(0), back = new Semaphore(0); private volatile long stop; private volatile boolean through = true; private long rested, took1, most; private int turns, pieces;
    /** One end for all he waits for in the same tick. */ private int tick = -1; private long till; private long end() { int t = p.server.getTickCount(); if (t != tick) { tick = t; till = System.nanoTime() + Body.share(p, looks ? BIT : reader == null || through ? HALF : PAGE); } return till; }
    private boolean slice(long end, Runnable r) { through = false; aside = new Thread(() -> { go.acquireUninterruptibly(); try { r.run(); } finally { through = true; back.release(); } }, "claude-client"); aside.setDaemon(true); aside.start(); return turn(end); }
    /** The levels answer one thread alone, any other hears that there is no such block and no such land: while the server's stands still that's the one that runs. The server says so too (LentMixin): what a mod's own method would have it run and wait for, runs right there. Its field stays: who shuts it down waits for that thread's end, and it saves the world. */
    private void lend(Thread to) { Body.lent = to == aside ? to : null; try { for (var l : p.server.getAllLevels()) { LEVEL.set(l, to); LAND.set(l.getChunkSource(), to); } } catch (IllegalAccessException e) { throw new IllegalStateException(e); } }
    private static final java.lang.reflect.Field LEVEL, LAND; static { try { LEVEL = Level.class.getDeclaredField("thread"); LEVEL.setAccessible(true); LAND = net.minecraft.server.level.ServerChunkCache.class.getDeclaredField("mainThread"); LAND.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }
    /** true: nothing is left of it. */
    private boolean turn(long end) {
        if (through) return true; long from = System.nanoTime(); stop = end; Thread his = Thread.currentThread(); lend(aside); go.release();
        back.acquireUninterruptibly(); lend(his); // (none of the server's own tasks in between: one that asked for land would wait for itself, for good)
        long ns = System.nanoTime() - from; took1 += ns; most = Math.max(most, ns); turns++; return through;
    }
    @Override public long pause() { long from = System.nanoTime(); if (Thread.currentThread() != aside || from < stop) return 0; back.release(); go.acquireUninterruptibly(); long ns = System.nanoTime() - from; rested += ns; return ns; }
    /** Whoever else needs his client now lets it get done first. */
    void mine() {
        if (Thread.currentThread() == aside || through) return; long from = System.nanoTime(); while (!turn(Long.MAX_VALUE)) { } long ms = (System.nanoTime() - from) / 1_000_000;
        if (ms > 50) ClaudeMod.LOGGER.info("[Claude client] what he was at is done in one go, {} ms of the server's, for {} (Client.mine)", ms, StackWalker.getInstance().walk(s -> s.skip(1).limit(4).map(StackWalker.StackFrame::getMethodName).toList()));
    }
    /** He's leaving: nobody gives that one a turn any more, so it gets done now. */ static void off(ServerPlayer p) { Client c = ALL.get(p.getUUID()); if (c != null) c.mine(); }
    /** From his joining on, what his first window or key would wait for: the start-up of the mods that ask for his keys, and their asking, once, with none of them down (a player's game lets them ask each tick); and each of the server's messages, once. One that puts something before his eyes waits till he looks. */
    private final Set<String> early = new HashSet<>(); private void ahead() {
        if (through && (menu != null || screen != null || p.containerMenu != p.inventoryMenu || !down.isEmpty())) return; long end = System.nanoTime() + BIT; if (!turn(end)) return;
        for (var e : heard.entrySet()) { String cls = e.getKey(); Heard h = e.getValue(); var code = h.run || early.contains(cls) ? null : Mods.of(cls); if (code == null) continue; early.add(cls); pieces++; slice(end, () -> { if (code.opens().contains(cls)) { at(cls); start(code); } else hear(cls, h, code); }); return; }
        for (var all : Arrays.asList(Mods.holders(), Mods.hearers())) if (all != null) for (var f : all) { var code = early.contains(f.getFileName()) ? null : Mods.of(f); if (code == null) continue; early.add(f.getFileName()); if (code.holds().isEmpty() && code.told().isEmpty()) continue; pieces++; slice(end, () -> aloof(true, () -> { at((code.holds().isEmpty() ? code.told().values().iterator().next() : code.holds()).get(0)[0]); start(code); key = null; phase = 1; held(code); })); return; }
        for (var f : Mods.edged()) if (!stood.containsKey(f) && Mods.of(f) != null) { pieces++; slice(end, () -> edge(f)); return; }
        if (Mods.tips() != null) for (var f : Mods.tips()) { var code = started.contains(f) ? null : Mods.of(f); if (code == null || code.tips().isEmpty()) continue; pieces++; slice(end, () -> aloof(true, () -> { at(code.tips().get(0)[0]); start(code); })); return; }
        while (!out.isEmpty() && out.peek().getAsBoolean()) out.poll(); // (what those answered the server goes out now, as a player's does)
        if (pieces > 0 && took1 > HALF) ClaudeMod.LOGGER.info("[Claude client] ahead of his first window or key: {} piece(s) of the mods' own code run, {} ms of the server's in {} turn(s), {} ms the longest (Client.ahead)", pieces, took1 / 1_000_000, turns, most / 1_000_000); pieces = turns = 0; took1 = most = 0;
    }
    /** Nothing of a click can be before his eyes: no window, none of a mod's own code to run for it, and no message since that shows anything. The rest is run when a screen needs it. */
    boolean still(int since) {
        if (!out.isEmpty() || screen != null || menu != null || p.containerMenu != p.inventoryMenu) return false;
        for (var e : heard.entrySet()) if (e.getValue().nth > since && !e.getValue().run) { var code = Mods.of(e.getKey()); if (code == null || code.opens().contains(e.getKey())) return false; } return true;
    }
    /** The game's own client writing him a line: in his chat, or over his hotbar. */
    static boolean says(String owner, String name) { return owner.equals("net/minecraft/client/gui/components/ChatComponent") && name.equals("addMessage") || owner.equals("net/minecraft/client/gui/Gui") && name.equals("setOverlayMessage"); }
    /** The message as it left the wire: his own, not the server's object. */
    private CustomPacketPayload copy(CustomPacketPayload x) {
        CustomPacketPayload m = x;
        try { if (reg(m.type().id()) != null) m = wire(buf -> { net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC.encode(buf, new net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket(x)); return net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC.decode(buf).payload(); }); } catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude client] {} couldn't be written down and read back: {} (Client.copy)", m.type().id(), e.toString()); return m; }
        // shortcut: written down when it's first needed, not when it was sent, so a value may be a moment newer than a player's; write it at once if that ever matters
        own(m); for (var f : m.getClass().getDeclaredFields()) if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive()) try { f.setAccessible(true); Object v = f.get(m); if (v != null && !Mods.game(Type.getInternalName(v.getClass())) && !(v instanceof Enum<?>) && !v.getClass().isArray()) own(v); } catch (IllegalAccessException | RuntimeException e) { /* (one that can't be read) */ }
        return m;
    }
    /** Written and read by the game's own packet code, so whatever a library hangs on that is in it. */
    private <T> T wire(java.util.function.Function<RegistryFriendlyByteBuf, T> how) { var buf = new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), p.registryAccess(), ConnectionType.NEOFORGE); try { return how.apply(buf); } finally { buf.release(); } }
    private boolean hearing; Object[] given(String desc, Object m) { Type[] t = Type.getArgumentTypes(desc); Object[] a = new Object[t.length]; for (int i = 0; i < t.length; i++) a[i] = m != null && t[i].getSort() == Type.OBJECT && t[i].getInternalName().equals(Type.getInternalName(m.getClass())) ? m : none(t[i]); return a; }

    // ------------------------------------------------------------------ the screen that's up

    /** The server shut his window (he was moved off, its block is gone): its screen goes with it, as in a player's game. */
    void gone() { if (menu == null || p.containerMenu != p.inventoryMenu) return; if (screen != null && screen.has.get("menu") == menu) screen = null; menu = null; shut = "the window that was open has shut, not by you: you came too far off, what it belongs to is gone, or it was done"; }
    private int late;
    /** Whatever waits for a mod's code says so, once a second. */
    void reading(int ticks) { if (ticks % 20 == 0 && p instanceof com.claudemod.entity.ClaudeEntity g) Body.why(g, "the mod's own code for what it puts on your screen is still being read", "a mod's code not read yet, {} ticks (Client.reading)", ticks); }
    /** The window that's open and the screen the mod draws for it; or the screen a message put up; or none. false: still reading that mod's code, for 30 s at most (4.4 is the longest it has taken). */
    private long lateFrom;
    private AbstractContainerMenu without; /* (the window he went on without its mod's code: he has waited for it, and doesn't again; stage 3113) */
    boolean sync() { if (synced()) without = null; else { boolean had = without == p.containerMenu; if (!had) { if (late == 0) lateFrom = System.nanoTime(); reading(++late); if (System.nanoTime() - lateFrom < 30_000_000_000L) return false; /* (by the clock: it's read in real time) */ ClaudeMod.LOGGER.warn("[Claude client] not read after 30 s, he goes on without: window {}, waiting {} (Client.sync)", p.containerMenu.getClass().getName(), heard.entrySet().stream().filter(e -> !e.getValue().run).map(Map.Entry::getKey).toList()); without = p.containerMenu; } String said = "the mod's own code is still being read, so what it puts up there can't be shown to you yet"; if (!sent.contains(said)) sent.add(said); } late = 0; return true; }
    private boolean synced() {
        if (!turn(end())) return false; if (screen == null) byServer = false; copies.clear(); aged.clear(); AbstractContainerMenu open = p.containerMenu == p.inventoryMenu ? null : p.containerMenu; if (open != null && pack) { pack = false; p.inventoryMenu.removed(p); } if (!listen()) return false;
        gone();
        if (open == null && screen != null && at != null && at.distSqr(p.blockPosition()) > 9) shut("walked off"); // (no player walks with a screen up)
        if (open != null && open != menu) { menu = open; screen = front = null; String cls = Type.getInternalName(open.getClass()); if (!Mods.game(cls)) { var code = Mods.of(cls); if (code == null) { menu = null; return false; } boolean done = slice(end(), () -> {
                at(cls); start(code); if (code.file() != null && asked.add(code.file())) for (String[] by : code.windows()) { Paper.M f = paper.find(by[0], by[1], by[2]); if (f != null) run("its windows", 1000, () -> paper.run(f, f.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(f.m().desc, null))); }
                Fn how = windows.get(type(open)); String made = how != null ? null : paper.line(cls).stream().map(n -> code.draws().getOrDefault(n, List.of()).stream().filter(d -> paper.node(d) != null && (paper.node(d).access & Opcodes.ACC_ABSTRACT) == 0).toList()).filter(l -> !l.isEmpty()).findFirst().filter(l -> l.size() == 1).map(l -> l.get(0)).orElse(null); // (a library registers it its own way: the one screen there is that's made from this window)
                if (made != null) run("the window", () -> show((Thing) paper.make(made, paper.node(made).methods.stream().filter(m -> m.name.equals("<init>") && Type.getArgumentTypes(m.desc).length == 3 && m.desc.endsWith("Lnet/minecraft/network/chat/Component;)V")).findFirst().orElseThrow().desc, new Object[] {open, p.getInventory(), title == null ? Component.empty() : title}, new Thing(made)))); else if (how == null) ClaudeMod.LOGGER.info("[Claude client] nothing found that draws {}: only its slots are seen (Client.sync)", cls); else run("the window", () -> { if (paper.apply(how, new Object[] {open, p.getInventory(), title == null ? Component.empty() : title}, Type.getObjectType("java/lang/Object")) instanceof Thing s) show(s); }); front = screen; }); if (!done) return false; } }
        return listen() && flush();
    }
    /** A right-click on that, as his own game runs it beside the server: some screens only come from there. with: what's told of the click; an item's own code for a click on a block is another than for one in the air. */
    void used(Object on, Object... with) {
        String cls = Type.getInternalName(on.getClass()); if (Mods.game(cls)) return; to = Mods.file(cls); boolean[] all = ate;
        out.add(() -> { if (Mods.of(cls) == null) return false; var codes = new java.util.IdentityHashMap<Mods.Code, String>(); for (String n : paper.line(cls)) { var code = Mods.of(n); if (code == null) return false; codes.putIfAbsent(code, n); } /* (the click may be written in what it's made from, another mod's) */ if (all[0]) return true; boolean onto = Arrays.stream(with).anyMatch(net.minecraft.world.item.context.UseOnContext.class::isInstance); for (var code : codes.keySet()) for (String[] by : code.shows()) { at(cls); if (onto != by[2].contains("/UseOnContext;") || !paper.line(cls).contains(by[0]) || paper.find(cls, by[1], by[2]) instanceof Paper.M f && !f.in().name.equals(by[0])) continue; start(code); Paper.M f = paper.find(by[0], by[1], by[2]); Object[] a = given(by[2], null); Type[] t = Type.getArgumentTypes(by[2]);
                for (int i = 0; i < t.length; i++) if (t[i].getSort() == Type.OBJECT && paper.real(t[i].getInternalName()) instanceof Class<?> k) for (Object o : with) if (k.isInstance(o)) a[i] = o; if (f != null) run("a right-click on " + cls, () -> { using = true; Object r; try { r = paper.run(f, on, a); } finally { using = false; } all[0] |= paper.guessed.isEmpty() && paper.vague.isEmpty() && eats(r); }); } return true; });
    }
    private static boolean eats(Object r) { return switch (r) { case InteractionResult i -> i.consumesAction(); case net.minecraft.world.ItemInteractionResult i -> i.consumesAction(); case net.minecraft.world.InteractionResultHolder<?> h -> h.getResult().consumesAction(); case null, default -> false; }; }
    /** From here on it's another click. */ void another() { ate = new boolean[1]; }
    /** His own side took this click, by the mod's code for it: no player's game goes on to what's in his hand or to his other one then, whatever the server says of it. */ boolean ate() { flush(); return ate[0]; } private boolean[] ate = new boolean[1];
    private Thing front;
    /** What's up isn't the open window's own screen: that came after it and lies over it, as on a player's screen. */
    boolean over() { return screen != null && menu != null && screen != front && screen.has.get("menu") != menu; }
    static MenuType<?> type(AbstractContainerMenu m) { try { return m.getType(); } catch (UnsupportedOperationException e) { return null; } }

    private boolean was() { return screen != null; }
    /** The windows under the one he sees: a mod lays one over another, and shutting that one shows the last again. (A guide book's page over its map of entries: he pressed one and "nothing there takes a click", stage 3990) */
    private final java.util.ArrayDeque<Thing> beneath = new java.util.ArrayDeque<>();
    private void lay(Thing s) { List<Thing> low = screen == null ? List.of() : java.util.stream.Stream.concat(java.util.stream.Stream.of(screen), beneath.stream()).toList(); up(s); beneath.clear(); beneath.addAll(low); }
    private void lift(Thing s) { Thing low = screen == s ? beneath.poll() : null; if (low == null) { show(null); return; } virtual(s, "removed", "()V"); screen = low; }
    /** The top one alone, as a player's Esc does it. false: there's none under it. */
    boolean back() { if (screen == null || beneath.isEmpty()) return false; at(screen.cls); run("closing", () -> virtual(screen, "onClose", "()V")); flush(); return screen != null; }
    private void shut(String why) { for (int n = screen == null ? -1 : beneath.size(); n >= 0 && screen != null; n--) { at(screen.cls); run(why, () -> virtual(screen, "onClose", "()V")); } screen = null; beneath.clear(); }
    void show(Thing s) { if (screen != null && screen != s) virtual(screen, "removed", "()V"); beneath.clear(); up(s); }
    private void up(Thing s) {
        at(s != null ? s.cls : screen != null ? screen.cls : ""); byServer = hearing || was() && byServer; screen = s; at = p.blockPosition(); if (s == null) return; s.kids.clear();
        ClaudeMod.LOGGER.info("[Claude client] the screen {} is up (Client.show)", s.cls); reads(1, s, "init", "()V");
        List<String> line = paper.line(s.cls); String lib = line.stream().filter(this::strange).findFirst().orElse(null); if (lib == null) return; // (one built on another mod's screen: what that one calls of it is called)
        Set<String> calls = new HashSet<>(); for (String n : paper.line(lib)) if (paper.node(n) != null) for (MethodNode m : paper.node(n).methods) calls.add(m.name + Type.getArgumentTypes(m.desc).length);
        Set<String> done = new HashSet<>(); for (String n : line) { if (n.equals(lib)) break; for (MethodNode m : paper.node(n).methods) if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_ABSTRACT)) == 0 && m.desc.endsWith(")V") && calls.contains(m.name + Type.getArgumentTypes(m.desc).length) && !m.name.matches("<.*|init|added|tick|removed|dispose|resize|onClose|(render|mouse|key|char|is|get|should).*") && done.add(m.name)) try { Object[] in = given(m.desc, null); virtual(s, m.name, m.desc, in); for (Object o : in) if (o instanceof Thing t && !t.kids.isEmpty() && !s.kids.contains(t)) s.kids.add(t); } catch (Paper.Thrown e) { dull(s.cls + "." + m.name, e); } }
    }
    /** Something on the screen: what it's called, what it is, and whether it's greyed out. */
    record Spot(Thing it, String says, boolean box, boolean grey, List<Word> in) {}
    private final List<String> tips = new ArrayList<>(); private net.minecraft.world.inventory.Slot over;
    /** What each thing without words says with the mouse on it, since he last did something: to ask one is to draw the whole screen. */
    private final Map<Object, String> under = new IdentityHashMap<>(); private Object reader, page; private long hovered;
    /** What stands there now, read half a tick of the server's at a time; null: there's more to it. by: who reads, and it's read anew for each. */
    String read(Object by, java.util.function.Supplier<String> how) {
        long end = end(); if (reader == by) turn(end); else { if (!turn(end)) return null; /* (what his client is at comes first, a slice a tick: done in one go it was a tick of 1.2 s, 01-02) */ reader = by; under.clear(); hovered = 0; slice(end, () -> { try { page = how.get(); } catch (RuntimeException e) { page = e; } }); }
        if (!through) return null; reader = null; if (page instanceof RuntimeException e) throw e; return (String) page;
    }
    /** What it says while the mouse is there; "" for nothing. */
    private String hover(Object on, double x, double y) {
        String had = under.get(on); if (had != null) return had; if (hovered > 500_000_000) { if (dull.add(screen.cls + " hovered")) ClaudeMod.LOGGER.info("[Claude client] {}: half a second went into what its things say with the mouse on them, the rest go unnamed (Client.hover)", screen.cls); return ""; }
        long from = System.nanoTime() - rested; over = on instanceof net.minecraft.world.inventory.Slot k ? k : null; var was = texts; texts = new ArrayList<>(); tips.clear(); Thing s = screen; run("the mouse on " + s.cls, 100, () -> reads(2, s, "render", DRAW, pen(), (int) x, (int) y, 0f)); texts = was; frames.clear(); over = null; String all = String.join(" / ", new LinkedHashSet<>(tips)); all = all.substring(0, Math.min(all.length(), 120)); under.put(on, all); hovered += System.nanoTime() - rested - from; return all;
    }
    /** What a player reads under that thing's name with the mouse on it, line by line: the game's own lines are asked for, what the mods write there is run here. With Shift held as well where a line speaks of that key. (Main, 12-31: a pack's prices stand nowhere else, and he could read none. Stage 3985)
     *  shortcut: the loader's own event; what comes by a library's (Architectury's) stays out till a mod's words are missed. */
    List<String> under(ItemStack s) {
        mine(); more = false; long till = System.nanoTime() + 4 * HALF; var all = new java.util.LinkedHashSet<>(under(s, false, till)); if (all.removeIf(SHIFT)) { all.addAll(under(s, true, till)); all.removeIf(SHIFT); } all.remove(s.getHoverName().getString()); if (more) all.add(MORE); return List.copyOf(all);
    }
    private static final java.util.function.Predicate<String> SHIFT = java.util.regex.Pattern.compile("(?i)\\b(hold|press)\\b.*\\bshift\\b").asPredicate();
    private List<String> under(ItemStack s, boolean shifted, long till) {
        var flag = new Body.Under(shifted);
        var in = net.minecraft.world.item.Item.TooltipContext.of(p.level()); List<Component> l = new ArrayList<>(); boolean held = shift; shift = shifted; int left = 0;
        try { own(l); try { l.addAll(s.getTooltipLines(in, p, flag)); } catch (RuntimeException | LinkageError e) { // (its own words ask what only a player's game has: they're run here, behind its name. shortcut: what the game writes after them, damage and enchantments, is missing then)
                dull("the words under " + s.getItem(), e); l.add(s.getHoverName()); Object of = s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getClass() == net.minecraft.world.item.BlockItem.class ? b.getBlock() : s.getItem(); String cls = Type.getInternalName(of.getClass()); at(cls);
                if (Mods.of(cls) == null) left++; else tips(cls, () -> paper.call(Opcodes.INVOKEVIRTUAL, cls, "appendHoverText", HOVER, of, new Object[] {s.copy(), in, l, flag})); }
            for (var f : Mods.tips() == null ? Set.<IModFile>of() : Mods.tips()) { var code = Mods.of(f); if (code == null || !code.tips().isEmpty() && !started.contains(f) || System.nanoTime() > till) { left++; continue; }
                if (!code.tips().isEmpty()) for (var e : List.copyOf(heard.entrySet())) { Heard h = e.getValue(); if (!h.run && f == Mods.file(e.getKey()) && !code.opens().contains(e.getKey()) && (p.containerMenu == menu || h.in != p.containerMenu || h.in == p.inventoryMenu)) hear(e.getKey(), h, code); } // (what that mod told him since: a price moves; but nothing that puts a screen up, nor of a window he hasn't looked at)
                for (String[] by : code.tips()) { at(by[0]); Paper.M m = paper.find(by[0], by[1], by[2]); if (m != null) tips(by[0], () -> paper.run(m, m.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(by[2], new net.neoforged.neoforge.event.entity.player.ItemTooltipEvent(s.copy(), p, l, flag, in)))); } }
        } finally { shift = held; } more |= left > 0 || Mods.tips() == null; if (left > 0 || Mods.tips() == null) ClaudeMod.LOGGER.info("[Claude client] under {}: what {} of the mods write there isn't in it, their code isn't read or started up yet, or the time was up (Client.under)", s.getItem(), Mods.tips() == null ? "all" : left);
        return l.stream().map(Component::getString).map(x -> x.replaceAll("\u00a7.", "").strip()).filter(x -> !x.isEmpty() && !x.contains(DARK) && !x.matches("%\\[\\w+]%")).toList(); // (the last: one mod's sign to itself, it takes the whole box off the screen for it)
    }
    private void tips(String cls, Runnable r) { aloof(true, () -> { int was = paper.ease; paper.ease = 1; try { if (SLOW.equals(run("what stands under a thing, by " + cls, 100, r))) more = true; } finally { paper.ease = was; } }); }
    /** Not all that stands under the thing he last asked about was read in time. */ private boolean more; static final String MORE = "(the mods may write more there: not all of it was read in time, ask again in a moment)";
    private static final String HOVER = "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V";
    /** What a slot is for, as its screen says with the mouse on it. */
    String tip(net.minecraft.world.inventory.Slot s) { if (screen == null) return ""; at(screen.cls); return hover(s, left(screen, "leftPos") + at(s, "x") + 8, left(screen, "topPos") + at(s, "y") + 8); }
    /** x, y: where it's drawn; -1: not known. */
    record Word(String says, int x, int y) {}
    /** It's what lies in a slot, drawn where that slot is. */
    private boolean slotted(Word w) { return menu != null && menu.slots.stream().anyMatch(k -> Math.abs(left(screen, "leftPos") + at(k, "x") - w.x) < 2 && Math.abs(left(screen, "topPos") + at(k, "y") - w.y) < 2 && w.says.equals(Stacks.say(k.getItem()))); }
    /** Line by line, as they're read: a thing, its name and its price stand side by side. */
    private static List<String> rows(List<Word> all) {
        List<List<Word>> rows = new ArrayList<>(); for (Word w : all) { List<Word> r = w.y < 0 ? null : rows.stream().filter(x -> x.get(0).y >= 0 && Math.abs(x.get(0).y - w.y) <= 6).findFirst().orElse(null); if (r == null) rows.add(r = new ArrayList<>()); r.add(w); }
        return rows.stream().map(l -> String.join(", ", l.stream().sorted(java.util.Comparator.comparingInt(Word::x)).map(Word::says).toList())).toList();
    }
    private static final String DRAW = "(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", /** How the game's own list that scrolls has one of its lines drawn: which one it is, where it stands and how big it is come with it. */ ROW = "(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIZF)V", LINE = "net/minecraft/client/gui/components/ObjectSelectionList$Entry", /** What a line is in; no field of a mod's is called that. */ IN = "the list it's in";
    /** So many lines of it he reads at once. shortcut: a player sees what fits his window, 3 or 15 of them, and is through hundreds with a flick of the wheel; for him one notch is a page. */
    private static final int LINES = 20;
    /** The game's own list that scrolls, or a mod's built on it. */
    private boolean lists(Thing t) { List<String> of = paper.line(t.cls); String last = of.get(of.size() - 1); return last.endsWith("SelectionList") && last.startsWith("net/minecraft/client/"); }
    private boolean boxes(Thing t) { return is(t, "net/minecraft/client/gui/components/EditBox") || Paper.fits(t.cls, ".*(TextBox|EditBox|TextField|TextArea)\\w*"); }
    /** The screen ticks between two looks at it, as it does all the while in a player's game: what comes up there, comes alive or closes by itself. None of that is of his click's making. */
    private void ticks(Thing s) { at(s.cls); for (String n : List.of("tick", "containerTick")) if (screen == s && by(s, n, "()V")) aloof(true, () -> run("a tick of " + s.cls, 300, () -> reads(1, s, n, "()V"))); }
    /** One drawing of theirs. The first has its classes to read as well: one that ran out of time is begun once more. */
    private void paint(Thing t, String name) {
        int row = t.has.get(IN) instanceof Thing l && by(t, name, ROW) ? l.kids.indexOf(t) : -1;
        for (int i = 0; i < 2; i++) { texts.clear(); if (!SLOW.equals(run("drawing " + t.cls, 300, () -> { if (row < 0) reads(2, t, name, DRAW, pen(), -999, -999, 0f); else reads(2, t, name, ROW, pen(), row, 40 * row, 0, 300, 36, -999, -999, 0, 0f); }))) return; } sent.add("the mod's own drawing of this took too long, so there may be more on it than you're told: look again");
    }
    private static final String SLOW = "it took too long";
    /** His screen: a full one at a scale of 2. (At the smallest window the game allows, 427 by 240, a guide book's first entry stood off its edge: stage 3990) shortcut: what lies past the edge of a map that is drawn along with the mouse he can't get to; give him the drag when a mod needs it. */
    private static final int WIDE = 960, HIGH = 540;
    /** Draws it as his client would, and says what stands there; spots: what can be pressed or typed into. */
    List<String> draw(List<Spot> spots) {
        if (screen != null) ticks(screen); if (screen == null) return List.of(); Thing s = screen; at(s.cls); texts = new ArrayList<>(); frames.clear(); paint(s, "render"); places = texts; Set<String> more = new LinkedHashSet<>(), pressed = new HashSet<>(List.of("")); List<Spot> found = new ArrayList<>(); List<String> all = new ArrayList<>(); if (s.has.get("title") instanceof Component t && !t.getString().isBlank()) { all.add(t.getString()); pressed.add(t.getString()); }
        walk(s, found, more, Collections.newSetFromMap(new IdentityHashMap<>())); spots.addAll(found); if (clicks()) places.replaceAll(this::named); all.addAll(rows(places.stream().filter(w -> !pressed.contains(w.says) && !slotted(w) && found.stream().noneMatch(x -> !x.box && x.says.equals(w.says) && on(x.it, w))).toList())); for (Spot x : found) if (!x.box) pressed.add(x.says); for (Word w : places) pressed.add(w.says); for (String x : more) if (pressed.add(x)) all.add(x); shown = places + " " + found.stream().map(x -> x.in + " " + x.grey).toList(); return all;
    }
    /** That stands on this button. The same picture elsewhere on the screen is another thing. (A guide book's first entry had its chapter's picture, and he wasn't told of it: stage 3990) */
    private static boolean on(Thing t, Word w) { return w.x < 0 || !(t.has.get("x") instanceof Integer x) || !(t.has.get("y") instanceof Integer y) || !(t.has.get("width") instanceof Integer wide) || !(t.has.get("height") instanceof Integer high) || w.x >= x - 2 && w.x <= x + wide && w.y >= y - 2 && w.y <= y + high; }
    /** A picture he can press says what it is with the mouse on it. */
    private Word named(Word w) { if (w.x < 0 || slotted(w) || !w.says.matches("\\d+ ([a-z0-9_.-]+:)?[a-z0-9_/.-]+")) return w; String tip = hover(w, w.x + 4, w.y + 4).replaceAll("\\s+", " "); return tip.isBlank() ? w : new Word(w.says + " (" + tip + ")", w.x, w.y); }
    private void walk(Object o, List<Spot> out, Set<String> words, Set<Object> been) {
        if (!(o instanceof Thing t) || !been.add(t)) return; boolean list = lists(t); if (t != screen) { List<Word> in = List.of(); if (off(t, "visible")) return; boolean box = boxes(t), slots = false; String says = t.says.isBlank() && t.name.isBlank() ? t.cls.replaceAll(".*[/$]", "").replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase() : t.says;
                boolean said = !t.says.isBlank(); if (!list /* (its lines draw themselves, below) */ && (by(t, "renderWidget", DRAW) || by(t, "render", DRAW) || by(t, "render", ROW))) { var was = texts; texts = new ArrayList<>(); paint(t, by(t, "renderWidget", DRAW) ? "renderWidget" : "render"); in = texts; slots = !in.isEmpty() && in.stream().allMatch(this::slotted); String own = in.stream().filter(w -> !slotted(w)).map(Word::says).distinct().collect(java.util.stream.Collectors.joining(" ")); texts = was; if (!own.isBlank()) { says = own; said = true; } }
                if (!said && !slots && (box || presses(t))) { String tip = t.has.get("tooltip") instanceof Thing k && !k.says.isBlank() ? k.says : t.has.get("x") instanceof Integer ? hover(t, mid(t, "x", "width"), mid(t, "y", "height")) : ""; if (!tip.isBlank()) says = tip; } // (no words on it: a player holds the mouse there to see what it is)
                if (t.has.get(IN) instanceof Thing l && l.has.get("selected") == t) says += " (picked)"; // (it's lit up)
                if (slots) { /* (told with the slots) */ } else if (box || presses(t)) out.add(new Spot(t, says.isBlank() ? t.name : says, box, off(t, "active"), in)); else if (said && !t.cls.endsWith("Tooltip")) words.add(says); }
        List<Object> kids = new ArrayList<>(t.kids); if (t != screen && by(t, "children", "()Ljava/util/List;")) run("what's in " + t.cls, 1000, () -> { if (virtual(t, "children", "()Ljava/util/List;") instanceof Collection<?> l) kids.addAll(l); }); // (a row of a list keeps its own)
        int n = kids.size(), from = !list ? 0 : Math.min((int) num(t.has.get("scrollAmount")), Math.max(0, n - 1) / LINES * LINES), to = !list ? n : Math.min(n, from + LINES); if (to - from < n) words.add("lines " + (from + 1) + " to " + to + " of " + n);
        int at = out.size(); for (Object k : kids.subList(from, to)) { if (list && k instanceof Thing x) x.has.put(IN, t); walk(k, out, words, been); } String theirs = out.stream().skip(at).map(Spot::says).collect(java.util.stream.Collectors.joining(" ")); if (at > 0 && out.get(at - 1).it == t && theirs.contains(out.get(at - 1).says)) out.remove(at - 1); // (what it shows is what they show: they are what takes the click)
    }
    private static boolean off(Thing t, String what) { return t.has.get(what) instanceof Integer i && i == 0; }
    private boolean by(Thing t, String name, String desc) { return paper.find(t.cls, name, desc) != null; }
    private boolean presses(Thing t) { return !t.clicks.isEmpty() || by(t, "onPress", "()V") || by(t, "onClick", "(DD)V") || by(t, "mouseClicked", "(DDI)Z") || is(t, LINE); }

    /** The keys go to what he typed in or pressed last, as after any click; the one before hears that it's over. */
    private Thing focus; private void focus(Thing to) { Thing was = focus; focus = to; run("the keys on " + to.says, 1000, () -> { if (was != null && was != to) virtual(was, "setFocused", "(Z)V", 0); virtual(to, "setFocused", "(Z)V", 1); }); }
    /** Its click, as the game makes it. on: what he named of it, where it has several lines. */
    boolean press(Spot s, String on, boolean shifted, int button) {
        Thing t = s.it; Word line = s.in.size() < 2 && t.has.get("x") instanceof Integer ? null : s.in.stream().filter(w -> Window.flat(w.says).contains(Window.flat(on))).findFirst().orElse(s.in.isEmpty() ? null : s.in.get(0)); double x = line == null ? mid(t, "x", "width") : line.x + 1d, y = line == null ? mid(t, "y", "height") : line.y + 1d; if (button != 0 && !by(t, "mouseClicked", "(DDI)Z")) return false; focus(t); hand("pressing " + s.says, shifted, () -> {
            if (button != 0) return virtual(t, "mouseClicked", "(DDI)Z", x, y, button); if (!t.clicks.isEmpty()) for (Fn f : List.copyOf(t.clicks.values())) { Type[] in = f.as.getArgumentTypes(); Object[] a = new Object[in.length]; for (int i = 0; i < a.length; i++) a[i] = in[i].getSort() >= Type.ARRAY ? t : in[i].getSort() == Type.DOUBLE ? (Object) 0d : in[i].getSort() == Type.FLOAT ? (Object) 0f : (Object) 0; paper.apply(f, a, Type.VOID_TYPE); }
            else if (by(t, "onPress", "()V")) virtual(t, "onPress", "()V"); else if (by(t, "onClick", "(DD)V")) virtual(t, "onClick", "(DD)V", x, y); else { Object did = virtual(t, "mouseClicked", "(DDI)Z", x, y, 0); if (!(t.has.get(IN) instanceof Thing l)) return did; if (whole(did) == 1) virtual(l, "setSelected", "(Lnet/minecraft/client/gui/components/AbstractSelectionList$Entry;)V", t); return l.has.get("selected") == t ? 1 : did; /* (some pick themselves and say they took nothing) */ } return 1; });
        return true;
    }
    /** Why nothing came of the last press or click, as far as that can be told here; "": something did. */
    String idle = "";
    /** What a press or a click sets off, all the way to the server. click: 1, it was taken. */
    private void hand(String what, boolean shifted, java.util.function.Supplier<Object> click) {
        int had = sent.size() + told.size(); Thing up = screen; boolean[] took = {false}; shift = shifted; run(what, () -> took[0] = whole(click.get()) == 1); shift = false; String asks = paper.guessed.stream().map(s -> s.substring(s.lastIndexOf(" in ") + 4)).distinct().collect(java.util.stream.Collectors.joining(", "));
        idle = took[0] && asks.isEmpty() || !out.isEmpty() || sent.size() + told.size() > had || screen != up ? "" : asks.isEmpty() ? "nothing there takes a click" : "the mod's own code asks for what only a player's game knows, and here that counts as a no (" + asks + ")"; flush();
    }
    /** What stands there reads as it did when it was last drawn. */
    boolean same() { String was = shown; draw(new ArrayList<>()); return shown.equals(was); } private String shown = "";
    /** The screen that's up has its own idea of that; its mod's code is the one that runs from here on. */
    private boolean own(String name, String desc) { if (screen == null) return false; at(screen.cls); return by(screen, name, desc); }
    boolean clicks() { return own("mouseClicked", "(DDI)Z"); }
    /** A click on something the screen drew itself, where it stands. false: that screen takes no clicks of its own. */
    boolean click(Word w, boolean shifted, int button) { if (!clicks()) return false; Thing s = screen; hand("a click on " + w.says, shifted, () -> { int down = whole(virtual(s, "mouseClicked", "(DDI)Z", w.x + 1d, w.y + 1d, button)); return by(s, "mouseReleased", "(DDI)Z") && whole(virtual(s, "mouseReleased", "(DDI)Z", w.x + 1d, w.y + 1d, button)) == 1 ? 1 : down; }); return true; }
    private static final String SLOT = "(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", WHEEL = "(DDDD)Z";
    /** A click on a slot of the window, where its screen has a say in that. false: it has none. */
    boolean slot(AbstractContainerMenu m, int i, int button, ClickType how) { Thing s = screen; if (m != menu || !own("slotClicked", SLOT)) return false; shift = how == ClickType.QUICK_MOVE; run("a click on slot " + i, () -> virtual(s, "slotClicked", SLOT, i < 0 ? null : m.getSlot(i), i, button, how)); shift = false; flush(); return true; }
    /** The wheel, over one thing after another till one of them takes it. */
    boolean scroll(int by) { Thing s = screen; boolean[] did = {false}; boolean own = own("mouseScrolled", WHEEL); run("the wheel", () -> { if (own) for (Word w : places) if (!did[0]) did[0] = whole(virtual(s, "mouseScrolled", WHEEL, w.x + 1d, w.y + 1d, 0d, (double) by)) == 1;
        for (Object k : s.kids) if (!did[0] && k instanceof Thing t && (by(t, "mouseScrolled", WHEEL) || lists(t))) did[0] = whole(virtual(t, "mouseScrolled", WHEEL, mid(t, "x", "width"), mid(t, "y", "height"), 0d, (double) by)) == 1; }); flush(); return did[0]; }
    /** Letters typed with no box to type them in, or Enter. false: that screen takes none. */
    boolean letters(String text) { Thing s = screen; if (!own("charTyped", "(CI)Z")) return false; run("typing", () -> { for (char c : text.toCharArray()) virtual(s, "charTyped", "(CI)Z", (int) c, 0); }); flush(); return true; }
    boolean enter() { Thing s = screen; if (!own("keyPressed", "(III)Z")) return false; run("Enter", () -> virtual(s, "keyPressed", "(III)Z", 257, 28, 0)); flush(); return true; }
    private static double mid(Thing t, String from, String size) { return (t.has.get(from) instanceof Integer i ? i : 0) + (t.has.get(size) instanceof Integer i ? i : 0) / 2.0; }
    /** Typed into a box, all that stood there replaced; the last of it goes in by the screen, as every key of a player's does: some go by that alone. */
    void type(Spot s, String text) { Object max = s.it.has.get("maxLength"); String t = max instanceof Integer n && text.length() > n ? text.substring(0, n) : text; Thing box = s.it, up = screen; focus(box); boolean keys = own("keyPressed", "(III)Z"); run("typing", () -> { int n = t.length() - 1;
        if (n >= 0 && up.kids.contains(box)) box.has.put("value", t.substring(0, n)); else holds(box, t); if (n >= 0) virtual(up, "charTyped", "(CI)Z", (int) t.charAt(n), 0); else if (keys) virtual(up, "keyPressed", "(III)Z", 259, 14, 0); if (!t.equals(box.has.get("value"))) holds(box, t); }); flush(); }
    private void holds(Thing box, String t) { box.has.put("value", t); if (box.has.get("responder") instanceof Fn f) paper.apply(f, new Object[] {t}, Type.VOID_TYPE); }
    /** Esc. */
    void close() { shut = ""; if (!Hud.sign(p).isEmpty()) Hud.write(p, null); shut("closing"); then(() -> { if (pack || p.containerMenu != p.inventoryMenu) p.connection.handleContainerClose(new net.minecraft.network.protocol.game.ServerboundContainerClosePacket(p.containerMenu.containerId)); pack = false; }); flush(); screen = null; menu = null; copies.clear(); }

    // ------------------------------------------------------------------ the edge of his screen

    /** What each mod draws over his view while he plays. */ private final Map<IModFile, List<Runnable>> layers = new HashMap<>(); /** The lines that stood there last, their numbers left out. */ private final Map<IModFile, Set<String>> stood = new HashMap<>();
    /** Whose his last click or key was. */ private IModFile to; /** He looks there himself. */ boolean looks;
    /** What's written there: all of it when he looks; else what his click or key just brought, of that mod alone, and a number that went on isn't news. Never by itself: with many mods a clock or a counter goes on there all the time. */
    String edge() {
        long from = System.nanoTime() - rested; List<String> all = new ArrayList<>(); for (IModFile f : looks ? Mods.edged() : to == null ? Set.<IModFile>of() : Set.of(to)) { Set<String> had = stood.get(f); for (String s : edge(f)) if (looks || had != null && !had.contains(bare(s))) all.add(s); }
        String says = String.join(" | ", all).replace(DARK, "?"); if (looks || !all.isEmpty()) ClaudeMod.LOGGER.info("[Claude client] at the edge of his screen{}: {} ({} ms, Client.edge)", looks ? "" : ", new", says, (System.nanoTime() - rested - from) / 1_000_000); if (!looks && !all.isEmpty()) told.add("at the edge of your screen now: " + says); return says;
    }
    private List<String> edge(IModFile f) {
        var code = Mods.of(f); if (code == null) return List.of(); var was = texts; List<Word> now = texts = new ArrayList<>(); aloof(true, () -> { if (code.edges().isEmpty()) return; at(code.edges().get(0)[0]); start(code);
            if (!layers.containsKey(f)) { layers.put(f, new ArrayList<>()); for (String[] by : code.edges()) { Paper.M m = paper.find(by[0], by[1], by[2]); if (m == null) continue; Runnable r = () -> paper.run(m, m.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(by[2], null)); if (by[2].contains("/RegisterGuiLayersEvent;")) run("the layers of " + by[0], 300, r); else layers.get(f).add(r); } }
            int ease = paper.ease; paper.ease = 2; int n = 0; for (Runnable r : layers.get(f)) run("the edge of his screen, " + ++n + " by " + f.getFileName(), 300, r); paper.ease = ease; frames.clear(); }); texts = was;
        List<String> says = rows(now).stream().filter(s -> !s.replace(DARK, "").isBlank()).toList(); stood.put(f, says.stream().map(Client::bare).collect(java.util.stream.Collectors.toSet())); return says;
    }
    private static String bare(String s) { return s.replaceAll("[-\\d.,:]+", ""); }

    /** The mods' keys by their id, as a player's list of controls has them. */
    final Map<String, IModFile> keys = new java.util.TreeMap<>(); private final java.util.ArrayDeque<Map.Entry<IModFile, List<String>>> unread = new java.util.ArrayDeque<>(); private boolean listed;
    /** Has the list of keys. false: still being made, a mod a tick. */
    boolean keys() {
        return listed() && (unread.isEmpty() || makes(unread.poll()));
    }
    private boolean listed() { if (!listed && Mods.binders() != null) { listed = true; unread.addAll(Mods.binders().entrySet()); } return listed; }
    /** That mod makes its keys, as the game asks for them at the start. Whether it was the last. */
    private boolean makes(Map.Entry<net.neoforged.neoforgespi.locating.IModFile, List<String>> e) {
        for (String cls : e.getValue()) { at(cls); run("the keys of " + cls, 1000, () -> paper.begin(cls)); if (paper.node(cls) != null) for (MethodNode m : paper.node(cls).methods) if (m.desc.contains("Lnet/neoforged/neoforge/client/event/RegisterKeyMappingsEvent;")) run("the keys of " + cls, 1000, () -> paper.run(paper.find(cls, m.name, m.desc), (m.access & Opcodes.ACC_STATIC) != 0 ? null : blank(cls), given(m.desc, null))); }
        return unread.isEmpty();
    }
    /** The mods' keys he has down, and the tick he last held each. */ private final Map<String, Integer> down = new HashMap<>();
    /** A mod's key held this tick. Letting go is not calling it. false: nothing in that mod asked for this one. */
    boolean key(String id) { to = keys.get(id); return key(id, down.put(id, p.tickCount) == null ? 0 : 1); }
    /** Those he held no more this tick go up, whatever ended it: the mod hears that too. */
    void lift() { boolean own = false; for (String id : List.copyOf(down.keySet())) if (down.get(id) != p.tickCount) { down.remove(id); if (keys.containsKey(id)) key(id, 2); else own = true; } if (own) held(2); lets(); tally(); ahead(); }
    /** What goes out, what doesn't, and what a mod takes: once in the log, and from then on how often it came again, by the minute. Some mods tell their server each tick. */
    private void log(String what) { Integer n = again.get(what); again.put(what, n == null ? 0 : n + 1); if (n == null) ClaudeMod.LOGGER.info("[Claude client] {}", what); } private final Map<String, Integer> again = new LinkedHashMap<>();
    /** One of the game's own keys held this tick, by its id in the list of controls. Only those he presses himself: where his body jumps on its way no jetpack hears of it. */
    void hold(String id) { down.put("key." + id, p.tickCount); }
    /** The mods that ask the game for its own keys ask now (a jetpack, each tick: is jump down?). now: as for a mod's own. */
    private long spent, worst; void held(int now) {
        long from = System.nanoTime(); mine(); key = null; phase = now; boolean began = false; int asked = 0, late = 0; for (var f : Mods.holders()) { var code = Mods.of(f); if (code == null) late++; else if (!code.holds().isEmpty()) asked++; if (code == null || code.holds().isEmpty() || down.keySet().stream().anyMatch(id -> keys.get(id) == f) /* (it was asked for that one) */) continue;
            if (!started.contains(f)) { if (began) continue; began = true; } at(code.holds().get(0)[0]); start(code); // (one start-up a tick, the server ticks on meanwhile)
            held(code); } flush();
        long ns = System.nanoTime() - from; spent += ns; worst = Math.max(worst, ns); if (now == 2) { ClaudeMod.LOGGER.info("[Claude client] a key of the game's is up again: {} mod(s) asked for it, {} more were still being read and heard nothing, {} ms of the server's since the last, {} ms the longest tick (Client.held)", asked, late, spent / 1_000_000, worst / 1_000_000); spent = worst = 0; }
    }
    private void held(Mods.Code code) { for (String[] by : code.holds()) { Paper.M m = phase == 1 && by[2].contains("/InputEvent") ? null : paper.find(by[0], by[1], by[2]); alone = by[2].contains("/client/event/"); if (m != null) run("the keys he holds, in " + by[0], 1000, () -> paper.run(m, m.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(by[2], null))); /* (what trips there goes into the log: most of them have nothing to do with what he wants) */ } alone = false; }
    /** What runs now hears of an event only a player's own game has. */ private boolean alone;
    private boolean down(String id) { return down.containsKey(id) || id.equals("key.sneak") && (shift || p.isShiftKeyDown()); }
    /** What the game's code calls its keys, and what they're called in its list where that's another word. */
    private static final Map<String, String> CALLED = Map.of("keyUp", "forward", "keyDown", "back", "keyShift", "sneak", "up", "forward", "down", "back", "jumping", "jump", "shiftKeyDown", "sneak");
    private static String called(String field) { return "key." + CALLED.getOrDefault(field, field.startsWith("key") ? Character.toLowerCase(field.charAt(3)) + field.substring(4) : field); }
    /** now 0: pressed, 1: still down, 2: let go. Every piece of that mod that listens for one hears it. */
    private boolean key(String id, int now) { boolean took = key(Mods.of(keys.get(id)), id, now); flush(); return took; }
    private boolean key(Mods.Code code, String id, int now) {
        mine(); took = false; key = id; phase = now; clicked.clear(); if (!code.keys().isEmpty()) at(code.keys().get(0)[0]); start(code); for (String[] by : code.keys()) { boolean up = by[2].contains("/ScreenEvent"), event = by[2].contains("/client/event/"); if (took && !event) break; if (by[2].contains("/InputEvent$Mouse") || now == 1 && by[2].contains("/InputEvent")) continue; if (up != (screen != null) && (up || !event || by[2].contains("TickEvent"))) continue; /* (with a screen up the game counts no presses, and only then does it ask the screen) */ Paper.M f = paper.find(by[0], by[1], by[2]); if (f == null) continue; alone = event; String why = run("the key " + id, 1000, () -> paper.run(f, f.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(f.m().desc, null))); if (took) cant(why); } key = null; alone = false; if (now == 0) ClaudeMod.LOGGER.info("[Claude client] the key {}: {} piece(s) of code listen, {} (Client.key)", id, code.keys().size(), took ? "taken" : "none took it"); return took;
    }

    /** Every mod that listens for the wheel has started up, one a tick (the server ticks on meanwhile). */
    boolean wheels() { var all = Mods.hearers(); return all != null && ready(all, code -> code.told().containsKey(Type.getInternalName(InputEvent.MouseScrollingEvent.class))); }
    private boolean ready(Collection<IModFile> all, java.util.function.Predicate<Mods.Code> which) {
        for (var f : all) { var code = Mods.of(f); if (code == null) return false; if (code.told().isEmpty() || !which.test(code) || started.contains(f)) continue; if (turn(end())) slice(end(), () -> { at(code.told().values().iterator().next().get(0)[0]); start(code); }); return false; } return turn(end());
    }
    /** The mod that thing is from has started up on his side, and hears his click on it. shortcut: he waits half a minute in all, as long as he's on, for files to be read, then he clicks without: one may never be. What his client is at always comes to an end, so he waits for that each time: a click gets the rest of it done in one tick. */
    boolean ready(Object... on) { var all = new LinkedHashSet<IModFile>(); for (Object o : on) if (o != null) for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) { String cls = Type.getInternalName(k); if (Mods.game(cls)) break; if (Mods.of(cls) == null) { if (waited >= 600) continue; reading(++waited); return false; } if (Mods.file(cls) instanceof IModFile f) all.add(f); } boolean is = ready(all, code -> true); if (is) busy = 0; else reading(++busy); return is; } private int waited, busy;
    /** A notch of the wheel with no window up, 1 up, -1 down: each mod that listens hears of it, till one takes it. false: none did, and the game has it. */
    boolean wheel(int by) { mine(); var e = tells(new InputEvent.MouseScrollingEvent(0, by, false, false, false, 0, 0), true); ClaudeMod.LOGGER.info("[Claude client] the wheel {}: {} (Client.wheel)", by > 0 ? "up" : "down", e.isCanceled() ? "taken" : "none took it"); return e.isCanceled(); }

    // ------------------------------------------------------------------ what a player's own game tells its mods by itself

    private final Map<IModFile, Integer> ticked = new HashMap<>(); /** Whose mod took what he was about to do, in words; "": nobody's. */ String taken = ""; private Mods.Code taker; private int tells, deaf; private long telling, longest;
    /** What he's about to do, a click, a notch, a step: a player's own game tells its mods before it counts, and they may take it for themselves or change it. All of it comes through here. press: a button goes down, or a notch; then a mod's own tick runs first if it notes there what its listener goes by (what's in his hand by now). A mod that hasn't started up yet hears nothing. */
    <E extends net.neoforged.bus.api.Event> E tells(E e, boolean press) {
        var all = Mods.hearers(); if (all == null || !through) { deaf++; return e; } String of = Type.getInternalName(e.getClass()); long from = System.nanoTime(); int now = p.server.getTickCount(); taker = null;
        for (var f : all) { var code = Mods.of(f); if (code != null && !code.told().containsKey(of)) continue; if (code == null || !started.contains(f)) { deaf++; continue; }
            if (press && !Integer.valueOf(now).equals(ticked.put(f, now))) ticks(code);
            int step = input == null ? 0 : input.has.hashCode(); String why = runs("what he does, in ", code.told().get(of), e); if (why != null && e instanceof PlayerInteractEvent i && (Mods.file(Type.getInternalName(p.level().getBlockState(i.getPos()).getBlock().getClass())) == f || Mods.file(Type.getInternalName(i.getItemStack().getItem().getClass())) == f)) cant(why); // (another's that trips has nothing to do with it: the log has it)
            boolean off = e instanceof ICancellableEvent c && c.isCanceled(); if (taker == null && (off || e instanceof PlayerInteractEvent.LeftClickBlock l && l.getUseItem().isFalse() || input != null && input.has.hashCode() != step)) { taker = code; log(e.getClass().getSimpleName() + " is taken by " + name(code) + " (Client.tells)"); } if (off) break; }
        flush(); long ns = System.nanoTime() - from; tells++; telling += ns; longest = Math.max(longest, ns); return e;
    }
    /** That mod's own tick: what it sends there goes by nothing he did. */
    private void ticks(Mods.Code code) { key = null; phase = 1; ticking = true; runs("his tick, in ", code.ticks(), null); ticking = false; } private boolean ticking;
    /** Why one of them stopped short; null: none did. */
    private String runs(String what, List<String[]> all, net.neoforged.bus.api.Event e) { String why = null; for (String[] by : all) { if (e instanceof ICancellableEvent c && c.isCanceled()) break; /* (one took it: the game asks no other) */ at(by[0]); Paper.M m = paper.find(by[0], by[1], by[2]); if (m == null) continue; var dig = e instanceof PlayerInteractEvent.LeftClickBlock l ? l.getUseItem() : null; var way = input == null ? null : Map.copyOf(input.has); int had = told.size(); String no = run(what + by[0], 1000, () -> paper.run(m, m.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(by[2], e))); if (no != null) why = no; if (!(paper.guessed.isEmpty() && paper.vague.isEmpty())) { if (e != null) keeps(e, dig, way, by[0]); if (told.size() > had) { var said = told.subList(had, told.size()); log(by[0] + " would tell him " + said + ", but only by a guess, so he doesn't hear it: " + paper.guessed + paper.vague + " (Client.runs)"); said.clear(); } } } return why; }
    /** That listener had to decide on what isn't known here, and took a click or a step by it: he keeps it. The mod's own side at the server still says no to what it really minds. */
    private void keeps(net.neoforged.bus.api.Event e, net.neoforged.neoforge.common.util.TriState dig, Map<String, Object> way, String by) {
        boolean off = e instanceof ICancellableEvent c && c.isCanceled(), dug = dig != null && ((PlayerInteractEvent.LeftClickBlock) e).getUseItem() != dig, went = way != null && way.entrySet().stream().anyMatch(k -> !k.getValue().equals(input.has.get(k.getKey()))); if (!off && !dug && !went) return;
        if (off) ((ICancellableEvent) e).setCanceled(false); if (dig != null) ((PlayerInteractEvent.LeftClickBlock) e).setUseItem(dig); if (went) input.has.putAll(way); log(e.getClass().getSimpleName() + " would be taken by " + by + ", but only by a guess, so he keeps it: " + paper.guessed + paper.vague + " (Client.keeps)");
    }
    private static String name(Mods.Code c) { return c.file().getModInfos().get(0).getDisplayName(); }
    /** The mouse's buttons he has down, 0 the left and 1 the right, and the tick he last had them. */ private final Map<Integer, Integer> buttons = new HashMap<>();
    /** One of them goes down, or still is, before anything is made of it. false: a mod took it, and that was all of that click. */
    boolean asks(int button, InteractionHand hand) {
        taken = ""; boolean press = buttons.put(button, p.tickCount) == null; if (press) { drag = net.minecraft.world.phys.Vec2.ZERO; dragged = ""; } if (press && hook("onPress", 0L, button, 1, 0) || press && tells(new InputEvent.MouseButton.Pre(button, 1, 0), true).isCanceled()) return takes(); if (press) tells(new InputEvent.MouseButton.Post(button, 1, 0), true);
        var e = tells(new InputEvent.InteractionKeyMappingTriggered(button, null, hand), press); if (!e.isCanceled()) return true; if (e.shouldSwingHand()) p.swing(hand); return takes();
    }
    private boolean takes() { after = taker; taken = taker == null ? "a mod keeps you from it" : name(taker) + " takes that click for itself"; if (!sent.contains(taken)) sent.add(taken); return false; }
    /** Whose mod took the click he just made: its own tick goes on, as each does in a player's game, and with that some write over his hotbar what came of it. shortcut: one more tick, and only that mod's; more if one takes longer to say it. */ private Mods.Code after;
    /** Those he had down no more this tick go up. The mod that took a click hears that as its key too: that's when some send what it was for (a filter, set only then). */
    private void lets() { for (int b : List.copyOf(buttons.keySet())) if (buttons.get(b) != p.tickCount && !(b == 1 && p.isUsingItem()) && !down.containsKey(b == 1 ? "key.use" : "key.attack")) { buttons.remove(b); if (after != null) { ticks(after); after = null; } hook("onPress", 0L, b, 0, 0); tells(new InputEvent.MouseButton.Pre(b, 0, 0), false); tells(new InputEvent.MouseButton.Post(b, 0, 0), false); if (b == 1 && by != null) { key(by, "key.use", 2); by = null; } runs(true); } }
    /** How far his mouse went, in degrees to the right and down, while a mod had it, since a button last went down; and whose. */ net.minecraft.world.phys.Vec2 drag = net.minecraft.world.phys.Vec2.ZERO; String dragged = "";
    /** His view turns, and a player's does because his mouse moves: with a button down a mod may take that for itself, a lever that's drawn, say. true: one did, and his view stays. A dot of the mouse is 0.15 degrees, as the game has it from the start. shortcut: with no button down none is asked, it would be at every step he takes. */
    boolean turns(float right, float down) {
        if (buttons.isEmpty() || Math.abs(right) + Math.abs(down) < 1e-3 || !hook("turnPlayer", 0d, right / 0.15, down / 0.15, 1)) return false; drag = drag.add(new net.minecraft.world.phys.Vec2(right, down)); dragged = name(taker); return true;
    }
    /** A mod has the mouse this moment, though it lies still: a player's game asks that each frame. */
    boolean grips() { return !buttons.isEmpty() && hook("turnPlayer", 0d, 0d, 0d, 1); }
    /** What a mod put into the game's own code for the mouse, told with what stands there: that method's own, its callback, then what it takes of that place. true: one took it. shortcut: what it takes goes by its place in the row, right before down. */
    private boolean hook(String into, Object... with) {
        var all = Mods.hearers(); if (all == null || !through) return false; var back = new org.spongepowered.asm.mixin.injection.callback.CallbackInfo(into, true); own(back); List<Object> in = new ArrayList<>(List.of(with)); boolean press = into.equals("onPress"); in.add(press ? 4 : 1, back); taker = null; String was = key; int then = phase;
        one: for (var f : all) { var code = Mods.of(f); if (code == null || !started.contains(f)) continue; for (String[] by : code.told().getOrDefault(into, List.of())) { at(by[0]); Paper.M m = paper.find(by[0], by[1], by[2]); if (m == null) continue;
            Object[] a = given(by[2], null); for (int i = 0; i < a.length && i < in.size(); i++) a[i] = in.get(i); key = !press ? null : with[1].equals(1) ? "key.use" : "key.attack"; phase = press && with[2].equals(0) ? 2 : 0; run("his mouse, in " + by[0], 1000, () -> paper.run(m, m.is(Opcodes.ACC_STATIC) ? null : self(by[0]), a)); key = was; phase = then;
            if (back.isCancelled() && !(paper.guessed.isEmpty() && paper.vague.isEmpty())) { log(into + " would be taken by " + by[0] + ", but only by a guess, so he keeps it: " + paper.guessed + paper.vague + " (Client.hook)"); break one; }
            if (back.isCancelled()) { taker = code; log(into + " is taken by " + name(code) + " (Client.hook)"); break one; } } }
        flush(); return taker != null;
    }
    /** A right click on a block, on a creature, or of what's in his hand: the server hears of it all the same, but on his side nothing more comes of one that's taken. null: nobody took it; else what it came to. */
    InteractionResult right(PlayerInteractEvent e) { tells(e, true); if (taker == null) return null; after = by = taker; return e instanceof PlayerInteractEvent.RightClickBlock b ? b.getCancellationResult() : e instanceof PlayerInteractEvent.RightClickItem i ? i.getCancellationResult() : e instanceof PlayerInteractEvent.EntityInteract c ? c.getCancellationResult() : ((PlayerInteractEvent.EntityInteractSpecific) e).getCancellationResult(); } private Mods.Code by;
    /** What he told his mods of last was taken by one. */
    boolean took() { return taker != null; } /** Whose that is. */ String taker() { return name(taker); }
    /** The left button on a block, as it goes down on it and for each tick it stays: false: a mod keeps it from digging. */
    boolean digs(BlockPos at, Direction side, boolean press) { var e = tells(new PlayerInteractEvent.LeftClickBlock(p, at, side, press ? PlayerInteractEvent.LeftClickBlock.Action.START : PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD), press); return !e.getUseItem().isFalse() || takes(); }
    /** Which way he goes by his keys, to his left and ahead, and whether he jumps or crouches: what his mods made of it. */
    float[] steps(float left, float ahead, boolean jump, boolean low) {
        var all = Mods.hearers(); if (all == null || all.isEmpty()) return null; Thing in = new Thing(INPUT); in.built = true; in.has.putAll(Map.of("leftImpulse", left, "forwardImpulse", ahead, "up", ahead > 0 ? 1 : 0, "down", ahead < 0 ? 1 : 0, "left", left > 0 ? 1 : 0, "right", left < 0 ? 1 : 0, "jumping", jump ? 1 : 0, "shiftKeyDown", low ? 1 : 0)); var was = Map.copyOf(in.has);
        input = in; try { aloof(true, () -> tells(new net.neoforged.neoforge.client.event.MovementInputUpdateEvent(p, null), false)); } finally { input = null; } if (in.has.equals(was)) return null; for (String k : was.keySet()) if (in.has.get(k) instanceof Unknown) in.has.put(k, was.get(k));
        return new float[] {((Number) in.has.get("leftImpulse")).floatValue(), ((Number) in.has.get("forwardImpulse")).floatValue(), ((Number) in.has.get("jumping")).intValue(), ((Number) in.has.get("shiftKeyDown")).intValue()};
    }
    private Thing input; private static final String INPUT = "net/minecraft/client/player/Input";
    /** Once a minute: what that cost, if it cost anything. */
    private void tally() { runs(false); if (p.server.getTickCount() % 1200 != 0) return; if (telling > 50_000_000 || deaf > 0) ClaudeMod.LOGGER.info("[Claude client] his mods were told of {} clicks and steps in a minute: {} ms of the server's, {} ms the longest; {} times one hadn't started up yet and heard nothing (Client.tally)", tells, telling / 1_000_000, longest / 1_000_000, deaf); again.values().removeIf(n -> n == 0); again.replaceAll((s, n) -> { ClaudeMod.LOGGER.info("[Claude client] {} more times in a minute: {}", n, s); return 0; }); tells = deaf = 0; telling = longest = 0; }

    // ------------------------------------------------------------------ running it

    void run(String what, Runnable r) { cant(run(what, 1000, r)); }
    /** What a player would have got there he hears of at least. */
    private void cant(String why) { if (why != null && clicked()) sent.add("the mod's own code stopped short, so what it puts up there can't be shown to you: " + why); }
    /** What ran into its limit, how often in a row, and till when it isn't begun again after two of them: the server waits for it. */ private final Map<String, int[]> slow = new HashMap<>();
    /** null: it ran through; else why not. */
    private String run(String what, int most, Runnable r) {
        String why = null; int now = p.server.getTickCount(); int[] late = slow.get(what); if (late != null && late[0] > 1 && now < late[1]) return SLOW;
        mine(); long from = System.nanoTime() - rested; paper.budget(most); Thread was = Body.lent; Body.lent = Thread.currentThread(); try { r.run(); } catch (RuntimeException | Error e) { if (e instanceof OutOfMemoryError) throw e; dull(what, e); if (e instanceof Paper.Enough) Body.cut++; why = e instanceof Paper.Enough ? SLOW : e.getMessage() == null ? e.toString() : e.getMessage(); } finally { Body.lent = was; } // (a mod's code that trips here is one screen less, never the server's end)
        if (SLOW.equals(why)) { late = slow.computeIfAbsent(what, w -> new int[2]); late[0]++; late[1] = now + 1200; } else slow.remove(what); long ms = (System.nanoTime() - rested - from) / 1_000_000; if (ms > 50) ClaudeMod.LOGGER.info("[Claude client] {} took {} ms (Client.run)", what, ms); if (!paper.guessed.isEmpty() && dull.add(what + paper.guessed)) ClaudeMod.LOGGER.info("[Claude client] {}: taken as no, for want of knowing: {} (Client.run)", what, paper.guessed); return why;
    }
    private void dull(String what, Throwable e) { Throwable at = e instanceof Paper.Thrown t && t.what instanceof Throwable x ? x : e; if (dull.add(what + e.getMessage())) ClaudeMod.LOGGER.info("[Claude client] {} stopped short: {} (Client.run)", what, e instanceof Paper.Stop x ? (x instanceof Paper.Enough ? "too long" : x.getMessage()) + ", in " + String.join(" < ", x.in) : e.toString(), at instanceof Error || !(e instanceof Paper.Thrown || e instanceof Paper.Enough) ? at : null); }
    private Object virtual(Thing t, String name, String desc, Object... a) { return paper.call(Opcodes.INVOKEVIRTUAL, t.cls, name, desc, t, a); }
    /** Only read, so what trips there costs a line and not the rest. */
    private void reads(int ease, Thing t, String name, String desc, Object... a) { Paper on = paper; int was = on.ease; on.ease = ease; try { virtual(t, name, desc, a); } finally { on.ease = was; } }
    private final Set<Object> started = new HashSet<>();
    /** A mod's start-up as a player's game does it, the part no server does. */
    private void start(Mods.Code code) {
        if (code.file() == null) return; if (started.add(code.file())) starts(code);
        if (listed()) for (var e : unread) if (e.getKey() == code.file()) { unread.remove(e); makes(e); break; } // (its message may have started it before anyone knew which mods have keys: then it makes them now)
    }
    private void starts(Mods.Code code) {
        paper.starting = true; paper.ease = 1; long from = System.nanoTime() - rested;
        for (String[] by : code.starts()) if (by.length == 1) run(by[0] + " starting up", 300, () -> paper.halves(by[0], c -> Mods.file(c) == home)); else if (by[1].equals("<init>")) run(by[0] + " starting up", 300, () -> paper.make(by[0], by[2], given(by[2], null), new Thing(by[0])));
        else { Paper.M f = paper.find(by[0], by[1], by[2]); if (f != null) run(by[0] + " setting up", 300, () -> paper.run(f, f.is(Opcodes.ACC_STATIC) ? null : self(by[0]), given(f.m().desc, null))); }
        paper.starting = false; paper.ease = 0;
        ClaudeMod.LOGGER.info("[Claude client] {} started up as a player's game does: {} piece(s) of code, {} ms (Client.start)", code.file().getFileName(), code.starts().size(), (System.nanoTime() - rested - from) / 1_000_000);
    }
    /** That class's own object, if the start-up made one. */
    private Thing self(String cls) { Thing t = paper.born.get(cls); return t != null ? t : blank(cls); }
    Thing blank(String cls) { Thing t = new Thing(cls); t.blank = true; return t; }
    private Thing pen() { origin = new double[] {0, 0, 1, 1}; origins.clear(); pose = new Thing("com/mojang/blaze3d/vertex/PoseStack"); return new Thing("net/minecraft/client/gui/GuiGraphics"); }

    /** Does what the code asked for, in its order. false: one of them is still being looked at. */
    boolean flush() { boolean[] done = {true}; aloof(false, () -> { while (done[0] && !out.isEmpty()) if (done[0] = out.peek().getAsBoolean()) { out.poll(); listen(); } }); return done[0]; } // (his click's, even where it is a step that comes to it)
    /** What his last click sets off has all reached the server. */ boolean through() { return out.isEmpty(); }
    private void then(Runnable r) { out.add(() -> { r.run(); return true; }); }
    /** A message of his to the server, written down and read there as any player's is. */
    private void send(Object m) {
        if (aging) return;
        if (m instanceof net.minecraft.network.protocol.game.ServerboundContainerClickPacket k) { then(() -> { sent.add("a click on slot " + k.getSlotNum()); p.connection.handleContainerClick(wire(buf -> { net.minecraft.network.protocol.game.ServerboundContainerClickPacket.STREAM_CODEC.encode(buf, k); return net.minecraft.network.protocol.game.ServerboundContainerClickPacket.STREAM_CODEC.decode(buf); })); }); return; } // (a screen that clicks by itself, a big mod's chests: held back, nothing went into one or out, and he heard only that it takes nothing)
        if (m instanceof Thing t && paper.solid(t) instanceof CustomPacketPayload real) m = real;
        if (!(m instanceof CustomPacketPayload c)) { String why = m instanceof net.minecraft.network.protocol.Packet<?> ? "a message of the game's own, " + m.getClass().getSimpleName() : "a message with something in it that I can't work out here: " + m + (m instanceof Thing t ? " " + t.has.entrySet().stream().filter(e -> e.getValue() instanceof Thing || e.getValue() instanceof Unknown).map(Map.Entry::getKey).toList() : "");
            log("not sent: " + why + " (Client.send)"); if (clicked()) sent.add("not sent: " + why); return; }
        if (paper.gaps) { log("not sent: " + c.type().id() + ", after a line that trips here: " + paper.guessed + " (Client.send)"); if (clicked()) sent.add("not sent: " + c.type().id() + ", the mod's code before it can't all be run here, so what it says could be wrong"); return; }
        boolean asked = byServer || menu != null, click = clicked(), his = click && !ticking && paper.ease == 0; /* (a key, a button, a letter: neither a tick nor a drawing) */ out.add(() -> { var reg = reg(c.type().id()); String say = c.type().id() + " " + say(c); if (reg == null) { log("not sent: " + say + ", which the server doesn't know (Client.send)"); if (click) sent.add("not sent: " + say + ", which the server doesn't know"); return true; }
            if (say.contains(DARK)) { log("not sent: " + say + ", a text in it isn't known here (Client.send)"); if (click) sent.add("not sent: " + say.replace(DARK, "?") + ", with a text in it that I can't work out here"); return true; }
            String no = com.claudemod.director.ClientEcho.barred(c, asked, his); if (no == null) return false; if (!no.isEmpty()) { log("not sent: " + say + ": " + no + " (Client.send)"); if (click) sent.add("not sent: " + say + ": " + no); return true; }
            String kind = say.replaceAll("-?\\d[\\d.E-]*|true|false", "#"); Run r = runs.get(kind); if (r == null) log("sends " + say + " (Client.send)"); runs.put(kind, new Run(r == null ? 0 : r.more + 1, r == null ? p.tickCount : r.from, p.tickCount, say)); if (click) sent.add(say);
            try { NetworkRegistry.handleModdedPayload(p.connection, new ServerboundCustomPayloadPacket(wire(buf -> { ServerboundCustomPayloadPacket.STREAM_CODEC.encode(buf, new ServerboundCustomPayloadPacket(c)); return ServerboundCustomPayloadPacket.STREAM_CODEC.decode(buf).payload(); }))); } catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.warn("[Claude client] the server's side of {} threw (Client.send)", c.type().id(), e); if (click) sent.add("the mod's own server code broke on " + c.type().id() + ": " + e); } return true; });
    }
    /** One message each tick, of a wheel he holds or on a flight, the same but for its numbers: the first of a run is a line, and once his button is up or none came for a second, how many more there were and the last of them. */
    private record Run(int more, int from, int last, String say) { } private final Map<String, Run> runs = new LinkedHashMap<>();
    private void runs(boolean up) { runs.values().removeIf(r -> { if (!up && p.tickCount - r.last <= 20) return false; if (r.more > 0) ClaudeMod.LOGGER.info("[Claude client] sent {} more of it in {} s, the last {} (Client.runs)", r.more, (r.last - r.from) / 20.0, r.say); return true; }); }
    private static java.lang.reflect.Field REGS;
    @SuppressWarnings("unchecked") private static net.neoforged.neoforge.network.registration.PayloadRegistration<?> reg(net.minecraft.resources.ResourceLocation id) {
        try { if (REGS == null) { REGS = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS"); REGS.setAccessible(true); } return ((Map<net.minecraft.network.ConnectionProtocol, Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.PayloadRegistration<?>>>) REGS.get(null)).getOrDefault(net.minecraft.network.ConnectionProtocol.PLAY, Map.of()).get(id); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    private static String say(CustomPacketPayload c) { String s = c.getClass().isRecord() ? c.toString() : ""; int i = s.indexOf('['); return i < 0 ? "" : s.substring(i, Math.min(s.length(), i + 300)); }

    // ------------------------------------------------------------------ Paper.World: what's his and what's the server's

    @Override public byte[] bytes(String cls) { return Mods.bytes(cls); }
    /** Client code of another mod that rewrites the game's own widgets: here they're as the game has them, so it can't run; it's known by its calls. */
    @Override public boolean strange(String cls) { return Mods.file(cls) != home && Mods.rewrites(Mods.file(cls)) && (paper.only(cls) || paper.drawn(cls)); }
    /** From here on it's that class's mod whose code runs, with what it kept from before. */
    void at(String cls) { mine(); home = Mods.file(cls); paper = papers.computeIfAbsent(home == null ? "" : home, k -> new Paper(this)); }

    @Override public boolean his(Object o) { return o instanceof Thing || his.contains(o); }
    @Override public void lent(Object o) { if (!(o == null || o instanceof String || o instanceof Number || his(o))) lent.add(o); }
    @Override public void own(Object o) { if (o == null || lent.contains(o) || o instanceof Number && !o.getClass().getName().contains(".atomic.") || o instanceof String || o instanceof Boolean || o instanceof Level || o instanceof Player || o instanceof MinecraftServer || o instanceof Enum<?> || o instanceof Class<?> || o instanceof net.minecraft.world.level.ItemLike || o instanceof net.minecraft.core.Holder<?> || o instanceof net.minecraft.core.Registry<?> || o instanceof MenuType<?> || o instanceof net.minecraft.world.entity.EntityType<?> || o instanceof AbstractContainerMenu || o instanceof net.minecraft.world.Container && o == p.getInventory()) return; his.add(o); }
    /** Of a mob or a block's insides he has a copy, holding what a player's client is told and no more. Whatever else is the server's he reads as it stands now, not as some message once told him of one of its kind. */
    @Override public Object seen(Object o) {
        if (o == null || o == p || o instanceof String || o instanceof Number || his.contains(o)) return o; Object own = apart.get(o); if (own != null && bare(o)) return own;
        if (!(o instanceof BlockEntity || o instanceof Entity && !(o instanceof Player))) return o; Object c = copies.get(o);
        if (c == null) try { c = o instanceof BlockEntity b ? copy(b) : copy((Entity) o); } catch (RuntimeException | LinkageError | ReflectiveOperationException e) { once(o, "no client's copy of it, his client reads the server's own", e); }
        if (c == null) return o; copies.put(o, c); his.add(c); if (c instanceof BlockEntity b && using && aged.add(b)) ages(b); return c; // (none to be had: the server's own, only ever read)
    }
    private static final String TICKER = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntityType;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;", TICKS = "(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)V";
    /** A player's game has had that block ticking for a while when he clicks on it, and what a mod works out only there has come to rest: a wheel that's drawn where it stands, not on its way there from nought. Two seconds of that; nothing goes out by it. */
    private void ages(BlockEntity b) {
        var on = b.getBlockState().getBlock(); String cls = Type.getInternalName(on.getClass()); if (Mods.game(cls) || paper.find(cls, "getTicker", TICKER) == null) return; aging = true;
        try { Object t = paper.call(Opcodes.INVOKEVIRTUAL, cls, "getTicker", TICKER, on, new Object[] {b.getLevel(), b.getBlockState(), b.getType()}); if (t != null) for (int i = 0; i < 40; i++) paper.call(Opcodes.INVOKEINTERFACE, "net/minecraft/world/level/block/entity/BlockEntityTicker", "tick", TICKS, t, new Object[] {b.getLevel(), b.getBlockPos(), b.getBlockState(), b}); }
        catch (RuntimeException e) { dull("the ticks of " + cls, e); } finally { aging = false; }
    }
    private boolean aging, using;
    private Object copy(BlockEntity b) throws ReflectiveOperationException {
        BlockEntity c = b.getType().create(b.getBlockPos(), b.getBlockState()); if (c == null) return null; var f = BlockEntity.class.getDeclaredField("level"); f.setAccessible(true); f.set(c, b.getLevel()); var all = p.registryAccess(); var told = b.getUpdateTag(all);
        try { c.handleUpdateTag(told, all); } catch (RuntimeException | LinkageError e) { once(b, "his copy of it reads what it's told the server's way", e); c.loadWithComponents(told, all); } return c; // (it asked for what only a player's game has)
    }
    private static final Set<String> ONCE = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** Once for each kind of block or mob: they're looked at every tick. */
    private static void once(Object o, String what, Throwable e) { if (ONCE.add(o.getClass().getName() + what)) ClaudeMod.LOGGER.info("[Claude client] {}: {}: {} (Client.copy)", o.getClass().getName(), what, String.valueOf(e.getCause() == null ? e : e.getCause())); }
    private Object copy(Entity e) {
        Entity c = e.getType().create(e.level()); if (c == null) return null; var all = e.getEntityData().getNonDefaultValues(); if (all != null) c.getEntityData().assignValues(all); c.setUUID(e.getUUID()); c.setId(e.getId()); c.setPosRaw(e.getX(), e.getY(), e.getZ()); c.setYRot(e.getYRot()); c.setXRot(e.getXRot());
        if (e instanceof LivingEntity l && c instanceof LivingEntity k) for (EquipmentSlot s : EquipmentSlot.values()) if (!l.getItemBySlot(s).isEmpty()) k.setItemSlot(s, l.getItemBySlot(s).copy());
        if (e instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn from && c instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn to) { var buf = new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), p.registryAccess(), ConnectionType.NEOFORGE); try { from.writeSpawnData(buf); to.readSpawnData(buf); } finally { buf.release(); } }
        return c;
    }
    private static final String READS = "(get|is|has|can|may|should|contains|count|size|length|stream|iterator|next|list|find|test|match|equals|hashCode|compare|to[A-Z]|as[A-Z]|of|name|value|key|id|type|level|position|blockPosition|chunkPosition|distance|closer|clip|enabled[A-Z]|potionBrewing|eye|registr|holder|lookup|access|copy|entr|forEach|map|filter|or[A-Z]|if[A-Z]|apply|ordinal|empty|identity|first|last|peek|any|all|none|item|built|block|slot|stack|title|text|display|color|describe|resolve|search|calculate|compute[A-Z](?!fAbsent|fPresent)|max|min|x$|y$|z$|above|below|relative|offset|center|sub|index|char|split|format|supplier|component(s|\\d)|dimension|rotat|bounds|runs[A-Z]|on(Ground|Climbable)$|tickRate|location|transform[A-Z]|default[A-Z]|by[A-Z]).*";
    private static final String DOES = "(add|put|remove|clear|set|poll|push|pop|offer|retain|replace|merge|compute|sort|drain|fill|swap|append|insert|increment|decrement|getAnd[A-Z]|update|accumulate|getOr(Create|Compute|Put)|register|unregister|send|broadcast|schedule|submit|run|start|stop|load|save|write|delete|reset|init|bootstrap|post|fire|execute|enqueue|teleport|kill|drop|give|spawn|open|close)(?![rs][A-Z]).*"; // (closerThan, startsWith, runsNormally only ask)
    private static final String KEEP_OUT = "java/(lang/(Thread|Runtime|Process|ClassLoader|Module|System|reflect/|invoke/)|io/(File|Random)|nio/(file|channels)/|net/|util/concurrent/(CompletableFuture|Exec|Fork|Thread|Future)|util/(Timer|ServiceLoader|logging/)|sql/|awt/|rmi/).*|javax/.*|org/slf4j/.*|org/apache/(?!commons/lang3/(tuple|mutable|function|math)/|commons/lang3/(Array|Boolean|Enum|Object|String|text/Word|time/DurationFormat)Utils$|commons/lang3/(Validate|Range|IntegerRange)$).*|com/sun/.*|sun/.*|net/neoforged/fml/loading/progress/.*";
    private final Map<Object, Object> apart = new com.google.common.collect.MapMaker().weakKeys().makeMap();
    private static boolean bare(Object o) { return o instanceof Collection<?> c ? c.isEmpty() : o instanceof Map<?, ?> m ? m.isEmpty() : o instanceof com.google.common.collect.Multimap<?, ?> k && k.isEmpty(); }
    @Override public Object apart(Object on, boolean once) {
        boolean bare = bare(on); if (!bare && !once) return null; Object mine = bare ? apart.get(on) : null; if (mine != null) return mine;
        try { var c = on.getClass().getConstructor(); mine = c.newInstance(); } catch (ReflectiveOperationException | RuntimeException e) { mine = on instanceof Map<?, ?> ? new LinkedHashMap<>() : on instanceof Set<?> ? new LinkedHashSet<>() : on instanceof List<?> ? new ArrayList<>() : on instanceof com.google.common.collect.SetMultimap<?, ?> ? com.google.common.collect.LinkedHashMultimap.create() : on instanceof com.google.common.collect.ListMultimap<?, ?> ? com.google.common.collect.ArrayListMultimap.create() : null; }
        if (mine != null) { if (bare) apart.put(on, mine); his.add(mine); } return mine;
    }
    /** What a mod adds to the game's own classes goes by its own short name and a "$" first: what it does is said behind that. (Kotlin hangs the file's name behind one: no capital in it.) */ private static final String ADDED = "[a-z][a-z0-9_]*\\$(get|set|is|has|[a-z]+[A-Z][A-Za-z0-9]*)";
    private static String plain(String name) { return Paper.fits(name, ADDED) ? name.substring(name.indexOf('$') + 1) : name; }
    @Override public boolean asks(String name) { name = plain(name); return Paper.fits(name, READS) && !Paper.fits(name, DOES); }
    @Override public boolean may(Object on, String owner, String called) { String name = plain(called);
        boolean ok = on == null ? name.equals("<init>") || !Paper.fits(name, DOES) || Paper.fits(owner, Paper.LIB)
                : his.contains(on) || on instanceof Collection<?> || on instanceof Map<?, ?> ? his.contains(on) || !Paper.fits(name, DOES)
                : on instanceof String || on instanceof java.math.BigDecimal || on instanceof java.util.stream.BaseStream<?, ?> || on instanceof FormattedText || on instanceof net.minecraft.network.chat.Style ? !name.equals("remove")
                : on instanceof net.neoforged.bus.api.Event /* (told on his side only: what he had it told of is still the server's, the thing in his hand first of all) */ || on instanceof net.minecraft.world.phys.Vec3 || on instanceof net.minecraft.world.phys.AABB || on instanceof net.minecraft.core.Vec3i && !(on instanceof BlockPos.MutableBlockPos && Paper.fits(name, "set.*|move|clamp")) /* (a spot never changes: add, scale, north make a new one; one that can, and his crosshair is often on such a one, only by these) */ || on instanceof net.minecraft.world.level.block.state.BlockState && name.equals("setValue") ? true
                : on.getClass().getName().startsWith("java.") || (on instanceof Record || on instanceof Enum<?> || on.getClass().getName().startsWith("com.mojang.datafixers.util.")) && Mods.game(Type.getInternalName(on.getClass())) /* (none of them ever changes) */ || on instanceof java.util.Iterator<?> || on instanceof java.util.function.Supplier<?> ? !Paper.fits(name, DOES)
                : name.equals("appendHoverText") /* (it writes in the list it's handed) */ || owner.startsWith("org/joml/") && owner.endsWith("c") /* (only a look at it, by its maker's own word) */ || Paper.fits(name, READS) && !Paper.fits(name, DOES);
        if (!ok && !bare(on) && !name.equals(Paper.KEEPS) && dull.add(home + owner + "." + called)) ClaudeMod.LOGGER.info("[Claude client] not run for him: {}.{} on {}, it may change what's the server's, in {} (Client.may)", owner, called, on == null ? "nothing" : on.getClass().getSimpleName(), home instanceof IModFile f ? f.getFileName() : "the game's own"); return ok;
    }
    @Override public boolean window(Object[] a) {
        Fn how = null; for (Object o : a) if (o instanceof Fn f && f.as.getArgumentTypes().length == 3) how = f; if (how == null) return false;
        for (Object o : a) { Object t = o; if (o instanceof Fn f && f.as.getArgumentTypes().length == 0 && f.as.getReturnType().getSort() == Type.OBJECT) t = paper.apply(f, new Object[0], f.as.getReturnType()); else if (o instanceof java.util.function.Supplier<?> s) try { t = s.get(); } catch (RuntimeException e) { continue; } if (t instanceof MenuType<?> m) { windows.put(m, how); return true; } }
        return false;
    }
    @Override public boolean beside(Object on) { return !(on instanceof Entity || on instanceof BlockEntity || on instanceof Level || on instanceof AbstractContainerMenu || on instanceof ItemStack || on instanceof net.minecraft.world.Container); }
    private static String named(Object o) { return o instanceof Class<?> x ? Type.getInternalName(x) : o instanceof Thing x && x.has.get("of") instanceof String y ? y : null; }
    @Override public Object instead(Object on, String owner, String name, String desc, Object[] a) {
        if (owner.equals("java/util/ServiceLoader") && a != null) { if (on == null) { String of = null; for (Object o : a) if (of == null) of = named(o); List<Object> all = new ArrayList<>(); if (of != null) for (String c : Mods.services(of)) all.add(paper.make(c, "()V", new Object[0], null)); his.add(all); return all; } if (name.equals("findFirst")) return ((List<?>) on).stream().findFirst(); if (name.equals("reload")) return null; }
        if (owner.equals("java/util/ServiceLoader$Provider")) return on;
        if (Paper.fits(owner, KEEP_OUT) && !(owner.equals("java/lang/System") && Paper.fits(name, "currentTimeMillis|nanoTime|arraycopy|identityHashCode|lineSeparator"))) return a == null ? NO_FIELD(desc) : none(Type.getReturnType(desc));
        if (desc.equals("Lnet/neoforged/api/distmarker/Dist;") || desc.endsWith(")Lnet/neoforged/api/distmarker/Dist;") && a != null && a.length == 0) return owner.equals("net/neoforged/api/distmarker/Dist") ? Paper.NO : net.neoforged.api.distmarker.Dist.CLIENT;
        if (a == null) return Paper.NO;
        if (owner.equals("net/neoforged/neoforge/network/PacketDistributor") && name.equals("sendToServer")) { send(a[0]); if (a.length > 1 && a[1] != null) for (Object m : (Object[]) a[1]) send(m); return null; }
        if (name.equals("sendToServer") && a.length > 0 && Arrays.stream(a).anyMatch(CustomPacketPayload.class::isInstance)) { for (Object m : a) if (m instanceof CustomPacketPayload) send(m); return null; } // (a library's own way to send)
        if (name.equals("appendHoverText") && on instanceof net.minecraft.world.item.BlockItem b && Mods.game(owner)) return paper.call(Opcodes.INVOKEVIRTUAL, Type.getInternalName(b.getBlock().getClass()), name, desc, b.getBlock(), a); // (the block's own words)
        if (name.equals("hasChannel")) return 1; if (on instanceof com.google.gson.GsonBuilder || on instanceof com.google.gson.Gson) return json(on, name, a);
        if (desc.endsWith(")Lnet/minecraft/server/MinecraftServer;")) return null; // (a player's client has no server in it)
        if (on instanceof net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<?> v && a.length == 0 && Paper.fits(name, "get|getRaw|getAs.*")) try { v.getRaw(); } catch (IllegalStateException e) { Object d = v.getDefault(); return d instanceof Boolean b && desc.endsWith("Z") ? (Object) (b ? 1 : 0) : d; } // (a client's own settings aren't loaded on a server: his stand as they came)
        if (on instanceof Level && name.equals("isClientSide")) return 1; if (on instanceof PlayerInteractEvent && name.equals("getSide")) return net.neoforged.fml.LogicalSide.CLIENT;
        if (on instanceof InputEvent.InteractionKeyMappingTriggered e) switch (name) { // (its class names one no server has, so what it can say isn't found on it)
            case "getKeyMapping" -> { return field(null, "net/minecraft/client/Options", e.isAttack() ? "keyAttack" : "keyUse", "Lnet/minecraft/client/KeyMapping;"); } case "isAttack" -> { return e.isAttack() ? 1 : 0; } case "isUseItem" -> { return e.isUseItem() ? 1 : 0; } case "isPickBlock" -> { return 0; } case "getHand" -> { return e.getHand(); } case "shouldSwingHand" -> { return e.shouldSwingHand() ? 1 : 0; } case "setSwingHand" -> { e.setSwingHand(!(a[0] instanceof Integer i) || i != 0); return null; } case "setCanceled" -> { e.setCanceled(!(a[0] instanceof Integer i) || i != 0); return null; } case "isCanceled" -> { return e.isCanceled() ? 1 : 0; } default -> { /* (the event's own) */ } }
        if (on instanceof net.neoforged.neoforge.client.event.MovementInputUpdateEvent && name.startsWith("get")) return name.equals("getInput") ? input : p;
        if (on == p && p instanceof com.claudemod.entity.ClaudeEntity g && name.endsWith("DeltaMovement")) { // (his speed as his own game has it, not the copy's at the server)
            var v = new net.minecraft.world.phys.Vec3[1]; g.owned(() -> v[0] = g.getDeltaMovement()); if (name.startsWith("get")) return new net.minecraft.world.phys.Vec3(v[0].x + 0.0, v[0].y + 0.0, v[0].z + 0.0);
            if (!alone) return null; /* (an event both sides hear: the server's run of it has moved him) */ if (!paper.guessed.isEmpty() || !Arrays.stream(a).allMatch(o -> o instanceof net.minecraft.world.phys.Vec3 || o instanceof Double)) { log("a mod would move him, but only by a guess, so he stays: " + paper.guessed + " (Client.instead)"); return null; }
            var to = a.length == 3 ? new net.minecraft.world.phys.Vec3(num(a[0]), num(a[1]), num(a[2])) : (net.minecraft.world.phys.Vec3) a[0]; g.owned(() -> g.setDeltaMovement(name.startsWith("add") ? v[0].add(to) : to)); drew = "a mod's own code moved you meanwhile"; return null; }
        if (on == p) switch (name) {
            case "closeContainer" -> { then(p::closeContainer); screen = null; return null; }
            case "displayClientMessage", "sendSystemMessage" -> { if (a[0] instanceof Component c) told.add(c.getString()); return null; }
            case "isLocalPlayer" -> { return 1; } case "isShiftKeyDown", "isCrouching", "isSecondaryUseActive" -> { return shift || p.isShiftKeyDown() ? 1 : 0; } default -> { /* (the rest is his own, and read) */ } }
        return Paper.NO;
    }
    private final Map<Object, Map<String, Object>> readers = new com.google.common.collect.MapMaker().weakKeys().makeMap();
    /** A mod's file read into its own classes. Gson makes real objects of them, and a server hasn't all those classes: so here it's done on paper, field by field, with the mod's own readers where it named some. */
    private Object json(Object on, String name, Object[] a) {
        if (on instanceof com.google.gson.GsonBuilder b) {
            if (name.equals("create")) { var g = b.create(); his.add(g); readers.put(g, readers.getOrDefault(b, Map.of())); return g; }
            if (a.length != 2 || !name.startsWith("registerType")) return Paper.NO; readers.computeIfAbsent(b, k -> new HashMap<>()).put(named(a[0]), a[1]); return a[0] instanceof Thing || a[1] instanceof Thing || a[1] instanceof Fn ? on : Paper.NO; }
        if (a.length != 2 || !Paper.fits(name, "fromJson|deserialize") || named(a[1]) == null || Mods.game(named(a[1])) && a[1] instanceof Class<?>) return Paper.NO; var g = (com.google.gson.Gson) on;
        try { return json(g, a[0] instanceof com.google.gson.JsonElement j ? j : a[0] instanceof java.io.Reader r ? g.fromJson(r, com.google.gson.JsonElement.class) : g.fromJson((String) a[0], com.google.gson.JsonElement.class), "L" + named(a[1]) + ";"); } catch (com.google.gson.JsonParseException | IllegalStateException | ClassCastException e) { throw new Paper.Thrown(e); }
    }
    private Object json(com.google.gson.Gson g, com.google.gson.JsonElement j, String type) {
        if (j == null || j.isJsonNull()) return null; switch (type.charAt(0)) { case 'Z': return j.getAsBoolean() ? 1 : 0; case 'J': return j.getAsLong(); case 'F': return j.getAsFloat(); case 'D': return j.getAsDouble(); case 'L': break; case '[': return g.fromJson(j, paper.real(type)); default: return j.getAsInt(); }
        int of = type.indexOf('<'); String cls = type.substring(1, of < 0 ? type.length() - 1 : of); Object by = readers.get(g).get(cls); var node = paper.node(cls); Class<?> real = paper.real(cls);
        if (by instanceof Fn f) return paper.apply(f, new Object[] {j, null, g}, Type.getObjectType("java/lang/Object")); if (by != null && (by instanceof Thing || !Mods.game(Type.getInternalName(by.getClass())))) return paper.call(Opcodes.INVOKEINTERFACE, "com/google/gson/JsonDeserializer", "deserialize", "(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Ljava/lang/Object;", by, new Object[] {j, null, g});
        if (of > 0 && real == Map.class) { int cut = type.indexOf(';', of) + 1; Map<Object, Object> m = new LinkedHashMap<>(); his.add(m); for (var e : j.getAsJsonObject().entrySet()) m.put(json(g, new com.google.gson.JsonPrimitive(e.getKey()), type.substring(of + 1, cut)), json(g, e.getValue(), type.substring(cut, type.length() - 2))); return m; }
        if (of > 0 && (real == List.class || real == Set.class)) { Collection<Object> l = real == Set.class ? new LinkedHashSet<>() : new ArrayList<>(); his.add(l); for (var e : j.getAsJsonArray()) l.add(json(g, e, type.substring(of + 1, type.length() - 2))); return l; }
        if (node == null) return real == null ? blank(cls) : g.fromJson(j, real); if ((node.access & Opcodes.ACC_ENUM) != 0) return paper.getStatic(cls, j.getAsString(), "L" + cls + ";");
        Thing t = new Thing(cls); if (node.methods.stream().anyMatch(m -> m.name.equals("<init>") && m.desc.equals("()V"))) paper.make(cls, "()V", new Object[0], t); t.built = true;
        for (String c : paper.line(cls)) if (paper.node(c) != null) for (FieldNode f : paper.node(c).fields) if ((f.access & (Opcodes.ACC_STATIC | Opcodes.ACC_TRANSIENT)) == 0) { String n = f.name; if (f.visibleAnnotations != null) for (var x : f.visibleAnnotations) if (x.desc.equals("Lcom/google/gson/annotations/SerializedName;")) n = (String) x.values.get(1);
            if (j.getAsJsonObject().get(n) instanceof com.google.gson.JsonElement v && !v.isJsonNull()) t.has.put(f.name, json(g, v, f.signature == null ? f.desc : f.signature)); } return t;
    }
    private Object NO_FIELD(String desc) { return none(Type.getType(desc)); }

    @Override public Object none(Type t) {
        switch (t.getSort()) { case Type.VOID: return null; case Type.LONG: return Unknown.J; case Type.FLOAT: return Unknown.F; case Type.DOUBLE: return Unknown.D; case Type.ARRAY: paper.vague.add(t.getClassName()); return null; case Type.OBJECT: break; default: return Unknown.I; }
        String c = t.getInternalName(); Object r = switch (c) {
            case "net/minecraft/client/Minecraft" -> mc; case "net/minecraft/client/multiplayer/ClientPacketListener", "net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl", "net/minecraft/network/Connection" -> link; case "net/minecraft/client/multiplayer/MultiPlayerGameMode" -> hands; case "net/minecraft/client/gui/Font" -> font; case "net/minecraft/client/gui/GuiGraphics" -> pen();
            case "net/minecraft/client/player/LocalPlayer", "net/minecraft/client/player/AbstractClientPlayer", "net/minecraft/world/entity/player/Player" -> p; case "net/minecraft/world/level/Level", "net/minecraft/client/multiplayer/ClientLevel" -> p.level(); case "net/minecraft/world/entity/player/Inventory" -> p.getInventory();
            case "net/minecraft/core/RegistryAccess", "net/minecraft/core/HolderLookup$Provider" -> p.registryAccess(); case "net/minecraft/server/packs/resources/ResourceManager" -> { his.add(Mods.assets); yield Mods.assets; } case "net/minecraft/network/protocol/PacketFlow" -> net.minecraft.network.protocol.PacketFlow.CLIENTBOUND; case "net/neoforged/fml/LogicalSide" -> net.neoforged.fml.LogicalSide.CLIENT; case "net/neoforged/api/distmarker/Dist" -> net.neoforged.api.distmarker.Dist.CLIENT;
            case "java/util/Locale" -> java.util.Locale.US; // (his client's language, as his words are)
            case "java/lang/String", "java/lang/CharSequence" -> DARK; case "net/minecraft/network/chat/Component", "net/minecraft/network/chat/MutableComponent", "net/minecraft/network/chat/FormattedText" -> Component.literal(DARK); case "net/minecraft/world/item/ItemStack" -> ItemStack.EMPTY; case "java/util/Optional" -> Optional.empty();
            case "java/util/List", "java/util/Collection", "java/lang/Iterable", "java/util/ArrayList" -> new ArrayList<>(); case "java/util/Set" -> new HashSet<>(); case "java/util/Map" -> new HashMap<>(); case "net/minecraft/server/MinecraftServer", "net/minecraft/client/server/IntegratedServer" -> null; default -> blank(c); };
        if (r instanceof Collection<?> || r instanceof Map<?, ?> || r instanceof Component) his.add(r); if (r == DARK || r == ItemStack.EMPTY || r instanceof Optional<?> || r instanceof Collection<?> || r instanceof Map<?, ?> || r instanceof Component) paper.vague.add(t.getClassName()); return r; // (an empty one looks like any other later on)
    }
    @Override public Object field(Object on, String owner, String name, String desc) {
        if (on != null && !(on instanceof Thing)) return on instanceof Level && name.equals("isClientSide") ? 1 : on == p && name.equals("input") && input != null ? input : on == p && (name.equals("connection") || name.equals("server")) ? name.equals("server") ? null : link : Paper.NO;
        if (on == mc) switch (name) { case "screen": if (paper.starting) return null; /* (a player's game starts them up before any window) */ if (screen != null || menu == null) return screen; Thing own = new Thing("net/minecraft/client/gui/screens/inventory/AbstractContainerScreen"); own.has.put("menu", menu); own.has.put("title", title); return own; /* (the game's own, which a mod may put its own in place of) */ case "hitResult": return p.pick(p.blockInteractionRange(), 1, false); case "cameraEntity": return p; default: break; }
        if (owner.equals("net/minecraft/client/player/Input") && desc.equals("Z")) return down(called(name)) ? 1 : 0;
        if (owner.equals("net/minecraft/client/Options") && desc.equals("Lnet/minecraft/client/KeyMapping;")) return consts.computeIfAbsent(name, k -> { Thing t = new Thing("net/minecraft/client/KeyMapping"); t.says = called(name); return t; });
        if (on != null) switch (name) {
            case "visible", "active": return 1; case "isHovered", "x", "y", "leftPos", "topPos", "titleLabelY", "scrollOffs": return desc.equals("I") || desc.equals("Z") ? 0 : none(Type.getType(desc)); case "width": return WIDE; case "height": return HIGH; case "imageWidth": return 176; case "imageHeight": return 166; case "titleLabelX", "inventoryLabelX": return 8; case "inventoryLabelY": return 72; case "lineHeight": return 9; case "hoveredSlot": return null;
            case "children", "renderables", "narratables": { List<Object> k = ((Thing) on).kids; his.add(k); return k; } case "minecraft": return mc; default: break; }
        Object v = none(Type.getType(desc)); if (on == null && v instanceof Thing t && t.blank && (desc.equals("L" + owner + ";") || desc.startsWith("L" + owner + "$"))) { t.name = name; return consts.computeIfAbsent(owner + "." + name, k -> t); } return v; // (one of a kind, as an enum's are)
    }
    private final Map<String, Object> consts = new HashMap<>();

    // ------------------------------------------------------------------ Paper.World: what only a player's game does

    private static final String NOW = "(?i)(execute|enqueue|submit|tell|run|queue|schedule|invoke|call|defer).*", NO_CLICK = "(?i).*(render|draw|tooltip|responder|narrat|configure|layout|tick|format|filter|listen|close|surface|animat|hover|focus|scroll).*", DRAWS = "(?i)(draw|render|text|print|blit).*";
    private boolean is(Thing t, String cls) { return paper.is(t, cls); }
    private static final Set<String> WIDGETS = Set.of("Button", "AbstractButton", "AbstractSliderButton", "EditBox", "MultiLineEditBox", "Checkbox", "ImageButton", "PlainTextButton", "StateSwitchingButton", "CycleButton", "SpriteIconButton", "StringWidget", "AbstractStringWidget", "MultiLineTextWidget", "AbstractScrollWidget", "LockIconButton", "PageButton", "ExtendedButton", "ExtendedSlider");
    /** Which of the game's client classes is the other's kind, as far as code asks. */
    private boolean kin(String is, String of, Object real) {
        if (is.equals(of)) return true; if (real != null) return real == p && is.startsWith("net/minecraft/client/player/") || real instanceof Level && is.endsWith("/ClientLevel"); String a = is.substring(is.lastIndexOf('/') + 1), b = of.substring(of.lastIndexOf('/') + 1);
        if (b.equals("AbstractWidget") || b.equals("Renderable") || b.equals("GuiEventListener") || b.equals("LayoutElement") || b.equals("NarratableEntry")) return WIDGETS.contains(a) || a.equals("AbstractWidget") || a.endsWith("Screen") && !b.equals("AbstractWidget"); if (b.equals("AbstractButton")) return a.endsWith("Button") || a.equals("Checkbox"); if (b.equals("Button")) return Paper.fits(a, "(Image|Extended|Page|SpriteIcon|PlainText)Button");
        return b.equals("Screen") && a.endsWith("Screen") || b.equals("AbstractContainerScreen") && is.contains("/screens/inventory/");
    }
    private String words(Object o) {
        if (o instanceof Component c) return c.getString(); if (o instanceof String s) return s; if (o instanceof FormattedText f) return f.getString(); if (o instanceof ItemStack s) return s.isEmpty() ? null : Stacks.say(s);
        if (o instanceof FormattedCharSequence f) { StringBuilder b = new StringBuilder(); f.accept((i, st, ch) -> { b.appendCodePoint(ch); return true; }); return b.toString(); } if (o instanceof Optional<?> x) return x.map(this::words).orElse(null);
        if (o instanceof Collection<?> l && !l.isEmpty() && l.size() <= 60) { List<String> all = new ArrayList<>(); for (Object x : l) { String s = words(x); if (s != null && !s.isBlank()) all.add(s); } return all.isEmpty() ? null : String.join(" / ", all); } return null;
    }
    private String words(Object[] a) { List<String> all = new ArrayList<>(); boolean text = false; for (Object o : a) text |= !(o instanceof String) && !(o instanceof ItemStack) && words(o) != null; for (Object o : a) { String s = text && o instanceof String ? null : words(o); if (s != null && !s.isBlank()) all.add(s); } return all.isEmpty() ? null : String.join(" ", all); }
    /** Cut to a width: here all is one line. */
    private static List<Object> line(FormattedText f) { return new ArrayList<>(List.of(net.minecraft.locale.Language.getInstance().getVisualOrder(f))); }
    /** Where the pen's own 0, 0 is just now: a window's slots are drawn from its corner. */
    /** Where a drawing begins, and how big: a click goes by the screen. (A guide book draws its map at 0.7, and he clicked beside each entry: stage 3990) */ private double[] origin = {0, 0, 1, 1}; private Thing pose; private final java.util.ArrayDeque<double[]> origins = new java.util.ArrayDeque<>();
    private void wrote(String s, Object[] a) {
        int[] at = {-1, -1}; int n = 0; for (Object o : a) if (n < 2 && (o instanceof Integer || o instanceof Float || o instanceof Unknown)) { at[n] = o instanceof Number i ? (int) (origin[n] + i.doubleValue() * origin[n + 2]) : -1; n++; } int x = at[0], y = at[1], h = Arrays.stream(a).anyMatch(o -> o instanceof ItemStack) ? 16 : 9;
        for (int[] f : frames) if (y >= 0 && (y + h <= f[1] || y >= f[3] || x >= f[2])) return; // (a list draws more than its frame shows)
        for (Word w : texts) if (w.says.equals(s) && Math.abs(w.x - x) < 2 && Math.abs(w.y - y) < 2) return; texts.add(new Word(s, x, y)); // (its shadow)
    }
    private void take(Thing on, String name, Object[] a) {
        for (Object o : a) if (o instanceof Fn f) { boolean does = f.as.getReturnType() == Type.VOID_TYPE; if ((does || f.as.getArgumentTypes().length == 0) && !name.equals("<init>") && Paper.fits(name, NOW)) { Type[] in = f.as.getArgumentTypes(); Object[] with = new Object[in.length]; for (int i = 0; i < with.length; i++) with[i] = none(in[i]); paper.apply(f, with, Type.VOID_TYPE); }
                else if (name.toLowerCase().contains("responder") || name.toLowerCase().contains("onchanged")) on.has.put("responder", f); else if (does && !Paper.fits(name, NO_CLICK) && !Paper.fits(f.sam, NO_CLICK) /* (how it lays out what it holds, handed to its maker) */) on.clicks.put(name, f); }
            else if (o instanceof Thing t && t != mc && t != link && t != hands && t != font && t != on && !t.blank && !t.cls.endsWith("/GuiGraphics") && !on.kids.contains(t)) on.kids.add(t);
    }

    @Override public Object client(Thing on, String owner, String name, String desc, Object[] a) {
        if (name.equals("instanceof")) return kin(owner, desc, a.length == 0 ? null : a[0]); Type ret = Type.getReturnType(desc); if (says(owner, name)) { if (a[0] instanceof Component c) told.add(c.getString()); return null; }
        if (owner.endsWith("/RegisterGuiLayersEvent") && name.startsWith("register") && home instanceof IModFile f) { Object l = a[a.length - 1]; layers.get(f).add(() -> { Object[] with = {pen(), none(Type.getObjectType("net/minecraft/client/DeltaTracker"))}; if (l instanceof Thing t) virtual(t, "render", "(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", with); else if (l instanceof Fn x) paper.apply(x, with, Type.VOID_TYPE); }); return null; }
        if (on == null) return ofGame(owner, name, ret, a);
        if (on == mc) switch (name) {
            case "setScreen": show(a[0] instanceof Thing s ? s : null); return null; case "pushGuiLayer": if (a[0] instanceof Thing s) lay(s); return null; case "popGuiLayer": lift(screen); return null; case "getInstance": return mc; case "getCameraEntity": return p; case "getOverlay": return null; case "isSameThread", "isWindowActive": return 1; case "hasSingleplayerServer", "isLocalServer", "isSingleplayer", "isPaused", "isDemo": return 0; default: break; }
        if (on == link || ret.getSort() == Type.VOID && Arrays.stream(a).anyMatch(o -> o instanceof CustomPacketPayload c && his.contains(c)) && Paper.fits(name.toLowerCase(), ".*send.*|reply")) { if (Paper.fits(name, "(?i)send.*(command|chat).*")) { ClaudeMod.LOGGER.info("[Claude client] not sent: the button types {} (Client.client)", Arrays.toString(a)); sent.add("not sent: that button types a chat line or command, " + Arrays.toString(a)); return none(ret); } if (Paper.fits(name.toLowerCase(), ".*send.*|reply")) { for (Object o : a) if (o instanceof CustomPacketPayload || o instanceof net.minecraft.network.protocol.Packet<?>) send(o instanceof ServerboundCustomPayloadPacket c ? c.payload() : o); return none(ret); } }
        if (on == hands && name.equals("handleInventoryButtonClick")) { int id = whole(a[1]); then(() -> { if (p.containerMenu == menu && menu != null) { sent.add("button " + id + " of the window"); p.containerMenu.clickMenuButton(p, id); p.containerMenu.broadcastChanges(); } }); return null; }
        if (on == hands && name.equals("handleInventoryMouseClick") || name.equals("slotClicked") && a.length == 4) { int slot = whole(a[1]), b = whole(a[2]); ClickType how = (ClickType) a[3]; then(() -> { if (p.containerMenu == menu && menu != null && slot < menu.slots.size()) { sent.add("a click on slot " + slot); menu.clicked(slot, b, how, p); menu.broadcastChanges(); } }); return null; }
        if (on.cls.endsWith("/KeyMapping") || is(on, "net/minecraft/client/KeyMapping")) { if (name.equals("<init>")) { for (Object o : a) if (o instanceof String s && on.says.isEmpty()) on.says = s; else if (o instanceof Integer i) on.has.put("code", i); else if (o instanceof Thing k && k.name.equals("UNKNOWN")) on.has.put("code", -1); if (home instanceof IModFile f) keys.put(on.says, f); return null; } boolean down = on.says.equals(key); took |= down && !name.equals("getName"); if (name.equals("consumeClick")) return down && phase == 0 && clicked.add(on) ? 1 : 0; if (name.equals("isDown")) return down(on.says) || Integer.valueOf(340).equals(on.has.get("code")) && down("key.sneak") ? 1 : 0; /* (whoever asks: he has it down, or it lies on shift and he crouches) */ if (name.equals("isUnbound")) return Integer.valueOf(-1).equals(on.has.get("code")) ? 1 : 0; if (Paper.fits(name, "matches.*|isActiveAndMatches")) return down ? 1 : 0; if (name.equals("getName")) return on.says; if (name.equals("getKey")) { Thing k = new Thing("com/mojang/blaze3d/platform/InputConstants$Key"); k.has.put("value", down ? 1 : 2); return k; } }
        if (on.name.equals("UNKNOWN") && name.equals("getValue")) return -1;
        if (owner.contains("/client/event/") && Paper.fits(name, "getKey|getKeyCode|getAction")) return name.equals("getAction") && phase == 2 ? 0 : 1; if (name.equals("hasChannel")) return 1;
        if (owner.equals("java/util/ServiceLoader$Provider")) return on; if (on.cls.endsWith("KeyConflictContext") && name.equals("isActive")) return on.name.equals("UNIVERSAL") || on.name.equals("GUI") == (screen != null) ? 1 : 0;
        if (on == font || is(on, "net/minecraft/client/gui/Font")) { String s = a.length > 0 ? words(a[0]) : null; if (name.equals("width")) return s == null ? 0 : 6 * s.length(); if (name.equals("plainSubstrByWidth") && a[1] instanceof Integer n && s != null) return s.substring(0, Math.max(0, Math.min(s.length(), n / 6))); if (name.equals("split") && a[0] instanceof FormattedText f) return line(f); return none(ret); }
        if (name.equals("pose") && on.cls.endsWith("GuiGraphics")) return pose; if (on == pose && pose != null) switch (name) { case "pushPose": origins.push(origin.clone()); break; case "popPose": if (!origins.isEmpty()) origin = origins.pop(); break; case "translate": origin[0] += num(a[0]) * origin[2]; origin[1] += num(a[1]) * origin[3]; break; case "scale": for (int i = 0; i < 2; i++) if (a[i] instanceof Number by) origin[i + 2] *= by.doubleValue(); break; default: break; }
        if (on.cls.endsWith("GuiGraphics") || is(on, "net/minecraft/client/gui/GuiGraphics")) { if (name.toLowerCase().contains("tooltip")) { if (words(a) instanceof String s) tips.add(s); } else if (Paper.fits(name, DRAWS)) { String s = words(a); if (s != null) wrote(s, a); } if (name.equals("guiWidth")) return WIDE; if (name.equals("guiHeight")) return HIGH; if (name.equals("enableScissor") && a.length == 4) frames.push(Arrays.stream(a).allMatch(Integer.class::isInstance) ? Arrays.stream(a).mapToInt(Client::whole).toArray() : new int[] {0, 0, WIDE, HIGH}); if (name.equals("disableScissor")) frames.poll(); return none(ret); }
        if (on.cls.equals("net/minecraft/client/DeltaTracker")) return 1f; /* (his client draws once a tick, at the end of it) */
        if (name.equals("getGuiScaledWidth")) return WIDE; if (name.equals("getGuiScaledHeight")) return HIGH; if (name.equals("getGuiScale")) return 1d; if (name.equals("showDebugScreen") || name.equals("isDetached")) return 0; /* (he has no F3 screen up, and looks out of his own eyes) */ if (on == hands && name.equals("getPlayerMode")) return p.gameMode.getGameModeForPlayer(); if (name.equals("isFocused") && a.length == 0 && !on.has.containsKey("focused")) return on == focus ? 1 : 0; // (his window is as big as `field` says)
        boolean screens = is(on, "net/minecraft/client/gui/screens/Screen") || on == screen;
        if (name.equals("<init>")) { for (Object o : a) { if (o instanceof AbstractContainerMenu) on.has.putIfAbsent("menu", o); if (o instanceof Component) on.has.putIfAbsent(screens ? "title" : "message", o); } if (screens) return null; int n = 0; while (n < 4 && n < a.length && a[n] instanceof Integer) n++; if (n == 4) { on.has.put("x", a[0]); on.has.put("y", a[1]); on.has.put("width", a[2]); on.has.put("height", a[3]); } String s = words(a); if (s != null) on.says = s; take(on, name, a); return null; }
        if (screens) switch (name) {
            case "addRenderableWidget", "addWidget", "addRenderableOnly": if (!on.kids.contains(a[0])) on.kids.add(a[0]); return a[0]; case "removeWidget": on.kids.remove(a[0]); return null; case "clearWidgets": on.kids.clear(); return null; case "rebuildWidgets": on.kids.clear(); reads(1, on, "init", "()V"); return null;
            case "isHovering": if (a.length == 3 && a[0] instanceof net.minecraft.world.inventory.Slot s) return under(on, s, a[1], a[2]) ? 1 : 0; if (a.length == 6) { double x = num(a[4]) - left(on, "leftPos"), y = num(a[5]) - left(on, "topPos"); return x >= whole(a[0]) - 1 && x < whole(a[0]) + whole(a[2]) + 1 && y >= whole(a[1]) - 1 && y < whole(a[1]) + whole(a[3]) + 1 ? 1 : 0; } return 0;
            case "children": his.add(on.kids); return on.kids; case "getMenu": return on.has.get("menu"); case "getTitle": return on.has.get("title"); case "getGuiLeft": return left(on, "leftPos"); case "getGuiTop": return left(on, "topPos"); case "getXSize": return on.has.getOrDefault("imageWidth", 176); case "getYSize": return on.has.getOrDefault("imageHeight", 166);
            case "setTooltipForNextRenderPass": if (words(a) instanceof String s) tips.add(s); return null; case "getSlotUnderMouse": return on.has.get("hoveredSlot");
            case "render": on.has.put("hoveredSlot", over); virtual(on, "renderBackground", DRAW, a); if (on.has.get("menu") != null) { double[] was = origin; origin = new double[] {was[0] + left(on, "leftPos") * was[2], was[1] + left(on, "topPos") * was[3], was[2], was[3]}; try { virtual(on, "renderLabels", "(Lnet/minecraft/client/gui/GuiGraphics;II)V", a[0], a[1], a[2]); } finally { origin = was; } } return null;
            case "renderBackground": if (on.has.get("menu") != null) virtual(on, "renderBg", "(Lnet/minecraft/client/gui/GuiGraphics;FII)V", a[0], a[3], a[1], a[2]); return null;
            case "onClose": if (on.has.get("menu") != null) { then(p::closeContainer); screen = null; } else lift(on); return null; case "init", "added", "removed", "tick", "containerTick", "resize", "renderBg", "renderLabels", "renderTooltip", "setInitialFocus", "setFocused": return none(ret);
            case "mouseClicked": { for (Object k : List.copyOf(on.kids)) if (k instanceof Thing t && by(t, name, desc) && whole(virtual(t, name, desc, a)) == 1) return 1; if (!(on.has.get("menu") instanceof AbstractContainerMenu)) return 0; // (what stands on it first, then the slot under the mouse, as in the game)
                if (!(virtual(on, "findSlot", "(DD)Lnet/minecraft/world/inventory/Slot;", a[0], a[1]) instanceof net.minecraft.world.inventory.Slot s)) return 0; virtual(on, "slotClicked", SLOT, s, s.index, whole(a[2]), shift ? ClickType.QUICK_MOVE : ClickType.PICKUP); return 1; }
            case "findSlot": if (on.has.get("menu") instanceof AbstractContainerMenu m) for (var s : m.slots) if (s.isActive() && under(on, s, a[0], a[1])) return s; return null; case "getFocused": return on.kids.contains(focus) ? focus : null;
            case "charTyped": return on.kids.contains(focus) && (boxes(focus) || by(focus, name, desc)) ? virtual(focus, name, desc, a) : 0; case "keyPressed", "mouseReleased", "mouseDragged", "mouseScrolled": return 0; default: break; }
        if (name.equals("mouseClicked") && by(on, "children", "()Ljava/util/List;")) { if (virtual(on, "children", "()Ljava/util/List;") instanceof Collection<?> l) for (Object k : List.copyOf(l)) if (k instanceof Thing t && by(t, name, desc) && whole(virtual(t, name, desc, a)) == 1) return 1; return 0; } // (a thing that holds others, as the game has it)
        if (name.equals("mouseClicked") && is(on, LINE)) return 1; if (name.equals("charTyped") && boxes(on)) { holds(on, (on.has.get("value") instanceof String v ? v : "") + (char) whole(a[0])); return 1; }
        if (lists(on)) switch (name) {
            case "children": his.add(on.kids); return on.kids; case "getItemCount": return on.kids.size(); case "getEntry": return on.kids.get(whole(a[0])); case "getSelected": return on.has.get("selected"); case "addEntry": on.kids.add(a[0]); return on.kids.size() - 1;
            case "clearEntries", "replaceEntries": on.kids.clear(); on.has.remove("selected"); if (a.length > 0) on.kids.addAll((Collection<?>) a[0]); return null;
            case "mouseScrolled": on.has.put("scrollAmount", Math.clamp(num(on.has.get("scrollAmount")) - Math.signum(num(a[3])) * LINES, 0d, (double) (Math.max(0, on.kids.size() - 1) / LINES * LINES))); return 1; default: break; }
        return thing(on, name, ret, a);
    }
    private boolean under(Thing screen, net.minecraft.world.inventory.Slot s, Object at, Object down) { double x = num(at) - left(screen, "leftPos") - at(s, "x"), y = num(down) - left(screen, "topPos") - at(s, "y"); return x >= -1 && x < 17 && y >= -1 && y < 17; }
    /** Where a slot lies for him: a screen may lay them out anew, and the server's stay as they were. */
    private int at(net.minecraft.world.inventory.Slot s, String of) { return whole(paper.getField(s, "net/minecraft/world/inventory/Slot", of, "I")); }
    private static double num(Object o) { return o instanceof Number n ? n.doubleValue() : 0; } private static int left(Thing t, String of) { return whole(t.has.get(of)); }
    private static int whole(Object o) { return o instanceof Number n ? n.intValue() : 0; }

    /** What any of its things does: keeps what's set on it and answers with that, holds what's put on it, and what a click on it runs. */
    private Object thing(Thing on, String name, Type ret, Object[] a) {
        take(on, name, a); String low = name.toLowerCase(), prop = Paper.fits(name, "(set|get|is|has)[A-Z].*") ? Character.toLowerCase(name.charAt(name.startsWith("is") ? 2 : 3)) + name.substring(name.startsWith("is") ? 3 : 4) : name;
        if (a.length == 0) { if (on.has.containsKey(prop) && on.has.get(prop) != null) return on.has.get(prop); if (prop.equals("cursorPosition")) return on.has.get("value") instanceof String v ? v.length() : 0; if (low.startsWith("clear")) { on.kids.clear(); return ret.getSort() == Type.VOID ? null : on; } if (prop.equals("value") && ret.getSort() == Type.OBJECT && ret.getInternalName().equals("java/lang/String")) return ""; if (prop.equals("message") && ret.getSort() == Type.OBJECT) return Component.literal(on.says); if (Paper.fits(prop, "x|y|width|height|visible|active")) return field(on, on.cls, prop, ret.getDescriptor()); }
        if (a.length == 1 && !(a[0] instanceof Fn) && !Paper.fits(low, "(get|find|remove|child|is|has).*")) on.has.put(prop, a[0]); if (low.startsWith("remove")) for (Object o : a) on.kids.remove(o); if (low.equals("id") && on.name.isEmpty() && a.length == 1 && a[0] instanceof String id) on.name = id;
        String s = words(a); if (s != null && !Paper.fits(low, "(get|find|remove|childby|is|has|id|setvalue|value|sethint|setsuggestion|insert).*")) on.says = s; if (low.equals("sethint") && on.says.isBlank() && s != null) on.says = s;
        if (Paper.fits(name, DRAWS) && a.length > 0 && a[0] instanceof Thing g && g.cls.endsWith("GuiGraphics")) { if (!on.says.isBlank()) wrote(on.says, a); return none(ret); }
        if (ret.getSort() != Type.OBJECT) return none(ret); String r = ret.getInternalName();
        if (Paper.fits(low, "build|create|finish") || on.cls.endsWith("Builder") && !r.endsWith("Builder") && !r.startsWith("java/") && !r.startsWith("net/minecraft/network/")) { on.cls = r; on.blank = false; return on; }
        boolean asks = Paper.fits(low, "(get|find|child|lookup|widget|element|component).*") && Arrays.stream(a).noneMatch(o -> o instanceof Thing t && !t.cls.equals("java/lang/Class") || o instanceof Fn);
        if (!asks && (r.equals(on.cls) || is(on, r))) return on; Object v = none(ret); if (!(v instanceof Thing t) || !t.blank) return v; if (!asks && a.length > 0 && Mods.file(r) != null) return on; // (set and handed back, as a library's own calls on a widget do)
        String of = Arrays.stream(a).filter(o -> o instanceof String || o instanceof Number).map(String::valueOf).reduce("", (x, y) -> x + " " + y).strip(), k = name + "(" + of + ")"; if (on.has.get(k) instanceof Thing had) return had;
        for (Object o : a) { String c = named(o); if (c != null) { t.cls = c; t.blank = false; } } if (t.blank && asks && !of.isEmpty()) t.blank = false; if (!t.blank) { t.name = of; on.kids.add(t); } on.has.put(k, t); return t;
    }
    private Object ofGame(String owner, String name, Type ret, Object[] a) {
        String c = owner.substring(owner.lastIndexOf('/') + 1);
        if (c.equals("Minecraft") && name.equals("getInstance")) return mc; if (name.equals("hasShiftDown")) return shift || p.isShiftKeyDown() ? 1 : 0; if (Paper.fits(name, "has(Control|Alt)Down|isKeyDown|is(Cut|Copy|Paste|SelectAll)")) return 0;
        if (c.equals("I18n")) return name.equals("exists") ? (Object) (net.minecraft.locale.Language.getInstance().has((String) a[0]) ? 1 : 0) : Component.translatable((String) a[0], a.length > 1 && a[1] instanceof Object[] x ? Arrays.stream(x).map(o -> o == null ? "null" : o instanceof Thing || o instanceof Unknown ? DARK : o).toArray() : new Object[0]).getString();
        if (Paper.fits(name, DRAWS) && Arrays.stream(a).anyMatch(o -> o instanceof Thing t && t.cls.endsWith("GuiGraphics"))) { String s = words(a); if (s != null) wrote(s, a); return none(ret); }
        if (name.equals("wrapComponents") && a[0] instanceof FormattedText f) return line(f); if (ret.getSort() != Type.OBJECT) { take(new Thing(owner), name, a); return none(ret); } Object v = none(ret); if (!(v instanceof Thing t) || !t.blank) return v;
        t.blank = false; String s = words(a); if (s != null) t.says = s; take(t, name, a); return t;
    }
}
