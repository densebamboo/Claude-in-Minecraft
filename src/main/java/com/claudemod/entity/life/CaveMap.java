package com.claudemod.entity.life;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * His map of the caves, per world (the Overworld): the cells he has seen, by rays from his eye over his view (FarSight.cast: nothing
 * through the rock), and walked (Route's trail). A seen cell is open or solid; open ones are "near" once seen from within NEAR_R (looked
 * over) and frontier while seen only from afar (ground he hasn't been to); dark when its block light was 0 (mobs spawn there). Dead ends
 * are where a look round left no way on; the way out is his trail back to where this trip underground began. Caving is priced here
 * against strip-mining by his time per ore (option, stripS), with his risk in the dark (Decide.caveS, the mobs he knows, his health and food).
 */
public final class CaveMap {
    static final byte OPEN = 1, SOLID = 2, NEAR = 4, DARK = 8, WET = 16;
    static final double REACH = 24, NEAR_R = 8;
    static final class M { final Long2ByteOpenHashMap cells = new Long2ByteOpenHashMap(); final LongOpenHashSet deadEnds = new LongOpenHashSet(); BlockPos entry, lastTorch, leg, lastAt; int scans; }
    private static Map<UUID, M> maps; // (static: fields added live start null)
    static M of(ClaudeEntity g) { if (maps == null) maps = new HashMap<>(); return maps.computeIfAbsent(g.getUUID(), k -> new M()); }
    public static void reset(ClaudeEntity g) { if (maps != null) maps.remove(g.getUUID()); }

    // ---- what he sees ----
    /** Under the ground's top (FarSight.underground), or down at a ravine's floor under the sea's level: cave, for the map. */
    public static boolean underground(ServerLevel level, BlockPos p) { return FarSight.underground(level, p) || level.isLoaded(p) && p.getY() < level.getSeaLevel() - 8; }

    /** Every 5 ticks from his life tick: a look along his view, underground each time, up top every 20 ticks (a cave mouth or a ravine he looks into). */
    public static void tick(ClaudeEntity g, ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || g.level() != level) return; // (one map, the Overworld's: x y z alone)
        BlockPos feet = g.blockPosition(); M m = of(g);
        if (m.lastAt != null && m.lastAt.distSqr(feet) > 32 * 32) m.entry = null; // (a respawn, a teleport: a new trip from here, not the old one's way out)
        m.lastAt = feet.immutable(); boolean under = underground(level, feet);
        if (!under) { if (m.entry != null) ClaudeMod.LOGGER.info("[Claude cave] out in the open at {}: this trip underground (from {}) over (CaveMap.tick)", feet.toShortString(), m.entry.toShortString()); m.entry = null; m.lastTorch = null; }
        else if (m.entry == null && !com.claudemod.director.ClaudeLife.inHisMine(g, feet)) { m.entry = feet.immutable(); ClaudeMod.LOGGER.info("[Claude cave] underground at {}: the way out of this trip ends here (CaveMap.tick)", feet.toShortString()); }
        if (com.claudemod.director.ClaudeLife.inHisMine(g, feet)) return; // (his mine is mapped by its blueprint, its ore by noteSeenOre)
        if (under || g.tickCount % 20 == 3) look(g, level, g.getViewVector(1f), 16, 10);
        if (under && g.tickCount % 10 == 2) nearField(g, level, 3); // (the walls beside his way: a fan's rays graze them)
    }

    /** A look all round from where he stands (four turns of his head): a player at each stop of a cave. */
    public static void lookRound(ClaudeEntity g, ServerLevel level) {
        for (int i = 0; i < 4; i++) { double yaw = Math.toRadians(g.getYRot() + 90 * i); look(g, level, new Vec3(-Math.sin(yaw), 0, Math.cos(yaw)), 24, 14); }
        look(g, level, new Vec3(0, -1, 0.01).normalize(), 24, 14); // (and down at the floor round his feet: the drop beside him)
        nearField(g, level, 5);
    }

    /** Every cell within r of his eye, each by its own line of sight: open ones whose middle he sees, rock whose open face he sees (ClaudeLife.canSee). A fan's rays graze a passage's walls and leave holes in them; close by, he sees every one. */
    static void nearField(ClaudeEntity g, ServerLevel level, int r) {
        M m = of(g); Vec3 eye = g.getEyePosition(); BlockPos e = BlockPos.containing(eye);
        for (BlockPos q : BlockPos.betweenClosed(e.offset(-r, -r, -r), e.offset(r, r, r))) {
            if (q.distSqr(e) > r * r || !level.isLoaded(q) || !underground(level, q)) continue;
            long key = q.asLong(); var s = level.getBlockState(q); boolean lava = level.getFluidState(q).is(net.minecraft.tags.FluidTags.LAVA);
            if (!lava && s.getCollisionShape(level, q).isEmpty()) {
                if (!Perception.clear(level, eye, Vec3.atCenterOf(q))) continue;
                byte fl = (byte) (OPEN | NEAR | (level.getBrightness(LightLayer.BLOCK, q) == 0 ? DARK : 0) | (level.getFluidState(q).isEmpty() ? 0 : WET));
                m.cells.put(key, fl);
            } else if ((m.cells.get(key) & SOLID) == 0 && com.claudemod.director.ClaudeLife.canSee(g, level, q.immutable())) {
                m.cells.put(key, SOLID);
                if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().endsWith("_ore") && com.claudemod.director.ClaudeLife.seenOre(g).add(q.immutable()))
                    ClaudeMod.LOGGER.info("[Claude ore] saw {} at {} from {} (close by): remembered (CaveMap.nearField)", s.getBlock().getName().getString(), q.toShortString(), g.blockPosition().toShortString());
            }
        }
    }

    /** One look along f: w x hh rays over his field of view (jittered look to look, Halton, so the gaps fill), each cell they cross open, the cell they stop on solid. */
    static void look(ClaudeEntity g, ServerLevel level, Vec3 f, int w, int hh) {
        M m = of(g); Vec3 eye = g.getEyePosition();
        Vec3 r = f.cross(new Vec3(0, 1, 0)); r = r.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : r.normalize(); Vec3 u = r.cross(f).normalize();
        double ox = FarSight.halton(m.scans, 2), oy = FarSight.halton(m.scans, 3); m.scans++;
        double sa = 2 * FarSight.HALF_YAW / w, sb = 2 * FarSight.HALF_PITCH / hh;
        Map<Long, LevelChunk> cache = new HashMap<>();
        for (int i = 0; i < w; i++) for (int j = 0; j < hh; j++) {
            Vec3 d = FarSight.dirOf(f, r, u, -FarSight.HALF_YAW + (i + ox) * sa, -FarSight.HALF_PITCH + (j + oy) * sb);
            FarSight.Ray ry = FarSight.cast(level, eye, d, REACH, cache);
            long last = Long.MIN_VALUE;
            for (double k = 0.3; k < ry.dist(); k += 0.4) {
                BlockPos c = BlockPos.containing(eye.add(d.scale(k))); long key = c.asLong(); if (key == last) continue; last = key;
                if (ry.cell() != null && c.equals(ry.cell())) break;
                if (!underground(level, c)) continue; // (the sky over the land: not a cave's)
                byte fl = (byte) (OPEN | (k <= NEAR_R ? NEAR : 0) | (level.getBrightness(LightLayer.BLOCK, c) == 0 ? DARK : 0) | (level.getFluidState(c).isEmpty() ? 0 : WET));
                byte was = m.cells.get(key); m.cells.put(key, (byte) ((was & OPEN) != 0 ? (was & NEAR) | fl : fl)); // (near stays near; dark and wet as seen now)
            }
            if ((ry.end() == FarSight.HIT || ry.end() == FarSight.LAVA) && underground(level, ry.cell())) {
                m.cells.put(ry.cell().asLong(), SOLID);
                if (ry.end() == FarSight.HIT && BuiltInRegistries.BLOCK.getKey(ry.state().getBlock()).getPath().endsWith("_ore") && com.claudemod.director.ClaudeLife.seenOre(g).add(ry.cell().immutable()))
                    ClaudeMod.LOGGER.info("[Claude ore] saw {} at {} from {} ({} off): remembered (CaveMap.look)", ry.state().getBlock().getName().getString(), ry.cell().toShortString(), g.blockPosition().toShortString(), Math.round(ry.dist()));
            }
        }
        if (m.cells.size() > 400_000) { BlockPos me = g.blockPosition(); m.cells.keySet().removeIf(k -> BlockPos.of(k).distSqr(me) > 160 * 160); } // shortcut: far cells forgotten at the cap; a cave atlas by region if he ever needs caves 160+ off
    }

    // ---- what the map says ----
    public static boolean seenOpen(ClaudeEntity g, BlockPos p) { return (of(g).cells.get(p.asLong()) & OPEN) != 0; }
    public static boolean seenSolid(ClaudeEntity g, BlockPos p) { return (of(g).cells.get(p.asLong()) & SOLID) != 0; }
    public static boolean near(ClaudeEntity g, BlockPos p) { return (of(g).cells.get(p.asLong()) & NEAR) != 0; }
    public static boolean dark(ClaudeEntity g, BlockPos p) { return (of(g).cells.get(p.asLong()) & DARK) != 0; }
    public static BlockPos entry(ClaudeEntity g) { return of(g).entry; }
    public static List<BlockPos> deadEnds(ClaudeEntity g) { List<BlockPos> out = new ArrayList<>(); for (long k : of(g).deadEnds) out.add(BlockPos.of(k)); return out; }

    /**
     * Ground he hasn't seen the end of, within `within` of him, dry, in a cave, out of his mine, no seen rock over it: seen only from afar on a
     * seen floor; or looked over but at the edge of what he has seen, cave.edge_unknown of its 4 sides at feet and head neither open nor rock to
     * him (a corner the passage turns round: its floor hidden by the corner too, so any floor but seen air).
     */
    public static List<BlockPos> frontier(ClaudeEntity g, ServerLevel level, double within) {
        M m = of(g); BlockPos me = g.blockPosition(); List<BlockPos> out = new ArrayList<>(); double w2 = within * within; int edge = (int) Weights.w("cave.edge_unknown", 2);
        for (var e : m.cells.long2ByteEntrySet()) {
            byte fl = e.getByteValue(); if ((fl & (OPEN | WET)) != OPEN) continue;
            BlockPos p = BlockPos.of(e.getLongKey()); if (p.distSqr(me) > w2) continue;
            byte below = m.cells.get(p.below().asLong()); if ((m.cells.get(p.above().asLong()) & SOLID) != 0 || (below & OPEN) != 0) continue;
            if ((fl & NEAR) == 0 ? (below & SOLID) == 0 : unknownSides(m, p) < edge) continue;
            if (!underground(level, p) || com.claudemod.director.ClaudeLife.isMineCell(g, p) || g.blueprint != null && g.blueprint.touches(p)) continue; // (his mine's shell too: a wall cell seen open before his patch filled it stays open on the map, and was picked, live 04:21 12-13, 290, -58, -376 "filled already, cobbled deepslate there")
            out.add(p);
        }
        return out;
    }
    static int unknownSides(M m, BlockPos p) { int n = 0; for (int dy = 0; dy <= 1; dy++) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (m.cells.get(BlockPos.asLong(p.getX() + d.getStepX(), p.getY() + dy, p.getZ() + d.getStepZ())) == 0) n++; return n; }

    /** Where each ore forms (the 1.18+ generation, as an expert knows it): {lowest, thick from, thick to, highest}. */
    static final Map<String, int[]> BANDS = Map.of("coal", new int[] {0, 8, 192, 320}, "iron", new int[] {-64, -24, 56, 120}, "copper", new int[] {-16, 0, 96, 112}, "gold", new int[] {-64, -48, 16, 32},
            "lapis", new int[] {-64, -32, 32, 64}, "redstone", new int[] {-64, -64, -32, 15}, "diamond", new int[] {-64, -64, -32, 16}, "emerald", new int[] {-16, 80, 320, 320});
    public static String ore(String target) { return target == null || target.isBlank() ? "" : target.toLowerCase().replace("minecraft:", "").replace("deepslate_", "").replace("raw_", "").replace("_ore", "").replace("_ingot", ""); }
    /** How thick that ore lies at y: 1 in its band, down to 0.1 at the edge of where it forms, 0 outside it (diamonds never above 16). */
    public static double fit(String ore, int y) {
        int[] b = BANDS.get(ore); if (b == null) return 1;
        if (y < b[0] || y > b[3]) return 0; if (y >= b[1] && y <= b[2]) return 1;
        double d = y < b[1] ? (b[1] - y) / (double) Math.max(1, b[1] - b[0]) : (y - b[2]) / (double) Math.max(1, b[3] - b[2]);
        return Math.max(0.1, 1 - 0.9 * d);
    }
    /**
     * His seconds per ore of that kind: caving (walls already open, ore showing as he walks: iron in the stony caves, diamonds low in deepslate,
     * fewer of them left exposed to air) or strip-mining (two blocks dug a step, a branch every few). Priors an expert's pace gives; all in weights.json.
     */
    public static double sPerOre(String ore, boolean cave) {
        double c, s; switch (ore) { case "coal" -> { c = 4; s = 10; } case "iron" -> { c = 6; s = 20; } case "copper" -> { c = 4; s = 12; } case "gold" -> { c = 25; s = 45; }
            case "redstone" -> { c = 12; s = 25; } case "lapis" -> { c = 30; s = 50; } case "diamond" -> { c = 40; s = 50; } case "emerald" -> { c = 300; s = 600; } default -> { c = 20; s = 40; } }
        return Weights.w((cave ? "cave.s_per_ore." : "strip.s_per_ore.") + (ore.isEmpty() ? "any" : ore), cave ? c : s);
    }

    /** The next leg: the frontier cell an expert walks to for that ore (near, at the ore's level, where the most unseen ground opens), null when none is left. */
    public static BlockPos pick(ClaudeEntity g, ServerLevel level, String target) {
        String ore = ore(target); BlockPos me = g.blockPosition(); List<BlockPos> fr = frontier(g, level, Weights.w("cave.known_r", 96));
        LongOpenHashSet fs = new LongOpenHashSet(); for (BlockPos p : fr) fs.add(p.asLong());
        BlockPos best = null; double bs = Double.MAX_VALUE;
        for (BlockPos p : fr) {
            if (g.tickCount - g.attempts.counters.getOrDefault("caveLeg:" + p.asLong(), -99999) < 20 * 300) continue; // (a leg he set out on in the last 5 min and is still short of: no way there he could walk)
            int gain = 0; for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 1, 2))) if (fs.contains(q.asLong())) gain++;
            double s = Math.sqrt(p.distSqr(me)) + Weights.w("cave.level_miss_blocks", 40) * (1 - fit(ore, p.getY())) - Math.min(gain, 12) * Weights.w("cave.open_gain_blocks", 0.5);
            if (s < bs) { bs = s; best = p.immutable(); }
        }
        M m = of(g); // a dead end: the leg he walked to, looked round, nothing new on from it
        if (m.leg != null && m.leg.distSqr(me) <= 9 && frontier(g, level, 12).isEmpty() && m.deadEnds.add(me.asLong())) ClaudeMod.LOGGER.info("[Claude cave] dead end at {}: looked round, no way on from here; {} (CaveMap.pick)", me.toShortString(), best == null ? "no ground he hasn't been near within " + (int) Weights.w("cave.known_r", 96) + " (" + fr.size() + " frontier cells, all tried)" : "the next leg back to " + best.toShortString());
        return best;
    }
    public static void setOut(ClaudeEntity g, BlockPos leg) { g.attempts.counters.put("caveLeg:" + leg.asLong(), g.tickCount); of(g).leg = leg.immutable(); }
    public static BlockPos lastTorch(ClaudeEntity g) { return of(g).lastTorch; }
    public static void torchAt(ClaudeEntity g, BlockPos p) { of(g).lastTorch = p.immutable(); }

    /** The way back out the way he came: his trail (Route) back to where this trip underground began or to open sky, loops cut out, every 4th cell. Empty: no trail on record. */
    public static List<BlockPos> wayOut(ClaudeEntity g, ServerLevel level) {
        M m = of(g); List<BlockPos> back = com.claudemod.entity.nav.Route.wayBack(g, 20 * 60 * 30), path = new ArrayList<>();
        for (BlockPos q : back) { path.add(q); if (!underground(level, q) || m.entry != null && q.distSqr(m.entry) <= 2) break; }
        Long2IntOpenHashMap at = new Long2IntOpenHashMap(); for (int i = 0; i < path.size(); i++) at.put(path.get(i).asLong(), i);
        List<BlockPos> cut = new ArrayList<>();
        for (int i = 0; i < path.size(); ) { BlockPos p = path.get(i); cut.add(p); int j = i + 1; // (a loop he walked: on from the latest cell beside this one)
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) { int k = at.getOrDefault(q.asLong(), -1); if (k > j) j = k; }
            i = j; }
        List<BlockPos> out = new ArrayList<>(); for (int i = 3; i < cut.size(); i += 4) out.add(cut.get(i)); if (!cut.isEmpty() && (out.isEmpty() || !out.get(out.size() - 1).equals(cut.get(cut.size() - 1)))) out.add(cut.get(cut.size() - 1));
        return out;
    }
    /** The way out queued as one route (Route.asRoute): his trail back; with none on record, straight for where the trip began. Returns its blocks. */
    public static int goOut(ClaudeEntity g, ServerLevel level, String why) {
        List<BlockPos> legs = wayOut(g, level); if (legs.isEmpty() && of(g).entry != null && !of(g).entry.equals(g.blockPosition())) legs = List.of(of(g).entry);
        if (legs.isEmpty()) { BlockPos e = of(g).entry; ClaudeMod.LOGGER.info("[Claude cave] no way out to walk from {}: {} (CaveMap.goOut)", g.blockPosition().toShortString(), e != null ? "he stands where this trip came in" : "no trail and no way in on record, the walker plans it with the next job"); return 0; }
        List<Double> slack = new ArrayList<>(); for (int i = 0; i < legs.size(); i++) slack.add(i == legs.size() - 1 ? 1.5 : 2.0);
        g.tasks.addAll(com.claudemod.entity.nav.Route.asRoute(g, legs, slack, "the way out of the cave, the way he came (" + why + ")"));
        int n = 0; BlockPos a = g.blockPosition(); for (BlockPos q : legs) { n += (int) Math.sqrt(a.distSqr(q)); a = q; } return n;
    }

    // ---- the price ----
    /** The share of the cave about him in the dark (block light 0), of the cells he looked over within 16: 1 when he knows none. */
    static double darkShare(ClaudeEntity g) {
        M m = of(g); BlockPos me = g.blockPosition(); int near = 0, dark = 0;
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-12, -4, -12), me.offset(12, 4, 12))) { byte fl = m.cells.get(q.asLong()); if ((fl & (OPEN | NEAR)) == (OPEN | NEAR)) { near++; if ((fl & DARK) != 0) dark++; } }
        return near < 20 ? 1 : Math.max(Weights.w("cave.dark_floor", 0.3), dark / (double) near); // (the ground ahead is dark till he lights it)
    }
    /**
     * Caving for `count` of that ore from `at`: count x his seconds per ore at that level, and the risk of that time in the dark: Decide.caveS
     * (the chance something finds him, what the meeting costs at his armor, health and food, a fight he can end or not), lit as he goes
     * (cave.lit_share of it), plus the hostiles he knows of now, each ~danger.hits_per_s_per_hostile for cave.hostile_window_s. Null: that ore doesn't form there.
     */
    public static Decide.Option caveOption(ClaudeEntity g, ServerLevel level, String target, int count, BlockPos at, double walkS, double outS, String name) {
        String ore = ore(target); double fit = fit(ore, at.getY());
        if (fit <= 0) return Decide.Option.out(name, (ore.isEmpty() ? "ore" : ore) + " doesn't form at y " + at.getY());
        double dig = Math.max(1, count) * sPerOre(ore, true) / fit, dark = darkShare(g), lit = Weights.w("cave.lit_share", 0.5);
        double risk = Decide.caveS(g, at, (walkS + dig) * dark * lit, outS);
        int mobs = Decide.hostilesKnown(g); double perHit = Decide.throughArmor(g, Decide.hitHp());
        double mobHp = mobs * Weights.w("danger.hits_per_s_per_hostile", 0.15) * Weights.w("cave.hostile_window_s", 8) * perHit, mobS = mobs == 0 ? 0 : Decide.hpS(g, 0, mobHp, perHit);
        return Decide.Option.of(name, walkS + dig + risk + mobS, (int) Math.round(walkS) + " s there, " + Math.round(dig) + " s for " + Math.max(1, count) + " at y " + at.getY() + " (fit " + String.format("%.1f", fit) + "), dark "
                + Math.round(dark * 100) + "%, " + Decide.caveSaid(g, risk) + ", " + mobs + " hostile(s) known ~" + Math.round(mobS) + " s, health " + Math.round(g.getHealth()) + ", food " + g.getFoodData().getFoodLevel() + ", " + com.claudemod.director.Kit.food(g) + " meals");
    }
    /** Strip-mining them: to his mine's face and back (as seenOreFirst prices it), or a new staircase down to the ore's level (as oreAway prices one), then count x his seconds per ore there. */
    public static Decide.Option stripOption(ClaudeEntity g, ServerLevel level, String target, int count) {
        String ore = ore(target); MineBlueprint b = g.blueprint; boolean has = b != null && !b.isEmpty(); BlockPos at = g.blockPosition();
        BlockPos mine = has ? b.entrance : g.stairStart; boolean inMine = has && b.rowOf(at) >= 0 || com.claudemod.director.ClaudeLife.inHisMine(g, at);
        BlockPos face = has ? b.face() : g.mineFace; double way; String said;
        if (inMine) { way = 0; said = "in it"; }
        else if (mine != null) { double d = Math.sqrt(mine.distSqr(at)) + (face == null ? 0 : Math.sqrt(face.distSqr(mine))); way = 2 * d / Decide.sprint() + Weights.w("procure.mine_s", 60); said = (int) d + " off by its door to its face"; }
        else { Integer by = com.claudemod.director.ClaudeLife.bestY(ore.isEmpty() ? "iron" : ore); int steps = Math.max(0, at.getY() - (by == null ? 16 : by)); way = steps * 3 * Weights.w("supply.dig_s_per_block", 0.8) + Weights.w("supply.staircase_here_s", 22); said = "none: a staircase " + steps + " steps down"; }
        double dig = Math.max(1, count) * sPerOre(ore, false);
        return Decide.Option.of("strip-mine", way + dig, said + ", " + Math.round(dig) + " s for " + Math.max(1, count));
    }

    /**
     * strip_mine's question before his mine: a cave he knows (its nearest frontier at a level the ore forms) priced against strip-mining by his time per ore.
     * The cave wins: explore_cave for them first (the strip step after it, counted again). Null: no cave he knows, or the mine is cheaper.
     */
    public static String caveFirst(ClaudeEntity g, ServerLevel level, Skills.Step st, String target, int count) {
        if (level.dimension() != Level.OVERWORLD || g.tickCount - g.attempts.counters.getOrDefault("caveFirst:" + target, -99999) < 20 * 30 || g.tickCount - g.attempts.counters.getOrDefault("caveOut:" + target, -99999) < 20 * 300) return null; // (the mine won this 30 s ago: priced again after that, not every round of the strip; and he has just come out of the cave for it)
        BlockPos at = pick(g, level, target); if (at == null) return null;
        double walk = 1.3 * Math.sqrt(at.distSqr(g.blockPosition())) / Decide.sprint(); // (a cave's way winds)
        var cave = caveOption(g, level, target, count, at, walk, walk, "the cave at " + at.toShortString());
        var strip = stripOption(g, level, target, count);
        var pick = Decide.choose(g, "ore.cave", target + " x" + Math.max(1, count), true, List.of(cave, strip));
        if (pick != cave) { g.attempts.counters.put("caveFirst:" + target, g.tickCount); return null; }
        g.skillQueue.addFirst(st); g.skillQueue.addFirst(new Skills.Step("explore_cave", target, count, "near_you"));
        return "caving for " + target.replace('_', ' ') + " in the cave at " + at.toShortString() + " (~" + Math.round(cave.s()) + " s) over strip-mining (~" + Math.round(strip.s()) + " s)";
    }
    /**
     * In the cave, each leg: on (count more of it here) or out the way he came, then strip-mining (no ore asked for: the walk out alone is the
     * other side, with iron as what a cave gives). The same prices as caveFirst, from where he stands: no walk in.
     */
    public static Decide.Option goOn(ClaudeEntity g, ServerLevel level, String target, int count, BlockPos next) {
        double outS = 0; BlockPos a = g.blockPosition(); for (BlockPos q : wayOut(g, level)) { outS += Math.sqrt(a.distSqr(q)); a = q; } outS /= Decide.sprint();
        double leg = next == null ? 0 : Math.sqrt(next.distSqr(g.blockPosition())) / Decide.sprint();
        var on = caveOption(g, level, target.isBlank() ? "iron_ore" : target, count, next == null ? g.blockPosition() : next, leg, outS, "on into the cave");
        var strip = stripOption(g, level, target.isBlank() ? "iron_ore" : target, count);
        var out = Decide.Option.of("out the way I came", outS + strip.s(), Math.round(outS) + " s out, then " + strip.detail());
        var pick = Decide.choose(g, "cave.go_on", (target.isBlank() ? "any ore" : target) + " x" + Math.max(1, count), true, List.of(on, out));
        if (pick == on || !com.claudemod.mind.Job.calls(g, "explore_cave")) return pick; // (inside another job the cheaper way; the cave he called for himself is his to leave)
        int mobs = Decide.hostilesKnown(g); com.claudemod.mind.Question.fact(g, "the cave", "By your body's sums " + (target.isBlank() ? "ore" : Math.max(1, count) + " " + target.replace('_', ' ')) + (on.no() != null ? ": " + on.no() : " is ~" + Math.round(on.s()) + " s more in this cave (" + (int) g.getHealth() + " health, " + mobs + " mob" + (mobs == 1 ? "" : "s") + " known by you)") + ", and ~" + Math.round(out.s()) + " s out and in a mine. You called for the cave: on it goes till you stop it.");
        return on;
    }

    // ---- kept across a relaunch ----
    public static net.minecraft.nbt.CompoundTag save(ClaudeEntity g) {
        M m = of(g); var t = new net.minecraft.nbt.CompoundTag(); BlockPos me = g.blockPosition();
        List<Long> keep = new ArrayList<>(); for (var e : m.cells.long2ByteEntrySet()) if ((e.getByteValue() & OPEN) != 0) keep.add(e.getLongKey());
        if (keep.size() > 60_000) keep.sort(java.util.Comparator.comparingDouble(k -> BlockPos.of(k).distSqr(me))); if (keep.size() > 60_000) keep = keep.subList(0, 60_000); // shortcut: the open cells nearest him only; the rock is seen again on the next look
        long[] ks = new long[keep.size()]; byte[] fs = new byte[keep.size()]; for (int i = 0; i < ks.length; i++) { ks[i] = keep.get(i); fs[i] = m.cells.get(ks[i]); }
        t.putLongArray("open", ks); t.putByteArray("flags", fs); t.putLongArray("deadEnds", m.deadEnds.toLongArray()); if (m.entry != null) t.putLong("entry", m.entry.asLong());
        return t;
    }
    public static void load(ClaudeEntity g, net.minecraft.nbt.CompoundTag t) {
        M m = of(g); m.cells.clear(); m.deadEnds.clear(); long[] ks = t.getLongArray("open"); byte[] fs = t.getByteArray("flags");
        for (int i = 0; i < ks.length && i < fs.length; i++) m.cells.put(ks[i], fs[i]);
        for (long k : t.getLongArray("deadEnds")) m.deadEnds.add(k); m.entry = t.contains("entry") ? BlockPos.of(t.getLong("entry")) : null;
    }
}
