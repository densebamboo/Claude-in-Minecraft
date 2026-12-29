package com.claudemod.body;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.FarSight;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.mind.Job;
import com.claudemod.mind.Tools;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.*;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.BitStorage;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Breaking blocks of a kind and fetching what they give, the nearest first, till that many more are on him: only what he has seen, or sees by the time he looks for the next. */
final class Collect implements Move {
    static final Act ACT = new Act("collect", "Break blocks of a kind and pick up what they give, the nearest you've seen first, till that many more are in your pack. When you've seen no more of them it's over.",
        "{\"type\":\"object\",\"properties\":{\"what\":{\"type\":\"string\",\"description\":\"the block, or #a tag for any of a kind: iron_ore, #logs, wheat[age=7]\"},\"count\":{\"type\":\"integer\",\"description\":\"how many more of what comes out of them\"},\"item\":{\"type\":\"string\",\"description\":\"fetch and count only this one of the things they give: flint, wheat_seeds\"}," + Order.SAYS + "},\"required\":[\"what\",\"count\"]}",
        (m, in) -> {
            String what = Tools.str(in, "what"); Collect c; try { c = new Collect(what, kind(what), in.get("count").getAsInt(), Tools.str(in, "item")); } catch (CommandSyntaxException e) { return "failed: " + e.getMessage(); }
            return c;
        });

    private final String what, item; private final Predicate<BlockState> is; private final int count; private int began; private Look look, poor; /** Where he began, till he has heard that the next one is far from there. */ private Vec3 here;
    private Map<Item, Integer> had; private final Set<Item> gives = new HashSet<>();
    /** What he's at: a dig of `at`, a step off `under`, the one he stands on, or fetching `thing`. */
    private Move now; private BlockPos at, under; private ItemEntity thing; private boolean dug, told, hot; private final Set<BlockPos> closed = new HashSet<>();
    /** What came out and lies there still; and how many of it whom he's with has picked up: fetched too. */
    private final Set<ItemEntity> lie = new HashSet<>(); private int handed;
    /** What stays, and why. */
    private final Map<BlockPos, String> left = new LinkedHashMap<>(); private final Map<ItemEntity, String> lost = new LinkedHashMap<>();
    /** The cells he can get to, all of them, and what that says of any block out of their reach. (On an islet in lava he asked for the way to each of 1,000 netherracks, 31 s.) */
    private List<BlockPos> all; private String none;
    private Collect(String what, Predicate<BlockState> is, int count, String item) { this.what = what; this.is = is; this.count = count; this.item = item; }

    /** As the game's own commands read it. */
    static Predicate<BlockState> kind(String what) throws CommandSyntaxException {
        return BlockStateParser.parseForTesting(BuiltInRegistries.BLOCK.asLookup(), what.toLowerCase(java.util.Locale.ROOT).replace(' ', '_'), false).map(
            b -> s -> s.is(b.blockState().getBlock()) && b.properties().entrySet().stream().allMatch(e -> s.getValue(e.getKey()).equals(e.getValue())),
            t -> s -> s.is(t.tag()) && t.vagueProperties().entrySet().stream().allMatch(e -> { var p = s.getBlock().getStateDefinition().getProperty(e.getKey()); return p != null && p.getValue(e.getValue()).filter(v -> v.equals(s.getValue(p))).isPresent(); }));
    }
    private boolean counts(Item i) { return item.isEmpty() ? gives.contains(i) : Dig.named(new ItemStack(i), item); }
    private int got(ClaudeEntity g) { return had == null ? 0 : Math.max(0, handed + Stacks.on(g).entrySet().stream().filter(e -> counts(e.getKey())).mapToInt(e -> e.getValue() - had.getOrDefault(e.getKey(), 0)).sum()); } // (one of his own set on the way: "-1 of 10")

    @Override public boolean fetches(ItemStack t) { return counts(t.getItem()); }
    @Override public String now() { return "collecting " + what + (now == null ? "" : ", " + now.now()); }
    @Override public End soon(ClaudeEntity g) {
        var lies = lie.stream().filter(ItemEntity::isAlive).toList(); int got = got(g), n = lies.stream().mapToInt(i -> i.getItem().getCount()).sum(); var far = lies.stream().max(Comparator.comparingDouble(g::distanceToSqr));
        return new End(got + n + (now instanceof Dig ? 1 : 0) >= count, (got - handed) + " of " + count + " on you" + (handed > 0 ? ", " + handed + " picked up by the one you're with" : "") + far.map(i -> ", " + n + " lying at " + Job.xyz(i.blockPosition())).orElse("") + (now instanceof Dig ? ", the next block at " + Job.xyz(at) : "") + (lost.isEmpty() ? "" : "; " + String.join("; ", lost.values())));
    }
    /** The block he's at, the way to what lies there, and for what's missing after that the pace he has had so far. */
    @Override public double left(ClaudeEntity g) {
        var lies = lie.stream().filter(ItemEntity::isAlive).toList(); int out = got(g) + lies.stream().mapToInt(i -> i.getItem().getCount()).sum(), more = count - out - (now instanceof PickUp ? 0 : 1); double n = now == null ? -1 : now instanceof PickUp ? 0 : now.left(g);
        return n < 0 || more > 0 && out == 0 ? -1 : n + lies.stream().mapToDouble(g::distanceTo).max().orElse(0) * Way.RUN + (more > 0 ? more * (g.tickCount - began) / (double) out : 0);
    }

    @Override public End tick(ClaudeEntity g, Keys k) {
        if (had == null) { had = Stacks.on(g); began = g.tickCount; here = g.position(); stood = Set.copyOf(Body.of(g).set.keySet()); FarSight.aboard(g, g.serverLevel()); String boxed = com.claudemod.entity.life.ChestLedger.holds(g, item.isEmpty() ? what : item).trim(); if (!boxed.isEmpty()) Body.tell(g, boxed, false); }
        for (long t = System.nanoTime(); ; ) { // (the next thing begins in the tick the last one ended)
            lie.removeIf(i -> { if (i.isAlive()) return false; handed += Job.took(g, i); return true; });
            int got = got(g); if (got >= count) return End.done("");
            if (now != null) { End e = now.tick(g, k); if (e == null) return null; over(g, e); now = null; if (System.nanoTime() - t > 15_000_000) return null; continue; } // (1,586 of them in one tick, each with its look for a way: the server stood for 27 s)
            lie.addAll(Perception.known(g, ItemEntity.class, i -> counts(i.getItem().getItem()))); lie.removeAll(lost.keySet());
            if (poor == null) {
                boolean enough = got + lie.stream().mapToInt(i -> i.getItem().getCount()).sum() >= count; if (look == null) look = near(g, false); if (!look.run(g, 10_000_000)) return null; BlockPos p = look.best == null ? mine : look.best;
                ClaudeMod.LOGGER.info("[Claude body] collect {}: next {} (Collect.tick)", what, p == null ? "none" : Job.xyz(p)); look = null; thing = lie.stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
                if (thing != null && (p == null || (enough || Dig.sight(g, g.getEyePosition(), p) == null) && thing.distanceTo(g) * Way.RUN <= Math.sqrt(p.distToCenterSqr(g.position())) * Way.RUN + ticks(g, p))) { now = new PickUp(thing, false); continue; } // (all in his reach first; then whichever is sooner his, what lies there or the next)
                if (p != null) { if (full(g, p)) return End.cant("your pack is full, with " + got + " of the " + count + (gives.isEmpty() ? ": you broke none" : "")); if (p.equals(mine) && !ours) { ours = true; Body.tell(g, "The " + what + " at " + Job.xyz(p) + " is your own work, and you've seen no other left. You go on.", true); }
                    if (here != null && p.distToCenterSqr(here) > 900 && p.distToCenterSqr(g.position()) > 900) { here = null; Body.tell(g, "No " + what + " left near here: the next you know of is " + FarSight.where(g, p) + ", at " + Job.xyz(p) + ". You go on there.", true); } // (as far as "has led you 30 off", which comes when he's already under way. Stage 3607)
                    at = p; kind = FarSight.is(g, p); now = Dig.dam(g, p, closed); if (now == null) now = new Dig(p).careful(); continue; }
                if (under != null) { BlockPos u = at = under; now = new Walk(() -> u, 3, v -> !on(v, u), false); continue; }
                poor = near(g, true);
            }
            if (!poor.run(g, 10_000_000)) return null; poor = null;
            if (!hot && left.values().removeIf(LAVA::equals)) { hot = true; continue; } // (now those too)
            if (dug && !left.isEmpty()) { dug = false; left.clear(); continue; } // (what's gone since may have been in the way)
            if (at == null && left.isEmpty() && lost.isEmpty()) return End.cant("you haven't seen any " + what);
            return End.cant(got + " of " + count + ", and that's all the " + what + " you've seen" + stays(g, left, is) + (lost.isEmpty() ? "" : ". And " + String.join("; ", lost.values())));
        }
    }
    static double ticks(ClaudeEntity g, BlockPos p) { BlockState s = FarSight.is(g, p); return Dig.ticks(g, s, s.getDestroySpeed(g.level(), p), Dig.best(g, s)); }
    /** That's over: what came out, or why it stays. */
    private void over(ClaudeEntity g, End e) {
        if (!e.ok()) Body.why(g, now instanceof PickUp ? e.says() : Job.xyz(at) + ": " + e.says(), "collect {}: {} at {} not done: {} (Collect.over)", what, now.getClass().getSimpleName(), Job.xyz(now instanceof PickUp ? thing.blockPosition() : at), e.says());
        if (now instanceof PickUp) { if (!e.ok()) lost.put(thing, e.says()); return; }
        if (now instanceof Place) return;
        if (!e.ok()) { left.put(at, e.says()); if (now instanceof Dig d) { all = d.all; none = e.says(); } return; }
        if (now instanceof Walk) return;
        dug = true; all = null; List<ItemEntity> out = item.isEmpty() ? ((Dig) now).its(g) : ((Dig) now).drops(g); out.forEach(i -> gives.add(i.getItem().getItem())); out.stream().filter(i -> counts(i.getItem().getItem())).forEach(lie::add);
        if (gives.isEmpty() && !told) { told = true; Body.tell(g, "The " + what + " at " + Job.xyz(at) + " gave nothing. You go on.", true); }
        if (!gives.isEmpty() && !told && Body.order(g).with == null) { told = true; String better = better(g); if (better != null) Body.tell(g, "The " + what + " at " + Job.xyz(at) + " gave " + gives.stream().map(Job::id).collect(Collectors.joining(", ")) + ", no " + better + " You go on.", true); }
    }
    /** What it was, before it broke. */ private BlockState kind;
    /** The thing he named isn't what comes out, and with another tool on him it would: its name and that tool; null: nothing to say. Which of the two he's after is his to know. (Main, 12-26: eight halves off a palm, with the axe for whole ones on him) */
    private String better(ClaudeEntity g) {
        String want = item.isEmpty() ? Job.id(kind.getBlock().asItem()) : item; Predicate<ItemStack> is = item.isEmpty() ? i -> i.is(kind.getBlock().asItem()) : i -> Dig.named(i, item); if (kind.getBlock().asItem() == net.minecraft.world.item.Items.AIR && item.isEmpty() || gives.stream().anyMatch(i -> is.test(new ItemStack(i)))) return null;
        Predicate<ItemStack> gets = t -> IntStream.range(0, 24).anyMatch(n -> net.minecraft.world.level.block.Block.getDrops(kind, g.serverLevel(), at, null, g, t).stream().anyMatch(is)); // (some fall by chance: 24 tries)
        return gets.test(Dig.best(g, kind)) ? null : Place.has(g).stream().filter(t -> t.has(net.minecraft.core.component.DataComponents.TOOL) && !Body.order(g).off(t) && gets.test(t)).findFirst().map(t -> want + ": with your " + Job.id(t.getItem()) + " it gives one.").orElse(null);
    }
    /** No room for what comes out of it; before the first one, for what such a block gives. */
    private boolean full(ClaudeEntity g, BlockPos p) {
        var inv = g.getInventory(); if (inv.getFreeSlot() >= 0) return false; Stream<ItemStack> has = IntStream.range(0, inv.getContainerSize()).mapToObj(inv::getItem).filter(s -> s.getCount() < s.getMaxStackSize()); if (!item.isEmpty()) return has.noneMatch(s -> Dig.named(s, item));
        BlockState s = FarSight.is(g, p); Set<Item> out = !gives.isEmpty() ? gives : net.minecraft.world.level.block.Block.getDrops(s, g.serverLevel(), p, null, g, Dig.best(g, s)).stream().map(ItemStack::getItem).collect(Collectors.toSet()); return !out.isEmpty() && has.noneMatch(i -> out.contains(i.getItem()));
    }
    /** What of that still stands, by the reason. */
    static String stays(ClaudeEntity g, Map<BlockPos, String> left, Predicate<BlockState> is) {
        var all = left.entrySet().stream().filter(e -> is.test(FarSight.is(g, e.getKey()))).collect(Collectors.groupingBy(Map.Entry::getValue, LinkedHashMap::new, Collectors.mapping(Map.Entry::getKey, Collectors.toList())));
        Comparator<BlockPos> near = Comparator.comparingDouble(p -> p.distToCenterSqr(g.position())); all.values().forEach(l -> l.sort(near)); var why = all.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.comparing(l -> l.get(0), near))).toList(); // (the nearest first: the one under his own feet was "and 1 more")
        return why.isEmpty() ? "" : ". Still standing: " + why.stream().limit(3).map(e -> (e.getValue().size() > 1 ? e.getValue().size() + ", the nearest" : "one") + " at " + Job.xyz(e.getValue().get(0)) + ": " + e.getKey()).collect(Collectors.joining("; ")) + (why.size() > 3 ? "; and " + why.stream().skip(3).mapToInt(e -> e.getValue().size()).sum() + " more" : "");
    }

    // ------------------------------------------------------------------ which one next

    /** For the nearest he has seen and may break: the one he stands on is kept for last (`under`), and what has to stay goes to `left`. bare: for the nearest his tools get nothing from. (He asked each of 755,570 stones he saw, without a pickaxe.) */
    /** What he had set to get on before this. (12-24: two of his own netherrack out over lava for a look at the next, and the nearest was the one under him, 30 deep) */
    private Set<BlockPos> stood;
    /** The nearest one he put there himself to stay: his own work comes last, and he hears that it's his before the first of it breaks. (main, 12-26 11:18: twelve logs, no place named, and the nearest in sight were the trunk of a tree he had built) */
    private BlockPos mine; private boolean ours;
    private Look near(ClaudeEntity g, boolean bare) {
        if (!bare) under = mine = null;
        return new Look(s -> is.test(s) && Dig.gets(s, Dig.best(g, s)) != bare, p -> {
            if (left.containsKey(p)) return false; String no = bare ? "with what's on you it gives nothing" : all != null && all.stream().noneMatch(c -> p.distSqr(c) <= 36) ? none : Body.sets(g, p) && !stood.contains(p) ? "you set that one yourself to get on, after you had begun this" : stands(g, p, hot); if (no == null && hot && Walk.block(g, Tunnel::rubble) < 0 && Dig.lava(g, p, closed) != null) no = "lava is against it, and there's no stone or dirt on you" + Walk.but(g, Tunnel::rubble) + " to close that with: it runs in as the block breaks, and what falls out burns"; if (no != null) { left.put(p, no); return bare; } if (on(g, p)) { under = p; return false; }
            if (bare || !Owners.hisOwn(g.serverLevel(), p) || Body.sets(g, p) || Owners.light(g.level(), p, FarSight.is(g, p))) return true; if (mine == null || p.distToCenterSqr(g.getEyePosition()) < mine.distToCenterSqr(g.getEyePosition())) mine = p; return false; }); // (what he set to get on he takes back, and what he planted he reaps)
    }
    private record Part(LevelChunkSection cells, BlockPos at, double off) { }
    /** The look for the nearest of a kind he has seen, of those that are `ok`: `best`, null for none, once `run` says it's over. Ring by ring of chunks out from him, over as many ticks as it takes.
     *  (All of it in one tick, every fifth tick of a tunnel: 300 to 9,000 ms each, 413 s of a run the whole game stood.) */
    static final class Look {
        BlockPos best; private final Predicate<BlockState> is; private final Predicate<BlockPos> ok; double most = Double.MAX_VALUE; private List<Part> parts = List.of(); private int r, n, looked; private long took;
        Look(Predicate<BlockState> is, Predicate<BlockPos> ok) { this.is = is; this.ok = ok; }
        boolean run(ClaudeEntity g, long ns) { ns = Body.share(g, ns);
            long t = System.nanoTime(); ServerLevel l = g.serverLevel(); Way w = new Way(g); Vec3 eye = g.getEyePosition(); boolean over = false;
            if (r == 0) for (BlockPos p : FarSight.of(g, is)) { double off = off(l, p, eye); if (off < most && ok.test(p)) { best = p; most = off; } }
            while (!over && System.nanoTime() - t < ns) {
                if (n < parts.size() && parts.get(n).off <= most) part(l, w, eye, parts.get(n++));
                else if (!(over = r > Perception.RENDER / 16 || Math.max(0, r - 1) * 16 >= Math.sqrt(most))) { parts = ring(l, eye, new ChunkPos(g.blockPosition()), r++); n = 0; }
            }
            took += System.nanoTime() - t; if (over && took > 50_000_000) ClaudeMod.LOGGER.info("[Claude body] the nearest of a kind he has seen: {}, {} looked at, {} ms (Collect.Look)", best == null ? "none" : Job.xyz(best), looked, took / 1000000); return over;
        }
        /** The parts of the chunks in that ring round him that have one in them, the nearest first. */
        private List<Part> ring(ServerLevel l, Vec3 eye, ChunkPos me, int r) {
            List<Part> parts = new ArrayList<>();
            ChunkPos.rangeClosed(me, r).filter(q -> q.getChessboardDistance(me) == r).forEach(q -> { LevelChunk c = l.getChunkSource().getChunkNow(q.x, q.z); if (c == null) return;
                for (int n = 0; n < c.getSectionsCount(); n++) { LevelChunkSection s = c.getSection(n); if (s.hasOnlyAir() || !s.maybeHas(is)) continue; BlockPos o = q.getBlockAt(0, c.getSectionYFromSectionIndex(n) << 4, 0); parts.add(new Part(s, o, new AABB(Vec3.atLowerCornerOf(o), Vec3.atLowerCornerOf(o.offset(16, 16, 16))).distanceToSqr(eye))); } });
            parts.sort(Comparator.comparingDouble(Part::off)); return parts;
        }
        /** How far that is for his feet, squared: what's higher or lower than his arms reach he has to climb or dig to, three blocks' time for each; and a block his eyes are under water for takes five times as long, some 16 blocks' time. (As the crow flies he went for a log 51 below him in the rock, the dragon run of 12-23, 05:54.)
         *  shortcut: rock or air between counts the same, the way itself would know; when a wrong pick of that kind shows up. */
        private static double off(ServerLevel l, BlockPos p, Vec3 eye) { double x = p.getX() + 0.5 - eye.x, y = Math.abs(p.getY() + 0.5 - eye.y), z = p.getZ() + 0.5 - eye.z; y += 2 * Math.max(0, y - 5); double d = Math.sqrt(x * x + y * y + z * z) + (l.getFluidState(p.above()).is(FluidTags.WATER) && l.getFluidState(p.above(2)).is(FluidTags.WATER) ? 16 : 0); return d * d; }
        private void part(ServerLevel l, Way w, Vec3 eye, Part s) {
            for (int n : cells(s.cells, is)) { BlockPos p = s.at.offset(n & 15, n >> 8, n >> 4 & 15); double off = off(l, p, eye); if (off >= most || !open(l, p, eye)) continue;
                looked++; if (w.seen(p.getX(), p.getY(), p.getZ()) && ok.test(p)) { best = p; most = off; } }
        }
    }
    private static final Field STATES; private static final Method STORAGE, PALETTE;
    static { try { STATES = PalettedContainer.class.getDeclaredField("data"); STATES.setAccessible(true); STORAGE = STATES.getType().getDeclaredMethod("storage"); PALETTE = STATES.getType().getDeclaredMethod("palette"); STORAGE.setAccessible(true); PALETTE.setAccessible(true); } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); } }
    /** Which cells of that part are of the kind, y, z and x in four bits each. (Each kind of block in it asked once, not each cell: asked by cell, 4,096 a part and 4,000 parts to where he sees no further, that was most of it.) */
    @SuppressWarnings("unchecked") private static int[] cells(LevelChunkSection s, Predicate<BlockState> is) {
        try {
            Object data = STATES.get(s.getStates()); BitStorage in = (BitStorage) STORAGE.invoke(data); Palette<BlockState> of = (Palette<BlockState>) PALETTE.invoke(data);
            int[] at = new int[4096], out = new int[4096]; byte[] said = new byte[1 << in.getBits()]; int many = 0; in.unpack(at);
            for (int n = 0; n < 4096; n++) { int k = at[n]; if (said[k] == 0) said[k] = (byte) (is.test(of.valueFor(k)) ? 1 : 2); if (said[k] == 1) out[many++] = n; }
            return java.util.Arrays.copyOf(out, many);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    /** That block bears him now: the game's own word on it, not the block under his middle. (Death 8 of 12-24, 39 down: two thousandths of him on the last of his bridge, he dug it.) */
    static boolean on(ClaudeEntity g, BlockPos p) { return g.onGround() ? g.getOnPos().equals(p) : on(g.position(), p); }
    /** Some of him is over that block there. (By his middle he was off it already, right where it still held him.) */
    static boolean on(Vec3 feet, BlockPos p) { return Math.abs(feet.x - p.getX() - 0.5) < 0.8 && Math.abs(feet.z - p.getZ() - 0.5) < 0.8 && net.minecraft.util.Mth.floor(feet.y - 0.1) == p.getY(); }
    /** Not walled in on every side he looks at it from (or could, leaning out). */
    private static boolean open(ServerLevel l, BlockPos p, Vec3 eye) { for (Direction d : Direction.values()) if ((eye.x - p.getX() - 0.5) * d.getStepX() + (eye.y - p.getY() - 0.5) * d.getStepY() + (eye.z - p.getZ() - 0.5) * d.getStepZ() > -0.3 && FarSight.there(l, p.relative(d), p.relative(d)) && !l.getBlockState(p.relative(d)).canOcclude()) return true; return false; }
    static final String LAVA = "there's lava against it";
    /** Why that block had better stay, or null. hot: he's through with those that have no lava against them. */
    static String stands(ClaudeEntity g, BlockPos p, boolean hot) {
        Integer set = Body.of(g).cover.get(p); Job j = Job.on(g); if (set != null && j != null && set > j.began) return "your body set that one there to cover you, after you had begun this";
        if (!hot && Dig.lava(g, p, Set.of()) != null) return LAVA;
        return Body.stays(g, p);
    }
}
