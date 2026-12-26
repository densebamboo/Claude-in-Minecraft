package com.claudemod.body;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/**
 * A mod's code runs twice for a player, in their own game and on the server, but for what it keeps behind "not on the client": that the server does alone, and their game hears of it by a packet or never.
 * He has the server only, so which of the two a mod means is read off its code. shortcut: a question it has kept in a variable or asks in another method counts as not asked, both do it then.
 */
public final class Sides {
    private Sides() {}
    private static final StackWalker WALK = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    /** By these a speed is set, whoever calls them. */ private static final Set<String> SETS = Set.of("setDeltaMovement", "addDeltaMovement", "push", "knockback");
    /** With these a player is moved otherwise. */ private static final Set<String> MOVES = Set.of("move", "setPos", "moveTo", "teleportTo", "makeStuckInBlock", "jumpFromGround", "lerpMotion", "onInsideBubbleColumn", "onAboveBubbleCol");
    /** What only the server gets to, unasked: what a mob makes up its mind to, what a hit brings. */ private static final Set<String> SERVER = Set.of("serverAiStep", "hurt", "hurtEnemy", "postHurtEnemy");

    /** His speed is being set. null: by the game's own code; true: by a mod's, and a player's own game runs that as well; false: by a mod's on the server alone. */
    public static Boolean both() {
        return WALK.walk(s -> {
            String calls = null; boolean mod = false;
            for (var it = s.iterator(); it.hasNext(); ) {
                var f = it.next(); String c = f.getClassName(), m = f.getMethodName(); boolean game = game(c, m);
                if (!mod && game) { if (SETS.contains(m) || m.equals("strongKnockback")) { calls = m; continue; } if (c.equals("com.claudemod.body.Sides") || c.equals("com.claudemod.entity.ClaudeEntity")) continue; if (!m.equals("roar")) return null; /* (a ravager's: the one of the game's own that throws a player on both sides) */ }
                mod = true; String to = calls; calls = m;
                if (SERVER.contains(m) || !game && !client(f.getDeclaringClass(), m, f.getDescriptor(), to)) return false;
                if (m.equals("guardEntityTick") || m.equals("tickBlockEntities") || m.startsWith("fireLevelTick")) return true;
            }
            return false;
        });
    }
    /** Not a mod's: the game, its loader, Java, and we. What a mod has mixed into the game goes by the name the mixin gave it; where it only wraps or bends a call of the game's, that call stays the game's. */
    private static boolean game(String c, String m) {
        if (c.startsWith("com.claudemod.")) return !c.startsWith("com.claudemod.test.OtherMod"); if (c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("net.neoforged.")) return true;
        return c.startsWith("net.minecraft.") && (m.indexOf('$') < 0 || m.contains("claude$") || m.matches("(lambda|access)\\$\\w+(\\$\\d+)?|(wrap|redirect|modify|mixinextras|localvar|constant|args)\\w*\\$.*"));
    }

    private static final Map<String, Boolean> NOTHING = new ConcurrentHashMap<>();
    /** That method of a mod's block (stepOn, entityInside) does nothing to who touches it in a player's own game: the server alone has something in it for them. */
    public static boolean nothing(Class<?> block, String method) {
        return NOTHING.computeIfAbsent(block.getName() + "." + method, k -> {
            for (Class<?> c = block; c != null && !game(c.getName(), method); c = c.getSuperclass()) for (MethodNode m : read(c).methods) if (m.name.equals(method) && (m.access & Opcodes.ACC_BRIDGE) == 0)
                return client(m).stream().noneMatch(i -> i instanceof MethodInsnNode x && (x.owner.startsWith("net/minecraft/") ? SETS.contains(x.name) || MOVES.contains(x.name) : x.desc.contains("/entity/")) || i instanceof InvokeDynamicInsnNode d && d.desc.contains("/entity/"));
            return false;
        });
    }

    private static final Map<Class<?>, ClassNode> READ = new ConcurrentHashMap<>();
    private static ClassNode read(Class<?> c) { return READ.computeIfAbsent(c, k -> { ClassNode r = new ClassNode(); try (var in = k.getResourceAsStream("/" + k.getName().replace('.', '/') + ".class")) { if (in != null) new ClassReader(in).accept(r, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES); } catch (IOException | RuntimeException e) { r.methods.clear(); } return r; }); }
    /** On a client that method gets to that call of its own. Where it can't be read, or no such call is found in it, it counts as if it did. */
    private static boolean client(Class<?> c, String method, String desc, String call) {
        for (MethodNode m : read(c).methods) if (m.name.equals(method) && m.desc.equals(desc)) { Predicate<AbstractInsnNode> it = i -> i instanceof MethodInsnNode x && x.name.equals(call); return client(m).stream().anyMatch(it) || java.util.Arrays.stream(m.instructions.toArray()).noneMatch(it); }
        return true;
    }
    /** All of it a client gets to: where it asks which side it's on, only the client's way. */
    private static Set<AbstractInsnNode> client(MethodNode m) {
        Set<AbstractInsnNode> seen = new HashSet<>(); Deque<AbstractInsnNode> from = new ArrayDeque<>(); if (m.instructions.size() > 0) from.add(m.instructions.getFirst()); m.tryCatchBlocks.forEach(t -> from.add(t.handler));
        while (!from.isEmpty()) for (AbstractInsnNode i = from.pop(); i != null && seen.add(i); i = i.getNext()) {
            int op = i.getOpcode(); if (i instanceof TableSwitchInsnNode t) { from.addAll(t.labels); from.add(t.dflt); } if (i instanceof LookupSwitchInsnNode t) { from.addAll(t.labels); from.add(t.dflt); }
            if (i instanceof JumpInsnNode j) { Boolean is = op == Opcodes.IFEQ || op == Opcodes.IFNE ? asked(j) : null; if (is == null || is == (op == Opcodes.IFNE)) from.add(j.label); if (op == Opcodes.GOTO || is != null && is == (op == Opcodes.IFNE)) break; }
            if (op >= Opcodes.IRETURN && op <= Opcodes.RETURN || op == Opcodes.ATHROW || i instanceof TableSwitchInsnNode || i instanceof LookupSwitchInsnNode) break;
        }
        return seen;
    }
    /** What a client answers to the question that jump goes by; null: it's no question of sides. */
    private static Boolean asked(AbstractInsnNode j) {
        AbstractInsnNode i = j.getPrevious(); while (i != null && i.getOpcode() < 0) i = i.getPrevious();
        if (i instanceof FieldInsnNode f && f.name.equals("isClientSide") || i instanceof MethodInsnNode c && c.name.equals("isClientSide")) return true; return i instanceof TypeInsnNode t && t.getOpcode() == Opcodes.INSTANCEOF && (t.desc.equals("net/minecraft/server/level/ServerLevel") || t.desc.equals("net/minecraft/server/level/ServerPlayer")) ? false : null;
    }
}
