package com.claudemod.director;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.LearnedBlueprint;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.WatchBuild;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * design <name>: x y z block[state]; x y z block; ... : a build of his own, written cell by cell (request bench 8, "build me
 * a 3 high 2 wide piston door": no skill builds redstone, and loose place steps carry no spot or facing). It joins his
 * learned builds, so build_blueprint <name> gets the blocks, puts them up in the order written and checks each one; the
 * block states are the game's own (/setblock notation), so a mod's blocks and any facing work the same way.
 * x east, y up, z south from its corner; a coordinate may be a range (0..9). Its front is the south side.
 */
public final class Design {
    private Design() {}
    static final int MAX = 800; // cells in one design (a build bigger than that goes up in parts)
    static final String C = "(-?\\d+)(?:\\.\\.(-?\\d+))?";
    static final Pattern CELL = Pattern.compile("^" + C + "[ ,]+" + C + "[ ,]+" + C + "[ ,]+(\\S+)$");

    public static String skill(ClaudeEntity g, Skills.Step st) {
        String t = st.target() == null ? "" : st.target().trim(); int colon = t.indexOf(':');
        if (colon < 1 || t.substring(0, colon).contains("[")) return Hands.refuse("design", "design", "no name in front of the cells (design <name>: x y z block[state]; x y z block; ...)");
        String name = t.substring(0, colon).trim().replace('_', ' ').toLowerCase();
        Map<BlockPos, BlockState> at = new LinkedHashMap<>(); List<String> bad = new ArrayList<>();
        for (String raw : t.substring(colon + 1).split("[;\\n]+")) {
            String line = raw.trim().toLowerCase(); if (line.isEmpty()) continue;
            Matcher m = CELL.matcher(line);
            if (!m.matches()) { bad.add("\"" + line + "\" (not: x y z block[state])"); continue; }
            BlockState s;
            try { s = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), m.group(7), false).blockState(); }
            catch (Exception e) { bad.add("\"" + line + "\" (" + e.getMessage() + ")"); continue; }
            if (!s.isAir() && s.getBlock().asItem() == Items.AIR) { bad.add("\"" + line + "\" (no item places " + BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath() + ": write only what hands set down, the game makes the rest)"); continue; }
            int[] r = new int[6]; for (int k = 0; k < 3; k++) { int a = Integer.parseInt(m.group(1 + 2 * k)), b = m.group(2 + 2 * k) == null ? a : Integer.parseInt(m.group(2 + 2 * k)); r[2 * k] = Math.min(a, b); r[2 * k + 1] = Math.max(a, b); }
            if ((long) (r[1] - r[0] + 1) * (r[3] - r[2] + 1) * (r[5] - r[4] + 1) + at.size() > MAX) { bad.add("\"" + line + "\" (past " + MAX + " cells: build it in parts)"); break; }
            for (int y = r[2]; y <= r[3]; y++) for (int z = r[4]; z <= r[5]; z++) for (int x = r[0]; x <= r[1]; x++) { BlockPos p = new BlockPos(x, y, z); at.remove(p); at.put(p, s); } // (a cell written twice: the later one, in its place in the order)
        }
        if (!bad.isEmpty()) return Hands.refuse("design", "design " + name, bad.size() + " line(s) don't read: " + String.join("; ", bad.subList(0, Math.min(4, bad.size()))) + ". Nothing kept: write it again");
        if (at.isEmpty()) return Hands.refuse("design", "design " + name, "no cells in it");
        List<String> loose = wontStay((ServerLevel) g.level(), at);
        if (!loose.isEmpty()) return Hands.refuse("design", "design " + name, loose.size() + " cell(s) the game won't hold where they're written (each needs what the game asks of it to rest on or hang from): " + String.join("; ", loose.subList(0, Math.min(4, loose.size()))) + ". Nothing kept: write it again");
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        for (BlockPos p : at.keySet()) { minX = Math.min(minX, p.getX()); minY = Math.min(minY, p.getY()); minZ = Math.min(minZ, p.getZ()); }
        List<LearnedBlueprint.Cell> cells = new ArrayList<>(); Map<Item, Integer> need = new LinkedHashMap<>(); int order = 0;
        for (var e : at.entrySet()) {
            cells.add(new LearnedBlueprint.Cell(e.getKey().offset(-minX, minY > 0 ? -minY : 0, -minZ), e.getValue(), order++, "designed")); // (y 0 stands on the ground: a cell below it is in the ground and stays there, a cellar or a foundation; shifted up to 0 it went in above ground, request bench 29)
            Item it = e.getValue().getBlock().asItem(); if (it != Items.AIR) need.merge(it, 1, Integer::sum);
        }
        LearnedBlueprint bp = new LearnedBlueprint(name, "me", Direction.SOUTH, cells);
        boolean saved = WatchBuild.keep(g, bp);
        List<String> takes = new ArrayList<>();
        for (var e : need.entrySet()) { Item it = e.getKey(); takes.add(e.getValue() + " " + BuiltInRegistries.ITEM.getKey(it).getPath() + " (" + g.inventory.count(x -> x.is(it)) + " on me)"); }
        ClaudeMod.LOGGER.info("[Claude design] \"{}\": {}; takes {}; {} (Design.skill)", name, bp.summary(), takes, saved ? "kept with his learned builds" : "kept for this session only (the save failed)");
        return "designed \"" + name + "\": " + bp.summary() + ". It takes " + String.join(", ", takes) + ". build_blueprint " + name.replace(' ', '_') + " puts it up (near_them: in front of them; looked_at: where they point; near_you: by me)";
    }

    /** The cells the game's own rule (canSurvive) won't hold, the design standing whole on flat solid ground: "x y z block (under it: ..; beside it: ..)". Only for want of support: a block that wouldn't stay bedded in stone either (a crop wanting farmland or light) is left to the build. */
    static List<String> wontStay(ServerLevel level, Map<BlockPos, BlockState> at) {
        int ground = Integer.MAX_VALUE; for (BlockPos p : at.keySet()) ground = Math.min(ground, p.getY());
        final int g0 = ground; List<String> out = new ArrayList<>();
        Stand whole = new Stand(level, 15, p -> at.containsKey(p) ? at.get(p) : p.getY() < g0 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
        for (var e : at.entrySet()) {
            BlockPos p = e.getKey(); BlockState s = e.getValue(); if (s.isAir()) continue;
            try {
                if (s.canSurvive(whole, p) || !s.canSurvive(new Stand(level, 15, q -> q.equals(p) ? s : Blocks.STONE.defaultBlockState()), p)) continue;
            } catch (RuntimeException ex) { continue; } // (a mod's block that wants a real level: the build finds out)
            List<String> by = new ArrayList<>();
            for (Direction d : Direction.Plane.HORIZONTAL) { BlockState n = whole.getBlockState(p.relative(d)); if (!n.isAir()) by.add(d.getName() + " " + BuiltInRegistries.BLOCK.getKey(n.getBlock()).getPath()); }
            BlockState under = whole.getBlockState(p.below());
            out.add("\"" + p.getX() + " " + p.getY() + " " + p.getZ() + " " + BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath() + "\" (under it: " + (p.getY() - 1 < g0 ? "the ground" : under.isAir() ? "nothing" : BuiltInRegistries.BLOCK.getKey(under.getBlock()).getPath()) + "; beside it: " + (by.isEmpty() ? "nothing" : String.join(", ", by)) + ")");
        }
        return out;
    }

    /** What a plant stands on: every block there is, tried under it with the game's own rule (canSurvive), dry and with water beside that block, in light and in the dark. "" for what bare stone bears too, and for what isn't borne from below. (Coop world 12-24: "does pineapple need water to grow?", and its card said only what digs it up.) */
    static String standsOn(ServerLevel level, net.minecraft.world.level.block.Block b) {
        BlockState s = b.defaultBlockState(); BlockPos at = new BlockPos(0, 64, 0), low = at.below();
        java.util.function.BiPredicate<Integer, BlockState> bears = (way, ground) -> { try { return s.canSurvive(new Stand(level, way < 2 ? 15 : 0, p -> p.equals(at) ? s : p.equals(low) ? ground : p.getY() >= at.getY() ? Blocks.AIR.defaultBlockState() : way % 2 == 1 && p.distManhattan(low) == 1 ? Blocks.WATER.defaultBlockState() : Blocks.STONE.defaultBlockState()), at); } catch (RuntimeException e) { return false; } }; // (a mod's block that wants a real level)
        for (int way = 0; way < 4; way++) if (bears.test(way, Blocks.STONE.defaultBlockState())) return "";
        for (int way = 0; way < 4; way++) { final int w = way;
            List<String> on = BuiltInRegistries.BLOCK.stream().map(net.minecraft.world.level.block.Block::defaultBlockState).filter(g -> !g.isAir() && !g.is(b) && bears.test(w, g)).map(g -> Knowledge.id(g.getBlock())).distinct().toList();
            if (!on.isEmpty()) return "; stands only on " + String.join(", ", on.subList(0, Math.min(10, on.size()))) + (on.size() > 10 ? " and " + (on.size() - 10) + " more like them" : "") + (way % 2 == 1 ? ", with water right beside that block" : ", no water needed for that") + (way > 1 ? ", in the dark" : "") + (s.isRandomlyTicking() ? "; grows by itself with time" : "") + (b instanceof net.minecraft.world.level.block.BonemealableBlock ? "; takes bone meal" : "");
        }
        return "";
    }

    /** A made-up stretch of world for canSurvive: the blocks are the design's, everything that isn't a block is the real level's. */
    private record Stand(ServerLevel w, int light, java.util.function.Function<BlockPos, BlockState> blocks) implements net.minecraft.world.level.LevelReader {
        public int getRawBrightness(BlockPos p, int less) { return Math.max(0, light - less); }
        public int getBrightness(net.minecraft.world.level.LightLayer l, BlockPos p) { return light; }
        public BlockState getBlockState(BlockPos p) { return blocks.apply(p); }
        public net.minecraft.world.level.material.FluidState getFluidState(BlockPos p) { return blocks.apply(p).getFluidState(); }
        public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(BlockPos p) { return null; }
        public net.minecraft.world.level.chunk.ChunkAccess getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus s, boolean must) { return null; }
        public boolean hasChunk(int x, int z) { return true; }
        public int getHeight(net.minecraft.world.level.levelgen.Heightmap.Types t, int x, int z) { return w.getMinBuildHeight(); }
        public int getSkyDarken() { return 0; }
        public net.minecraft.world.level.biome.BiomeManager getBiomeManager() { return w.getBiomeManager(); }
        public net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> getUncachedNoiseBiome(int x, int y, int z) { return w.getUncachedNoiseBiome(x, y, z); }
        public boolean isClientSide() { return false; }
        public int getSeaLevel() { return w.getSeaLevel(); }
        public net.minecraft.world.level.dimension.DimensionType dimensionType() { return w.dimensionType(); }
        public net.minecraft.core.RegistryAccess registryAccess() { return w.registryAccess(); }
        public net.minecraft.world.flag.FeatureFlagSet enabledFeatures() { return w.enabledFeatures(); }
        public float getShade(Direction d, boolean shade) { return 1f; }
        public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() { return w.getLightEngine(); }
        public int getBlockTint(BlockPos p, net.minecraft.world.level.ColorResolver c) { return -1; }
        public net.minecraft.world.level.border.WorldBorder getWorldBorder() { return w.getWorldBorder(); }
        public net.minecraft.world.level.BlockGetter getChunkForCollisions(int x, int z) { return this; }
        public List<net.minecraft.world.phys.shapes.VoxelShape> getEntityCollisions(net.minecraft.world.entity.Entity e, net.minecraft.world.phys.AABB b) { return List.of(); }
        public int getHeight() { return w.getHeight(); }
        public int getMinBuildHeight() { return w.getMinBuildHeight(); }
    }
}
