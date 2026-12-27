package com.claudemod.director;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

/**
 * What a mod's own code says of the messages its client sends, read from its class files and never loaded: who makes each one (a
 * window of its own, or a key, a wheel, a thing in the hand), with what values, and what the server does when one comes in. The
 * mod's server can't be asked "may he?", and some mods trust their client, so this is where he learns which messages a player's
 * client sends at all and which of them do what only an operator may (ClientEcho decides by it). Only the game's and the
 * loader's names stand here, never a mod's.
 */
final class ClientCode {
    private ClientCode() {}

    /** One way its client makes a message: the constructor it calls and what that calls its values ("" where the class file doesn't say). */
    record Make(String desc, List<String> names) {}
    /**
     * What the code says of one message.
     * makes: the constructors its client calls (none: nothing I can read ever sends it). hand: sent from no window with slots (a key, the wheel, a thing held, a value box). key: a key or the wheel starts it.
     * windows: the menu classes of the windows that send it. after: the server's messages that put up the screen it is sent from (or that it
     * answers by itself): with no hand and no window, only what comes after one of those. via: the classes between the two, and what they are made with. about: the mod's own classes both ends work with.
     * handled: its server's side was found. operator, sets, moves, gives: where that side, run for a survival player who is no
     * operator, stops at that question, writes a setting of the server's or the world's, puts somebody somewhere, puts a thing
     * in a pack or a hand ("" where it doesn't). lost: where the trail ended in code that couldn't be read ("" when all of it was).
     * far: where it went on in a class that knows nothing of what it was called as (""): enough for what his own press sends, not for what he'd name himself.
     */
    record Told(List<Make> makes, boolean hand, boolean key, Set<String> windows, Set<String> after, Set<String> via, Set<String> about, boolean handled, String operator, String sets, String moves, String gives, String lost, String far) {}

    private static final String SCREENS = "net/minecraft/client/gui/screens/", MENUS = "net/minecraft/world/inventory/";
    /** How far into the mods' code its server's side is followed, and how many methods of it. Near: how close to where the message comes in a setting written, or code that can't be read, counts against it (12 calls down, most of a mod is reached: its config being read ends in the code that writes one). */
    private static final int DEEP = 12, NEAR = 4, MOST = 3000;

    private static final class M { final C in; final String name, desc; final int access; final Set<String> calls = new LinkedHashSet<>(), types = new HashSet<>(); String[] locals;
        M(C in, String name, String desc, int access) { this.in = in; this.name = name; this.desc = desc; this.access = access; }
        boolean takes(String type) { for (Type t : Type.getArgumentTypes(desc)) if (t.getSort() == Type.OBJECT && t.getInternalName().equals(type)) return true; return false; }
        /** One that hears a key or the wheel. */
        boolean pressed() { for (Type t : Type.getArgumentTypes(desc)) if (t.getSort() == Type.OBJECT && t.getInternalName().contains("/client/event/InputEvent")) return true; for (String c : calls) if (c.startsWith("net/minecraft/client/KeyMapping.") && !c.contains(".<init>") || c.startsWith("com/mojang/blaze3d/platform/InputConstants.isKeyDown")) return true; return false; }
        /** One that writes or reads the message's bytes. */
        boolean bytes() { for (Type t : Type.getArgumentTypes(desc)) if (t.getSort() == Type.OBJECT && t.getInternalName().endsWith("ByteBuf")) return true; return false; }
        String at() { return in.name.substring(in.name.lastIndexOf('/') + 1) + "." + name; } }
    private static final class C { String name, sup; String[] ifs; int access; boolean mixin; final Map<String, M> ms = new LinkedHashMap<>(); final List<String[]> lambdas = new ArrayList<>(); } // (lambdas: {the interface, the method that is its body})

    /** The game's, the loader's and the libraries' they ship; every other package is some mod's (org/... is many a mod's). */
    private static final String[] GAME = {"net/minecraft/", "net/neoforged/", "com/mojang/", "java/", "javax/", "jdk/", "sun/", "[", "it/unimi/", "com/google/", "io/netty/", "org/slf4j/", "org/apache/", "org/joml/", "org/lwjgl/", "org/spongepowered/", "org/objectweb/", "org/jetbrains/"};
    static boolean game(String owner) { for (String g : GAME) if (owner.startsWith(g)) return true; return false; }

    private static C parse(byte[] b) {
        C c = new C();
        new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public void visit(int v, int access, String name, String sig, String sup, String[] ifs) { c.name = name; c.sup = sup; c.ifs = ifs == null ? new String[0] : ifs; c.access = access; }
            @Override public org.objectweb.asm.AnnotationVisitor visitAnnotation(String d, boolean seen) { c.mixin |= d.endsWith("/mixin/Mixin;"); return null; }
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] ex) {
                M m = new M(c, name, desc, access); c.ms.put(name + desc, m); boolean init = name.equals("<init>"); if (init) m.locals = new String[(Type.getArgumentsAndReturnSizes(desc) >> 2) + 1];
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override public void visitMethodInsn(int op, String owner, String n, String d, boolean itf) { m.calls.add(owner + "." + n + d); }
                    @Override public void visitInvokeDynamicInsn(String n, String d, Handle h, Object... args) { for (Object o : args) if (o instanceof Handle k && k.getTag() >= Opcodes.H_INVOKEVIRTUAL) { String to = k.getOwner() + "." + k.getName() + k.getDesc(); m.calls.add((k.getTag() == Opcodes.H_NEWINVOKESPECIAL ? "ref:" : "") + to); Type itf = Type.getReturnType(d); if (itf.getSort() == Type.OBJECT) c.lambdas.add(new String[] {itf.getInternalName(), to}); } } // (a lambda's body, or a method named by ::; Message::new is how a codec reads one in, not a send)
                    @Override public void visitTypeInsn(int op, String t) { m.types.add(t); }
                    @Override public void visitFieldInsn(int op, String owner, String n, String d) { if (n.equals("instabuild") && op == Opcodes.GETFIELD) m.calls.add(owner + ".isCreative()Z"); }
                    @Override public void visitLocalVariable(String n, String d, String s, Label a, Label z, int i) { if (init && i < m.locals.length) m.locals[i] = n; }
                };
            }
        }, ClassReader.SKIP_FRAMES);
        return c;
    }

    /** The classes in reach: the mod file's own, all read; another's (a library's base class) read when one is asked for. */
    private static final class World { final Map<String, C> own = new HashMap<>(), other = new HashMap<>(); final Function<String, byte[]> bytes; final Function<String, Collection<String>> kids;
        final Map<String, List<String>> lines = new HashMap<>(); final Map<String, M> finds = new HashMap<>(); final Map<M, Run> runs = new HashMap<>(); final Set<M> no = new HashSet<>(); final Map<String, List<String>> bodies = new HashMap<>();
        private final Map<String, Boolean> mail = new HashMap<>();
        /** Is it one of a mod's messages (its class, or one it extends or implements, says so)? */
        boolean mail(String n) { Boolean had = mail.get(n); if (had != null) return had; mail.put(n, false); C c = game(n) ? null : get(n); boolean is = c != null && c.sup != null && mail(c.sup); if (c != null) for (String i : c.ifs) is |= i.equals("net/minecraft/network/protocol/common/custom/CustomPacketPayload") || mail(i); mail.put(n, is); return is; }
        World(Function<String, byte[]> bytes, Function<String, Collection<String>> kids) { this.bytes = bytes; this.kids = kids; }
        /** Is there ever one of it? A half-made class nobody here finishes (for a mod that isn't loaded) never runs. */
        boolean lives(C c) { return c == null || c.mixin || (c.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_INTERFACE)) != Opcodes.ACC_ABSTRACT || kids.apply(c.name).stream().anyMatch(k -> lives(get(k))); }
        C get(String n) { if (n == null) return null; C c = own.get(n); if (c != null || n.startsWith("java/") || other.containsKey(n)) return c != null ? c : other.get(n);
            byte[] b = bytes.apply(n); C r = b == null ? null : parse(b); other.put(n, r); return r; }
        /** Its class and those it extends, by name, as far as they can be read. */
        List<String> line(String of) { List<String> out = lines.get(of); if (out != null) return out; lines.put(of, out = new ArrayList<>()); String n = of; while (n != null && out.size() < 20) { out.add(n); if (n.startsWith("net/minecraft/client/gui/screens/")) break; C c = get(n); n = c == null ? null : c.sup; } return out; }
        /** The method that runs for a call on that class: its own, or what it inherits, from an interface last. */
        M find(String owner, String sig) { String key = owner + "." + sig; if (finds.containsKey(key)) return finds.get(key); M m = found(owner, sig); finds.put(key, m); return m; }
        private M found(String owner, String sig) { List<String> line = line(owner); for (String n : line) { C c = get(n); M m = c == null ? null : c.ms.get(sig); if (m != null) return m; }
            M bare = null; Deque<String> up = new ArrayDeque<>(); Set<String> been = new HashSet<>(); for (String n : line) { C c = get(n); if (c != null) up.addAll(List.of(c.ifs)); }
            while (!up.isEmpty()) { String i = up.poll(); if (game(i) || !been.add(i)) continue; C k = get(i); if (k == null) continue; M m = k.ms.get(sig); if (m != null) { if ((m.access & Opcodes.ACC_ABSTRACT) == 0) return m; bare = m; } up.addAll(List.of(k.ifs)); }
            return bare; }
    }

    /** A class and the ones it stands inside, from the inside out. */
    private static List<String> nest(String n) { List<String> out = new ArrayList<>(); int from = n.lastIndexOf('/') + 1; for (int i = n.length(); i > from; i = n.lastIndexOf('$', i - 1)) out.add(n.substring(0, i)); return out; }

    /** The menu class of the window a class draws, or a class inside it: null when it's no window's screen. */
    private static String window(World w, String cls) { for (String n : nest(cls)) { String menu = screen(w, n); if (menu != null) return menu; } return null; }
    private static String screen(World w, String cls) {
        List<String> line = w.line(cls); String top = line.get(line.size() - 1);
        if (!top.startsWith(SCREENS + "inventory/") || top.matches(".*/(Abstract)?(Book|Sign|Hanging|CommandBlock|MinecartCommand|Jigsaw|Structure)\\w*Screen")) return null; // (those of the game's own there that show no slots)
        for (String n : line) { C c = w.get(n); if (c == null || n.startsWith(SCREENS)) break;
            for (M m : c.ms.values()) if (m.name.equals("<init>")) for (Type t : Type.getArgumentTypes(m.desc)) if (t.getSort() == Type.OBJECT) { List<String> up = w.line(t.getInternalName()); if (up.stream().anyMatch(x -> x.startsWith(MENUS) && x.endsWith("Menu"))) return t.getInternalName(); } }
        return MENUS + "AbstractContainerMenu";
    }

    /** Reads one mod file: what its code says of each of those messages. own: every class name in the file; bytes: a class's file by its name, null when there is none; kids: the mods' classes that extend or implement one. */
    static Map<String, Told> read(Collection<String> own, Function<String, byte[]> bytes, Function<String, Collection<String>> kids, Collection<String> messages) {
        World w = new World(bytes, kids);
        for (String n : own) { byte[] b = bytes.apply(n); if (b != null) try { C c = parse(b); w.own.put(c.name, c); } catch (RuntimeException e) { /* (a class file ASM can't read: nothing in it is known) */ } }
        Map<String, Set<M>> callers = new HashMap<>(); // by the method that runs, "owner.name+desc"
        for (C c : w.own.values()) {
            for (M m : c.ms.values()) for (String call : m.calls) { int d = call.indexOf('.'); String owner = call.substring(0, d); if (!w.own.containsKey(owner)) continue; String sig = call.substring(d + 1);
                M to = w.find(owner, sig); callers.computeIfAbsent((to == null ? owner : to.in.name) + "." + sig, k -> new LinkedHashSet<>()).add(m); } }
        Map<String, List<String>> bodies = w.bodies; for (C c : w.own.values()) for (String[] l : c.lambdas) bodies.computeIfAbsent(l[0], k -> new ArrayList<>()).add(l[1]);
        for (int round = 0; round < 3; round++) { w.runs.clear(); for (C c : w.own.values()) for (M m : c.ms.values()) if (m.desc.endsWith(")Z")) run(w, m); } w.runs.clear(); // (the mod's own "may he?" that can only say no to him, and those that ask it)
        Map<String, Told> out = new TreeMap<>(); for (String p : messages) if (w.get(p) != null) out.put(p, one(w, callers, p, messages));
        return out;
    }

    /** The message from the server that method is handed, or is a part of: null when there is none. sent: the ones that go the other way. */
    private static String asker(World w, M m, Collection<String> sent) {
        List<String> of = new ArrayList<>(List.of(m.in.name)); for (Type t : Type.getArgumentTypes(m.desc)) if (t.getSort() == Type.OBJECT) of.add(t.getInternalName());
        for (String n : of) if (!sent.contains(n) && w.mail(n) && (w.get(n).access & Opcodes.ACC_ABSTRACT) == 0) return n; return null;
    }

    private static Told one(World w, Map<String, Set<M>> callers, String p, Collection<String> messages) {
        C msg = w.get(p); Map<String, Make> makes = new LinkedHashMap<>(); Set<String> about = new HashSet<>(), via = new HashSet<>(), after = new java.util.TreeSet<>(), windows = new java.util.TreeSet<>(); boolean hand = false, key = false;
        // Who makes one: every call of its constructor that isn't its reading from bytes, followed back to the window or the key it starts from.
        Deque<Object[]> up = new ArrayDeque<>(); Set<M> seen = new HashSet<>();
        for (M init : msg.ms.values()) { if (!init.name.equals("<init>") || init.bytes()) continue;
            for (M by : callers.getOrDefault(p + "." + init.name + init.desc, Set.of())) { if (by.bytes() || by.in == msg && by.name.equals("<init>")) continue;
                List<String> names = new ArrayList<>(); int at = 1; for (Type t : Type.getArgumentTypes(init.desc)) { String n = at < init.locals.length ? init.locals[at] : null; names.add(n == null ? "" : n); at += t.getSize(); }
                makes.putIfAbsent(init.desc, new Make(init.desc, names)); if (seen.add(by)) up.add(new Object[] {by, 0}); } }
        while (!up.isEmpty()) { Object[] o = up.poll(); M m = (M) o[0]; int deep = (Integer) o[1];
            String menu = window(w, m.in.name); if (menu == null) for (String n : nest(m.in.name)) if (w.line(n).stream().anyMatch(x -> x.startsWith(MENUS) && x.endsWith("Menu"))) { menu = n; break; } // (the window's menu itself, on its client's side)
            if (menu != null) { windows.add(menu); continue; }
            String asker = asker(w, m, messages); if (asker != null) { after.add(asker); continue; } // (what the server sent put it up: a player's client gets no further back than that)
            via.addAll(nest(m.in.name)); for (M i : m.in.ms.values()) if (i.name.equals("<init>")) for (Type t : Type.getArgumentTypes(i.desc)) if (t.getSort() == Type.OBJECT && !game(t.getInternalName())) via.add(t.getInternalName());
            key |= m.pressed(); touched(about, m); Set<M> from = callers.getOrDefault(m.in.name + "." + m.name + m.desc, Set.of());
            if (from.isEmpty() && !m.name.equals("<init>")) { from = new LinkedHashSet<>(); for (M i : m.in.ms.values()) if (i.name.equals("<init>")) from.addAll(callers.getOrDefault(m.in.name + "." + i.name + i.desc, Set.of())); } // (a button's own click: whoever puts the button up)
            boolean more = false; if (deep < DEEP) for (M f : from) if (f.in != msg || !f.bytes()) { more = true; if (seen.add(f)) up.add(new Object[] {f, deep + 1}); }
            if (!more) hand = true; }
        // What its server does with one: from every method that is handed the message, and the message's own that take somebody.
        Deque<Object[]> down = new ArrayDeque<>(); Set<M> met = new HashSet<>(); List<String> line = w.line(p);
        for (C c : w.own.values()) for (M m : c.ms.values()) if (m.takes(p) && !m.bytes() && window(w, c.name) == null && met.add(m)) down.add(new Object[] {m, 0});
        for (String n : line) { C c = w.get(n); if (c == null || game(n)) break; for (M m : c.ms.values()) if (!m.name.startsWith("<") && !m.name.equals("equals") && Type.getArgumentTypes(m.desc).length > 0 && !m.bytes() && (m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT)) == 0 && met.add(m)) down.add(new Object[] {m, 0}); }
        boolean handled = !down.isEmpty(); String operator = "", sets = "", moves = "", gives = "", lost = "", far = "", held = "", price = ""; boolean had = false, opens = false;
        while (!down.isEmpty()) { Object[] o = down.poll(); M m = (M) o[0]; int deep = (Integer) o[1]; if (deep <= 2) touched(about, m);
            if (met.size() > MOST) { if (lost.isEmpty()) lost = "more than " + MOST + " methods"; break; }
            Run run = run(w, m); if (deep <= NEAR && operator.isEmpty() && run != null && !run.asked.isEmpty() && !run.did && !m.desc.endsWith(")Z")) operator = run.asked + " in " + m.at();
            for (String raw : run == null ? m.calls : run.calls) { String call = raw.startsWith("ref:") ? raw.substring(4) : raw; int d = call.indexOf('.'); String owner = call.substring(0, d), sig = call.substring(d + 1), n = sig.substring(0, sig.indexOf('('));
                if (sets.isEmpty() && deep <= NEAR && sets(owner, n)) sets = n + " in " + m.at();
                if (moves.isEmpty() && moves(n) && w.line(owner).stream().anyMatch(x -> x.startsWith("net/minecraft/world/entity/") || x.startsWith("net/minecraft/server/"))) moves = n + " in " + m.at();
                if (gives(owner, n)) { if (n.equals("setCarried")) held = n + " in " + m.at(); else if (takes(w, m, n)) price = "-" + n + " in " + m.at(); else if (gives.isEmpty()) gives = n + " in " + m.at(); } had |= n.equals("getCarried"); opens |= n.equals("openMenu") || n.equals("doCloseContainer") || n.equals("closeContainer");
                if (game(owner) || n.equals("<clinit>")) continue;
                M to = w.find(line.contains(owner) ? p : owner, sig);
                if (to == null) { if (lost.isEmpty() && deep <= NEAR && does(n) && w.line(owner).stream().noneMatch(x -> game(x) && !x.equals("java/lang/Object"))) lost = owner.substring(owner.lastIndexOf('/') + 1) + "." + n + " from " + m.at(); continue; } // (what it inherits from the game is the game's own)
                if (game(to.in.name)) continue;
                if (deep >= DEEP) continue;
                if ((to.access & Opcodes.ACC_ABSTRACT) == 0) { if (met.add(to)) down.add(new Object[] {to, deep + 1}); continue; }
                boolean any = false, own = false; Deque<String> kids = new ArrayDeque<>(w.kids.apply(to.in.name)); Set<String> been = new HashSet<>(); // (one of several does it: each that may)
                while (!kids.isEmpty()) { String k = kids.poll(); if (!been.add(k)) continue; C kc = w.get(k); M x = kc == null || !w.lives(kc) ? null : w.find(k, sig); /* (or what it inherits: from a class that itself knows nothing of that interface) */ if (x != null && (x.access & Opcodes.ACC_ABSTRACT) == 0) { any = true; own |= x.in == kc; if (!game(x.in.name) && met.add(x)) down.add(new Object[] {x, deep + 1}); } kids.addAll(w.kids.apply(k)); }
                for (String body : w.bodies.getOrDefault(to.in.name, List.of())) { any = own = true; int at = body.indexOf('.'); M x = w.find(body.substring(0, at), body.substring(at + 1)); if (x != null && !game(x.in.name) && (x.access & Opcodes.ACC_ABSTRACT) == 0 && met.add(x)) down.add(new Object[] {x, deep + 1}); }
                if (!own && !to.in.mixin && deep <= NEAR && does(n)) if (any) far = far.isEmpty() ? to.at() + ", done by a class that isn't one of those" : far; else if (lost.isEmpty()) lost = to.at() + ", which nothing here says how it's done"; } }
        if (gives.isEmpty() && !(had && opens)) gives = held; // (one window for another with what the cursor held put back on it, a tab of the inventory a mod adds: no gift)
        if (gives.isEmpty()) gives = price; // ("-" before it: his own press pays that, ClientEcho.barred)
        return new Told(List.copyOf(makes.values()), hand, key, windows, after, via, about, handled, operator, sets, moves, gives, lost, far);
    }

    /** One method as it runs for a survival player who is no operator, every such question answered no. asked: the question it puts ("" for none); did: it still does something after that no; yes: it can still answer yes itself. */
    private static final class Run { final Set<String> calls = new LinkedHashSet<>(); String asked = ""; boolean did, yes; }
    private static MethodNode node(World w, M m) {
        byte[] b = w.bytes.apply(m.in.name); if (b == null) return null; ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
        return cn.methods.stream().filter(x -> x.name.equals(m.name) && x.desc.equals(m.desc) && x.instructions.size() > 0).findFirst().orElse(null);
    }
    /** Levels taken as a price: each time that's called in there its number is turned round right before, with no other way to the call. */
    private static boolean takes(World w, M m, String n) {
        MethodNode mn = n.startsWith("giveExperience") ? node(w, m) : null; if (mn == null) return false; boolean any = false;
        for (AbstractInsnNode x : mn.instructions) { if (x instanceof InvokeDynamicInsnNode d && java.util.Arrays.stream(d.bsmArgs).anyMatch(a -> a instanceof Handle h && h.getName().equals(n))) return false; if (!(x instanceof MethodInsnNode k) || !k.name.equals(n)) continue; if (x.getPrevious() == null || x.getPrevious().getOpcode() != Opcodes.INEG) return false; any = true; }
        return any;
    }
    /** null: nothing is asked in it, so all of it runs. */
    private static Run run(World w, M m) {
        if (w.runs.containsKey(m)) return w.runs.get(m);
        w.runs.put(m, null); // (one that calls itself)
        boolean asks = false; for (String c : m.calls) { int d = c.indexOf('.'); if (saysNo(w, c.substring(0, d), c.substring(d + 1))) { asks = true; break; } }
        if (!asks) return null;
        MethodNode mn = node(w, m); if (mn == null) return null;
        Run r = new Run(); boolean bool = m.desc.endsWith(")Z"); Set<String> seen = new HashSet<>(); Deque<long[]> todo = new ArrayDeque<>(); // {instruction, what's on top is a no, a no was said, locals that hold a no}
        todo.add(new long[] {0, 0, 0, 0}); for (var t : mn.tryCatchBlocks) todo.add(new long[] {mn.instructions.indexOf(t.handler), 0, 0, 0});
        while (!todo.isEmpty() && seen.size() < 40_000) { long[] s = todo.poll(); int i = (int) s[0]; if (i >= mn.instructions.size() || !seen.add(i + " " + s[1] + " " + s[2] + " " + s[3])) continue;
            AbstractInsnNode x = mn.instructions.get(i); int op = x.getOpcode(); long top = 0, said = s[2], held = s[3]; boolean on = true;
            if (op < 0) top = s[1];
            else if (x instanceof MethodInsnNode k) { boolean q = saysNo(w, k.owner, k.name + k.desc);
                if (q) { if (r.asked.isEmpty()) r.asked = k.name; top = 1; said = 1; } else { r.calls.add(k.owner + "." + k.name + k.desc); if (said == 1 && does(k.name)) r.did = true; if (k.name.equals("booleanValue")) top = s[1]; } }
            else if (x instanceof InvokeDynamicInsnNode k) { for (Object a : k.bsmArgs) if (a instanceof Handle h && h.getTag() >= Opcodes.H_INVOKEVIRTUAL) { r.calls.add((h.getTag() == Opcodes.H_NEWINVOKESPECIAL ? "ref:" : "") + h.getOwner() + "." + h.getName() + h.getDesc()); if (said == 1 && !game(h.getOwner())) r.did = true; } }
            else if (x instanceof FieldInsnNode f && op == Opcodes.GETFIELD && f.name.equals("instabuild")) { if (r.asked.isEmpty()) r.asked = "creative"; top = 1; said = 1; }
            else if (op == Opcodes.PUTFIELD || op == Opcodes.PUTSTATIC) { if (said == 1) r.did = true; }
            else if (op == Opcodes.ICONST_0) top = 1;
            else if (op == Opcodes.CHECKCAST) top = s[1];
            else if (x instanceof VarInsnNode v && v.var < 64) { if (op == Opcodes.ISTORE) held = s[1] == 1 ? held | 1L << v.var : held & ~(1L << v.var); else if (op == Opcodes.ILOAD) top = held >> v.var & 1; }
            else if (x instanceof JumpInsnNode j) { int to = mn.instructions.indexOf(j.label); if (op == Opcodes.GOTO) { todo.add(new long[] {to, s[1], said, held}); on = false; }
                else if (s[1] == 1 && op == Opcodes.IFEQ) { todo.add(new long[] {to, 0, said, held}); on = false; } else if (!(s[1] == 1 && op == Opcodes.IFNE)) todo.add(new long[] {to, 0, said, held}); }
            else if (x instanceof LookupSwitchInsnNode l) { on = false; todo.add(new long[] {mn.instructions.indexOf(l.dflt), 0, said, held}); for (LabelNode n : l.labels) todo.add(new long[] {mn.instructions.indexOf(n), 0, said, held}); }
            else if (x instanceof TableSwitchInsnNode l) { on = false; todo.add(new long[] {mn.instructions.indexOf(l.dflt), 0, said, held}); for (LabelNode n : l.labels) todo.add(new long[] {mn.instructions.indexOf(n), 0, said, held}); }
            else if (op >= Opcodes.IRETURN && op <= Opcodes.RETURN || op == Opcodes.ATHROW) { on = false; if (op == Opcodes.IRETURN && s[1] != 1) r.yes = true; }
            if (on) todo.add(new long[] {i + 1, top, said, held}); }
        if (bool && !r.asked.isEmpty() && !r.yes) w.no.add(m);
        w.runs.put(m, r); return r;
    }
    /** A call that does something, not one that reads, words or tells. */
    private static boolean does(String n) { return !n.startsWith("<") && !n.matches("(?i)(get|is|has|can|send|display|translat|literal|with|append|info|warn|debug|error|trace|log|reply|player|sender|level|value|of|name|id|type|equals|hash|empty|format|to[A-Z]|test|find|contains|size|stream|filter|map|server|closeContainer|ordinal|iterator|copy|create|new|as[A-Z]|should|supports|accepts|matches|may[A-Z]|allow|check|compare|read).*"); }
    private static void touched(Set<String> about, M m) { about.addAll(nest(m.in.name)); for (String t : m.types) if (!game(t)) about.add(t); for (String c : m.calls) { String o = c.replace("ref:", ""); o = o.substring(0, o.indexOf('.')); if (!game(o)) about.add(o); } }

    /** The questions that get a no: the game's own, a permission somebody would have to have granted him, and the mod's own that come down to those. */
    private static boolean saysNo(World w, String owner, String sig) {
        if (asks(owner, sig)) return true; if (game(owner)) return owner.startsWith("net/neoforged/neoforge/server/permission/") && sig.startsWith("getPermission(");
        M m = sig.endsWith(")Z") || !w.no.isEmpty() ? w.find(owner, sig) : null; if (m != null && w.no.contains(m)) return true;
        return sig.endsWith(")Z") && sig.substring(0, sig.indexOf('(')).toLowerCase(java.util.Locale.ROOT).contains("permission") && (m == null || (m.access & Opcodes.ACC_ABSTRACT) != 0);
    }
    /** The questions only an operator, or a player in creative, gets a yes to. */
    private static boolean asks(String owner, String sig) {
        if (!owner.startsWith("net/minecraft/")) return false; String n = sig.substring(0, sig.indexOf('('));
        return switch (n) { case "hasPermissions", "hasPermission", "isOp", "canUseGameMasterBlocks", "isCreative" -> true; default -> false; };
    }
    /** Writes a setting of the server's or the world's, or runs a command. */
    private static boolean sets(String owner, String n) {
        return switch (n) {
            case "performPrefixedCommand", "performCommand", "setGameMode", "setDifficulty", "setDefaultGameType", "setDayTime", "setWeatherParameters", "setDefaultSpawnPos" -> owner.startsWith("net/minecraft/");
            case "set", "save", "correct" -> owner.contains("ModConfigSpec") || owner.contains("neoforged/fml/config/") || owner.contains("GameRules$");
            default -> false; };
    }
    /** Puts somebody somewhere (asked of an entity, or a player's connection). */
    private static boolean moves(String n) {
        return switch (n) { case "teleportTo", "teleportToWithTicket", "randomTeleport", "changeDimension", "teleportRelative", "absMoveTo", "moveTo", "dismountTo", "teleport" -> true; default -> false; };
    }
    /** Puts a thing in somebody's pack or hand, or on the ground. */
    private static boolean gives(String owner, String n) {
        return switch (n) {
            case "add", "placeItemBackInInventory", "setItem", "setPickedItem" -> owner.equals("net/minecraft/world/entity/player/Inventory");
            case "addItem", "setItemInHand", "setItemSlot", "giveExperiencePoints", "giveExperienceLevels", "drop" -> owner.startsWith("net/minecraft/world/entity/player/") || owner.startsWith("net/minecraft/server/level/ServerPlayer") || owner.equals("net/minecraft/world/entity/LivingEntity");
            case "giveItemToPlayer" -> true; case "setCarried" -> owner.startsWith(MENUS); default -> false; };
    }
}
