package com.claudemod.director;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * What a kind of place is, for any mod: a structure's card (what it's built of, what its buildings hold, who lives there, where it is found) and a biome's (climate, what grows, what spawns, which structures), read off
 * the game's own data: the structure registry, its tags, the pools and templates a structure is put together from. Answers he asks for (look_up, know), never a label pushed at him.
 *   about(name): "what is a village / a dark forest like?"
 *   here(g):     "what does this place look like to me?": the blocks and creatures he has SEEN round him against every card, one name and how sure. Never the server's word for where he stands: with nothing of it seen, there is nothing to name.
 * A structure put up by code has no templates to read: the signs a player knows it by (FarSight) stand in for its looks.
 */
public final class PlaceCard {
    private PlaceCard() {}

    /** One structure: its looks (each built block's share of its built blocks), its buildings and how many of them hold what, its creatures and its chests' loot. {@code read}: from its own templates, not from a player's signs. wide: more than that across it never is, all its templates side by side (put together from pools or by code: no end known). */
    record Kind(ResourceLocation id, String family, HolderSet<Biome> biomes, String where, Map<Block, Double> looks, int buildings, Map<String, Integer> holds, Set<String> mobs, List<Item> loot, boolean read, int wide) {}

    private static CompletableFuture<List<Kind>> reading; private static MinecraftServer readFor; // (static: fields added live start null)
    /** Read once a server, off its thread (a pack ships thousands of templates). shortcut: a /reload keeps the old cards; read again when a data pack is ever swapped mid-game. */
    static synchronized CompletableFuture<List<Kind>> kinds(MinecraftServer s) {
        if (reading == null || readFor != s) { readFor = s; reading = CompletableFuture.supplyAsync(() -> { try { return read(s); } catch (RuntimeException e) { ClaudeMod.LOGGER.warn("[Claude knowledge] the structures' cards can't be read (PlaceCard.read)", e); return List.<Kind>of(); } }, net.minecraft.Util.backgroundExecutor()); }
        return reading;
    }
    public static boolean ready(MinecraftServer s) { return kinds(s).isDone(); }

    // ------------------------------------------------------------------ reading the game's data

    private static final FileToIdConverter NBT = new FileToIdConverter("structure", ".nbt");
    private static List<Kind> read(MinecraftServer s) {
        long t0 = System.nanoTime(); var regs = s.registryAccess(); Registry<Structure> all = regs.registryOrThrow(Registries.STRUCTURE); Registry<StructureTemplatePool> pools = regs.registryOrThrow(Registries.TEMPLATE_POOL); var ops = regs.createSerializationContext(JsonOps.INSTANCE);
        Map<ResourceLocation, Part> parts = new HashMap<>(); Map<ResourceLocation, JsonElement> poolJson = new HashMap<>(); List<Kind> out = new ArrayList<>(); Set<ResourceLocation> files = NBT.listMatchingResources(s.getResourceManager()).keySet(); int byTemplate = 0;
        for (var e : all.entrySet()) {
            ResourceLocation id = e.getKey().location(); Structure st = e.getValue(); Set<ResourceLocation> temps = new LinkedHashSet<>(), seen = new java.util.HashSet<>(); var next = new ArrayDeque<ResourceLocation>();
            JsonElement j; try { j = Structure.DIRECT_CODEC.encodeStart(ops, st).result().orElse(null); } catch (RuntimeException x) { j = null; }
            names(j, pools, files, next, temps);
            List<Part> of = new ArrayList<>(); // its pools, the templates in them, and the pools those templates' jigsaw blocks lead on to
            if (next.isEmpty() && temps.isEmpty()) for (ResourceLocation f : files) { ResourceLocation t = NBT.fileToId(f); int c = t.getPath().indexOf('/'); String dir = c < 0 ? "" : t.getPath().substring(0, c); if (t.getNamespace().equals(id.getNamespace()) && dir.length() > 3 && (dir.contains(id.getPath()) || id.getPath().contains(dir))) temps.add(t); } // (built by code out of templates in a folder of its name: igloo, shipwreck, woodland_mansion)
            Set<ResourceLocation> got = new java.util.HashSet<>();
            while (true) {
                for (ResourceLocation t : temps) if (got.add(t)) { Part p = parts.computeIfAbsent(t, k -> part(s, k)); of.add(p); for (ResourceLocation q : p.pools) if (pools.containsKey(q)) next.add(q); }
                ResourceLocation q = next.poll(); if (q == null) break; if (!seen.add(q)) continue;
                JsonElement pj = poolJson.computeIfAbsent(q, k -> { try { return StructureTemplatePool.DIRECT_CODEC.encodeStart(ops, pools.get(k)).result().orElse(com.google.gson.JsonNull.INSTANCE); } catch (RuntimeException x) { return com.google.gson.JsonNull.INSTANCE; } });
                names(pj, pools, files, next, temps);
            }
            Map<Block, Double> n = new HashMap<>(); double sum = 0; Map<String, Integer> holds = new LinkedHashMap<>(); Set<String> mobs = new TreeSet<>(); Set<ResourceLocation> tables = new LinkedHashSet<>(); int buildings = 0;
            for (Part p : of) { for (var b : p.blocks.entrySet()) { n.merge(b.getKey(), (double) b.getValue(), Double::sum); sum += b.getValue(); } if (p.building) buildings++; for (String h : p.holds) holds.merge(h, 1, Integer::sum); mobs.addAll(p.mobs); tables.addAll(p.loot); }
            st.spawnOverrides().values().forEach(o -> o.spawns().unwrap().forEach(sd -> mobs.add(Knowledge.id(sd.type))));
            boolean read = sum > 0; if (read) byTemplate++; else { n = coded(st.getClass()); sum = n.values().stream().mapToDouble(x -> x).sum(); }
            final double all0 = Math.max(1e-9, sum); n.replaceAll((b, c) -> c / all0);
            out.add(new Kind(id, family(all, id), st.biomes(), st.step().getName().startsWith("underground") ? ", under the ground" : j != null && j.isJsonObject() && j.getAsJsonObject().has("project_start_to_heightmap") ? ", on the surface" : "", n, buildings, holds, mobs, loot(s, tables, ops), read, read && seen.isEmpty() ? of.stream().mapToInt(p -> p.wide).sum() : Integer.MAX_VALUE));
        }
        out.sort(Comparator.comparing(k -> k.id().toString()));
        ClaudeMod.LOGGER.info("[Claude knowledge] {} structures' cards read off the game's data, {} by their own templates ({} of them), in {} ms (PlaceCard.read)", out.size(), byTemplate, parts.size(), (System.nanoTime() - t0) / 1_000_000);
        return out;
    }
    /** Every pool and template a structure's or a pool's own data names, whatever its field is called (a mod's own kind of jigsaw structure names its first pool the same way). */
    private static void names(JsonElement j, Registry<StructureTemplatePool> pools, Set<ResourceLocation> files, Collection<ResourceLocation> toPools, Collection<ResourceLocation> toTemps) {
        if (j == null || j.isJsonNull()) return;
        if (j.isJsonArray()) { for (JsonElement e : j.getAsJsonArray()) names(e, pools, files, toPools, toTemps); return; }
        if (j.isJsonObject()) { for (var e : j.getAsJsonObject().entrySet()) names(e.getValue(), pools, files, toPools, toTemps); return; }
        if (!j.getAsJsonPrimitive().isString()) return;
        ResourceLocation rl = ResourceLocation.tryParse(j.getAsString()); if (rl == null) return;
        if (pools.containsKey(rl)) toPools.add(rl); if (files.contains(NBT.idToFile(rl))) toTemps.add(rl);
    }
    /** One template, as it lies in its file: its built blocks, what it holds, who stands in it, its chests' loot tables, the pools its jigsaw blocks lead to. */
    private static final class Part { final Map<Block, Integer> blocks = new HashMap<>(); final Set<String> holds = new TreeSet<>(), mobs = new TreeSet<>(); final Set<ResourceLocation> loot = new LinkedHashSet<>(), pools = new LinkedHashSet<>(); boolean building; int wide; }
    private static Part part(MinecraftServer s, ResourceLocation t) {
        Part p = new Part(); CompoundTag n; var res = s.getResourceManager().getResource(NBT.idToFile(t)); if (res.isEmpty()) return p;
        try (var in = res.get().open()) { n = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()); } catch (java.io.IOException | RuntimeException e) { return p; }
        ListTag pal = n.contains("palettes", Tag.TAG_LIST) ? n.getList("palettes", Tag.TAG_LIST).getList(0) : n.getList("palette", Tag.TAG_COMPOUND); List<BlockState> states = new ArrayList<>(); var look = BuiltInRegistries.BLOCK.asLookup();
        for (int i = 0; i < pal.size(); i++) states.add(net.minecraft.nbt.NbtUtils.readBlockState(look, pal.getCompound(i))); // (a block name no longer in the game reads as air)
        ListTag bl = n.getList("blocks", Tag.TAG_COMPOUND), size = n.getList("size", Tag.TAG_INT); p.wide = Math.max(size.getInt(0), size.getInt(2));
        for (int i = 0; i < bl.size(); i++) { CompoundTag b = bl.getCompound(i); int k = b.getInt("state"); if (k < 0 || k >= states.size()) continue; BlockState bs = states.get(k); CompoundTag be = b.getCompound("nbt");
            if (bs.is(Blocks.JIGSAW)) { ResourceLocation q = ResourceLocation.tryParse(be.getString("pool")); if (q != null) p.pools.add(q); ResourceLocation fin = ResourceLocation.tryParse(be.getString("final_state").replaceAll("\\[.*", "")); if (fin == null) continue; bs = BuiltInRegistries.BLOCK.get(fin).defaultBlockState(); }
            if (be.contains("LootTable")) { ResourceLocation l = ResourceLocation.tryParse(be.getString("LootTable")); if (l != null) { p.loot.add(l); p.holds.add("chests with loot"); } }
            if (be.contains("SpawnData")) { String m = be.getCompound("SpawnData").getCompound("entity").getString("id"); p.holds.add(m.isEmpty() ? "spawners" : "spawners (" + shortId(m) + ")"); }
            if (wild(bs)) continue;
            p.blocks.merge(Knowledge.looks(bs.getBlock()), 1, Integer::sum); String h = holds(bs); if (h != null) p.holds.add(h); if (bs.getBlock() instanceof DoorBlock) p.building = true; }
        if (!p.holds.isEmpty()) p.building = true;
        ListTag en = n.getList("entities", Tag.TAG_COMPOUND);
        for (int i = 0; i < en.size(); i++) { String m = en.getCompound(i).getCompound("nbt").getString("id"); ResourceLocation rl = ResourceLocation.tryParse(m); if (rl != null && BuiltInRegistries.ENTITY_TYPE.containsKey(rl) && moves(BuiltInRegistries.ENTITY_TYPE.get(rl))) p.mobs.add(Knowledge.id(BuiltInRegistries.ENTITY_TYPE.get(rl))); }
        return p;
    }
    /** A creature, not a frame or an armor stand: only a mob has a range it follows in. */
    @SuppressWarnings("unchecked") static boolean moves(EntityType<?> t) { return net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(t) && net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((EntityType<? extends net.minecraft.world.entity.LivingEntity>) t).hasAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE); }
    private static String shortId(String m) { ResourceLocation rl = ResourceLocation.tryParse(m); return rl == null ? m : Knowledge.id(rl); }
    /** What a player walks into a building for, by what the block is: a bed, a place a villager works at, a thing that blows up. */
    private static String holds(BlockState bs) {
        if (bs.is(BlockTags.BEDS)) return "beds"; if (bs.is(Blocks.TNT)) return "TNT";
        if (bs.is(BlockTags.PRESSURE_PLATES) || bs.is(Blocks.TRIPWIRE)) return "pressure plates or tripwires";
        var poi = net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(bs); if (poi.isPresent() && poi.get().is(net.minecraft.tags.PoiTypeTags.ACQUIRABLE_JOB_SITE)) return Knowledge.id(bs.getBlock());
        return null;
    }
    /** What a player walks up to and uses: a box, a machine, a bed, a place to work at. Not what only hangs there. */
    static boolean use(BlockState bs) { return holds(bs) != null || bs.is(BlockTags.ANVIL) || bs.is(net.neoforged.neoforge.common.Tags.Blocks.PLAYER_WORKSTATIONS_CRAFTING_TABLES) || bs.hasBlockEntity() && !bs.is(BlockTags.ALL_SIGNS) && !bs.is(BlockTags.BANNERS) && !(bs.getBlock() instanceof net.minecraft.world.level.block.AbstractSkullBlock); }
    /** A list a template keeps to itself: its palettes, its creatures. */
    @SuppressWarnings("unchecked") static <T> List<T> inside(net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate t, String name) { try { var f = net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.class.getDeclaredField(name); f.setAccessible(true); return (List<T>) f.get(t); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } }
    /** Blocks the ground itself is made of, or that grow on it: no sign of anything built. By the game's own tags. */
    public static boolean wild(BlockState s) {
        return s.isAir() || s.getBlock() instanceof LiquidBlock || s.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) && !s.is(BlockTags.TERRACOTTA) || s.is(BlockTags.NETHER_CARVER_REPLACEABLES) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.LEAVES) || s.is(BlockTags.REPLACEABLE) || s.is(BlockTags.SAPLINGS)
                || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SNOW) || s.is(BlockTags.ICE) || s.is(BlockTags.OVERWORLD_NATURAL_LOGS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || s.is(Blocks.BEDROCK) || s.is(Blocks.STRUCTURE_VOID) || s.is(Blocks.STRUCTURE_BLOCK) || s.is(Blocks.END_STONE) || s.is(Blocks.CLAY) || s.is(Blocks.JIGSAW);
    }
    /** Plain land where it lies: terracotta is, in the badlands, and in a desert it's a temple's (stage 3363); a crimson stem is, in its forest. */
    public static boolean land(ServerLevel level, BlockPos p, BlockState s) { if (wild(s)) return true; var bio = level.getBiome(p); return s.is(BlockTags.TERRACOTTA) && bio.is(net.minecraft.tags.BiomeTags.IS_BADLANDS) || grows(level, bio, s.getBlock()); }
    private static Map<Biome, Set<Block>> grown; // (static: fields added live start null)
    /** What a biome's own features put on its land, any mod's: every block their data names (a tree's stem, cap and lights, an ore), or that carries a feature's own name (glowstone). A crimson forest's stems, shroomlight and glowstone passed for a player's walls round a fortress (stage 3037). */
    public static synchronized boolean grows(ServerLevel level, Holder<Biome> h, Block b) {
        if (grown == null) grown = new HashMap<>();
        return grown.computeIfAbsent(h.value(), k -> { Set<Block> out = new java.util.HashSet<>(); var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
            for (var step : k.getGenerationSettings().features()) for (var f : step) { f.unwrapKey().ifPresent(x -> BuiltInRegistries.BLOCK.getOptional(x.location()).ifPresent(out::add));
                f.value().getFeatures().forEach(c -> { try { net.minecraft.world.level.levelgen.feature.ConfiguredFeature.DIRECT_CODEC.encodeStart(ops, c).result().ifPresent(j -> blocks(j, out)); } catch (RuntimeException e) { /* a feature that won't write itself out: nothing known of it */ } }); }
            return out; }).contains(b);
    }
    private static void blocks(JsonElement j, Set<Block> out) {
        if (j.isJsonArray()) for (JsonElement e : j.getAsJsonArray()) blocks(e, out); else if (j.isJsonObject()) for (var e : j.getAsJsonObject().entrySet()) blocks(e.getValue(), out);
        else if (j.isJsonPrimitive() && j.getAsJsonPrimitive().isString()) { ResourceLocation r = ResourceLocation.tryParse(j.getAsString()); if (r != null) BuiltInRegistries.BLOCK.getOptional(r).ifPresent(out::add); }
    }
    /** The looks of a structure code puts up, any mod's: the blocks its class and its pieces' classes name, as often as they name them (a stronghold's: stone bricks 53 times, a portal frame 4). */
    private static Map<Block, Double> coded(Class<?> st) {
        Map<Block, Double> n = new HashMap<>(); Set<String> own = new java.util.HashSet<>(Set.of(outer(Type.getInternalName(st)))); Set<Class<?>> all = new LinkedHashSet<>(List.of(st)); var next = new ArrayDeque<>(all);
        var refs = new MethodVisitor(Opcodes.ASM9) {
            void ref(String c) { Class<?> k = load(c, st, false); if (k == null || !own.contains(outer(c)) && (k == StructurePiece.class || !StructurePiece.class.isAssignableFrom(k))) return; own.add(outer(c)); if (all.add(k)) next.add(k); }
            @Override public void visitTypeInsn(int op, String c) { ref(c); }
            @Override public void visitMethodInsn(int op, String c, String name, String d, boolean itf) { ref(c); }
            @Override public void visitInvokeDynamicInsn(String name, String d, Handle h, Object... args) { for (Object a : args) if (a instanceof Handle x) ref(x.getOwner()); }
            @Override public void visitFieldInsn(int op, String c, String name, String d) {
                ref(c); Class<?> t = op == Opcodes.GETSTATIC && d.startsWith("L") ? load(Type.getType(d).getInternalName(), st, false) : null; if (t == null || !Block.class.isAssignableFrom(t) && !Holder.class.isAssignableFrom(t) && !java.util.function.Supplier.class.isAssignableFrom(t)) return;
                try { var f = load(c, st, true).getDeclaredField(name); Object v = f.trySetAccessible() ? f.get(null) : null; if (v instanceof java.util.function.Supplier<?> s) v = s.get(); else if (v instanceof Holder<?> h) v = h.value(); if (v instanceof Block b && !wild(b.defaultBlockState())) n.merge(Knowledge.looks(b), 1.0, Double::sum); } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { /* (not to be had: that block isn't known) */ }
            } };
        while (!next.isEmpty()) { Class<?> k = next.poll(); try (var in = k.getResourceAsStream("/" + Type.getInternalName(k) + ".class")) { if (in != null) new ClassReader(in).accept(new ClassVisitor(Opcodes.ASM9) { @Override public MethodVisitor visitMethod(int a, String name, String d, String s, String[] x) { return refs; } }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES); } catch (java.io.IOException | RuntimeException e) { /* (a class file that can't be read: nothing in it is known) */ } }
        n.replaceAll((b, c) -> Math.sqrt(c)); /* (named often isn't set often: a stronghold's mossy and cracked bricks stand in one line of its code and in half its walls, so it lost to an igloo's cellar by them, stage 3383) */ if (n.size() < 4) n.clear(); return n; // (a chest and a spawner are what it puts into a template, not what it looks like)
    }
    private static String outer(String c) { int i = c.indexOf('$'); return i < 0 ? c : c.substring(0, i); }
    private static Class<?> load(String c, Class<?> by, boolean init) { if (c.startsWith("[")) return null; try { return Class.forName(c.replace('/', '.'), init, by.getClassLoader()); } catch (ClassNotFoundException | LinkageError e) { return null; } }
    /** The general word for it: the structure tag it's in that names its kind ("village" for village_plains, and for a mod's hamlet its mod files there); else its own name. */
    private static String family(Registry<Structure> all, ResourceLocation id) {
        var h = all.getHolder(ResourceKey.create(Registries.STRUCTURE, id)).orElse(null); String best = null;
        if (h != null) for (TagKey<Structure> t : (Iterable<TagKey<Structure>>) h.tags()::iterator) { String w = t.location().getPath(); w = w.substring(w.lastIndexOf('/') + 1); final String w0 = w; var in = all.getTag(t); if (in.isEmpty()) continue;
            long named = in.get().stream().filter(x -> x.unwrapKey().map(k -> k.location().getPath().contains(w0)).orElse(false)).count(); if (named * 2 >= in.get().size() && (best == null || w.length() < best.length())) best = w; } // (most of its members carry its name: a kind, not a list such as on_treasure_maps)
        return best != null ? best : id.getPath();
    }
    private static List<Item> loot(MinecraftServer s, Set<ResourceLocation> tables, com.mojang.serialization.DynamicOps<JsonElement> ops) {
        Map<Item, Integer> n = new LinkedHashMap<>();
        for (ResourceLocation t : tables) { LootTable lt = s.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, t)); for (Item i : Knowledge.drops(lt, ops)) n.merge(i, 1, Integer::sum); }
        return n.entrySet().stream().sorted(Map.Entry.<Item, Integer>comparingByValue().reversed()).map(Map.Entry::getKey).toList();
    }

    // ------------------------------------------------------------------ "what is a ... like?"

    /** Words that mean the place he's in, not a thing's name. */
    static boolean asksHere(String name) { return name.toLowerCase(Locale.ROOT).replace('_', ' ').trim().matches("(what (is|'s) )?(here|(this|the) (place|structure|building|biome|area)( (i'm|im|i am) in)?|where am i|around me|my surroundings)"); }

    /** The card of a structure or biome by its name or its general word, in a few lines; null: neither is called that. */
    public static String about(ServerLevel level, String name) {
        String n = name.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replaceAll("^(a|an|the)_", ""); if (n.isEmpty()) return null;
        String biome = biome(level, n); List<Kind> all = kinds(level.getServer()).getNow(null);
        if (all == null) return biome != null ? biome : null;
        List<Kind> of = named(all, n); if (of.isEmpty()) return biome;
        String st = structure(level, all, n, of); return biome == null ? st : st + " " + biome;
    }
    private static List<Kind> named(List<Kind> all, String n) {
        for (java.util.function.Predicate<Kind> p : List.<java.util.function.Predicate<Kind>>of(k -> k.id().toString().equals(n), k -> k.id().getPath().equals(n), k -> { if (k.family().equals(n) || k.family().equals(n.replaceAll("s$", ""))) return true; List<String> has = List.of(k.id().getPath().replaceAll("s(?=_|/|$)", "").split("[_/]")); for (String w : n.split("_")) if (!has.contains(w.replaceAll("s$", ""))) return false; return true; }, k -> n.length() > 3 && java.util.Arrays.stream(n.split("_")).allMatch(w -> k.id().getPath().contains(w)))) { List<Kind> l = all.stream().filter(p).toList(); if (!l.isEmpty()) return l; }
        return List.of();
    }
    private static String structure(ServerLevel level, List<Kind> all, String n, List<Kind> of) {
        StringBuilder sb = new StringBuilder(); Kind one = of.get(0); Set<String> mods = new LinkedHashSet<>(); of.forEach(k -> mods.add(Knowledge.mod(k.id())));
        sb.append(of.size() == 1 ? Knowledge.id(one.id()) + ": a structure" : n + ": a kind of structure, " + of.size() + " of them (" + some(of.stream().map(k -> Knowledge.id(k.id())).toList(), 8) + ")").append(of.size() == 1 && !one.family().equals(one.id().getPath()) ? ", a kind of " + one.family().replace('_', ' ') : "").append(" (").append(String.join(", ", mods)).append(")").append(one.where());
        List<String> bio = common(of, k -> k.biomes().stream().flatMap(b -> b.unwrapKey().stream()).map(x -> Knowledge.id(x.location())).toList()); if (!bio.isEmpty()) sb.append(", found in ").append(some(bio, 8));
        List<String> looks = marks(level, all, of, 7); sb.append(". ").append(looks.isEmpty() ? "What it's built of isn't in the game's data: known once you've seen one" : "You'd know it by " + String.join(", ", looks)).append(". ");
        int b = of.stream().mapToInt(Kind::buildings).sum(); Map<String, Integer> h = new TreeMap<>(); of.forEach(k -> k.holds().forEach((w, c) -> h.merge(w, c, Integer::sum)));
        if (b > 0 && !h.isEmpty()) { List<String> l = new ArrayList<>(); h.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(7).forEach(e -> l.add(e.getKey() + " in " + share(e.getValue(), b))); sb.append("Its rooms and buildings, by kind: ").append(String.join(", ", l)).append("; which ones here, you'd have to look. "); }
        List<String> li = common(of, k -> k.loot().stream().map(Knowledge::id).toList()), mobs = common(of, Kind::mobs); if (!li.isEmpty()) sb.append("Its chests can hold ").append(some(li, 8)).append(". ");
        if (!mobs.isEmpty()) sb.append("Found in it: ").append(some(mobs, 10)).append(". ");
        String note = one.id().getNamespace().equals("minecraft") && !one.read() ? Structures.what(one.id().getPath()) : null; if (note != null) sb.append("Players say: ").append(note).append(". "); // (put up by code: nothing of it to read)
        return sb.toString().trim();
    }
    private static String share(int n, int of) { double f = n / (double) of; return f >= 0.95 ? "nearly all" : f >= 0.4 ? "about half" : f >= 0.28 ? "about 1 in 3" : f >= 0.17 ? "about 1 in 5" : f >= 0.07 ? "about 1 in 10" : "a few"; }
    /** What these kinds have between them, what the most of them share first (a list cut short by the alphabet left the villager out of the villages'). */
    private static List<String> common(List<Kind> of, java.util.function.Function<Kind, Collection<String>> what) { Map<String, Integer> n = new LinkedHashMap<>(); of.forEach(k -> what.apply(k).forEach(x -> n.merge(x, 1, Integer::sum))); return n.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).map(Map.Entry::getKey).toList(); }
    private static String some(Collection<String> l, int max) { List<String> a = new ArrayList<>(l); return String.join(", ", a.subList(0, Math.min(max, a.size()))) + (a.size() > max ? " and " + (a.size() - max) + " more" : ""); }
    /** The blocks that tell these from the rest: what nobody else can have set down, then what's common in them and rare in other structures. */
    private static List<String> marks(ServerLevel level, List<Kind> all, List<Kind> of, int max) {
        Map<Block, Double> in = new HashMap<>(); of.forEach(k -> k.looks().forEach((b, w) -> in.merge(b, w / of.size(), Double::sum))); Map<Block, Double> bg = background(all);
        return in.entrySet().stream().filter(e -> e.getValue() > 0.002).sorted(Comparator.comparing((Map.Entry<Block, Double> e) -> !Knowledge.nobodys(level, e.getKey())).thenComparingDouble(e -> -e.getValue() * Math.log((e.getValue() + EPS) / (bg.getOrDefault(e.getKey(), 0.0) + EPS)))).limit(max).map(e -> Knowledge.id(e.getKey())).toList();
    }
    /** A biome's card: its climate, what grows (its own plant features, by name), what spawns, which structures are found in it; null: no biome of that name. */
    static String biome(ServerLevel level, String n) {
        Registry<Biome> reg = level.registryAccess().registryOrThrow(Registries.BIOME); ResourceLocation id = null;
        for (ResourceLocation k : reg.keySet()) if (k.toString().equals(n) || k.getPath().equals(n)) { id = k; if (k.toString().equals(n) || k.getNamespace().equals("minecraft")) break; }
        if (id == null) return null;
        Holder<Biome> h = reg.getHolderOrThrow(ResourceKey.create(Registries.BIOME, id)); Biome b = h.value(); float t = b.getBaseTemperature(); final ResourceLocation id0 = id;
        StringBuilder sb = new StringBuilder(Knowledge.id(id)).append(": a biome (").append(Knowledge.mod(id)).append("), ").append(t < 0.15f ? "cold: snow and ice" : t > 1.0f ? "hot" : "mild").append(b.hasPrecipitation() ? t < 0.15f ? ", snows" : ", rains" : ", no rain");
        Set<String> grows = new LinkedHashSet<>(); int step = net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION.ordinal(); var f = b.getGenerationSettings().features();
        if (f.size() > step) f.get(step).forEach(p -> p.unwrapKey().ifPresent(k -> grows.add(k.location().getPath().replace('_', ' ')))); if (!grows.isEmpty()) sb.append(". Grows: ").append(some(grows, 10));
        Set<String> mobs = new LinkedHashSet<>(); for (var cat : net.minecraft.world.entity.MobCategory.values()) for (var sd : b.getMobSettings().getMobs(cat).unwrap()) mobs.add(Knowledge.id(sd.type)); if (!mobs.isEmpty()) sb.append(". Spawns: ").append(some(mobs, 14));
        List<Kind> all = kinds(level.getServer()).getNow(null); if (all != null) { List<String> st = all.stream().filter(k -> k.biomes().contains(h)).map(k -> Knowledge.id(k.id())).toList(); if (!st.isEmpty()) sb.append(". Structures that can be in it: ").append(some(st, 12)); }
        return sb.append(".").toString();
    }

    // ------------------------------------------------------------------ "what is this place?"

    private static final double EPS = 0.0008;
    private static Map<Block, Double> background(List<Kind> all) { Map<Block, Double> bg = new HashMap<>(); Map<String, Long> fam = new HashMap<>(); all.forEach(k -> fam.merge(k.family(), 1L, Long::sum)); all.forEach(k -> k.looks().forEach((b, w) -> bg.merge(b, w / fam.get(k.family()) / fam.size(), Double::sum))); return bg; } // (a kind counts once, however many variants it has)
    /** How likely a block is in a house a player put up: the walls of planks, logs, cobblestone or stone brick, what goes in one a little, a wall of anything else now and then. By the game's tags. (An oak and cobblestone cabin is made of a village's own blocks: "nearly certain" a village by its planks and door, stage 2877; what tells a village from one is what no house has, its paths, hay, bell and villagers.) */
    private static double inAHouse(BlockState s) {
        if (s.is(BlockTags.PLANKS)) return 0.25; if (s.is(BlockTags.LOGS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.COBBLESTONES) || s.is(BlockTags.STONE_BRICKS)) return 0.1; // (shares of one house, so they add up to one: a quarter each for all four made every village of oak and cobblestone "a guess")
        if (s.is(BlockTags.STAIRS) || s.is(BlockTags.SLABS) || s.is(BlockTags.DOORS) || s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS) || s.is(BlockTags.WOODEN_TRAPDOORS) || s.is(BlockTags.BEDS) || s.is(BlockTags.WOOL) || s.is(BlockTags.WOOL_CARPETS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES) || s.is(net.neoforged.neoforge.common.Tags.Blocks.CHESTS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.PLAYER_WORKSTATIONS_CRAFTING_TABLES) || s.is(net.neoforged.neoforge.common.Tags.Blocks.PLAYER_WORKSTATIONS_FURNACES) || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LADDER) || s.is(Blocks.LANTERN)) return 0.04;
        return s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? 0.03 : 0.005; // (walls can be of anything: one odd material says little, a quartz hut read as "nearly certain" a Dungeons Arise mine)
    }
    /** How much a kind of block seen n times says: a wall of one is one choice, not fifty. */
    private static double weight(int n) { return Math.min(2, Math.log(1 + n) / 2); }
    /** One thing that wide is as many houses side by side as fit in it: nobody's one house is 118 across (a stronghold, seen from inside, was one house and no name, stage 3363). */
    public static int houses(int wide) { return 1 + wide / 32; }
    /** How many separate builds those blocks make: more than 3 of open ground between two is two of them; a path joins nothing. */
    private static int builds(ServerLevel level, Set<BlockPos> at, int[] wide) {
        Set<Long> left = new java.util.HashSet<>(); for (BlockPos q : at) if (!level.getBlockState(q).is(Blocks.DIRT_PATH)) left.add(net.minecraft.world.level.ChunkPos.asLong(q.getX(), q.getZ())); int n = 0;
        while (!left.isEmpty()) { var next = new java.util.ArrayDeque<Long>(); long a = left.iterator().next(); left.remove(a); next.add(a); int big = 0, x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = x0, z1 = x1;
            while (!next.isEmpty()) { long c = next.poll(); big++; int x = net.minecraft.world.level.ChunkPos.getX(c), z = net.minecraft.world.level.ChunkPos.getZ(c); x0 = Math.min(x0, x); x1 = Math.max(x1, x); z0 = Math.min(z0, z); z1 = Math.max(z1, z); for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) { long q = net.minecraft.world.level.ChunkPos.asLong(x + dx, z + dz); if (left.remove(q)) next.add(q); } }
            wide[0] = Math.max(wide[0], Math.max(x1 - x0, z1 - z0) + 1); if (big >= 4) n += houses(Math.max(x1 - x0, z1 - z0)); } // (a lone torch or post is no build)
        return n;
    }
    /** What the built things he has seen within 48 look most like, and how sure that makes him: his own and other players' blocks left out, a look all round first. */
    public static String here(ClaudeEntity g, ServerLevel level) {
        String biome = "The biome round you is " + biomeAt(level, g.blockPosition()) + ".";
        List<Kind> all = kinds(level.getServer()).getNow(null); if (all == null) return biome + " What each kind of place looks like is still being read: ask again in a few seconds.";
        FarSight.lookAllRound(g, level); Map<Block, Integer> seen = new HashMap<>(); Set<BlockPos> at = new java.util.HashSet<>(); int[] wide = {0};
        for (BlockPos q : FarSight.builtSeen(g, level, 48, s -> !wild(s))) if (!land(level, q, level.getBlockState(q)) && whose(g, level, q) == null) { seen.merge(Knowledge.looks(level.getBlockState(q).getBlock()), 1, Integer::sum); at.add(q.immutable()); }
        Set<String> alive = new TreeSet<>(); for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, g.getBoundingBox().inflate(48), m -> m.isAlive())) alive.add(Knowledge.id(m.getType()));
        String heart = g.mind == null ? "" : g.mind.heart.of(g, at), line = biome + " " + (heart.isEmpty() ? match(level, all, seen, builds(level, at, wide), wide[0], alive, g.blockPosition(), FarSight.kind(g, g.blockPosition())).all() : "What stands here is " + heart + ", put up by the world itself, nobody's own build: you know it by heart."); ClaudeMod.LOGGER.info("[Claude hands] what is this place: {} (seen {}; {}) (PlaceCard.here)", line, names(seen, 12), alive); return line;
    }
    public static String biomeAt(ServerLevel level, BlockPos p) { return level.getBiome(p).unwrapKey().map(k -> Knowledge.id(k.location())).orElse("unknown"); }
    /** What a match came to: all of it in words; and with a kind it's likelier to be than somebody's own, that kind, its name, how sure that is and by what (else null). */
    /** What that kind of structure is called to him: "village (village_plains)". */
    static String called(Kind k) { return k.family().equals(k.id().getPath()) ? Knowledge.id(k.id()) : k.family() + " (" + Knowledge.id(k.id()) + ")"; }
    /** The card of the structure of that path; null: none, or still being read. */
    static Kind card(ServerLevel level, String path) { var all = kinds(level.getServer()).getNow(null); return all == null ? null : all.stream().filter(k -> k.id().getPath().equals(path)).findFirst().orElse(null); }
    public record Look(String all, String kind, String name, String sure, String by) {}
    private static final Map<Object, Look> looks = new LinkedHashMap<>(64, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Object, Look> e) { return size() > 64; } }; // (weighed again only once he has seen more of it)
    /** What these look like, so many builds standing together, the widest of them so wide, with those creatures about, and he had made it out as that kind before (was; "": he hadn't); null: nothing to tell it by. */
    public static Look look(ServerLevel level, Map<Block, Integer> seen, int builds, int wide, Set<String> alive, BlockPos at, String was) {
        List<Kind> all = kinds(level.getServer()).getNow(null); if (all == null || seen.isEmpty()) return null; Map<Block, Integer> about = new HashMap<>(seen); about.replaceAll((b, n) -> 32 - Integer.numberOfLeadingZeros(n));
        Look l = looks.computeIfAbsent(List.of(all.size(), biomeAt(level, at), born(level, at), about, builds, wide / 4, Set.copyOf(alive), was), k -> match(level, all, seen, builds, wide, alive, at, was)); return l.kind() == null ? null : l;
    }
    /** The kinds of structure that have it, a block's or a creature's id: more than three, or a creature this land brings forth by itself, tells nothing (""). */
    public static String of(ServerLevel level, Block b, EntityType<?> mob, BlockPos at) {
        List<Kind> all = kinds(level.getServer()).getNow(null); if (all == null || mob != null && born(level, at).contains(Knowledge.id(mob))) return "";
        Set<String> f = new TreeSet<>(); for (Kind k : all) if (mob != null ? k.mobs().contains(Knowledge.id(mob)) : k.looks().containsKey(b)) f.add(k.family()); return f.size() > 3 ? "" : String.join(", ", f);
    }
    /** What the land there brings forth by itself, and what comes over from the land within 48 of it: a drowned walks up a beach, and only the sea has them (stage 3222). */
    private static Set<String> born(ServerLevel level, BlockPos at) {
        Set<Biome> land = new java.util.HashSet<>(Set.of(level.getBiome(at).value())); for (int x = -48; x <= 48; x += 16) for (int z = -48; z <= 48; z += 16) if (com.claudemod.entity.life.FarSight.there(level, at.offset(x, 0, z))) land.add(level.getBiome(at.offset(x, 0, z)).value());
        Set<String> born = new java.util.HashSet<>(); for (Biome b : land) for (var cat : net.minecraft.world.entity.MobCategory.values()) for (var sd : b.getMobSettings().getMobs(cat).unwrap()) born.add(Knowledge.id(sd.type)); return born;
    }
    private static String whose(ClaudeEntity g, ServerLevel level, BlockPos q) {
        if (Primitives.ownBuild(g, q) != null || com.claudemod.entity.life.Owners.hisOwn(level, q)) return "his"; return com.claudemod.entity.life.Owners.at(level, q) instanceof com.claudemod.entity.life.Owners.Who w ? w.name() : null;
    }
    private static String names(Map<Block, Integer> n, int max) { return some(n.entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed()).map(e -> Knowledge.id(e.getKey())).toList(), max); }
    /** Not where all its land is another world's. (On the End's obsidian towers he heard "ruined_portal, likely", stage 3383) */
    private static boolean lies(Kind k, Holder<Biome> bio) { for (var in : List.of(BiomeTags.IS_OVERWORLD, BiomeTags.IS_NETHER, BiomeTags.IS_END)) if (bio.is(in) && k.biomes().size() > 0 && k.biomes().stream().noneMatch(b -> b.is(in))) return false; return true; }
    /** Bayes over the cards: each seen block weighs by how much likelier it is in that structure than in structures at large; against them stand "a player's house" and "something no card knows", which explains nothing better than that. A creature about only strengthens what the blocks say, by as much again at most, and one the land brings forth by itself says nothing (a beach at night was a ruin by its zombies and one cave spider, none of its blocks seen, stage 3222). */
    static Look match(ServerLevel level, List<Kind> all, Map<Block, Integer> seen, int builds, int wide, Set<String> about, BlockPos at, String was) {
        if (seen.isEmpty()) return new Look("Nothing built in sight round you: only the land itself.", null, null, null, null);
        Set<String> alive = new TreeSet<>(about); alive.removeAll(born(level, at)); Map<Block, Double> bg = background(all); Map<String, Long> live = new HashMap<>(); for (String m : alive) live.put(m, all.stream().filter(x -> x.mobs().contains(m)).count()); Holder<Biome> bio = level.getBiome(at); Map<String, Double> fam = new HashMap<>(); Map<String, Kind> top = new HashMap<>(); Map<String, Double> best = new HashMap<>(); Map<String, Long> size = new HashMap<>(); all.forEach(k -> size.merge(k.family(), 1L, Long::sum));
        Set<String> one = new java.util.HashSet<>(); for (Block b : seen.keySet()) if (Knowledge.nobodys(level, b)) { Set<String> have = new java.util.HashSet<>(); for (Kind k : all) if (k.looks().containsKey(b)) have.add(k.family()); if (have.size() == 1) one.addAll(have); } // (nobody sets it down, and one kind of structure has it: that's what stands here. Beside the End portal, its frame in sight, he took the stronghold for somebody's house, stage 3383)
        for (Kind k : all) { if (java.util.Collections.disjoint(k.looks().keySet(), seen.keySet()) || k.wide() < wide || !one.isEmpty() && !one.contains(k.family()) || !lies(k, bio)) continue; double s = 0, mobs = 0, before = (k.biomes().contains(bio) ? 0 : -3) + (k.family().equals(was) ? 3 : 0); /* (what he took it for he goes on taking it for, till what he sees speaks clearly for something else: told of a stronghold, he stood in its library and it was "somebody's house", stage 3363) */ // (a village's edge can lie a biome over from where it stands)
            for (var e : seen.entrySet()) s += weight(e.getValue()) * Math.log((k.looks().getOrDefault(e.getKey(), 0.0) + EPS) / (bg.getOrDefault(e.getKey(), 0.0) + EPS));
            for (String m : alive) { long with = live.get(m); if (with > 0) mobs += k.mobs().contains(m) ? Math.log((double) all.size() / with) : -1; }
            double w = Math.exp(Math.min(200, before + s + Math.min(mobs, Math.max(0, s)))) / size.get(k.family()); fam.merge(k.family(), w, Double::sum); if (w > best.getOrDefault(k.family(), -1.0)) { best.put(k.family(), w); top.put(k.family(), k); } }
        double hs = Math.log(3) - Math.log(4) * Math.max(0, builds - 1); /* (one house, mostly: each more beside it is rarer) */ Set<Block> only = new java.util.HashSet<>(); Map<Double, Integer> walls = new HashMap<>();
        for (var e : seen.entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed()).toList()) if (Knowledge.nobodys(level, e.getKey())) { only.add(e.getKey()); hs -= 4; } /* (a player builds round a spawner he found now and then, and never puts one up) */
            else { double in = inAHouse(e.getKey().defaultBlockState()); if (in > 0.04 || in == 0.03) in /= walls.merge(in, 1, Integer::sum); hs += weight(e.getValue()) * Math.log((in + EPS) / (bg.getOrDefault(e.getKey(), 0.0) + EPS)); } // (a wall's materials share its walls: with fifteen odd ones in full an ancient city came out as somebody's house, the more of it he saw, and so did a stronghold by its four stone bricks, stage 3363)
        for (String m : alive) if (live.get(m) > 0) hs -= 1; /* (three to one before he looks: round players, most of what stands is theirs) */ double house = one.isEmpty() ? Math.exp(Math.min(200, hs)) : 0;
        double sum = 1 + house + fam.values().stream().mapToDouble(x -> x).sum(); List<Map.Entry<String, Double>> l = new ArrayList<>(fam.entrySet()); l.sort(Map.Entry.<String, Double>comparingByValue().reversed());
        ClaudeMod.LOGGER.info("[Claude hands] the match: {} separate builds, the widest {}; somebody's own {}, unknown 0, {} (PlaceCard.match)", builds, wide, String.format("%.1f", hs), l.stream().limit(3).map(e -> Knowledge.id(top.get(e.getKey()).id()) + String.format(" %.1f", Math.log(e.getValue()))).toList());
        String what = names(seen, 8); double p = l.isEmpty() ? 0 : l.get(0).getValue() / sum;
        if (p < 0.3 && house / sum > 0.75) return new Look("What's built here looks like somebody's own house or build: " + what + (!only.isEmpty() ? "" : ". Nothing in sight that only a structure has") + (p > 0.05 ? "; it could still be a " + Knowledge.id(top.get(l.get(0).getKey()).id()) : "") + ".", null, null, null, null);
        if (p < 0.3) return new Look("Something built here: " + what + ". What it is can't be told from what's in sight: " + (p > 0.05 ? "a " + Knowledge.id(top.get(l.get(0).getKey()).id()) + ", " : "") + "somebody's own build, or a kind the game's data says nothing of.", null, null, null, null);
        Kind k = top.get(l.get(0).getKey()); String of = called(k); List<String> by = seen.keySet().stream().filter(b -> k.looks().containsKey(b)).sorted(Comparator.comparingDouble(b -> -weight(seen.get(b)) * Math.log((k.looks().get(b) + EPS) / (bg.getOrDefault(b, 0.0) + EPS)))).limit(6).map(Knowledge::id).toList();
        double p2 = l.size() < 2 ? 0 : l.get(1).getValue() / sum; alive.retainAll(k.mobs());
        boolean sure = only.stream().anyMatch(k.looks()::containsKey) || !alive.isEmpty(); // (what a player can carry he can have put up: only what nobody sets down, or a creature this land doesn't bring forth by itself, makes it certain; a hut of nether brick in a crimson forest, stage 3037)
        Kind or = !k.read() || !alive.isEmpty() ? null : all.stream().filter(x -> !x.read() && x.biomes().contains(bio) && x.looks().keySet().containsAll(seen.keySet())).findFirst().orElse(null); // (of one that code puts up he knows which blocks it has, not how many: while it has all he sees, another one's shares settle nothing. In a stronghold's bare corridor he heard "igloo, likely", stage 3383)
        String how = or != null ? "a guess" : p >= 0.95 && sure ? "nearly certain" : p >= 0.75 ? "likely" : "a guess", why = "by its " + String.join(", ", by) + (alive.isEmpty() ? "" : " and the " + String.join(", ", alive) + " about") + (house / sum >= 0.1 || !sure ? "; or somebody's own build" : "") + (or != null ? "; or " + Knowledge.id(or.id()) : p2 >= 0.1 ? "; or " + Knowledge.id(top.get(l.get(1).getKey()).id()) : "");
        return new Look("What's built here looks like " + of + ", " + how + ", " + why + ". look_up " + Knowledge.id(k.id()) + " says what one holds.", k.family(), of, how, why);
    }
}
