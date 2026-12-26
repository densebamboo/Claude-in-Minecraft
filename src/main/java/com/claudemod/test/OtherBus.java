package com.claudemod.test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.tuple.Triple;

/** (stage 3520) What libraries do that both sides have: one question for everybody who listens, made while the game runs, so no file has it; and what's kept of each player, told on at each change. */
final class OtherBus {
    private OtherBus() {}
    /** What one of them says to a click: it's his, or nothing. */
    static final class Word { static final Word PASS = new Word(null), MINE = new Word(true); private final Boolean value; private Word(Boolean value) { this.value = value; } boolean present() { return value != null; } boolean goesOn() { return value == null; } }
    interface Clicks { Word click(Player p, BlockPos at); }
    private static final List<Clicks> ALL = new ArrayList<>();
    /** Who listens: three, of whom the last has it from a thread of its own while gunpowder is in his other hand; or nobody at all. It is up from the server's start, as a library is. */
    static void fill(boolean some) { ALL.clear(); if (some) ALL.addAll(List.of((p, at) -> Word.PASS, (p, at) -> p.getMainHandItem().is(Items.GLOWSTONE_DUST) ? Word.MINE : Word.PASS, (p, at) -> p.getOffhandItem().is(Items.GUNPOWDER) ? later() : Word.PASS)); }
    static final Clicks ASKED = (Clicks) java.lang.reflect.Proxy.newProxyInstance(OtherBus.class.getClassLoader(), new Class<?>[] {Clicks.class}, new com.google.common.reflect.AbstractInvocationHandler() {
        @Override protected Object handleInvocation(Object self, Method m, Object[] a) throws Throwable { for (Clicks c : ALL) { Word w = (Word) java.util.Objects.requireNonNull(java.lang.invoke.MethodHandles.lookup().unreflect(m).bindTo(c).invokeWithArguments(a)); if (!w.goesOn()) return w; } return Word.PASS; } });
    /** What comes back from another thread he never knows. */
    private static Word later() { return (Word) java.util.concurrent.CompletableFuture.completedFuture((Object) Word.PASS).join(); }

    /** One thing for each world, made by a piece of code whoever wants it handed in: it holds that piece, and calls it the first time somebody asks. */
    static final class PerWorld<T> {
        private final Map<net.minecraft.world.level.Level, T> all = new java.util.WeakHashMap<>(); private final java.util.function.Function<net.minecraft.world.level.Level, T> makes; PerWorld(java.util.function.Function<net.minecraft.world.level.Level, T> makes) { this.makes = makes; }
        T get(net.minecraft.world.level.Level in) { T one = all.get(in); if (one == null) all.put(in, one = makes.apply(in)); return one; }
    }

    enum Kind { YES_NO, NUMBER }
    static final class Gait {
        boolean moving, jumping; private final Map<String, Triple<Kind, Consumer<Object>, Supplier<Object>>> notes = Map.ofEntries(Map.entry("moving", Triple.of(Kind.YES_NO, o -> moving = (Boolean) o, () -> moving)), Map.entry("jumping", Triple.of(Kind.YES_NO, o -> jumping = (Boolean) o, () -> jumping)));
        /** At the client: the server is told, then it's noted here. */
        void note(String key, Object v) { PacketDistributor.sendToServer(new OtherModSends.Walks(key, notes.get(key).getLeft(), String.valueOf(v))); notes.get(key).getMiddle().accept(v); }
    }
    static final Map<UUID, Gait> GAITS = new HashMap<>();
}
