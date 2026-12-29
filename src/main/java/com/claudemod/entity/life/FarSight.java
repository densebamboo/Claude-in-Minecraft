package com.claudemod.entity.life;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import com.claudemod.director.PlaceCard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * His far sight, by line of sight only (the user, 2026-10-30 16:58: "he should have a line of sight at a 20 chunk render distance,
 * quake pro fov"). Live 16:55 in the Nether: "do you see any fortresses?" got "just dark and netherrack", and "im looking at one"
 * got "where? i'm not seeing it from here": a fortress was in view, and his block senses stopped at 20.
 *
 * The view is Perception's own (FOV_V 110, 16:9, RENDER 320: one set of numbers for mobs and blocks). Minecraft's FOV option is the
 * VERTICAL angle (GameRenderer's projection takes it as fovy), so Quake Pro is 110 up and down and about 137 across at 16:9.
 * Reach: 320 in the Overworld and the End (the terrain fog ends at the render distance); in the Nether vanilla's fog ends at
 * min(render distance, 192) / 2 = 96 blocks (FogRenderer: Nether effects are foggy), so that is all a player sees there at 20 chunks.
 * Only loaded chunks can be cast into (he is a player in the player list, so what's loaded round him is what a client is sent); a ray
 * that runs into an unloaded chunk stops there and is counted, never guessed past.
 *
 * What stops a ray: its first solid hit (a full block, or a part block whose shape the ray crosses). Air, water (see-through, as in
 * Perception.clear), glass, fences and grass go on; two layers of leaves are seen through, the third stops it (a forest is a wall);
 * lava stops it (an opaque surface: nothing under a lava lake is seen). Never a block behind another block.
 *
 * A scan, every 3 s: a coarse fan (24 x 14, angle-even over the frustum, shifted each scan along a Halton sequence so four scans
 * fill a grid four times finer), then a 5 x 5 fan round each landmark hit (up to 4) for its extent. A careful look (asked "do you
 * see any?", or pointed to) is one dense fan (64 x 36). Each hit of a structure's own block goes on his sightings (Perception.Sighting:
 * the cells he saw, never the server's structure data).
 */
public final class FarSight {
    private FarSight() {}

    public static final int SCAN_EVERY = 60; // 3 s
    static final int FAN_W = 24, FAN_H = 14, DENSE_W = 64, DENSE_H = 36, REFINE = 5, REFINE_HITS = 4;
    static final double HALF_YAW = Math.atan(Perception.TAN_H), HALF_PITCH = Math.atan(Perception.TAN_V);
    static final int MERGE = 24; // a cell of the same kind within this of a sighting is more of it
    public static final long BUDGET_NS = 10_000_000L; // a scan over 10 ms is logged (2 ms printed every 3 s facing any open view: 0.05 ms a tick on average, the real spikes buried)

    /** How far one sees there: 320 (20 chunks), or the Nether's fog at 96. */
    public static double reach(ServerLevel level) { return level.dimensionType().effectsLocation().equals(net.minecraft.world.level.dimension.BuiltinDimensionTypes.NETHER_EFFECTS) ? Math.min(Perception.RENDER, 192) * 0.5 : Perception.RENDER; }
    /** How far his eyes get now, through all the game puts before a player's (FogRenderer.setupFog): lava, powder snow, blindness, the warden's darkness, water till he's used to it, and the dragon's fog. */
    public static double reach(ClaudeEntity g) {
        double all = reach(g.serverLevel()); if (com.claudemod.body.Hud.fog(g)) all = Math.min(all, 96); if (g.isEyeInFluid(net.minecraft.tags.FluidTags.LAVA)) return g.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE) ? 5 : 1; if (g.level().getBlockState(BlockPos.containing(g.getEyePosition())).is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) return 2;
        var blind = g.getEffect(net.minecraft.world.effect.MobEffects.BLINDNESS); if (blind != null) return blind.isInfiniteDuration() ? 5 : net.minecraft.util.Mth.lerp(Math.min(1, blind.getDuration() / 20.0), all, 5); var dark = g.getEffect(net.minecraft.world.effect.MobEffects.DARKNESS); if (dark != null) return net.minecraft.util.Mth.lerp(dark.getBlendFactor(g, 1), all, 15);
        if (!g.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)) return all; int t = g.waterSight; double used = Math.min(1, t / 100.0) * 0.6 + net.minecraft.util.Mth.clamp((t - 100) / 500.0, 0, 1) * 0.4; return Math.min(all, 96 * Math.max(0.25, used) * (g.level().getBiome(g.blockPosition()).is(net.minecraft.tags.BiomeTags.HAS_CLOSER_WATER_FOG) ? 0.85 : 1));
    }

    /** That land is there now. `isLoaded` says yes to land still on its way in too, and the server waits for that: 3.3 s in one tick (12-23, stage 3128). */
    public static boolean there(ServerLevel level, int cx, int cz) { return level.getChunkSource().getChunkNow(cx, cz) != null; }
    /** The land a step from there takes in is, with what the game reads round a body on it. On land that isn't, a player's own game stands still. */
    public static boolean there(net.minecraft.world.level.Level level, net.minecraft.world.phys.Vec3 at, net.minecraft.world.phys.Vec3 step) { double x = Math.copySign(3, step.x), z = Math.copySign(3, step.z); return there(level, BlockPos.containing(at.x - x, 0, at.z - z), BlockPos.containing(at.x + step.x + x, 0, at.z + step.z + z)); }
    public static boolean there(net.minecraft.world.level.Level level, BlockPos p) { return !level.isOutsideBuildHeight(p) && there(level, p, p); }
    /** All the land from there to there is. To ask before any read of a block that isn't right where he stands: Level.isLoaded says yes as soon as it's ordered, and the server waits all the same (Guard.waits). */
    public static boolean there(net.minecraft.world.level.Level level, BlockPos a, BlockPos b) {
        if (!(level instanceof ServerLevel s)) return true;
        for (int x = Math.min(a.getX(), b.getX()) >> 4; x <= Math.max(a.getX(), b.getX()) >> 4; x++) for (int z = Math.min(a.getZ(), b.getZ()) >> 4; z <= Math.max(a.getZ(), b.getZ()) >> 4; z++) if (!there(s, x, z)) return false;
        return true;
    }

    // ---- the ray ----
    public static final int HIT = 0, OPEN = 1, UNLOADED = 2, LAVA = 3;
    /** A ray's end: the cell and block it stopped on (HIT, LAVA), or where it ran out (OPEN: past its reach or out of the world; UNLOADED: an unloaded chunk). */
    public record Ray(BlockPos cell, BlockState state, double dist, int end) {}

    static double next(int c, int s, double o, double d) { return s > 0 ? (c + 1 - o) / d : s < 0 ? (c - o) / d : Double.MAX_VALUE; }
    /**
     * The first thing he sees along dir (unit) from `from`, out to max: a cell-by-cell walk (Amanatides-Woo) on the loaded chunks'
     * sections, an all-air 16-cube crossed in one jump (the sky, the open Nether: a ray costs its sections there, not its cells).
     */
    public static Ray cast(ServerLevel level, Vec3 from, Vec3 dir, double max) { return cast(level, from, dir, max, null); }
    /** The same, with a scan's own chunk cache (its rays cross the same chunks). */
    static Ray cast(ServerLevel level, Vec3 from, Vec3 dir, double max, Map<Long, LevelChunk> cache) {
        double dx = dir.x, dy = dir.y, dz = dir.z;
        int x = Mth.floor(from.x), y = Mth.floor(from.y), z = Mth.floor(from.z);
        int sx = dx > 0 ? 1 : dx < 0 ? -1 : 0, sy = dy > 0 ? 1 : dy < 0 ? -1 : 0, sz = dz > 0 ? 1 : dz < 0 ? -1 : 0;
        double tdx = sx == 0 ? Double.MAX_VALUE : Math.abs(1 / dx), tdy = sy == 0 ? Double.MAX_VALUE : Math.abs(1 / dy), tdz = sz == 0 ? Double.MAX_VALUE : Math.abs(1 / dz);
        double tmx = next(x, sx, from.x, dx), tmy = next(y, sy, from.y, dy), tmz = next(z, sz, from.z, dz);
        int minY = level.getMinBuildHeight(), maxY = level.getMaxBuildHeight();
        int ccx = Integer.MIN_VALUE, ccz = Integer.MIN_VALUE; LevelChunk ch = null; LevelChunkSection[] secs = null;
        Vec3 end = from.add(dir.scale(max)); int leaves = 0; double t = 0; boolean step = true; // (the eye's own cell: stepped out of first)
        for (int guard = (int) (max * 3) + 8; guard > 0; guard--) {
            if (step) { if (tmx < tmy && tmx < tmz) { x += sx; t = tmx; tmx += tdx; } else if (tmy < tmz) { y += sy; t = tmy; tmy += tdy; } else { z += sz; t = tmz; tmz += tdz; } }
            step = true;
            if (t > max) break;
            if (y < minY || y >= maxY) { if (y < minY && sy <= 0 || y >= maxY && sy >= 0) break; continue; } // (out of the world, heading further out)
            int cx = x >> 4, cz = z >> 4;
            if (cx != ccx || cz != ccz) { ccx = cx; ccz = cz; ch = cache == null ? level.getChunkSource().getChunkNow(cx, cz) : cache.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(cx, cz), k -> level.getChunkSource().getChunkNow(net.minecraft.world.level.ChunkPos.getX(k), net.minecraft.world.level.ChunkPos.getZ(k))); if (ch == null) return new Ray(new BlockPos(x, y, z), null, t, UNLOADED); secs = ch.getSections(); }
            int si = ch.getSectionIndex(y); if (si < 0 || si >= secs.length) continue;
            LevelChunkSection sec = secs[si];
            if (sec.hasOnlyAir()) { // out of this 16-cube in one go: the cell just past where the ray leaves it
                int bx = x & ~15, by = y & ~15, bz = z & ~15;
                double ex = sx > 0 ? (bx + 16 - from.x) / dx : sx < 0 ? (bx - from.x) / dx : Double.MAX_VALUE;
                double ey = sy > 0 ? (by + 16 - from.y) / dy : sy < 0 ? (by - from.y) / dy : Double.MAX_VALUE;
                double ez = sz > 0 ? (bz + 16 - from.z) / dz : sz < 0 ? (bz - from.z) / dz : Double.MAX_VALUE;
                double te = Math.min(ex, Math.min(ey, ez)); if (te > max) break;
                Vec3 q = from.add(dir.scale(te));
                x = te == ex ? (sx > 0 ? bx + 16 : bx - 1) : Mth.clamp(Mth.floor(q.x), bx, bx + 15);
                y = te == ey && te != ex ? (sy > 0 ? by + 16 : by - 1) : Mth.clamp(Mth.floor(q.y), by, by + 15);
                z = te == ez && te != ex && te != ey ? (sz > 0 ? bz + 16 : bz - 1) : Mth.clamp(Mth.floor(q.z), bz, bz + 15);
                t = te; tmx = next(x, sx, from.x, dx); tmy = next(y, sy, from.y, dy); tmz = next(z, sz, from.z, dz); step = false;
                continue;
            }
            BlockState s = sec.getBlockState(x & 15, y & 15, z & 15);
            if (s.isAir()) continue;
            if (s.getFluidState().is(FluidTags.LAVA)) return new Ray(new BlockPos(x, y, z), s, t, LAVA);
            if (s.getBlock() instanceof LiquidBlock) continue; // (water: see-through)
            boolean mark = isSign(s);
            if (!mark && s.is(BlockTags.LEAVES)) { if (++leaves >= 3) return new Ray(new BlockPos(x, y, z), s, t, HIT); continue; }
            BlockPos p = new BlockPos(x, y, z);
            VoxelShape sh = mark ? s.getShape(level, p) : Perception.stops(s, level, p);
            if (sh.isEmpty()) continue;
            if (sh != Shapes.block() && sh.clip(from, end, p) == null) continue; // (a part block the ray goes by)
            return new Ray(p, s, t, HIT);
        }
        return new Ray(null, null, max, OPEN);
    }

    /** His own view of that cell now: a ray from his eye (any way he could turn his head) whose first hit is that cell, to its middle or an open face; null when something stands between, or it's past his reach. */
    public static Ray seeCell(ClaudeEntity g, ServerLevel level, BlockPos cell) {
        Vec3 eye = g.getEyePosition(), c = Vec3.atCenterOf(cell); double reach = reach(g);
        List<Vec3> pts = new ArrayList<>(); pts.add(c);
        for (Direction d : Direction.values()) { BlockPos n = cell.relative(d); if (!level.getBlockState(n).canOcclude()) pts.add(c.add(d.getStepX() * 0.45, d.getStepY() * 0.45, d.getStepZ() * 0.45)); }
        for (Vec3 pt : pts) {
            Vec3 v = pt.subtract(eye); double len = v.length(); if (len > reach || len < 1e-3) continue;
            Ray r = cast(level, eye, v.scale(1 / len), Math.min(reach, len + 1.0));
            if ((r.end() == HIT || r.end() == LAVA) && cell.equals(r.cell())) return r;
        }
        return null;
    }

    // ---- what a block tells a player ----
    /** A block that says what it's part of: the structure key it's a sign of (strong: it starts a sighting; sure: no doubt what it is), and the kinds a weak one only adds to. */
    record Sign(String id, String label, boolean strong, boolean sure, String[] extend, boolean house, int ctx) {}
    private static final Sign NONE = new Sign(null, null, false, false, new String[0], false, 0);
    private static final Map<Block, Sign> SIGNS = new IdentityHashMap<>();
    static Sign strong(String id, String label, boolean sure) { return new Sign(id, label, true, sure, new String[0], false, 0); }
    static Sign weak(String label, boolean house, String... extend) { return new Sign(null, label, false, false, extend, house, 0); }
    static Sign base(BlockState s) {
        Block bl = s.getBlock(); Sign got = SIGNS.get(bl);
        if (got == null) { got = classify(bl); SIGNS.put(bl, got); }
        return got;
    }
    static boolean isSign(BlockState s) { return base(s) != NONE; }
    static Sign classify(Block bl) {
        String b = BuiltInRegistries.BLOCK.getKey(bl).getPath(); BlockState s = bl.defaultBlockState(); String nice = b.replace('_', ' ');
        if (b.startsWith("nether_brick") || b.equals("cracked_nether_bricks") || b.equals("chiseled_nether_bricks")) return strong("fortress", "nether brick", true);
        if (bl == Blocks.NETHER_WART || bl == Blocks.SOUL_SAND) return weak(nice, false, "fortress");
        if (b.contains("polished_blackstone") || b.contains("blackstone_brick") || b.equals("gilded_blackstone") || b.startsWith("blackstone_")) return strong("bastion_remnant", nice, true);
        if (bl == Blocks.BLACKSTONE || bl == Blocks.GOLD_BLOCK) return weak(nice, false, "bastion_remnant", "ruined_portal");
        if (s.is(BlockTags.RAILS)) return strong("mineshaft", "rails", true);
        if (bl == Blocks.COBWEB) return strong("mineshaft", "cobwebs", false);
        if (bl == Blocks.TRIAL_SPAWNER || bl == Blocks.VAULT) return strong("trial_chambers", nice, true);
        if (b.contains("tuff_brick") || b.startsWith("polished_tuff") || b.equals("chiseled_tuff")
                || b.contains("copper") && !b.contains("ore") && !b.startsWith("raw") && !b.contains("lightning")) return new Sign("trial_chambers", nice, true, true, new String[0], true, 4); // (deep down only: sign())
        if (bl == Blocks.REINFORCED_DEEPSLATE) return strong("ancient_city", nice, true);
        if (b.startsWith("deepslate_brick") || b.startsWith("deepslate_tile") || b.startsWith("cracked_deepslate") || b.equals("chiseled_deepslate")) return new Sign("ancient_city", nice, true, true, new String[0], true, 4); // (deep down only: sign())
        if (bl == Blocks.SOUL_LANTERN) return new Sign("ancient_city", nice, true, false, new String[0], false, 3);
        if (b.contains("prismarine") || bl == Blocks.SEA_LANTERN || bl == Blocks.WET_SPONGE) return strong("monument", nice, true);
        if (b.startsWith("purpur") || b.startsWith("end_stone_brick") || bl == Blocks.END_ROD) return strong("end_city", nice, true);
        if (bl == Blocks.CHISELED_SANDSTONE || bl == Blocks.BLUE_TERRACOTTA) return strong("desert_pyramid", nice, false);
        if (b.startsWith("mossy_cobblestone")) return strong("jungle_pyramid", "mossy cobblestone", false);
        if (bl == Blocks.CRYING_OBSIDIAN) return strong("ruined_portal", "crying obsidian", true);
        if (bl == Blocks.OBSIDIAN) return strong("obsidian", "obsidian", false);
        if (bl == Blocks.NETHER_PORTAL) return strong("nether_portal", "a lit nether portal", true);
        if (bl == Blocks.BONE_BLOCK) return new Sign("fossil", "bone blocks", true, true, new String[0], false, 2);
        if (bl == Blocks.END_PORTAL_FRAME || b.startsWith("infested")) return strong("stronghold", nice, true);
        if (b.contains("stone_brick") && !b.contains("deepslate") && !b.contains("end_stone") && !b.contains("mud")) return new Sign("stronghold", nice, false, false, new String[] {"stronghold", "ocean_ruin", "trail_ruins"}, false, 1);
        if (bl == Blocks.SUSPICIOUS_GRAVEL) return strong("trail_ruins", "suspicious gravel", false);
        if (bl == Blocks.BELL) return strong("village", "a bell", true);
        if (bl == Blocks.HAY_BLOCK || bl == Blocks.DIRT_PATH || bl == Blocks.COMPOSTER || bl == Blocks.LECTERN || bl == Blocks.SMOKER || bl == Blocks.BLAST_FURNACE || bl == Blocks.BARREL
                || bl == Blocks.CARTOGRAPHY_TABLE || bl == Blocks.FLETCHING_TABLE || bl == Blocks.GRINDSTONE || bl == Blocks.SMITHING_TABLE || bl == Blocks.STONECUTTER || bl == Blocks.LOOM) return strong("village", nice, false);
        if (s.is(BlockTags.PLANKS)) return weak(nice, true, "village", "mineshaft");
        if (s.is(BlockTags.WOODEN_DOORS) || s.is(BlockTags.BEDS) || s.is(BlockTags.WOODEN_STAIRS) || s.is(BlockTags.WOODEN_SLABS) || bl == Blocks.GLASS_PANE || s.is(BlockTags.WOOL) || s.is(BlockTags.WOOL_CARPETS) || bl == Blocks.LANTERN) return weak(nice, true, "village");
        if (s.is(BlockTags.WOODEN_FENCES)) return weak(nice, false, "mineshaft", "village");
        if (s.is(BlockTags.CROPS) || bl == Blocks.FARMLAND || bl == Blocks.TORCH || bl == Blocks.WALL_TORCH || s.is(BlockTags.TERRACOTTA) || bl == Blocks.CUT_SANDSTONE || bl == Blocks.SMOOTH_SANDSTONE) return weak(nice, false, "village", "desert_pyramid");
        if (bl == Blocks.COBBLESTONE) return weak(nice, false, "village", "jungle_pyramid");
        if (bl == Blocks.TRIPWIRE || bl == Blocks.LEVER || bl == Blocks.DISPENSER) return weak(nice, false, "jungle_pyramid");
        if (bl == Blocks.SPAWNER) return weak("a spawner", false, "fortress", "mineshaft", "stronghold");
        if (bl == Blocks.IRON_BARS) return weak(nice, false, "stronghold");
        return NONE;
    }
    /** The sign at that cell, with what the place says (stone bricks deep down: a stronghold; bone blocks: the Nether's fossils or the Overworld's). */
    static Sign sign(ServerLevel level, BlockPos p, BlockState st) {
        Sign s = base(st); if (s == NONE) return null;
        boolean nether = level.dimension() == Level.NETHER, over = level.dimension() == Level.OVERWORLD;
        if (s.ctx == 1) return over && p.getY() < 30 ? strong("stronghold", s.label, false) : weak(s.label, false, s.extend);
        if (s.ctx == 2) return strong(nether ? "nether_fossil" : "fossil", s.label, true);
        if (s.ctx == 3) return deep(level, p) ? strong("ancient_city", s.label, false) : null;
        if (s.ctx == 4) return deep(level, p) ? strong(s.id, s.label, s.sure) : weak(s.label, true, "village");
        if (over && ("monument".equals(s.id) || "mineshaft".equals(s.id)) && p.getY() >= level.getSeaLevel()) return null; // under the sea and under the ground they lie; up in the open their blocks are a build's (rr-audit 12-20: dark prismarine at y 94 and 133 "an ocean monument", a village's rails at 65 and cobwebs at 83-132 "a mineshaft"). shortcut: a badlands mineshaft out on its mesa reads as none; let its biome in if one is ever missed // up here a building's blocks, a village's or a player's: rr-audit 02:24:54 12-20, a village's deepslate bricks at y 73-94 read as "an ancient city", a warden lesson and the deep dark's flee over and over
        return s;
    }
    /** Where an ancient city or a trial chamber can be: the Overworld under y 0, in the deepslate (a player reads the place, not one block). */
    static boolean deep(ServerLevel level, BlockPos p) { return level.dimension() == Level.OVERWORLD && p.getY() < 0; }
    /** What he'd call it: "a fortress". */
    public static String kindName(String id) {
        if (id == null) return "something";
        return switch (id) {
            case "fortress" -> "a fortress"; case "bastion_remnant" -> "a bastion"; case "mineshaft" -> "a mineshaft"; case "trial_chambers" -> "a trial chamber";
            case "ancient_city" -> "an ancient city"; case "monument" -> "an ocean monument"; case "end_city" -> "an end city"; case "desert_pyramid" -> "a desert temple";
            case "jungle_pyramid" -> "a jungle temple"; case "ruined_portal" -> "a ruined portal"; case "obsidian" -> "a portal frame, or lava that met water";
            case "nether_portal" -> "a nether portal"; case "nether_fossil" -> "a nether fossil"; case "fossil" -> "a fossil"; case "stronghold" -> "a stronghold";
            case "trail_ruins" -> "trail ruins"; case "village" -> "a village"; default -> id.replace('_', ' ');
        };
    }
    /** The kind a word names ("fortress", "bastions", "the temple"), "*" for the one they pointed at ("landmark", "structure"), or null. */
    public static String kindWord(String text) {
        if (text == null) return null; String t = text.toLowerCase(Locale.ROOT);
        if (t.matches(".*\\bfortress(es)?\\b.*") || t.matches(".*\\bnether bricks?\\b.*")) return "fortress";
        if (t.matches(".*\\bbastions?\\b.*")) return "bastion_remnant";
        if (t.matches(".*\\bvillages?\\b.*")) return "village";
        if (t.matches(".*\\btemples?\\b.*") || t.matches(".*\\bpyramids?\\b.*")) return "temple";
        if (t.matches(".*\\bmonuments?\\b.*")) return "monument";
        if (t.matches(".*\\bmineshafts?\\b.*")) return "mineshaft";
        if (t.matches(".*\\bstrongholds?\\b.*")) return "stronghold";
        if (t.matches(".*\\btrial chambers?\\b.*")) return "trial_chambers";
        if (t.matches(".*\\bancient city\\b.*")) return "ancient_city";
        if (t.matches(".*\\bend city\\b.*")) return "end_city";
        if (t.matches(".*\\bportals?\\b.*")) return "portal";
        if (t.matches(".*\\b(landmark|structure|the one (they|you) pointed( at)?|where they (were )?look(ed|ing))\\b.*")) return "*";
        return null;
    }
    /** A sighting's id answers to that kind word ("temple": either temple; "portal": a lit portal, a ruined one, obsidian; "*": any). */
    public static boolean kindMatches(String kind, String id) {
        if (kind == null || kind.equals("*")) return true;
        return switch (kind) {
            case "temple" -> id.equals("desert_pyramid") || id.equals("jungle_pyramid");
            case "portal" -> id.equals("nether_portal") || id.equals("ruined_portal") || id.equals("obsidian");
            default -> id.equals(kind) || id.startsWith(kind);
        };
    }

    // ---- what he has seen, as he saw it ----
    private static Map<UUID, java.util.Set<Long>> passed; // weak signs that joined nothing, and his own builds: not looked at again till the next minute (static: fields added live start null)
    private static Map<UUID, ArrayList<long[]>> houseCells; // building blocks seen out in the world (planks, doors, beds, panes), not yet a building: cell, tick
    private static Map<UUID, Integer> made; // (tests) new sightings logged
    /** Structure blocks close by he looked for and couldn't see from this spot and facing: not again till he turns, moves or 5 s pass (the 64 checks a second go on to the next ones). */
    static final class Misses { final java.util.Set<Long> cells = new java.util.HashSet<>(); Vec3 eye = Vec3.ZERO, look = Vec3.ZERO; int tick; }
    private static Map<UUID, Misses> misses;
    static java.util.Set<Long> misses(ClaudeEntity g) {
        if (misses == null) misses = new HashMap<>();
        Misses m = misses.computeIfAbsent(g.getUUID(), k -> new Misses()); Vec3 eye = g.getEyePosition(), look = g.getViewVector(1f);
        if (m.eye.distanceToSqr(eye) > 1 || m.look.dot(look) < 0.94 || g.tickCount - m.tick > 100 || m.tick > g.tickCount || m.cells.size() > 8192) { m.cells.clear(); m.eye = eye; m.look = look; m.tick = g.tickCount; } // (moved a block, turned 20 degrees, 5 s on: looked at afresh)
        return m.cells;
    }
    static java.util.Set<Long> passed(ClaudeEntity g) { if (passed == null) passed = new HashMap<>(); return passed.computeIfAbsent(g.getUUID(), k -> new java.util.HashSet<>()); }
    public static int newSightings(ClaudeEntity g) { return made == null ? 0 : made.getOrDefault(g.getUUID(), 0); }
    /** His own builds: his house, farm, mine, stations and chests are his, not a village's. */
    /** Deep under the ground over it (village.underground_depth below the surface there): a mine's or a mineshaft's, never a village house. */
    public static boolean underground(ServerLevel l, BlockPos p) { return there(l, p) && depth(l, p) > Weights.w("village.underground_depth", 8); }
    /**
     * How far under the ground p is, as a player reads it: the top over it (the heightmap) less its y, but 0 under a roof, not rock:
     * 3 or fewer solid blocks over it (a roof, a floor or two), or open sky at its own level within 2 (a doorway under a tall wall).
     * rr-audit 02:25-02:29 12-20: in a village's tall houses, roofs 10 up read as "9 / 11 / 12 under the surface", walk.out planned to
     * the sky over the roofs.
     */
    public static int depth(ServerLevel l, BlockPos p) {
        var hm = net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; int top = l.getHeight(hm, p.getX(), p.getZ()), d = top - p.getY(), n = 0;
        if (d <= 0) return 0;
        BlockPos.MutableBlockPos q = p.mutable();
        for (int y = p.getY() + 1; y < top && n <= 3; y++) { var s = l.getBlockState(q.setY(y)); if (s.blocksMotion() && !(s.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock)) n++; }
        if (n <= 3) return 0;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { BlockPos c = p.offset(dx, 0, dz); if (there(l, c) && l.getHeight(hm, c.getX(), c.getZ()) <= c.getY() + 1) return 0; }
        return d;
    }
    static boolean own(ClaudeEntity g, BlockPos p) {
        return g.house != null && g.house.touches(p) || g.farm != null && g.farm.touches(p) || g.myStations.contains(p) || g.storageChests.contains(p) || com.claudemod.director.ClaudeLife.ownMine(g, p);
    }
    static boolean known(ClaudeEntity g, BlockPos p) {
        if (passed(g).contains(p.asLong())) return true;
        for (Perception.Sighting s : Perception.sightList(g)) if (s.cells.contains(p)) return true;
        return false;
    }
    /**
     * A block of a structure he saw at p: onto the sighting it belongs to (the same kind within 24), else a new sighting if it's a
     * strong sign, logged once. A weak one only adds to a sighting of a kind it's part of; building blocks out in the world
     * (planks, doors, beds, panes) make a building once 3 are seen within 8 of each other. Returns the sighting, or null.
     */
    static Perception.Sighting addSeen(ClaudeEntity g, ServerLevel level, BlockPos p, BlockState st, double dist, String how) {
        stands(g, p, st); Sign sg = sign(level, p, st); if (sg == null) return null;
        p = p.immutable();
        if (own(g, p)) { passed(g).add(p.asLong()); return null; }
        List<Perception.Sighting> list = Perception.sightList(g); var dim = level.dimension(); int now = g.tickCount;
        Perception.Sighting best = null; double bd = Double.MAX_VALUE;
        for (Perception.Sighting s : list) { // (near first, then of what kind: with a long record of villages each plank of a hall was asked for its depth once for every one of them, 97 ms a scan; main, 12-28 16:36, stage 3613)
            double d; if (s.dim() != dim || (d = com.claudemod.director.Structures.distSqrTo(s.seen(), p)) > MERGE * MERGE || d >= bd) continue;
            boolean fits = sg.strong ? s.id().equals(sg.id) : java.util.Arrays.asList(sg.extend).contains(s.id()) && !(s.id().equals("village") && underground(level, p)); // (a mineshaft's planks under a village are no part of it)
            if (fits) { bd = d; best = s; }
        }
        if (best != null) { best.add(p, now); if (sg.strong && !best.sure && (sg.sure || buildingOnly(best) && weight(g, best) == 0)) { best.sure = sg.sure; best.block = sg.label; } return best; } // (a village's path, hay or job block among walls: a sign of the village itself, no longer "a building only"; by his own chests only a sure one says so: rr-audit 17:57 12-21, 191 blocks of a village still "no village path seen", stage 2845)
        String id = sg.id, label = sg.label; boolean sure = sg.sure; List<BlockPos> with = new ArrayList<>();
        if (!sg.strong) {
            if (!sg.house || underground(level, p)) { passed(g).add(p.asLong()); return null; }
            if (Owners.at(level, p) != null) { passed(g).add(p.asLong()); return null; } // (a player's own building: theirs, no village's; request bench 59, "maybe a village" off their hut) // (deep under the ground: a mine's or a mineshaft's, no village house; live 02:06-05:28 11-12 a mineshaft's planks at y 19-25 read as six villages, stage 1595)
            if (houseCells == null) houseCells = new HashMap<>();
            var hc = houseCells.computeIfAbsent(g.getUUID(), k -> new ArrayList<>());
            hc.removeIf(e -> now - e[1] > 20 * 60 || e[1] > now);
            boolean had = false; for (long[] e : hc) if (e[0] == p.asLong()) had = true;
            if (!had) hc.add(new long[] {p.asLong(), now});
            for (long[] e : hc) { BlockPos q = BlockPos.of(e[0]); if (Math.max(Math.abs(q.getX() - p.getX()), Math.max(Math.abs(q.getY() - p.getY()), Math.abs(q.getZ() - p.getZ()))) <= 8) with.add(q); }
            if (with.size() < 3) return null;
            for (BlockPos q : with) hc.removeIf(e -> e[0] == q.asLong());
            id = "village"; label = sg.label + " (a building)"; sure = false;
        }
        Perception.Sighting s = new Perception.Sighting(id, dim, p, now, label, sure);
        for (BlockPos q : with) s.add(q, now);
        list.add(s); if (list.size() > 512) list.remove(0);
        if (made == null) made = new HashMap<>(); made.merge(g.getUUID(), 1, Integer::sum);
        ClaudeMod.LOGGER.info("[Claude sense] saw {} at {} from {}, {} blocks off ({}): {} on record, as much of it as he saw (FarSight.addSeen)", label, p.toShortString(), g.blockPosition().toShortString(), (int) dist, how, kindName(id));
        return s;
    }

    /** Known by the blocks any building is made of, nothing else. */
    static boolean buildingOnly(Perception.Sighting s) { return s.block() != null && s.block().endsWith("(a building)"); }
    /** A villager seen or heard about there: where they live is a village, whatever its houses are built of. Two of them (one may be a player's, or lost), or one by houses that aren't by his own chests. rr-audit 17:56-18:13 12-21: three heard within 14 of him all along, "no bell, villager or village path seen, so no village known there" (stage 2845). */
    static void villager(ClaudeEntity g, ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at); double r = Weights.w("village.villager_blocks", 32); Perception.Sighting near = villageNear(g, level, p, r);
        if (near != null && near.sure) return;
        if ((near == null || weight(g, near) < 0) && Perception.known(g, net.minecraft.world.entity.npc.Villager.class, new net.minecraft.world.phys.AABB(p).inflate(r)).size() < 2) return;
        isVillage(g, level, near, p, "villagers");
    }
    private static Perception.Sighting villageNear(ClaudeEntity g, ServerLevel level, BlockPos p, double r) {
        Perception.Sighting best = null; double bd = r * r;
        for (Perception.Sighting s : Perception.sightList(g)) if (s.dim() == level.dimension() && s.id().equals("village")) { double d = com.claudemod.director.Structures.distSqrTo(s.seen(), p); if (d <= bd) { bd = d; best = s; } }
        return best;
    }
    private static void isVillage(ClaudeEntity g, ServerLevel level, Perception.Sighting near, BlockPos p, String by) {
        String was = near == null ? "nothing on record there" : near.block();
        if (near == null) Perception.sightList(g).add(new Perception.Sighting("village", level.dimension(), p, g.tickCount, by, true)); else { near.sure = true; near.block = by; near.tick = g.tickCount; }
        ClaudeMod.LOGGER.info("[Claude sense] a village by {}: {} (it was: {}) (FarSight.isVillage)", p.toShortString(), by, was);
    }
    private static final Pattern TOLD = Pattern.compile("^(?:(?:hey|hi|yo|ok|okay|bro|dude|man|claude|but|well|no|nah|um|uh|lol)[ ,]+)*(you'?re|you are|ur|we'?re|we are|i'?m|i am|this is|that'?s|there'?s|there is)(?: (?:literally|already|right|still|actually|standing|now|here|just|inside|in|at|by|near|next|to|on|beside|the middle of))* (?:a|the|this|that|some)(?: \\w+)? villages?\\b(.*)$");
    /** "you're in a village": their word is knowledge, where he stands (where he knows them to be, for "i'm in a village"). A question, an if, a "not", a "to the north" isn't. rr-audit 18:13 12-21: told so, and "no village here that i can see" (stage 2846). shortcut: villages only; another kind when a line of theirs needs it. */
    static void told(ClaudeEntity g, ServerPlayer p, ServerLevel level, String low) {
        for (String line : low.split("(?<=[.!?;,])\\s+")) {
            Matcher m = TOLD.matcher(line.trim()); if (!m.find() || line.contains("?")) continue;
            String who = m.group(1); boolean me = who.startsWith("i"), there = who.startsWith("there") || who.startsWith("that");
            if (there && !m.group(2).matches(".*\\b(here|by you|near you|next to you|around you|behind you|in front of you)\\b.*")) continue; // (somewhere else: not where)
            Vec3 at = me ? Whereabouts.believed(g, p) : g.position(); if (at == null) continue;
            BlockPos c = BlockPos.containing(at); isVillage(g, level, villageNear(g, level, c, 48), c, "their word"); return;
        }
    }

    // ---- the scans ----
    /** His last look: when, how many rays, what the rays met (for "what do you see"), its cost. */
    static final class View { List<Named> named = List.of(); final int[] scans = new int[4]; int tick = -100000, rays; long lastNs, maxNs, denseNs; String facing = "", summary = "nothing yet"; double reach; int unloaded; double unloadedAt; Map<Block, Integer>[] land, fresh; double[] to, till; Vec3 from; final List<Vec3> ways = new ArrayList<>(); final List<Double> far = new ArrayList<>(); final Map<BlockPos, Told> told = new java.util.LinkedHashMap<>(); final java.util.Set<BlockPos> met = new java.util.HashSet<>(); final List<Ship> ships = new ArrayList<>(); int lay = -1; }
    private static Map<UUID, View> views;
    /** One block he has seen standing that isn't plain land, and when. off: how far from its own cell it's drawn (a ship; null: it's where it is), go: how it moved, blocks a second (null: not known yet). */
    record Stood(BlockPos at, Block of, long when, Vec3 off, Vec3 go) { boolean aboard(Vec3 cell) { return off != null && Vec3.atCenterOf(at).subtract(off).closerThan(cell, 128); } /* (one ship: its blocks lie by each other, wherever it's drawn) */ }
    private static final Map<String, Map<Long, Stood>> stood = new HashMap<>(); // per bot and world: the latest of it in each cube, the cubes bigger further off (4, 8, 16), what he saw longest ago gone first
    private static Map<Long, Stood> stood(ClaudeEntity g) { return stood.computeIfAbsent(g.getUUID() + "|" + g.level().dimension().location(), k -> new java.util.LinkedHashMap<>(64, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Stood> e) { return size() > 2048; } }); }
    private static void stands(ClaudeEntity g, BlockPos p, BlockState s) {
        if (PlaceCard.land((ServerLevel) g.level(), p, s)) return; double d = p.distSqr(g.blockPosition()); int k = d < 64 * 64 ? 2 : d < 128 * 128 ? 3 : 4;
        stood(g).put(BlockPos.asLong(p.getX() >> k << k, p.getY() >> k << k, p.getZ() >> k << k), new Stood(p.immutable(), s.getBlock(), g.level().getGameTime(), null, null));
    }
    /**
     * Ships: what a mod draws in one place while its blocks lie in another (12-23 02:34, "airship incoming!", and he saw none: its blocks were 20 million off). The land's own blocks never show it, the game's own ray does: such a mod has to
     * hook that one for a player's crosshair, and what it meets then lies nowhere near its line. So the rays of his last look go that way too, a few each tick and none further than it went.
     */
    static void ships(ClaudeEntity g, ServerLevel level) {
        View v = view(g); long now = level.getGameTime();
        for (int n = 0; n < 12 && !v.ways.isEmpty(); n++) {
            Vec3 d = v.ways.remove(v.ways.size() - 1), go = null; double hi = v.far.remove(v.far.size() - 1); BlockHitResult h = elsewhere(g, level, v.from, d, hi); if (h == null) continue; hi = drawn(g, level, v.from, d, hi);
            BlockPos p = h.getBlockPos(); v.met.add(p.immutable()); Vec3 cell = Vec3.atCenterOf(p), at = v.from.add(d.scale(hi)), off = at.subtract(h.getLocation().closerThan(cell, 2) ? h.getLocation() : cell); boolean news = true; long most = 0;
            for (var it = stood(g).values().iterator(); it.hasNext(); ) { Stood s = it.next(); if (!s.aboard(cell)) continue; news = false; long dt = now - s.when; // (the same ship: its blocks lie by these)
                if (dt >= 20 && dt > most) { most = dt; go = off.subtract(s.off).scale(20.0 / dt); } else if (go == null) go = s.go; if (dt >= 100) it.remove(); } // (further back than his last look all round: it's not there any more)
            Block of = level.getBlockState(p).getBlock(); stood(g).put(BlockPos.asLong(p.getX() >> 2 << 2, p.getY() >> 2 << 2, p.getZ() >> 2 << 2), new Stood(BlockPos.containing(at), of, now, off, go));
            if (news) { String s = where(g, BlockPos.containing(at)) + ", of " + com.claudemod.director.Knowledge.id(of); ClaudeMod.LOGGER.info("[Claude sense] a ship, its blocks at {}: {} (FarSight.ships)", p.toShortString(), s); if (g.mind != null) g.mind.event("[world] In your sight now, built of blocks but no part of the land, so it can move: " + s + ".", true); }
        }
    }
    /** How far off it's drawn: only the ray's own length tells. */
    private static double drawn(Entity g, ServerLevel level, Vec3 from, Vec3 d, double hi) { return drawn(g, level, from, d, hi, 0.1); }
    private static double drawn(Entity g, ServerLevel level, Vec3 from, Vec3 d, double hi, double by) { double lo = 0; while (hi - lo > by) { double mid = (lo + hi) / 2; if (elsewhere(g, level, from, d, mid) == null) lo = mid; else hi = mid; } return hi; }
    /** A cell he was told a ship's block in, when, and how that ship lay then (null: he saw too little of it): he means that block by it, whatever else he has looked at since and wherever it's drawn by now. */
    record Told(BlockPos block, long when, Ship lay) { }
    private static BlockPos tell(ClaudeEntity g, BlockPos block, BlockPos seen) { return tell(g, block, seen, false); }
    /** follows: it's only his eyes that go after it, nobody told him anew: a spot by that cell is still as he was told of it. */
    private static BlockPos tell(ClaudeEntity g, BlockPos block, BlockPos seen, boolean follows) { BlockPos cell = cell(g, block, seen); long now = g.level().getGameTime(); var told = view(g).told; told.values().removeIf(t -> now - t.when > 1200); Told had = follows ? told.get(cell) : null; told.put(cell, new Told(block.immutable(), now, had != null && had.block.equals(block) ? had.lay : lay(g, block))); return cell; }
    /** What he sees on the ships within 48 of him: where each block lies, as a click on it goes, and the cell he sees it in, by which it's told and named. */
    public static Map<BlockPos, BlockPos> aboard(ClaudeEntity g, ServerLevel level) {
        long now = level.getGameTime(), t0 = System.nanoTime(); Vec3 eye = g.getEyePosition(); Map<BlockPos, BlockPos> out = new java.util.LinkedHashMap<>();
        var left = new ArrayList<>(stood(g).values().stream().filter(s -> s.off != null && now - s.when < 200 && s.at.closerThan(g.blockPosition(), 48)).toList()); if (left.isEmpty()) return out;
        while (!left.isEmpty()) { Vec3 cell = Vec3.atCenterOf(left.get(0).at).subtract(left.get(0).off); var some = left.stream().filter(s -> s.aboard(cell)).toList(); left.removeAll(some); // (each ship by itself, where it has driven to since)
        var box = net.minecraft.world.phys.AABB.of(net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingPositions(some.stream().map(s -> s.go == null ? s.at : BlockPos.containing(Vec3.atCenterOf(s.at).add(s.go.scale((now - s.when) / 20.0)))).toList()).orElseThrow()).inflate(4); double far = eye.distanceTo(box.getCenter()) + new Vec3(box.getXsize(), box.getYsize(), box.getZsize()).length() / 2; boolean in = box.contains(eye); double wide = Math.PI, high = Math.PI / 2, step = Math.min(0.1, 0.5 / Math.max(1, Math.sqrt(box.distanceToSqr(eye)))); // (of each four blocks one is kept: the rest of it lies round these)
        Vec3 f = in ? new Vec3(1, 0, 0) : box.getCenter().subtract(eye).normalize(), r = f.cross(Math.abs(f.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), u = r.cross(f);
        if (!in) { wide = 0; for (int i = 0; i < 8; i++) wide = Math.max(wide, Math.acos(Math.min(1, new Vec3((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ).subtract(eye).normalize().dot(f)))); high = wide = Math.min(wide, Math.PI / 2); }
        for (double a = -wide; a <= wide; a += step) for (double b = -high; b <= high; b += step) { Vec3 d = dirOf(f, r, u, a, b); BlockHitResult h = elsewhere(g, level, eye, d, far); if (h != null && !out.containsKey(h.getBlockPos())) out.put(h.getBlockPos().immutable(), BlockPos.containing(eye.add(d.scale(drawn(g, level, eye, d, far) + 0.05)))); } }
        out.replaceAll((p, c) -> cell(g, p, c)); view(g).met.addAll(out.keySet()); ClaudeMod.LOGGER.info("[Claude sense] what's on the ships by him: {} blocks, {} ms (FarSight.aboard)", out.size(), (System.nanoTime() - t0) / 1_000_000); return out;
    }
    /** That cell is one he was told a ship's block in, or sees one in now: where that block lies, and the cell it's in by now. null: no ship's. */
    public static Map.Entry<BlockPos, BlockPos> on(ClaudeEntity g, ServerLevel level, BlockPos cell) {
        var now = aboard(g, level); BlockPos by = now.containsKey(cell) ? tell(g, cell, now.get(cell)) : shown(g, cell); if (!by.equals(cell)) return Map.entry(cell, by); /* (it is one of a ship's, as it lies) */ Told t = view(g).told.get(cell); BlockPos p = t == null || !now.containsKey(t.block) && !level.getBlockState(cell).isAir() ? null : t.block; // (it's gone, and a block of the land stands there: that one he means)
        if (p == null) p = now.entrySet().stream().filter(e -> e.getValue().equals(cell)).map(Map.Entry::getKey).min(java.util.Comparator.comparing(q -> !ClaudeEntity.usableBlock(level, q))).orElse(null);
        return p == null ? null : Map.entry(p, tell(g, p, now.getOrDefault(p, cell)));
    }
    /** What he can mean by a cell he names now, till his hands are at it: the block of a ship that's in it this moment, or that he was told there. What drives in after that isn't. */
    public static java.util.function.BiPredicate<BlockPos, BlockPos> meant(ClaudeEntity g) { var lie = List.copyOf(ships(g)); var told = Map.copyOf(view(g).told); return (cell, block) -> block.equals(cell) || told.containsKey(cell) && told.get(cell).block.equals(block) || lie.stream().anyMatch(s -> s.out(Vec3.atCenterOf(block)).distanceToSqr(Vec3.atCenterOf(cell)) < 1); }
    /** Where the block lies that he sees in that cell: the way from a spot he names to what a click there is on, for every tool that takes one. */
    public static BlockPos lies(ClaudeEntity g, BlockPos cell) { var ship = decks(g).isEmpty() ? null : on(g, g.serverLevel(), cell); return ship == null ? cell : ship.getKey(); }
    /** What stands in that cell for him, the land's block or a ship's: for whoever goes over many cells. */
    public static BlockState is(ClaudeEntity g, BlockPos cell) { return g.level().getBlockState(real(g, cell)); }
    /** Where that one lies, with a ship's empty cells right beside its blocks: by how each ship by him lies, asked once a tick and not cell by cell. */
    public static BlockPos real(ClaudeEntity g, BlockPos cell) {
        ServerLevel l = g.serverLevel(); if (ships(g).isEmpty() || !l.getBlockState(cell).isAir()) return cell;
        for (Ship s : ships(g)) { BlockPos p = BlockPos.containing(s.in(Vec3.atCenterOf(cell))); if (!l.getBlockState(p).isAir() || net.minecraft.core.Direction.stream().anyMatch(d -> !l.getBlockState(p.relative(d)).isAir())) return p; } return cell;
    }
    private static List<Ship> ships(ClaudeEntity g) {
        View v = view(g); if (v.lay == g.tickCount) return v.ships; v.lay = g.tickCount; v.ships.clear(); int n = 0;
        for (Stood s : stood(g).values().stream().filter(s -> s.off != null && s.at.closerThan(g.blockPosition(), 48)).sorted(java.util.Comparator.comparingDouble(s -> s.at.distSqr(g.blockPosition()))).toList()) if (n < 6 && v.ships.stream().noneMatch(x -> s.aboard(x.own))) { n++; Ship x = ship(g, g.serverLevel(), s.at); if (x != null) v.ships.add(x); }
        if (v.ships.isEmpty()) v.met.clear(); return v.ships;
    }
    /** A ship's block stands in that cell, and he hasn't seen it: it's behind others. */
    public static boolean hides(ClaudeEntity g, BlockPos cell) {
        BlockPos p = real(g, cell); if (p.equals(cell) || view(g).met.contains(p) || g.level().getBlockState(p).isAir()) return false;
        Vec3 eye = g.getEyePosition(), d = Vec3.atCenterOf(cell).subtract(eye); BlockHitResult h = elsewhere(g, g.serverLevel(), eye, d.normalize(), d.length() + 1); if (h == null || !h.getBlockPos().equals(p)) return true;
        view(g).met.add(p); return false;
    }
    /** Of the ships' blocks he has seen the cells with one of that kind in them. */
    public static List<BlockPos> of(ClaudeEntity g, java.util.function.Predicate<BlockState> kind) { return ships(g).stream().flatMap(s -> view(g).met.stream().filter(p -> Vec3.atCenterOf(p).closerThan(s.own, 128) && kind.test(g.level().getBlockState(p))).map(p -> BlockPos.containing(s.out(Vec3.atCenterOf(p))))).toList(); }
    /** And back: the cell he saw that block in last, or else where its ship has it by now. */
    public static BlockPos shown(ClaudeEntity g, BlockPos block) { return view(g).told.entrySet().stream().filter(e -> e.getValue().block.equals(block)).max(java.util.Comparator.comparingLong(e -> e.getValue().when)).map(Map.Entry::getKey).orElseGet(() -> cell(g, block, block)); }
    /** The cell a ship's block is in, by its middle and not by the side he sees of it: so the spot he's told leads back to that block. seen: when that ship isn't by him. */
    private static BlockPos cell(ClaudeEntity g, BlockPos block, BlockPos seen) { Ship s = lay(g, block); return s == null ? seen : BlockPos.containing(s.out(Vec3.atCenterOf(block))); }
    private static Ship lay(ClaudeEntity g, BlockPos block) { Vec3 mid = Vec3.atCenterOf(block); return ships(g).stream().filter(s -> mid.closerThan(s.own, 128)).findFirst().orElse(null); }
    /** Where he sees that block of a ship by now, that he saw in `cell` a moment ago: it may drive. null: out of his sight. */
    public static BlockPos drives(ClaudeEntity g, ServerLevel level, BlockPos block, BlockPos cell) {
        Vec3 eye = g.getEyePosition();
        for (BlockPos q : BlockPos.withinManhattan(cell, 2, 2, 2)) { Vec3 d = Vec3.atCenterOf(q).subtract(eye); double far = d.length() + 3; d = d.normalize(); BlockHitResult h = elsewhere(g, level, eye, d, far); if (h != null && h.getBlockPos().equals(block)) return tell(g, block, BlockPos.containing(eye.add(d.scale(drawn(g, level, eye, d, far) + 0.05))), true); }
        BlockPos now = g.tickCount % 20 != 0 ? null : aboard(g, level).get(block); return now == null ? null : tell(g, block, now, true); // (lost behind a tree: a look all over it once a second)
    }
    /** Those of them, so far off at most, by kind, nearest first. "": none. */
    public static String aboard(ClaudeEntity g, ServerLevel level, int far, java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> of) {
        Map<String, List<BlockPos>> by = new java.util.LinkedHashMap<>(); BlockPos me = g.blockPosition(); var all = aboard(g, level).entrySet().stream().filter(e -> e.getValue().closerThan(me, far) && of.test(level.getBlockState(e.getKey()))).sorted(java.util.Comparator.comparingDouble(e -> e.getValue().distSqr(me))).toList();
        all.stream().sorted(java.util.Comparator.comparing(e -> ClaudeEntity.usableBlock(level, e.getKey()))).forEach(e -> tell(g, e.getKey(), e.getValue())); /* (two in one cell: the one a click does something with) */ all.forEach(e -> by.computeIfAbsent(com.claudemod.director.Knowledge.id(level.getBlockState(e.getKey()).getBlock()), k -> new ArrayList<>()).add(e.getValue()));
        return String.join("; ", by.entrySet().stream().map(e -> e.getKey() + " " + String.join(", ", e.getValue().stream().distinct().limit(4).map(p -> p.getX() + " " + p.getY() + " " + p.getZ()).toList())).toList());
    }
    /** (tests) those rays now, and how many of them. */
    public static int shipsForTest(ClaudeEntity g, ServerLevel level) { int n = view(g).ways.size(); ships(g, level); return n - view(g).ways.size(); }
    /** Where he has seen a ship's blocks, one of each few, so near that he could be on it. */
    public static List<BlockPos> decks(ClaudeEntity g) { return stood(g).values().stream().filter(s -> s.off != null && s.at.closerThan(g.blockPosition(), 48)).map(Stood::at).toList(); }
    /** What a crosshair is on when that's a ship's: the block as a click on it goes, the point where it's seen, and the cell that's in. */
    public static final class Aboard extends BlockHitResult {
        public final Vec3 seen; public final BlockPos cell;
        public Aboard(BlockHitResult h, Vec3 seen, BlockPos cell) { super(h.getLocation(), h.getDirection(), h.getBlockPos(), h.isInside()); this.seen = seen; this.cell = cell; }
    }
    /** That, looking that way; null: it isn't on a ship. */
    public static Aboard aims(Entity g, ServerLevel level, Vec3 eye, Vec3 way, double far) { BlockHitResult h = elsewhere(g, level, eye, way, far); if (h == null) return null; Vec3 seen = eye.add(way.scale(drawn(g, level, eye, way, far, 0.002))); BlockPos in = BlockPos.containing(seen.add(way.scale(0.05))); return new Aboard(h, seen, g instanceof ClaudeEntity c ? cell(c, h.getBlockPos(), in) : in); }
    /** Where one sees what that hit is on. */
    public static Vec3 seen(net.minecraft.world.phys.HitResult h) { return h instanceof Aboard a ? a.seen : h.getLocation(); }
    public static BlockPos cell(BlockHitResult h) { return h instanceof Aboard a ? a.cell : h.getBlockPos(); }
    /** How a ship lies, turned whatever way: from a spot among its own blocks to where that's seen, and back. By three points of it, each as it lies and as he sees it. */
    public record Ship(Vec3 own, Vec3 seen, Vec3[] in, Vec3[] out) {
        public Vec3 out(Vec3 p) { return seen.add(turn(p.subtract(own), in, out)); }
        public Vec3 in(Vec3 p) { return own.add(turn(p.subtract(seen), out, in)); }
        private static Vec3 turn(Vec3 v, Vec3[] a, Vec3[] b) { return b[0].scale(v.dot(a[0])).add(b[1].scale(v.dot(a[1]))).add(b[2].scale(v.dot(a[2]))); }
        private static Vec3[] axes(Vec3 a, Vec3 b, Vec3 c) { Vec3 x = b.subtract(a).normalize(), z = x.cross(c.subtract(a)).normalize(); return new Vec3[] {x, z.cross(x), z}; }
    }
    /** A block of a ship he keeps his eyes and his hand on, wherever that drives and however it turns: a spot by it lies where it lay among the ship's own blocks, and is seen where they are by now. */
    public static final class Along {
        public final BlockPos block; private final Ship told; private Ship now; private Vec3 seen;
        private Along(BlockPos block, Ship told, Ship now) { this.block = block; this.told = told; this.now = now; seen = now.out(Vec3.atCenterOf(block)); }
        /** By where the ship is this tick; out of his sight it stays where he saw it last. */
        public void goes(ClaudeEntity g) { Vec3 own = Vec3.atCenterOf(block); Ship s = ship(g, g.serverLevel(), BlockPos.containing(seen)); if (s != null && s.own.closerThan(own, 128)) { now = s; seen = s.out(own); } }
        public BlockPos cell() { return BlockPos.containing(seen); }
        /** A spot of the world, as he was told of it, among the ship's own blocks; and one of those, where he sees it now. */
        public Vec3 in(Vec3 p) { return told.in(p); } public Vec3 out(Vec3 own) { return now.out(own); }
    }
    /** The ship's block he means by that cell; null: it's the land's, or he sees too little of the ship to tell how it lies. */
    public static Along along(ClaudeEntity g, BlockPos cell) {
        if (decks(g).isEmpty()) return null; Told t = view(g).told.get(cell); var on = on(g, g.serverLevel(), cell); if (on == null) return null; if (t != null && t.block.equals(on.getKey())) view(g).told.put(cell, new Told(t.block, g.level().getGameTime(), t.lay)); // (by the same words he means the same spot the next time)
        Ship now = ship(g, g.serverLevel(), on.getValue()); return now == null ? null : new Along(on.getKey(), t != null && t.lay != null && t.block.equals(on.getKey()) ? t.lay : now, now);
    }
    public static Along along(ClaudeEntity g, Aboard on) { Ship now = ship(g, g.serverLevel(), on.cell); return now == null ? null : new Along(on.getBlockPos(), now, now); }
    /** The one he sees in or round that cell; null: none, or too little of it to tell. */
    public static Ship ship(ClaudeEntity g, ServerLevel level, BlockPos cell) {
        if (decks(g).isEmpty()) return null; Vec3 eye = g.getEyePosition(), mid = Vec3.atCenterOf(cell); List<Vec3[]> met = new ArrayList<>(); // (where it lies, which way he looks there, how far at most)
        for (BlockPos n : BlockPos.withinManhattan(BlockPos.ZERO, 2, 2, 2)) { Vec3 d = mid.add(Vec3.atLowerCornerOf(n).scale(0.6)).subtract(eye); double far = d.length() + 2; d = d.normalize(); BlockHitResult h = elsewhere(g, level, eye, d, far); if (h != null && (met.isEmpty() || h.getLocation().closerThan(met.get(0)[0], 128))) met.add(new Vec3[] {h.getLocation(), d, new Vec3(far, 0, 0)}); if (met.size() > 23) break; }
        if (met.size() < 3) return null; Vec3[] a = met.get(0), b = met.stream().max(java.util.Comparator.comparingDouble(x -> x[0].distanceToSqr(a[0]))).get(), c = met.stream().max(java.util.Comparator.comparingDouble(x -> x[0].subtract(a[0]).cross(b[0].subtract(a[0])).lengthSqr())).get(); if (c[0].subtract(a[0]).cross(b[0].subtract(a[0])).length() < 0.2) return null;
        Vec3[] s = java.util.stream.Stream.of(a, b, c).map(x -> eye.add(x[1].scale(drawn(g, level, eye, x[1], x[2].x, 1e-4)))).toArray(Vec3[]::new); return new Ship(a[0], s[0], Ship.axes(a[0], b[0], c[0]), Ship.axes(s[0], s[1], s[2]));
    }
    public static BlockHitResult elsewhere(Entity g, ServerLevel level, Vec3 from, Vec3 d, double far) { return elsewhere(g, level, from, d, far, net.minecraft.world.level.ClipContext.Block.OUTLINE); }
    public static BlockHitResult elsewhere(Entity g, ServerLevel level, Vec3 from, Vec3 d, double far, net.minecraft.world.level.ClipContext.Block by) {
        Vec3 to = from.add(d.scale(far)); if (net.minecraft.world.level.BlockGetter.traverseBlocks(from.scale(1 / 16.0), to.scale(1 / 16.0), level, (l, c) -> there(l, c.getX(), c.getZ()) ? null : c, l -> null) != null) return null; // (the game's ray gets what land it lacks: chunk by chunk first)
        BlockHitResult h = level.clip(new net.minecraft.world.level.ClipContext(from, to, by, net.minecraft.world.level.ClipContext.Fluid.NONE, g)); if (h.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return null;
        Vec3 off = Vec3.atCenterOf(h.getBlockPos()).subtract(from); double along = off.dot(d); return along > -2 && along < far + 2 && off.subtract(d.scale(along)).lengthSqr() < 4 ? null : h;
    }
    /** One thing standing there, as much of it as he has seen: how big, how far, the nearest of it. */
    private record Lump(List<Stood> of, net.minecraft.world.level.levelgen.structure.BoundingBox box, double off, BlockPos near) { int wide() { return Math.max(box.getXSpan(), box.getZSpan()); } }
    /** All he has seen that isn't plain land, in lumps, what fills most of his view first. By tags and by what the biomes grow, whatever mod it's from. */
    private static List<Lump> lumps(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<Stood> which) {
        Vec3 eye = g.getEyePosition(); BlockPos me = g.blockPosition(); stood(g).values().removeIf(s -> s.off == null && there(level, s.at.getX() >> 4, s.at.getZ() >> 4) && !level.getBlockState(s.at).is(s.of) && Perception.clear(level, eye, Vec3.atCenterOf(s.at))); List<Stood> left = new ArrayList<>(stood(g).values()); /* (without what he can see is gone) */ double reach = reach(g); left.removeIf(s -> !s.at.closerThan(me, reach) || !which.test(s));
        List<Lump> lumps = new ArrayList<>();
        while (!left.isEmpty()) {
            List<Stood> of = new ArrayList<>(List.of(left.remove(left.size() - 1)));
            for (int i = 0; i < of.size(); i++) { Stood o = of.get(i); BlockPos p = o.at; double gap = Math.max(8, Math.sqrt(p.distSqr(me)) / 6); left.removeIf(s -> (o.off != null ? s.aboard(Vec3.atCenterOf(p).subtract(o.off)) : s.off == null && Math.abs(s.at.getX() - p.getX()) <= gap && Math.abs(s.at.getY() - p.getY()) <= gap && Math.abs(s.at.getZ() - p.getZ()) <= gap) && of.add(s)); } // (a sixth of the way: about how far apart his rays are out there)
            var box = net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingPositions(of.stream().map(Stood::at).toList()).orElseThrow(); BlockPos near = of.stream().map(Stood::at).min(java.util.Comparator.comparingDouble(p -> p.distToCenterSqr(eye))).orElseThrow();
            lumps.add(new Lump(of, box, Math.max(1, Math.sqrt(near.distToCenterSqr(eye))), near));
        }
        lumps.sort(java.util.Comparator.comparingDouble(l -> -(4.0 + Math.max(l.wide(), l.box.getYSpan())) / l.off)); return lumps;
    }
    /** What he has seen stand there and can put a name to, each few seconds, by the game's own data on structures: lumps within 24 of each other are one place (a village's houses), what players and he himself set down left out, the creatures he knows of there counted in. One he didn't know of he hears of at once. */
    static void names(ClaudeEntity g, ServerLevel level) {
        long t0 = System.nanoTime(); List<Named> all = new ArrayList<>(); List<Lump> left = lumps(g, level, s -> s.off == null && !Owners.hisOwn(level, s.at) && Owners.at(level, s.at) == null); int n = left.size(); // (a ship is no structure of the land, and what he set himself is none of it, however long ago: by his own torches up from it a stronghold reached him on the grass 60 over it, dragon run 12-24, 03:25:50, stage 3383)
        if (g.mind != null) g.mind.heart.look(g, level, stood(g).values().stream().filter(s -> s.off == null).map(Stood::at).toList());
        for (int i = 0; i < 12 && !left.isEmpty(); i++) {
            List<Lump> site = new ArrayList<>(List.of(left.remove(0))); for (int j = 0; j < site.size(); j++) { var by = site.get(j).box.inflatedBy(24); left.removeIf(l -> l.box.intersects(by) && site.add(l)); }
            Map<Block, Integer> seen = new HashMap<>(); for (Lump l : site) for (Stood s : l.of) seen.merge(com.claudemod.director.Knowledge.looks(s.of), 1, Integer::sum);
            var box = net.minecraft.world.level.levelgen.structure.BoundingBox.encapsulatingBoxes(site.stream().map(Lump::box).toList()).orElseThrow(); BlockPos near = site.stream().min(java.util.Comparator.comparingDouble(Lump::off)).orElseThrow().near;
            Set<String> alive = new java.util.TreeSet<>(); for (var m : Perception.known(g, net.minecraft.world.entity.Mob.class, AABB.of(box).inflate(8), Entity::isAlive)) alive.add(com.claudemod.director.Knowledge.id(m.getType()));
            for (Named o : view(g).named) if (o.dim == level.dimension() && o.box.intersects(box)) alive.addAll(o.alive); /* (seen there once, that counts as its blocks do: on top of an outpost, its pillagers out of sight, he no longer knew it for one, stage 3363) */ Named here = new Named(level.dimension(), box, Set.copyOf(alive), "", ""); all.add(here); String was = view(g).named.stream().filter(o -> !o.kind.isEmpty() && o.dim == here.dim && o.box.intersects(box)).findFirst().map(Named::kind).orElse("");
            String heart = g.mind == null ? "" : g.mind.heart.of(g, site.stream().flatMap(l -> l.of.stream()).map(Stood::at).toList()); if (!heart.isEmpty()) { all.set(all.size() - 1, new Named(here.dim, box, here.alive, heart + ", known by heart", "")); continue; }
            var k = PlaceCard.look(level, seen, site.stream().filter(l -> l.of.stream().map(s -> net.minecraft.world.level.ChunkPos.asLong(s.at.getX(), s.at.getZ())).distinct().count() >= 4).mapToInt(l -> PlaceCard.houses(l.wide())).sum(), site.stream().mapToInt(Lump::wide).max().orElse(0), alive, near, was); if (k == null || k.sure().equals("a guess")) continue; all.set(all.size() - 1, new Named(here.dim, box, here.alive, k.name() + ", " + k.sure(), k.kind()));
            if (g.mind != null && g.mind.place(k.kind(), near)) g.mind.event("[world] What you've seen " + where(g, near) + " looks like " + k.name() + ", " + k.sure() + ", " + k.by() + ". The nearest of it is at " + com.claudemod.mind.Job.xyz(near) + ".", true);
        }
        view(g).named = all; long ns = System.nanoTime() - t0; if (ns > BUDGET_NS) ClaudeMod.LOGGER.info("[Claude sense] names for what stands there: {} lumps in {} ms (FarSight.names)", n, ns / 1_000_000);
    }
    private record Named(net.minecraft.resources.ResourceKey<Level> dim, net.minecraft.world.level.levelgen.structure.BoundingBox box, Set<String> alive, String what, String kind) {}
    /** The place that spot is in, if he has made one out, and how sure he is; "": none. */
    public static String in(ClaudeEntity g, BlockPos at) { Named n = named(g, at); return n == null ? "" : n.what; }
    /** And its kind. */
    public static String kind(ClaudeEntity g, BlockPos at) { Named n = named(g, at); return n == null ? "" : n.kind; }
    private static Named named(ClaudeEntity g, BlockPos at) { for (Named n : view(g).named) if (!n.what.isEmpty() && n.dim == g.level().dimension() && n.box.inflatedBy(2).isInside(at)) return n; return null; }
    /** What he has seen further off that isn't plain land: which way, how far, how big, of what, and what it looks like. "": nothing. */
    public static String standing(ClaudeEntity g, ServerLevel level) {
        long t0 = System.nanoTime(), now = level.getGameTime(); BlockPos me = g.blockPosition(); int n = stood(g).size();
        List<Lump> lumps = lumps(g, level, s -> true); lumps.removeIf(l -> l.of.stream().allMatch(s -> s.off == null && s.at.closerThan(me, 16))); /* (all of it close by: the near things are told one by one) */ List<Lump> big = new ArrayList<>(lumps.subList(0, Math.min(8, lumps.size()))); big.sort(java.util.Comparator.comparingDouble(Lump::off));
        List<String> out = new ArrayList<>(); for (Lump l : big) {
            Map<Block, Integer> of = new HashMap<>(); l.of.forEach(s -> of.merge(com.claudemod.director.Knowledge.looks(s.of), base(s.of.defaultBlockState()).strong ? 1000 : 1, Integer::sum)); Stood last = l.of.stream().max(java.util.Comparator.comparingLong(Stood::when)).orElseThrow(); long ago = (now - last.when) / 20; boolean ship = last.off != null; Vec3 go = last.go; String in = ship ? "" : in(g, l.near); // (a bell says more than forty planks)
            out.add(where(g, l.near) + ": " + String.join(", ", of.entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed()).limit(5).map(e -> com.claudemod.director.Knowledge.id(e.getKey())).toList()) + (l.of.size() == 1 ? ", one block of it seen" : ", " + l.wide() + " across and " + l.box.getYSpan() + " high") + (in.isEmpty() ? "" : ", by its looks " + in) + ", the nearest at " + l.near.getX() + " " + l.near.getY() + " " + l.near.getZ() + (!ship ? "" : ", no part of the land, so it can move" + (go == null ? "" : go.length() < 0.5 ? ", still now" : ", going " + (go.horizontalDistance() < Math.abs(go.y) / 2 ? go.y > 0 ? "up" : "down" : words(go)) + " at about " + Math.max(1, Math.round(go.length())) + " blocks a second")) + (ago < (ship ? 10 : 60) ? "" : ", last seen " + (ago < 60 ? ago + " s" : ago / 60 + " min") + " ago"));
        }
        if (lumps.size() > big.size()) out.add("and " + (lumps.size() - big.size()) + " more, smaller to the eye");
        long ns = System.nanoTime() - t0; if (ns > BUDGET_NS) ClaudeMod.LOGGER.info("[Claude sense] what stands further off: {} blocks into {} lumps in {} ms (FarSight.standing)", n, lumps.size(), ns / 1_000_000); return String.join("; ", out);
    }
    /** What the land itself shows further off than 32, each way he can see that far: what it's of, and how far he sees. "": nothing. */
    public static String land(ClaudeEntity g) {
        View v = view(g); List<String> out = new ArrayList<>(); for (int k = 0; k < 8; k++) if (v.land != null && v.land[k] != null) out.add(words(Vec3.directionFromRotation(0, 45 * k)) + ": " + String.join(", ", v.land[k].entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed()).limit(3).map(e -> com.claudemod.director.Knowledge.id(e.getKey())).toList()) + ", as far as " + about(v.to[k])); return String.join("; ", out);
    }
    static View view(ClaudeEntity g) { if (views == null) views = new HashMap<>(); return views.computeIfAbsent(g.getUUID(), k -> new View()); }
    public static long maxScanNs(ClaudeEntity g) { return view(g).maxNs; }
    public static int lastRays(ClaudeEntity g) { return view(g).rays; }
    public static void reset(ClaudeEntity g) { UUID id = g.getUUID(); stood.keySet().removeIf(k -> k.startsWith(id + "|")); if (views != null) views.remove(id); if (passed != null) passed.remove(id); if (houseCells != null) houseCells.remove(id); if (made != null) made.remove(id); if (looks != null) looks.remove(id); if (asked != null) asked.remove(id); if (misses != null) misses.remove(id); }

    static double halton(int i, int base) { double f = 1, r = 0; i += 1; while (i > 0) { f /= base; r += f * (i % base); i /= base; } return r; }
    static Vec3 dirOf(Vec3 f, Vec3 r, Vec3 u, double a, double b) { return f.scale(Math.cos(a)).add(r.scale(Math.sin(a))).scale(Math.cos(b)).add(u.scale(Math.sin(b))).normalize(); }

    /** A look over his screen: the coarse fan (each 3 s) or the dense one (a careful look). Returns the rays cast. */
    // ---- the surfaces he has seen (the no-sensing-through-walls rule for the plans that read the world: NetherRoute, FortressEnds) ----
    private static Map<UUID, it.unimi.dsi.fastutil.longs.LongOpenHashSet> surfaces; // (static: fields added live start null) every ray's first hit, this dimension
    static void sawSurface(ClaudeEntity g, BlockPos p) {
        if (surfaces == null) surfaces = new HashMap<>();
        var s = surfaces.computeIfAbsent(g.getUUID(), k -> new it.unimi.dsi.fastutil.longs.LongOpenHashSet());
        if (s.size() > 400_000) s.clear(); // shortcut: forgets all at the cap; keep the near ones if long Nether trips need more
        s.add(p.asLong());
    }
    /** The cells of these within r he has seen: on his record, or in his sight now (glass, fences, beds and lanterns a ray goes past, within 16). */
    public static List<BlockPos> builtSeen(ClaudeEntity g, ServerLevel level, int r, java.util.function.Predicate<BlockState> is) {
        java.util.Set<BlockPos> out = new java.util.LinkedHashSet<>(); BlockPos me = g.blockPosition(); var s = surfaces == null ? null : surfaces.get(g.getUUID());
        if (s != null) for (var it = s.iterator(); it.hasNext(); ) { BlockPos q = BlockPos.of(it.nextLong()); if (q.distSqr(me) <= (long) r * r && there(level, q.getX() >> 4, q.getZ() >> 4) && is.test(level.getBlockState(q))) out.add(q); }
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-16, -8, -16), me.offset(16, 8, 16))) { if (!there(level, q)) continue; BlockState b = level.getBlockState(q); if (!b.canOcclude() && is.test(b) && !out.contains(q) && seeCell(g, level, q) != null) out.add(q.immutable()); }
        return new ArrayList<>(out);
    }
    public static void forgetSurfaces(ClaudeEntity g) { if (surfaces != null) surfaces.remove(g.getUUID()); if (opens != null) opens.remove(g.getUUID()); } // (another dimension)
    private static Map<UUID, it.unimi.dsi.fastutil.longs.LongOpenHashSet> opens; // (static: fields added live start null) the air his look-all-round rays crossed before they hit: seen open (Day to Day 15:17 11-05: the void over a lava sea he stood looking across read as "unseen, netherrack" and the route tunnelled through it)
    /** A cell he sees from where he stands (NetherRoute's line of sight): on his record, known after he moves on (the void he looked across, planned from inside the rock beside it). */
    public static void sawCell(ClaudeEntity g, int x, int y, int z) { if (opens == null) opens = new HashMap<>(); var s = opens.computeIfAbsent(g.getUUID(), k -> new it.unimi.dsi.fastutil.longs.LongOpenHashSet()); if (s.size() > 400_000) s.clear(); s.add(BlockPos.asLong(x >> 2, y >> 2, z >> 2)); }
    /** Seen open space is kept by the 4-block cube: a cavern he looked across is known as a volume, the gaps between the rays of a look filled (24 x 48 rays are 2-3 blocks apart 20 off: the cells between read as rock, a floor in the void, stage 824). */
    static boolean seenOpen(ClaudeEntity g, int x, int y, int z) { var o = opens == null ? null : opens.get(g.getUUID()); return o != null && o.contains(BlockPos.asLong(x >> 2, y >> 2, z >> 2)); }
    static void sawOpen(ClaudeEntity g, Vec3 eye, Vec3 d, double dist) {
        if (opens == null) opens = new HashMap<>();
        var s = opens.computeIfAbsent(g.getUUID(), k -> new it.unimi.dsi.fastutil.longs.LongOpenHashSet());
        if (s.size() > 400_000) s.clear(); // shortcut: forgets all at the cap (4-block cubes: a few hundred looks all round); keep the near ones if long trips need more
        for (double k = 1; k < dist - 0.5; k += 1.5) s.add(BlockPos.asLong(Mth.floor(eye.x + d.x * k) >> 2, Mth.floor(eye.y + d.y * k) >> 2, Mth.floor(eye.z + d.z * k) >> 2));
    }
    /** He knows what's in this cell: he saw it (or the floor up to 3 under it, seen through the air over it), he's within 6 of it, or he walked it. */
    public static boolean known(ClaudeEntity g, int x, int y, int z) {
        BlockPos me = g.blockPosition();
        if (Math.abs(x - me.getX()) <= 6 && Math.abs(y - me.getY()) <= 6 && Math.abs(z - me.getZ()) <= 6) return true;
        var s = surfaces == null ? null : surfaces.get(g.getUUID());
        if (s != null) for (int k = 0; k <= 3; k++) if (s.contains(BlockPos.asLong(x, y - k, z))) return true;
        if (seenOpen(g, x, y, z)) return true; // (the open space his rays crossed)
        return com.claudemod.entity.nav.Route.stoodBy(g, x, y, z) || com.claudemod.entity.nav.Route.walked(g, new BlockPos(x, y, z)) || com.claudemod.entity.nav.Route.walked(g, new BlockPos(x, y - 1, z));
    }
    /** A look all round from where he stands (a player turning on the spot before a long way): every ray's first hit on his record. */
    public static int lookAllRound(ClaudeEntity g, ServerLevel level) {
        Vec3 eye = g.getEyePosition(); double reach = reach(g); Map<Long, LevelChunk> cache = new HashMap<>(); int hits = 0;
        for (int i = 0; i < 48; i++) for (int j = 0; j < 24; j++) {
            double yaw = 2 * Math.PI * (i + 0.5) / 48, pitch = Math.PI * ((j + 0.5) / 24 - 0.5);
            Ray ry = cast(level, eye, new Vec3(Math.cos(pitch) * Math.cos(yaw), Math.sin(pitch), Math.cos(pitch) * Math.sin(yaw)), reach, cache);
            if (ry.end() == HIT || ry.end() == LAVA) { sawSurface(g, ry.cell()); hits++; }
            sawOpen(g, eye, new Vec3(Math.cos(pitch) * Math.cos(yaw), Math.sin(pitch), Math.cos(pitch) * Math.sin(yaw)), ry.end() == OPEN ? reach : ry.dist());
        }
        return hits;
    }

    public static int scan(ClaudeEntity g, ServerLevel level, boolean dense) { return scan(g, level, dense, 0); }
    /** The same, that many quarters round from where his head points: as he goes he looks about him, like anyone. */
    @SuppressWarnings("unchecked") static int scan(ClaudeEntity g, ServerLevel level, boolean dense, int round) {
        long t0 = System.nanoTime();
        View v = view(g); v.from = g.getEyePosition(); v.ways.clear(); v.far.clear();
        if (passed != null && g.tickCount % 1200 < SCAN_EVERY) passed(g).clear(); // (a minute on: the weak ones looked at again)
        Vec3 eye = g.getEyePosition(), f = round == 0 ? g.getViewVector(1f) : Vec3.directionFromRotation(0, g.getYHeadRot() + 90 * round); if (round == 0 || v.fresh == null) { /* (his first look after a server's start goes left, at tick 8) */ v.land = v.fresh; v.to = v.till; v.fresh = new Map[8]; v.till = new double[8]; }
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        double reach = reach(g);
        int w = dense ? DENSE_W : FAN_W, hh = dense ? DENSE_H : FAN_H;
        double ox = dense ? 0.5 : halton(v.scans[round], 2), oy = dense ? 0.5 : halton(v.scans[round], 3); v.scans[round]++;
        double sa = 2 * HALF_YAW / w, sb = 2 * HALF_PITCH / hh;
        Map<String, Integer> tally = new HashMap<>(); Map<String, Long> took = new HashMap<>(); long inRays = 0; int rays = 0, unloaded = 0; double unloadedAt = Double.MAX_VALUE;
        List<double[]> marks = new ArrayList<>(); List<BlockPos> markCells = new ArrayList<>(); Map<Long, LevelChunk> cache = new HashMap<>();
        for (int i = 0; i < w; i++) for (int j = 0; j < hh; j++) {
            double a = -HALF_YAW + (i + ox) * sa, b = -HALF_PITCH + (j + oy) * sb;
            Vec3 d = dirOf(f, r, u, a, b);
            if (!Perception.inView(eye, f, r, u, eye.add(d))) continue; // (the corners of the angle grid fall off the screen)
            rays++;
            long r0 = System.nanoTime(); Ray ry = cast(level, eye, d, reach, cache); inRays += System.nanoTime() - r0; if ((i + j) % 2 == 0) { v.ways.add(d); v.far.add(ry.dist() - 0.1); } // (for ships every second one: they're big, and each scan's rays fall between the last one's)
            if (ry.end() == HIT || ry.end() == LAVA) sawSurface(g, ry.cell());
            String what = ry.end() == HIT ? BuiltInRegistries.BLOCK.getKey(ry.state().getBlock()).getPath().replace('_', ' ') : ry.end() == LAVA ? "lava" : ry.end() == UNLOADED ? "unloaded" : "open";
            tally.merge(what, 1, Integer::sum);
            if (ry.end() == UNLOADED) { unloaded++; unloadedAt = Math.min(unloadedAt, ry.dist()); }
            if (ry.end() == HIT && ry.dist() > 32 && PlaceCard.land(level, ry.cell(), ry.state())) { int k = Math.floorMod(Math.round(Math.toDegrees(Math.atan2(-d.x, d.z)) / 45.0), 8); if (v.fresh[k] == null) v.fresh[k] = new HashMap<>(); v.fresh[k].merge(level.getFluidState(ry.cell().above()).is(FluidTags.WATER) ? Blocks.WATER : ry.state().getBlock(), 1, Integer::sum); v.till[k] = Math.max(v.till[k], ry.dist()); } // (his eyes go through water: its bed is the sea)
            if (ry.end() == HIT && g.mind != null) g.mind.glimpsed(ry.state(), ry.cell());
            if (ry.end() == HIT && !isSign(ry.state())) stands(g, ry.cell(), ry.state());
            if (ry.end() == HIT && isSign(ry.state())) {
                addSeen(g, level, ry.cell(), ry.state(), ry.dist(), dense ? "a careful look" : "far sight");
                boolean apart = true; for (BlockPos q : markCells) if (q.distSqr(ry.cell()) < 64) apart = false;
                if (!dense && apart && marks.size() < REFINE_HITS) { marks.add(new double[] {a, b}); markCells.add(ry.cell()); }
            }
            took.merge(what, System.nanoTime() - r0, Long::sum);
        }
        for (double[] mk : marks) for (int p = 0; p < REFINE; p++) for (int q = 0; q < REFINE; q++) { // round each hit, a fan as fine as the dense one: the rest of it
            double a = mk[0] + ((double) p / (REFINE - 1) - 0.5) * sa, b = mk[1] + ((double) q / (REFINE - 1) - 0.5) * sb;
            Ray ry = cast(level, eye, dirOf(f, r, u, a, b), reach, cache); rays++;
            if (ry.end() == HIT && isSign(ry.state())) addSeen(g, level, ry.cell(), ry.state(), ry.dist(), "a closer look");
        }
        long ns = System.nanoTime() - t0;
        if (dense) v.denseNs = ns; else { v.lastNs = ns; v.maxNs = Math.max(v.maxNs, ns); }
        if (ns > BUDGET_NS) ClaudeMod.LOGGER.info("[Claude sense] far sight: {} {} rays took {} ms, over the 10 ms mark: {} of it to where they end, dearest {} (FarSight.scan)", dense ? "a careful look," : "a scan,", rays, String.format(Locale.ROOT, "%.2f", ns / 1e6), String.format(Locale.ROOT, "%.2f", inRays / 1e6), took.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(4).map(e -> e.getKey() + " " + e.getValue() / 1000 + " us in " + tally.get(e.getKey())).toList()); // (18 ms on average in his storage room, main, 12-26, and nothing said on what)
        if (round > 0) return rays; // (his last look ahead is what he tells of)
        v.tick = g.tickCount; v.rays = rays; v.reach = reach; v.unloaded = unloaded; v.unloadedAt = unloadedAt; v.facing = words(new Vec3(f.x, 0, f.z));
        v.summary = summary(tally, rays, reach, level.dimension() == Level.NETHER, unloaded, unloadedAt);
        return rays;
    }
    static String summary(Map<String, Integer> tally, int rays, double reach, boolean nether, int unloaded, double unloadedAt) {
        if (rays == 0) return "nothing";
        List<Map.Entry<String, Integer>> es = new ArrayList<>(tally.entrySet()); es.sort((x, y) -> y.getValue() - x.getValue());
        List<String> out = new ArrayList<>();
        for (var e : es) {
            if (out.size() >= 4) break;
            int pc = Math.round(100f * e.getValue() / rays); if (pc < 5) continue;
            String k = e.getKey();
            String nm = k.equals("open") ? (nether ? "fog (nothing within " + (int) reach + ")" : "open sky or nothing within " + (int) reach) : k.equals("unloaded") ? "the edge of the loaded world" : k;
            out.add(nm + " " + pc + "%");
        }
        return String.join(", ", out) + (unloaded > 0 ? "; the world isn't loaded past about " + (int) unloadedAt + " blocks somewhere in view (you can't see past that)" : "");
    }

    /** Each second: the structure blocks within 16 (8 up and down) in his view, cell by cell (sections with none skipped). */
    public static void nearScan(ClaudeEntity g, ServerLevel level) {
        BlockPos c = g.blockPosition(); int checks = 0; Vec3 eye = g.getEyePosition();
        java.util.Set<Long> miss = misses(g);
        int x0 = c.getX() - 16, x1 = c.getX() + 16, z0 = c.getZ() - 16, z1 = c.getZ() + 16;
        int y0 = Math.max(level.getMinBuildHeight(), c.getY() - 8), y1 = Math.min(level.getMaxBuildHeight() - 1, c.getY() + 8);
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
            LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz); if (ch == null) continue;
            LevelChunkSection[] secs = ch.getSections();
            for (int sy = y0 >> 4; sy <= y1 >> 4; sy++) {
                int si = ch.getSectionIndexFromSectionY(sy); if (si < 0 || si >= secs.length) continue;
                LevelChunkSection sec = secs[si];
                if (sec.hasOnlyAir() || !sec.maybeHas(FarSight::isSign)) continue;
                for (int x = Math.max(x0, cx << 4); x <= Math.min(x1, (cx << 4) + 15); x++) for (int y = Math.max(y0, sy << 4); y <= Math.min(y1, (sy << 4) + 15); y++) for (int z = Math.max(z0, cz << 4); z <= Math.min(z1, (cz << 4) + 15); z++) {
                    BlockState st = sec.getBlockState(x & 15, y & 15, z & 15);
                    if (!isSign(st)) continue;
                    q.set(x, y, z); if (known(g, q) || miss.contains(q.asLong())) continue;
                    if (++checks > 64) return;
                    if (!Perception.seesBlock(g, level, q)) { miss.add(q.asLong()); continue; }
                    addSeen(g, level, q.immutable(), st, eye.distanceTo(Vec3.atCenterOf(q)), "close by");
                }
            }
        }
    }

    // ---- what he says of it ----
    static String words(Vec3 d) {
        String[] n = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};
        return n[(int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(-d.x, d.z)) / 45.0), 8)];
    }
    static String vert(double dy) { return dy > 12 ? ", up high" : dy > 4 ? ", a bit up" : dy < -12 ? ", well below" : dy < -4 ? ", a bit below" : ""; }
    static String about(double d) { return d < 20 ? String.valueOf((int) Math.round(d)) : String.valueOf(Math.round(d / 5) * 5); }
    /** "nether brick about 70 blocks east, a bit up" from his eye. */
    public static String where(ClaudeEntity g, BlockPos cell) {
        Vec3 eye = g.getEyePosition(), c = Vec3.atCenterOf(cell); Vec3 v = c.subtract(eye);
        return "about " + about(v.length()) + " blocks " + words(new Vec3(v.x, 0, v.z)) + vert(v.y);
    }
    /** How much a sighting says "this is one": 1 a sign of the thing itself (a bell, a dirt path, nether brick), 0 only the blocks any building is made of, -1 such a building by his own chests or stations (his own place, or theirs). */
    public static int weight(ClaudeEntity g, Perception.Sighting s) {
        if (!buildingOnly(s)) return 1;
        for (BlockPos p : g.storageChests) if (s.near(p, 16)) return -1;
        for (BlockPos p : g.myStations) if (s.near(p, 16)) return -1;
        return 0;
    }
    /** For truthFor and his planner: the structures and landmarks he has seen in this dimension: the best of each kind (the stronger sign, then the nearer), then the nearest others, each with how much of it he saw. */
    public static String seenLine(ClaudeEntity g) {
        List<Perception.Sighting> l = new ArrayList<>(Perception.landmarks(g)); if (l.isEmpty()) return "none yet";
        Vec3 eye = g.getEyePosition();
        java.util.Comparator<Perception.Sighting> byDist = java.util.Comparator.comparingDouble(s -> Vec3.atCenterOf(s.nearestCell(eye)).distanceTo(eye));
        l.sort(byDist);
        java.util.Map<String, Perception.Sighting> bestOf = new java.util.LinkedHashMap<>(); // (the best of each kind is always said: a village's paths 280 off were crowded out by the six things nearest his base)
        for (Perception.Sighting s : l) { Perception.Sighting b = bestOf.get(s.id()); if (b == null || weight(g, s) > weight(g, b)) bestOf.put(s.id(), s); }
        List<Perception.Sighting> pick = new ArrayList<>(bestOf.values());
        for (Perception.Sighting s : l) { if (pick.size() >= 8) break; if (!pick.contains(s)) pick.add(s); }
        pick.sort(byDist);
        List<String> out = new ArrayList<>();
        for (Perception.Sighting s : pick) {
            BlockPos n = s.nearestCell(eye); int ago = Math.max(0, (g.tickCount - s.tick()) / 20);
            out.add(s.block() + " (" + (buildingOnly(s) ? "a building only: no bell, villager or village path seen, so no village known there (maybe a player's)" : (s.sure() ? "" : "maybe ") + kindName(s.id())) + (weight(g, s) < 0 ? ", by your own chests: your own place or theirs" : "") + ") " + where(g, n) + " (" + s.size() + " block(s) of it seen, last " + (ago < 120 ? ago + " s" : ago / 60 + " min") + " ago; nearest block of it you saw " + n.getX() + " " + n.getY() + " " + n.getZ() + ")");
        }
        return String.join("; ", out) + ". To go to one: go_to with its kind (\"fortress\") or those coordinates";
    }
    /** For his planner: what he has seen far off ("" with nothing on record). */
    public static String planLine(ClaudeEntity g) { String s = seenLine(g); return s.equals("none yet") ? "" : "SEEN FAR (on your record, by your own eyes; a \"maybe\" is a sign of one, not a sure one yet: a look there settles it): " + s + "\n"; }
    /** For truthFor: what his eyes met on his last look. */
    public static String viewLine(ClaudeEntity g) {
        View v = view(g); if (v.tick < -1000 || v.tick > g.tickCount) return "not looked yet";
        return "facing " + v.facing + ", " + Math.max(0, (g.tickCount - v.tick) / 20) + " s ago: " + v.summary;
    }

    // ---- "im looking at one" ----
    /** What their look came to: when, his line, the cell their look met, whether he saw it himself, its name (only when he saw it), what's in his way. */
    public record Look(int tick, String line, BlockPos cell, boolean seen, String label, String kind, String theirDir, String blocker) {}
    private static Map<UUID, Look> looks; private static Map<UUID, Integer> asked;
    public static String lastLine = "";
    public static Look look(ClaudeEntity g) { return looks == null ? null : looks.get(g.getUUID()); }
    private static final Pattern POINT = Pattern.compile("\\b(i'?m|im|i am) (looking|lookin|staring|pointing) (at|right at|toward|towards|over at)\\b|\\b(where|what) (i'?m|im|i am) (looking|lookin|pointing)( at)?\\b|\\blook (where|at what) (i'?m|im|i am)\\b");
    private static final Pattern THAT = Pattern.compile("\\b(that one|over there|right there|see (that|it) over)\\b");
    private static final Pattern ASK = Pattern.compile("\\b(see|seeing|spot|notice|any)\\b.*\\b(fortress(es)?|bastions?|villages?|temples?|portals?|monuments?|structures?|strongholds?|end city|anything)\\b|\\b(do|can) you see (it|one|any|anything)\\b|\\bsee (one|it|any) (now|yet)\\b");
    private static final Pattern AGAIN = Pattern.compile("\\b(now|how about now|what about now|and now|anything now|still nothing)\\b");
    private static final Pattern SKIP = Pattern.compile("\\blava\\b|your mine|this one is yours|use this mine|the one i'?m (standing|at)");

    /** Their line about what's far off: asked what he sees (a careful look first; the chat answers), or pointing ("im looking at one"): his own sight answers. True: answered here. */
    public static boolean heard(ClaudeEntity g, ServerPlayer p, String raw) {
        if (!(g.level() instanceof ServerLevel level) || p.level() != g.level()) return false;
        String low = raw.toLowerCase(Locale.ROOT).replace('’', '\'');
        told(g, p, level, low);
        if (SKIP.matcher(low).find()) return false;
        if (asked == null) asked = new HashMap<>();
        Integer at = asked.get(g.getUUID()); boolean recent = at != null && g.tickCount - at <= 20 * 120 && at <= g.tickCount;
        boolean point = POINT.matcher(low).find() || THAT.matcher(low).find() && (recent || kindWord(low) != null || low.matches(".*\\b(see|look)\\b.*"));
        if (!point && (ASK.matcher(low).find() || recent && AGAIN.matcher(low).find())) {
            asked.put(g.getUUID(), g.tickCount);
            int n = scan(g, level, true);
            if (!Perception.precise(g)) Perception.lookRound(g, null); // (and a turn all the way round, as a player looks about when asked: the horizon in his far view for the next ask)
            ClaudeMod.LOGGER.info("[Claude sense] asked what he sees far off (\"{}\"): a careful look, {} rays in {} ms: {} (FarSight.heard)", raw, n, String.format(Locale.ROOT, "%.2f", view(g).denseNs / 1e6), view(g).summary);
            return false;
        }
        if (!point) return false;
        asked.put(g.getUUID(), g.tickCount);
        Look l = resolve(g, p, level);
        if (looks == null) looks = new HashMap<>(); looks.put(g.getUUID(), l);
        ClaudeMod.LOGGER.info("[Claude sense] they pointed (\"{}\"): their look met {}; he {} (FarSight.heard)", raw, l.cell() == null ? "nothing in reach" : l.cell().toShortString(), l.seen() ? "sees it: " + l.label() : "can't see it" + (l.blocker() == null ? "" : ", " + l.blocker() + " in his way"));
        if (com.claudemod.llm.ChatListener.looksLikeOrder(raw)) return false; // ("go to the one im looking at": the chat plans it, THEY'RE LOOKING AT in its facts)
        lastLine = l.line();
        com.claudemod.director.ClaudeChat.say(p, l.line(), "farsight: they pointed");
        return true;
    }

    /** His head on a spot: the whole of him turns, and holds it a moment (Perception's turn). */
    static void face(ClaudeEntity g, Vec3 at) {
        Vec3 e = g.getEyePosition(); double dx = at.x - e.x, dy = at.y - e.y, dz = at.z - e.z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        g.setYRot(yaw); g.yBodyRot = yaw; g.setYHeadRot(yaw); g.setXRot(pitch);
        Perception.Mind m = Perception.mind(g); m.turnTo = at; m.turnTick = g.tickCount;
    }

    /** Their look, checked with his own eyes. Never names a block he can't see. */
    static Look resolve(ClaudeEntity g, ServerPlayer p, ServerLevel level) {
        int now = g.tickCount;
        if (!Whereabouts.seesNow(g, p)) { // a turn to where he knows them to be first, the way a player turns to his friend
            Vec3 at = Whereabouts.believed(g, p);
            if (at != null && at.distanceTo(g.position()) <= 64) { face(g, at.add(0, 1.4, 0)); Perception.lookNow(g); }
            if (!Whereabouts.seesNow(g, p)) return new Look(now, "can't see you from here, so i can't tell where you're looking. which way is it from you?", null, false, null, null, null, null);
        }
        Vec3 te = p.getEyePosition(), td = p.getViewVector(1f); String theirDir = words(new Vec3(td.x, 0, td.z));
        Ray their = cast(level, te, td, reach(level));
        BlockPos cell = their.end() == HIT || their.end() == LAVA ? their.cell() : null;
        if (cell != null && their.end() == HIT && isSign(their.state())) { // a structure's block: does he see it himself?
            Ray mine = seeCell(g, level, cell);
            if (mine != null) return named(g, level, cell, mine.state(), theirDir, "oh yeah, i see it: ");
        }
        // not from here as it is: he looks the way they're looking, carefully
        float yaw = p.getYHeadRot(), pitch = p.getXRot(); g.setYRot(yaw); g.yBodyRot = yaw; g.setYHeadRot(yaw); g.setXRot(pitch);
        Perception.Mind m = Perception.mind(g); m.turnTo = g.getEyePosition().add(td.scale(20)); m.turnTick = now; Perception.lookNow(g);
        scan(g, level, true);
        Perception.Sighting best = null; BlockPos bestCell = null; double bestAlong = Double.MAX_VALUE;
        for (Perception.Sighting s : Perception.landmarks(g)) for (BlockPos q : s.cells()) { // one he has seen, near their line of sight
            Vec3 v = Vec3.atCenterOf(q).subtract(te); double along = v.dot(td); if (along <= 2) continue;
            double perp = v.subtract(td.scale(along)).length();
            if (perp <= Math.max(6, along * 0.08) && along < bestAlong) { bestAlong = along; best = s; bestCell = q; }
        }
        if (best != null) return named(g, level, bestCell, level.getBlockState(bestCell), theirDir, "that one? i see ");
        if (cell != null) { // their look meets a plain block: he says it only if he sees it too
            Ray mine = seeCell(g, level, cell);
            if (mine != null) { face(g, Vec3.atCenterOf(cell)); String nm = name(mine.state()); return new Look(now, "where you're looking i just see " + nm + " " + where(g, cell) + ", nothing like a structure there from here", cell, true, nm, null, theirDir, null); }
        }
        Vec3 aim = cell != null ? Vec3.atCenterOf(cell) : te.add(td.scale(reach(level)));
        Vec3 eye = g.getEyePosition(), v = aim.subtract(eye); double len = v.length();
        Ray b = len < 1e-3 ? null : cast(level, eye, v.scale(1 / len), Math.min(len, reach(g)));
        String blocker = b != null && (b.end() == HIT || b.end() == LAVA) && (cell == null || !b.cell().equals(cell)) ? name(b.state()) + " " + where(g, b.cell()) : null;
        String line = blocker != null ? "can't see it from here, there's " + blocker + " of me in the way. is it past that, off to the " + theirDir + " of you?"
                : cell == null ? "i'm looking " + theirDir + " too and there's nothing in sight that way" + (level.dimension() == Level.NETHER ? " (just fog past " + (int) reach(g) + ")" : "") + ". how far is it?"
                : "can't make it out from here. is it off to the " + theirDir + " of you?";
        return new Look(now, line, cell, false, null, null, theirDir, blocker);
    }
    static String name(BlockState s) { Sign sg = base(s); return sg != NONE && sg.label != null && sg.strong ? sg.label : BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().replace('_', ' '); }
    /** A block he sees where they're looking: on record, his head on it, said with where it is from him and what it's part of. */
    static Look named(ClaudeEntity g, ServerLevel level, BlockPos cell, BlockState st, String theirDir, String lead) {
        face(g, Vec3.atCenterOf(cell));
        Perception.Sighting s = addSeen(g, level, cell, st, g.getEyePosition().distanceTo(Vec3.atCenterOf(cell)), "where they pointed");
        Vec3 eye = g.getEyePosition(), f = Vec3.atCenterOf(cell).subtract(eye).normalize();
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { Ray ry = cast(level, eye, dirOf(f, r, u, a * 0.01, b * 0.01), reach(g)); if (ry.end() == HIT && isSign(ry.state())) addSeen(g, level, ry.cell(), ry.state(), ry.dist(), "where they pointed"); } // (round it: how much of it he can see)
        String nm = name(st); double d = eye.distanceTo(Vec3.atCenterOf(cell));
        String kind = s != null ? (s.sure() ? "" : "maybe ") + kindName(s.id()) : null;
        String line = lead + nm + " " + where(g, cell) + " (where you're looking)" + (kind != null ? ", " + kind + " by the look of it" : "") + (d > 16 ? ". want me to head over?" : "");
        return new Look(g.tickCount, line, cell.immutable(), true, nm, s == null ? null : s.id(), theirDir, null);
    }
    /** For truthFor: what they're looking at, as far as his own eyes can tell. */
    public static String lookLine(ClaudeEntity g, ServerPlayer p) {
        if (g == null || !(g.level() instanceof ServerLevel level) || p.level() != g.level()) return "you can't tell (not in your world)";
        Look l = look(g); String last = l != null && g.tickCount - l.tick() <= 20 * 120 && l.tick() <= g.tickCount ? " When they pointed " + (g.tickCount - l.tick()) / 20 + " s ago: " + (l.seen() ? l.label() + (l.kind() != null ? " (" + kindName(l.kind()) + ")" : "") + " at " + l.cell().getX() + " " + l.cell().getY() + " " + l.cell().getZ() + ", seen yourself (go_to \"landmark\" goes there)" : "you couldn't see it" + (l.blocker() == null ? "" : " (" + l.blocker() + " in your way)")) + "." : "";
        if (!Whereabouts.seesNow(g, p)) return "you can't see them, so you can't tell." + last;
        Vec3 te = p.getEyePosition(), td = p.getViewVector(1f); String dir = words(new Vec3(td.x, 0, td.z));
        Ray their = cast(level, te, td, reach(level));
        if (their.end() == OPEN || their.end() == UNLOADED) return "they're facing " + dir + ", at nothing within your sight (open air" + (level.dimension() == Level.NETHER ? " or fog" : "") + ")." + last;
        Ray mine = seeCell(g, level, their.cell());
        if (mine == null) return "they're facing " + dir + ", at something about " + about(te.distanceTo(Vec3.atCenterOf(their.cell()))) + " blocks from them that you can't see from where you are (never name it)." + last;
        Sign sg = sign(level, their.cell(), mine.state());
        return name(mine.state()) + (sg != null && sg.strong ? " (" + (sg.sure ? "" : "maybe ") + kindName(sg.id) + ")" : "") + " " + where(g, their.cell()) + " of you, at " + their.cell().getX() + " " + their.cell().getY() + " " + their.cell().getZ() + "; you see it too." + last;
    }

    /** go_to with a kind ("fortress", "village", "landmark"): the nearest cell he saw of the nearest one, or null (none seen; or not a kind word). */
    /** For a stage: a block he has just seen, put on his record as his own eyes would. */
    /** A look round named it to him: on his record like anything his eyes fall on (his look told him of a bell and doors, and his house search knew no village, 23:21:48 12-21, stage 2986). */
    public static void looked(ClaudeEntity g, ServerLevel level, BlockPos p) { addSeen(g, level, p, level.getBlockState(p), Math.sqrt(p.distToCenterSqr(g.position())), "his look"); }
    public static Perception.Sighting testSaw(ClaudeEntity g, ServerLevel level, BlockPos p) { return addSeen(g, level, p, level.getBlockState(p), Math.sqrt(p.distToCenterSqr(g.position())), "a stage"); }
    public static BlockPos goTarget(ClaudeEntity g, String target) {
        String kind = kindWord(target); if (kind == null || target.matches(".*-?\\d+[ ,_]+-?\\d+[ ,_]+-?\\d+.*")) return null;
        Vec3 at = g.position();
        if (kind.equals("*")) { Look l = look(g); if (l != null && l.seen() && l.cell() != null && g.tickCount - l.tick() <= 20 * 600) { ClaudeMod.LOGGER.info("[Claude walk] go_to \"{}\": the {} they pointed to at {} (FarSight.goTarget)", target, l.label(), l.cell().toShortString()); return l.cell(); } }
        Perception.Sighting s = Perception.nearestLandmark(g, kind);
        if (s == null || weight(g, s) < 0) return null; // (only the building by his own chests on record: his own place, nothing to go and look at)
        BlockPos c = s.nearestCell(at);
        ClaudeMod.LOGGER.info("[Claude walk] go_to \"{}\": {} he saw ({}), its nearest seen block {} ({} blocks) (FarSight.goTarget)", target, kindName(s.id()), s.block(), c.toShortString(), (int) Math.sqrt(c.distToCenterSqr(at)));
        return c;
    }
}
