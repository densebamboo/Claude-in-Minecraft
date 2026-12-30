package com.claudemod.director;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * What a block shows a player who looks at it, past its block state: the text its own code writes for that (a method that fills a list
 * of lines, how Create, Ars Nouveau and the mods built on them do their hover and goggle text) and what its code sends a player's screen
 * to draw it with (its update tag: the speed it turns at, the item lying on it, the words on it). Every mod by the same two reads (the
 * pack map 12-21: 36 mods show their machines' state in the world only; of the pack's 1121 kinds 957 send such data, 412 write such
 * text). Asked for by a look at one he sees and round a click of his on one; unasked only of a spot he has asked a look for (Spots). A closed box stays closed: what a block with a window or loot holds is
 * read by opening it, so items in such a one's data are left out.
 */
public final class Shown {
    private Shown() {}

    private static final int LONG = 700; // (a look's worth of text)
    private static final Map<Class<?>, List<Method>> TEXT = new HashMap<>();

    /** What it shows: the lines it writes, and what its screen is sent, each piece by its name. more: a line broke off. */
    public record Read(Set<String> lines, Map<String, String> data, boolean more) {}
    public static Read read(ClaudeEntity g, ServerLevel level, BlockPos p) { return read(g, level, p, false); }
    /** Those that need what only a player's game has. Java looks for that class anew each time, an ERROR in the server's log for each: round a click they're left out. */
    private static final Set<Method> LACKS = new java.util.HashSet<>();
    private static Read read(ClaudeEntity g, ServerLevel level, BlockPos p, boolean look) {
        Set<String> lines = new LinkedHashSet<>(); boolean more = false; BlockEntity be = level.getBlockEntity(p); if (be == null) return new Read(lines, Map.of(), more);
        for (Method m : TEXT.computeIfAbsent(be.getClass(), Shown::textMethods)) {
            if (!look && LACKS.contains(m)) { more = true; continue; } List<Component> out = new ArrayList<>(); BlockEntity asked = apart(level, be); if (asked == null) break;
            try { if (m.getParameterCount() == 1) m.invoke(asked, out); else m.invoke(asked, out, g.isShiftKeyDown()); }
            catch (ReflectiveOperationException | RuntimeException | LinkageError e) { more = true; Throwable why = e.getCause() == null ? e : e.getCause(); if (why instanceof LinkageError || String.valueOf(why.getMessage()).startsWith("Attempted to load class")) LACKS.add(m); // (one that needs a client's fonts or sounds, or the world round it: what it wrote before that stands, and its data says the rest)
                ClaudeMod.LOGGER.debug("[Claude look] {}.{} can't be asked here: {} (Shown.of)", be.getClass().getSimpleName(), m.getName(), why.toString()); }
            for (Component c : out) if (c != null) { String s = c.getString().replaceAll("\\s+", " ").trim(); if (!s.isEmpty()) lines.add(s); }
        }
        return new Read(lines, data(level, p, be), more);
    }
    private static Map<String, String> data(ServerLevel level, BlockPos p, BlockEntity be) {
        Map<String, String> data = new java.util.TreeMap<>(); boolean closed = closed(level, p, be);
        try { CompoundTag t = be.getUpdateTag(level.registryAccess()).copy(); for (String k : List.of("id", "x", "y", "z")) t.remove(k); for (String k : t.getAllKeys()) say(t, k, closed, data); } // (its kind and place he has already)
        catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude look] {}'s screen data can't be read: {} (Shown.of)", be.getClass().getSimpleName(), e.toString()); }
        return data;
    }
    /** "iron_ingot shown by a_barrel at 1 2 3 (8 off)" for the blocks in his sight that have such a thing on them, five at most, the nearest first and with all it shows; "" for none. As far as the game draws what's on a block: 64. */
    public static String by(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<net.minecraft.world.item.ItemStack> want) {
        long from = System.nanoTime(); BlockPos me = g.blockPosition(); List<BlockPos> all = new ArrayList<>(); List<String> out = new ArrayList<>(); String near = "";
        net.minecraft.world.level.ChunkPos.rangeClosed(g.chunkPosition(), 4).forEach(q -> { var c = level.getChunkSource().getChunkNow(q.x, q.z); if (c != null) for (BlockPos p : c.getBlockEntities().keySet()) if (p.closerThan(me, 64)) all.add(p); });
        all.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(me)));
        for (BlockPos p : all) { BlockEntity be = level.getBlockEntity(p); String it = be == null ? null : ITEM.matcher(data(level, p, be).values().toString()).results().map(m -> m.group(1)).filter(n -> { var i = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(n)); return i.isPresent() && want.test(new net.minecraft.world.item.ItemStack(i.get())); }).findFirst().orElse(null);
            if (it == null || !com.claudemod.entity.life.Perception.sees(level, g.getEyePosition(), p)) continue; if (out.size() == 5) { out.add("more"); break; }
            if (out.isEmpty()) near = of(g, level, p); out.add(it + " shown by " + Knowledge.id(level.getBlockState(p).getBlock()) + " at " + Primitives.xyz(p) + " (" + (int) Math.sqrt(p.distSqr(me)) + " off)"); }
        ClaudeMod.LOGGER.info("[Claude look] {} of {} block(s) that may show something show that, {} ms (Shown.by)", out.size(), all.size(), (System.nanoTime() - from) / 1_000_000); return String.join(", ", out) + (near.isEmpty() ? "" : "." + near);
    }
    private static final java.util.regex.Pattern ITEM = java.util.regex.Pattern.compile("\\b\\d+ ([a-z0-9_.:/-]+)");
    /** Of what it shows the pieces with a thing in them, each with its place and count, as they are right now; "": there's nothing on it. */
    public static String on(ServerLevel level, BlockPos p) { BlockEntity be = level.getBlockEntity(p); return be == null ? "" : String.join(", ", data(level, p, be).values().stream().filter(v -> !things(v).isEmpty()).toList()); }
    private static boolean closed(ServerLevel level, BlockPos p, BlockEntity be) { return be instanceof net.minecraft.world.RandomizableContainer || be instanceof net.minecraft.world.MenuProvider || level.getBlockState(p).getMenuProvider(level, p) != null; }
    /** "6000 of 8000 mB water, 40 of 1000 FE": the liquids and the power in it, as the overlay players have shows them on whatever they look at, and by the way every mod offers them. Of a big tank each block of it tells (its data is in one of them only). "": none, or it has a window to read that in. */
    static String holds(ServerLevel level, BlockPos p) {
        BlockEntity be = level.getBlockEntity(p); if (be == null || closed(level, p, be)) return ""; List<String> out = new ArrayList<>();
        try {
            var liquid = offered(level, net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, p); var power = offered(level, net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, p);
            if (liquid != null) for (int i = 0; i < Math.min(liquid.getTanks(), 9); i++) { var in = liquid.getFluidInTank(i); out.add(in.getAmount() + " of " + liquid.getTankCapacity(i) + " mB" + (in.isEmpty() ? "" : " " + Knowledge.id(net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(in.getFluid())))); }
            if (power != null) out.add(power.getEnergyStored() + " of " + power.getMaxEnergyStored() + " FE");
        } catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude look] what's in {} can't be read: {} (Shown.holds)", be.getClass().getSimpleName(), e.toString()); }
        return String.join(", ", out);
    }
    private static <T> T offered(ServerLevel level, net.neoforged.neoforge.capabilities.BlockCapability<T, net.minecraft.core.Direction> what, BlockPos p) { T t = level.getCapability(what, p, null); for (var d : net.minecraft.core.Direction.values()) if (t == null) t = level.getCapability(what, p, d); return t; }
    /** The kinds of things and liquids its data draws in it, "water": of a pipe, what runs in it. */
    static String inside(ServerLevel level, BlockPos p) {
        BlockEntity be = level.getBlockEntity(p); return be == null ? "" : String.join(" and ", ITEM.matcher(data(level, p, be).values().toString()).results().map(m -> m.group(1)).filter(n -> { var r = ResourceLocation.tryParse(n); return r != null && (net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(r) || net.minecraft.core.registries.BuiltInRegistries.FLUID.containsKey(r)); }).distinct().sorted().toList());
    }
    /** The things named in that, each kind once. */
    public static List<String> things(String shows) { return ITEM.matcher(shows).results().map(m -> m.group(1)).filter(n -> { var r = ResourceLocation.tryParse(n); return r != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(r); }).distinct().toList(); }
    /** What a click of his changed of that: "Filter: 6 iron_nugget now, was nothing". */
    public static String since(Read was, Read is) {
        List<String> out = new ArrayList<>(); is.lines.stream().filter(s -> !was.lines.contains(s)).forEach(s -> out.add("it says " + s)); Set<String> keys = new java.util.TreeSet<>(was.data.keySet()); keys.addAll(is.data.keySet());
        for (String k : keys) { String a = was.data.getOrDefault(k, "nothing"), b = is.data.getOrDefault(k, "nothing"); if (!a.equals(b)) out.add("it shows " + k + ": " + b + " now, was " + a); }
        return cut(String.join("; ", out));
    }
    /** " It shows: ..." for the block there, "" when it shows nothing past its state. Asked only of a block he sees. */
    public static String of(ClaudeEntity g, ServerLevel level, BlockPos p) {
        Read r = read(g, level, p, true); String text = String.join("; ", r.lines), data = r.data.isEmpty() ? "" : "{" + r.data.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue()).collect(java.util.stream.Collectors.joining(", ")) + "}"; StringBuilder b = new StringBuilder();
        String holds = holds(level, p); if (!holds.isEmpty()) b.append(" It holds ").append(holds).append(".");
        if (!text.isEmpty()) b.append(" It says: ").append(cut(text)).append(".");
        if (!data.isEmpty()) b.append(" It shows: ").append(cut(data)).append(".");
        if (r.more) b.append(" There may be more written on it than you could read."); // (one broke off: he mustn't take what he has for all of it)
        if (b.length() > 0) ClaudeMod.LOGGER.info("[Claude look] {} at {}:{} (Shown.of)", Knowledge.id(level.getBlockState(p).getBlock()), Primitives.xyz(p), b);
        return b.toString();
    }
    /** Who is asked: a copy made from the block's own saved data, in no world, a new one for each method. One that takes a list of lines may be how its text is SET (a sign's, a label's), and asked with an empty list it would wipe what a player wrote there: a look changes nothing (stage 2936). */
    private static BlockEntity apart(ServerLevel level, BlockEntity be) {
        try { return BlockEntity.loadStatic(be.getBlockPos(), be.getBlockState(), be.saveWithFullMetadata(level.registryAccess()), level.registryAccess()); }
        catch (RuntimeException | LinkageError e) { ClaudeMod.LOGGER.info("[Claude look] {} can't be copied to ask it: {} (Shown.apart)", be.getClass().getSimpleName(), e.toString()); return null; }
    }
    private static String cut(String s) { return s.length() <= LONG ? s : s.substring(0, LONG) + "..."; }

    /** A block entity's own methods that write lines about it for whoever looks: public, a list of text to fill, at most "crouching?" beside it. */
    private static List<Method> textMethods(Class<?> c) {
        List<Method> out = new ArrayList<>();
        try {
            for (Method m : c.getMethods()) {
                var ps = m.getGenericParameterTypes(); if (Modifier.isStatic(m.getModifiers()) || m.isBridge() || ps.length < 1 || ps.length > 2 || ps.length == 2 && ps[1] != boolean.class) continue;
                if (ps[0] instanceof ParameterizedType t && t.getRawType() == List.class && t.getActualTypeArguments()[0] == Component.class) out.add(m);
            }
        } catch (LinkageError | RuntimeException e) { ClaudeMod.LOGGER.info("[Claude look] {}'s methods can't be read: {} (Shown.textMethods)", c.getName(), e.toString()); }
        out.sort(java.util.Comparator.comparing(Method::getName)); return out;
    }

    private static void say(CompoundTag c, String k, boolean closed, Map<String, String> to) { if (k.startsWith("LootTable") || k.equals("neoforge:attachments")) return; String v = say(c.get(k), closed); if (!v.isEmpty()) to.put(k, v); }
    /** Its data in words: "Speed: 32, Items: [3 wheat]". Left out: empty things, a loot table's name, a long row of numbers and one with an id or a ship's inside spot in it (a million and up); items too when the box is closed. */
    private static String say(Tag t, boolean closed) {
        if (t instanceof CompoundTag c) {
            String id = c.getString("id"); int n = c.contains("count", Tag.TAG_ANY_NUMERIC) ? c.getInt("count") : c.contains("Count", Tag.TAG_ANY_NUMERIC) ? c.getInt("Count") : c.contains("amount", Tag.TAG_ANY_NUMERIC) ? c.getInt("amount") : -1;
            if (!id.isEmpty() && n >= 0) { ResourceLocation r = ResourceLocation.tryParse(id); return closed || n == 0 || r == null ? "" : n + " " + Knowledge.id(r); }
            Map<String, String> parts = new java.util.TreeMap<>(); for (String k : c.getAllKeys()) say(c, k, closed, parts);
            return parts.isEmpty() ? "" : "{" + parts.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue()).collect(java.util.stream.Collectors.joining(", ")) + "}";
        }
        if (t instanceof ListTag l) { List<String> parts = new ArrayList<>(); for (Tag x : l) { String v = say(x, closed); if (!v.isEmpty()) parts.add(v); } return parts.isEmpty() ? "" : "[" + String.join(", ", parts) + "]"; }
        if (t instanceof net.minecraft.nbt.IntArrayTag a) return a.isEmpty() || a.size() > 54 || java.util.Arrays.stream(a.getAsIntArray()).anyMatch(i -> Math.abs((long) i) >= 1_000_000) ? "" : java.util.Arrays.toString(a.getAsIntArray()); // (how many lie in each place, 86 iron on a barrel's face)
        return t instanceof NumericTag n ? String.valueOf(n.getAsNumber()) : t.getId() == Tag.TAG_STRING ? words(t.getAsString().replaceAll("^\"(.*)\"$", "$1")) : "";
    }
    /** A sentence as the game writes one down, {"translate":...}: read as his screen would show it. */
    private static String words(String s) {
        if (!s.startsWith("{\"")) return s;
        try { return net.minecraft.network.chat.ComponentSerialization.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, com.google.gson.JsonParser.parseString(s)).result().map(c -> c.getString().replaceAll("\\s+", " ").trim()).orElse(s); } catch (com.google.gson.JsonParseException e) { return s; }
    }
}
