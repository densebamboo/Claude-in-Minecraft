package com.claudemod.mind;

import com.claudemod.ClaudeMod;
import com.claudemod.body.Body;
import com.claudemod.director.ClaudeLife;
import com.claudemod.director.Knowledge;
import com.claudemod.director.Structures;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Owners;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Task;
import com.claudemod.entity.life.TempLedger;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/**
 * What his hands did to the world, measured, whatever part of his body did it: every cell he changed while a job ran, with what stood there first (Job.world),
 * looked at again at the job's end. And of those what was somebody's, until that block stands there again: a way promises to put each one back, but with no
 * room for the piece, or the work stopped first, that promise went with the job and he never heard of the hole (two blocks of the Guild's roof, rr-audit
 * 01:42:35 12-22, BUGS N32). Here it outlives the job: told once at its end, in his look at himself till it's closed. When to close it is his to say.
 */
public final class Broken {
    private Broken() {}

    /** One block of it: what stood there, whose ("": a building nobody is on record for), why it didn't go back in with the piece on him, and whether he has heard of it. */
    public static final class Hole {
        final BlockState was; final String whose; String why = ""; boolean told; /** Till then only (game time; 0: till it's closed): noted before 12-24, when what an order was after counted too, and nothing tells which it is. */ long till;
        Hole(BlockState was, String whose) { this.was = was; this.whose = whose; }
        String id() { return Job.id(was.getBlock().asItem()); }
        String theirs() { return whose.isEmpty() ? "a building that isn't yours" : "blocks that are " + whose + "'s"; }
    }

    /** A cell his hand changes, with what it held: the game's own break event (the block still there), its place event or a pour (already done). All of them come by here (Undo.note, poured), before the ledger forgets whose it was. */
    public static void changed(ClaudeEntity g, BlockPos p, BlockState before) { changed(g, p, before, g.level().getBlockState(p) == before); }
    private static void changed(ClaudeEntity g, BlockPos p, BlockState before, boolean goes) {
        if (!Mind.on(g)) return; ServerLevel level = (ServerLevel) g.level(); GlobalPos at = GlobalPos.of(level.dimension(), p.immutable()); Job j = Job.on(g); BlockState now = level.getBlockState(p); Hole open = g.holes.get(at); BlockState then = goes ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : now; Mind.of(g).changed(p, before, then, "");
        if (!goes) { if (open != null && now.is(open.was.getBlock())) g.holes.remove(at); }
        else if (!before.canBeReplaced()) { String whose = theirs(g, j, level, at, before); if (whose != null) {
            Hole h = open != null ? open : new Hole(before, whose); g.holes.put(at, h); if (j != null) j.broke.put(at, h);
            ClaudeMod.LOGGER.info("[Claude job] broke {} at {}: {}; {} (Broken.changed)", h.id(), Job.xyz(p), h.theirs(), g.currentTask); }
            else if (j != null && !j.world.containsKey(at) && !ordered(g, p, before)) { String by = Owners.work(g, p); if (by != null) j.built.put(at, by); } }
        if (j != null) { j.world.putIfAbsent(at, before); if (!goes) j.put.add(at); } if (goes || com.claudemod.body.Seen.clicks == null /* (that one tells Seen itself) */) com.claudemod.body.Body.own(g, p, before, then, com.claudemod.body.Seen.says(g.serverLevel(), p));
    }
    /** Whose block is breaking right now, and how many deep (a mod breaks the next one from inside the first). */
    private static ClaudeEntity hand; private static int deep; /** What that blow was at, with what, and the whole blocks that went along. */ private static BlockPos at; private static BlockState hit; private static Item by; private static final Map<String, Integer> with = new LinkedHashMap<>();
    public static void breaks(ClaudeEntity g, BlockPos p, boolean begins) {
        deep = !begins ? deep - 1 : hand == g ? deep + 1 : 1; hand = deep > 0 ? g : null;
        if (begins && deep == 1) { at = p.immutable(); hit = g.level().getBlockState(p); by = g.getMainHandItem().getItem(); with.clear(); }
        if (!begins && deep == 0 && with.containsKey(Knowledge.id(hit.getBlock()))) Body.felled(g, Knowledge.id(hit.getBlock()) + " at " + xyz(g, at), by, some(with.entrySet().stream().map(e -> e.getValue() + " " + e.getKey()).toList(), ", "));
    }
    /** What went along with it, whoever took it: the rest of the tree by a mod, the torch that hung on it. (One log he hit crouched, five were gone, and he heard of one.) */
    public static void along(ServerLevel level, BlockPos p, BlockState before) { if (!level.getServer().isSameThread() /* (new land is made on a thread of its own: it would wait here for the server, and the server for it) */ || hand == null || hand.level() != level) return; if (!p.equals(at) && before.isCollisionShapeFullBlock(level, p)) with.merge(Knowledge.id(before.getBlock()), 1, Integer::sum); Job j = Job.on(hand); if (j != null && !j.world.containsKey(GlobalPos.of(level.dimension(), p))) changed(hand, p, before, true); }
    /** That change is his own hand's, or came along with it. */
    public static boolean his(ServerLevel level, java.util.UUID id, BlockPos p) { return hand != null && hand.getUUID().equals(id) || level.getServer().getPlayerList().getPlayer(id) instanceof ClaudeEntity g && Job.on(g) instanceof Job j && j.world.containsKey(GlobalPos.of(level.dimension(), p)); }
    /** Their block set again where his hand broke it: theirs as before, no work of his and nothing put down for now. Asked before the place is noted: that closes the hole. */
    public static boolean back(ClaudeEntity g, BlockPos p, BlockState placed) { Hole h = g.holes.get(GlobalPos.of(g.level().dimension(), p)); return h != null && placed.is(h.was.getBlock()); }
    /** Whose that is, "" for a building nobody is on record for; null: his own, nobody's, or just what his call named. The Nether's and the End's own structures are nobody's; so is a mineshaft (Structures knows it, and doesn't count it as kept). */
    static String theirs(ClaudeEntity g, Job j, ServerLevel level, GlobalPos at, BlockState s) {
        BlockPos p = at.pos(); if (ordered(g, p, s)) return null;
        String who = Tools.whose(g, p); if (who != null) return who;
        return Owners.built(g, level, p, s) ? "" : null;
    }
    /** Just what his call named (or its other half): neither on his way nor to be put back. */
    public static boolean ordered(ClaudeEntity g, BlockPos p, BlockState s) {
        Job j = Job.on(g); if (j == null) return false; var st = j.step; if (j.after != null && (p.equals(j.after) || p.distManhattan(j.after) == 1 && (s.hasProperty(BlockStateProperties.BED_PART) || s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)))) return true; // (or its other half)
        return st != null && (st.skill().equals("dig_at") && (st.target() + " ").startsWith(Job.xyz(p) + " ") || st.skill().equals("collect") && s.getBlock().asItem() == ClaudeLife.collectItem(st.target()));
    }
    /** What his bucket is aimed at, and the cell before it: a pour or a scoop raises no event. */
    public static Map<BlockPos, BlockState> aim(ClaudeEntity g) {
        ItemStack s = g.getMainHandItem(); if (!(s.getItem() instanceof BucketItem) || !Mind.on(g)) return Map.of();
        Vec3 eye = g.getEyePosition(); var hit = g.level().clip(new ClipContext(eye, eye.add(g.getLookAngle().scale(g.blockInteractionRange())), ClipContext.Block.OUTLINE, s.is(Items.BUCKET) ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE, g));
        BlockPos a = hit.getBlockPos(), b = a.relative(hit.getDirection()); return Map.of(a, g.level().getBlockState(a), b, g.level().getBlockState(b));
    }
    /** Whether that click poured something or took it up. */
    public static boolean poured(ClaudeEntity g, Map<BlockPos, BlockState> aim) { boolean any = false; for (var e : aim.entrySet()) if (g.level().getBlockState(e.getKey()) != e.getValue()) { changed(g, e.getKey(), e.getValue()); any = true; } return any; }

    /** What is another now than before the job, by his hand: what's gone, and what stands there that didn't. A cell he can't look at any more counts as he left it. */
    static String world(ClaudeEntity g, Job j) {
        Map<String, Integer> gone = new LinkedHashMap<>(), set = new LinkedHashMap<>(); Map<String, BlockPos> first = new HashMap<>(), dug = new HashMap<>(); Map<Map.Entry<String, String>, List<String>> built = new LinkedHashMap<>(); Level level = g.level();
        j.world.forEach((at, was) -> { BlockState now = at.dimension() == level.dimension() && com.claudemod.entity.life.FarSight.there(level, at.pos()) ? level.getBlockState(at.pos()) : null;
            if (now != null && now.is(was.getBlock()) && (!(now.getBlock() instanceof LiquidBlock) || now.getFluidState().isSource() == was.getFluidState().isSource())) return; // (a slab with water in it is still that slab)
            if (stands(was) && !half(j, at, was)) { String k = Knowledge.id(was.getBlock()), by = j.built.get(at); if (by != null) built.computeIfAbsent(Map.entry(by, k), x -> new java.util.ArrayList<>()).add(xyz(g, at.pos())); else { gone.merge(k, 1, Integer::sum); dug.putIfAbsent(k, at.pos()); } }
            if (now != null && j.put.contains(at) /* (gravel that came down into it, water that ran in: not by his hand) */ && stands(now) && !passing(g, at.pos()) /* (left says those) */ && !second(now)) { String k = Knowledge.id(now.getBlock()); set.merge(k, 1, Integer::sum); first.putIfAbsent(k, at.pos()); } });
        List<String> all = new java.util.ArrayList<>(); if (!gone.isEmpty()) all.add(at(g, gone, dug) + " gone");
        built.forEach((by, at) -> all.add("of what " + by.getKey() + ": " + at.size() + " " + by.getValue() + " gone, at " + some(at, ", ")));
        if (!set.isEmpty()) all.add(at(g, set, first) + " set");
        return all.isEmpty() ? "" : " Changed by your hand: " + String.join("; ", all) + ".";
    }
    /** Where he sees that: a ship's block lies elsewhere. */ static String xyz(ClaudeEntity g, BlockPos p) { return Job.xyz(com.claudemod.entity.life.FarSight.shown(g, p)); }
    private static String at(ClaudeEntity g, Map<String, Integer> n, Map<String, BlockPos> first) { return some(n.entrySet().stream().map(e -> e.getValue() + " " + e.getKey() + (e.getValue() > 1 ? " (the first at " : " (at ") + xyz(g, first.get(e.getKey())) + ")").toList(), ", "); }
    /** The other half of a door or a bed that counts already. */
    private static boolean half(Job j, GlobalPos at, BlockState s) { BlockPos o = s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) == DoubleBlockHalf.UPPER ? at.pos().below() : s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) == BedPart.HEAD ? at.pos().relative(net.minecraft.world.level.block.BedBlock.getConnectedDirection(s)) : null; return o != null && j.world.containsKey(GlobalPos.of(at.dimension(), o)); }
    /** What he put down only for now, in this job or before it, and still stands: the temporary blocks' own list (TempLedger) says which. 103 went down in an evening, and for 80 no line says they came back up (audit 12-22, 3). At a job's end what he hasn't heard of, cell by cell; in his look at himself how much of it, and the nearest; taking it up is his to say. */
    static String left(ClaudeEntity g, boolean untold) {
        if (!Mind.on(g)) return ""; Map<String, List<String>> by = new LinkedHashMap<>(); Job j = untold ? Job.last(g) : null; List<BlockPos> all = new java.util.ArrayList<>();
        if (Body.on()) Body.of(g).set.forEach((p, b) -> { if (com.claudemod.entity.life.FarSight.there(g.level(), p) && g.level().getBlockState(p).is(b) && (j == null || j.world.containsKey(GlobalPos.of(g.level().dimension(), p)))) by.computeIfAbsent(Job.id(b.asItem()), k -> new java.util.ArrayList<>()).add(xyz(g, p)); all.add(com.claudemod.entity.life.FarSight.shown(g, p)); });
        else for (var e : TempLedger.left(g, (ServerLevel) g.level(), untold)) { by.computeIfAbsent(e.item + switch (e.why) { case "cover" -> " of a cover"; case "pillar", "nerd-pole" -> " of a tower"; case "bridge" -> " of a bridge"; case "scaffold" -> " of a scaffold"; case "step" -> " as a step"; default -> ""; }, k -> new java.util.ArrayList<>()).add(Job.xyz(e.pos)); all.add(e.pos); }
        return by.isEmpty() ? "" : "Put down by you only for now and still standing: " + String.join("; ", by.entrySet().stream().map(e -> e.getValue().size() + " " + e.getKey() + (untold ? " (" + some(e.getValue(), ", ", 12) + ")" : "")).toList())
                + (untold ? "" : all.stream().min(java.util.Comparator.comparingDouble(p -> p.distToCenterSqr(g.position()))).map(p -> "; the nearest " + Math.round(Math.sqrt(p.distToCenterSqr(g.position()))) + " off, at " + Job.xyz(p)).orElse("")) + ".";
    }
    /** Down only for now. His new body knows it as it sets one on its way (`tidy` takes those back); the old one's list goes by the shape: to it a wall he built is a scaffold. */
    private static boolean passing(ClaudeEntity g, BlockPos p) { return Body.on() ? Body.of(g).set.containsKey(p) : TempLedger.has(g, p); }
    /** A block, or a source of water or lava; not grass, snow on the ground or what flows. */
    /** The other half of a door or a bed: the two are one. */
    static boolean second(BlockState s) { return s.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) == DoubleBlockHalf.UPPER || s.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) == BedPart.HEAD; }
    static boolean stands(BlockState s) { return s.getBlock() instanceof LiquidBlock ? s.getFluidState().isSource() : !s.canBeReplaced(); }
    /** A part that was to put one back and didn't: no failed part of the job, an open hole. True: it was one. */
    static boolean missed(ClaudeEntity g, Task t, String why) {
        Hole h = t instanceof Task.Place p ? g.holes.get(GlobalPos.of(g.level().dimension(), p.pos())) : null; if (h == null) return false;
        h.why = why == null || onHim(g, h) == 0 ? "" : why; return true;
    }
    /** What to put back in that cell as it was (a slab's half, a stair's side); null when it's no hole of his or another block goes in. */
    public static BlockState was(ClaudeEntity g, BlockPos p, Item item) { Hole h = g.holes.get(GlobalPos.of(g.level().dimension(), p)); return h != null && h.was.getBlock().asItem() == item ? h.was : null; }

    /** The first thing in a job's result: what of somebody's it broke, and what of that isn't back. For one still running, only while something is open. */
    static String of(ClaudeEntity g, Map<GlobalPos, Hole> broke, boolean running) {
        if (broke.isEmpty()) return ""; look(g);
        var left = broke.entrySet().stream().filter(e -> g.holes.get(e.getKey()) == e.getValue()).toList(); if (running && left.isEmpty()) return "";
        if (!running) left.forEach(e -> e.getValue().told = true);
        return " On the way you broke through " + String.join(" and ", broke.values().stream().map(Hole::theirs).distinct().toList()) + ": " + some(broke.entrySet().stream().map(e -> e.getValue().id() + " at " + xyz(g, e.getKey().pos())).toList(), ", ") + "."
                + stands(g, broke, left) + (left.isEmpty() ? "" : " Not back: " + some(left.stream().map(e -> e.getValue().id() + " at " + xyz(g, e.getKey().pos()) + " (" + how(g, e.getKey(), e.getValue()) + ")").toList(), "; ") + ".");
    }
    /** Of what isn't open any more: what stands as it was, and what not, another block or the same one turned or untied. */
    private static String stands(ClaudeEntity g, Map<GlobalPos, Hole> broke, List<Map.Entry<GlobalPos, Hole>> left) {
        List<String> back = new java.util.ArrayList<>(), not = new java.util.ArrayList<>(); broke.entrySet().stream().filter(e -> !left.contains(e)).forEach(e -> { BlockPos p = e.getKey().pos(); BlockState was = e.getValue().was; if (e.getKey().dimension() != g.level().dimension() || !com.claudemod.entity.life.FarSight.there(g.level(), p)) return;
            BlockState now = g.level().getBlockState(p); String other = now.is(was.getBlock()) ? com.claudemod.body.Seen.other(g.serverLevel(), p, was) : e.getValue().id() + ", now " + Knowledge.id(now.getBlock()); if (other.isEmpty()) back.add(e.getValue().id()); else not.add(other + " at " + xyz(g, p)); });
        return (back.isEmpty() ? "" : " Back as it was: " + some(back.stream().distinct().toList(), ", ") + ".") + (not.isEmpty() ? "" : " Closed again, but not as it was: " + some(not, "; ") + ".");
    }
    /** In his look at himself, till it's closed. */
    static String open(ClaudeEntity g) {
        look(g); return g.holes.isEmpty() ? "" : "\nBroken by you on your way and still open: " + some(g.holes.entrySet().stream().map(e -> e.getValue().id() + " at " + xyz(g, e.getKey().pos()) + " (" + e.getValue().theirs() + "; " + how(g, e.getKey(), e.getValue()) + ")").toList(), "; ") + ".";
    }
    /** Cut on a way that was no job's (going along with someone): told once his hands are free. */
    public static void untold(ClaudeEntity g) {
        if (g.holes.isEmpty() || Job.on(g) != null) return; var left = new LinkedHashMap<GlobalPos, Hole>(); g.holes.forEach((k, h) -> { if (!h.told) left.put(k, h); });
        String s = of(g, left, false); if (left.keySet().stream().anyMatch(g.holes::containsKey)) Mind.of(g).event("[body]" + s, true);
    }

    /** What he sees closed again, by whoever and with whatever (a block he put there for now aside), is closed. */
    private static void look(ClaudeEntity g) {
        ServerLevel level = (ServerLevel) g.level();
        g.holes.entrySet().removeIf(e -> { if (e.getValue().till > 0 && level.getGameTime() > e.getValue().till) return true; BlockPos p = e.getKey().pos(); if (e.getKey().dimension() != level.dimension() || !com.claudemod.entity.life.FarSight.there(level, p)) return false; BlockState s = level.getBlockState(p);
            return (s.is(e.getValue().was.getBlock()) || !s.canBeReplaced() && !passing(g, p)) && ClaudeLife.canSee(g, level, p); });
    }
    private static int onHim(ClaudeEntity g, Hole h) { return Job.pack(g).getOrDefault(h.was.getBlock().asItem(), 0); }
    /** What stands between it and being put back, as he knows it. */
    private static String how(ClaudeEntity g, GlobalPos at, Hole h) {
        if (at.dimension() != g.level().dimension()) return "in " + Job.the(at.dimension());
        if (Job.on(g) != null && java.util.stream.Stream.concat(java.util.stream.Stream.ofNullable(g.currentTask), g.tasks.stream()).anyMatch(t -> t instanceof Task.Place p && p.pos().equals(at.pos()))) return "your hands still have it to do";
        int n = onHim(g, h); if (n > 0) return "you have " + n + " on you" + (h.why.isEmpty() ? "" : "; it didn't go in: " + h.why);
        ItemEntity i = Perception.known(g, ItemEntity.class, x -> x.getItem().is(h.was.getBlock().asItem()) && Tools.lies(g, x) != null).stream().findFirst().orElse(null);
        return "none on you" + (i == null ? "" : ", one lies at " + Job.xyz(Tools.lies(g, i)) + (g.inventory.hasRoomFor(new ItemStack(i.getItem().getItem())) ? "" : ", and there's no room for it in your pack"));
    }
    private static String some(List<String> l, String sep) { return some(l, sep, 6); }
    static String some(List<String> l, String sep, int max) { return String.join(sep, l.subList(0, Math.min(max, l.size()))) + (l.size() > max ? sep + "and " + (l.size() - max) + " more" : ""); }

    public static ListTag save(ClaudeEntity g) {
        ListTag l = new ListTag(); g.holes.forEach((k, h) -> { CompoundTag t = new CompoundTag(); t.putString("dim", k.dimension().location().toString()); t.putLong("at", k.pos().asLong()); t.put("was", NbtUtils.writeBlockState(h.was)); t.putString("whose", h.whose); t.putBoolean("told", h.told); t.putLong("till", h.till); l.add(t); }); return l;
    }
    public static void load(ClaudeEntity g, ListTag l) {
        for (int i = 0; i < l.size(); i++) { CompoundTag t = l.getCompound(i); Hole h = new Hole(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), t.getCompound("was")), t.getString("whose")); h.told = t.getBoolean("told"); h.till = t.contains("till") ? t.getLong("till") : g.level().getGameTime() + 24000;
            if (!h.was.isAir()) g.holes.put(GlobalPos.of(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim"))), BlockPos.of(t.getLong("at"))), h); }
    }
}
