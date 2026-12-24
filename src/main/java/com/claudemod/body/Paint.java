package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;

/**
 * What colour things are to a player: each side of a block the average of the texture its game paints there, by the block's own state and model, and an item by its picture. A mod's lie in its own file, on a server too.
 * The game's own don't, so what they come to is in a table, claude/colours.txt: the averages of its textures, the models mods build on, its blocks and its items. Stage 3481 makes it from a player's jar and says when it's no longer true.
 */
public final class Paint {
    /** One side of a model: which way it faces, its texture or the slot for one ("#side"), how much of a block's side it is, whether the biome colours it, and whether it lies on the one before it. */
    private record Side(Direction to, String of, float area, boolean tint, boolean over) { }
    /** A model with its parents': its sides, null for one without any, and what its slots hold. */
    private record Model(List<Side> sides, Map<String, String> slots) { }

    private final Function<ResourceLocation, byte[]> files; private final Map<String, Integer> textures = new HashMap<>(), items = new HashMap<>(); private final Map<String, List<Side>> bases = new HashMap<>(); private final Map<String, int[][]> blocks = new HashMap<>();
    /** @param files what lies in the mods' files, or a player's jar */
    Paint(Function<ResourceLocation, byte[]> files, List<String> table) {
        this.files = files;
        for (String l : table) { String[] w = l.split(" "); switch (w[0]) {
            case "t" -> textures.put(w[1], hex(w[2]));
            case "i" -> items.put(w[1], hex(w[2]));
            case "m" -> bases.put(w[1], Arrays.stream(w).skip(2).map(s -> { String[] p = s.split(":"); return new Side(Direction.from3DDataValue(p[0].charAt(0) - '0'), p[1], Float.parseFloat(p[2]), p[0].indexOf('t') > 0, p[0].indexOf('o') > 0); }).toList());
            case "b" -> blocks.put(w[1], Arrays.stream(w).skip(2).flatMap(s -> { int x = s.indexOf('*'); return java.util.Collections.nCopies(x < 0 ? 1 : Integer.parseInt(s.substring(0, x)), look(s.substring(x + 1))).stream(); }).toArray(int[][]::new));
            default -> throw new IllegalArgumentException(l); } }
    }
    /** With the mods' files and the table. Not for the server's thread: it waits till the files are listed. */
    static Paint live() throws IOException {
        Mods.ready(); for (int i = 0; Mods.assets == null && i < 1200; i++) java.util.concurrent.locks.LockSupport.parkNanos(50_000_000);
        var assets = Mods.assets; if (assets == null) throw new IOException("the mods' files aren't listed after a minute"); // (the next picture tries again)
        return new Paint(id -> { var r = assets.getResource(id).orElse(null); if (r == null) return null; try (var in = r.open()) { return in.readAllBytes(); } catch (IOException e) { return null; } }, table());
    }
    private static List<String> table() throws IOException { try (var in = Paint.class.getResourceAsStream("/claude/colours.txt")) { return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList(); } }
    private static int hex(String s) { return Integer.parseUnsignedInt(s, 16); }

    // ------------------------------------------------------------------ what's asked of it

    /** A block's sides, down up north south west east, two colours each: what its texture has by itself and what the biome colours of it. Alpha: the share of the side that's painted. */
    int[] block(BlockState s) {
        int[][] known = blocks.get(name(BuiltInRegistries.BLOCK.getKey(s.getBlock()))); int i = known == null ? 0 : s.getBlock().getStateDefinition().getPossibleStates().indexOf(s); if (known != null && i < known.length) return known[i];
        int[] by = null; try { by = painted(s); } catch (RuntimeException e) { ClaudeMod.LOGGER.debug("[Claude mind] {}'s model can't be read (Paint.block)", s, e); }
        if (by != null) return by; int map = s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col; return all(0xFF000000 | (map == 0 ? 0x808080 : map), 0);
    }
    /** An item's colour, as it lies there or is worn. */
    int item(ItemStack s) {
        if (s.getItem() instanceof SpawnEggItem egg) return egg.getColor(0) | 0xFF000000; Integer c = picture(s.getItem());
        if (c == null) { if (!(s.getItem() instanceof BlockItem b)) return 0xFF808080; int[] by = block(b.getBlock().defaultBlockState()); return (by[2] >>> 24 >= by[3] >>> 24 ? by[2] : by[3]) | 0xFF000000; }
        var dye = s.get(DataComponents.DYED_COLOR); return (dye == null ? c : times(c, dye.rgb())) | 0xFF000000;
    }
    static int times(int c, int by) { return c & 0xFF000000 | (c >> 16 & 255) * (by >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (by >> 8 & 255) / 255 << 8 | (c & 255) * (by & 255) / 255; }

    // ------------------------------------------------------------------ out of the files

    private static String name(ResourceLocation id) { return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString(); }
    private JsonObject json(String folder, String id) { ResourceLocation at = ResourceLocation.parse(id); byte[] b = files.apply(at.withPath(folder + "/" + at.getPath() + ".json")); return b == null ? null : JsonParser.parseString(new String(b, StandardCharsets.UTF_8)).getAsJsonObject(); }
    /** The item's own flat picture; null: it's shown as something else. */
    private Integer picture(Item i) {
        String id = name(BuiltInRegistries.ITEM.getKey(i)); return items.computeIfAbsent(id, k -> { ResourceLocation at = ResourceLocation.parse(k); Map<String, String> in; try { in = model(at.withPrefix("item/").toString()).slots; } catch (RuntimeException e) { return null; }
            float[] sum = new float[5]; for (int n = 0; in.containsKey("layer" + n); n++) lay(sum, 0, texture(filled("#layer" + n, in)), 1, n > 0); return sum[3] == 0 ? null : mixed(sum, 0, sum[3]); });
    }
    private int[] painted(BlockState s) {
        List<Side> sides = new ArrayList<>(); String[] dust = {null}; var id = BuiltInRegistries.BLOCK.getKey(s.getBlock()); JsonObject b = json("blockstates", id.toString()); if (b == null) return null;
        if (b.has("variants")) for (var e : b.getAsJsonObject("variants").entrySet()) if (Arrays.stream(e.getKey().split(",")).allMatch(p -> p.indexOf('=') < 0 || has(s, p.substring(0, p.indexOf('=')), p.substring(p.indexOf('=') + 1)))) { turned(e.getValue(), sides, dust); break; }
        if (b.has("multipart")) for (JsonElement e : b.getAsJsonArray("multipart")) { JsonObject p = e.getAsJsonObject(); if (!p.has("when") || when(s, p.getAsJsonObject("when"))) turned(p.get("apply"), sides, dust); }
        if (!sides.isEmpty()) { int[] out = mix(sides); if (out != null) return out; }
        if (dust[0] == null || s.hasBlockEntity() && s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col != 0) return null; // (a chest, a bed: drawn by code, and its crumbs are some plank's)
        int c = texture(dust[0]); return c == 0 ? null : s.getBlock() instanceof LiquidBlock && s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) == MapColor.WATER ? all(0, c) : all(c, 0);
    }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static boolean has(BlockState s, String key, String value) {
        Property p = s.getBlock().getStateDefinition().getProperty(key); if (p == null) return false; String is = p.getName(s.getValue(p)); return Arrays.stream(value.split("\\|")).anyMatch(v -> v.startsWith("!") ? !v.substring(1).equals(is) : v.equals(is));
    }
    private static boolean when(BlockState s, JsonObject w) {
        for (String k : new String[] {"OR", "AND"}) if (w.has(k)) { var of = w.getAsJsonArray(k).asList().stream().map(JsonElement::getAsJsonObject); return k.equals("OR") ? of.anyMatch(x -> when(s, x)) : of.allMatch(x -> when(s, x)); }
        return w.entrySet().stream().allMatch(e -> has(s, e.getKey(), e.getValue().getAsString()));
    }
    /** A state's model as it stands there, turned; of several to choose from the first. */
    private void turned(JsonElement by, List<Side> out, String[] dust) {
        JsonObject m = (by.isJsonArray() ? by.getAsJsonArray().get(0) : by).getAsJsonObject(); if (!m.has("model")) return; Model is = model(m.get("model").getAsString()); int x = m.has("x") ? m.get("x").getAsInt() / 90 & 3 : 0, y = m.has("y") ? m.get("y").getAsInt() / 90 & 3 : 0;
        if (is.slots.containsKey("particle")) dust[0] = filled("#particle", is.slots); if (is.sides == null) return;
        for (Side f : is.sides) { Direction to = f.to; for (int i = 0; i < x; i++) to = switch (to) { case NORTH -> Direction.DOWN; case DOWN -> Direction.SOUTH; case SOUTH -> Direction.UP; case UP -> Direction.NORTH; default -> to; }; for (int i = 0; i < y; i++) if (to.getAxis() != Direction.Axis.Y) to = to.getClockWise();
            String of = filled(f.of, is.slots); if (!of.startsWith("#")) out.add(new Side(to, of, f.area, f.tint, f.over)); }
    }
    private static String filled(String of, Map<String, String> slots) { for (int i = 0; i < 10 && of.startsWith("#") && slots.containsKey(of.substring(1)); i++) of = slots.get(of.substring(1)); return of; }
    private Model model(String id) {
        Map<String, String> slots = new HashMap<>(); List<Side> sides = null;
        for (int deep = 0; id != null && deep < 20; deep++) {
            List<Side> base = bases.get(name(ResourceLocation.parse(id))); if (base != null) { if (sides == null) sides = base; break; }
            JsonObject m = json("models", id); if (m == null) break; if (m.has("textures")) for (var e : m.getAsJsonObject("textures").entrySet()) if (e.getValue().isJsonPrimitive()) slots.putIfAbsent(e.getKey(), e.getValue().getAsString());
            if (sides == null && m.has("elements")) sides = sides(m.getAsJsonArray("elements")); id = m.has("parent") ? m.get("parent").getAsString() : null;
        }
        return new Model(sides, slots);
    }
    private static List<Side> sides(JsonArray elements) {
        List<Side> out = new ArrayList<>(); Set<String> had = new HashSet<>();
        for (JsonElement e : elements) { JsonObject b = e.getAsJsonObject(); if (!b.has("faces")) continue; float[] size = new float[3]; for (int i = 0; i < 3; i++) size[i] = Math.abs(b.getAsJsonArray("to").get(i).getAsFloat() - b.getAsJsonArray("from").get(i).getAsFloat()) / 16;
            for (var f : b.getAsJsonObject("faces").entrySet()) { Direction to = Direction.byName(f.getKey()); JsonObject o = f.getValue().getAsJsonObject(); if (to == null || !o.has("texture")) continue; float area = to.getAxis() == Direction.Axis.X ? size[1] * size[2] : to.getAxis() == Direction.Axis.Y ? size[0] * size[2] : size[0] * size[1];
                String of = o.get("texture").getAsString(); if (area > 0) out.add(new Side(to, of.startsWith("#") || of.contains("/") ? of : "#" + of, area, o.has("tintindex") && o.get("tintindex").getAsInt() >= 0, !had.add(to + " " + b.get("from") + b.get("to")))); } }
        return out;
    }

    // ------------------------------------------------------------------ averages

    /** A texture's average, alpha the share of it that's painted; 0: there's none. */
    private int texture(String id) {
        return textures.computeIfAbsent(name(ResourceLocation.parse(id)), k -> { ResourceLocation at = ResourceLocation.parse(k); byte[] b = files.apply(at.withPath("textures/" + at.getPath() + ".png")); if (b == null) return 0;
            try { BufferedImage p = javax.imageio.ImageIO.read(new ByteArrayInputStream(b)); if (p == null) return 0; boolean grey = p.getRaster().getNumBands() < 3 && !(p.getColorModel() instanceof IndexColorModel); int[] px = new int[4]; double r = 0, g = 0, bl = 0, a = 0; int n = p.getWidth() * p.getHeight();
                for (int y = 0; y < p.getHeight(); y++) for (int x = 0; x < p.getWidth(); x++) { int c; if (grey) { p.getRaster().getPixel(x, y, px); int v = px[0]; c = (p.getRaster().getNumBands() > 1 ? px[1] : 255) << 24 | v << 16 | v << 8 | v; } else c = p.getRGB(x, y); /* (getRGB would brighten a grey one) */ int w = c >>> 24; a += w; r += w * (c >> 16 & 255); g += w * (c >> 8 & 255); bl += w * (c & 255); }
                return a == 0 ? 0 : (int) Math.round(a / n) << 24 | (int) Math.round(r / a) << 16 | (int) Math.round(g / a) << 8 | (int) Math.round(bl / a); } catch (IOException | RuntimeException e) { return 0; } });
    }
    private static int[] all(int own, int tinted) { int[] out = new int[12]; for (int i = 0; i < 12; i++) out[i] = i % 2 == 0 ? own : tinted; return out; }
    /** That much of it onto what's there: beside it, or over it. */
    private static void lay(float[] sum, int k, int c, float area, boolean over) {
        float a = (c >>> 24) / 255f; int size = sum.length - 1; if (over && sum[size] > 0) for (int i = 0; i < size; i++) sum[i] *= 1 - a * area / sum[size]; else sum[size] += area;
        sum[k] += (c >> 16 & 255) * a * area; sum[k + 1] += (c >> 8 & 255) * a * area; sum[k + 2] += (c & 255) * a * area; sum[k + 3] += a * area;
    }
    private static int mixed(float[] sum, int k, float area) { float a = sum[k + 3]; return a <= 0 || area <= 0 ? 0 : Math.min(255, Math.round(a / area * 255)) << 24 | Math.round(sum[k] / a) << 16 | Math.round(sum[k + 1] / a) << 8 | Math.round(sum[k + 2] / a); }
    private int[] mix(List<Side> sides) {
        float[][] sum = new float[7][9]; for (Side f : sides) { int c = texture(f.of); for (int i : new int[] {f.to.get3DDataValue(), 6}) lay(sum[i], f.tint ? 4 : 0, c, f.area, f.over); }
        if (sum[6][3] + sum[6][7] == 0) return null; int[] out = new int[12]; for (int i = 0; i < 6; i++) { float[] by = sum[i][8] > 0 ? sum[i] : sum[6]; out[2 * i] = mixed(by, 0, by[8]); out[2 * i + 1] = mixed(by, 4, by[8]); } return out; // (a flower has no top: that's painted as the rest of it)
    }

    // ------------------------------------------------------------------ the table

    /** Of a block's look in the table: one side, or all six; "own+tinted". */
    private static int[] look(String s) { String[] by = s.split(","); int[] out = new int[12]; for (int i = 0; i < 6; i++) { String[] c = by[by.length == 1 ? 0 : i].split("\\+"); out[2 * i] = c[0].isEmpty() ? 0 : hex(c[0]); out[2 * i + 1] = c.length > 1 ? hex(c[1]) : 0; } return out; }
    private static String look(int[] by) { List<String> out = new ArrayList<>(); for (int i = 0; i < 6; i++) out.add((by[2 * i] == 0 ? "" : Integer.toHexString(by[2 * i])) + (by[2 * i + 1] == 0 ? "" : "+" + Integer.toHexString(by[2 * i + 1]))); return new HashSet<>(out).size() == 1 ? out.get(0) : String.join(",", out); }
    /** The tint the game gives these whatever the biome. */
    private static Integer fixed(BlockState s) {
        return s.is(Blocks.SPRUCE_LEAVES) ? Integer.valueOf(FoliageColor.getEvergreenColor()) : s.is(Blocks.BIRCH_LEAVES) ? Integer.valueOf(FoliageColor.getBirchColor()) : s.is(Blocks.LILY_PAD) ? Integer.valueOf(0x208030) : s.is(Blocks.REDSTONE_WIRE) ? Integer.valueOf(RedStoneWireBlock.getColorForPower(s.getValue(RedStoneWireBlock.POWER)))
            : s.is(Blocks.ATTACHED_MELON_STEM) || s.is(Blocks.ATTACHED_PUMPKIN_STEM) ? Integer.valueOf(0xE0C71C) : s.getBlock() instanceof StemBlock ? Integer.valueOf(s.getValue(StemBlock.AGE) * 32 << 16 | 255 - s.getValue(StemBlock.AGE) * 8 << 8 | s.getValue(StemBlock.AGE) * 4) : null;
    }
    /** The table, line by line, from a player's jar. */
    public static List<String> table(java.nio.file.Path client) throws IOException {
        try (var zip = new java.util.zip.ZipFile(client.toFile())) {
            Paint p = new Paint(id -> { var e = zip.getEntry("assets/" + id.getNamespace() + "/" + id.getPath()); if (e == null) return null; try (var in = zip.getInputStream(e)) { return in.readAllBytes(); } catch (IOException x) { throw new java.io.UncheckedIOException(x); } }, List.of());
            Map<String, String> out = new TreeMap<>();
            for (var e : java.util.Collections.list(zip.entries())) { String n = e.getName();
                if (n.matches("assets/minecraft/textures/block/.*\\.png")) { String k = n.substring(26, n.length() - 4); out.put("t " + k, Integer.toHexString(p.texture(k))); }
                if (n.matches("assets/minecraft/models/block/.*\\.json")) { String k = n.substring(24, n.length() - 5); Model m = p.model(k); if (m.sides == null) continue; List<String> l = m.sides.stream().map(f -> f.to.get3DDataValue() + (f.tint ? "t" : "") + (f.over ? "o" : "") + ":" + filled(f.of, m.slots).replace("minecraft:", "") + ":" + String.format(java.util.Locale.ROOT, "%.3g", f.area)).toList(); if (l.stream().anyMatch(s -> s.contains("#"))) out.put("m " + k, String.join(" ", l)); } }
            for (Block b : BuiltInRegistries.BLOCK) { var id = BuiltInRegistries.BLOCK.getKey(b); if (!id.getNamespace().equals("minecraft")) continue; List<String> runs = new ArrayList<>(); String was = null; int n = 0; boolean none = false;
                for (BlockState s : b.getStateDefinition().getPossibleStates()) { int[] by = p.painted(s); if (by == null) { none = true; break; } Integer tint = fixed(s); if (tint != null) for (int i = 0; i < 12; i += 2) if (by[i + 1] != 0) { by[i] = times(by[i + 1], tint); by[i + 1] = 0; }
                    String l = look(by); if (l.equals(was)) n++; else { if (was != null) runs.add((n > 1 ? n + "*" : "") + was); was = l; n = 1; } }
                if (!none) { runs.add((n > 1 ? n + "*" : "") + was); out.put("b " + id.getPath(), String.join(" ", runs)); } }
            for (Item i : BuiltInRegistries.ITEM) { var id = BuiltInRegistries.ITEM.getKey(i); Integer c = id.getNamespace().equals("minecraft") ? p.picture(i) : null; if (c != null) out.put("i " + id.getPath(), Integer.toHexString(c)); }
            return out.entrySet().stream().map(e -> e.getKey() + " " + e.getValue()).toList();
        }
    }
}
