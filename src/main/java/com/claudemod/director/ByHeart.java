package com.claudemod.director;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/**
 * What the world itself put up, as a player who knows the game knows it (the user, 12-23: "in pregenerated structures, he should be an expert and already have it mapped out"). Once he has seen enough of a piece to tell which
 * it is, he knows its rooms and ways, what stands in them and who belongs where, as its template has it, any mod's. Not what's in a chest, who's there now, or what anybody changed: where the world isn't as the template says,
 * the cell stays unseen. What code puts together by chance (a fortress, a stronghold, a mineshaft) has no template: of that he knows the kind (PlaceCard), not the way.
 * shortcut: a building pasted into the world without being a piece of a structure isn't known; match what he sees against the templates themselves when one matters.
 */
public final class ByHeart {
    /** Something to use there, or who belongs there (who: their kind), or a word the template has for the spot (of and who null). */
    private record Spot(String what, BlockPos at, Block of, EntityType<?> who) {}
    /** One piece as its templates have it. need: how many of its own blocks he has to have seen, in lumps of four, to tell it. id, kind, name: its structure's, and what that is called to him; near: the block he told it by that's nearest. left: the chunks still to go over; null: he hasn't told it yet, and `told` of its blocks was all he knew at his last look. want: its box's blocks, null where it says nothing; gone when all is gone over. */
    private static final class Plan { ResourceKey<Level> dim; String in, id, kind, name; BoundingBox box; BlockPos near; int need; long told = -1; final List<Spot> spots = new ArrayList<>(); final Set<Spot> gone = new HashSet<>(); List<ChunkPos> left; Block[] want;
        int cell(BlockPos p) { return p.getX() - box.minX() + box.getXSpan() * (p.getZ() - box.minZ() + box.getZSpan() * (p.getY() - box.minY())); } }
    private final Map<Structures.Piece, CompletableFuture<Plan>> plans = new LinkedHashMap<>();
    private List<Plan> known(ClaudeEntity g) { return plans.values().stream().map(f -> f.getNow(null)).filter(x -> x != null && x.left != null && x.dim == g.level().dimension()).toList(); }

    // ------------------------------------------------------------------ telling it by what he saw

    /** seen: what he saw that isn't plain land. Every few seconds. */
    public void look(ClaudeEntity g, ServerLevel level, Collection<BlockPos> seen) {
        Map<Structures.Piece, List<BlockPos>> of = new HashMap<>(); List<Plan> news = new ArrayList<>();
        for (BlockPos p : seen) if (FarSight.there(level, p, p)) for (var s : Structures.piecesNear(level, p, 0)) if (s.of() != null) of.computeIfAbsent(s, k -> new ArrayList<>()).add(p);
        of.forEach((s, ps) -> { if (ps.size() < 3) return; Plan x = plans.computeIfAbsent(s, k -> CompletableFuture.supplyAsync(() -> read(level, k), net.minecraft.Util.backgroundExecutor()).exceptionally(e -> { ClaudeMod.LOGGER.warn("[Claude by heart] the templates of {} can't be read (ByHeart.read)", k, e); return null; })).getNow(null);
            if (x == null || x.left != null) return; long n = ps.stream().filter(p -> x.box.isInside(p) && x.want[x.cell(p)] == level.getBlockState(p).getBlock()).count(); if (n < x.need) { if (n != x.told) ClaudeMod.LOGGER.info("[Claude by heart] {} at {}: not told yet, {} of the {} blocks he has seen there are its own, {} needed (ByHeart.look)", x.in, x.box, n, ps.size(), x.need); x.told = n; return; }
            x.left = new ArrayList<>(ChunkPos.rangeClosed(new ChunkPos(x.box.minX() >> 4, x.box.minZ() >> 4), new ChunkPos(x.box.maxX() >> 4, x.box.maxZ() >> 4)).toList());
            ClaudeMod.LOGGER.info("[Claude by heart] {} at {}: told by {} of its blocks ({} needed), {} spots in it (ByHeart.look)", x.in, x.box, n, x.need, x.spots.size());
            var k = PlaceCard.card(level, x.id); x.kind = k == null ? x.id : k.family(); x.name = k == null ? x.id : PlaceCard.called(k); x.near = ps.stream().min(Comparator.comparingDouble(p -> p.distSqr(g.blockPosition()))).orElseThrow(); news.add(x); });
        news.stream().collect(Collectors.groupingBy(x -> x.name, LinkedHashMap::new, Collectors.toList())).forEach((name, l) -> { Plan x = l.stream().min(Comparator.comparingDouble(p -> p.near.distSqr(g.blockPosition()))).orElseThrow(); List<Spot> who = l.stream().flatMap(p -> p.spots.stream()).filter(o -> o.of == null).toList(); // (once for all of a town's houses he makes out at one look)
            boolean first = g.mind != null && g.mind.place(x.kind, x.near); if (first || g.mind != null && !who.isEmpty()) g.mind.event("[world] What you've seen " + FarSight.where(g, x.near) + " is " + name + ", put up by the world itself, nobody's own build: you know it by heart" + (who.isEmpty() ? "" : ": " + all(g, who, 12)) + "." + (l.stream().allMatch(p -> p.spots.isEmpty()) ? "" : " `know` " + x.id + " says what else is in it."), first); });
    }
    /** What that is, by name, when at least half of those cells lie in it; "": nothing he knows by heart. */
    public String of(ClaudeEntity g, Collection<BlockPos> cells) {
        List<Plan> all = known(g); Map<String, Long> n = cells.stream().flatMap(p -> all.stream().filter(x -> x.box.isInside(p)).limit(1)).collect(Collectors.groupingBy(x -> x.name, Collectors.counting()));
        return n.entrySet().stream().filter(e -> e.getValue() * 2 >= cells.size()).max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("");
    }
    /** (tests) */
    public void forget() { plans.clear(); }
    /** A chunk of it each tick: what stands there as the template has it is as good as seen. And who isn't where they belong, once he's there. */
    public void tick(ClaudeEntity g, ServerLevel level) {
        for (Plan x : known(g)) {
            ChunkPos c = x.want == null ? null : x.left.stream().filter(q -> FarSight.there(level, q.x, q.z)).findFirst().orElse(null);
            if (c != null) { long t = System.nanoTime(); int n = 0, off = 0; x.left.remove(c); var seen = Body.of(g).seen;
                for (BlockPos p : BlockPos.betweenClosed(Math.max(x.box.minX(), c.getMinBlockX()), x.box.minY(), Math.max(x.box.minZ(), c.getMinBlockZ()), Math.min(x.box.maxX(), c.getMaxBlockX()), x.box.maxY(), Math.min(x.box.maxZ(), c.getMaxBlockZ()))) { Block w = x.want[x.cell(p)]; if (w == null) continue; if (level.getBlockState(p).is(w)) { seen.add(p); n++; } else off++; }
                ClaudeMod.LOGGER.info("[Claude by heart] {}: chunk {}, {} cells as he knows them, {} not, {} ms (ByHeart.tick)", x.in, c, n, off, (System.nanoTime() - t) / 10_000 / 100.0); if (x.left.isEmpty()) x.want = null; return; }
            if (g.tickCount % 10 == 0) for (Spot s : x.spots) if (s.who != null && s.at.closerThan(g.blockPosition(), 8) && !x.gone.contains(s) && Perception.clear(level, g.getEyePosition(), Vec3.atCenterOf(s.at))) {
                Perception.lookAll(g); if (!Perception.known(g, LivingEntity.class, e -> e.getType() == s.who).isEmpty()) continue; x.gone.add(s); // (one of many who walk about, a guard, is no news)
                if (x.spots.stream().filter(o -> o.who == s.who).count() <= 2 && g.mind != null) g.mind.event("[world] No " + s.what + " here at " + Job.xyz(s.at) + ", where one belongs in a " + x.in + ".", false); }
        }
    }

    // ------------------------------------------------------------------ what he knows of it

    private static String plain(String s) { return s.toLowerCase(Locale.ROOT).replaceFirst("^[a-z0-9_.-]+:", "").replaceAll("[^\\p{L}\\p{N}]+", " ").trim().replaceFirst("^(the|a|an) ", ""); }
    /** How well that goes by those words: 2 it's the name, 1 they're in it, 0 not. */
    private static int goes(String name, String w) { String n = plain(name), one = w.replaceFirst("s$", ""); return w.isEmpty() ? 0 : n.equals(w) || n.equals(one) ? 2 : (" " + n + " ").contains(" " + w + " ") || (" " + n + " ").contains(" " + one + " ") ? 1 : 0; }
    /** He hasn't seen that it isn't there. */
    private static boolean stands(ClaudeEntity g, Plan x, Spot s) { return !x.gone.contains(s) && (s.of == null || !Body.of(g).seen.has(s.at) || !FarSight.there(g.level(), s.at, s.at) || g.level().getBlockState(s.at).is(s.of)); }
    /** What goes by these words in the pieces he knows here, the best and nearest first; without what he has seen isn't there. */
    private List<Spot> spots(ClaudeEntity g, String words) {
        String w = plain(words); Map<Spot, Integer> how = new HashMap<>();
        for (Plan x : known(g)) for (Spot s : x.spots) { int k = Math.max(goes(s.what, w), s.who == null ? 0 : goes(Knowledge.id(s.who), w)); if (k > 0 && stands(g, x, s)) how.put(s, k); }
        return how.keySet().stream().sorted(Comparator.comparingInt((Spot s) -> -how.get(s)).thenComparingDouble(s -> s.at.distSqr(g.blockPosition()))).toList();
    }
    /** Where that is, by heart; null: not known. */
    public BlockPos where(ClaudeEntity g, String words) { return spots(g, words).stream().findFirst().map(Spot::at).orElse(null); }
    /** What he knows by heart that goes by these words: a place, who belongs in one, a thing that stands there. "": nothing. */
    public String say(ClaudeEntity g, String words) {
        String w = plain(words); List<Plan> in = known(g).stream().filter(x -> goes(x.in, w) > 0).toList(); List<Spot> of = in.isEmpty() ? spots(g, words) : in.stream().flatMap(x -> x.spots.stream().filter(s -> stands(g, x, s))).toList(); if (of.isEmpty()) return "";
        return " You know by heart, as " + (in.isEmpty() ? "it's" : "they're") + " built: " + all(g, of, 24) + ". Who's there now, what's in anything and what somebody has changed you only know once you see it.";
    }
    /** Who first, then what there's least of; more than two of a kind as their number and the nearest. */
    private static String all(ClaudeEntity g, List<Spot> of, int most) {
        Map<String, List<Spot>> by = of.stream().sorted(Comparator.comparingDouble(s -> s.at.distSqr(g.blockPosition()))).collect(Collectors.groupingBy(Spot::what, LinkedHashMap::new, Collectors.toList()));
        return by.entrySet().stream().sorted(Comparator.comparingInt(e -> (e.getValue().get(0).of == null ? 0 : 1000) + e.getValue().size())).limit(most).map(e -> { var l = e.getValue(); return l.size() > 2 ? l.size() + " " + e.getKey() + ", the nearest at " + Job.xyz(l.get(0).at) : e.getKey() + " at " + l.stream().map(s -> Job.xyz(s.at)).collect(Collectors.joining(" and ")); }).collect(Collectors.joining("; ")) + (by.size() > most ? "; and " + (by.size() - most) + " kinds more" : "");
    }

    // ------------------------------------------------------------------ reading a piece's templates

    /** by: which template that is, and the word of the piece's data it was found by. */
    private record Laid(StructureTemplate t, BlockPos at, StructurePlaceSettings how, String by) {}
    /** Off the server's thread. */
    private static Plan read(ServerLevel level, Structures.Piece s) {
        List<Laid> laid = new ArrayList<>(); StructurePiece piece = s.of(); Plan x = new Plan(); x.dim = level.dimension(); x.id = s.id(); x.in = plain(s.id());
        if (piece instanceof TemplateStructurePiece t) { var b = t.template().getBoundingBox(t.placeSettings(), t.templatePosition()); laid.add(new Laid(t.template(), t.templatePosition().offset(s.box().minX() - b.minX(), s.box().minY() - b.minY(), s.box().minZ() - b.minZ()), t.placeSettings(), "its own")); } // (an igloo lets itself down to the ground as it's put up, and only its box tells where to)
        else if (piece instanceof PoolElementStructurePiece e) { var how = new StructurePlaceSettings().setRotation(e.getRotation()); // (a pool's piece names its templates in its own data, any mod's kind of it)
            StructurePoolElement.CODEC.encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), e.getElement()).result().ifPresent(j -> strings(j, w -> { ResourceLocation r = ResourceLocation.tryParse(w); if (r != null) level.getStructureManager().get(r).ifPresent(t -> { laid.add(new Laid(t, e.getPosition(), how, r + " by the word \"" + w + "\"")); x.in = plain(s.id() + " " + r.getPath().substring(r.getPath().lastIndexOf('/') + 1)); }); })); }
        if (laid.isEmpty()) return null; x.box = BoundingBox.encapsulatingBoxes(laid.stream().map(l -> l.t.getBoundingBox(l.how, l.at)).toList()).orElseThrow(); x.want = new Block[x.box.getXSpan() * x.box.getYSpan() * x.box.getZSpan()];
        var type = BuiltInRegistries.STRUCTURE_PIECE.getKey(piece.getType()); String mod = type == null ? "minecraft" : type.getNamespace(); Set<BlockPos> lumps = new HashSet<>();
        for (Laid l : laid) { int had = x.spots.size();
            for (var b : l.how.getRandomPalette(PlaceCard.inside(l.t, "palettes"), l.at).blocks()) { BlockPos p = StructureTemplate.calculateRelativePosition(l.how, b.pos()).offset(l.at); BlockState is = b.state(); CompoundTag n = b.nbt() == null ? new CompoundTag() : b.nbt();
                if (is.is(Blocks.STRUCTURE_BLOCK)) { if (!n.getString("metadata").isBlank()) mark(x, n.getString("metadata"), p, mod); is = Blocks.AIR.defaultBlockState(); }
                else if (is.is(Blocks.JIGSAW)) try { is = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), n.getString("final_state"), true).blockState(); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { continue; }
                if (is.is(Blocks.STRUCTURE_VOID)) continue; x.want[x.cell(p)] = is.getBlock(); if (PlaceCard.wild(is)) continue; lumps.add(new BlockPos(p.getX() >> 2, p.getY() >> 2, p.getZ() >> 2));
                if (PlaceCard.use(is) && !(is.getBlock() instanceof BedBlock && is.getValue(BedBlock.PART) == BedPart.HEAD)) x.spots.add(new Spot(Knowledge.id(is.getBlock()), p, is.getBlock(), null)); }
            for (StructureTemplate.StructureEntityInfo e : PlaceCard.<StructureTemplate.StructureEntityInfo>inside(l.t, "entityInfoList")) EntityType.byString(e.nbt.getString("id")).filter(PlaceCard::moves).ifPresent(k -> x.spots.add(new Spot(k.getDescription().getString(), StructureTemplate.calculateRelativePosition(l.how, e.blockPos).offset(l.at), null, k)));
            if (x.spots.size() > had) ClaudeMod.LOGGER.info("[Claude by heart] {} at {}, template {}: {} (ByHeart.read)", x.in, x.box, l.by, x.spots.subList(had, x.spots.size()).stream().limit(40).map(o -> o.what + " " + Job.xyz(o.at)).toList()); // (main, 12-28 04:01: two skeletons, a chest and a spawner in a stair whose own template has none)
        }
        x.need = Math.max(3, Math.min(8, lumps.size() / 5)); return x; // (a village house shows its front, a castle a good piece of wall)
    }
    /** A data marker: the creature of that name is who the structure puts there, its own mod's first; else it's a word for the spot ("Elytra", "treasure_chest"). */
    private static void mark(Plan x, String word, BlockPos at, String mod) {
        String id = word.toLowerCase(Locale.ROOT); EntityType<?> who = BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(k -> k.getPath().equals(id)).min(Comparator.comparing(k -> !k.getNamespace().equals(mod))).map(BuiltInRegistries.ENTITY_TYPE::get).orElse(null);
        x.spots.add(new Spot(who == null ? word : who.getDescription().getString(), at, null, who));
    }
    private static void strings(JsonElement j, Consumer<String> to) { if (j.isJsonArray()) j.getAsJsonArray().forEach(e -> strings(e, to)); else if (j.isJsonObject()) j.getAsJsonObject().entrySet().forEach(e -> strings(e.getValue(), to)); else if (j.isJsonPrimitive() && j.getAsJsonPrimitive().isString()) to.accept(j.getAsString()); }
}
