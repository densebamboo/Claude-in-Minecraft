package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Perception;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * What a player's screen shows, from his eyes: one line of sight for each point of it, to the first thing on it and on through what's see-through. Blocks in their own shape (the one the game hides others behind: a fence has its gap) and each side's average colour (Paint),
 * creatures and people as boxes with what they wear and hold, in the light that's there, with a player's fogs. His eyes only: what's behind a wall no line gets to, where there's no light it's dark.
 * The server's thread only gathers who is there and which land; the lines are followed on a thread of its own, one picture at a time. It reads the land as the game's own light thread does, beside the server, and writes nothing.
 */
public final class Picture {
    private static final int W = 640, H = 360;
    /** Half the height of what he sees, one block off: the game's own 70 degrees. */
    private static final double V = Math.tan(Math.toRadians(35));
    static final ExecutorService HAND = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "claude-picture"); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); return t; });

    /** On the server's thread. The picture (a PNG) comes later. */
    public static CompletableFuture<byte[]> of(ClaudeEntity g, Vec3 way) {
        long t0 = System.nanoTime(); Picture p = new Picture(g, way); long t1 = System.nanoTime();
        return CompletableFuture.supplyAsync(() -> { long t2 = System.nanoTime(); try { byte[] png = p.draw(); ClaudeMod.LOGGER.info("[Claude mind] a picture for him: {} ms, {} of them the server's; {} KB (Picture.of)", (System.nanoTime() - t2) / 1_000_000, String.format("%.2f", (t1 - t0) / 1e6), png.length >> 10); return png; } catch (IOException e) { throw new java.io.UncheckedIOException(e); } }, HAND);
    }

    /** The cells of that box (its lowest corner, its highest) as he sees them from where he is, x first, then z, then y; null: he doesn't. Creatures hide nothing. On the server's thread; they come later. */
    static CompletableFuture<BlockState[]> cells(ClaudeEntity g, BlockPos a, BlockPos b) {
        long t0 = System.nanoTime(); Picture p = new Picture(g, null); long t1 = System.nanoTime();
        return CompletableFuture.supplyAsync(() -> { long t2 = System.nanoTime(); BlockState[] out = p.scan(a, b); ClaudeMod.LOGGER.info("[Claude mind] {} cells from {} to {}: he sees {}; {} ms, {} of them the server's (Picture.cells)", out.length, a.toShortString(), b.toShortString(), java.util.Arrays.stream(out).filter(java.util.Objects::nonNull).count(), (System.nanoTime() - t2) / 1_000_000, String.format("%.2f", (t1 - t0) / 1e6)); return out; }, HAND);
    }

    /** How much of the place round a design is in its picture, each way. */
    private static final int ROUND = 6;
    /** How far a picture from above goes each way at most: four points of it for a block. */
    private static final int FAR = 320;
    /**
     * A design (lines as `build` reads them) as if it stood there already, in the place round it: only what he sees from where he is or has seen, as he last saw it, and nothing where he hasn't. So it can be looked at from anywhere, and what he doesn't know of isn't in it.
     * from: spots with ; between them; none: two opposite corners, a bit above it; "above": straight down on the box `of` and the design, either of them alone will do. to: where he looks; null: its middle. show gets the picture. Gives the words to it. On the server's thread, it sets nothing.
     */
    public static String plan(ClaudeEntity g, List<String> lines, String from, BlockPos to, BoundingBox of, Consumer<CompletableFuture<byte[]>> show) {
        long t0 = System.nanoTime(); boolean above = from.trim().equalsIgnoreCase("above"); Map<BlockPos, BlockInput> cells; try { cells = Build.read(g.serverLevel(), lines); } catch (IllegalArgumentException e) { return "failed: " + e.getMessage(); }
        if (cells.isEmpty() && of == null) return "failed: " + (!from.isEmpty() ? "`from` takes a box in `at` (x1 y1 z1 x2 y2 z2), a `plan`, or both." : "`plan` is a list of lines, like \"10 64 5 14 64 9 oak_planks\"."); BoundingBox in = cells.isEmpty() ? of : BoundingBox.encapsulatingPositions(cells.keySet()).get(), box = above && of != null ? BoundingBox.encapsulatingBoxes(List.of(in, of)).get() : in.inflatedBy(ROUND); long many = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
        if (above && (many > 1 << 19 || Math.max(box.getXSpan(), box.getZSpan()) > FAR)) return "failed: that's " + box.getXSpan() + " x " + box.getYSpan() + " x " + box.getZSpan() + ", " + many + " cells; from above a picture holds " + (1 << 19) + ", and " + FAR + " blocks each way."; if (!above && many > 1 << 16) return "failed: with " + ROUND + " blocks round it that's " + many + " cells, and such a picture holds " + (1 << 16) + ": take a part of it.";
        Vec3 mid = AABB.of(in).getCenter(), on = to == null ? mid : Vec3.atCenterOf(to); List<Vec3> eyes = new ArrayList<>(); double off = (new Vec3(in.getXSpan(), in.getYSpan(), in.getZSpan()).length() / 2 + 0.5) / Math.sin(Math.atan(V)); // (from there all of it is on the picture)
        if (above) eyes.add(new Vec3(mid.x, box.maxY() + 2, mid.z)); else if (from.isEmpty()) for (int i = -1; i < 2; i += 2) eyes.add(mid.add(new Vec3(i, 0.8, i).normalize().scale(off)));
        else for (String s : from.split(";")) { var m = Hand.POINT.matcher(s.trim()); if (!m.matches()) return "failed: `from` is x y z, several with ; between them, not \"" + s.trim() + "\"."; double[] v = new double[3]; for (int i = 0; i < 3; i++) v[i] = Double.parseDouble(m.group(i + 1)); Vec3 e = s.contains(".") ? new Vec3(v[0], v[1], v[2]) : new Vec3(v[0] + 0.5, v[1] + 0.5, v[2] + 0.5); if (e.distanceTo(mid) > 128) return "failed: " + s.trim() + " is " + (int) e.distanceTo(mid) + " blocks from what you want to see, 128 at most."; eyes.add(e); }
        if (eyes.size() > 4) return "failed: " + eyes.size() + " spots in `from`, four at most in one picture.";
        BlockPos a = new BlockPos(box.minX(), box.minY(), box.minZ()), b = new BlockPos(box.maxX(), box.maxY(), box.maxZ()); var known = Body.of(g).seen.part(a, b); BlockState[] drawn = new BlockState[(int) many]; cells.keySet().forEach(p -> drawn[in(a, b, p.getX(), p.getY(), p.getZ())] = joined(g.serverLevel(), cells, p));
        List<Picture> views = eyes.stream().map(e -> new Picture(g, e, on.distanceToSqr(e) < 0.01 ? new Vec3(1, 0, 0) : on.subtract(e), box)).toList(); double ms = (System.nanoTime() - t0) / 1e6;
        show.accept(cells(g, a, b).thenApplyAsync(now -> { long t1 = System.nanoTime(); BlockState[] kept = known.kept(views.get(0)::chunk, a, b); for (int i = 0; i < now.length; i++) if (drawn[i] != null) now[i] = drawn[i]; else if (now[i] == null) now[i] = kept[i]; views.forEach(v -> v.plan = now); try { byte[] png = above ? png(views.get(0).above()) : png(views); ClaudeMod.LOGGER.info("[Claude mind] a plan of {} cells drawn for him, from {}: {} ms, {} of the server's before that; {} KB (Picture.plan)", cells.size(), above ? "above" : views.size() + " spots", (System.nanoTime() - t1) / 1_000_000, String.format("%.2f", ms), png.length >> 10); return png; } catch (IOException e) { throw new java.io.UncheckedIOException(e); } }, HAND));
        if (above) return "(The picture: straight down on " + a.getX() + " " + a.getY() + " " + a.getZ() + " to " + b.getX() + " " + b.getY() + " " + b.getZ() + ", north at the top, each block a square of " + scale(box) + " points. The lines run along the west and the north side of the blocks whose x or z stands at the edge, every " + step(box) + ". Of each spot the topmost thing in that box that you see or have seen; black: you haven't, or it's too far from you to tell. As by day." + (cells.isEmpty() ? "" : " Your plan of " + cells.size() + " cells is in it as if it stood there; nothing is set.") + (FarSight.aboard(g, g.serverLevel()).isEmpty() ? "" : " Ships don't show in it.") + ")";
        String[] where = eyes.size() == 1 ? new String[] {""} : eyes.size() == 2 ? new String[] {"left ", "right "} : new String[] {"top left ", "top right ", "bottom left ", "bottom right "}; List<String> says = new ArrayList<>(); for (int i = 0; i < eyes.size(); i++) says.add(where[i] + "from " + say(eyes.get(i)));
        if (cells.isEmpty()) return "(The picture: " + of.minX() + " " + of.minY() + " " + of.minZ() + " to " + of.maxX() + " " + of.maxY() + " " + of.maxZ() + " as you see it from where you are or saw it last, and " + ROUND + " blocks round it, " + String.join(", ", says) + ", towards " + say(on) + ". Where you haven't seen anything it's empty, and nothing farther out is on it. As by day.)";
        return "(The picture: your plan of " + cells.size() + " cells as if it stood there, " + String.join(", ", says) + ", towards " + say(on) + ". Round it, " + ROUND + " blocks each way, what you see or have seen of the place; where you haven't, it's empty. As by day. Nothing is set.)";
    }
    private static int scale(BoundingBox b) { return Mth.clamp(1280 / Math.max(b.getXSpan(), b.getZSpan()), 4, 16); }
    /** From one line to the next, far enough apart for the numbers. */
    private static int step(BoundingBox b) { int n = 10; while (n * scale(b) < DIGIT * edge(b) + DIGIT) n *= 2; return n; }
    /** The most digits a number at the edge has. */
    private static int edge(BoundingBox b) { return java.util.stream.IntStream.of(b.minX(), b.maxX(), b.minZ(), b.maxZ()).map(n -> ("" + n).length()).max().getAsInt(); }
    private static String say(Vec3 v) { return Math.round(v.x * 10) / 10.0 + " " + Math.round(v.y * 10) / 10.0 + " " + Math.round(v.z * 10) / 10.0; }
    /** A fence, a pane or a wall joined to what the design has beside it: by its line alone it's a post. shortcut: a stair's corner stays straight and what stands there already isn't joined to, the game asks the world for those; when a picture misleads him by it. */
    private static BlockState joined(ServerLevel l, Map<BlockPos, BlockInput> cells, BlockPos p) {
        BlockState s = cells.get(p).getState(); if ((s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock) && s.getFluidState().isEmpty() /* (water in it would be told to run) */) for (Direction d : Direction.values()) { BlockInput n = cells.get(p.relative(d)); if (n != null) s = s.updateShape(d, n.getState(), l, p, p.relative(d)); } return s;
    }

    // ------------------------------------------------------------------ what's gathered

    /** Someone or something there, as it stood. four: an animal on four legs (by its build: a bird is narrow for its height). worn: head, chest, legs, feet, main hand, off hand. */
    private record Seen(Vec3 at, float turned, float wide, float high, ItemStack own, ItemStack[] worn, boolean person, boolean alive, boolean four, boolean unseen) { }
    private final ServerLevel level; private Vec3 eye; private final Vec3 front, right, up; private final LevelChunk[] land; private final int r, cx, cz, minY, maxY; private double reach; private final List<Seen> seen = new ArrayList<>();
    private final LayerLightEventListener sun, lamps; private final float[] light = new float[256 * 3], fog, dome; private final double from, to, time; private final boolean round, open, wetEye;

    /** way: where he looks; null: only the land, for its cells. */
    private Picture(ClaudeEntity g, Vec3 way) { this(g, g.getEyePosition(), way, null); }
    /** box: what there is of a plan's picture. It's noon there and clear, nobody is about, and nothing is on his eyes. */
    private Picture(ClaudeEntity g, Vec3 eye, Vec3 way, BoundingBox box) {
        level = g.serverLevel(); this.eye = eye; front = way == null ? new Vec3(0, 0, 1) : way.normalize(); Vec3 side = front.cross(new Vec3(0, 1, 0)); right = side.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, g.getYRot() + 90) : side.normalize(); up = right.cross(front);
        int view = g.getServer().getPlayerList().getViewDistance(); double far = view == 0 ? Perception.RENDER : Math.min(Perception.RENDER, 16 * view); r = (int) far / 16 + 1; BlockPos at = box != null ? box.getCenter() : BlockPos.containing(eye); cx = at.getX() >> 4; cz = at.getZ() >> 4; minY = level.getMinBuildHeight(); maxY = level.getMaxBuildHeight();
        land = new LevelChunk[(2 * r + 1) * (2 * r + 1)]; for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) land[(x + r) * (2 * r + 1) + z + r] = level.getChunkSource().getChunkNow(cx + x, cz + z);
        for (Entity e : way == null || box != null ? List.<Entity>of() : level.getEntities(g, g.getBoundingBox().inflate(far), e -> e.isAlive() && !e.isSpectator() && e.getBbHeight() > 0 && e.broadcastToPlayer(g) && e.distanceTo(g) < e.getType().clientTrackingRange() * 16 && e.shouldRenderAtSqrDistance(e.distanceToSqr(eye)))) {
            ItemStack own = e instanceof ItemEntity i ? i.getItem() : e.getPickResult(); ItemStack[] worn = null; if (e instanceof LivingEntity l) { worn = new ItemStack[6]; int i = 0; for (var s : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) worn[i++] = l.getItemBySlot(s).copy(); }
            seen.add(new Seen(e.position(), e instanceof LivingEntity l ? l.yBodyRot : e.getYRot(), e.getBbWidth(), e.getBbHeight(), own == null ? ItemStack.EMPTY : own.copy(), worn, e instanceof Player, e instanceof LivingEntity, e instanceof Animal && e.getBbHeight() < 1.7 * e.getBbWidth(), e.isInvisible())); }
        sun = level.getLightEngine().getLayerListener(LightLayer.SKY); lamps = level.getLightEngine().getLayerListener(LightLayer.BLOCK);
        // the light a player's screen makes of the two kinds (LightTexture), and the sky and the fog (ClientLevel.getSkyColor, FogRenderer)
        var dim = level.dimensionType(); boolean end = dim.effectsLocation().equals(BuiltinDimensionTypes.END_EFFECTS), nether = dim.effectsLocation().equals(BuiltinDimensionTypes.NETHER_EFFECTS); Biome b = level.getBiome(at).value(); float rain = box != null ? 0 : level.getRainLevel(1), storm = box != null ? 0 : level.getThunderLevel(1);
        time = box != null ? 0 : level.getTimeOfDay(1) * 2 * Math.PI; float noon = (float) Math.cos(time) * 2, day = Mth.clamp(noon + 0.8f, 0, 1) * (1 - rain * 5 / 16) * (1 - storm * 5 / 16) * 0.8f + 0.2f, bright = Mth.clamp(noon + 0.5f, 0, 1); boolean night = box == null && g.hasEffect(MobEffects.NIGHT_VISION);
        for (int s = 0; s < 16; s++) for (int l = 0; l < 16; l++) { float a = glow(dim.ambientLight(), s) * (day * 0.95f + 0.05f), f = glow(dim.ambientLight(), l) * 1.5f; float[] c = {f + a * (day * 0.65f + 0.35f), f * ((f * 0.6f + 0.4f) * 0.6f + 0.4f) + a * (day * 0.65f + 0.35f), f * (f * f * 0.6f + 0.4f) + a};
            if (end) { c[0] = Mth.lerp(0.25f, f, 0.99f); c[1] = Mth.lerp(0.25f, f * ((f * 0.6f + 0.4f) * 0.6f + 0.4f), 1.12f); c[2] = Mth.lerp(0.25f, f * (f * f * 0.6f + 0.4f), 1); } float most = 0; for (int i = 0; i < 3; i++) most = Math.max(most, c[i] = Mth.clamp(end ? c[i] : c[i] * 0.96f + 0.03f, 0, 1));
            for (int i = 0; i < 3; i++) { float v = night ? c[i] / most : c[i], w = 1 - v; light[(s << 4 | l) * 3 + i] = Mth.clamp(Mth.lerp(0.5f, v, 1 - w * w * w * w) * 0.96f + 0.03f, 0, 1); } }
        float wet = (1 - rain * 0.75f) * (1 - storm * 0.75f); dome = rgb(b.getSkyColor()); float grey = (dome[0] * 0.3f + dome[1] * 0.59f + dome[2] * 0.11f) * (0.6f - 0.4f * storm); for (int i = 0; i < 3; i++) dome[i] = bright * (dome[i] * wet + grey * (1 - wet));
        float[] haze = rgb(b.getFogColor()); if (end) for (int i = 0; i < 3; i++) haze[i] *= 0.15f; else if (!nether) for (int i = 0; i < 3; i++) haze[i] = Mth.lerp(0.13f, haze[i] * (i < 2 ? bright * 0.94f + 0.06f : bright * 0.91f + 0.09f), dome[i]) * (1 - rain * 0.45f) * (1 - storm * 0.5f);
        double near = far - Mth.clamp(far / 10, 4, 64), last = far; if (nether) { near = far * 0.05; last = Math.min(far, 192) * 0.5; } wetEye = box == null && g.isEyeInFluid(FluidTags.WATER);
        if (box != null) { low = new BlockPos(box.minX(), box.minY(), box.minZ()); high = new BlockPos(box.maxX(), box.maxY(), box.maxZ()); near = 1e6; last = 2e6; /* (no haze, and one colour behind it) */ open = false; fog = haze; this.from = near; this.to = last; round = true; reach = off(low, high); return; }
        var blind = g.getEffect(MobEffects.BLINDNESS); var dark = g.getEffect(MobEffects.DARKNESS); boolean snow = level.getBlockState(at).is(Blocks.POWDER_SNOW), lava = g.isEyeInFluid(FluidTags.LAVA);
        if (lava) { near = g.hasEffect(MobEffects.FIRE_RESISTANCE) ? 0 : 0.25; last = near == 0 ? 5 : 1; haze = new float[] {0.6f, 0.1f, 0}; } else if (snow) { near = 0; last = 2; haze = new float[] {0.623f, 0.734f, 0.785f}; }
        else if (blind != null || dark != null) { last = blind != null ? 5 : 15; near = last * (blind != null ? 0.25 : 0.75); haze = new float[3]; }
        else if (wetEye) { float s = g.canBreatheUnderwater() || g.hasEffect(MobEffects.WATER_BREATHING) || g.hasEffect(MobEffects.CONDUIT_POWER) ? 600 : g.getMaxAirSupply() - g.getAirSupply(); near = -8; last = Math.min(far, 96 * Math.max(0.25, Math.min(1, s / 100) * 0.6 + Mth.clamp((s - 100) / 500, 0, 1) * 0.4) * (level.getBiome(at).is(BiomeTags.HAS_CLOSER_WATER_FOG) ? 0.85 : 1)); haze = rgb(b.getWaterFogColor()); } // (his eyes get used to it; how long he's been under his air says)
        open = !end && !nether && last == far; fog = haze; this.from = near; this.to = last; round = last != far; reach = Math.min(far, last);
    }
    private static float glow(float ambient, int l) { float f = l / 15f; return Mth.lerp(ambient, f / (4 - 3 * f), 1); }
    private static float[] rgb(int c) { return new float[] {(c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f}; }

    // ------------------------------------------------------------------ on its own thread

    private static Paint paint; private static void paints() { try { if (paint == null) paint = Paint.live(); } catch (IOException e) { throw new java.io.UncheckedIOException(e); } }
    /** How a block looks: a whole cube or these boxes (six numbers each), its sides' colours, what the biome's tint is (grass, leaves, water or always the same), whether it's a plant of blades (what the game sets a bit off its middle), and how much light it gives, 0 to 15. */
    private record Look(BlockState of, boolean whole, float[] boxes, int[] sides, int tint, boolean blades, int glow) { }
    private static final Map<BlockState, Look> LOOKS = new IdentityHashMap<>(); private static final Look NONE = new Look(Blocks.AIR.defaultBlockState(), false, new float[0], new int[12], 0, false, 0);
    /** What else of its state a player sees, each as the first value that looks like it: how ripe, how wet, lit or not. A number always, the rest where it isn't the default; how it joins what's beside it (north, up) isn't said. */
    static java.util.stream.Stream<String> shows(BlockState s) { paints(); return s.getProperties().stream().filter(p -> !Layers.set(p) && net.minecraft.core.Direction.byName(p.getName()) == null).map(p -> shows(s, p)).filter(java.util.Objects::nonNull); }
    private static <T extends Comparable<T>> String shows(BlockState s, Property<T> p) {
        java.util.List<T> like = p.getPossibleValues().stream().filter(v -> { Look a = look(s), b = look(s.setValue(p, v)); return a.glow == b.glow && java.util.Arrays.equals(a.sides, b.sides); }).toList();
        return like.size() == p.getPossibleValues().size() || !(p instanceof IntegerProperty) && like.contains(s.getBlock().defaultBlockState().getValue(p)) ? null : p.getName() + "=" + p.getName(like.get(0));
    }
    private static Look look(BlockState s) {
        Look k = LOOKS.get(s); if (k != null) return k;
        if (s.getRenderShape() == RenderShape.INVISIBLE && !s.hasBlockEntity() && s.getFluidState().isEmpty()) k = NONE; // (a barrier)
        else { VoxelShape v; try { v = s.getOcclusionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); if (v.isEmpty()) v = s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); } catch (RuntimeException e) { v = Shapes.block(); } if (s.getBlock() instanceof BaseFireBlock) v = Shapes.block(); // (its own is the ground it burns on)
            MapColor map = s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); float[] b = boxes(v); int glow = s.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); k = new Look(s, Block.isShapeFullBlock(v), b, laid(paint.block(s), b, s, glow), s.is(BlockTags.LEAVES) || s.is(Blocks.VINE) ? 1 : map == MapColor.WATER ? 2 : map == MapColor.GRASS || map == MapColor.PLANT || map.col == 0 ? 0 : map.col, s.hasOffsetFunction(), glow); }
        LOOKS.put(s, k); return k;
    }
    /** The paint of a side smaller than a block's lies on what there is of it (a torch: two of its texture's sixteen columns). Leaves are solid, as with the game's fast graphics: evened out, their holes would make them blue glass.
     * Something thin that stands is as much thinner as it's unpainted, and a small thing that burns is the brighter the more light it gives: that's how a torch shows. */
    private static int[] laid(int[] by, float[] b, BlockState s, int glow) {
        boolean solid = s.is(BlockTags.LEAVES); int[] out = by.clone(); for (int i = 0; i < 12; i++) { float most = solid ? 0.01f : 0; for (int j = 0; j < b.length && !solid; j += 6) { float x = b[j + 3] - b[j], y = b[j + 4] - b[j + 1], z = b[j + 5] - b[j + 2]; most = Math.max(most, i < 4 ? x * z : i < 8 ? x * y : y * z); } if (most > 0) out[i] = Math.min(255, (int) ((by[i] >>> 24) / most)) << 24 | by[i] & 0xFFFFFF; if (glow > 0 && most > 0 && most < 0.99f) { int c = out[i]; float up = 1 + (255f / Math.max(1, Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255))) - 1) * glow * glow / 225; out[i] = c & 0xFF000000 | (int) ((c >> 16 & 255) * up) << 16 | (int) ((c >> 8 & 255) * up) << 8 | (int) ((c & 255) * up); } }
        float a = ((out[4] >>> 24) + (out[5] >>> 24)) / 255f; if (b.length == 6 && b[3] - b[0] <= 0.5 && b[5] - b[2] <= 0.5 && a > 0 && a < 1 && !s.hasOffsetFunction()) { for (int i = 0; i < 3; i += 2) { float mid = (b[i] + b[i + 3]) / 2, half = (b[i + 3] - b[i]) / 2 * a; b[i] = mid - half; b[i + 3] = mid + half; } for (int i = 0; i < 12; i++) if (out[i] >>> 24 > 0) out[i] |= 0xFF000000; }
        return out;
    }
    private static float[] boxes(VoxelShape v) { List<AABB> l = v.toAabbs(); float[] out = new float[6 * l.size()]; int i = 0; for (AABB b : l) for (double d : new double[] {b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ}) out[i++] = (float) d; return out; }
    private final Map<Biome, int[]> tints = new IdentityHashMap<>();
    /** The biome's colour of grass, leaves and water. The game takes the first two from a picture only a player has: it runs evenly between three corners, hot and wet, hot and dry, cold. */
    private int tint(int kind, int x, int y, int z) {
        if (kind > 2) return kind; LevelChunk c = chunk(x >> 4, z >> 4); if (c == null) return 0xFFFFFF;
        return tints.computeIfAbsent(c.getNoiseBiome(x >> 2, y >> 2, z >> 2).value(), b -> { var w = b.getModifiedClimateSettings(); var s = b.getModifiedSpecialEffects(); float hot = Mth.clamp(w.temperature(), 0, 1), damp = Mth.clamp(w.downfall(), 0, 1) * hot;
            return new int[] {s.getGrassColorModifier().modifyColor(x, z, s.getGrassColorOverride().orElse(between(hot, damp, 0x47CD33, 0xBFB755, 0x80B497))), s.getFoliageColorOverride().orElse(between(hot, damp, 0x1ABF00, 0xAEA42A, 0x60A17B)), b.getWaterColor()}; })[kind];
    }
    private static int between(float hot, float damp, int wet, int dry, int cold) { int out = 0; for (int i = 0; i < 24; i += 8) out |= Math.round((wet >> i & 255) * damp + (dry >> i & 255) * (hot - damp) + (cold >> i & 255) * (1 - hot)) << i; return out; }
    private LevelChunk chunk(int x, int z) { int i = x - cx + r, j = z - cz + r; return i < 0 || j < 0 || i > 2 * r || j > 2 * r ? null : land[i * (2 * r + 1) + j]; }

    /** One of those there, as boxes with a colour each, for a line that is turned to it instead. */
    private record Figure(double x, double y, double z, double sin, double cos, float[] boxes, int[] colours, double mid, double size, int lit) { }
    private final List<Figure> figures = new ArrayList<>();
    private void figure(Seen s) {
        int own = 0xB0B0B0, face = 0; if (s.own.getItem() instanceof SpawnEggItem egg) { own = egg.getColor(0); face = egg.getColor(1) | 0xFF000000; } else if (!s.own.isEmpty()) own = paint.item(s.own); if (s.person) { own = 0x7A8794; face = 0xFFC69C7E; }
        List<float[]> b = new ArrayList<>(); List<Integer> c = new ArrayList<>(); boolean stands = s.alive && s.high > 2.2 * s.wide; float px = stands ? s.high / 32 : 1, w = s.wide / 2, h = s.high;
        if (stands) { if (!s.unseen) { for (float[] q : new float[][] {{-4, 0, -2, -0.2f, 12, 2}, {0.2f, 0, -2, 4, 12, 2}, {-4, 12, -2, 4, 24, 2}, {-8, 12, -2, -4, 24, 2}, {4, 12, -2, 8, 24, 2}, {-4, 24, -4, 4, 32, 4}}) { b.add(q); c.add(own); } if (face != 0) { b.add(new float[] {-3.5f, 24.5f, 3.9f, 3.5f, 30, 4.1f}); c.add(face); } }
            float[][] on = {{-4.6f, 28, -4.6f, 4.6f, 32.7f, 4.6f}, {-4.5f, 12, -2.5f, 4.5f, 24.4f, 2.5f}, {-4.3f, 5, -2.3f, 4.3f, 13, 2.3f}, {-4.5f, 0, -2.5f, 4.5f, 5, 2.5f}, {-6.8f, 11, 2, -5.2f, 14, 13}, {5.2f, 9, 2, 6.8f, 19, 4}}; for (int i = 0; i < 6; i++) if (!s.worn[i].isEmpty()) { b.add(on[i]); c.add(paint.item(s.worn[i])); if (i == 1) for (int k = -1; k <= 1; k += 2) { b.add(new float[] {6.2f * k - 2.3f, 17, -2.4f, 6.2f * k + 2.3f, 24.4f, 2.4f}); c.add(paint.item(s.worn[i])); } } }
        else if (s.four && !s.unseen) { for (float[] q : new float[][] {{-0.8f, 0, -1.2f, -0.3f, 0.5f, -0.7f}, {0.3f, 0, -1.2f, 0.8f, 0.5f, -0.7f}, {-0.8f, 0, 0.6f, -0.3f, 0.5f, 1.1f}, {0.3f, 0, 0.6f, 0.8f, 0.5f, 1.1f}, {-0.8f, 0.5f, -1.25f, 0.8f, 0.93f, 1.2f}, {-0.5f, 0.68f, 1.2f, 0.5f, 1.05f, 1.95f}}) { b.add(new float[] {q[0] * w, q[1] * h, q[2] * w, q[3] * w, q[4] * h, q[5] * w}); c.add(own); }
            if (face != 0) { b.add(new float[] {-0.4f * w, 0.72f * h, 1.95f * w, 0.4f * w, 0.95f * h, 2 * w}); c.add(face); } }
        else if (!s.unseen) { b.add(new float[] {-w, 0, -w, w, h, w}); c.add(own); if (face != 0) { b.add(new float[] {-w * 0.6f, h * 0.5f, w, w * 0.6f, h * 0.9f, w + 0.02f}); c.add(face); } }
        if (b.isEmpty()) return; float[] all = new float[6 * b.size()]; for (int i = 0; i < all.length; i++) all[i] = b.get(i / 6)[i % 6] * px; double a = Math.toRadians(s.turned); BlockPos at = BlockPos.containing(s.at.x, s.at.y + h / 2, s.at.z);
        figures.add(new Figure(eye.x - s.at.x, eye.y - s.at.y, eye.z - s.at.z, Math.sin(a), Math.cos(a), all, c.stream().mapToInt(i -> i).toArray(), h / 2.0, Math.sqrt(h * h / 4 + 4 * w * w) + 0.3, lit(at.getX(), at.getY(), at.getZ())));
    }

    private byte[] draw() throws IOException { return png(List.of(this)); }
    /** Two of them side by side, the next two under them. */
    private static byte[] png(List<Picture> views) throws IOException {
        paints(); int n = views.size(); BufferedImage out = new BufferedImage(W * Math.min(n, 2), H * ((n + 1) / 2), BufferedImage.TYPE_INT_RGB); for (int i = 0; i < n; i++) views.get(i).draw(out, i % 2 * W, i / 2 * H); return png(out);
    }
    private static byte[] png(BufferedImage out) throws IOException {
        ByteArrayOutputStream png = new ByteArrayOutputStream(); javax.imageio.ImageIO.write(out, "png", png); return png.toByteArray();
    }
    private static final int DIGIT = 12, TOP = 20;
    /** Its box from straight above, every line down: a block is as big at the edge as in the middle. North is up. */
    private BufferedImage above() {
        paints(); java.util.Arrays.fill(fog, 0); BoundingBox b = BoundingBox.fromCorners(low, high); int k = scale(b), step = step(b), side = DIGIT * edge(b); BufferedImage out = new BufferedImage(side + b.getXSpan() * k, TOP + b.getZSpan() * k, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < b.getZSpan() * k; j++) for (int i = 0; i < b.getXSpan() * k; i++) {
            eye = new Vec3(low.getX() + (i + 0.49) / k, high.getY() + 2, low.getZ() + (j + 0.49) / k); /* (0.49: never right on the edge of a box) */ int c = line(0, -1, 0); boolean x = i % k == 0 && (low.getX() + i / k) % step == 0, z = j % k == 0 && (low.getZ() + j / k) % step == 0;
            out.setRGB(side + i, TOP + j, x || z ? (c >> 1 & 0x7F7F7F) + ((c >> 8 & 255) < 128 ? 0x7F7F7F : 0) : c); if (x && j == 0) number(out, side + i, low.getX() + i / k); if (z && i == 0) number(out, -1 - j, low.getZ() + j / k); }
        return out;
    }
    /** Three points by five a digit, three times as big. (No letters of Java's: a server's machine may have none) */
    private static final int[] DIGITS = {0b111101101101111, 0b010110010010111, 0b111001111100111, 0b111001111001111, 0b101101111001001, 0b111100111001111, 0b111100111101111, 0b111001001001001, 0b111101111101111, 0b111101111001111, 0b000000111000000};
    /** at: how far along the top edge; below nothing: down the left one. */
    private static void number(BufferedImage out, int at, int n) {
        String s = "" + n; for (int i = 0; i < s.length() * 9 * 15; i++) { int d = i / 135, x = i % 9, y = i / 9 % 15, px = Math.max(at, 0) + d * DIGIT + x, py = (at < 0 ? TOP - 1 - at : 2) + y; if ((DIGITS[s.charAt(d) == '-' ? 10 : s.charAt(d) - '0'] >> 14 - (y / 3 * 3 + x / 3) & 1) != 0 && px < out.getWidth() && py < out.getHeight()) out.setRGB(px, py, 0xFFFFFF); }
    }
    private void draw(BufferedImage out, int left, int top) {
        seen.forEach(this::figure);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) { double a = (2 * (x + 0.5) / W - 1) * V * W / H, b = (1 - 2 * (y + 0.5) / H) * V; Vec3 d = new Vec3(front.x + right.x * a + up.x * b, front.y + right.y * a + up.y * b, front.z + right.z * a + up.z * b).normalize(); out.setRGB(left + x, top + y, line(d.x, d.y, d.z)); }
    }

    /** A box of cells, when that's what he asked for: what his lines have met in each. plan: a design and the place round it; that's all there is then. */
    private BlockState[] cells, plan; private BlockPos low, high;
    /** Where a cell of the box a to b is in its row, x first, then z, then y; -1: not in it. */
    private static int in(BlockPos a, BlockPos b, int x, int y, int z) { return x < a.getX() || y < a.getY() || z < a.getZ() || x > b.getX() || y > b.getY() || z > b.getZ() ? -1 : ((y - a.getY()) * (b.getZ() - a.getZ() + 1) + z - a.getZ()) * (b.getX() - a.getX() + 1) + x - a.getX(); }
    /** To the far end of that box, from his eye. */
    private double off(BlockPos a, BlockPos b) { return 1 + new Vec3(Math.max(Math.abs(a.getX() - eye.x), Math.abs(b.getX() + 1 - eye.x)), Math.max(Math.abs(a.getY() - eye.y), Math.abs(b.getY() + 1 - eye.y)), Math.max(Math.abs(a.getZ() - eye.z), Math.abs(b.getZ() + 1 - eye.z))).length(); }
    /** What stands there: in the world, or by the plan. */
    private BlockState state(int x, int y, int z) {
        if (plan != null) { int i = in(low, high, x, y, z); return i < 0 || plan[i] == null ? NONE.of : plan[i]; }
        LevelChunk c = y < minY || y >= maxY ? null : chunk(x >> 4, z >> 4); if (c == null) return NONE.of; LevelChunkSection s = c.getSections()[y - minY >> 4]; return s.hasOnlyAir() ? NONE.of : s.getBlockState(x & 15, y & 15, z & 15);
    }
    private BlockState[] scan(BlockPos a, BlockPos b) {
        paints(); low = a; high = b; int w = b.getX() - a.getX() + 1, d = b.getZ() - a.getZ() + 1; cells = new BlockState[w * d * (b.getY() - a.getY() + 1)];
        reach = Math.min(reach, off(a, b));
        for (int i = 0; i < cells.length; i++) { int x = a.getX() + i % w, z = a.getZ() + i / w % d, y = a.getY() + i / w / d; LevelChunk c = chunk(x >> 4, z >> 4); if (c == null || y < minY || y >= maxY) continue; BlockState s = c.getSections()[y - minY >> 4].getBlockState(x & 15, y & 15, z & 15); Look k = look(s); FluidState f = s.getFluidState();
            if (k.boxes.length > 0 && !(s.getBlock() instanceof LiquidBlock)) aim(k.boxes, i, s, x, y, z); if (k.boxes.length == 0 || !f.isEmpty()) aim(new float[] {0, 0, 0, 1, f.isEmpty() ? 1 : f.getOwnHeight(), 1}, i, s, x, y, z); }
        return cells;
    }
    /** Lines to five points of each side those boxes turn to him, till one has met what's there. (Where they aim comes from what's there; whether he sees it, from the line.) */
    private void aim(float[] b, int i, BlockState s, int x, int y, int z) {
        double[] e = {eye.x - x, eye.y - y, eye.z - z}, p = new double[3]; final double[][] on = {{0.5, 0.5}, {0.1, 0.1}, {0.9, 0.1}, {0.1, 0.9}, {0.9, 0.9}};
        for (int j = 0; j < b.length; j += 6) for (int k = 0; k < 3; k++) { if (e[k] > b[j + k] && e[k] < b[j + k + 3]) continue; int u = (k + 1) % 3, v = (k + 2) % 3; p[k] = e[k] <= b[j + k] ? b[j + k] + 1e-3 : b[j + k + 3] - 1e-3;
            for (double[] q : on) { if (cells[i] == s) return; p[u] = Mth.lerp(q[0], b[j + u], b[j + u + 3]); p[v] = Mth.lerp(q[1], b[j + v], b[j + v + 3]); Vec3 d = new Vec3(p[0] - e[0], p[1] - e[1], p[2] - e[2]).normalize(); line(d.x, d.y, d.z); } }
    }
    /** A line has met that there. (What stands in water rather than the water.) */
    private void met(BlockState s, int x, int y, int z) {
        int i = cells == null ? -1 : in(low, high, x, y, z); if (i >= 0 && (cells[i] == null || cells[i].getBlock() instanceof LiquidBlock)) cells[i] = s;
    }

    private final BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
    /** Both kinds of light there, as `light` has them. shortcut: a plan is all in daylight, what its own lamps and walls make of it isn't worked out; when he plans by the light. */
    private int lit(int x, int y, int z) { if (plan != null) return 15 << 4; cell.set(x, y, z); return sun.getLightValue(cell) << 4 | lamps.getLightValue(cell); }

    // the line it's on: what has come together, how much still gets through, and the nearest creature on it
    private float red, green, blue, left; private double wayX, wayY, wayZ, metre, hitAt, whoAt; private int hitOn, hitBox, whoOn; private Figure who; private int whoBox;

    private int line(double dx, double dy, double dz) {
        red = green = blue = 0; left = 1; wayX = dx; wayY = dy; wayZ = dz; metre = round ? 1 : Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy)); who = null; whoAt = Double.MAX_VALUE;
        for (Figure f : figures) { double b = -(f.x * dx + (f.y - f.mid) * dy + f.z * dz), cc = f.x * f.x + (f.y - f.mid) * (f.y - f.mid) + f.z * f.z; if (b < -f.size || cc - b * b > f.size * f.size) continue;
            if (hit(f.boxes, f.x * f.cos + f.z * f.sin, f.y, f.z * f.cos - f.x * f.sin, dx * f.cos + dz * f.sin, dy, dz * f.cos - dx * f.sin) && hitAt < whoAt) { whoAt = hitAt; who = f; whoOn = hitOn; whoBox = hitBox; } }
        int x = Mth.floor(eye.x), y = Mth.floor(eye.y), z = Mth.floor(eye.z), sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1; double ix = 1 / dx, iy = 1 / dy, iz = 1 / dz, t = 0; int on = -1; boolean wet = wetEye; // (on: the side it comes in by; -1: his eye's own cell)
        LevelChunk ch = null; int hx = Integer.MIN_VALUE, hz = 0; LevelChunkSection[] secs = null; LevelChunkSection sec = null;
        while (t * metre < reach && left > 0.02f) {
            double tx = ((sx > 0 ? x + 1 : x) - eye.x) * ix, ty = ((sy > 0 ? y + 1 : y) - eye.y) * iy, tz = ((sz > 0 ? z + 1 : z) - eye.z) * iz; if (dx == 0) tx = Double.MAX_VALUE; if (dy == 0) ty = Double.MAX_VALUE; if (dz == 0) tz = Double.MAX_VALUE;
            if (y < minY || y >= maxY) { if (y < minY == dy <= 0) break; }
            else {
                if (plan == null) { if (x >> 4 != hx || z >> 4 != hz || ch == null) { hx = x >> 4; hz = z >> 4; ch = chunk(hx, hz); if (ch == null) break; secs = ch.getSections(); } // (land that isn't there: a player sees the sky)
                sec = secs[y - minY >> 4]; }
                if (plan == null && sec.hasOnlyAir() && cells == null) { // (out of these 16 in one go)
                    wet = false; int bx = x & ~15, by = y & ~15, bz = z & ~15; tx = dx == 0 ? Double.MAX_VALUE : ((sx > 0 ? bx + 16 : bx) - eye.x) * ix; ty = dy == 0 ? Double.MAX_VALUE : ((sy > 0 ? by + 16 : by) - eye.y) * iy; tz = dz == 0 ? Double.MAX_VALUE : ((sz > 0 ? bz + 16 : bz) - eye.z) * iz; t = Math.min(tx, Math.min(ty, tz));
                    x = t == tx ? sx > 0 ? bx + 16 : bx - 1 : Mth.clamp(Mth.floor(eye.x + dx * t), bx, bx + 15); y = t == ty && t != tx ? sy > 0 ? by + 16 : by - 1 : Mth.clamp(Mth.floor(eye.y + dy * t), by, by + 15); z = t == tz && t != tx && t != ty ? sz > 0 ? bz + 16 : bz - 1 : Mth.clamp(Mth.floor(eye.z + dz * t), bz, bz + 15);
                    on = t == tx ? sx > 0 ? 4 : 5 : t == ty ? sy > 0 ? 0 : 1 : sz > 0 ? 2 : 3; continue;
                }
                BlockState s = plan != null ? state(x, y, z) : sec.getBlockState(x & 15, y & 15, z & 15);
                if (s.isAir()) { wet = false; met(s, x, y, z); }
                else {
                    Look k = look(s); if (k == NONE) met(k.of, x, y, z); double at = Double.MAX_VALUE; int side = on; if (k.whole) { if (on >= 0) at = t; } else if (k.boxes.length > 0 && hit(k.boxes, eye.x - x, eye.y - y, eye.z - z, dx, dy, dz)) { at = hitAt; side = hitOn; }
                    FluidState f = s.getFluidState(); if (f.isEmpty()) wet = false;
                    else { float top = state(x, y + 1, z).getFluidState().getType().isSame(f.getType()) ? 1 : f.getOwnHeight(); double out = Math.min(tx, Math.min(ty, tz));
                        if (!(wet && eye.y + dy * t - y <= top + 1e-4)) { wet = hit(new float[] {0, 0, 0, 1, top, 1}, eye.x - x, eye.y - y, eye.z - z, dx, dy, dz); if (wet) { double sat = hitAt; int son = hitOn; if (at < sat) { block(k, side, at, x, y, z); at = Double.MAX_VALUE; } if (left > 0.02f) block(look(f.createLegacyBlock()), son, sat, x, y, z); } }
                        wet &= eye.y + dy * out - y <= top + 1e-4; }
                    if (at < Double.MAX_VALUE && left > 0.02f) block(k, side, at, x, y, z);
                }
            }
            t = Math.min(tx, Math.min(ty, tz)); if (t == tx) { x += sx; on = sx > 0 ? 4 : 5; } else if (t == ty) { y += sy; on = sy > 0 ? 0 : 1; } else { z += sz; on = sz > 0 ? 2 : 3; }
        }
        if (left > 0.02f && who != null && whoAt * metre < reach) someone(); if (left > 0) sky(dx, dy, dz);
        return Mth.clamp(Math.round(red * 255), 0, 255) << 16 | Mth.clamp(Math.round(green * 255), 0, 255) << 8 | Mth.clamp(Math.round(blue * 255), 0, 255);
    }
    /** The nearest of these boxes on a line from there: hitAt, hitOn (the side: down up north south west east), hitBox. One he's inside of doesn't count. */
    private boolean hit(float[] b, double ox, double oy, double oz, double dx, double dy, double dz) {
        hitAt = Double.MAX_VALUE;
        for (int i = 0; i < b.length; i += 6) {
            double x0 = (b[i] - ox) / dx, x1 = (b[i + 3] - ox) / dx, y0 = (b[i + 1] - oy) / dy, y1 = (b[i + 4] - oy) / dy, z0 = (b[i + 2] - oz) / dz, z1 = (b[i + 5] - oz) / dz, nx = Math.min(x0, x1), ny = Math.min(y0, y1), nz = Math.min(z0, z1), in = Math.max(nx, Math.max(ny, nz));
            if (in <= 0 || in >= hitAt || in > Math.min(Math.max(x0, x1), Math.min(Math.max(y0, y1), Math.max(z0, z1)))) continue; hitAt = in; hitBox = i / 6; hitOn = in == nx ? dx > 0 ? 4 : 5 : in == ny ? dy > 0 ? 0 : 1 : dz > 0 ? 2 : 3;
        }
        return hitAt < Double.MAX_VALUE;
    }
    private static final float[] SHADE = {0.5f, 1, 0.8f, 0.8f, 0.6f, 0.6f};
    private void block(Look k, int side, double at, int x, int y, int z) {
        if (whoAt < at) { someone(); return; } int own = k.sides[2 * side], tinted = k.sides[2 * side + 1]; float a = (own >>> 24) / 255f, b = (tinted >>> 24) / 255f; if (a + b == 0) return; double px = eye.x + wayX * at - x, py = eye.y + wayY * at - y, pz = eye.z + wayZ * at - z;
        if (k.blades) { int n = (int) ((side < 4 ? px : pz) * 16) + x * 31 + z * 57; if (py > k.boxes[4] * 2 * (a + b) * ((n * 0x9E3779B9 >>> 24) / 255f)) return; b /= a + b; a = 1 - b; } // (each of its sixteen columns up to a height of its own: grass, no hedge)
        met(k.of, x, y, z);
        Direction d = Direction.from3DDataValue(side); int l = lit(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ()); if (!k.whole) { int in = lit(x, y, z); l = Math.max(l >> 4, in >> 4) << 4 | Math.max(l & 15, in & 15); } l = l & 240 | Math.max(l & 15, k.glow);
        int t = b == 0 ? 0 : Paint.times(tinted, tint(k.tint, x, y, z)); add(Math.min(1, a + b), ((own >> 16 & 255) * a + (t >> 16 & 255) * b) / (a + b), ((own >> 8 & 255) * a + (t >> 8 & 255) * b) / (a + b), ((own & 255) * a + (t & 255) * b) / (a + b), Math.max(k.glow / 15f, a + b < 0.99f ? SHADE[side] : SHADE[side] * open(side, x, y, z, px, py, pz)), l, at);
    }
    /** How open it is before that spot of a block's side (from 0 to 1 in the block, each way): darker toward the blocks standing beside it, as the game shades its corners. */
    private float open(int side, int x, int y, int z, double px, double py, double pz) {
        double u = side < 4 ? px : py, v = side == 2 || side == 3 ? py : pz, in = side < 2 ? py : side < 4 ? pz : px; int out = Math.abs(in - (side & 1)) < 1e-3 ? 2 * (side & 1) - 1 : 0, fx = side > 3 ? x + out : x, fy = side < 2 ? y + out : y, fz = side == 2 || side == 3 ? z + out : z; float all = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { // (each corner of the side is as open as the four cells round it, and between them evenly)
            double w = (i < 0 ? 1 - u : i > 0 ? u : 1) * (j < 0 ? 1 - v : j > 0 ? v : 1) / 4; boolean shut = (i != 0 || j != 0) && shuts(side < 4 ? fx + i : fx, side < 2 ? fy : side < 4 ? fy + j : fy + i, side < 2 || side > 3 ? fz + j : fz); all += (float) (w * (shut ? 0.2 : 1)); }
        return all;
    }
    private boolean shuts(int x, int y, int z) { BlockState b = state(x, y, z); return b.canOcclude() && look(b).whole; }
    private void someone() { int c = who.colours[whoBox]; add(1, c >> 16 & 255, c >> 8 & 255, c & 255, SHADE[whoOn], who.lit, whoAt); }
    private void add(float a, float r, float g, float b, float shade, int l, double at) {
        float mist = (float) Mth.clamp((at * metre - from) / (to - from), 0, 1), k = left * a, clear = k * (1 - mist) * shade / 255; red += r * light[l * 3] * clear + fog[0] * mist * k; green += g * light[l * 3 + 1] * clear + fog[1] * mist * k; blue += b * light[l * 3 + 2] * clear + fog[2] * mist * k; left -= k;
    }
    /** Where nothing is: the sky, hazy low down, with the sun or the moon in it. */
    private void sky(double dx, double dy, double dz) {
        float mist = !open || dy <= 0 ? 1 : (float) Math.min(1, 16 / dy / reach), r = Mth.lerp(mist, dome[0], fog[0]), g = Mth.lerp(mist, dome[1], fog[1]), b = Mth.lerp(mist, dome[2], fog[2]);
        if (open && level.getRainLevel(1) < 0.5f) { double toSun = -Math.sin(time) * dx + Math.cos(time) * dy, across = Math.cos(time) * dx + Math.sin(time) * dy; boolean disc = Math.abs(across / toSun) < 0.08 && Math.abs(dz / toSun) < 0.08; if (disc && toSun > 0) { r = 1; g = 1; b = 0.85f; } else if (disc && Math.abs(across / toSun) < 0.05 && Math.abs(dz / toSun) < 0.05) { r = g = 0.85f; b = 0.9f; } }
        red += r * left; green += g * left; blue += b * left; left = 0;
    }
}
