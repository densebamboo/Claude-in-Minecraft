package com.claudemod.director;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Frame;
import org.objectweb.asm.tree.analysis.Interpreter;
import org.objectweb.asm.tree.analysis.Value;
import org.objectweb.asm.util.Printer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.EntityBlock;

/**
 * A mod's own code, or the game's, for him to read: a thing's classes, a class or one method, written out from its class file as near to Java as that gives it.
 * (Coop world 12-24: "does pineapple need water to grow?", which the mod's code says plainly, and he could only guess. The user: "he should be able to read the mod's own code. that's a skill he should have".)
 */
public final class Code {
    /** About as many letters as one answer holds; what's over is named, and he asks for it. */
    private static final int MOST = 7000;
    private Code() {}

    public static String of(ServerLevel level, String asked) {
        ClientEcho.index(); String n = asked.trim().replace('/', '.').replace('#', '.').replaceAll("\\(.*\\)$|\\.java$|\\.class$", ""), what = n; List<String> in = new ArrayList<>(); String method = null;
        if (n.matches(".*[A-Z].*")) { in = named(n); int dot = n.lastIndexOf('.'); if (in.isEmpty() && dot > 0) { in = named(n.substring(0, dot)); method = n.substring(dot + 1); } }
        if (in.size() > 1) return "Several classes go by that name: " + in.stream().limit(12).map(c -> c.replace('/', '.')).collect(java.util.stream.Collectors.joining(", ")) + ". Ask for one by its whole name.";
        if (in.isEmpty()) { method = null; for (Class<?> c : classes(level, n.toLowerCase(java.util.Locale.ROOT).replace(' ', '_'))) for (Class<?> k = c; k != null; k = k.getSuperclass()) { String i = Type.getInternalName(k); if (k != c && ClientCode.game(i)) break; if (!in.contains(i)) in.add(i); } }
        if (in.isEmpty()) return "failed: no item, block, mob or class here is called \"" + asked + "\"."; if (in.get(0).startsWith("com/claudemod/")) return "failed: that's your own body's code, not the game's or a mod's.";
        StringBuilder out = new StringBuilder(); List<String> left = new ArrayList<>(); Set<String> tags = new LinkedHashSet<>(); boolean any = false;
        for (String cls : in) {
            byte[] b = ClientEcho.bytes(cls); if (b == null) continue; ClassNode c = new ClassNode(); try { new ClassReader(b).accept(c, ClassReader.SKIP_FRAMES); } catch (RuntimeException e) { continue; } // (written for a newer Java than the reader's)
            out.append(out.isEmpty() ? "" : "\n").append("class ").append(c.name.replace('/', '.')).append(" extends ").append(simple(c.superName)).append(c.interfaces.isEmpty() ? "" : " implements " + String.join(", ", c.interfaces.stream().map(Code::simple).toList())).append('\n');
            if (method == null) for (FieldNode f : c.fields) if (out.length() < MOST / 3 && (f.access & Opcodes.ACC_SYNTHETIC) == 0) out.append(simple(Type.getType(f.desc))).append(' ').append(f.name).append(f.value == null ? "" : " = " + word(f.value)).append(";\n");
            for (MethodNode m : c.methods) {
                if ((m.access & Opcodes.ACC_BRIDGE) != 0 || method != null && !m.name.equalsIgnoreCase(method) && !m.name.toLowerCase(java.util.Locale.ROOT).startsWith("lambda$" + method.toLowerCase(java.util.Locale.ROOT) + "$")) continue;
                any = true; if (out.length() > MOST) { left.add(simple(c.name) + "." + m.name); continue; }
                Words w = new Words(m); String s = w.write(c.name); if (method == null && out.length() + s.length() > MOST) { left.add(simple(c.name) + "." + m.name); continue; }
                out.append(s.length() > 2 * MOST ? s.substring(0, 2 * MOST) + "\n(cut here: it's " + s.length() + " letters long)\n" : s); tags.addAll(w.tags);
            }
        }
        if (method != null && !any) return "failed: " + simple(in.get(0)) + " has no method of its own called " + method + "; ask \"code of " + simple(in.get(0)) + "\" for those it has, and whose it extends.";
        for (String t : tags) out.append(tag(level, t));
        for (String m : ClientEcho.mods(in.get(0))) out.append(Modpack.set(m));
        if (!left.isEmpty()) out.append("Left out for length: ").append(String.join(", ", new LinkedHashSet<>(left).stream().limit(60).toList())).append(". Any of them: \"code of ").append(left.get(0)).append("\".\n");
        com.claudemod.ClaudeMod.LOGGER.info("[Claude hands] code of {}: {}, {} letters, {} left out (Code.of)", what, in, out.length(), left.size());
        return out.toString();
    }

    /** The classes of that name: the whole of it, or its last part. */
    private static List<String> named(String n) { String k = n.replace('.', '/'); if (ClientEcho.home(k)) return new ArrayList<>(List.of(k)); String end = n.replace('.', '$'); return new ArrayList<>(ClientEcho.homes().filter(c -> simple(c).replace('.', '$').equalsIgnoreCase(end) || c.substring(c.lastIndexOf('/') + 1).equalsIgnoreCase(end)).sorted().toList()); }

    /** What the thing of that name is made of. */
    private static List<Class<?>> classes(ServerLevel level, String k) {
        var item = Knowledge.item(k); var block = Knowledge.block(k); var mob = Knowledge.entity(k); List<Class<?>> out = new ArrayList<>(); if (block == null && item instanceof BlockItem b) block = b.getBlock();
        try { if (block != null) { out.add(block.getClass()); if (block instanceof EntityBlock e && e.newBlockEntity(BlockPos.ZERO, block.defaultBlockState()) instanceof Object be) out.add(be.getClass()); }
            if (item != null && !(block != null && ClientCode.game(Type.getInternalName(item.getClass())))) out.add(item.getClass());
            if (mob != null && mob.create(level) instanceof Object e) out.add(e.getClass()); } catch (RuntimeException | LinkageError e) { com.claudemod.ClaudeMod.LOGGER.info("[Claude hands] code of {}: {} (Code.classes)", k, e.toString()); } // (a mod's that wants a real place: what's found so far stands)
        return out;
    }

    /** What is in a tag its code asks for: "TagGen.GROW: #mod:grows_on = sand, red_sand". */
    private static String tag(ServerLevel level, String at) {
        int dot = at.lastIndexOf('.'); try { var f = Class.forName(at.substring(0, dot).replace('/', '.'), true, Code.class.getClassLoader()).getDeclaredField(at.substring(dot + 1)); f.setAccessible(true); return f.get(null) instanceof TagKey<?> t ? simple(at.substring(0, dot)) + at.substring(dot) + ": #" + t.location() + " = " + members(level, t) + "\n" : ""; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return ""; } // (a class only a client has)
    }
    private static <T> String members(ServerLevel level, TagKey<T> t) { var in = level.registryAccess().registry(t.registry()).flatMap(r -> r.getTag(t)).map(s -> s.stream().map(h -> h.unwrapKey().map(k -> Knowledge.id(k.location())).orElse("?")).toList()).orElse(List.of()); return in.isEmpty() ? "nothing" : String.join(", ", in.subList(0, Math.min(40, in.size()))) + (in.size() > 40 ? " and " + (in.size() - 40) + " more" : ""); }

    private static String simple(String internal) { return internal == null ? "nothing" : internal.substring(internal.lastIndexOf('/') + 1).replace('$', '.'); }
    private static String simple(Type t) { return t.getSort() == Type.ARRAY ? simple(t.getElementType()) + "[]".repeat(t.getDimensions()) : t.getSort() == Type.OBJECT ? simple(t.getInternalName()) : t.getClassName(); }
    private static String word(Object v) { return v instanceof String s ? "\"" + (s.length() > 120 ? s.substring(0, 120) + "..." : s).replace("\n", "\\n") + "\"" : v instanceof Type t ? simple(t) + ".class" : String.valueOf(v); }

    /** A value by the words that made it. Not a record: a `new X` gets its arguments when its maker is called, after it was laid down. */
    private static final class Word implements Value {
        String s; final int size; final boolean bool;
        Word(String s, int size, boolean bool) { this.s = s.length() > 400 ? s.substring(0, 400) + "..." : s; this.size = size; this.bool = bool; }
        Word(String s, int size) { this(s, size, false); }
        @Override public int getSize() { return size; }
        @Override public boolean equals(Object o) { return o instanceof Word w && w.s.equals(s) && w.size == size; }
        @Override public int hashCode() { return s.hashCode(); }
    }

    /** One method, each value on its stack kept as words, then its steps written down one to a line. */
    private static final class Words extends Interpreter<Word> {
        final MethodNode m; final Set<String> tags = new LinkedHashSet<>(); private final Map<AbstractInsnNode, Word> made = new HashMap<>(); private final Map<LabelNode, String> marks = new HashMap<>();
        Words(MethodNode m) { super(Opcodes.ASM9); this.m = m; }

        String var(int local, int at) { if (m.localVariables != null) for (LocalVariableNode v : m.localVariables) if (v.index == local && m.instructions.indexOf(v.start) <= at + 2 && m.instructions.indexOf(v.end) > at) return v.name; return "v" + local; }
        private int at(AbstractInsnNode i) { return m.instructions.indexOf(i); }

        @Override public Word newValue(Type t) { return t == null ? new Word("", 1) : t == Type.VOID_TYPE ? null : new Word("it", t.getSize(), t == Type.BOOLEAN_TYPE); }
        @Override public Word newParameterValue(boolean own, int local, Type t) { return new Word(own && local == 0 ? "this" : var(local, 0), t.getSize(), t == Type.BOOLEAN_TYPE); }
        @Override public Word newExceptionValue(TryCatchBlockNode b, Frame<Word> f, Type t) { return new Word("the " + simple(t), 1); }
        @Override public Word newOperation(AbstractInsnNode i) {
            int o = i.getOpcode(); if (o == Opcodes.ACONST_NULL) return new Word("null", 1); if (o <= Opcodes.ICONST_5) return new Word("" + (o - Opcodes.ICONST_0), 1); if (o <= Opcodes.LCONST_1) return new Word((o - Opcodes.LCONST_0) + "L", 2);
            if (o <= Opcodes.FCONST_2) return new Word((o - Opcodes.FCONST_0) + "f", 1); if (o <= Opcodes.DCONST_1) return new Word((o - Opcodes.DCONST_0) + ".0", 2); if (i instanceof IntInsnNode n) return new Word("" + n.operand, 1);
            if (i instanceof LdcInsnNode l) return new Word(word(l.cst), l.cst instanceof Long || l.cst instanceof Double ? 2 : 1);
            if (i instanceof FieldInsnNode f) { if (f.desc.equals("Lnet/minecraft/tags/TagKey;")) tags.add(f.owner + "." + f.name); return field(simple(f.owner), f); }
            return made.computeIfAbsent(i, k -> new Word("new " + simple(((TypeInsnNode) i).desc), 1)); // (the same one on every pass, or its arguments would be new words each time)
        }
        private static Word field(String of, FieldInsnNode f) { Type t = Type.getType(f.desc); return new Word(of.equals("this") ? f.name : of + "." + f.name, t.getSize(), t == Type.BOOLEAN_TYPE); }
        @Override public Word copyOperation(AbstractInsnNode i, Word v) { return i instanceof VarInsnNode n && i.getOpcode() >= Opcodes.ISTORE ? new Word(var(n.var, at(i)), v.size, v.bool) : v; }
        @Override public Word unaryOperation(AbstractInsnNode i, Word v) {
            int o = i.getOpcode(); if (o >= Opcodes.INEG && o <= Opcodes.DNEG) return new Word("-" + v.s, v.size); if (i instanceof FieldInsnNode f) return o == Opcodes.GETFIELD ? field(v.s, f) : null;
            return switch (o) { case Opcodes.INSTANCEOF -> new Word("(" + v.s + " instanceof " + simple(Type.getObjectType(((TypeInsnNode) i).desc)) + ")", 1, true); case Opcodes.ARRAYLENGTH -> new Word(v.s + ".length", 1);
                case Opcodes.NEWARRAY -> new Word("new " + Printer.TYPES[((IntInsnNode) i).operand].substring(2).toLowerCase(java.util.Locale.ROOT) + "[" + v.s + "]", 1); case Opcodes.ANEWARRAY -> new Word("new " + simple(Type.getObjectType(((TypeInsnNode) i).desc)) + "[" + v.s + "]", 1);
                case Opcodes.I2L, Opcodes.I2D, Opcodes.F2L, Opcodes.F2D, Opcodes.L2D, Opcodes.D2L -> new Word(v.s, 2); case Opcodes.L2I, Opcodes.F2I, Opcodes.D2I, Opcodes.I2B, Opcodes.I2C, Opcodes.I2S -> new Word("(int) " + v.s, 1); case Opcodes.I2F, Opcodes.L2F, Opcodes.D2F -> new Word(v.s, 1); default -> v; };
        }
        private static final String[] SIGNS = {"+", "-", "*", "/", "%"}, BITS = {"<<", ">>", ">>>", "&", "|", "^"}, IFS = {"==", "!=", "<", ">=", ">", "<="};
        @Override public Word binaryOperation(AbstractInsnNode i, Word a, Word b) {
            int o = i.getOpcode(); if (o <= Opcodes.SALOAD) return new Word(a.s + "[" + b.s + "]", o == Opcodes.LALOAD || o == Opcodes.DALOAD ? 2 : 1);
            if (o <= Opcodes.DREM) return new Word("(" + a.s + " " + SIGNS[(o - Opcodes.IADD) / 4] + " " + b.s + ")", a.size); if (o >= Opcodes.ISHL && o <= Opcodes.LXOR) return new Word("(" + a.s + " " + BITS[(o - Opcodes.ISHL) / 2] + " " + b.s + ")", a.size);
            return o >= Opcodes.LCMP && o <= Opcodes.DCMPG ? new Word(a.s + " compared with " + b.s, 1) : null;
        }
        @Override public Word ternaryOperation(AbstractInsnNode i, Word a, Word b, Word c) { return null; }
        @Override public Word naryOperation(AbstractInsnNode i, List<? extends Word> v) {
            if (i instanceof MultiANewArrayInsnNode n) return new Word("new " + simple(Type.getType(n.desc)), 1);
            String desc = i instanceof MethodInsnNode n ? n.desc : ((InvokeDynamicInsnNode) i).desc; Type back = Type.getReturnType(desc); return new Word(call(i, v), Math.max(1, back.getSize()), back == Type.BOOLEAN_TYPE);
        }
        @Override public void returnOperation(AbstractInsnNode i, Word v, Word want) {}
        /** Two ways meet with different values: either (a ? 1 : 0). */
        @Override public Word merge(Word a, Word b) { return a.equals(b) || a.s.isEmpty() ? a : b.s.isEmpty() || a.size != b.size ? new Word("", 1) : a.s.contains(b.s) || a.s.length() > 160 ? a : b.s.startsWith("either(") && b.s.contains(a.s) ? b : new Word("either(" + (a.s.startsWith("either(") ? a.s.substring(7, a.s.length() - 1) : a.s) + " | " + b.s + ")", a.size, a.bool); }

        private static String join(List<? extends Word> v, int from) { return "(" + String.join(", ", v.subList(from, v.size()).stream().map(w -> w.s).toList()) + ")"; }
        private String call(AbstractInsnNode i, List<? extends Word> v) {
            if (i instanceof InvokeDynamicInsnNode d) { if (d.name.startsWith("makeConcat") && d.bsmArgs.length > 0 && d.bsmArgs[0] instanceof String r) { StringBuilder b = new StringBuilder("\""); int k = 0; for (char c : r.toCharArray()) if (c == '\u0001' && k < v.size()) b.append("\" + ").append(v.get(k++).s).append(" + \""); else b.append(c); return b.append('"').toString(); }
                return d.bsmArgs.length > 1 && d.bsmArgs[1] instanceof Handle h ? h.getName().startsWith("lambda$") ? h.getName() + (v.isEmpty() ? "" : " with " + join(v, 0)) : simple(h.getOwner()) + "::" + h.getName() : d.name + join(v, 0); }
            MethodInsnNode n = (MethodInsnNode) i; if (n.getOpcode() == Opcodes.INVOKESTATIC) return simple(n.owner) + "." + n.name + join(v, 0); Word on = v.get(0);
            if (n.name.equals("<init>")) { if (!on.s.startsWith("new ")) return "super" + join(v, 1); if (!on.s.endsWith(")")) on.s = on.s + join(v, 1); return on.s; }
            return (n.getOpcode() == Opcodes.INVOKESPECIAL && on.s.equals("this") ? "super." : on.s.equals("this") ? "" : on.s + ".") + n.name + join(v, 1);
        }

        private String to(LabelNode l) { return marks.get(l); }
        private Frame<Word>[] all;
        /** Which of the values that meet there this way brings: (a ? 1 : 0) is two ways, and "either(1 | 0)" alone doesn't say which is which. */
        private static String leaves(Frame<Word> f, Frame<Word> there, String before, String after) { return there == null || f.getStackSize() == 0 || there.getStackSize() != f.getStackSize() || top(there, 0).equals(top(f, 0)) || !top(there, 0).startsWith("either(") ? "" : before + "leaves " + top(f, 0) + after; }
        String write(String cls) {
            Type[] args = Type.getArgumentTypes(m.desc); List<String> head = new ArrayList<>(); int local = (m.access & Opcodes.ACC_STATIC) != 0 ? 0 : 1; for (Type t : args) { head.add(simple(t) + " " + var(local, 0)); local += t.getSize(); }
            StringBuilder b = new StringBuilder("\n").append(m.name.startsWith("<") ? m.name.equals("<init>") ? "made" : "at the start" : simple(Type.getReturnType(m.desc)) + " " + m.name).append("(").append(String.join(", ", head)).append(")\n"); if (m.instructions.size() == 0) return b.toString();
            Set<LabelNode> to = new java.util.HashSet<>(); for (AbstractInsnNode i : m.instructions) { if (i instanceof JumpInsnNode j) to.add(j.label); if (i instanceof TableSwitchInsnNode s) { to.addAll(s.labels); to.add(s.dflt); } if (i instanceof LookupSwitchInsnNode s) { to.addAll(s.labels); to.add(s.dflt); } }
            Map<LabelNode, String> caught = new HashMap<>(); for (TryCatchBlockNode t : m.tryCatchBlocks) { caught.put(t.handler, t.type == null ? "whatever goes wrong" : simple(t.type)); to.add(t.handler); } for (AbstractInsnNode i : m.instructions) if (i instanceof LabelNode l && to.contains(l)) marks.put(l, "L" + (marks.size() + 1));
            Frame<Word>[] f; try { all = f = new Analyzer<>(this).analyze(cls, m); } catch (AnalyzerException | RuntimeException e) { return b.append("  (can't be written out: ").append(e.getMessage()).append(")\n").toString(); }
            for (AbstractInsnNode i : m.instructions) { if (i instanceof LabelNode l && marks.containsKey(l)) { AbstractInsnNode p = i.getPrevious(); while (p != null && p.getOpcode() < 0) p = p.getPrevious(); int o = p == null ? Opcodes.RETURN : p.getOpcode(); // (what falls through to here leaves its own value too)
                    if (f[at(i)] != null && o != Opcodes.GOTO && (o < Opcodes.TABLESWITCH || o > Opcodes.RETURN) && o != Opcodes.ATHROW && f[at(p)] != null) try { Frame<Word> now = new Frame<>(f[at(p)]); now.execute(p, this); b.append(leaves(now, f[at(i)], "  ", "\n")); } catch (AnalyzerException e) { /* (it was written once already) */ }
                    b.append(to(l)).append(caught.containsKey(l) ? ": (after " + caught.get(l) + ")\n" : ":\n"); continue; } Frame<Word> at = f[at(i)]; if (at == null || i.getOpcode() < 0) continue; String s = step(i, at); if (s != null) b.append("  ").append(s).append('\n'); }
            return b.toString();
        }
        private static String top(Frame<Word> f, int k) { return f.getStack(f.getStackSize() - 1 - k).s; }
        /** What that step does, for one that does something; null for one that only lays a value down for the next. */
        private String step(AbstractInsnNode i, Frame<Word> f) {
            int o = i.getOpcode(); if (i instanceof VarInsnNode v) return o >= Opcodes.ISTORE && o <= Opcodes.ASTORE ? var(v.var, at(i)) + " = " + top(f, 0) : null; if (i instanceof IincInsnNode n) return var(n.var, at(i)) + " += " + n.incr;
            if (i instanceof FieldInsnNode n) return o == Opcodes.PUTFIELD ? field(top(f, 1), n).s + " = " + top(f, 0) : o == Opcodes.PUTSTATIC ? simple(n.owner) + "." + n.name + " = " + top(f, 0) : null;
            if (i instanceof JumpInsnNode j) { if (o == Opcodes.GOTO) return leaves(f, all[at(j.label)], "", ", ") + "goto " + to(j.label); Word v = f.getStack(f.getStackSize() - 1);
                String when = o == Opcodes.IFNULL ? v.s + " == null" : o == Opcodes.IFNONNULL ? v.s + " != null" : o <= Opcodes.IFLE ? v.bool && o <= Opcodes.IFNE ? (o == Opcodes.IFEQ ? "not " : "") + v.s : v.s + " " + IFS[o - Opcodes.IFEQ] + " 0" : top(f, 1) + " " + IFS[o >= Opcodes.IF_ACMPEQ ? o - Opcodes.IF_ACMPEQ : o - Opcodes.IF_ICMPEQ] + " " + v.s; return "if " + when + " goto " + to(j.label); }
            if (i instanceof TableSwitchInsnNode s) { StringBuilder b = new StringBuilder("switch " + top(f, 0) + ":"); for (int k = 0; k < s.labels.size(); k++) b.append(' ').append(s.min + k).append(" ").append(to(s.labels.get(k))).append(','); return b.append(" else ").append(to(s.dflt)).toString(); }
            if (i instanceof LookupSwitchInsnNode s) { StringBuilder b = new StringBuilder("switch " + top(f, 0) + ":"); for (int k = 0; k < s.labels.size(); k++) b.append(' ').append(s.keys.get(k)).append(" ").append(to(s.labels.get(k))).append(','); return b.append(" else ").append(to(s.dflt)).toString(); }
            if (i instanceof MethodInsnNode n) { if (Type.getReturnType(n.desc) != Type.VOID_TYPE) return null; int many = Type.getArgumentTypes(n.desc).length + (o == Opcodes.INVOKESTATIC ? 0 : 1); List<Word> v = new ArrayList<>(); for (int k = many - 1; k >= 0; k--) v.add(f.getStack(f.getStackSize() - 1 - k)); return n.name.equals("<init>") && v.get(0).s.startsWith("new ") ? null : call(i, v); }
            if (o >= Opcodes.IASTORE && o <= Opcodes.SASTORE) return top(f, 2) + "[" + top(f, 1) + "] = " + top(f, 0); if (o == Opcodes.POP || o == Opcodes.POP2) return top(f, 0).endsWith(")") ? top(f, 0) : null; if (o == Opcodes.RETURN) return "return"; if (o >= Opcodes.IRETURN && o <= Opcodes.ARETURN) return "return " + top(f, 0); return o == Opcodes.ATHROW ? "throw " + top(f, 0) : null;
        }
    }
}
