package com.claudemod.body;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

/**
 * Runs a mod's client code on paper, instruction by instruction, from its class files. A server has no screens and can't load a mod's, but a player's game would run exactly this code: what stands on the screen, which button does
 * what and what it sends to the server all come out as they would there. What the game has on a server too (items, texts, lists) is the real thing; what only a player's game has is a Thing, and World says how it behaves.
 */
public final class Paper {
    /** Something only a player's game has, or an object of a mod's client code: what was set on it, what was put on it, what a click on it runs, and the last words it was given. */
    static final class Thing {
        String cls, says = "", name = ""; boolean blank, built; final Map<String, Object> has = new HashMap<>(); final List<Object> kids = new ArrayList<>(); final Map<String, Fn> clicks = new LinkedHashMap<>();
        Thing(String cls) { this.cls = cls; }
        @Override public String toString() { return cls.substring(cls.lastIndexOf('/') + 1); }
    }
    /** A piece of code handed on, to be run later: a button's click. */
    static final class Fn { final String itf, sam; final Type as; final Handle body; final Object[] held; Object proxy; Fn(String itf, String sam, Type as, Handle body, Object[] held) { this.itf = itf; this.sam = sam; this.as = as; this.body = body; this.held = held; } }
    /** A number nobody here knows. As a condition it counts as 0; sums with it stay unknown. */
    record Unknown(char kind) { static final Unknown I = new Unknown('I'), J = new Unknown('J'), F = new Unknown('F'), D = new Unknown('D'); static Unknown of(char k) { return k == 'J' ? J : k == 'F' ? F : k == 'D' ? D : I; } }
    static final class Thrown extends Stop { final Object what; Thrown(Object what) { super(String.valueOf(what), what instanceof Throwable t ? t : null); this.what = what; } }
    /** in: the methods it stopped in, from the inside out. */
    static class Stop extends RuntimeException { final List<String> in = new ArrayList<>(); Stop(String s, Throwable t) { super(s, t, false, false); } }
    /** Its time is up. */
    static final class Enough extends Stop { Enough() { super("too much to run", null); } }
    private record Fresh(String cls, Object[] id) {} // (made by NEW, its constructor still to come)
    /** Whether a name is of that kind. The same few are asked about at every step of all that runs: each is looked at once. */
    static boolean fits(String name, String kind) { return KINDS.computeIfAbsent(kind, k -> new Kind(java.util.regex.Pattern.compile(k), new java.util.concurrent.ConcurrentHashMap<>())).known.computeIfAbsent(name, n -> KINDS.get(kind).of.matcher(n).matches()); }
    private record Kind(java.util.regex.Pattern of, Map<String, Boolean> known) {} private static final Map<String, Kind> KINDS = new java.util.concurrent.ConcurrentHashMap<>();
    record M(ClassNode in, MethodNode m) { boolean is(int flag) { return (m.access & flag) != 0; } }

    /** What lies around the code: the class files, and the player's game as far as he has one. */
    interface World {
        /** A mod's class file; null for the game's, the loader's, or none there. */
        byte[] bytes(String cls);
        /** Another mod's client class that can't be run here: its things only remember. */
        boolean strange(String cls);
        /** A call on what only a player's game has. on null: a static one. */
        Object client(Thing on, String owner, String name, String desc, Object[] a);
        /** A field of it nobody set. */
        Object field(Object on, String owner, String name, String desc);
        /** What stands in for a value nobody here knows. */
        Object none(Type t);
        /** The same thing as his client has it: never the server's own. */
        Object seen(Object o);
        /** May that be called on it (on null: a static one)? What would change something of the server's isn't. */
        boolean may(Object on, String owner, String name);
        /** It says which screen draws which window: taken down, whoever's call it is. */
        boolean window(Object[] a);
        /** What his client thinks of the server's thing for itself may be kept beside it: not of what the server tells him about. */
        boolean beside(Object on);
        /** An empty list of the server's that his client fills for itself: his own in its place from now on; once: not empty, and his own counts for this one call. null: it's none, or not empty. */
        Object apart(Object on, boolean once);
        /** Between two steps of what it runs: the server's thread may be wanted elsewhere by now. How long it stood still there, ns. */
        long pause();
        /** By its name it only answers. */
        boolean asks(String name);
        /** Instead of a real call; NO to make the call. */
        Object instead(Object on, String owner, String name, String desc, Object[] a);
        /** It's his client's own: made here, or his copy. */
        boolean his(Object o); void own(Object o); /** Put into something of his: what isn't his by then never will be. */ void lent(Object o);
    }
    static final Object NO = new Object();

    private final World w; private final ClassLoader loader = Paper.class.getClassLoader();
    /** Only read, so one for all of them: a big class is long to parse, and large. */ private static final Map<String, Optional<ClassNode>> NODES = new java.util.concurrent.ConcurrentHashMap<>(); private final Map<String, Boolean> only = new HashMap<>(), drawn = new HashMap<>(); private final Map<String, Optional<Class<?>>> real = new HashMap<>();
    private final Map<String, Optional<M>> finds = new HashMap<>(); private final Map<String, Optional<Method>> methods = new HashMap<>(); private final Map<String, Object> statics = new HashMap<>(); private final Set<String> begun = new HashSet<>(); private final Map<String, Boolean> own = new HashMap<>();
    /** What he set on things of the server's, and what stood there then: never written there, and it counts until the server puts something else there itself. */ private final Map<Object, Map<String, Object[]>> beside = new com.google.common.collect.MapMaker().weakKeys().makeMap(); private final Set<String> asOne = new HashSet<>();
    private long left, until; private int deep; private String dark = ""; /** What it had to decide on without knowing it. */ final Set<String> guessed = new java.util.LinkedHashSet<>(), /** And what else on its way nobody knows: whether there is such a thing, whether two are the same, or an empty stand-in for it. */ vague = new java.util.LinkedHashSet<>(); private final Set<String> heavy = new HashSet<>();
    Paper(World w) { this.w = w; }
    /** It's a mod's start-up that runs: its objects are made here and not for real. */ boolean starting; /** 1: a line that trips is one line less, not the end; 2: and it's only drawn, so nothing gets its name by it. 0 for whatever a hand of his sets off: that runs as it's written or not at all. */ int ease; /** A line was left out since it was last given time: what comes after may stand on nothing. */ boolean gaps; /** What that made, by its class. */ final Map<String, Thing> born = new HashMap<>();

    /** From here on it may run that long, on the server's own thread. */
    /** Above 0: called back from the server's own code, and what that holds meanwhile another may wait for: no pause in there. */ private int within; private long rest() { return within > 0 ? 0 : w.pause(); }
    void budget(int ms) { often.clear(); gaps = false; guessed.clear(); vague.clear(); left = 20_000_000; until = System.nanoTime() + ms * 1_000_000L; deep = 0; }

    // ------------------------------------------------------------------ classes

    ClassNode node(String cls) {
        var had = NODES.get(cls); if (had != null) return had.orElse(null); byte[] b = cls.startsWith("[") ? null : w.bytes(cls); ClassNode c = b == null ? null : new ClassNode(); if (b != null) try { new ClassReader(b).accept(c, ClassReader.SKIP_FRAMES); } catch (RuntimeException e) { c = null; } NODES.put(cls, Optional.ofNullable(c)); if (c != null) until += rest(); return c;
    }
    /** The loader's own widgets: its file has them on a server too, so they're read and run as a mod's are. */
    static final String LOADER = "net/neoforged/neoforge/client/gui/widget/";
    /** The game's own packages that a server doesn't have. */
    static final String[] CLIENT = {"net/minecraft/client/", "com/mojang/blaze3d/", "net/neoforged/neoforge/client/", "com/mojang/realmsclient/", "org/lwjgl/"};
    static boolean gameClient(String c) { for (String g : CLIENT) if (c.startsWith(g)) return !c.startsWith(LOADER); return false; }
    /** Only a player's game has it. */
    boolean only(String cls) {
        if (gameClient(cls)) return true; Boolean had = only.get(cls); if (had != null) return had; only.put(cls, false); ClassNode c = node(cls); if (c == null) return false;
        boolean is = c.superName != null && only(c.superName); for (String i : c.interfaces) is |= only(i); for (FieldNode f : c.fields) { Type t = Type.getType(f.desc); while (t.getSort() == Type.ARRAY) t = t.getElementType(); is |= t.getSort() == Type.OBJECT && gameClient(t.getInternalName()); }
        for (var as : java.util.Arrays.asList(c.visibleAnnotations, c.invisibleAnnotations)) if (as != null) for (AnnotationNode a : as) is |= (a.desc.endsWith("/OnlyIn;") || a.desc.endsWith("/EventBusSubscriber;") || a.desc.endsWith("/Mod;")) && String.valueOf(plain(a.values)).contains("CLIENT") && !String.valueOf(plain(a.values)).contains("DEDICATED_SERVER");
        only.put(cls, is); return is;
    }
    /** It can be drawn: some method of it, or of what it's made from, is handed the pen. */
    boolean drawn(String cls) {
        Boolean had = drawn.get(cls); if (had != null) return had; drawn.put(cls, false); ClassNode c = node(cls); if (c == null) return false; boolean is = c.superName != null && drawn(c.superName); for (String i : c.interfaces) is |= drawn(i);
        for (MethodNode m : c.methods) if (!is) for (Type t : Type.getArgumentTypes(m.desc)) is |= t.getSort() == Type.OBJECT && line(t.getInternalName()).contains("net/minecraft/client/gui/GuiGraphics"); drawn.put(cls, is); return is;
    }
    private static Object plain(Object v) { return v instanceof List<?> l ? l.stream().map(Paper::plain).toList() : v instanceof String[] s ? List.of(s) : v; }
    private static boolean side(List<AnnotationNode> all) { if (all != null) for (AnnotationNode a : all) if (a.desc.endsWith("/OnlyIn;") && String.valueOf(plain(a.values)).contains("CLIENT")) return true; return false; }
    /** The server has loaded it by now. */
    private static Class<?> loaded(String cls) { try { return LOADED == null ? null : (Class<?>) LOADED.invokeExact(cls.replace('/', '.')); } catch (Throwable e) { throw new IllegalStateException(e); } }
    /** No server can load it: it or what it's made from is only in a player's game, or a hook in it names what is. */
    private boolean absent(String cls) {
        if (gameClient(cls)) return true; ClassNode c = node(cls); if (c == null || loaded(cls) != null) return false; if (side(c.visibleAnnotations) || hooked(c) || c.superName != null && absent(c.superName)) return true; for (String i : c.interfaces) if (absent(i)) return true; return false;
    }
    /** A mod's hook (mixin) itself, which none may load; or one of those that go into it here names what only a player's game has. */
    private static boolean hooked(ClassNode c) {
        if (c.invisibleAnnotations != null) for (AnnotationNode a : c.invisibleAnnotations) if (a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) return true;
        var i = org.spongepowered.asm.mixin.transformer.ClassInfo.fromCache(c.name); if (i != null && HOOKS != null) try { for (Object m : (Set<?>) HOOKS.invoke(i)) { byte[] b = Mods.bytes(((org.spongepowered.asm.mixin.extensibility.IMixinInfo) m).getClassRef()); if (b != null) for (String w : CLIENT) if (Mods.holds(b, w.getBytes(java.nio.charset.StandardCharsets.UTF_8))) return true; } } catch (Throwable e) { throw new IllegalStateException(e); } return false;
    }
    private boolean absent(Type t) { while (t.getSort() == Type.ARRAY) t = t.getElementType(); return t.getSort() == Type.OBJECT && absent(t.getInternalName()); }
    private final Map<String, Boolean> loud = new HashMap<>(); private final Map<Class<?>, Integer> whole = new HashMap<>();
    /** To load and start it would take what no server can load: itself, or what its start makes or asks. What the server has started itself is past that. */
    private boolean loud(String cls) {
        return loud.computeIfAbsent(cls, x -> { Deque<String> todo = new ArrayDeque<>(List.of(cls)); Set<String> been = new HashSet<>(); while (!todo.isEmpty()) { String n = todo.poll(); if (!been.add(n)) continue; if (absent(n)) return true; ClassNode c = node(n); Class<?> k = loaded(n); if (c == null || k != null && !idle(k)) continue; if (c.superName != null) todo.add(c.superName);
            for (MethodNode m : c.methods) if (m.name.startsWith("<")) for (AbstractInsnNode i : m.instructions) switch (i.getOpcode()) { case Opcodes.NEW -> todo.add(((TypeInsnNode) i).desc); case Opcodes.GETSTATIC -> todo.add(((FieldInsnNode) i).owner); case Opcodes.INVOKESTATIC -> todo.add(((MethodInsnNode) i).owner); default -> {} } } return false; });
    }
    /** Java looks at all of a class's methods (1), makers (2) or fields (4) at once and loads what they name: with one among them that no server can load, it fails. It also checks all its code first (8), and loads what that makes, as long as the class hasn't run. Known here by its file, without what the loader takes out of it for a server. */
    private boolean whole(Class<?> k, int what) {
        return (whole.computeIfAbsent(k, x -> { ClassNode c = node(Type.getInternalName(k)); if (c == null) return 15; int is = 15; for (FieldNode f : c.fields) if (!side(f.visibleAnnotations) && absent(Type.getType(f.desc))) is &= ~4;
            Set<MethodNode> out = new HashSet<>(); Deque<MethodNode> todo = new ArrayDeque<>(); for (MethodNode m : c.methods) if (side(m.visibleAnnotations)) todo.add(m); while (!todo.isEmpty()) { MethodNode m = todo.poll(); if (out.add(m)) for (AbstractInsnNode i : m.instructions) if (i instanceof InvokeDynamicInsnNode d) for (Object o : d.bsmArgs) if (o instanceof Handle h && h.getOwner().equals(c.name)) for (MethodNode l : c.methods) if ((l.access & Opcodes.ACC_SYNTHETIC) != 0 && l.name.equals(h.getName()) && l.desc.equals(h.getDesc())) todo.add(l); }
            for (MethodNode m : c.methods) if (!out.contains(m) && !m.name.equals("<clinit>") && (absent(Type.getReturnType(m.desc)) || java.util.Arrays.stream(Type.getArgumentTypes(m.desc)).anyMatch(this::absent))) is &= m.name.equals("<init>") ? ~2 : ~1;
            if (idle(k)) for (MethodNode m : c.methods) if (!out.contains(m)) for (AbstractInsnNode i : m.instructions) if (i.getOpcode() == Opcodes.NEW && absent(((TypeInsnNode) i).desc)) return 0; return is; }) & what) != 0;
    }
    Class<?> real(String cls) {
        var had = real.get(cls); if (had != null) return had.orElse(null); Class<?> c = null;
        if (cls.startsWith("[")) { Type t = Type.getObjectType(cls), e = t.getElementType(); Class<?> k = e.getSort() == Type.OBJECT ? real(e.getInternalName()) : prim(e); if (k != null) c = Array.newInstance(k, new int[t.getDimensions()]).getClass(); }
        else if (!only(cls) && (c = loaded(cls)) == null) if (loud(cls)) return null; /* (asked anew each time: the server may load it yet) */ else try { c = Class.forName(cls.replace('/', '.'), false, loader); } catch (Exception | Error e) { if (e instanceof VirtualMachineError v) throw v; /* (none on a server; mixin answers with an Error of its own) */ }
        real.put(cls, Optional.ofNullable(c)); until += rest(); return c;
    }
    private static Class<?> prim(Type t) { return switch (t.getSort()) { case Type.INT -> int.class; case Type.BOOLEAN -> boolean.class; case Type.LONG -> long.class; case Type.FLOAT -> float.class; case Type.DOUBLE -> double.class; case Type.BYTE -> byte.class; case Type.CHAR -> char.class; case Type.SHORT -> short.class; default -> void.class; }; }
    /** Its class and those it extends, as far as they can be read; the last is the game's, or one that can't be run here. */
    List<String> line(String cls) { List<String> out = new ArrayList<>(); for (String n = cls; n != null; ) { out.add(n); ClassNode c = node(n); n = c == null ? null : c.superName; } return out; }
    private boolean runs(String cls) { return node(cls) != null && !w.strange(cls); }
    private final Map<String, Boolean> heard = new HashMap<>();
    /** It's built on what is only listened to here: it's made on paper, all of it. One made for real can't be put on what's paper, nor hold it. */
    private boolean heard(String cls) { return heard.computeIfAbsent(cls, k -> line(k).stream().anyMatch(w::strange)); }
    /** The method that runs for a call on that class; null when it isn't in code that's run here. */
    M find(String cls, String name, String desc) {
        return finds.computeIfAbsent(cls + "." + name + desc, k -> {
            Deque<String> itfs = new ArrayDeque<>(); String n = cls;
            for (; n != null && runs(n); n = node(n).superName) { for (MethodNode m : node(n).methods) if (m.name.equals(name) && m.desc.equals(desc) && (m.access & Opcodes.ACC_ABSTRACT) == 0) return Optional.of(new M(node(n), m)); itfs.addAll(node(n).interfaces); }
            Set<String> been = new HashSet<>();
            while (!itfs.isEmpty()) { String i = itfs.poll(); if (!been.add(i) || !runs(i)) continue; for (MethodNode m : node(i).methods) if (m.name.equals(name) && m.desc.equals(desc) && (m.access & Opcodes.ACC_ABSTRACT) == 0) return Optional.of(new M(node(i), m)); itfs.addAll(node(i).interfaces); }
            return Optional.empty(); }).orElse(null);
    }

    // ------------------------------------------------------------------ calls

    Object call(int op, String owner, String name, String desc, Object on, Object[] a) {
        if (a.length > 1 && w.window(a)) return on instanceof Thing && !desc.endsWith(")V") ? on : w.none(Type.getReturnType(desc));
        if (owner.startsWith("java/lang/invoke/MethodHandle") || owner.equals("java/lang/reflect/Method")) { Object r = lookedUp(on, name, a); if (r != NO) return r; }
        if (op == Opcodes.INVOKESTATIC) { if (runs(owner)) { begin(owner); M m = find(owner, name, desc); if (m != null) return shared(m, null, owner, name, desc, a); }
            return only(owner) ? w.client(null, owner, name, desc, a) : real(null, owner, name, desc, a); }
        if (on == null) throw new Thrown(new NullPointerException(owner + "." + name)); boolean up = op == Opcodes.INVOKESPECIAL;
        on = bare(on); if (on instanceof Fn f) { if (name.equals(f.sam)) return apply(f, a, Type.getReturnType(desc)); M m = find(f.itf, name, desc); if (m != null) return run(m, f, a); Object p = proxy(f); return p == null ? w.none(Type.getReturnType(desc)) : real(p, owner, name, desc, a); }
        if (on instanceof Thing t) { M m = find(up ? owner : t.cls, name, desc); if (m != null) return run(m, t, a); Object o = any(on, name, desc, a); if (o == NO) o = peep(t, owner, name, desc, a); return o != NO ? o : w.client(t, owner, name, desc, a); }
        M m = owner.startsWith("[") || on.getClass().isArray() ? null : find(up ? owner : Type.getInternalName(on.getClass()), name, desc);
        if (m != null && !m.is(Opcodes.ACC_NATIVE)) return shared(m, on, owner, name, desc, a); Fn f = w.asks(name) ? null : lambda(on, name); if (f != null) return apply(f, a, Type.getReturnType(desc));
        Object r = Proxy.isProxyClass(on.getClass()) ? handled(on, name, desc, a) : NO; return r != NO ? r : real(on, owner, name, desc, a);
    }
    private final Map<Class<?>, Optional<InvokeDynamicInsnNode>> lambdas = new HashMap<>();
    /** A lambda the server made, in a mod's code: what it does stands in the file of the class that made it, and is run here as his client's, with what it holds. Where that class makes several alike, what this one calls tells which it is. null: no lambda, or it can't be told. */
    private Fn lambda(Object on, String sam) {
        Class<?> k = on.getClass(); int cut = k.getName().indexOf("$$Lambda"); if (cut < 0) return null;
        InvokeDynamicInsnNode d = lambdas.computeIfAbsent(k, x -> { String in = k.getName().substring(0, cut).replace('.', '/'); if (!runs(in)) return Optional.empty(); List<String> holds = java.util.Arrays.stream(k.getDeclaredFields()).map(f -> Type.getDescriptor(f.getType())).toList(); List<InvokeDynamicInsnNode> all = new ArrayList<>();
            for (MethodNode m : node(in).methods) for (AbstractInsnNode i : m.instructions) if (i instanceof InvokeDynamicInsnNode n && n.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory") && Type.getReturnType(n.desc).getInternalName().equals(Type.getInternalName(k.getInterfaces()[0])) && java.util.Arrays.stream(Type.getArgumentTypes(n.desc)).map(Type::getDescriptor).toList().equals(holds)) all.add(n);
            if (all.size() > 1 && POOL != null) { Set<String> calls = calls(k); all.removeIf(n -> !calls.contains(((Handle) n.bsmArgs[1]).getName() + ((Handle) n.bsmArgs[1]).getDesc())); }
            return all.stream().map(n -> n.name + n.bsmArgs[1]).distinct().count() == 1 ? Optional.of(all.get(0)) : Optional.empty(); }).orElse(null);
        return d == null || !d.name.equals(sam) ? null : new Fn(Type.getInternalName(k.getInterfaces()[0]), sam, (Type) d.bsmArgs[0], (Handle) d.bsmArgs[1], java.util.Arrays.stream(k.getDeclaredFields()).map(f -> getField(on, Type.getInternalName(k), f.getName(), Type.getDescriptor(f.getType()))).toArray());
    }
    /** Each method that class calls, by name and shape, as the running JVM has it: a lambda's has no file. */
    private static Set<String> calls(Class<?> k) {
        Set<String> out = new HashSet<>(); try { Object p = POOL[0].invoke(k); for (int i = 1, n = (int) POOL[1].invoke(p); i < n; i++) try { String[] r = (String[]) POOL[2].invoke(p, i); out.add(r[1] + r[2]); } catch (IllegalArgumentException e) { /* (an entry of another kind) */ } } catch (Throwable e) { throw new IllegalStateException(e); } return out;
    }
    private static final String HANDLES = "(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;", OBJECT = "Ljava/lang/Object;";
    /** A library makes one listener out of all there are while the game runs (Java's Proxy), and no file has it: what it does stands in its handler, which is run here as his client's. NO: that handler isn't a mod's, or it would be handed what nobody knows. */
    private Object handled(Object on, String name, String desc, Object[] a) {
        Method m = null; for (Class<?> i : on.getClass().getInterfaces()) if (m == null) m = method(i, name, desc); if (m == null || m.getDeclaringClass() == Object.class) return NO; Object[] in = given(m.getParameterTypes(), a); if (in == null) return NO;
        Object h = Proxy.getInvocationHandler(on), r = NO; Object[] all = {on, m, in}; Fn f = lambda(h, "invoke"); if (f != null) r = apply(f, all, Type.getType(OBJECT));
        else for (String c : line(Type.getInternalName(h.getClass()))) if (r == NO && runs(c)) for (MethodNode n : node(c).methods) if (r == NO && n.desc.equals(HANDLES) && (n.access & Opcodes.ACC_ABSTRACT) == 0) r = run(new M(node(c), n), h, all);
        return r == NO || Type.getReturnType(desc).getSort() >= Type.ARRAY ? r : whole(r);
    }
    /** A call by a method that was looked up, as such a handler hands it on: run as if it stood there. */
    private Object lookedUp(Object on, String name, Object[] a) {
        if (on instanceof Method m && name.equals("invoke")) return calls(m, a[0], a[1] == null ? List.of() : java.util.Arrays.asList((Object[]) a[1])); if (name.equals("unreflect") && a[0] instanceof Method) { Thing h = new Thing("java/lang/invoke/MethodHandle"); h.has.put("method", a[0]); return h; }
        if (!(on instanceof Thing h) || !(h.has.get("method") instanceof Method m)) return NO; if (name.equals("bindTo")) { Thing b = new Thing(h.cls); b.has.putAll(h.has); b.has.put("first", a[0]); return b; } if (!name.equals("invokeWithArguments")) return NO;
        List<Object> in = new ArrayList<>(a[0] instanceof Object[] o ? java.util.Arrays.asList(o) : (List<?>) a[0]); if (h.has.containsKey("first")) in.add(0, h.has.get("first")); return calls(m, Modifier.isStatic(m.getModifiers()) ? null : in.remove(0), in);
    }
    private Object calls(Method m, Object on, List<?> with) {
        Class<?>[] t = m.getParameterTypes(); Object[] a = with.toArray(); for (int i = 0; i < a.length; i++) if (t[i].isPrimitive()) a[i] = whole(a[i]); String desc = Type.getMethodDescriptor(m);
        return fit(call(Modifier.isStatic(m.getModifiers()) ? Opcodes.INVOKESTATIC : m.getDeclaringClass().isInterface() ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL, Type.getInternalName(m.getDeclaringClass()), m.getName(), desc, on, a), Type.getReturnType(desc), Type.getType(OBJECT));
    }
    private boolean mixed(Class<?> k) { try { return whole(k, 1) && java.util.Arrays.stream(k.getDeclaredMethods()).anyMatch(m -> m.isAnnotationPresent(org.spongepowered.asm.mixin.transformer.meta.MixinMerged.class)); } catch (RuntimeException | Error e) { if (e instanceof VirtualMachineError v) throw v; return false; /* (names something no server has) */ } }
    private final Map<Class<?>, Boolean> mixed = new HashMap<>();
    /** How often each question was asked in this one run. */ private final Map<String, Integer> often = new HashMap<>(); private static final int OFTEN = 2000;
    /** Code the server has too. It's run on paper, as his client's; a mere question that takes too long that way (one asked of every item there is), or one asked thousands of times in one run (each line of a long list: "is it this?"), or one of a class that was changed as it was loaded (by a mixin: its file isn't what runs), is asked for real, and what that gives is the server's own, not his to change. */
    private Object shared(M m, Object on, String owner, String name, String desc, Object[] a) {
        if (desc.endsWith(")V") || on instanceof Thing || real(owner) == null || !w.asks(name)) return run(m, on, a); String key = owner + "." + name + desc; boolean his = on != null && w.his(on); if (heavy.contains(key) || often.merge(key, 1, Integer::sum) > OFTEN) return real(on, owner, name, desc, a, his); if (mixed.computeIfAbsent(real(m.in.name), this::mixed)) { Object r = ask(on, owner, name, desc, a, his); if (r != NO) return r; }
        long had = left, some = Math.min(had, 60_000); int was = deep; left = some; try { Object r = run(m, on, a); left += had - some; return r; } catch (Enough e) { deep = was; if (some == had || System.nanoTime() > until) throw e; left = had - some; heavy.add(key); com.claudemod.ClaudeMod.LOGGER.info("[Claude client] {}.{} is long: asked of the server's own code (Paper.shared)", owner, name); return real(on, owner, name, desc, a, his); }
    }
    /** A mod's peephole into another class (mixin's Accessor and Invoker): the field or the method it stands for. */
    private Object peep(Thing on, String owner, String name, String desc, Object[] a) {
        ClassNode c = gameClient(owner) ? null : node(owner); if (c == null || (c.access & Opcodes.ACC_INTERFACE) == 0) return NO;
        for (MethodNode m : c.methods) if (m.name.equals(name) && m.desc.equals(desc) && m.visibleAnnotations != null) for (AnnotationNode n : m.visibleAnnotations) {
            boolean field = n.desc.endsWith("/gen/Accessor;"); if (!field && !n.desc.endsWith("/gen/Invoker;")) continue; int v = n.values == null ? -1 : n.values.indexOf("value"); String of = v < 0 ? "" : String.valueOf(n.values.get(v + 1));
            if (of.isEmpty()) { of = name.replaceFirst("^(.*\\$)?(get|is|set|invoke|call)(?=[A-Z])", ""); of = Character.toLowerCase(of.charAt(0)) + of.substring(1); }
            if (!field) return call(Opcodes.INVOKEVIRTUAL, on.cls, of, desc, on, a); if (a.length == 0) return getField(on, on.cls, of, Type.getReturnType(desc).getDescriptor()); putField(on, of, a[0]); return null; }
        return NO;
    }
    private static Object any(Object on, String name, String desc, Object[] a) {
        if (a.length == 0 && on instanceof Thing t && t.has.get("Enum." + name) instanceof Object of) return of; // (one of a list that only paper has)
        return switch (name + desc) { case "equals(Ljava/lang/Object;)Z" -> on == a[0] ? 1 : 0; case "hashCode()I" -> System.identityHashCode(on); case "toString()Ljava/lang/String;" -> on.toString(); case "getClass()Ljava/lang/Class;" -> new Thing("java/lang/Class"); default -> NO; };
    }
    /** Runs a piece of code that was handed on. as: what its caller takes back. */
    Object apply(Fn f, Object[] a, Type as) {
        Type[] had = f.as.getArgumentTypes(), body = Type.getArgumentTypes(f.body.getDesc()); int tag = f.body.getTag(); boolean on = tag != Opcodes.H_INVOKESTATIC && tag != Opcodes.H_NEWINVOKESPECIAL; List<Object> all = new ArrayList<>(); for (Object o : f.held) all.add(o);
        for (int i = 0; i < a.length; i++) { int at = all.size() - (on ? 1 : 0); all.add(at >= 0 && at < body.length ? fit(a[i], i < had.length ? had[i] : null, body[at]) : a[i]); }
        Object self = on ? all.remove(0) : null; Object[] in = all.toArray();
        if (tag == Opcodes.H_NEWINVOKESPECIAL) return make(f.body.getOwner(), f.body.getDesc(), in, null);
        Object r = call(tag == Opcodes.H_INVOKESTATIC ? Opcodes.INVOKESTATIC : tag == Opcodes.H_INVOKESPECIAL ? Opcodes.INVOKESPECIAL : Opcodes.INVOKEVIRTUAL, f.body.getOwner(), f.body.getName(), f.body.getDesc(), self, in);
        return fit(r, Type.getReturnType(f.body.getDesc()), as);
    }
    /** Boxed or unboxed on the way, as the compiler's own bridge does it: here a number is one thing either way, a boolean and a letter aren't. */
    private static Object fit(Object v, Type from, Type to) {
        if (v == null || from == null || to == null) return v; boolean ref = to.getSort() >= Type.ARRAY;
        if (ref && v instanceof Integer n) return switch (from.getSort()) { case Type.BOOLEAN -> n != 0; case Type.CHAR -> (char) (int) n; case Type.BYTE -> (byte) (int) n; case Type.SHORT -> (short) (int) n; default -> v; };
        return ref ? v : whole(v);
    }
    private static Object whole(Object v) { return v instanceof Boolean b ? (Object) (b ? 1 : 0) : v instanceof Character c ? (Object) (int) c : v instanceof Byte || v instanceof Short ? (Object) ((Number) v).intValue() : v; }

    private Object proxy(Fn f) {
        if (f.proxy != null) return f.proxy; Class<?> k = real(f.itf); if (k == null || !k.isInterface()) return null;
        try { return f.proxy = Proxy.newProxyInstance(k.getClassLoader() == null ? loader : k.getClassLoader(), new Class<?>[] {k}, new Stand(f)); } catch (RuntimeException | Error e) { if (e instanceof VirtualMachineError x) throw x; return null; } // (it gives back a screen, or takes one: no server has that, nor code that would call it. A chest mod puts such a piece into a list before it names its windows, and he saw none of them: no button, no sorting, 01-02 00:16)
    }
    /** Out of a list again, it's the piece itself. */
    private static Object bare(Object o) { return o instanceof Proxy && Proxy.getInvocationHandler(o) instanceof Stand s ? s.f : o; }
    /** What stands for such a piece where the server's own code calls it. Code on paper that gets it back runs the piece itself, never this: it knows none of what stands here, and held what came of it for a guess. */
    private final class Stand implements InvocationHandler {
        final Fn f; Stand(Fn f) { this.f = f; }
        @Override public Object invoke(Object self, Method m, Object[] a) throws Throwable { a = a == null ? new Object[0] : a;
            if (m.getDeclaringClass() == Object.class) return switch (m.getName()) { case "equals" -> self == a[0]; case "hashCode" -> System.identityHashCode(self); default -> f.itf; };
            if (!m.getName().equals(f.sam)) return m.isDefault() ? InvocationHandler.invokeDefault(self, m, a) : null;
            for (int i = 0; i < a.length; i++) if (m.getParameterTypes()[i].isPrimitive()) a[i] = whole(a[i]); else a[i] = bare(a[i]);
            Object r; within++; try { r = apply(f, a, Type.getType(m.getReturnType())); } finally { within--; } return m.getReturnType() == void.class ? null : given(r, m.getReturnType()) instanceof Object g && g != NO ? g : null; }
    }

    /** A call into what the server has too. */
    private Object real(Object on, String owner, String name, String desc, Object[] a) { return real(on, owner, name, desc, a, on == null || w.his(on)); }
    /** Lists and the like: his own may well hold what's the server's. */ static final String LIB = "(java|sun|jdk|com/google/common|it/unimi|kotlin/collections)/.*";
    private Object real(Object on, String owner, String name, String desc, Object[] a, boolean made) { Object r = ask(on, owner, name, desc, a, made); return r == NO ? w.none(Type.getReturnType(desc)) : r; }
    /** What's worked out once and kept: from the server's what's there is taken, and what isn't is worked out for him alone. (A mod kept its prices so: the server had asked for one, and he was told of none. Stage 3985) shortcut: worked out anew each time, till one is slow. */ static final String KEEPS = "computeIfAbsent";
    /** What the server's code couldn't do, for want of what only a player's game has: a method, and whose. That's so as long as the server runs, and Java would look for the class anew each time, an ERROR in the server's log for each. */
    private static final Set<Object> LACKS = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static boolean lacks(Throwable e) { return e instanceof LinkageError || String.valueOf(e.getMessage()).startsWith("Attempted to load class"); }
    /** Worked out to be kept, on paper; one that's long there is asked of the server's own code, as in `shared` (one price looked through a list of 15,000: 75 ms on paper, 1 by the server). */
    private Object kept(Fn f, Object key, java.util.function.Function<Object, Object> paper) {
        if (runs(f) == null) return paper.apply(key); String what = f.body.getOwner() + "." + f.body.getName(); if (!heavy.contains(what)) { long had = left, some = Math.min(had, 60_000); int was = deep; left = some; try { Object r = paper.apply(key); left += had - some; return r; } catch (Enough e) { deep = was; if (some == had || System.nanoTime() > until) throw e; left = had - some; heavy.add(what); com.claudemod.ClaudeMod.LOGGER.info("[Claude client] {} is long: asked of the server's own code (Paper.kept)", what); } }
        Object r = theirs(f, key); return r == NO ? paper.apply(key) : r;
    }
    /** null: the server doesn't run that code, or hasn't yet (asked anew each time: it may any moment). */
    private Class<?> runs(Fn f) { Class<?> k = f.body.getTag() != Opcodes.H_INVOKESTATIC || only(f.body.getOwner()) ? null : real(f.body.getOwner()); return k == null || idle(k) ? null : k; }
    /** NO: it would be handed what only his client has. */
    private Object theirs(Fn f, Object key) {
        Object[] all = java.util.Arrays.copyOf(f.held, f.held.length + 1); all[f.held.length] = key; for (Object o : all) if (o instanceof Thing || o instanceof Fn || box(o) && w.his(o)) return NO;
        Method m = method(runs(f), f.body.getName(), f.body.getDesc()); Object[] in = m == null ? null : given(m.getParameterTypes(), all); if (in == null) return NO; try { return w.seen(m.invoke(null, in)); } catch (InvocationTargetException | IllegalAccessException | RuntimeException | LinkageError e) { return NO; }
    }
    /** The same, and NO when the server's code can't say. */
    private Object ask(Object on, String owner, String name, String desc, Object[] a, boolean made) {
        Type ret = Type.getReturnType(desc); Object in = w.instead(on, owner, name, desc, a); if (in != NO) return in;
        if (on != null && on.getClass().isArray()) { if (!name.equals("clone")) return w.none(ret); Object c = copy(on); w.own(c); return c; }
        Class<?> k = real(owner); if (on != null && (k == null || !k.isInstance(on))) k = on.getClass(); if (k == null) return w.none(ret); Class<?> of = k;
        Method m = methods.computeIfAbsent(k.getName() + "." + name + desc, x -> Optional.ofNullable(method(of, name, desc))).orElse(null); if (m == null) return w.none(ret);
        Object[] args = given(m.getParameterTypes(), a); if (args == null) return w.none(ret); boolean keeps = name.equals(KEEPS) && on instanceof Map<?, ?>; if (!(keeps && args[0] != null && ((Map<?, ?>) on).get(args[0]) != null) && !w.may(on, owner, name)) { on = w.apart(on, keeps); if (on == null) return w.none(ret); m = method(on.getClass(), name, desc); if (m == null) return w.none(ret); }
        if (name.equals(KEEPS) && args.length == 2 && bare(a[1]) instanceof Fn f && args[1] instanceof java.util.function.Function<?, ?> g) args[1] = (java.util.function.Function<Object, Object>) k0 -> kept(f, k0, (java.util.function.Function<Object, Object>) g);
        for (int i = 0; i < args.length; i++) if (args[i] instanceof Cloneable && args[i].getClass().getName().startsWith("org.joml.") && !w.his(args[i])) try { args[i] = args[i].getClass().getMethod("clone").invoke(args[i]); } catch (ReflectiveOperationException e) { return w.none(ret); } // (these take the answer into what they are handed: never into the server's)
        boolean lib = fits(owner, LIB), theirs = false;
        if (lib && on == null) for (int i = 0; i < args.length; i++) if (box(args[i]) && !w.his(args[i])) { if (!m.getReturnType().isPrimitive()) theirs = true; else if (!owner.equals("java/util/Objects") && !name.equals("identityHashCode")) args[i] = twin(args[i]); } // (sort, fill, addAll: what it does to the server's, it does to a copy)
        Object whose = on == null ? m : List.of(m, on.getClass()); if (LACKS.contains(whose)) return NO;
        try { Object r = m.invoke(on, args); if (bare(r) instanceof Fn f) return f; r = m.getReturnType().isPrimitive() ? whole(r) : w.seen(r); boolean flow = on instanceof java.util.stream.BaseStream<?, ?>, fresh = made ? !theirs || fits(name, "(new|copy).*") : lib && (name.equals("toArray") || !box(on) && (flow || !(r instanceof Map<?, ?>)));
            boolean put = lib && !flow && m.getReturnType() == Object.class && !(r instanceof Map.Entry<?, ?> && on != null && on.getClass().getName().contains("Entr")); // (what somebody had put in, not what the call made; but an entry of his own map is his)
            boolean game = r != null && (lib ? !r.getClass().isArray() : on instanceof Iterable<?> || on instanceof Map<?, ?>) && !fits(r.getClass().getName().replace('.', '/'), LIB);
            if (fresh && !put && !game || name.startsWith("copy")) w.own(r); return r; }
        catch (IllegalAccessException | IllegalArgumentException e) { return w.none(ret); }
        catch (InvocationTargetException | RuntimeException | LinkageError e) { Throwable c = e instanceof InvocationTargetException ? e.getCause() : e; if (c instanceof Thrown || c instanceof Enough) throw (RuntimeException) c; if (!lacks(c)) throw c == e ? (RuntimeException) e : new Thrown(c);
            if (!Mods.game(Type.getInternalName(on == null ? k : on.getClass())) && LACKS.add(whose)) com.claudemod.ClaudeMod.LOGGER.info("[Claude client] {}.{} is nothing the server's own code can say, not asked again: {} (Paper.ask)", owner, name, c.toString()); return NO; } // (the game's own stands for many things: what fails for one doesn't for the next)
    }
    /** It only holds things. What's got out of the server's (a view, an entry, a list in a list) is the server's as well. */
    private static boolean box(Object o) { return o instanceof Iterable<?> || o instanceof java.util.Iterator<?> || o instanceof Map<?, ?> || o instanceof Map.Entry<?, ?> || o instanceof java.nio.Buffer || o instanceof com.google.common.collect.Multimap<?, ?> || o instanceof com.google.common.collect.Table<?, ?, ?> || o != null && o.getClass().isArray(); }
    private static Object twin(Object o) { return o.getClass().isArray() ? copy(o) : o instanceof Map<?, ?> m ? new java.util.LinkedHashMap<>(m) : o instanceof Set<?> s ? new java.util.LinkedHashSet<>(s) : o instanceof java.util.Collection<?> c ? new ArrayList<>(c) : o; }
    private Object mine(Object arr) { w.own(arr); if (arr instanceof Object[] all) for (Object o : all) if (o != null) mine(o); return arr; }
    private static Object copy(Object arr) { int n = Array.getLength(arr); Object r = Array.newInstance(arr.getClass().getComponentType(), n); System.arraycopy(arr, 0, r, 0, n); return r; }
    private Method method(Class<?> k, String name, String desc) {
        Deque<Class<?>> todo = new ArrayDeque<>(); Set<Class<?>> been = new HashSet<>(); for (Class<?> c = k; c != null; c = c.getSuperclass()) todo.add(c); if (k.isInterface()) todo.add(Object.class);
        while (!todo.isEmpty()) { Class<?> c = todo.poll(); if (!been.add(c)) continue;
            if (whole(c, 1)) try { for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name) && Type.getMethodDescriptor(m).equals(desc)) { if (!(Modifier.isPublic(m.getModifiers()) && Modifier.isPublic(c.getModifiers()) && c.getModule().isExported(c.getPackageName()))) try { m.setAccessible(true); } catch (RuntimeException e) { continue; } return m; } }
            catch (RuntimeException | Error e) { if (e instanceof VirtualMachineError v) throw v; /* (a class that names something no server has; mixin answers with an Error of its own) */ }
            todo.addAll(List.of(c.getInterfaces())); }
        return null;
    }
    private Object[] given(Class<?>[] types, Object[] a) { Object[] out = new Object[a.length]; for (int i = 0; i < a.length; i++) if ((out[i] = given(a[i], types[i])) == NO) return null; return out; }
    /** A value of this code as real code takes it; NO when it can't. */
    private Object given(Object v, Class<?> t) { w.lent(v);
        if (v == null) return t.isPrimitive() ? NO : null; if (v instanceof Unknown) return NO;
        if (t.isPrimitive()) { if (!(whole(v) instanceof Number n)) return NO; return t == boolean.class ? (Object) (n.intValue() != 0) : t == char.class ? (Object) (char) n.intValue() : t == byte.class ? (Object) n.byteValue() : t == short.class ? (Object) n.shortValue() : t == int.class ? (Object) n.intValue() : t == long.class ? (Object) n.longValue() : t == float.class ? (Object) n.floatValue() : (Object) n.doubleValue(); }
        if (v instanceof Fn f) { Object p = proxy(f); return p != null && t.isInstance(p) ? p : t == Object.class ? f : NO; } // (into a list as what a player's game has in it, too: the server's own code may read that list, and a big mod's guide book was an error page by it. Stage 3990)
        return t.isInstance(v) ? v : NO;
    }
    private final Map<Class<?>, Constructor<?>[]> news = new HashMap<>();
    /** None where one of them takes what no server has; asked once, for each time the game looks for that class anew. */
    private Constructor<?>[] news(Class<?> k) { try { return whole(k, 2) ? k.getDeclaredConstructors() : new Constructor<?>[0]; } catch (LinkageError | RuntimeException e) { return new Constructor<?>[0]; } }
    /** new: the real thing where the server has its class and takes these values, else a Thing its constructor is run on. */
    Object make(String cls, String desc, Object[] a, Thing t) {
        Class<?> k = t != null || heard(cls) || starting && runs(cls) && (node(cls).access & Opcodes.ACC_RECORD) == 0 ? null : real(cls);
        if (k != null) try { for (Constructor<?> c : news.computeIfAbsent(k, this::news)) { if (!Type.getConstructorDescriptor(c).equals(desc)) continue; Object[] args = given(c.getParameterTypes(), a); if (args == null || !w.may(null, cls, "<init>")) break;
                if (!(Modifier.isPublic(c.getModifiers()) && Modifier.isPublic(k.getModifiers()))) c.setAccessible(true); Object o = c.newInstance(args); w.own(o); sift(o, () -> c.newInstance(args), args, 0); return o; } }
            catch (InvocationTargetException e) { if (!lacks(e.getCause())) throw new Thrown(e.getCause()); } catch (ReflectiveOperationException | LinkageError | RuntimeException e) { if (e instanceof Thrown || e instanceof Enough) throw (RuntimeException) e; } // (one that needs what no server has: made on paper)
        if (t == null) t = new Thing(cls); if (starting) born.put(cls, t); init(cls, desc, t, a); return t;
    }
    /** What was made on paper only because its making read what no server has (where his camera looks), as the real thing: the same class with the same in it, for the server takes nothing else. null: it has no such class, or not all that's in it is known. (A spell's message: main, 12-29 20:41, stage 3990) */
    Object solid(Thing t) {
        Class<?> k = t.blank ? null : real(t.cls); if (k == null || k.isRecord() || Modifier.isAbstract(k.getModifiers()) || !whole(k, 4)) return null; // shortcut: no record, its fields can't be set afterwards; when a mod's message that is one asks the camera while it's made
        try { var u = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); u.setAccessible(true); Object o = ((sun.misc.Unsafe) u.get(null)).allocateInstance(k);
            for (Class<?> c = k; c != Object.class; c = c.getSuperclass()) for (Field f : c.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers()) && t.has.containsKey(f.getName())) { Object v = given(t.has.get(f.getName()), f.getType()); if (v == NO) return null; f.setAccessible(true); f.set(o, v); }
            w.own(o); return o;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) { return null; }
    }
    /** What the making of his new thing fetched and didn't make itself (one more, made alike, holds the very same) stays the server's. */
    private void sift(Object o, java.util.concurrent.Callable<?> more, Object[] args, int deep) {
        Object twin = null; for (Field f : holds.computeIfAbsent(o.getClass(), this::holds)) try { Object v = f.get(o); if (v == null || w.his(v) || java.util.stream.Stream.of(args).anyMatch(x -> x == v)) continue;
            if (twin == null) twin = more.call(); Object t = f.get(twin); if (t == v) w.lent(v); else if (t != null && t.getClass() == v.getClass() && deep < 3) sift(v, () -> t, args, deep + 1); } catch (Exception | LinkageError e) { return; }
    }
    private final Map<Class<?>, List<Field>> holds = new HashMap<>();
    private List<Field> holds(Class<?> k) {
        List<Field> all = new ArrayList<>(); for (; k != null && !fits(k.getName().replace('.', '/'), LIB); k = k.getSuperclass()) if (!whole(k, 4)) break; else try { for (Field f : k.getDeclaredFields()) if (!Modifier.isStatic(f.getModifiers()) && !f.getType().isPrimitive() && !f.getType().isEnum() && f.getType() != String.class) { f.setAccessible(true); all.add(f); } } catch (LinkageError | RuntimeException e) { break; } return all;
    }
    private void init(String owner, String desc, Object on, Object[] a) {
        if (on instanceof Thing t) t.built = true; M m = null; if (runs(owner)) for (MethodNode x : node(owner).methods) if (x.name.equals("<init>") && x.desc.equals(desc)) m = new M(node(owner), x);
        if (m != null) run(m, on, a); else if (on instanceof Thing t && owner.equals("java/lang/Enum")) { t.has.put("Enum.name", a[0]); t.has.put("Enum.toString", a[0]); t.has.put("Enum.ordinal", a[1]); }
        else if (on instanceof Thing t && !owner.equals("java/lang/Object") && !owner.equals("java/lang/Record")) w.client(t, owner, "<init>", desc, a);
    }

    // ------------------------------------------------------------------ fields

    /** Its own statics are his client's: run once, here. The server's are read as they stand, and never written. */
    private boolean paperStatics(String cls) { return own.computeIfAbsent(cls, x -> { Class<?> k = real(cls); if (k != null && k.isEnum() && !loud(cls) && whole(k, 8)) try { Class.forName(k.getName(), true, loader); return false; } catch (Exception | Error e) { if (e instanceof VirtualMachineError v) throw v; /* (it needs what no server has; as in `real`) */ } return k == null || idle(k); }); }
    void begin(String cls) {
        if (begun.contains(cls) || !runs(cls) || !paperStatics(cls)) return; begun.add(cls); ClassNode c = node(cls); if (c.superName != null) begin(c.superName);
        for (FieldNode f : c.fields) if ((f.access & Opcodes.ACC_STATIC) != 0 && f.value != null) statics.put(cls + "." + f.name, f.value);
        for (MethodNode m : c.methods) if (m.name.equals("<clinit>")) try { run(new M(c, m), null, new Object[0]); } catch (Thrown e) { com.claudemod.ClaudeMod.LOGGER.info("[Claude client] {} didn't start up on paper: {} (Paper.begin)", cls, e.what); }
            catch (Enough e) { begun.remove(cls); own.remove(cls); statics.keySet().removeIf(k -> k.startsWith(cls + ".")); throw e; } // (half of it is worse than none: the next one who needs it begins anew, or finds the server's, up by then)
    }
    private String declares(String cls, String name) {
        Deque<String> todo = new ArrayDeque<>(List.of(cls)); while (!todo.isEmpty()) { String n = todo.poll(); ClassNode c = node(n); if (c == null) continue; for (FieldNode f : c.fields) if (f.name.equals(name)) return n; if (c.superName != null) todo.add(c.superName); todo.addAll(c.interfaces); } return null;
    }
    Object getStatic(String owner, String name, String desc) {
        String in = declares(owner, name); Type t = Type.getType(desc);
        if (in == null) { if (only(owner)) return w.field(null, owner, name, desc); }
        else { String key = in + "." + name; if (statics.containsKey(key)) return statics.get(key); if (w.strange(in)) return w.field(null, in, name, desc); if (paperStatics(in)) { begin(in); return statics.containsKey(key) ? statics.get(key) : zero(t); } }
        Object known = w.instead(null, owner, name, desc, null); if (known != NO) return known; if (in != null && sided(in, name)) return statics.get(in + "." + name);
        Class<?> k = real(in == null ? owner : in); Field f = k == null ? null : field(k, name); if (f == null) return w.none(t);
        try { Object v = f.get(null); return f.getType().isPrimitive() ? whole(v) : w.seen(v); } catch (IllegalAccessException | LinkageError e) { return w.none(t); }
    }
    private static final String DIST = "Lnet/neoforged/api/distmarker/Dist;"; private static final String SIDE = "(?i)is(physical|logical)?(client|server|dedicatedserver)(side|dist)?|get(environment|environmenttype|physicalside)";
    private static boolean side(AbstractInsnNode x) { return x instanceof FieldInsnNode f && f.getOpcode() == Opcodes.GETSTATIC && f.desc.equals(DIST) || x instanceof MethodInsnNode m && m.desc.startsWith("()") && (m.desc.endsWith(DIST) || fits(m.name, SIDE)); }
    /** A half its mod picked at the start by the side it was on (a proxy): the statement that picked it is run again here, as a player's game runs it. false: it isn't one. */
    private boolean sided(String in, String name) {
        String key = in + "." + name; if (!asOne.add(key)) return false; ClassNode c = node(in); Set<String> ask = new HashSet<>(); for (MethodNode m : c.methods) for (AbstractInsnNode x : m.instructions) if (side(x)) ask.add(m.name + m.desc);
        for (MethodNode m : c.methods) for (AbstractInsnNode x : m.instructions) { if (x.getOpcode() != Opcodes.PUTSTATIC || !((FieldInsnNode) x).name.equals(name)) continue; AbstractInsnNode q = x; int back = 0;
            while (q != null && back++ < 60 && !(q != x && q instanceof FieldInsnNode o && q.getOpcode() == Opcodes.PUTSTATIC && !o.name.equals(name)) && !side(q) && !(q instanceof InvokeDynamicInsnNode d && java.util.Arrays.stream(d.bsmArgs).anyMatch(o -> o instanceof Handle h && h.getOwner().equals(in) && ask.contains(h.getName() + h.getDesc())))) q = q.getPrevious(); if (back > 60 || q != null && q.getOpcode() == Opcodes.PUTSTATIC) continue; // (another's statement lies between: that question was about the other)
            while (q != null && !(q instanceof LineNumberNode)) q = q.getPrevious(); if (q == null) continue; Type[] t = Type.getArgumentTypes(m.desc); Object[] a = new Object[t.length]; for (int i = 0; i < a.length; i++) a[i] = w.none(t[i]); Thing self = new Thing(in); self.blank = true; int was = deep;
            try { go(new M(c, m), self, a, m.instructions.indexOf(q), name, Integer.MAX_VALUE); } catch (Thrown e) { deep = was; } if (statics.get(key) == null) { statics.remove(key); continue; } com.claudemod.ClaudeMod.LOGGER.info("[Claude client] {} picked as a player's game picks it: {} (Paper.sided)", key, statics.get(key) instanceof Thing v ? v.cls : statics.get(key).getClass().getSimpleName()); return true; }
        return false;
    }
    /** What a start-up both sides share does only in a player's game: each `if (client)` on its way is run as that game runs it, and nothing else: the server has done the rest. */
    void halves(String cls, java.util.function.Predicate<String> ours) {
        Deque<M> todo = new ArrayDeque<>(); Set<String> been = new HashSet<>(); if (node(cls) != null) for (MethodNode m : node(cls).methods) if (m.name.endsWith("init>")) todo.add(new M(node(cls), m));
        for (int n = 0; n < 300 && !todo.isEmpty(); n++) { M f = todo.poll(); InsnList code = f.m.instructions; for (int i = 0; i < code.size(); i++) { AbstractInsnNode x = code.get(i);
            if (!side(x)) { if (x instanceof MethodInsnNode k && ours.test(k.owner) && runs(k.owner)) { M g = find(k.owner, k.name, k.desc); if (g != null && been.add(g.in.name + "." + g.m.name + g.m.desc)) todo.add(g); } continue; }
            AbstractInsnNode j = x.getNext(); for (int k = 0; k < 4 && j != null && !(j instanceof JumpInsnNode); k++) j = j.getNext(); if (!(j instanceof JumpInsnNode to) || code.indexOf(to.label) <= i) continue; AbstractInsnNode q = x; while (q != null && !(q instanceof LineNumberNode)) q = q.getPrevious(); if (q == null) continue;
            AbstractInsnNode last = to.label.getPrevious(); while (last != null && last.getOpcode() < 0) last = last.getPrevious(); int end = code.indexOf(to.label); if (last instanceof JumpInsnNode g && g.getOpcode() == Opcodes.GOTO && code.indexOf(g.label) > end) end = code.indexOf(g.label); else if (last != null && last.getOpcode() >= Opcodes.IRETURN && last.getOpcode() <= Opcodes.RETURN) end = code.size();
            Type[] t = Type.getArgumentTypes(f.m.desc); Object[] a = new Object[t.length]; for (int k = 0; k < a.length; k++) a[k] = w.none(t[k]); Thing self = new Thing(f.in.name); self.blank = true; int was = deep; try { go(f, self, a, code.indexOf(q), null, end); } catch (Thrown e) { deep = was; } i = end; } }
    }
    Object getField(Object on, String owner, String name, String desc) {
        if (on == null) throw new Thrown(new NullPointerException(owner + "." + name)); Type t = Type.getType(desc);
        if (on instanceof Thing x) { if (x.has.containsKey(name)) return x.has.get(name); boolean mine = declares(owner, name) != null; Object v = mine && x.built ? zero(t) : mine ? w.none(t) : w.field(x, owner, name, desc); if (!x.cls.equals("net/minecraft/client/Minecraft") || v instanceof Thing s && s.blank) x.has.put(name, v); return v; } // (which screen is up, which world he's in: asked anew each time)
        if (on instanceof Fn) return w.none(t); Object known = w.field(on, owner, name, desc); if (known != NO) return known;
        Field f = field(on.getClass(), name); if (f == null) return w.none(t);
        try { Object v = f.getType().isPrimitive() ? whole(f.get(on)) : f.get(on); Object[] set = beside.getOrDefault(on, Map.of()).get(name); if (set != null && (v == set[1] || f.getType().isPrimitive() && v.equals(set[1]))) return set[0]; if (f.getType().isPrimitive()) return v; v = w.seen(v); if (w.his(on)) w.own(v); return v; } catch (IllegalAccessException e) { return w.none(t); }
    }
    private void putField(Object on, String name, Object v) {
        if (on == null) throw new Thrown(new NullPointerException(name));
        if (on instanceof Thing x) { x.has.put(name, v); if (v instanceof Thing k && k.name.isEmpty() && ease < 2 && name.indexOf('$') < 0 /* (not the compiler's own: this$0) */) k.name = name; return; }
        Field f = field(on.getClass(), name); if (f == null) return;
        if (!w.his(on)) { if (w.beside(on)) try { beside.computeIfAbsent(on, k -> new HashMap<>()).put(name, new Object[] {v, f.getType().isPrimitive() ? whole(f.get(on)) : f.get(on)}); } catch (IllegalAccessException e) { /* (nor could it be read) */ } return; } Object g = given(v, f.getType()); if (g == NO) return;
        try { f.set(on, g); } catch (IllegalAccessException e) { /* (a record's, set already) */ }
    }
    private final Map<Class<?>, Map<String, Optional<Field>>> fields = new HashMap<>();
    private Field field(Class<?> k, String name) { return fields.computeIfAbsent(k, x -> new HashMap<>()).computeIfAbsent(name, x -> Optional.ofNullable(look(k, name))).orElse(null); }
    private Field look(Class<?> k, String name) { for (Class<?> c = k; c != null; c = c.getSuperclass()) if (whole(c, 4)) try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f; } catch (NoSuchFieldException e) { for (Class<?> i : c.getInterfaces()) try { return i.getField(name); } catch (NoSuchFieldException | LinkageError x) { /* (on) */ } } catch (RuntimeException | Error e) { if (e instanceof VirtualMachineError v) throw v; /* (one that names what no server has) */ } return null; }
    private static Object zero(Type t) { return switch (t.getSort()) { case Type.LONG -> 0L; case Type.FLOAT -> 0f; case Type.DOUBLE -> 0d; case Type.ARRAY, Type.OBJECT, Type.METHOD, Type.VOID -> null; default -> 0; }; }
    /** The JVM's own word on whether a class has run its static code yet. sun.misc.Unsafe lost it with Java 22 (rr-audit's server runs on 25: 357 keys, messages and starts of mods stopped short there in an hour, and none here on 21), so it's asked for where it still is. */
    @SuppressWarnings("removal") private static final java.lang.invoke.MethodHandle IDLE, LOADED, HOOKS; /** Into every class, as Java itself looks; null: this Java keeps it to itself. */ public static final java.lang.invoke.MethodHandles.Lookup ALL; static { java.lang.invoke.MethodHandle h = null, has = null, hooks = null; java.lang.invoke.MethodHandles.Lookup all = null; try {
        var f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true); var u = (sun.misc.Unsafe) f.get(null); var l = java.lang.invoke.MethodHandles.Lookup.class.getDeclaredField("IMPL_LOOKUP"); all = (java.lang.invoke.MethodHandles.Lookup) u.getObject(u.staticFieldBase(l), u.staticFieldOffset(l));
        has = all.findVirtual(ClassLoader.class, "findLoadedClass", java.lang.invoke.MethodType.methodType(Class.class, String.class)).bindTo(Paper.class.getClassLoader());
        Class<?> in = Class.forName("jdk.internal.misc.Unsafe"); h = all.findVirtual(in, "shouldBeInitialized", java.lang.invoke.MethodType.methodType(boolean.class, Class.class)).bindTo(all.findStatic(in, "getUnsafe", java.lang.invoke.MethodType.methodType(in)).invoke());
        hooks = all.findGetter(org.spongepowered.asm.mixin.transformer.ClassInfo.class, "mixins", Set.class);
    } catch (Throwable e) { com.claudemod.ClaudeMod.LOGGER.error("[Claude client] this Java or its mixins don't tell all of which classes have run and what hooks are in them: every mod's own statics are paper, or some are loaded in vain (Paper.IDLE)", e); } IDLE = h; LOADED = has; HOOKS = hooks; ALL = all; }
    /** What a running class names: its list, how long that is, and one line of it as whose method, which and of what shape. null: this Java doesn't tell, and of several lambdas alike none is run. */
    private static final java.lang.invoke.MethodHandle[] POOL; static { java.lang.invoke.MethodHandle[] p = null; if (ALL != null) try { Class<?> c = Class.forName("jdk.internal.reflect.ConstantPool");
        p = new java.lang.invoke.MethodHandle[] {ALL.findVirtual(Class.class, "getConstantPool", java.lang.invoke.MethodType.methodType(c)), ALL.findVirtual(c, "getSize", java.lang.invoke.MethodType.methodType(int.class)), ALL.findVirtual(c, "getMemberRefInfoAt", java.lang.invoke.MethodType.methodType(String[].class, int.class))};
    } catch (ReflectiveOperationException e) { com.claudemod.ClaudeMod.LOGGER.error("[Claude client] this Java doesn't tell what a lambda calls (Paper.POOL)", e); } POOL = p; }
    /** It hasn't run; not known: taken as that, so nothing of the running server is touched. */
    private static boolean idle(Class<?> k) { try { return IDLE == null || (boolean) IDLE.invokeExact(k); } catch (Throwable e) { throw new IllegalStateException(e); } }

    // ------------------------------------------------------------------ the instructions

    private static int num(Object o) { return o == null || o instanceof Unknown ? 0 : ((Number) whole(o)).intValue(); }
    private static boolean wide(Object o) { return o instanceof Long || o instanceof Double || o instanceof Unknown u && (u.kind == 'J' || u.kind == 'D'); }

    private static final String PAINT = "\\((?!.*GuiGraphics).*Lcom/mojang/blaze3d/vertex/(BufferBuilder|VertexConsumer|Tesselator);.*\\)V";
    Object run(M of, Object self, Object[] a) {
        if (++deep > 150) { deep = 0; throw new Enough(); }
        if (fits(of.m.desc, PAINT)) { deep--; return null; } // (it only paints: nothing to read there)
        try { return go(of, self, a, 0, null, Integer.MAX_VALUE); } catch (Stop e) { if (e.in.size() < 5) e.in.add(of.in.name.substring(of.in.name.lastIndexOf('/') + 1) + "." + of.m.name); throw e; } finally { deep--; }
    }
    /** till: over as soon as that static is set; stop: or there. */
    private Object go(M of, Object self, Object[] a, int start, String till, int stop) {
        MethodNode m = of.m; InsnList code = m.instructions; if (code.size() == 0) return w.none(Type.getReturnType(m.desc)); Object[] l = new Object[m.maxLocals + 2]; Stack s = new Stack(m.maxStack + 4); int at = 0;
        if ((m.access & Opcodes.ACC_STATIC) == 0) l[at++] = self;
        Type[] types = Type.getArgumentTypes(m.desc); for (int i = 0; i < a.length && i < types.length; i++) { l[at] = a[i]; at += types[i].getSize(); }
        if (start > 0 && m.localVariables != null) for (LocalVariableNode v : m.localVariables) if (v.index >= at && v.index < l.length && code.indexOf(v.start) <= start && code.indexOf(v.end) > start) l[v.index] = w.none(Type.getType(v.desc)); // (what the lines before it had set)
        for (int pc = start; ; ) try {
            while (true) {
                if (pc >= stop) return null;
                if (--left < 0 || (left & 1023) == 0 && System.nanoTime() > (until += rest())) throw new Enough(); AbstractInsnNode x = code.get(pc++); int op = x.getOpcode(); if (op < 0) continue;
                switch (x.getType()) {
                    case AbstractInsnNode.INT_INSN -> { int n = ((IntInsnNode) x).operand; if (op == Opcodes.NEWARRAY) { int size = num(s.pop()); s.push(Array.newInstance(switch (n) { case Opcodes.T_BOOLEAN -> boolean.class; case Opcodes.T_CHAR -> char.class; case Opcodes.T_FLOAT -> float.class; case Opcodes.T_DOUBLE -> double.class; case Opcodes.T_BYTE -> byte.class; case Opcodes.T_SHORT -> short.class; case Opcodes.T_LONG -> long.class; default -> int.class; }, size)); w.own(s.top()); } else s.push(n); }
                    case AbstractInsnNode.VAR_INSN -> { int v = ((VarInsnNode) x).var; if (op <= Opcodes.ALOAD) s.push(l[v]); else l[v] = s.pop(); }
                    case AbstractInsnNode.IINC_INSN -> { IincInsnNode i = (IincInsnNode) x; if (!(l[i.var] instanceof Unknown)) l[i.var] = num(l[i.var]) + i.incr; }
                    case AbstractInsnNode.LDC_INSN -> { Object c = ((LdcInsnNode) x).cst; s.push(c instanceof Type t ? cls(t) : c instanceof Handle || c instanceof org.objectweb.asm.ConstantDynamic ? null : c); }
                    case AbstractInsnNode.JUMP_INSN -> { if (op != Opcodes.GOTO && (s.top() instanceof Unknown || op >= Opcodes.IF_ICMPEQ && op <= Opcodes.IF_ICMPLE && s.v[s.n - 2] instanceof Unknown) && guessed.size() < 12) guessed.add(dark + " in " + of.in.name.substring(of.in.name.lastIndexOf('/') + 1) + "." + m.name); else if (op >= Opcodes.IF_ACMPEQ && op != Opcodes.GOTO && (unknown(s.top()) || op <= Opcodes.IF_ACMPNE && unknown(s.v[s.n - 2]))) vague.add(s.top() + " in " + m.name); if (jumps(op, s)) pc = code.indexOf(((JumpInsnNode) x).label); }
                    case AbstractInsnNode.TABLESWITCH_INSN -> { TableSwitchInsnNode t = (TableSwitchInsnNode) x; if (s.top() instanceof Unknown) vague.add("which of several in " + m.name); int n = num(s.pop()); pc = code.indexOf(n < t.min || n > t.max ? t.dflt : t.labels.get(n - t.min)); }
                    case AbstractInsnNode.LOOKUPSWITCH_INSN -> { LookupSwitchInsnNode t = (LookupSwitchInsnNode) x; if (s.top() instanceof Unknown) vague.add("which of several in " + m.name); int i = t.keys.indexOf(num(s.pop())); pc = code.indexOf(i < 0 ? t.dflt : t.labels.get(i)); }
                    case AbstractInsnNode.FIELD_INSN -> { FieldInsnNode f = (FieldInsnNode) x; switch (op) { case Opcodes.GETSTATIC -> s.push(getStatic(f.owner, f.name, f.desc)); case Opcodes.PUTSTATIC -> { String in = declares(f.owner, f.name); statics.put((in == null ? f.owner : in) + "." + f.name, s.pop()); if (s.last instanceof Thing k && k.name.isEmpty()) k.name = f.name; if (f.name.equals(till)) return null; }
                        case Opcodes.GETFIELD -> s.push(getField(s.pop(), f.owner, f.name, f.desc)); default -> { Object v = s.pop(); putField(s.pop(), f.name, v); } } }
                    case AbstractInsnNode.METHOD_INSN -> { MethodInsnNode k = (MethodInsnNode) x; Object[] in = s.pop(Type.getArgumentTypes(k.desc).length); Object on = op == Opcodes.INVOKESTATIC ? null : s.pop();
                        if (k.name.equals("<init>")) { if (on instanceof Fresh f) { Object o = make(k.owner, k.desc, in, null); s.swap(f, o); for (int i = 0; i < l.length; i++) if (l[i] == f) l[i] = o; } else init(k.owner, k.desc, on, in); }
                        else { Object r = call(op, k.owner, k.name, k.desc, on, in); if (!k.desc.endsWith(")V")) s.push(r); if (r instanceof Unknown) dark = k.owner.substring(k.owner.lastIndexOf('/') + 1) + "." + k.name; } }
                    case AbstractInsnNode.INVOKE_DYNAMIC_INSN -> s.push(dynamic((InvokeDynamicInsnNode) x, s, self));
                    case AbstractInsnNode.TYPE_INSN -> { String t = ((TypeInsnNode) x).desc; switch (op) {
                        case Opcodes.NEW -> { begin(t); s.push(heard(t) || real(t) == null ? new Thing(t) : new Fresh(t, new Object[0])); }
                        case Opcodes.ANEWARRAY -> { Class<?> k = real(t); s.push(Array.newInstance(k == null ? Object.class : k, num(s.pop()))); w.own(s.top()); }
                        case Opcodes.CHECKCAST -> s.push(cast(s.pop(), t)); default -> { if (unknown(s.top())) vague.add(s.top() + " in " + m.name); s.push(is(s.pop(), t) ? 1 : 0); } } }
                    case AbstractInsnNode.MULTIANEWARRAY_INSN -> { MultiANewArrayInsnNode n = (MultiANewArrayInsnNode) x; int[] d = new int[n.dims]; for (int i = n.dims - 1; i >= 0; i--) d[i] = num(s.pop()); Class<?> k = real(n.desc); for (int i = 0; i < n.dims && k != null; i++) k = k.getComponentType(); s.push(mine(Array.newInstance(k == null ? Object.class : k, d))); }
                    default -> { if (op >= Opcodes.IRETURN && op <= Opcodes.ARETURN) return s.pop(); if (op == Opcodes.RETURN) return null; if (op == Opcodes.ATHROW) { Object e = s.pop(); throw new Thrown(e == null ? new NullPointerException() : e); } plain(op, s); }
                }
            }
        } catch (Thrown | ClassCastException | ArithmeticException | IndexOutOfBoundsException | NegativeArraySizeException | ArrayStoreException e) {
            Object what = e instanceof Thrown t ? t.what : e; TryCatchBlockNode to = null; int from = pc - 1;
            for (TryCatchBlockNode b : m.tryCatchBlocks) if (from >= code.indexOf(b.start) && from < code.indexOf(b.end) && (b.type == null || (what instanceof Thing t ? line(t.cls).contains(b.type) || b.type.endsWith("/Throwable") || b.type.endsWith("/Exception") : real(b.type) != null && real(b.type).isInstance(what)))) { to = b; break; }
            if (to == null && ease > 0 && left > 0) { int on = pc, no = 0; for (; on < code.size() && !(code.get(on) instanceof LineNumberNode); on++) if (code.get(on) instanceof JumpInsnNode j && j.getOpcode() != Opcodes.GOTO && begins(j.label)) no = Math.max(no, code.indexOf(j.label)); // (a question that trips is a no: past what hangs on it, and out of its loop)
                on = Math.max(on, no); if (on < Math.min(code.size(), stop)) { gaps = true; if (guessed.size() < 12) guessed.add(what + " in " + of.in.name.substring(of.in.name.lastIndexOf('/') + 1) + "." + m.name); left -= 5000; s.n = 0; pc = on; continue; } }
            if (to == null) throw e instanceof Thrown ? e : new Thrown(e); s.n = 0; s.push(what); pc = code.indexOf(to.handler);
        }
    }

    /** It stands in for what nobody here knows. One with a name is one of a kind, and known by it. */
    private static boolean unknown(Object o) { return o instanceof Thing t && t.blank && t.name.isEmpty(); }
    private static boolean begins(LabelNode l) { AbstractInsnNode n = l; while (n != null && n.getOpcode() < 0 && !(n instanceof LineNumberNode)) n = n.getNext(); return n instanceof LineNumberNode; }
    private static final class Stack { Object[] v; int n; Object last; Stack(int size) { v = new Object[size]; }
        void push(Object o) { v[n++] = o; } Object pop() { return last = v[--n]; } Object top() { return v[n - 1]; }
        Object[] pop(int k) { Object[] out = new Object[k]; for (int i = k - 1; i >= 0; i--) out[i] = pop(); return out; }
        void swap(Object from, Object to) { for (int i = 0; i < n; i++) if (v[i] == from) v[i] = to; } }

    private static boolean jumps(int op, Stack s) {
        if (op == Opcodes.GOTO) return true; if (op == Opcodes.IFNULL) return s.pop() == null; if (op == Opcodes.IFNONNULL) return s.pop() != null;
        if (op >= Opcodes.IFEQ && op <= Opcodes.IFLE) { int n = num(s.pop()); return holds(op - Opcodes.IFEQ, n, 0); }
        Object b = s.pop(), a = s.pop(); if (op == Opcodes.IF_ACMPEQ) return a == b; if (op == Opcodes.IF_ACMPNE) return a != b; return holds(op - Opcodes.IF_ICMPEQ, num(a), num(b));
    }
    private static boolean holds(int how, int a, int b) { return switch (how) { case 0 -> a == b; case 1 -> a != b; case 2 -> a < b; case 3 -> a >= b; case 4 -> a > b; default -> a <= b; }; }

    private void plain(int op, Stack s) {
        if (op == Opcodes.NOP) return; if (op == Opcodes.ACONST_NULL) { s.push(null); return; } if (op <= Opcodes.ICONST_5) { s.push(op - Opcodes.ICONST_0); return; } if (op <= Opcodes.LCONST_1) { s.push((long) (op - Opcodes.LCONST_0)); return; } if (op <= Opcodes.FCONST_2) { s.push((float) (op - Opcodes.FCONST_0)); return; } if (op <= Opcodes.DCONST_1) { s.push((double) (op - Opcodes.DCONST_0)); return; }
        if (op >= Opcodes.IALOAD && op <= Opcodes.SALOAD) { int i = num(s.pop()); Object arr = s.pop(); if (arr == null) throw new Thrown(new NullPointerException()); if (!arr.getClass().isArray()) { s.push(w.none(Type.getObjectType("java/lang/Object"))); return; } Object v = Array.get(arr, i); s.push(op == Opcodes.AALOAD ? bare(w.seen(v)) : whole(v)); return; }
        if (op >= Opcodes.IASTORE && op <= Opcodes.SASTORE) { Object v = s.pop(); int i = num(s.pop()); Object arr = s.pop(); if (arr == null) throw new Thrown(new NullPointerException()); if (!arr.getClass().isArray() || !w.his(arr)) return; Object g = given(v instanceof Unknown ? 0 : v, arr.getClass().getComponentType()); if (g != NO) Array.set(arr, i, g); return; }
        switch (op) {
            case Opcodes.POP -> s.pop(); case Opcodes.POP2 -> { if (!wide(s.pop())) s.pop(); } case Opcodes.DUP -> s.push(s.top()); case Opcodes.SWAP -> { Object b = s.pop(), a = s.pop(); s.push(b); s.push(a); }
            case Opcodes.DUP_X1 -> { Object b = s.pop(), a = s.pop(); s.push(b); s.push(a); s.push(b); }
            case Opcodes.DUP_X2 -> { Object c = s.pop(), b = s.pop(); if (wide(b)) { s.push(c); s.push(b); s.push(c); } else { Object a = s.pop(); s.push(c); s.push(a); s.push(b); s.push(c); } }
            case Opcodes.DUP2 -> { Object b = s.pop(); if (wide(b)) { s.push(b); s.push(b); } else { Object a = s.pop(); s.push(a); s.push(b); s.push(a); s.push(b); } }
            case Opcodes.DUP2_X1 -> { Object c = s.pop(), b = s.pop(); if (wide(c)) { s.push(c); s.push(b); s.push(c); } else { Object a = s.pop(); s.push(b); s.push(c); s.push(a); s.push(b); s.push(c); } }
            case Opcodes.DUP2_X2 -> { Object d = s.pop(), c = s.pop(); if (wide(d)) { if (wide(c)) { s.push(d); s.push(c); s.push(d); } else { Object b = s.pop(); s.push(d); s.push(b); s.push(c); s.push(d); } } else { Object b = s.pop(); if (wide(b)) { s.push(c); s.push(d); s.push(b); s.push(c); s.push(d); } else { Object a = s.pop(); s.push(c); s.push(d); s.push(a); s.push(b); s.push(c); s.push(d); } } }
            case Opcodes.ARRAYLENGTH -> { Object arr = s.pop(); if (arr == null) throw new Thrown(new NullPointerException()); s.push(arr.getClass().isArray() ? (Object) Array.getLength(arr) : Unknown.I); }
            case Opcodes.MONITORENTER, Opcodes.MONITOREXIT -> s.pop();
            case Opcodes.INEG, Opcodes.LNEG, Opcodes.FNEG, Opcodes.DNEG -> { Object v = s.pop(); s.push(v instanceof Unknown ? v : v instanceof Integer i ? (Object) (-i) : v instanceof Long j ? (Object) (-j) : v instanceof Float f ? (Object) (-f) : (Object) (-(Double) v)); }
            case Opcodes.I2L, Opcodes.F2L, Opcodes.D2L -> { Object v = s.pop(); s.push(v instanceof Unknown ? Unknown.J : (Object) ((Number) v).longValue()); }
            case Opcodes.I2F, Opcodes.L2F, Opcodes.D2F -> { Object v = s.pop(); s.push(v instanceof Unknown ? Unknown.F : (Object) ((Number) v).floatValue()); }
            case Opcodes.I2D, Opcodes.L2D, Opcodes.F2D -> { Object v = s.pop(); s.push(v instanceof Unknown ? Unknown.D : (Object) ((Number) v).doubleValue()); }
            case Opcodes.L2I, Opcodes.F2I, Opcodes.D2I -> { Object v = s.pop(); s.push(v instanceof Unknown ? Unknown.I : (Object) (v instanceof Float f ? (int) (float) f : v instanceof Double d ? (int) (double) d : (int) (long) (Long) v)); }
            case Opcodes.I2B, Opcodes.I2C, Opcodes.I2S -> { Object v = s.pop(); if (v instanceof Unknown) s.push(v); else { int n = num(v); s.push((Object) (op == Opcodes.I2B ? (int) (byte) n : op == Opcodes.I2C ? (int) (char) n : (int) (short) n)); } }
            case Opcodes.LCMP, Opcodes.FCMPL, Opcodes.FCMPG, Opcodes.DCMPL, Opcodes.DCMPG -> { Object b = s.pop(), a = s.pop(); if (a instanceof Unknown || b instanceof Unknown) { s.push(Unknown.I); return; } if (a instanceof Long i) { s.push(Long.compare(i, (Long) b)); return; } double p = ((Number) a).doubleValue(), q = ((Number) b).doubleValue(); s.push(p > q ? 1 : p < q ? -1 : p == q ? 0 : op == Opcodes.FCMPG || op == Opcodes.DCMPG ? 1 : -1); }
            default -> { Object b = s.pop(), a = s.pop(); s.push(sum(op, a, b)); }
        }
    }
    private static Object sum(int op, Object a, Object b) {
        char kind = op < Opcodes.ISHL ? "IJFD".charAt((op - Opcodes.IADD) % 4) : (op & 1) == 0 ? 'I' : 'J'; if (a instanceof Unknown || b instanceof Unknown) return Unknown.of(kind); int how = op < Opcodes.ISHL ? (op - Opcodes.IADD) / 4 : 6 + (op - Opcodes.ISHL) / 2; Number x = (Number) whole(a), y = (Number) whole(b);
        return switch (kind) {
            case 'I' -> { int p = x.intValue(), q = y.intValue(); yield switch (how) { case 0 -> p + q; case 1 -> p - q; case 2 -> p * q; case 3 -> p / q; case 4 -> p % q; case 6 -> p << q; case 7 -> p >> q; case 8 -> p >>> q; case 9 -> p & q; case 10 -> p | q; default -> p ^ q; }; }
            case 'J' -> { long p = x.longValue(), q = y.longValue(); yield switch (how) { case 0 -> p + q; case 1 -> p - q; case 2 -> p * q; case 3 -> p / q; case 4 -> p % q; case 6 -> p << q; case 7 -> p >> q; case 8 -> p >>> q; case 9 -> p & q; case 10 -> p | q; default -> p ^ q; }; }
            case 'F' -> { float p = x.floatValue(), q = y.floatValue(); yield switch (how) { case 0 -> p + q; case 1 -> p - q; case 2 -> p * q; case 3 -> p / q; default -> p % q; }; }
            default -> { double p = x.doubleValue(), q = y.doubleValue(); yield switch (how) { case 0 -> p + q; case 1 -> p - q; case 2 -> p * q; case 3 -> p / q; default -> p % q; }; } };
    }

    private Object cls(Type t) { if (t.getSort() == Type.METHOD) return null; Class<?> k = t.getSort() == Type.OBJECT || t.getSort() == Type.ARRAY ? real(t.getInternalName()) : prim(t); if (k != null) return k; Thing c = new Thing("java/lang/Class"); c.has.put("of", t.getInternalName()); return c; }
    /** What the server has must really be one. What only a player's game has is taken at the code's word. */
    private Object cast(Object o, String t) {
        if (o == null || o instanceof Fn) return o; Class<?> k = real(t);
        if (o instanceof Thing x) { if (x.blank && (gameClient(t) || k != null)) { Object v = w.none(Type.getObjectType(t)); if (v != null && !(v instanceof Thing)) return v; if (v instanceof Thing y && !y.blank) return y; x.cls = t; } return o; }
        if (k != null && !k.isInstance(o)) throw new Thrown(new ClassCastException(o.getClass().getName() + " is no " + t)); return o;
    }
    boolean is(Object o, String t) {
        if (o == null || t.equals("net/minecraft/server/level/ServerPlayer") || t.equals("net/minecraft/server/level/ServerLevel")) return false; if (o instanceof Fn f) return f.itf.equals(t); // (to a player's own game he and the world are neither)
        if (o instanceof Thing x) { if (x.blank || t.equals("java/lang/Object")) return x.cls.equals(t); Deque<String> todo = new ArrayDeque<>(line(x.cls)); Set<String> been = new HashSet<>(); while (!todo.isEmpty()) { String n = todo.poll(); if (n.equals(t) || gameClient(n) && gameClient(t) && w.client(null, n, "instanceof", t, new Object[0]) == Boolean.TRUE) return true; if (been.add(n) && node(n) != null) todo.addAll(node(n).interfaces); } return false; }
        Class<?> k = real(t); return k != null ? k.isInstance(o) : gameClient(t) && w.client(null, t, "instanceof", Type.getInternalName(o.getClass()), new Object[] {o}) == Boolean.TRUE;
    }

    private Object dynamic(InvokeDynamicInsnNode x, Stack s, Object self) {
        Type[] in = Type.getArgumentTypes(x.desc); Object[] a = s.pop(in.length); Type ret = Type.getReturnType(x.desc);
        switch (x.bsm.getOwner()) {
            case "java/lang/invoke/LambdaMetafactory": return new Fn(ret.getInternalName(), x.name, (Type) x.bsmArgs[0], (Handle) x.bsmArgs[1], a);
            case "java/lang/invoke/StringConcatFactory": { StringBuilder b = new StringBuilder(); String recipe = x.name.equals("makeConcat") ? "\1".repeat(a.length) : (String) x.bsmArgs[0]; int i = 0, c = 1; for (char ch : recipe.toCharArray()) if (ch == '\1') { b.append(text(a[i], in[i])); i++; } else if (ch == '\2') b.append(x.bsmArgs[c++]); else b.append(ch); return b.toString(); }
            case "java/lang/runtime/ObjectMethods": { if (self instanceof Thing t) return switch (x.name) { case "equals" -> a[1] instanceof Thing o && o.cls.equals(t.cls) && Objects.equals(o.has, t.has) ? 1 : 0; case "hashCode" -> t.has.hashCode(); default -> t.toString(); }; return switch (x.name) { case "equals" -> self.equals(a[1]) ? 1 : 0; case "hashCode" -> self.hashCode(); default -> self.toString(); }; }
            case "java/lang/runtime/SwitchBootstraps": { if (a[0] == null) return -1; for (int i = num(a[1]); i < x.bsmArgs.length; i++) { Object l = x.bsmArgs[i]; if (l instanceof Type t ? is(a[0], t.getInternalName()) : l instanceof String n ? a[0] instanceof Enum<?> e ? e.name().equals(n) : n.equals(a[0]) : l.equals(whole(a[0]))) return i; } return x.bsmArgs.length; }
            default: return w.none(ret);
        }
    }
    private Object text(Object v, Type t) { return v == null ? "null" : v instanceof Unknown || v instanceof Thing || v instanceof Fn ? w.none(Type.getObjectType("java/lang/String")) : t.getSort() == Type.BOOLEAN ? num(v) != 0 : t.getSort() == Type.CHAR ? (Object) (char) num(v) : v; }
}
