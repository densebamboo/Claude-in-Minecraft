package com.claudemod.entity.life;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

/**
 * Blocks that hurt him on contact, one judgement for every planner (ActionPath, Route's land plan, PlayerNav's plain route), read
 * with no block named (the user 12-20: universal, no mod names). Three reads, the most of them taken:
 * - the block's class: vanilla's damaging kinds, and every mod block built on them (a berry bush, cactus, fire, a campfire, a
 *   wither rose, dripstone, magma underfoot);
 * - the game's word: the path type the block declares (NeoForge's getBlockPathType, a mod's own answer: Ars Nouveau's sourceberry
 *   bush says DAMAGE_OTHER) and its burning;
 * - his record: a block that hurt him on contact (a hit with no mob behind it, the block his body was in or stood on), kept per
 *   bot outside the world as the bestiary is (config/claude/learned/<bot>/records/blocks.json), so the next world or pack starts
 *   knowing it. Under the game-test server it is kept in memory only.
 * A price, never a refusal: the HP a cell takes as sure damage at his health (Decide.hpS), cheap at full health, the under-the-floor
 * price once it would leave him under danger.min_hp_left, death's at 0. rr-audit 12-20 18:13: ActionPath and Route read only
 * vanilla's own blocks, walked him through a sourceberry bush six times from 6 HP to 0.8; at 0.8 the plain route's flat 8 a cell
 * beside fire walked him past one and he burned (death 2, 18:14:02). Powder snow is no touch but a trap: the planners refuse it.
 */
public final class ContactHarm {
    private ContactHarm() {}

    /** One kind's record: hits it dealt him, the most one took, and whether he stood on it (magma's way) or was in it. */
    static final class Kind { int hits; double dmg; boolean on; }
    private static final Map<String, Map<String, Kind>> BOTS = new HashMap<>(); // bot -> block id -> record
    private static final Map<Block, Kind> KNOWN = new HashMap<>(); // every loaded bot's record by block: the planners' read (one bot a server in practice; the most of them if more)
    private static final Map<String, Long> savedAt = new HashMap<>();
    private static final Gson GSON = new Gson();

    private static String bot(ClaudeEntity g) { return g.getGameProfile().getName(); }
    private static boolean kept(ClaudeEntity g) { return CombatLog.botLog(g) != null; }
    static String id(Block b) { return BuiltInRegistries.BLOCK.getKey(b).toString(); }

    private static Map<String, Kind> of(ClaudeEntity g) {
        return BOTS.computeIfAbsent(bot(g), b -> {
            Map<String, Kind> m = new LinkedHashMap<>();
            if (kept(g)) { JsonObject o = LearnedStore.load(b, LearnedStore.Kind.RECORD, "blocks");
                if (o != null && o.has("blocks")) for (var e : o.getAsJsonObject("blocks").entrySet()) try { m.put(e.getKey(), GSON.fromJson(e.getValue(), Kind.class)); } catch (RuntimeException ex) { ClaudeMod.LOGGER.warn("[Claude contact] {}'s record of {} unreadable: {} (ContactHarm.of)", b, e.getKey(), ex.toString()); } }
            for (var e : m.entrySet()) { ResourceLocation rl = ResourceLocation.tryParse(e.getKey()); if (rl != null) BuiltInRegistries.BLOCK.getOptional(rl).ifPresent(bl -> known(bl, e.getValue())); } // (a block of a pack not loaded here: kept on file, read nowhere)
            if (!m.isEmpty()) ClaudeMod.LOGGER.info("[Claude contact] {} starts knowing {} block(s) that hurt on contact: {} (ContactHarm.of)", b, m.size(), String.join(", ", m.keySet()));
            return m;
        });
    }
    private static void known(Block b, Kind k) { Kind was = KNOWN.get(b); if (was == null || k.dmg > was.dmg || k.on && !was.on) KNOWN.put(b, k); }
    private static void save(ClaudeEntity g, boolean now) {
        if (!kept(g)) return; String b = bot(g); long t = System.currentTimeMillis();
        if (!now && t - savedAt.getOrDefault(b, 0L) < 30_000) return; savedAt.put(b, t);
        JsonObject body = new JsonObject(); body.add("blocks", GSON.toJsonTree(of(g)));
        LearnedStore.save(b, LearnedStore.Kind.RECORD, "blocks", body);
    }

    /** One contact's damage by the block's class and the game's word (0: none), and whether it sets him alight. */
    private static float hitOf(BlockGetter lv, BlockPos p, BlockState s, boolean[] burns) {
        Block b = s.getBlock(); float hit = 0;
        if (b instanceof SweetBerryBushBlock) hit = s.hasProperty(SweetBerryBushBlock.AGE) && s.getValue(SweetBerryBushBlock.AGE) == 0 ? 0 : 1; // (a sprout scratches nobody: the game's own age check)
        else if (b instanceof CactusBlock || b instanceof WitherRoseBlock) hit = 1;
        else if (b instanceof BaseFireBlock) { hit = 1; burns[0] = true; }
        else if (b instanceof CampfireBlock) hit = CampfireBlock.isLitCampfire(s) ? 1 : 0;
        else if (b instanceof PointedDripstoneBlock) hit = 0.5f;
        if (hit == 0 && !(b instanceof CampfireBlock) && !(b instanceof SweetBerryBushBlock)) { PathType t = null; try { t = s.getBlockPathType(lv, p, null); } catch (RuntimeException e) { /* a mod's override reading the mob: null here, as vanilla's evaluator hands it */ }
            if (t == PathType.DAMAGE_OTHER) hit = 1; else if (t == PathType.DAMAGE_FIRE) { hit = 1; burns[0] = true; } else if (t == PathType.DAMAGE_CAUTIOUS) hit = 0.5f;
            if (hit == 0) try { if (s.isBurning(lv, p)) { hit = 1; burns[0] = true; } } catch (RuntimeException e) { /* as above */ } }
        return hit;
    }
    private static float cross(float hit, boolean burns) { return hit <= 0 ? 0 : hit * (float) Weights.w("contact.hits_per_cell", 2) + (burns ? (float) Weights.w("contact.burn_hp", 4) : 0); } // (a cell walked through: about two of its hurt-cooldown hits, it slows him; fire leaves him alight after)

    /** HP a walk through this cell takes from him, his body in it (the game's entityInside); 0 when none. g null: any bot's record. */
    public static float in(ClaudeEntity g, BlockGetter lv, BlockPos p, BlockState s) {
        if (s.isAir() || s.getBlock() instanceof LiquidBlock || s.getBlock() instanceof PowderSnowBlock) return 0; // (lava and water are their own reads; powder snow a trap the planners refuse)
        if (g != null) of(g);
        boolean[] burns = {false}; float hit = hitOf(lv, p, s, burns);
        Kind k = KNOWN.get(s.getBlock()); if (k != null && !k.on) hit = Math.max(hit, (float) k.dmg);
        return cross(hit, burns[0]);
    }
    /** HP standing on this block takes from him: magma's stepOn, a block whose top is under his feet' cell (a lit campfire, cactus: he stands inside it), the game's word for a floor, his record of one; 0 when none. */
    public static float on(ClaudeEntity g, BlockGetter lv, BlockPos p, BlockState s) {
        if (s.isAir() || s.getBlock() instanceof LiquidBlock) return 0;
        if (g != null) of(g);
        var sh = s.getCollisionShape(lv, p);
        if (!sh.isEmpty() && sh.max(Direction.Axis.Y) < 1.0) { float i = in(g, lv, p, s); if (i > 0) return i; } // (its top under a full block: he stands in its cell, its touch is his body's)
        float hit = s.getBlock() instanceof MagmaBlock ? 1 : 0;
        if (hit == 0) { PathType t = null; try { t = s.getBlockPathType(lv, p, null); } catch (RuntimeException e) { /* as in hitOf */ } if (t == PathType.DAMAGE_FIRE || t == PathType.DAMAGE_OTHER) hit = 1; }
        Kind k = KNOWN.get(s.getBlock()); if (k != null && k.on) hit = Math.max(hit, (float) k.dmg);
        return cross(hit, false);
    }

    /** Seconds the HP of a walk through hurting cells costs him now: sure damage at his health (Decide.hpS). g null: a flat contact.hp_s an HP. */
    public static double crossS(ClaudeEntity g, double hp) { return hp <= 0 ? 0 : g == null ? hp * Weights.w("contact.hp_s", 4) : Decide.hpS(g, hp, 0, 1); }
    /** Seconds for a cell beside one that hurts (vanilla's DANGER_ types): his box may brush it, contact.brush_chance of its HP, a chance (at 1 HP a death's chance). */
    public static double brushS(ClaudeEntity g, double hp) { if (hp <= 0) return 0; double ch = Weights.w("contact.brush_chance", 0.1); return g == null ? ch * hp * Weights.w("contact.hp_s", 4) : Decide.hpS(g, 0, ch * hp, hp); }

    /**
     * A hit with no mob or shot behind it (ClaudeEntity.hurt, every hit that took HP): the block he touched that dealt it goes on his
     * record. Which block: one whose name the damage type carries (the floor or one in his box); else the one block his body is in. Vanilla's own block types are left to the class read.
     * Not sure which (two in his box, no name): nothing is written, it's said why.
     */
    public static void hit(ClaudeEntity g, DamageSource src, float amount, float lost) {
        if (g.level().isClientSide || lost <= 0 || src.getEntity() != null || src.getDirectEntity() != null) return;
        if (src.is(DamageTypeTags.IS_FALL) || src.is(DamageTypeTags.IS_DROWNING) || src.is(DamageTypes.LAVA) || src.is(DamageTypes.ON_FIRE) || src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.STARVE)
            || src.is(DamageTypes.FELL_OUT_OF_WORLD) || src.is(DamageTypes.WITHER) || src.is(DamageTypes.MAGIC) || src.is(DamageTypes.CRAMMING) || src.is(DamageTypes.FLY_INTO_WALL) || src.is(DamageTypes.LIGHTNING_BOLT)
            || src.is(DamageTypes.DRY_OUT) || src.is(DamageTypes.OUTSIDE_BORDER) || src.is(DamageTypes.GENERIC_KILL) || src.is(DamageTypes.FREEZE)
            || src.is(net.neoforged.neoforge.common.Tags.DamageTypes.IS_POISON) || src.is(net.neoforged.neoforge.common.Tags.DamageTypes.IS_WITHER) /* (NeoForge's own type for a poison tick, no MAGIC by its key: a witch's poison put "spruce trapdoor" on his record for good, rr-audit 18:32:57 12-21, stage 2859) */) return; // (no block's touch: a fall, his air, lava's own read, burning on, hunger, an effect, the world)
        if (src.is(DamageTypes.SWEET_BERRY_BUSH) || src.is(DamageTypes.CACTUS) || src.is(DamageTypes.HOT_FLOOR) || src.is(DamageTypes.IN_FIRE) || src.is(DamageTypes.CAMPFIRE) || src.is(DamageTypes.STALAGMITE)) return; // (vanilla's block types name blocks his class read knows already; one with none of them in his box is no block to learn, the grass a stage's berry-bush hit found him in, 2909. What learning is for: a type the game ties to no block he knows, a mod's own)
        var lv = g.level(); var bb = g.getBoundingBox().deflate(1.0E-5); Map<Block, BlockPos> cellOf = new LinkedHashMap<>(); // (the blocks his body's cells hold, the game's entityInside reach: each kind's first cell)
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(bb.minX, bb.minY, bb.minZ), BlockPos.containing(bb.maxX, bb.maxY, bb.maxZ))) { BlockState s = lv.getBlockState(q); if (s.isAir() || s.getBlock() instanceof LiquidBlock) continue; cellOf.putIfAbsent(s.getBlock(), q.immutable()); }
        Set<Block> in = cellOf.keySet();
        BlockPos fp = BlockPos.containing(g.getX(), g.getY() - 0.2, g.getZ()); Block floor = lv.getBlockState(fp).getBlock();
        String msg = src.getMsgId().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", ""); // (the damage type's own name: a mod's thorn bush says what it is)
        Block b = null; boolean on = false; BlockPos where = null;
        if (named(floor, msg) && in.stream().noneMatch(x -> named(x, msg))) { b = floor; on = true; where = fp; }
        else { for (Block x : in) if (named(x, msg)) { b = x; break; } if (b == null && in.size() == 1) b = in.iterator().next(); if (b != null) where = cellOf.get(b); }
        if (b == null) { ClaudeMod.LOGGER.info("[Claude contact] {} damage ({}) with no mob behind it at {}: not sure which block ({}; on {}), none written (ContactHarm.hit)", String.format("%.1f", amount), src.getMsgId(), g.blockPosition().toShortString(), in.isEmpty() ? "nothing in his cells" : String.join(", ", in.stream().map(ContactHarm::id).toList()), id(floor)); return; }
        boolean[] burns = {false}; boolean read = (on ? hitOfOn(lv, where, b) : hitOf(lv, where, lv.getBlockState(where), burns)) > 0; // (the class or the game knew it already: the record only adds)
        Kind k = of(g).computeIfAbsent(id(b), x -> new Kind()); boolean first = k.hits == 0; k.hits++; k.dmg = Math.max(k.dmg, amount); k.on |= on; known(b, k); save(g, first);
        if (first) ClaudeMod.LOGGER.info("[Claude contact] {} at {} hurt him {} it ({} damage, {}){}: on his record, priced on every way of his from now on (ContactHarm.hit)", id(b), where.toShortString(), on ? "standing on" : "in", String.format("%.1f", amount), src.getMsgId(), read ? ", the game's word or its kind said so already" : "");
        if (first && !read) { g.getNavigation().stop(); ClaudeMod.LOGGER.info("[Claude contact] his walk in hand planned again with {} known (ContactHarm.hit)", id(b)); } // (its way was made with the block read as harmless)
    }
    private static float hitOfOn(BlockGetter lv, BlockPos p, Block b) { BlockState s = lv.getBlockState(p); return s.getBlock() != b ? 0 : b instanceof MagmaBlock ? 1 : hitOf(lv, p, s, new boolean[1]); }
    private static boolean named(Block b, String msg) { String p = BuiltInRegistries.BLOCK.getKey(b).getPath().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", ""); return !msg.isEmpty() && !p.isEmpty() && (msg.contains(p) || p.contains(msg)); }

    /** What his record holds for this block (tests): its most damage a contact, or -1 when nothing. */
    public static double recordForTest(ClaudeEntity g, Block b) { Kind k = of(g).get(id(b)); return k == null ? -1 : k.dmg; }
    /** Drops a block from his record and the planners' read (a stage's leftovers). */
    public static void forgetForTest(ClaudeEntity g, Block b) { of(g).remove(id(b)); KNOWN.remove(b); }
    /** His record and the planners' read emptied (the stage harness, each stage: memory-only under tests, the last stage's blocks are not this one's). */
    public static void resetForTest(ClaudeEntity g) { BOTS.remove(bot(g)); KNOWN.clear(); }
}
