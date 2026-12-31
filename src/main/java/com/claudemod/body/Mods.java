package com.claudemod.body;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import com.claudemod.ClaudeMod;

import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.locating.IModFile;

/** The mods' own class files: where a mod's client takes a message, a window or a key. Read on a thread of its own, one mod at a time and only when something of it comes up. */
public final class Mods {
    private Mods() {}
    private static final String[] GAME = {"net/minecraft/", "net/neoforged/", "com/mojang/", "java/", "javax/", "jdk/", "sun/", "[", "it/unimi/", "com/google/", "io/netty/", "org/slf4j/", "org/apache/", "org/joml/", "org/lwjgl/", "org/spongepowered/", "org/objectweb/", "org/jetbrains/"};
    /** The game's, the loader's or a library's they ship: never a mod's. */
    static boolean game(String cls) { if (cls.startsWith(Paper.LOADER)) return false; for (String g : GAME) if (cls.startsWith(g)) return true; return false; }

    /** What one mod file's client code takes, each a method {class, name, descriptor}: hears: the server's messages, by their class; opens: those of them that put something before his eyes, a screen or a line of text; windows: where it says which screen draws which window; keys: what listens for one; starts: what a player's game runs of it at the start and a server doesn't: {class} alone: a class both start with; shows: a right-click's own code that does that without the server; told: what listens for a click, a notch of the wheel or a step (TOLD), by which of them; ticks: what of its own tick notes something those go by; holds: what asks the game for its own keys, each tick or as one goes down; draws: a window's class to the screens made from one; edges: what writes or draws over a player's view while no screen is up. */
    record Code(IModFile file, Map<String, List<String[]>> hears, Set<String> opens, List<String[]> windows, List<String[]> keys, List<String[]> starts, List<String[]> shows, Map<String, List<String[]>> told, List<String[]> ticks, List<String[]> holds, Map<String, List<String>> draws, List<String[]> edges, /** What writes under a thing's name when the mouse is on it. */ List<String[]> tips) {}

    /** What lies in the mods' files for a player's game to read: how a screen is laid out, a book's pages. */ static volatile net.minecraft.server.packs.resources.ResourceManager assets;
    private static volatile Map<String, IModFile> home; private static Map<String, List<String>> kids; private static volatile Map<IModFile, List<String>> binders; private static volatile Set<IModFile> hearers = Set.of(), holders, edged, tips;
    private static final Map<IModFile, Code> read = new ConcurrentHashMap<>(); private static final Set<Object> asked = ConcurrentHashMap.newKeySet();
    private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "claude-mods-reader"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); return t; });

    /** The mod file that class is in; null: none of them, or not known yet. */
    static IModFile file(String cls) { var h = home; return h == null ? null : h.get(cls); }
    static byte[] bytes(String cls) {
        IModFile f = game(cls) ? null : file(cls); if (f == null) return null;
        try { var p = f.findResource(cls + ".class"); return p != null && Files.exists(p) ? Files.readAllBytes(p) : null; } catch (IOException e) { return null; }
    }
    /** The classes the mods' own files name for that service, as Java's ServiceLoader finds them. */
    static List<String> services(String itf) { return named.computeIfAbsent(itf, k -> { List<String> out = new ArrayList<>(); for (var f : ModList.get().getModFiles()) try { var p = f.getFile().findResource("META-INF/services/" + k.replace('/', '.')); if (p != null && Files.exists(p)) for (String l : Files.readAllLines(p)) { String c = l.replaceAll("#.*", "").strip().replace('.', '/'); if (!c.isEmpty()) out.add(c); } } catch (IOException e) { /* (not to be read: none) */ } return out; }); }
    private static final Map<String, List<String>> named = new HashMap<>();
    /** The mods' files, read from now on out of the game's way: his first window, key or icon needs them, and shouldn't have to wait. */
    static void ready() { if (home == null) binders(); }
    private static void later(Object what, Runnable r) { if (asked.add(what)) READER.execute(() -> { long from = System.nanoTime(); try { index(); r.run(); } catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.warn("[Claude client] {} couldn't be read (Mods.later)", what, e); } ClaudeMod.LOGGER.info("[Claude client] {} read in {} ms (Mods.later)", what, (System.nanoTime() - from) / 1_000_000); }); }

    /** The code of the mod file that class is in. null: still being read, ask again. */
    public static Code of(String cls) {
        if (home == null) { later(cls, () -> of(cls)); return null; } IModFile f = file(cls); return f == null ? NONE : of(f);
    }
    static Code of(IModFile f) {
        Code c = read.get(f); if (c != null) return c;
        later(f, () -> { Code r = NONE; try { r = read(f); } finally { read.put(f, r); } }); return null;
    }
    /** It changes the game's own widgets, and what it builds on is what it made of them. */
    static boolean rewrites(IModFile f) { return f != null && rewrites.computeIfAbsent(f, k -> k.getScanResult().getAnnotations().stream().anyMatch(a -> a.annotationType().getClassName().equals("org.spongepowered.asm.mixin.Mixin") && String.valueOf(a.annotationData().get("value")).contains("net/minecraft/client/gui/components/AbstractWidget;") && bytes(a.clazz().getInternalName()) instanceof byte[] b && (new ClassReader(b).getAccess() & Opcodes.ACC_INTERFACE) == 0)); }
    private static final Map<IModFile, Boolean> rewrites = new ConcurrentHashMap<>();
    private static final Code NONE = new Code(null, Map.of(), Set.of(), List.of(), List.of(), List.of(), List.of(), Map.of(), List.of(), List.of(), Map.of(), List.of(), List.of());
    /** The mod files with keys of their own, each with the classes that name one. null: still being read. */
    static Map<IModFile, List<String>> binders() {
        if (binders == null) later("which mods have keys", () -> { Map<IModFile, List<String>> out = new LinkedHashMap<>(); Set<IModFile> turns = new LinkedHashSet<>(), asks = new LinkedHashSet<>(), edge = new LinkedHashSet<>(), tip = new LinkedHashSet<>(); try { byte[] word = "net/minecraft/client/KeyMapping".getBytes(StandardCharsets.UTF_8), event = LOADER.getBytes(StandardCharsets.UTF_8), all = OPTIONS.getBytes(StandardCharsets.UTF_8), moves = INPUT.getBytes(StandardCharsets.UTF_8), mouse = ("L" + MOUSE + ";").getBytes(StandardCharsets.UTF_8); for (var e : home.entrySet()) if (!game(e.getKey())) { byte[] b = bytes(e.getKey()); if (b != null && holds(b, word)) out.computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(e.getKey()); if (b != null && !turns.contains(e.getValue()) && holds(b, event) && TOLD.stream().anyMatch(t -> holds(b, t.getBytes(StandardCharsets.UTF_8)))) turns.add(e.getValue()); if (b != null && holds(b, mouse)) turns.add(e.getValue()); if (b != null && (holds(b, word) && holds(b, all) || holds(b, moves))) asks.add(e.getValue()); if (b != null && EDGES.stream().anyMatch(t -> holds(b, (LOADER + t).getBytes(StandardCharsets.UTF_8)))) edge.add(e.getValue()); if (b != null && holds(b, (LOADER + TIP).getBytes(StandardCharsets.UTF_8))) tip.add(e.getValue()); } } finally { hearers = turns; edged = edge; tips = tip; holders = Set.copyOf(asks); binders = out; } asks.addAll(turns); for (IModFile f : asks) { of(f); f.getModInfos().forEach(i -> com.claudemod.director.ClientEcho.messages(i.getModId())); } /* (read now: what he presses first is not to be lost on them) */ edge.forEach(Mods::of); tip.forEach(Mods::of); });
        return binders;
    }
    /** Those that listen for what he does (TOLD). null: still being read. */
    static Set<IModFile> hearers() { return binders() == null ? null : hearers; }
    /** Those that may ask for the game's own keys. */
    static Set<IModFile> holders() { return binders() == null ? Set.of() : holders; }
    /** Those that may write at the edge of a player's screen. */
    static Set<IModFile> edged() { return binders() == null ? Set.of() : edged; }
    /** Those that write under a thing's name. null: still being read. */
    static Set<IModFile> tips() { return binders() == null ? null : tips; }
    static boolean holds(byte[] in, byte[] word) { outer: for (int i = 0; i <= in.length - word.length; i++) { for (int j = 0; j < word.length; j++) if (in[i + j] != word[j]) continue outer; return true; } return false; }

    /** Characters that are pictures of a mod's own font (Unicode leaves some to whoever wants them): what the picture's file is called is all there is to read of it, "[coin]" for a coin.png; one that only keeps a distance is nothing. */
    private static volatile Map<Integer, String> icons = Map.of();
    // shortcut: only those characters; a font that draws its pictures for plain letters reads as the letters, till a mod does that
    public static String icons(String s) {
        if (s.codePoints().noneMatch(Mods::own)) return s; ready();
        StringBuilder b = new StringBuilder(); s.codePoints().forEach(c -> { if (own(c)) b.append(icons.getOrDefault(c, "[icon]")); else b.appendCodePoint(c); }); return b.toString();
    }
    private static boolean own(int c) { return Character.getType(c) == Character.PRIVATE_USE; }
    private static void icons(com.google.gson.JsonObject font, Map<Integer, String> out) {
        for (var e : font.getAsJsonArray("providers")) { var p = e.getAsJsonObject(); if (p.has("advances")) p.getAsJsonObject("advances").keySet().forEach(k -> out.put(k.codePointAt(0), "")); if (!p.has("chars") || !p.has("file")) continue;
            String is = p.get("file").getAsString().replaceAll(".*[:/]|\\.\\w+$", "").replace('_', ' '); int[] all = p.getAsJsonArray("chars").asList().stream().flatMapToInt(l -> l.getAsString().codePoints()).filter(c -> c != 0).toArray(); for (int i = 0; i < all.length; i++) out.put(all[i], "[" + is + (all.length > 1 ? " " + (i + 1) : "") + "]"); }
    }
    private static void index() {
        if (home != null) return; Map<String, IModFile> in = new HashMap<>(); kids = new HashMap<>();
        for (var f : ModList.get().getModFiles()) for (var c : f.getFile().getScanResult().getClasses()) { String n = c.clazz().getInternalName(); if (game(n) || in.putIfAbsent(n, f.getFile()) != null) continue;
            if (c.parent() != null) kids.computeIfAbsent(c.parent().getInternalName(), k -> new ArrayList<>()).add(n); for (var i : c.interfaces()) kids.computeIfAbsent(i.getInternalName(), k -> new ArrayList<>()).add(n); }
        try { assets = new net.minecraft.server.packs.resources.MultiPackResourceManager(net.minecraft.server.packs.PackType.CLIENT_RESOURCES, ModList.get().getModFiles().stream().map(f -> net.neoforged.neoforge.resource.ResourcePackLoader.createPackForMod(f).openPrimary(new net.minecraft.server.packs.PackLocationInfo(f.getFile().getFileName(), net.minecraft.network.chat.Component.empty(), net.minecraft.server.packs.repository.PackSource.DEFAULT, java.util.Optional.empty()))).toList());
        Map<Integer, String> pics = new HashMap<>(); assets.listResourceStacks("font", k -> k.getPath().endsWith(".json")).forEach((k, l) -> l.forEach(r -> { try (var f = r.openAsReader()) { icons(net.minecraft.util.GsonHelper.parse(f), pics); } catch (IOException | RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude client] the font {} of {} couldn't be read (Mods.index)", k, r.sourcePackId(), e); } })); icons = pics;
        } finally { home = in; } // (one file that can't be listed costs him pictures, not every mod's windows)
    }
    private static Set<String> under(String cls) { Set<String> out = new HashSet<>(); Deque<String> grow = new ArrayDeque<>(List.of(cls)); while (!grow.isEmpty()) for (String k : kids.getOrDefault(grow.poll(), List.of())) if (out.add(k)) grow.add(k); return out; }

    /** bare: nothing of it can be run by itself. */
    private record Meth(String in, String name, String desc, boolean stat, boolean bare, Set<String> calls, Set<String> hands, Set<String> fields, boolean[] window, /** The methods of the game's mouse it hooks into. */ Set<String> mouse) {
        String key() { return in + "." + name + desc; } String[] by() { return new String[] {in, name, desc}; }
        boolean takes(String type) { for (Type t : Type.getArgumentTypes(desc)) if (t.getSort() == Type.OBJECT && t.getInternalName().startsWith(type)) return true; return false; }
        /** It writes or reads the message, or is the server's own side. */
        boolean other() { for (Type t : Type.getArgumentTypes(desc)) if (t.getDescriptor().matches(".*(ByteBuf|/ServerPlayer|/ServerLevel|/MinecraftServer|/ServerGamePacketListenerImpl);")) return true; return bare || name.equals("<init>") || !desc.endsWith(")V"); } }

    /** What a loader's event is listened for with. Handed on as anything else (once more in `hands`, with a "!" before it), whoever took it calls it when he sees fit. */ private static final Set<String> HEARS = Set.of("java/util/function/Consumer", "kotlin/jvm/functions/Function1");
    /** A kind of thing of somebody's says it has that method, so he's the one who calls it, for what he finds it right for: it's no listener by itself. (One mod's words stood under every thing there is: what it had made was only for its own. Stage 3985) */
    private static boolean promised(Meth m) {
        Deque<String> up = new ArrayDeque<>(List.of(m.in)); Set<String> been = new HashSet<>(); while (!m.stat && !up.isEmpty()) { String n = up.poll(); byte[] b = game(n) || !been.add(n) ? null : bytes(n); if (b == null) continue;
            if (!n.equals(m.in)) { Map<String, Meth> its = new HashMap<>(); take(n, its, new HashMap<>()); String as = n + "." + m.name + m.desc; if (its.containsKey(as) && its.values().stream().noneMatch(k -> k.hands.contains(as) && !k.hands.contains("!" + as))) return true; }
            var r = new ClassReader(b); if (r.getSuperName() != null) up.add(r.getSuperName()); up.addAll(List.of(r.getInterfaces())); } return false;
    }
    private static Code read(IModFile f) {
        Map<String, Meth> all = new HashMap<>(); Map<String, String> sup = new HashMap<>(); Set<String> msgs = under("net/minecraft/network/protocol/common/custom/CustomPacketPayload");
        for (var e : home.entrySet()) if (e.getValue() == f) take(e.getKey(), all, sup);
        Set<String> handed = new HashSet<>(); for (Meth m : all.values()) handed.addAll(m.hands);
        Map<String, Set<Meth>> callers = new HashMap<>(); for (Meth m : all.values()) for (String c : m.calls) callers.computeIfAbsent(c, k -> new HashSet<>()).add(m);
        // A message: what's handed it and isn't called by another that is; else its own methods.
        Map<String, List<Meth>> takes = new HashMap<>(); for (Meth m : all.values()) if (!m.other()) for (Type t : Type.getArgumentTypes(m.desc)) if (t.getSort() == Type.OBJECT && msgs.contains(t.getInternalName()) && !(m.in.equals(t.getInternalName()) && !m.stat)) takes.computeIfAbsent(t.getInternalName(), k -> new ArrayList<>()).add(m);
        Map<String, List<String[]>> hears = new HashMap<>(); Set<String> opens = new HashSet<>();
        for (String p : msgs) { if (file(p) != f) continue; List<Meth> c = new ArrayList<>(takes.getOrDefault(p, List.of())); Set<String> had = new HashSet<>(); for (String n = p; n != null; n = sup.get(n)) for (Meth m : all.values()) if (m.in.equals(n) && !m.stat && !m.other() && !m.name.startsWith("lambda$") && had.add(m.name + m.desc)) c.add(m);
            List<Meth> roots = c.stream().filter(m -> callers.getOrDefault(m.key(), Set.of()).stream().noneMatch(k -> k != m && c.contains(k))).toList(); if (roots.isEmpty()) continue;
            hears.put(p, roots.stream().map(Meth::by).toList()); if (roots.stream().anyMatch(m -> reaches(m, all, OPENS))) opens.add(p); }
        Set<Meth> windows = new LinkedHashSet<>(), keys = new LinkedHashSet<>();
        for (Meth m : all.values()) {
            if (m.window[0]) { windows.add(m); windows.add(top(m, callers)); } // (it hands on what makes a screen of a window, his pack and a title)
            if (m.calls.stream().anyMatch(c -> c.contains(".register") && c.contains("Lnet/minecraft/world/inventory/MenuType;") && !c.contains("(Lnet/minecraft/world/inventory/MenuType;)"))) windows.add(top(m, callers)); // (named by the call, whoever's it is: the loader's event, the game's own list, a library's)
            if (m.takes("net/neoforged/neoforge/client/event/") && !m.takes("net/neoforged/neoforge/client/event/Register") && (reaches(m, all, KEYED) || (m.takes("net/neoforged/neoforge/client/event/InputEvent$Key") || m.takes("net/neoforged/neoforge/client/event/ScreenEvent$Key")) && reaches(m, all, c -> c.startsWith("net/minecraft/client/KeyMapping.getKey(")))) keys.add(m); } // (some compare the key's number themselves)
        Set<Meth> late = new LinkedHashSet<>(); for (Meth m : all.values()) if (m.calls.stream().anyMatch(KEYED)) { Set<Meth> been = new HashSet<>(); Meth k = m; while (k != null && been.add(k) && !handed.contains(k.key())) { Meth up = callers.getOrDefault(k.key(), Set.of()).stream().filter(x -> !been.contains(x)).findFirst().orElse(null); if (up == null) break; k = up; } if (!keys.contains(k) && !k.name.endsWith("init>") && (k.stat || !k.desc.matches("\\([A-Z]+\\)Z")) /* (keyReleased(III)Z and its like: a screen's own, asked only while it's up) */) late.add(k); } keys.addAll(late); // (told of it by a library's event, or by a change to the game's own code)
        // What a click runs may be another mod's: a book whose pages a library opens. shortcut: by the class it's called on and what that is made from; not through an interface, till a mod's click needs it. (The ritual book a player makes stayed shut in the pack, 12-30. No scene: what stands in for a mod here is all one file)
        Map<String, Meth> more = new HashMap<>(all); Set<String> had = new HashSet<>(); java.util.function.Function<String, Meth> wide = c -> { int dot = c.indexOf('.'); for (String n = dot < 0 ? null : c.substring(0, dot); n != null && !game(n); n = sup.get(n)) { if (file(n) != f && had.add(n)) take(n, more, sup); Meth to = more.get(n + c.substring(dot)); if (to != null) return to; } return null; };
        boolean mouse = all.values().stream().anyMatch(m -> !m.mouse.isEmpty()); /* (what a held button moves with the mouse begins with a click, and that on his side alone) */ List<String[]> shows = all.values().stream().filter(m -> !m.bare && CLICKED.matcher(m.desc).matches() && !(m.name.startsWith("lambda$") && callers.getOrDefault(m.key(), Set.of()).stream().anyMatch(k -> CLICKED.matcher(k.desc).matches())) /* (a piece of another's: alone it has no block to go by) */ && (mouse || reaches(m, wide, OPENS.or(SENDS)))).map(Meth::by).toList();
        java.util.function.Function<String, List<String[]>> takers = e -> all.values().stream().filter(m -> !m.bare && m.takes(e) && callers.getOrDefault(m.key(), Set.of()).stream().noneMatch(k -> k != m && k.takes(e)) && !handed.contains("!" + m.key()) && !promised(m)).map(Meth::by).toList();
        Map<String, List<String[]>> told = new HashMap<>(); Set<String> goesBy = new HashSet<>(); for (String e : TOLD) { List<String[]> l = takers.apply(e).stream().filter(by -> by[2].contains("L" + e + ";") && (!by[0].startsWith("com/claudemod/") || by[0].startsWith("com/claudemod/test/")) /* (his own body's aren't a mod's) */).toList(); if (!l.isEmpty()) told.put(e, l); for (String[] by : l) touches(by, all, c -> { if (c.charAt(0) == '<') goesBy.add('>' + c.substring(1)); return false; }); }
        for (String k : HOOKS) { List<String[]> l = all.values().stream().filter(m -> m.mouse.contains(k) && (!m.in.startsWith("com/claudemod/") || m.in.startsWith("com/claudemod/test/"))).map(Meth::by).toList(); if (!l.isEmpty()) told.put(k, l); }
        List<String[]> ticks = java.util.stream.Stream.of("client/event/ClientTickEvent", "event/tick/PlayerTickEvent").flatMap(e -> takers.apply(LOADER + e).stream()).filter(by -> touches(by, all, goesBy::contains)).toList();
        Map<String, List<String>> draws = new HashMap<>(); for (Meth m : all.values()) if (m.name.equals("<init>") && m.desc.endsWith(";Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;)V") && Type.getArgumentTypes(m.desc).length == 3) draws.computeIfAbsent(Type.getArgumentTypes(m.desc)[0].getInternalName(), k -> new ArrayList<>()).add(m.in);
        List<String[]> starts = new ArrayList<>(); for (var a : f.getScanResult().getAnnotations()) if (a.annotationType().getInternalName().equals("net/neoforged/fml/common/Mod") && a.targetType() == java.lang.annotation.ElementType.TYPE) { String c = a.clazz().getInternalName(), on = String.valueOf(a.annotationData().get("dist")); if (on.contains("CLIENT") && !on.contains("SERVER")) all.values().stream().filter(m -> m.in.equals(c) && m.name.equals("<init>")).map(Meth::by).forEach(starts::add); else if (!on.contains("SERVER") || on.contains("CLIENT")) starts.add(new String[] {c}); }
        for (Meth m : all.values()) if (m.takes(SETUP) && !m.bare && callers.getOrDefault(m.key(), Set.of()).stream().noneMatch(k -> k != m && k.takes(SETUP))) starts.add(m.by());
        return new Code(f, hears, opens, windows.stream().map(Meth::by).toList(), keys.stream().map(Meth::by).toList(), starts, shows, told, ticks, java.util.stream.Stream.of("client/event/ClientTickEvent", "event/tick/PlayerTickEvent", "client/event/InputEvent$Key").flatMap(e -> takers.apply(LOADER + e).stream()).filter(by -> reaches(all.get(by[0] + "." + by[1] + by[2]), all, HELD::equals)).toList(), draws, EDGES.stream().flatMap(e -> takers.apply(LOADER + e).stream()).filter(by -> !by[0].startsWith("com/claudemod/") || by[0].startsWith("com/claudemod/test/")).toList(), takers.apply(LOADER + TIP).stream().filter(by -> !by[0].startsWith("com/claudemod/") || by[0].startsWith("com/claudemod/test/")).toList());
    }
    /** Every value of an annotation, those in its lists too. */
    private static org.objectweb.asm.AnnotationVisitor each(java.util.function.Consumer<Object> to) { return new org.objectweb.asm.AnnotationVisitor(Opcodes.ASM9) { @Override public void visit(String n, Object v) { to.accept(v); } @Override public org.objectweb.asm.AnnotationVisitor visitArray(String n) { return this; } }; }
    /** The game's mouse, for what no event says: that it moves, and a button before anybody else hears of it. */ private static final String MOUSE = "net/minecraft/client/MouseHandler"; private static final List<String> HOOKS = List.of("turnPlayer", "onPress");
    private static final java.util.regex.Pattern CLICKED = java.util.regex.Pattern.compile(".*\\)Lnet/minecraft/world/(InteractionResult|InteractionResultHolder|ItemInteractionResult);");
    private static final java.util.function.Predicate<String> OPENS = c -> c.contains("net/minecraft/client/Minecraft.setScreen(") || c.contains("net/minecraft/client/Minecraft.pushGuiLayer(") || c.contains(".displayClientMessage(Lnet/minecraft/network/chat/Component;Z)") || c.contains(".sendSystemMessage(Lnet/minecraft/network/chat/Component;)") || c.contains("/ChatComponent.addMessage(") || c.contains("/gui/Gui.setOverlayMessage("), KEYED = c -> c.endsWith(".consumeClick()Z") || c.contains(".isActiveAndMatches(") || c.startsWith("net/minecraft/client/KeyMapping.isDown(") || c.startsWith("net/minecraft/client/KeyMapping.matches(");
    /** What a mod tells the server from a player's own side. An item may do nothing else there with a click: the server's half of it only waits for that. (A spell book did nothing in his hand, main, 12-29 20:41; stage 3990) */
    private static final java.util.function.Predicate<String> SENDS = c -> c.contains(".sendToServer(") || c.contains("/ClientPacketListener.send(") || c.contains("/ClientCommonPacketListenerImpl.send(");
    /** Where a mod writes over a player's view. shortcut: not what it hangs round one of the game's own bars (RenderGuiLayerEvent), nor by a library's own event; take them in when a mod's words are missed there. */
    private static final List<String> EDGES = List.of("client/event/RegisterGuiLayersEvent", "client/event/RenderGuiEvent");
    private static final String TIP = "event/entity/player/ItemTooltipEvent";
    private static final String SETUP = "net/neoforged/fml/event/lifecycle/FMLClientSetupEvent", LOADER = "net/neoforged/neoforge/", OPTIONS = "net/minecraft/client/Options", INPUT = "net/minecraft/client/player/Input", HELD = "a key of the game's";
    /** What a player's own game tells its mods of as he does it, before it counts: the buttons, the wheel, what they're on, and which way he walks. */
    private static final List<String> TOLD = java.util.stream.Stream.concat(java.util.stream.Stream.of("InteractionKeyMappingTriggered", "MouseButton$Pre", "MouseButton$Post", "MouseScrollingEvent").map(s -> "client/event/InputEvent$" + s), java.util.stream.Stream.concat(java.util.stream.Stream.of("RightClickBlock", "RightClickItem", "RightClickEmpty", "EntityInteract", "EntityInteractSpecific", "LeftClickBlock", "LeftClickEmpty").map(s -> "event/entity/player/PlayerInteractEvent$" + s), java.util.stream.Stream.of("event/entity/player/AttackEntityEvent", "client/event/MovementInputUpdateEvent"))).map(s -> LOADER + s).toList();
    private static Meth top(Meth m, Map<String, Set<Meth>> callers) { Set<Meth> been = new HashSet<>(); while (been.add(m)) { Meth at = m; Meth up = callers.getOrDefault(m.key(), Set.of()).stream().filter(k -> !been.contains(k) && !k.name.equals("<init>") && !k.name.equals("<clinit>")).findFirst().orElse(null); if (up == null || at.takes("net/neoforged/neoforge/client/event/Register")) return at; m = up; } return m; }
    /** What stands in that class. */
    private static void take(String cls, Map<String, Meth> all, Map<String, String> sup) {
        byte[] b = bytes(cls); if (b == null) return;
        try { new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) { String in;
                @Override public void visit(int v, int a, String n, String s, String up, String[] i) { in = n; if (up != null) sup.put(n, up); }
                /** A hook (mixin): it's handed what the method it goes into has, the event too, but it only runs there, behind what stands before it. By itself it's no listener. shortcut: what a hook adds to another mod's code isn't run on his side at all, till Paper puts them in. Only what goes into the game's mouse is told him, as an event would be (Client.hook). */ boolean hook, mouse; @Override public org.objectweb.asm.AnnotationVisitor visitAnnotation(String d, boolean seen) { boolean is = d.equals("Lorg/spongepowered/asm/mixin/Mixin;"); hook |= is; return is ? each(v -> mouse |= v instanceof Type t && t.getInternalName().equals(MOUSE)) : null; }
                @Override public MethodVisitor visitMethod(int a, String n, String d, String s, String[] x) { Meth m = new Meth(in, n, d, (a & Opcodes.ACC_STATIC) != 0, (a & Opcodes.ACC_ABSTRACT) != 0 || hook, new LinkedHashSet<>(), new HashSet<>(), new HashSet<>(0), new boolean[1], new HashSet<>(0)); all.put(m.key(), m); boolean mouse = this.mouse;
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override public org.objectweb.asm.AnnotationVisitor visitAnnotation(String d, boolean seen) { return mouse && d.endsWith("/injection/Inject;") ? each(v -> { if (v instanceof String s && HOOKS.contains(s.replaceAll("\\(.*", ""))) m.mouse.add(s.replaceAll("\\(.*", "")); }) : null; }
                        @Override public void visitMethodInsn(int op, String o, String k, String kd, boolean itf) { m.calls.add(o + "." + k + kd); }
                        @Override public void visitFieldInsn(int op, String o, String k, String kd) { if (op == Opcodes.GETFIELD && (o.equals(OPTIONS) && kd.equals("Lnet/minecraft/client/KeyMapping;") || o.equals(INPUT))) m.calls.add(HELD); if (!game(o)) m.fields.add((op == Opcodes.GETFIELD || op == Opcodes.GETSTATIC ? "<" : ">") + o + "." + k); }
                        @Override public void visitInvokeDynamicInsn(String k, String kd, Handle h, Object... args) { for (Object o : args) if (o instanceof Handle c) { m.calls.add(c.getOwner() + "." + c.getName() + c.getDesc()); String to = c.getOwner() + "." + c.getName() + c.getDesc(); m.hands.add(to); if (!HEARS.contains(Type.getReturnType(kd).getInternalName())) m.hands.add("!" + to); m.window[0] |= c.getDesc().contains("Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;)"); } } }; }
            }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES); } catch (RuntimeException x) { /* (a class file that can't be read: nothing in it is known) */ }
    }
    /** One of its fields, read ("<") or set (">"), in it or in what it calls. */
    private static boolean touches(String[] by, Map<String, Meth> all, java.util.function.Predicate<String> what) { Meth m = all.get(by[0] + "." + by[1] + by[2]); return m.fields.stream().anyMatch(what) || reaches(m, all, c -> all.get(c) instanceof Meth to && to.fields.stream().anyMatch(what)); }
    private static boolean reaches(Meth m, Map<String, Meth> all, java.util.function.Predicate<String> what) { return reaches(m, all::get, what); }
    private static boolean reaches(Meth m, java.util.function.Function<String, Meth> of, java.util.function.Predicate<String> what) {
        Set<Meth> been = new HashSet<>(List.of(m)); List<Meth> now = List.of(m); for (int deep = 0; deep < 8 && !now.isEmpty(); deep++) { List<Meth> next = new ArrayList<>(); for (Meth k : now) for (String c : k.calls) { if (what.test(c)) return true; Meth to = of.apply(c); if (to != null && been.add(to)) next.add(to); } now = next; } return false;
    }
}
