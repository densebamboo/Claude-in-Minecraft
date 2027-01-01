package com.claudemod.director;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.claudemod.ClaudeMod;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.life.Perception;
import com.claudemod.entity.life.Skills;
import com.claudemod.entity.life.Task;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * His hands on anything (the user 12-04: "fully capable of anything a human can do", "universal mod support"). A player's whole
 * game beyond digging and placing is the right-click and the window it opens; these plan steps are that, general, for when no
 * skill fits: find <thing> and look_up <thing> (what he sees, what the game's own data says), use_on <block> [item], use_entity
 * <mob> [item], use_item <item> (Task.Use: the click itself, in reach and sight), and gui <take|put|button|trade|name|close> on
 * the window a click opened (the same slot clicks a player's mouse makes: menu.clicked). Nothing in here knows a block, mob or
 * menu by name, so another mod's machine, animal or trader works the same as vanilla's; what each click did (a state changed,
 * his pack changed, a window with these slots) is the step's result, for his planner to go on from.
 */
public final class Hands {
    private Hands() {}

    static final Pattern AT = Pattern.compile("(-?\\d+)[ ,_]+(-?\\d+)[ ,_]+(-?\\d+)(?:[ ,]+(?:with[ ,]+)?([a-z0-9_.:/-]+))?");
    static final String DONE = "#used"; // the step back on once its clicks are made: its result is what they did

    /** What his clicks came to (for the step that asked), and when his window was last worked. */
    static final class S { final List<String> out = new ArrayList<>(); int guiTick;
        BlockPos cell; List<Object[]> faces; int faceIx, lowWalk; boolean low, lowAsked; // an empty spot the click is meant for (it lands on a face beside it), and the faces a click is tried on: {face, where on it, the block}
        boolean toss; List<net.minecraft.world.entity.item.ItemEntity> thrown; int tossTick, tossWalk, tossJump, tossBase, tossN; StringBuilder tossPath; } // a toss: what was thrown and when, the steps up to it, how many of the kind lay about before
    /** A new step's clicks start clean: no result yet, no spot meant, nothing thrown. */
    static S fresh(ClaudeEntity g) { S s = s(g); s.out.clear(); s.cell = null; s.faces = null; s.faceIx = 0; s.low = false; s.lowAsked = false; s.lowWalk = 0; s.toss = false; s.thrown = null; s.tossWalk = 0; s.tossJump = 0; return s; }
    static final Direction[] INTO = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}; // the faces beside an empty spot, the floor under it first (what a fire or a thing set down stands on)
    private static Map<UUID, S> states; // (static, made on first use: fields added live start null)
    static S s(ClaudeEntity g) { if (states == null) states = new HashMap<>(); return states.computeIfAbsent(g.getUUID(), k -> new S()); }

    /** WorkGoal.doUse's word on a click (or why there was none). True: the task is over. */
    public static boolean done(ClaudeEntity g, String result) { s(g).out.add(result); ClaudeMod.LOGGER.info("[Claude hands] {} (Hands.done)", result); return true; }

    public static boolean windowOpen(ClaudeEntity g) { return g.containerMenu != g.inventoryMenu; }

    /** A window left open a minute with no click on it is closed, like a player walking on (called each life tick). */
    public static void tick(ClaudeEntity g) {
        S s = s(g);
        if (!windowOpen(g)) { s.guiTick = 0; return; }
        if (s.guiTick == 0) s.guiTick = g.tickCount;
        if (g.tickCount - s.guiTick > 20 * 60) { ClaudeMod.LOGGER.info("[Claude hands] his window ({}) open 60 s with no click: closed (Hands.tick)", menuName(g.containerMenu)); g.closeContainer(); s.guiTick = 0; }
    }

    /** A step of his plan that is one of these (null: not ours). */
    public static String step(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        switch (st.skill()) {
            case "use_on": return useOn(g, player, st);
            case "use_entity": return useEntity(g, player, st);
            case "use_item": return useItem(g, player, st);
            case "hold": return hold(g, st);
            case "toss": return toss(g, player, st);
            case "gui": return gui(g, player, st);
            case "find": return find(g, player, st);
            case "look_up": return lookUp(g, st);
            case "ride": return ride(g, st);
            case "write": return write(g, player, st);
            case "design": return Design.skill(g, st);
            case "enchant": return Enchanting.enchant(g, player, st);
            case "anvil": return Enchanting.anvil(g, player, st);
            case "brew": return Brewing.brew(g, player, st);
            case "drink": return Brewing.drink(g, st);
            case "until": return Loop.step(g, player, st);
            case "give": return Knowledge.potion(target(st)) != null ? givePotion(g, player, st) : null;
            case "wait": if (st.count() <= 1) return null; g.tasks.add(new com.claudemod.entity.life.Task.Wait(20 * Math.min(st.count(), 120), false)); return "waiting " + Math.min(st.count(), 120) + " s"; // (count = seconds: a brew, a smelt; a bare wait stays the 10 s it was)
            default: return null;
        }
    }

    /** give <a potion by name>: only bottles holding that potion go over (bench 6: a give by item handed them three water bottles as "awkward potions"). Null: not his to give (the give's own gate says so). */
    static String givePotion(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        if (!g.commandActive && !Errand.forThem(g.playerGoal)) return null;
        var want = Knowledge.potion(target(st)); Item bottle = Knowledge.potionItem(target(st));
        java.util.function.Predicate<ItemStack> is = s -> s.is(bottle) && s.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(want);
        int have = g.inventory.count(is), any = g.inventory.count(s -> s.is(bottle));
        if (have == 0) return refuse("give", "give " + target(st), "no bottle of that on me" + (any > 0 ? " (my " + any + " " + Knowledge.id(bottle) + " bottle(s) hold something else: they aren't brewed yet)" : ""));
        g.approaching = true; g.tasks.add(new com.claudemod.entity.life.Task.Toss(bottle, Math.min(Math.max(1, st.count()), have), is));
        ClaudeMod.LOGGER.info("[Claude hands] give {}: {} of his {} {} bottle(s) hold it; those go over (Hands.givePotion)", target(st), have, any, Knowledge.id(bottle));
        return "walking over to give them " + Math.min(Math.max(1, st.count()), have) + " " + target(st);
    }

    static String refuse(String method, String what, String why) { ClaudeMod.LOGGER.info("[Claude hands] {}: refused, {} (Hands.{})", what, why, method); return "failed: " + what + ": " + why; }
    static String target(Skills.Step st) { return st.target() == null ? "" : st.target().trim().toLowerCase(); }
    /** The words of a target that name things ("the lever with a stick" -> lever, stick). */
    static List<String> words(String t) { List<String> out = new ArrayList<>(); for (String w : t.split("[ ,]+")) if (!w.isEmpty() && !List.of("with", "on", "the", "a", "an", "my", "that", "this", "at", "it", "using").contains(w)) out.add(w); return out; }
    /** On a job of theirs (their order running, or their goal still open): what's theirs is his to use for it. */
    static boolean theirJob(ClaudeEntity g) { return g.commandActive || g.playerGoal != null && !g.playerGoal.isBlank() && !g.playerGoal.startsWith("done"); }

    /** The step's clicks are made: what they came to, as its result. */
    static String result(ClaudeEntity g, String what) {
        S s = s(g);
        if (s.out.isEmpty()) return refuse("result", what, "the click was never made (something else took the task off first)");
        boolean bad = false; List<String> parts = new ArrayList<>();
        for (String r : s.out) { if (r.startsWith("failed: ")) { bad = true; parts.add(r.substring(8)); } else parts.add(r); }
        s.out.clear();
        return (bad ? "failed: " : "") + String.join("; ", parts);
    }
    static String asked(String t) { return t.replace(DONE, "").trim(); }

    /** That block where he sees it (or it's his own), nearest first. */
    /** Those he sees, the nearest first, as far as his eyes go (none within 24: `far`): the one look for blocks, so no tool has a range of its own. */
    public static List<BlockPos> seen(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<BlockState> b, int max) { var l = seen(g, level, b, 24, max); return l.isEmpty() ? far(g, level, b, new int[1]) : l; }
    public static List<BlockPos> seen(ClaudeEntity g, ServerLevel level, Block b, int r, int max) { return seen(g, level, s -> s.is(b), r, max); }
    public static List<BlockPos> seen(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<BlockState> b, int r, int max) {
        BlockPos me = g.blockPosition(); List<BlockPos> out = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-r, -8, -r), me.offset(r, 8, r)))
            if (com.claudemod.entity.life.FarSight.there(level, q) && b.test(level.getBlockState(q)) && (ClaudeLife.canSee(g, level, q) || Perception.seesFluid(g, level, q) || Primitives.ownBuild(g, q) != null)) out.add(q.immutable()); // (water and lava stop no ray of canSee's: "no water in your sight" two blocks from the lake)
        out.sort(Comparator.comparingDouble(q -> q.distSqr(me)));
        return out.size() > max ? new ArrayList<>(out.subList(0, max)) : out;
    }

    /**
     * What he can work with a click, in his sight within 16: every block with a window or a state of its own (a table, an anvil,
     * a chest, a furnace, another mod's machine), by kind, nearest first, then other mods' blocks that work by their own click
     * code (usable), each with its spot; for his planner and his chat, as a
     * player standing there sees the room (request bench 4-6, 12-11: "no table", "no anvil yet, need iron for one", "a brewing
     * stand needs a blaze rod" with each standing 4 blocks from him: his facts named no block round him, so he went to make one).
     */
    /** A block a click works, by the game's own code: 2, a station (a window or a state of its own: a block entity, a window provider); 1, another mod's block with click code of its own (its class or one it extends, short of the base block, answers a click: a table that opens its window from its click); 0, neither. Vanilla's other clickables (doors, buttons, levers, beds) he knows already, so they stay out (request 114 by chat, 12-12: the table missing from the list, he read its recipe as a need to make one). */
    public static int usable(ServerLevel level, BlockPos q, BlockState bs) {
        if (bs.isAir()) return 0;
        if (bs.hasBlockEntity() || bs.getMenuProvider(level, q) != null) return 2;
        return clickCode(bs.getBlock().getClass()) && !BuiltInRegistries.BLOCK.getKey(bs.getBlock()).getNamespace().equals("minecraft") ? 1 : 0;
    }
    private static final Map<Class<?>, Boolean> CLICK = new java.util.concurrent.ConcurrentHashMap<>();
    public static boolean clickCode(Class<?> c) {
        return CLICK.computeIfAbsent(c, k -> { for (Class<?> x = k; x != null && x != Block.class && x != net.minecraft.world.level.block.state.BlockBehaviour.class; x = x.getSuperclass())
            for (var m : x.getDeclaredMethods()) if ((m.getName().equals("useWithoutItem") || m.getName().equals("useItemOn")) && !m.isBridge() && !java.lang.reflect.Modifier.isAbstract(m.getModifiers())) return true;
            return false; });
    }
    public static String inSight(ClaudeEntity g) {
        if (!(g.level() instanceof ServerLevel level)) return "";
        BlockPos me = g.blockPosition(); List<BlockPos> hits = new ArrayList<>(), clicks = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-16, -6, -16), me.offset(16, 6, 16))) {
            if (!com.claudemod.entity.life.FarSight.there(level, q)) continue;
            BlockState bs = level.getBlockState(q); if (secondHalf(bs)) continue; // (a bed is one bed: "i can see 2 beds ... so they get the other", rr-audit 18:13:44 12-21, with one bed there)
            int u = usable(level, q, bs); if (u == 2) hits.add(q.immutable()); else if (u == 1) clicks.add(q.immutable());
        }
        hits.sort(Comparator.comparingDouble(q -> q.distSqr(me))); clicks.sort(Comparator.comparingDouble(q -> q.distSqr(me))); hits.addAll(clicks); // (the stations first, then other mods' blocks that work by a click)
        Map<Block, BlockPos> near = new java.util.LinkedHashMap<>(); Map<Block, Integer> n = new HashMap<>();
        for (BlockPos q : hits) {
            Block b = level.getBlockState(q).getBlock();
            if (!near.containsKey(b) && near.size() >= 12) continue;
            if (!ClaudeLife.canSee(g, level, q) && Primitives.ownBuild(g, q) == null) continue;
            near.putIfAbsent(b, q); n.merge(b, 1, Integer::sum); com.claudemod.entity.life.FarSight.looked(g, level, q);
        }
        StringBuilder sb = new StringBuilder("BLOCKS YOU CAN USE, IN YOUR SIGHT (within 16 of you, by your own eyes; use_on <its name> or its x y z clicks one, and a thing that needs a station uses the one here): ");
        if (near.isEmpty()) return sb.append("none (a station you need and don't see here is made or found first).").toString();
        int i = 0;
        for (var e : near.entrySet()) sb.append(i++ > 0 ? "; " : "").append(n.get(e.getKey()) > 1 ? n.get(e.getKey()) + " " : "").append(Knowledge.id(e.getKey())).append(n.get(e.getKey()) > 1 ? ", the nearest at " : " at ").append(Primitives.xyz(e.getValue())).append(" (").append((int) Math.sqrt(e.getValue().distSqr(me))).append(" off)");
        return sb.append(".").toString();
    }
    /** The lower part of a block's side, where his crosshair can land on it (null: a top or an underside, or out of sight). */
    static Vec3 lowSpot(ClaudeEntity g, ServerLevel level, BlockPos p, Direction d) {
        if (d.getAxis() == Direction.Axis.Y) return null;
        var sh = level.getBlockState(p).getShape(level, p); if (sh.isEmpty()) return null;
        var b = sh.bounds().move(p); Vec3 c = b.getCenter(), eye = g.getEyePosition();
        Vec3 in = new Vec3(d.getStepX() > 0 ? b.maxX - 0.02 : d.getStepX() < 0 ? b.minX + 0.02 : c.x, b.minY + (b.maxY - b.minY) * 0.2, d.getStepZ() > 0 ? b.maxZ - 0.02 : d.getStepZ() < 0 ? b.minZ + 0.02 : c.z);
        var r = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(in.subtract(eye).scale(1.05)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
        if (r.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && r.getBlockPos().equals(p) && r.getDirection() == d) return r.getLocation(); // (in his sight; past his reach is a step closer: closer())
        ClaudeMod.LOGGER.info("[Claude hands] the lower part of the {}'s {} isn't in his sight from {}: the look at it meets {} (Hands.lowSpot)", Primitives.name(level.getBlockState(p)), side(d), Primitives.xyz(g.blockPosition()), r.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK ? "nothing" : "the " + Primitives.name(level.getBlockState(r.getBlockPos())) + " at " + Primitives.xyz(r.getBlockPos()) + ", its " + side(r.getDirection()));
        return null;
    }
    /** The lower part of a side can lie past his reach where its middle doesn't (his eyes are over it; he stops as soon as the block is in reach): the last step up to it, as a player leans in. 1: stepping, 0: in reach (or no lower part asked), -1: no closer in 3 s. */
    public static int closer(ClaudeEntity g) {
        S s = s(g); if (!(s.low || s.lowAsked) || s.faces == null || s.cell != null || s.faceIx >= s.faces.size()) return 0;
        Vec3 h = (Vec3) s.faces.get(s.faceIx)[1]; double far = h.distanceTo(g.getEyePosition()); if (far <= 4.5) return 0;
        if (s.lowWalk++ >= 60) return -1;
        if (s.lowWalk == 1) ClaudeMod.LOGGER.info("[Claude hands] the lower part of its {} is {} from his eyes (reach 4.5): a step closer (Hands.closer)", side((Direction) s.faces.get(s.faceIx)[0]), String.format("%.2f", far));
        g.getMoveControl().setWantedPosition(h.x, g.getY(), h.z, 1.0); return 1;
    }
    /** A click the game took that changed nothing he can see: the same side lower down, once a face. What a click does can hang on where on the face it lands (another mod's basin keeps a setting slot high on each side, and a click there goes to the slot, not the basin: his take-click got nothing with 4 brass ingots lying in it, tools/request_bench.md request 104). False: no lower part in sight, or tried. */
    public static boolean nextSpot(ClaudeEntity g, ServerLevel level) {
        S s = s(g); if (s.faces == null || s.faceIx >= s.faces.size() || s.cell != null || s.low || s.lowAsked) return false;
        Object[] f = s.faces.get(s.faceIx); Vec3 h = lowSpot(g, level, (BlockPos) f[2], (Direction) f[0]);
        if (h == null) return false; // (lowSpot said why)
        s.low = true; s.faces.set(s.faceIx, new Object[] {f[0], h, f[2]});
        ClaudeMod.LOGGER.info("[Claude hands] its {} took the click and nothing came of it: the same side lower down (Hands.nextSpot)", side((Direction) f[0]));
        return true;
    }
    /** For a click's result: where it worked when not where it was first tried on that side. */
    public static String spotNote(ClaudeEntity g) { S s = s(g); return s.low && !s.lowAsked ? " (on the lower part of its side: higher up the click was taken and nothing came of it)" : ""; }
    /** For a click's result: his pack and the block's look are the same and its own saved data is not: which of it, so a click that set something else than was meant is told (a bucket "used" on that basin's side set its filter slot and poured nothing: request 105). */
    public static String dataNote(net.minecraft.nbt.CompoundTag was, net.minecraft.nbt.CompoundTag now) {
        if (was == null || now == null || was.equals(now)) return "";
        List<String> keys = new ArrayList<>(); for (String k : new java.util.TreeSet<>(now.getAllKeys())) if (!java.util.Objects.equals(was.get(k), now.get(k))) keys.add(k);
        for (String k : new java.util.TreeSet<>(was.getAllKeys())) if (!now.contains(k)) keys.add(k);
        return keys.isEmpty() ? "" : ": nothing left my pack and the block looks the same; what changed is in its own data (" + String.join(", ", keys.subList(0, Math.min(4, keys.size()))) + "). A click can land on a setting a block keeps on its face: \"low\" after the item clicks the lower part of its side";
    }
    /** Whether any one block of that kind shows from where he stands, within r: the planner's question, asked of many kinds a plan, so no list and no sort, and a block with every side buried is never looked along (Hands.seen looked along every one: all the stone under him, 0.3 to 0.5 s a plan). */
    static boolean anySeen(ClaudeEntity g, ServerLevel level, Block b, int r) {
        BlockPos me = g.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(me.offset(-r, -8, -r), me.offset(r, 8, r))) {
            if (!com.claudemod.entity.life.FarSight.there(level, q) || !level.getBlockState(q).is(b)) continue;
            for (Direction d : Direction.values()) if (!level.getBlockState(q.relative(d)).canOcclude()) { if (ClaudeLife.canSee(g, level, q)) return true; break; }
        }
        return false;
    }

    /** use_on <x y z | block> [item]: a right-click on that block, with that item in hand (none: an empty hand), count times. */
    public static String useOn(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level(); String t = target(st);
        if (t.endsWith(DONE)) return result(g, "use_on " + asked(t));
        boolean sneak = (" " + t + " ").contains(" sneak "); if (sneak) t = (" " + t + " ").replace(" sneak ", " ").trim(); // (a sneak-click: the item goes onto a chest or a machine instead of opening it)
        boolean low = (" " + t + " ").contains(" low "); if (low) t = (" " + t + " ").replace(" low ", " ").trim(); // (the lower part of its side: where on a face a click lands can matter, lowSpot)
        Matcher m = AT.matcher(t); BlockPos p; String itemName;
        if (m.find()) { p = Primitives.coords(m); itemName = m.group(4); }
        else {
            List<String> w = words(t);
            if (w.isEmpty()) return refuse("useOn", "use_on " + t, "use_on takes x y z or a block's name, then the item to use on it if any");
            var b = Knowledge.blocks(w.get(0));
            if (b == null) return refuse("useOn", "use_on " + t, "no block called '" + w.get(0) + "' in this game" + Knowledge.like(w.get(0)));
            List<BlockPos> near = seen(g, level, b, 16, 1);
            if (near.isEmpty()) return refuse("useOn", "use_on " + t, "no " + w.get(0) + " in sight within 16 (go where one is first)");
            p = near.get(0); itemName = w.size() > 1 ? w.get(1) : null;
        }
        String what = "use_on " + Primitives.xyz(p) + (itemName == null ? "" : " " + itemName);
        if (!com.claudemod.entity.life.FarSight.there(level, p)) return refuse("useOn", what, "that spot isn't loaded (too far off to know it)");
        if (Primitives.knownHow(g, player, level, p) == null) return refuse("useOn", what, "I can't know what's there: never seen it, not one of my builds, and nobody told me of it");
        BlockState bs = level.getBlockState(p);
        BlockPos cell = null; // a spot a crosshair can't land on (air, or a thing with no outline: fire): with an item, the click goes on a face beside it that looks into it, as a player's does (a fire lit in a frame, a thing used "in" a space)
        if (bs.getShape(level, p).isEmpty()) {
            if (itemName == null) return refuse("useOn", what, bs.isAir() ? "nothing there to click (it's air)" : "the " + Primitives.name(bs) + " there can't be clicked (a crosshair goes through it)");
            for (Direction d : INTO) { BlockPos n = p.relative(d); if (!level.getBlockState(n).getShape(level, n).isEmpty()) { cell = p.immutable(); p = n; bs = level.getBlockState(n); break; } }
            if (cell == null) return refuse("useOn", what, "nothing there to click, and no block beside that spot to click toward it");
        }
        Item item = null;
        if (itemName != null) {
            item = ClaudeLife.item(itemName);
            if (item == null) return refuse("useOn", what, "no item called '" + itemName + "' in this game" + Knowledge.like(itemName));
            final Item it = item; if (g.inventory.count(x -> x.is(it)) == 0) return refuse("useOn", what, "no " + Knowledge.id(item) + " on me (get it first)");
        }
        if (player != null && (bs.hasBlockEntity() || bs.getMenuProvider(level, p) != null) && (ClaudeLife.protectedBlock(g, player, p) || com.claudemod.entity.life.Owners.at(g.level(), p) != null) && !theirJob(g))
            return refuse("useOn", what, "the " + Primitives.name(bs) + " is theirs: I open their things only on a job they gave me (ask first)");
        { S s0 = fresh(g); s0.cell = cell; s0.lowAsked = low; }
        Direction front = cell == null ? front(bs) : null; // a thing with a front is worked from its front: he comes round to it when he stands behind or beside it and the ground before it is free
        if (front != null && onFace(g, level, p, front) == null) { BlockPos at = p.relative(front, 2);
            if (com.claudemod.entity.life.PlaceAim.standable(level, at) && level.getBlockState(p.relative(front)).getCollisionShape(level, p.relative(front)).isEmpty()) { g.tasks.add(new Task.GoTo(at.immutable(), 0.6));
                ClaudeMod.LOGGER.info("[Claude hands] {}: the {} faces {}, he's not before it: round to {} first (Hands.useOn)", what, Primitives.name(bs), front.getName(), Primitives.xyz(at)); } }
        g.tasks.add(new Task.Use(p.immutable(), null, item, Math.max(1, Math.min(64, st.count())), sneak));
        g.skillQueue.addFirst(new Skills.Step(st.skill(), t + " " + DONE, st.count(), st.where()));
        ClaudeMod.LOGGER.info("[Claude hands] {}: the {}, the click queued{}{} (Hands.useOn)", what, Primitives.name(bs), item == null ? "" : " with " + Knowledge.id(item), cell == null ? "" : " (the spot at " + Primitives.xyz(cell) + " is empty: the click goes on a face beside it that looks into it)");
        return cell != null ? "to that empty spot at " + Primitives.xyz(cell) + " to use " + Knowledge.id(item) + " in it (on a block face beside it)" : "to the " + Primitives.name(bs) + " at " + Primitives.xyz(p) + " to " + (item == null ? "click it" : "use " + Knowledge.id(item) + " on it");
    }

    /** The front of a block that holds something or does work, where its state says which way it faces (a furnace, a shelf, a mod's bin or machine): the face a click is tried on first. Null: it has none. */
    static Direction front(BlockState s) {
        var f = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        return s.hasBlockEntity() && s.hasProperty(f) ? s.getValue(f) : null;
    }
    /** For a click's result: the block he held went down beside the thing instead (the thing took nothing on that face, so the game placed it). */
    public static String placedNote(ServerLevel level, BlockPos at, Direction face, BlockState was, Item held) {
        BlockPos n = at.relative(face); BlockState now = level.getBlockState(n);
        return held instanceof net.minecraft.world.item.BlockItem bi && now.is(bi.getBlock()) && !was.is(bi.getBlock()) ? " (NOT taken: it went down as a block at " + Primitives.xyz(n) + " against its " + side(face) + "; dig_at gets it back" + (front(level.getBlockState(at)) != null ? ", and its front is its " + side(front(level.getBlockState(at))) : "") + ")" : "";
    }

    /** Where on that face of a block his crosshair can land from where he stands (null: he can't see that face, or there's nothing there to click). */
    static Vec3 onFace(ClaudeEntity g, ServerLevel level, BlockPos p, Direction d) {
        var sh = level.getBlockState(p).getShape(level, p); if (sh.isEmpty()) return null;
        var b = sh.bounds().move(p); Vec3 c = b.getCenter(), eye = g.getEyePosition();
        Vec3 f = new Vec3(d.getStepX() > 0 ? b.maxX : d.getStepX() < 0 ? b.minX : c.x, d.getStepY() > 0 ? b.maxY : d.getStepY() < 0 ? b.minY : c.y, d.getStepZ() > 0 ? b.maxZ : d.getStepZ() < 0 ? b.minZ : c.z);
        List<Vec3> aims = new ArrayList<>(); aims.add(f); for (Direction e : Direction.values()) if (e.getAxis() != d.getAxis()) aims.add(f.add(e.getStepX() * 0.3, e.getStepY() * 0.3, e.getStepZ() * 0.3)); // (its middle, then toward each edge: a torch or a rim may hide the middle)
        for (Vec3 aim : aims) {
            Vec3 in = aim.subtract(d.getStepX() * 0.02, d.getStepY() * 0.02, d.getStepZ() * 0.02);
            var r = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(in.subtract(eye).scale(1.05)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
            if (r.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && r.getBlockPos().equals(p) && r.getDirection() == d && r.getLocation().distanceTo(eye) <= 4.5) return r.getLocation();
        }
        return null;
    }

    /**
     * The face his click goes on now: {face, where on it, the block}. First the one his crosshair meets; a click that did nothing
     * goes on to the other faces he can see, the top first (nextFace), as a player tries the top of a thing after its side: what
     * a block does can hang on the face (another mod's depot takes an item on its top only; a chiseled bookshelf on its front).
     * For an empty spot it is the faces beside the spot that look into it. Null: none (left) that he can see.
     */
    public static Object[] face(ClaudeEntity g, ServerLevel level, BlockPos p, Direction cross, Vec3 crossHit) {
        S s = s(g);
        if (s.faces == null) { s.faces = new ArrayList<>(); s.faceIx = 0;
            if (s.cell != null) { for (Direction d : INTO) { BlockPos n = s.cell.relative(d); Vec3 h = onFace(g, level, n, d.getOpposite()); if (h != null) s.faces.add(new Object[] {d.getOpposite(), h, n.immutable()}); } }
            else { Direction front = front(level.getBlockState(p)); Vec3 fh = front == null || front == cross ? null : onFace(g, level, p, front);
                if (fh != null) s.faces.add(new Object[] {front, fh, p}); // (its front first, where he can see it)
                s.faces.add(new Object[] {cross, crossHit, p});
                for (Direction d : new Direction[] {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN}) if (d != cross && (fh == null || d != front)) { Vec3 h = onFace(g, level, p, d); if (h != null) s.faces.add(new Object[] {d, h, p}); } }
            if (s.lowAsked && s.cell == null) for (int i = 0; i < s.faces.size(); i++) { Object[] f = s.faces.get(i); Vec3 h = lowSpot(g, level, (BlockPos) f[2], (Direction) f[0]); if (h != null) s.faces.set(i, new Object[] {f[0], h, f[2]}); } // ("low": each side's lower part)
        }
        return s.faceIx < s.faces.size() ? s.faces.get(s.faceIx) : null;
    }
    /** The click task starts (or starts over after a walk): the faces are worked out afresh from where he stands now. */
    public static void started(ClaudeEntity g) { S s = s(g); if (s.thrown == null) { s.faces = null; s.faceIx = 0; s.low = false; s.lowWalk = 0; } }
    public static boolean tossing(ClaudeEntity g) { return s(g).toss; }
    /** The click on that face did nothing: on to the next one he can see (false: none left). */
    public static boolean nextFace(ClaudeEntity g) { S s = s(g); if (s.faces == null || s.faceIx + 1 >= s.faces.size()) return false; s.faceIx++; s.low = false; ClaudeMod.LOGGER.info("[Claude hands] nothing on its {}: trying its {} (Hands.nextFace)", side((Direction) s.faces.get(s.faceIx - 1)[0]), side((Direction) s.faces.get(s.faceIx)[0])); return true; }
    public static String side(Direction d) { return d == Direction.UP ? "top" : d == Direction.DOWN ? "underside" : d.getName() + " side"; }
    /** For a click's result: the faces it was tried on when more than the first, the face that took it when not the first, what an empty spot holds now. */
    public static String faceNote(ClaudeEntity g, ServerLevel level, boolean worked) {
        S s = s(g); StringBuilder sb = new StringBuilder();
        if (s.faces != null && s.faceIx > 0 && s.cell == null) { if (worked) sb.append(" (on its ").append(side((Direction) s.faces.get(Math.min(s.faceIx, s.faces.size() - 1))[0])).append(": its ").append(side((Direction) s.faces.get(0)[0])).append(" took nothing)");
            else { sb.append(" (tried each face I can see: "); for (int i = 0; i < s.faces.size(); i++) sb.append(i > 0 ? ", " : "").append(side((Direction) s.faces.get(i)[0])); sb.append(")"); } }
        if (s.cell != null) { BlockState now = level.getBlockState(s.cell); sb.append(now.isAir() ? " (the spot at " + Primitives.xyz(s.cell) + " is still empty)" : ": the spot at " + Primitives.xyz(s.cell) + " now holds " + Primitives.name(now)); }
        return sb.toString();
    }

    /** toss <item> <x y z | block>: thrown (a player's Q) so it lands on that block, count of them: for what takes things dropped on it and gives a click nothing (a hopper, another mod's millstone, pool or altar, a fire). An empty spot named: onto what lies under it. */
    public static String toss(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level(); String t = target(st);
        if (t.endsWith(DONE)) return result(g, "toss " + asked(t));
        Matcher m = Pattern.compile("(-?\\d+)[ ,_]+(-?\\d+)[ ,_]+(-?\\d+)").matcher(t); BlockPos p = null; String rest = t;
        if (m.find()) { p = new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))); rest = (t.substring(0, m.start()) + " " + t.substring(m.end())).trim(); }
        List<String> w = words(rest); w.removeIf(x -> List.of("onto", "into", "in", "to").contains(x));
        if (w.isEmpty() || p == null && w.size() < 2) return refuse("toss", "toss " + t, "toss takes the item, then x y z or a block's name: where it should land");
        Item item = ClaudeLife.item(w.get(0));
        if (item == null) return refuse("toss", "toss " + t, "no item called '" + w.get(0) + "' in this game" + Knowledge.like(w.get(0)));
        int have = g.inventory.count(x -> x.is(item));
        if (have == 0) return refuse("toss", "toss " + t, "no " + Knowledge.id(item) + " on me (get it first)");
        if (p == null) { var b = Knowledge.blocks(w.get(1));
            if (b == null) return refuse("toss", "toss " + t, "no block called '" + w.get(1) + "' in this game" + Knowledge.like(w.get(1)));
            List<BlockPos> near = seen(g, level, b, 16, 1);
            if (near.isEmpty()) return refuse("toss", "toss " + t, "no " + w.get(1) + " in sight within 16 (go where one is first)");
            p = near.get(0); }
        String what = "toss " + Knowledge.id(item) + " " + Primitives.xyz(p);
        if (!com.claudemod.entity.life.FarSight.there(level, p)) return refuse("toss", what, "that spot isn't loaded (too far off to know it)");
        if (Primitives.knownHow(g, player, level, p) == null) return refuse("toss", what, "I can't know what's there: never seen it, not one of my builds, and nobody told me of it");
        BlockState bs = level.getBlockState(p);
        if (bs.isAir()) { if (level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) return refuse("toss", what, "nothing there or under it for it to land on"); p = p.below(); bs = level.getBlockState(p); }
        if (player != null && bs.hasBlockEntity() && (ClaudeLife.protectedBlock(g, player, p) || com.claudemod.entity.life.Owners.at(g.level(), p) != null) && !theirJob(g))
            return refuse("toss", what, "the " + Primitives.name(bs) + " is theirs: I put things in their things only on a job they gave me (ask first)");
        int n = Math.max(1, Math.min(st.count(), have));
        fresh(g).toss = true;
        g.tasks.add(new Task.Use(p.immutable(), null, item, n, false));
        g.skillQueue.addFirst(new Skills.Step(st.skill(), t + " " + DONE, st.count(), st.where()));
        ClaudeMod.LOGGER.info("[Claude hands] {}: onto the {}, {} of them, the throw queued (Hands.toss)", what, Primitives.name(bs), n);
        return "to the " + Primitives.name(bs) + " at " + Primitives.xyz(p) + " to toss " + n + " " + Knowledge.id(item) + " onto it";
    }

    /** The look (pitch, down positive) that lands a dropped item d blocks off and dy above his hand (below: negative), by the game's own throw: 0.3 along the look and 0.1 more upward, and by chance up to a tenth either way on that rise ((rand - rand) * 0.1, the middle likeliest: Player.drop). The look the most of that chance comes down on the block with; null when none does for more than `sure` of it (a step closer does better: from 1.9 off a top 0.7 over his hand 7 throws in 10 land, from beside it all of them: a pack's raised basin, missed, tools/request_bench.md request 104). */
    public static Float lob(double d, double dy, double sure) { double[] l = lobBest(d, dy, null); return l[1] > sure + 1e-9 ? Float.valueOf((float) l[0]) : null; }
    /** lob's look and the share of the throw's chance that lands with it ({pitch, share}; share 0: none does), past what stands in the item's way (hits: blocks along and up from his hand; null: open air). */
    public static double[] lobBest(double d, double dy, java.util.function.BiPredicate<Double, Double> hits) {
        double best = 0, bestShare = 0;
        for (float pitch = 80; pitch >= -87.5f; pitch -= 2.5f) {
            double ok = 0, all = 0;
            for (int i = -7; i <= 7; i++) { double chance = i * 0.0125, w = 1 - Math.abs(chance) / 0.1; all += w;
                double vh = 0.3 * Math.cos(Math.toRadians(pitch)), vy = -0.3 * Math.sin(Math.toRadians(pitch)) + 0.1 + chance, x = 0, y = 0; boolean lands = false;
                for (int k = 0; k < 80; k++) { vy -= 0.04; double nx = x + vh, ny = y + vy; // (an item's tick: gravity, the move, then the air's drag)
                    if (vy < 0 && y >= dy && ny <= dy) { x += vh * (y - dy) / (y - ny); lands = true; break; }
                    if (nx > d - 0.5 && ny < dy) break; // (into the block's side, under its top)
                    if (hits != null && hits.test(nx, ny)) break; // (into a block on the way: one over the thing takes a steep lob on its side)
                    x = nx; y = ny; vh *= 0.98; vy *= 0.98; }
                if (lands && Math.abs(x - d) < 0.45) ok += w;
            }
            if (ok / all > bestShare + 1e-9) { bestShare = ok / all; best = pitch; }
        }
        return new double[] {best, bestShare};
    }
    /** What stands in a thrown item's way from a hand at `from` toward (ux, uz): its box against the world's blocks at each point of the flight (a mixer over a basin took a steep lob on its side, the ingots fell beside the basin: tools/request_bench.md, request 104). */
    static java.util.function.BiPredicate<Double, Double> way(ServerLevel level, Vec3 from, double ux, double uz) {
        Map<Long, Boolean> known = new HashMap<>(); // (a sixteenth's grid: the flights of one aim cross the same air)
        return (x, y) -> known.computeIfAbsent(Math.round(x * 16) * 100000L + Math.round(y * 16), k -> { double px = from.x + ux * x, py = from.y + y, pz = from.z + uz * x;
            return !level.noCollision(new net.minecraft.world.phys.AABB(px - 0.12, py + 0.01, pz - 0.12, px + 0.12, py + 0.25, pz + 0.12)); });
    }

    /** A toss, once he is in reach and sight of the block (WorkGoal.doUse hands it over each tick): the last steps up to it, the look that lands it, a Q press per stack, then what became of them. True: over. */
    public static boolean tossAt(ClaudeEntity g, ServerLevel level, Task.Use t, int ticks) {
        S s = s(g); BlockPos p = t.pos(); BlockState bs = level.getBlockState(p); String what = Primitives.name(bs) + " at " + Primitives.xyz(p), item = Knowledge.id(t.item());
        var col = bs.getCollisionShape(level, p); double top = col.isEmpty() ? 0.3 : col.max(Direction.Axis.Y);
        Vec3 land = new Vec3(p.getX() + 0.5, p.getY() + top, p.getZ() + 0.5);
        java.util.function.Predicate<net.minecraft.world.entity.item.ItemEntity> kind = e -> e.isAlive() && e.getItem().is(t.item());
        var about = new net.minecraft.world.phys.AABB(p).inflate(3);
        if (s.thrown == null) {
            double dx = land.x - g.getX(), dz = land.z - g.getZ(), d = Math.sqrt(dx * dx + dz * dz), dy = land.y - (g.getEyeY() - 0.3);
            double ux = dx / Math.max(d, 1e-6), uz = dz / Math.max(d, 1e-6); Vec3 hand = new Vec3(g.getX(), g.getEyeY() - 0.3, g.getZ());
            double[] l = lobBest(d, dy, way(level, hand, ux, uz));
            if (s.tossJump == 0 && l[1] < 0.97) { // (no sure throw from where he stands: from the top of a jump, where his hand is over more tops and a flat throw passes under what is over the thing, or a step closer: whichever lands it)
                double up = 1.2; double[] j = g.onGround() && level.noCollision(g, g.getBoundingBox().move(0, up, 0)) ? lobBest(d, dy - up, way(level, hand.add(0, up, 0), ux, uz)) : new double[2];
                boolean near = d <= 1.05 || s.tossWalk >= 80;
                if (j[1] >= 0.97 || near && j[1] > l[1] + 0.02) { g.getNavigation().stop(); g.getJumpControl().jump(); s.tossJump = 1;
                    ClaudeMod.LOGGER.info("[Claude hands] toss: from {} off the {} a throw lands {}% of its chance standing, {}% from the top of a jump: jumping (Hands.tossAt)", String.format("%.2f", d), what, Math.round(l[1] * 100), Math.round(j[1] * 100)); return false; }
                if (!near) { if (s.tossWalk++ % 10 == 0) g.getNavigation().moveTo(land.x, g.getY(), land.z, 1.0); return false; } // (a lob carries about two blocks: the last steps up to it)
            }
            if (s.tossJump > 0 && s.tossJump++ < 12 && (g.onGround() || g.getDeltaMovement().y > 0.03)) return false; // (the jump's rise: the throw goes at its top, from where his hand then is)
            if (l[1] <= 0) {
                g.getNavigation().stop();
                return done(g, "failed: can't lob " + item + " onto the " + what + " from where I can stand (" + String.format("%.1f", d) + " off, its top " + String.format("%.1f", dy) + " from my hand): it wants a stand beside it, its top no higher than my eyes, and nothing close over it");
            }
            float pitch = (float) l[0];
            g.getNavigation().stop();
            float yaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90f;
            g.setYRot(yaw); g.setYHeadRot(yaw); g.setXRot(pitch);
            s.tossBase = 0; for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, about, kind)) s.tossBase += e.getItem().getCount();
            s.thrown = new ArrayList<>(); s.tossTick = ticks; s.tossN = 0; s.tossPath = new StringBuilder(); int want = t.times();
            for (int i = 0; i < g.inventory.items.getContainerSize() && want > 0; i++) { // the real stacks, a Q press each
                ItemStack in = g.inventory.items.getItem(i); if (in.isEmpty() || !in.is(t.item())) continue;
                ItemStack out = in.split(Math.min(want, in.getCount())); if (in.isEmpty()) g.inventory.items.setItem(i, ItemStack.EMPTY);
                want -= out.getCount(); s.tossN += out.getCount(); var e = g.drop(out, false, true); if (e != null) s.thrown.add(e);
            }
            if (s.tossN == 0) return done(g, "failed: no " + item + " on me");
            g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            ClaudeMod.LOGGER.info("[Claude hands] toss: {} {} thrown at the {} from {} off (its top {} from his hand{}), pitch {}, {}% of the throw's chance lands (Hands.tossAt)", s.tossN, item, what, String.format("%.2f", d), String.format("%.2f", dy), s.tossJump > 0 ? ", at the top of a jump" : "", pitch, Math.round(l[1] * 100));
            return false;
        }
        if (ticks - s.tossTick < 30) { // (they land, and what takes them takes them)
            if (s.tossPath != null && !s.thrown.isEmpty() && (ticks - s.tossTick) % 3 == 1) { var e = s.thrown.get(0); s.tossPath.append(String.format(" t%d %.2f,%.2f,%.2f%s", ticks - s.tossTick, e.getX() - land.x, e.getY() - land.y, e.getZ() - land.z, e.isAlive() ? e.onGround() ? "g" : "" : "x")); } // (where the first of them went, from the spot it was thrown at: a miss says how it missed)
            return false; }
        int on = 0, beside = 0; BlockPos fell = null;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, about, kind)) {
            if (Math.abs(e.getX() - land.x) <= 0.5 && Math.abs(e.getZ() - land.z) <= 0.5 && e.getY() >= p.getY()) on += e.getItem().getCount(); else { beside += e.getItem().getCount(); fell = e.blockPosition(); } }
        int lying = Math.max(0, on + beside - s.tossBase), took = Math.max(0, s.tossN - lying); beside = Math.min(beside, lying); on = lying - beside;
        String came = took == s.tossN ? "it took them" : (took > 0 ? "it took " + took + ", " : "") + (on > 0 ? on + " lie on it, not taken" + (beside > 0 ? ", " : "") : "") + (beside > 0 ? beside + " fell beside it at " + Primitives.xyz(fell) + " (pick_up gets them back)" : "");
        if (took < s.tossN) ClaudeMod.LOGGER.info("[Claude hands] toss: {} of {} {} not taken by the {}; the first one's way, from the spot aimed at (x,y,z; g on the ground, x gone):{} (Hands.tossAt)", s.tossN - took, s.tossN, item, what, s.tossPath);
        return done(g, (took == 0 && on == 0 ? "failed: " : "") + "tossed " + s.tossN + " " + item + " onto the " + what + ": " + came);
    }

    /** ride <x y z>: what he's mounted on, steered to that spot (Task.Ride). */
    public static String ride(ClaudeEntity g, Skills.Step st) {
        String t = target(st);
        if (t.endsWith(DONE)) return result(g, "ride " + asked(t));
        Matcher m = AT.matcher(t);
        if (!m.find()) return refuse("ride", "ride " + t, "ride takes the x y z to ride to");
        BlockPos p = Primitives.coords(m); Entity v = g.getVehicle();
        if (v == null) return refuse("ride", "ride " + t, "I'm not riding anything (use_entity the boat or the horse first: that gets me on)");
        fresh(g);
        g.tasks.add(new Task.Ride(p.immutable()));
        g.skillQueue.addFirst(new Skills.Step(st.skill(), t + " " + DONE, st.count(), st.where()));
        ClaudeMod.LOGGER.info("[Claude hands] ride {}: on a {}, {} blocks to go (Hands.ride)", Primitives.xyz(p), Knowledge.id(v.getType()), (int) Math.sqrt(v.blockPosition().distSqr(p)));
        return "riding the " + Knowledge.id(v.getType()) + " to " + Primitives.xyz(p);
    }

    /** write <x y z or "sign"> <text>: the sign clicked (its editor opens for him, as for a player), then its lines set: split with |, or wrapped at 15 letters; 4 lines. */
    public static String write(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level();
        String raw = st.target() == null ? "" : st.target().trim(); boolean fin = raw.endsWith(DONE); if (fin) raw = raw.substring(0, raw.length() - DONE.length()).trim();
        Matcher m = Pattern.compile("^(-?[0-9]+)[ ,]+(-?[0-9]+)[ ,]+(-?[0-9]+)[ ,:]*").matcher(raw); BlockPos p; String text;
        if (m.find()) { p = new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))); text = raw.substring(m.end()); }
        else if (raw.toLowerCase().startsWith("sign")) {
            text = raw.substring(4).replaceFirst("^[ ,:]+", ""); p = null; double best = 1e9;
            for (BlockPos q : BlockPos.betweenClosed(g.blockPosition().offset(-12, -4, -12), g.blockPosition().offset(12, 6, 12)))
                if (com.claudemod.entity.life.FarSight.there(level, q) && level.getBlockState(q).is(net.minecraft.tags.BlockTags.ALL_SIGNS) && q.distSqr(g.blockPosition()) < best && (ClaudeLife.canSee(g, level, q) || q.distSqr(g.blockPosition()) <= 9)) { best = q.distSqr(g.blockPosition()); p = q.immutable(); }
            if (p == null) return refuse("write", "write " + raw, "no sign in sight within 12 (put one down first: place_at x y z oak_sign)");
        } else return refuse("write", "write " + raw, "write takes the sign's x y z (or the word sign for the nearest one), then the text");
        String what = "write " + Primitives.xyz(p);
        if (!com.claudemod.entity.life.FarSight.there(level, p) || !(level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign)) return refuse("write", what, "no sign there");
        if (sign.isWaxed()) return refuse("write", what, "that sign is waxed: its text is fixed");
        List<String> lines = new ArrayList<>();
        for (String part : text.split("[|]")) { String line = "";
            for (String word : part.trim().split(" +")) { if (!line.isEmpty() && line.length() + 1 + word.length() > 15) { lines.add(line); line = word; } else line = line.isEmpty() ? word : line + " " + word; }
            lines.add(line); }
        if (text.isBlank()) return refuse("write", what, "no text given to write");
        if (lines.size() > 4) return refuse("write", what, "that is " + lines.size() + " lines at 15 letters a line; a sign holds 4 (shorten it, or use a second sign)");
        if (!fin) {
            fresh(g);
            g.tasks.add(new Task.Use(p, null, null, 1));
            g.skillQueue.addFirst(new Skills.Step(st.skill(), raw + " " + DONE, st.count(), st.where()));
            ClaudeMod.LOGGER.info("[Claude hands] {}: the sign clicked first, {} line(s) to write (Hands.write)", what, lines.size());
            return "to the sign at " + Primitives.xyz(p) + " to write on it";
        }
        if (s(g).out.stream().anyMatch(r -> r.startsWith("failed"))) return result(g, what);
        if (!g.getUUID().equals(sign.getPlayerWhoMayEdit())) return refuse("write", what, "the sign didn't open for me to write on (someone else is at it)");
        while (lines.size() < 4) lines.add("");
        boolean front = sign.isFacingFrontText(g);
        sign.updateSignText(g, front, lines.stream().map(net.minecraft.server.network.FilteredText::passThrough).toList());
        String now = java.util.Arrays.stream(sign.getText(front).getMessages(false)).map(net.minecraft.network.chat.Component::getString).filter(x -> !x.isEmpty()).collect(java.util.stream.Collectors.joining(" / "));
        ClaudeMod.LOGGER.info("[Claude hands] {}: the sign's {} now reads \"{}\" (Hands.write)", what, front ? "front" : "back", now);
        return "wrote on the sign at " + Primitives.xyz(p) + ": it reads \"" + now + "\"";
    }

    /** What a player sees of a creature at a glance: a villager's trade by its clothes, a young one, a tame one. "" for none of those. */
    static String kind(Entity e) {
        String k = "";
        if (e instanceof net.minecraft.world.entity.npc.VillagerDataHolder v) { String p = BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession()).getPath(); k += " " + (p.equals("none") ? "jobless" : p); }
        if (e instanceof net.minecraft.world.entity.AgeableMob a && a.isBaby()) k += " young";
        if (e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null) k += " tame";
        if (e.getVehicle() != null) k += " riding a " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getVehicle().getType()).getPath().replace('_', ' ') + " (it can't walk)"; // (a villager in a minecart read as one that would walk to its job block, bench 15 by chat)
        return k;
    }
    /** A click on a creature that the game took and that changed nothing he can see (no window, not his pack, not riding it): said so, with what a player sees of it (a villager with nothing to trade shakes its head). */
    public static String tookNothing(Entity e) {
        if (e instanceof net.minecraft.world.entity.npc.AbstractVillager av && av.getOffers().isEmpty())
            return ": it shook its head, it has nothing to trade" + (e instanceof net.minecraft.world.entity.npc.VillagerDataHolder v && v.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.NONE ? " (it has no job: a villager trades once it has taken a job block" + (e.getVehicle() != null ? "; riding a " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getVehicle().getType()).getPath().replace('_', ' ') + " it can't walk to one, so the block has to be set down right beside it" : "") + ")" : ""); // (the click's own line said nothing of the cart: six clicks on a villager 6 off its lectern, bench 15 by chat 02:32 12-12)
        return ": it took the click and nothing changed that I can see (no window opened, nothing in my pack)";
    }

    /** use_entity <mob> [item]: a right-click on the nearest of them he knows of (count: that many different ones), with that item in hand. */
    public static String useEntity(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        String t = target(st);
        if (t.endsWith(DONE)) return result(g, "use_entity " + asked(t));
        boolean sneak = (" " + t + " ").contains(" sneak "); if (sneak) t = (" " + t + " ").replace(" sneak ", " ").trim(); // (a sneak-click: a tame horse's window instead of its saddle)
        BlockPos nearTo = null; { Matcher at = AT.matcher(t); if (at.find()) { nearTo = Primitives.coords(at); t = (t.substring(0, at.start()) + " " + (at.group(4) == null ? "" : at.group(4))).trim(); } } // (a spot from find: the one standing there, not the nearest)
        List<String> w = words(t); String kindWord = null;
        if (w.size() > 1 && ClaudeLife.item(w.get(1)) == null) kindWord = w.remove(1); // ("villager fletcher": no item by that name, so which kind of them)
        if (w.isEmpty()) return refuse("useEntity", "use_entity " + t, "use_entity takes a mob's name, then the item to use on it if any");
        EntityType<?> type = Knowledge.entity(w.get(0));
        if (type == null) return refuse("useEntity", "use_entity " + t, "no mob called '" + w.get(0) + "' in this game" + Knowledge.like(w.get(0)));
        Item item = null;
        if (w.size() > 1) {
            item = ClaudeLife.item(w.get(1));
            if (item == null) return refuse("useEntity", "use_entity " + t, "no item called '" + w.get(1) + "' in this game" + Knowledge.like(w.get(1)));
            final Item it = item; if (g.inventory.count(x -> x.is(it)) == 0) return refuse("useEntity", "use_entity " + t, "no " + Knowledge.id(item) + " on me (get it first)");
        }
        List<Entity> es = new ArrayList<>(Perception.known(g, Entity.class, g.getBoundingBox().inflate(24), e -> e.getType() == type && e.isAlive() && e != g));
        if (es.isEmpty()) return refuse("useEntity", "use_entity " + t, "no " + Knowledge.id(type) + " in sight or earshot within 24 (go where they are first)");
        if (kindWord != null) { final String kw = kindWord; es.removeIf(e -> !(" " + kind(e) + " ").contains(" " + kw + " ")); if (es.isEmpty()) return refuse("useEntity", "use_entity " + t, "no " + kw + " " + Knowledge.id(type) + " in sight or earshot within 24 (find " + w.get(0) + " lists the ones about, each with its kind)"); }
        if (!theirJob(g)) es.removeIf(e -> e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null && !o.getOwnerUUID().equals(g.getUUID()));
        if (es.isEmpty()) return refuse("useEntity", "use_entity " + t, "the " + Knowledge.id(type) + " here is someone's pet: theirs, not mine to handle unasked");
        es.sort(Comparator.<Entity>comparingInt(e -> e instanceof net.minecraft.world.entity.AgeableMob a && a.isBaby() ? 2 : e instanceof net.minecraft.world.entity.animal.Animal a && !a.canFallInLove() ? 1 : 0).thenComparingDouble(g::distanceToSqr)); // (grown ones, ready ones first: the fed pair is the one that breeds)
        if (nearTo != null) { final net.minecraft.world.phys.Vec3 nt = net.minecraft.world.phys.Vec3.atCenterOf(nearTo); es.sort(Comparator.comparingDouble(e -> e.distanceToSqr(nt))); }
        int n = Math.max(1, Math.min(st.count(), es.size()));
        fresh(g);
        for (int i = 0; i < n; i++) { Entity e = es.get(i);
            if (g.distanceTo(e) > 6) g.tasks.add(new Task.GoTo(e.blockPosition(), 3));
            g.tasks.add(new Task.Use(null, e.getUUID(), item, 1, sneak)); }
        g.skillQueue.addFirst(new Skills.Step(st.skill(), t + " " + DONE, st.count(), st.where()));
        ClaudeMod.LOGGER.info("[Claude hands] use_entity {}: {} of the {} {} he knows of, the click{} queued{} (Hands.useEntity)", t, n, es.size(), Knowledge.id(type), n > 1 ? "s" : "", item == null ? "" : " with " + Knowledge.id(item));
        return "to " + (n > 1 ? n + " " : "the ") + Knowledge.id(type) + " " + (int) g.distanceTo(es.get(0)) + " off to " + (item == null ? "click it" : "use " + Knowledge.id(item) + " on it");
    }

    /** use_item <item>: a right-click in the air with it (drunk, thrown, blown, drawn and loosed), count times; it goes the way he looks. */
    public static String useItem(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        String t = target(st);
        if (t.endsWith(DONE)) return result(g, "use_item " + asked(t));
        List<String> w = words(t);
        Item item = w.isEmpty() ? null : ClaudeLife.item(w.get(0));
        if (item == null) return refuse("useItem", "use_item " + t, w.isEmpty() ? "use_item takes the item to use" : "no item called '" + w.get(0) + "' in this game" + Knowledge.like(w.get(0)));
        if (g.inventory.count(x -> x.is(item)) == 0) return refuse("useItem", "use_item " + t, "no " + Knowledge.id(item) + " on me (get it first)");
        String pearl = item == net.minecraft.world.item.Items.ENDER_PEARL ? pearl(g, t) : "";
        if (pearl.startsWith("failed")) return pearl;
        fresh(g);
        Matcher held = Pattern.compile("\\bhold ([0-9]{1,2}(?:[.][0-9]+)?)").matcher(t); int hold = held.find() ? (int) Math.round(Math.min(60, Double.parseDouble(held.group(1))) * 20) : 0; // ("use_item horn hold 3": the button kept down 3 s, then let go)
        g.tasks.add(new Task.Use(null, null, item, Math.max(1, Math.min(64, st.count())), false, hold));
        g.skillQueue.addFirst(new Skills.Step(st.skill(), t + " " + DONE, st.count(), st.where()));
        return "using the " + Knowledge.id(item) + pearl;
    }

    /**
     * A pearl throw read as a player reads it before throwing: it flies from his eye along his look (ThrowableProjectile.tick: 1.5 a
     * tick, x0.99 and 0.03 down each tick), lands where its path first meets a block and puts him there for 5 HP of fall damage
     * (ThrownEnderpearl.onHit). Refused, with why, when it hits within 3 of his eye (it only moves him there, into the wall if it's one)
     * or falls out of the world, or when the landing kills him; else where it lands and what it costs, for his head to price. Live
     * World 21 12-14: six pearls at a tunnel behind the netherrack a block off, each landing him in the wall, 20 -> 5 HP and every pearl
     * for his eyes gone (stages 2368-2369).
     */
    static String pearl(ClaudeEntity g, String t) {
        ServerLevel level = (ServerLevel) g.level();
        Vec3 p = new Vec3(g.getX(), g.getEyeY() - 0.1, g.getZ()), v = g.getLookAngle().scale(1.5); // (the game's start and speed; its small random wobble left out)
        net.minecraft.world.phys.BlockHitResult hit = null;
        for (int i = 0; i < 200 && hit == null && p.y > level.getMinBuildHeight() - 64; i++) {
            var r = level.clip(new net.minecraft.world.level.ClipContext(p, p.add(v), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, g));
            if (r.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) hit = r; else { p = p.add(v); v = v.scale(0.99).add(0, -0.03, 0); }
        }
        float hp = com.claudemod.entity.nav.Leaps.health(g), hurt = g.getAbilities().invulnerable ? 0 : com.claudemod.entity.nav.Leaps.fallHurt(g, level, 5f);
        String cost = com.claudemod.entity.nav.Leaps.fmt(hurt) + " HP", where = " far off (it meets nothing in 10 s of flight)";
        List<String> no = new ArrayList<>();
        if (hit == null && p.y <= level.getMinBuildHeight() - 64) no.add("it would fall out of the world: the pearl gone and me nowhere");
        if (hit != null) {
            BlockPos b = hit.getBlockPos(), eye = BlockPos.containing(p.x, p.y + g.getEyeHeight(), p.z); String block = Knowledge.id(level.getBlockState(b).getBlock());
            boolean wall = level.getBlockState(eye).isSuffocating(level, eye); double near = hit.getLocation().distanceTo(g.getEyePosition());
            if (near < 3) no.add("the pearl would hit the " + block + " at " + Primitives.xyz(b) + ", " + Math.max(1, (int) Math.ceil(near)) + " block(s) off, and land me there" + (wall ? ", in the wall" : "") + ": the throw gets me nowhere, for a pearl and " + cost + " (a pearl lands where it first hits: it wants a clear line to where I'm going)");
            where = " at " + Primitives.xyz(BlockPos.containing(p)) + " (" + (int) p.distanceTo(g.position()) + " off, on the " + block + (wall ? ", in the wall there: suffocating till I'm out" : "") + ")";
        }
        if (hurt >= hp) no.add("a pearl's landing does " + cost + " and I'm at " + com.claudemod.entity.nav.Leaps.fmt(hp) + ": it would kill me");
        if (!no.isEmpty()) return refuse("pearl", "use_item " + t, String.join("; and ", no));
        int pearls = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.ENDER_PEARL)), eyes = g.inventory.count(x -> x.is(net.minecraft.world.item.Items.ENDER_EYE)), want = ClaudeLife.pearlsWanted(g);
        String said = ": it lands me" + where + ", its landing " + cost + " (" + com.claudemod.entity.nav.Leaps.fmt(hp) + " -> " + com.claudemod.entity.nav.Leaps.fmt(hp - hurt) + "), " + (pearls - 1) + " pearl(s) left" + (want > 0 ? ", pearls and eyes " + (pearls - 1 + eyes) + " of the " + want + " the trip needs" : "");
        ClaudeMod.LOGGER.info("[Claude hands] use_item {}{} (Hands.pearl)", t, said);
        return said;
    }

    /**
     * hold <item> [offhand] / hold nothing [offhand]: what a player has in a hand (the hotbar key; for the other hand a click in his
     * own inventory window). The main hand changes again with the next thing his hands do; the off hand keeps it while he works
     * (count = how many go there, 1 when none is given). Request bench 20, "breed our cows up to 20 and build them a pen": an animal
     * walks after the food in a player's hand, and no step of his put anything in a hand without clicking with it.
     */
    public static String hold(ClaudeEntity g, Skills.Step st) {
        String t = (" " + target(st) + " ").replaceAll(" (in )?(my |the |your )?off[ _-]?hand ", " offhand ");
        boolean off = t.contains(" offhand "); List<String> w = words(t.replace(" offhand ", " "));
        w.removeIf(x -> List.of("in", "hand", "main", "mainhand", "main_hand").contains(x));
        var slot = off ? net.minecraft.world.entity.EquipmentSlot.OFFHAND : net.minecraft.world.entity.EquipmentSlot.MAINHAND; String hand = off ? "off hand" : "hand";
        ItemStack cur = g.getItemBySlot(slot); Inventory inv = g.getInventory();
        if (w.isEmpty() || w.get(0).equals("nothing") || w.get(0).equals("none")) {
            if (cur.isEmpty()) return "nothing in my " + hand + " as it is"; // (never "done:" from here: a step that opens with it ends the plan it is a step of)
            String was = Knowledge.id(cur.getItem());
            if (off) { if (!g.inventory.hasRoomFor(cur)) return refuse("hold", "hold nothing offhand", "no room in my pack for the " + was + " (store or toss something first)");
                ItemStack back = cur.copy(); g.setItemSlot(slot, ItemStack.EMPTY); g.inventory.add(back); ClaudeLife.pin(g, slot, null); } // (the hand emptied first: a pickup's add tops up the off hand's own stack before the pack's, and the wheat put "away" into the hand being emptied was gone, stage 2076 with another slot selected)
            else { int free = -1; for (int i = 0; i < 9 && free < 0; i++) if (inv.items.get(i).isEmpty()) free = i;
                if (free >= 0) inv.selected = free; // (an empty slot of his hotbar picked)
                else { int to = inv.getFreeSlot(); if (to < 0) return refuse("hold", "hold nothing", "no empty slot in my pack to put the " + was + " in");
                    inv.items.set(to, cur); inv.items.set(inv.selected, ItemStack.EMPTY); } }
            ClaudeMod.LOGGER.info("[Claude hands] hold nothing{}: the {} into his pack (Hands.hold)", off ? " offhand" : "", was);
            return "the " + was + " put away, nothing in my " + hand + " now";
        }
        Item item = ClaudeLife.item(w.get(0));
        if (item == null) return refuse("hold", "hold " + w.get(0), "no item called '" + w.get(0) + "' in this game" + Knowledge.like(w.get(0)));
        String id = Knowledge.id(item);
        if (!off) {
            if (!g.hold(s -> s.is(item))) return refuse("hold", "hold " + id, "no " + id + " on me (get it first)");
            ClaudeMod.LOGGER.info("[Claude hands] hold {}: in his hand (Hands.hold)", id);
            return id + " in my hand now (the next thing my hands do changes it: \"hold " + id + " offhand\" keeps it in the other hand while I work)";
        }
        int n = Math.max(1, Math.min(st.count(), item.getDefaultMaxStackSize()));
        if (!cur.is(item) || cur.getCount() < n) {
            ItemStack from = g.inventory.find(s -> s.is(item));
            if (from.isEmpty()) return refuse("hold", "hold " + id + " offhand", cur.is(item) ? "no more " + id + " in my pack (" + cur.getCount() + " in my off hand)" : "no " + id + " on me (get it first)");
            if (!cur.isEmpty()) { if (!g.inventory.hasRoomFor(cur)) return refuse("hold", "hold " + id + " offhand", "no room in my pack for the " + Knowledge.id(cur.getItem()) + " in my off hand (store or toss something first)");
                g.setItemSlot(slot, ItemStack.EMPTY); g.inventory.add(cur.copy()); from = g.inventory.find(s -> s.is(item)); } // (what was there goes back first: one stack, its own name and enchantments kept)
            g.setItemSlot(slot, from.split(n));
        }
        ClaudeLife.pin(g, slot, BuiltInRegistries.ITEM.getKey(item).toString()); // (his shield habit leaves the slot alone while their choice is in it)
        int there = g.getItemBySlot(slot).getCount(); boolean shield = g.inventory.count(s -> s.is(net.minecraft.world.item.Items.SHIELD)) > 0;
        ClaudeMod.LOGGER.info("[Claude hands] hold {} offhand: {} in his off hand, {} left in his pack{} (Hands.hold)", id, there, g.inventory.count(s -> s.is(item)), shield ? ", his shield in his pack meanwhile" : "");
        return there + " " + id + " in my off hand now; it stays there while I work, till \"hold nothing offhand\"" + (shield ? " (my shield waits in my pack meanwhile)" : "");
    }

    /**
     * That block farther off than `seen` goes, the nearest first: as far as he sees, half a tick for it at most. to[0]: how far it got in that time, 0: all the way.
     * (rr-audit 12-23: the user poured water for him 27 under the roof he stood on, "No water in your sight within 24 blocks", "wym you cant see it?"; stage 3123)
     */
    private static List<BlockPos> far(ClaudeEntity g, ServerLevel level, java.util.function.Predicate<BlockState> b, int[] to) {
        record Part(net.minecraft.world.level.chunk.LevelChunkSection cells, BlockPos at, double off) { }
        long t = System.nanoTime(); List<Vec3> eyes = Perception.eyes(g); Vec3 eye = eyes.get(0); BlockPos me = g.blockPosition(); List<Part> parts = new ArrayList<>(); List<BlockPos> out = new ArrayList<>(); double best = Double.MAX_VALUE;
        net.minecraft.world.level.ChunkPos.rangeClosed(g.chunkPosition(), Math.min(Perception.RENDER / 16, level.getServer().getPlayerList().getViewDistance())).forEach(q -> { var c = level.getChunkSource().getChunkNow(q.x, q.z); if (c == null) return;
            for (int n = 0; n < c.getSectionsCount(); n++) { var s = c.getSection(n); if (s.hasOnlyAir() || !s.maybeHas(b)) continue; BlockPos o = q.getBlockAt(0, c.getSectionYFromSectionIndex(n) << 4, 0); parts.add(new Part(s, o, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(o, o.offset(15, 15, 15)).distanceToSqr(eye))); } });
        parts.sort(Comparator.comparingDouble(Part::off));
        for (Part s : parts) { if (s.off > best || to[0] > 0) break;
            for (int n = 0; n < 4096; n++) { if (!b.test(s.cells.getBlockState(n & 15, n >> 8, n >> 4 & 15))) continue; BlockPos q = s.at.offset(n & 15, n >> 8, n >> 4 & 15);
                if (System.nanoTime() - t > 25_000_000) { to[0] = Math.max(1, (int) Math.sqrt(s.off)); break; }
                if (Perception.sees(level, eye, q) || q.getY() < me.getY() && q.distManhattan(me.atY(q.getY())) <= 12 && eyes.stream().skip(1).anyMatch(e -> Perception.sees(level, e, q))) { out.add(q); best = Math.min(best, Vec3.atCenterOf(q).distanceToSqr(eye)); } } }
        out.sort(Comparator.comparingDouble(q -> q.distSqr(me))); ClaudeMod.LOGGER.info("[Claude hands] far: {} in sight, {} part(s) of the land have it, {} ms{} (Hands.far)", out.size(), parts.size(), (System.nanoTime() - t) / 1000000, to[0] > 0 ? ", cut off at " + to[0] : "");
        return out.size() > 5 ? new ArrayList<>(out.subList(0, 5)) : out;
    }

    /** find <thing>: where the block is in his sight, the mob he knows of, the item on him or lying about, as far as he sees. */
    public static String find(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        ServerLevel level = (ServerLevel) g.level(); List<String> w = words(target(st));
        if (w.isEmpty()) return refuse("find", "find", "find takes a block's, mob's or item's name");
        String name = w.get(0); var b = Knowledge.blocks(name); var et = Knowledge.entities(name); var it = Knowledge.items(name); // (a general word, "bed", "wool", is everything the game lists under it)
        if (b == null && et == null && it == null) return refuse("find", "find " + name, "nothing called that in this game" + Knowledge.like(name));
        var k = name.contains(":") ? null : Knowledge.kind(name); var like = b == null || k == null ? null : k.and(BlockState::hasBlockEntity).and(b.negate()); // (a chest is every mod's chest, a barrel every barrel; what the land is made of goes by its own name. 12-25: a wall of copper chests before him wasn't in the list)
        List<String> parts = new ArrayList<>(); int[] to = {0};
        for (int pass = 0; pass < 2 && parts.isEmpty(); pass++) { // (none he knows of: a look round, as a player turns his head, and then the answer; "find villager -> none in sight within 24" twice with it 4 blocks behind him, bench 15 by chat 03:25 12-12)
        if (pass == 0 && et != null) Perception.lookAll(g); /* (creatures move, and who sits on one shows only to who looks) */ if (pass == 1) { Perception.lookAll(g); ClaudeMod.LOGGER.info("[Claude hands] find {}: none he knows of as he stands, a look round first (Hands.find)", name); }
        if (b != null) { List<BlockPos> ps = seen(g, level, b.and(x -> !secondHalf(x)), 24, 999); if (ps.isEmpty()) ps = seen(g, level, b, 24, 999); List<BlockPos> also = like == null ? List.of() : seen(g, level, like, 24, 999); int more = Math.max(0, ps.size() - 5) + Math.max(0, also.size() - 5);
            ps = new ArrayList<>(ps.subList(0, Math.min(5, ps.size()))); ps.addAll(also.subList(0, Math.min(5, also.size()))); if (ps.isEmpty() && pass == 1) ps = far(g, level, like == null ? b : b.or(like), to); // (a bed or a door is one thing, by its first half; the other when only that shows)
            if (!ps.isEmpty()) { ps.forEach(q -> com.claudemod.body.Body.saw(g, q)); StringBuilder sb = new StringBuilder(); for (int i = 0; i < ps.size(); i++) sb.append(i > 0 && level.getBlockState(ps.get(i)).is(level.getBlockState(ps.get(i - 1)).getBlock()) ? ", " : (i > 0 ? "; " : "") + Knowledge.id(level.getBlockState(ps.get(i)).getBlock()) + " in sight at ").append(Primitives.xyz(ps.get(i))).append(" (").append((int) Math.sqrt(ps.get(i).distSqr(g.blockPosition()))).append(" off)").append(stateOf(level.getBlockState(ps.get(i)))).append(com.claudemod.entity.life.ChestLedger.inside(g, level, ps.get(i))); parts.add(sb + (more > 0 ? ", and " + more + " more in sight" : "") + Shown.of(g, level, ps.get(0))); } } // (what the nearest one shows, as he looks for it)
        if (et != null) { List<Entity> es = Perception.known(g, Entity.class, e -> et.test(e.getType()) && !Perception.unseen(g, e)); // (one he only heard isn't about: Perception.sensed says where from; stage 3140)
            if (!es.isEmpty()) { StringBuilder sb = new StringBuilder(es.size() + " " + name + " about, at "); for (int i = 0; i < Math.min(5, es.size()); i++) { var at = Perception.believedAt(g, es.get(i)); if (at == null) at = es.get(i).position(); sb.append(i > 0 ? ", " : "").append(Primitives.xyz(BlockPos.containing(at))).append(" (").append(kind(es.get(i)).isEmpty() ? "" : kind(es.get(i)).trim() + ", ").append(es.get(i).isVehicle() && Perception.seesNow(g, es.get(i)) ? es.get(i).getFirstPassenger().getName().getString() + " on it, " : "").append((int) Math.sqrt(g.distanceToSqr(at))).append(" off)"); } parts.add(sb.toString()); } }
        if (it != null) { int on = g.inventory.count(it); if (on > 0) parts.add(on + " " + name + " on me");
            List<net.minecraft.world.entity.item.ItemEntity> lying = Perception.known(g, net.minecraft.world.entity.item.ItemEntity.class, e -> it.test(e.getItem()));
            if (!lying.isEmpty()) parts.add(Knowledge.id(lying.get(0).getItem().getItem()) + " lying at " + Primitives.xyz(lying.get(0).blockPosition()));
            String shown = Shown.by(g, level, it); if (!shown.isEmpty()) parts.add(shown); }
        }
        String last = name.substring(name.lastIndexOf('_') + 1); // (the general word its name ends in: another colour of bed is still a bed; rr-audit 18:19:45 12-21 "find white_bed: none in sight" by a magenta one; stage 2874)
        for (var kin : java.util.Arrays.asList(last.equals(name) ? null : Knowledge.blocks(last), Knowledge.kind(last))) if (kin != null && b != null && parts.isEmpty()) { List<BlockPos> ps = seen(g, level, kin.and(x -> !secondHalf(x)), 24, 4); List<String> of = new ArrayList<>(); for (BlockPos p : ps) of.add(Knowledge.id(level.getBlockState(p).getBlock()) + " at " + Primitives.xyz(p) + " (" + (int) Math.sqrt(p.distSqr(g.blockPosition())) + " off)");
            if (!of.isEmpty()) parts.add("no " + name + " in sight, but others of its kind: " + String.join("; ", of)); }
        if (parts.isEmpty()) return refuse("find", "find " + name, "none in sight" + (to[0] > 0 ? " within " + to[0] : "") + " (look_up " + name + " says what it's made from or what drops it; else explore)");
        ClaudeMod.LOGGER.info("[Claude hands] find {}: {} (Hands.find)", name, parts);
        return String.join("; ", parts);
    }

    /** The second half of a thing two cells long (a bed's foot, a door's or a tall plant's top): one thing with its first. */
    public static boolean secondHalf(BlockState s) { var H = net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF; var P = net.minecraft.world.level.block.BedBlock.PART;
        return s.hasProperty(P) && s.getValue(P) == net.minecraft.world.level.block.state.properties.BedPart.FOOT || s.hasProperty(H) && s.getValue(H) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER; }

    /** A seen block's state as the game writes it (" [extended=true,facing=east]"): what a player reads off a piston, a lamp, a door by looking; that there's no water in it he needn't be told. Empty: it has none. */
    static String stateOf(net.minecraft.world.level.block.state.BlockState s) {
        String t = net.minecraft.commands.arguments.blocks.BlockStateParser.serialize(s); int i = t.indexOf('[');
        t = i < 0 ? "" : t.substring(i).replaceFirst(",?waterlogged=false", "").replace("[,", "["); return t.length() < 3 ? "" : " " + t;
    }

    /** look_up <thing>: what the game's own data says of it (Knowledge.card). */
    public static String lookUp(ClaudeEntity g, Skills.Step st) {
        if (PlaceCard.asksHere(asked(target(st)))) return PlaceCard.here(g, (ServerLevel) g.level());
        { String r = Knowledge.recipes((ServerLevel) g.level(), asked(target(st))); if (r != null) { r += com.claudemod.mind.Mind.of(g).near(asked(target(st)), Knowledge::near); ClaudeMod.LOGGER.info("[Claude hands] look_up {}: {} (Hands.lookUp)", target(st), r); return r; } }
        List<String> w = words(target(st));
        if (w.isEmpty()) return refuse("lookUp", "look_up", "look_up takes the name of an item, a block, a mob, a structure or a biome, or \"this place\"");
        String name = String.join("_", w), card = Knowledge.card((ServerLevel) g.level(), name, !com.claudemod.mind.Mind.of(g).ownPrices()); // ("nether portal": the thing of that name)
        { String adv = Knowledge.advancement(g, asked(target(st))); if (adv != null) card = card == null ? adv : card + " " + adv; } // (what a player reads on the advancements screen)
        { var all = Knowledge.itemsNamed(name); if (card != null && all.size() > 1) card += " Others go by that name too: " + String.join(", ", all.stream().skip(1).map(Knowledge::id).toList()) + "."; }
        if (card == null && w.size() > 1) { name = w.get(0); card = Knowledge.card((ServerLevel) g.level(), name, !com.claudemod.mind.Mind.of(g).ownPrices()); // (no thing of the whole name: the game's text with those words, and the first word's thing if there is one)
            String said = (Knowledge.having(w) + " " + Lore.search(w) + " " + Knowledge.modsWith(w)).trim(); if (!said.isEmpty()) { card = said + (card == null ? "" : " Of \"" + name + "\" alone: " + card); name = String.join(" ", w); } }
        { String its = ClientEcho.mod(g, String.join("_", w)); if (its != null) card = card == null ? its : card + " " + its; } // (a mod by its name: what its keys and value boxes do)
        { java.util.Set<String> ids = new java.util.HashSet<>(); String whole = String.join("_", w); var pi = Knowledge.item(whole); var pm = Knowledge.entity(whole); if (pi != null) ids.add(BuiltInRegistries.ITEM.getKey(pi).toString()); if (pm != null) ids.add(BuiltInRegistries.ENTITY_TYPE.getKey(pm).toString());
          String page = Pages.on(g, w, ids); if (!page.isEmpty()) card = card == null ? page.trim() : card + page; } // (a mod's guide book and the pack's quest book, as pages: stage 2888)
        String own = Modpack.on((ServerLevel) g.level(), String.join("_", w)); if (card == null && !own.isEmpty()) card = "";
        if (card == null && w.size() == 1) { String all = Knowledge.having(w); if (!all.isEmpty()) card = "Nothing is called just that. " + all; }
        if (card == null) return refuse("lookUp", "look_up " + name, "nothing called that in this game" + Knowledge.like(w.get(0)) + (w.size() > 1 ? "" : (". " + Knowledge.modsWith(w)).replaceAll("^\\. $", "")));
        { var mt = Knowledge.entity(name); if (mt != null) { String exp = com.claudemod.entity.life.Bestiary.line(g, mt); if (!exp.isEmpty()) card += " " + exp + "."; } }
        card += com.claudemod.mind.Mind.of(g).traded(Knowledge.item(name), card.contains(Knowledge.LISTS));
        { var it = Knowledge.item(name); if (it != null) { String r = com.claudemod.entity.life.Refusals.line(g, it); if (!r.isEmpty()) card += " " + r; } } // (an item: what the game said when he used it here, a pack's lock among them) // (a mob: what it has done to him, from his own record across worlds)
        { var it = Knowledge.item(name); if (it != null) card += com.claudemod.body.Body.under(g, it, card); }
        card += com.claudemod.mind.Mind.of(g).near(name, Knowledge::near);
        card = (card + ClientEcho.offer(g, name) + com.claudemod.entity.life.ChestLedger.holds(g, name) + own).trim(); // (the pack's own lines last: they're lines)
        ClaudeMod.LOGGER.info("[Claude hands] look_up {}: {} (Hands.lookUp)", name, card);
        return card;
    }

    // ------------------------------------------------------------------ the window a click opened

    static String menuName(AbstractContainerMenu menu) { try { var k = BuiltInRegistries.MENU.getKey(menu.getType()); return k == null ? "window" : Knowledge.id(k); } catch (UnsupportedOperationException e) { return "window"; } }
    /** A stack's enchantments by name and level, on it or stored in it (a book's), as a player reads them off it: " (enchanted: sharpness 5, unbreaking 3)"; "" with none. */
    static String enchants(ItemStack in) {
        List<String> out = new ArrayList<>();
        for (var kind : List.of(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS)) { var e = in.get(kind); if (e == null) continue;
            for (var en : e.entrySet()) out.add(en.getKey().unwrapKey().map(k -> k.location().getPath()).orElse("an enchantment") + " " + en.getIntValue()); }
        return out.isEmpty() ? "" : " (enchanted: " + String.join(", ", out) + ")";
    }
    static String stack(ItemStack in) { var pc = in.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS); String holds = pc == null ? "" : " (" + pc.potion().flatMap(p -> p.unwrapKey()).map(k -> k.location().getPath()).orElse("nothing brewed") + ")"; // (a water bottle and an awkward potion are both "potion" by item: a player reads which off its name)
        return in.getCount() + " " + Knowledge.id(in.getItem()) + holds + enchants(in) + (in.isDamaged() ? " (" + (in.getMaxDamage() - in.getDamageValue()) + " uses left)" : ""); }

    /** The window he has open, as a player reads it: each of its slots, its trades or buttons, and the gui steps that work it. "" when none is open. */
    /** The window's own slots by the kind its code gives each (its slot classes' names: a mod's burn, lock or output slot), in runs; nothing when they are all one kind. What each slot is for, where the window's text says nothing of it (a transmutation table, "all 27 empty"). */
    static String kinds(ClaudeEntity g, AbstractContainerMenu menu) {
        List<String> runs = new ArrayList<>(); java.util.Set<String> seen = new java.util.HashSet<>(); String cur = null; int from = -1, last = -1;
        for (int i = 0; i <= menu.slots.size(); i++) {
            String k = null; if (i < menu.slots.size()) { Slot sl = menu.getSlot(i); if (sl.container == g.getInventory()) continue; Class<?> c = sl.getClass(); while (c.getSimpleName().isEmpty()) c = c.getSuperclass();
                k = c.getSimpleName().replaceAll("^Slot|Slot$", "").replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(); if (k.isEmpty()) k = "plain"; seen.add(k); }
            if (k != null && k.equals(cur) && i == last + 1) { last = i; continue; }
            if (cur != null) runs.add((from == last ? "" + from : from + "-" + last) + " " + cur);
            cur = k; from = i; last = i; }
        return seen.size() < 2 ? "" : ". Its slots by kind (the window's own code): " + String.join(", ", runs);
    }

    public static String describe(ClaudeEntity g) {
        AbstractContainerMenu menu = g.containerMenu; if (menu == g.inventoryMenu) return "";
        List<String> all = new ArrayList<>(), full = new ArrayList<>(); int own0 = -1, own1 = -1, n = 0;
        for (int i = 0; i < menu.slots.size(); i++) { Slot sl = menu.getSlot(i);
            if (sl.container == g.getInventory()) { if (own0 < 0) own0 = i; own1 = i; continue; }
            n++; ItemStack in = sl.getItem(); all.add(i + ": " + (in.isEmpty() ? "empty" : stack(in))); if (!in.isEmpty()) full.add(i + ": " + stack(in)); }
        StringBuilder sb = new StringBuilder("WINDOW OPEN (" + menuName(menu) + "), its slots: ");
        sb.append(n <= 12 ? String.join(" | ", all) : full.isEmpty() ? "all " + n + " empty" : String.join(" | ", full) + " (the other " + (n - full.size()) + " of " + n + " empty)");
        if (own0 >= 0) sb.append("; your own pack is slots ").append(own0).append("-").append(own1);
        sb.append(kinds(g, menu)).append(ClientEcho.line(g, menu));
        if (menu instanceof net.minecraft.world.inventory.MerchantMenu mm) { int i = 1;
            for (var v : g.level().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, g.getBoundingBox().inflate(8), v -> v.getTradingPlayer() == g)) sb.append(". It is a ").append(BuiltInRegistries.VILLAGER_PROFESSION.getKey(v.getVillagerData().getProfession()).getPath()).append(": it has its job"); // (the trades alone didn't say so: with a librarian's two offers open he planned "get the villager out to the lectern so it can claim it", bench 15 by chat 02:34 12-12)
            sb.append(". TRADES: ");
            for (var o : mm.getOffers()) sb.append(i > 1 ? "; " : "").append(i++).append(") ").append(stack(o.getCostA())).append(o.getCostB().isEmpty() ? "" : " + " + stack(o.getCostB())).append(" -> ").append(stack(o.getResult())).append(o.isOutOfStock() ? " (sold out)" : "");
            if (g.level().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, g.getBoundingBox().inflate(8), v -> v.getTradingPlayer() == g && v.getVillagerXp() == 0 && v.getVillagerData().getLevel() == 1).size() == 1) sb.append(". Nobody has traded with it yet, so these offers are not fixed: it draws them anew each time it loses its job block and takes one again. A trade with it locks the offers it has now for good, so trade only once it offers what you are after"); } // (what a player reads off a fresh villager's empty bar)
        if (menu instanceof net.minecraft.world.inventory.EnchantmentMenu em) for (int i = 0; i < 3; i++) if (em.costs[i] > 0) sb.append(". button ").append(i).append(": needs level ").append(em.costs[i]).append(", costs ").append(i + 1).append(" level(s) and ").append(i + 1).append(" lapis (slot 1)");
        if (menu instanceof net.minecraft.world.inventory.StonecutterMenu sm) for (int i = 0; i < Math.min(sm.getNumRecipes(), 24); i++) sb.append(i == 0 ? ". CUTS: " : ", ").append("button ").append(i).append(" -> ").append(stack(sm.getRecipes().get(i).value().getResultItem(g.level().registryAccess())));
        if (menu instanceof net.minecraft.world.inventory.AnvilMenu am && am.getCost() > 0) sb.append(". costs ").append(am.getCost()).append(" level(s)");
        if (menu instanceof net.minecraft.world.inventory.BrewingStandMenu bm) sb.append(". fuel: ").append(bm.getFuel()).append(" brew(s) left in the stand (blaze powder put in slot 4 is used up into this), brewing: ").append(bm.getBrewingTicks() > 0 ? (bm.getBrewingTicks() + 19) / 20 + " s to go (it does every bottle that is in 0-2 when it ends, so a bottle put in an empty slot before then is brewed with the rest; the bottles stay in till it's done)" : "not running (it starts by itself the moment there are bottles in 0-2, an ingredient that works on them in 3, and fuel; the one ingredient does all the bottles in 0-2)"); // (bench 6: the powder gone from slot 4 read as "no fuel", the bottles pulled before the brew)
        else if (menu instanceof net.minecraft.world.inventory.AbstractFurnaceMenu fm) sb.append(fm.isLit() ? ". fire lit" : ". no fire").append(", the item in it ").append(Math.round(fm.getBurnProgress() * 100)).append("% done");
        else sb.append(gauges(menu));
        if (com.claudemod.mind.Mind.on(g)) return sb.append(". You have ").append(g.experienceLevel).append(" level(s). Work it with `take` from window, `put` to window or slot N, and `use` on \"button N\"").append(menu instanceof net.minecraft.world.inventory.MerchantMenu ? ", \"trade N\"" : "").append(menu instanceof net.minecraft.world.inventory.AnvilMenu ? ", \"name TEXT\"" : "").append(" or \"close\".").toString().replace("gui send <message> <values in order>", "`use` on \"send MESSAGE VALUES\", the values in order");
        sb.append(". You have ").append(g.experienceLevel).append(" level(s). Work it with gui: take <slot or item>, put <item> [slot] (a slot can be a run: 0-2; no slot: the window sends it where it goes), button <n>").append(menu instanceof net.minecraft.world.inventory.MerchantMenu ? ", trade <n>" : "").append(menu instanceof net.minecraft.world.inventory.AnvilMenu ? ", name <text>" : "").append(", close.");
        return sb.toString();
    }

    /** Any other window's numbers (what its bars and arrows are drawn from: a mod machine's progress, energy, heat), as the game holds them. */
    static String gauges(AbstractContainerMenu menu) {
        try { var f = AbstractContainerMenu.class.getDeclaredField("dataSlots"); f.setAccessible(true); List<String> v = new ArrayList<>(); boolean any = false;
            for (Object d : (List<?>) f.get(menu)) { int x = ((net.minecraft.world.inventory.DataSlot) d).get(); v.add("" + x); any |= x != 0; }
            return any && v.size() <= 16 ? ". its gauges (the numbers its bars and arrows show, in the window's own order): " + String.join(", ", v) : "";
        } catch (ReflectiveOperationException | RuntimeException e) { return ""; }
    }

    /** What's on him, by item (for what a click took or gave). */
    public static Map<Item, Integer> counts(ClaudeEntity g) { Map<Item, Integer> m = new HashMap<>(); for (ItemStack it : g.getInventory().items) if (!it.isEmpty()) m.merge(it.getItem(), it.getCount(), Integer::sum); for (ItemStack it : g.getInventory().offhand) if (!it.isEmpty()) m.merge(it.getItem(), it.getCount(), Integer::sum); return m; }
    public static String delta(Map<Item, Integer> before, ClaudeEntity g) {
        Map<Item, Integer> now = counts(g); java.util.Set<Item> all = new java.util.LinkedHashSet<>(before.keySet()); all.addAll(now.keySet()); StringBuilder sb = new StringBuilder();
        for (Item i : all) { int d = now.getOrDefault(i, 0) - before.getOrDefault(i, 0); if (d != 0) sb.append(sb.length() == 0 ? "" : ", ").append(d > 0 ? "+" : "").append(d).append(' ').append(Knowledge.id(i)); }
        return sb.length() == 0 ? "" : " (my pack: " + sb + ")";
    }
    /** How a block changed under a click: another block, or its properties (a lever's powered false -> true). */
    public static String change(BlockState before, BlockState after) {
        if (before == null || before == after) return "";
        if (before.getBlock() != after.getBlock()) return ": it's " + (after.isAir() ? "gone" : Knowledge.id(after.getBlock())) + " now";
        StringBuilder sb = new StringBuilder();
        for (var p : before.getProperties()) if (!before.getValue(p).equals(after.getValue(p))) sb.append(sb.length() == 0 ? "" : ", ").append(p.getName()).append(' ').append(before.getValue(p)).append(" -> ").append(after.getValue(p));
        return sb.length() == 0 ? "" : ": " + sb;
    }

    /** A plain click is an empty hand's (what's held would be placed, poured or lit on a block that takes no click): a free hotbar slot picked, else the held stack moved to a free pack slot. */
    public static boolean emptyHand(ClaudeEntity g) {
        Inventory inv = g.getInventory(); if (inv.getSelected().isEmpty()) return true;
        for (int i = 0; i < 9; i++) if (inv.items.get(i).isEmpty()) { inv.selected = i; return true; }
        for (int i = 9; i < inv.items.size(); i++) if (inv.items.get(i).isEmpty()) { inv.items.set(i, inv.items.get(inv.selected)); inv.items.set(inv.selected, ItemStack.EMPTY); return true; }
        return false;
    }

    /** What's on his cursor goes into his own slots (stacks of it first, then a free one); no room: dropped at his feet, as closing a window does. */
    static void stow(ClaudeEntity g, AbstractContainerMenu menu) {
        for (int pass = 0; pass < 2 && !menu.getCarried().isEmpty(); pass++)
            for (int i = 0; i < menu.slots.size() && !menu.getCarried().isEmpty(); i++) { Slot sl = menu.getSlot(i); ItemStack in = sl.getItem();
                if (sl.container != g.getInventory() || !sl.mayPlace(menu.getCarried())) continue;
                if (pass == 0 ? !in.isEmpty() && ItemStack.isSameItemSameComponents(in, menu.getCarried()) && in.getCount() < in.getMaxStackSize() : in.isEmpty()) menu.clicked(i, 0, ClickType.PICKUP, g); }
        if (!menu.getCarried().isEmpty()) { g.drop(menu.getCarried(), false); menu.setCarried(ItemStack.EMPTY); }
    }

    static String take(ClaudeEntity g, AbstractContainerMenu menu, int idx, int n) {
        if (idx < 0 || idx >= menu.slots.size()) return "failed: no slot " + idx + " in this window (it has 0-" + (menu.slots.size() - 1) + ")";
        Slot sl = menu.getSlot(idx); ItemStack in = sl.getItem();
        if (in.isEmpty()) return "failed: slot " + idx + " is empty";
        if (!sl.mayPickup(g)) return "failed: slot " + idx + " can't be taken from right now (its cost isn't met)";
        String nm = Knowledge.id(in.getItem()); int had = in.getCount(); Item item = in.getItem();
        if (!sl.mayPlace(in)) { // a result slot (a craft, a cut, a smelt, a trade): a click takes what it made; 64 asked is the shift-click, all it can make
            if (n >= 64) menu.clicked(idx, 0, ClickType.QUICK_MOVE, g);
            else for (int k = 0, got = 0; got < n && k < 64 && sl.getItem().is(item) && sl.mayPickup(g); k++) { got += sl.getItem().getCount(); menu.clicked(idx, 0, ClickType.PICKUP, g); stow(g, menu); }
        } else if (n >= had) { // all of it: the shift-click; a mod's window may have none of its own, and nothing moves: then a plain click, as a player does next (2911)
            menu.clicked(idx, 0, ClickType.QUICK_MOVE, g); boolean theirs = sl.container != g.getInventory(), room = g.getInventory().getFreeSlot() >= 0 || g.getInventory().getSlotWithRemainingSpace(sl.getItem()) >= 0;
            if (theirs && room && sl.getItem().is(item) && sl.getItem().getCount() >= had) { menu.clicked(idx, 0, ClickType.PICKUP, g); stow(g, menu); }
            if (theirs && sl.getItem().is(item) && sl.getItem().getCount() >= had) return "failed: " + nm + " stayed in slot " + idx + (room ? ": a click doesn't move it" : ": my pack is full");
        }
        else { menu.clicked(idx, 0, ClickType.PICKUP, g); for (int i = 0; i < had - n; i++) menu.clicked(idx, 1, ClickType.PICKUP, g); } // some of it: picked up, the rest put back one by one
        stow(g, menu);
        if (!sl.mayPlace(in) && sl.getItem().is(item) && sl.mayPickup(g)) return "took " + nm + " from slot " + idx + "; it still shows " + stack(sl.getItem()) + ": a slot nothing goes into that still shows a thing after a take gives more (a list's entry gives as many as it can each step): set the take's count to all you want, in one step, never one step per item"; // (request 114 by chat, 12-12: the table's iron taken one step at a time, the 150 s gone)
        return "took " + nm + " from slot " + idx;
    }

    static String put(ClaudeEntity g, AbstractContainerMenu menu, Item item, int idx, int n) {
        if (idx < 0 || idx >= menu.slots.size()) return "failed: no slot " + idx + " in this window (it has 0-" + (menu.slots.size() - 1) + ")";
        Slot to = menu.getSlot(idx);
        if (to.container == g.getInventory()) return "failed: slot " + idx + " is my own pack; the window's own slots are the ones to put things in";
        int left = n, moved = 0, used = 0;
        for (int guard = 0; guard < 6 && left > 0; guard++) {
            int src = -1; for (int i = 0; i < menu.slots.size(); i++) { Slot sl = menu.getSlot(i); if (sl.container == g.getInventory() && sl.getItem().is(item) && sl.mayPickup(g)) { src = i; break; } }
            if (src < 0) break;
            ItemStack probe = menu.getSlot(src).getItem(); int k = probe.getCount();
            String was = stack(to.getItem()); boolean takes = to.mayPlace(probe); // (a slot that takes nothing may still act on the click: a mod's slot that only marks a thing is set by it, so the click is made and its effect read)
            if (!takes && moved > 0) return "put " + moved + " " + Knowledge.id(item) + " in slot " + idx;
            int before = to.getItem().is(item) ? to.getItem().getCount() : 0, mine0 = g.inventory.count(x -> x.is(item));
            menu.clicked(src, 0, ClickType.PICKUP, g); // the stack on his cursor
            if (left >= k) menu.clicked(idx, 0, ClickType.PICKUP, g); else for (int j = 0; j < left; j++) menu.clicked(idx, 1, ClickType.PICKUP, g); // all of it, or one at a time
            if (!menu.getCarried().isEmpty()) menu.clicked(src, 0, ClickType.PICKUP, g); // the rest back where it was
            stow(g, menu);
            int went = (to.getItem().is(item) ? to.getItem().getCount() : 0) - before, gone = mine0 - g.inventory.count(x -> x.is(item));
            if (takes && went <= 0 && gone > 0 && !to.getItem().is(item)) { went = gone; used += gone; } // (gone from his pack, not in the slot: the slot used it up, as a burn slot does)
            if (!takes) return !stack(to.getItem()).equals(was) ? "clicked slot " + idx + " with " + Knowledge.id(item) + ": it shows " + stack(to.getItem()) + " now" : "failed: slot " + idx + " doesn't take " + Knowledge.id(item) + takers(g, menu, probe);
            if (went <= 0) break;
            left -= went; moved += went;
        }
        if (moved == 0) return "failed: couldn't put " + Knowledge.id(item) + " in slot " + idx + " (" + (g.inventory.count(x -> x.is(item)) == 0 ? "none in my pack" : "the slot is full or holds something else") + ")";
        return "put " + moved + " " + Knowledge.id(item) + " in slot " + idx + (used > 0 ? ": the slot used " + (used == moved ? "it" : used) + " up (gone from it, as that slot does)" : "");
    }

    /** The window's slots that take a thing, for a put that named one that doesn't. */
    private static String takers(ClaudeEntity g, AbstractContainerMenu menu, ItemStack probe) {
        List<String> ok = new ArrayList<>(); for (int i = 0; i < menu.slots.size() && ok.size() < 12; i++) { Slot sl = menu.getSlot(i); if (sl.container != g.getInventory() && sl.mayPlace(probe)) ok.add(String.valueOf(i)); }
        return ok.isEmpty() ? " (no slot of this window does)" : " (the slots of this window that do: " + String.join(", ", ok) + "; \"gui put " + Knowledge.id(probe.getItem()) + "\" with no slot lets the window place it)";
    }
    /** gui put <item>, no slot named: a shift-click, so the window itself sends the thing where it goes (an ore to a machine's input, coal to its fuel), as it does for a player; less than a whole stack goes to the first slot that takes it. */
    static String putAny(ClaudeEntity g, AbstractContainerMenu menu, Item item, int n) {
        int left = n, moved = 0; List<String> where = new ArrayList<>();
        for (int guard = 0; guard < 6 && left > 0; guard++) {
            int src = -1; for (int i = 0; i < menu.slots.size(); i++) { Slot sl = menu.getSlot(i); if (sl.container == g.getInventory() && sl.getItem().is(item) && sl.mayPickup(g)) { src = i; break; } }
            if (src < 0) break;
            ItemStack probe = menu.getSlot(src).getItem(); int k = probe.getCount(), mine = g.inventory.count(x -> x.is(item));
            if (left < k) { // part of a stack: the first of the window's slots that takes it
                for (int i = 0; i < menu.slots.size(); i++) { Slot sl = menu.getSlot(i); if (sl.container == g.getInventory() || !sl.mayPlace(probe) || sl.hasItem() && !sl.getItem().is(item)) continue;
                    String r = put(g, menu, item, i, left); if (r.startsWith("put ")) { where.add(String.valueOf(i)); moved += mine - g.inventory.count(x -> x.is(item)); left = 0; break; } }
                break;
            }
            List<String> was = new ArrayList<>(); for (Slot sl : menu.slots) was.add(sl.container == g.getInventory() ? "" : stack(sl.getItem()));
            menu.clicked(src, 0, ClickType.QUICK_MOVE, g); stow(g, menu);
            int went = mine - g.inventory.count(x -> x.is(item)); if (went <= 0) break;
            for (int i = 0; i < menu.slots.size(); i++) if (menu.getSlot(i).container != g.getInventory() && !stack(menu.getSlot(i).getItem()).equals(was.get(i)) && !where.contains(String.valueOf(i))) where.add(String.valueOf(i));
            left -= went; moved += went;
        }
        if (moved == 0) return "failed: " + (g.inventory.count(x -> x.is(item)) == 0 ? "no " + Knowledge.id(item) + " in my pack" : "this window takes no " + Knowledge.id(item) + " by a shift-click" + takers(g, menu, new ItemStack(item)));
        return "put " + moved + " " + Knowledge.id(item) + " in by a shift-click: the window sent it to slot " + String.join(", ", where);
    }

    public static String trade(ClaudeEntity g, AbstractContainerMenu menu, int n, int times) {
        if (!(menu instanceof net.minecraft.world.inventory.MerchantMenu mm)) return "failed: this window has no trades";
        var offers = mm.getOffers(); int i = n - 1;
        if (i < 0 || i >= offers.size()) return "failed: no trade " + n + " (it has 1-" + offers.size() + ")";
        var o = offers.get(i); String cost = stack(o.getCostA()) + (o.getCostB().isEmpty() ? "" : " + " + stack(o.getCostB()));
        if (o.isOutOfStock()) return "failed: trade " + n + " is sold out for now (it restocks when the villager works)";
        int made = 0;
        for (int k = 0; k < times; k++) {
            mm.setSelectionHint(i); mm.tryMoveItems(i); // (what a player's click on the trade does: his payment into its slots)
            if (mm.getSlot(2).getItem().isEmpty()) break;
            mm.clicked(2, 0, ClickType.PICKUP, g); stow(g, mm); made++;
        }
        for (int k = 0; k < 2; k++) if (!mm.getSlot(k).getItem().isEmpty()) mm.clicked(k, 0, ClickType.QUICK_MOVE, g); // (payment left in its slots comes back to his pack: his pack's count stays true while the window is open)
        if (made == 0) return "failed: can't pay for trade " + n + " (" + cost + ")";
        return "made trade " + n + " (" + cost + " -> " + stack(o.getResult()) + ") " + made + " time(s)";
    }

    /** gui <take slot | put item slot | button n | trade n | name text | close>: the window he has open, worked with a player's own clicks; count is how many (items, or trades; 64 = all of it). */
    public static String gui(ClaudeEntity g, ServerPlayer player, Skills.Step st) {
        AbstractContainerMenu menu = g.containerMenu; String t = target(st); String[] w = t.split("[ ,]+"); String what = "gui " + t;
        if (menu == g.inventoryMenu && w[0].equals("close")) return "no window was open: nothing to close"; // (as asked, no failure: in a loop a click that opened nothing went on to its close and the "failed" ended the loop)
        if (menu == g.inventoryMenu && w[0].equals("send")) { Map<Item, Integer> had = counts(g); String did = ClientEcho.send(g, null, st); return did.startsWith("failed: ") ? refuse("gui", what, did.substring(8)) : did + delta(had, g); } // (a key, the wheel, a value box: a client sends those with no window)
        if (menu == g.inventoryMenu) return refuse("gui", what, "no window is open (use_on the block or use_entity the villager first: that opens it)");
        if (w[0].equals("take") || w[0].equals("put")) { // the slot said his way ("put potion slot 1", "take slots 0-2"), and a run of slots: one step each, in order (bench 6, 23:09 12-11: both refused, two plan rounds gone, the brew ran with one bottle in)
            w = t.replaceAll("\\b(slots?|in|into|from)\\b", " ").trim().split("[ ,]+"); int si = w[0].equals("take") ? 1 : 2;
            java.util.regex.Matcher run = w.length > si ? java.util.regex.Pattern.compile("(\\d+)(?:-|\\.\\.)(\\d+)").matcher(w[si]) : null;
            if (run != null && run.matches()) { int lo = Integer.parseInt(run.group(1)), hi = Integer.parseInt(run.group(2));
                if (hi < lo || hi >= menu.slots.size()) return refuse("gui", what, "slots " + lo + " to " + hi + " is no run of this window's slots (it has 0-" + (menu.slots.size() - 1) + ")");
                int each = w[0].equals("put") ? Math.max(1, st.count() / (hi - lo + 1)) : Math.max(1, st.count()); // (put: the count is the lot, shared out; take: from each)
                for (int k = hi; k >= lo; k--) { String[] u = w.clone(); u[si] = "" + k; g.skillQueue.addFirst(new Skills.Step("gui", String.join(" ", u), each, st.where())); }
                ClaudeMod.LOGGER.info("[Claude hands] gui {}: a run of slots, {} to {}: one step each, in order, {} a slot (Hands.gui)", t, lo, hi, each);
                return "slots " + lo + " to " + hi + ": one at a time, in order"; }
        }
        s(g).guiTick = g.tickCount; Map<Item, Integer> had = counts(g); int levels = g.experienceLevel; String did;
        try {
            switch (w[0]) {
                case "close": g.closeContainer(); ClaudeMod.LOGGER.info("[Claude hands] gui close: the {} closed (Hands.gui)", menuName(menu)); return "closed the window";
                case "take": { int slot = -1; if (w[1].matches("\\d+")) slot = Integer.parseInt(w[1]); else { Item want = ClaudeLife.item(w[1]); // (by name: the first of the window's own slots that holds it)
                        if (want == null) return refuse("gui", what, "no item called '" + w[1] + "' in this game" + Knowledge.like(w[1]));
                        int best = 0; for (int i = 0; i < menu.slots.size(); i++) { Slot ws = menu.getSlot(i); if (ws.container == g.getInventory() || !ws.getItem().is(want)) continue; if (slot < 0) slot = i; if (!ws.mayPickup(g)) continue; int rank = ws.mayPlace(ws.getItem()) ? 1 : 2; if (rank > best) { best = rank; slot = i; } } // (one that gives it: a slot that only marks the thing shows it too, and gives nothing: a condenser's target, its 32 iron in the slot beside; and what the window made before what was put in: a slot nothing goes into, a grindstone's result before his own sword in its input, a table's output before his iron in its input slot)
                        if (slot < 0) return refuse("gui", what, "no " + Knowledge.id(want) + " in this window's slots. " + describe(g)); }
                    int brew = menu instanceof net.minecraft.world.inventory.BrewingStandMenu bm && slot < 3 ? bm.getBrewingTicks() : 0;
                    if (brew > 0 && !(w.length > 2 && w[2].equals("now"))) { // a bottle still brewing: he waits it out at the stand, as a player watches the bubbles, then takes it (bench 6: "let the brew finish, then take" took at once, three rounds running)
                        g.skillQueue.addFirst(st); g.tasks.add(new com.claudemod.entity.life.Task.Wait(brew + 5, false));
                        ClaudeMod.LOGGER.info("[Claude hands] gui take {}: that bottle is {} s from brewed; waiting it out at the stand, then the take (Hands.gui)", slot, (brew + 19) / 20);
                        return "that bottle is still brewing, " + (brew + 19) / 20 + " s to go: waiting for it here, then taking it (gui take " + slot + " now pulls it out unbrewed)"; }
                    did = take(g, menu, slot, Math.max(1, st.count())); if (brew > 0) did += " (the brew was still running: that bottle came out unbrewed, as it went in)"; break; }
                case "put": { Item item = ClaudeLife.item(w[1]); if (item == null) return refuse("gui", what, "no item called '" + w[1] + "' in this game" + Knowledge.like(w[1])); did = w.length > 2 ? put(g, menu, item, Integer.parseInt(w[2]), Math.max(1, st.count())) : putAny(g, menu, item, Math.max(1, st.count())); break; }
                case "button": { int b = Integer.parseInt(w[1]); did = menu.clickMenuButton(g, b) ? "pressed button " + b : "failed: button " + b + " did nothing (no such button, or what it costs isn't there)"; break; }
                case "trade": did = trade(g, menu, Integer.parseInt(w[1]), Math.max(1, st.count())); break;
                case "send": did = ClientEcho.send(g, menu, st); break; // (a mod's own message, as his client would send it: a list only the client fills)
                case "name": { if (!(menu instanceof net.minecraft.world.inventory.AnvilMenu am)) return refuse("gui", what, "only an anvil's window names things"); String nm = st.target().trim().substring(4).trim(); did = am.setItemName(nm) ? "named it " + nm + " (take slot 2 for the result)" : "failed: the anvil wouldn't take that name (an item goes in slot 0 first)"; break; }
                default: return refuse("gui", what, "gui takes: take <slot>, put <item> <slot> (a slot can be a run: 0-2), button <n>, trade <n>, name <text>, send <message> <values>, close");
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) { return refuse("gui", what, "gui takes: take <slot>, put <item> <slot> (a slot can be a run: 0-2), button <n>, trade <n>, name <text>, send <message> <values>, close (slots and buttons are numbers)"); }
        if (did.startsWith("failed: ")) return refuse("gui", what, did.substring(8) + ". " + describe(g));
        menu.broadcastChanges();
        String out = did + delta(had, g) + (g.experienceLevel != levels ? " (levels " + levels + " -> " + g.experienceLevel + ")" : "") + ". " + describe(g);
        ClaudeMod.LOGGER.info("[Claude hands] {}: {} (Hands.gui)", what, out);
        return out;
    }
}
